package net.mcreator.uranium.item;

public class CoriumChiliItem extends Item {
	public CoriumChiliItem(Item.Properties properties) {
		super(properties.food((new FoodProperties.Builder()).nutrition(8).saturationModifier(0.5f).build(), Consumables.defaultFood().consumeSeconds(0F).build()).usingConvertsTo(Items.BOWL));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.corium_chili.description_0"));
	}
}