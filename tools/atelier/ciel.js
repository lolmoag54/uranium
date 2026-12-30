// Ciel du Wasteland (UraniumSky, assets/uranium/shaders/core/wasteland_sky) : bruit qui se repete sans raccord et silhouettes de l'horizon.
// node tools/atelier/ciel.js [apercu.png]      (MCreator FERME : le code du ciel est declare dans son registre)
const { Img, h2, clamp } = require('./art.js'), mc = require('./mc.js');
const OUT = mc.abs(`${mc.A}textures/environment/`);

// ------------------------------------------------------------------ bruit : R nuages, G detail, B cretes (aurores)
const N = 256, vn = (x, y, p, s) => { const i = Math.floor(x), j = Math.floor(y), u = x - i, v = y - j, a = u * u * (3 - 2 * u), b = v * v * (3 - 2 * v), h = (k, l) => h2((k % p + p) % p, (l % p + p) % p, s); return (h(i, j) * (1 - a) + h(i + 1, j) * a) * (1 - b) + (h(i, j + 1) * (1 - a) + h(i + 1, j + 1) * a) * b; };
const fbm = (x, y, p, s, n) => { let v = 0, k = .5; for (let o = 0; o < n; o++, k /= 2) v += k * vn(x * p * 2 ** o / N, y * p * 2 ** o / N, p * 2 ** o, s + o * 31); return v; };
const layer = f => { const v = new Float32Array(N * N); let lo = 9, hi = -9; for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) { const q = v[y * N + x] = f(x, y); lo = Math.min(lo, q); hi = Math.max(hi, q); } return v.map(q => (q - lo) / (hi - lo)); };
const R = layer((x, y) => fbm(x + 24 * fbm(x, y, 4, 5, 3), y + 24 * fbm(x, y, 4, 55, 3), 4, 1, 6)), G = layer((x, y) => fbm(x, y, 16, 2, 4)), B = layer((x, y) => 1 - Math.abs(2 * fbm(x, y, 3, 3, 3) / .875 - 1));
const noise = new Img(N, N);
for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) noise.set(x, y, [R, G, B].map(l => l[y * N + x] * 255));
noise.save(OUT + 'wasteland_noise.png');

// ------------------------------------------------------------------ horizon : R premier plan (centrale), G arriere-plan (ville, collines), B feux
const W = 2048, H = 128, near = new Uint8Array(W * H), far = new Uint8Array(W * H), lamp = new Uint8Array(W * H);
const dot = (m, x, y, v = 255) => { x = Math.round(x); y = Math.round(y); if (y >= 0 && y < H) m[(H - 1 - y) * W + ((x % W) + W) % W] = v; };
const col = (m, x, y0, y1, v) => { for (let y = Math.round(y0); y < y1; y++) dot(m, x, y, v); };
const box = (m, x, y, w, h, v) => { for (let i = 0; i < w; i++) col(m, x + i, y, y + h, v); };
const line = (m, x0, y0, x1, y1, v) => { const n = Math.ceil(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0))); for (let i = 0; i <= n; i++) dot(m, x0 + (x1 - x0) * i / n, y0 + (y1 - y0) * i / n, v); };
let seed = 7; const rnd = (a = 1, b) => { const v = h2(seed++, seed * 3, 91); return b === undefined ? v * a : a + v * (b - a); }, int = (a, b) => Math.floor(rnd(a, b + 1));
const hill = (m, base, amp, s) => { for (let x = 0; x < W; x++) { let v = 0, k = .5; for (let o = 0; o < 6; o++, k /= 2) { const p = 6 * 2 ** o, q = x * p / W, i = Math.floor(q), u = q - i, f = u * u * (3 - 2 * u); v += k * (h2(i % p, 0, s + o) * (1 - f) + h2((i + 1) % p, 0, s + o) * f); } col(m, x, 0, base + amp * Math.max(0, v - .28) * 1.7); } };
/** Tour de refroidissement : hyperboloide, levre ebrechee ou eventree. */
const tower = (m, x, h, w, broken) => { for (let i = -w; i <= w; i++) { let top = h - (broken ? Math.max(0, 14 * h2(i >> 2, 3, x) - 5 + (i > 0 ? i * .55 : 0)) : 1.5 * h2(i, 1, x)); for (let y = 0; y < top; y++) { const t = y / h, r = w * (.6 + .4 * Math.pow(Math.abs(t - .74) / .74, 1.7)); if (Math.abs(i) <= r) dot(m, x + i, y); } } };
const stack = (m, x, h, w = 3) => { for (let i = 0; i < w; i++) col(m, x + i, 0, h); box(m, x - 1, h - 3, w + 2, 1); box(m, x - 1, h * .6, w + 2, 1); dot(lamp, x + (w >> 1), h); dot(lamp, x + (w >> 1), h * .6); };
const dome = (m, x, r, base) => { box(m, x - r, 0, 2 * r + 1, base); for (let i = -r; i <= r; i++) col(m, x + i, base, base + Math.sqrt(r * r - i * i)); col(m, x, base + r, base + r + 7); dot(lamp, x, base + r + 7); };
const hall = (m, x, w, h) => { box(m, x, 0, w, h); for (let i = 0; i < w; i += 7) box(m, x + i, h, 3, 2); };
const pylon = (m, x, h) => { line(m, x - h * .13, 0, x, h); line(m, x + h * .13, 0, x, h); for (const k of [.58, .74, .9]) line(m, x - h * .2 * (1.25 - k), h * k, x + h * .2 * (1.25 - k), h * k); for (let y = 0; y < h * .55; y += 6) { const r = h * .13 * (1 - y / h), q = h * .13 * (1 - (y + 6) / h); line(m, x - r, y, x + q, y + 6); } };
const cable = (m, x0, y0, x1, y1, sag) => { for (let x = Math.ceil(x0); x <= x1; x++) { const t = (x - x0) / (x1 - x0); dot(m, x, y0 + (y1 - y0) * t - sag * 4 * t * (1 - t)); } };
const crane = (m, x, h, w) => { line(m, x, 0, x, h); line(m, x + 1, 0, x + 1, h); line(m, x - w * .3, h - 4, x + w, h - 4); line(m, x, h, x + w, h - 4); line(m, x, h, x - w * .3, h - 4); line(m, x + w * .7, h - 4, x + w * .7, h - 12); dot(lamp, x, h + 1); };
/** Immeuble en ruine : haut casse, fenetres vides. */
const ruin = (m, x, w, h) => { for (let i = 0; i < w; i++) { const top = h - (h2(i >> 1, 5, x) > .45 ? 9 * h2(i >> 1, 6, x) : 0) - (i > w * .6 ? 10 * h2(x, 9, 1) : 0); for (let y = 0; y < top; y++) if (!(i % 4 > 1 && y % 5 > 2 && i > 0 && i < w - 1 && h2(i >> 2, Math.floor(y / 5), x) > .5)) dot(m, x + i, y); } if (h2(x, 1, 1) > .5) col(m, x + (w >> 1), h - 8, h + 8); if (h2(x, 2, 2) > .8) dot(lamp, x + int(2, w - 3), int(5, h * .5), 90); };

