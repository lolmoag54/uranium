// Securite (2026-12-30, demande de Paul) : porte a badge, lecteur, digicode, laser, sirene, camera, porte, mur et verre blindes. Idees de SecurityCraft, dessins et code du mod.
// MCreator FERME, apres datacenter.js. node tools/atelier/securite.js [planche.png]      Logique : UraniumSecurity.java ; les classes d'ici ne font qu'en heriter.
const mc = require('./mc.js'), { cube: c, block, model, blockModel, craft, BOARD, M, FACES } = require('./blocks.js'), { Img, sheet, hex, h2 } = require('./art.js'), { A, D, J, UP } = mc;
const TAB = 'Uraniumstorage', P = '~/computing/security', el = (e, r) => ['CUSTOM:' + e, 'uranium:' + r], n = k => Array.from({ length: k }, (_, i) => i);
const CYAN = '#5ad8ff', GREEN = '#58d26e', AMBER = '#ffb84a', RED = '#ff4b3a', STEEL = M.paint('#7d868f', .12), BLACK = M.paint('#23272d', .1), SHELL = M.paint('#343a42', .18);
const px = f => Object.assign((x, y, w, h, s) => { const r = f(x, y, w, h, s); return typeof r === 'string' ? [...hex(r), 0] : r; }, { px: 8 }), glow = col => [...hex(col), 1];
const lamp = (on, col) => on ? M.glow(col) : M.gun, L = (on, k = 12) => on ? { light: k, thin: true } : { thin: true };

