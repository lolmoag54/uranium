package net.mcreator.uranium.item;

public class WardenRotorItem extends Item {
	public WardenRotorItem(Item.Properties properties) {
		super(properties.rarity(Rarity.UNCOMMON));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.warden_rotor.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.warden_rotor.description_1"));
	}
}