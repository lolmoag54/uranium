package net.mcreator.uranium.item;

import net.minecraft.world.item.Item;

/** Code personnalise verrouille : tout est dans Glock17Item, les reglages dans Gun. */
public class IsotopePistolItem extends Glock17Item {
	public IsotopePistolItem(Item.Properties properties) {
		super(properties, Gun.ISOTOPE_PISTOL);
	}
}
