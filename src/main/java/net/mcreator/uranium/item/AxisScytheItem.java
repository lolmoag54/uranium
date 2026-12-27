package net.mcreator.uranium.item;

public class AxisScytheItem extends Item {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 15000, 62f, 0, 100, TagKey.create(Registries.ITEM, Identifier.parse("uranium:axis_scythe_repair_items")));

	public AxisScytheItem(Item.Properties properties) {
		super(properties.sword(TOOL_MATERIAL, 63f, -2.6f).rarity(Rarity.EPIC).fireResistant());
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.axis_scythe.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.axis_scythe.description_1"));
		componentConsumer.accept(Component.translatable("item.uranium.axis_scythe.description_2"));
	}
}