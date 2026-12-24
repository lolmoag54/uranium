package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.HauntedGloveboxEntity;
import net.neoforged.bus.api.Event;

public class HauntedGloveboxAttackSlapProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof HauntedGloveboxEntity _datEntI ? _datEntI.getEntityData().get(HauntedGloveboxEntity.DATA_attack) : 0) == 1;
	}
}