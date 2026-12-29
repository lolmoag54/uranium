package net.mcreator.uranium;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.ChatFormatting;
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
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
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
 * Structures : tools/atelier/sanctuaires.js. Chacune a un autel (boss_altar, propriete « boss ») ; l'objet d'invocation de ce boss, pose dessus, lance l'appel d'avant
 * (UraniumArenas.call, UraniumEmpyrean.rise). Ailleurs, l'objet n'appelle plus rien : dans le Wasteland il montre le chemin du sanctuaire, dans les autres dimensions il dit ou aller.
 * Rufus garde sa porte (UraniumGroundZero) : son autel prend maintenant la demi-sphere de beryllium. Ylem garde sa porte de l'horizon.
 */
@EventBusSubscriber(modid = "uranium")
public final class UraniumShrines {
    static final String ALTAR = "boss_altar", HALF = "beryllium_half", SEEN = "uranium_seen_shrines";
    static final IntegerProperty BOSS = IntegerProperty.create("boss", 0, 5);

    /** L'ordre est celui de la propriete « boss » et de LIST dans sanctuaires.js. */
    enum Shrine {
        DONAR("shrine_donar", "Donar", "The Broken Torus", "The thunder never left", UraniumBosses.BEACON, UraniumBosses.BLUE),
        VAELKOR("shrine_vaelkor", "Vaelkor", "The Molten Bastion", "A knight still guards the fire", UraniumBosses.SIGIL, UraniumBosses.ORANGE),
        BAKEL("shrine_bakel", "Bakel", "The Dead Plastic Works", "Something was left in the mold", UraniumBakel.KEY, UraniumBakel.AMBER),
        ORLOGAR("shrine_orlogar", "Orlogar", "The Stopped Clock", "It only needs winding", UraniumOrlogar.KEY, UraniumOrlogar.RADIUM),
        VESPER("shrine_vesper", "Vesper", "The Masked Theatre", "You are expected", UraniumVesper.KEY, UraniumVesper.VIOLET),
        URIEL("shrine_uriel", "Uriel", "The First Dawn", "The light is waiting", UraniumEmpyrean.HALO, UraniumEmpyrean.GOLD);

