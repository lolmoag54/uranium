// Troisieme vie de Ylem : il a devore ses six enfants, et de la boule de lumiere sort un geant. node tools/atelier/ylem_titan.js [dossier d'apercus]
// Un corps de dieu a la Uriel, en porcelaine fendue d'or, qui porte quelque chose de chacun : le heaume et le feu de Vaelkor (epaule droite, bras droit, cape), celui de Donar, ses bobines
// et son marteau (epaule et bras gauches), l'horloge et les engrenages d'Orlogar (ceinture, dos), le masque, les ailes de papillon et la robe de Vesper (hanches), le noyau de Rufus (poitrine),
// les ailes d'Uriel. La tete, la lame et la roue des astres sont a lui. Les morceaux des boss sont de vraies greffes (Boss.graft) : relancer ce script s'ils changent.
// Formes 3 et 4 (2026-12-28, demande de dolbe) : a la moitie de sa vie il se divise. ORAGE (3) garde Vaelkor, Donar et Orlogar, l'epee et le marteau ; AURORE (4) garde Vesper, Rufus et Uriel, les ailes et les dagues.
// Rien n'est ajoute aux formes 1 et 2 : les moities sont le meme corps, sans ce que l'autre a emporte.
// Numeros d'attaque = UraniumYlem.java (a partir de 27) ; ordre des animations = Kind TITAN dans UraniumForge.java. L'ancien corps a quatre pattes : _archives/_backup_ylem_geant_2026-12-27.
const { Boss, board, source, add, mul, mv, mm, rx, ry, rz, unit, rad } = require('./forge.js');
const HUE = ['ff8a1e', '4fb4ff', '5dffc4', 'ff4f98', 'ff3440', 'ffd98a'];
const TH = [
  { glow: ['c98a2c', 'ffe2a0', 'fffdf2'], mode: 'crack', amount: .62, burn: 1 },                                                                                             // 1 : porcelaine recollee a l'or
  { glow: ['ff4a10', 'ffb45a', 'ffffff'], mode: 'crack', amount: 1.5, meat: [.4, '4a2c24'], burn: 1.3, swap: { porc: 'black', lead: 'black', iron: 'black', silver: 'lead' } }, // 2 : la porcelaine a brule
  { glow: ['1d62c8', '7fd4ff', 'ffffff'], mode: 'crack', amount: 1.0, meat: [.16, '4a6a9a'], burn: 1.15, swap: { porc: 'lead', lead: 'black', rose: 'navy', void: 'navy' } },   // 3 : ORAGE, acier sombre et foudre
  { glow: ['c0204a', 'ff7f9c', 'fff4f0'], mode: 'crack', amount: .62, burn: 1.1, swap: { black: 'porc', brass: 'gold', navy: 'rose', void: 'rose' } },                          // 4 : AURORE, porcelaine claire et rose
];
const LIT = [[[-.3, .62, .72], [.70, .64, .54], [.60, .58, .66], [.34, .29, .33], [1.2, .95, .55]], [[0, .4, .92], [.66, .52, .42], [.56, .46, .46], [.50, .22, .12], [1.7, .7, .3]], [[.35, .62, .70], [.56, .62, .74], [.50, .58, .76], [.24, .28, .42], [.5, 1.0, 1.7]], [[-.35, .62, .70], [.72, .64, .56], [.60, .56, .60], [.40, .28, .32], [1.4, .7, .75]]];
const b = new Boss('titan', TH, 1.15), S2 = [[1, 'l'], [-1, 'r']], sin = a => Math.sin(a * rad), cos = a => Math.cos(a * rad), P = 'porc', M = 'black', D = 'lead', K = 'gold';
const X = (...a) => b.box(...a), T = (...a) => b.two(...a);
/** Pieces emportees par une moitie : elles restent sur le geant entier (1, 2). */
const orage = f => { b.g('orage', 1, 2, 3); f(); b.g('body'); }, aurore = f => { b.g('aurore', 1, 2, 4); f(); b.g('body'); };

