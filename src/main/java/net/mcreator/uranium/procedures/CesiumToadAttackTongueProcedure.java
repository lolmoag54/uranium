package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;

import net.mcreator.uranium.entity.CesiumToadEntity;

public class CesiumToadAttackTongueProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof CesiumToadEntity _datEntI ? _datEntI.getEntityData().get(CesiumToadEntity.DATA_attack) : 0) == 1;
	}
}