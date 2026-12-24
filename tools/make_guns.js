// Genere blockbench/ak47.bbmodel ou blockbench/shotgun.bbmodel : maillage, texture, squelette et animations.
// node tools/make_guns.js ak47|shotgun      ATTENTION : remplace le fichier, donc aussi les retouches faites dans Blockbench.
const path = require('path'), L = require('./gun_mesh_lib.js'), { mesh, lathe, slab, zloft, rr, loft, cap, noise, build } = L;
const id = process.argv[2], S = 2048, D = 24;
const box = (m, z0, z1, y0, y1, hx, b, cx) => slab(m, [[z0, y0], [z1, y0], [z1, y1], [z0, y1]], hx, b, cx);
const rivet = (m, y, z, x, r = .3) => { for (const s of [1, -1]) { const q = [[0, r], [.08, r], [.16, r * .6], [.16, 0]]; lathe(m, [s * x, y, z], 'x', s > 0 ? q : q.map(([t, a]) => [-t, a]).reverse(), 10); } };
const guard = (z0, z1, top, bottom, t = .3) => [[z0, top], [z0 + .2, bottom + .8], [z0 + 1, bottom], [z1 - 1.2, bottom], [z1, bottom + 1.3], [z1, top], [z1 - t, top], [z1 - t, bottom + 1.4], [z1 - 1.35, bottom + t], [z0 + 1.1, bottom + t], [z0 + .2 + t, bottom + .9], [z0 + t, top]];
const GRIP = [[4, -2.1], [4.2, -3.4], [5.3, -7], [6.1, -10.8], [6.6, -11.7], [9.7, -11.4], [10, -10.7], [8.9, -7], [7.9, -4.2], [8.5, -3], [8.8, -2.1]];

// --- Bras : l'os est au creux de la main, +z local va vers le coude. Les blocs peau ne sont que des reperes, jamais exportes.
const arm = (name, hand, elbow, stretch) => { const u = L.norm(elbow), a = Math.asin(-u[1]) * 180 / Math.PI, b = Math.atan2(u[0], u[2]) * 180 / Math.PI; const m = mesh(name, name, 'skin'); m.density = 2; slab(m, [[-3, -2.7], [16.5 * stretch - 3, -2.7], [16.5 * stretch - 3, 2.7], [-3, 2.7]].map(([z, y]) => [z + hand[2], y + hand[1]]), 2.7, .05, hand[0]); return [hand, [a, b, 0]]; };
// Deplacement (repere Blockbench) -> valeurs d'animation (x inverse).
const mv = (t, dx, dy, dz, s) => [t, -dx, dy, dz, s];
const back = (t, ...bones) => Object.fromEntries(bones);

