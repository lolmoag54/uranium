package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.ThoriumbossEntity;
import net.neoforged.bus.api.Event;

public class DonarPhaseChangeProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof ThoriumbossEntity _datEntI ? _datEntI.getEntityData().get(ThoriumbossEntity.DATA_attack) : 0) == 10;
	}
}