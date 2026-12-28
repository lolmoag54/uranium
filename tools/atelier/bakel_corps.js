// Corps et animations de Bakel, le Colosse de plastique fondu. node tools/atelier/bakel_corps.js [dossier d'apercus]
// Une presse a injecter qui a appris a marcher : jambes de resine, moule ouvert dans le dos, presse au-dessus de la tete, vis d'extrusion au bras gauche.
// Sa main droite est un outil qu'il remoule : masse (os maul) ou lame (os blade). Numeros d'attaque = UraniumBakel.java ; ordre des animations = Kind BAKEL dans UraniumForge.java.
const { Boss, board, add, mul, sub, mm, rx, ry, rz, unit, rad } = require('./forge.js');
const TH = [
  { glow: ['c2470a', 'ffb43c', 'fff4c8'] },                                                                                                   // 1 : resine chaude, bakelite et creme
  { glow: ['b8143c', 'ff4f6a', 'ffe0c8'], mode: 'crack', amount: .8, swap: { cream: 'cherry', teal: 'cream', amber: 'bake', bake: 'char' } },   // 2 : il durcit en armes, la chaleur sort par les fentes
  { glow: ['ff7a1e', 'fff0c0', 'ffffff'], mode: 'crack', amount: 1.5, swap: { cream: 'char', bake: 'char', teal: 'amber', iron: 'black', amber: 'amber' } }, // 3 : la fusion : carbonise dehors, blanc dedans
];
const LIT = [[[.35, .62, .70], [.64, .54, .38], [.56, .54, .54], [.32, .24, .18], [1.0, .66, .28]], [[-.30, .62, .72], [.60, .44, .42], [.54, .46, .50], [.36, .18, .20], [1.3, .36, .40]], [[0, .42, .91], [.62, .50, .36], [.54, .46, .42], [.58, .30, .12], [1.6, .9, .35]]];

const b = new Boss('bakel', TH, 1.5), S2 = [[1, 'l'], [-1, 'r']], sin = a => Math.sin(a * rad), cos = a => Math.cos(a * rad), H2 = (i, j = 0) => { const v = Math.sin(i * 127.1 + j * 311.7) * 43758.5453; return v - Math.floor(v); };
// ------------------------------------------------------------------ squelette
b.bone('bakel', null, [0, 0, 0]); b.bone('puddle', 'bakel', [0, 0, 0]); b.bone('hips', 'bakel', [0, 48, 0]); b.bone('torso', 'hips', [0, 54, 0]); b.bone('chest', 'torso', [0, 66, 0]); b.bone('neck', 'chest', [0, 90, 2]); b.bone('head', 'neck', [0, 94, 3]); b.bone('jaw', 'head', [0, 96, 4]);
b.bone('core', 'chest', [0, 76, 12]); b.bone('press', 'chest', [0, 88, -14]); b.bone('ram', 'press', [0, 112, -2]);
for (const [s, q] of S2) {
  b.bone('leg_' + q, 'hips', [s * 12, 46, 0]); b.bone('knee_' + q, 'leg_' + q, [s * 14, 25, 1]); b.bone('foot_' + q, 'knee_' + q, [s * 15, 7, 0]);
  b.bone('shell_' + q, 'chest', [s * 13, 78, -17]); b.bone('arm_' + q, 'chest', [s * 28, 86, 0]); b.bone('fore_' + q, 'arm_' + q, [s * 33, 63, 0]); b.bone('hand_' + q, 'fore_' + q, [s * 35, 41, 0]);
  b.bone('arx_' + q, 'chest', [s * 17, 84, -12]); b.bone('frx_' + q, 'arx_' + q, [s * 40, 96, -16]); b.bone('hnx_' + q, 'frx_' + q, [s * 58, 82, -4]); b.bone('rack_' + q, 'chest', [s * 10, 82, -20]);
}
b.bone('fin_r', 'hand_r', [-35, 36, 2]); b.bone('maul', 'hand_r', [-35, 36, 2]); b.bone('blade', 'hand_r', [-35, 36, 2]); b.bone('screw', 'fore_l', [33.5, 50, 0]);

const A = 'amber', B = 'bake', C = 'cream', T = 'teal', I = 'iron', K = 'brass', X = (...a) => b.box(...a), D = (...a) => b.two(...a);
/** Coulure : un filet qui s'affine et sa goutte. */
const drip = (n, p, L, w = 2.4, m = A) => { b.seg(n, p, add(p, [0, -L, 0]), w, w, m, { taper: .45, art: 'melt', ov: .6 }); const e = add(p, [0, -L - w * .5, 0]); X(n, e[0] - w * .45, e[1] - w * .5, e[2] - w * .45, w * .9, w, w * .9, m, { art: 'melt' }); };
/** Masse arrondie : trois boites croisees. */
const lump = (n, c, w, h, d, m, k = {}) => { X(n, c[0] - w / 2, c[1] - h * .36, c[2] - d * .40, w, h * .72, d * .80, m, k); X(n, c[0] - w * .40, c[1] - h / 2, c[2] - d * .38, w * .80, h, d * .76, m, k); X(n, c[0] - w * .38, c[1] - h * .34, c[2] - d / 2, w * .76, h * .68, d, m, k); };

// ------------------------------------------------------------------ flaque (il s'y fond) : invisible au repos
for (let i = 0; i < 9; i++) { const a = i * 40, r = i === 8 ? 0 : 19 + 5 * H2(i, 2); X('puddle', sin(a) * r - 13, .2 + (i % 3) * .3, cos(a) * r - 13, 26, 2.4 + (i % 2) * .8, 26, A, { rot: [0, a + 20 * H2(i), 0], art: 'melt' }); }
for (let i = 0; i < 7; i++) lump('puddle', [sin(i * 51) * (8 + 9 * H2(i, 7)), 3, cos(i * 51) * (8 + 9 * H2(i, 7))], 7 + 4 * H2(i, 3), 5 + 5 * H2(i, 4), 7 + 4 * H2(i, 5), A, { art: 'melt' });

