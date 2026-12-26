package net.mcreator.uranium.item;

import net.minecraft.world.item.Item;

/** Code personnalise verrouille : tout est dans Glock17Item, les reglages dans Gun. */
public class BlightLauncherItem extends Glock17Item {
	public BlightLauncherItem(Item.Properties properties) {
		super(properties, Gun.BLIGHT_LAUNCHER);
	}
}
