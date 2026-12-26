package net.mcreator.uranium.item;

import net.minecraft.world.item.Item;

/** Code personnalise verrouille : tout est dans Glock17Item, les reglages dans Gun. */
public class TwinRodItem extends Glock17Item {
	public TwinRodItem(Item.Properties properties) {
		super(properties, Gun.TWIN_ROD);
	}
}
