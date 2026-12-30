// Grandes structures d'un seul tenant (2026-12-28, demande de Frivolus, d'apres ses deux images) : coeur d'energie (3 paliers) et reacteur a fusion.
// node tools/atelier/structures.js [planche.png]    MCreator FERME.
//
// Repere : unites de 1/16 de bloc, (0, 0, 0) = centre du bloc central ; le controleur de la fusion est devant, au nord (z negatif).
// Chaque boite appartient a une case (celle de son centre, ou « at »). Le jeu ne la dessine que si la case est un bloc de structure : un port, le controleur ou un cable
// pose la restent donc visibles a leur place. Les pieces mobiles (coeur, anneaux) sont dans « parts » et dessinees par UraniumStructures.Client.
// Sorties : assets/uranium/structures/<id>.json (quads par case, formes de collision, pieces), textures/block/structures.png, structures_glass.png.
const fs = require('fs'), mc = require('./mc.js'), { dull, Img, M, face, sheet, hex, mix, mul, clamp, h2, vn, fbm } = require('./art.js'), { render } = require('./view.js'), { A, J } = mc;
const PX = 2;

// ------------------------------------------------------------------ matieres
const iron = M.paint('#6a6058', .3), iron2 = M.paint('#574e47', .34), dark = M.paint('#3a3633', .3), lattice = M.paint('#4d4742', .24), tile = (x, y, w, h, s) => { const c = M.paint('#4a5450', .16)(x % 16, y % 16, 16, 16, s + (x >> 4) * 7 + (y >> 4) * 13), e = x % 16 === 0 || y % 16 === 0; return e ? [...mul(c, .55), 0] : c; };
const steel = (x, y, w, h, s) => { const n = .82 + .3 * fbm((x + y) / 9, (x - y) / 40, s), c = mul(hex('#878d94'), n * (.97 + .06 * h2(x, y, s))); return w > 9 && h > 9 && (x === 2 || x === w - 3) && (y === 2 || y === h - 3) ? [...hex('#c8ced4'), 0] : [...c, 0]; };
const gun = (x, y, w, h, s) => { const c = mul(hex('#4b4d52'), .8 + .4 * fbm(x / 6, y / 6, s)); return w > 9 && h > 9 && (x === 2 || x === w - 3) && (y === 2 || y === h - 3) ? [...hex('#7d8188'), 0] : [...c, 0]; };
const copper = (x, y, w, h, s) => { const n = .78 + .42 * fbm((x + y) / 8, (x - y) / 26, s), c = mul(hex('#c9693c'), n * (.96 + .08 * h2(x, y, s))); return w > 9 && h > 9 && (x === 2 || x === w - 3) && (y === 2 || y === h - 3) ? [...hex('#f0a878'), 0] : [...c, 0]; };
const winding = (x, y, w, h, s) => { const k = y % 4; return [...mul(hex(k === 3 ? '#5e2a14' : k === 0 ? '#f0a06a' : '#d0713e'), .85 + .3 * fbm(x / 7, y / 7, s)), 0]; };
const neon = (x, y, w, h, s) => { const k = clamp(vn(x / 6, y / 6, s) * 1.7 - .35), e = x === 0 || y === 0 || x === w - 1 || y === h - 1; return [...mix(mix(hex('#3df2ea'), hex('#86ff5a'), k), [255, 255, 255], e ? 0 : .45 * h2(x >> 1, y >> 1, s)), 1]; };
const crystal = (x, y, w, h, s) => { const q = h2(x >> 2, y >> 2, s), c = ['#38e0b0', '#7dff5a', '#b8ff7a', '#5af0e0', '#e4ffc0', '#4fd86a'][Math.floor(q * 6)]; return [...mix(hex(c), [255, 255, 255], (x % 4 === 0 || y % 4 === 0) ? .18 : 0), 1]; };
const green = (x, y, w, h, s) => { const q = vn(x / 5, y / 5, s), d = Math.hypot((x + .5) / w - .5, (y + .5) / h - .5); return [...mix(mix(hex('#c8ff6a'), hex('#4fc832'), clamp(q * 1.2)), hex('#1e6a22'), clamp(d * 1.5 - .35)), 1]; };
const barsG = (x, y, w, h, s) => (w > h ? x : y) % 4 < 2 ? [...hex('#a8ff7a'), 1] : [...hex('#1c3a24'), 0];
const screen = (x, y, w, h, s) => y % 3 === 1 && x > 1 && x < w - 2 && h2(x >> 1, y, s) > .35 ? [...hex('#a8ff9a'), 1] : [...hex('#14301e'), .5];
const board = (x, y, w, h, s) => { const e = x < 2 || y < 2 || x >= w - 2 || y >= h - 2; if (e) return [...hex('#4b525a'), 0]; const i = x >> 1, j = y >> 1; return h2(i, j, s) > .78 ? [...hex(['#ff4a3a', '#ffb03a', '#5aff7a', '#5ad8ff'][Math.floor(h2(i, j, s + 3) * 4)]), .9] : [...hex('#1a1c20'), 0]; };
const pane = (x, y, w, h, s) => { const e = x === 0 || y === 0 || x === w - 1 || y === h - 1, k = h2((x + y) >> 1, (x - y) >> 3, s), st = Math.abs((x + y) % 46 - 20) < 2 && k > .5; return e ? [200, 240, 240, 130] : st ? [235, 255, 255, 120] : [130, 220, 215, 30]; };

// ------------------------------------------------------------------ maillage
const rotP = (p, r) => { if (!r) return p; let [x, y, z] = p.map((v, i) => v - r.o[i]); const a = r.d * Math.PI / 180, c = Math.cos(a), s = Math.sin(a); [x, y, z] = r.a === 'x' ? [x, y * c - z * s, y * s + z * c] : r.a === 'y' ? [x * c + z * s, y, -x * s + z * c] : [x * c - y * s, x * s + y * c, z]; return [x + r.o[0], y + r.o[1], z + r.o[2]]; };
class Sheet { // toutes les faces des quatre structures, une seule fois chacune
  constructor() { this.f = new Map(); this.ids = new Map(); }
  get(mat, w, h, dir, seed) { if (!this.ids.has(mat)) this.ids.set(mat, this.ids.size); const L = dir === 'up' ? 'up' : dir === 'down' ? 'down' : 'side', k = [this.ids.get(mat), w, h, L, seed].join(); if (!this.f.has(k)) this.f.set(k, { mat, w, h, dir: L === 'side' ? 'north' : L, seed: seed * 31 + 5 }); return this.f.get(k); }
  pack(fill) {
    const list = [...this.f.values()].sort((a, b) => b.h - a.h || b.w - a.w); let W = 128;
    for (; ; W *= 2) { let x = 0, y = 0, row = 0, ok = true; for (const f of list) { if (f.w > W) { ok = false; break; } if (x + f.w > W) { x = 0; y += row; row = 0; } f.x = x; f.y = y; x += f.w; row = Math.max(row, f.h); } if (ok && y + row <= W) break; }
    this.W = W; let H = 128; while (H < Math.max(...list.map(f => f.y + f.h))) H *= 2; this.H = fill[3] ? H : W; this.im = new Img(W, this.H); for (let i = 0; i < W * this.H; i++) this.im.d.set(fill, i * 4);
    for (const f of list) if (fill[3]) face(this.im, null, f.x, f.y, f.w, f.h, f.mat, f.dir, f.seed); else for (let y = 0; y < f.h; y++) for (let x = 0; x < f.w; x++) this.im.set(f.x + x, f.y + y, f.mat(x, y, f.w, f.h, f.seed));
  }
}
const SOLID = new Sheet(), GLASS = new Sheet();
const DIRS = { north: [[1, 1, 0], [0, 1, 0], [0, 0, 0], [1, 0, 0]], south: [[0, 1, 1], [1, 1, 1], [1, 0, 1], [0, 0, 1]], west: [[0, 1, 0], [0, 1, 1], [0, 0, 1], [0, 0, 0]], east: [[1, 1, 1], [1, 1, 0], [1, 0, 0], [1, 0, 1]], up: [[0, 1, 0], [1, 1, 0], [1, 1, 1], [0, 1, 1]], down: [[0, 0, 1], [1, 0, 1], [1, 0, 0], [0, 0, 0]] };
const SIZE = { north: [0, 1], south: [0, 1], west: [2, 1], east: [2, 1], up: [0, 2], down: [0, 2] }, NORMAL = { north: [0, 0, -1], south: [0, 0, 1], west: [-1, 0, 0], east: [1, 0, 0], up: [0, 1, 0], down: [0, -1, 0] };

/** b(x, y, z, w, h, d, matiere, { rot: [axe, degres, pivot], faces: { up: matiere }, skip: 'up down', light, at: [case], soft }) */
class Model {
  constructor(id, half, far = half) { this.id = id; this.half = half; this.far = far; this.boxes = []; this.parts = {}; this.n = 0; this.R = []; }
  b(x, y, z, w, h, d, m, o = {}) { const r = []; if (o.rot) r.push({ a: o.rot[0], d: o.rot[1], o: o.rot[2] || [x + w / 2, y + h / 2, z + d / 2] }); (o.to || this.boxes).push({ p: [x, y, z], s: [w, h, d], m, r: [...r, ...this.R], n: this.n++, light: [neon, crystal, green, barsG, screen, pool, boil].includes(m) ? 15 : o.light || 0, glass: m === pane, ...o, rot: undefined, to: undefined }); return this; }
  /** centre en x et z */
  c(x, y, z, w, h, d, m, o) { return this.b(x - w / 2, y, z - d / 2, w, h, d, m, o); }
  /** repete f tourne de 0, 90, 180, 270 degres autour de l'axe vertical */
  four(f, step = 90, from = 0) { for (let a = from; a < 360 + from; a += step) { this.R.unshift({ a: 'y', d: a, o: [0, 0, 0] }); f(a); this.R.shift(); } return this; }
  turned(rot, f) { this.R.unshift({ a: rot[0], d: rot[1], o: rot[2] || [0, 0, 0] }); f(); this.R.shift(); return this; }
  part(name, f) { const old = this.boxes, r = this.R; this.boxes = []; this.R = []; f(); this.parts[name] = this.boxes; this.boxes = old; this.R = r; return this; }
  quads(list, cull) {
    const plain = list.filter(q => !q.r.some(r => r.d % 90)), out = [];
    const span = q => { const c = [[0, 0, 0], [1, 1, 1]].map(k => q.r.reduce((p, r) => rotP(p, r), k.map((v, i) => q.p[i] + v * q.s[i]))); return [0, 1, 2].map(i => [Math.min(c[0][i], c[1][i]), Math.max(c[0][i], c[1][i])]); };
    const S = new Map(plain.map(q => [q, span(q)]));
    for (const q of list) for (const d in DIRS) {
      if ((q.skip || '').includes(d)) continue;
      const v = DIRS[d].map(k => q.r.reduce((p, r) => rotP(p, r), k.map((e, i) => q.p[i] + e * q.s[i]))), nn = q.r.reduce((p, r) => rotP(p, { ...r, o: [0, 0, 0] }), NORMAL[d]);
      if (cull && S.has(q)) { // face collee contre une autre boite pleine de la meme case ou d'une case toujours presente
        const ax = [0, 1, 2].find(i => Math.abs(nn[i]) > .9), pos = nn[ax] > 0, me = S.get(q), at = me[ax][pos ? 1 : 0], o = [0, 1, 2].filter(i => i !== ax);
        if (plain.some(k => k !== q && k.glass === q.glass && !k.soft && this.cell(k).join() === this.cell(q).join() && (z => z[ax][0] < at + (pos ? .01 : -.01) + (pos ? 0 : 0) && z[ax][1] > at - .01 && (pos ? z[ax][1] > at + .2 : z[ax][0] < at - .2) && o.every(i => z[i][0] <= me[i][0] + .01 && z[i][1] >= me[i][1] - .01))(S.get(k)))) continue;
      }
      const mat = dull(q.faces?.[d] || q.m), [a, b] = SIZE[d], w = Math.max(1, Math.round(q.s[a] * PX)), h = Math.max(1, Math.round(q.s[b] * PX));
      out.push({ v, n: nn, f: (q.glass ? GLASS : SOLID).get(mat, w, h, d, q.same ? 0 : q.n % 3), light: q.light, glass: q.glass, q });
    }
    return out;
  }
  cell(q) { if (q.at) { const c = q.r.reduce((p, r) => rotP(p, r), q.at.map(v => v * 16)); return c.map(v => Math.round(v / 16)); } const c = q.r.reduce((p, r) => rotP(p, r), q.p.map((v, i) => v + q.s[i] / 2)); return c.map((v, i) => clamp(Math.floor((v + 8) / 16), -this.max[i], this.max[i])); }
}

// ================================================================== pieces communes
/** Tour en treillis, du bas y0 au sommet y1, centree en (0, z) ; bobine et pointe lumineuse. */
function tower(m, z, y0, y1, k = 1) {
  const w = 5 * k, h = y1 - y0;
  m.c(0, y0, z, 16, 5, 16, iron2, { faces: { up: iron } }).c(0, y0 + 5, z, 13, 5, 13, iron).c(0, y0 + 6, z, 13.6, 2.4, 6, M.vent, { soft: 1 }).c(0, y0 + 6, z, 6, 2.4, 13.6, M.vent, { soft: 1 }).c(0, y0 + 10, z, 14, 2, 14, dark);
  const a = y0 + 12, b = y1 - 14;
  for (const [x, q] of [[-1, -1], [1, -1], [-1, 1], [1, 1]]) m.c(x * w, a, z + q * w, 2, b - a, 2, lattice);
  for (let y = a, i = 0; y < b - 2; y += 9, i++) {
    const L = Math.min(9, b - y), ang = Math.atan2(L, w * 2) * 180 / Math.PI, len = Math.hypot(L, w * 2);
    for (const s of [-1, 1]) {
      m.b(-len / 2, y + L / 2 - .6, z + s * w - .6, len, 1.2, 1.2, lattice, { rot: ['z', i % 2 ? ang : -ang], soft: 1, same: 1 });
      m.b(s * w - .6, y + L / 2 - .6, z - len / 2, 1.2, 1.2, len, lattice, { rot: ['x', i % 2 ? ang : -ang], soft: 1, same: 1 });
      m.b(-w, y - .5, z + s * w - .7, w * 2, 1.4, 1.4, dark, { soft: 1, same: 1 }).b(s * w - .7, y - .5, z - w, 1.4, 1.4, w * 2, dark, { soft: 1, same: 1 });
    }
  }
  m.c(0, b, z, 14, 3, 14, iron).c(0, b + 3, z, 9, 2, 9, dark).c(0, b + 5, z, 5, 5, 5, winding).c(0, b + 6, z, 6.4, 1.2, 6.4, copper).c(0, b + 8.4, z, 6.4, 1.2, 6.4, copper).c(0, b + 10, z, 2, 4, 2, M.gun).c(0, b + 13, z, 3, 3, 3, neon);
}
/** Conduit entre la tour et le corps, le long de z, a la hauteur y. */
function conduit(m, z0, z1, y) { const L = z1 - z0; m.b(-3, y - 3, z0, 6, 6, L, dark).b(-1.2, y + 3, z0, 2.4, .8, L, neon, { soft: 1 }); for (let z = z0 + 2; z < z1 - 2; z += 6) m.b(-4, y - 4, z, 8, 8, 2, iron); }
const bolts = (m, x, y, z, s = 1.4) => m.b(x - s / 2, y - s / 2, z - s / 2, s, s, s, M.paint('#9a8f84', .1), { soft: 1, same: 1 });
/** Pan de tuyaux et boitiers colle sur une face nord, coin bas gauche (x, y), plan z. */
function greeble(m, x, y, z, w, h, seed) {
  const r = k => h2(seed, k, 9), P = 1.6;
  if (r(1) > .4) { const a = x + 2 + r(2) * (w * .3); m.b(a, y, z - P, 2, h, P, dark, { soft: 1 }).b(a - .6, y + h * .3, z - P - .5, 3.2, 1.4, P + .5, iron2, { soft: 1 }).b(a - .6, y + h * .75, z - P - .5, 3.2, 1.4, P + .5, iron2, { soft: 1 }); }
  const q = x + w * .45, v = y + h * .3; m.b(q, v, z - 1, w * .4, h * .42, 1, r(3) > .66 ? M.vent : r(3) > .33 ? board : iron2, { soft: 1 }); if (r(4) > .5) m.b(q + w * .1, v - 3, z - 1.2, w * .2, 1.6, 1.2, barsG, { soft: 1 });
}

