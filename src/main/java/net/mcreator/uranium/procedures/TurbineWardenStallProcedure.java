package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class TurbineWardenStallProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof TurbineWardenEntity _datEntI ? _datEntI.getEntityData().get(TurbineWardenEntity.DATA_attack) : 0) == 3;
	}
}