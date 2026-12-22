package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;

import com.mojang.serialization.MapCodec;

public class MonazitesandBlock extends FallingBlock {
	public static final MapCodec<MonazitesandBlock> CODEC = simpleCodec(MonazitesandBlock::new);

	@Override
	public MapCodec<MonazitesandBlock> codec() {
		return CODEC;
	}

	@Override
	public int getDustColor(BlockState blockstate, BlockGetter world, BlockPos pos) {
		return blockstate.getMapColor(world, pos).col;
	}

	public MonazitesandBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.SAND).strength(0.6f, 0.5f));
	}
}