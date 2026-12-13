package net.mcreator.uranium.item;

public class OverflowCardItem extends Item {
	public OverflowCardItem(Item.Properties properties) {
		super(properties.stacksTo(16));
	}
}