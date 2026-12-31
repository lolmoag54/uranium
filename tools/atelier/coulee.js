// Coulee (2026-12-31) : la cabine ou l'armure se coule sur le joueur, et la fonderie d'armes. Maillages, consoles, sous-combinaison, recettes, arbre. MCreator FERME, puis tabs.js.
// node tools/atelier/coulee.js apercu <dossier>   : images seulement, rien n'est ecrit dans le projet
// node tools/atelier/coulee.js                    : ecrit tout.      Logique et animation : UraniumCasting.java.
const fs = require('fs'), path = require('path'), F = require('./facettes.js'), L = require('./engins_pieces.js'), { Img, mul } = require('./art.js'), { render } = require('./view.js');
const PREVIEW = process.argv[2] === 'apercu' ? process.argv[3] : null;

// ------------------------------------------------------------------ la station. 16 unites = 1 bloc, l'avant (la console) vers -z, le joueur debout au centre, sol a y = 0
const sb = (g, s, x0, y0, z0, x1, y1, z1, m, b) => g.box(s > 0 ? x0 : -x1, y0, z0, s > 0 ? x1 : -x0, y1, z1, m, b), side = s => s > 0 ? 'r' : 'l', Y = { axis: 'y' };
/** Moules, du bas vers le haut : [y0, y1, demi-largeur, avant, arriere]. Meme ordre que UraniumCasting.PARTS : bottes, jambieres, plastron, casque. */
const MOLDS = [[1, 9, 10, -9, 8], [6, 17, 10.5, -8, 8], [12, 26.5, 14, -9.5, 9.5], [23.5, 37, 10, -9.5, 9.5]];
const booth = () => { const g = new L.Rig();
  // socle : disque, caillebotis, couronne de danger, rigoles
  g.cyl(0, .5, 38, 37, 'dark', { ...Y, n: 24 }).cyl(.4, .8, 33, 33, 'hazard', { ...Y, n: 24 }).cyl(.7, 1, 29, 29, 'paintd', { ...Y, n: 24 }).cyl(.9, 1.15, 15, 15, 'grate', { ...Y, n: 16 });
  for (let i = 0; i < 8; i++) g.at([0, 0, 0], [0, i * 45 + 22.5, 0], h => h.box(-1.2, .9, 17, 1.2, 1.3, 28, 'steel', 0).cyl(1, 1.8, 1.1, .9, 'dark', { ...Y, cx: 0, cy: 30.6, n: 6 }));
  // deux montants avec leurs verins, un fond de tuyaux
  g.two(s => { sb(g, s, 28, 0, -7, 40, 5, 9, 'dark', .8); sb(g, s, 30, 5, -5, 38, 62, 7, 'paint', .8); sb(g, s, 29.4, 5, -5.6, 38.6, 9, 7.6, 'hazard', 0); sb(g, s, 29.4, 42, -5.6, 38.6, 44, 7.6, 'dark', .3); sb(g, s, 32, 46, -5.5, 36, 58, -4.8, 'grate', 0);
    for (const [a, b] of MOLDS) { const y = (a + b) / 2; g.cyl(s > 0 ? 28.4 : -41, s > 0 ? 41 : -28.4, 2.5, 2.5, 'dark', { axis: 'x', cx: 1, cy: y, n: 10 }).cyl(s > 0 ? 28 : -29.2, s > 0 ? 29.2 : -28, 3, 3, 'steel', { axis: 'x', cx: 1, cy: y, n: 10 }); }
    sb(g, s, 38, 12, -2, 39.2, 40, 4, 'dark', .3); for (const y of [16, 24, 32]) sb(g, s, 39, y, -.6, 39.8, y + 3, 2.6, 'amber', 0);
    g.cyl(5, 60, 1.6, 1.6, 'rust', { ...Y, cx: s * 34, cy: 11, n: 8 }).cyl(5, 60, 1.1, 1.1, 'steel', { ...Y, cx: s * 30.6, cy: 11.4, n: 8 }); for (const y of [14, 30, 46]) sb(g, s, 29, y, 7, 36.4, y + 1.6, 13, 'dark', .2);
    g.at([s * 24, 1, 20], [0, s * -40, 0], h => h.box(-5, 0, -3, 5, 15, 3, 'paintd', .6).box(-3.8, 4, -3.4, 3.8, 12, -2.9, 'grate', 0).box(-5.2, 14, -3.2, 5.2, 16, 3.2, 'hazard', 0)); }); // reservoirs de trempe
  // portique et rail du creuset
  g.box(-40, 60, -6, 40, 68, 8, 'paint', 1).box(-38, 62.4, -6.4, 38, 65.6, -5.8, 'hazard', 0).box(-39, 67.6, -4, 39, 69, 6, 'dark', .3); g.two(s => { g.at([s * 30, 60, 1], [0, 0, s * 45], h => h.box(-1.6, -11, -3, 1.6, 2, 3, 'steel', .3)); sb(g, s, 18, 58.4, -4, 24, 60.2, 4, 'lamp', 0); });
  // creuset : cuve, bain, deux becs au-dessus des entonnoirs des moules
  g.bone('crucible', 'hull', [0, 74, 1]); g.cyl(66, 82, 11, 15, 'dark', { ...Y, cy: 1, n: 14, open: true }).cyl(62, 66.2, 6, 11, 'dark', { ...Y, cy: 1, n: 14 }).cyl(71, 73, 13.6, 14, 'rust', { ...Y, cy: 1, n: 14 }).cyl(80, 83, 16.4, 16.4, 'steel', { ...Y, cy: 1, n: 14, open: true }); g.two(s => { sb(g, s, 14, 72, -1, 22, 76, 3, 'steel', .4); sb(g, s, 21, 67, -3, 24, 80, 5, 'paintd', .5); g.at([s * 6, 63, 1], [0, 0, s * 52], h => h.cyl(-1, 9, 2.2, 1.8, 'rust', { ...Y, n: 8 })); g.cyl(51.5, 60, 1.9, 2.3, 'rust', { ...Y, cx: s * 13.5, cy: 1, n: 8 }).cyl(50.6, 52, 2.5, 2.5, 'dark', { ...Y, cx: s * 13.5, cy: 1, n: 8 }); });
  for (let i = 0; i < 5; i++) g.at([0, 0, 1], [0, i * 72 + 36, 0], h => h.box(-1.1, 74.4, -14.9, 1.1, 78.6, -13, 'melt', 0));
  g.bone('bath', 'crucible', [0, 66, 1]).cyl(66, 67, 12.4, 13.4, 'melt', { ...Y, cy: 1, n: 14 }); // monte avec le remplissage
  // filets de metal, dessines a la longueur 1 et etires vers le bas
  g.two(s => { g.bone('stream_' + side(s), 'hull', [s * 13.5, 51, 1]).cyl(50, 51, 1.15, 1.15, 'melt', { ...Y, cx: s * 13.5, cy: 1, n: 8 }); });
  // moules : deux coques par piece, sur tige de verin ; hot : ce qui rougeoie
  MOLDS.forEach(([a, b, w, f, k], i) => g.two(s => { const n = i + '_' + side(s), y = (a + b) / 2, h = b - a; g.bone('mold' + n, 'hull', [0, y, 1]);
    g.prism(s > 0 ? [[0, f], [w - 2.6, f], [w, f + 2.6], [w, k - 2.6], [w - 2.6, k], [0, k]] : [[0, f], [2.6 - w, f], [-w, f + 2.6], [-w, k - 2.6], [2.6 - w, k], [0, k]], 'y', a, b, 'dark', { b: .5 });
    for (const q of [.18, .74]) sb(g, s, .1, a + h * q, f - .5, w + .5, a + h * q + 1.5, k + .5, 'steel', .2);
    sb(g, s, 0, a + .6, f - .7, 1.5, b - .6, f + .3, 'hazard', 0); g.cyl(s > 0 ? w - .2 : -28, s > 0 ? 28 : .2 - w, 1.5, 1.5, 'steel', { axis: 'x', cx: 1, cy: y, n: 8 }).cyl(s > 0 ? w - .3 : -w - 2, s > 0 ? w + 2 : .3 - w, 3, 3, 'paint', { axis: 'x', cx: 1, cy: y, n: 8 });
    g.cyl(b - .4, b + 2.4, 1.3, 2.7, 'rust', { ...Y, cx: s * 13.5, cy: 1, n: 8 });
    g.bone('hot' + n, 'mold' + n, [0, y, 1]); for (const z of [f - .15, k - .35]) { sb(g, s, 3, a + h * .4, z, w - 3.4, a + h * .66, z + .5, 'melt', 0); } sb(g, s, 0, a + .8, k - .3, .8, b - .8, k + .25, 'melt', 0); sb(g, s, w - .35, a + h * .4, -3.4, w + .15, a + h * .66, 5, 'melt', 0); }));
  // bras de trempe, derriere : epaule, avant-bras, buse
  g.two(s => { const k = side(s), X = s * 20; g.hull(); sb(g, s, 16, 1, 21, 24, 7, 29, 'dark', .6); g.cyl(7, 26, 2.6, 2.2, 'paintd', { ...Y, cx: X, cy: 25, n: 10 });
    g.bone('arm_' + k, 'hull', [X, 27, 25]).cyl(X - 2.6, X + 2.6, 3, 3, 'dark', { axis: 'x', cx: 25, cy: 27, n: 10 }).box(X - 1.6, 27, 23.4, X + 1.6, 44, 26.6, 'paint', .5).box(X - 1.9, 33, 23.1, X + 1.9, 36, 26.9, 'hazard', 0);
    g.bone('fore_' + k, 'arm_' + k, [X, 44, 25]).cyl(X - 2.3, X + 2.3, 2.5, 2.5, 'dark', { axis: 'x', cx: 25, cy: 44, n: 10 }).box(X - 1.2, 43, 12, X + 1.2, 45, 25, 'paint', .4).cyl(9.4, 12.4, 1.9, 1.5, 'steel', { cx: X, cy: 44, n: 8 }).cyl(9.1, 9.7, 1.2, 1.2, 'cyan', { cx: X, cy: 44, n: 8 }); });
  // gyrophare de criticite
  g.hull(); g.two(s => g.cyl(69, 70.4, 2.4, 2.4, 'dark', { ...Y, cx: s * 34, cy: 1, n: 10 }).cyl(70, 73.6, 1.6, 1.3, 'dark', { ...Y, cx: s * 34, cy: 1, n: 10 })); g.bone('beacon', 'hull', [0, 70, 1]); g.two(s => g.cyl(70.4, 74, 1.9, 1.6, 'red', { ...Y, cx: s * 34, cy: 1, n: 10 }));
  return g; };
