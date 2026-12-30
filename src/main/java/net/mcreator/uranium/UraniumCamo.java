package net.mcreator.uranium;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.model.DynamicBlockStateModel;
import net.neoforged.neoforge.model.data.ModelData;
import net.neoforged.neoforge.model.data.ModelProperty;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jspecify.annotations.Nullable;

/**
 * Faux plancher et chemin de cables (2026-12-30, demande de Paul) : un clic droit avec un bloc plein leur donne l'aspect de ce bloc, sans le consommer.
 * Un second clic avec le meme bloc, ou accroupi, le pose normalement. Accroupi main vide : retour a l'aspect d'origine.
 */
@EventBusSubscriber(modid = "uranium")
public final class UraniumCamo {
    private UraniumCamo() {}

    static final String[] IDS = {"raised_floor", "cable_tray"};
    static BlockEntityType<Skin> TYPE;

    /** Un cube plein et opaque, sans entite : une machine se pose toujours du premier clic. */
    static boolean fits(BlockState s, BlockGetter l, BlockPos p) { return s.getRenderShape() == RenderShape.MODEL && !s.hasBlockEntity() && s.canOcclude() && s.isCollisionShapeFullBlock(l, p); }

    static @Nullable BlockState worn(BlockGetter l, BlockPos p) { return l.getBlockEntity(p) instanceof Skin k ? k.look : null; }

    public static class Shell extends Block implements EntityBlock {
        protected Shell(BlockBehaviour.Properties p) { super(p.strength(1.5f, 6).requiresCorrectToolForDrops().noOcclusion().dynamicShape().isRedstoneConductor((s, l, q) -> false)); }

