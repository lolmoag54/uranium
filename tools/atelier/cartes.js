// Cartes de distance, paliers 1 a 6, et module inter-dimensionnel (2026-12-29, demande de Frivolus). MCreator FERME.
// node tools/atelier/cartes.js   Regles : UraniumCards.java (REACH). L'ancienne carte « range_card » est le palier 1.
const mc = require('./mc.js'), { craft } = require('./blocks.js'), { Img, hex, mix } = require('./art.js'), { A, J } = mc;
const P = '~/computing/stockage/objets', TAB = 'Uraniumstorage', T = `${A}textures/item/`;
const el = r => { const e = mc.R.mod_elements.find(x => x.registry_name === r && x.type !== 'recipe'); if (!e) throw new Error('element inconnu ' + r); return ['CUSTOM:' + e.name, 'uranium:' + r]; }, V = (n, r) => ['Items.' + n, 'minecraft:' + r];
const REACH = [0, 16, 32, 64, 128, 256, 512], NUM = ['', 'I', 'II', 'III', 'IV', 'V', 'VI'], COL = ['', '#1f6b46', '#2b5fae', '#2f9a7a', '#7a4bb8', '#b8472f', '#c79a22'], METAL = ['', '', 'thoriumingot', 'radiumingot', 'poloniumingot', 'plutoniumingot', 'plutoniumcore'];
/** La carte d'origine, dont le circuit prend la couleur du palier, avec un voyant de plus par palier. */
function card(n) {
  const src = Img.load(mc.abs(`${T}range_card.png`)), im = new Img(16, 16), to = hex(COL[n]);
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) { const c = src.get(x, y); if (!c || !c[3]) continue; const [r, g, b] = c, green = g > r + 12 && g > b + 6; const k = g / 107; im.set(x, y, green ? [...to.map(v => Math.min(255, v * k)), 255] : c); }
  for (let i = 0; i < n; i++) { im.set(2 + i * 2, 11, [...hex('#fff6c8'), 255]); im.set(2 + i * 2, 12, [...hex(COL[n]).map(v => v * .5), 255]); }
  im.save(mc.abs(`${T}range_card_${n}.png`));
}
const tip = n => [`+${REACH[n]} blocks. For a wireless access point or an energy pylon, 4 cards at most.`, 'Right-click the antenna with it. Sneak + right-click empty-handed takes the cards back.'];
{ // palier 1 : l'ancienne carte, renommee
  const f = 'elements/RangeCard.mod.json', o = JSON.parse(mc.read(f)); Object.assign(o.definition, { name: 'Range Card I', specialInformation: { fixedValue: tip(1) } });
  const keep = mc.read('src/main/resources/assets/uranium/textures/item/range_card.png'); void keep;
  mc.item('RangeCard', 'Range Card I', { reg: 'range_card', tab: TAB, p: P, stack: 16, tip: tip(1) }); mc.json(f, o);
}
for (let n = 2; n <= 6; n++) {
  card(n); mc.item('RangeCard' + n, 'Range Card ' + NUM[n], { reg: 'range_card_' + n, tab: TAB, p: P, stack: 16, tip: tip(n), rarity: n > 4 ? 'RARE' : n > 2 ? 'UNCOMMON' : 'COMMON' });
  craft(`RangeCard${n}Recipe`, `range_card_${n}_recipe`, [' M ', 'cXc', ' R '], { M: el(METAL[n]), c: el(n === 2 ? 'range_card' : 'range_card_' + (n - 1)), X: el(n < 4 ? 'circuit_board' : 'control_unit'), R: V('REDSTONE', 'redstone') }, el('range_card_' + n), 1, P);
}
{ // module : carte noire, un trou bleu et violet au milieu
  const im = new Img(16, 16), at = (x, y, c) => im.set(x, y, [...hex(c), 255]);
  for (let y = 3; y < 13; y++) for (let x = 2; x < 14; x++) at(x, y, x === 2 || y === 3 ? '#4a5160' : x === 13 || y === 12 ? '#15181f' : '#262b36');
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) { const d = Math.hypot(x - 7.5, y - 7.5); if (d < 1.3) at(x, y, '#05030c'); else if (d < 2.4) at(x, y, '#ffffff'); else if (d < 3.4) at(x, y, (x + y) % 2 ? '#b06cff' : '#5ad8ff'); }
  for (let i = 0; i < 6; i++) { at(3 + i * 2, 13, '#d9a93a'); at(3 + i * 2, 14, '#8a6420'); } for (const [x, y] of [[3, 4], [12, 4], [3, 11], [12, 11]]) at(x, y, '#b06cff');
  im.save(mc.abs(`${T}dimension_module.png`));
  mc.item('DimensionModule', 'Interdimensional Module', { reg: 'dimension_module', tab: TAB, p: P, stack: 16, rarity: 'EPIC', tip: ['Any distance, any dimension. For a wireless access point or an energy pylon.', 'Takes the place of one range card. The antenna keeps its area loaded.'] });
  craft('DimensionModuleRecipe', 'dimension_module_recipe', ['EPE', 'cXc', 'EPE'], { E: V('ENDER_EYE', 'ender_eye'), P: el('plutoniumcomponent'), c: el('range_card_5'), X: el('control_unit') }, el('dimension_module'), 1, P);
}
// les pylones recoivent quatre logements
for (const name of ['UplinkPylon', 'DownlinkPylon']) {
  const f = `elements/${name}.mod.json`, o = JSON.parse(mc.read(f)); Object.assign(o.definition, { inventorySize: 4, inventoryStackSize: 1, inventoryDropWhenDestroyed: true, inventoryOutSlotIDs: [0, 1, 2, 3], inventoryInSlotIDs: [0, 1, 2, 3] }); mc.json(f, o);
  const j = `${J}block/entity/${name}BlockEntity.java`; let t = mc.read(j).replace(/\r\n/g, '\n');
  t = t.replace(/NonNullList\.withSize\(0, ItemStack\.EMPTY\)/, 'NonNullList.withSize(4, ItemStack.EMPTY)').replace(/\t@Override\n\tpublic void preRemoveSideEffects\([^)]*\) \{\n\t\}\n\n/, '');
  const out = [0, 1, 2, 3].map(i => `\t\tif (index == ${i})\n\t\t\treturn false;\n`).join('');
  if (!t.includes('index == 0')) t = t.replace(/(boolean canPlaceItem\([^)]*\) \{\n)/, (m, h) => h + out).replace(/(boolean canTakeItemThroughFace\([^)]*\) \{\n)/, (m, h) => h + out);
  if (!t.includes('getMaxStackSize')) t = t.replace('\t@Override\n\tpublic boolean isEmpty()', '\t@Override\n\tpublic int getMaxStackSize() {\n\t\treturn 1;\n\t}\n\n\t@Override\n\tpublic boolean isEmpty()');
  mc.write(j, t);
}
mc.element('UraniumCards', 'code', { reg: 'uranium_cards', locked: true, path: mc.R.mod_elements.find(e => e.name === 'UraniumStorage').path, files: [`${J}UraniumCards.java`] });
mc.save();
