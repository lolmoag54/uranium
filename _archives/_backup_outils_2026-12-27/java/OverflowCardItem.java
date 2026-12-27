package net.mcreator.uranium.item;

import net.minecraft.world.item.Item;

public class OverflowCardItem extends Item {
	public OverflowCardItem(Item.Properties properties) {
		super(properties.stacksTo(16));
	}
}