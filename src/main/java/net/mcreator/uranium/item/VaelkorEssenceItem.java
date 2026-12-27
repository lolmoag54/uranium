package net.mcreator.uranium.item;

public class VaelkorEssenceItem extends Item {
	public VaelkorEssenceItem(Item.Properties properties) {
		super(properties.rarity(Rarity.EPIC).stacksTo(16).fireResistant());
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.vaelkor_essence.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.vaelkor_essence.description_1"));
	}
}