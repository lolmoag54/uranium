// Pompes et petrole (2026-12-29, demande de Paul) : station de pompage, pompe a petrole, pipeline, prospecteur, petrole brut (fluide et seau), gisements.
// node tools/atelier/pompes.js [planche.png]   (MCreator FERME, puis structures.js). Grands modeles : structures.js ; regles : UraniumMultiblocks.Kind ; logique : UraniumOil.java ; ecrans : UraniumConsoles.java.
const mc = require('./mc.js'), { cube: c, block, cloneBlock, BOARD, M, sheet } = require('./blocks.js'), { hex, mul, mix, clamp, vn, Img } = require('./art.js'), { Icon, ramp } = require('./objets.js'), { A, D, J } = mc;
const P = '~/machines/multiblocs', TAB = 'Uraniumcreativetab', T = { thin: true }, paint = M.paint, orange = paint('#c8641e', .3), red = paint('#b5281e', .16);
const casing = tint => (x, y, w, h, s) => { const e = Math.min(x, y, w - 1 - x, h - 1 - y), base = paint(tint, .3)(x, y, 999, 999, s), bolt = (x % (w - 7) === 3 || x === w - 4) && (y % (h - 7) === 3 || y === h - 4); return bolt ? [...hex('#b7bec4'), 0] : e < 7 ? [...mul(base, e === 6 ? .5 : 1.18), 0] : e === 7 ? [...mul(base, .62), 0] : e === 8 ? [...mul(base, 1.25), 0] : [...mul(base, .88), 0]; };
// ------------------------------------------------------------------ pieces
block('DrillPipe', 'Drill Pipe', [c(5, 0, 5, 6, 16, 6, M.steel), ...[[4, 8], [6, 4]].map(([a, w]) => c(a, 0, a === 4 ? 6 : 4, a === 4 ? 8 : 4, 16, a === 4 ? 4 : 8, M.steel)), c(3, 0, 3, 10, 2.4, 10, M.gun), c(3, 13.6, 3, 10, 2.4, 10, M.gun), c(3.6, 6.6, 3.6, 8.8, 2.8, 8.8, red, T)], { rot: false, p: P, tab: TAB, seed: 111, hard: 4, tip: ['Two in a column at the back of the Pumpjack, above an oil field.'] });
block('WalkingBeam', 'Walking Beam', [c(0, 2, 5, 16, 2, 6, orange), c(0, 12, 5, 16, 2, 6, orange), c(0, 4, 7, 16, 8, 2, orange), ...[1, 7, 13].map(x => c(x, 4, 5.4, 2, 8, 5.2, paint('#574e47', .34))), ...[3.4, 11].flatMap(x => [c(x, 2.6, 4.4, 1.4, 1.4, 7.2, M.brass, T), c(x, 12.2, 4.4, 1.4, 1.4, 7.2, M.brass, T)])], { p: P, tab: TAB, seed: 112, hard: 4, tip: ['Five in a line on top of the Pumpjack.'] });
block('OilPipeline', 'Oil Pipeline', [c(2.6, 2.6, 2.6, 10.8, 10.8, 10.8, paint('#4a4038', .3)), ...[[1.6, 0], [1.6, 13]].map(([a, y]) => c(a, y, a, 12.8, 3, 12.8, M.gun)), ...[0, 13].flatMap(z => [c(1.6, 1.6, z, 12.8, 12.8, 3, M.gun), c(z, 1.6, 1.6, 3, 12.8, 12.8, M.gun)]), ...[[4, 0], [4, 15.6]].map(([a, y]) => c(a, y, a, 8, .4, 8, paint('#1c1814', .1), T)), ...[-.02, 15.62].flatMap(z => [c(4, 4, z, 8, 8, .4, paint('#1c1814', .1), T), c(z, 4, 4, .4, 8, 8, paint('#1c1814', .1), T)]), c(2.2, 7, 2.2, 11.6, 2, 11.6, M.hazard, T)], { rot: false, p: P, tab: TAB, seed: 113, tip: ['Carries crude oil from a pumpjack to refineries and oil generators.', 'Up to 256 in a line. It connects to every side by itself.'] });

