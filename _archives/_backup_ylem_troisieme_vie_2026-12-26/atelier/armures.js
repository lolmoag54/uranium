// Armures portees en 3D : thorium, uranium, combinaison isolee (uranium enrichi), polonium, plutonium, combinaison anti-radiation. Meme procede que radium.js. MCreator FERME.
// node tools/atelier/armures.js [dossier d'apercus] [apercu] [jeu]     « apercu » : dessine les planches sans toucher aux elements ; « jeu » : une seule armure (sinon les textures peintes des autres seraient ecrasees).
// Textures de travail dans textures/entities/<nom>_armor.png, a peindre par Paul (zones : gabarit _uv.png dans le dossier d'apercus). Les anciennes *_layer_1/2.png restent en place.
const mc = require('./mc.js'), { hex, mul, mix, h2, vn, sheet, Img } = require('./art.js'), { box, part, unwrap, modelJava, settle, M } = require('./mob.js'), { render, mobQuads } = require('./view.js'), { A, J } = mc;
const DRY = process.argv[3] === 'apercu', DIR = process.argv[2], ONLY = process.argv[4], { cells } = require('./art.js');

// ------------------------------------------------------------------ matieres communes
const edge = (x, y, w, h) => Math.min(x, y, w - 1 - x, h - 1 - y), wearing = (c, x, y, w, h, s) => { const n = vn(x / 4, y / 5, s); return n > .74 ? mix(c, hex('#1a1c20'), .45) : h2(x, y, s) > .984 ? mix(c, [235, 240, 245], .4) : c; };
/** metal use d'une couleur : arete claire, eraflures */
const metal = (col, k = 1) => (x, y, w, h, s) => [...wearing(mul(hex(col), (.74 + .42 * vn(x / 3, y / 6, s)) * k * (edge(x, y, w, h) === 0 ? 1.18 : 1)), x, y, w, h, s), 0];
/** plaque sombre bordee d'un filet lumineux */
const trim = (base, glow) => (x, y, w, h, s) => w > 5 && h > 5 && edge(x, y, w, h) === 1 && !((x + y) % 7 === 0) ? [...hex(glow), 1] : metal(base)(x, y, w, h, s);
const bands = (a, b, n = 4) => (x, y, w, h, s) => [...wearing(mul(hex((y >> 1) % n < n / 2 ? a : b), .8 + .3 * vn(x / 3, y / 3, s)), x, y, w, h, s), 0];
const hazard = (a = '#d3a017', b = '#17181b') => (x, y, w, h, s) => [...wearing(mul(hex(((x + y) >> 2) % 2 ? a : b), .82 + .3 * vn(x / 4, y / 4, s)), x, y, w, h, s), 0];
const cell = col => (x, y, w, h, s) => { const e = edge(x, y, w, h); return e === 0 ? [...hex('#23272d'), 0] : [...mix(hex(col), [255, 255, 255], Math.max(0, .55 - Math.abs(x - w * .35) / w * 1.5)), 1]; };
const visor = (hi, lo) => (x, y, w, h) => { if (edge(x, y, w, h) === 0) return [...mul(hex(lo), .3), 0]; const g = x + y; return [...(g > 5 && g < 9 ? [255, 255, 255] : mix(hex(hi), hex(lo), y / h)), 1]; };
const lens = (hi, lo) => (x, y, w, h) => { const r = Math.hypot(x + .5 - w / 2, y + .5 - h / 2) / (w / 2); return r > .82 ? [...hex('#20242a'), 0] : [...mix([255, 255, 255], r < .4 ? hex(hi) : hex(lo), Math.min(1, r * 1.7)), 1]; };
const grille = (x, y, w, h, s) => y % 3 === 2 || edge(x, y, w, h) === 0 ? [...hex('#4a525b'), 0] : [...hex('#0c0e11'), 0];
const fabric = (col, seam = 8) => (x, y, w, h, s) => { const n = vn(x / 4, y / 7, s) * .5 + vn(x / 1.6, y / 1.6, s + 3) * .18, f = Math.sin(y * .7 + vn(x / 3, y / 6, s) * 5) * .07; return [...mul(hex(col), .62 + n + f - (x % seam === seam - 1 ? .16 : 0)), 0]; };
const emblem = (rows, on, off) => (x, y, w, h) => { const X = Math.floor((x - (w - rows[0].length) / 2)), Y = Math.floor(y - (h - rows.length) / 2); return edge(x, y, w, h) === 0 ? [...hex('#3a4149'), 0] : rows[Y]?.[X] === '#' ? [...hex(on), 1] : [...hex(off), 0]; };
const ATOM = ['....##....', '..#....#..', '.##.##.##.', '#.######.#', '#.##..##.#', '#.##..##.#', '#.######.#', '.##.##.##.', '..#....#..', '....##....'], BOLT = ['.....##', '....##.', '...##..', '..#####', '....##.', '...##..', '..##...', '.##....'], SKULL = ['.######.', '########', '#..##..#', '#..##..#', '###..###', '.######.', '..#..#..'];

