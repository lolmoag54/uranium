package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;

import net.mcreator.uranium.entity.TrenchMawEntity;

public class TrenchMawBiteProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof TrenchMawEntity _datEntI ? _datEntI.getEntityData().get(TrenchMawEntity.DATA_attack) : 0) == 1;
	}
}