        @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new Skin(p, s); }
        @Override protected boolean propagatesSkylightDown(BlockState s) { return true; }
        @Override protected int getLightDampening(BlockState s) { return 0; }
        @Override protected VoxelShape getVisualShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return Shapes.empty(); }

        @Override
        protected InteractionResult useItemOn(ItemStack held, BlockState s, Level l, BlockPos p, Player who, InteractionHand hand, BlockHitResult hit) {
            if (!(held.getItem() instanceof BlockItem b) || !(l.getBlockEntity(p) instanceof Skin k)) return InteractionResult.TRY_WITH_EMPTY_HAND;
            BlockState look = b.getBlock().getStateForPlacement(new BlockPlaceContext(who, hand, held, hit));
            if (look == null) look = b.getBlock().defaultBlockState();
            if (look.getBlock() instanceof Shell || !fits(look, l, p) || k.look != null && k.look.is(look.getBlock())) return InteractionResult.TRY_WITH_EMPTY_HAND;
            return dress(l, p, k, who, look);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState s, Level l, BlockPos p, Player who, BlockHitResult hit) {
            return who.isSecondaryUseActive() && who.getMainHandItem().isEmpty() && l.getBlockEntity(p) instanceof Skin k && k.look != null ? dress(l, p, k, who, null) : InteractionResult.PASS;
        }

        private static InteractionResult dress(Level l, BlockPos p, Skin k, Player who, @Nullable BlockState look) {
            if (!(who instanceof ServerPlayer sp)) return InteractionResult.SUCCESS;
            if (!who.mayBuild() || UraniumDatacenter.refused(sp, UraniumStorage.Networks.get(l, p), UraniumDatacenter.ADMIN)) return InteractionResult.FAIL;
            BlockState heard = look != null ? look : l.getBlockState(p);
            k.wear(look);
            l.playSound(null, p, heard.getSoundType(l, p, who).getPlaceSound(), SoundSource.BLOCKS, 0.7f, 1);
            if (look != null) sp.sendOverlayMessage(Component.literal("Looks like " + look.getBlock().getName().getString() + ". Sneak with an empty hand to undo.").withStyle(ChatFormatting.GRAY));
            return InteractionResult.SUCCESS;
        }
    }

    /** Chemin de cables : oriente, mince, et plein une fois camoufle. */
    public static class Tray extends Shell {
        public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
        protected Tray(BlockBehaviour.Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH)); }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
        @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
        @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }

        @Override
        protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
            return worn(l, p) != null ? Shapes.block() : s.getValue(FACING).getAxis() == Direction.Axis.Z ? box(1, 10, 0, 15, 16, 16) : box(0, 10, 1, 16, 16, 15);
        }
    }

    public static final class Skin extends BlockEntity {
        @Nullable BlockState look;
        Skin(BlockPos p, BlockState s) { super(TYPE, p, s); }

        void wear(@Nullable BlockState s) { look = s; setChanged(); if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3); }

        @Override protected void saveAdditional(ValueOutput o) { super.saveAdditional(o); if (look != null) o.store("look", BlockState.CODEC, look); }
        @Override
        protected void loadAdditional(ValueInput i) {
            super.loadAdditional(i);
            BlockState old = look;
            look = i.read("look", BlockState.CODEC).filter(s -> s.getBlock() != Blocks.AIR).orElse(null); // bloc d'un mod retire
            if (level != null && level.isClientSide() && old != look) { requestModelDataUpdate(); level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 8); }
        }

        @Override public Packet<ClientGamePacketListener> getUpdatePacket() { return ClientboundBlockEntityDataPacket.create(this); }
        @Override public CompoundTag getUpdateTag(HolderLookup.Provider r) { return saveCustomOnly(r); }
        @Override public ModelData getModelData() { return look == null ? ModelData.EMPTY : ModelData.of(LOOK, look); }
    }

    static final ModelProperty<BlockState> LOOK = new ModelProperty<>();

    private static Block[] blocks() { Block[] b = new Block[IDS.length]; for (int i = 0; i < b.length; i++) b[i] = UraniumReactor.block(IDS[i]); return b; }

    @SubscribeEvent
    public static void register(RegisterEvent e) { e.register(Registries.BLOCK_ENTITY_TYPE, h -> h.register(UraniumReactor.id("camouflage"), TYPE = new BlockEntityType<>(Skin::new, Set.of(blocks())))); }

    // ================================================================== client
    @EventBusSubscriber(modid = "uranium", value = Dist.CLIENT)
    public static final class Client {
        private Client() {}

        /** Le modele d'origine, ou celui du bloc imite. */
        private record Worn(BlockStateModel own) implements DynamicBlockStateModel {
            private static BlockStateModel of(BlockState s) { return Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(s); }
            @Override public void collectParts(BlockAndTintGetter l, BlockPos p, BlockState s, RandomSource r, List<BlockStateModelPart> out) { BlockState w = l.getModelData(p).get(LOOK); if (w == null) own.collectParts(l, p, s, r, out); else of(w).collectParts(l, p, w, r, out); }
            @Override public @Nullable Object createGeometryKey(BlockAndTintGetter l, BlockPos p, BlockState s, RandomSource r) { BlockState w = l.getModelData(p).get(LOOK); return w == null ? own.createGeometryKey(l, p, s, r) : of(w).createGeometryKey(l, p, w, r); }
            @Override public Material.Baked particleMaterial(BlockAndTintGetter l, BlockPos p, BlockState s) { BlockState w = l.getModelData(p).get(LOOK); return w == null ? own.particleMaterial(l, p, s) : of(w).particleMaterial(l, p, w); }
            @Override public int materialFlags(BlockAndTintGetter l, BlockPos p, BlockState s) { BlockState w = l.getModelData(p).get(LOOK); return w == null ? own.materialFlags(l, p, s) : of(w).materialFlags(l, p, w); }
            @Override public Material.Baked particleMaterial() { return own.particleMaterial(); }
            @Override public int materialFlags() { return own.materialFlags(); }
        }

        /** Herbe et autres blocs teintes par le biome. */
        private record Tint(net.minecraft.client.color.block.BlockColors colors, int layer) implements BlockTintSource {
            @Override public int color(BlockState s) { return -1; }
            @Override
            public int colorInWorld(BlockState s, BlockAndTintGetter l, BlockPos p) {
                BlockState w = l.getModelData(p).get(LOOK);
                BlockTintSource t = w == null ? null : colors.getTintSource(w, layer);
                return t == null ? -1 : t.colorInWorld(w, l, p);
            }
        }

        @SubscribeEvent
        public static void models(ModelEvent.ModifyBakingResult e) {
            Map<BlockState, BlockStateModel> all = e.getBakingResult().blockStateModels(), mine = new HashMap<>();
            for (Block b : blocks()) for (BlockState s : b.getStateDefinition().getPossibleStates()) mine.put(s, new Worn(all.get(s)));
            all.putAll(mine);
        }

        @SubscribeEvent
        public static void tints(RegisterColorHandlersEvent.BlockTintSources e) { e.register(IntStream.range(0, 4).<BlockTintSource>mapToObj(i -> new Tint(e.getBlockColors(), i)).toList(), blocks()); }
    }
}
