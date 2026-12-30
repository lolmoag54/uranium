package net.mcreator.uranium;

import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import net.mcreator.uranium.UraniumMultiblocks.Kind;
import net.mcreator.uranium.UraniumMultiblocks.Machine;

import static net.mcreator.uranium.UraniumReactor.part;
import static net.mcreator.uranium.UraniumReactor.path;
import static net.mcreator.uranium.UraniumReactor.sound;

/**
 * Ateliers (2026-12-29, demande de Paul) : les machines d'apres le thorium se construisent en plusieurs blocs, comme les reacteurs. Code personnalise verrouille.
 *
 * Le bloc MCreator de la machine reste le controleur : ses recettes, ses cases et son ecran ne changent pas. Les plans sont dans UraniumMultiblocks.Kind, les grands modeles dans structures.js.
 *  - Une machine posee depuis cette version (« mbNew ») ne travaille qu'une fois sa coque complete. Les machines d'avant marchent toujours seules ; on peut aussi leur construire une coque.
 *  - Une coque complete travaille deux fois plus vite, evacue sa chaleur, et prend courant, eau et objets par n'importe quel cote. Contre une salle climatisee agreable, encore 25 % de plus.
 *  - Baie, assembleur, etabli, teleporteur et douche : pas d'avancement, donc pas de vitesse ; la machine attend seulement d'etre complete.
 *  - « mbSize » : taille du plan construit. Un plan qui change rend les blocs de l'ancienne coque, qui est a refaire.
 *  - Machines sans face avant : l'avant est le cote par lequel la coque est complete (« mbFront »).
 */
@EventBusSubscriber(modid = UraniumMultiblocks.MODID)
public final class UraniumWorkshops {
    /** FE par tick que les ports donnent a la machine ; chaleur retiree par tick ; reserve d'eau ; chaleur qu'un coeur chauffant garantit. */
    private static final int FEED = 8192;
    private static final double VENT = 0.6, HOT = 70;
    /** Machines qui se servent d'eau : leurs parois acceptent les tuyaux. */
    private static final Set<Kind> WET = Set.of(Kind.CRUSHER, Kind.CENTRIFUGE, Kind.SPLITTER, Kind.POOL);

    private UraniumWorkshops() {}

    private static CompoundTag tag(BlockGetter l, BlockPos p) { BlockEntity be = l.getBlockEntity(p); return be == null ? null : be.getPersistentData(); }
    static boolean isFormed(BlockGetter l, BlockPos p) { CompoundTag t = tag(l, p); return t != null && t.getBooleanOr("mbFormed", false); }
    /** Vrai si la machine peut servir : coque complete, ou machine d'avant. */
    static boolean free(ServerLevel l, BlockPos p) { CompoundTag t = tag(l, p); return t == null || t.getBooleanOr("mbFormed", false) || !t.getBooleanOr("mbNew", false); }

    static void formed(ServerLevel l, BlockPos p, boolean v) {
        CompoundTag t = tag(l, p);
        if (t == null || t.getBooleanOr("mbFormed", false) == v) return;
        t.putBoolean("mbFormed", v);
        Kind k = Kind.of(path(l.getBlockState(p)));
        if (v && k != null) t.putString("mbSize", k.size());
        l.getBlockEntity(p).setChanged();
        if (k == Kind.ASSEMBLER || k == Kind.RACK) UraniumStorage.Networks.invalidate(l); // le reseau recompte ses assembleurs et ses baies de calcul
        l.sendBlockUpdated(p, l.getBlockState(p), l.getBlockState(p), 2); // l'ecran le lit
    }

    /** Faux si la coque fermee vient d'un plan d'une autre taille. */
    static boolean sameSize(BlockGetter l, BlockPos p, Kind k) { CompoundTag t = tag(l, p); return t == null || !t.getBooleanOr("mbFormed", false) || t.getStringOr("mbSize", "").equals(k.size()); }

    /** En marche ? D'apres le seul etat du bloc, pour le serveur comme pour le dessin. */
    static boolean running(BlockState s, Kind k) {
        return switch (k) {
            case TELEPORTER -> UraniumReactor.is(s, "on");
            case SHOWER -> UraniumReactor.is(s, "active");
            case RACK -> s.getBlock().getStateDefinition().getProperty("status") instanceof IntegerProperty p && s.getValue(p) > 0;
            case ASSEMBLER, BENCH -> true;
            default -> progress(s, k) > 0;
        };
    }

