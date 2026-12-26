package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;

public class CrystalstagConditionDeLecture_runProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		if (entity.isSprinting()) {
			return true;
		}
		return false;
	}
}