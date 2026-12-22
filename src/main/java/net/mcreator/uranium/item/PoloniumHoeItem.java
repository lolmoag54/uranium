package net.mcreator.uranium.item;

import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.HoeItem;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;

public class PoloniumHoeItem extends HoeItem {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 3000, 12f, 0, 18, TagKey.create(Registries.ITEM, Identifier.parse("uranium:polonium_hoe_repair_items")));

	public PoloniumHoeItem(Item.Properties properties) {
		super(TOOL_MATERIAL, 0.5f, 0f, properties);
	}
}