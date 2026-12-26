package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;

import net.mcreator.uranium.entity.DosimetristEntity;

public class DosimetristDyingProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof DosimetristEntity _datEntI ? _datEntI.getEntityData().get(DosimetristEntity.DATA_attack) : 0) == 9;
	}
}