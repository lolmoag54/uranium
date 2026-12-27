package net.mcreator.uranium.item;

public class IsotopeTankItem extends Item {
	public IsotopeTankItem(Item.Properties properties) {
		super(properties.rarity(Rarity.RARE).stacksTo(1));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.isotope_tank.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.isotope_tank.description_1"));
		componentConsumer.accept(Component.translatable("item.uranium.isotope_tank.description_2"));
	}
}