// ------------------------------------------------------------------ la fonderie d'armes : la petite soeur. Une presse, un moule couche, le meme creuset
const foundry = () => { const g = new L.Rig();
  g.box(-24, 0, -11, 24, 1.4, 13, 'dark', .4).box(-23, 1.3, -10, 23, 1.7, 12, 'hazard', 0).box(-18, 1.4, -7, 18, 12, 9, 'paintd', .8).box(-15, 3, -7.4, 15, 9, -6.9, 'grate', 0).box(-19, 12, -8, 19, 14, 10, 'steel', .4);
  g.box(-17, 14, -6, 17, 17.4, 8, 'dark', .5).box(-14.6, 17.2, -3.4, 14.6, 17.6, 5.4, 'rust', 0); g.two(s => { sb(g, s, 14.8, 14.6, -6.4, 16.4, 17, 8.4, 'hazard', 0);
    sb(g, s, 19, 1.4, -4, 25, 44, 6, 'paint', .8); sb(g, s, 18.6, 1.4, -4.5, 25.4, 5, 6.5, 'hazard', 0); sb(g, s, 18.6, 27, -4.5, 25.4, 29, 6.5, 'dark', .3); sb(g, s, 20.4, 31, -4.4, 23.6, 41, -3.8, 'grate', 0); g.cyl(1.4, 44, 1.2, 1.2, 'rust', { ...Y, cx: s * 22, cy: 8.6, n: 8 });
    for (const y of [10, 16, 22]) sb(g, s, 24.8, y, -.6, 25.5, y + 3, 2.6, 'amber', 0); sb(g, s, 13, 42.6, -2, 16.6, 44.2, 4, 'lamp', 0); });
  g.box(-26, 44, -4.6, 26, 50, 6.6, 'paint', .9).box(-24.6, 45.4, -5, 24.6, 48.6, -4.4, 'hazard', 0).box(-25, 49.6, -3, 25, 50.8, 5, 'dark', .3).cyl(38, 44.4, 3.4, 3.8, 'dark', { ...Y, cy: 1, n: 12 });
  // bac de trempe a droite, tuyau vers la presse
  g.box(27, 0, -8, 41, 11, 10, 'paintd', .7).box(28.4, 10.8, -6.6, 39.6, 11.3, 8.6, 'cyan', 0).box(26.8, 9.4, -8.3, 41.2, 11.4, -7, 'hazard', 0).box(26.8, 9.4, 9, 41.2, 11.4, 10.3, 'hazard', 0).cyl(11, 24, 1, 1, 'steel', { ...Y, cx: 34, cy: 9.4, n: 8 }).cyl(25, 34, 1, 1, 'steel', { axis: 'x', cx: 9.4, cy: 23.4, n: 8 });
  // rateliers a gauche : moules en attente
  g.box(-41, 0, -6, -27, 2, 8, 'dark', .4); for (let i = 0; i < 4; i++) g.at([-34, 2, -3.6 + i * 3.2], [-9, 0, 0], h => h.box(-6 + i % 2, 0, -1, 6 - i % 2, 13 + i % 3 * 3, 1, i % 2 ? 'steel' : 'dark', .3).box(-1, 3, -1.2, 1, 11, -.9, 'rust', 0));
  g.bone('crucible', 'hull', [0, 58, 1]); g.cyl(51, 62, 8, 11, 'dark', { ...Y, cy: 1, n: 14, open: true }).cyl(49, 51.2, 5, 8, 'dark', { ...Y, cy: 1, n: 14 }).cyl(54, 55.6, 9.8, 10.2, 'rust', { ...Y, cy: 1, n: 14 }).cyl(60.6, 63, 12, 12, 'steel', { ...Y, cy: 1, n: 14, open: true }); g.two(s => { sb(g, s, 10, 55, 0, 16, 58, 2, 'steel', .3); sb(g, s, 15, 50, -2, 17.4, 60, 4, 'paintd', .5); g.cyl(39, 45, 1.4, 1.7, 'rust', { ...Y, cx: s * 10, cy: 1, n: 8 }).cyl(38.2, 39.4, 1.9, 1.9, 'dark', { ...Y, cx: s * 10, cy: 1, n: 8 }); }); for (let i = 0; i < 5; i++) g.at([0, 0, 1], [0, i * 72 + 36, 0], h => h.box(-.9, 56.4, -10.9, .9, 59.4, -9.4, 'melt', 0));
  g.bone('bath', 'crucible', [0, 51, 1]).cyl(51, 52, 8.6, 9.4, 'melt', { ...Y, cy: 1, n: 14 });
  g.two(s => { g.bone('stream_' + side(s), 'hull', [s * 10, 38.5, 1]).cyl(37.5, 38.5, .8, .8, 'melt', { ...Y, cx: s * 10, cy: 1, n: 8 }); });
  // la chape : ferme le moule, dessinee fermee
  g.bone('lid', 'hull', [0, 17.4, 1]).box(-16.4, 17.5, -5.6, 16.4, 21, 7.6, 'dark', .5).cyl(21, 44, 2, 2, 'steel', { ...Y, cy: 1, n: 10 }).cyl(20.8, 23, 4.4, 3.6, 'paint', { ...Y, cy: 1, n: 12 }); for (const z of [-3, 5]) g.box(-16.8, 20.4, z - .8, 16.8, 21.6, z + .8, 'steel', .2); g.two(s => g.cyl(20.6, 22.6, 1.1, 2.3, 'rust', { ...Y, cx: s * 10, cy: 1, n: 8 })); g.box(-16.7, 17.7, -5.9, 16.7, 18.7, -5.2, 'hazard', 0);
  g.bone('hot', 'lid', [0, 17.4, 1]).two(s => sb(g, s, 3, 19, -5.75, 13, 20.1, -5.3, 'melt', 0)).box(-15.8, 17.15, -5.3, 15.8, 17.75, 7.3, 'melt', 0);
  g.hull(); g.two(s => g.cyl(50.6, 51.6, 1.9, 1.9, 'dark', { ...Y, cx: s * 23, cy: 1, n: 10 }).cyl(51, 54.2, 1.2, 1, 'dark', { ...Y, cx: s * 23, cy: 1, n: 10 })); g.bone('beacon', 'hull', [0, 51, 1]); g.two(s => g.cyl(51.4, 54.6, 1.5, 1.3, 'red', { ...Y, cx: s * 23, cy: 1, n: 10 }));
  return g; };
