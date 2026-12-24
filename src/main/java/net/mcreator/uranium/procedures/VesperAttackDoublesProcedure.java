package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class VesperAttackDoublesProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof VesperEntity _datEntI ? _datEntI.getEntityData().get(VesperEntity.DATA_attack) : 0) == 7;
	}
}