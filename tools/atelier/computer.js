// PC de gestion (2026-12-27, demande de dolbe) : 35 pieces en cinq metaux, etabli de montage, boitier, ecran, cable video. MCreator FERME, puis tabs.js.
// node tools/atelier/computer.js [planche.png]      Logique : UraniumComputer.java, dont ce script lit les chiffres (infobulles) et les emplacements (controle des chocs).
const mc = require('./mc.js'), { cube: c, model, cloneBlock, craft, quads, BOARD, M } = require('./blocks.js'), { Img, icon, sheet, hex, mul, mix, clamp } = require('./art.js'), { render } = require('./view.js'), { A, D, J, UP } = mc;
const TAB = 'Uraniumstorage', P = '~/computing/pc', el = (e, r) => ['CUSTOM:' + e, 'uranium:' + r], SRC = mc.read(`${J}UraniumComputer.java`);
const table = n => SRC.match(new RegExp(`int\\[\\] ${n} = \\{([^}]*)\\}`))[1].split(',').map(Number), [LASTS, RANGE, STICK, SLOTS, REFRESH] = ['LASTS', 'RANGE', 'STICK', 'SLOTS', 'REFRESH'].map(table);
const PLACE = [...SRC.slice(SRC.indexOf('PLACE = {')).split('};')[0].matchAll(/\{([\d.f, ]+)\}/g)].map(m => m[1].split(',').map(parseFloat));

// ------------------------------------------------------------------ matieres
const CYAN = '#5fe0e0';
// l'electronique est propre ; la rouille du mod reste pour le boitier, l'etabli et le pied de l'ecran
const STEEL = M.paint('#8b949d', .06), WHITE = M.paint('#b9bfc4', .04), DARK = M.paint('#363b43', .06), COPPER = M.paint('#b06a3f', .02), BRASS = M.paint('#b39545', .02);
/** Circuit imprime : vernis sombre, pistes et pastilles. */
const pcb = (base, col) => (x, y, w, h, s) => { const a = x % 9 === 4 && (y * 7 + s) % 23 > 5, b = y % 11 === 6 && (x * 5 + s) % 19 > 6; return x % 9 === 4 && y % 11 === 6 ? [...hex('#c9a24a'), 0] : a || b ? [...mix(hex(base), hex(col), .55), 0] : [...mul(hex(base), .85 + .3 * ((x * 13 + y * 7) % 5) / 5), 0]; };
/** Ventilateur vu de face : anneau lumineux, pales courbes, moyeu. */
const fan = (col, lit = true) => (x, y, w, h) => { const dx = x + .5 - w / 2, dy = y + .5 - h / 2, r = Math.hypot(dx, dy) / (Math.min(w, h) / 2), a = Math.atan2(dy, dx) + r * 1.5; if (r > 1) return [...hex('#1d2024'), 0]; if (r > .86) return lit ? [...hex(col), 1] : [...hex('#3a4048'), 0]; if (r < .24) return [...hex(r < .12 ? '#9aa2aa' : '#2b3036'), 0]; const k = ((a / (Math.PI * 2) * 7) % 1 + 1) % 1; return k < .62 ? [...mix(hex('#4c545d'), lit ? hex(col) : hex('#4c545d'), .22 * (1 - k)), 0] : [...hex('#0c0e11'), 0]; };
const fins = (x, y) => x % 3 === 0 ? [...hex('#0e1114'), 0] : [...hex(x % 3 === 1 ? '#8b949d' : '#6a727b'), 0];
const label = col => (x, y, w, h) => x < 1 || y < 1 || x >= w - 1 || y >= h - 1 ? [...hex('#0e1114'), 0] : y < h * .34 ? [...hex(col), .9] : y % 4 === 1 && x > 2 && x < w - 3 && (x * 3 + y) % 7 ? [...hex('#8c949c'), 0] : [...hex('#23282e'), 0];
/** Vitre : ces deux couleurs reperes deviennent transparentes apres coup (glassy). */
const KEY = [255, 0, 255], SHINE = [255, 0, 254], glass = (x, y, w, h) => [...((x + y) % 34 < 5 || (x + y) % 34 === 8 ? SHINE : KEY), 1];
const glassy = tex => { const f = mc.abs(`${A}textures/block/${tex}.png`), im = Img.load(f); for (let y = 0; y < im.h; y++) for (let x = 0; x < im.w; x++) { const q = im.get(x, y); if (q[0] === 255 && q[1] === 0 && q[2] >= 254) im.set(x, y, q[2] === 255 ? [120, 165, 185, 26] : [215, 235, 245, 62]); } im.save(f); };

