// Les vingt outils en vrai volume (2027-01-01) : epee, pioche, hache, pelle et houe d'uranium, de radium, de polonium et de plutonium. Memes matieres et meme caractere par metal que les armes (KITS, melee_fines.js).
// node tools/atelier/outils_fins.js [planche.png]     Ecrit gun_meshes/tools.mesh, items/tool/*.json, models/item/tool_*.json et les icones. En jeu : MeleeRenderer ; modele branche par UraniumCasting.toolModels. N'ecrit rien dans uranium.mcreator.
const fs = require('fs'), mc = require('./mc.js'), { A } = mc, MF = require('./melee_fines.js'), FC = require('./facettes.js'), { Img } = require('./art.js');
const { box, plate, rod, disc, mir, bar, wheel, blade, head, haft, hilt, socket, lamp, S2 } = MF.tools;
/** Filet de lumiere (ou de metal clair) couche sur une piece plate. */
const vein = (g, K, P, t, w = .5) => { g.on(K.g ? 'glow_frame' : 'frame'); bar(g, P, t, K.g || K.p, w); g.on('frame'); };
/** Ornement du niveau, pose sur la tete (centre u, demi-largeur w) : ampoules de combustible, roue dentee, cornes d'or, eclats en fusion. */
const CREST = {
  uranium: (g, u, w) => { for (const x of S2) { rod(g, u - 3.4, u + 3.4, .95, 'iron', { x: x * 2.3, v: 0, n: 8 }); rod(g.on('glow_frame'), u - 2.5, u + 2.5, 1.02, 'lime', { x: x * 2.3, v: 0, n: 8 }); g.on('frame'); for (const k of [-1.1, 1.1]) rod(g, u + k - .22, u + k + .22, 1.12, 'dark', { x: x * 2.3, v: 0, n: 8 }); } },
  radium: (g, u, w) => { wheel(g, u, 0, w + 1.5, 1.7, 'brass', 12); wheel(g, u, 0, w * .8, 4.5, 'gold', 9); disc(g.on('glow_frame'), u, 0, w * .5, 4.9, 'mint', 10); g.on('frame'); box(g, u - .15, u + w * .5, -.15, .15, 5.1, 'dark', 0); },
  polonium: (g, u, w) => { for (const s of S2) { const P = [[u + 2.4, s * (w - 1)], [u + 4.8, s * (w + .6)], [u + 8, s * (w - .8)], [u + 6.4, s * (w + 2.6)], [u + 3, s * (w + 2.6)], [u + .6, s * (w + .4)]]; plate(g, s > 0 ? P : P.reverse(), 1.5, 'gold', .3); } const D = mir([[u - 2.6, 0], [u, 1.7], [u + 2.8, 0]]); plate(g, D, 4.4, 'gold', .3); disc(g.on('glow_frame'), u, 0, .95, 4.9, 'violet', 6); g.on('frame'); },
  plutonium: (g, u, w) => { [[3.6, -w - .6, 2.9, 1], [5.2, .5, 3.8, 1.2], [3.4, w + .9, 2.5, .9]].forEach(([a, v, l, r], i) => { plate(g, [[u + a - .9, v - r], [u + a - 1.3, v + r * .6], [u + a + l * .4, v + r], [u + a + l, v + (i - 1) * .5], [u + a + l * .35, v - r]].reverse(), 1.7, 'pluto', .3); disc(g.on('glow_frame'), u + a + .2, v, r * .45, 2, 'ember', 6); g.on('frame'); }); for (const x of S2) { g.on('glow_frame'); box(g.at([x * 1.9, 0, 0], [0, 0, 0], h => box(h, u - 2.6, u + 2.6, -.9, .9, .7, 'ember', .1)), u, u + .1, 0, .1, .1, 'ember', 0); g.on('frame'); for (const k of [-1.3, 0, 1.3]) g.at([x * 2.1, 0, 0], [0, 0, 0], h => box(h, u + k - .25, u + k + .25, -1.3, 1.3, .8, 'dark', .06)); } },
};
const TOOLS = {
  // epee large et courte : epaulements, gouttiere
  sword: (g, K) => { hilt(g, K, 1, 8.6, 1.05); K.pommel(g, .1, 1.8); K.guard(g, 9.6, 5.4); box(g, 10.2, 12.8, -2.2, 2.2, 2.5, K.t, .35); for (const s of S2) plate(g, [[12, s * 1.9], [13, s * 4.4], [15.8, s * 4.9], [15, s * 2.8]], 1.4, K.p, .3); blade(g, K, 12.4, 37, 3, { t: 1.8, tip: 7.5, n: 10, flare: .08 }); },
  // pioche : deux bras en arc, tetes claires, carter au milieu
  pickaxe: (g, K) => {
    haft(g, K, -1, 32.4, 1.1, { rings: [-.4, 7.8, 17.6, 22.4], wrap: [[.6, 7], [10, 15]] }); K.pommel(g, -1.8, 1.5);
    for (const s of S2) { const P = [[24.8, s * .8], [31, s * .8], [32, s * 4.4], [30.9, s * 8.6], [27.8, s * 12.4], [22.4, s * 15.8], [24.6, s * 11.4], [26, s * 7.4], [25.8, s * 3.8]];
      head(g, K, s > 0 ? P : P.reverse(), 2.5, { core: .95 }); vein(g, K, [[28.6, s * 3.4], [28.7, s * 6.4], [27.3, s * 9.4], [25.3, s * 12]], 2.7, .6);
      const T = [[28.6, s * 11.2], [25.9, s * 13.6], [20.6, s * 17.2], [23.6, s * 13], [25.6, s * 9.8]]; plate(g, s > 0 ? T : T.reverse(), 1.9, K.p, .3);
      g.at([0, s * 4.5, 0], [0, 0, 0], h => { box(h, 25.1, 32.5, -.6, .6, 3.3, K.t, .25); for (const u of [26.1, 31.5]) h.cyl(-1.85, 1.85, .36, .36, K.p, { axis: 'x', cx: -u, cy: 0, n: 6 }); }); }
    socket(g, K, 23.8, 32.8, 2.5, 3.8); rod(g, 32.6, 34.2, 1.7, K.t, { r1: 1.1 }); lamp(g, K, 33.6, 0, .6, 2.4); },
  // hache : grand fer barbu d'un cote, masse de l'autre
  axe: (g, K) => {
    haft(g, K, -1, 32, 1.1, { rings: [-.4, 7.8, 16.2], wrap: [[.6, 7]] }); K.pommel(g, -1.8, 1.5);
    head(g, K, [[20.8, .8], [29.6, .8], [31, 4], [34.2, 8.8], [30.6, 11.4], [25.4, 12.6], [19.6, 12.2], [13.4, 9.8], [17.6, 7.6], [20, 4.2]], 2.5, { core: 1.45 }); g.at([0, 4.9, 0], [0, 0, 0], h => K.heart(h, 21.4, 29, 1.7, 2.6, () => 0)); vein(g, K, [[30.8, 9], [25.4, 10.1], [19.8, 9.7], [17, 8.9]], 1.75, .4);
    box(g, 21.8, 28.6, -4.6, -1.4, 3.4, K.t, .45); box(g, 21.2, 29.2, -5.8, -4.3, 4, K.b, .45); for (const u of [23, 27.4]) g.cyl(-1.95, 1.95, .4, .4, K.p, { axis: 'x', cx: -u, cy: -2.9, n: 6 });
    socket(g, K, 20, 30.6, 2.1, 3.4); rod(g, 30.4, 32.6, 1.6, K.t, { r1: 1.1 }); for (const x of S2) bar(g, [[18.6, 1], [15.6, 3.6], [15.8, 7]], .8, K.p, .7); },
  // pelle : poignee en D, lame nervuree, marchepied
  shovel: (g, K) => {
    haft(g, K, 2.4, 21.4, 1.05, { rings: [3.2, 12, 18.4], wrap: [[13, 17.6]] }); for (const s of S2) bar(g, [[3.4, s * .4], [1.6, s * 2.6], [-1.4, s * 2.9]], 1.2, K.t, 1.1); g.cyl(-3, 3, .95, .95, K.h, { axis: 'y', cx: 0, cy: 1.6, n: 8 }); for (const s of S2) disc(g, -1.6, s * 3, 1, 1.7, K.p, 8);
    head(g, K, mir([[20.8, 0], [20.8, 4.4], [22.4, 5.4], [30.4, 5.2], [34.6, 3.8], [39, 0]]), 1.6, { core: 1.2 }); K.heart(g, 24.6, 34.4, 1.9, 1.7, () => 0);
    for (const s of S2) { bar(g, [[21.4, s * 4.1], [27, s * 4.2], [31.6, s * 3.6], [35, s * 1.9]], 2.1, K.p, .55); box(g, 20, 21.5, s * 1.4, s * 5.7, 2.8, K.t, .3); }
    socket(g, K, 17.8, 24.2, 1.75, 3); },
  // houe : col coude, lame en eventail, griffe au dos
  hoe: (g, K) => {
    haft(g, K, -1, 32, 1.05, { rings: [-.4, 7.8, 18, 24], wrap: [[.6, 7], [10, 15]] }); K.pommel(g, -1.8, 1.4);
    head(g, K, [[27.2, .8], [31.4, .8], [33.2, 4.6], [33, 9.6], [31, 13], [24, 15], [20.4, 14.6], [23.4, 11.6], [27.2, 9.4], [28.4, 5.8]], 2.2, { core: 1 }); vein(g, K, [[29.4, 3], [30.8, 6], [30.2, 9.6], [27.4, 12]], 2.4, .55);
    plate(g, [[30.6, 11.6], [30.2, 14], [22.6, 16], [18.8, 15.6], [21.8, 13.9], [26.2, 12.9]], 1.2, K.p, .3);
    for (const q of [0, 1]) head(g, K, [[27 + q * 2.6, -.8], [29 + q * 2.6, -.8], [28.2 + q * 3, -4.6], [24.8 + q * 3.2, -7.4], [26.2 + q * 2.8, -4]].reverse(), 1.4, { core: .5 });
    socket(g, K, 26, 33, 2, 3.2); disc(g, 33.4, 0, 1.2, 2.4, K.t, 8); },
};
// marteau de mine (UraniumGear, tous les metaux) : masse a face carree et cloutee d'un cote, long coin de l'autre ; la tete grossit avec le trou
TOOLS.mining_hammer = (g, K) => {
  const k = { radium: 1.12, polonium: 1.16, plutonium: 1.34 }[NAME.get(K)] || 1, q = v => v * k;
  haft(g, K, -2, 34, 1.2, { rings: [-1.6, 7.6, 18.4, 21], wrap: [[-.6, 6.8], [10, 16.4]] }); K.pommel(g, -2.9, 1.8);
  const c = 28, H = q(4.6);
  box(g, c - H * .8, c + H * .8, -q(4), q(4), q(4.8), K.t, .5);
  box(g, c - H, c + H, q(3.6), q(9.4), q(6.4), K.b, .9); box(g, c - H * 1.14, c + H * 1.14, q(9), q(11.4), q(7.4), K.b, .6); box(g, c - H * .96, c + H * .96, q(11.3), q(11.9), q(6), K.p, .3);
  for (const u of [-.6, 0, .6]) for (const x of [-.6, 0, .6]) g.cyl(q(11.8), q(12.5), q(.62), q(.3), K.p, { axis: 'y', cx: x * q(3.4), cy: -(c + u * H), n: 6 });
  const W = [[c - H * .9, -q(3.6)], [c + H * .9, -q(3.6)], [c + H * .7, -q(8)], [c - H * .15, -q(15)], [c - H * .55, -q(15.2)], [c - H * .8, -q(8.4)]]; head(g, K, W.slice().reverse(), q(4.2), { core: 1.1 });
  bar(g, [[c + H * .55, -q(4.4)], [c + H * .35, -q(8)], [c - H * .25, -q(13.4)]], q(4.5), K.p, .7);
  for (const s of S2) box(g, c - H * 1.02, c + H * 1.02, s * q(3.1), s * q(4.3), q(6.9), K.t, .3);
  g.at([0, q(6.6), 0], [0, 0, 0], h => K.heart(h, c - H * .86, c + H * .86, q(1.7), q(6.6), () => 0));
  socket(g, K, c - H - 2, c + H + 1.6, 2.1, q(5.4)); rod(g, c + H + 1.2, c + H + 3, 1.8, K.t, { r1: 1.1 }); lamp(g, K, c + H + 2.4, 0, .7, 2.6); };
