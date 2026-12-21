package net.mcreator.uranium.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;

public class PoloniumingotItem extends Item {
	public PoloniumingotItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public boolean isFoil(ItemStack itemstack) {
		return true;
	}
}