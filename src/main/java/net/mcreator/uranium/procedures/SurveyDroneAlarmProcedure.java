package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;
import net.mcreator.uranium.entity.SurveyDroneEntity;
import net.neoforged.bus.api.Event;

public class SurveyDroneAlarmProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof SurveyDroneEntity _datEntI ? _datEntI.getEntityData().get(SurveyDroneEntity.DATA_attack) : 0) == 2;
	}
}