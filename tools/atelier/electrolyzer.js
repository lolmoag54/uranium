// Electrolyseur a radium (radium brut -> lingot) : cuve de plomb, cellule de verre sur bain de mercure, electrodes de cuivre, armoire redresseur. Procede reel de 1910.
// node tools/atelier/electrolyzer.js [planche.png] [apercu]   MCreator ferme, puis tabs.js. « apercu » : dessine et controle le modele sans rien enregistrer.
// Le bloc est une copie du four de sublimation, l'interface celle de l'unite fermee, la logique celle de Radiumbrutcraft.
const fs = require('fs'), mc = require('./mc.js'), { cube: c, model, blockModel, common, M } = require('./blocks.js'), { Img, hex, mul, mix, h2, sheet } = require('./art.js'), { render } = require('./view.js');
const { A, D, J, R, UP } = mc, DRY = process.argv[3] === 'apercu', ID = 'radium_electrolyzer';

// ------------------------------------------------------------------ modele : avant = nord (z 0), l'ouest (x 0) est a droite vu de face
const GREEN = '#35e052', steel = M.steel, dark = M.dark, lead = M.lead, copper = M.copper, glow = M.glow(GREEN), ceramic = M.paint('#c9c3b2', .16);
const mercury = (x, y, w, h, s) => [...mix(hex('#8f979f'), hex('#e6ecf0'), h2(x >> 2, y, s) * .8), 0];
const cell = (x, y, w, h, s) => { // solution de radium derriere le verre : plus claire vers le bas, bulles, reflet
  if (x < 1 || x >= w - 1) return [...hex('#20352a'), 0]; if (x === 3 || x === 4) return [...hex('#d9ffe0'), .7];
  const k = y / h; return h2(x, y, s) > .95 ? [...hex('#c8ffd2'), 1] : [...mul(mix(hex('#0e4a22'), hex(GREEN), k), .85 + .3 * h2(x >> 1, y >> 1, s)), .35 + .4 * k];
};
const console_ = (x, y, w, h, s) => { // deux cadrans, un ecran, des voyants
  for (const [cx, cy, a] of [[5, 7, -2.2], [w - 6, 7, -.7]]) { const d = Math.hypot(x - cx, y - cy), t = Math.atan2(y - cy, x - cx); if (d < 4) return d > 3 ? [...hex('#9aa2a8'), 0] : Math.abs(t - a) < .5 && d > .4 ? [...hex('#ff4a2a'), .9] : [...hex('#e6e0c8'), .3]; }
  if (y >= 14 && y < 22 && x > 1 && x < w - 2) return x === 2 || x === w - 3 || y === 14 || y === 21 ? [...hex('#101315'), 0] : Math.abs(y - 18 - Math.round(1.8 * Math.sin(x * 1.1))) < 1 ? [...hex('#8dffa0'), 1] : [...hex('#0b2413'), 0];
  if (y >= 25 && y < 28 && x > 2 && x < w - 3 && x % 3 !== 2) return [...hex(['#ff4a2a', '#ffd23c', GREEN, GREEN][Math.floor(h2(Math.floor(x / 3), 1, s) * 4)]), .8];
  return M.panel(x, y, w, h, s);
};
const BOXES = [
  c(0, 0, 0, 16, 1.5, 16, M.concrete), c(.4, 1.5, .4, 15.2, .5, 15.2, dark), c(.8, .3, -.15, 14.4, .9, .15, M.hazard),                                         // dalle, plinthe, bande de danger
  // cuve de plomb et cellule de verre (a gauche vu de l'arriere, x 6 a 15,4)
  c(6, 2, 3.4, 9.4, 3, 10.4, lead), c(5.8, 4.2, 3.2, 9.8, .5, 10.8, steel), c(6.8, 4.7, 4.2, 7.8, .8, 8.8, mercury), c(7, 5.5, 4.4, 7.4, 4.5, 8.4, cell, { light: 9 }),
  ...[[6.4, 3.8], [14.2, 3.8], [6.4, 12.4], [14.2, 12.4]].map(([x, z]) => c(x, 4.7, z, .8, 5.3, .8, steel)), c(6.2, 10, 3.6, 9, 1, 10, steel), c(6.5, 11, 3.9, 8.4, .3, 9.4, dark),  // montants, couvercle
  // trois electrodes, isolateurs et barre de cuivre jusqu'a l'armoire
  ...[7.6, 10.2, 12.8].flatMap(x => [c(x, 11.3, 6.4, 1.6, .8, 1.6, ceramic), c(x + .2, 12.1, 6.6, 1.2, .5, 1.2, dark), c(x + .4, 12.6, 6.8, .8, 1.2, .8, copper)]), c(2.6, 13.8, 6.7, 11.4, .7, 1, copper),
  c(2.8, 13.2, 6.9, .8, .6, .6, copper), c(2.4, 12.6, 6.5, 1.6, .6, 1.4, ceramic),
  // tremie de radium brut, a l'arriere du couvercle
  c(8.4, 11.3, 9.4, 4.6, 1.6, 3.4, steel), c(7.8, 12.9, 8.8, 5.8, 1.7, 4.6, steel, { faces: { up: dark } }), c(8.6, 14.6, 9.6, 4.2, .3, 3, M.paint('#4a8a3c', .1)),
  // armoire redresseur (x 0,8 a 5,2)
  c(.8, 2, 2.6, 4.4, 10, 11.4, M.panel, { faces: { north: console_, west: M.vent } }), c(.6, 12, 2.4, 4.8, .6, 11.8, dark), c(.5, 3, 4.6, .3, 6, 1, steel), c(.5, 3, 10.4, .3, 6, 1, steel),
  ...[9.2, 10.4, 11.6, 12.8].map(z => c(1.2, 12.6, z, 3.6, 1.4, .5, M.gun)), c(1.2, 12.6, 3.2, .9, .5, .9, dark), c(1.35, 13.1, 3.35, .6, .9, .6, glow, { light: 12 }),              // radiateur, voyant
  // bac de coulee et lingot, vanne de vidange
  c(7.6, 2, .7, 6, .5, 2.7, dark), c(7.6, 2.5, .7, 6, .7, .4, steel), c(8.6, 2.5, 1.4, 4, 1, 1.4, M.paint('#2fc24d', 0), { light: 6 }), c(10, 3.6, 2.7, 1.2, .9, .7, copper), c(10.3, 3.8, 2.3, .6, .5, .4, M.brass),
  // tuyauterie arriere
  c(7.4, 2, 13.8, 1.2, 9.3, 1.2, copper), c(7.2, 6, 13.6, 1.6, .7, 1.6, dark), c(12.6, 2, 13.8, 1.2, 9.3, 1.2, copper), c(12.4, 6, 13.6, 1.6, .7, 1.6, dark), c(8.6, 3, 14, 4, .8, .8, copper), c(2, 3, 14, 2, 4, .5, M.vent),
];
/** Faces dans le meme plan qui se chevauchent : elles scintilleraient (guide du coffre). */
function flicker(b) {
  const bad = [], covered = (p, a, f, o) => b.some(r => r !== p && Math.abs(r.p[a] + (1 - f) * r.s[a] - p.p[a] - f * p.s[a]) < 1e-6 && o.every(k => r.p[k] <= p.p[k] + 1e-6 && r.p[k] + r.s[k] >= p.p[k] + p.s[k] - 1e-6));
  b.forEach((p, i) => b.slice(i + 1).forEach((q, j) => { for (let a = 0; a < 3; a++) for (const f of [0, 1]) { const o = [0, 1, 2].filter(k => k !== a); if (Math.abs(p.p[a] + f * p.s[a] - q.p[a] - f * q.s[a]) < .04 && o.every(k => Math.min(p.p[k] + p.s[k], q.p[k] + q.s[k]) - Math.max(p.p[k], q.p[k]) > .01) && !covered(p, a, f, o) && !covered(q, a, f, o)) bad.push(`${i}/${i + 1 + j} axe ${'xyz'[a]} ${f ? '+' : '-'}`); } }));
  return bad;
}
const bad = flicker(BOXES); if (bad.length) throw new Error('faces confondues : ' + bad.join(', '));
const { q } = model(ID, BOXES, 61);
{ const e = JSON.parse(mc.read(`models/${ID}.json`)).elements, uv = e.flatMap(x => Object.values(x.faces).flatMap(f => f.uv)), pos = e.flatMap(x => [...x.from, ...x.to]); if (Math.min(...uv) < 0 || Math.max(...uv) > 16 || Math.min(...pos) < -16 || Math.max(...pos) > 32) throw new Error('UV ou taille hors limites'); console.log(BOXES.length, 'cubes, aucune face confondue, UV de 0 a 16'); }

