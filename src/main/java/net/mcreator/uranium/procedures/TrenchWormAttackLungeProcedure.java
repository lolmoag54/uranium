package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.TrenchWormEntity;
import net.neoforged.bus.api.Event;

public class TrenchWormAttackLungeProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof TrenchWormEntity _datEntI ? _datEntI.getEntityData().get(TrenchWormEntity.DATA_attack) : 0) == 1;
	}
}