// ------------------------------------------------------------------ squelette
b.bone('ylem', null, [0, 0, 0]); b.bone('hips', 'ylem', [0, 158, 0]); b.bone('torso', 'hips', [0, 172, 0]); b.bone('chest', 'torso', [0, 204, 0]); b.bone('neck', 'chest', [0, 246, 0]); b.bone('head', 'neck', [0, 258, 2]); b.bone('jawd', 'head', [0, 258, 2]);
b.bone('core', 'chest', [0, 218, 14]); b.bone('maw_t', 'chest', [0, 218, -6]); b.bone('maw_b', 'chest', [0, 218, -6]); b.bone('wheel', 'chest', [0, 262, -36]); b.bone('gear', 'chest', [0, 272, -27]);
for (const [s, q] of S2) {
  b.bone('leg_' + q, 'hips', [s * 18, 156, 0]); b.bone('kne_' + q, 'leg_' + q, [s * 24, 86, 4]); b.bone('fot_' + q, 'kne_' + q, [s * 26, 16, -3]);
  b.bone('arm_' + q, 'chest', [s * 48, 238, -2]); b.bone('fore_' + q, 'arm_' + q, [s * 62, 184, -4]); b.bone('hand_' + q, 'fore_' + q, [s * 68, 132, 2]);
  for (const w of 'ABC') b.bone(`w${w}_${q}`, 'chest', [s * 10, 228, -22]); b.bone('moth_' + q, 'hips', [s * 8, 166, -12]);
}
b.bone('axis', 'hand_r', [-69, 122, 6]); b.bone('hammer', 'hand_l', [69, 122, 6]);
// les six : h0 et h1 aux epaules, h2 et h3 aux hanches, h4 dans la poitrine, h5 derriere la tete
b.bone('h0', 'arm_r', [-58, 246, 0]); b.bone('h1', 'arm_l', [58, 246, 0]); b.bone('h2', 'hips', [0, 160, 14]); b.bone('h3', 'hips', [0, 168, -12]); b.bone('h4', 'chest', [0, 218, 14]); b.bone('h5', 'chest', [0, 262, -36]);
b.bone('hand1', 'h2', [0, 160, 19]); b.bone('hand2', 'h2', [0, 160, 20]);

// ------------------------------------------------------------------ jambes : longues, minces, en plaques
/** Membre a facettes : une ame sombre, deux coques decalees, une arete d'or devant. */
const limb = (n, a, c, w0, w1, k = {}) => { const v = add(c, mul(a, -1)), L = Math.hypot(...v), at = u => add(a, mul(v, u)), off = (p, z, x = 0) => add(p, [x, 0, z]), W = u => w0 + (w1 - w0) * u, [u0, u1] = k.span || [.06, .82];
  b.segs(n, a, c, w0 * .72, w0 * .72, D, { ov: 2, taper: w1 / w0, art: 'rib' });
  b.segs(n, off(at(u0), 1.5), off(at(u1), 1.5), W(u0) * 1.06, W(u0) * 1.10, k.mat || P, { art: 'trim', taper: W(u1) / W(u0), hue: k.hue }); b.segs(n, off(at(u0 + .05), W(.3) * .52), off(at(u1 - .06), W(.8) * .52), W(.4) * .52, 5, k.mat || P, { taper: .5, hue: k.hue, art: 'trim' });
  for (const u of [u0, u1]) b.segs(n, at(u - .012), at(u + 3.6 / L), W(u) * 1.2, W(u) * 1.24, K); b.segs(n, add(at(.2), [W(.4) * .56, 0, 0]), add(at(u1 - .1), [W(.8) * .56, 0, 0]), 1.6, W(.5) * .34, 'glow', { hue: k.hue, ref: [0, 0, 1], tone: 1 }); };
