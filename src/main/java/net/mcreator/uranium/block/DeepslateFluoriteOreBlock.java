package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class DeepslateFluoriteOreBlock extends Block {
	public DeepslateFluoriteOreBlock(BlockBehaviour.Properties properties) {
		super(properties.strength(1f, 10f));
	}
}