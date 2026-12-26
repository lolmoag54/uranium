// Genere glock17_attachments.bbmodel (meshes + texture), dans le repere du Glock Blockbench (y vers le haut, canon vers -z).
const fs = require('fs'), zlib = require('zlib'), crypto = require('crypto');
const S = 1024, D = 32, PAD = 3;
const sub = (a, b) => [a[0] - b[0], a[1] - b[1], a[2] - b[2]], add = (a, b, k = 1) => [a[0] + b[0] * k, a[1] + b[1] * k, a[2] + b[2] * k];
const dot = (a, b) => a[0] * b[0] + a[1] * b[1] + a[2] * b[2], cross = (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]];
const len = a => Math.hypot(...a), norm = a => { const l = len(a) || 1; return a.map(x => x / l); };
const hash = (x, y, z) => { let h = (x * 374761393 + y * 668265263 + z * 2147483647) | 0; h = Math.imul(h ^ (h >>> 13), 1274126177); return ((h ^ (h >>> 16)) >>> 0) / 4294967296; };
const noise = (x, y, z) => { const i = Math.floor(x), j = Math.floor(y), k = Math.floor(z), f = x - i, g = y - j, h = z - k, L = (a, b, t) => a + (b - a) * t * t * (3 - 2 * t); return L(L(L(hash(i, j, k), hash(i + 1, j, k), f), L(hash(i, j + 1, k), hash(i + 1, j + 1, k), f), g), L(L(hash(i, j, k + 1), hash(i + 1, j, k + 1), f), L(hash(i, j + 1, k + 1), hash(i + 1, j + 1, k + 1), f), g), h); };

const meshes = [];
const mesh = (group, name, mat, local) => { const m = { group, name, mat, faces: [], local: local || (p => p) }; meshes.push(m); return m; };
const face = (m, pts, mat) => { const q = pts.filter((p, i) => len(sub(p, pts[(i + 1) % pts.length])) > 1e-4); if (q.length >= 3) m.faces.push({ p: q, mat: mat || m.mat }); };
// Relie des contours successifs ; flip inverse l'orientation des faces.
const loft = (m, rings, flip, mats) => { for (let r = 0; r + 1 < rings.length; r++) { const a = rings[r], b = rings[r + 1], n = a.length; for (let i = 0; i < n; i++) { const j = (i + 1) % n, q = [a[i], a[j], b[j], b[i]]; face(m, flip ? q.reverse() : q, mats && mats[r]); } } };
const cap = (m, ring, flip, mat) => { for (let i = 1; i + 1 < ring.length; i++) { const t = [ring[0], ring[i], ring[i + 1]]; face(m, flip ? t.reverse() : t, mat); } };
const AX = { x: [[0, 1, 0], [0, 0, 1], [1, 0, 0]], y: [[0, 0, 1], [1, 0, 0], [0, 1, 0]], z: [[1, 0, 0], [0, 1, 0], [0, 0, 1]] };
// Solide de revolution : profil [t, r, matiere du troncon suivant] le long d'un axe, t croissant = faces vers l'exterieur.
const lathe = (m, c, axis, prof, n, tf = p => p) => { const [u, v, w] = AX[axis]; const rings = prof.map(([t, r]) => Array.from({ length: n }, (_, i) => { const a = (i + .5) / n * 2 * Math.PI; return tf(add(add(add(c, w, t), u, r * Math.cos(a)), v, r * Math.sin(a))); })); loft(m, rings, false, prof.map(p => p[2])); };

