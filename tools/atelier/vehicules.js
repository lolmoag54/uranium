// Vehicules (2026-12-27, demande de Paul) : modeles, textures, icones, objets et recettes. Reglages et conduite : UraniumVehicles.java. Silhouettes generiques, aucune marque.
// node tools/atelier/vehicules.js [planche.png]   (MCreator FERME, apres reliques.js, puis tabs.js)
// Modele : comme mob.js (y vers le bas, sol a 24, avant = -z, 16 unites = 1 bloc). Tout pend a la piece « hull » ; le jeu anime wheelN, steerN (roues avant), propN, turret > gun, rudder.
const { box, part, settle, unwrap, modelJava, M } = require('./mob.js'), { F, Icon, ramp } = require('./objets.js'), { Img, sheet, hex, mul, h2, vn } = require('./art.js'), { craft } = require('./blocks.js'), { render, mobQuads } = require('./view.js'), mc = require('./mc.js'), { A, J } = mc;
const P = '~/vehicules', el = (e, r) => ['CUSTOM:' + e, 'uranium:' + r], BOARD = [], ICONS = [];
const mir = (s, x, y, z, w, h, d, m, o) => box(s > 0 ? x : -x - w, y, z, w, h, d, m, o), two = (...q) => [mir(1, ...q), mir(-1, ...q)], both = f => [f(1, 'l'), f(-1, 'r')].flat();

// ------------------------------------------------------------------ matieres
const sand = M.paint('#9a8a62', .3), ash = M.paint('#5f6468', .34), olive = M.paint('#5a6240', .28), lead = M.paint('#69707a', .22), navy = M.paint('#3f5a6e', .3), rusty = M.paint('#8a4a30', .5), cream = M.paint('#b9b29a', .3), slate = M.paint('#454c55', .24);
const tire = (x, y, w, h, s) => [...mul(hex('#1d1e20'), (x + y) % 3 === 0 ? 1.5 : .85 + .3 * h2(x, y, s)), 0], pane = (x, y, w, h) => { if (!x || !y || x === w - 1 || y === h - 1) return [...hex('#23282d'), 0]; const k = (x + y) % 11 < 2; return [...(k ? hex('#a8d0dc') : mul(hex('#3f6a78'), 1.1 - .4 * y / h)), 0]; };
const canvas = M.cloth('#7a7050'), leather = M.cloth('#4a3426'), lamp = M.glow('#ffe9a8'), stop = M.glow('#ff3b24'), track = (x, y, w, h, s) => [...mul(hex('#2b2d30'), x % 5 === 0 ? .5 : 1.1 + .3 * h2(x, y, s)), 0], trefoil = M.hazard;
/** Roue : quatre paves croises font un octogone. r : rayon, w : largeur. */
const wheel = (name, x, y, z, w, r, m = tire) => { const k = Math.round(r * .55), b = (o = []) => [box(-w / 2 | 0, -r, -k, w, 2 * r, 2 * k, m), box(-w / 2 | 0, -k, -r, w, 2 * k, 2 * r, m), ...o]; const t = Math.round(r * .5); return [part(name, 'hull', [x, y, z], b([box((-w / 2 | 0) - 1, -t, -t, w + 2, 2 * t, 2 * t, M.steel)])), part(name + 'b', name, [0, 0, 0], b(), [45, 0, 0])]; };
const hull = boxes => part('hull', null, [0, 24, 0], boxes);
const prop = (n, x, y, z, r) => [part('prop' + n, 'hull', [x, y, z], [box(-2, -2, -2, 4, 4, 3, M.steel), box(-1, -r, -1, 2, 2 * r, 1, slate), box(-r, -1, -1, 2 * r, 2, 1, slate)])];

const PLUS = require('./vehicules_plus.js')({ box, part, M, two, both, wheel, hull, prop, hex, mats: { sand, ash, olive, lead, navy, rusty, cream, slate, tire, pane, canvas, leather, lamp, stop, track, trefoil } });
/** Maillons mobiles pour les deux chars de la premiere serie. */
const treads = (x, w, z0, z1, top) => PLUS.tracks(x, w, z0, z1, top).moving;

