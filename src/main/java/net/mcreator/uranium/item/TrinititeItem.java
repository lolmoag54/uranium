package net.mcreator.uranium.item;

public class TrinititeItem extends Item {
	public TrinititeItem(Item.Properties properties) {
		super(properties.rarity(Rarity.UNCOMMON).fireResistant());
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.trinitite.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.trinitite.description_1"));
	}
}