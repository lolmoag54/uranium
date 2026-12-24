package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.BoneSeekerEntity;
import net.neoforged.bus.api.Event;

public class BoneSeekerAttackClawProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof BoneSeekerEntity _datEntI ? _datEntI.getEntityData().get(BoneSeekerEntity.DATA_attack) : 0) == 1;
	}
}