// Sols, plantes et minerais du Wasteland : relief eclaire d'en haut a gauche, teintes ternies, plusieurs variantes par bloc.
// node tools/atelier/sols.js [planche.png]
// La variante 0 remplace la texture du bloc (celle que MCreator connait). Les autres, et les blockstates qui les tirent au hasard, vivent dans le pack integre
// resourcepacks/wasteland (branche par UraniumSky) : MCreator reecrit les blockstates de ces blocs, il ne touche pas a ce dossier.
const fs = require('fs'), mc = require('./mc.js'), { Img, hex, mix, mul, clamp, h2 } = require('./art.js');
let N = 32; const A = mc.abs(`${mc.A}textures/block/`), P = 'src/main/resources/resourcepacks/wasteland/assets/uranium/';

// ------------------------------------------------------------------ outils : tout se repete sans raccord
const w = (v, n = N) => ((v % n) + n) % n, tor = (a, b, n = N) => { const d = w(a - b, n); return d > n / 2 ? d - n : d; };
const pv = (x, y, p, s) => { const u = x * p / N, v = y * p / N, i = Math.floor(u), j = Math.floor(v), a = u - i, b = v - j, f = a * a * (3 - 2 * a), g = b * b * (3 - 2 * b), h = (k, l) => h2(w(k, p), w(l, p), s); return (h(i, j) * (1 - f) + h(i + 1, j) * f) * (1 - g) + (h(i, j + 1) * (1 - f) + h(i + 1, j + 1) * f) * g; };
const pf = (x, y, p, s, o = 3) => { let v = 0, k = .5, t = 0; for (let i = 0; i < o; i++, k /= 2) { v += k * pv(x, y, p * 2 ** i, s + i * 17); t += k; } return v / t; };
/** Cellules : e = distance au bord en pixels, d = distance au centre, id. */
const pc = (x, y, n, s) => { let a = 99, b = 99, id = 0, d = 0; const c = N / n, i = Math.floor(x / c), j = Math.floor(y / c); for (let u = -2; u < 3; u++) for (let v = -2; v < 3; v++) { const k = w(i + u, n), l = w(j + v, n), px = (i + u + .15 + .7 * h2(k, l, s)) * c, py = (j + v + .15 + .7 * h2(k, l, s + 5)) * c, q = Math.hypot(px - x, py - y); if (q < a) { b = a; a = q; id = k * 31 + l; } else if (q < b) b = q; } return { e: (b - a) / 2, d: a, id }; };
const ramp = s => s.split(' ').map(c => hex('#' + c));
const tone = (r, t) => r[Math.max(0, Math.min(r.length - 1, Math.floor(t * r.length)))];
/** Hauteurs -> image : pente eclairee d'en haut a gauche, puis tons francs pris dans la rampe. */
const relief = (h, r, { amb = .5, lift = .5, slope = 1.6, grain = .10, s = 1, dy = 1 } = {}) => {
  const im = new Img(N, N), H = new Float32Array(N * N); for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) H[y * N + x] = h(x, y);
  const g = (x, y) => H[w(y) * N + w(x)];
  for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) im.set(x, y, tone(r, amb + (g(x, y) - .5) * lift + (g(x + 1, y + dy) - g(x - 1, y - dy)) * slope + (h2(x, y, s) - .5) * grain));
  return im;
};
const px = (im, x, y, c, k = 1) => { x = w(Math.round(x), im.w); y = w(Math.round(y), im.h); const o = im.get(x, y); im.set(x, y, o[3] ? mix(o, c, k) : c, 255); };
const dim = (im, x, y, k) => { x = w(Math.round(x), im.w); y = w(Math.round(y), im.h); const o = im.get(x, y); if (o[3]) im.set(x, y, mul(o.slice(0, 3), k)); };
/** Caillou : boule aplatie, ombre portee en bas a droite. */
const stone = (im, cx, cy, rx, ry, r, s) => {
  for (let y = -ry - 2; y <= ry + 2; y++) for (let x = -rx - 2; x <= rx + 2; x++) { const q = Math.hypot((x - 1) / rx, (y - 1) / ry); if (q < 1.02) dim(im, cx + x, cy + y, .66); }
  for (let y = -ry - 1; y <= ry + 1; y++) for (let x = -rx - 1; x <= rx + 1; x++) { const q = Math.hypot(x / rx, y / ry) + (h2(cx + x, cy + y, s) - .5) * .22; if (q < 1) px(im, cx + x, cy + y, tone(r, .56 - (x / rx + y / ry) * .30 - q * .10 + (h2(x, y, s + 3) - .5) * .12)); }
};
/** Fissure : une marche ; le bord bas droit prend la lumiere. */
const crack = (im, x, y, a, n, s, { dark = .42, lit = 1.16, turn = .55 } = {}) => { for (let i = 0; i < n; i++) { dim(im, x, y, dark); if (h2(i, 3, s) > .25) dim(im, x + 1, y + 1, lit); a += (h2(i, 1, s) - .5) * turn * 2; x += Math.cos(a); y += Math.sin(a); if (i > 3 && h2(i, 7, s) > .9) crack(im, x, y, a + (h2(i, 8, s) > .5 ? .9 : -.9), Math.floor(n / 3), s + i, { dark: dark + .12, lit, turn }); } };
const copy = im => new Img(im.w, im.h, new Uint8ClampedArray(im.d));

// ------------------------------------------------------------------ cristaux des minerais (images transparentes, posees sur la pierre du jeu)
/** Cube vu de trois quarts : dessus clair, gauche moyen, droite sombre. */
const cube = (im, cx, cy, r, ra, a = 0, s = 1) => { for (let y = -r - 1; y <= r + 1; y++) for (let x = -r - 1; x <= r + 1; x++) {
  const u = x * Math.cos(a) + y * Math.sin(a), v = -x * Math.sin(a) + y * Math.cos(a), hx = Math.max(Math.abs(u) / .9, Math.abs(u) * .5 / .9 + Math.abs(v)); if (hx > r) continue;
  const top = v < -Math.abs(u) * .55 + .2, left = u < 0, edge = hx > r - .9, t = (top ? .80 : left ? .50 : .22) + (top && edge ? .14 : 0) - (!top && edge && !left ? .10 : 0) + (h2(cx + x, cy + y, s) - .5) * .10; px(im, cx + x, cy + y, tone(ra, t)); } };
