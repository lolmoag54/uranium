// Les sanctuaires de boss du Wasteland. Premiere version le 2026-12-29 ; refaits le 2026-12-30 (demande : « un autel pour chaque boss avec chacun sa structure »). MCreator FERME.
// node tools/atelier/sanctuaires.js     Formes : sanctuaires_formes.js. Comportements : UraniumShrines.java. Celui de Rufus est ecrit par porte_zero.js (la porte de Ground Zero).
// Chaque sanctuaire : 45 x h x 45, la porte au sud (+z), l'autel au centre (uranium:boss_altar[boss=n], n = l'ordre de UraniumShrines.Shrine).
const fs = require('fs'), mc = require('./mc.js'), F = require('./sanctuaires_formes.js'), { Site, SPACE, publish } = require('./batir.js');
const LIST = [
  { n: 0, id: 'donar', w: 5, h: 46, bio: ['Sulfuricwasteland', 'YellowcakeFlats', 'NuclearWinter', 'CoolantMarsh'], loot: 'wasteland_science' }, // The Broken Torus
  { n: 1, id: 'vaelkor', w: 4, h: 52, bio: ['CoriumBadlands', 'Sulfuricwasteland', 'TrinititeDesert'], loot: 'wasteland_military' }, // The Molten Bastion
  { n: 2, id: 'bakel', w: 6, h: 46, bio: ['Sulfuricwasteland', 'CoolantMarsh', 'YellowcakeFlats'], loot: 'wasteland_common' }, // The Dead Plastic Works
  { n: 3, id: 'orlogar', w: 4, h: 63, bio: ['RedForest', 'NuclearWinter', 'YellowcakeFlats', 'MutantGrove'], loot: 'wasteland_science' }, // The Stopped Clock
  { n: 4, id: 'vesper', w: 4, h: 48, bio: ['MutantGrove', 'RedForest', 'CoolantMarsh'], loot: 'wasteland_city' }, // The Masked Theatre
  { n: 5, id: 'uriel', w: 3, h: 58, bio: ['TrinititeDesert', 'NuclearWinter', 'CoriumBadlands'], loot: 'wasteland_gate' }, // The First Dawn
  { n: 7, id: 'ylem', w: 2, h: 52, bio: ['CoriumBadlands', 'NuclearWinter', 'MutantGrove'], loot: 'wasteland_gate' }, // The Broken Horizon
];
for (const s of LIST) { const site = new Site(45, s.h, 6, s.n * 131 + 7); F[s.id].call({ loot: s.loot }, site, s.n); publish(mc, site.finish(), { ...s, id: 'shrine_' + s.id, el: 'Shrine' + s.id[0].toUpperCase() + s.id.slice(1) }); }
// La grille commune : un lieu de boss par carre de 14 troncons, tire selon w parmi ceux qui aiment ce biome. exclusion_zone les tient a l'ecart de la ville morte (6 troncons : plus grand, il ne resterait presque aucune place).
const SETS = `${mc.D}worldgen/structure_set/`, SET = `${SETS}boss_shrines.json`;
mc.json(SET, { structures: [...LIST.map(s => ({ structure: `uranium:shrine_${s.id}`, weight: s.w })), { structure: 'uranium:ground_zero_gate', weight: 3 }], placement: { type: 'minecraft:random_spread', spacing: SPACE[0], separation: SPACE[1], salt: 1929122900, exclusion_zone: { other_set: 'uranium:dead_city_ruins', chunk_count: 6 } } });
for (const id of [...LIST.map(s => 'shrine_' + s.id), 'ground_zero_gate']) fs.rmSync(mc.abs(`${SETS}${id}.json`), { force: true }); // les ensembles d'avant le 2026-12-30
{ const el = mc.R.mod_elements.find(e => e.name === 'UraniumGrid').path; mc.element('UraniumShrines', 'code', { reg: 'uranium_shrines', locked: true, path: el, files: [`${mc.J}UraniumShrines.java`, SET] }); }
mc.save();
