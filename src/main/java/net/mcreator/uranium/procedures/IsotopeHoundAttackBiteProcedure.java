package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.IsotopeHoundEntity;
import net.neoforged.bus.api.Event;

public class IsotopeHoundAttackBiteProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof IsotopeHoundEntity _datEntI ? _datEntI.getEntityData().get(IsotopeHoundEntity.DATA_attack) : 0) == 1;
	}
}