// Assemble TOUTES les armes a feu : maillages, images, icones, fiches JSON, munitions, accessoires, sons, recettes d'etabli et noeuds. Remplace guns.js et armory.js.
// node tools/atelier/armes.js seul=ak47,glock17     mise au point rapide : maillage, gestes et icones de ces armes seulement (relancer ensuite sans « seul »)
// node tools/atelier/armes.js [planche.png] [fiches]     MCreator ferme. « fiches » reecrit les fiches JSON des series 2 et 3 (sans lui, une fiche existante n'est jamais touchee).
// Armes refaites dans le style detaille : armes_fines.js (elles remplacent la forme du meme nom, avec leur propre image armes_fines*.png).
// Formes : armes_anciennes.js (21 premieres), guns_plus.js (29), armes_reelles.js (100). Pieces et matieres : armes_pieces.js. Geometrie : facettes.js.
const fs = require('fs'), path = require('path'), mc = require('./mc.js'), L = require('./armes_pieces.js'), F = require('./facettes.js'), { gestes } = require('./armes_gestes.js'), { render } = require('./view.js'), { Img, hex, sheet } = require('./art.js'), X = require('./armes_fines.js'), CH = require('./armes_chargeurs.js'), { A, D, J } = mc;
const ONE = require('./armes_anciennes.js')(L), TWO = require('./guns_plus.js')(L), THREE = require('./armes_reelles.js')(L), { ATT, VAR, shape } = TWO, FORCE = process.argv.includes('fiches'), OUT = process.argv.find(a => /\.png$/i.test(a)), board = [];
const CAL = { ...TWO.CAL, ...THREE.CAL }, FAM = { ...TWO.F, ...THREE.F }, NEW = { ...TWO.G, ...THREE.G }, ALL = { ...ONE.GUNS, ...NEW }, fam = s => ({ ...FAM[s.f], ...s.x }), f3 = v => Math.round(v * 1e5) / 1e5;
const OLD_SIDE = ['glock17', 'half_life_revolver', 'radium_plasma_pistol', 'isotope_pistol', 'twin_rod'], side = id => NEW[id] ? !!fam(NEW[id]).side : OLD_SIDE.includes(id), MESH = `${A}gun_meshes/`, bin = (f, b) => { const p = mc.abs(f); if (!fs.existsSync(p) || !fs.readFileSync(p).equals(b)) fs.writeFileSync(p, b); };
const EN = mc.R.language_map.en_us, name = (id, en, fr, tip) => { mc.lang(`item.uranium.${id}`, en, fr); [].concat(tip || []).forEach((t, i) => mc.lang(`item.uranium.${id}.description_${i}`, t)); };

// ------------------------------------------------------------------ images : une par finition
const img = L.ATLAS.image(); img.save(mc.abs(`${A}textures/entities/armes.png`)); for (const [k, v] of Object.entries(L.FINISH)) L.ATLAS.image(v.over).save(mc.abs(`${A}textures/entities/armes_${k}.png`));
const fimg = X.ATLAS.image(); fimg.save(mc.abs(`${A}textures/entities/armes_fines.png`)); for (const [k, v] of Object.entries(X.FINISH)) X.ATLAS.image(v.over).save(mc.abs(`${A}textures/entities/armes_fines_${k}.png`));
const PAINTED = ['gun', 'park', 'poly', 'tan', 'olive'], flatCol = c => () => c, mask = L.ATLAS.image(Object.fromEntries([...L.ATLAS.solid, ...L.ATLAS.glow].map(m => [m, flatCol(PAINTED.includes(m) ? [250, 250, 250] : [0, 0, 0])])));
const VIEW = { w: 64, h: 64, pad: 3, yaw: -90, pitch: 0, roll: 32, bg: null }, line = im => { const o = new Img(im.w, im.h); for (let y = 0; y < im.h; y++) for (let x = 0; x < im.w; x++) { const c = im.get(x, y); if (c[3] > 100) o.set(x, y, [c[0], c[1], c[2], 255]); else if ([[1, 0], [-1, 0], [0, 1], [0, -1]].some(([a, b]) => x + a >= 0 && y + b >= 0 && x + a < im.w && y + b < im.h && im.get(x + a, y + b)[3] > 100)) o.set(x, y, [16, 17, 20, 255]); } return o; };
const shot = (m, org, o = {}, tex = img) => render(F.flat(m, tex, org), { ...VIEW, ...o });

