// Sculpteur des boss « UraniumForge » en Node (meme format que outils/boss_sources.zip, qui demande Python).
// Ecrit assets/uranium/rig/NOM.rig (os + animations), NOM.mesh (maillage) et NOM_P.tex (couleurs et lueurs d'une forme).
// Repere : pixels (1/16 de bloc), y vers le haut, z vers l'avant du boss, x vers sa gauche. Temps en ticks.
const fs = require('fs'), zlib = require('zlib'), path = require('path'), mc = require('./mc.js'), { h2, vn, fbm, cells, Img } = require('./art.js');

// ------------------------------------------------------------------ vecteurs et matrices (3x3 en ligne)
const V = (x, y, z) => [x, y, z], add = (a, b) => [a[0] + b[0], a[1] + b[1], a[2] + b[2]], sub = (a, b) => [a[0] - b[0], a[1] - b[1], a[2] - b[2]], mul = (a, k) => [a[0] * k, a[1] * k, a[2] * k];
const dot = (a, b) => a[0] * b[0] + a[1] * b[1] + a[2] * b[2], cross = (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]], len = a => Math.hypot(...a), unit = a => mul(a, 1 / (len(a) + 1e-12));
const E3 = [1, 0, 0, 0, 1, 0, 0, 0, 1], rad = Math.PI / 180;
const mm = (a, b) => { const o = []; for (let r = 0; r < 3; r++) for (let c = 0; c < 3; c++) o.push(a[r * 3] * b[c] + a[r * 3 + 1] * b[3 + c] + a[r * 3 + 2] * b[6 + c]); return o; };
const mv = (m, v) => [m[0] * v[0] + m[1] * v[1] + m[2] * v[2], m[3] * v[0] + m[4] * v[1] + m[5] * v[2], m[6] * v[0] + m[7] * v[1] + m[8] * v[2]];
const rx = a => { const c = Math.cos(a * rad), s = Math.sin(a * rad); return [1, 0, 0, 0, c, -s, 0, s, c]; }, ry = a => { const c = Math.cos(a * rad), s = Math.sin(a * rad); return [c, 0, s, 0, 1, 0, -s, 0, c]; }, rz = a => { const c = Math.cos(a * rad), s = Math.sin(a * rad); return [c, -s, 0, s, c, 0, 0, 0, 1]; };
const eul = r => mm(rz(r[2]), mm(ry(r[1]), rx(r[0]))), cols = (a, b, c) => [a[0], b[0], c[0], a[1], b[1], c[1], a[2], b[2], c[2]];
/** Repere dont l'axe y suit d. */
const fram = (d, ref = [0, 0, 1]) => { const y = unit(d); let z = sub(ref, mul(y, dot(ref, y))); if (len(z) < 1e-3) z = sub([1, 0, 0], mul(y, y[0])); z = unit(z); return cols(cross(y, z), y, z); };
const quat = m => { const t = m[0] + m[4] + m[8]; let q; if (t > 0) { const s = Math.sqrt(t + 1) * 2; q = [(m[7] - m[5]) / s, (m[2] - m[6]) / s, (m[3] - m[1]) / s, s / 4]; } else { const i = m[0] > m[4] && m[0] > m[8] ? 0 : m[4] > m[8] ? 1 : 2, j = (i + 1) % 3, k = (i + 2) % 3, s = Math.sqrt(Math.max(1e-12, 1 + m[i * 4] - m[j * 4] - m[k * 4])) * 2; q = [0, 0, 0, 0]; q[i] = s / 4; q[j] = (m[j * 3 + i] + m[i * 3 + j]) / s; q[k] = (m[k * 3 + i] + m[i * 3 + k]) / s; q[3] = (m[k * 3 + j] - m[j * 3 + k]) / s; } const l = Math.hypot(...q); return q.map(v => v / l); };

// ------------------------------------------------------------------ matieres
const hx = s => [0, 2, 4].map(i => parseInt(s.slice(i, i + 2), 16)), R = s => s.split(' ').map(hx), clamp = (v, a = 0, b = 1) => Math.max(a, Math.min(b, v));
const RAMP = {
  black: R('030304 07080a 0c0e11 13161a 1b1f25 262b32 343a43 474e58 616973 868e96'), lead: R('0b0d13 12151d 1a1f2a 242b38 303a49 3f4b5c 526173 6b7c8d 8c9ca9 b4c1c8'), iron: R('08090b 101215 191c20 24282d 31363c 41474e 555c63 70787e 929a9e bcc4c5'),
  gold: R('1c1005 38210a 5a3a10 83591a b07f28 d3a23a eac058 f7d986 fdebb4 fffae0'), brass: R('150d08 281a0e 402b14 5e411c 7d5a26 9c7533 bb9345 d6b363 edd28d fff0c2'), silver: R('14161c 282c35 414752 5f6772 7f8893 9fa8b0 bdc5ca d6dcde eaeeed fbfcfa'),
  porc: R('1a191d 34333a 53515a 74717a 95919a b3afb6 cfcbd0 e2dfe2 f1eff0 fdfcfc'), bone: R('17120d 2b231a 443a2c 625642 81745b 9f9277 bcb096 d4cab3 e8e1cf f8f4e9'), void: R('020106 04020c 080416 0e0724 160b36 20104a 2c1762 3b2180 4d2f9c 6644b8'), rose: R('0e0309 200614 380b23 551236 761b4c 9a2966 bd4184 d96aa4 eda2c7 fad6e7'), navy: R('04060d 080c1a 0d142a 141e3e 1d2b55 293b6e 3a5088 526aa2 768bbb a2b2d4'),
  // plastiques (Bakel) : resine ambree, bakelite brune, polymere creme, turquoise des vieilles radios, rouge laque, charbon
  amber: R('1c0803 3c1404 662506 963c08 c65a0c e67d16 f8a22c ffc454 ffe08e fff6d2'), bake: R('0c0403 1b0906 30110a 491b0f 652716 82361f 9f4a2c bb6641 d58d64 f0c09c'), cream: R('2a1c12 4a3522 6f5538 957653 b8976c d2b58a e6cfa8 f3e3c6 fbf3e0 fffdf6'), teal: R('03100f 07211f 0c3835 13534e 1b716a 279189 3fb0a6 6bcdc3 a2e6de dcfaf6'), cherry: R('140204 2c050a 4c0912 720f1b 9c1826 c4283a e24a58 f47d86 fdb2b6 ffe6e6'), char: R('050404 0b0908 14100e 1f1916 2b2420 3a312b 4b4039 5f534b 7a6e65 a0958c'),
};
const BAY = [0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5].map(v => v / 16 - .47);
const ramp = (n, L, x, y) => RAMP[n][clamp(Math.floor(clamp(L, 0, .999) * 10 + BAY[(y & 3) * 4 + (x & 3)] * .14), 0, 9)];
const METAL = new Set(['black', 'lead', 'iron', 'gold', 'brass', 'silver']), POLY = new Set(['amber', 'bake', 'cream', 'teal', 'cherry', 'char']);

