// Fabrique un bloc a modele detaille : atlas (4 px par unite), modele Blockbench/MCreator, etat, butin, element MCreator et code genere.
const { Img, M, face, sheet } = require('./art.js'), mc = require('./mc.js'), { render } = require('./view.js'), { A, D, J, UP } = mc;
let PX = 4; const DIRS = { north: [0, 1], south: [0, 1], west: [2, 1], east: [2, 1], up: [0, 2], down: [0, 2] }, BOARD = [];
/** cube : x, y, z, largeur, hauteur, profondeur (unites, avant = nord = z 0), matiere ; faces : matiere par face ; skip : faces a ne pas dessiner ; light : lueur propre */
const cube = (x, y, z, w, h, d, m, o = {}) => ({ p: [x, y, z], s: [w, h, d], m, ...o });

/** Une face entierement collee contre un autre cube ne se voit jamais. */
function hidden(b, dir, all) {
  if (b.rot) return false;
  const ax = { west: 0, east: 0, down: 1, up: 1, north: 2, south: 2 }[dir], pos = /east|up|south/.test(dir), at = b.p[ax] + (pos ? b.s[ax] : 0), o = [0, 1, 2].filter(i => i !== ax);
  return all.some(c => c !== b && !c.rot && !c.thin && Math.abs((pos ? c.p[ax] : c.p[ax] + c.s[ax]) - at) < 1e-6 && o.every(i => c.p[i] <= b.p[i] + 1e-6 && c.p[i] + c.s[i] >= b.p[i] + b.s[i] - 1e-6));
}

function build(boxes, seed = 1) {
  const list = [];
  boxes.forEach((b, n) => { for (const d of Object.keys(DIRS)) { if ((b.skip || []).includes(d) || hidden(b, d, boxes)) continue; const [u, v] = DIRS[d], mat = (b.faces && b.faces[d]) || b.m, px = mat.px || PX, w = mat.flat ? 1 : Math.max(1, Math.round(b.s[u] * px)), h = mat.flat ? 1 : Math.max(1, Math.round(b.s[v] * px)); list.push({ b, n, d, w, h }); } });
  let W = 64, H; for (;; W += PX > 4 ? 64 : W) { let x = 0, y = 0, row = 0, ok = true; for (const f of [...list].sort((a, c) => c.h - a.h || c.w - a.w)) { if (f.w > W) { ok = false; break; } if (x + f.w > W) { x = 0; y += row; row = 0; } f.x = x; f.y = y; x += f.w; row = Math.max(row, f.h); } H = y + row; if (ok && H <= W) break; }
  const im = new Img(W, W), el = boxes.map(b => ({ from: b.p, to: b.p.map((v, i) => v + b.s[i]), ...(b.light ? { light_emission: b.light } : {}), ...(b.rot ? { rotation: { ...(b.rot[0] === 'xyz' ? { x: b.rot[1][0], y: b.rot[1][1], z: b.rot[1][2] } : { axis: b.rot[0], angle: b.rot[1] }), origin: b.rot[2] || b.p.map((v, i) => v + b.s[i] / 2) } } : {}), faces: {} }));
  for (let i = 0; i < W * W; i++) im.d.set([38, 40, 44, 255], i * 4);
  for (const f of list) { face(im, null, f.x, f.y, f.w, f.h, (b => (b.faces && b.faces[f.d]) || b.m)(f.b), f.d, seed * 97 + f.n * 13 + f.d.length); const k = 16 / W, r = v => Math.round(v * k * 10000) / 10000; el[f.n].faces[f.d] = { uv: [r(f.x), r(f.y), r(f.x + f.w), r(f.y + f.h)], texture: '#0' }; }
  return { im, el: el.filter(e => Object.keys(e.faces).length), W };
}
const DISPLAY = { thirdperson_righthand: { rotation: [75, 45, 0], translation: [0, 2.5, 0], scale: [.375, .375, .375] }, thirdperson_lefthand: { rotation: [75, 45, 0], translation: [0, 2.5, 0], scale: [.375, .375, .375] }, firstperson_righthand: { rotation: [0, 45, 0], scale: [.4, .4, .4] }, firstperson_lefthand: { rotation: [0, 225, 0], scale: [.4, .4, .4] }, ground: { translation: [0, 3, 0], scale: [.25, .25, .25] }, gui: { rotation: [30, 225, 0], scale: [.625, .625, .625] }, fixed: { scale: [.5, .5, .5] } };

