package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.PlasmaMosquitoEntity;
import net.neoforged.bus.api.Event;

public class PlasmaMosquitoAttackDrainProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof PlasmaMosquitoEntity _datEntI ? _datEntI.getEntityData().get(PlasmaMosquitoEntity.DATA_attack) : 0) == 1;
	}
}