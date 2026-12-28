package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.mojang.serialization.Codec;

import net.mcreator.uranium.entity.YlemEntity;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The First Second : la dimension du boss ultime (elements MCreator FirstSecond + biome FirstVoid). Code personnalise verrouille.
 *
 *  - Chaque boss laisse une essence (essence). Les six donnent la Primordial Quintessence ; avec tous les metaux du mod, le Singularity Seed.
 *  - Horizon Gate : un rectangle complet de Horizon Frames (5 x 7 a l'interieur, 28 blocs) et un clic droit dessus avec la Horizon Key. Le cadre s'allume bloc
 *    par bloc, six eclairs le frappent (Ignition), puis UraniumBossPortal dessine la porte. Elle reste ouverte tant que le cadre est entier, meme apres un
 *    redemarrage (OPENED) ; un second clic la referme. S'il manque des blocs, leurs places brillent.
 *  - Axis, la lame de Ylem : pluie d'etoiles et horizon des evenements ; sa faux (axis_scythe) : moisson et tombes ; l'epee du geant (axis_dawn) : mur de lumiere et boule blanche (onBlade).
 *  - Temple : temple(x, y, z) donne chaque bloc ; la feature « uranium:first_second_terrain » le pose. Arene plate de rayon RADIUS, autel au centre.
 *  - Invocation (Rite) : le germe pose sur l'autel monte, les six piliers s'allument, puis Ylem nait. Tous morts : le germe revient sur l'autel.
 *  - Mort : affaires et experience retournent la d'ou le joueur est parti (regles de UraniumArenas).
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumGenesis {
    static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION, id("first_second"));
    static final int FLOOR = 64, GATE = 0xB08CFF;
    static final double RADIUS = 36;
    static final Vec3 CENTER = new Vec3(0.5, FLOOR, 0.5), ENTRY = new Vec3(0.5, FLOOR, 57.5), RIFT = new Vec3(0.5, FLOOR, 65.5);
    static final BlockPos ALTAR = new BlockPos(0, FLOOR, 0);
    static final String HORIZON = "horizon_key", SEED = "singularity_seed", ALTAR_ID = "genesis_altar", FRAME = "horizon_frame", BLADE = "axis_blade", SCYTHE = "axis_scythe", DAWN = "axis_dawn";

    static Identifier id(String s) { return Identifier.fromNamespaceAndPath(UraniumBosses.MODID, s); }
    static boolean in(Level l) { return l.dimension().equals(KEY); }
    static Block block(String s) { return BuiltInRegistries.BLOCK.getValue(id(s)); }
    static void say(ServerPlayer p, String s) { p.sendOverlayMessage(Component.literal(s).withStyle(ChatFormatting.LIGHT_PURPLE)); }

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.FEATURE, id("first_second_terrain"), Terrain::new);
        e.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, id("horizon_gates"), () -> OPENED);
    }

    // ================================================================== essences
    /** Materiau propre a chaque boss, et combien par joueur (2026-12-27). Uriel et Ylem donnent le leur dans leur propre code. */
    static final Map<String, Map.Entry<String, Integer>> RELIC = Map.of("donar", Map.entry("thunder_coil", 3), "vaelkor", Map.entry("knight_plate", 4), "orlogar", Map.entry("eternal_escapement", 2), "vesper", Map.entry("silent_extract", 3), "rufus", Map.entry("critical_shard", 3));

    /** Une essence par joueur present, comme l'arme du boss, et le materiau du boss. */
    static void essence(UraniumBosses.Fight f) {
        UraniumForge.Kind k = UraniumForge.of(f.b);
        if (k == null || k == UraniumForge.YLEM || k == UraniumForge.BAKEL) return; // Uriel la donne dans UraniumUriel.rewards
        int n = 0;
        for (ServerPlayer p : f.l.players()) if (p.distanceToSqr(f.b) < 80 * 80 && !p.isSpectator()) { n++; UraniumRelics.award(p, k.id); }
        f.loot(k.id + "_essence", Math.max(1, n));
        Map.Entry<String, Integer> r = RELIC.get(k.id);
        if (r != null) f.loot(r.getKey(), r.getValue() * Math.max(1, n));
    }

    // ================================================================== temple
    /** Centre du pilier i, au sol : 0 au nord, sens des aiguilles, dans l'ordre des boss. */
    static Vec3 pillar(int i, Vec3 o) { double a = Math.toRadians(i * 60 + 30); return o.add(Math.sin(a) * 30, 0, -Math.cos(a) * 30); }

    static BlockState st(Block b) { return b.defaultBlockState(); }
    static double hash(int x, int z, int s) { return UraniumGroundZero.hash(x, z, s); }
    static double noise(double x, double z, int s) { return UraniumGroundZero.noise(x, z, s); }

    /** Lumiere et pierre de chaque boss. */
    static BlockState light(int i) { return st(switch (i) { case 0 -> Blocks.SHROOMLIGHT; case 1 -> Blocks.SEA_LANTERN; case 2 -> Blocks.VERDANT_FROGLIGHT; case 3 -> Blocks.PEARLESCENT_FROGLIGHT; case 4 -> Blocks.REDSTONE_BLOCK; default -> Blocks.OCHRE_FROGLIGHT; }); }
    static BlockState stone(int i, double h) { return st(switch (i) { case 0 -> h < 0.3 ? Blocks.MAGMA_BLOCK : Blocks.POLISHED_BLACKSTONE_BRICKS; case 1 -> h < 0.3 ? Blocks.WAXED_OXIDIZED_COPPER : Blocks.WAXED_COPPER_BLOCK; case 2 -> h < 0.3 ? Blocks.GOLD_BLOCK : Blocks.DARK_PRISMARINE; case 3 -> h < 0.3 ? Blocks.AMETHYST_BLOCK : Blocks.PURPUR_BLOCK; case 4 -> h < 0.3 ? Blocks.RED_NETHER_BRICKS : Blocks.NETHERITE_BLOCK; default -> h < 0.3 ? Blocks.CHISELED_QUARTZ_BLOCK : Blocks.QUARTZ_BRICKS; }); }
    static BlockState dark(int x, int y, int z) { double h = hash(x + y * 7, z - y * 3, 11); return st(h < 0.10 ? Blocks.GILDED_BLACKSTONE : h < 0.24 ? Blocks.OBSIDIAN : h < 0.36 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICKS); }

    // eclats d'ile qui flottent autour : x, y, z, rayon
    static final int[][] ROCKS = {{-58, 58, -22, 5}, {-50, 78, 34, 3}, {61, 70, 12, 5}, {54, 52, -40, 6}, {-34, 90, -58, 4}, {36, 96, -52, 3}, {-70, 82, 6, 3}, {72, 88, -18, 3}, {-26, 48, 62, 4}, {30, 54, 70, 5}, {-20, 74, -70, 3}, {18, 60, -72, 4}};

    static BlockState temple(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z), deg = (Math.toDegrees(Math.atan2(x, -z)) + 360) % 360, h = hash(x, z * 31 + y, 5);
        if (y <= 63) { // le sol, et dessous une ile qui s'effile
            double edge = 41 + noise(x / 7.0, z / 7.0, 8) * 2 - 1;
            if (r < edge) {
                double deep = (edge - r) * 0.72 * (0.55 + 0.9 * noise(x / 9.0, z / 9.0, 9)) + 3;
                if (y == 63) return floor(x, z, r, deg, h);
                if (63 - y <= deep) return y > 60 ? dark(x, y, z) : st(h < 0.06 ? Blocks.CRYING_OBSIDIAN : h < 0.11 ? Blocks.AMETHYST_BLOCK : h < 0.45 ? Blocks.OBSIDIAN : Blocks.BLACKSTONE);
            }
            double q = Math.hypot(x, z - 60); // place d'arrivee
            if (q < 10.3 && 63 - y <= (10.3 - q) * 0.6 + 1.5) return y == 63 ? q > 8.6 && q < 9.6 ? st(Blocks.GOLD_BLOCK) : q < 1.6 ? st(Blocks.PEARLESCENT_FROGLIGHT) : dark(x, y, z) : st(Blocks.OBSIDIAN);
            if (z > 38 && z < 53 && Math.abs(x) <= 4) { // passerelle en arc
                int thick = 2 + (int) Math.round(4 * Math.pow((z - 45.5) / 7, 2));
                if (63 - y < thick) return y == 63 ? Math.abs(x) == 4 ? st(Blocks.GOLD_BLOCK) : x == 0 && z % 3 == 0 ? st(Blocks.OCHRE_FROGLIGHT) : dark(x, y, z) : st(Blocks.POLISHED_BLACKSTONE);
            }
        }
        if (y > 63) {
            int up = y - FLOOR;
            for (int i = 0; i < 6; i++) { // six colosses, un par boss
                Vec3 c = pillar(i, Vec3.ZERO);
                double dx = Math.abs(x - c.x), dz = Math.abs(z - c.z), d = Math.max(dx, dz);
                if (d > 2.6) continue;
                if (up == 0 || up == 9) return d < 2.5 ? st(up == 0 ? Blocks.POLISHED_BLACKSTONE : Blocks.GOLD_BLOCK) : null;
                if (up < 9) return d < 1.5 ? dx < 0.6 && up > 1 && up < 8 || dz < 0.6 && up > 1 && up < 8 ? (d > 1 ? light(i) : stone(i, h)) : stone(i, h) : null;
                if (up == 10) return d < 1.5 ? light(i) : null;
                if (up == 11) return d < 0.6 ? light(i) : null;
            }
            boolean gate = z > 0 && Math.abs(x) <= 5;
            if (r > 36.6 && r < 40.6) { // colonnade et couronne en ruine
                int k = (int) Math.round(deg / 15) % 24;
                double off = Math.abs(Mth.wrapDegrees(deg - k * 15)) * Math.PI / 180 * r, rad = Math.abs(r - 38.6), d = Math.hypot(off, rad);
                int tall = hash(k, 2, 21) < 0.28 ? 6 + (int) (hash(k, 3, 21) * 8) : 17;
                if (k != 12 && !gate) {
                    if (up < tall && d < 1.35) return up == 0 || up == 16 ? st(Blocks.GOLD_BLOCK) : up % 6 == 3 && d > 0.9 ? st(Blocks.CHISELED_POLISHED_BLACKSTONE) : dark(x, y, z);
                    if (up == 0 && d < 2.0) return st(Blocks.POLISHED_BLACKSTONE);
                    if (up >= 17 && up <= 19 && tall == 17 && rad < 1.6 && off < 4.2 + noise(deg, up, 22) * 2) return up == 18 && rad < 0.8 && off % 2 < 1 ? st(Blocks.OCHRE_FROGLIGHT) : up == 19 ? st(Blocks.GOLD_BLOCK) : dark(x, y, z);
                }
            }
            if (z >= 39 && z <= 43) { // porte monumentale, au bout de la passerelle
                int a = Math.abs(x);
                if (a >= 5 && a <= 8 && up < 22) return up % 7 == 0 ? st(Blocks.GOLD_BLOCK) : a == 6 && z == 43 && up % 7 == 4 ? st(Blocks.PEARLESCENT_FROGLIGHT) : dark(x, y, z);
                if (a <= 10 && up >= 18 && up <= 21 && z >= 40 && z <= 42) return up == 21 ? st(Blocks.GOLD_BLOCK) : up == 19 && z == 42 && a % 3 == 0 && a <= 6 ? light(Math.min(5, (x + 6) / 3 + (x > 0 ? 1 : 0))) : dark(x, y, z);
                if (up >= 22 && up <= 26 && z == 41 && a <= 10 - (up - 21) * 2) return a == 0 && up < 25 ? st(Blocks.OCHRE_FROGLIGHT) : dark(x, y, z);
            }
            double w = Math.hypot(x, y - 86) - 20, v = Math.abs(z + 47); // le grand anneau brise, face a la singularite
            if (w * w + v * v < 5.6) {
                double an = (Math.toDegrees(Math.atan2(x, y - 86)) + 360) % 360;
                if (an > 28 && an < 52 || an > 292 && an < 304) return null;
                return w < -1.4 ? st(an % 12 < 5 ? Blocks.OCHRE_FROGLIGHT : Blocks.GOLD_BLOCK) : dark(x, y, z);
            }
        }
        for (int[] k : ROCKS) { double q = Math.sqrt((x - k[0]) * (x - k[0]) + (z - k[2]) * (z - k[2]) + Math.pow((y - k[1]) * (y > k[1] ? 2.2 : 0.8), 2)); if (q < k[3] - noise(x * 0.6, z * 0.6 + y, 23)) return st(h < 0.08 ? Blocks.CRYING_OBSIDIAN : h < 0.5 ? Blocks.OBSIDIAN : Blocks.BLACKSTONE); }
        return null;
    }

    /** Dallage : six rayons aux couleurs des boss, cercles d'or, une orbite de lumiere. */
    static BlockState floor(int x, int z, double r, double deg, double h) {
        if (r < 1.7) return st(Blocks.CRYING_OBSIDIAN);
        if (r < 2.9 || r >= 11.5 && r < 12.5 || r >= 35.4 && r < 36.3) return st(Blocks.GOLD_BLOCK);
        double s = ((deg - 30) % 60 + 60) % 60, off = Math.min(s, 60 - s) * Math.PI / 180 * r;
        int i = Math.floorMod((int) Math.round((deg - 30) / 60), 6);
        if (r < 27 && off < 0.6) return r % 5 < 3.4 ? light(i) : st(Blocks.GOLD_BLOCK);
        if (r < 27 && off < 1.5) return st(Blocks.POLISHED_BLACKSTONE);
        if (r >= 22.6 && r < 23.5) return deg % 10 < 5 ? st(Blocks.PEARLESCENT_FROGLIGHT) : st(Blocks.OBSIDIAN);
        if (r >= 17.5 && r < 18.4 && h < 0.8) return st(Blocks.GILDED_BLACKSTONE);
        double n = noise(x * 0.2, z * 0.2, 14);
        return st(h < 0.08 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : r > 36.3 ? Blocks.POLISHED_BLACKSTONE_BRICKS : n > 0.62 ? Blocks.OBSIDIAN : n > 0.4 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE);
    }

    static final class Terrain extends Feature<NoneFeatureConfiguration> {
        Terrain() { super(NoneFeatureConfiguration.CODEC); }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
            WorldGenLevel l = c.level();
            int x0 = c.origin().getX() & ~15, z0 = c.origin().getZ() & ~15;
            if (Math.abs(x0 + 8) > 96 || Math.abs(z0 + 8) > 96) return false;
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            for (int x = x0; x < x0 + 16; x++) for (int z = z0; z < z0 + 16; z++) for (int y = 24; y <= 110; y++) {
                BlockState s = temple(x, y, z);
                if (s != null) l.setBlock(p.set(x, y, z), s, 2);
            }
            return true;
        }
    }

    // ================================================================== portail
    static final int W = 5, H = 7;

    /** low : le coin interieur en bas ; axis : le sens de la largeur. */
    record Frame(BlockPos low, Direction.Axis axis) {
        BlockPos at(int u, int v) { return axis == Direction.Axis.X ? low.offset(u, v, 0) : low.offset(0, v, u); }
        Vec3 foot() { return Vec3.atBottomCenterOf(at(W / 2, 0)); }
        String key() { return low.getX() + " " + low.getY() + " " + low.getZ() + " " + axis.getName(); }
        static Frame of(String s) { String[] q = s.split(" "); return new Frame(new BlockPos(Integer.parseInt(q[0]), Integer.parseInt(q[1]), Integer.parseInt(q[2])), q[3].equals("x") ? Direction.Axis.X : Direction.Axis.Z); }

        /** Le tour du cadre, du bas vers le haut, un cote apres l'autre. */
        List<BlockPos> rim() {
            List<BlockPos> o = new ArrayList<>();
            for (int d = 0; d <= W / 2 + 1; d++) { o.add(at(W / 2 - d, -1)); if (d > 0) o.add(at(W / 2 + d, -1)); }
            for (int v = 0; v < H; v++) { o.add(at(-1, v)); o.add(at(W, v)); }
            for (int d = W / 2 + 1; d >= 0; d--) { o.add(at(W / 2 - d, H)); if (d > 0) o.add(at(W / 2 + d, H)); }
            return o;
        }

        List<BlockPos> missing(Level l) { Block b = block(FRAME); return rim().stream().filter(p -> !l.getBlockState(p).is(b)).toList(); }
        boolean empty(Level l) { for (int u = 0; u < W; u++) for (int v = 0; v < H; v++) if (!l.getBlockState(at(u, v)).isAir()) return false; return true; }
        boolean whole(Level l) { return missing(l).isEmpty() && empty(l); }
    }

    /** Le cadre le plus complet qui passe par ce bloc. */
    static Frame find(Level l, BlockPos p) {
        Frame best = null;
        int least = 99;
        for (Direction.Axis a : new Direction.Axis[]{Direction.Axis.X, Direction.Axis.Z}) for (int u = -1; u <= W; u++) for (int v = -1; v <= H; v++) {
            if (u >= 0 && u < W && v >= 0 && v < H) continue;
            Frame f = new Frame(a == Direction.Axis.X ? p.offset(-u, -v, 0) : p.offset(0, -v, -u), a);
            int n = f.missing(l).size();
            if (n < least) { least = n; best = f; }
        }
        return best;
    }

    /** Portes ouvertes de ce monde, gardees dans la sauvegarde. */
    static final AttachmentType<List<String>> OPENED = AttachmentType.<List<String>>builder(() -> List.of()).serialize(Codec.STRING.listOf().fieldOf("gates")).build();
    static final List<Ignition> LIT = new ArrayList<>();

    static void remember(ServerLevel l, Frame f, boolean open) {
        List<String> t = new ArrayList<>(l.getData(OPENED));
        t.remove(f.key());
        if (open) t.add(f.key());
        l.setData(OPENED, List.copyOf(t));
    }

    static boolean near(ServerLevel l, Vec3 p) { return l.players().stream().anyMatch(q -> q.position().distanceToSqr(p) < 96 * 96); }

    static void open(ServerLevel l, Frame f, boolean slow) {
        UraniumBossPortal.open(l, f.foot(), f.axis == Direction.Axis.X ? 0 : 90, GATE, UraniumBossPortal.STYLE_YLEM, () -> l.isLoaded(f.low) && near(l, f.foot()) && l.getData(OPENED).contains(f.key()) && f.whole(l), q -> arrive(q, f.foot()));
        UraniumBossPortal.Gate g = UraniumBossPortal.GATES.getLast();
        g.hint = "The way to the First Second is open. Step into the gate.";
        if (!slow) g.t = UraniumBossPortal.READY + 1;
    }

    /** L'allumage : le cadre prend vie bloc par bloc, les six couleurs tombent du ciel, le silence, puis la dechirure. */
    static final class Ignition {
        static final int STRIKE = 62, HUSH = 116, TEAR = 130;
        final ServerLevel l;
        final Frame f;
        final List<BlockPos> rim;
        int t;
        Ignition(ServerLevel l, Frame f) { this.l = l; this.f = f; rim = f.rim(); }

        /** false : termine. */
        boolean tick() {
            Vec3 foot = f.foot(), c = foot.add(0, H / 2.0, 0), side = f.axis == Direction.Axis.X ? new Vec3(1, 0, 0) : new Vec3(0, 0, 1);
            if (t % 10 == 0 && !f.whole(l)) { UraniumBosses.fx(l, UraniumBosses.IMPLODE, c, 5, 0, 0, 14, GATE); UraniumBosses.sound(l, c, "block.beacon.deactivate", 3, 0.6f); return false; }
            if (t == 0) { UraniumBosses.sound(l, foot, "block.end_portal_frame.fill", 4, 0.5f); UraniumBosses.fx(l, UraniumBosses.CIRCLE, foot, 8, 0, 0, TEAR, GATE); }
            if (t % 2 == 0 && t / 2 < rim.size()) {
                Vec3 p = Vec3.atCenterOf(rim.get(t / 2));
                UraniumBosses.fx(l, UraniumBosses.SPHERE, p, 0.4, 1.5, 0, 12, 0xFFD98A);
                UraniumVfx.puffs(l, ParticleTypes.END_ROD, p.x, p.y, p.z, 8, 0.4, 0.4, 0.4, 0.05);
                UraniumBosses.sound(l, p, "block.amethyst_block.chime", 3, 0.5f + t / 56f);
                UraniumBosses.sound(l, p, "block.respawn_anchor.charge", 1, 0.5f + t / 70f);
            }
            for (int i = 0; i < 6; i++) if (t == STRIKE + i * 8) { // un eclair par boss, aux coins et aux flancs
                Vec3 p = c.add(side.scale(i % 2 == 0 ? -3 : 3)).add(0, (i / 2 - 1) * 4, 0);
                int k = UraniumYlem.MASKS[i].color();
                for (int j = 0; j < 3; j++) UraniumBosses.bolt(l, p.add(l.getRandom().nextDouble() * 14 - 7, 46, l.getRandom().nextDouble() * 14 - 7), p, 12, j == 0 ? 0xF8F4FF : k);
                UraniumBosses.fx(l, UraniumBosses.SPHERE, p, 0.5, 4, 0, 12, k);
                UraniumBosses.fx(l, UraniumBosses.RING, foot, 1, 14, 1.4, 16, k);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, foot, 0.5 + i * 0.12, 0, 0, 12, 0);
                UraniumBosses.sound(l, p, "entity.lightning_bolt.thunder", 5, 0.6f + i * 0.08f);
                UraniumBosses.sound(l, p, "entity.lightning_bolt.impact", 4, 0.6f);
            }
            if (t == STRIKE + 40) { UraniumBosses.fx(l, UraniumBosses.LIFT, foot, 9, 1, 0, 30, GATE); UraniumBosses.fx(l, UraniumBosses.IMPLODE, c, 18, 0, 0, 28, 0xF8F4FF); }
            if (t == HUSH) { UraniumBosses.fx(l, UraniumBosses.BLACKOUT, c, 0.85, 0, 0, 24, 0); UraniumBosses.sound(l, c, "entity.breeze.inhale", 5, 0.4f); }
            if (t == TEAR) {
                UraniumBosses.fx(l, UraniumBosses.FLASH, c, 0.8, 0, 0, 20, 0xF8F4FF);
                UraniumBosses.fx(l, UraniumBosses.PILLAR, foot, 3, 90, 0, 60, GATE);
                for (int i = 0; i < 6; i++) UraniumBosses.fx(l, UraniumBosses.SPHERE, c, 1, 7 + i * 3, 0, 14 + i * 4, UraniumYlem.MASKS[i].color());
                UraniumBosses.fx(l, UraniumBosses.SHAKE, foot, 1.8, 0, 0, 34, 0);
                UraniumBosses.sound(l, c, "block.end_portal.spawn", 5, 0.5f);
                remember(l, f, true);
                open(l, f, true);
                return false;
            }
            t++;
            return true;
        }
    }

    /** Fait vivre les allumages, et rouvre les portes deja gagnees quand quelqu'un revient (ou apres un redemarrage). */
    @SubscribeEvent
    public static void onLevel(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        if (!LIT.isEmpty()) LIT.removeIf(i -> i.l == l && !i.tick());
        if (l.getGameTime() % 20 != 0 || !l.hasData(OPENED)) return;
        for (String s : l.getData(OPENED)) {
            Frame f = Frame.of(s);
            if (!l.isLoaded(f.low) || !near(l, f.foot())) continue;
            if (!f.whole(l)) remember(l, f, false);
            else if (UraniumBossPortal.GATES.stream().noneMatch(g -> g.l == l && g.at.equals(f.foot()))) open(l, f, false);
        }
    }

    @SubscribeEvent
    public static void onUseBlock(PlayerInteractEvent.RightClickBlock e) {
        ItemStack s = e.getItemStack();
        boolean altar = e.getLevel().getBlockState(e.getPos()).is(block(ALTAR_ID)), key = UraniumBosses.holds(s, HORIZON);
        if (!key && !(altar && !e.getEntity().isSecondaryUseActive())) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getLevel() instanceof ServerLevel l) || !(e.getEntity() instanceof ServerPlayer p) || p.isSpectator()) return;
        if (altar) { offer(l, p, s); return; }
        light(l, p, e.getPos());
    }

    static void light(ServerLevel l, ServerPlayer p, BlockPos at) {
        if (in(l)) { say(p, "A rift already leads home."); return; }
        if (l.getServer().getLevel(KEY) == null) { say(p, "The First Second is missing from this world."); return; }
        if (!l.getBlockState(at).is(block(FRAME))) { say(p, "Use it on a gate of Horizon Frames: 5 wide and 7 high inside."); return; }
        Frame f = find(l, at);
        List<BlockPos> gaps = f.missing(l);
        if (!gaps.isEmpty()) { // montre ou poser les blocs qui manquent
            for (BlockPos q : gaps) for (int i = 0; i < 6; i++) UraniumVfx.puffs(l, p, ParticleTypes.END_ROD, true, true, q.getX() + 0.5, q.getY() + 0.5, q.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0.005);
            say(p, gaps.size() + (gaps.size() == 1 ? " Horizon Frame is missing, where it glows." : " Horizon Frames are missing, where it glows."));
            return;
        }
        if (!f.empty(l)) { say(p, "The inside of the gate must be empty."); return; }
        if (LIT.stream().anyMatch(i -> i.l == l && i.f.equals(f))) return;
        if (l.getData(OPENED).contains(f.key())) { remember(l, f, false); say(p, "The gate closes."); UraniumBosses.sound(l, f.foot(), "block.beacon.deactivate", 3, 0.5f); return; }
        LIT.add(new Ignition(l, f));
    }

    static void arrive(ServerPlayer p, Vec3 gate) {
        ServerLevel from = (ServerLevel) p.level(), g = from.getServer().getLevel(KEY);
        if (g == null) return;
        // on reviendra devant le portail, pas dedans
        Vec3 out = p.position().subtract(new Vec3(p.getLookAngle().x, 0, p.getLookAngle().z).normalize().scale(2.2));
        p.getPersistentData().put(UraniumArenas.HOME, UraniumArenas.tag(from, from.noCollision(p, p.getBoundingBox().move(out.subtract(p.position()))) ? out : p.position()));
        int n = g.players().size();
        p.stopRiding();
        p.teleport(new TeleportTransition(g, ENTRY.add(((n % 5) - 2) * 1.4, 0, 0), Vec3.ZERO, 180, 0, TeleportTransition.DO_NOTHING));
        p.fallDistance = 0;
        if (fight(g) == null && rite == null) UraniumCinematics.send(p, new UraniumCinematics.Scene(UraniumCinematics.ARRIVE_ZERO, CENTER.x, CENTER.y, CENTER.z, -1, 170, 0, GATE));
        UraniumBosses.later(30, () -> { if (p.level() == g) UraniumBosses.toPlayer(p, UraniumBosses.TITLE, p.position(), 50, 0, 0, 100, 0xD8C4FF); });
    }

    // ================================================================== Axis, entre les mains d'un joueur
    @SubscribeEvent
    public static void onBlade(PlayerInteractEvent.RightClickItem e) {
        ItemStack s = e.getItemStack();
        Player p = e.getEntity();
        boolean scythe = UraniumBosses.holds(s, SCYTHE), dawn = UraniumBosses.holds(s, DAWN);
        if (e.getHand() != InteractionHand.MAIN_HAND || !scythe && !dawn && !UraniumBosses.holds(s, BLADE) || p.getCooldowns().isOnCooldown(s)) return;
        boolean hole = p.isSecondaryUseActive();
        p.getCooldowns().addCooldown(s, !hole ? 120 : dawn ? 400 : scythe ? 280 : 300);
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        p.swing(InteractionHand.MAIN_HAND);
        if (!(p.level() instanceof ServerLevel l)) return;
        s.hurtAndBreak(hole ? 4 : 2, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        Vec3 eye = p.getEyePosition(), hit = l.clip(new net.minecraft.world.level.ClipContext(eye, eye.add(p.getLookAngle().scale(32)), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p)).getLocation();
        Vec3 c = new Vec3(hit.x, UraniumBosses.ground(l, hit.x, hit.y, hit.z), hit.z);
        if (scythe) { if (hole) graves(l, p, c); else harvest(l, p); }
        else if (dawn) { if (hole) whiteSphere(l, p); else wall(l, p); }
        else if (hole) horizon(l, p, c); else stars(l, p, c);
    }

    static void strike(ServerLevel l, Player p, LivingEntity t, float dmg, Vec3 push) { t.invulnerableTime = 0; UraniumBosses.hurt(l, p, t, dmg, push, 0); }

    /** Faux, clic droit : un tour complet. Chaque cible touchee rend un coeur, six au plus. */
    static void harvest(ServerLevel l, Player p) {
        Vec3 c = p.position();
        for (int i = 0; i < 6; i++) { int k = i; UraniumBosses.later(1 + i, () -> { Vec3 a = c.add(0, 1.1, 0), v = UraniumBosses.dir(p.getYRot() + k * 60).scale(6.2); UraniumBosses.fx(l, UraniumBosses.BEAM, a, v.x, v.y, v.z, 30 << 8 | 4, UraniumYlem.SOUL); }); }
        UraniumBosses.fx(l, UraniumBosses.RING, c, 1, 7, 1.4, 9, UraniumYlem.SOUL);
        UraniumBosses.fx(l, UraniumBosses.SHAKE, c, 0.4, 0, 0, 8, 0);
        UraniumBosses.sound(l, c, "entity.player.attack.sweep", 2, 0.5f);
        UraniumBosses.sound(l, c, "particle.soul_escape", 3, 0.7f);
        int n = 0;
        for (LivingEntity t : UraniumEmpyrean.foes(l, p, new AABB(c, c).inflate(6.5, 3, 6.5))) {
            Vec3 d = t.position().subtract(c).multiply(1, 0, 1);
            if (d.length() > 6.5 + t.getBbWidth() / 2) continue;
            strike(l, p, t, 24, (d.length() < 0.1 ? Vec3.ZERO : d.normalize().scale(0.7)).add(0, 0.3, 0));
            UraniumBosses.parts(l, net.minecraft.core.particles.ParticleTypes.SOUL, t.position().add(0, t.getBbHeight() * 0.6, 0), 8, 0.4, 0.05);
            n++;
        }
        if (n > 0) p.heal(Math.min(12, n * 2));
    }

    /** Faux, accroupi : des pics d'os sortent en trois cercles la ou l'on regarde. */
    static void graves(ServerLevel l, Player p, Vec3 c) {
        java.util.Set<LivingEntity> once = new java.util.HashSet<>();
        UraniumBosses.fx(l, UraniumBosses.CIRCLE, c, 6, 0, 0, 14, UraniumYlem.SOUL);
        UraniumBosses.sound(l, c, "block.bell.use", 3, 0.4f);
        for (int k = 0; k < 3; k++) {
            int ring = k;
            UraniumBosses.later(10 + k * 5, () -> {
                Random rnd = new Random();
                int n = ring == 0 ? 1 : ring * 6;
                for (int i = 0; i < n; i++) { Vec3 q = c.add(UraniumBosses.dir(i * 360f / n + ring * 20).scale(ring * 2.6)), g = new Vec3(q.x, UraniumBosses.ground(l, q.x, q.y, q.z), q.z); UraniumBosses.spike(l, g, Blocks.BONE_BLOCK.defaultBlockState(), 0.8, 2.6 + rnd.nextDouble() * 1.4, rnd.nextDouble() * 6, 0.2, 16, false); UraniumBosses.parts(l, net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, g.add(0, 0.5, 0), 6, 0.4, 0.05); }
                UraniumBosses.sound(l, c, "entity.evoker_fangs.attack", 2, 0.6f);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, c, 0.4, 0, 0, 7, 0);
                for (LivingEntity t : UraniumEmpyrean.foes(l, p, new AABB(c, c).inflate(6.5, 4, 6.5))) if (t.position().subtract(c).horizontalDistance() < 1.4 + ring * 2.6 + t.getBbWidth() / 2 && once.add(t)) strike(l, p, t, 38, new Vec3(0, 0.9, 0));
            });
        }
    }

    /** Epee du geant, clic droit : un mur de lumiere qui s'elargit, aux couleurs de ses six enfants. */
    static void wall(ServerLevel l, Player p) {
        Vec3 d = p.getLookAngle(), from = p.getEyePosition().add(0, -0.4, 0), side = d.cross(new Vec3(0, 1, 0)).lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : d.cross(new Vec3(0, 1, 0)).normalize();
        java.util.Set<LivingEntity> once = new java.util.HashSet<>();
        UraniumBosses.sound(l, p.position(), "entity.player.attack.sweep", 2, 0.5f);
        UraniumBosses.sound(l, p.position(), "entity.warden.sonic_boom", 1, 1.5f);
        for (int i = 0; i < 14; i++) {
            int k = i;
            UraniumBosses.later(1 + i, () -> {
                Vec3 c = from.add(d.scale(1.6 + k * 1.8)), a = c.add(side.scale(1.8 + k * 0.2)), z = c.subtract(side.scale(1.8 + k * 0.2)), v = z.subtract(a);
                UraniumBosses.fx(l, UraniumBosses.BEAM, a, v.x, v.y, v.z, 22 << 8 | 5, k % 2 == 0 ? 0xFFF3D0 : UraniumYlem.MASKS[k / 2 % 6].color());
                for (LivingEntity t : UraniumEmpyrean.foes(l, p, new AABB(a, z).inflate(1.5))) if (once.add(t)) strike(l, p, t, 34, new Vec3(d.x * 0.9, 0.3, d.z * 0.9));
            });
        }
    }

    /** Epee du geant, accroupi : la boule blanche d'ou il est ne. Deux secondes a l'abri dedans, puis tout eclate autour. */
    static void whiteSphere(ServerLevel l, Player p) {
        p.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.RESISTANCE, 50, 4, false, false, true));
        UraniumBosses.sound(l, p.position(), "block.beacon.activate", 2, 0.6f);
        for (int i = 0; i < 40; i++) { int k = i; UraniumBosses.later(1 + i, () -> { if (!p.isAlive() || p.level() != l) return; Vec3 o = p.position().add(0, 1.1, 0); double r = 1.4 + k * 0.05; UraniumBosses.fx(l, UraniumBosses.SPHERE, o, r, r, 0, 3, 0xFFF6E0); if (k % 10 == 0) UraniumBosses.fx(l, UraniumBosses.IMPLODE, o, 9, 0, 0, 12, UraniumYlem.MASKS[k / 10 % 6].color()); }); }
        UraniumBosses.later(42, () -> {
            if (!p.isAlive() || p.level() != l) return;
            Vec3 o = p.position().add(0, 1.1, 0);
            for (int i = 0; i < 6; i++) UraniumBosses.fx(l, UraniumBosses.SPHERE, o, 1, 6 + i, 0, 10 + i * 2, UraniumYlem.MASKS[i].color());
            UraniumBosses.fx(l, UraniumBosses.FLASH, o, 0.35, 0, 0, 8, 0xFFFFFF);
            UraniumBosses.fx(l, UraniumBosses.RING, p.position(), 1, 14, 2, 14, 0xFFF3D0);
            UraniumBosses.fx(l, UraniumBosses.SHAKE, o, 1.1, 0, 0, 14, 0);
            UraniumBosses.sound(l, o, "entity.generic.explode", 3, 0.6f);
            UraniumBosses.sound(l, o, "entity.lightning_bolt.thunder", 2, 1.4f);
            for (LivingEntity t : UraniumEmpyrean.foes(l, p, new AABB(o, o).inflate(10, 6, 10))) { Vec3 d = t.position().subtract(o).multiply(1, 0, 1); if (d.length() < 10 + t.getBbWidth() / 2) strike(l, p, t, 60, (d.length() < 0.1 ? Vec3.ZERO : d.normalize().scale(1.4)).add(0, 0.6, 0)); }
        });
    }

    /** Une etoile par boss, en cercle puis au centre. */
    static void stars(ServerLevel l, Player p, Vec3 c) {
        UraniumBosses.sound(l, p.position(), "block.beacon.power_select", 2, 1.4f);
        for (int i = 0; i < 6; i++) {
            Vec3 q = i == 5 ? c : c.add(UraniumBosses.dir(i * 72).scale(3.2)), g = new Vec3(q.x, UraniumBosses.ground(l, q.x, q.y, q.z), q.z), s = g.add(0, 26, 0);
            int k = UraniumYlem.MASKS[i].color(), wait = 10 + i * 4;
            UraniumBosses.fx(l, UraniumBosses.CIRCLE, g, 2.4, 0, 0, wait, k);
            UraniumBosses.fx(l, UraniumBosses.QUILL, s, 0, -26.0 / wait, 0, wait, k);
            UraniumBosses.later(wait, () -> {
                UraniumBosses.fx(l, UraniumBosses.PILLAR, g, 1.3, 14, 0, 10, k);
                UraniumBosses.fx(l, UraniumBosses.SPHERE, g.add(0, 0.6, 0), 0.4, 3, 0, 9, k);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, g, 0.3, 0, 0, 7, 0);
                UraniumBosses.sound(l, g, "entity.generic.explode", 1.2f, 1.4f);
                for (LivingEntity t : UraniumEmpyrean.foes(l, p, new AABB(g, g).inflate(2.6, 3, 2.6))) { t.invulnerableTime = 0; UraniumBosses.hurt(l, p, t, 13, new Vec3(0, 0.3, 0), 0); }
            });
        }
    }

    /** Horizon des evenements : tout ce qui est a 10 blocs est aspire pendant deux secondes, puis le centre eclate. */
    static void horizon(ServerLevel l, Player p, Vec3 c) {
        Vec3 o = c.add(0, 1.6, 0);
        UraniumBosses.fx(l, UraniumBosses.IMPLODE, o, 10, 0, 0, 40, GATE);
        UraniumBosses.fx(l, UraniumBosses.CIRCLE, c, 5, 0, 0, 40, GATE);
        UraniumBosses.sound(l, c, "entity.breeze.inhale", 3, 0.4f);
        UraniumBosses.sound(l, c, "block.respawn_anchor.charge", 2, 0.5f);
        for (int i = 1; i < 40; i++) UraniumBosses.later(i, () -> { for (LivingEntity t : UraniumEmpyrean.foes(l, p, new AABB(o, o).inflate(10))) if (!UraniumBosses.isBoss(t)) { Vec3 d = o.subtract(t.position().add(0, t.getBbHeight() / 2, 0)); if (d.length() > 0.8) { t.setDeltaMovement(t.getDeltaMovement().scale(0.7).add(d.normalize().scale(0.22))); t.hurtMarked = true; } } });
        UraniumBosses.later(40, () -> {
            UraniumBosses.fx(l, UraniumBosses.SPHERE, o, 0.5, 6, 0, 14, 0xF8F4FF);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, o, 1, 8, 0, 18, GATE);
            UraniumBosses.fx(l, UraniumBosses.RING, c, 0.5, 9, 1.6, 12, GATE);
            UraniumBosses.fx(l, UraniumBosses.SHAKE, c, 0.9, 0, 0, 12, 0);
            UraniumBosses.sound(l, c, "entity.warden.sonic_boom", 2, 0.6f);
            UraniumBosses.sound(l, c, "entity.generic.explode", 2, 0.7f);
            for (LivingEntity t : UraniumEmpyrean.foes(l, p, new AABB(o, o).inflate(5.5))) { Vec3 d = t.position().subtract(c).multiply(1, 0, 1); t.invulnerableTime = 0; UraniumBosses.hurt(l, p, t, 32, (d.length() < 0.1 ? Vec3.ZERO : d.normalize().scale(1.1)).add(0, 0.6, 0), 0); }
        });
    }

    // ================================================================== invocation
    static Rite rite;

    static void offer(ServerLevel l, ServerPlayer p, ItemStack s) {
        if (!UraniumBosses.holds(s, SEED)) { say(p, "It waits for a Singularity Seed."); return; }
        if (!in(l)) { say(p, "It only answers in the Temple of the First Second."); return; }
        if (l.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) { say(p, "Ylem does not wake in peaceful difficulty."); return; }
        if (rite != null || fight(l) != null) return;
        if (!p.isCreative()) s.shrink(1);
        rite = new Rite(l);
    }

    /** Le germe monte, les six piliers le nourrissent (un tous les 18 ticks), silence, puis la naissance. */
    static final class Rite {
        static final int FIRST = 34, STEP = 18, HUSH = 172, BIRTH = 196;
        final ServerLevel l;
        final ItemEntity seed;
        int t;

        Rite(ServerLevel l) {
            this.l = l;
            seed = new ItemEntity(l, CENTER.x, FLOOR + 1.1, CENTER.z, new ItemStack(UraniumBosses.item(SEED)));
            seed.setNeverPickUp();
            seed.setNoGravity(true);
            seed.setUnlimitedLifetime();
            seed.setGlowingTag(true);
            seed.setDeltaMovement(Vec3.ZERO);
            seed.addTag(UraniumBosses.FX_TAG);
            l.addFreshEntity(seed);
            for (ServerPlayer p : l.players()) if (p.isAlive() && !p.isSpectator()) UraniumCinematics.send(p, new UraniumCinematics.Scene(UraniumCinematics.RITE, CENTER.x, CENTER.y, CENTER.z, -1, BIRTH, HUSH, 0xFFE2A0));
        }

        Vec3 heart() { return CENTER.add(0, 1.1 + 8 * Mth.clamp((t - 6) / 120.0, 0, 1), 0); }
        void snd(String s, double v, double pitch) { UraniumBosses.sound(l, CENTER, s, (float) v, (float) pitch); }

        /** false : termine. */
        boolean tick() {
            t++;
            if (l.players().stream().noneMatch(p -> p.isAlive() && !p.isSpectator())) { stop(); return false; }
            Vec3 h = heart();
            seed.setPos(h.x, h.y, h.z);
            seed.setDeltaMovement(Vec3.ZERO);
            if (t == 2) { snd("block.end_portal_frame.fill", 4, 0.5); snd("block.respawn_anchor.charge", 4, 0.5); UraniumBosses.fx(l, UraniumBosses.CIRCLE, CENTER, 3, 0, 0, 40, 0xFFE2A0); UraniumBosses.fx(l, UraniumBosses.LIFT, CENTER, 14, 1, 0, HUSH, 0xFFE2A0); }
            for (int i = 0; i < 6; i++) {
                int at = FIRST + i * STEP, c = UraniumYlem.MASKS[i].color();
                Vec3 p = pillar(i, CENTER), top = p.add(0, 11.6, 0);
                if (t == at) {
                    UraniumBosses.fx(l, UraniumBosses.PILLAR, p, 1.8, 60, 0, 44, c);
                    UraniumBosses.fx(l, UraniumBosses.SPHERE, top, 0.5, 5, 0, 12, c);
                    UraniumBosses.fx(l, UraniumBosses.SHAKE, CENTER, 0.4 + i * 0.1, 0, 0, 12, 0);
                    UraniumBosses.fx(l, UraniumBosses.RING, CENTER, 1, 30, 1, 20, c);
                    snd("block.beacon.activate", 5, 0.6 + i * 0.12);
                    snd(switch (i) { case 0 -> "entity.blaze.shoot"; case 1 -> "entity.lightning_bolt.thunder"; case 2 -> "block.bell.use"; case 3 -> "entity.illusioner.mirror_move"; case 4 -> "entity.warden.heartbeat"; default -> "entity.ender_dragon.flap"; }, 5, 0.6);
                }
                if (t >= at && t < HUSH && (t - at) % 5 == 0) { Vec3 v = h.subtract(top); UraniumBosses.fx(l, UraniumBosses.BEAM, top, v.x, v.y, v.z, 22 << 8 | 7, c); }
            }
            if (t == 142) { UraniumBosses.fx(l, UraniumBosses.IMPLODE, h, 34, 0, 0, 34, 0xF8F4FF); UraniumBosses.fx(l, UraniumBosses.RAYS, h, 14, 0, 0, 34, 0xF8F4FF); }
            if (t > 120 && t < HUSH && t % Math.max(3, (HUSH - t) / 6) == 0) { snd("entity.warden.heartbeat", 6, 0.5 + t / 200.0); UraniumBosses.fx(l, UraniumBosses.SHAKE, CENTER, 0.3 + (t - 120) / 60.0, 0, 0, 7, 0); }
            if (t == HUSH) { UraniumBosses.fx(l, UraniumBosses.BLACKOUT, CENTER, 1, 0, 0, 30, 0x000000); snd("block.beacon.deactivate", 6, 0.4); }
            if (t < BIRTH) return true;
            // le Big Bang
            seed.discard();
            l.setBlock(ALTAR, st(Blocks.AIR), 2 | 16);
            UraniumBosses.fx(l, UraniumBosses.FLASH, CENTER, 1, 0, 0, 40, 0xFFFFFF);
            for (int i = 0; i < 6; i++) UraniumBosses.fx(l, UraniumBosses.SPHERE, h, 1, 16 + i * 6, 0, 18 + i * 5, UraniumYlem.MASKS[i].color());
            UraniumBosses.fx(l, UraniumBosses.RING, CENTER, 1, 60, 6, 34, 0xFFFFFF);
            UraniumBosses.fx(l, UraniumBosses.SHAKE, CENTER, 3, 0, 0, 46, 0);
            for (String s : new String[]{"entity.generic.explode", "entity.lightning_bolt.thunder", "entity.warden.sonic_boom"}) snd(s, 8, 0.4);
            Entity b = BuiltInRegistries.ENTITY_TYPE.getValue(id("ylem")).create(l, EntitySpawnReason.TRIGGERED);
            if (!(b instanceof Mob m)) { refund(l); return false; }
            m.snapTo(CENTER.x, CENTER.y, CENTER.z, 0, 0); // face a la porte
            m.addTag(UraniumBosses.SUMMONED);
            m.setPersistenceRequired();
            l.addFreshEntity(m);
            return false;
        }

        void stop() { seed.discard(); refund(l); }
    }

    /** Le germe revient sur l'autel : on peut retenter. */
    static void refund(ServerLevel l) { UraniumArenas.drop(l, CENTER.add(0, 1.4, 0), new ItemStack(UraniumBosses.item(SEED))); }

    /** Le portail de victoire remplace celui de la place : jamais deux a la fois, jusqu'au depart des joueurs ou au combat suivant. */
    static boolean after;
    static void won(ServerLevel l) { after = true; UraniumBosses.later(60, () -> UraniumBossPortal.open(l, CENTER.add(0, 0, 14), 180, GATE, UraniumBossPortal.STYLE_YLEM, () -> free(l) && !l.players().isEmpty(), UraniumArenas::home)); }

    // ================================================================== vie de la dimension
    static UraniumYlem fight(ServerLevel l) {
        for (Map.Entry<Entity, UraniumBosses.Fight> e : UraniumBosses.FIGHTS.entrySet()) if (e.getValue() instanceof UraniumYlem y && y.lord == null && e.getKey().level() == l && !e.getKey().isRemoved()) return y;
        return null;
    }
    static int alone;
    static boolean free(ServerLevel l) { return rite == null && fight(l) == null; }

    @SubscribeEvent
    public static void onTick(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel l) || !in(l)) return;
        if (rite != null && !rite.tick()) rite = null;
        UraniumYlem f = fight(l);
        // plus personne debout (morts ou partis) : il s'en va tout de suite, avant que le monde ne se decharge, et rend le germe
        alone = f == null || f.atk == UraniumYlem.DEATH || l.players().stream().anyMatch(p -> p.isAlive() && !p.isSpectator()) ? 0 : alone + 1;
        if (alone > 40) {
            alone = 0;
            f.l = l;
            f.giveUp();
            f = null;
        }
        if (l.players().isEmpty() || rite != null || f != null && f.atk != UraniumYlem.DEATH) after = false;
        if (l.players().isEmpty()) return;
        for (ServerPlayer p : new ArrayList<>(l.players())) {
            if (p.isSpectator() || !p.isAlive()) continue;
            double r = Math.hypot(p.getX() - 0.5, p.getZ() - 0.5);
            CompoundTag d = p.getPersistentData();
            boolean inside = r < RADIUS - 1 || f != null && d.getBooleanOr("uranium_in_temple", false);
            d.putBoolean("uranium_in_temple", inside);
            if (p.getY() < FLOOR - 14) { // tombe dans le vide : il le recrache
                Vec3 to = f != null && inside ? CENTER.add(p.position().subtract(CENTER).multiply(1, 0, 1).normalize().scale(24)) : ENTRY;
                p.teleportTo(to.x, to.y + 0.2, to.z);
                p.setDeltaMovement(Vec3.ZERO);
                p.hurtMarked = true;
                p.fallDistance = 0;
                if (f != null && !p.isCreative()) p.hurtServer(l, l.damageSources().magic(), 10);
                UraniumBosses.fx(l, UraniumBosses.PILLAR, to, 1.4, 18, 0, 14, GATE);
                UraniumBosses.sound(l, to, "entity.enderman.teleport", 1.5f, 0.7f);
            } else if (f != null && f.atk != UraniumYlem.DEATH && inside && r > RADIUS + 0.4 && !p.isCreative()) { // on ne sort pas pendant le combat
                Vec3 in = CENTER.subtract(p.position()).multiply(1, 0, 1).normalize();
                p.setDeltaMovement(in.x * 0.7, 0.18, in.z * 0.7);
                p.hurtMarked = true;
                if (r > RADIUS + 5) p.teleportTo(0.5 - in.x * 33, FLOOR + 0.1, 0.5 - in.z * 33);
                if (l.getGameTime() % 10 == 0) say(p, "There is nowhere else to be yet.");
            }
        }
        if (l.getGameTime() % 20 != 0 || !free(l)) return;
        if (!l.getBlockState(ALTAR).is(block(ALTAR_ID))) l.setBlock(ALTAR, st(block(ALTAR_ID)), 2 | 16);
        if (!after && UraniumBossPortal.GATES.stream().noneMatch(g -> g.l == l && g.at.equals(RIFT))) UraniumBossPortal.open(l, RIFT, 180, GATE, UraniumBossPortal.STYLE_YLEM, () -> free(l) && !l.players().isEmpty(), UraniumArenas::home);
    }

    /** Arret du serveur en pleine invocation : le germe n'est pas perdu. */
    @SubscribeEvent
    public static void onStopping(ServerStoppingEvent e) { LIT.clear(); if (rite != null) { rite.stop(); rite = null; } }

    static boolean locked(Level l, Player who) { return in(l) && (who == null || !who.isCreative()); }

    @SubscribeEvent
    public static void onBreak(net.neoforged.neoforge.event.level.block.BreakBlockEvent e) { if (e.getLevel() instanceof Level l && locked(l, e.getPlayer())) e.setCanceled(true); }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent e) { if (e.getLevel() instanceof Level l && locked(l, e.getEntity() instanceof Player p ? p : null)) e.setCanceled(true); }

    // ================================================================== client : ciel d'avant le ciel, barre de vie
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        static float r = 0.7f, g = 0.55f, b = 1, power;
        static int at = -1;

        static boolean here() { Minecraft mc = Minecraft.getInstance(); return mc.level != null && in(mc.level); }
        static Mob boss() { for (Mob m : UraniumBosses.Client.BOSSES.keySet()) if (m instanceof YlemEntity && !UraniumYlem.twin(m)) return m; return null; }
        static int col(int c, double a) { return UraniumBosses.Client.col(c, a); }
        static int mix(int a, int c, double k) { return UraniumBosses.Client.mix(a, c, k); }

        /** La couleur et la force du ciel suivent la phase. */
        static void step() {
            if (at == UraniumBosses.Client.clock) return;
            at = UraniumBosses.Client.clock;
            Mob m = boss();
            int ph = m == null ? 0 : UraniumBosses.phase(m), c = ph <= 0 ? GATE : UraniumYlem.hue(ph);
            r += ((c >> 16 & 255) / 255f - r) * 0.05f;
            g += ((c >> 8 & 255) / 255f - g) * 0.05f;
            b += ((c & 255) / 255f - b) * 0.05f;
            int st = UraniumYlem.step(ph);
            if (UraniumYlem.titan(ph)) { power += (1.7f + st * 0.18f - power) * 0.04f; return; } // troisieme vie : tout le ciel brule
            power += ((ph <= 0 ? 0 : (st <= 7 ? 0.35f + st * 0.06f : st == 8 ? 1 : 1.5f) + (ph > 9 ? 0.35f : 0)) - power) * 0.04f;
        }

        @SubscribeEvent
        public static void onFog(ViewportEvent.ComputeFogColor e) {
            if (!here()) return;
            float k = 0.028f + 0.030f * power;
            e.setRed(0.014f + r * k);
            e.setGreen(0.010f + g * k);
            e.setBlue(0.026f + b * k);
        }

        @SubscribeEvent
        public static void onGeometry(SubmitCustomGeometryEvent e) {
            if (!here()) return;
            step();
            Vec3 cam = e.getLevelRenderState().cameraRenderState.pos;
            double now = UraniumBosses.Client.clock + UraniumBosses.Client.part();
            UraniumShade.put(e.getSubmitNodeCollector(), e.getPoseStack(), UraniumGroundZero.Client.SKY, (pose, vc) -> sky(new UraniumBosses.Client.Pen(pose, vc, cam), now));
        }

        static Vec3 dir(double az, double el, double d) { return UraniumGroundZero.Client.dirOf(az, el, d); }

        static void sky(UraniumBosses.Client.Pen p, double now) {
            Vec3 cam = p.cam();
            int c = (int) (r * 255) << 16 | (int) (g * 255) << 8 | (int) (b * 255);
            double D = 230, beat = Math.pow(Math.max(0, Math.sin(now * 0.08)), 6);
            Random rnd = new Random(41);
            for (int i = 0; i < 520; i++) { // etoiles, de toutes les couleurs des boss
                double az = rnd.nextDouble() * 6.2832, el = Math.asin(rnd.nextDouble() * 1.7 - 0.7), s = 0.25 + Math.pow(rnd.nextDouble(), 3) * 1.1, tw = 0.35 + 0.65 * Math.abs(Math.sin(now * 0.015 * (0.5 + rnd.nextDouble()) + i));
                int k = col(mix(UraniumYlem.MASKS[i % 6].color(), 0xFFFFFF, 0.55), tw * 0.8);
                Vec3 d = dir(az, el, 1);
                if (d.dot(dir(-Math.PI / 2, 0.40, 1)) > 0.972) continue;
                Vec3 q = cam.add(d.scale(D)), sx = new Vec3(-Math.sin(az), 0, Math.cos(az)).scale(s), sy = d.cross(sx).normalize().scale(s);
                p.quad(q.subtract(sx), q.subtract(sy), q.add(sx), q.add(sy), k, k, k, k);
            }
            // bras de galaxie : une bande de brume qui fait le tour du ciel
            for (int s = 0; s < 3; s++) for (int i = 0; i < 72; i++) {
                double a = i * Math.PI / 36, z = a + Math.PI / 36, w = 0.12 + 0.05 * s, na = 0.5 + 0.5 * Math.sin(a * 5 + s * 2.1 + now * 0.002), nz = 0.5 + 0.5 * Math.sin(z * 5 + s * 2.1 + now * 0.002);
                double ea = band(a, s), ez = band(z, s);
                int ca = col(s == 0 ? c : s == 1 ? 0x6A4CFF : 0xFF6AA8, (0.07 + 0.05 * power) * na), cz = col(s == 0 ? c : s == 1 ? 0x6A4CFF : 0xFF6AA8, (0.07 + 0.05 * power) * nz);
                p.quad(cam.add(dir(a, ea - w, D)), cam.add(dir(z, ez - w, D)), cam.add(dir(z, ez, D)), cam.add(dir(a, ea, D)), ca & 0xFFFFFF, cz & 0xFFFFFF, cz, ca);
                p.quad(cam.add(dir(a, ea, D)), cam.add(dir(z, ez, D)), cam.add(dir(z, ez + w, D)), cam.add(dir(a, ea + w, D)), ca, cz, cz & 0xFFFFFF, ca & 0xFFFFFF);
            }
            hole(p, cam, c, D, now, beat);
            // colonnes de lumiere sur les six piliers : elles brulent quand Ylem porte leur boss
            Mob m = boss();
            int ph = m == null ? 0 : UraniumBosses.phase(m);
            boolean titan = UraniumYlem.titan(ph), dead = ph > 9 && !titan;
            ph = titan ? 9 : UraniumYlem.step(ph);
            for (int i = 0; i < 6; i++) {
                Vec3 o = pillar(i, CENTER).add(0, 11.8, 0);
                double on = ph == i + 2 || ph >= 8 ? 1 : ph > i + 2 ? 0.45 : 0.22, h = 10 + 46 * on, f = 0.85 + 0.15 * Math.sin(now * 0.3 + i);
                int k = dead ? mix(UraniumYlem.MASKS[i].color(), UraniumYlem.SOUL, 0.7) : UraniumYlem.MASKS[i].color();
                p.line(o, o.add(0, h, 0), 0.9 * f, col(k, 0.55 * on * f), col(k, 0));
                p.line(o, o.add(0, h * 0.8, 0), 0.3, col(mix(k, 0xFFFFFF, 0.7), 0.9 * on), col(k, 0));
            }
            if (ph > 0) { // le bord de l'arene ; en phase 9 il avance avec les effets du serveur
                for (int i = 0; i < 72; i++) {
                    double a = Math.PI * 2 * i / 72, z = Math.PI * 2 * (i + 1) / 72, ha = 4 + 1.6 * Math.sin(a * 9 + now * 0.05), hz = 4 + 1.6 * Math.sin(z * 9 + now * 0.05), al = 0.16 + 0.05 * Math.sin(a * 13 - now * 0.07);
                    p.quad(UraniumBosses.Client.polar(CENTER, RADIUS + 0.6, a, 0), UraniumBosses.Client.polar(CENTER, RADIUS + 0.6, z, 0), UraniumBosses.Client.polar(CENTER, RADIUS + 1, z, hz), UraniumBosses.Client.polar(CENTER, RADIUS + 1, a, ha), col(c, al * 1.6), col(c, al * 1.6), col(c, 0), col(c, 0));
                }
            }
        }

        static double band(double a, int s) { return 0.35 * Math.sin(a + 0.8) + 0.05 * Math.sin(a * 3 + s) + s * 0.07 - 0.05; }

        /** La singularite, au nord, dans le grand anneau : rien n'est dessine au centre, sa lumiere tourne autour. */
        static void hole(UraniumBosses.Client.Pen p, Vec3 cam, int c, double D, double now, double beat) {
            double size = 21 * (1 + 0.55 * power) * (1 + 0.03 * beat);
            Vec3 o = cam.add(dir(-Math.PI / 2, 0.40, D * 0.96)), f = dir(-Math.PI / 2, 0.40, 1), u = f.cross(new Vec3(0, 1, 0)).normalize(), v = u.cross(f).normalize();
            int hot = mix(c, 0xFFFFFF, 0.85), n = 96;
            for (int i = 0; i < n; i++) { // anneau de photons et halo
                double a = Math.PI * 2 * i / n, z = Math.PI * 2 * (i + 1) / n;
                Vec3 da = u.scale(Math.cos(a)).add(v.scale(Math.sin(a))), dz = u.scale(Math.cos(z)).add(v.scale(Math.sin(z)));
                p.quad(o.add(da.scale(size)), o.add(dz.scale(size)), o.add(dz.scale(size * 1.06)), o.add(da.scale(size * 1.06)), col(hot, 1), col(hot, 1), col(c, 0.7), col(c, 0.7));
                p.quad(o.add(da.scale(size * 1.06)), o.add(dz.scale(size * 1.06)), o.add(dz.scale(size * 1.7)), o.add(da.scale(size * 1.7)), col(c, 0.45), col(c, 0.45), col(c, 0), col(c, 0));
                p.quad(o.add(da.scale(size)), o.add(dz.scale(size)), o.add(dz.scale(size * 3.6)), o.add(da.scale(size * 3.6)), col(c, 0.14 + 0.1 * beat), col(c, 0.14 + 0.1 * beat), col(c, 0), col(c, 0));
            }
            for (int k = 0; k < 7; k++) for (int i = 0; i < n; i++) { // disque incline : la moitie arriere passe derriere, l'avant devant le trou
                double r0 = size * (1.25 + k * 0.30), r1 = r0 + size * 0.26, a = Math.PI * 2 * i / n, z = Math.PI * 2 * (i + 1) / n;
                if (Math.sin(a) > 0 && k == 0 && Math.abs(Math.cos(a)) < 0.7) continue;
                double turn = now * 0.05 / (1 + k * 0.5), side = 0.55 + 0.45 * Math.cos(a), g0 = 0.55 + 0.45 * Math.sin(a * 6 + turn * 8 + k * 1.7); // le cote qui vient vers nous est plus clair
                int ci = col(mix(k < 2 ? hot : c, UraniumYlem.MASKS[(k + 1) % 6].color(), k < 2 ? 0 : 0.35), side * g0 * (0.95 - k * 0.12));
                p.quad(ell(o, u, v, r0, a), ell(o, u, v, r0, z), ell(o, u, v, r1, z), ell(o, u, v, r1, a), ci, ci, ci & 0xFFFFFF | (ci >>> 25) << 24, ci & 0xFFFFFF | (ci >>> 25) << 24);
            }
        }

        static Vec3 ell(Vec3 o, Vec3 u, Vec3 v, double r, double a) { double x = Math.cos(a) * r, y = Math.sin(a) * r * 0.17; return o.add(u.scale(x * 0.97 - y * 0.24)).add(v.scale(y * 0.97 + x * 0.24)); }

        /** Il s'est divise : deux barres dans le meme cadre, Orage a gauche, Aurore a droite, et sous chacune ses trois enfants. */
        static boolean halves(GuiGraphicsExtractor q, Font f, Mob m, UraniumBosses.Client.Seen s, int x, int y) {
            double now = UraniumBosses.Client.clock + UraniumBosses.Client.part();
            q.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, UraniumBosses.Client.BAR, x - 12, y - 4, 0f, 0f, 206, 13, 206, 13, 256, 64, 0xFFFFFFFF);
            q.fill(x + 88, y - 2, x + 94, y + 7, 0xFF0C0812);
            for (Map.Entry<Mob, UraniumBosses.Client.Seen> e : UraniumBosses.Client.BOSSES.entrySet()) {
                Mob b = e.getKey();
                boolean twin = UraniumYlem.twin(b);
                if (b.isRemoved() || b != m && !twin) continue;
                UraniumBosses.Client.Seen v = e.getValue();
                boolean down = v.atk == UraniumYlem.FALLEN, stun = v.atk == UraniumYlem.STAGGER;
                int x0 = twin ? x + 94 : x, w = 88, c = UraniumYlem.hue(twin ? 23 : 21);
                float max = Math.max(1, b.getMaxHealth());
                int full = down ? 0 : (int) Math.ceil(w * Mth.clamp(v.hp / max, 0, 1)), ghost = (int) Math.ceil(w * Mth.clamp(v.ghost / max, 0, 1));
                if (ghost > full) q.fill(x0 + full, y, x0 + ghost, y + 5, 0xE0B02020);
                for (int i = 0; i < 5 && full > 0; i++) q.fill(x0, y + i, x0 + full, y + i + 1, 0xFF000000 | mix(mix(stun ? 0xFFD35A : c, 0xFFFFFF, 0.6), mix(stun ? 0xC0902C : c, 0x000000, 0.35), i / 4.0));
                double hit = 1 - (now - v.sumAt) / 5;
                if (hit > 0 && hit <= 1 && full > 0) q.fill(x0, y, x0 + full, y + 5, (int) (120 * hit) << 24 | 0xFFFFFF);
                int pw = stun ? w / 2 : (int) (w / 2 * Mth.clamp(UraniumBosses.poise(b) / 100f, 0, 1));
                if (pw > 0) q.fill(x0 + w / 2 - pw, y + 10, x0 + w / 2 + pw, y + 12, stun ? 0xFFFFF3B0 : 0xFFC0902C);
                for (int i = 0; i < 3; i++) { int cx = x0 + w / 2 + (i - 1) * 14, cy = y + 17, k = UraniumYlem.MASKS[i + (twin ? 3 : 0)].color(); for (int j = -2; j <= 2; j++) q.fill(cx - (2 - Math.abs(j)), cy + j, cx + 3 - Math.abs(j), cy + j + 1, 0xFF000000 | (down ? 0x3A3444 : k)); }
            }
            Component name = m.getDisplayName();
            q.text(f, name, x + 91 - f.width(name) / 2, y - 13, 0xFFFFF3D8, true);
            return true;
        }

        /** Barre de vie : neuf segments, un astre par boss repris (fendu en deux dans sa deuxieme vie). */
        static boolean bar(GuiGraphicsExtractor q, Font f, Mob m, UraniumBosses.Client.Seen s, int x, int y) {
            int real = Mth.clamp(UraniumBosses.phase(m), 1, 22), c = UraniumYlem.hue(real);
            boolean titan = UraniumYlem.titan(real), dead = real > 9 && !titan;
            int ph = titan ? 9 : UraniumYlem.step(real); // il les a tous repris
            if (s.atk == UraniumYlem.FEAST) return false;
            if (real == 21) return halves(q, f, m, s, x, y);
            boolean dying = s.atk == UraniumYlem.DEATH || s.atk == UraniumYlem.FALL, stun = s.atk == UraniumYlem.STAGGER;
            if (dying && s.since > 40) return false;
            double now = UraniumBosses.Client.clock + UraniumBosses.Client.part();
            float max = Math.max(1, m.getMaxHealth()), hp = dying ? 0 : Mth.clamp(s.hp / max, 0, 1), gh = Mth.clamp(s.ghost / max, 0, 1);
            int full = (int) Math.ceil(182 * hp), ghost = (int) Math.ceil(182 * gh);
            q.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, UraniumBosses.Client.BAR, x - 12, y - 4, 0f, 0f, 206, 13, 206, 13, 256, 64, 0xFFFFFFFF);
            if (ghost > full) q.fill(x + full, y, x + ghost, y + 5, 0xE0B02020);
            int top = mix(stun ? 0xFFD35A : c, 0xFFFFFF, 0.6), low = mix(stun ? 0xC0902C : c, 0x000000, 0.35);
            for (int i = 0; i < 5 && full > 0; i++) q.fill(x, y + i, x + full, y + i + 1, 0xFF000000 | mix(top, low, i / 4.0));
            int sx = (int) (now * 2.4 % 300) - 30;
            for (int i = 0; i < 16; i++) { int px = sx + i; if (px >= 0 && px < full) q.fill(x + px, y, x + px + 1, y + 5, (int) (120 * (1 - Math.abs(i - 8) / 8f)) << 24 | 0xFFFFFF); }
            double hit = 1 - (now - s.sumAt) / 5;
            if (hit > 0 && hit <= 1 && full > 0) q.fill(x, y, x + full, y + 5, (int) (120 * hit) << 24 | 0xFFFFFF);
            float[] marks = titan ? UraniumYlem.NEXT_TITAN : UraniumYlem.NEXT;
            for (int i = 1; i < marks.length - 1; i++) { int px = x + Math.round(182 * marks[i]); q.fill(px, y - 1, px + 1, y + 6, 0xA0000000); }
            int pw = stun ? 91 : (int) (91 * Mth.clamp(UraniumBosses.poise(m) / 100f, 0, 1));
            if (pw > 0) q.fill(x + 91 - pw, y + 10, x + 91 + pw, y + 12, stun ? 0xFFFFF3B0 : 0xFFC0902C);
            for (int i = 0; i < 6; i++) { // eteint, en cours, repris
                int cx = x + 91 + (i * 2 - 5) * 7, cy = y + 17, k = UraniumYlem.MASKS[i].color(), on = ph == i + 2 ? mix(k, 0xFFFFFF, 0.35 + 0.35 * Math.sin(now * 0.4)) : ph > i + 2 ? k : 0x3A3444;
                for (int j = -2; j <= 2; j++) q.fill(cx - (2 - Math.abs(j)), cy + j, cx + 3 - Math.abs(j), cy + j + 1, dead && j == 0 ? 0xFF05080A : 0xFF000000 | (dead ? mix(on, UraniumYlem.SOUL, 0.35) : on));
            }
            Component name = m.getDisplayName();
            q.text(f, name, x + 91 - f.width(name) / 2, y - 13, 0xFF000000 | mix(c, 0xFFFFFF, 0.45), true);
            if (UraniumBosses.Client.clock - s.sumAt < 45 && s.sum >= 0.5f) q.text(f, "-" + Math.round(s.sum), x + 198, y - 1, 0xFFFFE08A, true);
            return true;
        }
    }
}
