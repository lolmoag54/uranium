// Range tous les objets dans les onglets creatifs. MCreator doit etre FERME. A relancer en DERNIER, apres les autres scripts de l'atelier.
// Le tableau ci-dessous est la seule source : ordre des onglets, puis ordre des objets. Echoue si un objet manque ou est en double.
const fs = require('fs'), m = require('./mc.js'), { R, J } = m;
const armor = n => ['HELMET', 'CHESTPLATE', 'LEGGINGS', 'BOOTS'].map(p => `${n}_${p}`).join(' '), kit = n => ['SWORD', 'PICKAXE', 'AXE', 'SHOVEL', 'HOE'].map(p => `${n}_${p}`).join(' '), eggs = s => s.trim().split(/\s+/).map(x => x + '_SPAWN_EGG').join(' ');
// [element, nom affiche, icone, objets]
const TABS = [
  ['Uraniumcreativetab', 'Uranium', 'ENRICHEDURANIUM', `RAWURANIUM RAWURANIUM_DEEPSLATE FLUORITE_ORE DEEPSLATE_FLUORITE_ORE
    CRUCHED_RAWURANIUM SULFURICACID_BUCKET YELLOWCAKE FLUORIDE FLUOR URANIUMHEXAFLUORIDE DEPLETEDURANIUM ENRICHEDURANIUM INSULATEDURANIUM URANIUMDIOXIDE URANIUMPELLET FUELROD SPENTFUELROD
    ${kit('URANIUM')} ${armor('URANIUM_ARMOR')} ${armor('ENRICHED_URANIUM_ARMOR_ARMOR')}`],
  ['Metalscreativetab', 'Metals & Components', 'CIRCUIT_BOARD', `LEADORE ZICRON_ORE LINGOTDEPLOMB PEPITEDEPLOMB BLOCKDEPLOMB ZICRON ZICRONIUM STEEL
    STEEL_HAMMER STEEL_PLATE LEAD_PLATE STEEL_GEAR COPPER_COIL CAPACITOR HEAT_SINK HYDRAULIC_PISTON ELECTRIC_MOTOR RADIATION_SHIELD MACHINE_CASING
    SILICON ENGRAVINGTOOL ENGRAVEDSILICON CIRCUIT_BOARD CONTROL_UNIT PROSSESOR DRAM RANDOM_ACCES_MEMORY CENTRALUNIT MOTHERBOARD REINFORCEDCONCRETE`],
  ['Machinescreativetab', 'Machines', 'CENTRIFUGE', `CRUSHER CENTRIFUGE SHAPER METALLURGICALFURNACE TELEPORTEUR
    INDUSTRIAL_CASING MACHINE_PORT CASCADE_CONTROLLER CASCADE_ROTOR FOUNDRY_CONTROLLER ARC_ELECTRODE`],
  ['Energycreativetab', 'Energy & Networks', 'REACTOR', `CABLE COOLANTPIPE WATERPUMP GROSSEBATTERIE SOLARPANEL WINDTURBINE REACTOR REACTOR_MONITOR REACTOR_ALARM WASTE_CASK
    TURBINE_CONTROLLER TURBINE_CASING TURBINE_GLASS TURBINE_ROTOR TURBINE_INLET TURBINE_CONDENSER TURBINE_POWER_PORT STEAM_DUCT VAULT_CONTROLLER DECAY_CORE`],
  ['Thoriumcreativetab', 'Thorium', 'THORIUMINGOT', `THORIUMORE THORIUMORE_DEEPSLATE MONAZITESAND THORIUMGRINDER LEACHINGVAT PRECIPITATIONDRYER
    RAWTHORIUM THORIUMCONCENTRATE LEACHINGREAGENT THORIUMSOLUTION THORIUMOXIDE THORIUMINGOT THORIUMBLOCK ${armor('THORIUM_ARMOR')}`],
  ['Plasticcreativetab', 'Plastics & Protection', 'PLASTICSHEET', `OILSAND HOTWATEREXTRACTOR DISTILLATIONCOLUMN STEAMCRACKER POLYMERIZATIONREACTOR
    BITUMEN HEAVYRESIDUE ASPHALT NAPHTHA ETHYLENE POLYMERIZATIONCATALYST PEPELLETS PLASTICSHEET PLASTICBLOCK
    ${armor('HAZMAT_SUIT')} GEIGERCOUNTER DOSIMETER IODINE_TABLETS DECONTAMINATION_SHOWER`],
  ['Radiumcreativetab', 'Radium', 'RADIUMINGOT', `PENCHBLENDE SPLITTER CLOSEDINDUSTRIALPROCESSINGUNIT CRYSTALLIZER ENCAPSULATINGUNIT XR_FANALYSER RADIUMELECTROLYZER
    PITCHBLENDECONCENTRATE POWDEREDFERTILIZEDSOIL ROCHESTERIL EMPTYVIAL WATERVIAL STERILIZED_WATER_VIAL RADIFEROUSCONCENTRATE LIQUIFIED_RADIFEROUSCENCENTRATE CRYSTALISERBASE RADIFEROUSCRYSTAL
    EMPTYCAPSULE RDIDEROUSCAPSULE RADIFEROUSCAPSULEANALYSED INVALIDRADIFEROUSCAPSULE RAWRADIUMORE RADIUMINGOT ISOLATEDRADIUMINGOT ${kit('RADIUM')} ${armor('RADIUM_ARMOR')}`],
  ['Poloniumcreativetab', 'Polonium', 'POLONIUMINGOT', `BISMUTHINITEORE BISMUTHINITEORE_DEEPSLATE RAWBISMUTH BISMUTHINGOT BISMUTHTARGET
    IRRADIATIONCHANNEL IRRADIATEDTARGET POLONIUMDISSOLVER POLONIUMNITRATE DEPOSITIONCELL POLONIUMPLATEDCOPPER SUBLIMATIONFURNACE POLONIUMINGOT POLONIUMBLOCK ${kit('POLONIUM')} ${armor('POLONIUM_ARMOR')}`],
  ['Polonium', 'Plutonium', 'PLUTONIUMCORE', `COOLINGPOOL COOLEDSPENTFUELROD REPROCESSINGPLANT NITRICACID TBPSOLVENT PLUTONIUMNITRATE FISSIONWASTE OXALICACID CALCINATIONFURNACE PLUTONIUMDIOXIDE
    PLUTONIUMPURIFIER PURIFIEDPLUTONIUM PLUTONIUMFOUNDRY PLUTONIUMINGOT PLUTONIUMBLOCK PLUTONIUMCOMPONENT PLUTONIUMCORE MOXFABRICATOR MOXPELLET MOXFUELROD VITRIFIER VITRIFIED_WASTE ${kit('PLUTONIUM')} ${armor('PLUTONIUM_ARMOR')}`],
  ['Uraniumstorage', 'Storage & Climate', 'STORAGE_TERMINAL', `STORAGE_CONTROLLER STORAGE_CABLE STORAGE_DRIVE STORAGE_TERMINAL ITEM_CELL_1K ITEM_CELL_4K ITEM_CELL_16K ITEM_CELL_64K FLUID_CELL_1K FLUID_CELL_4K FLUID_CELL_16K
    CELL_WORKBENCH EQUAL_DISTRIBUTION_CARD OVERFLOW_CARD IMPORT_BUS EXPORT_BUS STORAGE_BUS IO_PORT PATTERN_ENCODER BLANK_PATTERN ENCODED_PATTERN CRAFTING_ASSEMBLER WIRELESS_ACCESS_POINT WIRELESS_TERMINAL RANGE_CARD NETWORK_TOOL
    SERVER_RACK CLIMATE_OUTDOOR_UNIT CLIMATE_INDOOR_UNIT REFRIGERANT_LINE CLIMATE_PANEL CLIMATE_REMOTE`],
  ['Weaponscreativetab', 'Weapons & Armory', 'AK47', `GUNSMITH_BENCH ORDNANCE_STEEL RIFLED_BARREL RECEIVER POLYMER_FURNITURE PRECISION_OPTICS
    PIPE_RIFLE LEAD_SLINGER GLOCK17 SHOTGUN AK47 NEUTRON_SMG HALF_LIFE_REVOLVER TWIN_ROD FALLOUT_CARBINE ISOTOPE_PISTOL WHISPER_CARBINE CYCLONE_LMG CHERENKOV_RIFLE CENTRIFUGE_MINIGUN PRISM_RIFLE SLAGTHROWER THORIUM_COIL_GUN CORIUM_LAUNCHER BLIGHT_LAUNCHER RADIUM_PLASMA_PISTOL POLONIUM_RAILGUN
    AMMO_9MM AMMO_762 AMMO_12G ENERGY_CELL SLAG_CHARGE CORIUM_SHELL SPORE_SHELL
    RED_DOT_SIGHT MARKSMAN_SCOPE VITRIFIED_OPTIC SILENCER_9MM MUZZLE_BRAKE LONG_BARREL EXTENDED_MAGAZINE_9MM DRUM_MAGAZINE SKELETON_STOCK HEAVY_STOCK VERTICAL_GRIP ANGLED_GRIP COOLANT_MODULE ISOTOPE_MODULE
    PAINT_KIT_HAZARD PAINT_KIT_TRINITITE PAINT_KIT_CORIUM PAINT_KIT_OVERGROWN`],
  ['Wastelandcreativetab', 'Wasteland', 'GLOW_SPROUT', `RADIOACTIVEWASTELAND CONTAMINATED_DIRT FALLOUT_ASH YELLOWCAKE_DUST_BLOCK SCORCHED_SAND TRINITITE CORIUM_CRUST MUTANT_MYCELIUM
    IRRADIATED_PINE_LOG RED_PINE_NEEDLES MUTANT_MUSHROOM_CAP VIOLET_MUSHROOM_CAP ASH_SHRUB COOLANT_REED GLOW_SPROUT
    WEATHERED_CONCRETE HAZARD_CONCRETE RUSTED_METAL CONTROL_PANEL WARNING_LIGHT WASTE_DRUM`],
  ['Bossescreativetab', 'Bosses & Relics', 'HALO_OF_TRINITY', `FUSION_BEACON VAELKOR_GREATSWORD DISC_VAELKOR MELTDOWN_SIGIL DONAR_HAMMER DISC_DONAR STOPPED_WATCH WINDING_KEY MINUTE_HAND DISC_ORLOGAR
    MASKED_INVITATION VESPER_NEEDLE ANTIDOTE_CHARM DISC_VESPER SLEEPING_CORE CRITICAL_ASSEMBLY CRITICAL_EYE SLOTIN_SCREWDRIVER DISC_RUFUS FIAT_LUX HALO_OF_TRINITY WINGS_OF_URIEL DISC_URIEL
    VAELKOR_ESSENCE DONAR_ESSENCE ORLOGAR_ESSENCE VESPER_ESSENCE RUFUS_ESSENCE URIEL_ESSENCE PRIMORDIAL_QUINTESSENCE SINGULARITY_SEED HORIZON_KEY HORIZON_FRAME GENESIS_ALTAR AXIS_BLADE YLEM_TROPHY DISC_YLEM
    WARDEN_ROTOR RESONANT_DOSIMETER VITRIFIED_LENS CRUCIBLE_HEART MATRIARCH_SPORE`],
  ['Creaturescreativetab', 'Creatures', 'ISOTOPE_HOUND_SPAWN_EGG', eggs(`VAELKOR THORIUMBOSS ORLOGAR VESPER DEMON_CORE URIEL YLEM TURBINE_WARDEN DOSIMETRIST GLASS_WIDOW CRUCIBLE SPORE_MOTHER
    ELEPHANT_FOOT UNSTABLE_NUCLEUS CRYSTALSTAG POISSONCHATTE CABLE_CENTIPEDE WASTE_ROACH YELLOWCAKE_SLIME LEAD_GOLEM RED_PINE TWIN_VULTURE CESIUM_TOAD TOWER_STRIDER SURVEY_DRONE ROOF_ROVER CONTROL_SPIDER CHERENKOV_JELLY
    SPORE_PUFFER BONE_SEEKER RADSHROOM SUMP_RAT ISOTOPE_HOUND GLASS_SNAIL TRITIUM_FIREFLY SHARD_ROLLER IODINE_GOAT PLASMA_MOSQUITO ASHMANE TRIPOD_HEN WORMWOOD_BOAR SUNFLOWER_SENTINEL SCALPEL_MANTIS COOLANT_EEL
    LOST_LIQUIDATOR ASH_BEAR DRUM_CRAB HAUNTED_GLOVEBOX TRENCH_WORM LAMP_MOTH ROD_SCORPION SARCOPHAGUS_TORTOISE RADON_WRAITH SLAG_MOLE`)],
].map(([el, title, icon, s]) => ({ el, title, icon, reg: m.snake(el), items: s.trim().split(/\s+/) }));

