// Icones d'OBJETS dans le style du mod (2026-12-26, demande de Paul) : uniquement textures/item/. Aucun bloc, aucune arme, aucun oeuf.
// node tools/atelier/objets.js [planche.png]           dessine tout, sauf ce que PAINTED liste
// node tools/atelier/objets.js planche.png apercu      planche seulement, rien n'est ecrit
// Tout est calcule : meme script = memes images. Apres une retouche a la main, ajouter le nom du fichier a PAINTED pour qu'il ne soit plus ecrase.
// Les originaux sont dans _archives/_backup_textures_objets_2026-12-26 (copies au premier lancement, jamais remplacees).
const fs = require('fs'), mc = require('./mc.js'), { Img, M, hex, mix, mul, clamp, h2, vn, cells, sheet } = require('./art.js'), { cube: c, quads } = require('./blocks.js'), { render } = require('./view.js');
const T = `${mc.A}textures/item/`, OLD = '_archives/_backup_textures_objets_2026-12-26/', DRY = process.argv[3] === 'apercu';
const PAINTED = ['sword', 'pickaxe', 'axe', 'shovel', 'hoe'].map(t => 'uranium_' + t); // refaits par outils.js ; ajouter ici les // fichiers repeints par Paul, sans .png
const HUE = { metals: '#9aa4b0', thorium: '#4da3ff', uranium: '#7be83a', plastics: '#e8b04a', radium: '#47e5a6', polonium: '#b58cff', plutonium: '#ff6a4d' };

// ------------------------------------------------------------------ toile 16x16 : degrades en 6 tons, lumiere en haut a gauche
const ramp = col => { const b = hex(col), l = Math.max(...b) / 255; return [mix(mul(b, .3), [16, 18, 34], .3), mix(mul(b, .5), [20, 22, 40], .16), mul(b, .74), b, mix(mul(b, 1.15), [255, 250, 235], .04 + .24 * l), mix(mul(b, 1.35), [255, 252, 242], .1 + .5 * l)].map(q => q.map(v => Math.min(255, v))); };
class Icon {
  constructor(seed) { this.p = new Array(256).fill(null); this.s = seed; }
  px(x, y, col) { if (x >= 0 && y >= 0 && x < 16 && y < 16) this.p[y * 16 + x] = hex(col); return this; }
  dots(col, ...l) { l.forEach(([x, y]) => this.px(x, y, col)); return this; }
  /** Remplit la ou « inside » est vrai ; tone(x, y) donne un ton de 0 a 5, use par endroits. */
  fill(inside, r, tone, grain = .16) { for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) if (inside(x + .5, y + .5)) { const n = h2(x, y, this.s), t = clamp(Math.round(tone(x, y) + (n > 1 - grain / 2 ? 1 : n < grain ? -1 : 0)), 0, 5); this.p[y * 16 + x] = r[t]; } return this; }
  poly(pts, r, tone, grain) { const inside = (x, y) => { let k = false; for (let i = 0, j = pts.length - 1; i < pts.length; j = i++) { const [a, b] = pts[i], [u, v] = pts[j]; if (b > y !== v > y && x < (u - a) * (y - b) / (v - b) + a) k = !k; } return k; }; return this.fill(inside, r, typeof tone === 'function' ? tone : () => tone, grain); }
  rect(x, y, w, h, r, tone, grain) { return this.fill((a, b) => a > x && a < x + w && b > y && b < y + h, r, typeof tone === 'function' ? tone : () => tone, grain); }
  line(x0, y0, x1, y1, col) { const n = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0), 1); for (let i = 0; i <= n; i++) this.px(Math.round(x0 + (x1 - x0) * i / n), Math.round(y0 + (y1 - y0) * i / n), col); return this; }
  /** Braise ou voyant : coeur clair, bord de la couleur. */
  glow(col, ...l) { l.forEach(([x, y]) => this.px(x, y, mix(hex(col), [255, 255, 255], h2(x, y, this.s + 9) > .55 ? .6 : .1))); return this; }
  done() { const im = new Img(16, 16), at = (x, y) => x >= 0 && y >= 0 && x < 16 && y < 16 ? this.p[y * 16 + x] : null; for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) { const q = at(x, y); if (q) im.set(x, y, q); else { const n = [[1, 0], [-1, 0], [0, 1], [0, -1]].map(([a, b]) => at(x + a, y + b)).find(Boolean); if (n) im.set(x, y, mix(mul(n, .16), [14, 15, 20], .55)); } } return im; }
}
const steel = ramp('#8b949d'), lead = ramp('#6a707c'), dark = ramp('#3c424b'), brass = ramp('#b08a3e'), cork = ramp('#8a5a36'), rust = ramp('#8a4a26');
/** Cylindre debout : ton selon la colonne. */
const round = (x0, w, top = 0) => (x, y) => { const k = (x - x0) / (w - 1); return (k < .15 ? 2 : k < .4 ? 4 : k < .7 ? 3 : 1.6) + (y === top ? 1 : 0); };

