package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class DemonCoreStaggerGripProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof DemonCoreEntity _datEntI ? _datEntI.getEntityData().get(DemonCoreEntity.DATA_attack) : 0) == 19 && (entity instanceof DemonCoreEntity _datEntI ? _datEntI.getEntityData().get(DemonCoreEntity.DATA_phase) : 0) >= 2;
	}
}