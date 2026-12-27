package net.mcreator.uranium.item;

public class CoolantJellyItem extends Item {
	public CoolantJellyItem(Item.Properties properties) {
		super(properties.food((new FoodProperties.Builder()).nutrition(4).saturationModifier(0.3f).alwaysEdible().build(), Consumables.defaultFood().consumeSeconds(0F).build()).usingConvertsTo(Items.GLASS_BOTTLE));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.coolant_jelly.description_0"));
	}
}