package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import net.mcreator.uranium.entity.ThoriumbossEntity;

public class ThoriumbossQuandLentiteEstBlesseeProcedure {
	public static void execute(Entity entity) {
		if (entity == null)
			return;
		if ((entity instanceof LivingEntity _livEnt ? _livEnt.getHealth() : -1) <= 5) {
			if (entity instanceof ThoriumbossEntity _datEntSetL)
				_datEntSetL.getEntityData().set(ThoriumbossEntity.DATA_mort, true);
		}
	}
}