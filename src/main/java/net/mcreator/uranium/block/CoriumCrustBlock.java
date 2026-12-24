package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class CoriumCrustBlock extends Block {
	public CoriumCrustBlock(BlockBehaviour.Properties properties) {
		super(properties.strength(2.5f, 7.5f).lightLevel(blockstate -> 9).postProcess((bs, br, bp) -> bp).emissiveRendering((bs, br, bp) -> true));
	}
}