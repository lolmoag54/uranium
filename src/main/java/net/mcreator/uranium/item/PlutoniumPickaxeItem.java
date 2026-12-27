package net.mcreator.uranium.item;

public class PlutoniumPickaxeItem extends Item {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 8900, 39f, 0, 65, TagKey.create(Registries.ITEM, Identifier.parse("uranium:plutonium_pickaxe_repair_items")));

	public PlutoniumPickaxeItem(Item.Properties properties) {
		super(properties.pickaxe(TOOL_MATERIAL, 25.5f, -2.8f));
	}
}