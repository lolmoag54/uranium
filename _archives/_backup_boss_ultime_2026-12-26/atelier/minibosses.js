// Les cinq mini-boss du Wasteland : modeles, animations, butin. Comportements : UraniumMinibosses.java.
// node tools/atelier/minibosses.js  (MCreator ferme)
const { mob, box, part, M } = require('./mob.js'), { icon, sheet } = require('./art.js'), mc = require('./mc.js');
const both = f => [f(1, 'l'), f(-1, 'r')].flat();
/** cube symetrique : x compte depuis le milieu du corps */
const mir = (s, x, y, z, w, h, d, m, o) => box(s > 0 ? x : -x - w, y, z, w, h, d, m, o);
const wave = (n, len, f) => Array.from({ length: n + 1 }, (_, i) => [len * i / n, ...f(Math.PI * 2 * i / n)]);
const sheets = [];

// ------------------------------------------------------------------ 1. Turbine Warden : un rotor de turbine a la place du torse
const blades = z => [box(-8, -1.5, z, 16, 3, 1, M.steel), box(-1.5, -8, z, 3, 16, 1, M.steel)];
sheets.push(mob({
  name: 'TurbineWarden', reg: 'turbine_warden', title: 'Turbine Warden', atlas: 160, size: [1.9, 3.4], shadow: 1.3, bar: 'BLUE', hp: 320, armor: 4, dmg: 9, speed: 0.24, sight: 32, xp: 120, weight: 2, gait: [2.6, 2],
  biomes: [['CoolantMarsh', 'coolant_marsh'], ['DeadCity', 'dead_city']], look: ['head'],
  snd: ['block.beacon.ambient', 'entity.iron_golem.damage', 'entity.iron_golem.death', 'entity.iron_golem.step'],
  drops: [['warden_rotor', 1, 2, 100], ['steel', 4, 8, 100], ['electric_motor', 1, 2, 60]],
  parts: [
    part('warden', null, [0, 24, 0]),
    ...both((s, n) => [
      part('leg_' + n, 'warden', [5.5 * s, -20, 0], [box(-3, 0, -3.5, 6, 10, 7, M.steel)]),
      part('shin_' + n, 'leg_' + n, [0, 10, 0], [box(-3.5, -1, -4, 7, 8, 8, M.dark), box(-4, 7, -6, 8, 3, 11, M.hazard), box(-1, -2, -5, 2, 9, 1, M.copper)]),
    ]),
    part('body', 'warden', [0, -20, 0], [box(-7, -4, -4, 14, 4, 8, M.dark), box(-11, -8, -6, 22, 4, 12, M.panel), box(-11, -27, -6, 22, 4, 12, M.panel), box(-11, -23, -6, 3, 15, 12, M.steel), box(8, -23, -6, 3, 15, 12, M.steel),
      box(-8, -23, 3, 16, 15, 2, M.grate), box(-4, -19, 4, 8, 8, 4, M.glow('#ff8a2a')), box(-9, -30, 3, 3, 12, 3, M.copper), box(6, -30, 3, 3, 12, 3, M.copper), box(-11.5, -29, -5, 6, 3, 10, M.hazard), box(5.5, -29, -5, 6, 3, 10, M.hazard)]),
    part('rotor', 'body', [0, -15.5, -2], [box(-2.5, -2.5, -4.5, 5, 5, 6, M.brass), ...blades(-2)]),
    part('rotor2', 'rotor', [0, 0, 1.5], blades(-1), [0, 0, 45]),
    part('head', 'body', [0, -27, -1], [box(-4, -8, -4, 8, 8, 8, M.dark), box(-3, -6, -4.6, 6, 2, 1, M.glow('#5ad8ff')), box(-4.5, -9, -4.5, 9, 2, 9, M.steel), box(-1, -12, -1, 2, 3, 2, M.lamps(['#ff4a2a']))]),
    ...both((s, n) => [
      part('arm_' + n, 'body', [13.5 * s, -24, 0], [box(-3.5, -3, -4, 7, 8, 8, M.steel), box(-4, -4, -4.5, 8, 2, 9, M.hazard)]),
      part('fore_' + n, 'arm_' + n, [0, 5, 0], [box(-2.5, 0, -2.5, 5, 9, 5, M.dark), box(-4, 8, -4, 8, 8, 8, M.panel), box(-4.5, 10, -4.5, 9, 3, 9, M.rust)]),
    ]),
  ],
  anims: {
    idle: { len: 3, loop: true, tracks: { body: { pos: wave(6, 3, a => [0, Math.sin(a) * .35, 0]) }, arm_l: { rot: wave(6, 3, a => [Math.sin(a) * 3, 0, -4]) }, arm_r: { rot: wave(6, 3, a => [Math.sin(a + 1) * 3, 0, 4]) } } },
    rotor_turn: { len: 1.6, loop: true, sharp: true, tracks: { rotor: { rot: [[0, 0, 0, 0], [1.6, 0, 0, 360]] } } },
    walk: { len: 1.4, loop: true, tracks: { leg_l: { rot: wave(8, 1.4, a => [Math.sin(a) * 26, 0, 0]) }, leg_r: { rot: wave(8, 1.4, a => [-Math.sin(a) * 26, 0, 0]) }, shin_l: { rot: wave(8, 1.4, a => [Math.max(0, Math.cos(a)) * 26, 0, 0]) }, shin_r: { rot: wave(8, 1.4, a => [Math.max(0, -Math.cos(a)) * 26, 0, 0]) }, arm_l: { rot: wave(8, 1.4, a => [-Math.sin(a) * 16, 0, 0]) }, arm_r: { rot: wave(8, 1.4, a => [Math.sin(a) * 16, 0, 0]) }, body: { rot: wave(8, 1.4, a => [4, Math.sin(a) * 4, 0]) } } },
    attack_slam: { len: 1.4, when: ['attack', 1], tracks: { arm_l: { rot: [[0, 0, 0, 0], [.45, -165, 0, -8], [.65, -30, 0, 6], [.95, -30, 0, 6], [1.4, 0, 0, 0]] }, arm_r: { rot: [[0, 0, 0, 0], [.45, -165, 0, 8], [.65, -30, 0, -6], [.95, -30, 0, -6], [1.4, 0, 0, 0]] }, body: { rot: [[0, 0, 0, 0], [.45, -14, 0, 0], [.65, 32, 0, 0], [.95, 30, 0, 0], [1.4, 0, 0, 0]] } } },
    suction: { len: 6, when: ['attack', 2], sharp: true, tracks: { rotor: { rot: [[0, 0, 0, 0], [1, 0, 0, 720], [4, 0, 0, 6480], [5, 0, 0, 8640], [6, 0, 0, 9000]] }, arm_l: { rot: [[0, 0, 0, 0], [.8, 18, 0, -62], [5, 18, 0, -62], [6, 0, 0, 0]] }, arm_r: { rot: [[0, 0, 0, 0], [.8, 18, 0, 62], [5, 18, 0, 62], [6, 0, 0, 0]] }, body: { rot: [[0, 0, 0, 0], [.8, -8, 0, 0], [3.9, -8, 0, 0], [4.1, 16, 0, 0], [5, 16, 0, 0], [6, 0, 0, 0]] } } },
    stall: { len: 3.5, when: ['attack', 3], tracks: { body: { rot: [[0, 0, 0, 0], [.3, 30, 0, 0], [3, 34, 0, 3], [3.5, 0, 0, 0]] }, head: { rot: [[0, 0, 0, 0], [.4, 28, 0, 8], [3, 30, 0, -6], [3.5, 0, 0, 0]] }, arm_l: { rot: [[0, 0, 0, 0], [.4, -30, 0, 4], [3, -32, 0, 4], [3.5, 0, 0, 0]] }, arm_r: { rot: [[0, 0, 0, 0], [.4, -30, 0, -4], [3, -32, 0, -4], [3.5, 0, 0, 0]] } } },
  },
  egg: [['....aaaa....', '...abbbba...', '..abhhhhba..', '..abhcchba..', '.abhdhhdhba.', '.abhhddhhba.', '.abhhddhhba.', '.abhdhhdhba.', '..abhhhhba..', '..abyybyba..', '...abbbba...', '....aaaa....'], { a: '#363b43', b: '#7b848d', h: '#1b1e23', c: '#5ad8ff', d: '#c4ccd2', y: '#d3a017' }],
}));

