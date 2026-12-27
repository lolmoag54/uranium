package net.mcreator.uranium.item;

import java.util.Map;

public abstract class PoloniumArmorItem extends Item {
	public static ArmorMaterial ARMOR_MATERIAL = new ArmorMaterial(148, Map.of(ArmorType.BOOTS, 12, ArmorType.LEGGINGS, 24, ArmorType.CHESTPLATE, 32, ArmorType.HELMET, 12, ArmorType.BODY, 32), 60,
			BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.EMPTY), 12f, 0.4f, TagKey.create(Registries.ITEM, Identifier.parse("uranium:polonium_armor_repair_items")),
			ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.parse("uranium:polonium_armor")));

	private PoloniumArmorItem(Item.Properties properties) {
		super(properties);
	}

	public static class Helmet extends PoloniumArmorItem {
		public Helmet(Item.Properties properties) {
			super(properties.humanoidArmor(ARMOR_MATERIAL, ArmorType.HELMET));
		}
	}

	public static class Chestplate extends PoloniumArmorItem {
		public Chestplate(Item.Properties properties) {
			super(properties.humanoidArmor(ARMOR_MATERIAL, ArmorType.CHESTPLATE));
		}
	}

	public static class Leggings extends PoloniumArmorItem {
		public Leggings(Item.Properties properties) {
			super(properties.humanoidArmor(ARMOR_MATERIAL, ArmorType.LEGGINGS));
		}
	}

	public static class Boots extends PoloniumArmorItem {
		public Boots(Item.Properties properties) {
			super(properties.humanoidArmor(ARMOR_MATERIAL, ArmorType.BOOTS));
		}
	}
}