// ------------------------------------------------------------------ jambes : piliers de resine qui s'etalent au sol, coques creme boulonnees, brides de fer
for (const [s, q] of S2) {
  lump('leg_' + q, [s * 13, 37, 0], 17, 25, 17, A, {}); X('leg_' + q, s * 13 - 7.5, 30, 6.4, 15, 15, 4.4, C, { art: 'seam', rot: [-6, 0, 0] }); X('leg_' + q, s * 13 - 9.4, 41, -8.6, 18.8, 3, 17.4, I); X('leg_' + q, s * 22 - 2, 39, -4, 4, 7, 8, K, { art: 'rib' });
  lump('knee_' + q, [s * 14.5, 15, .5], 16, 24, 16, A, { art: 'melt' }); X('knee_' + q, s * 14.5 - 8, 9, 5.8, 16, 17, 4.6, B, { art: 'trim' }); X('knee_' + q, s * 14.5 - 6, 21, 8, 12, 9, 4.6, C, { taper: [.7, 1], art: 'seam' }); b.seg('knee_' + q, [s * 14.5, 27, 11], [s * 14.5, 33, 17], 5, 4, B, { taper: .2 });
  X('knee_' + q, s * 14.5 - 9.4, 6.4, -8.4, 18.8, 2.6, 18, I); b.seg('knee_' + q, [s * 22, 8, -5], [s * 21, 24, -6], 2.6, 2.6, K); b.seg('leg_' + q, [s * 22, 28, -6], [s * 21, 42, -7], 3.4, 3.4, I);
  X('foot_' + q, s * 15 - 9.5, 0, -8, 19, 7, 22, A, { art: 'melt', taper: .86 }); X('foot_' + q, s * 15 - 7, 3, 7, 14, 6, 9, B, { art: 'trim', taper: [.8, .6] }); for (let i = 0; i < 5; i++) { const a = -70 + i * 35; X('foot_' + q, s * 15 + sin(a) * 11 - 4.4, 0, 3 + cos(a) * 12 - 4, 8.8, 2 + 2 * H2(i, s), 8, A, { art: 'melt', rot: [0, a, 0] }); }
  drip('leg_' + q, [s * 20, 31, 5], 6, 2.4); drip('leg_' + q, [s * 7, 30, 7], 8, 2);
}
// ------------------------------------------------------------------ bassin et ventre : ceinture de presse, resine qui pend
X('hips', -16, 44, -9, 32, 10, 18, I, { art: 'trim', trim: 'brass' }); X('hips', -17.4, 51.4, -10, 34.8, 3, 20, K); lump('hips', [0, 45, 4], 14, 13, 14, B, {}); b.ring('hips', [0, 47, 11.8], 5.2, 10, 3.6, 1.8, 2.4, K); X('hips', -3, 44, 11, 6, 6, 1.8, 'glow'); D('hips', 14, 42, -7, 6, 12, 14, C, { rot: [0, 0, 12], art: 'seam' });
for (let i = 0; i < 6; i++) drip('hips', [-12.5 + i * 5, 44, 8 + (i % 2)], 4 + 9 * H2(i, 9), 2 + H2(i, 4));
lump('torso', [0, 60, 0], 27, 17, 20, A, { art: 'melt' }); for (let i = 0; i < 3; i++) { X('torso', -14.4 + i * .5, 54.6 + i * 4.4, 4.4, 28.8 - i, 2, 7, I, { art: 'rib' }); } D('torso', 9.6, 54, -8, 5, 15, 14, B, { rot: [0, 0, 6], art: 'trim' }); b.segs('torso', [12, 53, 7], [14, 70, 8], 3, 3, K);

// ------------------------------------------------------------------ poitrine : cuve a hublot, plastron de bakelite marbree
lump('chest', [0, 78, -1], 44, 27, 26, A, {}); X('chest', -21, 83, -12, 42, 9, 22, B, { art: 'trim', taper: [.86, .8] });
D('chest', 9.4, 68, 9, 13, 18, 5.4, B, { rot: [-5, 9, -5], art: 'trim' }); D('chest', 11, 71, 12.6, 9, 11, 3, C, { rot: [-5, 9, -5], art: 'seam' }); D('chest', 7.2, 87, 7, 14, 4.4, 5, C, { rot: [-14, 6, -7] });
b.ring('core', [0, 76, 13], 9.2, 14, 4.6, 3.2, 5, I); b.ring('core', [0, 76, 15.2], 9.2, 7, 2, 2, 2.4, K, { a0: 12 }); b.ring('core', [0, 76, 15], 7.2, 12, 4, 1, 2, 'glow', { tone: 1 }); X('core', -6.4, 69.6, 10.6, 12.8, 12.8, 3, 'glow'); X('core', -.9, 69, 14.6, 1.8, 14, 1.6, I); X('core', -7, 75.1, 14.4, 14, 1.8, 1.6, I); b.quad('core', [[-15, 91, 17], [15, 91, 17], [15, 61, 17], [-15, 61, 17]], 'halo', 22, 22);
for (let i = 0; i < 3; i++) drip('core', [-4 + i * 4, 67.6, 14.4], 5 + 5 * H2(i, 11), 2.2); for (let i = 0; i < 5; i++) drip('chest', [-19 + i * 9.4, 67, 8 - Math.abs(i - 2) * 1.4], 3 + 8 * H2(i, 21), 2.6);
D('chest', 19, 70, -10, 5, 10, 16, I, { art: 'vent' });
// des objets pris dans la resine : tout ce qu'il a moule
X('chest', -20.4, 72, 7, 5, 5, 5, T, { rot: [20, 30, 10] }); b.ring('chest', [19, 74, 8.6], 3, 7, 2.6, 1.2, 1.4, 'cherry', { R0: ry(30) }); X('chest', -15, 68, 10.6, 3.4, 7, 2, 'cherry', { rot: [0, 10, 30] });

// ------------------------------------------------------------------ epaules : dome de bakelite a droite, tremie de granules a gauche
D('chest', 20, 82, -8, 11, 12, 17, A, { taper: .8 });
lump('arm_r', [-31, 88, 0], 22, 19, 23, B, { art: 'trim' }); X('arm_r', -42, 80, -12, 22, 3, 24, K, { rot: [0, 0, 8] }); X('arm_r', -38, 95, -8, 13, 5, 16, C, { rot: [0, 0, 14], art: 'seam', taper: .8 }); for (let i = 0; i < 3; i++) b.seg('arm_r', [-34 - i * 2, 95 - i * 3, -6 + i * 6], [-43 - i * 3, 106 - i * 5, -8 + i * 7], 5, 5, C, { taper: .12 });
lump('arm_l', [31, 86, 0], 20, 15, 21, B, { art: 'trim' }); { const c = [31, 97, 0], hop = (y, r, h) => { for (let i = 0; i < 4; i++) { const m = ry(i * 90); b.obox('arm_l', c, mm(m, rx(0)), -r, y, r - 1.6, r * 2, h, 2.4, i % 2 ? I : T, { art: i % 2 ? 'plain' : 'trim' }); } }; hop(-5, 7, 6); hop(1, 9.6, 6); hop(7, 12, 5); X('arm_l', 18, 104, -13, 26, 2, 26, K, { faces: 'FKLRB' }); X('arm_l', 20.6, 103.4, -10.6, 20.8, 1.4, 21.2, 'black');
  const P = ['ffb43c', 'ff4f6a', '4fe0d0', 'fff0c0', 'ff8a2a']; for (let i = 0; i < 26; i++) { const x = 22 + 18 * H2(i, 1), z = -9 + 18 * H2(i, 2), r = Math.hypot(x - 31, z) / 12; X('arm_l', x - 1.7, 104 + 4.4 * (1 - r) + H2(i, 3), z - 1.7, 3.4, 3, 3.4, ['cream', 'cherry', 'teal', 'amber', 'cream'][i % 5], { rot: [90 * H2(i, 5), 90 * H2(i, 6), 0] }); } }

