// Armure et outils en radium : modeles 3D, textures, icones, elements MCreator, recettes. Les elements sont copies du polonium, seules les stats changent.
// node tools/atelier/radium.js [planche.png] [apercu]   MCreator ferme, puis tabs.js. « apercu » : dessine la planche sans rien enregistrer dans le registre.
const mc = require('./mc.js'), { Img, hex, mul, mix, h2, sheet } = require('./art.js'), { cube: c, model } = require('./blocks.js'), { box, part, unwrap, modelJava, M } = require('./mob.js'), { render, mobQuads } = require('./view.js');
const { A, D, J, R } = mc, DRY = process.argv[3] === 'apercu', BOARD = [];

// ------------------------------------------------------------------ matieres
const GREEN = '#35e052', steel = M.paint('#7d868f', .06), mid = M.paint('#565e67', .06), dark = M.paint('#2b2f35', .03), glow = M.glow(GREEN);
/** metal de radium : facettes vertes, arete claire */
const radium = (x, y, w, h, s) => { const k = .72 + .5 * h2(x >> 1, y >> 1, s) + (y < h * .35 ? .22 : 0); return [...mix(mul(hex('#1f9e3d'), k), hex('#8dffa0'), h2(x, y, s + 3) > .9 ? .6 : 0), 0]; };
const grip = (x, y, w, h, s) => [...mul(hex(y % 4 < 1 ? '#0f1114' : '#33383f'), .85 + .3 * h2(x, y, s)), 0];
const visor = (x, y, w, h) => { if (!x || !y || x === w - 1 || y === h - 1) return [...hex('#17301c'), 0]; const shine = x + y > 4 && x + y < 8; return [...(shine ? hex('#eaffea') : mix(hex('#7dff8c'), hex('#1fbf3c'), y / h)), 1]; };
const screen = (x, y, w, h) => { // trefle radioactif et deux voyants rouges
  if (!x || !y || x === w - 1 || y === h - 1) return [...hex('#4b535c'), 0];
  if (y === 1 && (x === 1 || x === w - 2)) return [...hex('#ff3b24'), 1];
  const dx = x + .5 - w / 2, dy = y + .5 - h / 2, r = Math.hypot(dx, dy), t = Math.PI * 2 / 3, a = (((Math.atan2(dy, dx) - Math.PI / 6) % t) + t) % t;
  return r < 1 || r > 1.8 && r < 4.9 && a > t * .25 && a < t * .75 ? [...hex('#6dff7e'), 1] : [...hex('#08150b'), 0];
};
const slats = (x, y, w, h, s) => y % 4 === 3 ? [...hex('#14171a'), 0] : mid(x, y, w, h, s);
const lens = (x, y, w, h) => { const r = Math.hypot(x + .5 - w / 2, y + .5 - h / 2) / (w / 2); return r > .8 ? [...hex('#23272c'), 0] : [...mix(hex('#d8ffdc'), hex(GREEN), r), 1]; };
const stripe = (x, y, w, h, s) => y >= h - 3 && y < h - 1 && x > 0 && x < w - 1 ? [...hex(GREEN), 1] : steel(x, y, w, h, s);

