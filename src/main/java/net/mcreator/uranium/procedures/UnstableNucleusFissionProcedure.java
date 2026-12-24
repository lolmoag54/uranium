package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.UnstableNucleusEntity;
import net.neoforged.bus.api.Event;

public class UnstableNucleusFissionProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof UnstableNucleusEntity _datEntI ? _datEntI.getEntityData().get(UnstableNucleusEntity.DATA_attack) : 0) == 1;
	}
}