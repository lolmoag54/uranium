// Tout ce que MCreator doit connaitre du boss ultime : essences, objets, recettes, autel, entite, biome, dimension, codes verrouilles.
// node tools/atelier/ylem.js [planche.png]   (MCreator FERME ; puis ylem_corps.js, puis tabs.js en dernier)
// Comportements : UraniumYlem.java (combat), UraniumGenesis.java (portail, dimension, temple, invocation).
const { mob, box, part, M } = require('./mob.js'), { Img, icon, sheet, hex, mix, mul, clamp, vn, h2 } = require('./art.js'), { cube, block, craft, model } = require('./blocks.js'), { render } = require('./view.js'), mc = require('./mc.js'), { A, D, J } = mc;
const P = '~/mob/ylem', sheets = [], save = (im, id) => { im.save(mc.abs(`${A}textures/item/${id}.png`)); sheets.push([id, im]); };

// ------------------------------------------------------------------ essences : une flamme de verre, l'embleme du boss au coeur
const EMBLEM = { // 7 x 7
  vaelkor: ['...#...', '...#...', '...#...', '...#...', '.#####.', '...#...', '...#...'], donar: ['....##.', '...##..', '..##...', '.#####.', '...##..', '..##...', '.##....'], orlogar: ['.#####.', '#..#..#', '#..#..#', '#..##.#', '#.....#', '#.....#', '.#####.'],
  vesper: ['..#.#..', '.#####.', '.#.#.#.', '.#####.', '..###..', '...#...', '...#...'], rufus: ['..###..', '.#####.', '.#####.', '.......', '.#####.', '.#####.', '..###..'], uriel: ['..###..', '.......', '#..#..#', '##.#.##', '.#####.', '..###..', '...#...'],
};
function essence(hue, rows) {
  const im = new Img(16, 16), c = hex(hue), inside = (x, y) => { const r = Math.hypot(x - 7.5, y - 9.2); if (r < 6.1) return true; const t = (9 - y) / 9; return t > 0 && Math.abs(x - 7.5 - Math.sin(y * .9) * 1.4) < 3.6 * (1 - t) ** .8; };
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
    if (!inside(x, y)) { if ([[1, 0], [-1, 0], [0, 1], [0, -1]].some(([a, b]) => inside(x + a, y + b))) im.set(x, y, mix(mul(c, .22), [12, 10, 18], .45)); continue; }
    const r = Math.hypot(x - 7.5, y - 9.2) / 6.1, l = clamp(.75 - r * .55 + (7 - x) * .025 + (8 - y) * .035 + (vn(x / 2.2, y / 2.2, 5) - .5) * .35, .12, 1); im.set(x, y, l < .5 ? mix(mul(c, .28), c, l * 2) : mix(c, [255, 255, 255], (l - .5) * .9));
  }
  rows.forEach((s, j) => [...s].forEach((ch, i) => { if (ch === '#') { const x = 4 + i, y = 6 + j; im.set(x, y, j < 3 ? [255, 255, 255] : mix([255, 255, 255], c, .22)); if (rows[j + 1]?.[i] !== '#' && inside(x, y + 1)) im.set(x, y + 1, mul(c, .30)); } })); im.set(5, 5, [255, 255, 255]); return im;
}
const BOSS = [['Vaelkor', 'vaelkor', '#ff8a1e', 'It still wants to melt something.'], ['Donar', 'donar', '#4fb4ff', 'Hold it to your ear: a storm, very far away.'], ['Orlogar', 'orlogar', '#3fe6a4', 'It ticks. Backwards.'], ['Vesper', 'vesper', '#ff4f98', 'Smells of cherry and metal.'], ['Rufus', 'rufus', '#ff3440', 'Two halves that must never touch.'], ['Uriel', 'uriel', '#ffd98a', 'You cannot look at it for long.']];
for (const [n, id, hue, tip] of BOSS) { mc.item(n + 'Essence', `Essence of ${n}`, { p: P + '/essences', rarity: 'EPIC', stack: 16, tip: [tip, `Left behind by ${n}.`], fire: true }); save(essence(hue, EMBLEM[id]), id + '_essence'); }

