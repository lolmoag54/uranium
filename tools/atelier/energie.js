// Energie (2026-12-27, demande de Paul) : cable basse tension, generateurs a charbon et a petrole, coeur d'energie et pylones, reacteur a fusion.
// node tools/atelier/energie.js [planche.png]   (MCreator FERME, puis tabs.js en dernier). Logique : UraniumPower.java, UraniumGrid.java, UraniumMultiblocks.java (fusion).
const mc = require('./mc.js'), { cube: c, block, cloneBlock, model, blockModel, common, craft, BOARD, M, sheet } = require('./blocks.js'), { Img, hex, mul, h2 } = require('./art.js'), { A, D, J, UP } = mc;
const TAB = 'Energycreativetab', P = '~/energy', el = (e, r) => ['CUSTOM:' + e, 'uranium:' + r];
const paint = M.paint, HOT = '#ff8a2a', CYAN = '#6ae8ff', VIOLET = '#c77dff';

// ------------------------------------------------------------------ cable basse tension : un seul bloc, six bras (multipart). Verrouille : MCreator ne sait pas faire un bloc a connexions.
{
  const reg = 'low_voltage_cable', name = 'LowVoltageCable', wool = M.cloth('#8a4a3a'), cu = M.copper;
  const tip = ['For the early game: 128 FE per tick for the whole line.', 'Does not join ordinary cables. Put a battery between the two.'];
  model('lv_cable_core', [c(6, 6, 6, 4, 4, 4, wool)], 3); model('lv_cable_arm', [c(6.5, 6.5, 0, 3, 3, 6, wool), c(6.25, 6.25, 2, 3.5, 3.5, 1, cu)], 5);
  model('lv_cable_item', [c(6, 6, 6, 4, 4, 4, wool), c(0, 6.5, 6.5, 6, 3, 3, wool), c(10, 6.5, 6.5, 6, 3, 3, wool), c(2, 6.25, 6.25, 1, 3.5, 3.5, cu), c(13, 6.25, 6.25, 1, 3.5, 3.5, cu)], 7);
  blockModel('low_voltage_cable_core', 'lv_cable_core'); blockModel('low_voltage_cable_arm', 'lv_cable_arm'); blockModel(reg, 'lv_cable_item');
  mc.json(`${A}blockstates/${reg}.json`, { multipart: [{ apply: { model: `uranium:block/${reg}_core` } }, ...[['north', {}], ['east', { y: 90 }], ['south', { y: 180 }], ['west', { y: 270 }], ['up', { x: 270 }], ['down', { x: 90 }]].map(([d, r]) => ({ when: { [d]: 'true' }, apply: { model: `uranium:block/${reg}_arm`, ...r } }))] });
  common(reg, 'Low Voltage Cable', tip, 'WOOD');
  const re = t => t.replace(/CableBlockEntity/g, name + 'BlockEntity').replace(/UraniumModBlockEntities\.CABLE\b/g, 'UraniumModBlockEntities.' + UP(reg)).replace('literal("cable")', `literal("${reg}")`).replace('literal("Cable")', 'literal("Low Voltage Cable")');
  const e = re(mc.read(`${J}block/entity/CableBlockEntity.java`)).replace(/\r\n/g, '\n').replace(/SimpleEnergyHandler\([^)]*\)/, 'SimpleEnergyHandler(256, 256, 256, 0)').replace(/\t\t\tlevel\.sendBlockUpdated\(.*\n/, ''); // rien a montrer au client : pas de paquet a chaque tick
  mc.write(`${J}block/entity/${name}BlockEntity.java`, e);
  mc.write(`${J}block/${name}Block.java`, `package net.mcreator.uranium.block;

import com.mojang.serialization.MapCodec;

import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.Level;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.BlockItem;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;

import net.mcreator.uranium.procedures.CableOnTickUpdateProcedure;
import net.mcreator.uranium.init.UraniumModBlocks;
import net.mcreator.uranium.block.entity.${name}BlockEntity;

import java.util.function.Consumer;

// Code verrouille (2026-12-27, tools/atelier/energie.js) : un bras par cote, poses par UraniumGrid.lowShape.
public class ${name}Block extends PipeBlock implements EntityBlock {
	public static final MapCodec<${name}Block> CODEC = simpleCodec(${name}Block::new);

	public ${name}Block(BlockBehaviour.Properties properties) {
		super(4, properties.sound(SoundType.WOOL).strength(0.6f).noOcclusion().isRedstoneConductor((bs, br, bp) -> false));
		this.registerDefaultState(this.stateDefinition.any().setValue(NORTH, false).setValue(EAST, false).setValue(SOUTH, false).setValue(WEST, false).setValue(UP, false).setValue(DOWN, false));
	}

	@Override
	protected MapCodec<? extends PipeBlock> codec() {
		return CODEC;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(NORTH, EAST, SOUTH, WEST, UP, DOWN);
	}

	@Override
	public void onPlace(BlockState blockstate, Level world, BlockPos pos, BlockState oldState, boolean moving) {
		super.onPlace(blockstate, world, pos, oldState, moving);
		world.scheduleTick(pos, this, 1);
	}

	@Override
	public void tick(BlockState blockstate, ServerLevel world, BlockPos pos, RandomSource random) {
		super.tick(blockstate, world, pos, random);
		CableOnTickUpdateProcedure.execute(world, pos.getX(), pos.getY(), pos.getZ());
		world.scheduleTick(pos, this, 1);
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new ${name}BlockEntity(pos, state);
	}

	public static class Item extends BlockItem {
		public Item(Item.Properties properties) {
			super(UraniumModBlocks.${UP(reg)}.get(), properties);
		}

		@Override
		public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
			super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
			componentConsumer.accept(Component.translatable("block.uranium.${reg}.description_0"));
			componentConsumer.accept(Component.translatable("block.uranium.${reg}.description_1"));
		}
	}
}
`);
  const d = JSON.parse(mc.read('elements/Cable.mod.json')).definition; Object.assign(d, { name: 'Low Voltage Cable', texture: 'lv_cable_item', customModelName: 'lv_cable_item:default', specialInformation: { fixedValue: tip }, energyCapacity: 256, energyMaxReceive: 256, energyMaxExtract: 256, creativeTabs: ['CUSTOM:' + TAB], rotationMode: 0 });
  mc.element(name, 'block', { reg, path: '~/machines/cables/cables', def: d, locked: true, files: [`${J}block/${name}Block.java`, `${J}block/entity/${name}BlockEntity.java`, `${A}blockstates/${reg}.json`, `${D}loot_table/blocks/${reg}.json`, `${A}items/${reg}.json`, `${A}models/item/${reg}.json`, `${A}models/block/${reg}.json`] });
  const I = `${J}init/`, B = I + 'UraniumModBlockEntities.java';
  mc.line(I + 'UraniumModBlocks.java', `\tpublic static final DeferredBlock<Block> ${UP(reg)};`, /^\tpublic static final DeferredBlock<Block> \w+;/); mc.line(I + 'UraniumModBlocks.java', `\t\t${UP(reg)} = register("${reg}", ${name}Block::new);`, /^\t\t[A-Z0-9_]+ = register\(/);
  mc.line(B, `\tpublic static final DeferredHolder<BlockEntityType<?>, BlockEntityType<${name}BlockEntity>> ${UP(reg)} = register("${reg}", UraniumModBlocks.${UP(reg)}, ${name}BlockEntity::new);`, /^\tpublic static final DeferredHolder<BlockEntityType<\?>/);
  mc.line(B, `\t\tevent.registerBlockEntity(Capabilities.Item.BLOCK, ${UP(reg)}.get(), WorldlyContainerWrapper::new);`, /^\t\tevent\.registerBlockEntity\(/); mc.line(B, `\t\tevent.registerBlockEntity(Capabilities.Energy.BLOCK, ${UP(reg)}.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());`, /^\t\tevent\.registerBlockEntity\(/);
  mc.initItem(reg, `register("${reg}", ${name}Block.Item::new)`); mc.tabbed(reg, TAB, 'Blocks');
}

// ------------------------------------------------------------------ generateurs (avant = nord)
const fire = lit => lit ? M.melt : M.gun, grate = (lit) => [c(3, 2.5, .6, 10, 6, .4, fire(lit), lit ? { light: 13, thin: true } : { thin: true }), ...[3.5, 6, 8.5, 11].map(x => c(x, 2.5, .2, 1, 6, .4, M.dark, { thin: true })), c(2.5, 2, .1, 11, .5, .9, M.steel, { thin: true }), c(2.5, 8.5, .1, 11, .5, .9, M.steel, { thin: true })];
const coalGen = lit => [c(0, 0, 1, 16, 10, 15, paint('#5a5f66', .42)), c(1, 10, 2, 14, 1, 13, M.dark), c(2, 11, 8, 5, 5, 5, M.rust), c(1.5, 14.5, 7.5, 6, 1, 6, M.dark), c(8.5, 11, 4, 6, 3, 9, M.lead), c(9.5, 13, 5, 4, .6, 7, M.gun, { thin: true }), ...grate(lit), c(1, 9.1, .5, 14, .8, .5, M.copper, { thin: true })];
const oilGen = lit => [c(0, 0, 0, 16, 2, 16, M.dark), c(1, 2, 2, 14, 7, 12, paint('#a8482c', .34)), c(2, 9, 4, 3, 4, 8, M.steel), c(6.5, 9, 4, 3, 4, 8, M.steel), c(11, 9, 4, 3, 4, 8, M.steel), c(2, 13, 7, 12, 1, 2, M.copper), c(12.5, 13, 11, 2, 3, 2, M.rust),
  c(3, 3, 1.4, 6, 5, .6, lit ? M.lamps([HOT, '#ffd23c', '#7dff5a']) : M.lamps(['#3a3f46', '#2a2d32']), { thin: true }), c(10, 3.5, 1.2, 4, 4, .8, M.dial('#e8e2c0'), { thin: true }), c(1, 2, 14, 14, 5, 1.5, M.hazard), c(.3, 3, 5, .7, 4, 6, M.vent, { thin: true }), c(15, 3, 5, .7, 4, 6, M.vent, { thin: true })];
cloneBlock('TurbineController', 'CoalGenerator', 'Coal Generator', ['40 FE per tick. Burns coal, charcoal or coal blocks.', 'Touch it with a cable.'], { slots: 1, ins: [0], formed: true, boxes: coalGen(false), on: coalGen(true), seed: 31, p: P, tab: TAB });
cloneBlock('TurbineController', 'OilGenerator', 'Oil Generator', ['160 FE per tick. Burns bitumen, heavy residue or naphtha.', 'Touch it with a cable.'], { slots: 1, ins: [0], formed: true, boxes: oilGen(false), on: oilGen(true), seed: 32, p: P, tab: TAB });

// ------------------------------------------------------------------ coeur d'energie
const PC = '~/energy/coeur', shellSkin = (x, y, w, h, s) => { const e = Math.min(x, y, w - 1 - x, h - 1 - y), base = M.paint('#46525e', .16)(x, y, 999, 999, s); if (e < 6) return [...mul(base, e === 5 ? .5 : 1.2), 0]; const d = Math.abs(x + .5 - w / 2) + Math.abs(y + .5 - h / 2); return d > 15 && d < 18 ? [...hex(CYAN), .8] : d <= 15 && d > 12 ? [...mul(base, .5), 0] : [...mul(base, .86), 0]; };
block('ContainmentShell', 'Containment Shell', [c(0, 0, 0, 16, 16, 16, shellSkin)], { rot: false, p: PC, tab: TAB, seed: 41, hard: 5, resist: 60, tip: ['A hollow cube of it holds an energy core.', 'Turbine glass works in its place.'] });
block('CoreStabilizer', 'Core Stabilizer', [c(2, 0, 2, 12, 2, 12, M.dark), c(4, 2, 4, 8, 3, 8, M.steel), c(6, 5, 6, 4, 3, 4, M.copper), c(3, 8, 3, 10, 1.5, 10, M.steel), c(4, 9.5, 4, 8, 4, 8, M.glow(CYAN), { light: 12 }), c(3, 13.5, 3, 10, 1.5, 10, M.steel), ...[[2.5, 2.5], [11.5, 2.5], [2.5, 11.5], [11.5, 11.5]].map(([x, z]) => c(x, 8, z, 2, 7, 2, M.brass))], { rot: false, p: PC, tab: TAB, light: 9, seed: 43, hard: 5, resist: 60, tip: ['Four around an energy core, level with it,', 'one empty block away from the shell.'] });
const coreBox = on => [c(3, 3, 3, 10, 10, 10, on ? M.glow(CYAN) : paint('#2f5560', .05), on ? { light: 15 } : {}), ...[2, 12].flatMap(a => [2, 12].flatMap(b => [c(a, b, 0, 2, 2, 16, M.steel), c(a, 0, b, 2, 16, 2, M.dark), c(0, a, b, 16, 2, 2, M.lead)])), c(5, 1, 5, 6, 14, 6, on ? M.glow('#ffffff') : M.gun, on ? { light: 15 } : {})];
cloneBlock('TurbineController', 'EnergyCore', 'Energy Core', ['Stores up to 20 billion FE, without cables: see the pylons.', 'Right-click: shows what is missing. Breaking it loses the energy.'], { formed: true, boxes: coreBox(false), on: coreBox(true), seed: 44, p: PC, tab: TAB });
const pylon = (col, up) => [c(3, 0, 3, 10, 2, 10, M.dark), c(5, 2, 5, 6, 3, 6, M.steel), c(7, 5, 7, 2, 7, 2, M.gun), c(4.5, 6, 4.5, 7, 1, 7, M.copper), c(up ? 5 : 3.5, 8.5, up ? 5 : 3.5, up ? 6 : 9, 1, up ? 6 : 9, M.copper), c(6, 12, 6, 4, 4, 4, M.glow(col), { light: 13 }), c(5.5, 3, 4.8, 5, 1, .4, M.glow(col), { thin: true })];
cloneBlock('TurbinePowerPort', 'UplinkPylon', 'Uplink Pylon', ['Sends the power of your cables to the nearest energy core.', 'Right-click: shows the link.'], { energy: 200000, boxes: pylon('#7dff5a', true), seed: 45, p: PC, tab: TAB });
cloneBlock('TurbinePowerPort', 'DownlinkPylon', 'Downlink Pylon', ['Draws power from the nearest energy core into your cables.', 'Right-click: shows the link.'], { energy: 200000, boxes: pylon('#ffb84a', false), seed: 46, p: PC, tab: TAB });

// ------------------------------------------------------------------ fusion
const PF = '~/machines/multiblocs', fcase = (x, y, w, h, s) => { const e = Math.min(x, y, w - 1 - x, h - 1 - y), base = M.white(x, y, 999, 999, s); return e < 5 ? [...mul(M.paint('#4a3d5c', .1)(x, y, 999, 999, s), e === 4 ? .5 : 1.1), 0] : (x % 20 === 10 || y % 20 === 10) ? [...mul(base, .55), 0] : [...mul(base, .9), 0]; };
block('FusionCasing', 'Fusion Casing', [c(0, 0, 0, 16, 16, 16, fcase)], { rot: false, p: PF, tab: TAB, seed: 51, hard: 5, resist: 60, tip: ['Shell of the fusion reactor.', 'Turbine glass, ports and condensers go in its place.'] });
block('FusionMagnet', 'Fusion Magnet', [c(1, 1, 1, 14, 14, 14, M.gun), ...[0, 13].flatMap(a => [c(a, 0, 0, 3, 16, 3, M.steel), c(a, 0, 13, 3, 16, 3, M.steel)]), ...[3, 6.5, 10].map(y => c(.5, y, .5, 15, 2.5, 15, M.copper)), c(5, 5, 0, 6, 6, 16, M.glow(VIOLET), { light: 8 }), c(0, 5, 5, 16, 6, 6, M.glow(VIOLET), { light: 8 })], { rot: false, p: PF, tab: TAB, light: 4, seed: 52, hard: 5, resist: 60, tip: ['41 of them hold the plasma of a fusion reactor.'] });
const fuPanel = lit => [c(0, 0, 1, 16, 16, 15, fcase), c(0, 0, 0, 16, 2, 1, M.dark), c(0, 14, 0, 16, 2, 1, M.dark), c(0, 2, 0, 2, 12, 1, M.dark), c(14, 2, 0, 2, 12, 1, M.dark), c(4, 6, .4, 8, 7, .6, lit ? M.glow(VIOLET) : M.gun, { thin: true, ...(lit ? { light: 12 } : {}) }), c(3, 3, .5, 10, 2, .5, lit ? M.lamps([VIOLET, '#ffd23c', '#7dff5a']) : M.lamps(['#3a3f46', '#2a2d32']), { thin: true })];
cloneBlock('TurbineController', 'FusionController', 'Fusion Reactor Controller', ['Fusion reactor, 7 wide x 3 high x 7 deep, corners cut: center of the front face.', 'Runs on plutonium ingots only. Right-click: shows what is missing.'], { slots: 1, ins: [0], formed: true, boxes: fuPanel(false), on: fuPanel(true), seed: 53, p: PF, tab: TAB });

// ------------------------------------------------------------------ recettes
const K = { c: ['Items.COPPER_INGOT', 'minecraft:copper_ingot'], L: el('Lingotdeplomb', 'lingotdeplomb'), F: ['Blocks.FURNACE', 'minecraft:furnace'], i: ['Items.IRON_INGOT', 'minecraft:iron_ingot'], r: ['Items.REDSTONE', 'minecraft:redstone'], w: ['TAG:wool', '#minecraft:wool'], n: el('Pepitedeplomb', 'pepitedeplomb'), S: el('Steel', 'steel'), R: el('Radiumingot', 'radiumingot'), G: el('CoalGenerator', 'coal_generator'), M: el('ElectricMotor', 'electric_motor'),
  P: el('SteelPlate', 'steel_plate'), l: el('LeadPlate', 'lead_plate'), D: el('Depleteduranium', 'depleteduranium'), g: ['Blocks.GLASS', 'minecraft:glass'], u: el('Plutoniumingot', 'plutoniumingot'), Q: el('Capacitor', 'capacitor'), B: el('Grossebatterie', 'grossebatterie'), O: el('Poloniumingot', 'poloniumingot'), C: el('CopperCoil', 'copper_coil'), U: el('ControlUnit', 'control_unit'), T: el('Thoriumingot', 'thoriumingot'), t: el('ThunderCoil', 'thunder_coil'), s: el('CriticalShard', 'critical_shard'), I: el('ContainmentShell', 'containment_shell') };
const X = (name, reg, rows, out, n = 1, p = P) => craft(name, reg, rows, Object.fromEntries([...new Set(rows.join(''))].filter(x => x !== ' ').map(x => [x, K[x]])), out, n, p);
// retiree le 2026-12-29 (fils : electricite.js) : X('LowVoltageCableRecipe', 'low_voltage_cable_recipe', ['cwc'], el('LowVoltageCable', 'low_voltage_cable'), 8);
// Cable ordinaire : rien a changer, il se fait deja a la Faconneuse seulement (ShaperLogic).
X('CoalGeneratorRecipe', 'coal_generator_recipe', ['ccc', 'LFL', 'iri'], el('CoalGenerator', 'coal_generator'));
X('OilGeneratorRecipe', 'oil_generator_recipe', ['SRS', 'LGL', 'SMS'], el('OilGenerator', 'oil_generator'));
X('ContainmentShellRecipe', 'containment_shell_recipe', ['PlP', 'DgD', 'PlP'], el('ContainmentShell', 'containment_shell'), 8, PC);
X('CoreStabilizerRecipe', 'core_stabilizer_recipe', ['PQP', 'CuC', 'PQP'], el('CoreStabilizer', 'core_stabilizer'), 1, PC);
X('EnergyCoreRecipe', 'energy_core_recipe', ['uQu', 'BIB', 'uUu'], el('EnergyCore', 'energy_core'), 1, PC);
X('UplinkPylonRecipe', 'uplink_pylon_recipe', [' O ', 'CQC', 'PUP'], el('UplinkPylon', 'uplink_pylon'), 1, PC);
X('DownlinkPylonRecipe', 'downlink_pylon_recipe', ['CQC', ' O ', 'PUP'], el('DownlinkPylon', 'downlink_pylon'), 1, PC);
X('FusionCasingRecipe', 'fusion_casing_recipe', ['PTP', 'l l', 'PTP'], el('FusionCasing', 'fusion_casing'), 8, PF);
X('FusionMagnetRecipe', 'fusion_magnet_recipe', ['CtC', 'PuP', 'CtC'], el('FusionMagnet', 'fusion_magnet'), 14, PF);
X('FusionControllerRecipe', 'fusion_controller_recipe', ['PUP', 'sus', 'PQP'], el('FusionController', 'fusion_controller'), 1, PF);

// ------------------------------------------------------------------ interfaces : panneau standard, cases et pastille propres a chaque machine (panelGui de multiblocks.js)
const SCR = `${A}textures/screens/`;
for (const [id, color, slots] of [['coal', '#ffb84a', [[66, 37]]], ['oil', '#ff7a3c', [[66, 37]]], ['core', CYAN, []], ['fusion', VIOLET, [[66, 37]]]]) {
  const p = Img.load(mc.abs(`${SCR}rc_m_crush.png`)), bg = p.get(20, 40), dot = p.get(165, 8); for (let y = 30; y < 60; y++) for (let x = 60; x < 150; x++) p.set(x, y, bg);
  for (const [sx, sy] of slots) for (let y = 0; y < 18; y++) for (let x = 0; x < 18; x++) p.set(sx + x, sy - 1 + y, [...hex(y === 0 || x === 0 ? '#373737' : y === 17 || x === 17 ? '#ffffff' : '#8b8b8b'), 255]);
  for (let y = 3; y < 13; y++) for (let x = 158; x < 172; x++) { const q = p.get(x, y); if (Math.abs(q[0] - dot[0]) + Math.abs(q[1] - dot[1]) + Math.abs(q[2] - dot[2]) < 40) p.set(x, y, [...hex(color), 255]); } p.save(mc.abs(`${SCR}rc_m_${id}.png`)); BOARD.push([id, p]);
}
mc.element('UraniumPower', 'code', { reg: 'uranium_power', locked: true, path: P, files: [`${J}UraniumPower.java`] });
mc.save();
if (process.argv[2]) sheet(BOARD, process.argv[2], { cols: 6, cell: 260 });
