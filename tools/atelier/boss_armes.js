// Les dix armes laissees par les boss, en vrai volume (demande du 2026-12-30 : « refait leurs sfx et vfx ainsi que leurs models »). MCreator FERME.
// node tools/atelier/boss_armes.js                  ecrit maillages, image, icones, items et elements
// node tools/atelier/boss_armes.js vue.png [id...]  n'ecrit que la vue de controle (chaque arme de face et de trois quarts)
// Repere et outils : melee_fines.js (u le long de l'arme, v en travers, x l'epaisseur). Dessine en jeu par client/renderer/item/BossArmRenderer ; effets et sons : UraniumBossArms.java.
// Piece mobile : g.on(nom, pivot), et sa ligne dans MOVES. Une piece « glow_x » brille et suit la piece « x ».
const fs = require('fs'), MF = require('./melee_fines.js'), F = require('./facettes.js'), X = require('./armes_fines.js'), { Img, hex, mix, mul, h2, vn, fbm, clamp, cells } = require('./art.js');
const { alloy, band, glow, blk, st, V, S2, loft, box, plate, rod, disc, mir, wheel, bar } = MF.tools;

// ------------------------------------------------------------------ matieres : gros pixels, arete claire (k = 3)
const px = (f, q = 2) => (x, y, k) => f(Math.floor(x / q) * q, Math.floor(y / q) * q, k);
/** Croute de corium : plaques de basalte, fentes vertes encore chaudes. */
const crust = px((x, y, k) => { const [e, id] = cells(x / 30, y / 30, 31); let c = mul(mix(hex('#14110e'), hex('#372e26'), st(.6 * id + .4 * vn(x / 11, y / 11, 32), 5)), .92 + .16 * blk(x, y, 33)); if (k === 3) c = mix(c, hex('#6b5b46'), .22 + .3 * vn(x / 14, y / 14, 34)); if (e < .075) c = mix(hex('#5f9c18'), hex('#e6ff9c'), clamp(1 - e / .075) ** 1.4); else if (e < .13) c = mix(c, hex('#31500f'), .6); return c; });
/** Bakelite marbree et vernie. */
const bakelite = px((x, y, k) => { const w = fbm(x / 20 + 1.6 * vn(x / 26, y / 26, 41), y / 13, 42); let c = mix(hex('#210d08'), hex('#8c3d18'), st(w * 1.25 - .1, 6)); if (w > .62) c = mix(c, hex('#d07a34'), .45); if (vn(x / 40, y / 5, 43) > .8) c = mix(c, hex('#f0c090'), .22); return k === 3 ? mix(c, hex('#f2b478'), .42) : c; });
/** Bronze mange par le vert-de-gris. */
const verdi = px((x, y, k) => { const w = fbm(x / 15, y / 15, 51), c = w > .5 ? mix(hex('#2d7466'), hex('#66c2a8'), st((w - .5) * 3, 4)) : mix(hex('#4f3a18'), hex('#8f6b2c'), st(w * 1.9, 4)); return k === 3 ? mix(c, hex('#ffe2a0'), blk(x, y, 52) > .35 ? .6 : .2) : mul(c, .9 + .2 * blk(x, y, 53)); });
/** Le vide : noir violace, etoiles rares. */
const voidm = (x, y, k) => { let c = mix(hex('#07050e'), hex('#1b1232'), st(fbm(x / 26, y / 26, 61) * 1.3 - .15, 5)); const h = h2(x >> 1, y >> 1, 62); if (h > .991) c = hex(['#ffffff', '#ffe2a0', '#9fd8ff', '#d8b0ff'][Math.floor(h2(x >> 1, y >> 1, 63) * 4)]); return k === 3 ? mix(c, hex('#7a58d8'), .3 + .3 * st(vn(x / 16, y / 16, 64), 4)) : c; };
/** Acetate orange : transparent, plus clair au coeur. */
const acetate = px((x, y, k) => { let c = mix(hex('#a83208'), hex('#ff8a26'), st(.65 * vn(x / 46, y / 6, 71) + .35 * vn(x / 12, y / 12, 72), 6)); if (vn(x / 60, y / 3, 73) > .84) c = mix(c, hex('#ffe0a8'), .5); return k === 3 ? mix(c, hex('#ffd9a0'), .5) : c; });
const bone = px((x, y, k) => { let c = mix(hex('#8f8268'), hex('#e6dcc2'), st(.5 * vn(x / 18, y / 7, 81) + .5 * vn(x / 6, y / 6, 82), 5)); if (blk(x, y, 83) > .95) c = hex('#5b4e3a'); return k === 3 ? mix(c, hex('#fffbe8'), .5) : c; });
/** Beryllium tourne : cercles d'usinage. */
const beryl = px((x, y, k) => { const c = mul(mix(hex('#5f6872'), hex('#a7b2bb'), st(.45 + .35 * Math.sin(y / 2.6) + .2 * vn(x / 20, y / 20, 91), 5)), .94 + .12 * blk(x, y, 92)); return k === 3 ? mix(c, hex('#eefaff'), .6) : c; });
/** Acier bleu de Donar : martele. */
const tstone = px((x, y, k) => { const [e, id] = cells(x / 11, y / 11, 101); let c = mul(mix(hex('#16243a'), hex('#3a5d8c'), st(.6 * id + .4 * vn(x / 30, y / 30, 102), 5)), e < .1 ? .8 : 1); return k === 3 ? mix(c, hex('#c8e6ff'), blk(x, y, 103) > .3 ? .6 : .25) : c; });
const SOLID = {
  crust, gun: alloy('#181d26', '#3b4450', '#93a0ad', 2), steel: alloy('#77828d', '#b9c3cc', '#ffffff', 3), brass: alloy('#6b4818', '#bd8d3c', '#ffe6a4', 4, .24), leather: band('#46301f', '#2b1b12', 5, 5), tstone, copper: alloy('#74371a', '#c8713a', '#ffc796', 7, .22),
  porcelain: px((x, y, k) => { const [e] = cells(x / 26, y / 26, 111); let c = mix(hex('#c6c0b0'), hex('#f2eee2'), st(vn(x / 18, y / 18, 112) * 1.2, 4)); if (e < .02) c = mul(c, .84); return k === 3 ? hex('#ffffff') : c; }), bakelite, verdi, obsid: alloy('#0f0918', '#30204e', '#cba6ff', 12, .2), silk: band('#5a2c80', '#3a1a56', 4, 13), acetate, beryl, gold: alloy('#9c6a12', '#ecbc48', '#fff8d0', 15, .18),
  ivory: alloy('#cfc7b6', '#fbf7ec', '#ffffff', 16, .08), void: voidm, bone,
};
const GLOW = { lime: glow('#5ed010', '#e2ff9a', 1), cobalt: glow('#1f84ff', '#c4ecff', 2), amber: glow('#ff8810', '#ffdc84', 3), mint: glow('#10c890', '#bcffe6', 4), violet: glow('#7a36ff', '#e2c0ff', 5), dawn: glow('#ffcc6a', '#fff8e2', 6), ember: glow('#ff4a08', '#ffc868', 7), rose: glow('#ff2c7c', '#ffb8d8', 8) };
const ATLAS = new F.Atlas(SOLID, GLOW);
class Forge extends F.Mesh { constructor() { super(ATLAS, 8); } get f() { return this.on('frame'); } get g() { return this.on('glow_frame'); } }