// ------------------------------------------------------------------ pupitres
const panel = (color, tint, lit) => [c(0, 0, 1, 16, 16, 15, casing(tint)), c(0, 0, 0, 16, 2, 1, M.dark), c(0, 14, 0, 16, 2, 1, M.dark), c(0, 2, 0, 2, 12, 1, M.dark), c(14, 2, 0, 2, 12, 1, M.dark), c(3, 7.6, .5, 10, 5.4, .5, lit ? M.glow(color) : M.gun, { ...T, faces: { up: M.gun, down: M.gun, east: M.gun, west: M.gun } }), c(4, 8.8, .3, 5, .7, .3, lit ? M.glow('#ffffff') : M.dark, T), c(4, 10.4, .3, 7, .7, .3, lit ? M.glow('#ffffff') : M.dark, T), c(3, 3, .5, 6, 3.4, .5, lit ? M.lamps([color, '#ffd23c', '#7dff5a']) : M.lamps(['#3a3f46', '#2a2d32']), T), c(10, 3, .3, 3, 3.4, .7, M.hazard, T), c(2, 6.8, .7, 12, .5, .3, M.brass, T)];
const SEEN = 'Right-click: shows what is missing.';
for (const [name, title, color, tint, seed, slots, tip] of [
  ['WaterPumpController', 'Pumping Station Controller', '#4fb4ff', '#2f5a86', 114, 1, ['Pumping Station, 5 wide x 3 high x 3 deep: center of the front face.', SEEN, 'Fills every coolant pipe that touches it, up to 400 mB per tick.']],
  ['OilPumpController', 'Pumpjack Controller', '#ffb347', '#7a4a24', 115, 2, ['Pumpjack, 3 wide x 5 high x 7 deep: center of the front face, second block up.', SEEN, 'Stands on an oil field. Find one with a Seismic Prospector.']],
]) {
  cloneBlock('TurbineController', name, title, tip, { slots, ins: [0], formed: true, boxes: panel(color, tint, false), on: panel(color, tint, true), seed, p: P, tab: TAB });
  // pompe a petrole : un seau vide entre par la case 0, le seau plein sort par la case 1 ; station : aucune case ne sert
  const f = `elements/${name}.mod.json`, o = JSON.parse(mc.read(f)); o.definition.inventoryOutSlotIDs = slots === 2 ? [1] : [0]; if (slots === 1) o.definition.inventoryInSlotIDs = []; mc.json(f, o);
  const j = `${J}block/entity/${name}BlockEntity.java`; let t = mc.read(j).replace(/\r\n/g, '\n'), n = 0;
  t = t.replace(/(boolean canPlaceItem\([^)]*\) \{\n)/, (m, h) => { n++; return h + `\t\tif (index == ${slots - 1})\n\t\t\treturn false;\n`; }); if (!n) throw new Error('canPlaceItem introuvable ' + name); mc.write(j, t);
}

// ------------------------------------------------------------------ petrole brut : textures animees (8 images), fluide, bloc, seau
const oily = (x, y, k, n) => { const a = k / 8 * Math.PI * 2, W = 16 / 4, u = x / 4, v = y / 4, per = (i, j, s) => { const w = (p, q) => vn(p + 40, q + 40, s); const fx = (u % W) / W, fy = (v % W) / W; return (w(u + i, v + j) * (1 - fx) + w(u + i - W, v + j) * fx) * (1 - fy) + (w(u + i, v + j - W) * (1 - fx) + w(u + i - W, v + j - W) * fx) * fy; }, q = per(Math.cos(a) * .6, Math.sin(a) * .6, n), r = per(Math.sin(a) * .5, Math.cos(a) * .5, n + 7); let col = mix(hex('#0d0a08'), hex('#2e2116'), clamp(q * 1.5 - .25)); if (r > .6) col = mix(col, hex('#6b4a22'), clamp((r - .6) * 3)); if (r > .74 && q > .5) col = mix(col, hex('#5a5a86'), .5); return col; };
{ const s = new Img(16, 128), f = new Img(32, 256); for (let k = 0; k < 8; k++) { for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) s.set(x, k * 16 + y, oily(x, y, k, 3)); for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) f.set(x, k * 32 + y, oily(x % 16, (((y - k * 4) % 32 + 32) % 32) % 16, 0, 3)); }
  s.save(mc.abs(`${A}textures/block/crude_oil_still.png`)); f.save(mc.abs(`${A}textures/block/crude_oil_flow.png`)); mc.json(`${A}textures/block/crude_oil_still.png.mcmeta`, { animation: { frametime: 9, interpolate: true } }); mc.json(`${A}textures/block/crude_oil_flow.png.mcmeta`, { animation: { frametime: 6 } }); const b = new Img(64, 32); for (let y = 0; y < 32; y++) for (let x = 0; x < 64; x++) b.set(x, y, x < 32 ? s.get(x % 16, y % 16) : f.get(x - 32, y)); BOARD.push(['crude oil', b]); }
