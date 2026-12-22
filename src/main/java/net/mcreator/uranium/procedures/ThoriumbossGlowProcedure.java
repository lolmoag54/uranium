package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class ThoriumbossGlowProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof ThoriumbossEntity _datEntI ? _datEntI.getEntityData().get(ThoriumbossEntity.DATA_dying) : 0) < 89;
	}
}