/** Un morceau de texture : luminosite L, lueur g (0-1), hot (coeur blanc), k (fissures), a (decoupe), over (incrustations). */
function paint(p, seed) {
  const { mat, face, w, h, art, tone = 0 } = p, side = face === 'F' || face === 'L', n = w * h, m0 = Math.min(w, h), cx = w / 2, cy = h / 2, o = { w, h, L: new Float32Array(n), g: new Float32Array(n), hot: new Uint8Array(n), k: new Float32Array(n), a: new Uint8Array(n).fill(1), over: new Array(n), base: mat, kind: 'metal' };
  const u0 = p.u0 || 0, v0 = p.v0 || 0, W = p.U || w, H = p.H || h, seedC = p.sd || seed;
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
    const i = y * w + x, nz = (fbm(x / 7, y / 7, seed) - .5) * .30, r = Math.hypot(x + .5 - cx, y + .5 - cy), edge = Math.min(x, y, w - 1 - x, h - 1 - y);
    let L = side ? .66 - .26 * y / Math.max(1, h - 1) : face === 'T' ? .76 : .22;
    const bev = (a, b) => { if (h >= 4 && w >= 4) { if (y === 0) L += a; if (y === 1) L += a * .35; if (x === 0) L += a * .5; if (y === h - 1) L -= b; if (y === h - 2) L -= b * .4; if (x === w - 1) L -= b * .6; } else if (h >= w) { if (x === 0) L += a * .5; if (x === w - 1) L -= b * .5; } else { if (y === 0) L += a * .6; if (y === h - 1) L -= b * .6; } };
    if (METAL.has(mat) || mat === 'porc' || mat === 'bone') {
      L += nz * 1.05 + tone; bev(.26, .26); if (h2(x >> 1, y, seed + 5) > .985) L += .14;
      if (m0 >= 8) { const [e] = cells(x / 13, y / 13, seed + 9); if (e < .055) o.k[i] = 1; }
      if (art === 'trim' && side && m0 >= 8) { if (edge === 1) o.over[i] = [p.trim || 'gold', .62 + nz + (y < cy ? .08 : 0)]; if (edge === 3) L -= .22; }
      if (art === 'rib') { const q = (p.v ? x : y) % 4; L += q === 0 ? -.26 : q === 1 ? .15 : 0; }
      if (art === 'vent' && side && m0 >= 5 && y % 3 === 1 && x > 1 && x < w - 2 && y > 1 && y < h - 2) { L = .06; o.g[i] = .75; }
      if (art === 'rune' && side && m0 >= 5 && x >= 2 && x < w - 2 && y >= 2 && y < h - 2) { const X = Math.floor((x - 2) / 5), Y = Math.floor((y - 2) / 7), a = (x - 2) % 5, b = (y - 2) % 7; if (a < 3 && b < 5 && X * 5 + 5 <= w - 2 && Y * 7 + 7 <= h && (a === 1 && b % 2 === 0 || h2(X * 9 + a, Y * 11 + b, seed + 3) > .55)) { L = .10; o.g[i] = 1; } }
      if (mat === 'porc') { o.kind = 'porc'; L = L * .5 + .46; } if (mat === 'bone') { o.kind = 'bone'; L += .10; }
    } else if (POLY.has(mat)) { // plastique : marbrures, reflet laque en haut a gauche, bords translucides ; art « melt » : encore en fusion vers le bas
      const q = fbm(x / 9, y / 9, seed + 3), v = Math.sin(x * .16 + y * .09 + q * 9), cl = mat === 'cream' || mat === 'teal' ? .45 : 1; o.kind = 'poly';
      L = (side ? .60 - .20 * y / Math.max(1, h - 1) : face === 'T' ? .70 : .26) + v * .10 * cl + (q - .5) * .22 * cl + tone; bev(.20, .16);
      if (side && m0 >= 6) { const gx = x - 2, gy = y - 2; if (gy === 0 && gx >= 0 && gx < w * .42 || gx === 0 && gy > 0 && gy < h * .30) L += .30; else if (gy === 1 && gx > 0 && gx < w * .20) L += .16; }
      if (mat === 'amber' && m0 >= 4) L += .10 * Math.exp(-edge * .8); if (Math.abs(v) < .09 && m0 >= 6) L -= .07 * cl; if (m0 >= 8) { const [e] = cells(x / 15, y / 15, seed + 9); if (e < .05) o.k[i] = 1; }
      if (art === 'trim' && side && m0 >= 8 && edge === 1) o.over[i] = [p.trim || 'brass', .60 + nz];
      if (art === 'seam' && side && m0 >= 8) { const c = Math.abs(x + .5 - cx); if (c < 1) L += .22; else if (c < 2) L -= .20; if ((y % 9 === 4) && (x === 2 || x === w - 3)) { L = .10; } }
      if (art === 'melt') { const u = clamp((y / Math.max(1, h - 1) - .30) * 1.5 + (fbm(x / 5, y / 7, seed + 8) - .5) * 1.1); if (u > .42) { o.g[i] = u; o.hot[i] = u > .92 ? 1 : 0; } }
    } else if (mat === 'cloth') {
      o.base = p.ramp || 'void'; o.kind = 'cloth'; const u = x + u0, v = y + v0, fold = Math.sin(u * .40) * .12 + Math.sin(u * .17 + 1.3 + v * .02) * .10; L = .50 + fold + nz * .6 - .10 * v / H;
      const e = Math.min(u, W - 1 - u), b = H - 1 - v, torn = p.torn || 0, lim = H - (vn(u / 3, 0, seedC) * .35 + vn(u / 9, 7, seedC) * .65) * (torn * 2.2 + 1);
      if (p.trim && (e >= 1 && e < 3 || b >= 3 + torn && b < 5 + torn)) o.over[i] = [p.trim, .60 + fold];
      if (v >= lim) o.a[i] = 0; o.k[i] = lim - v < H * .2 && vn(x / 3, y / 3, seed) > .42 ? 1 : 0;
      if (h2(u, v, seedC + 40) > .986) { o.g[i] = .55 + .45 * h2(u, v, 3); o.hot[i] = h2(v, u, 4) > .6 ? 1 : 0; } // etoiles dans l'etoffe
    } else if (mat === 'glow') { o.base = 'black'; o.kind = 'glow'; L = .1; o.g[i] = .85; o.hot[i] = m0 > 2 ? (edge >= Math.max(1, m0 * .22) ? 1 : 0) : tone > 0 ? 1 : 0; }
    else if (mat === 'orb') { o.base = 'black'; o.kind = 'orb'; L = .12; const q = clamp(1.25 - r / (m0 / 2) * .55); o.g[i] = q; o.hot[i] = r < m0 * .22 ? 1 : 0; o.tint = p.hue; }
    else if (mat === 'blade') { o.base = p.ramp || 'black'; o.kind = 'blade'; const q = h >= w ? Math.min(x, w - 1 - x) : Math.min(y, h - 1 - y), c = h >= w ? Math.abs(x + .5 - cx) : Math.abs(y + .5 - cy), K = p.core || 2; L = q < 1 ? .96 : q < 2 ? .78 : .46 + nz; if (side && c < K * .5 + .6) { o.g[i] = 1; o.hot[i] = c < K * .5 - .2 ? 1 : 0; } o.k[i] = vn(x / 5, y / 5, seed) > .62 ? 1 : 0; }
    else if (mat === 'flame') { o.base = 'black'; o.kind = 'light'; o.a[i] = 0; const X = Math.abs(x + .5 - cx) / cx, Y = 1 - (y + .5) / h, wd = .98 * Math.pow(1 - Y, .7) * (.74 + .26 * Math.cos(Y * 8 + tone * 3)), q = clamp((1 - X / Math.max(wd, .02)) * 2.1) * Math.pow(1 - Y, .45); o.g[i] = Math.floor(q * 6 + .3) / 6; o.hot[i] = q > .74 ? 1 : 0; }
    else if (mat === 'halo') { o.base = 'black'; o.kind = 'light'; o.a[i] = 0; o.g[i] = Math.floor(Math.pow(clamp(1 - r / (m0 / 2)), 1.8) * 9 + .3) / 9 * .75; }
    else if (mat === 'aura') { o.base = 'black'; o.kind = 'light'; o.a[i] = 0; const X = Math.abs(x + .5 - cx) / cx, Y = y / h, q = Math.exp(-X * X / .16) * clamp(Y / .08) * clamp((1 - Y) / .05); o.g[i] = Math.floor(q * 7 + .3) / 7 * .9; }
    else if (mat === 'hole') { o.base = 'black'; o.kind = 'hole'; L = 0; } // le vide : rien ne s'y reflete
    else throw new Error('matiere ' + mat);
    o.L[i] = clamp(L);
  }
  if (p.hue) o.tint = p.hue; // une piece dont la lumiere a sa propre couleur
  return o;
}
/** Couleurs d'une forme : th = { glow: [bas, moyen, haut], mode, amount, swap } */
function final(o, th, seed) {
  const { w, h } = o, c = new Uint8Array(w * h * 4), g = new Uint8Array(w * h * 4), sw = n => (th.swap || {})[n] || n, G = (o.tint ? [mix3(hx(o.tint), [0, 0, 0], .45), hx(o.tint), mix3(hx(o.tint), [255, 255, 255], .7)] : th.glow.map(hx));
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
    const i = y * w + x, rs = h2(x, y, seed + 77); let col = o.over[i] ? ramp(sw(o.over[i][0]), o.over[i][1], x, y) : ramp(sw(o.base), o.L[i], x, y), q = o.g[i], hot = o.hot[i], live = 0;
    if (o.kind === 'hole') col = [0, 0, 0];
    else if (o.kind !== 'light' && o.kind !== 'orb') {
      if ((th.mode === 'crack' || th.mode === 'void') && o.k[i]) { const s = clamp((th.amount || 1) * (o.kind === 'cloth' ? .5 : .85)); if (s > q) { q = s; hot = rs < .25 ? 1 : 0; } live = 1; }
      if (th.mode === 'void' && !o.over[i] && ['metal', 'cloth', 'poly'].includes(o.kind)) { col = ramp('void', o.L[i] * .85, x, y); if (rs < .03) { q = 1; hot = rs < .012 ? 1 : 0; } live = 1; }
    }
    let e = hot ? G[2] : q > .78 || q > .45 && rs < .25 ? G[1] : G[0]; const I = o.kind === 'light' ? Math.round(clamp(q * 1.15) * 6) / 6 : o.a[i] ? Math.round(clamp(q * 1.15) * 6) / 6 : 0;
    c.set([...col, o.a[i] ? 255 : 0], i * 4); g.set([e[0] * I, e[1] * I, e[2] * I, live ? 255 : 0], i * 4);
  }
  return [c, g];
}
/** Texture d'une greffe : celle du boss d'origine, assombrie et reteintee par la forme (th.meat = [melange, couleur], th.burn : force des lueurs). */
function grafted(p, th) {
  const S = source(p.src, p.ph), out = S.tex.map(() => new Uint8Array(p.w * p.h * 4)), [k, tint] = th.meat || [0, '000000'], T = hx(tint), burn = th.burn ?? 1;
  for (let y = 0; y < p.h; y++) for (let x = 0; x < p.w; x++) { const c = S.tex[0].get(Math.min(S.T - 1, p.x0 + x), Math.min(S.T - 1, p.y0 + y)), g = S.tex[1].get(Math.min(S.T - 1, p.x0 + x), Math.min(S.T - 1, p.y0 + y)), l = (c[0] * .3 + c[1] * .55 + c[2] * .15) / 255, i = (y * p.w + x) * 4; out[0].set([0, 1, 2].map(j => c[j] * (1 - k) + T[j] * l * 1.6 * k), i); out[0][i + 3] = c[3]; out[1].set([0, 1, 2].map(j => Math.min(255, g[j] * burn)), i); out[1][i + 3] = g[3]; }
  return out;
}
const mix3 = (a, b, k) => a.map((v, i) => v + (b[i] - v) * k);

