package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class CrucibleMeltdownProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof CrucibleEntity _datEntI ? _datEntI.getEntityData().get(CrucibleEntity.DATA_attack) : 0) == 3;
	}
}