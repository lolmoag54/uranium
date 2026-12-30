package net.mcreator.uranium.item;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BucketItem;

import net.mcreator.uranium.init.UraniumModFluids;

public class CrudeOilItem extends BucketItem {
	public CrudeOilItem(Item.Properties properties) {
		super(UraniumModFluids.CRUDE_OIL.get(), properties.craftRemainder(Items.BUCKET).stacksTo(1)

		);
	}
}