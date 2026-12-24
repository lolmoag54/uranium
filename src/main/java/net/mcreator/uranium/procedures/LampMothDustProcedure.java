package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.LampMothEntity;
import net.neoforged.bus.api.Event;

public class LampMothDustProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof LampMothEntity _datEntI ? _datEntI.getEntityData().get(LampMothEntity.DATA_attack) : 0) == 1;
	}
}