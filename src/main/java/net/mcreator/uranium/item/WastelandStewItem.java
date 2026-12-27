package net.mcreator.uranium.item;

public class WastelandStewItem extends Item {
	public WastelandStewItem(Item.Properties properties) {
		super(properties.food((new FoodProperties.Builder()).nutrition(10).saturationModifier(0.8f).build(), Consumables.defaultFood().consumeSeconds(0F).build()).usingConvertsTo(Items.BOWL));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.wasteland_stew.description_0"));
	}
}