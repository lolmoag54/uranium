package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;

import net.mcreator.uranium.entity.DemonCoreEntity;

public class DemonCoreShadeProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof DemonCoreEntity _datEntI ? _datEntI.getEntityData().get(DemonCoreEntity.DATA_poise) : 0) < 0;
	}
}