// ================================================================== coeur d'energie, palier 1 : le cube blinde
function core1() {
  const m = new Model('energy_core1', 24); m.max = [3, 1, 3];
  // un panneau par face, chacun range dans une case de la coque : la case du centre est le controleur, qui ne dessine rien
  m.b(-22, 21, -22, 44, 1, 44, iron2, { at: [0, 1, 0], faces: { up: iron, down: dark } }).b(-22, -22, -22, 44, 1, 44, dark, { at: [0, -1, 0], faces: { up: iron2 } });
  for (const s of [-1, 1]) m.b(s > 0 ? 21 : -22, -21, -22, 1, 42, 44, iron2, { at: [s, 0, 0] });
  for (const s of [-1, 1]) { const z = s > 0 ? 21 : -22; m.b(-21, -21, z, 42, 11, 1, iron2, { at: [0, -1, s] }).b(-21, 10, z, 42, 11, 1, iron2, { at: [0, 1, s] }).b(-21, -10, z, 11, 20, 1, iron2, { at: [-1, 0, s] }).b(10, -10, z, 11, 20, 1, iron2, { at: [1, 0, s] }); }
  // coins et aretes
  for (const x of [-1, 1]) for (const z of [-1, 1]) for (const y of [-1, 1]) { m.c(x * 19, y > 0 ? 14 : -24, z * 19, 10, 10, 10, iron); for (const d of [-3, 3]) { bolts(m, x * 19 + d, y * 19 + 3, z * 24); bolts(m, x * 24, y * 19 - 3, z * 19 + d); if (y > 0) bolts(m, x * 19 + d, 24, z * 19 + d); } }
  m.four(() => { m.b(-14, 18, -24, 28, 6, 6, iron2, { faces: { up: iron } }).b(-14, -24, -24, 28, 6, 6, iron2).b(18, -14, -24, 6, 28, 6, iron2); for (const x of [-7, 7]) m.b(x - 3, 16.5, -24.4, 6, 8, 7, iron).b(x - 3, -24, -24.4, 6, 8, 7, iron); for (const y of [-6.5, 6.5]) m.b(17, y - 3, -24.4, 7.4, 6, 7, iron); });
  // hublot vert : devant et derriere
  m.four(() => {
    m.b(-10, -10, -18, 20, 20, 1, green, { at: [0, 0, -1] }).b(-8, -8, -20.5, 5, 6, 3, crystal, { soft: 1, at: [0, 0, -1] }).b(1, -4, -21, 6, 9, 3, crystal, { soft: 1, at: [0, 0, -1] }).b(-4, 1, -20, 4, 5, 2, crystal, { soft: 1, at: [0, 0, -1] });
    m.b(-12, 8, -24, 24, 4, 3, iron, { at: [0, 0, -1] }).b(-12, -12, -24, 24, 4, 3, iron, { at: [0, 0, -1] }).b(-12, -8, -24, 4, 16, 3, iron, { at: [0, 0, -1] }).b(8, -8, -24, 4, 16, 3, iron, { at: [0, 0, -1] }).b(-8, -8, -22.6, 16, 16, .4, pane, { at: [0, 0, -1] });
    for (const [x, y] of [[-10, 10], [10, 10], [-10, -10], [10, -10], [0, 10], [0, -10], [-10, 0], [10, 0]]) bolts(m, x, y, -24, 1.6);
    m.b(-18, -16, -23.6, 2, 26, 2, dark).b(-18, -17, -23.6, 9, 2, 2, dark).b(-19, -4, -24, 4, 2, 2.6, iron).b(12.8, 11, -23.4, 4, 5, 1.6, M.vent);
  }, 180);
  // cotes : tuyaux, vanne, armoire
  m.four(() => {
    m.b(-14, -18, -23.6, 2, 32, 2, dark).b(-14, 12, -23.6, 12, 2, 2, dark).b(-4, 2, -23.6, 2, 12, 2, dark).b(-15, 0, -24, 4, 2, 2.8, iron).b(-15, -10, -24, 4, 2, 2.8, iron);
    m.b(0, -6, -23.8, 11, 13, 2.4, M.paint('#7b8a80', .3)).b(1.5, 3, -24.2, 4, 2.4, .6, screen, { soft: 1 }).b(7.4, 2.6, -24.2, 2, 2, .6, M.glow('#ff5a3a'), { soft: 1, light: 15 }).b(4, -4, -24.2, 1.4, 4, .8, M.brass, { soft: 1 });
    m.b(5, -16, -23.6, 2, 10, 2, dark).b(5, -17, -23.6, 11, 2, 2, dark).b(2.6, -14.6, -24.6, 7, 7, 1.2, M.brass, { soft: 1 }).b(4.4, -12.8, -25, 3.4, 3.4, 1, M.gun, { soft: 1 }).b(10, 11, -23.6, 6, 4, 1.6, M.vent, { soft: 1 });
  }, 180, 90);
  // dessus
  m.c(0, 22, 0, 22, 1.4, 22, iron).c(0, 23, 0, 12, 1, 12, iron2, { rot: ['y', 45, [0, 0, 0]] }); for (const [x, z] of [[-9, -9], [9, -9], [-9, 9], [9, 9]]) bolts(m, x, 23.6, z, 1.8);
  m.b(-19, 22, -5, 7, 2, 2, dark).b(-19, 22, 1, 7, 2, 2, dark).b(12, 22, -3, 7, 2, 2, dark);
  // stabilisateurs : une borne sur un pied, reliee au cube
  m.four(() => { conduit(m, -41, -24, -18); m.c(0, -24, -48, 14, 4, 14, iron2).c(0, -20, -48, 8, 12, 8, iron).c(0, -19, -48, 8.6, 4, 5, M.vent, { soft: 1 }).c(0, -8, -48, 14, 14, 14, iron, { faces: { up: dark } }).c(0, -4, -48, 14.6, 5, 8, barsG, { soft: 1 }).c(0, -4, -48, 8, 5, 14.6, barsG, { soft: 1 }).c(0, 6, -48, 9, 2, 9, copper).c(0, 8, -48, 4, 8, 4, winding).c(0, 16, -48, 6, 2, 6, copper).c(0, 18, -48, 3, 4, 3, neon); });
  return m;
}

// ================================================================== palier 2 : le cube vitre, son anneau et son coeur
function core2() {
  const m = new Model('energy_core2', 40); m.max = [4, 2, 4];
  const H = 40;
  m.c(0, -40, 0, 72, 4, 72, dark, { faces: { up: tile } });
  for (const x of [-1, 1]) for (const z of [-1, 1]) for (const y of [-1, 1]) { // coins massifs
    m.c(x * 33, y > 0 ? 26 : -40, z * 33, 14, 14, 14, iron); m.c(x * 33, y > 0 ? 24 : -26, z * 33, 11, 2, 11, iron2);
    for (const d of [-4, 4]) for (const e of [-4, 4]) { bolts(m, x * 33 + d, y * 33 + e, z * 40); bolts(m, x * 40, y * 33 + e, z * 33 + d); if (y > 0) bolts(m, x * 33 + d, 40, z * 33 + e); }
  }
  m.four(() => {
    for (const y of [-1, 1]) { const o = y > 0 ? 31 : -39; m.b(-26, o, -39, 52, 8, 8, iron2, { faces: { up: iron } }).b(-26, o + 3, -39.5, 18, 2, .6, neon, { soft: 1 }).b(8, o + 3, -39.5, 18, 2, .6, neon, { soft: 1 }); m.b(-7, o - 1, -40, 14, 10, 10, iron).b(-4, o + 1.6, -40.5, 8, 4.8, .6, barsG, { soft: 1 }); if (y > 0) m.b(-26, 39, -36, 18, .6, 2, neon, { soft: 1 }).b(8, 39, -36, 18, .6, 2, neon, { soft: 1 }); }
    m.b(31, -24, -39, 8, 48, 8, iron2).b(34, -22, -39.5, 2, 16, .6, neon, { soft: 1 }).b(34, 6, -39.5, 2, 16, .6, neon, { soft: 1 }).b(39, -22, -36, .6, 16, 2, neon, { soft: 1 }).b(39, 6, -36, .6, 16, 2, neon, { soft: 1 }).b(29.8, -6, -40.2, 10.4, 12, 10, iron).b(33, -3, -40.7, 4, 6, .6, neon, { soft: 1 });
    m.b(-31, -31, -37, 62, 62, .8, pane, { at: [0, 0, -2] });
    // echarpes dans les angles
    for (const s of [-1, 1]) for (const y of [-1, 1]) m.b(s * 25 - 8, y * 25 - 1.6, -36, 16, 3.2, 3.2, iron2, { rot: ['z', s * y < 0 ? 45 : -45], soft: 1 });
    conduit(m, -56, -40, 0); tower(m, -64, -40, 38, .86);
  });
  m.c(0, 37.4, 0, 62, .8, 62, pane, { at: [0, 2, 0] });
  m.c(0, -36, 0, 20, 3, 20, iron2).c(0, -33, 0, 14, 2, 14, iron).c(0, -32, 0, 10, 1.6, 10, neon).c(0, 33, 0, 10, 4, 10, iron2).c(0, 31.8, 0, 6, 1.4, 6, neon);
  for (const [x, z] of [[-27, -27], [27, -27], [-27, 27], [27, 27]]) m.c(x, -36, z, 7, 10, 7, iron2).c(x, -26, z, 3, 3, 3, M.brass);
  m.part('core', () => { m.c(0, -11, 0, 22, 22, 22, crystal); }).part('core2', () => m.c(0, -9, 0, 18, 18, 18, crystal, { rot: ['y', 45, [0, 0, 0]] }));
  m.part('ring0', () => m.four(a => m.b(-5.2, -4, -28, 10.4, 8, 7, a / 22.5 % 2 ? iron : iron2).b(-3, -1, -28.5, 6, 2, .6, a / 22.5 % 4 ? M.vent : neon, { soft: 1 }), 22.5));
  return m;
}

// ================================================================== palier 3 : le temple, ses arches et ses quatre tours
function core3() {
  const m = new Model('energy_core3', 56); m.max = [5, 3, 5];
  // socle
  m.c(0, -56, 0, 112, 6, 112, iron2, { faces: { up: dark } }).c(0, -50, 0, 84, 3, 84, dark, { faces: { up: tile } }).c(0, -47, 0, 40, 2, 40, iron2, { faces: { up: tile } }).c(0, -45, 0, 26, 2, 26, iron).c(0, -43, 0, 18, 1.6, 18, neon);
  m.four(() => {
    // mur bas, porte et marches au milieu, machines de part et d'autre
    for (const s of [-1, 1]) {
      m.b(s > 0 ? 14 : -38, -50, -55, 24, 14, 12, iron2, { faces: { up: iron } }).b(s > 0 ? 12 : -40, -36, -56, 28, 3, 14, iron); greeble(m, s > 0 ? 15 : -37, -49, -55, 22, 12, s * 7 + 20);
      m.b(s > 0 ? 16 : -26, -33, -54, 10, 7, 10, iron).b(s > 0 ? 17.5 : -24.5, -31.6, -54.5, 7, 4, .8, M.vent, { soft: 1 }).b(s > 0 ? 28 : -36, -33, -53, 8, 5, 8, dark).b(s > 0 ? 29.5 : -34.5, -28, -51.5, 5, 1, 5, barsG, { soft: 1 });
      for (let i = 0; i < 3; i++) { const x = s * (18 + i * 6.4); m.b(x - 2, -48, -57.4, 4, 9, 2.6, M.paint('#8a8177', .2), { soft: 1 }).b(x - 2, -39.4, -56.6, 4, 2.4, 5, M.paint('#8a8177', .2), { soft: 1 }); }
      m.b(s * 12 - 2, -50, -56, 4, 20, 8, iron);
    }
    m.b(-10, -50, -52, 20, 3, 8, iron2).b(-10, -53, -56, 20, 3, 5, iron2).b(-10, -34, -55, 20, 4, 8, iron).b(-7, -33, -55.6, 14, 2.4, .8, screen, { soft: 1 }).b(-10, -47, -49, 20, 13, 1, M.grate, { soft: 1 }).b(-10, -47, -47.8, 20, 13, .6, green, { soft: 1 });
    // epaules en gradins de part et d'autre d'une grande ouverture, linteau fin au milieu
    for (const q of [-1, 1]) {
      const B = (x0, x1, y, z, h, d, c, o) => m.b(q > 0 ? x0 : -x1, y, z, x1 - x0, h, d, c, o);
      B(24, 42, 26, -54, 8, 11, iron2, { faces: { up: iron } }); B(21, 38, 34, -50, 5, 11, iron, { faces: { up: iron } }); B(18, 34, 39, -45, 5, 10, iron2, { faces: { up: iron } }); B(15, 29, 44, -40, 4, 10, iron, { faces: { up: iron2 } });
      B(26, 40, 29, -54.6, 2, .8, neon, { soft: 1 }); B(20.4, 21, 35, -48, 3, 7, neon, { soft: 1 }); B(27, 33, 21, -53, 5, 8, dark, {}); B(29, 31, 13, -50, 8, 2, M.gun, { soft: 1 }); B(28.4, 31.6, 11, -50.6, 2.4, 3.2, neon, { soft: 1 });
      m.b(q > 0 ? 2 : -26, 40, -49, 24, 4, 5, iron2, { rot: ['z', q * -12, [q * 26, 38, -46]] });
    }
    m.c(0, 41, -46.5, 11, 9, 8, iron).c(0, 43.4, -51, 7, 4, 1, barsG, { soft: 1 }).c(0, 37, -46.5, 4, 4, 4, M.gun, { soft: 1 }).c(0, 35, -46.5, 5, 2.4, 5, neon, { soft: 1 });
    conduit(m, -72, -56, 0); m.b(-6, -8, -60, 12, 16, 5, iron, { at: [0, 0, -4] }).b(-2, -56, -58, 4, 48, 3, dark, { at: [0, 0, -4] });
    tower(m, -80, -56, 50);
  });
  // piliers d'angle et arches en diagonale jusqu'au moyeu
  m.four(() => {
    m.c(0, -50, -66, 26, 20, 18, iron2, { faces: { up: iron } }).c(0, -30, -66, 22, 4, 16, iron).c(0, -44, -75.2, 14, 9, 1, M.vent, { soft: 1 }).c(0, -26, -66, 14, 50, 13, iron2).c(0, -24, -72.9, 3, 46, .8, neon, { soft: 1 }).c(0, -24, -59.2, 3, 46, .8, neon, { soft: 1 });
    for (const x of [-7.3, 7.3]) m.c(x, -20, -66, .8, 38, 2.4, neon, { soft: 1 });
    for (const y of [-14, 6]) m.c(0, y, -66, 17, 7, 16, iron).c(0, y + 1.6, -74.4, 8, 3.6, .8, neon, { soft: 1 }); m.c(0, -28, -57, 8, 6, 5, dark).c(0, -26, -54.4, 5, 3, .8, neon, { soft: 1 });
    // coude, puis poutre inclinee
    m.c(0, 22, -64, 17, 12, 17, iron).b(-7.5, 30, -66, 15, 11, 26, iron2, { rot: ['x', -28, [0, 34, -60]], faces: { up: iron } }).b(-1.5, 41, -65, 3, .8, 24, neon, { rot: ['x', -28, [0, 34, -60]], soft: 1 }).b(-8, 29.4, -48, 16, 12, 7, iron, { rot: ['x', -28, [0, 34, -60]] });
    m.b(-6.5, 43, -44, 13, 9, 34, iron2, { faces: { up: iron } }).b(-1.5, 52, -42, 3, .8, 30, neon, { soft: 1 }).b(-7.5, 42, -30, 15, 11, 6, iron).b(-7.5, 42, -44, 15, 11, 5, iron); m.b(-3, 36, -34, 6, 8, 5, dark, { rot: ['x', 30], soft: 1 }).b(-1.5, 40.5, -40, 3, 2.6, 24, neon, { soft: 1 });
  }, 90, 45);
  m.c(0, 41, 0, 24, 13, 24, iron).c(0, 54, 0, 16, 2, 16, iron2).c(0, 37, 0, 14, 4, 14, dark).c(0, 34.6, 0, 9, 2.6, 9, neon); for (const [x, z] of [[-9, -9], [9, -9], [-9, 9], [9, 9]]) bolts(m, x, 54.4, z, 2);
  m.part('core', () => m.c(0, -15, 0, 30, 30, 30, crystal)).part('core2', () => { m.c(0, -12, 0, 24, 24, 24, crystal, { rot: ['x', 45, [0, 0, 0]] }); });
  m.part('shards', () => { for (let i = 0; i < 8; i++) { const a = i * 45, y = (h2(i, 3, 1) - .5) * 26; m.turned(['y', a], () => m.b(-1.6, y, -26, 3.2, 3.2, 3.2, crystal, { rot: ['x', 45] })); } });
  const seg = (r, n, w, h, d) => m.four(a => m.b(-w / 2, -h / 2, -r - d / 2, w, h, d, Math.round(a * n / 360) % 2 ? iron : iron2).b(-w / 4, -h / 6, -r - d / 2 - .5, w / 2, h / 3, .6, Math.round(a * n / 360) % 3 ? dark : neon, { soft: 1 }), 360 / n);
  m.part('ring0', () => seg(32, 18, 10.4, 7, 6)); m.part('ring1', () => seg(26, 14, 9.6, 5, 5)); m.part('ring2', () => seg(38, 22, 8, 5, 4));
  return m;
}

