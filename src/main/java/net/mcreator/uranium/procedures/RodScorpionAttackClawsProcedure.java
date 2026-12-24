package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.RodScorpionEntity;
import net.neoforged.bus.api.Event;

public class RodScorpionAttackClawsProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof RodScorpionEntity _datEntI ? _datEntI.getEntityData().get(RodScorpionEntity.DATA_attack) : 0) == 1;
	}
}