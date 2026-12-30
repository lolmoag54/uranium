// Volumes a facettes : geometrie, matieres et fichiers communs aux armes (armes.js) et aux vehicules (engins.js). Aucune dependance.
// Style (2026-12-27, consigne de Paul) : volumes francs, facettes planes, arete usee plus claire, dessous sombre, matieres bien separees, pixels nets. Une finition = une autre image, meme maillage.
// Repere : x droite, y haut, z arriere (l'avant est vers -z), en unites Blockbench (16 = 1 bloc).
const zlib = require('zlib'), { Img, hex, mix, mul, clamp, h2, vn, fbm, cells } = require('./art.js');

// ------------------------------------------------------------------ vecteurs et polygones
const sub = (a, b) => a.map((v, i) => v - b[i]), add = (a, b) => a.map((v, i) => v + b[i]), dot = (a, b) => a[0] * b[0] + a[1] * b[1] + a[2] * b[2], cross = (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]], unit = a => { const l = Math.hypot(...a) || 1; return a.map(v => v / l); };
const normal = p => { const n = [0, 0, 0]; p.forEach((a, i) => { const b = p[(i + 1) % p.length]; n[0] += (a[1] - b[1]) * (a[2] + b[2]); n[1] += (a[2] - b[2]) * (a[0] + b[0]); n[2] += (a[0] - b[0]) * (a[1] + b[1]); }); return unit(n); };
const area2 = p => p.reduce((s, a, i) => { const b = p[(i + 1) % p.length]; return s + a[0] * b[1] - b[0] * a[1]; }, 0);
/** Decoupe un contour 2D (concave accepte) en triangles d'indices. */
function ears(pts) { const id = pts.map((_, i) => i), tri = [], S = (a, c, d) => (c[0] - a[0]) * (d[1] - a[1]) - (d[0] - a[0]) * (c[1] - a[1]), up = area2(pts) > 0 ? 1 : -1; let guard = 0;
  while (id.length > 3 && guard++ < 400) { let cut = false; for (let i = 0; i < id.length && !cut; i++) { const a = id[(i + id.length - 1) % id.length], c = id[i], d = id[(i + 1) % id.length]; if (S(pts[a], pts[c], pts[d]) * up <= 1e-9) continue; if (id.some(k => k !== a && k !== c && k !== d && S(pts[a], pts[c], pts[k]) * up >= 0 && S(pts[c], pts[d], pts[k]) * up >= 0 && S(pts[d], pts[a], pts[k]) * up >= 0)) continue; tri.push([a, c, d]); id.splice(i, 1); cut = true; } if (!cut) break; }
  if (id.length === 3) tri.push([...id]); return tri; }
const convex = p => { const u = Math.sign(area2(p)); return p.every((a, i) => { const b = p[(i + 1) % p.length], c = p[(i + 2) % p.length]; return ((b[0] - a[0]) * (c[1] - b[1]) - (b[1] - a[1]) * (c[0] - b[0])) * u >= -1e-7; }); };
/** Retrait d'un contour 2D vers l'interieur. */
const inset = (pts, d) => { const s = area2(pts) > 0 ? 1 : -1, n = pts.length; return pts.map((p, i) => { const a = pts[(i + n - 1) % n], c = pts[(i + 1) % n], e = unit2([p[0] - a[0], p[1] - a[1]]), f = unit2([c[0] - p[0], c[1] - p[1]]), m = unit2([-(e[1] + f[1]) * s, (e[0] + f[0]) * s]), k = Math.max(.5, m[0] * -e[1] * s + m[1] * e[0] * s); return [p[0] + m[0] * d / k, p[1] + m[1] * d / k]; }); };
const unit2 = v => { const l = Math.hypot(...v) || 1; return [v[0] / l, v[1] / l]; };
/** Coupe un polygone 3D par un plan axe = v ; garde le cote voulu. */
const clip = (p, ax, v, side) => { const o = []; p.forEach((a, i) => { const b = p[(i + 1) % p.length], da = (a[ax] - v) * side, db = (b[ax] - v) * side; if (da > -1e-7) o.push(a); if (da > 1e-7 && db < -1e-7 || da < -1e-7 && db > 1e-7) { const t = da / (da - db); o.push(a.map((x, k) => x + (b[k] - x) * t)); } }); return o; };