    /** Face avant d'une coque fermee, pour le dessin : ne cherche rien. */
    static Direction seen(BlockGetter l, BlockPos p) {
        BlockState s = l.getBlockState(p);
        if (s.getBlock().getStateDefinition().getProperty("facing") != null) return UraniumReactor.facing(s);
        CompoundTag t = tag(l, p);
        return Direction.from2DDataValue(t == null ? 2 : t.getIntOr("mbFront", 2));
    }

    /** Face avant : la propriete du bloc ; sans elle, le cote ou il manque le moins de blocs, garde tant que la coque tient. */
    static Direction front(ServerLevel l, BlockPos c, Kind k) {
        BlockState s = l.getBlockState(c);
        if (!k.work() || s.getBlock().getStateDefinition().getProperty("facing") != null) return UraniumReactor.facing(s);
        CompoundTag t = tag(l, c);
        Direction kept = Direction.from2DDataValue(t == null ? 2 : t.getIntOr("mbFront", 2));
        if (t == null || t.getBooleanOr("mbFormed", false) && missing(l, c, kept, k) == 0) return kept;
        Direction best = kept;
        int least = missing(l, c, kept, k);
        for (Direction d : Direction.Plane.HORIZONTAL) { int n = missing(l, c, d, k); if (n < least) { least = n; best = d; } }
        if (best != kept) t.putInt("mbFront", best.get2DDataValue());
        return best;
    }
    private static int missing(ServerLevel l, BlockPos c, Direction f, Kind k) {
        int n = 0;
        for (int u = k.u0(); u < k.u1(); u++) for (int i = 0; i < k.depth(); i++) for (int r = k.r0(); r < k.r1(); r++) {
            BlockPos p = part(c, f, i, r, u);
            if (i == 0 && u == 0 && r == 0 || !l.isLoaded(p)) continue;
            BlockState s = UraniumStructures.real(l, p);
            String want = k.want(i, r, u);
            if (!(want.isEmpty() ? s.isAir() : want.equals("shell") ? k.shell(path(s)) : want.equals(Kind.name(s)))) n++;
        }
        return n;
    }

    static int progress(BlockState s, Kind k) { return s.getBlock().getStateDefinition().getProperty(k.prop) instanceof IntegerProperty p ? s.getValue(p) : 0; }

    /** Appele par UraniumMultiblocks.tick : courant, eau et chaleur de la coque ; la machine elle-meme avance dans after(...). */
    static void tick(ServerLevel l, BlockPos p, Kind k, Machine m, long now) {
        if (!m.formed) return;
        CompoundTag t = tag(l, p);
        if (t == null) return;
        var home = UraniumMultiblocks.handler(l, p);
        if (home != null && !m.ports.isEmpty()) {
            int want = (int) Math.min(FEED, home.getCapacityAsLong() - home.getAmountAsLong());
            if (want > 0) {
                int got = UraniumMultiblocks.move(UraniumMultiblocks.handlers(l, m.ports), want, false), in = UraniumMultiblocks.move(List.of(home), got, true);
                if (in < got) UraniumMultiblocks.move(UraniumMultiblocks.handlers(l, m.ports), got - in, true); // rien ne se perd
            }
        }
        double cap = t.getDoubleOr("rcCap", 4000), water = t.getDoubleOr("rcWater", 0);
        if (WET.contains(k)) for (BlockPos q : m.taps) {
            CompoundTag w = l.isLoaded(q) ? tag(l, q) : null;
            double n = w == null ? 0 : Math.min(w.getDoubleOr("rcWater", 0), cap - water);
            if (n <= 0) continue;
            w.putDouble("rcWater", w.getDoubleOr("rcWater", 0) - n);
            t.putDouble("rcWater", water += n);
        }
        double heat = t.getDoubleOr("rcHeat", 0);
        if (k == Kind.SPLITTER) { if (heat < HOT) t.putDouble("rcHeat", Math.min(HOT, heat + 1.5)); } // ses coeurs chauffants remplacent la source de chaleur
        else if (heat > 45) t.putDouble("rcHeat", heat - VENT);
        if (!k.steps()) m.rate = running(l.getBlockState(p), k) ? 1 : 0;
        else if (progress(l.getBlockState(p), k) > 0) { m.rate = 1; effects(l, p, front(l, p, k), k, now); }
    }

