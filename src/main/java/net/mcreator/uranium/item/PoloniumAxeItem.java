package net.mcreator.uranium.item;

public class PoloniumAxeItem extends AxeItem {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 8100, 36f, 0, 60, TagKey.create(Registries.ITEM, Identifier.parse("uranium:polonium_axe_repair_items")));

	public PoloniumAxeItem(Item.Properties properties) {
		super(TOOL_MATERIAL, 39f, -3f, properties);
	}
}