package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;

import net.mcreator.uranium.entity.TurbineWardenEntity;

public class TurbineWardenAttackSlamProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof TurbineWardenEntity _datEntI ? _datEntI.getEntityData().get(TurbineWardenEntity.DATA_attack) : 0) == 1;
	}
}