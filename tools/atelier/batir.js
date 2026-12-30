// Sculpture de structures (2026-12-30) : des formes taillees au demi-bloc. Chaque forme est une distance signee f(x, y, z) (negative dedans) ; chaque case regarde ses huit huitiemes et prend
// le bloc plein, l'escalier ou la dalle qui leur ressemble le plus : courbes, arcs, plumes et lames sans marches. Repere : x, z depuis le centre du site, y depuis le sol (0 = dessus du dallage), 1 unite = 1 bloc.
const fs = require('fs'), zlib = require('zlib');
const { h2, clamp } = require('./art.js'), V = s => 'minecraft:' + s, U = s => 'uranium:' + s;

// ------------------------------------------------------------------ hasard et bruit
const h3 = (x, y, z, s = 0) => h2(Math.round(x) + Math.round(y) * 157, Math.round(z) + Math.round(y) * 31, s);
const n3 = (x, y, z, s = 0) => { const i = Math.floor(x), j = Math.floor(y), k = Math.floor(z), e = v => v * v * (3 - 2 * v), u = e(x - i), v = e(y - j), w = e(z - k), L = (a, b, t) => a + (b - a) * t, g = (a, b, c) => h3(i + a, j + b, k + c, s); return L(L(L(g(0, 0, 0), g(1, 0, 0), u), L(g(0, 1, 0), g(1, 1, 0), u), v), L(L(g(0, 0, 1), g(1, 0, 1), u), L(g(0, 1, 1), g(1, 1, 1), u), v), w); };

