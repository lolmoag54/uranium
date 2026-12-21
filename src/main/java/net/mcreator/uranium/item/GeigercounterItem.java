package net.mcreator.uranium.item;

public class GeigercounterItem extends Item {
	public GeigercounterItem(Item.Properties properties) {
		super(properties.stacksTo(1));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.geigercounter.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.geigercounter.description_1"));
	}
}