// ------------------------------------------------------------------ 2. The Dosimetrist : aveugle, il ecoute ce qui bouge
const coat = M.cloth('#5c5a4a'), sleeve = M.cloth('#4a493e');
sheets.push(mob({
  name: 'Dosimetrist', reg: 'dosimetrist', title: 'The Dosimetrist', size: [0.9, 3.0], shadow: 0.7, bar: 'YELLOW', hp: 240, armor: 2, dmg: 8, speed: 0.3, sight: 28, xp: 110, weight: 2, gait: [3.4, 2.4], blind: true,
  biomes: [['NuclearWinter', 'nuclear_winter'], ['RedForest', 'red_forest']], look: [],
  snd: ['entity.warden.ambient', 'entity.wither_skeleton.hurt', 'entity.warden.death', 'entity.wither_skeleton.step'],
  drops: [['resonant_dosimeter', 1, 1, 100], ['lingotdeplomb', 3, 6, 100], ['copper_coil', 1, 2, 60]],
  parts: [
    part('figure', null, [0, 24, 0]),
    ...both((s, n) => [part('leg_' + n, 'figure', [2.6 * s, -18, 0], [box(-1.5, 0, -1.5, 3, 9, 3, M.cloth('#2f2e29'))]), part('shin_' + n, 'leg_' + n, [0, 9, 0], [box(-1.5, 0, -1.5, 3, 7, 3, M.cloth('#2f2e29')), box(-2, 7, -3.5, 4, 2, 6, M.gun)])]),
    part('body', 'figure', [0, -18, 0], [box(-5, -15, -3, 10, 15, 6, coat), box(-5.5, -4, -3.5, 11, 11, 7, coat), box(-6, -16, -3.5, 12, 4, 7, M.cloth('#6e6b57')), box(-3.5, -11, -6, 7, 6, 3, M.paint('#c9a227', .3)), box(-2.5, -10, -6.6, 3, 3, 1, M.dial('#e8e2c0')), box(1, -10, -6.4, 2, 4, 1, M.lamps(['#ff4a2a', '#7dff5a', '#ffd23c'])), box(-3, -14, 3, 6, 9, 3, M.dark)]),
    part('neck', 'body', [0, -16, -1], [box(-1.5, -4, -1.5, 3, 5, 3, M.bone)]),
    part('head', 'neck', [0, -4, 0], [box(-3.5, -8, -4, 7, 8, 7, M.bone), box(-3.9, -6, -4.4, 8, 3, 8, M.cloth('#7a2f22')), box(-2, -2, -4.6, 4, 2, 1, M.vent)]),
    ...both((s, n) => [part('dish_' + n, 'head', [3.6 * s, -5, 0], [mir(s, 0, -1, -1, 3, 2, 2, M.copper), mir(s, 2.5, -5, -5, 1, 10, 10, M.copper), mir(s, 3.6, -2, -2, 1, 4, 4, M.glow('#ffd23c'))], [0, -28 * s, 0])]),
    ...both((s, n) => [part('arm_' + n, 'body', [6.5 * s, -14, 0], [box(-1.5, -1.5, -2, 3, 12, 4, sleeve)]), part('fore_' + n, 'arm_' + n, [0, 10, 0], [box(-1, 0, -1, 2, 10, 2, M.bone), box(-1.5, 9, -1.5, 3, 3, 3, M.dark), box(-.5, 11, -.5, 1, 8, 1, M.steel), box(-1.6, 11, -1.2, 1, 5, 1, M.steel), box(.7, 11, -1.2, 1, 5, 1, M.steel)])]),
  ],
  anims: {
    idle: { len: 4, loop: true, tracks: { head: { rot: [[0, 8, 0, 6], [1, 6, 24, 12], [1.6, 6, 24, 12], [2.4, 10, -20, -10], [3.2, 10, -20, -10], [4, 8, 0, 6]] }, body: { rot: wave(4, 4, a => [8 + Math.sin(a), 0, 0]) }, arm_l: { rot: wave(4, 4, a => [-18 + Math.sin(a) * 4, 0, -6]) }, arm_r: { rot: wave(4, 4, a => [-18 - Math.sin(a) * 4, 0, 6]) }, dish_l: { rot: wave(8, 4, a => [0, Math.sin(a * 2) * 14, 0]) }, dish_r: { rot: wave(8, 4, a => [0, Math.cos(a * 2) * 14, 0]) } } },
    walk: { len: 1.2, loop: true, tracks: { leg_l: { rot: wave(8, 1.2, a => [Math.sin(a) * 34, 0, 0]) }, leg_r: { rot: wave(8, 1.2, a => [-Math.sin(a) * 34, 0, 0]) }, shin_l: { rot: wave(8, 1.2, a => [Math.max(0, Math.cos(a)) * 40, 0, 0]) }, shin_r: { rot: wave(8, 1.2, a => [Math.max(0, -Math.cos(a)) * 40, 0, 0]) }, body: { rot: wave(8, 1.2, a => [10, Math.sin(a) * 6, 0]) } } },
    attack_claw: { len: 1.2, when: ['attack', 1], tracks: { arm_l: { rot: [[0, 0, 0, 0], [.3, -120, 0, -30], [.5, -40, 0, 34], [.75, -40, 0, 30], [1.2, 0, 0, 0]] }, arm_r: { rot: [[0, 0, 0, 0], [.45, -120, 0, 30], [.7, -40, 0, -34], [.95, -40, 0, -30], [1.2, 0, 0, 0]] }, body: { rot: [[0, 0, 0, 0], [.35, -10, -20, 0], [.7, 24, 18, 0], [1.2, 0, 0, 0]] } } },
    listen: { len: 2.5, when: ['attack', 2], tracks: { body: { rot: [[0, 0, 0, 0], [.6, 22, 0, 0], [1.15, 24, 0, 0], [1.3, -20, 0, 0], [2, -16, 0, 0], [2.5, 0, 0, 0]] }, head: { rot: [[0, 0, 0, 0], [.6, 20, 0, 0], [1.2, 20, 0, 0], [1.3, -40, 0, 0], [2, -34, 0, 0], [2.5, 0, 0, 0]] }, arm_l: { rot: [[0, 0, 0, 0], [.6, -70, 40, 0], [1.2, -70, 40, 0], [1.3, 10, 0, -80], [2, 10, 0, -76], [2.5, 0, 0, 0]] }, arm_r: { rot: [[0, 0, 0, 0], [.6, -70, -40, 0], [1.2, -70, -40, 0], [1.3, 10, 0, 80], [2, 10, 0, 76], [2.5, 0, 0, 0]] }, dish_l: { scale: [[0, 1, 1, 1], [1.2, .8, .8, .8], [1.3, 1.6, 1.6, 1.6], [2.5, 1, 1, 1]] }, dish_r: { scale: [[0, 1, 1, 1], [1.2, .8, .8, .8], [1.3, 1.6, 1.6, 1.6], [2.5, 1, 1, 1]] } } },
    dash: { len: 1.5, when: ['attack', 3], tracks: { body: { rot: [[0, 0, 0, 0], [.45, 40, 0, 0], [.9, 58, 0, 0], [1.5, 0, 0, 0]] }, arm_l: { rot: [[0, 0, 0, 0], [.45, 50, 0, -10], [.7, -130, 0, 0], [1.5, 0, 0, 0]] }, arm_r: { rot: [[0, 0, 0, 0], [.45, 50, 0, 10], [.7, -130, 0, 0], [1.5, 0, 0, 0]] }, leg_l: { rot: [[0, 0, 0, 0], [.5, -40, 0, 0], [.9, 40, 0, 0], [1.5, 0, 0, 0]] }, leg_r: { rot: [[0, 0, 0, 0], [.5, 40, 0, 0], [.9, -40, 0, 0], [1.5, 0, 0, 0]] } } },
  },
  egg: [['....aaaa....', '...abbbba...', 'c..abbbba..c', 'cccarrrracccc'.slice(0, 12), 'c.aarrrraa.c', '..abbbbbba..', '..abyyyyba..', '..abywyyba..', '..abyyyyba..', '..abbbbbba..', '...abbbba...', '....aaaa....'], { a: '#3a392f', b: '#8a8468', c: '#a8623a', r: '#7a2f22', y: '#c9a227', w: '#f4efd0' }],
}));

