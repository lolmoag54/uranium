package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class ThoriumbossShadeProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof ThoriumbossEntity _datEntI ? _datEntI.getEntityData().get(ThoriumbossEntity.DATA_poise) : 0) < 0;
	}
}