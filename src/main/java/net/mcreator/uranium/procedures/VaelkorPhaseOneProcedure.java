package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class VaelkorPhaseOneProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof VaelkorEntity _datEntI ? _datEntI.getEntityData().get(VaelkorEntity.DATA_phase) : 0) < 2;
	}
}