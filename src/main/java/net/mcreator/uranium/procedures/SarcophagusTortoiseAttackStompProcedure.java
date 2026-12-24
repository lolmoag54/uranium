package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.SarcophagusTortoiseEntity;
import net.neoforged.bus.api.Event;

public class SarcophagusTortoiseAttackStompProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof SarcophagusTortoiseEntity _datEntI ? _datEntI.getEntityData().get(SarcophagusTortoiseEntity.DATA_attack) : 0) == 1;
	}
}