// ------------------------------------------------------------------ 3. Glass Widow : ses plaques renvoient les balles
const shard = (x, y, z, w, h, d) => box(x, y, z, w, h, d, M.glass);
sheets.push(mob({
  name: 'GlassWidow', reg: 'glass_widow', title: 'Glass Widow', atlas: 160, size: [2.2, 2.2], shadow: 1.4, bar: 'GREEN', hp: 260, armor: 2, dmg: 8, speed: 0.29, sight: 30, xp: 120, weight: 2, gait: [4.2, 2.6],
  biomes: [['TrinititeDesert', 'trinitite_desert']], look: ['head'],
  snd: ['entity.spider.ambient', 'block.glass.hit', 'block.glass.break', 'block.amethyst_block.step'],
  drops: [['vitrified_lens', 1, 2, 100], ['trinitite', 6, 12, 100], ['enricheduranium', 1, 2, 40]],
  parts: [
    part('widow', null, [0, 24, 0]),
    part('body', 'widow', [0, -13, 0], [box(-6, -4, -7, 12, 8, 12, M.dark), box(-4, -5, -6, 8, 2, 9, M.glass)]),
    part('head', 'body', [0, -1, -7], [box(-4, -4, -6, 8, 7, 6, M.dark), box(-3, -3, -6.6, 2, 2, 1, M.glow('#7dffb0')), box(1, -3, -6.6, 2, 2, 1, M.glow('#7dffb0')), box(-1.5, -.5, -6.5, 1, 1, 1, M.glow('#7dffb0')), box(.5, -.5, -6.5, 1, 1, 1, M.glow('#7dffb0')), box(-3, 2, -7, 2, 5, 2, M.glass), box(1, 2, -7, 2, 5, 2, M.glass)]),
    part('abdomen', 'body', [0, -2, 5], [box(-7, -9, 0, 14, 13, 14, M.dark), box(-4, -6, 13.6, 8, 8, 2, M.glow('#4dffa0'))], [14, 0, 0]),
    part('plates', 'abdomen', [0, -3, 7], [shard(-8, -10, -7, 7, 3, 7), shard(1, -10, -7, 7, 3, 7), shard(-8, -10, 1, 7, 3, 7), shard(1, -10, 1, 7, 3, 7), shard(-10, -7, -6, 3, 10, 12), shard(7, -7, -6, 3, 10, 12), shard(-5, -14, -3, 2, 5, 2), shard(3, -15, 2, 2, 6, 2), shard(-1, -16, -1, 2, 7, 2)]),
    ...both((s, n) => [0, 1, 2, 3].flatMap(i => [
      part(`leg_${n}${i}`, 'body', [6 * s, 0, -5 + i * 3.4], [mir(s, 0, -1.5, -1.5, 12, 3, 3, M.dark)], [0, (32 - i * 22) * s, -34 * s]),
      part(`tip_${n}${i}`, `leg_${n}${i}`, [12 * s, 0, 0], [mir(s, -1, -1, -1, 20, 2, 2, M.glass)], [0, 0, 92 * s]),
    ])),
  ],
  anims: {
    idle: { len: 3, loop: true, tracks: { body: { pos: wave(6, 3, a => [0, Math.sin(a) * .6, 0]) }, abdomen: { rot: wave(6, 3, a => [Math.sin(a) * 3, 0, 0]) } } },
    walk: { len: .8, loop: true, tracks: Object.fromEntries(['l', 'r'].flatMap((n, k) => [0, 1, 2, 3].map(i => [`leg_${n}${i}`, { rot: wave(8, .8, a => { const p = a + (i % 2 ? Math.PI : 0) + k * Math.PI; return [0, Math.sin(p) * 20, Math.max(0, Math.cos(p)) * (k ? 14 : -14)]; }) }]))) },
    attack_stab: { len: 1.2, when: ['attack', 1], tracks: { leg_l0: { rot: [[0, 0, 0, 0], [.45, 0, 30, -50], [.65, 0, 40, 26], [1.2, 0, 0, 0]] }, leg_r0: { rot: [[0, 0, 0, 0], [.45, 0, -30, 50], [.65, 0, -40, -26], [1.2, 0, 0, 0]] }, body: { rot: [[0, 0, 0, 0], [.45, -22, 0, 0], [.65, 14, 0, 0], [1.2, 0, 0, 0]] } } },
    shards: { len: 1.8, when: ['attack', 2], tracks: { abdomen: { rot: [[0, 0, 0, 0], [.7, 62, 0, 0], [1.1, 66, 0, 0], [1.8, 0, 0, 0]] }, body: { rot: [[0, 0, 0, 0], [.7, 12, 0, 0], [1.1, 16, 0, 0], [1.8, 0, 0, 0]] } } },
    leap: { len: 2, when: ['attack', 3], tracks: { body: { pos: [[0, 0, 0, 0], [.5, 0, -5, 0], [.7, 0, 3, 0], [1.4, 0, -4, 0], [2, 0, 0, 0]] }, ...Object.fromEntries(['l', 'r'].flatMap((n, k) => [0, 1, 2, 3].map(i => [`leg_${n}${i}`, { rot: [[0, 0, 0, 0], [.5, 0, 0, k ? 22 : -22], [.8, 0, 0, k ? -40 : 40], [1.4, 0, 0, k ? 18 : -18], [2, 0, 0, 0]] }]))) } },
    broken: { len: 4, when: ['attack', 4], tracks: { body: { pos: [[0, 0, 0, 0], [.4, 0, -6, 0], [3.4, 0, -6, 0], [4, 0, 0, 0]] }, head: { rot: [[0, 0, 0, 0], [.4, 30, 10, 0], [2, 34, -10, 0], [3.4, 30, 8, 0], [4, 0, 0, 0]] } } },
    bare: { len: .5, loop: true, when: ['phase', 1], tracks: { plates: { scale: [[0, .01, .01, .01], [.5, .01, .01, .01]] } } },
  },
  egg: [['....aaaa....', '...agbgga...', '..agbggbga..', '..abggbgga..', '.agggbggbga.', '.abaaaaaaba.', '.aaeaaaaeaa.', '.agaaeeaaga.', '..agaaaaga..', '..abggggba..', '...agbbga...', '....aaaa....'], { a: '#22282a', b: '#c9ffe0', g: '#2f8f5b', e: '#7dffb0' }],
}));

