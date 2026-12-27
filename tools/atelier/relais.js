// Relais sans fil (2026-12-27, demande de Paul) : pied du point d'acces, mat, plaque, tete animee, terminal 3D. MCreator FERME, puis tabs.js.
// node tools/atelier/relais.js [planche.png]
// Le code (UraniumRelay.java) anime ces pieces par leur nom : whip, card0-3, tube, hub, yoke, head, petal0-7, ringA0-7, ringB0-7. Ne pas les renommer dans Blockbench.
const { cube, block, model, craft, quads, BOARD, M } = require('./blocks.js'), { box, part, settle, unwrap, modelJava } = require('./mob.js'), { render, mobQuads } = require('./view.js'), { hex, mul, sheet, h2 } = require('./art.js'), mc = require('./mc.js'), { A, D, J } = mc;
const P = '~/computing/stockage/blocs', TAB = 'Uraniumstorage', el = (e, r) => ['CUSTOM:' + e, 'uranium:' + r], four = f => [0, 1, 2, 3].map(f).flat();
const white = M.glow('#ffffff'), cyan = M.glow('#5ad8ff');

// ------------------------------------------------------------------ pied (le point d'acces) : quatre logements pour les cartes, un collier jusqu'en haut du bloc, ou se visse le mat
const SOCLE = [
  cube(1, 0, 1, 14, 2, 14, M.dark), cube(2, 2, 2, 12, 7, 12, M.panel, { faces: { up: M.steel } }), cube(4, 9, 4, 8, 2, 8, M.dark), cube(5, 11, 5, 6, 3.6, 6, M.copper), cube(4.4, 14.6, 4.4, 7.2, 1.4, 7.2, M.dark),
  ...[[1.6, 1.6], [12.4, 1.6], [1.6, 12.4], [12.4, 12.4]].map(([x, z]) => cube(x, 2, z, 2, 8, 2, M.steel)),
  cube(5, 3, 1.4, 6, 5, .6, M.vent), cube(5, 3, 14, 6, 5, .6, M.vent), cube(1.4, 3, 5, .6, 5, 6, M.vent), cube(14, 3, 5, .6, 5, 6, M.vent),
  cube(6, 8.2, 1.2, 4, .6, .8, cyan, { light: 10 }), cube(3, 9, 7, 1, 1, 2, M.brass), cube(12, 9, 7, 1, 1, 2, M.brass),
];
model('relay_point', SOCLE, 61);
{ const f = 'elements/WirelessAccessPoint.mod.json', o = JSON.parse(mc.read(f)), bb = (mx, my, mz, Mx, My, Mz) => ({ mx, my, mz, Mx, My, Mz, subtract: false }), S = [[1, 0, 1, 15, 10, 15], [4, 10, 4, 12, 16, 12]];
  Object.assign(o.definition, { texture: 'relay_point', customModelName: 'relay_point:default', boundingBoxes: S.map(b => bb(...b)) }); mc.json(f, o);
  mc.json(`${A}models/block/wireless_access_point.json`, { parent: 'uranium:custom/relay_point', textures: { all: 'uranium:block/relay_point', particle: 'uranium:block/relay_point', 0: 'uranium:block/relay_point' } });
  const j = `${J}block/WirelessAccessPointBlock.java`; mc.write(j, mc.read(j).replace(/Shapes\.or\(box\([^;]*\)\);/g, `Shapes.or(${S.map(b => `box(${b.join(', ')})`).join(', ')});`)); }

