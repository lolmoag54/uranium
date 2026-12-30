// Controleur de stockage et baie de calcul dans le style du datacenter (2026-12-30). MCreator FERME.
// node tools/atelier/serveurs.js [planche.png]      Seulement les modeles et textures des deux blocs ; le haut de la baie montee est dans ateliers_modeles.js (server_rack).
const mc = require('./mc.js'), { cube: c, model, quads, M } = require('./blocks.js'), { hex, h2, sheet } = require('./art.js'), { render } = require('./view.js'), { A } = mc;
const CYAN = '#5ad8ff', GREEN = '#58d26e', AMBER = '#ffb84a', RED = '#ff4b3a', VIOLET = '#b58cff', STEEL = M.paint('#7d868f', .12), SHELL = M.paint('#343a42', .18), n = k => Array.from({ length: k }, (_, i) => i);
const px = f => Object.assign((x, y, w, h, s) => { const r = f(x, y, w, h, s); return typeof r === 'string' ? [...hex(r), 0] : r; }, { px: 8 }), lit = col => [...hex(col), 1];
/** Voyant : meme taille dans l'atlas quel que soit son etat, car les etats d'un bloc partagent un seul modele. */
const led = col => px(() => col ? lit(col) : '#1b2026'), T = (k = 12) => ({ light: k, thin: true });
/** Coque commune : socle, toit, flancs, dos, comme la baie de stockage. */
const shell = [
  c(0, 0, 0, 16, 2, 16, SHELL), c(0, 14, 0, 16, 2, 16, SHELL, { faces: { up: M.vent } }), c(0, 2, .4, 1.4, 12, 15.6, SHELL, { faces: { west: M.panel } }), c(14.6, 2, .4, 1.4, 12, 15.6, SHELL, { faces: { east: M.panel } }), c(1.4, 2, 14.6, 13.2, 12, 1.4, M.dark, { faces: { south: M.grate } }),
  c(11, .5, -.15, 4, 1, .15, M.hazard, { thin: true }), ...[2.6, 6.2, 9.8, 13].flatMap(y => [c(.5, y, .25, .4, .4, .15, STEEL, { thin: true }), c(15.1, y, .25, .4, .4, .15, STEEL, { thin: true })]),
];

// ------------------------------------------------------------------ baie de calcul : quatre lames, chacune ses ailettes, ses deux puces et sa rampe de voyants
const blade = (st, i) => px((x, y, w, h) => {
  if (y === 0) return '#6d7781'; if (y >= h - 1) return '#0d0f12'; if (x < 3 || x >= w - 3) return y % 6 === 3 ? '#0c0e11' : '#4a525b';
  if (x < 24) { const u = x - 5, v = y - 4; if (u >= 0 && u < 16 && v >= 0 && v < h - 9) return u % 4 === 3 || v % 4 === 3 ? '#22282f' : st && h2(u >> 2, v >> 2, i + 5) > .3 ? lit(st === 2 ? RED : h2(u >> 2, v >> 2, i) > .75 ? AMBER : CYAN) : '#15191d'; return '#2b3138'; }
  if (x > w - 32 && x < w - 5) { const cx = (x - w + 32) % 14 - 6.5, cy = y - h / 2 + .5, r = Math.hypot(cx, cy); return r < 1.5 ? '#8d969f' : r < 5.6 ? (Math.atan2(cy, cx) * 3 / Math.PI + r * .4 + 9) % 1 < .5 ? '#3c444c' : '#101317' : r < 6.6 ? '#59626c' : '#2b3138'; }
  return y > 2 && y < h - 3 ? x % 3 === 0 ? '#0c0e11' : x % 3 === 1 ? '#59626c' : '#343b43' : '#2b3138';
});
const rack = st => [...shell, c(1.4, 2, 3, 13.2, 12, 1, M.dark),
  ...n(4).flatMap(i => { const y = 2.35 + i * 2.9; return [c(1.6, y, 1, 12.8, 2.5, 2, M.gun, { faces: { north: blade(st, i) } }), c(1.7, y + .5, .5, .5, 1.5, .5, STEEL, { thin: true }), c(13.8, y + .5, .5, .5, 1.5, .5, STEEL, { thin: true })]; }),
  c(1, 14.7, -.15, 14, .5, .15, led(st === 2 ? RED : st ? VIOLET : null), T(14)), c(1, .8, -.15, 2.4, .5, .15, led(st === 2 ? RED : st ? GREEN : null), T()),
  c(2.6, 2, 15.6, 1.2, 12, .9, M.paint('#2f6f9a', .1)), c(12.2, 2, 15.6, 1.2, 12, .9, M.paint('#a8562a', .1)),
];

