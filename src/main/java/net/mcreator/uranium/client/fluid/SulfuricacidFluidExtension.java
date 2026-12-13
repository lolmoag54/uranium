package net.mcreator.uranium.client.fluid;

@EventBusSubscriber(Dist.CLIENT)
public class SulfuricacidFluidExtension {
	@SubscribeEvent
	public static void registerRegisterFluidModels(RegisterFluidModelsEvent event) {
		event.register(new FluidModel.Unbaked(new Material(Identifier.parse("uranium:block/water_still")), new Material(Identifier.parse("uranium:block/water_flow")), null, null), UraniumModFluids.SULFURICACID, UraniumModFluids.FLOWING_SULFURICACID);
	}

	@SubscribeEvent
	public static void registerFluidTypeExtensions(RegisterClientExtensionsEvent event) {
		event.registerFluidType(new IClientFluidTypeExtensions() {
		}, UraniumModFluidTypes.SULFURICACID_TYPE);
	}
}