limb('leg_%', [18, 156, 0], [24, 88, 4], 24, 16); limb('kne_%', [24, 86, 4], [26, 18, -3], 17, 9.5, { span: [.1, .94] });
for (let i = 0; i < 4; i++) { const u = .12 + i * .17, y = 156 - 68 * u, x = 18 + 6 * u, w = 25 - i * 2.6; b.segs('leg_%', [x + 2, y + 6, 10 - i * .5], [x + 1, y - 12, 15 - i], w, 4.4, P, { ref: [0, 0, 1], taper: .66, art: 'trim' }); b.segs('leg_%', [x + 1, y - 10.5, 15.4 - i], [x + 1, y - 13.5, 16 - i], w * .7, 5, K, { ref: [0, 0, 1], taper: .5 }); b.segs('leg_%', [x + 12 - i, y + 4, -2], [x + 17 - i * 1.4, y - 14, -6], 4, 15 - i * 2, i % 2 ? M : P, { ref: [0, 0, 1], taper: .5 }); }
for (let i = 0; i < 3; i++) { const y = 76 - i * 19; b.segs('kne_%', [24.6 + i * .6, y, 12 - i * 2.6], [25 + i * .6, y - 22, 13 - i * 3.4], 15 - i * 2.4, 4.6, i === 1 ? M : P, { ref: [0, 0, 1], taper: .55, art: 'trim' }); b.segs('kne_%', [24.6 + i * .6, y + 1.5, 12.6 - i * 2.6], [24.6 + i * .6, y - 1.5, 13.4 - i * 2.6], 16.4 - i * 2.4, 5.4, K, { ref: [0, 0, 1] }); }
T('kne_%', 14, 78, 8, 20, 18, 11, P, { art: 'trim', rot: [-6, 0, 0] }); b.segs('kne_%', [24, 86, 17], [25, 112, 22], 13, 5, K, { taper: .06 }); b.segs('kne_%', [24, 90, 18], [25, 122, 18], 7, 3.4, 'glow', { taper: .06, tone: 1 }); b.segs('kne_%', [34, 84, 4], [47, 100, -8], 6, 5, K, { taper: .08 });
for (let i = 0; i < 3; i++) b.segs('kne_%', [29, 60 - i * 14, -7], [40 - i * 3, 74 - i * 15, -25 + i * 3], 3, 9 - i * 1.6, P, { taper: .1 }); // ailettes du mollet
T('fot_%', 17.5, 5, -14, 18, 15, 22, P, { art: 'trim' }); T('fot_%', 18, 1, -13, 17, 5, 20, K); b.segs('fot_%', [26.5, 8, 4], [28.5, 4.4, 38], 16, 11, P, { taper: .22, ref: [0, 1, 0], art: 'trim' }); b.segs('fot_%', [26.5, 13, 2], [28.5, 6, 41], 5, 4, K, { taper: .1, ref: [0, 1, 0] }); b.segs('fot_%', [26, 12, -13], [27, 22, -30], 6, 5, K, { taper: .08 });

// ------------------------------------------------------------------ bassin, taille en sablier, abdomen
X('hips', -21, 146, -12, 42, 18, 24, D, { art: 'trim' }); X('hips', -24, 160, -14, 48, 7, 28, K); X('hips', -22.6, 156, -13, 45, 4, 26, P);
for (const [s] of S2) for (let i = 0; i < 4; i++) { const g = 26 + i * 38, d = [s * sin(g), 0, cos(g)], o = [d[0] * 23, 162, d[2] * 14]; b.seg('hips', o, add(o, [d[0] * 13, -46 + (i % 2) * 8, d[2] * 11]), 17, 4, P, { ref: d, taper: .62, art: 'trim' }); b.seg('hips', add(o, [d[0] * 2, -8, d[2] * 2]), add(o, [d[0] * 15, -52 + (i % 2) * 8, d[2] * 13]), 4, 4.6, K, { ref: d, taper: .3 }); }
for (let i = 0; i < 4; i++) { const y = 168 + i * 9, w = [32, 29, 31, 37][i]; X('torso', -w * .4, y - 2, -9, w * .8, 9, 17, D, { art: 'rib' }); for (const [s] of S2) X('torso', s > 0 ? .7 : -w / 2 - .7, y, 5 + i * .7, w / 2, 7.4, 6.5, P, { art: 'trim', rot: [0, s * 9, 0] }); X('torso', -1.1, y - 1, 11.6 + i * .7, 2.2, 9, 1.6, 'glow', { tone: 1 }); b.segs('torso', [w * .42, y, -3], [w * .54, y + 9, -4], 5, 15, i % 2 ? K : P, { ref: [0, 0, 1] }); X('torso', -3.4, y, -15, 6.8, 7.6, 8, K, { taper: .8 }); }

