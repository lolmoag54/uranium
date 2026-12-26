package net.mcreator.uranium.item;

import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.tags.TagKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;

public class RadiumSwordItem extends Item {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 5000, 21f, 0, 35, TagKey.create(Registries.ITEM, Identifier.parse("uranium:radium_sword_repair_items")));

	public RadiumSwordItem(Item.Properties properties) {
		super(properties.sword(TOOL_MATERIAL, 9f, -2.4f));
	}
}