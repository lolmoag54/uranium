// Kit plutonium (2026-12-26) : dernier palier « classique », juste apres le polonium. Meme procede que radium.js. MCreator FERME.
// node tools/atelier/plutonium.js [dossier d'apercus] [apercu]     « apercu » : dessine les planches sans rien enregistrer.
// Enchaine ensuite armures.js (modele 3D porte), equilibrage.js (stats) et tabs.js (onglets). Les icones d'armure viennent de objets.js.
const fs = require('fs'), { execFileSync } = require('child_process'), mc = require('./mc.js'), { Img, M, hex, mul, mix, h2, vn, cells, clamp, sheet } = require('./art.js'), { cube: c, model } = require('./blocks.js'), { render } = require('./view.js');
const { A, D, J, R } = mc, DIR = process.argv[2], DRY = process.argv[3] === 'apercu', P = '~/minerais/plutonium/armor', HOT = '#ff6a4d';

// ------------------------------------------------------------------ outils 3D : debout, centres sur x = z = 8, tranchant vers -x (memes poses que radium.js)
const coal = M.paint('#34343a', .04), hull = M.paint('#55504f', .1), ash = M.paint('#8b8480', .08), ember = M.glow(HOT), L = { light: 10 };
/** plaque de charbon fissuree : le plutonium chauffe dessous */
const crack = (x, y, w, h, s) => { const [e] = cells(x / 5, y / 5, s), k = clamp(1 - e / .15); return k > .1 ? [...mix(hex('#c2331a'), hex('#ffd9a0'), k * k), 1] : [...mul(hex('#2b2a2f'), .75 + .55 * vn(x / 3, y / 3, s)), 0]; };
const grip = (x, y, w, h, s) => [...mul(hex(y % 4 < 1 ? '#0f1114' : '#3a3230'), .85 + .3 * h2(x, y, s)), 0];
const hand = (r, t, s) => ({ rotation: r, translation: t, scale: [s, s, s] });
const HELD = { thirdperson_righthand: hand([0, -90, 10], [0, 4, .5], .85), thirdperson_lefthand: hand([0, 90, -10], [0, 4, .5], .85), firstperson_righthand: hand([0, -90, -20], [0, 5, 0], .52), firstperson_lefthand: hand([0, 90, 20], [0, 5, 0], .52) };
const mir = l => l.flatMap(([x, y, z, w, h, d, m, o]) => [c(x, y, z, w, h, d, m, o), c(16 - x - w, y, z, w, h, d, m, o)]);
const handle = top => [
  c(6.5, -3.5, 6.5, 3, 1.5, 3, hull), c(7, -4.25, 7, 2, .75, 2, ember, L), c(7, -2, 7, 2, 5, 2, grip), c(6.5, 3, 6.5, 3, 1, 3, ash),                      // pommeau incandescent, poignee, bague
  c(7.25, 4, 7.25, 1.5, top - 4, 1.5, coal), ...[5, 7, 9].filter(y => y < top - 1).map(y => c(6.5, y, 6.5, 3, .75, 3, hull)), c(7.5, 4.5, 7, 1, top - 5, 2, ember, { ...L, thin: true }), // manche a ailettes, conduit chaud
];
const TOOLS = {
  sword: [c(6.5, -3.5, 6.5, 3, 1.5, 3, hull), c(7, -4.25, 7, 2, .75, 2, ember, L), c(7, -2, 7, 2, 4, 2, grip), c(3.75, 2, 6.5, 8.5, 1.5, 3, hull), ...mir([[2.5, 2.5, 7, 1.25, 3, 2, ash], [4.75, 3.5, 7, 1, 1.5, 2, ash]]), c(7, 1.75, 6.25, 2, 2, 3.5, ember, L),
    c(5.25, 3.5, 7.25, 2, 13, 1.5, crack), c(8.75, 3.5, 7.25, 2, 11.5, 1.5, crack), c(7.25, 3.5, 7.4, 1.5, 13.5, 1.2, ember, L), c(4.75, 6, 7.5, .5, 9, 1, ash), c(10.75, 6, 7.5, .5, 7.5, 1, ash), // deux lames autour d'un coeur en fusion
    c(5.75, 16.5, 7.25, 3, 1.5, 1.5, crack), c(6.25, 18, 7.25, 1.75, 1.25, 1.5, ash), c(6.75, 19.25, 7.5, .75, .75, 1, ember, L)],
  pickaxe: [...handle(13), c(6, 12.75, 6.25, 4, 4.5, 3.5, hull), c(6.75, 13.75, 6, 2.5, 2.5, 4, ember, L), c(6.5, 17.25, 6.75, 3, .75, 2.5, ash),
    ...mir([[10, 14, 6.75, 2.5, 2.75, 2.5, crack], [10.5, 16.75, 7, 2.75, .75, 2, ash], [12.5, 13.25, 7, 1.75, 3, 2, crack], [14.25, 11.5, 7.25, 1.5, 3.5, 1.5, crack], [15.5, 9.75, 7.5, 1, 3, 1, ember, L]])],
  axe: [...handle(12), c(6, 12, 6.25, 4, 5.5, 3.5, hull), c(6.75, 13.5, 6, 2.5, 2.5, 4, ember, L), c(10, 13, 6.75, 2, 3.5, 2.5, ash), c(12, 13.5, 7.25, 1.5, 2.5, 1.5, crack), // contrepoids
    c(4, 12, 6.75, 2, 5.5, 2.5, crack), c(2, 10.75, 7, 2, 8, 2, crack), c(.75, 9.5, 7.25, 1.25, 10.5, 1.5, ash), c(.25, 10, 7.5, .5, 9.5, 1, ember, L), c(1.5, 9.5, 7.25, 2, 1.25, 1.5, ash)],
  shovel: [...handle(11), c(6.25, 11, 6.5, 3.5, 2, 3, hull), c(7, 11.5, 6.25, 2, 1.25, 3.5, ember, L), c(4.75, 13, 7.25, 2.25, 5.5, 1.5, crack), c(9, 13, 7.25, 2.25, 5.5, 1.5, crack), c(7, 13, 7.4, 2, 5.5, 1.2, ember, L),
    c(4.25, 13.5, 7.5, .5, 4.5, 1, ash), c(11.25, 13.5, 7.5, .5, 4.5, 1, ash), c(5.5, 18.5, 7.25, 5, 1, 1.5, ash), c(6.75, 19.5, 7.25, 2.5, .75, 1.5, ember, L)],
  hoe: [...handle(13), c(6, 12.75, 6.25, 4, 4, 3.5, hull), c(6.75, 13.75, 6, 2.5, 2, 4, ember, L), c(10, 13.75, 7, 1.5, 2.25, 2, ash), c(3, 14.25, 6.75, 3, 2.5, 2.5, crack), c(1.25, 12.75, 7, 1.75, 3.75, 2, crack), c(1, 10.75, 7.25, 1.25, 2, 1.5, ember, L)],
};
/** Icone 32x32 : le modele couche en diagonale, reduit 4 fois, contour sombre (radium.js). */
function toolIcon(q) {
  const N = 32, K = 4, big = render(q, { w: N * K, h: N * K, yaw: 0, pitch: 0, roll: -45, bg: null, pad: K }), im = new Img(N, N);
  for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) { let n = 0, t = [0, 0, 0]; for (let j = 0; j < K; j++) for (let i = 0; i < K; i++) { const p = big.get(x * K + i, y * K + j); if (p[3]) { n++; t = t.map((v, k) => v + p[k]); } } if (n >= K * K / 2) im.set(x, y, mul(t, 1.15 / n)); }
  const full = new Img(N, N, im.d.slice());
  for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) if (!full.get(x, y)[3] && [[1, 0], [-1, 0], [0, 1], [0, -1]].some(([a, b]) => x + a >= 0 && x + a < N && y + b >= 0 && y + b < N && full.get(x + a, y + b)[3])) im.set(x, y, hex('#120b0a'));
  return im;
}
const BOARD = [];
Object.entries(TOOLS).forEach(([t, boxes], i) => { const id = 'plutonium_' + t, { q } = model(id, boxes, 70 + i, id, HELD), ic = toolIcon(q); ic.save(mc.abs(`${A}textures/item/${id}.png`)); BOARD.push([t, render(q, { yaw: 28, pitch: 16, w: 480, h: 480 })], [t + ' icone', ic]); });
if (DIR) sheet(BOARD, `${DIR}/plutonium_outils.png`, { cols: 4, cell: 300 });
const run = (...a) => console.log(execFileSync(process.execPath, a, { cwd: mc.ROOT, encoding: 'utf8' }).trim());
if (DRY) { run('tools/atelier/armures.js', DIR, 'apercu', 'plutonium'); return; }

