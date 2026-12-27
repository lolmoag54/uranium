package net.mcreator.uranium.item;

public class RadiumSwordItem extends Item {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 7400, 33f, 0, 55, TagKey.create(Registries.ITEM, Identifier.parse("uranium:radium_sword_repair_items")));

	public RadiumSwordItem(Item.Properties properties) {
		super(properties.sword(TOOL_MATERIAL, 28f, -2.4f));
	}
}