const turn = (p, r) => { if (!r) return p; if (!r.axis) return ['x', 'y', 'z'].reduce((q, a) => turn(q, { axis: a, angle: r[a], origin: r.origin }), p); const [x, y, z] = p.map((v, i) => v - r.origin[i]), a = r.angle * Math.PI / 180, c = Math.cos(a), s = Math.sin(a), o = r.origin; return r.axis === 'x' ? [x + o[0], y * c - z * s + o[1], y * s + z * c + o[2]] : r.axis === 'y' ? [x * c + z * s + o[0], y + o[1], -x * s + z * c + o[2]] : [x * c - y * s + o[0], x * s + y * c + o[1], z + o[2]]; };
/** Faces dessinables par view.js. */
function faces(el, im, W) {
  const q = []; for (const e of el) { const [a, b] = [e.from, e.to], P = (i, j, k) => turn([i ? b[0] : a[0], j ? b[1] : a[1], k ? b[2] : a[2]], e.rotation), F = { north: [P(1, 1, 0), P(0, 1, 0), P(0, 0, 0), P(1, 0, 0)], south: [P(0, 1, 1), P(1, 1, 1), P(1, 0, 1), P(0, 0, 1)], west: [P(0, 1, 0), P(0, 1, 1), P(0, 0, 1), P(0, 0, 0)], east: [P(1, 1, 1), P(1, 1, 0), P(1, 0, 0), P(1, 0, 1)], up: [P(0, 1, 0), P(1, 1, 0), P(1, 1, 1), P(0, 1, 1)], down: [P(0, 0, 1), P(1, 0, 1), P(1, 0, 0), P(0, 0, 0)] }; for (const [d, f] of Object.entries(e.faces)) q.push({ v: F[d], uv: f.uv.map(v => v * W / 16), tex: im }); }
  return q;
}
/** Les memes, sans rien ecrire. */
const quads = (boxes, seed) => { const { im, el, W } = build(boxes, seed); return faces(el, im, W); };

/** Modele seul : models/<id>.json (+ .textures) pour MCreator, models/custom/<id>.json pour le jeu. */
function model(id, boxes, seed, tex = id, display = DISPLAY) {
  const { im, el, W } = build(boxes, seed); im.save(mc.abs(`${A}textures/block/${tex}.png`));
  mc.json(`models/${id}.json`, { credit: "Made with the mod's workshop script (tools/atelier)", textures: { 0: tex, particle: tex }, elements: el, display });
  let known = {}; try { known = JSON.parse(mc.read(`models/${id}.json.textures`)).mappings; } catch {} // variantes (on, fault) dont MCreator se sert : on les garde
  mc.json(`models/${id}.json.textures`, { mappings: { ...known, default: { name: 'default', map: { 0: tex, particle: tex } } } });
  mc.json(`${A}models/custom/${id}.json`, { credit: "Made with the mod's workshop script (tools/atelier)", elements: el, display });
  const q = faces(el, im, W);
  BOARD.push([id, render(q, { w: 300, h: 300, yaw: 215, pitch: 24 })]); return { im, q };
}
const blockModel = (file, id, tex = id) => mc.json(`${A}models/block/${file}.json`, { parent: `uranium:custom/${id}`, textures: { all: `uranium:block/${tex}`, particle: `uranium:block/${tex}`, 0: `uranium:block/${tex}` } });
const FACES = [['north', 0], ['east', 90], ['south', 180], ['west', 270]];

