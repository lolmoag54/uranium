package net.mcreator.uranium;

import java.util.Random;

import net.mcreator.uranium.entity.DemonCoreEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/**
 * Decor des salles de boss (2026-12-24, demande de Paul : salles plus belles). Code personnalise verrouille.
 *  - trim : petits details poses le long des murs et au plafond (lanternes, bougies, passerelles, tuyaux). Le milieu de la salle reste libre.
 *  - last : derniere forme du boss. Le plafond s'ouvre, la matiere change.
 *  - Client : ce qu'on voit par l'ouverture (etoile qui tombe, tempete, cadran, lune rouge) et la lumiere de Rufus dans sa quatrieme forme.
 * Les plans des salles sont dans UraniumArenas.
 */
public final class UraniumStage {
    private UraniumStage() {}

    static BlockState st(Block b) { return b.defaultBlockState(); }
    static double rib(double deg, double step, double r) { return UraniumArenas.rib(deg, step, r); }

    /** Vers le centre de la salle. */
    static Direction inward(int x, int z) { return Math.abs(x) > Math.abs(z) ? (x > 0 ? Direction.WEST : Direction.EAST) : (z > 0 ? Direction.NORTH : Direction.SOUTH); }
    static BlockState hang(Block b) { return st(b).setValue(BlockStateProperties.HANGING, true); }
    static BlockState candles(Block b, int n) { return st(b).setValue(BlockStateProperties.CANDLES, n).setValue(BlockStateProperties.LIT, true); }
    static BlockState stair(Block b, int x, int z) { return st(b).setValue(BlockStateProperties.HORIZONTAL_FACING, inward(x, z).getOpposite()); }

    /** Colonne unique (un seul bloc) au rayon rad et a l'angle deg0 + k * step. */
    static boolean post(int x, int z, double rad, double first, double step) {
        double a = (Math.toDegrees(Math.atan2(x, -z)) + 360) % 360;
        long k = Math.round((a - first) / step);
        double w = Math.toRadians(first + k * step);
        return x == Math.round(Math.sin(w) * rad) && z == -Math.round(Math.cos(w) * rad);
    }

