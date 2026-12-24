package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class LampMothDustProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof LampMothEntity _datEntI ? _datEntI.getEntityData().get(LampMothEntity.DATA_attack) : 0) == 1;
	}
}