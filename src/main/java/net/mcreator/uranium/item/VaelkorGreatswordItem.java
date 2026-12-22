package net.mcreator.uranium.item;

public class VaelkorGreatswordItem extends Item {
	private static final ToolMaterial TOOL_MATERIAL = new ToolMaterial(BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 4096, 18f, 0, 84, TagKey.create(Registries.ITEM, Identifier.parse("uranium:vaelkor_greatsword_repair_items")));

	public VaelkorGreatswordItem(Item.Properties properties) {
		super(properties.sword(TOOL_MATERIAL, 31f, -2.7f).rarity(Rarity.EPIC).fireResistant());
	}

	@Override
	public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
		super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
		componentConsumer.accept(Component.translatable("item.uranium.vaelkor_greatsword.description_0"));
	}
}