const bones = { frame: [[0, 0, 0]], slide: [[0, 0, 0]] };
let anims;
if (id === 'ak47') {
	const f = mesh('frame', 'receiver', 'steel');
	slab(f, [[-13, -2.4], [-13, 1.9], [12.6, 1.9], [13, 1.5], [13, -2.4]], 1.55, .14);
	slab(f, [[-14.6, 1.4], [-14.6, 3.6], [-13.4, 4.3], [-9, 4.3], [-8, 3.9], [-8, 1.4]], 1.45, .18);
	slab(f, [[-13.7, 4.2], [-13.3, 4.75], [-7.6, 4.7], [-7.1, 4.95], [-6.6, 4.95], [-6.6, 4.3]], .78, .08);
	for (const s of [1, -1]) box(f, -7.1, -6.6, 4.8, 5.45, .27, .04, s * .5);
	slab(f, guard(-3.4, 4.5, -2.2, -6), .55, .1);
	slab(f, [[-4.2, -2.2], [-4.1, -4.2], [-3.7, -4.9], [-3.35, -4.8], [-3.4, -2.2]], .5, .08);
	slab(f, [[-2.6, .5], [-2.4, .95], [6, 1.5], [7.1, 1.3], [7.4, .8], [7.1, .2], [6.2, .1]], .1, .04, 1.62);
	for (const [y, z] of [[-1.6, -11.5], [.9, -11.7], [-1.7, 5.6], [.2, 11.2], [-1.5, 11.4], [-.4, 1.2]]) rivet(f, y, z, 1.53);
	const c = mesh('frame', 'dust_cover', 'steel'), o = (k = 1) => rr(0, 2.65, 1.5 * k, 1.42 * k, .95, 5), sec = [[-8, o(.97)], [-7.8, o()]];
	for (const z of [1.2, 4, 6.8, 9.6]) sec.push([z, o()], [z + .25, o(1.045)], [z + 1.05, o(1.045)], [z + 1.3, o()]);
	zloft(c, [...sec, [12.5, o()], [13.1, o(.9)], [13.3, o(.75)]]);
	const w = mesh('frame', 'handguard', 'wood');
	zloft(w, [[-27.2, rr(0, -.1, 1.6, 1.6, .9, 4)], [-26.6, rr(0, -.2, 1.85, 1.85, 1, 4)], [-24, rr(0, -.3, 2.1, 2.05, 1.05, 4)], [-20, rr(0, -.35, 2.2, 2.15, 1.1, 4)], [-16, rr(0, -.3, 2, 2.05, 1.05, 4)], [-14.4, rr(0, -.2, 1.75, 1.85, .9, 4)]]);
	zloft(w, [[-26.8, rr(0, 3.25, 1.35, 1.3, 1, 4)], [-26.3, rr(0, 3.3, 1.55, 1.45, 1.1, 4)], [-21, rr(0, 3.35, 1.7, 1.55, 1.2, 4)], [-15.6, rr(0, 3.3, 1.55, 1.45, 1.1, 4)], [-15, rr(0, 3.25, 1.4, 1.3, 1, 4)]]);
	const st = mesh('frame', 'stock', 'wood');
	slab(st, [[12.8, -2.1], [12.8, 1.5], [15.5, 1.8], [24, 1.1], [33, .3], [33, -9.9], [25, -6.8], [18.5, -4.2], [15.2, -2.7]], 1.65, .8);
	const bp = mesh('frame', 'butt_plate', 'steel'); slab(bp, [[32.9, .45], [33.5, .2], [33.8, -.6], [33.8, -9.4], [33.5, -10], [32.9, -10]], 1.68, .3);
	const g = mesh('frame', 'grip', 'bakelite'); slab(g, GRIP, 1.45, .6);
	const rail = mesh('frame', 'sight_rail', 'steel'); box(rail, -.4, 8.4, 3.8, 4.35, .75, .08); for (let i = 0; i < 8; i++) box(rail, -.3 + i * 1.1, .4 + i * 1.1, 4.3, 4.8, 1.05, .1);

	const b = mesh('barrel', 'barrel', 'steel');
	lathe(b, [0, 1.6, -54], 'z', [[2.5, 0, 'bore'], [2.5, .4, 'bore'], [.1, .42], [0, .5], [0, .9], [.12, 1.04], [2.6, 1.04], [2.72, .92, 'dark'], [2.95, .8], [6, .78], [21.2, .8], [21.2, .95], [41.5, .95], [41.5, 0]], 20);
	slab(b, [[-48.8, .7], [-48.8, 2.5], [-47.7, 4.2], [-47.4, 4.5], [-46.1, 4.5], [-45.8, 4.2], [-44.7, 2.5], [-44.7, .7]], .95, .2);
	for (const s of [1, -1]) slab(b, [[-47.5, 4.3], [-47.7, 5.4], [-47.3, 6.1], [-46.2, 6.1], [-45.8, 5.4], [-46, 4.3]], .13, .05, s * .78);
	lathe(b, [0, 4.4, -46.75], 'y', [[0, 0], [0, .3], [.2, .3], [.24, .13], [.95, .12], [.95, 0]], 10);
	slab(b, [[-32.6, .8], [-32.6, 2.2], [-31.3, 4.2], [-30.9, 4.4], [-27.9, 4.4], [-27.9, .8]], .98, .2);
	lathe(b, [0, 3.35, -28], 'z', [[0, 0], [0, .98], [14, .98], [14, 0]], 14);
	lathe(b, [0, .25, -53], 'z', [[0, 0], [0, .2], [.1, .3], [1.2, .3], [1.3, .22], [25, .22], [25, 0]], 8);
	zloft(b, [[-28, rr(0, .55, 1.7, 2.15, .9, 4)], [-27.9, rr(0, .55, 1.8, 2.25, .95, 4)], [-27.1, rr(0, .55, 1.8, 2.25, .95, 4)], [-27, rr(0, .55, 1.7, 2.15, .9, 4)]]);

	const s = mesh('slide', 'bolt_carrier', 'bright'); box(s, -7.6, .4, 2.15, 3.2, .35, .08, 1.24);
	lathe(s, [1.5, 2.65, -6], 'x', [[0, 0], [0, .42], [1.1, .36], [1.35, .5], [2.1, .56], [2.3, .42], [2.3, 0]], 14);
	bones.trigger = [[0, -2, .5]]; const t = mesh('trigger', 'trigger', 'steel'); slab(t, [[-.1, -2.1], [-.3, -3.1], [0, -4.1], [-.5, -5], [-.2, -5.2], [.45, -4.3], [.3, -3.2], [.8, -2.1]], .3, .08);

	// Chargeur courbe : chemin en arc, epaisseur constante.
	bones.magazine = [[0, -1.6, -10.4]]; const P = []; { let y = -1.2, z = -7.8; for (let i = 0; i <= 22; i++) { const a = (5 + 37 * i / 22) * Math.PI / 180; P.push([y, z, a]); y -= Math.cos(a); z -= Math.sin(a); } }
	const at = (i, x, d) => [x, P[i][0] + Math.sin(P[i][2]) * -d, P[i][1] + Math.cos(P[i][2]) * d], local = p => { let b = 1e9, r; for (const [y, z, a] of P) { const dy = p[1] - y, dz = p[2] - z, s = -(dy * Math.cos(a) + dz * Math.sin(a)), q = Math.abs(s); if (q < b) { b = q; r = [p[0], P.findIndex(e => e[0] === y) + s, -dy * Math.sin(a) + dz * Math.cos(a)]; } } return r; };
	const mag = mesh('magazine', 'magazine', 'mag', local), ring = (i, hx, hd, k) => [[hx, -hd + k], [hx, hd - k], [hx - k, hd], [-hx + k, hd], [-hx, hd - k], [-hx, -hd + k], [-hx + k, -hd], [hx - k, -hd]].map(([x, d]) => at(i, x, d));
	{ const r = []; for (let i = 0; i <= 20; i++) r.push(ring(i, 1.15, 3.05 - i * .01, .4)); r.push(ring(20, 1.32, 3.2, .45), ring(21, 1.36, 3.25, .45), ring(22, 1.25, 3.1, .45)); loft(mag, r); cap(mag, r[0], true); cap(mag, r[r.length - 1], false); }
	const rd = mesh('magazine', 'magazine_round', 'brass'); lathe(rd, [0, -.65, -7.8], 'z', [[-2.8, 0, 'copper'], [-2.78, .06, 'copper'], [-2.4, .2, 'copper'], [-1.9, .33, 'copper'], [-1.2, .39, 'copper'], [-1.2, .43], [-.65, .44], [-.35, .55], [2.45, .57], [2.5, .47], [2.65, .47], [2.68, .57], [2.8, .57], [2.8, .24, 'copper'], [2.78, 0]], 16);

	bones.arm_right = arm('arm_right', [.3, -7, 7], [.35, -.42, .84], 1.3);
	bones.arm_left = arm('arm_left', [-.9, -2.7, -21], [-.42, -.42, .8], 2);
	// Main gauche : garde-main -> chargeur (devant lui) -> hors ecran -> chargeur neuf -> garde-main.
	const HM = [-.6, -9.3, 9.5], away = [-3, -24, 16];
	const magOut = [[0, 0, 0, 0], [.5, 0, 0, 0], [.62, -16, 0, 0], [.85, -26, 0, 0], [1.15, -26, 0, 0], [1.42, -20, 0, 0], [1.62, 0, 0, 0]], magPos = [mv(0, 0, 0, 0), mv(.5, 0, 0, 0), mv(.62, 0, -1.2, 0), mv(.85, away[0], away[1], 6), mv(1.15, away[0], away[1], 6), mv(1.42, 0, -1.6, 0), mv(1.62, 0, 0, 0)];
	const leftR = [mv(0, 0, 0, 0, 1), mv(.35, HM[0], HM[1], HM[2], 1), mv(.5, HM[0], HM[1], HM[2]), mv(.62, HM[0], HM[1] - 1, HM[2] - 2.6), mv(.85, HM[0] + away[0], HM[1] + away[1], HM[2] + 2), mv(1.15, HM[0] + away[0], HM[1] + away[1], HM[2] + 2), mv(1.42, HM[0], HM[1] - 1.6, HM[2] - 3), mv(1.62, HM[0], HM[1], HM[2]), mv(1.75, HM[0], HM[1], HM[2], 1), mv(2.1, 0, 0, 0, 1)];
	const tilt = end => ({ rotation: [[0, 0, 0, 0, 1], [.3, -9, 4, 16, 1], [1.1, -11, 5, 18, 1], [1.6, -10, 4, 17, 1], [1.66, -13, 4, 17, 1], [1.85, -8, 3, 13, 1], ...end], position: [[0, 0, 0, 0, 1], [.3, 0, 1.5, 0, 1], [1.6, 0, 1.8, 0, 1], [1.66, 0, 2.5, 0, 1], [1.85, 0, 1.2, 0, 1], [end[end.length - 1][0], 0, 0, 0, 1]] });
	const HR = [2.4, 9.3, -12];
	anims = {
		fire: { length: .25, bones: { gun: { rotation: [[0, 0, 0, 0, 1], [.04, -1.6, 0, 0, 1], [.12, -.4, 0, 0, 1], [.25, 0, 0, 0, 1]], position: [[0, 0, 0, 0, 1], [.04, 0, .1, 1.1, 1], [.12, 0, 0, .3, 1], [.25, 0, 0, 0, 1]] }, slide: { position: [[0, 0, 0, 0], [.045, 0, 0, 7.5], [.095, 0, 0, 0]] }, trigger: { rotation: [[0, 14, 0, 0], [.12, 14, 0, 0], [.2, 0, 0, 0]] } } },
		reload: { length: 2.3, bones: { gun: tilt([[2.3, 0, 0, 0, 1]]), magazine: { rotation: magOut, position: magPos }, arm_left: { position: leftR } } },
		// A vide : la main droite va tirer le levier d'armement.
		reload_empty: { length: 3, bones: { gun: tilt([[2.15, -3, 0, -8, 1], [2.45, -4, 0, -10, 1], [2.52, -1, 0, -8, 1], [3, 0, 0, 0, 1]]), magazine: { rotation: magOut, position: magPos }, arm_left: { position: leftR }, arm_right: { position: [mv(0, 0, 0, 0, 1), mv(1.85, 0, 0, 0, 1), mv(2.15, HR[0], HR[1], HR[2], 1), mv(2.25, HR[0], HR[1], HR[2]), mv(2.43, HR[0], HR[1], HR[2] + 8), mv(2.5, HR[0] + 1, HR[1], HR[2] + 9, 1), mv(2.85, 0, 0, 0, 1)] }, slide: { position: [[0, 0, 0, 0], [2.25, 0, 0, 0], [2.43, 0, 0, 8], [2.46, 0, 0, 8], [2.51, 0, 0, 0]] } } },
	};
} else if (id === 'shotgun') {
	const f = mesh('frame', 'receiver', 'steel');
	slab(f, [[-12, -2.2], [-12, 3.3], [-11.5, 3.75], [7.4, 3.75], [9.9, 2.5], [9.9, -2.2]], 1.72, .5);
	slab(f, guard(-2.6, 4.6, -2, -5.8, .35), .6, .12);
	box(f, 4.6, 6.4, 3.6, 4.35, .8, .12); lathe(f, [0, 5.2, 5.2], 'z', [[0, .5], [0, .92], [.6, .92], [.6, .5], [0, .5]], 20);
	for (const [y, z] of [[-1.3, 1], [-1.3, 7.6]]) rivet(f, y, z, 1.7, .36);
	const st = mesh('frame', 'stock', 'polymer');
	slab(st, [[9.4, -2.1], [9.4, 2.3], [12, 1.8], [22, 1.5], [33, 1.1], [33, -9], [25, -6.4], [17.5, -4], [13, -3.2]], 1.75, .75);
	slab(st, GRIP.map(([z, y]) => [z + .4, y]), 1.5, .6);
	const pad = mesh('frame', 'recoil_pad', 'rubber'); for (const [a, b, k] of [[32.9, 33.6, 0], [33.6, 33.9, .25], [33.9, 34.5, 0], [34.5, 34.8, .25], [34.8, 35.6, .05]]) box(pad, a, b, -9.1 + k, 1.2 - k, 1.78 - k, .1);
	// Porte-cartouches a gauche.
	const sd = mesh('frame', 'side_saddle', 'polymer'); box(sd, -10.4, 1.6, -.6, 2.9, .14, .06, -1.82); box(sd, -10.4, 1.6, .4, 1.7, .72, .2, -2.55);
	const sh = mesh('frame', 'side_shells', 'red'); const shell = (m, c, ax, tf) => lathe(m, c, ax, [[0, 0], [0, .35, 'copper'], [.02, .35], [0, .36, 'brass'], [0, 1.02, 'brass'], [.16, 1.02, 'brass'], [.2, .95, 'brass'], [1.3, .95, 'brass'], [1.32, .92], [5.6, .92], [5.85, .78], [5.75, .3], [5.7, 0]], 16, tf);
	for (let i = 0; i < 5; i++) shell(sh, [-2.75, -1.5, -9.2 + i * 2.35], 'y');

	const b = mesh('barrel', 'barrel', 'steel');
	lathe(b, [0, 2.4, -56], 'z', [[3, 0, 'bore'], [3, .88, 'bore'], [.1, .9], [0, .97], [0, 1.06], [.1, 1.14], [44.5, 1.18], [44.5, 0]], 22);
	lathe(b, [0, -.15, -48], 'z', [[0, 0], [0, .7], [.25, 1.15], [.4, 1.3, 'knurl'], [2, 1.3], [2.1, 1.18, 'dark'], [2.3, 1.18], [36.5, 1.18], [36.5, 0]], 20);
	zloft(b, [[-43.6, rr(0, 1.15, 1.35, 2.75, 1.25, 5)], [-43.45, rr(0, 1.15, 1.48, 2.88, 1.35, 5)], [-42.15, rr(0, 1.15, 1.48, 2.88, 1.35, 5)], [-42, rr(0, 1.15, 1.35, 2.75, 1.25, 5)]]);
	slab(b, [[-55, 3.3], [-54.4, 3.9], [-51.2, 3.9], [-50.4, 3.3]], .55, .12); slab(b, [[-54, 3.8], [-52.9, 5.25], [-52.4, 5.25], [-52.2, 3.8]], .16, .04);
	const fb = mesh('barrel', 'front_bead', 'red'); lathe(fb, [0, 5.05, -52.45], 'z', [[0, 0], [0, .15], [.12, .15], [.12, 0]], 10);

	const p = mesh('slide', 'forend', 'polymer'), o = k => rr(0, -.2, 2.1 * k, 1.95 * k, 1.05 * k, 5), sec = [[-33.4, o(.86)], [-33, o(.97)], [-31.8, o(1)]];
	for (let i = 0; i < 8; i++) { const z = -31.4 + i * 1.5; sec.push([z, o(1)], [z + .2, o(.92)], [z + .55, o(.92)], [z + .75, o(1)]); }
	zloft(p, [...sec, [-18.3, o(1)], [-17.5, o(.95)], [-17.2, o(.84)]]);
	const bar = mesh('slide', 'action_bars', 'bright'); for (const s of [1, -1]) box(bar, -17.6, -9, -.35, .35, .1, .04, s * 1.42);
	bones.trigger = [[0, -2, 1.2]]; const t = mesh('trigger', 'trigger', 'steel'); slab(t, [[.5, -2], [.3, -3], [.6, -4], [.1, -4.8], [.4, -5], [1.1, -4.1], [.95, -3.1], [1.5, -2]], .3, .08);
	bones.magazine = [[0, -1, -4]]; const m = mesh('magazine', 'magazine', 'red'); shell(m, [0, -1.05, -1.2], 'z', ([x, y, z]) => [x, y, -2.4 - z]);

	bones.arm_right = arm('arm_right', [.3, -7, 7.4], [.35, -.42, .84], 1.3);
	bones.arm_left = arm('arm_left', [-.8, -2.9, -25], [-.42, -.42, .8], 2);
	// Une cartouche par cycle : la main quitte la pompe, prend une cartouche, la pousse sous la carcasse, revient.
	const HS = [0, -3.4, 21], low = [-6, -17, 7];
	anims = {
		fire: { length: .8, bones: { gun: { rotation: [[0, 0, 0, 0, 1], [.05, -9, 0, 0, 1], [.2, -4, 0, 0, 1], [.34, -1, 0, 0, 1], [.46, -2.5, 0, 3, 1], [.62, 1, 0, 2, 1], [.8, 0, 0, 0, 1]], position: [[0, 0, 0, 0, 1], [.05, 0, .4, 3, 1], [.2, 0, .1, 1.2, 1], [.46, 0, 0, .8, 1], [.62, 0, 0, -.3, 1], [.8, 0, 0, 0, 1]] }, slide: { position: [[0, 0, 0, 0], [.34, 0, 0, 0], [.45, 0, 0, 8], [.5, 0, 0, 8], [.61, 0, 0, 0]] }, arm_left: { position: [[0, 0, 0, 0], [.34, 0, 0, 0], [.45, 0, 0, 8], [.5, 0, 0, 8], [.61, 0, 0, 0]] }, trigger: { rotation: [[0, 14, 0, 0], [.15, 14, 0, 0], [.25, 0, 0, 0]] } } },
		reload: { length: .7, bones: { gun: { rotation: [[0, -5, 3, 13, 1], [.35, -6, 3, 15, 1], [.47, -9, 3, 14, 1], [.7, -5, 3, 13, 1]], position: [[0, 0, 1.2, 0, 1], [.47, 0, 2, 0, 1], [.7, 0, 1.2, 0, 1]] },
			magazine: { position: [mv(0, ...low), mv(.2, ...low), mv(.36, 0, -2.6, 1.5), mv(.47, 0, 0, 0), mv(.7, 0, 0, 0)] }, arm_left: { position: [mv(0, 0, 0, 0, 1), mv(.2, HS[0] + low[0], HS[1] + low[1], HS[2] + low[2], 1), mv(.36, HS[0], HS[1] - 2.6, HS[2] + 1.5), mv(.47, HS[0], HS[1], HS[2]), mv(.7, 0, 0, 0, 1)] } } },
	};
	// reload = cartouche suivante (arme deja inclinee), reload_empty = premiere cartouche (part du repos). Le retour au repos, apres 0,7 s, ne se joue que si rien ne suit.
	const g = anims.reload.bones.gun; anims.reload.length = .95; for (const k of [g.rotation, g.position]) k.push([.95, 0, 0, 0, 1]);
	const start = k => [[0, 0, 0, 0, 1], [.2, ...k[0].slice(1)], ...k.slice(1)];
	anims.reload_empty = { length: .95, bones: { ...anims.reload.bones, gun: { rotation: start(g.rotation), position: start(g.position) } } };
} else throw new Error('usage : node tools/make_guns.js ak47|shotgun');

