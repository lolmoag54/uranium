package net.mcreator.uranium.item;

import net.minecraft.world.item.Item;

/** Code personnalise verrouille : tout est dans Glock17Item, les reglages dans Gun. */
public class FalloutCarbineItem extends Glock17Item {
	public FalloutCarbineItem(Item.Properties properties) {
		super(properties, Gun.FALLOUT_CARBINE);
	}
}
