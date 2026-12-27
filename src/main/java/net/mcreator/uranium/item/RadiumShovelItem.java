package net.mcreator.uranium.item;

public class RadiumShovelItem extends ShovelItem {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 7400, 33f, 0, 55, TagKey.create(Registries.ITEM, Identifier.parse("uranium:radium_shovel_repair_items")));

	public RadiumShovelItem(Item.Properties properties) {
		super(TOOL_MATERIAL, 22.5f, -3f, properties);
	}
}