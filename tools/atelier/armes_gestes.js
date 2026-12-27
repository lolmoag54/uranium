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
 * o : { id, side (arme de poing), type (reload.type), ticks, empty, load (ticks), cooldown (ticks), recoil (degres), magazine, action (« auto », « bolt », « pump », « lever », « none »), lock (course de la culasse bloquee), cls, look (duree d'inspection en s) }
 * Renvoie { bones, animations, lock }.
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

  // ================================================================ INSPECTION : flanc gauche, chargeur sorti et regarde, flanc droit et chambre entrouverte
  { const l = o.look, q = t => t * l, A = anim(l), left = side ? [-2.4, 4, -2, 12, -44, 16] : o.cls === 'heavy' ? [-2.5, 3, 1, 8, -14, 14] : tube ? [-2, 2, 1, 6, -12, 10] : [-4.5, 4, 2, 14, -30, 20], right = side ? [-2, 4.4, -2, 16, 42, -20] : o.cls === 'heavy' ? [-2, 2.6, 1, 8, 16, -12] : tube ? [-1.6, 2, 1, 6, 12, -10] : [-3.6, 4.4, 1, 18, 26, -30], back = [-1.8, 3.4, 0, 18, 20, 22], mag = (o.type === 'magazine' || o.type === 'bolt') && P.mb && !bones.cover && o.cls !== 'heavy';
    A.gun([0, 0, 0, 0, 0, 0, 0], [q(.12), ...left], [q(.25), ...left.map((v, i) => v + [.2, .3, 0, 2, -5, 3][i])]);
    if (mag) { const d = flank ? [-3.5, 0, 0] : top ? [0, 3.4, 0] : [0, side ? -4.5 : -2.4, .6], show = add(seen, [1, .6, 0]); A.gun([q(.33), ...U()], [q(.37), ...U(.2, -.6, 0, -4)], [q(.46), ...U(-.6, .4, 0, 3, 3, 4)], [q(.6), ...U(-.4, .5, 0, 2, 1, 2)], [q(.655), ...U()], [q(.67), ...U(0, 1.3, 0, 5)]); A.hand('left', [0], [q(.2)]); carry(A, [q(.31), [0, 0, 0]], [q(.34), [0, 0, 0], [0, 0, 0], 0], [q(.38), d], [q(.45), show, [8, 24, -14]], [q(.52), add(show, [0, .7, 0]), [16, 58, -20]], [q(.58), show, [8, 20, -8]], [q(.63), d], [q(.655), [0, 0, 0], [0, 0, 0], 0], [q(.68), [0, 0, 0], [0, 0, 0], 0]); A.hand('left', [q(.78)]); }
    else { A.gun([q(.38), ...right], [q(.55), ...right.map((v, i) => v + [-.2, .3, 0, 2, 6, -5][i])]); }
    if (H && hand === 'right' && o.action !== 'pump' && o.action !== 'lever') { const p = 2.6, b = add(H, [0, 0, p]); A.gun([q(.78), ...back], [q(.86), ...back.map((v, i) => v + [0, -.2, .8, 1.5, 3, 2][i])], [q(.91), ...back]); A.part('slide', [0, 0, 0, 0], [q(.8), 0, 0, 0], [q(.84), 0, 0, p], [q(.885), 0, 0, p], [q(.9), 0, 0, 0]); A.hand('right', [0], [q(.68)], [q(.785), H, HR], [q(.8), H, HR, 0], [q(.84), b, HR, 0], [q(.885), b, HR, 0], [q(.91), add(b, [1.5, .5, 2]), HR], [q(.985)]); }
    else if (side && o.lock) { A.gun([q(.78), ...right], [q(.88), ...right.map((v, i) => v + [0, .2, 0, 2, 3, -2][i])]); A.part('slide', [0, 0, 0, 0], [q(.8), 0, 0, 0], [q(.84), 0, 0, 1.6], [q(.88), 0, 0, 1.6], [q(.9), 0, 0, 0]); }
    else A.gun([q(.8), ...(mag ? right : left)]);
    A.gun([l, 0, 0, 0, 0, 0, 0]); anims.inspect = A.done(); }
  return { bones, animations: anims, lock: o.lock || 0 };
}

module.exports = { gestes, turn };
