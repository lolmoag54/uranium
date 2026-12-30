package net.mcreator.uranium.fluid.types;

import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.common.SoundActions;

import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.BuiltInRegistries;

public class CrudeOilFluidType extends FluidType {
	public CrudeOilFluidType() {
		super(FluidType.Properties.create().fallDistanceModifier(0F).canExtinguish(false).supportsBoating(true).canHydrate(false).motionScale(0.0021D).density(3000).viscosity(6000).sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
				.sound(SoundActions.BUCKET_EMPTY, BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("item.bucket.empty"))).sound(SoundActions.FLUID_VAPORIZE, SoundEvents.FIRE_EXTINGUISH));
	}

	@Override
	public boolean move(LivingEntity entity, Vec3 movementVector, double gravity) {
		entity.travelInWater(movementVector, gravity, entity.getDeltaMovement().y <= 0, entity.getY());
		return true;
	}
}