// ------------------------------------------------------------------ une arme : maillage, squelette, icones
const mounts = {}, seen = {}, TUBE = ['bleeder7', 'shoulder4', 'recoilless84', 'hawk_missile', 'furnace202', 'rocket_launcher'];
/** Classe de tenue : arme de poing, tube d'epaule, arme lourde ou arme longue. */
const hold = (id, o) => TUBE.includes(id) ? 'tube' : side(id) && id !== 'twin_rod' ? 'pistol' : (o.style === 'heavy' || o.visual?.hide_empty) ? 'heavy' : 'long';
/** Reglages d'une arme : sa fiche, ou ce qu'elle dira a sa creation. */
const card = (id, s) => { const f = `${D}guns/${id}.json`; if (fs.existsSync(mc.abs(f)) && !(FORCE && NEW[id])) return JSON.parse(mc.read(f)); const q = fam(s), b = JSON.parse(mc.read(`${D}guns/${s.base}.json`)); return { magazine: s.s[1], cooldown: s.s[3], recoil: { vertical: s.s[9] }, reload: { ...b.reload, type: q.type || b.reload.type }, style: q.cls || 'rifle', visual: { hide_empty: !!q.hideEmpty }, ammo: s.s[0] }; };
/** Le geste de tir d'origine dit ce qui bouge : culasse, pompe, levier ou rien. */
const move = (id, s, r, bones, m, clip) => { const c = card(id, s), old = (s.anim ? TWO.animate(r.animations, s.anim) : r.animations).fire.bones, h = hold(id, c), z = (old.slide?.position || []).reduce((a, k) => Math.max(a, k[3]), 0);
  const action = s.base === 'cherenkov_rifle' ? 'bolt' : c.magazine === 1 || h === 'tube' ? 'none' : old.slide?.rotation && s.base !== 'half_life_revolver' ? 'lever' : old.arm_left ? 'pump' : 'auto', lock = h === 'pistol' && c.reload.type === 'magazine' && c.ammo.startsWith('ammo_') && id !== 'silent_rod' && s.base !== 'half_life_revolver' ? 3.4 : 0;
  return gestes({ id, side: h === 'pistol', type: c.reload.type, ticks: c.reload.ticks, empty: c.reload.empty_ticks, load: c.reload.load_at, cooldown: c.cooldown, recoil: c.recoil.vertical, magazine: c.magazine, action, stroke: z, lock, turn: action === 'bolt', cls: h, clip }, m, bones); };
