// Datacenter du stockage UM-5 (2026-12-30, demande de Paul) : baies modulaires, PDU, console, bandotheque, liaison entre sites, faux plancher, chemins de cables, confinement.
// MCreator FERME. node tools/atelier/datacenter.js [planche.png]      Logique : UraniumDatacenter.java, qui reconnait les blocs et les objets a leur nom de registre.
const mc = require('./mc.js'), { cube: c, block, model, cloneBlock, craft, quads, BOARD, M } = require('./blocks.js'), { Img, icon, sheet, hex, mul, h2 } = require('./art.js'), { render } = require('./view.js'), { A, D, J, UP } = mc;
const TAB = 'Uraniumstorage', P = '~/computing/datacenter', el = (e, r) => ['CUSTOM:' + e, 'uranium:' + r], n = k => Array.from({ length: k }, (_, i) => i);
const CYAN = '#5ad8ff', GREEN = '#58d26e', AMBER = '#ffb84a', RED = '#ff4b3a', VIOLET = '#b58cff', STEEL = M.paint('#7d868f', .12), BLACK = M.paint('#23272d', .1), SHELL = M.paint('#343a42', .18);

// ------------------------------------------------------------------ facades des modules : 12 x 0.9 unites, 8 px par unite, soit 96 x 7 px
const px = f => Object.assign((x, y, w, h, s) => { const r = f(x, y, w, h, s); return typeof r === 'string' ? [...hex(r), 0] : r; }, { px: 8 });
const lit = col => [...hex(col), 1], base = (x, y, w, h) => y === 0 ? '#59626c' : y === h - 1 ? '#14171b' : x < 3 || x >= w - 3 ? (y === 3 ? '#0c0e11' : '#4a525b') : null;
/** Lame de disques : huit tiroirs, chacun sa grille et sa barre lumineuse, de la couleur de son etat. 'step' 2 : un tiroir sur deux, pour la panne. */
const disks = (col, on, step = 1) => px((x, y, w, h, s) => { const b = base(x, y, w, h); if (b) return b; const u = (x - 4) % 11, k = Math.floor((x - 4) / 11); if (x < 4 || k > 7 || u === 10) return '#14171b'; if (u > 0 && u < 9 && y > 1 && y < 4) return on && k % step === 0 ? lit(col) : '#2a2f35'; if (u > 2) return (x + y) % 2 ? '#0f1215' : '#3c434b'; return '#2f353c'; });
const raid = on => px((x, y, w, h) => { const b = base(x, y, w, h); if (b) return b; if (x > 8 && x < 40) return (y > 1 && y < 5 && x > 10 && x < 38) ? (on ? ((x % 7 < 4 && y === 3) ? lit(GREEN) : [...hex('#0c2a1a'), .7]) : '#101614') : '#1d2126'; if (x > 48 && x < 84 && x % 9 < 6 && y > 1 && y < 5) return x % 9 === 0 && y === 2 ? (on ? lit(GREEN) : '#2a2f35') : '#6b4a2c'; return '#2b3037'; });
const compress = on => px((x, y, w, h) => { const b = base(x, y, w, h); if (b) return b; const u = (x - 6) % 14; if (x > 6 && x < 76) { const a = Math.abs(y - 3); if (u > 3 && u < 8 && (u - 4 === 3 - a || u - 5 === 3 - a)) return on ? lit(VIOLET) : '#3a3350'; return x % 2 ? '#15181c' : '#30363d'; } return x > 80 && x < 90 && y > 1 && y < 5 ? (on ? lit(x % 3 ? VIOLET : '#ffffff') : '#2a2f35') : '#2b3037'; });
const sw = (on, phase) => px((x, y, w, h) => { const b = base(x, y, w, h); if (b) return b; if (x < 6 || x > 88) return '#20262c'; const u = (x - 6) % 5, k = Math.floor((x - 6) / 5); if (u === 4) return '#39424b'; if (y === 1) return on && u === 1 ? lit(h2(k, phase, 3) > .35 ? GREEN : AMBER) : '#20262c'; if (y > 1 && y < 5) return y === 4 && u === 1 ? '#c9a24a' : [CYAN, AMBER, '#ff7ab8', GREEN][k % 4] && k % 3 !== 2 && y === 3 ? [CYAN, AMBER, '#d2609a', GREEN][k % 4] : '#0b0d10'; return '#2b3037'; });
const ups = on => px((x, y, w, h) => { const b = base(x, y, w, h); if (b) return b; if (x > 6 && x < 30 && y > 0 && y < 6) return on ? (x > 8 && x < 26 && y > 1 && y < 5 && x % 4 !== 0 ? lit(AMBER) : [...hex('#2c1d08'), .6]) : '#15120e'; if (x > 36 && x < 88) return (x + y) % 4 < 2 ? '#c9a21f' : '#1d2024'; return '#2b3037'; });
const FRONTS = { disk_empty: disks(GREEN, true), disk_ok: disks('#3f8cff', true), disk_types: disks(AMBER, true), disk_full: disks(RED, true), disk_fail: disks(RED, true, 2), disk_off: disks(GREEN, false), raid: raid(true), raid_off: raid(false), compress: compress(true), compress_off: compress(false), switch: sw(true, 1), switch_busy: sw(true, 2), switch_off: sw(false, 1), ups: ups(true), ups_off: ups(false) };
/** Centre sur (8, 8, 8) : UraniumDatacenter le pose a la hauteur de son logement. */
const unit = (front, light) => [c(2, 7.55, 1.6, 12, .9, 12, BLACK, { faces: { north: front, up: M.panel }, ...(light ? { light } : {}) }), c(2.1, 7.75, 1.2, .5, .5, .4, STEEL, { thin: true }), c(13.4, 7.75, 1.2, .5, .5, .4, STEEL, { thin: true })];
const FLAT = { gui: { rotation: [25, 205, 0], scale: [.95, .95, .95] }, ground: { translation: [0, 3, 0], scale: [.4, .4, .4] }, fixed: { rotation: [0, 180, 0], scale: [.8, .8, .8] }, thirdperson_righthand: { rotation: [70, 25, 0], translation: [0, 2.5, 1], scale: [.4, .4, .4] }, thirdperson_lefthand: { rotation: [70, 25, 0], translation: [0, 2.5, 1], scale: [.4, .4, .4] }, firstperson_righthand: { rotation: [10, 200, 0], translation: [0, 3, 0], scale: [.5, .5, .5] }, firstperson_lefthand: { rotation: [10, 200, 0], translation: [0, 3, 0], scale: [.5, .5, .5] } };
const itemModel = (reg, tex) => mc.json(`${A}models/item/${reg}.json`, { parent: `uranium:custom/${tex}`, textures: { 0: `uranium:block/${tex}`, particle: `uranium:block/${tex}` } });
Object.entries(FRONTS).forEach(([k, f], i) => { const id = 'dc_' + k; model(id, unit(f, /off$/.test(k) ? 0 : 7), 400 + i, id, FLAT); itemModel(id, id); mc.json(`${A}items/${id}.json`, { model: { type: 'minecraft:model', model: `uranium:item/${id}` } }); });

