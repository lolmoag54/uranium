package net.mcreator.uranium.item;

public class VitrifiedLensItem extends Item {
	public VitrifiedLensItem(Item.Properties properties) {
		super(properties.rarity(Rarity.UNCOMMON));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.vitrified_lens.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.vitrified_lens.description_1"));
	}
}