/** Tenue a la hanche : place de l'os « frame » devant la camera, en blocs, et angles en degres. Comme dans TaCZ, l'arme reste presque parallele au regard. */
const HIP = { pistol: [.12, -.185, -.72, 2.5, 1.5, 2], long: [.19, -.215, -.72, 2.4, 1.2, 3], heavy: [.23, -.26, -.7, 2.5, 1, 2], tube: [.3, -.2, -.62, 2, .5, 0], bullpup: [.2, -.25, -.94, 2, 1, 2] };
function forge(id, s0) {
  const fine = X.FINES[id], s = fine ? { ...s0, sight: fine.sight, sy: fine.sight, top: fine.top, build: fine.build } : s0, tex = fine ? fimg : img;
  const r = L.rig(s.base), bones = { ...r.bones, ...(s.base === 'cherenkov_rifle' ? { slide: [0, -7.1, -5, 0, 0, 0] } : {}), ...(s.bones || {}) }, g = fine ? new X.Fine() : new L.Mesh(); if (!fine) L.trigger(g, bones); s.build(g, bones); if (!g.m.magazine?.length) g.on('magazine', L.org(bones, 'magazine')); const m = Object.fromEntries(Object.entries(g.m).filter(([, v]) => v.length)), at = Object.fromEntries(Object.keys(m).map(k => [k, L.org(bones, k.replace(/^glow_/, ''))]));
  const c0 = card(id, s), balls = {}, rounds = CH.load(balls, g.clip, c0.magazine, CH.kindOf(c0.ammo), g.atlas, g.px), clipped = rounds && g.clip.c; // les balles gardent leur nombre de faces : elles passent apres les ombres
  bin(`${MESH}${id}.mesh`, F.pack({ ...(fine ? X.shade(m, at) : m), ...balls })); const mv = move(id, s, r, bones, m, clipped ? g.clip : null); mc.write(`${MESH}${id}.json`, JSON.stringify({ bones: mv.bones, animations: mv.animations, events: mv.events, ...(rounds ? { rounds } : {}), ...(mv.lock ? { lock: mv.lock } : {}), ...(rounds && mv.swap ? { swap: mv.swap } : {}) }));
  const full = line(shot(m, at, {}, tex)), mk = shot(m, at, {}, mask), a = new Img(64, 64), b = new Img(64, 64); for (let y = 0; y < 64; y++) for (let x = 0; x < 64; x++) { const c = full.get(x, y); if (!c[3]) continue; if (mk.get(x, y)[3] > 100 && mk.get(x, y)[0] > 60) { const v = Math.min(255, (.3 * c[0] + .59 * c[1] + .11 * c[2]) * 1.9 + 70); b.set(x, y, [v, v, v, 255]); } else a.set(x, y, c); }
  full.save(mc.abs(`${A}textures/item/${id}_icon.png`)); a.save(mc.abs(`${A}textures/item/${id}_icon_a.png`)); b.save(mc.abs(`${A}textures/item/${id}_icon_b.png`)); board.push([id, render(F.flat(m, tex, at), { w: 420, h: 210, yaw: -66, pitch: 10, bg: [70, 74, 80] })]);
  // points de montage, en blocs, axes du jeu (x et y retournes)
  const pts = n => (m[n] || []).flatMap(q => q.v.map(p => p.slice(0, 3).map((v, i) => i < 2 ? -v / 16 : v / 16))), mid = (l, i) => (Math.min(...l.map(p => p[i])) + Math.max(...l.map(p => p[i]))) / 2, frame = pts('frame'), quads = (m.frame || []).map(q => q.v.map(p => p.slice(0, 3).map((v, i) => i < 2 ? -v / 16 : v / 16))), span = (lo, hi) => quads.filter(q => Math.min(...q.map(p => p[2])) < hi && Math.max(...q.map(p => p[2])) > lo).flat();
  const br = pts('barrel').concat(pts('glow_barrel')).length ? pts('barrel').concat(pts('glow_barrel')) : frame, bz = Math.min(...br.map(p => p[2])), tip = br.filter(p => p[2] < bz + .04), back = Math.max(...frame.map(p => p[2])), butt = side(id) ? [[0, -.02, Math.max(...frame.filter(p => p[1] > -.2 && p[1] < .1).map(p => p[2]))]] : frame.filter(p => p[2] > back - .12), o = { muzzle: [mid(tip, 0), mid(tip, 1), bz], stock: [0, Math.min(...butt.map(p => p[1])) + .04, side(id) ? butt[0][2] : back] };
  const hand = span(-1.45, -1.25).filter(p => p[1] < .25), low = span(-.62, -.42).filter(p => p[1] < .2); if (!side(id) && hand.length) o.grip = [0, Math.max(...hand.map(p => p[1])), -1.35]; else if (low.length) o.grip = [0, Math.max(...low.map(p => p[1])), -.52];
  const flank = span(-.4, -.2).filter(p => p[1] > -.36 && p[1] < .06); if (flank.length) o.module = [Math.min(...flank.map(p => p[0])), -.13, -.3]; const box = pts('magazine'); if (box.length) { const deep = Math.max(...box.map(p => p[1])), foot = box.filter(p => p[1] > deep - .05); o.magazine = [mid(foot, 0), deep - .02, mid(foot, 2)]; }
  mounts[id] = Object.fromEntries(Object.entries(o).map(([k, v]) => [k, v.map(f3)])); const z = Object.values(m).flatMap(l => l.flatMap(q => q.v.map(p => p[2] / 16))), zz = Object.entries(m).flatMap(([k, l]) => l.flatMap(q => q.v.map(p => (p[2] + at[k][2]) / 16))), lo = Math.min(...zz), hi = Math.max(...zz); seen[id] = g.faces;
  return { texture: fine ? 'armes_fines' : 'armes', sight_y: s.sy ?? s.sight, mount_y: f3((s.top ?? (s.sy ?? s.sight) - 1.15) - 3), mount_z: side(id) ? -2 : -4.5, aim_z: TUBE.includes(id) ? .4 : side(id) && id !== 'twin_rod' ? .5 : .85, mid_z: f3((lo + hi) / 2 + .5), menu_z: f3(1.16 - .72 * (hi - lo)), arm: side(id) && id !== 'twin_rod' ? 1.5 : hold(id, card(id, s)) === 'tube' ? 3.2 : 2.1, ...Object.fromEntries(HIP[bones.magazine[2] - bones.frame[2] > 6 && hold(id, card(id, s)) === 'long' ? 'bullpup' : hold(id, card(id, s))].map((v, i) => ['hip_' + ['x', 'y', 'z', 'yaw', 'pitch', 'roll'][i], v])), back: f3(hi * 16) };
}

