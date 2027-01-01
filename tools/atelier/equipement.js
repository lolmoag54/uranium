// Sacs a dos, aimant electrique (2027-01-01) : icones, modeles, recettes et noeuds de l'arbre ; noeuds des marteaux et de la foreuse, dont le volume vient de outils_fins.js.
// node tools/atelier/equipement.js [planche.png]   Ne touche ni au registre MCreator ni a ses fichiers : peut tourner MCreator ouvert. Logique et noms : UraniumGear.
const F = require('./facettes.js'), MF = require('./melee_fines.js'), { Img, sheet } = require('./art.js'), { render } = require('./view.js'), mc = require('./mc.js'), { A, J } = mc;
const ICONS = [], NODES = [], RECIPES = [];
// ------------------------------------------------------------------ icones : 64 x 64, rendues quatre fois plus grandes puis reduites, avec un trait sombre autour
const icon = (reg, f, yaw = 205, pitch = 14, roll = 0) => {
  const g = new F.Mesh(MF.ATLAS, 8); g.on('hull'); f(g); const K = 4, N = 64, big = render(F.flat(g.m, MF.ATLAS.image(), {}), { w: N * K, h: N * K, yaw, pitch, roll, bg: null, pad: K * 2 }), o = new Img(N, N);
  for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) { let n = 0, t = [0, 0, 0]; for (let j = 0; j < K; j++) for (let i = 0; i < K; i++) { const p = big.get(x * K + i, y * K + j); if (p[3]) { n++; t = t.map((v, k) => v + p[k]); } } if (n * 2 >= K * K) o.set(x, y, t.map(v => v / n), 255); }
  const full = new Img(N, N, o.d.slice()); for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) if (!full.get(x, y)[3] && [[1, 0], [-1, 0], [0, 1], [0, -1]].some(([i, j]) => x + i >= 0 && x + i < N && y + j >= 0 && y + j < N && full.get(x + i, y + j)[3])) o.set(x, y, [18, 20, 24], 255);
  ICONS.push([reg, o]); if (process.argv[2]) return; o.save(mc.abs(`${A}textures/item/${reg}.png`));
  mc.json(`${A}items/${reg}.json`, { model: { type: 'minecraft:model', model: `uranium:item/${reg}` } }); mc.json(`${A}models/item/${reg}.json`, { parent: 'minecraft:item/generated', textures: { layer0: `uranium:item/${reg}` } }); };

