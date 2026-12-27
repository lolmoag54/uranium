// Troisieme vie de Ylem : il a avale ses six enfants. node tools/atelier/ylem_titan.js [dossier d'apercus]
// Un corps a quatre pattes, un buste de geant, et les VRAIS morceaux des boss greffes dessus (Boss.graft) : Vaelkor et Donar sur les epaules, Orlogar et Vesper aux flancs,
// le noyau de Rufus en guise de gueule, Uriel et ses ailes dans le dos. Le crane, la faux et la roue viennent de sa deuxieme vie.
// Numeros d'attaque = UraniumYlem.java (a partir de 27) ; ordre des animations = Kind TITAN dans UraniumForge.java. Refaire ylem, rufus... avant lui s'ils changent.
const { Boss, board, source, add, mul, mv, mm, rx, ry, rz, unit, rad } = require('./forge.js');
const TH = [
  { glow: ['8a1230', 'ff4660', 'ffe9e2'], mode: 'crack', amount: .8, meat: [.22, '8a6f78'], burn: 1 },                                         // 1 : la colere
  { glow: ['ff5a14', 'ffd28a', 'ffffff'], mode: 'crack', amount: 1.5, meat: [.45, '4a2c34'], burn: 1.35, swap: { lead: 'black', iron: 'black' } }, // 2 : la fin, il brule de l'interieur
];
const LIT = [[[-.25, .6, .76], [.62, .50, .50], [.50, .44, .52], [.34, .16, .22], [1.3, .35, .5]], [[0, .4, .92], [.66, .52, .42], [.56, .46, .46], [.50, .22, .12], [1.7, .7, .3]]];
const b = new Boss('titan', TH, 1), S2 = [[1, 'l'], [-1, 'r']], sin = a => Math.sin(a * rad), cos = a => Math.cos(a * rad), M = 'black', D = 'lead', O = 'bone', K = 'gold';
const X = (...a) => b.box(...a), T = (...a) => b.two(...a);

// ------------------------------------------------------------------ squelette
b.bone('ylem', null, [0, 0, 0]); b.bone('hips', 'ylem', [0, 128, -26]); b.bone('torso', 'hips', [0, 142, 6]); b.bone('chest', 'torso', [0, 186, 6]); b.bone('neck', 'chest', [0, 238, 8]); b.bone('head', 'neck', [0, 252, 14]); b.bone('jawd', 'head', [0, 252, 14]);
b.bone('core', 'chest', [0, 206, 20]); b.bone('maw_t', 'chest', [0, 206, -6]); b.bone('maw_b', 'chest', [0, 206, -6]); b.bone('wheel', 'chest', [0, 272, -44]);
for (const [s, q] of S2) {
  b.bone('arm_' + q, 'chest', [s * 66, 232, -4]); b.bone('fore_' + q, 'arm_' + q, [s * 94, 178, 0]); b.bone('hand_' + q, 'fore_' + q, [s * 100, 120, 10]);
  for (const [f, z] of [['f', 1], ['b', -1]]) { const n = f + q; b.bone('leg_' + n, 'hips', [s * 34, 126, z > 0 ? 6 : -64]); b.bone('kne_' + n, 'leg_' + n, [s * 80, 150, z > 0 ? 36 : -92]); b.bone('fot_' + n, 'kne_' + n, [s * 88, 24, z > 0 ? 48 : -106]); }
  for (const w of 'ABC') b.bone(`w${w}_${q}`, 'hips', [s * 12, 188, -76]);
}
b.bone('axis', 'hand_r', [-100, 108, 14]); b.bone('hammer', 'hand_l', [100, 108, 14]);
for (let i = 0; i < 6; i++) b.bone('tail' + i, i ? 'tail' + (i - 1) : 'hips', [0, 122 - i * 14, -78 - i * 27]);
const BUST = [['chest', [66, 250, -4]], ['chest', [-66, 250, -4]], ['hips', [44, 140, 22]], ['hips', [-44, 140, 22]], ['hips', [0, 134, 26]], ['hips', [0, 150, -66]]];
BUST.forEach(([p, at], i) => { b.bone('b' + i, p, at); });