// ------------------------------------------------------------------ les neuf premiers modeles ; les seize autres sont dans vehicules_plus.js
const CARS = {
  dust_runner: { tip: ['Light all-terrain car. 4 seats, 58 km/h.'], parts: [
    hull([box(-12, -11, -25, 24, 4, 50, M.dark), box(-11, -18, -24, 22, 7, 17, sand), box(-12, -19, -8, 24, 8, 2, sand), box(-9, -17, -25, 18, 5, 1, M.vent), ...two(6, -17, -26, 4, 4, 2, lamp), ...two(11, -18, -6, 2, 7, 28, sand), box(-13, -18, 21, 26, 7, 2, sand), box(-11, -8, -26, 22, 3, 2, M.steel), box(-11, -8, 24, 22, 3, 2, M.steel), ...two(9, -16, 23, 3, 3, 1, stop),
      box(-12, -28, -7, 24, 1, 1, M.dark), box(-11, -27, -7, 22, 8, 1, pane), ...two(11, -28, -7, 1, 10, 1, M.dark), ...two(11, -30, 8, 1, 14, 1, M.dark), box(-12, -31, 8, 24, 1, 1, M.dark), ...[-6, 9].flatMap(z => two(2, -13, z, 8, 2, 8, leather)), ...[1, 16].flatMap(z => two(2, -20, z, 8, 7, 2, leather)), box(-9, -19, -5, 6, 1, 3, M.gun),
      ...two(12, -14, -23, 4, 3, 13, sand), ...two(12, -14, 9, 4, 3, 13, sand), box(-4, -19, 23, 8, 8, 3, tire), box(9, -16, -4, 1, 4, 8, trefoil)]),
    ...wheel('steer0', 13, -6, -17, 5, 6), ...wheel('steer1', -13, -6, -17, 5, 6), ...wheel('wheel0', 13, -6, 15, 5, 6), ...wheel('wheel1', -13, -6, 15, 5, 6)] },
  ash_hauler: { tip: ['Six-wheel truck. 4 seats, 54 slots of cargo.', 'Sneak + right click: open the cargo.'], parts: [
    hull([box(-13, -14, -42, 26, 4, 84, M.dark), box(-15, -30, -30, 30, 16, 18, ash), box(-15, -40, -28, 30, 10, 14, ash), box(-14, -39, -29, 28, 8, 1, pane), ...two(15, -39, -27, 1, 8, 10, pane), box(-11, -26, -42, 22, 12, 12, ash), box(-9, -25, -43, 18, 9, 1, M.vent), ...two(9, -23, -44, 4, 4, 2, lamp), box(-14, -13, -45, 28, 4, 3, M.steel), box(-16, -41, -28, 32, 1, 14, M.dark),
      box(-16, -17, -10, 32, 3, 52, M.panel), ...two(14, -26, -10, 2, 9, 52, ash), box(-16, -26, 40, 32, 9, 2, ash), box(-15, -42, 6, 30, 2, 35, canvas), ...two(14, -40, 6, 1, 14, 35, canvas), ...two(11, -14, 41, 3, 3, 1, stop), ...two(15, -44, -14, 2, 30, 2, M.rust), box(-13, -20, -9, 26, 3, 9, leather), ...two(16, -14, -8, 3, 6, 12, M.steel), box(-6, -36, 41, 12, 8, 1, trefoil)]),
    ...wheel('steer0', 15, -8, -33, 6, 8), ...wheel('steer1', -15, -8, -33, 6, 8), ...wheel('wheel0', 15, -8, 14, 6, 8), ...wheel('wheel1', -15, -8, 14, 6, 8), ...wheel('wheel2', 15, -8, 32, 6, 8), ...wheel('wheel3', -15, -8, 32, 6, 8)] },
  lead_badger: { tip: ['Armored car with a machine gun: Jump fires 7.62 rounds.', '3 seats.'], parts: [
    hull([box(-13, -12, -30, 26, 5, 60, M.dark), box(-15, -24, -20, 30, 12, 44, lead), box(-12, -28, -14, 24, 4, 34, lead), box(-13, -21, -30, 26, 9, 10, lead), box(-9, -24, -26, 18, 3, 6, lead), box(-7, -27, -15, 14, 3, 1, pane), ...two(15, -21, -12, 1, 4, 8, pane), ...two(8, -18, -31, 4, 4, 1, lamp), box(-13, -10, -32, 26, 4, 3, M.steel), ...two(15, -20, 0, 2, 7, 16, M.steel), ...two(9, -18, 24, 4, 3, 1, stop), box(-8, -22, 24, 16, 8, 1, M.vent), box(-14, -14, -8, 28, 2, 4, trefoil)]),
    part('turret', 'hull', [0, -28, 0], [box(-8, -6, -8, 16, 6, 16, lead), box(-5, -8, -4, 10, 2, 9, M.steel), box(-9, -4, -5, 1, 3, 8, M.rust), box(8, -4, -5, 1, 3, 8, M.rust)]), part('gun', 'turret', [0, -3, -8], [box(-2, -2, -5, 4, 4, 5, M.gun), box(-1, -1, -20, 2, 2, 15, M.gun), box(2, -1, -4, 3, 4, 5, M.brass)]),
    ...wheel('steer0', 15, -8, -21, 6, 8), ...wheel('steer1', -15, -8, -21, 6, 8), ...wheel('wheel0', 15, -8, 17, 6, 8), ...wheel('wheel1', -15, -8, 17, 6, 8)] },
  isotope_tank: { tip: ['Light tank. Jump fires a tank shell where you look.', '2 seats. Shrugs off small hits.'], parts: [
    hull([...two(13, -15, -32, 9, 3, 64, track), ...two(13, -3, -30, 9, 3, 60, track), ...two(13, -12, -34, 9, 9, 3, track), ...two(13, -12, 31, 9, 9, 3, track), box(-13, -13, -31, 26, 8, 62, M.dark), box(-20, -21, -26, 40, 6, 54, olive), box(-16, -18, -33, 32, 6, 8, olive), ...two(11, -20, -34, 4, 4, 2, lamp), box(-14, -22, 10, 28, 1, 16, M.grate), ...two(20, -20, -10, 2, 5, 30, M.steel), ...two(6, -19, 28, 5, 4, 5, M.rust), box(-14, -16, -34, 6, 2, 2, stop), box(-20, -22, 4, 6, 1, 6, trefoil)]),
    part('turret', 'hull', [0, -21, -1], [box(-12, -10, -12, 24, 10, 26, olive), box(-9, -12, -8, 18, 2, 18, olive), box(-8, -8, 14, 16, 7, 5, M.steel), box(2, -15, -1, 8, 3, 8, M.dark), box(-8, -14, 0, 6, 2, 6, M.steel), box(-10, -7, -13, 5, 4, 1, M.glow('#7be83a')), PLUS.rod(11, -10, 8, 22)]), ...treads(13, 9, -34, 34, 15), part('gun', 'turret', [0, -5, -12], [box(-4, -3, -5, 8, 6, 5, M.steel), box(-2, -2, -31, 4, 4, 26, slate), box(-3, -3, -36, 6, 6, 5, M.gun)]),
    ...both((s, n) => [0, 1, 2, 3, 4].map(i => wheel(`wheel${i + (s > 0 ? 0 : 5)}`, 17 * s, -8, -24 + i * 12, 7, 5, M.steel))).flat()] },
  breaker_tank: { tip: ['Medium tank: slow, thick, and its shells hurt.', '3 seats. Jump fires.'], parts: [
    hull([...two(16, -19, -40, 12, 3, 80, track), ...two(16, -3, -37, 12, 3, 74, track), ...two(16, -16, -42, 12, 13, 3, track), ...two(16, -16, 39, 12, 13, 3, track), box(-16, -16, -39, 32, 10, 78, M.dark), box(-26, -26, -33, 52, 7, 68, slate), box(-20, -22, -42, 40, 7, 10, slate), ...two(15, -25, -43, 5, 5, 2, lamp), box(-18, -27, 14, 36, 1, 20, M.grate), ...two(26, -25, -30, 2, 12, 30, slate), ...two(26, -25, 2, 2, 12, 30, slate), ...two(8, -24, 35, 6, 6, 6, M.rust), box(-24, -27, 6, 8, 1, 6, trefoil), ...two(10, -20, 39, 5, 3, 1, stop)]),
    part('turret', 'hull', [0, -26, -2], [box(-16, -13, -14, 32, 13, 32, slate), box(-12, -15, -10, 24, 2, 24, slate), box(-13, -11, 18, 26, 9, 7, M.steel), box(3, -19, -1, 10, 4, 10, M.dark), box(-11, -17, 0, 8, 2, 8, M.steel), ...two(16, -10, -10, 2, 8, 20, M.lead), box(-12, -9, -15, 6, 5, 1, M.glow('#ff6a4d')), PLUS.rod(15, -13, 12, 28), PLUS.rod(-15, -13, 14, 20)]), ...treads(16, 12, -42, 42, 19), part('gun', 'turret', [0, -6, -14], [box(-6, -4, -6, 12, 8, 6, M.steel), box(-3, -3, -42, 6, 6, 36, M.gun), box(-4, -4, -28, 8, 8, 6, slate), box(-4, -4, -49, 8, 8, 7, M.dark)]),
    ...both((s, n) => [0, 1, 2, 3, 4, 5].map(i => wheel(`wheel${i + (s > 0 ? 0 : 6)}`, 21 * s, -10, -30 + i * 12, 9, 6, M.steel))).flat()] },
  coolant_cutter: { tip: ['Fast patrol boat with a machine gun: Jump fires 7.62 rounds.', '4 seats.'], parts: [
    hull([box(-12, -9, -30, 24, 7, 66, M.dark), box(-15, -16, -26, 30, 7, 62, navy), box(-11, -16, -36, 22, 9, 10, navy), box(-7, -16, -43, 14, 7, 7, navy), box(-3, -16, -48, 6, 5, 5, navy), box(-14, -17, -26, 28, 1, 60, M.grate), ...two(14, -21, -24, 2, 5, 58, navy), ...two(9, -21, -36, 2, 5, 12, navy), box(-16, -10, -25, 32, 1, 60, trefoil), box(-9, -29, -9, 18, 12, 6, cream), box(-8, -28, -10, 16, 7, 1, pane), box(-10, -35, -8, 20, 1, 24, cream), ...two(9, -34, 13, 1, 17, 1, M.steel), ...two(9, -34, -8, 1, 6, 1, M.steel), ...two(3, -19, 14, 8, 2, 8, leather), box(-5, -19, 26, 10, 2, 7, leather), box(-7, -22, 36, 14, 14, 6, M.dark), ...two(3, -20, 38, 3, 16, 5, M.steel), box(-1, -45, 2, 2, 10, 2, M.steel), box(-2, -47, 1, 4, 2, 4, M.glow('#3cc8ff')), ...two(12, -20, -27, 2, 2, 1, lamp)]),
    part('turret', 'hull', [0, -17, -26], [box(-2, -6, -2, 4, 6, 4, M.steel), box(-6, -11, -4, 12, 5, 2, navy)]), part('gun', 'turret', [0, -8, 0], [box(-2, -2, -6, 4, 4, 10, M.gun), box(-1, -1, -20, 2, 2, 14, M.gun), box(2, -1, -3, 3, 3, 4, M.brass)]), part('rudder', 'hull', [0, -6, 42], [box(-1, -2, 0, 2, 8, 5, M.steel)])] },
  rust_barge: { tip: ['Cargo barge: slow, sturdy. 5 seats, 54 slots of cargo.', 'Sneak + right click: open the cargo.'], parts: [
    hull([box(-22, -9, -50, 44, 7, 104, M.rust), box(-25, -15, -52, 50, 6, 108, rusty), box(-23, -16, -48, 46, 1, 100, M.panel), ...two(23, -20, -52, 2, 5, 108, rusty), box(-25, -20, -54, 50, 5, 2, rusty), box(-25, -20, 56, 50, 5, 2, rusty), box(-20, -12, -56, 40, 5, 4, M.dark), box(-13, -36, 24, 26, 20, 20, cream), box(-12, -34, 23, 24, 8, 1, pane), ...two(13, -34, 26, 1, 8, 12, pane), box(-15, -38, 22, 30, 2, 24, M.dark), box(6, -50, 38, 5, 12, 5, M.rust), box(5, -52, 37, 7, 2, 7, M.dark),
      box(-18, -30, -44, 16, 14, 24, M.paint('#4a6a50', .4)), box(2, -28, -44, 16, 12, 24, M.paint('#8a6a30', .4)), box(-16, -24, -14, 12, 8, 12, M.hazard), box(-24, -13, -40, 48, 2, 8, trefoil), ...two(20, -23, -53, 3, 3, 2, lamp), box(-1, -44, 30, 2, 8, 2, M.steel), box(-2, -46, 29, 4, 2, 4, M.glow('#ff4a2a'))]), part('rudder', 'hull', [0, -6, 58], [box(-1, -4, 0, 2, 12, 8, M.steel)])] },
  ash_kestrel: { tip: ['Two-seat biplane. Look up to climb, down to dive.', 'Needs a runway: about 40 blocks.'], parts: [
    hull([box(-6, -20, -26, 12, 12, 34, cream), box(-5, -19, 8, 10, 9, 20, cream), box(-3, -18, 28, 6, 6, 14, cream), box(-7, -21, -34, 14, 14, 8, M.dark), box(-5, -19, -35, 10, 10, 1, M.vent), ...[-24, 24].map(x => box(x - 24, -9, -20, 48, 1, 15, cream)), box(-48, -34, -22, 48, 1, 15, cream), box(0, -34, -22, 48, 1, 15, cream), ...[34, 14].flatMap(x => [...two(x, -33, -19, 1, 24, 1, M.steel), ...two(x, -33, -9, 1, 24, 1, M.steel)]), ...two(38, -35, -22, 8, 1, 15, trefoil), box(-5, -25, -11, 10, 5, 1, pane), box(-5, -25, 5, 10, 5, 1, pane), ...[-9, 7].map(z => box(-4, -21, z, 8, 1, 9, leather)), box(-16, -18, 34, 32, 1, 9, cream), box(-1, -30, 32, 1, 12, 6, trefoil),
      ...two(6, -8, -19, 1, 5, 2, M.steel), box(-7, -4, -19, 14, 1, 1, M.steel), box(-1, -12, 38, 2, 8, 2, M.steel), ...two(8, -18, -30, 2, 2, 8, M.rust)]),
    part('rudder', 'hull', [0, -19, 38], [box(-1, -13, 0, 1, 14, 7, rusty)]), ...prop(0, 0, -14, -36, 15), ...wheel('wheel0', 8, -4, -18, 3, 4), ...wheel('wheel1', -8, -4, -18, 3, 4)] },
  fallout_mule: { tip: ['Cargo plane. 6 seats, 27 slots of cargo.', 'Needs a long runway. Sneak + right click: open the cargo.'], parts: [
    hull([box(-13, -36, -44, 26, 24, 62, ash), box(-11, -34, 18, 22, 19, 22, ash), box(-7, -33, 40, 14, 12, 18, ash), box(-10, -33, -54, 20, 18, 10, ash), box(-11, -35, -48, 22, 8, 4, pane), ...two(13, -32, -38, 1, 5, 40, pane), box(-13, -20, -40, 26, 2, 60, trefoil), ...[[-72, 36], [-36, 36], [0, 36], [36, 36]].map(([x, w]) => box(x, -39, -22, w, 3, 22, ash)), ...two(24, -38, -34, 11, 10, 22, slate), ...two(26, -36, -35, 7, 7, 1, M.vent), ...two(60, -40, -22, 10, 1, 22, trefoil), box(-30, -31, 46, 60, 2, 12, ash), box(-1, -54, 42, 2, 22, 10, ash), ...two(13, -14, -6, 3, 7, 12, M.dark), box(-2, -13, -48, 4, 7, 3, M.steel), ...two(70, -38, -20, 2, 1, 3, M.glow('#ff4a2a')), box(-3, -56, 46, 6, 2, 4, M.glow('#7dff5a'))]),
    part('rudder', 'hull', [0, -40, 52], [box(-1, -14, 0, 2, 20, 8, rusty)]), ...prop(0, 29, -33, -36, 16), ...prop(1, -29, -33, -36, 16), ...wheel('wheel0', 16, -6, 0, 5, 6), ...wheel('wheel1', -16, -6, 0, 5, 6), ...wheel('wheel2', 0, -4, -46, 4, 4)] },
};
const NAMES = { dust_runner: ['DustRunner', 'Dust Runner'], ash_hauler: ['AshHauler', 'Ash Hauler'], lead_badger: ['LeadBadger', 'Lead Badger'], isotope_tank: ['IsotopeTank', 'Isotope Light Tank'], breaker_tank: ['BreakerTank', 'Breaker Medium Tank'], coolant_cutter: ['CoolantCutter', 'Coolant Cutter'], rust_barge: ['RustBarge', 'Rust Barge'], ash_kestrel: ['AshKestrel', 'Ash Kestrel'], fallout_mule: ['FalloutMule', 'Fallout Mule'], ...PLUS.NAMES };
Object.assign(CARS, PLUS.CARS);
const seen = {};
/**
 * Ce qui boucherait la vue du conducteur ou du tireur assis dedans (cabine, pare-brise peint) part dans des pieces glassN : le jeu les cache a l'occupant en vue interieure, tous les autres les voient.
 * Les places viennent de UraniumVehicles.Spec ; l'oeil d'un joueur assis est 1,02 bloc au-dessus de sa place.
 */
