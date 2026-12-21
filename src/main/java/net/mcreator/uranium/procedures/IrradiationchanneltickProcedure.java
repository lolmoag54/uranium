package net.mcreator.uranium.procedures;

import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.common.extensions.ILevelExtension;
import net.neoforged.neoforge.capabilities.Capabilities;

import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

import net.mcreator.uranium.init.UraniumModItems;

public class IrradiationchanneltickProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z) {
		if (!world.isClientSide()) {
			if ((itemFromBlockInventory(world, BlockPos.containing(x, y, z), 0).copy()).getItem() == UraniumModItems.BISMUTHTARGET.get() && itemFromBlockInventory(world, BlockPos.containing(x, y, z), 1).getCount() <= 63
					&& ((itemFromBlockInventory(world, BlockPos.containing(x, y, z), 1).copy()).getItem() == Blocks.AIR.asItem()
							|| (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 1).copy()).getItem() == UraniumModItems.IRRADIATEDTARGET.get())) {
				if ((getPropertyByName((world.getBlockState(BlockPos.containing(x + 1, y, z))), "burn") instanceof IntegerProperty _getip9 ? (world.getBlockState(BlockPos.containing(x + 1, y, z))).getValue(_getip9) : -1) > 0
						&& getBlockNBTNumber(world, BlockPos.containing(x + 1, y, z), "rcDepth") < 15 && !getBlockNBTLogic(world, BlockPos.containing(x + 1, y, z), "rcScram")
						|| (getPropertyByName((world.getBlockState(BlockPos.containing(x + -1, y, z))), "burn") instanceof IntegerProperty _getip13 ? (world.getBlockState(BlockPos.containing(x + -1, y, z))).getValue(_getip13) : -1) > 0
								&& getBlockNBTNumber(world, BlockPos.containing(x + -1, y, z), "rcDepth") < 15 && !getBlockNBTLogic(world, BlockPos.containing(x + -1, y, z), "rcScram")
						|| (getPropertyByName((world.getBlockState(BlockPos.containing(x, y + 1, z))), "burn") instanceof IntegerProperty _getip17 ? (world.getBlockState(BlockPos.containing(x, y + 1, z))).getValue(_getip17) : -1) > 0
								&& getBlockNBTNumber(world, BlockPos.containing(x, y + 1, z), "rcDepth") < 15 && !getBlockNBTLogic(world, BlockPos.containing(x, y + 1, z), "rcScram")
						|| (getPropertyByName((world.getBlockState(BlockPos.containing(x, y + -1, z))), "burn") instanceof IntegerProperty _getip21 ? (world.getBlockState(BlockPos.containing(x, y + -1, z))).getValue(_getip21) : -1) > 0
								&& getBlockNBTNumber(world, BlockPos.containing(x, y + -1, z), "rcDepth") < 15 && !getBlockNBTLogic(world, BlockPos.containing(x, y + -1, z), "rcScram")
						|| (getPropertyByName((world.getBlockState(BlockPos.containing(x, y, z + 1))), "burn") instanceof IntegerProperty _getip25 ? (world.getBlockState(BlockPos.containing(x, y, z + 1))).getValue(_getip25) : -1) > 0
								&& getBlockNBTNumber(world, BlockPos.containing(x, y, z + 1), "rcDepth") < 15 && !getBlockNBTLogic(world, BlockPos.containing(x, y, z + 1), "rcScram")
						|| (getPropertyByName((world.getBlockState(BlockPos.containing(x, y, z + -1))), "burn") instanceof IntegerProperty _getip29 ? (world.getBlockState(BlockPos.containing(x, y, z + -1))).getValue(_getip29) : -1) > 0
								&& getBlockNBTNumber(world, BlockPos.containing(x, y, z + -1), "rcDepth") < 15 && !getBlockNBTLogic(world, BlockPos.containing(x, y, z + -1), "rcScram")) {
					if ((getPropertyByName((world.getBlockState(BlockPos.containing(x, y, z))), "irradiating") instanceof IntegerProperty _getip33 ? (world.getBlockState(BlockPos.containing(x, y, z))).getValue(_getip33) : -1) >= 100) {
						if (world instanceof ServerLevel _serverLevel) {
							BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
							if (_be instanceof Container _container) {
								_container.getItem(0).shrink(1);
							}
						}
						if (world instanceof ServerLevel _serverLevel) {
							BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
							if (_be instanceof Container _container) {
								ItemStack _setstack = new ItemStack(UraniumModItems.IRRADIATEDTARGET.get()).copy();
								_setstack.setCount(itemFromBlockInventory(world, BlockPos.containing(x, y, z), 1).getCount() + 1);
								_container.setItem(1, _setstack);
							}
						}
						{
							int _value = 0;
							BlockPos _pos = BlockPos.containing(x, y, z);
							BlockState _bs = world.getBlockState(_pos);
							if (_bs.getBlock().getStateDefinition().getProperty("irradiating") instanceof IntegerProperty _integerProp && _integerProp.getPossibleValues().contains(_value))
								world.setBlock(_pos, _bs.setValue(_integerProp, _value), 3);
						}
					} else {
						{
							int _value = (getPropertyByName((world.getBlockState(BlockPos.containing(x, y, z))), "irradiating") instanceof IntegerProperty _getip39 ? (world.getBlockState(BlockPos.containing(x, y, z))).getValue(_getip39) : -1) + 1;
							BlockPos _pos = BlockPos.containing(x, y, z);
							BlockState _bs = world.getBlockState(_pos);
							if (_bs.getBlock().getStateDefinition().getProperty("irradiating") instanceof IntegerProperty _integerProp && _integerProp.getPossibleValues().contains(_value))
								world.setBlock(_pos, _bs.setValue(_integerProp, _value), 3);
						}
					}
				}
			} else {
				{
					int _value = 0;
					BlockPos _pos = BlockPos.containing(x, y, z);
					BlockState _bs = world.getBlockState(_pos);
					if (_bs.getBlock().getStateDefinition().getProperty("irradiating") instanceof IntegerProperty _integerProp && _integerProp.getPossibleValues().contains(_value))
						world.setBlock(_pos, _bs.setValue(_integerProp, _value), 3);
				}
			}
		}
	}

	private static ItemStack itemFromBlockInventory(LevelAccessor world, BlockPos pos, int slot) {
		if (world instanceof ILevelExtension ext) {
			ResourceHandler<ItemResource> itemHandler = ext.getCapability(Capabilities.Item.BLOCK, pos, null);
			if (itemHandler != null)
				return ItemUtil.getStack(itemHandler, slot);
		}
		return ItemStack.EMPTY;
	}

	private static Property<?> getPropertyByName(BlockState state, String name) {
		for (Property<?> property : state.getProperties()) {
			if (property.getName().equals(name)) {
				return property;
			}
		}
		return null;
	}

	private static double getBlockNBTNumber(LevelAccessor world, BlockPos pos, String tag) {
		BlockEntity blockEntity = world.getBlockEntity(pos);
		if (blockEntity != null)
			return blockEntity.getPersistentData().getDoubleOr(tag, 0);
		return -1;
	}

	private static boolean getBlockNBTLogic(LevelAccessor world, BlockPos pos, String tag) {
		BlockEntity blockEntity = world.getBlockEntity(pos);
		if (blockEntity != null)
			return blockEntity.getPersistentData().getBooleanOr(tag, false);
		return false;
	}
}