// Colosses pilotables (2026-12-30, demande de dolbe) : maillages, icones, baie de montage, scanner de cerveau, recettes, arbre. MCreator FERME, puis tabs.js.
// node tools/atelier/colosses.js [planche.png]      Logique : UraniumColossus.java et UraniumCopilot.java. Modeles : colosses_modeles.js.
const fs = require('fs'), F = require('./facettes.js'), L = require('./engins_pieces.js'), MODELS = require('./colosses_modeles.js')(L), { Img, sheet, hex, mul } = require('./art.js'), { cube: c, cloneBlock, model, blockModel, craft, M } = require('./blocks.js'), { render } = require('./view.js'), mc = require('./mc.js'), { A, J } = mc;
const P = '~/colosses', TAB = 'Colossuscreativetab', MESH = `${A}vehicle_meshes/`, ICONS = [], NODES = [], RECIPES = [], el = (e, r) => ['CUSTOM:' + e, 'uranium:' + r], bone = k => k.replace(/^(glow_|lamp_)?(plate_|cabin_|mk\d_)?/, '');
const bin = (f, b) => { fs.mkdirSync(mc.abs(f).replace(/[\\/][^\\/]+$/, ''), { recursive: true }); fs.writeFileSync(mc.abs(f), b); }, camel = s => s.split('_').map(w => w[0].toUpperCase() + w.slice(1)).join('');

// ------------------------------------------------------------------ maillages (grosses pieces d'abord : de loin, le debut suffit)
const bySize = l => { const S = new Map(); for (const { v, g } of l) { const b = S.get(g) || S.set(g, [1e9, 1e9, 1e9, -1e9, -1e9, -1e9]).get(g); for (const q of v) for (let i = 0; i < 3; i++) { b[i] = Math.min(b[i], q[i]); b[i + 3] = Math.max(b[i + 3], q[i]); } }
  const D = new Map([...S].map(([g, b]) => [g, Math.hypot(b[3] - b[0], b[4] - b[1], b[5] - b[2])])); return l.map((f, i) => [f, i]).sort(([a, i], [b, j]) => D.get(b.g) - D.get(a.g) || a.g - b.g || i - j).map(x => x[0]); };
const BUILT = {};
for (const [id, d] of Object.entries(MODELS)) {
  const g = d.build(), [paint, paintd] = L.PAINT[d.paint], org = {}; for (const k of Object.keys(g.m)) if (!g.m[k].length) delete g.m[k]; else { if (!g.bones[bone(k)]) throw new Error(`${id} : objet ${k} sans os`); org[k] = g.bones[bone(k)].at; }
  BUILT[id] = { m: { ...g.m }, org, tex: L.ATLAS.image({ paint, paintd, ...d.over }) }; BUILT[id].tex.save(mc.abs(`${A}textures/entities/engins_${d.paint}.png`)); for (const k of Object.keys(g.m)) g.m[k] = bySize(g.m[k]);
  const file = id === 'copilot' ? id : 'colossus_' + id; bin(`${MESH}${file}.mesh`, F.pack(g.m));
  mc.write(`${MESH}${file}.json`, JSON.stringify({ paint: d.paint, exhaust: g.info.exhaust || [], bones: Object.fromEntries(Object.entries(g.bones).map(([k, b]) => [k, [b.parent || '', ...b.at]])) }));
}

// ------------------------------------------------------------------ icones : la piece elle-meme, reduite et cernee ; tint : couleur du metal
const icon = (reg, quads, yaw = 215, tint) => { const K = 4, N = 64, big = render(quads, { w: N * K, h: N * K, yaw, pitch: 18, bg: null, pad: K * 2 }), o = new Img(N, N);
  for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) { let n = 0, t = [0, 0, 0]; for (let j = 0; j < K; j++) for (let i = 0; i < K; i++) { const p = big.get(x * K + i, y * K + j); if (p[3]) { n++; t = t.map((v, k) => v + p[k]); } } if (n >= K * K * .4) { let q = mul(t, 1.2 / n); if (tint) { const g = (q[0] + q[1] + q[2]) / 3, h = hex(tint); q = q.map((v, k) => Math.min(255, v * .35 + g * h[k] / 150 * .8)); } o.set(x, y, [...q.slice(0, 3), 255]); } }
  const full = new Img(N, N, o.d.slice()); for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) if (!full.get(x, y)[3] && [[1, 0], [-1, 0], [0, 1], [0, -1]].some(([i, j]) => x + i >= 0 && x + i < N && y + j >= 0 && y + j < N && full.get(x + i, y + j)[3])) o.set(x, y, hex('#14161a'));
  bin(`${A}textures/item/${reg}.png`, Buffer.alloc(0)); o.save(mc.abs(`${A}textures/item/${reg}.png`)); ICONS.push([reg, o]); };
