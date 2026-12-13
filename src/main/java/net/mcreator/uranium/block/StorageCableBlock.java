package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class StorageCableBlock extends Block {
	private static final VoxelShape SHAPE = box(5, 5, 5, 11, 11, 11);

	public StorageCableBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.METAL).strength(1.5f, 6f).noOcclusion().isRedstoneConductor((bs, br, bp) -> false));
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return SHAPE;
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
}