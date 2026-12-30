// Electricite par fils tendus (2026-12-29, demande de Frivolus). Modeles, textures, etats, butin, textes et recettes des blocs et objets de UraniumWires.java.
// node tools/atelier/electricite.js [planche.png]   (MCreator FERME). Dessins originaux, faits ici.
//
// AJOUTER UN RANG DE CABLE : une ligne dans WIRES ci-dessous, la meme ligne (memes chiffres) dans l'enum Wire de UraniumWires.java, a la meme place ; puis une recette plus bas et une case dans UraniumTechTree.
const mc = require('./mc.js'), { cube: c, model, blockModel, build, BOARD, M, sheet } = require('./blocks.js'), { Img, hex, mul, mix, h2, icon, dull } = require('./art.js'), { A, D, J } = mc, { hull, post: beam, collar, danger, grille, worn, metal, plated, porcelain, rim, gun } = require('./da.js');
const T = `${A}textures/item/`, u = id => id.includes(':') ? id : 'uranium:' + id;

// ------------------------------------------------------------------ fils : id, nom, volts, amperes, portee, brins [clair, sombre], bague, phrase
const WIRES = [
  ['copper_wire', 'Copper Wire', 240, 40, 24, ['#d98a52', '#8f4f2a'], null, 'For low voltage and short lines.'],
  ['heavy_wire', 'Heavy Wire', 600, 160, 32, ['#4a4f57', '#24272c'], '#c9773f', 'Thick, sheathed in lead: loses four times less than copper wire.'],
  ['high_voltage_wire', 'High Voltage Wire', 5000, 100, 64, ['#c8d0d6', '#78828b'], null, 'Bare steel and copper, for lines at 2,400 V.'],
  ['superconducting_wire', 'Superconducting Wire', 10000, 1000, 96, ['#a9ecff', '#3f8fc0'], '#b07cff', 'Loses nothing at all.'],
];
if (WIRES.length > 7) throw new Error('la texture des fils a 7 lignes : agrandir wires.png et UraniumWiresClient (row, wide)');
const num = n => n.toLocaleString('en-US');
{ // une bande de 8 pixels par rang : brins torsades ; la huitieme, claire, sert aux bornes
  const im = new Img(64, 64);
  WIRES.forEach(([, , , , , [a, b], ring], n) => { for (let y = 0; y < 8; y++) for (let x = 0; x < 64; x++) { const k = ((x + y * 2) % 8) / 8, edge = y === 0 || y === 7 ? .8 : 1; let q = mix(hex(b), hex(a), k < .15 ? 0 : k < .5 ? 1 : .55); if (ring && x % 32 < 4) q = mul(hex(ring), x % 32 === 0 || x % 32 === 3 ? .7 : 1.1); im.set(x, n * 8 + y, [...mul(q, edge * (.94 + .12 * h2(x, y, n))), 255]); } });
  for (let n = WIRES.length; n < 8; n++) for (let y = 0; y < 8; y++) for (let x = 0; x < 64; x++) im.set(x, n * 8 + y, [...mul([255, 255, 255], .9 + .1 * h2(x >> 1, y, 5)), 255]);
  im.save(mc.abs(`${A}textures/block/wires.png`));
}
/** Une bobine de fil, vue de trois quarts. */
function coil([a, b], ring) {
  const im = new Img(16, 16), put = (x, y, q) => im.set(x, y, [...q, 255]);
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
    const X = x - 7.5, Y = (y - 7.5) * 1.12, d = Math.hypot(X, Y), t = Math.atan2(Y, X);
    if (d > 6.9 || d < 2.4) continue;
    if (d > 6.2 || d < 3) { put(x, y, hex('#14161a')); continue; }
    const turn = (Math.floor(d * 1.6 + t * .32) & 1), k = .78 + .34 * (1 - (Y + X) / 14); let q = mul(mix(hex(b), hex(a), turn ? .95 : .35), k);
    if (ring && (Math.abs(((t + Math.PI * 2.25) % (Math.PI / 2)) - Math.PI / 4) < .16)) q = mul(hex(ring), k);
    put(x, y, q);
  }
  for (const [x, y] of [[13, 12], [14, 13], [14, 14]]) put(x, y, hex(a)); // le bout libre
  return im;
}
const simple = (id, im) => { im.save(mc.abs(`${T}${id}.png`)); BOARD.push([id, im]); mc.json(`${A}items/${id}.json`, { model: { type: 'minecraft:model', model: `uranium:item/${id}` } }); mc.json(`${A}models/item/${id}.json`, { parent: 'item/generated', textures: { layer0: `uranium:item/${id}` } }); };
const words = (kind, id, title, tip) => { mc.lang(`${kind}.uranium.${id}`, title); tip.forEach((s, i) => mc.lang(`${kind}.uranium.${id}.description_${i}`, s)); };
for (const [id, title, v, a, reach, col, ring, say] of WIRES) { simple(id, coil(col, ring)); words('item', id, title, [`${num(v)} V, ${num(a)} A, ${reach} blocks from one terminal to the next.`, say, 'Right-click a terminal, then another. One wire covers 4 blocks.']); }
simple('wire_cutters', icon(['..a......a..', '..ab....ab..', '...ab..ab...', '...aabaab...', '....abab....', '....acdb....', '....rcdr....', '...rr..rr...', '..rR....rR..', '..rR....rR..', '..rR....rR..', '...r....r...'], { a: '#c3cbd2', b: '#7c868f', c: '#e8edf1', d: '#4a5159', r: '#c9402f', R: '#7f2219' }));
words('item', 'wire_cutters', 'Wire Cutters', ['Right-click a wire, or a terminal to remove its last wire.', 'Sneak + right-click a terminal removes all its wires. You get them back.']);
simple('multimeter', icon(['.yyyyyyyy..', '.yggggggy..', '.ygGgGGgy..', '.yggggggy..', '.ykkkkkky..', '.ykkwkkky..', '.ykwowkky..', '.ykkwkkky..', '.yyyyyyyy..', '..r....k...', '..r....k...', '..rr...kk..'], { y: '#e0a52a', g: '#9fbf8f', G: '#24331f', k: '#25282d', w: '#8a939c', o: '#e8edf1', r: '#c9402f' }));
words('item', 'multimeter', 'Multimeter', ['Look at a terminal or a wire: volts, amperes, what is wrong.', 'Right-click a terminal for the whole network.']);