hill(far, 5, 26, 11); hill(near, 2, 9, 23);
for (const c of [230, 940, 1560]) for (let i = 0, x = c - 130; i < 15; i++) { const w = int(8, 17), h = 16 + 42 * Math.exp(-(((x - c) / 75) ** 2)) * rnd(.55, 1.1); ruin(far, x, w, h); x += w + int(1, 6); }
for (const [c, k] of [[430, 1], [1230, .8], [1850, .9]]) { // centrales
  tower(near, c, 46 * k, Math.round(21 * k), false); tower(near, c + 50 * k, 43 * k, Math.round(20 * k), true); hall(near, c + 82 * k, 54 * k, 13 * k); dome(near, Math.round(c + 160 * k), Math.round(13 * k), 11 * k); stack(near, Math.round(c + 124 * k), 58 * k); stack(near, Math.round(c + 134 * k), 52 * k); hall(near, c - 74 * k, 38 * k, 9 * k); crane(near, Math.round(c - 52 * k), 34 * k, 26 * k);
}
let px = null; for (const x of [600, 660, 724, 786, 850, 905]) { const h = 27 + 5 * h2(x, 1, 4); pylon(near, x, h); if (px) for (const k of [.74, .9]) cable(near, px[0], px[1] * k, x, h * k, 4.5); px = [x, h]; }
px = null; for (const x of [1420, 1484, 1550, 1612, 1676]) { const h = 25 + 6 * h2(x, 2, 4); pylon(near, x, h); if (px) for (const k of [.74, .9]) cable(near, px[0], px[1] * k, x, h * k, 4); px = [x, h]; }
stack(near, 80, 40); crane(near, 120, 30, 20); stack(near, 1080, 44); hall(near, 1040, 34, 10); stack(near, 2000, 36);
const sky = new Img(W, H); for (let i = 0; i < W * H; i++) sky.d.set([near[i], far[i], lamp[i], 255], i * 4);
sky.save(OUT + 'wasteland_skyline.png');
mc.element('UraniumSky', 'code', { reg: 'uranium_sky', locked: true, path: mc.R.mod_elements.find(e => e.name === 'UraniumBosses').path, files: [`${mc.J}UraniumSky.java`] }); mc.save();
if (process.argv[2]) { const p = new Img(W, H + N); p.blit(sky, 0, 0); p.blit(noise, 0, H); p.save(process.argv[2]); }
