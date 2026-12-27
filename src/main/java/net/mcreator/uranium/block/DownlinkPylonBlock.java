package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class DownlinkPylonBlock extends Block implements EntityBlock {
	public DownlinkPylonBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.METAL).strength(3.5f, 12f).requiresCorrectToolForDrops());
	}

	@Override
	public MenuProvider getMenuProvider(BlockState state, Level worldIn, BlockPos pos) {
		BlockEntity tileEntity = worldIn.getBlockEntity(pos);
		return tileEntity instanceof MenuProvider menuProvider ? menuProvider : null;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new DownlinkPylonBlockEntity(pos, state);
	}

	@Override
	public boolean triggerEvent(BlockState state, Level world, BlockPos pos, int eventID, int eventParam) {
		super.triggerEvent(state, world, pos, eventID, eventParam);
		BlockEntity blockEntity = world.getBlockEntity(pos);
		return blockEntity != null && blockEntity.triggerEvent(eventID, eventParam);
	}

	public static class Item extends BlockItem {
		public Item(Item.Properties properties) {
			super(UraniumModBlocks.DOWNLINK_PYLON.get(), properties);
		}

		@Override
		public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
			super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
			componentConsumer.accept(Component.translatable("block.uranium.downlink_pylon.description_0"));
			componentConsumer.accept(Component.translatable("block.uranium.downlink_pylon.description_1"));
		}
	}
}