// ------------------------------------------------------------------ sacs : toile, cadre du metal, et sur la poche ce que fait le sac. Plus il est grand, plus il a d'etages et d'attaches
const y = { axis: 'y' }, z = { axis: 'z' };
const SIGN = {
  lead: g => { g.box(-2.6, 3, -7.9, 2.6, 8.2, -6.4, 'lead', .6); g.box(-.5, 3.8, -8.3, .5, 7.4, -7.7, 'iron', .1); g.box(-1.8, 5.1, -8.3, 1.8, 6.1, -7.7, 'iron', .1); },
  bismuth: g => { for (const [a, m] of [[2.9, 'bisA'], [2.1, 'bisB'], [1.3, 'bisC'], [.6, 'dark']]) g.box(-a, 5.6 - a, -8.6 + a * .35, a, 5.6 + a, -6.4, m, 0); },
  steel: g => { for (const x of [-2.6, 0, 2.6]) g.box(x - 1, 3, -8, x + 1, 8, -6.4, x ? 'iron' : 'steelb', .3); g.box(-3.9, 4.8, -8.4, 3.9, 6, -7.6, 'dark', .2); },
  thorium: g => { g.cyl(-7.8, -6.4, 3, 3, 'dark', { ...z, cy: 5.6, n: 12 }); g.on('glow_hull'); for (const v of [4.2, 5.6, 7]) g.box(-2, v - .4, -8.1, 2, v + .4, -7.6, 'ember', 0); g.on('hull'); },
  uranium: g => { for (const x of [-2, 2]) { g.cyl(2.8, 8.6, 1.3, 1.3, 'iron', { ...y, cx: x, cy: -7.4, n: 8 }); g.on('glow_hull').cyl(3.8, 7.6, 1.4, 1.4, 'lime', { ...y, cx: x, cy: -7.4, n: 8 }); g.on('hull'); } },
  radium: g => { g.cyl(-7.6, -6.4, 3.1, 3.1, 'gold', { ...z, cy: 5.6, n: 12 }); g.on('glow_hull').cyl(-8.2, -7.4, 2.2, 1.2, 'mint', { ...z, cy: 5.6, n: 12 }); g.on('hull'); },
  polonium: g => { g.box(-3.2, 2.8, -7.8, 3.2, 4, -6.4, 'gold', .2); g.box(-3.2, 7.4, -7.8, 3.2, 8.6, -6.4, 'gold', .2); g.cyl(4, 7.4, .9, .9, 'iron', { ...y, cy: -7.4, n: 8 }); g.on('glow_hull').box(-2.4, 4.3, -7.6, -1.5, 7.1, -6.6, 'violet', 0).box(1.5, 4.3, -7.6, 2.4, 7.1, -6.6, 'violet', 0); g.on('hull'); },
  plutonium: g => { g.cyl(-7.8, -6.4, 3.3, 3.3, 'dark', { ...z, cy: 5.6, n: 14 }); for (let i = 0; i < 6; i++) { const a = i * Math.PI / 3; g.box(Math.cos(a) * 2.6 - .5, 5.6 + Math.sin(a) * 2.6 - .5, -8.2, Math.cos(a) * 2.6 + .5, 5.6 + Math.sin(a) * 2.6 + .5, -7.6, 'iron', .1); } g.on('glow_hull').cyl(-8.5, -7.6, 1.2, .7, 'ember', { ...z, cy: 5.6, n: 8 }); g.on('hull'); },
};
const PACKS = [['lead', 'Lead', 'lead', 2, 'leather'], ['bismuth', 'Bismuth', 'bisA', 2, 'leather'], ['steel', 'Steel', 'steelb', 3, 'leather'], ['thorium', 'Thorium', 'thor', 3, 'rubber'], ['uranium', 'Uranium', 'uran', 4, 'rubber'], ['radium', 'Radium', 'radi', 4, 'leather'], ['polonium', 'Polonium', 'polo', 5, 'lacquer'], ['plutonium', 'Plutonium', 'pluto', 6, 'rubber']];
for (const [id, , m, rows, cloth] of PACKS) icon(id + '_backpack', g => {
  const w = 6 + rows * .45, h = 13 + rows * .9;
  g.box(-w, 0, -4, w, h, 4, cloth, 1.4).box(-w + 1, 1, -6.6, w - 1, 9.6, -3.6, cloth, 1); // corps, poche
  for (const s of [-1, 1]) { g.box(s > 0 ? w - 1 : -w - .5, -.4, -4.5, s > 0 ? w + .5 : -w + 1, h + .2, -2.9, m, .5); g.box(s > 0 ? w - 1 : -w - .5, -.4, 2.9, s > 0 ? w + .5 : -w + 1, h + .2, 4.5, m, .5); } // montants
  g.box(-w - .6, -.8, -4.8, w + .6, 1, 4.8, m, .5).box(-w - .6, h - 1.2, -5, w + .6, h + 1, 4.8, m, .7); // fond et rabat du metal
  g.box(-w + .4, 9.2, -7, w - .4, 10.6, -3.8, m, .4);
  for (const x of [-w * .55, w * .55]) { g.box(x - .8, 9.6, -5.6, x + .8, h + .3, -4.4, 'dark', .1); g.box(x - 1.1, 10.8, -6, x + 1.1, 12.6, -4.6, 'brass', .2); } // sangles et boucles
  g.box(-2.4, h + .8, -1, -1.2, h + 3, 1, 'dark', .2).box(1.2, h + .8, -1, 2.4, h + 3, 1, 'dark', .2).box(-2.4, h + 2.2, -1, 2.4, h + 3.3, 1, 'dark', .3); // poignee
  if (rows > 2) for (const s of [-1, 1]) g.box(s > 0 ? w : -w - 2.8, 1.4, -2.8, s > 0 ? w + 2.8 : -w, 8, 2.8, cloth, .8).box(s > 0 ? w : -w - 3, 6.6, -3, s > 0 ? w + 3 : -w, 8.4, 3, m, .4); // poches de cote
  if (rows > 3) g.cyl(-w + .6, w - .6, 2, 2, cloth, { axis: 'x', cy: h + 2.6, cx: 2.4, n: 10 }).cyl(-w * .6, -w * .6 + 1.2, 2.25, 2.25, m, { axis: 'x', cy: h + 2.6, cx: 2.4, n: 10 }).cyl(w * .6 - 1.2, w * .6, 2.25, 2.25, m, { axis: 'x', cy: h + 2.6, cx: 2.4, n: 10 }); // rouleau
  if (rows > 4) for (const x of [-w * .55, w * .55]) g.box(x - 1.4, h - .6, -5.6, x + 1.4, h + 1.4, -4.6, 'gold', .3);
  SIGN[id](g); });