// ------------------------------------------------------------------ bras droit : resine nue, os de fer, main
lump('arm_r', [-31.5, 73, 0], 15, 24, 15, A, { art: 'melt' }); X('arm_r', -40, 68, -5, 3, 14, 10, I, { art: 'rib' }); drip('arm_r', [-28, 64, 6], 7, 2.6); drip('arm_r', [-35, 63, -5], 5, 2.4);
lump('fore_r', [-34, 52, 0], 18, 26, 18, A, {}); X('fore_r', -43.6, 44, -7, 5, 17, 14, C, { art: 'seam' }); X('fore_r', -41, 45, 7, 14, 15, 4.4, B, { art: 'trim' }); X('fore_r', -44.4, 59, -10, 20.6, 3, 20, I); X('fore_r', -44, 41, -9.6, 20, 2.6, 19.4, K); for (let i = 0; i < 4; i++) drip('fore_r', [-42 + i * 5, 41, 8 - (i % 2) * 15], 4 + 6 * H2(i, 31), 2.4);
lump('hand_r', [-35, 36, 1], 15, 12, 15, A, { art: 'melt' }); X('hand_r', -42, 36, -5, 14, 4, 13, B); for (let i = 0; i < 4; i++) X('fin_r', -41.6 + i * 3.6, 28.6, 5, 3, 9, 4, i % 2 ? C : B, { rot: [28, 0, 0] });

// masse : bloc de creme coule autour d'un bati de fer (vers l'avant, +z)
{ const o = [-35, 36, 2], P = (x, y, z) => add(o, [x, y, z]), Z = [0, 0, 1, 1, 0, 0, 0, 1, 0], O = (...a) => b.obox('maul', o, Z, ...a);
  b.seg('maul', P(0, 0, -12), P(0, 0, 34), 6, 6, I, { art: 'rib' }); b.seg('maul', P(0, 0, -16), P(0, 0, -11), 8, 8, K); b.seg('maul', P(0, 0, 6), P(0, 0, 11), 8.6, 8.6, A, { art: 'melt' });
  X('maul', o[0] - 11, o[1] - 15, o[2] + 32, 22, 30, 20, C, { art: 'seam' }); X('maul', o[0] - 12.4, o[1] - 17.4, o[2] + 30.6, 24.8, 5, 22.8, I, { art: 'trim', trim: 'brass' }); X('maul', o[0] - 12.4, o[1] + 12.4, o[2] + 30.6, 24.8, 5, 22.8, I, { art: 'trim', trim: 'brass' }); X('maul', o[0] - 9.4, o[1] - 21, o[2] + 33.6, 18.8, 4.4, 16.8, B, { art: 'trim' }); X('maul', o[0] - 9.4, o[1] + 16.8, o[2] + 33.6, 18.8, 4.4, 16.8, B, { art: 'trim' });
  D('maul', 0, 0, 0, .1, .1, .1, C); X('maul', o[0] - 12, o[1] - 5, o[2] + 37, 24, 10, 10, K, { art: 'vent' }); X('maul', o[0] - 5, o[1] - 5, o[2] + 51, 10, 10, 3, 'glow'); b.ring('maul', P(0, 0, 53), 6.4, 9, 4.6, 2.2, 3, I); for (let i = 0; i < 6; i++) drip('maul', P(-9 + i * 3.6, -15, 34 + 15 * H2(i, 41)), 4 + 6 * H2(i, 42), 2.4); }
// lame : polymere tire a chaud, fil translucide, coeur en fusion
{ const o = [-35, 36, 2], P = (x, y, z) => add(o, [x, y, z]), Z = [0, 0, 1, 1, 0, 0, 0, 1, 0], O = (...a) => b.obox('blade', o, Z, ...a);
  b.seg('blade', P(0, 0, -6), P(0, 0, 12), 7, 7, A, { art: 'melt' }); X('blade', o[0] - 3, o[1] - 13, o[2] + 9, 6, 26, 6, I, { art: 'trim', trim: 'brass' }); X('blade', o[0] - 4, o[1] - 5, o[2] + 7, 8, 10, 10, K);
  O(-9, 14, -1.8, 18, 30, 3.6, 'blade', { core: 4, ramp: 'cream', taper: [.92, 1] }); O(-8.2, 44, -1.6, 16.4, 28, 3.2, 'blade', { core: 3.4, ramp: 'cream', taper: [.84, 1] }); O(-6.8, 72, -1.4, 13.6, 22, 2.8, 'blade', { core: 2.6, ramp: 'cream', taper: [.05, 1] });
  for (let i = 0; i < 4; i++) b.seg('blade', P(0, -8, 22 + i * 13), P(0, -15 - (i % 2) * 3, 17 + i * 13), 3, 6, B, { ref: [0, 0, 1], taper: .15 }); for (let i = 0; i < 5; i++) drip('blade', P(0, -8, 24 + i * 11), 3 + 6 * H2(i, 51), 2.2); }

// ------------------------------------------------------------------ bras gauche : fourreau d'extrusion, colliers chauffants, vis visible, buse
lump('arm_l', [31.5, 73, 0], 14, 22, 14, A, { art: 'melt' }); X('arm_l', 37, 68, -5, 3, 14, 10, I, { art: 'rib' });
for (let i = 0; i < 8; i++) { const a = i * 45; if (i === 2 || i === 1) continue; b.obox('fore_l', [34, 48, 0], ry(a), -4, -14, 7.2, 8, 30, 2.6, i % 2 ? I : B, { art: i % 2 ? 'plain' : 'trim' }); }
for (let i = 0; i < 4; i++) for (let j = 0; j < 8; j++) b.obox('fore_l', [34, 37 + i * 8, 0], ry(j * 45), -4.6, -1.6, 7.8, 9.2, 3.2, 3, K, { art: i % 2 ? 'rib' : 'plain' }); X('fore_l', 29, 36, -5, 10, 26, 10, 'glow'); X('fore_l', 42, 56, -4, 4.4, 9, 8, T, { art: 'vent' }); b.seg('fore_l', [28, 62, -9], [28, 38, -10], 2.4, 2.4, 'cherry'); b.seg('fore_l', [40, 62, -9], [40, 38, -10], 2.4, 2.4, T);
for (let i = 0; i < 10; i++) b.obox('screw', [34, 36 + i * 2.7, 0], mm(ry(i * 48), rz(14)), -6.4, -.8, -2.6, 12.8, 1.6, 5.2, I);
for (let j = 0; j < 8; j++) { b.obox('hand_l', [35, 33, 0], ry(j * 45), -3.6, -2, 6, 7.2, 7, 2.6, j % 2 ? I : K); b.obox('hand_l', [35, 26, 0], ry(j * 45), -2.4, -1, 3.6, 4.8, 6.6, 2.4, I, { taper: 1.3 }); } X('hand_l', 32.6, 23.6, -2.4, 4.8, 9, 4.8, 'glow', { tone: 1 }); drip('hand_l', [35, 24, 0], 6, 3.2); b.ring('hand_l', [35, 25, 0], 5.2, 9, 3.8, 1.4, 1.4, 'glow', { R0: rx(90), tone: 1 });

