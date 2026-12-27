// Corps et animations de Ylem, le boss ultime. node tools/atelier/ylem_corps.js [dossier d'apercus]
// Un colosse sans jambes : colonne qui pend dans le vide, quatre bras, une singularite dans la cage thoracique, une roue qui porte les six astres (un par boss).
// Numeros d'attaque = UraniumYlem.java ; ordre des animations = Kind YLEM dans UraniumForge.java.
const { Boss, board, add, mul, mv, mm, rx, ry, rz, unit, rad } = require('./forge.js');
const HUE = ['ff8a1e', '4fb4ff', '5dffc4', 'ff4f98', 'ff3440', 'ffd98a']; // Vaelkor, Donar, Orlogar, Vesper, Rufus, Uriel
const TH = [
  { glow: ['b8862e', 'ffe2a0', 'fffbea'] },                                                                                   // 1 : obsidienne et or
  { glow: ['7a3cff', 'd0a0ff', 'ffffff'], mode: 'crack', amount: 1 },                                                         // 2 : il se fissure
  { glow: ['5a7cff', 'cfe2ff', 'ffffff'], mode: 'void', amount: 1.2 },                                                        // 3 : le corps devient ciel
  { glow: ['ff2a12', 'ff8a3c', 'fff2d0'], mode: 'crack', amount: 1.5, swap: { black: 'porc', lead: 'porc', iron: 'silver', gold: 'black', brass: 'black', void: 'porc', navy: 'silver' } }, // 4 : tout s'inverse
  { glow: ['0b7f7c', '4dfff0', 'f2fffd'], mode: 'crack', amount: .62, swap: { gold: 'bone', brass: 'bone', lead: 'iron', void: 'black', navy: 'black' } }, // 5 : sa deuxieme vie. L'or est devenu os, la lumiere est celle des ames
];
const LIT = [[[.35, .62, .70], [.62, .56, .44], [.50, .50, .60], [.26, .24, .32], [1.0, .8, .45]], [[-.35, .62, .70], [.54, .46, .64], [.48, .44, .66], [.28, .20, .40], [.9, .5, 1.4]], [[0, .7, .7], [.60, .64, .80], [.46, .50, .78], [.26, .26, .50], [.7, .9, 1.7]], [[0, .4, .92], [.62, .50, .44], [.60, .54, .54], [.46, .20, .14], [1.5, .5, .25]], [[-.25, .55, .80], [.46, .60, .62], [.44, .53, .57], [.12, .30, .30], [.35, 1.5, 1.4]]];

const b = new Boss('ylem', TH, 1.5), S2 = [[1, 'l'], [-1, 'r']], sin = a => Math.sin(a * rad), cos = a => Math.cos(a * rad);
// ------------------------------------------------------------------ squelette
b.bone('ylem', null, [0, 0, 0]); b.bone('hips', 'ylem', [0, 78, 0]); b.bone('torso', 'hips', [0, 84, 0]); b.bone('chest', 'torso', [0, 104, 0]); b.bone('neck', 'chest', [0, 132, 0]); b.bone('head', 'neck', [0, 139, 2]);
[[76, -2], [63, -4], [50, -3], [38, 0], [27, 4]].forEach(([y, z], i) => b.bone('tail' + i, i ? 'tail' + (i - 1) : 'hips', [0, y, z]));
b.bone('core', 'chest', [0, 112, 9]); b.bone('disk', 'core', [0, 112, 9]); b.bone('halo', 'chest', [0, 142, -22]); b.bone('wheel', 'chest', [0, 142, -30]);
for (let i = 0; i < 6; i++) b.bone('orb' + i, 'wheel', [58 * sin(i * 60), 142 + 58 * cos(i * 60), -30]);
for (const [s, q] of S2) {
  b.bone('ribs_' + q, 'chest', [s * 15, 112, -8]); b.bone('paul_' + q, 'chest', [s * 27, 127, -1]);
  b.bone('arm_' + q, 'chest', [s * 31, 124, 0]); b.bone('fore_' + q, 'arm_' + q, [s * 38, 97, 0]); b.bone('hand_' + q, 'fore_' + q, [s * 41, 70, 1]); b.bone('fin_' + q, 'hand_' + q, [s * 41, 60, 2]);
  b.bone('arx_' + q, 'chest', [s * 21, 106, -4]); b.bone('frx_' + q, 'arx_' + q, [s * 30, 88, -2]); b.bone('hnx_' + q, 'frx_' + q, [s * 33, 68, 0]); b.bone('fnx_' + q, 'hnx_' + q, [s * 33, 61, 1]);
  for (let i = 0; i < 3; i++) b.bone(`shard_${q}${i}`, 'chest', [s * (46 + i * 15), 122 - i * 14, -30 - i * 3]);
}
b.bone('axis', 'hand_r', [-41, 64, 3]);
b.bone('jawd', 'head', [0, 139, 0]); for (const [s, q] of S2) for (let i = 0; i < 3; i++) b.bone(`bw_${q}${i}`, 'chest', [s * 14, 122 - i * 7, -15]); // machoire et ailes d'os de la deuxieme vie

// ------------------------------------------------------------------ bassin, colonne, abdomen
const M = 'black', D = 'lead', K = 'gold', X = (...a) => b.box(...a), T = (...a) => b.two(...a);
X('hips', -11, 72, -8, 22, 10, 16, D, { art: 'trim' }); X('hips', -12.5, 80, -9, 25, 2.4, 18, K); X('hips', -5, 70, 7, 10, 12, 4, K, { art: 'rune' }); b.ring('hips', [0, 77, 10.6], 5.4, 10, 3.6, 1.6, 2, K); T('hips', 9, 66, -7, 6, 13, 14, M, { rot: [0, 0, 14], art: 'trim' });
for (let i = 0; i < 5; i++) { // vertebres qui s'effilent, epines dorees, lumiere entre elles
  const [y, z] = [[76, -2], [63, -4], [50, -3], [38, 0], [27, 4]][i], w = 12 - i * 1.9, n = 'tail' + i; X(n, -w / 2, y - 9, z - w / 2, w, 9, w, D, { art: i < 3 ? 'trim' : 'plain' }); X(n, -w / 2 + 1.4, y - 12.4, z - w / 2 + 1.4, w - 2.8, 4, w - 2.8, 'glow'); X(n, -w / 2 - .8, y - 3.4, z - w / 2 - .8, w + 1.6, 1.8, w + 1.6, K);
  b.seg(n, [0, y - 4, z - w / 2], [0, y - 9 - i, z - w / 2 - 9 + i], 3 - i * .3, 3, M, { taper: .2 }); b.segs(n, [w / 2, y - 5, z], [w / 2 + 6 - i * .6, y - 12, z - 2], 2.6, 2.4, M, { taper: .2 });
}
b.seg('tail4', [0, 18, 4], [0, 1, 9], 4.4, 3, K, { taper: .1 }); b.seg('tail4', [0, 18, 4], [0, 5, 8], 2, 4.4, 'glow', { taper: .1 });
for (let i = 0; i < 4; i++) { X('torso', -7 + i * -.6, 82 + i * 5, -6, 14 + i * 1.2, 4.2, 9, M, { art: 'trim' }); X('torso', -4, 82.6 + i * 5, 2, 8, 2.6, 2.4, 'glow'); X('torso', -2.6, 82.4 + i * 5, -10, 5.2, 3.8, 5, K); }
b.segs('torso', [8, 80, 2], [15, 104, 0], 3, 3, D); b.segs('torso', [10, 80, -4], [17, 104, -5], 3.4, 3.4, K);

