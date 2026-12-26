package net.mcreator.uranium.item;

import net.minecraft.world.item.Item;

/** Code personnalise verrouille : tout est dans Glock17Item, les reglages dans Gun. */
public class PipeRifleItem extends Glock17Item {
	public PipeRifleItem(Item.Properties properties) {
		super(properties, Gun.PIPE_RIFLE);
	}
}