// ------------------------------------------------------------------ dos : les deux coquilles du moule, tirants, conduites de refroidissement
for (const [s, q] of S2) {
  const n = 'shell_' + q, x0 = s > 0 ? 13 : -45; X(n, x0, 52, -25, 32, 54, 8, I, { art: 'trim', trim: 'brass' }); X(n, x0 - 1.4, 50, -26, 34.8, 4, 10, K); X(n, x0 - 1.4, 104, -26, 34.8, 4, 10, K); X(n, x0 + 3, 56, -18, 26, 46, 1.6, B, {});
  const m = s * 29; X(n, m - 6, 84, -17, 12, 13, 1.6, 'glow'); X(n, m - 9, 66, -17, 18, 18, 1.6, 'glow'); X(n, m - 8, 57, -17, 6, 10, 1.6, 'glow'); X(n, m + 2, 57, -17, 6, 10, 1.6, 'glow'); X(n, m - 6.6, 72, -16.6, 13.2, 9, 1.4, B); // empreinte d'un bonhomme : c'est de la que tout sort
  for (let i = 0; i < 4; i++) b.seg(n, [x0 + 4, 60 + i * 12, -27], [x0 + 28, 60 + i * 12, -27], 3, 3, i % 2 ? T : 'cherry'); b.segs; b.seg(n, [x0 + 28, 58, -28], [x0 + 28, 98, -28], 3.4, 3.4, K); for (const [u, v] of [[3, 55], [27, 55], [3, 101], [27, 101]]) b.seg(n, [x0 + u + 1, v, -30], [x0 + u + 1, v, -14], 4.4, 4.4, K, { ref: [0, 1, 0] });
  for (let i = 0; i < 4; i++) drip(n, [x0 + 5 + i * 7, 52, -19 - (i % 2) * 4], 5 + 10 * H2(i, 60 + s), 2.8);
}
// ------------------------------------------------------------------ presse : deux colonnes, traverse, plateau qui descend
b.segs('press', [12, 84, -13], [12, 126, -13], 6, 6, 'silver', { art: 'rib' }); b.segs('press', [12, 84, -13], [12, 96, -13], 9, 9, I); X('press', -20, 122, -21, 40, 10, 16, I, { art: 'trim', trim: 'brass' }); X('press', -21.4, 130.6, -22, 42.8, 3, 18, K); X('press', -6, 132, -18, 12, 7, 10, T, { art: 'vent' }); D('press', 15, 132, -17, 5, 11, 8, B, { taper: .7, art: 'trim' }); X('press', -9, 124, -5.4, 18, 6, 1.6, C, { art: 'rune' });
X('ram', -18, 108, -21, 36, 6, 24, I, { art: 'trim', trim: 'brass' }); X('ram', -14, 104.6, -17, 28, 4, 18, B, { art: 'trim' }); X('ram', -4, 113, -16, 8, 12, 8, 'silver', { art: 'rib' }); D('ram', 8, 103.6, -9, 3, 2.4, 9, 'glow', { tone: 1 }); for (let i = 0; i < 5; i++) drip('ram', [-11 + i * 5.4, 105, -2 - (i % 2) * 5], 3 + 5 * H2(i, 71), 2.2);

// ------------------------------------------------------------------ tete : un masque de mannequin, a moitie fondu
lump('neck', [0, 91, 1], 13, 9, 12, A, { art: 'melt' }); b.ring('neck', [0, 91, 1], 7.6, 10, 5, 2.4, 3, I, { R0: rx(90) });
{ const h = 'head'; lump(h, [0, 101, 3], 15, 17, 16, A, {}); X(h, .2, 95, 6.6, 7.4, 15, 5.4, C, { art: 'plain', rot: [0, 9, 0] }); X(h, 1.4, 107, 4, 6.6, 4, 7.4, C, { rot: [-16, 9, 0] }); X(h, 6, 96, -1, 2.6, 12, 9, C, { taper: .85 }); X(h, .9, 99.4, 11.6, 2, 5.4, 1.6, C, { rot: [0, 9, 0] }); // le cote qui tient
  X(h, 2.4, 102.4, 11, 4, 2.4, 1.6, 'hole', { rot: [0, 9, -8] }); X(h, 3, 102.7, 11.8, 2.6, 1.6, 1, 'glow', { tone: 1, rot: [0, 9, -8] }); X(h, 1.8, 105.2, 11, 5.4, 1.4, 2, B, { rot: [0, 9, -14] });
  X(h, -7.6, 97, 6, 7.4, 11.6, 5, A, { art: 'melt', rot: [0, -9, 4] }); X(h, -6.8, 99.4, 10.2, 4.4, 4.6, 1.6, 'hole', { rot: [0, -9, 8] }); X(h, -6, 100.4, 11, 2.8, 2.8, 1, 'glow', { tone: 1, rot: [0, -9, 8] }); for (let i = 0; i < 4; i++) drip(h, [-7.4 + i * 2.2, 98.6 - i * .6, 9.6 + (i % 2)], 4 + 7 * H2(i, 81), 2.2); // le cote qui coule
  X(h, -1, 94, 10.4, 1.8, 19, 1.8, K); X(h, -1, 108, -4, 2, 6, 14, K); X(h, -8.4, 99, -6, 16.8, 3, 14, I); D(h, 7.6, 98, -4, 2.6, 6, 6, T, { art: 'vent' }); for (let i = 0; i < 5; i++) { const a = -50 + i * 25; b.seg(h, [sin(a) * 6, 108, -2], [sin(a) * 13, 114 + 4 * cos(a), -8], 3.4, 3.4, i % 2 ? B : C, { taper: .15 }); }
  X('jaw', -6, 92, 2, 12, 4.4, 9.4, B, { art: 'trim' }); X('jaw', -4.6, 95.6, 8.6, 9.2, 1.6, 2, 'glow'); for (let i = 0; i < 5; i++) X('jaw', -4.8 + i * 2.1, 95.2, 9.6, 1.4, 2.4, 1.4, C); for (let i = 0; i < 4; i++) drip('jaw', [-4.6 + i * 3, 92.4, 9], 4 + 7 * H2(i, 91), 2.2); }

// ------------------------------------------------------------------ nappes de resine qui pendent (le jeu les fait balancer)
b.cloth('apr', 'hips', [[-8, 44, 10.4], [0, 43.4, 11.6], [8, 44, 10.4]], [8, 8, 8, 7], { out: [0, 0, 1], ramp: 'amber', torn: 9, sd: 4 }); b.cloth('bak', 'hips', [[-12, 45, -9], [-4, 45, -10.4], [4, 45, -10.4], [12, 45, -9]], [10, 10, 9, 8], { ramp: 'bake', torn: 10, spread: .2, sd: 9 });
b.cloth('slv', 'fore_r', [[-42, 44, -8], [-35, 43, -9.4], [-28, 44, -8]], [7, 7, 6], { ramp: 'amber', torn: 7, sd: 14 });

