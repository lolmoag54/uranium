// Armes, accessoires et materiaux de l'armurerie : maillages, atlas unique, icones, sons, elements MCreator.
// node tools/atelier/guns.js [planche.png]        premiere serie (elements MCreator)
// node tools/atelier/guns.js plus [planche.png]   deuxieme serie : guns_plus.js (ajouter « fiches » pour reecrire ses fiches JSON). MCreator ferme. Squelettes et animations repris d'armes existantes : les mains tombent juste.
// Repere : x droite, y haut, z arriere (la bouche est vers -z), en unites Blockbench ; l'origine est l'os « frame ».
const fs = require('fs'), { Img, icon, sheet, hex, mix, mul, clamp, h2, vn, fbm, cells } = require('./art.js'), { render } = require('./view.js'), mc = require('./mc.js'), { A, D, J } = mc;
const ORDER = ['steel', 'thorium', 'uranium', 'plastics', 'radium', 'polonium', 'plutonium'];
const PLUS = process.argv.includes('plus'), OUT = process.argv.find(a => /\.png$/i.test(a)), old = o => PLUS ? {} : o; // PLUS : ne touche a rien de la premiere serie
const MESH = `${A}gun_meshes/`, load = n => JSON.parse(mc.read(`${MESH}${n}.json`));

// ------------------------------------------------------------------ atlas : 16 matieres de 256 px (16 unites)
const T = 256, scratch = (c, x, y, s, k = 1.5) => h2(Math.floor((x * .8 + y) / 34), Math.floor((x - y * .8) / 1.6), s) > .986 ? mul(c, k) : c;
const metal = (col, s, { brush = .22, wear = .05, spot = 0 } = {}) => (x, y) => {
  let c = mul(hex(col), 1 - brush / 2 + brush * vn(x / 46, y / 1.7, s) + .16 * (fbm(x / 30, y / 30, s + 1) - .5) + (h2(x, y, s) - .5) * .05); c = scratch(c, x, y, s + 2);
  const w = fbm(x / 9, y / 9, s + 4); if (w > .8 - wear) c = mix(c, hex('#8f979e'), .55); if (spot && fbm(x / 20, y / 24, s + 6) > 1 - spot) c = mix(c, hex(['#7a3f1c', '#5a2c16', '#96562a'][Math.floor(h2(x >> 1, y >> 1, s) * 3)]), .8); return c;
};
const glow = (a, b, s, q = 26) => (x, y) => mix(hex(a), hex(b), clamp(fbm(x / q, y / q, s) * 1.7 - .35));
const MATS = {
  gun: metal('#30353c', 1), park: metal('#23262a', 2, { brush: .1 }), steel: metal('#79828b', 3, { wear: .12, spot: .3 }), brass: metal('#a9833c', 4, { wear: .02 }),
  copper: (x, y) => { const k = (y % 10) / 10, c = mul(hex('#b0673a'), .55 + .75 * Math.sin(Math.PI * k)); return mul(c, .9 + .2 * h2(x >> 2, y, 5)); },
  wood: (x, y) => { const g = Math.sin((y + 14 * fbm(x / 60, y / 14, 6)) / 3.1), c = mix(hex('#5d3a20'), hex('#8a5a31'), .5 + .35 * g + .3 * (fbm(x / 80, y / 5, 7) - .5)); return h2(x >> 3, y, 8) > .985 ? mul(c, .6) : scratch(c, x, y, 9, .7); },
  poly: (x, y) => { const d = (x % 6 < 3) === (y % 6 < 3), c = mul(hex('#2f3230'), (d ? 1.12 : .9) * (.94 + .12 * h2(x, y, 10))); return scratch(c, x, y, 11, 1.35); },
  black: metal('#17191c', 12, { brush: .08, wear: 0 }),
  glass: (x, y) => { const [e, id] = cells(x / 30, y / 30, 13); return e < .06 ? hex('#d6ffe6') : mix(mul(hex('#1f7a4c'), .7 + .8 * id), hex('#8df0b8'), clamp(.6 - e * 1.6)); },
  cyan: glow('#3ab6ff', '#e6fbff', 14), melt: glow('#d9480a', '#ffe58a', 15), lime: glow('#6fd42a', '#f2ffc0', 16),
  hazard: (x, y) => { const c = (x + y) % 64 < 32 ? hex('#d3a017') : hex('#1b1c1f'); return fbm(x / 14, y / 14, 17) > .74 ? hex('#7d858c') : mul(c, .86 + .2 * h2(x, y, 18)); },
  cap: (x, y) => { const [e, id] = cells(x / 34, y / 34, 19); return id > .6 && e > .28 ? mul(hex('#e8f5c0'), .85 + .2 * h2(x, y, 20)) : mul(hex('#7a2f6a'), .7 + .5 * fbm(x / 22, y / 22, 21)); },
  olive: metal('#5a6142', 22, { brush: .1, wear: .09 }), rust: (x, y) => { const n = fbm(x / 16, y / 16, 23); return mul(mix(hex('#4d5258'), hex('#8a4a20'), clamp(n * 2.4 - .7)), .8 + .35 * h2(x, y, 24)); },
};
// deuxieme atlas (gunsmith2.png), pour guns_plus.js : quatre matieres changent de place
Object.assign(MATS, {
  tan: (x, y) => { const d = (x % 6 < 3) === (y % 6 < 3), c = mul(hex('#8d7a58'), (d ? 1.06 : .93) * (.94 + .12 * h2(x, y, 30))); return scratch(c, x, y, 31, .72); },
  walnut: (x, y) => { const g = Math.sin((y + 18 * fbm(x / 70, y / 16, 32)) / 3.6), c = mix(hex('#4a2414'), hex('#84432a'), .5 + .38 * g + .3 * (fbm(x / 90, y / 5, 33) - .5)); return scratch(c, x, y, 34, 1.3); }, violet: glow('#7d3cff', '#f0dcff', 35),
});
const FIRST = ['gun', 'park', 'steel', 'brass', 'copper', 'wood', 'poly', 'black', 'glass', 'cyan', 'melt', 'lime', 'hazard', 'cap', 'olive', 'rust'], SECOND = FIRST.map(n => ({ glass: 'tan', wood: 'walnut', cap: 'violet' })[n] || n);
let NAMES = FIRST; const atlas = () => { const im = new Img(1024, 1024); NAMES.forEach((n, i) => { for (let y = 0; y < T; y++) for (let x = 0; x < T; x++) im.set((i % 4) * T + x, (i >> 2) * T + y, [...MATS[n](x, y), 255]); }); return im; };