// la sous-combinaison : gilet matelasse, col et plaques de plomb
const liner = () => { const g = new L.Rig(); g.box(-7, -9, -3.4, 7, 9, 3.4, 'canvas', 1.2); g.two(s => { g.at([s * 7, 7.4, 0], [0, 0, s * 24], h => h.cyl(-13, 1, 2.6, 3.3, 'canvas', { ...Y, n: 8 }).cyl(-14.4, -12.6, 2.9, 2.9, 'dark', { ...Y, n: 8 })); sb(g, s, 1.2, 0, -4.3, 5.8, 6.6, -3, 'paintd', .5); sb(g, s, 1.2, -7.4, -4.3, 5.8, -1.2, -3, 'paintd', .5); }); g.cyl(8.4, 11.4, 4.4, 3.8, 'dark', { ...Y, n: 10 }).box(-.6, -8.6, -4, .6, 8.4, -3.2, 'brass', 0).box(-7.3, -9.6, -3.8, 7.3, -7.8, 3.8, 'hazard', 0); return g; };
const icon = quads => { const K = 4, N = 64, big = render(quads, { w: N * K, h: N * K, yaw: 205, pitch: 16, bg: null, pad: K * 2 }), o = new Img(N, N); for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) { let n = 0, t = [0, 0, 0]; for (let j = 0; j < K; j++) for (let i = 0; i < K; i++) { const p = big.get(x * K + i, y * K + j); if (p[3]) { n++; t = t.map((v, k) => v + p[k]); } } if (n >= K * K * .4) o.set(x, y, [...mul(t, 1.2 / n).map(v => Math.min(255, v)).slice(0, 3), 255]); } return o; };

