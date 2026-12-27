// Particules du mod (2026-12-27, demande de Paul) : textures blanches ou grises, teintees en jeu par UraniumVfx. MCreator FERME.
// node tools/atelier/vfx.js [planche.png]    L'ordre de LIST est celui des constantes SPARK, GLOW... de UraniumVfx.java : ajouter a la fin.
const mc = require('./mc.js'), { Img, sheet, fbm, vn, h2, clamp } = require('./art.js'), { A, J } = mc;
const draw = (n, f) => { const im = new Img(n, n); for (let y = 0; y < n; y++) for (let x = 0; x < n; x++) { const [v, a] = f((x + .5) / n * 2 - 1, (y + .5) / n * 2 - 1, x, y); if (a > .01) im.set(x, y, [255 * clamp(v), 255 * clamp(v), 255 * clamp(v)], Math.round(255 * clamp(a))); } return im; };
const puff = s => (x, y, i, j) => { const r = Math.hypot(x, y) + (fbm(i / 5, j / 5, s) - .5) * .9; return [.72 + .5 * fbm(i / 6, j / 6, s + 3) - .22 * y, clamp((1 - r) * 2.2) * .85]; };
const LIST = [
  ['spark', 16, (x, y) => { const w = .16 * (1 - Math.abs(y)); return [1, Math.abs(y) < 1 ? clamp(1.5 - Math.abs(x) / Math.max(.03, w)) * (1 - Math.abs(y) ** 2) : 0]; }],
  ['glow', 32, (x, y) => { const r = Math.hypot(x, y); return [1, clamp(1 - r) ** 2.2]; }],
  ['star', 32, (x, y) => { const r = Math.hypot(x, y), a = Math.atan2(y, x), k = .3 + .7 * Math.abs(Math.cos(a * 2.5 + .4)) ** 5 + .12 * vn(a * 3, 2, 5); return [1, clamp((k - r) * 3.2)]; }],
  ['smoke_a', 32, puff(11)], ['smoke_b', 32, puff(29)], ['smoke_c', 32, puff(47)],
  ['ring', 64, (x, y) => { const r = Math.hypot(x, y), d = (r - .86) / .1; return [1, r < 1 ? Math.max(Math.exp(-d * d * 2), clamp(r - .2) * .28 * (r < .86 ? 1 : 0)) : 0]; }],
  ['scorch', 32, (x, y, i, j) => { const r = Math.hypot(x, y) + (vn(Math.atan2(y, x) * 2.4 + 9, 3, 7) - .5) * .5 + (h2(i, j, 3) - .5) * .12; return [.16 + .2 * h2(i, j, 8), clamp((.9 - r) * 1.7) * .85]; }],
  ['drop', 16, (x, y) => { const r = Math.hypot(x, y * .8); return [.8 + .3 * (y < 0 ? 1 : 0), r < .55 ? .85 : 0]; }],
  ['bit', 8, (x, y) => { const e = Math.max(Math.abs(x), Math.abs(y)); return [e < .5 ? 1 : .75, e < .8 ? e < .5 ? 1 : .45 : 0]; }],
  ['shard', 16, (x, y) => [.6 + .4 * (x - y > 0 ? 1 : 0), y > -.8 && y < .7 && Math.abs(x + y * .25) < .5 * (1 - Math.abs(y + .1) * .8) ? 1 : 0]],
  ['fire', 32, (x, y, i, j) => { const r = Math.hypot(x, y * .9) + (fbm(i / 4, j / 6, 71) - .5) * 1.1; return [1 - .35 * r, clamp((.85 - r) * 2.6)]; }],
];
const BOARD = LIST.map(([n, s, f]) => { const im = draw(s, f); im.save(mc.abs(`${A}textures/particle/mote_${n}.png`)); return [n, im]; });
mc.json(`${A}particles/mote.json`, { textures: LIST.map(([n]) => `uranium:mote_${n}`) });
mc.element('UraniumVfx', 'code', { reg: 'uranium_vfx', locked: true, path: mc.R.mod_elements.find(e => e.name === 'UraniumBosses').path, files: [`${J}UraniumVfx.java`] });
mc.save();
if (process.argv[2]) sheet(BOARD.map(([n, im]) => { const b = new Img(im.w, im.h); for (let y = 0; y < im.h; y++) for (let x = 0; x < im.w; x++) { const c = im.get(x, y), a = c[3] / 255; b.set(x, y, [0, 1, 2].map(k => 40 + (c[k] - 40) * a)); } return [n, b]; }), process.argv[2], { cols: 6, cell: 140 });