// ------------------------------------------------------------------ fiches
const REEL = {}, put = (f, o) => { if (FORCE || !fs.existsSync(mc.abs(f))) mc.json(f, o); }, kits = a => ['ap', 'he', 'inc', 'op', ...(CAL[a] && CAL[a][5].includes('sub') ? ['sub'] : [])].map(k => 'kit_' + k);
const gunItem = id => { const plain = { type: 'minecraft:model', model: `uranium:item/${id}_icon` }, sp = x => ({ type: 'minecraft:special', base: `uranium:item/${id}`, model: { type: 'uranium:glock17', ...x, gun: id.toUpperCase() } });
  mc.json(`${A}items/${id}.json`, { model: { type: 'minecraft:select', property: 'minecraft:display_context', cases: [{ when: ['gui', 'fixed', 'ground'], model: { type: 'minecraft:select', property: 'minecraft:custom_model_data', index: 0, cases: Object.entries(L.FINISH).map(([k, v]) => ({ when: k, model: { type: 'minecraft:model', model: `uranium:item/${id}_icon_paint`, tints: [{ type: 'minecraft:constant', value: -1 }, { type: 'minecraft:constant', value: v.tint }] } })), fallback: plain } }, ...['firstperson_righthand', 'firstperson_lefthand'].map(w => ({ when: w, model: sp({ display: w }) }))], fallback: sp({}) } });
  mc.json(`${A}models/item/${id}_icon_paint.json`, { parent: 'item/generated', textures: { layer0: `uranium:item/${id}_icon_a`, layer1: `uranium:item/${id}_icon_b` } }); mc.json(`${A}models/item/${id}_icon.json`, { parent: 'item/generated', textures: { layer0: `uranium:item/${id}_icon` } });
  mc.write(`${A}models/item/${id}.json`, mc.read(`${A}models/item/ak47.json`).replace(/ak47/g, id)); };