// ------------------------------------------------------------------ ossature commune : pivots du joueur, y vers le bas, avant = -z. X(x, w) : cote exterieur du bras droit = negatif
/** Un membre dessine pour le cote droit (x negatif = exterieur) et retourne pour le gauche. */
const limb = (side, off, f) => { const k = side === 'r' ? -1 : 1, X = (x, w) => k < 0 ? x : -x - w, b = (x, y, z, w, h, d, m, o = {}) => { const q = { ...o }; if (k > 0 && o.faces) { q.faces = { ...o.faces }; [q.faces.west, q.faces.east] = [o.faces.east, o.faces.west]; } return box(X(x, w), y, z, w, h, d, m, q); }; return [off[0] * k, off[1], off[2], f(b, k)]; };
const arms = f => ['r', 'l'].map(s => { const [x, y, z, b] = limb(s, [5, 2, 0], f); return part(s === 'r' ? 'right_arm' : 'left_arm', null, [x, y, z], b); });
const legs = f => ['r', 'l'].map(s => { const [x, y, z, b] = limb(s, [1.9, 12, 0], f); return part(s === 'r' ? 'right_leg' : 'left_leg', null, [x, y, z], b); });
const boots = f => ['r', 'l'].map(s => { const [x, y, z, b] = limb(s, [1.9, 12, 0], f); return part(s === 'r' ? 'right_boot' : 'left_boot', null, [x, y, z], b); });
const helmet = b => part('helmet', null, [0, 0, 0], b), body = b => part('body', null, [0, 0, 0], b), both = (x, y, z, w, h, d, m, o) => [box(x, y, z, w, h, d, m, o), box(-x - w, y, z, w, h, d, m, o)];
const dark = metal('#2a2e35'), black = metal('#17191d'), steel = metal('#7d868f'), mid = metal('#525a64'), leadM = metal('#5b626c');

const SETS = {};
// ================================================================== THORIUM : la cuirasse de l'orage. Isolateurs de verre aux epaules, bobine sur le coeur, casque a ailerons.
{ const B = '#4da3ff', glow = M.glow(B), plate = metal('#6f7f94'), deep = metal('#2c3950'), iso = bands('#b9dcff', '#3f7fc4', 4), cu = metal('#a8623a');
  SETS.thorium = { el: 'ThoriumArmor', reg: 'thorium_armor', title: 'Thorium', parts: [
    helmet([box(-4, -8, -4, 8, 8, 8, plate, { g: .9 }), box(-5, -9.4, -5.2, 10, 2, 11, deep), box(-1, -10.8, -5.6, 2, 3, 12, plate), box(-.5, -11.4, -4.6, 1, 1, 9, glow), // timbre, bourrelet, cimier
      box(-4, -5.6, -5.7, 8, 2, 1, deep, { faces: { north: visor('#d6ecff', B) } }), box(-1, -4, -6, 2, 5, 1, plate), ...both(1.6, -3.4, -5.6, 3, 4, 1, deep), // visiere en T, joues
      ...both(5, -7, -2, 1, 5, 5, plate), ...both(5.8, -10.6, -.6, 1, 7, 3, deep), ...both(5.9, -13.6, .6, 1, 4, 2, plate), ...both(6, -15, 1.1, 1, 2, 1, glow)]), // ailerons
    body([box(-4, 0, -2, 8, 12, 4, deep, { g: .9 }), ...both(.4, .8, -4.2, 4, 5, 2, plate), box(-2.5, 2, -5, 5, 5, 1, dark, { faces: { north: emblem(BOLT, '#eaf5ff', '#13233c') } }), box(-3.4, 7.4, -3.8, 7, 1, 1, plate), box(-3, 9.2, -3.7, 6, 1, 1, plate), box(-4.8, 10.8, -3.2, 10, 2, 6, cu),
      box(-3.4, .8, 2.8, 7, 8, 2, plate), ...both(1, 1.6, 4.6, 2, 6, 2, iso), ...both(1.5, -.6, 5.1, 1, 2, 1, glow), box(-1, 2.4, 4.6, 2, 5, 1, glow), box(-5, -1, -3, 10, 2, 7, cu)]), // bobine dorsale, gorgerin de cuivre
    ...arms(b => [b(-3, -2, -2, 4, 12, 4, deep, { g: .82 }), b(-5.4, -4, -3.4, 6, 3, 7, plate), b(-6.2, -1.6, -3, 5, 3, 6, plate), b(-4.4, -7.6, -1.6, 3, 4, 3, iso), b(-3.9, -9, -1.1, 2, 2, 2, glow), b(-4.4, 4.2, -3, 5, 5, 6, plate), b(-5, 5.6, -1, 1, 2, 2, glow), b(-4.7, 3.4, -3.2, 5, 1, 6, cu)]),
    ...legs(b => [b(-2, 0, -2, 4, 12, 4, deep, { g: .46 }), b(-3.4, .4, -2.6, 2, 6, 5, plate), b(-2.4, .6, -3.4, 4, 4, 1, plate), b(-2.6, 5.2, -3.8, 5, 3, 2, plate), b(-.9, 6, -4.4, 2, 1, 1, glow)]),
    ...boots(b => [b(-2, 8, -2, 4, 4, 4, plate, { g: .92 }), b(-3, 7, -3, 6, 1, 6, cu), b(-2.4, 10.4, -5, 5, 2, 3, plate), b(-.9, 8.6, -3.8, 2, 1, 1, glow), b(-3.9, 7.6, -.6, 1, 3, 3, deep)])] }; }
