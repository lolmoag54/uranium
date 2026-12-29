package net.mcreator.uranium;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import static net.mcreator.uranium.UraniumReactor.path;

/**
 * L'eolienne a assembler (2026-12-29, demande de Frivolus : « l'eolienne doit etre en plusieurs blocs »). Code personnalise verrouille.
 * Un socle (element MCreator « Windturbine »), 3 a 12 morceaux de mat, une tete avec ses pales. Le fil part du socle. Plus la tete est haute, plus elle donne.
 * Modeles et recettes : tools/atelier/nouveautes.js et structures.js (wind). Dessin : UraniumWindTurbineRenderer. Le courant passe par UraniumWires.
 */
@EventBusSubscriber(modid = "uranium")
public final class UraniumWind {
    static final String BASE = "windturbine", MAST = "wind_mast", ROTOR = "wind_rotor";
    static final int LEAST = 3, MOST = 12;

    private UraniumWind() {}

    /** masts : morceaux empiles sur le socle ; head : la tete est posee juste au-dessus. */
    record Tower(int masts, boolean head) { boolean runs() { return head && masts >= LEAST && masts <= MOST; } }

    static Tower tower(BlockGetter l, BlockPos base) {
        int n = 0;
        while (n <= MOST && path(l.getBlockState(base.above(n + 1))).equals(MAST)) n++;
        return new Tower(n, path(l.getBlockState(base.above(n + 1))).equals(ROTOR));
    }
    /** Le socle sous une piece, ou null. */
    static BlockPos base(BlockGetter l, BlockPos p) {
        for (int i = 0; i <= MOST + 2; i++) {
            String s = path(l.getBlockState(p.below(i)));
            if (s.equals(BASE)) return p.below(i);
            if (!s.equals(MAST) && !s.equals(ROTOR)) return null;
        }
        return null;
    }

    /** Force du vent a la tete, 0 a 24 ; comme avant : ciel et mauvais temps, puis l'altitude. */
    static double gust(Level l, BlockPos head) { boolean sky = l.canSeeSky(head.above()), storm = l.isRaining() || l.isThundering(); return (sky ? storm ? 24 : 12 : storm ? 12 : 6) * Mth.clamp(head.getY() / 100.0, 0.25, 1); }
    /** FE par tick. Quatre mats valent l'ancienne eolienne, douze mats trois fois plus. */
    static double power(Level l, BlockPos base) { Tower t = tower(l, base); return t.runs() ? gust(l, base.above(t.masts + 1)) * t.masts / 4.0 : 0; }

    /** Clic droit, sauf avec un bloc en main : ce qu'elle donne, ou ce qui manque. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void use(PlayerInteractEvent.RightClickBlock e) {
        String s = path(e.getLevel().getBlockState(e.getPos()));
        if (e.isCanceled() || !s.equals(BASE) && !s.equals(MAST) && !s.equals(ROTOR) || !e.getItemStack().isEmpty()) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l)) return;
        BlockPos b = base(l, e.getPos());
        Tower t = b == null ? null : tower(l, b);
        String text = t == null ? "No wind turbine base under this mast" : t.runs() ? "Wind turbine: " + t.masts + " masts, " + String.format(java.util.Locale.ROOT, "%.1f", power(l, b)) + " FE/t" + (t.masts < MOST ? ". Up to " + MOST + " masts for more" : ". Full height")
                : t.masts > MOST ? "Too high: " + MOST + " masts at most" : t.masts < LEAST ? "Stack at least " + LEAST + " masts on the base (" + t.masts + " now), then the rotor on top" : "Put a wind rotor on top of the masts";
        p.sendOverlayMessage(Component.literal(text).withStyle(t != null && t.runs() ? ChatFormatting.AQUA : ChatFormatting.GOLD));
    }

    // ================================================================== les blocs
    static final class Mast extends Block {
        private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 16, 12);
        Mast(BlockBehaviour.Properties p) { super(p); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
        @Override protected VoxelShape getOcclusionShape(BlockState s) { return Shapes.empty(); }
    }

    static final class Rotor extends Block implements EntityBlock {
        private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 16, 15);
        Rotor(BlockBehaviour.Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(BlockStateProperties.HORIZONTAL_FACING); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, c.getHorizontalDirection().getOpposite()); }
        @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(BlockStateProperties.HORIZONTAL_FACING, r.rotate(s.getValue(BlockStateProperties.HORIZONTAL_FACING))); }
        @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(BlockStateProperties.HORIZONTAL_FACING))); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
        @Override protected VoxelShape getOcclusionShape(BlockState s) { return Shapes.empty(); }
        @Override protected RenderShape getRenderShape(BlockState s) { return RenderShape.INVISIBLE; } // dessine par UraniumWindTurbineRenderer
        @Override public BlockEntity newBlockEntity(BlockPos p, BlockState s) { return new Head(p, s); }
    }
    static final class Head extends BlockEntity { Head(BlockPos p, BlockState s) { super(TYPE, p, s); } }

    static BlockEntityType<Head> TYPE;
    private static final Map<String, Block> BLOCKS = new LinkedHashMap<>();

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.BLOCK, h -> {
            for (String id : new String[]{MAST, ROTOR}) {
                Identifier key = UraniumReactor.id(id);
                BlockBehaviour.Properties p = BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, key)).strength(1, 10).sound(SoundType.METAL).noOcclusion().isRedstoneConductor((s, l, q) -> false).isSuffocating((s, l, q) -> false).isViewBlocking((s, l, q) -> false);
                Block b = id.equals(MAST) ? new Mast(p) : new Rotor(p);
                BLOCKS.put(id, b);
                h.register(key, b);
            }
        });
        e.register(Registries.BLOCK_ENTITY_TYPE, h -> h.register(UraniumReactor.id(ROTOR), TYPE = new BlockEntityType<>(Head::new, Set.of(BLOCKS.get(ROTOR)))));
        e.register(Registries.ITEM, h -> BLOCKS.forEach((id, b) -> { Identifier key = UraniumReactor.id(id); h.register(key, new UraniumWires.Placed(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, key)).useBlockDescriptionPrefix())); }));
    }

    @SubscribeEvent
    public static void tab(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().identifier().equals(UraniumReactor.id("energycreativetab"))) for (String id : BLOCKS.keySet()) e.accept(UraniumReactor.item(id)); }
}
