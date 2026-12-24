/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.uranium.init;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.mcreator.uranium.client.renderer.*;

@EventBusSubscriber(Dist.CLIENT)
public class UraniumModEntityRenderers {
	@SubscribeEvent
	public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(UraniumModEntities.POISSONCHATTE.get(), PoissonchatteRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.CRYSTALSTAG.get(), CrystalstagRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.THORIUMBOSS.get(), ThoriumbossRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.VAELKOR.get(), VaelkorRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.DEMON_CORE.get(), DemonCoreRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.ORLOGAR.get(), OrlogarRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.URIEL.get(), UrielRenderer::new);
	}
}