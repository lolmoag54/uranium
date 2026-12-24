package net.mcreator.uranium.item;

import net.minecraft.world.item.Item;

/** Code personnalise verrouille : tout est dans Glock17Item, les reglages dans Gun. */
public class NeutronSmgItem extends Glock17Item {
	public NeutronSmgItem(Item.Properties properties) {
		super(properties, Gun.NEUTRON_SMG);
	}
}
