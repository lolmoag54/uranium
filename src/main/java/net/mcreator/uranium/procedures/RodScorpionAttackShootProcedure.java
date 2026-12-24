package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class RodScorpionAttackShootProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof RodScorpionEntity _datEntI ? _datEntI.getEntityData().get(RodScorpionEntity.DATA_attack) : 0) == 3;
	}
}