// ------------------------------------------------------------------ appareils muraux : adosses a z = 16, facade au nord. (on) => cubes
const reader = on => [
  c(5, 3, 14, 6, 10, 2, SHELL), c(5.5, 3.6, 13.5, 5, 8.8, .6, BLACK), c(6, 8, 13.3, 4, 3.6, .3, px((x, y, w, h) => { const s = on ? GREEN : CYAN, a = Math.hypot(x - 15.5, y - h * .8); return y < 2 || y > h - 3 || x < 2 || x > w - 3 ? '#0b0d10' : (a > 6 && a < 8 || a > 11 && a < 13 || a > 16 && a < 18) && y < h * .8 ? glow(s) : a < 3 ? glow(s) : [...hex('#0d1c22'), .7]; }), { light: 11 }),
  c(5.8, 5, 13.1, 4.4, 1.2, .6, STEEL), c(6.2, 5.45, 13, 3.6, .3, .3, M.poly, { thin: true }), c(6, 6.8, 13.3, 1.2, .5, .3, on ? M.gun : M.glow(RED), L(!on)), c(8.8, 6.8, 13.3, 1.2, .5, .3, lamp(on, GREEN), L(on)),
];
const keypad = on => [
  c(4.5, 3, 14, 7, 10, 2, SHELL), c(5, 3.5, 13.6, 6, 9, .5, BLACK), c(5.5, 10, 13.4, 5, 1.9, .3, px((x, y, w, h) => y < 2 || y > h - 3 || x < 2 || x > w - 3 ? '#0b0d10' : x % 9 > 2 && x % 9 < 7 && y > 5 && y < 10 ? glow(on ? GREEN : AMBER) : [...hex(on ? '#0c2a1a' : '#2c1d08'), .7]), { light: 11 }),
  ...n(12).map(i => c(5.6 + (i % 3) * 1.7, 8.1 - Math.floor(i / 3) * 1.45, 13.3, 1.4, 1.1, .4, i === 9 ? M.paint('#b8352a', .05) : i === 11 ? M.paint('#3f8f4e', .05) : STEEL)),
];
const laser = on => [
  c(3.5, 3.5, 14.4, 9, 9, 1.6, SHELL), c(4.5, 4.5, 11, 7, 7, 3.4, M.panel), c(5, 5, 9.4, 6, 6, 1.6, BLACK), c(6, 6, 8.6, 4, 4, .8, STEEL), c(6.8, 6.8, 8.2, 2.4, 2.4, .5, M.glow(on ? RED : '#ff6a4d'), { light: 14 }),
  ...n(3).map(i => c(4.2, 5.4 + i * 1.8, 11.4, .4, .9, 2.4, M.copper, { thin: true })), ...n(3).map(i => c(11.4, 5.4 + i * 1.8, 11.4, .4, .9, 2.4, M.copper, { thin: true })), c(7, 11.5, 11.6, 2, .5, 1.6, lamp(on, RED), L(on)), c(5, 3.7, 14.1, 6, .5, .4, M.hazard, { thin: true }),
];
const siren = on => [
  c(4, 3, 14.2, 8, 10, 1.8, SHELL), c(4.8, 3.6, 13, 6.4, 3.4, 1.4, BLACK, { faces: { north: M.vent } }), c(5, 7.6, 12.4, 6, .7, 2, STEEL), c(5.4, 8.2, 11.4, 5.2, 3.8, 2.9, on ? M.glow(RED) : M.paint('#7a1f18', .02), { ...(on ? { light: 15 } : {}) }),
  c(5.2, 12, 11.8, 5.6, .6, 2.6, STEEL), c(7.7, 8.2, 11.1, .6, 3.8, .4, M.gun), c(5, 8.2, 12.6, .4, 3.8, .6, M.gun, { thin: true }), c(10.6, 8.2, 12.6, .4, 3.8, .6, M.gun, { thin: true }),
];
const camera = () => [
  c(5.5, 6, 14.8, 5, 6, 1.2, SHELL), c(7.2, 9, 11, 1.6, 1.6, 4, STEEL), c(6.9, 8.2, 9.6, 2.2, 1.2, 2.2, M.gun), c(5.4, 4.6, 3.6, 5.2, 4, 8.6, M.paint('#8a9198', .25)), c(5, 8.4, 2.4, 6, .6, 9.8, STEEL), c(5.9, 5, 3, 4.2, 3.2, .8, BLACK),
  c(6.8, 5.4, 2.5, 2.4, 2.4, .7, px((x, y, w, h) => { const a = Math.hypot(x - w / 2 + .5, y - h / 2 + .5); return a > 9.5 ? '#0b0d10' : a > 7 ? '#59626c' : x < w / 2 && y < h / 2 && a < 5 && a > 3 ? glow('#9fe4ff') : a < 3 ? [...hex('#12465c'), .8] : '#0e1a22'; }), { light: 6 }),
  c(9.3, 5.2, 2.8, .5, .5, .3, M.glow(RED), { light: 14, thin: true }), c(5.3, 5, 6, .15, 1, 4, M.hazard, { thin: true }), c(10.55, 5, 6, .15, 1, 4, M.hazard, { thin: true }),
];
/** Meme taille que le digicode : objectif et projecteur infrarouge en haut, visage en points sur l'ecran, voyant en bas. */
const FACE = ['..#####..', '.#.....#.', '#.......#', '#.#...#.#', '#...#...#', '#...#...#', '#..###..#', '.#.....#.', '..#####..'];
const face = on => [
  c(4.5, 3, 14, 7, 10, 2, SHELL), c(5, 3.5, 13.6, 6, 9, .5, BLACK), c(5.4, 4.9, 13.4, 5.2, 5.4, .3, px((x, y, w, h) => { const s = on ? GREEN : CYAN, i = Math.floor((x - 7) / 3), j = Math.floor((y - 8) / 3), e = Math.min(x, w - 1 - x), f = Math.min(y, h - 1 - y); if (e < 2 || f < 2) return '#0b0d10'; if ((e === 3 && f < 10 && f > 2) || (f === 3 && e < 10 && e > 2)) return glow(s); if (FACE[j] && FACE[j][i] === '#') return (x - 7) % 3 < 2 && (y - 8) % 3 < 2 ? glow(s) : [...hex('#12333c'), .7]; return !on && y === 22 ? [...hex('#2f8fa8'), .8] : [...hex(on ? '#0c2a1a' : '#0d1c22'), .7]; }), { light: 11 }),
  c(6.7, 10.8, 13.2, 1.6, 1.4, .5, px((x, y, w, h) => { const a = Math.hypot(x - w / 2 + .5, y - h / 2 + .5); return a > 5.5 ? '#59626c' : a > 4 ? '#0b0d10' : a < 1.6 ? glow('#9fe4ff') : '#0e1a22'; })), ...n(2).map(i => c(5.5 + i * 2.9, 11, 13.35, .9, 1, .3, px((x, y) => x % 3 && y % 3 ? '#5a1d2a' : '#15181c'))), c(9.9, 11.1, 13.35, .7, .7, .3, M.glow(RED), { light: 13, thin: true }),
  c(5.6, 3.9, 13.4, 4.8, .5, .3, lamp(on, GREEN), L(on)),
];
const PANELS = [ // [element, titre, cubes, source de signal, boite, infobulles]
  ['BadgeReader', 'Badge Reader', reader, true, [5, 3, 13, 11, 13, 16], ['Redstone signal for 3 seconds when an accepted badge is shown.', 'The owner sneaks and right-clicks with a badge to accept or remove it.']],
  ['Keypad', 'Keypad', keypad, true, [4.5, 3, 13, 11.5, 13, 16], ['Redstone signal for 3 seconds with the right code, 4 to 8 digits.', 'The owner chooses the code. Three mistakes lock it for 30 seconds.']],
  ['LaserEmitter', 'Laser Emitter', laser, true, [3.5, 3.5, 8, 12.5, 12.5, 16], ['Two of them face to face, up to 8 blocks apart, watch the way.', 'A player who is not accepted cuts the beam: redstone, sirens and console alert.']],
  ['SecuritySiren', 'Security Siren', siren, false, [4, 3, 11, 12, 13, 16], ['Sounds with redstone, or when a laser within 24 blocks is crossed.', 'Its owner silences it with a right-click.']],
  ['SecurityCamera', 'Security Camera', camera, false, [5, 4.5, 2, 11, 12, 16], ['Watched from the CAMERAS tab of an operations console within 64 blocks.']],
  ['FaceReader', 'Face Reader', face, true, [4.5, 3, 13, 11.5, 13, 16], ['Redstone signal while a known person looks at it, up to 2 blocks away. No click, no badge to lose.', 'The owner sneaks and right-clicks with a badge to add or remove its owner.']],
];

