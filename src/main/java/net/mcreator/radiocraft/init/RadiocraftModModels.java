/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.radiocraft.init;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.mcreator.radiocraft.client.model.Modelpoisson_chat;
import net.mcreator.radiocraft.client.model.Modeleolienne;
import net.mcreator.radiocraft.client.model.Modelcerf_cristallin;
import net.mcreator.radiocraft.client.model.ModelLienThoriumUranium;

@EventBusSubscriber(Dist.CLIENT)
public class RadiocraftModModels {
	@SubscribeEvent
	public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(Modelcerf_cristallin.LAYER_LOCATION, Modelcerf_cristallin::createBodyLayer);
		event.registerLayerDefinition(Modelpoisson_chat.LAYER_LOCATION, Modelpoisson_chat::createBodyLayer);
		event.registerLayerDefinition(Modeleolienne.LAYER_LOCATION, Modeleolienne::createBodyLayer);
		event.registerLayerDefinition(ModelLienThoriumUranium.LAYER_LOCATION, ModelLienThoriumUranium::createBodyLayer);
	}
}