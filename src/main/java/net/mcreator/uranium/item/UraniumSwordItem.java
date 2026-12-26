package net.mcreator.uranium.item;

import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;

public class UraniumSwordItem extends Item {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 6700, 30f, 0, 50, TagKey.create(Registries.ITEM, Identifier.parse("uranium:uranium_sword_repair_items")));

	public UraniumSwordItem(Item.Properties properties) {
		super(properties.sword(TOOL_MATERIAL, 26f, -2.4f));
	}
}