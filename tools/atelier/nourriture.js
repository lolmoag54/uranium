// Aliments du mod (2026-12-27, demande de Paul) : objets, icones 16x16, recettes, tableau des effets. MCreator FERME, puis tabs.js.
// node tools/atelier/nourriture.js [planche.png] [tableau.md]   Les effets eux-memes : UraniumFoods.java (garder « effet » d'accord avec lui).
const mc = require('./mc.js'), { F, Icon, ramp } = require('./objets.js'), { sheet, hex, h2 } = require('./art.js'), { craft } = require('./blocks.js'), fs = require('fs'), { A, D } = mc;
const P = '~/nourriture', el = (e, r) => ['CUSTOM:' + e, 'uranium:' + r], BOARD = [];

// ------------------------------------------------------------------ icones
const wood = ramp('#7a5230'), tin = ramp('#8b949d'), cream = ramp('#d8cfb4');
const I = {
  fish: (s, col, belly, glow) => { const r = ramp(col), k = new Icon(s); k.poly([[2, 8.4], [5.4, 5], [10, 5], [12.6, 8], [10, 11.4], [5.4, 11.6]], r, (x, y) => 4.4 - (y - 5) * .5, .18).poly([[4, 10], [10.4, 10], [9.6, 11.6], [5.6, 11.8]], ramp(belly), 3.6, .1).poly([[12, 8], [15, 4.6], [15, 11.6]], r, 2, .1).poly([[7, 5], [10, 2.6], [10.6, 5.2]], r, 1.8, .1); k.dots('#14161a', [4, 7]).dots('#f2f2ee', [3, 7]); if (glow) k.glow(glow, [7, 8], [9, 8], [6, 9]); return k; },
  fillet: (s, col, line, hot) => { const r = ramp(col), k = new Icon(s); k.poly([[1.6, 10], [6, 4], [13, 3], [14.6, 6], [10, 12.6], [3.6, 13.4]], r, (x, y) => 4.4 - (x + y - 10) * .16, .14); for (const x of [5, 8, 11]) k.line(x, 6, x - 2, 11, ramp(line)[3]); if (hot) k.glow(hot, [6, 9], [9, 7], [11, 5]); return k; },
  claw: (s, col) => { const r = ramp(col), k = new Icon(s); return k.poly([[2, 13.6], [2, 10.6], [6, 8.6], [8, 10.6], [5, 13.8]], r, 2, .1).poly([[5.4, 9.6], [6.4, 4], [10, 1.6], [13.6, 3], [10.8, 4.6], [10, 7.6], [13, 6], [14.8, 7], [12.6, 11], [8.6, 12]], r, (x, y) => 4.6 - (x + y - 10) * .2, .14).dots(ramp('#f4e4c8')[4], [9, 7], [10, 8]); },
  gel: (s, col) => { const r = ramp(col), k = new Icon(s); k.fill((x, y) => Math.hypot((x - 8) * .9, (y - 9) * 1.15) < 5.6, r, (x, y) => 4.8 - Math.hypot(x - 5.4, y - 6.4) * .4, .1); return k.dots('#ffffff', [5, 6], [6, 6], [5, 7]).glow(col, [9, 10], [10, 9], [8, 11]); },
  bowl: (s, col, bits) => { const k = new Icon(s), r = ramp(col); k.poly([[1.6, 8], [14.4, 8], [12, 13.6], [4, 13.6]], wood, (x, y) => 3.8 - (x - 4) * .2, .14).fill((x, y) => Math.hypot((x - 8) / 6.4, (y - 7.6) / 2.5) < 1, r, (x, y) => 4 - (x - 4) * .16, .3); bits.forEach(([x, y, c, g]) => g ? k.glow(c, [x, y]) : k.dots(c, [x, y], [x + 1, y])); return k; },
  can: (s, col, dent) => { const k = new Icon(s), r = ramp(col); k.rect(4, 2, 8, 12, tin, x => x < 6 ? 4 : x < 9 ? 3 : 1.6).rect(4, 5, 8, 6, r, x => x < 6 ? 4.2 : x < 9 ? 3.2 : 1.8).rect(4, 2, 8, 1, tin, 5).rect(4, 13, 8, 1, tin, 1); k.dots('#1b1c1f', [7, 7], [8, 7], [6, 9], [9, 9]).dots('#f2d23c', [7, 8], [8, 8]); if (dent) k.dots(ramp('#8a4a26')[3], [5, 3], [10, 4], [11, 11], [4, 12]).dots('#0c0d10', [11, 7], [11, 8], [10, 8]).glow('#9dff2e', [6, 12], [6, 13]); return k; },
  skewer: (s, a, b) => { const k = new Icon(s); k.line(2, 14, 14, 2, wood[3]); [[4, 11, a], [7, 8, b], [10, 5, a]].forEach(([x, y, c]) => k.fill((u, v) => Math.hypot(u - x - .5, v - y - .5) < 2.3, ramp(c), (u, v) => 4 - (u - x) * .6, .2)); return k.glow('#9dff2e', [7, 7], [4, 10]); },
  cake: (s, col) => { const k = new Icon(s), r = ramp(col); return k.poly([[1.6, 7], [12, 3], [14.6, 7], [8, 10]], ramp('#f0e6c0'), 4, .1).poly([[1.6, 7], [8, 10], [8, 14], [1.6, 11]], r, 3.4, .24).poly([[8, 10], [14.6, 7], [14.6, 11], [8, 14]], r, 2, .24).glow('#f7ff5a', [6, 7], [9, 6], [11, 7]).line(2, 9, 7, 12, ramp('#f0e6c0')[3]); },
  bread: (s, col) => { const k = new Icon(s), r = ramp(col); k.poly([[1.6, 10], [4, 6], [11, 3.4], [14.6, 6], [13, 9.6], [5, 13.4]], r, (x, y) => 4.4 - (y - 4) * .3 - (x - 6) * .06, .24); for (const [x, y] of [[5, 7], [8, 6], [11, 5]]) k.line(x, y, x + 1, y + 2, cream[3]); return k; },
  candy: (s, col) => { const k = new Icon(s), r = ramp(col); return k.poly([[1, 5], [4, 7], [4, 9.6], [1, 12]], r, 3, .1).poly([[15, 4], [12, 7], [12, 9.6], [15, 11]], r, 2, .1).fill((x, y) => Math.hypot(x - 8, y - 8.2) < 4.4, r, (x, y) => 4.8 - Math.hypot(x - 6, y - 6) * .5, .06).line(6, 5, 5, 10, '#ffffff').line(9, 5, 8, 11, '#ffffff'); },
  cup: (s, col) => { const k = new Icon(s); return k.poly([[3, 5], [12, 5], [11, 14], [4, 14]], ramp('#c9ced2'), x => x < 5 ? 4.4 : x < 9 ? 3.4 : 2, .05).fill((x, y) => Math.hypot((x - 7.5) / 4.4, (y - 5.2) / 1.5) < 1, ramp(col), () => 3, .1).dots(ramp('#c9ced2')[2], [12, 7], [13, 7], [13, 8], [13, 9], [12, 10]).dots('#d8dce0', [6, 2], [7, 1], [9, 2], [9, 1]).dots('#ffb020', [6, 9], [8, 9], [7, 10]); },
};

