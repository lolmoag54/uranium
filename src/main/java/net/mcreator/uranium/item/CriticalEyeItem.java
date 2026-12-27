package net.mcreator.uranium.item;

public class CriticalEyeItem extends Item {
	public CriticalEyeItem(Item.Properties properties) {
		super(properties.rarity(Rarity.RARE).stacksTo(1).fireResistant());
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.critical_eye.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.critical_eye.description_1"));
	}
}