package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.TwinVultureEntity;
import net.neoforged.bus.api.Event;

public class TwinVultureAttackPeckProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof TwinVultureEntity _datEntI ? _datEntI.getEntityData().get(TwinVultureEntity.DATA_attack) : 0) == 1;
	}
}