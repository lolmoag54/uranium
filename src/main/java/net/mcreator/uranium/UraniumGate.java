package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.mojang.serialization.Codec;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import org.jspecify.annotations.Nullable;

import static net.mcreator.uranium.UraniumReactor.data;
import static net.mcreator.uranium.UraniumReactor.facing;
import static net.mcreator.uranium.UraniumReactor.part;
import static net.mcreator.uranium.UraniumReactor.path;

/**
 * La porte du Wasteland (2026-12-29, demande de Frivolus : « refait le portail » -> grande porte animee). Code personnalise verrouille.
 *
 * Une structure comme les autres (UraniumMultiblocks.Kind.GATE : 23 cadres et un coeur, 7 x 7), qui devient un seul modele (UraniumStructures, tools/atelier/structures.js : gate).
 * L'allumeur l'ouvre ; elle reste ouverte. On passe en se tenant dedans une demi-seconde ; objets, animaux et vehicules passent aussi.
 * De l'autre cote, elle cherche une porte ouverte a moins de NEAR blocs des memes coordonnees ; sinon elle en construit une, sur un sol libre, sans rien casser d'autre que des feuilles, avec un escalier si le terrain est en pente.
 *
 * Les anciens portails en blocs de plomb (element MCreator « Radioactivewasteland ») marchent toujours, mais l'allumeur n'en fait plus de nouveaux.
 */
@EventBusSubscriber(modid = "uranium")
public final class UraniumGate {
    static final String CORE = "wasteland_gate", FRAME = "gate_frame", IGNITER = "radioactivewasteland", OPEN = "gateOpen";
    static final ResourceKey<Level> WASTE = ResourceKey.create(Registries.DIMENSION, UraniumReactor.id("radioactivewasteland"));
    static final int NEAR = 160, STAY = 12, COLOR = 0xA8FF3A;

    private UraniumGate() {}

    // ================================================================== portes ouvertes, gardees avec le monde
    static final class Doors extends SavedData {
        static final SavedDataType<Doors> TYPE = new SavedDataType<>(UraniumReactor.id("wasteland_gates"), l -> new Doors(List.of()), l -> GlobalPos.CODEC.listOf().xmap(Doors::new, d -> List.copyOf(d.all)));
        final List<GlobalPos> all;
        Doors(List<GlobalPos> a) { all = new ArrayList<>(a); }
    }
    static Doors doors(ServerLevel l) { return l.getServer().overworld().getDataStorage().computeIfAbsent(Doors.TYPE); }

    static boolean open(ServerLevel l, BlockPos p) { CompoundTag d = l.getBlockEntity(p) == null ? null : data(l, p); return d != null && d.getBooleanOr(OPEN, false); }

    private static void set(ServerLevel l, BlockPos p, boolean open) {
        CompoundTag d = data(l, p);
        if (d == null) return;
        d.putBoolean(OPEN, open);
        BlockEntity be = l.getBlockEntity(p);
        if (be != null) be.setChanged();
        GlobalPos g = GlobalPos.of(l.dimension(), p.immutable());
        Doors all = doors(l);
        all.all.remove(g);
        if (open) all.all.add(g);
        all.setDirty();
    }

    /** Centre de l'anneau. */
    static Vec3 heart(BlockPos p) { return Vec3.atCenterOf(p).add(0, 3, 0); }

    // ================================================================== clic
    /** La porte est complete : l'allumeur l'ouvre. */
    static void use(ServerPlayer p, ServerLevel l, BlockPos at) {
        if (open(l, at)) { say(p, "The gate is open. Walk through it.", ChatFormatting.GREEN); return; }
        InteractionHand h = UraniumBosses.holds(p.getMainHandItem(), IGNITER) ? InteractionHand.MAIN_HAND : UraniumBosses.holds(p.getOffhandItem(), IGNITER) ? InteractionHand.OFF_HAND : null;
        if (h == null) { say(p, "The gate is complete. Strike it with the igniter.", ChatFormatting.GOLD); return; }
        if (!waste(l) && !l.dimension().equals(Level.OVERWORLD)) { say(p, "It only opens between the Overworld and the Wasteland.", ChatFormatting.RED); return; }
        p.getItemInHand(h).hurtAndBreak(1, p, h.asEquipmentSlot());
        p.swing(h, true);
        set(l, at, true);
        blaze(l, at);
    }
    private static void blaze(ServerLevel l, BlockPos at) {
        Vec3 o = heart(at);
        UraniumVfx.fx(l, "machine/gate_open", o);
        UraniumBosses.fx(l, UraniumBosses.RAYS, o, 6, 0, 0, 40, COLOR);
        UraniumBosses.fx(l, UraniumBosses.SHAKE, o, 0.4, 0, 0, 16, 0);
        UraniumReactor.sound(l, at, "minecraft:block.end_portal.spawn", SoundSource.BLOCKS, 1, 1.3f);
        UraniumReactor.sound(l, at, "minecraft:block.beacon.activate", SoundSource.BLOCKS, 2, 0.6f);
    }

