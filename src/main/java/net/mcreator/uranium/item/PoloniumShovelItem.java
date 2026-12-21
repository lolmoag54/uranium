package net.mcreator.uranium.item;

public class PoloniumShovelItem extends ShovelItem {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2500, 10f, 0, 15, TagKey.create(Registries.ITEM, Identifier.parse("uranium:polonium_shovel_repair_items")));

	public PoloniumShovelItem(Item.Properties properties) {
		super(TOOL_MATERIAL, 5.5f, -3f, properties);
	}
}