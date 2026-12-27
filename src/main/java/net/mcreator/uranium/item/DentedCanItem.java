package net.mcreator.uranium.item;

public class DentedCanItem extends Item {
	public DentedCanItem(Item.Properties properties) {
		super(properties.food((new FoodProperties.Builder()).nutrition(5).saturationModifier(0.3f).build(), Consumables.defaultFood().consumeSeconds(0F).build()).usingConvertsTo(Items.IRON_NUGGET));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.dented_can.description_0"));
	}
}