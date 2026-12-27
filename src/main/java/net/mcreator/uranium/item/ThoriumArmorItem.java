package net.mcreator.uranium.item;

import java.util.Map;

public abstract class ThoriumArmorItem extends Item {
	public static ArmorMaterial ARMOR_MATERIAL = new ArmorMaterial(111, Map.of(ArmorType.BOOTS, 9, ArmorType.LEGGINGS, 18, ArmorType.CHESTPLATE, 24, ArmorType.HELMET, 9, ArmorType.BODY, 24), 45,
			BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.EMPTY), 9f, 0.3f, TagKey.create(Registries.ITEM, Identifier.parse("uranium:thorium_armor_repair_items")),
			ResourceKey.create(EquipmentAssets.ROOT_ID, Identifier.parse("uranium:thorium_armor")));

	private ThoriumArmorItem(Item.Properties properties) {
		super(properties);
	}

	public static class Helmet extends ThoriumArmorItem {
		public Helmet(Item.Properties properties) {
			super(properties.humanoidArmor(ARMOR_MATERIAL, ArmorType.HELMET));
		}
	}

	public static class Chestplate extends ThoriumArmorItem {
		public Chestplate(Item.Properties properties) {
			super(properties.humanoidArmor(ARMOR_MATERIAL, ArmorType.CHESTPLATE));
		}
	}

	public static class Leggings extends ThoriumArmorItem {
		public Leggings(Item.Properties properties) {
			super(properties.humanoidArmor(ARMOR_MATERIAL, ArmorType.LEGGINGS));
		}
	}

	public static class Boots extends ThoriumArmorItem {
		public Boots(Item.Properties properties) {
			super(properties.humanoidArmor(ARMOR_MATERIAL, ArmorType.BOOTS));
		}
	}
}