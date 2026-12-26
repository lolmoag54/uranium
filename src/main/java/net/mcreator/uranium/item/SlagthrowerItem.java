package net.mcreator.uranium.item;

import net.minecraft.world.item.Item;

/** Code personnalise verrouille : tout est dans Glock17Item, les reglages dans Gun. */
public class SlagthrowerItem extends Glock17Item {
	public SlagthrowerItem(Item.Properties properties) {
		super(properties, Gun.SLAGTHROWER);
	}
}
