// Blocs et objets du 2026-12-29 au soir (demande de Frivolus) : autel des boss, porte du Wasteland, mat et tete de l'eolienne, demi-sphere de Rufus, panneau solaire. MCreator FERME.
// node tools/atelier/nouveautes.js [planche.png]   Comportements : UraniumShrines, UraniumGate, UraniumWind. Grands modeles animes : structures.js.
const mc = require('./mc.js'), { cube: c, model, blockModel, BOARD, M, sheet } = require('./blocks.js'), { Img, hex, mul, mix, clamp, h2, vn } = require('./art.js'), { A, D, J } = mc;
const T = `${A}textures/item/`, u = id => id.includes(':') ? id : 'uranium:' + id, V = i => 'minecraft:' + i;
const words = (kind, id, title, tip) => { mc.lang(`${kind}.uranium.${id}`, title); tip.forEach((s, i) => mc.lang(`${kind}.uranium.${id}.description_${i}`, s)); };
const craft = (reg, pattern, key, out, count = 1) => mc.recipe(reg, { type: 'minecraft:crafting_shaped', category: 'misc', pattern, key: Object.fromEntries(Object.entries(key).map(([k, v]) => [k, /:/.test(v) ? v : u(v)])), result: { id: u(out), count } });
const m = (id, r = {}) => ({ model: `uranium:block/${id}`, ...r }), ROT = [['north', 0], ['east', 90], ['south', 180], ['west', 270]], y = a => a ? { y: a } : {};
function put(id, title, tip, boxes, seed, state, drop = true) {
  model(id, boxes, seed); blockModel(id, id); mc.json(`${A}blockstates/${id}.json`, state);
  mc.json(`${A}items/${id}.json`, { model: { type: 'minecraft:model', model: `uranium:item/${id}` } }); mc.json(`${A}models/item/${id}.json`, { parent: `uranium:block/${id}` });
  if (drop) mc.json(`${D}loot_table/blocks/${id}.json`, { type: 'minecraft:block', random_sequence: `uranium:blocks/${id}`, pools: [{ rolls: 1, conditions: [{ condition: 'minecraft:survives_explosion' }], entries: [{ type: 'minecraft:item', name: `uranium:${id}` }] }] });
  if (drop) { const F = 'src/main/resources/data/minecraft/tags/block/mineable/pickaxe.json', o = JSON.parse(mc.read(F)); if (!o.values.includes(`uranium:${id}`)) { o.values.push(`uranium:${id}`); mc.json(F, o); } }
  words('block', id, title, tip); mc.lang(`item.uranium.${id}`, title);
}
const facing = id => ({ variants: Object.fromEntries(ROT.map(([f, a]) => [`facing=${f}`, m(id, y(a))])) });

// ------------------------------------------------------------------ l'autel : un socle de pierre noire, quatre griffes d'acier, une coupe
const rune = col => (x, y0, w, h, s) => { const on = (Math.abs(x - w / 2) < 1 && y0 > 2 && y0 < h - 3) || (Math.abs(Math.abs(x - w / 2) - 4) < .8 && y0 > h * .3 && y0 < h * .7) || (Math.abs(y0 - h / 2) < .8 && Math.abs(x - w / 2) < 5); return on ? [...mix(hex(col), [255, 255, 255], .2), 1] : [...mul(hex('#2b2d33'), .85 + .3 * vn(x / 3, y0 / 3, s)), 0]; };
const slate = (x, y0, w, h, s) => [...mul(hex('#34363d'), .8 + .38 * vn(x / 4, y0 / 4, s) + .06 * h2(x, y0, s)), 0];
put('boss_altar', 'Boss Altar', ['Found in the shrines of the Wasteland. Each one calls a single boss.', 'Set the summoning item of that boss on it.'], [
  c(1, 0, 1, 14, 3, 14, slate), c(2.5, 3, 2.5, 11, 1, 11, M.dark), c(3.5, 4, 3.5, 9, 6, 9, slate, { faces: { north: rune('#ffb84a'), south: rune('#ffb84a'), east: rune('#ffb84a'), west: rune('#ffb84a') } }), c(2.5, 10, 2.5, 11, 1.4, 11, M.dark), c(1.5, 11.4, 1.5, 13, 1.6, 13, slate), c(4, 13, 4, 8, .5, 8, M.glow('#ffd9a0'), { light: 12 }),
  ...[[1, 1], [12.4, 1], [1, 12.4], [12.4, 12.4]].flatMap(([x, z]) => [c(x, 11, z, 2.6, 4.6, 2.6, M.steel), c(x + .6, 15.4, z + .6, 1.4, 1.6, 1.4, M.copper)])], 401, { variants: Object.fromEntries([0, 1, 2, 3, 4, 5].map(i => [`boss=${i}`, m('boss_altar')])) }, false);

