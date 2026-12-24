package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class WeatheredConcreteBlock extends Block {
	public WeatheredConcreteBlock(BlockBehaviour.Properties properties) {
		super(properties.strength(3f, 9f));
	}
}