// ================================================================== URANIUM : le char. Futs en guise d'epaulettes, bandes de danger, barres vertes sur le casque et dans le dos.
{ const G = '#7be83a', glow = M.glow(G), olive = metal('#5e6b45'), moss = metal('#3a442e'), haz = hazard(), rod = cell(G);
  SETS.uranium = { el: 'UraniumArmor', reg: 'uranium_armor', title: 'Uranium', parts: [
    helmet([box(-4, -8, -4, 8, 8, 8, olive, { g: 1 }), box(-5.6, -9, -5.4, 11, 3, 6, moss), box(-4.4, -5.8, -5.9, 9, 3, 1, dark, { faces: { north: visor('#e6ffcf', G) } }), box(-3.4, -2.4, -6.4, 7, 3, 3, moss, { faces: { north: grille } }), // calotte, arcade, fente, muselière
      ...[-3, -.5, 2].map(x => box(x - .2, -11, -3.6 + Math.abs(x + .3) * .5, 1, 2, 8, rod)), box(-4, -9.8, 3, 8, 3, 2, dark), ...both(4.6, -6, -2.4, 2, 5, 5, dark, { faces: { west: grille, east: grille } }), ...both(5, -2.4, -5, 1, 2, 3, haz)]),
    body([box(-4, 0, -2, 8, 12, 4, moss, { g: 1 }), box(-4.4, .6, -4.6, 9, 6, 2, olive), box(-2.5, 1, -5.4, 5, 5, 1, dark, { faces: { north: emblem(ATOM, '#e9ffd2', '#16210f') } }), box(-4.8, 6.8, -4, 10, 2, 2, haz), box(-3.4, 9.2, -3.7, 7, 2, 1, olive),
      box(-4.4, -.4, 2.8, 9, 9, 3, dark), ...[-3.4, -.5, 2.4].map(x => box(x, .4, 5, 1, 7, 2, rod)), box(-4.8, 1.8, 5.4, 10, 1, 1, olive), box(-4.8, 5.6, 5.4, 10, 1, 1, olive), ...both(3.4, -4.6, 3.2, 1, 5, 1, steel), box(-5.4, -1, -3.6, 11, 2, 7, olive)]),
    ...arms(b => [b(-3, -2, -2, 4, 12, 4, moss, { g: .92 }), b(-6.4, -4.4, -4, 6, 6, 8, olive), b(-6.8, -3.4, -4.4, 7, 1, 9, haz), b(-6.8, -.6, -4.4, 7, 1, 9, dark), b(-7.2, -2.4, -1, 1, 2, 2, glow), b(-4.8, 3.6, -3.2, 5, 6, 6, olive), b(-5.4, 4.6, -1.6, 1, 4, 3, rod), b(-5, 8.4, -3.4, 5, 1, 7, haz)]), // fut couche sur l'epaule
    ...legs(b => [b(-2, 0, -2, 4, 12, 4, moss, { g: .5 }), b(-3.8, .6, -2.8, 2, 7, 6, olive), b(-4.2, 2, -1, 1, 3, 2, rod), b(-2.6, 4.4, -4, 5, 4, 2, olive), b(-2.2, 5.6, -4.6, 4, 1, 1, haz)]),
    ...boots(b => [b(-2, 8, -2, 4, 4, 4, dark, { g: 1 }), b(-3.2, 6.8, -3.2, 6, 2, 6, olive), b(-3, 10, -5.2, 6, 2, 8, dark), b(-3.1, 9.4, -5.3, 6, 1, 3, haz), b(-1, 8.8, -3.6, 2, 1, 1, glow)])] }; }