function pack(sizes, W) {
  const od = sizes.map((_, i) => i).sort((a, b) => sizes[b][1] - sizes[a][1] || sizes[b][0] - sizes[a][0]), pos = [], free = []; let x = 0, y = 0, rh = 0;
  for (const i of od) {
    const w = sizes[i][0] + 2, h = sizes[i][1] + 2; let best = -1;
    free.forEach((f, j) => { if (w <= f[2] && h <= f[3] && (best < 0 || f[2] * f[3] < free[best][2] * free[best][3])) best = j; });
    if (best >= 0) { const [fx, fy, fw, fh] = free.splice(best, 1)[0]; pos[i] = [fx + 1, fy + 1]; if (fw - w > 3) free.push([fx + w, fy, fw - w, h]); if (fh - h > 3) free.push([fx, fy + h, fw, fh - h]); continue; }
    if (x + w > W) { if (W - x > 3) free.push([x, y, W - x, rh]); x = 0; y += rh; rh = 0; }
    if (y + h > W) return null;
    if (!rh) rh = h; pos[i] = [x + 1, y + 1]; if (rh - h > 3) free.push([x, y + h, w, rh - h]); x += w;
  }
  return pos;
}

// ------------------------------------------------------------------ greffe : reprendre des morceaux d'un boss deja fait (son maillage et ses textures, tels que le jeu les lit)
const SRC = {};
/** Lit NOM.rig, NOM.mesh et NOM_P.tex : { bones, quads: [{ P, uv (pixels d'atlas), N, ao, b, two, li, g }], tex: [couleur, lueur], T } */
function source(name, ph) {
  const key = name + ph; if (SRC[key]) return SRC[key];
  const dir = mc.abs(`${mc.A}rig/`), rd = b => { let o = 0; return { u8: () => b[o++], u16: () => (o += 2, b.readUInt16BE(o - 2)), i16: () => (o += 2, b.readInt16BE(o - 2)), i32: () => (o += 4, b.readInt32BE(o - 4)), f: () => (o += 4, b.readFloatBE(o - 4)), utf() { const n = this.u16(); o += n; return b.toString('utf8', o - n, o); }, take: n => (o += n, b.subarray(o - n, o)) }; }, times = (n, f) => Array.from({ length: n }, (_, i) => f(i));
  const r = rd(zlib.gunzipSync(fs.readFileSync(dir + name + '.rig'))); r.i32(); const bones = times(r.u16(), () => ({ n: r.utf(), p: r.i16(), v: [r.f(), r.f(), r.f()] }));
  const m = rd(zlib.gunzipSync(fs.readFileSync(dir + name + '.mesh'))), uriel = m.i32() === 0x55524D32, u = m.i32(), n = m.i32(), groups = times(uriel ? m.u16() : m.u8(), () => m.utf()), vis = uriel ? null : times(m.u8(), () => m.i32());
  const P = times(u, () => [m.f(), m.f(), m.f()]), nor = m.take(u * 3), b0 = times(u, () => m.u16()); m.take(u * 2 + u + (uriel ? u : 0)); const ao = m.take(u); m.take(u);
  const ix = times(n * 4, () => m.i32()), uv = times(n * 8, () => m.u16() / 65535), g = m.take(n), two = m.take(n), li = m.take(n), s8 = v => v > 127 ? v - 256 : v;
  const t = fs.readFileSync(dir + `${name}_${ph}.tex`); let o = 0; const png = () => { const k = t.readInt32BE(o), f = path.join(require('os').tmpdir(), `greffe_${process.pid}.png`); fs.writeFileSync(f, t.subarray(o + 4, o + 4 + k)); o += 4 + k; const im = Img.load(f); fs.unlinkSync(f); return im; }, sheet = () => { const c = png(), a = png(); for (let i = 0; i < c.w * c.h; i++) c.d[i * 4 + 3] = a.d[i * 4]; return c; }, tex = [sheet(), sheet()], T = tex[0].w;
  const quads = times(n, q => { const v = [0, 1, 2, 3].map(i => ix[q * 4 + i]); return { P: v.map(i => P[i]), uv: [0, 1, 2, 3].map(i => [uv[q * 8 + i * 2] * T, uv[q * 8 + i * 2 + 1] * T]), N: [0, 1, 2].map(j => s8(nor[v[0] * 3 + j]) / 127), ao: v.map(i => ao[i] / 255), b: b0[v[0]], two: two[q], li: li[q], g: groups[g[q]] }; });
  return SRC[key] = { bones, quads, tex, T, groups, vis: vis && new Set(groups.filter((_, i) => vis[ph - 1] >> i & 1)) };
}

