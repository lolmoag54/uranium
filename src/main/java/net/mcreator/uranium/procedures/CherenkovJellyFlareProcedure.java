package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.CherenkovJellyEntity;
import net.neoforged.bus.api.Event;

public class CherenkovJellyFlareProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof CherenkovJellyEntity _datEntI ? _datEntI.getEntityData().get(CherenkovJellyEntity.DATA_attack) : 0) == 1;
	}
}