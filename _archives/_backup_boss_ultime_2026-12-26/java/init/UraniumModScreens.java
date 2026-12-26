/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.uranium.init;

import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.mcreator.uranium.client.gui.*;

@EventBusSubscriber(Dist.CLIENT)
public class UraniumModScreens {
	@SubscribeEvent
	public static void clientLoad(RegisterMenuScreensEvent event) {
		event.register(UraniumModMenus.RADIUMELECTROLYZERGUI.get(), RadiumelectrolyzerguiScreen::new);
		event.register(UraniumModMenus.VITRIFIERGUI.get(), VitrifierguiScreen::new);
		event.register(UraniumModMenus.ENCAPSULATINGUNITGUI.get(), EncapsulatingunitguiScreen::new);
		event.register(UraniumModMenus.XR_FANALYSERGUI.get(), XRFanalyserguiScreen::new);
		event.register(UraniumModMenus.CENTRIFUGEGUI.get(), CentrifugeguiScreen::new);
		event.register(UraniumModMenus.CRUSHERGUI.get(), CrusherguiScreen::new);
		event.register(UraniumModMenus.REACTORCONTROLGUI.get(), ReactorcontrolguiScreen::new);
		event.register(UraniumModMenus.COOLINGPOOLGUI.get(), CoolingpoolguiScreen::new);
		event.register(UraniumModMenus.REPROCESSINGPLANTGUI.get(), ReprocessingplantguiScreen::new);
		event.register(UraniumModMenus.CALCINATIONFURNACEGUI.get(), CalcinationfurnaceguiScreen::new);
		event.register(UraniumModMenus.SPLITTERGUI.get(), SplitterguiScreen::new);
		event.register(UraniumModMenus.CRYSTALLIZERGUI.get(), CrystallizerguiScreen::new);
		event.register(UraniumModMenus.CIPUGUI.get(), CipuguiScreen::new);
		event.register(UraniumModMenus.LEACHINGVATGUI.get(), LeachingvatguiScreen::new);
		event.register(UraniumModMenus.METALLURGICALFURNACEGUI.get(), MetallurgicalfurnaceguiScreen::new);
		event.register(UraniumModMenus.PRECIPITATIONDRYERGUI.get(), PrecipitationdryerguiScreen::new);
		event.register(UraniumModMenus.THORIUMGRINDERGUI.get(), ThoriumgrinderguiScreen::new);
		event.register(UraniumModMenus.HOTWATEREXTRACTORGUI.get(), HotwaterextractorguiScreen::new);
		event.register(UraniumModMenus.POLONIUMDISSOLVERGUI.get(), PoloniumdissolverguiScreen::new);
		event.register(UraniumModMenus.IRRADIATIONCHANNELGUI.get(), IrradiationchannelguiScreen::new);
		event.register(UraniumModMenus.SUBLIMATIONFURNACEGUI.get(), SublimationfurnaceguiScreen::new);
		event.register(UraniumModMenus.STEAMCRACKERGUI.get(), SteamcrackerguiScreen::new);
		event.register(UraniumModMenus.DISTILLATIONCOLUMNGUI.get(), DistillationcolumnguiScreen::new);
		event.register(UraniumModMenus.DEPOSITIONCELLGUI.get(), DepositioncellguiScreen::new);
		event.register(UraniumModMenus.POLYMERIZATIONREACTORGUI.get(), PolymerizationreactorguiScreen::new);
		event.register(UraniumModMenus.SHAPERGUI.get(), ShaperguiScreen::new);
		event.register(UraniumModMenus.PLUTONIUMFOUNDRYGUI.get(), PlutoniumfoundryguiScreen::new);
		event.register(UraniumModMenus.PLUTONIUMPURIFIERGUI.get(), PlutoniumpurifierguiScreen::new);
		event.register(UraniumModMenus.MOXFABRICATORGUI.get(), MoxfabricatorguiScreen::new);
	}

	public interface ScreenAccessor {
		void updateMenuState(int elementType, String name, Object elementState);
	}
}