// Quatre usines en plusieurs blocs (2026-12-29, demande de Frivolus) : usine a minerais, raffinerie, accelerateur de particules, usine d'armes.
// node tools/atelier/usines.js [planche.png]   (MCreator FERME, puis structures.js). Grands modeles : structures.js ; regles : UraniumMultiblocks.Kind ; recettes : UraniumFactory.java.
const mc = require('./mc.js'), { cube: c, block, cloneBlock, BOARD, M, sheet } = require('./blocks.js'), { hex, mul, Img } = require('./art.js'), { A, J } = mc;
const P = '~/machines/multiblocs', TAB = 'Uraniumcreativetab', T = { thin: true }, paint = M.paint;
const casing = tint => (x, y, w, h, s) => { const e = Math.min(x, y, w - 1 - x, h - 1 - y), base = paint(tint, .3)(x, y, 999, 999, s), bolt = (x % (w - 7) === 3 || x === w - 4) && (y % (h - 7) === 3 || y === h - 4); return bolt ? [...hex('#b7bec4'), 0] : e < 7 ? [...mul(base, e === 6 ? .5 : 1.18), 0] : e === 7 ? [...mul(base, .62), 0] : e === 8 ? [...mul(base, 1.25), 0] : [...mul(base, .88), 0]; };
// ------------------------------------------------------------------ pieces interieures
block('CrusherDrum', 'Crusher Drum', [c(0, 0, 0, 16, 2, 16, M.dark), c(0, 14, 0, 16, 2, 16, M.dark), c(3, 2, 3, 10, 12, 10, M.steel), ...[3, 7, 11].flatMap(y => [c(1.6, y, 5, 12.8, 2, 6, M.gun), c(5, y, 1.6, 6, 2, 12.8, M.gun)]), c(1, 6, 1, 14, 1, 14, M.hazard, T)], { rot: false, p: P, tab: TAB, seed: 91, hard: 4, tip: ['Five in a line, inside the Ore Processing Plant.'] });
block('RefineryTray', 'Refinery Tray', [c(1, 0, 1, 14, 2, 14, paint('#8f9799', .3)), c(3, 2, 3, 10, 12, 10, M.glow('#ff9a2a'), { light: 10 }), c(1, 14, 1, 14, 2, 14, paint('#8f9799', .3)), ...[[1, 1], [13, 1], [1, 13], [13, 13]].map(([x, z]) => c(x, 2, z, 2, 12, 2, M.steel)), ...[4.5, 8, 11.5].map(y => c(2, y, 2, 12, .8, 12, M.grate, T))], { rot: false, p: P, tab: TAB, light: 6, seed: 92, hard: 4, tip: ['Five on top of each other, in the middle of the Oil Refinery.'] });
block('AcceleratorCoil', 'Accelerator Coil', [c(0, 1, 1, 16, 14, 14, paint('#2f62ae', .22)), c(-.2, 4, .6, 16.4, 2, 14.8, M.steel, T), c(-.2, 10, .6, 16.4, 2, 14.8, M.steel, T), c(3, 15, 3, 10, 1, 10, M.copper), c(3, 0, 3, 10, 1, 10, M.copper), c(4, 7, .4, 8, 2, .6, M.lamps(['#5ad8ff', '#c77dff', '#ffffff']), { ...T, light: 12 }), c(4, 7, 15, 8, 2, .6, M.lamps(['#5ad8ff', '#c77dff', '#ffffff']), { ...T, light: 12 }), c(.4, 7, 4, .6, 2, 8, M.lamps(['#5ad8ff', '#c77dff', '#ffffff']), { ...T, light: 12 }), c(15, 7, 4, .6, 2, 8, M.lamps(['#5ad8ff', '#c77dff', '#ffffff']), { ...T, light: 12 })], { rot: false, p: P, tab: TAB, light: 5, seed: 93, hard: 5, resist: 30, tip: ['24 of them make the ring of the Particle Accelerator.'] });
block('CollisionChamber', 'Collision Chamber', [c(0, 0, 0, 16, 3, 16, casing('#5a4a8a')), c(0, 13, 0, 16, 3, 16, casing('#5a4a8a')), c(4, 3, 4, 8, 10, 8, M.glow('#c8a0ff'), { light: 15 }), ...[[0, 0], [13, 0], [0, 13], [13, 13]].map(([x, z]) => c(x, 3, z, 3, 10, 3, M.steel)), c(2, 7, 2, 12, 2, 12, M.copper, T)], { rot: false, p: P, tab: TAB, light: 10, seed: 94, hard: 6, resist: 60, tip: ['The two beams meet here, in the exact center of the Particle Accelerator.'] });
block('AssemblyArm', 'Assembly Arm', [c(2, 0, 2, 12, 3, 12, M.dark), c(4, 3, 4, 8, 3, 8, M.hazard), c(6.4, 6, 6.4, 3.2, 7, 3.2, paint('#c8641e', .3)), c(5.6, 11.4, 5.6, 4.8, 4, 4.8, M.gun), c(6.6, 12, 1, 2.8, 2.6, 6, paint('#c8641e', .3)), c(5.8, 9, .6, 1.4, 4, 2, M.steel, T), c(8.8, 9, .6, 1.4, 4, 2, M.steel, T), c(7.4, 10, 1, 1.2, 1.6, 1.2, M.glow('#8ad8ff'), { ...T, light: 12 })], { rot: false, p: P, tab: TAB, seed: 95, tip: ['Three in a row, inside the Arms Factory.'] });

