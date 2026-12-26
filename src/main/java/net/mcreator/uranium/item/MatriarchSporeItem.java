package net.mcreator.uranium.item;

public class MatriarchSporeItem extends Item {
	public MatriarchSporeItem(Item.Properties properties) {
		super(properties.rarity(Rarity.UNCOMMON));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.matriarch_spore.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.matriarch_spore.description_1"));
	}
}