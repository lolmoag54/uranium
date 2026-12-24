package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.VesperEntity;
import net.neoforged.bus.api.Event;

public class VesperShadeProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof VesperEntity _datEntI ? _datEntI.getEntityData().get(VesperEntity.DATA_poise) : 0) < 0;
	}
}