// --- controles : tous les objets, une fois chacun
const constants = f => new Set([...m.read(`${J}init/${f}.java`).matchAll(/Deferred(?:Item|Block)<\w+> (\w+);/g)].map(x => x[1]));
const ITEMS = constants('UraniumModItems'), BLOCKS = constants('UraniumModBlocks'), SHAPE = /^(CABLE_|COOLANTPIPE.)/; // formes de cable/tuyau : pas des objets a donner
const placed = TABS.flatMap(t => t.items), errors = [];
placed.forEach((x, i) => { if (!ITEMS.has(x)) errors.push('inconnu ' + x); if (placed.indexOf(x) !== i) errors.push('double ' + x); });
for (const x of ITEMS) if (!SHAPE.test(x) && !placed.includes(x)) errors.push('sans onglet ' + x);
// --- objet -> element MCreator
const byReg = {}; R.mod_elements.forEach(e => { if (fs.existsSync(m.abs(`elements/${e.name}.mod.json`)) && e.type !== 'tab') (byReg[e.registry_name] = byReg[e.registry_name] || []).push(e); });
const elementOf = x => { for (const k of [x, x.replace(/_(SPAWN_EGG|BUCKET|HELMET|CHESTPLATE|LEGGINGS|BOOTS)$/, '')]) { const e = (byReg[k.toLowerCase()] || []).find(e => 'creativeTabs' in JSON.parse(m.read(`elements/${e.name}.mod.json`)).definition); if (e) return e.name; } errors.push('sans element ' + x); };
TABS.forEach(t => { t.els = [...new Set(t.items.map(elementOf))]; t.iconEl = elementOf(t.icon); });
if (errors.length) { console.error(errors.join('\n')); process.exit(1); }

