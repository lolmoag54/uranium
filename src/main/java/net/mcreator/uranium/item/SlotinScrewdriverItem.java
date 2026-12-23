package net.mcreator.uranium.item;

public class SlotinScrewdriverItem extends Item {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 8192, 18f, 0, 84, TagKey.create(Registries.ITEM, Identifier.parse("uranium:slotin_screwdriver_repair_items")));

	public SlotinScrewdriverItem(Item.Properties properties) {
		super(properties.sword(TOOL_MATERIAL, 37f, -2.5f).rarity(Rarity.EPIC).fireResistant());
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.slotin_screwdriver.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.slotin_screwdriver.description_1"));
	}
}