// ------------------------------------------------------------------ poitrine : le noyau de Rufus entre deux coques, le plastron en corolle autour
X('chest', -30, 202, -16, 60, 42, 20, D, { art: 'trim' }); X('chest', -40, 232, -18, 80, 14, 25, D);
for (const [s] of S2) { b.seg('chest', [s * 14, 204, 9], [s * 37, 222, 6], 22, 10, P, { ref: [0, 0, 1], art: 'trim', taper: .9, ov: 2 }); b.seg('chest', [s * 36, 216, 6], [s * 26, 243, 8], 21, 11, P, { ref: [0, 0, 1], art: 'trim', taper: .84, ov: 3 }); b.seg('chest', [s * 27, 241, 8], [s * 4, 246, 9], 15, 10, P, { ref: [0, 0, 1], art: 'trim', taper: .8, ov: 2 }); b.seg('chest', [s * 12, 200, 13], [s * 40, 220, 12], 4, 5, K, { ref: [0, 0, 1], taper: .6, ov: 1 }); b.seg('chest', [s * 40, 219, 11], [s * 29, 248, 12], 4, 5, K, { ref: [0, 0, 1], taper: .6, ov: 1 });
  for (let i = 0; i < 3; i++) b.seg('chest', [s * 30, 206 + i * 8, -4], [s * 43, 210 + i * 9, -15], 7, 12, P, { ref: [0, 0, 1], taper: .6 }); b.seg('chest', [s * 6, 248, -10], [s * 50, 243, -10], 13, 16, P, { ref: [0, 0, 1], art: 'trim', taper: .8 }); }
b.ring('core', [0, 218, 15], 19.5, 26, 5, 2.4, 3, K); b.ring('core', [0, 218, 16], 16.6, 24, 4.6, 1.2, 1.6, 'glow', { hue: HUE[4], tone: 1 }); aurore(() => b.graft('rufus', 4, { from: ['core_spin'], bone: 'h4', at: [0, 94, 8], to: [0, 218, 14], k: 1.25 })); b.quad('core', [[-40, 258, 18], [40, 258, 18], [40, 178, 18], [-40, 178, 18]], 'halo', 40, 40);
for (const [n, f] of [['maw_t', 'shell_t'], ['maw_b', 'shell_b']]) aurore(() => b.graft('rufus', 4, { from: [f], not: ['driver_c'], bone: n, at: [0, 94, 8], to: [0, 218, 9], k: .82 }));
b.g('trou', 3); b.graft('ylem', 1, { from: ['core'], bone: 'core', at: [0, 112, 9], to: [0, 218, 15], k: 1.45 }); b.g('body');
for (let i = 0; i < 7; i++) { X('chest', -4, 202 + i * 6.4, -21, 8, 5, 6, K, { taper: .8 }); }

// ------------------------------------------------------------------ cou et tete : le masque d'avant sa premiere mort, une couronne, un nimbe
X('neck', -7, 244, -7, 14, 16, 14, D, { art: 'rib' }); for (let i = 0; i < 2; i++) b.ring('neck', [0, 248 + i * 5, 0], 11 - i * 1.6, 12, 6, 4, 3.4, i ? K : P, { R0: rx(90) }); for (const [s] of S2) b.seg('neck', [s * 9, 246, 4], [s * 22, 268, -8], 14, 4, P, { ref: [0, 0, 1], taper: .3, art: 'trim' });
b.graft('ylem', 1, { from: ['head'], bone: n => n === 'jawd' ? 'jawd' : 'head', at: [0, 139, 0], to: [0, 258, 2], k: 1.75 });
b.g('jeune', 1, 2, 4); for (let i = 0; i < 7; i++) { const a = (i - 3) * 24; b.flame('head', [sin(a) * 10, 290, -4], [sin(a) * .8, 1, -.2], 30 + 10 * (i % 2 === 1), 11, i % 3); } b.g('body');