// ------------------------------------------------------------------ elements : copies du polonium
const swap = s => s.replace(/Polonium/g, 'Plutonium').replace(/polonium/g, 'plutonium').replace(/POLONIUM/g, 'PLUTONIUM'), def = n => JSON.parse(swap(mc.read(`elements/${n}.mod.json`))).definition;
function tag(name, entry, id) { // registre de MCreator + fichier du jeu
  const k = `ITEMS:${name}`, l = R.tag_elements[k] = R.tag_elements[k] || []; if (!l.includes(entry)) l.push(entry);
  const [ns, p] = name.split(':'), f = `src/main/resources/data/${ns}/tags/item/${p}.json`, o = fs.existsSync(mc.abs(f)) ? JSON.parse(mc.read(f)) : { replace: false, values: [] }; if (!o.values.includes(id)) o.values.push(id); mc.json(f, o);
}
function recipe(from) { const n = swap(from) + 'Recipe', d = def(from + 'Recipe'); mc.recipe(d.name, JSON.parse(swap(mc.read(`${D}recipe/${d.name.replace('plutonium', 'polonium')}.json`)))); mc.element(n, 'recipe', { reg: d.name, files: [`${D}recipe/${d.name}.json`], path: P, def: d }); }
const plain = m => ({ model: { type: 'minecraft:model', model: `uranium:item/${m}` } });

