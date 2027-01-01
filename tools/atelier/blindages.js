// Blindages des colosses (2027-01-01) : un jeu de pieces par metal, objets mk1_ (thorium) a mk5_ (plutonium). La silhouette grossit a chaque metal.
// Chaque robot a son motif : cornes (Aurochs), remiges (Strix), eclats de glace (Arctos), faux d'insecte (Empusa). Seules les lueurs `lamp` prennent la couleur du metal.
// Les points d'attache sont cherches par lancer de rayon sur le robot nu : un modele retouche garde ses pieces collees a la tole.
module.exports = (L, { arc, aim, tube }) => {
  const add = (a, b, k = 1) => a.map((v, i) => v + b[i] * k), sub = (a, b) => a.map((v, i) => v - b[i]), dot = (a, b) => a[0] * b[0] + a[1] * b[1] + a[2] * b[2], cross = (a, b) => [a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]], unit = a => { const l = Math.hypot(...a); return a.map(v => v / l); };
  /** Premier point touche sur les os donnes, depuis p vers d. */
  const caster = g => { const T = []; for (const [k, l] of Object.entries(g.m)) { if (/cabin_|gun_|blade_/.test(k)) continue; const b = k.replace(/^(glow_|lamp_)/, ''), o = g.bones[b].at; for (const { v } of l) { const q = v.map(c => add(c.slice(0, 3), o)); for (let i = 2; i < q.length; i++) T.push([b, q[0], sub(q[i - 1], q[0]), sub(q[i], q[0])]); } }
    return (bones, p, d) => { let best = 1e9; d = unit(d); for (const [b, a, e, f] of T) { if (!bones.includes(b)) continue; const h = cross(d, f), k = dot(e, h); if (Math.abs(k) < 1e-9) continue; const s = sub(p, a), u = dot(s, h) / k; if (u < 0 || u > 1) continue; const q = cross(s, e), w = dot(d, q) / k; if (w < 0 || u + w > 1) continue; const t = dot(f, q) / k; if (t > 0 && t < best) best = t; }
      if (best === 1e9) throw new Error(`blindage : rien sous ${bones} depuis ${p}`); return add(p, d, best); }; };

  const base = (g, p, d, r) => aim(g, add(p, unit(d), -.8), d, h => h.cyl(-.6, 1.5, r * 1.5, r * 1.35, 'dark', { n: 8 }).cyl(1.3, 2.2, r * 1.25, r * 1.15, 'brass', { n: 8 }));
  /** Un piquant, de longueur l et de rayon r a la base ; c : direction vers laquelle il se courbe ; hot : pointe ou nervure allumee. */
  const SPIKE = {
    horn: (g, p, d, l, r, c, hot) => { d = unit(d); base(g, p, d, r); const at = (k, b) => add(add(p, d, l * k), c, l * b); tube(g, [p, at(.34, .02), at(.64, .12), at(.84, .27), at(.97, .46)], [r, r * .86, r * .62, r * .36, .08], ['canvas', 'canvas', hot ? 'lamp' : 'canvas', 'steel'], 8); aim(g, at(.34, .02), sub(at(.64, .12), at(.34, .02)), h => h.cyl(-.7, .7, r * .98, r * .94, 'brass', { n: 8 })); },
    blade: (g, p, d, l, r, c, hot) => { d = unit(d); base(g, p, d, r * .8); aim(g, p, add(d, c, .18), h => { const w = r * 1.25; h.prism([[-w, 0], [w, 0], [w * 1.1, l * .55], [0, l], [-w * .8, l * .62]], 'y', -.55, .55, 'paint', { b: .3 }).prism([[-w * .72, l * .42], [w * .8, l * .42], [w * .86, l * .6], [0, l * 1.1], [-w * .6, l * .66]], 'y', -.8, .8, 'canvas', { b: .3 }).box(-.3, -1, l * .05, .3, 1, l * .8, hot ? 'lamp' : 'brass', 0); }); },
    shard: (g, p, d, l, r, c, hot) => { d = unit(d); base(g, p, d, r); const one = (e, k, q, m) => aim(g, p, e, h => h.cyl(-.5, l * k * .62, r * q * .82, r * q, m, { n: 5, turn: k }).cyl(l * k * .62, l * k, r * q, .06, hot ? 'lamp' : 'steel', { n: 5, turn: k })); one(add(d, c, .15), 1, 1, 'canvas'); one(add(d, [.34, -.12, .3]), .58, .62, 'steel'); one(add(d, [-.3, .1, -.34]), .5, .56, 'canvas'); },
    sickle: (g, p, d, l, r, c, hot) => { d = unit(d); base(g, p, d, r * .9); const at = (k, b) => add(add(p, d, l * k), c, l * b); tube(g, [p, at(.3, -.05), at(.58, 0), at(.8, .16), at(.92, .4), at(.9, .6)], [r, r * .8, r * .66, r * .5, r * .3, .06], ['paint', 'paint', hot ? 'lamp' : 'paint', 'canvas', 'canvas'], 6); aim(g, at(.3, -.05), sub(at(.58, 0), at(.3, -.05)), h => h.cyl(-.5, .5, r * .95, r * .9, 'brass', { n: 6 })); },
  };
  /** Barreau de combustible : verre allume entre deux bagues, sur une griffe sombre. */
  const rod = (g, a, b, r) => aim(g, a, sub(b, a), (h, l) => { h.cyl(0, l, r, r, 'lamp', { n: 8 }); for (const z of [-.4, l * .5 - .5, l - .8]) h.cyl(z, z + 1.2, r * 1.45, r * 1.45, 'dark', { n: 8 }); h.cyl(-.9, -.4, r * 1.1, r * 1.1, 'brass', { n: 8 }).cyl(l + .4, l + .9, r * 1.1, r * 1.1, 'brass', { n: 8 }); });
  /** Aileron en losange, plan vertical : pts [z, y] autour de p, une arete allumee. */
  const fin = (g, [x, y, z], len, h, lean = .5) => { g.prism([[z - 1, y - h * .5], [z - .6, y + h * .5], [z + len, y + h * (.5 + lean)], [z + len * .5, y - h * .3]], 'x', x - .6, x + .6, 'steel', { b: .25 }); g.prism([[z + len * .2, y + h * .5], [z + len, y + h * (.5 + lean)], [z + len * 1.12, y + h * (.62 + lean)], [z + len * .2, y + h * .78]], 'x', x - .4, x + .4, 'lamp', { b: .1 }); };

  /** Lames superposees autour d'un membre, chacune debordant la suivante : n etages de y1 (haut) a y0. */
  const lames = (g, s, X, y0, y1, out, deep, a0, a1, n, grow = .5) => { const h = (y1 - y0) / n; for (let i = 0; i < n; i++) { const t = y1 - i * h, k = (n - 1 - i) * .25 + .5; arc(g, s, [X, 0], [[t - h * 1.05, out + k + grow + .9, deep + k + grow + .9], [t - h * .5, out + k + grow * .7, deep + k + grow * .7], [t + h * .12, out + k - .2, deep + k - .2]], a0 + i * 3, a1 - i * 3, i % 2 ? 'paintd' : 'paint', { n: 6, t: 1.1, p: 3, rim: i === n - 1 ? 'brass' : 'dark' }); } };
  /** Ecu d'ivoire en relief, pose a l'angle a d'une ellipse ; fente allumee si hot. */
  const ecu = (g, s, X, y, rx, rz, a, w, h, hot) => { const c = a * Math.PI / 180; g.at([X + s * Math.sin(c) * rx, y, -Math.cos(c) * rz], [0, -s * a, 0], f => { f.prism([[-w, h * .3], [0, h * .62], [w, h * .3], [w * .8, -h * .3], [0, -h * .7], [-w * .8, -h * .3]], 'z', -1.3, .8, 'dark', { b: .3 }); f.prism([[-w * .72, h * .24], [0, h * .5], [w * .72, h * .24], [w * .56, -h * .26], [0, -h * .56], [-w * .56, -h * .26]], 'z', -2, -1.1, 'canvas', { b: .35 }); if (hot) f.prism([[-.45, h * .22], [.45, h * .22], [.45, -h * .2], [0, -h * .4], [-.45, -h * .2]], 'z', -2.3, -1.9, 'lamp', { b: 0 }); }); };

  // motif, epaisseur des piquants, courbure, front [x, y de tir, direction, longueur], echine [y bas, y haut]
  const ROBOT = {
    aurochs: { kind: 'horn', r: 2.2, k: 1, spine: [62, 90], crown: [[7.4, 90, [1, .12, -.3], 15, [-.1, .7, -.7]], [4, 92, [.5, 1, .1], 9, [.1, .1, -.5]]] },
    strix: { kind: 'blade', r: 1.9, k: .92, spine: [60, 78], crown: [[3.6, 93, [.42, 1, .35], 12, [0, .2, .8]], [6, 88, [.9, .8, .5], 10, [0, .4, .8]]] },
    arctos: { kind: 'shard', r: 2.1, k: .95, spine: [56, 76], crown: [[2.4, 91, [.22, 1, .2], 9, [0, 0, .3]], [6.6, 84, [1, .5, .35], 8, [0, .5, .2]]] },
    empusa: { kind: 'sickle', r: 1.7, k: .95, spine: [66, 84], crown: [[3.4, 95, [.5, 1, .3], 13, [0, .2, -1]], [7, 90, [1, .6, .5], 10, [0, .4, -.9]]] },
  };

  return (g, id) => {
    const R = ROBOT[id], hit = caster(g), B = g.bones, spike = (p, d, l, r, c, hot) => SPIKE[R.kind](g, p, d, l * R.k, r * R.r / 2, c, hot);
    for (let t = 1; t <= 5; t++) {
      const on = b => g.on(`mk${t}_${b}`, B[b].at), hot = t >= 3;
      g.two(s => { const k = s > 0 ? 'r' : 'l', m = d => [s * d[0], d[1], d[2]];
        // ---- epaule : spaliere a levre evasee, un etage de plus a partir du radium, puis les piquants
        { const b = ['arm_' + k], [, y0] = B[b[0]].at, X = B['fore_' + k].at[0], top = hit(b, [X, 130, 0], [0, -1, 0])[1], out = s * (hit(b, [s * 90, y0, 0], [-s, 0, 0])[0] - X), deep = -hit(b, [X, y0, -60], [0, 0, 1])[2], big = 1 + t * .5; on(b[0]);
          const shell = (y, grow, h, a0, a1, mat) => arc(g, s, [X, 0], [[y - h, out + grow + 2.2, deep + grow + 1.4], [y - h * .45, out + grow + .6, deep + grow + .2], [y, out * .72 + grow * .4, deep * .74 + grow * .4]], a0, a1, mat, { n: 8, t: 1.3, p: 3, rim: 'brass' });
          if (t >= 3) shell(top - 4.2, .7, 7, 24, 156, 'paintd'); shell(top + 1.2, .9, 7.5, 12, 168, 'paint'); if (t >= 5) shell(top + 3.6, -.6, 5, 28, 152, 'paintd'); ecu(g, s, X, top - 3.6, out + 2.3, deep + 1.6, 90, 2.6 + t * .25, 7 + t * .6, t >= 3); if (t >= 4) for (const a of [48, 132]) ecu(g, s, X, top - 3.4, out + 1.9, deep + 1.5, a, 2, 6, 1);
          for (const a of [26, 66, 114, 154]) { const c = a * Math.PI / 180; g.at([X + s * Math.sin(c) * (out + 1.4), top - 2.4, -Math.cos(c) * (deep + .8)], [0, -s * a, 0], f => f.cyl(-.9, .5, .8, .8, 'steel', { n: 6 })); }
          const edge = (x, z) => { for (const q of [1, .75, .5, .25, 0]) try { return hit(b, [X + s * x * (q + 1) / 2, 130, z * q], [0, -1, 0]); } catch (e) { if (!q) throw e; } }; // epaule etroite : on se rapproche du centre
          if (t === 1) spike(edge(out * .5, 0), m([.55, 1, 0]), 6, 1.7, m([.1, .3, 0]), 0);
          if (t === 2) for (const z of [-5, 0, 5]) spike(edge(out * .5, z), m([.6, 1, z * .05]), 7.5, 1.5, m([.1, .4, 0]), 0);
          if (t === 3) { for (const z of [-5.5, 5.5]) spike(edge(out * .42, z), m([.5, 1, z * .07]), 9, 1.6, m([.1, .4, 0]), 1); fin(g, [X + s * (out + 2), top - 3, 1], 11, 7, .6); }
          if (t === 4) { spike(edge(out * .46, 0), m([1, .8, 0]), 17, 2.4, m([-.15, 1, -.1]), 1); for (const z of [-6, 6]) spike(edge(out * .36, z), m([.45, 1, z * .09]), 8, 1.5, m([.1, .4, 0]), 0); }
          if (t === 5) { spike(edge(out * .46, -2), m([1, .85, -.25]), 23, 2.9, m([-.25, 1, -.35]), 1); spike(edge(out * .4, 5), m([.8, 1, .6]), 15, 2.2, m([-.1, .9, .2]), 1); for (const a of [55, 90, 125]) { const c = a * Math.PI / 180; spike([X + s * Math.sin(c) * (out + 1.6), top - 7.6, -Math.cos(c) * (deep + 1)], [s * Math.sin(c), -.1, -Math.cos(c)], 6.5, 1.4, [0, .3, 0], 0); } } }
        // ---- avant-bras : brassard, barreaux, puis lames de coude vers l'arriere
        { const b = ['fore_' + k], [X, y1] = B[b[0]].at, y0 = B['hand_' + k].at[1], y = y1 - (y1 - y0) * .42, out = s * (hit(b, [s * 90, y, 0], [-s, 0, 0])[0] - X), deep = -hit(b, [X, y, -60], [0, 0, 1])[2], back = h => hit(b, [X, h, 60], [0, 0, -1]); on(b[0]);
          lames(g, s, X, y - 5, y + 5.4, out, deep, -50, 62, 3); if (t === 1) ecu(g, s, X, y, out + 1.6, deep + 1.5, 0, 2, 6.5, 0);
          if (t >= 2) for (const x of t >= 4 ? [-2.6, 0, 2.6] : [-1.7, 1.7]) rod(g, [X + x, y - 3.4, -deep - 2.3], [X + x, y + 3.6, -deep - 2.3], .75);
          if (t === 3) fin(g, [X, y + 1, back(y)[2]], 9, 6, .7);
          if (t >= 4) spike(back(y + 3), m([.25, .55, 1]), t === 5 ? 16 : 12, 1.9, [0, 1, .1], 1);
          if (t === 5) for (const q of [-1, -5]) spike(back(y + q), m([.2, .25, 1]), 9 + q * .4, 1.5, [0, .8, 0], 0); }
        // ---- cuisse : tassette ; genou : rotule a piquant ; tibia : ailerons ou lames laterales
        { const b = ['leg_' + k], [X, y1] = B[b[0]].at, y = y1 - 5, out = s * (hit(b, [s * 90, y, 0], [-s, 0, 0])[0] - X), deep = -hit(b, [X, y, -60], [0, 0, 1])[2]; on(b[0]);
          if (t >= 2) { lames(g, s, X, y - [0, 0, 5, 6, 9, 11][t], y + 3, out, deep, 24, 126, t >= 4 ? 4 : 3, 1); if (t >= 3) ecu(g, s, X, y - 1, out + 2.4, deep + 2, 90, 2.2, 7, 1); }
          if (t === 5) spike([X + s * (out + 1.2), y - 1, 0], m([1, .35, 0]), 9, 1.6, [0, .8, 0], 0); }
        { const b = ['shin_' + k, 'leg_' + k], [X, yk] = B[b[0]].at, p = hit(b, [X, yk - 1, -60], [0, 0, 1]), low = [0, 0, Math.min(...[-1.9, 0, 1.9].flatMap(x => [7.6, 10, 13].map(h => { try { return hit([b[0]], [X + x, yk - h, -60], [0, 0, 1])[2]; } catch (e) { return 99; } })))], side = h => hit([b[0]], [s * 90, h, 1], [-s, 0, 0]); on(b[0]);
          const w = 3.4 + t * .25, z = p[2]; g.prism([[X - w, yk + 3], [X + w, yk + 3], [X + w * 1.1, yk - 1], [X + w * .5, yk - 6], [X - w * .5, yk - 6], [X - w * 1.1, yk - 1]], 'z', z - 1.8, z + 1.2, 'paintd', { b: .6 }); g.prism([[X - w * .62, yk + 1.8], [X + w * .62, yk + 1.8], [X + w * .66, yk - 1], [X, yk - 4.6], [X - w * .66, yk - 1]], 'z', z - 2.5, z - 1.4, 'brass', { b: .3 });
          spike([X, yk - .4, z - 2], [0, t >= 4 ? .45 : .15, -1], [0, 4, 5, 6.5, 10, 13][t], 1.3 + t * .12, [0, 1, 0], t >= 3);
          if (t === 2 || t === 3) g.two(q => rod(g, [X + q * 2, yk - 13, low[2] - .9], [X + q * 2, yk - 7.6, low[2] - .9], .7));
          if (t >= 4) { g.prism([[X - 2.6, yk - 6.6], [X + 2.6, yk - 6.6], [X + 3, yk - 11], [X, yk - 16], [X - 3, yk - 11]], 'z', low[2] - 1.6, low[2] + 1, 'paint', { b: .5 }); g.prism([[X - .7, yk - 8], [X + .7, yk - 8], [X + .7, yk - 11.5], [X, yk - 13.6], [X - .7, yk - 11.5]], 'z', low[2] - 2, low[2] - 1.4, 'lamp', { b: 0 }); }
          if (t >= 3) { const q = side(yk - 9); if (t === 3) fin(g, [q[0] + s * .6, q[1], 1], 8, 6, .5); else for (const h of t === 5 ? [-6, -12] : [-8]) spike(side(yk + h), m([.55, .4, .8]), t === 5 ? 9 : 8, 1.5, [0, .9, 0], t === 5); } }
        // ---- tete : le motif du robot, en couronne
        { const b = ['head']; on(b[0]); const C = R.crown, put = (i, l, r, h) => { const [x, y, d, len, c] = C[i], p = hit(b, add([s * x, y, 0], m(d), 40), m(d).map(v => -v)); spike(p, m(d), len * l, r, m(c), h); };
          if (t === 2) put(1, .6, 1.1, 0); if (t === 3) put(0, .65, 1.3, 1); if (t === 4) { put(0, .95, 1.6, 1); } if (t === 5) { put(0, 1.3, 1.9, 1); put(1, 1.1, 1.5, 1); } }
        // ---- dos : barreaux de part et d'autre de l'echine ; col releve autour du cou
        { const b = ['torso', 'pelvis']; on('torso'); const [a, z] = R.spine;
          if (t >= 2 && t !== 3) for (const x of t >= 4 ? [4.2, 6.4] : [4.2]) { const lo = hit(b, [s * x, a + 2, 70], [0, 0, -1]), hi = hit(b, [s * x, a + (z - a) * .55, 70], [0, 0, -1]), q = Math.max(lo[2], hi[2]) + .9; rod(g, [s * x, lo[1], q], [s * x, hi[1], q], .95); }
          if (t === 3) for (const h of [.25, .6]) { const p = hit(b, [s * 5, a + (z - a) * h, 70], [0, 0, -1]); fin(g, [s * 5, p[1], p[2]], 9, 6.5, .8); } }
      });
      // ---- echine : une rangee de piquants qui grandit ; sternum
      on('torso'); if (t >= 2) g.two(s => { const y = B.head.at[1] - 11, x = B['arm_r'].at[0] * .58, p = hit(['torso'], [s * x, y, -60], [0, 0, 1]), q = hit(['torso'], [s * x, y - 5, -60], [0, 0, 1]), z = Math.min(p[2], q[2]); // pectoraux : deux ecailles en pointe, puis deux piquants dresses
        for (const [dy, e, m] of [[-3.4, 0, 'paintd'], [0, .9, 'paint']]) { g.prism([[s * (x - 3.4), y + dy + 2.6], [s * (x + 3.6), y + dy + 3.4], [s * (x + 3.2), y + dy - 1.6], [s * (x - .4), y + dy - 4.6], [s * (x - 3.2), y + dy - 1.4]], 'z', z - .9 - e, z + 1.6, m, { b: .5 }); } g.prism([[s * (x - 2.4), y + 1.7], [s * (x + 2.6), y + 2.3], [s * (x + 2.4), y + 1.3], [s * (x - 2.3), y + .7]], 'z', z - 2.3, z - 1.6, t >= 3 ? 'lamp' : 'brass', { b: 0 });
        if (t >= 4) spike([s * (x + .4), y - 1.2, z - 1.8], [s * .35, .5, -1], t === 5 ? 9 : 6, 1.4, [0, 1, 0], t === 5); });
      const n = [0, 0, 3, 3, 4, 5][t], [a, z] = R.spine; for (let i = 0; i < n; i++) { const y = a + (z - a) * (i + .5) / n, p = hit(['torso', 'pelvis'], [0, y, 70], [0, 0, -1]); spike(p, [0, .55, 1], [0, 0, 5, 6, 9, 13][t] * (.75 + .5 * i / n), 1 + t * .16, [0, .9, 0], t >= 4); }
    }
    return g;
  };
};
