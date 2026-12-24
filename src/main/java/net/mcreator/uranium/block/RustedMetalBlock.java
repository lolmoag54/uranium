package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class RustedMetalBlock extends Block {
	public RustedMetalBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.METAL).strength(3f, 9f));
	}
}