    /** Detail pose dans l'air de la salle, ou null. */
    static BlockState trim(UraniumArenas.Room k, int x, int h, int z, double r, double deg, int seed, int mood) {
        if (r >= UraniumArenas.R || h < 0) return null;
        double q = UraniumArenas.hash(x * 13 + h, z * 17 - h, seed + 40);
        boolean front = deg > 168 && deg < 192; // l'entree reste degagee
        return switch (k) {
            case VAULT -> {
                double door = rib(deg, 30, r);
                if (post(x, z, 21, 15, 30)) yield h > 9 && h < 20 ? st(Blocks.IRON_CHAIN) : h == 9 ? hang(mood > 0 ? Blocks.LANTERN : Blocks.SOUL_LANTERN) : null;
                if (post(x, z, 9.5, 0, 60) && h > 14 && h < 22) yield st(h == 15 ? Blocks.MAGMA_BLOCK : Blocks.IRON_CHAIN);
                if (r > 25.9 && door > 2.7) {
                    if (h == 6) yield st(Blocks.WAXED_COPPER_GRATE);          // tuyaux de refroidissement
                    if (h == 7) yield st(q < 0.3 ? Blocks.WAXED_EXPOSED_COPPER : Blocks.WAXED_COPPER_BLOCK);
                    if (h == 13) yield st(Blocks.POLISHED_BASALT);
                }
                if (r > 25.2 && r <= 26.2 && door > 3.2 && door < 5.4 && h == 0) yield stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, x, z); // pupitres
                if (r > 26.2 && door > 3.2 && door < 5.4 && h < 3) yield h == 1 ? st(q < 0.4 ? Blocks.REDSTONE_LAMP : Blocks.WAXED_COPPER_BULB).setValue(BlockStateProperties.LIT, q < 0.2 || q > 0.6) : st(Blocks.POLISHED_BLACKSTONE);
                // gravats au pied des deux piliers casses
                for (int i : new int[]{seed % 6, (seed / 7 + 3) % 6}) {
                    double a = Math.toRadians(30 + 60 * i), d = Math.hypot(x - Math.sin(a) * 18, z + Math.cos(a) * 18);
                    if (h == 0 && d < 4.3 && q < 0.42 - d * 0.07) yield st(q < 0.05 ? Blocks.IRON_BLOCK : q < 0.12 ? Blocks.POLISHED_BLACKSTONE_BRICK_SLAB : Blocks.BLACKSTONE_SLAB);
                }
                yield null;
            }
            case TOKAMAK -> {
                boolean coil = rib(deg, 30, r) < 1.8;
                if (h == 9 && r > 23.8 && !coil) yield st(Blocks.WAXED_COPPER_GRATE);                    // passerelle
                if (h == 10 && r > 23.8 && r <= 24.9 && !coil) yield rib(deg, 5, r) < 0.6 ? st(Blocks.IRON_BARS) : null;
                if (post(x, z, 11, 15, 30) && h > 12 && h < 17) yield h == 13 ? hang(Blocks.SOUL_LANTERN) : st(Blocks.IRON_CHAIN);
                if (post(x, z, 6, 0, 60) && h > 13 && h < 17) yield st(h == 14 ? Blocks.WAXED_COPPER_GRATE : Blocks.IRON_CHAIN);
                if (post(x, z, 24.4, 0, 30) && !front) yield h == 0 ? st(Blocks.WAXED_COPPER_BLOCK) : h == 1 ? st(Blocks.LIGHTNING_ROD) : null;
                if (r > 25.6 && rib(deg + 15, 30, r) < 2.6 && !front) { // armoires de controle
                    if (h == 0 || h == 2) yield st(Blocks.IRON_BLOCK);
                    if (h == 1) yield st(Blocks.WAXED_COPPER_BULB).setValue(BlockStateProperties.LIT, q < 0.65);
                    if (h == 3) yield q < 0.5 ? st(Blocks.IRON_TRAPDOOR) : null;
                }
                yield null;
            }
            case CLOCK -> {
                if (post(x, z, 21.5, 15, 30)) yield h > 11 && h < 21 ? st(Blocks.IRON_CHAIN) : h == 11 ? hang(mood > 0 ? Blocks.SOUL_LANTERN : Blocks.LANTERN) : null;
                if (post(x, z, 12.5, 0, 60) && h > 14 && h < 21) yield st(h == 15 ? Blocks.GOLD_BLOCK : h == 16 ? Blocks.WAXED_COPPER_BLOCK : Blocks.IRON_CHAIN); // contrepoids
                if (r > 25.8 && h == 6 && rib(deg, 30, r) > 1.6 && Math.abs(deg - 180) < 158) yield rib(deg, 6, r) < 0.6 ? candles(Blocks.CANDLE, 1 + (int) (q * 3.9)) : null;
                if (r > 25.8 && h == 5 && rib(deg, 30, r) > 1.6 && Math.abs(deg - 180) < 158) yield st(Blocks.DARK_OAK_SLAB).setValue(BlockStateProperties.SLAB_TYPE, net.minecraft.world.level.block.state.properties.SlabType.TOP);
                if (h == 0 && r > 24.6 && q < 0.1 && !front) yield q < 0.04 ? st(Blocks.WAXED_CUT_COPPER_SLAB) : candles(Blocks.CANDLE, 1 + (int) (q * 39));
                if (h < 2 && r > 25.6 && rib(deg + 15, 30, r) < 1 && !front) yield st(h == 0 ? Blocks.DARK_OAK_LOG : Blocks.GOLD_BLOCK); // petits socles
                yield null;
            }
            case SALON -> {
                if (h == 0 && Math.abs(x) < 2 && z > 11 && z < 26) yield st(mood > 0 ? Blocks.RED_CARPET : Blocks.PURPLE_CARPET); // tapis de l'entree au bal
                if (h == 0 && Math.abs(x) == 2 && z > 11 && z < 26) yield st(Blocks.YELLOW_CARPET);
                if (post(x, z, 25, 11.25, 22.5)) yield h == 0 ? st(Blocks.GOLD_BLOCK) : h < 3 ? st(Blocks.POLISHED_BLACKSTONE_WALL) : h == 3 ? candles(mood > 0 ? Blocks.RED_CANDLE : Blocks.WHITE_CANDLE, 4) : null;
                if (h == 10 && r > 24.9) yield q < 0.16 ? st(q < 0.08 ? Blocks.POTTED_WITHER_ROSE : Blocks.POTTED_RED_TULIP) : q < 0.26 ? candles(Blocks.PURPLE_CANDLE, 3) : null;
                if (post(x, z, 21.5, 0, 45) && h > 11 && h < 20) yield h == 12 ? hang(Blocks.SOUL_LANTERN) : st(Blocks.IRON_CHAIN);
                if (h == 0 && r > 22.6 && r < 24.6 && q < 0.05 && !front) yield st(mood > 1 ? Blocks.POTTED_WITHER_ROSE : Blocks.POTTED_RED_TULIP);
                yield null;
            }
            case MOULD -> {
                if (post(x, z, 15, 0, 30) && h > 11 && h < 17) yield h == 12 ? hang(mood > 0 ? Blocks.LANTERN : Blocks.SOUL_LANTERN) : st(Blocks.IRON_CHAIN);
                if (post(x, z, 9, 15, 60) && h > 13 && h < 17) yield st(h == 14 ? Blocks.HONEY_BLOCK : Blocks.IRON_CHAIN); // gouttes figees
                boolean cell = rib(deg + 22.5, 45, r) > 4.6; // entre deux empreintes
                if (r > 25.6 && cell && h < 12 && Math.abs(rib(deg, 45, r)) < 1.2 && !front) yield st(h % 4 == 3 ? Blocks.WAXED_CUT_COPPER : Blocks.WAXED_COPPER_GRATE); // colonnes de tuyaux
                if (h == 0 && r > 23.4 && q < 0.09 && !front) yield st(q < 0.03 ? Blocks.HONEY_BLOCK : q < 0.06 ? Blocks.ORANGE_CONCRETE : Blocks.WHITE_CONCRETE); // rebuts
                if (h == 1 && r > 24.6 && !front && UraniumArenas.hash(x * 13, z * 17, seed + 40) < 0.03) yield st(Blocks.RED_CONCRETE);
                yield null;
            }
        };
    }

    /** Hauteur a partir de laquelle le plafond peut s'ouvrir. */
    static final int OPEN = 13;

    /** Derniere forme : s est le bloc prevu (null = air). */
    static BlockState last(UraniumArenas.Room k, int x, int h, int z, double r, double deg, int seed, BlockState s) {
        double q = UraniumArenas.hash(x * 5 + h * 3, z * 7 - h, seed + 77), n = UraniumGroundZero.noise(deg / 9.0, r / 5.0, seed + 60);
        double hole = 13.5 + 5 * UraniumGroundZero.noise(deg / 14.0, 1, seed + 61);
        if (h >= OPEN && r < hole && s != null) { // le toit s'est ouvert : il reste des morceaux qui flottent
            boolean keep = switch (k) {
                case VAULT -> h > 16 && n > 0.74 && r > 5;
                case TOKAMAK -> r < 2.6 && h < 15 || h == 17 && Math.abs(r - 11) < 1 && n > 0.45;
                case CLOCK -> s.is(Blocks.GOLD_BLOCK) || s.is(Blocks.WAXED_CUT_COPPER) || s.is(Blocks.WAXED_EXPOSED_CUT_COPPER) || s.is(Blocks.IRON_CHAIN);
                case SALON -> s.is(Blocks.GOLD_BLOCK) || s.is(Blocks.PEARLESCENT_FROGLIGHT) && h < 16;
                case MOULD -> h == 17 && n > 0.72 && r > 6;
            };
            if (!keep) return null;
        }
        if (s == null) return null;
        switch (k) {
            case VAULT -> {
                if (s.is(Blocks.IRON_BLOCK) && h > 0) return st(q < 0.55 ? Blocks.SHROOMLIGHT : Blocks.MAGMA_BLOCK);
                if (s.is(Blocks.DEEPSLATE_TILES) || s.is(Blocks.POLISHED_BLACKSTONE_BRICKS)) return n > 0.6 && h != -1 ? st(q < 0.35 ? Blocks.MAGMA_BLOCK : Blocks.NETHER_WART_BLOCK) : n > 0.5 ? st(Blocks.RED_NETHER_BRICKS) : s;
            }
            case TOKAMAK -> {
                if (s.is(Blocks.LIGHT_BLUE_STAINED_GLASS)) return st(q < 0.5 ? Blocks.WHITE_STAINED_GLASS : Blocks.LIGHT_BLUE_STAINED_GLASS);
                if (s.is(Blocks.WAXED_CUT_COPPER)) return st(q < 0.7 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.WAXED_WEATHERED_CUT_COPPER);
                if (s.is(Blocks.WAXED_COPPER_BLOCK)) return st(q < 0.7 ? Blocks.WAXED_OXIDIZED_COPPER : Blocks.WAXED_WEATHERED_COPPER);
                if (s.is(Blocks.LIGHT_GRAY_CONCRETE) || s.is(Blocks.SMOOTH_STONE)) return st(n > 0.55 ? Blocks.CYAN_TERRACOTTA : n > 0.42 ? Blocks.GRAY_CONCRETE : s.getBlock());
            }
            case CLOCK -> {
                if (s.is(Blocks.PEARLESCENT_FROGLIGHT)) return st(Blocks.OCHRE_FROGLIGHT);
                if (s.is(Blocks.SPRUCE_PLANKS)) return st(n > 0.55 ? Blocks.DEEPSLATE_TILES : n > 0.4 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DARK_OAK_PLANKS);
                if (s.is(Blocks.WAXED_EXPOSED_CUT_COPPER) || s.is(Blocks.WAXED_CUT_COPPER)) return st(q < 0.6 ? Blocks.GOLD_BLOCK : Blocks.RAW_GOLD_BLOCK);
                if (s.is(Blocks.BOOKSHELF)) return st(q < 0.4 ? Blocks.CHISELED_DEEPSLATE : Blocks.BOOKSHELF);
            }
            case SALON -> {
                if (s.is(Blocks.PINK_STAINED_GLASS) || s.is(Blocks.PURPLE_STAINED_GLASS)) return st(Blocks.RED_STAINED_GLASS);
                if (s.is(Blocks.RED_WOOL)) return st(q < 0.25 ? Blocks.NETHER_WART_BLOCK : Blocks.RED_WOOL);
                if (s.is(Blocks.BLUE_TERRACOTTA)) return st(Blocks.BLACK_CONCRETE);
                if (s.is(Blocks.QUARTZ_PILLAR) || s.is(Blocks.SMOOTH_QUARTZ)) return st(n > 0.5 ? Blocks.RED_NETHER_BRICKS : s.getBlock());
                if (s.is(Blocks.POLISHED_BLACKSTONE) && h == -1 && n > 0.62) return st(Blocks.RED_NETHER_BRICKS);
            }
            case MOULD -> {
                if (s.is(Blocks.RED_STAINED_GLASS)) return st(q < 0.6 ? Blocks.YELLOW_STAINED_GLASS : Blocks.ORANGE_STAINED_GLASS);
                if (s.is(Blocks.IRON_BLOCK) && h > 0) return st(n > 0.5 ? Blocks.SHROOMLIGHT : Blocks.MAGMA_BLOCK);
                if (s.is(Blocks.WAXED_CUT_COPPER) || s.is(Blocks.WAXED_COPPER_BLOCK)) return st(q < 0.5 ? Blocks.MAGMA_BLOCK : Blocks.GOLD_BLOCK);
                if ((s.is(Blocks.POLISHED_DEEPSLATE) || s.is(Blocks.GRAY_CONCRETE)) && n > 0.58 && h >= -1) return st(h == -1 ? Blocks.BLACKSTONE : Blocks.RED_NETHER_BRICKS);
            }
        }
        return s;
    }

    // ================================================================== ciel des salles
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        static double show, showOld;
        static Mob boss;
        static int room = -1;
        static Vec3 c = Vec3.ZERO;

        @SubscribeEvent
        public static void onTick(ClientTickEvent.Post e) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.isPaused()) return;
            showOld = show;
            if (mc.level == null || mc.player == null) { show = 0; boss = null; return; }
            boolean arena = UraniumArenas.in(mc.level), zero = UraniumGroundZero.in(mc.level);
            Mob best = null;
            if (arena || zero) for (Mob m : UraniumBosses.Client.BOSSES.keySet()) {
                UraniumForge.Kind k = UraniumForge.of(m);
                if (k == null || UraniumBosses.poise(m) < 0 || !m.isAlive() || m.distanceTo(mc.player) > 100) continue;
                if (UraniumBosses.phase(m) >= (m instanceof DemonCoreEntity ? 4 : 3)) best = m;
            }
            boolean dying = best != null && UraniumBosses.attack(best) == UraniumBosses.fightDeath(best);
            if (best != null) {
                boss = best;
                room = best instanceof DemonCoreEntity ? 4 : UraniumForge.of(best) == UraniumForge.VAELKOR ? 0 : UraniumForge.of(best) == UraniumForge.DONAR ? 1 : UraniumForge.of(best) == UraniumForge.ORLOGAR ? 2 : UraniumForge.of(best) == UraniumForge.BAKEL ? 5 : 3;
                c = zero ? UraniumGroundZero.CENTER : UraniumArenas.nearest(best.position());
            }
            show = Mth.clamp(show + (best != null && !dying ? 0.02 : -0.012), 0, 1);
            if (show <= 0) boss = null;
        }

        static int col(int rgb, double a) { return UraniumBosses.Client.col(rgb, a); }
        static int mix(int a, int b, double k) { return UraniumBosses.Client.mix(a, b, k); }

        @SubscribeEvent
        public static void onGeometry(SubmitCustomGeometryEvent e) {
            if (show <= 0 && showOld <= 0 || room < 0) return;
            Vec3 cam = e.getLevelRenderState().cameraRenderState.pos;
            double p = UraniumBosses.Client.part(), now = UraniumBosses.Client.clock + p, k = Mth.lerp(p, showOld, show), s = k * k * (3 - 2 * k);
            UraniumShade.put(e.getSubmitNodeCollector(), e.getPoseStack(), UraniumGroundZero.Client.SKY, (pose, vc) -> {
                UraniumBosses.Client.Pen pen = new UraniumBosses.Client.Pen(pose, vc, cam);
                switch (room) {
                    case 0 -> star(pen, now, s);
                    case 1 -> storm(pen, now, s);
                    case 2 -> dial(pen, now, s);
                    case 3 -> moon(pen, now, s);
                    case 5 -> pour(pen, now, s);
                    default -> prompt(pen, now, s);
                }
            });
        }

        /** Disque face au sol : du centre (c0) au bord (c1). */
        static void disc(UraniumBosses.Client.Pen p, Vec3 o, double r0, double r1, int c0, int c1, int n) { UraniumBosses.Client.band(p, o, r0, r1, c0, c1, n, 0); }

        static Vec3 at(double r, double a, double y) { return new Vec3(c.x + Math.cos(a) * r, c.y + y, c.z + Math.sin(a) * r); }

        /** Etoile qui descend dans la cuve, braises et gouttes de metal. */
        static void star(UraniumBosses.Client.Pen p, double now, double k) {
            double y = Mth.lerp(k, 90, 52) + Math.sin(now * 0.02) * 1.5, R = 15 + 0.8 * Math.sin(now * 0.13);
            Vec3 o = new Vec3(c.x, c.y + y, c.z);
            int hot = 0xFFF2B0, fire = 0xFF7A1E, deep = 0xC8200A;
            int na = 14, nb = 28;
            for (int i = 0; i < na; i++) for (int j = 0; j < nb; j++) {
                double a0 = Math.PI * i / na, a1 = Math.PI * (i + 1) / na, b0 = Math.PI * 2 * j / nb + now * 0.004, b1 = b0 + Math.PI * 2 / nb;
                double f = UraniumGroundZero.fbm(i * 0.9 + now * 0.02, j * 0.7, 3);
                int q = col(mix(deep, mix(fire, hot, Mth.clamp(f * 2 - 0.7, 0, 1)), Mth.clamp(f * 1.6, 0, 1)), k * 0.85);
                p.quad(UraniumBosses.Client.sph(o, R, a1, b0), UraniumBosses.Client.sph(o, R, a1, b1), UraniumBosses.Client.sph(o, R, a0, b1), UraniumBosses.Client.sph(o, R, a0, b0), q, q, q, q);
            }
            disc(p, o, R * 0.9, R * 2.6, col(fire, 0.5 * k), col(deep, 0), 48);
            Random r = new Random(5);
            for (int i = 0; i < 22; i++) { // langues de feu
                double a = r.nextDouble() * 6.283 + now * 0.003 * (i % 2 == 0 ? 1 : -1), L = R * (1.2 + 0.7 * Math.abs(Math.sin(now * 0.03 + i * 1.7)));
                p.line(o.add(Math.cos(a) * R * 0.92, 0, Math.sin(a) * R * 0.92), o.add(Math.cos(a) * L, -2 * Math.sin(now * 0.05 + i), Math.sin(a) * L), 1.6, col(hot, 0.5 * k), col(deep, 0));
            }
            for (int i = 0; i < 10; i++) { // lumiere qui tombe par l'ouverture
                double a = i * 0.628 + now * 0.002, rr = 3 + (i % 3) * 3.2;
                p.line(at(rr * 0.8, a, y - R), at(rr * 1.6, a + 0.1, 0), 1.7, col(fire, 0.16 * k), col(fire, 0));
            }
            for (int i = 0; i < 130; i++) { // braises
                double a = r.nextDouble() * 6.283, rr = Math.sqrt(r.nextDouble()) * 24, sp = 0.05 + r.nextDouble() * 0.10, h = 30 - (now * sp + r.nextDouble() * 30) % 30;
                Vec3 q = at(rr, a + Math.sin(now * 0.02 + i) * 0.04, h);
                double e = Math.min(1, h / 4) * (0.5 + 0.5 * Math.sin(now * 0.4 + i));
                p.line(q, q.add(0.05, 0.28, 0), 0.05, col(fire, 0), col(hot, e * k));
            }
        }

        /** Bakel : une presse bien plus grande descend au-dessus de la salle ; la resine en coule par six bouches. */
        static void pour(UraniumBosses.Client.Pen p, double now, double k) {
            int white = 0xFFF6D8, amber = 0xFFB43C, deep = 0xC2380A;
            double y = Mth.lerp(k, 80, 40) + Math.sin(now * 0.02), beat = 0.5 + 0.5 * Math.sin(now * 0.09);
            Vec3 o = new Vec3(c.x, c.y + y, c.z);
            disc(p, o, 0, 11, col(white, 0.9 * k), col(amber, 0.8 * k), 40);
            disc(p, o, 11, 34, col(amber, 0.7 * k), col(deep, 0.10 * k), 48);
            for (int i = 0; i < 4; i++) { double r = 14 + i * 5 + beat; UraniumBosses.Client.band(p, o.add(0, -0.6 - i * 0.2, 0), r, r + 0.9, col(white, 0.6 * k), col(amber, 0.2 * k), 48, 0); }
            for (int i = 0; i < 24; i++) { // nervures du plateau, qui tournent comme un barillet
                double a = i * Math.PI / 12 + now * 0.002 * (i % 2 == 0 ? 1 : -1);
                p.line(o.add(Math.cos(a) * 11, -0.4, Math.sin(a) * 11), o.add(Math.cos(a) * 33, -0.4, Math.sin(a) * 33), i % 3 == 0 ? 0.8 : 0.35, col(white, 0.45 * k), col(deep, 0));
            }
            for (int i = 0; i < 6; i++) { // coulees qui s'arretent au-dessus des tetes
                double a = i * Math.PI / 3 + 0.5, rr = 7 + (i % 2) * 5, low = 15 + 2 * Math.sin(now * 0.05 + i * 1.7);
                Vec3 pre = null;
                for (int j = 0; j <= 10; j++) {
                    double u = j / 10.0, h = Mth.lerp(u, y, low);
                    Vec3 q = at(rr + 0.35 * Math.sin(now * 0.12 + j * 0.8 + i), a + 0.02 * Math.sin(now * 0.1 + j), h);
                    if (pre != null) { p.line(pre, q, 1.3 * (1.15 - u), col(amber, 0.75 * k), col(amber, 0.75 * k * (1 - u * 0.5))); p.line(pre, q, 0.45 * (1.15 - u), col(white, 0.9 * k), col(white, 0.9 * k * (1 - u * 0.4))); }
                    pre = q;
                }
            }
            Random r = new Random(11);
            for (int i = 0; i < 90; i++) { // gouttes
                double a = r.nextDouble() * 6.283, rr = Math.sqrt(r.nextDouble()) * 21, sp = 0.18 + r.nextDouble() * 0.16, h = 30 - (now * sp + r.nextDouble() * 30) % 30, e = Math.min(1, h / 5);
                Vec3 q = at(rr, a, h);
                p.line(q, q.add(0, 0.5 + sp, 0), 0.09, col(white, 0.8 * e * k), col(deep, 0));
            }
        }

        /** Tourbillon d'orage au-dessus du tore, pluie et eclairs. */
        static void storm(UraniumBosses.Client.Pen p, double now, double k) {
            int cloud = 0x2E4C78, edge = 0x7FC4FF, white = 0xEAF6FF;
            Random r = new Random(9);
            double flash = Math.pow(Math.max(0, Math.sin(now * 0.071) * Math.sin(now * 0.113)), 10);
            for (int l = 0; l < 7; l++) {
                double y = 24 + l * 7, in = 7 + l * 2.2, out = 26 + l * 5;
                for (int i = 0; i < 9; i++) { // bras de nuages en spirale
                    double a = i * 0.698 + now * (0.022 - l * 0.0018) + l * 0.5;
                    Vec3 pa = null, pb = null;
                    for (int j = 0; j <= 12; j++) {
                        double u = j / 12.0, rr = Mth.lerp(u, in, out), w = 0.32 * Math.sin(Math.PI * Math.min(1, u * 1.4 + 0.05)), aa = a + u * 1.5;
                        Vec3 q = at(rr, aa, y + 3 * Math.sin(u * 5 + l)), z = at(rr, aa + w, y + 1.5 + 3 * Math.sin(u * 5 + l));
                        double al = k * (0.10 + 0.30 * flash) * Math.sin(Math.PI * (0.1 + 0.85 * u));
                        if (pa != null) p.quad(pa, q, z, pb, col(mix(edge, white, flash), al * 1.6), col(mix(edge, white, flash), al * 1.6), col(cloud, al * 0.4), col(cloud, al * 0.4));
                        pa = q;
                        pb = z;
                    }
                }
            }
            for (int i = 0; i < 150; i++) { // pluie
                double a = r.nextDouble() * 6.283, rr = Math.sqrt(r.nextDouble()) * 15, h = 34 - (now * 1.3 + r.nextDouble() * 34) % 34;
                Vec3 q = at(rr, a, h);
                p.line(q, q.add(0.12, 1.3, 0.05), 0.02, col(edge, 0.55 * k), col(edge, 0));
            }
            for (int b = 0; b < 3; b++) { // eclairs dans l'oeil
                long s = (long) Math.floor(now / (16 + b * 7)) * 31 + b;
                double age = now % (16 + b * 7);
                Random q = new Random(s * 7919);
                if (age > 5 || q.nextInt(3) == 0) continue;
                double al = (1 - age / 5) * k, a = q.nextDouble() * 6.283;
                Vec3 u = at(10 + q.nextDouble() * 14, a, 62);
                Vec3 t = at(4 + q.nextDouble() * 6, a + q.nextDouble() - 0.5, 19);
                Vec3 pr = u;
                for (int i = 1; i <= 9; i++) {
                    Vec3 z = u.lerp(t, i / 9.0).add((q.nextDouble() - 0.5) * 5, 0, (q.nextDouble() - 0.5) * 5);
                    p.line(pr, z, 0.22, col(white, al), col(white, al));
                    p.line(pr, z, 1.3, col(edge, al * 0.35), col(edge, al * 0.35));
                    pr = z;
                }
            }
        }

        /** Cadran immense dont l'aiguille tremble sans avancer. */
        static void dial(UraniumBosses.Client.Pen p, double now, double k) {
            int gold = 0xFFD878, pale = 0xFFF4D0, night = 0x8A6CFF;
            double y = 40, stuck = Math.floor(now / 20) % 2 == 0 ? Math.max(0, 1 - (now % 20) / 6) * 0.03 : 0; // elle essaie, puis revient
            Vec3 o = new Vec3(c.x, c.y + y, c.z);
            for (double[] g : new double[][]{{23, 23.7, 0.9}, {19.4, 19.7, 0.6}, {10, 10.3, 0.5}, {27, 27.2, 0.35}}) disc(p, o, g[0], g[1], col(gold, g[2] * k), col(gold, g[2] * k), 72);
            disc(p, o, 0, 26, col(night, 0.10 * k), col(night, 0.02 * k), 48);
            for (int i = 0; i < 60; i++) {
                double a = Math.PI * 2 * i / 60;
                boolean big = i % 5 == 0;
                p.line(at(big ? 19.8 : 21.8, a, y), at(22.8, a, y), big ? 0.5 : 0.12, col(big ? pale : gold, k), col(big ? pale : gold, k));
            }
            hand(p, -Math.PI / 2 + stuck, 18, 0.55, y - 0.5, pale, k);
            hand(p, -Math.PI / 2 - 0.02 + stuck * 0.2, 12, 0.95, y - 0.8, gold, k);
            hand(p, -Math.PI / 2 + stuck * 4, 21, 0.2, y - 1.1, 0xFF9A50, k);
            for (int g = 0; g < 3; g++) { // roues qui tournent encore, plus haut
                double yy = y + 7 + g * 6, R = 15 - g * 3, w = now * 0.006 * (g % 2 == 0 ? 1 : -1.4);
                Vec3 q = new Vec3(c.x + Math.cos(g * 2.1) * 6, c.y + yy, c.z + Math.sin(g * 2.1) * 6);
                disc(p, q, R - 1, R, col(gold, 0.35 * k), col(gold, 0.35 * k), 48);
                for (int i = 0; i < 24; i++) {
                    double a = w + i * Math.PI / 12;
                    p.line(q.add(Math.cos(a) * R, 0, Math.sin(a) * R), q.add(Math.cos(a) * (R + 1.4), 0, Math.sin(a) * (R + 1.4)), 0.5, col(gold, 0.35 * k), col(gold, 0.35 * k));
                    if (i % 4 == 0) p.line(q, q.add(Math.cos(a) * R, 0, Math.sin(a) * R), 0.35, col(gold, 0.2 * k), col(gold, 0.3 * k));
                }
            }
            Random r = new Random(4);
            for (int i = 0; i < 120; i++) { // poussiere d'or arretee dans l'air : elle scintille sans tomber
                Vec3 q = at(Math.sqrt(r.nextDouble()) * 24, r.nextDouble() * 6.283, 1 + r.nextDouble() * 22);
                double al = 0.25 + 0.75 * Math.pow(Math.abs(Math.sin(now * 0.03 + i * 2.1)), 4);
                p.line(q.add(0, -0.09, 0), q.add(0, 0.09, 0), 0.06, col(pale, al * k), col(pale, al * k));
            }
        }

        static void hand(UraniumBosses.Client.Pen p, double a, double len, double w, double y, int rgb, double k) {
            p.line(at(-3, a, y), at(len, a, y), w, col(rgb, 0.95 * k), col(rgb, 0.95 * k));
            p.line(at(-3, a, y), at(len, a, y), w * 4, col(rgb, 0.16 * k), col(rgb, 0.16 * k));
        }

        /** Lune rouge, voiles et petales. */
        static void moon(UraniumBosses.Client.Pen p, double now, double k) {
            int red = 0xFF2C4A, rose = 0xFF9AB4, dark = 0x7A0A26;
            double y = 58;
            Vec3 o = new Vec3(c.x, c.y + y, c.z);
            for (int i = 0; i < 8; i++) { double r0 = 17.0 * i / 8, r1 = 17.0 * (i + 1) / 8, a0 = 0.72 - 0.03 * i, a1 = 0.72 - 0.03 * (i + 1); disc(p, o, r0, r1, col(mix(red, dark, i / 14.0), a0 * k), col(mix(red, dark, (i + 1) / 14.0), a1 * k), 56); }
            for (int i = 0; i < 9; i++) { double a = i * 2.4, rr = 3 + (i * 5) % 11, R = 1.2 + i % 4; disc(p, o.add(Math.cos(a) * rr, -0.3, Math.sin(a) * rr), 0, R, col(rose, 0.16 * k), col(rose, 0.02 * k), 24); } // mers claires
            disc(p, o, 17, 18, col(rose, k), col(rose, 0.4 * k), 56);
            disc(p, o, 18, 42, col(red, 0.34 * k), col(dark, 0), 56);
            for (int i = 0; i < 12; i++) { // fils de soie qui descendent de la lune
                double a = i * 0.5236 + Math.sin(now * 0.004 + i) * 0.05;
                p.line(at(14, a, y), at(20, a + 0.4, 11), 0.05, col(rose, 0.5 * k), col(red, 0.05 * k));
            }
            for (int i = 0; i < 6; i++) p.line(at(3 + i, i * 1.05, y), at(5 + i * 1.5, i * 1.05 + 0.2, 0), 2.2, col(red, 0.12 * k), col(red, 0));
            Random r = new Random(8);
            for (int i = 0; i < 170; i++) {
                double sp = 0.03 + r.nextDouble() * 0.05, h = 34 - (now * sp + r.nextDouble() * 34) % 34, a = r.nextDouble() * 6.283 + Math.sin(now * 0.012 + i) * 0.12, rr = Math.sqrt(r.nextDouble()) * 23, t = now * (0.05 + r.nextDouble() * 0.06) + i;
                Vec3 q = at(rr, a, h), u = new Vec3(Math.cos(t), Math.sin(t * 1.3) * 0.7, Math.sin(t)).scale(0.13), v = new Vec3(-Math.sin(t) * 0.6, Math.cos(t * 0.9), Math.cos(t) * 0.6).scale(0.09);
                int d = col(mix(red, rose, r.nextDouble() * 0.6), Math.min(1, h / 3) * 0.95 * k);
                p.quad(q.subtract(u), q.subtract(v), q.add(u), q.add(v), d, d, d, d);
            }
        }

        /** Rufus, quatrieme forme : lumiere bleue de l'air ionise, anneaux d'orbites. */
        static void prompt(UraniumBosses.Client.Pen p, double now, double k) {
            int blue = 0x4FB8FF, white = 0xE8F8FF;
            Mob b = boss;
            Vec3 o = (b == null ? c : b.getPosition((float) UraniumBosses.Client.part())).add(0, UraniumRufus.CORE_H, 0);
            double beat = Math.pow(Math.abs(Math.sin(now * 0.09)), 6);
            for (int i = 0; i < 3; i++) {
                double R = 5.5 + i * 2.6 + beat, tilt = 0.5 + i * 0.7 + now * 0.012 * (i % 2 == 0 ? 1 : -1), spin = now * (0.05 + i * 0.02);
                Vec3 pr = null;
                for (int j = 0; j <= 48; j++) {
                    double a = j * Math.PI / 24, X = Math.cos(a) * R, Z = Math.sin(a) * R;
                    Vec3 q = o.add(X * Math.cos(spin * 0.2), Z * Math.sin(tilt), Z * Math.cos(tilt) + X * Math.sin(spin * 0.2));
                    double al = k * (0.25 + 0.75 * Math.pow(0.5 + 0.5 * Math.cos(a - spin), 8));
                    if (pr != null) p.line(pr, q, 0.12, col(blue, al), col(white, al));
                    pr = q;
                }
            }
            for (int i = 0; i < 9; i++) { // colonnes de lumiere au bord de l'arene
                double a = i * 0.698 + 0.2, h = 40 + 14 * Math.sin(now * 0.02 + i * 2);
                p.line(at(33, a, 0), at(33, a, h), 1.6, col(blue, (0.26 + 0.2 * beat) * k), col(blue, 0));
                p.line(at(33, a, 0), at(33, a, h * 0.7), 0.35, col(white, 0.6 * k), col(blue, 0));
            }
            Random r = new Random(12);
            for (int i = 0; i < 120; i++) { // l'air s'allume et monte
                double a = r.nextDouble() * 6.283, rr = Math.sqrt(r.nextDouble()) * 31, h = (now * (0.05 + r.nextDouble() * 0.09) + r.nextDouble() * 20) % 20;
                Vec3 q = at(rr, a, h);
                p.line(q, q.add(0, 0.45, 0), 0.04, col(blue, 0), col(white, Math.sin(Math.PI * h / 20) * 0.8 * k));
            }
        }
    }
}