// ------------------------------------------------------------------ pieces : [element, objet, lueur, metal, francais, noeud du metal, systeme, colonne]
const TIERS = [
  ['Thorium', 'thorium', el('Thoriumingot', 'thoriumingot'), '#4da3ff', '#5f7f9e', 'au thorium', 'th_ingot', 'THORIUM', 0],
  ['Uranium', 'uranium', el('Enricheduranium', 'enricheduranium'), '#7be83a', '#66804f', 'à l\'uranium', 'enriched', 'URANIUM', 0],
  ['Radium', 'radium', el('Radiumingot', 'radiumingot'), '#47e5c0', '#4f8478', 'au radium', 'ra_ingot', 'RADIUM', 0],
  ['Polonium', 'polonium', el('Poloniumingot', 'poloniumingot'), '#b58cff', '#7664a0', 'au polonium', 'po_ingot', 'POLONIUM', 0],
  ['Plutonium', 'plutonium', el('Plutoniumingot', 'plutoniumingot'), '#ff6a4d', '#9a5548', 'au plutonium', 'pu_ingot', 'PLUTONIUM', 12],
];
/** Chaque modele est centre sur (8, 8, 8), avant au nord, tourne comme il sera monte. t : palier ; G : lueur ; L : meme couleur eteinte ; Q : metal peint. */
const n = k => Array.from({ length: k }, (_, i) => i);
const SHAPES = {
  mainboard: (t, col, G, Q) => [
    c(0, 0, 7.9, 16, 16, .6, pcb('#15201f', col)), c(5.4, 8.9, 7.5, 5.4, 5.2, .4, STEEL), c(6.2, 9.7, 7.35, 3.8, 3.6, .15, M.gun, { thin: true }),
    ...n(4).map(i => c(4.2 - i * 1.1, 7.1, 7.5, .7, 8.2, .4, i < SLOTS[t] ? M.gun : pcb('#15201f', '#2a3a38'))), ...n(SLOTS[t]).map(i => c(4.35 - i * 1.1, 7.1, 7.35, .4, .5, .15, G, { thin: true })),
    c(11.8, 8.4, 7, 2.2, 6.6, .9, Q), ...n(4).map(i => c(11.6, 8.9 + i * 1.6, 6.8, 2.6, .7, .7, STEEL)), c(5.4, 14.7, 7.1, 6, 1, .8, Q), c(14.5, 9, 6.3, 1.5, 6.6, 1.6, STEEL),
    c(3.2, 3.6, 7.4, 11, .9, .5, M.gun), c(3.2, 5.4, 7.6, 6, .6, .3, M.gun), c(1.6, .8, 7.2, 4, 2.2, .7, Q), c(2.4, 1.4, 7.05, 2.4, 1, .15, G, { light: 12, thin: true }),
    ...n(6).map(i => c(7 + i * 1.1, 7.1, 7.3, .7, .9, .6, i % 2 ? COPPER : STEEL)), c(12.6, 1, 7.4, 1.8, 1.8, .5, BRASS),
  ],
  cpu: (t, col, G, Q) => [
    c(1, 1, 8, 14, 14, 1.2, pcb('#1c3a2a', '#c9a24a')), c(2, 2, 9.2, 12, 12, .5, BRASS), c(2.6, 2.6, 6.9, 10.8, 10.8, 1.1, STEEL), c(3.6, 3.6, 6.5, 8.8, 8.8, .4, WHITE),
    c(5.6, 6.4, 6.3, 4.8, 4.8, .2, G, { light: 14 }), c(6.6, 7.4, 6.15, 2.8, 2.8, .15, Q), ...n(t).map(i => c(4.1 + i * 1.65, 4.3, 6.35, 1.1, 1, .15, G, { light: 14 })), c(1.3, 13.6, 7.8, 1, 1, .2, BRASS),
  ],
  cooler: (t, col, G, Q) => [
    c(4.5, 4.5, 14, 7, 7, 1, COPPER), ...n(4).map(i => c(3.2 + i * 2.7, 2.2, 8, 1, 11.6, 1, COPPER)), c(6, 6, 12.4, 4, 4, 1.6, STEEL),
    ...n(8).map(i => c(1.6, 1.5 + i * 1.7, 5, 12.8, .7, 7.4, STEEL)), c(1.3, 14, 4.8, 13.4, .7, 7.8, Q), ...n(t).map(i => c(3 + i * 2.2, 14.7, 8, 1.2, .2, 1.2, G, { light: 13, thin: true })),
    c(1.4, 1.4, 2.4, 13.2, 1, 2.4, M.gun), c(1.4, 13, 2.4, 13.2, 1, 2.4, M.gun), c(1.4, 2.4, 2.4, 1, 10.6, 2.4, M.gun), c(13.6, 2.4, 2.4, 1, 10.6, 2.4, M.gun), c(2.4, 2.4, 3, 11.2, 10.6, 1, fan(col), { light: 6 }),
  ],
  ram: (t, col, G, Q) => [
    c(7.7, 0, 5.2, .6, 16, 6, pcb('#15201f', col)), c(7.75, .6, 11.2, .5, 14.8, .6, BRASS), c(7.2, .8, 5.2, 1.6, 14.4, 4.4, Q), c(7.35, .8, 4.4, 1.3, 14.4, .8, G, { light: 14 }),
    ...n(t).map(i => c(7, 1.6 + i * 2.7, 6, 2, 1.8, 2.8, STEEL)), c(7.1, 15.2, 5, 1.8, .5, 4.8, M.gun), c(7.1, .3, 5, 1.8, .5, 4.8, M.gun),
  ],
  gpu: (t, col, G, Q) => { const f = [1, 2, 2, 3, 3][t - 1], d = f === 3 ? 4.7 : 5.6, at = [[8], [4.3, 11.3], [2.9, 7.9, 12.9]][f - 1]; return [
    c(0, 4.5, 6.6, 15.6, 7, 2.2, M.gun), c(.2, 4.7, 9.1, 15.2, 6.6, .5, Q), c(.4, 4.3, 8.8, 14.8, 7.2, .3, pcb('#15201f', col)), c(4, 3.7, 8.8, 8, .6, .3, BRASS),
    ...at.map(x => c(x - d / 2, 8 - d / 2, 6.3, d, d, .3, fan(col), { light: 7, thin: true })), ...(f === 1 ? [c(1, 5.6, 6.4, 3.4, 4.8, .2, M.vent, { thin: true }), c(11.6, 5.6, 6.4, 3.4, 4.8, .2, M.vent, { thin: true })] : []),
    c(.3, 11.5, 6.9, 15, .35, 1.4, G, { light: 14 }), c(15.6, 3.8, 6.4, .4, 8.2, 3.2, STEEL), c(3, 11.85, 7.2, 2.2, .5, 1, M.poly), ...(t > 2 ? [c(.3, 4.15, 6.9, 14.5, .35, 1.4, Q)] : []), ...(t > 3 ? n(3).map(i => c(6.4 + i * 2.6, 11.85, 7.2, 1.6, .25, 1, COPPER)) : []),
  ]; },
  ssd: (t, col, G, Q) => [
    c(1, 3, 6.6, 14, 10, 2.6, DARK), c(1.6, 3.6, 6.3, 12.8, 8.8, .3, Q), c(3, 6.2, 6.15, 10, 5.4, .15, label(col), { light: 9 }), ...n(t).map(i => c(3 + i * 2.1, 4.4, 6.15, 1.5, .9, .15, G, { light: 14 })), c(4, 2.4, 7.2, 8, .6, 1.2, BRASS),
  ],
  psu: (t, col, G, Q) => [
    c(0, 3.5, 1, 16, 9, 14, DARK), c(1.4, 4.8, .75, 9.4, 6.4, .25, label(col), { light: 9 }), c(11.6, 5, .8, 3.2, 6, .2, M.vent, { thin: true }), c(2.4, 12.5, 2.4, 11.2, .3, 11.2, fan(col), { faces: { north: M.gun, south: M.gun, east: M.gun, west: M.gun }, light: 5 }),
    c(0, 3.3, .8, 16, .4, .4, Q), ...n(t).map(i => c(-.4, 5 + i * 1.4, 3, .4, 1, 2, M.poly)), c(.4, 11.7, .8, 15.2, .35, .2, G, { light: 14 }),
  ],
};
/** Reserve pleine : 20 000 FE. */
const hours = t => { const m = Math.floor(20000 * LASTS[t] / 1200); return m < 60 ? `${m} min` : `${Math.floor(m / 60)} h ${String(m % 60).padStart(2, '0')}`; };
const KINDS = { // [element, anglais, francais, recette, sorties, socle du premier palier, infobulles]
  mainboard: ['Mainboard', 'Motherboard', 'Carte mère', ['cqc', 'mXm', 'PoP'], 1, 'c', t => [`${SLOTS[t]} memory slots.`, `${SLOTS[t]} emplacements de mémoire.`]],
  cpu: ['Cpu', 'Processor', 'Processeur', ['sms', 'mXm', 'cqc'], 1, 's', t => [`Runs machines up to the ${TIERS[t - 1][1]} tier.`, `Pilote les machines jusqu'au palier ${TIERS[t - 1][1]}.`]],
  cooler: ['Cooler', 'CPU Cooler', 'Ventirad', ['hMh', 'mXm', 'oPo'], 1, 'h', t => [`Cools processors up to the ${TIERS[t - 1][1]} tier.`, `Refroidit les processeurs jusqu'au palier ${TIERS[t - 1][1]}.`]],
  ram: ['Ram', 'Memory Stick', 'Barrette de mémoire', ['sss', 'mXm', 'ccc'], 2, 'q', t => [`${STICK[t]} more machines on the screen.`, `${STICK[t]} machines de plus à l'écran.`]],
  gpu: ['Gpu', 'Graphics Card', 'Carte graphique', ['sqs', 'mXm', 'MhM'], 1, 's', t => [`Scans ${RANGE[t]} blocks around the PC.`, `Scanne ${RANGE[t]} blocs autour du PC.`]],
  ssd: ['Ssd', 'SSD', 'SSD', ['PsP', 'mXm', 'PcP'], 1, 's', t => [`The screen updates every ${REFRESH[t] / 20} s.`, `L'écran se met à jour toutes les ${String(REFRESH[t] / 20).replace('.', ',')} s.`]],
  psu: ['Psu', 'Power Supply', 'Alimentation', ['PoP', 'mXm', 'qMq'], 1, 'q', t => [`A full PC runs ${hours(t)} without a cable.`, `Un PC chargé tient ${hours(t)} sans câble.`]],
};
const VIEW = { mainboard: [18, 208], cpu: [22, 205], cooler: [22, 215], ram: [16, 128], gpu: [18, 206], ssd: [20, 206], psu: [28, 218] };
const show = ([p, y], k) => ({ gui: { rotation: [p, y, 0], scale: [k, k, k] }, ground: { translation: [0, 3, 0], scale: [.4, .4, .4] }, fixed: { scale: [.8, .8, .8], rotation: [0, 180, 0] }, thirdperson_righthand: { rotation: [70, y - 180, 0], translation: [0, 2.5, 1], scale: [.4, .4, .4] }, thirdperson_lefthand: { rotation: [70, y - 180, 0], translation: [0, 2.5, 1], scale: [.4, .4, .4] }, firstperson_righthand: { rotation: [8, y, 0], translation: [0, 2, 0], scale: [.55, .55, .55] }, firstperson_lefthand: { rotation: [8, y, 0], translation: [0, 2, 0], scale: [.55, .55, .55] } });