// ------------------------------------------------------------------ image des matieres : 8 x 10 cases de 128 px. Une matiere pleine prend 4 cases (dessus, cote, dessous, arete), une lueur une seule (derniere ligne).
const TILE = 128, COLS = 8, ROWS = 10;
class Atlas {
  /** solid : 18 matieres au plus { nom: (x, y, face) => rgb } ; glow : 8 lueurs */
  constructor(solid, glow) { this.solid = Object.keys(solid); this.glow = Object.keys(glow); this.f = { ...solid, ...glow }; if (this.solid.length > 18 || this.glow.length > 8) throw new Error('trop de matieres'); }
  cell(m, face) { const i = this.solid.indexOf(m); if (i >= 0) return [(i % 2) * 4 + face, i >> 1]; const g = this.glow.indexOf(m); if (g < 0) throw new Error('matiere inconnue ' + m); return [g, 9]; }
  image(over = {}) { const im = new Img(TILE * COLS, TILE * ROWS), f = { ...this.f, ...over }, L = [1.13, 1, .66, 1.32]; for (const m of [...this.solid, ...this.glow]) for (let k = 0; k < (this.glow.includes(m) ? 1 : 4); k++) { const [cx, cy] = this.cell(m, k), g = this.glow.includes(m); for (let y = 0; y < TILE; y++) for (let x = 0; x < TILE; x++) { const c = f[m](x, y, k); im.set(cx * TILE + x, cy * TILE + y, [...(g ? c : mul(c, L[k])).map(v => clamp(v / 255) * 255), 255]); } } return im; }
}
/** Peinture nette : quelques valeurs, un grain de pixel, des taches d'usure, et l'arete mise a nu. col : couleur ; bare : metal dessous */
const coat = (col, s, { bare = '#9aa2a8', wear = .1, grain = .1, dirt = 0, q = 1 } = {}) => (x, y, k) => {
  const X = Math.floor(x / q), Y = Math.floor(y / q); let c = mul(hex(col), 1 - grain / 2 + grain * Math.floor(h2(X, Y, s) * 4) / 3 + .1 * (Math.floor(vn(X / 9, Y / 9, s + 1) * 4) / 3 - .5));
  if (dirt && fbm(X / 13, Y / 13, s + 3) > 1 - dirt) c = mix(c, hex('#4d4030'), .45); const w = fbm(X / 5, Y / 5, s + 5); if (w > (k === 3 ? .6 : .86) - wear) c = mix(c, hex(bare), k === 3 ? .6 : .35); return c; };
const brushed = (col, s, k0 = .16) => (x, y, k) => { let c = mul(hex(col), 1 - k0 / 2 + k0 * Math.floor(vn(x / 30, y / 1.3, s) * 5) / 4); if (h2(x >> 3, y, s + 1) > .975) c = mul(c, 1.25); return k === 3 ? mix(c, [235, 238, 240], .3) : c; };
const timber = (a, b, s) => (x, y, k) => { const g = Math.sin((y + 11 * fbm(x / 34, y / 9, s)) / 1.9), t = clamp(.5 + .42 * g + .25 * (fbm(x / 50, y / 3, s + 1) - .5)); let c = mix(hex(a), hex(b), Math.floor(t * 5) / 4); if (h2(x >> 2, y, s + 2) > .985) c = mul(c, .65); return k === 3 ? mix(c, hex('#d9a878'), .35) : c; };
const grippy = (col, s) => (x, y, k) => { const d = (x & 3) < 2 === (y & 3) < 2; return mul(hex(col), (k === 3 ? 1.1 : d ? 1.12 : .88) * (.95 + .1 * h2(x, y, s))); };
const shine = (a, b, s, q = 13) => (x, y) => mix(hex(a), hex(b), Math.floor(clamp(fbm(x / q, y / q, s) * 1.7 - .35) * 5) / 4);
const stripes = (a, b, n, s) => (x, y, k) => { const c = (x + y) % (n * 2) < n ? hex(a) : hex(b); return k !== 3 && fbm(x / 7, y / 7, s) > .72 ? hex('#7d858c') : mul(c, .92 + .12 * h2(x, y, s + 1)); };

