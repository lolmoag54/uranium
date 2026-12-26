package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;

import net.mcreator.uranium.entity.ThoriumbossEntity;

public class ThoriumbossConditionDeLecture_deathProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		double temps = 0;
		if ((entity instanceof ThoriumbossEntity _datEntL0 && _datEntL0.getEntityData().get(ThoriumbossEntity.DATA_mort)) == true) {
			return true;
		}
		return false;
	}
}