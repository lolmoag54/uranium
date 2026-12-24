package net.mcreator.uranium.item;

import net.minecraft.world.item.Item;

/** Code personnalise verrouille : tout est dans Glock17Item, les reglages dans Gun. */
public class PoloniumRailgunItem extends Glock17Item {
	public PoloniumRailgunItem(Item.Properties properties) {
		super(properties, Gun.POLONIUM_RAILGUN);
	}
}
