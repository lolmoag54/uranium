package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class OilsandBlock extends FallingBlock {
	public static final MapCodec<OilsandBlock> CODEC = simpleCodec(OilsandBlock::new);

	@Override
	public MapCodec<OilsandBlock> codec() {
		return CODEC;
	}

	@Override
	public int getDustColor(BlockState blockstate, BlockGetter world, BlockPos pos) {
		return blockstate.getMapColor(world, pos).col;
	}

	public OilsandBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.SAND).strength(0.6f, 0.5f));
	}
}