const [paint, paintd] = L.PAINT.signal, tex = L.ATLAS.image({ paint, paintd }), vest = F.flat(liner().m, tex, {}), BUILT = { casting_booth: booth(), weapon_foundry: foundry() };
for (const [id, g] of Object.entries(BUILT)) { g.org = {}; for (const k of Object.keys(g.m)) if (!g.m[k].length) delete g.m[k]; else g.org[k] = g.bones[k.replace(/^(glow|lamp)_/, '')].at; console.log(id, g.faces, 'faces,', Object.keys(g.bones).length, 'os'); }
if (PREVIEW) { fs.mkdirSync(PREVIEW, { recursive: true });
  const show = (name, id, yaw, pitch, shift) => { const g = BUILT[id]; render(F.flat(g.m, tex, Object.fromEntries(Object.entries(g.org).map(([k, o]) => [k, o.map((v, i) => v + (shift(k.replace(/^(glow|lamp)_/, '')) || [0, 0, 0])[i])]))), { w: 760, h: 680, yaw, pitch }).save(path.join(PREVIEW, name + '.png')); };
  const open = i => k => { const m = k.match(/^(?:mold|hot)(\d)_([lr])$/); return m && +m[1] !== i && [m[2] === 'r' ? 15 : -15, 0, 0]; };
  show('ouvert', 'casting_booth', 200, 12, open(-1)); show('plastron', 'casting_booth', 160, 10, open(2)); show('presse_ouverte', 'weapon_foundry', 200, 14, k => /^(lid|hot)$/.test(k) && [0, 13, 0]); show('presse_fermee', 'weapon_foundry', 155, 20, () => 0); icon(vest).save(path.join(PREVIEW, 'liner.png')); return; }