/** Bloc sans entite de bloc, oriente vers le joueur (rot) ou non. La logique, s'il y en a, est dans un code verrouille qui le reconnait a son nom. */
function block(name, title, boxes, { reg = mc.snake(name), tab = 'Uraniumcreativetab', p = '~/machines', rot = true, hard = 3.5, resist = 12, light = 0, tip = [], seed = 1, tier = 'IRON', sound = 'METAL', models } = {}) {
  model(reg, boxes, seed); blockModel(reg, reg);
  const cls = name + 'Block', t = JSON.parse(mc.read('elements/CellWorkbench.mod.json')).definition;
  Object.assign(t, { texture: reg, customModelName: `${reg}:default`, rotationMode: rot ? 1 : 0, name: title, specialInformation: { fixedValue: tip }, hardness: hard, resistance: resist, creativeTabs: [`CUSTOM:${tab}`], requiresCorrectTool: true, vanillaToolTier: tier, hasCustomOpacity: true, lightOpacity: 0, luminance: { fixedValue: light }, soundOnStep: sound, hasInventory: false, inventorySize: 0, inventoryInSlotIDs: [], inventoryOutSlotIDs: [], inventoryDropWhenDestroyed: false, transparencyType: 'CUTOUT' });
  const imp = ['world.phys.shapes.VoxelShape', 'world.phys.shapes.Shapes', 'world.phys.shapes.CollisionContext', ...(rot ? ['world.level.block.state.properties.EnumProperty', 'world.level.block.state.StateDefinition'] : []), 'world.level.block.state.BlockState', 'world.level.block.state.BlockBehaviour', ...(rot ? ['world.level.block.*'] : ['world.level.block.SoundType', 'world.level.block.Block']), 'world.level.BlockGetter', ...(rot ? ['world.item.context.BlockPlaceContext'] : []), ...(tip.length ? ['world.item.component.TooltipDisplay', 'world.item.TooltipFlag', 'world.item.ItemStack', 'world.item.Item', 'world.item.BlockItem', 'network.chat.Component'] : []), ...(rot ? ['core.Direction'] : []), 'core.BlockPos'];
  mc.write(`${J}block/${cls}.java`, `package net.mcreator.uranium.block;\n\n${imp.map(i => `import net.minecraft.${i};`).join('\n')}\n${tip.length ? '\nimport net.mcreator.uranium.init.UraniumModBlocks;\n\nimport java.util.function.Consumer;\n' : ''}
public class ${cls} extends Block {
${rot ? '\tpublic static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;\n\n' : ''}	public ${cls}(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.${sound}).strength(${hard}f, ${resist}f)${light ? `.lightLevel(blockstate -> ${light})` : ''}.requiresCorrectToolForDrops().noOcclusion().isRedstoneConductor((bs, br, bp) -> false));
${rot ? '\t\tthis.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));\n' : ''}	}

	@Override
	public boolean propagatesSkylightDown(BlockState state) {
		return true;
	}

	@Override
	public int getLightDampening(BlockState state) {
		return 0;
	}

	@Override
	public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}
${rot ? `
	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext context) {
		BlockState state = super.getStateForPlacement(context);
		if (state == null)
			return null;
		return state.setValue(FACING, context.getHorizontalDirection().getOpposite());
	}

	public BlockState rotate(BlockState state, Rotation rot) {
		return state.setValue(FACING, rot.rotate(state.getValue(FACING)));
	}

	public BlockState mirror(BlockState state, Mirror mirrorIn) {
		return state.rotate(mirrorIn.getRotation(state.getValue(FACING)));
	}
` : ''}${tip.length ? `
	public static class Item extends BlockItem {
		public Item(Item.Properties properties) {
			super(UraniumModBlocks.${UP(reg)}.get(), properties);
		}

		@Override
		public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
			super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
${tip.map((s, i) => `			componentConsumer.accept(Component.translatable("block.uranium.${reg}.description_${i}"));\n`).join('')}		}
	}
