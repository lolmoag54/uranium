/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.uranium.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.registries.Registries;
import net.minecraft.client.Minecraft;

import net.mcreator.uranium.world.inventory.*;
import net.mcreator.uranium.network.MenuStateUpdateMessage;
import net.mcreator.uranium.UraniumMod;

import java.util.Map;

public class UraniumModMenus {
	public static final DeferredRegister<MenuType<?>> REGISTRY = DeferredRegister.create(Registries.MENU, UraniumMod.MODID);
	public static final DeferredHolder<MenuType<?>, MenuType<RadiumelectrolyzerguiMenu>> RADIUMELECTROLYZERGUI = REGISTRY.register("radiumelectrolyzergui", () -> IMenuTypeExtension.create(RadiumelectrolyzerguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<VitrifierguiMenu>> VITRIFIERGUI = REGISTRY.register("vitrifiergui", () -> IMenuTypeExtension.create(VitrifierguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<EncapsulatingunitguiMenu>> ENCAPSULATINGUNITGUI = REGISTRY.register("encapsulatingunitgui", () -> IMenuTypeExtension.create(EncapsulatingunitguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<XRFanalyserguiMenu>> XR_FANALYSERGUI = REGISTRY.register("xr_fanalysergui", () -> IMenuTypeExtension.create(XRFanalyserguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<CentrifugeguiMenu>> CENTRIFUGEGUI = REGISTRY.register("centrifugegui", () -> IMenuTypeExtension.create(CentrifugeguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<CrusherguiMenu>> CRUSHERGUI = REGISTRY.register("crushergui", () -> IMenuTypeExtension.create(CrusherguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ReactorcontrolguiMenu>> REACTORCONTROLGUI = REGISTRY.register("reactorcontrolgui", () -> IMenuTypeExtension.create(ReactorcontrolguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<CoolingpoolguiMenu>> COOLINGPOOLGUI = REGISTRY.register("coolingpoolgui", () -> IMenuTypeExtension.create(CoolingpoolguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ReprocessingplantguiMenu>> REPROCESSINGPLANTGUI = REGISTRY.register("reprocessingplantgui", () -> IMenuTypeExtension.create(ReprocessingplantguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<CalcinationfurnaceguiMenu>> CALCINATIONFURNACEGUI = REGISTRY.register("calcinationfurnacegui", () -> IMenuTypeExtension.create(CalcinationfurnaceguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<SplitterguiMenu>> SPLITTERGUI = REGISTRY.register("splittergui", () -> IMenuTypeExtension.create(SplitterguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<CrystallizerguiMenu>> CRYSTALLIZERGUI = REGISTRY.register("crystallizergui", () -> IMenuTypeExtension.create(CrystallizerguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<CipuguiMenu>> CIPUGUI = REGISTRY.register("cipugui", () -> IMenuTypeExtension.create(CipuguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<LeachingvatguiMenu>> LEACHINGVATGUI = REGISTRY.register("leachingvatgui", () -> IMenuTypeExtension.create(LeachingvatguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<MetallurgicalfurnaceguiMenu>> METALLURGICALFURNACEGUI = REGISTRY.register("metallurgicalfurnacegui", () -> IMenuTypeExtension.create(MetallurgicalfurnaceguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<PrecipitationdryerguiMenu>> PRECIPITATIONDRYERGUI = REGISTRY.register("precipitationdryergui", () -> IMenuTypeExtension.create(PrecipitationdryerguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ThoriumgrinderguiMenu>> THORIUMGRINDERGUI = REGISTRY.register("thoriumgrindergui", () -> IMenuTypeExtension.create(ThoriumgrinderguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<HotwaterextractorguiMenu>> HOTWATEREXTRACTORGUI = REGISTRY.register("hotwaterextractorgui", () -> IMenuTypeExtension.create(HotwaterextractorguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<PoloniumdissolverguiMenu>> POLONIUMDISSOLVERGUI = REGISTRY.register("poloniumdissolvergui", () -> IMenuTypeExtension.create(PoloniumdissolverguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<IrradiationchannelguiMenu>> IRRADIATIONCHANNELGUI = REGISTRY.register("irradiationchannelgui", () -> IMenuTypeExtension.create(IrradiationchannelguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<SublimationfurnaceguiMenu>> SUBLIMATIONFURNACEGUI = REGISTRY.register("sublimationfurnacegui", () -> IMenuTypeExtension.create(SublimationfurnaceguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<SteamcrackerguiMenu>> STEAMCRACKERGUI = REGISTRY.register("steamcrackergui", () -> IMenuTypeExtension.create(SteamcrackerguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<DistillationcolumnguiMenu>> DISTILLATIONCOLUMNGUI = REGISTRY.register("distillationcolumngui", () -> IMenuTypeExtension.create(DistillationcolumnguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<DepositioncellguiMenu>> DEPOSITIONCELLGUI = REGISTRY.register("depositioncellgui", () -> IMenuTypeExtension.create(DepositioncellguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<PolymerizationreactorguiMenu>> POLYMERIZATIONREACTORGUI = REGISTRY.register("polymerizationreactorgui", () -> IMenuTypeExtension.create(PolymerizationreactorguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<ShaperguiMenu>> SHAPERGUI = REGISTRY.register("shapergui", () -> IMenuTypeExtension.create(ShaperguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<PlutoniumfoundryguiMenu>> PLUTONIUMFOUNDRYGUI = REGISTRY.register("plutoniumfoundrygui", () -> IMenuTypeExtension.create(PlutoniumfoundryguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<PlutoniumpurifierguiMenu>> PLUTONIUMPURIFIERGUI = REGISTRY.register("plutoniumpurifiergui", () -> IMenuTypeExtension.create(PlutoniumpurifierguiMenu::new));
	public static final DeferredHolder<MenuType<?>, MenuType<MoxfabricatorguiMenu>> MOXFABRICATORGUI = REGISTRY.register("moxfabricatorgui", () -> IMenuTypeExtension.create(MoxfabricatorguiMenu::new));

	public interface MenuAccessor {
		Map<String, Object> getMenuState();

		Map<Integer, Slot> getSlots();

		default void sendMenuStateUpdate(Player player, int elementType, String name, Object elementState, boolean needClientUpdate) {
			getMenuState().put(elementType + ":" + name, elementState);
			if (player instanceof ServerPlayer serverPlayer) {
				PacketDistributor.sendToPlayer(serverPlayer, new MenuStateUpdateMessage(elementType, name, elementState));
			} else if (player.level().isClientSide()) {
				if (Minecraft.getInstance().screen instanceof UraniumModScreens.ScreenAccessor accessor && needClientUpdate)
					accessor.updateMenuState(elementType, name, elementState);
				ClientPacketDistributor.sendToServer(new MenuStateUpdateMessage(elementType, name, elementState));
			}
		}

		default <T> T getMenuState(int elementType, String name, T defaultValue) {
			try {
				return (T) getMenuState().getOrDefault(elementType + ":" + name, defaultValue);
			} catch (ClassCastException e) {
				return defaultValue;
			}
		}
	}
}