    /** L'allumeur ne fait plus de portail en blocs de plomb. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void igniter(PlayerInteractEvent.RightClickBlock e) {
        if (!UraniumBosses.holds(e.getItemStack(), IGNITER)) return;
        if (path(e.getLevel().getBlockState(e.getPos())).equals(CORE) || e.getLevel().getBlockEntity(e.getPos()) instanceof UraniumStructures.PartEntity q && q.id.equals(CORE)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.FAIL);
        if (e.getEntity() instanceof ServerPlayer p) say(p, "It opens a Wasteland Gate: build one first, then strike it.", ChatFormatting.GOLD);
    }

    private static void say(ServerPlayer p, String s, ChatFormatting c) { p.sendOverlayMessage(Component.literal(s).withStyle(c)); }
    static boolean waste(Level l) { return l.dimension().equals(WASTE); }

    // ================================================================== passage
    private static final Map<UUID, Integer> INSIDE = new HashMap<>();
    @SubscribeEvent
    public static void stopped(ServerStoppedEvent e) { INSIDE.clear(); }

    /** Appele a chaque tick par UraniumMultiblocks, pour chaque porte chargee. */
    static void tick(ServerLevel l, BlockPos p, boolean formed, long now) {
        boolean open = open(l, p);
        if (!formed) { if (open && UraniumStructures.loaded(l, p) && now % 20 == 0) set(l, p, false); return; }
        Direction f = facing(l.getBlockState(p));
        if (now % 10 == 0) UraniumStructures.power(l, CORE, part(p, f, 0, 0, 2), f, open ? 2 : 0);
        if (!open) return;
        Vec3 o = heart(p);
        if (now % 7 == 0) UraniumVfx.fx(l, "machine/gate", o);
        if (now % 80 == 0) UraniumReactor.sound(l, p.above(3), "minecraft:block.portal.ambient", SoundSource.BLOCKS, 0.5f, 0.7f);
        Direction side = f.getClockWise();
        AABB box = new AABB(o, o).inflate(side.getStepX() != 0 ? 2.4 : 0.35, 2.5, side.getStepZ() != 0 ? 2.4 : 0.35);
        for (Entity e : l.getEntities((Entity) null, box, q -> q.isAlive() && !q.isPassenger() && !q.isSpectator())) {
            if (e.isOnPortalCooldown() || !e.canUsePortal(true)) continue;
            if (e instanceof ServerPlayer || e.hasExactlyOnePlayerPassenger()) {
                int n = INSIDE.merge(e.getUUID(), 1, Integer::sum);
                if (n == 1 && e instanceof ServerPlayer s) UraniumReactor.sound(l, s.blockPosition(), "minecraft:block.portal.trigger", SoundSource.PLAYERS, 0.35f, 1.6f);
                if (n < STAY) continue;
            }
            INSIDE.remove(e.getUUID());
            cross(l, p, f, e);
        }
        if (now % 20 == 0) INSIDE.keySet().removeIf(id -> { Entity e = l.getEntity(id); return e != null && !e.getBoundingBox().intersects(box) && near(p, e.blockPosition(), 32); });
    }
    private static boolean near(BlockPos a, BlockPos b, int r) { return Math.abs(a.getX() - b.getX()) <= r && Math.abs(a.getZ() - b.getZ()) <= r; }

