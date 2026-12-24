package net.mcreator.uranium.block;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class VioletMushroomCapBlock extends Block {
	public VioletMushroomCapBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.WOOD).strength(0.4f, 0.5f).lightLevel(blockstate -> 11).postProcess((bs, br, bp) -> bp).emissiveRendering((bs, br, bp) -> true));
	}
}