// ================================================================== COMBINAISON ISOLEE : un scaphandre de plomb. Grand col, trois oeilletons, coeur d'uranium enrichi derriere un hublot.
{ const G = '#c8ff4a', glow = M.glow(G), lead = metal('#6a727d'), deep = metal('#343a43'), gold = metal('#b98d33'), tube = cell(G);
  SETS.enriched = { el: 'Enriched_uranium_armorArmor', reg: 'enriched_uranium_armor_armor', title: 'Insulated', parts: [
    helmet([box(-4, -8, -4, 8, 8, 8, lead, { g: 1.1 }), box(-3, -10, -3, 6, 1, 6, deep), box(-1.5, -10.8, -1.5, 3, 1, 3, gold), box(-4.6, -6.6, -6, 9, 5, 1, deep), // cloche
      box(-3.8, -6, -7, 3, 3, 2, dark, { faces: { north: lens('#fbffe0', G) } }), box(.8, -6, -7, 3, 3, 2, dark, { faces: { north: lens('#fbffe0', G) } }), box(-1, -9, -6.6, 2, 2, 2, dark, { faces: { north: lens('#fff2c0', '#ffb02e') } }), box(-2, -2.8, -6.8, 4, 3, 2, gold, { faces: { north: grille } }), // trois optiques, filtre
      ...both(5, -6.4, -1.6, 2, 4, 4, gold), ...both(2.4, -1.6, -6, 2, 2, 5, deep), box(-3, -7, 4.8, 6, 5, 2, deep), ...both(1, -6.4, 6.4, 1, 4, 1, tube)]),
    body([box(-4, 0, -2, 8, 12, 4, deep, { g: 1 }), box(-4.6, .4, -4.8, 9, 8, 2, lead), box(-2.5, 1.6, -5.8, 5, 5, 2, gold, { faces: { north: lens('#fcffe8', G) } }), box(-3.6, 9, -4, 7, 2, 2, deep, { faces: { north: grille } }), // hublot
      box(-6, -2.6, -4.8, 12, 3, 2, lead), box(-6, -3.4, 3, 12, 4, 2, lead), ...both(5, -3, -3.4, 2, 3, 7, lead), box(-6.4, -.4, -5.2, 13, 1, 11, gold), // grand col
      box(-4, .8, 2.8, 8, 9, 3, deep), ...both(.7, .2, 5, 3, 9, 3, tube), ...both(.5, 1.2, 5, 3, 1, 3, gold, { g: .3 }), ...both(.5, 6.6, 5, 3, 1, 3, gold, { g: .3 }), box(-4.8, 10.6, -3.2, 10, 2, 6, gold)]),
    ...arms(b => [b(-3, -2, -2, 4, 12, 4, deep, { g: .95 }), b(-5.8, -3.8, -3.8, 6, 5, 8, lead), b(-6.4, -3, -2, 1, 3, 4, tube), b(-6, .8, -4, 6, 1, 8, gold), b(-4.8, 2.6, -3.4, 5, 3, 7, lead), b(-4.8, 6.2, -3.4, 5, 3, 7, lead), b(-5, 9, -3.2, 5, 1, 6, gold), b(-5.4, 3.6, -.6, 1, 5, 1, glow)]),
    ...legs(b => [b(-2, 0, -2, 4, 12, 4, deep, { g: .52 }), b(-3.8, .6, -3.5, 6, 4, 7, lead), b(-3.6, 4.8, -2.8, 5, 3, 6, lead), b(-2.2, 4.8, -4, 4, 3, 1, gold), b(-1, 5.6, -4.6, 2, 1, 1, glow)]),
    ...boots(b => [b(-2, 8, -2, 4, 4, 4, lead, { g: 1.1 }), b(-3.4, 6.8, -3.4, 7, 1, 7, gold), b(-3.2, 10.2, -5, 6, 2, 8, deep), b(-2.4, 9, -4.4, 4, 2, 2, lead)])] }; }
