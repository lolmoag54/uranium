/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.uranium.init;

import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.BuiltInRegistries;

import net.mcreator.uranium.block.entity.*;
import net.mcreator.uranium.UraniumMod;

@EventBusSubscriber
public class UraniumModBlockEntities {
	public static final DeferredRegister<BlockEntityType<?>> REGISTRY = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, UraniumMod.MODID);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IrradiationchannelBlockEntity>> IRRADIATIONCHANNEL = register("irradiationchannel", UraniumModBlocks.IRRADIATIONCHANNEL, IrradiationchannelBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PoloniumdissolverBlockEntity>> POLONIUMDISSOLVER = register("poloniumdissolver", UraniumModBlocks.POLONIUMDISSOLVER, PoloniumdissolverBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<DepositioncellBlockEntity>> DEPOSITIONCELL = register("depositioncell", UraniumModBlocks.DEPOSITIONCELL, DepositioncellBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SublimationfurnaceBlockEntity>> SUBLIMATIONFURNACE = register("sublimationfurnace", UraniumModBlocks.SUBLIMATIONFURNACE, SublimationfurnaceBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StorageControllerBlockEntity>> STORAGE_CONTROLLER = register("storage_controller", UraniumModBlocks.STORAGE_CONTROLLER, StorageControllerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StorageDriveBlockEntity>> STORAGE_DRIVE = register("storage_drive", UraniumModBlocks.STORAGE_DRIVE, StorageDriveBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ImportBusBlockEntity>> IMPORT_BUS = register("import_bus", UraniumModBlocks.IMPORT_BUS, ImportBusBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ExportBusBlockEntity>> EXPORT_BUS = register("export_bus", UraniumModBlocks.EXPORT_BUS, ExportBusBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StorageBusBlockEntity>> STORAGE_BUS = register("storage_bus", UraniumModBlocks.STORAGE_BUS, StorageBusBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CellWorkbenchBlockEntity>> CELL_WORKBENCH = register("cell_workbench", UraniumModBlocks.CELL_WORKBENCH, CellWorkbenchBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IoPortBlockEntity>> IO_PORT = register("io_port", UraniumModBlocks.IO_PORT, IoPortBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WirelessAccessPointBlockEntity>> WIRELESS_ACCESS_POINT = register("wireless_access_point", UraniumModBlocks.WIRELESS_ACCESS_POINT, WirelessAccessPointBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CentrifugeBlockEntity>> CENTRIFUGE = register("centrifuge", UraniumModBlocks.CENTRIFUGE, CentrifugeBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GrossebatterieBlockEntity>> GROSSEBATTERIE = register("grossebatterie", UraniumModBlocks.GROSSEBATTERIE, GrossebatterieBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SolarpanelBlockEntity>> SOLARPANEL = register("solarpanel", UraniumModBlocks.SOLARPANEL, SolarpanelBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableBlockEntity>> CABLE = register("cable", UraniumModBlocks.CABLE, CableBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableEBlockEntity>> CABLE_E = register("cable_e", UraniumModBlocks.CABLE_E, CableEBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableIBlockEntity>> CABLE_I = register("cable_i", UraniumModBlocks.CABLE_I, CableIBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableLBlockEntity>> CABLE_L = register("cable_l", UraniumModBlocks.CABLE_L, CableLBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableLCBlockEntity>> CABLE_LC = register("cable_lc", UraniumModBlocks.CABLE_LC, CableLCBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableLCCBlockEntity>> CABLE_LCC = register("cable_lcc", UraniumModBlocks.CABLE_LCC, CableLCCBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableLTBlockEntity>> CABLE_LT = register("cable_lt", UraniumModBlocks.CABLE_LT, CableLTBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableLTCBlockEntity>> CABLE_LTC = register("cable_ltc", UraniumModBlocks.CABLE_LTC, CableLTCBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableTBlockEntity>> CABLE_T = register("cable_t", UraniumModBlocks.CABLE_T, CableTBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableTCBlockEntity>> CABLE_TC = register("cable_tc", UraniumModBlocks.CABLE_TC, CableTCBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableTXBlockEntity>> CABLE_TX = register("cable_tx", UraniumModBlocks.CABLE_TX, CableTXBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableTXCBlockEntity>> CABLE_TXC = register("cable_txc", UraniumModBlocks.CABLE_TXC, CableTXCBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableTXCCBlockEntity>> CABLE_TXCC = register("cable_txcc", UraniumModBlocks.CABLE_TXCC, CableTXCCBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableXBlockEntity>> CABLE_X = register("cable_x", UraniumModBlocks.CABLE_X, CableXBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableXCBlockEntity>> CABLE_XC = register("cable_xc", UraniumModBlocks.CABLE_XC, CableXCBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableFBlockEntity>> CABLE_F = register("cable_f", UraniumModBlocks.CABLE_F, CableFBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CableSBlockEntity>> CABLE_S = register("cable_s", UraniumModBlocks.CABLE_S, CableSBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrusherBlockEntity>> CRUSHER = register("crusher", UraniumModBlocks.CRUSHER, CrusherBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ReactorBlockEntity>> REACTOR = register("reactor", UraniumModBlocks.REACTOR, ReactorBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LeadcraftingtableBlockEntity>> LEADCRAFTINGTABLE = register("leadcraftingtable", UraniumModBlocks.LEADCRAFTINGTABLE, LeadcraftingtableBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WindturbineBlockEntity>> WINDTURBINE = register("windturbine", UraniumModBlocks.WINDTURBINE, WindturbineBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolantpipeBlockEntity>> COOLANTPIPE = register("coolantpipe", UraniumModBlocks.COOLANTPIPE, CoolantpipeBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolantpipeEBlockEntity>> COOLANTPIPEE = register("coolantpipee", UraniumModBlocks.COOLANTPIPEE, CoolantpipeEBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolantpipeIBlockEntity>> COOLANTPIPEI = register("coolantpipei", UraniumModBlocks.COOLANTPIPEI, CoolantpipeIBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolantpipeLBlockEntity>> COOLANTPIPEL = register("coolantpipel", UraniumModBlocks.COOLANTPIPEL, CoolantpipeLBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolantpipeLCBlockEntity>> COOLANTPIPELC = register("coolantpipelc", UraniumModBlocks.COOLANTPIPELC, CoolantpipeLCBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolantpipeLCCBlockEntity>> COOLANTPIPELCC = register("coolantpipelcc", UraniumModBlocks.COOLANTPIPELCC, CoolantpipeLCCBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolantpipeLTBlockEntity>> COOLANTPIPELT = register("coolantpipelt", UraniumModBlocks.COOLANTPIPELT, CoolantpipeLTBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolantpipeLTCBlockEntity>> COOLANTPIPELTC = register("coolantpipeltc", UraniumModBlocks.COOLANTPIPELTC, CoolantpipeLTCBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolantpipeTBlockEntity>> COOLANTPIPET = register("coolantpipet", UraniumModBlocks.COOLANTPIPET, CoolantpipeTBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolantpipeTCBlockEntity>> COOLANTPIPETC = register("coolantpipetc", UraniumModBlocks.COOLANTPIPETC, CoolantpipeTCBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolantpipeTXBlockEntity>> COOLANTPIPETX = register("coolantpipetx", UraniumModBlocks.COOLANTPIPETX, CoolantpipeTXBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolantpipeTXCBlockEntity>> COOLANTPIPETXC = register("coolantpipetxc", UraniumModBlocks.COOLANTPIPETXC, CoolantpipeTXCBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolantpipeTXCCBlockEntity>> COOLANTPIPETXCC = register("coolantpipetxcc", UraniumModBlocks.COOLANTPIPETXCC, CoolantpipeTXCCBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolantpipeXBlockEntity>> COOLANTPIPEX = register("coolantpipex", UraniumModBlocks.COOLANTPIPEX, CoolantpipeXBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolantpipeXCBlockEntity>> COOLANTPIPEXC = register("coolantpipexc", UraniumModBlocks.COOLANTPIPEXC, CoolantpipeXCBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolantpipeFBlockEntity>> COOLANTPIPEF = register("coolantpipef", UraniumModBlocks.COOLANTPIPEF, CoolantpipeFBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolantpipeSBlockEntity>> COOLANTPIPES = register("coolantpipes", UraniumModBlocks.COOLANTPIPES, CoolantpipeSBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterpumpBlockEntity>> WATERPUMP = register("waterpump", UraniumModBlocks.WATERPUMP, WaterpumpBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CoolingpoolBlockEntity>> COOLINGPOOL = register("coolingpool", UraniumModBlocks.COOLINGPOOL, CoolingpoolBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ReprocessingplantBlockEntity>> REPROCESSINGPLANT = register("reprocessingplant", UraniumModBlocks.REPROCESSINGPLANT, ReprocessingplantBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CalcinationfurnaceBlockEntity>> CALCINATIONFURNACE = register("calcinationfurnace", UraniumModBlocks.CALCINATIONFURNACE, CalcinationfurnaceBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SplitterBlockEntity>> SPLITTER = register("splitter", UraniumModBlocks.SPLITTER, SplitterBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ClosedindustrialprocessingunitBlockEntity>> CLOSEDINDUSTRIALPROCESSINGUNIT = register("closedindustrialprocessingunit", UraniumModBlocks.CLOSEDINDUSTRIALPROCESSINGUNIT,
			ClosedindustrialprocessingunitBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CrystallizerBlockEntity>> CRYSTALLIZER = register("crystallizer", UraniumModBlocks.CRYSTALLIZER, CrystallizerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EncapsulatingunitBlockEntity>> ENCAPSULATINGUNIT = register("encapsulatingunit", UraniumModBlocks.ENCAPSULATINGUNIT, EncapsulatingunitBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<XRFanalyserBlockEntity>> XR_FANALYSER = register("xr_fanalyser", UraniumModBlocks.XR_FANALYSER, XRFanalyserBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ThoriumgrinderBlockEntity>> THORIUMGRINDER = register("thoriumgrinder", UraniumModBlocks.THORIUMGRINDER, ThoriumgrinderBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<LeachingvatBlockEntity>> LEACHINGVAT = register("leachingvat", UraniumModBlocks.LEACHINGVAT, LeachingvatBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PrecipitationdryerBlockEntity>> PRECIPITATIONDRYER = register("precipitationdryer", UraniumModBlocks.PRECIPITATIONDRYER, PrecipitationdryerBlockEntity::new);
	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MetallurgicalfurnaceBlockEntity>> METALLURGICALFURNACE = register("metallurgicalfurnace", UraniumModBlocks.METALLURGICALFURNACE, MetallurgicalfurnaceBlockEntity::new);

	// Start of user code block custom block entities
	// End of user code block custom block entities
	private static <T extends BlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> register(String registryname, DeferredHolder<Block, Block> block, BlockEntityType.BlockEntitySupplier<T> supplier) {
		return REGISTRY.register(registryname, () -> new BlockEntityType(supplier, block.get()));
	}

	@SubscribeEvent
	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.Item.BLOCK, IRRADIATIONCHANNEL.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, POLONIUMDISSOLVER.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, POLONIUMDISSOLVER.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, DEPOSITIONCELL.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, DEPOSITIONCELL.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, SUBLIMATIONFURNACE.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, SUBLIMATIONFURNACE.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, STORAGE_CONTROLLER.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, STORAGE_CONTROLLER.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, STORAGE_DRIVE.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, IMPORT_BUS.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, EXPORT_BUS.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, STORAGE_BUS.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, CELL_WORKBENCH.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, IO_PORT.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, WIRELESS_ACCESS_POINT.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, CENTRIFUGE.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CENTRIFUGE.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, GROSSEBATTERIE.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, GROSSEBATTERIE.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, SOLARPANEL.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, SOLARPANEL.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CABLE.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CABLE.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CABLE_E.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CABLE_E.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CABLE_I.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CABLE_I.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CABLE_L.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CABLE_L.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CABLE_LC.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CABLE_LC.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CABLE_LCC.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CABLE_LCC.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CABLE_LT.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CABLE_LT.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CABLE_LTC.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CABLE_LTC.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CABLE_T.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CABLE_T.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CABLE_TC.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CABLE_TC.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CABLE_TX.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CABLE_TX.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CABLE_TXC.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CABLE_TXC.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CABLE_TXCC.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CABLE_TXCC.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CABLE_X.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CABLE_X.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CABLE_XC.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CABLE_XC.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CABLE_F.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CABLE_F.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CABLE_S.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CABLE_S.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CRUSHER.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CRUSHER.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, REACTOR.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, REACTOR.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, LEADCRAFTINGTABLE.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, WINDTURBINE.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, WINDTURBINE.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, COOLANTPIPE.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, COOLANTPIPEE.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, COOLANTPIPEI.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, COOLANTPIPEL.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, COOLANTPIPELC.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, COOLANTPIPELCC.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, COOLANTPIPELT.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, COOLANTPIPELTC.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, COOLANTPIPET.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, COOLANTPIPETC.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, COOLANTPIPETX.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, COOLANTPIPETXC.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, COOLANTPIPETXCC.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, COOLANTPIPEX.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, COOLANTPIPEXC.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, COOLANTPIPEF.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, COOLANTPIPES.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, WATERPUMP.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, COOLINGPOOL.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, COOLINGPOOL.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, REPROCESSINGPLANT.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, REPROCESSINGPLANT.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CALCINATIONFURNACE.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CALCINATIONFURNACE.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, SPLITTER.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, SPLITTER.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CLOSEDINDUSTRIALPROCESSINGUNIT.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CLOSEDINDUSTRIALPROCESSINGUNIT.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, CRYSTALLIZER.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, CRYSTALLIZER.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, ENCAPSULATINGUNIT.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, ENCAPSULATINGUNIT.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, XR_FANALYSER.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Energy.BLOCK, XR_FANALYSER.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());
		event.registerBlockEntity(Capabilities.Item.BLOCK, THORIUMGRINDER.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, LEACHINGVAT.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, PRECIPITATIONDRYER.get(), WorldlyContainerWrapper::new);
		event.registerBlockEntity(Capabilities.Item.BLOCK, METALLURGICALFURNACE.get(), WorldlyContainerWrapper::new);
	}
}