// ------------------------------------------------------------------ familles
const F = {
  /** Lingot use : dessus clair, aretes vives ; hot : braises, plate : seconde couleur, band : cercle de plomb. */
  ingot: (s, col, { hot, plate, band, cold } = {}) => { const r = ramp(col), k = new Icon(s);
    k.poly([[1, 7.2], [9.6, 3], [15, 6], [6.4, 10.4]], r, 3.6).poly([[1, 7.2], [6.4, 10.4], [6.4, 13.6], [1, 10.2]], r, 2).poly([[6.4, 10.4], [15, 6], [15, 9.2], [6.4, 13.6]], r, 1.3);
    k.line(1, 7, 6, 10, r[5]).line(7, 9, 14, 6, r[4]).line(2, 6, 9, 3, r[4]).poly([[4.6, 7.2], [9.4, 5], [11.6, 6.2], [6.8, 8.6]], r, 2.6, .1); // empreinte du moule
    if (plate) { const q = ramp(plate); k.poly([[9.6, 3], [15, 6], [15, 9.2], [10.4, 11.4], [10.4, 8.2], [5.4, 5.2]], q, (x, y) => y < 8 - (x - 10) * .5 ? 3.6 : 1.6, .3).glow(plate, [12, 6], [9, 5], [13, 8]); }
    if (band) { const q = ramp(band); for (const x of [2.4, 7.2]) k.poly([[x, 6.6], [x + 5.4, 9.8], [x + 5.4, 13], [x + 7, 12.2], [x + 7, 9], [x + 1.6, 5.8]], q, (a, b) => b > 9 ? 1.6 : 3.4); }
    if (hot) k.glow(hot, [6, 7], [7, 6], [8, 6], [9, 6], [7, 7], [3, 9], [10, 10], [11, 9], [12, 9]);
    if (cold) k.dots(cold, [6, 7], [8, 6], [9, 6]); return k; },
  nugget: (s, col) => { const r = ramp(col); return new Icon(s).poly([[4, 8], [7, 5.4], [10.6, 6], [12.4, 9], [10, 11.6], [5.6, 11.4]], r, (x, y) => 4.6 - (x + y - 11) * .34).dots(r[5], [6, 7], [7, 7]); },
  /** Tas de poudre : grains, et eclats de couleur. */
  heap: (s, col, { specks, hot, low } = {}) => { const r = ramp(col), k = new Icon(s), top = x => 13.2 - (low ? 5.4 : 7.6) * Math.pow(Math.max(0, Math.cos((x - 7.8) / 7 * Math.PI / 2)), 1.25) - (h2(Math.floor(x), 3, s) > .6 ? 1 : 0); k.fill((x, y) => x > 1 && x < 15 && y > top(x) && y < 14, r, (x, y) => 4 - (x - 4) * .16 - (y - 7) * .22, .5);
    if (specks) for (let i = 0; i < 9; i++) { const x = 3 + Math.floor(h2(i, 1, s) * 10), y = 9 + Math.floor(h2(i, 2, s) * 5); if (k.p[y * 16 + x]) k.px(x, y, h2(i, 5, s) > .5 ? specks : mul(hex(specks), .7)); }
    if (hot) for (let i = 0; i < 7; i++) { const x = 3 + Math.floor(h2(i, 6, s) * 10), y = 8 + Math.floor(h2(i, 7, s) * 6); if (k.p[y * 16 + x]) k.glow(hot, [x, y]); } return k; },
  /** Erlenmeyer bouche, avec son etiquette. */
  flask: (s, col, { hot } = {}) => { const g = ramp('#9fb2bd'), r = ramp(col), k = new Icon(s);
    k.poly([[6, 3], [10, 3], [10, 6.4], [14.4, 13], [13.4, 14.8], [2.6, 14.8], [1.6, 13], [6, 6.4]], g, (x, y) => x < 7 ? 2.4 : 1.4, .06).poly([[4.7, 9], [11.3, 9], [13.4, 12.8], [12.6, 14], [3.4, 14], [2.6, 12.8]], r, (x, y) => y === 9 ? 5 : 3.6 - (x - 4) * .2, .1);
    k.rect(6, 1, 4, 2, cork, (x, y) => y === 1 ? 4 : 2.4).line(6, 4, 6, 6, g[5]).line(5, 7, 3, 11, g[5]).dots(g[4], [9, 4], [10, 7]).dots(r[5], [6, 12], [9, 11]); k.rect(7, 11, 4, 3, ramp('#c9bfa2'), 3.4, .1).dots('#23262b', [8, 12], [9, 12]); if (hot) k.glow(hot, [5, 11], [4, 13], [6, 10]); return k; },
  /** Tube a essai : level = hauteur de liquide (0 vide) ; solid : cristaux au fond. */
  vial: (s, col, { level = 7, cap = cork, solid, hot } = {}) => { const g = ramp('#9fb2bd'), k = new Icon(s); k.poly([[5, 3], [11, 3], [11, 13.4], [9.6, 15], [6.4, 15], [5, 13.4]], g, x => x === 5 ? 4 : x > 8 ? 1.2 : 1.8, .04);
    if (level) { const r = ramp(col); k.poly([[6, 14 - level], [10, 14 - level], [10, 13.4], [9.4, 14], [6.6, 14], [6, 13.4]], r, (x, y) => y === 14 - level ? 5 : x < 8 ? 3.6 : 2.4, .12).px(8, 12, r[4]); }
    if (solid) { const r = ramp(solid); k.dots(r[4], [6, 12], [8, 11], [7, 13]).dots(r[3], [7, 12], [9, 12], [8, 13], [9, 13]).dots(r[2], [6, 13], [8, 12]); }
    k.rect(4, 1, 8, 3, cap, (x, y) => (y === 1 ? 4 : y === 3 ? 1.6 : 3) - (x > 9 ? .8 : 0)).line(6, 5, 6, 9, g[5]); if (hot) k.glow(hot, [7, 10], [9, 9], [8, 13]); return k; },
  /** Bonbonne sous pression. */
  gas: (s, col) => { const r = ramp(col), k = new Icon(s); return k.poly([[4, 6], [5.6, 4], [10.4, 4], [12, 6], [12, 14.4], [4, 14.4]], r, round(4, 8)).rect(4, 9, 8, 2, ramp('#d9dde0'), round(4, 8)).rect(6, 2, 4, 2, brass, round(6, 4)).rect(5, 1, 6, 1, dark, 3).rect(4, 14, 8, 1, dark, 2); },
  /** Capsule scellee : ends en acier, coeur derriere la vitre, lamp : voyant de l'analyseur. */
  capsule: (s, core, { lamp } = {}) => { const k = new Icon(s), g = ramp('#7e909b'); k.rect(4, 1, 8, 14, steel, round(4, 8, 1)).rect(5, 4, 6, 8, g, x => x === 5 ? 3 : 1, .04).rect(4, 3, 8, 1, dark, round(4, 8)).rect(4, 12, 8, 1, dark, round(4, 8));
    if (core) { const r = ramp(core); k.poly([[7, 5], [9, 5], [10, 8], [9, 11.6], [7, 11.6], [6, 8]], r, (x, y) => x < 8 ? 4.6 : 2.6, .1).glow(core, [7, 7], [8, 9]); } k.line(5, 4, 5, 8, g[5]); if (lamp) k.glow(lamp, [7, 13], [8, 13]); else k.dots(dark[1], [7, 13], [8, 13]); return k; },
  /** Barre de combustible : pastilles empilees entre deux embouts. */
  rod: (s, cols, { hot = true, tint } = {}) => { const k = new Icon(s); k.rect(5, 1, 6, 14, steel, round(5, 6, 1)).rect(4, 2, 8, 2, dark, round(4, 8, 2)).rect(4, 12, 8, 2, dark, round(4, 8, 12)); for (let i = 0; i < 4; i++) { const r = ramp(cols[i % cols.length]); k.rect(6, 4 + i * 2, 4, 2, r, (x, y) => (hot ? 3.8 : 2.4) + (x < 8 ? .8 : -.6) - (y % 2 ? 1 : 0), .08); } if (hot) k.glow(cols[0], [7, 6], [7, 10]); if (tint) k.dots(tint, [5, 5], [5, 8], [10, 7], [10, 10], [5, 11]); return k; },
  /** Minerai brut : facettes, veines. n : nombre de cotes lisses. */
  chunk: (s, col, { vein, hot, wet, small } = {}) => { const r = ramp(col), k = new Icon(s), R = small ? 4.6 : 6.4, edge = a => R * (.82 + .26 * vn(a * 1.6 + 9, 1, s)); k.fill((x, y) => Math.hypot((x - 8) * .94, (y - 8.8) * 1.16) < edge(Math.atan2(y - 8.8, x - 8)), r, (x, y) => { const [e, id] = cells(x / 4.2, y / 4.2, s); return e < .09 ? 1.4 : 3.6 + (id - .5) * 1.8 - (x + y - 16) * .13; }, .14);
    for (let i = 0; i < 26 && (vein || hot || wet); i++) { const x = 2 + Math.floor(h2(i, 11, s) * 12), y = 3 + Math.floor(h2(i, 12, s) * 11); if (!k.p[y * 16 + x] || !k.p[y * 16 + x + 1]) continue; if (hot && i < 9) k.glow(hot, [x, y]); else if (vein && i < 20) k.px(x, y, i % 3 ? vein : mix(hex(vein), [255, 255, 255], .4)); else if (wet && i < 6) k.dots(wet, [x, y], [x + 1, y]); } return k; },
  /** Bouquet de cristaux. */
  crystal: (s, col, { hot } = {}) => { const r = ramp(col), k = new Icon(s), one = (x, y, w, h, t) => k.poly([[x, y + 2.4], [x + w / 2, y], [x + w / 2, y + h], [x, y + h - 1]], r, 4 + t, .08).poly([[x + w / 2, y], [x + w, y + 2.4], [x + w, y + h - 1], [x + w / 2, y + h]], r, 2 + t, .08); one(2, 7, 4, 7, -.6); one(10, 5.4, 4, 8.6, -.4); one(5.4, 1.4, 5.2, 13, 0); k.line(7, 4, 7, 9, r[5]).dots(r[5], [3, 10], [11, 8]); if (hot) k.glow(hot, [8, 6], [7, 11], [12, 10], [4, 12]); return k; },
  /** Plaque posee a plat, rivets aux coins. */
  plate: (s, col, { bolt = true, bend } = {}) => { const r = ramp(col), k = new Icon(s); k.poly([[5, 3.6], [15, 3.6], [11, 11.4], [1, 11.4]], r, (x, y) => 4 - (x - 4) * .08 - (y - 4) * .16, .22).poly([[1, 11.4], [11, 11.4], [11, 13], [1, 13]], r, 1.4).poly([[11, 11.4], [15, 3.6], [15, 5.4], [11, 13]], r, .9).line(5, 4, 14, 4, r[5]); if (bolt) k.dots(r[1], [6, 5], [12, 5], [3, 10], [9, 10]).dots(r[5], [5, 5], [11, 5], [2, 10], [8, 10]); if (bend) k.line(7, 9, 12, 5, r[5]).line(4, 8, 6, 5, r[4]); return k; },
  /** Trois pastilles. */
  pellets: (s, col, { hot, many } = {}) => { const r = ramp(col), k = new Icon(s), one = (x, y) => { k.rect(x, y + 1, 5, 4, r, round(x, 5)).rect(x, y, 5, 2, r, (a, b) => a === x || a === x + 4 ? 3 : b === y ? 5 : 4, 0); if (hot) k.glow(hot, [x + 2, y + 3]); }; if (many) { for (const [x, y] of [[6, 4], [3, 6], [9, 6], [6, 8], [2, 10], [10, 10], [6, 11]]) k.rect(x, y, 3, 3, r, (a, b) => a === x && b === y ? 5 : b === y ? 4 : a === x + 2 || b === y + 2 ? 2 : 3, .05); return k; } one(5.5 | 0, 2); one(2, 8); one(9, 8); return k; },
  /** Bocal a couvercle. */
  jar: (s, col, { hot, lid = steel } = {}) => { const g = ramp('#9fb2bd'), r = ramp(col), k = new Icon(s); k.poly([[3, 5], [13, 5], [14, 6.6], [14, 13.6], [13, 15], [3, 15], [2, 13.6], [2, 6.6]], g, x => x < 4 ? 4 : 1.4, .04).rect(3, 8, 10, 6, r, (x, y) => (y === 8 ? 4.4 : 3.4) - (x - 5) * .16, .5).rect(3, 1, 10, 4, lid, (x, y) => (y === 1 ? 4.4 : y === 4 ? 1.4 : 3) - (x > 9 ? .8 : 0)).line(4, 6, 4, 11, g[5]); if (hot) k.glow(hot, [6, 10], [9, 12], [11, 9]); k.rect(6, 9, 5, 4, ramp('#c9bfa2'), 3.4, .1).dots('#23262b', [7, 10], [9, 10], [8, 11], [7, 12], [9, 12]); return k; },
  /** Sphere en deux moities, jointure incandescente. */
  core: (s, col, hot) => { const r = ramp(col), k = new Icon(s); k.fill((x, y) => Math.hypot(x - 8, y - 8) < 6.6, r, (x, y) => 5 - Math.hypot(x - 5, y - 4.4) * .5, .14); for (let x = 2; x < 14; x++) { const y = Math.round(8 + Math.sqrt(Math.max(0, 40 - (x - 7.5) ** 2)) * .22); k.glow(hot, [x, y]).px(x, y + 1, r[0]); } return k.dots(r[1], [5, 11], [8, 12], [10, 11], [6, 3], [10, 4]).dots(r[5], [5, 4], [4, 5]); },
  /** Poincon : manche, bague, pointe chaude. */
  stylus: (s, col, hot) => { const r = ramp(col), k = new Icon(s); for (let i = 0; i < 6; i++) k.px(2 + i, 13 - i, r[3]).px(3 + i, 13 - i, r[1]).px(2 + i, 12 - i, r[4]); for (let i = 0; i < 2; i++) k.px(8 + i, 7 - i, brass[4]).px(9 + i, 7 - i, brass[2]).px(8 + i, 6 - i, brass[5]); for (let i = 0; i < 3; i++) k.px(10 + i, 5 - i, steel[4]).px(11 + i, 5 - i, steel[2]); return k.glow(hot, [13, 2], [14, 1], [13, 3]); },
};