icon('electric_magnet', g => {
  for (const s of [-1, 1]) { g.box(s * 6.5 - 2.4, 0, -2.4, s * 6.5 + 2.4, 10, 2.4, 'pluto', .5); g.box(s * 6.5 - 2.6, 9.6, -2.6, s * 6.5 + 2.6, 14, 2.6, 'steelb', .4); for (let i = 0; i < 4; i++) g.box(s * 6.5 - 3, 1.4 + i * 2, -3, s * 6.5 + 3, 2.7 + i * 2, 3, 'brass', .3); }
  for (let i = 0; i < 8; i++) { const a = Math.PI + (i + .5) * Math.PI / 8, d = a * 57.2958; g.at([Math.cos(a) * 6.5, .4 + Math.sin(a) * 6.5, 0], [0, 0, d + 90], h => h.box(-1.7, -2.4, -2.4, 1.7, 2.4, 2.4, 'pluto', .2)); }
  g.box(-3.2, -9.6, -3.2, 3.2, -4.6, 3.2, 'dark', .6).box(-2, -14, -1.8, 2, -9, 1.8, 'rubber', .5); g.on('glow_hull').box(-1.8, -8.2, -3.5, 1.8, -6.2, -3, 'cobalt', 0); g.on('hull');
  g.on('glow_hull'); for (const s of [-1, 1]) g.box(s * 6.5 - 1.6, 13.9, -1.6, s * 6.5 + 1.6, 14.4, 1.6, 'cobalt', 0); g.on('hull'); }, 200, 16, 0);
if (process.argv[2]) { sheet(ICONS, process.argv[2], { cols: 5, cell: 160 }); process.exit(0); }