// ------------------------------------------------------------------ les enfants (0 Vaelkor, 1 Donar, 2 Orlogar, 3 Vesper, 4 Rufus, 5 Uriel) : un os pour le buste, un pour la tete, un par bras
const child = (i, src, ph, o) => { const S = source(src, ph), piv = n => S.bones.find(x => x.n === n).v, put = v => add(o.to, mv(o.R0 || rz(0), mul(add(v, mul(o.at, -1)), o.k))), H = o.head || 'head', A = o.arms || [];
  b.bone('h' + i, 'b' + i, put(piv(H))); A.forEach((n, j) => b.bone(`a${i}${j}`, 'b' + i, put(piv(n))));
  const par = Object.fromEntries(S.bones.map(x => [x.n, x.p < 0 ? null : S.bones[x.p].n]));
  return b.graft(src, ph, { ...o, bone: n => { for (let m = n; m; m = par[m]) { if (m === H) return 'h' + i; const j = A.indexOf(m); if (j >= 0) return `a${i}${j}`; } return 'b' + i; } }); };
child(0, 'vaelkor', 3, { from: ['chest'], not: ['rods', 'halo'], at: [0, 42, 0], to: BUST[0][1], k: 2.5, R0: mm(rz(-20), mm(ry(12), rx(14))), arms: ['arm_l', 'arm_r'] });
child(1, 'donar', 3, { from: ['chest'], at: [0, 42, 0], to: BUST[1][1], k: 2.3, R0: mm(rz(20), mm(ry(-12), rx(14))), arms: ['arm_l', 'arm_r'], not: ['hammer', 'ring'] });
child(2, 'orlogar', 3, { from: ['chest'], not: ['arm1', 'arm2', 'gear_small', 'winding_key', 'chain'], at: [0, 38, -4], to: BUST[2][1], k: 2.0, R0: mm(ry(42), rx(30)), arms: ['arm_l', 'arm_r'] });
child(3, 'vesper', 3, { from: ['chest'], at: [0, 37, -4], to: BUST[3][1], k: 2.7, R0: mm(ry(-42), rx(30)), arms: ['arm_l', 'arm_r'] });
b.bone('h4', 'b4', [0, 134, 26]); b.graft('rufus', 4, { from: ['head'], bone: 'h4', at: [0, 120, -4], to: [0, 104, 22], k: 1.9, R0: rx(14) });
child(5, 'uriel', 4, { from: ['chest'], at: [0, 62, 0], to: BUST[5][1], k: 2.3, R0: rx(-6), arms: ['clL', 'clR'], groups: g => ['body', 'helm', 'cuir', 'spal', 'bras', 'hair'].includes(g) });
b.graft('uriel', 4, { from: ['chest'], at: [0, 78, -6], to: [0, 188, -76], k: 2.7, R0: rx(-8), groups: g => /^w[ABC]$/.test(g), bone: n => { const m = /^w([ABC]).*?([LR])/.exec(n); return m ? `w${m[1]}_${m[2].toLowerCase()}` : 'b5'; } });
// lui : crane, faux, roue ; le noyau de Rufus et ses deux coques font la gueule
b.graft('ylem', 5, { from: ['head'], bone: n => n === 'jawd' ? 'jawd' : 'head', at: [0, 139, 0], to: [0, 254, 14], k: 3.1 });
b.graft('ylem', 5, { from: ['axis'], bone: 'axis', at: [-41, 64, 3], to: [-100, 108, 14], k: 1.75 });
b.graft('donar', 3, { from: ['hammer'], bone: 'hammer', at: source('donar', 3).bones.find(x => x.n === 'hammer').v, to: [100, 108, 14], k: 2.5 });
b.graft('ylem', 5, { from: ['wheel'], bone: 'wheel', at: [0, 142, -30], to: [0, 272, -44], k: 2.35 });
for (const [n, f] of [['maw_t', 'shell_t'], ['maw_b', 'shell_b'], ['core', 'core']]) b.graft('rufus', 4, { from: [f], not: ['driver_c'], bone: n, at: [0, 94, 8], to: [0, 206, 20], k: f === 'core' ? 1.35 : 1.7 });