// foreuse electrique : trois couronnes dentees, carter jaune use, accu lumineux, deux poignees
const DRILL = (g, K) => {
  box(g, 6, 22, -4.4, 4.2, 7.2, 'gold', 1); box(g, 21, 25.4, -5, 4.8, 8, 'dark', .8); box(g, 4.4, 7, -3.6, 3.4, 6, 'dark', .6);
  for (const u of [9.5, 12.5, 15.5]) box(g, u, u + 1.5, -2.6, 2.4, 7.6, 'dark', .1);
  box(g, 18.6, 20, -4.7, 4.5, 7.5, 'dark', .2);
  box(g, 8, 17.6, -8.6, -4.2, 5.4, 'dark', .6); g.on('glow_frame'); for (const u of [9.6, 12.2, 14.8]) box(g, u, u + 1.5, -7.6, -5.2, 5.7, 'amber', 0); g.on('frame');
  box(g, 1, 4.6, -1.5, 1.5, 2.6, 'dark', .4); box(g, -1.4, 1.2, -5.4, 2.4, 2.6, 'rubber', .7); bar(g, [[6, 4.4], [6.6, 8], [14, 8.4], [15, 4.6]], 2, 'rubber', 1.5);
  rod(g, 25.2, 27.6, 4, 'iron', { r1: 3.4, n: 12 });
  for (const [v, x] of [[2.6, 0], [-1.7, 2.3], [-1.7, -2.3]]) { rod(g, 27.4, 29.4, 2.5, 'dark', { v, x, n: 10 }); for (let j = 0; j < 5; j++) { const r = 2.7 - j * .5; rod(g, 29.2 + j * 1.9, 31 + j * 1.9, r, j % 2 ? 'iron' : 'steelb', { v, x, r1: r - .75, n: 7 + j % 2 }); } rod(g, 38.5, 40.4, .5, 'iron', { v, x, r1: .1 }); }
};
const HAND = { mining_hammer: [1.1, 5], drill: [.85, 10], sword: [1.12, 5], pickaxe: [1.15, 6], axe: [1.15, 6], shovel: [1.15, 8], hoe: [1.15, 6] }, MESH = {}, PICS = [];
for (const t of [...Object.keys(TOOLS), 'drill']) mc.json(`${A}models/item/tool_${t}.json`, { parent: 'item/generated', display: MF.display(HAND[t]) });
const NAME = new Map(Object.entries(MF.KITS).map(([k, v]) => [v, k])), AT = { pickaxe: [28.2, 2.5], axe: [25.2, 2.1], shovel: [20.9, 1.8], hoe: [29.6, 2] }; // la garde de l'epee porte deja l'ornement de son metal
Object.assign(MF.TYPES, Object.fromEntries(Object.entries(TOOLS).map(([k, f]) => ['tool_' + k, (g, K) => { f(g, K); if (AT[k] && CREST[NAME.get(K)]) CREST[NAME.get(K)](g, ...AT[k]); }])));
MF.TYPES.tool_drill = DRILL;
const TIERS = ['uranium', 'radium', 'polonium', 'plutonium'], CAST = Object.keys(TOOLS).filter(t => t !== 'mining_hammer');
for (const [m, t] of [...TIERS.flatMap(m => CAST.map(t => [m, t])), ...['lead', 'bismuth', 'steel', 'thorium', ...TIERS].map(m => [m, 'mining_hammer']), ['steel', 'drill']]) {
  const own = t === 'drill' || t === 'mining_hammer', id = t === 'drill' ? 'electric_drill' : `${m}_${t}`, v = MF.build('tool_' + t, m), g = MF.turned(v), pic = MF.icon(v); MESH[id] = g.frame; if (g.glow_frame) MESH[id + '_glow'] = g.glow_frame; PICS.push(pic);
  if (process.argv[2]) continue; // planche seule
  pic.save(mc.abs(`${A}textures/item/${id}.png`)); mc.json(`${A}models/item/tool_${id}.json`, { parent: `uranium:item/tool_${t}`, textures: { layer0: `uranium:item/${id}` } });
  const def = { model: { type: 'minecraft:select', property: 'minecraft:display_context', cases: [{ when: 'gui', model: { type: 'minecraft:model', model: `uranium:item/tool_${id}` } }], fallback: { type: 'minecraft:special', base: `uranium:item/tool_${id}`, model: { type: 'uranium:melee', mesh: id } } } };
  if (own) { mc.json(`${A}items/${id}.json`, def); continue; } // enregistres par UraniumGear : MCreator ne reecrit pas leur modele
  mc.json(`${A}items/tool/${id}.json`, def); for (const q of ['cracked', 'masterwork']) mc.json(`${A}items/${id}_${q}.json`, def); // outils coules le 2027-01-01, qui portent encore ce nom de modele
}
if (process.argv[2]) { const o = new Img(5 * 200, 6 * 200); for (let y = 0; y < 1200; y++) for (let x = 0; x < 1000; x++) { const p = PICS[Math.floor(y / 200) * 5 + Math.floor(x / 200)], c = !p ? [0, 0, 0, 0] : p.get(Math.min(63, (x % 200) / 3.125 | 0), Math.min(63, (y % 200) / 3.125 | 0)); o.set(x, y, c[3] ? c : [92, 98, 106], 255); } o.save(process.argv[2]); }
else fs.writeFileSync(mc.abs(`${A}gun_meshes/tools.mesh`), FC.pack(MESH));
console.log(Object.entries(MESH).filter(([k]) => !k.endsWith('_glow')).map(([k, l]) => `${k} ${l.length}`).join('  '));
