package net.mcreator.uranium.item;

public class CrucibleHeartItem extends Item {
	public CrucibleHeartItem(Item.Properties properties) {
		super(properties.rarity(Rarity.UNCOMMON).fireResistant());
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.crucible_heart.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.crucible_heart.description_1"));
	}
}