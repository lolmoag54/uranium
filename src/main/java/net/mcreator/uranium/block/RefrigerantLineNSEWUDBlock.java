package net.mcreator.uranium.block;

import net.mcreator.uranium.init.UraniumModBlocks;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.mcreator.uranium.init.UraniumModItems;
import java.util.function.Function;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class RefrigerantLineNSEWUDBlock extends Block {
	public static final EnumProperty<Direction> FACING = DirectionalBlock.FACING;
	private final Function<BlockState, VoxelShape> shapes = this.makeShapes();

	public RefrigerantLineNSEWUDBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.METAL).strength(1.5f, 6f).noOcclusion().isRedstoneConductor((bs, br, bp) -> false));
		this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
	}

	private Function<BlockState, VoxelShape> makeShapes() {
		return this.getShapeForEachState(state -> {
			return switch (state.getValue(FACING)) {
				case NORTH -> Shapes.or(box(5, 5, 5, 11, 11, 11), box(5, 5, 0, 11, 11, 5), box(5, 5, 11, 11, 11, 16), box(11, 5, 5, 16, 11, 11), box(0, 5, 5, 5, 11, 11), box(5, 11, 5, 11, 16, 11), box(5, 0, 5, 11, 5, 11));
				case EAST -> Shapes.or(box(5, 5, 5, 11, 11, 11), box(11, 5, 5, 16, 11, 11), box(0, 5, 5, 5, 11, 11), box(5, 5, 11, 11, 11, 16), box(5, 5, 0, 11, 11, 5), box(5, 11, 5, 11, 16, 11), box(5, 0, 5, 11, 5, 11));
				case WEST -> Shapes.or(box(5, 5, 5, 11, 11, 11), box(0, 5, 5, 5, 11, 11), box(11, 5, 5, 16, 11, 11), box(5, 5, 0, 11, 11, 5), box(5, 5, 11, 11, 11, 16), box(5, 11, 5, 11, 16, 11), box(5, 0, 5, 11, 5, 11));
				case UP -> Shapes.or(box(5, 5, 5, 11, 11, 11), box(5, 11, 5, 11, 16, 11), box(5, 0, 5, 11, 5, 11), box(11, 5, 5, 16, 11, 11), box(0, 5, 5, 5, 11, 11), box(5, 5, 11, 11, 11, 16), box(5, 5, 0, 11, 11, 5));
				case DOWN -> Shapes.or(box(5, 5, 5, 11, 11, 11), box(5, 0, 5, 11, 5, 11), box(5, 11, 5, 11, 16, 11), box(11, 5, 5, 16, 11, 11), box(0, 5, 5, 5, 11, 11), box(5, 5, 0, 11, 11, 5), box(5, 5, 11, 11, 11, 16));
				default -> Shapes.or(box(5, 5, 5, 11, 11, 11), box(5, 5, 11, 11, 11, 16), box(5, 5, 0, 11, 11, 5), box(0, 5, 5, 5, 11, 11), box(11, 5, 5, 16, 11, 11), box(5, 11, 5, 11, 16, 11), box(5, 0, 5, 11, 5, 11));
			};
		});
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return shapes.apply(state);
	}

	@Override
	public boolean propagatesSkylightDown(BlockState state) {
		return true;
	}

	@Override
	public int getLightDampening(BlockState state) {
		return 0;
	}

	@Override
	public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = super.getStateForPlacement(context);
		if (state == null)
			return null;
		return state.setValue(FACING, context.getNearestLookingDirection().getOpposite());
	}

	public BlockState rotate(BlockState state, Rotation rot) {
		return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
	}

	public BlockState mirror(BlockState state, Mirror mirrorIn) {
		return state.rotate(mirrorIn.getRotation(state.getValue(FACING)));
	}

	@Override
	public ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state, boolean includeData, Player entity) {
		return new ItemStack(UraniumModBlocks.REFRIGERANT_LINE.get());
	}
}