const SPECS = Object.fromEntries([...mc.read(`${J}UraniumVehicles.java`).matchAll(/^ {8}([A-Z_]+)\("[^"]+", Kind\.(.*)$/gm)].map(m => [m[1].toLowerCase(), m[2]]));
function clearView(id, parts) {
  const line = SPECS[id]; if (!line) throw new Error('absent de Spec : ' + id); const seats = [...line.slice(line.indexOf('seats(')).matchAll(/at\(([^)]*)\)/g)].map(m => m[1].split(',').map(Number)), gunner = +(line.match(/x\(Motor\.\w+, \d+, [\d.]+, (\d), at/) || [0, 0])[1];
  const where = { hull: [0, 0, 0] }, extra = []; let n = 0;
  for (const p of parts) if (p.parent) where[p.name] = where[p.parent] && where[p.parent].map((o, i) => o + p.off[i]);
  for (const p of parts.filter(p => p.name === 'hull' || p.name === 'turret' || p.name.startsWith('door'))) {
    const o = where[p.name], hide = p.boxes.filter(b => [...new Set([0, gunner])].some(k => { const [r, h, f] = seats[k], eye = [r * 16, -(h + 1.02) * 16, -f * 16];
      for (let yaw = -48; yaw <= 48; yaw += 6) for (let up = -16; up <= 12; up += 4) { const a = yaw * Math.PI / 180, e = up * Math.PI / 180, d = [Math.sin(a) * Math.cos(e), Math.sin(e), -Math.cos(a) * Math.cos(e)]; let t0 = 0, t1 = 60; for (let i = 0; i < 3; i++) { const lo = (b.p[i] + o[i] - eye[i]) / (d[i] || 1e-9), hi = (b.p[i] + b.s[i] + o[i] - eye[i]) / (d[i] || 1e-9); t0 = Math.max(t0, Math.min(lo, hi)); t1 = Math.min(t1, Math.max(lo, hi)); } if (t0 < t1) return true; } return false; }));
    if (hide.length) { p.boxes = p.boxes.filter(b => !hide.includes(b)); extra.push([p, part('glass' + n++, p.name, [0, 0, 0], hide)]); }
  }
  for (const [p, g] of extra) parts.splice(parts.indexOf(p) + 1, 0, g);
}
for (const [id, v] of Object.entries(CARS)) {
  clearView(id, v.parts); settle(v.parts, .05); const W = 512, { H, im, gl } = unwrap(v.parts, W), s = { name: NAMES[id][0], reg: id };
  im.save(mc.abs(`${A}textures/entities/${id}.png`)); gl.save(mc.abs(`${A}textures/entities/${id}_glow.png`));
  mc.write(`models/mojmap-26.1.x/Model${s.name}.java`, modelJava(s, v.parts, W, H, true)); mc.write(`${J}client/model/Model${s.name}.java`, modelJava(s, v.parts, W, H, false));
  const q = mobQuads(v.parts, im); BOARD.push([id, render(q, { w: 460, h: 340, yaw: 38, pitch: 18 })]); seen[id] = v.parts.reduce((n, p) => n + p.boxes.length, 0);
  { // icone 32x32 : le modele de trois quarts, reduit, contour sombre
    const K = 6, N = 32, big = render(q, { w: N * K, h: N * K, yaw: 45, pitch: 24, bg: null, pad: K }), o = new Img(N, N); for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) { let n = 0, t = [0, 0, 0]; for (let j = 0; j < K; j++) for (let i = 0; i < K; i++) { const p = big.get(x * K + i, y * K + j); if (p[3]) { n++; t = t.map((c, k) => c + p[k]); } } if (n >= K * K * .4) o.set(x, y, mul(t, 1.2 / n)); }
    const full = new Img(N, N, o.d.slice()); for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) if (!full.get(x, y)[3] && [[1, 0], [-1, 0], [0, 1], [0, -1]].some(([a, b]) => x + a >= 0 && x + a < N && y + b >= 0 && y + b < N && full.get(x + a, y + b)[3])) o.set(x, y, hex('#14161a'));
    o.save(mc.abs(`${A}textures/item/${id}.png`)); ICONS.push([id, o]); }
  mc.item(s.name, NAMES[id][1], { reg: id, tab: 'Uraniumcreativetab', p: P, stack: 1, rarity: 'RARE', tip: [...v.tip, `Fuel: ${['cherenkov_heavy', 'thorn_drifter'].includes(id) ? 'fuel rod' : 'jerrycan or naphtha'}. Repair: steel plate. Put away: sneak + steel hammer.`] });
}
// Liste des modeles pour le code : un fichier genere, pour que UraniumVehicles n'ait pas a connaitre neuf classes.
mc.write(`${J}UraniumVehicleModels.java`, `package net.mcreator.uranium;

${Object.values(NAMES).map(([n]) => `import net.mcreator.uranium.client.model.Model${n};`).join('\n')}

import net.minecraft.client.model.geom.ModelLayerLocation;

import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Genere par tools/atelier/vehicules.js : ne pas modifier a la main. Client seulement. */
final class UraniumVehicleModels {
    static ModelLayerLocation layer(String id) {
        return switch (id) {
${Object.entries(NAMES).map(([id, [n]]) => `            case "${id}" -> Model${n}.LAYER_LOCATION;`).join('\n')}
            default -> throw new IllegalArgumentException(id);
        };
    }

    static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) {
${Object.values(NAMES).map(([n]) => `        e.registerLayerDefinition(Model${n}.LAYER_LOCATION, Model${n}::createBodyLayer);`).join('\n')}
    }

    private UraniumVehicleModels() {}
}
`);

// ------------------------------------------------------------------ pieces et munitions
const icon = (n, k) => { const im = k.done(); im.save(mc.abs(`${A}textures/item/${n}.png`)); ICONS.push([n, im]); }, steel = ramp('#8b949d'), dark = ramp('#3c424b');
{ const k = new Icon(31); k.rect(2, 6, 12, 7, dark, (x, y) => 4 - (y - 6) * .4).rect(3, 3, 3, 4, steel, 3.4).rect(7, 3, 3, 4, steel, 3).rect(11, 3, 2, 4, steel, 2.4).rect(1, 8, 2, 3, ramp('#a8623a'), 3).rect(13, 8, 2, 4, ramp('#8a4a26'), 3); icon('combustion_engine', k.glow('#ff8a2a', [5, 10], [6, 10], [9, 10]).dots(dark[5], [3, 7], [12, 7])); }
{ const k = new Icon(32), r = ramp('#2a2b2e'); k.fill((x, y) => Math.hypot(x - 8, y - 8) < 6.8, r, (x, y) => 4.4 - Math.hypot(x - 5, y - 5) * .3, .3).fill((x, y) => Math.hypot(x - 8, y - 8) < 3.4, steel, (x, y) => 4.4 - (x + y - 12) * .3, .1); icon('vehicle_wheel', k.dots(dark[1], [7, 7], [8, 8], [7, 8], [8, 7])); }
{ const k = new Icon(33), r = ramp('#a8382a'); k.poly([[3, 5], [10, 5], [13, 7.6], [13, 15], [3, 15]], r, (x, y) => 4 - (x - 4) * .2, .14).rect(4, 2, 5, 2, r, 3).rect(4, 3, 1, 3, r, 3).rect(8, 3, 1, 3, r, 2).rect(11, 4, 3, 3, dark, 3).line(4, 8, 11, 13, r[1]).line(11, 8, 4, 13, r[1]); icon('jerrycan', k); }
{ const k = new Icon(34); k.poly([[10, 1.4], [14.6, 1.4], [14.6, 6], [12.4, 8.2], [7.8, 3.6]], ramp('#55704a'), (x, y) => 4.4 - (x + y - 10) * .2, .1).poly([[7.8, 3.6], [12.4, 8.2], [5.6, 15], [1, 10.4]], ramp('#b08a3e'), (x, y) => 4.6 - (x + y - 10) * .28, .1); icon('tank_shell', k.line(7, 5, 11, 9, dark[3]).glow('#7be83a', [12, 3], [13, 4])); }
mc.item('CombustionEngine', 'Combustion Engine', { p: P, tip: ['Heart of every vehicle.'] }); mc.item('VehicleWheel', 'Vehicle Wheel', { p: P, tip: ['Vulcanised heavy residue on a steel gear.'] });
mc.item('Jerrycan', 'Jerrycan', { p: P, stack: 16, tip: ['Right click a vehicle: a third of a tank.'] }); mc.item('TankShell', 'Tank Shell', { p: P, stack: 16, tip: ['Depleted uranium. Explodes, but never breaks blocks.'] });
const K = { g: el('SteelGear', 'steel_gear'), h: el('HydraulicPiston', 'hydraulic_piston'), S: el('Steel', 'steel'), M: el('ElectricMotor', 'electric_motor'), r: el('Heavyresidue', 'heavyresidue'), n: el('Naphtha', 'naphtha'), o: el('OrdnanceSteel', 'ordnance_steel'), G: ['Items.GUNPOWDER', 'minecraft:gunpowder'], U: el('Depleteduranium', 'depleteduranium'), P: el('SteelPlate', 'steel_plate'), v: ['Blocks.GLASS', 'minecraft:glass'], E: el('CombustionEngine', 'combustion_engine'), W: el('VehicleWheel', 'vehicle_wheel'), C: ['Blocks.CHEST', 'minecraft:chest'], L: el('LeadPlate', 'lead_plate'), R: el('Receiver', 'receiver'), B: el('RifledBarrel', 'rifled_barrel'), k: el('KnightPlate', 'knight_plate'), X: el('EternalEscapement', 'eternal_escapement'), T: el('ThunderCoil', 'thunder_coil'), I: el('IsotopeTank', 'isotope_tank'), u: el('Plutoniumingot', 'plutoniumingot'), s: el('Plasticsheet', 'plasticsheet'), q: el('Radiumingot', 'radiumingot'), J: el('Jerrycan', 'jerrycan'), O: el('PrecisionOptics', 'precision_optics'), c: el('CircuitBoard', 'circuit_board'), p: el('Poloniumingot', 'poloniumingot'), D: el('BreakerTank', 'breaker_tank'), F: el('Plutoniumcomponent', 'plutoniumcomponent'), H: el('FalloutMule', 'fallout_mule') };
const X = (name, rows, n = 1) => craft(name + 'Recipe', mc.snake(name) + '_recipe', rows, Object.fromEntries([...new Set(rows.join(''))].filter(x => x !== ' ').map(x => [x, K[x]])), el(name, mc.snake(name)), n, P);
X('CombustionEngine', ['ghg', 'SMS', 'ghg']); X('VehicleWheel', [' r ', 'rgr', ' r '], 2); X('Jerrycan', [' S ', 'SnS', 'SnS'], 2); X('TankShell', [' U ', 'oGo', 'oGo'], 4);
X('DustRunner', ['PvP', 'WEW', 'WPW']); X('AshHauler', ['PvC', 'WEW', 'WWW']); X('LeadBadger', ['LRL', 'kEk', 'WWW']); X('CoolantCutter', ['RvP', 'PEP', 'LPL']); X('RustBarge', ['PCP', 'PEP', 'LSL']);
X('IsotopeTank', ['oBo', 'kXk', 'gEg']); X('BreakerTank', ['kBk', 'TIT', 'uEu']); X('AshKestrel', ['sXs', 'PEP', 'WsW']); X('FalloutMule', ['sXs', 'ECE', 'qWq']);
for (const [n, rows] of Object.entries(PLUS.CRAFT)) X(n, rows);
for (const [id, [name, ...tip]] of Object.entries(PLUS.FR)) { const en = k => mc.R.language_map.en_us[k]; mc.lang(`item.uranium.${id}`, en(`item.uranium.${id}`), name); mc.lang(`entity.uranium.${id}`, PLUS.NAMES[id][1], name); tip.forEach((s, i) => mc.lang(`item.uranium.${id}.description_${i}`, en(`item.uranium.${id}.description_${i}`), s)); }
{ // noeuds de l'arbre et recettes indexees : remplaces a chaque passage, a la suite du char moyen
  const f = `${J}UraniumTechTree.java`, t = mc.read(f), nl = t.includes('\r\n') ? '\r\n' : '\n', ls = t.split(nl).filter(l => !/bonus\("ve_fa_/.test(l)), i = ls.findIndex(l => l.includes('bonus("ve_breaker"')); if (i < 0) throw new Error('noeud ve_breaker');
  ls.splice(i + 1, 0, ...Object.entries(PLUS.NODES).map(([id, [sys, c, r, from, text]]) => `            bonus("ve_fa_${id}", "${id}", "${PLUS.NAMES[id][1]}", "${text}", ${c}, ${r}, EQUIPEMENT, SYS_${sys}, ${from.map(x => `"${x}"`).join(', ')});`));
  const k = ls.findIndex(l => l.includes('RECIPE_FILES = {')), all = ls.join('\n'), add = Object.keys(PLUS.NODES).map(id => `"${id}_recipe"`).filter(x => !all.includes(x)); if (add.length) ls.splice(k + 1, 0, '                ' + add.join(', ') + ',');
  mc.write(f, ls.join(nl)); }
for (const n of ['UraniumVehicles', 'UraniumVehicleModels']) mc.element(n, 'code', { reg: mc.snake(n), locked: true, path: P, files: [`${J}${n}.java`] });
mc.save(); console.log(seen);
if (process.argv[2]) { sheet(BOARD, process.argv[2], { cols: 5, cell: 400 }); sheet(ICONS, process.argv[2].replace('.png', '_icones.png'), { cols: 7, cell: 136 }); }
