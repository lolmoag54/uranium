package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;

import net.mcreator.uranium.entity.ThoriumbossEntity;

public class ThoriumbossConditionDeLectureProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		if ((entity instanceof ThoriumbossEntity _datEntI ? _datEntI.getEntityData().get(ThoriumbossEntity.DATA_attack) : 0) != 0) {
			return false;
		}
		if (entity.getDeltaMovement().x() < 0.01 && entity.getDeltaMovement().x() > -0.01 && entity.getDeltaMovement().z() < 0.01 && entity.getDeltaMovement().z() > -0.01) {
			return true;
		}
		return false;
	}
}