// ------------------------------------------------------------------ 4. The Crucible : une poche de fonderie qui marche
sheets.push(mob({
  name: 'Crucible', reg: 'crucible', title: 'The Crucible', atlas: 160, size: [2.3, 2.9], shadow: 1.5, bar: 'RED', hp: 400, armor: 5, dmg: 10, speed: 0.21, sight: 30, xp: 140, weight: 2, gait: [2.6, 2], fireproof: true, glowWhen: ['phase', 0],
  biomes: [['CoriumBadlands', 'corium_badlands']], look: [],
  snd: ['block.lava.ambient', 'entity.blaze.hurt', 'entity.wither.death', 'entity.ravager.step'],
  drops: [['crucible_heart', 1, 2, 100], ['depleteduranium', 3, 6, 100], ['minecraft:netherite_scrap', 1, 1, 35]],
  parts: [
    part('crucible', null, [0, 24, 0]),
    ...both((s, n) => [['f', -7], ['b', 7]].flatMap(([k, z]) => [
      part(`leg_${k}${n}`, 'crucible', [9 * s, -14, z], [box(-3, -2, -3, 6, 9, 6, M.dark), box(-3.5, -3, -3.5, 7, 3, 7, M.hazard)], [0, 0, -8 * s]),
      part(`foot_${k}${n}`, `leg_${k}${n}`, [0, 7, 0], [box(-2.5, 0, -2.5, 5, 5, 5, M.steel), box(-4, 5, -4.5, 8, 3, 8, M.rust)], [0, 0, 8 * s]),
    ])),
    part('body', 'crucible', [0, -14, 0], [box(-10, -4, -9, 20, 4, 18, M.dark), box(-12, -20, -11, 24, 16, 3, M.panel), box(-12, -20, 8, 24, 16, 3, M.panel), box(-12, -20, -8, 3, 16, 16, M.panel), box(9, -20, -8, 3, 16, 16, M.panel), box(-9, -17, -8, 18, 3, 16, M.melt),
      box(-13, -22, -12, 26, 3, 3, M.rust), box(-13, -22, 9, 26, 3, 3, M.rust), box(-13, -22, -9, 3, 3, 18, M.rust), box(10, -22, -9, 3, 3, 18, M.rust), box(-3, -23, -15, 6, 4, 4, M.corium), box(-5, -13, -11.8, 3, 3, 1, M.glow('#ffb03a')), box(2, -13, -11.8, 3, 3, 1, M.glow('#ffb03a')), box(-5, -8, -11.6, 10, 2, 1, M.vent), box(-9, -19, -11.6, 2, 13, 1, M.corium), box(6, -19, -11.6, 3, 9, 1, M.corium)]),
    ...both((s, n) => [part('arm_' + n, 'body', [14 * s, -16, -1], [box(-2.5, -2.5, -2.5, 5, 5, 5, M.brass), box(-2, 1, -2, 4, 12, 4, M.dark)]), part('hook_' + n, 'arm_' + n, [0, 12, 0], [box(-3, 0, -5, 6, 9, 8, M.steel), box(-3.4, 6, -5.6, 7, 3, 3, M.corium), box(-1, 8, -8, 2, 3, 5, M.steel)])]),
  ],
  anims: {
    idle: { len: 3, loop: true, tracks: { body: { rot: wave(6, 3, a => [Math.sin(a) * 1.2, 0, Math.cos(a) * 1.2]) }, arm_l: { rot: wave(6, 3, a => [Math.sin(a) * 5, 0, -5]) }, arm_r: { rot: wave(6, 3, a => [Math.cos(a) * 5, 0, 5]) } } },
    walk: { len: 1.4, loop: true, tracks: { leg_fl: { rot: wave(8, 1.4, a => [Math.sin(a) * 24, 0, 0]) }, leg_br: { rot: wave(8, 1.4, a => [Math.sin(a) * 24, 0, 0]) }, leg_fr: { rot: wave(8, 1.4, a => [-Math.sin(a) * 24, 0, 0]) }, leg_bl: { rot: wave(8, 1.4, a => [-Math.sin(a) * 24, 0, 0]) }, body: { rot: wave(8, 1.4, a => [0, 0, Math.sin(a) * 4]) } } },
    attack_slam: { len: 1.5, when: ['attack', 1], tracks: { arm_l: { rot: [[0, 0, 0, 0], [.55, -150, 0, 0], [.75, -40, 0, 10], [1.1, -40, 0, 10], [1.5, 0, 0, 0]] }, arm_r: { rot: [[0, 0, 0, 0], [.55, -150, 0, 0], [.75, -40, 0, -10], [1.1, -40, 0, -10], [1.5, 0, 0, 0]] }, body: { rot: [[0, 0, 0, 0], [.55, -12, 0, 0], [.75, 20, 0, 0], [1.1, 18, 0, 0], [1.5, 0, 0, 0]] } } },
    pour: { len: 2.6, when: ['attack', 2], tracks: { body: { rot: [[0, 0, 0, 0], [.6, -18, 0, 0], [.9, 34, 0, 0], [2, 36, 0, 0], [2.6, 0, 0, 0]] }, arm_l: { rot: [[0, 0, 0, 0], [.6, 24, 0, -20], [2, 20, 0, -24], [2.6, 0, 0, 0]] }, arm_r: { rot: [[0, 0, 0, 0], [.6, 24, 0, 20], [2, 20, 0, 24], [2.6, 0, 0, 0]] } } },
    meltdown: { len: 4, when: ['attack', 3], sharp: true, tracks: { body: { rot: Array.from({ length: 41 }, (_, i) => [i / 10, i < 35 ? (i % 2 ? 1 : -1) * i / 9 : 0, 0, i < 35 ? (i % 3 - 1) * i / 9 : 0]), scale: [[0, 1, 1, 1], [3.3, 1.16, 1.1, 1.16], [3.5, .9, .8, .9], [4, 1, 1, 1]] } } },
    brittle: { len: 5, when: ['attack', 4], tracks: { body: { pos: [[0, 0, 0, 0], [.4, 0, -6, 0], [4.4, 0, -6, 0], [5, 0, 0, 0]], rot: [[0, 0, 0, 0], [.4, 12, 0, 6], [4.4, 12, 0, 6], [5, 0, 0, 0]] }, arm_l: { rot: [[0, 0, 0, 0], [.5, -20, 0, 12], [4.4, -20, 0, 12], [5, 0, 0, 0]] }, arm_r: { rot: [[0, 0, 0, 0], [.5, -20, 0, -12], [4.4, -20, 0, -12], [5, 0, 0, 0]] } } },
  },
  egg: [['.aaaaaaaaaa.', 'abmmommmoomba'.slice(0, 12), 'abmommoommba', '.abbbbbbbba.', '.abhhbbhhba.', '.abhhbbhhba.', '.abbbbbbbba.', '.abobbbboba.', '.aoobbbboaa.', '..abyybyba..', '..aabbbbaa..', '...aaaaaa...'], { a: '#22252a', b: '#59626c', m: '#ffd35a', o: '#e2560e', h: '#ffb03a', y: '#d3a017' }],
}));