// ------------------------------------------------------------------ epaules et bras. A sa droite Vaelkor : metal noir, corium. A sa gauche Donar : cuivre, bobines, foudre
limb('arm_%', [48, 238, -2], [62, 186, -4], 19, 16, { span: [.3, .9] }); limb('fore_%', [62, 184, -4], [68, 136, 2], 16, 13, { span: [.04, .86] });
for (const [s, q, m, h] of [[-1, 'r', M, HUE[0]], [1, 'l', 'brass', HUE[1]]]) {
  const V = (x, y, z) => [s * x, y, z];
  for (let i = 0; i < 4; i++) { const g = -26 - i * 17, o = V(44 + i * 1.5, 250 - i * 7, -2), d = [s * cos(g), sin(g), 0]; b.seg('arm_' + q, o, add(o, mul(d, 25 - i * 2)), 33 - i * 3, 5, i % 2 ? P : m, { ref: [0, 1, .001], taper: .86, art: 'trim', hue: h }); b.seg('arm_' + q, add(o, mul(d, 23 - i * 2)), add(o, mul(d, 27 - i * 2)), 31 - i * 3, 6, K, { ref: [0, 1, .001] }); }
  b.seg('fore_' + q, V(68, 178, -6), V(84, 206, -20), 7, 13, P, { ref: [0, 0, 1], taper: .1, art: 'trim' }); b.seg('fore_' + q, V(62, 186, -12), V(66, 204, -28), 7, 6, K, { taper: .08 });
  X('hand_' + q, s > 0 ? 61 : -76, 116, -5, 15, 17, 17, P, { art: 'trim' }); X('hand_' + q, s > 0 ? 75 : -78, 118, -4, 3, 13, 15, K); for (let i = 0; i < 4; i++) { const z = -3 + i * 4.4; b.seg('hand_' + q, V(75, 119, z), V(77, 109, z), 4, 4, D, { ov: .6 }); b.seg('hand_' + q, V(77, 109, z), V(65, 104, z), 3.6, 3.8, K, { ov: .6, taper: .6 }); } b.seg('hand_' + q, V(62, 124, 11), V(66, 108, 15), 4.6, 4.6, D, { taper: .7 });
}
b.g('feu', 1, 2, 3); for (let i = 0; i < 4; i++) { b.flame('arm_r', [-60 - i * 5, 252 - i * 3, -4 - i * 3], [-.5 - i * .14, 1, -.35], 40 - i * 5, 17, i % 3); b.flame('fore_r', [-70, 176 - i * 11, -8], [-.6, .7, -.6], 26, 11, i % 3, false); } b.g('body');
orage(() => { for (let i = 0; i < 5; i++) { const c = [63.6 + i * 1.1, 172 - i * 7.4, -2.6 + i * .8]; b.ring('fore_l', c, 13 - i * .5, 14, 6, 2.6, 2.6, i % 2 ? K : 'brass', { R0: rx(90) }); if (i < 4) b.ring('fore_l', add(c, [0, -3.7, 0]), 11.8 - i * .5, 12, 6, 1.4, 1.6, 'glow', { R0: rx(90), hue: HUE[1], tone: 1 }); }
b.graft('vaelkor', 3, { from: ['head'], bone: 'h0', at: [0, 58, 0], to: [-60, 243, 6], k: 1.9, R0: mm(rz(20), ry(-26)) }); b.graft('donar', 3, { from: ['head'], bone: 'h1', at: [0, 60, 0], to: [60, 243, 6], k: 1.8, R0: mm(rz(-20), ry(26)) });
for (const [bone, k0] of [['coil_l', 1], ['coil_r', 0]]) b.graft('donar', 3, { from: [bone], bone: 'arm_l', at: source('donar', 3).bones.find(x => x.n === bone).v, to: [50 + k0 * 14, 240, -16], k: .95, R0: rz(k0 ? -26 : -2) }); });