// ================================================================== reacteur a fusion : tokamak carre a pans coupes
function fusion() {
  const m = new Model('fusion_controller', 56); m.max = [3, 1, 3];
  const MACH = [gun, M.vent, board, gun, M.hazard, gun, steel];
  // socle : une machine par case du pourtour
  for (let x = -3; x <= 3; x++) for (let z = -3; z <= 3; z++) {
    const at = [x, -1, z], d = Math.max(Math.abs(x), Math.abs(z)), corner = Math.abs(x) === 3 && Math.abs(z) === 3, k = h2(x, z, 4);
    if (d < 3) { m.b(x * 16 - 8, -24, z * 16 - 8, 16, 14, 16, dark, { at, faces: { up: gun } }).b(x * 16 - 7, -10, z * 16 - 7, 14, 1.4, 14, d === 2 ? M.grate : gun, { at }); continue; }
    m.b(x * 16 - 8, -24, z * 16 - 8, 16, 14, 16, k > .7 ? iron2 : gun, { at }).b(x * 16 - 8, -10, z * 16 - 8, 16, 2, 16, dark, { at, faces: { up: gun } });
    const sides = [[x === -3, 90], [z === 3, 180], [x === 3, 270], [z === -3, 0]]; // le decor regarde dehors
    for (const [on, a] of sides) if (on) { const t = [[x, z], [-z, x], [-x, -z], [z, -x]][a / 90], s = Math.floor(h2(x * 3 + a, z, 8) * MACH.length), X = t[0] * 16, q = MACH[s]; m.turned(['y', a], () => {
      const o = { soft: 1, at: [t[0], -1, -3] };
      m.b(X - 5.5, -21, -57, 11, 9, 1.4, corner ? iron : dark, o); if (q === M.hazard) m.b(X - 7, -20, -57.6, 14, 5, .8, q, o).b(X - 3, -14, -57.6, 6, 2, .8, screen, o); else m.b(X - 4, -20, -57.8, 8, 7, 1, q, o); if (s === 3) m.b(X - 2.4, -18.4, -58.4, 4.8, 4, .8, M.gun, o); if (s === 6) m.b(X - 2, -18, -58.6, 4, 4, 1, M.glow(k > .5 ? '#ff4a3a' : '#5ad8ff'), { ...o, light: 15 });
    }); }
    if (corner) m.c(x * 16, -8, z * 16, 12, 4, 12, iron, { at }).c(x * 16, -4, z * 16, 7, 3, 7, dark, { at }).c(x * 16, -1, z * 16, 3, 4, 3, M.brass, { at }).c(x * 16, 3, z * 16, 2, 2, 2, M.glow('#ffb03a'), { at, light: 15, soft: 1 });
  }
  // vitres et montants de l'etage du plasma ; toit alterne acier, cuivre, grilles
  m.four(() => {
    for (let i = -2; i <= 2; i++) {
      const o = { at: [i, 0, -3] }, X = i * 16;
      m.b(X - 8, -8, -55, 16, 16, .8, pane, o).b(X - 8.5, -8, -55.6, 1.4, 16, 1.4, M.paint('#9fb8bc', 0), { ...o, soft: 1, same: 1 }).b(X - 8, 6.4, -55.6, 16, 1.6, 2, gun, { ...o, soft: 1 }).b(X - 8, -8, -55.6, 16, 1.4, 2, gun, { ...o, soft: 1 });
      const u = { at: [i, 1, -3] }, mat = i % 2 ? (Math.abs(i) === 1 ? steel : copper) : i ? steel : gun;
      m.b(X - 8, 8, -55, 16, 11, 15, mat, u).b(X - 7, 19, -52, 14, 2.4, 12, i === 0 ? copper : steel, u); if (i === 0) m.b(X - 5, 11, -56.4, 10, 5, 1.6, dark, u).b(X - 4, 12, -57, 3, 3, .8, M.glow('#ff7a3a'), { ...u, light: 15, soft: 1 }).b(X + 1, 12, -57, 3, 3, .8, board, { ...u, soft: 1 });
      if (Math.abs(i) === 1) m.b(X - 5, 21, -50, 10, 1, 8, M.grate, { ...u, soft: 1 });
    }
    // anneau superieur, au-dessus du plasma
    for (let i = -2; i < 2; i++) { const u = { at: [i, 1, -2] }, X = i * 16; m.b(X - 8, 8, -40, 16, 14, 16, (i + 2) % 2 ? copper : steel, u).b(X - 6.5, 22, -38.5, 13, 1.6, 13, i === 0 ? M.vent : (i + 2) % 2 ? steel : gun, u); m.b(X - 8, -8, -40, 16, 1, 16, dark, { at: [i, 0, -2], faces: { up: gun } }); }
    // paroi interieure du canal et puits central
    for (let i = -1; i <= 1; i++) m.b(i * 16 - 8, -8, -24, 16, 16, 3, i ? steel : gun, { at: [i, 0, -1] }).b(i * 16 - 6, -5, -24.8, 12, 10, 1, M.grate, { at: [i, 0, -1], soft: 1 }).b(i * 16 - 8, 8, -24, 16, 5, 4, i ? iron2 : gun, { at: [i, 1, -1] });
    for (let i = -1; i <= 0; i++) m.b(i * 16 - 8, -8, -21, 16, 9, 13, dark, { at: [i, 0, -1], faces: { up: M.grate } });
    // bobines de cuivre : deux par cote, du socle au puits, en marches
    for (const s of [-1, 1]) {
      const X = s * 20, W = 9, q = (y, z, h, d, c, w = W) => m.b(X - w / 2, y, z, w, h, d, c, { at: [s, Math.max(-1, Math.min(1, Math.round((y + h / 2) / 16))), Math.max(-3, Math.round((z + d / 2) / 16))] });
      q(-24, -58, 12, 5, iron2, 11); q(-12, -58.4, 7, 5, copper, 10); q(-5, -58, 6, 5, winding); q(1, -58.4, 6, 5, gun, 10); q(7, -58, 7, 6, winding); q(14, -57.4, 6, 7, copper, 10);
      for (let i = 0; i < 7; i++) q(17 + Math.min(i, 3) * 1.6 - Math.max(0, i - 4) * 1.6, -54 + i * 5, 4.2, 5.6, i % 2 ? winding : copper, i % 2 ? W : 10);
      q(8, -20, 14, 4, winding); q(2, -20.4, 7, 4.6, copper, 10);
    }
    // tuyaux du puits
    m.b(-1.5, 2, -20, 3, 3, 14, M.gun, { at: [0, 0, -1], soft: 1 }).b(-2.4, 1, -13, 4.8, 5, 3, copper, { at: [0, 0, -1], soft: 1 });
  });
  // colonne centrale
  m.c(0, -8, 0, 18, 6, 18, iron2, { at: [0, 0, 0] }).c(0, -2, 0, 12, 18, 12, winding, { at: [0, 0, 0] }).c(0, 2, 0, 14, 3, 14, gun, { at: [0, 0, 0] }).c(0, 11, 0, 14, 3, 14, gun, { at: [0, 1, 0] }).c(0, 14, 0, 16, 8, 16, copper, { at: [0, 1, 0] }).c(0, 22, 0, 9, 1.4, 9, dark, { at: [0, 1, 0] }).c(0, 22.6, 0, 5, 1.2, 5, M.glow('#ff9a5a'), { at: [0, 1, 0], soft: 1, light: 15 });
  for (const [x, z] of [[-1, -1], [1, -1], [-1, 1], [1, 1]]) m.c(x * 7, -2, z * 7, 2.4, 20, 2.4, M.gun, { at: [0, 0, 0], soft: 1 });
  return m;
}

// ================================================================== reacteur a fission (2026-12-28, d'apres le bloc d'origine : generateurs de vapeur, cuve a dome, barres rouges, pupitre)
const FONT = { ...{"0":"111101101101111","1":"010110010010111","2":"110001010100111","3":"110001010001110","4":"101101111001001","5":"111100110001110","6":"011100111101111","7":"111001010010010","8":"111101111101111","9":"111101111001110","A":"010101111101101","B":"110101110101110","C":"011100100100011","D":"110101101101110","E":"111100110100111","F":"111100110100100","G":"011100101101011","H":"101101111101101","I":"111010010010111","J":"001001001101010","K":"101101110101101","L":"100100100100111","M":"101111111101101","N":"110101101101101","O":"010101101101010","P":"110101110100100","Q":"010101101110011","R":"110101110101101","S":"011100010001110","T":"111010010010010","U":"101101101101111","V":"101101101101010","W":"101101111111101","X":"101101010101101","Y":"101101010010010","Z":"111001010100111"," ":"000000000000000","-":"000000111000000","a":"000011101101011","u":"000101101101011","o":"000010101101010"}, R: '110101110101101', E: '111100110100111', A: '010101111101101', C: '011100100100011', T: '111010010010010', O: '010101101101010', S: '011100010001110', G: '011100101101011', B: '110101110101110', M: '101111111101101', P: '110101110100100', Z: '111001010100111', '-': '000000111000000', 1: '010110010010111', 2: '110001010100111', H: '101101111101101', I: '111010010010111', L: '100100100100111' };
/** Plaque gravee : texte clair sur fond sombre, centre. */
const label = (txt, fg = '#d8d4c0', bg = '#15181c') => (x, y, w, h) => { const L = txt.length * 4 - 1, k = Math.max(1, Math.floor(Math.min((w - 2) / L, (h - 2) / 5))), i = Math.floor((x - Math.floor((w - L * k) / 2)) / k), j = Math.floor((y - Math.floor((h - 5 * k) / 2)) / k), c = txt[Math.floor(i / 4)]; return i >= 0 && j >= 0 && j < 5 && i < L && i % 4 < 3 && FONT[c][j * 3 + i % 4] === '1' ? [...hex(fg), 0] : [...hex(x === 0 || y === 0 || x === w - 1 || y === h - 1 ? '#4b525a' : bg), 0]; };
const plate = txt => ({ soft: 1, faces: { north: Object.assign((...a) => { const c = label(txt)(...a), L = c[0] + c[1] + c[2]; return L > 330 ? [214, 206, 182, 0] : [20, 21, 24, 0]; }, { raw: true }) } });
const drum = M.paint('#b4b8b6', .34), drum2 = M.paint('#8f9799', .34), navy = M.paint('#3a4250', .46), slate = M.paint('#566070', .4), blue = M.paint('#2f62ae', .24), red = M.paint('#b5281e', .16), rod = M.paint('#c4c8c6', .12), rusty = M.paint('#a85a22', .5), base = M.paint('#6d6e6a', .3);
const tubes = (x, y, w, h, s) => { const k = x % 4, n = .75 + .4 * fbm(x / 4, y / 9, s); return k === 0 ? [...hex('#cfd6cf'), 0] : k === 3 ? [...hex('#10201a'), 0] : [...mul(hex('#2f8a60'), n), .35]; };
/** Eau du coeur : colonnes claires et bulles ; bleu Tcherenkov, ou rouge quand il surchauffe. */
const glowing = (a, c, d, spark) => (x, y, w, h, s) => { const n = clamp(vn(x / 5, y / 16, s) * 1.5 - .2), b = h2(x >> 1, y >> 1, s) > .93, e = Math.abs(y / h - .5) * 2; return [...(b ? hex(spark) : mix(mix(hex(a), hex(c), n), hex(d), clamp(e * e * .5))), 1]; };
const pool = glowing('#1f7fe0', '#9be8ff', '#0f3f9a', '#f2fdff'), boil = glowing('#e8480f', '#ffd35a', '#8a1a08', '#fff6d0');
const graph = c => (x, y, w, h, s) => { if (x === 0 || y === 0 || x === w - 1 || y === h - 1) return [...hex('#59626c'), 0]; const v = Math.round(h * (.5 + .28 * Math.sin(x * .7 + s) * Math.cos(x * .23))); return y === v ? [...hex(c), 1] : [...hex((x % 4 === 0 || y % 4 === 0) ? '#0f2a20' : '#081410'), .4]; };
const leds = (x, y, w, h, s) => { const i = x >> 2; return x % 4 < 2 && y > 0 && y < h - 1 ? [...hex(['#ff4a3a', '#ffb03a', '#4fe06a', '#4f9cff'][Math.floor(h2(i, 1, s) * 4)]), 1] : [...hex('#15181c'), 0]; };
/** Cylindre a pans : trois boites croisees, hauteurs un rien differentes pour que leurs dessus ne se battent pas. */
const cyl = (m, x, y, z, r, h, mat, o = {}) => m.c(x, y, z, r * 2, h, r * .8, mat, o).c(x, y + .02, z, r * .8, h - .04, r * 2, mat, o).c(x, y + .04, z, r * 1.5, h - .08, r * 1.5, mat, o);

function fission() {
  const m = new Model('fission_reactor', 40); m.max = [2, 2, 2];
  const CZ = 3; // axe de la cuve
  // socle : beton, bande de securite, caillebotis ; une dalle par case, pour que chacune prenne sa lumiere
  for (let x = -2; x <= 2; x++) for (let z = -2; z <= 2; z++) { const at = [x, -2, z], edge = Math.abs(x) === 2 || Math.abs(z) === 2; m.b(x * 16 - 8, -40, z * 16 - 8, 16, 5, 16, base, { at }); m.b(x * 16 - (x === -2 ? 6 : 8), -35, z * 16 - (z === -2 ? 6 : 8), 16 - (Math.abs(x) === 2 ? 2 : 0), 1, 16 - (Math.abs(z) === 2 ? 2 : 0), base, { at, faces: { up: edge ? M.hazard : M.grate } }); }
  // cuve
  cyl(m, 0, -34, CZ, 17, 9, navy); cyl(m, 0, -25, CZ, 18.4, 2.4, slate);
  for (let i = 0; i < 10; i++) m.turned(['y', i * 36 + 18, [0, 0, CZ]], () => m.b(-1.1, -22.6, CZ - 17, 2.2, 19.2, 3, i % 5 ? navy : slate).b(-.9, -24.6, CZ - 18.8, 1.8, 1.8, 1.8, drum2, { soft: 1, same: 1 }).b(-.9, -1.2, CZ - 19.6, 1.8, 1.8, 1.8, drum2, { soft: 1, same: 1 }));
  cyl(m, 0, -3.4, CZ, 18.8, 5, navy); cyl(m, 0, 1.6, CZ, 17, 6, slate); cyl(m, 0, 7.6, CZ, 18, 2.4, navy);
  cyl(m, 0, 10, CZ, 15.4, 4, slate); cyl(m, 0, 14, CZ, 12.4, 3.4, navy); cyl(m, 0, 17.4, CZ, 8.8, 2.6, slate); m.c(0, 20, CZ, 13, 1.2, 13, navy);
  for (let i = 0; i < 12; i++) m.turned(['y', i * 30 + 15, [0, 0, CZ]], () => m.b(-1, 10, CZ - 17.4, 2, 1.8, 2, drum2, { soft: 1, same: 1 }));
  for (const a of [45, 135, 225, 315]) m.turned(['y', a, [0, 0, CZ]], () => m.b(-1.6, -3.6, CZ - 21, 3.2, 11, 3.4, red).b(-1, 12, CZ - 15.4, 2, 5, 2, drum2, { soft: 1 }));
  // cage et guides des barres
  for (const [x, z] of [[-1, -1], [1, -1], [-1, 1], [1, 1], [0, 0]]) m.c(x * 5.4, 21.2, CZ + z * 5.4, 3.6, 2.4, 3.6, slate);
  // generateurs de vapeur
  for (const s of [-1, 1]) {
    const x = s * 28, z = 14, n = s > 0 ? 'SG-A' : 'SG-B';
    cyl(m, x, -34, z, 9.6, 3, navy); cyl(m, x, -31, z, 7.6, 17, drum2); cyl(m, x, -20, z, 8.6, 1.6, slate); cyl(m, x, -14, z, 9.4, 3, drum2); cyl(m, x, -11, z, 11, 28, drum); cyl(m, x, 17, z, 11.5, 1.8, slate); cyl(m, x, 18.8, z, 9.4, 3, drum); cyl(m, x, 21.8, z, 6.4, 2.6, drum2);
    cyl(m, x, -3, z, 11.4, 1.2, slate); cyl(m, x, 24.4, z, 3.6, 9, slate); m.c(x, 32, z, 9, 7, 9, slate).c(x, 27, z, 9.4, 1.6, 9.4, navy);
    m.b(x - 4.6, 11, z - 11.6, 9.2, 4, .8, M.gun, plate(n)).turned(['y', 180], () => m.b(-x - 4.6, 11, -z - 11.6, 9.2, 4, .8, M.gun, plate(n))).turned(['y', s > 0 ? -90 : 90], () => m.b(s * z - 4.6, 11, -39.6, 9.2, 4, .8, M.gun, plate(n)));
    // collecteur de vapeur, du generateur au milieu
    m.b(s > 0 ? 4.5 : -23.5, 33, z - 2.6, 19, 5, 5.2, slate).b(s > 0 ? 11 : -14, 32.2, z - 3.4, 3, 6.6, 6.8, navy);
    // boucle primaire : tuyaux entre la cuve et le generateur, pompe bleue derriere
    m.b(s > 0 ? 14 : -22, -30, z - 9, 8, 5, 5, drum2).b(s > 0 ? 16.6 : -18.6, -31, z - 10, 2, 7, 7, navy).b(s > 0 ? 14 : -22, -6, z - 7, 8, 5, 5, drum2);
    m.c(s * 15, -34, 31, 13, 3, 13, navy); cyl(m, s * 15, -31, 31, 5.6, 9, blue); cyl(m, s * 15, -22, 31, 6.4, 2, slate); cyl(m, s * 15, -20, 31, 4.4, 6, blue); m.b(s > 0 ? 20 : -30, -29, 28.5, 10, 4, 4, drum2).c(s * 28, -30, 28.5, 5, 6, 8, slate);
    // deminiseurs verts, devant
    m.c(s * 29, -34, -20, 14, 5, 14, blue); cyl(m, s * 29, -29, -20, 6.2, 2, navy); cyl(m, s * 29, -27, -20, 5.6, 20, tubes); cyl(m, s * 29, -7, -20, 6.4, 3, navy); m.c(s * 29, -4, -20, 5, 2, 5, slate); for (const q of [-1, 1]) m.c(s * 29 + q * 6, -34, -26, 2, 7, 2, slate, { soft: 1 });
    m.b(s * 29 - 1.5, -2, -21.5, 3, 5, 3, drum2).b(s * 29 - 1.5, 3, -21.5, 3, 3, 26, drum2).b(s * 29 - 2.4, 2, -8, 4.8, 5, 2, navy);
    // armoires electriques et chemin de cables sur les cotes
    m.b(s > 0 ? 34 : -38, -34, -8, 4, 17, 13, navy).turned(['y', s > 0 ? -90 : 90], () => m.b(s > 0 ? -7 : -4, -31, -38.6, 5, 11, .8, M.vent, { soft: 1 }).b(s > 0 ? -1 : 2, -24, -38.6, 5, 4, .8, graph('#5aff9a'), { soft: 1, light: 9 }).b(s > 0 ? -1 : 2, -29, -38.6, 5, 3, .8, leds, { soft: 1, light: 9 }));
  }
  m.b(-4.6, 32, 14 - 3.6, 9.2, 7, 7.2, navy);
  // pressuriseur, derriere
  cyl(m, 0, -34, 32, 7, 3, navy); cyl(m, 0, -31, 32, 5.8, 36, drum); cyl(m, 0, -14, 32, 6.3, 1.6, slate); cyl(m, 0, 5, 32, 6.4, 2, slate); cyl(m, 0, 7, 32, 4.8, 3, rusty); m.c(0, 10, 32, 5, 4, 5, rusty).c(0, 14, 32, 2, 4, 2, M.brass); m.turned(['y', 180], () => m.b(-4, -8, -38.6, 8, 4, .8, M.gun, plate('PZR'))); m.b(-1.5, -22, 19, 3, 3, 9, drum2);
  // pupitre : il couvre la case du controleur, qui dessine la sienne aussi
  for (let i = -1; i <= 1; i++) { const X = i * 16, at = [i, -2, -2], w = i ? 14 : 16, x = i < 0 ? -22 : X - 8; m.b(x, -34, -37, w, 13, 11, navy, { at }).b(x, -21, -34, w, 3, 8, slate, { at }).b(x + (i ? 1 : 0), -21.8, -37.6, w - (i ? 2 : 0), 1, 1, slate, { at, soft: 1 });
    m.b(X + (i < 0 ? -4.6 : i > 0 ? -6.4 : -5.5), -29, -37.7, 11, 6, .8, i ? graph(i < 0 ? '#5ad8ff' : '#5aff9a') : graph('#ffb03a'), { at, soft: 1, light: 13 }).b(X + (i < 0 ? -4.6 : i > 0 ? -6.4 : -5.5), -32, -37.7, 11, 2, .8, leds, { at, soft: 1, light: 13 }); }
  m.b(-7.6, -22.4, -38, 15.2, 4, 1.2, M.gun, { ...plate('REACTOR'), at: [0, -2, -2] }).b(-2.5, -18, -32.5, 5, 1, 5, M.hazard, { at: [0, -2, -2], soft: 1 }).b(-1.5, -17, -31.5, 3, 2, 3, red, { at: [0, -2, -2], soft: 1 });
  for (const s of [-1, 1]) m.b(s * 13 - 4, -18, -32, 8, .8, 4, leds, { at: [s, -2, -2], soft: 1, light: 13 });
  // rambarde, a l'arriere et sur les cotes
  m.four(a => { for (const x of [-37, -13, 13, 37]) if (a || Math.abs(x) > 30) m.b(x - .7, -34, -38.4, 1.4, 11, 1.4, M.brass, { soft: 1, same: 1 }); if (a) m.b(-37, -23.6, -38.2, 74, 1.2, 1.2, M.brass, { soft: 1 }).b(-37, -28.6, -38.1, 74, .9, .9, M.brass, { soft: 1 }); });
  // pieces mobiles : l'eau du coeur, les barres, les moulinets des pompes
  m.part('core', () => cyl(m, 0, -22.4, 0, 14.6, 19, pool)).part('boil', () => cyl(m, 0, -22.4, 0, 14.6, 19, boil));
  m.part('rods', () => { for (const [x, z] of [[-1, -1], [1, -1], [-1, 1], [1, 1], [0, 0]]) m.c(x * 5.4, 6, z * 5.4, 2, 25, 2, rod).c(x * 5.4, 30.5, z * 5.4, 3.4, 1, 3.4, slate).c(x * 5.4, 31.5, z * 5.4, 4, 5.4, 4, red); });
  m.part('fan', () => m.four(() => m.b(-4, 0, -.9, 8, 1, 1.8, M.steel, { rot: ['x', 20] }), 90).c(0, -.4, 0, 2.2, 2, 2.2, M.brass));
  return m;
}

