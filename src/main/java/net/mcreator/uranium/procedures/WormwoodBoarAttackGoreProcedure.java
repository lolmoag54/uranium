package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.WormwoodBoarEntity;
import net.neoforged.bus.api.Event;

public class WormwoodBoarAttackGoreProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof WormwoodBoarEntity _datEntI ? _datEntI.getEntityData().get(WormwoodBoarEntity.DATA_attack) : 0) == 1;
	}
}