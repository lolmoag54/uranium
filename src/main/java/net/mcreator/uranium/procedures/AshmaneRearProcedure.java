package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.AshmaneEntity;
import net.neoforged.bus.api.Event;

public class AshmaneRearProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof AshmaneEntity _datEntI ? _datEntI.getEntityData().get(AshmaneEntity.DATA_attack) : 0) == 1;
	}
}