// ------------------------------------------------------------------ 5. Spore Mother : ses nourrices la rendent intouchable
const cap = M.cap('#7a2f6a');
sheets.push(mob({
  name: 'SporeMother', reg: 'spore_mother', title: 'Spore Mother', atlas: 192, size: [2.0, 3.7], shadow: 1.6, bar: 'PURPLE', hp: 350, armor: 2, dmg: 7, speed: 0.15, sight: 30, xp: 130, weight: 2, gait: [3, 2],
  biomes: [['MutantGrove', 'mutant_grove']], look: [],
  snd: ['entity.shulker.ambient', 'entity.zoglin.hurt', 'entity.zoglin.death', 'block.fungus.step'],
  drops: [['matriarch_spore', 1, 2, 100], ['minecraft:shroomlight', 2, 4, 100], ['yellowcake', 1, 3, 50]],
  parts: [
    part('mother', null, [0, 24, 0]),
    part('body', 'mother', [0, -6, 0], [box(-6, -20, -6, 12, 22, 12, M.stem), box(-7, -6, -7, 14, 8, 14, M.stem), box(-4, -14, -6.7, 3, 2, 1, M.glow('#d8ff6a')), box(1, -14, -6.7, 3, 2, 1, M.glow('#d8ff6a')), box(-3, -10, -6.8, 6, 4, 1, M.gill), box(-7, -17, -2, 2, 5, 5, M.glow('#b6ff6a')), box(5, -12, -1, 2, 4, 4, M.glow('#b6ff6a'))]),
    part('cap', 'body', [0, -19, 0], [box(-16, -5, -16, 32, 6, 32, cap), box(-12, -10, -12, 24, 5, 24, cap), box(-7, -13, -7, 14, 3, 14, cap), box(-15, 1, -15, 30, 1, 30, M.gill), ...[[-14, -12], [11, -13], [-13, 10], [12, 9], [0, -15], [-15, 0], [13, 0]].map(([x, z], i) => box(x, 2, z, 2, 4 + (i % 3) * 2, 2, M.glow('#c8ff7a')))]),
    ...both((s, n) => [part('arm_' + n, 'body', [6 * s, -12, 0], [box(-2, -2, -2, 4, 13, 4, M.stem)], [0, 0, -34 * s]), part('claw_' + n, 'arm_' + n, [0, 11, 0], [box(-2.5, 0, -2.5, 5, 9, 5, M.stem), box(-2.5, 8, -3, 1, 6, 1, M.bone), box(0, 8, -3, 1, 7, 1, M.bone), box(2, 8, -3, 1, 6, 1, M.bone)], [0, 0, 26 * s])]),
    ...[[-6, -5, 40], [6, -5, -40], [-6, 6, 140], [6, 6, -140], [0, 7, 180]].map(([x, z, y], i) => part('root' + i, 'mother', [x, -6, z], [box(-2, 0, -9, 4, 4, 10, M.stem), box(-1.5, 3, -13, 3, 3, 6, M.stem)], [18, y, 0])),
  ],
  anims: {
    idle: { len: 4, loop: true, tracks: { cap: { scale: [[0, 1, 1, 1], [2, 1.05, .94, 1.05], [4, 1, 1, 1]] }, body: { rot: wave(6, 4, a => [Math.sin(a) * 2, 0, Math.cos(a) * 2]) }, arm_l: { rot: wave(6, 4, a => [Math.sin(a) * 10, 0, 0]) }, arm_r: { rot: wave(6, 4, a => [Math.cos(a) * 10, 0, 0]) } } },
    walk: { len: 1.6, loop: true, tracks: { ...Object.fromEntries([0, 1, 2, 3, 4].map(i => ['root' + i, { rot: wave(8, 1.6, a => [Math.sin(a + i * 1.9) * 16, 0, 0]) }])), body: { rot: wave(8, 1.6, a => [0, 0, Math.sin(a) * 6]) } } },
    attack_roots: { len: 1.6, when: ['attack', 1], tracks: { arm_l: { rot: [[0, 0, 0, 0], [.6, -160, 0, 20], [.85, -50, 0, 30], [1.6, 0, 0, 0]] }, arm_r: { rot: [[0, 0, 0, 0], [.6, -160, 0, -20], [.85, -50, 0, -30], [1.6, 0, 0, 0]] }, body: { rot: [[0, 0, 0, 0], [.6, -10, 0, 0], [.85, 20, 0, 0], [1.6, 0, 0, 0]] } } },
    volley: { len: 2.2, when: ['attack', 2], tracks: { cap: { scale: [[0, 1, 1, 1], [.7, 1.16, .8, 1.16], [.9, .9, 1.25, .9], [1.5, 1.05, .95, 1.05], [2.2, 1, 1, 1]] } } },
    call: { len: 2.5, when: ['attack', 3], tracks: { arm_l: { rot: [[0, 0, 0, 0], [.7, -60, 0, -90], [1.9, -70, 0, -96], [2.5, 0, 0, 0]] }, arm_r: { rot: [[0, 0, 0, 0], [.7, -60, 0, 90], [1.9, -70, 0, 96], [2.5, 0, 0, 0]] }, cap: { rot: [[0, 0, 0, 0], [.7, -16, 0, 0], [1.9, -18, 0, 0], [2.5, 0, 0, 0]] } } },
    withered: { len: 2, loop: true, when: ['phase', 1], tracks: { cap: { rot: [[0, 16, 0, 6], [1, 19, 0, 4], [2, 16, 0, 6]], pos: [[0, 0, -2, 0], [2, 0, -2, 0]] }, body: { rot: [[0, 12, 0, 0], [1, 14, 0, 0], [2, 12, 0, 0]] } } },
  },
  egg: [['....pppp....', '..ppwppppp..', '.ppppppwppp.', '.pwppppppwp.', 'ppppwppppppp', 'gggggggggggg', '...ssssss...', '...sesses...', '...ssssss...', '...ssggss...', '..ssssssss..', '..s.ss.ss.s.'], { p: '#7a2f6a', w: '#e8f5c0', g: '#b79a86', s: '#9a8d78', e: '#d8ff6a' }],
}));

