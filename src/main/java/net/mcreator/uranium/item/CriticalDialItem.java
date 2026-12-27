package net.mcreator.uranium.item;

import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item;

public class CriticalDialItem extends Item {
	public CriticalDialItem(Item.Properties properties) {
		super(properties.rarity(Rarity.EPIC).stacksTo(1).fireResistant());
	}
}