// ------------------------------------------------------------------ outils de plus : at(u, v, x) : un point ; axis : l'axe autour duquel l'anneau est rond
const at = (u, v = 0, x = 0) => [x, v, -u], AX = { x: 0, v: 1, u: 2 }, turn = (axis, d) => { const r = [0, 0, 0]; r[AX[axis]] = d; return r; };
const hoop = (g, u, R, a, b, m, { axis = 'u', n = 18, v = 0, x = 0, skip = () => 0 } = {}) => { const L = 2 * (R + a / 2) * Math.tan(Math.PI / n) + .02; for (let i = 0; i < n; i++) if (!skip(i)) g.at(at(u, v, x), turn(axis, i * 360 / n), h => axis === 'u' ? h.box(-L / 2, R - a / 2, -b / 2, L / 2, R + a / 2, b / 2, m, .1) : axis === 'x' ? h.box(-b / 2, R - a / 2, -L / 2, b / 2, R + a / 2, L / 2, m, .1) : h.box(R - a / 2, -b / 2, -L / 2, R + a / 2, b / 2, L / 2, m, .1)); return g; };
/** Pointes en etoile autour d'un axe. */
const rays = (g, u, R, len, w, m, { axis = 'x', n = 8, v = 0, x = 0, a0 = 0, sides = 4 } = {}) => { for (let i = 0; i < n; i++) g.at(at(u, v, x), turn(axis, a0 + i * 360 / n), h => h.cyl(R, R + (typeof len === 'function' ? len(i) : len), w, .02, m, { axis: 'y', n: sides })); return g; };
/** Boule lisse ; from et to, de -1 a 1 : une calotte seulement. */
const ball = (g, u, R, m, { v = 0, x = 0, n = 12, k = 6, from = -1, to = 1 } = {}) => { const a0 = Math.asin(from), a1 = Math.asin(to), P = (i, j) => { const a = a0 + (a1 - a0) * i / k, b = 2 * Math.PI * j / n, r = Math.cos(a) * R; return [x + Math.sin(b) * r, v + Math.cos(b) * r, -u - Math.sin(a) * R]; }; for (let i = 0; i < k; i++) for (let j = 0; j < n; j++) { const q = [P(i, j), P(i, j + 1), P(i + 1, j + 1), P(i + 1, j)], c = [0, 1, 2].map(d => (q[0][d] + q[1][d] + q[2][d] + q[3][d]) / 4); g.out(q.filter((p, d) => Math.hypot(...p.map((e, z) => e - q[(d + 3) % 4][z])) > 1e-4), [c[0] - x, c[1] - v, c[2] + u], m); } return g; };
/** Cristal : prisme et pointe, le long de +u avant rotation. */
const gem = (g, p, r, w, len, m, n = 5) => g.at(p, r, h => h.cyl(-len, -len * .55, .02, w, m, { n }).cyl(-len * .55, 0, w, w * .75, m, { n }));
/** Trait pose sur les deux faces d'une lame d'epaisseur t. */
const vein = (g, P, w, t, m) => { for (let i = 0; i < P.length - 1; i++) { const [a, b] = [P[i], P[i + 1]], L = Math.hypot(b[0] - a[0], b[1] - a[1]) || 1, n = [-(b[1] - a[1]) / L * w / 2, (b[0] - a[0]) / L * w / 2]; for (const s of S2) g.out([V(s * t / 2, a[1] - n[1], a[0] - n[0]), V(s * t / 2, a[1] + n[1], a[0] + n[0]), V(s * t / 2, b[1] + n[1], b[0] + n[0]), V(s * t / 2, b[1] - n[1], b[0] - n[0])], [s, 0, 0], m); } return g; };
const fan = (u, v, r0, r1, a0, a1, n = 4) => { const p = (r, a) => [u + Math.sin(a / 57.2958) * r, v + Math.cos(a / 57.2958) * r], o = []; for (let i = 0; i <= n; i++) o.push(p(r1, a0 + (a1 - a0) * i / n)); for (let i = n; i >= 0; i--) o.push(p(r0, a0 + (a1 - a0) * i / n)); return o; };
/** Croissant : disque de rayon R moins un disque de rayon r decale de d vers +u. */
const moon = (u, v, R, r, d, n = 9) => { const q = (d * d + R * R - r * r) / (2 * d), A = Math.acos(q / R), B = Math.acos((q - d) / r), o = []; for (let i = 0; i <= n; i++) { const a = A + (2 * Math.PI - 2 * A) * i / n; o.push([u + Math.cos(a) * R, v + Math.sin(a) * R]); } for (let i = 1; i < n; i++) { const a = 2 * Math.PI - B - (2 * Math.PI - 2 * B) * i / n; o.push([u + d + Math.cos(a) * r, v + Math.sin(a) * r]); } return o; };
/** Moitie de lame : dos vers le milieu (inn), tranchant dehors (out). s : le cote. */
const half = (g, s, T, m, e = 1.7) => loft(g, T.map(({ u, inn, out, t }) => s > 0 ? { u, lo: inn, hi: out, t, e0: .25, s0: t * .36, e1: Math.min(e, (out - inn) * .8), s1: .04 } : { u, lo: -out, hi: -inn, t, e1: .25, s1: t * .36, e0: Math.min(e, (out - inn) * .8), s0: .04 }), m);
const grip = (g, a, b, r, m, core = 'gun', step = 1.1) => { rod(g, a, b, r * .82, core); for (let u = a + .15; u < b - .5; u += step) rod(g, u, u + step * .74, r, m, { n: 10 }); return g; };
const rings = (g, L, r, m, w = .35) => { for (const u of L) rod(g, u - w, u + w, r, m, { n: 12 }); return g; };

const ARMS = {}, MOVES = {}, HAND = {};

// ------------------------------------------------------------------ Vaelkor : deux moities de croute de corium tenues par des agrafes, un coeur en fusion, une pointe brisee qui flotte
HAND.vaelkor_greatsword = [1.6, 4.4];
MOVES.vaelkor_greatsword = { tip: { bob: .35, rate: 1.7 }, chipa: { bob: .5, rate: 1.3, phase: 1, swing: 9 }, chipb: { bob: .45, rate: 1.5, phase: 3, swing: -11 }, chipc: { bob: .4, rate: 1.1, phase: 4.4, swing: 8 } };
ARMS.vaelkor_greatsword = g => {
  grip(g.f, -.8, 9.4, 1.25, 'leather'); rings(g, [-.6, 4.3, 9], 1.45, 'brass');
  disc(g, -3.4, 0, 2.7, 1.5, 'gun', 16); hoop(g, -3.4, 2.7, .5, 2, 'brass', { axis: 'x', n: 16 }); for (let i = 0; i < 3; i++) plate(g.g, fan(-3.4, 0, .95, 2.15, 60 + i * 120, 120 + i * 120), 1.75, 'lime', 0); disc(g, -3.4, 0, .5, 1.8, 'lime', 8);
  // garde : bloc de reacteur, cornes, deux barres de controle
  box(g.f, 9.8, 13, -3.4, 3.4, 3.8, 'gun', .55); disc(g, 11.4, 0, 2, 4.5, 'brass', 6); disc(g.g, 11.4, 0, 1.25, 4.8, 'lime', 8); disc(g.f, 11.4, 0, .5, 5, 'gun', 6);
  for (const s of S2) { plate(g.f, [[10.2, s * 3], [9, s * 6.6], [10.2, s * 9.2], [14.6, s * 10.8], [12.8, s * 8], [12.6, s * 3]], 2.5, 'gun', .45); plate(g, [[10.6, s * 3.6], [9.9, s * 6.4], [10.6, s * 7.6], [11.6, s * 6.4], [11.8, s * 3.6]], 2.9, 'brass', .2); rod(g, 8.4, 17.4, .85, 'steel', { v: s * 5.7 }); for (const u of [9.1, 12.9, 16.8]) rod(g, u - .45, u + .45, 1.15, 'brass', { v: s * 5.7 }); rod(g.g, 14, 16, .95, 'lime', { v: s * 5.7 }); }
  // lame : cinq plaques par cote, le corium luit dans les joints
  const U = [13.2, 17.6, 22, 26.6, 31, 35], W = [3.6, 5.1, 4.4, 5.3, 4.6, 3.2], I = [.8, .55, .95, .6, .85, .55]; loft(g.g, [{ u: 13, lo: -.85, hi: .85, t: 1.5 }, { u: 35.4, lo: -.7, hi: .7, t: 1.3 }], 'lime');
  for (let i = 0; i < 5; i++) { const a = U[i] + .16, b = U[i + 1] - .16, m = (a + b) / 2; for (const s of S2) { const k = (h2(i, s + 3, 5) - .5) * .9; half(g.f, s, [{ u: a, inn: I[i], out: W[i] - .25 + k, t: 2.5 }, { u: m - .9 * s, inn: I[i] + .35, out: W[i] * .5 + W[i + 1] * .5 + .45 + k, t: 2.7 }, { u: b, inn: I[i + 1], out: W[i + 1] - .35 + k, t: 2.5 }], 'crust', 2); } if (i) box(g.g, U[i] - .3, U[i] + .3, -W[i] * .82, W[i] * .82, 1.3, 'lime', 0); }
  for (const u of [19.6, 24.4, 29]) { box(g.f, u - .55, u + .55, -2.1, 2.1, 3.3, 'gun', .2); for (const v of [-1.5, 1.5]) g.cyl(-1.85, 1.85, .32, .32, 'steel', { axis: 'x', cx: -u, cy: v, n: 6 }); }
  // pointe et eclats
  g.on('tip', at(37)); half(g, 1, [{ u: 35.5, inn: .5, out: 3, t: 2.3 }, { u: 38, inn: .3, out: 1.9, t: 1.8 }, { u: 41, inn: .02, out: .3, t: .5 }], 'crust', 1.6); half(g, -1, [{ u: 35.5, inn: .5, out: 2.7, t: 2.3 }, { u: 37.4, inn: .3, out: 2, t: 1.8 }, { u: 40.2, inn: .02, out: .3, t: .6 }], 'crust', 1.6); loft(g.on('glow_tip', at(37)), [{ u: 35.6, lo: -.55, hi: .55, t: 1.2 }, { u: 40, lo: -.1, hi: .1, t: .5 }], 'lime');
  g.on('chipa', at(33.6, 6)); plate(g, [[32, 5.5], [33.8, 5.2], [35, 6.2], [33.6, 7.2], [32.2, 6.6]], 1.3, 'crust', .35); g.on('chipb', at(27.4, -7)); plate(g, [[26.2, -6.2], [28.2, -6.3], [28.8, -7.4], [27, -7.8]], 1.2, 'crust', .3); g.on('chipc', at(38.6, -3.6)); plate(g, [[37.8, -3], [39.4, -3.2], [39.2, -4.4], [38, -4.1]], 1, 'crust', .28);
};