/** Prisme pointu : deux facettes, arete claire. */
const prism = (im, cx, cy, len, wid, a, ra, s = 1) => { const m = Math.ceil(len) + 1; for (let y = -m; y <= m; y++) for (let x = -m; x <= m; x++) {
  const u = x * Math.cos(a) + y * Math.sin(a), v = -x * Math.sin(a) + y * Math.cos(a); if (u < -len * .5 || u > len - Math.abs(v) * 1.1 || Math.abs(v) > wid) continue;
  const lit = (v * Math.cos(a) - u * 0) * 1 + v * -Math.sin(a) < 0, tip = u > len - wid * 1.4, t = (lit ? .66 : .28) + (Math.abs(v) < .55 ? .22 : 0) + (tip ? .10 : 0) - (u < -len * .3 ? .16 : 0) + (h2(cx + x, cy + y, s) - .5) * .10; px(im, cx + x, cy + y, tone(ra, t)); } };
/** Rognon : boules serrees. */
const nodule = (im, cx, cy, r, ra, s = 1) => { for (let y = -r; y <= r; y++) for (let x = -r; x <= r; x++) { const q = Math.hypot(x, y) / (r + .3); if (q > 1) continue; const z = Math.sqrt(1 - q * q); px(im, cx + x, cy + y, tone(ra, .10 + .62 * clamp(z * .55 - x / r * .42 - y / r * .48) + (h2(cx + x, cy + y, s) - .5) * .08)); } };
/** Creux dans la roche : liseré sombre sous et a droite du cristal, a demi transparent. */
const socket = im => { const o = copy(im), dark = [14, 13, 16]; for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) if (!im.get(x, y)[3]) { const at = (i, j) => im.get(w(x + i), w(y + j))[3] > 0; if (at(-1, 0) || at(0, -1) || at(-1, -1)) o.set(x, y, dark, 255); else if (at(1, 0) || at(0, 1)) o.set(x, y, [44, 43, 47], 255); } return o; };
const OUT = {}, set = (name, list, o = {}) => { OUT[name] = { list, ...o }; };

// ------------------------------------------------------------------ terre, sables, cendre
const EARTH = ramp('261c22 30242b 3b2d34 47373e 54434a 625157'), ROCK = ramp('2c2a2f 3e3b41 545057 6d686f 89838a a39da2');
const earth = s => relief((x, y) => pf(x, y, 5, s, 3) * .55 + clamp(pc(x, y, 5, s + 2).e / 2.4) * .45, EARTH, { amb: .47, lift: .60, slope: .95, grain: .13, s });
const lichen = (im, s) => { for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) { const k = pf(x, y, 5, s, 3) - .58; if (k > 0 && h2(x, y, s) < .22 + k * 5) px(im, x, y, tone(ramp('343b22 444d29 576333 6e7c42'), clamp(k * 4 + h2(x, y, s + 1) * .5)), .8); } return im; };
{ const a = earth(3), b = earth(8), c = lichen(earth(13), 21), d = earth(19); stone(b, 9, 11, 3, 2, ROCK, 1); stone(b, 23, 22, 2, 2, ROCK, 2); stone(b, 14, 25, 1, 1, ROCK, 3); crack(d, 4, 20, -.4, 14, 5, { dark: .62, lit: 1.12 }); stone(d, 22, 9, 2, 1, ROCK, 6);
  set('contaminated_dirt', [[a, 5], [b, 2], [c, 3], [d, 2]], { turn: 'xy' }); }

const dune = (r, s, o = {}) => relief((x, y) => pf(x, y, 4, s, 4) * .62 + (.5 + .5 * Math.sin(2 * Math.PI * (y / 8 + pf(x, y, 3, s + 9, 2) * 1.5))) * .38, r, { amb: .50, lift: .42, slope: .62, grain: .20, s, ...o });
const SAND = ramp('665540 756248 857151 95805c a38e69 b19d79'), SOOT = ramp('1f1a17 2d2621 3d342c 4f4437');
{ const a = dune(SAND, 4), b = dune(SAND, 11), c = dune(SAND, 17), d = dune(SAND, 23); stone(b, 8, 21, 2, 1, SOOT, 1); stone(b, 22, 9, 1, 1, SOOT, 2); stone(b, 25, 26, 2, 2, SOOT, 3);
  for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) { const k = pf(x, y, 3, 31, 3) - .56; if (k > 0) dim(c, x, y, 1 - Math.min(.42, k * 3.2)); }
  for (const [x, y] of [[6, 7], [19, 15], [27, 24], [11, 27]]) { px(d, x, y, hex('#3f7a63')); px(d, x + 1, y, hex('#2c5b49')); px(d, x, y + 1, hex('#2c5b49')); px(d, x, y - 1, hex('#8fc3a8')); dim(d, x + 1, y + 1, .7); }
  set('scorched_sand', [[a, 5], [b, 2], [c, 3], [d, 1]], { turn: 'half' }); }

