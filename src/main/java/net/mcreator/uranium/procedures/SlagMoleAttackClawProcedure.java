package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.SlagMoleEntity;
import net.neoforged.bus.api.Event;

public class SlagMoleAttackClawProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof SlagMoleEntity _datEntI ? _datEntI.getEntityData().get(SlagMoleEntity.DATA_attack) : 0) == 1;
	}
}