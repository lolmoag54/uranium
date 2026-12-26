package net.mcreator.uranium.item;

import net.minecraft.world.item.Item;

/** Code personnalise verrouille : tout est dans Glock17Item, les reglages dans Gun. */
public class LeadSlingerItem extends Glock17Item {
	public LeadSlingerItem(Item.Properties properties) {
		super(properties, Gun.LEAD_SLINGER);
	}
}
