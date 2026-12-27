package net.mcreator.uranium.item;

public class PlutoniumShovelItem extends ShovelItem {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 8900, 39f, 0, 65, TagKey.create(Registries.ITEM, Identifier.parse("uranium:plutonium_shovel_repair_items")));

	public PlutoniumShovelItem(Item.Properties properties) {
		super(TOOL_MATERIAL, 27.5f, -3f, properties);
	}
}