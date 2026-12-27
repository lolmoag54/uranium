// Blocs des trois multi-blocs (Decay Vault, Enrichment Cascade, Arc Foundry). Logique : UraniumMultiblocks.java.
// node tools/atelier/multiblocks.js [planche.png]   (MCreator ferme)
const mc = require('./mc.js'), { cube: c, block, cloneBlock, craft, BOARD, M, sheet } = require('./blocks.js'), { hex, mul, fbm, h2 } = require('./art.js'), { A } = mc;
const P = '~/machines/multiblocs', TAB = 'Uraniumcreativetab';

/** Tole de carter : cadre clair boulonne, panneau creuse, rouille dans les angles. */
const casing = (tint = '#5b646d') => (x, y, w, h, s) => {
  const e = Math.min(x, y, w - 1 - x, h - 1 - y), base = M.paint(tint, .3)(x, y, 999, 999, s), bolt = (x % (w - 7) === 3 || x === w - 4) && (y % (h - 7) === 3 || y === h - 4);
  if (bolt) return [...hex('#b7bec4'), 0]; if (e < 7) return [...mul(base, e === 6 ? .5 : 1.18), 0]; if (e === 7) return [...mul(base, .62), 0]; if (e === 8) return [...mul(base, 1.25), 0];
  return [...mul(base, .88), 0];
};
const socket = (x, y, w, h, s) => { const d = Math.max(Math.abs(x + .5 - w / 2), Math.abs(y + .5 - h / 2)); return d < 6 ? [...hex(d < 3 ? '#ffd35a' : '#14161a'), d < 3 ? .8 : 0] : d < 13 ? M.copper(x, y, 999, 999, s) : d < 15 ? [...hex('#1c1f23'), 0] : casing()(x, y, w, h, s); };

// ------------------------------------------------------------------ blocs simples
block('IndustrialCasing', 'Industrial Casing', [c(0, 0, 0, 16, 16, 16, casing())], { rot: false, p: P, tab: TAB, seed: 3, tip: ['Shell of the large machines.', 'Turbine glass works in its place.'] });
block('DecayCore', 'Decay Core', [c(1, 0, 1, 14, 2, 14, M.dark), c(1, 14, 1, 14, 2, 14, M.dark), ...[[1, 1], [13, 1], [1, 13], [13, 13]].map(([x, z]) => c(x, 2, z, 2, 12, 2, M.steel)), c(4, 2, 4, 8, 12, 8, M.glow('#7dff5a'), { light: 12 }), c(3, 4, 3, 10, 1, 10, M.lead), c(3, 7.5, 3, 10, 1, 10, M.lead), c(3, 11, 3, 10, 1, 10, M.lead)], { rot: false, p: P, tab: TAB, light: 6, seed: 7, tip: ['Heart of the Decay Vault, in its exact center.'] });
block('CascadeRotor', 'Cascade Rotor', [c(2, 0, 2, 12, 1, 12, M.dark), c(2, 15, 2, 12, 1, 12, M.dark), c(5, 1, 3, 6, 14, 10, M.steel), c(3, 1, 5, 2, 14, 6, M.steel), c(11, 1, 5, 2, 14, 6, M.steel), c(4, 1, 4, 1, 14, 1, M.steel), c(11, 1, 4, 1, 14, 1, M.steel), c(4, 1, 11, 1, 14, 1, M.steel), c(11, 1, 11, 1, 14, 1, M.steel), c(2.6, 4, 2.6, 10.8, 1, 10.8, M.copper), c(2.6, 11, 2.6, 10.8, 1, 10.8, M.copper), c(2.6, 7, 2.6, 10.8, 2, 10.8, M.hazard)], { rot: false, p: P, tab: TAB, seed: 9, tip: ['Two of them, one on the other, inside the Enrichment Cascade.'] });
block('ArcElectrode', 'Arc Electrode', [c(0, 13, 6, 16, 2, 4, M.copper), c(4, 11, 4, 8, 5, 8, M.brass), c(3, 12, 3, 10, 1, 10, M.dark), c(6, 1, 6, 4, 10, 4, M.gun), c(6, 0, 6, 4, 1, 4, M.glow('#ff8a2a'), { light: 14 }), c(5.5, 8, 5.5, 5, 1, 5, M.steel)], { rot: false, p: P, tab: TAB, light: 4, seed: 11, tip: ['Three in a row, hanging inside the Arc Foundry.'] });

