package net.mcreator.uranium.procedures;

import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.common.extensions.ILevelExtension;
import net.neoforged.neoforge.capabilities.Capabilities;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.Container;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;

import net.mcreator.uranium.init.UraniumModItems;
import net.mcreator.uranium.init.UraniumModBlocks;

public class ThoriumgrindercraftProcedure {
	public static void execute(LevelAccessor world, double x, double y, double z) {
		if (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 16).getCount() < 64 && (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 0).copy()).getItem() == UraniumModItems.STEEL.get()
				&& (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 1).copy()).getItem() == UraniumModItems.STEEL.get() && (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 2).copy()).getItem() == UraniumModItems.STEEL.get()
				&& (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 3).copy()).getItem() == UraniumModItems.STEEL.get() && (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 4).copy()).getItem() == UraniumModItems.STEEL.get()
				&& (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 5).copy()).getItem() == UraniumModItems.STEEL.get() && (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 6).copy()).getItem() == Items.IRON_INGOT
				&& (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 7).copy()).getItem() == Items.IRON_INGOT && (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 8).copy()).getItem() == Items.IRON_INGOT
				&& (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 9).copy()).getItem() == UraniumModItems.STEEL.get() && (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 10).copy()).getItem() == UraniumModItems.STEEL.get()
				&& (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 11).copy()).getItem() == Items.IRON_INGOT && (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 12).copy()).getItem() == Items.NETHERITE_INGOT
				&& (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 13).copy()).getItem() == Items.IRON_INGOT && (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 14).copy()).getItem() == UraniumModItems.STEEL.get()
				&& (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 15).copy()).getItem() == UraniumModItems.STEEL.get()
				&& (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 16).copy()).getItem() == UraniumModItems.RANDOM_ACCES_MEMORY.get()
				&& (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 17).copy()).getItem() == UraniumModItems.MOTHERBOARD.get()
				&& (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 18).copy()).getItem() == UraniumModItems.RANDOM_ACCES_MEMORY.get()
				&& (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 19).copy()).getItem() == UraniumModItems.STEEL.get() && (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 20).copy()).getItem() == UraniumModItems.STEEL.get()
				&& (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 21).copy()).getItem() == UraniumModItems.STEEL.get() && (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 22).copy()).getItem() == UraniumModItems.STEEL.get()
				&& (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 23).copy()).getItem() == UraniumModItems.STEEL.get() && (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 24).copy()).getItem() == UraniumModItems.STEEL.get()
				&& (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 25).getCount() <= 63 && (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 25).copy()).getItem() == UraniumModBlocks.THORIUMGRINDER.get().asItem()
						|| (itemFromBlockInventory(world, BlockPos.containing(x, y, z), 25).copy()).getItem() == Blocks.AIR.asItem())) {
			if (getBlockNBTNumber(world, BlockPos.containing(x, y, z), "shaping") == 100) {
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(0).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(1).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(2).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(3).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(4).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(5).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(6).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(7).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(8).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(9).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(10).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(11).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(12).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(13).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(14).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(15).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(16).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(17).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(18).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(19).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(20).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(21).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(22).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(23).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						_container.getItem(24).shrink(1);
					}
				}
				if (world instanceof ServerLevel _serverLevel) {
					BlockEntity _be = _serverLevel.getBlockEntity(BlockPos.containing(x, y, z));
					if (_be instanceof Container _container) {
						ItemStack _setstack = new ItemStack(UraniumModBlocks.THORIUMGRINDER.get()).copy();
						_setstack.setCount(itemFromBlockInventory(world, BlockPos.containing(x, y, z), 25).getCount() + 1);
						_container.setItem(25, _setstack);
					}
				}
				if (!world.isClientSide()) {
					BlockPos _bp = BlockPos.containing(x, y, z);
					BlockEntity _blockEntity = world.getBlockEntity(_bp);
					BlockState _bs = world.getBlockState(_bp);
					if (_blockEntity != null) {
						_blockEntity.getPersistentData().putDouble("shaping", 0);
					}
					if (world instanceof Level _level)
						_level.sendBlockUpdated(_bp, _bs, _bs, 3);
				}
			} else {
				if (!world.isClientSide()) {
					BlockPos _bp = BlockPos.containing(x, y, z);
					BlockEntity _blockEntity = world.getBlockEntity(_bp);
					BlockState _bs = world.getBlockState(_bp);
					if (_blockEntity != null) {
						_blockEntity.getPersistentData().putDouble("shaping", (getBlockNBTNumber(world, BlockPos.containing(x, y, z), "shaping") + 1));
					}
					if (world instanceof Level _level)
						_level.sendBlockUpdated(_bp, _bs, _bs, 3);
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

	private static double getBlockNBTNumber(LevelAccessor world, BlockPos pos, String tag) {
		BlockEntity blockEntity = world.getBlockEntity(pos);
		if (blockEntity != null)
			return blockEntity.getPersistentData().getDoubleOr(tag, 0);
		return -1;
	}
}