// ------------------------------------------------------------------ quintessence, germe, cle
const round = (R, f) => { const im = new Img(16, 16); for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) { const dx = x - 7.5, dy = y - 7.5, c = f(dx, dy, Math.hypot(dx, dy), Math.atan2(dx, -dy)); if (c) im.set(x, y, c); } return im; };
const six = BOSS.map(b => hex(b[2]));
mc.item('PrimordialQuintessence', 'Primordial Quintessence', { p: P, rarity: 'EPIC', stack: 1, glow: true, fire: true, tip: ['Six deaths, and the one thing they had in common.', 'Forge it with every metal you have mastered.'] });
save(round(7, (x, y, r, a) => { if (r > 7.6) return null; if (r > 6.7) return [16, 12, 24]; const s = ((a + r * .42) / (Math.PI * 2) * 6 + 12) % 6, i = Math.floor(s), c = six[i], e = Math.abs(s - i - .5); return r < 1.5 ? [255, 255, 255] : r < 2.6 ? mix(c, [255, 255, 255], .75) : mix(mix(c, [10, 8, 18], clamp((e - .28) * 2.6)), [255, 255, 255], clamp(.32 - r * .05 - (x + y) * .02)); }), 'primordial_quintessence');
mc.item('SingularitySeed', 'Singularity Seed', { p: P, rarity: 'EPIC', stack: 1, glow: true, fire: true, tip: ['Everything that was, folded into something you can hold.', 'Set it on the Genesis Altar, before the first second.'] });
save(round(7, (x, y, r) => { const u = x * .94 + y * .34, v = -x * .34 + y * .94, d = Math.hypot(u, v * 3.1), front = v > -.1; if (d > 5.2 && d < 7.7 && (front || r > 3.4)) return mix([255, 244, 206], [226, 120, 28], clamp((d - 5.2) / 2.5)); if (r < 3.5) return r > 2.9 ? [122, 92, 220] : [4, 2, 10]; if (r < 4.3) return mix([255, 255, 255], [150, 120, 255], .35); return null; }), 'singularity_seed');
mc.item('HorizonKey', 'Horizon Key', { p: P, rarity: 'RARE', stack: 1, fire: true, tip: ['Set it on the altar of Ylem, in the Wasteland: the gate behind it opens, and stays open.', 'Or build your own gate of Horizon Frames, 5 wide and 7 high inside, and right click it.', 'Right click the gate again to close it. The key is never used up.'] });
save(icon(['...ggggg....', '..gwkkkwg...', '.gwkkkkkwg..', '.gkkkpkkkg..', '.gkkpppkkg..', '.gkkkpkkkg..', '.gwkkkkkwg..', '..gwkkkwg...', '...ggagg....', '.....a......', '.....abb....', '.....a......', '.....abbb...', '.....a......'], { g: '#d8a63a', w: '#ffe9a8', k: '#0a0614', p: '#b08cff', a: '#c08a28', b: '#8a5a18' }), 'horizon_key');

// ------------------------------------------------------------------ recettes : toutes les essences, puis tous les metaux
const C = (el, id) => ['CUSTOM:' + el, 'uranium:' + id], key = o => o;
craft('PrimordialQuintessenceRecipe', 'primordial_quintessence_recipe', ['vdo', 'sss', 'pru'], { v: C('VaelkorEssence', 'vaelkor_essence'), d: C('DonarEssence', 'donar_essence'), o: C('OrlogarEssence', 'orlogar_essence'), s: C('Steel', 'steel'), p: C('VesperEssence', 'vesper_essence'), r: C('RufusEssence', 'rufus_essence'), u: C('UrielEssence', 'uriel_essence') }, C('PrimordialQuintessence', 'primordial_quintessence'), 1, P);
craft('SingularitySeedRecipe', 'singularity_seed_recipe', ['lzt', 'uqb', 'rpk'], { l: C('Lingotdeplomb', 'lingotdeplomb'), z: C('Zicronium', 'zicronium'), t: C('Thoriumingot', 'thoriumingot'), u: C('Enricheduranium', 'enricheduranium'), q: C('PrimordialQuintessence', 'primordial_quintessence'), b: C('Bismuthingot', 'bismuthingot'), r: C('Isolatedradiumingot', 'isolatedradiumingot'), p: C('Poloniumingot', 'poloniumingot'), k: C('Plutoniumingot', 'plutoniumingot') }, C('SingularitySeed', 'singularity_seed'), 1, P);
craft('HorizonKeyRecipe', 'horizon_key_recipe', ['ses', 'ene', 'ses'], { s: C('SteelPlate', 'steel_plate'), e: ['Items.ENDER_EYE', 'minecraft:ender_eye'], n: ['Items.NETHER_STAR', 'minecraft:nether_star'] }, C('HorizonKey', 'horizon_key'), 1, P);

