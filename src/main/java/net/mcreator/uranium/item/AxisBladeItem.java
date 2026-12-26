package net.mcreator.uranium.item;

public class AxisBladeItem extends Item {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 13200, 58f, 0, 95, TagKey.create(Registries.ITEM, Identifier.parse("uranium:axis_blade_repair_items")));

	public AxisBladeItem(Item.Properties properties) {
		super(properties.sword(TOOL_MATERIAL, 51f, -2.4f).rarity(Rarity.EPIC).fireResistant());
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.axis_blade.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.axis_blade.description_1"));
	}
}