const own = t => t.replace(/\r\n/g, '\n').replace(/Sulfuricacid(?=[A-Z]|\b)/g, 'CrudeOil').replace(/SULFURICACID/g, 'CRUDE_OIL').replace(/sulfuricacid/g, 'crude_oil'), copy = (f, more = t => t) => { const g = f.replace('Sulfuricacid', 'CrudeOil').replace('sulfuricacid', 'crude_oil'); mc.write(g, more(own(mc.read(f)))); return g; };
const must = (t, a, b) => { if (!t.includes(a)) throw new Error('repere absent : ' + a); return t.replace(a, b); };
const files = [
  copy(`${J}fluid/types/SulfuricacidFluidType.java`, t => must(must(must(t, '.canExtinguish(true)', '.canExtinguish(false)'), '.canHydrate(true)', '.canHydrate(false)'), '.motionScale(0.007D)', '.motionScale(0.0021D).density(3000).viscosity(6000)')),
  copy(`${J}fluid/SulfuricacidFluid.java`, t => must(must(t, 'import org.apache.logging.log4j.core.util.Source;\n\n', ''), '.slopeFindDistance(5)', '.tickRate(20).levelDecreasePerBlock(2).slopeFindDistance(3)')),
  copy(`${A}blockstates/sulfuricacid.json`), copy(`${A}items/sulfuricacid_bucket.json`),
  copy(`${J}block/SulfuricacidBlock.java`, t => must(t, 'MapColor.WATER', 'MapColor.COLOR_BLACK')),
  copy(`${A}models/block/sulfuricacid.json`, t => t.replace(/water_still/g, 'crude_oil_still')),
  copy(`${J}client/fluid/SulfuricacidFluidExtension.java`, t => must(must(t, 'block/water_still', 'block/crude_oil_still'), 'block/water_flow', 'block/crude_oil_flow')),
  copy(`${J}item/SulfuricacidItem.java`),
];
{ const t = JSON.parse(mc.read('elements/Sulfuricacid.mod.json')).definition; Object.assign(t, { name: 'Crude Oil', bucketName: 'Crude Oil Bucket', textureStill: 'crude_oil_still', textureFlowing: 'crude_oil_flow', flowRate: 20, levelDecrease: 2, slopeFindDistance: 3, flowStrength: .3, density: 3000, viscosity: 6000, colorOnMap: 'COLOR_BLACK' });
  mc.element('CrudeOil', 'fluid', { reg: 'crude_oil', path: '~/minerais/plastic', def: t, files, locked: true }); }