// ------------------------------------------------------------------ interface : fond de l'unite fermee, pastille vert vif (couleur libre)
const S = `${A}textures/screens/`, panel = Img.load(mc.abs(`${S}rc_m_cipu.png`)); let dots = 0;
for (let y = 0; y < 14; y++) for (let x = 150; x < 176; x++) { const p = panel.get(x, y); if (p[3] && Math.max(...p.slice(0, 3)) - Math.min(...p.slice(0, 3)) > 60) { panel.set(x, y, [...mul(hex('#a8ff2e'), Math.max(...p.slice(0, 3)) / 255), p[3]]); dots++; } }
if (!dots) throw new Error('pastille introuvable'); panel.save(mc.abs(`${S}rc_m_raelec.png`)); fs.copyFileSync(mc.abs(`${S}cipugui.png`), mc.abs(`${S}radiumelectrolyzergui.png`));
if (process.argv[2]) sheet([['face', render(q, { w: 560, h: 560, yaw: 205, pitch: 22 })], ['dos', render(q, { w: 560, h: 560, yaw: 35, pitch: 22 })], ['panneau', panel]], process.argv[2], { cols: 3, cell: 570 });
if (DRY) return;

// ------------------------------------------------------------------ elements
const N = 'Radiumelectrolyzer', reg = 'radiumelectrolyzer', P = '~/machines/radium electrolyzer', TITLE = 'Radium Electrolyzer', FE = 240;
const lf = f => mc.read(f).replace(/\r\n/g, '\n'), must = (s, ...p) => { for (const [a, b] of p) { if (!s.includes(a)) throw new Error('gabarit change : ' + a); s = s.split(a).join(b); } return s; }, el = n => R.mod_elements.find(e => e.name === n), clone = o => JSON.parse(JSON.stringify(o));
const sub = s => s.replace(/Vacuum Sublimation Furnace/g, TITLE).replace(/Sublimationfurnace/g, N).replace(/sublimationfurnace/g, reg).replace(/SUBLIMATIONFURNACE/g, UP(reg)).replace(/sublimation_furnace/g, ID).replace(/subliming/g, 'electrolyzing').replace(/SUBLIMING/g, 'ELECTROLYZING');
const gui = s => s.replace(/Cipugui/g, N + 'gui').replace(/cipugui/g, reg + 'gui').replace(/CIPUGUI/g, UP(reg) + 'GUI').replace(/Rcciputprogress/g, N + 'progress').replace(/Rcsplitpower/g, 'Rcreppower').replace(/rc_m_cipu/g, 'rc_m_raelec').replace(/INDUSTRIAL UNIT/g, 'RADIUM ELECTROLYZER');
// l'ordre compte : la capsule devient le radium brut, le radium brut devient le lingot
const ops = s => s.replace(/Radiumbrutcraft/g, N + 'tick').replace(/Rawradiumore/g, 'Radiumingot').replace(/RAWRADIUMORE/g, 'RADIUMINGOT').replace(/Radiferouscapsuleanalysed/g, 'Rawradiumore').replace(/RADIFEROUSCAPSULEANALYSED/g, 'RAWRADIUMORE').replace(/processing/g, 'electrolyzing');
const element = (name, from, type, file, def) => { const m = clone(el(from).metadata); m.files = file; const { files, ...meta } = m; mc.element(name, type, { reg: name.toLowerCase(), path: P, files, meta, def }); };

