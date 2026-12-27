package net.mcreator.uranium.item;

public class RadiumAxeItem extends AxeItem {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 7400, 33f, 0, 55, TagKey.create(Registries.ITEM, Identifier.parse("uranium:radium_axe_repair_items")));

	public RadiumAxeItem(Item.Properties properties) {
		super(TOOL_MATERIAL, 35f, -3f, properties);
	}
}