// ------------------------------------------------------------------ le corps a quatre pattes : une cage d'os sur un feu
X('hips', -30, 112, -78, 60, 34, 92, M, { art: 'trim' }); X('hips', -34, 142, -80, 68, 8, 96, D); X('hips', -24, 104, -70, 48, 10, 76, 'glow'); X('hips', -9, 150, -84, 18, 9, 90, O);
for (let i = 0; i < 6; i++) { const z = -74 + i * 16; b.seg('hips', [0, 158, z], [0, 184 - Math.abs(i - 2) * 6, z - 10], 9, 7, O, { taper: .1 }); for (const [s] of S2) { let p = [s * 8, 156, z]; for (const [L, a, w] of [[34, 8, 8], [30, 62, 7.4], [26, 104, 6.4], [18, 150, 4.6]]) { const d = [s * cos(a - 8), -sin(a - 8), .04], n = add(p, mul(unit(d), L)); b.seg('hips', p, n, w, w * 1.1, O, { ref: [0, 0, 1], ov: .8, taper: L < 20 ? .2 : .9 }); p = n; } } }
for (let i = 0; i < 5; i++) b.flame('hips', [(i % 2 ? 8 : -8), 108, -62 + i * 15], [0, -1, .1], 34, 20, i % 3);
// taille et torse
X('torso', -24, 138, -18, 48, 26, 34, M, { art: 'trim' }); X('torso', -21, 162, -16, 42, 26, 28, D, { art: 'rib' }); for (let i = 0; i < 4; i++) { X('torso', -6, 142 + i * 12, -26, 12, 9, 10, O); b.segs('torso', [22, 146 + i * 11, 4], [6, 150 + i * 11, 18], 5, 5, O, { taper: .5 }); }
X('chest', -44, 184, -26, 88, 40, 24, M, { art: 'trim' }); X('chest', -58, 220, -28, 116, 22, 36, D); X('chest', -62, 238, -30, 124, 6, 40, O); X('chest', -30, 180, -34, 60, 56, 10, M, { art: 'rune' });
for (let i = 0; i < 5; i++) { X('chest', -7, 184 + i * 12, -44, 14, 9, 14, O); b.seg('chest', [0, 190 + i * 12, -42], [0, 196 + i * 12, -66 + (i % 2) * 6], 8, 7, O, { taper: .1 }); }
for (const [s] of S2) for (let i = 0; i < 4; i++) { let p = [s * 40, 190 + i * 11, -10]; for (const [L, a, w] of [[18, 30, 7], [18, -8, 6.4], [15, -46, 4.6]]) { const n = add(p, mul(unit([s * sin(a + 20), -.10, cos(a + 20)]), L)); b.seg('chest', p, n, w, w, O, { ref: [0, 1, 0], ov: .6, taper: L < 16 ? .15 : .9 }); p = n; } }
// la gueule : dents sur les deux coques, gorge de feu
for (let i = 0; i < 9; i++) { const a = (i - 4) * 19, o = [sin(a) * 38, 0, 20 + cos(a) * 34]; b.seg('maw_t', [o[0], 212, o[2] - 4], [o[0] * .92, 192 - (i % 2) * 5, o[2] + 2], 7, 6, O, { taper: .1 }); b.seg('maw_b', [o[0] * .96, 200, o[2] - 4], [o[0] * .9, 219 + (i % 2) * 4, o[2] + 1], 6.4, 6, O, { taper: .1 }); }
b.quad('core', [[-46, 252, 24], [46, 252, 24], [46, 160, 24], [-46, 160, 24]], 'halo', 46, 46); for (let i = 0; i < 3; i++) b.flame('core', [(i - 1) * 14, 200, 24], [(i - 1) * .2, .4, 1], 40, 24, i);
// cou
X('neck', -14, 234, -8, 28, 24, 26, D, { art: 'rib' }); for (let i = 0; i < 3; i++) b.segs('neck', [16, 236 + i * 7, 0], [26, 244 + i * 8, -12], 6, 5, O, { taper: .1 });

