package net.mcreator.uranium.item;

import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item;

public class SeraphFeatherItem extends Item {
	public SeraphFeatherItem(Item.Properties properties) {
		super(properties.rarity(Rarity.EPIC).stacksTo(1).fireResistant());
	}
}