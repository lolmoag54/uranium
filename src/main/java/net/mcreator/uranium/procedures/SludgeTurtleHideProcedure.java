package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;

import net.mcreator.uranium.entity.SludgeTurtleEntity;

public class SludgeTurtleHideProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof SludgeTurtleEntity _datEntI ? _datEntI.getEntityData().get(SludgeTurtleEntity.DATA_attack) : 0) == 1;
	}
}