// ------------------------------------------------------------------ Donar : un tokamak en guise de tete, bobines de cuivre, isolateurs, foudre entre les deux paratonnerres
HAND.donar_hammer = [1.4, 7];
MOVES.donar_hammer = { rotor: { axis: 'x', spin: 210 }, arca: { flick: [5, 0] }, arcb: { flick: [5, 2] }, arcc: { flick: [5, 3] }, arcd: { flick: [7, 1] }, arce: { flick: [7, 4] } };
ARMS.donar_hammer = g => {
  const H = 29.4; rod(g.f, -2.6, 23, .95, 'gun'); grip(g, 1, 10, 1.25, 'leather'); rings(g, [.6, 10.4, 16.6, 22], 1.6, 'copper', .5); for (const u of [12.4, 13.4, 14.4]) rod(g.g, u - .22, u + .22, 1.1, 'cobalt', { n: 12 }); for (let u = 17.4; u < 21.4; u += .8) rod(g.f, u, u + .56, 1.35, 'copper', { n: 12 });
  for (let i = 0; i < 3; i++) rod(g, -3.4 - i * 1.3, -2.5 - i * 1.3, 1.9 - i * .4, 'porcelain', { r1: 2.1 - i * .4, n: 14 }); rod(g, -9.6, -6.2, .06, 'copper', { r1: .6 });
  // bloc central et fenetre a plasma
  box(g, 24, 34.8, -4.4, 4.4, 6.4, 'tstone', .8); box(g, 22.4, 24.4, -2.4, 2.4, 4.4, 'gun', .4); disc(g.g, H, 0, 3.2, 6.7, 'cobalt', 18); for (const s of S2) { hoop(g.f, H, 3.75, 1.1, .9, 'copper', { axis: 'x', n: 16, x: s * 3.4 }); for (const [u, v] of [[25.4, 3.2], [25.4, -3.2], [33.4, 3.2], [33.4, -3.2]]) g.cyl(...(s > 0 ? [3.1, 3.6] : [-3.6, -3.1]), .55, .45, 'steel', { axis: 'x', cx: -u, cy: v, n: 6 }); }
  g.on('rotor', at(H)); for (const s of S2) { g.cyl(s > 0 ? 3.3 : -4.2, s > 0 ? 4.2 : -3.3, .95, .95, 'gun', { axis: 'x', cx: -H, n: 8 }); for (let i = 0; i < 5; i++) g.at(at(H, 0, s * 3.6), [i * 72, 0, 0], h => h.box(-.28, .6, -.42, .28, 3.3, .42, 'steel', .12)); }
  // les deux masses
  for (const s of S2) { const y = (a, b) => s > 0 ? [a, b] : [-b, -a], oct = (x, z, c) => [[-x + c, -z], [x - c, -z], [x, -z + c], [x, z - c], [x - c, z], [-x + c, z], [-x, z - c], [-x, -z + c]].map(([a, b]) => [a, b - H]); g.f.cyl(...y(4.2, 7.6), 3.2, 3.2, 'gun', { axis: 'y', cy: -H, n: 12 }); for (let i = 0; i < 4; i++) g.cyl(...y(4.5 + i * .78, 5.05 + i * .78), 4.35, 4.35, 'copper', { axis: 'y', cy: -H, n: 16 }); g.g.cyl(...y(4.4, 7.5), 3.75, 3.75, 'cobalt', { axis: 'y', cy: -H, n: 14, open: true });
    g.f.prism(oct(3.9, 6.2, 1.6), 'y', ...y(7.5, 12.2), 'tstone', { b: .6 }).prism(oct(4.25, 6.55, 1.7), 'y', ...y(8.3, 9), 'steel', { b: .2 }).prism(oct(3.3, 5.4, 1.4), 'y', ...y(12, 13.2), 'steel', { b: .4 }).cyl(...y(13, 13.7), 1.5, 1.2, 'copper', { axis: 'y', cy: -H, n: 8 });
    const R = s > 0 ? [[[26, 10], [32.8, 10]], [[31.4, 10], [30, 11.4], [28.4, 10]]] : [[[26, -10.6], [32.8, -10.6]], [[31, -9.4], [32.8, -10.6], [31, -11.8]]]; for (const P of R) vein(g.g, P, .42, 7.95, 'cobalt'); }
  // paratonnerres et arcs
  for (const s of S2) { for (let i = 0; i < 3; i++) rod(g.f, 34.6 + i * .8, 35.2 + i * .8, 1.15 - i * .15, 'porcelain', { v: s * 2.9, n: 12 }); rod(g, 34.6, 39.6, .32, 'copper', { v: s * 2.9 }); ball(g, 40, .8, 'brass', { v: s * 2.9, n: 8, k: 4 }); }
  const arc = (n, P, m = 'cobalt') => bar(g.on('glow_' + n, at(H)), P, .26, m, .26); arc('arca', [[40, -2.9], [42, -1.7], [41, -.6], [42.6, .7], [41.4, 1.7], [40, 2.9]]); arc('arcb', [[40, -2.9], [40.4, -1.4], [41.8, -.5], [40.6, .8], [41.6, 2], [40, 2.9]]); arc('arcc', [[40, -2.9], [41.4, -2.2], [40.2, -.9], [41.4, .2], [40.2, 1.4], [40, 2.9]]);
  g.at(at(0, 0, 4.4), [0, 0, 0], h => { arc('arcd', [[26, -4], [27.4, -2.4], [26.6, -.8], [28, .6], [27, 2.4], [28, 4]]); arc('arce', [[33, 4], [31.8, 2.6], [32.8, 1], [31.4, -.4], [32.4, -2.2], [31, -4]]); });
};

// ------------------------------------------------------------------ Bakel : une presse a injecter, deux plateaux qui ecrasent la resine, un manometre
HAND.polymer_maul = [1.5, 6.4];
MOVES.polymer_maul = { ramr: { axis: 'v', bob: -.55, rate: 2.2 }, raml: { axis: 'v', bob: .55, rate: 2.2 }, needle: { axis: 'x', swing: 62, rate: 2.2 }, valve: { axis: 'u', spin: 50 }, dripa: { bob: .7, rate: 1.4 }, dripb: { bob: .55, rate: 1.1, phase: 2 }, dripc: { bob: .45, rate: 1.7, phase: 4 } };
ARMS.polymer_maul = g => {
  const H = 28.6; rod(g.f, -2.4, 23, 1.15, 'bakelite', { n: 10 }); grip(g, .2, 6, 1.4, 'leather', 'bakelite'); rings(g, [-.2, 6.4, 13, 20.6], 1.65, 'brass', .45); rod(g, -4.6, -2.4, 2, 'brass', { n: 6 }); rod(g, -5.2, -4.5, 1.2, 'gun', { n: 8 });
  for (const x of S2) rod(g, 7, 22.6, .34, 'copper', { x: x * 1.35, n: 6 }); // conduites
  box(g, 21.2, 24.4, -2.6, 2.6, 5.4, 'gun', .5); box(g, 24, 33.2, -2.5, 2.5, 6.6, 'gun', .6); for (const s of S2) { const y = (a, b) => s > 0 ? [a, b] : [-b, -a]; for (let i = 0; i < 4; i++) box(g, 24.6 + i * 2.1, 25.7 + i * 2.1, s * 2.2, s * 2.9, 6.9, i % 2 ? 'gun' : 'brass', .1); for (const x of S2) for (const u of [H - 3.4, H + 3.4]) g.cyl(...y(2, 9.4), .62, .62, 'steel', { axis: 'y', cx: x * 2.3, cy: -u, n: 8 }).cyl(...y(2.4, 3.4), .95, .95, 'brass', { axis: 'y', cx: x * 2.3, cy: -u, n: 8 }); g.g.cyl(...y(2.4, 7.4), 2.9, 3.5, 'amber', { axis: 'y', cy: -H, n: 12, open: true }); }
  // manometre des deux cotes, clapet dessus
  disc(g.f, H, 0, 2.3, 7.4, 'brass', 16); disc(g, H, 0, 1.85, 7.7, 'porcelain', 16); for (let i = 0; i < 7; i++) for (const s of S2) g.at(at(H, 0, s * 3.88), [-120 + i * 40, 0, 0], h => h.box(-.05, 1.2, -.12, .05, 1.7, .12, i > 4 ? 'bakelite' : 'gun', 0)); g.on('needle', at(H)); for (const s of S2) g.box(s > 0 ? 3.86 : -4.06, -.14, -H - 1.5, s > 0 ? 4.06 : -3.86, .14, -H + .4, 'gun', 0); disc(g, H, 0, .36, 8.3, 'brass', 8);
  rod(g.f, 33, 35.4, .8, 'copper', { n: 8 }); rings(g, [33.8], 1.15, 'brass', .3); g.on('valve', at(35.8)); hoop(g, 35.8, 1.9, .42, .42, 'bakelite', { n: 12 }); for (let i = 0; i < 4; i++) g.at(at(35.8), [0, 0, i * 90], h => h.box(-.16, 0, -.16, .16, 1.9, .16, 'steel', 0)); rod(g, 35.3, 36.3, .45, 'brass', { n: 6 });
  // plateaux : hexagones epais, crampons
  for (const s of S2) { const y = (a, b) => s > 0 ? [a, b] : [-b, -a], hex6 = r => Array.from({ length: 6 }, (_, i) => { const a = i * Math.PI / 3; return [Math.sin(a) * r * .9, Math.cos(a) * r - H]; }); g.on(s > 0 ? 'ramr' : 'raml', at(H)).prism(hex6(6.5), 'y', ...y(7.6, 11.6), 'bakelite', { b: .7 }).prism(hex6(6.9), 'y', ...y(8.6, 9.5), 'brass', { b: .2 }).prism(hex6(5.6), 'y', ...y(11.4, 12.7), 'steel', { b: .4 }); for (let i = 0; i < 7; i++) { const a = i * Math.PI / 3, r = i < 6 ? 3.1 : 0; g.cyl(...y(12.5, 13.4), 1, .8, 'gun', { axis: 'y', cx: Math.sin(a) * r, cy: Math.cos(a) * r - H, n: 6 }); } for (const x of S2) for (const u of [H - 3.4, H + 3.4]) g.cyl(...y(6.8, 7.8), 1, 1, 'gun', { axis: 'y', cx: x * 2.3, cy: -u, n: 8 }); g.on('glow_' + (s > 0 ? 'ramr' : 'raml'), at(H)).cyl(...y(6.8, 7.7), 3.9, 4.4, 'amber', { axis: 'y', cy: -H, n: 12 }); }
  const drip = (n, u, v, l, r) => { g.on('glow_' + n, at(u, v)); rod(g, u - l, u + 1, r * .55, 'amber', { v, r1: r * 1.3, n: 8 }); ball(g, u - l, r, 'amber', { v, n: 8, k: 4 }); }; drip('dripa', 24.6, 6.2, 2.6, .55); drip('dripb', 24.4, -5, 1.7, .5); drip('dripc', 24.8, 4.4, 1.1, .4);
};