// ------------------------------------------------------------------ ecriture dans le projet
const mc = require('./mc.js'), { A, J } = mc, { cube: c, cloneBlock, craft, M } = require('./blocks.js'), P = '~/coulee', TAB = 'Weaponscreativetab', el = (e, r) => ['CUSTOM:' + e, 'uranium:' + r];
const bySize = l => { const S = new Map(); for (const { v, g } of l) { const b = S.get(g) || S.set(g, [1e9, 1e9, 1e9, -1e9, -1e9, -1e9]).get(g); for (const q of v) for (let i = 0; i < 3; i++) { b[i] = Math.min(b[i], q[i]); b[i + 3] = Math.max(b[i + 3], q[i]); } } const D = new Map([...S].map(([g, b]) => [g, Math.hypot(b[3] - b[0], b[4] - b[1], b[5] - b[2])])); return l.map((f, i) => [f, i]).sort(([a, i], [b, j]) => D.get(b.g) - D.get(a.g) || a.g - b.g || i - j).map(x => x[0]); };
for (const [id, g] of Object.entries(BUILT)) { for (const k of Object.keys(g.m)) g.m[k] = bySize(g.m[k]); fs.writeFileSync(mc.abs(`${A}vehicle_meshes/${id}.mesh`), F.pack(g.m)); mc.write(`${A}vehicle_meshes/${id}.json`, JSON.stringify({ paint: 'signal', exhaust: [], bones: Object.fromEntries(Object.entries(g.bones).map(([k, b]) => [k, [b.parent || '', ...b.at]])) })); }
icon(vest).save(mc.abs(`${A}textures/item/casting_liner.png`));
mc.item('CastingLiner', 'Casting Liner', { reg: 'casting_liner', tab: TAB, p: P, stack: 16, rarity: 'COMMON', tip: ['Quilted cloth and lead. One is used up each time you step into a casting booth.'] });

