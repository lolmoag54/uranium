package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class PlasticblockBlock extends Block {
	public PlasticblockBlock(BlockBehaviour.Properties properties) {
		super(properties.mapColor(MapColor.SNOW).strength(1f, 3f).requiresCorrectToolForDrops());
	}
}