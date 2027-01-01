// Kaijus (2026-12-31) : maillages, peaux, appat sismique, recette, arbre. MCreator FERME, puis tabs.js.
// node tools/atelier/kaijus.js apercu <dossier>   : images seulement, rien n'est ecrit dans le projet
// node tools/atelier/kaijus.js                    : ecrit tout.      Logique : UraniumKaiju.java. Modeles : kaijus_modeles.js.
const fs = require('fs'), path = require('path'), F = require('./facettes.js'), L = require('./engins_pieces.js'), MODELS = require('./kaijus_modeles.js')(L), { Img, hex, mix, mul, h2, fbm, cells } = require('./art.js'), { render } = require('./view.js');
const PREVIEW = process.argv[2] === 'apercu' ? process.argv[3] : null;

// ------------------------------------------------------------------ peaux : ecailles (cellules), roche, corne. k = 3 : arete
const hide = (a, b, s, q = 9) => (x, y, k) => { const [e, id] = cells(x / q, y / q, s); let c = mix(hex(a), hex(b), Math.floor(id * 4) / 3); c = mul(c, (e < .1 ? .55 : e > .5 ? 1.12 : 1) * (.94 + .12 * h2(x, y, s + 1))); return k === 3 ? mul(c, 1.12) : c; };
const rock = (a, b, s) => (x, y, k) => { const n = fbm(x / 11, y / 17, s); return mul(mix(hex(a), hex(b), Math.floor(n * 5) / 4), (h2(x >> 1, y >> 1, s + 2) > .93 ? .7 : 1) * (k === 3 ? 1.25 : 1) * (.93 + .14 * h2(x, y, s + 3))); };
const horn = (a, b, s) => (x, y, k) => mul(mix(hex(a), hex(b), Math.floor(fbm(x / 26, y / 4, s) * 5) / 4), (k === 3 ? 1.12 : 1) * (.95 + .1 * h2(x, y, s + 1)));
// vegetal : ecorce fendue dans la longueur, mousse en brins, peau lisse tachetee
const bark = (a, b, s) => (x, y, k) => { const n = fbm(x / 5, y / 30, s), r = Math.abs(n * 6 % 1 - .5); return mul(mix(hex(a), hex(b), Math.floor(n * 5) / 4), (r < .09 ? .5 : 1) * (k === 3 ? 1.2 : 1) * (.92 + .14 * h2(x, y, s + 1))); };
const moss = (a, b, s) => (x, y, k) => mul(mix(hex(a), hex(b), Math.floor((fbm(x / 9, y / 12, s) * .6 + h2(x >> 1, y >> 2, s + 1) * .4) * 5) / 4), (k === 3 ? 1.1 : 1) * (.93 + .12 * h2(x, y, s + 2)));
const skin = (a, b, s) => (x, y, k) => mul(mix(hex(a), hex(b), Math.floor(fbm(x / 20, y / 20, s) * 6) / 5), (h2(x >> 2, y >> 2, s + 1) > .95 ? 1.18 : 1) * (k === 3 ? 1.12 : 1) * (.96 + .07 * h2(x, y, s + 2)));
const SKIN = {
  testudon: { paint: rock('#3b3f47', '#5a5d63', 301), paintd: hide('#4b3a34', '#6b5146', 302), dark: rock('#1d1e22', '#33343a', 303), canvas: horn('#8d7a5f', '#bba98a', 304) },
  ardevor: { paint: hide('#8b93a0', '#b7bec7', 311, 6), paintd: hide('#4a5262', '#69728a', 312, 6), dark: horn('#22252d', '#3c414d', 313), canvas: horn('#c9c2b0', '#e8e3d6', 314) },
  pagurok: { paint: hide('#a2492c', '#c96f3c', 321, 11), paintd: hide('#6d2c22', '#8f4230', 322, 11), dark: horn('#241c1e', '#43302e', 323), canvas: rock('#8f8f86', '#b9b8ac', 324) },
  voltigar: { paint: hide('#26343f', '#3f5666', 331, 7), paintd: hide('#b5562a', '#dd8440', 332, 8), dark: rock('#16191f', '#2d323b', 333), canvas: horn('#c6c1b4', '#efe9dc', 334) },
  // ecorce, mousse (deux tons), chapeau (flanc, sommet, bourrelet), griffes, pieds et dents, plaie
  mycodon: { paint: bark('#2a211d', '#54402f', 341), paintd: moss('#2b331b', '#4f5c2a', 342), grate: moss('#47502a', '#7d7f40', 345), dark: skin('#701a18', '#a8341c', 343), brass: skin('#3f1014', '#6e1a18', 346), rust: skin('#b8743a', '#dca860', 347), canvas: horn('#a8987a', '#dccfae', 344), bone: skin('#cdbf9c', '#eee4c8', 348), cloth: skin('#1a0d0c', '#3a1712', 349) } };