// ------------------------------------------------------------------ blocs avec entite : copies des blocs de la turbine (cloneBlock, dans blocks.js)
const clone = (from, name, title, tip, o) => cloneBlock(from, name, title, tip, { p: P, tab: TAB, ...o });
clone('TurbinePowerPort', 'MachinePort', 'Machine Energy Port', ['Takes the place of an Industrial Casing.', 'Cables against it feed the machine.'], { energy: 200000, boxes: [c(0, 0, 0, 16, 16, 16, socket)], seed: 4 });
const panel = (color, tint, lit) => [c(0, 0, 1, 16, 16, 15, casing(tint)), c(0, 0, 0, 16, 2, 1, M.dark), c(0, 14, 0, 16, 2, 1, M.dark), c(0, 2, 0, 2, 12, 1, M.dark), c(14, 2, 0, 2, 12, 1, M.dark), c(3, 8, .5, 10, 5, .5, lit ? M.glow(color) : M.gun, { thin: true, faces: { up: M.gun, down: M.gun, east: M.gun, west: M.gun } }), c(3, 3, .5, 5, 4, .5, lit ? M.lamps([color, '#ffd23c', '#7dff5a']) : M.lamps(['#3a3f46', '#2a2d32']), { thin: true }), c(9, 3, .4, 4, 4, .6, M.dial('#e8e2c0'), { thin: true }), c(2, 7.2, .7, 12, .6, .3, M.hazard, { thin: true })];
for (const [name, title, slots, color, tint, seed, tip] of [['VaultController', 'Decay Vault Controller', 2, '#7dff5a', '#4d5a4c', 21, 'Decay Vault, 3 x 3 x 3: center of the front face.'], ['CascadeController', 'Enrichment Cascade Controller', 3, '#5ad8ff', '#4c5966', 22, 'Enrichment Cascade, 3 wide x 4 high x 3 deep: front face, second block up.'], ['FoundryController', 'Arc Foundry Controller', 3, '#ff8a2a', '#665247', 23, 'Arc Foundry, 5 wide x 4 high x 3 deep: front face, second block up.']])
  clone('TurbineController', name, title, [tip, 'Right-click: shows what is missing.'], { slots, formed: true, boxes: panel(color, tint, false), on: panel(color, tint, true), seed });