// --- elements onglets, ordre, noms
for (const t of TABS) {
  const old = R.mod_elements.find(e => e.name === t.el), egg = t.icon.endsWith('_SPAWN_EGG');
  m.element(t.el, 'tab', { path: old ? old.path : '~/', def: { name: t.title, icon: `CUSTOM:${t.iconEl}${egg ? '.spawn_egg' : ''}`, showSearch: false } });
  m.lang(`item_group.uranium.${t.reg}`, t.title);
}
const isTab = e => e.type === 'tab', at = R.mod_elements.findIndex(isTab), sorted = TABS.map(t => R.mod_elements.find(e => e.name === t.el));
if (R.mod_elements.filter(isTab).length !== TABS.length) throw new Error('onglet hors tableau');
const others = R.mod_elements.filter(e => !isTab(e)); others.splice(at, 0, ...sorted); R.mod_elements = others;
R.tab_element_order = Object.fromEntries(TABS.map(t => [`CUSTOM:${t.el}`, t.els]));
for (const t of TABS) for (const n of t.els) { const f = `elements/${n}.mod.json`, s = m.read(f); m.write(f, s.replace(/"creativeTabs":\s*\[[^\]]*\]/, () => `"creativeTabs": [\n      "CUSTOM:${t.el}"\n    ]`)); }

