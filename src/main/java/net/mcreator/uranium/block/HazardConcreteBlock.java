package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;

public class HazardConcreteBlock extends Block {
	public HazardConcreteBlock(BlockBehaviour.Properties properties) {
		super(properties.strength(3f, 9f));
	}
}