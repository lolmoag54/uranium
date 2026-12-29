package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.function.Supplier;

import com.mojang.serialization.Codec;

import net.mcreator.uranium.entity.DemonCoreEntity;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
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
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Ground Zero : la dimension du boss final (element MCreator GroundZero + biome AshenPlain). Code personnalise verrouille.
 *
 *  - Terrain : la feature « uranium:ground_zero_terrain » (ajoutee au biome par data/uranium/neoforge/biome_modifier) dessine tout,
 *    chunk par chunk, avec les fonctions ci-dessous : arene (arena), plaine de cendre, tours de refroidissement, arbres morts, pylones.
 *    La dimension est « vide » dans MCreator : couleurs, lumiere, ambiance et particules se reglent dans MCreator.
 *  - Arene : centre 0 64 0, rayon 34. arena(x, y, z) donne le bloc d'origine de chaque position : c'est ce qui permet de reparer le sol.
 *  - Porte : structure « ground_zero_gate » du Wasteland (tools/atelier/porte_zero.js). L'assemblage critique ne se fabrique plus : on le trouve sur son autel, ou personne ne
 *    peut le casser. L'oeil critique (critical_eye) montre la porte la plus proche.
 *  - Entree : bloc Critical Assembly (element MCreator). On l'arme avec une demi-sphere de beryllium (beryllium_half, depuis le 2026-12-29) ; tant que Rufus n'est pas battu, on y retourne gratuitement.
 *  - Ciel : eclipse, aurores et etoiles dessinees par Client.sky ; la couleur suit la phase du boss.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumGroundZero {
    static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "ground_zero"));
    static final int FLOOR = 64;              // les pieds des joueurs
    static final double RADIUS = 34, SAFE = 9.5;  // rayon de l'arene ; disque central qui ne s'effondre jamais
    static final int MONOLITHS = 6;
    static final double MONO_R = 24;
    static final Vec3 CENTER = new Vec3(0.5, FLOOR, 0.5), ENTRY = new Vec3(0.5, FLOOR, 57.5), RIFT = new Vec3(0.5, FLOOR + 1.4, 65.5);
    static final String ASSEMBLY = "critical_assembly", CORE = UraniumShrines.HALF, HOME = "uranium_ground_zero_home", EYE = "critical_eye", SEEN = "uranium_seen_gate";
    static final TagKey<Structure> GATES = TagKey.create(Registries.STRUCTURE, Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "ground_zero_gate"));
    /** Rayon de recherche de l'oeil, en mailles de 32 troncons (512 blocs) : 8 = environ 4000 blocs. Avec 100, une recherche vaine gelait le serveur pres de trois minutes. */
    static final int REACH = 8;
    /** Centre du grand anneau, depuis l'autel (structure non tournee) : 7 blocs derriere, 10 plus haut. */
    static final double RING_BACK = 7, RING_UP = 10;

    /** Le combat est-il disponible ? (garde dans la sauvegarde du monde, sur l'overworld) */
    static final AttachmentType<Boolean> ARMED = AttachmentType.<Boolean>builder(() -> false).serialize(Codec.BOOL.fieldOf("armed")).build();

    static boolean in(Level l) { return l.dimension().equals(KEY); }
    static boolean armed(ServerLevel l) { return l.getServer().overworld().getData(ARMED); }
    static void arm(ServerLevel l, boolean v) { l.getServer().overworld().setData(ARMED, v); }

    // ================================================================== enregistrement (feature de terrain, donnee « arme »)
    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.FEATURE, Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "ground_zero_terrain"), (Supplier<Feature<?>>) Terrain::new);
        e.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "ground_zero_armed"), () -> ARMED);
    }

    // ================================================================== bruit
    static double hash(int x, int z, int s) {
        long h = x * 374761393L + z * 668265263L + s * 2147483647L;
        h = (h ^ (h >>> 13)) * 1274126177L;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / (double) 0x1000000;
    }

    static double noise(double x, double z, int s) {
        int i = Mth.floor(x), j = Mth.floor(z);
        double u = x - i, v = z - j;
        u = u * u * (3 - 2 * u);
        v = v * v * (3 - 2 * v);
        return Mth.lerp(v, Mth.lerp(u, hash(i, j, s), hash(i + 1, j, s)), Mth.lerp(u, hash(i, j + 1, s), hash(i + 1, j + 1, s)));
    }

    static double fbm(double x, double z, int s) { return noise(x, z, s) * 0.55 + noise(x * 2.1 + 7, z * 2.1, s + 1) * 0.28 + noise(x * 4.3, z * 4.3 + 3, s + 2) * 0.17; }

    static BlockState lead() { return BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "blockdeplomb")).defaultBlockState(); }

    // ================================================================== arene
    /** Indice du monolithe de plomb qui contient (x, z), ou -1. */
    static int monolith(int x, int z) {
        for (int k = 0; k < MONOLITHS; k++) {
            double a = Math.PI * 2 * k / MONOLITHS, c = Math.cos(a), s = Math.sin(a), u = x * c + z * s - MONO_R, v = -x * s + z * c;
            if (Math.abs(u) <= 1.3 && Math.abs(v) <= 2.7) return k;
        }
        return -1;
    }

    static Vec3 monolithPos(int k) {
        double a = Math.PI * 2 * k / MONOLITHS;
        return new Vec3(0.5 + Math.cos(a) * MONO_R, FLOOR, 0.5 + Math.sin(a) * MONO_R);
    }

    /** Bloc d'origine de l'arene (null = hors de l'arene). */
    static BlockState arena(int x, int y, int z) {
        double r = Math.sqrt(x * x + z * z);
        if (r > 39 || y < 44 || y > 92) return null;
        double h = hash(x, z * 31 + y, 5), deg = (Math.toDegrees(Math.atan2(z, x)) + 360) % 360;
        BlockState air = Blocks.AIR.defaultBlockState();
        boolean gate = z > 0 && Math.abs(x) <= 3;
        if (r < RADIUS) {
            if (y == 44) return (h < 0.34 ? Blocks.SEA_LANTERN : Blocks.DARK_PRISMARINE).defaultBlockState();
            if (y <= 50) return Blocks.WATER.defaultBlockState();
            if (y <= 60) return air;
            if (y <= 62) return (h < 0.2 ? Blocks.COBBLED_DEEPSLATE : Blocks.DEEPSLATE).defaultBlockState();
            if (y == 63) return floor(x, z, r, deg, h);
            int k = monolith(x, z);
            if (k >= 0) {
                double a = Math.PI * 2 * k / MONOLITHS, v = -x * Math.sin(a) + z * Math.cos(a);
                int top = FLOOR + 7 + (int) Math.round(v * 0.5 * (k % 2 == 0 ? 1 : -1));
                if (y > top) return air;
                return y == FLOOR ? Blocks.POLISHED_BLACKSTONE.defaultBlockState() : y == FLOOR + 5 && Math.abs(v) < 1.2 ? Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState() : lead();
            }
            if (r > 30.4 && r < 32.2) { // braseros
                double q = (deg + 22.5) % 45 - 22.5 + 0, off = Math.abs(((deg - 22.5) % 45 + 45) % 45);
                off = Math.min(off, 45 - off);
                if (off * Math.PI / 180 * r < 0.75 && !gate) return y <= FLOOR + 1 ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : y == FLOOR + 2 ? Blocks.SOUL_SOIL.defaultBlockState() : y == FLOOR + 3 ? Blocks.SOUL_FIRE.defaultBlockState() : air;
            }
            return air;
        }
        // mur du puits et couronne d'arches en ruine
        if (y <= 63) return (y == 63 && r < 35.2 ? Blocks.CHISELED_DEEPSLATE : h < 0.18 ? Blocks.CRACKED_DEEPSLATE_BRICKS : h < 0.3 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_BRICKS).defaultBlockState();
        if (gate) return air;
        int k = (int) Math.round(deg / 22.5) % 16;
        double d = Math.abs(Mth.wrapDegrees(deg - k * 22.5)) * Math.PI / 180 * r;
        int hp = 9 + (int) (hash(k, 3, 9) * 12);
        BlockState brick = (h < 0.2 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : h < 0.26 ? Blocks.GILDED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS).defaultBlockState();
        if (r < 38 && d < 1.7) return y < FLOOR + hp - (hash(x, z, 4) < 0.4 ? 1 : 0) ? brick : air;
        if (r < 37.4 && r > 34.9) {
            double g = deg / 22.5, u = (g - Math.floor(g)) * 2 - 1; // -1..1 entre deux piliers
            int k0 = (int) Math.floor(g) % 16, k1 = (k0 + 1) % 16;
            double lim = Math.min(9 + (int) (hash(k0, 3, 9) * 12), 9 + (int) (hash(k1, 3, 9) * 12));
            if (hash(k0, 8, 9) > 0.35 && lim >= 11 && k0 != 3 && k0 != 4) { // arc gothique
                double ya = 8 + 6 * (1 - Math.pow(Math.abs(u), 1.6));
                double yy = y - FLOOR;
                if (yy >= ya && yy <= ya + 1.6 && yy < lim + 5) return brick;
            }
            if (y < FLOOR + 1 + (int) (noise(x * 0.4, z * 0.4, 6) * 3.2)) return brick;
        }
        return air;
    }

    /** Dallage : trefle radioactif en plomb, lignes de lumiere, dalles usees. */
    static BlockState floor(int x, int z, double r, double deg, double h) {
        double s = (deg + 30) % 120, edge = Math.min(Math.abs(s), Math.min(Math.abs(s - 60), Math.abs(s - 120))) * Math.PI / 180 * r;
        boolean blade = s < 60 && r > 5.4 && r < 14;
        if (r < 2.6) return lead();
        if (r < 3.7) return Blocks.SEA_LANTERN.defaultBlockState();
        if (r > 4.6 && r < 14 && edge < 0.55) return Blocks.CRYING_OBSIDIAN.defaultBlockState();
        if (blade) return lead();
        if (r >= 14.4 && r < 15.4) return (hash(x, z, 12) < 0.72 ? Blocks.SEA_LANTERN : Blocks.POLISHED_BLACKSTONE).defaultBlockState();
        if (r >= 30.6 && r < 31.5 && deg % 15 < 8) return Blocks.SEA_LANTERN.defaultBlockState();
        double a = deg % 22.5 * Math.PI / 180 * r;
        if (r > 15.4 && Math.min(a, 22.5 * Math.PI / 180 * r - a) < 0.5) return Blocks.POLISHED_BASALT.defaultBlockState();
        double n = noise(x * 0.22, z * 0.22, 14);
        return (h < 0.10 ? Blocks.CRACKED_DEEPSLATE_TILES : h < 0.17 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : n > 0.6 ? Blocks.POLISHED_BLACKSTONE_BRICKS : n > 0.35 ? Blocks.DEEPSLATE_TILES : Blocks.POLISHED_DEEPSLATE).defaultBlockState();
    }

    // ================================================================== plaine
    static boolean road(int x, int z) { return z > 30 && z < 72 && (Math.abs(x) <= 4 || Math.hypot(x, z - 60) < 10); }

    static double height(int x, int z) {
        double r = Math.sqrt(x * x + z * z), far = 70 + (fbm(x / 58.0, z / 58.0, 20) - 0.5) * 17 + Math.pow(Math.abs(fbm(x / 95.0, z / 95.0, 25) - 0.5) * 2, 0.8) * 9;
        double k = Mth.clamp((r - 38) / 34, 0, 1), rim = Math.exp(-Math.pow((r - 74) / 15, 2)) * (5 + 7 * noise(x / 13.0, z / 13.0, 30));
        double y = Mth.lerp(k * k * (3 - 2 * k), 61 + noise(x / 6.0, z / 6.0, 31) * 2.5, far) + rim;
        if (z > 28 && z < 84) { // la route et la place d'arrivee sont plates
            double d = Math.hypot(x, z - 60) - 11;
            if (z <= 60) d = Math.min(d, Math.abs(x) - 5);
            double q = Mth.clamp(d / 9, 0, 1);
            y = Mth.lerp(q * q * (3 - 2 * q), FLOOR - 1, y);
        }
        return y;
    }

    static BlockState ash(int x, int z, int depth) {
        double n = fbm(x / 21.0, z / 21.0, 40), h = hash(x, z, 41);
        if (depth == 0) {
            if (Math.abs(fbm(x / 34.0, z / 34.0, 45) - 0.5) < 0.012) return Blocks.CRYING_OBSIDIAN.defaultBlockState(); // failles lumineuses
            if (Math.abs(fbm(x / 34.0, z / 34.0, 45) - 0.5) < 0.03) return Blocks.BLACKSTONE.defaultBlockState();
        }
        if (n < 0.36) return (h < 0.5 ? Blocks.DEAD_BRAIN_CORAL_BLOCK : Blocks.DEAD_TUBE_CORAL_BLOCK).defaultBlockState();
        if (n < 0.46) return (h < 0.6 ? Blocks.TUFF : Blocks.DEAD_FIRE_CORAL_BLOCK).defaultBlockState();
        if (n < 0.55) return (h < 0.7 ? Blocks.SMOOTH_BASALT : Blocks.TUFF).defaultBlockState();
        if (n < 0.64) return (h < 0.75 ? Blocks.SOUL_SOIL : Blocks.SMOOTH_BASALT).defaultBlockState();
        return (h < 0.6 ? Blocks.BLACKSTONE : Blocks.COBBLED_DEEPSLATE).defaultBlockState();
    }

    // tours de refroidissement : x, z, rayon de base, hauteur, graine
    static final int[][] TOWERS = {{-84, -66, 23, 50, 1}, {58, -98, 25, 56, 2}, {112, -14, 21, 46, 3}, {-118, 40, 22, 44, 4}, {74, 92, 20, 40, 5}, {-30, -150, 26, 60, 6}};

    interface Put { void set(int x, int y, int z, BlockState s); }

    static final class Terrain extends Feature<NoneFeatureConfiguration> {
        Terrain() { super(NoneFeatureConfiguration.CODEC); }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
            WorldGenLevel l = c.level();
            int x0 = c.origin().getX() & ~15, z0 = c.origin().getZ() & ~15;
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            Put put = (x, y, z, s) -> {
                if (x >= x0 && x < x0 + 16 && z >= z0 && z < z0 + 16 && y > 0 && y < 250) l.setBlock(p.set(x, y, z), s, 2);
            };
            for (int x = x0; x < x0 + 16; x++) for (int z = z0; z < z0 + 16; z++) {
                double r = Math.sqrt(x * x + z * z);
                if (r <= 39) {
                    for (int y = 44; y <= 92; y++) {
                        BlockState s = arena(x, y, z);
                        if (s != null && !s.isAir()) put.set(x, y, z, s);
                    }
                    if (r < 38) continue;
                }
                int h = (int) Math.floor(height(x, z));
                boolean road = road(x, z);
                // assez epais pour qu'aucune falaise ne laisse voir le vide dessous
                double low = Math.min(Math.min(height(x - 1, z), height(x + 1, z)), Math.min(height(x, z - 1), height(x, z + 1)));
                int thick = Mth.clamp(h - (int) Math.floor(low) + 3, 6 + (r < 60 ? 6 : 0), 60);
                for (int d = 0; d < thick; d++) {
                    BlockState s = road && d == 0 ? (hash(x, z, 50) < 0.3 ? Blocks.CRACKED_DEEPSLATE_TILES : hash(x, z, 50) < 0.55 ? Blocks.POLISHED_BLACKSTONE_BRICKS : hash(x, z, 50) < 0.7 ? Blocks.GRAVEL : Blocks.DEEPSLATE_TILES).defaultBlockState()
                            : d < 2 ? ash(x, z, d) : d < 4 ? Blocks.BASALT.defaultBlockState() : Blocks.DEEPSLATE.defaultBlockState();
                    if (r <= 39 && h - d >= 44 && arena(x, h - d, z) != null && !arena(x, h - d, z).isAir()) continue;
                    put.set(x, h - d, z, s);
                }
                for (int[] t : TOWERS) tower(put, t, x, z, h);
                // cendres eparses
                if (!road && r > 40 && hash(x, z, 60) < 0.10) put.set(x, h + 1, z, (hash(x, z, 61) < 0.5 ? Blocks.TUFF_SLAB : Blocks.BLACKSTONE_SLAB).defaultBlockState());
            }
            int cell = 18, i0 = Math.floorDiv(x0 - 14, cell), i1 = Math.floorDiv(x0 + 30, cell), j0 = Math.floorDiv(z0 - 14, cell), j1 = Math.floorDiv(z0 + 30, cell);
            for (int i = i0; i <= i1; i++) for (int j = j0; j <= j1; j++) structure(put, i, j, cell);
            return true;
        }
    }

    static void tower(Put put, int[] t, int x, int z, int ground) {
        double dx = x - t[0], dz = z - t[1], d = Math.sqrt(dx * dx + dz * dz);
        if (d > t[2] + 3) return;
        double a = Math.atan2(dz, dx), top = t[3] * (0.72 + 0.28 * noise(a * 2.2 + 9, t[4] * 3.3, 70)) - Math.max(0, 1 - Math.abs(Mth.wrapDegrees(Math.toDegrees(a) - 60 * t[4])) / 34) * t[3] * 0.62; // breche
        int base = 60;
        for (int y = base; y < base + top + 10; y++) {
            double k = (y - base - 10) / (double) t[3], rad = t[2] * (0.60 + 0.40 * Math.pow(Math.abs(k - 0.72) / 0.72, 1.7));
            if (y < base + 10) rad = t[2];
            if (Math.abs(d - rad) <= 0.85 && y - base - 10 < top && (y >= base + 10 || Math.floorMod((int) Math.round(a * t[2] / 1.6), 4) == 0)) {
                double h = hash(x + y * 7, z, 71);
                put.set(x, y, z, (h < 0.12 ? Blocks.CRACKED_STONE_BRICKS : h < 0.2 ? Blocks.TUFF : (y / 9) % 2 == 0 ? Blocks.LIGHT_GRAY_CONCRETE : Blocks.ANDESITE).defaultBlockState());
            }
        }
        if (d < t[2] * 0.5 && hash(x, z, 72) < 0.16) put.set(x, ground, z, Blocks.SEA_LANTERN.defaultBlockState()); // il reste de la lumiere au fond
    }

    static void structure(Put put, int i, int j, int cell) {
        int x = i * cell + 4 + (int) (hash(i, j, 80) * 10), z = j * cell + 4 + (int) (hash(i, j, 81) * 10);
        double r = Math.sqrt(x * x + z * z), q = hash(i, j, 82);
        if (r < 50 || z > 26 && z < 80 && Math.abs(x) < 15) return;
        for (int[] t : TOWERS) if (Math.hypot(x - t[0], z - t[1]) < t[2] + 6) return;
        Random rnd = new Random(i * 7919L + j * 104729L);
        int y = (int) Math.floor(height(x, z)) + 1;
        if (q < 0.30) { // arbre mort
            BlockState w = (rnd.nextInt(3) == 0 ? Blocks.STRIPPED_PALE_OAK_WOOD : Blocks.PALE_OAK_WOOD).defaultBlockState();
            int h = 5 + rnd.nextInt(6);
            double lx = (rnd.nextDouble() - 0.5) * 0.4, lz = (rnd.nextDouble() - 0.5) * 0.4;
            for (int k = -1; k < h; k++) put.set((int) Math.round(x + lx * k), y + k, (int) Math.round(z + lz * k), w);
            for (int b = 0; b < 3 + rnd.nextInt(3); b++) {
                double a = rnd.nextDouble() * 6.28, up = 0.4 + rnd.nextDouble() * 0.7;
                int s = 2 + rnd.nextInt(h - 3), n = 2 + rnd.nextInt(3);
                for (int k = 1; k <= n; k++) put.set((int) Math.round(x + lx * s + Math.cos(a) * k), (int) Math.round(y + s + up * k), (int) Math.round(z + lz * s + Math.sin(a) * k), w);
            }
        } else if (q < 0.44) { // eclat de roche souleve par l'explosion, penche vers l'exterieur
            double a = Math.atan2(z, x), h = 6 + rnd.nextDouble() * 11, w = 1.6 + rnd.nextDouble() * 1.8;
            for (int k = -3; k < h; k++) {
                double cx = x + Math.cos(a) * k * 0.55, cz = z + Math.sin(a) * k * 0.55, s = w * (1 - Math.max(0, k) / h);
                for (int u = -3; u <= 3; u++) for (int v = -3; v <= 3; v++) if (Math.abs(u) + Math.abs(v) <= s + 0.4) put.set((int) Math.round(cx + u), y + k, (int) Math.round(cz + v), (rnd.nextInt(4) == 0 ? Blocks.SMOOTH_BASALT : Blocks.BLACKSTONE).defaultBlockState());
            }
        } else if (q < 0.50) { // pylone electrique tordu
            int h = 18 + rnd.nextInt(8);
            double lx = (rnd.nextDouble() - 0.5) * 0.25;
            BlockState bar = Blocks.IRON_BLOCK.defaultBlockState(), fine = Blocks.IRON_BARS.defaultBlockState();
            for (int k = 0; k < h; k++) {
                double s = 2.6 * (1 - k / (h * 1.15));
                int cx = (int) Math.round(x + lx * k);
                for (int u = -1; u <= 1; u += 2) for (int v = -1; v <= 1; v += 2) put.set((int) Math.round(cx + u * s), y + k, (int) Math.round(z + v * s), k % 5 == 0 ? bar : fine);
                if (k == h - 4 || k == h - 9) for (int u = -6; u <= 6; u++) put.set(cx + u, y + k, z, fine);
            }
        } else if (q < 0.57) { // pan de mur de beton
            int w = 5 + rnd.nextInt(5);
            boolean ax = rnd.nextBoolean();
            for (int u = 0; u < w; u++) {
                int h = 1 + (int) (noise(u * 0.7 + i, j, 83) * 6);
                for (int k = 0; k < h; k++) if (!(k == 2 && u % 3 == 1)) put.set(ax ? x + u : x, y + k, ax ? z : z + u, (rnd.nextInt(4) == 0 ? Blocks.CRACKED_STONE_BRICKS : Blocks.GRAY_CONCRETE).defaultBlockState());
            }
        }
    }

    /** Remet l'arene a neuf (sol, monolithes, braseros). */
    static void rebuild(ServerLevel l) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = -34; x <= 34; x++) for (int z = -34; z <= 34; z++) {
            if (x * x + z * z >= RADIUS * RADIUS) continue;
            for (int y = 61; y <= FLOOR + 10; y++) {
                BlockState s = arena(x, y, z);
                if (s != null && l.getBlockState(p.set(x, y, z)).getBlock() != s.getBlock()) l.setBlock(p, s, 2 | 16);
            }
        }
    }

    // ================================================================== entree et sortie
    static final Map<UUID, Long> BUSY = new HashMap<>();

    @SubscribeEvent
    public static void onUseBlock(PlayerInteractEvent.RightClickBlock e) {
        if (!BuiltInRegistries.BLOCK.getKey(e.getLevel().getBlockState(e.getPos()).getBlock()).equals(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, ASSEMBLY))) return;
        if (e.getEntity().isSecondaryUseActive()) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getLevel() instanceof ServerLevel l) || !(e.getEntity() instanceof ServerPlayer sp)) return;
        call(sp, l, e.getPos().immutable());
    }

    /** Sans porte dans le monde : la demi-sphere appelle Rufus sur place. */
    static void wake(ServerPlayer sp, ServerLevel l) { call(sp, l, sp.blockPosition()); }

    private static void call(ServerPlayer sp, ServerLevel l, BlockPos at) {
        if (in(l) || BUSY.getOrDefault(sp.getUUID(), 0L) > l.getGameTime()) return;
        if (l.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) { say(sp, "Rufus does not wake in peaceful difficulty."); return; }
        if (!armed(l) && !UraniumBosses.holds(sp.getMainHandItem(), CORE)) { say(sp, "It needs the other half: a Beryllium Half Sphere."); return; }
        ServerLevel gz = l.getServer().getLevel(KEY);
        UraniumRufus f = gz == null ? null : fight(gz);
        if (f != null && f.awake()) { start(sp, l, at); return; } // le combat a deja commence : on le rejoint
        UraniumSquad.ask(sp, "Rufus", UraniumRufus.BLUE, UraniumArenas.PARTY, n -> {
            if (sp.level() != l || sp.position().distanceTo(Vec3.atCenterOf(at)) > UraniumArenas.PARTY || BUSY.getOrDefault(sp.getUUID(), 0L) > l.getGameTime()) return;
            squad = n;
            start(sp, l, at);
        });
    }

    /** Difficulte choisie devant l'assemblage (0 : selon les joueurs presents). */
    static int squad;

    static void start(ServerPlayer sp, ServerLevel l, BlockPos at) {
        if (!armed(l)) {
            if (!UraniumBosses.holds(sp.getMainHandItem(), CORE)) { say(sp, "It needs the other half: a Beryllium Half Sphere."); return; }
            if (!sp.isCreative()) sp.getMainHandItem().shrink(1);
            arm(l, true);
        }
        Vec3 c = Vec3.atCenterOf(at);
        BUSY.put(sp.getUUID(), l.getGameTime() + 100);
        for (ServerPlayer p : l.players()) if (p.position().distanceTo(c) <= UraniumArenas.PARTY) UraniumTechTree.TechTreeCommon.grant(p, ASSEMBLY); // il ne se ramasse plus : s'en servir suffit
        StructureStart g = gate(l, at);
        if (g != null) awaken(l, ring(l, g, at));
        depart(l, c);
    }

    // ================================================================== la porte du Wasteland
    /** La porte qui contient ce bloc, ou null. */
    static StructureStart gate(ServerLevel l, BlockPos p) {
        StructureStart s = l.structureManager().getStructureWithPieceAt(p, GATES);
        return s.isValid() ? s : null;
    }

    /** Centre de l'anneau : la structure peut etre tournee, on le cherche des quatre cotes de l'autel (son bord haut est a RING_UP + 12). */
    static Vec3 ring(ServerLevel l, StructureStart g, BlockPos altar) {
        Vec3 a = Vec3.atCenterOf(altar);
        for (Direction d : Direction.Plane.HORIZONTAL) {
            BlockPos foot = BlockPos.containing(a.x + d.getStepX() * RING_BACK, a.y + RING_UP - 12, a.z + d.getStepZ() * RING_BACK), top = foot.above(24);
            if (!l.getBlockState(top).isAir()) return a.add(d.getStepX() * RING_BACK, RING_UP, d.getStepZ() * RING_BACK);
        }
        return a.add(0, RING_UP, 0);
    }

    /** L'anneau s'allume pendant que l'assemblage s'emballe. */
    static void awaken(ServerLevel l, Vec3 o) {
        UraniumBosses.fx(l, UraniumBosses.IMPLODE, o, 14, 0, 0, 58, UraniumRufus.BLUE);
        UraniumBosses.fx(l, UraniumBosses.RAYS, o, 12, 0, 0, 62, 0xBFEFFF);
        for (int i = 0; i < 6; i++) { int k = i; UraniumBosses.later(6 + i * 9, () -> { UraniumBosses.fx(l, UraniumBosses.SPHERE, o, 1 + k, 3 + k * 1.5, 0, 12, UraniumRufus.BLUE); UraniumBosses.bolt(l, o.add(UraniumBosses.dir(k * 60).scale(9)).add(0, 6, 0), o, 9, k % 2 == 0 ? 0xFFFFFF : UraniumRufus.BLUE); UraniumBosses.sound(l, o, "entity.lightning_bolt.impact", 3, 0.6f + k * 0.1f); }); }
        UraniumBosses.later(60, () -> { UraniumBosses.fx(l, UraniumBosses.SPHERE, o, 1, 26, 0, 20, 0xBFEFFF); UraniumBosses.fx(l, UraniumBosses.PILLAR, o.add(0, -RING_UP, 0), 3, 90, 0, 40, UraniumRufus.BLUE); });
    }

    static boolean waste(Level l) { return l.dimension().identifier().equals(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "radioactivewasteland")); }

    /** L'assemblage de la porte ne se casse pas : les autres joueurs en ont besoin. Ailleurs (anciens mondes), il reste un bloc normal. */
    @SubscribeEvent
    public static void onBreakAltar(net.neoforged.neoforge.event.level.block.BreakBlockEvent e) {
        if (!(e.getLevel() instanceof ServerLevel l) || !waste(l) || e.getPlayer() == null || e.getPlayer().isCreative()) return;
        if (!BuiltInRegistries.BLOCK.getKey(l.getBlockState(e.getPos()).getBlock()).getPath().equals(ASSEMBLY) || gate(l, e.getPos()) == null) return;
        e.setCanceled(true);
        if (e.getPlayer() instanceof ServerPlayer p) say(p, "It only answers here. Leave it where it is.");
    }

    /** Pres d'une porte : un battement, une lueur dans l'anneau, et son nom la premiere fois. */
    @SubscribeEvent
    public static void onGate(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel l) || l.getGameTime() % 60 != 0 || !waste(l)) return;
        java.util.Set<BlockPos> done = new java.util.HashSet<>();
        for (ServerPlayer p : l.players()) {
            StructureStart g = gate(l, p.blockPosition());
            if (g == null) continue;
            BlockPos m = g.getBoundingBox().getCenter();
            if (!p.getPersistentData().getBooleanOr(SEEN, false)) {
                p.getPersistentData().putBoolean(SEEN, true);
                p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket(15, 60, 20));
                p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(Component.literal("Somebody left the halves apart").withStyle(ChatFormatting.AQUA)));
                p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(Component.literal("The Gate to Ground Zero")));
            }
            if (!done.add(m)) continue;
            BlockPos altar = altar(l, g);
            if (altar == null) continue;
            Vec3 o = ring(l, g, altar);
            UraniumBosses.sound(l, o, "block.beacon.ambient", 3, 0.5f);
            UraniumBosses.fx(l, UraniumBosses.IMPLODE, o, 6, 0, 0, 40, UraniumRufus.BLUE);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, o, 1.2, 2.2, 0, 40, UraniumRufus.BLUE);
        }
    }

    static BlockPos altar(ServerLevel l, StructureStart g) {
        BlockPos m = g.getBoundingBox().getCenter();
        for (int y = g.getBoundingBox().minY(); y <= g.getBoundingBox().maxY(); y++) { BlockPos q = new BlockPos(m.getX(), y, m.getZ()); if (BuiltInRegistries.BLOCK.getKey(l.getBlockState(q).getBlock()).getPath().equals(ASSEMBLY)) return q; }
        return null;
    }

    static final String[] WINDS = {"south", "south-west", "west", "north-west", "north", "north-east", "east", "south-east"};

    /** Oeil critique : une trainee bleue file vers la porte la plus proche. Reutilisable, 4 secondes de repos. */
    @SubscribeEvent
    public static void onEye(PlayerInteractEvent.RightClickItem e) {
        if (!UraniumBosses.holds(e.getItemStack(), EYE) || e.getEntity().getCooldowns().isOnCooldown(e.getItemStack())) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getLevel() instanceof ServerLevel l) || !(e.getEntity() instanceof ServerPlayer p)) return;
        p.getCooldowns().addCooldown(e.getItemStack(), 80);
        p.swing(e.getHand(), true);
        if (!waste(l)) { say(p, "It sees nothing here. It only looks around in the Wasteland."); return; }
        BlockPos at = l.findNearestMapStructure(GATES, p.blockPosition(), REACH, false);
        if (at == null) { say(p, "It cannot find any gate."); return; }
        trail(l, p, at, "Gate to Ground Zero", UraniumRufus.BLUE, "The gate is right here.");
    }

    /** Une trainee de lumiere file vers « at » ; aussi pour les sanctuaires (UraniumShrines). */
    static void trail(ServerLevel l, ServerPlayer p, BlockPos at, String title, int color, String here) {
        Vec3 d = new Vec3(at.getX() + 0.5 - p.getX(), 0, at.getZ() + 0.5 - p.getZ());
        Vec3 eye = p.getEyePosition();
        int far = (int) Math.round(d.length());
        if (far < 36) {
            UraniumBosses.fx(l, UraniumBosses.RAYS, eye.add(p.getLookAngle()), 3, 0, 0, 24, color);
            UraniumBosses.sound(l, eye, "block.beacon.activate", 1.4f, 1.6f);
            p.sendOverlayMessage(Component.literal(here).withColor(color));
            return;
        }
        Vec3 v = d.normalize().scale(1.5).add(0, 0.28, 0), from = eye.add(d.normalize().scale(0.8));
        UraniumBosses.fx(l, UraniumBosses.QUILL, from, v.x, v.y, v.z, 34, color);
        UraniumBosses.fx(l, UraniumBosses.RING, p.position().add(0, 0.1, 0), 0.4, 3, 0.5, 10, color);
        for (int i = 0; i < 34; i++) { int k = i; UraniumBosses.later(i + 1, () -> { Vec3 q = from.add(v.scale(k)); UraniumVfx.puffs(l, net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, true, true, q.x, q.y, q.z, 5, 0.15, 0.15, 0.15, 0.01); UraniumVfx.puffs(l, net.minecraft.core.particles.ParticleTypes.GLOW, true, true, q.x, q.y, q.z, 2, 0.1, 0.1, 0.1, 0); }); }
        UraniumBosses.sound(l, eye, "entity.ender_eye.launch", 1.4f, 0.7f);
        UraniumBosses.sound(l, eye, "block.amethyst_block.resonate", 1.4f, 1.3f);
        String wind = WINDS[Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(-d.x, d.z)) / 45), 8)];
        p.sendOverlayMessage(Component.literal(title + ": " + far + " blocks, " + wind).withColor(color));
    }

    static void say(ServerPlayer p, String s) { p.sendOverlayMessage(Component.literal(s).withStyle(ChatFormatting.RED)); }

    /** Le tournevis glisse : eclair bleu, et tous les joueurs proches partent. */
    static void depart(ServerLevel l, Vec3 c) {
        UraniumBosses.fx(l, UraniumBosses.IMPLODE, c, 7, 0, 0, 58, UraniumRufus.BLUE);
        UraniumBosses.fx(l, UraniumBosses.CIRCLE, c.add(0, -0.45, 0), UraniumArenas.PARTY, 0, 0, 60, UraniumRufus.BLUE);
        UraniumBosses.fx(l, UraniumBosses.RAYS, c, 4, 0, 0, 60, UraniumRufus.BLUE);
        UraniumBosses.sound(l, c, "block.respawn_anchor.charge", 3, 0.5f);
        for (int i = 1; i <= 5; i++) {
            int k = i;
            UraniumBosses.later(i * 11, () -> {
                UraniumBosses.sound(l, c, "entity.warden.heartbeat", 4, 0.6f + k * 0.12f);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, c, 0.2 * k, 0, 0, 9, 0);
            });
        }
        UraniumBosses.later(60, () -> {
            UraniumBosses.fx(l, UraniumBosses.FLASH, c, 1, 0, 0, 26, 0xBFEFFF);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, c, 0.5, 9, 0, 14, UraniumRufus.BLUE);
            UraniumBosses.sound(l, c, "entity.lightning_bolt.thunder", 3, 0.6f);
            ServerLevel gz = l.getServer().getLevel(KEY);
            if (gz == null) return;
            int n = 0;
            for (ServerPlayer p : new ArrayList<>(l.players())) {
                if (p.position().distanceTo(c) > UraniumArenas.PARTY || p.isSpectator()) continue; // meme cercle que les autres boss
                CompoundTag t = new CompoundTag();
                t.putString("dim", l.dimension().identifier().toString());
                t.putDouble("x", p.getX());
                t.putDouble("y", p.getY());
                t.putDouble("z", p.getZ());
                p.getPersistentData().put(HOME, t);
                p.teleport(new TeleportTransition(gz, ENTRY.add(((n % 5) - 2) * 1.3, 0, n / 5), Vec3.ZERO, 180, 0, TeleportTransition.DO_NOTHING));
                UraniumCinematics.send(p, new UraniumCinematics.Scene(UraniumCinematics.ARRIVE_ZERO, CENTER.x, CENTER.y, CENTER.z, -1, 170, 0, 0x7FE0FF));
                n++;
                UraniumBosses.later(30, () -> {
                    if (p.level() == gz) UraniumBosses.toPlayer(p, UraniumBosses.TITLE, p.position(), 13, 0, 0, 100, 0x9FDFFF);
                });
            }
        });
    }

    static void home(ServerPlayer p) {
        CompoundTag t = p.getPersistentData().getCompoundOrEmpty(HOME);
        ServerLevel o = p.level().getServer().overworld(), l = o;
        Vec3 at = null;
        if (t.contains("dim")) {
            ServerLevel q = p.level().getServer().getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.parse(t.getStringOr("dim", "minecraft:overworld"))));
            if (q != null && q.dimension() != KEY) { l = q; at = new Vec3(t.getDoubleOr("x", 0), t.getDoubleOr("y", 100), t.getDoubleOr("z", 0)); }
        }
        if (at == null) {
            BlockPos s = o.getRespawnData().pos();
            at = Vec3.atBottomCenterOf(o.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, s));
        }
        p.teleport(new TeleportTransition(l, at, Vec3.ZERO, p.getYRot(), 0, TeleportTransition.DO_NOTHING));
        UraniumBosses.sound(l, at, "entity.player.teleport", 1, 0.7f);
    }

    // ================================================================== recompenses
    /** Tournevis de Slotin : clic droit = rayon Tcherenkov ; accroupi + clic droit = pas d'eclair. */
    @SubscribeEvent
    public static void onScrewdriver(PlayerInteractEvent.RightClickItem e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !UraniumBosses.holds(e.getItemStack(), "slotin_screwdriver")) return;
        Player p = e.getEntity();
        if (p.getCooldowns().isOnCooldown(e.getItemStack())) return;
        boolean jump = p.isSecondaryUseActive();
        p.getCooldowns().addCooldown(e.getItemStack(), jump ? 50 : 80);
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        e.getItemStack().hurtAndBreak(2, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        Vec3 eye = p.getEyePosition(), dir = p.getLookAngle();
        double max = jump ? 9 : 28;
        net.minecraft.world.phys.HitResult h = l.clip(new net.minecraft.world.level.ClipContext(eye, eye.add(dir.scale(max)), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, p));
        double len = h.getLocation().distanceTo(eye);
        if (jump) {
            Vec3 old = p.position();
            for (double d = len - 0.6; d > 0.5; d -= 0.5) {
                Vec3 to = eye.add(dir.scale(d)).add(0, -p.getEyeHeight() + 0.4, 0);
                if (!l.noCollision(p, p.getBoundingBox().move(to.subtract(old)))) continue;
                UraniumBosses.fx(l, UraniumBosses.SPHERE, old.add(0, 1, 0), 1.4, 0.2, 0, 7, UraniumRufus.BLUE);
                p.teleportTo(to.x, to.y, to.z);
                p.fallDistance = 0;
                UraniumBosses.fx(l, UraniumBosses.RING, to, 0.4, 3, 0.8, 7, UraniumRufus.BLUE);
                UraniumBosses.sound(l, to, "entity.enderman.teleport", 0.8f, 1.5f);
                break;
            }
            return;
        }
        Vec3 side = dir.cross(new Vec3(0, 1, 0)).normalize(), from = eye.add(dir.scale(0.8)).add(side.scale(0.35)).add(0, -0.35, 0), to = eye.add(dir.scale(len));
        Vec3 v = to.subtract(from);
        UraniumBosses.fx(l, UraniumBosses.BEAM, from, v.x, v.y, v.z, 26 << 8 | 9, UraniumRufus.BLUE);
        UraniumBosses.fx(l, UraniumBosses.SPHERE, to, 0.2, 2.2, 0, 8, UraniumRufus.BLUE);
        UraniumBosses.fx(l, UraniumBosses.SHAKE, p.position(), 0.3, 0, 0, 7, 0);
        UraniumBosses.sound(l, p.position(), "entity.warden.sonic_boom", 0.8f, 1.7f);
        UraniumBosses.sound(l, p.position(), "entity.guardian.attack", 1.2f, 1.6f);
        for (net.minecraft.world.entity.LivingEntity t : l.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new AABB(from, to).inflate(1.2))) {
            if (t == p || t instanceof Player || !t.isAlive()) continue;
            AABB bb = t.getBoundingBox().inflate(0.5);
            if (bb.contains(from) || bb.clip(from, to).isPresent()) UraniumBosses.hurt(l, p, t, 13, new Vec3(dir.x * 0.6, 0.15, dir.z * 0.6), 0);
        }
    }

    /** Le noyau endormi boit la radioactivite de celui qui le porte. */
    @SubscribeEvent
    public static void onCarry(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 10 != 0 || p.getData(UraniumRadiation.DOSE) <= 0) return;
        for (ItemStack s : p.getInventory()) if (UraniumBosses.holds(s, "sleeping_core")) { p.setData(UraniumRadiation.DOSE, Math.max(0, p.getData(UraniumRadiation.DOSE) - 60)); return; }
    }

    // ================================================================== vie de la dimension
    static UraniumRufus fight(ServerLevel l) {
        for (Map.Entry<Entity, UraniumBosses.Fight> e : UraniumBosses.FIGHTS.entrySet())
            if (e.getValue() instanceof UraniumRufus r && !r.ghost() && e.getKey().level() == l && !e.getKey().isRemoved()) return r;
        return null;
    }

    @SubscribeEvent
    public static void onTick(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel l) || !in(l) || l.players().isEmpty()) return;
        UraniumRufus f = fight(l);
        boolean on = f != null && f.awake();
        for (ServerPlayer p : new ArrayList<>(l.players())) {
            if (p.isSpectator()) continue;
            double r = Math.hypot(p.getX() - 0.5, p.getZ() - 0.5);
            CompoundTag d = p.getPersistentData();
            boolean inside = d.getBooleanOr("uranium_in_arena", false);
            if (r < 33) inside = true;
            if (!on || p.isDeadOrDying()) inside = r < 33;
            d.putBoolean("uranium_in_arena", inside);
            // bassin sous l'arene : il recrache les joueurs
            if (r < RADIUS + 0.5 && p.getY() < 58 || p.getY() < 30) {
                boolean pool = r < RADIUS + 0.5;
                double a = Math.atan2(p.getZ() - 0.5, p.getX() - 0.5);
                Vec3 to = pool ? new Vec3(0.5 + Math.cos(a) * 7.5, FLOOR + 0.2, 0.5 + Math.sin(a) * 7.5) : ENTRY;
                if (pool && !p.isCreative()) {
                    p.hurtServer(l, l.damageSources().magic(), 9);
                    p.setData(UraniumRadiation.DOSE, Math.min(1000, p.getData(UraniumRadiation.DOSE) + 140));
                }
                UraniumBosses.fx(l, UraniumBosses.PILLAR, p.position(), 1.2, 16, 0, 14, UraniumRufus.BLUE);
                p.teleportTo(to.x, to.y, to.z);
                p.setDeltaMovement(0, 0.35, 0);
                p.hurtMarked = true;
                p.fallDistance = 0;
                UraniumBosses.fx(l, UraniumBosses.RING, to, 0.5, 4, 1, 8, UraniumRufus.BLUE);
                UraniumBosses.sound(l, to, "entity.player.splash.high_speed", 1.5f, 0.6f);
                continue;
            }
            // mur de brume : on entre quand on veut, on ne sort pas pendant le combat
            if (on && inside && r > 34.2 && !p.isCreative()) {
                Vec3 in = CENTER.subtract(p.position()).multiply(1, 0, 1).normalize();
                p.setDeltaMovement(in.x * 0.7, 0.18, in.z * 0.7);
                p.hurtMarked = true;
                if (r > 38) p.teleportTo(0.5 - in.x * 32, FLOOR + 0.1, 0.5 - in.z * 32);
                if (l.getGameTime() % 10 == 0) say(p, "The fog will not let you leave.");
            }
            // faille de retour
            if (!on && p.position().add(0, 1, 0).distanceTo(RIFT) < 1.5) home(p);
        }
        if (l.getGameTime() % 20 != 0) return;
        if (f == null && armed(l) && l.isPositionEntityTicking(BlockPos.containing(CENTER)) && l.getEntitiesOfClass(DemonCoreEntity.class, new AABB(CENTER, CENTER).inflate(60)).isEmpty()) {
            rebuild(l);
            Entity b = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "demon_core")).create(l, EntitySpawnReason.TRIGGERED);
            if (b instanceof Mob m) {
                m.snapTo(CENTER.x, CENTER.y, CENTER.z, 0, 0);
                m.addTag(UraniumBosses.SUMMONED);
                UraniumBosses.data(m, 0, UraniumRufus.DORMANT);
                m.setPersistenceRequired();
                l.addFreshEntity(m);
            }
        }
    }

    /** L'arene ne se casse pas et ne se construit pas. */
    static boolean locked(Level l, BlockPos p, Player who) { return in(l) && p.getX() * p.getX() + p.getZ() * p.getZ() < 76 * 76 && (who == null || !who.isCreative()); }

    @SubscribeEvent
    public static void onBreak(net.neoforged.neoforge.event.level.block.BreakBlockEvent e) { if (e.getLevel() instanceof Level l && locked(l, e.getPos(), e.getPlayer())) e.setCanceled(true); }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent e) { if (e.getLevel() instanceof Level l && locked(l, e.getPos(), e.getEntity() instanceof Player p ? p : null)) e.setCanceled(true); }

    /** Les affaires d'un joueur mort l'attendent a l'entree, sans disparaitre. */
    @SubscribeEvent
    public static void onDrops(LivingDropsEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(p.level() instanceof ServerLevel l) || !in(l)) return;
        Random r = new Random();
        for (ItemEntity i : e.getDrops()) {
            i.setPos(ENTRY.x + (r.nextDouble() - 0.5) * 3, ENTRY.y + 0.4, ENTRY.z + (r.nextDouble() - 0.5) * 3);
            i.setDeltaMovement(Vec3.ZERO);
            i.setUnlimitedLifetime();
        }
    }

    // ================================================================== client : ciel, brume, faille, effets de Rufus
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        static final int[] TINT = {0x2E9BFF, 0xA04CFF, 0xFF2434, 0x9FDCFF};
        static float r = 0x2E / 255f, g = 0x9B / 255f, b = 1, power;
        static int lightning = -99, nextLightning = 200;
        static double boltAz, boltSeed;

        static boolean here() {
            Minecraft mc = Minecraft.getInstance();
            return mc.level != null && in(mc.level);
        }

        static Mob boss() {
            Mob best = null;
            for (Mob m : UraniumBosses.Client.BOSSES.keySet()) if (m instanceof DemonCoreEntity && UraniumBosses.poise(m) >= 0) best = m;
            return best;
        }

        static int tint() { return (int) (r * 255) << 16 | (int) (g * 255) << 8 | (int) (b * 255); }

        static void tick() {
            if (!here()) return;
            Mob m = boss();
            int ph = m == null ? 0 : UraniumBosses.phase(m), c = TINT[Mth.clamp(ph - 1, 0, 3)];
            r += ((c >> 16 & 255) / 255f - r) * 0.06f;
            g += ((c >> 8 & 255) / 255f - g) * 0.06f;
            b += ((c & 255) / 255f - b) * 0.06f;
            float want = ph <= 0 ? 0 : ph == 1 ? 0.35f : ph == 2 ? 0.7f : ph == 3 ? 1 : 1.35f;
            power += (want - power) * 0.04f;
            int clock = UraniumBosses.Client.clock;
            if (clock > nextLightning) {
                lightning = clock;
                nextLightning = clock + (int) (240 - 170 * power) + UraniumBosses.Client.RND.nextInt(220);
                boltAz = UraniumBosses.Client.RND.nextDouble() * Math.PI * 2;
                boltSeed = UraniumBosses.Client.RND.nextDouble() * 1000;
                Minecraft mc = Minecraft.getInstance();
                if (mc.player != null) mc.level.playLocalSound(mc.player.getX() + Math.cos(boltAz) * 30, mc.player.getY() + 10, mc.player.getZ() + Math.sin(boltAz) * 30, net.minecraft.sounds.SoundEvents.LIGHTNING_BOLT_THUNDER, net.minecraft.sounds.SoundSource.WEATHER, 1.6f, 0.45f, false);
            }
        }

        @SubscribeEvent
        public static void onFog(ViewportEvent.ComputeFogColor e) {
            if (!here()) return;
            float f = (UraniumBosses.Client.clock - lightning) < 6 ? 0.05f : 0;
            float k = 0.030f + 0.035f * power + f;
            e.setRed(0.012f + r * k);
            e.setGreen(0.014f + g * k);
            e.setBlue(0.020f + b * k);
        }

        /** Comme dragonRays, mais sans brouillard : a 230 blocs, le brouillard effacait tout le ciel. */
        static final com.mojang.blaze3d.pipeline.RenderPipeline SKY_PIPELINE = com.mojang.blaze3d.pipeline.RenderPipeline.builder()
                .withUniform("DynamicTransforms", com.mojang.blaze3d.shaders.UniformType.UNIFORM_BUFFER)
                .withUniform("Projection", com.mojang.blaze3d.shaders.UniformType.UNIFORM_BUFFER)
                .withLocation(net.minecraft.resources.Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "pipeline/ground_zero_sky"))
                .withVertexShader("core/position_color")
                .withFragmentShader("core/position_color")
                .withColorTargetState(new com.mojang.blaze3d.pipeline.ColorTargetState(com.mojang.blaze3d.pipeline.BlendFunction.LIGHTNING))
                .withVertexFormat(com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR, com.mojang.blaze3d.vertex.VertexFormat.Mode.TRIANGLES)
                .withDepthStencilState(new com.mojang.blaze3d.pipeline.DepthStencilState(com.mojang.blaze3d.platform.CompareOp.LESS_THAN_OR_EQUAL, false))
                .build();
        static final net.minecraft.client.renderer.rendertype.RenderType SKY = net.minecraft.client.renderer.rendertype.RenderType.create("uranium_ground_zero_sky",
                net.minecraft.client.renderer.rendertype.RenderSetup.builder(SKY_PIPELINE).createRenderSetup());

        @SubscribeEvent
        public static void onPipelines(net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent e) { e.registerPipeline(SKY_PIPELINE); }

        static Vec3 dirOf(double az, double el, double d) { return new Vec3(Math.cos(az) * Math.cos(el) * d, Math.sin(el) * d, Math.sin(az) * Math.cos(el) * d); }

        /** Ciel dessine autour de la camera, a 230 blocs : le relief passe devant. */
        static void sky(UraniumBosses.Client.Pen p, double now) {
            Vec3 cam = p.cam();
            int c = tint();
            double D = 230, beat = Math.pow(Math.max(0, Math.sin(now * 0.10)), 8) * (0.3 + power);
            Random rnd = new Random(77);
            // etoiles froides
            for (int i = 0; i < 240; i++) {
                double az = rnd.nextDouble() * Math.PI * 2, el = Math.asin(0.12 + rnd.nextDouble() * 0.88), s = 0.35 + rnd.nextDouble() * 0.55, tw = 0.25 + 0.75 * Math.abs(Math.sin(now * 0.02 * (0.5 + rnd.nextDouble()) + i));
                if (dirOf(az, el, 1).dot(dirOf(-Math.PI / 2, 0.56, 1)) > 0.984) continue;
                Vec3 q = cam.add(dirOf(az, el, D)), sx = new Vec3(-Math.sin(az), 0, Math.cos(az)).scale(s), sy = new Vec3(0, s, 0);
                int k = UraniumBosses.Client.col(UraniumBosses.Client.mix(0xCFE6FF, c, 0.35), tw * 0.65);
                p.quad(q.subtract(sx), q.subtract(sy), q.add(sx), q.add(sy), k, k, k, k);
            }
            // lueur d'horizon, plus forte derriere l'eclipse (nord)
            int n = 48;
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2 * i / n, b2 = Math.PI * 2 * (i + 1) / n;
                double ka = glow(a, now), kb = glow(b2, now);
                double[] els = {-0.12, 0.02, 0.16, 0.42};
                double[] al = {0.85, 0.72, 0.30, 0};
                for (int j = 0; j < 3; j++)
                    p.quad(cam.add(dirOf(a, els[j], D)), cam.add(dirOf(b2, els[j], D)), cam.add(dirOf(b2, els[j + 1], D)), cam.add(dirOf(a, els[j + 1], D)),
                            UraniumBosses.Client.col(c, al[j] * ka), UraniumBosses.Client.col(c, al[j] * kb), UraniumBosses.Client.col(c, al[j + 1] * kb), UraniumBosses.Client.col(c, al[j + 1] * ka));
            }
            // rideaux d'aurore
            for (int s = 0; s < 4; s++) {
                Vec3 pa = null, pm = null, pb = null;
                for (int i = 0; i <= 26; i++) {
                    double az = -Math.PI / 2 + 0.55 + s * 1.32 + i * 0.045 + Math.sin(now * 0.004 + s * 2 + i * 0.25) * 0.05, el = 0.42 + 0.10 * Math.sin(i * 0.4 + now * 0.006 + s) + s * 0.05, fade = Math.sin(Math.PI * i / 26);
                    double top = 0.40 + 0.08 * Math.sin(i * 0.9 + now * 0.02);
                    Vec3 lo = cam.add(dirOf(az, el, D)), mid = cam.add(dirOf(az + 0.006, el + top * 0.22, D)), hi = cam.add(dirOf(az + 0.02, el + top, D));
                    if (pa != null) {
                        double al = fade * (0.17 + 0.11 * power) * (0.7 + 0.3 * Math.sin(i * 1.7 + now * 0.03));
                        int k = UraniumBosses.Client.col(UraniumBosses.Client.mix(c, 0xFFFFFF, 0.12), al), z = UraniumBosses.Client.col(c, 0);
                        p.quad(pa, lo, mid, pm, z, z, k, k);
                        p.quad(pm, mid, hi, pb, k, k, z, z);
                    }
                    pa = lo;
                    pm = mid;
                    pb = hi;
                }
            }
            // eclipse au nord : disque noir (rien n'y est dessine), couronne et langues de feu
            double az = -Math.PI / 2, el = 0.56, size = 26 * (1 + 0.45 * power) * (1 + 0.02 * Math.sin(now * 0.05) + 0.05 * beat);
            Vec3 o = cam.add(dirOf(az, el, D * 0.96)), f = dirOf(az, el, 1), u = f.cross(new Vec3(0, 1, 0)).normalize(), v = u.cross(f).normalize();
            int white = UraniumBosses.Client.mix(c, 0xFFFFFF, 0.8);
            int seg = 72;
            for (int i = 0; i < seg; i++) {
                double a = Math.PI * 2 * i / seg, b2 = Math.PI * 2 * (i + 1) / seg;
                double fa = flare(a, now), fb = flare(b2, now);
                Vec3 da = u.scale(Math.cos(a)).add(v.scale(Math.sin(a))), db = u.scale(Math.cos(b2)).add(v.scale(Math.sin(b2)));
                p.quad(o.add(da.scale(size)), o.add(db.scale(size)), o.add(db.scale(size * 1.07)), o.add(da.scale(size * 1.07)), UraniumBosses.Client.col(white, 1), UraniumBosses.Client.col(white, 1), UraniumBosses.Client.col(c, 0.75), UraniumBosses.Client.col(c, 0.75));
                p.quad(o.add(da.scale(size * 1.07)), o.add(db.scale(size * 1.07)), o.add(db.scale(size * (1.3 + fb))), o.add(da.scale(size * (1.3 + fa))), UraniumBosses.Client.col(c, 0.75), UraniumBosses.Client.col(c, 0.75), UraniumBosses.Client.col(c, 0), UraniumBosses.Client.col(c, 0));
                p.quad(o.add(da.scale(size)), o.add(db.scale(size)), o.add(db.scale(size * 3.1)), o.add(da.scale(size * 3.1)), UraniumBosses.Client.col(c, 0.20 + 0.12 * beat), UraniumBosses.Client.col(c, 0.20 + 0.12 * beat), UraniumBosses.Client.col(c, 0), UraniumBosses.Client.col(c, 0));
            }
            // anneau de diamant
            Vec3 dia = o.add(u.scale(size * 0.74)).add(v.scale(size * 0.74));
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI / 6 + now * 0.002, L = size * (i % 2 == 0 ? 0.9 : 0.45);
                Vec3 d = u.scale(Math.cos(a)).add(v.scale(Math.sin(a)));
                p.line(dia.subtract(d.scale(L)), dia, 1.1, UraniumBosses.Client.col(white, 0), UraniumBosses.Client.col(white, 0.9));
                p.line(dia, dia.add(d.scale(L)), 1.1, UraniumBosses.Client.col(white, 0.9), UraniumBosses.Client.col(white, 0));
            }
            // eclair lointain
            double age = now - lightning;
            if (age >= 0 && age < 9) {
                double al = (1 - age / 9) * (((int) age) % 3 == 1 ? 0.35 : 1);
                Random q = new Random((long) boltSeed);
                double a = boltAz, e = 0.62;
                Vec3 prev = cam.add(dirOf(a, e, D));
                while (e > -0.02) {
                    e -= 0.04 + q.nextDouble() * 0.05;
                    a += (q.nextDouble() - 0.5) * 0.09;
                    Vec3 z = cam.add(dirOf(a, e, D));
                    p.line(prev, z, 1.3, UraniumBosses.Client.col(white, al), UraniumBosses.Client.col(white, al));
                    p.line(prev, z, 5, UraniumBosses.Client.col(c, al * 0.4), UraniumBosses.Client.col(c, al * 0.4));
                    prev = z;
                }
            }
        }

        static double glow(double a, double now) { return (0.35 + 0.65 * Math.pow(Math.max(0, Math.cos((a + Math.PI / 2) * 0.5)), 6)) * (0.55 + 0.45 * power) * (0.85 + 0.15 * Math.sin(a * 5 + now * 0.01)); }

        static double flare(double a, double now) { return 0.25 * Math.abs(Math.sin(a * 3 + now * 0.006)) + 0.35 * Math.pow(Math.abs(Math.sin(a * 5.5 - now * 0.004)), 6) + 0.5 * Math.pow(Math.abs(Math.sin(a * 1.5 + 0.8)), 24); }

        /** Faille de retour, au bout de la route. */
        static void rift(UraniumBosses.Client.Pen p, double now) {
            Mob m = boss();
            boolean shut = m != null && UraniumBosses.phase(m) > 0;
            int c = shut ? 0x553344 : 0x7FE0FF, white = UraniumBosses.Client.mix(c, 0xFFFFFF, 0.7);
            for (int s = 0; s < 3; s++) {
                Vec3 prev = null;
                for (int i = 0; i <= 28; i++) {
                    double a = Math.PI * 2 * i / 28, rad = 1.25 + 0.12 * s + 0.08 * Math.sin(a * 5 + now * 0.2 + s), t = now * 0.05 * (s % 2 == 0 ? 1 : -1) + s;
                    Vec3 q = RIFT.add(Math.cos(a) * rad * Math.cos(t * 0.2), Math.sin(a) * rad * 1.15, Math.cos(a) * rad * Math.sin(t * 0.2) * 0.4);
                    if (prev != null) p.line(prev, q, 0.09, UraniumBosses.Client.col(s == 0 ? white : c, shut ? 0.3 : 0.85), UraniumBosses.Client.col(s == 0 ? white : c, shut ? 0.3 : 0.85));
                    prev = q;
                }
            }
            if (shut) return;
            for (int i = 0; i < 26; i++) {
                double a = i * 2.399 + now * 0.06, k = ((i / 26.0 + now * 0.012) % 1), rad = 1.2 * (1 - k);
                Vec3 q = RIFT.add(Math.cos(a) * rad, Math.sin(a) * rad * 1.1, 0), z = RIFT.add(Math.cos(a + 0.35) * rad * 0.8, Math.sin(a + 0.35) * rad * 0.88, 0);
                p.line(q, z, 0.07, UraniumBosses.Client.col(c, 0), UraniumBosses.Client.col(white, k * 0.9));
            }
        }

        /** Mur de brume autour de l'arene pendant le combat. */
        static void fog(UraniumBosses.Client.Pen p, double now) {
            Mob m = boss();
            if (m == null || UraniumBosses.phase(m) <= 0) return;
            int c = tint(), n = 64;
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2 * i / n, b2 = Math.PI * 2 * (i + 1) / n, ha = 5 + 2 * Math.sin(a * 7 + now * 0.05), hb = 5 + 2 * Math.sin(b2 * 7 + now * 0.05);
                double al = 0.13 + 0.05 * Math.sin(a * 11 - now * 0.07);
                p.quad(UraniumBosses.Client.polar(CENTER, 34.6, a, 0), UraniumBosses.Client.polar(CENTER, 34.6, b2, 0), UraniumBosses.Client.polar(CENTER, 34.9, b2, hb), UraniumBosses.Client.polar(CENTER, 34.9, a, ha), UraniumBosses.Client.col(c, al * 1.6), UraniumBosses.Client.col(c, al * 1.6), UraniumBosses.Client.col(c, 0), UraniumBosses.Client.col(c, 0));
            }
        }
    }
}