// --- Silencieux ---
{ const m = mesh('silencer', 'silencer', 'metal'); const f = [[21.5 - 23.4, 0], [-1.9, .42], [0, .42], [0, .9], [-.1, .95], [-.1, 1.3], [.1, 1.42]];
  // profil decrit de l'avant (z = -23.4) vers l'arriere
  const p = [[1.9, 0, 'bore'], [1.9, .42, 'bore'], [.12, .42, 'bore'], [.12, .92, 'dark'], [0, .98], [0, 1.28], [.16, 1.42]];
  const groove = z => p.push([z, 1.42], [z + .07, 1.33, 'dark'], [z + .25, 1.33], [z + .32, 1.42]);
  [1.0, 1.6, 2.2].forEach(groove); [8.6, 9.2, 9.8].forEach(groove);
  p.push([10.55, 1.42], [10.75, 1.3], [10.85, 1.02], [10.95, 1.02, 'metal'], [11.03, 1.1, 'knurl'], [12.1, 1.1], [12.18, 1.0], [12.22, 1.0], [12.22, .45]);
  lathe(m, [0, 1.65, -23.4], 'z', p, 32); }

// --- Viseur point rouge ---
const mir = h => [...h, ...h.slice().reverse().map(([x, y]) => [-x, y])];
{ const m = mesh('red_dot', 'red_dot', 'metal');
  const outer = mir([[1.32, 3.25], [1.32, 4.75], [1.2, 5.15], [.92, 5.42], [.5, 5.54]]), inner = mir([[1.06, 3.5], [1.06, 4.68], [.98, 4.96], [.77, 5.16], [.42, 5.25]]);
  const at = (o, z, k = 1) => o.map(([x, y]) => [x * k, 4.38 + (y - 4.38) * k, z]);
  loft(m, [at(inner, 2.28), at(inner, 3.42), at(inner, 3.5, 1.05), at(outer, 3.5, .95), at(outer, 3.4), at(outer, 2.3), at(outer, 2.2, .95), at(inner, 2.2, 1.05), at(inner, 2.28)], false, ['dark']);
  const side = [[1.85, 2.58], [1.85, 3.08], [2.1, 3.36], [3.6, 3.36], [4.7, 3.22], [5.65, 3.0], [5.92, 2.82], [5.92, 2.58]], ex = (x, k) => side.map(([z, y]) => [x, 2.95 + (y - 2.95) * k, 3.9 + (z - 3.9) * k]);
  const r = [ex(-1.34, .955), ex(-1.26, 1), ex(1.26, 1), ex(1.34, .955)]; loft(m, r, true); cap(m, r[0], true); cap(m, r[3], false);
  const screw = (c, ax, R, h, s = 1) => { const q = [[0, R], [h - .03, R], [h, R - .03], [h, .11, 'dark'], [h - .06, .1, 'dark'], [h - .06, 0]]; lathe(m, c, ax, s > 0 ? q : q.map(([t, r, a], i) => [-t, r, q[i - 1] && q[i - 1][2]]).reverse(), 14); };
  screw([.78, 3.12, 4.75], 'y', .24, .2); screw([-.78, 3.12, 4.75], 'y', .24, .2);
  screw([0, 5.5, 2.85], 'y', .24, .14); screw([1.3, 4.4, 2.85], 'x', .24, .14);
  for (const s of [1, -1]) { const q = [[0, .27], [.1, .27], [.14, .23], [.14, 0]]; lathe(m, [s * 1.32, 2.98, 4.3], 'x', s > 0 ? q : q.map(([t, r]) => [-t, r]).reverse(), 14); }
  const g = mesh('red_dot', 'red_dot_glass', 'glass'); cap(g, at(inner, 2.6, 1.01), false);
  const d = mesh('red_dot', 'red_dot_light', 'light'); face(d, [[-.24, 4.06, 2.64], [.24, 4.06, 2.64], [.24, 4.54, 2.64], [-.24, 4.54, 2.64]]); }

