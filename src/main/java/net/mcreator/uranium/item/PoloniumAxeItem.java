package net.mcreator.uranium.item;

import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.AxeItem;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;

public class PoloniumAxeItem extends AxeItem {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2500, 10f, 0, 15, TagKey.create(Registries.ITEM, Identifier.parse("uranium:polonium_axe_repair_items")));

	public PoloniumAxeItem(Item.Properties properties) {
		super(TOOL_MATERIAL, 9f, -3f, properties);
	}
}