// ------------------------------------------------------------------ la demi-sphere de beryllium : l'autre moitie de Rufus
{ const im = new Img(16, 16); for (let y0 = 0; y0 < 16; y0++) for (let x = 0; x < 16; x++) { const X = x - 7.5, Y = y0 - 9.5, r = Math.hypot(X, Y * 1.05); if (Y > .6 && Math.hypot(X, Y * 2.7) < 6.9) { const q = Math.hypot(X, (Y - .8) * 2.7); im.set(x, y0, [...(q < 2.4 ? mix([240, 253, 255], hex('#2ea8ff'), clamp(q / 3)) : q < 4.4 ? hex('#2b3038') : mul(hex('#c9ced6'), 1.08)), 255]); continue; } if (Y > .6 || r > 7.3) continue; const k = .72 + .5 * clamp((-X - Y) / 12 + .4) + .05 * h2(x, y0, 3); im.set(x, y0, [...(r > 6.5 ? hex('#3a3f48') : mul(hex('#a8afb9'), k)), 255]); } im.set(4, 5, [250, 252, 255, 255]); im.set(5, 4, [238, 242, 250, 255]); im.save(mc.abs(`${T}beryllium_half.png`)); BOARD.push(['beryllium_half', im]); }
mc.json(`${A}items/beryllium_half.json`, { model: { type: 'minecraft:model', model: 'uranium:item/beryllium_half' } }); mc.json(`${A}models/item/beryllium_half.json`, { parent: 'item/generated', textures: { layer0: 'uranium:item/beryllium_half' } });
words('item', 'beryllium_half', 'Beryllium Half Sphere', ['The other half of the critical assembly. Only the altar of Ground Zero takes it.', 'Right click in the Wasteland: shows the way to that altar.']);
craft('beryllium_half_recipe', [' s ', 'sps', 'lll'], { s: 'steel_plate', p: 'plutoniumcore', l: 'lead_plate' }, 'beryllium_half');

// ------------------------------------------------------------------ l'eolienne : un morceau de mat ; la tete et le socle bougent (structures.js)
const white = M.paint('#dfe4e8', .1), grey = M.paint('#9aa3ab', .14), red = M.paint('#c8452f', .1);
put('wind_mast', 'Wind Turbine Mast', ['Stack 3 to 12 on a wind turbine base, then the rotor on top.', 'The higher the rotor, the more it gives.'], [c(4.5, 0, 4.5, 7, 16, 7, white), c(4, 2, 5.5, 8, 12, 5, white), c(5.5, 2, 4, 5, 12, 8, white), c(3.6, 0, 3.6, 8.8, 1, 8.8, grey), c(3.6, 15, 3.6, 8.8, 1, 8.8, grey), c(7.2, 1, 3.5, 1.6, 14, .6, grey), ...[3, 6, 9, 12].map(h => c(6.4, h, 3.1, 3.2, .6, .6, M.gun))], 411, { variants: { '': m('wind_mast') } });
{ // la tete, en petit : ce qu'on tient en main et ce que casse le bloc
  const id = 'wind_rotor'; put(id, 'Wind Rotor', ['Goes on top of the masts. Its blades sweep 9 blocks: leave room around them.'], [c(5.5, 4, 1, 5, 5, 13, white), c(6, 9, 6, 4, 1, 6, grey), c(6.6, 5, -1.6, 2.8, 2.8, 2.8, red), c(7.2, 7.6, -.8, 1.6, 10, .8, white), c(7.2, 7.6, -.8, 1.6, 10, .8, white, { rot: ['z', 135, [8, 6.4, 0]] }), c(7.2, 7.6, -.8, 1.6, 10, .8, white, { rot: ['z', -135, [8, 6.4, 0]] }), c(6, 2, 6, 4, 2, 4, grey)], 412, facing('wind_rotor'));
}
// le socle, element MCreator existant : son icone
{ const im = new Img(16, 16), P = (x, y0, q) => im.set(x, y0, [...hex(q), 255]); for (let y0 = 3; y0 < 16; y0++) for (let x = 0; x < 16; x++) { const w = y0 > 12 ? 7 : y0 > 10 ? 5 : 2.4, d = Math.abs(x - 7.5); if (d < w) P(x, y0, d > w - 1 ? '#6d767e' : x < 7 ? '#eef2f5' : '#c3cbd2'); } for (const [x, y0] of [[2, 14], [13, 14], [5, 14], [10, 14]]) P(x, y0, '#3a4048'); for (const [x, y0] of [[7, 11], [8, 11]]) P(x, y0, '#ffb84a'); P(4, 11, '#d9cfb8'); P(4, 10, '#d0713e'); im.save(mc.abs(`${T}wind_base.png`)); BOARD.push(['wind_base', im]); mc.json(`${A}models/item/windturbine.json`, { parent: 'item/generated', textures: { layer0: 'uranium:item/wind_base' } }); }
craft('wind_mast_recipe', ['p p', 'p p', 'p p'], { p: 'steel_plate' }, 'wind_mast', 4);
craft('wind_rotor_recipe', ['s s', ' m ', 'gsw'], { s: 'steel_plate', m: 'electric_motor', g: 'steel_gear', w: 'copper_wire' }, 'wind_rotor');

