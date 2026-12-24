package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.LostLiquidatorEntity;
import net.neoforged.bus.api.Event;

public class LostLiquidatorAttackShovelProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof LostLiquidatorEntity _datEntI ? _datEntI.getEntityData().get(LostLiquidatorEntity.DATA_attack) : 0) == 1;
	}
}