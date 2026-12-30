package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import static net.mcreator.uranium.UraniumReactor.item;
import static net.mcreator.uranium.UraniumReactor.live;
import static net.mcreator.uranium.UraniumReactor.path;
import static net.mcreator.uranium.UraniumReactor.sound;

/**
 * Generateurs a combustible et coeur d'energie (2026-12-27, demande de Paul). Code personnalise verrouille ; blocs et recettes : tools/atelier/energie.js.
 *
 *  - Generateur a charbon (des le plomb) et a petrole (avec le radium) : brulent un objet, gardent un peu d'energie, la poussent dans les cables qui les touchent.
 *    Reserve pleine : le feu attend, le combustible n'est pas perdu.
 *  - Coeur d'energie (plutonium) : un bloc au centre d'un cube creux de blindage, et quatre stabilisateurs. Trois tailles, trois capacites. Les pylones y versent ou
 *    y puisent sans fil. L'energie est rangee avec le monde (CORES), pas dans le bloc : un pylone marche meme si le coeur est dans une zone dechargee.
 *    Structure ouverte ou trop pleine : le coeur fuit et mord les joueurs proches, mais ne casse aucun bloc. Casser le coeur perd tout.
 *
 * La fusion est dans UraniumMultiblocks. Pour equilibrer : Kind, FUEL, CAPACITY, RANGE.
 */
@EventBusSubscriber(modid = UraniumMultiblocks.MODID)
public final class UraniumPower {
    enum Kind {
        COAL("coal_generator", "Coal Generator", 40, 20_000, 0xFFB84A), OIL("oil_generator", "Oil Generator", 160, 120_000, 0xFF7A3C), CORE("energy_core", "Energy Core", 0, 0, 0x6AE8FF);

        final String id, title;
        /** FE/t et reserve du generateur. */
        final int rate, buffer, color;
        Kind(String id, String title, int rate, int buffer, int color) { this.id = id; this.title = title; this.rate = rate; this.buffer = buffer; this.color = color; }
        static Kind of(String id) { for (Kind k : values()) if (k.id.equals(id)) return k; return null; }
    }

    /** FE par objet. Charbon : 40 secondes a 40 FE/t (1 600 jusqu'au 2026-12-29, soit 2 secondes). Le petrole rend plus que ce que coutent son extraction (8 000) et sa distillation (18 000). */
    static final Map<Kind, Map<String, Integer>> FUEL = Map.of(
            Kind.COAL, Map.of("minecraft:coal", 32000, "minecraft:charcoal", 32000, "minecraft:coal_block", 320000),
            Kind.OIL, Map.of("uranium:bitumen", 24000, "uranium:heavyresidue", 40000, "uranium:naphtha", 48000, UraniumOil.CRUDE, 1000 * UraniumOil.FE_PER_MB));

    // coeur, par palier (0 = structure incomplete)
    static final long[] CAPACITY = {0, 200_000_000L, 2_000_000_000L, 20_000_000_000L};
    /** Portee des pylones en blocs, sans leurs cartes (UraniumCards) ; le dernier palier passe aussi les dimensions. */
    static final double[] RANGE = {0, 64, 192, Double.MAX_VALUE};
    static final String SHELL = "containment_shell", STABILIZER = "core_stabilizer";

    // ================================================================== generateurs
    static int fuel(Kind k, ItemStack s) {
        for (Map.Entry<String, Integer> e : FUEL.getOrDefault(k, Map.of()).entrySet()) if (UraniumArmory.matches(s, e.getKey())) return e.getValue();
        return 0;
    }

