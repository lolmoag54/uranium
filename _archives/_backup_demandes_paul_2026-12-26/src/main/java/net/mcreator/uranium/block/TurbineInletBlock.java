package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.network.chat.Component;

import net.mcreator.uranium.init.UraniumModBlocks;

import java.util.function.Consumer;

public class TurbineInletBlock extends Block {
	public TurbineInletBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.METAL).strength(3.5f, 12f).requiresCorrectToolForDrops());
	}

	public static class Item extends BlockItem {
		public Item(Item.Properties properties) {
			super(UraniumModBlocks.TURBINE_INLET.get(), properties);
		}

		@Override
		public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
			super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
			componentConsumer.accept(Component.translatable("block.uranium.turbine_inlet.description_0"));
			componentConsumer.accept(Component.translatable("block.uranium.turbine_inlet.description_1"));
		}
	}
}