// ------------------------------------------------------------------ Orlogar : la grande aiguille d'une horloge arretee, son cadran en garde, un echappement qui bat
HAND.minute_hand = [1.4, 5];
MOVES.minute_hand = { gear: { axis: 'x', tick: 15 }, gearb: { axis: 'x', tick: -30 }, gearc: { axis: 'x', tick: -30 }, hour: { axis: 'x', tick: 1 }, minute: { axis: 'x', tick: 12 }, escape: { axis: 'x', tick: 45 }, bell: { axis: 'x', swing: 13, rate: 3.14159 } };
ARMS.minute_hand = g => {
  const D = 12.4; grip(g.f, .6, 7.6, 1.15, 'leather', 'verdi'); rings(g, [.4, 7.8], 1.5, 'brass', .4); plate(g, moon(-2.6, 0, 2.9, 2.3, 1.5), 1.5, 'brass', .3); disc(g, -1.6, 0, .75, 1.9, 'verdi', 10); disc(g.g, -1.6, 0, .4, 2.1, 'mint', 8); rod(g.f, -5.6, .6, .36, 'brass');
  g.on('bell', at(-5.4)); rod(g, -6.6, -5.4, .16, 'gun'); rod(g, -9.4, -6.4, 1.5, 'brass', { r1: .55, n: 12 }); rod(g, -9.8, -9.3, 1.75, 'brass', { r1: 1.55, n: 12 }); ball(g, -10, .45, 'gun', { n: 6, k: 4 });
  // garde : roues dentees, cadran, aiguilles
  const cog = (n, u, v, R, T, m) => { g.on(n, at(u, v)); hoop(g, u, R - .5, 1, 1, m, { axis: 'x', n: 20, v }); for (let i = 0; i < T; i++) g.at(at(u, v), [i * 360 / T, 0, 0], h => h.box(-.42, R - .1, -.42, .42, R + .85, .42, m, .1)); for (let i = 0; i < 4; i++) g.at(at(u, v), [i * 90 + 20, 0, 0], h => h.box(-.3, .2, -.38, .3, R - .8, .38, m, .1)); }; cog('gear', D, 0, 5.1, 24, 'brass'); cog('gearb', D - 1.6, 8, 2.3, 12, 'copper'); cog('gearc', D - 1.6, -8, 2.3, 12, 'copper'); for (const s of S2) { disc(g.f, D - 1.6, s * 8, .75, 2.6, 'gun', 8); plate(g, [[D - 3.4, s * 1.6], [D - 4.2, s * 5.4], [D - 2.6, s * 9], [D - .6, s * 9], [D - 2.4, s * 5.4], [D - 1.6, s * 2.4]], 2.1, 'verdi', .3); }
  disc(g.f, D, 0, 4.2, 2.3, 'verdi', 20); disc(g, D, 0, 3.55, 2.7, 'porcelain', 20); for (const s of S2) { hoop(g, D, 4, .55, .5, 'brass', { axis: 'x', n: 20, x: s * 1.25 }); for (let i = 0; i < 12; i++) g.at(at(D, 0, s * 1.4), [i * 30, 0, 0], h => h.box(-.05, i % 3 ? 2.75 : 2.35, -.13, .05, 3.25, .13, 'gun', 0)); } for (const s of S2) hoop(g.g, D, 3.62, .14, .1, 'mint', { axis: 'x', n: 20, x: s * 1.42 });
  for (const [n, l, w, x, a] of [['hour', 1.8, .26, 1.5, 55], ['minute', 2.8, .16, 1.66, -40]]) { g.on(n, at(D)); for (const s of S2) g.at(at(D, 0, s * x), [a, 0, 0], h => h.box(-.07, -.6, -w, .07, l, w, 'gun', 0)); } disc(g.f, D, 0, .45, 3.7, 'gold', 8);
  // lame : tige, lune ajouree, pointe
  box(g, 16, 18.4, -1.9, 1.9, 2.5, 'brass', .45); disc(g.g, 17.2, 0, .7, 2.8, 'mint', 8); const B = (T, m) => loft(g.f, T.map(([u, w, t]) => ({ u, lo: -w, hi: w, t, e0: w * .6, e1: w * .6 })), m); B([[18.2, 1.3, 1.5], [21, 1.5, 1.5], [25, 1.9, 1.5]], 'verdi'); for (const s of S2) plate(g, [[18.4, s * 1.2], [19.4, s * 3.4], [21, s * 3.9], [20.6, s * 2.4], [22, s * 1.4]], 1.1, 'brass', .25);
  hoop(g, 27.4, 2.9, 1.3, 1.6, 'verdi', { axis: 'x', n: 18 }); hoop(g, 27.4, 3.7, .5, 1, 'brass', { axis: 'x', n: 18 }); hoop(g.g, 27.4, 2.15, .3, 1.7, 'mint', { axis: 'x', n: 16 }); g.on('escape', at(27.4)); disc(g, 27.4, 0, 1, .9, 'gold', 10); for (let i = 0; i < 8; i++) g.at(at(27.4), [i * 45, 0, 0], h => h.prism([[-.35, .8], [.35, .8], [.55, 1.75]].map(([a, b]) => [a, b]), 'x', -.4, .4, 'gold', { b: 0 })); disc(g, 27.4, 0, .4, 1.5, 'gun', 6);
  B([[30, 1.6, 1.5], [31.4, 2.3, 1.5], [36, 1.2, 1.2], [41.4, .05, .3]], 'verdi'); vein(g.g, [[18.6, 0], [24.4, 0]], .45, 1.66, 'mint'); vein(g, [[30.6, 0], [38.6, 0]], .5, 1.66, 'mint'); for (const s of S2) plate(g.f, [[29.8, s * 1.2], [30.6, s * 3.6], [33, s * 4.4], [32.2, s * 2.6], [33.6, s * 1.6]], 1.1, 'brass', .25);
};