// ------------------------------------------------------------------ LA liste. [nom, titre, faim, saturation, icone, effet (texte), options]
const LIST = [
  ['RawGlowfin', 'Raw Glowfin', 2, .2, I.fish(1, '#3f8fa8', '#bfe8d8', '#7dfff0'), 'Night vision, 15 s', {}],
  ['GrilledGlowfin', 'Grilled Glowfin', 6, .8, I.fish(2, '#9a6a3a', '#e8c890', '#ffd35a'), 'Night vision, 2 min', {}],
  ['IrradiatedFillet', 'Irradiated Fillet', 3, .2, I.fillet(3, '#6f9a4a', '#c9f06a', '#9dff2e'), 'Radiation +60, nausea', { bad: 1 }],
  ['SearedFillet', 'Seared Fillet', 7, .6, I.fillet(4, '#a8683a', '#5a3018'), 'Strength, 40 s. Radiation +20', { bad: 1 }],
  ['CrawlerClaw', 'Brine Crawler Claw', 2, .2, I.claw(5, '#4a7a9a'), 'Slowness, 10 s', { bad: 1 }],
  ['BoiledClaw', 'Boiled Claw', 6, .7, I.claw(6, '#d0522e'), 'Resistance, 45 s', {}],
  ['DrifterGel', 'Drifter Gel', 1, .1, I.gel(7, '#b48cff'), 'Slow falling, 30 s. Blindness, 4 s', { always: 1, bad: 1 }],
  ['CoolantJelly', 'Coolant Jelly', 4, .3, F.jar(8, '#3cc8ff', { hot: '#9ff0ff' }), 'Fire resistance, 90 s. Radiation +25', { always: 1, rest: ['Items.GLASS_BOTTLE', 'GLASS_BOTTLE'], bad: 1 }],
  ['FieldRation', 'Field Ration', 8, .7, I.can(9, '#5a6a3a'), '2 extra hearts, 1 min', { rest: ['Items.IRON_NUGGET', 'IRON_NUGGET'] }],
  ['DentedCan', 'Dented Can', 5, .3, I.can(10, '#8a5a3a', true), 'One in two: regeneration, or poison and hunger', { rest: ['Items.IRON_NUGGET', 'IRON_NUGGET'], bad: 1 }],
  ['GlowSproutSalad', 'Glow Sprout Salad', 5, .5, I.bowl(11, '#4a8a3a', [[4, 7, '#9dff2e', 1], [8, 6, '#c9ffe0', 1], [10, 8, '#9dff2e', 1], [6, 8, '#d0522e']]), 'Speed, 90 s. You glow for 45 s', { rest: ['Items.BOWL', 'BOWL'] }],
  ['MutantSkewer', 'Mutant Skewer', 6, .5, I.skewer(12, '#8a4a7a', '#b06a3a'), 'A surprise: jump, strength, levitation or weakness', { bad: 1 }],
  ['WastelandStew', 'Wasteland Stew', 10, .8, I.bowl(13, '#8a5a2e', [[4, 7, '#d8a060'], [8, 7, '#6f9a4a'], [10, 6, '#9dff2e', 1], [6, 8, '#d0522e']]), 'Regeneration, 12 s. Radiation +40', { rest: ['Items.BOWL', 'BOWL'], bad: 1 }],
  ['YellowcakeSlice', 'Slice of Yellowcake', 6, .4, I.cake(14, '#e0b82a'), 'Haste II, 90 s. Radiation +80, doubled for each slice eaten within 5 min', { always: 1, bad: 1 }],
  ['AshBread', 'Ash Bread', 5, .6, I.bread(15, '#5f5a58'), 'Cures poison, nausea, hunger and weakness', { always: 1 }],
  ['IodineCandy', 'Iodine Candy', 1, .1, I.candy(16, '#9a4ab8'), 'Radiation -60', { always: 1 }],
  ['BitterTonic', 'Bitter Tonic', 1, .1, F.flask(17, '#8a9a3a'), 'Radiation -120. Nausea and weakness 10 s later', { always: 1, drink: 1, rest: ['Items.GLASS_BOTTLE', 'GLASS_BOTTLE'], bad: 1 }],
  ['CoriumChili', 'Corium Chili', 8, .5, I.bowl(18, '#a8321a', [[4, 7, '#ff8a2a', 1], [8, 6, '#ffd35a', 1], [10, 8, '#ff8a2a', 1], [7, 8, '#2a201c']]), 'Strength II, 1 min. Sets you on fire', { rest: ['Items.BOWL', 'BOWL'], bad: 1 }],
  ['BlackCoffee', 'Reactor-Black Coffee', 1, .1, I.cup(19, '#2a1a12'), 'Speed II and haste II, 1 min. Then you crash', { always: 1, drink: 1, bad: 1 }],
  ['SilentSyrup', 'Silent Syrup', 2, .3, F.flask(20, '#7affc0', { hot: '#c9ffe8' }), 'Removes all radiation, and halves it for 3 min', { always: 1, drink: 1, rest: ['Items.GLASS_BOTTLE', 'GLASS_BOTTLE'] }],
];
for (const [name, title, n, sat, art, effect, o] of LIST) {
  const reg = mc.snake(name), im = art.done(); im.save(mc.abs(`${A}textures/item/${reg}.png`)); BOARD.push([reg, im]);
  mc.item(name, title, { p: P, tip: [(o.bad ? '§6' : '§a') + effect], food: { n, sat, ...o } });
}