module.exports = { F, Icon, ramp };
if (require.main !== module) return; // les autres scripts ne prennent que les familles d'icones

// ------------------------------------------------------------------ LA liste : fichier -> famille, couleur, options. Les noms de fichiers sont ceux du mod, meme les etranges.
const U = HUE.uranium, TH = HUE.thorium, RA = HUE.radium, PO = HUE.polonium, PU = HUE.plutonium, PL = HUE.plastics;
const LIST = {
  Lingots: { steel_ingot: ['ingot', '#8b949d'], lingo_de_plomb: ['ingot', '#626a78'], pepite_de_plomb: ['nugget', '#6a7280'], bismuth_ingot: ['ingot', '#b06a92', { cold: '#7fd0c8' }], depleted_uranium: ['ingot', '#55704a'], enriched_uranium: ['ingot', '#4e9a36', { hot: U }], insulated_uranium: ['ingot', '#4a7a3a', { band: '#7a828e' }], uranium_ingot: ['ingot', '#5c8a4c'],
    thorium_ingot: ['ingot', '#6d8299', { hot: TH }], radium_ingot: ['ingot', '#3c9c72', { hot: RA }], isolated_radium_ingot: ['ingot', '#3c9c72', { band: '#7a828e' }], polonium_ingot: ['ingot', '#6c5494', { hot: PO }], polonium_plated_copper: ['ingot', '#b0673a', { plate: PO }], plutonium_ingot: ['ingot', '#6a5552', { hot: PU }] },
  Poudres: { yellow_cake: ['jar', '#d8b32a'], pechblende_broyer: ['heap', '#4c4634', { specks: '#c9a92c' }], concentrer_de_penchblende: ['heap', '#8a7146', { specks: '#e8d7a0' }], fertilised_rock_powder: ['heap', '#8d8574', { low: true }], thorium_concentrate: ['heap', '#59677c', { specks: TH }], thorium_oxide: ['heap', '#b9c0c6', { low: true }], uranium_dioxide: ['heap', '#4b5540', { specks: U }], plutonium_dioxide: ['heap', '#b3602a', { hot: PU }], catalyst: ['heap', '#a5523a', { specks: PL }], fluorite: ['heap', '#7d6aa8', { specks: '#d9ccff' }], uranium: ['chunk', '#4c5b3c', { vein: U }], radiferous_concentrate: ['heap', '#6b7f78', { hot: RA }] },
  Chimie: { plutonium_nitrate: ['flask', '#c4574a', { hot: PU }], purified_plutonium: ['flask', '#e07a4a', { hot: PU }], plutonium_nitric_acid: ['flask', '#c9a62e'], plutonium_oxalic_acid: ['flask', '#b9c2c6'], plutonium_tbp_solvent: ['flask', '#3f9fa8'], empty_vial: ['vial', '#ffffff', { level: 0 }], water_vial: ['vial', '#3f7fc4'], fluor: ['vial', '#c2c65a', { level: 8 }], uranium_hexafluoride: ['vial', '#8fae7a', { level: 8, cap: steel, hot: U }], leaching_reagent: ['vial', '#b98a2c'], thorium_solution: ['vial', '#5a8fc4', { hot: TH }], naphtha: ['vial', '#c98a3a', { cap: dark }], polonium_nitrate: ['vial', '#8a63c4', { hot: PO }], liquified_radiferous_cencentrate: ['vial', '#4bae88', { hot: RA }], crystalizer_base: ['vial', '#7a8f8a', { level: 5, solid: '#cfe0d8' }], ethylene: ['gas', '#c9973c'], bitumen: ['chunk', '#2b2622', { wet: '#6a5c50' }], heavy_residue: ['chunk', '#3a2a1e', { wet: '#8a5a34' }] },
  Combustible: { uranium_fuel_rod: ['rod', [U]], uranium_fuel_rod_empty: ['rod', ['#4a4f45', '#5a4a3a'], { hot: false }], boosted_fuel_rod: ['rod', [PU, U]], cooled_fuel_rod: ['rod', ['#4a6a78', '#3f5560'], { hot: false, tint: '#8fd0ff' }], uranium233: ['pellets', '#56733f', { hot: U }], mox_pellet: ['pellets', '#7a5238', { hot: PU }], bismuth_target: ['capsule', '#c47aa6'], irradiated_target: ['capsule', PO, { lamp: PO }], plutonium_core: ['core', '#7d7a7c', PU], plutonium_fission_waste: ['chunk', '#5c4a22', { hot: '#ffc21f' }] },
  Capsules: { diamond_sword: ['capsule', null], diamond_sword_1: ['capsule', RA], validated_capsul: ['capsule', RA, { lamp: '#4dff6a' }], unvalidated_capsul: ['capsule', '#6a7a72', { lamp: '#ff4030' }] },
  Bruts: { raw_bismuth: ['chunk', '#7d6a78', { vein: '#d98ab8' }], raw_thorium: ['chunk', '#4f5a68', { vein: TH }], resin_clump: ['chunk', '#3d6a58', { hot: RA }], gray_dye: ['chunk', '#33363a', { vein: '#8a8f3a' }], zicron: ['chunk', '#8a7a66', { vein: '#e0c8a0' }], silicium: ['chunk', '#5f6b7a', { vein: '#c8d6e6' }], radiferous_cristal: ['crystal', '#3fae86', { hot: RA }], 'white-diamond': ['crystal', '#b4bcc4'] },
  Plaques: { steel_plate: ['plate', '#8b949d'], lead_plate: ['plate', '#5d6472'], plastic_sheet: ['plate', '#d9c9a0', { bolt: false, bend: true }], pe_pellets: ['pellets', '#d8cfb8', { many: true }], engraving_tool: ['stylus', '#a8402e', '#ffb05a'] },
};

