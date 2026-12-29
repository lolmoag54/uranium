// Les sanctuaires de boss du Wasteland (2026-12-29, demande de Frivolus : « il faut une structure pour invoquer les boss, pour tous, dans cette dimension, comme Rufus »). MCreator FERME.
// node tools/atelier/sanctuaires.js [dossier d'apercus]     Comportements : UraniumShrines.java. La porte de Rufus reste dans porte_zero.js.
// Chaque sanctuaire : N x H x N, la porte au sud (+z), l'autel au centre (uranium:boss_altar[boss=n], n = l'ordre de LIST et de UraniumShrines.Shrine). SOL : couches enterrees.
const fs = require('fs'), zlib = require('zlib'), mc = require('./mc.js'), { Img, hex, mul, clamp, vn, h2 } = require('./art.js'), { A, D } = mc, DIR = process.argv[2];
const U = s => 'uranium:' + s, V = s => 'minecraft:' + s, N = 45, C = 22, SOL = 6, F = SOL; // F : premiere couche libre, au-dessus du sol
let grid, H, seed;
const key = (x, y, z) => (y * N + z) * N + x, rnd = (x, y, z = 0) => h2(x + y * 57 + seed, z + y * 13, 71);
const set = (x, y, z, b, nbt) => { x = Math.round(x); y = Math.round(y); z = Math.round(z); if (x < 0 || y < 0 || z < 0 || x >= N || y >= H || z >= N) return; grid.set(key(x, y, z), { b: typeof b === 'function' ? b(x, y, z) : b, nbt }); };
const get = (x, y, z) => grid.get(key(x, y, z))?.b, air = b => !b || b === V('air'), R = (x, z) => Math.hypot(x - C, z - C);
/** Melange : [[bloc, poids], ...] tire au sort, toujours pareil a la meme place. */
const mixOf = (...l) => { const s = l.reduce((a, q) => a + q[1], 0); return (x, y, z) => { let r = rnd(x, y, z) * s; for (const [b, w] of l) if ((r -= w) <= 0) return b; return l[0][0]; }; };
const box = (x0, y0, z0, x1, y1, z1, b, p = 1) => { for (let y = y0; y <= y1; y++) for (let z = z0; z <= z1; z++) for (let x = x0; x <= x1; x++) if (p >= 1 || rnd(x, y, z + 900) < p) set(x, y, z, b); };
/** Cylindre vertical ; creux si « inn » ; p(y) : part de blocs gardes, pour les ruines. */
const cyl = (cx, cz, r, y0, y1, b, inn = -1, p = () => 1) => { for (let y = y0; y <= y1; y++) for (let x = Math.floor(cx - r - 1); x <= cx + r + 1; x++) for (let z = Math.floor(cz - r - 1); z <= cz + r + 1; z++) { const q = Math.hypot(x - cx, z - cz); if (q < r + .35 && q >= inn + .35 && rnd(x, y, z + 500) < p(y)) set(x, y, z, b); } };
/** Trait de blocs d'epaisseur w. */
const line = (a, b, m, w = 0) => { const n = Math.ceil(Math.hypot(b[0] - a[0], b[1] - a[1], b[2] - a[2]) * 1.6) || 1; for (let i = 0; i <= n; i++) { const p = a.map((v, k) => v + (b[k] - v) * i / n); for (let x = -w; x <= w; x++) for (let y = -w; y <= w; y++) for (let z = -w; z <= w; z++) if (Math.hypot(x, y, z) <= w + .3) set(p[0] + x, p[1] + y, p[2] + z, m); } };
/** Sol rond : fondations, dallage, vide au-dessus. */
function ground(r, top, under, clear = 13) {
  for (let x = 0; x < N; x++) for (let z = 0; z < N; z++) { const q = R(x, z) + (vn(x / 5, z / 5, seed) - .5) * 1.4; if (q > r) continue; for (let y = 0; y < SOL - 1; y++) if (q < r - (SOL - y) * .55) set(x, y, z, under); set(x, SOL - 1, z, top); for (let y = F; y < Math.min(H, F + clear); y++) set(x, y, z, V('air')); }
}
/** Trois marches et l'autel. */
function dais(n, step, trim, light) {
  for (let k = 0; k < 3; k++) for (let x = -5; x <= 5; x++) for (let z = -5; z <= 5; z++) { const q = Math.hypot(x, z), r = 5.2 - k * 1.5; if (q < r) set(C + x, F + k, C + z, q > r - 1 ? trim : step); }
  for (const [x, z] of [[1, 1], [-1, 1], [1, -1], [-1, -1]]) set(C + x, F + 2, C + z, light);
  set(C, F + 2, C, trim); set(C, F + 3, C, `uranium:boss_altar[boss=${n}]`);
}
const chest = (x, y, z, f, t) => set(x, y, z, `minecraft:chest[facing=${f},type=single,waterlogged=false]`, { id: 'minecraft:chest', LootTable: 'uranium:chests/' + t });
const post = (x, z, h, b, top) => { for (let y = F; y < F + h; y++) set(x, y, z, b); set(x, F + h, z, top); };