// ------------------------------------------------------------------ formes
const D2R = Math.PI / 180, S = {
  sph: ([a, b, c], r) => (x, y, z) => Math.hypot(x - a, y - b, z - c) - r,
  ell: ([a, b, c], [p, q, r]) => (x, y, z) => { const u = (x - a) / p, v = (y - b) / q, w = (z - c) / r, k = Math.hypot(u, v, w); return (k - 1) * Math.min(p, q, r) * Math.min(1.6, .5 + k * .5); },
  box: ([a, b, c], [p, q, r], e = 0) => (x, y, z) => { const u = Math.abs(x - a) - p + e, v = Math.abs(y - b) - q + e, w = Math.abs(z - c) - r + e; return Math.hypot(Math.max(u, 0), Math.max(v, 0), Math.max(w, 0)) + Math.min(0, Math.max(u, v, w)) - e; },
  /** Cylindre vertical, ou prisme a n cotes. r1 : rayon en haut. */
  cyl: ([a, b, c], r, h, r1 = r, n = 0, turn = 0) => (x, y, z) => { const u = x - a, w = z - c, t = clamp((y - b) / h), R = r + (r1 - r) * t; let q = Math.hypot(u, w); if (n) { const s = Math.PI * 2 / n, g = Math.atan2(w, u) + turn * D2R; q *= Math.cos(((g % s) + s * 1.5) % s - s / 2); } return Math.max(q - R, b - y, y - b - h); },
  /** Trait rond de a a b. */
  cap: (a, b, r, r1 = r) => { const d = b.map((v, i) => v - a[i]), l = d.reduce((s, v) => s + v * v, 0) || 1; return (x, y, z) => { const p = [x - a[0], y - a[1], z - a[2]], t = clamp((p[0] * d[0] + p[1] * d[1] + p[2] * d[2]) / l); return Math.hypot(p[0] - d[0] * t, p[1] - d[1] * t, p[2] - d[2] * t) - (r + (r1 - r) * t); }; },
  tor: ([a, b, c], R, r, ax = 'y', sq = 0) => (x, y, z) => { const p = [x - a, y - b, z - c], k = { x: 0, y: 1, z: 2 }[ax], o = p.filter((_, i) => i !== k), q = Math.hypot(...o) - R; return sq ? Math.max(Math.abs(q) - r, Math.abs(p[k]) - sq) : Math.hypot(q, p[k]) - r; },
  uni: (...f) => (x, y, z) => { let m = 1e9; for (const g of f) m = Math.min(m, g(x, y, z)); return m; },
  int: (...f) => (x, y, z) => { let m = -1e9; for (const g of f) m = Math.max(m, g(x, y, z)); return m; },
  sub: (a, ...f) => (x, y, z) => { let m = a(x, y, z); for (const g of f) m = Math.max(m, -g(x, y, z)); return m; },
  mix: (a, b, k = 1) => (x, y, z) => { const p = a(x, y, z), q = b(x, y, z), h = clamp(.5 + (q - p) / k * .5); return q + (p - q) * h - k * h * (1 - h); },
  mov: (f, a, b, c) => (x, y, z) => f(x - a, y - b, z - c),
  /** Tourne la forme de deg autour de l'axe, au point o. */
  rot: (f, ax, deg, o = [0, 0, 0]) => { const a = -deg * D2R, c = Math.cos(a), s = Math.sin(a); return (x, y, z) => { x -= o[0]; y -= o[1]; z -= o[2]; const p = ax === 'x' ? [x, y * c - z * s, y * s + z * c] : ax === 'y' ? [x * c + z * s, y, -x * s + z * c] : [x * c - y * s, x * s + y * c, z]; return f(p[0] + o[0], p[1] + o[1], p[2] + o[2]); }; },
  mir: f => (x, y, z) => f(Math.abs(x), y, z),
  /** n copies autour de l'axe vertical, la premiere vers +x tourne de ph ; keep(i) en retire. */
  ring: (f, n, ph = 0, keep = null) => (x, y, z) => { const s = Math.PI * 2 / n, g = Math.atan2(z, x) - ph * D2R, i = Math.round(g / s), q = Math.hypot(x, z), a = g - i * s; return keep && !keep(((i % n) + n) % n) ? 9 : f(Math.cos(a) * q, y, Math.sin(a) * q); },
  /** Forme plate (u, v) -> distance, epaissie le long d'un axe entre a et b. */
  ext: (f, ax, a, b) => (x, y, z) => { const [u, v, w] = ax === 'z' ? [x, y, z] : ax === 'x' ? [z, y, x] : [x, z, y]; return Math.max(f(u, v), a - w, w - b); },
  rough: (f, amp, sc = 3, s = 1) => (x, y, z) => f(x, y, z) + (n3(x / sc, y / sc, z / sc, s) - .5) * 2 * amp,
  shell: (f, t) => (x, y, z) => Math.abs(f(x, y, z)) - t,
  /** Ruine : la forme s'effrite au-dessus de la hauteur top(x, z). */
  ruin: (f, top, amp = 3, sc = 3.2, s = 5) => (x, y, z) => Math.max(f(x, y, z), y - (typeof top === 'function' ? top(x, z) : top) - (n3(x / sc, y / sc * .6, z / sc, s) - .5) * 2 * amp),
};
/** Dessins plats. */
const P = {
  disc: (r, a = 0, b = 0) => (u, v) => Math.hypot(u - a, v - b) - r, rect: (p, q, a = 0, b = 0) => (u, v) => Math.max(Math.abs(u - a) - p, Math.abs(v - b) - q),
  /** Arc brise : demi-largeur w, naissance h, pointe plus haute que le plein cintre. */
  gothic: (w, h, k = 1.5) => (u, v) => v < h ? Math.max(Math.abs(u) - w, -v) : Math.hypot(Math.abs(u) + w * (k - 1), v - h) - w * k,
  poly: pts => (u, v) => { let d = 1e9, s = 1; for (let i = 0, j = pts.length - 1; i < pts.length; j = i++) { const [ax, ay] = pts[i], [bx, by] = pts[j], ex = bx - ax, ey = by - ay, wx = u - ax, wy = v - ay, t = clamp((wx * ex + wy * ey) / (ex * ex + ey * ey)); d = Math.min(d, Math.hypot(wx - ex * t, wy - ey * t)); if ((ay > v) !== (by > v) && u < (bx - ax) * (v - ay) / (by - ay) + ax) s = -s; } return s * d; },
  sub: (a, ...f) => (u, v) => Math.max(a(u, v), ...f.map(g => -g(u, v))), uni: (...f) => (u, v) => Math.min(...f.map(g => g(u, v))), int: (...f) => (u, v) => Math.max(...f.map(g => g(u, v))),
  /** Roue dentee. */
  gear: (r, n, tooth = 1.6, hub = 1.4, spokes = 4, rim = 2.2) => (u, v) => { const q = Math.hypot(u, v), a = Math.atan2(v, u), k = Math.PI * 2 / n, t = Math.abs(((a % k) + k * 1.5) % k - k / 2) * q, body = Math.min(q - r, Math.max(q - r - tooth, t - r * k / 4.2)), hole = Math.max(q - r + rim, hub - q), s = Math.PI * 2 / spokes, d = Math.abs(((a % s) + s * 1.5) % s - s / 2) * q; return Math.max(body, -Math.max(hole, .75 - d)); },
};