    /** « pwLeft » : ticks restants, « pwTotal » : duree de l'objet, « pwFe » : reserve. */
    private static void burn(ServerLevel l, BlockPos p, Kind k) {
        if (!(l.getBlockEntity(p) instanceof Container inv)) return;
        BlockEntity be = (BlockEntity) inv;
        UraniumGrid.acceptCables(be);
        CompoundTag d = be.getPersistentData();
        int left = d.getIntOr("pwLeft", 0), fe = d.getIntOr("pwFe", 0), was = fe;
        boolean room = fe + k.rate <= k.buffer, lit = false;
        if (left <= 0 && room) {
            int f = fuel(k, inv.getItem(0)), oil = d.getIntOr("pwOil", 0); // « pwOil » : brut recu par pipeline, brule d'abord
            if (k == Kind.OIL && oil >= UraniumOil.BURN) {
                d.putInt("pwOil", oil - UraniumOil.BURN);
                left = UraniumOil.BURN * UraniumOil.FE_PER_MB / k.rate;
                d.putInt("pwTotal", left);
            } else if (f > 0) {
                boolean bucket = UraniumArmory.matches(inv.getItem(0), UraniumOil.CRUDE);
                inv.getItem(0).shrink(1);
                if (bucket) inv.setItem(0, new ItemStack(net.minecraft.world.item.Items.BUCKET));
                left = f / k.rate;
                d.putInt("pwTotal", left);
            }
        }
        if (left > 0 && room) { left--; fe += k.rate; lit = true; }
        fe -= UraniumGrid.feed(l, p, Math.min(fe, k.rate * 4));
        if (lit || fe != was) {
            d.putInt("pwLeft", left);
            d.putInt("pwFe", fe);
            be.setChanged();
        }
        UraniumReactor.set(l, p, "formed", lit); // « formed » est la propriete des controleurs : ici, « allume »
        if (!lit) return;
        long now = l.getGameTime() + p.hashCode();
        if (now % 6 == 0) UraniumVfx.play(l, UraniumVfx.EXHAUST, new Vec3(p.getX() + 0.5, p.getY() + 1.15, p.getZ() + 0.5), new Vec3(0, 1, 0), k == Kind.OIL ? 1.8 : 1.4, k == Kind.OIL ? 0x2E3034 : 0x6E7176);
        if (now % 24 == 0) UraniumVfx.play(l, UraniumVfx.EMBERS, new Vec3(p.getX() + 0.5, p.getY() + 1.1, p.getZ() + 0.5), Vec3.ZERO, 0.2, UraniumVfx.FIRE);
        if (Math.floorMod(now, 40) == 0) sound(l, p, k == Kind.OIL ? "minecraft:entity.minecart.riding" : "minecraft:block.blastfurnace.fire_crackle", SoundSource.BLOCKS, k == Kind.OIL ? 0.25f : 0.8f, k == Kind.OIL ? 0.5f : 0.9f);
    }

    // ================================================================== coeurs, ranges avec le monde
    static final class Core {
        static final Codec<Core> CODEC = RecordCodecBuilder.create(i -> i.group(GlobalPos.CODEC.fieldOf("at").forGetter(c -> c.at), Codec.LONG.fieldOf("fe").forGetter(c -> c.fe), Codec.INT.fieldOf("tier").forGetter(c -> c.tier)).apply(i, Core::new));
        final GlobalPos at;
        long fe;
        int tier;
        // compteurs du tick en cours et du precedent : ce que les pylones ont verse et pris
        long in, out, lastIn, lastOut, tick;
        Core(GlobalPos at, long fe, int tier) { this.at = at; this.fe = fe; this.tier = tier; }

        long capacity() { return CAPACITY[tier]; }
        void roll(long now) { if (tick == now) return; tick = now; lastIn = in; lastOut = out; in = out = 0; }
        long give(long n, long now) { roll(now); long g = Math.max(0, Math.min(n, capacity() - fe)); fe += g; in += g; return g; }
        long take(long n, long now) { roll(now); long g = tier == 0 ? 0 : Math.min(n, fe); fe -= g; out += g; return g; }
    }

    static final AttachmentType<List<Core>> CORES = AttachmentType.<List<Core>>builder(() -> new ArrayList<>()).serialize(Core.CODEC.listOf().<List<Core>>xmap(ArrayList::new, x -> x).fieldOf("cores")).build();

    static List<Core> cores(ServerLevel l) { return l.getServer().overworld().getData(CORES); }

    static Core core(ServerLevel l, BlockPos p, boolean create) {
        GlobalPos at = GlobalPos.of(l.dimension(), p.immutable());
        for (Core c : cores(l)) if (c.at.equals(at)) return c;
        if (!create) return null;
        Core c = new Core(at, 0, 0);
        cores(l).add(c);
        return c;
    }