// ------------------------------------------------------------------ matieres propres a l'electricite
const lamp0 = col => dull(M.glow(col)), cream = porcelain('#8d8672'), brown = porcelain('#6e3d2d'), bus = worn('#c87446'), fins = (x, y, w, h, s) => { const k = x % 6; return k === 0 ? [98, 106, 116, 0] : k > 3 ? [13, 15, 19, 0] : beam(x, y, w, h, s); };
const winding = (x, y, w, h, s) => [...mul(hex('#8a5236'), (y % 5 === 0 ? .55 : y % 5 === 1 ? 1.25 : .95) * (.9 + .16 * h2(x >> 2, y, s))), 0];
const flat = col => () => [...hex(col), 0], ROT = [['north', 0], ['east', 90], ['south', 180], ['west', 270]];
/** Isolateur a jupes : ny jupes, du bas y a la borne. */
const stack = (x, z, y, h, r, mat, n) => { const o = [], each = h / n; for (let i = 0; i < n; i++) { o.push(c(x - r, y + i * each, z - r, 2 * r, each * .55, 2 * r, mat), c(x - r * .6, y + (i + .55) * each, z - r * .6, 1.2 * r, each * .45, 1.2 * r, mat)); } o.push(c(x - r * .42, y + h, z - r * .42, r * .84, .8, r * .84, bus)); return o; };

