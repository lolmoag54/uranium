package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class PlutoniumArmorBootsTickProcedure {
	public static void execute(Entity entity) {
		if (entity == null)
			return;
		if ((entity instanceof LivingEntity _livEnt && _livEnt.hasEffect(MobEffects.SPEED) ? _livEnt.getEffect(MobEffects.SPEED).getDuration() : 0) < 10) {
			if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
				_entity.addEffect(new MobEffectInstance(MobEffects.SPEED, 110, 0, false, false));
		}
		if ((entity instanceof LivingEntity _livEnt && _livEnt.hasEffect(MobEffects.JUMP_BOOST) ? _livEnt.getEffect(MobEffects.JUMP_BOOST).getDuration() : 0) < 10) {
			if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
				_entity.addEffect(new MobEffectInstance(MobEffects.JUMP_BOOST, 110, 0, false, false));
		}
		if ((entity instanceof LivingEntity _livEnt && _livEnt.hasEffect(MobEffects.SLOW_FALLING) ? _livEnt.getEffect(MobEffects.SLOW_FALLING).getDuration() : 0) < 10) {
			if (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())
				_entity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 110, 0, false, false));
		}
	}
}