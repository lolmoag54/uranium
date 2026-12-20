package net.mcreator.uranium.item;

public class PoloniumHoeItem extends HoeItem {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2500, 10f, 0, 15, TagKey.create(Registries.ITEM, Identifier.parse("uranium:polonium_hoe_repair_items")));

	public PoloniumHoeItem(Item.Properties properties) {
		super(TOOL_MATERIAL, 0f, 0f, properties);
	}
}