// ================================================================== POLONIUM : l'assassin. Plaques en lames, couronne d'aiguilles, ailettes de refroidissement dans le dos.
{ const V = '#b58cff', glow = M.glow(V), hull = metal('#3b3450'), night = metal('#1b1826'), silver = metal('#a9a3bd'), line = trim('#2b2540', V);
  SETS.polonium = { el: 'PoloniumArmor', reg: 'polonium_armor', title: 'Polonium', parts: [
    helmet([box(-4, -8, -4, 8, 8, 8, night, { g: .9 }), box(-5, -9.4, -5, 4, 7, 2, hull), box(1, -9.4, -5, 4, 7, 2, hull), box(-.5, -10, -6, 1, 11, 2, silver), ...both(.9, -5.6, -5.8, 4, 1, 1, night, { faces: { north: visor('#ffffff', V) } }), ...both(1.4, -3.4, -5.4, 3, 4, 1, hull), // masque fendu
      ...[[-3.6, 3], [-1.4, 5], [1, 5], [3, 3]].map(([x, L]) => box(x - .2, -9.6 - L, -3.4 + Math.abs(x) * .4, 1, L + 1, 1, silver)), ...[[-1.4, 5], [1, 5]].map(([x, L]) => box(x - .2, -10.8 - L, -3.4 + Math.abs(x) * .4, 1, 1, 1, glow)), // couronne d'aiguilles
      ...both(4.7, -8.4, -1, 1, 8, 5, hull), ...both(5.2, -11.6, 2.6, 1, 6, 2, silver), box(-2.6, -7.4, 4.8, 5, 8, 1, line)]),
    body([box(-4, 0, -2, 8, 12, 4, night, { g: .9 }), ...both(.6, .4, -4, 4, 6, 2, line), box(-.5, 0, -4.8, 1, 9, 1, glow), ...both(1, 6.8, -3.6, 3, 2, 1, hull), ...both(.8, 9.2, -3.5, 3, 2, 1, hull), box(-4.8, 11, -3.1, 10, 1, 6, silver),
      box(-3, .4, 2.8, 6, 9, 2, hull), ...[0, 1, 2].flatMap(i => both(1.2 + i * 1.6, 0 + i * 2.6, 4 - i * .4, 1, 9 - i, 4 - i, i % 2 ? silver : night)), box(-.5, 1, 4.6, 1, 7, 1, glow), ...both(3, -3, -3, 3, 3, 1, silver)]), // ailettes
    ...arms(b => [b(-3, -2, -2, 4, 12, 4, night, { g: .84 }), b(-5.2, -4.6, -3, 5, 3, 6, line), b(-6.4, -6.6, -2.2, 2, 5, 4, hull), b(-7.2, -9.4, -1.4, 1, 5, 2, silver), b(-7.3, -10.4, -.9, 1, 1, 1, glow), b(-5.6, -1.6, -2.4, 3, 2, 5, hull), b(-4.4, 3.6, -2.8, 5, 5, 6, hull), b(-5.6, 1.4, -1, 1, 9, 2, silver), b(-6, 4, -.5, 1, 5, 1, glow)]),
    ...legs(b => [b(-2, 0, -2, 4, 12, 4, night, { g: .46 }), b(-3.2, 0, -2.6, 2, 8, 5, line), b(-1.8, 2, -3.4, 4, 6, 1, hull), b(-.6, 3.6, -4, 1, 5, 1, silver), b(-3.8, 5, -.6, 1, 2, 1, glow)]),
    ...boots(b => [b(-2, 8, -2, 4, 4, 4, night, { g: .9 }), b(-2.6, 6, -3.4, 5, 3, 2, hull), b(-2.2, 10.6, -5.4, 4, 2, 3, silver), b(-.6, 9.4, -6, 1, 2, 3, hull), b(-3.6, 7.4, .6, 1, 4, 3, silver), b(-3.9, 8, 1.4, 1, 1, 1, glow)])] }; }