// ------------------------------------------------------------------ vitre : deux couleurs reperes rendues transparentes apres coup, comme le boitier du PC
const glass = (x, y, w, h) => [255, 0, (x + y) % 40 < 5 || (x + y) % 40 === 8 ? 254 : 255, 1];
const glassy = tex => { const f = mc.abs(`${A}textures/block/${tex}.png`), im = Img.load(f); for (let y = 0; y < im.h; y++) for (let x = 0; x < im.w; x++) { const q = im.get(x, y); if (q[0] === 255 && q[1] === 0 && q[2] >= 254) im.set(x, y, q[2] === 255 ? [110, 160, 185, 30] : [215, 235, 245, 70]); } im.save(f); };

// ------------------------------------------------------------------ blocs a entite
const lamp = (on, col) => on ? M.glow(col) : M.gun, L = (on, k = 12) => on ? { light: k, thin: true } : { thin: true };
const cabinet = on => [
  c(0, 0, 0, 16, 2, 16, SHELL), c(0, 14, 0, 16, 2, 16, SHELL, { faces: { up: M.vent } }), c(0, 2, .8, 1.6, 12, 15.2, SHELL, { faces: { west: M.panel } }), c(14.4, 2, .8, 1.6, 12, 15.2, SHELL, { faces: { east: M.panel } }), c(1.6, 2, 14.6, 12.8, 12, 1.4, M.dark, { faces: { south: M.grate } }),
  c(1.6, 2, 1.2, .35, 12, .5, STEEL), c(14.05, 2, 1.2, .35, 12, .5, STEEL), ...n(6).map(i => c(1.6, 2.5 + i * 2, 1.05, .35, .5, .15, M.gun, { thin: true })), ...n(6).map(i => c(14.05, 2.5 + i * 2, 1.05, .35, .5, .15, M.gun, { thin: true })),
  c(.4, 2, .3, 15.2, 12, .15, glass, { thin: true, skip: ['up', 'down', 'east', 'west', 'south'] }), c(0, 2, .1, .8, 12, .7, M.dark), c(15.2, 2, .1, .8, 12, .7, M.dark), c(14.4, 6.6, -.4, .7, 2.8, .5, STEEL),
  c(1, 14.7, -.15, 14, .5, .15, lamp(on, CYAN), L(on, 14)), c(1, .8, -.15, 2.4, .5, .15, lamp(on, GREEN), L(on)), c(11, .5, -.15, 4, 1, .15, M.hazard, { thin: true }),
];
/** La meme baie, plombee : deux colonnes montantes devant, une pompe et ses vannes sur le toit, des jauges de niveau sur les flancs. */
const BLUE = '#3f8cff', gauge = on => px((x, y, w, h) => { const u = x % 30, k = Math.floor(x / 30); if (u < 9 || u > 20 || y < 12 || y > h - 13) return (x + y) % 23 === 0 ? '#3b424a' : '#343a42'; if (u < 11 || u > 18 || y < 14 || y > h - 15) return '#7d868f'; if (y % 10 === 0 && u > 15) return '#c3cad0'; return y > 20 + 14 * k ? (on ? lit(k === 2 ? AMBER : BLUE) : '#24405f') : '#0c0e11'; });
const tanks = on => [
  ...cabinet(on).slice(0, -3).map(b => b.p[0] === 0 && b.s[2] === 15.2 ? { ...b, faces: { west: gauge(on) } } : b.p[0] === 14.4 && b.s[2] === 15.2 ? { ...b, faces: { east: gauge(on) } } : b),
  c(1, 14.7, -.15, 14, .5, .15, lamp(on, BLUE), L(on, 14)), c(1, .8, -.15, 2.4, .5, .15, lamp(on, GREEN), L(on)),
  c(.1, 1.2, -.6, .9, 13.6, .9, M.copper), c(15, 1.2, -.6, .9, 13.6, .9, M.copper), ...[3, 8, 12.6].flatMap(y => [c(-.1, y, -.8, 1.3, .7, 1.3, M.gun), c(14.8, y, -.8, 1.3, .7, 1.3, M.gun)]),
  c(5, .3, -.5, 6, 1.4, .7, M.paint('#2f5f8f', .25)), c(7.4, .5, -.9, 1.2, 1, .5, M.paint('#b8352a', .1)),
];
const pdu = on => [
  c(0, 0, 0, 16, 1.4, 16, M.dark), c(.4, 1.4, .6, 15.2, 13.2, 15, M.paint('#4d565f', .25), { faces: { east: M.vent, west: M.vent } }), c(0, 14.6, 0, 16, 1.4, 16, M.dark), c(1.4, 9, .3, 6, 4.6, .3, on ? px((x, y, w, h) => y > h - 4 ? '#0d1a14' : x % 8 < 5 && y > h - 6 - (h2(Math.floor(x / 8), 2, 4) * (h - 10)) ? lit(GREEN) : [...hex('#0d1a14'), .8]) : BLACK, { ...(on ? { light: 12 } : {}) }),
  ...n(4).map(i => c(9 + i * 1.6, 9.6, .1, 1, 3, .5, i < 3 ? M.gun : M.paint('#b8352a', .05))), ...n(4).map(i => c(9 + i * 1.6, 13, .35, 1, .5, .25, lamp(on, i < 3 ? GREEN : AMBER), L(on))),
  ...n(6).map(i => c(1.4 + i * 2.3, 2.6, .2, 1.6, 4.6, .4, M.gun, { faces: { north: px((x, y) => y % 9 < 6 && x > 3 && x < 9 && (x === 5 || x === 7) ? '#c9a24a' : '#15181c') } })), c(1, 7.9, .35, 14, .6, .25, M.hazard, { thin: true }), c(6, 15.2, 6, 4, .8, 4, M.copper, { thin: true }),
];
const consoleScreen = on => [
  c(0, 1, 12.6, 16, 14, 3.4, M.dark), c(.4, 1.4, 12, 15.2, 13.2, .6, SHELL), c(1, 2.6, 11.8, 14, 11.4, .2, on ? px((x, y, w, h) => { const g = x % 28 === 0 || y % 23 === 0; return y < 8 ? [...hex('#12303c'), .9] : g ? [...hex('#0f2630'), .8] : [...hex('#081318'), .8]; }) : (x, y) => [...mul(hex('#12161a'), (x + y) % 44 < 7 ? 1.6 : 1), 0], { ...(on ? { light: 13 } : {}), faces: Object.fromEntries(['up', 'down', 'east', 'west'].map(f => [f, M.gun])) }),
  c(1, 1.7, 11.75, 3, .5, .3, M.brass), c(13.8, 1.7, 11.75, 1.2, .5, .3, lamp(on, GREEN), L(on)), c(4.6, 1.7, 11.75, 1.2, .5, .3, lamp(on, AMBER), L(on)),
];
const reel = on => (x, y, w, h) => { const cx = (x % 16) - 7.5, cy = y - h / 2 + .5, r = Math.hypot(cx, cy); return r < 1.6 ? [...hex('#9aa2aa'), 0] : r < 5 ? [...hex(on ? '#2f7f99' : '#2a3036'), on && r > 4 ? .8 : 0] : r < 6 ? [...hex('#0c0e11'), 0] : [...hex('#3b434b'), 0]; };
const tape = on => [
  c(0, 0, 0, 16, 1.5, 16, SHELL), c(0, 14.5, 0, 16, 1.5, 16, SHELL, { faces: { up: M.vent } }), c(0, 1.5, .8, 1.6, 13, 15.2, SHELL), c(14.4, 1.5, .8, 1.6, 13, 15.2, SHELL), c(1.6, 1.5, 9, 12.8, 13, 7, M.dark, { faces: { south: M.grate } }),
  ...n(2).map(r => c(2, 2.4 + r * 6.2, 8.4, 12, 4.8, .6, STEEL, { faces: { north: reel(on) } })), ...n(8).map(i => c(2.2 + i * 1.5, 8, 8, 1.1, .5, .8, [M.poly, M.copper, M.brass][i % 3])),
  c(1.6, 7.4, 3.4, 12.8, .5, .8, STEEL), c(on ? 8.6 : 3, 5.6, 2.8, 2.4, 3.4, 2.2, M.paint('#c8641e', .15)), c(on ? 9.2 : 3.6, 6.4, 5, 1.2, 1.2, 2.4, M.gun), c(on ? 9.4 : 3.8, 8.6, 2.6, .8, .3, .2, lamp(on, RED), L(on)),
  c(.4, 1.5, .3, 15.2, 13, .15, glass, { thin: true, skip: ['up', 'down', 'east', 'west', 'south'] }), c(0, 1.5, .1, .8, 13, .7, M.dark), c(15.2, 1.5, .1, .8, 13, .7, M.dark), c(1, 15, -.15, 14, .4, .15, lamp(on, VIOLET), L(on, 14)),
];
const link = on => [
  c(0, 0, 0, 16, 2, 16, SHELL), c(1, 2, 1, 14, 9, 14, M.panel, { faces: { north: M.vent } }), c(0, 11, 0, 16, 1.4, 16, M.dark), c(4.5, 12.4, 4.5, 7, 1.2, 7, STEEL), c(6.4, 13.6, 6.4, 3.2, 2.2, 3.2, lamp(on, CYAN), L(on, 14)),
  ...[[2, 2], [12, 2], [2, 12], [12, 12]].map(([x, z]) => c(x, 12.4, z, 2, 3, 2, M.copper)), ...n(5).map(i => c(2.2 + i * 2.4, 3.2, .6, 1.8, 1.8, .5, M.gun, { faces: { north: px((x, y, w, h) => x > 2 && x < w - 3 && y > 2 && y < h - 3 ? (on ? lit([CYAN, AMBER, GREEN, '#ff7ab8', VIOLET][i]) : '#0b0d10') : '#4a525b') } })), c(1.5, 9, .7, 13, .5, .3, lamp(on, CYAN), L(on)),
];
const genset = on => [
  c(0, 0, 0, 16, 2, 16, M.dark), c(1, 2, 2, 14, 8.6, 12, M.paint('#b8861f', .35), { faces: { east: M.vent, west: M.vent } }), c(0, 2, .6, 16, 1, .8, M.hazard), c(2, 3.4, 1.4, 5, 5.6, .7, M.gun, { faces: { north: M.vent } }), c(8.4, 4, 1.5, 5.6, 4.6, .6, SHELL), c(9, 6.6, 1.3, 2.4, 1.4, .3, on ? M.glow(GREEN) : BLACK, L(on)), c(12, 6.6, 1.3, 1.2, 1.2, .3, lamp(on, RED), L(on)),
  c(1.6, 10.6, 3, 12.8, 1.2, 10, M.dark), c(3, 11.8, 9.6, 2, 4, 2, M.rust), c(2.7, 15, 9.3, 2.6, .8, 2.6, M.dark), c(7, 11.8, 4, 6, 1.6, 6, STEEL), c(8, 13.4, 5, 4, .6, 4, M.gun),
];
const BLOCKS = [ // [element, titre, eteint, allume, cases, reserve FE, infobulles]
  ['ServerCabinet', 'Server Cabinet', cabinet, 12, 400000, ['12 bays: item cells, RAID, compression, network and UPS modules.', 'Powered by a power distribution unit on the same network. Stack them.']],
  ['FluidCabinet', 'Fluid Cabinet', tanks, 12, 400000, ['12 bays for fluid cells and modules. Powered like a server cabinet.', 'Its water cools the datacenter, its liquids replace buckets in autocrafting, its crude oil feeds the backup generator.']],
  ['PowerDistributionUnit', 'Power Distribution Unit', pdu, 0, 400000, ['Needs 2,400 V: link its terminal with high voltage wire.', 'Feeds the controller, cabinets, compute racks, tapes and site links of its network within 32 blocks.']],
  ['OpsConsole', 'Operations Console', consoleScreen, 0, 0, ['Fill, heat, power, disks, access, alerts and history of the network.', 'Right-click with an item: watch its stock. With a badge: let its owner in.']],
  ['TapeLibrary', 'Tape Library', tape, 8, 40000, ['Holds 8 tape cartridges. Archives what nobody uses when the disks are nearly full.', 'Slow: ask for an archived item on the operations console.']],
  ['DatacenterLink', 'Datacenter Link', link, 0, 40000, ['Two linked sites share their storage, at any distance and in any dimension.', 'Pair them with a site link key. Keeps its own site loaded.']],
  ['BackupGenerator', 'Backup Generator', genset, 1, 40000, ['Starts by itself when a power distribution unit of its network runs low.', 'Burns the same fuels as the oil generator. Right-click with fuel to fill it.']],
];
BLOCKS.forEach(([name, title, shape, slots, energy, tip], i) => {
  const reg = mc.snake(name); if (name === 'FluidCabinet') i = 40; else if (i) i--; cloneBlock('TurbineController', name, title, tip, { slots, formed: true, boxes: shape(false), on: shape(true), seed: 430 + i, p: P, tab: TAB });
  const f = `${J}block/entity/${name}BlockEntity.java`; let e = mc.read(f).replace('return IntStream.range(0, this.getContainerSize()).toArray();', 'return new int[0];').replace('\nimport java.util.stream.IntStream;\n', '').replace(/(boolean canPlaceItem\([^)]*\) \{\n\t\treturn )true/, '$1false');
  // le client ne recoit que l'etat des voyants : une cellule pleine pese trop lourd pour partir a chaque clignotement
  e = e.replace('return this.saveWithFullMetadata(lookupProvider);', 'CompoundTag tag = new CompoundTag(), data = new CompoundTag();\n\t\tdata.putString("dcLed", getPersistentData().getStringOr("dcLed", ""));\n\t\ttag.put("NeoForgeData", data);\n\t\treturn tag;');
  if (!e.includes('dcLed')) throw new Error(name + ' : getUpdateTag introuvable');
  if (energy) {
    e = e.replace('ContainerHelper.loadAllItems(valueInput, this.stacks);', 'ContainerHelper.loadAllItems(valueInput, this.stacks);\n\t\tvalueInput.child("energyStorage").ifPresent(input -> energyStorage.deserialize(input));')
      .replace('ContainerHelper.saveAllItems(valueOutput, this.stacks);', 'ContainerHelper.saveAllItems(valueOutput, this.stacks);\n\t\tenergyStorage.serialize(valueOutput.child("energyStorage"));')
      .replace(/\n\}\s*$/, `\n\n\tprivate final SimpleEnergyHandler energyStorage = new SimpleEnergyHandler(${energy}, ${energy}, ${energy}, 0) {\n\t\t@Override\n\t\tprotected void onEnergyChanged(int previousAmount) {\n\t\t\tsetChanged(); // rien a montrer au client\n\t\t}\n\t};\n\n\tpublic SimpleEnergyHandler getEnergyStorage() {\n\t\treturn energyStorage;\n\t}\n}\n`)
      .replace('import net.minecraft.world.level.storage.ValueOutput;', 'import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;\n\nimport net.minecraft.world.level.storage.ValueOutput;');
    if (!e.includes('getEnergyStorage') || !e.includes('energyStorage.serialize')) throw new Error(name + ' : reserve FE');
  }
  mc.write(f, e);
  const g = `${J}block/${name}Block.java`; mc.write(g, mc.read(g).replace('.requiresCorrectToolForDrops()', '')); const h = `elements/${name}.mod.json`, q = JSON.parse(mc.read(h)); q.definition.requiresCorrectTool = false; mc.json(h, q);
  loose(name, reg);
});
for (const t of ['server_cabinet', 'fluid_cabinet', 'tape_library']) for (const s of ['', '_on']) glassy(t + s);