    /** Ce qui manque au palier t ; vide s'il est complet. at[0] : premier endroit. */
    static Map<String, Integer> missing(ServerLevel l, BlockPos c, int t, BlockPos[] at) {
        Map<String, Integer> out = new LinkedHashMap<>();
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-t, -t, -t), c.offset(t, t, t))) {
            BlockPos d = q.subtract(c);
            if (Math.max(Math.abs(d.getX()), Math.max(Math.abs(d.getY()), Math.abs(d.getZ()))) == t) need(l, q, SHELL, out, at);
        }
        for (BlockPos q : pillars(c, t)) need(l, q, STABILIZER, out, at);
        return out;
    }

    static List<BlockPos> pillars(BlockPos c, int t) { List<BlockPos> o = new ArrayList<>(); for (Direction d : Direction.Plane.HORIZONTAL) o.add(c.relative(d, t + 2)); return o; }

    private static void need(ServerLevel l, BlockPos q, String want, Map<String, Integer> out, BlockPos[] at) {
        String has = l.isLoaded(q) ? path(UraniumStructures.real(l, q)) : "";
        if (has.equals(want) || want.equals(SHELL) && has.equals("turbine_glass")) return;
        out.merge(want, 1, Integer::sum);
        if (at[0] == null) at[0] = q.immutable();
    }

    private static void coreTick(ServerLevel l, BlockPos p, long now) {
        if (Math.floorMod(now + p.hashCode(), 20) != 0 || !UraniumStructures.loaded(l, p)) return;
        Core c = core(l, p, true);
        int was = c.tier;
        c.tier = 0;
        for (int t = 3; t > 0 && c.tier == 0; t--) if (missing(l, p, t, new BlockPos[1]).isEmpty()) c.tier = t;
        UraniumReactor.set(l, p, "formed", c.tier > 0);
        // la structure devient un seul modele ; un autre palier rend d'abord les blocs du precedent
        int fill = c.fe <= 0 ? 0 : c.fe < c.capacity() * 0.34 ? 1 : c.fe < c.capacity() * 0.8 ? 2 : 3;
        if (c.tier != was) UraniumStructures.open(l, p);
        if (c.tier > 0) { net.minecraft.core.Direction f = UraniumReactor.facing(l.getBlockState(p)); String id = UraniumStructures.CORE + c.tier; UraniumStructures.close(l, id, p, p, f, fill); UraniumStructures.power(l, id, p, f, fill); }
        if (c.tier > was) UraniumVfx.fx(l, "build/energy_core" + c.tier, Vec3.atCenterOf(p));
        else if (c.tier < was) UraniumVfx.fx(l, "build/broken", Vec3.atCenterOf(p), Vec3.ZERO, was, 0xFFFFFF);
        if (c.tier > was) sound(l, p, "minecraft:block.beacon.activate", SoundSource.BLOCKS, 2, 0.6f);
        else if (c.tier < was) sound(l, p, "minecraft:block.beacon.deactivate", SoundSource.BLOCKS, 2, 0.6f);
        Vec3 o = Vec3.atCenterOf(p);
        if (c.tier > 0) {
            if (fill > 0) UraniumVfx.fx(l, "machine/energy_core" + c.tier, o);
            if (now % 80 < 20) sound(l, p, "minecraft:block.beacon.ambient", SoundSource.BLOCKS, 1, 0.7f + 0.2f * c.tier);
        }
        if (c.fe <= c.capacity()) return;
        // structure ouverte, ou retrecie alors qu'elle etait pleine : il fuit
        c.fe -= Math.max(Math.min(1000, c.fe), c.fe / 200);
        UraniumVfx.fx(l, "energy/leak", o);
        sound(l, p, "minecraft:entity.lightning_bolt.impact", SoundSource.BLOCKS, 0.6f, 1.6f);
        for (ServerPlayer s : l.players()) if (s.distanceToSqr(o) < 36 && UraniumBosses.valid(s)) { UraniumBosses.bolt(l, o, s.position().add(0, 1, 0), 8, Kind.CORE.color); s.hurtServer(l, l.damageSources().lightningBolt(), 2); }
    }

    // ================================================================== pylones
    private static final Map<Level, Map<BlockPos, Core>> LINKS = new WeakHashMap<>();

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent e) { LINKS.clear(); INFO.clear(); }

    /** Le coeur complet le plus proche, dans sa portee. Ceux d'une autre dimension passent en dernier. */
    static Core nearest(ServerLevel l, BlockPos p) {
        Core best = null;
        double bd = Double.MAX_VALUE;
        Container cards = UraniumCards.slots(l.getBlockEntity(p)); // cartes de distance du pylone
        int more = cards == null ? 0 : UraniumCards.reach(cards);
        boolean any = cards != null && UraniumCards.anywhere(cards);
        for (Core c : cores(l)) {
            boolean here = c.at.dimension().equals(l.dimension());
            double d = here ? Math.sqrt(c.at.pos().distSqr(p)) : 1e9;
            if (c.tier == 0 || !any && d > (c.tier == 3 ? RANGE[3] : here ? RANGE[c.tier] + more : 0) || d >= bd) continue;
            best = c;
            bd = d;
        }
        return best;
    }

    private static void pylon(ServerLevel l, BlockPos p, boolean up, long now) {
        BlockEntity be = l.getBlockEntity(p);
        EnergyHandler h = be == null ? null : UraniumGrid.energy(l, p, null);
        if (h == null) return;
        UraniumGrid.acceptCables(be);
        Map<BlockPos, Core> links = LINKS.computeIfAbsent(l, k -> new HashMap<>());
        if (Math.floorMod(now + p.hashCode(), 20) == 0 || !links.containsKey(p)) links.put(p, nearest(l, p));
        Core c = links.get(p);
        long moved = 0;
        if (c != null) try (Transaction tx = Transaction.openRoot()) {
            if (up) {
                int n = (int) Math.min(h.getAmountAsLong(), Math.max(0, c.capacity() - c.fe));
                moved = n > 0 ? c.give(h.extract(n, tx), now) : 0;
            } else {
                int n = h.insert((int) Math.min(Integer.MAX_VALUE, c.tier == 0 ? 0 : c.fe), tx);
                moved = n > 0 ? c.take(n, now) : 0;
            }
            tx.commit();
        }
        if (!up) { // meme sortie qu'un Turbine Power Port
            int sent = UraniumGrid.feed(l, p, (int) Math.min(100_000, h.getAmountAsLong()));
            if (sent > 0) try (Transaction tx = Transaction.openRoot()) { h.extract(sent, tx); tx.commit(); }
        }
        if (moved > 0 && Math.floorMod(now + p.hashCode(), 10) == 0) {
            Vec3 a = Vec3.atBottomCenterOf(p.above());
            UraniumVfx.fx(l, up ? "machine/uplink_pylon" : "machine/downlink_pylon", up ? a : a.add(0, 2, 0));
        }
    }

    /** Appele par UraniumReactor.tick, une fois par tick et par monde. */
    static void tick(ServerLevel l) {
        long now = l.getGameTime();
        for (BlockPos p : live(l, Kind.COAL.id)) burn(l, p, Kind.COAL);
        for (BlockPos p : live(l, Kind.OIL.id)) burn(l, p, Kind.OIL);
        for (BlockPos p : live(l, "uplink_pylon")) pylon(l, p, true, now);
        for (BlockPos p : live(l, "downlink_pylon")) pylon(l, p, false, now);
        for (BlockPos p : live(l, Kind.CORE.id)) coreTick(l, p, now);
        if (now % 20 != 0) return;
        cores(l).removeIf(c -> c.at.dimension().equals(l.dimension()) && l.isLoaded(c.at.pos()) && !path(l.getBlockState(c.at.pos())).equals(Kind.CORE.id));
        Map<BlockPos, Core> links = LINKS.get(l);
        if (links != null) links.keySet().removeIf(p -> !l.isLoaded(p) || !path(l.getBlockState(p)).endsWith("link_pylon"));
    }

    // ================================================================== clic droit
    /** Priorite basse : le verrou de l'arbre technologique passe avant. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void use(PlayerInteractEvent.RightClickBlock e) {
        String id = path(e.getLevel().getBlockState(e.getPos()));
        boolean shell = id.equals(SHELL) || id.equals(STABILIZER), pylon = id.endsWith("link_pylon");
        Kind k = shell ? Kind.CORE : Kind.of(id);
        if (e.isCanceled() || k == null && !pylon || e.getEntity().isShiftKeyDown() && !e.getItemStack().isEmpty()) return;
        if (shell && !e.getItemStack().isEmpty()) return; // en train de construire
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l)) return;
        BlockPos at = e.getPos().immutable();
        if (shell) at = live(l, Kind.CORE.id).stream().filter(q -> q.closerThan(e.getPos(), 9)).min((a, b) -> Double.compare(a.distSqr(e.getPos()), b.distSqr(e.getPos()))).orElse(null);
        if (at == null) { p.sendOverlayMessage(Component.literal("No energy core nearby")); return; }
        open(p, l, at);
    }

    /** Aussi appele par UraniumStructures : clic sur le grand modele. */
    static void open(ServerPlayer p, ServerLevel l, BlockPos at) {
        String id = path(l.getBlockState(at));
        Kind k = Kind.of(id);
        if (id.endsWith("link_pylon")) {
            Container cards = UraniumCards.slots(l.getBlockEntity(at));
            ItemStack held = p.getMainHandItem();
            if (cards != null && UraniumCards.fits(held)) { if (UraniumCards.insert(p, held, cards)) sound(l, at, "minecraft:block.smithing_table.use", SoundSource.BLOCKS, 0.8f, 1.4f); else p.sendOverlayMessage(UraniumCards.full()); }
            else if (cards != null && held.isEmpty() && p.isShiftKeyDown()) UraniumCards.takeAll(p, cards);
            if (LINKS.get(l) != null) LINKS.get(l).remove(at);
            if (cards != null) p.sendOverlayMessage(Component.literal(UraniumCards.anywhere(cards) ? "Range: everywhere, in any dimension" : "Range: core size + " + UraniumCards.reach(cards) + " blocks (" + UraniumCards.count(cards) + "/4 cards)"));
            Core c = nearest(l, at);
            p.sendSystemMessage(c == null ? Component.literal("No energy core in range. A core reaches 64 blocks, then 192, then everywhere. Range cards in the pylon add to it.").withStyle(ChatFormatting.YELLOW)
                    : Component.literal("Linked to the core at " + c.at.pos().toShortString() + ": " + amount(c.fe) + " / " + amount(c.capacity()) + " FE").withStyle(ChatFormatting.AQUA));
            return;
        }
        if (k == null) return;
        if (k == Kind.CORE) {
            Core c = core(l, at, true);
            if (c.tier == 0 || p.isShiftKeyDown() && c.tier < 3) { report(l, p, at, c.tier + 1); return; }
        }
        BlockPos pos = at;
        p.openMenu(new SimpleMenuProvider((i, inv, who) -> new Menu(i, inv, pos), Component.literal(k.title)), b -> b.writeBlockPos(pos));
    }

    private static void report(ServerLevel l, ServerPlayer p, BlockPos c, int t) {
        BlockPos[] at = new BlockPos[1];
        p.sendSystemMessage(Component.literal("Energy Core, size " + t + ": a hollow cube " + (2 * t + 1) + " blocks wide around it, and 4 stabilizers one block away from its sides (" + amount(CAPACITY[t]) + " FE). Missing:").withStyle(ChatFormatting.GOLD));
        missing(l, c, t, at).forEach((id, n) -> p.sendSystemMessage(Component.literal(" - " + n + " x ").append(new ItemStack(item(id)).getHoverName()).withStyle(ChatFormatting.YELLOW)));
        if (at[0] != null) UraniumReactor.mark(l, p, at[0]);
    }

    /** 12 345 678 -> 12.3 M */
    static String amount(long n) {
        String[] u = {"", " k", " M", " G"};
        int i = 0;
        double v = n;
        while (v >= 1000 && i < 3) { v /= 1000; i++; }
        return i == 0 ? String.valueOf(n) : String.format(Locale.ROOT, v < 100 ? "%.1f" : "%.0f", v) + u[i];
    }

    // ================================================================== interface
    static MenuType<Menu> MENU;

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.MENU, h -> h.register(UraniumReactor.id("power"), MENU = IMenuTypeExtension.create((id, inv, buf) -> new Menu(id, inv, buf.readBlockPos()))));
        e.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, h -> h.register(UraniumReactor.id("energy_cores"), CORES));
    }

    /** Valeurs affichees : stock, capacite, FE/t entrants, FE/t sortants, feu en milliemes ou palier. Chacune part en 4 morceaux de 15 bits : le jeu n'envoie que des entiers courts. */
    static final int VALUES = 5;
    private static final Map<GlobalPos, long[]> INFO = new HashMap<>(); // cache d'un tick : [heure, valeurs...]

    static long[] values(ServerLevel l, BlockPos p, Kind k) {
        long now = l.getGameTime();
        GlobalPos key = GlobalPos.of(l.dimension(), p);
        long[] v = INFO.get(key);
        if (v != null && v[0] == now) return v;
        CompoundTag d = UraniumReactor.data(l, p);
        Core c = k == Kind.CORE ? core(l, p, false) : null;
        if (c != null) { c.roll(now); v = new long[]{now, c.fe, c.capacity(), c.lastIn, c.lastOut, c.tier}; }
        else if (d == null || k == Kind.CORE) v = new long[]{now, 0, 0, 0, 0, 0};
        else { int left = d.getIntOr("pwLeft", 0); v = new long[]{now, d.getIntOr("pwFe", 0), k.buffer, UraniumReactor.is(l.getBlockState(p), "formed") ? k.rate : 0, 0, left <= 0 ? 0 : Math.max(1, left * 1000L / Math.max(1, d.getIntOr("pwTotal", 1)))}; }
        INFO.put(key, v);
        return v;
    }

    public static final class Menu extends AbstractContainerMenu {
        final BlockPos pos;
        final Kind kind;
        final ContainerData info;
        private final Level level;
        private final int own;

        Menu(int id, Inventory inv, BlockPos pos) {
            super(MENU, id);
            this.pos = pos;
            level = inv.player.level();
            Kind k = Kind.of(path(level.getBlockState(pos)));
            kind = k == null ? Kind.COAL : k;
            own = kind == Kind.CORE ? 0 : 1;
            if (own == 1) addSlot(new Slot(level instanceof ServerLevel && level.getBlockEntity(pos) instanceof Container c && c.getContainerSize() >= 1 ? c : new SimpleContainer(1), 0, 28, 25) { @Override public boolean mayPlace(ItemStack s) { return fuel(kind, s) > 0; } });
            for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
            for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 142));
            info = !(level instanceof ServerLevel l) ? new SimpleContainerData(VALUES * 4) : new ContainerData() {
                @Override public int get(int i) { return (int) (values(l, pos, kind)[1 + i / 4] >> 15 * (i % 4) & 0x7FFF); }
                @Override public void set(int i, int v) {}
                @Override public int getCount() { return VALUES * 4; }
            };
            addDataSlots(info);
        }

        long value(int i) { long v = 0; for (int k = 3; k >= 0; k--) v = v << 15 | info.get(i * 4 + k) & 0x7FFF; return v; }

        @Override public boolean stillValid(Player p) { return Kind.of(path(level.getBlockState(pos))) == kind && (pos.closerToCenterThan(p.position(), 12) || UraniumComputer.reaches(p, pos)); }

        @Override
        public ItemStack quickMoveStack(Player p, int index) {
            Slot s = slots.get(index);
            if (!s.hasItem()) return ItemStack.EMPTY;
            ItemStack now = s.getItem(), old = now.copy();
            if (index < own ? !moveItemStackTo(now, own, slots.size(), true) : own == 0 || fuel(kind, now) == 0 || !moveItemStackTo(now, 0, own, false)) return ItemStack.EMPTY;
            if (now.isEmpty()) s.setByPlayer(ItemStack.EMPTY); else s.setChanged();
            return old;
        }
    }

    @EventBusSubscriber(modid = UraniumMultiblocks.MODID, value = Dist.CLIENT)
    public static final class Client {
        @SubscribeEvent
        public static void screens(RegisterMenuScreensEvent e) { e.register(MENU, Screen::new); }

        /** Le cadre des autres machines (UraniumMachineScreens.Panel). La barre d'avancement montre ce qui reste a bruler, ou le remplissage du coeur. */
        static final class Screen extends UraniumMachineScreens.Panel<Menu> {
            private static final int GOOD = 0xFF57D66B, WARN = 0xFFF0B93A, BAD = 0xFFFF4B4B, DIM = 0xFF8C98A6, INK = 0xFFD8DEE6;
            private final List<UraniumMachineScreens.Rec> fuels = new ArrayList<>();

            Screen(Menu m, Inventory inv, Component title) {
                super(m, inv, title, 176, 166);
                FUEL.getOrDefault(m.kind, Map.of()).entrySet().stream().sorted(Map.Entry.<String, Integer>comparingByValue().thenComparing(Map.Entry.comparingByKey())).forEach(e -> {
                    ItemStack s = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(e.getKey())));
                    fuels.add(new UraniumMachineScreens.Rec(List.of(s), List.of(), List.of(), List.of(s.getHoverName(), Component.literal(amount(e.getValue()) + " FE").withStyle(ChatFormatting.YELLOW),
                            Component.literal("Burns " + e.getValue() / m.kind.rate / 20 + " s at " + m.kind.rate + " FE/t").withStyle(ChatFormatting.GRAY))));
                });
            }

            @Override List<UraniumMachineScreens.Rec> recipes() { return fuels; }
            @Override UraniumMachineScreens.Art art() { return menu.kind == Kind.CORE ? UraniumMachineScreens.Art.CELL : menu.kind == Kind.OIL ? UraniumMachineScreens.Art.ENGINE : UraniumMachineScreens.Art.BURN; }

            @Override
            UraniumMachineScreens.State read() {
                long fe = menu.value(0), cap = Math.max(1, menu.value(1)), out = menu.value(2), x = menu.value(4);
                int color = 0xFF000000 | menu.kind.color;
                List<UraniumMachineScreens.Gauge> g = List.of(new UraniumMachineScreens.Gauge("FE", fe / (double) cap, 0xFFFF4B4B, String.format(Locale.ROOT, "%,d / %,d FE", fe, menu.value(1)).replace(',', ' ')));
                if (menu.kind == Kind.CORE) {
                    boolean leak = x == 0 || fe > menu.value(1);
                    return new UraniumMachineScreens.State(menu.kind.title, color, Math.min(1, fe / (double) cap), x > 0, x == 0 ? "Open: leaking" : leak ? "Too full: leaking" : "Size " + x + ": stable", leak ? BAD : GOOD, g,
                            x == 0 ? "A piece of its shell is missing. It burns whoever stands near." : "Pylons fill it and draw from it, without a wire.", 0, "");
                }
                return new UraniumMachineScreens.State(menu.kind.title, color, x / 1000.0, out > 0, out > 0 ? "Burning" : x > 0 ? "Storage full" : "No fuel", out > 0 ? GOOD : x > 0 ? WARN : DIM, g,
                        x > 0 && out == 0 ? "The fire waits: no fuel is lost." : "Cables that touch it carry the power away.", 0, out > 0 ? "+" + out + " FE/t" : "");
            }

            @Override void scene(GuiGraphicsExtractor g, double cx, double cy, double a, double z) { super.scene(g, menu.kind == Kind.CORE ? a + 40 : cx, cy, a, z); }

            @Override
            void extra(GuiGraphicsExtractor g, int mx, int my) {
                if (menu.kind != Kind.CORE) return;
                int x = leftPos + 96, y = topPos + 13;
                g.text(font, amount(menu.value(0)) + " FE", x, y, INK, false);
                g.text(font, "of " + amount(menu.value(1)) + " FE", x, y + 11, DIM, false);
                g.text(font, "In  +" + amount(menu.value(2)) + "/t", x, y + 25, GOOD, false);
                g.text(font, "Out -" + amount(menu.value(3)) + "/t", x, y + 36, WARN, false);
            }
        }
    }

    private UraniumPower() {}
}