// ------------------------------------------------------------------ membres : une piece noire, une plaque d'os, une fente de lumiere, des epines
const limb = (n, a, c, w, k = {}) => { const v = add(c, mul(a, -1)), L = Math.hypot(...v), at = u => add(a, mul(v, u)), out = k.out || [1, 0, 0];
  b.segs(n, a, c, w, w, D, { ov: 2 }); b.segs(n, at(.10), at(.74), w * 1.3, w * 1.34, M, { art: 'trim', taper: .86 }); for (const u of [.10, .74]) b.segs(n, at(u), at(u + 5 / L), w * 1.5, w * 1.54, k.ring || O);
  b.segs(n, add(at(.20), mul(out, w * .62)), add(at(.66), mul(out, w * .56)), w * .34, w * .5, 'glow', { ref: [0, 0, 1] });
  for (let i = 0; i < (k.spikes ?? 3); i++) { const p = add(at(.18 + i * .2), mul(out, w * .5)); b.segs(n, p, add(p, add(mul(out, 16 - i * 3), [0, 9 - i * 2, k.back ? -10 : -6])), 6 - i, 5.4 - i, O, { taper: .1 }); } };
for (const [f, z, a, c, e] of [['f', 1, [34, 126, 6], [80, 150, 36], [88, 24, 48]], ['b', -1, [34, 126, -64], [80, 150, -92], [88, 24, -106]]]) {
  limb(`leg_${f}%`, a, c, 24, { out: [0, 1, 0], spikes: 2 }); limb(`kne_${f}%`, c, e, 19, { spikes: 4 }); T(`kne_${f}%`, 68, 140, c[2] - 13, 26, 26, 26, O, { rot: [z * 12, 0, -18] }); b.segs(`kne_${f}%`, [84, 158, c[2]], [104, 190, c[2] - z * 6], 11, 10, O, { taper: .08 });
  T(`fot_${f}%`, 74, 6, e[2] - 16, 30, 20, 32, M, { art: 'trim' }); T(`fot_${f}%`, 72, 20, e[2] - 18, 34, 6, 36, O);
  for (let i = 0; i < 4; i++) { const g = -48 + i * 32, d = [sin(g), 0, cos(g)], o = add([89, 8, e[2]], mul(d, 13)); b.segs(`fot_${f}%`, o, add(add(o, mul(d, 24)), [0, -7, 0]), 10, 11, O, { taper: .1 }); }
}
limb('arm_%', [66, 232, -4], [94, 178, 0], 25, { spikes: 3 }); limb('fore_%', [94, 178, 0], [100, 122, 9], 23, { spikes: 4, ring: O });
T('arm_%', 72, 214, -24, 34, 26, 40, M, { rot: [0, 0, -34], art: 'trim' }); T('arm_%', 98, 212, -26, 7, 30, 44, O, { rot: [0, 0, -34] });
T('hand_%', 86, 100, -4, 28, 24, 32, M, { art: 'trim' }); for (let i = 0; i < 4; i++) { const z = 0 + i * 8; b.segs('hand_%', [112, 112, z], [116, 98, z], 7, 7, O, { ov: 1 }); b.segs('hand_%', [116, 98, z], [98, 90, z], 6.4, 6.6, O, { ov: 1, taper: .6 }); }
// queue : vertebres, et une faucille au bout
for (let i = 0; i < 6; i++) { const y = 122 - i * 14, z = -78 - i * 27, w = 26 - i * 3.4, n = 'tail' + i, d = unit([0, -14, -27]); b.seg(n, [0, y, z], add([0, y, z], mul(d, 29)), w, w, M, { art: 'trim', taper: .84 }); b.seg(n, add([0, y, z], mul(d, 24)), add([0, y, z], mul(d, 31)), w * .7, w * .7, 'glow'); b.seg(n, [0, y + w * .4, z - 8], [0, y + w * .4 + 24 - i * 2, z - 24], 7, 6, O, { taper: .1 }); }
b.seg('tail5', [0, 40, -238], [0, 30, -280], 6, 22, O, { taper: [1, .6] }); b.seg('tail5', [0, 30, -280], [0, 58, -318], 5, 15, O, { taper: [1, .06], ov: 2 });
// la ou chaque enfant est pris : des doigts d'os se referment sur lui
[[0, [70, 252, -4], [.36, .9, .2], 40], [1, [-70, 252, -4], [-.36, .9, .2], 40], [2, [50, 144, 28], [.6, .4, .7], 30], [3, [-50, 144, 28], [-.6, .4, .7], 30], [5, [0, 156, -66], [0, 1, 0], 30]].forEach(([i, o, up, r]) => { const y = unit(up), x = unit([y[1], -y[0], .001]), z = unit([x[1] * y[2] - x[2] * y[1], x[2] * y[0] - x[0] * y[2], x[0] * y[1] - x[1] * y[0]]);
  for (let j = 0; j < 7; j++) { const g = j * 360 / 7 + i * 20, d = add(mul(x, cos(g)), mul(z, sin(g))), p = add(o, mul(d, r)); b.seg('b' + i, add(p, mul(y, -8)), add(add(p, mul(y, 16)), mul(d, 3)), 7, 6, O, { taper: .7 }); b.seg('b' + i, add(add(p, mul(y, 15)), mul(d, 3)), add(add(p, mul(y, 32)), mul(d, -r * .34)), 5.4, 5, O, { taper: .1 }); } });