const quads = (id, only) => { const b = BUILT[id]; return F.flat(b.m, b.tex, b.org, only); }, bones = (id, l) => quads(id, k => l.includes(bone(k)) && !/plate_|cabin_|mk\d_/.test(k));

// ------------------------------------------------------------------ recettes et noeuds
const K = { S: el('SteelPlate', 'steel_plate'), H: el('HydraulicPiston', 'hydraulic_piston'), M: el('ElectricMotor', 'electric_motor'), G: el('SteelGear', 'steel_gear'), O: el('OrdnanceSteel', 'ordnance_steel'), L: el('LeadPlate', 'lead_plate'), C: el('CircuitBoard', 'circuit_board'), A: el('Capacitor', 'capacitor'), W: el('CopperCoil', 'copper_coil'), N: el('Engravedsilicon', 'engravedsilicon'), P: el('Prossesor', 'prossesor'), U: el('ControlUnit', 'control_unit'), E: el('CombustionEngine', 'combustion_engine'), B: el('RifledBarrel', 'rifled_barrel'), V: ['Blocks.GLASS', 'minecraft:glass'] };
const make = (name, reg, rows, extra = {}) => { const k = { ...K, ...extra }; craft(name + 'Recipe', reg + '_recipe', rows, Object.fromEntries([...new Set(rows.join(''))].filter(x => x !== ' ').map(x => { if (!k[x]) throw new Error('ingredient ' + x); return [x, k[x]]; })), el(name, reg), 1, P); RECIPES.push(reg + '_recipe'); };
const node = (id, item, title, text, col, row, cat, sys, ...from) => NODES.push(`            bonus("${id}", "${item}", "${title}", "${text}", ${col}, ${row}, ${cat}, SYS_${sys}, ${from.map(x => `"${x}"`).join(', ')});`);
const thing = (reg, title, tip, rows, extra, { rarity = 'UNCOMMON', stack = 1 } = {}) => { const N = camel(reg); mc.item(N, title, { reg, tab: TAB, p: P, stack, rarity, tip }); make(N, reg, rows, extra); return N; };

// ------------------------------------------------------------------ pieces des colosses. Le buste d'abord : c'est aussi ce qu'impose l'arbre.
const PARTS = [['torso', 'Torso', ['SFS', 'EUE', 'SFS'], ['torso', 'pelvis']], ['head', 'Head', ['SVS', 'CUC', 'SFS'], ['head']], ['left_arm', 'Left Arm', ['FSS', 'MH ', 'O  '], ['arm_l', 'fore_l', 'hand_l']], ['right_arm', 'Right Arm', ['FSS', 'HM ', 'O  '], ['arm_r', 'fore_r', 'hand_r']], ['legs', 'Legs', ['SFS', 'HMH', 'OGO'], ['leg_r', 'leg_l', 'shin_r', 'shin_l', 'foot_r', 'foot_l']]];
const GIANTS = { // signature : [ingredient, systeme, colonne de depart, noeud parent de l'arbre, texte]
  aurochs: ['Aurochs', el('LeadPlate', 'lead_plate'), 'PLASTICS', 0, 'co_bay', 'The armored bull: a walking reactor under thick plates.'],
  strix: ['Strix', el('PrecisionOptics', 'precision_optics'), 'PLASTICS', 5, 'co_bay', 'The night owl: lighter and faster than the bull, with thinner armor.'] };
for (const [id, [title, sign, sys, col, from, text]] of Object.entries(GIANTS)) PARTS.forEach(([part, en, rows, list], i) => {
  const reg = `${id}_${part}`; icon(reg, bones(id, list), part === 'left_arm' ? 145 : 215);
  thing(reg, `${title} ${en}`, [i ? `Right-click the assembly bay with it, once the ${title} torso is in place.` : 'Right-click an assembly bay with it: every colossus starts with its torso.'], rows, { F: sign });
  node('co_' + reg, reg, `${title} ${en.toLowerCase()}`, i ? 'Fitted by the gantry of the assembly bay.' : text, col + i, 56, 'EQUIPEMENT', sys, i ? `co_${id}_torso` : from, ...(i || from === 'co_bay' ? [] : ['co_bay']));
});

