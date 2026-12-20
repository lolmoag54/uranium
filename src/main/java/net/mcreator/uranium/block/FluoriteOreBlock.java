package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class FluoriteOreBlock extends Block {
	public FluoriteOreBlock(BlockBehaviour.Properties properties) {
		super(properties.strength(1f, 10f));
	}
}