// ------------------------------------------------------------------ butin
const loot = [
  ['WardenRotor', 'Warden Rotor', ['Still spinning, slightly.', 'Used at the Gunsmith Bench.'], ['......s......', '..ss..s..ss..', '..sls.s.sls..', '...sls.sls...', '....sbbbs....', '.ssssbwbssss.', '....sbbbs....', '...sls.sls...', '..sls.s.sls..', '..ss..s..ss..', '......s......'], { s: '#8d959c', l: '#c4ccd2', b: '#a88a3f', w: '#ff8a2a' }],
  ['ResonantDosimeter', 'Resonant Dosimeter', ['While you sneak, it reveals every living thing within 24 blocks.', 'Keep it anywhere in your inventory.'], ['....cc.cc....', '...c..c..c...', '....c.c.c....', '..yyyyyyyyy..', '..yddddddyy..', '..ydwwwwdry..', '..ydwrwwdgy..', '..ydwwrwdyy..', '..yddddddyy..', '..yyyyyyyyy..', '...k.....k...'], { c: '#a8623a', y: '#c9a227', d: '#2a2d32', w: '#f4efd0', r: '#d8402a', g: '#7dff5a', k: '#59626c' }],
  ['VitrifiedLens', 'Vitrified Lens', ['Bends light, and other things.', 'Used at the Gunsmith Bench.'], ['....kkkkk....', '..kkgggggkk..', '.kggwwggggk..', '.kgwwgggggk..', 'kggwggggggggk'.slice(0, 13), 'kgggggggglgk.', 'kgggggggllgk.', '.kggggglllk..', '.kgggggllgk..', '..kkgggggkk..', '....kkkkk....'], { k: '#4b525a', g: '#2f8f5b', w: '#e9fff2', l: '#7fe0a8' }],
  ['CrucibleHeart', 'Crucible Heart', ['Never cools down.', 'Used at the Gunsmith Bench.'], ['...kkk.kkk...', '..kookkoook..', '.koyyookook..', '.koywyyoooook'.slice(0, 13), '.kooyyyyoook.', '.kkooyyoookk.', '..kkoooookk..', '...kkoookk...', '....kkokk....', '.....kkk.....'], { k: '#2a201c', o: '#e2560e', y: '#ffd35a', w: '#fff6d0' }],
  ['MatriarchSpore', 'Matriarch Spore', ['It breathes.', 'Used at the Gunsmith Bench.'], ['.....pp......', '...pppppp....', '..ppwpppppp..', '..pppppwppp..', '.ppgpppppppp.', '.pppppgppwpp.', '..pwpppppppp.', '..ppppwppp...', '...ppppppp...', '....s.s.s....', '....s...s....'], { p: '#7a2f6a', w: '#e8f5c0', g: '#c8ff7a', s: '#b79a86' }],
];
for (const [name, title, tip, rows, pal] of loot) {
  mc.item(name, title, { p: '~/mob/wasteland/butin', rarity: name === 'ResonantDosimeter' ? 'RARE' : 'UNCOMMON', stack: name === 'ResonantDosimeter' ? 1 : 64, tip, fire: name === 'CrucibleHeart' });
  const im = icon(rows, pal); im.save(mc.abs(`${mc.A}textures/item/${mc.snake(name)}.png`)); sheets.push([name, im]);
}
mc.save();
const { Img } = require('./art.js');
for (const n of ['turbine_warden', 'dosimetrist', 'glass_widow', 'crucible', 'spore_mother']) sheets.push([n, Img.load(mc.abs(`${mc.A}textures/item/${n}_spawn_egg.png`))]);
if (process.argv[2]) sheet(sheets, process.argv[2], { cols: 5, cell: 300 });
if (process.env.APERCU) sheet(require('./mob.js').PREVIEW, process.env.APERCU, { cols: 4, cell: 308 });