// ------------------------------------------------------------------ cage ouverte sur la singularite
X('chest', -23, 122, -13, 46, 11, 17, M, { art: 'trim' }); X('chest', -24, 131.6, -13.8, 48, 2.6, 18.6, K); X('chest', -16, 99, -14, 32, 25, 8, D, { art: 'trim' }); b.g('vif', 1, 2, 3, 4); X('chest', -10, 101, -17.4, 20, 21, 4, M, { art: 'rune' }); b.g('body');
for (let i = 0; i < 6; i++) b.seg('chest', [0, 100 + i * 5.4, -16.8], [0, 99 + i * 5.4, -25 - (i % 2) * 3], 3.4, 3.4, K, { taper: .2 });
b.segs('chest', [5, 132, 2], [21, 134, -3], 6, 5, K, { ref: [0, 1, 0] }); X('chest', -4, 121, 3, 8, 10, 4, K, { art: 'rune' });
for (const [s, q] of S2) for (const [y, dy] of [[121, 3], [113, 1], [105, -1], [98, -4]]) { let p = [s * 15, y, -6]; for (const [L, a, w] of [[9, 26, 4.6], [9, -2, 4.2], [9, -34, 3.4], [7, -64, 2.4]]) { const d = unit([s * sin(28 + a), dy * .03, cos(28 + a)]), n = add(p, mul(d, L)); b.seg('ribs_' + q, p, n, w, w * 1.1, w > 4 ? M : K, { ref: [0, 1, 0], ov: .5, taper: L > 7 ? .88 : .3 }); p = n; } }
// singularite : une boule noire, son disque de lumiere incline, un halo
const c0 = [0, 112, 9]; for (let j = -2; j <= 2; j++) { const r = 7.6 * cos(j * 30), h = 3.9; for (let i = 0; i < 8; i++) b.obox('core', add(c0, [0, j * 3.4, 0]), ry(i * 45), -r * .42, -h / 2, r * .55, r * .84, h, r * .45, 'hole'); }
b.ring('disk', c0, 10.4, 20, 3.5, 1.8, .9, 'glow', { R0: rx(72), tone: 1 }); b.ring('disk', c0, 12.8, 20, 4.3, 2.2, .7, 'glow', { R0: rx(72) }); b.ring('core', c0, 9, 18, 3.3, 1, 1, 'glow', { tone: 1 }); b.ring('core', c0, 15.6, 24, 4.2, 1.1, 1.1, K, { R0: rx(66) });
b.quad('core', [[-24, 136, 10], [24, 136, 10], [24, 88, 10], [-24, 88, 10]], 'halo', 30, 30);

// ------------------------------------------------------------------ tete : masque lisse fendu, couronne d'epines
X('neck', -5, 130, -5, 10, 10, 10, D, { art: 'rib' }); for (let i = 0; i < 2; i++) X('neck', -6.4, 132.6 + i * 3.6, -6.2, 12.8, 1.6, 12.4, K);
const H = 'head'; X(H, -6, 138, -5, 12, 17, 12, D); b.g('vif', 1, 2, 3, 4); X(H, -6.6, 143, 5, 5.8, 13, 4.6, M, { art: 'trim', rot: [0, 12, 0] }); b.g('body'); X(H, .8, 143, 5, 5.8, 13, 4.6, M, { art: 'trim', rot: [0, -12, 0] }); b.g('vif', 1, 2, 3, 4); X(H, -5, 135.6, 5.4, 4.2, 8, 4, M, { taper: 1, rot: [-6, 12, 4] }); b.g('body'); X(H, .8, 135.6, 5.4, 4.2, 8, 4, M, { rot: [-6, -12, -4] });
X(H, -.7, 135, 8.2, 1.4, 21, 1.4, 'glow', { tone: 1 }); T(H, 1.6, 148.6, 8.6, 4.4, 1.5, 1.4, 'glow', { tone: 1, rot: [0, 12, 14] }); T(H, 2, 144.8, 8.4, 3.2, 1.1, 1.3, 'glow', { rot: [0, 12, 10] }); T(H, 1.2, 151.2, 8.2, 6, 1.6, 2.4, K, { rot: [0, 10, 18] }); X(H, -1.6, 153, 7.6, 3.2, 9, 3, K);
X(H, -7.4, 154, -6, 14.8, 2.8, 14.6, K); b.segs(H, [6.4, 140, 3], [7.4, 153, 1], 2.4, 7, K);
for (let i = 0; i < 9; i++) { const a = (i - 4) * 24, L = 15 + 9 * cos(a * 1.1) - (i % 2) * 4, o = [sin(a) * 6.6, 156, -1.5 + cos(a) * 3.4], d = unit([sin(a) * .62, 1, -.22 + cos(a) * .1]); b.seg(H, o, add(o, mul(d, L)), 3, 3, i % 2 ? M : K, { taper: .1 }); }
b.segs(H, [6.6, 151, -2], [19, 158, -9], 4.4, 4, M, { taper: .8 }); b.segs(H, [18.6, 157.6, -8.8], [25, 170, -10], 3.4, 3.2, M, { taper: .12 }); b.segs(H, [6.6, 146, -3], [17, 145, -12], 3.6, 3.4, M, { taper: .1 });

// ------------------------------------------------------------------ aureole fixe et roue des astres
const h0 = [0, 142, -22]; b.g('vif', 1, 2, 3, 4); b.ring('halo', h0, 31, 40, 5.1, 2.8, 2.6, K); b.ring('halo', h0, 28.6, 40, 4.7, 1.3, 1.5, 'glow'); b.ring('halo', h0, 34, 40, 5.6, 1.6, 1.6, M);
for (let i = 0; i < 24; i++) { const a = i * 15, d = [sin(a), cos(a), 0], L = i % 4 === 0 ? 17 : i % 2 ? 6 : 10; b.seg('halo', add(h0, mul(d, 34.6)), add(h0, mul(d, 34.6 + L)), i % 4 === 0 ? 4 : 2.6, 1.8, i % 4 === 0 ? K : M, { taper: .1 }); }
const w0 = [0, 142, -30]; b.ring('wheel', w0, 58, 60, 6.3, 1.6, 1.8, K, { a0: 30, skip: i => i % 10 === 0 || i % 10 === 9 || i % 10 === 1 }); b.ring('wheel', w0, 55.6, 60, 6, .9, 1, 'glow', { a0: 30, skip: i => i % 10 === 0 || i % 10 === 9 || i % 10 === 1 });
HUE.forEach((hue, i) => { const o = [58 * sin(i * 60), 142 + 58 * cos(i * 60), -30], n = 'orb' + i; for (let k = 0; k < 3; k++) b.obox(n, o, mm(rz(45 * (k === 2)), mm(ry(45 * (k === 1)), rx(0))), -4.6 + k * .4, -4.6 + k * .4, -4.6 + k * .4, 9.2 - k * .8, 9.2 - k * .8, 9.2 - k * .8, 'orb', { hue }); b.ring(n, o, 8.6, 14, 4.1, 1.5, 1.6, K); b.ring(n, o, 10.4, 6, 2.6, 4.6, 1.8, M, { taper: .2, a0: 30 }); }); b.g('body');