// ------------------------------------------------------------------ la porte du Wasteland : son pupitre, au milieu du seuil
const lead = M.paint('#5b626e', .3), haz = M.hazard;
put('wasteland_gate', 'Wasteland Gate Core', ['The heart of the Wasteland gate: 23 gate frames around it.', 'Right click: shows what is missing. Then strike it with the igniter.'], [c(0, 0, 0, 16, 16, 16, lead), c(-.2, 13, -.2, 16.4, 2, 16.4, haz), c(3, 3, -.4, 10, 9, .6, M.dark), c(4.5, 4.5, -.7, 7, 6, .5, M.glow('#a8ff3a'), { light: 13 }), c(3, 3, 15.8, 10, 9, .6, M.dark), c(4.5, 4.5, 16.2, 7, 6, .5, M.glow('#a8ff3a'), { light: 13 })], 421, { multipart: ROT.map(([f, a]) => ({ when: { facing: f }, apply: m('wasteland_gate', y(a)) })) });
craft('wasteland_gate_recipe', ['lcl', 'tet', 'lcl'], { l: 'lingotdeplomb', c: V('copper_block'), t: 'thoriumingot', e: V('ender_pearl') }, 'wasteland_gate');
put('gate_frame', 'Wasteland Gate Frame', ['23 of them, around the core, make the frame of the Wasteland gate: 7 wide, 7 high.'], [c(0, 0, 0, 16, 16, 16, lead), ...[[1, 1], [12, 1], [1, 12], [12, 12]].flatMap(([x, y0]) => [c(x, y0, -.35, 3, 3, 16.7, M.steel), c(-.35, y0, x, 16.7, 3, 3, M.steel)]), c(5.5, 5.5, -.5, 5, 5, 17, M.dark), c(-.5, 5.5, 5.5, 17, 5, 5, M.dark), c(6.5, 6.5, -.7, 3, 3, 17.4, M.glow('#a8ff3a'), { light: 8 }), c(-.7, 6.5, 6.5, 17.4, 3, 3, M.glow('#a8ff3a'), { light: 8 }), c(3, 15.8, 3, 10, .5, 10, M.grate)], 419, { variants: { '': m('gate_frame') } });
craft('gate_frame_recipe', ['lil', 'isi', 'lil'], { l: 'lingotdeplomb', i: V('iron_ingot'), s: V('smooth_stone') }, 'gate_frame', 4);
{ // l'allumeur se fabrique des le Thorium
  const f = 'elements/WastelandIgniterRecipe.mod.json', o = JSON.parse(mc.read(f)); const S = o.definition.recipeSlots.map(s => s === 'CUSTOM:Penchblende' ? 'CUSTOM:Thoriumingot' : s === 'CUSTOM:Enricheduranium' ? 'CUSTOM:LeadPlate' : s); o.definition.recipeSlots = S; mc.json(f, o);
  const g = `${D}recipe/wasteland_igniter_recipe.json`, r = JSON.parse(mc.read(g)); r.key.a = u('thoriumingot'); r.key.b = u('lead_plate'); mc.json(g, r); console.log('allumeur', S.join(' '));
}
// ------------------------------------------------------------------ le panneau solaire : l'objet en main (dans le monde, le panneau suit le soleil : UraniumWindTurbineRenderer)
{ const cell = (x, y0, w, h, s) => { const px = Math.floor(x * 6 / w), py = Math.floor(y0 * 4 / h), fx = x * 6 / w - px, fy = y0 * 4 / h - py; return fx < .1 || fy < .11 ? [...hex('#c6d2dc'), 0] : [...mul(mix(hex('#0d2a63'), hex('#2f6fd0'), clamp((x + y0) / (w + h) * .8 + .1 * (px + py) % 2)), .8 + .4 * vn(x / 6, y0 / 6, s)), .1]; };
  const frame = M.paint('#c4ccd3', .1), arm = M.paint('#8a939b', .16), R = { rot: ['x', -22.5, [8, 11, 8]] };
  model('panneau_solaire', [c(1, 0, 1, 14, 1.6, 14, M.dark), c(4.5, 1.6, 4.5, 7, 2.4, 7, arm), c(6.4, 4, 6.4, 3.2, 7, 3.2, M.steel), c(2.2, 1.6, 1.6, 4, 4, 2.4, M.paint('#d8a02e', .15)), c(11, 1.6, 11, 2.6, 5, 2.6, M.dark), c(5.4, 10, 5.4, 5.2, 1.6, 5.2, arm, R),
    c(-.6, 11.6, .2, 17.2, 1, 15.6, frame, { ...R, faces: { up: cell, down: M.dark } }), ...[-.9, 15.5].map(z => c(-1, 11.3, z, 18, 1.8, 1, frame, R)), ...[-1.1, 16.1].map(x => c(x, 11.3, -.4, 1, 1.8, 16.8, frame, R))], 417); }