// --- Chargeur etendu et cartouche : repere local incline du chargeur (y vers le bas) ---
const A = .3665, tf = ([x, y, z]) => [-x, -(y * Math.cos(A) - z * Math.sin(A)) - 2, y * Math.sin(A) + z * Math.cos(A) + 4];
const inv = ([x, Y, Z]) => { const y = -(Y + 2), z = Z - 4; return [-x, y * Math.cos(A) + z * Math.sin(A), -y * Math.sin(A) + z * Math.cos(A)]; };
const rect = (y, hx, z0, z1, c) => [[hx, z0 + c], [hx, z1 - c], [hx - c, z1], [-hx + c, z1], [-hx, z1 - c], [-hx, z0 + c], [-hx + c, z0], [hx - c, z0]].map(([x, z]) => tf([x, y, z]));
{ const m = mesh('magazine_ext', 'magazine_ext', 'mag', inv);
  const r = [rect(8.0, 1.06, -1.86, 1.86, .3), rect(8.42, 1.06, -1.86, 1.86, .3), rect(8.46, 1.3, -2.3, 2.2, .35), rect(8.55, 1.36, -2.36, 2.26, .35), rect(8.95, 1.36, -2.36, 2.26, .35), rect(9.08, 1.14, -1.95, 1.95, .3), rect(12.75, 1.14, -1.95, 1.95, .3), rect(12.8, 1.38, -2.5, 2.42, .4), rect(12.9, 1.46, -2.62, 2.52, .4), rect(13.45, 1.46, -2.62, 2.52, .4), rect(13.6, 1.3, -2.45, 2.35, .4)];
  loft(m, r, true); cap(m, r[r.length - 1], true); cap(m, r[0], false);
  const c = mesh('magazine', 'magazine_round', 'brass', inv);
  lathe(c, [0, .42, 0], 'z', [[-1.52, 0, 'copper'], [-1.5, .14, 'copper'], [-1.32, .29, 'copper'], [-1.05, .39, 'copper'], [-.75, .44, 'copper'], [-.42, .45, 'copper'], [-.42, .485], [1.22, .495], [1.26, .43], [1.36, .43], [1.4, .495], [1.5, .495], [1.5, .2, 'copper'], [1.49, 0]], 20, tf); }

// L'orientation depend du sens des contours : chaque coque fermee est retournee si son volume signe est negatif.
for (const m of meshes) { if (m.mat === 'glass' || m.mat === 'light') continue; const key = p => p.map(x => x.toFixed(3)).join(), comp = new Map(), find = k => { while (comp.get(k) !== k) k = comp.get(k); return k; };
  for (const f of m.faces) { const ks = f.p.map(key); ks.forEach(k => comp.has(k) || comp.set(k, k)); ks.forEach(k => comp.set(find(k), find(ks[0]))); }
  const vol = new Map(); for (const f of m.faces) { const r = find(key(f.p[0])); let v = 0; for (let i = 1; i + 1 < f.p.length; i++) v += dot(f.p[0], cross(f.p[i], f.p[i + 1])); vol.set(r, (vol.get(r) || 0) + v); f.r = r; }
  let flips = 0; for (const f of m.faces) if (vol.get(f.r) < 0) { f.p.reverse(); flips++; } console.log(m.name, 'faces', m.faces.length, 'coques', vol.size, 'retournees', flips); }

// Depliage : chaque face a plat, rangee par etageres.
const all = []; for (const m of meshes) for (const f of m.faces) { let n = [0, 0, 0]; for (let i = 1; i + 1 < f.p.length; i++) n = add(n, cross(sub(f.p[i], f.p[0]), sub(f.p[i + 1], f.p[0]))); f.n = norm(n); let b = 0, u; f.p.forEach((p, i) => { const e = sub(f.p[(i + 1) % f.p.length], p); if (len(e) > b) { b = len(e); u = norm(e); } }); f.u = u; f.v = cross(f.n, u); const a = f.p.map(p => dot(p, f.u)), c = f.p.map(p => dot(p, f.v)); f.a0 = Math.min(...a); f.c0 = Math.min(...c); f.w = Math.max(...a) - f.a0; f.h = Math.max(...c) - f.c0; f.m = m; all.push(f); }
let px = 0, py = 0, sh = 0; for (const f of all.slice().sort((a, b) => b.h - a.h)) { const w = Math.ceil(f.w * D) + 2 * PAD, h = Math.ceil(f.h * D) + 2 * PAD; if (px + w > S) { px = 0; py += sh; sh = 0; } f.x = px; f.y = py; px += w; sh = Math.max(sh, h); } console.log('atlas', py + sh, '/', S); if (py + sh > S) throw 'atlas plein';