// ------------------------------------------------------------------ portes : battant de 3 d'epaisseur contre z = 16, charniere a gauche (x = 0), pareil des deux cotes
const glass = (x, y, w, h) => [255, 0, (x + y) % 40 < 5 || (x + y) % 40 === 8 ? 254 : 255, 1];
const glassy = tex => { const f = mc.abs(`${A}textures/block/${tex}.png`), im = Img.load(f); for (let y = 0; y < im.h; y++) for (let x = 0; x < im.w; x++) { const q = im.get(x, y); if (q[0] === 255 && q[1] === 0 && q[2] >= 254) im.set(x, y, q[2] === 255 ? [110, 160, 185, 40] : [215, 235, 245, 85]); } im.save(f); };
const both = (x, y, w, h, d, m, o) => [c(x, y, 13 - d, w, h, d, m, o), c(x, y, 16, w, h, d, m, o)];
const badgeDoor = (top, on) => top
  ? [c(0, 0, 13, 2.4, 16, 3, M.dark), c(13.6, 0, 13, 2.4, 16, 3, M.dark), c(2.4, 14, 13, 11.2, 2, 3, M.dark), c(2.4, 0, 14.2, 11.2, 14, .6, glass, { skip: ['up', 'down', 'east', 'west'] }), ...both(3, 14.6, 10, .7, .15, M.hazard, { thin: true }), c(-.1, 9, 12.8, .9, 3, 3.4, STEEL)]
  : [c(0, 0, 13, 2.4, 16, 3, M.dark), c(13.6, 0, 13, 2.4, 16, 3, M.dark), c(2.4, 0, 13, 11.2, 5, 3, SHELL), c(2.4, 5, 14.2, 11.2, 11, .6, glass, { skip: ['up', 'down', 'east', 'west'] }), ...both(2.8, .8, 10.4, 3.2, .2, M.panel), c(-.1, 3, 12.8, .9, 3, 3.4, STEEL),
    ...both(12.6, 9, 3, 6, .5, BLACK), ...both(13, 12.4, 2.2, 2, .7, on ? M.glow(GREEN) : M.glow(RED), { light: 13, thin: true }), ...both(13, 11.2, 2.2, .4, .65, STEEL, { thin: true }), ...both(12.9, 5.6, .8, 3, 1, STEEL)];
