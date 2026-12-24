package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.SumpRatEntity;
import net.neoforged.bus.api.Event;

public class SumpRatAttackBiteProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof SumpRatEntity _datEntI ? _datEntI.getEntityData().get(SumpRatEntity.DATA_attack) : 0) == 1;
	}
}