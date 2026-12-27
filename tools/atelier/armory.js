// Etabli d'armurier, icones peintes des armes, et archivage des anciennes recettes d'etabli vanilla.
// node tools/atelier/armory.js [planche.png]   apres guns.js, MCreator ferme.
const fs = require('fs'), path = require('path'), mc = require('./mc.js'), { cube: c, block, craft, BOARD, M, sheet } = require('./blocks.js'), { Img, hex, h2 } = require('./art.js'), { A, D } = mc;

// ------------------------------------------------------------------ le bloc
const wood = (x, y, w, h, s) => { const g = Math.sin((y + 5 * h2(x >> 3, 0, s)) / 1.6), k = .82 + .16 * g + .12 * h2(x >> 1, y, s); return [...hex('#6b4527').map(v => v * k), 0]; };
const PLUS = process.argv.includes('plus'); // plus : seulement les icones peintes de la deuxieme serie
if (!PLUS) block('GunsmithBench', 'Gunsmith Bench', [
  c(1, 0, 1, 2, 11, 2, M.dark), c(13, 0, 1, 2, 11, 2, M.dark), c(1, 0, 13, 2, 11, 2, M.dark), c(13, 0, 13, 2, 11, 2, M.dark), // pieds
  c(3, 2, 2, 10, 1, 12, M.steel), c(1.5, 3, 3, 1, 8, 10, M.panel), c(13.5, 3, 3, 1, 8, 10, M.panel),
  c(3, 6, 2, 10, 5, 11, M.panel, { faces: { north: M.dark } }), c(4, 7, 1.6, 8, 3, .4, M.steel, { thin: true }), c(7, 8, 1.2, 2, 1, .4, M.brass, { thin: true }), // tiroir
  c(0, 11, 0, 16, 2, 16, wood, { faces: { north: M.steel, south: M.steel, east: M.steel, west: M.steel } }), c(0, 13, 0, 16, .4, 1, M.hazard, { thin: true }), // plateau
  c(1, 13, 8, 5, .4, 6, M.cloth('#3b4a3a'), { thin: true }), c(1.6, 13.4, 9, 3.8, .8, 1, M.gun, { thin: true }), c(2, 13.4, 11, 3, .6, .8, M.brass, { thin: true }), c(2, 13.4, 12.4, 3, .6, .8, M.steel, { thin: true }), // tapis et pieces
  c(11, 13, 3, 3, 2, 4, M.paint('#7a2f22', .3)), c(10.6, 15, 3.4, 3.8, 1, 1.2, M.steel), c(10.6, 15, 5.2, 3.8, 1, 1.2, M.steel), c(12, 13.6, 1.6, 1, 1, 1.4, M.steel, { thin: true }), // etau
  c(0, 13, 14.6, 16, 3, 1.4, M.dark), c(1, 13.6, 14.2, 2, 1.8, .4, M.steel, { thin: true }), c(4, 13.6, 14.2, 1, 2, .4, M.copper, { thin: true }), c(6, 13.6, 14.2, 3, 1, .4, M.gun, { thin: true }), c(13, 13.8, 14.2, 2, 1.4, .4, M.lamps(['#ff8a2a', '#7dff5a']), { thin: true, light: 8 }), // panneau d'outils
], { reg: 'gunsmith_bench', tab: 'Weaponscreativetab', p: '~/armes', hard: 3, resist: 10, tier: 'NONE', seed: 5, tip: ['Weapons, ammo, attachments and paint kits.', 'Uses what you carry. No energy needed.'] });
if (!PLUS) craft('GunsmithBenchRecipe', 'gunsmith_bench_recipe', ['SHS', 'PSP', 'P P'], { S: ['CUSTOM:Steel', 'uranium:steel'], H: ['CUSTOM:SteelHammer', 'uranium:steel_hammer'], P: ['TAG:planks', '#minecraft:planks'] }, ['CUSTOM:GunsmithBench', 'uranium:gunsmith_bench'], 1, '~/armes');