// ------------------------------------------------------------------ armes, blindages et coeurs, un par metal
const METALS = [['thorium', 'Thorium', el('Thoriumingot', 'thoriumingot'), '#4DA3FF', 'THORIUM', 'th_ingot'], ['uranium', 'Uranium', el('Enricheduranium', 'enricheduranium'), '#7BE83A', 'URANIUM', 'enriched'], ['radium', 'Radium', el('Radiumingot', 'radiumingot'), '#47E5A6', 'RADIUM', 'ra_ingot'], ['polonium', 'Polonium', el('Poloniumingot', 'poloniumingot'), '#B58CFF', 'POLONIUM', 'po_ingot'], ['plutonium', 'Plutonium', el('Plutoniumingot', 'plutoniumingot'), '#FF6A4D', 'PLUTONIUM', 'pu_ingot']];
const SRC = mc.read(`${J}UraniumColossus.java`), table = n => { const m = SRC.match(new RegExp(`float\\[\\] ${n} = \\{([^}]*)\\}`)); if (!m) throw new Error('table ' + n); return m[1].split(',').map(parseFloat); }, [POWER, HEALTH, DRIVE] = ['POWER', 'HEALTH', 'DRIVE'].map(table), pc = v => Math.round((v - 1) * 100); // les infobulles disent les chiffres du moteur
const reactor = (() => { const g = new L.Rig(); g.bone('hull', '', [0, 0, 0]); g.cyl(-7, 7, 4.2, 4.2, 'steel', { axis: 'y', n: 12 }).cyl(-9, -6, 6.4, 5.6, 'dark', { axis: 'y', n: 12 }).cyl(6, 9, 5.6, 6.4, 'dark', { axis: 'y', n: 12 }); for (const y of [-4, 0, 4]) g.cyl(y - .7, y + .7, 5.3, 5.3, 'paint', { axis: 'y', n: 12 }); for (let i = 0; i < 4; i++) { const a = i * Math.PI / 2 + .4, x = Math.cos(a) * 5.7, z = Math.sin(a) * 5.7; g.cyl(-7, 7, .7, .7, 'steel', { axis: 'y', cx: x, cz: z, n: 8 }); } return g; })();
// icone d'un blindage : l'epaule de l'Aurochs avec les pieces de ce metal, seules les lueurs sont teintees
const armorIcon = i => { const { m, tex, org } = BUILT.aurochs, t = new Img(tex.w, tex.h, tex.d.slice()), h = hex(METALS[i][3]), is = (k, r) => r.test(k) && bone(k) === 'arm_r'; for (let j = 0; j < t.d.length; j += 4) for (let c = 0; c < 3; c++) t.d[j + c] = t.d[j + c] * h[c] / 255;
  return [...F.flat(m, tex, org, k => is(k, new RegExp(`^(glow_|lamp_)?(mk${i + 1}_)?arm`)) && !/^lamp_mk/.test(k)), ...F.flat(m, t, org, k => is(k, new RegExp(`^lamp_mk${i + 1}_`)))]; };
const KINDS = [
  ['weapons', 'Colossus Weapons', ['XOX', 'OcO', 'XOX'], K.B, i => [`Colossus damage +${pc(POWER[i + 1])}%, and two shoulder guns.`, 'Right-click a colossus with it. The old set comes back to you.'], () => quads('aurochs', k => /^(glow_|lamp_)?gun_r$/.test(k))],
  ['armor', 'Colossus Armor', ['XSX', 'ScS', 'XSX'], K.L, i => [`Colossus health +${pc(HEALTH[i + 1])}%.`, 'Right-click a colossus with it. The old set comes back to you.'], armorIcon],
  ['core', 'Colossus Core', ['XWX', 'AcA', 'XWX'], K.U, i => [`Colossus speed and jump +${pc(DRIVE[i + 1])}%.`, 'Right-click a colossus with it. The old core comes back to you.'], () => F.flat(reactor.m, BUILT.aurochs.tex, {})]];
METALS.forEach(([m, M1, ingot, color, sys, from], i) => KINDS.forEach(([kind, title, rows, base, tip, q], k) => {
  const reg = `${m}_colossus_${kind}`, prev = i ? `${METALS[i - 1][0]}_colossus_${kind}` : null; icon(reg, q(i), 235, kind === 'armor' ? null : color);
  thing(reg, `${M1} ${title}`, tip(i), rows, { X: ingot, c: prev ? el(camel(prev), prev) : base }, { rarity: ['COMMON', 'UNCOMMON', 'UNCOMMON', 'RARE', 'EPIC'][i] });
  node('co_' + reg, reg, `${M1} ${title.toLowerCase()}`, tip(i)[0], (sys === 'PLUTONIUM' ? 12 : 0) + k, 57, 'EQUIPEMENT', sys, from, ...(prev ? ['co_' + prev] : []));
}));