// ================================================================== les six
const LIST = [
  // ---------------------------------------------------------------- Donar : le tore de cuivre brise, tenu par huit pylones ; quatre bobines a eclairs
  { id: 'shrine_donar', title: 'The Broken Torus', h: 36, bio: ['Sulfuricwasteland', 'YellowcakeFlats', 'NuclearWinter', 'CoolantMarsh'], space: [22, 9], loot: 'wasteland_science', make(n) {
    const stone = mixOf([V('polished_deepslate'), 4], [V('deepslate_tiles'), 4], [V('cracked_deepslate_tiles'), 2], [V('deepslate_bricks'), 2]), cu = mixOf([V('waxed_cut_copper'), 5], [V('waxed_exposed_cut_copper'), 3], [V('waxed_weathered_cut_copper'), 2]), old = mixOf([V('waxed_oxidized_cut_copper'), 3], [V('waxed_weathered_cut_copper'), 2]);
    ground(21, stone, mixOf([V('deepslate'), 3], [V('cobbled_deepslate'), 1]), 24);
    for (let x = 0; x < N; x++) for (let z = 0; z < N; z++) { const q = R(x, z), a = (Math.atan2(z - C, x - C) * 4 / Math.PI + 8) % 1; if (Math.abs(q - 14) < .6 || Math.abs(q - 19) < .5) set(x, SOL - 1, z, old); else if (q > 6 && q < 14 && (a < .05 || a > .95)) set(x, SOL - 1, z, rnd(x, 1, z) < .8 ? V('sea_lantern') : stone); }
    dais(n, stone, cu, V('sea_lantern'));
    const ty = F + 11, TR = 14, tr = 3.1; // le tore : cage de cuivre, plasma de verre bleu dedans
    for (let x = 0; x < N; x++) for (let z = 0; z < N; z++) for (let y = ty - 4; y <= ty + 4; y++) { const q = R(x, z), w = Math.hypot(q - TR, y - ty), a = (Math.atan2(z - C, x - C) * 180 / Math.PI + 360) % 360; if (a > 62 && a < 92 || a > 92 && a < 104 && rnd(x, y, z) < .55 || a > 232 && a < 243) continue; const band = Math.floor(a / 15) % 2 === 0; if (w < 1.3) set(x, y, z, rnd(x, y, z) < .3 ? V('sea_lantern') : V('light_blue_stained_glass')); else if (w < tr && w > tr - 1.15 && (band || Math.abs(y - ty) > 2.1 || rnd(x, y, z) < .12)) set(x, y, z, band ? cu : V('waxed_copper_grate')); }
    for (let i = 0; i < 8; i++) { const a = (i * 45 + 22.5) * Math.PI / 180, x = C + Math.cos(a) * TR, z = C + Math.sin(a) * TR; if (i === 1) { cyl(x, z, 1.2, F, F + 4, stone); continue; } cyl(x, z, 1.8, F, F + 1, stone); cyl(x, z, .9, F + 2, ty - 3, mixOf([V('polished_deepslate'), 3], [U('rusted_metal'), 1])); }
    for (const [sx, sz] of [[1, 1], [-1, 1], [1, -1], [-1, -1]]) { const x = C + sx * 13.6, z = C + sz * 13.6, h = sx + sz === 2 ? 13 : 25; cyl(x, z, 2.2, F, F + 2, stone); for (let y = F + 3; y < F + h; y++) cyl(x, z, y % 3 === 0 ? 1.6 : .9, y, y, y % 3 === 0 ? cu : old); if (h > 20) { cyl(x, z, 2.2, F + h, F + h, cu); cyl(x, z, 1, F + h + 1, F + h + 1, V('sea_lantern')); set(x, F + h + 2, z, V('waxed_cut_copper')); set(x, F + h + 3, z, V('lightning_rod')); } }
    for (const [x, z] of [[C + 9, C + 11], [C + 6, C + 14], [C + 11, C + 7]]) for (let i = 0; i < 9; i++) set(x + Math.floor(rnd(i, 1) * 4) - 1, F + (i > 6 ? 1 : 0), z + Math.floor(rnd(i, 2) * 4) - 1, i % 3 ? cu : V('waxed_copper_grate'));
    chest(C - 8, F, C - 6, 'south', this.loot); chest(C + 8, F, C - 6, 'south', this.loot);
  } },
  // ---------------------------------------------------------------- Vaelkor : le bastion fondu, et l'epee du chevalier plantee derriere l'autel
  { id: 'shrine_vaelkor', title: 'The Molten Bastion', h: 44, bio: ['CoriumBadlands', 'Sulfuricwasteland', 'TrinititeDesert'], space: [24, 10], loot: 'wasteland_military', make(n) {
    const wall = mixOf([V('polished_blackstone_bricks'), 5], [V('cracked_polished_blackstone_bricks'), 3], [V('blackstone'), 2], [V('gilded_blackstone'), .4]), hot = mixOf([V('magma_block'), 3], [U('corium_crust'), 2], [V('blackstone'), 1]), floor = mixOf([V('polished_blackstone'), 4], [V('polished_blackstone_bricks'), 4], [V('blackstone'), 2]);
    ground(21.5, floor, mixOf([V('blackstone'), 3], [V('basalt'), 1]), 16);
    for (let i = 0; i < 7; i++) { let a = i * .9 + .3, r = 6; for (; r < 20; r += .5) { a += (rnd(i, Math.round(r * 2)) - .5) * .16; set(C + Math.cos(a) * r, SOL - 1, C + Math.sin(a) * r, hot); } } // les fissures brulantes
    dais(n, floor, mixOf([V('gilded_blackstone'), 1], [V('chiseled_polished_blackstone'), 2]), V('shroomlight'));
    const W = 17; // murs, ouverts au sud
    for (const [ax, s] of [[0, 1], [0, -1], [1, 1], [1, -1]]) for (let k = -W; k <= W; k++) { const q = Math.round(7 + 4 * vn(k / 4, ax * 9 + s * 3, 5) - (ax === 1 && s === 1 && Math.abs(k) < 5 ? 20 : 0) - (ax === 0 && s === 1 && k > 2 && k < 10 ? 5 : 0)); for (let y = F; y < F + q; y++) for (let t = 0; t < 2; t++) { const p = s * (W + t); ax ? set(C + k, y, C + p, y > F + q - 2 && rnd(k, y) < .3 ? hot : wall) : set(C + p, y, C + k, y > F + q - 2 && rnd(k, y) < .3 ? hot : wall); } if (q > 5 && k % 3 === 0) ax ? set(C + k, F + q, C + s * W, wall) : set(C + s * W, F + q, C + k, wall); }
    for (const [sx, sz, h] of [[1, 1, 12], [-1, 1, 20], [1, -1, 24], [-1, -1, 15]]) { const x = C + sx * 17, z = C + sz * 17; cyl(x, z, 3.6, F - 2, F + h, wall, 2, y => y < F + h - 4 ? 1 : .55); cyl(x, z, 2.4, F, F, hot); if (h > 14) for (let i = 0; i < 9; i++) { const a = i * .7; let y = F + h - 2; const L = 4 + rnd(i, h) * 11; for (let k = 0; k < L; k++) set(x + Math.cos(a) * 3.7, y - k, z + Math.sin(a) * 3.7, k < L - 2 ? hot : V('magma_block')); } for (let y = F + 5; y < F + h - 5; y += 6) for (const [u, v] of [[4, 0], [-4, 0], [0, 4], [0, -4]]) { set(x + u * .9, y, z + v * .9, V('air')); set(x + u * .9, y + 1, z + v * .9, V('air')); } }
    // l'epee : lame large, gouttiere incandescente, garde, poignee, pommeau
    const sz = C - 9, tip = F - 3, len = 23; for (let y = tip; y < tip + len; y++) { const w = y < tip + 4 ? (y - tip) * .7 : 2.6 + .5 * Math.sin(y * .3); for (let x = -3; x <= 3; x++) for (let z = -1; z <= 1; z++) if (Math.abs(x) <= w && Math.abs(z) <= (Math.abs(x) < 2 ? 1 : 0)) set(C + x, y, sz + z, x === 0 ? (rnd(x, y, z) < .25 ? V('magma_block') : V('shroomlight')) : Math.abs(x) >= w - .9 ? V('polished_basalt') : mixOf([V('netherite_block'), 1], [V('polished_blackstone'), 3], [V('smooth_basalt'), 4])); }
    const g = tip + len; for (let x = -8; x <= 8; x++) for (let y = 0; y < 3; y++) for (let z = -1; z <= 1; z++) if (Math.abs(x) + y * 1.5 < 9.5 && (Math.abs(z) < 1 || Math.abs(x) < 7)) set(C + x, g + y + (Math.abs(x) > 5 ? -1 : 0), sz + z, Math.abs(x) > 6 ? V('gilded_blackstone') : wall);
    for (let y = g + 3; y < g + 10; y++) for (let x = -1; x <= 1; x++) for (let z = -1; z <= 1; z++) if (Math.abs(x) + Math.abs(z) < 2) set(C + x, y, sz + z, y % 2 ? V('polished_blackstone') : V('red_nether_bricks')); cyl(C, sz, 1.6, g + 10, g + 12, V('gilded_blackstone')); set(C, g + 11, sz + 2, V('shroomlight'));
    for (let i = 0; i < 26; i++) { const a = rnd(i, 3) * 6.28, r = 3 + rnd(i, 4) * 3; set(C + Math.cos(a) * r, F, sz + Math.sin(a) * r * .8, hot); }
    for (const s of [-1, 1]) for (const z of [C + 8, C + 13]) { post(C + s * 5, z, 4, V('polished_blackstone_wall'), V('lantern')); }
    chest(C - 12, F, C - 11, 'south', this.loot); chest(C + 12, F, C - 11, 'south', this.loot);
  } },
  // ---------------------------------------------------------------- Bakel : l'usine de plastique, ses cuves crevees, et le grand moule
  { id: 'shrine_bakel', title: 'The Dead Plastic Works', h: 40, bio: ['Sulfuricwasteland', 'CoolantMarsh', 'YellowcakeFlats'], space: [24, 10], loot: 'wasteland_common', make(n) {
    const conc = mixOf([U('weathered_concrete'), 6], [V('gray_concrete'), 2], [U('reinforcedconcrete'), 2]), steel = mixOf([U('rusted_metal'), 3], [V('gray_concrete'), 1]), amber = mixOf([V('honey_block'), 1], [V('orange_stained_glass'), 4], [V('yellow_stained_glass'), 2]);
    ground(21.5, conc, mixOf([U('weathered_concrete'), 2], [V('stone'), 2]), 22);
    for (let x = 0; x < N; x++) for (let z = 0; z < N; z++) if (R(x, z) < 20 && (Math.abs(x - C) === 12 || Math.abs(z - C) === 12 && z < C) && (x + z) % 4 < 2) set(x, SOL - 1, z, U('hazard_concrete'));
    dais(n, U('industrial_casing'), U('hazard_concrete'), V('ochre_froglight'));
    // les deux coques du moule, ouvertes au-dessus de l'autel, encore pleines d'ambre
    for (const s of [-1, 1]) for (let y = F; y < F + 14; y++) for (let x = 6; x <= 12; x++) for (let z = -8; z <= 8; z++) { const q = Math.hypot((x - 5.5) / 5.6, (y - F - 6.5) / 7.5, z / 7.8); if (q < 1 && q > .78) set(C + s * x, y, C + z, x > 10 && y % 4 === 1 ? steel : U('industrial_casing')); else if (q <= .78 && q > .6) set(C + s * x, y, C + z, amber); }
    for (const s of [-1, 1]) { for (const z of [-5, 5]) line([C + s * 12, F + 6, C + z], [C + s * 17, F, C + z], steel); line([C + s * 11.5, F + 7, C], [C + s * 18, F + 7, C], mixOf([V('waxed_oxidized_copper'), 2], [U('rusted_metal'), 1]), 1); }
    // charpente
    for (const x of [-17, -9, 9, 17]) { const back = C - 13; post(C + x, back, 17, steel, steel); line([C + x, F + 17, back], [C + x * .4, F + 22, back], steel); if (Math.abs(x) > 10) { post(C + x, C + 9, x > 0 ? 9 : 17, steel, steel); if (x < 0) line([C + x, F + 17, back], [C + x, F + 17, C + 9], steel); } }
    line([C - 17, F + 17, C - 13], [C + 17, F + 17, C - 13], steel); line([C - 17, F + 11, C - 13], [C + 17, F + 11, C - 13], steel); for (let x = -16; x <= 16; x++) for (let y = F; y < F + 17; y++) if (rnd(x, y, 7) < .62 - (y - F) * .022) set(C + x, y, C - 14, y > F + 11 ? V('light_gray_stained_glass') : mixOf([V('gray_concrete'), 3], [U('weathered_concrete'), 3], [U('rusted_metal'), 1]));
    // cuves et cheminees
    for (const [x, z, h, col] of [[-14, 3, 9, 'magenta'], [-14, 13, 6, 'cyan'], [14, 12, 7, 'orange']]) { cyl(C + x, C + z, 3.7, F, F + h, mixOf([V('white_concrete'), 3], [V('light_gray_concrete'), 3], [U('rusted_metal'), 2]), 2.8, y => y < F + h - 2 ? 1 : .7); cyl(C + x, C + z, 2.8, F, F + h - 2, V(col + '_concrete_powder')); cyl(C + x, C + z, 2.8, F + h - 1, F + h - 1, V(col + '_stained_glass')); for (let k = 0; k < 7; k++) set(C + x + (x < 0 ? 4 : -4), F + h - 1 - k, C + z, V(col + '_stained_glass')); for (let i = 0; i < 12; i++) set(C + x * .72 + rnd(i, 1) * 4 - 2, SOL - 1, C + z + rnd(i, 2) * 5 - 2.5, V(col + '_concrete')); }
    for (const [x, z, h] of [[12, -18, 27], [18, -14, 19]]) { cyl(C + x, C + z, 2.4, F - 1, F + h, mixOf([V('bricks'), 4], [V('mud_bricks'), 1]), 1.2, y => y < F + h - 3 ? 1 : .6); for (const y of [F + h - 5, F + h - 11]) cyl(C + x, C + z, 2.5, y, y + 1, V('white_concrete'), 1.2); }
    for (const [x, z, h] of [[7, 13, 2], [8, 13, 1], [-7, 15, 2], [-6, 16, 1], [6, -10, 1], [-8, -10, 2]]) for (let y = 0; y < h; y++) set(C + x, F + y, C + z, U('waste_drum'));
    set(C - 6, F, C - 11, U('control_panel[facing=south]')); set(C - 5, F, C - 11, U('control_panel[facing=south]')); chest(C + 4, F, C - 11, 'south', this.loot); chest(C - 3, F, C - 11, 'south', this.loot);
  } },
  // ---------------------------------------------------------------- Orlogar : l'horloge arretee, ses aiguilles, et ses rouages a demi enterres
  { id: 'shrine_orlogar', title: 'The Stopped Clock', h: 42, bio: ['RedForest', 'NuclearWinter', 'YellowcakeFlats', 'MutantGrove'], space: [24, 10], loot: 'wasteland_science', make(n) {
    const stone = mixOf([V('stone_bricks'), 4], [V('cracked_stone_bricks'), 3], [V('mossy_stone_bricks'), 1], [V('andesite'), 1]), dial = mixOf([V('smooth_quartz'), 5], [V('quartz_block'), 3], [V('calcite'), 2]), brass = mixOf([V('gold_block'), 1], [V('raw_gold_block'), 1.4], [V('waxed_cut_copper'), 2]), glow = V('verdant_froglight');
    ground(21, stone, mixOf([V('stone'), 3], [V('cobblestone'), 1]), 14);
    for (let x = 0; x < N; x++) for (let z = 0; z < N; z++) { const q = R(x, z), a = (Math.atan2(z - C, x - C) * 6 / Math.PI + 12) % 1, d = Math.min(a, 1 - a) * q * Math.PI / 6; if (Math.abs(q - 17.5) < .6 || Math.abs(q - 7) < .6) set(x, SOL - 1, z, V('polished_andesite')); else if (q > 13.5 && q < 17 && d < .7) set(x, SOL - 1, z, q > 15.4 ? glow : brass); }
    dais(n, stone, brass, glow);
    const z0 = C - 11, cy = F + 15, RR = 13.6; // le cadran, face au sud
    for (let x = -16; x <= 16; x++) for (let y = -16; y <= 16; y++) { const q = Math.hypot(x, y), a = (Math.atan2(x, y) * 6 / Math.PI + 12) % 12, d = Math.abs(a - Math.round(a)) * q * Math.PI / 6; if (q > RR + 1.6 || y + cy < SOL) continue; if (x > 5 && y > 5 && rnd(x, y, 3) < (x + y - 11) * .11) continue; // un coin s'est effondre
      for (let z = -1; z <= 1; z++) { if (q > RR - .4) set(C + x, cy + y, z0 + z, Math.floor(a * 2) % 2 ? brass : V('polished_blackstone')); else if (z === 0) set(C + x, cy + y, z0, q > 9.6 && q < 12.4 && d < (Math.round(a) % 3 === 0 ? 1.15 : .55) ? (Math.round(a) % 3 === 0 ? glow : V('polished_blackstone')) : q < 4 && q > 3 ? brass : dial); } }
    line([C, cy, z0 + 1], [C - 3.4, cy + 6.6, z0 + 1], V('polished_blackstone')); line([C + 1, cy, z0 + 1], [C - 2.6, cy + 6.6, z0 + 1], V('polished_blackstone')); line([C, cy, z0 + 2], [C - 1.6, cy + 11.4, z0 + 2], V('blackstone')); cyl(C, z0 + 2, 0, cy, cy, brass); for (const [x, y] of [[1, 0], [-1, 0], [0, 1], [0, -1], [0, 0]]) set(C + x, cy + y, z0 + 2, brass); // onze heures cinquante-sept
    for (const s of [-1, 1]) for (let y = F - 2; y < cy + 4; y++) { const w = y < F + 3 ? 2 : 1; for (let x = -w; x <= w; x++) for (let z = -w; z <= w; z++) set(C + s * 16.5 + x, y, z0 + z, y % 6 === 0 ? brass : stone); } for (const s of [-1, 1]) { set(C + s * 16.5, cy + 4, z0, brass); set(C + s * 16.5, cy + 5, z0, glow); }
    const gear = (gx, gy, gz, r, ax, m) => { for (let u = -r - 2; u <= r + 2; u++) for (let v = -r - 2; v <= r + 2; v++) { const q = Math.hypot(u, v), a = (Math.atan2(v, u) / Math.PI * (r + 2) + 40) % 2; const ok = q < r && (q > r - 2.2 || q < 1.6 || Math.abs(u) < .7 || Math.abs(v) < .7) || q >= r && q < r + 1.7 && a < 1; if (!ok) continue; for (let t = 0; t < 2; t++) ax === 'x' ? set(gx + t, gy + v, gz + u, m) : ax === 'z' ? set(gx + u, gy + v, gz + t, m) : set(gx + u, gy + t, gz + v, m); } };
    gear(C - 17, F + 2, C + 3, 7, 'x', brass); gear(C + 16, F + 1, C + 6, 5, 'x', mixOf([V('waxed_oxidized_cut_copper'), 2], [V('waxed_weathered_cut_copper'), 1])); gear(C + 10, F, C + 13, 3, 'y', brass); gear(C - 8, F + 5, z0 - 3, 6, 'z', mixOf([V('waxed_weathered_cut_copper'), 1], [V('waxed_cut_copper'), 1])); gear(C + 7, F + 6, z0 - 3, 5, 'z', brass);
    line([C, cy - 4, z0 + 3], [C + 5, F + 4, z0 + 5], V('waxed_cut_copper')); cyl(C + 5, z0 + 5, 1.6, F + 2, F + 4, brass); // le balancier tombe
    for (const s of [-1, 1]) for (const z of [C + 9, C + 15]) post(C + s * 5, z, 3, V('stone_brick_wall'), glow);
    chest(C - 9, F, C - 6, 'south', this.loot); chest(C + 11, F, C - 6, 'south', this.loot);
  } },
  // ---------------------------------------------------------------- Vesper : le theatre masque ; gradins, rideaux, et le grand masque
  { id: 'shrine_vesper', title: 'The Masked Theatre', h: 40, bio: ['MutantGrove', 'RedForest', 'CoolantMarsh'], space: [24, 10], loot: 'wasteland_city', make(n) {
    const stone = mixOf([V('polished_blackstone_bricks'), 3], [V('deepslate_tiles'), 3], [V('polished_deepslate'), 2]), wood = mixOf([V('dark_oak_planks'), 5], [V('crimson_planks'), 1]), velvet = mixOf([V('purple_wool'), 4], [V('purple_concrete'), 2], [V('magenta_wool'), .6]), gold = mixOf([V('gold_block'), 1], [V('raw_gold_block'), 1.5]), lamp = V('pearlescent_froglight');
    ground(21.5, stone, mixOf([V('deepslate'), 2], [V('blackstone'), 1]), 24);
    for (let x = 0; x < N; x++) for (let z = 0; z < N; z++) { const dx = x - C, dz = z - C, q = Math.hypot(dx, dz); if (q > 11 && q < 21 && dz > -3 && Math.abs(dx) > 2) { const k = Math.floor((q - 11) / 2.5); for (let y = 0; y <= k; y++) set(x, F + y, z, y === k ? ((q - 11) % 2.5 < 1.2 ? velvet : stone) : stone); } if (Math.abs(dx) <= 2 && dz > 5) set(x, SOL - 1, z, Math.abs(dx) === 2 ? gold : velvet); if (dz < -4 && Math.abs(dx) < 16 && q < 20.5) { set(x, F, z, wood); if (dz === -5) set(x, F, z, Math.abs(dx) % 4 === 0 ? lamp : gold); } }
    dais(n, stone, velvet, lamp);
    const zs = C - 13; // cadre de scene, rideaux
    for (const s of [-1, 1]) { box(C + s * 15 - 1, F, zs - 1, C + s * 15 + 1, F + 22, zs + 1, stone); for (const y of [F + 3, F + 12, F + 21]) box(C + s * 15 - 2, y, zs - 2, C + s * 15 + 2, y, zs + 2, gold); for (let x = 9; x < 14; x++) for (let y = F + 1; y < F + 21; y++) { const wave = Math.round(Math.sin(x * 1.9) * .8), low = y < F + 8 ? (F + 8 - y) * .28 : 0; if (x > 9 + low - (y > F + 14 ? 2 : 0) && !(s > 0 && y < F + 6 && rnd(x, y, 1) < .5)) set(C + s * x, y, zs + 1 + wave, velvet); } }
    for (let x = -14; x <= 14; x++) { const d = Math.round(Math.abs(Math.sin(x * .45)) * 2.4); for (let y = F + 19 - d; y < F + 22; y++) set(C + x, y, zs + 2, y === F + 19 - d ? gold : velvet); box(C + x, F + 22, zs - 1, C + x, F + 23, zs + 1, x % 5 === 0 ? gold : stone); }
    // le masque : moitie blanche, moitie noire, fendu
    const my = F + 11; for (let x = -8; x <= 8; x++) for (let y = -9; y <= 9; y++) { const w = y > 0 ? 8.2 : 8.2 - y * y * .062, q = Math.abs(x) / w, top = Math.hypot(x / 8.4, y / 9.3); if (q > 1 || top > 1.02) continue; const bulge = Math.round(2.4 * Math.sqrt(Math.max(0, 1 - top * top))), left = x < Math.round(Math.sin(y * 1.3) * .8), m = left ? mixOf([V('smooth_quartz'), 4], [V('calcite'), 2], [V('white_concrete'), 2]) : mixOf([V('black_concrete'), 4], [V('polished_blackstone'), 2]);
      const eye = Math.hypot((Math.abs(x) - 3.6) / 2.4, (y - 2 - (Math.abs(x) - 3.6) * .3) / 1.1) < 1, mouth = Math.abs(y + 4 - (left ? 1 : -1) * (x * x * .07 - 1)) < .8 && Math.abs(x) < 4.6, tear = !left && x === 4 && y < 0 && y > -6; for (let z = 0; z <= bulge; z++) set(C + x, my + y, zs - 1 + z, z === bulge ? eye ? lamp : mouth ? V('crying_obsidian') : tear ? V('purple_stained_glass') : top > .9 ? gold : m : m); }
    for (const [x, z, h] of [[-10, 2, 17], [10, 5, 14]]) { for (let y = F + h; y < F + 24; y++) set(C + x, y, C + z, V('iron_chain')); for (const [u, v] of [[0, 0], [1, 0], [-1, 0], [0, 1], [0, -1], [2, 0], [-2, 0], [0, 2], [0, -2]]) set(C + x + u, F + h - 1, C + z + v, Math.abs(u) + Math.abs(v) === 2 ? lamp : gold); }
    for (const s of [-1, 1]) for (let i = 0; i < 4; i++) { const a = (20 + i * 22) * Math.PI / 180, x = C + s * Math.cos(a) * 20.4, z = C + Math.sin(a) * 20.4, h = i === 1 && s > 0 ? 6 : 24; cyl(x, z, 1, F, F + h, mixOf([V('purpur_pillar'), 3], [V('purpur_block'), 1])); if (h > 10) cyl(x, z, 1.6, F + h, F + h, gold); }
    for (const [x, z] of [[-10, 2], [10, 5]]) line([C + x, F + 24, C + z], [C + x * 1.86, F + 24, C + z + 1], V('dark_oak_log'));
    chest(C - 6, F + 1, zs + 4, 'south', this.loot); chest(C + 6, F + 1, zs + 4, 'south', this.loot);
  } },
  // ---------------------------------------------------------------- Uriel : le cratere de verre, l'aureole et les deux ailes
  { id: 'shrine_uriel', title: 'The First Dawn', h: 44, bio: ['TrinititeDesert', 'NuclearWinter', 'CoriumBadlands'], space: [28, 11], loot: 'wasteland_gate', make(n) {
    const white = mixOf([V('smooth_quartz'), 5], [V('calcite'), 3], [V('quartz_bricks'), 2]), gold = mixOf([V('gold_block'), 2], [V('raw_gold_block'), 1]), glass = mixOf([U('trinitite'), 5], [V('lime_stained_glass'), 1], [V('green_terracotta'), 1]), light = V('ochre_froglight');
    ground(21.5, mixOf([U('trinitite'), 6], [U('scorched_sand'), 3]), mixOf([V('sandstone'), 2], [U('scorched_sand'), 2]), 30);
    for (let x = 0; x < N; x++) for (let z = 0; z < N; z++) { const q = R(x, z), a = (Math.atan2(z - C, x - C) * 12 / Math.PI + 24) % 1; if (q > 7 && q < 17 && Math.min(a, 1 - a) * q * .26 < .5) set(x, SOL - 1, z, q % 3 < 2 ? white : gold); if (Math.abs(q - 7) < .6 || Math.abs(q - 17.5) < .6) set(x, SOL - 1, z, gold); }
    for (let i = 0; i < 18; i++) { const a = i * Math.PI / 9 + .17, r = 19.5, h = 1 + rnd(i, 9) * 5; if (Math.sin(a) > .85) continue; for (let y = 0; y < h; y++) set(C + Math.cos(a) * (r + y * .5), F + y, C + Math.sin(a) * (r + y * .5), glass); } // le verre fige, vers l'exterieur
    dais(n, white, gold, light);
    const zb = C - 10, hy = F + 27; // l'aureole : un double anneau d'or incline au-dessus de l'obelisque
    for (let y = F - 2; y < F + 21; y++) { const w = 3 - (y - F) * .1; for (let x = -3; x <= 3; x++) for (let z = -3; z <= 3; z++) if (Math.abs(x) <= w && Math.abs(z) <= w * .7) set(C + x, y, zb + z, Math.abs(x) > w - 1 && Math.abs(z) > w * .7 - 1 ? gold : x === 0 && z > w * .7 - 1 ? light : white); } set(C, F + 21, zb, gold); set(C, F + 22, zb, light);
    for (let x = -10; x <= 10; x++) for (let z = -10; z <= 10; z++) { const q = Math.hypot(x, z), y = hy + z * .32; if (q > 6.2 && q < 8.4) set(C + x, y, zb + z, q > 7.6 ? gold : light); if (q > 7.8 && q < 9.4 && (Math.atan2(z, x) * 8 / Math.PI + 16) % 2 < .5) set(C + x, y, zb + z, gold); }
    for (const s of [-1, 1]) for (let i = 0; i < 9; i++) { // neuf plumes par aile, l'une brisee
      const a = (68 - i * 13) * Math.PI / 180, L = (s > 0 && i > 5 ? 6 : 17.5 - i * 1.05), x0 = 3 + i * .2, y0 = F + 14 - i * .9; for (let k = 0; k < L; k += .5) { const bend = Math.sin(k / L * 1.4) * 3, x = C + s * (x0 + Math.cos(a) * k + bend * .5), y = y0 + Math.sin(a) * k + bend * .4 - (k / L) ** 2 * 2.4; set(x, y, zb - 1 + (i % 2), k > L - 1.6 ? gold : white); set(x, y - 1, zb - 1 + (i % 2), k > L - 1.6 ? gold : k % 4 < .5 ? light : white); } }
    for (const [x, z] of [[12, 3], [14, 5], [11, 6]]) line([C + x, F, C + z], [C + x + 3, F + 2, C + z - 2], white); // plumes tombees
    for (const s of [-1, 1]) for (const z of [C + 9, C + 14]) { cyl(C + s * 5, z, .9, F, F + 5, V('quartz_pillar')); set(C + s * 5, F + 6, z, gold); set(C + s * 5, F + 7, z, light); }
    chest(C - 7, F, C - 6, 'south', this.loot); chest(C + 7, F, C - 6, 'south', this.loot);
  } },
];