// ------------------------------------------------------------------ Vesper : une aiguille a coudre, son fil d'encre qui s'enroule, une rose pour garde, un masque pour pommeau
HAND.vesper_needle = [1.35, 5];
MOVES.vesper_needle = { thread: { axis: 'u', spin: 150 }, petala: { axis: 'u', spin: 55, bob: 1.1, rate: 1.3 }, petalb: { axis: 'u', spin: -42, bob: .9, rate: 1.1, phase: 2 }, petalc: { axis: 'u', spin: 64, bob: .8, rate: 1.6, phase: 4 } };
ARMS.vesper_needle = g => {
  grip(g.f, .6, 8.4, 1, 'silk', 'obsid', .95); rings(g, [.4, 8.6], 1.3, 'gold', .3);
  // masque : une moitie claire, une moitie noire
  const face = s => [[.2, 0], [0, s * 1.6], [-1.4, s * 2.5], [-3.4, s * 2.2], [-5, s * 1.1], [-5.8, 0]]; plate(g, face(1), 1.5, 'porcelain', .35); plate(g, face(-1), 1.5, 'obsid', .35); for (const s of S2) { plate(g.g, [[-1.7, s * .5], [-1.3, s * 1.8], [-2.1, s * 1.9], [-2.4, s * .7]], 1.7, 'violet', 0); plate(g.f, [[-.6, s * 2], [1, s * 3.4], [-.9, s * 2.9]], .8, 'gold', .15); } vein(g.g, [[-4, -1], [-4.5, 0], [-4, 1]], .28, 1.62, 'rose');
  // rose : trois rangs de petales, un coeur
  const petal = (h, w, l, t, m) => h.prism([[-w * .5, 0], [-w, -l * .45], [-w * .72, -l * .85], [0, -l], [w * .72, -l * .85], [w, -l * .45], [w * .5, 0]], 'y', -t / 2, t / 2, m, { b: .12 }); for (const [n, u, r, tilt, w, l, m, a0] of [[5, 9.4, .9, 76, 2.4, 5.6, 'obsid', 0], [5, 10, .8, 50, 2.2, 5, 'silk', 36], [4, 10.6, .6, 26, 1.7, 4.2, 'obsid', 20]]) for (let i = 0; i < n; i++) g.f.at(at(u), [0, 0, a0 + i * 360 / n], h => h.at([0, r, 0], [tilt, 0, 0], q => petal(q, w, l, .42, m)));
  for (let i = 0; i < 4; i++) g.g.at(at(11), [0, 0, 65 + i * 90], h => h.at([0, .45, 0], [12, 0, 0], q => petal(q, 1.15, 3.5, .3, 'rose'))); rod(g.f, 8.6, 10.6, 1.1, 'gold', { r1: 1.5, n: 10 });
  // ronces : garde et arc de main, epines
  const thorn = (u, v, a, l = 1.2) => g.f.at(at(u, v), [a, 0, 0], h => h.cyl(-l, 0, .02, .34, 'gold', { n: 5 })); bar(g.f, [[9.4, 1.2], [8.6, 4.4], [9.6, 7.2], [12.4, 8.4], [14.6, 7.4], [14.8, 5.8]], .62, 'obsid', .7); bar(g, [[9.4, -1.2], [8.8, -4], [6.4, -5.4], [2.8, -5.2], [.2, -3.4], [-.4, -1.4]], .6, 'obsid', .7); for (const [u, v, a] of [[8.7, 5.4, 150], [10.8, 7.9, 60], [13.6, 8.2, 30], [8.4, -4.6, -40], [5, -5.6, -80], [1.6, -4.7, -110]]) thorn(u, v, a);
  // aiguille : chas, tige a facettes
  rod(g.f, 11, 14, 1.15, 'gold', { r1: .8, n: 8 }); for (const s of S2) loft(g, [[13.6, .3, .8], [15, .75, .9], [18.6, .75, .9], [20.4, .25, .8]].map(([u, v, t]) => s > 0 ? { u, lo: v, hi: v + .62, t, e0: .2, e1: .3, s0: t * .2, s1: .05 } : { u, lo: -v - .62, hi: -v, t, e0: .3, e1: .2, s0: .05, s1: t * .2 }), 'steel'); rod(g, 20, 41.4, .92, 'steel', { r1: .04, n: 8 }); rings(g, [20.4, 21.4], 1.06, 'gold', .2);
  for (const s of S2) box(g.g, 15.2, 18.4, s * .16, s * .5, .5, 'violet', 0);
  // fil : une helice qui tourne ; petales detaches
  g.on('glow_thread', at(0)); const N = 74, P = i => { const q = i / N, a = q * Math.PI * 2 * 5.5, r = 1.75 - 1.25 * q; return [Math.sin(a) * r, Math.cos(a) * r, -(12.4 + q * 25)]; }; for (let i = 0; i < N; i++) { const a = P(i), b = P(i + 1), d = [.13, .13]; for (const [x, y] of [[d[0], 0], [0, d[1]]]) { const q = [[a[0] - x, a[1] - y, a[2]], [a[0] + x, a[1] + y, a[2]], [b[0] + x, b[1] + y, b[2]], [b[0] - x, b[1] - y, b[2]]]; g.face(q, 'violet'); g.face([...q].reverse(), 'violet'); } }
  for (const [n, u, r, a, m] of [['petala', 19, 3.4, 20, 'silk'], ['petalb', 25, 2.9, 140, 'obsid'], ['petalc', 31, 2.4, 260, 'silk']]) g.on(n, at(u)).at(at(u), [0, 0, a], h => h.at([0, r, 0], [35, 20, 30], q => petal(q, .7, 1.7, .22, m)));
};

// ------------------------------------------------------------------ Rufus : le tournevis de Slotin, encore coince entre les deux demi-spheres
HAND.slotin_screwdriver = [1.3, 2.4];
MOVES.slotin_screwdriver = { shell: { axis: 'u', bob: .42, rate: 2.6 }, ring: { axis: 'u', spin: 75 }, ringb: { axis: 'u', spin: -58 }, spark: { flick: [6, 1] }, sparkb: { flick: [6, 4] } };
ARMS.slotin_screwdriver = g => {
  // manche cannele en acetate
  rod(g.f, -4.6, 8.4, 1.95, 'acetate', { n: 16 }); for (let i = 0; i < 8; i++) { const a = i * Math.PI / 4 + .2; rod(g, -4.2, 7.6, .82, 'acetate', { v: Math.cos(a) * 1.85, x: Math.sin(a) * 1.85, n: 8 }); } rod(g, -5.6, -4.4, 1.7, 'acetate', { r1: 2.5, n: 16 }); rod(g, 7.4, 9.4, 2.5, 'acetate', { r1: 1.5, n: 16 }); rings(g, [-3.4], 2.85, 'gun', .3); rings(g, [6.6], 2.85, 'gun', .3); disc(g, 1.8, 0, 1.5, 5.7, 'gun', 12); disc(g.g, 1.8, 0, .85, 5.9, 'cobalt', 10);
  rod(g.f, 9, 11.6, 1.45, 'brass', { n: 12 }); rings(g, [9.6, 11], 1.7, 'gun', .25); rod(g, 11, 36, .82, 'steel', { n: 10 }); loft(g, [{ u: 34.8, lo: -.8, hi: .8, t: 1.6 }, { u: 36.8, lo: -2, hi: 2, t: 1.2 }, { u: 40.4, lo: -2, hi: 2, t: .3 }].map(k => ({ ...k, e0: .2, e1: .2, s0: k.t * .4, s1: k.t * .4 })), 'steel');
  // demi-spheres de beryllium : celle du bas est fixee, celle du haut respire
  const C = 24.6, R = 5.6; ball(g.f, C - .55, R, 'beryl', { from: -1, to: -.02, k: 6, n: 18 }); hoop(g, C - .75, R - .1, .5, .7, 'gun', { n: 20 }); rod(g, C - R - 1.2, C - R + .3, 1.5, 'gun', { r1: 2, n: 10 }); for (let i = 0; i < 6; i++) g.at(at(C - .9), [0, 0, i * 60], h => h.box(-.45, R - .1, -.7, .45, R + .65, .7, 'brass', .15)); rod(g, C - .7, C - .5, R - .4, 'gun', { n: 18 });
  g.on('shell', at(C)); ball(g, C + .55, R, 'beryl', { from: .02, to: 1, k: 6, n: 18 }); hoop(g, C + .75, R - .1, .5, .7, 'gun', { n: 20 }); rod(g, C + .5, C + .7, R - .4, 'gun', { n: 18 }); rod(g, C + R - .3, C + R + 1, 2, 'gun', { r1: 1.3, n: 10 }); for (const s of S2) box(g, C + 1.6, C + 2.3, s * (R - .9), s * (R + .5), 1.1, 'brass', .15);
  rod(g.g, C - .5, C + .5, R - .75, 'cobalt', { n: 18 }); ball(g, C, 2.2, 'cobalt', { n: 10, k: 6 });
  // anneaux Tcherenkov, etincelles entre les levres
  g.on('glow_ring', at(C)).at(at(C), [17, 9, 0], h => hoop(h, 0, R + 2.1, .22, .5, 'cobalt', { n: 28, skip: i => i % 7 > 4 })); g.on('glow_ringb', at(C)).at(at(C), [-24, -12, 0], h => hoop(h, 0, R + 3.1, .16, .34, 'cobalt', { n: 30, skip: i => i % 5 > 2 }));
  for (const [n, a] of [['spark', 30], ['sparkb', 200]]) g.on('glow_' + n, at(C)).at(at(C), [0, 0, a], h => bar(h, [[-1, R + .2], [-.3, R + 1.1], [.3, R + .5], [1, R + 1.2]], .24, 'cobalt', .24));
};

