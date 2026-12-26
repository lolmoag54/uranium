package net.mcreator.uranium.item;

import net.minecraft.world.item.Item;

/** Code personnalise verrouille : tout est dans Glock17Item, les reglages dans Gun. */
public class CycloneLmgItem extends Glock17Item {
	public CycloneLmgItem(Item.Properties properties) {
		super(properties, Gun.CYCLONE_LMG);
	}
}
