package net.mcreator.radiocraft.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.core.BlockPos;

import net.mcreator.radiocraft.init.RadiocraftModBlocks;

public class CableModelUpdaterMainProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z) {
		if (!world.isClientSide()) {
			if (!((world.getBlockState(BlockPos.containing(x, y, z))).getBlock() == RadiocraftModBlocks.CABLE.get())) {
				CableModelUpdaterNProcedure.execute(world, x, y, z);
			}
			if (!((world.getBlockState(BlockPos.containing(x, y, z))).getBlock() == RadiocraftModBlocks.CABLE_E.get())) {
				CableModelUpdaterEProcedure.execute(world, x, y, z);
			}
			if (!((world.getBlockState(BlockPos.containing(x, y, z))).getBlock() == RadiocraftModBlocks.CABLE_I.get())) {
				CableModelUpdaterIProcedure.execute(world, x, y, z);
			}
			if (!((world.getBlockState(BlockPos.containing(x, y, z))).getBlock() == RadiocraftModBlocks.CABLE_L.get())) {
				CableModelUpdaterLProcedure.execute(world, x, y, z);
			}
			if (!((world.getBlockState(BlockPos.containing(x, y, z))).getBlock() == RadiocraftModBlocks.CABLE_LC.get())) {
				CableModelUpdaterLCProcedure.execute(world, x, y, z);
			}
			if (!((world.getBlockState(BlockPos.containing(x, y, z))).getBlock() == RadiocraftModBlocks.CABLE_LCC.get())) {
				CableModelUpdaterLCCProcedure.execute(world, x, y, z);
			}
			if (!((world.getBlockState(BlockPos.containing(x, y, z))).getBlock() == RadiocraftModBlocks.CABLE_LT.get())) {
				CableModelUpdaterLTProcedure.execute(world, x, y, z);
			}
			if (!((world.getBlockState(BlockPos.containing(x, y, z))).getBlock() == RadiocraftModBlocks.CABLE_LTC.get())) {
				CableModelUpdaterLTCProcedure.execute(world, x, y, z);
			}
			if (!((world.getBlockState(BlockPos.containing(x, y, z))).getBlock() == RadiocraftModBlocks.CABLE_T.get())) {
				CableModelUpdaterTProcedure.execute(world, x, y, z);
			}
			if (!((world.getBlockState(BlockPos.containing(x, y, z))).getBlock() == RadiocraftModBlocks.CABLE_TC.get())) {
				CableModelUpdaterTCProcedure.execute(world, x, y, z);
			}
			if (!((world.getBlockState(BlockPos.containing(x, y, z))).getBlock() == RadiocraftModBlocks.CABLE_TX.get())) {
				CableModelUpdaterTXProcedure.execute(world, x, y, z);
			}
			if (!((world.getBlockState(BlockPos.containing(x, y, z))).getBlock() == RadiocraftModBlocks.CABLE_TXC.get())) {
				CableModelUpdaterTXCProcedure.execute(world, x, y, z);
			}
			if (!((world.getBlockState(BlockPos.containing(x, y, z))).getBlock() == RadiocraftModBlocks.CABLE_TXCC.get())) {
				CableModelUpdaterTXCCProcedure.execute(world, x, y, z);
			}
			if (!((world.getBlockState(BlockPos.containing(x, y, z))).getBlock() == RadiocraftModBlocks.CABLE_X.get())) {
				CableModelUpdaterXProcedure.execute(world, x, y, z);
			}
			if (!((world.getBlockState(BlockPos.containing(x, y, z))).getBlock() == RadiocraftModBlocks.CABLE_XC.get())) {
				CableModelUpdaterXCProcedure.execute(world, x, y, z);
			}
			if (!((world.getBlockState(BlockPos.containing(x, y, z))).getBlock() == RadiocraftModBlocks.CABLE_F.get())) {
				CableModelUpdaterFProcedure.execute(world, x, y, z);
			}
			if (!((world.getBlockState(BlockPos.containing(x, y, z))).getBlock() == RadiocraftModBlocks.CABLE_S.get())) {
				CableModelUpdaterSProcedure.execute(world, x, y, z);
			}
		}
	}
}