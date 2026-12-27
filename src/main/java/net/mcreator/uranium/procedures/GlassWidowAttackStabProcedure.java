package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class GlassWidowAttackStabProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof GlassWidowEntity _datEntI ? _datEntI.getEntityData().get(GlassWidowEntity.DATA_attack) : 0) == 1;
	}
}