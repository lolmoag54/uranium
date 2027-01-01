// Ce qui bloquait une partie en survie (2026-12-27, trouve par audit_arbre.js) : minerais jamais generes, plomb sans cuisson, electronique reservee a un palier plus tardif.
// node tools/atelier/survie.js   (MCreator FERME). Minerais : memes fichiers que ceux que MCreator ecrit pour le thorium, reglages dans ORES ; seulement dans les zones pas encore explorees.
const mc = require('./mc.js'), { craft } = require('./blocks.js'), { D, R } = mc;
// element : [filons par troncon, taille, hauteur min, max, forme, pierre remplacee, ce qui tombe]
const ORES = {
  Leadore: [10, 9, -16, 72, 'TRIANGLE', 'stone'], Rawuranium: [6, 6, 0, 56, 'UNIFORM', 'stone'], RawuraniumDeepslate: [5, 6, -64, 0, 'UNIFORM', 'deepslate'],
  FluoriteOre: [6, 7, 0, 60, 'UNIFORM', 'stone', 'Fluoride'], DeepslateFluoriteOre: [4, 7, -64, 0, 'UNIFORM', 'deepslate', 'Fluoride'], ZicronOre: [6, 6, 0, 56, 'UNIFORM', 'stone', 'Zicron'],
};
for (const [name, [count, size, min, max, shape, rock, drop]] of Object.entries(ORES)) {
  const e = R.mod_elements.find(x => x.name === name), reg = e.registry_name, f = `elements/${name}.mod.json`, o = JSON.parse(mc.read(f));
  Object.assign(o.definition, { generateFeature: true, restrictionBiomes: [], blocksToReplace: [`TAG:${rock}_ore_replaceables`], generationShape: shape, frequencyPerChunks: count, frequencyOnChunk: size, minGenerateHeight: min, maxGenerateHeight: max, ...(drop ? { customDrop: 'CUSTOM:' + drop } : {}) }); mc.json(f, o);
  const c = `${D}worldgen/configured_feature/${reg}.json`, p = `${D}worldgen/placed_feature/${reg}.json`, b = `${D}neoforge/biome_modifier/${reg}_biome_modifier.json`;
  mc.json(c, { type: 'minecraft:ore', config: { size, discard_chance_on_air_exposure: 0, targets: [{ target: { predicate_type: 'tag_match', tag: `${rock}_ore_replaceables` }, state: { Name: 'uranium:' + reg } }] } });
  mc.json(p, { feature: 'uranium:' + reg, placement: [{ type: 'minecraft:count', count }, { type: 'minecraft:in_square' }, { type: 'minecraft:height_range', height: { type: shape === 'TRIANGLE' ? 'minecraft:trapezoid' : 'minecraft:uniform', min_inclusive: { absolute: min }, max_inclusive: { absolute: max } } }, { type: 'minecraft:biome' }] });
  mc.json(b, { type: 'neoforge:add_features', biomes: { type: 'neoforge:any' }, features: 'uranium:' + reg, step: 'underground_ores' });
  for (const x of [c, p, b]) if (!e.metadata.files.includes(x)) e.metadata.files.push(x);
  if (drop) { const l = `${D}loot_table/blocks/${reg}.json`, t = JSON.parse(mc.read(l)); t.pools[0].entries[0].name = 'uranium:' + drop.toLowerCase(); mc.json(l, t); }
}
// minerai de plomb -> lingot : il manquait
for (const [kind, type, time] of [['Smelting', 'smelting', 200], ['Blasting', 'blasting', 100]]) {
  const reg = 'lead_ingot_' + type; mc.recipe(reg, { type: 'minecraft:' + type, category: 'misc', experience: .7, cookingtime: time, ingredient: 'uranium:leadore', result: { id: 'uranium:lingotdeplomb' } });
  mc.element('LeadIngot' + kind, 'recipe', { reg, path: R.mod_elements.find(x => x.name === 'Leadore').path, files: [`${D}recipe/${reg}.json`], def: { recipeType: kind, recipeRetstackSize: 1, group: '', unlockingItems: [], cookingBookCategory: 'MISC', xpReward: .7, cookingTime: time, craftingBookCategory: 'MISC', recipeShapeless: false, [kind.toLowerCase() + 'InputStack']: 'CUSTOM:Leadore', [kind.toLowerCase() + 'ReturnStack']: 'CUSTOM:Lingotdeplomb', name: reg, namespace: 'mod' } });
}
// Electronique : le circuit et le condensateur demandaient du plastique (palier 4) alors que la centrifugeuse et le panneau solaire (palier 3) en ont besoin. Papier bakelise et papier dielectrique, comme les vrais.
for (const f of ['comp_circuit_board', 'comp_capacitor']) { const o = JSON.parse(mc.read(`${D}recipe/${f}.json`)); o.key.P = 'minecraft:paper'; mc.recipe(f, o); }
// Silicium : seulement dans l'unite industrielle (palier 5), alors que le processeur (palier 3) en demande. Le quartz reduit au haut fourneau en donne aussi.
mc.recipe('silicon_blasting', { type: 'minecraft:blasting', category: 'misc', experience: .4, cookingtime: 200, ingredient: 'minecraft:quartz', result: { id: 'uranium:silicon' } });
mc.element('SiliconBlasting', 'recipe', { reg: 'silicon_blasting', path: '~/computing', files: [`${D}recipe/silicon_blasting.json`], def: { recipeType: 'Blasting', recipeRetstackSize: 1, group: '', unlockingItems: [], cookingBookCategory: 'MISC', xpReward: .4, cookingTime: 200, craftingBookCategory: 'MISC', recipeShapeless: false, blastingInputStack: 'Items.QUARTZ', blastingReturnStack: 'CUSTOM:Silicon', name: 'silicon_blasting', namespace: 'mod' } });
// Outil de gravure et silicium grave n'avaient aucune recette.
const el = (e, r) => ['CUSTOM:' + e, 'uranium:' + r], K = { D: ['Items.DIAMOND', 'minecraft:diamond'], S: el('Steel', 'steel'), t: ['Items.STICK', 'minecraft:stick'], E: el('Engravingtool', 'engravingtool'), i: el('Silicon', 'silicon'), r: ['Items.REDSTONE', 'minecraft:redstone'] };
craft('EngravingtoolRecipe', 'engravingtool_recipe', ['  D', ' S ', 't  '], { D: K.D, S: K.S, t: K.t }, K.E, 1, '~/computing');
craft('EngravedsiliconRecipe', 'engravedsilicon_recipe', [' E ', 'iri', ' i '], { E: K.E, i: K.i, r: K.r }, el('Engravedsilicon', 'engravedsilicon'), 3, '~/computing');
// Allumeur du portail du Wasteland : aucune recette, donc ni base de cristalliseur ni palier du polonium.
craft('WastelandIgniterRecipe', 'wasteland_igniter_recipe', [' P ', 'UFU', ' P '], { P: el('Penchblende', 'penchblende'), U: el('Enricheduranium', 'enricheduranium'), F: ['Items.FLINT_AND_STEEL', 'minecraft:flint_and_steel'] }, el('Radioactivewasteland', 'radioactivewasteland'), 1, '~/');
mc.save();
require('child_process').execFileSync(process.execPath, [require('path').join(__dirname, 'minerais.js')], { stdio: 'inherit' }); // puis remet les minerais dans le Wasteland
