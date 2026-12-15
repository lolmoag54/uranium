package net.mcreator.uranium.item;

public class PoloniumPickaxeItem extends Item {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2500, 10f, 0, 15, TagKey.create(Registries.ITEM, Identifier.parse("uranium:polonium_pickaxe_repair_items")));

	public PoloniumPickaxeItem(Item.Properties properties) {
		super(properties.pickaxe(TOOL_MATERIAL, 5f, -2.8f));
	}
}