// ================================================================== pylones : seulement l'anneau qui tourne autour de la pointe ; le corps est un modele de bloc (energie.js)
function pylon(id, up) {
  const m = new Model(id, 8); m.max = [0, 1, 0];
  m.part('ring0', () => m.four(a => m.b(-1.5, -.8, -7, 3, 1.6, 1.4, a / 45 % 2 ? copper : iron).b(-.6, -.3, -7.4, 1.2, .6, .5, neon, { soft: 1 }), 45));
  m.part('core', () => m.c(0, -1.6, 0, 3.2, 3.2, 3.2, up ? green : crystal, { rot: ['x', 45] }));
  return m;
}

// ================================================================== les quatre usines (2026-12-29, demande de Frivolus : « plus de blocs fonctionnels en plusieurs parties, comme les reacteurs »)
// Regles de construction : UraniumMultiblocks.Kind ; animation : UraniumStructures.Client.Draw. Le controleur et les ports restent de vrais blocs, visibles a leur place.
const cream = M.paint('#c9b98a', .3), orange = M.paint('#c8641e', .3), olive = M.paint('#5d6446', .34), white = M.paint('#d5d8d6', .2), teal = M.paint('#2f7f86', .3), soot = M.paint('#2b2a2a', .3), violet = M.paint('#5a4a8a', .24);
const oil = glowing('#7a3a08', '#ffb347', '#3a1a04', '#ffe9b0'), beamy = glowing('#3a5cff', '#c8e4ff', '#5a2ad8', '#ffffff'), hotm = glowing('#ff7a1a', '#ffe08a', '#a82a08', '#fff6d0');
const heap = (...cs) => (x, y, w, h, s) => { const q = h2(x >> 1, y >> 1, s), c = hex(cs[Math.floor(q * cs.length)]); return [...mul(c, .75 + .5 * h2(x, y, s + 4)), 0]; };
const mesh = (x, y, w, h, s) => { const k = (x + y) % 6 < 2 || (x - y + 600) % 6 < 2; return [...hex(k ? '#a7adb2' : '#23262a'), 0]; };
const belt = (x, y, w, h, s) => [...mul(hex('#26272a'), (x % 8 < 1 ? 1.7 : 1) * (.85 + .3 * h2(x, y, s))), 0];
/** Cylindres couches, le long de z ou de x. */
const cylZ = (m, x, y, z, r, len, mat, o = {}) => m.b(x - r, y - r * .4, z, r * 2, r * .8, len, mat, o).b(x - r * .4, y - r, z + .02, r * .8, r * 2, len - .04, mat, o).b(x - r * .75, y - r * .75, z + .04, r * 1.5, r * 1.5, len - .08, mat, o);
const cylX = (m, x, y, z, r, len, mat, o = {}) => m.b(x, y - r * .4, z - r, len, r * .8, r * 2, mat, o).b(x + .02, y - r, z - r * .4, len - .04, r * 2, r * .8, mat, o).b(x + .04, y - r * .75, z - r * .75, len - .08, r * 1.5, r * 1.5, mat, o);
/** Dalle, une case a la fois. */
const slab = (m, X, Z, y, h, mat, up, edge, at) => { for (let x = -X; x <= X; x++) for (let z = -Z; z <= Z; z++) { if (at && !at(x, z)) continue; const e = Math.abs(x) === X || Math.abs(z) === Z; m.b(x * 16 - 8, y, z * 16 - 8, 16, h, 16, mat, { faces: { up: e ? edge : up } }); } };
/** Rambarde de (x0) a (x1) le long de x, au plan z. */
const rail = (m, x0, x1, y, z) => { for (let x = x0; x <= x1 + .1; x += (x1 - x0) / Math.max(1, Math.round((x1 - x0) / 12))) m.b(x - .6, y, z - .6, 1.2, 9, 1.2, M.brass, { soft: 1, same: 1 }); m.b(x0, y + 8.4, z - .6, x1 - x0, 1.1, 1.1, M.brass, { soft: 1 }).b(x0, y + 4.4, z - .4, x1 - x0, .8, .8, M.brass, { soft: 1 }); };
/** Regard d'un tuyau : de l'eau derriere des barreaux. */
const glassy = (x, y, w, h, s) => (w > h ? x : y) % 8 < 2 ? [...hex('#8a949c'), 0] : pool(x, y, w, h, s);
const lampPost = (m, x, y, z, c) => m.b(x - .7, y, z - .7, 1.4, 5, 1.4, M.gun, { soft: 1 }).b(x - 1.5, y + 5, z - 1.5, 3, 2.6, 3, M.glow(c), { soft: 1, light: 15 });

// ------------------------------------------------------------------ usine a minerais, 5 x 3 x 7 : tremie et rouleaux a l'arriere, tambour laveur au milieu, bacs tries devant
function orePlant() {
  const m = new Model('ore_plant_controller', 56); m.max = [2, 3, 3];
  slab(m, 2, 3, -24, 5, base, M.grate, M.hazard);
  // broyeur : corps, tremie evasee, chemin d'acces
  m.b(-22, -19, 20, 44, 22, 32, orange, { faces: { up: dark } }).b(-24, -19, 24, 2, 14, 24, iron2).b(22, -19, 24, 2, 14, 24, iron2);
  for (const s of [-1, 1]) { m.b(s > 0 ? 18 : -24, 3, 18, 6, 9, 36, iron); m.b(s * 24 - 3, 11, 19, 6, 22, 34, orange, { rot: ['z', s * -22, [s * 21, 11, 36]] }).b(s * 32.6 - 2.4, 30.6, 17, 4.8, 3, 38, iron); for (let z = 24; z < 52; z += 9) m.b(s * 27.6 - 1, 10, z, 2, 20, 2, iron2, { rot: ['z', s * -22, [s * 24, 11, 36]], soft: 1 }); }
  for (const [z, k] of [[18, 1], [51, -1]]) m.b(-18, 3, z, 36, 9, 3, iron).b(-28, 11, z, 56, 20, 3, orange, { rot: ['x', k * 10, [0, 11, z + 1]] }).b(-34, 30.6, z - k * 3.4, 68, 3, 4, iron);
  m.b(-20, 21, 23, 40, 4, 26, heap('#8a7f74', '#6e675f', '#a8764a', '#5f8a5a', '#9a9aa2'), { soft: 1 }).b(-13, 24.6, 28, 25, 3.4, 16, heap('#8a7f74', '#a8764a', '#7d7468', '#c79a5a'), { soft: 1 }).b(-5, 27.6, 32, 11, 3, 9, heap('#8a7f74', '#a8764a'), { soft: 1 });
  m.turned(['y', 180], () => { greeble(m, -20, -17, -52, 18, 17, 5); greeble(m, 2, -17, -52, 18, 17, 9); m.b(-9, 14, -54.6, 18, 7, 1, M.gun, plate('ORE')).b(-20, 4, -54.4, 40, 3, .8, M.hazard, { soft: 1 }); });
  for (const s of [-1, 1]) m.turned(['y', s > 0 ? -90 : 90], () => { const Z = s * 36; m.b(Z - 9, -14, -26, 18, 12, 2, M.vent, { soft: 1 }).c(Z, -11, -27, 6, 6, 4, blue, { soft: 1 }).c(Z, -9.5, -29.4, 3, 3, 1, M.brass, { soft: 1 }); });
  // moteur et courroie du broyeur, cheminee a poussiere
  for (const s of [-1, 1]) { m.c(s * 33, -19, 44, 13, 3, 14, iron2); cylZ(m, s * 33, -9, 38, 6, 13, s > 0 ? blue : teal); m.b(s * 33 - 6.4, -9.8, 36.6, 12.8, 1.6, 1.4, M.brass, { soft: 1 }).b(s * 33 - 2, -11, 51, 4, 4, 3, M.gun); }
  cyl(m, 34, -19, 24, 5, 3, navy); cyl(m, 34, -16, 24, 3.6, 58, drum2); cyl(m, 34, 10, 24, 4.2, 2, slate); cyl(m, 34, 40, 24, 4.4, 3, soot); m.b(23, 6, 22, 9, 4, 4, drum2);
  // laveur : berceau, bacs d'eau, douche ; le tambour tourne (piece mobile)
  m.b(-20, -19, -16, 40, 6, 34, navy, { faces: { up: M.gun } }).b(-17, -13.4, -14, 34, 1.2, 30, pool, { soft: 1 });
  for (const z of [-15, 13]) { m.b(-20, -13, z, 6, 14, 4, iron).b(14, -13, z, 6, 14, 4, iron).b(-20, -1, z + .4, 4, 9, 3.2, iron2).b(16, -1, z + .4, 4, 9, 3.2, iron2); for (const s of [-1, 1]) cylZ(m, s * 11.6, -8, z - .4, 2.6, 4.8, M.brass, { soft: 1 }); }
  for (const s of [-1, 1]) m.b(s * 20 - 1, 5, -15, 2, 14, 2, iron2).b(s * 20 - 1, 5, 14, 2, 14, 2, iron2).b(s * 20 - 1.2, 18, -16, 2.4, 2.4, 33, iron);
  m.b(-20, 18, -2, 40, 2.4, 2.4, iron); cylZ(m, 0, 21.4, -16, 2.2, 34, blue); for (let z = -12; z < 16; z += 6) m.c(0, 17.6, z, 2.4, 2.4, 2.4, M.brass, { soft: 1 }).c(0, 15.8, z, 1, 2, 1, pool, { soft: 1 });
  m.b(-1.8, 19.6, 16, 3.6, 3.6, 5, blue);
  // cuve d'eau et pompe, cote gauche ; armoire electrique cote droit
  cyl(m, -32, -19, 2, 7, 2, navy); cyl(m, -32, -17, 2, 6.4, 24, tubes); cyl(m, -32, 7, 2, 7, 2.4, navy); cyl(m, -32, 9.4, 2, 4.6, 2, slate); m.b(-32, 11, .5, 3, 9.6, 3, blue).b(-32, 19.6, .5, 32, 3, 3, blue);
  m.b(26, -19, -10, 12, 26, 22, navy, { faces: { up: iron2 } }).turned(['y', -90], () => m.b(-9, -14, -38.6, 9, 17, .8, M.vent, { soft: 1 }).b(1, -3, -38.6, 9, 6, .8, graph('#5aff9a'), { soft: 1, light: 9 }).b(1, -8, -38.6, 9, 3, .8, leds, { soft: 1, light: 9 }).b(1, -14, -38.6, 9, 4, .8, M.gun, plate('CO-2')));
  lampPost(m, 32, 7, -4, '#ffb03a');
  // trieur : tapis incline et six bacs de couleurs, devant
  m.b(-9, -13, -34, 18, 3, 20, iron2, { faces: { up: belt }, rot: ['x', 14, [0, -12, -18]] }).b(-10.4, -14, -34, 1.6, 6, 20, M.hazard, { rot: ['x', 14, [0, -12, -18]] }).b(8.8, -14, -34, 1.6, 6, 20, M.hazard, { rot: ['x', 14, [0, -12, -18]] });
  const ores = [['#d8d8dc', '#b8b8c0', '#8f8f99'], ['#e8c23a', '#ffe07a', '#b8901e'], ['#d0713e', '#f0a06a', '#8a4422'], ['#5f6a7a', '#7d8a9c', '#454d59'], ['#5ad83a', '#a8ff6a', '#2f7a1e'], ['#5ae8d8', '#c8fff4', '#2a8a90']];
  for (const s of [-1, 1]) for (let i = 0; i < 3; i++) { const x = s * 27, z = -48 + i * 13; if (z > -20) continue;
    m.b(x - 12, -19, z - 6, 24, 9, 1.4, iron).b(x - 12, -19, z + 4.6, 24, 9, 1.4, iron).b(x - 12, -19, z - 4.6, 1.4, 9, 9.2, iron).b(x + 10.6, -19, z - 4.6, 1.4, 9, 9.2, iron).b(x - 10.6, -18, z - 4.6, 21.2, 6.4, 9.2, heap(...ores[(s > 0 ? 3 : 0) + i])).b(x - 6, -12, z - 2.6, 12, 2.2, 5, heap(...ores[(s > 0 ? 3 : 0) + i]), { soft: 1 }); }
  for (const s of [-1, 1]) { m.b(s > 0 ? 13 : -39, -19, -20.6, 26, 11, 4, iron2).b(s > 0 ? 8 : -20, -9, -40, 12, 1.4, 12, iron2, { faces: { up: belt }, rot: ['z', s * -10] }); rail(m, s > 0 ? 15 : -38, s > 0 ? 38 : -15, -8, -18.6); }
  // cadre autour du controleur
  for (const s of [-1, 1]) m.b(s * 10 - 2, -19, -56, 4, 28, 6, iron).b(s * 10 - 1, -10, -56.6, 2, 12, .6, neon, { soft: 1 }); m.b(-12, 8, -56, 24, 5, 6, iron).b(-7, 9, -56.8, 14, 3.4, .8, M.gun, plate('ORE'));
  // pieces mobiles : rouleaux du broyeur, tambour laveur, cailloux sur le tapis
  m.part('roller', () => { cylX(m, -17, 0, 0, 5.4, 34, M.steel); for (let i = 0; i < 6; i++) for (let j = 0; j < 4; j++) m.turned(['x', j * 90 + (i % 2) * 45], () => m.b(-15 + i * 5.4, 4.4, -1.4, 3, 3.4, 2.8, M.gun)); });
  m.part('trommel', () => { for (let a = 0; a < 360; a += 45) m.turned(['z', a], () => { m.b(-3.6, 9, -14, 7.2, 1.6, 28, a % 90 ? mesh : drum2); for (const z of [-15, -1, 12.6]) m.b(-4.8, 10.2, z, 9.6, 1.8, 2.6, z === -1 ? M.hazard : iron); }); m.b(-1, -10, -13, 2, 20, 1.4, iron2).b(-10, -1, -13, 20, 2, 1.4, iron2); });
  m.part('rock', () => m.c(0, 0, 0, 4.4, 3.6, 4, heap('#8a7f74', '#a8764a', '#6e675f'), { rot: ['y', 20] })).part('nugget', () => m.c(0, 0, 0, 3.4, 2.6, 3.4, heap('#e8c23a', '#ffe07a', '#d8d8dc'), { rot: ['y', 30] }));
  return m;
}