// ------------------------------------------------------------------ hanches : l'horloge d'Orlogar a la ceinture, Vesper dans la robe et les ailes de nuit
const c2 = [0, 160, 15]; orage(() => { b.ring('h2', c2, 13.6, 24, 4, 4, 4.4, K); b.ring('h2', c2, 16.4, 12, 3, 3.4, 2.4, K, { a0: 15 }); for (let i = 0; i < 8; i++) b.obox('h2', c2, rz(i * 45), -4.8, -11.6, -1.2, 9.6, 12, 2, M); for (let i = 0; i < 12; i++) b.obox('h2', c2, rz(i * 30), -.8, 8, 1, 1.6, 3, 1, 'glow', { hue: HUE[2], tone: 1 });
b.obox('hand1', [0, 160, 19], rz(-40), -1.1, -2, -.5, 2.2, 9.4, 1, 'glow', { hue: HUE[2] }); b.obox('hand2', [0, 160, 20.2], rz(70), -.8, -2.6, -.5, 1.6, 13, 1, K); b.quad('h2', [[-26, 186, 20], [26, 186, 20], [26, 134, 20], [-26, 134, 20]], 'halo', 26, 26);
b.graft('orlogar', 3, { from: ['gear_big'], not: ['gear_small'], bone: 'gear', at: [0, 53, -7.5], to: [0, 272, -27], k: 2.0 }); });
b.g('boucle', 4); b.ring('h2', c2, 9, 12, 5.2, 4, 4, K); b.ring('h2', c2, 5, 8, 4.2, 2.4, 3, 'glow', { tone: 1 }); for (const [s] of S2) b.seg('h2', [s * 9, 160, 16], [s * 25, 168, 10], 6, 3.4, K, { ref: [0, 0, 1], taper: .2 }); b.g('body');
aurore(() => { b.graft('vesper', 3, { from: ['mw0l', 'mw1l', 'mw0r', 'mw1r'], bone: n => n.endsWith('l') ? 'moth_l' : 'moth_r', at: [0, 42, -5], to: [0, 164, -14], k: 2.5, R0: rx(-10) }); b.graft('vesper', 3, { from: ['blade_l', 'blade_r'], bone: 'h3', at: [0, 27, 0], to: [0, 172, -18], k: 1.5, R0: mm(rz(0), rx(72)) }); b.graft('vesper', 3, { from: ['head'], bone: 'h3', at: [0, 52, 2], to: [-31, 150, 7], k: 1.5, R0: mm(ry(-44), rz(8)) }); });
const robe = { trim: 'gold', ramp: 'void' };
b.cloth('tab', 'hips', [[-11, 154, 20], [0, 153.6, 22], [11, 154, 20]], [20, 20, 20, 20, 19], { out: [0, 0, 1], torn: 8, trim: 'gold', ramp: 'rose' }); b.cloth('trn', 'hips', [[-22, 160, -11], [-11, 160.6, -14.6], [0, 161, -16], [11, 160.6, -14.6], [22, 160, -11]], [24, 24, 24, 24, 24, 22], { spread: .5, torn: 12, ...robe });
for (const [s, q] of S2) b.cloth('sid' + q, 'hips', [[s * 17, 159, 13], [s * 24, 159, 5], [s * 25, 159, -6]], [21, 21, 21, 20], { out: [s, 0, .3], spread: .35, torn: 10, sd: 20 + s, trim: 'gold', ramp: 'rose' });
b.cloth('cap', 'chest', [[-34, 244, -19], [-17, 246, -21], [0, 247, -22], [17, 246, -21], [34, 244, -19]], [30, 30, 30, 30, 28], { spread: .35, torn: 26, trim: 'gold', ramp: 'navy' });