const plate = M.paint('#59616b', .3), armoredDoor = (top, on) => top
  ? [c(0, 0, 13, 16, 16, 3, plate), ...both(1, 9, 14, 5.6, .35, M.dark), ...both(3.6, 10.6, 8.8, 2.2, .45, px((x, y) => (x + y) % 9 === 0 ? '#2f4a58' : '#101a20'), { thin: true }), ...both(1, 6.6, 14, 1, .3, M.hazard, { thin: true }), c(-.1, 5, 12.7, 1.4, 4, 3.6, STEEL), ...n(4).flatMap(i => both(2 + i * 3.7, 1.2, 1, 1, .25, STEEL)), ...both(11.6, 2.8, 2.4, 2.4, .3, lamp(true, on ? GREEN : RED), { light: 12, thin: true })]
  : [c(0, 0, 13, 16, 16, 3, plate), ...both(1, 1.4, 14, 5, .35, M.dark), c(-.1, 5, 12.7, 1.4, 4, 3.6, STEEL), ...both(5, 10.6, 6, 1, 1.2, STEEL), ...both(7.5, 8.1, 1, 6, 1.2, STEEL), ...both(7, 10.1, 2, 2, 1.5, M.brass), ...both(11, 10.4, 4.4, 1.4, .6, M.gun), ...n(4).flatMap(i => both(2 + i * 3.7, 7, 1, 1, .25, STEEL))];
const flip = l => l.map(b => ({ ...b, p: [16 - b.p[0] - b.s[0], b.p[1], b.p[2]] }));
const S = .42, HELD = { gui: { rotation: [15, 205, 0], translation: [0, -3.2, 0], scale: [S, S, S] }, ground: { translation: [0, 1, 0], scale: [.25, .25, .25] }, fixed: { rotation: [0, 180, 0], translation: [0, -3.4, 0], scale: [S, S, S] }, thirdperson_righthand: { rotation: [70, 45, 0], translation: [0, 1, 0], scale: [.25, .25, .25] }, thirdperson_lefthand: { rotation: [70, 45, 0], translation: [0, 1, 0], scale: [.25, .25, .25] }, firstperson_righthand: { rotation: [0, 200, 0], translation: [0, -1, 0], scale: [.3, .3, .3] }, firstperson_lefthand: { rotation: [0, 200, 0], translation: [0, -1, 0], scale: [.3, .3, .3] } };
const DOORS = [
  ['BadgeDoor', 'Badge Door', badgeDoor, 5, ['Right-click with an accepted access badge in your hand. Closes by itself.', 'The owner sneaks and right-clicks with a badge to accept or remove it.']],
  ['ArmoredDoor', 'Armored Door', armoredDoor, 10, ['Only its owner can break it, and explosions do not.', 'Opens with a badge, face or code reader of its owner within 4 blocks. Deaf to redstone.']],
];

// ------------------------------------------------------------------ ecriture
/** Bloc verrouille : MCreator l'oublie dans ses listes d'outils (voir computer.js). La classe se reduit a un heritage. */
function own(name, reg, tip, parent, args, sound) {
  mc.write(`${J}block/${name}Block.java`, `package net.mcreator.uranium.block;

import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.network.chat.Component;

import net.mcreator.uranium.init.UraniumModBlocks;
import net.mcreator.uranium.UraniumSecurity;

import java.util.function.Consumer;

/** Genere par tools/atelier/securite.js ; comportement dans UraniumSecurity. */
public class ${name}Block extends UraniumSecurity.${parent} {
	public ${name}Block(BlockBehaviour.Properties properties) {
		super(properties.sound(SoundType.${sound}), ${args});
	}

	public static class Item extends BlockItem {
		public Item(Item.Properties properties) {
			super(UraniumModBlocks.${UP(reg)}.get(), properties);
		}

		@Override
		public void appendHoverText(ItemStack itemstack, Item.TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> componentConsumer, TooltipFlag flag) {
			super.appendHoverText(itemstack, context, tooltipDisplay, componentConsumer, flag);
${tip.map((_, i) => `			componentConsumer.accept(Component.translatable("block.uranium.${reg}.description_${i}"));\n`).join('')}		}
	}
}
`);
  const T = mc.R.tag_elements['BLOCKS:minecraft:mineable/pickaxe']; if (T && !T.includes('CUSTOM:' + name)) T.push('CUSTOM:' + name);
  const I = 'src/main/resources/data/minecraft/tags/block/needs_iron_tool.json', Q = JSON.parse(mc.read(I)); Q.values = Q.values.filter(v => v !== 'uranium:' + reg); mc.json(I, Q);
  mc.R.mod_elements.find(e => e.name === name).locked_code = true;
}
/** Meme modele, autre peinture : l'image de la version allumee, a cote de l'autre. */
function twin(id, boxes, seed, tex, display) { const b = BOARD.length; model(id, boxes, seed, id, display); require('fs').renameSync(mc.abs(`${A}textures/block/${id}.png`), mc.abs(`${A}textures/block/${tex}.png`)); BOARD.length = b; }
const base = { p: P, tab: TAB, tier: 'STONE', resist: 1200 }, states = (reg, o) => mc.json(`${A}blockstates/${reg}.json`, { variants: o });

