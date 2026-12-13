package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class ReinforcedconcreteBlock extends Block {
	public ReinforcedconcreteBlock(BlockBehaviour.Properties properties) {
		super(properties.strength(4f, 10f).instrument(NoteBlockInstrument.BASEDRUM));
	}
}