package net.mcreator.uranium;

import net.mcreator.uranium.client.model.ModelDustRunner;
import net.mcreator.uranium.client.model.ModelAshHauler;
import net.mcreator.uranium.client.model.ModelLeadBadger;
import net.mcreator.uranium.client.model.ModelIsotopeTank;
import net.mcreator.uranium.client.model.ModelBreakerTank;
import net.mcreator.uranium.client.model.ModelCoolantCutter;
import net.mcreator.uranium.client.model.ModelRustBarge;
import net.mcreator.uranium.client.model.ModelAshKestrel;
import net.mcreator.uranium.client.model.ModelFalloutMule;
import net.mcreator.uranium.client.model.ModelAshJackal;
import net.mcreator.uranium.client.model.ModelScrapTechnical;
import net.mcreator.uranium.client.model.ModelSludgeTanker;
import net.mcreator.uranium.client.model.ModelGammaScout;
import net.mcreator.uranium.client.model.ModelRoentgenCarrier;
import net.mcreator.uranium.client.model.ModelTrinititeIfv;
import net.mcreator.uranium.client.model.ModelHailSpitter;
import net.mcreator.uranium.client.model.ModelMortarMole;
import net.mcreator.uranium.client.model.ModelCherenkovHeavy;
import net.mcreator.uranium.client.model.ModelRadSkiff;
import net.mcreator.uranium.client.model.ModelIodineGunboat;
import net.mcreator.uranium.client.model.ModelFalloutHover;
import net.mcreator.uranium.client.model.ModelMarshLander;
import net.mcreator.uranium.client.model.ModelGlowHornet;
import net.mcreator.uranium.client.model.ModelCinderWasp;
import net.mcreator.uranium.client.model.ModelThornDrifter;

import net.minecraft.client.model.geom.ModelLayerLocation;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Genere par tools/atelier/vehicules.js : ne pas modifier a la main. Client seulement. */
final class UraniumVehicleModels {
    static ModelLayerLocation layer(String id) {
        return switch (id) {
            case "dust_runner" -> ModelDustRunner.LAYER_LOCATION;
            case "ash_hauler" -> ModelAshHauler.LAYER_LOCATION;
            case "lead_badger" -> ModelLeadBadger.LAYER_LOCATION;
            case "isotope_tank" -> ModelIsotopeTank.LAYER_LOCATION;
            case "breaker_tank" -> ModelBreakerTank.LAYER_LOCATION;
            case "coolant_cutter" -> ModelCoolantCutter.LAYER_LOCATION;
            case "rust_barge" -> ModelRustBarge.LAYER_LOCATION;
            case "ash_kestrel" -> ModelAshKestrel.LAYER_LOCATION;
            case "fallout_mule" -> ModelFalloutMule.LAYER_LOCATION;
            case "ash_jackal" -> ModelAshJackal.LAYER_LOCATION;
            case "scrap_technical" -> ModelScrapTechnical.LAYER_LOCATION;
            case "sludge_tanker" -> ModelSludgeTanker.LAYER_LOCATION;
            case "gamma_scout" -> ModelGammaScout.LAYER_LOCATION;
            case "roentgen_carrier" -> ModelRoentgenCarrier.LAYER_LOCATION;
            case "trinitite_ifv" -> ModelTrinititeIfv.LAYER_LOCATION;
            case "hail_spitter" -> ModelHailSpitter.LAYER_LOCATION;
            case "mortar_mole" -> ModelMortarMole.LAYER_LOCATION;
            case "cherenkov_heavy" -> ModelCherenkovHeavy.LAYER_LOCATION;
            case "rad_skiff" -> ModelRadSkiff.LAYER_LOCATION;
            case "iodine_gunboat" -> ModelIodineGunboat.LAYER_LOCATION;
            case "fallout_hover" -> ModelFalloutHover.LAYER_LOCATION;
            case "marsh_lander" -> ModelMarshLander.LAYER_LOCATION;
            case "glow_hornet" -> ModelGlowHornet.LAYER_LOCATION;
            case "cinder_wasp" -> ModelCinderWasp.LAYER_LOCATION;
            case "thorn_drifter" -> ModelThornDrifter.LAYER_LOCATION;
            default -> throw new IllegalArgumentException(id);
        };
    }

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
        e.registerLayerDefinition(ModelDustRunner.LAYER_LOCATION, ModelDustRunner::createBodyLayer);
        e.registerLayerDefinition(ModelAshHauler.LAYER_LOCATION, ModelAshHauler::createBodyLayer);
        e.registerLayerDefinition(ModelLeadBadger.LAYER_LOCATION, ModelLeadBadger::createBodyLayer);
        e.registerLayerDefinition(ModelIsotopeTank.LAYER_LOCATION, ModelIsotopeTank::createBodyLayer);
        e.registerLayerDefinition(ModelBreakerTank.LAYER_LOCATION, ModelBreakerTank::createBodyLayer);
        e.registerLayerDefinition(ModelCoolantCutter.LAYER_LOCATION, ModelCoolantCutter::createBodyLayer);
        e.registerLayerDefinition(ModelRustBarge.LAYER_LOCATION, ModelRustBarge::createBodyLayer);
        e.registerLayerDefinition(ModelAshKestrel.LAYER_LOCATION, ModelAshKestrel::createBodyLayer);
        e.registerLayerDefinition(ModelFalloutMule.LAYER_LOCATION, ModelFalloutMule::createBodyLayer);
        e.registerLayerDefinition(ModelAshJackal.LAYER_LOCATION, ModelAshJackal::createBodyLayer);
        e.registerLayerDefinition(ModelScrapTechnical.LAYER_LOCATION, ModelScrapTechnical::createBodyLayer);
        e.registerLayerDefinition(ModelSludgeTanker.LAYER_LOCATION, ModelSludgeTanker::createBodyLayer);
        e.registerLayerDefinition(ModelGammaScout.LAYER_LOCATION, ModelGammaScout::createBodyLayer);
        e.registerLayerDefinition(ModelRoentgenCarrier.LAYER_LOCATION, ModelRoentgenCarrier::createBodyLayer);
        e.registerLayerDefinition(ModelTrinititeIfv.LAYER_LOCATION, ModelTrinititeIfv::createBodyLayer);
        e.registerLayerDefinition(ModelHailSpitter.LAYER_LOCATION, ModelHailSpitter::createBodyLayer);
        e.registerLayerDefinition(ModelMortarMole.LAYER_LOCATION, ModelMortarMole::createBodyLayer);
        e.registerLayerDefinition(ModelCherenkovHeavy.LAYER_LOCATION, ModelCherenkovHeavy::createBodyLayer);
        e.registerLayerDefinition(ModelRadSkiff.LAYER_LOCATION, ModelRadSkiff::createBodyLayer);
        e.registerLayerDefinition(ModelIodineGunboat.LAYER_LOCATION, ModelIodineGunboat::createBodyLayer);
        e.registerLayerDefinition(ModelFalloutHover.LAYER_LOCATION, ModelFalloutHover::createBodyLayer);
        e.registerLayerDefinition(ModelMarshLander.LAYER_LOCATION, ModelMarshLander::createBodyLayer);
        e.registerLayerDefinition(ModelGlowHornet.LAYER_LOCATION, ModelGlowHornet::createBodyLayer);
        e.registerLayerDefinition(ModelCinderWasp.LAYER_LOCATION, ModelCinderWasp::createBodyLayer);
        e.registerLayerDefinition(ModelThornDrifter.LAYER_LOCATION, ModelThornDrifter::createBodyLayer);
    }

    private UraniumVehicleModels() {}
}
