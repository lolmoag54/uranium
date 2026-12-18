package net.mcreator.radiocraft.block;

import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.LiquidBlock;

import net.mcreator.radiocraft.init.RadiocraftModFluids;

public class SulfuricacidBlock extends LiquidBlock {
	public SulfuricacidBlock(BlockBehaviour.Properties properties) {
		super(RadiocraftModFluids.SULFURICACID.get(), properties.mapColor(MapColor.WATER).strength(100f).noCollision().noLootTable().liquid().pushReaction(PushReaction.DESTROY).sound(SoundType.EMPTY).replaceable());
	}
}