const ASH = ramp('46474c 535458 606165 6e6f72 7c7c7e 8b8a8a');
const ash = s => relief((x, y) => pf(x, y, 3, s, 4), ASH, { amb: .50, lift: .95, slope: 1.15, grain: .13, s });
{ const a = ash(5), b = ash(12), c = ash(18), d = ash(27); crack(b, 3, 8, .5, 20, 4, { dark: .60, lit: 1.12 }); crack(b, 26, 20, 2.4, 12, 9, { dark: .66, lit: 1.10 });
  for (const [x, y, r] of [[8, 9, 2], [21, 19, 1], [13, 25, 1], [27, 6, 1]]) stone(c, x, y, r, 1, SOOT, x); px(c, 8, 9, hex('#7a3a1c')); px(c, 9, 9, hex('#a5501f'));
  for (const [x, y, n] of [[7, 18, 7], [20, 8, 5]]) for (let i = 0; i < n; i++) { px(d, x + i, y - (i >> 1), hex(i % 3 ? '#4b3a30' : '#6b4a34')); dim(d, x + i, y - (i >> 1) + 1, .62); }
  set('fallout_ash', [[a, 6], [b, 2], [c, 2], [d, 1]], { turn: 'xy' }); }

const MONA = ramp('553a2a 654634 75523e 855f49 956d55 a57d63');
const flecks = (im, s, n, cs) => { for (let i = 0; i < n; i++) { const x = Math.floor(h2(i, 1, s) * N), y = Math.floor(h2(i, 2, s) * N), r = ramp(cs); px(im, x, y, r[2]); px(im, x + 1, y, r[1]); if (h2(i, 3, s) > .45) { px(im, x, y + 1, r[1]); px(im, x + 1, y + 1, r[0]); } dim(im, x + 1, y + 2, .72); } return im; };
set('monazite_sand', [[flecks(dune(MONA, 6), 2, 9, '6b4a1d 9a7433 c9a558'), 3], [flecks(dune(MONA, 14), 5, 14, '6b4a1d 9a7433 c9a558'), 2], [flecks(dune(MONA, 22), 9, 5, '6b4a1d 9a7433 c9a558'), 2]], { turn: 'half', block: 'monazitesand' });

const OIL = ramp('1a130e 241a12 2f2218 3b2c1f 493828 584533');
const tar = s => { const im = dune(OIL, s, { slope: .8 }); for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) { const f = (i, j) => pf(x + i, y + j, 4, s + 40, 3), k = f(0, 0) - .57; if (k > 0) { const g = f(1, 1) - f(-1, -1); im.set(x, y, k < .02 ? [10, 8, 7] : g > .055 ? [88, 88, 98] : g > .03 ? [44, 42, 48] : [17, 14, 14]); } } return im; };
set('oil_sand', [[tar(7), 2], [tar(15), 2], [tar(29), 2]], { turn: 'half', block: 'oilsand' });

const CAKE = ramp('6b5a26 7e6a2c 917b35 a48c40 b59d50 c5af66');
const cake = s => relief((x, y) => pf(x, y, 5, s, 4) * .75 + clamp(pc(x, y, 4, s).e / 3) * .25, CAKE, { amb: .50, lift: .80, slope: .95, grain: .16, s });
{ const a = cake(3), b = cake(9), c = cake(16); for (const [x, y, r] of [[7, 8, 2], [20, 14, 1], [12, 24, 2], [26, 25, 1]]) stone(b, x, y, r, r > 1 ? 2 : 1, ramp('57481c 6d5a24 857030 9d883f b39f55'), x); crack(c, 5, 25, -.7, 22, 6, { dark: .64, lit: 1.12 });
  set('yellowcake_dust', [[a, 5], [b, 2], [c, 2]], { turn: 'xy', block: 'yellowcake_dust_block' }); }

// ------------------------------------------------------------------ verre atomique et croute de corium
const GLASS = ramp('142f27 1a4033 235443 306b56 43866d 63a588');
const glass = s => { const im = relief((x, y) => { const c = pc(x, y, 4, s); return clamp(1 - c.d / 6.5) * .60 + pf(x, y, 4, s + 3, 3) * .40; }, GLASS, { amb: .45, lift: .66, slope: .80, grain: .05, s });
  for (let j = 0; j < 4; j++) for (let i = 0; i < 4; i++) { const k = h2(i, j, s + 60), x = (i + .15 + .7 * h2(i, j, s)) * 8 - 2, y = (j + .15 + .7 * h2(i, j, s + 5)) * 8 - 2; if (k > .62) { px(im, x, y, hex('#93c7ab')); px(im, x + 1, y, hex('#6fae90')); if (k > .85) px(im, x, y + 1, hex('#7fbd9f')); } else if (k < .2) { px(im, x + 3, y + 3, hex('#123026')); px(im, x + 2, y + 2, hex('#7fbd9f')); } }
  for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) if (pf(x, y, 5, s + 80, 3) > .70) px(im, x, y, tone(SAND, .25 + .5 * h2(x, y, s)), .8); return im; };
set('trinitite', [[glass(2), 3], [glass(10), 3], [glass(18), 2], [glass(33), 2]], { turn: 'xy' });

const CRUST = ramp('151011 1e1718 292021 352b2b 433838 524646'), HOT = ramp('4a1108 7d1d09 b1370d d9601b ef9238 f9cf7c');
const corium = (s, wide) => { const width = (x, y) => Math.max(0, pf(x, y, 3, s + 7, 2) - .30) * wide, im = relief((x, y) => clamp(pc(x, y, 4, s).e / 3) * .55 + pf(x, y, 6, s, 3) * .45, CRUST, { amb: .46, lift: .60, slope: .95, grain: .12, s }), glow = new Img(N, N);
  for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) { const e = pc(x, y, 4, s).e, k = width(x, y); if (e < k) { const c = tone(HOT, clamp(1 - e / k) * .62 + clamp(k / 3) * .42 + (h2(x, y, s) - .5) * .10); px(im, x, y, c); glow.set(x, y, c); } else if (e < k + 1.5 && k > .15) px(im, x, y, hex('#5a1a0c'), .55 * (1 - (e - k) / 1.5)); }
  return [im, glow]; };
{ const L = [[4, 4.2, 4], [12, 2.6, 4], [21, 5.4, 1], [30, 1.5, 3]].map(([s, k, q]) => { const [im, g] = corium(s, k); return [im, q, g]; }); set('corium_crust', L, { turn: 'xy' }); }

