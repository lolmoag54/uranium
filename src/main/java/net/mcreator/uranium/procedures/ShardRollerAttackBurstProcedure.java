package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class ShardRollerAttackBurstProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof ShardRollerEntity _datEntI ? _datEntI.getEntityData().get(ShardRollerEntity.DATA_attack) : 0) == 1;
	}
}