// ------------------------------------------------------------------ le double cerveau, pour jouer seul
const MC = x => [`Items.${x.toUpperCase()}`, `minecraft:${x}`], isBrain = k => bone(k) === 'brain'; icon('blank_brain', quads('copilot', isBrain), 215, '#8b949d'); icon('industrial_brain', quads('copilot', isBrain), 215, '#5fe0e0'); icon('copilot_body', quads('copilot', k => !isBrain(k) && !bone(k).startsWith('acc_')), 205);
thing('blank_brain', 'Blank Neural Core', ['Put it in a brain scanner, then sit down in the chair.'], ['WPW', 'NCN', 'WPW'], {}, { stack: 16 });
mc.item('IndustrialBrain', 'Industrial Brain', { reg: 'industrial_brain', tab: TAB, p: P, stack: 1, rarity: 'RARE', tip: ['A copy of your brain. Right-click a copilot body with it.'] });
thing('copilot_body', 'Copilot Body', ['A robot your size. Place it, then give it an industrial brain.', 'It can hold the other half of the neural link.', 'Dyes repaint it, accessories dress it up.'], [' S ', 'HUH', 'M M'], {});
// accessoires : os acc_<id> du modele, emplacements dans UraniumCopilot.WEAR
const WEAR = [
  ['horns', 'Copilot Bull Horns', ['X X', 'XYX', '   '], { X: MC('bone'), Y: MC('copper_ingot') }], ['tufts', 'Copilot Owl Crest', ['X X', 'XYX', '   '], { X: MC('feather'), Y: MC('copper_ingot') }],
  ['hard_hat', 'Copilot Hard Hat', ['YSY', 'S S', '   '], { Y: MC('yellow_dye') }], ['top_hat', 'Copilot Top Hat', [' X ', ' X ', 'XYX'], { X: MC('dried_kelp'), Y: MC('copper_ingot') }],
  ['goggles', 'Copilot Goggles', ['VYV', 'X X', '   '], { X: MC('leather'), Y: MC('copper_ingot') }], ['visor', 'Copilot Welding Visor', ['SSS', 'SVS', '   '], {}],
  ['cape', 'Copilot Cape', ['YRY', 'XXX', 'XXX'], { X: MC('string'), Y: MC('copper_ingot'), R: MC('red_dye') }, 35], ['towers', 'Copilot Cooling Towers', ['X X', 'X X', 'SYS'], { X: MC('brick'), Y: MC('glowstone_dust') }, 35], ['wings', 'Copilot Owl Wings', ['XSX', 'XWX', 'X X'], { X: MC('feather') }, 35],
  ['pads', 'Copilot Shoulder Pads', ['S S', 'YXY', '   '], { X: MC('leather'), Y: MC('yellow_dye') }], ['scarf', 'Copilot Scarf', ['XYX', '  X', '   '], { X: MC('string'), Y: MC('red_dye') }]];
WEAR.forEach(([id, title, rows, extra, yaw = 205], i) => { const reg = 'copilot_' + id; icon(reg, quads('copilot', k => bone(k) === 'acc_' + id), yaw); thing(reg, title, ['Right-click your copilot robot with it. Shears take everything off.'], rows, extra, { rarity: 'COMMON' }); node('co_' + reg, reg, title, 'Dresses up your copilot robot. Only for looks.', 4 + i % 6, i < 6 ? 54 : 53, 'EQUIPEMENT', 'PLASTICS', 'co_body'); });
node('co_blank_brain', 'blank_brain', 'Blank neural core', 'What the brain scanner writes on.', 1, 54, 'MATIERE', 'PLASTICS', 'co_scanner'); node('co_brain', 'industrial_brain', 'Industrial brain', 'Your brain, copied. A colossus accepts it as a second pilot.', 2, 54, 'MATIERE', 'PLASTICS', 'co_blank_brain'); node('co_body', 'copilot_body', 'Copilot body', 'A robot your size. With your brain in it, it follows you and takes the other seat.', 3, 54, 'EQUIPEMENT', 'PLASTICS', 'co_brain');