// ------------------------------------------------------------------ armure : pivots du joueur, y vers le bas, l'avant est -z ; g : gonflement, un peu different a gauche et a droite pour que les faces ne scintillent pas
const arm = (name, k) => { const X = (x, w) => k < 0 ? x : -x - w; return part(name, null, [5 * k, 2, 0], [ // k = -1 bras droit, 1 bras gauche
  box(X(-3, 4), -2, -2, 4, 12, 4, mid, { g: .92 }),
  box(X(-5, 5), -4, -3.5, 5, 4, 7, stripe), box(X(-5.6, 1), -5, -2, 1, 4, 4, radium),            // epauliere et ecaille de radium
  box(X(-5, 1), 4, -2, 1, 5, 4, dark), box(X(-5.6, 1), 5, -1, 1, 3, 2, glow),                      // brassard et fiole
]); };
const leg = (name, k) => { const X = (x, w) => k < 0 ? x : -x - w; return part(name, null, [1.9 * k, 12, 0], [
  box(-2, 0, -2, 4, 12, 4, mid, { g: k < 0 ? .5 : .46, faces: { up: dark } }), box(X(-3.2, 1), 1, -2, 1, 5, 4, steel), box(-2, 4, -3.4, 4, 3, 1, steel), box(-1, 5, -3.9, 2, 1, 1, glow), // cuisse et genouillere
]); };
const boot = (name, k) => part(name, null, [1.9 * k, 12, 0], [
  box(-2, 8, -2, 4, 4, 4, steel, { g: k < 0 ? 1 : .96, faces: { down: dark } }), box(-3, 6.6, -3, 6, 1, 6, dark, { g: k < 0 ? .2 : .16 }), box(-2, 10.6, -4.6, 4, 2, 2, dark, { g: k < 0 ? .2 : .16 }), box(-1, 8.4, -3.7, 2, 1, 1, glow),
]);
const ARMOR = [
  part('helmet', null, [0, 0, 0], [
    box(-4, -8, -4, 8, 8, 8, steel, { g: 1 }), box(-4, -6, -5.8, 8, 3, 1, dark, { faces: { north: visor } }), box(-5, -7, -5.6, 10, 1, 2, dark),       // coque, visiere, arcade
    box(-1.5, -2, -6.4, 3, 2, 2, dark, { faces: { north: slats } }), box(-4.4, -2, -6.8, 2, 2, 2, mid, { faces: { north: lens } }), box(2.4, -2, -6.8, 2, 2, 2, mid, { faces: { north: lens } }), // respirateur
    box(-6, -6, -2, 1, 4, 4, dark, { faces: { west: lens } }), box(5, -6, -2, 1, 4, 4, dark, { faces: { east: lens } }),                               // ecouteurs
    box(-1, -10, -4, 2, 1, 9, radium), box(5, -11, 0, 1, 5, 1, dark), box(5, -12, 0, 1, 1, 1, glow),                                                   // crete et antenne
  ]),
  part('body', null, [0, 0, 0], [
    box(-4, 0, -2, 8, 12, 4, mid, { g: 1 }), box(-4, 1, -4, 8, 6, 1, steel, { faces: { north: screen } }), box(-3, 8, -3.6, 6, 3, 1, dark, { faces: { north: slats } }), // plastron, ecran, abdomen
    box(-3, 1, 3, 6, 8, 2, dark), box(-3, 2, 4.6, 2, 6, 1, glow), box(1, 2, 4.6, 2, 6, 1, glow), box(-1, 0, 3.4, 2, 10, 2, steel),                   // reacteur dorsal et ses deux tubes
  ]),
  arm('right_arm', -1), arm('left_arm', 1), leg('right_leg', -1), leg('left_leg', 1), boot('right_boot', -1), boot('left_boot', 1),
];
const W = 128, S = { name: 'RadiumArmor', reg: 'radium_armor' }, { H, im: skin } = unwrap(ARMOR, W);
skin.save(mc.abs(`${A}textures/entities/radium_armor.png`));
mc.write('models/mojmap-26.1.x/ModelRadiumArmor.java', modelJava(S, ARMOR, W, H, true)); mc.write(`${J}client/model/ModelRadiumArmor.java`, modelJava(S, ARMOR, W, H, false));
for (const [n, yaw] of [['face', 210], ['dos', 30]]) BOARD.push([n, render(mobQuads(ARMOR, skin), { yaw, pitch: 14, w: 480, h: 480 })]);

