package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class OrlogarAttackMidnightProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof OrlogarEntity _datEntI ? _datEntI.getEntityData().get(OrlogarEntity.DATA_attack) : 0) == 8;
	}
}