// ------------------------------------------------------------------ epaules, monolithes qui flottent derriere
[[0, 30, 8, -8], [1, 27, 8, -22], [2, 24, 8, -36]].forEach(([i, w, h, r]) => { T('paul_%', 23 + i * 2, 126 - i * 6, -14 + i * 1.6, w, h, 25 - i * 3, i % 2 ? D : M, { rot: [0, 0, r], piv: [28, 122, 0], art: 'trim' }); T('paul_%', 22.6 + i * 2, 124.6 - i * 6, -14.8 + i * 1.6, w + 1.2, 2, 26.6 - i * 3, K, { rot: [0, 0, r], piv: [28, 122, 0] }); });
[[34, -9, 24], [41, -2, 32], [47, 6, 22]].forEach(([x, z, L]) => { const y = 131 - (x - 34) * .3; b.segs('paul_%', [x, y, z], [x + L * .30, y + L * .62, z * 1.1], 5, 4.4, M, { taper: .72 }); b.segs('paul_%', [x + L * .30, y - .6 + L * .62, z * 1.1], [x + L * .34, y + L, z * 1.15], 3.5, 3.2, K, { taper: .1 }); });
b.g('vif', 1, 2, 3, 4); for (const [s, q] of S2) for (let i = 0; i < 3; i++) { const x = s * (46 + i * 15), y = 122 - i * 14, z = -30 - i * 3, L = 62 - i * 11, n = `shard_${q}${i}`, m = rz(-s * (16 + i * 13)), o = [x, y, z], B = (...a) => b.obox(n, o, m, ...a); B(-5, -L * .42, -2.6, 10, L * .84, 5.2, M, { art: 'rune' }); B(-5.8, -L * .42 - 1, -3.4, 11.6, 2.6, 6.8, K); B(-5.8, L * .42 - 1.6, -3.4, 11.6, 2.6, 6.8, K); B(-4.6, L * .42, -2.2, 9.2, 13, 4.4, M, { taper: .1 }); b.obox(n, o, mm(m, rz(180)), -4.6, L * .42, -2.2, 9.2, 9, 4.4, M, { taper: .1 }); B(-1, -L * .38, 2.4, 2, L * .76, 1, 'glow', { tone: 1 }); } b.g('body');

// ------------------------------------------------------------------ bras du haut, bras du bas
T('arm_%', 25, 98, -6, 11, 27, 12, D); T('arm_%', 24, 101, -7.6, 13, 17, 15.2, M, { art: 'trim' }); T('arm_%', 23.4, 99.4, -8.2, 14.2, 2, 16.4, K); T('arm_%', 36, 103, -4, 1.8, 12, 8, 'glow');
T('fore_%', 32.6, 71, -5.6, 11, 27, 11.2, D); T('fore_%', 30.8, 74, -8, 14.6, 19, 15.6, M, { art: 'trim' }); T('fore_%', 30.2, 72.2, -8.6, 15.8, 2.2, 16.8, K); T('fore_%', 30.2, 92, -8.6, 15.8, 2.2, 16.8, K); T('fore_%', 45, 76, -5, 1.6, 15, 9.6, M, { art: 'rune' }); [0, 1, 2].forEach(j => b.segs('fore_%', [40 + j * 2, 91 - j * 6, -8], [44 + j * 2, 100 - j * 4, -19 + j * 2], 3.6, 3.4, K, { taper: .1 }));
T('hand_%', 34.6, 60, -5.4, 11.6, 11.4, 12.4, M, { art: 'trim' }); T('hand_%', 45.4, 61.4, -4.4, 1.6, 8.6, 10, K);
for (let i = 0; i < 4; i++) { const z = -5 + i * 3.1; T('fin_%', 38.6, 52, z, 5, 9, 2.6, D); b.segs('fin_%', [41, 52.6, z + 1.3], [39.4, 43.6, z + 1.3], 3, 2.2, K, { taper: .2 }); } T('fin_%', 34, 53, 2, 3.6, 9, 3.6, D, { rot: [0, 0, -14] });
T('arx_%', 18.6, 87, -6, 8.4, 20, 8.6, D, { rot: [0, 0, 20], piv: [21, 106, -4] }); T('arx_%', 18, 91, -7, 9.6, 11, 10.6, M, { rot: [0, 0, 20], piv: [21, 106, -4], art: 'trim' }); T('frx_%', 26.6, 69, -5.6, 7.6, 20, 8, D); T('frx_%', 25.6, 72, -6.8, 9.6, 13, 10.4, M, { art: 'trim' }); T('frx_%', 25.2, 84, -7.2, 10.4, 1.8, 11.2, K);
T('hnx_%', 29, 60.6, -3.8, 8, 8, 8.4, M); [0, 1, 2].forEach(i => { const z = -3.2 + i * 2.8; b.segs('fnx_%', [33, 61, z + 1.2], [32, 50, z + 1.6], 2.4, 2.2, K, { taper: .25 }); });

// ------------------------------------------------------------------ Axis : la lame du premier instant (vers l'avant)
const o = [-41, 64, 3], Y = (...a) => b.obox('axis', o, [1, 0, 0, 0, 1, 0, 0, 0, 1], ...a), P = (x, y, z) => [o[0] + x, o[1] + y, o[2] + z], alongZ = [0, 0, 1, 1, 0, 0, 0, 1, 0]; // alongZ : hauteur de boite -> z
Y(-1.9, -1.9, -22, 3.8, 3.8, 30, D, { art: 'rib' }); Y(-3, -3, -26, 6, 6, 5, K); Y(-2.4, -2.4, -31, 4.8, 4.8, 5.4, 'glow'); Y(-3.4, -3.4, 7, 6.8, 6.8, 4, K); b.ring('axis', P(0, 0, 17), 7.4, 14, 3.6, 2, 2.4, K, { R0: ry(90) }); b.ring('axis', P(0, 0, 17), 4.6, 10, 3.1, 1.2, 1.2, 'glow', { R0: ry(90), tone: 1 });
for (const s of [1, -1]) { b.seg('axis', P(0, s * 7, 16), P(0, s * 19, 27), 3.4, 4.4, M, { ref: [1, 0, 0], taper: .6 }); b.seg('axis', P(0, s * 18.6, 26.6), P(0, s * 17, 40), 2.6, 3, K, { ref: [1, 0, 0], taper: .1 }); b.seg('axis', P(0, s * 5, 22), P(0, s * 8, 46), 2, 5, M, { ref: [1, 0, 0], taper: .3 }); }
b.obox('axis', o, alongZ, -5.4, 24, -1.3, 10.8, 44, 2.6, 'blade', { core: 3.4, taper: [.86, 1] }); b.obox('axis', o, alongZ, -4.6, 68, -1.2, 9.2, 34, 2.4, 'blade', { core: 2.8, taper: [.74, 1] }); b.obox('axis', o, alongZ, -3.4, 102, -1.1, 6.8, 18, 2.2, 'blade', { core: 2, taper: [.06, 1] });
b.quad('axis', [P(0, 11, 126), P(0, -11, 126), P(0, -11, 22), P(0, 11, 22)], 'aura', 12, 60);

// ------------------------------------------------------------------ etoffes : un morceau de ciel
b.cloth('tab', 'hips', [[-7, 74, 9.4], [0, 73.6, 10.6], [7, 74, 9.4]], [12, 12, 12, 12, 10], { out: [0, 0, 1], trim: 'gold', torn: 6 });
for (const [s, q] of S2) { b.cloth('sid' + q, 'hips', [[s * 8, 75, 8], [s * 12.6, 75, 2], [s * 12.6, 75, -4]], [12, 12, 12, 11], { out: [s, 0, .3], spread: .25, trim: 'gold', torn: 7, sd: 20 + s }); b.g('vif', 1, 2, 3, 4); b.cloth('man' + q, 'chest', [[s * 7, 131, -14], [s * 17, 131.6, -15.6], [s * 27, 130, -14]], [16, 16, 16, 16, 15], { spread: .35, torn: 14, trim: 'gold', sd: 8 + s }); b.g('body'); }
b.cloth('trn', 'hips', [[-12, 76, -7], [-6, 76.6, -9.6], [0, 77, -10.4], [6, 76.6, -9.6], [12, 76, -7]], [13, 13, 13, 13, 12], { spread: .3, trim: 'gold', torn: 10 });

