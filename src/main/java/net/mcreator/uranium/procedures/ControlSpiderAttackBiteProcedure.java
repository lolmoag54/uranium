package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class ControlSpiderAttackBiteProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof ControlSpiderEntity _datEntI ? _datEntI.getEntityData().get(ControlSpiderEntity.DATA_attack) : 0) == 1;
	}
}