const SEUL = process.argv.find(a => a.startsWith('seul='))?.slice(5).split(','); if (SEUL) { for (const id of SEUL) { const v = forge(id, ALL[id]), f = `${D}guns/${id}.json`, o = JSON.parse(mc.read(f)); o.view = v; mc.json(f, o); } console.log(SEUL.join(' ')); process.exit(0); } // mise au point : ne refait que ces armes, sans recettes ni registre
for (const [id, s] of Object.entries(ALL)) {
  const view = forge(id, s); if (process.env.SEC) continue; gunItem(id); const file = `${D}guns/${id}.json`; for (const k of Object.keys(L.FINISH)) for (const f of [`${A}textures/item/${id}_icon_${k}.png`, `${A}models/item/${id}_icon_${k}.json`]) if (fs.existsSync(mc.abs(f))) fs.unlinkSync(mc.abs(f)); // anciennes icones peintes, remplacees par la teinte
  if (NEW[id]) { name(id, ...s.t); const f = fam(s), [ammo, magazine, mode, cooldown, dmg, pellets, range, hip, aim, recoil] = s.s, r = JSON.parse(mc.read(`${D}guns/${s.base}.json`)).reload, bullets = ammo.startsWith('ammo_'), type = f.type || r.type, shells = type === 'shells', big = ['ammo_127', 'ammo_408', 'ammo_23'].includes(ammo), real = bullets && !['ammo_12g', 'ammo_23'].includes(ammo);
    const can = { red_dot_sight: 1, vitrified_optic: 1, thermal_optic: 1, marksman_scope: !f.side, precision_scope: s.f === 'sniper' || s.f === 'rifle', silencer_9mm: f.side && real && type === 'magazine' && !f.quiet, rifle_silencer: !f.side && real && !big && !f.quiet, muzzle_brake: bullets && !f.quiet, compensator: bullets && !f.quiet, long_barrel: bullets && !f.quiet && id !== 'sawed_off', match_barrel: bullets && !f.quiet && id !== 'sawed_off', heavy_barrel: bullets && !f.side && !f.quiet,
      extended_magazine: bullets && type === 'magazine' && magazine <= 60 && !f.fixed && id !== 'bullpup_pdw', quick_magazine: bullets && type === 'magazine' && !f.fixed && id !== 'bullpup_pdw', drum_magazine: s.base === 'ak47' && f.cls !== 'heavy' && bullets && mode === 'auto' && !f.fixed && !s.bones, skeleton_stock: f.side, heavy_stock: !f.side, tactical_stock: 1, vertical_grip: !f.side && !shells && s.f !== 'heavy', angled_grip: !f.side && !shells && s.f !== 'heavy', laser_grip: type !== 'break' && s.f !== 'heavy' && id !== 'lever_rifle', coolant_module: !shells && type !== 'break', overclock_module: mode === 'auto' || s.f === 'beam', isotope_module: !f.irradiate };
    put(file, { ammo, magazine, mode, burst: mode === 'burst' ? f.burst || 3 : 1, cooldown, range, noise: f.noise ?? (s.f === 'mg' || s.f === 'sniper' ? 80 : 64), damage: { base: dmg, pellets, head: f.head, falloff_start: f.fall[0], falloff_min: f.fall[1], penetration: f.pen || 0 },
      spread: { hip, aim, sight: +(aim * .6).toFixed(4), bloom: f.bloom, bloom_max: f.max ?? 1, bloom_decay: .1, move: f.move, crouch: .75 }, recoil: { vertical: recoil, horizontal: f.h, recovery: f.back }, aim: { ticks: f.ticks, zoom: f.scope ? .16 : .75, scope: !!f.scope }, reload: { ...r, type, rate: s.rate || 1 },
      projectile: f.speed ? { type: 'physical', speed: f.speed, gravity: f.gravity, radius: f.radius, ...(f.guided ? { guided: true } : {}) } : { type: 'hitscan', ...(f.radius ? { radius: f.radius } : {}) }, effect: f.effect || 'none', color: f.color || '#B45CFF', irradiate: !!f.irradiate,
      visual: { flash: f.flash, flash_color: f.color || '#ffd28a', smoke: f.smoke ?? 1, tracer: f.tracer, tracer_every: f.every || 1, casing: f.casing ?? (bullets ? ammo : ''), casing_on_reload: !!f.onReload || s.base === 'half_life_revolver', hide_empty: !!f.hideEmpty },
      sounds: { fire: id + '_fire', reload: id + '_reload', reload_empty: id + '_reload_empty' }, animations: { fire: 'fire', reload: 'reload', reload_empty: 'reload_empty' }, attachments: [...Object.keys(can).filter(k => can[k]), ...(bullets ? kits(ammo) : [])], sidearm: !!f.side, style: f.cls || 'rifle', view }); }
  const o = JSON.parse(mc.read(file)); if (JSON.stringify(o.view) !== JSON.stringify(view)) { o.view = view; mc.json(file, o); } REEL[id] = o; // le placement suit toujours le maillage
}
mc.write(`${MESH}mounts.json`, JSON.stringify(mounts));

