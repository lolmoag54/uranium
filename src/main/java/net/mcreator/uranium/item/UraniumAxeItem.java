package net.mcreator.uranium.item;

public class UraniumAxeItem extends AxeItem {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 6700, 30f, 0, 50, TagKey.create(Registries.ITEM, Identifier.parse("uranium:uranium_axe_repair_items")));

	public UraniumAxeItem(Item.Properties properties) {
		super(TOOL_MATERIAL, 32f, -3f, properties);
	}
}