// ------------------------------------------------------------------ outils : debout, centres sur x = z = 8, tranchant vers -x. L'affichage les couche comme un outil du jeu.
const hand = (r, t, s) => ({ rotation: r, translation: t, scale: [s, s, s] });
const HELD = { thirdperson_righthand: hand([0, -90, 10], [0, 4, .5], .85), thirdperson_lefthand: hand([0, 90, -10], [0, 4, .5], .85), firstperson_righthand: hand([0, -90, -20], [0, 5, 0], .52), firstperson_lefthand: hand([0, 90, 20], [0, 5, 0], .52) };
const L = { light: 10 }, mir = l => l.flatMap(([x, y, z, w, h, d, m, o]) => [c(x, y, z, w, h, d, m, o), c(16 - x - w, y, z, w, h, d, m, o)]);
const handle = top => [
  c(6.75, -3.5, 6.75, 2.5, 1.5, 2.5, steel), c(7.25, -3, 6.5, 1.5, .75, 3, glow, L), c(7, -2, 7, 2, 5, 2, grip), c(6.75, 3, 6.75, 2.5, 1, 2.5, steel), // pommeau, poignee, bague
  c(7.25, 4, 7.25, 1.5, top - 4, 1.5, dark), c(7.5, 5, 7, 1, top - 6, 2, glow, { ...L, thin: true }),                                                    // manche et tube de radium
];
const TOOLS = {
  pickaxe: [...handle(13), c(6.25, 13, 6.5, 3.5, 4, 3, steel), c(7, 14, 6.25, 2, 2, 3.5, glow, L),
    ...mir([[9.75, 14.25, 7, 2.75, 2.25, 2, steel], [9.75, 16.5, 7.25, 3, .75, 1.5, radium], [12.5, 13.25, 7, 1.75, 2.75, 2, radium], [14.25, 11.75, 7.25, 1.5, 3, 1.5, radium], [15.5, 10.25, 7.5, 1, 2.5, 1, glow, L]])],
  axe: [...handle(12), c(6.25, 12, 6.5, 3.5, 5, 3, steel), c(7, 13.5, 6.25, 2, 2, 3.5, glow, L), c(9.75, 13.25, 7, 2, 2.5, 2, steel), c(11.75, 13.75, 7.25, 1, 1.5, 1.5, radium),
    c(4, 12.25, 7, 2.25, 4.5, 2, steel), c(2.25, 11, 7.25, 1.75, 7, 1.5, radium), c(1.25, 10, 7.5, 1, 9, 1, glow, L)],
  shovel: [...handle(11), c(6.5, 11, 6.75, 3, 2, 2.5, steel), c(7.25, 13, 6.75, 1.5, 4, 2.5, steel), c(5, 12.75, 7.25, 6, 5, 1.5, radium), c(5.75, 17.75, 7.25, 4.5, 1, 1.5, radium), c(6.75, 18.75, 7.25, 2.5, .75, 1.5, glow, L),
    c(4.5, 13.25, 7.5, .5, 4.5, 1, glow, L), c(11, 13.25, 7.5, .5, 4.5, 1, glow, L)],
  hoe: [...handle(13), c(6.25, 13, 6.5, 3.5, 3.75, 3, steel), c(7, 14, 6.25, 2, 1.75, 3.5, glow, L), c(9.75, 14, 7.25, 1.25, 1.75, 1.5, steel), c(3.25, 14.5, 7, 3, 2, 2, steel), c(1.5, 13, 7, 1.75, 3.25, 2, radium), c(1.25, 11.25, 7.25, 1.25, 1.75, 1.5, glow, L)],
  sword: [c(6.75, -3.5, 6.75, 2.5, 1.5, 2.5, steel), c(7.25, -3, 6.5, 1.5, .75, 3, glow, L), c(7, -2, 7, 2, 4, 2, grip), c(4.5, 2, 6.75, 7, 1.5, 2.5, steel), c(3.5, 2.75, 7, 1, 2, 2, radium), c(11.5, 2.75, 7, 1, 2, 2, radium), c(7, 1.75, 6.5, 2, 2, 3, glow, L),
    c(6.25, 3.5, 7.25, 3.5, 12.5, 1.5, radium), c(7.5, 4, 7, 1, 13, 2, glow, { ...L, thin: true }), c(6.75, 16, 7.25, 2.5, 1.5, 1.5, radium), c(7.25, 17.5, 7.25, 1.5, 1.25, 1.5, radium), c(7.5, 18.75, 7.5, 1, .75, 1, glow, L)],
};
/** Icone 32x32 : le modele 3D couche en diagonale, reduit 4 fois, avec le contour sombre des autres outils. */
function toolIcon(q) {
  const N = 32, K = 4, big = render(q, { w: N * K, h: N * K, yaw: 0, pitch: 0, roll: -45, bg: null, pad: K }), im = new Img(N, N);
  for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) { let n = 0, t = [0, 0, 0]; for (let j = 0; j < K; j++) for (let i = 0; i < K; i++) { const p = big.get(x * K + i, y * K + j); if (p[3]) { n++; t = t.map((v, k) => v + p[k]); } } if (n >= K * K / 2) im.set(x, y, mul(t, 1.12 / n)); }
  const full = new Img(N, N, im.d.slice());
  for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) if (!full.get(x, y)[3] && [[1, 0], [-1, 0], [0, 1], [0, -1]].some(([a, b]) => x + a >= 0 && x + a < N && y + b >= 0 && y + b < N && full.get(x + a, y + b)[3])) im.set(x, y, hex('#0b130d'));
  return im;
}
Object.entries(TOOLS).forEach(([t, boxes], i) => { const id = 'radium_' + t, { q } = model(id, boxes, 50 + i, id, HELD), ic = toolIcon(q); ic.save(mc.abs(`${A}textures/item/${id}.png`)); BOARD.push([t, render(q, { yaw: 28, pitch: 16, w: 480, h: 480 })], [t + ' icone', ic]); });
if (process.argv[2]) sheet(BOARD, process.argv[2], { cols: 4, cell: 300 });
if (DRY) return;

