// Stats des armures et des outils : LA source (demande de Paul du 2026-12-26, remplace le bareme du 2026-12-24). MCreator ferme.
// node tools/atelier/equilibrage.js [tableau.md]   A relancer apres radium.js ou ylem.js, qui recopient des outils existants.
// Repere netherite : epee 8 (1,6/s), pioche 9 de vitesse, 2031 d'usure, armure 3/8/6/3, robustesse 3, recul 0,1, usure x37, enchantement 15.
// A savoir : le jeu plafonne l'armure a 30, la robustesse a 20 et le recul a 1. Au-dela, la difference vient des effets d'ensemble (UraniumArmorSets.java).
const fs = require('fs'), mc = require('./mc.js'), { J, D, R } = mc, OUT = [];
const num = (s, k) => { const m = s.match(new RegExp(`"${k}":\\s*(-?[\\d.]+)`)); return m ? +m[1] : null; };
function patch(file, pairs) { let s = mc.read(file); for (const [re, to] of pairs) { if (!re.test(s)) throw new Error(`${file} : ${re} introuvable`); s = s.replace(re, to); } mc.write(file, s); }
const fl = v => String(v) + 'f';

// ------------------------------------------------------------------ outils : [degats, vitesse d'attaque] ; efficacite, usure, enchantement
// Outils du mod : multiples de la netherite (epee 8, hache 10, pioche 6, pelle 6,5). La houe reste un outil de jardin.
const KIT = { Uranium: [3.3, 30, 6700, 50], Radium: [3.6, 33, 7400, 55], Polonium: [4.0, 36, 8100, 60], Plutonium: [4.4, 39, 8900, 65] }, SWORD = { Uranium: 27, Radium: 29, Polonium: 32, Plutonium: 35 }, SPEED = { Sword: 1.6, Axe: 1, Pickaxe: 1.2, Shovel: 1, Hoe: 4 }, half = v => Math.round(v * 2) / 2;
const TOOLS = Object.entries(KIT).flatMap(([n, [k, eff, dur, ench]]) => Object.entries(SPEED).map(([t, spd]) => [n + t, t === 'Sword' ? SWORD[n] : t === 'Axe' ? half(10 * k) : t === 'Pickaxe' ? half(6 * k) : t === 'Shovel' ? half(6.5 * k) : 3, spd, eff, dur, ench]));
// Lames de boss : 5x (Donar, Vaelkor), 5,5x (Vesper, Orlogar), 6x (Rufus, Uriel) ; les lentes frappent plus fort. Axis (Ylem, dernier boss) reste au-dessus de toutes.
TOOLS.push(['DonarHammer', 48, 1.0, 45, 10200, 75], ['VaelkorGreatsword', 46, 1.3, 45, 10200, 75], ['PolymerMaul', 58, 0.9, 47, 10600, 78], ['VesperNeedle', 40, 2.2, 50, 11200, 82], ['MinuteHand', 46, 1.4, 50, 11200, 82], ['SlotinScrewdriver', 47, 1.5, 54, 12200, 90], ['FiatLux', 48, 1.6, 54, 12200, 90], ['AxisBlade', 52, 1.6, 58, 13200, 95], ['AxisScythe', 64, 1.4, 62, 15000, 100], ['AxisDawn', 72, 1.6, 68, 18000, 110]); // les deux dernieres sont ses lames rares (30 % et 10 %)
for (const [n, dmg, spd, eff, dur, ench] of TOOLS) {
  const el = `elements/${n}.mod.json`, s = mc.read(el), was = ['damageVsEntity', 'attackSpeed', 'efficiency', 'usageCount', 'enchantability'].map(k => num(s, k));
  patch(el, [[/"damageVsEntity":\s*[\d.]+/, `"damageVsEntity": ${dmg}`], [/"attackSpeed":\s*[\d.]+/, `"attackSpeed": ${spd}`], [/"efficiency":\s*[\d.]+/, `"efficiency": ${eff}`], [/"usageCount":\s*\d+/, `"usageCount": ${dur}`], [/"enchantability":\s*\d+/, `"enchantability": ${ench}`]]);
  patch(`${J}item/${n}Item.java`, [[/(new ToolMaterial\(BlockTags\.\w+, )\d+, [\d.]+f, 0, \d+,/, `$1${dur}, ${fl(eff)}, 0, ${ench},`], [/TOOL_MATERIAL, [\d.]+f, -?[\d.]+f/, `TOOL_MATERIAL, ${fl(dmg - 1)}, ${fl(+(spd - 4).toFixed(1))}`]]);
  OUT.push([n, was, [dmg, spd, eff, dur, ench]]);
}

// ------------------------------------------------------------------ armures : usure, casque, plastron, jambieres, bottes, enchantement, robustesse, recul
const ARMOR = { ThoriumArmor: [111, 9, 24, 18, 9, 45, 9, .3], UraniumArmor: [122, 10, 26, 20, 10, 50, 10, .33], Enriched_uranium_armorArmor: [122, 10, 26, 20, 10, 50, 10, .33], RadiumArmor: [133, 11, 29, 22, 11, 55, 11, .36], PoloniumArmor: [148, 12, 32, 24, 12, 60, 12, .4], PlutoniumArmor: [163, 13, 35, 26, 13, 65, 13, .43] }; // la combinaison anti-radiation n'est pas une armure de combat : inchangee
const KEYS = ['maxDamage', 'damageValueHelmet', 'damageValueBody', 'damageValueLeggings', 'damageValueBoots', 'enchantability', 'toughness', 'knockbackResistance'], ARM = [];
for (const [n, v] of Object.entries(ARMOR)) {
  const el = `elements/${n}.mod.json`, s = mc.read(el), was = KEYS.map(k => num(s, k)), [dur, h, b, l, f, ench, tough, kb] = v;
  patch(el, KEYS.map((k, i) => [new RegExp(`"${k}":\\s*[\\d.]+`), `"${k}": ${v[i]}`]));
  patch(`${J}item/${n}Item.java`, [[/new ArmorMaterial\(\d+, Map\.of\([^)]*\), \d+,/, `new ArmorMaterial(${dur}, Map.of(ArmorType.BOOTS, ${f}, ArmorType.LEGGINGS, ${l}, ArmorType.CHESTPLATE, ${b}, ArmorType.HELMET, ${h}, ArmorType.BODY, ${b}), ${ench},`], [/SoundEvents\.EMPTY\), [\d.]+f, [\d.]+f/, `SoundEvents.EMPTY), ${fl(tough)}, ${fl(kb)}`]]);
  ARM.push([n, was, v]);
}