// ------------------------------------------------------------------ maillage
const sub = (a, b) => a.map((v, i) => v - b[i]), cross = (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]], unit = a => { const l = Math.hypot(...a) || 1; return a.map(v => v / l); };
class Mesh {
  constructor() { this.m = {}; this.cur = 'frame'; this.org = [0, 0, 0]; }
  /** objet courant et os : org = position de l'os par rapport a « frame ». */
  on(name, org = [0, 0, 0]) { this.cur = name; this.org = org; this.m[name] ??= []; return this; }
  q(p, mat, n) { // 4 points tournes vers l'exterieur (sens direct vu de dehors)
    n = n || unit(cross(sub(p[1], p[0]), sub(p[2], p[0])));
    const ax = n.map(Math.abs), k = ax[0] >= ax[1] && ax[0] >= ax[2] ? [2, 1] : ax[1] >= ax[2] ? [2, 0] : [0, 1], i = NAMES.indexOf(mat); if (i < 0) throw new Error('matiere ' + mat);
    const uv = p.map(v => k.map(a => v[a] * 16)), lo = [0, 1].map(j => Math.min(...uv.map(u => u[j]))), ex = [0, 1].map(j => Math.max(...uv.map(u => u[j])) - lo[j]), s = Math.min(1, (T - 6) / Math.max(1, ...ex)), st = [0, 1].map(j => { const r = T - 4 - ex[j] * s; return 2 + (((lo[j] % r) + r) % r); });
    const o = this.m[this.cur] ??= [];
    p.forEach((v, j) => { const l = sub(v, this.org); o.push(-l[0] / 16, -l[1] / 16, l[2] / 16, ((i % 4) * T + st[0] + (uv[j][0] - lo[0]) * s) / 1024, ((i >> 2) * T + T - (st[1] + (uv[j][1] - lo[1]) * s)) / 1024, -n[0], -n[1], n[2]); });
  }
  box(x0, y0, z0, x1, y1, z1, mat, b = .25) {
    b = Math.min(b, (x1 - x0) / 2.01, (y1 - y0) / 2.01, (z1 - z0) / 2.01); const X = [x0, x1], Y = [y0, y1], Z = [z0, z1], s = [-1, 1];
    const P = (i, j, k, ax) => [X[i] - (ax === 0 ? 0 : s[i] * b), Y[j] - (ax === 1 ? 0 : s[j] * b), Z[k] - (ax === 2 ? 0 : s[k] * b)], fix = (p, d) => { const n = cross(sub(p[1], p[0]), sub(p[2], p[0])); return n[0] * d[0] + n[1] * d[1] + n[2] * d[2] < 0 ? [p[0], p[3], p[2], p[1]] : p; };
    for (const e of [0, 1]) {
      this.q(fix([P(e, 0, 0, 0), P(e, 1, 0, 0), P(e, 1, 1, 0), P(e, 0, 1, 0)], [s[e], 0, 0]), mat); this.q(fix([P(0, e, 0, 1), P(1, e, 0, 1), P(1, e, 1, 1), P(0, e, 1, 1)], [0, s[e], 0]), mat); this.q(fix([P(0, 0, e, 2), P(1, 0, e, 2), P(1, 1, e, 2), P(0, 1, e, 2)], [0, 0, s[e]]), mat);
      if (b > .02) for (const f of [0, 1]) { this.q(fix([P(e, f, 0, 0), P(e, f, 1, 0), P(e, f, 1, 1), P(e, f, 0, 1)], [s[e], s[f], 0]), mat); this.q(fix([P(e, 0, f, 0), P(e, 1, f, 0), P(e, 1, f, 2), P(e, 0, f, 2)], [s[e], 0, s[f]]), mat); this.q(fix([P(0, e, f, 1), P(1, e, f, 1), P(1, e, f, 2), P(0, e, f, 2)], [0, s[e], s[f]]), mat); }
    }
    if (b > .02) for (const i of [0, 1]) for (const j of [0, 1]) for (const k of [0, 1]) { const t = [P(i, j, k, 0), P(i, j, k, 1), P(i, j, k, 2)]; this.q(fix([t[0], t[1], t[2], t[2]], [s[i], s[j], s[k]]).map((v, n, a) => v), mat, unit([s[i], s[j], s[k]])); }
    return this;
  }
  /** cylindre ou cone d'axe z (axis 'x' ou 'y' possible) ; ri : trou au bout avant */
  cyl(z0, z1, r0, r1, mat, { cx = 0, cy = 0, n = 14, axis = 'z', ri = 0, caps = mat } = {}) {
    const w = (a, r, z) => { const u = Math.cos(a) * r, v = Math.sin(a) * r; return axis === 'z' ? [cx + u, cy + v, z] : axis === 'x' ? [z, cy + v, cx + u] : [cx + u, z, cy + v]; }, flip = axis === 'z' ? 1 : -1;
    const put = (p, d) => { const m = cross(sub(p[1], p[0]), sub(p[2], p[0])); this.q(m[0] * d[0] + m[1] * d[1] + m[2] * d[2] < 0 ? [p[0], p[3], p[2], p[1]] : p, put.mat, unit(d)); };
    for (let i = 0; i < n; i++) {
      const a = 2 * Math.PI * i / n, b = 2 * Math.PI * (i + 1) / n, md = sub(w((a + b) / 2, 1, 0), w(0, 0, 0)), ends = sub(w(0, 0, 1), w(0, 0, 0)), back = ends.map(v => -v);
      put.mat = mat; put([w(a, r0, z0), w(b, r0, z0), w(b, r1, z1), w(a, r1, z1)], md);
      put.mat = caps; if (ri) { put([w(a, r0, z0), w(b, r0, z0), w(b, ri, z0), w(a, ri, z0)], back); put.mat = 'black'; put([w(a, ri, z0), w(b, ri, z0), w(b, ri * .9, z0 + 2), w(a, ri * .9, z0 + 2)], md.map(v => -v)); } else put([w(a, r0, z0), w(b, r0, z0), w(0, 0, z0), w(0, 0, z0)], back);
      put.mat = caps; put([w(a, r1, z1), w(b, r1, z1), w(0, 0, z1), w(0, 0, z1)], ends);
    }
    return this;
  }
  /** profil [[z, y], ...] (plan de cote) d'epaisseur w, chanfreine ; cx : decalage lateral */
  poly(pts, w, mat, { b = .3, cx = 0 } = {}) {
    let ar = 0; pts.forEach((p, i) => { const q = pts[(i + 1) % pts.length]; ar += p[0] * q[1] - q[0] * p[1]; }); if (ar < 0) pts = [...pts].reverse();
    const n = pts.length, inn = pts.map((p, i) => { const a = pts[(i + n - 1) % n], c = pts[(i + 1) % n], e1 = [p[0] - a[0], p[1] - a[1]], e2 = [c[0] - p[0], c[1] - p[1]], l1 = Math.hypot(...e1) || 1, l2 = Math.hypot(...e2) || 1, m = [-(e1[1] / l1 + e2[1] / l2), e1[0] / l1 + e2[0] / l2], l = Math.hypot(...m) || 1; return [p[0] + m[0] / l * b, p[1] + m[1] / l * b]; });
    const tri = []; { const id = pts.map((_, i) => i), S = (a, c, d) => (c[0] - a[0]) * (d[1] - a[1]) - (d[0] - a[0]) * (c[1] - a[1]); let guard = 0; while (id.length > 2 && guard++ < 500) for (let i = 0; i < id.length; i++) { const a = id[(i + id.length - 1) % id.length], c = id[i], d = id[(i + 1) % id.length]; if (S(inn[a], inn[c], inn[d]) <= 0) continue; if (id.some(k => k !== a && k !== c && k !== d && S(inn[a], inn[c], inn[k]) >= 0 && S(inn[c], inn[d], inn[k]) >= 0 && S(inn[d], inn[a], inn[k]) >= 0)) continue; tri.push([a, c, d]); id.splice(i, 1); break; } }
    const h = w / 2;
    for (const s of [1, -1]) {
      for (const [a, c, d] of tri) { const P = i => [cx + s * h, inn[i][1], inn[i][0]]; this.q(s > 0 ? [P(a), P(d), P(c), P(c)] : [P(a), P(c), P(d), P(d)], mat, [s, 0, 0]); }
      for (let i = 0; i < n; i++) { const j = (i + 1) % n, e = [pts[j][0] - pts[i][0], pts[j][1] - pts[i][1]], N = unit([s, -e[0], e[1]]), Q = [[cx + s * h, inn[i][1], inn[i][0]], [cx + s * h, inn[j][1], inn[j][0]], [cx + s * (h - b), pts[j][1], pts[j][0]], [cx + s * (h - b), pts[i][1], pts[i][0]]]; this.q(s > 0 ? [Q[0], Q[1], Q[2], Q[3]].reverse() : Q, mat, N); }
    }
    for (let i = 0; i < n; i++) { const j = (i + 1) % n, e = [pts[j][0] - pts[i][0], pts[j][1] - pts[i][1]]; this.q([[cx + h - b, pts[i][1], pts[i][0]], [cx - h + b, pts[i][1], pts[i][0]], [cx - h + b, pts[j][1], pts[j][0]], [cx + h - b, pts[j][1], pts[j][0]]], mat, unit([0, -e[0], e[1]])); }
    return this;
  }
}
const f3 = v => Math.round(v * 100000) / 100000;

// ------------------------------------------------------------------ pieces communes
const org = (bones, b) => sub(bones[b], bones.frame).map((v, i) => i === 1 ? -v : v); // os (y vers le bas) -> notre repere
const trigger = (g, b) => g.on('trigger', org(b, 'trigger')).poly([[org(b, 'trigger')[2] - .6, org(b, 'trigger')[1] + .2], [org(b, 'trigger')[2] + .3, org(b, 'trigger')[1] + .2], [org(b, 'trigger')[2] - .1, org(b, 'trigger')[1] - 1], [org(b, 'trigger')[2] - .9, org(b, 'trigger')[1] - 2.1], [org(b, 'trigger')[2] - 1.2, org(b, 'trigger')[1] - 1.9]], .4, 'steel', { b: .08 });
const guard = (g, z, y, m = 'gun') => g.on('frame').box(-.35, y - 3.1, z - 3, .35, y - 2.7, z + 1.8, m, .1).box(-.35, y - 3, z - 3.3, .35, y + .3, z - 2.9, m, .1);
const grip = (g, z, y, m = 'poly', w = 1.9) => g.on('frame').poly([[z, y], [z + 4.6, y], [z + 5.2, y - 1.5], [z + 7.6, y - 9.6], [z + 7, y - 10.4], [z + 3.4, y - 10.6], [z + 2.9, y - 9.8], [z + 1, y - 3], [z, y - 1.4]], w, m, { b: .45 }).box(-w / 2 + .1, y - 10.9, z + 3.2, w / 2 - .1, y - 10.3, z + 7.2, 'black', .15);
const rail = (g, z0, z1, y, name = 'frame') => { g.on(name).box(-.75, y, z0, .75, y + .35, z1, 'park', .08); for (let z = z0 + .5; z < z1 - .5; z += 1.3) g.box(-.9, y + .3, z, .9, y + .75, z + .75, 'park', .1); return g; };
const irons = (g, zf, zr, y, name = 'frame') => g.on(name).box(-.2, y, zf, .2, y + 1.5, zf + .5, 'gun', .06).box(-.75, y, zf - .2, .75, y + .4, zf + .8, 'gun', .08).box(-.9, y, zr, -.35, y + 1.5, zr + .6, 'gun', .08).box(.35, y, zr, .9, y + 1.5, zr + .6, 'gun', .08).box(-.9, y, zr, .9, y + .7, zr + .6, 'gun', .08);
const stock = (g, z, y, m, L = 24) => g.on('frame').poly([[z, y], [z + 4, y + .1], [z + L - 2, y + .4], [z + L, y - .6], [z + L, y - 8.2], [z + L - 1, y - 8.8], [z + L * .55, y - 5.2], [z + 3, y - 3.4], [z, y - 3]], 1.7, m, { b: .5 }).box(-1, y - 9, z + L - .3, 1, y + .5, z + L + .9, 'black', .3);
const screws = (g, list, x = 1.75) => { for (const [z, y] of list) for (const s of [1, -1]) g.on('frame').cyl(s > 0 ? x - .1 : -x - .18, s > 0 ? x + .18 : -x + .1, .34, .34, 'steel', { axis: 'x', cx: z, cy: y, n: 8 }); return g; };