// ------------------------------------------------------------------ elements : copies du polonium
const P = '~/minerais/Radium/armor', swap = s => s.replace(/Polonium/g, 'Radium').replace(/polonium/g, 'radium').replace(/POLONIUM/g, 'RADIUM');
const must = (s, a, b) => { if (!s.includes(a)) throw new Error('gabarit polonium change : ' + a); return s.replace(a, b); }, def = n => JSON.parse(swap(mc.read(`elements/${n}.mod.json`))).definition;
function tag(name, entry, id) { // registre de MCreator + fichier du jeu
  const k = `ITEMS:${name}`, l = R.tag_elements[k] = R.tag_elements[k] || []; if (!l.includes(entry)) l.push(entry);
  const [ns, p] = name.split(':'), f = `src/main/resources/data/${ns}/tags/item/${p}.json`, o = require('fs').existsSync(mc.abs(f)) ? JSON.parse(mc.read(f)) : { replace: false, values: [] }; if (!o.values.includes(id)) o.values.push(id); mc.json(f, o);
}
function recipe(from) { const n = swap(from) + 'Recipe', d = def(from + 'Recipe'); mc.recipe(d.name, JSON.parse(swap(mc.read(`${D}recipe/${swap(d.name).replace('radium', 'polonium')}.json`)))); mc.element(n, 'recipe', { reg: d.name, files: [`${D}recipe/${d.name}.json`], path: P, def: d }); }
const plain = m => ({ model: { type: 'minecraft:model', model: `uranium:item/${m}` } }), STATS = { Pickaxe: [7.5, 'pickaxes'], Axe: [12, 'axes'], Sword: [10, 'swords'], Shovel: [7.5, 'shovels'], Hoe: [1, 'hoes'] }; // entre l'uranium et le polonium