/** Bloc verrouille : MCreator l'oublie dans ses listes d'outils (voir computer.js). */
function loose(name, reg) {
  const T = mc.R.tag_elements['BLOCKS:minecraft:mineable/pickaxe']; if (T && !T.includes('CUSTOM:' + name)) T.push('CUSTOM:' + name);
  const I = 'src/main/resources/data/minecraft/tags/block/needs_iron_tool.json', Q = JSON.parse(mc.read(I)); Q.values = Q.values.filter(v => v !== 'uranium:' + reg); mc.json(I, Q);
  mc.R.mod_elements.find(e => e.name === name).locked_code = true;
}

// ------------------------------------------------------------------ salle : faux plancher, chemins de cables, confinement
/** Gaine de cable, 8 px par unite : reflet en haut, ombre en bas, marquage blanc par endroits. */
const jacket = (col, mark = true) => px((x, y, w, h, s) => { const along = w >= h, u = along ? x : y, v = (along ? y : x) / Math.max(1, (along ? h : w) - 1), k = v < .2 ? 1.05 : v < .45 ? 1.38 : v < .75 ? 1 : .62; if (mark && Math.abs(v - .55) < .1 && (u + s * 7) % 46 < 13 && u % 3) return '#d8dde0'; return [...mul(hex(col), k * (.95 + .1 * h2(u >> 1, 3, s))), 0]; });
const J_BLACK = jacket('#2c3036'), J_GREY = jacket('#6d757d'), J_BLUE = jacket('#2f74b8'), J_AQUA = jacket('#35a7a0'), J_ORANGE = jacket('#d0752a'), J_YELLOW = jacket('#c9a02c'), J_RED = jacket('#a83a30'), VELCRO = M.paint('#15171a', 0);
/** Un cable rond (deux pieces croisees) qui passe par des points [travers, longueur, hauteur], le long de z ; les deux bouts a la meme place, pour se raccorder au bloc suivant. */
const cable = (pts, d, mat) => pts.slice(1).flatMap(([x1, z1, y1], k) => { const [x0, z0, y0] = pts[k], n = Math.hypot(x1 - x0, z1 - z0), a = Math.atan2(x1 - x0, z1 - z0) * 180 / Math.PI, cx = (x0 + x1) / 2, cz = (z0 + z1) / 2, y = Math.max(y0, y1), o = a ? { rot: ['y', a, [cx, y, cz]] } : {}, e = a ? .12 : 0, L = n + e, q = d * .68; return [c(cx - d / 2, y - q / 2, cz - L / 2, d, q, L, mat, o), c(cx - q / 2, y - d / 2, cz - L / 2, q, d, L, mat, o)]; });
/** Le meme, en travers (le long de x). */
const across = (z, y, d, mat) => [c(0, y - d * .34, z - d / 2, 16, d * .68, d, mat), c(0, y - d / 2, z - d * .34, 16, d, d * .68, mat)];
const wave = (x, y, k) => [[x, 0, y], [x + k, 5.4, y], [x - k * .7, 10.8, y], [x, 16, y]];
// faux plancher : verins a platine et ecrou, deux gros cables de puissance, un faisceau de fibres serre par du velcro, un cable qui traverse
const legs = [[1.4, 1.4], [14.6, 1.4], [1.4, 14.6], [14.6, 14.6]].flatMap(([x, z]) => [c(x - 1.2, .4, z - 1.2, 2.4, .5, 2.4, M.gun), c(x - .5, .9, z - .5, 1, 11.4, 1, STEEL), c(x - .9, 9.6, z - .9, 1.8, .8, 1.8, M.brass), c(x - 1.2, 12.3, z - 1.2, 2.4, 1.3, 2.4, STEEL)]);
const under = [...legs, c(0, 0, 0, 16, .4, 16, M.concrete), ...cable(wave(4, 1.5, .35), 2.1, J_BLACK), ...cable(wave(6.4, 1.4, -.3), 1.9, J_RED), ...[[9.3, 1, J_ORANGE], [10.5, 1, J_AQUA], [11.7, 1, J_YELLOW], [9.9, 2, J_BLUE], [11.1, 2, J_AQUA]].flatMap(([x, y, m]) => cable([[x, 0, y], [x, 16, y]], 1.1, m)), c(8.6, .4, 7.4, 3.8, 2.35, 1.1, VELCRO), ...across(4.2, 4.1, 1.5, J_GREY)];
const TOP = (x, y, w, h) => x < 1 || y < 1 || x >= w - 1 || y >= h - 1 ? [...hex('#6a737c'), 0] : [...mul(hex('#aab2b8'), .94 + .1 * h2(x >> 1, y >> 1, 5)), 0];
const HOLES = (x, y, w, h) => x < 2 || y < 2 || x >= w - 2 || y >= h - 2 ? [...hex('#7c858e'), 0] : x % 4 < 2 && y % 4 < 2 ? [...hex('#0c1014'), 0] : [...hex('#a3acb3'), 0];
const CAMO = 'Right-click with a full block to give it its look. Sneak to place the block.';
const S = { p: P, tab: TAB, hard: 1.5, resist: 6, tier: 'STONE' };
block('RaisedFloor', 'Raised Floor', [...under, c(0, 13.6, 0, 16, 2.4, 16, STEEL, { faces: { up: TOP } })], { ...S, rot: false, seed: 450, tip: ['Hides the network: it links storage blocks like a storage cable.', CAMO] });
block('PerforatedTile', 'Perforated Tile', [...under, c(0, 13.6, 0, 16, 2.4, 16, STEEL, { faces: { up: HOLES } }), c(4, 13.2, 4, 8, .4, 8, M.glow('#9fe4ff'), { light: 4, thin: true })], { ...S, rot: false, seed: 451, tip: ['Raised floor that blows cold air. In front of a cabinet: 4 C cooler, 8 C under a containment roof.'] });
// echelle a cables : longerons en U, barreaux, tiges filetees ; deux cables de puissance d'un cote, un lit de fibres de l'autre
block('CableTray', 'Cable Tray', [
  ...[1, 14.3].flatMap(x => [c(x, 10.6, 0, .7, 3, 16, STEEL), c(x === 1 ? 1.7 : 13.6, 10.6, 0, .7, .4, 16, STEEL), c(x === 1 ? 1.7 : 13.6, 13.2, 0, .7, .4, 16, STEEL)]), ...n(4).map(i => c(1.7, 10.8, 1.4 + i * 4, 12.6, .5, 1.2, STEEL)),
  ...cable(wave(3.6, 12.3, .25), 2, J_BLACK), ...cable(wave(5.9, 12.3, -.25), 2, J_BLACK), ...[[8, 11.85, J_BLUE, .25], [9.2, 11.85, J_ORANGE, -.2], [10.4, 11.85, J_AQUA, .2], [11.6, 11.85, J_YELLOW, -.25], [12.7, 11.85, J_BLUE, 0], [8.7, 12.85, J_AQUA, -.2], [10, 12.85, J_GREY, .2], [11.2, 12.85, J_ORANGE, -.2]].flatMap(([x, y, m, k]) => cable(wave(x, y, k), 1.1, m)),
  c(2.4, 11.2, 9.6, 4.7, 2.3, .8, VELCRO), c(7.3, 11.2, 9.6, 6, 2.3, .8, VELCRO), ...[1.1, 14.3].flatMap(x => [c(x, 13.6, 7.7, .6, 2.4, .6, M.gun), c(x - .2, 13.6, 7.5, 1, .5, 1, M.brass), c(x - .5, 15.6, 7.2, 1.6, .4, 1.6, STEEL)]),
], { ...S, seed: 452, tip: ['Hangs from the ceiling with its colored fibers.', 'Links storage blocks like a storage cable. A bus against it moves 16 more items.', CAMO] });
const pane = [c(0, 0, 7, 16, .8, 2, M.dark), c(0, 15.2, 7, 16, .8, 2, M.dark), c(0, .8, 7, .8, 14.4, 2, M.dark), c(15.2, .8, 7, .8, 14.4, 2, M.dark), c(.8, .8, 7.8, 14.4, 14.4, .4, glass, { skip: ['up', 'down', 'east', 'west'] })];
const roof = [c(0, 13, 0, 16, 1, 1, M.dark), c(0, 13, 15, 16, 1, 1, M.dark), c(0, 13, 1, 1, 1, 14, M.dark), c(15, 13, 1, 1, 1, 14, M.dark), c(1, 13.3, 1, 14, .4, 14, glass, { skip: ['north', 'south', 'east', 'west'] })];
block('ContainmentPanel', 'Containment Panel', pane, { ...S, seed: 453, sound: 'GLASS', tip: ['Glass wall that closes a server aisle.'] });
block('ContainmentRoof', 'Containment Roof', roof, { ...S, rot: false, seed: 454, sound: 'GLASS', tip: ['Glass roof, up to 4 blocks above perforated tiles: it keeps the cold air on the cabinets.'] });
for (const t of ['containment_panel', 'containment_roof']) glassy(t);
/** Forme de collision : les blocs de blocks.js sont pleins par defaut. */
const shape = (name, body) => { const f = `${J}block/${name}Block.java`; mc.write(f, mc.read(f).replace('\t@Override\n\tpublic VoxelShape getVisualShape', `\t@Override\n\tprotected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {\n${body}\n\t}\n\n\t@Override\n\tpublic VoxelShape getVisualShape`)); if (!mc.read(f).includes('getShape(')) throw new Error(name + ' : forme'); };
const thin = '\t\treturn state.getValue(FACING).getAxis() == Direction.Axis.Z ? box(0, 0, 7, 16, 16, 9) : box(7, 0, 0, 9, 16, 16);';
shape('ContainmentPanel', thin); shape('ContainmentRoof', '\t\treturn box(0, 13, 0, 16, 14, 16);');
/** Blocs a camouflage : la classe generee ne garde que son objet, le reste est dans UraniumCamo. */
for (const [name, parent] of [['RaisedFloor', 'Shell'], ['CableTray', 'Tray']]) {
  const f = `${J}block/${name}Block.java`, s = mc.read(f), k = s.indexOf('\tpublic static class Item extends');
  mc.write(f, `package net.mcreator.uranium.block;\n\n${['world.level.block.state.BlockBehaviour', 'world.level.block.SoundType', 'world.item.component.TooltipDisplay', 'world.item.TooltipFlag', 'world.item.ItemStack', 'world.item.Item', 'world.item.BlockItem', 'network.chat.Component'].map(i => `import net.minecraft.${i};`).join('\n')}\n\nimport net.mcreator.uranium.init.UraniumModBlocks;\nimport net.mcreator.uranium.UraniumCamo;\n\nimport java.util.function.Consumer;\n\n/** Genere par tools/atelier/datacenter.js ; comportement dans UraniumCamo. */\npublic class ${name}Block extends UraniumCamo.${parent} {\n\tpublic ${name}Block(BlockBehaviour.Properties properties) {\n\t\tsuper(properties.sound(SoundType.METAL));\n\t}\n\n` + s.slice(k));
}
for (const [e, r] of [['ContainmentPanel', 'containment_panel'], ['ContainmentRoof', 'containment_roof'], ['CableTray', 'cable_tray'], ['RaisedFloor', 'raised_floor']]) loose(e, r);

