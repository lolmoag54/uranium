package net.mcreator.uranium.item;

public class DiscYlemItem extends Item {
	public DiscYlemItem(Item.Properties properties) {
		super(properties.rarity(Rarity.RARE).stacksTo(1).fireResistant().jukeboxPlayable(ResourceKey.create(Registries.JUKEBOX_SONG, Identifier.fromNamespaceAndPath(UraniumMod.MODID, "disc_ylem"))));
	}
}