// ------------------------------------------------------------------ forme 2 : un ratelier d'armes moulees lui pousse dans le dos
b.g('v2', 2, 3); for (const [s, q] of S2) [[62, 46, 0], [38, 54, 1], [14, 44, 2]].forEach(([a, L, k]) => { const n = 'rack_' + q, o = [s * 10, 82, -22 - k], d = unit([s * sin(a), cos(a), -.18]), p = add(o, mul(d, L * .34)), e = add(o, mul(d, L)); b.seg(n, o, p, 3.4, 3.4, I, { art: 'rib' }); if (k === 1) { b.seg(n, add(p, mul(d, L * .4)), add(e, mul(d, 4)), 12, 9, C, { art: 'seam' }); b.seg(n, p, add(p, mul(d, L * .4)), 3, 3, I); } else { b.seg(n, p, add(e, mul(d, 14)), 8, 2.6, 'blade', { core: 2.4, ramp: 'cream', taper: .08, ref: [0, 0, 1] }); b.seg(n, add(p, mul(d, -1)), add(p, mul(d, 2)), 12, 4, K, { ref: [0, 0, 1] }); } });
for (let i = 0; i < 4; i++) b.segs('fore_%', [40, 60 - i * 6, -7], [47 + i, 65 - i * 5, -15 + i], 4, 4, C, { taper: .1 }); b.segs('leg_%', [21, 38, 4], [30, 44, 7], 5, 5, C, { taper: .1 }); b.segs('leg_%', [21, 32, 4], [28, 34, 9], 4, 4, C, { taper: .1 });

// ------------------------------------------------------------------ forme 3 : deux bras de plus, une couronne de feu, la cuve deborde
b.g('v3', 3); for (const [s, q] of S2) {
  b.seg('arx_' + q, [s * 17, 84, -12], [s * 40, 96, -16], 9, 9, A, { art: 'melt', ov: 2 }); lump('frx_' + q, [s * 40, 96, -16], 12, 12, 12, B, { art: 'trim' }); b.seg('frx_' + q, [s * 40, 96, -16], [s * 58, 82, -4], 9, 9, A, { art: 'melt', ov: 1 }); b.seg('frx_' + q, [s * 45, 93, -13], [s * 55, 85, -6], 11, 6, B, { art: 'trim' }); lump('hnx_' + q, [s * 59, 81, -3], 11, 10, 11, A, { art: 'melt' }); for (let i = 0; i < 3; i++) { drip('arx_' + q, [s * (22 + i * 6), 84 + i * 3.4, -13], 6 + 6 * H2(i, s), 3); drip('frx_' + q, [s * (44 + i * 5), 88 - i * 4, -12 + i * 3], 5 + 6 * H2(i, s + 4), 2.6); }
  if (s > 0) { b.seg('hnx_l', [59, 80, 2], [59, 78, 14], 5, 5, I, { art: 'rib' }); b.seg('hnx_l', [59, 78, 12], [59, 74, 58], 12, 3, 'blade', { core: 3, ramp: 'cream', taper: .06, ref: [1, 0, 0] }); X('hnx_l', 57, 68, 11, 4, 20, 4, K); } else { b.seg('hnx_r', [-59, 80, 2], [-59, 76, 26], 5, 5, I, { art: 'rib' }); X('hnx_r', -67, 63, 24, 16, 25, 15, C, { art: 'seam' }); X('hnx_r', -68, 61, 23, 18, 4, 17, K); X('hnx_r', -68, 86, 23, 18, 4, 17, K); }
  b.flame('shell_' + q, [s * 29, 106, -21], [s * .2, 1, -.1], 30, 16, 1); b.flame('arm_' + q, [s * 32, 100, 0], [s * .5, 1, -.1], 26, 14, 2); }
for (let i = 0; i < 7; i++) { const a = (i - 3) * 24; b.flame('head', [sin(a) * 6, 109, 0], [sin(a), cos(a), -.2], 20 + 7 * (i % 2), 9, i % 3); } b.flame('core', [0, 70, 17], [0, -1, .15], 30, 14, 1); b.quad('core', [[-34, 110, 18], [34, 110, 18], [34, 42, 18], [-34, 42, 18]], 'halo', 34, 34); b.g('body');

// ================================================================== poses
const pair = (n, v) => ({ [n + '_l']: v, [n + '_r']: [v[0], -v[1], -v[2]] }), OFF = [.01, .01, .01], ON = [1, 1, 1], MAUL = { 'k:maul': ON, 'k:blade': OFF }, BLADE = { 'k:maul': OFF, 'k:blade': ON };
const REST = { 'k:puddle': OFF, 'k:head': [1.32, 1.32, 1.32], 'p:head': [0, 1, 3], ...MAUL, leg_l: [-8, 0, 7], knee_l: [12, 0, -4], foot_l: [-4, 0, -3], leg_r: [-2, 0, -7], knee_r: [8, 0, 4], foot_r: [-6, 0, 3], chest: [5, 0, 0], head: [-3, 0, 0], arm_l: [4, 0, 12], fore_l: [-16, 0, -6], arm_r: [8, 0, -13], fore_r: [-22, 0, 6], hand_r: [58, 0, 0], ...pair('shell', [0, 24, 0]), jaw: [6, 0, 0] };
const N = (o = {}) => ({ ...REST, ...o }), shut = k => pair('shell', [0, 24 - 24 * k, 0]), wide = k => pair('shell', [0, 24 + 22 * k, 0]);
/** Fondu : k = 0 debout, 1 = plus qu'une flaque. */
const pool = (k, o = {}) => N({ ...o, 'k:hips': [1 + .5 * k, Math.max(.02, 1 - .98 * k), 1 + .5 * k], 'p:hips': [0, -46 * k, 0], 'k:puddle': [.2 + 1.1 * k, .4 + .6 * k, .2 + 1.1 * k], ...(k > .97 ? { 'k:hips': OFF } : {}) });
const wave = (n, L, f) => Array.from({ length: n + 1 }, (_, i) => [L * i / n, f(Math.PI * 2 * i / n), 'io']);

b.clip('idle', 76, wave(8, 76, a => N({ 'p:hips': [0, -1.6 + 1.2 * Math.sin(a), 0], 'k:torso': [1 + .025 * Math.sin(a), 1 - .02 * Math.sin(a), 1 + .025 * Math.sin(a)], chest: [5 + 1.6 * Math.sin(a - .4), 1.4 * Math.cos(a), 0], head: [-3 - 2 * Math.sin(a - .8), 4 * Math.cos(a), 2 * Math.sin(a)], jaw: [7 + 5 * Math.sin(a * 2), 0, 0], arm_l: [4 + 2.6 * Math.sin(a - .5), 0, 12 + 1.6 * Math.sin(a)], arm_r: [8 + 2.4 * Math.sin(a - .7), 0, -13 - 1.6 * Math.sin(a)], 'p:ram': [0, 1.6 * Math.sin(a), 0] })), true);
b.clip('walk', 34, wave(8, 34, a => ({ leg_l: [-26 * Math.sin(a), 0, 0], leg_r: [26 * Math.sin(a), 0, 0], knee_l: [15 + 15 * Math.cos(a), 0, 0], knee_r: [15 - 15 * Math.cos(a), 0, 0], 'p:hips': [2.4 * Math.sin(a), 1.8 * Math.cos(a * 2) - 1, 0], hips: [3, 5 * Math.sin(a), 4 * Math.sin(a)], chest: [5, -8 * Math.sin(a), -3 * Math.sin(a)], arm_l: [16 * Math.sin(a), 0, 0], arm_r: [-12 * Math.sin(a), 0, 0], head: [-5, 3 * Math.sin(a), 0] })), true);
const aura = (n, k, L) => b.clip(n, L, wave(8, L, a => ({ ...Object.fromEntries(S2.flatMap(([s, q]) => [[`shell_${q}`, [0, s * 2.4 * k * Math.sin(a), 0]], [`rack_${q}`, [0, 0, -s * 3 * k * Math.sin(a + 1)]], [`arx_${q}`, [5 * k * Math.sin(a + s), s * 4 * k * Math.sin(a), s * 5 * k * Math.cos(a)]], [`frx_${q}`, [0, s * 6 * k * Math.sin(a + .8), 0]]])), 'k:core': [1 + .03 * k * Math.sin(a * 2), 1 + .03 * k * Math.sin(a * 2), 1] })), true); aura('aura_one', 1, 80); aura('aura_two', 1.5, 60); aura('aura_three', 2.2, 44);

