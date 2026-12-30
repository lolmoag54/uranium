package net.mcreator.uranium;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import org.jspecify.annotations.Nullable;

import static net.mcreator.uranium.UraniumReactor.path;

/**
 * Les sanctuaires des boss (2026-12-29, demande de Frivolus : « une structure pour invoquer les boss, pour tous, dans cette dimension, comme Rufus »). Code personnalise verrouille.
 * Structures : tools/atelier/sanctuaires.js (et porte_zero.js pour Rufus). Autels : tools/atelier/autels.js, un modele et un objet par boss, un seul bloc (boss_altar, propriete « boss »).
 * L'objet d'invocation de ce boss, pose sur son autel, lance l'appel (UraniumArenas.call, UraniumEmpyrean.rise, UraniumGroundZero.call) ; la cle de l'horizon allume le portail dresse derriere l'autel d'Ylem.
 * Ailleurs, l'objet n'appelle rien : dans le Wasteland il montre le chemin du sanctuaire, dans les autres dimensions il dit ou aller.
 */
@EventBusSubscriber(modid = "uranium")
public final class UraniumShrines {
    static final String ALTAR = "boss_altar", HALF = "beryllium_half", SEEN = "uranium_seen_shrines";
    static final IntegerProperty BOSS = IntegerProperty.create("boss", 0, 7);
    static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;

    /** Piece mobile d'un autel (modele altar_<boss>_<id>) : hauteur du centre en 1/16, inclinaison et tour par tick en degres, balancement en 1/16. */
    record Part(String id, double y, float tilt, float spin, float bob) {}
    static Part part(String id, double y, double tilt, double spin, double bob) { return new Part(id, y, (float) tilt, (float) spin, (float) bob); }

    /** L'ordre est celui de la propriete « boss » et de ORDER dans autels.js. top : hauteur ou flotte l'objet attendu. */
    enum Shrine {
        DONAR("shrine_donar", "Donar", "The Broken Torus", "The thunder never left", UraniumBosses.BEACON, UraniumBossArt.DONAR, 1.3, part("a", 13.4, 0, 3, 0.3), part("b", 17, 14, -1.4, 0.8)),
        VAELKOR("shrine_vaelkor", "Vaelkor", "The Molten Bastion", "A knight still guards the fire", UraniumBosses.SIGIL, UraniumBossArt.VAELKOR, 1.5, part("a", 16.5, 0, 1.2, 0.5), part("b", 17, 6, -0.8, 1)),
        BAKEL("shrine_bakel", "Bakel", "The Dead Plastic Works", "Something was left in the mold", UraniumBakel.KEY, UraniumBossArt.BAKEL, 0.86, part("a", 19.6, 0, 0, 0.9)),
        ORLOGAR("shrine_orlogar", "Orlogar", "The Stopped Clock", "It only needs winding", UraniumOrlogar.KEY, UraniumBossArt.ORLOGAR, 1.3, part("a", 3, 0, 0.6, 0), part("b", 12.4, 0, -0.1, 0), part("c", 12.8, 0, -1.2, 0)),
        VESPER("shrine_vesper", "Vesper", "The Masked Theatre", "You are expected", UraniumVesper.KEY, UraniumBossArt.VESPER, 1.4, part("a", 21, 0, 0.7, 1.2)),
        URIEL("shrine_uriel", "Uriel", "The First Dawn", "The light is waiting", UraniumEmpyrean.HALO, UraniumBossArt.URIEL, 1.05, part("a", 23, 0, 0.8, 0.6), part("b", 20.6, 0, -1.6, 0.6)),
        RUFUS("ground_zero_gate", "Rufus", "The Gate to Ground Zero", "", HALF, UraniumBossArt.RUFUS, 1.4, part("a", 25, 0, 2, 2)),
        YLEM("shrine_ylem", "Ylem", "The Broken Horizon", "Nothing began anywhere else", UraniumGenesis.HORIZON, UraniumBossArt.YLEM, 0.95, part("a", 15, 17, 2.4, 0.4), part("b", 14, 0, -0.5, 1));

