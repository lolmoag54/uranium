// Bloc « Gunsmith Bench » et sa recette. Les armes, munitions et accessoires sont dans armes.js.
// node tools/atelier/armory.js   MCreator ferme.
const fs = require('fs'), path = require('path'), mc = require('./mc.js'), { cube: c, block, craft, BOARD, M, sheet } = require('./blocks.js'), { Img, hex, h2 } = require('./art.js'), { A, D } = mc;

// ------------------------------------------------------------------ le bloc
const wood = (x, y, w, h, s) => { const g = Math.sin((y + 5 * h2(x >> 3, 0, s)) / 1.6), k = .82 + .16 * g + .12 * h2(x >> 1, y, s); return [...hex('#6b4527').map(v => v * k), 0]; };
block('GunsmithBench', 'Gunsmith Bench', [
  c(1, 0, 1, 2, 11, 2, M.dark), c(13, 0, 1, 2, 11, 2, M.dark), c(1, 0, 13, 2, 11, 2, M.dark), c(13, 0, 13, 2, 11, 2, M.dark), // pieds
  c(3, 2, 2, 10, 1, 12, M.steel), c(1.5, 3, 3, 1, 8, 10, M.panel), c(13.5, 3, 3, 1, 8, 10, M.panel),
  c(3, 6, 2, 10, 5, 11, M.panel, { faces: { north: M.dark } }), c(4, 7, 1.6, 8, 3, .4, M.steel, { thin: true }), c(7, 8, 1.2, 2, 1, .4, M.brass, { thin: true }), // tiroir
  c(0, 11, 0, 16, 2, 16, wood, { faces: { north: M.steel, south: M.steel, east: M.steel, west: M.steel } }), c(0, 13, 0, 16, .4, 1, M.hazard, { thin: true }), // plateau
  c(1, 13, 8, 5, .4, 6, M.cloth('#3b4a3a'), { thin: true }), c(1.6, 13.4, 9, 3.8, .8, 1, M.gun, { thin: true }), c(2, 13.4, 11, 3, .6, .8, M.brass, { thin: true }), c(2, 13.4, 12.4, 3, .6, .8, M.steel, { thin: true }), // tapis et pieces
  c(11, 13, 3, 3, 2, 4, M.paint('#7a2f22', .3)), c(10.6, 15, 3.4, 3.8, 1, 1.2, M.steel), c(10.6, 15, 5.2, 3.8, 1, 1.2, M.steel), c(12, 13.6, 1.6, 1, 1, 1.4, M.steel, { thin: true }), // etau
  c(0, 13, 14.6, 16, 3, 1.4, M.dark), c(1, 13.6, 14.2, 2, 1.8, .4, M.steel, { thin: true }), c(4, 13.6, 14.2, 1, 2, .4, M.copper, { thin: true }), c(6, 13.6, 14.2, 3, 1, .4, M.gun, { thin: true }), c(13, 13.8, 14.2, 2, 1.4, .4, M.lamps(['#ff8a2a', '#7dff5a']), { thin: true, light: 8 }), // panneau d'outils
], { reg: 'gunsmith_bench', tab: 'Weaponscreativetab', p: '~/armes', hard: 3, resist: 10, tier: 'NONE', seed: 5, tip: ['Weapons, ammo, attachments and paint kits.', 'Uses what you carry. No energy needed.'] });
craft('GunsmithBenchRecipe', 'gunsmith_bench_recipe', ['SHS', 'PSP', 'P P'], { S: ['CUSTOM:Steel', 'uranium:steel'], H: ['CUSTOM:SteelHammer', 'uranium:steel_hammer'], P: ['TAG:planks', '#minecraft:planks'] }, ['CUSTOM:GunsmithBench', 'uranium:gunsmith_bench'], 1, '~/armes');

mc.save();