for (const [T, group] of [['Sword', 'swords'], ['Pickaxe', 'pickaxes'], ['Axe', 'axes'], ['Shovel', 'shovels'], ['Hoe', 'hoes']]) {
  const N = 'Plutonium' + T, reg = 'plutonium_' + T.toLowerCase(), d = { ...def('Polonium' + T), renderType: 1, customModelName: `${reg}:default`, guiTexture: reg }, java = `${J}item/${N}Item.java`;
  mc.write(java, swap(mc.read(`${J}item/Polonium${T}Item.java`))); // stats : equilibrage.js
  mc.json(`${A}models/item/${reg}.json`, { parent: `uranium:custom/${reg}`, textures: { 0: `uranium:block/${reg}`, particle: `uranium:item/${reg}` } });
  mc.json(`${A}models/item/${reg}_gui.json`, { parent: 'item/generated', textures: { layer0: `uranium:item/${reg}` } });
  mc.json(`${A}items/${reg}.json`, { model: { type: 'minecraft:select', property: 'minecraft:display_context', cases: [{ when: ['gui', 'fixed', 'ground'], model: plain(reg + '_gui').model }], fallback: plain(reg).model } });
  mc.element(N, 'tool', { reg, files: [java, `${A}models/item/${reg}.json`, `${A}models/item/${reg}_gui.json`, `${A}items/${reg}.json`], path: P, def: d });
  mc.lang(`item.uranium.${reg}`, d.name); mc.initItem(reg, `register("${reg}", ${N}Item::new)`);
  tag(`minecraft:${group}`, `~${N}@CUSTOM:${N}`, `uranium:${reg}`); tag(`uranium:${reg}_repair_items`, `~${N}@CUSTOM:Plutoniumingot`, 'uranium:plutoniumingot'); recipe('Polonium' + T);
}

