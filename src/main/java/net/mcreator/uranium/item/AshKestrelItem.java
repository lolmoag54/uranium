package net.mcreator.uranium.item;

public class AshKestrelItem extends Item {
	public AshKestrelItem(Item.Properties properties) {
		super(properties.rarity(Rarity.RARE).stacksTo(1));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.ash_kestrel.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.ash_kestrel.description_1"));
		componentConsumer.accept(Component.translatable("item.uranium.ash_kestrel.description_2"));
	}
}