// ------------------------------------------------------------------ les huit armes
const GUNS = {
  pipe_rifle: { base: 'ak47', title: 'Scrap Pipe Rifle', sight: 5.95, tip: ['One round at a time, and a prayer.'], sound: ['half_life_revolver', .82, 'ak47'], build(g, b) {
    g.on('frame').box(-1.5, .6, -9, 1.5, 4.4, 6, 'rust', .35).box(-1.2, -.6, -8, 1.2, .8, 4, 'steel', .2).box(-1.62, 1.6, -7, 1.62, 2.4, -3, 'steel', .1); screws(g, [[-7.5, 3.6], [4.6, 3.6], [4.6, 1.4], [-1, 1.2]], 1.5);
    g.poly([[-27, .2], [-8, -.4], [-8, 2.2], [-27, 2]], 2.6, 'wood', { b: .5 }); for (const z of [-25.5, -18, -11]) g.cyl(z, z + 1.4, 1.75, 1.75, 'copper', { cy: 1.6, n: 12 });
    stock(g, 5.6, 3.9, 'wood', 25); grip(g, 1, -.2, 'wood', 1.8); guard(g, .9, -.4, 'steel'); irons(g, -41, -6, 4.4);
    g.on('barrel', org(b, 'barrel')).cyl(-43, -8, 1.15, 1.15, 'rust', { cy: 3, ri: .55 }).cyl(-43.6, -41.4, 1.5, 1.5, 'steel', { cy: 3, ri: .6 }).cyl(-30, -28.2, 1.6, 1.6, 'steel', { cy: 3 }).cyl(-24, -9, .55, .55, 'copper', { cy: 1.2, cx: 1.1, n: 8 });
    g.on('slide', org(b, 'slide')).cyl(-4, 3, .7, .7, 'steel', { cy: 3.2, cx: 0 }).cyl(1.4, 4.4, .3, .3, 'steel', { axis: 'x', cx: .5, cy: 3.2, n: 8 }).cyl(4.2, 5.4, .7, .7, 'black', { axis: 'x', cx: .5, cy: 3.2, n: 10 });
    const m = org(b, 'magazine'); g.on('magazine', m).cyl(m[2] - 1.6, m[2] + 3, .5, .5, 'brass', { cy: m[1] + .2, n: 10 }).cyl(m[2] - 3.2, m[2] - 1.6, .12, .45, 'copper', { cy: m[1] + .2, n: 10 }).box(-.9, m[1] - 1.8, m[2] - 2, .9, m[1] - .2, m[2] + 3, 'steel', .2); } },
  lead_slinger: { base: 'shotgun', title: 'Lead Slinger', sight: 6.1, tip: ['A single slug the size of your thumb.'], sound: ['shotgun', .78, 'shotgun'], build(g, b) {
    g.on('frame').box(-1.7, -.4, -8.6, 1.7, 4.6, 6.6, 'brass', .4).box(-1.85, .8, -6.4, 1.85, 3.4, 2.4, 'park', .2); screws(g, [[-7.4, 4], [5.4, 4], [5.4, .4], [-7.4, .4]], 1.7);
    stock(g, 6.2, 4.2, 'wood', 27); g.box(-1.06, -.6, 22, 1.06, 2, 26, 'brass', .2); grip(g, 1.4, 0, 'wood', 1.8); guard(g, 1.4, -.2, 'brass'); irons(g, -47, -7, 4.6);
    g.on('barrel', org(b, 'barrel')).cyl(-50, -8, 1.35, 1.35, 'gun', { cy: 3.1, n: 8, ri: .85 }).cyl(-51, -48.6, 1.7, 1.7, 'brass', { cy: 3.1, n: 8, ri: .9 }).cyl(-44, -8, 1, 1, 'gun', { cy: .8 }).cyl(-45, -43.6, 1.15, 1.15, 'brass', { cy: .8 }).box(-1.4, -.4, -39, 1.4, 4.4, -37.6, 'brass', .3);
    g.on('slide', org(b, 'slide')).poly([[-32, -.7], [-13, -.9], [-12, .4], [-12, 1.9], [-32, 1.9], [-33, .6]], 3.4, 'wood', { b: .7 }); for (let z = -30; z < -14; z += 2.6) g.box(-1.85, -.4, z, 1.85, 1.4, z + .8, 'wood', .2);
    const m = org(b, 'magazine'); g.on('magazine', m).cyl(m[2] - 2, m[2] + 1.8, .9, .9, 'olive', { cy: m[1], n: 12 }).cyl(m[2] + 1.6, m[2] + 2.8, 1, 1, 'brass', { cy: m[1], n: 12 }); } },
  isotope_pistol: { base: 'radium_plasma_pistol', title: 'Isotope Burst Pistol', sight: 5.6, pistol: true, tip: ['Three rounds per pull. Every hit irradiates.'], sound: ['glock', 1.12, 'radium_plasma_pistol'], build(g, b) {
    g.on('frame').box(-1.5, .2, -12, 1.5, 3, 5.4, 'park', .4).box(-1.25, -.8, -11, 1.25, .6, 3, 'poly', .2).box(-1.65, .9, -9.6, 1.65, 2, -3.4, 'hazard', .1); grip(g, -.8, .4, 'poly', 2.3); guard(g, -1.4, .2, 'park'); screws(g, [[4.4, 1], [-11, 1]], 1.5);
    g.on('glow_frame').box(-1.72, 1.1, -2.6, 1.72, 2.2, 1.2, 'lime', .1).cyl(5.3, 5.7, .5, .5, 'lime', { cy: 1.6, n: 10 });
    g.on('slide', org(b, 'slide')).box(-1.35, 3, -12, 1.35, 4.9, 5.2, 'gun', .4); for (let z = 1.6; z < 5; z += .8) g.box(-1.45, 3.3, z, 1.45, 4.7, z + .35, 'gun', .08); irons(g, -11.6, 3.8, 4.85, 'slide');
    g.on('barrel', org(b, 'barrel')).cyl(-19, -11.6, 1.05, 1.05, 'steel', { cy: 3.4, ri: .5 }).box(-1.5, 1.8, -17.6, 1.5, 5, -13, 'gun', .4); for (const z of [-16.8, -15.4, -14]) g.box(-1.6, 2.6, z, 1.6, 4.3, z + .7, 'black', .1);
    const m = org(b, 'magazine'); g.on('magazine', m).poly([[m[2] - 1.6, m[1]], [m[2] + 2.4, m[1]], [m[2] + 4.6, m[1] - 11.4], [m[2] + .8, m[1] - 11.4]], 1.3, 'gun', { b: .2 }).box(-1, m[1] - 12.2, m[2] + .4, 1, m[1] - 11.2, m[2] + 5.2, 'poly', .25); } },
  cyclone_lmg: { base: 'ak47', title: 'Cyclone LMG', sight: 8.1, tip: ['Its rotor throws a gale with every round: targets are pushed back.'], sound: ['centrifuge_minigun', .86, 'centrifuge_minigun'], bones: { barrel: [0, -7, -5, 0, 0, 0] }, build(g, b) {
    g.on('frame').box(-2.3, -.4, -12, 2.3, 5.8, 7, 'panel' in MATS ? 'panel' : 'steel', .5).box(-2.5, .6, -10, 2.5, 2, 5, 'hazard', .15).box(-1.6, 5.6, -11, 1.6, 6.4, 5, 'park', .2); screws(g, [[-11, 5], [6, 5], [6, .2], [-11, .2]], 2.3);
    rail(g, -9, 3, 6.3); irons(g, -10.4, 3.6, 6.5); stock(g, 6.6, 5, 'poly', 22); grip(g, 1.4, 0, 'poly', 2.1); guard(g, 1.2, -.2); g.on('frame').poly([[-27, 0], [-12, -.6], [-12, 1.6], [-27, 1.6]], 3, 'poly', { b: .5 });
    for (let i = 0; i < 8; i++) { const a = i * Math.PI / 4, x = Math.cos(a) * 4.2, y = 3 + Math.sin(a) * 4.2; g.on('frame').cyl(-35, -12, .35, .35, 'steel', { cx: x, cy: y, n: 6 }); }
    for (const z of [-35.6, -24, -13]) { for (let i = 0; i < 16; i++) { const a = i * Math.PI / 8, c = a + Math.PI / 8, R = 4.7, r = 3.8, P = (q, s, k) => [Math.cos(q) * s, 3 + Math.sin(q) * s, k]; g.q([P(a, R, z), P(c, R, z), P(c, R, z + 1.2), P(a, R, z + 1.2)], 'steel'); g.q([P(c, R, z), P(a, R, z), P(a, r, z), P(c, r, z)], 'steel'); g.q([P(a, R, z + 1.2), P(c, R, z + 1.2), P(c, r, z + 1.2), P(a, r, z + 1.2)], 'steel'); g.q([P(c, r, z), P(a, r, z), P(a, r, z + 1.2), P(c, r, z + 1.2)], 'black'); } }
    const o = [0, 3, 0]; g.on('barrel', o).cyl(-46, -10, 1.2, 1.2, 'gun', { cy: 3, ri: .6 }).cyl(-47, -43, 1.7, 1.7, 'park', { cy: 3, ri: .7 }); for (const z of [-32, -28, -20, -16]) for (let i = 0; i < 6; i++) { const a = i * Math.PI / 3 + z * .1, c = Math.cos(a), s = Math.sin(a), P = (r, t, k) => [c * r - s * t, 3 + s * r + c * t, k]; const q = [P(1, -.7, z), P(3.6, -.9, z + .6), P(3.6, .9, z + 2), P(1, .7, z + 1.2)]; g.q(q, 'brass'); g.q([...q].reverse(), 'steel'); }
    const m = org(b, 'magazine'); g.on('magazine', m).box(-3, m[1] - 9, m[2] - 4.4, 3.4, m[1] + .2, m[2] + 5, 'olive', .6).box(-3.15, m[1] - 5.6, m[2] - 4.6, 3.55, m[1] - 4.4, m[2] + 5.2, 'hazard', .15).box(-1, m[1] - .2, m[2] - 1.4, 1, m[1] + 1.6, m[2] + 2.6, 'brass', .3); } },
  whisper_carbine: { base: 'ak47', title: 'Whisper Carbine', sight: 6.6, tip: ['Nobody hears it. Unaware targets take double damage.'], sound: ['silenced', 1, 'neutron_smg'], build(g, b) {
    g.on('frame').box(-1.5, .4, -10, 1.5, 5.2, 6, 'park', .4).box(-1.62, 2, -8, 1.62, 3.4, 2, 'poly', .15); screws(g, [[-9, 1.2], [5, 1.2], [5, 4.4]], 1.5); rail(g, -8, 4, 5.1); irons(g, -9.4, 3.4, 5.1);
    g.on('frame').box(-.6, 2.4, 6, .6, 3.6, 22, 'gun', .2).box(-.6, -3, 14, .6, -1.9, 22, 'gun', .2).box(-1, -4.6, 21.6, 1, 4.6, 23.4, 'black', .4).poly([[13, -3], [14.4, -3], [8, 2.6], [6.4, 2.6]], .9, 'gun', { b: .15 }); grip(g, 1, .5, 'poly', 2); guard(g, 1, .2);
    g.box(-1.9, -.2, -27, 1.9, 1.4, -10, 'poly', .5); g.on('glow_frame').cyl(-1.9, -1.5, 1.1, 1.1, 'melt', { axis: 'x', cx: -5, cy: 2.7, n: 14 }).cyl(1.5, 1.9, 1.1, 1.1, 'melt', { axis: 'x', cx: -5, cy: 2.7, n: 14 }); g.on('frame').cyl(-2, -1.4, 1.5, 1.5, 'brass', { axis: 'x', cx: -5, cy: 2.7, n: 14 }).cyl(1.4, 2, 1.5, 1.5, 'brass', { axis: 'x', cx: -5, cy: 2.7, n: 14 });
    g.on('barrel', org(b, 'barrel')).cyl(-45, -10, 1.95, 1.95, 'gun', { cy: 3, n: 18, ri: .6 }).cyl(-46, -44.6, 1.75, 1.95, 'black', { cy: 3, n: 18, ri: .6 }); for (const z of [-42, -39.5, -37, -34.5, -32]) g.cyl(z, z + .5, 2.05, 2.05, 'park', { cy: 3, n: 18 });
    g.on('slide', org(b, 'slide')).box(1.4, 3.6, -7, 3, 4.4, -5.6, 'steel', .2); const m = org(b, 'magazine'); g.on('magazine', m).box(-.95, m[1] - 13, m[2] - 1.6, .95, m[1] + .4, m[2] + 2.4, 'gun', .25).box(-1.15, m[1] - 13.8, m[2] - 1.9, 1.15, m[1] - 12.6, m[2] + 2.7, 'poly', .25); } },
  prism_rifle: { base: 'ak47', title: 'Prism Rifle', sight: 7.2, tip: ['The beam splits on whatever it hits.'], sound: ['cherenkov_rifle', 1.3, 'thorium_coil_gun'], build(g, b) {
    g.on('frame').poly([[-13, 0], [6, -.4], [8, 2], [7, 5.4], [-10, 5.8], [-13, 4]], 3.2, 'steel', { b: .6 }).box(-1.72, 1, -10, 1.72, 2.2, 3, 'park', .15); screws(g, [[6, 4.4], [-11, 4.2], [-11, .9]], 1.6); rail(g, -7, 4, 5.6); irons(g, -9, 3.4, 5.8); stock(g, 7, 4.6, 'poly', 20); grip(g, 1, 0, 'poly', 2); guard(g, .9, -.2);
    g.on('frame').box(-1.4, .2, -29, 1.4, 1.6, -12, 'poly', .4); for (const [x, y] of [[0, 6], [-2.6, 1.6], [2.6, 1.6]]) g.poly([[-46, 3 + (y - 3) * .7], [-44, y - .5], [-28, y - .5], [-28, y + .5], [-44, y + .5]], .9, 'steel', { b: .15, cx: x });
    g.on('glow_frame').box(-1.78, 3.4, -9, 1.78, 4, 2, 'lime', .1).box(-1.78, 2.8, -26, 1.78, 3.2, -13, 'lime', .1); g.on('barrel', org(b, 'barrel')).cyl(-28, -12, 1.5, 1.5, 'gun', { cy: 3, n: 12 }); for (let z = -27; z < -13; z += 2) g.cyl(z, z + 1, 1.9, 1.9, 'copper', { cy: 3, n: 14 }); g.cyl(-30, -28, 2.2, 1.6, 'brass', { cy: 3, n: 14, ri: 1.2 });
    g.on('glow_barrel', org(b, 'barrel')).cyl(-44, -37, .15, 1.7, 'glass', { cy: 3, n: 3 }).cyl(-37, -31, 1.7, .5, 'glass', { cy: 3, n: 3 }); const m = org(b, 'magazine'); g.on('magazine', m).box(-1.3, m[1] - 7, m[2] - 1.8, 1.3, m[1] + .3, m[2] + 3, 'park', .3).box(-1.45, m[1] - 7.6, m[2] - 2, 1.45, m[1] - 6.4, m[2] + 3.2, 'brass', .2); g.on('glow_magazine', m).box(-1.42, m[1] - 5.6, m[2] - .6, 1.42, m[1] - 1.4, m[2] + 1.6, 'lime', .2); } },
  slagthrower: { base: 'ak47', title: 'Slagthrower', sight: 6.7, tip: ['Pours molten slag. Short range, sticks and burns.'], sound: ['slag', 1, 'corium_launcher'], build(g, b) {
    g.on('frame').box(-1.9, -.2, -11, 1.9, 4.8, 6, 'rust', .5).box(-2.05, .8, -9, 2.05, 3.6, 3, 'park', .2).box(-1.2, 4.6, -9, 1.2, 5.4, 3, 'hazard', .2); screws(g, [[-10, 4], [5, 4], [5, .6], [-10, .6]], 1.9); irons(g, -9.6, 2.6, 5.2); stock(g, 5.6, 4, 'steel', 19); grip(g, 1.2, 0, 'black', 2.1); guard(g, 1.1, -.2, 'steel');
    g.on('frame').cyl(-24, -11.6, 1, 1, 'copper', { cy: .2, cx: 0, n: 10 }).cyl(-29, -12, .5, .5, 'brass', { cy: 5.4, cx: 1.1, n: 8 }).box(-1.9, -.9, -26, 1.9, 1.2, -16, 'poly', .5); g.on('glow_frame').box(-2.15, 1.6, -7, 2.15, 2.8, 1, 'melt', .1);
    g.on('barrel', org(b, 'barrel')).cyl(-36, -10, 1.6, 1.8, 'gun', { cy: 3, n: 14 }).cyl(-41, -36, 2.8, 1.7, 'rust', { cy: 3, n: 14, ri: 2 }); for (const z of [-33, -30, -27, -24, -21]) g.cyl(z, z + 1, 2.5, 2.5, 'steel', { cy: 3, n: 14 }); g.on('glow_barrel', org(b, 'barrel')).cyl(-40, -39.4, 1.8, 1.8, 'melt', { cy: 3, n: 14 });
    const m = org(b, 'magazine'); g.on('magazine', m).cyl(m[1] - 11, m[1], 2.7, 2.7, 'rust', { axis: 'y', cy: m[2] + 1, cx: 0, n: 16 }).cyl(m[1] - 11.8, m[1] - 10.8, 3, 3, 'steel', { axis: 'y', cy: m[2] + 1, n: 16 }).cyl(m[1] - 1.4, m[1] - .2, 3, 3, 'steel', { axis: 'y', cy: m[2] + 1, n: 16 }); g.on('glow_magazine', m).cyl(m[1] - 7.6, m[1] - 4.4, 2.78, 2.78, 'melt', { axis: 'y', cy: m[2] + 1, n: 16 }); } },
  blight_launcher: { base: 'corium_launcher', title: 'Blight Launcher', sight: 7.9, tip: ['Grows a poisonous cloud where the spore lands.'], sound: ['corium_launcher', .8, 'corium_launcher'], build(g, b) {
    g.on('frame').box(-1.9, -.2, -12, 1.9, 5, 6, 'olive', .6).box(-2.05, 1, -9, 2.05, 3.4, 2, 'park', .2).box(-.6, 5, -9, .6, 6.2, 3, 'olive', .2); screws(g, [[-11, 4.2], [5, 4.2], [5, .6]], 1.9); irons(g, -8.6, 2.4, 6.1); stock(g, 5.6, 4.4, 'wood', 22); grip(g, 1, 0, 'wood', 2); guard(g, .1, 0);
    g.on('frame').cyl(-13, -10.6, 3.2, 3.2, 'steel', { cy: 2.4, n: 16 }); for (const [x, y, z, r] of [[1.9, 4.6, -3, 1.3], [-2, 3.9, 1, 1], [1.6, 5, 3.6, .8]]) g.cyl(y - 1, y, .4, .4, 'wood', { axis: 'y', cx: x, cy: z, n: 8 }).cyl(y, y + .9, r, r * .35, 'cap', { axis: 'y', cx: x, cy: z, n: 12 });
    g.on('barrel', org(b, 'barrel')).cyl(-37, -12, 2.4, 2.7, 'olive', { cy: 2.4, n: 16, ri: 1.9 }).cyl(-38.6, -35.6, 2.9, 2.9, 'steel', { cy: 2.4, n: 16, ri: 2 }); g.on('slide', org(b, 'slide')).poly([[-27, -1.4], [-17, -1.4], [-16, .4], [-17, 2], [-27, 2], [-28, .4]], 4.4, 'wood', { b: .8 });
    g.on('glow_barrel', org(b, 'barrel')).cyl(-33, -31.6, 2.72, 2.72, 'lime', { cy: 2.4, n: 16 }).cyl(-30, -29.2, 2.72, 2.72, 'lime', { cy: 2.4, n: 16 }); const m = org(b, 'magazine'); g.on('magazine', m).cyl(m[2] - 1.4, m[2] + 2.8, 1.35, 1.35, 'cap', { cy: m[1], n: 12 }); g.on('glow_magazine', m).cyl(m[2] - 3, m[2] - 1.3, .3, 1.2, 'lime', { cy: m[1], n: 12 }); } },
};