// ------------------------------------------------------------------ icones peintes : meme formule que client/GunSkins.java
const SKINS = { hazard: [0xD3A017, 0x1B1C1F], trinitite: [0x2F8F5B, 0xC9FFE0], corium: [0x2A201C, 0xFF8A2A], overgrown: [0x7A2F6A, 0xE8F5C0] };
const cells = (x, y) => { let a = 9, b = 9, id = 0; const i = Math.floor(x), j = Math.floor(y); for (let u = -1; u < 2; u++) for (let v = -1; v < 2; v++) { const d = Math.hypot(i + u + h2(i + u, j + v, 40) - x, j + v + h2(i + u, j + v, 45) - y); if (d < a) { b = a; a = d; id = h2(i + u, j + v, 49); } else if (d < b) b = d; } return [b - a, id]; };
function paint([r, g, b, a], x, y, skin) {
  const mx = Math.max(r, g, b), mn = Math.min(r, g, b); if (!a || mx < 22 || mx > 150 && mx - mn > .55 * mx) return [r, g, b, a]; // le contour noir reste noir
  let k = Math.min(1.35, (.3 * r + .59 * g + .11 * b) / 255 * 1.9 + .2), [base, accent] = SKINS[skin], col = base;
  if (skin === 'hazard') col = (x + y) % 12 < 6 ? base : accent; else { const [e, id] = cells(x / 7, y / 7); if (skin === 'trinitite') { col = e < .1 ? accent : base; if (e >= .1) k *= .6 + .9 * id; } else if (skin === 'corium') { col = e < .14 ? accent : base; if (e < .14) k = 1; } else col = id > .62 && e > .22 ? accent : base; }
  return [(col >> 16 & 255) * k, (col >> 8 & 255) * k, (col & 255) * k, a];
}
const guns = fs.readdirSync(mc.abs(`${A}gun_meshes`)).map(f => f.slice(0, -5)).filter(n => !['parts', 'mounts'].includes(n) && (!PLUS || require('./guns_plus.js')({}).G[n]));
for (const id of guns) {
  const src = Img.load(mc.abs(`${A}textures/item/${id}_icon.png`)), f = `${A}items/${id}.json`, o = JSON.parse(mc.read(f)), plain = { type: 'minecraft:model', model: `uranium:item/${id}_icon` };
  for (const s of Object.keys(SKINS)) { const im = new Img(src.w, src.h); for (let y = 0; y < src.h; y++) for (let x = 0; x < src.w; x++) im.set(x, y, paint(src.get(x, y), x, y, s)); im.save(mc.abs(`${A}textures/item/${id}_icon_${s}.png`)); mc.json(`${A}models/item/${id}_icon_${s}.json`, { parent: 'item/generated', textures: { layer0: `uranium:item/${id}_icon_${s}` } }); if (id === 'ak47' || id === 'glock17') BOARD.push([id + s, im]); }
  const gui = o.model.cases.find(x => [].concat(x.when).includes('gui')); gui.model = { type: 'minecraft:select', property: 'minecraft:custom_model_data', index: 0, cases: Object.keys(SKINS).map(s => ({ when: s, model: { type: 'minecraft:model', model: `uranium:item/${id}_icon_${s}` } })), fallback: plain }; mc.json(f, o);
}

// ------------------------------------------------------------------ anciennes recettes : archivees, elles se font maintenant a l'etabli d'armurier
const OLD = ['Glock17', 'Ak47', 'Shotgun', 'NeutronSmg', 'HalfLifeRevolver', 'TwinRod', 'FalloutCarbine', 'CherenkovRifle', 'CentrifugeMinigun', 'ThoriumCoilGun', 'CoriumLauncher', 'RadiumPlasmaPistol', 'PoloniumRailgun', 'Ammo9mm', 'Ammo762', 'Ammo12g', 'EnergyCell', 'CoriumShell', 'RedDotSight', 'Silencer9mm', 'ExtendedMagazine9mm'];
let moved = 0;
for (const n of PLUS ? [] : OLD) {
  const i = mc.R.mod_elements.findIndex(e => e.name === n + 'Recipe'); if (i < 0) continue; const e = mc.R.mod_elements[i];
  for (const f of [...e.metadata.files, `elements/${e.name}.mod.json`]) if (fs.existsSync(mc.abs(f))) { const to = mc.abs(`_archives/removed_recipes_armory/${f.includes('advancement') ? 'advancement' : f.startsWith('elements') ? 'elements' : 'recipe'}/${path.basename(f)}`); fs.mkdirSync(path.dirname(to), { recursive: true }); fs.renameSync(mc.abs(f), to); moved++; }
  mc.R.mod_elements.splice(i, 1);
}
console.log(guns.length, 'armes peintes ;', moved, 'fichiers de recettes archives');
mc.save();
const OUT = process.argv.find(a => /\.png$/i.test(a)); if (OUT) sheet(BOARD, OUT, { cols: 5, cell: 240 });