// ------------------------------------------------------------------ mat et plaque
const MAST = [
  ...[[4, 4], [10, 4], [4, 10], [10, 10]].map(([x, z]) => cube(x, 0, z, 2, 16, 2, M.steel)), cube(7, 0, 7, 2, 16, 2, M.copper),
  ...[0, 7, 14.6].flatMap(y => [cube(6, y, 4.4, 4, 1.2, 1.2, M.dark), cube(6, y, 10.4, 4, 1.2, 1.2, M.dark), cube(4.4, y, 6, 1.2, 1.2, 4, M.dark), cube(10.4, y, 6, 1.2, 1.2, 4, M.dark)]),
  ...[3.4, 10.8].map(y => cube(6.4, y, 6.4, 3.2, 1.2, 3.2, cyan, { light: 9 })), cube(3.6, 6, 3.6, 2.8, 2, .4, M.hazard), cube(9.6, 6, 12, 2.8, 2, .4, M.hazard),
];
const PLATE = [
  cube(0, 0, 0, 16, 3, 16, M.dark, { faces: { up: M.panel } }), cube(1, 3, 1, 14, 1, 14, M.grate), cube(6.5, 4, 0, 3, .8, 16, M.steel), cube(0, 4, 6.5, 6.5, .8, 3, M.steel), cube(9.5, 4, 6.5, 6.5, .8, 3, M.steel),
  cube(7.4, 4.8, .6, 1.2, .3, 14.8, cyan, { light: 8 }), ...[[1.4, 1.4], [12.6, 1.4], [1.4, 12.6], [12.6, 12.6]].map(([x, z]) => cube(x, 4, z, 2, 1.4, 2, M.brass)),
];
block('RelayMast', 'Relay Mast', MAST, { tab: TAB, p: P, rot: false, hard: 1.5, resist: 6, light: 4, seed: 62, tier: 'STONE', tip: ['Stack 2 or 3 of them on a wireless access point.'] });
block('RelayBase', 'Relay Base Plate', PLATE, { tab: TAB, p: P, rot: false, hard: 1.5, resist: 6, light: 3, seed: 63, tier: 'STONE', tip: ['8 around a wireless access point with 3 masts.', 'Storage cables connect to it.'] });
const K = { S: el('Steel', 'steel'), p: el('SteelPlate', 'steel_plate'), c: el('CopperCoil', 'copper_coil'), k: el('StorageCable', 'storage_cable') };
const X = (name, rows, n) => craft(name + 'Recipe', mc.snake(name) + '_recipe', rows, Object.fromEntries([...new Set(rows.join(''))].filter(x => x !== ' ').map(x => [x, K[x]])), el(name, mc.snake(name)), n, P);
X('RelayMast', ['S S', 'ScS', 'S S'], 4); X('RelayBase', ['ppp', 'SkS'], 4);

