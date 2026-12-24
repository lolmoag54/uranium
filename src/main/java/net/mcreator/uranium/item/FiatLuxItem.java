package net.mcreator.uranium.item;

public class FiatLuxItem extends Item {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 9999, 18f, 0, 84, TagKey.create(Registries.ITEM, Identifier.parse("uranium:fiat_lux_repair_items")));

	public FiatLuxItem(Item.Properties properties) {
		super(properties.sword(TOOL_MATERIAL, 45f, -2.4f).rarity(Rarity.EPIC).fireResistant());
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.fiat_lux.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.fiat_lux.description_1"));
	}
}