// ------------------------------------------------------------------ accessoires, origine au point de montage
const PARTS = {
  muzzle_brake: g => g.on('muzzle_brake').cyl(-5, .6, 1.25, 1.25, 'gun', { n: 14, ri: .6 }).box(-1.5, -.9, -4.4, 1.5, .9, -3.2, 'park', .2).box(-1.5, -.9, -2.4, 1.5, .9, -1.2, 'park', .2),
  long_barrel: g => g.on('long_barrel').cyl(-12, .8, .85, .95, 'gun', { n: 14, ri: .5 }).cyl(-12.6, -11, 1.1, 1.1, 'steel', { n: 14, ri: .5 }).cyl(-.6, 1, 1.35, 1.35, 'park', { n: 14 }),
  // repere du Glock : le dessus du rail est a y = 3, la lentille arriere vers z = 6
  marksman_scope: g => { g.on('marksman_scope').box(-.9, 2.9, 1.4, .9, 3.6, 7, 'park', .15).cyl(-3.4, 11, .95, .95, 'gun', { cy: 4.9, n: 16 }).cyl(-7.6, -3, 1.75, 1.0, 'gun', { cy: 4.9, n: 18, ri: 1.45 }).cyl(10, 14, 1.35, 1.35, 'gun', { cy: 4.9, n: 18 }).cyl(4.9, 7, .6, .6, 'park', { axis: 'y', cx: 0, cy: 3.6, n: 12 }).cyl(.6, 2.2, .55, .55, 'park', { axis: 'x', cx: 3.6, cy: 4.9, n: 12 }); for (const z of [1.8, 5.6]) g.box(-1.15, 3.2, z, 1.15, 6.05, z + .9, 'park', .2); g.on('marksman_scope_glow').cyl(-7, -6.8, 1.4, 1.4, 'cyan', { cy: 4.9, n: 18 }).cyl(14, 14.05, 1.1, 1.1, 'cyan', { cy: 4.9, n: 18 }); },
  vitrified_optic: g => { g.on('vitrified_optic').box(-1.3, 2.9, 1.6, 1.3, 3.5, 6.4, 'park', .2).box(-1.45, 3.3, 2.4, -1.1, 5.6, 5.6, 'brass', .12).box(1.1, 3.3, 2.4, 1.45, 5.6, 5.6, 'brass', .12).box(-1.45, 5.4, 2.4, 1.45, 5.8, 5.6, 'brass', .12); g.on('vitrified_optic_glow').box(-.09, 4.21, 3.9, .09, 4.39, 3.95, 'lime', 0).box(-.75, 4.27, 3.9, -.35, 4.33, 3.95, 'lime', 0).box(.35, 4.27, 3.9, .75, 4.33, 3.95, 'lime', 0); },
  skeleton_stock: g => g.on('skeleton_stock').box(-.5, -.6, -.6, .5, .5, 13, 'gun', .15).poly([[11.4, -.2], [13, -.2], [13, -7], [11.6, -7], [11.4, -5.6]], 1, 'gun', { b: .15 }).poly([[2, -.6], [3.4, -.6], [12, -5.4], [11.6, -6.6]], .7, 'gun', { b: .12 }).box(-.9, -7.4, 12.6, .9, .7, 14, 'black', .3),
  heavy_stock: g => g.on('heavy_stock').box(-1.35, -7.6, -.4, 1.35, .6, 1, 'gun', .3).box(-1.5, -8, .8, 1.5, 1, 3, 'black', .6).box(-1.62, -5.4, -.2, 1.62, -1.6, .8, 'hazard', .15),
  vertical_grip: g => g.on('vertical_grip').box(-1, -.8, -1.8, 1, .3, 1.8, 'park', .2).cyl(-7.4, -.6, 1.05, .95, 'poly', { axis: 'y', cy: 0, n: 12 }).cyl(-8, -7.2, 1.2, 1.2, 'black', { axis: 'y', cy: 0, n: 12 }),
  angled_grip: g => g.on('angled_grip').poly([[-4.6, .2], [3.6, .2], [3.4, -.8], [1.4, -4.6], [0, -4.8], [-4.4, -.9]], 1.8, 'poly', { b: .45 }),
  coolant_module: g => { g.on('coolant_module').box(-.1, -1.6, -3, 1.4, 1.6, 3, 'steel', .3).cyl(-2.6, 2.6, .55, .55, 'copper', { cx: 1.7, cy: .8, n: 10 }).cyl(-2.6, 2.6, .55, .55, 'copper', { cx: 1.7, cy: -.8, n: 10 }); g.on('coolant_module_glow').box(1.38, -.18, -2.4, 1.48, .18, 2.4, 'cyan', .02); },
  isotope_module: g => { g.on('isotope_module').box(-.1, -1.5, -2.4, 1.2, 1.5, 2.4, 'hazard', .3).cyl(1.1, 1.5, 1.05, 1.05, 'park', { axis: 'x', cx: 0, cy: 0, n: 14 }); g.on('isotope_module_glow').cyl(1.45, 1.6, .75, .75, 'lime', { axis: 'x', cx: 0, cy: 0, n: 14 }); },
  drum_magazine: g => g.on('drum_magazine').cyl(-2.1, 2.1, 5, 5, 'gun', { axis: 'x', cx: 1, cy: -8, n: 22 }).cyl(-2.35, 2.35, 1.4, 1.4, 'steel', { axis: 'x', cx: 1, cy: -8, n: 14 }).box(-1.1, -5, -2.2, 1.1, .4, 3, 'gun', .25).box(-2.2, -8.5, 5.4, 2.2, -7.5, 6.2, 'steel', .1),
};

