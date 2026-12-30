// Direction artistique des blocs (2026-12-30) : matieres, plaques et pinceau communs a pupitres.js et a blocs.js. Rien n'est ecrit ici.
const { cube, M, density } = require('./blocks.js'), { hex, mul, mix, h2, vn, clamp, fbm } = require('./art.js');
const FONT = { A: '010101111101101', B: '110101110101110', C: '011100100100011', D: '110101101101110', E: '111100110100111', F: '111100110100100', G: '011100101101011', H: '101101111101101', I: '111010010010111', K: '101101110101101', L: '100100100100111', M: '101111111101101', N: '110101101101101', O: '010101101101010', P: '111101111100100', Q: '010101101110011', R: '110101110101101', S: '011100010001110', T: '111010010010010', U: '101101101101111', V: '101101101101010', W: '101101111111101', X: '101101010101101', Y: '101101010010010', Z: '111001010100111', 0: '111101101101111', 1: '010110010010111', 2: '110001010100111', 3: '110001010001110', 8: '111101111101111', 9: '111101111001110', '-': '000000111000000' };

// ------------------------------------------------------------------ matieres, celles des grandes machines (structures.js)
const p = M.paint, iron = p('#6a6058', .3), iron2 = p('#574e47', .34), slate = p('#566070', .4), navy = p('#3a4250', .46), blue = p('#2f62ae', .24), red = p('#b5281e', .16), drum = p('#b4b8b6', .34), rusty = p('#a85a22', .5), cream = p('#c9b98a', .3), orange = p('#c8641e', .3), olive = p('#5d6446', .34), white = p('#d5d8d6', .2), teal = p('#2f7f86', .3), soot = p('#2b2a2a', .3), violet = p('#5a4a8a', .24), { gun, steel, brass, vent, hazard } = M;
const copper = (x, y, w, h, s) => [...mul(hex('#c9693c'), (.78 + .42 * fbm((x + y) / 8, (x - y) / 26, s)) * (.96 + .08 * h2(x, y, s))), 0], winding = (x, y, w, h, s) => { const k = y % 4; return [...mul(hex(k === 3 ? '#5e2a14' : k === 0 ? '#f0a06a' : '#d0713e'), .85 + .3 * fbm(x / 7, y / 7, s)), 0]; };
const glowing = (a, c, d, spark) => (x, y, w, h, s) => { const n = clamp(vn(x / 5, y / 16, s) * 1.5 - .2), b = h2(x >> 1, y >> 1, s) > .93, e = Math.abs(y / h - .5) * 2; return [...(b ? hex(spark) : mix(mix(hex(a), hex(c), n), hex(d), clamp(e * e * .5))), 1]; };
const liq = { green: glowing('#2fae4a', '#b8ff7a', '#0f5a2a', '#f0ffd8'), aqua: glowing('#1f9aa8', '#9affea', '#0f4a5a', '#f2fdff'), violet: glowing('#7a3ad8', '#e0b8ff', '#3a1a7a', '#ffffff'), amber: glowing('#c8761a', '#ffe08a', '#6a3208', '#fff6d0'), yellow: glowing('#c8b01a', '#fff69a', '#6a5a08', '#ffffff'), milk: glowing('#b8d8d0', '#f8fffc', '#7aa8a0', '#ffffff'), pink: glowing('#d83a8a', '#ffc0e0', '#6a1a4a', '#ffffff'), oil: glowing('#7a3a08', '#ffb347', '#3a1a04', '#ffe9b0') }, pool = glowing('#1f7fe0', '#9be8ff', '#0f3f9a', '#f2fdff'), hotm = glowing('#ff7a1a', '#ffe08a', '#a82a08', '#fff6d0'), beamy = glowing('#3a5cff', '#c8e4ff', '#5a2ad8', '#ffffff');
const ember = (x, y, w, h, s) => { const q = Math.abs(Math.sin(x * .55 + Math.sin(y * .4 + s)) + Math.cos(y * .7 + s * 2)); return [255, Math.min(235, 80 + q * 80), 20 + q * 34, 1]; };
const crystal = (x, y, w, h, s) => { const c = ['#38e0d0', '#5ad8ff', '#9affff', '#5af0e0', '#e4ffff', '#3fb8e0'][Math.floor(h2(x >> 2, y >> 2, s) * 6)]; return [...mix(hex(c), [255, 255, 255], x % 4 === 0 || y % 4 === 0 ? .18 : 0), 1]; };
const rods = (x, y, w, h) => (w > h ? x : y) % 6 < 3 ? [...hex('#a8ff7a'), 1] : [...hex('#1c3a24'), 0], heap = (...cs) => (x, y, w, h, s) => [...mul(hex(cs[Math.floor(h2(x >> 1, y >> 1, s) * cs.length)]), .75 + .5 * h2(x, y, s + 4)), 0], belt = (x, y, w, h, s) => [...mul(hex('#26272a'), (x % 8 < 1 ? 1.7 : 1) * (.85 + .3 * h2(x, y, s))), 0];
const bed = (x, y) => x % 6 === 0 || y % 6 === 0 ? [...hex('#4fe08a'), .8] : [...hex('#0f3a26'), .4], leds = (x, y, w, h, s) => x % 4 < 2 && y > 0 && y < h - 1 ? [...hex(['#ff4a3a', '#ffb03a', '#4fe06a', '#4f9cff'][Math.floor(h2(x >> 2, 1, s) * 4)]), 1] : [...hex('#15181c'), 0];
const brick = (x, y, w, h, s) => { const r = y >> 3, q = x + (r % 2 ? 8 : 0); return y % 8 === 7 || q % 16 === 15 ? [86, 72, 66, 0] : [146 + h2(q >> 4, r, s) * 34 + h2(x, y, s) * 10, 74 + h2(q >> 4, r, s + 1) * 18, 56, 0]; }, wood = (x, y, w, h, s) => y % 16 === 15 ? [...hex('#3f2816'), 0] : [...mul(hex('#7a5230'), .86 + h2(y >> 4, 1, s) * .2 + h2(x >> 3, y, s) * .12), 0], wood2 = (x, y, w, h, s) => { const c = wood(x, y, w, h, s); return [...mul(c.slice(0, 3), .72), 0]; };
// Direction artistique du mod (2026-12-30, « il faudrait que les block soit dans la DA du mod ») : celle d'io_port et du concasseur. Acier bleu-noir, rouille brune, rayures fines, grilles noires, plaque noire a lettres creme, plinthe de danger ternie, petits voyants ; aucun accent vif.
density(8);
const DA = new Set(), da = f => (DA.add(f), f);
const rust = (c, x, y, s, lim) => { const n = fbm(x / 11, y / 11, s + 31); return n > lim ? mix(c, mul([96, 53, 34], .7 + .5 * h2(x, y, s + 2)), clamp((n - lim) * 14, 0, .9)) : c; };
const scratch = (x, y, w, h, s) => { for (let i = 0; i < Math.min(5, w * h / 900); i++) { const a = h2(i, 1, s) * 1.2 - .6, dx = x - h2(i, 2, s) * w, dy = y - h2(i, 3, s) * h; if (Math.abs(dy - dx * a) < .55 && dx >= 0 && dx < 7 + h2(i, 4, s) * 16) return true; } return false; };
const metal = (lo, hi, lim = .67) => da((x, y, w, h, s) => { let c = mul(mix(hex(lo), hex(hi), fbm(x / 19, y / 19, s)), .95 + .1 * h2(x, y, s)); c = rust(c, x, y, s, lim); if (scratch(x, y, w, h, s)) c = mix(c, [150, 158, 168], .38); return [...c, 0]; });
const hull = metal('#252b35', '#3a4250'), post = metal('#2d3440', '#444d5b', .64), collar = metal('#454d58', '#626b76', .66), pit = Object.assign(da(() => [11, 12, 15, 0]), { flat: true }), rim = da((x, y, w, h, s) => [...mul([98, 104, 112], .8 + .3 * h2(x, y, s)), 0]);
const danger = da((x, y, w, h, s) => { let c = (x + y) % 12 < 6 ? [158, 124, 32] : [27, 28, 31]; c = mul(c, .72 + .45 * fbm(x / 6, y / 6, s)); if (fbm(x / 5, y / 5, s + 9) > .66) c = [54, 58, 64]; return [...rust(c, x, y, s, .62), 0]; });
const grille = da((x, y, w, h) => x < 1 || y < 1 || x >= w - 1 || y >= h - 1 ? [98, 104, 112, 0] : y % 4 === 1 ? [52, 58, 66, 0] : y % 4 === 2 ? [27, 31, 36, 0] : [11, 12, 15, 0]);
const fan = da((x, y, w, h) => { const u = x + .5 - w / 2, v = y + .5 - h / 2, r = Math.hypot(u, v) / (w / 2), a = Math.atan2(v, u); if (r > 1) return [38, 44, 54, 0]; if (r > .92 || Math.abs(r - .62) < .025) return [98, 104, 112, 0]; if (r < .2) return [70, 76, 84, 0]; return Math.sin(a * 7 + r * 5) > .15 ? [44, 49, 57, 0] : [11, 12, 15, 0]; });
const worn = tint => { const c0 = hex(tint), L = .3 * c0[0] + .59 * c0[1] + .11 * c0[2], c1 = mul(mix([L, L, L], c0, .62), .6); return da((x, y, w, h, s) => { let c = mul(c1, .8 + .35 * fbm(x / 9, y / 9, s)); if (fbm(x / 5, y / 5, s + 5) > .64) c = [58, 64, 73]; return [...rust(c, x, y, s, .66), 0]; }); };
/** Ternit une matiere vive des mecanismes. */
const graded = new Map(), grade = m => { if (DA.has(m)) return m; if (!graded.has(m)) graded.set(m, (x, y, w, h, s) => { const [r, g, b, e] = m(x, y, w, h, s), L = .3 * r + .59 * g + .11 * b, own = e >= .3, c = mix([L, L, L], [r, g, b], own ? .78 : .55), k = own ? .8 : .58; return own ? [...mul(c, k), e] : [...rust([c[0] * k * .95, c[1] * k, c[2] * k * 1.08], x, y, s, .7), e]; }); graded.get(m).px = 5; return graded.get(m); };
const plaque = txt => da((x, y, w, h) => { const n = txt.length * 8 - 2, i = x - ((w - n) >> 1), j = y - ((h - 10) >> 1); if (x < 1 || y < 1 || x >= w - 1 || y >= h - 1) return [128, 130, 130, 0]; if (i >= 0 && i < n && i % 8 < 6 && j >= 0 && j < 10 && FONT[txt[i >> 3]][(j >> 1) * 3 + (i % 8 >> 1)] === '1') return [214, 206, 182, 0]; return [20, 21, 24, 0]; });