const I = `${J}init/`, own1 = (f, text, after) => mc.line(I + f, text, after);
own1('UraniumModBlocks.java', '\tpublic static final DeferredBlock<Block> CRUDE_OIL;', /^\tpublic static final DeferredBlock<Block> \w+;/); own1('UraniumModBlocks.java', '\t\tCRUDE_OIL = register("crude_oil", CrudeOilBlock::new);', /^\t\t[A-Z0-9_]+ = register\(/);
own1('UraniumModFluidTypes.java', '\tpublic static final DeferredHolder<FluidType, FluidType> CRUDE_OIL_TYPE = REGISTRY.register("crude_oil", CrudeOilFluidType::new);', /SULFURICACID_TYPE = /); own1('UraniumModFluidTypes.java', 'import net.mcreator.uranium.fluid.types.CrudeOilFluidType;', /types\.SulfuricacidFluidType;/);
own1('UraniumModFluids.java', '\tpublic static final DeferredHolder<Fluid, FlowingFluid> CRUDE_OIL = REGISTRY.register("crude_oil", CrudeOilFluid.Source::new);', / FLOWING_SULFURICACID = /); own1('UraniumModFluids.java', '\tpublic static final DeferredHolder<Fluid, FlowingFluid> FLOWING_CRUDE_OIL = REGISTRY.register("flowing_crude_oil", CrudeOilFluid.Flowing::new);', / CRUDE_OIL = /); own1('UraniumModFluids.java', 'import net.mcreator.uranium.fluid.CrudeOilFluid;', /fluid\.SulfuricacidFluid;/);
mc.initItem('crude_oil_bucket', 'register("crude_oil_bucket", CrudeOilItem::new)'); mc.tabbed('crude_oil_bucket', TAB);
{ const f = I + 'UraniumModItems.java', t = mc.read(f); if (!t.includes('CRUDE_OIL_BUCKET.get());')) mc.write(f, must(t, 'SULFURICACID_BUCKET.get());', 'SULFURICACID_BUCKET.get(), CRUDE_OIL_BUCKET.get());')); }
mc.lang('block.uranium.crude_oil', 'Crude Oil'); mc.lang('item.uranium.crude_oil_bucket', 'Crude Oil Bucket'); mc.lang('fluid_type.uranium.crude_oil', 'Crude Oil');
{ const f = 'src/main/resources/data/minecraft/tags/block/replaceable.json', o = JSON.parse(mc.read(f)); if (!o.values.includes('uranium:crude_oil')) { o.values.push('uranium:crude_oil'); mc.json(f, o); } }

// ------------------------------------------------------------------ prospecteur : boitier jaune, antenne, ecran a ondes
{ const k = new Icon(116), y = ramp('#c99a2e'), d = ramp('#3c424b'), s = ramp('#8b949d'); k.rect(3, 5, 10, 9, y, (a, b) => 4.8 - (a + b - 8) * .2).rect(4, 6, 8, 4, d, 1).line(11, 1, 11, 4, s[4]).line(10, 1, 12, 1, s[3]).glow('#7dff5a', [4, 8], [5, 7], [6, 8], [7, 9], [8, 6], [9, 8], [10, 8], [11, 8]).dots('#d8402a', [5, 12], [6, 12]).dots(d[2], [8, 12], [9, 12], [10, 12]).dots(s[5], [11, 12]); const im = k.done(); im.save(mc.abs(`${A}textures/item/seismic_prospector.png`)); BOARD.push(['seismic_prospector', im]);
  mc.item('SeismicProspector', 'Seismic Prospector', { p: '~/minerais/plastic', tab: TAB, stack: 1, tip: ['Right-click: finds the nearest oil field, within 400 blocks.', 'Shows how far it is and how much is left.'] }); }

// ------------------------------------------------------------------ gisements (UraniumOil.Field)
mc.json(`${D}worldgen/configured_feature/oil_field.json`, { type: 'uranium:oil_field', config: {} }); mc.json(`${D}worldgen/placed_feature/oil_field.json`, { feature: 'uranium:oil_field', placement: [] });
mc.json(`${D}neoforge/biome_modifier/oil_field.json`, { type: 'neoforge:add_features', biomes: { type: 'neoforge:any' }, features: 'uranium:oil_field', step: 'fluid_springs' });

const at = mc.R.mod_elements.find(e => e.name === 'UraniumMultiblocks').path;
mc.element('UraniumOil', 'code', { reg: 'uranium_oil', locked: true, path: at, files: [`${J}UraniumOil.java`, `${D}worldgen/configured_feature/oil_field.json`, `${D}worldgen/placed_feature/oil_field.json`, `${D}neoforge/biome_modifier/oil_field.json`] });
mc.element('UraniumConsoles', 'code', { reg: 'uranium_consoles', locked: true, path: at, files: [`${J}UraniumConsoles.java`] });
mc.save();
if (process.argv[2]) sheet(BOARD, process.argv[2], { cols: 4, cell: 300 });
