package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.RadshroomEntity;
import net.neoforged.bus.api.Event;

public class RadshroomDanceProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof RadshroomEntity _datEntI ? _datEntI.getEntityData().get(RadshroomEntity.DATA_attack) : 0) == 2;
	}
}