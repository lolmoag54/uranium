// Apercu 3D hors du jeu (tampon de profondeur, sans dependance) : pour controler un modele avant de le lancer.
const { Img, mix } = require('./art.js');
const mulM = (a, b) => { const o = Array(16).fill(0); for (let i = 0; i < 4; i++) for (let j = 0; j < 4; j++) for (let k = 0; k < 4; k++) o[i * 4 + j] += a[i * 4 + k] * b[k * 4 + j]; return o; };
const T = (x, y, z) => [1, 0, 0, x, 0, 1, 0, y, 0, 0, 1, z, 0, 0, 0, 1], S = (x, y, z) => [x, 0, 0, 0, 0, y, 0, 0, 0, 0, z, 0, 0, 0, 0, 1];
const rot = (ax, d) => { const r = d * Math.PI / 180, c = Math.cos(r), s = Math.sin(r); return ax === 'x' ? [1, 0, 0, 0, 0, c, -s, 0, 0, s, c, 0, 0, 0, 0, 1] : ax === 'y' ? [c, 0, s, 0, 0, 1, 0, 0, -s, 0, c, 0, 0, 0, 0, 1] : [c, -s, 0, 0, s, c, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1]; };
const ap = (m, [x, y, z]) => [0, 1, 2].map(i => m[i * 4] * x + m[i * 4 + 1] * y + m[i * 4 + 2] * z + m[i * 4 + 3]);

