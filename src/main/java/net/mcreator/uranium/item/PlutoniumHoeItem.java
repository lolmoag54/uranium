package net.mcreator.uranium.item;

public class PlutoniumHoeItem extends HoeItem {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 8900, 39f, 0, 65, TagKey.create(Registries.ITEM, Identifier.parse("uranium:plutonium_hoe_repair_items")));

	public PlutoniumHoeItem(Item.Properties properties) {
		super(TOOL_MATERIAL, 2f, 0f, properties);
	}
}