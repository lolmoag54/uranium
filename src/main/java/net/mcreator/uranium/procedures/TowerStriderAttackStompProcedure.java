package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.TowerStriderEntity;
import net.neoforged.bus.api.Event;

public class TowerStriderAttackStompProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof TowerStriderEntity _datEntI ? _datEntI.getEntityData().get(TowerStriderEntity.DATA_attack) : 0) == 1;
	}
}