// ------------------------------------------------------------------ raffinerie, 5 x 7 x 5 : grande colonne a plateaux, colonne legere, torchere, cuves et tuyaux
function refinery() {
  const m = new Model('refinery_controller', 72); m.max = [2, 5, 2];
  const cut = (x, z) => Math.abs(x) + Math.abs(z) < 4;
  slab(m, 2, 2, -56, 5, M.concrete || base, tile, M.hazard, cut);
  // colonne principale
  const X = 5, Z = 7; cyl(m, X, -51, Z, 19, 4, navy); cyl(m, X, -47, Z, 16, 97, drum); for (const y of [-34, -14, 6, 26, 44]) cyl(m, X, y, Z, 17, 2.2, slate); cyl(m, X, 50, Z, 13, 5, drum2); cyl(m, X, 55, Z, 8, 4, slate); cyl(m, X, 59, Z, 3, 9, drum2);
  for (const [y, n] of [[-26, 0], [-6, 1], [14, 2], [34, 3]]) { // hublots : l'huile qui bout a chaque plateau
    for (const a of [0, 90, 180, 270]) m.turned(['y', a, [X, 0, Z]], () => m.b(X - 5, y, Z - 17.4, 10, 7, 1.6, oil, { soft: 1 }).b(X - 6.4, y - 1.4, Z - 17.8, 12.8, 1.6, 2, iron, { soft: 1 }).b(X - 6.4, y + 6.8, Z - 17.8, 12.8, 1.6, 2, iron, { soft: 1 }).b(X - 6.4, y, Z - 17.8, 1.6, 7, 2, iron, { soft: 1 }).b(X + 4.8, y, Z - 17.8, 1.6, 7, 2, iron, { soft: 1 }));
  }
  // passerelles en acier
  for (const y of [0, 40]) { m.b(X - 25, y, Z - 25, 50, 1.6, 9, iron2, { faces: { up: M.grate } }).b(X - 25, y, Z + 16, 50, 1.6, 9, iron2, { faces: { up: M.grate } }).b(X - 25, y, Z - 16, 9, 1.6, 32, iron2, { faces: { up: M.grate } }).b(X + 16, y, Z - 16, 9, 1.6, 32, iron2, { faces: { up: M.grate } });
    for (const a of [0, 90, 180, 270]) m.turned(['y', a, [X, 0, Z]], () => rail(m, X - 24, X + 24, y + 1.6, Z - 24)); }
  for (const s of [-1, 1]) m.b(X + s * 3 - .5, -50, Z - 25.4, 1, 99, 1, M.brass, { soft: 1 }); for (let y = -48; y < 46; y += 4) m.b(X - 3, y, Z - 25.2, 6, .8, .8, M.brass, { soft: 1, same: 1 });
  // colonne legere (naphta) a gauche, au fond
  const x2 = -28, z2 = 20; cyl(m, x2, -51, z2, 9.4, 3, navy); cyl(m, x2, -48, z2, 7.4, 74, cream); for (const y of [-30, -10, 10]) cyl(m, x2, y, z2, 8.2, 1.8, orange); cyl(m, x2, 26, z2, 5.4, 4, orange); m.b(x2 - 1.6, 30, z2 - 1.6, 3.2, 8, 3.2, drum2).b(x2 - 1.6, 37, z2 - 1.6, 22, 3.2, 3.2, drum2);
  m.b(x2 + 7, -36, z2 - 2, 14, 4, 4, orange).b(x2 + 7, -4, z2 - 2, 14, 4, 4, blue).b(x2 + 7, 18, z2 - 2, 14, 4, 4, M.brass);
  // torchere, au fond a droite
  m.c(32, -51, 34, 9, 4, 9, navy); cyl(m, 32, -47, 34, 2.4, 108, drum2); cyl(m, 32, 58, 34, 3.6, 4, soot); for (let y = -30; y < 56; y += 20) m.b(24, y, 33, 8, 1.4, 1.4, iron2, { soft: 1 }).c(32, y - 1, 34, 6, 1.6, 6, M.hazard, { soft: 1 });
  // cuves couchees, devant, de part et d'autre du controleur
  for (const s of [-1, 1]) { const c = s > 0 ? olive : white; for (const z of [-34, -18]) m.b(s * 24 - 8, -51, z, 16, 5, 4, iron2); cylZ(m, s * 24, -38, -39, 9.6, 30, c); cylZ(m, s * 24, -38, -40, 8, 32, M.steel); for (const z of [-33, -17]) cylZ(m, s * 24, -38, z, 10, 1.6, M.hazard, { soft: 1 });
    m.b(s * 24 - 7, -35, -40.6, 14, 6, 1, M.gun, plate(s > 0 ? 'GAS' : 'PE')).b(s * 24 - 2, -28.6, -26, 4, 4, 4, M.brass).b(s * 24 - 1.4, -25, -25.4, 2.8, 10, 2.8, drum2).b(s > 0 ? 14 : -26, -16, -25.4, 12, 2.8, 2.8, drum2).b(s > 0 ? 12.6 : -15.4, -16, -25.4, 2.8, 2.8, 12, drum2); m.c(s * 24, -26.4, -18, 5.4, 1, 5.4, red, { soft: 1 }).c(s * 24, -28.6, -18, 1.4, 3, 1.4, M.gun, { soft: 1 }); }
  // echangeur a ailettes et ses deux ventilateurs, a droite
  m.b(22, -51, -4, 18, 20, 30, slate, { faces: { up: M.grate } }).b(23, -31, -3, 16, 2, 28, navy, { faces: { up: M.grate } }).turned(['y', -90], () => m.b(-3, -48, -40.8, 28, 14, 1, M.vent, { soft: 1 }).b(4, -33, -40.8, 14, 4, 1, M.gun, plate('PE-2')));
  // presse a plastique : plaques blanches empilees, a gauche
  m.b(-40, -51, -6, 17, 12, 18, navy).b(-39, -39, -4, 15, 9, 14, orange).b(-38, -30, -1, 4, 6, 4, M.steel).b(-29, -30, -1, 4, 6, 4, M.steel).b(-39, -24, -3, 15, 3, 9, iron);
  for (let i = 0; i < 5; i++) m.b(-38 + (i % 2) * 1.4, -51 + i * 1.8, -15, 13, 1.6, 8, white, { soft: 1 });
  m.turned(['y', 90], () => m.b(-8, -47, -40.8, 7, 5, .9, screen, { soft: 1 }).b(-8, -40, -40.8, 7, 3, .9, leds, { soft: 1, light: 9 }));
  // cadre du controleur
  for (const s of [-1, 1]) m.b(s * 10 - 2, -51, -40, 4, 26, 5, iron).b(s * 10 - 1, -46, -40.6, 2, 14, .6, M.glow('#ffb347'), { soft: 1, light: 15 }); m.b(-12, -25, -40, 24, 5, 5, iron).b(-9, -24, -40.8, 18, 3.4, .8, M.gun, plate('TAR'));
  lampPost(m, X, 68, Z, '#ff4a3a');
  m.part('fan', () => m.four(() => m.b(-5.6, 0, -1, 11.2, .9, 2, M.steel, { rot: ['x', 18] }), 60).c(0, -.5, 0, 2.6, 2, 2.6, M.brass)).part('press', () => m.b(-7, 0, -4, 14, 3, 8, M.steel).b(-1.6, 3, -1.6, 3.2, 7, 3.2, M.gun)).part('pump', () => m.b(-1, -1, -9, 2, 2, 18, orange).b(-2, -3, 7, 4, 6, 4, M.gun).b(-1.4, -8, -9, 2.8, 8, 1.6, M.steel));
  m.c(-10, -51, 34, 8, 16, 7, slate).c(-10, -36, 34, 3, 3, 9, M.brass); // le pied du balancier
  return m;
}

// ------------------------------------------------------------------ accelerateur de particules, 9 x 3 x 9 : l'anneau d'aimants, et le detecteur au milieu
function accelerator() {
  const m = new Model('accelerator_controller', 76); m.max = [4, 2, 4];
  const R0 = 50, N = 32;
  slab(m, 4, 4, -24, 5, M.paint('#4d525a', .3), M.grate, tile, (x, z) => Math.abs(x) + Math.abs(z) < 8);
  // l'anneau : un aimant sur deux est bleu (dipole), l'autre rouge ; le tube brille entre eux
  m.four(a => { const i = Math.round(a * N / 360), big = i % 2 === 0, c = i % 4 === 0 ? blue : i % 4 === 2 ? navy : red;
    m.b(-3.4, -19, -R0 - 5, 6.8, 8, 10, iron2);
    if (big) { m.b(-5, -11, -R0 - 8.4, 10, 20, 16.8, c, { faces: { up: slate } }).b(-5.4, -6, -R0 - 9, 10.8, 3, 18, steel).b(-5.4, 3, -R0 - 9, 10.8, 3, 18, steel).b(-3, 9, -R0 - 5, 6, 2, 10, copper).b(-3, -1.8, -R0 - 9.4, 6, 3.4, .8, i % 8 ? leds : screen, { soft: 1, light: 10 }); if (i % 4 === 0) m.b(-1.2, 11, -R0 - 1.2, 2.4, 3, 2.4, M.brass, { soft: 1 }); }
    else m.b(-5.4, -4.6, -R0 - 4.6, 10.8, 9.2, 9.2, drum2).b(-2.6, -6, -R0 - 6, 5.2, 12, 12, c).b(-5.6, -1.4, -R0 - 5, 11.2, 2.8, .8, beamy, { soft: 1 }).b(-5.6, -1.4, -R0 + 4.2, 11.2, 2.8, .8, beamy, { soft: 1 }).b(-5.6, 4.2, -R0 - 1.4, 11.2, .8, 2.8, beamy, { soft: 1 });
  }, 360 / N);
  // tuyau de cryogenie au-dessus, sur l'exterieur
  m.four(a => m.b(-5.8, 13.4, -R0 - 7, 11.6, 2.4, 2.4, white, { soft: 1 }).b(-5.8, 13.4, -R0 + 5, 11.6, 2.4, 2.4, teal, { soft: 1 }), 360 / N);
  // detecteur : un tonneau couche a huit pans, ouvert sur le coeur
  cyl(m, 0, -19, 0, 24, 4, navy); for (const s of [-1, 1]) m.b(s * 17 - 4, -15, -14, 8, 9, 28, iron2);
  for (let a = 0; a < 360; a += 45) { if (a === 180) continue; m.turned(['z', a, [0, 6, 0]], () => { m.b(-10.4, 25 - 6, -21, 20.8, 6, 7, violet).b(-9.4, 23 - 5, -13.4, 18.8, 5, 5.4, steel).b(-9.4, 23 - 5, 8, 18.8, 5, 5.4, steel).b(-10.4, 25 - 6, 14, 20.8, 6, 7, violet).b(-4, 23.4, -20, 8, 1.6, 5, M.glow('#b06cff'), { soft: 1, light: 15 }).b(-4, 23.4, 15, 8, 1.6, 5, M.glow('#b06cff'), { soft: 1, light: 15 }).b(-2, 17.4, -8, 4, 3, 16, copper); }); }
  // le faisceau entre et sort du detecteur
  for (const s of [-1, 1]) { cylZ(m, 0, 6, s > 0 ? 22 : -42, 3.4, 20, drum2); m.b(-1.4, 9, s > 0 ? 22 : -42, 2.8, .8, 20, beamy, { soft: 1 }).b(-5, 0, s > 0 ? 30 : -36, 10, 12, 5, blue).b(-3, -19, s > 0 ? 31 : -35, 6, 19, 3, iron2); }
  // baies de calcul et condensateurs entre l'anneau et le detecteur
  for (const [x, z] of [[-1, -1], [1, -1], [-1, 1], [1, 1]]) { const px = x * 25, pz = z * 25; m.c(px, -19, pz, 12, 22, 12, soot, { faces: { up: M.vent } }).c(px, -16, pz, 12.6, 15, 8, leds, { soft: 1, light: 9 }).c(px, -16, pz, 8, 15, 12.6, screen, { soft: 1 }); lampPost(m, px, 3, pz, z < 0 ? '#5ad8ff' : '#ff5a9a'); }
  // cadre du controleur
  for (const s of [-1, 1]) m.b(s * 10 - 2, -19, -72, 4, 28, 6, steel).b(s * 10 - 1, -12, -72.6, 2, 18, .6, beamy, { soft: 1 }); m.b(-12, 8, -72, 24, 5, 6, steel).b(-9, 9, -72.8, 18, 3.4, .8, M.gun, plate('BEAM'));
  for (const s of [-1, 1]) { m.b(s > 0 ? 14 : -34, -19, -71, 20, 15, 8, navy, { faces: { up: slate } }).b(s > 0 ? 16 : -32, -13, -71.8, 16, 7, .8, graph(s > 0 ? '#c77dff' : '#5ad8ff'), { soft: 1, light: 13 }).b(s > 0 ? 16 : -32, -17, -71.8, 16, 2, .8, leds, { soft: 1, light: 10 }); }
  m.part('core', () => { m.c(0, -5, 0, 10, 10, 10, beamy).c(0, -4, 0, 8, 8, 8, M.glow('#ffffff'), { rot: ['x', 45, [0, 0, 0]], light: 15 }); }).part('ring0', () => m.four(a => m.b(-3.4, -1.4, -13, 6.8, 2.8, 2, a / 45 % 2 ? copper : M.gun).b(-1.4, -.6, -13.5, 2.8, 1.2, .6, beamy, { soft: 1 }), 45)).part('bunch', () => m.c(0, -1, 0, 3, 2, 2, M.glow('#ffffff'), { light: 15 }));
  return m;
}

// ------------------------------------------------------------------ usine d'armes, 7 x 3 x 5 : une chaine de montage, trois bras, une presse a douilles et ses caisses
function arms() {
  const m = new Model('arms_factory_controller', 60); m.max = [3, 2, 2];
  slab(m, 3, 2, -24, 5, base, tile, M.hazard);
  // ossature : montants, verriere, toit ouvert au-dessus de la chaine
  for (const s of [-1, 1]) for (const x of [-54, -28, 28, 54]) m.b(x - 2.4, -19, s * 36 - 2.4, 4.8, 44, 4.8, olive).b(x - 3.4, 8, s * 36 - 3.4, 6.8, 3, 6.8, iron, { soft: 1 });
  for (const s of [-1, 1]) { m.b(-57, 25, s * 36 - 3, 114, 5, 6, iron, { faces: { up: M.hazard } }).b(-57, 30, s * 30 - 1, 114, 2, 12, olive); for (const x of [-54, -28, 0, 28, 54]) m.b(x - 1.6, 26, -33, 3.2, 3.2, 66, iron2); m.b(s * 54 - 2, -19, -33, 4, 12, 66, olive, { faces: { up: iron } }).b(s * 54 - .4, -7, -33, .8, 32, 66, pane); }
  m.b(-25, -7, 35.6, 50, 32, .8, pane).b(-25, -19, 33, 50, 12, 6, olive, { faces: { up: iron } });
  for (const s of [-1, 1]) m.b(s > 0 ? 30 : -52, -7, 35.6, 22, 32, .8, pane).b(s > 0 ? 30 : -52, -19, 33, 22, 12, 6, olive, { faces: { up: iron } }).b(s > 0 ? 30 : -52, -19, -39, 22, 12, 6, olive, { faces: { up: iron } }).b(s > 0 ? 30 : -52, -7, -36.4, 22, 32, .8, pane);
  for (const s of [-1, 1]) m.b(s > 0 ? 12 : -26, -19, -39, 14, 12, 6, olive, { faces: { up: iron } }).b(s > 0 ? 12 : -26, -7, -36.4, 14, 32, .8, pane);
  // enseignes et lampes suspendues
  for (const s of [-1, 1]) m.turned(['y', s > 0 ? 0 : 180], () => m.b(-20, 31, -40, 40, 11, 3, M.gun, { faces: { north: label('ARMS', '#ffb347') } }).b(-22, 30, -39.4, 2, 13, 2, iron).b(20, 30, -39.4, 2, 13, 2, iron));
  for (const x of [-41, 0, 41]) m.b(x - .5, 17, -.5, 1, 10, 1, M.gun, { soft: 1 }).c(x, 14, 0, 12, 3, 5, soot, { soft: 1 }).c(x, 13.2, 0, 10, .9, 3.4, M.glow('#fff2c8'), { soft: 1, light: 15 });
  // la chaine : un tapis d'un bout a l'autre
  m.b(-52, -19, -7, 104, 8, 14, iron2).b(-52, -11, -6, 104, 1.4, 12, soot, { faces: { up: belt } }).b(-52, -11, -7.6, 104, 2.6, 1.6, M.hazard).b(-52, -11, 6, 104, 2.6, 1.6, M.hazard); for (let x = -46; x <= 46; x += 13) m.b(x - 1.6, -17, -7.6, 3.2, 3.2, .8, M.brass, { soft: 1 }).b(x - 1.6, -17, 6.8, 3.2, 3.2, .8, M.brass, { soft: 1 });
  // presses aux deux bouts : le metal chaud entre a gauche, l'arme sort a droite
  m.b(-54, -19, 9, 22, 34, 16, orange, { faces: { up: iron2 } }).b(-50, 15, 12, 14, 7, 10, iron).b(-52, -10, 8, 18, 9, 1.4, hotm, { soft: 1 }).b(-54, 1, 8, 22, 3, 1.4, M.hazard, { soft: 1 }).b(-48, 6, 8.2, 10, 6, 1, screen, { soft: 1 });
  m.b(32, -19, 9, 22, 30, 16, navy, { faces: { up: iron2 } }).b(34, -4, 8, 18, 10, 1.2, board, { soft: 1 }).b(34, -9, 8, 18, 3, 1.2, leds, { soft: 1, light: 9 }).b(36, 11, 12, 14, 4, 10, M.vent);
  // socles des bras, ratelier d'armes au fond
  for (const x of [-32, 0, 32]) m.c(x, -19, 17, 13, 4, 13, iron2).c(x, -15, 17, 9, 3, 9, M.hazard);
  m.b(-24, -7, 30, 48, 26, 3, iron2); const gunAt = (x, y, z, k) => m.b(x, y, z, 15 * k, 1.4, 1.4, M.gun, { soft: 1 }).b(x + 9 * k, y - 1.4, z - .2, 7, 3, 1.8, soot, { soft: 1 }).b(x + 14.4 * k, y - 3, z, 5, 3.4, 1.4, M.paint('#8a5a30', .3), { soft: 1 }).b(x + 10 * k, y - 5.6, z, 1.8, 4.4, 1.4, M.steel, { soft: 1 });
  for (let j = 0; j < 3; j++) for (const x of [-23, 2]) gunAt(x, 14 - j * 8, 28.4, 1);
  // caisses de munitions, devant
  for (const s of [-1, 1]) for (const [x, y, z] of [[20, -19, -24], [36, -19, -24], [28, -10, -24]]) m.b(s * x - 7, y, z - 5, 14, 9, 10, olive).b(s * x - 7.4, y + 6.4, z - 5.4, 14.8, 1.2, 10.8, M.gun, { soft: 1 }).b(s * x - 6, y + 1.4, z - 5.6, 12, 4.4, .8, M.gun, plate('AMMO'));
  for (const s of [-1, 1]) for (let i = 0; i < 4; i++) m.b(s * 48 + i * 2.6 - 4, -19, -25, 2, 9, 2, M.brass, { soft: 1 }).b(s * 48 + i * 2.6 - 3.6, -10, -24.6, 1.2, 3, 1.2, copper, { soft: 1 });
  // cadre du controleur
  for (const s of [-1, 1]) m.b(s * 10 - 2, -19, -40, 4, 28, 6, iron).b(s * 10 - 1, -12, -40.6, 2, 18, .6, M.glow('#ff8a2a'), { soft: 1, light: 15 }); m.b(-12, 8, -40, 24, 5, 6, iron).b(-7, 9, -40.8, 14, 3.4, .8, M.gun, plate('ARMS'));
  // pieces mobiles : le bras en trois morceaux (pied, bras, avant-bras), la presse, ce qui passe sur le tapis
  m.part('foot', () => m.c(0, 0, 0, 8, 6, 8, orange).b(-3.4, 6, -2.4, 1.8, 6, 4.8, orange).b(1.6, 6, -2.4, 1.8, 6, 4.8, orange).c(0, 8.4, 0, 9, 2.4, 2.4, M.gun));
  m.part('arm', () => m.b(-1.8, -1.6, -1.6, 3.6, 17, 3.6, orange).b(-2.4, 13, -2.4, 4.8, 4.4, 4.8, M.gun).b(-2.2, 2, -2.4, 4.4, 3, .8, M.hazard, { soft: 1 }));
  m.part('hand', () => m.b(-1.4, -1.4, -14, 2.8, 2.8, 14, orange).b(-2, -2, -16, 4, 4, 3, M.gun).b(-2.6, -3.6, -18, 1.2, 3, 3, M.steel).b(1.4, -3.6, -18, 1.2, 3, 3, M.steel).c(0, -3, -16.5, 1.2, 2, 1.2, M.glow('#8ad8ff'), { light: 15 }));
  m.part('rifle', () => m.b(-9, 0, -.8, 13, 1.6, 1.6, M.gun).b(-2, -1.4, -1, 7, 3.2, 2, soot).b(4.6, -2.6, -.8, 6, 3.6, 1.6, M.paint('#8a5a30', .3)).b(-1, -4.6, -.8, 2, 4, 1.6, M.steel)).part('blank', () => m.b(-6, 0, -1.4, 12, 2.4, 2.8, hotm)).part('shells', () => { for (let i = 0; i < 3; i++) m.b(i * 3 - 4, 0, -1, 2, 5, 2, M.brass).b(i * 3 - 3.6, 5, -.6, 1.2, 2, 1.2, copper); });
  return m;
}