// ------------------------------------------------------------------ tete animee : y vers le bas, 0 = dessus du dernier mat (ou dessus du pied pour whip, sol du pied pour les cartes)
const ring = (n, r, w, m) => Array.from({ length: 8 }, (_, i) => part(`${n}${i}`, n, [0, 0, 0], [box(-w, -1, r, 2 * w, 2, 2, i % 2 ? M.dark : M.steel), box(-w + 2, -1, r - 1, 2 * w - 4, 1, 1, m)], [0, i * 45, 0]));
const PARTS = [
  part('whip', null, [0, 8, 0], [box(-2, -1, -2, 4, 1, 4, M.steel), box(-1, -5, -1, 2, 4, 2, M.dark), box(-1, -7, -1, 2, 2, 2, white), box(-3, -4, 0, 2, 1, 1, M.brass), box(1, -3, 0, 2, 1, 1, M.brass)]),
  ...four(i => part(`card${i}`, null, [0, 24, 0], [box(-2, -8, -8, 4, 5, 1, M.gun), box(-1, -7, -9, 2, 1, 1, white), box(-1, -5, -9, 2, 1, 1, M.brass)], [0, i * 90, 0])),
  part('tube', null, [0, 24, 0], [box(-2, 0, -2, 4, 14, 4, M.white), box(-3, 12, -3, 6, 2, 6, M.steel)]),
  part('hub', 'tube', [0, 0, 0], [box(-4, -3, -4, 8, 3, 8, M.steel), box(-5, -2, -1, 10, 1, 2, M.brass), box(-3, -5, -3, 6, 2, 6, M.dark), box(-1, -4, -4, 2, 1, 1, white)]),
  part('yoke', 'hub', [0, -5, 0], [box(-6, -10, -2, 2, 10, 4, M.steel), box(4, -10, -2, 2, 10, 4, M.steel), box(-4, -2, -2, 8, 2, 4, M.dark), box(-7, -10, -1, 1, 2, 2, M.brass), box(6, -10, -1, 1, 2, 2, M.brass)]),
  part('head', 'yoke', [0, -9, 0], [box(-4, -4, -2, 8, 8, 6, M.panel), box(-3, -3, 4, 6, 6, 2, M.vent), box(-2, -2, -4, 4, 4, 2, M.copper), box(-1, -1, -11, 2, 2, 7, M.steel), box(-2, -2, -13, 4, 4, 2, M.dark), box(-1, -1, -14, 2, 2, 1, white), box(-3, -5, 0, 2, 1, 3, M.lamps(['#ffffff'])), box(1, -5, 0, 2, 1, 3, M.lamps(['#ffffff']))]),
  ...Array.from({ length: 8 }, (_, i) => part(`petal${i}`, 'head', [0, 0, -2], [box(-3, -9, -1, 6, 6, 1, M.white), box(-4, -16, -1, 8, 7, 1, M.white), box(-4, -17, -2, 8, 1, 2, M.steel), box(-1, -16, 0, 2, 13, 1, M.dark), box(0, -15, -2, 1, 11, 1, white)], [0, 0, i * 45])),
  part('ringA', 'hub', [0, -14, 0]), ...ring('ringA', 25, 11, white),
  part('ringB', 'hub', [0, -14, 0]), ...ring('ringB', 20, 9, white),
];
settle(PARTS, .05);
{ const { H, im, gl } = unwrap(PARTS, 256), s = { name: 'RelayHead', reg: 'relay_head' };
  im.save(mc.abs(`${A}textures/entities/relay_head.png`)); gl.save(mc.abs(`${A}textures/entities/relay_head_glow.png`));
  mc.write('models/mojmap-26.1.x/ModelRelayHead.java', modelJava(s, PARTS, 256, H, true)); mc.write(`${J}client/model/ModelRelayHead.java`, modelJava(s, PARTS, 256, H, false));
  BOARD.push(['relay_head', render(mobQuads(PARTS.map(p => p.name.startsWith('petal') ? { ...p, rot: [22, 0, p.rot[2]] } : p.name === 'head' ? { ...p, rot: [-35, 0, 0] } : p), im), { w: 300, h: 300, yaw: 38, pitch: 14 })]); }