const paint = (f, p) => { const m = f.mat, q = f.m.local(p), [x, y, z] = p; let c, wear = .5, grit = .13;
	const blot = noise(x * 2.3 + 9, y * 2.3, z * 1.7) - .5; let grain = noise(x * 26, y * 26, z * 5) - .5;
	if (m === 'skin') return [196, 146, 112, 255]; if (m === 'bore') return [12, 12, 14, 255];
	if (m === 'wood') { const w = noise(x * 1.3 + 40, y * 2.2, z * .16) * 5 + noise(x * 9, y * 14, z * .55) * 1.6, r = Math.abs(w % 1 - .5) * 2, pore = noise(x * 30, y * 34, z * 1.6); const k = .78 + .34 * r - (pore > .74 ? .16 : 0); const e = f.wear(p, .5); return [138 * k + 60 * e, 72 * k + 45 * e, 34 * k + 30 * e, 255].map(v => Math.max(0, Math.min(255, Math.round(v * (1 + blot * .16))))).slice(0, 3).concat(255); }
	if (m === 'brass') c = [196, 152, 72], wear = .2; else if (m === 'copper') c = [178, 104, 66], wear = .1; else if (m === 'red') { c = [150, 30, 26]; wear = .15; grit = .06; } else if (m === 'dark') c = [27, 28, 31], wear = .25;
	else if (m === 'bakelite') { c = [92, 44, 26]; wear = .25; grain = noise(x * 5, y * 5, z * 5) - .5; grit = .3; if (Math.abs(x) > .9 && y < -3.6 && y > -10.6) { const d = Math.min(Math.abs(((y + z * .28) % .55 + .55) % .55 - .275), 1); if (d > .19) c = [62, 29, 18]; } }
	else if (m === 'polymer') { c = [44, 45, 48]; wear = .22; grain = noise(x * 17, y * 17, z * 17) - .5; grit = .3; if (id === 'shotgun' && y < -3.8 && y > -10.8 && z < 11 && Math.abs(x) > .8) { const a = ((y * 2.2 + z * 2.2) % 1 + 1) % 1, b = ((y * 2.2 - z * 2.2) % 1 + 1) % 1; if (a < .22 || b < .22) c = [28, 29, 31]; } }
	else if (m === 'rubber') c = [30, 30, 32], wear = .1; else if (m === 'bright') c = [150, 153, 160], wear = .4;
	else if (m === 'knurl') { const a = Math.atan2(y + .15, x) * 14 / Math.PI, t = z * 3; const k = Math.max(Math.abs(((a + t) % 1 + 1) % 1 - .5), Math.abs(((a - t) % 1 + 1) % 1 - .5)); c = k > .38 ? [24, 25, 28] : [66, 68, 74]; }
	else if (m === 'mag') { c = [58, 60, 66]; const d = q[2]; if (Math.abs(x) > 1 && q[1] > 3 && q[1] < 19.4) { for (const g of [-1.9, 0, 1.9]) { const e = Math.abs(d - g); if (e < .22) c = [36, 37, 41]; else if (e < .32) c = [82, 85, 92]; } } }
	else c = [60, 62, 69];
	if (id === 'ak47' && m === 'steel' && f.m.name === 'receiver' && Math.abs(x) > 1.5 && y < 1.8 && y > -2.3) { const d = Math.max(Math.abs(z + 7.8) - 1.7, Math.abs(y + .7) - .75); if (d < 0) c = [44, 46, 51]; else if (d < .1) c = [92, 95, 102]; }
	if (id === 'shotgun' && f.m.name === 'receiver') { const s = Math.max(Math.abs(z + 4.2) - 3.6, Math.abs(y - 2) - .85); if (x > 1.6 && s < 0) c = s > -.14 ? [18, 18, 20] : Math.abs(z + 5.6) < .1 ? [70, 72, 78] : [148, 151, 158]; if (y < -2.1 && Math.abs(x) < 1.1 && z > -9.5 && z < -2.7) c = [20, 20, 22]; }
	let k = 1 + grain * grit + blot * .12; if (['steel', 'mag', 'bright'].includes(m) && noise(x * 40, y * 40, z * 1.2 + 50) > .9 && blot > .12) k += .22;
	const w = f.wear(p, wear); return [...c.map(v => Math.max(0, Math.min(255, Math.round(v * k + 95 * w)))), 255]; };

build({ out: path.join(__dirname, '../blockbench', id + '.bbmodel'), name: id, S, D, paint, root: ['gun', [0, -4, 5]], bones, anims });