// ------------------------------------------------------------------ 2026-12-29 au soir : porte du Wasteland, eolienne, panneau solaire
/** La porte : 7 de large, 8 de haut, un anneau dans un cadre de plomb. Centre du modele : le milieu, deux blocs au-dessus du pupitre. Passage : x -40..40, y -24..56. */
function gate() {
  const m = new Model('wasteland_gate', 56); m.max = [5, 5, 2];
  const lead = M.paint('#5a616c', .32), lead2 = M.paint('#434954', .36), acid = M.glow('#a8ff3a'), acid2 = M.glow('#e6ff8a'), GL = { soft: 1, light: 15 }, Y = 16;
  // seuil, marches devant et derriere (la case du pupitre reste au pupitre)
  m.b(-60, -56, -11, 120, 16, 22, lead2, { faces: { up: lead } }); for (const s of [-1, 1]) m.b(s > 0 ? 8 : -56, -40, -8, 48, 15, 16, lead).b(s > 0 ? 8 : -56, -25, -8.4, 48, 1, 16.8, M.hazard);
  for (const s of [-1, 1]) m.turned(['y', s > 0 ? 0 : 180], () => m.b(-40, -40, -24, 80, 8, 16, lead2, { faces: { up: M.grate } }).b(-40, -32.6, -24.4, 80, .8, 1, acid, GL).b(-34, -40, -40, 68, 3, 16, lead2, { faces: { up: M.grate } }));
  // cadre carre
  for (const s of [-1, 1]) { m.b(s > 0 ? 42 : -56, -40, -8, 14, 98, 16, lead).b(s > 0 ? 40 : -58, -40, -10, 18, 7, 20, iron2).b(s > 0 ? 40 : -58, 46, -10, 18, 7, 20, iron2);
    for (const z of [-1, 1]) for (const y of [-24, -4, 16, 36]) m.b(s * 49 - 4, y, z * 8.4 - .8, 8, 12, 1.6, y === 16 ? M.vent : lead2, { soft: 1 }); }
  m.b(-56, 58, -8, 112, 14, 16, lead).b(-58, 70, -10, 116, 3, 20, iron2);
  // l'anneau : 24 segments ; un sur trois porte une bobine de cuivre
  for (let i = 0; i < 24; i++) m.turned(['z', i * 15, [0, Y, 0]], () => { m.b(-6.2, Y + 40, -7, 12.4, 6, 14, i % 3 ? iron : copper, { same: 1 }).b(-6, Y + 39.2, -5, 12, 1, 10, dark, { same: 1, soft: 1 }); if (i % 3 === 0) m.b(-4, Y + 41, -9.4, 8, 5, 18.8, winding, { soft: 1, same: 1 }); else for (const z of [-1, 1]) m.b(-3, Y + 42, z * 7.3 - .4, 6, 2, .8, acid, { ...GL, same: 1 }); });
  // goussets dans les quatre coins, entre l'anneau et le cadre
  for (const sx of [-1, 1]) for (const sy of [-1, 1]) { m.b(sx > 0 ? 28 : -42, sy > 0 ? 44 : -24, -6, 14, 14, 12, lead2).b(sx > 0 ? 34 : -42, sy > 0 ? 36 : -10, -6, 8, 8, 12, lead2).c(sx * 36, sy > 0 ? 50 : -20, 0, 6, 6, 15, M.brass, { soft: 1 }); }
  // fronton : le trefle dans un disque, et deux gyrophares
  const tre = (x, y, w, h, s) => { const u = x - w / 2 + .5, v = y - h / 2 + .5, r = Math.hypot(u, v), a = (Math.atan2(v, u) * 180 / Math.PI + 450) % 120; return r > w / 2 - 1 ? [...hex('#22252a'), 0] : r < w * .09 || r > w * .15 && r < w * .42 && a > 30 && a < 90 ? [...hex('#1a1c20'), 0] : [...hex('#ffc42e'), .85]; };
  m.b(-13, 64, -11.4, 26, 26, 22.8, lead2).b(-11, 66, -12, 22, 22, 24, dark, { faces: { north: tre, south: tre } }); for (const s of [-1, 1]) { m.b(s * 26 - 6, 73, -5, 12, 4, 10, iron).c(s * 26, 77, 0, 6, 6, 6, M.glow('#ff8a2a'), GL).c(s * 26, 83, 0, 7, 1, 7, dark, { soft: 1 }); }
  // contreforts et tuyaux sur les cotes
  for (const s of [-1, 1]) { m.b(s > 0 ? 56 : -72, -56, -7, 16, 40, 14, iron2, { faces: { up: M.hazard } }).b(s > 0 ? 56 : -66, -16, -5, 10, 26, 10, iron2).b(s > 0 ? 56 : -61, 10, -3, 5, 30, 6, dark); for (const z of [-1, 1]) m.b(s * 64 - 1.4, -16, z * 9 - 1.4, 2.8, 70, 2.8, copper, { soft: 1 }).b(s > 0 ? 56 : -65.4, 52, z * 9 - 1.4, 9.4, 2.8, 2.8, copper, { soft: 1 }); m.b(s * 64 - 5, -44, -7.8, 10, 14, .8, screen, GL).b(s * 64 - 5, -44, 7, 10, 14, .8, screen, GL); }
  // pieces mobiles : l'anneau denté qui tourne, son jumeau a contresens, et les griffes qui s'ecartent a l'ouverture
  m.part('ring0', () => { for (let i = 0; i < 24; i++) m.turned(['z', i * 15], () => { m.b(-5.6, 35.4, -3, 11.2, 3.2, 6, i % 2 ? M.steel : M.gun, { same: 1 }); if (i % 4 === 0) m.b(-2, 33.6, -3.6, 4, 5, 7.2, acid, { light: 15, same: 1 }); }); });
  m.part('ring1', () => { for (let i = 0; i < 12; i++) m.turned(['z', i * 30], () => m.b(-3, 38, -9.6, 6, 2, 3, M.brass, { same: 1 }).b(-3, 38, 6.6, 6, 2, 3, M.brass, { same: 1 }).b(-1, 36.4, -9.2, 2, 2, 2, acid2, { light: 15, same: 1 }).b(-1, 36.4, 7.2, 2, 2, 2, acid2, { light: 15, same: 1 })); });
  m.part('claw', () => m.b(-5, 24, -4.6, 10, 14, 9.2, iron2).b(-3.4, 16, -3.4, 6.8, 9, 6.8, M.steel).b(-1.6, 11, -1.6, 3.2, 6, 3.2, copper).b(-2.4, 26, -5.2, 4.8, 8, 10.4, acid, { light: 15 }));
  return m;
}
/** L'eolienne : socle (dessine dans son bloc), et tete a l'echelle du vrai ; le moyeu est a l'origine, l'axe vers le nord. */
function wind() {
  const m = new Model('wind_turbine', 16); m.max = [0, 0, 0];
  const white = M.paint('#e4e8eb', .09), pale = M.paint('#c9d0d6', .12), red = M.paint('#cf4a32', .1), conc = M.paint('#8d9196', .16);
  m.part('base', () => { m.c(0, -8, 0, 16, 3, 16, conc).four(() => m.b(-7.4, -5, -7.4, 3, 1.4, 3, M.gun)).c(0, -5, 0, 12, 4, 12, white, { faces: { up: pale } }).c(0, -1, 0, 10, 5, 10, white).c(0, 4, 0, 8.8, 4, 8.8, pale); m.b(-2.6, -5, -6.6, 5.2, 7, .8, M.gun).b(-1.8, -1.4, -6.9, 3.6, 2, .4, screen).b(1.2, -4, -6.9, .6, 1.4, .4, M.brass).b(5.4, -4.6, -3, 1.4, 5, 6, M.vent); });
  m.part('nacelle', () => {
    m.c(0, -19, 0, 7, 11, 7, white).c(0, -8.6, 0, 9.4, 2, 9.4, M.gun); // le cou, sur le mat
    m.b(-6.5, -6.6, -9, 13, 13, 30, white).b(-5.4, -7.6, -7, 10.8, 1, 26, pale).b(-5.4, 6.4, -7, 10.8, 1.4, 26, white).b(-7.4, -4.6, -5, 1, 9, 22, white).b(6.4, -4.6, -5, 1, 9, 22, white).b(-5, -5, 21, 10, 10, 5, pale).b(-3.4, -3.4, 26, 6.8, 6.8, 1.4, M.vent);
    m.b(-6.7, -1.2, -8, 13.4, 2, 28, red); for (const s of [-1, 1]) m.b(s * 7 - .6, 1.8, 4, 1.2, 2.4, 9, M.vent);
    m.b(-3, 7.8, 8, 6, 2, 8, M.gun).b(-.5, 9.8, 17, 1, 8, 1, M.gun).b(-3.4, 16, 16.9, 6.8, .7, 1.2, M.gun).c(0, 9.8, 11.4, 2.4, 2.4, 2.4, M.glow('#ff4a3a'), { light: 15 });
    for (const x of [-1, 1]) m.c(x * 3.2, 16.6, 17.5, 1.8, 1.8, 1.8, M.steel);
  });
  m.part('blades', () => {
    m.c(0, -4.6, -13.4, 9.2, 9.2, 8, white).c(0, -3.4, -18.4, 6.8, 6.8, 3, red).c(0, -2, -20.6, 4, 4, 2.4, red);
    for (let i = 0; i < 3; i++) m.turned(['z', i * 120], () => { m.b(-2.2, 3, -15.4, 4.4, 5, 4.4, M.gun);
      const S = 9, L = 62; for (let k = 0; k < S; k++) { const q = k / S, w = (k === 0 ? 5.4 : 9.4 - 7 * q ** .8), th = 2.4 - 1.7 * q, y0 = 7 + q * L; m.b(-w * .34, y0, -13.2 - th / 2 - q * 1.6, w, L / S + .15, th, k === S - 1 ? red : k === S - 3 ? red : white, { rot: ['y', 26 - 22 * q, [0, y0, -13.2]], same: 1 }); } });
  });
  return m;
}
/** Panneau solaire : le pied est dans le bloc, le panneau suit le soleil. */
function solar() {
  const m = new Model('solar_panel', 16); m.max = [0, 0, 0];
  const cell = (x, y, w, h, s) => { const px = Math.floor(x * 6 / w), py = Math.floor(y * 4 / h), fx = x * 6 / w - px, fy = y * 4 / h - py, line = fx < .09 || fy < .1, bus = Math.abs(fx - .36) < .05 || Math.abs(fx - .7) < .05, k = .75 + .5 * vn((x + y * .6) / 7, (y - x * .4) / 9, s) + .12 * h2(px, py, s); return line ? [...hex('#c6d2dc'), 0] : bus ? [...hex('#7f97b8'), 0] : [...mul(mix(hex('#0d2a63'), hex('#2f6fd0'), clamp((x + y) / (w + h) * .8 + .1 * (px + py) % 2)), k), .12]; };
  const frame = M.paint('#c4ccd3', .1), arm = M.paint('#8a939b', .16);
  m.b(-7, -8, -7, 14, 1.6, 14, M.gun, { faces: { up: M.paint('#4a5058', .2) } }).c(0, -6.4, 0, 7, 2.4, 7, arm).c(0, -4, 0, 3.4, 6.6, 3.4, M.steel).b(-5.6, -6.4, -6.4, 4, 4, 2.4, M.paint('#d8a02e', .15)).b(-4.8, -4.6, -6.7, 2.4, 1.4, .4, M.glow('#7bff6a'), { soft: 1, light: 12 }).b(3, -6.4, 3, 2.6, 5, 2.6, M.gun);
  for (const [x, z] of [[-6, -6], [6, -6], [-6, 6], [6, 6]]) m.c(x, -6.6, z, 1.4, .8, 1.4, M.brass, { soft: 1 }); m.b(-2.6, 1.6, -4, 5.2, 2.4, 8, arm);
  m.part('panel', () => { m.b(-8.6, 0, -7.8, 17.2, 1, 15.6, frame, { faces: { up: cell, down: M.paint('#3a4048', .2) } }); for (const s of [-1, 1]) m.b(-9, -.3, s * 7.8 - .5, 18, 1.8, 1, frame).b(s * 8.7 - .5, -.3, -8.3, 1, 1.8, 16.6, frame).b(-8, -1, s * 3.6 - .5, 16, 1, 1, M.steel); m.b(-1.4, -1.8, -4.6, 2.8, 1.8, 9.2, M.gun).b(5.6, -1.2, -1.4, 2.4, 1.2, 2.8, M.gun); });
  return m;
}
{ // le tourbillon : deux disques peints, qui tournent l'un contre l'autre
  const S = 256, a = new Img(S, S), b = new Img(S, S);
  for (let y = 0; y < S; y++) for (let x = 0; x < S; x++) { const u = (x + .5) / S * 2 - 1, v = (y + .5) / S * 2 - 1, r = Math.hypot(u, v), g = Math.atan2(v, u); if (r >= 1) continue;
    const swirl = g * 3 / 6.283 + Math.log(r + .06) * 1.15, arm = .5 + .5 * Math.cos(swirl * 6.283), n = fbm(Math.cos(g) * r * 5 + 9, Math.sin(g) * r * 5 + 9, 3), k = clamp(arm * .75 + n * .7 - .25), core = clamp(1 - r * 2.6), rim = clamp((r - .82) * 5.5);
    const c = mix(mix(hex('#163c10'), hex('#7ee026'), clamp(k * 1.25)), hex('#e8ff8a'), clamp(k * k * 1.3 - .4 + rim * .7)); a.set(x, y, [...mix(c, [252, 255, 232], core * core), 255]);
    const s2 = g * 5 / 6.283 - Math.log(r + .1) * 1.6, w = Math.pow(.5 + .5 * Math.cos(s2 * 6.283), 7) * clamp(1.15 - r) * clamp(r * 5) * (.4 + n); b.set(x, y, [...mix(hex('#ffb52e'), [255, 250, 210], clamp(w * 1.1 - .3)), Math.round(255 * clamp(w * 1.35))]); }
  a.save(mc.abs(`${A}textures/entity/gate_vortex.png`)); b.save(mc.abs(`${A}textures/entity/gate_vortex_glow.png`));
}

