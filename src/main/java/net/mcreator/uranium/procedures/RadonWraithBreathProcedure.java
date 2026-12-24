package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class RadonWraithBreathProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof RadonWraithEntity _datEntI ? _datEntI.getEntityData().get(RadonWraithEntity.DATA_attack) : 0) == 2;
	}
}