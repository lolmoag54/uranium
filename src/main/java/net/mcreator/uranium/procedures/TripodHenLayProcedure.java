package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.TripodHenEntity;
import net.neoforged.bus.api.Event;

public class TripodHenLayProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof TripodHenEntity _datEntI ? _datEntI.getEntityData().get(TripodHenEntity.DATA_attack) : 0) == 1;
	}
}