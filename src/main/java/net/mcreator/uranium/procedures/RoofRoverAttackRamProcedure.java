package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class RoofRoverAttackRamProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof RoofRoverEntity _datEntI ? _datEntI.getEntityData().get(RoofRoverEntity.DATA_attack) : 0) == 1;
	}
}