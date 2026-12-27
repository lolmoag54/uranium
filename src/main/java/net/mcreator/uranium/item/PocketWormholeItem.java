package net.mcreator.uranium.item;

public class PocketWormholeItem extends Item {
	public PocketWormholeItem(Item.Properties properties) {
		super(properties.rarity(Rarity.EPIC).stacksTo(1).fireResistant());
	}

	@Override
	public boolean isFoil(ItemStack itemstack) {
		return true;
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.pocket_wormhole.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.pocket_wormhole.description_1"));
		componentConsumer.accept(Component.translatable("item.uranium.pocket_wormhole.description_2"));
	}
}