// ------------------------------------------------------------------ maillage
class Mesh {
  /** px : pixels de matiere par unite (armes 8, vehicules 2) */
  constructor(atlas, px) { this.atlas = atlas; this.px = px; this.m = {}; this.on('frame'); this.swap = {}; }
  /** Objet courant ; org : position de l'os. at : deplacement et rotation (degres, autour de l'origine de la piece) des formes qui suivent. */
  on(name, org = [0, 0, 0]) { this.cur = name; this.org = org; this.m[name] ??= []; return this; }
  at(p, r, f) { const old = this.pose, R = r.map(d => d * Math.PI / 180), rot = q => { let [x, y, z] = q; if (R[0]) [y, z] = [y * Math.cos(R[0]) - z * Math.sin(R[0]), y * Math.sin(R[0]) + z * Math.cos(R[0])]; if (R[1]) [x, z] = [x * Math.cos(R[1]) + z * Math.sin(R[1]), -x * Math.sin(R[1]) + z * Math.cos(R[1])]; if (R[2]) [x, y] = [x * Math.cos(R[2]) - y * Math.sin(R[2]), x * Math.sin(R[2]) + y * Math.cos(R[2])]; return add([x, y, z], p); }; this.pose = old ? q => old(rot(q)) : rot; f(this); this.pose = old; return this; }
  /** Une face plane convexe, sommets dans le sens direct vu de dehors ; edge : arete (plus claire). */
  face(p, mat, edge) {
    if (this.pose) p = p.map(this.pose); if (this.swap[mat]) mat = this.swap[mat]; const n = normal(p); if (!isFinite(n[0]) || Math.hypot(...n) < .5) return this;
    const a = n.map(Math.abs), [U, V] = a[0] >= a[1] && a[0] >= a[2] ? [2, 1] : a[1] >= a[2] ? [2, 0] : [0, 1], k = edge ? 3 : n[1] > .55 ? 0 : n[1] < -.45 ? 2 : 1, [cx, cy] = this.atlas.cell(mat, k), T = TILE / this.px, out = this.m[this.cur];
    const lo = i => Math.floor(Math.min(...p.map(q => q[i])) / T + 1e-6), hi = i => Math.ceil(Math.max(...p.map(q => q[i])) / T - 1e-6);
    for (let i = lo(U); i < Math.max(hi(U), lo(U) + 1); i++) for (let j = lo(V); j < Math.max(hi(V), lo(V) + 1); j++) {
      let q = p; if (hi(U) - lo(U) > 1) { q = clip(q, U, i * T, 1); q = clip(q, U, (i + 1) * T, -1); } if (hi(V) - lo(V) > 1 && q.length > 2) { q = clip(q, V, j * T, 1); q = clip(q, V, (j + 1) * T, -1); } if (q.length < 3) continue;
      const w = q.map(v => [...sub(v, this.org), cx * TILE + Math.min(TILE - .5, Math.max(.5, (v[U] - i * T) * this.px)), cy * TILE + Math.min(TILE - .5, Math.max(.5, TILE - (v[V] - j * T) * this.px))]);
      for (let t = 1; t < w.length - 1; t += 2) out.push({ v: [w[0], w[t], w[t + 1], w[Math.min(t + 2, w.length - 1)]], n });
    }
    return this;
  }
  /** Face dont on ne garantit pas le sens : d indique le dehors. */
  out(p, d, mat, edge) { const e = this.pose ? sub(this.pose(d), this.pose([0, 0, 0])) : d, n = normal(this.pose ? p.map(this.pose) : p); return this.face(dot(n, e) < 0 ? [...p].reverse() : p, mat, edge); }
  box(x0, y0, z0, x1, y1, z1, mat, b = .22) {
    b = Math.min(b, (x1 - x0) / 2.2, (y1 - y0) / 2.2, (z1 - z0) / 2.2); if (b < .09) b = 0; const L = [[x0, x1], [y0, y1], [z0, z1]], s = [-1, 1], P = (i, j, k, ax) => [i, j, k].map((e, a) => L[a][e] - (ax === a ? 0 : s[e] * b));
    for (const e of [0, 1]) { this.out([P(e, 0, 0, 0), P(e, 1, 0, 0), P(e, 1, 1, 0), P(e, 0, 1, 0)], [s[e], 0, 0], mat); this.out([P(0, e, 0, 1), P(1, e, 0, 1), P(1, e, 1, 1), P(0, e, 1, 1)], [0, s[e], 0], mat); this.out([P(0, 0, e, 2), P(1, 0, e, 2), P(1, 1, e, 2), P(0, 1, e, 2)], [0, 0, s[e]], mat);
      if (b) for (const f of [0, 1]) { this.out([P(e, f, 0, 0), P(e, f, 1, 0), P(e, f, 1, 1), P(e, f, 0, 1)], [s[e], s[f], 0], mat, 1); this.out([P(e, 0, f, 0), P(e, 1, f, 0), P(e, 1, f, 2), P(e, 0, f, 2)], [s[e], 0, s[f]], mat, 1); this.out([P(0, e, f, 1), P(1, e, f, 1), P(1, e, f, 2), P(0, e, f, 2)], [0, s[e], s[f]], mat, 1); } }
    if (b > .25) for (const i of [0, 1]) for (const j of [0, 1]) for (const k of [0, 1]) this.out([P(i, j, k, 0), P(i, j, k, 1), P(i, j, k, 2)], [s[i], s[j], s[k]], mat, 1); return this;
  }
  /** Cylindre ou cone, axe z par defaut. ri : trou au bout avant ; ring : chanfrein clair aux deux bouts. cx, cy : centre ; pour l'axe x, cx est z ; pour l'axe y, cy est z. */
  cyl(a0, a1, r0, r1, mat, { cx = 0, cy = 0, n = 12, axis = 'z', ri = 0, caps = mat, turn = 0, open } = {}) {
    const w = (a, r, z) => { const u = Math.cos(a + turn) * r, v = Math.sin(a + turn) * r; return axis === 'z' ? [cx + u, cy + v, z] : axis === 'x' ? [z, cy + v, cx + u] : [cx + u, z, cy + v]; }, A = i => 2 * Math.PI * i / n, dir = sub(w(0, 0, 1), w(0, 0, 0)), back = dir.map(v => -v), c0 = Math.min(.18, (a1 - a0) / 4) * (r0 > .5 ? 1 : 0), c1 = Math.min(.18, (a1 - a0) / 4) * (r1 > .5 ? 1 : 0);
    for (let i = 0; i < n; i++) { const o = sub(w((A(i) + A(i + 1)) / 2, 1, 0), w(0, 0, 0)), S = (z, r, y, s, e) => this.out([w(A(i), r, z), w(A(i + 1), r, z), w(A(i + 1), s, y), w(A(i), s, y)], o, mat, e); S(a0 + c0, r0, a1 - c1, r1); if (c0) S(a0, r0 - c0, a0 + c0, r0, 1); if (c1) S(a1 - c1, r1, a1, r1 - c1, 1);
      if (ri) { this.out([w(A(i), r0 - c0, a0), w(A(i + 1), r0 - c0, a0), w(A(i + 1), ri, a0), w(A(i), ri, a0)], back, caps, 1); this.out([w(A(i), ri, a0), w(A(i + 1), ri, a0), w(A(i + 1), ri, a0 + ri * 2), w(A(i), ri, a0 + ri * 2)], o.map(v => -v), 'black'); } }
    const cap = (z, r, d, m) => r > .02 && this.out(Array.from({ length: n }, (_, i) => w(A(i), r, z)), d, m); if (ri) cap(a0 + ri * 2, ri, back, 'black'); else if (!open) cap(a0, r0 - c0, back, caps); if (!open) cap(a1, r1 - c1, dir, caps); return this;
  }
  /** Contour 2D extrude. axis x : points [z, y] ; axis y : points [x, z] ; axis z : points [x, y]. taper : retrait du bout « hi » (toits et tourelles inclines). */
  prism(pts, axis, lo, hi, mat, { b = .3, taper = 0, cap = mat, lift } = {}) {
    const P = axis === 'x' ? (q, h) => [h, q[1], q[0]] : axis === 'y' ? (q, h) => [q[0], h, q[1]] : (q, h) => [q[0], q[1], h], D = axis === 'x' ? [1, 0, 0] : axis === 'y' ? [0, 1, 0] : [0, 0, 1], n = pts.length; b = Math.min(b, (hi - lo) / 2.2); if (b < .09) b = 0;
    const s = area2(pts) > 0 ? 1 : -1, rings = [[lo, b ? inset(pts, b) : pts], ...(b ? [[lo + b, pts]] : []), ...(b ? [[hi - b, taper ? inset(pts, taper * (1 - b / (hi - lo))) : pts]] : []), [hi, taper + b ? inset(pts, taper + b) : pts]]; if (lift) rings[rings.length - 1][2] = lift;
    for (let r = 0; r < rings.length - 1; r++) { const [h0, A] = rings[r], [h1, B] = rings[r + 1], edge = b && (r === 0 || r === rings.length - 2); for (let i = 0; i < n; i++) { const j = (i + 1) % n, e = [A[j][0] - A[i][0], A[j][1] - A[i][1]], o = sub(P([e[1] * s, -e[0] * s], 0), P([0, 0], 0)).map((v, k) => v + D[k] * (r === 0 && b ? -.01 : 0)), q = [P(A[i], h0), P(A[j], h0), P(B[j], h1), P(B[i], h1)]; this.out(q, o, mat, edge); } }
    for (const [r, d] of [[rings[0], D.map(v => -v)], [rings[rings.length - 1], D]]) { const [h, A] = r, m = d === D ? cap : mat; if (convex(A)) this.out(A.map(q => P(q, h)), d, m); else for (const t of ears(A)) this.out(t.map(i => P(A[i], h)), d, m); } return this;
  }
  /** Ancienne signature : profil de cote [[z, y], ...], epaisseur w, centre cx. */
  poly(pts, w, mat, { b = .3, cx = 0 } = {}) { return this.prism(pts, 'x', cx - w / 2, cx + w / 2, mat, { b }); }
  /** Volume tendu entre deux contours de meme nombre de points 3D (bas, haut). */
  loft(A, B, mat, { cap = mat, base = mat } = {}) { const n = A.length, c = [...A, ...B].reduce(add).map(v => v / n / 2); for (let i = 0; i < n; i++) { const j = (i + 1) % n, q = [A[i], A[j], B[j], B[i]], m = q.reduce(add).map(v => v / 4), o = sub(m, c); const flat = Math.abs(dot(normal([A[i], A[j], B[j]]), unit(sub(B[i], A[i])))) < .02; if (flat) this.out(q, o, mat); else { this.out([A[i], A[j], B[j]], o, mat); this.out([A[i], B[j], B[i]], o, mat); } } this.out(B, sub(B.reduce(add).map(v => v / n), c), cap); this.out(A, sub(A.reduce(add).map(v => v / n), c), base); return this; }
  /** Boulons a six pans : [[a, b], ...] sur les deux flancs (axe x) a la distance x. */
  bolts(list, x, r = .32, mat = 'steel') { for (const [z, y] of list) for (const s of [1, -1]) this.cyl(s > 0 ? x - .1 : -x - .16, s > 0 ? x + .16 : -x + .1, r, r, mat, { axis: 'x', cx: z, cy: y, n: 6 }); return this; }
  /** Texte en chiffres peints, a plat sur un flanc : dir 1 droite, -1 gauche ; z : bord avant. */
  digits(txt, x, y, z, h, dir, mat = 'white') { const G = { 0: '757577', 1: '262227', 2: '717477', 3: '717177', 4: '557111', 5: '747177', 6: '747577', 7: '711222', 8: '757577', 9: '757177', '-': '000700' }, F = { 0: '75557', 1: '26227', 2: '71747', 3: '71717', 4: '55711', 5: '74717', 6: '74757', 7: '71122', 8: '75757', 9: '75717' }, u = h / 5; [...txt].forEach((c, i) => [...F[c]].forEach((r, row) => { for (let k = 0; k < 3; k++) if (+r >> (2 - k) & 1) { const a = z + (dir > 0 ? -1 : 1) * (i * 4 + k) * u, e = a + (dir > 0 ? -u : u), Y = y + h - row * u; this.out([[x, Y, a], [x, Y, e], [x, Y - u, e], [x, Y - u, a]], [dir, 0, 0], mat); } })); return this; }
  get faces() { return Object.values(this.m).reduce((n, q) => n + q.length, 0); }
}