// ------------------------------------------------------------------ matieres : une famille = plein, escalier, dalle, muret
const fam = (full, base) => ({ full: full.includes(':') ? full : V(full), base: base && (base.includes(':') ? base : V(base)) });
const FAM = Object.fromEntries(Object.entries({
  pbb: ['polished_blackstone_bricks', 'polished_blackstone_brick'], cpbb: ['cracked_polished_blackstone_bricks', 'polished_blackstone_brick'], pb: ['polished_blackstone', 'polished_blackstone'], bs: ['blackstone', 'blackstone'], gbs: ['gilded_blackstone', 'blackstone'], basalt: ['smooth_basalt', 'cobbled_deepslate'],
  dt: ['deepslate_tiles', 'deepslate_tile'], cdt: ['cracked_deepslate_tiles', 'deepslate_tile'], db: ['deepslate_bricks', 'deepslate_brick'], pd: ['polished_deepslate', 'polished_deepslate'], cd: ['cobbled_deepslate', 'cobbled_deepslate'], tuff: ['tuff', 'tuff'], ptuff: ['polished_tuff', 'polished_tuff'], tb: ['tuff_bricks', 'tuff_brick'],
  sb: ['stone_bricks', 'stone_brick'], csb: ['cracked_stone_bricks', 'stone_brick'], msb: ['mossy_stone_bricks', 'mossy_stone_brick'], and: ['andesite', 'andesite'], pand: ['polished_andesite', 'polished_andesite'], calc: ['calcite', 'smooth_quartz'], sq: ['smooth_quartz', 'smooth_quartz'], qb: ['quartz_bricks', 'quartz'], q: ['quartz_block', 'quartz'], bone: ['bone_block', 'smooth_quartz'], pdio: ['polished_diorite', 'polished_diorite'],
  cu: ['waxed_cut_copper', 'waxed_cut_copper'], cu1: ['waxed_exposed_cut_copper', 'waxed_exposed_cut_copper'], cu2: ['waxed_weathered_cut_copper', 'waxed_weathered_cut_copper'], cu3: ['waxed_oxidized_cut_copper', 'waxed_oxidized_cut_copper'],
  nb: ['nether_bricks', 'nether_brick'], rnb: ['red_nether_bricks', 'red_nether_brick'], oak: ['dark_oak_planks', 'dark_oak'], crim: ['crimson_planks', 'crimson'], mang: ['mangrove_planks', 'mangrove'], purp: ['purpur_block', 'purpur'], sand: ['smooth_sandstone', 'smooth_sandstone'], esb: ['end_stone_bricks', 'end_stone_brick'], brick: ['bricks', 'brick'], mud: ['mud_bricks', 'mud_brick'], dpr: ['dark_prismarine', 'dark_prismarine'],
  steel: [U('industrial_casing'), 'polished_deepslate'], rust: [U('rusted_metal'), 'mud_brick'], conc: [U('weathered_concrete'), 'andesite'], rconc: [U('reinforcedconcrete'), 'polished_andesite'], lead: [U('blockdeplomb'), 'polished_andesite'], corium: [U('corium_crust'), 'blackstone'], trin: [U('trinitite'), 'dark_prismarine'], scorch: [U('scorched_sand'), 'smooth_sandstone'], obs: ['obsidian', 'polished_blackstone'],
}).map(([k, v]) => [k, fam(...v)]));
const one = b => ({ full: b.includes(':') ? b : V(b) }); // sans escalier ni dalle
/** Degrade : la liste va du premier au dernier quand f passe de 0 a 1 ; taches de taille sc, bords casses. */
const ramp = (list, f, { j = .2, sc = 3.4, s = 1 } = {}) => (x, y, z) => list[clamp(Math.floor((f(x, y, z) + (n3(x / sc, y / sc, z / sc, s) - .5) * 2 * j + (h3(x, y, z, s + 9) - .5) * j) * list.length), 0, list.length - 1)];
/** Melange par taches : chaque matiere garde ses places. */
const blend = (list, { sc = 3, s = 1, j = .35 } = {}) => ramp(list, () => .5, { j: j + .3, sc, s });