// ------------------------------------------------------------------ autel : une vasque d'obsidienne et d'or, vide au centre
const obs = M.paint('#1a1626', 0), gold = M.paint('#c8942e', 0), pale = M.glow('#ffe2a0'), claws = [[1, 1], [12, 1], [1, 12], [12, 12]];
block('GenesisAltar', 'Genesis Altar', [cube(1, 0, 1, 14, 2, 14, obs), cube(2, 2, 2, 12, 1, 12, gold), cube(4, 3, 4, 8, 5, 8, obs), ...[[7, 3, 3.4, 2, 5, .6], [7, 3, 12, 2, 5, .6], [3.4, 3, 7, .6, 5, 2], [12, 3, 7, .6, 5, 2]].map(([x, y, z, w, h, d]) => cube(x, y, z, w, h, d, pale, { light: 12 })),
  cube(3, 8, 3, 10, 1, 10, gold), cube(1, 9, 1, 14, 2, 14, obs), cube(4, 11, 4, 8, .4, 8, pale, { light: 15 }), ...[[1, 1, 14, 1.4], [1, 13.6, 14, 1.4]].map(([x, z, w, d]) => cube(x, 11, z, w, 1, d, gold)), ...[[1, 2.4, 1.4, 11.2], [13.6, 2.4, 1.4, 11.2]].map(([x, z, w, d]) => cube(x, 11, z, w, 1, d, gold)), ...claws.map(([x, z]) => cube(x + .5, 12, z + .5, 2, 3.4, 2, obs)), ...claws.map(([x, z]) => cube(x + .9, 15.4, z + .9, 1.2, .6, 1.2, pale, { light: 15 }))],
  { p: P, rot: false, hard: 50, resist: 1200, light: 10, seed: 9, sound: 'NETHERITE_BLOCK', tip: ['Found in the Temple of the First Second.', 'It waits for a Singularity Seed.'] });

// ------------------------------------------------------------------ grand portail : blocs du cadre
const L = { light: 15 }, edge = (x, y, w, h) => Math.min(x, y, w - 1 - x, h - 1 - y);
const RUNE = ['..#..#..', '.######.', '.#.##.#.', '...##...', '.#.##.#.', '.##..##.', '..####..', '...##...'], framed = (x, y, w, h, s) => {
  const e = edge(x, y, w, h), n = vn(x / 5, y / 5, s); if (e < 5) return [...mul(hex(e === 0 || e === 4 ? '#6d4a14' : e < 3 ? '#e0ac46' : '#b98228'), .8 + .4 * n), 0]; if (e === 5) return [...hex('#0a0712'), 0];
  const c = RUNE[Math.floor((y - 16) / 4)]?.[Math.floor((x - 16) / 4)]; if (c === '#') return [...mix(hex('#b08cff'), [255, 255, 255], .25 + .3 * n), 1]; return [...mul(hex('#241b38'), .55 + .8 * n), 0]; };
