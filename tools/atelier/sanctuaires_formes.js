// Les huit lieux des boss, sculptes avec batir.js (demande du 2026-12-30 : un autel par boss, chacun sa structure). Ecrits dans le projet par sanctuaires.js, qui sait aussi les photographier.
// Chaque fonction recoit un site vide et son numero de boss ; l'autel est toujours a la verticale du centre, l'entree au sud (+z).
const { S, P, FAM: M, one, ramp, blend, Site, n3, h3, V, U, clamp } = require('./batir.js');
const TAU = Math.PI * 2, R = Math.hypot, deg = (x, z) => (Math.atan2(z, x) * 180 / Math.PI + 360) % 360, near = (a, b) => Math.abs(((a - b) % 360 + 540) % 360 - 180), pol = (a, r) => [Math.cos(a * Math.PI / 180) * r, Math.sin(a * Math.PI / 180) * r];
/** Repeint le dallage : m(x, z, rayon, angle) donne un bloc, une famille, ou rien. */
const inlay = (t, m) => { for (let x = -t.C; x <= t.C; x++) for (let z = -t.C; z <= t.C; z++) { if (t.void_(x, -1, z)) continue; const b = m(x, z, R(x, z), deg(x, z)); if (b) t.put(x, -1, z, b); } };
/** Marches : rayons du bas vers le haut, un demi-bloc chacune ; m(i) : matiere de la marche i ; n cotes (0 : rond). Rend la hauteur du dessus. */
const steps = (t, rs, m, n = 0, turn = 0) => { rs.forEach((r, i) => t.carve(S.cyl([0, i >> 1, 0], r, i % 2 ? 1 : .5, r, n, turn), m(i), { b: [-9, i >> 1, -9, 9, i >> 1, 9] })); return rs.length / 2; };
/** Gravats : petits tas autour de points. */
const rubble = (t, pts, m) => pts.forEach(([x, z, r = 1.6], i) => t.carve(S.rough(S.ell([x, 0, z], [r, r * .55, r * .9]), .7, 1.3, i + 3), m, { b: [x - 4, 0, z - 4, x + 4, 3, z + 4], keep: true }));
const light = s => one(V(s)), bulb = one('minecraft:waxed_copper_bulb[lit=true,powered=false]');

