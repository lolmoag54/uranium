// Gestes des armes en premiere personne : tir, rechargement, reserve vide, inspection et sortie de l'arme. Une suite par arme, calee sur SA geometrie (chargeur, levier, pompe).
// Appele par armes.js, qui ecrit le resultat dans gun_meshes/<arme>.json. Reglage et controle hors du jeu : vue_main.js.
// Repere des gestes : celui des pieces (x droite, y haut, z vers le tireur), degres. rx > 0 : bouche vers le haut ; ry > 0 : bouche vers la gauche ; rz < 0 : le dessous de l'arme se tourne vers la gauche.
// Cle ecrite : [temps, x, y, z, lissage] ; lissage 0 droit, 1 courbe (Catmull-Rom), 2 depart et arrivee doux.
const { org } = require('./armes_pieces.js');
const D = Math.PI / 180, r3 = v => Math.round(v * 1000) / 1000, add = (a, b) => a.map((v, i) => v + b[i]), sub = (a, b) => a.map((v, i) => v - b[i]), lerp = (a, b, t) => a + (b - a) * t, clamp = (v, a, b) => Math.min(b, Math.max(a, v));
/** Rz * Ry * Rx, l'ordre des os du jeu. */
const turn = ([rx, ry, rz], [x, y, z]) => { let a = Math.cos(rx * D), b = Math.sin(rx * D);[y, z] = [y * a - z * b, y * b + z * a]; a = Math.cos(ry * D); b = Math.sin(ry * D);[x, z] = [x * a + z * b, -x * b + z * a]; a = Math.cos(rz * D); b = Math.sin(rz * D); return [x * a - y * b, x * b + y * a, z]; };
/** Le bout du poing est a cette distance de l'os (voir submitArm dans Glock17ItemRenderer). */
const FIST = { right: 3, left: 2.7 };

/** Reperes pris sur le maillage. m : { objet: faces } en repere d'os ; bones : os. */
function probe(m, bones) {
  const pts = n => [n, 'glow_' + n].flatMap(k => (m[k] || []).flatMap(q => q.v.map(p => add(p.slice(0, 3), org(bones, n))))), box = l => l.length ? [0, 1, 2].map(i => [Math.min(...l.map(p => p[i])), Math.max(...l.map(p => p[i]))]) : null;
  const frame = pts('frame'), slide = pts('slide'), mag = pts('magazine'), hull = [...frame, ...slide, ...pts('barrel')], under = (z, d = 1.5) => { const l = hull.filter(p => Math.abs(p[2] - z) < d && Math.abs(p[0]) < 2.6); return l.length ? Math.min(...l.map(p => p[1])) : null; };
  return { frame, slide, mag, box, under, fb: box(frame), sb: box(slide), mb: box(mag) };
}

/**
 * o : { id, side (arme de poing), type (reload.type), ticks, empty, load (ticks), cooldown (ticks), recoil (degres), magazine, action (« auto », « bolt », « pump », « lever », « none »), lock (course de la culasse bloquee), cls, clip (chargeur creux, ou null) }
 * Renvoie { bones, animations, events, lock }. events : bruits des inspections [t, 0 chargeur sorti, 1 remis, 2 culasse tiree, 3 relachee, 4 cliquetis].
 */
