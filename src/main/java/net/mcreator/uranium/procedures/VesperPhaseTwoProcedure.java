package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class VesperPhaseTwoProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof VesperEntity _datEntI ? _datEntI.getEntityData().get(VesperEntity.DATA_phase) : 0) >= 2;
	}
}