// 1 : la masse : balayage a droite (14-19), retour (30-35), enclume a deux mains (54)
const R1 = N({ hips: [0, -26, 0], torso: [4, -22, 0], chest: [8, -34, 4], head: [0, 46, 0], arm_r: [-58, 0, -74], fore_r: [-16, 0, 0], hand_r: [10, 0, 0], arm_l: [-30, 0, 34], ...wide(.4), 'p:hips': [0, -5, 0] }), F1 = N({ torso: [12, 10, 0], chest: [16, 12, 4], head: [-8, -14, 0], arm_r: [-70, 6, -30], fore_r: [-6, 0, 0], hand_r: [14, 0, 0], arm_l: [10, 0, 40], 'p:hips': [0, -8, 4], leg_l: [-26, 0, 7], knee_l: [26, 0, -4] }), L1 = N({ hips: [0, 20, 0], torso: [10, 26, 0], chest: [12, 44, 0], head: [0, -52, 0], arm_r: [-74, 26, 18], fore_r: [-14, 0, 0], hand_r: [12, 0, 0], arm_l: [24, 0, 52], 'p:hips': [0, -7, 2] });
const UP = N({ torso: [-10, 0, 0], chest: [-16, 0, 0], head: [10, 0, 0], arm_r: [-176, 6, -4], fore_r: [-24, 0, 0], hand_r: [-10, 0, 0], arm_l: [-150, 0, 10], fore_l: [-40, 0, -10], ...wide(1), 'p:hips': [0, 2, -2], jaw: [26, 0, 0] }), DN = N({ hips: [10, 0, 0], torso: [22, 0, 0], chest: [30, 0, 0], head: [-30, 0, 0], arm_r: [-62, 8, -4], fore_r: [-8, 0, 0], hand_r: [34, 0, 0], arm_l: [-54, 0, 12], fore_l: [-20, 0, -10], leg_l: [-44, 0, 10], knee_l: [58, 0, 0], leg_r: [-8, 0, -10], knee_r: [40, 0, 0], foot_r: [-30, 0, 0], 'p:hips': [0, -13, 4], ...wide(.2) });
// angles trouves par calcul : l'arme balaie a hauteur de joueur (tete de la masse a 1-1,5 bloc du sol, jusqu'a 6 blocs ; pointe de la lame a 8,5 blocs)
Object.assign(R1, { arm_r: [-110, 11, -80], fore_r: [-1, 0, 0], hand_r: [75, -55, 0], chest: [34, -34, 4] }); Object.assign(F1, { arm_r: [-41, 5, -20], fore_r: [-45, 0, 0], hand_r: [90, -15, 0], chest: [12, 12, 4] }); Object.assign(L1, { arm_r: [-25, 0, -8], fore_r: [-50, 0, 0], hand_r: [73, -24, 0], chest: [12, 44, 0] }); Object.assign(DN, { arm_r: [-78, -5, -9], fore_r: [-9, 0, 0], hand_r: [24, 26, 0], chest: [30, 0, 0] });
b.clip('maul', 78, [[0, N()], [12, R1, 'i'], [15, F1, 'l'], [19, L1, 'o'], [27, { ...L1, chest: [10, 52, 0] }, 'i'], [31, F1, 'l'], [35, R1, 'o'], [47, UP, 'i'], [51, UP, 'i'], [55, DN, 'l'], [66, DN], [78, N()]]);
// 2 : la main se remoule en lame (0-14) ; fente (24-34), retour de lame (46-52)
const aim2 = N({ ...BLADE, hips: [0, -30, 0], torso: [4, -16, 0], chest: [10, -30, 0], head: [0, 44, 0], arm_r: [30, 0, -34], fore_r: [-104, 0, 0], hand_r: [-12, 0, 0], arm_l: [-70, -20, 16], fore_l: [-10, 0, 0], 'p:hips': [0, -10, -5], leg_l: [-34, 0, 9], knee_l: [44, 0, 0], leg_r: [12, 0, -9], knee_r: [26, 0, 0] }), stab = N({ ...BLADE, hips: [8, 14, 0], torso: [14, 16, 0], chest: [18, 26, 0], head: [-24, -40, 0], arm_r: [-78, 10, -10], fore_r: [-2, 0, 0], hand_r: [-6, 0, 0], arm_l: [44, 0, 40], 'p:hips': [0, -13, 8], leg_l: [-58, 0, 8], knee_l: [52, 0, 0], leg_r: [30, 0, -8], knee_r: [10, 0, 0] }), cut = N({ ...BLADE, hips: [0, -20, 0], torso: [6, -26, 0], chest: [8, -44, 0], head: [0, 50, 0], arm_r: [-64, 0, -84], fore_r: [-4, 0, 0], hand_r: [0, 0, 0], arm_l: [-10, 0, 60], 'p:hips': [0, -8, 2] });
const side = { ...stab, arm_r: [-20, 31, 34], fore_r: [-38, 0, 0], hand_r: [26, -23, 0], chest: [12, 26, 0] }; Object.assign(stab, { arm_r: [22, -22, -27], fore_r: [-42, 0, 0], hand_r: [-5, -35, 0], chest: [34, 26, 0] }); Object.assign(cut, { arm_r: [-78, 19, -81], fore_r: [-43, 0, 0], hand_r: [89, -60, 0], chest: [12, -44, 0] });
b.clip('lunge', 68, [[0, N()], [7, { ...aim2, ...MAUL, 'k:maul': [.4, .4, .3], 'k:blade': [.5, .5, .1] }], [13, aim2], [23, { ...aim2, 'p:hips': [0, -12, -9] }, 'i'], [26, stab, 'l'], [38, stab, 'i'], [44, side, 'i'], [47, { ...stab, chest: [18, -8, 0] }, 'l'], [50, cut, 'l'], [57, cut], [68, N()]]);
// 3 : il fond (0-22), flaque (22-52), jaillit (56)
b.clip('melt', 86, [[0, N(), 'i'], [10, pool(.35, { chest: [24, 0, 0], head: [30, 0, 0], ...pair('arm', [-20, 0, 40]) }), 'l'], [22, pool(1), 'l'], [54, pool(1), 'l'], [57, N({ ...UP, 'k:hips': [.7, 1.4, .7], 'k:puddle': [1.6, .3, 1.6], 'p:hips': [0, 12, 0] }), 'o'], [63, { ...DN, 'k:puddle': [1.2, .2, 1.2] }], [74, DN], [86, N()]]);
// 4 : la buse crache des paquets de resine (tirs a 18, 26, 34, 42, 50)
const gun = (k, y = 0) => N({ chest: [4 - 5 * k, 18 + y, 0], head: [0, -16 - y, 0], arm_l: [-94 - 8 * k, -10 + y * .4, 6], fore_l: [2 - 10 * k, 0, 0], 'p:hand_l': [0, 5 * k, 0], arm_r: [16, 0, -24], 'p:hips': [0, -5, -2 * k], ...wide(.3), 'p:ram': [0, -8 * k, 0] });
b.clip('spit', 74, [[0, N()], [13, gun(0, -14), 'i'], ...[18, 26, 34, 42, 50].flatMap((t, i) => [[t - 1, gun(0, -14 + i * 7), 'l'], [t + 1, gun(1, -14 + i * 7), 'o'], [t + 5, gun(0, -10 + i * 7)]]), [60, gun(0, 14)], [74, N()]]);
// 5 : le moule du dos se referme et s'ouvre (moulages a 34 et 58)
const crouch = N({ hips: [12, 0, 0], torso: [18, 0, 0], chest: [26, 0, 0], head: [16, 0, 0], ...pair('arm', [-40, -10, 22]), ...pair('fore', [-50, 0, 0]), hand_r: [50, 0, 0], 'p:hips': [0, -14, 0], leg_l: [-46, 0, 12], knee_l: [62, 0, 0], leg_r: [-46, 0, -12], knee_r: [62, 0, 0], foot_l: [-16, 0, 0], foot_r: [-16, 0, 0] });
b.clip('cast', 88, [[0, N()], [12, { ...crouch, ...wide(1) }, 'i'], [22, { ...crouch, ...shut(1), 'p:ram': [0, -10, 0] }, 'l'], [32, { ...crouch, ...shut(1), 'p:ram': [0, -14, 0] }, 'i'], [35, { ...crouch, ...wide(1.4), chest: [14, 0, 0] }, 'o'], [46, { ...crouch, ...shut(1) }, 'l'], [56, { ...crouch, ...shut(1), 'p:ram': [0, -14, 0] }, 'i'], [59, { ...crouch, ...wide(1.4), chest: [14, 0, 0] }, 'o'], [72, { ...crouch, ...wide(.6) }], [88, N()]]);
// 6 : la presse : il commande un plafond de fer ; quatre coups (52, 76, 98, 118), il tire le plateau vers le bas a chaque fois
const call = N({ torso: [-8, 0, 0], chest: [-14, 0, 0], head: [-18, 0, 0], ...pair('arm', [-160, 0, 26]), ...pair('fore', [-20, 0, 0]), hand_r: [0, 0, 0], 'p:ram': [0, 8, 0], ...wide(1.2), jaw: [30, 0, 0] }), pull = N({ hips: [6, 0, 0], torso: [16, 0, 0], chest: [22, 0, 0], head: [10, 0, 0], ...pair('arm', [-34, 0, 30]), ...pair('fore', [-70, 0, 0]), hand_r: [50, 0, 0], 'p:ram': [0, -14, 0], ...shut(.7), 'p:hips': [0, -12, 0], leg_l: [-34, 0, 10], knee_l: [50, 0, 0], leg_r: [-34, 0, -10], knee_r: [50, 0, 0], foot_l: [-16, 0, 0], foot_r: [-16, 0, 0] });
b.clip('press', 148, [[0, N()], [18, call], ...[52, 76, 98, 118].flatMap(t => [[t - 5, call, 'i'], [t, pull, 'l'], [t + 8, pull]]), [132, pull], [148, N()]]);
// 7 : toupie de lame (14 a 58)
b.clip('spin', 78, [[0, N()], [8, { ...R1, ...BLADE, bakel: [0, -40, 0] }], [14, { ...cut, bakel: [0, -60, 0], arm_l: [-20, 0, 84] }, 'l'], [58, { ...cut, bakel: [0, 1080, 0], arm_l: [-20, 0, 84] }, 'l'], [66, { ...cut, bakel: [0, 1130, 0] }, 'o'], [78, N({ bakel: [0, 1080, 0] })]]);
// 8 : il claque les deux coquilles du moule devant lui (14)
b.clip('clap', 42, [[0, N()], [10, N({ torso: [-8, 0, 0], chest: [-14, 0, 0], ...pair('arm', [-70, 0, 86]), hand_r: [0, 0, 0], ...wide(2), jaw: [30, 0, 0] }), 'i'], [14, N({ torso: [14, 0, 0], chest: [20, 0, 0], head: [-14, 0, 0], ...pair('arm', [-84, -24, 0]), hand_r: [0, 0, 0], ...shut(1), 'p:hips': [0, -8, 5] }), 'l'], [24, N({ torso: [14, 0, 0], chest: [20, 0, 0], ...pair('arm', [-80, -20, 4]), hand_r: [0, 0, 0], 'p:hips': [0, -8, 5] })], [42, N()]]);
// 9 : glissade de flaque
b.clip('ooze', 22, [[0, N(), 'i'], [5, pool(.85), 'l'], [14, pool(.9), 'l'], [22, N()]]);
// 10 : deuxieme forme : il se referme dans son moule, qui eclate a 46 ; il en sort arme
const inside = N({ torso: [30, 0, 0], chest: [30, 0, 0], head: [34, 0, 0], ...pair('arm', [-60, -30, 0]), ...pair('fore', [-100, 0, 0]), 'k:maul': OFF, ...pair('shell', [0, -6, 0]), 'p:ram': [0, -16, 0], 'p:hips': [0, -18, 0], leg_l: [-60, 0, 8], knee_l: [84, 0, 0], leg_r: [-60, 0, -8], knee_r: [84, 0, 0], foot_l: [-24, 0, 0], foot_r: [-24, 0, 0] }), roar = N({ torso: [-12, 0, 0], chest: [-22, 0, 0], head: [-26, 0, 0], jaw: [44, 0, 0], ...pair('arm', [-40, 0, 76]), ...pair('fore', [-30, 0, 0]), hand_r: [10, 0, 0], ...wide(2), 'p:ram': [0, 10, 0], leg_l: [-20, 0, 14], leg_r: [-4, 0, -14] });
b.clip('phase_two', 98, [[0, N(), 'o'], [16, inside], [40, { ...inside, 'k:chest': [.92, .92, .92] }, 'i'], [46, roar, 'l'], [74, { ...roar, head: [-22, 8, 0] }], [98, N()]]);
// 11 : durci : il se fige, tombe a genoux, des morceaux sautent
const kneel = N({ hips: [10, 0, 0], torso: [22, 0, 0], chest: [24, 8, 4], head: [34, -10, 6], arm_l: [-14, 0, 14], fore_l: [-10, 0, 0], arm_r: [-20, 0, -10], fore_r: [-10, 0, 0], hand_r: [40, 0, 0], 'p:hips': [0, -21, 0], leg_l: [-84, 0, 10], knee_l: [92, 0, 0], leg_r: [-10, 0, -8], knee_r: [96, 0, 0], foot_r: [-10, 0, 0], ...shut(.3), jaw: [22, 0, 0] });
b.clip('stagger', 96, [[0, N(), 'o'], [6, { ...roar }, 'i'], [16, kneel, 'l'], [20, { ...kneel, 'p:hips': [0, -18, 0] }], [52, { ...kneel, head: [30, 8, -4] }], [80, kneel], [96, N()]]);
// 12 : entree : une flaque, puis il se dresse et le moule s'ouvre (rugit a 58)
b.clip('intro', 104, [[0, pool(1), 'l'], [18, pool(1), 'i'], [34, pool(.5, { chest: [30, 0, 0], head: [30, 0, 0] }), 'io'], [46, { ...inside }, 'i'], [54, { ...inside, 'p:hips': [0, -20, 0] }, 'i'], [58, roar, 'o'], [82, { ...roar, head: [-20, -8, 0] }], [104, N()]]);
// 13 : mort : il bout, se fige en plein cri, la presse retombe sur lui (118)
b.clip('death', 156, [[0, N(), 'o'], [10, roar], [26, kneel, 'i'], [44, { ...kneel, arm_l: [-70, 0, 30], head: [10, 10, 0] }], [60, kneel], [78, { ...roar, 'p:hips': [0, -10, 0], leg_l: [-40, 0, 10], knee_l: [50, 0, 0] }], [96, { ...roar, arm_l: [-150, 0, 20], head: [-34, 0, 0], 'p:ram': [0, 12, 0] }, 'i'], [114, { ...roar, arm_l: [-160, 0, 16], head: [-36, 0, 0], 'p:ram': [0, 14, 0] }, 'i'], [118, { ...pull, 'p:ram': [0, -22, 0], 'k:hips': [1.15, .72, 1.15] }, 'l'], [130, pool(.7)], [156, pool(1)]]);
// 14 : filets de resine : il lance (14) et tire a lui (46)
b.clip('threads', 82, [[0, N()], [11, N({ torso: [-6, 0, 0], chest: [-10, -14, 0], arm_l: [-50, 0, 60], arm_r: [-40, 0, -60], hand_r: [0, 0, 0] }), 'i'], [15, N({ torso: [10, 0, 0], chest: [14, 0, 0], head: [-10, 0, 0], ...pair('arm', [-92, 0, 10]), ...pair('fore', [-4, 0, 0]), hand_r: [0, 0, 0] }), 'l'], [40, N({ torso: [12, 0, 0], chest: [16, 0, 0], head: [-10, 0, 0], ...pair('arm', [-90, 0, 12]), ...pair('fore', [-4, 0, 0]), hand_r: [0, 0, 0] }), 'i'], [48, N({ torso: [-14, 0, 0], chest: [-20, 0, 0], ...pair('arm', [-20, 0, 50]), ...pair('fore', [-80, 0, 0]), hand_r: [0, 0, 0], 'p:hips': [0, -8, -6] }), 'o'], [56, UP, 'i'], [60, DN, 'l'], [68, DN], [82, N()]]);
// 15 : bain bouillant : il plante la buse dans le sol (20)
b.clip('boil', 110, [[0, N()], [14, { ...UP }, 'i'], [20, N({ hips: [10, 0, 0], torso: [24, 0, 0], chest: [28, 14, 0], head: [-20, 0, 0], arm_l: [-40, 0, 8], fore_l: [-14, 0, 0], arm_r: [-20, 0, -40], 'p:hips': [0, -16, 0], leg_l: [-50, 0, 10], knee_l: [66, 0, 0], leg_r: [-20, 0, -10], knee_r: [56, 0, 0], ...wide(.8) }), 'l'], ...[36, 52, 68, 84].flatMap((t, i) => [[t, N({ hips: [10, 0, 0], torso: [24 - 5 * (i % 2), 0, 0], chest: [28, 14, 0], head: [-20, 0, 0], arm_l: [-40, 0, 8], fore_l: [-14, 0, 0], arm_r: [-20, 0, -40], 'p:hips': [0, -16 + (i % 2) * 2, 0], leg_l: [-50, 0, 10], knee_l: [66, 0, 0], leg_r: [-20, 0, -10], knee_r: [56, 0, 0], ...wide(.8), 'p:ram': [0, i % 2 ? 6 : -10, 0] })]]), [110, N()]]);
// 16 : le grand moule : il ecarte les bras, les murs se referment (claque a 72, puis 112)
const push2 = k => N({ torso: [6, 0, 0], chest: [8, 0, 0], head: [-6, 0, 0], ...pair('arm', [-84, 0, 80 - 74 * k]), ...pair('fore', [-8, 0, 0]), hand_r: [0, 0, 0], ...pair('shell', [0, 60 - 64 * k, 0]), 'p:hips': [0, -4 - 5 * k, 0], jaw: [14 + 20 * (1 - k), 0, 0] });
b.clip('mould', 132, [[0, N()], [16, push2(0)], [66, push2(.72), 'l'], [72, push2(1), 'i'], [80, push2(1)], [90, push2(0)], [108, push2(.6), 'i'], [112, push2(1), 'l'], [120, push2(1)], [132, N()]]);
// 17 : derniere forme (eclate a 68) : il se laisse fondre, et rejaillit blanc
b.clip('phase_three', 112, [[0, N(), 'o'], [14, kneel], [34, pool(.6, { chest: [30, 0, 0], head: [30, 0, 0] })], [52, pool(1), 'i'], [64, pool(1), 'i'], [68, { ...roar, 'k:hips': [.8, 1.3, .8], 'k:puddle': [1.8, .3, 1.8], 'p:hips': [0, 14, 0] }, 'l'], [78, { ...roar, 'k:puddle': [1.4, .2, 1.4] }], [96, roar], [112, N()]]);