/** Bloc sans element MCreator : modele, objet, butin, textes. */
function put(id, title, tip, boxes, seed, state) {
  model(id, boxes, seed); blockModel(id, id);
  mc.json(`${A}blockstates/${id}.json`, state);
  mc.json(`${A}items/${id}.json`, { model: { type: 'minecraft:model', model: `uranium:item/${id}` } });
  mc.json(`${A}models/item/${id}.json`, { parent: `uranium:block/${id}` });
  mc.json(`${D}loot_table/blocks/${id}.json`, { type: 'minecraft:block', random_sequence: `uranium:blocks/${id}`, pools: [{ rolls: 1, conditions: [{ condition: 'minecraft:survives_explosion' }], entries: [{ type: 'minecraft:item', name: `uranium:${id}` }] }] });
  words('block', id, title, tip); mc.lang(`item.uranium.${id}`, title);
}
const part = (id, boxes, seed) => { model(id, boxes, seed); blockModel(id, id); }, m = (id, r = {}) => ({ model: `uranium:block/${id}`, ...r }), y = a => a ? { y: a } : {};
const six = id => ({ variants: { 'facing=up': m(id), 'facing=down': m(id, { x: 180 }), 'facing=north': m(id, { x: 90 }), 'facing=east': m(id, { x: 90, y: 90 }), 'facing=south': m(id, { x: 90, y: 180 }), 'facing=west': m(id, { x: 90, y: 270 }) } });
const turned = (id, more) => ({ multipart: [...ROT.map(([f, a]) => ({ when: { facing: f }, apply: m(id, y(a)) })), ...more.flatMap(([when, part]) => ROT.map(([f, a]) => ({ when: { facing: f, ...when }, apply: m(part, y(a)) })))] });

put('wire_connector', 'Wire Connector', ['Joins up to 8 wires. Goes on any side of a block.', 'Holds 600 V: high voltage needs an insulator.'], [c(5, 0, 5, 6, 1.1, 6, plated(hull, { inset: 5 })), c(5.7, 1.1, 5.7, 4.6, .4, 4.6, collar), ...stack(8, 8, 1.5, 5.7, 2.3, cream, 2)], 301, six('wire_connector'));
put('high_voltage_insulator', 'High Voltage Insulator', ['Joins up to 8 wires. Holds 12,000 V.', 'Goes on any side of a block, or on top of a pole.'], [c(4, 0, 4, 8, 1.5, 8, plated(hull, { inset: 6 })), c(5.2, 1.5, 5.2, 5.6, .8, 5.6, collar), ...stack(8, 8, 2.3, 10.6, 3, brown, 4)], 302, six('high_voltage_insulator'));
const post = (h = 16) => [c(6.5, 0, 6.5, 3, h, 3, hull), ...[[5, 5], [10, 5], [5, 10], [10, 10]].map(([x, z]) => c(x, 0, z, 1, h, 1, beam)), c(5.3, 3, 5.3, 5.4, 1, 5.4, collar), c(5.3, 11, 5.3, 5.4, 1, 5.4, collar)];
put('power_pole', 'Power Pole', ['Stack them, then put a crossarm or an insulator on top.'], post(), 303, { variants: { '': m('power_pole') } });
put('pole_crossarm', 'Pole Crossarm', ['Two separate lines on one pole. Each side holds 6 wires and 12,000 V.'], [...post(), c(-5, 7.3, 6.7, 26, 2.2, 2.6, beam), c(-5.4, 7, 6.4, .8, 2.8, 3.2, danger), c(20.6, 7, 6.4, .8, 2.8, 3.2, danger), c(1, 5, 7.4, 5, 1, 1.2, hull, { rot: ['z', 22.5] }), c(10, 5, 7.4, 5, 1, 1.2, hull, { rot: ['z', -22.5] }), ...stack(-3.52, 8, 9.5, 3.9, 1.7, brown, 2), ...stack(19.52, 8, 9.5, 3.9, 1.7, brown, 2)], 304, { variants: Object.fromEntries(ROT.map(([f, a]) => [`facing=${f}`, m('pole_crossarm', y(a))])) });