// ------------------------------------------------------------------ objets
const ITEMS = [
  ['RaidController', 'RAID Controller', 'dc_raid', ['In a server cabinet with 3 disks or more: one failed disk keeps working.', 'Rebuilds it on an empty disk of the same size. Costs 25% of the capacity.']],
  ['CompressionModule', 'Compression Module', 'dc_compress', ['In a server cabinet: 50% more capacity, 2 at most.', 'Uses more power and makes more heat.']],
  ['SwitchModule', 'Network Switch', 'dc_switch', ['In a server cabinet: buses move 16 more items at once, and autocrafting speeds up.', '4 at most count on a network.']],
  ['UpsModule', 'UPS Module', 'dc_ups', ['In a server cabinet: 100,000 FE of reserve, 3 at most.', 'Keeps the cabinet and the storage controller running through a power cut.']],
];
for (const [name, title, tex, tip] of ITEMS) {
  const reg = mc.snake(name); mc.item(name, title, { reg, tab: TAB, p: P, stack: 16, tip }); itemModel(reg, tex);
  const big = render(quads(unit(FRONTS[tex.slice(3)], 0), 3), { w: 128, h: 128, yaw: 205, pitch: 25, bg: null, pad: 4 }), o = new Img(32, 32); for (let y = 0; y < 32; y++) for (let x = 0; x < 32; x++) { const p = big.get(x * 4 + 2, y * 4 + 2); if (p[3]) o.set(x, y, p); } o.save(mc.abs(`${A}textures/item/${reg}.png`));
  mc.json(`${A}models/item/${reg}.json`, { parent: `uranium:custom/${tex}`, textures: { 0: `uranium:block/${tex}`, particle: `uranium:item/${reg}` } });
  const f = `elements/${name}.mod.json`, d = JSON.parse(mc.read(f)); Object.assign(d.definition, { renderType: 1, texture: reg, customModelName: `${tex}:default`, guiTexture: '' }); mc.json(f, d);
}
const PAL = { '#': '#23272d', s: '#8f98a1', S: '#c3cad0', c: CYAN, a: AMBER, g: GREEN, w: '#f0f3f5', r: '#c9402f', k: '#111418', b: '#3a6f8a', o: '#c8641e' };
const FLATS = [
  ['TapeCartridge', 'Tape Cartridge', 1, ['16M bytes, 255 types. Only works in a tape library.'], ['............', '.##########.', '.#oooooooo#.', '.#owwwwwwo#.', '.#owkwwkwo#.', '.#oooooooo#.', '.##########.', '.#ks####sk#.', '.#ss#kk#ss#.', '.#ks####sk#.', '.##########.', '............']],
  ['SiteLinkKey', 'Site Link Key', 1, ['Right-click a datacenter link, then the one of the other site.'], ['............', '..cccc......', '.c####c.....', '.c#cc#c.....', '.c#cc#c.....', '.c####c.....', '..cccSS.....', '......SS....', '.......SS...', '......sSSs..', '.......s.S..', '............']],
  ['AccessBadge', 'Access Badge', 1, ['Right-click to put your name on it.', 'Then an administrator scans it on the operations console.'], ['.....ss.....', '....s..s....', '..wwwssww...', '..wwwwwwww..', '..wbbwwwww..', '..wbbwkkkw..', '..wbbwwwww..', '..wwwwkkkw..', '..wwwwwwww..', '..cccccccc..', '..cccccccc..', '............']],
  ['DiskRepairKit', 'Disk Repair Kit', 16, ['Right-click a server cabinet: repairs one failed disk. Its content comes back.'], ['............', '....ssss....', '...s....s...', '.rrrrrrrrrr.', '.rrrrwwrrrr.', '.rrrrwwrrrr.', '.rrwwwwwwrr.', '.rrwwwwwwrr.', '.rrrrwwrrrr.', '.rrrrwwrrrr.', '.rrrrrrrrrr.', '............']],
];
for (const [name, title, stack, tip, art] of FLATS) { const reg = mc.snake(name); mc.item(name, title, { reg, tab: TAB, p: P, stack, tip }); icon(art, PAL).save(mc.abs(`${A}textures/item/${reg}.png`)); }

