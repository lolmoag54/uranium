// Convertit les armes du dossier blockbench pour le jeu : maillage, textures (avec ombres incrustees), icones, et pour les armes autres que le Glock squelette et animations.
// A relancer apres une modification dans Blockbench : node tools/export_gun_mesh.js [glock17|ak47|shotgun]
// Chaque objet garde le pivot de son os dans Modelglock17.java, donc les animations restent valables.
const fs = require('fs'), path = require('path'), zlib = require('zlib');
const root = path.join(__dirname, '..'), assets = path.join(root, 'src/main/resources/assets/uranium');
const GUNS = { glock17: [['glock17.bbmodel', 'glock17_hd.png'], ['glock17_attachments.bbmodel', 'gun_attachments.png']], ak47: [['ak47.bbmodel', 'ak47.png']], shotgun: [['shotgun.bbmodel', 'shotgun.png']] };
const GLOCK_PIVOT = { frame: [0, 0, 0], slide: [0, 0, 0], barrel: [0, 1.65, -10.7], trigger: [0, -1.25, -.6], magazine: [0, -2, 4] };
const BONE = { silencer: 'barrel', red_dot: 'slide', red_dot_glass: 'slide', red_dot_light: 'slide', magazine_ext: 'magazine', magazine_round: 'magazine', magazine_base: 'magazine', sight_rail: 'frame' };
const NO_SHADOW = ['red_dot_glass', 'red_dot_light'], SMOOTH = Math.cos(40 * Math.PI / 180), REACH = 2.5, RAYS = 40;

const sub = (a, b) => [a[0] - b[0], a[1] - b[1], a[2] - b[2]], dot = (a, b) => a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
const cross = (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]], norm = a => { const l = Math.hypot(...a) || 1; return a.map(x => x / l); };

function decode(b) { let p = 8, w, h, id = []; while (p < b.length) { const n = b.readUInt32BE(p), t = b.toString('latin1', p + 4, p + 8), d = b.subarray(p + 8, p + 8 + n); if (t === 'IHDR') { w = d.readUInt32BE(0); h = d.readUInt32BE(4); if (d[8] !== 8 || d[9] !== 6 || d[12]) throw new Error('PNG RGBA 8 bits attendu'); } if (t === 'IDAT') id.push(d); p += n + 12; }
	const r = zlib.inflateSync(Buffer.concat(id)), o = Buffer.alloc(w * h * 4), s = w * 4; for (let y = 0; y < h; y++) { const f = r[y * (s + 1)]; for (let i = 0; i < s; i++) { const a = i > 3 ? o[y * s + i - 4] : 0, u = y ? o[(y - 1) * s + i] : 0, c = i > 3 && y ? o[(y - 1) * s + i - 4] : 0; let v = 0; if (f === 1) v = a; else if (f === 2) v = u; else if (f === 3) v = (a + u) >> 1; else if (f === 4) { const q = a + u - c, A = Math.abs(q - a), B = Math.abs(q - u), C = Math.abs(q - c); v = A <= B && A <= C ? a : B <= C ? u : c; } o[y * s + i] = r[y * (s + 1) + 1 + i] + v; } } return { w, h, d: o }; }
