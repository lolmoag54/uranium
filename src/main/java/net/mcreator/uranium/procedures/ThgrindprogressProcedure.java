package net.mcreator.uranium.procedures;

import net.neoforged.bus.api.Event;

public class ThgrindprogressProcedure {
	public static double execute(LevelAccessor world, double x, double y, double z) {
		double v = 0;
		v = getPropertyByName((world.getBlockState(BlockPos.containing(x, y, z))), "grinding") instanceof IntegerProperty _getip1 ? (world.getBlockState(BlockPos.containing(x, y, z))).getValue(_getip1) : -1;
		if (v < 11) {
			return 0;
		} else if (v < 22) {
			return 1;
		} else if (v < 33) {
			return 2;
		} else if (v < 44) {
			return 3;
		} else if (v < 56) {
			return 4;
		} else if (v < 67) {
			return 5;
		} else if (v < 78) {
			return 6;
		} else if (v < 89) {
			return 7;
		}
		return 8;
	}

	private static Property<?> getPropertyByName(BlockState state, String name) {
		for (Property<?> property : state.getProperties()) {
			if (property.getName().equals(name)) {
				return property;
			}
		}
		return null;
	}
}