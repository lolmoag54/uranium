// Armes de melee et boucliers par metal (2026-12-27, demande de Paul) : images, modeles, recettes, noeuds, textes et enchantements. MCreator FERME.
// node tools/atelier/arsenal.js [planche.png]     Les listes (types, metaux, boucliers) et les nombres sont dans UraniumArsenal.java, lus ici : une seule source.
// Un type nouveau : une ligne t(...) dans Java, son dessin dans SHAPE, sa recette dans GRID. Un metal nouveau : une ligne m(...), sa palette dans LOOK, sa place dans PLACE.
const fs = require('fs'), mc = require('./mc.js'), { paint, poly, rect, circ, ring, sub, mir, arc, gear, P, G, rod, crack, both, C } = require('./outils.js'), { cube, build, quads } = require('./blocks.js'), { M, sheet, hex, mix, h2, fbm } = require('./art.js'), { render } = require('./view.js'), MF = require('./melee_fines.js'), FC = require('./facettes.js'), { A, D, J } = mc;
const SRC = mc.read(`${J}UraniumArsenal.java`), str = '"((?:[^"\\\\]|\\\\.)*)"', num = '(-?[\\d.]+)', BOARD = [];
const TYPES = [...SRC.matchAll(new RegExp(`^ +t\\(${str}, ${str}, ${num}, ${num}, ${num}, ${str}((?:, [A-Z_]+)*)\\);`, 'gm'))].map(m => ({ id: m[1], name: m[2], text: m[6], traits: m[7].split(', ').filter(Boolean) }));
const METALS = [...SRC.matchAll(new RegExp(`^ +m\\(${str}, ${str}, ${str}, (\\d+), (\\d+), (\\d+), ${str}\\);`, 'gm'))].map(m => ({ id: m[1], name: m[2], ingot: m[3], text: m[7] }));
const GUARDS = [...SRC.matchAll(new RegExp(`^ +g\\(${str}, ${str}, .*?${str}\\);`, 'gm'))].map(m => ({ id: m[1], name: m[2], text: m[3] })), TRAIT = Object.fromEntries([...SRC.matchAll(/([A-Z_]+)\("([^"]+)"\)/g)].map(m => [m[1], m[2]]));

// ------------------------------------------------------------------ une palette par metal : b lame, t garniture, h manche, g lueur
const ramp = s => s.split(' ').map(x => [0, 2, 4].map(i => parseInt(x.slice(i, i + 2), 16)));
Object.assign(C, { lead: ramp('17191f 262a33 3d434f 5a6270 7b8492 a0a9b5 cfd6dd'), thor: ramp('0b1a30 15345c 22568f 3a82c6 6fb2ea aedcfb f0fbff'), cobalt: ramp('08305c 1160b0 3a9cf5 8fd0ff e0f6ff ffffff'), wood: ramp('1c110a 35210f 553619 7a5128 a3743f'), bisA: ramp('2a1030 5e2468 a03c86 e0639a ffa0b4 ffe0d8'), bisB: ramp('08302e 0f5f5a 1f9a86 5fd0a4 b4f0c0 f4ffe8'), bisC: ramp('3a2606 7a540e c0912a efc85a ffe9a0 fffbe6') });
const bis = (u, v) => { const k = Math.floor((Math.abs(u) + Math.abs(v) * 1.6) / 2.2) % 3; return [C.bisA, C.bisB, C.bisC][k]; };
const LOOK = {
  steel: { b: 'steel', t: 'gun', h: 'leather' }, lead: { b: 'lead', t: 'steel', h: 'wood' }, thorium: { b: 'thor', t: 'steel', h: 'rubber', g: 'cobalt' }, uranium: { b: 'olive', t: 'steel', h: 'rubber', g: 'fuel', wrap: (u, v) => ((u - v * .9) % 4 + 4) % 4 < 1.6 ? C.hazard : null },
  radium: { b: 'mint', t: 'brass', h: 'leather', g: 'mint', wrap: u => (u % 2.4) < .7 ? C.brass : null }, bismuth: { b: 'bisA', t: 'gun', h: 'wood', tex: bis }, polonium: { b: 'violet', t: 'gold', h: 'lacquer', g: 'violet' }, plutonium: { b: 'char', t: 'ember', h: 'rubber', g: 'ember', tex: (u, v) => crack(5, .11, 3.6)(u, v) ? { c: C.ember, glow: 1, t: .62 } : null },
};
const S = L => ({
  /** lame (biseau clair au bord), garniture, manche, filet de lumiere */
  b: (d, o = {}) => P(d, L.b, { bev: 1.7, edge: .5, z: 1.2, ...(L.tex ? { tex: L.tex } : {}), ...o }), t: (d, o = {}) => P(d, L.t, { bev: 1.1, z: 1.8, ...o }),
  h: (a, b, r = 1.05, o = {}) => rod(a, b, r, L.h, { ...(L.wrap ? { tex: L.wrap } : {}), ...o }), g: d => L.g ? [G(d, L.g, { bev: .6, z: 1.7 })] : [],
});
const blade = (a, b, w, tip = 4) => poly(mir([[a, 0], [a, w], [b - tip, w * .82], [b, 0]])), bent = (a, b, w, k, tip = 5) => { const top = [], low = []; for (let i = 0; i <= 10; i++) { const q = i / 10, u = a + (b - a) * q, c = k * q * q, hw = w * Math.min(1, (1 - q) * (b - a) / tip + .02); top.push([u, c + hw * .55]); low.push([u, c - hw]); } return poly([...top, ...low.reverse()]); };
const SHAPE = {
  dagger: s => [s.h(3, 10), s.t(circ(2.4, 0, 1.7)), s.t(rect(9.6, 11.4, -3.6, 3.6)), s.b(blade(11.4, 26, 2.3, 7)), ...s.g(rect(12.4, 20, -.4, .4))],
  parrying_dagger: s => [s.h(3, 10), s.t(circ(2.4, 0, 1.7)), s.t(rect(9.4, 11.2, -5.2, 5.2)), ...both(q => s.b(poly([[10, q * 3.6], [11, q * 5.6], [20.6, q * 3.6], [12, q * 3.4]]), { bev: 1 })), s.b(blade(11.4, 28, 1.7, 7)), ...s.g(circ(10.4, 0, 1))],
  longsword: s => [s.h(1, 9), s.t(circ(.2, 0, 1.9)), s.t(rect(8.4, 10.4, -5, 5)), ...both(q => s.t(circ(9.4, q * 5, 1.2))), s.b(blade(10.4, 37, 2.1, 5)), ...s.g(rect(12, 30, -.4, .4))],
  greatsword: s => [s.h(-1, 10, 1.2), s.t(circ(-1.6, 0, 2.2)), s.t(poly(mir([[9.4, 0], [8.6, 6.8], [11, 7.2], [12.4, 3.4], [12.4, 0]]))), s.b(poly(mir([[12, 0], [12, 3.7], [15, 2.8], [17, 4.6], [32.6, 3.8], [38.4, 0]])), { bev: 2.4 }), ...s.g(rect(14, 32, -.55, .55))],
  katana: s => [s.h(-1, 11, 1.15, { tex: (u, v) => ((u + Math.abs(v)) % 2.6) < 1 ? C.gun : null }), s.t(circ(11.6, 0, 2.7)), s.b(bent(12, 38, 1.8, 2.6, 5), { bev: 1.3 }), ...s.g(rect(12.6, 14.6, -.8, .8))],
  rapier: s => [s.h(1, 8), s.t(circ(.4, 0, 1.5)), s.t(ring(9.4, 0, 4, .55)), s.t(arc(7, 0, 5.4, 60, 170, .6, .3)), s.t(rect(8.6, 10, -5.2, 5.2)), s.b(blade(10, 38, 1.05, 7), { bev: .8 }), ...s.g(circ(9.4, 0, 1.2))],
  saber: s => [s.h(1, 9), s.t(arc(6.6, 0, 5.8, 20, 168, .8, .5)), s.t(rect(8.6, 10.2, -4, 5)), s.b(bent(10, 37, 2.5, 4.4, 8)), ...s.g(circ(9.4, 0, 1))],
  battleaxe: s => [s.h(-2, 34, 1.1), s.t(circ(-2, 0, 1.6)), ...both(q => s.b(poly([[21, q * .8], [28.6, q * .8], [32.4, q * 6], [33.6, q * 10.6], [24.6, q * 12.2], [16, q * 10.6], [17.4, q * 6]]), { bev: 2.4 })), s.t(rect(20.4, 29.4, -2, 2)), s.t(poly(mir([[33, 0], [33, 1.3], [38, 0]]))), ...s.g(circ(24.8, 0, 1.2))],
  war_axe: s => [s.h(0, 30, 1.05), s.t(circ(0, 0, 1.5)), s.b(poly([[20, .8], [28, .8], [30.6, 6], [31, 11.4], [24, 12.4], [16.6, 9.8], [19, 6]]), { bev: 2.2 }), s.b(poly([[22, -.8], [26.4, -.8], [24.2, -7]]), { bev: 1.1 }), s.t(rect(19.6, 28.8, -1.9, 1.9)), ...s.g(circ(24.2, 0, 1))],
  warhammer: s => [s.h(-2, 30, 1.2), s.t(circ(-2, 0, 1.8)), s.b(rect(22, 32, -8, 8), { bev: 2.4 }), ...both(q => s.t(q > 0 ? rect(21.4, 32.6, 7, 9.6) : rect(21.4, 32.6, -9.6, -7))), s.t(rect(20.6, 33.4, -1.9, 1.9)), ...both(q => s.g(rect(25, 29, q * 4 - .7, q * 4 + .7))).flat()],
  mace: s => [s.h(0, 24, 1.05), s.t(circ(0, 0, 1.6)), s.b(gear(28, 0, 5, 7, 2), { bev: 2 }), s.t(circ(28, 0, 2.6)), s.t(rect(20.6, 23, -2, 2)), s.t(poly(mir([[32.4, 0], [33, 1.2], [37, 0]]))), ...s.g(circ(28, 0, 1.3))],
  halberd: s => [s.h(-4, 32, .95), s.b(poly([[22, .6], [28.6, .6], [30, 5], [30.4, 9], [25, 10], [18.6, 8], [20.6, 4.6]]), { bev: 1.9 }), s.b(poly([[22.6, -.6], [27, -.6], [26.4, -4], [21, -7.4], [23.4, -3.4]]), { bev: 1.1 }), s.t(rect(21.4, 29.6, -1.6, 1.6)), s.b(poly(mir([[30, 0], [31.4, 1.7], [38.6, 0]])), { bev: 1.1 }), s.t(rect(-4, -2, -1.5, 1.5)), ...s.g(circ(25.4, 0, .9))],
  glaive: s => [s.h(-4, 23, .95), s.t(rect(21, 24, -1.8, 1.8)), s.b(poly([[24, -1.6], [31, -3.4], [36.4, -2], [38.4, 2.4], [33, 2.4], [27, 2], [24, 1.6]]), { bev: 1.7 }), s.b(poly([[24.6, 1.4], [28.4, 1.8], [25.4, 4.6]]), { bev: .9 }), s.t(rect(-4, -2, -1.5, 1.5)), ...s.g(rect(25.6, 33, -.5, .3))],
  pike: s => [s.h(-4.4, 31, .85), s.t(rect(29, 31.2, -1.5, 1.5)), s.b(poly(mir([[31, 0], [32.6, 1.9], [35, 1.3], [38.8, 0]])), { bev: 1 }), ...both(q => s.t(poly([[27.6, q * .6], [29.4, q * .8], [28.4, q * 2.6]]))), s.t(rect(-4.4, -2.6, -1.3, 1.3)), ...s.g(circ(30.1, 0, .7))],
  lance: s => [s.h(-3, 6, 1.3), s.t(poly(mir([[-4, 0], [-3, 1.9], [-1.4, 0]]))), s.b(poly(mir([[9, 0], [9, 3.4], [38.8, 0]])), { bev: 2 }), s.t(poly(mir([[5.4, 0], [5.4, 2.2], [9.6, 5.8], [10.6, 5], [10.6, 0]]))), ...[16, 23].map(u => s.t(rect(u, u + 1, -(38.8 - u) * .115 - .5, (38.8 - u) * .115 + .5))), ...s.g(circ(8, 0, 1.2))],
  quarterstaff: s => [s.h(-3.6, 38, 1.25), ...[[-4.4, 1], [33, 38.6]].map(([a, b]) => s.b(rect(a, b, -1.9, 1.9), { bev: 1.2 })), ...[2, 14, 19, 31].map(u => s.t(rect(u, u + 1.1, -1.7, 1.7))), ...s.g(rect(34.4, 37, -.6, .6))],
  scythe: s => [s.h(-4, 33, 1), s.b(arc(18, .6, 14.4, -6, 96, 2.5, .15, 1.3, 6), { bev: 1.6 }), s.t(rect(29.4, 34.6, -1.8, 1.8)), s.t(poly([[8, .6], [9.8, .6], [9, 4]])), s.t(rect(-4, -2, -1.5, 1.5)), ...s.g(arc(18, .6, 13.4, 8, 74, .4, .1))],
  javelin: s => [s.h(0, 29, .8), s.t(rect(27, 29, -1.4, 1.4)), s.b(poly(mir([[29, 0], [31, 1.9], [38, 0]])), { bev: 1 }), ...both(q => s.t(poly([[0, q * .5], [4.6, q * .5], [2.6, q * 2.8], [-1, q * 2.8]]), { bev: .8 })), ...s.g(circ(28, 0, .6))],
  throwing_knife: s => [s.t(ring(6.6, 0, 1.9, .6)), s.h(8, 14, .95), s.t(rect(13.4, 14.6, -1.8, 1.8)), s.b(blade(14.6, 29, 2, 8), { bev: 1.3 }), ...s.g(rect(15.6, 21, -.35, .35))],
  tomahawk: s => [s.h(3, 28, 1), s.t(circ(3, 0, 1.4)), s.b(poly([[20.4, .6], [25.6, .6], [27.6, 5], [28.4, 9.4], [22.4, 9.8], [18, 8], [19.8, 4.6]]), { bev: 1.7 }), s.b(poly([[21.4, -.6], [24.8, -.6], [23, -5.6]]), { bev: 1 }), s.t(rect(20, 26.4, -1.6, 1.6)), ...s.g(circ(23.2, 0, .9))],
  cestus: s => [P((u, v) => Math.max(Math.abs(u - 15) - 9, Math.abs(v) - 7 + Math.max(0, 9 - u) * .3), 'leather', { bev: 2.6, z: 1.6 }), ...[10, 13].map(u => s.t(rect(u - .7, u + .7, -6.4, 6.4), { bev: .7 })), s.b(poly(mir([[18, 0], [18, 7.6], [23.6, 7.6], [25, 6], [25, 0]])), { bev: 1.8 }), ...[-5, -1.7, 1.7, 5].map(v => s.b(circ(25.4, v, 1.7), { bev: 1.1, z: 2 })), ...s.g(rect(20, 22, -4.6, 4.6))],
};

// ------------------------------------------------------------------ taille en main : [echelle, prise le long du manche (u)]. La main reste sur la prise, quelle que soit la taille.
const HAND = { dagger: [.85, 6], parrying_dagger: [.85, 6], longsword: [1.2, 5], greatsword: [1.6, 5], katana: [1.25, 6], rapier: [1.25, 5], saber: [1.2, 5], battleaxe: [1.45, 7], war_axe: [1.1, 6], warhammer: [1.45, 8], mace: [1.1, 5], halberd: [1.9, 11], glaive: [1.9, 11], pike: [2.3, 11], lance: [2.1, 2], quarterstaff: [1.75, 15], scythe: [1.75, 11], javelin: [1.5, 14], throwing_knife: [.75, 11], tomahawk: [.95, 7], cestus: [.75, 13] };
const off = u => (u * Math.SQRT1_2 + 4) / 2 - 8, r3 = v => v.map(x => Math.round(x * 1000) / 1000);
function display([k, u]) {
  const f = (rot, T, s0, s) => { const a = (45 + rot) * Math.PI / 180, q = Math.SQRT2 * (s0 * off(4) - s * off(u)); return { translation: r3([T[0], T[1] + Math.sin(a) * q, T[2] + Math.cos(a) * q]), scale: r3([s, s, s]) }; }, lean = k > 1.1 ? 60 : 25, third = f(55, [0, 4, .5], .85, .85 * k), first = f(lean, [1.13, k < 1 ? 5 : 3.2, 1.13], .68, .68 * (1 + (k - 1) * (k < 1 ? .3 : .5))); // les longues penchent vers l'avant, sinon la pointe vient dans l'oeil
  return { thirdperson_righthand: { rotation: [0, -90, 55], ...third }, thirdperson_lefthand: { rotation: [0, 90, -55], ...third }, firstperson_righthand: { rotation: [0, -90, lean], ...first }, firstperson_lefthand: { rotation: [0, 90, -lean], ...first } };
}
const MELEE = {}; MF.ATLAS.image().save(mc.abs(`${A}textures/entities/melee_fines.png`)); // armes en volume (melee_fines.js) : maillages dans gun_meshes/melee.mesh, dessine par client/renderer/item/MeleeRenderer 
const one = (id, m) => mc.json(`${A}items/${id}.json`, { model: m }), plain = id => ({ type: 'minecraft:model', model: `uranium:item/${id}` });
for (const t of TYPES) { if (!SHAPE[t.id] || !HAND[t.id]) throw new Error('dessin manquant : ' + t.id); mc.json(`${A}models/item/arsenal_${t.id}.json`, { parent: 'item/generated', display: display(HAND[t.id]) }); }
for (const m of METALS) for (const [i, t] of TYPES.entries()) {
  const id = `${m.id}_${t.id}`, { im } = paint(SHAPE[t.id](S(LOOK[m.id])), 32, i * 7 + 3); fine = MF.TYPES[t.id] && MF.build(t.id, m.id), pic = fine ? MF.icon(fine) : im; pic.save(mc.abs(`${A}textures/item/${id}.png`)); BOARD.push([id, pic]);
  if (fine) { const g = MF.turned(fine); MELEE[id] = g.frame; if (g.glow_frame) MELEE[id + '_glow'] = g.glow_frame; }
  mc.json(`${A}models/item/${id}.json`, { parent: `uranium:item/arsenal_${t.id}`, textures: { layer0: `uranium:item/${id}` } }); one(id, fine ? { type: 'minecraft:select', property: 'minecraft:display_context', cases: [{ when: 'gui', model: plain(id) }], fallback: { type: 'minecraft:special', base: `uranium:item/${id}`, model: { type: 'uranium:melee', mesh: id } } } : plain(id)); mc.lang(`item.uranium.${id}`, `${m.name} ${t.name}`);
}

// ------------------------------------------------------------------ boucliers : cubes autour de l'origine, comme celui du jeu, pour reprendre ses poses
const COL = { steel: ['#8b949d', '#3c424b', '#c9d3da'], lead: ['#59626e', '#2f343d', '#8b949d'], thorium: ['#3a78b8', '#1f3a5c', '#8fd0ff'], uranium: ['#5a6e38', '#2f3a22', '#bfff4a'], radium: ['#1fae82', '#8a5a1c', '#c9ffe9'], bismuth: ['#b0508e', '#1f8a7a', '#ffe9a0'], polonium: ['#3a304f', '#c68c2e', '#d4a8ff'], plutonium: ['#463632', '#1a1413', '#ff8d34'] };
const iris = (x, y, w, h, s) => { const k = Math.floor((Math.abs(x - w / 2) + Math.abs(y - h / 2) + 60) / 4) % 3; return [...hex(['#c0508e', '#2fa88e', '#d8b04a'][k]).map(v => v * (.8 + .35 * fbm(x / 4, y / 4, s))), 0]; };
const ember = (x, y, w, h, s) => { const c = M.corium(x, y, w, h, s); return c; };
function shieldBoxes(m, tower) {
  const [a, b, c] = COL[m], rust = { rust: .2 }, face = m === 'bismuth' ? iris : m === 'plutonium' ? ember : M.paint(a, .22), rim = M.paint(b, .24), glow = M.glow(c), lit = !['steel', 'lead', 'bismuth'].includes(m), hub = lit ? glow : M.paint(c, .1), z = 1, q = [];
  if (tower) {
    q.push(cube(-7, -13, z, 14, 25, 1, face), cube(-5, 12, z, 10, 2, 1, face), cube(-5, -15, z, 10, 2, 1, face), cube(-8, -13, z - .4, 1, 25, 1.8, rim), cube(7, -13, z - .4, 1, 25, 1.8, rim), cube(-5, 14, z - .4, 10, 1, 1.8, rim), cube(-5, -16, z - .4, 10, 1, 1.8, rim),
      cube(-7, 6, z + 1, 14, 1.4, .6, rim), cube(-7, -7.4, z + 1, 14, 1.4, .6, rim), cube(-1, -13, z + 1, 2, 25, .4, rim), cube(-3, -3, z + 1, 6, 6, 1, rim), cube(-2, -2, z + 2, 4, 4, .8, hub, lit ? { light: 10 } : {}));
    if (lit) for (const y of [8.4, -10.4]) q.push(cube(-5.4, y, z + 1, 3, 1, .3, glow, { light: 10 }), cube(2.4, y, z + 1, 3, 1, .3, glow, { light: 10 }));
  } else q.push(cube(-6, -7, z, 12, 14, 1, face), cube(-4, 7, z, 8, 2, 1, face), cube(-4, -9, z, 8, 2, 1, face), cube(-7, -6, z - .3, 1, 12, 1.6, rim), cube(6, -6, z - .3, 1, 12, 1.6, rim), cube(-4, 9, z - .3, 8, 1, 1.6, rim), cube(-4, -10, z - .3, 8, 1, 1.6, rim), ...[-1, 1].flatMap(s => [cube(s > 0 ? 4 : -6, 7, z - .3, 2, 1.2, 1.6, rim), cube(s > 0 ? 4 : -6, -8.2, z - .3, 2, 1.2, 1.6, rim)]),
      cube(-2.6, -2.6, z + 1, 5.2, 5.2, 1, rim), cube(-1.6, -1.6, z + 2, 3.2, 3.2, .9, hub, lit ? { light: 10 } : {}), ...[[-4.6, 4.6], [3.6, 4.6], [-4.6, -5.6], [3.6, -5.6]].map(([x, y]) => cube(x, y, z + 1, 1, 1, .5, M.steel)));
  q.push(cube(-1, -3, -4, 2, 6, 1, M.cloth('#4a3426')), cube(-1, -3, -3, 2, 1, 4, M.dark), cube(-1, 2, -3, 2, 1, 4, M.dark));
  return q;
}
const D3 = (rot, t, s) => ({ rotation: rot, translation: t, scale: [s, s, s] }), GUI = tower => D3([15, -25, -5], tower ? [1.6, 2.6, 0] : [2, 3, 0], tower ? .5 : .72);
const pose = tower => ({ thirdperson_righthand: D3([0, 90, 0], [10, 6, -4], 1), thirdperson_lefthand: D3([0, 90, 0], [10, 6, 12], 1), firstperson_righthand: D3([0, 180, 5], [-10, tower ? 0 : 1.75, -10], 1.25), firstperson_lefthand: D3([0, 180, 5], [10, tower ? -1.5 : 0, -10], 1.25), gui: GUI(tower), fixed: D3([0, 180, 0], [-4.5, 4.5, -5], .55), ground: D3([0, 0, 0], [2, 4, 2], .25) });
const guard = tower => ({ thirdperson_righthand: D3([45, 155, 0], [-3.49, 11, -2], 1), thirdperson_lefthand: D3([45, 155, 0], [11.51, 7, 2.5], 1), firstperson_righthand: D3([0, 180, -5], [-15, tower ? -6 : 3.25, -11], 1.25), firstperson_lefthand: D3([0, 180, -5], [5, tower ? -5 : 5, -11], 1.25), gui: GUI(tower) });
const seen = [];
for (const m of METALS) for (const [i, g] of GUARDS.entries()) {
  const id = `${m.id}_${g.id}`, tower = i === 1, boxes = shieldBoxes(m.id, tower), { im, el } = build(boxes, 80 + i); im.save(mc.abs(`${A}textures/block/${id}.png`));
  const tex = { 0: `uranium:block/${id}`, particle: `uranium:block/${id}` };
  mc.json(`${A}models/item/${id}.json`, { gui_light: 'front', textures: tex, elements: el, display: pose(tower) }); mc.json(`${A}models/item/${id}_blocking.json`, { parent: `uranium:item/${id}`, display: guard(tower) });
  { const v = MF.buildGuard(g.id, m.id); MELEE[id] = v.frame; if (v.glow_frame) MELEE[id + '_glow'] = v.glow_frame; } // en volume (melee_fines.js) ; les cubes ne servent plus que de repere pour les poses
  const solid = base => ({ type: 'minecraft:special', base: `uranium:item/${base}`, model: { type: 'uranium:melee', mesh: id, upright: true } }); one(id, { type: 'minecraft:condition', property: 'minecraft:using_item', on_false: solid(id), on_true: solid(id + '_blocking') }); mc.lang(`item.uranium.${id}`, `${m.name} ${g.name}`);
  seen.push([id, render(quads(boxes, 80 + i), { w: 220, h: 220, yaw: 28, pitch: 12 })]);
}

fs.writeFileSync(mc.abs(`${A}gun_meshes/melee.mesh`), FC.pack(MELEE));

// ------------------------------------------------------------------ recettes d'etabli. I : lingot, S : baton, L : cuir, P : planche
const GRID = { dagger: [[' I', 'S '], 1], parrying_dagger: [['II', 'SL'], 1], longsword: [[' I ', ' I ', 'LSL'], 1], greatsword: [[' I ', 'III', 'LSL'], 1], katana: [['  I', ' I ', 'S  '], 1], rapier: [['  I', 'II ', 'SI '], 1], saber: [[' I', ' I', 'LS'], 1], battleaxe: [['III', 'ISI', ' S '], 1], war_axe: [['II ', 'ISL', ' S '], 1], warhammer: [['III', 'III', ' S '], 1], mace: [[' II', ' II', 'S  '], 1], halberd: [[' II', 'ISI', 'S  '], 1], glaive: [['  I', ' SI', 'S  '], 1], pike: [['  I', ' S ', 'S  '], 1], lance: [['  I', ' I ', 'SL '], 1], quarterstaff: [['  S', ' I ', 'S  '], 1], scythe: [['III', '  S', ' S '], 1], javelin: [['I', 'S', 'L'], 2], throwing_knife: [['I', 'L'], 4], tomahawk: [['IL', 'S '], 1], cestus: [['III', 'L L'], 1], shield: [['PIP', 'PPP', ' P '], 1], tower_shield: [['III', 'IPI', 'III'], 1] };
const KEY = { S: 'minecraft:stick', L: 'minecraft:leather', P: '#minecraft:planks' }, RECIPES = [], shapeOf = r => r.pattern.map(l => l.replace(/./g, c => c === ' ' ? ' ' : '<' + [r.key[c]].flat().join() + '>')).join('/'), known = {};
for (const f of fs.readdirSync(mc.abs(`${D}recipe`))) { if (/^arsenal_/.test(f)) { fs.unlinkSync(mc.abs(`${D}recipe/${f}`)); continue; } const r = JSON.parse(mc.read(`${D}recipe/${f}`)); if (r.pattern) known[shapeOf(r)] = f; }
for (const m of METALS) {
  mc.json(`${D}tags/item/arsenal_${m.id}.json`, { replace: false, values: [`uranium:${m.ingot}`] });
  for (const t of [...TYPES, ...GUARDS]) { const [rows, n] = GRID[t.id], id = `${m.id}_${t.id}`, reg = `arsenal_${id}`, w = Math.max(...rows.map(r => r.length)), pattern = rows.map(r => r.padEnd(w)), key = Object.fromEntries([...new Set(pattern.join(''))].filter(c => c !== ' ').map(c => [c, c === 'I' ? `uranium:${m.ingot}` : KEY[c]])), r = { type: 'minecraft:crafting_shaped', category: 'equipment', pattern, key, result: { id: `uranium:${id}`, count: n } };
    const mirror = { pattern: pattern.map(l => [...l].reverse().join('')), key }; for (const q of [r, mirror]) if (known[shapeOf(q)] && known[shapeOf(q)] !== reg) throw new Error(`meme grille : ${reg} et ${known[shapeOf(q)]}`); known[shapeOf(r)] = reg; mc.recipe(reg, r); RECIPES.push(reg); }
}

// ------------------------------------------------------------------ enchantements de bouclier (elements MCreator, comme les autres)
mc.json(`${D}tags/item/shields.json`, { replace: false, values: ['minecraft:shield', ...METALS.flatMap(m => GUARDS.map(g => `uranium:${m.id}_${g.id}`))] });
const NT = 'src/main/resources/data/minecraft/tags/enchantment/non_treasure.json', tag = JSON.parse(mc.read(NT)), reg = mc.R.tag_elements['ENCHANTMENTS:minecraft:non_treasure'], path = mc.R.mod_elements.find(e => e.name === 'GammaEdge').path;
for (const [name, max, weight, cost, desc, fr] of [['Spikes', 3, 5, 2, 'Whoever hits your raised shield in melee is hurt.', 'Pointes'], ['Firebrand', 2, 3, 3, 'Your shield bash sets targets on fire.', 'Tison'], ['Payback', 3, 3, 3, 'Half of what the shield stops is given back by the next bash.', 'Revanche'], ['Deflect', 2, 2, 4, 'Blocked projectiles may fly back to whoever shot them.', 'Renvoi']]) {
  const id = name.toLowerCase(), t = JSON.parse(mc.read('elements/GammaEdge.mod.json')).definition; Object.assign(t, { name, supportedSlots: 'hand', weight, anvilCost: cost, maxLevel: max, incompatibleEnchantments: [], supportedItems: ['TAG:uranium:shields'] });
  mc.json(`${D}enchantment/${id}.json`, { description: { translate: `enchantment.uranium.${id}` }, supported_items: '#uranium:shields', weight, max_level: max, min_cost: { base: 1, per_level_above_first: 10 }, max_cost: { base: 6, per_level_above_first: 10 }, anvil_cost: cost, slots: ['hand'], exclusive_set: [] });
  mc.element(name, 'enchantment', { reg: id, path, def: t, files: [`${D}enchantment/${id}.json`] }); if (!tag.values.includes('uranium:' + id)) tag.values.push('uranium:' + id); if (!reg.includes(`~${name}@CUSTOM:${name}`)) reg.push(`~${name}@CUSTOM:${name}`);
  mc.lang(`enchantment.uranium.${id}`, name, fr); mc.lang(`enchantment.uranium.${id}.desc`, desc);
}
mc.json(NT, tag);

// ------------------------------------------------------------------ noeuds : une seule case par metal (demande de Paul, 2026-12-28), a la place de l'epee quand elle existe, sinon a cote du lingot. Un objet de la famille suffit.
const TREE = mc.read(`${J}UraniumTechTree.java`), HOME = { uranium: ['u_sword', 'uranium_sword'], radium: ['rt_sword', 'radium_sword'], polonium: ['pt_sword', 'polonium_sword'], plutonium: ['put_sword', 'plutonium_sword'] }, SYS = { steel: 'METALS', lead: 'METALS', thorium: 'THORIUM', bismuth: 'POLONIUM' }, L = [];
const taken = new Set([...(TREE + mc.read(`${J}UraniumFirearms.java`)).matchAll(/^ +(?:add|bonus|kill|bonusKill|auto)\("\w+", "\w+", "(?:[^"\\]|\\.)*", "(?:[^"\\]|\\.)*", (\d+), (\d+), \w+, SYS_(\w+)/gm)].map(m => `${m[3]} ${m[1]} ${m[2]}`));
const free = (sys, c, r) => { const o = []; for (let i = 0; i < 6; i++) for (let j = -8; j <= 8; j++) if (r + j >= 0 && !taken.has(`${sys} ${c + 1 + i} ${r + j}`)) o.push([i * 1.6 + Math.abs(j), c + 1 + i, r + j]); const [, x, y] = o.sort((a, b) => a[0] - b[0])[0]; taken.add(`${sys} ${x} ${y}`); return [x, y]; }; // la place libre la plus proche a droite du lingot
for (const m of METALS) { const all = [...TYPES, ...GUARDS].map(t => `${m.id}_${t.id}`), quote = l => l.map(x => `"${x}"`).join(', '); if (HOME[m.id]) { const [node, sword] = HOME[m.id]; if (!TREE.includes(`"${node}", "${sword}"`)) throw new Error('case absente : ' + node); L.push(`        group("${node}", ${quote([sword, ...all])});`); continue; }
  const [, root, c, r] = TREE.match(new RegExp(`(?:add|bonus)\\("(\\w+)", "${m.ingot}", "[^"]*", "(?:[^"\\\\]|\\\\.)*", (\\d+), (\\d+),`)), [x, y] = free(SYS[m.id], +c, +r);
  L.push(`        bonus("arms_${m.id}", "${m.id}_longsword", "${m.name} arms", "Every blade, polearm and shield made of ${m.name.toLowerCase()}. ${m.text ? m.text + ' ' : ''}Craft any one of them to discover them all.", ${x}, ${y}, EQUIPEMENT, SYS_${SYS[m.id]}, "${root}");`, `        group("arms_${m.id}", ${quote(all)});`); }
mc.write(`${J}UraniumArsenalTree.java`, `package net.mcreator.uranium;

import static net.mcreator.uranium.UraniumTechTree.TechTree.*;

/** Genere par tools/atelier/arsenal.js : ne pas modifier a la main. Noeuds de l'arbre et recettes des armes et boucliers par metal (UraniumArsenal). */
final class UraniumArsenalTree {
    static final String[] RECIPES = {
${RECIPES.map(r => `"${r}"`).reduce((o, r, i) => o + (i % 6 ? ' ' : (i ? '\n' : '') + '            ') + r + ',', '')}
    };

    static void nodes() {
${L.join('\n')}
    }

    private UraniumArsenalTree() {}
}
`);
mc.lang('item_group.uranium.arsenal', 'Blades & Shields', 'Lames et boucliers');
for (const n of ['UraniumArsenal', 'UraniumArsenalTree']) mc.element(n, 'code', { reg: mc.snake(n), locked: true, path: '~/armes', files: [`${J}${n}.java`] });
mc.save(); console.log(`${TYPES.length} types x ${METALS.length} metaux + ${GUARDS.length} boucliers = ${(TYPES.length + GUARDS.length) * METALS.length} objets, ${RECIPES.length} recettes`);
if (process.argv[2]) { sheet(BOARD, process.argv[2], { cols: 21, cell: 72 }); sheet(seen, process.argv[2].replace('.png', '_boucliers.png'), { cols: 8, cell: 220 }); }