// deuxieme forme : il deborde de feu
b.g('fin', 2); for (let i = 0; i < 6; i++) { b.flame('hips', [(i % 2 ? 1 : -1) * 22, 152, -74 + i * 16], [(i % 2 ? .4 : -.4), 1, -.2], 60, 30, i % 3); b.flame('chest', [(i - 2.5) * 20, 244, -14], [(i - 2.5) * .12, 1, -.3], 70, 34, i % 3); } for (const [s, q] of S2) { b.flame('fore_' + q, [s * 104, 170, 0], [s * .5, .8, -.4], 56, 30, 1); b.flame('kne_f' + q, [s * 90, 150, 36], [s * .4, 1, 0], 60, 28, 2); b.flame('kne_b' + q, [s * 90, 150, -92], [s * .4, 1, 0], 60, 28, 0); } b.quad('core', [[-90, 296, 26], [90, 296, 26], [90, 116, 26], [-90, 116, 26]], 'halo', 60, 60); b.g('body');

module.exports = { b, LIT };
require('./ylem_titan_poses.js');
b.bake(); if (process.env.VOIR !== 'seul') b.save(); else console.log(b.boxes.length, 'boites', b.quads.length, 'faces', b.names.length, 'os', 'atlas', b.T);
if (process.argv[2]) {
  const s = (ph, cam, o = {}) => b.shot({ ph, cam, lit: LIT[ph - 1], fov: 46, at: [0, 11, -1], w: 560, h: 560, ...o }), P = (process.env.POSES || '').split(',').filter(Boolean).map(x => x.split(':'));
  if (P.length) board([P.map(([c, t]) => s(1, [16, 13, 40], { clip: c, t: +t, w: 330, h: 330, fov: 56 }))].flatMap(r => { const o = []; for (let i = 0; i < r.length; i += 4) o.push(r.slice(i, i + 4)); return o; }).map((r, _, a) => { while (r.length < Math.min(4, a[0].length)) r.push(r[0]); return r; }), process.argv[2] + '/titan_poses.png');
  else board([[s(1, [10, 13, 42]), s(1, [38, 15, 14])], [s(1, [-22, 24, -38]), s(2, [-8, 5, 42])]], process.argv[2] + '/titan.png');
}