/** Points de montage calcules sur le maillage : bouche, crosse, poignee, module (en blocs, repere « frame »). */
const SECONDS = require('./guns_plus.js')({ trigger, guard, grip, rail, irons, stock, screws, org }), family = s => ({ ...SECONDS.F[s.f], ...s.x });
const SIDEARM = ['glock17', 'half_life_revolver', 'radium_plasma_pistol', 'isotope_pistol', 'twin_rod', ...Object.keys(SECONDS.G).filter(k => family(SECONDS.G[k]).side)];
function mounts(d, id) {
  const pts = n => { const v = d.meshes[n] || [], o = []; for (let i = 0; i < v.length; i += 8) o.push([v[i], v[i + 1], v[i + 2]]); return o; }, mid = (l, i) => (Math.min(...l.map(p => p[i])) + Math.max(...l.map(p => p[i]))) / 2;
  const br = pts('barrel').concat(pts('glow_barrel')), bz = Math.min(...br.map(p => p[2])), tip = br.filter(p => p[2] < bz + .04), body = pts('frame').concat(pts('slide')), back = Math.max(...pts('frame').map(p => p[2])), butt = pts('frame').filter(p => p[2] > back - .12);
  const span = (l, lo, hi) => { const o = []; for (let i = 0; i < l.length; i += 4) { const q = l.slice(i, i + 4), z = q.map(p => p[2]); if (Math.min(...z) < hi && Math.max(...z) > lo) o.push(...q); } return o; };
  const hand = span(pts('frame'), -1.45, -1.25).concat(span(pts('barrel'), -1.45, -1.25)), side = span(pts('frame'), -.4, -.2).filter(p => p[1] > -.36 && p[1] < .06);
  if (SIDEARM.includes(id)) { const top = pts('frame').filter(p => p[1] > -.12 && p[1] < .16), z = Math.max(...top.map(p => p[2])); butt.length = 0; butt.push([0, -.02, z]); } // derriere la culasse, pas au bas de la poignee
  const o = { muzzle: [mid(tip, 0), mid(tip, 1), bz], stock: [0, Math.min(...butt.map(p => p[1])) + .04, SIDEARM.includes(id) ? butt[0][2] : back] };
  if (SIDEARM.includes(id) && !hand.length) { const low = span(pts('frame'), -.62, -.42).filter(p => p[1] < .2); if (low.length) o.grip = [0, Math.max(...low.map(p => p[1])), -.52]; } // sous le canon d'un pistolet
  const box = pts('magazine'), deep = Math.max(...box.map(p => p[1])), foot = box.filter(p => p[1] > deep - .05); if (foot.length) o.magazine = [mid(foot, 0), deep - .02, mid(foot, 2)];
  if (hand.length) o.grip = [0, Math.max(...hand.map(p => p[1])), -1.35]; if (side.length) o.module = [Math.min(...side.map(p => p[0])), -.13, -.3];
  return Object.fromEntries(Object.entries(o).map(([k, v]) => [k, v.map(f3)]));
}

