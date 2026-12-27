package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class DosimetristAttackClawProcedure {
	public static boolean execute(Entity entity) {
		if (entity == null)
			return false;
		return (entity instanceof DosimetristEntity _datEntI ? _datEntI.getEntityData().get(DosimetristEntity.DATA_attack) : 0) == 1;
	}
}