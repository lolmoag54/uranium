package net.mcreator.uranium.item;

public class UraniumShovelItem extends ShovelItem {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 6700, 30f, 0, 50, TagKey.create(Registries.ITEM, Identifier.parse("uranium:uranium_shovel_repair_items")));

	public UraniumShovelItem(Item.Properties properties) {
		super(TOOL_MATERIAL, 20.5f, -3f, properties);
	}
}