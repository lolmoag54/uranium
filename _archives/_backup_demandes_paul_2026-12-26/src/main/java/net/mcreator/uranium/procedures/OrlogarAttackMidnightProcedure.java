package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;

import net.mcreator.uranium.entity.OrlogarEntity;

public class OrlogarAttackMidnightProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof OrlogarEntity _datEntI ? _datEntI.getEntityData().get(OrlogarEntity.DATA_attack) : 0) == 8;
	}
}