// procedures : +1 tous les 2 ticks, 240 FE par pas, un lingot a 100 (10 s, 24 000 FE)
const T = N + 'tick', G = N + 'progress', procs = n => `${J}procedures/${n}Procedure.java`;
mc.write(procs(T), must(ops(lf(procs('Radiumbrutcraft'))), ['null) >= 100)', `null) >= ${FE})`], ['extract(100, _tx)', `extract(${FE}, _tx)`], [': -1) >= 80)', ': -1) >= 100)']));
{ const d = clone(JSON.parse(mc.read('elements/Radiumbrutcraft.mod.json')).definition); d.procedurexml = must(ops(d.procedurexml), ['<field name="NUM">100</field>', `<field name="NUM">${FE}</field>`], ['<field name="NUM">80</field>', '<field name="NUM">100</field>']); element(T, 'Radiumbrutcraft', 'procedure', [procs(T)], d); }
mc.write(procs(G), sub(lf(procs('Sublimationfurnaceprogress')))); element(G, 'Sublimationfurnaceprogress', 'procedure', [procs(G)], JSON.parse(sub(mc.read('elements/Sublimationfurnaceprogress.mod.json'))).definition);
// interface
const MENU = `${J}world/inventory/${N}guiMenu.java`, SCREEN = `${J}client/gui/${N}guiScreen.java`;
mc.write(SCREEN, gui(lf(`${J}client/gui/CipuguiScreen.java`)));
{ let s = gui(lf(`${J}world/inventory/CipuguiMenu.java`)); const at = `\t\t\tprivate final int slot = 0;\n\t\t\tprivate int x = ${N}guiMenu.this.x;\n\t\t\tprivate int y = ${N}guiMenu.this.y;\n`;
  s = must(s, [at, `${at}\n\t\t\t@Override\n\t\t\tpublic boolean mayPlace(ItemStack stack) {\n\t\t\t\treturn UraniumModItems.RAWRADIUMORE.get() == stack.getItem();\n\t\t\t}\n`]); if (!s.includes('init.UraniumModItems;')) s = must(s, ['import net.mcreator.uranium.init.UraniumModMenus;\n', 'import net.mcreator.uranium.init.UraniumModMenus;\nimport net.mcreator.uranium.init.UraniumModItems;\n']); mc.write(MENU, s);
  const d = JSON.parse(gui(mc.read('elements/Cipugui.mod.json'))).definition; d.components.find(x => x.type === 'inputslot').data.inputLimit.value = 'CUSTOM:Rawradiumore'; element(N + 'gui', 'Cipugui', 'gui', [MENU, SCREEN], d); }
