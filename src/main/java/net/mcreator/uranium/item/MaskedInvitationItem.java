package net.mcreator.uranium.item;

public class MaskedInvitationItem extends Item {
	public MaskedInvitationItem(Item.Properties properties) {
		super(properties.rarity(Rarity.RARE).stacksTo(16).fireResistant());
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.masked_invitation.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.masked_invitation.description_1"));
	}
}