const crcT = Array.from({ length: 256 }, (_, n) => { for (let k = 0; k < 8; k++) n = n & 1 ? 0xEDB88320 ^ (n >>> 1) : n >>> 1; return n >>> 0; }), crc = b => { let c = ~0; for (const x of b) c = crcT[(c ^ x) & 255] ^ (c >>> 8); return ~c >>> 0; };
const chunk = (t, d) => { const b = Buffer.concat([Buffer.from(t), d]), o = Buffer.alloc(b.length + 8); o.writeUInt32BE(d.length); b.copy(o, 4); o.writeUInt32BE(crc(b), b.length + 4); return o; };
const encode = (w, h, d) => { const r = Buffer.alloc((w * 4 + 1) * h); for (let y = 0; y < h; y++) d.copy(r, y * (w * 4 + 1) + 1, y * w * 4, (y + 1) * w * 4); const H = Buffer.alloc(13); H.writeUInt32BE(w); H.writeUInt32BE(h, 4); H[8] = 8; H[9] = 6; return Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', H), chunk('IDAT', zlib.deflateSync(r, { level: 9 })), chunk('IEND', Buffer.alloc(0))]); };

// Arbre de boites englobantes, pour lancer les rayons des ombres.
function bvh(tris) { const lo = [9e9, 9e9, 9e9], hi = [-9e9, -9e9, -9e9]; for (const t of tris) for (const p of t.p) for (let i = 0; i < 3; i++) { lo[i] = Math.min(lo[i], p[i]); hi[i] = Math.max(hi[i], p[i]); } if (tris.length <= 6) return { lo, hi, tris }; const e = sub(hi, lo), ax = e.indexOf(Math.max(...e)); const s = tris.slice().sort((a, b) => a.c[ax] - b.c[ax]), m = s.length >> 1; return { lo, hi, a: bvh(s.slice(0, m)), b: bvh(s.slice(m)) }; }
function hit(n, o, d, best) { let t0 = 0, t1 = best; for (let i = 0; i < 3; i++) { const k = 1 / d[i]; let a = (n.lo[i] - o[i]) * k, b = (n.hi[i] - o[i]) * k; if (a > b) [a, b] = [b, a]; if (a > t0) t0 = a; if (b < t1) t1 = b; if (t0 > t1) return best; }
	if (!n.tris) return hit(n.b, o, d, hit(n.a, o, d, best)); for (const t of n.tris) { const p = cross(d, t.e2), det = dot(t.e1, p); if (Math.abs(det) < 1e-9) continue; const s = sub(o, t.p[0]), u = dot(s, p) / det; if (u < 0 || u > 1) continue; const q = cross(s, t.e1), v = dot(d, q) / det; if (v < 0 || u + v > 1) continue; const x = dot(t.e2, q) / det; if (x > 1e-4 && x < best) best = x; } return best; }
const rays = Array.from({ length: RAYS }, (_, i) => { const r = Math.sqrt((i + .5) / RAYS), a = i * 2.399963; return [r * Math.cos(a), r * Math.sin(a), Math.sqrt(1 - r * r)]; });
function open(tree, p, n) { const u = norm(cross(Math.abs(n[1]) < .9 ? [0, 1, 0] : [1, 0, 0], n)), v = cross(n, u), o = [0, 1, 2].map(i => p[i] + n[i] * .015); let s = 0; for (const r of rays) { const d = [0, 1, 2].map(i => (u[i] * r[0] + v[i] * r[1] + n[i] * r[2]) || 1e-9); s += Math.min(1, hit(tree, o, d, REACH) / REACH); } return s / RAYS; }

const SIDE = Math.PI / 2, ICONS = {
	glock17: [['glock17_icon.png', ['frame', 'slide', 'barrel', 'trigger', 'magazine', 'magazine_base'], SIDE, 0], ['silencer_9mm.png', ['silencer'], SIDE - .5, .35], ['red_dot_sight.png', ['red_dot'], .6, .35], ['extended_magazine_9mm.png', ['magazine', 'magazine_ext', 'magazine_round'], SIDE - .3, .15], ['ammo_9mm.png', ['magazine_round'], SIDE - .4, .5]],
	ak47: [['ak47_icon.png', ['frame', 'slide', 'barrel', 'trigger', 'magazine'], SIDE, 0, .6], ['ammo_762.png', ['magazine_round'], SIDE - .3, .4, .5]],
	shotgun: [['shotgun_icon.png', ['frame', 'slide', 'barrel', 'trigger'], SIDE, 0, .6], ['ammo_12g.png', ['magazine'], SIDE - .4, .4, .5]],
};
let out, scene;
for (const [gun, files] of Object.entries(GUNS)) { if (process.argv[2] && process.argv[2] !== gun) continue; out = {}; scene = {}; const data = { meshes: out };
for (const [file, texture] of files) {
	const j = JSON.parse(fs.readFileSync(path.join(root, 'blockbench', file), 'utf8')), tex = decode(Buffer.from(j.textures[0].source.split(',')[1], 'base64')), parts = {}, els = new Map(j.elements.map(e => [e.uuid, e])), groups = new Map(j.groups.map(g => [g.uuid, g.name]));
	const pivots = gun === 'glock17' ? GLOCK_PIVOT : Object.fromEntries(j.groups.map(g => [g.name, g.origin]));
	if (gun !== 'glock17') { // Le groupe « gun » devient l'os racine attendu par Modelglock17. X et Y sont inverses entre Blockbench et le jeu.
		const bone = n => n === 'gun' ? 'glock17' : n, o = pivots.gun, rad = Math.PI / 180;
		data.bones = Object.fromEntries(j.groups.map(g => [bone(g.name), [...(g.name === 'gun' ? [-o[0], 24 - o[1], o[2]] : [o[0] - g.origin[0], o[1] - g.origin[1], g.origin[2] - o[2]]), -g.rotation[0] * rad, -g.rotation[1] * rad, g.rotation[2] * rad].map(x => +x.toFixed(5))]));
		data.animations = Object.fromEntries(j.animations.map(a => [a.name, { length: a.length, bones: Object.fromEntries(Object.values(a.animators).filter(b => b.keyframes.length).map(b => { const ch = {}; for (const k of b.keyframes.slice().sort((x, y) => x.time - y.time)) { if (k.channel === 'scale') throw new Error('echelle non prise en charge'); const v = k.data_points[0]; (ch[k.channel] = ch[k.channel] || []).push([k.time, +v.x, +v.y, +v.z, k.interpolation === 'catmullrom' ? 1 : 0]); } return [bone(b.name), ch]; })) }]));
	}
	const walk = (n, g) => { if (typeof n !== 'string') { const name = groups.get(n.uuid) || n.name; if (!name.startsWith('arm_')) n.children.forEach(c => walk(c, name)); return; }
		const e = els.get(n), part = e.name in BONE ? e.name : g; if (e.type !== 'mesh') return; if ((e.rotation || []).some(x => x)) throw new Error('Rotation non prise en charge : ' + e.name);
		const faces = Object.values(e.faces).filter(f => f.vertices.length > 2).map(f => { const p = f.vertices.map(k => e.vertices[k].map((x, i) => x + e.origin[i])); let nn = [0, 0, 0]; for (let i = 1; i + 1 < p.length; i++) { const c = cross(sub(p[i], p[0]), sub(p[i + 1], p[0])); nn = nn.map((x, i) => x + c[i]); } return { k: f.vertices, p, uv: f.vertices.map(k => f.uv[k]), area: nn, n: norm(nn) }; });
		const at = new Map(); for (const f of faces) for (const k of f.k) (at.get(k) || at.set(k, []).get(k)).push(f);
		for (const f of faces) f.vn = f.k.map(k => norm(at.get(k).filter(g => dot(g.n, f.n) > SMOOTH).reduce((s, g) => s.map((x, i) => x + g.area[i]), [0, 0, 0])));
		(parts[part] = parts[part] || []).push(...faces); };
	j.outliner.forEach(n => walk(n, null));
	const done = new Uint8Array(tex.w * tex.h), sc = j.resolution.width / tex.w;
	for (const [name, faces] of Object.entries(parts)) {
		const tris = []; for (const f of faces) for (let i = 1; i + 1 < f.p.length; i++) { const p = [f.p[0], f.p[i], f.p[i + 1]]; tris.push({ p, uv: [f.uv[0], f.uv[i], f.uv[i + 1]].map(q => q.map(x => x / sc)), n: f.n, c: [0, 1, 2].map(k => p[0][k] + p[1][k] + p[2][k]), e1: sub(p[1], p[0]), e2: sub(p[2], p[0]) }); }
		scene[name] = { tris, tex };
		const pv = pivots[BONE[name] || name]; if (!pv) throw new Error('Os inconnu : ' + name);
		out[name] = faces.flatMap(f => (f.p.length === 3 ? [0, 1, 2, 2] : [0, 1, 2, 3]).flatMap(i => [-(f.p[i][0] - pv[0]) / 16, -(f.p[i][1] - pv[1]) / 16, (f.p[i][2] - pv[2]) / 16, f.uv[i][0] / j.resolution.width, f.uv[i][1] / j.resolution.height, -f.vn[i][0], -f.vn[i][1], f.vn[i][2]].map(x => +x.toFixed(5))));
		if (NO_SHADOW.includes(name)) continue;
		const tree = bvh(tris);
		for (const t of tris) { const [a, b, c] = t.uv, den = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1]); if (Math.abs(den) < 1e-9) continue; const xs = t.uv.map(q => q[0]), ys = t.uv.map(q => q[1]);
			for (let y = Math.max(0, Math.floor(Math.min(...ys)) - 1); y <= Math.min(tex.h - 1, Math.max(...ys) + 1); y++) for (let x = Math.max(0, Math.floor(Math.min(...xs)) - 1); x <= Math.min(tex.w - 1, Math.max(...xs) + 1); x++) {
				let u = ((b[1] - c[1]) * (x + .5 - c[0]) + (c[0] - b[0]) * (y + .5 - c[1])) / den, v = ((c[1] - a[1]) * (x + .5 - c[0]) + (a[0] - c[0]) * (y + .5 - c[1])) / den, w = 1 - u - v; const inside = Math.min(u, v, w) >= 0, k = y * tex.w + x;
				if (done[k] === 2 || !inside && done[k]) continue; u = Math.max(0, u); v = Math.max(0, v); w = Math.max(0, w); const s = u + v + w, P = [0, 1, 2].map(i => (t.p[0][i] * u + t.p[1][i] * v + t.p[2][i] * w) / s);
				if (!inside) { const q = [0, 1].map(i => (a[i] * u + b[i] * v + c[i] * w) / s); if (Math.hypot(q[0] - x - .5, q[1] - y - .5) > 1.5) continue; }
				if (!t.src) t.src = 1; const shade = 1.3 * (.4 + .6 * open(tree, P, t.n)) * (1 + .12 * t.n[1]); tex.o = tex.o || Buffer.from(tex.d); for (let i = 0; i < 3; i++) tex.d[k * 4 + i] = Math.min(255, tex.o[k * 4 + i] * shade); done[k] = inside ? 2 : 1; } } }
	fs.writeFileSync(path.join(assets, 'textures/entities', texture), encode(tex.w, tex.h, tex.d)); console.log(texture, Object.entries(parts).map(([k, f]) => k + ':' + f.length).join(' '));
}
fs.mkdirSync(path.join(assets, 'gun_meshes'), { recursive: true }); fs.writeFileSync(path.join(assets, 'gun_meshes', gun + '.json'), JSON.stringify(data));
for (const i of ICONS[gun]) icon(...i); }

