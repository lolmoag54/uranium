package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.ScalpelMantisEntity;
import net.neoforged.bus.api.Event;

public class ScalpelMantisAttackSlashProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof ScalpelMantisEntity _datEntI ? _datEntI.getEntityData().get(ScalpelMantisEntity.DATA_attack) : 0) == 1;
	}
}