// ------------------------------------------------------------------ recettes et noeuds
const K = { T: 'minecraft:leather', C: 'minecraft:chest', M: 'electric_motor', B: 'capacitor', O: 'copper_coil', P: 'steel_plate', G: 'steel_gear', D: 'minecraft:diamond', R: 'circuit_board' };
const craft = (reg, rows, extra = {}) => { const k = { ...K, ...extra }; mc.recipe(reg + '_recipe', { type: 'minecraft:crafting_shaped', category: 'equipment', pattern: rows, key: Object.fromEntries([...new Set(rows.join('').replace(/ /g, ''))].map(c => [c, k[c].includes(':') ? k[c] : 'uranium:' + k[c]])), result: { id: 'uranium:' + reg, count: 1 } }); RECIPES.push(reg + '_recipe'); };
const node = (id, item, title, text, col, row, sys, ...from) => NODES.push(`            bonus("${id}", "${item}", "${title}", "${text}", ${col}, ${row}, EQUIPEMENT, SYS_${sys}, ${from.map(x => `"${x}"`).join(', ')});`);
const GEAR = mc.read(`${J}UraniumGear.java`), MODE = Object.fromEntries([...GEAR.matchAll(/^ +([A-Z]+)\("\w+", (\d), 0x\w+, "(\w+)", "([^"]+)"\)/gm)].map(m => [m[1].toLowerCase(), m.slice(2)])), DIG = Object.fromEntries([...GEAR.matchAll(/HEADS\.put\("(\w+)",.*, "([^"]+)"/g)].map(m => [m[1], m[2]]));
// metal : lingot, noeud du lingot, palier, colonne et ligne des deux noeuds, piece speciale du sac
const AT = { lead: ['lingotdeplomb', 'lead', 'METALS', 0, 19, 'lead_plate'], steel: ['steel', 'steel', 'METALS', 1, 19, 'steel_gear'], bismuth: ['bismuthingot', 'po_bismuth', 'POLONIUM', 1, 62, 'minecraft:hopper'], thorium: ['thoriumingot', 'th_ingot', 'THORIUM', 0, 59, 'minecraft:blast_furnace'],
  uranium: ['insulateduranium', 'depleted', 'URANIUM', 0, 59, 'capacitor'], radium: ['radiumingot', 'ra_ingot', 'RADIUM', 0, 67, 'minecraft:glowstone'], polonium: ['poloniumingot', 'po_ingot', 'POLONIUM', 0, 62, 'hydraulic_piston'], plutonium: ['plutoniumingot', 'pu_ingot', 'PLUTONIUM', 12, 63, 'minecraft:ender_chest'] };
for (const [id, title, , rows] of PACKS) { const [ingot, from, sys, col, row, part] = AT[id], [, mode, text] = MODE[id];
  craft(id + '_backpack', ['TIT', 'ICI', 'TST'], { I: ingot, S: part }); node('pk_' + id, id + '_backpack', `${title} backpack`, `${rows * 9} slots. Open it from any slot with {pack}. ${mode}: ${text[0].toLowerCase() + text.slice(1)}`, col, row, sys, from);
  node('mh_' + id, id + '_mining_hammer', `${title} mining hammer`, `${DIG[id]} Cast at the weapon foundry. Press {dig} to dig one block at a time.`, col, row + 1, sys, from); }
craft('electric_magnet', ['O O', 'PBP', 'PRP']); node('gr_magnet', 'electric_magnet', 'Electric magnet', 'Pulls the items on the ground, 7 blocks around you. {magnet} turns it on and off. Sneak + right-click a battery to charge it.', 2, 59, 'URANIUM', 'battery');
craft('electric_drill', ['DGP', 'DMB', 'DGP']); node('gr_drill', 'electric_drill', 'Electric drill', 'Digs 3 x 3, stone and earth alike, and never wears out. 80 FE per block. Press {dig} to dig one block at a time.', 3, 59, 'URANIUM', 'battery');
{ const f = `${J}UraniumTechTree.java`, t = mc.read(f), nl = t.includes('\r\n') ? '\r\n' : '\n'; const ls = t.split(nl).filter(l => !/^ +bonus\("(pk_|mh_|gr_magnet|gr_drill)/.test(l) && !l.includes('equipement.js'));
  const at = (re, more) => { const i = ls.findIndex(l => re.test(l)); if (i < 0) throw new Error('repere ' + re); ls.splice(i + 1, 0, ...more); };
  at(/bonus\("kj_lure"/, ['            // sacs a dos, marteaux, aimant, foreuse (tools/atelier/equipement.js)', ...NODES]);
  const all = ls.join('\n'), add = RECIPES.map(x => `"${x}"`).filter(x => !all.includes(x)); if (add.length) at(/RECIPE_FILES = \{/, ['                ' + add.join(', ') + ',']); mc.write(f, ls.join(nl)); }
console.log(ICONS.length, 'icones,', NODES.length, 'noeuds,', RECIPES.length, 'recettes');