// ------------------------------------------------------------------ pupitres
const panel = (color, tint, lit) => [c(0, 0, 1, 16, 16, 15, casing(tint)), c(0, 0, 0, 16, 2, 1, M.dark), c(0, 14, 0, 16, 2, 1, M.dark), c(0, 2, 0, 2, 12, 1, M.dark), c(14, 2, 0, 2, 12, 1, M.dark), c(3, 7.6, .5, 10, 5.4, .5, lit ? M.glow(color) : M.gun, { ...T, faces: { up: M.gun, down: M.gun, east: M.gun, west: M.gun } }), c(4, 8.8, .3, 5, .7, .3, lit ? M.glow('#ffffff') : M.dark, T), c(4, 10.4, .3, 7, .7, .3, lit ? M.glow('#ffffff') : M.dark, T), c(3, 3, .5, 6, 3.4, .5, lit ? M.lamps([color, '#ffd23c', '#7dff5a']) : M.lamps(['#3a3f46', '#2a2d32']), T), c(10, 3, .3, 3, 3.4, .7, M.hazard, T), c(2, 6.8, .7, 12, .5, .3, M.brass, T)];
const SEEN = 'Right-click: shows what is missing.', IO = 'Hoppers and pipes work against any side of the finished machine.';
const KINDS = [
  ['OrePlantController', 'ore', 'Ore Processing Plant Controller', '#ffb03a', '#7a4a24', 101, [[48, 16], [48, 34], [48, 52]], [[126, 16], [126, 34], [126, 52]], 'Ore Processing Plant, 5 wide x 3 high x 7 deep: center of the front face.'],
  ['RefineryController', 'refinery', 'Oil Refinery Controller', '#ff9a2a', '#5d6446', 102, [[56, 26], [56, 48]], [[126, 16], [126, 34], [126, 52]], 'Oil Refinery, 5 wide x 7 high x 5 deep: front face, second block up.'],
  ['AcceleratorController', 'accelerator', 'Particle Accelerator Controller', '#c77dff', '#4a4a78', 103, [[56, 26], [56, 48]], [[132, 37]], 'Particle Accelerator, 9 wide x 3 high x 9 deep, corners cut: center of the front face.'],
  ['ArmsFactoryController', 'arms', 'Arms Factory Controller', '#ff6a3a', '#5d6446', 104, [[30, 16], [48, 16], [30, 34], [48, 34], [30, 52], [48, 52]], [[126, 34], [126, 52]], 'Arms Factory, 7 wide x 3 high x 5 deep: center of the front face.'],
];
const SCR = `${A}textures/screens/`;
for (const [name, gui, title, color, tint, seed, ins, outs, tip] of KINDS) {
  const n = ins.length, slots = n + outs.length, O = outs.map((_, i) => n + i);
  cloneBlock('TurbineController', name, title, [tip, SEEN, IO], { slots, ins: ins.map((_, i) => i), formed: true, boxes: panel(color, tint, false), on: panel(color, tint, true), seed, p: P, tab: TAB });
  // un entonnoir ne remplit pas les sorties
  const f = `elements/${name}.mod.json`, o = JSON.parse(mc.read(f)); o.definition.inventoryOutSlotIDs = O; mc.json(f, o);
  const j = `${J}block/entity/${name}BlockEntity.java`; let t = mc.read(j).replace(/\r\n/g, '\n');
  t = t.replace(/(boolean canPlaceItem\([^)]*\) \{\n)/, (m, h) => h + O.map(i => `\t\tif (index == ${i})\n\t\t\treturn false;\n`).join('')); mc.write(j, t);
  // interface : panneau standard, cases de cette machine
  const p = Img.load(mc.abs(`${SCR}rc_m_crush.png`)), bg = p.get(20, 40); for (let y = 30; y < 60; y++) for (let x = 60; x < 150; x++) p.set(x, y, bg);
  for (const [sx, sy] of [...ins, ...outs]) for (let y = 0; y < 18; y++) for (let x = 0; x < 18; x++) p.set(sx + x, sy - 1 + y, [...hex(y === 0 || x === 0 ? '#373737' : y === 17 || x === 17 ? '#ffffff' : '#8b8b8b'), 255]);
  const dot = p.get(165, 8); for (let y = 3; y < 13; y++) for (let x = 158; x < 172; x++) { const q = p.get(x, y); if (Math.abs(q[0] - dot[0]) + Math.abs(q[1] - dot[1]) + Math.abs(q[2] - dot[2]) < 40) p.set(x, y, [...hex(color), 255]); }
  p.save(mc.abs(`${SCR}rc_m_${gui}.png`)); BOARD.push([gui, p]);
}
mc.element('UraniumFactory', 'code', { reg: 'uranium_factory', locked: true, path: mc.R.mod_elements.find(e => e.name === 'UraniumMultiblocks').path, files: [`${J}UraniumFactory.java`] });
mc.save();
if (process.argv[2]) sheet(BOARD, process.argv[2], { cols: 5, cell: 300 });