// ------------------------------------------------------------------ controleur : coeur du reseau, un cadran entre deux panneaux de brassage
const dial = on => px((x, y, w, h) => {
  const X = x - w / 2 + .5, Y = y - h / 2 + .5, r = Math.hypot(X, Y), a = Math.atan2(Y, X), R = h / 2;
  if (r > R - 1 && r < R + 1) return '#59626c';
  if (r < R) { if (!on) return r < 5 ? '#20262c' : Math.round(r) % 7 === 0 ? '#1a2026' : '#0b0d10'; if (r < 4) return lit('#dff8ff'); if (r < 7) return lit(CYAN); const s = Math.floor((a / Math.PI + 1) * 12); if (r > R - 6 && r < R - 2) return (a / Math.PI + 1) * 12 % 1 < .25 ? '#0b1418' : lit(h2(s, 1, 4) > .75 ? AMBER : h2(s, 2, 4) > .3 ? CYAN : '#1d5a6e'); if (r > R - 10 && r < R - 8 || Math.abs(Math.sin(a * 3)) < .09) return [...hex('#2f7f99'), .8]; return [...hex('#0a1a20'), .6]; }
  if (y % 6 === 3 && Math.abs(X) > R + 4 && Math.abs(X) < w / 2 - 4) return on && h2(x >> 2, y, 8) > .35 ? lit(h2(x >> 2, y, 3) > .8 ? AMBER : GREEN) : '#2a3138';
  return x === 0 || y === 0 || x === w - 1 || y === h - 1 ? '#59626c' : '#14181c';
});
const ports = (on, p) => px((x, y, w, h) => { if (y === 0) return '#6d7781'; if (y === h - 1) return '#0d0f12'; const u = (x - 3) % 8, k = Math.floor((x - 3) / 8); if (x < 3 || x >= w - 3 || u > 5) return '#343b43'; if (y === 2) return on && (u === 1 || u === 4) ? lit(h2(k, u, p) > .4 ? GREEN : AMBER) : '#20262c'; return y > 3 && y < h - 2 ? y === h - 3 ? '#c9a24a' : '#0b0d10' : '#343b43'; });
const CORD = [CYAN, AMBER, '#d2609a', GREEN, VIOLET].map(x => M.paint(x, .05));
const core = on => [...shell, c(1.4, 2, 3.2, 13.2, 12, 1, M.dark),
  c(1.6, 5, 1.2, 12.8, 6.2, 2, M.gun, { faces: { north: dial(on) } }), c(1.6, 11.6, 1, 12.8, 1.8, 2, M.gun, { faces: { north: ports(on, 1) } }), c(1.6, 2.6, 1, 12.8, 1.8, 2, M.gun, { faces: { north: ports(on, 2) } }),
  ...n(5).flatMap(i => { const x = 2.3 + i * .95 + (i > 2 ? 6 : 0); return [c(x, 3, .5, .45, 9.2, .4, CORD[i], { thin: true }), c(x - .1, 11.9, .4, .65, .7, .6, M.dark, { thin: true }), c(x - .1, 2.9, .4, .65, .7, .6, M.dark, { thin: true })]; }),
  c(1, 14.7, -.15, 14, .5, .15, led(on ? CYAN : null), T(14)), c(1, .8, -.15, 2.4, .5, .15, led(on ? GREEN : null), T()),
  c(4, 16, 5, 8, .5, 6, M.dark, { faces: { up: M.grate } }), c(5.5, 16.5, 7.3, 5, .4, 1.4, led(on ? CYAN : null), T(10)),
];

// ------------------------------------------------------------------ sorties : les noms des etats (default, on, fault) restent ceux de MCreator
const bm = (file, id, tex) => mc.json(`${A}models/block/${file}.json`, { parent: `uranium:custom/${id}`, textures: { all: `uranium:block/${tex}`, particle: `uranium:block/${tex}`, 0: `uranium:block/${tex}` } });
function out(id, shape, seed, states) { // [nom de l'etat, valeur, texture, modele]
  for (const [, v, tex] of [...states].reverse()) model(id, shape(v), seed, tex);
  mc.json(`models/${id}.json.textures`, { mappings: Object.fromEntries(states.map(([name, , tex]) => [name, { name, map: { 0: tex, particle: tex } }])) });
  for (const [, , tex, file] of states) bm(file, id, tex);
}
out('server_rack', rack, 470, [['default', 0, 'server_rack', 'server_rack'], ['on', 1, 'server_rack_on', 'server_rack_0'], ['fault', 2, 'server_rack_fault', 'server_rack_1']]);
out('storage_controller', core, 471, [['default', false, 'storage_controller', 'storage_controller'], ['on', true, 'storage_controller_on', 'storage_controller_0']]);
if (process.argv[2]) sheet([['rack', rack(0)], ['rack on', rack(1)], ['rack fault', rack(2)], ['core', core(false)], ['core on', core(true)], ['core back', core(true), 35]].map(([t, b, yaw = 205]) => [t, render(quads(b, 470), { w: 460, h: 460, yaw, pitch: 20 })]), process.argv[2], { cols: 3, cell: 460 });