// ------------------------------------------------------------------ effets de chaque piece : procedures MCreator, un effet = « s'il reste moins de N ticks, le redonner »
// Pas a chaque tick comme la combinaison isolee : la regeneration I ne soignerait jamais (son compte a rebours repart sans cesse) et la vision nocturne clignoterait.
// L'absorption du plastron est dans UraniumArmorSets.java, avec le delai qui l'empeche de revenir en plein combat.
const FX = { // [effet (meme nom dans MCreator et dans le jeu), duree, seuil]
  Helmet: ['casque', [['NIGHT_VISION', 310, 210], ['WATER_BREATHING', 110, 10], ['FIRE_RESISTANCE', 110, 10]]],
  Body: ['plastron', [['STRENGTH', 110, 10], ['HASTE', 110, 10], ['HEALTH_BOOST', 110, 10]]],
  Leggings: ['jambieres', [['REGENERATION', 110, 10], ['SATURATION', 110, 10], ['LUCK', 110, 10]]],
  Boots: ['bottes', [['SPEED', 110, 10], ['JUMP_BOOST', 110, 10], ['SLOW_FALLING', 110, 10]]],
};
const num = n => `<block type="math_number"><field name="NUM">${n}</field></block>`, no = '<block type="logic_boolean"><field name="BOOL">FALSE</field></block>', me = '<block type="entity_from_deps"></block>';
const refresh = ([e, dur, min], next) => `<block type="controls_if"><value name="IF0"><block type="math_binary_ops"><field name="OP">LT</field><value name="A"><block type="entity_potioneffectremaining"><field name="potion">${e}</field><value name="entity">${me}</value></block></value><value name="B">${num(min)}</value></block></value><statement name="DO0"><block type="entity_add_potion_advanced"><field name="potion">${e}</field><value name="level">${num(0)}</value><value name="duration">${num(dur)}</value><value name="ambient">${no}</value><value name="particles">${no}</value><value name="entity">${me}</value></block></statement>${next ? `<next>${next}</next>` : ''}</block>`;
const TICK = {};
for (const [k, [, list]] of Object.entries(FX)) {
  const n = TICK[k] = `PlutoniumArmor${k}Tick`;
  mc.procedure(n, `<xml xmlns="https://developers.google.com/blockly/xml"><block type="event_trigger" deletable="false" x="40" y="40"><field name="trigger">no_ext_trigger</field><next>${list.reduceRight((next, e) => refresh(e, next), '')}</next></block></xml>`, P,
    `package net.mcreator.uranium.procedures;\n\nimport net.minecraft.world.entity.LivingEntity;\nimport net.minecraft.world.entity.Entity;\nimport net.minecraft.world.effect.MobEffects;\nimport net.minecraft.world.effect.MobEffectInstance;\n\npublic class ${n}Procedure {\n\tpublic static void execute(Entity entity) {\n\t\tif (entity == null)\n\t\t\treturn;\n${list.map(([e, dur, min]) => `\t\tif ((entity instanceof LivingEntity _livEnt && _livEnt.hasEffect(MobEffects.${e}) ? _livEnt.getEffect(MobEffects.${e}).getDuration() : 0) < ${min}) {\n\t\t\tif (entity instanceof LivingEntity _entity && !_entity.level().isClientSide())\n\t\t\t\t_entity.addEffect(new MobEffectInstance(MobEffects.${e}, ${dur}, 0, false, false));\n\t\t}\n`).join('')}\t}\n}`);
  delete R.mod_elements.find(e => e.name === n).metadata.return_type;
}