// ------------------------------------------------------------------ dos : les ailes d'Uriel, la roue des six astres
aurore(() => b.graft('uriel', 4, { from: ['chest'], at: [0, 78, -6], to: [0, 228, -24], k: 2.5, R0: rx(-6), groups: g => /^w[ABC]$/.test(g), bone: n => { const m = /^w([ABC]).*?([LR])/.exec(n); return m ? `w${m[1]}_${m[2].toLowerCase()}` : 'chest'; } }));
for (const [nom, formes, sans] of [['roue', [1, 2], []], ['roue3', [3], [3, 4, 5]], ['roue4', [4], [0, 1, 2]]]) { b.g(nom, ...formes); b.graft('ylem', 1, { from: ['wheel'], not: sans.map(i => 'orb' + i), bone: 'wheel', at: [0, 142, -30], to: [0, 262, -38], k: 1.5 }); } b.g('body'); // chaque moitie n'a plus que ses trois astres
aurore(() => b.graft('uriel', 4, { from: ['head'], bone: 'h5', at: [0, 94, -9], to: [0, 276, -14], k: 1.35, groups: g => g === 'halA' }));
b.g('stele', 3); for (const [, q] of S2) for (let i = 0; i < 3; i++) b.graft('ylem', 1, { from: ['shard_' + q + i], bone: 'chest', at: [0, 122, -30], to: [0, 236, -40], k: 1.5 }); b.g('body'); // sans ailes, Orage a repris les six monolithes de sa premiere vie
// ------------------------------------------------------------------ armes : Axis entiere, le marteau de Donar
orage(() => { b.graft('ylem', 1, { from: ['axis'], bone: 'axis', at: [-41, 64, 3], to: [-69, 116, 6], k: 1.6 }); b.graft('donar', 3, { from: ['hammer'], bone: 'hammer', at: source('donar', 3).bones.find(x => x.n === 'hammer').v, to: [69, 116, 6], k: 2.0 }); });
b.g('dagues', 4); for (const [n, os, x] of [['blade_r', 'axis', -69], ['blade_l', 'hammer', 69]]) b.graft('vesper', 3, { from: [n], bone: os, at: source('vesper', 3).bones.find(q => q.n === n).v, to: [x, 116, 6], k: 3.6 }); b.g('body');
// ------------------------------------------------------------------ deuxieme forme : il brule
b.g('fin', 2); for (let i = 0; i < 5; i++) { b.flame('chest', [(i - 2) * 19, 246, -12], [(i - 2) * .16, 1, -.3], 58, 26, i % 3); b.flame('head', [(i - 2) * 7, 296, -6], [(i - 2) * .3, 1, -.2], 64 - Math.abs(i - 2) * 10, 20, i % 3); } for (const [s, q] of S2) { b.flame('fore_' + q, [s * 70, 172, -6], [s * .5, .8, -.5], 50, 22, 1); b.flame('kne_' + q, [s * 27, 96, 8], [s * .3, 1, -.3], 46, 18, 2); } b.quad('core', [[-80, 298, 20], [80, 298, 20], [80, 138, 20], [-80, 138, 20]], 'halo', 60, 60); b.g('body');

// ------------------------------------------------------------------ les deux moities : la fente d'ou l'autre est parti
b.g('plaie', 3, 4); [[3, 250], [-4, 238], [4, 200], [-3, 190], [2, 170]].forEach((p, i, l) => { if (i) b.seg('chest', [l[i - 1][0], l[i - 1][1], i === 2 ? 26 : 15], [p[0], p[1], i === 2 ? 26 : 15], 3.4, 2.6, 'glow', { ref: [0, 0, 1], tone: 1, taper: i === 4 ? .1 : 1 }); }); for (let i = 0; i < 4; i++) b.flame('chest', [i % 2 ? 4 : -4, 246 - i * 17, 16], [i % 2 ? .9 : -.9, .7, .5], 26, 9, i % 3, false); b.g('body');

module.exports = { b, LIT };
require('./ylem_titan_poses.js');
b.bake(); if (process.env.VOIR !== 'seul') b.save(); else console.log(b.boxes.length, 'boites', b.quads.length, 'faces', b.names.length, 'os', 'atlas', b.T);
if (process.argv[2]) {
  const s = (ph, cam, o = {}) => b.shot({ ph, cam, lit: LIT[ph - 1], fov: 44, at: [0, 10.4, 0], w: 560, h: 620, ...o }), Q = (process.env.POSES || '').split(',').filter(Boolean).map(x => x.split(':'));
  if (Q.length) { const l = Q.map(([c, t]) => s(+(process.env.FORME || 1), [15, 12, 38], { clip: c, t: +t, w: 330, h: 330, fov: 54 })), r = []; while (l.length % 4) l.push(l[0]); for (let i = 0; i < l.length; i += 4) r.push(l.slice(i, i + 4)); board(r, process.argv[2] + '/titan_poses.png'); }
  else board([[s(1, [7, 11, 32]), s(2, [-7, 6, 32])], [s(3, [7, 11, 32]), s(4, [-7, 11, 32])]], process.argv[2] + '/titan.png');
}
