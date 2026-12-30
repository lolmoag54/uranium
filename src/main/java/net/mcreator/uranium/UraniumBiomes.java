package net.mcreator.uranium;

import java.util.*;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.*;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Biomes de la dimension nucleaire (Radioactive Wasteland). Element MCreator « Code personnalise » verrouille.
 *
 * - Decor de chaque biome (arbres, champignons geants, crateres, gravats, futs...) : une seule feature, « wasteland_decor ».
 * - Nom du biome affiche la premiere fois qu'un joueur y entre.
 * - Dangers : croute de corium (brule et irradie), eau du marais et de la mer (irradie un peu). La combinaison protege.
 * - Brouillard : plus ou moins dense selon le biome, pour voir les structures de loin.
 * Les couleurs, le sol et les creatures se reglent dans les elements « Biome » ; les structures dans les elements « Structure ».
 */
@EventBusSubscriber(modid = UraniumBiomes.MODID)
public final class UraniumBiomes {
    public static final String MODID = "uranium", DIM = "radioactivewasteland";
    /** Reglages : degats de la croute, dose par demi-seconde sur la croute, dose par demi-seconde dans l'eau. */
    static final float CRUST_DAMAGE = 1f;
    static final double CRUST_DOSE = 4, WATER_DOSE = 1;

    /** sous-titre affiche a la premiere visite */
    static final Map<String, String> TITLES = new HashMap<>();
    static {
        TITLES.put("sulfuricwasteland", "§7Nothing grows here for long");
        TITLES.put("red_forest", "§6The trees died in one night");
        TITLES.put("trinitite_desert", "§aThe sand melted into glass");
        TITLES.put("yellowcake_flats", "§eDo not breathe the dust");
        TITLES.put("coolant_marsh", "§bThe water glows. Stay dry");
        TITLES.put("coolant_sea", "§bSomething sank down there");
        TITLES.put("nuclear_winter", "§7Ash falls like snow");
        TITLES.put("dead_city", "§8Everyone left in an afternoon");
        TITLES.put("corium_badlands", "§cThe core is still burning");
        TITLES.put("mutant_grove", "§dLife found another way");
        TITLES.put("waste_caverns", "§2Sealed for 10,000 years");
    }