const paintB = M.paint('#d2ac1c', .22), lit = (on, col) => on ? M.glow(col) : M.dark, LT = on => on ? { light: 12, thin: true } : { thin: true };
// deux pupitres : un ecran incline, une petite cuve temoin ; la fonderie a deux grosses touches de part et d'autre
const desk = (on, foundry) => [c(1, 0, 3, 14, 2, 11, M.dark), c(2.5, 2, 5, 11, 8, 7, paintB), c(3, 3, 4.8, 10, 5, .4, M.vent), c(1.5, 10, 3.6, 13, 1.5, 10, M.steel), c(2, 11.5, 10, 12, 4.6, 2.4, M.gun), c(4.4, 12.2, 9.8, 7.2, 3.2, .3, lit(on, '#ff9a2e'), LT(on)), ...(foundry ? [c(2.2, 11.5, 4.6, 3.6, .7, 3.4, lit(on, '#ffb347'), LT(on)), c(10.2, 11.5, 4.6, 3.6, .7, 3.4, lit(on, '#ffb347'), LT(on)), c(6.6, 11.5, 5, 2.8, .4, 2.6, M.hazard)] : [c(3, 11.5, 4.8, 4, .5, 3.2, M.hazard), c(9.4, 11.5, 4.6, 3.6, 2.2, 3.6, M.dark), c(9.9, 13.6, 5.1, 2.6, .3, 2.6, lit(on, '#ff7a1e'), LT(on))]), c(1, 1.9, 12.4, 14, 1.4, 1.8, M.hazard)];
for (const [name, reg, en, tip, f, seed, rows] of [
  ['CastingBooth', 'casting_booth', 'Casting Booth', ['Right-click it with thorium, uranium, radium, polonium or plutonium ingots.', 'Then step into the booth behind it, without armor and with a casting liner: the armor is cast on you.', 'It needs a clear area 5 blocks wide and 5 high behind it.'], false, 5501, ['SBS', 'HUH', 'LCL']],
  ['WeaponFoundry', 'weapon_foundry', 'Weapon Foundry', ['Right-click it with ingots, then with an empty hand to choose the mould: left side, right side.', 'Pour, then quench at the right heat. A perfect quench makes a masterwork.', 'It needs a clear area 5 blocks wide and 4 high behind it.'], true, 5502, ['SBS', 'HUH', 'SCS']]]) {
  cloneBlock('TurbineController', name, en, tip, { slots: 1, formed: true, boxes: desk(false, f), on: desk(true, f), seed, p: P, tab: TAB });
  const b = `${J}block/${name}Block.java`, e = `${J}block/entity/${name}BlockEntity.java`; mc.write(b, mc.read(b).replace('.requiresCorrectToolForDrops()', ''));
  let t = mc.read(e); t = t.replace('return IntStream.range(0, this.getContainerSize()).toArray();', 'return new int[0];').replace('\nimport java.util.stream.IntStream;\n', '').replace(/(boolean canPlaceItem\([^)]*\) \{\n\t\treturn )true/, '$1false'); if (!t.includes('return new int[0];')) throw new Error('faces de ' + name); mc.write(e, t); // tout se fait a la main
  const m = `elements/${name}.mod.json`, d = JSON.parse(mc.read(m)); d.definition.requiresCorrectTool = false; mc.json(m, d); const T = mc.R.tag_elements['BLOCKS:minecraft:mineable/pickaxe']; if (!T.includes('CUSTOM:' + name)) T.push('CUSTOM:' + name);
  const I = 'src/main/resources/data/minecraft/tags/block/needs_iron_tool.json', N = JSON.parse(mc.read(I)); N.values = N.values.filter(v => v !== 'uranium:' + reg); mc.json(I, N); mc.R.mod_elements.find(x => x.name === name).locked_code = true;
  const K = { S: el('SteelPlate', 'steel_plate'), H: el('HydraulicPiston', 'hydraulic_piston'), U: el('ControlUnit', 'control_unit'), L: el('LeadPlate', 'lead_plate'), C: el('MachineCasing', 'machine_casing'), B: ['Blocks.BLAST_FURNACE', 'minecraft:blast_furnace'] }; craft(name + 'Recipe', reg + '_recipe', rows, Object.fromEntries([...new Set(rows.join(''))].map(x => [x, K[x]])), el(name, reg), 1, P);
}
craft('CastingLinerRecipe', 'casting_liner_recipe', ['LWL', 'WWW', 'LWL'], { L: el('LeadPlate', 'lead_plate'), W: ['Blocks.WHITE_WOOL', 'minecraft:white_wool'] }, el('CastingLiner', 'casting_liner'), 2, P);

