package net.mcreator.uranium.item;

public class UraniumHoeItem extends HoeItem {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 6700, 30f, 0, 50, TagKey.create(Registries.ITEM, Identifier.parse("uranium:uranium_hoe_repair_items")));

	public UraniumHoeItem(Item.Properties properties) {
		super(TOOL_MATERIAL, 2f, 0f, properties);
	}
}