const bySize = l => { const S = new Map(); for (const { v, g } of l) { const b = S.get(g) || S.set(g, [1e9, 1e9, 1e9, -1e9, -1e9, -1e9]).get(g); for (const q of v) for (let i = 0; i < 3; i++) { b[i] = Math.min(b[i], q[i]); b[i + 3] = Math.max(b[i + 3], q[i]); } }
  const D = new Map([...S].map(([g, b]) => [g, Math.hypot(b[3] - b[0], b[4] - b[1], b[5] - b[2])])); return l.map((f, i) => [f, i]).sort(([a, i], [b, j]) => D.get(b.g) - D.get(a.g) || a.g - b.g || i - j).map(x => x[0]); };
const BUILT = {};
for (const [id, make] of Object.entries(MODELS)) {
  const g = make(), org = {}; for (const k of Object.keys(g.m)) { if (!g.m[k].length) { delete g.m[k]; continue; } const b = g.bones[k.replace(/^(glow|lamp)_/, '')]; if (!b) throw new Error(`${id} : objet ${k} sans os`); org[k] = b.at; }
  for (const [n, b] of Object.entries(g.bones)) if (b.parent && !g.bones[b.parent]) throw new Error(`${id} : os ${n} sans parent`);
  const tex = L.ATLAS.image(SKIN[id]); BUILT[id] = { g, org, tex, quads: F.flat(g.m, tex, org) };
}
// l'appat : un pieu sismique
const bait = (() => { const g = new L.Rig(); g.bone('hull', '', [0, 0, 0]).cyl(-9, 0, .3, 2.2, 'steel', { axis: 'y', n: 8 }).cyl(0, 2, 4.4, 4, 'dark', { axis: 'y', n: 10 }).cyl(2, 11, 2.5, 2.5, 'paint', { axis: 'y', n: 10 }).cyl(4, 5.4, 3.2, 3.2, 'melt', { axis: 'y', n: 10 }).cyl(7.6, 9, 3.2, 3.2, 'melt', { axis: 'y', n: 10 }).cyl(11, 13, 3.6, 3, 'dark', { axis: 'y', n: 10 }); g.two(s => g.box(s * 5 - .7, 1, -.7, s * 5 + .7, 12, .7, 'steel', .2).box(Math.min(0, s * 5), 11, -.6, Math.max(0, s * 5), 12.4, .6, 'steel', .2)); return F.flat(g.m, L.ATLAS.image(), {}); })();
const icon = quads => { const K = 4, N = 64, big = render(quads, { w: N * K, h: N * K, yaw: 215, pitch: 18, roll: 24, bg: null, pad: K * 2 }), o = new Img(N, N); for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) { let n = 0, t = [0, 0, 0]; for (let j = 0; j < K; j++) for (let i = 0; i < K; i++) { const p = big.get(x * K + i, y * K + j); if (p[3]) { n++; t = t.map((v, k) => v + p[k]); } } if (n >= K * K * .4) o.set(x, y, [...mul(t, 1.2 / n).map(v => Math.min(255, v)).slice(0, 3), 255]); } return o; };

for (const [id, { g }] of Object.entries(BUILT)) console.log(id, g.faces, 'faces,', Object.keys(g.bones).length, 'os');
if (PREVIEW) {
  fs.mkdirSync(PREVIEW, { recursive: true });
  for (const [id, b] of Object.entries(BUILT)) for (const [v, yaw, pitch] of [['trois_quarts', 215, 14], ['profil', 90, 4], ['face', 180, 6]]) render(b.quads, { w: 640, h: 560, yaw, pitch }).save(path.join(PREVIEW, `${id}_${v}.png`));
  icon(bait).save(path.join(PREVIEW, 'appat.png')); return;
}