// voyants des transformateurs : deux fleches, basse vers haute ou l'inverse
const lamp = (id, x, col, on) => part(id, [c(x, 9, .7, 2, 2, .5, on ? lamp0(col) : flat('#1d2126'), on ? { light: 9 } : {})], 320);
for (const [n, h] of [['transformer', 14], ['heavy_transformer', 16]]) {
  const big = n[0] === 'h', x0 = big ? 0 : 1, z0 = big ? 1 : 2, w = 16 - 2 * x0, d = 16 - 2 * z0, tank = plated(metal(big ? '#2b352f' : '#363f3a', big ? '#46544a' : '#535f56', .64));
  put(n, big ? 'Heavy Transformer' : 'Transformer', [`Turns 120 V into 2,400 V, or back. Up to ${big ? '24,000' : '2,000'} FE per tick, loses ${big ? 2 : 4}%.`, 'The short terminal is low voltage, the tall one high voltage.', 'Right-click to change direction.'], [
    c(x0, 0, z0, w, 1.4, d, plated(hull)), c(x0 + 1, 1.4, z0 + 1, w - 2, h - 3, d - 2, tank), c(x0 + .4, h - 1.6, z0 + .4, w - .8, 1.6, d - .8, plated(hull)),
    c(x0, 3, z0 + 2.2, 1, h - 6, d - 4.4, fins), c(15 - x0, 3, z0 + 2.2, 1, h - 6, d - 4.4, fins), c(x0 + 2.5, 3, 15 - z0, w - 5, h - 6, 1, fins),
    c(4, 3, z0 + .4, 8, 4, .6, winding), c(3.4, 2.6, z0 + .2, .6, 4.8, .9, collar), c(12, 2.6, z0 + .2, .6, 4.8, .9, collar), c(4, 7.2, z0 + .3, 8, .6, .7, beam),
    ...stack(4, 8, h, 17.3 - h - .8, 1.5, cream, big ? 1 : 2), ...stack(12, 8, h, 22.7 - h - .8, 2, brown, big ? 3 : 4)], big ? 306 : 305,
    turned(n, [[{ on: 'true' }, n + '_up'], [{ on: 'false' }, n + '_down']]));
  const arrow = (up) => { const z = z0 + .25, q = lamp0(up ? '#6ac8ff' : '#ffb84a'); return [c(5, 9.4, z, 6, 1, .8, q, { light: 10 }), ...(up ? [c(9.4, 8.6, z, 1, 2.6, .8, q, { light: 10 }), c(8.4, 7.9, z, 1, 4, .8, q, { light: 10 })] : [c(5.6, 8.6, z, 1, 2.6, .8, q, { light: 10 }), c(6.6, 7.9, z, 1, 4, .8, q, { light: 10 })])]; };
  part(n + '_up', arrow(true), 321); part(n + '_down', arrow(false), 322); // la fleche va vers la borne qui sort
}
put('circuit_breaker', 'Circuit Breaker', ['Between two lines: opens before the wires burn. Right-click to open or close it.', 'Sneak + right-click empty-handed sets it: 15, 35, 90, 150 or 400 A.', 'A redstone signal holds it open.'], [c(2, 0, 5, 12, 13, 10, plated(beam, { inset: 7 })), c(1.5, 0, 4.6, 13, 1, 10.8, hull), c(5.6, 3, 4.4, 4.8, 7, .6, gun), c(3, 11, 4.6, 10, .9, .4, danger), c(14, 3, 7, .4, 7, 6, grille), c(1.6, 3, 7, .4, 7, 6, grille), ...stack(4.48, 9.92, 13, 2.2, 1.4, cream, 1), ...stack(11.52, 9.92, 13, 2.2, 1.4, cream, 1)], 307,
  turned('circuit_breaker', [[{ on: 'true' }, 'circuit_breaker_on'], [{ on: 'false' }, 'circuit_breaker_off'], ...[0, 1, 2, 3, 4].map(i => [{ rating: String(i) }, 'circuit_breaker_r' + i])]));