// ------------------------------------------------------------------ arbre
{ const f = `${J}UraniumTechTree.java`, t = mc.read(f), nl = t.includes('\r\n') ? '\r\n' : '\n', ls = t.split(nl).filter(l => !/^ +bonus\("cast_/.test(l) && !l.includes('// Coulee (')), i = ls.findIndex(l => l.includes('bonus("fd_glowfin"')); if (i < 0) throw new Error('noeud fd_glowfin');
  ls.splice(i, 0, '            // Coulee (tools/atelier/coulee.js, moteur : UraniumCasting)',
    '            bonus("cast_foundry", "weapon_foundry", "Weapon foundry", "Casts every blade, shield, barrel and receiver. Quench the metal at the right heat: a perfect one hits harder and lasts longer.", 3, 57, MACHINE, SYS_THORIUM, "th_ingot");',
    '            bonus("cast_booth", "casting_booth", "Casting booth", "Pours your armor straight on your body, piece by piece. A perfect quench makes a masterwork that lasts half as long again.", 4, 57, MACHINE, SYS_THORIUM, "cast_foundry");',
    '            bonus("cast_liner", "casting_liner", "Casting liner", "Wear it under the molten metal, or burn. One per visit to the booth.", 5, 57, EQUIPEMENT, SYS_THORIUM, "cast_booth");');
  if (!ls.some(l => l.includes('"casting_booth_recipe"'))) ls.splice(ls.findIndex(l => l.includes('RECIPE_FILES = {')) + 1, 0, '                "casting_booth_recipe", "weapon_foundry_recipe", "casting_liner_recipe",'); mc.write(f, ls.join(nl)); }
mc.element('UraniumCasting', 'code', { reg: 'uranium_casting', locked: true, path: P, files: [`${J}UraniumCasting.java`] });
mc.save();