// ------------------------------------------------------------------ armures : une silhouette par piece. 0 a 5 : tons du metal ; b : garniture ; a : accent ; . : vide
const CUT = {
  helmet: ['', '', '....55444433....', '...5544443332...', '..554444433322..', '..544444433322..', '..bbbbbbbbbbbb..', '..54aaaaaaaa22..', '..54aaaaaaaa21..', '..543322223321..', '..5433b00b3321..', '...433b00b332...', '....33222221....'],
  chest: ['', '..544......432..', '.55444....43322.', '.54444555543322.', '.54334444333221.', '.54334aaaa33221.', '.54.34aaaa32.21.', '.43.34444332.21.', '.32.2bbbbbb2.11.', '....34444332....', '....34333322....', '....33a33a22....', '....33333322....', '....22222211....'],
  legs: ['', '...5bbbbbbbb2...', '...5444433332...', '...5443333322...', '...5443..3322...', '...544a..a322...', '...5443..3322...', '...b33b..b22b...', '...5443..3322...', '...5433..3321...', '...543a..a321...', '...4433..3221...', '...3332..2211...'],
  boots: ['', '', '', '', '', '..5443....4332..', '..5433....4322..', '..bbbb....bbbb..', '..5433....4322..', '..543a....a322..', '.55433....43322.', '.54433....43321.', '.33222....22211.'],
};
const up = (x, y0, y1) => Array.from({ length: y1 - y0 + 1 }, (_, i) => [x, y0 + i]);
/** fichiers (casque, plastron, jambieres, bottes), metal, garniture, accent, puis ce qui distingue chaque piece : [couleur, points] ; « * » devant une couleur : elle luit. */
const ARMOR = [
  ['thorium_helmet thorium_chestplate thorium_leggings thorium_boots', '#6f7f94', '#a8623a', TH, { helmet: [['#4a5a78', [...up(2, 2, 4), ...up(13, 2, 4)]], ['*' + TH, [[2, 1], [13, 1], [7, 1], [8, 1]]]], chest: [['*' + TH, [[3, 0], [12, 0], [7, 4]]], ['#b9dcff', [[2, 1], [13, 1]]]] }],
  ['uranium_head uranium_body uranium_leggings uranium_boots', '#5e6b45', ['#d3a017', '#1b1c1f'], U, { helmet: [['*' + U, [[5, 1], [7, 1], [8, 1], [10, 1]]], ['#17191d', [[6, 1], [9, 1]]]], chest: [['*' + U, [[2, 4], [13, 4]]], ['#d3a017', [[1, 3], [3, 3], [12, 3], [14, 3]]]] }],
  ['enriched_uranium_armor_head enriched_uranium_armor_body enriched_uranium_armor_leggings enriched_uranium_armor_boots', '#6a727d', '#b98d33', '#b6f03c', { helmet: [['#1c2026', [[6, 7], [7, 7], [8, 7], [9, 7], [6, 8], [7, 8], [8, 8], [9, 8]]], ['*#ffb02e', [[7, 4], [8, 4]]], ['#b98d33', [[7, 1], [8, 1], [1, 7], [14, 7], [1, 8], [14, 8]]]], chest: [['#b98d33', [[5, 5], [10, 5], [5, 6], [10, 6], [6, 4], [7, 4], [8, 4], [9, 4]]], ['*#b6f03c', [[2, 5], [13, 5]]]] }],
  ['radium_helmet radium_chestplate radium_leggings radium_boots', '#7d868f', '#23713f', '#35e052', { helmet: [['#2b2f35', [[13, 2], [13, 3]]], ['*#35e052', [[13, 1], [7, 2], [8, 2], [7, 1], [8, 1]]]], chest: [['*#35e052', [[2, 3], [13, 3]]], ['#0b1a10', [[6, 5], [9, 5], [6, 6], [9, 6]]]] }],
  ['polonium_helmet polonium_chestplate polonium_leggings polonium_boots', '#453c60', '#a9a3bd', PO, { helmet: [['#a9a3bd', [...up(3, 1, 3), [6, 1], [9, 1], ...up(12, 1, 3), [7, 9], [8, 9], [7, 7], [8, 7], [7, 8], [8, 8]]], ['*' + PO, [[3, 0], [6, 0], [9, 0], [12, 0]]]], chest: [['#a9a3bd', [[1, 1], [14, 1]]], ['*' + PO, [[1, 0], [14, 0], [7, 7], [8, 7]]], ['#a9a3bd', [[6, 5], [9, 5]]]] }],
  ['plutonium_helmet plutonium_chestplate plutonium_leggings plutonium_boots', '#514a47', '#8a827d', PU, { helmet: [['#8a827d', [...up(1, 3, 8), ...up(14, 3, 8)]], ['*' + PU, [[1, 2], [14, 2], [7, 2], [8, 3], [6, 4]]]], chest: [['#8a827d', [[2, 0], [4, 0], [11, 0], [13, 0]]], ['*' + PU, [[3, 3], [2, 4], [12, 3], [13, 5], [5, 10], [6, 11], [10, 12]]]], legs: [['*' + PU, [[5, 3], [4, 4], [11, 5], [10, 8], [5, 9]]]], boots: [['*' + PU, [[3, 11], [12, 10], [4, 6]]]] }],
  ['hazmat_helmet hazmat_chestplate hazmat_leggings hazmat_boots', '#d9a03e', '#25282c', '#9fd0da', { helmet: [['#cfeef4', [[4, 7], [5, 7], [4, 8]]], ['#25282c', [[5, 11], [10, 11], [5, 10], [10, 10]]], ['#c9ced4', [[7, 11], [8, 11]]]], chest: [['#25282c', [[7, 4], [7, 5], [7, 6], [7, 7], [7, 9], [7, 10], [8, 5], [8, 6]]], ['*#e8642a', [[9, 5], [9, 6]]], ['#c9ced4', [[2, 7], [13, 7]]]], legs: [['#c98f31', [[6, 5], [9, 5], [6, 10], [9, 10]]]], boots: [['#25282c', [[5, 9], [10, 9]]]] }],
];
function armorIcon(seed, piece, metal, trim, accent, extra = []) {
  const r = ramp(metal), k = new Icon(seed); CUT[piece].forEach((row, y) => [...row].forEach((ch, x) => { if (ch === '.') return; const t = [].concat(trim);
    if (ch === 'a') k.glow(accent, [x, y]); else if (ch === 'b') k.px(x, y, mul(hex(t[(x >> 1) % t.length]), x < 6 ? 1.2 : x > 10 ? .7 : 1)); else { const n = h2(x, y, seed), q = clamp(+ch + (n > .96 ? 1 : n < .05 ? -1 : 0), 0, 5); k.px(x, y, r[q]); } }));
  for (const [col, pts] of extra) pts.forEach(p => col[0] === '*' ? k.glow(col.slice(1), p) : k.px(...p, mul(hex(col), p[0] < 8 ? 1.1 : .8))); return k.done();
}
/** Reduit une image de K fois : couleur dominante de chaque case (pas la moyenne, qui ferait du flou), puis contour. */
function shrink(big, N, K, gain = 1.15, ink = '#0f1115') {
  const im = new Img(N, N); for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) { const bag = {}; let n = 0; for (let j = 0; j < K; j++) for (let i = 0; i < K; i++) { const p = big.get(x * K + i, y * K + j); if (!p[3]) continue; n++; const k = p.slice(0, 3).map(v => v >> 5).join(); (bag[k] ??= [0, 0, 0, 0]).forEach((_, q, b) => { b[q] += q < 3 ? p[q] : 1; }); } if (n * 2 < K * K) continue; const b = Object.values(bag).sort((a, c) => c[3] - a[3])[0]; im.set(x, y, [0, 1, 2].map(q => Math.min(255, b[q] / b[3] * gain))); }
  const full = new Img(N, N, im.d.slice()); for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) if (!full.get(x, y)[3] && [[1, 0], [-1, 0], [0, 1], [0, -1]].some(([a, b]) => x + a >= 0 && x + a < N && y + b >= 0 && y + b < N && full.get(x + a, y + b)[3])) im.set(x, y, hex(ink)); return im;
}