PANELS.forEach(([name, title, shape, signal, box, tip], i) => {
  const reg = mc.snake(name); twin(reg, shape(true), 500 + i, reg + '_on'); block(name, title, shape(false), { ...base, seed: 500 + i, tip });
  own(name, reg, tip, 'Panel', [signal, ...box].join(', '), 'METAL'); blockModel(reg + '_on', reg, reg + '_on');
  states(reg, Object.fromEntries(FACES.flatMap(([f, y]) => [false, true].map(v => [`facing=${f},lit=${v}`, { model: `uranium:block/${reg}${v ? '_on' : ''}`, ...(y ? { y } : {}) }]))));
});
DOORS.forEach(([name, title, shape, strength, tip], i) => {
  const reg = mc.snake(name), all = shape(false, false).concat(shape(true, false).map(b => ({ ...b, p: [b.p[0], b.p[1] + 16, b.p[2]] }))).map(b => ({ ...b, p: [b.p[0], b.p[1], b.p[2] - 6.5] })), v = {};
  block(name, title, all, { ...base, seed: 520 + i, tip }); model(reg, all, 520 + i, reg, HELD); own(name, reg, tip, 'Door', strength, 'METAL');
  for (const [h, half] of [['bottom', 'lower'], ['top', 'upper']]) for (const side of ['left', 'right']) {
    const id = `${reg}_${h}_${side}`, make = on => { const l = shape(h === 'top', on); return side === 'left' ? l : flip(l); };
    twin(id, make(true), 530 + i, id + '_on'); model(id, make(false), 530 + i); blockModel(id, id); blockModel(id + '_on', id, id + '_on');
    // ouverte, la charniere passe de l'autre cote du battant : on prend le battant de l'autre main, tourne d'un quart de tour
    FACES.forEach(([f, y]) => { const put = (hinge, open, model, r) => { v[`facing=${f},half=${half},hinge=${hinge},open=${open}`] = { model: `uranium:block/${model}`, ...(r % 360 ? { y: r % 360 } : {}) }; }; put(side, false, id, y); put(side === 'left' ? 'right' : 'left', true, id + '_on', y + (side === 'left' ? 270 : 90)); });
    if (name === 'BadgeDoor') for (const s of ['', '_on']) glassy(id + s);
  }
  if (name === 'BadgeDoor') glassy(reg);
  states(reg, v);
  mc.json(`${D}loot_table/blocks/${reg}.json`, { type: 'minecraft:block', random_sequence: `uranium:blocks/${reg}`, pools: [{ rolls: 1, conditions: [{ condition: 'minecraft:survives_explosion' }], entries: [{ type: 'minecraft:item', name: `uranium:${reg}`, conditions: [{ condition: 'minecraft:block_state_property', block: `uranium:${reg}`, properties: { half: 'lower' } }] }] }] });
});
{ const rivets = (x, y, w, h, s) => { const e = Math.min(x, y, w - 1 - x, h - 1 - y), q = (x < 8 || x > w - 9) && (y < 8 || y > h - 9); return e === 6 || (e === 5) ? [...hex(e === 6 ? '#14171b' : '#5d6670'), 0] : q && (Math.min(x, w - 1 - x) === 3) && (Math.min(y, h - 1 - y) === 3) ? [...hex('#a7b0b8'), 0] : e < 5 ? STEEL(x, y, w, h, s) : (x + y) % 16 === 0 && h2(x >> 3, y >> 3, 4) > .5 ? [...hex('#4b535c'), 0] : plate(x, y, w, h, s); };
  const tips = ['Only its owner can break it, and explosions do not.'], six = m => Object.fromEntries(['north', 'south', 'east', 'west', 'up', 'down'].map(f => [f, m]));
  const pane = (x, y, w, h) => { const e = Math.min(x, y, w - 1 - x, h - 1 - y); return e < 2 ? [...hex(e ? '#2b3037' : '#6b747d'), 0] : e === 2 && (x < 10 || x > w - 11) && (y < 10 || y > h - 11) ? [...hex('#8f98a1'), 0] : glass(x, y, w, h); };
  block('ArmoredWall', 'Armored Wall', [c(0, 0, 0, 16, 16, 16, plate, { faces: six(rivets) })], { ...base, rot: false, seed: 540, tip: tips }); own('ArmoredWall', 'armored_wall', tips, 'Armor', false, 'NETHERITE_BLOCK');
  block('ArmoredGlass', 'Armored Glass', [c(0, 0, 0, 16, 16, 16, glass, { faces: six(pane) })], { ...base, rot: false, seed: 541, tip: tips }); own('ArmoredGlass', 'armored_glass', tips, 'Armor', true, 'GLASS'); glassy('armored_glass'); }