// ------------------------------------------------------------------ ce qui s'ajoute au fil des formes
b.g('v2', 2, 3, 4); for (let i = 0; i < 6; i++) { const a = i * 60 + 30, d = [sin(a), cos(a), 0]; b.flame('halo', add(h0, mul(d, 36)), d, 22, 9, i % 3, false); }
b.g('v3', 3, 4); for (let i = 0; i < 9; i++) { const a = (i - 4) * 22; b.flame(H, [sin(a) * 6, 157, 0], [sin(a), cos(a), -.15], 26 + 9 * (i % 2 === 0), 10, i % 3); } for (const [s, q] of S2) { b.flame('paul_' + q, [s * 40, 132, -4], [s * .35, 1, -.1], 34, 15, 1); for (let i = 0; i < 3; i++) b.flame(`shard_${q}${i}`, [s * (46 + i * 15), 122 - i * 14, -33 - i * 3], [s * sin(16 + i * 13), cos(16 + i * 13), 0], 50 - i * 6, 13, i, false); }
b.g('v4', 4); b.bone('nova', 'chest', c0); for (const [r, a, n] of [[30, 66, 40], [36, -58, 48], [42, 20, 56]]) b.ring('nova', c0, r, n, r * .165, 1.8, 1.8, 'glow', { R0: mm(rx(a), ry(a * .6)), tone: 1 }); b.quad('core', [[-46, 158, 11], [46, 158, 11], [46, 66, 11], [-46, 66, 11]], 'halo', 40, 40);

// ------------------------------------------------------------------ deuxieme vie : ce qui reste de lui
{ b.g('mort', 5); const O = 'bone';
  // le masque n'a plus qu'une moitie : dessous, un crane, une orbite vide, une flamme
  X(H, -6.5, 142, -4, 6.7, 13.6, 9.4, O); X(H, -6.9, 150.4, 3.4, 6.9, 2.6, 3.2, O, { rot: [0, 8, -8] }); X(H, -5.7, 145.4, 4.9, 4.6, 4.6, 1, 'hole'); X(H, -4.4, 146.8, 5.5, 2, 2, 1, 'glow', { tone: 1 }); X(H, -1.7, 143.4, 5, 1.2, 3, 1, 'hole'); X(H, -6.6, 141.6, 4, 3.4, 3, 2.4, O);
  for (let i = 0; i < 4; i++) X(H, -5.9 + i * 1.5, 138.8 - (i % 2) * .5, 4.8, 1.1, 3.2, 1.4, O); X('jawd', -6, 133.4, -3, 12, 3, 10.4, O); for (let i = 0; i < 8; i++) X('jawd', -5.6 + i * 1.5, 136, 6, 1, 2.2, 1.2, O); X('jawd', -6.6, 134, -4, 2, 6, 4, O); X('jawd', 4.6, 134, -4, 2, 6, 4, O);
  b.flame(H, [-3.4, 148, 5], [-.35, 1, .3], 20, 7, 1); for (let i = 0; i < 7; i++) { const a = (i - 3) * 26; b.flame(H, [sin(a) * 6, 156, -2], [sin(a) * .9, 1, -.4], 24 + 8 * (i % 2), 9, i % 3); }
  // la cage est ouverte : colonne, cotes nues, une etoile morte a la place du coeur
  for (let i = 0; i < 6; i++) { X('chest', -2.6, 99.4 + i * 5.3, -14, 5.2, 4.2, 7, O); X('chest', -1.4, 100.4 + i * 5.3, -18, 2.8, 2.6, 4.6, O); } for (let i = 0; i < 4; i++) X('torso', -2.8, 81 + i * 5, -5, 5.6, 4, 7, O);
  for (const [s, q] of S2) for (let i = 0; i < 5; i++) { let p = [s * 3, 122 - i * 5, -9]; for (const [L, a] of [[13, 70], [11, 24], [9, -24], [6, -70]]) { const d = unit([s * sin(a + 14), -.16, cos(a + 14)]), n = add(p, mul(d, L - i * .6)); b.seg('ribs_' + q, p, n, 2.6, 3, O, { ref: [0, 1, 0], ov: .4, taper: L > 8 ? .9 : .3 }); p = n; } }
  b.flame('core', [0, 104, 9], [0, 1, 0], 34, 20, 1); b.flame('core', [0, 118, 9], [0, -1, .1], 24, 12, 2); b.ring('disk', c0, 15, 22, 4.2, 1.6, 1.2, O, { R0: rx(72), skip: i => i % 5 > 2 });
  // six ailes d'os, dont les plumes sont des flammes
  for (const [s, q] of S2) [[60, 46, 66], [22, 42, 60], [-16, 36, 48]].forEach(([a, L1, L2], i) => { const n = `bw_${q}${i}`, v = (g, z) => unit([s * cos(g), sin(g), z]), p0 = [s * 14, 122 - i * 7, -15], p1 = add(p0, mul(v(a + 24, -.42), L1)), p2 = add(p1, mul(v(a - 26, -.10), L2)), p3 = add(p2, mul(v(a - 62, .1), 22));
    b.seg(n, p0, p1, 6.4, 5.4, O, { taper: .7 }); b.seg(n, p1, p2, 4.6, 4.2, O, { taper: .6 }); b.seg(n, p2, p3, 3, 2.8, O, { taper: .1 }); b.obox(n, p1, ry(20), -4, -4, -4, 8, 8, 8, O); b.seg(n, p1, add(p1, mul(v(a + 80, .2), 15)), 3.4, 3.2, O, { taper: .1 }); b.seg(n, add(p0, mul(v(a + 24, -.42), 8)), add(p0, mul(v(a + 24, -.42), L1 - 6)), 7.6, 2.6, M, { taper: .7 });
    for (let j = 0; j < 6; j++) { const o1 = add(p1, mul(unit([p2[0] - p1[0], p2[1] - p1[1], p2[2] - p1[2]]), L2 * (.08 + j * .18))), d = v(a - 92 + j * 7, -.14), F = 38 - j * 2 - i * 5; b.seg(n, o1, add(o1, mul(d, F * .62)), 2, 1.8, O, { taper: .15 }); if ((j + i) % 4 !== 3) b.flame(n, o1, d, F * 1.25, 11, j % 3, false); } });
  // aureole en morceaux, astres eteints
  b.ring('halo', h0, 31, 40, 5.1, 2.8, 2.6, O, { skip: i => i > 6 && i < 13 || i > 23 && i < 31 || i === 35 }); b.ring('halo', h0, 28.4, 40, 4.7, 1.2, 1.4, 'glow', { skip: i => i % 7 > 3 || i > 6 && i < 13 }); for (let i = 0; i < 24; i++) { if (i > 3 && i < 9 || i > 13 && i < 19) continue; const a = i * 15, d = [sin(a), cos(a), 0]; b.seg('halo', add(h0, mul(d, 34)), add(h0, mul(d, 34 + (i % 3 ? 9 : 22))), i % 3 ? 2.4 : 4, 1.8, O, { taper: .1 }); }
  for (let i = 0; i < 6; i++) { const o = [58 * sin(i * 60), 142 + 58 * cos(i * 60), -30], n = 'orb' + i; b.obox(n, o, mm(rz(i * 37), rx(20 + i * 11)), -4.4, -4.4, -4.4, 8.8, i % 2 ? 4 : 8.8, 8.8, M); if (i % 2) b.obox(n, add(o, [2, 6, 1]), mm(rz(i * 37 + 24), rx(40)), -4, 0, -4, 8, 3.6, 8, M); b.flame(n, o, [0, 1, 0], 16, 9, i % 3, false); }
  // epaules et coudes perces, chaines rompues aux poignets
  b.segs('paul_%', [30, 132, -3], [46, 160, -13], 7, 6, O, { taper: .15 }); b.segs('paul_%', [38, 127, -2], [62, 142, -12], 5.6, 5, O, { taper: .12 }); b.segs('fore_%', [40, 96, -6], [50, 108, -24], 5, 5, O, { taper: .12 }); b.flame('paul_l', [40, 134, -4], [.4, 1, -.2], 34, 15, 1); b.flame('paul_r', [-40, 134, -4], [-.4, 1, -.2], 34, 15, 2);
  for (let i = 0; i < 4; i++) T('fore_%', 40 + (i % 2) * .8, 66 - i * 6, -10 - i * .4, i % 2 ? 1.6 : 4, 6.4, i % 2 ? 4 : 1.6, 'iron');
  for (let i = 0; i < 4; i++) b.flame('tail' + i, [0, [76, 63, 50, 38][i] - 4, -6], [0, .5, -1], 20 - i * 2, 9, i % 3, false);
  // Axis est devenue une faux
  const D1 = [[0, 5, 96], [0, 30, 116], [0, 58, 118], [0, 84, 104], [0, 104, 78]].map(p => add([-41, 64, 3], p)); [15, 13, 10.5, 7].forEach((w, i) => { b.seg('axis', D1[i], D1[i + 1], 2.4, w, 'blade', { ref: [0, -.4, -1], ov: 1.4, core: 2.4, taper: i === 3 ? [1, .1] : [1, .84] }); if (i < 3) b.seg('axis', add(D1[i], [0, 3, 4]), add(D1[i + 1], [0, 3, 4]), 3.6, 4, O, { ov: 1, taper: .85 }); });
  b.obox('axis', add([-41, 64, 3], [0, 4, 96]), rx(10), -4, -7, -6, 8, 14, 12, O); for (let i = 0; i < 5; i++) b.flame('axis', add([-41, 64, 3], [0, 22 + i * 17, 116 - i * i * 1.4]), [0, .3, .9], 18, 10, i % 3); b.g('body'); }

