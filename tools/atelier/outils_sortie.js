// Ecrit les outils de outils.js : icones, textures, modeles en relief, elements MCreator. Lance par outils.js (MCreator FERME). DRY=1 : rien n'est ecrit, sauf la planche.
const { paint, TOOLS } = require('./outils.js'), { Img, sheet } = require('./art.js'), { render } = require('./view.js'), mc = require('./mc.js'), { A, D, J } = mc, DRY = !!process.env.DRY, BOARD = [];
const hand = (rotation, translation, k) => ({ rotation, translation, scale: [k, k, k] });
/** Memes prises que « item/handheld » du jeu ; k (vu de l'exterieur) et q (a la premiere personne) agrandissent autour de la poignee, qui reste dans la main. */
const HELD = (k = 1, q = 1) => { const T = [0, 4 + 5.92 * (k - 1), .5 - 1.05 * (k - 1)].map(v => +v.toFixed(3)), P = [1.13, 3.2 + 4.5 * (q - 1), 1.13 + 1.65 * (q - 1)].map(v => +v.toFixed(3)); return { thirdperson_righthand: hand([0, -90, 55], T, +(.85 * k).toFixed(3)), thirdperson_lefthand: hand([0, 90, -55], T, +(.85 * k).toFixed(3)), firstperson_righthand: hand([0, -90, 25], P, +(.68 * q).toFixed(3)), firstperson_lefthand: hand([0, 90, -25], P, +(.68 * q).toFixed(3)) }; };

/** Chaque pixel devient du relief : rectangles de meme epaisseur et de meme lueur, faces cachees retirees. */
function relief({ Z, Q, N, im }) {
  const p = 16 / N, L = Float32Array.from(Z, z => Math.max(0, Math.round(z * 4) / 4)), full = (x, y) => x >= 0 && y >= 0 && x < N && y < N && im.get(x, y)[3] > 0, done = new Uint8Array(N * N), el = [], r = v => +v.toFixed(4);
  for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) {
    const n = y * N + x; if (done[n] || !full(x, y)) continue; const same = (a, b) => full(a, b) && !done[b * N + a] && L[b * N + a] === L[n] && Q[b * N + a] === Q[n];
    let w = 1, h = 1; while (same(x + w, y)) w++; grow: for (;; h++) for (let i = 0; i < w; i++) if (!same(x + i, y + h)) break grow;
    for (let j = 0; j < h; j++) for (let i = 0; i < w; i++) done[(y + j) * N + x + i] = 1;
    const z = Math.max(.12, L[n] * .36), t = '#0', u = (a, b, c, d) => ({ uv: [a, b, c, d].map(v => r(v * p)), texture: t }), F = { north: u(x + w, y, x, y + h), south: u(x, y, x + w, y + h) }, deep = (a, b) => full(a, b) && L[b * N + a] >= L[n], all = (k, f) => Array.from({ length: k }, (_, i) => i).every(f);
    if (!all(h, i => deep(x - 1, y + i))) F.west = u(x, y, x + 1, y + h); if (!all(h, i => deep(x + w, y + i))) F.east = u(x + w - 1, y, x + w, y + h); if (!all(w, i => deep(x + i, y - 1))) F.up = u(x, y, x + w, y + 1); if (!all(w, i => deep(x + i, y + h))) F.down = u(x, y + h - 1, x + w, y + h);
    el.push({ from: [r(x * p), r(16 - (y + h) * p), r(8 - z)], to: [r((x + w) * p), r(16 - y * p), r(8 + z)], ...(Q[n] ? { light_emission: 15 } : {}), faces: F });
  }
  return el;
}
function preview(el, im) { const N = im.w, q = []; for (const e of el) { const [a, b] = [e.from, e.to], P = (i, j, k) => [i ? b[0] : a[0], j ? b[1] : a[1], k ? b[2] : a[2]], V = { north: [P(1, 1, 0), P(0, 1, 0), P(0, 0, 0), P(1, 0, 0)], south: [P(0, 1, 1), P(1, 1, 1), P(1, 0, 1), P(0, 0, 1)], west: [P(0, 1, 0), P(0, 1, 1), P(0, 0, 1), P(0, 0, 0)], east: [P(1, 1, 1), P(1, 1, 0), P(1, 0, 0), P(1, 0, 1)], up: [P(0, 1, 0), P(1, 1, 0), P(1, 1, 1), P(0, 1, 1)], down: [P(0, 0, 1), P(1, 0, 1), P(1, 0, 0), P(0, 0, 0)] }; for (const [d, f] of Object.entries(e.faces)) q.push({ v: V[d], uv: f.uv.map(v => v * N / 16), tex: im }); } return render(q, { w: 208, h: 208, yaw: 32, pitch: 14 }); }

function write(id, big, icon, k = 1, q = 1) {
  const el = relief(big), credit = "Made with the mod's workshop script (tools/atelier)", display = HELD(k, q), to = m => ({ type: 'minecraft:model', model: `uranium:item/${m}` });
  BOARD.push([id, icon], [id + ' (' + el.length + ')', preview(el, big.im)]); if (DRY) return;
  icon.save(mc.abs(`${A}textures/item/${id}.png`)); const lit = new Img(big.N, big.N, big.im.d.slice()); for (let i = 0; i < lit.d.length; i++) if (i % 4 < 3) lit.d[i] = Math.min(255, lit.d[i] * 1.32 + 4); lit.save(mc.abs(`${A}textures/block/${id}.png`)); // tenu en main, le jeu eclaire le flanc de l'objet a moitie
  mc.json(`models/${id}.json`, { credit, textures: { 0: id, particle: id }, elements: el, display }); mc.json(`models/${id}.json.textures`, { mappings: { default: { name: 'default', map: { 0: id, particle: id } } } }); mc.json(`${A}models/custom/${id}.json`, { credit, elements: el, display });
  mc.json(`${A}models/item/${id}.json`, { parent: `uranium:custom/${id}`, textures: { 0: `uranium:block/${id}`, particle: `uranium:item/${id}` } }); mc.json(`${A}models/item/${id}_gui.json`, { parent: 'item/generated', textures: { layer0: `uranium:item/${id}` } });
  mc.json(`${A}items/${id}.json`, { model: { type: 'minecraft:select', property: 'minecraft:display_context', cases: [{ when: ['gui', 'fixed', 'ground'], model: to(id + '_gui') }], fallback: to(id) } });
}

// ------------------------------------------------------------------ les vingt outils : ceux en uranium et en polonium etaient de simples images, ils ont maintenant leur modele comme les autres
Object.entries(TOOLS).forEach(([id, parts], q) => {
  const t = paint(parts, 32, q * 13 + 5); write(id, t, t.im); if (DRY) return;
  const el = id.split('_').map(w => w[0].toUpperCase() + w.slice(1)).join(''), f = `elements/${el}.mod.json`, o = JSON.parse(mc.read(f)); Object.assign(o.definition, { renderType: 1, texture: id, customModelName: `${id}:default`, guiTexture: id }); mc.json(f, o);
  const e = mc.R.mod_elements.find(x => x.name === el), g = `${A}models/item/${id}_gui.json`; if (!e.metadata.files.includes(g)) e.metadata.files.push(g);
});

if (!DRY) mc.save();
if (process.argv[2]) sheet(BOARD, process.argv[2], { cols: 10, cell: 128 });
