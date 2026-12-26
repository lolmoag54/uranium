package net.mcreator.uranium.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

import net.mcreator.uranium.UraniumMeltdown;

// Code verrouille (2026-12-25) : la logique est dans l'element « UraniumMeltdown ».
public class RcmeltdownProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z) {
		if (world instanceof ServerLevel _level)
			UraniumMeltdown.start(_level, BlockPos.containing(x, y, z));
	}
}
