package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.RadonWraithEntity;
import net.neoforged.bus.api.Event;

public class RadonWraithAttackClawProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof RadonWraithEntity _datEntI ? _datEntI.getEntityData().get(RadonWraithEntity.DATA_attack) : 0) == 1;
	}
}