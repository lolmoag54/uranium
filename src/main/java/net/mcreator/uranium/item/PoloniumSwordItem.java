package net.mcreator.uranium.item;

import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;

public class PoloniumSwordItem extends Item {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 6000, 24f, 0, 40, TagKey.create(Registries.ITEM, Identifier.parse("uranium:polonium_sword_repair_items")));

	public PoloniumSwordItem(Item.Properties properties) {
		super(properties.sword(TOOL_MATERIAL, 10f, -2.4f));
	}
}