// ------------------------------------------------------------------ fichier : gzip de « nombre d'objets, [nom, faces, 4 x (x y z u v), normale] ». Nombre negatif : sommets ombres, un octet de plus par sommet apres v (armes_fines.js). Lu par client/MeshFile.java. Positions en 1/2048 de bloc, axes x et y retournes (repere des modeles du jeu).
function pack(m) {
  const names = Object.keys(m).filter(k => m[k].length), dark = names.some(k => m[k][0].v[0].length > 5), size = 4 + names.reduce((n, k) => n + 2 + Buffer.byteLength(k) + 4 + m[k].length * (dark ? 47 : 43), 0), b = Buffer.alloc(size); let o = b.writeInt32BE(dark ? -names.length : names.length, 0);
  const S = v => { v = Math.round(v); if (Math.abs(v) > 32767) throw new Error('hors du format : ' + v); o = b.writeInt16BE(v, o); };
  for (const k of names) { o = b.writeUInt16BE(Buffer.byteLength(k), o); o += b.write(k, o); o = b.writeInt32BE(m[k].length, o); for (const { v, n } of m[k]) { for (const p of v) { S(-p[0] * 128); S(-p[1] * 128); S(p[2] * 128); o = b.writeUInt16BE(Math.round(p[3] * 32), o); o = b.writeUInt16BE(Math.round(p[4] * 32), o); if (dark) o = b.writeUInt8(Math.round((p[5] ?? 1) * 255), o); } o = b.writeInt8(Math.round(-n[0] * 127), o); o = b.writeInt8(Math.round(-n[1] * 127), o); o = b.writeInt8(Math.round(n[2] * 127), o); } }
  return zlib.gzipSync(b, { level: 9 });
}
/** Pour view.js : quads a plat, chaque objet remis a la place de son os. */
const flat = (m, tex, org = {}, only) => Object.entries(m).flatMap(([k, l]) => only && !only(k) ? [] : l.map(q => ({ v: q.v.map(p => add(p.slice(0, 3), org[k] || [0, 0, 0])), uvs: q.v.map(p => [p[3], p[4]]), tex })));

module.exports = { Atlas, Mesh, pack, flat, coat, brushed, timber, grippy, shine, stripes, inset, TILE };
