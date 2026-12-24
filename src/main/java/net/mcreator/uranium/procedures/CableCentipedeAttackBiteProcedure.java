package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.CableCentipedeEntity;
import net.neoforged.bus.api.Event;

public class CableCentipedeAttackBiteProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof CableCentipedeEntity _datEntI ? _datEntI.getEntityData().get(CableCentipedeEntity.DATA_attack) : 0) == 1;
	}
}