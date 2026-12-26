package net.mcreator.uranium.block;

import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;

import net.mcreator.uranium.init.UraniumModBlocks;

public class CoolantReedBlock extends FlowerBlock {
	public CoolantReedBlock(BlockBehaviour.Properties properties) {
		super(MobEffects.POISON, 60, properties.mapColor(MapColor.PLANT).sound(SoundType.GRASS).instabreak().postProcess((bs, br, bp) -> bp).emissiveRendering((bs, br, bp) -> true).lightLevel(state -> 6).noCollision()
				.offsetType(BlockBehaviour.OffsetType.XZ).pushReaction(PushReaction.DESTROY));
	}

	@Override
	public int getFlammability(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
		return 100;
	}

	@Override
	public int getFireSpreadSpeed(BlockState state, BlockGetter world, BlockPos pos, Direction face) {
		return 60;
	}

	@Override
	public boolean mayPlaceOn(BlockState groundState, BlockGetter worldIn, BlockPos pos) {
		return groundState.is(Blocks.GRASS_BLOCK) || groundState.is(Blocks.DIRT) || groundState.is(Blocks.COARSE_DIRT) || groundState.is(Blocks.PODZOL) || groundState.is(Blocks.MUD) || groundState.is(Blocks.SAND) || groundState.is(Blocks.GRAVEL)
				|| groundState.is(Blocks.STONE) || groundState.is(Blocks.TUFF) || groundState.is(Blocks.BLACKSTONE) || groundState.is(Blocks.BASALT) || groundState.is(UraniumModBlocks.MUTANT_MYCELIUM.get())
				|| groundState.is(UraniumModBlocks.CONTAMINATED_DIRT.get()) || groundState.is(UraniumModBlocks.YELLOWCAKE_DUST_BLOCK.get()) || groundState.is(UraniumModBlocks.FALLOUT_ASH.get()) || groundState.is(UraniumModBlocks.SCORCHED_SAND.get())
				|| groundState.is(UraniumModBlocks.TRINITITE.get()) || groundState.is(UraniumModBlocks.WEATHERED_CONCRETE.get());
	}

	@Override
	public boolean canSurvive(BlockState blockstate, LevelReader worldIn, BlockPos pos) {
		BlockPos blockpos = pos.below();
		BlockState groundState = worldIn.getBlockState(blockpos);
		return this.mayPlaceOn(groundState, worldIn, blockpos);
	}
}