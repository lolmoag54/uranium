package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class SarcophagusTortoiseTuckProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof SarcophagusTortoiseEntity _datEntI ? _datEntI.getEntityData().get(SarcophagusTortoiseEntity.DATA_attack) : 0) == 2;
	}
}