// ================================================================== poses
/** Bras : u = bras du haut, x = bras du bas. Le premier angle leve vers l'avant (negatif), le troisieme ecarte du corps. */
const pair = (n, v) => ({ [n + '_l']: v, [n + '_r']: [v[0], -v[1], -v[2]] });
const REST = { ...pair('arx', [-34, -10, 16]), ...pair('frx', [-62, 0, 0]), ...pair('hnx', [-14, 0, 0]), ...pair('fnx', [-10, 0, 0]), arm_l: [-8, 0, 18], fore_l: [-34, 0, -6], hand_l: [0, 0, 0], fin_l: [-14, 0, 0], arm_r: [10, 0, -20], fore_r: [-30, 0, 4], hand_r: [24, 0, 0], fin_r: [-70, 0, 0], axis: [10, 12, 0], tail1: [6, 0, 0], tail2: [8, 0, 0], tail3: [10, 0, 0], tail4: [10, 0, 0], 'p:ylem': [0, 4, 0] };
const N = (o = {}) => ({ ...REST, ...o });
const spread = k => ({ ...pair('shard', 0) && {}, ...Object.fromEntries(S2.flatMap(([s, q]) => [0, 1, 2].flatMap(i => [[`shard_${q}${i}`, [0, 0, -s * k * (5 + 4 * i)]], [`p:shard_${q}${i}`, [s * k * (4 + 3 * i), k * (3 - i), 0]]]))) }); // les monolithes s'ouvrent
const open = k => ({ ...pair('ribs', [0, 34 * k, 0]), 'k:core': [1 + .25 * k, 1 + .25 * k, 1 + .25 * k], ...spread(k) });
const wave = (n, L, f) => Array.from({ length: n + 1 }, (_, i) => [L * i / n, f(Math.PI * 2 * i / n), 'io']);

b.clip('idle', 80, wave(8, 80, a => N({ 'p:ylem': [0, 4 + 3 * Math.sin(a), 0], chest: [2 + 1.5 * Math.sin(a), 0, 0], head: [-2 * Math.sin(a), 3 * Math.cos(a), 0], arm_l: [-8 + 3 * Math.sin(a + 1), 0, 18 + 2 * Math.sin(a)], arm_r: [10 + 3 * Math.sin(a + 2), 0, -20], ...pair('arx', [-34 + 5 * Math.sin(a), -10, 16]), tail1: [6 + 3 * Math.sin(a - .6), 0, 2 * Math.cos(a)], tail2: [8 + 4 * Math.sin(a - 1.2), 0, 3 * Math.cos(a - .5)], tail3: [10 + 5 * Math.sin(a - 1.8), 0, 4 * Math.cos(a - 1)] })), true);
b.clip('walk', 28, wave(4, 28, a => ({ chest: [7, 2 * Math.sin(a), 0], head: [-5, 0, 0], tail0: [14, 0, 3 * Math.sin(a)], tail1: [12, 0, 4 * Math.sin(a - .7)], tail2: [10, 0, 5 * Math.sin(a - 1.4)] })), true);
/** Fond permanent, ajoute a toutes les poses : la roue et le disque tournent (Spin), les monolithes respirent. */
const aura = (n, k, L) => b.clip(n, L, wave(8, L, a => Object.fromEntries(S2.flatMap(([s, q]) => [0, 1, 2].map(i => [`p:shard_${q}${i}`, [s * k * Math.sin(a + i), 2.4 * k * Math.sin(a + i * 1.3), 0]])))), true); aura('aura_one', 1, 90); aura('aura_two', 1.6, 70); aura('aura_three', 2.4, 50); aura('aura_four', 3.4, 34);
b.clip('aura_five', 60, wave(12, 60, a => ({ ...Object.fromEntries(S2.flatMap(([s, q]) => [0, 1, 2].map(i => [`bw_${q}${i}`, [5 * Math.sin(a + i), s * (10 * Math.sin(a + i * .7) - 6), s * (7 * Math.sin(a + i * .5))]]))), jawd: [9 + 7 * Math.sin(a * 2), 0, 2 * Math.sin(a * 3)], head: [0, 0, 5 + 3 * Math.sin(a)] })), true);

