package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class CriticalAssemblyBlock extends Block {
	private static final VoxelShape SHAPE = box(1, 0, 1, 15, 16, 15);

	public CriticalAssemblyBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.METAL).strength(4f, 1200f).lightLevel(blockstate -> 9).noOcclusion().isRedstoneConductor((bs, br, bp) -> false));
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	public static class Item extends BlockItem {
		public Item(Item.Properties properties) {
			super(UraniumModBlocks.CRITICAL_ASSEMBLY.get(), properties);
		}

		@Override
		public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
			super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
			componentConsumer.accept(Component.translatable("block.uranium.critical_assembly.description_0"));
			componentConsumer.accept(Component.translatable("block.uranium.critical_assembly.description_1"));
		}
	}
}