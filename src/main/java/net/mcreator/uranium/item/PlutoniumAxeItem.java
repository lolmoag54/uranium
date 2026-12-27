package net.mcreator.uranium.item;

public class PlutoniumAxeItem extends AxeItem {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 8900, 39f, 0, 65, TagKey.create(Registries.ITEM, Identifier.parse("uranium:plutonium_axe_repair_items")));

	public PlutoniumAxeItem(Item.Properties properties) {
		super(TOOL_MATERIAL, 43f, -3f, properties);
	}
}