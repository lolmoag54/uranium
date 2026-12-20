package net.mcreator.uranium.item;

import net.minecraft.network.chat.Component;

public class SulfuricacidItem extends BucketItem {

	public SulfuricacidItem(Item.Properties properties) {
		super(UraniumModFluids.SULFURICACID.get(), properties.craftRemainder(Items.BUCKET).stacksTo(1)

		);
	}

}