package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class SporeMotherAttackRootsProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof SporeMotherEntity _datEntI ? _datEntI.getEntityData().get(SporeMotherEntity.DATA_attack) : 0) == 1;
	}
}