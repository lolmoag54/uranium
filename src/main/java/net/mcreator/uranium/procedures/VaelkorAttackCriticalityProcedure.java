package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class VaelkorAttackCriticalityProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof VaelkorEntity _datEntI ? _datEntI.getEntityData().get(VaelkorEntity.DATA_attack) : 0) == 6;
	}
}