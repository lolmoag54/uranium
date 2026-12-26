package net.mcreator.uranium.item;

public class HorizonKeyItem extends Item {
	public HorizonKeyItem(Item.Properties properties) {
		super(properties.rarity(Rarity.RARE).stacksTo(1).fireResistant());
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.horizon_key.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.horizon_key.description_1"));
		componentConsumer.accept(Component.translatable("item.uranium.horizon_key.description_2"));
	}
}