// ------------------------------------------------------------------ accessoires, munitions, materiaux, kits de peinture
const plain = id => { mc.json(`${A}models/item/${id}.json`, { parent: 'item/generated', textures: { layer0: `uranium:item/${id}` } }); mc.json(`${A}items/${id}.json`, { model: { type: 'minecraft:model', model: `uranium:item/${id}` } }); }, icon = (id, m, o) => { const im = line(shot(m, {}, { roll: 0, ...o })); im.save(mc.abs(`${A}textures/item/${id}.png`)); board.push([id, im]); return im; };
const pg = new L.Mesh(); delete pg.m.frame; const LOOK = { thermal_optic: -24, vitrified_optic: -24, red_dot_sight: -28 }; for (const [id, f] of [...Object.entries(ONE.PARTS), ...Object.entries(ATT).map(([k, a]) => [k, a[7]])]) { f(pg); icon(id, Object.fromEntries(Object.entries(pg.m).filter(([k]) => k === id || k === id + '_glow')), { yaw: id.startsWith('kit_') ? 118 : LOOK[id] ?? -58, pitch: 14 }); } bin(`${MESH}parts.mesh`, F.pack(pg.m));
for (const [id, [en, fr, category, tip, stats]] of Object.entries(ATT)) { plain(id); name(id, en, fr, tip); put(`${D}attachments/${id}.json`, { category, ...stats }); }
const solo = f => { const g = new L.Mesh(); delete g.m.frame; f(g.on('x')); return g.m; };
const MAT = { ordnance_steel: [-50, g => g.poly([[-5, 0], [5, 0], [4, 3], [-4, 3]], 5, 'gun', { b: .5 })], rifled_barrel: [-50, g => g.cyl(-10, 8, 1.2, 1.2, 'gun', { ri: .7 }).cyl(-10.6, -8.6, 1.6, 1.6, 'steel', { ri: .7 }).cyl(6, 9, 1.8, 1.8, 'brass')], receiver: [-50, g => g.poly([[-6, 0], [6, 0], [6.6, 1], [6, 4], [-6, 4]], 2.8, 'gun', { b: .4 }).box(-1.55, 1.2, -4, 1.55, 2.6, 1, 'steel', 0).poly([[2, .2], [5, .2], [6, -4], [3.4, -4]], 1.6, 'walnut', { b: .3 }).bolts([[4.8, 3], [-5, 3], [-5, 1]], 1.4)], polymer_furniture: [-50, g => g.poly([[-7, 1], [-1, .6], [-1, 3.4], [-7, 3.2]], 2.6, 'poly', { b: .4 }).poly([[1, 3], [7.6, 3.4], [7.6, -2], [6.6, -2.4], [3, .4], [1, .6]], 1.8, 'poly', { b: .4 })], precision_optics: [148, g => g.cyl(-2, 2, 2.8, 2.8, 'brass', { n: 16, ri: 2.3 }).cyl(-1.6, -1.5, 2.3, 2.3, 'cyan', { n: 16 })],
  slag_charge: [-50, g => g.cyl(-3, 3, 1.6, 1.6, 'rust', { axis: 'y' }).cyl(2.8, 3.6, 1.8, 1.8, 'steel', { axis: 'y' }).cyl(-3.6, -2.8, 1.8, 1.8, 'steel', { axis: 'y' }).cyl(-1.2, 1.2, 1.66, 1.66, 'melt', { axis: 'y' })], spore_shell: [-50, g => g.cyl(-3, 1.4, 1.5, 1.5, 'cap', { axis: 'y' }).cyl(-3.8, -2.8, 1.7, 1.7, 'brass', { axis: 'y' }).cyl(1.4, 3.6, 1.5, .3, 'lime', { axis: 'y' })], corium_shell: [-50, g => g.cyl(-3, 1.4, 1.6, 1.6, 'gun', { axis: 'y' }).cyl(-3.8, -2.8, 1.8, 1.8, 'brass', { axis: 'y' }).cyl(1.4, 4, 1.6, .4, 'melt', { axis: 'y' }).cyl(-1, 0, 1.68, 1.68, 'melt', { axis: 'y' })] };
for (const [id, [yaw, f]] of Object.entries(MAT)) icon(id, solo(f), { yaw, pitch: 24 });
const KIT = { desert: ['Desert', 'Désert'], arctic: ['Arctic', 'Arctique'], cobalt: ['Cobalt', 'Cobalt'] }; for (const [k, v] of Object.entries(L.FINISH)) { const at = L.ATLAS.image(v.over), g = solo(g => g.cyl(-3.4, 3, 2.5, 2.5, 'gun', { axis: 'y', n: 14 }).cyl(3, 3.6, 2.6, 2.3, 'steel', { axis: 'y', n: 14 }).cyl(-3.9, -3.2, 2.6, 2.6, 'steel', { axis: 'y', n: 14 }).cyl(3.6, 4.6, 1.1, .9, 'poly', { axis: 'y', n: 10 }).cyl(4.6, 5.3, .5, .5, 'white', { axis: 'y', n: 8 })), im = line(render(F.flat(g, at), { ...VIEW, roll: 14, yaw: -40, pitch: 18 })); im.save(mc.abs(`${A}textures/item/paint_kit_${k}.png`)); board.push(['paint_kit_' + k, im]); if (KIT[k]) { plain('paint_kit_' + k); name('paint_kit_' + k, 'Paint Kit: ' + KIT[k][0], 'Kit de peinture : ' + KIT[k][1], ['Cosmetic finish for any weapon.', 'Fit it from the weapon menu (V).']); } }
const AMMO = [], LONE = ['grenade_40', 'rocket', 'energy_cell', 'tank_shell', 'shell_84', 'missile'];
for (const [id, [en, fr, form, make, tier, vars]] of Object.entries(CAL)) for (const v of [null, ...vars]) {
  const reg = v ? `${id}_${v}` : id, lone = LONE.includes(id), im = icon(reg, solo(g => shape(g, form, v)), { yaw: -50, pitch: 18, roll: lone ? 24 : 0 }); if (v) { const c = hex(VAR[v][3]); for (let y = -7; y <= 7; y++) for (let x = -7; x <= 7; x++) { const r = Math.hypot(x, y); if (r <= 7) im.set(55 + x, 55 + y, [...(r > 5.4 ? [16, 17, 20] : c), 255]); } im.save(mc.abs(`${A}textures/item/${reg}.png`)); }
  if (!v && !make) continue; plain(reg); const gauge = /^(ammo_12g|ammo_23)$/.test(id), what = lone ? '' : gauge ? ' Shells' : ' Rounds', frW = lone ? fr || 'Cellule d\'énergie' : (gauge ? 'Cartouches de ' + (id === 'ammo_12g' ? '12' : '23 mm') : 'Balles ' + (fr || en.replace('.', ','))), tag = v && (gauge && v === 'ap' ? 'Slug' : gauge && v === 'inc' ? 'Dragon' : VAR[v][0]), n = lone ? 2 : 8;
  name(reg, v ? (lone ? `${tag} ${en}` : `${en} ${tag}${what}`) : en + what, v ? `${frW} ${VAR[v][1]}${lone || v === 'du' ? '' : 's'}` : frW, v ? VAR[v][4] : lone ? (THREE.TIPS[id] || (id === 'rocket' ? 'For rocket launchers.' : 'For grenade launchers. Never breaks blocks.')) : null);
  AMMO.push([reg, ...(v ? [n, `${n} ${id}, ${VAR[v][5]}`] : make), v ? ORDER()[Math.max(ORDER().indexOf(tier), ORDER().indexOf(VAR[v][6]))] : tier, v ? `${en} ${tag}` : en + what.toLowerCase(), v ? VAR[v][4] : id === 'autocannon_round' ? 'For the autocannons of vehicles. Special variants are made from these at the gunsmith bench.' : 'Ammunition. Special variants are made from these at the gunsmith bench.']);
}