// ------------------------------------------------------------------ les trois blocs : meme forme eteint et en marche
const paint = M.paint('#c9862b', .25), pad = M.paint('#2c3036', .1), white = M.paint('#b9bfc4', .08), lit = (on, col) => on ? M.glow(col) : M.dark, LT = on => on ? { light: 12, thin: true } : { thin: true };
const bay = on => [c(1, 0, 3, 14, 2, 11, M.dark), c(2, 2, 5, 12, 8, 8, paint), c(2.4, 3, 4.8, 11.2, 5, .4, M.vent), c(1.5, 10, 4, 13, 1.5, 10, M.steel), c(2.5, 11.5, 9.5, 11, 5, 2, M.gun), c(3.2, 12.2, 9.3, 9.6, 3.6, .3, lit(on, '#ffb347'), LT(on)),
  c(3, 11.5, 5, 3, .5, 3, lit(on, '#5fe0e0'), LT(on)), c(7, 11.5, 5, 2, .5, 3, M.hazard), c(11, 11.5, 6, 1, 3.4, 1, M.steel), c(10.6, 14.6, 5.6, 1.8, 1.8, 1.8, M.paint('#a5352b', .05)), c(1.4, 2, 12.6, 1.4, 14, 1.4, M.steel), c(13.2, 2, 12.6, 1.4, 14, 1.4, M.steel), c(1, 16, 12.2, 14, 1.2, 2, M.hazard)];
const chair = on => [c(3, 0, 4, 10, 1.6, 10, M.dark), c(6, 1.6, 7, 4, 4, 4, M.steel), c(2.5, 5.6, 3, 11, 2.2, 10, pad), c(2.5, 7.8, 11.6, 11, 13, 2.2, pad), c(3.4, 9, 11.2, 9.2, 10.6, .5, white), c(1, 8, 4, 1.6, 2, 9, white), c(13.4, 8, 4, 1.6, 2, 9, white),
  c(7, 20.8, 12.4, 2, 9, 1.6, M.steel), c(7, 28.2, 6, 2, 1.6, 7, M.steel), c(3.6, 24.4, 4, 8.8, 2.6, 8.4, white), c(3.2, 23.2, 3.6, 9.6, 1.2, 9.2, lit(on, '#5fe0e0'), LT(on)), c(5.4, 27, 5.4, 5.2, 1.4, 5.2, M.gun), c(12.8, 7.8, 12, 2, 12, 2, M.copper), c(13.8, 12, 3.8, 1, 4.4, 3.2, lit(on, '#5fe0e0'), LT(on))];