// ------------------------------------------------------------------ mycelium, champignons
const MYC = ramp('10292a 163a39 1e4d4a 29625c 387b72 58998b'), NODE = ['#8fdcc6', '#d8fff0'].map(hex);
const web = (x, y, s) => Math.max(1 - Math.abs(2 * pf(x, y, 4, s, 3) - 1) * 2.6, (1 - Math.abs(2 * pf(x, y, 7, s + 9, 2) - 1) * 3) * .8, 0);
const myc = (s, dots) => { const im = relief((x, y) => pf(x, y, 5, s + 4, 3) * .5 + web(x, y, s) * .5, MYC, { amb: .42, lift: .85, slope: .62, grain: .10, s }), glow = new Img(N, N);
  for (let i = 0; i < dots; i++) { const x = Math.floor(h2(i, 1, s) * N), y = Math.floor(h2(i, 2, s) * N); for (const [a, b] of [[1, 0], [-1, 0], [0, 1], [0, -1]]) px(im, x + a, y + b, hex('#4fae9a')); px(im, x, y, NODE[1]); glow.set(x, y, NODE[1]); glow.set(w(x + 1), y, NODE[0]); px(im, x + 1, y, NODE[0]); } return [im, glow]; };
const skirt = (s, dots) => { const [top, g] = myc(s, dots), im = earth(3 + s), glow = new Img(N, N), reach = x => 9 + 6 * pf(x, 0, 6, s, 2) + (h2(x >> 1, 4, s) > .74 ? 6 * h2(x >> 1, 5, s) : 0);
  for (let x = 0; x < N; x++) { const r = Math.floor(reach(x)); for (let y = 0; y < r; y++) { im.set(x, y, y === r - 1 ? mul(top.get(x, y), .72) : top.get(x, y)); if (g.get(x, y)[3]) glow.set(x, y, g.get(x, y)); } dim(im, x, r, .55); dim(im, x, r + 1, .8); } return [im, glow]; };
{ const T = [[5, 2, 4], [13, 0, 4], [24, 5, 2]], base = OUT.contaminated_dirt.list[0][0];
  set('mutant_mycelium', T.map(([s, n, q]) => { const [im, g] = myc(s, n), [si, sg] = skirt(s, n); return [im, q, n ? g : null, si, n ? sg : null]; }), { turn: 'y', faces: true }); }
const cap = (r, spot, s) => { const im = relief((x, y) => pf(x, y, 4, s, 3) * .7 + web(x, y, s + 3) * .3, r, { amb: .46, lift: .8, slope: .9, grain: .08, s }), glow = new Img(N, N);
  for (let i = 0; i < 6; i++) { if (h2(i, 4, s) < .28) continue; const x = Math.floor((i % 3 + .2 + .6 * h2(i, 1, s)) * N / 3), y = Math.floor((Math.floor(i / 3) + .2 + .6 * h2(i, 2, s)) * N / 2), k = h2(i, 3, s) > .7 ? 3 : h2(i, 3, s) > .4 ? 2 : 1; for (let v = -k; v <= k; v++) for (let u = -k; u <= k; u++) { const q = Math.hypot(u, v) / (k + .35); if (q > 1) { if (q < 1.45 && u + v > 0) dim(im, x + u, y + v, .72); continue; } const c = tone(spot, clamp(.72 - (u + v) / k * .22 - q * .12)); px(im, x + u, y + v, c); if (q < .55) glow.set(w(x + u), w(y + v), c); } } return [im, glow]; };
{ const teal = ramp('14302f 1b4341 245856 316e6a 428680'), pale = ramp('3a7d70 579c8b 7dbda9 abdcc9'), plum = ramp('22153a 30204f 422f68 564181 6d569a'), lilac = ramp('6e5396 8b70b1 aa92cb cdbce4');
  set('mutant_mushroom_cap', [[3, 3], [9, 3], [17, 2]].map(([s, q]) => { const [a, g] = cap(teal, pale, s); return [a, q, g]; }), { turn: 'xy' }); set('violet_mushroom_cap', [[4, 3], [11, 3], [19, 2]].map(([s, q]) => { const [a, g] = cap(plum, lilac, s); return [a, q, g]; }), { turn: 'xy' }); }

