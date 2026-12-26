package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;

import net.mcreator.uranium.entity.SporeMotherEntity;

public class SporeMotherVolleyProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof SporeMotherEntity _datEntI ? _datEntI.getEntityData().get(SporeMotherEntity.DATA_attack) : 0) == 2;
	}
}