// ------------------------------------------------------------------ terminal sans fil : scanner tenu en main, trois ecrans
const px = (rows, pal) => (x, y, w, h) => { const c = rows[Math.floor(y * rows.length / h)][Math.floor(x * rows[0].length / w)]; return pal[c] ? [...hex(pal[c]), 1] : [...hex('#0a1116'), .15]; };
const SCREEN = {
  off: px(['................', '......oooo......', '.....oo..oo.....', '.........oo.....', '........oo......', '.......oo.......', '................', '.......oo.......', '................', '..rrrrrrrrrrrr..', '................', '................'], { o: '#ff9a3c', r: '#6b3517' }),
  idle: px(['................', '..rr........rr..', '...rr......rr...', '....rr....rr....', '.....rr..rr.....', '......rrrr......', '.....rr..rr.....', '....rr....rr....', '...rr......rr...', '................', '..rrrr..........', '................'], { r: '#ff3b24' }),
  on: px(['cccccccccccccccc', 'c..............c', 'c.gg.bb.gg.oo..c', 'c.gg.bb.gg.oo..c', 'c..............c', 'c.bb.gg.pp.gg..c', 'c.bb.gg.pp.gg..c', 'c..............c', 'c.........w....c', 'c.w..w.w.ww..w.c', 'c.ww.wwwwwwwww.c', 'cccccccccccccccc'], { c: '#2f8fb0', g: '#7be83a', b: '#5ad8ff', o: '#ffb040', p: '#b58cff', w: '#c9f6ff' }),
};
const SHOW = { gui: { rotation: [12, 200, 0], translation: [0, 0, 0], scale: [1, 1, 1] }, ground: { rotation: [0, 0, 0], translation: [0, 2, 0], scale: [.5, .5, .5] }, fixed: { rotation: [0, 0, 0], scale: [.9, .9, .9] }, thirdperson_righthand: { rotation: [60, 180, 0], translation: [0, 2.5, 2], scale: [.62, .62, .62] }, thirdperson_lefthand: { rotation: [60, 180, 0], translation: [0, 2.5, 2], scale: [.62, .62, .62] }, firstperson_righthand: { rotation: [-12, 196, 4], translation: [-1.6, 3.4, 1], scale: [.78, .78, .78] }, firstperson_lefthand: { rotation: [-12, 164, -4], translation: [-1.6, 3.4, 1], scale: [.78, .78, .78] } };
for (const [k, scr] of Object.entries(SCREEN)) model('wireless_terminal_' + k, [
  cube(3, 1, 7, 10, 13, 2, M.poly), cube(2.4, 2, 6.8, .8, 11, 2.4, M.paint('#c8641e', .3)), cube(12.8, 2, 6.8, .8, 11, 2.4, M.paint('#c8641e', .3)), cube(3, 13.6, 6.7, 10, 1, 2.6, M.steel), cube(3, .4, 6.7, 10, 1, 2.6, M.steel),
  cube(3.8, 5.4, 6.6, 8.4, 7.6, .5, M.gun), cube(4.2, 5.8, 6.4, 7.6, 6.8, .3, scr, { light: k === 'off' ? 9 : 14 }), ...[4, 6, 8].map(x => cube(x, 3.6, 6.5, 1.4, 1, .6, M.steel)), cube(4, 2, 6.5, 5.4, 1, .6, M.dark), cube(10.2, 2.2, 6.4, 1.8, 2.2, .7, M.brass),
  cube(11, 14.6, 7.4, 1.2, 1.2, 1.2, M.gun), cube(11.2, 15.8, 7.6, .8, 2.6, .8, M.steel), cube(11.1, 18.2, 7.5, 1, .8, 1, k === 'on' ? M.glow('#7be83a') : M.glow('#ff3b24'), { light: 12 }), cube(5, 4, 9, 6, 6, 1, M.vent),
], 64, 'wireless_terminal_' + k, SHOW);
const it = k => ({ type: 'minecraft:model', model: `uranium:item/wireless_terminal_${k}` });
for (const k of Object.keys(SCREEN)) mc.json(`${A}models/item/wireless_terminal_${k}.json`, { parent: `uranium:custom/wireless_terminal_${k}`, textures: { 0: `uranium:block/wireless_terminal_${k}`, particle: `uranium:block/wireless_terminal_${k}` } });
mc.json(`${A}items/wireless_terminal.json`, { model: { type: 'minecraft:condition', property: 'minecraft:has_component', component: 'uranium:wireless_binding', on_true: { type: 'minecraft:condition', property: 'uranium:relay_signal', on_true: it('on'), on_false: it('idle') }, on_false: it('off') } });
mc.R.mod_elements.find(e => e.name === 'WirelessTerminal').locked_code = true; // sinon MCreator remet l'image plate a la regeneration

mc.element('UraniumRelay', 'code', { reg: 'uranium_relay', locked: true, path: mc.R.mod_elements.find(e => e.name === 'UraniumStorage').path, files: [`${J}UraniumRelay.java`] });
mc.save(); console.log(PARTS.reduce((n, p) => n + p.boxes.length, 0), 'cubes pour la tete');
if (process.argv[2]) sheet(BOARD, process.argv[2], { cols: 4, cell: 300 });