// 1 : trois coups d'Axis (touche a 16-21, 34-39, 60-64). Angles trouves par calcul : la pointe balaie a 1,2 bloc du sol, jusqu'a 10,6 blocs devant.
const right = N({ chest: [26, -25, 12], torso: [15, 20, 8], arm_r: [-54, -11, -40], fore_r: [-1, 0, 0], hand_r: [21, -37, -11], axis: [50, -9, -22], arm_l: [-40, 0, 50] }), front = N({ chest: [22, -2, 12], torso: [16, 24, 8], arm_r: [-59, 3, -39], fore_r: [-1, 0, 0], hand_r: [20, -22, -23], axis: [30, 25, -28], arm_l: [10, 0, 60] }), left = N({ chest: [19, 43, 11], torso: [8, 23, -8], arm_r: [-41, 4, -27], fore_r: [-2, 0, 0], hand_r: [26, -4, -2], axis: [16, -8, 4], arm_l: [30, 0, 66] });
const high = N({ chest: [-20, 0, 0], torso: [-8, 0, 0], head: [12, 0, 0], arm_r: [-190, 0, -14], fore_r: [-18, 0, 0], hand_r: [0, 0, 0], axis: [-10, 0, 0], arm_l: [-178, 0, 18], fore_l: [-26, 0, -8], ...spread(1), 'p:ylem': [0, 14, 0] }), slam = N({ chest: [38, 0, 0], torso: [18, 0, 0], head: [-26, 0, 0], arm_r: [-62, 0, -4], fore_r: [-8, 0, 0], hand_r: [14, 0, 0], axis: [22, 0, 0], arm_l: [-58, 0, 8], fore_l: [-14, 0, -10], 'p:ylem': [0, -4, 8] });
b.clip('cleave', 84, [[0, N()], [11, { ...right, chest: [12, -52, 8], 'p:ylem': [0, 8, -4] }], [16, right, 'i'], [18, front, 'l'], [21, left, 'o'], [30, { ...left, chest: [12, 58, 6], 'p:ylem': [0, 8, -4] }], [34, left, 'i'], [36, front, 'l'], [39, right, 'o'], [52, high, 'l'], [58, high, 'i'], [63, slam, 'l'], [72, slam], [84, N()]]);
// 2 : estoc, il traverse l'arene (part a 26)
const aimP = N({ chest: [10, -22, 8], torso: [-6, 13, 8], head: [0, 14, 0], arm_r: [50, 16, -53], fore_r: [-74, 0, 0], hand_r: [-5, -14, -13], axis: [23, 17, 9], arm_l: [-84, -30, 10], fore_l: [-10, 0, 0], ...spread(-.5) }), stab = N({ chest: [30, 35, 12], torso: [16, 18, 8], head: [-30, -44, 0], arm_r: [-50, -25, -35], fore_r: [0, 0, 0], hand_r: [1, -39, 11], axis: [42, -11, -4], arm_l: [46, 0, 50], tail0: [40, 0, 0], tail1: [24, 0, 0], ...spread(1.6) });
b.clip('impale', 60, [[0, N()], [16, aimP], [25, { ...aimP, 'p:ylem': [0, 2, -10] }, 'i'], [28, stab, 'l'], [42, stab], [60, N()]]);
// 3 : pluie d'etoiles ; 7 : echos ; 8 : genese
const lift = N({ chest: [-22, 0, 0], torso: [-8, 0, 0], head: [-20, 0, 0], arm_l: [-150, 0, 44], fore_l: [-24, 0, 0], fin_l: [20, 0, 0], arm_r: [-140, 0, -48], fore_r: [-24, 0, 0], ...pair('arx', [-120, -20, 50]), ...pair('frx', [-20, 0, 0]), ...open(1), 'p:ylem': [0, 16, 0] });
b.clip('starfall', 90, [[0, N()], [16, lift, 'o'], [40, { ...lift, 'p:ylem': [0, 20, 0], chest: [-26, 0, 0] }], [62, lift, 'i'], [68, N({ chest: [24, 0, 0], arm_l: [-50, 0, 30], arm_r: [-50, 0, -30], ...pair('arx', [-40, 0, 40]) }), 'o'], [90, N()]]);
// 4 : puits de gravite : les bras du bas pressent la singularite
const press = k => N({ chest: [16, 0, 0], head: [16, 0, 0], arm_l: [-64, -30, 44], fore_l: [-64, 0, 0], arm_r: [-54, 30, -54], fore_r: [-60, 0, 0], ...pair('arx', [-66, 34, 6]), ...pair('frx', [-50 - 10 * k, 30, 0]), ...open(.6 + .5 * k), 'k:core': [1 + k, 1 + k, 1 + k], 'p:ylem': [0, 10, 0] }), burst = N({ chest: [-26, 0, 0], head: [-26, 0, 0], arm_l: [-70, 0, 92], fore_l: [-10, 0, 0], arm_r: [-70, 0, -92], fore_r: [-10, 0, 0], ...pair('arx', [-50, 0, 86]), ...pair('frx', [-6, 0, 0]), ...open(1.8), 'k:core': [.6, .6, .6], 'p:ylem': [0, 14, 0] });
b.clip('well', 104, [[0, N()], [16, press(.2)], [40, press(.7)], [68, press(1.4), 'i'], [73, burst, 'l'], [86, burst], [104, N()]]);
// 5 : les astres partent en spirale ; la roue se vide puis se remplit
const cast5 = N({ chest: [-8, 0, 0], head: [6, 0, 0], arm_l: [-88, -20, 60], fore_l: [-14, 0, 0], fin_l: [10, 0, 0], arm_r: [-80, 20, -66], fore_r: [-14, 0, 0], axis: [0, 40, 0], ...pair('arx', [-80, -20, 60]), ...pair('frx', [-20, 0, 0]), ...spread(1), 'p:ylem': [0, 12, 0] }), gone = Object.fromEntries([0, 1, 2, 3, 4, 5].map(i => ['k:orb' + i, [.01, .01, .01]]));
b.clip('orbit', 110, [[0, N()], [14, { ...cast5, wheel: [0, 0, 60] }, 'i'], [20, { ...cast5, ...gone, wheel: [0, 0, 150] }, 'l'], [84, { ...cast5, ...gone, wheel: [0, 0, 700] }, 'o'], [94, { ...cast5, wheel: [0, 0, 720] }], [110, N({ wheel: [0, 0, 720] })]]);
// 6 : deux lames de lumiere balaient l'arene (il faut sauter)
const sweep = k => N({ chest: [18, 26 * k, 0], head: [-10, 0, 0], arm_l: [-72, 0, 78], fore_l: [0, 0, 0], fin_l: [10, 0, 0], arm_r: [-72, 0, -78], fore_r: [0, 0, 0], axis: [20, 0, 0], ...pair('arx', [-30, 0, 60]), 'p:ylem': [0, 2, 0], ...spread(.8) });
b.clip('lances', 120, [[0, N()], [18, sweep(-1)], [26, sweep(-1), 'l'], [104, sweep(1)], [120, N()]]);
b.clip('echoes', 60, [[0, N()], [14, N({ chest: [14, 0, 0], head: [20, 0, 0], arm_l: [-60, -40, 20], fore_l: [-90, 0, 0], arm_r: [-50, 40, -20], fore_r: [-90, 0, 0], ...pair('arx', [-70, 40, 0]) }), 'i'], [22, burst, 'o'], [44, burst], [60, N()]]);
b.clip('genesis', 170, [[0, N()], [24, { ...lift, 'p:ylem': [0, 36, 0] }], [110, { ...lift, 'p:ylem': [0, 44, 0], chest: [-30, 0, 0], ...open(1.6) }, 'i'], [119, { ...high, 'p:ylem': [0, 48, 0] }, 'i'], [124, { ...slam, 'p:ylem': [0, -8, 0], ...open(2) }, 'l'], [146, { ...slam, 'p:ylem': [0, -6, 0] }], [170, N()]]);
// 9 : saut dans l'espace
b.clip('blink', 34, [[0, N(), 'i'], [6, N({ 'k:ylem': [.02, 1.7, .02], 'p:ylem': [0, 10, 0] }), 'l'], [9, N({ 'k:ylem': [.02, 1.7, .02] }), 'o'], [15, { ...high }, 'i'], [20, slam, 'l'], [26, slam], [34, N()]]);
// 10 : changement de phase (eclate a 40)
b.clip('shift', 92, [[0, N(), 'o'], [8, N({ chest: [34, 14, 0], head: [30, 0, 0], arm_l: [-30, 0, 20], arm_r: [-20, 0, -20], 'p:ylem': [0, -6, -6] })], [34, { ...press(1.6), 'p:ylem': [0, 6, 0] }, 'i'], [40, { ...burst, 'p:ylem': [0, 24, 0], ...open(2.4) }, 'l'], [70, { ...burst, 'p:ylem': [0, 26, 0] }], [92, N()]]);
const down = N({ chest: [40, 8, 6], torso: [16, 0, 0], head: [34, -8, 0], arm_l: [-20, 0, 26], fore_l: [-20, 0, 0], arm_r: [-24, 0, -22], fore_r: [-10, 0, 0], hand_r: [40, 0, 0], axis: [44, 0, 0], ...pair('arx', [-10, 0, 14]), ...open(1.4), 'p:ylem': [0, -16, 0], tail0: [-40, 0, 0], tail1: [-30, 0, 0], tail2: [-26, 0, 0] });
b.clip('stagger', 110, [[0, N(), 'o'], [8, { ...burst }, 'i'], [18, down, 'l'], [22, { ...down, 'p:ylem': [0, -12, 0] }], [60, { ...down, head: [28, 10, 0], 'p:ylem': [0, -15, 0] }], [92, down], [110, N()]]);
// 12 : naissance : il se deplie autour de la singularite (rugit a 74)
const egg = N({ chest: [58, 0, 0], torso: [30, 0, 0], head: [56, 0, 0], arm_l: [-70, -70, 6], fore_l: [-130, 0, 0], arm_r: [-70, 70, -6], fore_r: [-130, 0, 0], ...pair('arx', [-70, 60, 0]), ...pair('frx', [-120, 0, 0]), tail0: [-50, 0, 0], tail1: [-46, 0, 0], tail2: [-46, 0, 0], tail3: [-40, 0, 0], ...spread(-2), 'k:halo': [.05, .05, .05], 'k:wheel': [.02, .02, .02], 'k:ylem': [.4, .4, .4], 'p:ylem': [0, 60, 0] });
b.clip('intro', 128, [[0, { ...egg, 'k:ylem': [.02, .02, .02] }, 'o'], [30, egg], [56, { ...egg, 'k:ylem': [1, 1, 1], 'p:ylem': [0, 34, 0], 'k:halo': [.6, .6, .6], 'k:wheel': [.3, .3, .3] }, 'i'], [68, { ...press(1), 'k:wheel': [.6, .6, .6], wheel: [0, 0, 80] }, 'i'], [74, { ...burst, ...open(2.2), wheel: [0, 0, 160], 'p:ylem': [0, 18, 0] }, 'o'], [102, { ...burst, wheel: [0, 0, 340], 'p:ylem': [0, 14, 0] }], [128, N({ wheel: [0, 0, 360] })]]);
// 13 : mort : les astres le quittent, la singularite le reprend (se referme a 176)
const gonek = n => Object.fromEntries(Array.from({ length: n }, (_, i) => ['k:orb' + i, [.01, .01, .01]]));
b.clip('death', 200, [[0, N(), 'o'], [10, burst, 'i'], [24, { ...down }], [44, { ...down, ...gonek(1) }], [58, { ...down, ...gonek(2), head: [20, 12, 0] }], [72, { ...down, ...gonek(3) }], [86, { ...down, ...gonek(4), head: [26, -12, 0] }], [100, { ...down, ...gonek(5) }], [114, { ...down, ...gonek(6) }], [140, { ...lift, ...gonek(6), ...open(2.4), 'p:ylem': [0, 24, 0] }, 'i'], [164, { ...egg, ...gonek(6), 'k:ylem': [.9, .9, .9], 'p:ylem': [0, 30, 0] }, 'i'], [176, { ...egg, ...gonek(6), 'k:ylem': [.01, .01, .01], 'p:ylem': [0, 66, 0] }], [200, { ...egg, ...gonek(6), 'k:ylem': [.01, .01, .01], 'p:ylem': [0, 66, 0] }]]);
// 14 : il se defait en lumiere ; 15 : absent ; 16 : il revient ; 17 : le dernier effondrement
b.clip('embody', 34, [[0, N(), 'i'], [16, { ...press(1.6) }, 'i'], [34, { ...egg, 'k:ylem': [.02, .02, .02], 'p:ylem': [0, 70, 0] }]]);
b.clip('absent', 20, [[0, { 'k:ylem': [.01, .01, .01] }], [20, { 'k:ylem': [.01, .01, .01] }]], true);
b.clip('reform', 40, [[0, { ...egg, 'k:ylem': [.02, .02, .02], 'p:ylem': [0, 70, 0] }, 'o'], [12, { ...high }, 'i'], [17, { ...slam, ...open(1.6) }, 'l'], [26, slam], [40, N()]]);
b.clip('crunch', 200, [[0, N()], [20, { ...lift, 'p:ylem': [0, 30, 0] }], ...[0, 1, 2, 3, 4, 5].flatMap(i => [[34 + i * 22, { ...lift, 'p:ylem': [0, 34, 0], ...open(1.4) }, 'i'], [40 + i * 22, { ...burst, 'p:ylem': [0, 26, 0], ...open(2.2) }, 'o']]), [176, { ...press(2), 'p:ylem': [0, 20, 0] }], [200, N()]]);