// ------------------------------------------------------------------ pins
const pa = (x, y, p, q, s) => { const u = x * p / N, v = y * q / N, i = Math.floor(u), j = Math.floor(v), a = u - i, b = v - j, f = a * a * (3 - 2 * a), g = b * b * (3 - 2 * b), h = (k, l) => h2(w(k, p), w(l, q), s); return (h(i, j) * (1 - f) + h(i + 1, j) * f) * (1 - g) + (h(i, j + 1) * (1 - f) + h(i + 1, j + 1) * f) * g; };
const BARK = ramp('17110f 231a16 31251e 403128 524034 685344'), RESIN = ramp('5a2a0c 9a4d14 d98426 ffc869');
const bark = s => relief((x, y) => { const ridge = Math.abs(Math.sin(Math.PI * (x / 8 + .75 * pa(x, y, 4, 2, s) + .28 * pa(x, y, 8, 5, s + 3)))), cut = pa(x, y, 8, 7, s + 5) > .74 ? .45 : 0; return clamp(ridge * 1.5 - cut) * .72 + pa(x, y, 14, 5, s + 9) * .28; }, BARK, { amb: .40, lift: .78, slope: .62, grain: .14, s, dy: 0 });
{ const a = bark(3), b = bark(8), c = bark(14), d = bark(21), glow = new Img(N, N);
  for (const [x, y, n] of [[9, 6, 6], [22, 17, 8]]) for (let i = 0; i < n; i++) { const k = i < 2 ? 1 : i < n - 2 ? 3 : 2; px(c, x, y + i, RESIN[k]); glow.set(x, y + i, RESIN[k]); if (i > 1 && i < n - 1) { px(c, x + 1, y + i, RESIN[k - 1]); glow.set(x + 1, y + i, RESIN[k - 1]); } dim(c, x - 1, y + i, .6); }
  for (let y = 5; y < 27; y++) for (let x = 11; x < 21; x++) { const e = Math.hypot((x - 15.5) / 4.6, (y - 16) / 11) + (h2(x, y, 4) - .5) * .12; if (e < 1) px(d, x, y, tone(ramp('4a3527 5f4634 755842 8a6c53'), .5 + .35 * Math.sin(x * 1.9 + pa(x, y, 6, 2, 6) * 5) + (h2(x, y, 7) - .5) * .2)); else if (e < 1.16) px(d, x, y, BARK[0]); }
  const top = s => { const im = new Img(N, N); for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) { const u = x - 15.5, v = y - 15.5, m = Math.max(Math.abs(u), Math.abs(v)), rim = 13 - 1.6 * pf(x, y, 8, s, 2), r = Math.hypot(u, v) * .62 + m * .38 + pf(x, y, 3, s + 1, 2) * 3.4; im.set(x, y, m > rim ? tone(BARK, .25 + .5 * h2(x, y, s) - (m > 15 ? .15 : 0)) : m > rim - 1 ? BARK[0] : tone(ramp('35241a 463022 5a402d 6e503a 826248'), .52 + .34 * Math.sin(r * 1.75) + (h2(x, y, s) - .5) * .16 - clamp(1 - m / 3) * .4)); } crack(im, 16, 16, s, 10, s, { dark: .5, lit: 1.1 }); crack(im, 15, 15, s + 2.4, 8, s + 1, { dark: .55, lit: 1.1 }); return im; };
  set('irradiated_pine_log', [[a, 4], [b, 4], [c, 1, glow], [d, 1]], { turn: 'log', top: top(3) }); }
const needles = (s, r, hole) => { const im = new Img(N, N); for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) if (pf(x, y, 6, s, 3) > hole) im.set(x, y, mul(r[0], .75 + .4 * h2(x, y, s)));
  for (let l = 0; l < 3; l++) for (let i = 0; i < 26; i++) { const x = h2(i, l, s) * N, y = h2(i, l + 9, s) * N, a = Math.PI * (.5 + (h2(i, l + 18, s) - .5) * 1.7); for (let k = -2; k <= 2; k++) { const b = a + k * .38, n = 5 - Math.abs(k) * .8; for (let q = 0; q < n; q++) px(im, x + Math.cos(b) * q, y + Math.sin(b) * q, tone(r, .16 + l * .20 + q / n * .26 + (h2(i, k + 3, s) - .5) * .16)); } } return im; };
{ const RUSTY = ramp('2c130c 42200f 5c2e14 77401c 925427 aa6a38'), DEAD = ramp('2a201b 3d2f27 524136 685447 7d685a 918072');
  set('red_pine_needles', [[needles(3, RUSTY, .36), 4], [needles(11, RUSTY, .42), 4], [needles(19, RUSTY.map((c, i) => mix(c, DEAD[i], .55)), .44), 2]], { turn: 'xy' }); }

// ------------------------------------------------------------------ plantes : dessin sur fond transparent, 32 x 32
const plant = f => (s => { const im = new Img(N, N), glow = new Img(N, N), dot = (x, y, c, g) => { x = Math.round(x); y = Math.round(y); if (x < 0 || y < 0 || x >= N || y >= N) return; im.set(x, y, c); if (g) glow.set(x, y, c); else glow.set(x, y, [0, 0, 0], 0); }; f(dot, s, (i, k = 0) => h2(i, k, s)); return [im, glow]; });
const shrub = plant((dot, s, r) => { const c = ramp('241e1c 352d29 48403a 5f554d'); const grow = (x, y, a, n, k, id) => { for (let i = 0; i < n; i++) { dot(x, y, tone(c, .25 + .5 * r(id, i) + (y < 14 ? .2 : 0))); if (k > 2) dot(x + 1, y, c[0]); a += (r(id, i + 40) - .5) * .5; x += Math.cos(a); y += Math.sin(a) * .95; if (k > 0 && i > 1 && r(id, i + 80) > .58) grow(x, y, a + (r(id, i + 120) > .5 ? .75 : -.75), Math.floor(n * .7), k - 1, id * 7 + i + 1); } dot(x, y, hex('#8d8a88')); if (k < 2) dot(x + 1, y, hex('#6f6c6a')); };
  for (let i = 0; i < 4; i++) grow(13 + i * 2, 31, -Math.PI / 2 + (i - 1.5) * .42 + (r(i, 1) - .5) * .2, 11 + Math.floor(r(i, 2) * 6), 3, i + 1); });
const sprout = plant((dot, s, r) => { const st = ramp('10302b 1a463e 266053'), bl = ramp('1c6657 2f8c78 58bfa5 a4ead3 e4fff6'); const n = 4 + Math.floor(r(1) * 3); for (let i = 0; i < n; i++) { let x = 8 + i * 16 / (n - 1) * .8 + r(i, 2) * 3, y = 31; const h = 9 + r(i, 3) * 13, bend = (x - 15.5) * .035 + (r(i, 4) - .5) * .12; for (let k = 0; k < h; k++) { dot(x, y, st[k % 5 === 4 ? 2 : k > h * .5 ? 1 : 0]); if (k < h * .35) dot(x + 1, y, st[0]); if (k === Math.floor(h * .45)) { const e = r(i, 5) > .5 ? 1 : -1; for (let q = 1; q < 4; q++) dot(x + q * e, y - q * .6, st[2]); } x += bend * (k / h) * 1.6; y--; }
    const R = h > 15 ? 2.6 : 1.8; for (let v = -3; v <= 3; v++) for (let u = -3; u <= 3; u++) { const q = Math.hypot(u, v * .85) / R; if (q <= 1.05) dot(x + u, y + v, tone(bl, clamp(.86 - q * .45 - (u + v) * .07)), true); } dot(x, y + R + 1, st[2]); } });
