package net.mcreator.uranium;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Dechets nucleaires et soins contre la radiation (2026-12-25). Element MCreator « Code personnalise » verrouille.
 *
 * DECHETS : dechets de fission et barres usagees irradient a travers les coffres ordinaires (LEAKY). Le fut blinde (waste_cask) les
 * retient, mais il s'use : vite en surface, lentement sous Y 0 ou entoure de beton et de plomb, plus du tout si les deux sont reunis.
 * A 0 %, il fuit : il irradie et contamine la terre autour. Un lingot de plomb repare 25 %. Les dechets vitrifies n'usent pas le fut.
 *
 * SOINS : pastille d'iode (dose -150, moitie moins de radiation pendant 2 min), douche de decontamination (eau par les tuyaux),
 * dosimetre (marche depuis l'inventaire).
 */
@EventBusSubscriber(modid = UraniumReactor.MODID)
public final class UraniumNuclear {
    // ------------------------------------------------------------------ reglages
    static final double CASK_WEAR = 20;            // % perdus par jour de jeu, en surface et sans blindage
    static final double CASK_DEEP = 0.25;          // sous Y 0
    static final double CASK_SIDE = 0.15;          // usure en moins par face blindee
    static final double CASK_LEAK = 4, LEAK_RANGE = 8, REPAIR = 25;
    static final double CHEST_SHARE = 0.5, CHEST_RANGE = 6;
    static final Map<String, Double> LEAKY = Map.of("fissionwaste", 3.0, "spentfuelrod", 4.0);
    static final double IODINE_DOSE = 150, IODINE_CUT = 0.5;
    static final int IODINE_TICKS = 2400, IODINE_WAIT = 600;
    static final double SHOWER_DOSE = 10;          // toutes les 10 ticks
    static final double SHOWER_WATER = 20, SHOWER_CAP = 4000;

    private UraniumNuclear() {}

    // ================================================================== travail des blocs (appele par UraniumReactor.tick)
    static void tick(ServerLevel l) {
        long now = l.getGameTime();
        if (now % 10 == 0) for (BlockPos p : UraniumReactor.live(l, "decontamination_shower")) shower(l, p);
        if (now % 100 == 0) for (BlockPos p : UraniumReactor.live(l, "waste_cask")) cask(l, p);
    }

    static double integrity(CompoundTag t) { return t.getDoubleOr("integrity", 100); }

    /** Usure du fut en % par jour de jeu ; 0 = stockage definitif. */
    static double wear(ServerLevel l, BlockPos p) {
        if (!(l.getBlockEntity(p) instanceof Container c)) return 0;
        boolean hot = false;
        for (int i = 0; i < c.getContainerSize(); i++) hot |= LEAKY.containsKey(name(c.getItem(i)));
        if (!hot) return 0;
        int sides = 0;
        for (Direction d : Direction.values()) if (shield(l.getBlockState(p.relative(d)))) sides++;
        boolean deep = p.getY() < 0;
        if (deep && sides >= 5) return 0;
        return CASK_WEAR * (deep ? CASK_DEEP : 1) * Math.max(0.1, 1 - CASK_SIDE * sides);
    }

    static boolean shield(BlockState s) {
        String id = UraniumGrid.path(s);
        return id.contains("concrete") || id.equals("blockdeplomb") || id.equals("waste_cask");
    }

    private static void cask(ServerLevel l, BlockPos p) {
        BlockEntity be = l.getBlockEntity(p);
        if (be == null) return;
        CompoundTag t = be.getPersistentData();
        double w = wear(l, p), k = integrity(t);
        if (w > 0 && k > 0) {
            k = Math.max(0, k - w * 100 / 24000);
            t.putDouble("integrity", k);
            be.setChanged();
            if (k == 0) UraniumReactor.sound(l, p, "minecraft:block.copper.break", SoundSource.BLOCKS, 1, 0.5f);
        }
        boolean leak = k <= 0 && w > 0 || k <= 0 && leaky(be);
        UraniumReactor.set(l, p, "leaking", leak);
        if (!leak) return;
        UraniumVfx.puffs(l, ParticleTypes.ITEM_SLIME, p.getX() + 0.5, p.getY() + 0.3, p.getZ() + 0.5, 8, 0.45, 0.2, 0.45, 0.02);
        var r = l.getRandom();
        BlockPos q = p.offset(r.nextInt(9) - 4, r.nextInt(5) - 3, r.nextInt(9) - 4);
        if (r.nextInt(6) == 0 && l.isLoaded(q)) {
            BlockState s = l.getBlockState(q);
            Block dirt = UraniumReactor.block("contaminated_dirt");
            if (dirt != Blocks.AIR && !s.is(dirt) && (s.is(BlockTags.DIRT) || s.is(Blocks.GRASS_BLOCK))) l.setBlock(q, dirt.defaultBlockState(), 2);
        }
    }

    private static boolean leaky(BlockEntity be) {
        if (be instanceof Container c) for (int i = 0; i < c.getContainerSize(); i++) if (LEAKY.containsKey(name(c.getItem(i)))) return true;
        return false;
    }

    private static void shower(ServerLevel l, BlockPos p) {
        UraniumReactor.sink(l, p, SHOWER_CAP);
        CompoundTag t = UraniumReactor.data(l, p);
        if (t == null) return;
        if (!UraniumWorkshops.free(l, p)) { UraniumReactor.set(l, p, "active", false); return; }
        boolean on = false;
        double water = UraniumReactor.num(t, "rcWater");
        if (water >= SHOWER_WATER) for (ServerPlayer sp : l.getEntitiesOfClass(ServerPlayer.class, new AABB(p.getX() - 0.3, p.getY() - 3, p.getZ() - 0.3, p.getX() + 1.3, p.getY(), p.getZ() + 1.3))) {
            on = true;
            double dose = sp.getData(UraniumRadiation.DOSE);
            if (dose > 0) sp.setData(UraniumRadiation.DOSE, Math.max(0, dose - SHOWER_DOSE));
            sp.clearFire();
        }
        UraniumReactor.set(l, p, "active", on);
        if (!on) return;
        t.putDouble("rcWater", water - SHOWER_WATER);
        UraniumVfx.puffs(l, ParticleTypes.FALLING_WATER, p.getX() + 0.5, p.getY() - 0.05, p.getZ() + 0.5, 26, 0.28, 0.02, 0.28, 0);
        UraniumVfx.puffs(l, ParticleTypes.SPLASH, p.getX() + 0.5, p.getY() - 1.9, p.getZ() + 0.5, 10, 0.3, 0.1, 0.3, 0.05);
        if (l.getGameTime() % 20 == 0) UraniumReactor.sound(l, p, "minecraft:weather.rain", SoundSource.BLOCKS, 0.35f, 1.5f);
    }

    // ================================================================== radiation (appele par UraniumRadiation)
    static String name(ItemStack s) {
        if (s.isEmpty()) return "";
        var id = BuiltInRegistries.ITEM.getKey(s.getItem());
        return UraniumReactor.MODID.equals(id.getNamespace()) ? id.getPath() : "";
    }

    /** Dechets ranges dans un coffre ordinaire et futs qui fuient, autour d'un joueur. */
    static double storage(ServerLevel l, BlockPos at) {
        double r = 0;
        int range = (int) Math.max(CHEST_RANGE, LEAK_RANGE);
        for (int cx = at.getX() - range >> 4; cx <= at.getX() + range >> 4; cx++) for (int cz = at.getZ() - range >> 4; cz <= at.getZ() + range >> 4; cz++) {
            LevelChunk c = l.getChunkSource().getChunkNow(cx, cz);
            if (c == null) continue;
            for (BlockEntity be : c.getBlockEntities().values()) {
                if (!(be instanceof Container box) || !be.getBlockPos().closerThan(at, range)) continue;
                double d = Math.sqrt(be.getBlockPos().distSqr(at));
                String id = UraniumGrid.path(be.getBlockState());
                if (id.equals("waste_cask")) {
                    if (UraniumReactor.is(be.getBlockState(), "leaking")) r += CASK_LEAK * (1 - d / LEAK_RANGE);
                } else if (id.isEmpty() && d < CHEST_RANGE) { // les machines du mod sont blindees
                    double w = 0;
                    for (int i = 0; i < box.getContainerSize(); i++) {
                        ItemStack s = box.getItem(i);
                        Double k = s.isEmpty() ? null : LEAKY.get(name(s));
                        if (k != null) w += k * Math.sqrt(s.getCount());
                    }
                    r += w * CHEST_SHARE * (1 - d / CHEST_RANGE);
                }
            }
        }
        return r;
    }

    /** Ce que l'iode laisse passer : 0,5 pendant l'effet, sinon 1. */
    static double iodine(ServerPlayer p) { return p.getPersistentData().getLongOr("uranium_iodine", 0) > p.level().getGameTime() ? IODINE_CUT : 1; }

    static boolean dosimeter(ServerPlayer p) {
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (name(p.getInventory().getItem(i)).equals("dosimeter")) return true;
        return false;
    }

    public record Dose(float rate, float dose, float fallout, int flags) implements CustomPacketPayload {
        public static final Type<Dose> TYPE = new Type<>(UraniumReactor.id("dose"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Dose> CODEC = StreamCodec.composite(ByteBufCodecs.FLOAT, Dose::rate, ByteBufCodecs.FLOAT, Dose::dose,
                ByteBufCodecs.FLOAT, Dose::fallout, ByteBufCodecs.VAR_INT, Dose::flags, Dose::new);
        @Override public Type<Dose> type() { return TYPE; }
    }

    private static final Map<UUID, Dose> SENT = new HashMap<>();

    /** Une fois par seconde : dosimetre et ciel de cendre du joueur. */
    static void report(ServerPlayer p, double rate, double dose) {
        boolean worn = dosimeter(p);
        ServerLevel l = (ServerLevel) p.level();
        double fall = UraniumMeltdown.fallout(l, p.blockPosition());
        Dose d = new Dose(worn ? (float) rate : 0, worn ? (float) dose : 0, (float) fall, (worn ? 1 : 0) | (iodine(p) < 1 ? 2 : 0));
        if (!d.equals(SENT.put(p.getUUID(), d)) || p.tickCount % 200 == 0) PacketDistributor.sendToPlayer(p, d);
        if (worn && rate > 1) l.playSound(null, p.blockPosition(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 0.25f, rate > 4 ? 1.9f : 1.5f);
    }

    // ================================================================== clics
    @SubscribeEvent
    public static void eat(PlayerInteractEvent.RightClickItem e) {
        if (!name(e.getItemStack()).equals("iodine_tablets")) return;
        Player p = e.getEntity();
        if (p.getCooldowns().isOnCooldown(e.getItemStack())) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(p instanceof ServerPlayer sp)) return;
        double dose = sp.getData(UraniumRadiation.DOSE);
        sp.setData(UraniumRadiation.DOSE, Math.max(0, dose - IODINE_DOSE));
        sp.getPersistentData().putLong("uranium_iodine", sp.level().getGameTime() + IODINE_TICKS);
        sp.getCooldowns().addCooldown(e.getItemStack(), IODINE_WAIT);
        e.getItemStack().consume(1, sp);
        sp.level().playSound(null, sp.blockPosition(), SoundEvents.GENERIC_EAT.value(), SoundSource.PLAYERS, 0.7f, 1.4f);
        sp.sendOverlayMessage(Component.literal("§aIodine: half the radiation for 2 minutes."));
    }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOW)
    public static void useCask(PlayerInteractEvent.RightClickBlock e) {
        if (e.isCanceled() || !UraniumGrid.path(e.getLevel().getBlockState(e.getPos())).equals("waste_cask")) return;
        ItemStack held = e.getItemStack();
        String id = name(held);
        boolean waste = accepts(id), lead = id.equals("lingotdeplomb");
        if (!waste && !lead && !held.isEmpty()) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l) || !(l.getBlockEntity(e.getPos()) instanceof Container box)) return;
        BlockEntity be = l.getBlockEntity(e.getPos());
        CompoundTag t = be.getPersistentData();
        if (lead) {
            if (integrity(t) >= 100) { p.sendOverlayMessage(Component.literal("§7This cask is in perfect condition.")); return; }
            t.putDouble("integrity", Math.min(100, integrity(t) + REPAIR));
            held.consume(1, p);
            UraniumReactor.set(l, e.getPos(), "leaking", false);
            UraniumReactor.sound(l, e.getPos(), "minecraft:block.anvil.use", SoundSource.BLOCKS, 0.6f, 1.2f);
        } else if (waste) {
            int before = held.getCount();
            for (int i = 0; i < box.getContainerSize() && !held.isEmpty(); i++) {
                ItemStack in = box.getItem(i);
                if (in.isEmpty()) box.setItem(i, held.split(held.getCount()));
                else if (ItemStack.isSameItemSameComponents(in, held)) {
                    int n = Math.min(held.getCount(), in.getMaxStackSize() - in.getCount());
                    in.grow(n);
                    held.shrink(n);
                }
            }
            if (held.getCount() == before) { p.sendOverlayMessage(Component.literal("§eThis cask is full.")); return; }
            UraniumReactor.sound(l, e.getPos(), "minecraft:block.barrel.close", SoundSource.BLOCKS, 0.8f, 0.7f);
        } else if (p.isShiftKeyDown()) {
            for (int i = box.getContainerSize() - 1; i >= 0; i--) if (!box.getItem(i).isEmpty()) {
                ItemStack out = box.removeItemNoUpdate(i);
                if (!p.getInventory().add(out)) p.drop(out, false);
                UraniumReactor.sound(l, e.getPos(), "minecraft:block.barrel.open", SoundSource.BLOCKS, 0.8f, 0.7f);
                break;
            }
        }
        be.setChanged();
        int n = 0;
        for (int i = 0; i < box.getContainerSize(); i++) n += box.getItem(i).getCount();
        double k = integrity(t), w = wear(l, e.getPos());
        String how = n == 0 ? "§7empty" : k <= 0 ? "§cLEAKING, repair it with lead" : w == 0 ? "§asealed for good" : "§eleaks in " + Math.max(1, Math.round(k / w)) + " days here";
        p.sendOverlayMessage(Component.literal("§fWaste cask: " + n + " items §7| §f" + (int) Math.ceil(k) + "% §7| " + how));
    }

    static boolean accepts(String id) { return LEAKY.containsKey(id) || id.equals("vitrified_waste") || id.equals("cooledspentfuelrod") || id.equals("invalidradiferouscapsule"); }

    // ================================================================== client : dosimetre et cendre
    @EventBusSubscriber(modid = UraniumReactor.MODID, value = Dist.CLIENT)
    public static final class Client {
        static float rate, dose, shown;
        static double fallout, target;
        static int flags;

        static void accept(Dose d) {
            rate = d.rate;
            dose = d.dose;
            target = d.fallout;
            flags = d.flags;
        }

        @SubscribeEvent
        public static void tick(ClientTickEvent.Post e) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) { rate = dose = shown = 0; fallout = target = 0; flags = 0; return; }
            if (mc.isPaused()) return;
            fallout += (target - fallout) * 0.05;
            shown += (dose - shown) * 0.15f;
            if (fallout < 0.05) return;
            var r = mc.level.getRandom();
            int n = (int) Math.min(14, 2 + fallout * 3);
            for (int i = 0; i < n; i++) {
                double x = mc.player.getX() + (r.nextDouble() - 0.5) * 36, y = mc.player.getY() + r.nextDouble() * 14 - 3, z = mc.player.getZ() + (r.nextDouble() - 0.5) * 36;
                if (mc.level.canSeeSky(BlockPos.containing(x, y, z))) mc.level.addParticle(r.nextInt(4) == 0 ? ParticleTypes.WHITE_ASH : ParticleTypes.ASH, x, y, z, 0, -0.02, 0);
            }
        }

        @SubscribeEvent
        public static void layers(RegisterGuiLayersEvent e) { e.registerAboveAll(UraniumReactor.id("dosimeter_hud"), Client::hud); }

        static void hud(GuiGraphicsExtractor g, DeltaTracker dt) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null || mc.options.hideGui || mc.screen != null || (flags & 1) == 0 || !UraniumSettings.DOSIMETER.on() || mc.getDebugOverlay().showDebugScreen()) return;
            Font f = mc.font;
            int x = 6, y = 6, w = 92;
            int col = rate <= 0.001 ? 0xFF7CE08A : rate < 1 ? 0xFFE8D860 : rate < 3 ? 0xFFFFA030 : 0xFFFF4A3A;
            g.fill(x, y, x + w, y + 27, 0xFF0B0D10);
            g.fill(x + 1, y + 1, x + w - 1, y + 26, 0xE0232A32);
            g.fill(x + 3, y + 3, x + w - 3, y + 15, 0xFF10170F);
            g.text(f, "☢ " + String.format(java.util.Locale.ROOT, "%.2f", rate) + " rad/s", x + 6, y + 5, col, false);
            int full = w - 8;
            g.fill(x + 4, y + 18, x + 4 + full, y + 23, 0xFF0B0D10);
            double k = Mth.clamp(shown / 1000, 0, 1);
            int bar = shown < 100 ? 0xFF7CE08A : shown < 250 ? 0xFFE8D860 : shown < 650 ? 0xFFFFA030 : 0xFFFF4A3A;
            g.fill(x + 4, y + 18, x + 4 + (int) (full * k), y + 23, bar);
            for (int s : new int[]{100, 250, 450, 650, 850}) g.fill(x + 4 + full * s / 1000, y + 18, x + 5 + full * s / 1000, y + 23, 0x90FFFFFF);
            if ((flags & 2) != 0) { g.fill(x, y + 29, x + w, y + 41, 0xE0232A32); g.text(f, "Iodine: -50 %", x + 6, y + 31, 0xFFC08CFF, false); }
        }
    }

}