// ------------------------------------------------------------------ ecriture : le .nbt, la generation, et l'element MCreator (verrouille) copie sur celui de la tour d'essai
const big = n => { const b = Buffer.alloc(4); b.writeInt32BE(n); return b; }, str = s => { const e = Buffer.from(s, 'utf8'), b = Buffer.alloc(2); b.writeUInt16BE(e.length); return Buffer.concat([b, e]); };
const T = v => typeof v === 'number' ? 3 : typeof v === 'string' ? 8 : Array.isArray(v) ? 9 : 10, P = v => typeof v === 'number' ? big(v) : typeof v === 'string' ? str(v) : Array.isArray(v) ? Buffer.concat([Buffer.from([v.length ? T(v[0]) : 0]), big(v.length), ...v.map(P)]) : Buffer.concat([...Object.entries(v).map(([k, w]) => Buffer.concat([Buffer.from([T(w)]), str(k), P(w)])), Buffer.from([0])]);
const SLOPE = { stone_brick_wall: 1 }, reg = s => s.replace(/([a-z])([A-Z])/g, '$1_$2').toLowerCase(), VAN = new Set(JSON.parse(fs.readFileSync(__dirname + '/essais/blocs_vanilla.json', 'utf8')));
LIST.forEach((S, n) => {
  grid = new Map(); H = S.h; seed = n * 131 + 7; S.make(n);
  // rien ne flotte : un bloc isole, sans aucun voisin, est retire
  for (const [k, { b }] of [...grid]) { if (air(b)) continue; const x = k % N, z = Math.floor(k / N) % N, y = Math.floor(k / N / N); if (y > F && [[1, 0, 0], [-1, 0, 0], [0, 1, 0], [0, -1, 0], [0, 0, 1], [0, 0, -1]].every(([a, c, d]) => air(get(x + a, y + c, z + d)))) grid.set(k, { b: V('air') }); }
  const pal = [], ix = {}, blocks = []; for (const [k, { b, nbt }] of [...grid].sort((a, c) => a[0] - c[0])) { if (!(b in ix)) { ix[b] = pal.length; const m = b.match(/^([^[]+)(?:\[(.*)])?$/); pal.push({ Name: m[1], ...(m[2] ? { Properties: Object.fromEntries(m[2].split(',').map(s => s.split('='))) } : {}) }); } const z = Math.floor(k / N) % N; blocks.push({ pos: [k % N, Math.floor(k / N / N), z], state: ix[b], ...(nbt ? { nbt } : {}) }); }
  for (const { Name } of pal) if (Name.startsWith('uranium:') ? !fs.existsSync(mc.abs(`${A}blockstates/${Name.slice(8)}.json`)) : !VAN.has(Name.slice(10))) throw new Error(S.id + ' : bloc inconnu ' + Name);
  fs.writeFileSync(mc.abs(`${D}structure/${S.id}.nbt`), zlib.gzipSync(Buffer.concat([Buffer.from([10]), str(''), P({ DataVersion: 4790, size: [N, H, N], palette: pal, blocks, entities: [] })]), { level: 9 }));
  console.log(S.id, `${N}x${H}x${N}`, blocks.length, 'blocs', pal.length, 'sortes');
  mc.json(`${D}worldgen/template_pool/${S.id}.json`, { name: U(S.id), fallback: 'minecraft:empty', elements: [{ weight: 1, element: { element_type: 'minecraft:single_pool_element', location: U(S.id), projection: 'rigid', processors: { processors: [] } } }] });
  mc.json(`${D}worldgen/structure/${S.id}.json`, { type: 'minecraft:jigsaw', start_pool: U(S.id), size: 1, max_distance_from_center: 80, spawn_overrides: {}, step: 'surface_structures', terrain_adaptation: 'beard_thin', start_height: { absolute: 1 - SOL }, project_start_to_heightmap: 'WORLD_SURFACE_WG', biomes: S.bio.map(b => U(reg(b))), use_expansion_hack: false });
  mc.json(`${D}worldgen/structure_set/${S.id}.json`, { structures: [{ structure: U(S.id), weight: 1 }], placement: { type: 'minecraft:random_spread', spacing: S.space[0], separation: S.space[1], salt: 1929122900 + n * 7919, exclusion_zone: { other_set: U(n ? LIST[n - 1].id : 'ground_zero_gate'), chunk_count: 4 } } });
  mc.json(`${D}tags/worldgen/structure/${S.id}.json`, { replace: false, values: [U(S.id)] });
  const d = JSON.parse(mc.read('elements/TestTower.mod.json')).definition; Object.assign(d, { structure: S.id, spacing: S.space[0], separation: S.space[1], restrictionBiomes: S.bio.map(b => 'CUSTOM:' + b), useStartHeight: true, startHeightMin: 1 - SOL, startHeightMax: 1 - SOL });
  mc.element(S.id.split('_').map(w => w[0].toUpperCase() + w.slice(1)).join(''), 'structure', { path: '~/dimension_biome/wasteland/structures', locked: true, def: d, files: ['template_pool', 'structure_set', 'structure'].map(k => `${D}worldgen/${k}/${S.id}.json`) });
});
{ const el = mc.R.mod_elements.find(e => e.name === 'UraniumGrid').path; mc.element('UraniumShrines', 'code', { reg: 'uranium_shrines', locked: true, path: el, files: [`${mc.J}UraniumShrines.java`] }); }
mc.save();