// ------------------------------------------------------------------ recettes d'etabli ; les machines passent par la Faconneuse (ShaperLogic)
const K = { P: el('SteelPlate', 'steel_plate'), S: el('Steel', 'steel'), c: el('CircuitBoard', 'circuit_board'), q: el('Capacitor', 'capacitor'), h: el('HeatSink', 'heat_sink'), k: el('StorageCable', 'storage_cable'), G: ['Blocks.GLASS', 'minecraft:glass'], X: el('Prossesor', 'prossesor'), d: el('DRAM', 'dram'), p: el('Plasticsheet', 'plasticsheet'), R: ['Items.REDSTONE', 'minecraft:redstone'], g: ['Blocks.GLASS_PANE', 'minecraft:glass_pane'], O: el('Poloniumingot', 'poloniumingot'), U: el('Plutoniumingot', 'plutoniumingot'), e: ['Items.ENDER_PEARL', 'minecraft:ender_pearl'], M: el('ElectricMotor', 'electric_motor') };
for (const [k, [e]] of Object.entries(K)) if (e.startsWith('CUSTOM:') && !mc.R.mod_elements.some(x => 'CUSTOM:' + x.name === e && x.registry_name === K[k][1].slice(8))) throw new Error('element inconnu : ' + e);
const RECIPES = [], X = (name, rows, count = 1) => { const reg = mc.snake(name), keys = [...new Set(rows.join(''))].filter(x => x !== ' '); craft(name + 'Recipe', reg + '_recipe', rows, Object.fromEntries(keys.map(x => [x, K[x]])), el(name, reg), count, P); RECIPES.push(reg + '_recipe'); };
X('RaisedFloor', ['PPP', 'S S', 'SkS'], 8); X('PerforatedTile', ['PgP', 'S S', 'SkS'], 4); X('CableTray', ['S S', 'kkk', 'PPP'], 6); X('ContainmentPanel', ['PPP', 'GGG', 'PPP'], 6); X('ContainmentRoof', ['PGP', 'GGG', 'PGP'], 6);
X('RaidController', ['POP', 'cXc', 'dqd']); X('CompressionModule', ['POP', 'XhX', 'dcd']); X('SwitchModule', ['PPP', 'kXk', 'cRc']); X('UpsModule', ['PPP', 'qqq', 'cRc']);
X('TapeCartridge', ['ppp', 'dUd', 'pRp']); X('SiteLinkKey', [' e ', 'cXc', ' P ']); X('AccessBadge', ['ppp', 'pcp'], 2); X('DiskRepairKit', [' S ', 'pcp', 'pRp'], 2);