// Aretes vives convexes : elles recoivent l'usure.
for (const m of meshes) { const E = new Map(), key = (a, b) => [a, b].map(p => p.map(x => x.toFixed(3)).join()).sort().join('|'); for (const f of m.faces) f.p.forEach((p, i) => { const k = key(p, f.p[(i + 1) % f.p.length]); (E.get(k) || E.set(k, []).get(k)).push(f); });
  for (const f of m.faces) { f.edges = []; const c = f.p.reduce((s, p) => add(s, p, 1 / f.p.length), [0, 0, 0]); f.p.forEach((p, i) => { const q = f.p[(i + 1) % f.p.length], o = E.get(key(p, q)).find(g => g !== f); if (!o) return; const co = o.p.reduce((s, p) => add(s, p, 1 / o.p.length), [0, 0, 0]); if (dot(f.n, o.n) < .9 && dot(sub(co, c), f.n) < 0) f.edges.push([p, q]); }); } }
const segDist = (p, [a, b]) => { const d = sub(b, a), t = Math.max(0, Math.min(1, dot(sub(p, a), d) / dot(d, d))); return len(sub(p, add(a, d, t))); };
const img = Buffer.alloc(S * S * 4);
const paint = (f, p) => { const m = f.mat, q = f.m.local(p); let c, wear = .5;
  const grain = noise(p[0] * 26, p[1] * 26, p[2] * 5) - .5, blot = noise(p[0] * 2.3 + 9, p[1] * 2.3, p[2] * 1.7) - .5;
  if (m === 'glass') { const s = (p[0] + p[1] * .8); return [120, 190, 215, (s > 3.2 && s < 3.5) || (s > 3.65 && s < 3.75) ? 62 : 26]; }
  if (m === 'light') { const r = Math.hypot(p[0], p[1] - 4.3); return r < .075 ? [255, 70, 55, 255] : [255, 25, 15, Math.max(0, Math.round(120 * Math.pow(Math.max(0, 1 - (r - .075) / .155), 2)))]; }
  if (m === 'brass') c = [196, 152, 72], wear = .2; else if (m === 'copper') c = [178, 104, 66], wear = .1; else if (m === 'bore') return [12, 12, 14, 255]; else if (m === 'dark') c = [27, 28, 31], wear = .25;
  else if (m === 'mag') { c = [52, 53, 58]; const [x, y, z] = q; if (Math.abs(x) > 1.1 && y > 9.15 && y < 12.7) { for (let i = 0; i < 4; i++) { const r = Math.hypot(y - 9.75 - i * .82, z - .95); if (r < .15) return [188 - r * 260, 146 - r * 240, 70 - r * 100, 255].map(Math.round); if (r < .23) c = [16, 16, 18]; } for (const g of [-1.25, -.75, -.25]) { const d = Math.abs(z - g); if (d < .09 && y > 9.4 && y < 12.45) c = [22, 22, 25]; else if (d < .13 && y > 9.4 && y < 12.45) c = [58, 60, 65]; } } if (y > 12.95 && Math.abs(f.n[0]) < .5 && f.n[1] > -.8 && ((y * 9) | 0) % 2) c = c.map(v => v * .72); }
  else if (m === 'knurl') { const a = Math.atan2(p[1] - 1.65, p[0]) * 12 / Math.PI * 2, t = p[2] * 7; const k = Math.max(Math.abs(((a + t) % 1 + 1) % 1 - .5), Math.abs(((a - t) % 1 + 1) % 1 - .5)); c = k > .38 ? [22, 23, 26] : [62, 64, 70]; }
  else c = [60, 62, 69];
  let k = 1 + grain * .13 + blot * .12; const e = f.edges.length ? Math.min(...f.edges.map(s => segDist(p, s))) : 9; const w = Math.max(0, 1 - e / (.045 + .05 * noise(p[0] * 6, p[1] * 6, p[2] * 6))) * wear * (.55 + noise(p[0] * 9, p[1] * 9 + 4, p[2] * 9));
  if (m !== 'brass' && m !== 'copper') { const s = noise(p[0] * 40, p[1] * 40, p[2] * 1.2 + 50); if (s > .9 && blot > .12) k += .22; }
  return [...c.map(v => Math.max(0, Math.min(255, Math.round(v * k + 95 * w)))), 255]; };
