package net.mcreator.uranium.item;

public class DonarHammerItem extends Item {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 2400, 9f, 0, 18, TagKey.create(Registries.ITEM, Identifier.parse("uranium:donar_hammer_repair_items")));

	public DonarHammerItem(Item.Properties properties) {
		super(properties.sword(TOOL_MATERIAL, 13f, -3f).rarity(Rarity.EPIC).fireResistant());
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.donar_hammer.description_0"));
	}
}