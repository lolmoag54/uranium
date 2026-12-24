package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.ElephantFootEntity;
import net.neoforged.bus.api.Event;

public class ElephantFootAttackSlamProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof ElephantFootEntity _datEntI ? _datEntI.getEntityData().get(ElephantFootEntity.DATA_attack) : 0) == 1;
	}
}