package net.mcreator.uranium.item;

public class WindingKeyItem extends Item {
	public WindingKeyItem(Item.Properties properties) {
		super(properties.rarity(Rarity.RARE).stacksTo(16).fireResistant());
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.winding_key.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.winding_key.description_1"));
	}
}