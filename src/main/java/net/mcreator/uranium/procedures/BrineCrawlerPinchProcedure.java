package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class BrineCrawlerPinchProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof BrineCrawlerEntity _datEntI ? _datEntI.getEntityData().get(BrineCrawlerEntity.DATA_attack) : 0) == 1;
	}
}