// ------------------------------------------------------------------ deuxieme vie : 18 = « death » (la fausse fin), 19 a 23
// 19 : il sort de terre (rugit a 150) ; 20 : il releve un boss (a 36) ; 21 : la moisson, trois tours de faux (26 a 74) ; 22 : les tombes (frappe a 30) ; 23 : la complainte (24 a 100)
const claw = N({ chest: [44, 0, 8], torso: [24, 0, 0], head: [40, 0, 14], arm_l: [-172, 0, 12], fore_l: [-16, 0, 0], fin_l: [30, 0, 0], arm_r: [-60, 0, -20], fore_r: [-50, 0, 0], ...pair('arx', [-150, 0, 20]), 'p:ylem': [0, -196, 0] });
// il parle : une pose par phrase, la machoire bat ; a 448 il leve les bras, a 512 il rugit (UraniumYlem.ROAR ; durees : voix.js)
const says = (a, z, pose) => Array.from({ length: Math.floor((z - a) / 6) }, (_, i) => [a + i * 6, { ...pose, jawd: [i % 2 ? 8 + (i * 7) % 5 * 5 : 2, 0, 0], head: pose.head.map((v, k) => v + (k === 1 ? 5 * Math.sin(i * .9) : 0)), 'p:ylem': [0, 12 + 2 * Math.sin(i * .6), 0] }, 'io']);
const SAY = [N({ chest: [6, 0, 0], head: [12, 0, 6], arm_l: [-34, 0, 26], fore_l: [-60, 0, 0], ...open(.5) }), N({ chest: [-6, 0, 0], head: [-8, 0, -4], arm_l: [-46, 0, 78], fore_l: [-18, 0, 0], arm_r: [-30, 0, -62], fore_r: [-14, 0, 0], ...open(1) }), N({ chest: [12, 14, 0], head: [10, 0, 0], arm_l: [-96, -8, 6], fore_l: [-4, 0, 0], fin_l: [-30, 0, 0], ...open(.4) }), { ...lift, head: [-10, 0, 0], arm_l: [-130, 0, 50] }];
b.clip('rise', 566, [[0, { ...claw, 'k:ylem': [.01, .01, .01] }, 'l'], [58, { ...claw, 'k:ylem': [.01, .01, .01] }, 'l'], [60, claw, 'i'], [84, { ...claw, 'p:ylem': [0, -128, 0], arm_l: [-150, 0, 20] }, 'o'], [100, { ...claw, 'p:ylem': [0, -122, 0], arm_l: [-70, 0, 34], chest: [50, 0, -6] }, 'i'], [128, { ...claw, 'p:ylem': [0, -48, 0], arm_l: [-40, 0, 44], arm_r: [-150, 0, -24], head: [30, 0, -12] }, 'i'], [140, { ...SAY[0], 'p:ylem': [0, 12, 0] }],
  ...says(144, 262, SAY[0]), ...says(268, 376, SAY[1]), ...says(384, 440, SAY[2]), ...says(448, 500, SAY[3]), [506, { ...press(1.4), 'p:ylem': [0, -4, 0] }, 'i'], [512, { ...burst, ...open(2.4), 'p:ylem': [0, 34, 0], jawd: [46, 0, 0] }, 'o'], [540, { ...burst, ...open(2), 'p:ylem': [0, 26, 0], jawd: [40, 0, 0] }], [566, N()]]);