const K = { P: el('SteelPlate', 'steel_plate'), c: el('CircuitBoard', 'circuit_board'), q: el('Capacitor', 'capacitor'), o: el('CopperCoil', 'copper_coil'), s: el('Engravedsilicon', 'engravedsilicon'), h: el('HeatSink', 'heat_sink'), M: el('ElectricMotor', 'electric_motor'), T: el('Thoriumingot', 'thoriumingot'), G: ['Blocks.GLASS', 'minecraft:glass'], W: ['Blocks.CRAFTING_TABLE', 'minecraft:crafting_table'], S: el('Steel', 'steel'), R: ['Items.REDSTONE', 'minecraft:redstone'] };
const X = (name, reg, rows, extra = {}, count = 1) => { const k = { ...K, ...extra }; craft(name + 'Recipe', reg + '_recipe', rows, Object.fromEntries([...new Set(rows.join(''))].filter(x => x !== ' ').map(x => [x, k[x]])), el(name, reg), count, P); RECIPES.push(reg + '_recipe'); };
const RECIPES = [], NODES = [], BUILT = {}, esc = s => s.replace(/"/g, '\\"');
const node = (id, item, title, text, col, row, cat, sys, ...from) => NODES.push(`            bonus("${id}", "${item}", "${esc(title)}", "${esc(text)}", ${col}, ${row}, ${cat}, SYS_${sys}, ${from.map(x => `"${x}"`).join(', ')});`);

Object.entries(KINDS).forEach(([kind, [name, en, fr, rows, count, base, tips]], ki) => TIERS.forEach(([M1, m, metal, col, paint, frM, ingot, sys, c0], i) => {
  const t = i + 1, N = M1 + name, reg = `${m}_${kind}`, [tip, tipFr] = tips(t), boxes = SHAPES[kind](t, col, M.glow(col), M.paint(paint, .05));
  mc.item(N, `${M1} ${en}`, { reg, tab: TAB, p: `${P}/pieces`, stack: 16, rarity: ['COMMON', 'COMMON', 'UNCOMMON', 'RARE', 'EPIC'][i], tip: [tip] });
  mc.lang(`item.uranium.${reg}`, `${M1} ${en}`, `${fr} ${frM}`); mc.lang(`item.uranium.${reg}.description_0`, tip, tipFr);
  BUILT[kind] = boxes; const { q } = model(reg, boxes, 200 + ki * 10 + i, reg, show(VIEW[kind], kind === 'mainboard' ? .82 : kind === 'cpu' ? .92 : .95));
  // MCreator donne au modele la texture d'objet du meme nom pour les particules : une vraie petite image, pas un damier
  const S = 4, big = render(q, { w: 128, h: 128, yaw: VIEW[kind][1], pitch: VIEW[kind][0], bg: null, pad: 4 }), o = new Img(32, 32); for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) { const p = big.get(x * S + 2, y * S + 2); if (p[3]) o.set(x, y, p); } o.save(mc.abs(`${A}textures/item/${reg}.png`));
  mc.json(`${A}models/item/${reg}.json`, { parent: `uranium:custom/${reg}`, textures: { 0: `uranium:block/${reg}`, particle: `uranium:item/${reg}` } });
  const f = `elements/${N}.mod.json`, d = JSON.parse(mc.read(f)); Object.assign(d.definition, { renderType: 1, texture: reg, customModelName: `${reg}:default`, guiTexture: '' }); mc.json(f, d);
  X(N, reg, rows, { m: metal, X: i ? el(TIERS[i - 1][0] + name, `${TIERS[i - 1][1]}_${kind}`) : K[base] }, count);
  node(`pc_${m}_${kind}`, reg, `${M1} ${en.toLowerCase().replace('cpu', 'CPU').replace('ssd', 'SSD')}`, tip, c0 + ki, 52, 'MATIERE', sys, ingot, i ? `pc_${TIERS[i - 1][1]}_${kind}` : 'pc_bench');
}));

