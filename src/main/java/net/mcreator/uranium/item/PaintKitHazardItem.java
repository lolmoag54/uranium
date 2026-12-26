package net.mcreator.uranium.item;

import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public class PaintKitHazardItem extends Item {
	public PaintKitHazardItem(Item.Properties properties) {
		super(properties.rarity(Rarity.UNCOMMON).stacksTo(16));
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.paint_kit_hazard.description_0"));
		componentConsumer.accept(Component.translatable("item.uranium.paint_kit_hazard.description_1"));
	}
}