/** quads : { v: 4 points (y vers le haut), uv: [u0, v0, u1, v1] en pixels, tex } ; uvs : une paire par coin, a la place de uv ; coins dans l'ordre haut-gauche, haut-droite, bas-droite, bas-gauche. */
function render(quads, { w = 300, h = 300, yaw = 35, pitch = 22, roll = 0, bg = [62, 62, 68], pad = 12 } = {}) {
  const cam = mulM(rot('z', roll), mulM(rot('x', pitch), rot('y', yaw))), pts = quads.map(q => q.v.map(p => ap(cam, p))), all = pts.flat();
  const lo = [0, 1].map(i => all.reduce((m, p) => Math.min(m, p[i]), 1e9)), hi = [0, 1].map(i => all.reduce((m, p) => Math.max(m, p[i]), -1e9)), k = Math.min((w - pad * 2) / (hi[0] - lo[0]), (h - pad * 2) / (hi[1] - lo[1]));
  const X = p => (p[0] - (lo[0] + hi[0]) / 2) * k + w / 2, Y = p => h / 2 - (p[1] - (lo[1] + hi[1]) / 2) * k, im = new Img(w, h), zb = new Float32Array(w * h).fill(-1e9);
  for (let i = 0; i < w * h; i++) im.d.set(bg ? [...bg, 255] : [0, 0, 0, 0], i * 4);
  quads.forEach((q, n) => {
    const p = pts[n], e1 = [0, 1, 2].map(i => p[1][i] - p[0][i]), e2 = [0, 1, 2].map(i => p[3][i] - p[0][i]), nx = e1[1] * e2[2] - e1[2] * e2[1], ny = e1[2] * e2[0] - e1[0] * e2[2], nz = e1[0] * e2[1] - e1[1] * e2[0], L = Math.hypot(nx, ny, nz) || 1, li = .62 + .38 * Math.abs(ny * .7 / L + nz * .6 / L + nx * .2 / L);
    for (const [a, b, c] of [[0, 1, 2], [0, 2, 3]]) {
      const A = p[a], B = p[b], C = p[c], ax = X(A), ay = Y(A), bx = X(B), by = Y(B), cx = X(C), cy = Y(C), D = (bx - ax) * (cy - ay) - (cx - ax) * (by - ay); if (Math.abs(D) < 1e-6) continue;
      const U = i => q.uvs ? q.uvs[i][0] : i === 0 || i === 3 ? q.uv[0] : q.uv[2], V = i => q.uvs ? q.uvs[i][1] : i < 2 ? q.uv[1] : q.uv[3];
      for (let y = Math.max(0, Math.floor(Math.min(ay, by, cy))); y <= Math.min(h - 1, Math.max(ay, by, cy)); y++) for (let x = Math.max(0, Math.floor(Math.min(ax, bx, cx))); x <= Math.min(w - 1, Math.max(ax, bx, cx)); x++) {
        const s = ((x + .5 - ax) * (cy - ay) - (cx - ax) * (y + .5 - ay)) / D, t = ((bx - ax) * (y + .5 - ay) - (x + .5 - ax) * (by - ay)) / D; if (s < 0 || t < 0 || s + t > 1) continue;
        const z = A[2] + (B[2] - A[2]) * s + (C[2] - A[2]) * t; if (z <= zb[y * w + x]) continue;
        const u = U(a) + (U(b) - U(a)) * s + (U(c) - U(a)) * t, v = V(a) + (V(b) - V(a)) * s + (V(c) - V(a)) * t, col = q.tex.get(Math.min(q.tex.w - 1, Math.max(0, Math.floor(u))), Math.min(q.tex.h - 1, Math.max(0, Math.floor(v)))); if (col[3] < 20) continue;
        const o = im.get(x, y), al = col[3] / 255; if (al > .95) zb[y * w + x] = z;
        im.set(x, y, [...mix(o, col.slice(0, 3).map(c => c * li), al), 255]);
      }
    }
  });
  return im;
}
/** Creature (pieces de mob.js, deja depliees) ; pose : { piece: { rot, pos, scale } } pour figer une image d'animation. */
function mobQuads(parts, tex, pose = {}) {
  const M = {}, out = [];
  for (const p of parts) {
    const a = pose[p.name] || {}, r = p.rot.map((d, i) => d + (a.rot?.[i] || 0)), o = p.off.map((d, i) => d + (a.pos ? (i === 1 ? -a.pos[i] : a.pos[i]) : 0));
    M[p.name] = [T(...o), rot('z', r[2]), rot('y', r[1]), rot('x', r[0]), S(...(a.scale || [1, 1, 1]))].reduce(mulM, p.parent ? M[p.parent] : S(1, -1, -1));
    for (const b of p.boxes) {
      const g = b.g || 0, [x, y, z] = b.p, [w, h, d] = b.s, [u, v] = b.uv, P = (i, j, k) => ap(M[p.name], [x - g + (w + 2 * g) * i, y - g + (h + 2 * g) * j, z - g + (d + 2 * g) * k]), f = (uv, ...c) => out.push({ v: c.map(q => P(...q)), uv: uv.map(n => n * 2), tex });
      f([u + d, v + d, u + d + w, v + d + h], [1, 0, 0], [0, 0, 0], [0, 1, 0], [1, 1, 0]); f([u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h], [0, 0, 1], [1, 0, 1], [1, 1, 1], [0, 1, 1]);
      f([u, v + d, u + d, v + d + h], [1, 0, 1], [1, 0, 0], [1, 1, 0], [1, 1, 1]); f([u + d + w, v + d, u + 2 * d + w, v + d + h], [0, 0, 0], [0, 0, 1], [0, 1, 1], [0, 1, 0]);
      f([u + d, v, u + d + w, v + d], [1, 0, 1], [0, 0, 1], [0, 0, 0], [1, 0, 0]); f([u + d + w, v, u + d + 2 * w, v + d], [1, 1, 0], [0, 1, 0], [0, 1, 1], [1, 1, 1]);
    }
  }
  return out;
}
/** Pose d'une animation a l'instant t (interpolation lineaire). */
function poseAt(anim, t) { const o = {}; for (const [p, tr] of Object.entries(anim.tracks)) { o[p] = {}; for (const [k, keys] of Object.entries(tr)) { let i = keys.findIndex(q => q[0] >= t); if (i < 0) i = keys.length - 1; const b = keys[i], a = keys[Math.max(0, i - 1)], f = b[0] === a[0] ? 0 : (t - a[0]) / (b[0] - a[0]); o[p][k] = [1, 2, 3].map(j => a[j] + (b[j] - a[j]) * f); } } return o; }
module.exports = { render, mobQuads, poseAt };