// ------------------------------------------------------------------ matieres peintes : le detail est dans la texture, pas dans le nombre de cubes
const LO = [13, 15, 19], HI = [126, 134, 144], smooth = f => Object.assign(da(f), { smooth: true }), of = (m, a) => m(...a).slice(0, 3);
/** Tete de boulon de 5 pixels centree en (cx, cy), ou null. */
const bolt = (x, y, cx, cy) => { const u = x - cx, v = y - cy, r = Math.hypot(u, v); return r > 2.4 ? null : r > 1.7 ? LO : u + v < 0 ? HI : [76, 84, 94]; };
/** Tole : joint grave a « inset » pixels du bord, boulons aux coins (et tous les « every » pixels). */
const plated = (m, { inset = 9, every = 0 } = {}) => da((x, y, w, h, s) => {
  const c = of(m, [x, y, w, h, s]), q = Math.min(x, y, w - 1 - x, h - 1 - y); if (w < 28 || h < 20) return [...c, 0];
  if (q === inset) return [...mul(c, .42), 0]; if (q === inset + 1) return [...mul(c, 1.28), 0];
  const k = (inset - 1) / 2, near = (v, n) => { if (!every) return v < n / 2 ? k : n - 1 - k; const c = Math.max(1, Math.round((n - 1 - 2 * k) / every)), t = (n - 1 - 2 * k) / c; return k + Math.round((v - k) / t) * t; };
  if (q < inset) { const e = bolt(x, y, Math.round(near(x, w)), Math.round(near(y, h))); if (e) return [...e, 0]; }
  return [...c, 0];
});
/** Peinture en anneaux autour du centre de la face : [rayon en unites, (r, angle, x, y, graine) -> couleur], du centre vers le bord. */
const radial = (...rings) => smooth((x, y, w, h, s) => { const u = x + .5 - w / 2, v = y + .5 - h / 2, r = Math.hypot(u, v) / 8, a = Math.atan2(v, u), k = rings.findIndex(q => r < q[0]), [R, m] = rings[k < 0 ? rings.length - 1 : k]; let c = m(r, a, u + 200, v + 200, s); if (r > R - .16) c = mul(c, .55); return [...c, 0]; });
const flat = m => (r, a, x, y, s) => of(m, [x | 0, y | 0, 400, 400, s]), dark = () => LO, ringed = (m, n, at, size = .34) => (r, a, x, y, s) => { const t = (a / Math.PI / 2 * n % 1 + 1) % 1 - .5, d = Math.hypot(t * 2 * Math.PI * at / n, r - at); return d < size * .62 ? (t < 0 ? HI : [82, 90, 100]) : d < size ? LO : flat(m)(r, a, x, y, s); };
const porcelain = (col, step = 6) => da((x, y, w, h, s) => [...mul(hex(col), (y % step === 0 ? 1.25 : y % step === step - 1 ? .62 : 1) * (x > w * .2 && x < w * .34 ? 1.2 : 1) * (.92 + .14 * fbm(x / 6, y / 6, s))), 0]);

