/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.uranium.init;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.mcreator.uranium.client.model.*;

@EventBusSubscriber(Dist.CLIENT)
public class UraniumModModels {
	@SubscribeEvent
	public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
		event.registerLayerDefinition(ModelCherenkovHeavy.LAYER_LOCATION, ModelCherenkovHeavy::createBodyLayer);
		event.registerLayerDefinition(ModelRustBarge.LAYER_LOCATION, ModelRustBarge::createBodyLayer);
		event.registerLayerDefinition(Modelcerf_cristallin.LAYER_LOCATION, Modelcerf_cristallin::createBodyLayer);
		event.registerLayerDefinition(ModelControlSpider.LAYER_LOCATION, ModelControlSpider::createBodyLayer);
		event.registerLayerDefinition(ModelGlowHornet.LAYER_LOCATION, ModelGlowHornet::createBodyLayer);
		event.registerLayerDefinition(ModelInsulatedArmor.LAYER_LOCATION, ModelInsulatedArmor::createBodyLayer);
		event.registerLayerDefinition(ModelTrenchWorm.LAYER_LOCATION, ModelTrenchWorm::createBodyLayer);
		event.registerLayerDefinition(ModelIsotopeTank.LAYER_LOCATION, ModelIsotopeTank::createBodyLayer);
		event.registerLayerDefinition(ModelIsotopeCarp.LAYER_LOCATION, ModelIsotopeCarp::createBodyLayer);
		event.registerLayerDefinition(ModelAshmane.LAYER_LOCATION, ModelAshmane::createBodyLayer);
		event.registerLayerDefinition(Modelpoisson_chat.LAYER_LOCATION, Modelpoisson_chat::createBodyLayer);
		event.registerLayerDefinition(ModelCinderWasp.LAYER_LOCATION, ModelCinderWasp::createBodyLayer);
		event.registerLayerDefinition(Modeleolienne.LAYER_LOCATION, Modeleolienne::createBodyLayer);
		event.registerLayerDefinition(ModelYlem.LAYER_LOCATION, ModelYlem::createBodyLayer);
		event.registerLayerDefinition(ModelAshJackal.LAYER_LOCATION, ModelAshJackal::createBodyLayer);
		event.registerLayerDefinition(ModelCherenkovJelly.LAYER_LOCATION, ModelCherenkovJelly::createBodyLayer);
		event.registerLayerDefinition(ModelHailSpitter.LAYER_LOCATION, ModelHailSpitter::createBodyLayer);
		event.registerLayerDefinition(ModelAshBear.LAYER_LOCATION, ModelAshBear::createBodyLayer);
		event.registerLayerDefinition(ModelHazmatArmor.LAYER_LOCATION, ModelHazmatArmor::createBodyLayer);
		event.registerLayerDefinition(ModelCoolantEel.LAYER_LOCATION, ModelCoolantEel::createBodyLayer);
		event.registerLayerDefinition(ModelDrumCrab.LAYER_LOCATION, ModelDrumCrab::createBodyLayer);
		event.registerLayerDefinition(ModelDustRunner.LAYER_LOCATION, ModelDustRunner::createBodyLayer);
		event.registerLayerDefinition(ModelTripodHen.LAYER_LOCATION, ModelTripodHen::createBodyLayer);
		event.registerLayerDefinition(ModelElephantFoot.LAYER_LOCATION, ModelElephantFoot::createBodyLayer);
		event.registerLayerDefinition(ModelFalloutMule.LAYER_LOCATION, ModelFalloutMule::createBodyLayer);
		event.registerLayerDefinition(ModelGlowfin.LAYER_LOCATION, ModelGlowfin::createBodyLayer);
		event.registerLayerDefinition(ModelPlutoniumArmor.LAYER_LOCATION, ModelPlutoniumArmor::createBodyLayer);
		event.registerLayerDefinition(ModelSarcophagusTortoise.LAYER_LOCATION, ModelSarcophagusTortoise::createBodyLayer);
		event.registerLayerDefinition(ModelMoonDrifter.LAYER_LOCATION, ModelMoonDrifter::createBodyLayer);
		event.registerLayerDefinition(ModelBreakerTank.LAYER_LOCATION, ModelBreakerTank::createBodyLayer);
		event.registerLayerDefinition(ModelTritiumFirefly.LAYER_LOCATION, ModelTritiumFirefly::createBodyLayer);
		event.registerLayerDefinition(ModelGammaScout.LAYER_LOCATION, ModelGammaScout::createBodyLayer);
		event.registerLayerDefinition(ModelSludgeTurtle.LAYER_LOCATION, ModelSludgeTurtle::createBodyLayer);
		event.registerLayerDefinition(ModelRodScorpion.LAYER_LOCATION, ModelRodScorpion::createBodyLayer);
		event.registerLayerDefinition(ModelWormwoodBoar.LAYER_LOCATION, ModelWormwoodBoar::createBodyLayer);
		event.registerLayerDefinition(ModelIsotopeHound.LAYER_LOCATION, ModelIsotopeHound::createBodyLayer);
		event.registerLayerDefinition(ModelAshKestrel.LAYER_LOCATION, ModelAshKestrel::createBodyLayer);
		event.registerLayerDefinition(ModelCesiumToad.LAYER_LOCATION, ModelCesiumToad::createBodyLayer);
		event.registerLayerDefinition(ModelVesper.LAYER_LOCATION, ModelVesper::createBodyLayer);
		event.registerLayerDefinition(ModelThoriumArmor.LAYER_LOCATION, ModelThoriumArmor::createBodyLayer);
		event.registerLayerDefinition(ModelWasteRoach.LAYER_LOCATION, ModelWasteRoach::createBodyLayer);
		event.registerLayerDefinition(ModelRadonWraith.LAYER_LOCATION, ModelRadonWraith::createBodyLayer);
		event.registerLayerDefinition(ModelSumpRat.LAYER_LOCATION, ModelSumpRat::createBodyLayer);
		event.registerLayerDefinition(ModelSporePuffer.LAYER_LOCATION, ModelSporePuffer::createBodyLayer);
		event.registerLayerDefinition(ModelGlassWidow.LAYER_LOCATION, ModelGlassWidow::createBodyLayer);
		event.registerLayerDefinition(ModelDosimetrist.LAYER_LOCATION, ModelDosimetrist::createBodyLayer);
		event.registerLayerDefinition(ModelRadSkiff.LAYER_LOCATION, ModelRadSkiff::createBodyLayer);
		event.registerLayerDefinition(ModelSludgeTanker.LAYER_LOCATION, ModelSludgeTanker::createBodyLayer);
		event.registerLayerDefinition(ModelCrucible.LAYER_LOCATION, ModelCrucible::createBodyLayer);
		event.registerLayerDefinition(ModelUnstableNucleus.LAYER_LOCATION, ModelUnstableNucleus::createBodyLayer);
		event.registerLayerDefinition(ModelCoolantCutter.LAYER_LOCATION, ModelCoolantCutter::createBodyLayer);
		event.registerLayerDefinition(ModelBrineCrawler.LAYER_LOCATION, ModelBrineCrawler::createBodyLayer);
		event.registerLayerDefinition(ModelRedPine.LAYER_LOCATION, ModelRedPine::createBodyLayer);
		event.registerLayerDefinition(ModelPoloniumArmor.LAYER_LOCATION, ModelPoloniumArmor::createBodyLayer);
		event.registerLayerDefinition(ModelThunderer.LAYER_LOCATION, ModelThunderer::createBodyLayer);
		event.registerLayerDefinition(ModelMarshLander.LAYER_LOCATION, ModelMarshLander::createBodyLayer);
		event.registerLayerDefinition(ModelAshHauler.LAYER_LOCATION, ModelAshHauler::createBodyLayer);
		event.registerLayerDefinition(Modelglock17.LAYER_LOCATION, Modelglock17::createBodyLayer);
		event.registerLayerDefinition(ModelYellowcakeSlime.LAYER_LOCATION, ModelYellowcakeSlime::createBodyLayer);
		event.registerLayerDefinition(ModelBoneSeeker.LAYER_LOCATION, ModelBoneSeeker::createBodyLayer);
		event.registerLayerDefinition(ModelUraniumArmor.LAYER_LOCATION, ModelUraniumArmor::createBodyLayer);
		event.registerLayerDefinition(ModelCableCentipede.LAYER_LOCATION, ModelCableCentipede::createBodyLayer);
		event.registerLayerDefinition(ModelRoentgenCarrier.LAYER_LOCATION, ModelRoentgenCarrier::createBodyLayer);
		event.registerLayerDefinition(ModelMortarMole.LAYER_LOCATION, ModelMortarMole::createBodyLayer);
		event.registerLayerDefinition(ModelTrinititeIfv.LAYER_LOCATION, ModelTrinititeIfv::createBodyLayer);
		event.registerLayerDefinition(ModelOrlogar.LAYER_LOCATION, ModelOrlogar::createBodyLayer);
		event.registerLayerDefinition(ModelIodineGoat.LAYER_LOCATION, ModelIodineGoat::createBodyLayer);
		event.registerLayerDefinition(ModelTowerStrider.LAYER_LOCATION, ModelTowerStrider::createBodyLayer);
		event.registerLayerDefinition(ModelTrenchMaw.LAYER_LOCATION, ModelTrenchMaw::createBodyLayer);
		event.registerLayerDefinition(ModelLienThoriumUranium.LAYER_LOCATION, ModelLienThoriumUranium::createBodyLayer);
		event.registerLayerDefinition(ModelRelayHead.LAYER_LOCATION, ModelRelayHead::createBodyLayer);
		event.registerLayerDefinition(ModelCoolantLeech.LAYER_LOCATION, ModelCoolantLeech::createBodyLayer);
		event.registerLayerDefinition(ModelSlagMole.LAYER_LOCATION, ModelSlagMole::createBodyLayer);
		event.registerLayerDefinition(ModelLampMoth.LAYER_LOCATION, ModelLampMoth::createBodyLayer);
		event.registerLayerDefinition(ModelTurbineWarden.LAYER_LOCATION, ModelTurbineWarden::createBodyLayer);
		event.registerLayerDefinition(ModelPlasmaMosquito.LAYER_LOCATION, ModelPlasmaMosquito::createBodyLayer);
		event.registerLayerDefinition(ModelScalpelMantis.LAYER_LOCATION, ModelScalpelMantis::createBodyLayer);
		event.registerLayerDefinition(ModelSunflowerSentinel.LAYER_LOCATION, ModelSunflowerSentinel::createBodyLayer);
		event.registerLayerDefinition(ModelIodineGunboat.LAYER_LOCATION, ModelIodineGunboat::createBodyLayer);
		event.registerLayerDefinition(ModelRadiumArmor.LAYER_LOCATION, ModelRadiumArmor::createBodyLayer);
		event.registerLayerDefinition(ModelRadshroom.LAYER_LOCATION, ModelRadshroom::createBodyLayer);
		event.registerLayerDefinition(ModelFalloutHover.LAYER_LOCATION, ModelFalloutHover::createBodyLayer);
		event.registerLayerDefinition(ModelShardRoller.LAYER_LOCATION, ModelShardRoller::createBodyLayer);
		event.registerLayerDefinition(ModelGlassSnail.LAYER_LOCATION, ModelGlassSnail::createBodyLayer);
		event.registerLayerDefinition(ModelLostLiquidator.LAYER_LOCATION, ModelLostLiquidator::createBodyLayer);
		event.registerLayerDefinition(ModelSurveyDrone.LAYER_LOCATION, ModelSurveyDrone::createBodyLayer);
		event.registerLayerDefinition(ModelTwinVulture.LAYER_LOCATION, ModelTwinVulture::createBodyLayer);
		event.registerLayerDefinition(ModelScrapTechnical.LAYER_LOCATION, ModelScrapTechnical::createBodyLayer);
		event.registerLayerDefinition(ModelSporeMother.LAYER_LOCATION, ModelSporeMother::createBodyLayer);
		event.registerLayerDefinition(ModelDemonCore.LAYER_LOCATION, ModelDemonCore::createBodyLayer);
		event.registerLayerDefinition(ModelLeadBadger.LAYER_LOCATION, ModelLeadBadger::createBodyLayer);
		event.registerLayerDefinition(ModelVaelkor.LAYER_LOCATION, ModelVaelkor::createBodyLayer);
		event.registerLayerDefinition(ModelRoofRover.LAYER_LOCATION, ModelRoofRover::createBodyLayer);
		event.registerLayerDefinition(ModelThornDrifter.LAYER_LOCATION, ModelThornDrifter::createBodyLayer);
		event.registerLayerDefinition(ModelLeadGolem.LAYER_LOCATION, ModelLeadGolem::createBodyLayer);
		event.registerLayerDefinition(ModelHauntedGlovebox.LAYER_LOCATION, ModelHauntedGlovebox::createBodyLayer);
	}
}