const reed = plant((dot, s, r) => { const c = ramp('14303d 1d4454 295e70 38798b'), t = ramp('3d9fb2 72d2e0 b9f3f8'); for (let i = 0; i < 9; i++) { let x = 3 + i * 3 + r(i, 1) * 2.4, y = 31; const h = 16 + r(i, 2) * 15, b = (r(i, 3) - .5) * .22, tip = r(i, 4) > .35 ? 4 + r(i, 5) * 4 : 0; for (let k = 0; k < h; k++) { const g = k > h - tip; dot(x, y, g ? tone(t, (k - h + tip) / tip) : tone(c, .2 + .6 * k / h + (k % 6 === 5 ? .25 : 0)), g); if (k < h * .55) dot(x + 1, y, c[0]); x += b * k / h; y--; } if (!tip) { dot(x, y, hex('#6d5a3f')); dot(x, y + 1, hex('#54442f')); dot(x + 1, y + 1, hex('#3c3022')); dot(x, y + 2, hex('#54442f')); } } });
for (const [name, f, seeds] of [['ash_shrub', shrub, [3, 8, 14]], ['glow_sprout', sprout, [2, 7, 12]], ['coolant_reed', reed, [4, 9, 15]]]) set(name, seeds.map(s => { const [im, g] = f(s); return [im, 1, name === 'ash_shrub' ? null : g]; }), { turn: 'cross' });

// ------------------------------------------------------------------ beton et bitume de la ville morte (64 x 64)
N = 64;
const CONC = ramp('4b4b47 575752 63635d 6f6f68 7b7b73 88887f'), REBAR = ramp('2e1a10 4a2a18 6a3d22 86532f');
const conc = s => { const im = relief((x, y) => pf(x, y, 4, s, 4) * .8 + pf(x, y, 21, s + 2, 2) * .2, CONC, { amb: .50, lift: .62, slope: 1.0, grain: .12, s }); for (let i = 0; i < 26; i++) { const x = h2(i, 1, s) * N, y = h2(i, 2, s) * N; dim(im, x, y, .62); dim(im, x + 1, y + 1, 1.12); } return im; };
{ const a = conc(3), b = conc(9), c = conc(15), d = conc(26); crack(b, 4, 40, -.5, 50, 4, { dark: .45 }); crack(b, 40, 6, 1.3, 26, 8, { dark: .52 });
  for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) { const k = pf(x, y, 3, 77, 3) - .60; if (k > 0) { px(c, x, y, tone(ramp('38352f 454139 544f45 635d51'), pf(x, y, 24, 5, 2) + (h2(x, y, 6) - .5) * .4)); } else if (k > -.018) dim(c, x, y, k > -.009 ? .5 : 1.12); }
  for (const x0 of [18, 43]) for (let y = 0; y < N; y++) if (pf(x0, y, 3, 77, 3) > .60) for (let u = 0; u < 3; u++) px(c, x0 + u, y, tone(REBAR, u === 0 ? .8 : u === 1 ? .55 : .1));
  for (let i = 0; i < 5; i++) { const x = Math.floor(h2(i, 5, 26) * N), y = Math.floor(h2(i, 6, 26) * N); for (let k = 0; k < 14 + 20 * h2(i, 7, 26); k++) for (let u = -1; u < 3; u++) if (h2(x + u, y + k, 9) > k / 40) px(d, x + u, y + k, hex('#6a4326'), .34 * (1 - k / 40)); }
  set('weathered_concrete', [[a, 5], [b, 2], [c, 1], [d, 2]], { turn: 'y' }); }
const TARMAC = ramp('1d1e21 26272a 303134 3b3c3f 48494c 5a5b5d');
const road = s => { const im = relief((x, y) => pf(x, y, 21, s, 2) * .6 + pf(x, y, 4, s + 3, 3) * .4, TARMAC, { amb: .42, lift: .55, slope: .62, grain: .22, s }); for (let i = 0; i < 60; i++) { const x = h2(i, 1, s) * N, y = h2(i, 2, s) * N; px(im, x, y, tone(TARMAC, .7 + .3 * h2(i, 3, s))); dim(im, x + 1, y + 1, .7); } return im; };
{ const a = road(4), b = road(10), c = road(17), d = road(23); crack(b, 2, 20, .4, 58, 3, { dark: .40, lit: 1.25 }); crack(c, 30, 2, 1.7, 44, 6, { dark: .40, lit: 1.25 }); crack(c, 34, 30, -.2, 22, 8, { dark: .48, lit: 1.2 });
  for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) if (pf(x, y, 3, 51, 3) > .60) dim(d, x, y, .74);
  set('asphalt', [[a, 6], [b, 2], [c, 2], [d, 2]], { turn: 'y' }); }
N = 32;

