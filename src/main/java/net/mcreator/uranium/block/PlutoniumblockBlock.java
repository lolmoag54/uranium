package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Block;

public class PlutoniumblockBlock extends Block {
	public PlutoniumblockBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.METAL).strength(5f, 6f).lightLevel(blockstate -> 4).requiresCorrectToolForDrops());
	}
}