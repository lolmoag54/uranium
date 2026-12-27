package net.mcreator.uranium.item;

public class RadiumPickaxeItem extends Item {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 7400, 33f, 0, 55, TagKey.create(Registries.ITEM, Identifier.parse("uranium:radium_pickaxe_repair_items")));

	public RadiumPickaxeItem(Item.Properties properties) {
		super(properties.pickaxe(TOOL_MATERIAL, 20.5f, -2.8f));
	}
}