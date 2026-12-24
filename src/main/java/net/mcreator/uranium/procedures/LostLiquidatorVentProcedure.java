package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class LostLiquidatorVentProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof LostLiquidatorEntity _datEntI ? _datEntI.getEntityData().get(LostLiquidatorEntity.DATA_attack) : 0) == 2;
	}
}