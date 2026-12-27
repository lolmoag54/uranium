package net.mcreator.uranium.item;

import java.util.Map;

public abstract class RadiumArmorItem extends Item {
	public static ArmorMaterial ARMOR_MATERIAL = new ArmorMaterial(133, Map.of(ArmorType.BOOTS, 11, ArmorType.LEGGINGS, 22, ArmorType.CHESTPLATE, 29, ArmorType.HELMET, 11, ArmorType.BODY, 29), 55,
			BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.EMPTY), 11f, 0.36f, TagKey.create(Registries.ITEM, Identifier.parse("uranium:radium_armor_repair_items")),
			ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.parse("uranium:radium_armor")));

	private RadiumArmorItem(Item.Properties properties) {
		super(properties);
	}

	public static class Helmet extends RadiumArmorItem {
		public Helmet(Item.Properties properties) {
			super(properties.humanoidArmor(ARMOR_MATERIAL, ArmorType.HELMET));
		}
	}

	public static class Chestplate extends RadiumArmorItem {
		public Chestplate(Item.Properties properties) {
			super(properties.humanoidArmor(ARMOR_MATERIAL, ArmorType.CHESTPLATE));
		}
	}

	public static class Leggings extends RadiumArmorItem {
		public Leggings(Item.Properties properties) {
			super(properties.humanoidArmor(ARMOR_MATERIAL, ArmorType.LEGGINGS));
		}
	}

	public static class Boots extends RadiumArmorItem {
		public Boots(Item.Properties properties) {
			super(properties.humanoidArmor(ARMOR_MATERIAL, ArmorType.BOOTS));
		}
	}
}