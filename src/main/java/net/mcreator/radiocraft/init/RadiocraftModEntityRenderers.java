/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.radiocraft.init;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.mcreator.radiocraft.client.renderer.ThoriumbossRenderer;
import net.mcreator.radiocraft.client.renderer.PoissonchatteRenderer;
import net.mcreator.radiocraft.client.renderer.CrystalstagRenderer;

@EventBusSubscriber(Dist.CLIENT)
public class RadiocraftModEntityRenderers {
	@SubscribeEvent
	public static void registerEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerEntityRenderer(RadiocraftModEntities.POISSONCHATTE.get(), PoissonchatteRenderer::new);
		event.registerEntityRenderer(RadiocraftModEntities.CRYSTALSTAG.get(), CrystalstagRenderer::new);
		event.registerEntityRenderer(RadiocraftModEntities.THORIUMBOSS.get(), ThoriumbossRenderer::new);
	}
}