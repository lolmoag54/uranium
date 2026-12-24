package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.AshBearEntity;
import net.neoforged.bus.api.Event;

public class AshBearAttackSwipeProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof AshBearEntity _datEntI ? _datEntI.getEntityData().get(AshBearEntity.DATA_attack) : 0) == 1;
	}
}