// ------------------------------------------------------------------ accessoires des 21 premieres armes : deduits de ce qu'elles acceptaient deja
for (const id of Object.keys(ONE.GUNS)) { const p = `${D}guns/${id}.json`, o = JSON.parse(mc.read(p)), has = x => o.attachments.includes(x), sd = side(id), shells = o.reload.type === 'shells', clip = o.reload.type === 'magazine', real = has('muzzle_brake'), add = { precision_scope: has('marksman_scope') && real, thermal_optic: has('red_dot_sight'), compensator: real, rifle_silencer: real && !sd && o.ammo !== 'ammo_12g', match_barrel: real, heavy_barrel: real && !sd, extended_magazine: real && clip && !has('extended_magazine_9mm') && o.magazine <= 60, quick_magazine: real && clip, tactical_stock: has('heavy_stock') || has('skeleton_stock'), laser_grip: has('vertical_grip') || sd && clip, overclock_module: has('coolant_module') && (o.mode === 'auto' || o.ammo === 'energy_cell'), ...(o.ammo.startsWith('ammo_') ? Object.fromEntries(kits(o.ammo).map(k => [k, 1])) : {}) }; o.attachments = [...o.attachments.filter(a => !ATT[a]), ...Object.keys(add).filter(k => add[k])]; mc.json(p, o); }

// ------------------------------------------------------------------ sons : les enregistrements CC0 du mod, a une autre hauteur
{ const sf = 'src/main/resources/assets/uranium_guns/sounds.json', snd = JSON.parse(mc.read(sf)), pit = (from, p) => from.sounds.map(x => ({ name: typeof x === 'string' ? x : x.name, pitch: p })); for (const [id, s] of Object.entries(NEW)) { const [f, p, r] = s.snd, sh = REEL[id].reload.type === 'shells'; snd[id + '_fire'] = { sounds: pit(f === 'silenced' ? snd.glock_fire_silenced : snd[f + '_fire'], p) }; snd[id + '_reload'] = { sounds: pit(snd[r + '_reload'], .95) }; if (!sh) snd[id + '_reload_empty'] = { sounds: pit(snd[r + '_reload_empty'] || snd[r + '_reload'], .95) }; } mc.write(sf, JSON.stringify(snd)); }