// Icones d'inventaire : rendu orthographique des memes maillages.
function icon(file, names, yaw, pitch, roll = 0) { const N = 64, Q = 4, M = N * Q, cy = Math.cos(yaw), sy = Math.sin(yaw), cp = Math.cos(pitch), sp = Math.sin(pitch), view = ([x, y, z]) => { const a = x * cy + z * sy, d = -x * sy + z * cy; const b = y * cp - d * sp; return [a * Math.cos(roll) + b * Math.sin(roll), b * Math.cos(roll) - a * Math.sin(roll), y * sp + d * cp]; };
	const T = names.flatMap(n => scene[n].tris.map(t => ({ ...t, tex: scene[n].tex, q: t.p.map(view), m: view(t.n) }))), all = T.flatMap(t => t.q), lo = [0, 1].map(i => Math.min(...all.map(p => p[i]))), hi = [0, 1].map(i => Math.max(...all.map(p => p[i]))), k = (M - 4 * Q) / Math.max(hi[0] - lo[0], hi[1] - lo[1]), X = p => M / 2 + (p[0] - (lo[0] + hi[0]) / 2) * k, Y = p => M / 2 - (p[1] - (lo[1] + hi[1]) / 2) * k, zb = new Float64Array(M * M).fill(-1e9), px = new Float64Array(M * M * 4);
	for (const t of T) { const [a, b, c] = t.q.map(p => [X(p), Y(p), p[2]]), den = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1]); if (Math.abs(den) < 1e-9) continue; const l = .75 + .55 * Math.max(0, dot(t.m, norm([-.4, .8, .6]))) + .15 * t.m[2];
		for (let y = Math.max(0, Math.floor(Math.min(a[1], b[1], c[1]))); y < Math.min(M, Math.max(a[1], b[1], c[1])); y++) for (let x = Math.max(0, Math.floor(Math.min(a[0], b[0], c[0]))); x < Math.min(M, Math.max(a[0], b[0], c[0])); x++) { const u = ((b[1] - c[1]) * (x + .5 - c[0]) + (c[0] - b[0]) * (y + .5 - c[1])) / den, v = ((c[1] - a[1]) * (x + .5 - c[0]) + (a[0] - c[0]) * (y + .5 - c[1])) / den, w = 1 - u - v; if (u < 0 || v < 0 || w < 0) continue; const z = u * a[2] + v * b[2] + w * c[2], i = y * M + x; if (z <= zb[i]) continue; zb[i] = z; const s = [0, 1].map(q => Math.floor(u * t.uv[0][q] + v * t.uv[1][q] + w * t.uv[2][q])), o = (Math.min(t.tex.h - 1, s[1]) * t.tex.w + Math.min(t.tex.w - 1, s[0])) * 4; for (let q = 0; q < 3; q++) px[i * 4 + q] = Math.min(255, (t.tex.d[o + q] * 1.1 + 5) * l); px[i * 4 + 3] = 1; } }
	const d = Buffer.alloc(N * N * 4); for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) { const s = [0, 0, 0, 0]; for (let j = 0; j < Q; j++) for (let i = 0; i < Q; i++) { const o = ((y * Q + j) * M + x * Q + i) * 4; for (let q = 0; q < 4; q++) s[q] += px[o + q]; } if (s[3] >= Q * Q / 2) for (let q = 0; q < 4; q++) d[(y * N + x) * 4 + q] = q < 3 ? s[q] / s[3] : 255; }
	fs.writeFileSync(path.join(assets, 'textures/item', file), encode(N, N, d)); }