// ------------------------------------------------------------------ construction
NAMES = PLUS ? SECOND : FIRST; const tex2 = PLUS && atlas(); NAMES = FIRST; const tex = atlas(), quads = (meshes, t, bones, only) => { // maillages -> quads de view.js (y haut)
  const o = [], S = t.w; for (const [n, v] of Object.entries(meshes)) { if (only && !only(n)) continue; const b = bones ? sub(bones[n.replace(/^glow_/, '').replace(/_(round|ext|base)$/, '')] || bones.frame, bones.frame) : [0, 0, 0]; for (let i = 0; i < v.length; i += 32) { const p = [0, 1, 2, 3].map(k => i + k * 8); o.push({ v: p.map(k => [-(v[k] + b[0] / 16), -(v[k + 1] + b[1] / 16), v[k + 2] + b[2] / 16]), uvs: p.map(k => [v[k + 3] * S, v[k + 4] * S]), tex: t }); } } return o; };
const outline = im => { const o = new Img(im.w, im.h); for (let y = 0; y < im.h; y++) for (let x = 0; x < im.w; x++) { const c = im.get(x, y); if (c[3] > 100) o.set(x, y, [c[0], c[1], c[2], 255]); else if ([[1, 0], [-1, 0], [0, 1], [0, -1]].some(([a, b]) => x + a >= 0 && y + b >= 0 && x + a < im.w && y + b < im.h && im.get(x + a, y + b)[3] > 100)) o.set(x, y, [16, 17, 20, 255]); } return o; };
const shot = (q, o = {}) => outline(render(q, { w: 64, h: 64, pad: 3, yaw: -90, pitch: 0, roll: 32, bg: null, ...o }));
const board = [], WEAR = 'Weaponscreativetab', P = '~/armes', all = {};
module.exports = { shot, quads, outline };

