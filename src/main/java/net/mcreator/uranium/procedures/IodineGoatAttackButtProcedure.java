package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.IodineGoatEntity;
import net.neoforged.bus.api.Event;

public class IodineGoatAttackButtProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof IodineGoatEntity _datEntI ? _datEntI.getEntityData().get(IodineGoatEntity.DATA_attack) : 0) == 1;
	}
}