package net.mcreator.uranium.item;

public class FieldRationItem extends Item {
	public FieldRationItem(Item.Properties properties) {
		super(properties.food((new FoodProperties.Builder()).nutrition(8).saturationModifier(0.7f).build(), Consumables.defaultFood().consumeSeconds(0F).build()).usingConvertsTo(Items.IRON_NUGGET));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.field_ration.description_0"));
	}
}