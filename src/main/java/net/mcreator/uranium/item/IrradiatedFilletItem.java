package net.mcreator.uranium.item;

public class IrradiatedFilletItem extends Item {
	public IrradiatedFilletItem(Item.Properties properties) {
		super(properties.food((new FoodProperties.Builder()).nutrition(3).saturationModifier(0.2f).build(), Consumables.defaultFood().consumeSeconds(0F).build()));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.irradiated_fillet.description_0"));
	}
}