block('HorizonFrame', 'Horizon Frame', [cube(0, 0, 0, 16, 16, 16, framed)], { p: P, rot: false, hard: 25, resist: 1200, light: 7, seed: 3, sound: 'NETHERITE_BLOCK', tip: ['28 of them make the Horizon Gate:', 'a full rectangle, 7 wide and 9 high.', 'Open it with a Horizon Key.'] });
craft('HorizonFrameRecipe', 'horizon_frame_recipe', ['lol', 'ogo', 'lol'], { l: C('Blockdeplomb', 'blockdeplomb'), o: ['Blocks.OBSIDIAN', 'minecraft:obsidian'], g: ['Blocks.GOLD_BLOCK', 'minecraft:gold_block'] }, C('HorizonFrame', 'horizon_frame'), 8, P);

// ------------------------------------------------------------------ trophee : la tete de Ylem sur un socle
const mask = M.paint('#1f1a2c', 0), crown = (x, y, z, h, m = gold) => [cube(x, y, z, 1.4, h * .55, 1.4, m), cube(x + .25, y + h * .55, z + .25, .9, h * .3, .9, m), cube(x + .45, y + h * .85, z + .45, .5, h * .15, .5, m)], sym = (x, y, z, w, h, d, m, o) => [cube(x, y, z, w, h, d, m, o), cube(16 - x - w, y, z, w, h, d, m, o)];
block('YlemTrophy', 'Head of Ylem', [cube(1, 0, 1, 14, 2, 14, obs), cube(1.6, 2, 1.6, 12.8, .8, 12.8, gold), cube(3, 2.8, 3, 10, 2.2, 10, obs), cube(4, 3.3, 2.7, 8, 1.2, .3, pale, L), cube(6, 5, 6, 4, 2, 4, gold), // socle, cou
  cube(4, 7, 4.6, 8, 11, 8, mask), ...sym(3.8, 9.6, 3.2, 3.9, 8.6, 1.4, obs), ...sym(4.6, 6.4, 3.5, 3, 3.2, 1.6, obs), cube(7.7, 6, 3.7, .6, 12.4, .8, pale, L), ...sym(4.6, 14, 2.9, 2.6, .8, .3, pale, L), ...sym(5.2, 12, 2.95, 1.8, .6, .25, pale, L), ...sym(4.2, 15.2, 2.6, 3.4, .9, 1.2, gold), cube(7, 16, 2.7, 2, 4.4, 1.2, gold), // masque fendu, yeux, front
  ...sym(3.3, 7.4, 5.4, .7, 8.6, 5, gold), cube(3.2, 18, 3.4, 9.6, 1.5, 9.8, gold), ...crown(7.3, 19.5, 3.6, 11), ...[[4.8, 9, 4], [3.4, 7, 6.4], [3.6, 6, 9]].flatMap(([x, h, z], i) => [...crown(x, 19.5, z, h, i % 2 ? gold : obs), ...crown(16 - x - 1.4, 19.5, z, h, i % 2 ? gold : obs)]), ...crown(7.3, 19.5, 11, 7, obs), // couronne
  ...sym(.6, 15.4, 8, 3.4, 1.6, 1.6, obs), ...sym(-1.6, 16.6, 8.3, 2.4, 1.4, 1.3, obs), ...sym(-2.8, 17.8, 8.5, 1.4, 4.4, 1, obs), ...sym(-3.1, 22.2, 8.7, .9, 3, .6, gold), ...sym(1.4, 11.6, 9.6, 2.2, 1.1, 1.1, obs), ...sym(-.4, 11.2, 10.4, 1.9, .8, .8, gold)], // cornes
  { p: P, rot: true, hard: 5, resist: 1200, light: 9, seed: 21, sound: 'NETHERITE_BLOCK', tip: ['The matter before matter, on your shelf.', 'Proof that you beat everything there is.'] });

// ------------------------------------------------------------------ Axis (modele et icone : boss_armes.js) : etiquette
{ const id = 'axis_blade';
  const T = mc.R.tag_elements['ITEMS:minecraft:swords'] = mc.R.tag_elements['ITEMS:minecraft:swords'] || [], F = 'src/main/resources/data/minecraft/tags/item/swords.json', o = JSON.parse(mc.read(F)); if (!T.includes('~AxisBlade@CUSTOM:AxisBlade')) T.push('~AxisBlade@CUSTOM:AxisBlade'); if (!o.values.includes('uranium:' + id)) { o.values.push('uranium:' + id); mc.json(F, o); } }

