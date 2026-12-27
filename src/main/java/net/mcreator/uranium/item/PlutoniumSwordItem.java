package net.mcreator.uranium.item;

public class PlutoniumSwordItem extends Item {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 8900, 39f, 0, 65, TagKey.create(Registries.ITEM, Identifier.parse("uranium:plutonium_sword_repair_items")));

	public PlutoniumSwordItem(Item.Properties properties) {
		super(properties.sword(TOOL_MATERIAL, 34f, -2.4f));
	}
}