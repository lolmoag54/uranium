package net.mcreator.uranium.item;

import net.minecraft.world.item.Item;

/** Code personnalise verrouille : tout est dans Glock17Item, les reglages dans Gun. */
public class PrismRifleItem extends Glock17Item {
	public PrismRifleItem(Item.Properties properties) {
		super(properties, Gun.PRISM_RIFLE);
	}
}