if (PLUS) plus(); else tex.save(mc.abs(`${A}textures/entities/gunsmith.png`));
for (const [id, s] of Object.entries(old(GUNS))) {
  const base = load(s.base), bones = { ...base.bones, ...(s.bones || {}) }, g = new Mesh(); trigger(g, bones); s.build(g, bones);
  const d = { meshes: Object.fromEntries(Object.entries(g.m).map(([k, v]) => [k, v.map(f3)])), bones, animations: base.animations }; mc.write(`${MESH}${id}.json`, JSON.stringify(d)); all[id] = d;
  const q = quads(d.meshes, tex, bones), im = shot(q); im.save(mc.abs(`${A}textures/item/${id}_icon.png`)); board.push([id, render(q, { w: 400, h: 200, yaw: -62, pitch: 12 })], [id, im]);
  const name = id.split('_').map(w => w[0].toUpperCase() + w.slice(1)).join(''), E = id.toUpperCase();
  mc.write(`${J}item/${name}Item.java`, `package net.mcreator.uranium.item;\n\nimport net.minecraft.world.item.Item;\n\n/** Code personnalise verrouille : tout est dans Glock17Item, les reglages dans Gun. */\npublic class ${name}Item extends Glock17Item {\n\tpublic ${name}Item(Item.Properties properties) {\n\t\tsuper(properties, Gun.${E});\n\t}\n}\n`);
  mc.write(`${A}items/${id}.json`, mc.read(`${A}items/ak47.json`).replace(/ak47/g, id).replace(/AK47/g, E)); mc.write(`${A}models/item/${id}.json`, mc.read(`${A}models/item/ak47.json`).replace(/ak47/g, id)); mc.write(`${A}models/item/${id}_icon.json`, mc.read(`${A}models/item/ak47_icon.json`).replace(/ak47/g, id));
  const def = JSON.parse(mc.read('elements/Ak47.mod.json')).definition; Object.assign(def, { texture: id + '_icon', name: s.title });
  mc.element(name, 'item', { reg: id, path: P, locked: true, def, files: [`${J}item/${name}Item.java`, `${A}models/item/${id}.json`, `${A}items/${id}.json`, `${A}models/item/${id}_icon.json`] });
  mc.lang(`item.uranium.${id}`, s.title); s.tip.forEach((t, i) => mc.lang(`item.uranium.${id}.description_${i}`, t)); mc.initItem(id, `register("${id}", ${name}Item::new)`); mc.tabbed(id, WEAR);
}
// ------------------------------------------------------------------ deuxieme serie : maillage, icone, fiche JSON, langue ; accessoires et munitions ; recettes et noeuds dans UraniumFirearms.java
function plus() {
  const { G, ATT, CAL, VAR, shape, animate } = SECONDS, FORCE = process.argv.includes('fiches'), one = (id, m) => mc.json(`${A}items/${id}.json`, { model: m }), plain = id => { mc.json(`${A}models/item/${id}.json`, { parent: 'item/generated', textures: { layer0: `uranium:item/${id}` } }); one(id, { type: 'minecraft:model', model: `uranium:item/${id}` }); }, name = (id, en, fr, tip) => { mc.lang(`item.uranium.${id}`, en, fr); if (tip) mc.lang(`item.uranium.${id}.description_0`, tip); };
  const put = (f, o) => { if (FORCE || !fs.existsSync(mc.abs(f))) mc.json(f, o); }, kits = a => ['ap', 'he', 'inc', 'op', ...(CAL[a] && CAL[a][5].includes('sub') ? ['sub'] : [])].map(k => 'kit_' + k);
  tex2.save(mc.abs(`${A}textures/entities/gunsmith2.png`));
  for (const [id, s] of Object.entries(G)) {
    const f = family(s), base = load(s.base), bones = { ...base.bones, ...(s.bones || {}) }, g = new Mesh(); NAMES = SECOND; trigger(g, bones); s.build(g, bones); NAMES = FIRST;
    const d = { meshes: Object.fromEntries(Object.entries(g.m).filter(([, v]) => v.length).map(([k, v]) => [k, v.map(f3)])), bones, animations: animate(base.animations, s.anim) }; mc.write(`${MESH}${id}.json`, JSON.stringify(d));
    const q = quads(d.meshes, tex2, bones), im = shot(q); im.save(mc.abs(`${A}textures/item/${id}_icon.png`)); board.push([id, render(q, { w: 400, h: 200, yaw: -62, pitch: 12 })], [id, im]);
    if (!fs.existsSync(mc.abs(`${A}items/${id}.json`))) mc.write(`${A}items/${id}.json`, mc.read(`${A}items/ak47.json`).replace(/ak47/g, id).replace(/AK47/g, id.toUpperCase())); mc.write(`${A}models/item/${id}.json`, mc.read(`${A}models/item/ak47.json`).replace(/ak47/g, id)); mc.write(`${A}models/item/${id}_icon.json`, mc.read(`${A}models/item/ak47_icon.json`).replace(/ak47/g, id));
    name(id, ...s.t);
    const [ammo, magazine, mode, cooldown, dmg, pellets, range, hip, aim, recoil] = s.s, r = JSON.parse(mc.read(`${D}guns/${s.base}.json`)).reload, bullets = ammo.startsWith('ammo_'), type = f.type || r.type, shells = type === 'shells', real = bullets && !['ammo_12g'].includes(ammo), z = Object.entries(d.meshes).flatMap(([, v]) => v.filter((_, i) => i % 8 === 2)), lo = Math.min(...z), hi = Math.max(...z);
    const can = { red_dot_sight: 1, vitrified_optic: 1, thermal_optic: 1, marksman_scope: !f.side, precision_scope: s.f === 'sniper' || s.f === 'rifle', silencer_9mm: f.side && real && ammo !== 'ammo_357', rifle_silencer: !f.side && real && ammo !== 'ammo_127', muzzle_brake: bullets, compensator: bullets, long_barrel: bullets && id !== 'sawed_off', match_barrel: bullets && id !== 'sawed_off', heavy_barrel: bullets && !f.side,
      extended_magazine: bullets && type === 'magazine' && magazine <= 60 && id !== 'bullpup_pdw', quick_magazine: bullets && type === 'magazine' && id !== 'bullpup_pdw', drum_magazine: s.base === 'ak47' && f.cls !== 'heavy' && bullets && mode === 'auto', skeleton_stock: f.side, heavy_stock: !f.side, tactical_stock: 1, vertical_grip: !f.side && !shells && s.f !== 'heavy', angled_grip: !f.side && !shells && s.f !== 'heavy', laser_grip: type !== 'break' && s.f !== 'heavy' && id !== 'lever_rifle', coolant_module: !shells && type !== 'break', overclock_module: mode === 'auto' || s.f === 'beam', isotope_module: !f.irradiate };
    put(`${D}guns/${id}.json`, { ammo, magazine, mode, burst: mode === 'burst' ? 3 : 1, cooldown, range, noise: f.noise ?? (s.f === 'mg' || s.f === 'sniper' ? 80 : 64), damage: { base: dmg, pellets, head: f.head, falloff_start: f.fall[0], falloff_min: f.fall[1], penetration: f.pen || 0 },
      spread: { hip, aim, sight: +(aim * .6).toFixed(4), bloom: f.bloom, bloom_max: f.max ?? 1, bloom_decay: .1, move: f.move, crouch: .75 }, recoil: { vertical: recoil, horizontal: f.h, recovery: f.back }, aim: { ticks: f.ticks, zoom: .75, scope: false }, reload: { ...r, type, rate: s.rate || 1 },
      projectile: f.speed ? { type: 'physical', speed: f.speed, gravity: f.gravity, radius: f.radius } : { type: 'hitscan', ...(f.radius ? { radius: f.radius } : {}) }, effect: f.effect || 'none', color: f.color || '#B45CFF', irradiate: !!f.irradiate,
      visual: { flash: f.flash, flash_color: f.color || '#ffd28a', smoke: f.smoke ?? 1, tracer: f.tracer, tracer_every: f.every || 1, casing: f.casing ?? (bullets ? ammo : ''), casing_on_reload: !!f.onReload || s.base === 'half_life_revolver', hide_empty: !!f.hideEmpty },
      sounds: { fire: id + '_fire', reload: id + '_reload', reload_empty: id + '_reload_empty' }, animations: { fire: 'fire', reload: 'reload', reload_empty: 'reload_empty' }, attachments: [...Object.keys(can).filter(k => can[k]), ...(bullets ? kits(ammo) : [])],
      sidearm: !!f.side, style: f.cls || 'rifle', view: { texture: 'gunsmith2', sight_y: s.sy, mount_y: f3((s.top ?? s.sy - 1.15) - 3), mount_z: f.mz ?? -4.5, aim_z: f.aimZ ?? .2, mid_z: f3((lo + hi) / 2 + .5), menu_z: f3(1.16 - .72 * (hi - lo)), arm: f.arm ?? (f.side ? 1 : 2.5), hip: f3(Math.max(0, Math.min(1.75, (hi * 16 - 8) / 13))) } }); // plus la crosse est longue, plus l'arme s'eloigne a la hanche
  }
  // accessoires neufs, et leur place sur les armes de la premiere serie (deduite de ce qu'elles acceptaient deja)
  const pa = new Mesh(); for (const [id, [en, fr, category, tip, stats, , , build]] of Object.entries(ATT)) { build(pa); const im = shot(quads(Object.fromEntries(Object.entries(pa.m).filter(([k]) => k === id || k === id + '_glow')), tex), { yaw: id.startsWith('kit_') ? 118 : id === 'thermal_optic' ? -24 : -58, pitch: 14, roll: 0 }); im.save(mc.abs(`${A}textures/item/${id}.png`)); board.push([id, im]); plain(id); name(id, en, fr, tip); put(`${D}attachments/${id}.json`, { category, ...stats }); }
  for (const f of fs.readdirSync(mc.abs(`${D}guns`)).filter(f => f.endsWith('.json') && !G[f.slice(0, -5)])) {
    const p = `${D}guns/${f}`, o = JSON.parse(mc.read(p)), has = x => o.attachments.includes(x), side = SIDEARM.includes(f.slice(0, -5)), shells = o.reload.type === 'shells', clip = o.reload.type === 'magazine', real = has('muzzle_brake'), add = { precision_scope: has('marksman_scope') && real, thermal_optic: has('red_dot_sight'), compensator: real, rifle_silencer: real && !side && o.ammo !== 'ammo_12g', match_barrel: real, heavy_barrel: real && !side, extended_magazine: real && clip && !has('extended_magazine_9mm') && o.magazine <= 60, quick_magazine: real && clip, tactical_stock: has('heavy_stock') || has('skeleton_stock'), laser_grip: has('vertical_grip') || side && clip, overclock_module: has('coolant_module') && (o.mode === 'auto' || o.ammo === 'energy_cell'), ...(o.ammo.startsWith('ammo_') ? Object.fromEntries(kits(o.ammo).map(k => [k, 1])) : {}) };
    o.attachments = [...o.attachments.filter(a => !ATT[a]), ...Object.keys(add).filter(k => add[k])]; mc.json(p, o);
  }
  // munitions : une icone par calibre et par variante, avec une pastille de couleur
  const AMMO = [], long = { ammo_9mm: '9 mm', ammo_762: '7.62', ammo_12g: '12 Gauge', energy_cell: 'Energy Cell' };
  for (const [id, [en, fr, form, make, tier, vars]] of Object.entries(CAL)) for (const v of [null, ...vars]) {
    if (!v && !make) continue; const reg = v ? `${id}_${v}` : id, m = new Mesh(), solo = ['grenade_40', 'rocket', 'energy_cell', 'tank_shell'].includes(id); shape(m.on('x'), form, v); const im = shot(quads(m.m, tex), { yaw: -50, pitch: 18, roll: solo ? 24 : 0 });
    if (v) { const c = hex(VAR[v][3]); for (let y = -7; y <= 7; y++) for (let x = -7; x <= 7; x++) { const r = Math.hypot(x, y); if (r <= 7) im.set(55 + x, 55 + y, [...(r > 5.4 ? [16, 17, 20] : c), 255]); } } im.save(mc.abs(`${A}textures/item/${reg}.png`)); board.push([reg, im]); plain(reg);
    const what = solo ? '' : id === 'ammo_12g' ? ' Shells' : ' Rounds', frWhat = solo ? fr || 'Cellule d\'énergie' : (id === 'ammo_12g' ? 'Cartouches de 12' : 'Balles ' + (fr || en.replace('.', ','))), tag = v && (id === 'ammo_12g' && v === 'ap' ? 'Slug' : id === 'ammo_12g' && v === 'inc' ? 'Dragon' : VAR[v][0]);
    name(reg, v ? (solo ? `${tag} ${en}` : `${en} ${tag}${what}`) : en + what, v ? `${frWhat} ${VAR[v][1]}${solo || v === 'du' ? '' : 's'}` : frWhat, v ? VAR[v][4] : solo ? (id === 'rocket' ? 'For the rocket launcher.' : 'For grenade launchers. Never breaks blocks.') : null);
    const n = solo ? 2 : 8; AMMO.push([reg, ...(v ? [n, `${n} ${id}, ${VAR[v][5]}`] : make), v ? ORDER[Math.max(ORDER.indexOf(tier), ORDER.indexOf(VAR[v][6]))] : tier, v ? `${en} ${tag}` : en + what.toLowerCase(), v ? VAR[v][4] : id === 'autocannon_round' ? 'For the autocannons of vehicles. Special variants are made from these at the gunsmith bench.' : 'Ammunition. Special variants are made from these at the gunsmith bench.']);
  }
  java(G, ATT, AMMO);
}
/** Ordre de l'arbre ; pour chaque systeme : colonne, ligne et largeur du pave, et le noeud qui l'ouvre. */
function java(G, ATT, AMMO) {
  const PLACE = { steel: ['METALS', 0, 39, 6, 'ar_bench'], thorium: ['THORIUM', 2, 39, 8, 'ar_receiver'], uranium: ['URANIUM', 0, 39, 12, 'enriched'], plastics: ['PLASTICS', 0, 39, 10, 'ar_polymer'], radium: ['RADIUM', 0, 39, 12, 'gate_radium'], polonium: ['POLONIUM', 0, 39, 6, 'po_ingot'], plutonium: ['PLUTONIUM', 6, 39, 6, 'pu_component'] }, esc = s => s.replace(/"/g, '\\"');
  const all = [...Object.entries(G).map(([id, s]) => ({ id, group: 'WEAPONS', n: 1, make: s.make, tier: s.tier, title: s.t[0], text: s.t[2] })), ...AMMO.map(([id, n, make, tier, title, text]) => ({ id, group: 'AMMO', n, make, tier, title, text })), ...Object.entries(ATT).map(([id, a]) => ({ id, group: 'PARTS', n: 1, make: a[5], tier: a[6], title: a[0], text: 'Attachment. ' + a[3] }))], nodes = [];
  for (const t of ORDER) { const [sys, c, r, w, root] = PLACE[t]; all.filter(x => x.tier === t).forEach((x, i) => nodes.push(`        bonus("fa_${x.id}", "${x.id}", "${esc(x.title)}", "${esc(x.text)}", ${c + i % w}, ${r + Math.floor(i / w)}, EQUIPEMENT, SYS_${sys}, "${root}");`)); }
  mc.write(`${J}UraniumFirearms.java`, `package net.mcreator.uranium;

import static net.mcreator.uranium.UraniumArmory.add;
import static net.mcreator.uranium.UraniumTechTree.TechTree.*;

import net.mcreator.uranium.UraniumArmory.Group;

/** Genere par « node tools/atelier/guns.js plus » : ne pas modifier a la main. Objets, recettes d'etabli et noeuds de la deuxieme serie d'armes. */
public final class UraniumFirearms {
    /** Munitions et accessoires : objets simples, enregistres par item/GunContent. Les armes, elles, viennent de l'enumeration Gun. */
    public static final String[] ITEMS = {
${[...AMMO.map(a => a[0]), ...Object.keys(ATT)].map(r => `"${r}"`).reduce((o, r, i) => o + (i % 8 ? ' ' : (i ? '\n' : '') + '            ') + r + ',', '')}
    };

    static void recipes() {
${all.map(x => `        add(Group.${x.group}, "${x.id}", ${x.n}, "${x.make}");`).join('\n')}
    }

    static void nodes() {
${nodes.join('\n')}
    }

    private UraniumFirearms() {}
}
`);
  mc.element('UraniumFirearms', 'code', { reg: 'uranium_firearms', locked: true, path: '~/armes', files: [`${J}UraniumFirearms.java`] });
  console.log(`${Object.keys(G).length} armes, ${AMMO.length} munitions, ${Object.keys(ATT).length} accessoires, ${nodes.length} noeuds`);
}

const pg = new Mesh(); for (const f of [...Object.values(PARTS), ...Object.values(SECONDS.ATT).map(a => a[7])]) f(pg); const parts = Object.fromEntries(Object.entries(pg.m).map(([k, v]) => [k, v.map(f3)]));
mc.write(`${MESH}parts.json`, JSON.stringify({ meshes: parts, bones: {}, animations: {} }));
const M2 = {}; for (const f of fs.readdirSync(mc.abs(MESH))) { const n = f.slice(0, -5); if (n !== 'parts' && n !== 'mounts') M2[n] = mounts(load(n), n); } mc.write(`${MESH}mounts.json`, JSON.stringify(M2));

// ------------------------------------------------------------------ objets : accessoires, materiaux, munitions, kits de peinture
const ACC = {
  marksman_scope: ['Marksman Scope', 'Optic. Full scope: strong zoom, no aimed spread.'], vitrified_optic: ['Vitrified Optic', 'Optic. Targets you aim at glow through walls.'], muzzle_brake: ['Muzzle Brake', 'Muzzle. Recoil -40%, but louder.'], long_barrel: ['Long Barrel', 'Muzzle. Damage +10%, range +35%, wider hip fire.'],
  drum_magazine: ['Drum Magazine', 'Magazine. +60% rounds, slower reload.'], skeleton_stock: ['Skeleton Stock', 'Stock for sidearms. Recoil -30%, tighter aim.'], heavy_stock: ['Weighted Stock', 'Stock. Recoil -45%, tighter aim, wider hip fire.'], vertical_grip: ['Vertical Grip', 'Grip. Hip fire spread -35%.'], angled_grip: ['Angled Grip', 'Grip. Recoil -15%, reload 20% faster.'],
  coolant_module: ['Coolant Module', 'Module. Fires 18% faster.'], isotope_module: ['Isotope Module', 'Module. Hits irradiate the target for 4 seconds.'],
};
for (const [id, [t, tip]] of Object.entries(old(ACC))) { const q = quads(Object.fromEntries(Object.entries(parts).filter(([k]) => k === id || k === id + '_glow')), tex); const im = shot(q, { yaw: id === 'vitrified_optic' ? -24 : -58, pitch: 14, roll: 0 }); im.save(mc.abs(`${A}textures/item/${id}.png`)); mc.item(id.split('_').map(w => w[0].toUpperCase() + w.slice(1)).join(''), t, { tab: WEAR, p: P + '/accessoires', stack: 1, tip: [tip] }); board.push([id, im]); }
const solid = f => { const g = new Mesh(); f(g.on('x')); return quads(g.m, tex); };
const MAT = {
  ordnance_steel: ['OrdnanceSteel', 'Ordnance Steel', 'Hardened with thorium. Barrels and receivers start here.', g => g.poly([[-5, 0], [5, 0], [4, 3], [-4, 3]], 5, 'gun', { b: .5 }).box(-1.4, 2.9, -2.4, 1.4, 3.1, 2.4, 'steel', .05)],
  rifled_barrel: ['RifledBarrel', 'Rifled Barrel', 'Bored on the bench, straight to a hair.', g => g.cyl(-10, 8, 1.2, 1.2, 'gun', { n: 14, ri: .7 }).cyl(-10.6, -8.6, 1.6, 1.6, 'steel', { n: 14, ri: .7 }).cyl(6, 9, 1.8, 1.8, 'park', { n: 14 })],
  receiver: ['Receiver', 'Receiver', 'The heart of a weapon: bolt, trigger group and frame.', g => { g.box(-1.4, 0, -6, 1.4, 4, 6, 'park', .4).box(-1.55, 1.2, -4, 1.55, 2.6, 1, 'steel', .15).poly([[2, .2], [5, .2], [6, -4], [3.4, -4]], 1.6, 'poly', { b: .3 }).box(-.4, -2.6, -3, .4, -2.2, 2, 'gun', .1); }],
  polymer_furniture: ['PolymerFurniture', 'Polymer Furniture', 'Grips, stocks and handguards, moulded from plastic.', g => g.poly([[-7, 1], [-1, .6], [-1, 3.4], [-7, 3.2]], 2.6, 'poly', { b: .4 }).poly([[1, 3], [7.6, 3.4], [7.6, -2], [6.6, -2.4], [3, .4], [1, .6]], 1.8, 'poly', { b: .4 })],
  precision_optics: ['PrecisionOptics', 'Precision Optics', 'Ground lenses in a brass cell.', g => { g.cyl(-2, 2, 2.8, 2.8, 'brass', { n: 20, ri: 2.3 }); g.cyl(-1.6, -1.5, 2.3, 2.3, 'cyan', { n: 20 }); }],
  slag_charge: ['SlagCharge', 'Slag Charge', 'Ammunition for the Slagthrower.', g => { g.cyl(-3, 3, 1.6, 1.6, 'rust', { axis: 'y', n: 14 }).cyl(2.8, 3.6, 1.8, 1.8, 'steel', { axis: 'y', n: 14 }).cyl(-3.6, -2.8, 1.8, 1.8, 'steel', { axis: 'y', n: 14 }).cyl(-1.2, 1.2, 1.66, 1.66, 'melt', { axis: 'y', n: 14 }); }],
  spore_shell: ['SporeShell', 'Spore Shell', 'Ammunition for the Blight Launcher.', g => { g.cyl(-3, 1.4, 1.5, 1.5, 'cap', { axis: 'y', n: 14 }).cyl(-3.8, -2.8, 1.7, 1.7, 'brass', { axis: 'y', n: 14 }).cyl(1.4, 3.6, 1.5, .3, 'lime', { axis: 'y', n: 14 }); }],
};
for (const [id, [n, t, tip, f]] of Object.entries(old(MAT))) { const im = shot(solid(f), { yaw: id === 'precision_optics' ? 148 : -50, pitch: 24, roll: 0 }); im.save(mc.abs(`${A}textures/item/${id}.png`)); const ammo = /charge|shell/.test(id); mc.item(n, t, { tab: WEAR, p: ammo ? P : P + '/materiaux', tip: [tip] }); board.push([id, im]); }
const KIT = { hazard: ['Hazard', '#d3a017', '#1b1c1f'], trinitite: ['Trinitite', '#2f8f5b', '#c9ffe0'], corium: ['Corium', '#2a201c', '#ff8a2a'], overgrown: ['Overgrown', '#7a2f6a', '#e8f5c0'] };
for (const [k, [t, a, b]] of Object.entries(old(KIT))) {
  const im = icon(['...kkkk.....', '...kaak.....', '..mmmmmm....', '.mhaaaaam...', '.mhabaaam.ww', '.mhaabaamwww', '.mhaaabam.ww', '.mhabaaam...', '.mhaabaam...', '.mhaaabam...', '..mmmmmm....'], { k: '#3a3f46', m: '#59626c', h: '#c4ccd2', a, b, w: b }); im.save(mc.abs(`${A}textures/item/paint_kit_${k}.png`));
  mc.item('PaintKit' + t, `Paint Kit: ${t}`, { reg: 'paint_kit_' + k, tab: WEAR, p: P + '/skins', stack: 16, rarity: 'UNCOMMON', tip: ['Cosmetic finish for any weapon.', 'Fit it from the weapon menu (V).'] }); board.push([k, im]);
}

// ------------------------------------------------------------------ sons : les enregistrements CC0 deja presents, a une autre hauteur
const sf = 'src/main/resources/assets/uranium_guns/sounds.json', snd = JSON.parse(mc.read(sf)), pit = (from, p) => from.sounds.map(x => ({ name: typeof x === 'string' ? x : x.name, pitch: p }));
for (const [id, s] of Object.entries(PLUS ? Object.fromEntries(Object.entries(SECONDS.G).map(([k, v]) => [k, { sound: v.snd, shells: JSON.parse(mc.read(`${D}guns/${k}.json`)).reload.type === 'shells' }])) : GUNS)) {
  const [f, p, r] = s.sound; snd[id + '_fire'] = { sounds: f === 'silenced' ? pit(snd.glock_fire_silenced, p) : f === 'slag' ? [{ name: 'minecraft:mob/blaze/breathe1', pitch: .6 }, { name: 'minecraft:mob/blaze/breathe2', pitch: .6 }] : pit(snd[f + '_fire'], p) };
  snd[id + '_reload'] = { sounds: pit(snd[r + '_reload'], .95) }; if (!s.shells && !['lead_slinger', 'blight_launcher'].includes(id)) snd[id + '_reload_empty'] = { sounds: pit(snd[r + '_reload_empty'] || snd[r + '_reload'], .95) };
}
mc.write(sf, JSON.stringify(snd));

mc.save();
for (const [id, d] of Object.entries(all)) { const z = Object.entries(d.meshes).flatMap(([n, v]) => v.filter((_, i) => i % 8 === 2)), lo = Math.min(...z), hi = Math.max(...z); console.log(`case ${id.toUpperCase()} -> midZ ${f3((lo + hi) / 2 + .5)} menuZ ${f3(1.16 - .72 * (hi - lo))} sight ${GUNS[id].sight} ; ${Object.values(d.meshes).reduce((n, v) => n + v.length / 32, 0)} faces ; ${JSON.stringify(M2[id])}`); }
if (OUT) sheet(board, OUT, { cols: 6, cell: 210 });
require('child_process').execFileSync(process.execPath, [__dirname + '/guns_data.js'], { stdio: 'inherit' }); // fiches JSON : cree celles qui manquent, controle les autres
