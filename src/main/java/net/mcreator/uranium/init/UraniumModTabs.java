/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.uranium.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;

import net.mcreator.uranium.UraniumMod;

@EventBusSubscriber
public class UraniumModTabs {
	public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, UraniumMod.MODID);
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> RADIUMCREATIVETAB = REGISTRY.register("radiumcreativetab",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.uranium.radiumcreativetab")).icon(() -> new ItemStack(UraniumModItems.PENCHBLENDE.get())).displayItems((parameters, tabData) -> {
				tabData.accept(UraniumModItems.INVALIDRADIFEROUSCAPSULE.get());
				tabData.accept(UraniumModItems.PENCHBLENDE.get());
				tabData.accept(UraniumModBlocks.SPLITTER.get().asItem());
				tabData.accept(UraniumModItems.PITCHBLENDECONCENTRATE.get());
				tabData.accept(UraniumModItems.POWDEREDFERTILIZEDSOIL.get());
				tabData.accept(UraniumModItems.ROCHESTERIL.get());
				tabData.accept(UraniumModBlocks.CLOSEDINDUSTRIALPROCESSINGUNIT.get().asItem());
				tabData.accept(UraniumModBlocks.CRYSTALLIZER.get().asItem());
				tabData.accept(UraniumModItems.RADIFEROUSCRYSTAL.get());
				tabData.accept(UraniumModItems.EMPTYVIAL.get());
				tabData.accept(UraniumModItems.WATERVIAL.get());
				tabData.accept(UraniumModItems.STERILIZED_WATER_VIAL.get());
				tabData.accept(UraniumModItems.RADIFEROUSCONCENTRATE.get());
				tabData.accept(UraniumModItems.LIQUIFIED_RADIFEROUSCENCENTRATE.get());
				tabData.accept(UraniumModItems.CRYSTALISERBASE.get());
				tabData.accept(UraniumModItems.EMPTYCAPSULE.get());
				tabData.accept(UraniumModItems.RDIDEROUSCAPSULE.get());
				tabData.accept(UraniumModItems.RADIFEROUSCAPSULEANALYSED.get());
				tabData.accept(UraniumModBlocks.ENCAPSULATINGUNIT.get().asItem());
				tabData.accept(UraniumModBlocks.XR_FANALYSER.get().asItem());
				tabData.accept(UraniumModItems.RAWRADIUMORE.get());
				tabData.accept(UraniumModItems.RADIUMINGOT.get());
				tabData.accept(UraniumModItems.ISOLATEDRADIUMINGOT.get());
				tabData.accept(UraniumModItems.MINUTE_HAND.get());
				tabData.accept(UraniumModItems.STOPPED_WATCH.get());
				tabData.accept(UraniumModItems.WINDING_KEY.get());
				tabData.accept(UraniumModItems.ORLOGAR_SPAWN_EGG.get());
			}).build());
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> URANIUMCREATIVETAB = REGISTRY.register("uraniumcreativetab",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.uranium.uraniumcreativetab")).icon(() -> new ItemStack(UraniumModItems.ENRICHEDURANIUM.get())).displayItems((parameters, tabData) -> {
				tabData.accept(UraniumModItems.STEEL.get());
				tabData.accept(UraniumModBlocks.CENTRIFUGE.get().asItem());
				tabData.accept(UraniumModItems.DEPLETEDURANIUM.get());
				tabData.accept(UraniumModItems.ENRICHEDURANIUM.get());
				tabData.accept(UraniumModItems.YELLOWCAKE.get());
				tabData.accept(UraniumModItems.SULFURICACID_BUCKET.get());
				tabData.accept(UraniumModBlocks.RAWURANIUM.get().asItem());
				tabData.accept(UraniumModItems.FLUORIDE.get());
				tabData.accept(UraniumModItems.LINGOTDEPLOMB.get());
				tabData.accept(UraniumModItems.PEPITEDEPLOMB.get());
				tabData.accept(UraniumModBlocks.BLOCKDEPLOMB.get().asItem());
				tabData.accept(UraniumModBlocks.GROSSEBATTERIE.get().asItem());
				tabData.accept(UraniumModBlocks.SOLARPANEL.get().asItem());
				tabData.accept(UraniumModBlocks.CABLE.get().asItem());
				tabData.accept(UraniumModBlocks.RAWURANIUM_DEEPSLATE.get().asItem());
				tabData.accept(UraniumModItems.FUELROD.get());
				tabData.accept(UraniumModItems.SPENTFUELROD.get());
				tabData.accept(UraniumModBlocks.CRUSHER.get().asItem());
				tabData.accept(UraniumModBlocks.REACTOR.get().asItem());
				tabData.accept(UraniumModItems.CRUCHED_RAWURANIUM.get());
				tabData.accept(UraniumModItems.RADIOACTIVEWASTELAND.get());
				tabData.accept(UraniumModBlocks.FLUORITE_ORE.get().asItem());
				tabData.accept(UraniumModBlocks.DEEPSLATE_FLUORITE_ORE.get().asItem());
				tabData.accept(UraniumModItems.URANIUMHEXAFLUORIDE.get());
				tabData.accept(UraniumModItems.FLUOR.get());
				tabData.accept(UraniumModItems.STEEL_HAMMER.get());
				tabData.accept(UraniumModItems.URANIUMPELLET.get());
				tabData.accept(UraniumModItems.ZICRONIUM.get());
				tabData.accept(UraniumModItems.ZICRON.get());
				tabData.accept(UraniumModBlocks.ZICRON_ORE.get().asItem());
				tabData.accept(UraniumModBlocks.REINFORCEDCONCRETE.get().asItem());
				tabData.accept(UraniumModBlocks.LEADORE.get().asItem());
				tabData.accept(UraniumModItems.URANIUM_ARMOR_HELMET.get());
				tabData.accept(UraniumModItems.URANIUM_ARMOR_CHESTPLATE.get());
				tabData.accept(UraniumModItems.URANIUM_ARMOR_LEGGINGS.get());
				tabData.accept(UraniumModItems.URANIUM_ARMOR_BOOTS.get());
				tabData.accept(UraniumModItems.INSULATEDURANIUM.get());
				tabData.accept(UraniumModItems.ENRICHED_URANIUM_ARMOR_ARMOR_HELMET.get());
				tabData.accept(UraniumModItems.ENRICHED_URANIUM_ARMOR_ARMOR_CHESTPLATE.get());
				tabData.accept(UraniumModItems.ENRICHED_URANIUM_ARMOR_ARMOR_LEGGINGS.get());
				tabData.accept(UraniumModItems.ENRICHED_URANIUM_ARMOR_ARMOR_BOOTS.get());
				tabData.accept(UraniumModBlocks.WINDTURBINE.get().asItem());
				tabData.accept(UraniumModBlocks.COOLANTPIPE.get().asItem());
				tabData.accept(UraniumModBlocks.WATERPUMP.get().asItem());
				tabData.accept(UraniumModItems.PROSSESOR.get());
				tabData.accept(UraniumModItems.RANDOM_ACCES_MEMORY.get());
				tabData.accept(UraniumModItems.SILICON.get());
				tabData.accept(UraniumModItems.CRYSTALSTAG_SPAWN_EGG.get());
				tabData.accept(UraniumModItems.THORIUMBOSS_SPAWN_EGG.get());
				tabData.accept(UraniumModItems.MOTHERBOARD.get());
				tabData.accept(UraniumModItems.CENTRALUNIT.get());
				tabData.accept(UraniumModItems.DRAM.get());
				tabData.accept(UraniumModItems.ENGRAVINGTOOL.get());
				tabData.accept(UraniumModItems.THORIUMSOLUTION.get());
				tabData.accept(UraniumModBlocks.THORIUMORE_DEEPSLATE.get().asItem());
				tabData.accept(UraniumModItems.THORIUMOXIDE.get());
				tabData.accept(UraniumModItems.RAWTHORIUM.get());
				tabData.accept(UraniumModBlocks.LEACHINGVAT.get().asItem());
				tabData.accept(UraniumModBlocks.METALLURGICALFURNACE.get().asItem());
				tabData.accept(UraniumModBlocks.THORIUMBLOCK.get().asItem());
				tabData.accept(UraniumModBlocks.THORIUMORE.get().asItem());
				tabData.accept(UraniumModItems.THORIUMINGOT.get());
				tabData.accept(UraniumModItems.THORIUM_ARMOR_HELMET.get());
				tabData.accept(UraniumModItems.THORIUM_ARMOR_CHESTPLATE.get());
				tabData.accept(UraniumModItems.THORIUM_ARMOR_LEGGINGS.get());
				tabData.accept(UraniumModItems.THORIUM_ARMOR_BOOTS.get());
				tabData.accept(UraniumModBlocks.PRECIPITATIONDRYER.get().asItem());
				tabData.accept(UraniumModBlocks.MONAZITESAND.get().asItem());
				tabData.accept(UraniumModItems.THORIUMCONCENTRATE.get());
				tabData.accept(UraniumModBlocks.THORIUMGRINDER.get().asItem());
				tabData.accept(UraniumModItems.LEACHINGREAGENT.get());
				tabData.accept(UraniumModBlocks.TELEPORTEUR.get().asItem());
				tabData.accept(UraniumModBlocks.SHAPER.get().asItem());
				tabData.accept(UraniumModItems.STEEL_GEAR.get());
				tabData.accept(UraniumModItems.ELECTRIC_MOTOR.get());
				tabData.accept(UraniumModItems.STEEL_PLATE.get());
				tabData.accept(UraniumModItems.COPPER_COIL.get());
				tabData.accept(UraniumModItems.CIRCUIT_BOARD.get());
				tabData.accept(UraniumModItems.CONTROL_UNIT.get());
				tabData.accept(UraniumModItems.RADIATION_SHIELD.get());
				tabData.accept(UraniumModItems.LEAD_PLATE.get());
				tabData.accept(UraniumModItems.HEAT_SINK.get());
				tabData.accept(UraniumModItems.CAPACITOR.get());
				tabData.accept(UraniumModItems.MACHINE_CASING.get());
				tabData.accept(UraniumModItems.HYDRAULIC_PISTON.get());
				tabData.accept(UraniumModItems.VAELKOR_SPAWN_EGG.get());
				tabData.accept(UraniumModItems.VAELKOR_GREATSWORD.get());
				tabData.accept(UraniumModItems.FUSION_BEACON.get());
				tabData.accept(UraniumModItems.MELTDOWN_SIGIL.get());
				tabData.accept(UraniumModItems.SLEEPING_CORE.get());
				tabData.accept(UraniumModBlocks.CRITICAL_ASSEMBLY.get().asItem());
				tabData.accept(UraniumModItems.DEMON_CORE_SPAWN_EGG.get());
				tabData.accept(UraniumModItems.SLOTIN_SCREWDRIVER.get());
			}).withTabsBefore(RADIUMCREATIVETAB.getId()).build());
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> POLONIUM = REGISTRY.register("polonium",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.uranium.polonium")).icon(() -> new ItemStack(UraniumModItems.PLUTONIUMCORE.get())).displayItems((parameters, tabData) -> {
				tabData.accept(UraniumModItems.COOLEDSPENTFUELROD.get());
				tabData.accept(UraniumModItems.NITRICACID.get());
				tabData.accept(UraniumModItems.TBPSOLVENT.get());
				tabData.accept(UraniumModItems.OXALICACID.get());
				tabData.accept(UraniumModItems.PLUTONIUMNITRATE.get());
				tabData.accept(UraniumModItems.FISSIONWASTE.get());
				tabData.accept(UraniumModItems.PLUTONIUMDIOXIDE.get());
				tabData.accept(UraniumModItems.MOXFUELROD.get());
				tabData.accept(UraniumModItems.PLUTONIUMCORE.get());
				tabData.accept(UraniumModBlocks.COOLINGPOOL.get().asItem());
				tabData.accept(UraniumModBlocks.REPROCESSINGPLANT.get().asItem());
				tabData.accept(UraniumModBlocks.CALCINATIONFURNACE.get().asItem());
				tabData.accept(UraniumModBlocks.PLUTONIUMBLOCK.get().asItem());
				tabData.accept(UraniumModItems.PURIFIEDPLUTONIUM.get());
				tabData.accept(UraniumModBlocks.PLUTONIUMPURIFIER.get().asItem());
				tabData.accept(UraniumModItems.MOXPELLET.get());
				tabData.accept(UraniumModBlocks.MOXFABRICATOR.get().asItem());
				tabData.accept(UraniumModItems.PLUTONIUMCOMPONENT.get());
				tabData.accept(UraniumModItems.PLUTONIUMINGOT.get());
				tabData.accept(UraniumModItems.URANIUMDIOXIDE.get());
				tabData.accept(UraniumModBlocks.PLUTONIUMFOUNDRY.get().asItem());
			}).withTabsBefore(URANIUMCREATIVETAB.getId()).build());
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> URANIUMSTORAGE = REGISTRY.register("uraniumstorage",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.uranium.uraniumstorage")).icon(() -> new ItemStack(UraniumModBlocks.STORAGE_TERMINAL.get())).displayItems((parameters, tabData) -> {
				tabData.accept(UraniumModItems.ITEM_CELL_64K.get());
				tabData.accept(UraniumModBlocks.STORAGE_CABLE.get().asItem());
				tabData.accept(UraniumModBlocks.STORAGE_DRIVE.get().asItem());
				tabData.accept(UraniumModBlocks.CELL_WORKBENCH.get().asItem());
				tabData.accept(UraniumModBlocks.IO_PORT.get().asItem());
				tabData.accept(UraniumModItems.WIRELESS_TERMINAL.get());
				tabData.accept(UraniumModItems.ITEM_CELL_4K.get());
				tabData.accept(UraniumModItems.RANGE_CARD.get());
				tabData.accept(UraniumModBlocks.WIRELESS_ACCESS_POINT.get().asItem());
				tabData.accept(UraniumModItems.FLUID_CELL_16K.get());
				tabData.accept(UraniumModBlocks.STORAGE_CONTROLLER.get().asItem());
				tabData.accept(UraniumModBlocks.IMPORT_BUS.get().asItem());
				tabData.accept(UraniumModItems.NETWORK_TOOL.get());
				tabData.accept(UraniumModItems.EQUAL_DISTRIBUTION_CARD.get());
				tabData.accept(UraniumModBlocks.STORAGE_BUS.get().asItem());
				tabData.accept(UraniumModItems.ITEM_CELL_16K.get());
				tabData.accept(UraniumModBlocks.EXPORT_BUS.get().asItem());
				tabData.accept(UraniumModItems.ITEM_CELL_1K.get());
				tabData.accept(UraniumModItems.FLUID_CELL_1K.get());
				tabData.accept(UraniumModBlocks.STORAGE_TERMINAL.get().asItem());
				tabData.accept(UraniumModItems.OVERFLOW_CARD.get());
				tabData.accept(UraniumModItems.FLUID_CELL_4K.get());
				tabData.accept(UraniumModItems.ENCODED_PATTERN.get());
				tabData.accept(UraniumModBlocks.CRAFTING_ASSEMBLER.get().asItem());
				tabData.accept(UraniumModItems.BLANK_PATTERN.get());
				tabData.accept(UraniumModBlocks.PATTERN_ENCODER.get().asItem());
			}).withTabsBefore(POLONIUM.getId()).build());
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> PLASTICCREATIVETAB = REGISTRY.register("plasticcreativetab",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.uranium.plasticcreativetab")).icon(() -> new ItemStack(UraniumModItems.PLASTICSHEET.get())).displayItems((parameters, tabData) -> {
				tabData.accept(UraniumModBlocks.POLYMERIZATIONREACTOR.get().asItem());
				tabData.accept(UraniumModItems.HAZMAT_SUIT_HELMET.get());
				tabData.accept(UraniumModItems.HAZMAT_SUIT_CHESTPLATE.get());
				tabData.accept(UraniumModItems.HAZMAT_SUIT_LEGGINGS.get());
				tabData.accept(UraniumModItems.HAZMAT_SUIT_BOOTS.get());
				tabData.accept(UraniumModItems.POLYMERIZATIONCATALYST.get());
				tabData.accept(UraniumModItems.ETHYLENE.get());
				tabData.accept(UraniumModBlocks.OILSAND.get().asItem());
				tabData.accept(UraniumModItems.HEAVYRESIDUE.get());
				tabData.accept(UraniumModBlocks.PLASTICBLOCK.get().asItem());
				tabData.accept(UraniumModItems.NAPHTHA.get());
				tabData.accept(UraniumModItems.BITUMEN.get());
				tabData.accept(UraniumModBlocks.ASPHALT.get().asItem());
				tabData.accept(UraniumModItems.PLASTICSHEET.get());
				tabData.accept(UraniumModBlocks.STEAMCRACKER.get().asItem());
				tabData.accept(UraniumModItems.GEIGERCOUNTER.get());
				tabData.accept(UraniumModBlocks.HOTWATEREXTRACTOR.get().asItem());
				tabData.accept(UraniumModBlocks.DISTILLATIONCOLUMN.get().asItem());
				tabData.accept(UraniumModItems.PEPELLETS.get());
			}).withTabsBefore(URANIUMSTORAGE.getId()).build());
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> POLONIUMCREATIVETAB = REGISTRY.register("poloniumcreativetab",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.uranium.poloniumcreativetab")).icon(() -> new ItemStack(UraniumModItems.POLONIUMINGOT.get())).displayItems((parameters, tabData) -> {
				tabData.accept(UraniumModItems.POLONIUM_HOE.get());
				tabData.accept(UraniumModItems.POLONIUMPLATEDCOPPER.get());
				tabData.accept(UraniumModItems.POLONIUMNITRATE.get());
				tabData.accept(UraniumModItems.POLONIUM_SHOVEL.get());
				tabData.accept(UraniumModItems.POLONIUM_PICKAXE.get());
				tabData.accept(UraniumModBlocks.SUBLIMATIONFURNACE.get().asItem());
				tabData.accept(UraniumModItems.BISMUTHINGOT.get());
				tabData.accept(UraniumModBlocks.POLONIUMDISSOLVER.get().asItem());
				tabData.accept(UraniumModItems.BISMUTHTARGET.get());
				tabData.accept(UraniumModBlocks.BISMUTHINITEORE_DEEPSLATE.get().asItem());
				tabData.accept(UraniumModBlocks.DEPOSITIONCELL.get().asItem());
				tabData.accept(UraniumModBlocks.IRRADIATIONCHANNEL.get().asItem());
				tabData.accept(UraniumModItems.POLONIUM_SWORD.get());
				tabData.accept(UraniumModItems.IRRADIATEDTARGET.get());
				tabData.accept(UraniumModItems.POLONIUMINGOT.get());
				tabData.accept(UraniumModItems.RAWBISMUTH.get());
				tabData.accept(UraniumModItems.POLONIUM_AXE.get());
				tabData.accept(UraniumModBlocks.POLONIUMBLOCK.get().asItem());
				tabData.accept(UraniumModItems.POLONIUM_ARMOR_HELMET.get());
				tabData.accept(UraniumModItems.POLONIUM_ARMOR_CHESTPLATE.get());
				tabData.accept(UraniumModItems.POLONIUM_ARMOR_LEGGINGS.get());
				tabData.accept(UraniumModItems.POLONIUM_ARMOR_BOOTS.get());
				tabData.accept(UraniumModBlocks.BISMUTHINITEORE.get().asItem());
			}).withTabsBefore(PLASTICCREATIVETAB.getId()).build());
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> WEAPONSCREATIVETAB = REGISTRY.register("weaponscreativetab",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.uranium.weaponscreativetab")).icon(() -> new ItemStack(UraniumModItems.AK47.get())).displayItems((parameters, tabData) -> {
				tabData.accept(UraniumModItems.GLOCK17.get());
				tabData.accept(UraniumModItems.AK47.get());
				tabData.accept(UraniumModItems.SHOTGUN.get());
				tabData.accept(UraniumModItems.AMMO_9MM.get());
				tabData.accept(UraniumModItems.AMMO_762.get());
				tabData.accept(UraniumModItems.AMMO_12G.get());
				tabData.accept(UraniumModItems.RED_DOT_SIGHT.get());
				tabData.accept(UraniumModItems.SILENCER_9MM.get());
				tabData.accept(UraniumModItems.EXTENDED_MAGAZINE_9MM.get());
			}).withTabsBefore(POLONIUMCREATIVETAB.getId()).build());

	@SubscribeEvent
	public static void buildTabContentsVanilla(BuildCreativeModeTabContentsEvent tabData) {
		if (tabData.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
			tabData.accept(UraniumModItems.POISSONCHATTE_SPAWN_EGG.get());
		} else if (tabData.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
			tabData.accept(UraniumModItems.URANIUM_PICKAXE.get());
			tabData.accept(UraniumModItems.URANIUM_AXE.get());
			tabData.accept(UraniumModItems.URANIUM_SHOVEL.get());
			tabData.accept(UraniumModItems.URANIUM_HOE.get());
		} else if (tabData.getTabKey() == CreativeModeTabs.COMBAT) {
			tabData.accept(UraniumModItems.URANIUM_SWORD.get());
		}
	}
}