// ------------------------------------------------------------------ armure
{ const d = Object.assign(def('PoloniumArmor'), { onHelmetTick: TICK.Helmet, onBodyTick: TICK.Body, onLeggingsTick: TICK.Leggings, onBootsTick: TICK.Boots });
  let s = swap(mc.read(`${J}item/PoloniumArmorItem.java`)).replace(/\r\n/g, '\n');
  s = s.replace('import net.minecraft.world.item.Item;\nimport net.minecraft.tags.TagKey;\nimport net.minecraft.sounds.SoundEvents;\n', 'import net.minecraft.world.item.ItemStack;\nimport net.minecraft.world.item.Item;\nimport net.minecraft.world.entity.player.Player;\nimport net.minecraft.world.entity.EquipmentSlot;\nimport net.minecraft.world.entity.Entity;\nimport net.minecraft.tags.TagKey;\nimport net.minecraft.sounds.SoundEvents;\nimport net.minecraft.server.level.ServerLevel;\n')
    .replace('import java.util.Map;\n', `${Object.values(TICK).map(n => `import net.mcreator.uranium.procedures.${n}Procedure;`).join('\n')}\n\nimport javax.annotation.Nullable;\n\nimport java.util.Map;\n`);
  for (const [type, k] of [['HELMET', 'Helmet'], ['CHESTPLATE', 'Body'], ['LEGGINGS', 'Leggings'], ['BOOTS', 'Boots']]) {
    const end = `ArmorType.${type}));\n\t\t}\n`; if (!s.includes(end)) throw new Error('gabarit polonium change : ' + type);
    s = s.replace(end, `${end}\n\t\t@Override\n\t\tpublic void inventoryTick(ItemStack itemstack, ServerLevel world, Entity entity, @Nullable EquipmentSlot equipmentSlot) {\n\t\t\tsuper.inventoryTick(itemstack, world, entity, equipmentSlot);\n\t\t\tif (entity instanceof Player player && (equipmentSlot != null && equipmentSlot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR)) {\n\t\t\t\t${TICK[k]}Procedure.execute(entity);\n\t\t\t}\n\t\t}\n`);
  }
  mc.write(`${J}item/PlutoniumArmorItem.java`, s);
  const render = `${J}client/renderer/item/PlutoniumArmorArmor.java`; if (!fs.existsSync(mc.abs(render))) mc.write(render, ''); // armures.js le remplit
  mc.json(`${A}equipment/plutonium_armor.json`, JSON.parse(swap(mc.read(`${A}equipment/polonium_armor.json`))));
  const files = [`${J}item/PlutoniumArmorItem.java`, render, `${A}equipment/plutonium_armor.json`];
  for (const [suf, cls, key, group, rec] of [['helmet', 'Helmet', 'helmet', 'head_armor', 'Helmet'], ['chestplate', 'Chestplate', 'body', 'chest_armor', 'Body'], ['leggings', 'Leggings', 'legs', 'leg_armor', 'Leggings'], ['boots', 'Boots', 'boots', 'foot_armor', 'Boots']]) {
    const id = 'plutonium_armor_' + suf; mc.json(`${A}items/${id}.json`, plain(id)); mc.json(`${A}models/item/${id}.json`, { parent: 'item/generated', textures: { layer0: `uranium:item/plutonium_${suf}` } }); files.push(`${A}items/${id}.json`, `${A}models/item/${id}.json`);
    mc.lang(`item.uranium.${id}`, 'Plutonium ' + cls); mc.initItem(id, `register("${id}", PlutoniumArmorItem.${cls}::new)`); tag(`minecraft:${group}`, `~PlutoniumArmor@CUSTOM:PlutoniumArmor.${key}`, `uranium:${id}`); recipe('PoloniumArmor' + rec);
  }
  tag('uranium:plutonium_armor_repair_items', '~PlutoniumArmor@CUSTOM:Plutoniumingot', 'uranium:plutoniumingot');
  mc.element('PlutoniumArmor', 'armor', { files, path: P, def: d });
}

// ------------------------------------------------------------------ progres
{ const n = 'AdvPlutoniumArmor', reg = 'adv_plutonium_armor', d = Object.assign(def('AdvPoloniumArmor'), { achievementName: 'Critical Mass', achievementDescription: 'Craft a plutonium chestplate', rewardXP: 60 });
  const o = JSON.parse(swap(mc.read(`${D}advancement/adv_polonium_armor.json`))); o.rewards.experience = 60; mc.json(`${D}advancement/${reg}.json`, o);
  mc.element(n, 'achievement', { reg, files: [`${D}advancement/${reg}.json`], path: '~/achievement', def: d });
  mc.lang(`advancements.${reg}.title`, d.achievementName); mc.lang(`advancements.${reg}.descr`, d.achievementDescription); }
mc.save();
run('tools/atelier/armures.js', DIR || '', '', 'plutonium'); run('tools/atelier/equilibrage.js', ...(DIR ? [`${DIR}/equilibrage_plutonium.md`] : [])); run('tools/atelier/tabs.js');
