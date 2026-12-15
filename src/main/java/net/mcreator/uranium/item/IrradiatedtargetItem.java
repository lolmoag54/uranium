package net.mcreator.uranium.item;

public class IrradiatedtargetItem extends Item {
	public IrradiatedtargetItem(Item.Properties properties) {
		super(properties.stacksTo(16));
	}

	@Override
	public boolean isFoil(ItemStack itemstack) {
		return true;
	}
}