// ------------------------------------------------------------------ outils en uranium, 32x32 comme le radium et le polonium (avant : des images de 1254 px)
const olive = M.paint('#66744b', .1), moss = M.paint('#3f4a31', .1), sheen = M.paint('#8d968a', .12), glow = M.glow(U), haz = (x, y, w, h, s) => [...mul(hex((x + y) % 8 < 4 ? '#c9981a' : '#1b1c1f'), .8 + .3 * h2(x, y, s)), 0];
const mir = l => l.flatMap(([x, y, z, w, h, d, m]) => [c(x, y, z, w, h, d, m), c(16 - x - w, y, z, w, h, d, m)]), handle = top => [c(6.75, -3.5, 6.75, 2.5, 1.5, 2.5, sheen), c(7, -2, 7, 2, 5, 2, haz), c(6.75, 3, 6.75, 2.5, 1, 2.5, sheen), c(7.25, 4, 7.25, 1.5, top - 4, 1.5, moss)];
const TOOLS = {
  uranium_sword: [c(6.75, -3.5, 6.75, 2.5, 1.5, 2.5, sheen), c(7, -2, 7, 2, 4, 2, haz), c(4, 2, 6.75, 8, 1.75, 2.5, moss), c(5.75, 3.75, 7.25, 4.5, 12, 1.5, olive), c(5.25, 4.5, 7.5, .5, 10.5, 1, sheen), c(7.25, 4, 7, 1.5, 11, 2, glow), c(6.5, 15.75, 7.25, 3, 1.75, 1.5, olive), c(7.25, 17.5, 7.25, 1.5, 1.5, 1.5, sheen)],
  uranium_pickaxe: [...handle(13), c(6.25, 13, 6.5, 3.5, 4, 3, moss), c(7, 14, 6.25, 2, 2, 3.5, glow), ...mir([[9.75, 14, 7, 3, 2.75, 2, olive], [12.5, 13, 7, 2, 2.75, 2, olive], [14, 11, 7.25, 1.5, 3, 1.5, sheen]])],
  uranium_axe: [...handle(12), c(6.25, 12, 6.5, 3.5, 5, 3, moss), c(7, 13.5, 6.25, 2, 2, 3.5, glow), c(9.75, 13, 7, 2, 3, 2, sheen), c(3.5, 12, 7, 2.75, 5, 2, olive), c(1.75, 10.75, 7.25, 1.75, 7.5, 1.5, olive), c(1, 10.25, 7.5, .75, 8.5, 1, sheen)],
  uranium_shovel: [...handle(11), c(6.5, 11, 6.75, 3, 2, 2.5, moss), c(5, 13, 7.25, 6, 5, 1.5, olive), c(7.25, 13, 6.75, 1.5, 4, 2.5, glow), c(5.75, 18, 7.25, 4.5, 1.25, 1.5, sheen)],
  uranium_hoe: [...handle(13), c(6.25, 13, 6.5, 3.5, 3.75, 3, moss), c(7, 14, 6.25, 2, 1.75, 3.5, glow), c(2.75, 14.25, 7, 3.5, 2.25, 2, olive), c(1.25, 12, 7.25, 1.75, 4, 1.5, sheen)],
};

