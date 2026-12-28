// Chargeurs creux et leurs balles (2026-12-28, demande de Paul : « que l'on voie les munitions dans le chargeur »).
// Un chargeur est un etui a quatre parois, ouvert en haut (on voit la premiere balle) et perce d'une fenetre sur chaque flanc. Les balles sont posees une par une le long de sa courbe, la premiere en haut.
// Le fichier .mesh ne contient qu'une balle : « rounds » (douille), « rounds_tip » (pointe, blanche : le jeu la teinte selon la munition) et « rounds_lift » (la planchette du ressort). « rounds » du .json dit ou les poser :
// { cap : balles d'un chargeur plein, at : [x, y, z, angle] par balle, lift : place de la planchette sous 0, 1, 2... balles }, en blocs, axes du jeu (x et y retournes). Lu par Glock17ItemRenderer.rounds().
const F = require('./facettes.js'), S2 = [1, -1];
const add = (a, b) => a.map((v, i) => v + b[i]);
/** Courbe d'un chargeur : t descend de 0 (haut) a len ; line(t) rend [z, y]. Renvoie c(t) = [z, y, angle] et at(t, q) = point a q unites vers l'arriere. */
const path = line => { const c = t => { const e = .02, a = line(t - e), b = line(t + e); return [...line(t), -Math.atan2(b[0] - a[0], a[1] - b[1])]; }; return { c, at: (t, q) => { const [z, y, a] = c(t); return [z + q * Math.cos(a), y - q * Math.sin(a)]; } }; };

/**
 * M : origine de l'os ; line : courbe ; top : haut de l'etui (t negatif = entre dans le boitier) ; d, w : profondeur et largeur ; win : [debut, fin] de la fenetre en part de la longueur ; rib : nervures de part et d'autre.
 * lean : part de l'inclinaison que prennent les balles (1 rangees en travers de la courbe, 0 a l'horizontale) ; one : une seule colonne.
 */
function hollow(g, M, line, { len, top = -1.4, d, w, mat = 'gun', base = 'park', win = [.13, .9], n = 8, rib = 0, foot = .75, over = .22, lean = 1, one = 0, th = .17 }) {
  const { c, at } = path(line), T = Array.from({ length: n + 1 }, (_, i) => i ? len * i / n : top); g.on('magazine', M);
  const quad = (t0, t1, q0, q1) => [at(t0, q0), at(t0, q1), at(t1, q1), at(t1, q0)], h = d / 2, a0 = len * win[0], a1 = len * win[1], f0 = -h * .34, f1 = h * .42, x = w / 2 - th / 2;
  const cuts = [...new Set([...T, a0, a1])].sort((p, q) => p - q);
  for (let i = 0; i + 1 < cuts.length; i++) { const [t0, t1] = [cuts[i], cuts[i + 1]], hole = win[1] > win[0] && t0 >= a0 - 1e-6 && t1 <= a1 + 1e-6;
    for (const e of S2) for (const [q0, q1] of hole ? [[-h, f0], [f1, h]] : [[-h, h]]) g.poly(quad(t0, t1, q0, q1), th, mat, { b: 0, cx: e * x }); g.poly(quad(t0, t1, -h, -h + th), w - th * 2, mat, { b: 0 }).poly(quad(t0, t1, h - th, h), w - th * 2, mat, { b: 0 }); }
  if (win[1] > win[0]) { const m = 3; for (let i = 1; i < m; i++) { const t = a0 + (a1 - a0) * i / m; for (const e of S2) g.poly(quad(t - .16, t + .16, f0, f1), th, mat, { b: 0, cx: e * x }); } // barrettes : la fenetre reste un etui, pas une cage
    for (const e of S2) for (const [q0, q1] of [[f0 - .16, f0], [f1, f1 + .16]]) for (let i = 0; i < 4; i++) g.poly(quad(a0 + (a1 - a0) * i / 4, a0 + (a1 - a0) * (i + 1) / 4, q0, q1), .08, 'park', { b: 0, cx: e * (w / 2 + .03) }); }
  if (rib) for (const e of S2) for (const [q0, q1] of [[-h - .06, -h * .7], [h * .74, h + .06]]) for (let i = 1; i < n; i++) g.poly(quad(T[i], T[i + 1], q0, q1), .12, mat, { b: 0, cx: e * (w / 2 + .05) });
  for (const e of S2) g.poly(quad(top, top + .5, -h * .2, h - .1), .16, mat, { b: 0, cx: e * (w / 2 - th - .1) }); // levres
  g.poly([at(len, -h - over), at(len, h + over), at(len + foot, h + over), at(len + foot, -h - over)], w + .42, base, { b: .14 });
  const o = g.pose ? g.pose([0, 0, 0]) : [0, 0, 0]; g.clip = { M: M.map((v, i) => v - o[i]), c, top, len, d, w, th, lean, one }; return g; }