    static BlockState mod(String id) { return BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath(MODID, id)).defaultBlockState(); }
    static String biome(Holder<Biome> b) { return b.unwrapKey().map(k -> k.identifier().getNamespace().equals(MODID) ? k.identifier().getPath() : "").orElse(""); }

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.FEATURE, Identifier.fromNamespaceAndPath(MODID, "wasteland_decor"), (Supplier<Feature<?>>) Decor::new);
    }

    // ------------------------------------------------------------------ joueurs
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 10 != 0 || !p.level().dimension().identifier().getPath().equals(DIM)) return;
        String b = biome(p.level().getBiome(p.blockPosition()));
        if (p.tickCount % 40 == 0 && TITLES.containsKey(b)) {
            CompoundTag seen = p.getPersistentData().getCompoundOrEmpty("uranium_biomes");
            if (!seen.contains(b)) {
                seen.putBoolean(b, true);
                p.getPersistentData().put("uranium_biomes", seen);
                p.connection.send(new ClientboundSetTitlesAnimationPacket(15, 55, 20));
                p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(TITLES.get(b))));
                p.connection.send(new ClientboundSetTitleTextPacket(Component.translatable("biome.uranium." + b)));
            }
        }
        if (p.isCreative() || p.isSpectator()) return;
        double open = 1 - .25 * UraniumRadiation.suitPieces(p);
        if (open <= 0) return;
        double add = 0;
        if (p.onGround() && p.level().getBlockState(p.getOnPos()).is(mod("corium_crust").getBlock())) {
            add += CRUST_DOSE * open;
            if (!p.hasEffect(MobEffects.FIRE_RESISTANCE)) p.hurtServer(p.level(), p.damageSources().hotFloor(), CRUST_DAMAGE);
        }
        if (p.isInWater() && b.startsWith("coolant_")) add += WATER_DOSE * open;
        if (add > 0) p.setData(UraniumRadiation.DOSE, Math.min(UraniumRadiation.MAX_DOSE, p.getData(UraniumRadiation.DOSE) + add));
    }

    /** Garde la liste des biomes deja vus apres une mort. */
    @SubscribeEvent
    public static void clone(net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone e) {
        CompoundTag t = e.getOriginal().getPersistentData().getCompoundOrEmpty("uranium_biomes");
        if (!t.isEmpty()) e.getEntity().getPersistentData().put("uranium_biomes", t);
    }

    // ------------------------------------------------------------------ brouillard (client)
    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    static final class Client {
        /** distance ou le brouillard devient opaque, en blocs */
        static final Map<String, Float> FAR = Map.ofEntries(Map.entry("sulfuricwasteland", 110f), Map.entry("red_forest", 120f), Map.entry("trinitite_desert", 200f), Map.entry("yellowcake_flats", 160f),
                Map.entry("coolant_marsh", 90f), Map.entry("coolant_sea", 110f), Map.entry("nuclear_winter", 75f), Map.entry("dead_city", 130f), Map.entry("corium_badlands", 100f), Map.entry("mutant_grove", 100f), Map.entry("waste_caverns", 60f));
        static float far = 110;
        static long last;

        @SubscribeEvent
        static void fog(ViewportEvent.RenderFog e) {
            Minecraft mc = Minecraft.getInstance();
            if (e.getType() != FogType.ATMOSPHERIC || mc.level == null || !mc.level.dimension().identifier().getPath().equals(DIM)) return;
            float want = FAR.getOrDefault(biome(mc.level.getBiome(e.getCamera().blockPosition())), 110f) * (1 - .45f * mc.level.getRainLevel(1)); // une tempete de cendre bouche la vue
            long now = System.nanoTime();
            float k = Math.min(1f, Math.min(1000, (now - last) / 1_000_000f) / 1500f);
            last = now;
            far += (want - far) * k;
            if (e.getFarPlaneDistance() < 20) return; // cecite, obscurite : on n'y touche pas
            e.setNearPlaneDistance(far * .15f);
            e.setFarPlaneDistance(far);
        }
    }

    // ------------------------------------------------------------------ decor
    static final class Decor extends Feature<NoneFeatureConfiguration> {
        static final BlockState AIR = Blocks.AIR.defaultBlockState();

        Decor() { super(NoneFeatureConfiguration.CODEC); }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
            new Gen(c.level(), c.random(), c.origin().getX() & ~15, c.origin().getZ() & ~15).run();
            return true;
        }
    }

    /** Un passage du decorateur, pour un troncon de 16 x 16. */
    static final class Gen {
        final WorldGenLevel w; final RandomSource r; final int cx, cz;
        /** morceaux de structures qui touchent ce troncon ou ses voisins */
        final List<BoundingBox> built = new ArrayList<>();
        static BlockState LOG, NEEDLES, SAND, GLASS, ASH, CAKE, CORIUM, SOIL, MYC, CAP, VIOLET, OLD, DRUM, RUST, LAMP, SPROUT, REED, SHRUB, URANIUM;
        static Set<Block> GROUND;

        Gen(WorldGenLevel w, RandomSource r, int cx, int cz) {
            this.w = w; this.r = r; this.cx = cx; this.cz = cz; load();
            StructureManager m = w.getLevel().structureManager().forWorldGenRegion((WorldGenRegion) w);
            Registry<Structure> reg = w.registryAccess().lookupOrThrow(Registries.STRUCTURE);
            for (StructureStart s : m.startsForStructure(new ChunkPos(cx >> 4, cz >> 4), q -> true)) {
                Identifier id = reg.getKey(s.getStructure());
                if (id == null || !id.getNamespace().equals(MODID)) continue;
                for (StructurePiece q : s.getPieces()) { built.add(q.getBoundingBox().inflatedBy(4)); if (!SUNK.contains(id.getPath())) support(q.getBoundingBox(), FLOOR.getOrDefault(id.getPath(), 0)); if (id.getPath().equals("waste_repository")) shaft(q.getBoundingBox()); }
            }
        }

        /** puits d'acces du depot enterre : echelle de la galerie (5 blocs du coin, libre dans les 4 rotations) jusqu'a la surface */
        void shaft(BoundingBox b) {
            int x = b.minX() + 5, z = b.minZ() + 5;
            if ((x & ~15) != cx || (z & ~15) != cz) return;
            int s = (x & 15) < 8 ? 1 : -1, t = top(x, z); // s : cote du mur porteur, toujours dans ce troncon
            Direction f = s > 0 ? Direction.WEST : Direction.EAST;
            BlockState rung = Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, f), hazard = mod("hazard_concrete");
            boolean wet = !at(x, t, z).getFluidState().isEmpty();
            for (int y = b.minY() + 1; y <= t + 1; y++) {
                if (y < b.maxY()) put(x + s, y, z, OLD);
                else for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) if (i != 0 || j != 0) put(x + i, y, z + j, y > t ? hazard : i == -s && j == 0 && y % 10 == 0 ? Blocks.SEA_LANTERN.defaultBlockState() : OLD);
                put(x, y, z, y <= t ? rung : Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, f).setValue(BlockStateProperties.HALF, net.minecraft.world.level.block.state.properties.Half.TOP));
            }
            if (wet) put(x - 2 * s, t, z, OLD); // marche pour sortir de l'eau
            for (int y = t + 2; y <= t + 5; y++) put(x + s, y, z + 1, y < t + 5 ? RUST : LAMP); // balise visible de loin
        }

        /** hauteur du sol dans les structures qui ont un sous-sol ; doit suivre « start_height » de leur fichier JSON */
        static final Map<String, Integer> FLOOR = Map.of("ground_zero_gate", 5, "uranium_mine", 24, "fallout_shelter", 8, "melted_reactor", 9);
        static final Set<String> SUNK = Set.of("sunken_submarine", "waste_repository");

        /** fondations : remplit le vide sous le sol d'une structure posee sur une pente */
        void support(BoundingBox b, int floor) {
            int y = b.minY() + floor;
            for (int x = Math.max(cx, b.minX()); x <= Math.min(cx + 15, b.maxX()); x++) for (int z = Math.max(cz, b.minZ()); z <= Math.min(cz + 15, b.maxZ()); z++) {
                if (!at(x, y, z).isSolidRender()) continue;
                BlockState f = at(x, y, z).is(OLD.getBlock()) ? OLD : Blocks.STONE.defaultBlockState();
                for (int k = y - 1; k > y - 24; k--) { BlockState o = at(x, k, z); if (o.isAir() || !o.getFluidState().isEmpty() || o.canBeReplaced()) put(x, k, z, k > y - 3 ? f : Blocks.STONE.defaultBlockState()); else break; }
            }
        }
        /** loin de toute structure du mod ? */
        boolean free(int x, int z) { for (BoundingBox b : built) if (x >= b.minX() && x <= b.maxX() && z >= b.minZ() && z <= b.maxZ()) return false; return true; }
        /** comme dry, mais aussi a l'ecart des structures : pour les gros decors */
        int spot(int x, int z) { return free(x, z) ? dry(x, z) : Integer.MIN_VALUE; }

        static synchronized void load() {
            if (GROUND != null) return;
            LOG = mod("irradiated_pine_log"); NEEDLES = mod("red_pine_needles"); SAND = mod("scorched_sand"); GLASS = mod("trinitite"); ASH = mod("fallout_ash"); CAKE = mod("yellowcake_dust_block");
            CORIUM = mod("corium_crust"); SOIL = mod("contaminated_dirt"); MYC = mod("mutant_mycelium"); CAP = mod("mutant_mushroom_cap"); VIOLET = mod("violet_mushroom_cap"); OLD = mod("weathered_concrete"); DRUM = mod("waste_drum"); RUST = mod("rusted_metal");
            LAMP = mod("warning_light"); SPROUT = mod("glow_sprout"); REED = mod("coolant_reed"); SHRUB = mod("ash_shrub"); URANIUM = mod("rawuranium");
            GROUND = Set.of(Blocks.GRASS_BLOCK, Blocks.DIRT, Blocks.COARSE_DIRT, Blocks.PODZOL, Blocks.MUD, Blocks.BLACKSTONE, Blocks.BASALT, Blocks.STONE, Blocks.SNOW_BLOCK, SAND.getBlock(), GLASS.getBlock(), ASH.getBlock(), CAKE.getBlock(), SOIL.getBlock(), MYC.getBlock());
        }

        int rnd(int a, int b) { return a + r.nextInt(b - a + 1); }
        boolean p(double x) { return r.nextDouble() < x; }
        BlockState at(int x, int y, int z) { return w.getBlockState(new BlockPos(x, y, z)); }
        void put(int x, int y, int z, BlockState s) { w.setBlock(new BlockPos(x, y, z), s, 2); }
        void soft(int x, int y, int z, BlockState s) { BlockState o = at(x, y, z); if (o.isAir() || o.canBeReplaced() && o.getFluidState().isEmpty() || o.is(NEEDLES.getBlock())) put(x, y, z, s); }
        int top(int x, int z) { return w.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1; }
        int bed(int x, int z) { return w.getHeight(Heightmap.Types.OCEAN_FLOOR, x, z) - 1; }
        boolean soil(int x, int y, int z) { return GROUND.contains(at(x, y, z).getBlock()); }
        /** sol naturel et a sec : la hauteur, sinon MIN */
        int dry(int x, int z) { int y = top(x, z); return soil(x, y, z) && at(x, y + 1, z).getFluidState().isEmpty() ? y : Integer.MIN_VALUE; }
        static BlockState axis(BlockState s, Direction.Axis a) { return s.hasProperty(BlockStateProperties.AXIS) ? s.setValue(BlockStateProperties.AXIS, a) : s; }

        void run() {
            String b = biome(w.getBiome(new BlockPos(cx + 8, top(cx + 8, cz + 8) + 1, cz + 8)));
            switch (b) {
                case "red_forest" -> redForest();
                case "trinitite_desert" -> desert();
                case "yellowcake_flats" -> flats();
                case "coolant_marsh" -> marsh();
                case "coolant_sea" -> sea();
                case "nuclear_winter" -> winter();
                case "dead_city" -> city();
                case "corium_badlands" -> badlands();
                case "mutant_grove" -> grove();
                default -> { }
            }
            caves();
        }

        /** tache de sol de rayon rad */
        void patch(int x, int z, double rad, BlockState s, double chance) {
            int n = (int) Math.ceil(rad);
            for (int i = -n; i <= n; i++) for (int j = -n; j <= n; j++) {
                double d = Math.sqrt(i * i + j * j);
                if (d > rad || !p(chance * (1.25 - d / rad * .6))) continue;
                int y = top(x + i, z + j);
                if (soil(x + i, y, z + j)) put(x + i, y, z + j, s);
            }
        }
        void plant(int n, BlockState s) { for (int i = 0; i < n; i++) { int x = cx + r.nextInt(16), z = cz + r.nextInt(16), y = dry(x, z); if (y > -60 && at(x, y + 1, z).isAir()) put(x, y + 1, z, s); } }
        void drums(int x, int z, int n, boolean under) {
            for (int i = 0; i < n; i++) { int a = x + rnd(-2, 2), c = z + rnd(-2, 2), y = under ? bed(a, c) : top(a, c); if (at(a, y, c).isSolidRender() && at(a, y, c).getBlock() != DRUM.getBlock()) { put(a, y + 1, c, DRUM); if (p(.25)) put(a, y + 2, c, DRUM); } }
        }
        void boulder(int x, int z, double rad, BlockState... mix) {
            int y = spot(x, z); if (y < -60) return; int n = (int) Math.ceil(rad);
            for (int i = -n; i <= n; i++) for (int j = -n; j <= n; j++) for (int k = -n; k <= n; k++) if (i * i + j * j * 1.3 + k * k <= rad * rad * (.8 + r.nextDouble() * .35)) { BlockState o = at(x + i, y + j, z + k); if (o.isAir() || o.canBeReplaced() || GROUND.contains(o.getBlock())) put(x + i, y + j, z + k, mix[r.nextInt(mix.length)]); }
        }

        // --- foret rousse
        void redForest() {
            for (int i = 0; i < 2; i++) patch(cx + r.nextInt(16), cz + r.nextInt(16), 2 + r.nextDouble() * 3, p(.5) ? Blocks.COARSE_DIRT.defaultBlockState() : SOIL, .7);
            int n = rnd(6, 10);
            for (int i = 0; i < n; i++) pine(cx + r.nextInt(16), cz + r.nextInt(16), LOG, NEEDLES, .22);
            if (p(.35)) fallen(cx + rnd(4, 11), cz + rnd(4, 11), LOG);
            plant(5, Blocks.DEAD_BUSH.defaultBlockState()); plant(2, Blocks.RED_MUSHROOM.defaultBlockState()); plant(4, Blocks.SHORT_DRY_GRASS.defaultBlockState());
            if (p(.12)) boulder(cx + 8, cz + 8, 1.6 + r.nextDouble(), Blocks.MOSSY_COBBLESTONE.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState());
            if (p(.04)) drums(cx + 8, cz + 8, 4, false);
        }
        /** pin en cone ; bare = part d'arbres sans aiguilles */
        void pine(int x, int z, BlockState log, BlockState leaf, double bare) {
            int y = spot(x, z); if (y < -60) return;
            for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) if (at(x + i, y + 2, z + j).is(log.getBlock())) return;
            int h = rnd(9, 17); boolean dead = p(bare);
            if (dead) h = rnd(4, 11);
            for (int k = 1; k <= h; k++) { BlockState o = at(x, y + k, z); if (!(o.isAir() || o.canBeReplaced() || o.is(leaf.getBlock()))) return; put(x, y + k, z, log); }
            if (dead) { for (int k = 3; k < h; k++) if (p(.3)) { Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r); soft(x + d.getStepX(), y + k, z + d.getStepZ(), axis(log, d.getAxis())); } return; }
            int start = rnd(3, 5);
            for (int k = start; k <= h + 1; k++) {
                double t = (double) (k - start) / (h + 1 - start), rad = (1 - t) * 3.0 * ((k - start) % 2 == 0 ? 1 : .6) + .35;
                for (int i = -3; i <= 3; i++) for (int j = -3; j <= 3; j++) if ((i != 0 || j != 0 || k > h) && i * i + j * j <= rad * rad + .2 && p(.86)) soft(x + i, y + k, z + j, leaf);
            }
            soft(x, y + h + 2, z, leaf);
        }
        void fallen(int x, int z, BlockState log) {
            Direction d = Direction.Plane.HORIZONTAL.getRandomDirection(r); int n = rnd(4, 8), y = dry(x, z); if (y < -60) return;
            for (int k = 0; k < n; k++) { int a = x + d.getStepX() * k, c = z + d.getStepZ() * k; if (Math.abs(top(a, c) - y) > 1 || !at(a, y + 1, c).canBeReplaced()) return; put(a, y + 1, c, axis(log, d.getAxis())); }
        }

        // --- desert de trinitite
        void desert() {
            for (int i = 0; i < 2; i++) patch(cx + r.nextInt(16), cz + r.nextInt(16), 2 + r.nextDouble() * 4.5, GLASS, .75);
            if (p(.10)) crater(cx + 8, cz + 8, rnd(4, 9));
            if (p(.22)) spike(cx + r.nextInt(16), cz + r.nextInt(16));
            plant(2, Blocks.DEAD_BUSH.defaultBlockState()); plant(1, SHRUB);
            if (p(.10)) { int x = cx + 8, z = cz + 8, y = dry(x, z); if (y > -60) for (int k = 1, h = rnd(2, 5); k <= h; k++) put(x, y + k, z, axis(LOG, Direction.Axis.Y)); }
        }
        void crater(int x, int z, int rad) {
            int y = spot(x, z); if (y < 62) return;
            for (int i = -rad - 2; i <= rad + 2; i++) for (int j = -rad - 2; j <= rad + 2; j++) {
                double d = Math.sqrt(i * i + j * j); int a = x + i, c = z + j, t = top(a, c); if (Math.abs(t - y) > 6 || !soil(a, t, c)) continue;
                if (d <= rad) {
                    int f = y - (int) Math.round((1 - d * d / (rad * rad)) * rad * .55);
                    for (int k = t; k > f; k--) if (GROUND.contains(at(a, k, c).getBlock()) || at(a, k, c).is(Blocks.SANDSTONE)) put(a, k, c, Decor.AIR);
                    if (f <= t) put(a, f, c, p(1.15 - d / rad) ? GLASS : SAND);
                } else if (d <= rad + 1.6 && p(.75)) put(a, t + 1, c, p(.3) ? GLASS : SAND);
            }
        }
        void spike(int x, int z) {
            int y = spot(x, z); if (y < -60) return; int h = rnd(3, 8); double lx = (r.nextDouble() - .5) * .7, lz = (r.nextDouble() - .5) * .7;
            for (int k = -1; k <= h; k++) { double w2 = 1.5 * (1 - (double) k / h); for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) if (i * i + j * j <= w2 * w2 + .1) { int a = x + i + (int) Math.round(lx * k), c = z + j + (int) Math.round(lz * k); if (k < 1 ? soil(a, y + k, c) : true) { if (k < 1) put(a, y + k, c, GLASS); else soft(a, y + k, c, GLASS); } } }
        }

        // --- plaines de yellowcake
        void flats() {
            if (p(.5)) patch(cx + r.nextInt(16), cz + r.nextInt(16), 2 + r.nextDouble() * 4, Blocks.COARSE_DIRT.defaultBlockState(), .7);
            if (p(.3)) patch(cx + r.nextInt(16), cz + r.nextInt(16), 1.5 + r.nextDouble() * 2, SOIL, .7);
            if (p(.16)) boulder(cx + r.nextInt(16), cz + r.nextInt(16), 1.8 + r.nextDouble() * 1.8, Blocks.STONE.defaultBlockState(), Blocks.STONE.defaultBlockState(), Blocks.TUFF.defaultBlockState(), URANIUM);
            if (p(.14)) { // tas de poudre
                int x = cx + 8, z = cz + 8, n = rnd(3, 6), y = spot(x, z);
                if (y > -60) for (int i = -n; i <= n; i++) for (int j = -n; j <= n; j++) { int a = x + i, c = z + j, t = dry(a, c); int h = (int) Math.round((n - Math.sqrt(i * i + j * j)) * .75); if (t > -60 && Math.abs(t - y) < 3) for (int k = 1; k <= h; k++) put(a, t + k, c, CAKE); }
            }
            if (p(.05)) drums(cx + 8, cz + 8, 5, false);
            plant(2, Blocks.DEAD_BUSH.defaultBlockState()); plant(3, Blocks.SHORT_DRY_GRASS.defaultBlockState());
        }

        // --- marais et mer de refroidissement
        void marsh() {
            if (p(.55)) pond(cx + 8, cz + 8, rnd(3, 6));
            for (int i = 0; i < 2; i++) { int x = cx + r.nextInt(16), z = cz + r.nextInt(16); patch(x, z, 2 + r.nextDouble() * 3, p(.6) ? SOIL : MYC, .6); }
            for (int i = 0; i < 26; i++) { // roseaux pres de l'eau
                int x = cx + r.nextInt(16), z = cz + r.nextInt(16), y = dry(x, z); if (y < 60 || y > 66 || !at(x, y + 1, z).isAir()) continue;
                boolean wet = false; for (Direction d : Direction.Plane.HORIZONTAL) wet |= at(x + d.getStepX() * 2, y, z + d.getStepZ() * 2).getFluidState().is(Fluids.WATER) || at(x + d.getStepX(), y, z + d.getStepZ()).getFluidState().is(Fluids.WATER);
                if (wet || p(.18)) put(x, y + 1, z, REED);
            }
            if (p(.4)) deadTree(cx + r.nextInt(16), cz + r.nextInt(16));
            if (p(.08)) pipe(cx + 8, cz + 8);
            for (int i = 0; i < 5; i++) { int x = cx + r.nextInt(16), z = cz + r.nextInt(16), y = top(x, z); if (at(x, y, z).getFluidState().is(Fluids.WATER) && at(x, y + 1, z).isAir()) put(x, y + 1, z, Blocks.LILY_PAD.defaultBlockState()); }
            plant(4, Blocks.SHORT_GRASS.defaultBlockState()); plant(1, SPROUT);
            if (p(.05)) drums(cx + 8, cz + 8, 4, false);
        }
        void pond(int x, int z, int n) {
            int y = spot(x, z); if (y < 63) return; double ph = r.nextDouble() * 6.28; double[] lim = new double[(2 * n + 3) * (2 * n + 3)];
            for (int i = -n - 1; i <= n + 1; i++) for (int j = -n - 1; j <= n + 1; j++) { double q = n * (.72 + .28 * Math.sin(Math.atan2(j, i) * 3 + ph)); lim[(i + n + 1) * (2 * n + 3) + j + n + 1] = q; if (Math.sqrt(i * i + j * j) <= q + 1.5) { int t = top(x + i, z + j); if (t < y || t > y + 2 || !soil(x + i, t, z + j)) return; } }
            for (int i = -n - 1; i <= n + 1; i++) for (int j = -n - 1; j <= n + 1; j++) {
                double d = Math.sqrt(i * i + j * j), q = lim[(i + n + 1) * (2 * n + 3) + j + n + 1]; if (d > q) continue;
                for (int k = top(x + i, z + j); k > y; k--) put(x + i, k, z + j, Decor.AIR);
                put(x + i, y, z + j, Blocks.WATER.defaultBlockState()); if (d < q - 1.6) { put(x + i, y - 1, z + j, Blocks.WATER.defaultBlockState()); put(x + i, y - 2, z + j, GLASS); } else put(x + i, y - 1, z + j, SOIL);
                if (d > q - 1.2 && p(.12)) put(x + i, y + 1, z + j, Blocks.LILY_PAD.defaultBlockState());
            }
        }
        void deadTree(int x, int z) {
            int y = spot(x, z); if (y < -60) return; BlockState log = Blocks.MANGROVE_ROOTS.defaultBlockState(), wood = Blocks.STRIPPED_MANGROVE_WOOD.defaultBlockState(); int h = rnd(5, 9);
            for (Direction d : Direction.Plane.HORIZONTAL) if (p(.8)) soft(x + d.getStepX(), y + 1, z + d.getStepZ(), log);
            for (int k = 1; k <= h; k++) soft(x, y + k, z, wood);
            for (int b = 0; b < 4; b++) { double a = r.nextDouble() * 6.28; int s = rnd(h / 2, h); for (int k = 1, n = rnd(2, 4); k <= n; k++) soft(x + (int) Math.round(Math.cos(a) * k), y + s + k / 2, z + (int) Math.round(Math.sin(a) * k), wood); }
        }
        void pipe(int x, int z) {
            if (!free(x, z)) return; int y = top(x, z); boolean ax = r.nextBoolean(); int n = rnd(8, 13);
            for (int k = -n / 2; k <= n / 2; k++) for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) { if (p(.07)) continue; put(ax ? x + k : x + i, y + 1 + j, ax ? z + i : z + k, p(.7) ? RUST : Blocks.WEATHERED_CUT_COPPER.defaultBlockState()); }
        }
        void sea() {
            for (int i = 0; i < 3; i++) { int x = cx + r.nextInt(16), z = cz + r.nextInt(16), y = bed(x, z); if (y < 58) for (int a = -3; a <= 3; a++) for (int c = -3; c <= 3; c++) if (a * a + c * c < 10 && p(.6)) { int t = bed(x + a, z + c); if (GROUND.contains(at(x + a, t, z + c).getBlock()) || at(x + a, t, z + c).is(Blocks.GRAVEL)) put(x + a, t, z + c, p(.5) ? GLASS : Blocks.PRISMARINE.defaultBlockState()); } }
            for (int i = 0; i < 5; i++) { int x = cx + r.nextInt(16), z = cz + r.nextInt(16), y = bed(x, z); if (y < 60 && at(x, y, z).isSolidRender() && at(x, y + 1, z).is(Blocks.WATER)) put(x, y + 1, z, Blocks.SEA_PICKLE.defaultBlockState().setValue(SeaPickleBlock.PICKLES, rnd(1, 4)).setValue(BlockStateProperties.WATERLOGGED, true)); }
            if (p(.10)) drums(cx + 8, cz + 8, 7, true);
        }

        // --- hiver nucleaire
        void winter() {
            for (int i = 0; i < 3; i++) patch(cx + r.nextInt(16), cz + r.nextInt(16), 2 + r.nextDouble() * 3, p(.6) ? Blocks.SNOW_BLOCK.defaultBlockState() : Blocks.STONE.defaultBlockState(), .6);
            for (int i = 0, n = rnd(1, 3); i < n; i++) pine(cx + r.nextInt(16), cz + r.nextInt(16), Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), Blocks.SNOW_BLOCK.defaultBlockState(), .85);
            if (p(.10)) { int x = cx + 8, z = cz + 8, y = spot(x, z), h = rnd(5, 13); if (y > -60) for (int k = -1; k <= h; k++) { double q = 2.2 * (1 - (double) k / h); for (int i = -2; i <= 2; i++) for (int j = -2; j <= 2; j++) if (i * i + j * j <= q * q + .1) soft(x + i, y + k, z + j, p(.2) ? ASH : Blocks.PACKED_ICE.defaultBlockState()); } }
            for (int i = 0; i < 16; i++) for (int j = 0; j < 16; j++) { int x = cx + i, z = cz + j, t = top(x, z); if (at(x, t, z).is(Blocks.WATER) && at(x, t, z).getFluidState().isSource() && p(.93)) { put(x, t, z, Blocks.ICE.defaultBlockState()); continue; } if (!p(.45)) continue; int y = dry(x, z); if (y > 61 && at(x, y + 1, z).isAir()) put(x, y + 1, z, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, rnd(1, 3))); }
            plant(4, SHRUB);
        }

        // --- ville morte
        void city() {
            for (int i = 0; i < 2; i++) patch(cx + r.nextInt(16), cz + r.nextInt(16), 2 + r.nextDouble() * 4, p(.5) ? mod("asphalt") : SOIL, .65);
            for (int i = 0, n = rnd(3, 9); i < n; i++) { int x = cx + r.nextInt(16), z = cz + r.nextInt(16), y = dry(x, z); if (y > -60) for (int k = 1, h = p(.2) ? 2 : 1; k <= h; k++) soft(x, y + k, z, p(.75) ? OLD : p(.5) ? RUST : Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState()); }
            if (p(.16)) wall(cx + 8, cz + 8);
            if (p(.10)) car(cx + 7, cz + 7);
            if (p(.12)) { int x = cx + r.nextInt(16), z = cz + r.nextInt(16), y = dry(x, z); if (y > -60) { for (int k = 1; k <= 5; k++) soft(x, y + k, z, Blocks.ANDESITE_WALL.defaultBlockState()); soft(x, y + 6, z, p(.4) ? LAMP : Blocks.REDSTONE_LAMP.defaultBlockState()); } }
            if (p(.35)) pine(cx + r.nextInt(16), cz + r.nextInt(16), Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), NEEDLES, 1);
            plant(5, Blocks.SHORT_DRY_GRASS.defaultBlockState()); plant(2, Blocks.DEAD_BUSH.defaultBlockState());
        }
        void wall(int x, int z) {
            int y = spot(x, z); if (y < -60) return; boolean ax = r.nextBoolean(); int n = rnd(4, 9);
            for (int k = 0; k < n; k++) { int a = ax ? x + k - n / 2 : x, c = ax ? z : z + k - n / 2, t = dry(a, c); if (t < -60 || Math.abs(t - y) > 2) continue; for (int h = 1, m = rnd(1, 5); h <= m; h++) if (!(h == 2 && k % 3 == 1)) soft(a, t + h, c, p(.85) ? OLD : Blocks.BRICKS.defaultBlockState()); }
        }
        void car(int x, int z) {
            int y = spot(x, z); for (int i = 0; i < 2; i++) for (int j = 0; j < 4; j++) if (dry(x + i, z + j) != y) return; if (y < -60) return;
            Block[] cs = {Blocks.RED_CONCRETE, Blocks.LIGHT_BLUE_CONCRETE, Blocks.WHITE_CONCRETE, Blocks.GREEN_CONCRETE}; BlockState col = cs[r.nextInt(4)].defaultBlockState();
            for (int i = 0; i < 2; i++) for (int j = 0; j < 4; j++) { put(x + i, y + 1, z + j, p(.25) ? RUST : col); if (j == 1 || j == 2) put(x + i, y + 2, z + j, j == 1 ? Blocks.GRAY_STAINED_GLASS.defaultBlockState() : p(.5) ? RUST : col); }
        }

        // --- terres brulees de corium
        void badlands() {
            for (int i = 0; i < 2; i++) if (p(.7)) vein(cx + r.nextInt(16), cz + r.nextInt(16));
            patch(cx + r.nextInt(16), cz + r.nextInt(16), 2 + r.nextDouble() * 3, Blocks.BASALT.defaultBlockState(), .7);
            if (p(.30)) columns(cx + rnd(3, 12), cz + rnd(3, 12));
            if (p(.18)) pool(cx + 8, cz + 8);
            if (p(.3)) { int x = cx + r.nextInt(16), z = cz + r.nextInt(16), y = dry(x, z); if (y > -60) { put(x, y, z, Blocks.MAGMA_BLOCK.defaultBlockState()); } }
            plant(2, SHRUB);
        }
        void vein(int x, int z) {
            double a = r.nextDouble() * 6.28, fx = x, fz = z;
            for (int k = 0, n = rnd(8, 18); k < n; k++) { int ix = (int) fx, iz = (int) fz; if (ix < cx - 8 || iz < cz - 8 || ix > cx + 23 || iz > cz + 23) return; int y = dry(ix, iz); if (y > -60) { put(ix, y, iz, CORIUM); if (p(.4)) { int y2 = dry(ix + 1, iz); if (y2 > -60) put(ix + 1, y2, iz, CORIUM); } } a += (r.nextDouble() - .5) * .9; fx += Math.cos(a); fz += Math.sin(a); }
        }
        void columns(int x, int z) {
            if (!free(x, z)) return;
            for (int i = -3; i <= 3; i++) for (int j = -3; j <= 3; j++) { double d = Math.sqrt(i * i + j * j); if (d > 3.3) continue; int y = dry(x + i, z + j); if (y < -60) continue; int h = (int) Math.round((3.4 - d) * (1 + r.nextDouble() * 1.8)); for (int k = 1; k <= h; k++) put(x + i, y + k, z + j, k == h && p(.15) ? CORIUM : Blocks.BASALT.defaultBlockState()); }
        }
        void pool(int x, int z) {
            int y = spot(x, z), n = rnd(2, 4); if (y < 62) return;
            for (int i = -n - 1; i <= n + 1; i++) for (int j = -n - 1; j <= n + 1; j++) if (i * i + j * j <= (n + 1) * (n + 1) + 1 && top(x + i, z + j) < y) return; // pas de coulee sur une pente
            for (int i = -n - 1; i <= n + 1; i++) for (int j = -n - 1; j <= n + 1; j++) {
                double d = Math.sqrt(i * i + j * j); if (d > n + 1.3) continue;
                for (int k = top(x + i, z + j); k > y; k--) if (GROUND.contains(at(x + i, k, z + j).getBlock())) put(x + i, k, z + j, Decor.AIR);
                if (d <= n) { put(x + i, y, z + j, Blocks.LAVA.defaultBlockState()); put(x + i, y - 1, z + j, Blocks.MAGMA_BLOCK.defaultBlockState()); } else put(x + i, y, z + j, CORIUM);
            }
        }

        // --- bosquet mutant
        void grove() {
            patch(cx + r.nextInt(16), cz + r.nextInt(16), 2 + r.nextDouble() * 3, SOIL, .7);
            for (int i = 0, n = rnd(2, 4); i < n; i++) mushroom(cx + r.nextInt(16), cz + r.nextInt(16), p(.25) ? rnd(12, 19) : rnd(5, 11));
            plant(12, SPROUT); plant(3, Blocks.BROWN_MUSHROOM.defaultBlockState()); plant(7, Blocks.SHORT_GRASS.defaultBlockState()); plant(2, Blocks.FERN.defaultBlockState());
        }
        void mushroom(int x, int z, int h) {
            int y = spot(x, z); if (y < -60) return; for (int k = 1; k <= h + 1; k++) if (!(at(x, y + k, z).isAir() || at(x, y + k, z).canBeReplaced())) return;
            BlockState CAP = p(.3) ? VIOLET : Gen.CAP, stem = Blocks.MUSHROOM_STEM.defaultBlockState(); boolean big = h > 11; int kind = r.nextInt(3); double rad = big ? 5 + r.nextDouble() * 1.4 : 2 + h * .22;
            for (int k = 1; k <= h; k++) { soft(x, y + k, z, stem); if (big) { soft(x + 1, y + k, z, stem); soft(x, y + k, z + 1, stem); soft(x + 1, y + k, z + 1, stem); } }
            int n = (int) Math.ceil(rad) + 1;
            for (int i = -n; i <= n; i++) for (int j = -n; j <= n; j++) {
                double d = Math.sqrt(i * i + j * j); if (d > rad + .3) continue;
                if (kind == 0) { int q = h + 1 + (int) Math.round(Math.sqrt(Math.max(0, 1 - d * d / (rad * rad))) * rad * .55); soft(x + i, y + q, z + j, CAP); if (d > rad - 1) for (int k = 1, m = rnd(1, 2); k <= m; k++) soft(x + i, y + q - k, z + j, CAP); else if (d > 1.5 && q - 1 > h && p(.8)) soft(x + i, y + q - 1, z + j, CAP); }
                else if (kind == 1) { soft(x + i, y + h + 1, z + j, CAP); if (d <= rad * .5) soft(x + i, y + h + 2, z + j, CAP); }
                else { int q = h + 1 - (int) Math.round(d * d / (rad * rad) * rad * .45); soft(x + i, y + q, z + j, CAP); if (d > 1.2) soft(x + i, y + q - 1, z + j, d > rad - 1 ? CAP : Decor.AIR); }
                if (d > 1.5 && d < rad - 1 && p(.05)) soft(x + i, y + h - (kind == 2 ? 2 : 0), z + j, Blocks.SHROOMLIGHT.defaultBlockState());
            }
        }

        // --- grottes de stockage
        void caves() {
            for (int i = 0; i < 26; i++) {
                int x = cx + r.nextInt(16), z = cz + r.nextInt(16), y = rnd(-54, 48); BlockPos q = new BlockPos(x, y, z);
                if (!w.getBlockState(q).isAir() || !biome(w.getBiome(q)).equals("waste_caverns")) continue;
                int g = y; while (g > y - 14 && at(x, g, z).isAir()) g--;
                BlockState f = at(x, g, z); if (!f.isSolidRender() || f.is(DRUM.getBlock())) continue;
                double k = r.nextDouble();
                if (k < .22) { for (int a = -2; a <= 2; a++) for (int c = -2; c <= 2; c++) if (p(.4) && at(x + a, g + 1, z + c).isAir() && at(x + a, g, z + c).isSolidRender()) { put(x + a, g + 1, z + c, DRUM); if (p(.3) && at(x + a, g + 2, z + c).isAir()) put(x + a, g + 2, z + c, DRUM); } }
                else if (k < .55) { for (int a = -3; a <= 3; a++) for (int c = -3; c <= 3; c++) if (a * a + c * c < 11 && p(.7) && at(x + a, g, z + c).isSolidRender() && at(x + a, g + 1, z + c).isAir()) { put(x + a, g, z + c, p(.8) ? MYC : SOIL); if (p(.22)) put(x + a, g + 1, z + c, SPROUT); } }
                else if (k < .72) { for (int a = -2; a <= 2; a++) for (int c = -2; c <= 2; c++) if (a * a + c * c < 6 && p(.6) && at(x + a, g, z + c).isSolidRender()) put(x + a, g, z + c, CORIUM); }
                else if (k < .86) { int t = g + 1; while (t < g + 14 && at(x, t, z).isAir()) t++; if (at(x, t, z).isSolidRender() && t - g > 3) for (int h = g + 1; h < t; h++) put(x, h, z, h % 5 == 0 ? mod("hazard_concrete") : OLD); }
                else put(x, g + 1, z, LAMP);
            }
        }
    }

    private UraniumBiomes() {}
}
