package net.mcreator.radiocraft.item;

import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BucketItem;

import net.mcreator.radiocraft.init.RadiocraftModFluids;

public class SulfuricacidItem extends BucketItem {
	public SulfuricacidItem(Item.Properties properties) {
		super(RadiocraftModFluids.SULFURICACID.get(), properties.craftRemainder(Items.BUCKET).stacksTo(1)

		);
	}
}