// ------------------------------------------------------------------ pinceau : tout se dessine face au nord (z 0 devant, z vers le fond), puis se porte sur une autre face
const DIR = { north: [0, 0, -1], south: [0, 0, 1], west: [-1, 0, 0], east: [1, 0, 0], up: [0, 1, 0], down: [0, -1, 0] }, dirOf = v => Object.keys(DIR).find(d => DIR[d].every((q, i) => q === v[i]));
/** Tour qui porte le nord sur chaque face (autour du centre du bloc). */
const TURN = { north: v => v, east: ([x, y, z]) => [-z, y, x], south: ([x, y, z]) => [-x, y, -z], west: ([x, y, z]) => [z, y, -x], up: ([x, y, z]) => [x, -z, y], down: ([x, y, z]) => [x, z, -y] };
const lit = (n = 13) => ({ light: n });
function brush(list, to, whole = false) { // whole : piece du chassis, visible aussi de dos
  const T = TURN[to], P = v => T(v.map(q => q - 8)).map(q => Math.round((q + 8) * 1e4) / 1e4);
  const b = (x, y, z, w, h, d, m, o = {}) => { const a = P([x, y, z]), e = P([x + w, y + h, z + d]), lo = a.map((v, i) => Math.min(v, e[i])), q = cube(...lo, ...a.map((v, i) => Math.abs(e[i] - v)), grade(m));
    if (o.light) q.light = Math.min(o.light, 9); if (!whole) q.skip = [dirOf(T(DIR.south).map(v => v + 0))]; if (o.thin) q.thin = true;
    if (o.faces) q.faces = Object.fromEntries(Object.entries(o.faces).map(([d, f]) => [dirOf(T(DIR[d]).map(v => v + 0)), grade(f)]));
    if (o.rot) { const [ax, ang, at] = o.rot, v = T({ x: [1, 0, 0], y: [0, 1, 0], z: [0, 0, 1] }[ax]), i = v.findIndex(Boolean); q.rot = ['xyz'[i], ang * v[i], P(at || [x + w / 2, y + h / 2, z + d / 2])]; }
    list.push(q); return g; };
  /** Octogone de rayon r : quatre lames, a peine decalees en profondeur pour ne pas scintiller. */
  const oct = (put, m, o = {}) => { for (let i = 0; i < 4; i++) put(i, m, o); return g; }, C = .414;
  const g = { b,
    disc: (x, y, z, r, d, m, o = {}) => oct((i, m, o) => { const e = i * .02, w = i % 2 ? r * C : r, h = i % 2 ? r : r * C; b(x - w, y - h, z + e, w * 2, h * 2, d - e, m, { ...o, ...(i > 1 ? { rot: ['z', 45, [x, y, z]] } : {}) }); }, m, o),
    tubeH: (x, y, z, r, len, m, o = {}) => oct((i, m, o) => { const e = i * .02, h = i % 2 ? r * C : r, d = i % 2 ? r : r * C; b(x + e, y - h, z - d, len - 2 * e, h * 2, d * 2, m, { ...o, ...(i > 1 ? { rot: ['x', 45, [x, y, z]] } : {}) }); }, m, o),
    tubeV: (x, y, z, r, len, m, o = {}) => oct((i, m, o) => { const e = i * .02, w = i % 2 ? r * C : r, d = i % 2 ? r : r * C; b(x - w, y + e, z - d, w * 2, len - 2 * e, d * 2, m, { ...o, ...(i > 1 ? { rot: ['y', 45, [x, y, z]] } : {}) }); }, m, o),
    wheel: (x, y, z, r, m = red) => { for (const a of [0, 45, -45, 90]) b(x - r, y - .35, z, r * 2, .7, .6, m, { rot: ['z', a === 90 ? 0 : a, [x, y, z]] }); b(x - .35, y - r, z, .7, r * 2, .6, m); return g.disc(x, y, z - .3, .9, 1, brass); },
    bolts: (x, y, z, r, n, m = drum) => { for (let i = 0; i < n; i++) { const a = (i + .5) * 2 * Math.PI / n; b(x + Math.cos(a) * r - .4, y + Math.sin(a) * r - .4, z, .8, .8, .5, m); } return g; } };
  return g;
}

module.exports = { FONT, p, iron, iron2, slate, navy, blue, red, drum, rusty, cream, orange, olive, white, teal, soot, violet, gun, steel, brass, vent, hazard, copper, winding, glowing, liq, pool, hotm, beamy, ember, crystal, rods, heap, belt, bed, leds, brick, wood, wood2, DA, da, rust, scratch, metal, hull, post, collar, pit, rim, danger, grille, fan, worn, graded, grade, plaque, DIR, dirOf, TURN, lit, brush, LO, HI, smooth, of, bolt, plated, radial, flat, dark, ringed, porcelain };
