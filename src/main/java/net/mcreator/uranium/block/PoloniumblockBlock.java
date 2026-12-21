package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class PoloniumblockBlock extends Block {
	public PoloniumblockBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.METAL).strength(5f, 6f).lightLevel(blockstate -> 4).requiresCorrectToolForDrops());
	}
}