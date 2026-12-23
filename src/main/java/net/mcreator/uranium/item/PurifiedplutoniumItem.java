package net.mcreator.uranium.item;

public class PurifiedplutoniumItem extends Item {
	public PurifiedplutoniumItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.purifiedplutonium.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.purifiedplutonium.description_1"));
	}
}