part('circuit_breaker_on', [c(7, 6.6, 3, 2, 2.6, 1.6, worn('#c9402f')), c(3.2, 8.6, 4.5, 1.4, 1.4, .5, lamp0('#58d26e'), { light: 8 })], 323);
part('circuit_breaker_off', [c(7, 3.6, 3, 2, 2.6, 1.6, worn('#c9402f')), c(3.2, 8.6, 4.5, 1.4, 1.4, .5, lamp0('#ff5a3c'), { light: 8 })], 324);
for (let i = 0; i < 5; i++) part('circuit_breaker_r' + i, [0, 1, 2, 3, 4].map(k => c(11.6, 2.6 + k * 1.6, 4.5, 1.4, 1, .5, k <= i ? lamp0('#ffb84a') : flat('#1d2126'), k <= i ? { light: 6 } : {})), 330 + i);
put('alternator', 'Alternator', ['Flowing water against it turns it: 15 FE per tick for each block of it, 60 at most.', 'Low voltage, 120 V.'], [c(1, 0, 2, 14, 1.6, 12, plated(hull)), c(3, 1.6, 2.5, 10, 10.4, 2, plated(collar, { inset: 6 })), c(3, 1.6, 11.5, 10, 10.4, 2, plated(collar, { inset: 6 })), c(2, 3, 4.5, 12, 8, 7, fins), c(3.4, 2, 4.8, 9.2, 10.4, 6.4, winding), c(6, 5, 13.5, 4, 4, 2.5, gun), c(5.4, 4.4, 1.9, 5.2, 5.2, .6, grille), c(5, 12.4, 7.4, 6, .8, 4.4, hull), c(1.6, 6, 4.2, 12.8, 1.2, 7.6, beam), ...stack(8, 9.92, 13.2, 2.3, 1.4, cream, 1)], 308,
  turned('alternator', [[{ on: 'true' }, 'alternator_on']]));
part('alternator_on', [c(11, 9.8, 2.1, 1.2, 1.2, .5, lamp0('#58d26e'), { light: 8 })], 325);

// ------------------------------------------------------------------ recettes
const craft = (reg, pattern, key, out, count = 1) => mc.recipe(reg, { type: 'minecraft:crafting_shaped', category: 'misc', pattern, key: Object.fromEntries(Object.entries(key).map(([k, v]) => [k, /:/.test(v) ? v : u(v)])), result: { id: u(out), count } });
const V = i => 'minecraft:' + i;
craft('copper_wire_recipe', ['ccc', 'w  '], { c: V('copper_ingot'), w: '#minecraft:wool' }, 'copper_wire', 8);
craft('heavy_wire_recipe', ['www', ' l ', 'www'], { w: 'copper_wire', l: 'lead_plate' }, 'heavy_wire', 4);
craft('high_voltage_wire_recipe', ['wsw', 'wsw'], { w: 'heavy_wire', s: 'steel' }, 'high_voltage_wire', 4);
craft('superconducting_wire_recipe', ['ipi', 'www', 'ipi'], { i: V('blue_ice'), p: 'plutoniumingot', w: 'high_voltage_wire' }, 'superconducting_wire', 3);
craft('wire_connector_recipe', [' w ', ' b ', ' p '], { w: 'copper_wire', b: V('brick'), p: 'steel_plate' }, 'wire_connector', 4);
craft('high_voltage_insulator_recipe', [' w ', 'ttt', ' p '], { w: 'copper_wire', t: V('terracotta'), p: 'steel_plate' }, 'high_voltage_insulator', 3);
craft('power_pole_recipe', ['b', 'p', 'b'], { b: V('iron_bars'), p: 'steel_plate' }, 'power_pole', 6);
craft('pole_crossarm_recipe', ['i i', 'ppp', ' o '], { i: 'high_voltage_insulator', p: 'steel_plate', o: 'power_pole' }, 'pole_crossarm', 1);
craft('transformer_recipe', ['w h', 'cIc', 'ppp'], { w: 'copper_wire', h: 'high_voltage_wire', c: 'copper_coil', I: V('iron_block'), p: 'steel_plate' }, 'transformer', 1);
craft('heavy_transformer_recipe', ['ltl', 'tCt', 'lkl'], { l: 'lead_plate', t: 'transformer', C: 'machine_casing', k: 'control_unit' }, 'heavy_transformer', 1);
craft('circuit_breaker_recipe', ['wLw', 'pcp', 'ppp'], { w: 'copper_wire', L: V('lever'), p: 'steel_plate', c: 'copper_coil' }, 'circuit_breaker', 1);
craft('alternator_recipe', [' w ', 'cmc', 'pgp'], { w: 'copper_wire', c: 'copper_coil', m: 'electric_motor', p: 'steel_plate', g: 'steel_gear' }, 'alternator', 1);
craft('wire_cutters_recipe', ['p p', ' i ', 'r r'], { p: 'steel_plate', i: V('iron_ingot'), r: '#minecraft:wool' }, 'wire_cutters', 1);
craft('multimeter_recipe', ['ygy', 'ycy', 'w w'], { y: 'steel_plate', g: V('glass_pane'), c: V('comparator'), w: 'copper_wire' }, 'multimeter', 1);
// les anciens cables se recyclent
craft('old_cable_to_wire', ['cc', 'cc'], { c: 'cable' }, 'heavy_wire', 1);
craft('old_low_voltage_cable_to_wire', ['cc', 'cc'], { c: 'low_voltage_cable' }, 'copper_wire', 1);

