package net.mcreator.uranium.block;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class YellowcakeDustBlockBlock extends Block {
	public YellowcakeDustBlockBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.SAND).strength(0.5f));
	}
}