        final String id, boss, title, line, item;
        final int color;
        final TagKey<Structure> tag;
        Shrine(String id, String boss, String title, String line, String item, int color) { this.id = id; this.boss = boss; this.title = title; this.line = line; this.item = item; this.color = color & 0xFFFFFF; tag = TagKey.create(Registries.STRUCTURE, UraniumReactor.id(id)); }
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
            if (held != want) { say(p, held != null ? "This altar belongs to " + want.boss + "." : "This altar waits for: " + name(want.item), want.color); return; }
            offer(l, p, e.getPos(), want, e.getItemStack());
        } else if (held != null || UraniumBosses.holds(e.getItemStack(), HALF) && !path(s).equals(UraniumGroundZero.ASSEMBLY)) {
            if (held == Shrine.URIEL && UraniumEmpyrean.in(e.getLevel())) return; // la, l'aureole ramene chez soi
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.SUCCESS);
            if (e.getEntity() instanceof ServerPlayer p) point(p, e.getItemStack(), e.getHand());
        }
    }

    @SubscribeEvent
    public static void onAir(PlayerInteractEvent.RightClickItem e) {
        Shrine held = Shrine.of(e.getItemStack());
        if (held == null && !UraniumBosses.holds(e.getItemStack(), HALF) || held == Shrine.URIEL && UraniumEmpyrean.in(e.getLevel())) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getEntity() instanceof ServerPlayer p) point(p, e.getItemStack(), e.getHand());
    }

    private static String name(String item) { return new ItemStack(UraniumReactor.item(item)).getHoverName().getString(); }
    static void say(ServerPlayer p, String s, int color) { p.sendOverlayMessage(Component.literal(s).withColor(color)); }

    private static void offer(ServerLevel l, ServerPlayer p, BlockPos at, Shrine s, ItemStack stack) {
        Vec3 o = Vec3.atCenterOf(at).add(0, 1, 0);
        UraniumBosses.fx(l, UraniumBosses.IMPLODE, o, 5, 0, 0, 24, s.color);
        UraniumBosses.sound(l, o, "block.respawn_anchor.charge", 1.4f, 0.7f);
        if (s == Shrine.URIEL) { UraniumEmpyrean.rise(p, l); return; }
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
        String title = s == null ? "The Gate to Ground Zero" : s.title;
        int color = s == null ? UraniumRufus.BLUE : s.color;
        p.getCooldowns().addCooldown(stack, 80);
        p.swing(hand, true);
        if (!(p.level() instanceof ServerLevel l)) return;
        if (!UraniumGroundZero.waste(l)) { say(p, title + " stands in the Wasteland. Use it there: it shows the way.", color); return; }
        if (bare(l)) { // monde cree sans structures : il n'y a pas d'autel, l'objet appelle sur place
            if (s == null) UraniumGroundZero.wake(p, l); else if (s == Shrine.URIEL) UraniumEmpyrean.rise(p, l); else { UraniumArenas.Room r = UraniumArenas.roomOf(stack); if (r != null) UraniumArenas.call(p, stack, r, 0); }
            return;
        }
        BlockPos at = l.findNearestMapStructure(s == null ? UraniumGroundZero.GATES : s.tag, p.blockPosition(), UraniumGroundZero.REACH, false);
        if (at == null) { say(p, title + " is too far away. Walk on, and try again.", color); return; }
        UraniumGroundZero.trail(l, p, at, title, color, s == null ? "Set it on the altar, in the middle." : "It is right here. Set it on the altar.");
    }

    // ================================================================== premiere visite : le nom du lieu ; un battement sur l'autel
    @SubscribeEvent
    public static void onVisit(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel l) || l.getGameTime() % 40 != 0 || !UraniumGroundZero.waste(l)) return;
        Set<BlockPos> done = new HashSet<>();
        for (ServerPlayer p : l.players()) for (Shrine s : Shrine.values()) {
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
                UraniumBosses.fx(l, UraniumBosses.RING, Vec3.atCenterOf(q).add(0, 0.6, 0), 0.4, 3.4, 0.2, 30, s.color);
                UraniumBosses.sound(l, Vec3.atCenterOf(q), "block.beacon.ambient", 1.2f, 0.6f);
                break;
            }
        }
    }

    // ================================================================== l'autel
    static final class Altar extends Block implements EntityBlock {
        private static final VoxelShape SHAPE = Shapes.or(Block.box(1, 0, 1, 15, 3, 15), Block.box(3, 3, 3, 13, 10, 13), Block.box(1.5, 10, 1.5, 14.5, 13, 14.5));
        Altar(BlockBehaviour.Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(BOSS, 0)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(BOSS); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
        @Override protected VoxelShape getOcclusionShape(BlockState s) { return Shapes.empty(); }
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
            h.register(key, new UraniumWires.Placed(BLOCK, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, key)).useBlockDescriptionPrefix()));
            h.register(half, new UraniumWires.Thing(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, half)).stacksTo(16)));
        });
    }

    @SubscribeEvent
    public static void tab(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().identifier().equals(UraniumReactor.id("wastelandcreativetab"))) for (String id : List.of(ALTAR, HALF)) e.accept(UraniumReactor.item(id)); }

    /** L'objet attendu flotte au-dessus de l'autel, dans la lueur de son boss. */
    @EventBusSubscriber(modid = "uranium", value = Dist.CLIENT)
    public static final class Client {
        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers e) { e.registerBlockEntityRenderer(TYPE, Draw::new); }

        static final class State extends BlockEntityRenderState { final ItemStackRenderState item = new ItemStackRenderState(); float t; int color, light; }

        static final class Draw implements BlockEntityRenderer<AltarEntity, State> {
            private final ItemModelResolver models;
            Draw(BlockEntityRendererProvider.Context c) { models = c.itemModelResolver(); }
            @Override public State createRenderState() { return new State(); }

            @Override
            public void extractRenderState(AltarEntity be, State s, float part, Vec3 cam, ModelFeatureRenderer.@Nullable CrumblingOverlay crack) {
                BlockEntityRenderState.extractBase(be, s, crack);
                s.item.clear();
                Level l = be.getLevel();
                if (l == null || !be.getBlockState().hasProperty(BOSS)) return;
                Shrine q = Shrine.values()[be.getBlockState().getValue(BOSS)];
                s.color = q.color;
                s.t = l.getGameTime() % 72000 + part;
                s.light = LevelRenderer.getLightCoords(l, be.getBlockPos().above());
                models.updateForTopItem(s.item, new ItemStack(UraniumReactor.item(q.item)), ItemDisplayContext.GROUND, l, null, 0);
            }

            @Override
            public void submit(State s, PoseStack ps, SubmitNodeCollector out, @Nullable CameraRenderState cam) {
                if (s.item.isEmpty()) return;
                ps.pushPose();
                ps.translate(0.5, 1.25 + 0.06 * Mth.sin(s.t * 0.07f), 0.5);
                ps.pushPose();
                ps.translate(0, 0.25, 0);
                UraniumStructures.Client.Draw.halo(ps, out, cam, 0.75f + 0.08f * Mth.sin(s.t * 0.13f), s.color, 0.55f);
                ps.popPose();
                ps.mulPose(Axis.YP.rotationDegrees(s.t * 1.6f));
                ps.scale(1.5f, 1.5f, 1.5f);
                s.item.submit(ps, out, 0xF000F0, OverlayTexture.NO_OVERLAY, 0);
                ps.popPose();
            }

            @Override public boolean shouldRenderOffScreen() { return true; }
            @Override public AABB getRenderBoundingBox(AltarEntity be) { return new AABB(be.getBlockPos()).expandTowards(0, 2, 0).inflate(0.6); }
        }
    }
}