    /** Apres le monde : une machine sans sa coque ne bouge pas, une machine complete fait un pas de plus. */
    @SubscribeEvent
    public static void after(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        long now = l.getGameTime();
        for (Kind k : Kind.values()) if (k.steps() && k != Kind.SHAPER) for (BlockPos p : UraniumReactor.live(l, k.id)) { // la Faconneuse avance dans ShaperLogic
            BlockState s = l.getBlockState(p);
            if (!free(l, p)) { l.getBlockTicks().clearArea(new BoundingBox(p)); continue; }
            if (!isFormed(l, p)) continue;
            if (!l.getBlockTicks().hasScheduledTick(p, s.getBlock())) l.scheduleTick(p, s.getBlock(), 1);
            int bonus = now % 40 == 0 || !UraniumReactor.data(l, p).contains("mbNice") ? nice(l, p, k) : UraniumReactor.data(l, p).getIntOr("mbNice", 0);
            if (now % k.period == 0) s.tick(l, p, l.getRandom());
            if (bonus > 0 && now % (2L * k.period) == 0) l.getBlockState(p).tick(l, p, l.getRandom());
            int over = UraniumReactor.data(l, p).getIntOr("mbOver", 0); // baies de calcul en OVERCLOCK : des quarts de pas en plus
            if (over > 0 && now % k.period == 0) for (int i = over / 4 + (over % 4 > now / k.period % 4 ? 1 : 0); i > 0; i--) l.getBlockState(p).tick(l, p, l.getRandom());
        }
    }
    private static int nice(ServerLevel l, BlockPos p, Kind k) {
        Direction f = front(l, p, k);
        int n = UraniumClimate.helps(l, p, f) || UraniumClimate.helps(l, part(p, f, k.depth() - 1, 0, 0), f.getOpposite()) ? 1 : 0;
        UraniumReactor.data(l, p).putInt("mbNice", n);
        UraniumReactor.data(l, p).putInt("mbOver", UraniumClimate.overclock(l, p, f, part(p, f, k.depth() - 1, 0, 0), progress(l.getBlockState(p), k) > 0));
        return n;
    }

