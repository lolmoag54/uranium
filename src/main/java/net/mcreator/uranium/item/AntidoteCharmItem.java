package net.mcreator.uranium.item;

public class AntidoteCharmItem extends Item {
	public AntidoteCharmItem(Item.Properties properties) {
		super(properties.rarity(Rarity.EPIC).stacksTo(1).fireResistant());
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.antidote_charm.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.antidote_charm.description_1"));
	}
}