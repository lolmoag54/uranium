package net.mcreator.uranium.block;

import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;

public class PlasticblockBlock extends Block {
	public PlasticblockBlock(BlockBehaviour.Properties properties) {
		super(properties.mapColor(MapColor.SNOW).strength(1f, 3f).requiresCorrectToolForDrops());
	}
}