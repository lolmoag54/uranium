package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class TrinititeBlock extends Block {
	public TrinititeBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.GLASS).strength(1f).lightLevel(blockstate -> 4));
	}
}