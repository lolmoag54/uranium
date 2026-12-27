// Butin des boss principaux, trou de ver de poche et grosses cellules UM-5 (2026-12-27, demande de Paul). MCreator FERME, puis tabs.js.
// node tools/atelier/reliques.js [planche.png]   Butin : RELIC dans UraniumGenesis.java. Teleporteur portatif : UraniumWormhole.java. Cellules : CELLS dans UraniumStorage.java.
const mc = require('./mc.js'), { F, Icon, ramp } = require('./objets.js'), { Img, sheet, hex, mix, clamp } = require('./art.js'), { craft } = require('./blocks.js'), { A, J } = mc;
const el = (e, r) => ['CUSTOM:' + e, 'uranium:' + r], BOARD = [], save = (reg, im) => { im.save(mc.abs(`${A}textures/item/${reg}.png`)); BOARD.push([reg, im]); };

// ------------------------------------------------------------------ materiaux des boss
const coil = () => { const k = new Icon(11), cu = ramp('#b06a3a'); k.rect(6, 1, 4, 14, ramp('#3c424b'), x => x < 8 ? 4 : 2); for (const y of [3, 6, 9, 12]) k.rect(3, y, 10, 2, cu, (x, v) => (v === y ? 4.4 : 2.4) - (x > 9 ? 1 : 0)); return k.glow('#4da3ff', [7, 1], [8, 1], [7, 14], [8, 14], [2, 5], [13, 8], [2, 11]); };
const gear = () => { const k = new Icon(13), r = ramp('#b08a3e'); k.fill((x, y) => { const d = Math.hypot(x - 8, y - 8), a = Math.atan2(y - 8, x - 8); return d > 2 && d < 5 + (Math.sin(a * 9 + .4) > 0 ? 1.8 : 0); }, r, (x, y) => 4.6 - (x + y - 6) * .22, .12); return k.glow('#47e5a6', [7, 7], [8, 8], [7, 8], [8, 7]).line(8, 3, 8, 5, '#23262b').line(11, 8, 12, 8, '#23262b'); };
for (const [name, title, art, tip] of [
  ['ThunderCoil', 'Thunder Coil', coil(), 'Dropped by Donar. Winds the magnets of a fusion reactor and starts heavy engines.'],
  ['KnightPlate', 'Meltdown Plate', F.plate(12, '#5a6a4a', { bend: true }), 'Dropped by Vaelkor. Armor of tanks: nothing goes through it.'],
  ['EternalEscapement', 'Eternal Escapement', gear(), 'Dropped by Orlogar. It never stops: turrets, aircraft and wormholes need one.'],
  ['SilentExtract', 'Silent Extract', F.vial(14, '#7affc0', { level: 8, hot: '#c9ffe8' }), 'Dropped by Vesper. The only thing that removes radiation for good.'],
  ['CriticalShard', 'Critical Shard', F.crystal(15, '#3aa8ff', { hot: '#c9f0ff' }), 'Dropped by Rufus. Still hums. Lights a fusion reactor.'],
  ['FirstLightPrism', 'First Light Prism', F.crystal(16, '#f2dc8a', { hot: '#ffffff' }), 'Dropped by Uriel. Holds more than it should: the largest cells are made of it.'],
]) { const reg = mc.snake(name); save(reg, art.done()); mc.item(name, title, { tab: 'Bossescreativetab', p: '~/mob/butin', rarity: 'EPIC', tip: [tip], fire: true }); }

// ------------------------------------------------------------------ trou noir et trou de ver de poche, 32x32
function hole(frame) {
  const im = new Img(32, 32);
  for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) {
    const u = x - 15.5, v = y - 15.5, d = Math.hypot(u, v), tilt = u * .5 + v * .87, flat = Math.hypot(u, tilt * 2.6), R = frame ? 5 : 6.4;
    let c = null;
    if (d < R) c = [4, 3, 8];
    else if (d < R + 1.6) c = mix([255, 244, 214], hex('#ffb04a'), (d - R) / 1.6);
    else if (flat > R + 1 && flat < (frame ? 10 : 15)) { const k = (flat - R) / ((frame ? 10 : 15) - R); c = mix(hex('#ffd98a'), hex(k > .55 ? '#7a2aa8' : '#ff6a2a'), clamp(k * 1.2)); if ((x * 7 + y * 3) % 5 === 0) c = c.map(q => q * .75); }
    if (frame && !c && d >= 11 && d < 15.4) { const a = Math.atan2(v, u); c = Math.abs(Math.sin(a * 2)) < .22 ? hex('#c9a24a') : mix(hex('#5b646d'), hex('#23262b'), clamp((u + v + 16) / 32)); if (d >= 14.4 || d < 12) c = c.map(q => q * .6); }
    if (frame && d >= 10 && d < 11) c = hex('#9a5cff');
    if (c) im.set(x, y, c);
  }
  return im;
}
save('black_hole', hole(false)); save('pocket_wormhole', hole(true));
mc.item('BlackHole', 'Black Hole', { tab: 'Bossescreativetab', p: '~/mob/butin', rarity: 'EPIC', stack: 16, glow: true, fire: true, tip: ['Dropped by Ylem, one per player. What was left of him, folded once more.', 'Makes the Pocket Wormhole.'] });
mc.item('PocketWormhole', 'Pocket Wormhole', { tab: 'Bossescreativetab', p: '~/mob/butin', rarity: 'EPIC', stack: 1, glow: true, fire: true, tip: ['Right click: travel to any teleporter you have discovered.', 'Sneak + right click a block: set the anchor. In the air: return to it.', 'Costs 1 M FE from an energy core in range, or a plutonium ingot.'] });

