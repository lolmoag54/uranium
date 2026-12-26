package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;

import net.mcreator.uranium.entity.VaelkorEntity;

public class VaelkorPhaseTwoProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof VaelkorEntity _datEntI ? _datEntI.getEntityData().get(VaelkorEntity.DATA_phase) : 0) >= 2;
	}
}