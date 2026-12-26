package net.mcreator.uranium.procedures;

import net.minecraft.world.entity.Entity;

import net.mcreator.uranium.entity.WasteRoachEntity;

public class WasteRoachAttackBiteProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof WasteRoachEntity _datEntI ? _datEntI.getEntityData().get(WasteRoachEntity.DATA_attack) : 0) == 1;
	}
}