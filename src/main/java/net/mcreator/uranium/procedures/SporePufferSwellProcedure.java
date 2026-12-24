package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.SporePufferEntity;
import net.neoforged.bus.api.Event;

public class SporePufferSwellProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof SporePufferEntity _datEntI ? _datEntI.getEntityData().get(SporePufferEntity.DATA_attack) : 0) == 1;
	}
}