` : ''}}
`);
  mc.json(`${A}blockstates/${reg}.json`, { variants: rot ? Object.fromEntries(FACES.map(([f, y]) => [`facing=${f}`, { model: `uranium:block/${reg}`, ...(y ? { y } : {}) }])) : { '': { model: `uranium:block/${reg}` } } });
  common(reg, title, tip, tier);
  mc.element(name, 'block', { reg, path: p, def: t, files: [`${J}block/${cls}.java`, `${A}blockstates/${reg}.json`, `${D}loot_table/blocks/${reg}.json`, `${A}items/${reg}.json`, `${A}models/item/${reg}.json`, `${A}models/block/${reg}.json`] });
  const I = `${J}init/`; mc.line(I + 'UraniumModBlocks.java', `\tpublic static final DeferredBlock<Block> ${UP(reg)};`, /^\tpublic static final DeferredBlock<Block> \w+;/); mc.line(I + 'UraniumModBlocks.java', `\t\t${UP(reg)} = register("${reg}", ${cls}::new);`, /^\t\t[A-Z0-9_]+ = register\(/);
  mc.initItem(reg, tip.length ? `register("${reg}", ${cls}.Item::new)` : `block(UraniumModBlocks.${UP(reg)})`); mc.tabbed(reg, tab, 'Blocks');
}
/** Ce que tout bloc partage : objet, butin, outils, textes. */
function common(reg, title, tip = [], tier = 'IRON') {
  mc.json(`${A}items/${reg}.json`, { model: { type: 'minecraft:model', model: `uranium:item/${reg}` } });
  mc.json(`${A}models/item/${reg}.json`, { parent: `uranium:block/${reg}`, display: { thirdperson: { rotation: [10, -45, 170], translation: [0, 1.5, -2.75], scale: [.375, .375, .375] } } });
  mc.json(`${D}loot_table/blocks/${reg}.json`, { type: 'minecraft:block', random_sequence: `uranium:blocks/${reg}`, pools: [{ rolls: 1, conditions: [{ condition: 'minecraft:survives_explosion' }], entries: [{ type: 'minecraft:item', name: `uranium:${reg}` }] }] });
  for (const f of ['mineable/pickaxe', ...(tier === 'IRON' ? ['needs_iron_tool'] : [])]) { const F = `src/main/resources/data/minecraft/tags/block/${f}.json`, o = JSON.parse(mc.read(F)); if (!o.values.includes(`uranium:${reg}`)) { o.values.push(`uranium:${reg}`); mc.json(F, o); } }
  mc.lang(`block.uranium.${reg}`, title); mc.lang(`item.uranium.${reg}`, title); tip.forEach((s, i) => mc.lang(`block.uranium.${reg}.description_${i}`, s));
}
/** Bloc avec entite : copie d'un bloc de la turbine, deja eprouve. slots : cases, ins : cases d'entree seulement, energy : reserve FE, formed : propriete « formed » (modele « on » quand elle est vraie). */
function cloneBlock(from, name, title, tip, { slots = 0, ins = [], energy, formed, boxes, on, seed = 1, p = '~/machines', tab = 'Uraniumcreativetab' }) {
  const reg = mc.snake(name), src = mc.snake(from), re = t => t.replace(new RegExp(from, 'g'), name).replace(new RegExp(src, 'g'), reg).replace(new RegExp(UP(src), 'g'), UP(reg));
  let b = re(mc.read(`${J}block/${from}Block.java`)).replace(/\r\n/g, '\n'), e = re(mc.read(`${J}block/entity/${from}BlockEntity.java`)).replace(/\r\n/g, '\n');
  b = b.replace(/(\n\t+componentConsumer\.accept\(.*\);)+/, tip.map((s, i) => `\n\t\t\tcomponentConsumer.accept(Component.translatable("block.uranium.${reg}.description_${i}"));`).join(''));
  if (formed) b = b.replace('.requiresCorrectToolForDrops())', '.requiresCorrectToolForDrops().noOcclusion().isRedstoneConductor((bs, br, bp) -> false))').replace('\t@Override\n\tprotected void createBlockStateDefinition', '\t@Override\n\tpublic VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {\n\t\treturn Shapes.empty();\n\t}\n\n\t@Override\n\tprotected void createBlockStateDefinition').replace('import net.minecraft.world.level.block.state.properties.EnumProperty;', 'import net.minecraft.world.phys.shapes.VoxelShape;\nimport net.minecraft.world.phys.shapes.Shapes;\nimport net.minecraft.world.phys.shapes.CollisionContext;\nimport net.minecraft.world.level.block.state.properties.EnumProperty;').replace('import net.minecraft.world.level.Level;', 'import net.minecraft.world.level.Level;\nimport net.minecraft.world.level.BlockGetter;');
  const old = /Component\.literal\("[^"]*"\);\n\t\}\n\n\t@Override\n\tprotected NonNullList/; e = e.replace(/NonNullList\.withSize\(\d+, ItemStack\.EMPTY\)/, `NonNullList.withSize(${slots}, ItemStack.EMPTY)`).replace(old, `Component.literal("${title}");\n\t}\n\n\t@Override\n\tprotected NonNullList`);
  if (slots) e = e.replace(/\t@Override\n\tpublic void preRemoveSideEffects\([^)]*\) \{\n\t\}\n\n/, ''); // le contenu tombe quand on casse le bloc
  if (ins.length) e = e.replace(/(boolean canTakeItemThroughFace\([^)]*\) \{\n)/, (m, h) => h + ins.map(i => `\t\tif (index == ${i})\n\t\t\treturn false;\n`).join('')); // un entonnoir ne reprend pas le combustible
  if (energy) e = e.replace(/new SimpleEnergyHandler\([^)]*\)/, `new SimpleEnergyHandler(${energy}, ${energy}, ${energy}, 0)`);
  mc.write(`${J}block/${name}Block.java`, b); mc.write(`${J}block/entity/${name}BlockEntity.java`, e);
  const t = JSON.parse(mc.read(`elements/${from}.mod.json`)).definition;
  Object.assign(t, { texture: reg, name: title, creativeTabs: [`CUSTOM:${tab}`], specialInformation: { fixedValue: tip }, inventorySize: slots, inventoryDropWhenDestroyed: !!slots, inventoryInSlotIDs: ins, inventoryOutSlotIDs: [], inventoryStackSize: 99, ...(energy ? { energyCapacity: energy, energyMaxReceive: energy, energyMaxExtract: energy } : {}) });
  if (formed) {
    t.customModelName = `${reg}:default`; t.states[0].texture = `${reg}_on`; t.states[0].customModelName = `${reg}:on`; Object.assign(t, { hasTransparency: true, transparencyType: 'CUTOUT' });
    model(reg, on, seed); const lit = require('fs').readFileSync(mc.abs(`${A}textures/block/${reg}.png`)); model(reg, boxes, seed); require('fs').writeFileSync(mc.abs(`${A}textures/block/${reg}_on.png`), lit); // memes cubes, seules les matieres changent
    mc.json(`models/${reg}.json.textures`, { mappings: { default: { name: 'default', map: { 0: reg, particle: reg } }, on: { name: 'on', map: { 0: `${reg}_on`, particle: `${reg}_on` } } } });
    blockModel(reg, reg); blockModel(`${reg}_0`, reg, `${reg}_on`);
    mc.json(`${A}blockstates/${reg}.json`, { variants: Object.fromEntries(FACES.flatMap(([f, y]) => [true, false].map(v => [`facing=${f},formed=${v}`, { model: `uranium:block/${reg}${v ? '_0' : ''}`, ...(y ? { y } : {}) }]))) });
  } else { t.renderType = 2; t.customModelName = `${reg}:default`; model(reg, boxes, seed); blockModel(reg, reg); mc.json(`${A}blockstates/${reg}.json`, { variants: { '': { model: `uranium:block/${reg}` } } }); }
  common(reg, title, tip);
  mc.element(name, 'block', { reg, path: p, def: t, files: [`${J}block/${name}Block.java`, `${J}block/entity/${name}BlockEntity.java`, `${A}blockstates/${reg}.json`, `${D}loot_table/blocks/${reg}.json`, `${A}items/${reg}.json`, `${A}models/item/${reg}.json`, `${A}models/block/${reg}.json`] });
  const I = `${J}init/`; mc.line(I + 'UraniumModBlocks.java', `\tpublic static final DeferredBlock<Block> ${UP(reg)};`, /^\tpublic static final DeferredBlock<Block> \w+;/); mc.line(I + 'UraniumModBlocks.java', `\t\t${UP(reg)} = register("${reg}", ${name}Block::new);`, /^\t\t[A-Z0-9_]+ = register\(/);
  const B = I + 'UraniumModBlockEntities.java'; mc.line(B, `\tpublic static final DeferredHolder<BlockEntityType<?>, BlockEntityType<${name}BlockEntity>> ${UP(reg)} = register("${reg}", UraniumModBlocks.${UP(reg)}, ${name}BlockEntity::new);`, /^\tpublic static final DeferredHolder<BlockEntityType<\?>/); mc.line(B, `\t\tevent.registerBlockEntity(Capabilities.Item.BLOCK, ${UP(reg)}.get(), WorldlyContainerWrapper::new);`, /^\t\tevent\.registerBlockEntity\(/);
  if (energy) mc.line(B, `\t\tevent.registerBlockEntity(Capabilities.Energy.BLOCK, ${UP(reg)}.get(), (blockEntity, side) -> blockEntity.getEnergyStorage());`, /^\t\tevent\.registerBlockEntity\(/);
  mc.initItem(reg, `register("${reg}", ${name}Block.Item::new)`); mc.tabbed(reg, tab, 'Blocks');
}
/** Recette d'etabli en trois lignes, avec son element MCreator. key : { lettre: ['CUSTOM:Steel' ou 'Items.X' ou 'TAG:planks', 'uranium:steel' ou '#minecraft:planks'] } */
function craft(name, reg, rows, key, [outEl, out], n = 1, p = '~/machines') {
  const cells = rows.map(r => r.padEnd(3)).join('').padEnd(9).split(''); // MCreator supprime la recette a la regeneration s'il n'a pas ses 9 cases
  mc.element(name, 'recipe', { reg, path: p, files: [`${D}recipe/${reg}.json`], def: { recipeType: 'Crafting', recipeRetstackSize: n, group: '', unlockingItems: [key[cells.find(c => c !== ' ')][0]], cookingBookCategory: 'MISC', xpReward: 0, cookingTime: 200, craftingBookCategory: 'MISC', recipeShapeless: false, recipeSlots: cells.map(c => c === ' ' ? '' : key[c][0]), recipeReturnStack: outEl, name: reg, namespace: 'mod' } });
  mc.recipe(reg, { type: 'minecraft:crafting_shaped', category: 'misc', pattern: rows, key: Object.fromEntries(Object.entries(key).map(([k, v]) => [k, v[1]])), result: { id: out, count: n } });
}
module.exports = { density: n => { PX = n; }, DISPLAY, cube, block, cloneBlock, model, blockModel, common, craft, build, BOARD, M, FACES, sheet, quads };