for (const [T, [dmg, group]] of Object.entries(STATS)) {
  const N = 'Radium' + T, reg = 'radium_' + T.toLowerCase(), old = def('Polonium' + T), d = { ...old, renderType: 1, customModelName: `${reg}:default`, guiTexture: reg, efficiency: 21, enchantability: 35, damageVsEntity: dmg, usageCount: 5000 }, java = `${J}item/${N}Item.java`;
  let s = must(swap(mc.read(`${J}item/Polonium${T}Item.java`)), '6000, 24f, 0, 40', '5000, 21f, 0, 35'); s = must(s, `TOOL_MATERIAL, ${old.damageVsEntity - 1}f`, `TOOL_MATERIAL, ${dmg - 1}f`); mc.write(java, s);
  mc.json(`${A}models/item/${reg}.json`, { parent: `uranium:custom/${reg}`, textures: { 0: `uranium:block/${reg}`, particle: `uranium:item/${reg}` } });
  mc.json(`${A}models/item/${reg}_gui.json`, { parent: 'item/generated', textures: { layer0: `uranium:item/${reg}` } });
  mc.json(`${A}items/${reg}.json`, { model: { type: 'minecraft:select', property: 'minecraft:display_context', cases: [{ when: ['gui', 'fixed', 'ground'], model: plain(reg + '_gui').model }], fallback: plain(reg).model } });
  mc.element(N, 'tool', { reg, files: [java, `${A}models/item/${reg}.json`, `${A}models/item/${reg}_gui.json`, `${A}items/${reg}.json`], path: P, def: d });
  mc.lang(`item.uranium.${reg}`, d.name); mc.initItem(reg, `register("${reg}", ${N}Item::new)`);
  tag(`minecraft:${group}`, `~${N}@CUSTOM:${N}`, `uranium:${reg}`); tag(`uranium:${reg}_repair_items`, `~${N}@CUSTOM:Radiumingot`, 'uranium:radiumingot'); recipe('Polonium' + T);
}