        final String id, boss, title, line, item;
        final int style, color;
        final double top;
        final Part[] parts;
        final TagKey<Structure> tag;
        Shrine(String id, String boss, String title, String line, String item, int style, double top, Part... parts) { this.id = id; this.boss = boss; this.title = title; this.line = line; this.item = item; this.style = style; this.top = top; this.parts = parts; color = UraniumBossArt.HUE[style]; tag = TagKey.create(Registries.STRUCTURE, UraniumReactor.id(id)); }
        String altar() { return "altar_" + UraniumBossArt.ID[style]; }
        /** Echelle du modele pose, comme dans autels.js : largeur, hauteur. */
        float wide() { return this == RUFUS ? 1.45f : 1.6f; }
        float high() { return this == RUFUS ? 1 : 1.6f; }
        static @Nullable Shrine of(ItemStack s) { for (Shrine q : values()) if (UraniumBosses.holds(s, q.item)) return q; return null; }
    }

    private UraniumShrines() {}

    // ================================================================== clics
    @SubscribeEvent
    public static void onBlock(PlayerInteractEvent.RightClickBlock e) {
        BlockState s = e.getLevel().getBlockState(e.getPos());
        Shrine held = Shrine.of(e.getItemStack());
        if (path(s).equals(ALTAR)) {
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.SUCCESS);
            if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l)) return;
            Shrine want = Shrine.values()[s.getValue(BOSS)];
            if (want == Shrine.RUFUS) { // le socle de l'assemblage critique : c'est lui qui repond
                BlockPos up = e.getPos().above();
                UraniumGroundZero.call(p, l, path(l.getBlockState(up)).equals(UraniumGroundZero.ASSEMBLY) ? up : e.getPos().immutable());
                return;
            }
            if (held != want) { say(p, held != null ? "This altar belongs to " + want.boss + "." : "This altar waits for: " + name(want.item), want.color); return; }
            offer(l, p, e.getPos(), want, e.getItemStack());
        } else if (held != null) {
            if (held == Shrine.URIEL && UraniumEmpyrean.in(e.getLevel()) || held == Shrine.RUFUS && path(s).equals(UraniumGroundZero.ASSEMBLY) || held == Shrine.YLEM && path(s).equals(UraniumGenesis.FRAME)) return; // la, l'objet a deja son usage
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.SUCCESS);
            if (e.getEntity() instanceof ServerPlayer p) point(p, e.getItemStack(), e.getHand());
        }
    }

    @SubscribeEvent
    public static void onAir(PlayerInteractEvent.RightClickItem e) {
        Shrine held = Shrine.of(e.getItemStack());
        if (held == null || held == Shrine.URIEL && UraniumEmpyrean.in(e.getLevel())) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getEntity() instanceof ServerPlayer p) point(p, e.getItemStack(), e.getHand());
    }

    private static String name(String item) { return new ItemStack(UraniumReactor.item(item)).getHoverName().getString(); }
    static void say(ServerPlayer p, String s, int color) { p.sendOverlayMessage(Component.literal(s).withColor(color)); }

    private static void offer(ServerLevel l, ServerPlayer p, BlockPos at, Shrine s, ItemStack stack) {
        Vec3 o = Vec3.atBottomCenterOf(at);
        UraniumBossArt.with(s.style, () -> {
            UraniumBosses.fx(l, UraniumBosses.IMPLODE, o.add(0, s.top * s.high() + 0.3, 0), 5, 0, 0, 24, s.color);
            UraniumBosses.fx(l, UraniumBosses.RING, o, 0.6, 7, 0.8, 16, s.color);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, o.add(0, s.top * s.high(), 0), 0.45, 26, 0, 24, s.color);
            UraniumBossArt.cry(l, o, "cast", 1.6f, 1);
        });
        if (s == Shrine.URIEL) { UraniumEmpyrean.rise(p, l); return; }
        if (s == Shrine.YLEM) { // le portail le plus proche de l'autel
            BlockPos gate = null;
            for (BlockPos q : BlockPos.betweenClosed(at.offset(-16, -2, -16), at.offset(16, 16, 16))) if (path(l.getBlockState(q)).equals(UraniumGenesis.FRAME) && (gate == null || q.distSqr(at) < gate.distSqr(at))) gate = q.immutable();
            if (gate == null) say(p, "No gate stands near this altar. Build one of Horizon Frames: 5 wide and 7 high inside.", s.color); else UraniumGenesis.light(l, p, gate);
            return;
        }
        UraniumArenas.Room r = UraniumArenas.roomOf(stack);
        if (r != null) UraniumArenas.call(p, stack, r, 0);
    }

    /** Un monde cree avec « Generate structures » coupe n'aura jamais de sanctuaire. */
    static boolean bare(ServerLevel l) { return !l.getServer().getWorldGenSettings().options().generateStructures(); }

    /** L'autel de ce boss est-il a portee du cercle ? */
    static boolean near(ServerPlayer p, String item) {
        if (bare((ServerLevel) p.level()) && UraniumGroundZero.waste(p.level())) return true;
        for (BlockPos q : BlockPos.betweenClosed(p.blockPosition().offset(-9, -6, -9), p.blockPosition().offset(9, 6, 9))) {
            BlockState s = p.level().getBlockState(q);
            if (path(s).equals(ALTAR) && Shrine.values()[s.getValue(BOSS)].item.equals(item)) return true;
        }
        return false;
    }

    /** L'objet montre le chemin : une trainee vers le sanctuaire le plus proche, sa distance et sa direction. Quatre secondes de repos. */
    static void point(ServerPlayer p, ItemStack stack, InteractionHand hand) {
        if (p.getCooldowns().isOnCooldown(stack)) return;
        Shrine s = Shrine.of(stack);
        if (s == null) return;
        String title = s.title;
        int color = s.color;
        p.getCooldowns().addCooldown(stack, 80);
        p.swing(hand, true);
        if (!(p.level() instanceof ServerLevel l)) return;
        if (!UraniumGroundZero.waste(l)) { say(p, title + " stands in the Wasteland. Use it there: it shows the way." + (s == Shrine.YLEM ? " Or use it on a gate of Horizon Frames." : ""), color); return; }
        if (bare(l)) { // monde cree sans structures : il n'y a pas d'autel, l'objet appelle sur place
            if (s == Shrine.YLEM) say(p, "Use it on a gate of Horizon Frames: 5 wide and 7 high inside.", color); else if (s == Shrine.RUFUS) UraniumGroundZero.wake(p, l); else if (s == Shrine.URIEL) UraniumEmpyrean.rise(p, l); else { UraniumArenas.Room r = UraniumArenas.roomOf(stack); if (r != null) UraniumArenas.call(p, stack, r, 0); }
            return;
        }
        BlockPos at = l.findNearestMapStructure(s.tag, p.blockPosition(), UraniumGroundZero.REACH, false);
        if (at == null) { say(p, title + " is too far away. Walk on, and try again.", color); return; }
        UraniumGroundZero.trail(l, p, at, title, color, "It is right here. Set it on the altar.");
    }

    // ================================================================== premiere visite : le nom du lieu ; un battement sur l'autel
    @SubscribeEvent
    public static void onVisit(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel l) || l.getGameTime() % 40 != 0 || !UraniumGroundZero.waste(l)) return;
        Set<BlockPos> done = new HashSet<>();
        for (ServerPlayer p : l.players()) for (Shrine s : Shrine.values()) {
            if (s == Shrine.RUFUS) continue; // sa porte s'annonce elle-meme (UraniumGroundZero)
            StructureStart g = l.structureManager().getStructureWithPieceAt(p.blockPosition(), s.tag);
            if (!g.isValid()) continue;
            int seen = p.getPersistentData().getIntOr(SEEN, 0), bit = 1 << s.ordinal();
            if ((seen & bit) == 0) {
                p.getPersistentData().putInt(SEEN, seen | bit);
                p.connection.send(new ClientboundSetTitlesAnimationPacket(15, 60, 20));
                p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(s.line).withColor(s.color)));
                p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(s.title)));
            }
            BlockPos m = g.getBoundingBox().getCenter();
            if (!done.add(m)) continue;
            for (int y = g.getBoundingBox().minY(); y <= g.getBoundingBox().maxY(); y++) {
                BlockPos q = new BlockPos(m.getX(), y, m.getZ());
                if (!path(l.getBlockState(q)).equals(ALTAR)) continue;
                UraniumBossArt.with(s.style, () -> {
                    UraniumBosses.fx(l, UraniumBosses.RING, Vec3.atBottomCenterOf(q), 0.8, 4.4, 0.3, 26, s.color);
                    if (l.getGameTime() % 80 == 0) UraniumBossArt.cry(l, Vec3.atCenterOf(q), "heart", 0.7f, 1);
                });
                break;
            }
        }
    }

    // ================================================================== l'autel
    static final class Altar extends Block implements EntityBlock {
        private static final VoxelShape SHAPE = Block.box(-3, 0, -3, 19, 19, 19), STAND = Block.box(-3, 0, -3, 19, 16, 19); // celui de Rufus porte l'assemblage critique
        Altar(BlockBehaviour.Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(BOSS, 0).setValue(FACING, Direction.SOUTH)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(BOSS, FACING); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
        @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
        @Override protected BlockState mirror(BlockState s, Mirror m) { return s.setValue(FACING, m.mirror(s.getValue(FACING))); }
        @Override protected ItemStack getCloneItemStack(LevelReader l, BlockPos p, BlockState s, boolean data) { return new ItemStack(UraniumReactor.item(Shrine.values()[s.getValue(BOSS)].altar())); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return s.getValue(BOSS) == Shrine.RUFUS.ordinal() ? STAND : SHAPE; }
        @Override protected VoxelShape getOcclusionShape(BlockState s) { return Shapes.empty(); }
        /** Une poussiere de la couleur du boss monte autour de l'autel. */
        @Override public void animateTick(BlockState s, Level l, BlockPos p, net.minecraft.util.RandomSource r) {
            double a = r.nextDouble() * Math.PI * 2, d = 0.9 + r.nextDouble() * 1.6;
            l.addParticle(new net.minecraft.core.particles.DustParticleOptions(Shrine.values()[s.getValue(BOSS)].color, 0.9f), p.getX() + 0.5 + Math.cos(a) * d, p.getY() + 0.1 + r.nextDouble() * 1.4, p.getZ() + 0.5 + Math.sin(a) * d, 0, 0.05, 0);
        }
        @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new AltarEntity(p, s); }
    }
    static final class AltarEntity extends BlockEntity { AltarEntity(BlockPos p, BlockState s) { super(TYPE, p, s); } }

    static Block BLOCK;
    static BlockEntityType<AltarEntity> TYPE;

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        Identifier key = UraniumReactor.id(ALTAR), half = UraniumReactor.id(HALF);
        e.register(Registries.BLOCK, h -> h.register(key, BLOCK = new Altar(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, key)).strength(-1, 3_600_000).noLootTable().sound(SoundType.POLISHED_DEEPSLATE).noOcclusion().lightLevel(s -> 10).isRedstoneConductor((s, l, q) -> false))));
        e.register(Registries.BLOCK_ENTITY_TYPE, h -> h.register(key, TYPE = new BlockEntityType<>(AltarEntity::new, Set.of(BLOCK))));
        e.register(Registries.ITEM, h -> {
            for (Shrine q : Shrine.values()) {
                Identifier id = UraniumReactor.id(q.altar());
                h.register(id, new UraniumWires.Placed(BLOCK, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))) {
                    @Override protected @Nullable BlockState getPlacementState(BlockPlaceContext c) { BlockState s = super.getPlacementState(c); return s == null ? null : s.setValue(BOSS, q.ordinal()); }
                });
            }
            BuiltInRegistries.ITEM.addAlias(key, UraniumReactor.id(Shrine.DONAR.altar())); // l'objet unique d'avant le 2026-12-30
            h.register(half, new UraniumWires.Thing(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, half)).stacksTo(16)));
        });
    }

    @SubscribeEvent
    public static void tab(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().identifier().equals(UraniumReactor.id("wastelandcreativetab"))) { for (Shrine q : Shrine.values()) e.accept(UraniumReactor.item(q.altar())); e.accept(UraniumReactor.item(HALF)); } }

    /** Les pieces mobiles de l'autel, le sceau du boss autour, et l'objet attendu qui flotte. Tout brille plus fort quand le joueur a l'objet en main. */
    @EventBusSubscriber(modid = "uranium", value = Dist.CLIENT)
    public static final class Client {
        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers e) { e.registerBlockEntityRenderer(TYPE, Draw::new); }

        static final class State extends BlockEntityRenderState {
            final ItemStackRenderState item = new ItemStackRenderState();
            final ItemStackRenderState[] parts = {new ItemStackRenderState(), new ItemStackRenderState(), new ItemStackRenderState()};
            Shrine q;
            float t, turn, want;
            int light;
        }

        static final class Draw implements BlockEntityRenderer<AltarEntity, State> {
            private final ItemModelResolver models;
            Draw(BlockEntityRendererProvider.Context c) { models = c.itemModelResolver(); }
            @Override public State createRenderState() { return new State(); }

            @Override
            public void extractRenderState(AltarEntity be, State s, float part, Vec3 cam, ModelFeatureRenderer.@Nullable CrumblingOverlay crack) {
                BlockEntityRenderState.extractBase(be, s, crack);
                s.item.clear();
                s.q = null;
                Level l = be.getLevel();
                if (l == null || !be.getBlockState().hasProperty(BOSS)) return;
                Shrine q = s.q = Shrine.values()[be.getBlockState().getValue(BOSS)];
                s.t = l.getGameTime() % 72000 + part;
                s.turn = 180 - be.getBlockState().getValue(FACING).toYRot();
                s.light = LevelRenderer.getLightCoords(l, be.getBlockPos().above());
                Player me = Minecraft.getInstance().player;
                s.want = me != null && UraniumBosses.holds(me.getMainHandItem(), q.item) ? 1 : 0.55f;
                for (int i = 0; i < s.parts.length; i++) {
                    s.parts[i].clear();
                    if (i < q.parts.length) models.updateForTopItem(s.parts[i], MODELS.computeIfAbsent(q.altar() + "_" + q.parts[i].id, Draw::shell), ItemDisplayContext.NONE, l, null, 0);
                }
                if (q != Shrine.RUFUS || l.getBlockState(be.getBlockPos().above()).isAir()) models.updateForTopItem(s.item, MODELS.computeIfAbsent(q.item, k -> new ItemStack(UraniumReactor.item(k))), ItemDisplayContext.GROUND, l, null, 0);
            }

            private static final Map<String, ItemStack> MODELS = new HashMap<>();
            /** Une piece n'est qu'un modele : un objet quelconque qui en porte l'image. */
            private static ItemStack shell(String id) {
                ItemStack s = new ItemStack(net.minecraft.world.item.Items.STICK);
                s.set(DataComponents.ITEM_MODEL, UraniumReactor.id(id));
                return s;
            }

            @Override
            public void submit(State s, PoseStack ps, SubmitNodeCollector out, @Nullable CameraRenderState cam) {
                Shrine q = s.q;
                if (q == null) return;
                for (int i = 0; i < q.parts.length; i++) {
                    Part k = q.parts[i];
                    ps.pushPose();
                    ps.translate(0.5, (k.y * q.high() + k.bob * Mth.sin(s.t * 0.05f + i * 2)) / 16, 0.5);
                    ps.scale(q.wide(), q.wide(), q.wide());
                    ps.mulPose(Axis.YP.rotationDegrees(s.turn));
                    ps.mulPose(Axis.XP.rotationDegrees(k.tilt));
                    ps.mulPose(Axis.YP.rotationDegrees(s.t * k.spin % 360));
                    s.parts[i].submit(ps, out, s.light, OverlayTexture.NO_OVERLAY, 0);
                    ps.popPose();
                }
                float t = s.t, want = s.want;
                UraniumShade.put(out, ps, UraniumBossArt.Client.type(), (pose, vc) -> {
                    UraniumBossArt.Client.Pen p = new UraniumBossArt.Client.Pen(pose, vc, Vec3.ZERO);
                    double r = want < 1 ? 2.9 : 3.3;
                    p.with(q.style, q.color, want * (0.85 + 0.15 * Math.sin(t * 0.08)), t / 2400 % 0.7, 40, 0.3).shape(UraniumBossArt.Client.SEAL, r).flat(new Vec3(0.5, 0.03, 0.5), r, 0);
                });
                if (s.item.isEmpty()) return;
                ps.pushPose();
                ps.translate(0.5, q.top * q.high() + 0.05 * Mth.sin(s.t * 0.07f), 0.5);
                ps.pushPose();
                ps.translate(0, 0.2, 0);
                UraniumStructures.Client.Draw.halo(ps, out, cam, 0.75f + 0.08f * Mth.sin(s.t * 0.13f), q.color, 0.5f * want);
                ps.popPose();
                ps.mulPose(Axis.YP.rotationDegrees(s.t * 1.6f));
                ps.scale(1.5f, 1.5f, 1.5f);
                s.item.submit(ps, out, 0xF000F0, OverlayTexture.NO_OVERLAY, 0);
                ps.popPose();
            }

            @Override public boolean shouldRenderOffScreen() { return true; }
            @Override public AABB getRenderBoundingBox(AltarEntity be) { return new AABB(be.getBlockPos()).expandTowards(0, 3, 0).inflate(3, 0, 3); }
        }
    }
}