    private static void cross(ServerLevel l, BlockPos at, Direction f, Entity e) {
        ServerLevel to = waste(l) ? l.getServer().overworld() : l.getServer().getLevel(WASTE);
        if (to == null) return;
        BlockPos g = arrival(to, at, f);
        Direction d = facing(to.getBlockState(g));
        Vec3 v = Vec3.atBottomCenterOf(g).add(d.getStepX() * 3.2, 0.05, d.getStepZ() * 3.2);
        UraniumVfx.fx(l, "machine/gate_step", e.position().add(0, 1, 0));
        e.setPortalCooldown();
        Entity n = e.teleport(new TeleportTransition(to, v, Vec3.ZERO, d.toYRot(), 0, TeleportTransition.PLAY_PORTAL_SOUND.then(TeleportTransition.PLACE_PORTAL_TICKET)));
        if (n == null) return;
        n.setPortalCooldown();
        UraniumVfx.fx(to, "machine/gate_step", v.add(0, 1, 0));
    }

    /** La porte d'arrivee : la plus proche des memes coordonnees, sinon une neuve. */
    private static BlockPos arrival(ServerLevel to, BlockPos from, Direction f) {
        BlockPos c = to.getWorldBorder().clampToBounds(from.getX(), from.getY(), from.getZ());
        while (true) {
            GlobalPos best = null;
            double far = NEAR;
            for (GlobalPos g : doors(to).all) {
                double q = Math.hypot(g.pos().getX() - c.getX(), g.pos().getZ() - c.getZ());
                if (g.dimension().equals(to.dimension()) && q <= far) { best = g; far = q; }
            }
            if (best == null) return build(to, c, f);
            to.getChunk(best.pos());
            if (path(to.getBlockState(best.pos())).equals(CORE) && open(to, best.pos())) return best.pos();
            doors(to).all.remove(best); // cassee pendant que personne ne regardait
            doors(to).setDirty();
        }
    }

