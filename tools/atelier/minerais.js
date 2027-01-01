// Tous les minerais du mod, sauf le thorium, ne sortent plus que dans le Wasteland (demande du 2027-01-01). node tools/atelier/minerais.js   (MCreator FERME). Seulement dans les zones pas encore explorees.
// La porte du Wasteland demande du plomb : le thorium brut, cuit au four, en donne (la vraie chaine du thorium 232 finit en plomb 208).
const mc = require('./mc.js'), { D, R } = mc;
const ORES = ['Leadore', 'Rawuranium', 'RawuraniumDeepslate', 'FluoriteOre', 'DeepslateFluoriteOre', 'ZicronOre', 'Bismuthiniteore', 'BismuthiniteoreDeepslate', 'Monazitesand', 'Oilsand'];
const BIOMES = R.mod_elements.filter(e => e.type === 'biome' && (e.name === 'Sulfuricwasteland' || e.path.includes('wasteland/biomes')));
for (const name of ORES) {
  const e = R.mod_elements.find(x => x.name === name), f = `elements/${name}.mod.json`, o = JSON.parse(mc.read(f)), sand = /sand$/.test(name);
  o.definition.restrictionBiomes = BIOMES.map(b => 'CUSTOM:' + b.name);
  if (sand) o.definition.blocksToReplace = ['Blocks.SAND#0', 'CUSTOM:ScorchedSand']; // le Wasteland n'a pas de sable ordinaire
  mc.json(f, o);
  const b = `${D}neoforge/biome_modifier/${e.registry_name}_biome_modifier.json`, m = JSON.parse(mc.read(b)); m.biomes = BIOMES.map(x => 'uranium:' + x.registry_name); mc.json(b, m);
  if (sand) { const c = `${D}worldgen/configured_feature/${e.registry_name}.json`, g = JSON.parse(mc.read(c)); g.config.targets = ['minecraft:sand', 'uranium:scorched_sand'].map(Name => ({ target: { predicate_type: 'blockstate_match', block_state: { Name } }, state: { Name: 'uranium:' + e.registry_name } })); mc.json(c, g); }
}
// Le sous-sol du Wasteland etait tout en pierre : sans ardoise des abimes, ses minerais n'y sortaient jamais.
{ const f = `${D}dimension/radioactivewasteland.json`, o = JSON.parse(mc.read(f)), s = o.generator.settings.surface_rule.sequence;
  if (!JSON.stringify(s).includes('minecraft:deepslate')) s.push({ type: 'minecraft:condition', if_true: { type: 'minecraft:vertical_gradient', random_name: 'minecraft:deepslate', true_at_and_below: { absolute: 0 }, false_at_and_above: { absolute: 8 } }, then_run: { type: 'minecraft:block', result_state: { Name: 'minecraft:deepslate', Properties: { axis: 'y' } } } });
  mc.json(f, o); }
for (const [kind, type, time] of [['Smelting', 'smelting', 200], ['Blasting', 'blasting', 100]]) {
  const reg = 'lead_from_thorium_' + type; mc.recipe(reg, { type: 'minecraft:' + type, category: 'misc', experience: .7, cookingtime: time, ingredient: 'uranium:rawthorium', result: { id: 'uranium:lingotdeplomb' } });
  mc.element('LeadFromThorium' + kind, 'recipe', { reg, path: R.mod_elements.find(x => x.name === 'Leadore').path, files: [`${D}recipe/${reg}.json`], def: { ...JSON.parse(mc.read(`elements/LeadIngot${kind}.mod.json`)).definition, name: reg, [kind.toLowerCase() + 'InputStack']: 'CUSTOM:Rawthorium' } });
}
mc.save();