// ------------------------------------------------------------------ sortie
const OUT = {}; let seed = 1; for (const fam of Object.values(LIST)) for (const [n, [f, ...a]] of Object.entries(fam)) OUT[n] = F[f](seed++ * 17, ...a).done();
ARMOR.forEach(([names, metal, trim, accent, extra], i) => names.split(' ').forEach((n, j) => { const piece = ['helmet', 'chest', 'legs', 'boots'][j]; OUT[n] = armorIcon(500 + i * 10 + j, piece, metal, trim, accent, extra[piece]); }));
Object.entries(TOOLS).forEach(([n, b], i) => { OUT[n] = shrink(render(quads(b, 90 + i), { w: 128, h: 128, yaw: 0, pitch: 0, roll: -45, bg: null, pad: 4 }), 32, 4, 1.15, '#0d120b'); });
for (const [n, im] of Object.entries(OUT)) for (let i = 3; i < im.d.length; i += 4) if (im.d[i] !== 0 && im.d[i] !== 255) throw new Error('semi-transparence : ' + n);

const before = n => fs.existsSync(mc.abs(`${OLD}${n}.png`)) ? Img.load(mc.abs(`${OLD}${n}.png`)) : fs.existsSync(mc.abs(`${T}${n}.png`)) ? Img.load(mc.abs(`${T}${n}.png`)) : new Img(16, 16);
if (process.argv[2]) sheet(Object.entries(OUT).flatMap(([n, im]) => [[n, before(n)], [n, im]]), process.argv[2], { cols: 24, cell: 72 });
if (!DRY) {
  if (!fs.existsSync(mc.abs(OLD))) { fs.mkdirSync(mc.abs(OLD), { recursive: true }); for (const f of fs.readdirSync(mc.abs(T))) fs.copyFileSync(mc.abs(T + f), mc.abs(OLD + f)); }
  let n = 0; for (const [k, im] of Object.entries(OUT)) if (!PAINTED.includes(k)) { im.save(mc.abs(`${T}${k}.png`)); n++; }
  // les outils en uranium pointaient vers des images de 1254 px a nom de code : ils prennent leur propre fichier (les anciens restent en place)
  for (const k of Object.keys(TOOLS)) { const el = 'Uranium' + k.slice(8)[0].toUpperCase() + k.slice(9), f = `elements/${el}.mod.json`, o = JSON.parse(mc.read(f)); if (o.definition.texture !== k) { o.definition.texture = k; mc.json(f, o); } const m = `${mc.A}models/item/${k}.json`, j = JSON.parse(mc.read(m)); if (j.textures.layer0 !== `uranium:item/${k}`) { j.textures.layer0 = `uranium:item/${k}`; mc.json(m, j); } }
  console.log(n, 'icones ecrites');
} else console.log(Object.keys(OUT).length, 'icones (apercu)');