// ------------------------------------------------------------------ recettes et arbre
const K = { P: el('SteelPlate', 'steel_plate'), S: el('Steel', 'steel'), c: el('CircuitBoard', 'circuit_board'), q: el('Capacitor', 'capacitor'), X: el('Prossesor', 'prossesor'), p: el('Plasticsheet', 'plasticsheet'), M: el('ElectricMotor', 'electric_motor'), B: el('Reinforcedconcrete', 'reinforcedconcrete'), G: ['Blocks.GLASS', 'minecraft:glass'], g: ['Blocks.GLASS_PANE', 'minecraft:glass_pane'], R: ['Items.REDSTONE', 'minecraft:redstone'], N: el('CopperCoil', 'copper_coil'), /* MCreator ne connait pas Blocks.NOTE_BLOCK : il ecrivait minecraft:air */ b: ['Blocks.STONE_BUTTON', 'minecraft:stone_button'] };
for (const [k, [e]] of Object.entries(K)) if (e.startsWith('CUSTOM:') && !mc.R.mod_elements.some(x => 'CUSTOM:' + x.name === e && x.registry_name === K[k][1].slice(8))) throw new Error('element inconnu : ' + e);
const RECIPES = [], X = (name, rows, count = 1) => { const reg = mc.snake(name), keys = [...new Set(rows.join(''))].filter(x => x !== ' '); craft(name + 'Recipe', reg + '_recipe', rows, Object.fromEntries(keys.map(x => [x, K[x]])), el(name, reg), count, P); RECIPES.push(reg + '_recipe'); };
X('BadgeDoor', ['PG ', 'cM ', 'PP ']); X('ArmoredDoor', ['PP ', 'BM ', 'PP ']); X('BadgeReader', ['PgP', 'pcp', 'PRP']); X('Keypad', ['PbP', 'bcb', 'PRP']); X('FaceReader', ['PGP', 'gXg', 'PcP']); X('LaserEmitter', ['PGP', 'RXR', 'PqP'], 2);
X('SecuritySiren', ['PRP', 'PNP', 'PcP']); X('SecurityCamera', ['PPP', 'GXc', ' MP']); X('ArmoredWall', ['PBP', 'BPB', 'PBP'], 8); X('ArmoredGlass', ['PGP', 'GPG', 'PGP'], 8);

