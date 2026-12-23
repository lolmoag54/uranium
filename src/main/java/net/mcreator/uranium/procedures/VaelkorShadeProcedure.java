package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class VaelkorShadeProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof VaelkorEntity _datEntI ? _datEntI.getEntityData().get(VaelkorEntity.DATA_poise) : 0) < 0;
	}
}