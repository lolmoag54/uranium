package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;

import net.mcreator.uranium.entity.CrucibleEntity;

public class CrucibleLitProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof CrucibleEntity _datEntI ? _datEntI.getEntityData().get(CrucibleEntity.DATA_phase) : 0) == 0;
	}
}