/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.uranium.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredBlock;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.Block;

import net.mcreator.uranium.block.*;
import net.mcreator.uranium.UraniumMod;

import java.util.function.Function;

public class UraniumModBlocks {
	public static final DeferredRegister.Blocks REGISTRY = DeferredRegister.createBlocks(UraniumMod.MODID);
	public static final DeferredBlock<Block> CENTRIFUGE;
	public static final DeferredBlock<Block> SULFURICACID;
	public static final DeferredBlock<Block> RAWURANIUM;
	public static final DeferredBlock<Block> BLOCKDEPLOMB;
	public static final DeferredBlock<Block> GROSSEBATTERIE;
	public static final DeferredBlock<Block> SOLARPANEL;
	public static final DeferredBlock<Block> CABLE;
	public static final DeferredBlock<Block> CABLE_E;
	public static final DeferredBlock<Block> CABLE_I;
	public static final DeferredBlock<Block> CABLE_L;
	public static final DeferredBlock<Block> CABLE_LC;
	public static final DeferredBlock<Block> CABLE_LCC;
	public static final DeferredBlock<Block> CABLE_LT;
	public static final DeferredBlock<Block> CABLE_LTC;
	public static final DeferredBlock<Block> CABLE_T;
	public static final DeferredBlock<Block> CABLE_TC;
	public static final DeferredBlock<Block> CABLE_TX;
	public static final DeferredBlock<Block> CABLE_TXC;
	public static final DeferredBlock<Block> CABLE_TXCC;
	public static final DeferredBlock<Block> CABLE_X;
	public static final DeferredBlock<Block> CABLE_XC;
	public static final DeferredBlock<Block> CABLE_F;
	public static final DeferredBlock<Block> CABLE_S;
	public static final DeferredBlock<Block> RAWURANIUM_DEEPSLATE;
	public static final DeferredBlock<Block> CRUSHER;
	public static final DeferredBlock<Block> REACTOR;
	public static final DeferredBlock<Block> RADIOACTIVEWASTELAND_PORTAL;
	public static final DeferredBlock<Block> FLUORITE_ORE;
	public static final DeferredBlock<Block> DEEPSLATE_FLUORITE_ORE;
	public static final DeferredBlock<Block> ZICRON_ORE;
	public static final DeferredBlock<Block> REINFORCEDCONCRETE;
	public static final DeferredBlock<Block> LEADCRAFTINGTABLE;
	public static final DeferredBlock<Block> LEADORE;
	public static final DeferredBlock<Block> WINDTURBINE;
	public static final DeferredBlock<Block> COOLANTPIPE;
	public static final DeferredBlock<Block> COOLANTPIPEE;
	public static final DeferredBlock<Block> COOLANTPIPEI;
	public static final DeferredBlock<Block> COOLANTPIPEL;
	public static final DeferredBlock<Block> COOLANTPIPELC;
	public static final DeferredBlock<Block> COOLANTPIPELCC;
	public static final DeferredBlock<Block> COOLANTPIPELT;
	public static final DeferredBlock<Block> COOLANTPIPELTC;
	public static final DeferredBlock<Block> COOLANTPIPET;
	public static final DeferredBlock<Block> COOLANTPIPETC;
	public static final DeferredBlock<Block> COOLANTPIPETX;
	public static final DeferredBlock<Block> COOLANTPIPETXC;
	public static final DeferredBlock<Block> COOLANTPIPETXCC;
	public static final DeferredBlock<Block> COOLANTPIPEX;
	public static final DeferredBlock<Block> COOLANTPIPEXC;
	public static final DeferredBlock<Block> COOLANTPIPEF;
	public static final DeferredBlock<Block> COOLANTPIPES;
	public static final DeferredBlock<Block> WATERPUMP;
	public static final DeferredBlock<Block> COOLINGPOOL;
	public static final DeferredBlock<Block> REPROCESSINGPLANT;
	public static final DeferredBlock<Block> CALCINATIONFURNACE;
	public static final DeferredBlock<Block> SPLITTER;
	public static final DeferredBlock<Block> CLOSEDINDUSTRIALPROCESSINGUNIT;
	public static final DeferredBlock<Block> CRYSTALLIZER;
	public static final DeferredBlock<Block> ENCAPSULATINGUNIT;
	public static final DeferredBlock<Block> XR_FANALYSER;
	public static final DeferredBlock<Block> THORIUMORE;
	public static final DeferredBlock<Block> THORIUMORE_DEEPSLATE;
	public static final DeferredBlock<Block> MONAZITESAND;
	public static final DeferredBlock<Block> THORIUMBLOCK;
	public static final DeferredBlock<Block> THORIUMGRINDER;
	public static final DeferredBlock<Block> LEACHINGVAT;
	public static final DeferredBlock<Block> PRECIPITATIONDRYER;
	public static final DeferredBlock<Block> METALLURGICALFURNACE;
	static {
		CENTRIFUGE = register("centrifuge", CentrifugeBlock::new);
		SULFURICACID = register("sulfuricacid", SulfuricacidBlock::new);
		RAWURANIUM = register("rawuranium", RawuraniumBlock::new);
		BLOCKDEPLOMB = register("blockdeplomb", BlockdeplombBlock::new);
		GROSSEBATTERIE = register("grossebatterie", GrossebatterieBlock::new);
		SOLARPANEL = register("solarpanel", SolarpanelBlock::new);
		CABLE = register("cable", CableBlock::new);
		CABLE_E = register("cable_e", CableEBlock::new);
		CABLE_I = register("cable_i", CableIBlock::new);
		CABLE_L = register("cable_l", CableLBlock::new);
		CABLE_LC = register("cable_lc", CableLCBlock::new);
		CABLE_LCC = register("cable_lcc", CableLCCBlock::new);
		CABLE_LT = register("cable_lt", CableLTBlock::new);
		CABLE_LTC = register("cable_ltc", CableLTCBlock::new);
		CABLE_T = register("cable_t", CableTBlock::new);
		CABLE_TC = register("cable_tc", CableTCBlock::new);
		CABLE_TX = register("cable_tx", CableTXBlock::new);
		CABLE_TXC = register("cable_txc", CableTXCBlock::new);
		CABLE_TXCC = register("cable_txcc", CableTXCCBlock::new);
		CABLE_X = register("cable_x", CableXBlock::new);
		CABLE_XC = register("cable_xc", CableXCBlock::new);
		CABLE_F = register("cable_f", CableFBlock::new);
		CABLE_S = register("cable_s", CableSBlock::new);
		RAWURANIUM_DEEPSLATE = register("rawuranium_deepslate", RawuraniumDeepslateBlock::new);
		CRUSHER = register("crusher", CrusherBlock::new);
		REACTOR = register("reactor", ReactorBlock::new);
		RADIOACTIVEWASTELAND_PORTAL = register("radioactivewasteland_portal", RadioactivewastelandPortalBlock::new);
		FLUORITE_ORE = register("fluorite_ore", FluoriteOreBlock::new);
		DEEPSLATE_FLUORITE_ORE = register("deepslate_fluorite_ore", DeepslateFluoriteOreBlock::new);
		ZICRON_ORE = register("zicron_ore", ZicronOreBlock::new);
		REINFORCEDCONCRETE = register("reinforcedconcrete", ReinforcedconcreteBlock::new);
		LEADCRAFTINGTABLE = register("leadcraftingtable", LeadcraftingtableBlock::new);
		LEADORE = register("leadore", LeadoreBlock::new);
		WINDTURBINE = register("windturbine", WindturbineBlock::new);
		COOLANTPIPE = register("coolantpipe", CoolantpipeBlock::new);
		COOLANTPIPEE = register("coolantpipee", CoolantpipeEBlock::new);
		COOLANTPIPEI = register("coolantpipei", CoolantpipeIBlock::new);
		COOLANTPIPEL = register("coolantpipel", CoolantpipeLBlock::new);
		COOLANTPIPELC = register("coolantpipelc", CoolantpipeLCBlock::new);
		COOLANTPIPELCC = register("coolantpipelcc", CoolantpipeLCCBlock::new);
		COOLANTPIPELT = register("coolantpipelt", CoolantpipeLTBlock::new);
		COOLANTPIPELTC = register("coolantpipeltc", CoolantpipeLTCBlock::new);
		COOLANTPIPET = register("coolantpipet", CoolantpipeTBlock::new);
		COOLANTPIPETC = register("coolantpipetc", CoolantpipeTCBlock::new);
		COOLANTPIPETX = register("coolantpipetx", CoolantpipeTXBlock::new);
		COOLANTPIPETXC = register("coolantpipetxc", CoolantpipeTXCBlock::new);
		COOLANTPIPETXCC = register("coolantpipetxcc", CoolantpipeTXCCBlock::new);
		COOLANTPIPEX = register("coolantpipex", CoolantpipeXBlock::new);
		COOLANTPIPEXC = register("coolantpipexc", CoolantpipeXCBlock::new);
		COOLANTPIPEF = register("coolantpipef", CoolantpipeFBlock::new);
		COOLANTPIPES = register("coolantpipes", CoolantpipeSBlock::new);
		WATERPUMP = register("waterpump", WaterpumpBlock::new);
		COOLINGPOOL = register("coolingpool", CoolingpoolBlock::new);
		REPROCESSINGPLANT = register("reprocessingplant", ReprocessingplantBlock::new);
		CALCINATIONFURNACE = register("calcinationfurnace", CalcinationfurnaceBlock::new);
		SPLITTER = register("splitter", SplitterBlock::new);
		CLOSEDINDUSTRIALPROCESSINGUNIT = register("closedindustrialprocessingunit", ClosedindustrialprocessingunitBlock::new);
		CRYSTALLIZER = register("crystallizer", CrystallizerBlock::new);
		ENCAPSULATINGUNIT = register("encapsulatingunit", EncapsulatingunitBlock::new);
		XR_FANALYSER = register("xr_fanalyser", XRFanalyserBlock::new);
		THORIUMORE = register("thoriumore", ThoriumoreBlock::new);
		THORIUMORE_DEEPSLATE = register("thoriumore_deepslate", ThoriumoreDeepslateBlock::new);
		MONAZITESAND = register("monazitesand", MonazitesandBlock::new);
		THORIUMBLOCK = register("thoriumblock", ThoriumblockBlock::new);
		THORIUMGRINDER = register("thoriumgrinder", ThoriumgrinderBlock::new);
		LEACHINGVAT = register("leachingvat", LeachingvatBlock::new);
		PRECIPITATIONDRYER = register("precipitationdryer", PrecipitationdryerBlock::new);
		METALLURGICALFURNACE = register("metallurgicalfurnace", MetallurgicalfurnaceBlock::new);
	}

	// Start of user code block custom blocks
	// End of user code block custom blocks
	private static <B extends Block> DeferredBlock<B> register(String name, Function<BlockBehaviour.Properties, ? extends B> supplier) {
		return REGISTRY.registerBlock(name, supplier);
	}
}