// ------------------------------------------------------------------ Faconneuse et arbre, remplaces a chaque passage
const lines = (f, fn) => { const t = mc.read(f), nl = t.includes('\r\n') ? '\r\n' : '\n', ls = t.split(nl); fn(ls); mc.write(f, ls.join(nl)); }, drop = (ls, re) => { for (let i = ls.length - 1; i >= 0; i--) if (re.test(ls[i])) ls.splice(i, 1); };
const SHAPER = [
  ['server_cabinet', 160, 'AagaA', 'aizia', 'gcfcg', 'aizia', 'AasaA'], ['power_distribution_unit', 160, 'AaoaA', 'anona', 'aofoa', 'anzna', 'AaaaA'], ['ops_console', 160, 'agggg', 'agXga', 'aizia', 'accca', 'aafaa'],
  ['fluid_cabinet', 160, 'AagaA', 'aYzYa', 'gQfQg', 'aYxYa', 'AasaA'],
  ['tape_library', 400, 'awgwa', 'gxyxg', 'azfza', 'gxuxg', 'aacaa'], ['datacenter_link', 400, 'awewa', 'ezuze', 'wcfcw', 'aizia', 'aaoaa'], ['backup_generator', 160, 'aaaaa', 'axoxa', 'akFka', 'anzna', 'AAfAA'],
];
lines(`${J}ShaperLogic.java`, ls => { drop(ls, /datacenter \(tools\/atelier\/datacenter\.js\)/); SHAPER.forEach(([r]) => drop(ls, new RegExp(`add\\(list, "uranium:${r}"`))); const i = ls.findIndex(l => l.includes('add(list, "uranium:server_rack"')); if (i < 0) throw new Error('Faconneuse');
  ls.splice(i + 1, 0, '        // 2026-12-30 : datacenter (tools/atelier/datacenter.js)', ...SHAPER.map(([r, fe, ...rows]) => `        add(list, "uranium:${r}", 1, ${fe}, 1, ${rows.map(x => `"${x}"`).join(', ')});`)); });
