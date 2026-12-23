package net.mcreator.uranium.item;

public class UraniumdioxideItem extends Item {
	public UraniumdioxideItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.uraniumdioxide.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.uraniumdioxide.description_1"));
	}
}