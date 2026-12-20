package net.mcreator.uranium.item;

public class PoloniumingotItem extends Item {
	public PoloniumingotItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public boolean isFoil(ItemStack itemstack) {
		return true;
	}
}