// ------------------------------------------------------------------ minerais : cristaux seuls ; la pierre vient du jeu (ou du pack de textures du joueur)
const spots = (s, n, gap, m = 6) => { const o = []; for (let i = 0; o.length < n && i < 400; i++) { const x = Math.round(m + h2(i, 1, s) * (N - 1 - 2 * m)), y = Math.round(m + h2(i, 2, s) * (N - 1 - 2 * m)); if (o.every(p => Math.hypot(p[0] - x, p[1] - y) > gap)) o.push([x, y]); } return o; };
const R = { u: ramp('0c1209 17240f 273d18 3b5a22 557a30 7fa648'), th: ramp('121722 1f2a3a 31425a 48607c 6b87a3 a5bccd'), bi: ramp('1a161b 2e272d 473c43 65565e 8b7a82 bfadb1'), pink: ramp('33202b 573645 7f5063 a8748a cfa3b2'), vi: ramp('19122a 2b2046 433268 604b8e 8670ae bba9d6'), te: ramp('0c2426 153b3e 215659 34777b 58a0a2 9dd3ce'), pb: ramp('111418 1f2329 31373f 48505a 68717c 9ea7b0'), zr: ramp('1c1109 36230f 56381b 7b5327 a57a3c d6b378') };
const ORES = {
  uranium: s => { const im = new Img(N, N), glow = new Img(N, N), lit = (x, y, c) => { x = Math.round(x); y = Math.round(y); if (x > 1 && y > 1 && x < N - 2 && y < N - 2) { im.set(x, y, hex(c)); glow.set(x, y, hex(c)); } };
    for (const [i, [x, y]] of spots(s, 5, 10, 7).entries()) { const k = i < 2 ? 4 : 3; nodule(im, x + k - 1, y + 2, k - 2, R.u, s + i); nodule(im, x - k + 1, y + 1, k - 2, R.u, s + i + 4); nodule(im, x, y, k, R.u, s + i + 9);
      let a = h2(i, 5, s) * 3.14, u = x - Math.cos(a) * (k - 1), v = y - Math.sin(a) * (k - 1); for (let q = 0; q < k * 2; q++) { lit(u, v, q === 0 || q > k * 2 - 2 ? '#5f9a30' : q % 3 ? '#a6e35c' : '#dcf7a0'); a += (h2(q, i, s) - .5) * 1.3; u += Math.cos(a); v += Math.sin(a); } if (h2(i, 9, s) > .4) lit(x + (h2(i, 7, s) > .5 ? k + 2 : -k - 2), y + 3, '#7fbe42'); } return [socket(im), glow]; },
  thorium: s => { const im = new Img(N, N); for (const [i, [x, y]] of spots(s, 4, 12, 8).entries()) { const n = i < 2 ? 3 : 2, a = -1.57 + (h2(i, 3, s) - .5) * 1.2; for (let k = n - 1; k >= 0; k--) prism(im, x + (k - 1) * 2, y + k, 7 - k * 1.6, 1.35, a + (k === 0 ? 0 : k === 1 ? .62 : -.62), R.th, s + i + k); } return [socket(im)]; },
  bismuthinite: s => { const im = new Img(N, N); for (const [i, [x, y]] of spots(s, 5, 10, 7).entries()) { const a = h2(i, 3, s) * 6.28; for (let k = -1; k <= 1; k++) prism(im, x, y, 7 - Math.abs(k) * 1.5, .85, a + k * .55, k ? R.bi : R.pink, s + i + k); } return [socket(im)]; },
  fluorite: s => { const im = new Img(N, N); for (const [i, [x, y]] of spots(s, 6, 9, 5).entries()) { const k = i < 3 ? 3 : 2; if (i % 3 === 0) cube(im, x + 3, y + 2, 2, i % 2 ? R.vi : R.te, .3, s + i + 4); cube(im, x, y, k, i % 2 ? R.te : R.vi, (h2(i, 3, s) - .5) * .7, s + i); } return [socket(im)]; },
  lead: s => { const im = new Img(N, N); for (const [i, [x, y]] of spots(s, 6, 9, 5).entries()) { if (i < 3) cube(im, x + 3, y - 2, 2, R.pb, 0, s + i + 4); cube(im, x, y, i < 3 ? 3 : 2, R.pb, (h2(i, 3, s) - .5) * .3, s + i); } return [socket(im)]; },
  zircon: s => { const im = new Img(N, N); for (const [i, [x, y]] of spots(s, 6, 9, 6).entries()) { const a = h2(i, 3, s) * 6.28; prism(im, x, y, i < 3 ? 4.4 : 3.2, 1.9, a, R.zr, s + i); } return [socket(im)]; } };
const ROCKS = { stone: relief((x, y) => pa(x, y, 3, 14, 5) * .6 + pf(x, y, 6, 8, 2) * .4, ramp('6b6b6c 747475 7d7d7e 868687 8f8f8f'), { amb: .5, lift: .8, slope: .3, grain: .1, s: 2 }), deepslate: relief((x, y) => clamp(pc(x, y, 5, 4).e / 2.4) * .5 + pa(x, y, 4, 12, 9) * .5, ramp('333338 3d3d43 484850 55555c 646469'), { amb: .46, lift: .7, slope: .7, grain: .1, s: 3 }) };
const TABLE = [['rawuranium', 'coal_ore', 'uranium', 'stone'], ['rawuranium_deepslate', 'deepslate_coal_ore', 'uranium', 'deepslate'], ['thoriumore', 'thorium_ore', 'thorium', 'stone'], ['thoriumore_deepslate', 'deepslate_thorium_ore', 'thorium', 'deepslate'], ['bismuthiniteore', 'bismuthinite_ore', 'bismuthinite', 'stone'], ['bismuthiniteore_deepslate', 'deepslate_bismuthinite_ore', 'bismuthinite', 'deepslate'], ['fluorite_ore', 'fluorite_ore_stone', 'fluorite', 'stone'], ['deepslate_fluorite_ore', 'fluorite_ore_deepslate_side', 'fluorite', 'deepslate'], ['leadore', 'minerai_de_plomb', 'lead', 'stone'], ['zicron_ore', 'zicron_ore', 'zircon', 'stone']];
const ORE = Object.fromEntries(Object.entries(ORES).map(([k, f]) => [k, [3, 11, 20].map(f)]));