// ------------------------------------------------------------------ recettes
const K = { b: ['Items.BOWL', 'minecraft:bowl'], s: ['Items.SUGAR', 'minecraft:sugar'], o: ['Items.GLASS_BOTTLE', 'minecraft:glass_bottle'], i: ['Items.IRON_INGOT', 'minecraft:iron_ingot'], B: ['Items.COOKED_BEEF', 'minecraft:cooked_beef'], p: ['Items.BAKED_POTATO', 'minecraft:baked_potato'], w: ['Items.WHEAT', 'minecraft:wheat'], c: ['Items.CARROT', 'minecraft:carrot'], k: ['Blocks.DRIED_KELP_BLOCK', 'minecraft:dried_kelp_block'], h: ['Items.DYE#3', 'minecraft:cocoa_beans'], t: ['Items.STICK', 'minecraft:stick'], m: ['Items.BLAZE_POWDER', 'minecraft:blaze_powder'], e: ['Items.EGG', 'minecraft:egg'], r: ['Items.ROTTEN_FLESH', 'minecraft:rotten_flesh'],
  g: el('DrifterGel', 'drifter_gel'), R: el('CoolantReed', 'coolant_reed'), G: el('GlowSprout', 'glow_sprout'), M: el('MutantMushroomCap', 'mutant_mushroom_cap'), V: el('VioletMushroomCap', 'violet_mushroom_cap'), S: el('SearedFillet', 'seared_fillet'), Y: el('Yellowcake', 'yellowcake'), A: el('FalloutAsh', 'fallout_ash'), C: el('CoriumCrust', 'corium_crust'), a: el('AshShrub', 'ash_shrub'), x: el('SilentExtract', 'silent_extract'), I: el('IodineTablets', 'iodine_tablets'), N: el('RustedMetal', 'rusted_metal') };
