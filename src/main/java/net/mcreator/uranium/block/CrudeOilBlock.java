package net.mcreator.uranium.block;

import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.LiquidBlock;

import net.mcreator.uranium.init.UraniumModFluids;

public class CrudeOilBlock extends LiquidBlock {
	public CrudeOilBlock(BlockBehaviour.Properties properties) {
		super(UraniumModFluids.CRUDE_OIL.get(), properties.mapColor(MapColor.COLOR_BLACK).strength(100f).noCollision().noLootTable().liquid().pushReaction(PushReaction.DESTROY).sound(SoundType.EMPTY).replaceable());
	}
}