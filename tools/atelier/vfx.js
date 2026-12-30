// Particules du mod (2026-12-27, demande de Paul) : textures blanches ou grises, teintees en jeu par UraniumVfx. MCreator FERME.
// node tools/atelier/vfx.js [planche.png]    L'ordre de LIST est celui des constantes SPARK, GLOW... de UraniumVfx.java : ajouter a la fin.
const mc = require('./mc.js'), { Img, sheet, fbm, vn, h2, clamp } = require('./art.js'), { A, J } = mc;
const draw = (n, f) => { const im = new Img(n, n); for (let y = 0; y < n; y++) for (let x = 0; x < n; x++) { const [v, a] = f((x + .5) / n * 2 - 1, (y + .5) / n * 2 - 1, x, y); if (a > .01) im.set(x, y, [255 * clamp(v), 255 * clamp(v), 255 * clamp(v)], Math.round(255 * clamp(a))); } return im; };
/** Volute : des boules de fumee eclairees d'en haut a gauche, sans un pixel sur le bord (sinon la particule montre son carre). */
const puff = s => { const B = Array.from({ length: 12 }, (_, k) => { const a = k * 2.4 + h2(k, 1, s), d = .5 * Math.sqrt(k / 12); return [Math.cos(a) * d, Math.sin(a) * d, .27 + .17 * h2(k, 2, s)]; }); return (x, y, i, j) => { const n = fbm(i / 7, j / 7, s) - .5; let z = 0, l = 0; for (const [u, v, r] of B) { const q = 1 - Math.hypot(x - u, y - v) / r + n * .45; if (q > z) { z = q; l = ((u - x) * .55 + (v - y) * .85) / r; } } return [.68 + .36 * l + .10 * z + n * .22, clamp(z * 2.4) * clamp((1 - Math.hypot(x, y)) * 6) * .86]; }; };
/** Bande animee : f(t de 0 a 1, numero) donne le dessin d'une image. */
const strip = (n, k, size, f) => Array.from({ length: k }, (_, i) => [`${n}_${i}`, size, f(i / (k - 1), i), n]);
const LIST = [
  ['spark', 16, (x, y) => { const w = .16 * (1 - Math.abs(y)); return [1, Math.abs(y) < 1 ? clamp(1.5 - Math.abs(x) / Math.max(.03, w)) * (1 - Math.abs(y) ** 2) : 0]; }],
  ['glow', 128, (x, y) => { const r = Math.hypot(x, y); return [1, clamp(1 - r) ** 2.2]; }],
  ['star', 64, (x, y) => { const r = Math.hypot(x, y), a = Math.atan2(y, x), k = .3 + .7 * Math.abs(Math.cos(a * 2.5 + .4)) ** 5 + .12 * vn(a * 3, 2, 5); return [1, clamp((k - r) * 3.2)]; }],
  ['smoke_a', 64, puff(11)], ['smoke_b', 64, puff(29)], ['smoke_c', 64, puff(47)],
  ['ring', 128, (x, y) => { const r = Math.hypot(x, y), d = (r - .86) / .1; return [1, r < 1 ? Math.max(Math.exp(-d * d * 2), clamp(r - .2) * .28 * (r < .86 ? 1 : 0)) : 0]; }],
  ['scorch', 32, (x, y, i, j) => { const r = Math.hypot(x, y) + (vn(Math.atan2(y, x) * 2.4 + 9, 3, 7) - .5) * .5 + (h2(i, j, 3) - .5) * .12; return [.16 + .2 * h2(i, j, 8), clamp((.9 - r) * 1.7) * .85]; }],
  ['drop', 16, (x, y) => { const r = Math.hypot(x, y * .8); return [.8 + .3 * (y < 0 ? 1 : 0), r < .55 ? .85 : 0]; }],
  ['bit', 8, (x, y) => { const e = Math.max(Math.abs(x), Math.abs(y)); return [e < .5 ? 1 : .75, e < .8 ? e < .5 ? 1 : .45 : 0]; }],
  ['shard', 16, (x, y) => [.6 + .4 * (x - y > 0 ? 1 : 0), y > -.8 && y < .7 && Math.abs(x + y * .25) < .5 * (1 - Math.abs(y + .1) * .8) ? 1 : 0]],
  ['fire', 32, (x, y, i, j) => { const r = Math.hypot(x, y * .9) + (fbm(i / 4, j / 6, 71) - .5) * 1.1; return [1 - .35 * r, clamp((.85 - r) * 2.6)]; }],
  // ---- 2026-12-28 : formes nouvelles. Un nom suivi de [n] est une bande animee de n images (voir FRAMES de UraniumVfx.java, ecrit dans effects.json).
  ...strip('flame', 8, 32, t => (x, y, i, j) => { const w = .62 * (1 - t * .45), lift = y + t * .5, n = fbm(i / 5 + 3, j / 5 + t * 9, 91) - .5, r = Math.hypot(x / w + n * 1.2 * (1 - y), lift * .92 + .1); const e = clamp((1 - r) * 2.4 - t * t * fbm(i / 4, j / 4 + t * 5, 17) * 2.4); return [1 - .3 * r - .25 * t, e * clamp((1 - Math.abs(x)) * 5) * clamp((1 - Math.abs(y)) * 5)]; }),
  ...strip('burst', 8, 48, t => (x, y, i, j) => { const R = .35 + .6 * Math.sqrt(t), n = fbm(i / 6 + 7, j / 6, 131), r = Math.hypot(x, y) / R + (n - .5) * .7; const a = clamp((1 - r) * 3) * (1 - clamp(t * 1.5 - n) * clamp(t * 1.4)); return [.55 + .6 * fbm(i / 5, j / 5 + 9, 5) - .3 * r * t + .3 * (1 - t), a]; }),
  ...strip('slash', 5, 128, t => (x, y) => { const px = x + .15, r = Math.hypot(px, y), a = Math.atan2(y, px), u = (a + 1.75) / 3.5, tip = clamp(u), w = .34 * Math.sin(Math.PI * tip) ** .7 * (1 - t * .75), d = (.92 - r) / Math.max(.01, w); const on = u > 0 && u < 1 && d > 0 && d < 1 ? 1 : 0; return [1 - .25 * d, on * (1 - d) ** .8 * clamp((u - t * .75) * 5) * clamp(1.25 - t)]; }),
  ...strip('bolt', 6, 64, (t, f) => { const k = []; let q = 0; for (let n = 0; n <= 16; n++) { k.push(q * Math.sin(Math.PI * n / 16)); q = (h2(n, f, 77) - .5) * .8; } return (x, y) => { const v = (y + 1) * 8, n = Math.min(15, Math.floor(v)), c = k[n] + (k[n + 1] - k[n]) * (v - n), d = Math.abs(x - c), b = n > 5 && n < 12 ? Math.abs(x - c - (v - 6) * .11 * (f % 2 ? 1 : -1)) : 9; return [1, Math.max(clamp(1.3 - d / .045), Math.exp(-d * d / .012) * .5, v > 6 ? clamp(1.2 - b / .035) * .7 * clamp((12 - v) / 5) : 0)]; }; }),
  ...strip('splash', 5, 48, t => (x, y) => { const a = Math.atan2(y, x), r = Math.hypot(x, y), R = .25 + .7 * t, sp = R + .22 * Math.abs(Math.cos(a * 4 + 1)) ** 4 * (1 - t * .4), d = (r - sp) / (.16 * (1 - t * .6)); return [.75 + .35 * (y < 0 ? 1 : 0), r < sp ? clamp(.85 - t) * .7 + Math.exp(-d * d * 3) * (1 - t * .7) : Math.exp(-d * d * 6) * (1 - t * .7)]; }),
  ['hex', 64, (x, y) => { const q = Math.max(Math.abs(x), Math.abs(x) * .5 + Math.abs(y) * .866); return [1, q < .9 ? q > .72 ? 1 : .22 + .2 * q : 0]; }],
  ['petal', 16, (x, y) => { const w = .62 * Math.sin(Math.PI * clamp((y + 1) / 2)) ** .8; return [.72 + .28 * (x > 0 ? 1 : 0) - .12 * (Math.abs(x) < .1 ? 1 : 0), Math.abs(x) < w && y > -.95 ? 1 : 0]; }],
  ['feather', 32, (x, y) => { const w = .34 * Math.sin(Math.PI * clamp((y + 1) / 2)) ** .55, b = Math.abs(((y + Math.abs(x) * .9) * 9) % 1); return [Math.abs(x) < .05 ? .7 : b < .22 ? .82 : 1, Math.abs(x) < w && y < .72 ? 1 : Math.abs(x) < .05 && y < .98 ? 1 : 0]; }],
  ['bubble', 16, (x, y) => { const r = Math.hypot(x, y); return [1, r < .9 ? r > .68 ? .85 : Math.hypot(x + .3, y + .32) < .2 ? 1 : .16 : 0]; }],
  ['gear', 32, (x, y) => { const r = Math.hypot(x, y), a = Math.atan2(y, x), R = .68 + (Math.cos(a * 8) > .1 ? .22 : 0); return [r > .5 ? 1 : .8, r < R && r > .26 && (r > .5 || r < .38 || Math.abs(Math.cos(a * 2)) > .93) ? 1 : 0]; }],
  ['trefoil', 64, (x, y) => { const r = Math.hypot(x, y), a = Math.atan2(y, x) + Math.PI / 2; return [1, r < .17 || r > .28 && r < .95 && Math.cos(a * 3) > .02 ? 1 : 0]; }],
  ['atom', 96, (x, y) => { let v = Math.exp(-(x * x + y * y) / .018); for (const t of [0, 1.047, 2.094]) { const u = x * Math.cos(t) + y * Math.sin(t), w = -x * Math.sin(t) + y * Math.cos(t), e = Math.abs(Math.hypot(u / .92, w / .34) - 1); v = Math.max(v, clamp(1.25 - e / .07)); } return [1, v]; }],
  ['ripple', 128, (x, y) => { const r = Math.hypot(x, y), d = (r - .9) / .045, e = (r - .68) / .04; return [1, r < 1 ? Math.max(Math.exp(-d * d), .4 * Math.exp(-e * e)) : 0]; }],
  ['shaft', 128, (x, y) => { const e = clamp((y + 1) / 1.5), f = clamp((1 - y) / .5); return [1, Math.exp(-x * x / .07) * e * e * (3 - 2 * e) * f * f * (3 - 2 * f) * clamp((1 - Math.abs(x)) * 3)]; }],
  ['twinkle', 64, (x, y) => { const v = Math.exp(-Math.abs(x) * 16) * clamp(1 - Math.abs(y)) + Math.exp(-Math.abs(y) * 16) * clamp(1 - Math.abs(x)), r = Math.hypot(x, y); return [1, clamp(v * 1.3 + Math.exp(-r * r / .02))]; }],
  ...strip('rune', 6, 16, (t, f) => { const g = ['0110010110010110', '1001011001101001', '1110100011100010', '0100111001001110', '1011101000101110', '0111010001111000'][f]; return (x, y) => { const c = Math.floor((x + 1) * 2), r = Math.floor((y + 1) * 2); return [1, g[Math.min(15, r * 4 + c)] === '1' ? 1 : 0]; }; }),
  ['leaf', 16, (x, y) => { const w = .5 * Math.sin(Math.PI * clamp((y + 1) / 2)) ** 1.2; return [Math.abs(x) < .08 ? .6 : x > 0 ? 1 : .82, Math.abs(x) < w ? 1 : 0]; }],
  ['flake', 16, (x, y, i, j) => { const r = Math.hypot(x * 1.2, y) + (h2(i >> 1, j >> 1, 41) - .5) * .5; return [.7 + .3 * h2(i, j, 3), r < .62 ? 1 : 0]; }],
  ['snow', 16, (x, y, i, j) => { const a = Math.abs(i - 7.5), b = Math.abs(j - 7.5); return [1, a < 1 && b < 7.5 || b < 1 && a < 7.5 || Math.abs(a - b) < .6 && a < 5.5 ? 1 : 0]; }],
  ['spore', 16, (x, y) => { const r = Math.hypot(x, y), a = Math.atan2(y, x); return [r < .42 ? 1 : .7, r < .45 ? 1 : r < .85 && Math.cos(a * 7) > .72 ? .8 : 0]; }],
  ['crack', 48, (x, y) => { const r = Math.hypot(x, y), a = Math.atan2(y, x); let v = 0; for (let k = 0; k < 7; k++) { const t = k * .9 + h2(k, 1, 9) * .6 - 3.1, w = (vn(r * 7, k, 3) - .5) * .5; let d = Math.abs(Math.atan2(Math.sin(a - t - w), Math.cos(a - t - w))) * r; if (r < .55 + .4 * h2(k, 2, 9)) v = Math.max(v, clamp(1.4 - d / .035 / (1.2 - r))); } return [1, v]; }],
  ['dial', 48, (x, y) => { const r = Math.hypot(x, y), a = Math.atan2(y, x); const tick = r > .7 && r < .84 && Math.abs(Math.sin(a * 6)) < .1; return [1, Math.abs(r - .92) < .045 || tick || Math.abs(x) < .04 && y < 0 && y > -.62 || Math.abs(y) < .04 && x > 0 && x < .42 ? 1 : 0]; }],
  ['wisp', 64, (x, y) => { const c = Math.sin(y * 3) * .22, d = Math.abs(x - c); return [1, clamp(1 - d / (.05 + .3 * clamp((y + 1) / 2))) * clamp((1 - Math.abs(y)) * 2)]; }],
  ['comet', 64, (x, y) => { const h = Math.hypot(x, y + .55), t = clamp((y + .5) / 1.4); return [1, Math.max(clamp(1 - h / .36), y > -.55 ? clamp(1 - Math.abs(x) / (.3 * (1 - t))) * (1 - t) * .8 : 0)]; }],
  ['grid', 48, (x, y) => { const q = Math.max(Math.abs(x), Math.abs(y)); const l = Math.min(Math.abs((x * 3) % 1), 1 - Math.abs((x * 3) % 1), Math.abs((y * 3) % 1), 1 - Math.abs((y * 3) % 1)); return [1, q < .96 ? (l < .09 ? .9 : .1) * clamp(1.15 - Math.hypot(x, y)) : 0]; }],
  ['goo', 32, (x, y, i, j) => { const r = Math.hypot(x, y * 1.05) + (vn(Math.atan2(y, x) * 1.8 + 5, 1, 61) - .5) * .45; return [Math.hypot(x + .25, y + .3) < .16 ? 1.3 : .7 + .25 * (y < 0 ? 1 : 0), r < .72 ? .92 : 0]; }],
];
const BOARD = LIST.map(([n, s, f]) => { const im = draw(s, f); im.save(mc.abs(`${A}textures/particle/mote_${n}.png`)); return [n, im]; });
mc.json(`${A}particles/mote.json`, { textures: LIST.map(([n]) => `uranium:mote_${n}`) });
// nom -> [premier numero, nombre d'images], lu par vfx_catalogue.js
const TEX = {}; LIST.forEach(([n, , , g], i) => { const k = g || n; TEX[k] = TEX[k] ? [TEX[k][0], TEX[k][1] + 1] : [i, 1]; });
TEX.smoke = [3, 3]; // trois fumees tirees au hasard
require('fs').writeFileSync(__dirname + '/vfx_textures.json', JSON.stringify({ count: LIST.length, tex: TEX }));
mc.element('UraniumVfx', 'code', { reg: 'uranium_vfx', locked: true, path: mc.R.mod_elements.find(e => e.name === 'UraniumBosses').path, files: [`${J}UraniumVfx.java`] });
mc.element('UraniumVfxWorld', 'code', { reg: 'uranium_vfx_world', locked: true, path: mc.R.mod_elements.find(e => e.name === 'UraniumBosses').path, files: [`${J}UraniumVfxWorld.java`] });
mc.save();
if (process.argv[2]) sheet(BOARD.map(([n, im]) => { const b = new Img(im.w, im.h); for (let y = 0; y < im.h; y++) for (let x = 0; x < im.w; x++) { const c = im.get(x, y), a = c[3] / 255; b.set(x, y, [0, 1, 2].map(k => 40 + (c[k] - 40) * a)); } return [n, b]; }), process.argv[2], { cols: 12, cell: 110 });
