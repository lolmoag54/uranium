package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.CoolantEelEntity;
import net.neoforged.bus.api.Event;

public class CoolantEelAttackBiteProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof CoolantEelEntity _datEntI ? _datEntI.getEntityData().get(CoolantEelEntity.DATA_attack) : 0) == 1;
	}
}