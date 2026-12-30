package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.network.chat.Component;

import net.mcreator.uranium.init.UraniumModBlocks;
import net.mcreator.uranium.UraniumCamo;

import java.util.function.Consumer;

/** Genere par tools/atelier/datacenter.js ; comportement dans UraniumCamo. */
public class CableTrayBlock extends UraniumCamo.Tray {
	public CableTrayBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.METAL));
	}

	public static class Item extends BlockItem {
		public Item(Item.Properties properties) {
			super(UraniumModBlocks.CABLE_TRAY.get(), properties);
		}

		@Override
		public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
			super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
			componentConsumer.accept(Component.translatable("block.uranium.cable_tray.description_0"));
			componentConsumer.accept(Component.translatable("block.uranium.cable_tray.description_1"));
			componentConsumer.accept(Component.translatable("block.uranium.cable_tray.description_2"));
		}
	}
}
