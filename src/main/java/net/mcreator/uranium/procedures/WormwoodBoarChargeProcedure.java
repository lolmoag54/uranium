package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class WormwoodBoarChargeProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof WormwoodBoarEntity _datEntI ? _datEntI.getEntityData().get(WormwoodBoarEntity.DATA_attack) : 0) == 2;
	}
}