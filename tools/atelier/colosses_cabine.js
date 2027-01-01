// Cabine des colosses, vue par les deux pilotes : verriere en nid d'abeille, harnais au plafond, hologrammes. Dessin maison, sans logo ni texte.
// Objets cabin_* : seulement dessines en vue cabine. Os animes par UraniumColossus.Draw.cabin : rig_r, rig_l (bras du harnais), holo_r, holo_l, holo_c.
module.exports = ({ sb, seg, axle, ram }) => {
  const around = (n, turn) => Array.from({ length: n }, (_, i) => { const a = turn + i * 2 * Math.PI / n; return [Math.cos(a), Math.sin(a)]; });
  /** P(u, v, t) place un point du plan (u, v) a l'epaisseur t. Anneau a n cotes, ou seulement ses cotes de from a to. */
  const ring = (g, P, u, v, r, ri, t0, t1, m, { n = 6, turn = Math.PI / 6, from = 0, to = n } = {}) => { const c = around(n, turn), q = (i, k, t) => P(u + c[i % n][0] * k, v + c[i % n][1] * k, t); for (let i = from; i < to; i++) g.loft([q(i, r, t0), q(i + 1, r, t0), q(i + 1, ri, t0), q(i, ri, t0)], [q(i, r, t1), q(i + 1, r, t1), q(i + 1, ri, t1), q(i, ri, t1)], m); return g; };
  const fill = (g, P, u, v, r, t0, t1, m, n = 6) => { const c = around(n, Math.PI / 6); return g.loft(c.map(([a, b]) => P(u + a * r, v + b * r, t0)), c.map(([a, b]) => P(u + a * r, v + b * r, t1)), m); };
  /** Centres d'un nid d'abeille, pointe en haut, dans un rectangle. */
  const comb = (u0, u1, v0, v1, r, f) => { const du = Math.sqrt(3) * r, dv = 1.5 * r, mid = (u0 + u1) / 2; for (let j = 0; v0 + j * dv <= v1; j++) for (let i = -40; i <= 40; i++) { const u = mid + (i + (j % 2) / 2) * du; if (u >= u0 && u <= u1) f(u, v0 + j * dv); } };
  /** Cable pendu entre deux points ; sag : creux. */
  const hose = (g, a, b, sag, r = .14, n = 7, m = 'rubber') => { const at = k => [a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k - sag * 4 * k * (1 - k), a[2] + (b[2] - a[2]) * k];
    const cut = k => { const p = at(k), q = at(k + .01), d = q.map((v, i) => v - p[i]), l = Math.hypot(...d), t = d.map(v => v / l), h = Math.hypot(t[0], t[2]) || 1, x = [t[2] / h, 0, -t[0] / h], y = [t[1] * x[2], t[2] * x[0] - t[0] * x[2], -t[1] * x[0]]; return around(5, 0).map(([c, s]) => p.map((v, i) => v + (x[i] * c + y[i] * s) * r)); };
    for (let i = 0; i < n; i++) g.loft(cut(i / n), cut((i + 1) / n), m); return g; };

  /** Sol a y, pilotes en x = +-3 ; w, d : demi-largeur et demi-profondeur ; l'avant est a z - d. Leurs yeux sont a y + 6,5 : rien devant eux entre y + 3,2 et y + 8. */
  return (g, y, z, w, d, h) => {
    const F = z - d, B = z + d, front = (u, v, t) => [u, y + v, F + t];
    const low = u => 1.7 + 1.2 * (1 - (u / w) ** 2), top = u => h - .9 - 1.5 * (u / w) ** 4, N = 14, xs = Array.from({ length: N + 1 }, (_, i) => -w + 2 * w * i / N);
    g.as('cabin', () => {
      g.box(-w, y - .8, F, w, y, B, 'grate', 0).box(-w, y + h, F, w, y + h + .6, B, 'dark', 0).box(-w, y, B - .5, w, y + h, B, 'paintd', 0);
      // verriere : mur plein sous la courbe du bas et au-dessus de celle du haut, alveoles ambre sur le bord, filets bleus sur la vitre, relief ailleurs
      for (let i = 0; i < N; i++) { const a = xs[i], b = xs[i + 1]; for (const [p, q] of [[[a, 0], [b, 0]], [[a, h], [b, h]]]) { const f = p[1] ? top : low, r = [front(a, p[1], 0), front(b, q[1], 0), front(b, f(b), 0), front(a, f(a), 0)]; g.loft(r, r.map(v => [v[0], v[1], v[2] + .5]), 'dark'); } }
      const R = .5;
      comb(-w + .7, w - .7, .5, h - .2, R, (u, v) => { const a = v - low(u), b = top(u) - v, in_ = Math.min(a, b), side = Math.abs(u) / w;
        if (Math.abs(in_) < .44) { ring(g, front, u, v, R * .99, R * .8, .3, .85, 'dark'); fill(g, front, u, v, R * .74, .5, .68, 'amber'); }
        else if (in_ > 0) { if (in_ < 1.5 && side > .42 || b < .9 || side > .84) ring(g, front, u, v, R * .97, R * .88, .3, .4, 'cyan'); }
        else fill(g, front, u, v, R * .9, .4, .62, v > 5 ? 'paint' : 'paintd'); });
      // pupitre central pendu, entre les deux pilotes
      g.two(s => g.cyl(y + h - 1.1, y + h, .24, .24, 'white', { axis: 'y', cx: s * .7, cy: z - 4.4, n: 8 }));
      g.at([0, y + h - 1.5, z - 4.3], [14, 0, 0], f => { f.box(-1.5, -.62, -.5, 1.5, .62, .4, 'dark', .14).box(-1.62, -.74, -.3, 1.62, -.56, .5, 'hazard', 0).box(-.95, -.4, .4, .95, .46, .46, 'cyan', 0); f.two(s => { for (let i = 0; i < 3; i++) f.box(s * 1.24 - .13, -.36 + i * .3, .4, s * 1.24 + .13, -.16 + i * .3, .5, i === 1 ? 'stop' : 'amber', 0); }); });
      // socle de l'hologramme du colosse
      g.cyl(y, y + 2.2, .8, .5, 'dark', { axis: 'y', cx: 0, cy: z - 4.9, n: 10 }).cyl(y + 2.2, y + 2.5, .8, .95, 'steel', { axis: 'y', cx: 0, cy: z - 4.9, n: 14 }).cyl(y + 2.5, y + 2.56, .72, .72, 'cyan', { axis: 'y', cx: 0, cy: z - 4.9, n: 14 });
      g.two(s => {
        const X = 3 * s, wall = (u, v, t) => [s * (w - t), y + v, u];
        // montant d'angle
        sb(g, s, w - 1, y, F - .1, w + .1, y + h, F + 1, 'dark', .2); sb(g, s, w - 1.12, y + 3.4, F + .3, w - .98, y + 7.4, F + .6, 'cyan', 0); sb(g, s, w - 1.25, y, F - .05, w, y + 1.5, F + 1.3, 'hazard', .15); sb(g, s, w - 1.3, y + 7.9, F + .2, w - .9, y + 8.5, F + .9, 'stop', .05);
        // flanc avant : hublot, turbine, poutres ; flanc arriere : alveoles ambre et nervures
        sb(g, s, w - .4, y, F + 1, w, y + 3.3, B, 'dark', 0); sb(g, s, w - .4, y + 7.6, F + 1, w, y + h, B, 'dark', 0); sb(g, s, w - .4, y + 3.3, z - 1.6, w, y + 7.6, B, 'dark', 0);
        sb(g, s, w - .75, y + 7.7, F + 1.2, w - .35, y + h - .2, z - 2, 'white', .15); sb(g, s, w - .8, y + 7.55, F + 1.1, w - .3, y + 7.75, z - 1.6, 'hazard', 0);
        for (const [a, b] of [[2.75, 3.25], [.5, 1]]) sb(g, s, w - .8, y + a, F + 1.1, w - .3, y + b, B - .5, 'steel', .1);
        for (let i = 0; i < 6; i++) sb(g, s, w - .7, y + .9, F + 4.6 + i * 1.5, w - .3, y + 2.9, F + 5 + i * 1.5, 'paintd', .08);
        ring(g, wall, F + 2.9, 1.9, 1.25, .85, .3, 1, 'white', { n: 14 }); ring(g, wall, F + 2.9, 1.9, .84, .66, .3, .8, 'cyan', { n: 14 }); fill(g, wall, F + 2.9, 1.9, .5, .3, .95, 'steel', 10);
        comb(F + 1.5, z - 2, 3.9, 7.2, .6, (u, v) => { if (v < 4.6 || v > 6.6) ring(g, wall, u, v, .58, .52, .15, .25, 'cyan'); });
        comb(z - 1, B - .9, 3.9, 7.2, .6, (u, v) => { const on = Math.abs(Math.sin(u * 12.9 + v * 78.2) * 43758.5) % 1; ring(g, wall, u, v, .59, .47, .35, .6, 'paintd'); fill(g, wall, u, v, .44, .38, .46, on > .42 ? 'amber' : 'dark'); });
        // plafond : rail, rampes blanches, cables
        g.box(X - .3, y + h - .35, F + 1, X + .3, y + h, B, 'steel', .08); sb(g, s, 3.6, y + h - .3, F + 1.4, 5.5, y + h, F + 2.9, 'white', .1); sb(g, s, 3.8, y + h - .36, F + 1.6, 5.3, y + h - .28, F + 2.7, 'lamp', 0);
        hose(g, [s * 5.9, y + h, F + 1.2], [s * 1.7, y + h, F + 2.2], 1); hose(g, [s * 5.9, y + h - .4, F + 1.6], [s * 2.6, y + h, F + 3.4], 1.5, .11); hose(g, [s * 1.2, y + h, F + 3.2], [X, y + h - .6, z + 2.4], 1, .12);
        // harnais : chariot, colonne articulee, plaque de dos
        g.box(X - 1.1, y + h - 1.1, z + 1.7, X + 1.1, y + h - .2, z + 3.9, 'white', .25); axle(g, X, y + h - 1.4, z + 2.8, 1, .7); seg(g, [X, y + 5.9, z + 2.4, .55, .5], [X, y + h - 1.5, z + 2.8, .8, .65], 'dark', .3); g.box(X - .95, y + 6.4, z + 2, X + .95, y + 7.4, z + 2.3, 'white', .15);
        for (let i = 0; i < 4; i++) g.box(X - .4, y + 3.2 + i * .75, z + 2.05, X + .4, y + 3.75 + i * .75, z + 2.75, 'steel', .1); g.box(X - 1, y + 3.7, z + 1.9, X + 1, y + 5.7, z + 2.15, 'white', .2).box(X - .25, y + 4.4, z + 2.1, X + .25, y + 5.3, z + 2.2, 'cyan', 0);
        g.two(k => { hose(g, [X + k * .9, y + h - .8, z + 3.6], [X + k * .5, y + 4.2, z + 2.7], 1.4, .13); ram(g, [X + k * .9, y + h - 1, z + 2], [X + k * .75, y + 5.6, z + 2.2], .2);
          // sabots, un par pied
          g.box(X + k * .62 - .5, y, z + .1, X + k * .62 + .5, y + .22, z + 2, 'steel', .08).box(X + k * .62 - .42, y + .2, z - .25, X + k * .62 + .42, y + .6, z + .15, 'dark', .1).box(X + k * .62 - .16, y + .32, z - .33, X + k * .62 + .16, y + .5, z - .2, 'lamp', 0); sb(g, k * s > 0 ? s : s, k * s > 0 ? 4.1 : 1.65, y + .1, z + .4, k * s > 0 ? 4.35 : 1.9, y + .9, z + 1.7, 'hazard', .05); });
        ring(g, (u, v, t) => [u, y + t, v], X, z + 1, 2.1, 1.85, 0, .06, 'cyan', { n: 20 });
        // tablette inclinee sous la verriere, et hologramme de bord
        g.at([X, y + 2, F + 1.5], [32, 0, 0], f => { f.box(-1.7, -.2, -.9, 1.7, .1, .9, 'dark', .1).box(-1.5, .1, -.1, -.1, .15, .7, 'cyan', 0); for (let i = 0; i < 4; i++) for (let j = 0; j < 2; j++) f.box(.15 + i * .35, .1, -.05 + j * .4, .38 + i * .35, .2, .2 + j * .4, (i + j) % 3 ? 'amber' : 'stop', 0); });
        g.at([s * 5, y + 5.5, F + 2.6], [0, -s * 38, 0], f => { const P = (u, v, t) => [u, v, t]; for (const [a, b, c, e] of [[-.9, .95, -.3, 1], [.3, .95, .9, 1], [-.9, -1, -.3, -.95], [.3, -1, .9, -.95], [-.9, .5, -.85, 1], [.85, .5, .9, 1], [-.9, -1, -.85, -.5], [.85, -1, .9, -.5]]) f.box(a, b, 0, c, e, .03, 'cyan', 0); ring(f, P, 0, .2, .5, .45, 0, .03, 'cyan', { n: 16 }); ring(f, P, 0, .2, .26, .2, 0, .03, 'cyan', { n: 16, from: 2, to: 11 }); for (let i = 0; i < 5; i++) f.box(-.6, -.42 - i * .1, 0, -.6 + [1.1, .7, 1.2, .5, .9][i], -.38 - i * .1, .03, 'cyan', 0); });
      });
    });
    g.two(s => { const k = s > 0 ? 'r' : 'l', X = 3 * s, e = X + 1.75 * s;
      // bras du harnais, du cote exterieur : il accompagne les coups
      g.bone('rig_' + k, 'head', [e, y + 5.8, z + 1.6]).as('cabin', () => { axle(g, e, y + 5.8, z + 1.6, .4, .55, 'white'); seg(g, [e, y + 4.5, z + .2, .3, .32], [e, y + 5.7, z + 1.5, .36, .4], 'dark', .15); g.cyl(e - .42, e + .42, .4, .4, 'steel', { axis: 'x', cx: z + .1, cy: y + 4.45, n: 10 });
        g.box(e - .3, y + 4.25, z - 2.5, e + .3, y + 4.55, z, 'white', .14).box(e - .34, y + 4.4, z - 1.9, e + .34, y + 4.6, z - .6, 'paint', .05).cyl(z - 2.9, z - 2.4, .34, .34, 'dark', { cx: e, cy: y + 4.5, n: 10 }).cyl(z - 2.95, z - 2.86, .22, .22, 'cyan', { cx: e, cy: y + 4.5, n: 10 }).cyl(y + 4.5, y + 5.2, .12, .12, 'rubber', { axis: 'y', cx: e, cy: z - 2.3, n: 7 }).box(e - .09, y + 5.18, z - 2.4, e + .09, y + 5.28, z - 2.2, 'stop', 0); ram(g, [e, y + 5.5, z + 1], [e, y + 4.8, z - .9], .13); });
      // anneaux de lumiere autour du pilote
      g.bone('holo_' + k, 'head', [X, y + 4.5, z + 1]).as('cabin', () => { const P = (u, v, t) => [u, y + 4.5 + t, v], o = { n: 48, turn: 0 }; for (const [a, b] of [[0, 11], [16, 27], [32, 43]]) ring(g, P, X, z + 1, 3, 2.95, 0, .03, 'cyan', { ...o, from: a, to: b }); for (const [a, b] of [[4, 9], [20, 25], [36, 41]]) ring(g, P, X, z + 1, 2.8, 2.7, .08, .1, 'cyan', { ...o, from: a, to: b }); for (let i = 0; i < 48; i += 4) ring(g, P, X, z + 1, 3.1, 3.06, 0, .1, 'cyan', { ...o, from: i, to: i + 1 }); });
    });
    // petit colosse de lumiere, qui tourne
    g.bone('holo_c', 'head', [0, y + 2.9, z - 4.9]).as('cabin', () => { const q = (x0, a, x1, b, t = .14) => g.box(x0, y + 2.9 + a, z - 4.9 - t, x1, y + 2.9 + b, z - 4.9 + t, 'cyan', 0); q(-.34, .72, .34, 1.2, .2); q(-.13, 1.25, .13, 1.45); q(-.2, .55, .2, .68); g.two(s => { const b = (x0, a, x1, c, t) => s > 0 ? q(x0, a, x1, c, t) : q(-x1, a, -x0, c, t); b(.4, .95, .62, 1.25, .2); b(.42, .42, .58, .9); b(.06, 0, .24, .5); b(.04, -.1, .28, -.02, .22); }); });
    return g.on('head', g.bones.head.at);
  };
};