// ------------------------------------------------------------------ Uriel : deux lames d'ivoire autour d'un rai de lumiere, six ailes en garde, deux aureoles
HAND.fiat_lux = [1.5, 4.6];
MOVES.fiat_lux = { wingr: { axis: 'x', swing: 5, rate: 1.7 }, wingl: { axis: 'x', swing: -5, rate: 1.7 }, halo: { axis: 'u', spin: 34 }, halob: { axis: 'u', spin: -52 }, eye: { axis: 'x', swing: 14, rate: .8 } };
ARMS.fiat_lux = g => {
  grip(g.f, .4, 9, 1.1, 'ivory', 'gold', 1.25); rings(g, [.2, 4.6, 9.2], 1.5, 'gold', .35); disc(g, -2.6, 0, 1.7, 1.7, 'gold', 14); rays(g, -2.6, 1.6, i => i % 2 ? 1.1 : 2.1, .42, 'gold', { n: 12, a0: 15 }); disc(g.g, -2.6, 0, 1, 2, 'dawn', 10);
  // garde : l'oeil
  const E = 12; plate(g.f, [[E, -4.2], [E + 1.9, -2], [E + 2.5, 0], [E + 1.9, 2], [E, 4.2], [E - 1.9, 2], [E - 2.5, 0], [E - 1.9, -2]], 2.4, 'gold', .5); plate(g, [[E, -3.2], [E + 1.35, -1.5], [E + 1.75, 0], [E + 1.35, 1.5], [E, 3.2], [E - 1.35, 1.5], [E - 1.75, 0], [E - 1.35, -1.5]], 2.8, 'ivory', .2); g.on('eye', at(E)); disc(g.on('glow_eye', at(E)), E, 0, 1.35, 3.05, 'cobalt', 12); disc(g.on('eye', at(E)), E, 0, .62, 3.25, 'gun', 8);
  // ailes : trois par cote, plumes d'ivoire a pointe d'acier bleu, tuyau dore
  const feather = (h, L, w) => { plate(h, [[0, -w * .45], [L * .35, -w], [L * .72, -w * .9], [L * .74, w * .9], [L * .35, w], [0, w * .45]], .5, 'ivory', .16); plate(h, [[L * .7, -w * .92], [L * .9, -w * .6], [L, 0], [L * .9, w * .6], [L * .7, w * .92]], .5, 'tstone', .16); box(h, .2, L * .8, -.1, .1, .72, 'gold', 0); };
  for (const s of S2) { const W = s > 0 ? 'wingr' : 'wingl'; for (const [u, v, x, L, a0, da, n] of [[E - .4, 2.6, 0, 8.6, 96, -13, 4], [E + .9, 2, .62, 7, 58, -13, 3], [E - 1.6, 2, -.62, 6.2, 128, 11, 3]]) for (let i = 0; i < n; i++) g.on(W, at(E, s * 2)).at(at(u + i * .25, s * (v - i * .2), x + i * .16 - .2), [s * (a0 + da * i), 0, 0], h => feather(h, L - i * .7, .92)); disc(g, E - .2, s * 2.9, 1, 2.6, 'gold', 8); }
  // lame : deux rails, le rai de lumiere, trois brides
  loft(g.g, [{ u: 14, lo: -.7, hi: .7, t: 1.1 }, { u: 35, lo: -.62, hi: .62, t: 1 }, { u: 41.6, lo: -.04, hi: .04, t: .2 }], 'dawn'); for (const s of S2) { half(g.f, s, [{ u: 14.2, inn: .95, out: 2.9, t: 1.8 }, { u: 17, inn: .95, out: 2.2, t: 1.7 }, { u: 30, inn: .9, out: 2.4, t: 1.6 }, { u: 34.4, inn: .85, out: 1.9, t: 1.4 }, { u: 38.4, inn: .6, out: .72, t: .5 }], 'ivory', 1.1); vein(g, [[16, s * 1.35], [33, s * 1.35]], .22, 1.78, 'gold'); }
  for (const [u, w] of [[16.4, 2.9], [24, 2.9], [31.6, 2.8]]) { plate(g.f, [[u - .5, -w], [u + 1, -w * .5], [u + 1.4, 0], [u + 1, w * .5], [u - .5, w], [u - .1, 0]], 2.3, 'gold', .2); disc(g.g, u + .5, 0, .42, 2.6, 'dawn', 8); }
  for (const [n, u, R, k, tilt] of [['halo', 20.4, 4.7, 12, 12], ['halob', 28.2, 3.7, 10, -16]]) { g.on(n, at(u)).at(at(u), [tilt, 0, 0], h => { hoop(h, 0, R, .34, .42, 'gold', { n: 24 }); rays(h, 0, R + .1, i => i % 2 ? .55 : 1.2, .24, 'gold', { axis: 'u', n: k }); }); g.on('glow_' + n, at(u)).at(at(u), [tilt, 0, 0], h => hoop(h, 0, R - .32, .16, .24, 'dawn', { n: 24 })); }
};

// ------------------------------------------------------------------ Ylem, la premiere lame : un trou noir pour garde, son disque d'accretion, une lame en morceaux qui se suivent
HAND.axis_blade = [1.55, 4.6];
MOVES.axis_blade = { disk: { axis: 'u', spin: 130 }, segb: { bob: .22, rate: 1.4 }, segc: { bob: .34, rate: 1.4, phase: -.7 }, segd: { bob: .5, rate: 1.4, phase: -1.4 }, stars: { axis: 'u', spin: 46 }, starsb: { axis: 'u', spin: -31 } };
ARMS.axis_blade = g => {
  grip(g.f, .2, 8.6, 1.15, 'silk', 'void'); rings(g, [0, 8.8], 1.55, 'gold', .4); rays(g, -2.6, .7, i => i % 2 ? 1.2 : 2.6, .62, 'gold', { n: 8 }); disc(g, -2.6, 0, 1.2, 1.9, 'void', 10); disc(g.g, -2.6, 0, .5, 2.2, 'violet', 8);
  // garde : la boule noire, son anneau de lumiere, le disque ; deux griffes d'or
  const B = 13; ball(g.f, B, 2.7, 'void', { n: 14, k: 8 }); for (const s of S2) hoop(g.g, B, 2.95, .3, .2, 'dawn', { axis: 'x', n: 22, x: s * .5 }); const disk = h => { for (const [R, a, m, k] of [[3.6, .8, 'dawn', 11], [4.45, .8, 'amber', 9], [5.3, .8, 'ember', 8], [6.2, .55, 'ember', 5]]) hoop(h, 0, R, a, .16, m, { n: 30, skip: i => (i * 7 + k) % 11 >= k }); }; g.on('glow_disk', at(B)).at(at(B), [27, 12, 0], disk);
  for (const s of S2) { plate(g.f, [[9.2, s * .8], [8.8, s * 3], [10.2, s * 6.2], [13.4, s * 8.2], [18.2, s * 8.6], [14.6, s * 7], [12, s * 5], [10.8, s * 2.6], [10.6, s * .8]], 1.5, 'gold', .35); plate(g, [[9.6, s * 1.6], [9.6, s * 3.2], [11, s * 5.8], [13.2, s * 7.3], [11.8, s * 5.4], [10.4, s * 2.8]], 1.8, 'void', .15); }
  // lame : quatre morceaux en chevrons, le coeur violet passe au travers
  loft(g.g, [{ u: 15.4, lo: -.5, hi: .5, t: .8 }, { u: 36, lo: -.4, hi: .4, t: .7 }], 'violet'); const seg = (n, u0, u1, w0, w1, o) => { const O = n === 'frame' ? [0, 0, 0] : at((u0 + u1) / 2); g.on(n, O); for (const s of S2) { half(g, s, [{ u: u0, inn: .55, out: w0, t: 2 }, { u: (u0 + u1) / 2, inn: .55, out: (w0 + w1) / 2 + .25, t: 2.1 }, { u: u1 - (o ? 0 : 1.2), inn: .5, out: w1, t: 1.9 }, ...(o ? [] : [{ u: u1 + .5, inn: .5, out: .75, t: 1.2 }])], 'void', 1.35); plate(g, [[u0 + .2, s * .5], [u0 + .2, s * (w0 - .5)], [u0 + 1, s * (w0 - .7)], [u0 + 1.7, s * .5]], 2.3, 'gold', .12); } g.on('glow_' + n, O); vein(g, [[u0 + 2.2, 1.25], [u1 - 1.6, 1.15]], .2, 2.14, 'dawn'); vein(g, [[u0 + 2.2, -1.25], [u1 - 1.6, -1.15]], .2, 2.14, 'dawn'); };
  seg('frame', 16, 21.4, 3.5, 3.1); seg('segb', 22.4, 27.4, 3.2, 2.8); seg('segc', 28.4, 33.2, 2.9, 2.5); g.on('segd', at(37)); for (const s of S2) half(g, s, [{ u: 34.2, inn: .45, out: 2.6, t: 1.9 }, { u: 37.6, inn: .3, out: 1.8, t: 1.5 }, { u: 42, inn: .01, out: .05, t: .3 }], 'void', 1.2); plate(g, mir([[34.4, 0], [34.4, 2], [35.2, 1.8], [36.2, 0]]), 2.2, 'gold', .12); vein(g.on('glow_segd', at(37)), [[36.6, 0], [40.6, 0]], .3, 1.7, 'violet');
  for (const [n, L] of [['stars', [[17, 4.6, 10], [24, 4, 130], [31, 3.6, 250]]], ['starsb', [[20, 4.2, 60], [28, 4.4, 200]]]]) for (const [u, r, a] of L) g.on('glow_' + n, at(24)).at(at(u), [0, 0, a], h => { h.box(-.2, r - .2, -.2, .2, r + .2, .2, 'dawn', 0); h.box(-.07, r - .55, -.07, .07, r + .55, .07, 'violet', 0); h.box(-.07, r - .07, -.55, .07, r + .07, .55, 'violet', 0); });
};

