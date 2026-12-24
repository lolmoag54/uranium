package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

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
				|| groundState.is(Blocks.STONE) || groundState.is(Blocks.TUFF) || groundState.is(Blocks.BLACKSTONE) || groundState.is(Blocks.BASALT) || groundState.is(UraniumModItems.DELETED_MOD_ELEMENT.get())
				|| groundState.is(UraniumModItems.DELETED_MOD_ELEMENT.get()) || groundState.is(UraniumModItems.DELETED_MOD_ELEMENT.get()) || groundState.is(UraniumModItems.DELETED_MOD_ELEMENT.get())
				|| groundState.is(UraniumModItems.DELETED_MOD_ELEMENT.get()) || groundState.is(UraniumModItems.DELETED_MOD_ELEMENT.get()) || groundState.is(UraniumModItems.DELETED_MOD_ELEMENT.get());
	}

	@Override
	public boolean canSurvive(BlockState blockstate, LevelReader worldIn, BlockPos pos) {
		BlockPos blockpos = pos.below();
		BlockState groundState = worldIn.getBlockState(blockpos);
		return this.mayPlaceOn(groundState, worldIn, blockpos);
	}
}