// ================================================================== PLUTONIUM : la fin du monde. Blindage de charbon fissure, coeur critique sur la poitrine, radiateurs et conduits de chaleur dans le dos.
{ const P = '#ff6a4d', glow = M.glow(P), hull = metal('#4a4442'), coal = metal('#26252a'), ash = metal('#8a827d'), rod = cell(P), pipe = bands('#6e3a2c', '#3a2a28', 4);
  const crack = (x, y, w, h, s) => { const [e] = cells(x / 8, y / 8, s), k = Math.max(0, 1 - e / .13); return k > .1 ? [...mix(hex('#b82f16'), hex('#ffd9a0'), k * k), 1] : [...mul(hex('#2d2b30'), (.7 + .6 * vn(x / 3, y / 3, s)) * (edge(x, y, w, h) === 0 ? 1.25 : 1)), 0]; };
  SETS.plutonium = { el: 'PlutoniumArmor', reg: 'plutonium_armor', title: 'Plutonium', parts: [
    helmet([box(-4, -8, -4, 8, 8, 8, coal, { g: 1 }), box(-5.6, -9.2, -5.8, 11, 3, 5, hull), box(-2, -10.4, -5, 4, 2, 10, crack), box(-4.4, -5.8, -5.9, 9, 2, 1, coal, { faces: { north: visor('#fff1da', P) } }), // calotte, arcade, crete fissuree, fente
      box(-3, -3.2, -6.8, 6, 4, 3, hull, { faces: { north: grille } }), ...both(2.9, -3.6, -6, 2, 4, 3, ash), box(-1, -2.4, -7.3, 2, 2, 1, glow), // muselière et sa braise
      ...both(5, -8, -2.4, 1, 6, 6, hull), ...both(5.8, -11, -1.6, 1, 8, 2, ash), ...both(5.8, -13, 1.2, 1, 10, 2, ash), ...both(6, -14, 1.7, 1, 1, 1, glow), box(-3.4, -7, 4.8, 7, 6, 1, crack)]), // deux ailettes par tempe
    body([box(-4, 0, -2, 8, 12, 4, coal, { g: 1 }), ...both(.2, .4, -4.8, 5, 6, 2, hull), box(-3, .8, -5.6, 6, 6, 2, ash), box(-2, 1.8, -6.3, 4, 4, 2, coal, { faces: { north: lens('#ffe9c4', P) } }), // coeur critique
      box(-4.6, 6.8, -4.2, 9, 2, 2, crack), box(-3.6, 9.2, -3.8, 7, 2, 1, hull), box(-4.8, 10.8, -3.3, 10, 2, 7, ash), box(-6, -2.2, -4.4, 12, 3, 9, hull), box(-5.4, -2.8, -3.6, 11, 1, 7, coal),
      box(-3.6, .6, 2.8, 7, 9, 2, crack), ...[-4.2, -2.2, -.5, 1.2, 3.2].map((x, i) => box(x, -3 + Math.abs(i - 2) * 1.4, 4.4, 1, 13 - Math.abs(i - 2) * 2, 3 + (i % 2 ? 0 : 1), ash)), ...both(4.2, -4, 3, 2, 7, 2, pipe), ...both(4.6, -5.2, 3.4, 1, 2, 1, glow)]), // radiateur dorsal, deux cheminees
    ...arms(b => [b(-3, -2, -2, 4, 12, 4, coal, { g: .92 }), b(-6.6, -5, -4.2, 7, 4, 8, hull), b(-7, -1.8, -4.4, 6, 2, 9, crack), b(-7.2, -4, -1.6, 1, 2, 3, rod), ...[-3.2, -.6, 2].map(z => b(-5.6, -8, z, 4, 4, 1, ash)), // epauliere a ailettes
      b(-5, 3.2, -3.4, 5, 6, 7, hull), b(-5.7, 4.2, -1.6, 1, 4, 3, rod), b(-5.2, 8.6, -3.6, 6, 1, 7, ash), b(-4.4, .8, -3, 4, 2, 6, pipe)]),
    ...legs(b => [b(-2, 0, -2, 4, 12, 4, coal, { g: .5 }), b(-3.9, .2, -3.1, 3, 7, 6, hull), b(-4.3, 1.4, -1.6, 1, 4, 3, crack), b(-1.8, .8, -3.6, 4, 4, 1, crack), b(-2.5, 5, -4.2, 5, 3, 2, ash), b(-1, 5.8, -4.8, 2, 1, 1, glow)]),
    ...boots(b => [b(-2, 8, -2, 4, 4, 4, coal, { g: 1 }), b(-3.3, 6.8, -3.3, 6, 2, 7, hull), b(-3, 10.2, -5.4, 6, 2, 9, ash), b(-2.2, 9, -5, 4, 1, 2, crack), b(-4, 7.6, -.6, 1, 4, 2, ash), b(-1, 8.9, 3, 2, 2, 1, glow)])] }; }
