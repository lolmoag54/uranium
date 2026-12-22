package net.mcreator.uranium.procedures;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.BlockPos;

public class RcshaperprogressProcedure {
	public static double execute(LevelAccessor world, double x, double y, double z) {
		double v = 0;
		v = getBlockNBTNumber(world, BlockPos.containing(x, y, z), "shaping");
		if (v <= 0) {
			return 0;
		} else if (v <= 13 && v > 0) {
			return 1;
		} else if (v >= 26 && v > 13) {
			return 2;
		} else if (v <= 39 && v > 26) {
			return 3;
		} else if (v <= 51 && v > 39) {
			return 4;
		} else if (v <= 64 && v > 51) {
			return 5;
		} else if (v <= 77 && v > 64) {
			return 6;
		} else if (v <= 90 && v > 77) {
			return 7;
		}
		return 8;
	}

	private static double getBlockNBTNumber(LevelAccessor world, BlockPos pos, String tag) {
		BlockEntity blockEntity = world.getBlockEntity(pos);
		if (blockEntity != null)
			return blockEntity.getPersistentData().getDoubleOr(tag, 0);
		return -1;
	}
}