// ------------------------------------------------------------------ quel bloc pour ces huit huitiemes ? bit = x + 2 z + 4 y (x : est, z : sud, y : haut)
const PIECES = (() => {
  const o = [[255, null], [15, ['slab', 'type=bottom']], [240, ['slab', 'type=top']]], F = { north: [0, -1], east: [1, 0], south: [0, 1], west: [-1, 0] }, CCW = { north: 'west', west: 'south', south: 'east', east: 'north' }, CW = { north: 'east', east: 'south', south: 'west', west: 'north' };
  const half = d => { let b = 0; for (let x = 0; x < 2; x++) for (let z = 0; z < 2; z++) if ((F[d][0] ? (F[d][0] > 0) === (x === 1) : (F[d][1] > 0) === (z === 1))) b |= 1 << (x + 2 * z); return b; };
  for (const [h, base, sh] of [['bottom', 15, 4], ['top', 240, 0]]) for (const f in F) { const a = half(f), l = half(CCW[f]), r = half(CW[f]); for (const [shape, m] of [['straight', a], ['outer_left', a & l], ['outer_right', a & r], ['inner_left', a | l], ['inner_right', a | r]]) o.push([base | m << sh, ['stairs', `facing=${f},half=${h},shape=${shape}`]]); }
  return o;
})();
const bits = n => { let c = 0; for (; n; n &= n - 1) c++; return c; }, BEST = Array.from({ length: 256 }, (_, m) => { const lo = m & 15, hi = m >> 4, c = bits(m); if (!c) return 0; if (lo === hi) return bits(lo) >= 2 ? PIECES[0] : 0; let b = 0, d = c; for (const p of PIECES) { const k = bits(m ^ p[0]) + (p[0] === 255 ? .1 : 0); if (k < d) { d = k; b = p; } } return b; });
const name = (f, [m, p]) => !p ? f.full : `${f.base}_${p[0]}[${p[1]},waterlogged=false]`;

