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
public class ArmoredDoorBlock extends UraniumSecurity.Door {
	public ArmoredDoorBlock(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.METAL), 10);
	}

	public static class Item extends BlockItem {
		public Item(Item.Properties properties) {
			super(UraniumModBlocks.ARMORED_DOOR.get(), properties);
		}

		@Override
		public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
			super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
			componentConsumer.accept(Component.translatable("block.uranium.armored_door.description_0"));
			componentConsumer.accept(Component.translatable("block.uranium.armored_door.description_1"));
		}
	}
}
