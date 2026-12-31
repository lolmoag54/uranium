// Kaijus (2026-12-31) : creatures originales sur le theme du mod. Aucune reprise d'un monstre de film ou de jeu.
// Echelle et repere des colosses : 1 unite = 1/4 de bloc, x a droite, y en haut, l'avant vers -z, sol a y = 0. Animation par nom d'os : UraniumKaiju.Client.pose.
module.exports = L => {
  const { Rig } = L, side = s => s > 0 ? 'r' : 'l';
  class Beast extends Rig { constructor() { super(); this.px = 4; } }
  /** Anneau de n points autour de c, dans le plan perpendiculaire a la direction d ; w, h : demi-axes. was : axe de l'anneau precedent, pour ne pas vriller quand la courbe change de sens. */
  const ring = ([x, y, z, w, h], d, n, was) => { const l = Math.hypot(...d), [dx, dy, dz] = d.map(v => v / l); let r = Math.hypot(dx, dz) < .2 ? [1, 0, 0] : [-dz / Math.hypot(dx, dz), 0, dx / Math.hypot(dx, dz)]; if (was.r && r[0] * was.r[0] + r[2] * was.r[2] < 0) r = r.map(v => -v); was.r = r; const u = [r[1] * dz - r[2] * dy, r[2] * dx - r[0] * dz, r[0] * dy - r[1] * dx]; return Array.from({ length: n }, (_, i) => { const a = i * 2 * Math.PI / n + Math.PI / n, p = Math.cos(a) * w, q = Math.sin(a) * h; return [x + r[0] * p + u[0] * q, y + r[1] * p + u[1] * q, z + r[2] * p + u[2] * q]; }); };
  /** Chair : anneaux [x, y, z, demi-largeur, demi-hauteur] relies de bout en bout. */
  const flesh = (g, l, m, n = 10) => { const was = {}, R = l.map((p, i) => { const a = l[Math.max(0, i - 1)], b = l[Math.min(l.length - 1, i + 1)]; return ring(p, [b[0] - a[0], b[1] - a[1], b[2] - a[2]], n, was); }); for (let i = 1; i < R.length; i++) g.loft(R[i - 1], R[i], Array.isArray(m) ? m[i - 1] : m); return g; };
  /** Pointe conique de a vers b. */
  const spike = (g, a, b, r, m, n = 6) => flesh(g, [[...a, r, r], [...b, .12, .12]], m, n);
  /** Plaque epaisse le long d'un segment : lame de plume. up : sens de l'epaisseur. */
  const blade = (g, a, b, w, t, m) => { const d = b.map((v, i) => v - a[i]), q = k => a.map((v, i) => v + d[i] * k); return flesh(g, [[...a, t, w * .6], [...q(.4), t, w], [...q(.8), t * .8, w * .7], [...b, .1, .1]], m, 4); };

  // ================================================================== 1. Testudon : dome de basalte en orgues, cratere de corium, bec en soc, queue en masse
  const testudon = () => { const g = new Beast();
    g.bone('body', 'hull', [0, 24, 0]); flesh(g, [[0, 22, 24, 9, 6], [0, 22, 17, 17, 9], [0, 22, 0, 20, 10], [0, 22, -17, 17, 9], [0, 23, -25, 9, 7]], 'paintd', 14);
    for (let i = 0; i < 6; i++) g.box(-12, 11.6 + Math.abs(i - 2.5) * .7, -18 + i * 6.2, 12, 14, -13 + i * 6.2, 'canvas', .8);
    // lueur sous les orgues, puis les colonnes : plus on approche du sommet, plus elles sont hautes
    flesh(g, [[0, 24, 0, 21.6, 25.6], [0, 33, 0, 18.4, 21.4], [0, 40, 0, 11.6, 13.4], [0, 44, 0, 7, 7]], 'melt', 16);
    const S = 5.6; for (let q = -5; q <= 5; q++) for (let r = -5; r <= 5; r++) { const x = S * (q + r / 2), z = S * r * .866, d = Math.hypot(x / 21, z / 26); if (d > 1.02 || Math.hypot(x, z) < 5) continue; const j = Math.abs(Math.sin(q * 12.9898 + r * 78.233)), top = 26 + 21 * Math.sqrt(Math.max(0, 1.06 - d * d)) + j * 3.4; g.cyl(22 - d * 2, top, 2.95, 2.75, j > .62 ? 'dark' : 'paint', { axis: 'y', cx: x, cy: z, n: 6, turn: Math.PI / 6 }); if (j > .8) g.cyl(top - .1, top + .35, 1.5, 1.4, 'melt', { axis: 'y', cx: x, cy: z, n: 6, turn: Math.PI / 6 }); }
    g.cyl(38, 53, 6.6, 4.6, 'dark', { axis: 'y', n: 10, open: true }).cyl(50, 51.4, 4.3, 4.3, 'melt', { axis: 'y', n: 10 }); for (let i = 0; i < 10; i++) { const a = i * Math.PI / 5; spike(g, [Math.cos(a) * 4.6, 51, Math.sin(a) * 4.6], [Math.cos(a) * 5.8, 54.5 + i % 3, Math.sin(a) * 5.8], 1.5, 'paint', 5); }
    g.two(s => { for (let i = 0; i < 6; i++) spike(g, [s * (18.6 - Math.abs(i - 2.5) * 1.3), 23, -17 + i * 7], [s * (26 - Math.abs(i - 2.5) * 1.6), 20 - i % 2 * 2, -18.5 + i * 7.6], 2.5, 'canvas', 6); });
    // cou, tete, machoire
    g.bone('neck', 'body', [0, 24, -21]); flesh(g, [[0, 24, -18, 8, 7], [0, 25, -26, 6.6, 6.2], [0, 27, -33, 6.4, 5.6]], 'paintd', 12); for (let i = 0; i < 3; i++) flesh(g, [[0, 25.4 + i * 1.1, -21 - i * 4.4, 7.4 - i * .4, 6.8 - i * .4], [0, 25.8 + i * 1.1, -23 - i * 4.4, 7.2 - i * .4, 6.6 - i * .4]], 'paint', 12);
    g.bone('head', 'neck', [0, 27, -32]); flesh(g, [[0, 28, -30, 6.4, 5.2], [0, 29.4, -36, 8.4, 6.2], [0, 28.6, -43, 6.8, 4.8], [0, 26.6, -49, 3.8, 3.4]], 'paint', 12);
    flesh(g, [[0, 29.6, -44, 4.6, 3], [0, 27.4, -50, 3.2, 3.4], [0, 23, -53.4, 1.5, 1.6], [0, 20, -52.4, .3, .3]], 'canvas', 8); g.box(-2.4, 34, -42, 2.4, 36.4, -33, 'dark', .9);
    g.two(s => { g.at([s * 7.2, 30.4, -39.6], [0, -s * 24, s * 12], f => f.box(-1.4, -1.5, -2.2, 1.4, 1.4, 2.2, 'dark', .4).box(-1.55, -.7, -1.5, 1.55, .6, 1.5, 'melt', 0).box(-2, 1.2, -3, 2, 2.8, 2.8, 'paint', .6)); spike(g, [s * 6.4, 32, -34], [s * 11.4, 36.6, -29], 2.2, 'canvas', 7); spike(g, [s * 7, 28, -33], [s * 11.6, 27.6, -28.6], 1.7, 'canvas', 6); });
    g.bone('jaw', 'head', [0, 25, -33]); flesh(g, [[0, 24.4, -32, 6, 2.4], [0, 23, -40, 5.8, 2.2], [0, 22.4, -47, 3.2, 1.7]], 'paintd', 10); g.prism([[-7, 23], [7, 23], [5, 18.6], [0, 16.6], [-5, 18.6]], 'z', -46, -43, 'dark', { b: .8 }); flesh(g, [[0, 25.6, -33, 3.6, .8], [0, 24.6, -45, 2.4, .6]], 'melt', 8);
    // pattes : colonnes trapues, ongles de basalte
    for (const [f, z] of [['f', -14], ['b', 15]]) g.two(s => { const k = f + side(s), X = s * 17; g.bone('leg_' + k, 'body', [X, 21, z]); flesh(g, [[X - s * 3, 24, z, 6.6, 7.4], [X + s * 1.4, 18, z, 6.8, 7.2], [X + s * 2.4, 10.6, z, 5.4, 5.6]], 'paintd', 10); for (let i = 0; i < 3; i++) g.at([X + s * (6.4 + i * .4), 20 - i * 3.6, z], [0, 0, -s * 12], h => h.box(-1, -1.6, -4 + i * .5, 1, 1.6, 4 - i * .5, 'paint', .6));
      g.bone('shin_' + k, 'leg_' + k, [X + s * 2.4, 10.6, z]); flesh(g, [[X + s * 2.4, 11.6, z, 5.4, 5.6], [X + s * 2.4, 5, z, 5.2, 5.4], [X + s * 2.4, 0, z, 7, 7.4]], 'paintd', 10); for (let i = -1; i < 2; i++) flesh(g, [[X + s * 2.4 + i * 4, 3, z - 4.6, 2, 2.4], [X + s * 2.4 + i * 4.6, 1.2, z - 10, .6, .9]], 'dark', 6); });
    // queue : anneaux puis masse d'orgues
    g.bone('tail1', 'body', [0, 22, 23]); flesh(g, [[0, 22, 21, 7, 5.6], [0, 19.6, 30, 5, 4.2], [0, 17.6, 38, 3.8, 3.4]], 'paintd', 10); for (let i = 0; i < 3; i++) spike(g, [0, 25 - i * 2.2, 25 + i * 5], [0, 30.6 - i * 3, 28.6 + i * 5], 2, 'canvas', 5);
    g.bone('tail2', 'tail1', [0, 17.6, 37]); flesh(g, [[0, 17.6, 36, 3.8, 3.4], [0, 16.4, 46, 3, 2.8]], 'paintd', 10); flesh(g, [[0, 16, 44, 4, 3.4], [0, 16, 48, 7.4, 6], [0, 16, 54, 6.4, 5.4], [0, 16, 58, 3, 2.6]], ['paint', 'melt', 'dark'], 8); for (let i = 0; i < 7; i++) { const a = i * 2 * Math.PI / 7; spike(g, [Math.cos(a) * 6, 16 + Math.sin(a) * 5, 50.6], [Math.cos(a) * 11, 16 + Math.sin(a) * 9.4, 52], 2.3, 'paint', 6); }
    return g; };

  // ================================================================== 2. Ardevor : heron de cendre. Pattes d'echassier, cou en S, bec-harpon, crete de verre bleu, ailes en faux
  const ardevor = () => { const g = new Beast();
    g.bone('body', 'hull', [0, 48, 0]); flesh(g, [[0, 47, 25, 2.4, 2], [0, 48, 17, 6.6, 6], [0, 50, 6, 10, 9.4], [0, 53, -6, 9.6, 10], [0, 56, -14, 6, 7]], 'paint', 14); flesh(g, [[0, 43.4, 12, 4.6, 3], [0, 43, 2, 6.8, 4], [0, 45, -9, 6, 4.4], [0, 50.6, -16.6, 3.4, 4]], 'canvas', 10);
    for (let i = 0; i < 6; i++) { const z = 14 - i * 4.8, y = 53 + i * 1.7; spike(g, [0, y, z], [0, y + 8 + i, z + 6], 1.5, 'cyan', 5); } // epines de verre
    g.two(s => { for (let i = 0; i < 4; i++) g.at([s * 7.6, 55 - i * 2.6, -9 + i * 1.6], [0, -s * 34, s * 18], f => f.box(-.4, -.6, -3, .5, .6, 3, 'cyan', 0)); });
    g.bone('tail1', 'body', [0, 48, 20]); for (let i = -3; i <= 3; i++) blade(g, [i * .9, 48, 19], [i * 5.4, 43.6 - Math.abs(i), 47 - Math.abs(i) * 3], 2.2, .5, i % 2 ? 'paintd' : 'paint');
    g.bone('neck', 'body', [0, 56, -12]); flesh(g, [[0, 54, -9, 6, 6.6], [0, 60, -17, 4.4, 4.6], [0, 67, -19, 3.6, 3.8], [0, 73, -16.4, 3.2, 3.4]], 'paint', 10); for (let i = 0; i < 4; i++) blade(g, [0, 59 + i * 3, -20.6 + i * .3], [0, 52.6 + i * 3.2, -25.4 + i * .8], 1.1, 1.2, 'canvas');
    g.bone('neck2', 'neck', [0, 73, -16]); flesh(g, [[0, 72, -16.8, 3.3, 3.5], [0, 78, -14.6, 3, 3.2], [0, 84, -16.4, 3.2, 3.2]], 'paint', 10);
    g.bone('head', 'neck2', [0, 84, -16]); flesh(g, [[0, 84.4, -11.6, 2.6, 2.4], [0, 85.4, -16.4, 4.8, 4.4], [0, 84.8, -22, 3.6, 3.2], [0, 84, -26, 2.2, 2]], 'paint', 12); flesh(g, [[0, 84.8, -24, 2.3, 1.8], [0, 84.2, -34, 1.6, 1.3], [0, 83.2, -46, .25, .25]], 'dark', 8); for (const z of [-29, -33.4, -37.4]) g.two(s => spike(g, [s * 1.3, 83.8, z], [s * 2.8, 82.8, z + 3.6], .6, 'canvas', 4)); // barbelures du harpon
    g.two(s => { g.cyl(s > 0 ? 3.6 : -4.9, s > 0 ? 4.9 : -3.6, 1.5, 1.5, 'dark', { axis: 'x', cx: -19, cy: 86, n: 10 }).cyl(s > 0 ? 4.7 : -5.1, s > 0 ? 5.1 : -4.7, 1.05, 1.05, 'cyan', { axis: 'x', cx: -19, cy: 86, n: 10 }); blade(g, [s * 2.4, 87.8, -22], [s * 5.4, 90.6, -9], 1, .8, 'canvas'); });
    for (let i = 0; i < 5; i++) blade(g, [(i - 2) * 1.1, 88.4, -15 + Math.abs(i - 2)], [(i - 2) * 4.6, 101 - Math.abs(i - 2) * 3, 4 - Math.abs(i - 2) * 2], 1.5, .45, 'cyan');
    g.bone('jaw', 'head', [0, 83, -20]); flesh(g, [[0, 82.4, -19, 2.8, 1.3], [0, 82.4, -30, 1.4, .9], [0, 82.2, -43, .2, .2]], 'dark', 8); flesh(g, [[0, 80.8, -18, 2, 1.8], [0, 78, -17.4, 2.6, 3], [0, 74.6, -17.6, 1, 1.2]], 'cyan', 8); // sac vocal lumineux
    g.two(s => { const k = side(s), X = s * 7;
      g.bone('wing_' + k, 'body', [s * 9, 57, -6]); flesh(g, [[s * 7.6, 57, -8, 3, 4], [s * 12.4, 58.4, -3, 2.6, 3.4], [s * 14, 56, 8, 1.8, 2.4]], 'paint', 8); spike(g, [s * 12.6, 59, -4], [s * 15.6, 61.6, -13], 1.7, 'dark', 6); for (let i = 0; i < 6; i++) blade(g, [s * (12.6 + i * .25), 57.6 - i * 1.3, -1 + i * 1.7], [s * (15.2 + i * .3), 47 - i * 2.4, 30 - i * 2.4], 2.6, .45, i % 2 ? 'paintd' : 'paint');
      g.bone('leg_' + k, 'body', [X, 46, 3]); flesh(g, [[X - s, 48, 3, 4.4, 5.4], [X, 40, 0, 4, 4.8], [X, 30, -4.4, 2, 2.2]], 'paint', 10);
      g.bone('shin_' + k, 'leg_' + k, [X, 29, -4.4]); g.cyl(X - 2.3, X + 2.3, 2.5, 2.5, 'canvas', { axis: 'x', cx: -4.4, cy: 29, n: 10 }); flesh(g, [[X, 29, -4.4, 1.7, 1.9], [X, 16, 1.6, 1.3, 1.5], [X, 4, 3, 1.5, 1.7]], 'dark', 8); for (let i = 0; i < 4; i++) g.box(X - 1.9, 24 - i * 4.4, -3.4 + i * 1.8, X + 1.9, 25 - i * 4.4, -.4 + i * 1.8, 'canvas', .3);
      g.bone('foot_' + k, 'shin_' + k, [X, 3.4, 3]); g.cyl(X - 2, X + 2, 2.1, 2.1, 'canvas', { axis: 'x', cx: 3, cy: 3, n: 8 }); for (const a of [-1, 0, 1]) { flesh(g, [[X, 2.4, 2, 1.5, 1.6], [X + a * 4, 1.3, -6, 1.1, 1.2], [X + a * 5.6, 1.4, -10, .8, .9]], 'dark', 6); spike(g, [X + a * 5.4, 1.6, -9.6], [X + a * 6.8, .2, -14], .9, 'canvas', 5); } flesh(g, [[X, 2.2, 3.4, 1.3, 1.3], [X, .8, 11, .3, .4]], 'dark', 6); });
    return g; };

  // ================================================================== 3. Pagurok : bernard-l'ermite loge dans une tour de refroidissement. Une pince-etau enorme a droite, une petite a gauche
  const pagurok = () => { const g = new Beast();
    g.bone('body', 'hull', [0, 20, 0]); flesh(g, [[0, 21, 12, 8, 7], [0, 21, 2, 12.6, 8.4], [0, 20, -10, 11.4, 7.4], [0, 19, -18, 7, 5]], 'paint', 12); for (let i = 0; i < 4; i++) flesh(g, [[0, 23.4 - i * .5, -2 - i * 4, 11.8 - i * 1.3, 7 - i * .6], [0, 23 - i * .5, -4.6 - i * 4, 11.2 - i * 1.3, 6.6 - i * .6]], 'paintd', 12);
    // la tour, basculee vers l'arriere, avec sa couronne brisee, ses bandes et ses moules
    g.bone('shell', 'body', [0, 24, 6]); g.at([0, 21, 8], [16, 0, 0], f => { const P = [[0, 17], [8, 14.8], [18, 12], [28, 10.4], [37, 10.6], [45, 12.2]]; for (let i = 1; i < P.length; i++) f.cyl(P[i - 1][0], P[i][0], P[i - 1][1], P[i][1], i === 4 ? 'hazard' : 'canvas', { axis: 'y', n: 18, open: true }); f.cyl(0, 1, 16.8, 16.8, 'dark', { axis: 'y', n: 18 }).cyl(41.6, 42.4, 11, 11, 'lime', { axis: 'y', n: 18 });
      for (let i = 0; i < 18; i++) { const a = i * Math.PI / 9, h = [3, 6, 1, 4.6, 0, 2.4, 5, 1.4, 3.6][i % 9]; if (h) f.at([Math.cos(a) * 11.9, 44.6, Math.sin(a) * 11.9], [0, -a * 180 / Math.PI + 90, 0], q => q.box(-2.1, 0, -.6, 2.1, h, .6, 'canvas', .2)); }
      for (let i = 0; i < 12; i++) { const a = i * Math.PI / 6; f.at([Math.cos(a) * 15.6, 4, Math.sin(a) * 15.6], [0, -a * 180 / Math.PI + 90, 0], q => q.box(-.9, -4, -1.4, .9, 6, 1.4, 'dark', .3)); }
      for (let i = 0; i < 22; i++) { const a = i * 2.399, y = 5 + (i * 7.3) % 27, r = y < 8 ? 15.6 : y < 18 ? 13.4 : 11.2; spike(f, [Math.cos(a) * (r - 1), y, Math.sin(a) * (r - 1)], [Math.cos(a) * (r + 2.6), y + 1.6, Math.sin(a) * (r + 2.6)], 1.7, i % 4 ? 'rust' : 'paintd', 6); }
      for (const [a, y0, y1] of [[4.2, 9, 27], [5.4, 12, 30], [1.1, 8, 24]]) for (let y = y0; y < y1; y += 3) { const r = 14.9 - y * .16, b = a + Math.sin(y) * .09; f.at([Math.cos(b) * r, y, Math.sin(b) * r], [0, -b * 180 / Math.PI + 90, Math.sin(y * 2) * 24], q => q.box(-.35, -1.8, -.5, .35, 1.8, .5, 'lime', 0)); } }); // fissures
    // tete basse, yeux pedoncules, antennes, pieces buccales
    g.bone('head', 'body', [0, 21, -15]); flesh(g, [[0, 21, -13, 8, 6], [0, 20.6, -20, 6.4, 5], [0, 20, -25, 3, 2.8]], 'paint', 10); g.prism([[-26, 22], [-19, 25.6], [-14, 26], [-14, 23]], 'x', -1.4, 1.4, 'paintd', { b: .5 });
    g.two(s => { flesh(g, [[s * 3.6, 24, -20, 1.3, 1.3], [s * 5, 29, -23.4, 1, 1], [s * 5.6, 32.6, -25, 1.1, 1.1]], 'paintd', 7); flesh(g, [[s * 5.6, 32, -23.6, 1.4, 1.4], [s * 5.7, 33.4, -25.4, 2, 2], [s * 5.8, 34, -27.6, 1, 1]], ['dark', 'lime'], 8); flesh(g, [[s * 2, 22.4, -24, .8, .8], [s * 7, 32, -36, .5, .5], [s * 15, 34, -44, .12, .12]], 'rust', 5); });
    g.bone('jaw', 'head', [0, 18, -21]); g.two(s => { for (let i = 0; i < 3; i++) flesh(g, [[s * (1.2 + i * 1.6), 19, -22, .9, 1.1], [s * (1.8 + i * 1.9), 15, -27 + i, .8, .9], [s * (1 + i * 1.3), 11.6, -26 + i, .25, .3]], i % 2 ? 'paintd' : 'canvas', 5); }); g.box(-2.4, 17, -24.6, 2.4, 19, -22, 'lime', .3);
    // six pattes : hanche, genou haut, pointe
    g.two(s => { for (let i = 0; i < 3; i++) { const k = (i + 1) + side(s), z = -8 + i * 8, sp = -5 + i * 7, a = [s * 10, 20, z], b = [s * 23, 29 - i, z + sp], c = [s * 32, 0, z + sp * 2];
      g.bone('leg_' + k, 'body', a); flesh(g, [[...a, 3.4, 3.4], [s * 17, 26, z + sp * .55, 3.6, 3], [...b, 2.6, 2.4]], 'paint', 8); spike(g, [s * 18, 28, z + sp * .6], [s * 18.6, 33.4, z + sp * .6], 1.3, 'canvas', 5);
      g.bone('shin_' + k, 'leg_' + k, b); flesh(g, [[...b, 2.8, 2.8], [s * 29, 17, z + sp * 1.6, 2.3, 2.3], [s * 31.6, 6, z + sp * 1.9, 1.3, 1.3], [...c, .2, .2]], ['paintd', 'paint', 'dark'], 8); spike(g, [s * 27, 24, z + sp * 1.3], [s * 32, 27, z + sp * 1.3], 1.2, 'canvas', 5); } });
    /** Pince : bras, avant-bras, paume a doigt fixe ; os claw : le doigt mobile. q : taille. */
    const pincer = (s, q) => { const k = side(s), X = s * 11, E = [s * 21, 23 + q * 2, -24], W = [s * 18, 23 + q * 2, -34], up = q * 1;
      g.bone('arm_' + k, 'body', [X, 19, -12]); flesh(g, [[X, 19, -11, 3.4 * q, 3.4 * q], [s * 17, 22, -18, 3.9 * q, 3.7 * q], [...E, 3 * q, 3 * q]], 'paint', 8); spike(g, [s * 18, 24, -18], [s * 24, 30, -17], 1.8 * q, 'canvas', 6);
      g.bone('fore_' + k, 'arm_' + k, E); flesh(g, [[...E, 3.4 * q, 3.4 * q], [W[0], W[1], W[2] + 1, 3.6 * q, 4 * q], [W[0], W[1] + up, W[2] - 7 * q, 5.4 * q, 7.4 * q], [W[0], W[1] + up, W[2] - 13 * q, 4.4 * q, 6 * q]], ['paintd', 'paint', 'paint'], 10);
      flesh(g, [[W[0], W[1] - 3.4 * q, W[2] - 11 * q, 3 * q, 3 * q], [W[0], W[1] - 5 * q, W[2] - 19 * q, 2.4 * q, 2.6 * q], [W[0], W[1] - 1.4 * q, W[2] - 27 * q, .3, .3]], ['paint', 'dark'], 8); for (let i = 0; i < 4; i++) spike(g, [W[0], W[1] - 2.8 * q, W[2] - (14 + i * 2.6) * q], [W[0], W[1] - .4 * q, W[2] - (14.6 + i * 2.6) * q], .9 * q, 'canvas', 5); for (let i = 0; i < 4; i++) spike(g, [W[0], W[1] + (6.6 + i * .2) * q, W[2] - (1 + i * 3.2) * q], [W[0] + s * q, W[1] + 10.4 * q, W[2] - i * 3.2 * q], 1.3 * q, 'canvas', 5);
      g.box(s > 0 ? W[0] + 4.6 * q : W[0] - 5.6 * q, W[1] - .6 * q, W[2] - 9 * q, s > 0 ? W[0] + 5.6 * q : W[0] - 4.6 * q, W[1] + .5 * q, W[2] - 4 * q, 'lime', 0);
      g.bone('claw_' + k, 'fore_' + k, [W[0], W[1] + 5 * q, W[2] - 11 * q]); flesh(g, [[W[0], W[1] + 5 * q, W[2] - 10 * q, 3 * q, 3 * q], [W[0], W[1] + 8 * q, W[2] - 18 * q, 2.8 * q, 3 * q], [W[0], W[1] + 6 * q, W[2] - 25 * q, 1.6 * q, 1.8 * q], [W[0], W[1] + .8 * q, W[2] - 28 * q, .3, .3]], ['paint', 'paintd', 'dark'], 8); for (let i = 0; i < 3; i++) spike(g, [W[0], W[1] + 5.6 * q, W[2] - (15 + i * 3) * q], [W[0], W[1] + 2.8 * q, W[2] - (15.6 + i * 3) * q], .9 * q, 'canvas', 5); };
    pincer(1, 1.35); pincer(-1, .72); return g; };

  return { testudon, ardevor, pagurok };
};