// ------------------------------------------------------------------ le site
class Site {
  /** N x H x N cases, SOL couches enterrees. */
  constructor(N, H, SOL, seed) { Object.assign(this, { N, H, SOL, C: N - 1 >> 1, seed, g: new Map() }); }
  k(x, y, z) { const X = Math.round(x) + this.C, Y = Math.round(y) + this.SOL, Z = Math.round(z) + this.C; return X < 0 || Y < 0 || Z < 0 || X >= this.N || Y >= this.H || Z >= this.N ? -1 : (Y * this.N + Z) * this.N + X; }
  get(x, y, z) { return this.g.get(this.k(x, y, z))?.b; }
  void_(x, y, z) { const b = this.get(x, y, z); return !b || b === V('air'); }
  put(x, y, z, b, nbt) { const k = this.k(x, y, z); if (typeof b === 'function') b = b(Math.round(x), Math.round(y), Math.round(z)); if (k >= 0) this.g.set(k, { b: b.full || b, nbt }); return this; }
  /** Taille f dans la matiere m (famille, bloc, ou fonction de la place). keep : ne recouvre rien ; on : seulement sur des blocs deja la ; b : limites [x0, y0, z0, x1, y1, z1]. */
  carve(f, m, { b = null, keep = false, on = false, full = false } = {}) {
    const C = this.C, [x0, y0, z0, x1, y1, z1] = b ? b.map(Math.round) : [-C, -this.SOL, -C, C, this.H - this.SOL - 1, C];
    for (let y = y0; y <= y1; y++) for (let z = z0; z <= z1; z++) for (let x = x0; x <= x1; x++) {
      if (f(x, y + .5, z) > 1) continue; if ((keep || on) && this.void_(x, y, z) === on) continue;
      let o = 0; for (let i = 0; i < 8; i++) if (f(x + (i & 1 ? .25 : -.25), y + (i & 4 ? .75 : .25), z + (i & 2 ? .25 : -.25)) < 0) o |= 1 << i;
      let q = typeof m === 'function' ? m(x, y, z) : m; if (!q) continue; if (typeof q === 'string') q = one(q);
      const p = q.base && !full ? BEST[o] : bits(o) >= 4 ? PIECES[0] : 0; if (p) this.put(x, y, z, name(q, p));
    } return this;
  }
  /** Vide la forme (cases a moitie dedans ou plus). */
  cut(f, b = null) { return this.carve(f, V('air'), { b, full: true }); }
  /** Repeint les blocs pleins ou tailles deja poses : m(x, y, z) donne une famille, ou rien. */
  paint(m) { for (const [k, v] of this.g) { if (v.b === V('air') || v.nbt) continue; const N = this.N, x = k % N - this.C, z = Math.floor(k / N) % N - this.C, y = Math.floor(k / N / N) - this.SOL, f = m(x, y, z, v.b); if (!f) continue; const t = v.b.match(/_(stairs|slab)\[(.*)]$/); v.b = typeof f === 'string' ? (t ? v.b : f) : t ? (f.base ? `${f.base}_${t[1]}[${t[2]}]` : v.b) : f.full; } return this; }
  /** Terrain : fondations, dallage top(x, z), et de l'air au-dessus. */
  ground(r, top, under, clear) {
    const C = this.C; for (let x = -C; x <= C; x++) for (let z = -C; z <= C; z++) { const q = Math.hypot(x, z) + (n3(x / 5, 0, z / 5, this.seed) - .5) * 1.4; if (q > r) continue; for (let y = -this.SOL; y < -1; y++) if (q < r + (y + 1) * .55) this.put(x, y, z, under); this.put(x, -1, z, top); for (let y = 0; y < clear; y++) this.put(x, y, z, V('air')); } return this;
  }
  chest(x, y, z, f, t) { return this.put(x, y, z, `minecraft:chest[facing=${f},type=single,waterlogged=false]`, { id: 'minecraft:chest', LootTable: 'uranium:chests/' + t }); }
  altar(n, y = 0, f = 'south') { return this.put(0, y, 0, `uranium:boss_altar[boss=${n},facing=${f}]`); }
  /** Chaine qui pend de a vers b (fleche s) : maillons poses dans le sens du trait. */
  chain(a, b, s = 3, block = V('iron_chain')) {
    const n = Math.ceil(Math.hypot(b[0] - a[0], b[1] - a[1], b[2] - a[2]) * 3), pt = i => { const t = i / n; return [a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t - Math.sin(Math.PI * t) * s, a[2] + (b[2] - a[2]) * t].map(Math.round); }; let last = null;
    const lay = (p, ax) => { if (this.void_(...p)) this.put(...p, `${block}[axis=${ax},waterlogged=false]`); };
    for (let i = 0; i <= n; i++) { const p = pt(i); if (!last) { last = p; continue; } while (last.some((v, j) => v !== p[j])) { const j = [0, 1, 2].reduce((m, k) => Math.abs(p[k] - last[k]) > Math.abs(p[m] - last[m]) ? k : m, 0); lay(last, 'xyz'[j]); last = last.map((v, k) => k === j ? v + Math.sign(p[k] - v) : v); } } return this;
  }
  /** Grosse chaine : maillons de deux blocs, un sur deux couche. */
  links(a, b, s, m, r = .95, w = .42) {
    const len = Math.hypot(b[0] - a[0], b[1] - a[1], b[2] - a[2]), n = Math.max(2, Math.round(len / (r * 2.1))), pt = t => [a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t - Math.sin(Math.PI * t) * s, a[2] + (b[2] - a[2]) * t];
    for (let i = 0; i <= n; i++) { const c = pt(i / n), e = pt(Math.min(1, i / n + .01)), f = pt(Math.max(0, i / n - .01)), d = e.map((v, k) => v - f[k]), l = Math.hypot(...d) || 1, u = d.map(v => v / l), q = Math.hypot(u[0], u[2]) || 1, side = i % 2 ? [u[2] / q, 0, -u[0] / q] : [-u[1] * u[0] / q, q, -u[1] * u[2] / q];
      this.carve((x, y, z) => { const p = [x - c[0], y - c[1], z - c[2]], A = (p[0] * u[0] + p[1] * u[1] + p[2] * u[2]) / 1.25, B = p[0] * side[0] + p[1] * side[1] + p[2] * side[2], C2 = Math.max(0, p[0] ** 2 + p[1] ** 2 + p[2] ** 2 - (A * 1.25) ** 2 - B * B); return Math.hypot(Math.hypot(A, B) - r, Math.sqrt(C2)) - w; }, m, { b: [c[0] - 3, c[1] - 3, c[2] - 3, c[0] + 3, c[1] + 3, c[2] + 3], keep: true }); } return this;
  }
  /** Relie murets, grilles et barrieres a leurs voisins, et retire les blocs seuls dans le vide. */
  finish() {
    const D = { north: [0, -1], south: [0, 1], east: [1, 0], west: [-1, 0] }, N = this.N;
    for (const [k, v] of [...this.g]) { if (v.b === V('air')) continue; const x = k % N - this.C, z = Math.floor(k / N) % N - this.C, y = Math.floor(k / N / N) - this.SOL; if (y > 0 && [[1, 0, 0], [-1, 0, 0], [0, 1, 0], [0, -1, 0], [0, 0, 1], [0, 0, -1]].every(([a, b, c]) => this.void_(x + a, y + b, z + c))) this.g.set(k, { b: V('air') }); }
    for (const [k, v] of this.g) { const m = v.b.match(/^minecraft:(\w+_wall|iron_bars|\w+_bars|\w+_pane|\w+_fence)$/); if (!m || /_(banner|torch|fan|sign|head)/.test(v.b)) continue; const x = k % N - this.C, z = Math.floor(k / N) % N - this.C, y = Math.floor(k / N / N) - this.SOL, wall = v.b.endsWith('_wall'), on = {};
      for (const d in D) { const o = this.get(x + D[d][0], y, z + D[d][1]); on[d] = !!o && o !== V('air') && !/_slab|_stairs|chain|lantern|rod|candle|altar|carpet|chest|torch|vine|pane$|web|air$/.test(o.replace(/glass_pane/, 'glass')); }
      const up = this.get(x, y + 1, z), tall = up && up !== V('air'), n = Object.values(on), line = on.north && on.south && !on.east && !on.west || on.east && on.west && !on.north && !on.south; v.b += wall ? `[${Object.entries(on).map(([d, q]) => `${d}=${q ? (tall ? 'tall' : 'low') : 'none'}`).join(',')},up=${!line || (tall && /_wall|lantern|rod/.test(up))},waterlogged=false]` : `[${Object.entries(on).map(([d, q]) => `${d}=${q}`).join(',')},waterlogged=false]`; }
    return this;
  }
}