// ------------------------------------------------------------------ une balle : axe z, culot vers +z, pointe vers -z ; rayon 1 -> r, longueur l
const SHAPE = { rifle: { neck: .66, sh: .3, tip: .3, mat: 'brass', cone: .16 }, pistol: { neck: .92, sh: .42, tip: .34, mat: 'brass', cone: .5 }, shell: { neck: 1, sh: .1, tip: .08, mat: 'red', cone: .9 }, cell: { neck: .8, sh: .16, tip: .2, mat: 'steel', cone: .7 } };
function one(atlas, px, kind, r, l) { const s = SHAPE[kind], g = new F.Mesh(atlas, px), h = l / 2, zt = -h + l * s.tip, n = 6, open = { n, open: 1 }; g.on('case');
  if (kind === 'shell') g.cyl(h - l * .26, h, r * 1.02, r * 1.02, 'brass', { n }).cyl(zt, h - l * .26, r, r, 'red', open); else g.cyl(zt + l * (s.sh * .4), h, r, r, s.mat, { n }).cyl(zt, zt + l * (s.sh * .4), r * s.neck, r, s.mat, open);
  g.on('tip').cyl(-h, zt, r * s.neck * s.cone, r * s.neck * .96, 'white', { n }); return g.m; }

/** Pose les balles : ajoute les objets a m et rend leurs places (repere de l'os magazine). N : capacite, kind : forme. */
function load(m, clip, N, kind, atlas, px) { if (!clip) return null; let at, r, l, w = 1.2;
  if (clip.at) ({ at, r, l } = clip); // barillet : places donnees
  else { const { M, c, top, len, d, w: W, th, lean } = clip, inner = W - th * 2, single = clip.one || N <= 8 || inner < .95, use = len - top - .55, rr = single ? inner / 2 : inner / 4 + .03; w = inner;
    let n = Math.max(1, Math.min(N, Math.floor(use / (single ? rr * 1.05 : rr * .8)))), step = use / n; r = Math.min(single ? inner / 2 : inner * .31, Math.max(rr, step * (single ? .5 : .92))); if (single) step = Math.min(step, r * 2.05); l = Math.min(d - th * 2 - .1, r * (kind === 'pistol' ? 4.4 : kind === 'shell' ? 5.4 : 9));
    at = Array.from({ length: n }, (_, i) => { const [z, y, a] = c(top + .3 + step * (i + .5)); return [single ? 0 : (i & 1 ? 1 : -1) * (inner / 2 - r), y - M[1], z - M[2], a * lean]; }); }
  if (!clip.at && at.length * 6 < N) return null; // bout de chargeur : le vrai est ailleurs (tambour, helice)
  const b = one(atlas, px, kind, r, l), game = ([x, y, z, a]) => [-x / 16, -y / 16, z / 16, -a].map(v => Math.round(v * 1e4) / 1e4), out = { cap: N, at: at.map(game) }; m.rounds = b.case; m.rounds_tip = b.tip;
  if (!clip.at) { const g = new F.Mesh(atlas, px); g.on('p').box(-w / 2 + .03, -.12, -l / 2, w / 2 - .03, .12, l / 2, 'brass', 0); m.rounds_lift = g.m.p; const last = at[at.length - 1], prev = at[at.length - 2] || add(last, [0, 1, 0, 0]); out.lift = [...at, last.map((v, i) => i === 0 ? 0 : v + (v - prev[i]))].map(p => game([0, p[1] + r * .4, p[2], p[3]])); }
  return out; }

const PISTOL = ['ammo_9mm', 'ammo_45', 'ammo_357', 'ammo_762x25', 'ammo_918', 'ammo_50ae', 'ammo_380', 'ammo_454', 'ammo_45lc', 'ammo_500', 'ammo_44'], SHELL = ['ammo_12g', 'ammo_23', 'grenade_40', 'slag_charge', 'spore_shell', 'corium_shell'], kindOf = a => PISTOL.includes(a) ? 'pistol' : SHELL.includes(a) ? 'shell' : a === 'energy_cell' ? 'cell' : 'rifle';
module.exports = { hollow, load, kindOf };
