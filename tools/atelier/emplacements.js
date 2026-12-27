// Reliques portees (2026-12-27, demande de Paul) : cinq objets de boss, et les textes des anciennes. Effets et emplacements : UraniumRelics.java. MCreator FERME, puis tabs.js.
// node tools/atelier/emplacements.js [planche.png]
const mc = require('./mc.js'), { F, Icon, ramp } = require('./objets.js'), { sheet } = require('./art.js'), { A, J } = mc, BOARD = [];
const steel = ramp('#8b949d'), dark = ramp('#3c424b'), brass = ramp('#b08a3e');
const visor = () => new Icon(41).poly([[3, 3], [8, 1.4], [13, 3], [14, 8], [12, 13], [8, 15], [4, 13], [2, 8]], ramp('#5a6a4a'), (x, y) => 4.6 - (x + y - 8) * .2, .16).rect(3, 7, 10, 2, dark, 1).glow('#8dff3c', [4, 7], [5, 7], [6, 7], [9, 7], [10, 7], [11, 7]).line(8, 2, 8, 6, ramp('#5a6a4a')[5]).line(8, 10, 8, 14, dark[2]).dots(steel[4], [5, 11], [11, 11]);
const band = () => { const k = new Icon(42), cu = ramp('#b06a3a'); k.fill((x, y) => { const d = Math.hypot((x - 8) * .92, (y - 8.6) * 1.1); return d > 3.8 && d < 6.4; }, cu, (x, y) => 4.6 - (x + y - 6) * .24, .14); return k.poly([[5, 1], [11, 1], [12, 4], [8, 6], [4, 4]], steel, (x, y) => 4.4 - (x - 4) * .3).glow('#4da3ff', [7, 2], [8, 3], [9, 2], [8, 4], [3, 9], [12, 11], [6, 13]); };
const dial = () => { const k = new Icon(43); k.fill((x, y) => Math.hypot(x - 8, y - 8) < 6.8, brass, (x, y) => 4.8 - (x + y - 8) * .22, .12).fill((x, y) => Math.hypot(x - 8, y - 8) < 5, dark, () => 1, .1); for (let i = 0; i < 9; i++) { const a = Math.PI * (.8 + i * .175); k.dots(i > 6 ? '#ff4a2a' : '#c9d3da', [Math.round(7.5 + Math.cos(a) * 4), Math.round(7.8 + Math.sin(a) * 4)]); } return k.line(8, 8, 11, 5, '#ff6a4d').glow('#3aa8ff', [7, 9], [8, 9], [7, 10], [8, 10]); };
const feather = () => { const k = new Icon(44), r = ramp('#efe6c4'); k.poly([[13.6, 1], [14.6, 4], [12, 9], [7, 12.4], [4.4, 11.6], [5, 7], [9, 3]], r, (x, y) => 5 - (y - 1) * .16 - Math.abs(x + y - 15) * .12, .1).line(2, 14, 12, 4, '#c9a24a'); return k.dots(r[2], [8, 5], [6, 8], [10, 9], [8, 11]).glow('#fff2a8', [12, 3], [11, 5], [9, 7]); };
const ember = () => { const k = new Icon(45); k.fill((x, y) => Math.hypot(x - 8, y - 8.4) < 6, ramp('#2a2036'), (x, y) => 4 - (x + y - 8) * .22, .2); return k.fill((x, y) => Math.hypot(x - 8, y - 8.4) < 3.4, ramp('#d8c4ff'), (x, y) => 5 - Math.hypot(x - 7, y - 7) * .8, .1).glow('#ffffff', [7, 7], [8, 8]).glow('#ff6ad5', [3, 5], [13, 10]).glow('#6ae8ff', [12, 4], [4, 12]).glow('#8dff3c', [8, 2], [8, 14]); };
const T = 'Worn in its relic slot.';
for (const [name, title, art] of [['VaelkorVisor', "Vaelkor's Visor", visor()], ['StormBand', 'Storm Band', band()], ['CriticalDial', 'Critical Dial', dial()], ['SeraphFeather', 'Seraph Feather', feather()], ['FirstEmber', 'The First Ember', ember()]]) {
  const reg = mc.snake(name), im = art.done(); im.save(mc.abs(`${A}textures/item/${reg}.png`)); BOARD.push([reg, im]);
  mc.item(name, title, { tab: 'Bossescreativetab', p: '~/mob/butin', rarity: 'EPIC', stack: 1, fire: true, glow: name === 'FirstEmber' });
}
/** Les effets sont decrits par UraniumRelics (infobulle) : ces objets ne disent plus « Carry it ». */
const retell = (el, lines) => { const f = `elements/${el}.mod.json`, o = JSON.parse(mc.read(f)), reg = mc.R.mod_elements.find(e => e.name === el).registry_name; o.definition.specialInformation = { fixedValue: lines }; mc.json(f, o); lines.forEach((s, i) => mc.lang(`item.uranium.${reg}.description_${i}`, s)); };
retell('AntidoteCharm', [T, 'It no longer works from the inventory.']); retell('StoppedWatch', [T, 'It no longer works from the inventory.']); retell('ResonantDosimeter', [T, 'It no longer works from the inventory.']);
mc.element('UraniumRelics', 'code', { reg: 'uranium_relics', locked: true, path: '~/mob/butin', files: [`${J}UraniumRelics.java`] });
mc.save();
if (process.argv[2]) sheet(BOARD, process.argv[2], { cols: 5, cell: 136 });