    /** Cherche un sol libre et plat, sans structure ; pose un dallage, 23 cadres et le coeur, deja ouverts. Rien n'est casse, sauf les feuilles et les herbes. */
    private static BlockPos build(ServerLevel l, BlockPos c, Direction f) {
        // le relief se lit d'abord dans le generateur, sans creer de zones ; seule la place choisie est chargee
        var gen = l.getChunkSource().getGenerator();
        var rnd = l.getChunkSource().randomState();
        record Site(BlockPos at, int high, double score) {}
        List<Site> sites = new ArrayList<>();
        for (int r = 0; r <= 60; r += 12) for (int x = -r; x <= r; x += 12) for (int z = -r; z <= r; z += 12) {
            if (Math.max(Math.abs(x), Math.abs(z)) != r) continue;
            BlockPos o = c.offset(x, 0, z);
            int lo = Integer.MAX_VALUE, hi = Integer.MIN_VALUE, wet = 0;
            for (int i = -5; i <= 5; i += 5) for (int s = -5; s <= 5; s += 5) {
                BlockPos q = part(o, f, i - 2, s, 0);
                int y = gen.getBaseHeight(q.getX(), q.getZ(), Heightmap.Types.OCEAN_FLOOR_WG, l, rnd);
                lo = Math.min(lo, y);
                hi = Math.max(hi, y);
                if (y < gen.getSeaLevel()) wet++;
            }
            double q = (hi - lo) * 1.5 + wet * 2 + r * 0.08;
            sites.add(new Site(o, hi, q));
        }
        sites.sort(java.util.Comparator.comparingDouble(Site::score));
        // puis on evite les arbres : six places au plus, la premiere ou rien ne depasse du sol, sinon la moins encombree
        BlockPos spot = c;
        int top = l.getMinY(), extra = Integer.MAX_VALUE;
        for (Site w : sites.subList(0, Math.min(6, sites.size()))) {
            int high = l.getMinY();
            for (int i = -4; i <= 4; i++) for (int s = -4; s <= 4; s++) { BlockPos q = part(w.at, f, i, s, 0); l.getChunk(q); high = Math.max(high, l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, q.getX(), q.getZ())); }
            if (high - w.high < extra) { extra = high - w.high; spot = w.at; top = high; }
            if (extra <= 2) break;
        }
        BlockPos best = new BlockPos(spot.getX(), Math.min(top, l.getMaxY() - 12), spot.getZ());
        BlockState floor = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState(), edge = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
        for (int i = -4; i <= 4; i++) for (int s = -4; s <= 4; s++) {
            for (int u = 0; u <= 7; u++) { BlockPos q = part(best, f, i, s, u); BlockState b = l.getBlockState(q); if (!b.isAir() && (b.is(BlockTags.LEAVES) || b.canBeReplaced())) l.setBlock(q, Blocks.AIR.defaultBlockState(), 2 | 16); }
            boolean rim = Math.abs(i) == 4 || Math.abs(s) == 4;
            for (int u = -1; u >= (rim ? -2 : -5); u--) { BlockPos q = part(best, f, i, s, u); BlockState b = l.getBlockState(q); if (u == -1 ? b.isAir() || b.canBeReplaced() || !b.isCollisionShapeFullBlock(l, q) && l.getBlockEntity(q) == null : b.isAir() || b.canBeReplaced()) l.setBlock(q, rim ? edge : floor, 2 | 16); }
        }
        // un escalier descend jusqu'au sol, devant
        BlockState step = Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, f.getOpposite());
        for (int s = -1; s <= 1; s++) for (int n = 1; n <= 40; n++) {
            BlockPos q = part(best, f, -4 - n, s, -1 - n);
            l.getChunk(q);
            BlockState b = l.getBlockState(q);
            if (!b.isAir() && !b.canBeReplaced() && !b.is(BlockTags.LEAVES)) break;
            l.setBlock(q, step, 2 | 16);
            if (l.getBlockState(q.below()).canBeReplaced()) l.setBlock(q.below(), edge, 2 | 16);
        }
        UraniumMultiblocks.Kind k = UraniumMultiblocks.Kind.GATE;
        for (int s = -3; s <= 3; s++) for (int u = 0; u <= 6; u++) if (k.want(0, s, u).equals(FRAME) && (s != 0 || u != 0)) l.setBlock(part(best, f, 0, s, u), BLOCKS.get(FRAME).defaultBlockState(), 2 | 16);
        l.setBlock(best, BLOCKS.get(CORE).defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, f), 3);
        UraniumReactor.tracked(l, CORE).add(best.immutable());
        set(l, best, true);
        return best;
    }

    // ================================================================== les blocs
    static final BooleanProperty FORMED = BooleanProperty.create("formed");

    static final class Core extends Block implements EntityBlock {
        Core(BlockBehaviour.Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH).setValue(FORMED, false)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(BlockStateProperties.HORIZONTAL_FACING, FORMED); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, c.getHorizontalDirection().getOpposite()); }
        @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(BlockStateProperties.HORIZONTAL_FACING, r.rotate(s.getValue(BlockStateProperties.HORIZONTAL_FACING))); }
        @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(BlockStateProperties.HORIZONTAL_FACING))); }
        @Override protected VoxelShape getOcclusionShape(BlockState s) { return Shapes.empty(); }
        @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new CoreEntity(p, s); }
    }
    static final class CoreEntity extends BlockEntity { CoreEntity(BlockPos p, BlockState s) { super(TYPE, p, s); } }
    static final class Frame extends Block {
        Frame(BlockBehaviour.Properties p) { super(p); }
        @Override protected VoxelShape getOcclusionShape(BlockState s) { return Shapes.empty(); }
    }

    static BlockEntityType<CoreEntity> TYPE;
    static final Map<String, Block> BLOCKS = new LinkedHashMap<>();

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.BLOCK, h -> {
            for (String id : new String[]{CORE, FRAME}) {
                Identifier key = UraniumReactor.id(id);
                BlockBehaviour.Properties p = BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, key)).strength(3, 30).sound(SoundType.METAL).noOcclusion().isRedstoneConductor((s, l, q) -> false);
                Block b = id.equals(CORE) ? new Core(p.lightLevel(s -> 6)) : new Frame(p.lightLevel(s -> 3));
                BLOCKS.put(id, b);
                h.register(key, b);
            }
        });
        e.register(Registries.BLOCK_ENTITY_TYPE, h -> h.register(UraniumReactor.id(CORE), TYPE = new BlockEntityType<>(CoreEntity::new, Set.of(BLOCKS.get(CORE)))));
        e.register(Registries.ITEM, h -> BLOCKS.forEach((id, b) -> { Identifier key = UraniumReactor.id(id); h.register(key, new UraniumWires.Placed(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, key)).useBlockDescriptionPrefix())); }));
    }

    @SubscribeEvent
    public static void tab(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().identifier().equals(UraniumReactor.id("wastelandcreativetab"))) for (String id : BLOCKS.keySet()) e.accept(UraniumReactor.item(id)); }
}
