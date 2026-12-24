package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class RedPineAttackSweepProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof RedPineEntity _datEntI ? _datEntI.getEntityData().get(RedPineEntity.DATA_attack) : 0) == 1;
	}
}