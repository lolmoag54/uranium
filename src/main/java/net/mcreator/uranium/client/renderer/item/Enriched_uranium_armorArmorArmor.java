package net.mcreator.uranium.client.renderer.item;

import net.minecraft.client.model.Model;

@EventBusSubscriber(Dist.CLIENT)
public class Enriched_uranium_armorArmorArmor {

	@SubscribeEvent
	public static void registerItemExtensions(RegisterClientExtensionsEvent event) {
		event.registerItem(new IClientItemExtensions() {
			private final Identifier armorTexture = Identifier.parse("uranium:textures/models/armor/enriched_uranium_armor_layer_1.png");

			@Override
			public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type, EquipmentClientInfo.Layer layer, Identifier original) {
				return armorTexture;
			}
		}, UraniumModItems.ENRICHED_URANIUM_ARMOR_ARMOR_HELMET.get());

		event.registerItem(new IClientItemExtensions() {
			private final Identifier armorTexture = Identifier.parse("uranium:textures/models/armor/enriched_uranium_armor_layer_1.png");

			@Override
			public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type, EquipmentClientInfo.Layer layer, Identifier original) {
				return armorTexture;
			}
		}, UraniumModItems.ENRICHED_URANIUM_ARMOR_ARMOR_CHESTPLATE.get());

		event.registerItem(new IClientItemExtensions() {
			private final Identifier armorTexture = Identifier.parse("uranium:textures/models/armor/enriched_uranium_armor_layer_2.png");

			@Override
			public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type, EquipmentClientInfo.Layer layer, Identifier original) {
				return armorTexture;
			}
		}, UraniumModItems.ENRICHED_URANIUM_ARMOR_ARMOR_LEGGINGS.get());

		event.registerItem(new IClientItemExtensions() {
			private final Identifier armorTexture = Identifier.parse("uranium:textures/models/armor/enriched_uranium_armor_layer_1.png");

			@Override
			public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type, EquipmentClientInfo.Layer layer, Identifier original) {
				return armorTexture;
			}
		}, UraniumModItems.ENRICHED_URANIUM_ARMOR_ARMOR_BOOTS.get());
	}

}