// ------------------------------------------------------------------ boitier : la vitre est la face avant, on voit tout le montage
const shell = lit => { const G = lit ? M.glow(CYAN) : M.gun, L = lit ? { light: 14, thin: true } : { thin: true }; return [
  ...[[1, 4], [13, 4], [1, 11.5], [13, 11.5]].map(([x, z]) => c(x, 0, z, 2, .6, 1.5, M.poly)), c(.5, .6, 3.5, 15, .8, 10, M.dark), c(.5, 14.8, 3.5, 15, .8, 10, M.dark), c(.5, 1.4, 12.7, 15, 13.4, .8, M.panel),
  c(14.7, 1.4, 3.5, .8, 13.4, 9.2, M.steel, { faces: { east: M.vent } }), c(.5, 1.4, 3.5, .8, 13.4, 9.2, M.steel, { faces: { west: M.vent } }),
  ...n(3).map(i => c(1.3, 1.6 + i * 4.4, 5.6, .8, 4.2, 4.2, M.gun, { faces: { east: fan(CYAN, lit) }, ...(lit ? { light: 8 } : {}) })), c(1.3, 1.4, 3.6, 13.4, 13.4, .15, glass, { thin: true, skip: ['up', 'down', 'east', 'west', 'south'] }),
  c(1.3, 15, 3.35, 13.4, .35, .15, G, L), c(1.3, .8, 3.35, 13.4, .35, .15, G, L), c(2, 15.6, 5, 12, .25, 7, M.vent, { thin: true }), c(12.4, 15.6, 3.9, 1.2, .25, .8, G, L), c(3.4, 1.4, 6.4, 2.6, .25, 4, M.steel),
]; };
const screenPx = (x, y, w, h) => { const u = x / w, v = y / h; if (v < .13) return [...hex(u > .9 ? '#57d66b' : '#1d3a44'), .8]; if (u < .3) { const r = Math.hypot((u - .15) * 2.2, v - .5); return Math.abs(r - .2) < .025 || (x * 5 + y * 3) % 29 === 0 ? [...hex(CYAN), 1] : [...hex('#0c1a20'), .8]; } const row = Math.floor((v - .16) * 8), q = ((v - .16) * 8) % 1; if (q > .72 || q < .1) return [...hex('#0c1418'), .8]; return u < .36 ? [...hex(['#57d66b', '#4fb4ff', '#57d66b', '#f0b93a', '#57d66b', '#ff6a4d', '#4fb4ff'][row] || '#57d66b'), 1] : u < .4 + .06 * ((row * 5) % 7) ? [...hex('#c9d6e2'), 1] : u > .84 ? [...hex('#2f7f52'), 1] : [...hex('#1b2830'), .8]; };
const monitor = lit => [
  c(4.2, 0, 5.6, 7.6, .8, 6, M.dark), c(5, .8, 6.6, 6, .3, 4, M.steel), c(7, 1.1, 8.6, 2, 5, 1.4, M.steel), c(.4, 4, 6.6, 15.2, 10.4, 1.4, M.poly), c(4, 5.8, 8, 8, 6.4, 1.2, M.vent, { faces: { up: M.gun, down: M.gun, east: M.gun, west: M.gun } }),
  c(1.1, 5, 6.35, 13.8, 8.7, .25, lit ? screenPx : (x, y, w, h) => [...mul(hex('#14181d'), (x + y) % 40 < 6 ? 1.5 : 1), 0], { ...(lit ? { light: 14 } : {}), faces: Object.fromEntries(['up', 'down', 'east', 'west'].map(f => [f, M.gun])) }), c(7.4, 4.3, 6.4, 1.2, .3, .2, lit ? M.glow('#57d66b') : M.glow('#ff4b4b'), { light: 12, thin: true }),
];
const table3 = [
  c(0, 13.4, 0, 16, 2.6, 16, M.steel, { faces: { up: M.panel } }), c(1.2, 16, 2.2, 13.6, .2, 12.4, (x, y, w, h) => x < 2 || y < 2 || x >= w - 2 || y >= h - 2 ? [...hex('#c9a24a'), 0] : [...hex((x % 8 && y % 8) ? '#23424f' : '#2f5a6b'), 0]), ...[[.6, .6], [13.4, .6], [.6, 13.4], [13.4, 13.4]].map(([x, z]) => c(x, 0, z, 2, 13.4, 2, M.dark)),
  c(1, 3, 1, 14, .8, 14, M.grate), c(2.8, 9.4, 1.2, 10.4, 4, 12.6, M.paint('#3d5a68', .2)), c(3.4, 10, .9, 4.4, 2.8, .3, M.steel), c(8.2, 10, .9, 4.4, 2.8, .3, M.steel), c(5, 11.2, .6, 1.2, .5, .3, M.brass), c(9.8, 11.2, .6, 1.2, .5, .3, M.brass),
  c(2.6, 3.8, 4, 4.4, 3.2, 6, M.paint('#8c3b2c', .2)), c(9, 3.8, 5, 4, 2, 5, M.copper), c(.2, 14.4, -.2, 15.6, .6, .2, M.hazard, { thin: true }),
];