// ------------------------------------------------------------------ ecriture
const lum = im => { for (let i = 3; i < im.d.length; i += 4) if (im.d[i]) return true; return false; };
const tex = (im, n) => { im.save(mc.abs(`${P}textures/block/${n}.png`)); return `uranium:block/${n}`; }, model = (n, o) => { mc.json(`${P}models/block/${n}.json`, o); return `uranium:block/${n}`; };
const SIDES = ['down', 'up', 'north', 'south', 'west', 'east'], box = (f, o = {}) => ({ from: [0, 0, 0], to: [16, 16, 16], ...o, faces: Object.fromEntries(SIDES.filter(f).map(d => [d, { uv: [0, 0, 16, 16], texture: f(d), cullface: d }])) }), LIT = { light_emission: 15, shade: false };
const cubeModel = (t, over) => ({ parent: 'block/block', textures: t, elements: [box(d => t[d] ? '#' + d : d === 'down' || d === 'up' ? '#end' : '#side'), ...over] });
const TURN = { xy: [0, 90, 180, 270].flatMap(x => [0, 90, 180, 270].map(y => ({ x, y }))), y: [0, 90, 180, 270].map(y => ({ y })), half: [0, 180].map(y => ({ y })), cross: [{}] };
const clean = o => Object.fromEntries(Object.entries(o).filter(([k, v]) => v && !(k === 'weight' && v === 1)));
fs.rmSync(mc.abs(P), { recursive: true, force: true });
mc.json('src/main/resources/resourcepacks/wasteland/pack.mcmeta', { pack: { description: 'Wasteland block variants', min_format: 75, max_format: 9999 } });
for (const name in OUT) {
  const { list, turn, top, faces, block = name } = OUT[name], models = list.map(([im, q, glow, side, sglow], i) => {
    const n = `${name}_${i}`; if (i === 0) { im.save(A + (faces ? name + '_top' : name) + '.png'); if (side) side.save(A + name + '_side.png'); if (top) top.save(A + name + '_top.png'); }
    const shine = glow && lum(glow) ? tex(glow, n + '_glow') : null, face = tex(im, n);
    if (turn === 'cross') { const pl = r => [[[.8, 0, 8], [15.2, 16, 8], ['north', 'south']], [[8, 0, .8], [8, 16, 15.2], ['west', 'east']]].map(([from, to, d]) => ({ from, to, rotation: { origin: [8, 8, 8], axis: 'y', angle: 45, rescale: true }, shade: false, ...(r === '#glow' ? { light_emission: 15 } : {}), faces: Object.fromEntries(d.map(k => [k, { uv: [0, 0, 16, 16], texture: r }])) })); return [model(n, { ambientocclusion: false, textures: { cross: face, particle: face, ...(shine ? { glow: shine } : {}) }, elements: [...pl('#cross'), ...(shine ? pl('#glow') : [])] }), q]; }
    if (faces) { const sd = tex(side, n + '_side'), sg = sglow && lum(sglow) ? tex(sglow, n + '_side_glow') : null; return [model(n, cubeModel({ particle: sd, side: sd, up: face, down: 'uranium:block/contaminated_dirt', ...(shine ? { glow: shine } : {}), ...(sg ? { sglow: sg } : {}) }, [...(shine ? [box(d => d === 'up' && '#glow', LIT)] : []), ...(sg ? [box(d => d !== 'up' && d !== 'down' && '#sglow', LIT)] : [])])), q]; }
    if (turn === 'log') return [model(n, cubeModel({ particle: face, side: face, end: `uranium:block/${name}_top`, ...(shine ? { glow: shine } : {}) }, shine ? [box(d => d !== 'up' && d !== 'down' && '#glow', LIT)] : [])), q];
    return [model(n, shine ? cubeModel({ particle: face, side: face, end: face, glow: shine }, [box(() => '#glow', LIT)]) : { parent: 'minecraft:block/cube_all', textures: { all: face } }), q]; });
  const all = models.flatMap(([m, q]) => (TURN[turn] || TURN.y).map(t => clean({ model: m, ...t, weight: q })));
  mc.json(`${P}blockstates/${block}.json`, { variants: turn === 'log' ? Object.fromEntries([['x', { x: 90, y: 90 }], ['y', {}], ['z', { x: 90 }]].map(([a, t]) => ['axis=' + a, models.flatMap(([m, q]) => a === 'y' ? TURN.y.map(r => clean({ model: m, ...r, weight: q })) : [clean({ model: m, ...t, weight: q })])])) : { '': all } });
}
const over = {}; for (const k in ORE) over[k] = ORE[k].map(([im, g], i) => ({ im, face: tex(im, `ore_${k}_${i}`), glow: g ? tex(g, `ore_${k}_${i}_glow`) : null }));
for (const [block, file, kind, rock] of TABLE) {
  const full = i => { const im = copy(ROCKS[rock]); im.blit(over[kind][i].im, 0, 0); return im; }; full(0).save(A + file + '.png'); if (file.endsWith('_side')) full(1).save(A + file.replace('_side', '_top') + '.png');
  const models = over[kind].map((o, i) => model(`${block}_${i}`, cubeModel({ particle: `minecraft:block/${rock}`, side: `minecraft:block/${rock}`, end: `minecraft:block/${rock}${rock === 'deepslate' ? '_top' : ''}`, ore: o.face, ...(o.glow ? { glow: o.glow } : {}) }, [box(() => '#ore'), ...(o.glow ? [box(() => '#glow', LIT)] : [])])));
  mc.json(`${P}blockstates/${block}.json`, { variants: { '': models.flatMap(m => [0, 180].map(y => clean({ model: m, y }))) } });
}
if (process.argv[2]) { // planche : chaque variante sur 3 x 3 blocs
  const rows = [...Object.values(OUT).flatMap(o => [...o.list.map(l => l[0]), ...o.list.map(l => l[3]).filter(Boolean), ...(o.top ? [o.top] : [])]), ...TABLE.map(([, f]) => Img.load(A + f + '.png'))], Z = 192, C = 12, p = new Img(C * (Z + 4), Math.ceil(rows.length / C) * (Z + 4)); for (let i = 0; i < p.w * p.h; i++) p.d.set([70, 72, 78, 255], i * 4);
  rows.forEach((im, i) => { for (let y = 0; y < Z; y++) for (let x = 0; x < Z; x++) { const c = im.get(Math.floor(x * 64 / Z) % im.w, Math.floor(y * 64 / Z) % im.h); if (c[3]) p.set(i % C * (Z + 4) + 2 + x, Math.floor(i / C) * (Z + 4) + 2 + y, c); } }); p.save(process.argv[2]); console.log(rows.length, 'images'); }
