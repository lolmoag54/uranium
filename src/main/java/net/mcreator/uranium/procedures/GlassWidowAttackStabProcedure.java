package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;

import net.mcreator.uranium.entity.GlassWidowEntity;

public class GlassWidowAttackStabProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof GlassWidowEntity _datEntI ? _datEntI.getEntityData().get(GlassWidowEntity.DATA_attack) : 0) == 1;
	}
}