package net.mcreator.uranium.item;

public class BlackHoleItem extends Item {
	public BlackHoleItem(Item.Properties properties) {
		super(properties.rarity(Rarity.EPIC).stacksTo(16).fireResistant());
	}

	@Override
	public boolean isFoil(ItemStack itemstack) {
		return true;
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.black_hole.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.black_hole.description_1"));
	}
}