const mc = require('./mc.js'), { A, J } = mc, { craft } = require('./blocks.js'), P = '~/kaijus', TAB = 'Colossuscreativetab', MESH = `${A}vehicle_meshes/`;
for (const [id, { g, tex }] of Object.entries(BUILT)) {
  tex.save(mc.abs(`${A}textures/entities/engins_kaiju_${id}.png`)); for (const k of Object.keys(g.m)) g.m[k] = bySize(g.m[k]);
  fs.writeFileSync(mc.abs(`${MESH}kaiju_${id}.mesh`), F.pack(g.m));
  mc.write(`${MESH}kaiju_${id}.json`, JSON.stringify({ paint: 'kaiju_' + id, exhaust: [], bones: Object.fromEntries(Object.entries(g.bones).map(([k, b]) => [k, [b.parent || '', ...b.at]])) }));
  mc.lang(`entity.uranium.${id}`, id[0].toUpperCase() + id.slice(1));
}
icon(bait).save(mc.abs(`${A}textures/item/seismic_lure.png`));
mc.item('SeismicLure', 'Seismic Lure', { reg: 'seismic_lure', tab: TAB, p: P, stack: 16, rarity: 'RARE', tip: ['Plant it in open ground: a kaiju hears it and digs its way up.', 'Bring a colossus. On foot you barely scratch its hide.'] });
const el = (e, r) => ['CUSTOM:' + e, 'uranium:' + r];
craft('SeismicLureRecipe', 'seismic_lure_recipe', ['MPM', 'SCS', ' S '], { M: el('ElectricMotor', 'electric_motor'), P: el('HydraulicPiston', 'hydraulic_piston'), S: el('SteelPlate', 'steel_plate'), C: el('Enricheduranium', 'enricheduranium') }, el('SeismicLure', 'seismic_lure'), 1, P);

// ------------------------------------------------------------------ arbre : un noeud, trois fiches de creature
const KAIJU = [['testudon', 'Kaiju. A slow basalt tortoise with a corium crater on its back. Leave the circles before the bombs land.'], ['ardevor', 'Kaiju. A giant ash heron, fast and fragile. Its sonic beam follows a straight line: walk sideways.'], ['pagurok', 'Kaiju. A hermit crab living in a cooling tower. Its big claw hits hardest, and its steam pushes you back.']];
{ const f = `${J}UraniumTechTree.java`, t = mc.read(f), nl = t.includes('\r\n') ? '\r\n' : '\n', ls = t.split(nl).filter(l => !/^ +bonus\("kj_/.test(l) && !/^ +mob\("(testudon|ardevor|pagurok)"/.test(l) && !/^ {20}drop\(.*\); \/\/ kaiju$/.test(l) && !l.includes('// Kaijus ('));
  const at = (re, more) => { const i = ls.findIndex(l => re.test(l)); if (i < 0) throw new Error('repere ' + re); ls.splice(i, 0, ...more); };
  at(/bonus\("fd_glowfin"/, ['            // Kaijus (tools/atelier/kaijus.js, moteur : UraniumKaiju)', '            bonus("kj_lure", "seismic_lure", "Seismic lure", "Calls a kaiju out of the ground, 40 blocks away. One may also come by itself while you pilot a colossus. The better your colossus, the stronger the kaiju.", 2, 55, EQUIPEMENT, SYS_PLASTICS, "co_bay");']);
  at(/\/\/ vie marine \(UraniumAquatics\)/, ['            // Kaijus (UraniumKaiju) : a combattre en colosse', ...KAIJU.flatMap(([id, info]) => [`            mob("${id}", "${id[0].toUpperCase() + id.slice(1)}", "seismic_lure", "${info}",`, '                    drop("steel_plate", 12, 20, 100), drop("enricheduranium", 6, 10, 100), drop("minecraft:diamond", 2, 5, 100)); // kaiju'])]);
  if (!ls.some(l => l.includes('"seismic_lure_recipe"'))) ls.splice(ls.findIndex(l => l.includes('RECIPE_FILES = {')) + 1, 0, '                "seismic_lure_recipe",');
  mc.write(f, ls.join(nl)); }
{ const f = 'tools/atelier/tabs.js', t = mc.read(f); if (!t.includes('SEISMIC_LURE')) mc.write(f, t.replace('COPILOT_PADS COPILOT_SCARF`]', 'COPILOT_PADS COPILOT_SCARF SEISMIC_LURE`]')); if (!mc.read(f).includes('SEISMIC_LURE')) throw new Error('onglet des colosses'); }
mc.element('UraniumKaiju', 'code', { reg: 'uranium_kaiju', locked: true, path: P, files: [`${J}UraniumKaiju.java`] });
mc.save();