// ------------------------------------------------------------------ ecriture : le .nbt, la generation, et l'element MCreator (verrouille) copie sur celui de la tour d'essai
const big = n => { const b = Buffer.alloc(4); b.writeInt32BE(n); return b; }, str = s => { const e = Buffer.from(s, 'utf8'), b = Buffer.alloc(2); b.writeUInt16BE(e.length); return Buffer.concat([b, e]); };
const type = v => typeof v === 'number' ? 3 : typeof v === 'string' ? 8 : Array.isArray(v) ? 9 : 10, pack = v => typeof v === 'number' ? big(v) : typeof v === 'string' ? str(v) : Array.isArray(v) ? Buffer.concat([Buffer.from([v.length ? type(v[0]) : 0]), big(v.length), ...v.map(pack)]) : Buffer.concat([...Object.entries(v).map(([k, w]) => Buffer.concat([Buffer.from([type(w)]), str(k), pack(w)])), Buffer.from([0])]);
/** Un seul ensemble pour les huit lieux de boss (sanctuaires.js l'ecrit) : une grille commune, donc jamais deux l'un sur l'autre. */
const SPACE = [14, 7];
/** id : structure ; el : element MCreator ; bio : biomes (noms d'elements). Etape « strongholds » : juste apres les autres structures de surface, pour qu'aucune ne recouvre un autel. */
function publish(mc, site, { id, el, bio }) {
  const { D, A } = mc, { N, H, SOL } = site, reg = s => s.replace(/([a-z])([A-Z])/g, '$1_$2').toLowerCase(), VAN = new Set(JSON.parse(fs.readFileSync(__dirname + '/essais/blocs_vanilla.json', 'utf8'))), pal = [], ix = {}, blocks = [];
  for (const [k, { b, nbt }] of [...site.g].sort((a, c) => a[0] - c[0])) { if (!(b in ix)) { ix[b] = pal.length; const m = b.match(/^([^[]+)(?:\[(.*)])?$/); pal.push({ Name: m[1], ...(m[2] ? { Properties: Object.fromEntries(m[2].split(',').map(s => s.split('='))) } : {}) }); } blocks.push({ pos: [k % N, Math.floor(k / N / N), Math.floor(k / N) % N], state: ix[b], ...(nbt ? { nbt } : {}) }); }
  for (const { Name } of pal) if (Name.startsWith('uranium:') ? !fs.existsSync(mc.abs(`${A}blockstates/${Name.slice(8)}.json`)) : !VAN.has(Name.slice(10))) throw new Error(id + ' : bloc inconnu ' + Name);
  fs.writeFileSync(mc.abs(`${D}structure/${id}.nbt`), zlib.gzipSync(Buffer.concat([Buffer.from([10]), str(''), pack({ DataVersion: 4790, size: [N, H, N], palette: pal, blocks, entities: [] })]), { level: 9 }));
  console.log(id, `${N}x${H}x${N}`, blocks.length, 'blocs', pal.length, 'sortes');
  mc.json(`${D}worldgen/template_pool/${id}.json`, { name: U(id), fallback: 'minecraft:empty', elements: [{ weight: 1, element: { element_type: 'minecraft:single_pool_element', location: U(id), projection: 'rigid', processors: { processors: [] } } }] });
  mc.json(`${D}worldgen/structure/${id}.json`, { type: 'minecraft:jigsaw', start_pool: U(id), size: 1, max_distance_from_center: 80, spawn_overrides: {}, step: 'strongholds', terrain_adaptation: 'beard_thin', start_height: { absolute: 1 - SOL }, project_start_to_heightmap: 'WORLD_SURFACE_WG', biomes: bio.map(b => U(reg(b))), use_expansion_hack: false });
  mc.json(`${D}tags/worldgen/structure/${id}.json`, { replace: false, values: [U(id)] });
  const d = JSON.parse(mc.read('elements/TestTower.mod.json')).definition; Object.assign(d, { structure: id, generationStep: 'STRONGHOLDS', spacing: SPACE[0], separation: SPACE[1], restrictionBiomes: bio.map(b => 'CUSTOM:' + b), useStartHeight: true, startHeightMin: 1 - SOL, startHeightMax: 1 - SOL });
  mc.element(el, 'structure', { path: '~/dimension_biome/wasteland/structures', locked: true, def: d, files: ['template_pool', 'structure'].map(k => `${D}worldgen/${k}/${id}.json`) });
}
module.exports = { S, P, FAM, one, fam, ramp, blend, Site, SPACE, publish, n3, h3, V, U, clamp };
