// Outils communs aux generateurs de maillages Blockbench (repere : y vers le haut, canon vers -z, 1 unite = 1 cm).
const fs = require('fs'), zlib = require('zlib'), crypto = require('crypto');
const PAD = 3;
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

// Rectangle arrondi (contour convexe) dans le plan xy.
const rr = (cx, cy, hx, hy, r, n = 3) => [[1, 1, 0], [-1, 1, 1], [-1, -1, 2], [1, -1, 3]].flatMap(([sx, sy, q]) => Array.from({ length: n + 1 }, (_, i) => { const a = (q + i / n) * Math.PI / 2; return [cx + sx * (hx - r) + r * Math.cos(a), cy + sy * (hy - r) + r * Math.sin(a)]; }));
// Sections successives [z, contour xy] fermees aux deux bouts.
const zloft = (m, secs) => { const r = secs.map(([z, o]) => o.map(([x, y]) => [x, y, z])); loft(m, r); cap(m, r[0], true); cap(m, r[r.length - 1], false); };
const area2 = o => o.reduce((s, p, i) => { const q = o[(i + 1) % o.length]; return s + p[0] * q[1] - q[0] * p[1]; }, 0);
const inset = (o, d) => { if (!d) return o; return o.map((p, i) => { const a = o[(i + o.length - 1) % o.length], b = o[(i + 1) % o.length], n = (u, v) => { const x = v[0] - u[0], y = v[1] - u[1], l = Math.hypot(x, y); return [-y / l, x / l]; }, n1 = n(a, p), n2 = n(p, b), k = d / Math.max(.5, 1 + n1[0] * n2[0] + n1[1] * n2[1]); return [p[0] + (n1[0] + n2[0]) * k, p[1] + (n1[1] + n2[1]) * k]; }); };
const ears = o => { const id = o.map((_, i) => i), out = [], c = (a, b, p) => (b[0] - a[0]) * (p[1] - a[1]) - (b[1] - a[1]) * (p[0] - a[0]); let guard = 0; while (id.length > 3 && guard++ < 999) { for (let i = 0; i < id.length; i++) { const [a, b, d] = [id[(i + id.length - 1) % id.length], id[i], id[(i + 1) % id.length]]; if (c(o[a], o[b], o[d]) <= 1e-9) continue; if (id.some(k => k !== a && k !== b && k !== d && c(o[a], o[b], o[k]) >= 0 && c(o[b], o[d], o[k]) >= 0 && c(o[d], o[a], o[k]) >= 0)) continue; out.push([a, b, d]); id.splice(i, 1); break; } } if (id.length !== 3) throw new Error('triangulation impossible'); out.push(id); return out; };
// Profil lateral [z, y] extrude en x (centre cx, demi-largeur hx), aretes arrondies sur « b ». Le profil peut etre concave.
const slab = (m, prof, hx, b = .1, cx = 0) => { const o = area2(prof) < 0 ? prof.slice().reverse() : prof, st = [[hx, b], [hx - .3 * b, .3 * b], [hx - b, 0]], rings = [...st.map(([x, i]) => [-x, i]), ...st.slice().reverse()].map(([x, i]) => inset(o, i).map(([z, y]) => [cx + x, y, z])); loft(m, rings); const t = ears(inset(o, b)); for (const k of t) { face(m, k.map(i => rings[0][i]).reverse()); face(m, k.map(i => rings[rings.length - 1][i])); } };