const TIPS = {
  pc_case: ['Fill it on a PC bench. It keeps its parts when you break it.', 'Feed it with a cable. Right-click: on / off.', 'À remplir sur un établi de PC. Il garde ses pièces quand on le casse.', 'Se branche sur un câble. Clic droit : marche / arrêt.'],
  pc_bench: ['Right-click: put a PC case, then its parts. Empty hand: take the last part out.', 'Sneak + empty hand: take the case back.', 'Clic droit : poser un boîtier, puis ses pièces. Main vide : retirer la dernière.', 'Accroupi, main vide : reprendre le boîtier.'],
  pc_monitor: ['Link it to a PC with a video cable, up to 16 blocks away.', 'Shows the machines around the PC, and opens them from here.', 'À relier à un PC avec un câble vidéo, jusqu\'à 16 blocs.', 'Montre les machines autour du PC, et les ouvre d\'ici.'],
  video_cable: ['Right-click the PC, then the screen.', 'Clic droit sur le PC, puis sur l\'écran.'],
};
for (const [name, reg, en, fr, off, on, slots, seed] of [['PcCase', 'pc_case', 'PC Case', 'Boîtier de PC', shell(false), shell(true), 10, 301], ['PcBench', 'pc_bench', 'PC Bench', 'Établi de PC', table3, table3, 1, 302], ['PcMonitor', 'pc_monitor', 'PC Screen', 'Écran de PC', monitor(false), monitor(true), 0, 303]]) {
  const t = TIPS[reg]; cloneBlock('TurbineController', name, en, t.slice(0, 2), { slots, formed: true, boxes: off, on, seed, p: P, tab: TAB });
  mc.lang(`block.uranium.${reg}`, en, fr); mc.lang(`item.uranium.${reg}`, en, fr); [0, 1].forEach(i => mc.lang(`block.uranium.${reg}.description_${i}`, t[i], t[i + 2]));
  // ni entonnoir ni bus dans ces blocs : leurs cases ne prennent que des pieces, posees a la main
  const f = `${J}block/entity/${name}BlockEntity.java`; mc.write(f, mc.read(f).replace('return IntStream.range(0, this.getContainerSize()).toArray();', 'return new int[0];').replace('\nimport java.util.stream.IntStream;\n', '').replace(/(boolean canPlaceItem\([^)]*\) \{\n\t\treturn )true/, '$1false'));
  // MCreator oublie les blocs verrouilles dans ses listes d'outils : recuperables avec n'importe quoi, et inscrits a la main pour que la pioche aille vite
  const g = `${J}block/${name}Block.java`; mc.write(g, mc.read(g).replace('.requiresCorrectToolForDrops()', '')); const h = `elements/${name}.mod.json`, q = JSON.parse(mc.read(h)); q.definition.requiresCorrectTool = false; mc.json(h, q);
  const T = mc.R.tag_elements['BLOCKS:minecraft:mineable/pickaxe']; if (!T.includes('CUSTOM:' + name)) T.push('CUSTOM:' + name);
  const I = 'src/main/resources/data/minecraft/tags/block/needs_iron_tool.json', L = JSON.parse(mc.read(I)); L.values = L.values.filter(v => v !== 'uranium:' + reg); mc.json(I, L);
  mc.R.mod_elements.find(e => e.name === name).locked_code = true; // modifie a la main ci-dessus : MCreator ne doit pas le regenerer
}
for (const s of ['', '_on']) glassy('pc_case' + s);
{ // le boitier : ses pieces restent dedans quand on le casse, et il a une reserve de FE
  const f = `${J}block/entity/PcCaseBlockEntity.java`; let e = mc.read(f);
  e = e.replace('\t@Override\n\tpublic void loadAdditional', '\t@Override\n\tpublic void preRemoveSideEffects(BlockPos blockpos, BlockState blockstate) {\n\t}\n\n\t@Override\n\tpublic void loadAdditional')
    .replace('ContainerHelper.loadAllItems(valueInput, this.stacks);', 'ContainerHelper.loadAllItems(valueInput, this.stacks);\n\t\tvalueInput.child("energyStorage").ifPresent(input -> energyStorage.deserialize(input));')
    .replace('ContainerHelper.saveAllItems(valueOutput, this.stacks);', 'ContainerHelper.saveAllItems(valueOutput, this.stacks);\n\t\tenergyStorage.serialize(valueOutput.child("energyStorage"));')
    .replace(/\n\}\s*$/, '\n\n\tprivate final SimpleEnergyHandler energyStorage = new SimpleEnergyHandler(20000, 20000, 20000, 0) {\n\t\t@Override\n\t\tprotected void onEnergyChanged(int previousAmount) {\n\t\t\tsetChanged(); // rien a montrer au client : pas de paquet a chaque tick\n\t\t}\n\t};\n\n\tpublic SimpleEnergyHandler getEnergyStorage() {\n\t\treturn energyStorage;\n\t}\n}')
    .replace('import net.minecraft.world.level.storage.ValueOutput;', 'import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;\n\nimport net.minecraft.world.level.storage.ValueOutput;');
  mc.write(f, e); // la prise est declaree dans UraniumComputer.plugs
  const g = `${D}loot_table/blocks/pc_case.json`, o = JSON.parse(mc.read(g)); o.pools[0].entries[0].functions = [{ function: 'minecraft:copy_components', source: 'block_entity', include: ['minecraft:custom_name', 'minecraft:container'] }]; mc.json(g, o);
}
mc.item('VideoCable', 'Video Cable', { reg: 'video_cable', tab: TAB, p: P, stack: 16, tip: [TIPS.video_cable[0]] }); mc.lang('item.uranium.video_cable', 'Video Cable', 'Câble vidéo'); mc.lang('item.uranium.video_cable.description_0', ...TIPS.video_cable);
icon(['bbb.........', 'bGbk........', 'bGbkk.......', 'bbb.kk......', '.....kk.....', '..kkkkk.....', '.kk.........', '.k..kkkk....', '.kk.k..kk...', '..kkk...kbbb', '.........bGb', '.........bbb'], { b: '#8f98a1', G: CYAN, k: '#3d444c' }).save(mc.abs(`${A}textures/item/video_cable.png`));
X('PcBench', 'pc_bench', ['PPP', 'cWc', 'STS']); X('PcCase', 'pc_case', ['PTP', 'G P', 'PTP']); X('PcMonitor', 'pc_monitor', ['PPP', 'GTG', 'cSc']); X('VideoCable', 'video_cable', ['oRo'], {}, 2);
node('pc_bench', 'pc_bench', 'PC bench', 'Put a PC case on it, then its parts one by one: motherboard, processor, cooler, memory, graphics card, SSD, power supply. Everything you add shows in the case.', 0, 53, 'MACHINE', 'THORIUM', 'th_ingot', 'cp_circuit');
node('pc_case', 'pc_case', 'PC case', 'Finished on the bench, it stands anywhere near a cable. It keeps its parts when you break it.', 1, 53, 'MACHINE', 'THORIUM', 'pc_bench');
node('pc_monitor', 'pc_monitor', 'PC screen', 'Every machine around the PC on one screen: what it does, its power, and its own interface, opened from here. Better parts reach further and run higher tiers.', 2, 53, 'MACHINE', 'THORIUM', 'pc_bench');
node('pc_cable', 'video_cable', 'Video cable', 'Right-click the PC, then the screen. 16 blocks at most. You get it back with the screen.', 3, 53, 'MATIERE', 'THORIUM', 'pc_monitor');