// ------------------------------------------------------------------ armure en uranium : elle explosait des qu'elle prenait un coup. Le declencheur disparait de l'element et de la classe.
{ const f = 'elements/UraniumArmor.mod.json', o = JSON.parse(mc.read(f)), d = o.definition; for (const k of ['onHelmetTick', 'onBodyTick', 'onLeggingsTick', 'onBootsTick']) delete d[k]; d.repairItems = ['CUSTOM:Insulateduranium']; mc.json(f, o);
  let s = mc.read(`${J}item/UraniumArmorItem.java`).replace(/\r\n/g, '\n').replace(/\n\t\t@Override\n\t\tpublic void inventoryTick\([\s\S]*?\n\t\t\}\n/g, '');
  for (const c of ['net.mcreator.uranium.procedures.UraniumArmorEvenementDeTickProcedure', 'net.minecraft.server.level.ServerLevel', 'net.minecraft.world.entity.Entity', 'net.minecraft.world.entity.EquipmentSlot', 'net.minecraft.world.item.ItemStack', 'javax.annotation.Nullable', 'org.jetbrains.annotations.Nullable', 'org.jspecify.annotations.Nullable']) { const w = c.split('.').pop(), l = `import ${c};\n`; if (s.includes(l) && !new RegExp(`\\b${w}\\b`).test(s.replace(l, ''))) s = s.replace(l, ''); }
  mc.write(`${J}item/UraniumArmorItem.java`, s);
  const P = 'UraniumArmorEvenementDeTick', A = '_archives/explosion_armure_uranium/'; for (const g of [`elements/${P}.mod.json`, `${J}procedures/${P}Procedure.java`]) if (fs.existsSync(mc.abs(g))) { mc.write(A + g.split('/').pop(), mc.read(g)); fs.unlinkSync(mc.abs(g)); } R.mod_elements = R.mod_elements.filter(e => e.name !== P); }
// l'uranium n'avait plus d'objet de reparation (lingot supprime) : l'uranium isole, comme dans les recettes
for (const n of ['UraniumArmor', 'UraniumPickaxe', 'UraniumAxe', 'UraniumSword', 'UraniumShovel', 'UraniumHoe']) { const reg = mc.snake(n), f = `${D}tags/item/${reg}_repair_items.json`; mc.json(f, { replace: false, values: ['uranium:insulateduranium'] }); R.tag_elements[`ITEMS:uranium:${reg}_repair_items`] = [`~${n}@CUSTOM:Insulateduranium`]; if (n !== 'UraniumArmor') { const g = `elements/${n}.mod.json`, o = JSON.parse(mc.read(g)); if ('repairItems' in o.definition) { o.definition.repairItems = ['CUSTOM:Insulateduranium']; mc.json(g, o); } } }
mc.element('UraniumArmorSets', 'code', { path: '~/equipement', locked: true, files: [`${J}UraniumArmorSets.java`] });
mc.save();

const row = (a, b) => `| ${a.join(' | ')} |${b ? '\n|' + a.map(() => '---|').join('') : ''}`, old = fs.existsSync(mc.abs('_archives/_backup_demandes_paul_2026-12-26/elements')) ? n => mc.read(`_archives/_backup_demandes_paul_2026-12-26/elements/${n}.mod.json`) : null;
const before = (n, was, keys) => !old ? was : fs.existsSync(mc.abs(`_archives/_backup_demandes_paul_2026-12-26/elements/${n}.mod.json`)) ? keys.map(k => num(old(n), k)) : keys.map(() => 'nouveau');
if (process.argv[2]) fs.writeFileSync(process.argv[2], [row(['Outil', 'Dégâts', 'Vitesse', 'Efficacité', 'Usure', 'Enchant.'], 1), ...OUT.map(([n, w, v]) => { const q = before(n, w, ['damageVsEntity', 'attackSpeed', 'efficiency', 'usageCount', 'enchantability']); return row([n, ...v.map((x, i) => q[i] === x ? x : `${q[i]} → **${x}**`)]); }), '', row(['Armure', 'Usure ×', 'Casque', 'Plastron', 'Jambières', 'Bottes', 'Enchant.', 'Robustesse', 'Recul'], 1), ...ARM.map(([n, w, v]) => { const q = before(n, w, KEYS); return row([n, ...v.map((x, i) => q[i] === x ? x : `${q[i]} → **${x}**`)]); })].join('\n') + '\n');
console.log(TOOLS.length, 'outils,', ARM.length, 'armures');