const hangar = on => [c(1, 0, 3, 14, 2, 11, M.dark), c(3, 2, 5, 10, 7, 7, paint), c(3.4, 3, 4.8, 9.2, 4, .4, M.vent), c(2, 9, 4, 12, 1.5, 9, M.steel), c(3, 10.5, 9, 10, 5, 2, M.gun), c(3.7, 11.2, 8.8, 8.6, 3.6, .3, lit(on, '#5fe0e0'), LT(on)), c(3.4, 10.5, 4.6, 3.6, .5, 3, M.hazard), c(9, 10.5, 5, 1.2, 3.4, 1.2, M.steel), c(8.4, 13.4, 4.4, 2.4, 1.4, 2.4, M.paint('#a5352b', .05)), c(1, 2, 12, 14, 1.6, 2, M.hazard)];
for (const [name, reg, en, tip, boxes, seed, rows] of [
  ['ColossusBay', 'colossus_bay', 'Colossus Assembly Bay', ['Right-click it with a colossus torso, then with the other parts.', 'Empty hand: opens the menu to swap parts. A colossus that walks in is docked again.', 'It needs a clear area 15 blocks wide and 26 high behind it.'], bay, 5401, ['SGS', 'CUC', 'SHS']],
  ['ColossusHangar', 'colossus_hangar', 'Colossus Storage Bay', ['Walk a colossus onto the platform behind it, get out, then right-click this console.', 'The lift takes it underground. Right-click again to bring it back.'], hangar, 5403, ['SHS', 'CMC', 'SHS']],
  ['BrainScanner', 'brain_scanner', 'Brain Scanner', ['Put in a blank neural core, then right-click again to sit down.', 'You will see your memories while it copies them. Your brain stays yours.', 'Sneak and right-click to take the core out.'], on => chair(on).slice(0, 7).concat(chair(on).slice(-2)), 5402, ['VWV', 'PCP', 'SAS']]]) {
  cloneBlock('TurbineController', name, en, tip, { slots: 1, formed: true, boxes: boxes(false), on: boxes(true), seed, p: P, tab: TAB });
  const b = `${J}block/${name}Block.java`, e = `${J}block/entity/${name}BlockEntity.java`; mc.write(b, mc.read(b).replace('.requiresCorrectToolForDrops()', ''));
  let t = mc.read(e); t = t.replace('return IntStream.range(0, this.getContainerSize()).toArray();', 'return new int[0];').replace('\nimport java.util.stream.IntStream;\n', '').replace(/(boolean canPlaceItem\([^)]*\) \{\n\t\treturn )true/, '$1false'); if (!t.includes('return new int[0];')) throw new Error('faces de ' + name); mc.write(e, t); // tout se fait a la main
  const f = `elements/${name}.mod.json`, d = JSON.parse(mc.read(f)); d.definition.requiresCorrectTool = false; mc.json(f, d); const T = mc.R.tag_elements['BLOCKS:minecraft:mineable/pickaxe']; if (!T.includes('CUSTOM:' + name)) T.push('CUSTOM:' + name);
  const I = 'src/main/resources/data/minecraft/tags/block/needs_iron_tool.json', N = JSON.parse(mc.read(I)); N.values = N.values.filter(v => v !== 'uranium:' + reg); mc.json(I, N); mc.R.mod_elements.find(x => x.name === name).locked_code = true;
  make(name, reg, rows);
}
{ const f = 'src/main/resources/assets/uranium/models/item/brain_scanner.json', r = 'brain_scanner_item'; model(r, chair(false), 5402); blockModel(r, r); mc.json(f, { ...JSON.parse(mc.read(f)), parent: 'uranium:block/' + r }); } // l'icone garde le casque, que le moteur dessine dans le monde
node('co_bay', 'colossus_bay', 'Colossus assembly bay', 'Build a giant robot here: torso first, then the head, the arms and the legs. It takes two pilots, or you and a copilot robot.', 0, 55, 'MACHINE', 'PLASTICS', 've_engine'); node('co_hangar', 'colossus_hangar', 'Colossus storage bay', 'A lift that puts a colossus away underground, safe from everything, and brings it back.', 1, 55, 'MACHINE', 'PLASTICS', 'co_bay'); node('co_scanner', 'brain_scanner', 'Brain scanner', 'Copies your brain on a blank neural core, to fly a colossus without a friend.', 0, 54, 'MACHINE', 'PLASTICS', 'co_bay');

// ------------------------------------------------------------------ arbre, registre
{ const f = `${J}UraniumTechTree.java`, t = mc.read(f), nl = t.includes('\r\n') ? '\r\n' : '\n', ls = t.split(nl).filter(l => !/^ +(bonus|process)\("co_(?!arctos|empusa)/.test(l) && !l.includes('// Colosses (')), i = ls.findIndex(l => l.includes('bonus("fd_glowfin"')); if (i < 0) throw new Error('noeud fd_glowfin');
  const depth = Object.fromEntries(NODES.map(n => { const q = [...n.matchAll(/"([^"]*)"/g)].map(m => m[1]); return [q[0], [n, q.slice(4).filter(x => x.startsWith('co_'))]]; })), out = [], seen = new Set(), put = id => { if (seen.has(id)) return; seen.add(id); if (!depth[id]) throw new Error('parent ' + id); depth[id][1].forEach(put); out.push(depth[id][0]); if (id === 'co_brain') out.push('            process("co_brain", "brain_scanner", 1, "Sit in it for 14 seconds. No energy.", ing("blank_brain", 1));'); }; Object.keys(depth).forEach(put); // parents d'abord
  ls.splice(i, 0, '            // Colosses (tools/atelier/colosses.js, moteur : UraniumColossus) : montage, pieces, ameliorations par metal', ...out);
  const k = ls.findIndex(l => l.includes('RECIPE_FILES = {')), all = ls.join('\n'), add = RECIPES.map(x => `"${x}"`).filter(x => !all.includes(x)); if (add.length) ls.splice(k + 1, 0, '                ' + add.join(', ') + ','); mc.write(f, ls.join(nl)); }
for (const x of ['UraniumColossus', 'UraniumCopilot', 'UraniumMemories']) mc.element(x, 'code', { reg: mc.snake(x), locked: true, path: P, files: [`${J}${x}.java`] });
mc.save();
console.log(ICONS.length, 'icones,', NODES.length, 'noeuds,', RECIPES.length, 'recettes'); if (process.argv[2]) sheet(ICONS, process.argv[2], { cols: 9, cell: 96 });