    // les menus MCreator ont chacun leurs champs x, y, z publics, sans type commun
    private static final ClassValue<java.lang.reflect.Field[]> XYZ = new ClassValue<>() {
        @Override protected java.lang.reflect.Field[] computeValue(Class<?> c) {
            try { return c.getName().startsWith("net.mcreator.uranium.world.inventory.") ? new java.lang.reflect.Field[]{c.getField("x"), c.getField("y"), c.getField("z")} : new java.lang.reflect.Field[0]; }
            catch (ReflectiveOperationException e) { return new java.lang.reflect.Field[0]; }
        }
    };
    /** Le bloc dont un menu MCreator est l'ecran, ou null. */
    static BlockPos at(net.minecraft.world.inventory.AbstractContainerMenu m) {
        java.lang.reflect.Field[] f = XYZ.get(m.getClass());
        try { return f.length == 0 ? null : new BlockPos(f[0].getInt(m), f[1].getInt(m), f[2].getInt(m)); }
        catch (IllegalAccessException e) { return null; }
    }
    /** Tant qu'un ecran de machine est ouvert, son joueur recoit l'energie et l'etat exacts deux fois par seconde. */
    @SubscribeEvent
    public static void sync(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 10 != 0 || p.containerMenu == p.inventoryMenu) return;
        BlockPos at = at(p.containerMenu);
        BlockEntity be = at == null || !p.level().isLoaded(at) ? null : p.level().getBlockEntity(at);
        var packet = be == null ? null : be.getUpdatePacket();
        if (packet != null) p.connection.send(packet);
    }

    /** Une machine posee maintenant attend sa coque. */
    @SubscribeEvent
    public static void placed(BlockEvent.EntityPlaceEvent e) {
        Kind k = Kind.of(path(e.getPlacedBlock()));
        CompoundTag t = k == null || !k.work() || !(e.getLevel() instanceof ServerLevel l) ? null : tag(l, e.getPos());
        if (t == null) return;
        t.putBoolean("mbNew", true);
        if (e.getEntity() != null) t.putInt("mbFront", e.getEntity().getDirection().getOpposite().get2DDataValue());
    }

    /** Ouvre l'ecran de la machine, depuis n'importe quelle piece de sa coque. */
    static void open(ServerPlayer p, ServerLevel l, BlockPos at) {
        Kind k = Kind.of(path(l.getBlockState(at)));
        if (k == Kind.SHOWER) { p.sendOverlayMessage(net.minecraft.network.chat.Component.literal("Water: " + (int) UraniumReactor.data(l, at).getDoubleOr("rcWater", 0) + " mB")); return; }
        if (k != null && !k.steps()) { // ces machines s'ouvrent par un evenement, pas par leur bloc
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(p, InteractionHand.MAIN_HAND, at, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false)));
            return;
        }
        l.getBlockState(at).useWithoutItem(l, p, new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false));
    }

    /** Priorite haute : avant les ecrans du stockage, de la clim, de l'armurerie et du teleporteur, qui ne connaissent pas les coques. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void unfinished(PlayerInteractEvent.RightClickBlock e) {
        if (!(e.getLevel() instanceof ServerLevel l) || !(e.getEntity() instanceof ServerPlayer p) || e.getEntity().isShiftKeyDown() && !e.getItemStack().isEmpty()) return;
        Kind k = Kind.of(path(l.getBlockState(e.getPos())));
        if (k == null || !k.work() || k.steps() || free(l, e.getPos())) return;
        e.setCanceled(true);
        e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        if (e.getHand() == InteractionHand.MAIN_HAND) UraniumMultiblocks.open(p, l, e.getPos().immutable());
    }

    /** Bruits et particules ; le mouvement est dans UraniumStructures. */
    static void effects(ServerLevel l, BlockPos c, Direction f, Kind k, long now) {
        BlockPos o = k.origin(c, f);
        UraniumMultiblocks.Vec mid = UraniumMultiblocks.center(c, f, k);
        double x = mid.x(), y = k.work() ? c.getY() + k.u1() + 0.05 : c.getY() + k.height - 0.95, z = mid.z();
        if (now % 6 == 0) UraniumVfx.fx(l, "machine/" + k.id, new Vec3(x, y, z));
        switch (k) {
            case CRUSHER -> { if (now % 9 == 0) sound(l, o, "minecraft:block.gravel.break", SoundSource.BLOCKS, 0.6f, 0.6f); if (now % 8 == 0) UraniumVfx.puffs(l, ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 1, 0.2, 0.03, 0.2, 0.01); }
            case CENTRIFUGE -> { if (now % 24 == 0) sound(l, o, "minecraft:entity.breeze.idle_air", SoundSource.BLOCKS, 0.35f, 1.8f); }
            case FURNACE, CALCINATION, VITRIFIER, PU_FOUNDRY, SUBLIMATION, CRACKER, SPLITTER -> { if (now % 30 == 0) sound(l, o, "minecraft:block.fire.ambient", SoundSource.BLOCKS, 0.8f, 0.8f); if (now % 9 == 0) UraniumVfx.puffs(l, ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 1, 0.1, 0.05, 0.1, 0.01); }
            case ELECTROLYZER, DEPOSITION, XRF, IRRADIATION, SHAPER -> { if (now % 40 == 0) sound(l, o, "minecraft:block.beacon.ambient", SoundSource.BLOCKS, 0.6f, 1.7f); }
            case CLIMATE -> { if (now % 40 == 0) sound(l, o, "minecraft:block.beacon.ambient", SoundSource.BLOCKS, 0.9f, 0.6f); if (now % 3 == 0) UraniumVfx.play(l, UraniumVfx.VAPOR, new Vec3(x + l.getRandom().nextInt(3) - 1, y, z + l.getRandom().nextInt(3) - 1), new Vec3(0, 0.12, 0), 1, 0xD8F0FF); }
            default -> { if (now % 40 == 0) sound(l, o, "minecraft:block.brewing_stand.brew", SoundSource.BLOCKS, 0.7f, 0.7f); if (now % 12 == 0) UraniumVfx.play(l, UraniumVfx.VAPOR, new Vec3(x, y, z), new Vec3(0, 0.05, 0), 1, 0xE8F4FF); }
        }
    }
}