// ------------------------------------------------------------------ Ylem, ce qui reste : une faux d'os, la lame suivie de son fantome, une lanterne d'ames
HAND.axis_scythe = [1.8, 10];
MOVES.axis_scythe = { ghost: { axis: 'x', swing: 5, rate: 1.5, phase: 1, alpha: .5 }, lantern: { axis: 'x', swing: 11, rate: 1.9 }, orb: { axis: 'x', spin: 90 }, shards: { bob: .35, rate: 1.6 } };
ARMS.axis_scythe = g => {
  rod(g.f, -5, 33, .6, 'void', { n: 8 }); for (let u = -4.6, i = 0; u < 31; u += 2.15, i++) { const w = u > 6 && u < 13; rod(g, u, u + 1.75, w ? 1.05 : .95, w ? 'silk' : 'bone', { r1: w ? 1.05 : 1.3, n: 8 }); if (!w && i % 2 === 0) for (const x of S2) g.at(at(u + 1.2, -.8, x * .5), [-38, x * 24, 0], h => h.cyl(-1.9, 0, .03, .36, 'bone', { n: 5 })); } rings(g, [6, 13.4, 24], 1.5, 'gold', .35);
  for (let i = 0; i < 3; i++) g.at(at(-5), [0, 0, i * 120], h => h.at([0, .7, 0], [152, 0, 0], q => q.cyl(-3.4, 0, .05, .5, 'bone', { n: 5 }))); ball(g.g, -6.4, .95, 'mint', { n: 8, k: 5 });
  // tete : douille d'or, oeil du vide
  const H = 31.4; box(g.f, 27.8, 35.2, -2.1, 2.3, 3.2, 'gold', .5); disc(g, H, 0, 1.75, 3.9, 'void', 14); for (const s of S2) hoop(g.g, H, 1.75, .24, .14, 'mint', { axis: 'x', n: 16, x: s * 2 }); g.on('glow_orb', at(H)); for (const s of S2) for (const a of [0, 120, 240]) g.at(at(H, 0, s * 2.02), [a, 0, 0], h => h.box(-.05, .75, -.2, .05, 1.2, .2, 'mint', 0)); disc(g.g, H, 0, .45, 4.1, 'mint', 8);
  // croissant : dos epais, tranchant fin, cristaux d'ames sur le dos
  const U = q => 34 - 13.6 * q * q, W = q => .8 + 21.6 * q - 2.4 * q * q * q, wd = q => 5.6 * Math.pow(1 - q, .72), n = 16, O = [], I = []; for (let i = 0; i <= n; i++) { const q = i / n; O.push([U(q), W(q)]); I.push([U(q) - wd(q) * (i % 3 === 1 && i < n - 2 ? .9 : 1) - .04, W(q) - (i && i < n ? .5 : 0)]); }
  const part = (a, b, m) => O.slice(0, m).map(([u, v], i) => [u + (I[i][0] - u) * a, v]).concat(O.slice(0, m).map(([u, v], i) => [u + (I[i][0] - u) * b, v]).reverse()); plate(g.f, [...O, ...I.slice().reverse()], .8, 'void', .28); plate(g, part(-.05, .52, n - 2), 1.9, 'void', .36); plate(g, part(-.12, .16, n - 1), 2.3, 'gold', .2);
  for (let i = 0; i < 12; i++) vein(g.g, [[U(i / n) - wd(i / n) * .66, W(i / n)], [U((i + 1) / n) - wd((i + 1) / n) * .66, W((i + 1) / n)]], .3, 1.02, 'mint'); for (let i = 1; i < 12; i += 2) vein(g, [[U(i / n) - wd(i / n) * .62, W(i / n)], [U(i / n) - wd(i / n) * .3, W(i / n) + .5]], .22, 2, 'mint');
  for (const [q, l, a, w] of [[.05, 4.6, -14, .85], [.13, 6, 8, 1], [.22, 4.4, 26, .8], [.31, 5.2, 34, .85], [.4, 3.6, 50, .7], [.5, 3.8, 58, .66], [.6, 2.6, 72, .5]]) { gem(g.f, at(U(q) - .3, W(q)), [a, 0, 0], w, l, 'verdi'); gem(g.g, at(U(q) - .2, W(q) + .5, .5), [a + 8, 14, 0], w * .55, l * .72, 'mint'); }
  // fantome de la lame : decale, a demi transparent (MOVES.alpha)
  g.on('glow_ghost', at(H)); for (const x of S2) g.at(at(-1.6, 1.4, x * .1), [4, 0, 0], h => { for (let i = 1; i < n - 1; i++) { const a = O[i], b = O[i + 1], c = I[i + 1], d = I[i]; h.out([V(x * .1, a[1], a[0]), V(x * .1, b[1], b[0]), V(x * .1, c[1], c[0]), V(x * .1, d[1], d[0])], [x, 0, 0], 'mint'); } });
  g.on('shards', at(37, -4)); gem(g, at(35.6, -3), [-32, 0, 0], .8, 4.6, 'verdi'); gem(g, at(34.2, -4.6), [-62, 0, 0], .6, 3.2, 'verdi'); g.on('glow_shards', at(37, -4)); gem(g, at(36.2, -4.4), [-46, 0, 0], .42, 2.8, 'mint');
  // lanterne
  g.on('lantern', at(27.6, -2.4)); rod(g, 25.4, 27.8, .16, 'gun', { v: -2.6 }); rod(g, 24.6, 25.5, 1.4, 'gold', { r1: .4, v: -2.6, n: 6 }); rod(g, 20.6, 21.2, 1.3, 'gold', { v: -2.6, n: 6 }); for (let i = 0; i < 6; i++) { const a = i * Math.PI / 3; rod(g, 21, 24.8, .16, 'gold', { v: -2.6 + Math.cos(a) * 1.15, x: Math.sin(a) * 1.15, n: 4 }); } rod(g, 19.6, 20.7, .06, 'gold', { r1: .5, v: -2.6, n: 6 }); ball(g.on('glow_lantern', at(27.6, -2.4)), 22.7, .85, 'mint', { v: -2.6, n: 8, k: 5 }); rod(g, 23, 24.4, .5, 'mint', { r1: .05, v: -2.6, n: 6 });
};

