package net.mcreator.uranium.item;

public class GrilledGlowfinItem extends Item {
	public GrilledGlowfinItem(Item.Properties properties) {
		super(properties.food((new FoodProperties.Builder()).nutrition(6).saturationModifier(0.8f).build(), Consumables.defaultFood().consumeSeconds(0F).build()));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.grilled_glowfin.description_0"));
	}
}