const NODES = [], node = (id, item, title, text, col, row, cat, sys, ...from) => NODES.push(`            bonus("${id}", "${item}", "${title}", "${text}", ${col}, ${row}, ${cat}, SYS_${sys}, ${from.map(x => `"${x}"`).join(', ')});`);
const W = 60; // rangees libres sous les autres branches
node('dc_cabinet', 'server_cabinet', 'Server cabinet', 'Twelve bays behind a glass door: storage cells and modules, each with its lights. Disk lights: green empty, blue in use, orange no room for new types, red full, blinking red failed. The network keeps its items there. Feed it with a power distribution unit.', 0, W, 'MACHINE', 'RADIUM', 'st_controller');
node('dc_pdu', 'power_distribution_unit', 'Power distribution unit', 'Takes 2,400 V and feeds the controller, every cabinet and every compute rack of its network within 32 blocks.', 1, W, 'MACHINE', 'RADIUM', 'dc_cabinet');
node('dc_ups', 'ups_module', 'UPS module', '100,000 FE of reserve in a cabinet. It also keeps the storage controller alive through a power cut.', 2, W, 'MATIERE', 'RADIUM', 'dc_pdu');
node('dc_genset', 'backup_generator', 'Backup generator', 'Starts by itself when the power distribution unit runs low.', 3, W, 'MACHINE', 'RADIUM', 'dc_pdu');
node('dc_fluid', 'fluid_cabinet', 'Fluid cabinet', 'Twelve bays for fluid cells. Water cools the whole datacenter by 6 C, any liquid replaces its bucket in autocrafting, and crude oil feeds the backup generator.', 4, W, 'MACHINE', 'RADIUM', 'dc_cabinet', 'st_f1k');
node('dc_switch', 'switch_module', 'Network switch', 'Faster buses and autocrafting, up to four on a network. The terminal is always instant.', 0, W + 1, 'MATIERE', 'RADIUM', 'dc_cabinet');
node('dc_console', 'ops_console', 'Operations console', 'The whole datacenter on a wall: disks, heat, power, access, stock alerts and history.', 1, W + 1, 'MACHINE', 'RADIUM', 'dc_cabinet');
node('dc_badge', 'access_badge', 'Access badge', 'Put your name on it, then an administrator scans it on the console and gives you your rights.', 2, W + 1, 'EQUIPEMENT', 'RADIUM', 'dc_console');
node('dc_kit', 'disk_repair_kit', 'Disk repair kit', 'Heat, power cuts and age make disks fail. Nothing is lost: repair the disk and its content comes back.', 3, W + 1, 'EQUIPEMENT', 'RADIUM', 'dc_cabinet');
node('dc_floor', 'raised_floor', 'Raised floor', 'Hides the network under your feet: storage blocks standing on it are linked.', 0, W + 2, 'MATIERE', 'RADIUM', 'dc_cabinet');
node('dc_tile', 'perforated_tile', 'Perforated tile', 'Cold air in front of the cabinets: 4 C cooler, 8 C under a containment roof.', 1, W + 2, 'MATIERE', 'RADIUM', 'dc_floor');
node('dc_tray', 'cable_tray', 'Cable tray', 'Colored fibers under the ceiling. Links storage blocks like a storage cable.', 2, W + 2, 'MATIERE', 'RADIUM', 'dc_floor');
node('dc_panel', 'containment_panel', 'Aisle containment', 'Glass walls and roof around a server aisle.', 3, W + 2, 'MATIERE', 'RADIUM', 'dc_floor');
node('dc_roof', 'containment_roof', 'Containment roof', 'Keeps the cold air of the perforated tiles on the cabinets.', 4, W + 2, 'MATIERE', 'RADIUM', 'dc_panel');
node('dc_raid', 'raid_controller', 'RAID controller', 'One failed disk keeps working, and is rebuilt on an empty one. Costs a quarter of the capacity.', 0, W, 'MATIERE', 'POLONIUM', 'po_ingot', 'dc_cabinet');
node('dc_compress', 'compression_module', 'Compression module', '50% more capacity in the cabinet, for more power and more heat.', 1, W, 'MATIERE', 'POLONIUM', 'po_ingot', 'dc_cabinet');
node('dc_tapes', 'tape_library', 'Tape library', 'A robot that archives what nobody uses. Huge and slow: ask for an item on the operations console.', 12, W, 'MACHINE', 'PLUTONIUM', 'pu_ingot', 'dc_console');
node('dc_tape', 'tape_cartridge', 'Tape cartridge', '16,777,216 bytes, 255 types.', 13, W, 'MATIERE', 'PLUTONIUM', 'dc_tapes');
node('dc_link', 'datacenter_link', 'Datacenter link', 'Two sites, one storage, at any distance and in any dimension.', 12, W + 1, 'MACHINE', 'PLUTONIUM', 'pu_ingot', 'dc_cabinet');
node('dc_key', 'site_link_key', 'Site link key', 'Right-click one datacenter link, then the other.', 13, W + 1, 'EQUIPEMENT', 'PLUTONIUM', 'dc_link');
lines(`${J}UraniumTechTree.java`, ls => { drop(ls, /^ +bonus\("dc_/); drop(ls, /\/\/ Datacenter \(tools/); const i = ls.findIndex(l => l.includes('bonus("fd_glowfin"')); if (i < 0) throw new Error('arbre'); ls.splice(i, 0, '            // Datacenter (tools/atelier/datacenter.js, moteur : UraniumDatacenter) : tout en bonus', ...NODES);
  const k = ls.findIndex(l => l.includes('RECIPE_FILES = {')), all = ls.join('\n'), add = RECIPES.map(r => `"${r}"`).filter(x => !all.includes(x)); if (add.length) ls.splice(k + 1, 0, '                ' + add.join(', ') + ','); });

for (const [e, r] of [['UraniumCamo', 'uranium_camo'], ['UraniumDatacenter', 'uranium_datacenter'], ['UraniumDatacenterClient', 'uranium_datacenter_client']]) mc.element(e, 'code', { reg: r, locked: true, path: P, files: [`${J}${e}.java`] });
{ const o = mc.R.tab_element_order && mc.R.tab_element_order['CUSTOM:' + TAB]; if (o) for (const e of [...BLOCKS.map(b => b[0]), 'RaisedFloor', 'PerforatedTile', 'CableTray', 'ContainmentPanel', 'ContainmentRoof', ...ITEMS.map(i => i[0]), ...FLATS.map(i => i[0])]) if (!o.includes(e)) o.push(e); }
mc.save(); console.log(BLOCKS.length + 5, 'blocs,', ITEMS.length + FLATS.length, 'objets,', RECIPES.length + SHAPER.length, 'recettes,', NODES.length, 'noeuds');
if (process.argv[2]) sheet(BOARD, process.argv[2], { cols: 7, cell: 230 });