// ================================================================== ANTI-RADIATION : toile jaune, grande vitre, deux cartouches, bouteille d'air. Un vetement, pas une cuirasse.
{ const Y = '#e8b04a', suit = fabric(Y), fold = fabric('#c98f31', 6), rubber = metal('#25282c'), tape = metal('#c9ced4'), tank = bands('#d9dde1', '#c0372b', 12);
  SETS.hazmat = { el: 'HazmatSuit', reg: 'hazmat_suit', title: 'Hazmat', parts: [
    helmet([box(-4, -8, -4, 8, 8, 8, suit, { g: 1.25 }), box(-5, -7, -5.8, 10, 6, 1, rubber, { faces: { north: visor('#e8fbff', '#7fb8c4') } }), box(-3, -10.2, -3, 6, 1, 7, fold), box(-5.6, -1, -4.8, 11, 2, 10, fold), // capuche, vitre
      ...both(1.6, -1.4, -8, 3, 3, 3, rubber, { faces: { north: lens('#9aa2ab', '#3a4149') } }), box(-1.5, -1.8, -7, 3, 3, 2, tape, { faces: { north: grille } }), box(-3, -8, 5, 6, 7, 1, fold)]),
    body([box(-4, 0, -2, 8, 12, 4, suit, { g: 1.05 }), box(-.5, 0, -3.8, 1, 11, 1, rubber), box(-4, 2, -4, 3, 3, 1, tape, { faces: { north: emblem(SKULL, '#1c1d20', '#f0c22e') } }), box(1, 2.4, -4.2, 3, 4, 1, rubber, { faces: { north: visor('#ffd0a0', '#d8541e') } }), box(-5, 9, -3.4, 10, 2, 7, rubber),
      box(-3, .4, 3, 6, 10, 4, tank), box(-1, -1.8, 4, 2, 3, 2, tape), ...both(2.6, -1.4, 1.6, 1, 2, 4, rubber), ...both(2.4, 0, -3.8, 1, 9, 1, rubber)]), // fermeture, badges, bouteille
    ...arms(b => [b(-3, -2, -2, 4, 12, 4, suit, { g: .98 }), b(-4.6, 2.6, -3.2, 6, 1, 6, fold), b(-4.4, 5.6, -3.1, 6, 1, 6, tape), b(-3.5, 6.8, -2.5, 5, 4, 5, rubber, { g: .95 })]), // gants scotches
    ...legs(b => [b(-2, 0, -2, 4, 12, 4, suit, { g: .56 }), b(-2.8, 5, -2.8, 5, 1, 6, fold), b(-2.6, 3.8, -3.2, 4, 3, 1, fold)]),
    ...boots(b => [b(-2, 8, -2, 4, 4, 4, rubber, { g: 1.12 }), b(-3.4, 5.8, -3.4, 7, 2, 7, tape), b(-3, 10.4, -5, 6, 2, 8, rubber)])] }; }