// ------------------------------------------------------------------ anciens cables : plus de recette, et une phrase qui dit pourquoi
const fs = require('fs');
for (const [name, reg] of [['CraftCable', 'craft_cable'], ['LowVoltageCableRecipe', 'low_voltage_cable_recipe']]) { const i = mc.R.mod_elements.findIndex(e => e.name === name); if (i >= 0) mc.R.mod_elements.splice(i, 1); for (const f of [`elements/${name}.mod.json`, `${D}recipe/${reg}.json`, `${D}advancement/recipes/${reg}.json`]) if (fs.existsSync(mc.abs(f))) fs.unlinkSync(mc.abs(f)); }
/** Phrases d'un bloc MCreator : dans son element et dans la langue. */
const retitle = (name, reg, tip) => { const f = `elements/${name}.mod.json`, o = JSON.parse(mc.read(f)); if (tip) { if ((o.definition.specialInformation.fixedValue || []).length !== tip.length) throw new Error(name + ' : autant de lignes qu\'avant'); o.definition.specialInformation = { ...o.definition.specialInformation, fixedValue: tip }; mc.json(f, o); tip.forEach((s, i) => mc.lang(`block.uranium.${reg}.description_${i}`, s)); } return o; };
const old = (name, reg, at, say) => { const o = JSON.parse(mc.read(`elements/${name}.mod.json`)).definition.specialInformation.fixedValue.slice(); o[at] = say; retitle(name, reg, o); };
const lvTip = ['Old cable: it no longer carries power. Four of them make a copper wire.', 'Machines now have a terminal on top: link them with wires.'];
const lv = 'elements/LowVoltageCable.mod.json'; if (JSON.parse(mc.read(lv)).definition.specialInformation) retitle('LowVoltageCable', 'low_voltage_cable', lvTip); else lvTip.forEach((s, i) => mc.lang(`block.uranium.low_voltage_cable.description_${i}`, s));
old('TurbinePowerPort', 'turbine_power_port', 1, 'Its terminal gives 2,400 V: use high voltage wire.');
old('MachinePort', 'machine_port', 1, 'Needs 2,400 V: link its terminal with high voltage wire.');
old('CoalGenerator', 'coal_generator', 1, 'Its terminal gives 120 V: link it with wires.');
old('OilGenerator', 'oil_generator', 1, 'Its terminal gives 120 V: link it with wires.');
old('UplinkPylon', 'uplink_pylon', 0, 'Sends the power of its wires, at 2,400 V, to the nearest energy core.');
old('DownlinkPylon', 'downlink_pylon', 0, 'Draws power from the nearest energy core and gives it at 2,400 V.');
old('EnergyCore', 'energy_core', 0, 'Stores up to 20 billion FE, without wires: see the pylons.');
old('PcCase', 'pc_case', 1, 'Feed it at 120 V with a wire. Right-click: on / off.');

const dir = mc.R.mod_elements.find(e => e.name === 'UraniumGrid').path;
for (const [n, reg] of [['UraniumCircuit', 'uranium_circuit'], ['UraniumWires', 'uranium_wires'], ['UraniumWiresClient', 'uranium_wires_client']]) mc.element(n, 'code', { reg, locked: true, path: dir, files: [`${J}${n}.java`] });
mc.save();
if (process.argv[2]) sheet(BOARD, process.argv[2], { cols: 6, cell: 230 });
