// Fiches JSON des armes et des accessoires : data/uranium/guns/<arme>.json et data/uranium/attachments/<objet>.json (lues par item/GunData.java).
// node tools/atelier/guns_data.js            cree les fiches manquantes, puis controle tout. Une fiche existante n'est JAMAIS reecrite : c'est elle la source.
// node tools/atelier/guns_data.js tout       reecrit tout depuis Gun.java, GunContent.java et le tableau FEEL ci-dessous.
// node tools/atelier/guns_data.js tableau f.md   ecrit le tableau des comportements et la comparaison avec les anciennes stats.
const fs = require('fs'), mc = require('./mc.js'), { Img, hex, mix, clamp } = require('./art.js'), { A, D, J } = mc, ALL = process.argv[2] === 'tout';
const gunJava = mc.read(`${J}item/Gun.java`), content = mc.read(`${J}item/GunContent.java`), id = s => s === 'glock' ? 'glock17' : s, F = s => +s.replace('f', '');

// ------------------------------------------------------------------ anciennes stats : les colonnes de l'enumeration, inchangees
const BASE = {};
for (const m of gunJava.matchAll(/^\t([A-Z0-9_]+)\("(\w+)", "(\w+)", (.*?)\)[,;]/gm)) { const v = m[4].split(',').map(x => x.trim()); BASE[id(m[2])] = { name: m[1], sound: m[2], ammo: m[3], mag: +v[0], dmg: F(v[1]), pellets: +v[2], range: +v[3], hip: +v[4], aim: +v[5], sight: +v[6], cd: +v[7], auto: v[8] === 'true', recoil: F(v[9]), load: +v[10], rel: +v[11], empty: +v[12], shells: v[13] === 'true' }; }
if (Object.keys(BASE).length !== 21) throw new Error('21 armes attendues : ' + Object.keys(BASE).length);
const pick = (re, k, d) => { const m = gunJava.match(re); if (!m) throw new Error('repere ' + re); return m; };
const EFFECT = Object.fromEntries([...pick(/defaultEffect\(\) \{([\s\S]*?)default/)[1].matchAll(/case (\w+) -> Effect\.(\w+)/g)].map(m => [m[1], m[2].toLowerCase()]));
const COLOR = {}; for (const m of pick(/defaultColor\(\) \{([\s\S]*?)default/)[1].matchAll(/case ([\w, ]+) -> 0x(\w+)/g)) for (const n of m[1].split(', ')) COLOR[n] = '#' + m[2];
/** Traduction de Gun.defaultFits. */
const fits = g => { const is = (...n) => n.includes(g.name), side = is('GLOCK17', 'HALF_LIFE_REVOLVER', 'RADIUM_PLASMA_PISTOL', 'ISOTOPE_PISTOL', 'TWIN_ROD'), pump = is('SHOTGUN', 'LEAD_SLINGER', 'BLIGHT_LAUNCHER'), optic = !is('CHERENKOV_RIFLE', 'CENTRIFUGE_MINIGUN', 'THORIUM_COIL_GUN', 'POLONIUM_RAILGUN'), bullets = g.ammo.startsWith('ammo_') && !is('CENTRIFUGE_MINIGUN', 'WHISPER_CARBINE'), grip = !side && !pump && !is('CENTRIFUGE_MINIGUN', 'CORIUM_LAUNCHER');
  return Object.entries({ red_dot_sight: optic, marksman_scope: optic && !side && !is('SLAGTHROWER'), vitrified_optic: optic, silencer_9mm: is('GLOCK17', 'NEUTRON_SMG', 'ISOTOPE_PISTOL'), muzzle_brake: bullets, long_barrel: bullets, extended_magazine_9mm: is('GLOCK17'), drum_magazine: is('AK47', 'FALLOUT_CARBINE', 'NEUTRON_SMG', 'WHISPER_CARBINE'), vertical_grip: grip, angled_grip: grip, skeleton_stock: side, heavy_stock: !side && !is('CENTRIFUGE_MINIGUN', 'WHISPER_CARBINE'), coolant_module: !g.shells && !is('PIPE_RIFLE'), isotope_module: !is('ISOTOPE_PISTOL', 'SLAGTHROWER') }).filter(e => e[1]).map(e => e[0]); };

// ------------------------------------------------------------------ nouveau : ce que chaque arme fait de plus. Rien ici ne change une stat existante a l'arret, au premier tir, de pres et au corps.
const PISTOL = { head: 1.5, fall: [.5, .7], bloom: .1, move: .25, side: .3, back: .7, ticks: 3, flash: .8, tracer: '#ffdca0' }, RIFLE = { head: 1.5, fall: [.55, .7], pen: 1, bloom: .09, move: .4, side: .35, back: .55, ticks: 4, flash: 1, tracer: '#ffd08a' }, PUMP = { head: 1.2, fall: [.4, .5], bloom: 0, move: .15, side: .25, back: .75, ticks: 4, flash: 1.4, smoke: 2, tracer: '' }, BEAM = { head: 1.25, fall: [1, 1], bloom: 0, move: .3, side: .15, back: .8, ticks: 4, flash: .7, smoke: 0, tracer: '', casing: '' };
const FEEL = {
  glock17: PISTOL, ak47: { ...RIFLE, side: .45, every: 2 }, shotgun: PUMP, neutron_smg: { ...PISTOL, bloom: .07, side: .4, back: .5, every: 2, tracer: '#9affc0' }, half_life_revolver: { ...PISTOL, head: 1.6, pen: 1, flash: 1.2, type: 'revolver', onReload: true },
  twin_rod: { ...PUMP, type: 'break', onReload: true, flash: 1.7 }, fallout_carbine: { ...RIFLE, side: .2 }, cherenkov_rifle: { ...RIFLE, fall: [1, 1], pen: 2, bloom: 0, move: .8, side: .1, back: .8, ticks: 6, flash: 1.4, tracer: '', type: 'bolt' },
  centrifuge_minigun: { ...RIFLE, head: 1.25, bloom: .02, max: .6, move: .5, back: .3, ticks: 6, every: 3, flash: .9 }, thorium_coil_gun: BEAM, corium_launcher: { ...BEAM, head: 1, ticks: 6, flash: 1.3, smoke: 2, speed: 2.4, gravity: .035 }, radium_plasma_pistol: { ...BEAM, ticks: 3, speed: 3.2, gravity: 0 },
  polonium_railgun: { ...BEAM, pen: 3, ticks: 7, flash: 1.5, back: .9 }, pipe_rifle: { ...RIFLE, smoke: 3, onReload: true, type: 'bolt' }, lead_slinger: { ...PUMP, head: 1.4, fall: [.5, .6], tracer: '#ffd08a' }, isotope_pistol: { ...PISTOL, tracer: '#9dff2e' }, cyclone_lmg: { ...RIFLE, head: 1.25, bloom: .04, max: .8, move: .6, back: .35, ticks: 7, every: 3 },
  whisper_carbine: { ...RIFLE, flash: .15, smoke: .5, side: .25, tracer: '', noise: 10 }, prism_rifle: BEAM, slagthrower: { ...BEAM, head: 1, flash: 0, smoke: 1 }, blight_launcher: { ...BEAM, head: 1, flash: .8, smoke: 2, ticks: 6, speed: 1.9, gravity: .04 },
};
const gun = (k, g) => { const f = FEEL[k]; return {
  ammo: g.ammo, magazine: g.mag, mode: g.auto ? 'auto' : /FALLOUT_CARBINE|ISOTOPE_PISTOL/.test(g.name) ? 'burst' : 'semi', burst: /FALLOUT_CARBINE|ISOTOPE_PISTOL/.test(g.name) ? 3 : 1, cooldown: g.cd, range: g.range, noise: f.noise ?? 64,
  damage: { base: g.dmg, pellets: g.pellets, head: f.head, falloff_start: f.fall[0], falloff_min: f.fall[1], penetration: f.pen || 0 },
  spread: { hip: g.hip, aim: g.aim, sight: g.sight, bloom: f.bloom, bloom_max: f.max ?? 1, bloom_decay: .1, move: f.move, crouch: .75 },
  recoil: { vertical: g.recoil, horizontal: f.side, recovery: f.back },
  aim: { ticks: f.ticks, zoom: k === 'cherenkov_rifle' ? .16 : .75, scope: k === 'cherenkov_rifle' },
  reload: { type: g.shells ? 'shells' : f.type || 'magazine', load_at: g.load, ticks: g.rel, empty_ticks: g.empty, rate: { pipe_rifle: 1.6, cyclone_lmg: .65 }[k] || 1, sprint_cancels: true },
  projectile: f.speed ? { type: 'physical', speed: f.speed, gravity: f.gravity } : { type: 'hitscan' },
  effect: EFFECT[g.name] || 'none', color: COLOR[g.name] || '#B45CFF',
  visual: { flash: f.flash, flash_color: f.tracer === '' && EFFECT[g.name] && !/SILENT/i.test(EFFECT[g.name]) ? COLOR[g.name] || '#B45CFF' : '#ffd28a', smoke: f.smoke ?? 1, tracer: f.tracer, tracer_every: f.every || 1, casing: f.casing ?? (g.ammo.startsWith('ammo_') ? g.ammo : ''), casing_on_reload: !!f.onReload },
  sounds: { fire: g.sound + '_fire', reload: g.sound + '_reload', reload_empty: g.sound + '_reload_empty' }, animations: { fire: 'fire', reload: 'reload', reload_empty: 'reload_empty' }, attachments: fits(g) }; };
const COLS = ['damage', 'range', 'hip', 'aim', 'recoil', 'cooldown', 'reload', 'capacity', 'noise'], ATT = {};
for (const m of content.matchAll(/^\t\t[A-Z_]+\("(\w+)", "mod\w+", Category\.(\w+), ([\d., ]+)\)/gm)) { const v = m[3].split(',').map(Number), scope = m[1] === 'marksman_scope'; ATT[m[1]] = { category: m[2].toLowerCase(), ...Object.fromEntries(COLS.map((c, i) => [c, v[i]])), ...(m[2] === 'OPTIC' ? { zoom: scope ? .25 : .55, sight_y: scope ? 4.9 : 4.3, scope } : {}) }; }
if (Object.keys(ATT).length !== 14) throw new Error('14 accessoires attendus : ' + Object.keys(ATT).length);

// deuxieme serie (guns_plus.js) : Gun.java n'a que le nom, la fiche dit tout ; on la controle contre le modele d'une fiche complete
const SECOND = [...gunJava.matchAll(/\b[A-Z0-9_]+\("(\w+)"\)[,;]/g)].map(m => m[1]), PIECES = require('./armes_pieces.js'), PLUS = require('./guns_plus.js')(PIECES), REAL = require('./armes_reelles.js')(PIECES); for (const k of [...Object.keys(PLUS.G), ...Object.keys(REAL.G)]) if (!SECOND.includes(k)) throw new Error('absente de Gun.java : ' + k);
for (const m of content.matchAll(/^\t\t[A-Z_]+\("(\w+)", "mod\w+", Category\.(\w+)\)[,;]/gm)) ATT[m[1]] = JSON.parse(mc.read(`${D}attachments/${m[1]}.json`));
if (Object.keys(ATT).length !== 14 + Object.keys(PLUS.ATT).length) throw new Error('accessoires de GunContent et de guns_plus.js differents');
let made = 0; const put = (f, o) => { if (ALL || !fs.existsSync(mc.abs(f))) { mc.json(f, o); made++; } };
for (const [k, g] of Object.entries(BASE)) put(`${D}guns/${k}.json`, gun(k, g));
for (const [k, a] of Object.entries(ATT)) put(`${D}attachments/${k}.json`, a);

// ------------------------------------------------------------------ flash de bouche : a gauche une etoile, a droite une flamme (la couleur vient de la fiche)
{ const f = `${A}textures/entities/muzzle_flash.png`; if (ALL || !fs.existsSync(mc.abs(f))) { const N = 32, im = new Img(N * 2, N); for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) {
  const u = (x + .5) / N * 2 - 1, v = (y + .5) / N * 2 - 1, r = Math.hypot(u, v), a = Math.atan2(v, u), k = clamp((.42 + .5 * Math.pow(Math.abs(Math.cos(a * 2.5)), 5) - r) * 2.6); if (k > .02) im.set(x, y, [...mix([255, 190, 120], [255, 255, 255], k), Math.round(255 * k)]);
  const t = (x + .5) / N, w = Math.pow(Math.sin(Math.PI * Math.min(1, t * .8 + .2)), .8) * (.8 + .2 * Math.sin(t * 19)), q = clamp((w - Math.abs(v)) * 2.4) * (1 - t * .75); if (q > .02) im.set(N + x, y, [...mix([255, 170, 90], [255, 255, 255], q), Math.round(255 * q)]); } im.save(mc.abs(f)); } }

// ------------------------------------------------------------------ controle
const bad = [], say = (k, t) => bad.push(`${k} : ${t}`), EFFECTS = [...mc.read(`${J}UraniumGuns.java`).match(/enum Effect \{([\s\S]*?)\n    \}/)[1].matchAll(/^\s+([A-Z]+)[,\s]/gm)].map(m => m[1].toLowerCase()), sounds = JSON.parse(mc.read('src/main/resources/assets/uranium_guns/sounds.json')), GUNS = {};
const itemExists = n => fs.existsSync(mc.abs(`${A}items/${n}.json`)), glockAnim = [...mc.read(`${J}client/model/animations/glock17Animation.java`).matchAll(/AnimationDefinition (\w+) = AnimationDefinition\.Builder\.withLength\(([\d.]+)F?\)/g)].reduce((o, m) => (o[m[1]] = { length: +m[2] }, o), {});
const extra = ['guided', 'burn', 'speed', 'gravity', 'radius', 'irradiate', 'sidearm', 'style', 'view', 'hide_empty'];
for (const k of [...Object.keys(BASE), ...SECOND]) {
  const o = GUNS[k] = JSON.parse(mc.read(`${D}guns/${k}.json`)), like = gun(BASE[k] ? k : 'ak47', BASE[k] || BASE.ak47), walk = (a, b, p) => { for (const q of Object.keys(b)) if (!(q in a)) say(k, `champ manquant ${p}${q}`); else if (typeof a[q] !== typeof b[q]) say(k, `type de ${p}${q}`); for (const q of Object.keys(a)) if (!(q in b) && !extra.includes(q)) say(k, `champ inconnu ${p}${q}`); else if (b[q] && typeof b[q] === 'object' && !Array.isArray(b[q])) walk(a[q], b[q], p + q + '.'); };
  walk(o, like, '');
  if (!itemExists(o.ammo)) say(k, 'munition inconnue ' + o.ammo); if (o.visual.casing && !itemExists(o.visual.casing)) say(k, 'douille inconnue ' + o.visual.casing);
  if (!EFFECTS.includes(o.effect)) say(k, 'effet inconnu ' + o.effect); if (!['semi', 'auto', 'burst'].includes(o.mode)) say(k, 'mode ' + o.mode); if (o.mode === 'burst' !== o.burst > 1) say(k, 'rafale et mode ne vont pas ensemble');
  for (const a of o.attachments) if (!ATT[a]) say(k, 'accessoire inconnu ' + a); for (const c of [o.color, o.visual.flash_color, o.visual.tracer]) if (c && !/^#[0-9a-f]{6}$/i.test(c)) say(k, 'couleur ' + c);
  for (const s of ['fire', 'reload', ...(o.reload.type === 'shells' ? [] : ['reload_empty'])]) if (!sounds[o.sounds[s]]) say(k, 'son absent ' + o.sounds[s]);
  if (o.projectile.type === 'physical' !== (o.projectile.speed || 0) > 0) say(k, 'projectile physique sans vitesse');
  const anim = k === 'glock17' ? glockAnim : (q => q.animations || JSON.parse(mc.read(`${A}gun_meshes/${q.rig}.json`)).animations)(JSON.parse(mc.read(`${A}gun_meshes/${k}.json`))), len = n => anim[n] ? anim[n].length * 20 : NaN; // les durees suivent les animations (les armes a cartouches enchainent avant la fin du geste)
  if (o.reload.type !== 'shells') { if (Math.abs(len(o.animations.reload) - o.reload.ticks) > 1) say(k, `rechargement ${o.reload.ticks} ticks, animation ${len(o.animations.reload)}`); if (Math.abs(len(o.animations.reload_empty) - o.reload.empty_ticks) > 1) say(k, `rechargement a vide ${o.reload.empty_ticks} ticks, animation ${len(o.animations.reload_empty)}`); }
  if (o.reload.load_at > Math.min(o.reload.ticks, o.reload.empty_ticks)) say(k, 'load_at apres la fin'); if (!anim[o.animations.fire]) say(k, 'animation de tir absente');
}
for (const k of Object.keys(ATT)) for (const c of Object.keys(ATT[k])) if (!(c in JSON.parse(mc.read(`${D}attachments/${k}.json`)))) say(k, 'champ manquant ' + c);
for (const f of fs.readdirSync(mc.abs(`${D}guns`))) if (f.endsWith('.json') && !BASE[f.slice(0, -5)] && !SECOND.includes(f.slice(0, -5))) say(f, 'aucune arme de ce nom');
if (bad.length) { console.error(bad.join('\n')); process.exitCode = 1; } else console.log(`${made} fiches ecrites ; ${Object.keys(GUNS).length} armes et ${Object.keys(ATT).length} accessoires controles`);

// ------------------------------------------------------------------ tableau
if (process.argv[2] === 'tableau') {
  const row = a => `| ${a.join(' | ')} |`, dps = (d, cd, n, b) => Math.round(d * n * b * 20 / cd * 10) / 10, out = ['# Armes : stats avant/après et comportements', '', 'Avant = colonnes de `Gun.java` ; après = fiche JSON. Une seule valeur : rien n\'a changé.', '', row(['Arme', 'Dégâts', 'Chargeur', 'Portée', 'Cadence (ticks)', 'Dispersion hanche/visée/point', 'Recul', 'Rechargement', 'Dégâts/s']), row(Array(9).fill('---'))], vs = (a, b) => a === b ? `${a}` : `${a} → **${b}**`; let diff = 0;
  for (const [k, g] of Object.entries(BASE)) { const o = GUNS[k], c = [[g.dmg, o.damage.base], [g.pellets, o.damage.pellets], [g.mag, o.magazine], [g.range, o.range], [g.cd, o.cooldown], [g.hip, o.spread.hip], [g.aim, o.spread.aim], [g.sight, o.spread.sight], [g.recoil, o.recoil.vertical], [g.load, o.reload.load_at], [g.rel, o.reload.ticks], [g.empty, o.reload.empty_ticks]]; diff += c.filter(([a, b]) => a !== b).length; const v = c.map(([a, b]) => vs(a, b)); out.push(row([k, v[0] + (g.pellets > 1 ? ' ×' + v[1] : ''), v[2], v[3], v[4], `${v[5]} / ${v[6]} / ${v[7]}`, v[8], `${v[9]} / ${v[10]} / ${v[11]}`, dps(o.damage.base, o.cooldown, o.damage.pellets, o.burst)])); }
  out.push('', `Écarts : **${diff}**`, '', row(['Arme', 'Projectile', 'Effet', 'Tête', 'Dégâts au bout de la portée', 'Vitres traversées', 'Recul latéral / retour', 'Dispersion par tir (max)', 'Traçante', 'Douille']), row(Array(10).fill('---')));
  for (const [k, o] of Object.entries(GUNS)) out.push(row([k, o.projectile.speed ? `physique, ${o.projectile.speed} blocs/tick, chute ${o.projectile.gravity}` : 'instantané', o.effect, '×' + o.damage.head, Math.round(o.damage.falloff_min * 100) + ' %', o.damage.penetration, `${Math.round(o.recoil.horizontal * 100)} % / ${Math.round(o.recoil.recovery * 100)} %`, o.spread.bloom ? `+${Math.round(o.spread.bloom * 100)} % (${Math.round(o.spread.bloom_max * 100)} %)` : 'aucune', o.visual.tracer || '-', o.visual.casing ? o.visual.casing + (o.visual.casing_on_reload ? ' (au rechargement)' : '') : '-']));
  fs.writeFileSync(process.argv[3], out.join('\n') + '\n'); console.log('ecarts de stats :', diff);
}
