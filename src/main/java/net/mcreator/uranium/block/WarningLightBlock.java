package net.mcreator.uranium.block;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class WarningLightBlock extends Block {
	public WarningLightBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.GLASS).strength(0.8f).lightLevel(blockstate -> 13).postProcess((bs, br, bp) -> bp).emissiveRendering((bs, br, bp) -> true));
	}
}