function gestes(o, m, bones0) {
  const bones = structuredClone(bones0), P = probe(m, bones), F = bones.frame, S = .05, side = o.side, tube = o.cls === 'tube';
  // ---------------------------------------------------------------- pose de repos des mains : [bout du poing, [rx, ry]]
  const rest = {}, oldR = bones.arm_right, rR = side ? [21, 11, 0] : [22, 15, 0];
  rest.right = [add([-(oldR[0] - F[0]), F[1] - oldR[1], oldR[2] - F[2]], turn([-oldR[3] / D, -oldR[4] / D, 0], [0, 0, -FIST.right])), rR];
  if (side) rest.right[0] = add(rest.right[0], [.3, 1.7, .6]);
  const magAhead = P.mb && P.mb[2][0] < -4 && P.mb[1][0] < -1, front = P.fb[2][0];
  if (side) rest.left = [[-1.1, rest.right[0][1] - 1.3, rest.right[0][2] - .5], [21, -22, 0]];
  else {
    let z = clamp(front + 6, -25, -10); if (magAhead && o.type !== 'shells') z = Math.min(z, P.mb[2][0] - 2.5); if (o.action === 'pump' && P.sb) z = lerp(P.sb[2][0], P.sb[2][1], .35); z = Math.max(z, -30); if (o.type === 'break') z = -15; if (tube) z = -13;
    rest.left = [[-.5, (P.under(z) ?? -.5) + 1.2, z - 1.2], [22, -11, 0]];
  }
  const boneAt = (h, [tip, r]) => sub(tip, turn(r, [0, 0, -FIST[h]]));
  for (const h of ['right', 'left']) { const p = boneAt(h, rest[h]), r = rest[h][1]; bones['arm_' + h] = [F[0] - p[0], F[1] - p[1], F[2] + p[2], -r[0] * D, -r[1] * D, 0].map(r3); }

  // ---------------------------------------------------------------- ecriture d'une animation
  const anim = length => {
    const tr = {}, put = (bone, ch, t, v, e) => { ((tr[bone] ??= {})[ch] ??= []).push([r3(t), ...v.map(r3), e]); }, A = {
      /** l'arme entiere : [t, x, y, z, rx, ry, rz, lissage] */
      gun: (...k) => { for (const [t, x, y, z, a, b, c, e = 2] of k) { put('glock17', 'position', t, [-x, y, z], e); put('glock17', 'rotation', t, [-a, -b, c], e); } return A; },
      part: (bone, ...k) => { for (const [t, x, y, z, a = 0, b = 0, c = 0, e = 0] of k) { put(bone, 'position', t, [-x, y, z], e); put(bone, 'rotation', t, [-a, -b, c], e); } return A; },
      /** une main : [t, bout du poing, [rx, ry], lissage] ; sans point : pose de repos */
      hand: (h, ...k) => { const z = boneAt(h, rest[h]); for (const [t, tip, r, e = 2] of k) { const R = tip ? r || rest[h][1] : rest[h][1], p = tip ? boneAt(h, [tip, R]) : z, d = sub(p, z); put('arm_' + h, 'position', t, [-d[0], d[1], d[2]], e); put('arm_' + h, 'rotation', t, [-(R[0] - rest[h][1][0]), -(R[1] - rest[h][1][1]), 0], e); } return A; },
      done: () => { for (const c of Object.values(tr)) for (const [k, l] of Object.entries(c)) { l.sort((a, b) => a[0] - b[0]); if (l.every(q => !q[1] && !q[2] && !q[3])) delete c[k]; } for (const k of Object.keys(tr)) if (!Object.keys(tr[k]).length) delete tr[k]; return { length: r3(length), bones: tr }; },
    }; return A;
  };
  const M0 = org(bones, 'magazine'), mb = P.mb || [[-1, 1], [M0[1] - 6, M0[1]], [M0[2] - 2, M0[2] + 2]], magC = mb.map(([a, b]) => (a + b) / 2);
  /** Prise du chargeur : le poing l'entoure au tiers du bas. */
  const long = mb[1][1] - mb[1][0], wide = mb[2][1] - mb[2][0], top = magC[1] > 3.5 && o.type === 'magazine', flank = mb[0][0] < -6, G = top ? [-1.2, mb[1][1] + .6, lerp(mb[2][0], mb[2][1], .55)] : [mb[0][0] < -2.6 && mb[0][1] < 1.4 ? mb[0][0] + 1.4 : Math.min(1.6, mb[0][1] + .6), side ? mb[1][0] + 1.2 : lerp(mb[1][0], mb[1][1], .26), magC[2] - (side ? .4 : 1.4)], GR = top ? [44, -24, 0] : flank ? [46, -20, 0] : side ? [44, -30, 0] : [36, -34, 0];
  /** Le chargeur montre au joueur : toujours au meme endroit de l'ecran, ou que soit son puits (crosse, poignee, dessus, cote). */
  const seen = flank ? [-5, -2.5, 0] : side ? (top ? [-5, -5, -1] : [-6.4, 2.2, -2.4]) : sub(top ? [-8, -2.5, -8] : o.cls === 'heavy' ? [-8, -6, -9] : [-8.4, -5, -8.9], M0), gone = flank ? [-14, -15, 6] : side ? [-9, -21, 7] : sub([-9, -23, -3], M0), spin = flank ? [0, 16, 0] : top ? [30, 20, 0] : o.cls === 'heavy' ? [0, 8, -8] : [10, 26, -14];
  /** main gauche et chargeur ensemble : [t, deplacement, rotation du chargeur, lissage] */
  const carry = (A, ...k) => { for (const [t, d, r = [0, 0, 0], e = 2, hr = GR] of k) { A.part('magazine', [t, ...d, ...r, e]); A.hand('left', [t, add(add(M0, turn(r, sub(G, M0))), d), hr, e]); } return A; };
  const anims = {}, L = o.load * S, T = o.ticks * S, E = o.empty * S;

  // ---------------------------------------------------------------- levier d'armement
  const sp = P.slide, out = sp.filter(p => p[0] > 1.7), outL = sp.filter(p => p[0] < -1.7), mean = l => [0, 1, 2].map(i => l.reduce((s, p) => s + p[i], 0) / l.length), topS = P.sb && P.sb[1][1] > 5.2 && P.sb[2][1] > 3;
  /* la culasse mobile tourne autour de son axe : os releve dans armes.js */ let H = null, hand = 'right', HR = [30, 27, 0], travel = 6; if (o.action === 'bolt' && out.length) { const far = Math.max(...out.map(p => p[0])), k = mean(out.filter(p => p[0] > far - 1.6)); H = [k[0] + .2, k[1], k[2] - 1.2]; HR = [30, 22, 0]; }
  else if (side) H = null; else if (out.length) { const k = mean(out); H = [Math.max(...out.map(p => p[0])) - .2, k[1] + .4, k[2] - 1.6]; } else if (outL.length) { const k = mean(outL); hand = 'left'; H = [Math.min(...outL.map(p => p[0])) + 1, k[1] + .3, k[2] - 1.4]; HR = [28, -26, 0]; }
  else if (topS) { H = [.8, P.sb[1][1] - .2, P.sb[2][1] - 1.4]; HR = [24, 26, 0]; travel = 5; } else H = null;
  if (H && hand === 'left' && H[2] < -24) travel = 5;
  const HB = H ? add(H, turn(HR, [0, 0, 3])) : null; void HB;

  // ================================================================ TIR
  { const k = o.recoil, kz = clamp(.7 + .32 * k, .7, 4.2), kr = clamp(.5 + .75 * k, .7, side ? 13 : 8.5), len = o.action === 'auto' || o.action === 'none' ? clamp(.2 + .05 * k, .22, .5) : 1; let A;
    if (o.action === 'bolt') { // le coup part, puis la main droite quitte la poignee et manoeuvre la culasse
      const c = Math.min(1.55, o.cooldown * S), q = t => lerp(.36, c - .04, t); A = anim(c); travel = 7;
      A.gun([0, 0, 0, 0, 0, 0, 0], [.045, 0, .4, kz, kr, 0, 0, 1], [.2, 0, .1, kz * .3, kr * .3, 0, 0, 1], [q(.02), 0, 0, 0, 0, 0, 0], [q(.24), -1.2, .3, 1, 3, 3, 12], [q(.5), -1.4, .1, 2.2, 5, 4, 15], [q(.74), -1.1, .2, .6, 1.5, 3, 11], [q(1), 0, 0, 0, 0, 0, 0]);
      A.part('slide', [0, 0, 0, 0], [q(.24), 0, 0, 0], [q(.33), 0, 0, 0, 0, 0, o.turn ? 52 : 0], [q(.33) + .001, 0, 0, 0, 0, 0, o.turn ? 52 : 0], [q(.5), 0, 0, travel, 0, 0, o.turn ? 52 : 0], [q(.54), 0, 0, travel, 0, 0, o.turn ? 52 : 0], [q(.7), 0, 0, 0, 0, 0, o.turn ? 52 : 0], [q(.78), 0, 0, 0]);
      if (H) { const up = o.turn ? [H[0] - 1, H[1] + 2.6, H[2]] : H, b = add(up, [0, 0, travel]); A.hand('right', [0], [q(.05)], [q(.22), H, HR], [q(.24), H, HR, 0], [q(.33), up, HR, 0], [q(.5), b, HR, 0], [q(.54), b, HR, 0], [q(.7), up, HR, 0], [q(.78), H, HR, 0], [q(.97)]); }
    } else if (o.action === 'pump' || o.action === 'lever') {
      const c = Math.min(.8, Math.max(.5, o.cooldown * S + .05)), q = t => t * c / .8, s = o.cooldown >= 20 ? 1.25 : 1, X = t => Math.min(q(t) * s, o.cooldown * S + .1); A = anim(Math.max(c, X(.8)));
      A.gun([0, 0, 0, 0, 0, 0, 0], [.045, 0, .5, kz, kr, 0, 0, 1], [q(.2), 0, .1, kz * .3, kr * .35, 0, 0, 1], [X(.32), 0, 0, 0, 0, 0, 0], [X(.46), -.3, -.5, 1.8, -2.5, 1, o.action === 'lever' ? 9 : -7], [X(.6), -.2, .3, -.6, 2.4, 0, o.action === 'lever' ? 5 : -4], [X(.8), 0, 0, 0, 0, 0, 0]);
      if (o.action === 'lever') { A.part('slide', [0, 0, 0, 0], [X(.34), 0, 0, 0], [X(.45), 0, 0, 0, 56], [X(.5), 0, 0, 0, 56], [X(.61), 0, 0, 0]); A.hand('right', [0], [X(.34), null, null, 0], [X(.45), add(rest.right[0], [0, -4.5, -5]), [2, 17, 0], 0], [X(.5), add(rest.right[0], [0, -4.5, -5]), [2, 17, 0], 0], [X(.61), null, null, 0]); }
      else { const c2 = o.stroke || 7.5; A.part('slide', [0, 0, 0, 0], [X(.34), 0, 0, 0], [X(.45), 0, 0, c2], [X(.5), 0, 0, c2], [X(.61), 0, 0, 0]); A.hand('left', [0], [X(.34), null, null, 0], [X(.45), add(rest.left[0], [0, 0, c2]), null, 0], [X(.5), add(rest.left[0], [0, 0, c2]), null, 0], [X(.61), null, null, 0]); }
    } else {
      A = anim(len); const fl = o.type === 'revolver' ? .45 : len; if (fl > len) A = anim(fl);
      A.gun([0, 0, 0, 0, 0, 0, 0], [.035, 0, side ? .35 : .12, kz, kr, 0, 0, 1], [Math.min(.12, len * .5), 0, .05, kz * .32, kr * .42, 0, 0, 1], [len * .78, 0, 0, -.12, -kr * .07, 0, 0, 1], [len, 0, 0, 0, 0, 0, 0, 1]);
      if (o.type === 'revolver') { A.part('magazine', [0, 0, 0, 0], [.05, 0, 0, 0], [.2, 0, 0, 0, 0, 0, 360 / Math.max(5, Math.min(8, o.magazine))]); A.part('slide', [0, 0, 0, 0, 0], [.02, 0, 0, 0, 16], [.06, 0, 0, 0, 16], [.3, 0, 0, 0, 0]); }
      else if (o.stroke && o.type !== 'break') A.part('slide', [0, 0, 0, 0], [.035, 0, 0, o.stroke], [.055, 0, 0, o.stroke], [Math.min(.1, o.cooldown * S), 0, 0, 0]);
    }
    A.part('trigger', [0, 0, 0, 0, -14], [.1, 0, 0, 0, -14], [.18, 0, 0, 0, 0]); anims.fire = A.done(); }

  // ================================================================ RECHARGEMENT
  /** Arme levee devant soi, dessous tourne vers la main gauche. */
  const up = top ? [side ? -1.4 : -2.4, side ? 1 : -1.6, -2, side ? 9 : 5, 5, side ? 4 : 2] : flank ? [-1.6, .8, -2, 9, 4, -5] : side ? [-1.6, 3.2, -1, 24, 9, -20] : tube ? [-1, 1.4, 1, 7, 5, -9] : o.cls === 'heavy' ? [-1.8, 2.2, 1, 13, 7, -16] : [-2.6, 3.2, 1.5, 21, 9, -25], U = (dx = 0, dy = 0, dz = 0, a = 0, b = 0, c = 0) => up.map((v, i) => v + [dx, dy, dz, a, b, c][i]);
  /** La main droite va chercher le levier, tire, lache. t0 : depart ; a, b : debut et fin de la traction. */
  const rack = (A, t0, a, b, end) => { const w = hand, tilt = w === 'left' ? [-1.2, 1.4, .5, 10, 4, -16] : topS ? [-1, 1.2, 0, 7, 3, 6] : [-2.4, 1.8, 0, 9, 13, 24], x = travel; A.gun([a - .06, ...tilt], [b, ...add(tilt, [0, -.3, 1.6, 2.5, 0, 2])], [b + .05, ...add(tilt, [0, .3, -.9, -2, 0, -1])], [b + .16, ...tilt], [end, 0, 0, 0, 0, 0, 0]);
    const s0 = o.lock ? o.lock : 0; A.part('slide', [0, 0, 0, s0], [a, 0, 0, s0], [b, 0, 0, x], [b + .03, 0, 0, x], [b + .07, 0, 0, 0]); const back = add(H, [0, 0, x]); A.hand(w, [t0], [lerp(t0, a, .55), add(H, w === 'left' ? [-3, -3, 5] : [5, -4, 7]), HR], [a - .05, H, HR], [a, H, HR, 0], [b, back, HR, 0], [b + .1, add(back, w === 'left' ? [-1, .4, 2.4] : [1.6, .6, 2.4]), HR], [Math.min(end, b + .42)]); };

  if (o.type === 'magazine' || o.type === 'bolt') {
    const k = L / 1.65, q = t => t * k, drop = flank ? [-3.5, 0, 0] : top ? [0, 3.4, 0] : side ? [0, -4.5, .9] : [0, -2.2, .4], rock = flank ? [0, 0, 0] : top ? [-10, 0, 0] : side ? [0, 0, 0] : [o.cls === 'heavy' ? 0 : 12, 0, 0];
    // le chargeur neuf passe devant les yeux, a gauche de l'arme, comme dans les vraies manipulations
    const away = gone, show = seen, sr = spin;
    const body = (len, empty) => { const A = anim(len), e2 = empty && len - q(1.72) > .5 && !(side && !H), lock = o.lock || 0;
      A.gun([0, 0, 0, 0, 0, 0, 0], [q(.3), ...U(.4, -.5, 0, -3, 0, 4)], [q(.5), ...U()], [q(.58), ...U(.2, -.6, 0, -4, 0, -2)], [q(.85), ...U(-.4, .3, 0, 2, 2, 3)], [q(1.25), ...U(-.2, .5, 0, 3, 1, 1)], [q(1.52), ...U()], [q(1.62), ...U(0, .2, 0, 1)], [q(1.665), ...U(0, 1.4, -.2, 5, 0, 2)], [q(1.8), ...U(.3, .1, 0, -1)]);
      A.hand('left', [0], [q(.24), add(G, side ? [-3, -4, 2] : [-3.5, -3, 3]), GR]);
      carry(A, [q(.42), [0, 0, 0]], [q(.5), [0, 0, 0], [0, 0, 0], 0], [q(.62), drop, rock, 0], [q(.86), away, [rock[0] * 2, 0, 0]], [q(.95), away, sr, 0], [q(1.14), show, sr], [q(1.26), add(show, [.4, .4, 0]), [sr[0], sr[1] * .6, sr[2] * .7]], [q(1.47), drop, rock.map(v => v * .6)], [q(1.55), drop.map(v => v * .7), rock.map(v => v * .5)], [q(1.62), [0, 0, 0], [0, 0, 0], 0], [q(1.72), [0, 0, 0], [0, 0, 0], 0]);
      const cl = q(1.72); if (e2 && H && hand === 'left') { rack(A, cl + .02, len * .75, len * .81, len); }
      else { A.hand('left', [Math.min(len - .04, cl + (empty ? .4 : .42))]); if (e2 && H) { A.hand('right', [0], [q(1.85)]); rack(A, q(1.85), Math.max(len * .75, q(1.85) + .3), len * .81, len); } else if (empty && lock) { // pistolet : le pouce libere la culasse
            const s = Math.min(len - .16, side && len > 2 ? 1.86 : q(1.92)); A.part('slide', [0, 0, 0, lock], [s, 0, 0, lock], [s + .04, 0, 0, 0]); A.gun([s - .03, -.5, 1, 0, 9, 3, -5], [s + .05, -.4, .7, -.9, 5, 3, -4], [len, 0, 0, 0, 0, 0, 0]); } else A.gun([len, 0, 0, 0, 0, 0, 0]); }
      return A.done(); };
    anims.reload = body(T, false); anims.reload_empty = body(E, true);
    // mitrailleuse a bande : le couvercle se leve avant d'enlever la boite, et retombe apres
    if (bones.cover) for (const n of ['reload', 'reload_empty']) { const a = anims[n], c = anim(a.length).part('cover', [0, 0, 0, 0], [q(.22), 0, 0, 0], [q(.42), 0, 0, 0, -96, 0, 0, 2], [q(.5), 0, 0, 0, -90, 0, 0, 2], [q(1.68), 0, 0, 0, -90, 0, 0, 2], [q(1.86), 0, 0, 0, 0, 0, 0, 0]).done(); a.bones.cover = c.bones.cover; }
  }
  if (o.type === 'revolver') { // barillet ouvert a gauche, douilles ejectees bouche en l'air, balles neuves bouche en bas, coup de poignet
    const q = t => t * T / 2.2, cy = [-3.6, 1.2, 0], z = 0, C = [-4.6, -.6, M0[2] + 3], CR = [62, -20, 0]; void z;
    const A = anim(T); A.gun([0, 0, 0, 0, 0, 0, 0], [q(.28), -1.4, 2.4, -1, 12, 8, -10], [q(.5), -1.6, 3, -1, 20, 10, -18], [q(.72), -1.4, 4.2, .4, 58, 6, -14], [q(.82), -1.4, 3.4, .4, 50, 6, -14], [q(1.05), -1.8, 3.2, -1, -4, 14, -18], [q(1.7), -1.8, 3.2, -1, -6, 14, -16], [q(1.86), -1.2, 2.6, -.6, 12, 6, 14], [q(1.98), -.6, 1.6, 0, 8, 2, 4], [T, 0, 0, 0, 0, 0, 0]);
    A.part('magazine', [0, 0, 0, 0], [q(.3), 0, 0, 0], [q(.46), ...cy, 0, 0, 24], [q(1.74), ...cy, 0, 0, 24], [q(1.86), 0, 0, 0, 0, 0, 0], [q(2.12), 0, 0, 0, 0, 0, 360]);
    A.hand('left', [0], [q(.28), [-3, 1, M0[2]], CR], [q(.46), [-5.4, .6, M0[2] - .6], CR], [q(.6), [-5.4, .6, M0[2] - .6], CR], [q(.74), [-5, .8, M0[2] - 4], CR], [q(.82), [-5, .8, M0[2] - 1.6], CR], [q(1), [-10, -14, 6], CR], [q(1.12), [-10, -14, 6], CR], [q(1.36), add(C, [-.6, 1, 3]), CR], [q(1.48), C, CR], [q(1.62), add(C, [0, 0, .8]), CR], [q(1.76), [-5.6, .4, M0[2]], CR], [q(1.88), [-2, .4, M0[2]], CR], [T - .04]); anims.reload = anims.reload_empty = A.done(); }
  if (o.type === 'break') { // canon bascule : douilles dehors, cartouches neuves, ferme d'un coup
    const A = anim(T), q = t => t * T / 1.9, bar = org(bones, 'barrel'), R = 32, fold = v => add(bar, turn([-R, 0, 0], sub(v, bar))), mo = sub(fold(M0), M0), hl = fold(rest.left[0]), HL = [24, -22, 0], sh = add(M0, [1, .6, -1]);
    A.gun([0, 0, 0, 0, 0, 0, 0], [q(.24), -1.2, 1.4, 0, 6, 6, -8], [q(.42), -1.6, 2.2, 1, 17, 9, -12], [q(.56), -1.6, 2.8, 1.4, 24, 9, -14], [q(.9), -1.8, 2.4, 1, 17, 11, -14], [q(1.4), -1.6, 2.4, 1, 16, 10, -12], [q(1.6), -.8, 1.6, .4, 13, 5, -4], [q(1.68), -.6, .7, .2, 3, 3, -2], [T, 0, 0, 0, 0, 0, 0]);
    A.part('barrel', [0, 0, 0, 0], [q(.25), 0, 0, 0], [q(.42), 0, 0, 0, -R], [q(1.45), 0, 0, 0, -R], [q(1.6), 0, 0, 0, 0]);
    const back = turn([-R, 0, 0], [0, 0, 1]), away = add(mo, [-9, -16, 14]); A.part('magazine', [0, 0, 0, 0], [q(.25), 0, 0, 0], [q(.42), ...mo, -R], [q(.56), ...add(mo, back.map(v => v * 13)), -R], [q(.57), ...away, -R], [q(.92), ...away, -R], [q(1.18), ...add(mo, back.map(v => v * 6)), -R], [q(1.34), ...mo, -R], [q(1.45), ...mo, -R], [q(1.6), 0, 0, 0, 0]);
    const s = d => add(add(sh, d), [-1.6, .4, 1.6]), SR = [52, -26, 0]; A.hand('left', [0], [q(.25), null, null, 0], [q(.42), hl, HL, 0], [q(.5), hl, HL], [q(.72), s(away), SR], [q(.92), s(away), SR, 0], [q(1.18), s(add(mo, back.map(v => v * 6))), SR, 0], [q(1.34), s(mo), SR, 0], [q(1.45), hl, HL], [q(1.6), null, null, 0]); anims.reload = anims.reload_empty = A.done(); }
  if (o.type === 'shells') { // une cartouche par passage ; le jeu relance le geste a load_at, arme deja inclinee
    const k = L / .7, q = t => t * k, far = o.cls === 'tube' || M0[2] < -20 || M0[2] > 14, ins = M0[2] > 14 ? [-3, -1, 15] : far ? [-2, -1, -15] : [-1.4, -3.4, 2], from = far ? add(ins, [-7, -13, 5]) : [-8, -16, 9], tilt = M0[2] > 14 ? [4, -1, -16, 5, -50, -6] : far ? up : side ? up : [-2.4, 2.6, 1, 15, 8, -34];
    const SR = far ? [40, -24, 0] : [40, -36, 0], g = d => add(add([magC[0], Math.min(magC[1], M0[1]) - 1, magC[2]], [1, -.2, far ? 2 : -.6]), d), body = first => { const A = anim(q(.95));
      A.gun(first ? [0, 0, 0, 0, 0, 0, 0] : [0, ...tilt], [q(.2), ...tilt.map((v, i) => v * (first ? .96 : 1) + [0, -.3, 0, -1.5, 0, 0][i])], [q(.45), ...tilt], [q(.5), ...tilt.map((v, i) => v + [.2, .9, -.4, 2.5, 0, 2][i])], [q(.7), ...tilt], [q(.95), 0, 0, 0, 0, 0, 0]);
      A.part('magazine', [0, ...from], [q(.18), ...from], [q(.36), ...ins, 0, 0, 0, 2], [q(.47), 0, 0, 0], [q(.7), 0, 0, 0]);
      A.hand('left', first ? [0] : [0, g(add(from, [0, 2, 0])), SR], [q(.18), g(from), SR], [q(.36), g(ins), SR], [q(.47), g([0, 0, 0]), SR, 0], [q(.54), g([-.4, -.6, .4]), SR], [q(.7), g(add(from, [0, 2, 0])), SR], [q(.95)]); return A.done(); };
    anims.reload = body(false); anims.reload_empty = body(true); }

  // ================================================================ SORTIE DE L'ARME (0,5 s) : elle monte du bas, la main gauche la rejoint
  { const l = side ? .4 : o.cls === 'heavy' || tube ? .65 : .5, A = anim(l), w = side ? 1 : 1.25; A.gun([0, 2.5 * w, -11 * w, 5, 42, -10, 26], [l * .5, .4, -.6, .6, 9, -3, -5], [l * .74, -.1, .5, -.3, 2.6, 0, -2], [l, 0, 0, 0, 0, 0, 0]).hand('left', [0, add(rest.left[0], [-7, -13, 9]), [40, -20, 0]], [l * .4, add(rest.left[0], [-3, -5, 4]), [26, -18, 0]], [l * .8]); anims.draw = A.done(); }

  // ================================================================ INSPECTION : trois variantes. Les poses cles ne sont que des intentions : le mouvement vient d'un ressort amorti (l'arme a une masse), d'un souffle et de chocs.
  /** Courbe lisse par des poses datees [t, ...valeurs] : vitesse continue, nulle aux deux bouts. */
  const spline = K => { const n = K[0].length - 1, m = K.map((k, i) => { const a = K[i - 1], b = K[i + 1]; return k.slice(1).map((v, j) => a && b ? (b[j + 1] - a[j + 1]) / (b[0] - a[0]) : 0); }); return t => { if (t <= K[0][0]) return K[0].slice(1); if (t >= K[K.length - 1][0]) return K[K.length - 1].slice(1); let i = 0; while (K[i + 1][0] < t) i++; const h = K[i + 1][0] - K[i][0], s = (t - K[i][0]) / h, s2 = s * s, s3 = s2 * s; return Array.from({ length: n }, (_, j) => (2 * s3 - 3 * s2 + 1) * K[i][j + 1] + (s3 - 2 * s2 + s) * h * m[i][j] + (3 * s2 - 2 * s3) * K[i + 1][j + 1] + (s3 - s2) * h * m[i + 1][j]); }; };
  const ease = t => { t = clamp(t, 0, 1); return t * t * (3 - 2 * t); }, HEAVY = o.cls === 'heavy' || tube ? .78 : side ? 1.2 : 1;
  /** L'arme entiere suit K avec son poids. hits : chocs [t, vitesses x y z rx ry rz]. */
  const sway = (A, l, K, hits = []) => { const T0 = spline(K), dt = 1 / 240, w = 2 * Math.PI * 2.1 * HEAVY, z = .74, lead = 2 * z / w * .92; let y = K[0].slice(1), v = y.map(() => 0), k = 0; const H1 = hits.map(h => ({ t: h[0], v: h.slice(1), done: 0 })), N = Math.round(l * 11), out = [];
    for (let s = 0; s <= l + 1e-6; s += dt) { for (const h of H1) if (!h.done && s >= h.t) { v = v.map((q, i) => q + h.v[i]); h.done = 1; } if (s >= k * l / N - 1e-6 && k <= N) { const e = ease(s / .5) * ease((l - s) / .55), b = [.10 * Math.sin(1.9 * s + 1), .16 * Math.sin(2.6 * s), .08 * Math.sin(2.2 * s + 2), .75 * Math.sin(2.6 * s + .7) + .28 * Math.sin(13 * s), .6 * Math.sin(1.7 * s + 2) + .2 * Math.sin(11 * s + 1), .8 * Math.sin(2.1 * s + .4) - v[0] * .22], end = ease((l - s) / .4); out.push([s, ...y.map((q, i) => (q + b[i] * e) * end)]); k++; }
      const x = T0(s + lead); v = v.map((q, i) => q + (w * w * (x[i] - y[i]) - 2 * z * w * q) * dt); y = y.map((q, i) => q + v[i] * dt); }
    A.gun(...out.map((q, i) => [...(i === 0 || i === out.length - 1 ? [q[0], 0, 0, 0, 0, 0, 0] : q), 1])); };
  /** Main libre entre deux contacts : [t, bout du poing, [rx, ry]], echantillonnee sur sa courbe. */
  const reach = (A, h, K) => { const f = spline(K.map(([t, p, r]) => [t, ...(p || rest[h][0]), (r || rest[h][1])[0], (r || rest[h][1])[1]])), a = K[0][0], b = K[K.length - 1][0], n = Math.max(3, Math.round((b - a) * 11)); for (let i = 0; i <= n; i++) { const t = a + (b - a) * i / n, q = f(t); A.hand(h, [t, q.slice(0, 3), [q[3], q[4], 0], i ? 1 : 0]); } };
  /** Chargeur tenu en main : poses [t, dx dy dz, rx ry rz], avec un leger retard et le tremblement du poignet. La main le suit. */
  const held = (A, K) => { const f = spline(K.map(([t, d, r]) => [t, ...d, ...r])), a = K[0][0], b = K[K.length - 1][0], n = Math.round((b - a) * 13); for (let i = 0; i <= n; i++) { const t = a + (b - a) * i / n, q = f(t), e = ease((t - a) / .35) * ease((b - t) / .35), s = [.12 * Math.sin(3.1 * t), .14 * Math.sin(2.3 * t + 1), .06 * Math.sin(2.7 * t), 1.5 * Math.sin(2.4 * t + 2) + .5 * Math.sin(12 * t), 2 * Math.sin(1.9 * t), 1.4 * Math.sin(2.8 * t + 1)].map(v => v * e), p = q.map((v, j) => v + s[j]); carry(A, [t, p.slice(0, 3), p.slice(3), i ? 1 : 0]); } };
  const events = {}, insp = (n, l, f) => { const A = anim(l), ev = []; f(A, l, (t, k) => ev.push([r3(t), k])); const a = anims[n] = A.done(); for (const c of Object.values(a.bones)) for (const k of Object.values(c)) for (const q of k) for (let i = 1; i < 4; i++) q[i] = Math.round(q[i] * 100) / 100; events[n] = ev; };
  const V = side ? [-2.6, 3.4, -1.6] : o.cls === 'heavy' ? [-2.2, 2.2, .6] : tube ? [-1.6, 1.8, .8] : [-3.4, 3.2, 1.2], kk = o.cls === 'heavy' || tube ? .55 : 1;
  /** flanc gauche, flanc droit, bouche haute, chargeur a portee de main */
  const L1 = side ? [...V, 15, 38, 12] : [V[0] + 1.2, V[1] - .6, V[2] - 2, 13 * kk, 30 * kk, 2 * kk], L2 = side ? [V[0] + .7, V[1] + .5, V[2] + .5, 8, 47, 20] : [V[0] + 1.8, V[1] - .1, V[2] - 2.4, 8 * kk, 39 * kk, -8 * kk], R1 = side ? [V[0] + .6, V[1] + .2, V[2], 16, 14, 14] : [V[0] + 1.2, V[1] - .6, V[2] - 1.4, 11 * kk, 17 * kk, 21 * kk], R2 = side ? [V[0] + .4, V[1] + .6, V[2] + .3, 21, 18, 20] : [V[0] + .9, V[1] - .1, V[2] - 1.2, 15 * kk, 20 * kk, 27 * kk], UP = U(.2, .3, 0, 2, 0, 0), SAG = U(.5, -.9, .4, -7, -4, 7), Z = [0, 0, 0, 0, 0, 0];
  const mags = o.clip && (o.type === 'magazine' || o.type === 'bolt') && !top && !flank && !bones.cover, dr = side ? [0, -4.6, .9] : [0, -2.4, .5], rk = side ? [0, 0, 0] : [11, 0, 0];
  const S0 = add(seen, side ? [1.4, .6, 1.6] : [2.6, 1.6, 3.6]), LOOK = [50, 24, -16], TURN = [24, 62, -22], BACK = [22, -28, -4]; // le haut du chargeur vers les yeux, puis un flanc, puis l'autre
  /** Sort le chargeur a a, le regarde, le remet a b. looks : poses intermediaires [part du temps, deplacement, rotation]. */
  const check = (A, a, b, looks, ev) => { const s = b - a; reach(A, 'left', [[Math.max(0, a - .52), null], [a - .3, add(G, side ? [-3.2, -3.6, 2] : [-3.4, -2.4, 3]), GR], [a - .1, add(G, [-.3, -.2, .1]), GR]]); carry(A, [a - .02, [0, 0, 0]], [a, [0, 0, 0], [0, 0, 0], 0], [a + .1, dr.map(v => v * .55), rk, 0]); held(A, [[a + .1, dr.map(v => v * .55), rk], [a + .24, add(dr, side ? [-1, -2.4, .4] : [-1.4, -1.8, .6]), rk.map((v, i) => v + [6, 8, -6][i])], ...looks.map(([q, d, r]) => [a + .24 + (s - .56) * q, add(S0, d), r]), [b - .32, add(dr, side ? [-.8, -2, .5] : [-1.2, -1.5, .6]), rk.map((v, i) => v + [4, 6, -4][i])], [b - .12, dr.map(v => v * .6), rk]]); carry(A, [b, [0, 0, 0], [0, 0, 0], 0], [b + .06, [0, 0, 0], [0, 0, 0], 0]); ev(a, 0); ev(b, 1); };
  const tap = (A, b, e) => reach(A, 'left', [[b + .06, G, GR], [b + .2, add(G, [-.8, -1.5, .5]), GR], [e, null]]);
  /** Controle de la chambre : la culasse s'entrouvre, reste un instant, claque. Renvoie les chocs. */
  const press = (A, t, ev) => { const g = side ? 0 : H; if (g && hand === 'right' && o.action !== 'pump' && o.action !== 'lever') { const p = Math.min(travel * .5, 3.2), bk = add(H, [0, 0, p]), tw = o.action === 'bolt' && o.turn ? 52 : 0, hi = tw ? [H[0] - 1, H[1] + 2.6, H[2]] : H, hb = add(hi, [0, 0, p]);
      reach(A, 'right', [[t - .55, null], [t - .25, add(H, [3.4, -2.2, 4.4]), HR], [t - .04, H, HR]]); A.part('slide', [0, 0, 0, 0], [t, 0, 0, 0], [t + .1, 0, 0, 0, 0, 0, tw, 2], [t + .32, 0, 0, p, 0, 0, tw, 2], [t + .98, 0, 0, p * .94, 0, 0, tw, 2], [t + 1.04, 0, 0, tw ? p * .9 : 0, 0, 0, tw], ...(tw ? [[t + 1.2, 0, 0, 0, 0, 0, tw], [t + 1.3, 0, 0, 0]] : [])); A.hand('right', [t, H, HR, 0], [t + .1, hi, HR], [t + .32, hb, HR], [t + .98, add(hb, [0, 0, -.06 * p]), HR]); if (tw) A.hand('right', [t + 1.04, add(hb, [0, 0, -.1 * p]), HR, 0], [t + 1.2, hi, HR, 0], [t + 1.3, H, HR, 0]); const e = tw ? t + 1.3 : t + 1.02; reach(A, 'right', [[e, tw ? H : add(hb, [.3, .2, .4]), HR], [e + .2, add(H, [2.6, -.6, 5]), HR], [e + .52, null]]); ev(t + .12, 2); ev(t + 1.02, 3); return [[t + .16, 0, -2, 9, 26, 0, 16], [tw ? t + 1.2 : t + 1.04, 0, 4, -16, -44, 0, -14]]; }
    if (side && o.lock) { const p = 1.7, Q = [-1.5, 2.9, -8.2], QR = [30, -30, 0], at = d => add(Q, [0, 0, d]); // pince l'avant de la culasse par-dessous : la main ne passe pas devant l'arme
      reach(A, 'left', [[t - .5, null], [t - .2, add(Q, [-2.2, -1.8, 1]), QR], [t - .03, Q, QR]]); A.part('slide', [0, 0, 0, 0], [t, 0, 0, 0], [t + .22, 0, 0, p, 0, 0, 0, 2], [t + .85, 0, 0, p * .92, 0, 0, 0, 2], [t + .9, 0, 0, 0]); A.hand('left', [t, Q, QR, 0], [t + .22, at(p), QR], [t + .85, at(p * .92), QR]); reach(A, 'left', [[t + .86, at(p), QR], [t + 1.08, add(Q, [-2, -1.8, 2.4]), QR], [t + 1.45, null]]); ev(t + .1, 2); ev(t + .88, 3); return [[t + .1, 0, 0, 6, 14, 0, 8], [t + .9, 0, 3, -10, -34, 0, -8]]; }
    if (o.action === 'pump' && P.sb) { const p = Math.min(3.4, (o.stroke || 7) * .5), Q = d => add(rest.left[0], [0, 0, d]); A.part('slide', [0, 0, 0, 0], [t, 0, 0, 0], [t + .22, 0, 0, p, 0, 0, 0, 2], [t + .9, 0, 0, p * .94, 0, 0, 0, 2], [t + .98, 0, 0, 0]); A.hand('left', [t, null, null, 0], [t + .22, Q(p)], [t + .9, Q(p * .94)], [t + .98, null, null, 0]); ev(t + .1, 2); ev(t + .96, 3); return [[t + .12, 0, 0, 10, 18, 0, 6], [t + .98, 0, 3, -16, -34, 0, -8]]; }
    return []; };
  const shove = b => [b + .01, 0, side ? 15 : 20, -3, 62, 0, 14];
  if (mags) {
    const l1 = side ? 4.9 : 5.6, lite = side ? .35 : .5;
    insp('inspect', l1, (A, l, ev) => { const a = 1.5, b = 3.3, p = 3.95 + (side ? 0 : .25), H1 = press(A, p, ev); check(A, a, b, [[.3, [0, 0, 0], LOOK], [.52, [.3, .5, .3], [56, 14, -8]], [.82, [-.3, .2, 0], TURN]], ev); tap(A, b, Math.min(b + .55, side ? p - .52 : 9)); sway(A, l, [[0, ...Z], [lite, ...L1], [lite + .55, ...L2], [a - .1, ...UP], [a + .5, ...SAG], [b - .75, ...U(.7, -.6, .5, -6, -6, 9)], [b - .1, ...UP], [b + .3, ...U(.1, .2, 0, 0, -2, 4)], [p, ...R1], [p + .6, ...R2], [p + 1.05, ...R1], [l, ...Z]], [[a + .04, 0, 6, 0, 12, 0, -8], shove(b), ...H1]); });
    insp('inspect2', side ? 3.3 : 3.8, (A, l, ev) => { const a = .75, b = side ? 2.35 : 2.65; check(A, a, b, [[.3, [.2, .3, .2], [54, 8, -4]], [.62, [.5, .1, .4], BACK], [.86, [0, .3, .2], [48, 26, -16]]], ev); tap(A, b, b + .55); sway(A, l, [[0, ...Z], [.6, ...UP], [a + .5, ...U(.9, -1.2, .6, -9, -6, 12)], [b - .7, ...U(.6, -.8, .5, -7, -3, 8)], [b - .08, ...UP], [b + .35, ...U(.4, .4, 0, 0, 14, 20)], [l, ...Z]], [[a + .04, 0, 6, 0, 12, 0, -8], shove(b)]); });
    insp('inspect3', side ? 5 : 5.7, (A, l, ev) => { const p = .85, H1 = press(A, p, ev), a = side ? 2.9 : 3.1, b = side ? 4.25 : 4.7; check(A, a, b, [[.35, [.1, .3, .1], LOOK], [.75, [.2, .1, .2], [50, 40, -18]]], ev); tap(A, b, b + .5); sway(A, l, [[0, ...Z], [p - .05, ...R1], [p + .6, ...R2], [p + 1.1, ...R1], [a - .45, ...L2], [a - .02, ...UP], [a + .55, ...SAG], [b - .1, ...UP], [b + .3, ...U(.2, .1, 0, -2, 3, 8)], [l, ...Z]], [...H1, [a + .04, 0, 6, 0, 12, 0, -8], shove(b)]); });
  } else if (o.type === 'revolver') { // barillet ouvert sur ses culots, une pichenette, ferme du poignet
    const cy = [-3.6, 1.2, 0], CR = [62, -20, 0], C = [-5.4, .6, M0[2] - .6], open = (A, a, b, turns, ev) => { A.part('magazine', [0, 0, 0, 0], [a, 0, 0, 0], [a + .18, ...cy, 0, 0, 24, 2], [a + .5, ...cy, 0, 0, 24], [a + 1.3, ...cy, 0, 0, 24 + turns * 360, 2], [b, ...cy, 0, 0, 24 + turns * 360], [b + .1, 0, 0, 0, 0, 0, turns * 360]); reach(A, 'left', [[a - .45, null], [a - .05, [-2.6, 1, M0[2]], CR], [a + .18, C, CR], [a + .45, add(C, [-.6, .8, 0]), CR], [a + .62, add(C, [-1, -1.6, .4]), CR], [b - .35, add(C, [-1.6, -1, 1]), CR], [b - .02, C, CR], [b + .12, [-2, .8, M0[2]], CR], [b + .6, null]]); ev(a + .06, 2); ev(a + .55, 4); ev(b + .08, 3); };
    const tip = [-2.2, 4, .6, 40, 14, -20], hz = (a, b) => [[a + .05, 0, 2, 0, 10, 0, -10], [b + .08, 4, 2, 0, 10, -8, 50]];
    insp('inspect', 4.6, (A, l, ev) => { open(A, 1.5, 3.3, 1, ev); sway(A, l, [[0, ...Z], [.5, ...L1], [1, ...L2], [1.55, ...tip], [2.3, -2.6, 4.4, .8, 48, 20, -28], [3.1, ...tip], [3.5, ...R1], [4, ...R2], [l, ...Z]], hz(1.5, 3.3)); });
    insp('inspect2', 3.1, (A, l, ev) => { open(A, .6, 2.2, 1, ev); sway(A, l, [[0, ...Z], [.55, ...tip], [1.4, -2.4, 4.6, 1, 52, 10, -26], [2.1, ...tip], [2.5, -1, 1.6, 0, 6, -10, 16], [l, ...Z]], hz(.6, 2.2)); });
    insp('inspect3', 4.4, (A, l, ev) => { open(A, 2, 3.5, 2, ev); sway(A, l, [[0, ...Z], [.5, ...R1], [1.1, ...R2], [2, ...tip], [2.8, -2.6, 4.4, .8, 46, 22, -30], [3.4, ...tip], [l, ...Z]], hz(2, 3.5)); });
  } else { // cartouches, tubes, bandes : les deux flancs et la mecanique ; une arme basculante s'ouvre sur ses cartouches
    const bar = org(bones, 'barrel'), R = 26, crack = (A, a, b, ev) => { const fold = v => add(bar, turn([-R, 0, 0], sub(v, bar))), mo = sub(fold(M0), M0), hl = fold(rest.left[0]), k = (t, x) => [t, ...mo.map(v => v * x), -R * x, 0, 0, 2]; A.part('barrel', [0, 0, 0, 0], [a, 0, 0, 0], [a + .3, 0, 0, 0, -R, 0, 0, 2], [b, 0, 0, 0, -R], [b + .12, 0, 0, 0]); A.part('magazine', [0, 0, 0, 0], [a, 0, 0, 0], k(a + .3, 1), [b, ...mo, -R], [b + .12, 0, 0, 0]); A.hand('left', [0], [a, null, null, 0], [a + .3, hl, [24, -22, 0]], [b, hl, [24, -22, 0], 0], [b + .12, null, null, 0]); ev(a + .05, 2); ev(b + .1, 3); return [[a + .1, 0, -3, 0, -18, 0, 0], [b + .12, 0, 8, 0, 40, 0, 6]]; };
    const br = o.type === 'break';
    insp('inspect', 4.6, (A, l, ev) => { const h = br ? crack(A, 1.7, 3.1, ev) : press(A, 2.4, ev); sway(A, l, [[0, ...Z], [.5, ...L1], [1.2, ...L2], [1.8, ...(br ? [-1.8, 2.8, 1, 24, 8, -12] : R1)], [2.9, ...(br ? [-1.8, 3, 1.2, 28, 12, -16] : R2)], [3.5, ...R1], [l, ...Z]], h); });
    insp('inspect2', 3.2, (A, l, ev) => { const h = br ? crack(A, .7, 2.1, ev) : press(A, 1, ev); sway(A, l, [[0, ...Z], [.7, ...(br ? [-1.6, 2.6, 1, 22, 8, -12] : R1)], [1.7, ...(br ? [-1.8, 3, 1.2, 28, 12, -14] : R2)], [2.4, ...R1.map(v => v * .5)], [l, ...Z]], h); });
    insp('inspect3', 4.2, (A, l, ev) => { ev(1.9, 4); sway(A, l, [[0, ...Z], [.6, ...R1], [1.2, ...R2], [2, -1.4, 3.4, .6, 34 * kk, 4, 4], [2.7, ...L1], [3.3, ...L2], [l, ...Z]], [[1.9, 0, 6, 0, 16, 0, 0]]); });
  }
  // ================================================================ POIDS DU RECHARGEMENT : le corps de l'arme (et les mains avec lui) suit les memes intentions a travers un ressort plus raide, avec un choc quand le chargeur se verrouille
  if (o.type === 'magazine' || o.type === 'bolt') for (const n of ['reload', 'reload_empty']) { const a = anims[n], g = a.bones.glock17, tk = L / 1.65, hit = [[.5, .3], [1.62, 1]]; for (const ch of ['position', 'rotation']) { const K = g?.[ch]; if (!K) continue;
      const at = t => { if (t <= K[0][0]) return K[0].slice(1, 4); if (t >= K[K.length - 1][0]) return K[K.length - 1].slice(1, 4); let i = 0; while (K[i + 1][0] < t) i++; let s = (t - K[i][0]) / (K[i + 1][0] - K[i][0]); if (K[i + 1][4] === 2) s = s * s * (3 - 2 * s); return [1, 2, 3].map(j => lerp(K[i][j], K[i + 1][j], s)); };
      const w = 2 * Math.PI * 4.2 * HEAVY, z = .62, dt = 1 / 480, N = Math.round(a.length * 16), out = []; let y = at(0), v = [0, 0, 0], k = 0; const done = {}; for (let s = 0; s <= a.length + 1e-6; s += dt) { for (const [t, p] of hit) if (!done[t] && s >= t * tk) { v = v.map((q, i) => q + p * (ch === 'position' ? [0, 9, -2] : [-46, 0, 12])[i]); done[t] = 1; } if (k <= N && s >= k * a.length / N - 1e-6) { const e = ease((a.length - s) / .25); out.push([r3(s), ...y.map(q => r3(q * e)), 1]); k++; } const x = at(s + 2 * z / w * .9); v = v.map((q, i) => q + (w * w * (x[i] - y[i]) - 2 * z * w * q) * dt); y = y.map((q, i) => q + v[i] * dt); }
      out[out.length - 1] = [a.length, 0, 0, 0, 1]; g[ch] = out; } }
  return { bones, animations: anims, events, lock: o.lock || 0, swap: o.type === 'magazine' || o.type === 'bolt' ? r3(.9 * L / 1.65) : o.type === 'revolver' ? r3(T / 2.2) : 0 };
}

module.exports = { gestes, turn };