// ------------------------------------------------------------------ recettes
const K = { P: ['CUSTOM:SteelPlate', 'uranium:steel_plate'], S: ['CUSTOM:Steel', 'uranium:steel'], I: ['CUSTOM:IndustrialCasing', 'uranium:industrial_casing'], L: ['CUSTOM:LeadPlate', 'uranium:lead_plate'], C: ['CUSTOM:CopperCoil', 'uranium:copper_coil'], U: ['CUSTOM:ControlUnit', 'uranium:control_unit'], M: ['CUSTOM:ElectricMotor', 'uranium:electric_motor'], G: ['CUSTOM:SteelGear', 'uranium:steel_gear'], H: ['CUSTOM:HeatSink', 'uranium:heat_sink'], D: ['CUSTOM:Depleteduranium', 'uranium:depleteduranium'], Q: ['CUSTOM:Capacitor', 'uranium:capacitor'], g: ['Blocks.GLASS', 'minecraft:glass'], K: ['Blocks.COAL_BLOCK', 'minecraft:coal_block'] };
const R = (name, reg, rows, n = 1) => craft(name + 'Recipe', reg + '_recipe', rows, Object.fromEntries([...new Set(rows.join(''))].filter(x => x !== ' ').map(x => [x, K[x]])), ['CUSTOM:' + name, 'uranium:' + reg], n, P);
R('IndustrialCasing', 'industrial_casing', ['PSP', 'S S', 'PSP'], 4); R('MachinePort', 'machine_port', [' C ', 'CIC', ' C ']); R('DecayCore', 'decay_core', ['LDL', 'DgD', 'LDL']); R('CascadeRotor', 'cascade_rotor', ['PGP', 'PMP', 'PGP']); R('ArcElectrode', 'arc_electrode', ['CQC', ' K ', ' K ']);
R('VaultController', 'vault_controller', ['LUL', 'LIL', 'LCL']); R('CascadeController', 'cascade_controller', ['PUP', 'MIM', 'PCP']); R('FoundryController', 'foundry_controller', ['PUP', 'HIH', 'PCP']);
// ------------------------------------------------------------------ interfaces : panneau standard du mod (rc_m_*), cases et pastille propres a chaque machine
const { Img } = require('./art.js'), SCR = `${A}textures/screens/`;
const panelGui = (id, color, slots) => { const p = Img.load(mc.abs(`${SCR}rc_m_crush.png`)), bg = p.get(20, 40); for (let y = 30; y < 60; y++) for (let x = 60; x < 150; x++) p.set(x, y, bg); // on efface les cases du concasseur
  for (const [sx, sy] of slots) for (let y = 0; y < 18; y++) for (let x = 0; x < 18; x++) p.set(sx + x, sy - 1 + y, [...hex(y === 0 || x === 0 ? '#373737' : y === 17 || x === 17 ? '#ffffff' : '#8b8b8b'), 255]);
  const dot = p.get(165, 8); for (let y = 3; y < 13; y++) for (let x = 158; x < 172; x++) { const c = p.get(x, y); if (Math.abs(c[0] - dot[0]) + Math.abs(c[1] - dot[1]) + Math.abs(c[2] - dot[2]) < 40) p.set(x, y, [...hex(color), 255]); } p.save(mc.abs(`${SCR}rc_m_${id}.png`)); BOARD.push([id, p]); };
panelGui('vault', '#7dff5a', [[66, 37], [126, 37]]); panelGui('cascade', '#5ad8ff', [[66, 37], [126, 26], [126, 48]]); panelGui('foundry', '#ff8a2a', [[66, 26], [66, 48], [126, 37]]);
{ // etabli d'armurier, pour l'etape « interface » du Ponder (l'ecran du jeu est dessine par UraniumArmory)
  const g = new Img(330, 204), R = (x, y, w, h, c) => { for (let j = 0; j < h; j++) for (let i = 0; i < w; i++) g.set(x + i, y + j, [...hex(c), 255]); }, F = (x, y, w, h, c, e) => { R(x, y, w, h, e); R(x + 1, y + 1, w - 2, h - 2, c); };
  F(0, 0, 330, 204, '#161a1f', '#3a444e'); R(1, 1, 328, 16, '#20272e'); R(1, 17, 328, 1, '#e0903a'); R(7, 6, 5, 5, '#e0903a'); for (let i = 0; i < 5; i++) F(8 + i * 27, 23, 24, 22, i ? '#0f1215' : '#2c353e', i ? '#3a444e' : '#e0903a'); for (let i = 0; i < 21; i++) F(9 + i % 6 * 22, 50 + Math.floor(i / 6) * 22, 20, 20, '#0f1215', '#3a444e'); F(148, 24, 174, 172, '#0f1215', '#3a444e'); F(154, 174, 74, 16, '#20272e', '#e0903a'); F(234, 174, 74, 16, '#20272e', '#e0903a'); g.save(mc.abs(`${SCR}gunsmith_gui.png`)); }
mc.save();
if (process.argv[2]) sheet(BOARD, process.argv[2], { cols: 5, cell: 300 });
