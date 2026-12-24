package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.DrumCrabEntity;
import net.neoforged.bus.api.Event;

public class DrumCrabAttackSnapProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof DrumCrabEntity _datEntI ? _datEntI.getEntityData().get(DrumCrabEntity.DATA_attack) : 0) == 1;
	}
}