package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.SunflowerSentinelEntity;
import net.neoforged.bus.api.Event;

public class SunflowerSentinelAttackSeedsProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof SunflowerSentinelEntity _datEntI ? _datEntI.getEntityData().get(SunflowerSentinelEntity.DATA_attack) : 0) == 1;
	}
}