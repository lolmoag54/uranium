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
    }

    private UraniumVehicleModels() {}
}
