package net.mcreator.uranium.item;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;

public class IrradiatedtargetItem extends Item {
	public IrradiatedtargetItem(Item.Properties properties) {
		super(properties.stacksTo(16));
	}

	@Override
	public boolean isFoil(ItemStack itemstack) {
		return true;
	}
}