// ================================================================== Donar : le tokamak eventre, seize bobines, quatre pylones, une couronne pendue
function donar(t, n) {
  const stone = blend([M.dt, M.db, M.pd, M.cdt], { s: 3 }), dark = ramp([M.dt, M.pd, M.db], (x, y) => y / 14, { s: 4 }), cu = ramp([M.cu3, M.cu2, M.cu1, M.cu], (x, y) => .12 + y / 13, { s: 7, j: .22 }), cuTop = ramp([M.cu3, M.cu2, M.cu1, M.cu], (x, y) => .05 + y / 25, { s: 8, j: .2 });
  t.ground(21, stone, blend([M.cd, M.dt]), 26);
  inlay(t, (x, z, r, a) => r > 19.3 && r < 20.4 ? (near(a % 22.5, 0) < 2 || near(a % 22.5, 22.5) < 2 ? V('sea_lantern') : M.cu3) : r > 7 && r < 8 ? M.cu2 : r > 8 && r < 19.3 && near(a % 45, 22.5) * r < 38 && a % 45 > 10 ? M.pd : null);
  const top = steps(t, [6.4, 5.3, 4.2, 3.1], i => [M.db, M.pd, M.cu2, M.pd][i], 8, 22.5);
  // le tore et ses bobines
  const Y = 4.6, RR = 14, open = a => near(a, 90) < 35 || near(a, 318) < 15, gap = (x, y, z) => { const a = deg(x, z), e = (n3(x / 2, y / 2, z / 2, 9) - .5) * 7; return near(a, 90) < 35 + e || near(a, 318) < 15 + e ? 1 : -1; };
  const seg = (x, z) => { const s = 22.5, a = deg(x, z) + 11.25; return Math.abs((a % s) - s / 2) * Math.PI / 180 * R(x, z); }; // distance a la bobine la plus proche, le long du tour
  t.carve((x, y, z) => { const q = R(R(x, z) - RR, y - Y); return gap(x, y, z) > 0 ? 1 : q - 1.7; }, (x, y, z) => R(R(x, z) - RR, y + .5 - Y) < .9 ? V('sea_lantern') : V('light_blue_stained_glass'), { b: [-21, 0, -21, 21, 9, 21], full: true });
  t.carve((x, y, z) => { const q = R(R(x, z) - RR, y - Y), win = Math.max(1.5 - Math.abs(seg(x, z) - 2.75) < 0 ? 1 : -1, Math.abs(y - Y) - 1.4); return gap(x, y, z) > 0 ? 1 : Math.max(q - 3.3, 2.3 - q, -win); }, cu, { b: [-21, -1, -21, 21, 9, 21] });
  const rib = (q, y, w) => { const o = Math.max(R(q - RR, (y - 5) * .98) - 6.6, 8.7 - q), i = Math.max(R(q - RR, (y - 5) * .98) - 4.9, 10 - q); return Math.max(o, -i, Math.abs(w) - 1.05); };
  const ribs = (x, y, z) => { const a = deg(x, z), k = Math.round(a / 22.5) * 22.5; return open(k) ? 1 : rib(R(x, z), y, seg(x, z)); };
  t.carve(ribs, (x, y, z) => { const q = R(R(x, z) - RR, y + .5 - 5); return q < 5.5 && y > 0 ? cu(x, y, z) : dark(x, y, z); }, { b: [-22, -2, -22, 22, 12, 22] });
  for (let i = 0; i < 16; i++) { const a = i * 22.5; if (open(a)) continue; for (const [r, y] of [[RR + 2, 11], [RR - 2, 11]]) { const [x, z] = pol(a, r); if (!t.void_(x, y, z)) t.put(x, y, z, bulb); } }
  // la bobine tombee, dehors, au nord-est
  t.carve((x, y, z) => { const u = x - 15, w = z + 11.5, v = y - 1 - u * .16; return Math.max(R(u, w) - 6, 4.4 - R(u, w), Math.abs(v) - .9); }, dark, { b: [8, 0, -20, 22, 5, -4], keep: true });
  // les pylones
  for (const [sx, sz, h] of [[-1, -1, 25], [1, -1, 25], [-1, 1, 25], [1, 1, 9]]) {
    const x = sx * 17, z = sz * 17, b = [x - 5, -5, z - 5, x + 5, 38, z + 5], full = h > 20;
    t.carve(S.uni(S.cyl([x, -5, z], 3.6, 6.5, 3.6, 8, 22.5), S.cyl([x, 1.5, z], 2.9, 1, 2.4, 8, 22.5)), stone, { b });
    t.carve(S.ruin(S.cyl([x, 2.5, z], 1.75, h - 7, 1.35), full ? 99 : h - 2, 1.6, 2), (a, y, c) => y % 3 === 0 ? dark(a, y, c) : cuTop(a, y, c), { b });
    if (!full) { t.carve(S.cap([x - 6, .9, z + 1], [x - 12.5, .8, z + 3], 1.5, 1.2), (a, y, c) => Math.round(a) % 3 === 0 ? M.pd : M.cu2, { b: [x - 16, 0, z - 3, x, 4, 22], keep: true }); rubble(t, [[x - 3, z + 1, 1.8], [x + 2, z - 3, 1.4]], M.cu3); continue; }
    for (let k = 4; k < h - 6; k += 3) t.carve(S.tor([x, k + .5, z], 2, .62), dark, { b });
    for (let k = 0; k < 3; k++) t.carve(S.cyl([x, h - 4.5 + k * 1.5, z], 2.3 - k * .25, .75), M.sq, { b });
    t.carve(S.cyl([x, h - 4.5, z], 1, 6), dark, { b }); t.carve(S.tor([x, h + 1.6, z], 2.5, 1.15), M.cu, { b }); t.carve(S.sph([x, h + 1.6, z], 1.3), light('sea_lantern'), { b, full: true }); for (let k = 0; k < 4; k++) t.put(x, h + 3 + k, z, k < 2 ? M.cu : k < 3 ? V('waxed_copper_block') : V('waxed_lightning_rod[facing=up,powered=false,waterlogged=false]'));
  }
  // la couronne, pendue aux pylones debout
  t.carve(S.tor([0, 20, 0], 5.2, 1.15), (x, y, z) => near(deg(x, z) % 45, 22.5) < 5 ? bulb : cuTop(x, y, z), { b: [-8, 17, -8, 8, 23, 8] });
  t.carve(S.ring(S.cap([5.2, 19.6, 0], [3.2, 15.2, 0], .95, .3), 8, 22.5), M.cu, { b: [-8, 14, -8, 8, 20, 8], keep: true });
  for (const [sx, sz] of [[-1, -1], [1, -1], [-1, 1]]) t.chain([sx * 15, 24, sz * 15], [sx * 4.3, 21, sz * 4.3], 2.4);
  t.chain([5, 21, 5], [7, 11, 7], -.5);
  rubble(t, [[9, 11, 2.2], [-9.5, 12.5, 1.7], [12, 5.5, 1.5]], blend([M.cu2, M.dt, M.cu3], { sc: 1.6 }));
  t.chest(-9, 0, -4, 'east', this.loot).chest(9, 0, -4, 'west', this.loot).altar(n, top);
}
// ================================================================== Vaelkor : le bastion fondu, et l'epee colossale enchainee dans son cratere
function vaelkor(t, n) {
  const { cells } = require('./art.js'), SZ = -10, near0 = (x, y, z) => R(x, (y - 2) * .8, z - SZ);
  const brick = blend([M.pbb, M.pbb, M.cpbb, M.bs], { sc: 2.6, s: 2 }), wall = ramp([M.bs, M.pbb, M.cpbb, M.pbb, M.db], (x, y) => .1 + y / 20, { s: 5 }), hot = blend([one('minecraft:magma_block'), M.corium, M.corium, one('minecraft:shroomlight')], { sc: 1.5, s: 6 }), rock = (x, y, z) => { const q = near0(x, y, z) + (n3(x / 2, y / 2, z / 2, 8) - .5) * 4; return q < 4.2 ? hot(x, y, z) : q < 6.4 ? M.corium : q < 8.5 ? M.basalt : M.bs; };
  t.ground(21.5, brick, blend([M.bs, one('minecraft:basalt')]), 20);
  inlay(t, (x, z, r) => { const q = R(x, z - SZ), [d] = cells(x / 5.5 + 40, z / 5.5 + 40, 12), w = .22 - q * .0085 + (n3(x / 4, 0, z / 4, 3) - .5) * .12; return r > 7.5 && d < w ? (d < w * .5 ? V('magma_block') : U('corium_crust')) : r > 19.4 && r < 20.6 ? M.pb : null; });
  const top = steps(t, [8.4, 7, 5.6, 4.2], i => [M.pbb, M.gbs, M.pbb, M.pb][i], 4, 45);
  // le mur : octogone, creneaux, fenetres en arc brise ; il s'effondre vers le sud
  const face = (x, z) => { const s = 45, a = ((deg(x, z) + 22.5) % s) - s / 2; return Math.tan(a * Math.PI / 180) * 17.6; }, apo = (x, z) => R(x, z) * Math.cos((((deg(x, z) + 22.5) % 45) - 22.5) * Math.PI / 180), high = (x, z) => 13.5 + (near(deg(x, z), 270) < 60 ? 3 : 0) - 9 * Math.max(0, n3(x / 5, 1, z / 5, 21) - .42) - (near(deg(x, z), 20) < 26 ? 5 : 0);
  const win = P.gothic(1.45, 4.2), arch = P.gothic(3.2, 5);
  const wallF = (x, y, z) => { const u = face(x, z), d = apo(x, z) - 17.6, S0 = near(deg(x, z), 90) < 22.5, cren = y > 12.6 && y < 14.4 && Math.abs(((u + 40.75) % 3) - 1.5) > .75 ? 1 : -1; let f = Math.max(Math.abs(d) - (y < 2 ? 1.5 : 1), y - 14, cren); for (const k of [-4.4, 0, 4.4]) if (!S0) f = Math.max(f, -Math.max(win(u - k, y - 4), 3.9 - y)); return S0 ? Math.max(f, -arch(u, y + .2)) : f; };
  t.carve(S.ruin(wallF, high, 1.6, 2.6), wall, { b: [-21, -2, -21, 21, 17, 21] });
  // tours aux angles
  [[67.5, 11, 3], [112.5, 15, 3], [22.5, 8, 2.6], [157.5, 18, 2.8], [337.5, 16, 2.8], [202.5, 11, 2.6], [292.5, 27, 3.1], [247.5, 24, 3.1]].forEach(([a, h, r], i) => {
    const [x, z] = pol(a, 19), b = [x - 6, -5, z - 6, x + 6, h + 13, z + 6], whole = i > 5, A = (px, pz) => Math.atan2(pz - z, px - x);
    const body = S.uni(S.cyl([x, -5, z], r + .7, 7.5, r, 8, 22.5), S.cyl([x, 0, z], r, h, r, 8, 22.5), S.cyl([x, h - 1.6, z], r - .2, 1.4, r + .8, 8, 22.5), S.int(S.cyl([x, h - .3, z], r + .8, 2.1, r + .8, 8, 22.5), (px, y, pz) => y > h + .6 && Math.abs((A(px, pz) * 8 / Math.PI + 32) % 2 - 1) < .5 ? 1 : -1)), room = S.cyl([x, 1, z], r - 1.25, 60);
    const slit = (px, y, pz) => { const k = ((y - 5) % 6 + 6) % 6, q = Math.abs(((A(px, pz) * 2 / Math.PI + 8.5) % 1) - .5) * r * 1.57; return y > 4 && y < h - 3 ? Math.max(q - .45, Math.abs(k - 2) - 1.4) : 1; };
    const f = S.sub(body, room, slit); t.carve(whole ? f : S.ruin(f, h - 1.5, 2.6, 2.4, i + 4), wall, { b });
    if (i > 5) { t.carve(S.sub(S.cyl([x, h + 1, z], r + 1, 11, .1, 8, 22.5), room), ramp([M.db, M.dt, M.pd], (a1, y) => (y - h) / 11, { s: 3 }), { b }); t.put(x, h + 12, z, V('polished_blackstone_wall')); }
    for (let k = 0; k < 5; k++) { const q = A(0, SZ) + (k - 2) * .42 + h3(k, i, 1) * .3, L = 3 + h3(k, i, 2) * (h * .6), y0 = whole ? h - 3 : h - 5; if (h3(k, i, 5) < .35) continue; for (let y = 0; y < L; y++) { const px = x + Math.cos(q) * (r + .3), pz = z + Math.sin(q) * (r + .3); if (y0 - y > 0) t.put(px, y0 - y, pz, y > L - 3 ? V('magma_block') : U('corium_crust')); } } // coulees
  });
  // le cratere
  t.carve(S.sub(S.rough(S.ell([0, -1, SZ], [9, 4.6, 7]), 1.3, 2.2, 4), S.ell([0, 4.2, SZ], [4.4, 3, 3.2])), rock, { b: [-11, 0, -20, 11, 6, -5] });
  // l'epee : penchee, tranchants clairs, gouttiere incandescente
  const lean = f => S.rot(S.rot(f, 'z', 6, [0, 0, SZ]), 'x', -5, [0, 0, SZ]), box = [-14, -4, -22, 14, 45, 0], w = y => y < 3 ? 2 + (y + 4) * .2 : 3.4 + .3 * Math.sin((y - 3) / 21 * 3);
  const blade = (x, y, z) => { const k = w(y), q = z - SZ; return y > 26 ? 1 : Math.max(Math.abs(x) - k, Math.abs(q) - .5 - 1.3 * (1 - Math.abs(x) / k), -4 - y); };
  t.carve(lean(blade), ramp([M.db, M.pd, M.pd, M.ptuff], (x, y) => y / 26, { s: 4 }), { b: box }); t.carve(lean((x, y, z) => Math.max(blade(x, y, z), w(y) - 1.05 - Math.abs(x))), M.pand, { b: box }); t.carve(lean((x, y, z) => Math.max(Math.abs(x) - .55, Math.abs(z - SZ) - 2.1, y - 23, 1 - y)), (x, y) => y < 12 + h3(x, y, 3) * 5 ? light('shroomlight') : one('minecraft:magma_block'), { b: box, full: true });
  const guard = P.poly([[-11, 20], [-10.8, 25], [-7, 27.4], [-3, 29], [3, 29], [7, 27.4], [10.8, 25], [11, 20], [8.8, 22.8], [5.4, 24.2], [3, 23.4], [-3, 23.4], [-5.4, 24.2], [-8.8, 22.8]]);
  t.carve(lean(S.ext(guard, 'z', SZ - 1.5, SZ + 1.5)), (x, y) => Math.abs(x) > 8 ? M.gbs : M.pbb, { b: box }); t.carve(lean(S.sph([0, 26.2, SZ], 1.9)), light('shroomlight'), { b: box, full: true }); t.carve(lean(S.tor([0, 26.2, SZ], 2.3, .75, 'z')), M.gbs, { b: box });
  t.carve(lean(S.cap([0, 28, SZ], [0, 37, SZ], 1.05)), (x, y) => y % 2 ? M.rnb : M.nb, { b: box }); t.carve(lean(S.ext(P.uni(P.sub(P.disc(3.7, 0, 40.2), P.disc(2.8, 0, 40.2)), P.disc(.8, 0, 40.2), P.int(P.disc(3, 0, 40.2), (u, v) => Math.abs((Math.atan2(v - 40.2, u) * 180 / Math.PI + 330 + 60) % 120 - 60) - 26)), 'z', SZ - .8, SZ + .8)), M.gbs, { b: box });
  // quatre chaines la retiennent
  for (const [a, h] of [[292.5, 24], [247.5, 21], [157.5, 14], [22.5, 7]]) { const [x, z] = pol(a, 17.4), s = Math.sign(x); t.links([x, h, z], [s * 9.5 + 2, 23, SZ - 1], 3, M.db, 1.35, .5); }
  for (const s of [-1, 1]) for (const z of [9.5, 14]) { t.carve(S.uni(S.cyl([s * 4.4, 0, z], 1.15, .5, 1.15, 4, 45), S.cap([s * 4.4, 0, z], [s * 4.4, 2, z], .5)), M.pbb, { b: [s * 4.4 - 2, 0, z - 2, s * 4.4 + 2, 3, z + 2] }); t.put(s * 4.4, 3, z, V('gilded_blackstone')); t.put(s * 4.4, 4, z, 'minecraft:campfire[facing=north,lit=true,signal_fire=false,waterlogged=false]'); }
  rubble(t, [[13, 6, 2.6], [12, -2, 1.7], [-12, 9, 2.1], [9, 12.5, 1.6], [-7.5, 15, 1.4]], blend([M.pbb, M.bs, M.corium], { sc: 1.7 }));
  t.chest(-13, 0, -6, 'south', this.loot).chest(13, 0, -7, 'south', this.loot).altar(n, top);
}
// ================================================================== Bakel : la grande presse figee au milieu d'un moulage, ses cuves, et ce qui essaie d'en sortir
function bakel(t, n) {
  const conc = blend([M.conc, M.conc, M.rconc, M.and], { sc: 3.6, s: 2 }), mach = ramp([M.rust, M.pd, M.steel, M.steel], (x, y) => .3 + y / 40, { s: 4, j: .3 }), beam = ramp([M.rust, M.steel, M.pd], (x, y) => .25 + y / 34, { s: 9, j: .34 }), hz = U('hazard_concrete');
  const goo = ramp([one('minecraft:honey_block'), one('minecraft:orange_stained_glass'), one('minecraft:resin_block')], () => .5, { j: .6, sc: 1.8, s: 5 }), skin = M.sand, pool = blend([one('minecraft:resin_block'), one('minecraft:orange_terracotta'), one('minecraft:honeycomb_block')], { sc: 1.6, s: 6 });
  t.ground(21.5, conc, blend([M.conc, M.and]), 22);
  inlay(t, (x, z, r) => { const a = Math.abs(x), b = Math.abs(z), sq = Math.max(a, b * 1.2); if (sq > 11.4 && sq < 12.6 && r < 20.6) return hz; if (z > 12.6 && (a === 3 || a === 4)) return a === 4 ? hz : M.pd; if (r > 6 && (a % 7 === 5 && b < 10 && a > 6 || b % 7 === 5 && a < 11 && b > 6)) return U('perforated_tile'); return n3(x / 4, 0, z / 4, 31) > .74 && r > 7 ? pool(x, 0, z) : null; });
  const top = steps(t, [8.6, 7.2, 5.8, 4.4], i => [M.rconc, M.steel, M.pd, M.steel][i], 4, 45); for (const [x, z] of [[4, 4], [-4, 4], [4, -4], [-4, -4]]) { t.carve(S.cyl([x, 0, z], .8, 3.5), M.pd, { b: [x - 2, 1, z - 2, x + 2, 4, z + 2] }); t.put(x, 4, z, U('warning_light')); }
  // la presse : quatre colonnes, la traverse, le verin, le demi-moule du haut
  for (const sx of [-1, 1]) for (const sz of [-1, 1]) { const x = sx * 9, z = sz * 6; t.carve(S.uni(S.cyl([x, -3, z], 2.3, 4.5, 2.1, 8, 22.5), S.cyl([x, 0, z], 1.15, 21), S.cyl([x, 14.4, z], 1.8, 1.2)), (a, y, c) => y < 2 ? M.rconc : y < 13 || y > 15 ? M.ptuff : mach(a, y, c), { b: [x - 4, -3, z - 4, x + 4, 22, z + 4] }); for (const y of [4, 8, 12]) t.carve(S.cyl([x, y, z], 1.65, .75), M.pd, { b: [x - 4, y, z - 4, x + 4, y, z + 4] }); }
  const Yc = 21; t.carve(S.uni(S.box([0, Yc, 0], [11.6, 2.6, 8.4], .5), S.box([0, Yc + 2.4, 0], [8, 1, 9.2], .3), S.box([0, Yc, 0], [12.4, 1, 6.4])), (x, y, z) => y === 18 ? one(hz) : beam(x, y, z), { b: [-13, 17, -10, 13, 25, 10] });
  for (let x = -10; x <= 10; x += 4) for (const s of [-1, 1]) t.carve(S.box([x, Yc, s * 8.4], [.55, 2.8, .7]), M.pd, { b: [x - 1, 18, s * 8 - 2, x + 1, 24, s * 8 + 2] });
  t.carve(S.uni(S.cyl([0, 24, 0], 4.6, 8, 4.6), S.cyl([0, 31, 0], 5.3, 1.5), S.cyl([0, 25.5, 0], 5.2, 1), S.cyl([0, 32.5, 0], 3.4, 1.5, 2.2)), (x, y) => y === 28 || y === 29 ? one(hz) : y > 30 || y === 25 ? M.pd : M.ptuff, { b: [-6, 24, -6, 6, 35, 6] }); t.carve(S.cyl([0, 34, 0], 1, 3), M.cu2, { b: [-2, 34, -2, 2, 37, 2] });
  t.carve(S.uni(S.cyl([-4, 14, 0], .9, 5), S.cyl([4, 14, 0], .9, 5), S.cyl([0, 14, 0], 2, 5)), M.pand, { b: [-6, 14, -3, 6, 18, 3] });
  const cav = S.ell([0, 11, 0], [4.4, 3, 3.6]), platen = S.uni(S.box([0, 13.2, 0], [6.6, 1.8, 5.6], .6), S.box([0, 14.9, 0], [7.6, .7, 6.4], .2)); t.carve(S.sub(platen, cav), (x, y, z) => y === 14 ? one(hz) : mach(x, y + 20, z), { b: [-9, 10, -8, 9, 16, 8] });
  // la resine qui n'a jamais fini de tomber
  t.carve(S.shell(cav, .7), goo, { b: [-5, 10, -5, 5, 13, 5], keep: true, full: true }); for (let i = 0; i < 15; i++) { const [x, z] = pol(i * 137.5, 1.6 + h3(i, 1, 1) * 4.6), L = 2 + h3(i, 2, 1) * 6.5; t.carve(S.cap([x, 12, z], [x + .4, 12 - L, z], .95, .25), goo, { b: [x - 2, 3, z - 2, x + 2, 12, z + 2], keep: true, full: true }); }
  for (const [x, z, L] of [[-11.5, 3, 11], [11.5, -2, 8], [-6, 8.6, 9], [7, 8.6, 13], [-3, -8.8, 12]]) { t.carve(S.cap([x, 18, z], [x, 18 - L, z], 1, .35), goo, { b: [x - 2, 0, z - 2, x + 2, 18, z + 2], keep: true, full: true }); t.carve(S.ell([x, 0, z], [2.6, .8, 2]), pool, { b: [x - 4, 0, z - 4, x + 4, 1, z + 4], keep: true, full: true }); }
  // les cuves, leurs tuyaux
  const vat = (x, z, r, h, fill, broken) => { const b = [x - r - 2, -3, z - r - 2, x + r + 2, h + 4, z + r + 2]; let f = S.sub(S.uni(S.cyl([x, -3, z], r, h + 3), S.cyl([x, h - 1, z], r + .6, 1), S.cyl([x, 2, z], r + .5, .8), S.cyl([x, 0, z], r + .7, .8)), S.cyl([x, 1, z], r - 1.1, 60)); if (broken) f = S.ruin(f, (a, c) => h - 1 - 3.4 * Math.max(0, Math.cos(Math.atan2(c - z, a - x) - broken)), .5, 2.4); t.carve(f, (a, y) => y < 1 ? M.pd : y === 2 || y === h - 1 ? M.pd : M.pand, { b }); t.carve(S.cyl([x, 0, z], r - 1, h - 2.6), fill, { b, keep: true, full: true }); };
  vat(-15, -8, 4.6, 12, goo, 0); vat(-15, 7.5, 4, 7, blend([one('minecraft:resin_block'), one('minecraft:honey_block')]), 5.6); vat(15.5, 7, 3.6, 5, blend([one('minecraft:magenta_terracotta'), one('minecraft:pink_terracotta')]), 2.4);
  { const x = 15.5, z = -7, b = [10, -3, -13, 21, 26, -1]; t.carve(S.uni(S.cyl([x, 4, z], 4.2, 12), S.cyl([x, 16, z], 4.2, 3.4, 1.4), S.cyl([x, 1.5, z], 1.3, 3, 4), S.cyl([x, 8, z], 4.7, .8), S.cyl([x, 13, z], 4.7, .8), ...[45, 135, 225, 315].map(a => { const [u, v] = pol(a, 3.6); return S.cyl([x + u, -2, z + v], .7, 7); })), (a, y, c) => y === 10 || y === 11 ? one(hz) : ramp([M.rust, M.ptuff, M.and], (p, q) => q / 20, { s: 12, j: .3 })(a, y, c), { b }); }
  const pipe = (pts, m = M.cu2, r = .8) => { for (let i = 1; i < pts.length; i++) t.carve(S.cap(pts[i - 1], pts[i], r), m, { b: [Math.min(pts[i][0], pts[i - 1][0]) - 2, Math.min(pts[i][1], pts[i - 1][1]) - 2, Math.min(pts[i][2], pts[i - 1][2]) - 2, Math.max(pts[i][0], pts[i - 1][0]) + 2, Math.max(pts[i][1], pts[i - 1][1]) + 2, Math.max(pts[i][2], pts[i - 1][2]) + 2], keep: true }); };
  pipe([[-15, 12, -8], [-15, 27.5, -8], [-4, 27.5, -1]], M.cu2, 1.05); pipe([[15.5, 19, -7], [15.5, 30, -7], [4, 30, -1]], M.cu3, 1.05); pipe([[-15, 6, 7.5], [-11, 9, 7.5], [-11, 21, 4]], M.rust, .8);
  // l'usine derriere : toits en dents de scie, vitres crevees
  const saw = (u, v) => { const k = ((u + 48) % 9 + 9) % 9; return Math.max(-v, v - 11 - k * .55, Math.abs(u) - 18); }, wnd = (u, v) => { const k = ((u + 48) % 4.5 + 4.5) % 4.5; return Math.max(Math.abs(k - 2.25) - 1.35, Math.abs(v - 6.5) - 2.6); };
  t.carve(S.ruin(S.ext(P.sub(saw, wnd), 'z', -19.4, -17.8), x => 17 - 10 * Math.max(0, n3(x / 5, 2, 0, 8) - .5) - (x > 6 ? (x - 6) * .7 : 0), 1.6, 2.6), ramp([M.conc, M.and, M.conc, M.rust], (x, y) => y / 17, { s: 3, j: .24 }), { b: [-19, -2, -21, 19, 18, -16] }); for (let x = -17; x <= 17; x++) for (let y = 4; y < 9; y++) if (t.void_(x, y, -19) && h3(x, y, 4) < .34 && R(x, 19) < 25) t.put(x, y, -19, 'minecraft:light_gray_stained_glass_pane');
  { const x = 8, z = -17, b = [3, -2, -22, 13, 40, -12]; t.carve(S.ruin(S.sub(S.uni(S.cyl([x, -2, z], 2.9, 40, 1.9), S.cyl([x, 20, z], 2.7, 1.2), S.cyl([x, 30, z], 2.4, 1.2)), S.cyl([x, 1, z], 1.2, 60)), (a, c) => 35 + (a - x) * 1.2, 1.4, 2), ramp([M.mud, M.brick, M.brick, M.mud], (a, y) => y / 36, { s: 6, j: .2 }), { b }); }
  // la tete ratee, dans sa flaque ; la main qui sort de la cuve
  const hx = 11, hz2 = 12, hb = [hx - 8, 0, hz2 - 7, hx + 8, 13, hz2 + 9];
  t.carve(S.ell([hx, 0, hz2 + 1], [7.4, 1.1, 6.4]), pool, { b: hb, keep: true, full: true });
  t.carve(S.sub(S.uni(S.ell([hx, 4.4, hz2], [5, 6.2, 4.6]), S.box([hx, 7.5, hz2 + 3.6], [3.5, .5, .9]), S.box([hx, 5, hz2 + 4.2], [.5, 2, .8]), S.box([hx, 1, hz2 + 4], [2.5, 1, .6])), S.box([hx - 2, 6, hz2 + 4.5], [1.02, 1.02, 1.6]), S.box([hx + 2, 6, hz2 + 4.5], [1.02, 1.02, 1.6]), S.box([hx, 2.5, hz2 + 4.5], [2.5, .52, 1.6])), skin, { b: hb });
  for (const s of [-1, 1]) t.put(hx + s * 2, 6, hz2 + 2, one('minecraft:shroomlight')); for (const [a, b, h, L] of [[-4, 1, 7, 6], [4, 2, 6, 3], [-1, -3, 9, 3]]) for (let y = 0; y < L; y++) t.put(hx + a, h - y, hz2 + b, pool);
  const hand = (x0, y0, z0, x1, y1, z1) => { for (let x = x0; x <= x1; x++) for (let y = y0; y <= y1; y++) for (let z = z0; z <= z1; z++) t.put(x, y, z, skin); };
  hand(-16, 5, 7, -14, 11, 9); hand(-18, 12, 7, -12, 15, 8); hand(-17, 11, 7, -13, 11, 8); [[-18, 3], [-16, 5], [-14, 5], [-12, 4]].forEach(([x, L]) => { hand(x, 16, 8, x, 15 + L, 8); t.put(x, 16 + L, 9, skin); t.put(x, 15 + L, 9, skin); }); hand(-11, 12, 8, -11, 13, 8); hand(-10, 13, 8, -10, 15, 8);
  for (const [x, z, h] of [[8, 9, 2], [9, 10, 1], [-7, 13, 2], [-8, 12, 1], [-6, 12, 1], [17, 1, 2]]) for (let y = 0; y < h; y++) t.put(x, y, z, U('waste_drum')); for (const x of [-7, -6]) t.put(x, 0, -11, U('control_panel[facing=south]'));
  rubble(t, [[5, -14, 2.2], [-9, -14, 1.8], [18, -1, 1.5]], blend([M.conc, M.rust, M.and], { sc: 1.6 }));
  t.chest(-4, 0, -11, 'south', this.loot).chest(4, 0, -11, 'south', this.loot).altar(n, top);
}
// ================================================================== Orlogar : la tour de l'horloge arretee a 1 h 23, eventree sur son mouvement
function orlogar(t, n) {
  const ZF = -8, ZB = -18, stone = ramp([M.db, M.tb, M.sb, M.sb], (x, y) => .1 + y / 26, { s: 4, j: .26 }), trim = M.ptuff, dark = M.pd, roof = ramp([M.cu3, M.cu3, M.cu2], (x, y) => (y - 36) / 16, { s: 6, j: .3 }), glow = one('minecraft:verdant_froglight'), dy = 20, H = 32;
  t.ground(21.5, blend([M.tb, M.sb, M.db], { s: 7, sc: 4 }), blend([M.cd, M.tuff]), 20);
  // le parvis est un cadran : douze heures, deux cercles
  inlay(t, (x, z, r, a) => { const h = near(a % 30, 0) < 15 ? a % 30 : 30 - a % 30, off = Math.min(a % 30, 30 - a % 30) * Math.PI / 180 * r, big = Math.round(a / 30) % 3 === 0; if (z < -7) return null; return r > 19 && r < 20 || r > 12.6 && r < 13.4 ? M.cu3 : r > 14 && r < 18.4 && off < (big ? 1.05 : .55) ? (r > 17.2 ? V('verdant_froglight') : M.pd) : null; });
  // le socle : une roue dentee a plat
  t.carve(S.ext(P.gear(8.4, 18, 1.5, 20, 0), 'y', -.4, 1), M.cu2, { b: [-11, 0, -11, 11, 0, 11] }); t.carve(S.cyl([0, 0, 0], 7.4, 1), dark, { b: [-8, 0, -8, 8, 0, 8] }); t.carve(S.cyl([0, 1, 0], 5.8, .5), M.cu3, { b: [-7, 1, -7, 7, 1, 7] }); t.carve(S.cyl([0, 1, 0], 4.4, 1), trim, { b: [-6, 1, -6, 6, 1, 6] });
  // la tour
  const body = S.uni(S.box([0, 13, (ZF + ZB) / 2], [9, 19, 5]), S.box([0, 0, (ZF + ZB) / 2], [10.4, 2.2, 6.4]), S.box([0, 9.4, (ZF + ZB) / 2], [9.7, .5, 5.7]), S.box([0, 31.2, (ZF + ZB) / 2], [10.4, .9, 6.4]), S.box([0, 32.4, (ZF + ZB) / 2], [9.8, .5, 5.8]), ...[-9, 9].flatMap(x => [ZF + .4, ZB - .4].map(z => S.uni(S.cyl([x, -4, z], 1.9, 37, 1.9, 8, 22.5), S.cyl([x, 9, z], 2.4, 1, 2.4, 8, 22.5), S.cyl([x, 0, z], 2.6, 2, 2.2, 8, 22.5))))), room = S.box([0, 15.5, (ZF + ZB) / 2], [7.2, 14.8, 3.2]);
  const door = S.ext((u, v) => P.gothic(4.2, 4, 1.4)(u, v - 1), 'z', ZF - 2, ZF + 3), hole = S.ext(P.disc(8.2, 0, dy), 'z', ZF - 2, ZF + 2), slits = S.mir(S.uni(S.ext((u, v) => P.gothic(1, 5)(u - 0, v - 13), 'x', 6, 12) && ((x, y, z) => Math.max(P.gothic(1.05, 5)(z - (ZF + ZB) / 2, y - 13), 6 - x)), (x, y, z) => Math.max(P.gothic(1.05, 4)(z - (ZF + ZB) / 2, y - 2), 6 - x)));
  t.carve(S.sub(body, room, door, hole, slits), (x, y, z) => y >= 31 || y === 9 ? trim : Math.abs(x) > 7.6 && Math.abs(z - (ZF + ZB) / 2) > 3.6 ? (y % 4 === 0 ? trim : M.sb) : stone(x, y, z), { b: [-13, -4, -22, 13, 33, -4] });
  t.carve(S.ext((u, v) => Math.max(P.gothic(5.1, 4, 1.4)(u, v - 1), -P.gothic(4.2, 4, 1.4)(u, v - 1)), 'z', ZF - 1, ZF + 1), trim, { b: [-7, 0, ZF - 2, 7, 13, ZF + 2] });
  // le cadran, dont un quartier est tombe
  const HR = (a, r) => [Math.sin(a * Math.PI / 180) * r, dy + Math.cos(a * Math.PI / 180) * r], miss = (x, y) => { const a = (Math.atan2(x, y - dy) * 180 / Math.PI + 360) % 360; return Math.max(near(a, 245) - 27 - (n3(x / 2, y / 2, 0, 4) - .5) * 16, 0) > 0 ? 1 : -1; };
  t.carve(S.ext(P.sub(P.disc(9.3, 0, dy), P.disc(7.9, 0, dy)), 'z', ZF - .6, ZF + 1.4), M.cu1, { b: [-11, 9, ZF - 2, 11, 31, ZF + 2] });
  t.carve(S.ext((u, v) => Math.max(R(u, v - dy) - 8, -miss(u, v)), 'z', ZF - .5, ZF + .5), (x, y) => { const r = R(x, y - dy), a = (Math.atan2(x, y - dy) * 180 / Math.PI + 360) % 360, off = Math.min(a % 30, 30 - a % 30) * Math.PI / 180 * r; return r > 5.4 && r < 7.6 && off < (Math.round(a / 30) % 3 === 0 ? .9 : .5) ? one('minecraft:blackstone') : r < 7.8 && h3(x, y, 0, 3) < .1 ? M.pdio : M.sq; }, { b: [-9, 11, ZF - 1, 9, 29, ZF + 1], full: true });
  const hand = (a, len, w) => { const [ex, ey] = HR(a, len), [bx, by] = HR(a, -2); return S.uni(S.ext((u, v) => { const d = [ex - bx, ey - by], l = R(...d), p = ((u - bx) * d[0] + (v - by) * d[1]) / l, q = Math.abs((u - bx) * d[1] - (v - by) * d[0]) / l; return Math.max(-p, p - l, q - w); }, 'z', ZF + .6, ZF + 1.6)); };
  t.carve(hand(41.5, 5, .95), M.pbb, { b: [-9, 11, ZF, 9, 29, ZF + 3], full: true }); t.carve(hand(138, 7.2, .62), M.pbb, { b: [-9, 11, ZF, 9, 29, ZF + 3], full: true }); t.carve(S.ext(P.disc(1.1, 0, dy), 'z', ZF, ZF + 2), M.cu, { b: [-2, 18, ZF, 2, 22, ZF + 2] });
  // le mouvement, derriere, et le balancier arrete en plein elan
  for (const [x, y, z, r, k, m] of [[-4.6, 17.5, -11.4, 4.4, 12, M.cu], [2.6, 22, -11.4, 3.4, 10, M.cu1], [-2, 24.4, -13, 3, 9, M.cu2], [3, 15.4, -13, 3.6, 10, M.cu3]]) t.carve(S.mov(S.ext(P.gear(r, k, 1, .9, 4, 1.2), 'z', -.5, .5), x, y, z), m, { b: [x - 6, y - 6, z - 1, x + 6, y + 6, z + 1], keep: true });
  const sw = f => S.rot(f, 'z', 17, [0, 14, 0]); t.carve(sw(S.uni(S.cap([0, 15, ZF - 2.6], [0, 4.6, ZF - 2.6], .5), S.ext(P.disc(2.3, 0, 4), 'z', ZF - 3.2, ZF - 2))), (x, y) => y > 6 ? M.cu1 : M.cu, { b: [-7, 1, ZF - 5, 7, 16, ZF], keep: true }); t.carve(sw(S.ext(P.disc(1, 0, 4), 'z', ZF - 2.4, ZF - 1.4)), glow, { b: [-7, 1, ZF - 5, 7, 16, ZF], full: true });
  // le beffroi ouvert, la cloche, la fleche
  const zc = (ZF + ZB) / 2, post = S.uni(...[-7, 7].flatMap(x => [-3.6, 3.6].map(z => S.uni(S.cyl([x, H, zc + z], 1.35, 9, 1.35, 8, 22.5), S.cyl([x, H + .6, zc + z], 1.8, .9, 1.4, 8, 22.5)))), S.sub(S.box([0, H + 8.6, zc], [8.2, 2, 4.8]), S.ext((u, v) => P.gothic(5.2, 5, 1.2)(u, v - H - 1), 'z', -30, 0), (x, y, z) => P.gothic(2.4, 5.2, 1.3)(z - zc, y - H - 1)));
  t.carve(post, M.sb, { b: [-10, H, -21, 10, H + 11, -5] }); t.carve(S.box([0, H + 10.6, zc], [9.4, .5, 6]), trim, { b: [-11, H + 9, -21, 11, H + 12, -5] });
  t.carve(S.uni(S.cyl([0, H + 2.6, zc], 2.7, .8, 2.3), S.cyl([0, H + 3.2, zc], 2.1, 3, 1.3), S.cyl([0, H + 6, zc], .5, 4)), M.cu, { b: [-4, H, zc - 4, 4, H + 11, zc + 4] });
  t.carve((x, y, z) => { const h = (y - H - 11) / 13, w = 1 - h; return y < H + 11 ? 1 : Math.max(Math.abs(x) - 8.6 * w * (1 + .25 * h), Math.abs(z - zc) - 5.4 * w * (1 + .25 * h), y - H - 24); }, roof, { b: [-10, H + 11, -21, 10, H + 24, -5] });
  // engrenages tombes, a demi enterres
  const wheel = (x, y, z, r, k, ax, m) => t.carve(S.mov(S.ext(P.gear(r, k, 1.5, 1.5, 4, 1.9), ax, -.9, .9), x, y, z), m, { b: [x - r - 2, 0, z - r - 2, x + r + 2, y + r + 2, z + r + 2], keep: true, full: true });
  wheel(-15, 4, -5, 6.6, 12, 'z', M.cu1); wheel(16, 2, -5, 5.6, 11, 'z', M.cu2); wheel(-19, 3, 7, 6.6, 12, 'x', M.cu2); wheel(19, 4, 5, 5.4, 10, 'x', M.cu3); wheel(-12, 0, 15, 4.4, 9, 'y', M.cu3); wheel(12, 0, 14, 5.2, 10, 'y', M.cu1);
  for (const x of [-5.6, 5.6]) for (const z of [9.5, 16]) { t.carve(S.uni(S.cyl([x, 0, z], 1, .5, 1, 4, 45), S.cap([x, 0, z], [x, 3, z], .5)), M.tb, { b: [x - 2, 0, z - 2, x + 2, 3, z + 2], keep: true }); t.put(x, 4, z, V('verdant_froglight')); t.put(x, 5, z, V('tuff_brick_slab[type=bottom,waterlogged=false]')); }
  rubble(t, [[-6, 6.8 + 5, 1.6], [-11.5, -4, 2.2], [11, -5, 1.8], [4.5, 17, 1.4], [-7, -5.4, 1.3]], blend([M.sb, M.tb, M.cu3], { sc: 1.7 }));
  t.chest(-5, 0, -14, 'south', this.loot).chest(5, 0, -14, 'south', this.loot).altar(n, 2);
}
// ================================================================== Vesper : le theatre a ciel ouvert, le masque fendu au-dessus de la scene
function vesper(t, n) {
  const stone = blend([M.dt, M.pbb, M.pbb, M.db], { sc: 3.2, s: 3 }), wall = ramp([M.pbb, M.pbb, M.dt, M.dt], (x, y) => y / 26, { s: 4, j: .26 }), wood = M.oak, gold = one('minecraft:gilded_blackstone'), cloth = (a, b) => (x, y, z) => { const f = Math.sin(x * 1.75 + z * 1.2); return one(f > .35 ? a : f > -.5 ? b : 'minecraft:black_wool'); }, VI = 'minecraft:purple_concrete', MA = 'minecraft:purple_wool';
  t.ground(21.5, stone, blend([M.cd, M.bs]), 22);
  // parterre : l'allee, les cercles
  inlay(t, (x, z, r, a) => z > 7 && Math.abs(x) <= 2 ? (Math.abs(x) === 2 ? M.pd : V('purple_concrete')) : r > 20 && r < 20.8 ? M.pb : null);
  // la scene, qui avance jusqu'au centre
  const stage = S.uni(S.box([0, 1, -9], [13, 1, 9]), S.int(S.cyl([0, 0, 0], 7.6, 2), (x, y, z) => -z - 1)); t.carve(stage, (x, y, z) => y === 1 ? wood : M.pbb, { b: [-14, 0, -19, 14, 1, 8] });
  t.carve(S.sub(S.uni(S.box([0, 1.7, -9], [13.5, .3, 9.5]), S.int(S.cyl([0, 1.4, 0], 8.1, .6), (x, y, z) => -z - 1)), S.uni(S.box([0, 1.7, -9], [12.5, 1, 8.5]), S.cyl([0, 1, 0], 7.1, 2))), M.pd, { b: [-14, 1, -19, 14, 1, 9] });
  t.carve(S.uni(S.cyl([0, 2, 0], 4.6, .5), S.cyl([0, 2, 0], 3.4, 1)), M.pb, { b: [-5, 2, -5, 5, 2, 5] }); for (let i = 0; i < 9; i++) { const [x, z] = pol(20 + i * 17.5, 7.4); t.put(x, 2, z, V('soul_lantern[hanging=false,waterlogged=false]')); }
  t.carve(S.uni(S.box([0, .25, 9.4], [2, .25, 1]), S.box([0, .75, 8.4], [2, .75, .6])), M.pd, { b: [-3, 0, 7, 3, 1, 11] });
  // le cadre de scene
  const Z0 = -7, open = (u, v) => { const q = Math.max(Math.abs(u) - 10.4, -(v - 2)); return v < 13 ? q : R(u / 10.4, (v - 13) / 5.4) * 5.4 - 5.4 < 0 ? -.5 : 1; }, frame = P.rect(15, 11.6, 0, 9.8);
  t.carve(S.sub(S.ext(frame, 'z', Z0 - 1.6, Z0 + 1.2), S.ext(open, 'z', -20, 0)), wall, { b: [-17, 0, Z0 - 3, 17, 34, Z0 + 2] });
  t.carve(S.ext((u, v) => Math.max(open(u, v) - 1.5, -open(u, v)), 'z', Z0 + .4, Z0 + 2.2) , (x, y) => (Math.abs(x) + y) % 4 === 0 ? gold : M.pb, { b: [-13, 2, Z0, 13, 21, Z0 + 3], full: true });
  t.carve(S.box([0, 21.6, Z0], [15.8, .7, 2.6]), M.pb, { b: [-17, 20, Z0 - 4, 17, 23, Z0 + 4] });
  for (const s of [-1, 1]) for (const x of [13.6]) { t.carve(S.uni(S.cyl([s * x, 0, Z0 + 1.4], 2.2, 2, 1.9, 8, 22.5), S.cyl([s * x, 0, Z0 + 1.4], 1.4, 21, 1.4), S.cyl([s * x, 19.4, Z0 + 1.4], 1.5, 1.6, 2.3, 8, 22.5), S.cyl([s * x, 10, Z0 + 1.4], 1.9, 1)), (a, y) => y === 10 || y > 18 || y < 2 ? M.pb : M.pbb, { b: [s * x - 4, 0, Z0 - 2, s * x + 4, 22, Z0 + 5] }); t.carve(S.uni(S.cyl([s * x, 22, Z0 + .6], 1.2, 3, .8, 8, 22.5), S.cyl([s * x, 25, Z0 + .6], .9, 5, .1, 8, 22.5)), M.pbb, { b: [s * x - 3, 22, Z0 - 3, s * x + 3, 31, Z0 + 4] }); }
  // les rideaux : deux pans releves, un lambrequin a festons ; le fond noir
  const hang = (x, y) => { const s = Math.abs(x), tie = 7, in_ = y > tie ? 1.2 + (y - tie) * -.0 + 5.6 * Math.pow(Math.min(1, Math.abs(y - tie) / 11), .6) * -1 + 7.6 : 7.8 - (tie - y) * .22; return in_ - s; };
  t.carve((x, y, z) => { const fold = Math.sin(x * 1.75) * .5; return Math.max(hang(x, y), Math.abs(x) - 10.6, open(x, y), Math.abs(z - Z0 + 2.4 - fold) - .75, 2 - y); }, cloth(MA, VI), { b: [-11, 2, Z0 - 5, 11, 20, Z0], full: true });
  t.carve((x, y, z) => { const k = 4.2, fest = 15.2 - 2.3 * Math.sqrt(Math.max(0, 1 - ((((x + 2.1) % k + k) % k - 2.1) / 2.1) ** 2)); return Math.max(open(x, y), fest - y, Math.abs(z - Z0 + 1) - .6); }, (x, y) => { const k = 4.2, fest = 15.2 - 2.3 * Math.sqrt(Math.max(0, 1 - ((((x + 2.1) % k + k) % k - 2.1) / 2.1) ** 2)); return y < fest + 1 ? gold : cloth(VI, VI)(x, y, 0); }, { b: [-11, 11, Z0 - 2, 11, 20, Z0], full: true });
  for (const s of [-1, 1]) t.carve(S.box([s * 9, 7, Z0 - 2], [1.6, .5, 1.2]), gold, { b: [s * 9 - 3, 6, Z0 - 4, s * 9 + 3, 8, Z0] });
  t.carve(S.ruin(S.sub(S.uni(S.box([0, 9, -18.6], [13, 9, .8]), S.box([-12.6, 9, -13], [.8, 9, 6]), S.box([12.6, 9, -13], [.8, 9, 6])), S.ext((u, v) => P.gothic(2.4, 7)(u, v - 3), 'z', -22, -16)), (x, z) => 17 - (x > 2 ? (x - 2) * .5 : 0) - (z > -12 ? 0 : 1), 1.4, 2.6), wall, { b: [-14, 0, -20, 14, 19, -6] });
  // le masque, fendu : la moitie qui rit, la moitie qui pleure, posees de travers sur la corniche
  const mz = -6.4, half = (s, dy) => {
    const my = 31 + dy, crack = v => ((Math.floor(v) + 40) % 4 < 2) === s > 0 ? 1.5 : .5, brow = (a, b) => Math.abs(b - (s < 0 ? 5.4 - (a - 3.6) ** 2 * .16 : 4.2 + a * .28)) < .55 && a > 1 && a < 6.4, eye = (a, b) => s < 0 ? R((a - 3.7) / 2.1, (b - 1.4) / 1.5) < 1 && b > .7 : R((a - 3.7) / 1.9, (b - 1.5) / 1.7) < 1 && b < 2.4 - a * .12, mouth = (a, b) => { const q = s < 0 ? -5.2 + a * a * .15 : -3.8 - a * a * .13; return Math.abs(b - q) < 1 && a < 4.6; }, tear = (a, b) => s > 0 && Math.abs(a - 4) < .6 && b < 0 && b > -3.6;
    t.carve((x, y, z) => { const v = y - my; return Math.max((R(x / 7.7, v / (v < 0 ? 10 : 8.8), (z - mz + 1.4) / 4.6) - 1) * 4, mz - z, crack(v) - x * s); }, (x, y, z) => { const a = x * s, b = y + .5 - my; return eye(a, b) || mouth(a, b) ? (R(a - 3.7, b - 1.4) < .8 ? light('pearlescent_froglight') : one('minecraft:black_concrete')) : brow(a, b) ? one('minecraft:black_concrete') : tear(a, b) ? one('minecraft:purple_concrete') : s < 0 && R(a - 5, b + 1.4) < 1.1 ? one('minecraft:purple_concrete') : M.sq; }, { b: [s < 0 ? -9 : 0, 20, mz, s < 0 ? 0 : 9, 42, mz + 5] });
  };
  half(-1, .5); half(1, -1); t.carve(S.box([0, 30, mz - .5], [3, 7.5, .5]), one('minecraft:crying_obsidian'), { b: [-4, 22, mz - 1, 4, 39, mz], keep: true, full: true });
  for (const s of [-1, 1]) t.carve(S.ext(P.uni(P.sub(P.disc(3.4, s * 9.6, 25), P.disc(2.2, s * 9.6, 25)), P.disc(1.1, s * 9.6, 25), P.rect(2.4, .7, s * 11.4, 22.6)), 'z', Z0 - .9, Z0 + .9), M.pb, { b: [-15, 22, Z0 - 2, 15, 30, Z0 + 2], keep: true });
  // les loges
  for (const s of [-1, 1]) { const x = s * 17, z = 1, b = [Math.min(x - 5, x + 5), 0, z - 5, Math.max(x - 5, x + 5), 20, z + 5]; t.carve(S.ruin(S.sub(S.uni(S.cyl([x, -2, z], 3.6, 18, 3.6, 8, 22.5), S.cyl([x, 15, z], 4.2, 1.2, 4.2, 8, 22.5)), S.cyl([x, 7, z], 2.5, 7), S.cyl([x, 1, z], 2.5, 5), (a, y, c) => Math.max(P.gothic(1.7, 3)(R(a - x, c - z) < 0 ? 0 : c - z, y - 8.4), (a - x) * s), (a, y, c) => Math.max(P.gothic(1.2, 2.6)(c - z, y - 1), (a - x) * s)), s > 0 ? 12.5 : 99, 1.5, 2), wall, { b });
    t.carve(S.int(S.sub(S.cyl([x, 6, z], 4.9, 2.2), S.cyl([x, 7, z], 4.1, 4)), (a) => (a - x) * s + 1.2), M.pb, { b }); for (const k of [-2.6, 2.6]) for (let y = 9; y < 14; y++) t.put(x - s * 3.2, y, z + k, V(y > 10 ? 'purple_concrete' : 'black_wool')); if (s < 0) t.carve(S.cyl([x, 16, z], 4, 6.5, .1, 8, 22.5), M.dt, { b }); }
  // les gradins, un masque pose sur un siege
  const row = (r0, r1, h) => (x, y, z) => { const r = R(x, z), a = near(deg(x, z), 90); return Math.max(r0 - r, r - r1, y - h, a - 62, 2.7 - Math.abs(x)); };
  for (const [r0, r1, h] of [[11.5, 14, .5], [14, 17, 1.5], [17, 20.6, 2.5]]) { t.carve(row(r0, r1, h), stone, { b: [-21, 0, 3, 21, 3, 21], keep: true }); t.carve((x, y, z) => { const seat = Math.max(row(r0 + .8, r0 + 1.9, h + .5)(x, y, z), h - y), a = deg(x, z) * Math.PI / 180 * (r0 + 1.4); return Math.max(seat, n3(x / 2.4, h, z / 2.4, 5) > .7 ? 1 : -1, .32 - Math.abs(((a % 2.6) + 2.6) % 2.6 - 1.3) > 0 ? 1 : -1); }, M.mang, { b: [-21, 0, 3, 21, 4, 21] }); }
  // l'entree : un portique, et des ronces d'encre
  t.carve(S.uni(S.sub(S.ext(P.gothic(4.4, 6.4, 1.4), 'z', 19.4, 20.6), S.ext(P.gothic(3.2, 6.4, 1.4), 'z', 18, 22)), ...[-4, 4].map(x => S.uni(S.cyl([x, 0, 20], 1.5, 1, 1.3, 8, 22.5), S.cyl([x, 6, 20], 1.4, .8)))), M.pb, { b: [-7, 0, 18, 7, 17, 22] });
  for (const [p, q, r, k] of [[[14, 0, -15], [9, 9, -13], [3, 2, -14], 1], [[-15, 0, 10], [-11, 7, 9], [-8, 0, 12], 1], [[12, 0, 14], [16.5, 6, 9], [19, 0, 7], .9], [[-19.5, 0, -6], [-16, 11, -8], [-13.8, 21, -5], .9]]) { let last = null; for (let i = 0; i <= 10; i++) { const u = i / 10, c = p.map((v, j) => v * (1 - u) ** 2 + 2 * q[j] * u * (1 - u) + r[j] * u * u); if (last) t.carve(S.cap(last, c, k), blend([one('minecraft:obsidian'), one('minecraft:crying_obsidian'), one('minecraft:obsidian')], { sc: 1.4 }), { b: [Math.min(last[0], c[0]) - 2, Math.min(last[1], c[1]) - 2, Math.min(last[2], c[2]) - 2, Math.max(last[0], c[0]) + 2, Math.max(last[1], c[1]) + 2, Math.max(last[2], c[2]) + 2], keep: true, full: true }); last = c; } }
  rubble(t, [[16, -9, 2], [15.5, 6, 1.6], [-8, 14, 1.2]], blend([M.pbb, M.dt], { sc: 1.7 }));
  t.chest(-8, 2, -14, 'south', this.loot).chest(8, 2, -14, 'south', this.loot).altar(n, 3);
}
// ================================================================== Rufus : la porte de Ground Zero. L'anneau, la demi-sphere ouverte derriere lui, et le tournevis qui les separait.
// Lu par UraniumGroundZero : l'assemblage critique a la verticale du centre, en y = 3 ; le centre de l'anneau 7 blocs derriere et 10 plus haut ; un bloc plein a 12 au-dessus de ce centre.
function rufus(t, n) {
  const ZR = -7, YR = 13, GR = 12.4, conc = blend([M.conc, M.rconc, M.conc, M.and], { sc: 3.6, s: 4 }), lead = ramp([M.pd, M.lead, M.lead, M.pand], (x, y) => y / 27, { s: 5, j: .22 }), hz = one(U('hazard_concrete')), blue = one('minecraft:light_blue_stained_glass'), lamp = light('sea_lantern');
  t.ground(20.5, conc, blend([M.conc, M.cd]), 20);
  // le trefle de plomb, cerne d'eau bleue
  inlay(t, (x, z, r, a) => { const k = (a + 30) % 120, e = Math.min(k, Math.abs(k - 60), 120 - k) * Math.PI / 180 * r; return r > 14.2 && r < 15.4 ? blue : r > 5.6 && r < 13.2 && k < 60 ? (e < .75 ? blue : M.lead) : r > 13.2 && r < 14.2 || r > 15.4 && r < 16.4 ? M.pd : null; });
  for (let x = -20; x <= 20; x++) for (let z = -20; z <= 20; z++) if (t.get(x, -1, z) === blue.full) t.put(x, -2, z, lamp);
  const top = steps(t, [6, 5, 4, 3], i => [M.rconc, M.pd, M.lead, M.pd][i], 6, 0); for (let k = 0; k < 6; k++) { const [x, z] = pol(k * 60, 4.6); t.put(x, 1, z, U('warning_light')); }
  // la demi-sphere, ouverte vers le sud : coque de plomb, nervures, l'interieur baigne de bleu
  const q = (x, y, z) => R(x, y - YR, z - ZR), bowl = S.int(S.sub(S.sph([0, YR, ZR], 13.6), S.sph([0, YR, ZR], 11.6)), (x, y, z) => z - ZR + 1), th = (x, y) => (Math.atan2(y - YR, x) * 180 / Math.PI + 360) % 360, polar = (x, y, z) => Math.atan2(R(x, y - YR), ZR - z) * 180 / Math.PI;
  t.carve(S.ruin(bowl, (x, z) => 31 - 9 * Math.max(0, n3(x / 4 + 3, 3, z / 4, 12) - .45), 1.2, 3), (x, y, z) => { const p = polar(x, y + .5, z); return q(x, y + .5, z) < 12.6 ? (p < 11 ? lamp : p % 22 < 4.5 ? lamp : p % 22 < 9 ? one('minecraft:blue_ice') : M.pd) : near(th(x, y) % 30, 0) < 4 || near(th(x, y) % 30, 30) < 4 ? M.steel : lead(x, y, z); }, { b: [-14, 0, -21, 14, 27, ZR] });
  // l'anneau : douze segments, brides, joue interieure lumineuse, deux breches
  const gap = (x, y) => { const a = (Math.atan2(x, y - YR) * 180 / Math.PI + 360) % 360, e = (n3(x / 1.6, y / 1.6, 1, 3) - .5) * 9; return a > 27 + e && a < 46 + e || a > 304 + e && a < 312 + e; };
  const seg = (x, y) => { const a = (Math.atan2(x, y - YR) * 180 / Math.PI + 360) % 30; return Math.min(a, 30 - a) * Math.PI / 180 * GR; };
  const ring = (x, y, z) => { const u = R(x, y - YR) - GR, w = z - ZR, f = seg(x, y) < 1.1 ? .75 : 0; return gap(x, y) ? 1 : Math.max(Math.abs(u) - 1.55 - f, Math.abs(w) - 1.7 - f, Math.abs(u) + Math.abs(w) - 2.7 - f * 1.4); };
  t.carve(ring, (x, y, z) => { const u = R(x, y + .5 - YR) - GR; return seg(x, y + .5) < 1.1 ? M.steel : u < -.9 && Math.abs(z - ZR) < 1 ? lamp : u > .4 && Math.abs(z - ZR) > .8 && Math.floor(th(x, y) / 30) % 3 === 0 ? hz : M.lead; }, { b: [-16, -2, ZR - 3, 16, 29, ZR + 3] });
  // les berceaux
  for (const s of [-1, 1]) { t.carve(S.ext(P.sub(P.poly([[s * 20, 0], [s * 19.4, 5], [s * 17.4, 12.6], [s * 14.2, 13], [s * 9.4, 0]]), P.disc(GR + 1.4, 0, YR)), 'z', ZR - 3.4, ZR + 3.4), (x, y, z) => y === 11 || y === 12 ? hz : Math.abs(z - ZR) > 2.4 ? M.rconc : conc(x, y, z), { b: [-21, 0, ZR - 5, 21, 14, ZR + 5] }); t.put(s * 16, 13, ZR + 2, U('warning_light')); t.put(s * 16, 13, ZR - 2, U('warning_light'));
    for (const z of [ZR - 1.6, ZR + 1.6]) t.carve(S.cap([s * 17, 6, z], [s * 12.6, 9, z], .8), M.pand, { b: [-19, 4, ZR - 4, 19, 11, ZR + 4] }); }
  // le tournevis : la lame coincee dans la breche, le manche au-dessus de tout
  { const a = 36 * Math.PI / 180, p = k => [Math.sin(a) * k, YR + Math.cos(a) * k, ZR + .2], b = [2, 18, ZR - 5, 22, 43, ZR + 5]; t.carve(S.cap(p(8.6), p(20), 1.02), M.pand, { b, full: true }); t.carve(S.cap(p(7), p(9.4), .55, 1), M.pand, { b, full: true }); t.carve(S.cap(p(20), p(20.8), 1.7), M.pd, { b });
    t.carve((x, y, z) => { const u = x * Math.cos(a) - (y - YR) * Math.sin(a), k = x * Math.sin(a) + (y - YR) * Math.cos(a), w = z - ZR - .2, g = Math.atan2(w, u), fl = Math.cos(g * 6) * .22; return Math.max(21 - k, k - 30.5, R(u, w) - (k < 23 ? 1.7 + (k - 21) * .4 : k > 28.6 ? 2.7 - (k - 28.6) * .55 : 2.5) - fl); }, (x, y, z) => { const u = x * Math.cos(a) - (y - YR) * Math.sin(a), k = x * Math.sin(a) + (y - YR) * Math.cos(a); return k > 28.8 || k < 22 ? M.oak : M.mang; }, { b }); }
  // la salle de commande, eventree ; les murs de briques de plomb ; deux mats
  for (const s of [-1, 1]) { t.carve(S.ruin(S.sub(S.box([s * 16.5, 2, 6], [2.4, 2.6, 4.4], .3), S.box([s * 15.6, 2.4, 6], [2.2, 1.8, 3.4])), s < 0 ? 9 : 3.4, .8, 2), (x, y, z) => y === 4 ? M.pd : conc(x, y, z), { b: [-20, 0, 0, 20, 5, 12] }); for (const z of [5, 7]) t.put(s * 17, 0, z, U(`control_panel[facing=${s < 0 ? 'east' : 'west'}]`)); t.put(s * 17, 0, 6, U('warning_light'));
    for (let i = 0; i < 5; i++) for (let y = 0; y < 3 - (i > 2 ? i - 2 : 0); y++) t.put(s * (8 + i), y, 13 - (i >> 1), M.lead); for (let i = 0; i < 3; i++) t.put(s * 8, i < 2 ? 0 : 1, 14 + (i % 2), M.lead);
    const x = s * 12, z = 16, h = s < 0 ? 17 : 11; t.carve(S.uni(S.cyl([x, 0, z], 1.6, 1.5, 1.2, 8, 22.5), S.cap([x, 0, z], [x, h, z], .6)), M.pd, { b: [x - 3, 0, z - 3, x + 3, h + 1, z + 3], keep: true }); if (s < 0) { t.carve(S.box([x, h + .5, z], [2, .5, 1]), M.steel, { b: [x - 4, h, z - 2, x + 4, h + 1, z + 2] }); for (const k of [-1, 0, 1]) t.put(x + k, h, z - 1, lamp); } }
  for (const [x, z, h] of [[-10, 8, 1], [-11, 9, 2], [10, 9, 1], [11, 4, 1], [-12, 3, 1], [12, 5, 2]]) for (let y = 0; y < h; y++) t.put(x, y, z, U('waste_drum')); t.put(-9, 0, 10, U('waste_cask'));
  rubble(t, [[7.5, -2.4, 2.2], [9.6, .4, 1.5], [-8.5, -2, 1.4], [18, -1, 1.6]], blend([M.lead, M.pd, M.pand], { sc: 1.6 }));
  t.chest(-6, 0, -4, 'south', 'wasteland_gate').chest(6, 0, -4, 'south', 'wasteland_reactor').chest(16, 0, 9, 'west', 'wasteland_military').altar(n, top).put(0, top + 1, 0, U('critical_assembly'));
}
// ================================================================== Uriel : la premiere aube. Une rosace debout dans le desert vitrifie, deux ailes de pierre, un nimbe.
function uriel(t, n) {
  const Z = -13, white = blend([M.sq, M.sq, M.calc, M.qb], { sc: 3, s: 3 }), pale = ramp([M.sand, M.sand, M.calc, M.sq], (x, y) => .15 + y / 26, { s: 5, j: .26 }), sun = light('ochre_froglight'), glass = one('minecraft:yellow_stained_glass'), amber = one('minecraft:orange_stained_glass');
  t.ground(21.5, blend([M.sand, M.sand, M.calc], { sc: 4, s: 2 }), blend([M.sand, M.scorch]), 22);
  // les rayons : douze longs, douze courts, dans le verre du desert
  inlay(t, (x, z, r, a) => { const o = Math.min(a % 30, 30 - a % 30) * Math.PI / 180 * r, p = Math.abs(a % 30 - 15) * Math.PI / 180 * r, w = (21 - r) * .11; return r > 7 && r < 20.4 && o < w + .35 ? M.trin : r > 7.6 && r < 14.4 && p < (15 - r) * .11 + .3 ? sun : r > 7.6 && n3(x / 3, 0, z / 3, 9) > .73 ? M.trin : null; });
  const top = steps(t, [5.8, 4.8, 3.8, 2.8], i => [M.sq, M.sand, M.sq, M.sq][i]); inlay(t, (x, z, r) => r > 6.2 && r < 7 ? sun : null);
  // la facade : contreforts, rosace, pignon
  const ry = 16, face = P.uni(P.rect(8, 15.5, 0, 11.5), P.gothic(8, 20, 1.55)), rose = P.disc(6.6, 0, ry), door = P.gothic(2.5, 3.4, 1.5);
  t.carve(S.ruin(S.sub(S.ext(face, 'z', Z - 1.4, Z + 1.4), S.ext(rose, 'z', -20, 0), S.ext(door, 'z', -20, 0)), 99), pale, { b: [-10, -4, Z - 3, 10, 40, Z + 3] });
  t.carve(S.ext((u, v) => Math.abs(rose(u, v)) - .8, 'z', Z - 2, Z + 2), M.sq, { b: [-9, 7, Z - 3, 9, 25, Z + 3] }); t.carve(S.ext((u, v) => Math.max(P.gothic(8.7, 20, 1.52)(u, v), -P.gothic(7.4, 20, 1.55)(u, v), 19 - v), 'z', Z - 2, Z + 2), M.sq, { b: [-11, 19, Z - 3, 11, 42, Z + 3] }); t.carve(S.ext((u, v) => Math.max(P.gothic(3.4, 3.4, 1.5)(u, v), -door(u, v)), 'z', Z - 2, Z + 2), M.sq, { b: [-5, 0, Z - 3, 5, 10, Z + 3] });
  t.carve(S.ext(P.disc(5.9, 0, ry), 'z', Z - .5, Z + .5), (x, y) => { const v = y + .5 - ry, r = R(x, v), a = (Math.atan2(v, x) * 180 / Math.PI + 360) % 45, o = Math.min(a, 45 - a) * Math.PI / 180 * r; return r < 1.4 ? sun : o < .5 && r < 5.2 || Math.abs(r - 3.3) < .4 ? M.sq : r < 3.3 ? glass : r > 5.2 ? M.sq : amber; }, { b: [-7, 9, Z - 1, 7, 23, Z + 1], full: true });
  t.carve(S.ext(P.disc(5.4, 0, ry), 'z', Z - 1.5, Z - .5), sun, { b: [-7, 9, Z - 2, 7, 23, Z], full: true, keep: true });
  for (const s of [-1, 1]) for (const [x, z, h] of [[8.4, Z, 27], [8.4, Z + 3, 18]]) t.carve(S.uni(S.box([s * x, h / 2, z], [1.5, h / 2, 1.6]), S.cyl([s * x, h, z], 1.8, .8, 1.8, 4, 45), S.cyl([s * x, h + .8, z], 1.7, 5, .1, 4, 45)), (a, y, c) => y > h - .5 || y % 9 === 8 ? M.sq : pale(a, y, c), { b: [s * x - 3, 0, z - 3, s * x + 3, 34, z + 3] });
  // les ailes : trois rangs de plumes, deployees et ramenees vers l'avant
  const feather = (a, len, w) => { const c = Math.cos(a * Math.PI / 180), s = Math.sin(a * Math.PI / 180); return (u, v) => { const p = u * c + v * s, q = v * c - u * s; if (p < 0) return R(p, q) - w * .6; const k = p / len; return Math.max(Math.abs(q + p * p * .006) - w * (k < .7 ? .62 + k * .55 : Math.sqrt(Math.max(0, 1 - ((k - .7) / .3) ** 2)) * 1.005), p - len); }; };
  const wing = (rows, z0, m, th) => { const fs = rows.map(([a, len, w, u = 0, v = 0], i) => [feather(a, len, w), u, v, i % 2 * .5]); const at = (x, y, z) => { const u = Math.abs(x) - 7.2, v = y - 20.5, w = z - (z0 + Math.max(0, u) ** 2 * .034); let d = 9, e = 0; for (const [g, a, b, o] of fs) { const q = g(u - a, v - b), k = Math.max(q, Math.abs(w - o) - th); if (k < d) { d = k; e = q; } } return [d, e]; }; t.carve((x, y, z) => at(x, y, z)[0], (x, y, z) => at(x, y + .5, z)[1] > -.62 ? m[1] : R(Math.abs(x) - 7.2, y - 20.5) > m[3] ? m[2] : m[0], { b: [-22, 3, z0 - 2, 22, 48, z0 + 11] }); };
  wing([[86, 27, 1.9], [73, 26, 1.9], [60, 24, 1.9], [47, 20.5, 1.9], [34, 17.6, 1.8], [20, 15.6, 1.8], [5, 14.6, 1.7], [-11, 14, 1.7], [-28, 13, 1.7]], Z - .2, [M.sq, M.sand, M.sand, 16], .55);
  wing([[80, 17, 1.7], [64, 16, 1.7], [47, 14, 1.7], [29, 12, 1.6], [10, 10.6, 1.6], [-10, 9.8, 1.6], [-31, 9, 1.6]], Z + 1, [M.sq, M.pdio, M.sq, 9], .55);
  wing([[80, 9, 1.6], [58, 8.8, 1.6], [36, 8.2, 1.6], [14, 7.6, 1.5], [-10, 7, 1.5], [-34, 6.4, 1.4]], Z + 2.2, [M.sand, M.sq, M.sq, 5], .6);
  // le nimbe : cercle fin, aiguilles de lumiere
  t.carve(S.rot(S.ext((u, v) => { const r = R(u, v - 40), a = (Math.atan2(v - 40, u) * 180 / Math.PI + 360) % 30, o = Math.min(a, 30 - a) * Math.PI / 180 * r; return Math.min(Math.abs(r - 5.8) - .75, Math.max(o - .62, r - 9.6, 7.4 - r)); }, 'z', Z - .5, Z + .5), 'x', 8, [0, 40, Z]), (x, y) => Math.abs(R(x, y + .5 - 40) - 5.8) < 1.1 ? sun : M.cu1, { b: [-11, 29, Z - 4, 11, 50, Z + 4], full: true });
  t.carve(S.cap([0, 33.4, Z], [0, 35, Z], .8, .5), M.sq, { b: [-2, 32, Z - 2, 2, 37, Z + 2] });
  // le parvis : colonnes brisees, plumes fichees dans le sol, sable fondu
  for (const [a, h, w] of [[40, 11, 1], [140, 7, 0], [18, 5, 0], [162, 13, 1], [66, 3.4, 0], [114, 9, 0]]) { const [x, z] = pol(a, 16.4), b = [x - 3, -2, z - 3, x + 3, h + 4, z + 3]; t.carve(S.uni(S.box([x, .5, z], [1.9, .5, 1.9]), S.ruin((p, y, r) => { const g = Math.atan2(r - z, p - x); return Math.max(R(p - x, r - z) - 1.45 - Math.cos(g * 8) * .08, 1 - y, y - h); }, w ? 99 : h - .8, .9, 1.6)), white, { b }); if (w) { t.carve(S.uni(S.cyl([x, h, z], 1.7, .8, 2.2), S.box([x, h + 1.2, z], [1.9, .4, 1.9])), M.sq, { b }); t.put(x, h + 2, z, sun); } }
  for (const [x, z, lean, h] of [[11, 7, 14, 8], [-9.5, 10, -18, 6.5], [13.5, -3, -8, 7]]) t.carve(S.rot(S.mov((p, y, r) => Math.max(feather(90, h, 1.3)(p, y), Math.abs(r) - .5), x, -1, z), 'z', lean, [x, 0, z]), M.sq, { b: [x - 5, 0, z - 1, x + 5, 10, z + 1], keep: true });
  for (const [x, z, r] of [[-15, 4, 3], [16, 8, 2.4], [5, 17, 2]]) t.carve(S.rough(S.ell([x, -.4, z], [r, 1.5, r * .8]), .4, 1.4, x + 30), M.trin, { b: [x - 4, 0, z - 4, x + 4, 2, z + 4], keep: true });
  rubble(t, [[-13, -5, 1.8], [12, 12, 1.4]], M.sand);
  t.chest(-5, 0, -9, 'south', this.loot).chest(5, 0, -9, 'south', this.loot).altar(n, top);
}
// ================================================================== Ylem : l'horizon brise. Le portail au bout d'un escalier noir, le disque d'accretion qui l'encercle, les huit steles.
function ylem(t, n) {
  const ZG = -13, YG = 5, dark = blend([M.pbb, M.pb, M.pbb, M.bs], { sc: 3, s: 4 }), void_ = blend([one('minecraft:obsidian'), one('minecraft:black_concrete'), one('minecraft:obsidian'), one('minecraft:crying_obsidian')], { sc: 2.2, s: 6 }), star = light('pearlescent_froglight'), hot = light('ochre_froglight');
  t.ground(21.5, dark, blend([M.bs, one('minecraft:obsidian')]), 24);
  // le ciel dans le sol : une spirale a deux bras, des etoiles, l'orbite des steles
  inlay(t, (x, z, r, a) => { const w = ((a + r * 17) % 180 + 180) % 180, arm = Math.min(w, 180 - w) * Math.PI / 180 * r; return r < 4.6 ? null : Math.abs(r - 11) < .55 ? V('crying_obsidian') : r < 20 && arm < .55 + r * .03 ? (h3(x, 1, z) < .14 ? star : one('minecraft:amethyst_block')) : r < 20 && arm < 2 + r * .05 ? V('obsidian') : h3(x, 2, z, 4) < .012 ? star : r > 20 ? M.pb : null; });
  const top = steps(t, [5.4, 4.4, 3.4, 2.4], i => [M.pbb, M.pb, M.pbb, M.pb][i], 8, 22.5);
  // l'escalier et la terrasse
  t.carve(S.uni(S.box([0, 2, ZG], [6.6, 3, 4.4], .3), S.box([0, 4.6, ZG], [7.4, .4, 5.2])), (x, y, z) => y === 4 ? M.pb : dark(x, y, z), { b: [-8, 0, ZG - 6, 8, 4, ZG + 6] }); for (let k = 0; k < 10; k++) t.carve(S.box([0, (k + 1) / 4, -4.2 - k * .5 - 3], [2.5, (k + 1) / 4, 3]), M.pb, { b: [-3, 0, -13, 3, 4, -3] });
  for (const s of [-1, 1]) { t.carve((x, y, z) => Math.max(Math.abs(x - s * 3.4) - .9, y - Math.min(6, (-z - 3.4) * 1.02), z + 3.6, -8.8 - z), M.pbb, { b: [-5, 0, -9, 5, 6, -3] }); t.put(s * 3, 3, -4, V('air')); }
  // le portail : vingt-huit cadres, tournes vers le sud
  for (let x = -3; x <= 3; x++) for (let y = 0; y < 9; y++) t.put(x, YG + y, ZG, Math.abs(x) === 3 || y === 0 || y === 8 ? U('horizon_frame') : V('air'));
  for (const s of [-1, 1]) { t.carve(S.uni(S.cyl([s * 5.4, YG, ZG], 1.6, 1, 1.4, 8, 22.5), S.cyl([s * 5.4, YG, ZG], 1, 10, .8), S.cyl([s * 5.4, YG + 9.4, ZG], 1.1, 1, 1.6, 8, 22.5), S.cyl([s * 5.4, YG + 10.4, ZG], 1.2, 4.4, .1, 8, 22.5)), (x, y) => y === YG + 9 ? M.gbs : M.pbb, { b: [s * 5.4 - 3, YG, ZG - 3, s * 5.4 + 3, YG + 16, ZG + 3], keep: true }); }
  // le disque d'accretion, dresse autour du portail, penche ; le devant est rompu, ses morceaux flottent
  const O = [0, YG + 5, ZG], tilt = f => S.rot(S.rot(f, 'x', 62, O), 'z', -16, O), un = (x, y, z) => { let [a, b, c] = [x, y - O[1], z - O[2]], k = 16 * Math.PI / 180; [a, b] = [a * Math.cos(k) - b * Math.sin(k), a * Math.sin(k) + b * Math.cos(k)]; k = -62 * Math.PI / 180; [b, c] = [b * Math.cos(k) - c * Math.sin(k), b * Math.sin(k) + c * Math.cos(k)]; return [a, b, c]; };
  const disc = (x, y, z) => { const [a, b, c] = un(x, y, z), r = R(a, c), g = (Math.atan2(c, a) * 180 / Math.PI + 360) % 360, e = (n3(a / 3, 1, c / 3, 7) - .5) * 16; const miss = near(g, 78) < 24 + e || near(g, 205) < 9 + e; return miss ? 1 : Math.max(Math.abs(r - 14.6) - 2.7 + Math.abs(b) * .5, Math.abs(b) - .8); };
  t.carve(disc, (x, y, z) => { const [a, , c] = un(x, y + .5, z), r = R(a, c) + (n3(a / 2, 2, c / 2, 5) - .5) * 1.1; return r < 12.9 ? hot : r < 13.8 ? light('shroomlight') : r < 14.8 ? one('minecraft:magma_block') : r < 16 ? one('minecraft:crying_obsidian') : one('minecraft:obsidian'); }, { b: [-22, 0, -22, 22, 44, 12], keep: true, full: true });
  // eclats en suspens
  for (const [x, y, z, r, k] of [[-13, 25, -2, 2.6, 1.6], [12, 29, -8, 3, 1.8], [-6, 32, -14, 2, 1.7], [15.5, 19, 5, 2, 1.6], [-17, 15, 8, 2.2, 1.7], [5, 36, -17, 1.6, 1.6], [-9.5, 20, 9, 1.4, 1.6]]) { t.carve(S.rough(S.ell([x, y, z], [r, r * k, r * .9]), .7, 1.5, x + 40), void_, { b: [x - 5, y - 7, z - 5, x + 5, y + 7, z + 5], keep: true, full: true }); t.carve(S.ell([x, y + r * .5, z], [r + .4, .8, r + .3]), dark, { b: [x - 5, y - 2, z - 5, x + 5, y + 4, z + 5] }); }
  // huit steles, une par boss ; la huitieme est la sienne, eteinte
  const ST = [[M.pbb, 'magma_block', M.gbs], [M.cu2, 'sea_lantern', M.cu], [M.steel, 'shroomlight', M.sand], [M.sb, 'verdant_froglight', M.cu3], [M.pbb, 'pearlescent_froglight', M.pbb], [M.lead, 'sea_lantern', M.pand], [M.sand, 'ochre_froglight', M.sq], [one('minecraft:obsidian'), 'crying_obsidian', one('minecraft:obsidian')]];
  ST.forEach(([m, l, cap], i) => { const [x, z] = pol(i < 4 ? 150 + i * 24 : 222 + i * 24, 12).map(Math.round), h = [6, 6, 6, 6, 6, 6, 6, 8][i], b = [x - 3, -1, z - 3, x + 3, h + 4, z + 3]; t.carve(S.uni(S.box([x, .5, z], [1.5, .5, 1.5]), S.cyl([x, 1, z], 1.45, h - 1, 1.05, 4, 45)), (a, y, c) => y === 0 ? M.pb : m, { b }); for (let y = 2; y < h - 1; y++) for (const [u, v] of [[1, 0], [-1, 0], [0, 1], [0, -1]]) if (y > 1 && (y + (u ? 0 : 1)) % 2) if (R(x + u, z + v) < 12) t.put(x + u, y, z + v, V(l)); t.carve(S.cyl([x, h, z], 1.5, 2.2, .1, 4, 45), cap, { b }); t.put(x, h, z, V(l)); });
  for (const s of [-1, 1]) for (const z of [13, 17.5]) { t.carve(S.uni(S.cyl([s * 4, 0, z], 1.1, .5, 1.1, 4, 45), S.cap([s * 4, 0, z], [s * 4, 2.4, z], .5)), M.pbb, { b: [s * 4 - 2, 0, z - 2, s * 4 + 2, 3, z + 2] }); t.put(s * 4, 3, z, V('end_rod[facing=up]')); }
  rubble(t, [[15, 10, 1.8], [-15, -5, 2], [17, -6, 1.6]], blend([M.pbb, M.bs], { sc: 1.6 }));
  t.chest(-9, 0, -14, 'south', this.loot).chest(9, 0, -14, 'south', this.loot).altar(n, top);
}
module.exports = { donar, vaelkor, bakel, orlogar, vesper, rufus, uriel, ylem };