// ------------------------------------------------------------------ Ylem, la derniere lumiere : l'epee du geant, une aube fendue, la sphere armillaire et ses six enfants
HAND.axis_dawn = [1.8, 4];
MOVES.axis_dawn = { ringa: { axis: 'u', spin: 44 }, ringb: { axis: 'x', spin: -36 }, six: { axis: 'u', spin: 62 }, sun: { axis: 'u', spin: -20 }, finr: { axis: 'v', bob: .28, rate: 1.6 }, finl: { axis: 'v', bob: -.28, rate: 1.6 } };
ARMS.axis_dawn = g => {
  grip(g.f, -1.6, 9, 1.3, 'leather', 'gold', 1.2); rings(g, [-1.8, 3.6, 9.2], 1.75, 'gold', .4); ball(g, -4.6, 1.9, 'ivory', { n: 12, k: 6 }); hoop(g, -4.6, 1.95, .4, .7, 'gold', { axis: 'x', n: 16 }); hoop(g, -4.6, 1.95, .4, .7, 'gold', { axis: 'u', n: 16 }); disc(g.g, -4.6, 0, .7, 4, 'dawn', 8); rays(g.f, -4.6, 2, 1.7, .5, 'gold', { n: 3, a0: 60 });
  // sphere armillaire
  const C = 14; ball(g.on('glow_sun', at(C)), C, 2.3, 'dawn', { n: 12, k: 8 }); g.on('ringa', at(C)); hoop(g, C, 4.1, .5, .8, 'gold', { axis: 'x', n: 22 }); g.on('ringb', at(C)); hoop(g, C, 3.3, .42, .7, 'gold', { axis: 'v', n: 20 }); g.on('six', at(C)); hoop(g, C, 5.3, .5, .6, 'ivory', { axis: 'u', n: 24 }); ['lime', 'cobalt', 'amber', 'mint', 'violet', 'rose'].forEach((m, i) => { g.on('six', at(C)).at(at(C), [0, 0, i * 60], h => h.box(-.75, 4.9, -.75, .75, 6.1, .75, 'gold', .2)); g.on('glow_six', at(C)).at(at(C), [0, 0, i * 60], h => h.box(-.45, 4.8, -.9, .45, 6.4, .9, m, .15)); });
  // garde : cornes d'ivoire bordees d'or, berceau de la sphere
  box(g.f, 9, 11.4, -2.6, 2.6, 3.4, 'gold', .5); for (const s of S2) { plate(g, [[9.4, s * 2], [7.6, s * 5.6], [8.2, s * 10], [11.6, s * 13.4], [16.6, s * 14.4], [13, s * 11.6], [11.4, s * 8], [11.4, s * 4.6], [11.2, s * 2]], 2.2, 'ivory', .5); plate(g, [[9.2, s * 2.6], [8.2, s * 5.8], [8.8, s * 9.6], [11.6, s * 12.4], [10.2, s * 9], [9.8, s * 5.8], [10.2, s * 2.6]], 2.6, 'gold', .2); plate(g, [[10.6, s * 2.4], [12, s * 6.6], [16.4, s * 7.4], [18.6, s * 5.2], [18.6, s * 3.6], [16, s * 5.8], [13.2, s * 5.4], [11.6, s * 2.4]], 1.5, 'gold', .3); }
  // lame : deux pans d'ivoire, l'aube dans la fente, six lueurs
  box(g, 18, 20.2, -3.9, 3.9, 3, 'gold', .5); loft(g.g, [{ u: 19.6, lo: -1.35, hi: 1.35, t: 1.5 }, { u: 27, lo: -.8, hi: .8, t: 1.4 }, { u: 40, lo: -.35, hi: .35, t: 1 }, { u: 44.4, lo: -.03, hi: .03, t: .2 }], 'dawn');
  for (const s of S2) { half(g.f, s, [{ u: 19.8, inn: 1.5, out: 4.6, t: 2.6 }, { u: 23, inn: 1.15, out: 4.2, t: 2.6 }, { u: 30, inn: .85, out: 5, t: 2.4 }, { u: 36, inn: .6, out: 4, t: 2 }, { u: 43, inn: .1, out: .22, t: .5 }], 'ivory', 1.9); vein(g, [[20.6, s * 1.75], [27, s * 1.3], [38, s * .95]], .26, 2.64, 'gold'); for (let i = 0; i < 3; i++) plate(g, [[21 + i * 1.5, s * 1.7], [20.4 + i * 1.5, s * (3.9 - i * .3)], [21.2 + i * 1.5, s * (4 - i * .3)], [22 + i * 1.5, s * 1.6]], 2.95, 'gold', .1); }
  ['lime', 'cobalt', 'amber', 'mint', 'violet', 'rose'].forEach((m, i) => { const u = 25.4 + i * 2.3; disc(g.f, u, 0, .95 - i * .06, 2.5 - i * .08, 'gold', 8); disc(g.g, u, 0, .6 - i * .04, 2.8 - i * .08, m, 8); });
  for (const s of S2) { g.on(s > 0 ? 'finr' : 'finl', at(24, s * 6)); plate(g, [[20.4, s * 5.4], [22, s * 7], [30, s * 6.6], [26, s * 5.6]], 1.2, 'ivory', .35); plate(g, [[20.8, s * 5.7], [22.2, s * 6.6], [25, s * 6.3]], 1.5, 'gold', .1); }
};

// ------------------------------------------------------------------ maillages : un objet par piece, ombres comprises, dans le repere de l'item ; « frame » devient l'id de l'arme
/** Pieces d'une arme : { nom: faces, dans le repere de son pivot } et la liste des pivots. */
function build(id) { const g = new Forge(), org = {}, on = g.on; g.on = function (n, o) { if (o) org[n] = o; return on.call(this, n, o || org[n]); }; ARMS[id](g); const m = Object.fromEntries(Object.entries(g.m).filter(([, l]) => l.length)); for (const n of Object.keys(m)) if (!/^(glow_)?frame$/.test(n) && !MOVES[id][n.replace('glow_', '')]) throw new Error(`${id} : piece sans mouvement ${n}`); return { m: X.shade(m, org, { cell: .26, reach: 2.6, power: .62 }), org }; }
/** Tout remis en place, pour l'icone et les vues. */
const whole = ({ m, org }) => Object.fromEntries(Object.entries(m).map(([k, l]) => { const o = org[k] || [0, 0, 0]; return [k, l.map(q => ({ v: q.v.map(([x, y, z, ...r]) => [x + o[0], y + o[1], z + o[2], ...r]), n: q.n }))]; }));
module.exports = { ATLAS, ARMS, MOVES, HAND, Forge, build, whole };
if (require.main !== module) return;

const TEX = ATLAS.image(), out = process.argv[2];
if (out) { // vue de controle
  const ids = process.argv.length > 3 ? process.argv.slice(3) : Object.keys(ARMS), Z = ids.length > 4 ? 380 : 620, C = ids.length > 4 ? 5 : Math.min(4, ids.length * 2), S = ids.length > 4 ? 1 : 2, im = new Img(C * Z, Math.ceil(ids.length * S / C) * Z); for (let i = 0; i < im.w * im.h; i++) im.d.set([74, 80, 92, 255], i * 4);
  ids.forEach((id, i) => { const w = whole(build(id)); console.log(id, Object.values(w).reduce((n, l) => n + l.length, 0), 'faces'); for (let j = 0; j < S; j++) { const p = MF.icon(w, Z, 2, TEX, j ? 1.05 : S > 1 ? .12 : .42), n = i * S + j; for (let y = 0; y < Z; y++) for (let x = 0; x < Z; x++) { const c = p.get(x, y); if (c[3]) im.set(n % C * Z + x, Math.floor(n / C) * Z + y, c); } } }); im.save(out); return;
}

// ------------------------------------------------------------------ fichiers
const mc = require('./mc.js'), { A, J } = mc, MESH = {}, EL = { vaelkor_greatsword: 'VaelkorGreatsword', donar_hammer: 'DonarHammer', polymer_maul: 'PolymerMaul', minute_hand: 'MinuteHand', vesper_needle: 'VesperNeedle', slotin_screwdriver: 'SlotinScrewdriver', fiat_lux: 'FiatLux', axis_blade: 'AxisBlade', axis_scythe: 'AxisScythe', axis_dawn: 'AxisDawn' };
TEX.save(mc.abs(`${A}textures/entities/boss_arms.png`));
for (const [id, el] of Object.entries(EL)) {
  const b = build(id); for (const [k, l] of Object.entries(MF.turned(b.m))) MESH[id + (/frame$/.test(k) ? '' : '.' + k.replace('glow_', '')) + (k.startsWith('glow_') ? '_glow' : '')] = k.startsWith('glow_') ? l.sort((a, b) => b.v[0][1] - a.v[0][1]) : l; // lueurs rangees de la poignee a la pointe : BossArmRenderer en montre une part pendant la recharge
  const still = Object.fromEntries(Object.entries(whole(b)).filter(([k]) => { const m = MOVES[id][k.replace('glow_', '')]; return !m || !m.alpha && !(m.flick && m.flick[1]); })); MF.icon(still, 64, 4, TEX).save(mc.abs(`${A}textures/item/${id}.png`)); // sur l'icone : ni fantome, ni eclairs empiles
  mc.json(`${A}models/item/${id}.json`, { parent: 'item/generated', textures: { layer0: `uranium:item/${id}` }, display: MF.display(HAND[id]) });
  const parts = Object.entries(MOVES[id]).map(([n, { axis = n in b.org && MOVES[id][n].swing ? 'x' : 'u', ...m }]) => { const [x, v, z] = b.org[n] || b.org['glow_' + n]; return { id: n, at: [-v, -z, x].map(c => +(c / 32).toFixed(5)), axis, ...m }; });
  mc.json(`${A}items/${id}.json`, { model: { type: 'minecraft:select', property: 'minecraft:display_context', cases: [{ when: 'gui', model: { type: 'minecraft:model', model: `uranium:item/${id}` } }], fallback: { type: 'minecraft:special', base: `uranium:item/${id}`, model: { type: 'uranium:boss_arm', mesh: id, parts } } } });
  // element verrouille, comme les armes a feu : MCreator reecrirait items/<id>.json avec un simple modele
  const e = mc.R.mod_elements.find(q => q.name === el), f = `elements/${el}.mod.json`, o = JSON.parse(mc.read(f)); Object.assign(o.definition, { renderType: 0, texture: id, customModelName: 'Normal', guiTexture: '' }); mc.json(f, o); e.locked_code = true; e.metadata.files = [`${J}item/${el}Item.java`, `${A}models/item/${id}.json`, `${A}items/${id}.json`];
  for (const old of [`models/${id}.json`, `models/${id}.json.textures`, `${A}models/custom/${id}.json`, `${A}models/item/${id}_gui.json`, `${A}textures/block/${id}.png`]) fs.rmSync(mc.abs(old), { force: true }); // les modeles plats d'avant
}
fs.writeFileSync(mc.abs(`${A}gun_meshes/boss_arms.mesh`), F.pack(MESH)); mc.save(); console.log(Object.keys(MESH).length + ' objets, ' + Object.values(MESH).reduce((n, l) => n + l.length, 0) + ' faces');
