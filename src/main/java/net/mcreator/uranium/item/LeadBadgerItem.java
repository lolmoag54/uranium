package net.mcreator.uranium.item;

public class LeadBadgerItem extends Item {
	public LeadBadgerItem(Item.Properties properties) {
		super(properties.rarity(Rarity.RARE).stacksTo(1));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.lead_badger.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.lead_badger.description_1"));
		componentConsumer.accept(Component.translatable("item.uranium.lead_badger.description_2"));
	}
}