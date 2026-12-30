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
import net.mcreator.uranium.UraniumSecurity;

import java.util.function.Consumer;

/** Genere par tools/atelier/securite.js ; comportement dans UraniumSecurity. */
public class LaserEmitterBlock extends UraniumSecurity.Panel {
	public LaserEmitterBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.METAL), true, 3.5, 3.5, 8, 12.5, 12.5, 16);
	}

	public static class Item extends BlockItem {
		public Item(Item.Properties properties) {
			super(UraniumModBlocks.LASER_EMITTER.get(), properties);
		}

		@Override
		public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
			super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
			componentConsumer.accept(Component.translatable("block.uranium.laser_emitter.description_0"));
			componentConsumer.accept(Component.translatable("block.uranium.laser_emitter.description_1"));
		}
	}
}
