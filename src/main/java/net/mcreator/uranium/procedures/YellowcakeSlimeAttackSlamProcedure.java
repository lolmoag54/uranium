package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.YellowcakeSlimeEntity;
import net.neoforged.bus.api.Event;

public class YellowcakeSlimeAttackSlamProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof YellowcakeSlimeEntity _datEntI ? _datEntI.getEntityData().get(YellowcakeSlimeEntity.DATA_attack) : 0) == 1;
	}
}