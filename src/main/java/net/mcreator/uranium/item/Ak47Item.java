package net.mcreator.uranium.item;

import net.minecraft.world.item.Item;

/** Code personnalise verrouille : tout est dans Glock17Item, les reglages dans Gun. */
public class Ak47Item extends Glock17Item {
	public Ak47Item(Item.Properties properties) {
		super(properties, Gun.AK47);
	}
}
