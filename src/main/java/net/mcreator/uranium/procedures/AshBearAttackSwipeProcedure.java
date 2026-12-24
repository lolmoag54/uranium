package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class AshBearAttackSwipeProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof AshBearEntity _datEntI ? _datEntI.getEntityData().get(AshBearEntity.DATA_attack) : 0) == 1;
	}
}