const X = (name, rows, n = 1) => craft(name + 'Recipe', mc.snake(name) + '_recipe', rows, Object.fromEntries([...new Set(rows.join(''))].filter(x => x !== ' ').map(x => [x, K[x]])), el(name, mc.snake(name)), n, P);
X('CoolantJelly', ['gsg', 'RoR'], 1); X('FieldRation', ['iBi', 'ipi', 'iwi'], 4); X('DentedCan', ['NrN'], 2); X('GlowSproutSalad', ['GcG', ' b ']); X('MutantSkewer', ['  M', ' V ', 't  '], 2); X('WastelandStew', ['SpM', ' b ']);
X('YellowcakeSlice', ['wYw', 'ses'], 4); X('AshBread', ['wAw'], 2); X('IodineCandy', ['sIs'], 6); X('BitterTonic', ['aka', ' o ']); X('CoriumChili', ['mCm', 'cBc', ' b ']); X('BlackCoffee', ['hhh', 'ama', ' o '], 1); X('SilentSyrup', ['sxs', ' o '], 2);
/** Cuisson : four et fumoir. */
const cook = (from, to, xp) => { for (const [kind, type, time] of [['Smelting', 'smelting', 200], ['Smoking', 'smoking', 100]]) { const n = to + kind, reg = `${mc.snake(to)}_${type}`; mc.recipe(reg, { type: 'minecraft:' + type, category: 'food', experience: xp, cookingtime: time, ingredient: `uranium:${mc.snake(from)}`, result: { id: `uranium:${mc.snake(to)}` } });
  mc.element(n, 'recipe', { reg, path: P, files: [`${D}recipe/${reg}.json`], def: { recipeType: kind, recipeRetstackSize: 1, group: '', unlockingItems: [], cookingBookCategory: 'FOOD', xpReward: xp, cookingTime: time, craftingBookCategory: 'MISC', recipeShapeless: false, [kind.toLowerCase() + 'InputStack']: 'CUSTOM:' + from, [kind.toLowerCase() + 'ReturnStack']: 'CUSTOM:' + to, name: reg, namespace: 'mod' } }); } };
cook('RawGlowfin', 'GrilledGlowfin', .35); cook('IrradiatedFillet', 'SearedFillet', .35); cook('CrawlerClaw', 'BoiledClaw', .35);

// Boites cabossees dans les ruines : coffres ordinaires, villes et bases militaires.
for (const f of ['wasteland_common', 'wasteland_city', 'wasteland_military']) { const F2 = `${D}loot_table/chests/${f}.json`, o = JSON.parse(mc.read(F2)), pool = o.pools[0]; if (!pool.entries.some(e => e.name === 'uranium:dented_can')) { pool.entries.push({ type: 'minecraft:item', name: 'uranium:dented_can', weight: Math.max(1, Math.round(pool.entries.reduce((n, e) => n + (e.weight || 1), 0) / 10)), functions: [{ function: 'minecraft:set_count', count: { type: 'minecraft:uniform', min: 1, max: 3 } }] }); mc.json(F2, o); } }
mc.element('UraniumFoods', 'code', { reg: 'uranium_foods', locked: true, path: P, files: [`${mc.J}UraniumFoods.java`] });
mc.save();
if (process.argv[2]) sheet(BOARD, process.argv[2], { cols: 7, cell: 136 });
if (process.argv[3]) fs.writeFileSync(process.argv[3], '| Aliment | Faim | Saturation | Effet | Risque |\n|---|---|---|---|---|\n' + LIST.map(([n, t, h, s, , e, o]) => `| ${t} (\`${mc.snake(n)}\`) | ${h} | ${s} | ${e} | ${o.bad ? 'oui' : 'non'} |`).join('\n') + '\n');