// ------------------------------------------------------------------ station de pompage, 5 x 3 x 3 (2026-12-29, demande de Paul) : deux groupes verticaux, un collecteur au fond, une armoire au milieu
function waterPump() {
  const m = new Model('water_pump_controller', 40); m.max = [2, 2, 1];
  slab(m, 2, 1, -24, 5, base, M.grate, M.hazard);
  for (const s of [-1, 1]) {
    const x = s * 24;
    // crepine et volute, puis le moteur vertical et ses ailettes ; le ventilateur est mobile
    m.c(x, -19, -1, 28, 2, 30, iron2, { faces: { up: iron } }); cyl(m, x, -17, 0, 11.6, 3, navy); cyl(m, x, -14, 0, 10.4, 8, blue); cyl(m, x, -6, 0, 11.6, 2.4, navy);
    for (let a = 0; a < 360; a += 45) m.turned(['y', a, [x, 0, 0]], () => bolts(m, x, -3.2, 10, 1.6));
    for (const [px, pz] of [[-6, -6], [6, -6], [-6, 6], [6, 6]]) m.c(x + px, -3.6, pz, 2.2, 7, 2.2, M.steel, { soft: 1 });
    cyl(m, x, -3.6, 0, 2.4, 7, M.brass); cyl(m, x, 3.4, 0, 9, 2, navy); cyl(m, x, 5.4, 0, 7.6, 14, s > 0 ? teal : blue);
    for (let a = 0; a < 180; a += 22.5) m.turned(['y', a, [x, 0, 0]], () => m.b(x - 9.4, 6.4, -.5, 18.8, 11.6, 1, a % 45 ? iron2 : slate, { soft: 1, same: 1 }));
    cyl(m, x, 19.4, 0, 9.2, 2, navy); m.b(x - 5, 7, -11.4, 10, 7, 3.4, M.gun).b(x - 3.8, 10.4, -11.9, 7.6, 2.4, .6, leds, { soft: 1, light: 9 }).b(x - 3.8, 8, -11.9, 7.6, 1.4, .6, M.hazard, { soft: 1 });
    // bouche d'aspiration devant, sous grille
    cylZ(m, x, -11, -21, 6, 11, blue); cylZ(m, x, -11, -23.4, 7.4, 2.4, navy); m.b(x - 4.6, -15.6, -23.8, 9.2, 9.2, .6, pool, { soft: 1, light: 9 }); for (const d of [-3, 0, 3]) m.b(x + d - .5, -16, -24.2, 1, 10, .8, M.steel, { soft: 1, same: 1 });
    // sortie vers le collecteur, clapet et volant
    m.b(x - 3.4, -13.4, 9, 6.8, 6.8, 8, blue).b(x - 4.6, -14.6, 11, 9.2, 9.2, 1.8, M.brass, { soft: 1 }); cyl(m, x, -8, 17, 3.4, 12, blue); cyl(m, x, 3, 17, 4.8, 1.8, M.brass);
    m.b(x - .7, 13, 16.3, 1.4, 6, 1.4, M.steel, { soft: 1 }); for (const d of [-3.6, 2.6]) m.b(x - 3.6, 18.6, 17 + d, 7.2, 1, 1, red, { soft: 1 }).b(x + d, 18.6, 13.4, 1, 1, 7.2, red, { soft: 1 }); m.b(x - 3, 18.7, 16.6, 6, .8, .8, red, { soft: 1 });
    lampPost(m, s * 37, -19, -20, '#5ac8ff');
    m.b(s * 38 - 1, -19, -14, 2, 17, 2, iron2).b(s * 38 - 1, -19, 12, 2, 17, 2, iron2).b(s * 38 - .7, -3, -14, 1.4, 1.4, 28, M.brass, { soft: 1 }).b(s * 38 - .5, -10, -14, 1, 1, 28, M.brass, { soft: 1 });
  }
  // collecteur, avec deux regards ou l'on voit passer l'eau
  for (let k = -2; k <= 2; k++) cylX(m, k * 16 - 8, 8, 17, 5, 16, k % 2 ? glassy : blue);
  for (const x of [-40, -24.8, -9, 7.4, 23.2, 38.4]) cylX(m, x, 8, 17, 6.4, 1.6, M.brass, { soft: 1 });
  // armoire de commande derriere le controleur : manometres, ecran, tuyaux de mesure
  m.b(-9, -19, -7, 18, 34, 17, navy, { faces: { up: iron2 } }).b(-10, 15, -8, 20, 2.4, 19, iron, { faces: { up: iron2 } });
  m.b(-12, 8, -23.4, 24, 5, 13.4, iron, { faces: { up: iron2 } }).b(-7, 8.8, -24, 14, 3.4, .8, M.gun, plate('H2O')); for (const s of [-1, 1]) m.b(s * 10 - 2, -19, -24, 4, 27, 6, iron).b(s * 10 - .6, -10, -24.6, 1.2, 14, .6, neon, { soft: 1 }).b(s * 9 + (s > 0 ? 0 : -1), -8, -5, 1, 12, 11, M.vent, { soft: 1 });
  for (const s of [-1, 1]) { m.c(s * 5, 13, -17, 6, 6, 3, M.brass).c(s * 5, 14, -18.7, 4, 4, .6, M.glow('#e8f4ff'), { soft: 1, light: 12 }).b(s * 5 - .3, 15.6, -19.2, .6, 2.4, .3, red, { soft: 1, rot: ['z', s * 35] }); }
  m.turned(['y', 180], () => { m.b(-8, -15, -10.8, 16, 9, 1, M.vent, { soft: 1 }); });
  m.part('fan', () => { for (let a = 0; a < 180; a += 45) m.b(-7.6, 0, -1.4, 15.2, .8, 2.8, M.steel, { rot: ['y', a, [0, 0, 0]] }); cyl(m, 0, -.4, 0, 2, 2, M.brass); });
  m.part('pulse', () => { m.b(-3, -2.4, -4.9, 6, 4.8, 9.8, pool).b(-3, -4.9, -2.4, 6, 9.8, 4.8, pool); });
  return m;
}

// ------------------------------------------------------------------ pompe a petrole, 3 x 5 x 7 : balancier a tete de cheval, manivelle a contrepoids, tete de puits au fond
function pumpjack() {
  const m = new Model('oil_pump_controller', 56); m.max = [1, 2, 3];
  slab(m, 1, 3, -40, 4, base, M.concrete || base, M.hazard);
  for (const s of [-1, 1]) for (let z = -48; z <= 48; z += 16) m.b(s * 15 - 2.4, -36, z - 8, 4.8, 3.4, 16, orange).b(s * 15 - 3.4, -32.8, z - 8, 6.8, 1.2, 16, iron2, { soft: 1 });
  for (const z of [-20, -4, 14, 28]) m.b(-13, -36, z, 26, 2.6, 3, iron2);
  // chevalet : quatre jambes qui se rejoignent sous le palier, entretoises, echelle
  const top = [0, 27, 0], leg = 65;
  for (const s of [-1, 1]) for (const q of [-1, 1]) m.turned(['x', -q * 10.4, top], () => m.b(s * 4 - 1.8, 27 - leg, -1.8, 3.6, leg, 3.6, orange, { rot: ['z', s * 9.6, [s * 4, 27, 0]] }));
  for (const [y, k] of [[-18, 45], [-1.2, 28], [13, 14]]) { const w = 8 + k * .5 - 3; for (const q of [-1, 1]) { const z = q * (27 - y) * .18; m.b(-w / 2 - 1, y, z - .9, w + 2, 2, 1.8, iron2); m.b(q * w / 2 - .9, y, -(27 - y) * .18, 1.8, 2, (27 - y) * .36, iron2); } }
  m.c(0, -1, 0, 4, 3, 4, iron2, { soft: 1 });
  for (let y = -32; y < 24; y += 4) m.b(-3, y, -(27 - y) * .184 - 2.2, 6, .9, .9, M.brass, { soft: 1, same: 1 });
  m.c(0, 25, 0, 15, 2.6, 11, iron, { faces: { up: dark } }); for (const s of [-1, 1]) m.b(s * 6 - 1.8, 27.4, -3, 3.6, 7.4, 6, navy).b(s * 6 - 2.2, 30, -1.8, 4.4, 3.6, 3.6, M.brass, { soft: 1 });
  // reducteur, moteur, courroie sous carter
  m.b(-6.6, -36, -39, 13.2, 14, 18, navy, { faces: { up: iron2 } }).b(-5.4, -22, -36, 10.8, 13, 12, navy, { faces: { up: iron } }).b(-7.4, -23, -40, 14.8, 1.6, 20, iron, { soft: 1 }); cylX(m, -12, -14, -30, 2.6, 24, M.steel); for (const s of [-1, 1]) cylX(m, s * 6.4 - .9, -14, -30, 4.4, 1.8, M.brass, { soft: 1 });
  m.b(-9, -36, -19, 18, 3, 12, iron2); cylX(m, -8.6, -26.6, -13, 6, 15, teal); for (let i = 0; i < 5; i++) cylX(m, -6.6 + i * 2.6, -26.6, -13, 6.7, .8, slate, { soft: 1 }); cylX(m, 6.4, -26.6, -13, 4.4, 2.4, M.gun);
  m.b(8.6, -33, -34, 2.6, 14, 27, M.hazard).b(11.2, -30, -31, .5, 8, 21, M.vent, { soft: 1 }); m.b(-4, -21, -16, 8, 3.4, 6, M.gun).b(-3, -20, -16.5, 6, 1.4, .6, leds, { soft: 1, light: 9 });
  cyl(m, -4, -20, -9.4, 1.4, 11, soot); m.c(-4, -9.6, -9.4, 3.8, 1.2, 3.8, iron2, { soft: 1 });
  // cadre du controleur
  for (const s of [-1, 1]) m.b(s * 10.4 - 2.2, -36, -55, 4.4, 29, 8, iron).b(s * 10.4 - .6, -28, -55.6, 1.2, 18, .6, M.glow('#ffb347'), { soft: 1, light: 15 }); m.b(-12.6, -8, -55, 25.2, 5, 11, iron, { faces: { up: iron2 } }).b(-7, -7.2, -55.8, 14, 3.6, .8, M.gun, plate('OIL'));
  // tete de puits : bride, vannes, presse-etoupe, depart vers la cuve
  m.c(0, -36, 32, 17, 2, 17, iron2, { faces: { up: M.grate } }); cyl(m, 0, -34, 32, 5.4, 3, M.gun); cyl(m, 0, -31, 32, 3.6, 5, red); cyl(m, 0, -26, 32, 5, 1.8, M.brass); cyl(m, 0, -24.2, 32, 3.2, 5, red); cyl(m, 0, -19.2, 32, 4.4, 1.6, M.brass); cyl(m, 0, -17.6, 32, 2.2, 3.6, M.steel);
  m.b(3, -30.4, 30.4, 11, 3.2, 3.2, red).b(12, -30.4, 30.4, 3.2, 3.2, 18, red).b(-9, -30, 30.8, 7, 2.4, 2.4, red).b(-11, -32, 28.8, 2, 6.4, 6.4, M.brass, { soft: 1 }).b(7, -27.4, 31.3, 1.4, 3.4, 1.4, M.steel, { soft: 1 }).b(4.6, -24.4, 29, 6.2, 1, 6, blue, { soft: 1 });
  // cuve couchee, au fond, avec sa jauge
  for (const x of [-10, 10]) m.b(x - 2, -36, 42, 4, 5, 12, iron2); cylX(m, -16, -23, 48, 7.6, 32, olive); for (const x of [-17, -1, 15]) cylX(m, x, -23, 48, 8.1, 2, iron2, { soft: 1 }); m.b(-3, -15.6, 46, 6, 2.4, 4, navy).b(-1, -13.4, 47, 2, 3, 2, M.brass, { soft: 1 });
  m.turned(['y', 180], () => m.b(3, -26, -56, 11, 5, .8, M.gun, plate('OIL')).b(-9.6, -29, -56, 2.4, 11, .8, oil, { soft: 1, light: 9 }).b(-10.4, -30, -55.8, 4, 13, .6, M.gun, { soft: 1 }));
  for (const [x, z] of [[-20, -52], [20, -52], [-20, 52], [20, 52]]) lampPost(m, x, -36, z, '#ffb347');
  // pieces mobiles : balancier (pivot en 0,0), manivelle, bielles, tige et cables
  m.part('beam', () => {
    m.b(-2.6, -3, -37, 5.2, 6, 62, orange).b(-3.8, 2.6, -37, 7.6, 1.2, 62, orange).b(-3.8, -3.8, -37, 7.6, 1.2, 62, orange); for (let z = -30; z < 24; z += 9) m.b(-3.2, -2.8, z, 6.4, 5.6, 1, iron2);
    cylX(m, -8.4, 0, 0, 2.4, 16.8, M.steel); m.b(-15, -3, -36, 30, 4, 4, iron2); for (const s of [-1, 1]) cylX(m, s * 13 - 1.8, -1, -34, 3, 3.6, M.brass);
    for (let a = -26; a <= 26; a += 6.5) m.b(-3.6, -2, 22, 7.2, 4, 10, a % 13 ? orange : red, { rot: ['x', a, [0, 0, 0]] }); m.b(-3, -9, 20, 6, 18, 5, orange).b(-2, -10, 14, 4, 3, 10, orange, { rot: ['x', 38] });
  });
  m.part('crank', () => { for (const s of [-1, 1]) { m.b(s * 10 - 1.4, -4, -3, 2.8, 16, 6, iron); m.b(s * 10 - 1.9, 4, -7.6, 3.8, 11, 15.2, red).b(s * 10 - 1.9, 14, -5.4, 3.8, 2.4, 10.8, red).b(s * 10 - 2.2, 6, -2, 4.4, 6, 4, iron2); cylX(m, s * 11.8 - 1.8, 9, 0, 1.6, 3.6, M.steel); } });
  m.part('pitman', () => { m.b(-1.1, 0, -1.5, 2.2, 44, 3, orange).b(-1.5, -2, -2.4, 3, 4.4, 4.8, iron2).b(-1.5, 41.6, -2.4, 3, 4.4, 4.8, iron2); });
  m.part('rod', () => { m.c(0, -22, 0, 1.4, 24, 1.4, M.steel).c(0, 0, 0, 8.4, 2, 3.4, M.brass).c(0, 2, 0, 2.6, 1.6, 2.6, iron2); }).part('cable', () => { for (const x of [-3, 3]) m.b(x - .4, 0, -.4, .8, 16, .8, M.gun); });
  return m;
}

// ------------------------------------------------------------------ turbine a vapeur, 3 x 3 x 5 (UraniumReactor.check) : pupitre devant, alternateur, corps a aubes sous vitre, coffre a vapeur au fond
// Condenseurs et sorties prennent n'importe quelle place de la coque et restent de vrais blocs : aucune piece fixe ne depasse de sa case (cut), sinon elle disparaitrait avec la case voisine.
function turbine() {
  const m = new Model('turbine_controller', 40); m.max = [1, 1, 2];
  const lag = M.paint('#a8a294', .3), hood = M.paint('#46505e', .4), STAGES = [[1, 17.4], [6.4, 16.2], [11.8, 14.8], [17.2, 13.2], [22.4, 11.4]];
  // tambour a facettes, le long de z ; aubes polies : seule matiere claire de la machine, pour que l'oeil aille au rotor
  const ring = (z, R, len, th, mat, a0 = 0, a1 = 345, o = {}) => { for (let a = a0; a <= a1; a += 15) m.turned(['z', a], () => m.b(-R * .134, R - th, z, R * .268, th, len, mat, o)); };
  const blade = Object.assign((x, y, w, h, s) => [...mul(hex(x === 0 ? '#d5dde0' : '#8f9ba3'), .72 + .36 * (1 - y / h) + .08 * h2(x, y, s)), 0], { raw: true }), mark = Object.assign((x, y, w, h, s) => [...mul(hex('#b8743e'), .8 + .3 * h2(x, y, s)), 0], { raw: true });
  slab(m, 1, 2, -24, 4, base, M.concrete || base, M.hazard);
  for (const s of [-1, 1]) m.b(s * 14 - 2.5, -20, -23, 5, 3, 61, iron2, { faces: { up: iron } });
  // alternateur : carcasse ronde a ailettes, grilles, boite a bornes
  ring(-22.6, 17, 7.4, 2, teal); ring(-15.2, 17, 8, 2, teal); for (const z of [-23.4, -15.6, -7.4]) ring(z, 19, 1.8, 3, iron2); cylZ(m, 0, 0, -23, 15.4, 1.2, iron2); cylZ(m, 0, 0, -6.8, 15.4, 1.2, iron2);
  for (let a = 0; a < 360; a += 15) if (a % 90) m.turned(['z', a], () => m.b(-.5, 16.6, -21.4, 1, 1.6, 14, a % 30 ? iron2 : slate, { soft: 1, same: 1 }));
  for (const s of [-1, 1]) { m.b(s * 17.6 - .8, -4, -13.6, 1.6, 8, 6, M.vent, { soft: 1 }); m.b(s * 14 - 4, -17, -21, 8, 7, 14, iron2); }
  m.b(-8, 17, -21, 16, 5, 11, M.gun, { faces: { up: iron2 } }).b(-6.4, 18.4, -21.5, 12.8, 1.8, .6, leds, { soft: 1, light: 9 }); for (const x of [-5, 0, 5]) cyl(m, x, 22, -14, 1.5, 1.8, copper);
  // palier entre l'alternateur et le corps
  m.b(-7, -20, -4.8, 14, 14, 3.6, iron2).b(-9, -7, -5, 18, 3, 4, iron, { soft: 1 });
  // demi-corps du bas, plein ; plan de joint boulonne ; berceaux
  for (const [k, [z, r]] of STAGES.entries()) { const d = k === 4 ? 5 : 5.4, R = r + 2; for (let a = 95; a <= 265; a += 17) m.turned(['z', a], () => m.b(-R * .152, R - 1.4, z - 2.7, R * .304, 1.8, d, k === 4 ? lag : hood, { same: 1 })); }
  for (const s of [-1, 1]) { m.b(s * 19.6 - 2.4, -2, -2, 4.8, 3.2, 29, iron2, { faces: { up: iron } }); for (let z = 0; z < 27; z += 4.4) bolts(m, s * 20.6, 1.6, z, 1.8); for (const z of [2, 18]) m.b(s * 15 - 4, -17, z, 8, 9, 3.6, iron); }
  // cerceaux du haut et vitres : on voit tourner les aubes
  for (const [k, [z, r]] of STAGES.entries()) { const R = r + 2.2; for (let a = -80; a <= 80; a += 20) m.turned(['z', a], () => m.b(-R * .18, R - 1.2, z - 3.3, R * .36, 1.8, 1.3, k % 2 ? iron : M.brass, { same: 1 })); if (k < 4) for (let a = -80; a <= 80; a += 20) m.turned(['z', a], () => m.b(-R * .176, R - .9, z - 2, R * .352, .4, 4.1, pane, { skip: 'north south east west' })); }
  for (let a = -80; a <= 80; a += 20) m.turned(['z', a], () => m.b(-2.5, 12.2, 21.6, 5, 1.8, 3, lag, { same: 1 }));
  // couronne des tuyeres, incandescente, contre l'arrivee
  for (let a = 0; a < 360; a += 30) m.turned(['z', a], () => m.b(-1.6, 8.4, 23.2, 3.2, 3, .7, hotm, { soft: 1, same: 1, light: 13 }));
  // coffre a vapeur autour de l'arrivee : cadre, vannes a volant, conduites calorifugees vers l'avant
  for (const s of [-1, 1]) {
    m.b(-12, s > 0 ? 9 : -15, 26, 24, 6, 12, iron2, { faces: { up: iron } }).b(s * 13.6 - 3, -18, 27, 6, 34, 10, iron2, { faces: { up: iron } });
    cylZ(m, s * 16, 16, 18, 4.2, 6, lag); cylZ(m, s * 16, 16, 24, 4.2, 13, lag); for (const z of [17, 25, 36]) cylZ(m, s * 16, 16, z, 5.4, 1.6, M.brass, { soft: 1 });
    m.b(s * 14 - 3, 5, 18.4, 6, 9, 5.4, lag); cyl(m, s * 16, 20, 29, 2.2, 2.2, M.steel);
    m.c(s * 16, 22, 29, 9, 1, 1.2, red, { soft: 1 }).c(s * 16, 22, 29, 1.2, 1, 9, red, { soft: 1 }); for (const d of [-4, 4]) m.c(s * 16 + d, 22, 29, 1, 1, 6, red, { soft: 1 }).c(s * 16, 22, 29 + d, 6, 1, 1, red, { soft: 1 });
  }
  m.turned(['y', 180], () => m.b(-7, 10, -39, 14, 4, .8, M.gun, plate('STEAM')));
  // devant : portique autour du pupitre, armoire de commande a droite, bache a huile a gauche
  for (const s of [-1, 1]) m.b(s * 10.4 - 2, -20, -39, 4, 28.4, 6, iron).b(s * 10.4 - .6, -14, -39.6, 1.2, 18, .6, M.glow('#ffb347'), { soft: 1, light: 15 });
  m.b(-13, 8.4, -39, 26, 6, 13, iron, { faces: { up: iron2 } }).b(-7.9, 9.4, -39.8, 15.8, 4, .8, M.gun, plate('TURB'));
  m.b(13, -20, -37, 9.6, 26, 12, navy, { faces: { up: iron2 } }).b(14, -4, -37.5, 7.6, 7, .6, screen, { soft: 1 }).b(14, -9, -37.5, 7.6, 2.4, .6, leds, { soft: 1, light: 9 }).b(14, -18, -37.5, 7.6, 7, .6, M.vent, { soft: 1 }); lampPost(m, 18, 6, -31, '#ffb347');
  cyl(m, -17.6, -20, -31, 5.2, 21, olive); for (const y of [-19, -10, -1]) cyl(m, -17.6, y, -31, 5.6, 1.4, iron2, { soft: 1 }); m.b(-18.6, -16, -37, 2, 12, .8, oil, { soft: 1, light: 9 }); m.b(-18.6, 1, -32, 2, 4, 2, M.brass).b(-18.6, 3.4, -31, 2, 2, 10, M.brass);
  // pieces mobiles : la ligne d'arbre (axe z, au centre) et le regulateur a boules
  m.part('shaft', () => {
    cylZ(m, 0, 0, -8, 2.6, 33, M.steel); cylZ(m, 0, 0, -4.4, 5, 2, M.brass); for (const [z, r] of STAGES) cylZ(m, 0, 0, z - 1.6, r * .42, 3.2, iron2);
    for (const [k, [z, r]] of STAGES.entries()) { const n = 14 - (k % 2) * 2; for (let i = 0; i < n; i++) m.turned(['z', i * 360 / n + k * 9], () => m.b(-r * .085, r * .36, z - 1.5, r * .17, r * .6, .7, i % 4 ? blade : mark, { rot: ['y', 32], same: 1 })); }
  });
  m.part('governor', () => { m.c(0, 0, 0, 1, 6, 1, M.steel).c(0, 5.4, 0, 2, 1, 2, M.brass); for (const s of [-1, 1]) m.b(-.4, 1.2, -.4, .8, 4.6, .8, M.gun, { rot: ['z', s * 48, [0, 5.4, 0]] }).c(s * 3.4, 1.6, 0, 2, 2, 2, M.brass); });
  return cut(m);
}
/** Coupe aux limites des cases les boites droites qui en debordent : chaque morceau vit dans sa case. */
function cut(m) {
  const lim = i => [...Array(m.max[i] * 2)].map((_, k) => (k - m.max[i]) * 16 + 8);
  for (let i = 0; i < 3; i++) m.boxes = m.boxes.flatMap(q => {
    if (q.r.length || q.soft) return [q];
    const e = [q.p[i], ...lim(i).filter(v => v > q.p[i] + .3 && v < q.p[i] + q.s[i] - .3), q.p[i] + q.s[i]];
    return e.slice(1).map((b, k) => ({ ...q, p: q.p.map((v, j) => j === i ? e[k] : v), s: q.s.map((v, j) => j === i ? b - e[k] : v) }));
  });
  return m;
}

