package net.mcreator.uranium.item;

public class PoloniumSwordItem extends Item {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 6000, 24f, 0, 40, TagKey.create(Registries.ITEM, Identifier.parse("uranium:polonium_sword_repair_items")));

	public PoloniumSwordItem(Item.Properties properties) {
		super(properties.sword(TOOL_MATERIAL, 23f, -2.4f));
	}
}