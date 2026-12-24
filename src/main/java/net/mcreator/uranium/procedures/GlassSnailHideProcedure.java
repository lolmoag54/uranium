package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.GlassSnailEntity;
import net.neoforged.bus.api.Event;

public class GlassSnailHideProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof GlassSnailEntity _datEntI ? _datEntI.getEntityData().get(GlassSnailEntity.DATA_attack) : 0) == 1;
	}
}