// ------------------------------------------------------------------ controles
{ // aucune piece ne traverse sa voisine ni le boitier, une fois montee
  const at = (b, [x, y, z, k]) => [0, 1, 2].map(i => { const o = [x, y, z][i] + k * (b.p[i] - 8); return [o, o + k * b.s[i]]; }), box = l => [0, 1, 2].map(i => [Math.min(...l.map(b => b[i][0])), Math.max(...l.map(b => b[i][1]))]), hit = (a, b) => [0, 1, 2].every(i => a[i][0] < b[i][1] - .02 && b[i][0] < a[i][1] - .02);
  const slots = ['mainboard', 'cpu', 'cooler', 'ram', 'ram', 'ram', 'ram', 'gpu', 'ssd', 'psu'], bad = []; if (PLACE.length !== slots.length) throw new Error('PLACE : ' + PLACE.length);
  const parts = slots.map((s, i) => BUILT[s].map(b => at(b, PLACE[i]))), walls = shell(false).filter(b => b.m !== glass).map(b => at(b, [8, 8, 8, 1])), whole = parts.map(box);
  for (let i = 1; i < 10; i++) for (let j = i + 1; j < 10; j++) if (hit(whole[i], whole[j])) bad.push(`${slots[i]} ${i} / ${slots[j]} ${j}`); // la carte mere porte les autres : contact normal
  parts.forEach((p, i) => { if (p.some(b => walls.some(w => hit(b, w)))) bad.push(`${slots[i]} ${i} / boitier`); if (whole[i][2][0] < 3.75) bad.push(`${slots[i]} ${i} / vitre`); });
  if (bad.length) throw new Error('pieces qui se touchent : ' + bad.join(', '));
  const kit = slots.flatMap((s, i) => BUILT[s].map(b => ({ ...b, p: at(b, PLACE[i]).map(v => v[0]), s: b.s.map(v => v * PLACE[i][3]), thin: true }))); // apercu du PC monte, au plutonium
  BOARD.push(['monte', render(quads([...shell(true).filter(b => b.m !== glass), ...kit], 9), { w: 300, h: 300, yaw: 200, pitch: 12 })]);
}
{ // chaque machine de la liste existe
  const reg = new Set(mc.R.mod_elements.map(e => e.registry_name)), ids = [...SRC.slice(SRC.indexOf('DRIVEN = {'), SRC.indexOf('TIER = new')).matchAll(/"([a-z_ ]+)"/g)].flatMap(m => m[1].split(' ')), lost = ids.filter(i => !reg.has(i)); if (lost.length || ids.length < 40) throw new Error('machines inconnues : ' + lost);
}

