package net.mcreator.uranium.item;

public class MeltdownSigilItem extends Item {
	public MeltdownSigilItem(Item.Properties properties) {
		super(properties.rarity(Rarity.RARE).stacksTo(16).fireResistant());
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.meltdown_sigil.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.meltdown_sigil.description_1"));
	}
}