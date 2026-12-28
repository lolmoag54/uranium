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
		event.registerEntityRenderer(UraniumModEntities.BAKEL.get(), BakelRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.SPORE_MOTHER.get(), SporeMotherRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.CRUCIBLE.get(), CrucibleRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.GLASS_WIDOW.get(), GlassWidowRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.DOSIMETRIST.get(), DosimetristRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.TURBINE_WARDEN.get(), TurbineWardenRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.POISSONCHATTE.get(), PoissonchatteRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.CRYSTALSTAG.get(), CrystalstagRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.THORIUMBOSS.get(), ThoriumbossRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.VAELKOR.get(), VaelkorRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.DEMON_CORE.get(), DemonCoreRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.ORLOGAR.get(), OrlogarRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.ELEPHANT_FOOT.get(), ElephantFootRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.UNSTABLE_NUCLEUS.get(), UnstableNucleusRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.CABLE_CENTIPEDE.get(), CableCentipedeRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.WASTE_ROACH.get(), WasteRoachRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.YELLOWCAKE_SLIME.get(), YellowcakeSlimeRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.LEAD_GOLEM.get(), LeadGolemRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.RED_PINE.get(), RedPineRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.TWIN_VULTURE.get(), TwinVultureRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.CESIUM_TOAD.get(), CesiumToadRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.TOWER_STRIDER.get(), TowerStriderRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.SURVEY_DRONE.get(), SurveyDroneRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.ROOF_ROVER.get(), RoofRoverRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.CONTROL_SPIDER.get(), ControlSpiderRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.CHERENKOV_JELLY.get(), CherenkovJellyRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.SPORE_PUFFER.get(), SporePufferRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.BONE_SEEKER.get(), BoneSeekerRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.RADSHROOM.get(), RadshroomRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.SUMP_RAT.get(), SumpRatRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.ISOTOPE_HOUND.get(), IsotopeHoundRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.GLASS_SNAIL.get(), GlassSnailRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.TRITIUM_FIREFLY.get(), TritiumFireflyRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.SHARD_ROLLER.get(), ShardRollerRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.IODINE_GOAT.get(), IodineGoatRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.PLASMA_MOSQUITO.get(), PlasmaMosquitoRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.ASHMANE.get(), AshmaneRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.TRIPOD_HEN.get(), TripodHenRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.WORMWOOD_BOAR.get(), WormwoodBoarRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.SUNFLOWER_SENTINEL.get(), SunflowerSentinelRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.SCALPEL_MANTIS.get(), ScalpelMantisRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.COOLANT_EEL.get(), CoolantEelRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.LOST_LIQUIDATOR.get(), LostLiquidatorRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.VESPER.get(), VesperRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.ASH_BEAR.get(), AshBearRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.DRUM_CRAB.get(), DrumCrabRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.HAUNTED_GLOVEBOX.get(), HauntedGloveboxRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.TRENCH_WORM.get(), TrenchWormRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.LAMP_MOTH.get(), LampMothRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.ROD_SCORPION.get(), RodScorpionRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.SARCOPHAGUS_TORTOISE.get(), SarcophagusTortoiseRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.RADON_WRAITH.get(), RadonWraithRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.SLAG_MOLE.get(), SlagMoleRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.URIEL.get(), UrielRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.YLEM.get(), YlemRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.MOON_DRIFTER.get(), MoonDrifterRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.GLOWFIN.get(), GlowfinRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.SLUDGE_TURTLE.get(), SludgeTurtleRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.TRENCH_MAW.get(), TrenchMawRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.ISOTOPE_CARP.get(), IsotopeCarpRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.COOLANT_LEECH.get(), CoolantLeechRenderer::new);
		event.registerEntityRenderer(UraniumModEntities.BRINE_CRAWLER.get(), BrineCrawlerRenderer::new);
	}
}