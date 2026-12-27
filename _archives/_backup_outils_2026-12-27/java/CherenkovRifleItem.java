package net.mcreator.uranium.item;

import net.minecraft.world.item.Item;

/** Code personnalise verrouille : tout est dans Glock17Item, les reglages dans Gun. */
public class CherenkovRifleItem extends Glock17Item {
	public CherenkovRifleItem(Item.Properties properties) {
		super(properties, Gun.CHERENKOV_RIFLE);
	}
}