for (const f of all) { const w = Math.ceil(f.w * D) + 2 * PAD, h = Math.ceil(f.h * D) + 2 * PAD; for (let j = 0; j < h; j++) for (let i = 0; i < w; i++) { if (f.y + j >= S || f.x + i >= S) continue; const a = f.a0 + (i + .5 - PAD) / D, b = f.c0 + (j + .5 - PAD) / D, o = dot(f.p[0], f.n); const p = add(add(f.u.map(x => x * a), f.v, b), f.n, o); const c = paint(f, p), k = ((f.y + j) * S + f.x + i) * 4; for (let t = 0; t < 4; t++) img[k + t] = c[t]; } }

const crcT = Array.from({ length: 256 }, (_, n) => { for (let k = 0; k < 8; k++) n = n & 1 ? 0xEDB88320 ^ (n >>> 1) : n >>> 1; return n >>> 0; }), crc = b => { let c = ~0; for (const x of b) c = crcT[(c ^ x) & 255] ^ (c >>> 8); return ~c >>> 0; };
const chunk = (t, d) => { const b = Buffer.concat([Buffer.from(t), d]), o = Buffer.alloc(b.length + 8); o.writeUInt32BE(d.length); b.copy(o, 4); o.writeUInt32BE(crc(b), b.length + 4); return o; };
const png = (w, h, d) => { const r = Buffer.alloc((w * 4 + 1) * h); for (let y = 0; y < h; y++) d.copy(r, y * (w * 4 + 1) + 1, y * w * 4, (y + 1) * w * 4); const H = Buffer.alloc(13); H.writeUInt32BE(w); H.writeUInt32BE(h, 4); H[8] = 8; H[9] = 6; return Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', H), chunk('IDAT', zlib.deflateSync(r)), chunk('IEND', Buffer.alloc(0))]); };
const uuid = () => crypto.randomUUID(), R = x => Math.round(x * 1e4) / 1e4;
const elements = meshes.map(m => { const V = new Map(), vertices = {}, faces = {}; m.uuid = uuid(); m.faces.forEach((f, fi) => { const uv = {}, vs = f.p.map(p => { const k = p.map(x => x.toFixed(3)).join(); if (!V.has(k)) { const id = 'v' + V.size.toString(36); V.set(k, id); vertices[id] = p.map(R); } const id = V.get(k); uv[id] = [R(f.x + PAD + (dot(p, f.u) - f.a0) * D), R(f.y + PAD + (dot(p, f.v) - f.c0) * D)]; return id; }); faces['f' + fi.toString(36)] = { uv, vertices: vs, texture: 0 }; });
  return { name: m.name, color: 0, origin: [0, 0, 0], rotation: [0, 0, 0], shading: 'flat', export: true, visibility: true, locked: false, render_order: 'default', scope: 0, allow_mirror_modeling: true, vertices, faces, type: 'mesh', uuid: m.uuid }; });
const names = [...new Set(meshes.map(m => m.group))], groups = names.map(name => ({ name, uuid: uuid(), export: true, locked: false, visibility: true, origin: [0, 0, 0], rotation: [0, 0, 0], color: 0 }));
fs.writeFileSync(process.argv[2], JSON.stringify({ meta: { format_version: '5.0', model_format: 'free', box_uv: false }, name: 'glock17_attachments', resolution: { width: S, height: S }, groups, elements, outliner: groups.map(g => ({ uuid: g.uuid, isOpen: true, children: meshes.filter(m => m.group === g.name).map(m => m.uuid) })), textures: [{ name: 'glock17_attachments.png', id: '0', width: S, height: S, uv_width: S, uv_height: S, visible: true, internal: true, saved: false, uuid: uuid(), source: 'data:image/png;base64,' + png(S, S, img).toString('base64') }] }));