// ------------------------------------------------------------------ musiques (tools/atelier/musique_ylem.js) et disque
{ const S = `${J}init/UraniumModSounds.java`, sj = `${A}sounds.json`, o = JSON.parse(mc.read(sj)), secs = 275.6; for (const [n, cat] of [['ylem_phase1', 'music'], ['ylem_phase2', 'music'], ['ylem_phase3', 'music'], ['ylem_phase4', 'music'], ['ylem_phase5', 'music'], ['disc_ylem', 'record']]) { o[n] = { sounds: [{ name: 'uranium:' + n, stream: true }] }; if (!mc.R.sound_elements.some(e => e.name === n)) mc.R.sound_elements.push({ name: n, files: [n], category: cat }); mc.line(S, `\tpublic static final DeferredHolder<SoundEvent, SoundEvent> ${n.toUpperCase()} = REGISTRY.register("${n}", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("uranium", "${n}")));`, /REGISTRY\.register\("/); } mc.json(sj, o);
  const y = s => s.replace(/DiscUriel/g, 'DiscYlem').replace(/disc_uriel/g, 'disc_ylem'), d = JSON.parse(y(mc.read('elements/DiscUriel.mod.json'))).definition; Object.assign(d, { musicDiscDescription: 'Uranium - Ylem, the First Matter', musicDiscLengthInTicks: Math.round(secs * 20) }); mc.write(`${J}item/DiscYlemItem.java`, y(mc.read(`${J}item/DiscUrielItem.java`))); mc.json(`${D}jukebox_song/disc_ylem.json`, { ...JSON.parse(y(mc.read(`${D}jukebox_song/disc_uriel.json`))), length_in_seconds: secs });
  mc.json(`${A}items/disc_ylem.json`, { model: { type: 'minecraft:model', model: 'uranium:item/disc_ylem' } }); mc.json(`${A}models/item/disc_ylem.json`, { parent: 'item/generated', textures: { layer0: 'uranium:item/disc_ylem' } }); mc.element('DiscYlem', 'item', { path: '~/mob/disques', def: d, files: [`${A}items/disc_ylem.json`, `${A}models/item/disc_ylem.json`, `${D}jukebox_song/disc_ylem.json`, `${J}item/DiscYlemItem.java`] });
  mc.lang('item.uranium.disc_ylem', 'Music Disc'); mc.lang('item.uranium.disc_ylem.desc', 'Uranium - Ylem, the First Matter'); mc.initItem('disc_ylem', 'register("disc_ylem", DiscYlemItem::new)');
  save(round(7, (x, y0, r, a) => { const v = y0 * 1.25; r = Math.hypot(x, v); if (r > 7.4) return null; if (r > 6.5) return [14, 10, 22]; if (r < 1) return [6, 4, 12]; if (r < 3.1) return six[Math.floor((a / (Math.PI * 2) * 6 + 12) % 6)]; const k = Math.floor(r * 2) % 2; return mix([34, 26, 54], [92, 78, 140], (k ? .25 : 0) + (Math.abs(((a + 4) % Math.PI) - 1.2) < .35 ? .6 : 0)); }), 'disc_ylem'); }

// ------------------------------------------------------------------ entite : le vrai corps est dessine par UraniumForgeClient ; ce modele simple sert de remplacant dans MCreator
const both = f => [f(1, 'l'), f(-1, 'r')].flat(), o2 = M.gun, g2 = M.brass;
mob({
  name: 'Ylem', reg: 'ylem', title: 'Ylem, the First Matter', atlas: 256, size: [3.4, 9.5], shadow: 0, bar: 'WHITE', hp: 1024, armor: 0, dmg: 20, speed: 0.3, sight: 64, xp: 0, weight: 1, gait: [1, 1], biomes: [], look: [], still: true, fireproof: true, dir: P, data: ['attack', 'phase', 'poise'],
  snd: ['block.beacon.ambient', 'entity.wither.hurt', 'entity.wither.death', 'block.amethyst_block.step'], drops: [],
  parts: [part('ylem', null, [0, 24, 0]), part('hips', 'ylem', [0, -78, 0], [box(-11, -4, -8, 22, 10, 16, o2), box(-9, 6, -6, 18, 44, 2, M.cloth('#1a0f33')), box(-3, 6, -3, 6, 60, 6, o2)]), part('chest', 'hips', [0, -26, 0], [box(-23, -28, -13, 46, 12, 17, o2), box(-16, -18, -14, 32, 26, 8, g2), box(-7, -15, -14, 14, 14, 8, M.glow('#ffe2a0'))]), part('head', 'chest', [0, -30, 0], [box(-6, -20, -8, 12, 20, 14, o2), box(-1, -20, -8.6, 2, 20, 1, M.glow('#ffe2a0')), box(-7, -26, -6, 14, 6, 12, g2)]),
    ...both((s, n) => [part('arm_' + n, 'chest', [31 * s, -20, 0], [box(-7, -4, -7, 14, 30, 14, o2)]), part('fore_' + n, 'arm_' + n, [6 * s, 26, 0], [box(-7, 0, -7, 14, 32, 14, g2)])])],
  anims: { idle: { len: 4, loop: true, tracks: { ylem: { pos: [[0, 0, 0, 0], [2, 0, 2, 0], [4, 0, 0, 0]] } } } },
  egg: [['....gggg....', '..ggkkkkgg..', '.gkkkkkkkkg.', '.gkkwkkwkkg.', 'gkkkkwwkkkkg', 'gokkwppwkkbg', 'gkkkwppwkkkg', 'gkkkkwwkkkkg', '.gkkwkkwkkg.', '.gtkkkkkkrg.', '..ggkkkkgg..', '....gggg....'], { g: '#d8a63a', k: '#120c20', w: '#ffe9a8', p: '#ffffff', o: '#ff8a1e', b: '#4fb4ff', t: '#3fe6a4', r: '#ff4f98' }],
});

// ------------------------------------------------------------------ biome et dimension : copies de l'Empyree (vide total), la feature dessine le temple
const SKY = -16185320, swap = s => s.replace(/empyrean_void/g, 'first_void').replace(/empyrean/g, 'first_second').replace(/EmpyreanVoid/g, 'FirstVoid').replace(/Empyrean Void/g, 'First Void').replace(/#1a1830/g, '#090818').replace(/-15067088/g, String(SKY)), R = 'src/main/resources/data/uranium/';
for (const f of ['dimension/#.json', 'dimension_type/#.json', 'worldgen/configured_feature/#_terrain.json', 'worldgen/placed_feature/#_terrain.json', 'neoforge/biome_modifier/#_terrain.json']) mc.write(R + f.replace('#', 'first_second'), swap(mc.read(R + f.replace('#', 'empyrean'))));
mc.write(R + 'worldgen/biome/first_void.json', swap(mc.read(R + 'worldgen/biome/empyrean_void.json')));
mc.element('FirstVoid', 'biome', { path: '~/dimension_biome', def: JSON.parse(swap(mc.read('elements/EmpyreanVoid.mod.json'))).definition, files: [R + 'worldgen/biome/first_void.json'] }); mc.lang('biome.uranium.first_void', 'First Void');
mc.element('FirstSecond', 'dimension', { path: '~/dimension_biome', locked: true, def: JSON.parse(swap(mc.read('elements/Empyrean.mod.json'))).definition, files: [R + 'dimension_type/first_second.json', R + 'dimension/first_second.json'] });
for (const n of ['UraniumYlem', 'UraniumGenesis', 'UraniumPitchblende']) mc.element(n, 'code', { path: P, locked: true, files: [`${J}${n}.java`] });

mc.save();
if (process.argv[2]) sheet([...sheets, ['egg', Img.load(mc.abs(`${A}textures/item/ylem_spawn_egg.png`))], ...require('./blocks.js').BOARD], process.argv[2], { cols: 6, cell: 208 });