// ------------------------------------------------------------------ export : modele, texture, enregistrement, element
const PIECES = [['helmet', { head: 'helmet' }], ['chestplate', { body: 'body', left_arm: 'left_arm', right_arm: 'right_arm' }], ['leggings', { left_leg: 'left_leg', right_leg: 'right_leg' }], ['boots', { left_leg: 'left_boot', right_leg: 'right_boot' }]];
const W = 128, BOARD = [];
if (ONLY && !SETS[ONLY]) throw new Error('jeu inconnu : ' + ONLY);
for (const [key, s] of Object.entries(SETS)) {
  if (ONLY && key !== ONLY) continue;
  settle(s.parts, .05);
  const name = s.title + 'Armor', cls = 'Model' + name, tex = `${key}_armor.png`, { H, im } = unwrap(s.parts, W);
  for (const [n, yaw] of [['face', 205], ['dos', 25]]) BOARD.push([`${key} ${n}`, render(mobQuads(s.parts, im), { yaw, pitch: 12, w: 420, h: 520 })]);
  if (DIR) { const g = new Img(W * 4, H * 4); for (let i = 0; i < g.w * g.h; i++) g.d.set([24, 26, 30, 255], i * 4); s.parts.forEach((p, k) => p.boxes.forEach(b => { const [w, h, d] = b.s, [u, v] = b.uv, c = [[230, 110, 90], [110, 200, 120], [110, 160, 240], [120, 210, 230], [230, 200, 90], [240, 170, 90], [200, 120, 230], [170, 120, 240]][k % 8], R = (x, y, a, e, q) => { for (let j = 0; j < e * 4; j++) for (let i = 0; i < a * 4; i++) g.set(x * 4 + i, y * 4 + j, i === 0 || j === 0 || i === a * 4 - 1 || j === e * 4 - 1 ? [20, 20, 24] : mul(c, q)); }; R(u + d, v, w, d, 1); R(u + d + w, v, w, d, .55); R(u, v + d, d, h, .75); R(u + d, v + d, w, h, .95); R(u + d + w, v + d, d, h, .75); R(u + 2 * d + w, v + d, w, h, .85); })); g.save(`${DIR}/${key}_armor_uv.png`); im.save(`${DIR}/${key}_armor_travail.png`); }
  if (DRY) continue;
  im.save(mc.abs(`${A}textures/entities/${tex}`)); mc.write(`models/mojmap-26.1.x/${cls}.java`, modelJava({ name, reg: s.reg }, s.parts, W, H, true)); mc.write(`${J}client/model/${cls}.java`, modelJava({ name, reg: s.reg }, s.parts, W, H, false));
  const java = `${J}client/renderer/item/${s.el === 'HazmatSuit' ? 'HazmatSuitArmor' : s.el + 'Armor'}.java`, none = 'new ModelPart(Collections.emptyList(), Collections.emptyMap())', slot = (k, p) => k === 'head' ? `"head", new ModelPart(Collections.emptyList(), Map.of(${p.head ? `"head", model.${p.head}, ` : ''}"hat", ${none}))` : `"${k}", ${p[k] ? 'model.' + p[k] : none}`; mc.read(java); // il doit exister
  mc.write(java, `package net.mcreator.uranium.client.renderer.item;

import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.Identifier;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.Minecraft;

import net.mcreator.uranium.init.UraniumModItems;
import net.mcreator.uranium.client.model.${cls};

import java.util.Map;
import java.util.Collections;

@EventBusSubscriber(Dist.CLIENT)
public class ${java.split('/').pop().replace('.java', '')} {
	@SubscribeEvent
	public static void registerItemExtensions(RegisterClientExtensionsEvent event) {
${PIECES.map(([suf, p]) => `		event.registerItem(new IClientItemExtensions() {
			private final Identifier armorTexture = Identifier.parse("uranium:textures/entities/${tex}");
			private HumanoidModel<?> armorModel = null;

			@Override
			public Model getHumanoidArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType, Model original) {
				if (armorModel == null) {
					${cls} model = new ${cls}(Minecraft.getInstance().getEntityModels().bakeLayer(${cls}.LAYER_LOCATION));
					armorModel = new HumanoidModel<>(new ModelPart(Collections.emptyList(), Map.of(
							${['head', 'body', 'right_arm', 'left_arm', 'right_leg', 'left_leg'].map(k => slot(k, p)).join(',\n\t\t\t\t\t\t\t')})));
				}
				return armorModel;
			}

			@Override
			public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type, EquipmentClientInfo.Layer layer, Identifier original) {
				return armorTexture;
			}
		}, UraniumModItems.${s.reg.toUpperCase()}_${suf.toUpperCase()}.get());`).join('\n')}
	}
}
`);
  mc.line(`${J}init/UraniumModModels.java`, `\t\tevent.registerLayerDefinition(${cls}.LAYER_LOCATION, ${cls}::createBodyLayer);`, /^\t\tevent\.registerLayerDefinition\(/);
  const f = `elements/${s.el}.mod.json`, o = JSON.parse(mc.read(f)); Object.assign(o.definition, { helmetModelName: cls, helmetModelPart: 'helmet', helmetModelTexture: tex, bodyModelName: cls, bodyModelPart: 'body', armsModelPartL: 'left_arm', armsModelPartR: 'right_arm', bodyModelTexture: tex, leggingsModelName: cls, leggingsModelPartL: 'left_leg', leggingsModelPartR: 'right_leg', leggingsModelTexture: tex, bootsModelName: cls, bootsModelPartL: 'left_boot', bootsModelPartR: 'right_boot', bootsModelTexture: tex }); mc.json(f, o);
  console.log(name, s.parts.reduce((n, p) => n + p.boxes.length, 0), 'cubes, texture', W * 2, 'x', H * 2);
}
if (DIR) sheet(BOARD, `${DIR}/${ONLY ? ONLY + '_armure' : 'armures'}_3d.png`, { cols: 4, cell: 430 });
