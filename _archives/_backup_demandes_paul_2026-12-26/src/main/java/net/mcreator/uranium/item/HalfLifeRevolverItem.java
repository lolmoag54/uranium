package net.mcreator.uranium.item;

import net.minecraft.world.item.Item;

/** Code personnalise verrouille : tout est dans Glock17Item, les reglages dans Gun. */
public class HalfLifeRevolverItem extends Glock17Item {
	public HalfLifeRevolverItem(Item.Properties properties) {
		super(properties, Gun.HALF_LIFE_REVOLVER);
	}
}
