package net.mcreator.uranium.item;

public class PoloniumShovelItem extends ShovelItem {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 6000, 24f, 0, 40, TagKey.create(Registries.ITEM, Identifier.parse("uranium:polonium_shovel_repair_items")));

	public PoloniumShovelItem(Item.Properties properties) {
		super(TOOL_MATERIAL, 18.5f, -3f, properties);
	}
}