// boites de collision : elements MCreator et classes generees
for (const [n, id, my] of [['Solarpanel', 'SolarpanelBlock', 13], ['Windturbine', 'WindturbineBlock', 16]]) {
  const f = `elements/${n}.mod.json`; mc.write(f, mc.read(f).replace(/"My": [\d.]+/, `"My": ${my}.0`));
  const g = `${J}block/${id}.java`; let s = mc.read(g);
  if (n === 'Windturbine') s = s.replace(/box\(0, 0, 0, 16, 80, 16\)/g, 'box(0, 0, 0, 16, 16, 16)');
  else if (!/makeShapes/.test(s)) s = s.replace(/(HorizontalDirectionalBlock\.FACING;\r?\n)/, `$1	private final Function<BlockState, VoxelShape> shapes = this.makeShapes();\n`)
    .replace(/(\r?\n)(\t@Override\r?\n\tpublic boolean propagatesSkylightDown)/, `$1	private Function<BlockState, VoxelShape> makeShapes() {
		return this.getShapeForEachState(state -> {
			return switch (state.getValue(FACING)) {
				case NORTH -> box(0, 0, 0, 16, 13, 16);
				case EAST -> box(0, 0, 0, 16, 13, 16);
				case WEST -> box(0, 0, 0, 16, 13, 16);
				default -> box(0, 0, 0, 16, 13, 16);
			};
		});
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return shapes.apply(state);
	}

$2`).replace(/(import net\.mcreator\.uranium\.block\.entity\.SolarpanelBlockEntity;\r?\n)/, '$1\nimport java.util.function.Function;\n');
  mc.write(g, s);
}
// ------------------------------------------------------------------ les objets d'invocation : ils ne marchent plus que sur l'autel de leur boss
for (const [n, reg, lines] of [
  ['FusionBeacon', 'fusion_beacon', ['Right click in the Wasteland: shows the way to the Broken Torus. Set it on the altar there to face Donar.']],
  ['MeltdownSigil', 'meltdown_sigil', ['Right click in the Wasteland: shows the way to the Molten Bastion. Set it on the altar there to face Vaelkor.', 'Bring armor, food and room to dodge.']],
  ['MasterMold', 'master_mold', ['Right click in the Wasteland: shows the way to the Dead Plastic Works. Set it on the altar there to face Bakel.', 'It is soft while it is hot. Lure it into the cold.']],
  ['WindingKey', 'winding_key', ['Right click in the Wasteland: shows the way to the Stopped Clock. Set it on the altar there to face Orlogar.', 'Bring armor, food and a good sense of time.']],
  ['MaskedInvitation', 'masked_invitation', ['Right click in the Wasteland: shows the way to the Masked Theatre. Set it on the altar there to face Vesper.', 'Bring armor and food. Do not drink anything.']],
  ['HaloOfTrinity', 'halo_of_trinity', ['Right click in the Wasteland: shows the way to the First Dawn.', 'Set it on the altar there to rise, with everyone standing around you.', 'Right click in the Empyrean to come back.']]]) {
  const f = `elements/${n}.mod.json`, o = JSON.parse(mc.read(f)); if (o.definition.specialInformation.fixedValue.length !== lines.length) throw new Error(n); o.definition.specialInformation.fixedValue = lines; mc.json(f, o); lines.forEach((s, i) => mc.lang(`item.uranium.${reg}.description_${i}`, s));
}
const dir = mc.R.mod_elements.find(e => e.name === 'UraniumGrid').path;
for (const [n, reg] of [['UraniumShrines', 'uranium_shrines'], ['UraniumGate', 'uranium_gate'], ['UraniumWind', 'uranium_wind']]) mc.element(n, 'code', { reg, locked: true, path: dir, files: [`${J}${n}.java`] });
mc.save();
if (process.argv[2]) sheet(BOARD, process.argv[2], { cols: 6, cell: 230 });
