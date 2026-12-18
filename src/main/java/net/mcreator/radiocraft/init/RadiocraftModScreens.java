/*
 *	MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.radiocraft.init;

import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.mcreator.radiocraft.client.gui.*;

@EventBusSubscriber(Dist.CLIENT)
public class RadiocraftModScreens {
	@SubscribeEvent
	public static void clientLoad(RegisterMenuScreensEvent event) {
		event.register(RadiocraftModMenus.HOTWATEREXTRACTORGUI.get(), HotwaterextractorguiScreen::new);
		event.register(RadiocraftModMenus.DISTILLATIONCOLUMNGUI.get(), DistillationcolumnguiScreen::new);
		event.register(RadiocraftModMenus.STEAMCRACKERGUI.get(), SteamcrackerguiScreen::new);
		event.register(RadiocraftModMenus.POLYMERIZATIONREACTORGUI.get(), PolymerizationreactorguiScreen::new);
		event.register(RadiocraftModMenus.ENCAPSULATINGUNITGUI.get(), EncapsulatingunitguiScreen::new);
		event.register(RadiocraftModMenus.XR_FANALYSERGUI.get(), XRFanalyserguiScreen::new);
		event.register(RadiocraftModMenus.CENTRIFUGEGUI.get(), CentrifugeguiScreen::new);
		event.register(RadiocraftModMenus.CRUSHERGUI.get(), CrusherguiScreen::new);
		event.register(RadiocraftModMenus.LEADCRAFTINGTABLE_GUI.get(), LeadcraftingtableGuiScreen::new);
		event.register(RadiocraftModMenus.REACTORCONTROLGUI.get(), ReactorcontrolguiScreen::new);
		event.register(RadiocraftModMenus.COOLINGPOOLGUI.get(), CoolingpoolguiScreen::new);
		event.register(RadiocraftModMenus.REPROCESSINGPLANTGUI.get(), ReprocessingplantguiScreen::new);
		event.register(RadiocraftModMenus.CALCINATIONFURNACEGUI.get(), CalcinationfurnaceguiScreen::new);
		event.register(RadiocraftModMenus.SPLITTERGUI.get(), SplitterguiScreen::new);
		event.register(RadiocraftModMenus.CRYSTALLIZERGUI.get(), CrystallizerguiScreen::new);
		event.register(RadiocraftModMenus.CIPUGUI.get(), CipuguiScreen::new);
		event.register(RadiocraftModMenus.THORIUMGRINDERGUI.get(), ThoriumgrinderguiScreen::new);
		event.register(RadiocraftModMenus.LEACHINGVATGUI.get(), LeachingvatguiScreen::new);
		event.register(RadiocraftModMenus.PRECIPITATIONDRYERGUI.get(), PrecipitationdryerguiScreen::new);
		event.register(RadiocraftModMenus.METALLURGICALFURNACEGUI.get(), MetallurgicalfurnaceguiScreen::new);
		event.register(RadiocraftModMenus.SUBLIMATIONFURNACEGUI.get(), SublimationfurnaceguiScreen::new);
		event.register(RadiocraftModMenus.POLONIUMDISSOLVERGUI.get(), PoloniumdissolverguiScreen::new);
		event.register(RadiocraftModMenus.IRRADIATIONCHANNELGUI.get(), IrradiationchannelguiScreen::new);
		event.register(RadiocraftModMenus.DEPOSITIONCELLGUI.get(), DepositioncellguiScreen::new);
		event.register(RadiocraftModMenus.SHAPERGUI.get(), ShaperguiScreen::new);
	}

	public interface ScreenAccessor {
		void updateMenuState(int elementType, String name, Object elementState);
	}
}