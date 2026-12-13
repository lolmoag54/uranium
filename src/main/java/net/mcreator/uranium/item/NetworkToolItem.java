package net.mcreator.uranium.item;

import net.minecraft.world.item.Item;

public class NetworkToolItem extends Item {
	public NetworkToolItem(Item.Properties properties) {
		super(properties.stacksTo(1));
	}
}