// ------------------------------------------------------------------ cellules : la 64k et la 16k du mod, voyant et bandeau d'une autre couleur
const recolor = (from, to, [r, g, b]) => { const im = Img.load(mc.abs(`${A}textures/item/${from}.png`)), o = new Img(im.w, im.h); for (let y = 0; y < im.h; y++) for (let x = 0; x < im.w; x++) { const [a, c, d, e] = im.get(x, y), hi = Math.max(a, c, d), lo = Math.min(a, c, d), sat = hi ? (hi - lo) / hi : 0; if (e) o.set(x, y, sat > .3 ? [r, g, b].map(q => Math.min(255, q * hi / 255 * 1.1)) : [a, c, d], e); } save(to, o); };
const tex = n => JSON.parse(mc.read(`elements/${n}.mod.json`)).definition.texture, item64 = tex('ItemCell64k'), fluid16 = tex('FluidCell16k');
const cell = (name, reg, title, from, col, tip) => { recolor(from, reg, hex(col)); mc.item(name, title, { reg, tab: 'Uraniumstorage', p: R64, stack: 1, rarity: 'RARE', tip: [tip] }); }, R64 = mc.R.mod_elements.find(e => e.name === 'ItemCell64k').path;
cell('ItemCell256k', 'item_cell_256k', '256k Item Cell', item64, '#b58cff', 'Up to 127 types'); cell('ItemCell1m', 'item_cell_1m', '1M Item Cell', item64, '#ff6a4d', 'Up to 255 types'); cell('ItemCell4m', 'item_cell_4m', '4M Item Cell', item64, '#ffe27a', 'Up to 511 types');
cell('FluidCell64k', 'fluid_cell_64k', '64k Fluid Cell', fluid16, '#b58cff', 'Up to 10 types'); cell('FluidCell256k', 'fluid_cell_256k', '256k Fluid Cell', fluid16, '#ff6a4d', 'Up to 20 types'); cell('FluidCell1m', 'fluid_cell_1m', '1M Fluid Cell', fluid16, '#ffe27a', 'Up to 40 types');

// ------------------------------------------------------------------ recettes
const K = { G: ['Blocks.GLASS', 'minecraft:glass'], C: el('Centralunit', 'centralunit'), O: el('Poloniumingot', 'poloniumingot'), u: el('Plutoniumingot', 'plutoniumingot'), S: el('Steel', 'steel'), T: el('Trinitite', 'trinitite'), P: el('FirstLightPrism', 'first_light_prism'), M: el('Motherboard', 'motherboard'), a: el('ItemCell64k', 'item_cell_64k'), b: el('ItemCell256k', 'item_cell_256k'), c: el('ItemCell1m', 'item_cell_1m'), d: el('FluidCell16k', 'fluid_cell_16k'), e: el('FluidCell64k', 'fluid_cell_64k'), f: el('FluidCell256k', 'fluid_cell_256k'), B: el('BlackHole', 'black_hole'), E: el('EternalEscapement', 'eternal_escapement'), t: el('Teleporteur', 'teleporteur'), H: el('HorizonFrame', 'horizon_frame'), Q: el('Capacitor', 'capacitor') };
const X = (name, reg, rows, p) => craft(name + 'Recipe', reg + '_recipe', rows, Object.fromEntries([...new Set(rows.join(''))].filter(x => x !== ' ').map(x => [x, K[x]])), el(name, reg), 1, p);
X('ItemCell256k', 'item_cell_256k', ['GOG', 'aCa', 'SaS'], R64); X('ItemCell1m', 'item_cell_1m', ['TuT', 'bMb', 'SbS'], R64); X('ItemCell4m', 'item_cell_4m', ['TPT', 'cMc', 'ucu'], R64);
X('FluidCell64k', 'fluid_cell_64k', ['GOG', 'dCd', 'SdS'], R64); X('FluidCell256k', 'fluid_cell_256k', ['TuT', 'eMe', 'SeS'], R64); X('FluidCell1m', 'fluid_cell_1m', ['TPT', 'fMf', 'ufu'], R64);
X('PocketWormhole', 'pocket_wormhole', ['HEH', 'QBQ', 'HtH'], '~/mob/butin');
mc.element('UraniumWormhole', 'code', { reg: 'uranium_wormhole', locked: true, path: '~/mob/butin', files: [`${J}UraniumWormhole.java`] });
mc.save();
if (process.argv[2]) sheet(BOARD, process.argv[2], { cols: 7, cell: 136 });