const PIECES = [ // suffixe, classe, cle de l'element, tag, recette, parties du modele 3D
  ['helmet', 'Helmet', 'helmet', 'head_armor', 'Helmet', { head: 'helmet' }], ['chestplate', 'Chestplate', 'body', 'chest_armor', 'Body', { body: 'body', left_arm: 'left_arm', right_arm: 'right_arm' }],
  ['leggings', 'Leggings', 'legs', 'leg_armor', 'Leggings', { left_leg: 'left_leg', right_leg: 'right_leg' }], ['boots', 'Boots', 'boots', 'foot_armor', 'Boots', { left_leg: 'left_boot', right_leg: 'right_boot' }]];
{
  const model = 'ModelRadiumArmor', tex = 'radium_armor.png', d = Object.assign(def('PoloniumArmor'), { helmetModelName: model, helmetModelPart: 'helmet', helmetModelTexture: tex, bodyModelName: model, bodyModelPart: 'body', armsModelPartL: 'left_arm', armsModelPartR: 'right_arm', bodyModelTexture: tex,
    leggingsModelName: model, leggingsModelPartL: 'left_leg', leggingsModelPartR: 'right_leg', leggingsModelTexture: tex, bootsModelName: model, bootsModelPartL: 'left_boot', bootsModelPartR: 'right_boot', bootsModelTexture: tex,
    maxDamage: 40, damageValueHelmet: 4, damageValueBody: 8, damageValueLeggings: 7, damageValueBoots: 3, enchantability: 16, toughness: 3, knockbackResistance: .05 });
  let s = must(swap(mc.read(`${J}item/PoloniumArmorItem.java`)), 'ArmorMaterial(45, Map.of(ArmorType.BOOTS, 4, ArmorType.LEGGINGS, 7, ArmorType.CHESTPLATE, 9, ArmorType.HELMET, 4, ArmorType.BODY, 9), 18', 'ArmorMaterial(40, Map.of(ArmorType.BOOTS, 3, ArmorType.LEGGINGS, 7, ArmorType.CHESTPLATE, 8, ArmorType.HELMET, 4, ArmorType.BODY, 8), 16');
  mc.write(`${J}item/RadiumArmorItem.java`, must(s, '4f, 0.1f', '3f, 0.05f'));
  const none = 'new ModelPart(Collections.emptyList(), Collections.emptyMap())', slot = (k, parts) => k === 'head' ? `"head", new ModelPart(Collections.emptyList(), Map.of(${parts.head ? `"head", model.${parts.head}, ` : ''}"hat", ${none}))` : `"${k}", ${parts[k] ? 'model.' + parts[k] : none}`;
  const reg = PIECES.map(([suf, , , , , parts]) => `		event.registerItem(new IClientItemExtensions() {
			private final Identifier armorTexture = Identifier.parse("uranium:textures/entities/${tex}");
			private HumanoidModel<?> armorModel = null;

			@Override
			public Model getHumanoidArmorModel(ItemStack itemStack, EquipmentClientInfo.LayerType layerType, Model original) {
				if (armorModel == null) {
					${model} model = new ${model}(Minecraft.getInstance().getEntityModels().bakeLayer(${model}.LAYER_LOCATION));
					armorModel = new HumanoidModel<>(new ModelPart(Collections.emptyList(), Map.of(
							${['head', 'body', 'right_arm', 'left_arm', 'right_leg', 'left_leg'].map(k => slot(k, parts)).join(',\n\t\t\t\t\t\t\t')})));
				}
				return armorModel;
			}

			@Override
			public Identifier getArmorTexture(ItemStack stack, EquipmentClientInfo.LayerType type, EquipmentClientInfo.Layer layer, Identifier original) {
				return armorTexture;
			}
		}, UraniumModItems.RADIUM_ARMOR_${suf.toUpperCase()}.get());`).join('\n');
  mc.write(`${J}client/renderer/item/RadiumArmorArmor.java`, `package net.mcreator.uranium.client.renderer.item;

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
import net.mcreator.uranium.client.model.${model};

import java.util.Map;
import java.util.Collections;

@EventBusSubscriber(Dist.CLIENT)
public class RadiumArmorArmor {
	@SubscribeEvent
	public static void registerItemExtensions(RegisterClientExtensionsEvent event) {
${reg}
	}
}
`);
  mc.json(`${A}equipment/radium_armor.json`, JSON.parse(swap(mc.read(`${A}equipment/polonium_armor.json`))));
  mc.line(`${J}init/UraniumModModels.java`, `\t\tevent.registerLayerDefinition(${model}.LAYER_LOCATION, ${model}::createBodyLayer);`, /^\t\tevent\.registerLayerDefinition\(/);
  const files = [`${J}item/RadiumArmorItem.java`, `${J}client/renderer/item/RadiumArmorArmor.java`, `${A}equipment/radium_armor.json`];
  for (const [suf, cls, key, group, rec] of PIECES) {
    const id = 'radium_armor_' + suf; mc.json(`${A}items/${id}.json`, plain(id)); mc.json(`${A}models/item/${id}.json`, { parent: 'item/generated', textures: { layer0: `uranium:item/radium_${suf}` } }); files.push(`${A}items/${id}.json`, `${A}models/item/${id}.json`);
    mc.lang(`item.uranium.${id}`, 'Radium ' + cls); mc.initItem(id, `register("${id}", RadiumArmorItem.${cls}::new)`); tag(`minecraft:${group}`, `~RadiumArmor@CUSTOM:RadiumArmor.${key}`, `uranium:${id}`); recipe('PoloniumArmor' + rec);
  }
  tag('uranium:radium_armor_repair_items', '~RadiumArmor@CUSTOM:Radiumingot', 'uranium:radiumingot');
  mc.element('RadiumArmor', 'armor', { files, path: P, def: d });
}
mc.save();