mc.lang(`gui.uranium.${reg}gui.label_title`, 'RADIUM ELECTROLYZER'); mc.lang(`gui.uranium.${reg}gui.label_fe`, 'FE');
// bloc
const BLOCK = `${J}block/${N}Block.java`, BE = `${J}block/entity/${N}BlockEntity.java`;
mc.write(BLOCK, must(sub(lf(`${J}block/SublimationfurnaceBlock.java`)), ['blockstate -> 2', 'blockstate -> 4']));
mc.write(BE, must(sub(lf(`${J}block/entity/SublimationfurnaceBlockEntity.java`)), ['NonNullList.withSize(3, ', 'NonNullList.withSize(2, '], ['\t\tif (index == 2)\n\t\t\treturn false;\n', '']));
blockModel(reg, ID); mc.json(`${A}blockstates/${reg}.json`, JSON.parse(sub(mc.read(`${A}blockstates/sublimationfurnace.json`)))); common(reg, TITLE);
{ const d = JSON.parse(sub(mc.read('elements/Sublimationfurnace.mod.json'))).definition; Object.assign(d, { inventorySize: 2, inventoryInSlotIDs: [0], inventoryOutSlotIDs: [1], creativeTabs: ['CUSTOM:Radiumcreativetab'], luminance: { fixedValue: 4 } });
  mc.element(N, 'block', { reg, path: P, def: d, files: [BLOCK, BE, `${A}blockstates/${reg}.json`, `${D}loot_table/blocks/${reg}.json`, `${A}items/${reg}.json`, `${A}models/item/${reg}.json`, `${A}models/block/${reg}.json`] }); }
const I = `${J}init/UraniumMod`, U = UP(reg);
mc.line(I + 'Blocks.java', `\tpublic static final DeferredBlock<Block> ${U};`, /^\tpublic static final DeferredBlock<Block> \w+;/); mc.line(I + 'Blocks.java', `\t\t${U} = register("${reg}", ${N}Block::new);`, /^\t\t[A-Z0-9_]+ = register\(/);
mc.initItem(reg, `block(UraniumModBlocks.${U})`); mc.tabbed(reg, 'Radiumcreativetab', 'Blocks');
mc.line(I + 'BlockEntities.java', `\tpublic static final DeferredHolder<BlockEntityType<?>, BlockEntityType<${N}BlockEntity>> ${U} = register("${reg}", UraniumModBlocks.${U}, ${N}BlockEntity::new);`, /^\tpublic static final DeferredHolder<BlockEntityType<\?>.*;$/);
mc.line(I + 'BlockEntities.java', `\t\tevent.registerBlockEntity(Capabilities.Item.BLOCK, ${U}.get(), WorldlyContainerWrapper::new);`, /^\t\tevent\.registerBlockEntity\(/); mc.line(I + 'BlockEntities.java', `\t\tevent.registerBlockEntity(Capabilities.Energy.BLOCK, ${U}.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());`, /^\t\tevent\.registerBlockEntity\(/);
mc.line(I + 'Menus.java', `\tpublic static final DeferredHolder<MenuType<?>, MenuType<${N}guiMenu>> ${U}GUI = REGISTRY.register("${reg}gui", () -> IMenuTypeExtension.create(${N}guiMenu::new));`, /^\tpublic static final DeferredHolder<MenuType<\?>/); mc.line(I + 'Screens.java', `\t\tevent.register(UraniumModMenus.${U}GUI.get(), ${N}guiScreen::new);`, /^\t\tevent\.register\(UraniumModMenus/);

// lingot isole : a la forge, plomb + lingot de radium + plomb, comme l'uranium isole
{ const id = 'isolatedradiumrecipe', iso = s => s.replace(/Enricheduranium/g, 'Radiumingot').replace(/enricheduranium/g, 'radiumingot').replace(/Insulateduranium"/g, 'Isolatedradiumingot"').replace(/insulateduranium"/g, 'isolatedradiumingot"').replace(/insulateduraniumrecipe/g, id);
  mc.recipe(id, JSON.parse(iso(mc.read(`${D}recipe/insulateduraniumrecipe.json`)))); mc.element('Isolatedradiumrecipe', 'recipe', { reg: id, path: '~/minerais/Radium', files: [`${D}recipe/${id}.json`], def: JSON.parse(iso(mc.read('elements/Insulateduraniumrecipe.mod.json'))).definition }); }
mc.save();