// ------------------------------------------------------------------ arbre : noeuds et index des recettes, remplaces a chaque passage
{ const f = `${J}UraniumTechTree.java`, t = mc.read(f), nl = t.includes('\r\n') ? '\r\n' : '\n', ls = t.split(nl).filter(l => !/^ +bonus\("pc_/.test(l) && !l.includes('// PC de gestion')), i = ls.findIndex(l => l.includes('bonus("fd_glowfin"')); if (i < 0) throw new Error('noeud fd_glowfin');
  ls.splice(i, 0, '            // PC de gestion (tools/atelier/computer.js, moteur : UraniumComputer) : une ligne par metal, tout en bonus', ...NODES);
  const k = ls.findIndex(l => l.includes('RECIPE_FILES = {')), all = ls.join('\n'), add = RECIPES.map(r => `"${r}"`).filter(x => !all.includes(x)); if (add.length) ls.splice(k + 1, 0, '                ' + add.join(', ') + ',');
  mc.write(f, ls.join(nl)); }
mc.element('UraniumComputer', 'code', { reg: 'uranium_computer', locked: true, path: P, files: [`${J}UraniumComputer.java`] });
mc.save(); console.log(RECIPES.length, 'recettes,', NODES.length, 'noeuds');
if (process.argv[2]) sheet(BOARD, process.argv[2], { cols: 8, cell: 230 });