const segDist = (p, [a, b]) => { const d = sub(b, a), t = Math.max(0, Math.min(1, dot(sub(p, a), d) / dot(d, d))); return len(sub(p, add(a, d, t))); };
const crcT = Array.from({ length: 256 }, (_, n) => { for (let k = 0; k < 8; k++) n = n & 1 ? 0xEDB88320 ^ (n >>> 1) : n >>> 1; return n >>> 0; }), crc = b => { let c = ~0; for (const x of b) c = crcT[(c ^ x) & 255] ^ (c >>> 8); return ~c >>> 0; };
const chunk = (t, d) => { const b = Buffer.concat([Buffer.from(t), d]), o = Buffer.alloc(b.length + 8); o.writeUInt32BE(d.length); b.copy(o, 4); o.writeUInt32BE(crc(b), b.length + 4); return o; };
const png = (w, h, d) => { const r = Buffer.alloc((w * 4 + 1) * h); for (let y = 0; y < h; y++) d.copy(r, y * (w * 4 + 1) + 1, y * w * 4, (y + 1) * w * 4); const H = Buffer.alloc(13); H.writeUInt32BE(w); H.writeUInt32BE(h, 4); H[8] = 8; H[9] = 6; return Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', H), chunk('IDAT', zlib.deflateSync(r)), chunk('IEND', Buffer.alloc(0))]); };

/**
 * Deplie, peint et enregistre les maillages crees par mesh().
 * paint(face, point) -> [r, g, b, a] ; face.wear(point, force) donne l'usure des aretes vives.
 * root : nom et pivot du groupe parent (facultatif) ; bones : { groupe : [pivot, rotation] } ; anims : { nom : { length, bones : { groupe : { rotation | position : [[t, x, y, z, 'smooth'?]] } } } }.
 */
function build({ out, name, S, D, paint, open = [], root, bones = {}, anims = {} }) {
	// L'orientation depend du sens des contours : chaque coque fermee est retournee si son volume signe est negatif.
	for (const m of meshes) { if (open.includes(m.mat)) continue; const key = p => p.map(x => x.toFixed(3)).join(), comp = new Map(), find = k => { while (comp.get(k) !== k) k = comp.get(k); return k; };
		for (const f of m.faces) { const ks = f.p.map(key); ks.forEach(k => comp.has(k) || comp.set(k, k)); ks.forEach(k => comp.set(find(k), find(ks[0]))); }
		const vol = new Map(); for (const f of m.faces) { const r = find(key(f.p[0])); let v = 0; for (let i = 1; i + 1 < f.p.length; i++) v += dot(f.p[0], cross(f.p[i], f.p[i + 1])); vol.set(r, (vol.get(r) || 0) + v); f.r = r; }
		for (const f of m.faces) if (vol.get(f.r) < 0) f.p.reverse(); console.log(m.name, 'faces', m.faces.length, 'coques', vol.size); }

	// Depliage : chaque face a plat, rangee par etageres.
	const all = []; for (const m of meshes) for (const f of m.faces) { let n = [0, 0, 0]; for (let i = 1; i + 1 < f.p.length; i++) n = add(n, cross(sub(f.p[i], f.p[0]), sub(f.p[i + 1], f.p[0]))); f.n = norm(n); let b = 0, u; f.p.forEach((p, i) => { const e = sub(f.p[(i + 1) % f.p.length], p); if (len(e) > b) { b = len(e); u = norm(e); } }); f.u = u; f.v = cross(f.n, u); const a = f.p.map(p => dot(p, f.u)), c = f.p.map(p => dot(p, f.v)); f.a0 = Math.min(...a); f.c0 = Math.min(...c); f.w = Math.max(...a) - f.a0; f.h = Math.max(...c) - f.c0; f.m = m; f.d = m.density || D; all.push(f); }
	let px = 0, py = 0, sh = 0; for (const f of all.slice().sort((a, b) => b.h * b.d - a.h * a.d)) { const w = Math.ceil(f.w * f.d) + 2 * PAD, h = Math.ceil(f.h * f.d) + 2 * PAD; if (px + w > S) { px = 0; py += sh; sh = 0; } f.x = px; f.y = py; px += w; sh = Math.max(sh, h); } console.log('atlas', py + sh, '/', S); if (py + sh > S) throw new Error('atlas plein');

	// Aretes vives convexes : elles recoivent l'usure.
	for (const m of meshes) { const E = new Map(), key = (a, b) => [a, b].map(p => p.map(x => x.toFixed(3)).join()).sort().join('|'); for (const f of m.faces) f.p.forEach((p, i) => { const k = key(p, f.p[(i + 1) % f.p.length]); (E.get(k) || E.set(k, []).get(k)).push(f); });
		for (const f of m.faces) { f.edges = []; const c = f.p.reduce((s, p) => add(s, p, 1 / f.p.length), [0, 0, 0]); f.p.forEach((p, i) => { const q = f.p[(i + 1) % f.p.length], o = E.get(key(p, q)).find(g => g !== f); if (!o) return; const co = o.p.reduce((s, p) => add(s, p, 1 / o.p.length), [0, 0, 0]); if (dot(f.n, o.n) < .9 && dot(sub(co, c), f.n) < 0) f.edges.push([p, q]); }); } }
	for (const f of all) f.wear = (p, k) => { const e = f.edges.length ? Math.min(...f.edges.map(s => segDist(p, s))) : 9; return Math.max(0, 1 - e / (.045 + .05 * noise(p[0] * 6, p[1] * 6, p[2] * 6))) * k * (.55 + noise(p[0] * 9, p[1] * 9 + 4, p[2] * 9)); };

	const img = Buffer.alloc(S * S * 4);
	for (const f of all) { const w = Math.ceil(f.w * f.d) + 2 * PAD, h = Math.ceil(f.h * f.d) + 2 * PAD, o = dot(f.p[0], f.n); for (let j = 0; j < h; j++) for (let i = 0; i < w; i++) { if (f.y + j >= S || f.x + i >= S) continue; const a = f.a0 + (i + .5 - PAD) / f.d, b = f.c0 + (j + .5 - PAD) / f.d; const c = paint(f, add(add(f.u.map(x => x * a), f.v, b), f.n, o)), k = ((f.y + j) * S + f.x + i) * 4; for (let t = 0; t < 4; t++) img[k + t] = c[t]; } }

	const uuid = () => crypto.randomUUID(), R = x => Math.round(x * 1e4) / 1e4;
	const elements = meshes.map(m => { const V = new Map(), vertices = {}, faces = {}; m.uuid = uuid(); m.faces.forEach((f, fi) => { const uv = {}, vs = f.p.map(p => { const k = p.map(x => x.toFixed(3)).join(); if (!V.has(k)) { const id = 'v' + V.size.toString(36); V.set(k, id); vertices[id] = p.map(R); } const id = V.get(k); uv[id] = [R(f.x + PAD + (dot(p, f.u) - f.a0) * f.d), R(f.y + PAD + (dot(p, f.v) - f.c0) * f.d)]; return id; }); faces['f' + fi.toString(36)] = { uv, vertices: vs, texture: 0 }; });
		return { name: m.name, color: 0, origin: [0, 0, 0], rotation: [0, 0, 0], shading: 'flat', export: true, visibility: true, locked: false, render_order: 'default', scope: 0, allow_mirror_modeling: true, vertices, faces, type: 'mesh', uuid: m.uuid }; });
	const group = (name, [origin, rotation] = [[0, 0, 0]]) => ({ name, uuid: uuid(), export: true, locked: false, visibility: true, origin, rotation: rotation || [0, 0, 0], color: 0 });
	const groups = [...new Set(meshes.map(m => m.group))].map(n => group(n, bones[n]));
	let outliner = groups.map(g => ({ uuid: g.uuid, isOpen: true, children: meshes.filter(m => m.group === g.name).map(m => m.uuid) }));
	if (root) { const g = group(root[0], [root[1]]); groups.push(g); outliner = [{ uuid: g.uuid, isOpen: true, children: outliner }]; }
	const animations = Object.entries(anims).map(([n, a]) => ({ uuid: uuid(), name: n, loop: 'once', override: false, length: a.length, snapping: 100, selected: false, anim_time_update: '', blend_weight: '', start_delay: '', loop_delay: '',
		animators: Object.fromEntries(Object.entries(a.bones).map(([b, ch]) => { const g = groups.find(g => g.name === b); if (!g) throw new Error('groupe inconnu : ' + b); return [g.uuid, { name: b, type: 'bone', keyframes: Object.entries(ch).flatMap(([channel, ks]) => ks.map(([time, x, y, z, s]) => ({ channel, data_points: [{ x, y, z }], uuid: uuid(), time, color: -1, interpolation: s ? 'catmullrom' : 'linear' }))) }]; })) }));
	fs.writeFileSync(out, JSON.stringify({ meta: { format_version: '5.0', model_format: 'free', box_uv: false }, name, resolution: { width: S, height: S }, groups, elements, outliner, animations, textures: [{ name: name + '.png', id: '0', width: S, height: S, uv_width: S, uv_height: S, visible: true, internal: true, saved: false, uuid: uuid(), source: 'data:image/png;base64,' + png(S, S, img).toString('base64') }] }));
}
module.exports = { sub, add, dot, cross, len, norm, noise, mesh, face, loft, cap, lathe, rr, zloft, slab, build };
