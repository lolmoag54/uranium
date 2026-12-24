package net.mcreator.uranium.item;

public class VesperNeedleItem extends Item {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 6000, 24f, 0, 40, TagKey.create(Registries.ITEM, Identifier.parse("uranium:vesper_needle_repair_items")));

	public VesperNeedleItem(Item.Properties properties) {
		super(properties.sword(TOOL_MATERIAL, 19f, -1.8f).rarity(Rarity.EPIC).fireResistant());
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.vesper_needle.description_0"));
	}
}