// Declare des elements MCreator depuis un script : registre, dossiers, langue, fichiers init. MCreator doit etre FERME.
// Tout est idempotent : relancer un script remplace ses propres entrees. Appeler save() a la fin.
const fs = require('fs'), path = require('path');
const ROOT = path.resolve(__dirname, '../..').replace(/\\/g, '/'), REG = ROOT + '/uranium.mcreator', J = 'src/main/java/net/mcreator/uranium/', A = 'src/main/resources/assets/uranium/', D = 'src/main/resources/data/uranium/';
const abs = f => ROOT + '/' + f, read = f => fs.readFileSync(abs(f), 'utf8');
const write = (f, s) => { fs.mkdirSync(path.dirname(abs(f)), { recursive: true }); fs.writeFileSync(abs(f), s); };
const json = (f, o) => write(f, JSON.stringify(o, null, 2));
const raw = fs.readFileSync(REG, 'utf8'), R = JSON.parse(raw), NL = raw.includes('\r\n') ? '\r\n' : '\n';
/** meme ecriture que MCreator (Gson echappe ces caracteres) */
const text = () => JSON.stringify(R, null, 2).replace(/['<>&=]/g, c => '\\u00' + c.charCodeAt(0).toString(16)).split('\n').join(NL);
const snake = s => s.replace(/([a-z0-9])([A-Z])/g, '$1_$2').toLowerCase(), UP = s => s.toUpperCase();

function element(name, type, { reg = snake(name), files = [], path: p = '~/', meta = {}, def, fv = 89, locked = false } = {}) {
  const e = { name, type, compiles: true, locked_code: locked, registry_name: reg, metadata: { files, ...meta }, path: p }, i = R.mod_elements.findIndex(x => x.name === name);
  if (i >= 0) R.mod_elements[i] = e; else R.mod_elements.unshift(e);
  if (def) json(`elements/${name}.mod.json`, { _fv: fv, _type: type, definition: def });
  // hors de tab_element_order, MCreator retire l'objet de l'onglet a sa prochaine regeneration
  if (def && def.creativeTabs) for (const [k, l] of Object.entries(R.tab_element_order)) { const i = l.indexOf(name), want = def.creativeTabs.includes(k); if (want && i < 0) l.push(name); else if (!want && i >= 0) l.splice(i, 1); }
  folder(p);
}
function folder(p) { let f = R.foldersRoot; for (const n of p.replace(/^~\/?/, '').split('/').filter(Boolean)) { let c = f.children.find(x => x.name === n); if (!c) f.children.push(c = { name: n, children: [] }); f = c; } }
const LANG = {};
/** Le mod n'existe qu'en anglais (demande de Frivolus, 2026-12-28) : un troisieme texte, francais, est ignore. */
function lang(k, v) { R.language_map.en_us[k] = v; LANG[k] = v; }
/** Ajoute une ligne apres la derniere ligne qui contient « after » (une seule fois). */
function line(file, text, after) {
  let t = read(file); const nl = t.includes('\r\n') ? '\r\n' : '\n', ls = t.split(/\r?\n/);
  if (ls.some(l => l.trim() === text.trim()) || text.trim().endsWith(';') && t.replace(/\s+/g, ' ').includes(text.trim())) return; // MCreator coupe les lignes longues
  let i = -1; ls.forEach((l, n) => { if (after.test(l)) i = n; });
  if (i < 0) throw new Error(`repere introuvable dans ${file} : ${after}`);
  ls.splice(i + 1, 0, text); write(file, ls.join(nl));
}
const procedure = (name, xml, p, java) => { write(`${J}procedures/${name}Procedure.java`, java); element(name, 'procedure', { files: [`${J}procedures/${name}Procedure.java`], path: p, meta: { dependencies: [{ name: 'entity', type: 'entity' }], return_type: 'logic' }, def: { procedurexml: xml, skipDependencyNullCheck: false } }); };

/** Objet simple : element, classe, modele, langue, onglet. */
function item(name, title, { reg = snake(name), tab = 'Uraniumcreativetab', p = '~/minerais', rarity = 'COMMON', stack = 64, tip = [], glow = false, fire = false, food } = {}) { // food : { n: faim, sat, always, drink, rest: [nom MCreator, constante Items] }
  const t = JSON.parse(read('elements/Steel.mod.json')).definition, cls = name + 'Item', esc = s => s.replace(/"/g, '\\"');
  Object.assign(t, { texture: reg, name: title, rarity, stackSize: stack, creativeTabs: [`CUSTOM:${tab}`], specialInformation: { fixedValue: tip }, glowCondition: { fixedValue: glow }, immuneToFire: fire, ...(food ? { isFood: true, nutritionalValue: food.n, saturation: food.sat, isAlwaysEdible: !!food.always, eatResultItem: food.rest ? food.rest[0] : '', animation: food.drink ? 'drink' : 'eat' } : {}) });
  const props = (rarity !== 'COMMON' ? `.rarity(Rarity.${rarity})` : '') + (stack !== 64 ? `.stacksTo(${stack})` : '') + (fire ? '.fireResistant()' : '') + (food ? `.food((new FoodProperties.Builder()).nutrition(${food.n}).saturationModifier(${food.sat}f)${food.always ? '.alwaysEdible()' : ''}.build()${food.drink ? ', Consumables.DEFAULT_DRINK' : ''})${food.rest ? `.usingConvertsTo(Items.${food.rest[1]})` : ''}` : '');
  const imp = [food && 'import net.minecraft.world.food.FoodProperties;', food && food.drink && 'import net.minecraft.world.item.component.Consumables;', food && food.rest && 'import net.minecraft.world.item.Items;', tip.length && 'import net.minecraft.world.item.component.TooltipDisplay;', 'import net.minecraft.world.item.Item;', rarity !== 'COMMON' && 'import net.minecraft.world.item.Rarity;', tip.length && 'import net.minecraft.world.item.TooltipFlag;', (tip.length || glow) && 'import net.minecraft.world.item.ItemStack;', tip.length && 'import net.minecraft.network.chat.Component;'].filter(Boolean);
  write(`${J}item/${cls}.java`, `package net.mcreator.uranium.item;\n\n${imp.join('\n')}\n${tip.length ? '\nimport java.util.function.Consumer;\n' : ''}\npublic class ${cls} extends Item {\n\tpublic ${cls}(Item.Properties properties) {\n\t\tsuper(properties${props});\n\t}\n${tip.length ? `\n\t@Override\n\tpublic void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {\n\t\tsuper.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);\n${tip.map((s, i) => `\t\tcomponentConsumer.accept(Component.translatable("item.uranium.${reg}.description_${i}"));\n`).join('')}\t}\n` : ''}${glow ? '\n\t@Override\n\tpublic boolean isFoil(ItemStack itemstack) {\n\t\treturn true;\n\t}\n' : ''}}`);
  json(`${A}items/${reg}.json`, { model: { type: 'minecraft:model', model: `uranium:item/${reg}` } });
  json(`${A}models/item/${reg}.json`, { parent: 'item/generated', textures: { layer0: `uranium:item/${reg}` } });
  element(name, 'item', { reg, files: [`${A}items/${reg}.json`, `${J}item/${cls}.java`, `${A}models/item/${reg}.json`], path: p, def: t });
  lang(`item.uranium.${reg}`, title); tip.forEach((s, i) => lang(`item.uranium.${reg}.description_${i}`, s));
  initItem(reg, `register("${reg}", ${cls}::new)`); tabbed(reg, tab);
}
function initItem(reg, expr) {
  line(`${J}init/UraniumModItems.java`, `\tpublic static final DeferredItem<Item> ${UP(reg)};`, /^\tpublic static final DeferredItem<Item> \w+;/);
  line(`${J}init/UraniumModItems.java`, `\t\t${UP(reg)} = ${expr};`, /^\t\t[A-Z0-9_]+ = (register|block|doubleBlock)\(/);
}
/** Met l'objet dans un onglet : le bloc displayItems de cet onglet dans UraniumModTabs. */
function tabbed(reg, tab, kind = 'Items') {
  const f = `${J}init/UraniumModTabs.java`; let t = read(f); const want = `tabData.accept(UraniumMod${kind}.${UP(reg)}.get()`;
  if (t.includes(want)) return;
  const i = t.indexOf(` ${UP(snake(tab).replace(/_/g, ''))} = REGISTRY.register(`), k = i < 0 ? -1 : t.indexOf('\t\t\t})', i);
  if (k < 0) throw new Error('onglet introuvable ' + tab);
  const nl = t.includes('\r\n') ? '\r\n' : '\n';
  write(f, t.slice(0, k) + `\t\t\t\t${want}${kind === 'Blocks' ? '.asItem()' : ''});` + nl + t.slice(k));
}
function recipe(id, o) { json(`${D}recipe/${id}.json`, o); }
function save() {
  for (const [l, t] of [['en_us', LANG]]) if (Object.keys(t).length) { const f = `${A}lang/${l}.json`, o = fs.existsSync(abs(f)) ? JSON.parse(read(f)) : {}; Object.assign(o, t); json(f, o); }
  const bak = REG + '.bak_chantiers'; if (!fs.existsSync(bak)) fs.copyFileSync(REG, bak);
  const names = R.mod_elements.map(e => e.name), dup = names.filter((n, i) => names.indexOf(n) !== i); if (dup.length) throw new Error('doublons ' + dup);
  fs.writeFileSync(REG, text());
  console.log('registre enregistre :', names.length, 'elements');
}
module.exports = { ROOT, J, A, D, R, abs, read, write, json, element, folder, lang, line, procedure, item, initItem, tabbed, recipe, save, snake, UP };
if (require.main === module) console.log('reformatage identique :', text() === raw.replace(/\r?\n$/, ''), '/ fins de ligne', NL.length === 2 ? 'CRLF' : 'LF');
