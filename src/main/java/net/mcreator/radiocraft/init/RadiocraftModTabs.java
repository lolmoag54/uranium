/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.radiocraft.init;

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

import net.mcreator.radiocraft.RadiocraftMod;

@EventBusSubscriber
public class RadiocraftModTabs {
	public static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RadiocraftMod.MODID);
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> PLASTICCREATIVETAB = REGISTRY.register("plasticcreativetab",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.radiocraft.plasticcreativetab")).icon(() -> new ItemStack(RadiocraftModItems.PLASTICSHEET.get())).displayItems((parameters, tabData) -> {
				tabData.accept(RadiocraftModItems.BITUMEN.get());
				tabData.accept(RadiocraftModItems.NAPHTHA.get());
				tabData.accept(RadiocraftModItems.HEAVYRESIDUE.get());
				tabData.accept(RadiocraftModItems.ETHYLENE.get());
				tabData.accept(RadiocraftModItems.POLYMERIZATIONCATALYST.get());
				tabData.accept(RadiocraftModItems.PEPELLETS.get());
				tabData.accept(RadiocraftModItems.PLASTICSHEET.get());
				tabData.accept(RadiocraftModItems.GEIGERCOUNTER.get());
				tabData.accept(RadiocraftModBlocks.OILSAND.get().asItem());
				tabData.accept(RadiocraftModBlocks.ASPHALT.get().asItem());
				tabData.accept(RadiocraftModBlocks.PLASTICBLOCK.get().asItem());
				tabData.accept(RadiocraftModBlocks.HOTWATEREXTRACTOR.get().asItem());
				tabData.accept(RadiocraftModBlocks.DISTILLATIONCOLUMN.get().asItem());
				tabData.accept(RadiocraftModBlocks.STEAMCRACKER.get().asItem());
				tabData.accept(RadiocraftModBlocks.POLYMERIZATIONREACTOR.get().asItem());
				tabData.accept(RadiocraftModItems.HAZMAT_SUIT_HELMET.get());
				tabData.accept(RadiocraftModItems.HAZMAT_SUIT_CHESTPLATE.get());
				tabData.accept(RadiocraftModItems.HAZMAT_SUIT_LEGGINGS.get());
				tabData.accept(RadiocraftModItems.HAZMAT_SUIT_BOOTS.get());
			}).build());
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> URANIUMSTORAGE = REGISTRY.register("uraniumstorage",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.radiocraft.uraniumstorage")).icon(() -> new ItemStack(RadiocraftModBlocks.STORAGE_TERMINAL.get())).displayItems((parameters, tabData) -> {
				tabData.accept(RadiocraftModBlocks.STORAGE_CONTROLLER.get().asItem());
				tabData.accept(RadiocraftModBlocks.STORAGE_DRIVE.get().asItem());
				tabData.accept(RadiocraftModBlocks.STORAGE_TERMINAL.get().asItem());
				tabData.accept(RadiocraftModBlocks.IMPORT_BUS.get().asItem());
				tabData.accept(RadiocraftModBlocks.EXPORT_BUS.get().asItem());
				tabData.accept(RadiocraftModBlocks.STORAGE_BUS.get().asItem());
				tabData.accept(RadiocraftModBlocks.CELL_WORKBENCH.get().asItem());
				tabData.accept(RadiocraftModBlocks.IO_PORT.get().asItem());
				tabData.accept(RadiocraftModBlocks.WIRELESS_ACCESS_POINT.get().asItem());
				tabData.accept(RadiocraftModBlocks.STORAGE_CABLE.get().asItem());
				tabData.accept(RadiocraftModItems.ITEM_CELL_1K.get());
				tabData.accept(RadiocraftModItems.ITEM_CELL_4K.get());
				tabData.accept(RadiocraftModItems.ITEM_CELL_16K.get());
				tabData.accept(RadiocraftModItems.ITEM_CELL_64K.get());
				tabData.accept(RadiocraftModItems.FLUID_CELL_1K.get());
				tabData.accept(RadiocraftModItems.FLUID_CELL_4K.get());
				tabData.accept(RadiocraftModItems.FLUID_CELL_16K.get());
				tabData.accept(RadiocraftModItems.EQUAL_DISTRIBUTION_CARD.get());
				tabData.accept(RadiocraftModItems.OVERFLOW_CARD.get());
				tabData.accept(RadiocraftModItems.RANGE_CARD.get());
				tabData.accept(RadiocraftModItems.WIRELESS_TERMINAL.get());
				tabData.accept(RadiocraftModItems.NETWORK_TOOL.get());
				tabData.accept(RadiocraftModItems.ENCODED_PATTERN.get());
				tabData.accept(RadiocraftModBlocks.CRAFTING_ASSEMBLER.get().asItem());
				tabData.accept(RadiocraftModItems.BLANK_PATTERN.get());
				tabData.accept(RadiocraftModBlocks.PATTERN_ENCODER.get().asItem());
			}).withTabsBefore(PLASTICCREATIVETAB.getId()).build());
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> RADIUMCREATIVETAB = REGISTRY.register("radiumcreativetab",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.radiocraft.radiumcreativetab")).icon(() -> new ItemStack(RadiocraftModItems.PENCHBLENDE.get())).displayItems((parameters, tabData) -> {
				tabData.accept(RadiocraftModItems.INVALIDRADIFEROUSCAPSULE.get());
				tabData.accept(RadiocraftModItems.PENCHBLENDE.get());
				tabData.accept(RadiocraftModBlocks.SPLITTER.get().asItem());
				tabData.accept(RadiocraftModItems.PITCHBLENDECONCENTRATE.get());
				tabData.accept(RadiocraftModItems.POWDEREDFERTILIZEDSOIL.get());
				tabData.accept(RadiocraftModItems.ROCHESTERIL.get());
				tabData.accept(RadiocraftModBlocks.CLOSEDINDUSTRIALPROCESSINGUNIT.get().asItem());
				tabData.accept(RadiocraftModBlocks.CRYSTALLIZER.get().asItem());
				tabData.accept(RadiocraftModItems.RADIFEROUSCRYSTAL.get());
				tabData.accept(RadiocraftModItems.EMPTYVIAL.get());
				tabData.accept(RadiocraftModItems.WATERVIAL.get());
				tabData.accept(RadiocraftModItems.STERILIZED_WATER_VIAL.get());
				tabData.accept(RadiocraftModItems.RADIFEROUSCONCENTRATE.get());
				tabData.accept(RadiocraftModItems.LIQUIFIED_RADIFEROUSCENCENTRATE.get());
				tabData.accept(RadiocraftModItems.CRYSTALISERBASE.get());
				tabData.accept(RadiocraftModItems.EMPTYCAPSULE.get());
				tabData.accept(RadiocraftModItems.RDIDEROUSCAPSULE.get());
				tabData.accept(RadiocraftModItems.RADIFEROUSCAPSULEANALYSED.get());
				tabData.accept(RadiocraftModBlocks.ENCAPSULATINGUNIT.get().asItem());
				tabData.accept(RadiocraftModBlocks.XR_FANALYSER.get().asItem());
				tabData.accept(RadiocraftModItems.RAWRADIUMORE.get());
			}).withTabsBefore(URANIUMSTORAGE.getId()).build());
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> URANIUMCREATIVETAB = REGISTRY.register("uraniumcreativetab",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.radiocraft.uraniumcreativetab")).icon(() -> new ItemStack(RadiocraftModItems.ENRICHEDURANIUM.get())).displayItems((parameters, tabData) -> {
				tabData.accept(RadiocraftModItems.STEEL.get());
				tabData.accept(RadiocraftModBlocks.CENTRIFUGE.get().asItem());
				tabData.accept(RadiocraftModItems.DEPLETEDURANIUM.get());
				tabData.accept(RadiocraftModItems.ENRICHEDURANIUM.get());
				tabData.accept(RadiocraftModItems.YELLOWCAKE.get());
				tabData.accept(RadiocraftModItems.SULFURICACID_BUCKET.get());
				tabData.accept(RadiocraftModBlocks.RAWURANIUM.get().asItem());
				tabData.accept(RadiocraftModItems.FLUORIDE.get());
				tabData.accept(RadiocraftModItems.LINGOTDEPLOMB.get());
				tabData.accept(RadiocraftModItems.PEPITEDEPLOMB.get());
				tabData.accept(RadiocraftModBlocks.BLOCKDEPLOMB.get().asItem());
				tabData.accept(RadiocraftModBlocks.GROSSEBATTERIE.get().asItem());
				tabData.accept(RadiocraftModBlocks.SOLARPANEL.get().asItem());
				tabData.accept(RadiocraftModBlocks.CABLE.get().asItem());
				tabData.accept(RadiocraftModBlocks.RAWURANIUM_DEEPSLATE.get().asItem());
				tabData.accept(RadiocraftModItems.FUELROD.get());
				tabData.accept(RadiocraftModItems.SPENTFUELROD.get());
				tabData.accept(RadiocraftModBlocks.CRUSHER.get().asItem());
				tabData.accept(RadiocraftModBlocks.REACTOR.get().asItem());
				tabData.accept(RadiocraftModItems.CRUCHED_RAWURANIUM.get());
				tabData.accept(RadiocraftModItems.RADIOACTIVEWASTELAND.get());
				tabData.accept(RadiocraftModBlocks.FLUORITE_ORE.get().asItem());
				tabData.accept(RadiocraftModBlocks.DEEPSLATE_FLUORITE_ORE.get().asItem());
				tabData.accept(RadiocraftModItems.URANIUMHEXAFLUORIDE.get());
				tabData.accept(RadiocraftModItems.FLUOR.get());
				tabData.accept(RadiocraftModItems.STEEL_HAMMER.get());
				tabData.accept(RadiocraftModItems.URANIUMPELLET.get());
				tabData.accept(RadiocraftModItems.ZICRONIUM.get());
				tabData.accept(RadiocraftModItems.ZICRON.get());
				tabData.accept(RadiocraftModBlocks.ZICRON_ORE.get().asItem());
				tabData.accept(RadiocraftModBlocks.REINFORCEDCONCRETE.get().asItem());
				tabData.accept(RadiocraftModBlocks.LEADCRAFTINGTABLE.get().asItem());
				tabData.accept(RadiocraftModBlocks.LEADORE.get().asItem());
				tabData.accept(RadiocraftModItems.URANIUM_ARMOR_HELMET.get());
				tabData.accept(RadiocraftModItems.URANIUM_ARMOR_CHESTPLATE.get());
				tabData.accept(RadiocraftModItems.URANIUM_ARMOR_LEGGINGS.get());
				tabData.accept(RadiocraftModItems.URANIUM_ARMOR_BOOTS.get());
				tabData.accept(RadiocraftModItems.INSULATEDURANIUM.get());
				tabData.accept(RadiocraftModItems.ENRICHED_URANIUM_ARMOR_ARMOR_HELMET.get());
				tabData.accept(RadiocraftModItems.ENRICHED_URANIUM_ARMOR_ARMOR_CHESTPLATE.get());
				tabData.accept(RadiocraftModItems.ENRICHED_URANIUM_ARMOR_ARMOR_LEGGINGS.get());
				tabData.accept(RadiocraftModItems.ENRICHED_URANIUM_ARMOR_ARMOR_BOOTS.get());
				tabData.accept(RadiocraftModBlocks.WINDTURBINE.get().asItem());
				tabData.accept(RadiocraftModBlocks.COOLANTPIPE.get().asItem());
				tabData.accept(RadiocraftModBlocks.WATERPUMP.get().asItem());
				tabData.accept(RadiocraftModItems.PROSSESOR.get());
				tabData.accept(RadiocraftModItems.RANDOM_ACCES_MEMORY.get());
				tabData.accept(RadiocraftModItems.SILICON.get());
				tabData.accept(RadiocraftModItems.CRYSTALSTAG_SPAWN_EGG.get());
				tabData.accept(RadiocraftModItems.THORIUMBOSS_SPAWN_EGG.get());
				tabData.accept(RadiocraftModItems.MOTHERBOARD.get());
				tabData.accept(RadiocraftModItems.CENTRALUNIT.get());
				tabData.accept(RadiocraftModItems.DRAM.get());
				tabData.accept(RadiocraftModItems.ENGRAVINGTOOL.get());
				tabData.accept(RadiocraftModItems.RAWTHORIUM.get());
				tabData.accept(RadiocraftModItems.THORIUMCONCENTRATE.get());
				tabData.accept(RadiocraftModItems.LEACHINGREAGENT.get());
				tabData.accept(RadiocraftModItems.THORIUMSOLUTION.get());
				tabData.accept(RadiocraftModItems.THORIUMOXIDE.get());
				tabData.accept(RadiocraftModItems.THORIUMINGOT.get());
				tabData.accept(RadiocraftModBlocks.THORIUMORE.get().asItem());
				tabData.accept(RadiocraftModBlocks.THORIUMORE_DEEPSLATE.get().asItem());
				tabData.accept(RadiocraftModBlocks.MONAZITESAND.get().asItem());
				tabData.accept(RadiocraftModBlocks.THORIUMBLOCK.get().asItem());
				tabData.accept(RadiocraftModItems.THORIUM_ARMOR_HELMET.get());
				tabData.accept(RadiocraftModItems.THORIUM_ARMOR_CHESTPLATE.get());
				tabData.accept(RadiocraftModItems.THORIUM_ARMOR_LEGGINGS.get());
				tabData.accept(RadiocraftModItems.THORIUM_ARMOR_BOOTS.get());
				tabData.accept(RadiocraftModBlocks.THORIUMGRINDER.get().asItem());
				tabData.accept(RadiocraftModBlocks.LEACHINGVAT.get().asItem());
				tabData.accept(RadiocraftModBlocks.PRECIPITATIONDRYER.get().asItem());
				tabData.accept(RadiocraftModBlocks.METALLURGICALFURNACE.get().asItem());
				tabData.accept(RadiocraftModBlocks.TELEPORTEUR.get().asItem());
				tabData.accept(RadiocraftModBlocks.SHAPER.get().asItem());
			}).withTabsBefore(RADIUMCREATIVETAB.getId()).build());
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> POLONIUM = REGISTRY.register("polonium",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.radiocraft.polonium")).icon(() -> new ItemStack(RadiocraftModItems.PLUTONIUMCORE.get())).displayItems((parameters, tabData) -> {
				tabData.accept(RadiocraftModItems.COOLEDSPENTFUELROD.get());
				tabData.accept(RadiocraftModItems.NITRICACID.get());
				tabData.accept(RadiocraftModItems.TBPSOLVENT.get());
				tabData.accept(RadiocraftModItems.OXALICACID.get());
				tabData.accept(RadiocraftModItems.PLUTONIUMNITRATE.get());
				tabData.accept(RadiocraftModItems.FISSIONWASTE.get());
				tabData.accept(RadiocraftModItems.PLUTONIUMDIOXIDE.get());
				tabData.accept(RadiocraftModItems.MOXFUELROD.get());
				tabData.accept(RadiocraftModItems.PLUTONIUMCORE.get());
				tabData.accept(RadiocraftModBlocks.COOLINGPOOL.get().asItem());
				tabData.accept(RadiocraftModBlocks.REPROCESSINGPLANT.get().asItem());
				tabData.accept(RadiocraftModBlocks.CALCINATIONFURNACE.get().asItem());
			}).withTabsBefore(URANIUMCREATIVETAB.getId()).build());
	public static final DeferredHolder<CreativeModeTab, CreativeModeTab> POLONIUMCREATIVETAB = REGISTRY.register("poloniumcreativetab",
			() -> CreativeModeTab.builder().title(Component.translatable("item_group.radiocraft.poloniumcreativetab")).icon(() -> new ItemStack(RadiocraftModItems.POLONIUMINGOT.get())).displayItems((parameters, tabData) -> {
				tabData.accept(RadiocraftModBlocks.DEPOSITIONCELL.get().asItem());
				tabData.accept(RadiocraftModItems.POLONIUM_HOE.get());
				tabData.accept(RadiocraftModBlocks.IRRADIATIONCHANNEL.get().asItem());
				tabData.accept(RadiocraftModItems.POLONIUMPLATEDCOPPER.get());
				tabData.accept(RadiocraftModItems.POLONIUM_SWORD.get());
				tabData.accept(RadiocraftModItems.POLONIUMNITRATE.get());
				tabData.accept(RadiocraftModItems.POLONIUM_SHOVEL.get());
				tabData.accept(RadiocraftModItems.IRRADIATEDTARGET.get());
				tabData.accept(RadiocraftModItems.POLONIUMINGOT.get());
				tabData.accept(RadiocraftModItems.POLONIUM_PICKAXE.get());
				tabData.accept(RadiocraftModBlocks.SUBLIMATIONFURNACE.get().asItem());
				tabData.accept(RadiocraftModItems.BISMUTHINGOT.get());
				tabData.accept(RadiocraftModItems.RAWBISMUTH.get());
				tabData.accept(RadiocraftModItems.POLONIUM_AXE.get());
				tabData.accept(RadiocraftModBlocks.POLONIUMBLOCK.get().asItem());
				tabData.accept(RadiocraftModBlocks.POLONIUMDISSOLVER.get().asItem());
				tabData.accept(RadiocraftModItems.POLONIUM_ARMOR_HELMET.get());
				tabData.accept(RadiocraftModItems.POLONIUM_ARMOR_CHESTPLATE.get());
				tabData.accept(RadiocraftModItems.POLONIUM_ARMOR_LEGGINGS.get());
				tabData.accept(RadiocraftModItems.POLONIUM_ARMOR_BOOTS.get());
				tabData.accept(RadiocraftModBlocks.BISMUTHINITEORE.get().asItem());
				tabData.accept(RadiocraftModItems.BISMUTHTARGET.get());
				tabData.accept(RadiocraftModBlocks.BISMUTHINITEORE_DEEPSLATE.get().asItem());
			}).withTabsBefore(POLONIUM.getId()).build());

	@SubscribeEvent
	public static void buildTabContentsVanilla(BuildCreativeModeTabContentsEvent tabData) {
		if (tabData.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
			tabData.accept(RadiocraftModItems.POISSONCHATTE_SPAWN_EGG.get());
		} else if (tabData.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
			tabData.accept(RadiocraftModItems.URANIUM_PICKAXE.get());
			tabData.accept(RadiocraftModItems.URANIUM_AXE.get());
			tabData.accept(RadiocraftModItems.URANIUM_SHOVEL.get());
			tabData.accept(RadiocraftModItems.URANIUM_HOE.get());
		} else if (tabData.getTabKey() == CreativeModeTabs.COMBAT) {
			tabData.accept(RadiocraftModItems.URANIUM_SWORD.get());
		}
	}
}