// --- UraniumModTabs, au format de MCreator
const f = `${J}init/UraniumModTabs.java`, src = m.read(f), crlf = src.includes('\r\n');
const get = x => BLOCKS.has(x) ? `UraniumModBlocks.${x}.get()` : `UraniumModItems.${x}.get()`;
const body = TABS.map((t, i) => `\tpublic static final DeferredHolder<CreativeModeTab, CreativeModeTab> ${m.UP(t.reg)} = REGISTRY.register("${t.reg}",
\t\t\t() -> CreativeModeTab.builder().title(Component.translatable("item_group.uranium.${t.reg}")).icon(() -> new ItemStack(${get(t.icon)})).displayItems((parameters, tabData) -> {
${t.items.map(x => `\t\t\t\ttabData.accept(${get(x)}${BLOCKS.has(x) ? '.asItem()' : ''});`).join('\n')}
\t\t\t})${i ? `.withTabsBefore(${m.UP(TABS[i - 1].reg)}.getId())` : ''}.build());`).join('\n');
const out = `/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.uranium.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;

import net.mcreator.uranium.UraniumMod;

public class UraniumModTabs {
\tpublic static final DeferredRegister<CreativeModeTab> REGISTRY = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, UraniumMod.MODID);
${body}
}`;
m.write(f, crlf ? out.replace(/\n/g, '\r\n') : out);
m.save();
console.log(TABS.map(t => `${t.title}: ${t.items.length}`).join(' | '), '| total', placed.length);