// 20 : il se ramasse en une petite boule (a 26 il n'y a plus de corps) ; 24 : absent, il est dans le cadavre ; 25 : la boule ressort et il reprend corps
b.clip('raise', 118, [[0, N()], [10, { ...burst, 'p:ylem': [0, 16, 0], jawd: [30, 0, 0] }, 'i'], [26, { ...egg, 'k:ylem': [.03, .03, .03], 'p:ylem': [0, 108, 0] }], [118, { ...egg, 'k:ylem': [.01, .01, .01], 'p:ylem': [0, 108, 0] }]]);
b.clip('return', 52, [[0, { ...egg, 'k:ylem': [.02, .02, .02], 'p:ylem': [0, 108, 0] }, 'l'], [12, { ...egg, 'k:ylem': [.03, .03, .03], 'p:ylem': [0, 108, 0] }, 'o'], [28, { ...burst, ...open(1.8), 'p:ylem': [0, 18, 0], jawd: [34, 0, 0] }, 'o'], [52, N()]]);
b.clip('reap', 104, [[0, N()], [20, { ...right, chest: [14, -58, 8], ylem: [0, -70, 0], 'p:ylem': [0, 6, 0] }], [26, { ...front, ylem: [0, 0, 0] }, 'l'], [74, { ...front, ylem: [0, 1080, 0] }, 'l'], [84, { ...left, ylem: [0, 1120, 0] }, 'o'], [104, N({ ylem: [0, 1080, 0] })]]);
b.clip('graves', 92, [[0, N()], [20, { ...high, arm_l: [-190, 0, 20], 'p:ylem': [0, 22, 0], jawd: [30, 0, 0] }], [26, { ...high, 'p:ylem': [0, 24, 0] }, 'i'], [30, { ...slam, 'p:ylem': [0, -12, 6] }, 'l'], [72, { ...slam, 'p:ylem': [0, -10, 6] }], [92, N()]]);
b.clip('lament', 118, [[0, N()], [16, press(1)], [24, { ...burst, head: [-46, 0, 0], jawd: [50, 0, 0], ...open(2), 'p:ylem': [0, 22, 0] }, 'o'], ...[44, 64, 84].flatMap(t => [[t - 6, { ...burst, head: [-34, 0, 0], jawd: [30, 0, 0], chest: [-14, 0, 0], ...open(1.2), 'p:ylem': [0, 16, 0] }, 'i'], [t, { ...burst, head: [-46, 0, 0], jawd: [52, 0, 0], ...open(2.2), 'p:ylem': [0, 24, 0] }, 'o']]), [100, { ...burst, 'p:ylem': [0, 18, 0] }], [118, N()]]);

// 26 : il sort de la grande tombe (214 a 300), il parle (320, 446), puis il avale ses six enfants (500 + 34 i : il se penche, tend la main, referme la machoire a + 25), et il eclate a 770
{ const hid = { ...claw, 'k:ylem': [.01, .01, .01] }, wrath = N({ chest: [14, 0, 0], head: [16, 0, 8], arm_l: [-20, 0, 40], fore_l: [-50, 0, 0], arm_r: [-14, 0, -44], fore_r: [-40, 0, 0], ...open(.6) }), decree = N({ chest: [20, 10, 0], head: [14, 0, 0], arm_l: [-92, -6, 10], fore_l: [-6, 0, 0], fin_l: [-20, 0, 0], ...open(1) });
  const over = N({ chest: [26, 0, 0], torso: [12, 0, 0], head: [6, 0, 0], jawd: [18, 0, 0], arm_l: [-70, -10, 16], fore_l: [-20, 0, 0], fin_l: [30, 0, 0], arm_r: [20, 0, -50], ...open(.6) }), pull = { ...over, chest: [10, 0, 0], head: [-12, 0, 0], jawd: [70, 0, 0], arm_l: [-96, -30, 6], fore_l: [-80, 0, 0], ...open(1.4) }, gulp = N({ chest: [-16, 0, 0], head: [-40, 0, 0], jawd: [0, 0, 0], arm_l: [-30, 0, 40], ...open(2) });
  b.clip('feast', 772, [[0, hid, 'l'], [214, hid, 'l'], [216, claw, 'i'], [238, { ...claw, 'p:ylem': [0, -128, 0], arm_l: [-150, 0, 20] }, 'o'], [256, { ...claw, 'p:ylem': [0, -118, 0], arm_l: [-70, 0, 34], chest: [50, 0, -6] }, 'i'], [284, { ...claw, 'p:ylem': [0, -40, 0], arm_l: [-40, 0, 44], arm_r: [-150, 0, -24], head: [30, 0, -12] }, 'i'], [304, { ...wrath, 'p:ylem': [0, 10, 0] }],
    ...says(320, 440, wrath), ...says(446, 494, decree), ...[0, 1, 2, 3, 4, 5].flatMap(i => { const e = 500 + i * 34; return [[e, N(over), 'io'], [e + 8, over, 'i'], [e + 20, pull, 'i'], [e + 25, { ...gulp, head: [12, 0, 0], chest: [8, 0, 0] }, 'l'], [e + 30, gulp]]; }),
    [712, press(.8)], ...Array.from({ length: 8 }, (_, i) => [718 + i * 6, { ...press(1 + i * .12), chest: [30 + (i % 2) * 14, (i % 2 ? 9 : -9), 0], head: [34 - (i % 2) * 40, 0, i % 2 ? 14 : -14], jawd: [i % 2 ? 50 : 10, 0, 0] }, 'io']), [766, { ...press(2.2), chest: [54, 0, 0], head: [50, 0, 0], 'p:ylem': [0, -10, 0] }, 'i'], [770, { ...burst, ...open(3), 'p:ylem': [0, 20, 0], jawd: [60, 0, 0] }, 'l'], [772, burst]]); }

b.bake(); b.save();
if (process.argv[2]) {
  const s = (ph, cam, o = {}) => b.shot({ ph, cam, lit: LIT[ph - 1], fov: 40, at: [0, 6.4, 0], w: 420, h: 520, ...o });
  board([[1, 2, 3, 4].map(p => s(p, [7, 7.4, 21])), [1, 2, 3, 4].map(p => s(p, [-8, 9, -21]))], process.argv[2] + '/ylem_formes.png');
  board([['cleave', 21], ['cleave', 63], ['impale', 30], ['starfall', 40], ['well', 68], ['orbit', 50]].map(([c, t]) => s(1, [9, 6.4, 20], { clip: c, t, w: 330, h: 420, fov: 46 })).reduce((r, x, i) => { (r[i / 3 | 0] = r[i / 3 | 0] || []).push(x); return r; }, []), process.argv[2] + '/ylem_poses.png');
  board([[s(5, [7, 7.4, 21], { w: 620, h: 620 }), s(5, [-9, 9, -21], { w: 620, h: 620 })], ...[[['raise', 38], ['reap', 40], ['graves', 24], ['lament', 26], ['rise', 90], ['rise', 160]]].map(l => l.map(([c, t]) => s(5, [9, 6.4, 22], { clip: c, t, w: 206, h: 260, fov: 50 })))], process.argv[2] + '/ylem_mort.png');
  board([['lances', 60], ['genesis', 124], ['stagger', 60], ['intro', 30], ['intro', 80], ['death', 164]].map(([c, t]) => s(2, [9, 6.4, 20], { clip: c, t, w: 330, h: 420, fov: 46 })).reduce((r, x, i) => { (r[i / 3 | 0] = r[i / 3 | 0] || []).push(x); return r; }, []), process.argv[2] + '/ylem_poses2.png');
}
if (process.env.LAME) { const tip = (c, t) => { const m = b.fk(c, t).axis, f = z => add(mv(m.m, [-41, 64, 3 + z]), m.t).map(v => (v / 16).toFixed(1)); return `${c} ${t}  garde ${f(20)}  pointe ${f(118)}`; }; for (const a of process.env.LAME.split(',')) { const [c, x, y] = a.split(':'); for (let t = +x; t <= +y; t++) console.log(tip(c, t)); } }
module.exports = { LIT, b, N, spread, open };