// ------------------------------------------------------------------ recettes et noeuds
/** Ordre de l'arbre ; pour chaque systeme : colonne, ligne et largeur du pave, et le noeud qui l'ouvre. */
function ORDER() { return ['steel', 'thorium', 'uranium', 'plastics', 'radium', 'polonium', 'plutonium']; }
{ const PLACE = { steel: ['METALS', 0, 39, 6, 'ar_bench'], thorium: ['THORIUM', 2, 39, 8, 'ar_receiver'], uranium: ['URANIUM', 0, 39, 12, 'enriched'], plastics: ['PLASTICS', 0, 39, 10, 'ar_polymer'], radium: ['RADIUM', 0, 39, 12, 'gate_radium'], polonium: ['POLONIUM', 0, 39, 6, 'po_ingot'], plutonium: ['PLUTONIUM', 6, 39, 6, 'pu_component'] }, esc = s => s.replace(/"/g, '\\"');
  const PAINT = { desert: '2 minecraft:sand, 1 minecraft:brown_dye, 1 minecraft:iron_ingot', arctic: '2 minecraft:white_dye, 1 minecraft:light_gray_dye, 1 minecraft:iron_ingot', cobalt: '2 minecraft:blue_dye, 1 minecraft:lapis_lazuli, 1 minecraft:iron_ingot' };
  const all = [...Object.entries(NEW).map(([id, s]) => ({ id, group: 'WEAPONS', n: 1, make: s.make, tier: s.tier, title: s.t[0], text: s.t[2] })), ...AMMO.map(([id, n, make, tier, title, text]) => ({ id, group: 'AMMO', n, make, tier, title, text })), ...Object.entries(ATT).map(([id, a]) => ({ id, group: 'PARTS', n: 1, make: a[5], tier: a[6], title: a[0], text: 'Attachment. ' + a[3] })), ...Object.keys(KIT).map(k => ({ id: 'paint_kit_' + k, group: 'PAINT', n: 2, make: PAINT[k], tier: 'plastics', title: 'Paint kit: ' + KIT[k][0], text: 'A finish for any weapon. Changes nothing but the look.' }))], nodes = [];
  // un meme calibre reste sur une meme ligne quand il y tient ; les armes d'abord
  for (const t of ORDER()) { const [sys, c, r, w, root] = PLACE[t]; all.filter(x => x.tier === t).forEach((x, i) => nodes.push(`        bonus("fa_${x.id}", "${x.id}", "${esc(x.title)}", "${esc(x.text)}", ${c + i % w}, ${r + Math.floor(i / w)}, EQUIPEMENT, SYS_${sys}, "${root}");`)); }
  const items = [...AMMO.map(a => a[0]), ...Object.keys(ATT), ...Object.keys(KIT).map(k => 'paint_kit_' + k)], half = Math.ceil(nodes.length / 2);
  mc.write(`${J}UraniumFirearms.java`, `package net.mcreator.uranium;

import static net.mcreator.uranium.UraniumArmory.add;
import static net.mcreator.uranium.UraniumTechTree.TechTree.*;

import net.mcreator.uranium.UraniumArmory.Group;

/** Genere par « node tools/atelier/armes.js » : ne pas modifier a la main. Objets, recettes d'etabli et noeuds des armes a feu des series 2 et 3. */
public final class UraniumFirearms {
    /** Munitions, accessoires et kits : objets simples, enregistres par item/GunContent. Les armes, elles, viennent de l'enumeration Gun. */
    public static final String[] ITEMS = {
${items.map(r => `"${r}"`).reduce((o, r, i) => o + (i % 8 ? ' ' : (i ? '\n' : '') + '            ') + r + ',', '')}
    };

    static void recipes() {
${all.map(x => `        add(Group.${x.group}, "${x.id}", ${x.n}, "${x.make}");`).join('\n')}
    }

    static void nodes() {
        nodes1();
        nodes2();
    }

    private static void nodes1() {
${nodes.slice(0, half).join('\n')}
    }

    private static void nodes2() {
${nodes.slice(half).join('\n')}
    }

    private UraniumFirearms() {}
}
`); console.log(`${Object.keys(ALL).length} armes (${Object.values(seen).reduce((a, b) => a + b)} faces), ${AMMO.length} munitions neuves, ${Object.keys(ATT).length + Object.keys(ONE.PARTS).length} accessoires, ${nodes.length} noeuds`); }

mc.save(); if (OUT) { const C = 6, W = 420, H = 210, o = new Img(C * W, Math.ceil(Object.keys(ALL).length / C) * H); board.filter(([k, m]) => m.w === W).forEach(([, m], i) => o.blit(m, (i % C) * W, Math.floor(i / C) * H)); o.save(OUT); sheet(board.filter(([, m]) => m.w === 64), OUT.replace('.png', '_icones.png'), { cols: 12, cell: 96 }); }
require('child_process').execFileSync(process.execPath, [__dirname + '/guns_data.js'], { stdio: 'inherit' });