// ------------------------------------------------------------------ sculpture
class Boss {
  /** TH : une palette par forme ; S : pixels de texture par pixel de modele */
  constructor(n, TH, S = 1.6) { Object.assign(this, { n, TH, S, names: [], par: {}, piv: {}, boxes: [], quads: [], pat: [], key: {}, grp: 'body', groups: ['body'], chains: [], vis: TH.map(() => new Set(['body'])), clips: {} }); }
  bone(n, p, piv) { if (n in this.piv) throw new Error('os en double ' + n); if (p && !(p in this.piv)) throw new Error('parent inconnu ' + p); this.names.push(n); this.par[n] = p; this.piv[n] = piv; return n; }
  /** Les pieces suivantes ne se voient que dans ces formes (1, 2...). */
  g(name, ...phs) { this.grp = name; if (!this.groups.includes(name)) this.groups.push(name); (phs.length ? phs : this.TH.map((_, i) => i + 1)).forEach(p => this.vis[p - 1].add(name)); }
  patch(o) { const k = JSON.stringify(o); if (!(k in this.key)) { this.key[k] = this.pat.length; this.pat.push(o); } return this.key[k]; }
  /** Boite dans le repere (o, Rm), coin minimal x y z ; taper : le haut est plus etroit. */
  obox(b, o, Rm, x, y, z, w, h, d, mat, k = {}) {
    if (!(b in this.piv)) throw new Error('os inconnu ' + b);
    const { taper = 1, faces = 'FKLRTB', ...opt } = k, [tx, tz] = Array.isArray(taper) ? taper : [taper, taper], bi = this.boxes.length, e = (bi * .618 % 1) * .10, w0 = w, h0 = h, d0 = d; // e : jamais deux faces dans le meme plan
    x -= e; y -= e; z -= e; w += 2 * e; h += 2 * e; d += 2 * e;
    this.boxes.push({ b, c: add(o, mv(Rm, [x + w / 2, y + h / 2, z + d / 2])), m: Rm, h: [w / 2, h / 2, d / 2], g: this.grp });
    const X = (v, t) => x + w / 2 + (v - x - w / 2) * (t ? tx : 1), Z = (v, t) => z + d / 2 + (v - z - d / 2) * (t ? tz : 1), x1 = x + w, y1 = y + h, z1 = z + d, P = (a, q, c) => [X(a, q === y1), q, Z(c, q === y1)];
    const F = { F: [[P(x, y1, z1), P(x1, y1, z1), P(x1, y, z1), P(x, y, z1)], w0, h0], K: [[P(x1, y1, z), P(x, y1, z), P(x, y, z), P(x1, y, z)], w0, h0], L: [[P(x1, y1, z1), P(x1, y1, z), P(x1, y, z), P(x1, y, z1)], d0, h0], R: [[P(x, y1, z), P(x, y1, z1), P(x, y, z1), P(x, y, z)], d0, h0], T: [[P(x, y1, z), P(x1, y1, z), P(x1, y1, z1), P(x, y1, z1)], w0, d0], B: [[P(x, y, z1), P(x1, y, z1), P(x1, y, z), P(x, y, z)], w0, d0] };
    for (const f of faces) { const [q, pw, ph] = F[f], Q = q.map(p => add(o, mv(Rm, p))); this.push(b, Q, mat, { K: 'F', R: 'L' }[f] || f, pw, ph, opt, bi, 0, 0); }
  }
  push(b, Q, mat, face, pw, ph, opt, box, two, li) { const w = Math.max(1, Math.round(pw * this.S)), h = Math.max(1, Math.round(ph * this.S)), N = unit(cross(sub(Q[3], Q[0]), sub(Q[1], Q[0]))); this.quads.push({ P: Q, uv: [[0, 0], [w, 0], [w, h], [0, h]], N, B: [0, 1, 2, 3].map(() => [b, b, 1]), pt: this.patch({ w, h, mat, face, ...opt }), two, li, g: this.grp, box }); }
  box(b, x, y, z, w, h, d, mat, k = {}) { const { rot, piv, ...o } = k; if (!rot) return this.obox(b, [0, 0, 0], E3, x, y, z, w, h, d, mat, o); const p = piv || [x + w / 2, y + h / 2, z + d / 2]; this.obox(b, p, eul(rot), x - p[0], y - p[1], z - p[2], w, h, d, mat, o); }
  /** Cote gauche donne (+x), le droit est ajoute ; % dans le nom de l'os = l ou r. */
  two(b, x, y, z, w, h, d, mat, k = {}) { for (const [s, c] of [[1, 'l'], [-1, 'r']]) { const q = { ...k }; if (k.rot) q.rot = [k.rot[0], k.rot[1] * s, k.rot[2] * s]; if (k.piv) q.piv = [k.piv[0] * s, k.piv[1], k.piv[2]]; this.box(b.replace('%', c), s > 0 ? x : -x - w, y, z, w, h, d, mat, q); } }
  seg(b, a, c, w, d, mat, k = {}) { const { ref, ov = 0, ...o } = k, v = sub(c, a); this.obox(b, a, fram(v, ref), -w / 2, -ov, -d / 2, w, len(v) + 2 * ov, d, mat, o); }
  segs(b, a, c, w, d, mat, k = {}) { for (const [s, q] of [[1, 'l'], [-1, 'r']]) { const m = v => [v[0] * s, v[1], v[2]]; this.seg(b.replace('%', q), m(a), m(c), w, d, mat, { ...k, ...(k.ref ? { ref: m(k.ref) } : {}) }); } }
  ring(b, c, Rr, n, w, h, d, mat, k = {}) { const { R0 = E3, a0 = 0, skip, ...o } = k; for (let i = 0; i < n; i++) { if (skip && skip(i)) continue; this.obox(b, c, mm(R0, rz(a0 + 360 * i / n - 90)), -w / 2, Rr - h / 2, -d / 2, w, h, d, mat, o); } }
  /** Greffe : les os « from » (et tout ce qui en descend, sauf « not ») de la forme ph du boss src. Le point « at » de la source arrive en « to », tourne par R0 et grossi k fois.
   *  bone : nom du nouvel os, ou fonction (nom d'os source) -> nouvel os. groups : filtre sur les groupes de la source. */
  graft(src, ph, { from, not = [], bone, at, to, k = 1, R0 = E3, groups }) {
    const S = source(src, ph), ids = S.bones.map(b => b.n), inside = i => { for (; i >= 0; i = S.bones[i].p) { if (not.includes(ids[i])) return false; if (from.includes(ids[i])) return true; } return false; }, ok = ids.map((_, i) => inside(i)); let c = 0;
    for (const q of S.quads) {
      if (!ok[q.b] || (groups ? !groups(q.g) : S.vis && !S.vis.has(q.g))) continue;
      const xs = q.uv.map(v => v[0]), ys = q.uv.map(v => v[1]), x0 = Math.floor(Math.min(...xs) + .01), y0 = Math.floor(Math.min(...ys) + .01), w = Math.max(1, Math.ceil(Math.max(...xs) - .01) - x0), h = Math.max(1, Math.ceil(Math.max(...ys) - .01) - y0), b = typeof bone === 'function' ? bone(ids[q.b]) : bone;
      this.quads.push({ P: q.P.map(p => add(to, mv(R0, mul(sub(p, at), k)))), uv: q.uv.map(v => [v[0] - x0, v[1] - y0]), N: unit(mv(R0, q.N)), B: [0, 1, 2, 3].map(() => [b, b, 1]), pt: this.patch({ w, h, mat: 'img', src, ph, x0, y0 }), two: q.two, li: q.li, g: this.grp, box: -1, ao: q.ao }); c++;
    }
    if (!c) throw new Error('greffe vide ' + src + ' ' + from); return c;
  }
  quad(b, P, mat, w, h, opt = {}) { this.push(b, P, mat, 'F', w, h, opt, -1, 1, 1); }
  flame(b, o, d, L, w, tone = 0, cross2 = true) { const m = fram(unit(d)), y = unit(d); for (const ax of cross2 ? [0, 2] : [0]) { const x = [m[ax], m[3 + ax], m[6 + ax]], s = mul(x, w / 2), t = add(o, mul(y, L)); this.quad(b, [sub(t, s), add(t, s), add(o, s), sub(o, s)], 'flame', w, L, { tone }); } }
  /** Nappe de tissu : top = points d'attache ; une chaine d'os par colonne ; lens = longueurs ; le jeu simule la chute. */
  cloth(n, parent, top, lens, k = {}) {
    const { spread = 0, down = [0, -1, 0], out = [0, 0, -1], ...opt } = k, m = top.length, S = this.S, ax = unit(sub(top[m - 1], top[0])), sum = lens.reduce((a, b) => a + b, 0), cs = [];
    top.forEach((p, j) => { const d = unit(add(unit(down), mul(ax, spread * (j / (m - 1) - .5) * 2))), c = []; let q = p; lens.forEach((l, i) => { c.push(this.bone(`${n}_${j}_${i}`, i ? c[i - 1] : parent, q)); q = add(q, mul(d, l)); }); cs.push([c, p, d]); this.chains.push({ n: `${n}_${j}`, bones: c, lens }); });
    const w = [0]; for (let j = 1; j < m; j++) w.push(w[j - 1] + len(sub(top[j], top[j - 1])) * (1 + spread * .6));
    const W = Math.max(2, Math.round(w[m - 1] * S)), H = Math.round(sum * S); let y = 0;
    lens.forEach((l, i) => { for (let j = 0; j < m - 1; j++) {
      const u0 = Math.round(w[j] * S), u1 = Math.round(w[j + 1] * S), v0 = Math.round(y * S), v1 = Math.round((y + l) * S), Q = [], B = [];
      for (const [jj, ii] of [[j, i], [j + 1, i], [j + 1, i + 1], [j, i + 1]]) { const [c, p, d] = cs[jj]; Q.push(add(p, mul(d, lens.slice(0, ii).reduce((a, b) => a + b, 0)))); B.push(ii === 0 ? [c[0], c[0], 1] : ii < c.length ? [c[ii], c[ii - 1], .5] : [c[ii - 1], c[ii - 1], 1]); }
      let N = unit(cross(sub(Q[3], Q[0]), sub(Q[1], Q[0]))); if (dot(N, out) < 0) N = mul(N, -1);
      const W1 = Math.max(1, u1 - u0), H1 = Math.max(1, v1 - v0); this.quads.push({ P: Q, uv: [[0, 0], [W1, 0], [W1, H1], [0, H1]], N, B, pt: this.patch({ w: W1, h: H1, mat: 'cloth', face: 'F', u0, v0, U: W, H, ...opt }), two: 1, li: 0, g: this.grp, box: -1 });
    } y += l; });
  }
  // ---------------------------------------------------------------- animations
  /** keys : [tick, pose, douceur]. pose : { os: [rx, ry, rz], 'p:os': [x, y, z], 'k:os': [x, y, z] }, en degres et pixels. Un os absent est au repos. */
  clip(name, L, keys, loop = false) {
    const ez = { io: u => u * u * (3 - 2 * u), i: u => u * u * u, o: u => 1 - (1 - u) ** 3, l: u => u }, ids = [...new Set(keys.flatMap(k => Object.keys(k[1])))], tracks = [];
    for (const id of ids) {
      const t = id[1] === ':' ? id[0] : 'r', b = id[1] === ':' ? id.slice(2) : id, rest = t === 'k' ? [1, 1, 1] : [0, 0, 0]; if (!(b in this.piv)) throw new Error(`${name} : os inconnu ${b}`);
      const K = keys.map(k => [k[0], k[1][id] || rest, k[2] || 'io']), T = [], vals = [];
      K.forEach((k, i) => { const nx = K[i + 1]; T.push(Math.round(k[0] * 3)); vals.push(k[1]); if (!nx || k[1].every((v, j) => v === nx[1][j])) return; const span = Math.max(...k[1].map((v, j) => Math.abs(v - nx[1][j]))), n = Math.max(1, Math.min(Math.round((nx[0] - k[0]) * 3) - 1, Math.max(nx[2] === 'l' ? 0 : 5, t === 'r' ? Math.floor(span / 50) : 0))); for (let q = 1; q <= n; q++) { const u = q / (n + 1); T.push(Math.round((k[0] + (nx[0] - k[0]) * u) * 3)); vals.push(k[1].map((v, j) => v + (nx[1][j] - v) * ez[nx[2]](u))); } });
      const uT = [], uV = []; T.forEach((x, i) => { if (i && x <= uT[uT.length - 1]) return; uT.push(x); uV.push(vals[i]); });
      let v = uV; if (t === 'r') { v = uV.map(e => quat(eul(e))); for (let i = 1; i < v.length; i++) if (v[i].reduce((s, q, j) => s + q * v[i - 1][j], 0) < 0) v[i] = v[i].map(q => -q); }
      tracks.push({ b, type: 'rpk'.indexOf(t), T: uT, v });
    }
    this.clips[name] = { L, loop, tracks, ids, keys };
  }
  // ---------------------------------------------------------------- cuisson
  bake() {
    this.ix = Object.fromEntries(this.names.map((n, i) => [n, i])); const sz = this.pat.map(p => [p.w, p.h]); let pos = null; for (this.T = 512; !(pos = pack(sz, this.T)); this.T *= 2); this.pos = pos; const T = this.T;
    this.tex = this.TH.map(() => [new Uint8Array(T * T * 4), new Uint8Array(T * T * 4)]);
    this.pat.forEach((p, i) => { const seed = i * 37 + 11, img = p.mat === 'img', o = img ? null : paint(p, seed), [px, py] = pos[i]; this.TH.forEach((th, f) => (img ? grafted(p, th) : final(o, th, seed)).forEach((c, q) => { const D = this.tex[f][q]; for (let y = -1; y <= p.h; y++) for (let x = -1; x <= p.w; x++) { const X = px + x, Y = py + y; if (X < 0 || Y < 0 || X >= T || Y >= T) continue; const s = (clamp(y, 0, p.h - 1) * p.w + clamp(x, 0, p.w - 1)) * 4; for (let j = 0; j < 4; j++) D[(Y * T + X) * 4 + j] = c[s + j]; } })); });
    // occultation : rayons courts contre les autres boites
    const D = []; for (let i = 0; i < 48; i++) { const ph = Math.acos(1 - 2 * (i + .5) / 48), th = Math.PI * (1 + 5 ** .5) * (i + .5); D.push([Math.cos(th) * Math.sin(ph), Math.sin(th) * Math.sin(ph), Math.cos(ph)]); }
    const RG = 11, B = this.boxes.map(b => ({ ...b, r: len(b.h) }));
    for (const q of this.quads) { if (q.ao) continue; const c = mul(q.P.reduce(add), .25), near = B.filter((b, i) => i !== q.box && len(sub(b.c, c)) < b.r + RG + len(sub(q.P[0], c))); q.ao = q.P.map(p => { if (q.li) return 1; const o = add(add(mul(p, .94), mul(c, .06)), mul(q.N, .15)); let s = 0, t = 0; for (const d of D) { const w = dot(d, q.N); if (w <= .05) continue; t += w; let hit = RG; for (const b of near) { const e = sub(o, b.c), m = b.m; let a = 0, z = hit, ok = true; for (let j = 0; j < 3 && ok; j++) { const f = e[0] * m[j] + e[1] * m[3 + j] + e[2] * m[6 + j], g = d[0] * m[j] + d[1] * m[3 + j] + d[2] * m[6 + j]; if (Math.abs(g) < 1e-6) { if (Math.abs(f) > b.h[j]) ok = false; continue; } let u = (-b.h[j] - f) / g, v = (b.h[j] - f) / g; if (u > v) [u, v] = [v, u]; a = Math.max(a, u); z = Math.min(z, v); if (a > z) ok = false; } if (ok && a < hit) hit = a; } s += w * Math.min(1, hit / RG); } return .25 + .75 * s / t; }); }
    return this;
  }
  // ---------------------------------------------------------------- fichiers du jeu
  save() {
    const dir = mc.abs(`${mc.A}rig/`), out = (f, b) => { fs.writeFileSync(dir + f, b); return `${f} ${b.length >> 10} ko`; }, W = () => { const c = []; return { u8: (...a) => c.push(Buffer.from(a.map(v => v & 255))), u16: (...a) => { const b = Buffer.alloc(a.length * 2); a.forEach((v, i) => b.writeUInt16BE(v & 65535, i * 2)); c.push(b); }, i32: (...a) => { const b = Buffer.alloc(a.length * 4); a.forEach((v, i) => b.writeInt32BE(v | 0, i * 4)); c.push(b); }, f32: a => { const b = Buffer.alloc(a.length * 4); a.forEach((v, i) => b.writeFloatBE(v, i * 4)); c.push(b); }, utf: s => { const e = Buffer.from(s), b = Buffer.alloc(2); b.writeUInt16BE(e.length); c.push(b, e); }, gz: () => zlib.gzipSync(Buffer.concat(c), { level: 9 }) }; };
    const r = W(); r.i32(0x55524947); r.u16(this.names.length); for (const n of this.names) { r.utf(n); r.u16(this.par[n] ? this.ix[this.par[n]] : -1); r.f32(this.piv[n]); }
    r.u16(this.chains.length); for (const c of this.chains) { r.utf(c.n); r.u8(0, 0, 0, c.bones.length); c.bones.forEach((b, i) => { r.u16(this.ix[b]); r.f32([c.lens[i]]); }); } r.u16(0);
    const cl = Object.entries(this.clips); r.u16(cl.length); for (const [n, c] of cl) { r.utf(n); r.f32([c.L]); r.u8(c.loop ? 1 : 0, 0); r.u16(0, c.tracks.length); for (const t of c.tracks) { r.u16(this.ix[t.b]); r.u8(t.type); r.u16(t.T.length, ...t.T); if (t.type === 0) r.u16(...t.v.flat().map(v => Math.round(clamp(v, -1, 1) * 32767))); else r.f32(t.v.flat()); } }
    const gi = g => this.groups.indexOf(g), qs = [...this.quads].sort((a, b) => gi(a.g) - gi(b.g)), T = this.T, seen = new Map(), vs = [], ix = [];
    for (const q of qs) for (let i = 0; i < 4; i++) { const v = [gi(q.g), ...q.P[i].map(x => Math.round(x * 1000)), ...q.N.map(x => Math.round(x * 127)), this.ix[q.B[i][0]], this.ix[q.B[i][1]], Math.round(q.B[i][2] * 255), Math.round(q.ao[i] * 255)], k = v.join(); if (!seen.has(k)) { seen.set(k, vs.length); vs.push(v); } ix.push(seen.get(k)); } // deja ranges par groupe
    const m = W(); m.i32(0x464F5247, vs.length, qs.length); m.u8(this.groups.length); this.groups.forEach(m.utf); m.u8(this.TH.length); this.vis.forEach(s => m.i32([...s].reduce((a, g) => a | 1 << gi(g), 0)));
    m.f32(vs.flatMap(v => [v[1] / 1000, v[2] / 1000, v[3] / 1000])); m.u8(...[]); const bytes = f => m.u8(...f); const chunk = (a, f) => { for (let i = 0; i < a.length; i += 20000) f(a.slice(i, i + 20000)); };
    chunk(vs.flatMap(v => [v[4], v[5], v[6]]), bytes); m.u16(...vs.map(v => v[7])); m.u16(...vs.map(v => v[8])); for (const j of [9, 10, 0]) chunk(vs.map(v => v[j]), bytes);
    chunk(ix, a => m.i32(...a)); chunk(qs.flatMap(q => { const [px, py] = this.pos[q.pt], p = this.pat[q.pt]; return q.uv.flatMap(([u, v]) => [(px + clamp(u, .03, p.w - .03)) / T, (py + clamp(v, .03, p.h - .03)) / T].map(x => Math.round(x * 65535))); }), a => m.u16(...a));
    chunk(qs.map(q => gi(q.g)), bytes); chunk(qs.map(q => q.two), bytes); chunk(qs.map(q => q.li), bytes);
    const png = (d, ch) => { const n = ch.length, raw = Buffer.alloc((T * n + 1) * T); for (let y = 0; y < T; y++) for (let x = 0; x < T; x++) for (let j = 0; j < n; j++) raw[y * (T * n + 1) + 1 + x * n + j] = d[(y * T + x) * 4 + ch[j]]; return pngFile(T, T, n === 1 ? 0 : 2, raw); };
    const tex = this.tex.map(([c, g], i) => out(`${this.n}_${i + 1}.tex`, Buffer.concat([png(c, [0, 1, 2]), png(c, [3]), png(g, [0, 1, 2]), png(g, [3])].flatMap(b => { const l = Buffer.alloc(4); l.writeUInt32BE(b.length); return [l, b]; }))));
    console.log(`${this.n} : ${this.boxes.length} boites, ${qs.length} faces, ${this.names.length} os, ${cl.length} animations, atlas ${T}`, out(`${this.n}.rig`, r.gz()), out(`${this.n}.mesh`, m.gz()), ...tex);
  }
  // ---------------------------------------------------------------- apercu
  local(c, t) { const q = {}; if (!c) return q; const x = (c.loop ? t % c.L : Math.min(t, c.L)) * 3; for (const k of c.tracks) { let i = 0; while (i < k.T.length - 1 && k.T[i + 1] <= x) i++; const j = Math.min(i + 1, k.T.length - 1), f = i === j ? 0 : clamp((x - k.T[i]) / (k.T[j] - k.T[i])); let v = k.v[i].map((a, n) => a + (k.v[j][n] - a) * f); if (k.type === 0) { const l = Math.hypot(...v), [X, Y, Z, w] = v.map(a => a / l); v = [1 - 2 * (Y * Y + Z * Z), 2 * (X * Y - Z * w), 2 * (X * Z + Y * w), 2 * (X * Y + Z * w), 1 - 2 * (X * X + Z * Z), 2 * (Y * Z - X * w), 2 * (X * Z - Y * w), 2 * (Y * Z + X * w), 1 - 2 * (X * X + Y * Y)]; } (q[k.b] = q[k.b] || {})['rpk'[k.type]] = v; } return q; }
  fk(clip, t, aura) { const P = this.local(this.clips[clip], t), A = aura ? this.local(this.clips[aura], t) : {}, M = {}; for (const n of this.names) { const a = P[n] || {}, z = A[n] || {}, k = [0, 1, 2].map(i => (a.k || [1, 1, 1])[i] * (z.k || [1, 1, 1])[i]), r0 = mm(a.r || E3, z.r || E3), m = r0.map((v, i) => v * k[i % 3]), p = add(add(this.piv[n], add(a.p || [0, 0, 0], z.p || [0, 0, 0])), mul(mv(m, this.piv[n]), -1)), o = M[this.par[n]]; M[n] = o ? { m: mm(o.m, m), t: add(mv(o.m, p), o.t) } : { m, t: p }; } return M; }
  /** Image : meme lumiere que le shader « forge ». lit = [DIR, KEY, SKY, GROUND, RIM] */
  shot({ clip = 'idle', t = 10, ph = 1, cam = [6, 6, 20], at = [0, 5.5, 0], fov = 36, w = 420, h = 560, lit, aura } = {}) {
    const SS = 2, Wd = w * SS, Hd = h * SS, I = new Float32Array(Wd * Hd * 3), Zb = new Float32Array(Wd * Hd).fill(1e9), M = this.fk(clip, t, aura), fw = unit(sub(at, cam)), r = unit(cross(fw, [0, 1, 0])), u = cross(r, fw), f = 1 / Math.tan(fov * rad / 2), [c, g] = this.tex[ph - 1], T = this.T, [D0, KEY, SKY, GR, RIM] = lit, DIR = unit(D0);
    for (let i = 0; i < Wd * Hd; i++) I.set([.17, .17, .2], i * 3);
    const pt = (p, b) => { const m = M[b]; return mul(add(mv(m.m, p), m.t), 1 / 16); }, list = this.quads.filter(q => this.vis[ph - 1].has(q.g)).sort((a, b) => a.li - b.li);
    for (const q of list) {
      const X = q.P.map((p, i) => { const [a, b, k] = q.B[i], A = pt(p, a); return k === 1 ? A : add(mul(A, k), mul(pt(p, b), 1 - k)); }); let N = unit(mv(M[q.B[0][0]].m, q.N)); const [px, py] = this.pos[q.pt];
      const s = X.map(p => { const e = sub(p, cam), z = dot(e, fw); return [(dot(e, r) * f / z * Hd / Wd * .5 + .5) * Wd, (.5 - dot(e, u) * f / z * .5) * Hd, z]; }); if (s.some(p => p[2] < .1)) continue;
      const Vw = unit(sub(cam, X[0])); if (dot(N, Vw) < 0) { if (!q.two) continue; N = mul(N, -1); } const ndl = Math.max(0, dot(N, DIR)), hh = .5 + .5 * N[1], sp = Math.max(0, dot(N, unit(add(DIR, Vw)))) ** 26 * .55, rim = (1 - Math.max(0, dot(N, Vw))) ** 3.5 * .6 * (.4 + .6 * hh);
      for (const [a, b, d] of [[0, 1, 2], [0, 2, 3]]) { const A = s[a], B = s[b], C = s[d], ar = (B[0] - A[0]) * (C[1] - A[1]) - (B[1] - A[1]) * (C[0] - A[0]); if (Math.abs(ar) < 1e-6) continue;
        for (let y = Math.max(0, Math.floor(Math.min(A[1], B[1], C[1]))); y <= Math.min(Hd - 1, Math.max(A[1], B[1], C[1])); y++) for (let x = Math.max(0, Math.floor(Math.min(A[0], B[0], C[0]))); x <= Math.min(Wd - 1, Math.max(A[0], B[0], C[0])); x++) {
          const k1 = ((x + .5 - A[0]) * (C[1] - A[1]) - (y + .5 - A[1]) * (C[0] - A[0])) / ar, k2 = ((B[0] - A[0]) * (y + .5 - A[1]) - (B[1] - A[1]) * (x + .5 - A[0])) / ar, k0 = 1 - k1 - k2; if (k0 < 0 || k1 < 0 || k2 < 0) continue;
          const z = 1 / (k0 / A[2] + k1 / B[2] + k2 / C[2]), o = y * Wd + x; if (z > Zb[o]) continue; const L = v => (k0 * v[a] / A[2] + k1 * v[b] / B[2] + k2 * v[d] / C[2]) * z, tx = px + clamp(Math.floor(L(q.uv.map(e => e[0]))), 0, this.pat[q.pt].w - 1), ty = py + clamp(Math.floor(L(q.uv.map(e => e[1]))), 0, this.pat[q.pt].h - 1), e = (ty * T + tx) * 4;
          if (q.li) { for (let j = 0; j < 3; j++) I[o * 3 + j] += g[e + j] / 255 * .85; continue; } if (!c[e + 3]) continue; Zb[o] = z; const ao = clamp(L(q.ao) * 1.12) ** 1.2, mx = Math.min(1, Math.max(g[e], g[e + 1], g[e + 2]) / 255 * 1.15), lum = (c[e] * .3 + c[e + 1] * .55 + c[e + 2] * .15) / 255;
          for (let j = 0; j < 3; j++) { const b0 = c[e + j] / 255; I[o * 3 + j] = (b0 * (GR[j] + (SKY[j] - GR[j]) * hh + KEY[j] * ndl) * (.42 + .58 * ao) + KEY[j] * sp * lum * ao + RIM[j] * (b0 * .6 + .2) * rim * ao) * (1 - mx) + g[e + j] / 255; }
        } }
    }
    const im = new Img(w, h); for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) { const s = [0, 0, 0]; for (let a = 0; a < SS; a++) for (let b = 0; b < SS; b++) for (let j = 0; j < 3; j++) s[j] += Math.min(1, I[((y * SS + a) * Wd + x * SS + b) * 3 + j]); im.set(x, y, s.map(v => v / SS / SS * 255)); } return im;
  }
}
const CRC = (() => { const t = new Uint32Array(256); for (let n = 0; n < 256; n++) { let c = n; for (let k = 0; k < 8; k++) c = c & 1 ? 0xEDB88320 ^ (c >>> 1) : c >>> 1; t[n] = c >>> 0; } return b => { let c = 0xFFFFFFFF; for (const x of b) c = t[(c ^ x) & 255] ^ (c >>> 8); return (c ^ 0xFFFFFFFF) >>> 0; }; })();
function pngFile(w, h, type, raw) { const ck = (t, b) => { const o = Buffer.alloc(b.length + 12); o.writeUInt32BE(b.length, 0); o.write(t, 4, 'ascii'); b.copy(o, 8); o.writeUInt32BE(CRC(o.subarray(4, b.length + 8)), b.length + 8); return o; }, H = Buffer.alloc(13); H.writeUInt32BE(w, 0); H.writeUInt32BE(h, 4); H[8] = 8; H[9] = type; return Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), ck('IHDR', H), ck('IDAT', zlib.deflateSync(raw, { level: 9 })), ck('IEND', Buffer.alloc(0))]); }
/** Planche d'images cote a cote. */
function board(rows, file) { const w = Math.max(...rows.map(r => r.reduce((a, i) => a + i.w, 0))), h = rows.reduce((a, r) => a + r[0].h, 0), im = new Img(w, h); let y = 0; for (const r of rows) { let x = 0; for (const i of r) { im.blit(i, x, y); x += i.w; } y += r[0].h; } fs.mkdirSync(path.dirname(file), { recursive: true }); im.save(file); }
module.exports = { source, Boss, board, V, add, sub, mul, mv, mm, rx, ry, rz, eul, unit, cross, E3, rad, hx };