b.bake(); b.save();
if (process.argv[2]) {
  const out = process.argv[2], s = (ph, cam, o = {}) => b.shot({ ph, cam, lit: LIT[ph - 1], fov: 40, at: [0, 4.2, 0], w: 420, h: 480, ...o }), grid = (l, n) => l.reduce((r, x, i) => { (r[i / n | 0] = r[i / n | 0] || []).push(x); return r; }, []);
  if (!process.argv[3] || process.argv[3] === 'f') board([[1, 2, 3].map(p => s(p, [6, 5, 14.5])), [1, 2, 3].map(p => s(p, [-6, 6, -14.5]))], out + '/bakel_formes.png');
  if (!process.argv[3] || process.argv[3] === 'p') board(grid([['maul', 13], ['maul', 16], ['maul', 19], ['maul', 50], ['maul', 56], ['lunge', 14], ['lunge', 30], ['lunge', 50], ['melt', 12], ['melt', 58], ['spit', 19], ['cast', 28], ['press', 30], ['press', 54], ['spin', 24], ['clap', 15], ['stagger', 40], ['intro', 34], ['intro', 60], ['boil', 40], ['mould', 20], ['mould', 72], ['threads', 20], ['death', 120]].map(([c, t], i) => s(1 + (i % 3 === 2 ? 1 : 0), [8, 5, 15], { clip: c, t, w: 240, h: 280, fov: 46 })), 8), out + '/bakel_poses.png');
}
module.exports = { b, N, poses: { R1, F1, L1, UP, DN, stab, cut } };