// ================================================================== ecriture
const ALL = [core1(), core2(), core3(), fusion(), fission(), pylon('uplink_pylon', true), pylon('downlink_pylon', false), orePlant(), refinery(), accelerator(), arms(), gate(), wind(), solar(), waterPump(), pumpjack(), turbine(), ...require('./ateliers_modeles.js')({ Model, M, slab, cyl, cylX, cylZ, bolts, rail, plate, greeble, glowing, graph, leds, tubes, pane, glassy, pool, boil, board, winding, copper, iron, iron2, dark, base, navy, blue, teal, orange, red, olive, slate, soot, cream, white, violet, steel, drum, drum2, mesh, belt, heap, oil, hotm, beamy, neon, crystal, green, barsG, screen, rusty, rotP })], DONE = ALL.map(m => ({ m, still: m.quads(m.boxes, true), parts: Object.fromEntries(Object.entries(m.parts).map(([k, l]) => [k, m.quads(l, false)])) }));
SOLID.pack([38, 40, 44, 255]); GLASS.pack([0, 0, 0, 0]);
SOLID.im.save(mc.abs(`${A}textures/block/structures.png`)); GLASS.im.save(mc.abs(`${A}textures/block/structures_glass.png`));
const uvs = q => { const { x, y, w, h } = q.f; return [[x, y], [x + w, y], [x + w, y + h], [x, y + h]]; }, i10 = v => Math.round(v * 100);
/** 24 nombres : 4 coins (centiemes d'unite), 4 couples uv (texels), normale dominante, drapeaux (1 lumineux, 2 verre). */
const pack = (q, c = [0, 0, 0]) => [...q.v.flatMap(p => p.map((v, i) => i10(v - c[i] * 16))), q.f.x, q.f.y, q.f.x + q.f.w, q.f.y + q.f.h, ...q.n.map(v => Math.round(v * 100)), (q.light ? 1 : 0) | (q.glass ? 2 : 0)];

/** Formes de collision : la case est decoupee en 4 x 4 x 4 ; un petit cube est plein si une boite non « soft » y passe. */
function shapes(m, want) {
  const G = new Map(), N = 4, U = 16 / N;
  for (const q of m.boxes) {
    if (q.soft || Math.min(...q.s) < .05 && !q.glass) { if (!(Math.min(...q.s) < .5 && !q.soft)) continue; }
    const st = q.s.map(s => Math.max(2, Math.ceil(s / 2) + 1)), own = q.at ? m.cell(q).join() : null;
    for (let i = 0; i < st[0]; i++) for (let j = 0; j < st[1]; j++) for (let k = 0; k < st[2]; k++) {
      const e = [i, j, k].map((v, a) => q.p[a] + .06 * q.s[a] + v / (st[a] - 1) * q.s[a] * .88), p = q.r.reduce((o, r) => rotP(o, r), e), c = p.map(v => Math.floor((v + 8) / 16)), key = own || c.join();
      if (own && own !== c.join()) continue;
      if (!G.has(key)) G.set(key, new Uint8Array(N ** 3)); const s = p.map((v, a) => clamp(Math.floor((v + 8 - c[a] * 16) / U), 0, N - 1)); G.get(key)[s[0] + s[1] * N + s[2] * N * N] = 1;
    }
  }
  const out = {};
  for (const [key, g] of G) { const boxes = [], at = (x, y, z) => g[x + y * N + z * N * N];
    for (let y = 0; y < N; y++) for (let z = 0; z < N; z++) for (let x = 0; x < N; x++) if (at(x, y, z)) { let a = x, b = z, c = y; while (a + 1 < N && at(a + 1, y, z)) a++; const rowOk = (zz, yy) => { for (let i = x; i <= a; i++) if (!at(i, yy, zz)) return false; return true; }; while (b + 1 < N && rowOk(b + 1, y)) b++; while (c + 1 < N && (() => { for (let zz = z; zz <= b; zz++) if (!rowOk(zz, c + 1)) return false; return true; })()) c++; for (let i = x; i <= a; i++) for (let zz = z; zz <= b; zz++) for (let yy = y; yy <= c; yy++) g[i + yy * N + zz * N * N] = 0; boxes.push([x, y, z, a + 1, c + 1, b + 1].map(v => v * U)); }
    out[key] = boxes; }
  return out;
}
// la case du controleur ne dessine rien (sauf le pupitre de la fission) : une boite qui y tombe serait un trou dans le modele (fusion : voulu, son controleur reste visible)
for (const { m, still } of DONE) { const lost = { energy_core1: '0,0,0', energy_core2: '0,0,0', energy_core3: '0,0,0' }[m.id], n = still.filter(q => m.cell(q.q).join() === lost).length; if (n) { console.error(`${m.id} : ${n} faces dans la case du controleur, elles seraient invisibles`); process.exitCode = 1; } }
const BOARD = [];
for (const { m, still, parts } of DONE) {
  const cells = {}; for (const q of still) { const c = m.cell(q.q); (cells[c.join()] ??= []).push(...pack(q, c)); }
  const o = { id: m.id, size: SOLID.W, high: SOLID.H, glass: GLASS.W, cells, parts: Object.fromEntries(Object.entries(parts).map(([k, l]) => [k, l.flatMap(q => pack(q))])) };
  const f = mc.abs(`${A}structures/${m.id}.json`); fs.mkdirSync(require('path').dirname(f), { recursive: true }); fs.writeFileSync(f, JSON.stringify(o));
  // la forme et les cases occupees servent aussi au serveur
  const s = mc.abs(`src/main/resources/data/uranium/structures/${m.id}.json`); fs.mkdirSync(require('path').dirname(s), { recursive: true }); fs.writeFileSync(s, JSON.stringify({ cells: Object.keys(cells), lit: [...new Set(still.filter(q => q.light).map(q => m.cell(q.q).join()))], shapes: shapes(m) }));
  console.log(m.id, m.boxes.length, 'boites', still.length, 'faces', Object.values(parts).flat().length, 'mobiles', Object.keys(cells).length, 'cases', Math.round(fs.statSync(f).size / 1024), 'Ko');
  const tilt = (l, a, d) => l.map(q => ({ ...q, v: q.v.map(p => rotP(p, { a, d, o: [0, 0, 0] })) })), dyn = Object.entries(parts).flatMap(([k, l]) => k.includes('|') ? l.map(q => ({ ...q, v: q.v.map(p => p.map((v, i) => v + +k.split('|')[1].split(',')[i])) })) : k === 'ring1' ? tilt(tilt(l, 'x', 62), 'y', 40) : k === 'ring2' ? tilt(tilt(l, 'x', -58), 'y', -30) : m.id === 'fission_reactor' ? k === 'boil' ? [] : [k === 'fan' ? [15, -13, 31] : [0, 0, 3]].flatMap(o => l.map(q => ({ ...q, v: q.v.map(p => p.map((v, i) => v + o[i])) }))) : l), all = [...still, ...dyn].map(q => ({ v: q.v, uvs: uvs(q), tex: q.glass ? GLASS.im : SOLID.im, g: q.glass }));
  if (m.id === 'fusion_controller') { const T = new Img(1, 1); T.set(0, 0, [255, 225, 255, 255]); const n = 40; for (let i = 0; i < n; i++) for (let j = 0; j < 8; j++) { const P = (i, j) => { const a = i / n * 6.283, b = j / 8 * 6.283, k = Math.pow(Math.abs(Math.cos(a)) ** 4 + Math.abs(Math.sin(a)) ** 4, -.25), r = 42 * k ** .55 + Math.cos(b) * 7.4; return [Math.cos(a) * r, Math.sin(b) * 7.4, Math.sin(a) * r]; }; all.push({ v: [P(i, j), P(i + 1, j), P(i + 1, j + 1), P(i, j + 1)], uvs: [[0, 0], [0, 0], [0, 0], [0, 0]], tex: T, g: false }); } }
  all.sort((a, b) => a.g - b.g); if (still.length) BOARD.push([m.id, all]);
}
console.log('texture', SOLID.W, 'verre', GLASS.W);
mc.json(`${A}blockstates/structure_part.json`, { variants: { '': { model: 'minecraft:block/air' } } });

// ================================================================== pylones sans fil : un pied, un mat en treillis, une bobine et une tete ; 28 unites de haut
const { cube, model, BOARD: PLATES } = require('./blocks.js');
function mast(up) {
  const c = (x, y, z, w, h, d, m, o) => cube(8 + x - w / 2, y, 8 + z - d / 2, w, h, d, m, o), L = { light: 14 }, T = { thin: true }, B = [];
  B.push(c(0, 0, 0, 15, 2, 15, iron2, { faces: { up: iron } }), c(0, 2, 0, 11, 5, 11, iron), c(0, 7, 0, 13, 1.6, 13, dark, { faces: { up: iron2 } }));
  for (const [x, z] of [[-1, -1], [1, -1], [-1, 1], [1, 1]]) B.push(c(x * 6, 2, z * 6, 2.4, 2, 2.4, iron), c(x * 3.2, 8.6, z * 3.2, 1.2, 9.4, 1.2, lattice));
  for (const s of [-1, 1]) { // hublots, grilles, bandeaux
    B.push(c(0, 3, s * 5.6, 5, 2.6, .5, up ? green : screen, { ...L, ...T }), c(s * 5.6, 3, 0, .5, 2.6, 6, M.vent, T), c(s * 3.6, 3, s * 5.6, 1, 3, .7, dark, T), c(0, 7.4, s * 6.6, 9, .8, .4, neon, { ...L, ...T }), c(s * 6.6, 7.4, 0, .4, .8, 9, neon, { ...L, ...T }));
    for (const [y, k] of [[8.6, 1], [13.2, -1]]) B.push(c(0, y + 1.9, s * 3.2, 7.4, .7, .7, lattice, { rot: ['z', 45 * k * s], ...T }), c(s * 3.2, y + 1.9, 0, .7, .7, 7.4, lattice, { rot: ['x', 45 * k * s], ...T }));
    for (const y of [13, 17.4]) B.push(c(0, y, s * 3.2, 7.2, .8, .8, dark, T), c(s * 3.2, y, 0, .8, .8, 7.2, dark, T));
  }
  B.push(c(0, 8.6, 0, 1.4, 9.6, 1.4, M.gun), c(0, 18, 0, 9, 1.6, 9, iron, { faces: { up: iron2 } }));
  if (up) { // emetteur : bobine et pointe
    B.push(c(0, 19.6, 0, 3.4, 5, 3.4, winding), c(0, 20.2, 0, 5, .8, 5, copper), c(0, 22.4, 0, 5, .8, 5, copper), c(0, 24.6, 0, 2, 2.6, 2, M.gun), c(0, 27, 0, 1.2, 1.4, 1.2, neon, L));
    for (const [x, z] of [[-1, 0], [1, 0], [0, -1], [0, 1]]) B.push(c(x * 3.6, 19.6, z * 3.6, 1, 3, 1, M.brass), c(x * 3.6, 22.6, z * 3.6, .8, 1, .8, neon, { ...L, ...T }));
  } else { // recepteur : quatre bras qui tiennent un cristal
    B.push(c(0, 19.6, 0, 5, 1.4, 5, copper), c(0, 21, 0, 2.4, 1.4, 2.4, M.gun), c(0, 23.4, 0, 3.6, 3.6, 3.6, crystal, { rot: ['y', 45], ...L }));
    for (const [x, z] of [[-1, 0], [1, 0], [0, -1], [0, 1]]) B.push(c(x * 3.9, 19.6, z * 3.9, 1.6, 6.4, 1.6, iron2), c(x * 3.2, 26, z * 3.2, 2.2, 1.2, 2.2, copper), c(x * 4.8, 21, z * 4.8, z ? .9 : .3, 3.4, z ? .3 : .9, neon, { ...L, ...T }));
  }
  return B;
}
for (const [id, el, up] of [['uplink_pylon', 'UplinkPylon', true], ['downlink_pylon', 'DownlinkPylon', false]]) {
  model(id, mast(up).map(q => ({ ...q, m: dull(q.m), ...(q.faces ? { faces: Object.fromEntries(Object.entries(q.faces).map(([d, m]) => [d, dull(m)])) } : {}) })), up ? 45 : 46, id, { ...require('./blocks.js').DISPLAY, gui: { rotation: [30, 225, 0], translation: [0, -3, 0], scale: [.44, .44, .44] }, ground: { translation: [0, 2, 0], scale: [.25, .25, .25] }, fixed: { translation: [0, -4, 0], scale: [.42, .42, .42] } });
  // le bloc ne cache plus le sol autour du pied : transparent, avec sa vraie forme
  const f = `elements/${el}.mod.json`, o = JSON.parse(mc.read(f)), S = [[0.5, 0, 0.5, 15.5, 8.6, 15.5], [4, 8.6, 4, 12, 16, 12]];
  Object.assign(o.definition, { boundingBoxes: S.map(([mx, my, mz, Mx, My, Mz]) => ({ mx, my, mz, Mx, My, Mz, subtract: false })), hasTransparency: true, transparencyType: 'CUTOUT', hasCustomOpacity: true, lightOpacity: 0, luminance: { fixedValue: 10 } }); mc.json(f, o);
  const j = `${J}block/${el}Block.java`; let t = mc.read(j);
  if (!t.includes('getShape')) { t = t.replace('.requiresCorrectToolForDrops());', '.lightLevel(blockstate -> 10).requiresCorrectToolForDrops().noOcclusion().isRedstoneConductor((bs, br, bp) -> false));').replace('\t@Override\n\tpublic MenuProvider', `\t@Override\n\tpublic net.minecraft.world.phys.shapes.VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter world, BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) {\n\t\treturn net.minecraft.world.phys.shapes.Shapes.or(${S.map(b => `box(${b.join(', ')})`).join(', ')});\n\t}\n\n\t@Override\n\tpublic MenuProvider`); mc.write(j, t); }
}
mc.lang('block.uranium.structure_part', 'Structure', 'Structure');
mc.element('UraniumStructures', 'code', { reg: 'uranium_structures', locked: true, path: mc.R.mod_elements.find(e => e.name === 'UraniumMultiblocks').path, files: [`${J}UraniumStructures.java`] });
mc.save();
if (process.argv[5]) { const want = process.argv[5].split(','); for (let i = BOARD.length - 1; i >= 0; i--) if (!want.some(w => BOARD[i][0].includes(w))) BOARD.splice(i, 1); }
if (process.argv[2]) { sheet(PLATES, process.argv[2].replace('.png', '_pylones.png'), { cols: 2, cell: 320 }); const big = BOARD.map(([n, q]) => [n, render(q, { w: 760, h: 700, yaw: +(process.argv[3] || 45), pitch: +(process.argv[4] || 30), bg: [22, 28, 34] })]), im = new Img(1520, 700 * Math.ceil(BOARD.length / 2)); big.forEach(([, s], i) => { for (let y = 0; y < s.h; y++) for (let x = 0; x < s.w; x++) im.set((i % 2) * 760 + x, Math.floor(i / 2) * 700 + y, s.get(x, y)); }); im.save(process.argv[2]); }