const lines = (f, fn) => { const t = mc.read(f), nl = t.includes('\r\n') ? '\r\n' : '\n', ls = t.split(nl); fn(ls); mc.write(f, ls.join(nl)); }, W = 64;
const NODES = [ // rangees libres sous le datacenter
  ['sec_door', 'badge_door', 'Badge door', 'A door that reads the badge in your hand. Its owner sneaks and right-clicks with a badge to accept it.', 0, W, 'MACHINE', 'dc_badge'],
  ['sec_reader', 'badge_reader', 'Badge reader', 'Redstone for three seconds when an accepted badge is shown: it opens any door or machine.', 1, W, 'MACHINE', 'dc_badge'],
  ['sec_keypad', 'keypad', 'Keypad', 'The same with a code of 4 to 8 digits. Three mistakes lock it for 30 seconds.', 2, W, 'MACHINE', 'sec_reader'],
  ['sec_laser', 'laser_emitter', 'Laser emitter', 'Two of them face to face, up to 8 blocks apart. Who cuts the beam without being accepted starts the alarm.', 3, W, 'MACHINE', 'sec_reader'],
  ['sec_siren', 'security_siren', 'Security siren', 'Sounds with redstone, or when a laser within 24 blocks is crossed.', 4, W, 'MACHINE', 'sec_laser'],
  ['sec_camera', 'security_camera', 'Security camera', 'Put it on a wall and watch its picture on an operations console.', 0, W + 1, 'MACHINE', 'dc_console'],
  ['sec_wall', 'armored_wall', 'Armored wall', 'Only the player who placed it can break it. Explosions do nothing to it.', 1, W + 1, 'MATIERE', 'dc_panel'],
  ['sec_glass', 'armored_glass', 'Armored glass', 'The same, to see through.', 2, W + 1, 'MATIERE', 'sec_wall'],
  ['sec_face', 'face_reader', 'Face reader', 'Opens to the people it knows, just by looking at it. A face cannot be stolen like a badge or a code.', 4, W + 1, 'MACHINE', 'sec_reader'],
  ['sec_vault', 'armored_door', 'Armored door', 'Deaf to redstone: only the badge, face and code readers of its owner, within 4 blocks, open it.', 3, W + 1, 'MACHINE', 'sec_wall', 'sec_reader'],
].map(([id, item, title, text, col, row, cat, ...from]) => `            bonus("${id}", "${item}", "${title}", "${text}", ${col}, ${row}, ${cat}, SYS_RADIUM, ${from.map(x => `"${x}"`).join(', ')});`);
lines(`${J}UraniumTechTree.java`, ls => { for (let i = ls.length - 1; i >= 0; i--) if (/^ +bonus\("sec_|\/\/ Securite \(tools/.test(ls[i])) ls.splice(i, 1); const i = ls.findIndex(l => l.includes('bonus("fd_glowfin"')); if (i < 0) throw new Error('arbre'); ls.splice(i, 0, '            // Securite (tools/atelier/securite.js, moteur : UraniumSecurity) : tout en bonus', ...NODES);
  const k = ls.findIndex(l => l.includes('RECIPE_FILES = {')), all = ls.join('\n'), add = RECIPES.map(r => `"${r}"`).filter(x => !all.includes(x)); if (add.length) ls.splice(k + 1, 0, '                ' + add.join(', ') + ','); });

for (const [e, r] of [['UraniumSecurity', 'uranium_security'], ['UraniumSecurityClient', 'uranium_security_client']]) mc.element(e, 'code', { reg: r, locked: true, path: P, files: [`${J}${e}.java`] });
{ const o = mc.R.tab_element_order && mc.R.tab_element_order['CUSTOM:' + TAB]; if (o) for (const e of [...DOORS, ...PANELS].map(b => b[0]).concat('ArmoredWall', 'ArmoredGlass')) if (!o.includes(e)) o.push(e); }
for (const f of ['textures/block/badge_door_open.png', 'models/block/badge_door_open.json', 'models/custom/badge_door_open.json']) require('fs').rmSync(mc.abs(A + f), { force: true }); // ancienne porte coulissante
for (const f of ['models/badge_door_open.json', 'models/badge_door_open.json.textures']) require('fs').rmSync(mc.abs(f), { force: true });
mc.save(); console.log(PANELS.length + DOORS.length + 2, 'blocs,', RECIPES.length, 'recettes,', NODES.length, 'noeuds');
if (process.argv[2]) sheet(BOARD, process.argv[2], { cols: 6, cell: 250 });
