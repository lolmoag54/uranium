package net.mcreator.uranium.item;

public class RadiumHoeItem extends HoeItem {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 7400, 33f, 0, 55, TagKey.create(Registries.ITEM, Identifier.parse("uranium:radium_hoe_repair_items")));

	public RadiumHoeItem(Item.Properties properties) {
		super(TOOL_MATERIAL, 2f, 0f, properties);
	}
}