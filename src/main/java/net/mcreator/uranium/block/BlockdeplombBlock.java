package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class BlockdeplombBlock extends Block {
	public BlockdeplombBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.METAL).strength(1f, 10f));
	}
}