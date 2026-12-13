package net.mcreator.uranium.item;

public class TbpsolventItem extends Item {
	public TbpsolventItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.tbpsolvent.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.tbpsolvent.description_1"));
	}
}