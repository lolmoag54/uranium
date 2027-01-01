// Controle de l'arbre technologique, sans lancer le jeu. Ne modifie rien. Code de sortie 1 s'il trouve une erreur.
// node tools/atelier/audit_arbre.js
// 1. noeuds : doublons, parents absents, deux noeuds au meme endroit, objets inconnus.  2. recettes : non indexees, ingredients inconnus, objets fabricables sans noeud.
// 3. partie simulee depuis zero : tout ce qu'un joueur en survie peut obtenir, dans l'ordre que l'arbre impose.
const fs = require('fs'), path = require('path'), mc = require('./mc.js'), { J, D } = mc, bad = [], warn = [];
const S = (mc.read(`${J}UraniumTechTree.java`) + mc.read(`${J}UraniumArsenalTree.java`) + mc.read(`${J}UraniumFirearms.java`)).replace(/\r\n/g, '\n'), full = (i, ns = 'uranium') => i.includes(':') ? i : `${ns}:${i}`, files = d => fs.readdirSync(mc.abs(d)).filter(f => f.endsWith('.json')).map(f => f.slice(0, -5)), J2 = f => JSON.parse(mc.read(f));

// ------------------------------------------------------------------ noeuds
const OFF = Object.fromEntries([...S.matchAll(/if \(s == (SYS_\w+)\) return (\d+);/g)].map(m => [m[1], +m[2]])), N = {}, at = {};
const ORDER = S.match(/SYSTEMS = List\.of\(([^)]*)\)/)[1].split(',').map(s => s.trim()), str = '"((?:[^"\\\\]|\\\\.)*)"';
for (const m of S.matchAll(new RegExp(`^ +(add|bonus|kill|bonusKill|auto)\\(${str}, ${str}, ${str}, ${str}, (\\d+), (\\d+), (\\w+), (SYS_\\w+)((?:, "[^"]*")*)\\);`, 'gm'))) {
  const [, kind, id, item, title, desc, col, row, cat, sys, rest] = m, q = [...rest.matchAll(/"([^"]*)"/g)].map(x => x[1]), kill = /ill$/.test(kind) ? q.shift() : null;
  if (N[id]) bad.push('noeud en double : ' + id); N[id] = { id, item: full(item), title, desc, cat, sys, kill, bonus: /^bonus/.test(kind), auto: kind === 'auto', parents: q };
  const k = `${+col + (OFF[sys] || 0)},${row}`; if (at[k]) bad.push(`meme place (${k}) : ${at[k]} et ${id}`); at[k] = id;
}
const ITEMS = new Set([...mc.read(`${J}init/UraniumModItems.java`).matchAll(/= (?:register|block|doubleBlock)\((?:"(\w+)"|UraniumModBlocks\.(\w+))/g)].map(m => 'uranium:' + (m[1] || m[2]).toLowerCase())), ARS = mc.read(`${J}UraniumArsenal.java`), kinds = [...ARS.matchAll(/^ +[tg]\("(\w+)"/gm)].map(m => m[1]); for (const m of ARS.matchAll(/^ +m\("(\w+)"/gm)) for (const k of kinds) ITEMS.add(`uranium:${m[1]}_${k}`);
const FIRE = mc.read(`${J}UraniumFirearms.java`); for (const m of FIRE.slice(FIRE.indexOf('ITEMS = {'), FIRE.indexOf('};')).matchAll(/"(\w+)"/g)) ITEMS.add('uranium:' + m[1]); for (const m of mc.read(`${J}item/Gun.java`).matchAll(/\b[A-Z0-9_]+\("(\w+)"\)[,;]/g)) ITEMS.add('uranium:' + m[1]);
{ for (const f of ['UraniumWind', 'UraniumGate', 'UraniumShrines']) for (const m of mc.read(`${J}${f}.java`).matchAll(/(?:BASE|MAST|ROTOR|CORE|FRAME|ALTAR|HALF) = "(\w+)"/g)) ITEMS.add('uranium:' + m[1]); const w = mc.read(`${J}UraniumWires.java`); for (const m of w.matchAll(/(?:block|thing)\(h, "(\w+)"|[A-Z]\("(\w+)", "[^"]+", \d/g)) ITEMS.add('uranium:' + (m[1] || m[2])); }
{ const g = mc.read(`${J}UraniumGiants.java`); for (const m of g.match(/ORGANS = \{([^}]*)\}/)[1].matchAll(/"(\w+)"/g)) ITEMS.add('uranium:' + m[1]); ITEMS.add('uranium:seismograph'); for (const f of ['arctos', 'empusa']) for (const p of ['torso', 'head', 'left_arm', 'right_arm', 'legs']) ITEMS.add(`uranium:${f}_${p}`); }
{ const g = mc.read(`${J}UraniumGear.java`); for (const m of g.matchAll(/^ +([A-Z]+)\("\w+", \d, 0x/gm)) ITEMS.add(`uranium:${m[1].toLowerCase()}_backpack`); for (const m of g.matchAll(/HEADS\.put\("(\w+)"/g)) ITEMS.add(`uranium:${m[1]}_mining_hammer`); ITEMS.add('uranium:electric_drill').add('uranium:electric_magnet'); }
const known = i => i.startsWith('#') || !i.startsWith('uranium:') || ITEMS.has(i);
for (const n of Object.values(N)) { for (const p of n.parents) if (!N[p]) bad.push(`${n.id} : parent absent ${p}`); if (!known(n.item)) bad.push(`${n.id} : objet inconnu ${n.item}`); if (!n.desc.trim()) warn.push('sans description : ' + n.id); if (!n.auto && !n.parents.length && !n.sys.includes('THORIUM')) warn.push('sans parent : ' + n.id); }
const PROOF = Object.fromEntries([...S.match(/PROOF = Map\.of\(([^)]*)\)/)[1].matchAll(/"(\w+)", "(\w+)"/g)].map(m => [m[1], full(m[2])])), byItem = {}; for (const n of Object.values(N)) if (!n.auto) byItem[n.item] = byItem[n.item] || n;
for (const m of S.matchAll(/^ +group\("(\w+)"((?:, "\w+")+)\);/gm)) { const n = N[m[1]]; if (!n) { bad.push('case groupee sans noeud : ' + m[1]); continue; } n.group = [...m[2].matchAll(/"(\w+)"/g)].map(x => full(x[1])); for (const i of n.group) { if (!known(i)) bad.push(`${n.id} : objet inconnu ${i}`); byItem[i] = byItem[i] || n; } }

// ------------------------------------------------------------------ recettes : fichiers, faconneuse, etabli d'armurier, procedes ecrits dans l'arbre. [sortie, [entrees], poste]
const R = [], block = S.slice(S.indexOf('RECIPE_FILES = {'), S.indexOf('\n        };', S.indexOf('RECIPE_FILES = {'))), indexed = new Set([...block.matchAll(/"(\w+)"/g)].map(m => m[1])), listed = files(`${D}recipe`);
const ing = v => typeof v === 'string' ? [v.includes(':') ? v : 'minecraft:' + v] : Array.isArray(v) ? v.flatMap(ing).slice(0, 1) : v ? ing(v.item || (v.tag ? '#' + v.tag : '')) : [];
const shaperSrc = mc.read(`${J}ShaperLogic.java`), LEG = Object.fromEntries([...shaperSrc.matchAll(/Map\.entry\('(.)', "([^"]+)"\)/g)].map(m => [m[1], m[2]])), shaperOut = new Set();
for (const m of shaperSrc.matchAll(/add\(\w+,\s*"([^"]+)",\s*(\d+),([\s\S]*?)\);/g)) { const rows = [...m[3].matchAll(/"([^"]{5})"/g)].map(x => x[1]); if (rows.length !== 5) continue; const o = full(m[1]); shaperOut.add(o); R.push([o, [...new Set(rows.join('').replace(/\./g, ''))].map(c => LEG[c] || '?' + c), 'uranium:shaper']); }
const MANUAL = new Set();
for (const f of listed) { const r = J2(`${D}recipe/${f}.json`), res = r.result && full(typeof r.result === 'string' ? r.result : r.result.id, 'minecraft'); if (!res) continue; const inp = r.pattern ? [...new Set(r.pattern.join('').replace(/ /g, ''))].flatMap(c => ing(r.key[c])) : r.ingredients ? r.ingredients.flatMap(ing) : ['ingredient', 'template', 'base', 'addition'].flatMap(k => ing(r[k]));
  if (shaperOut.has(res)) continue; // la grille de craft est fermee pour ces objets
  for (const i of [res, ...inp]) if (!known(i)) bad.push(`recette ${f} : objet inconnu ${i}`); if (JSON.stringify(r).includes('minecraft:air') || JSON.stringify(r).includes('deleted_mod_element')) bad.push(`recette cassee : ${f}`);
  R.push([res, inp, /smelt|smok|blast/.test(r.type) ? 'minecraft:furnace' : 'craft']); if (!indexed.has(f)) MANUAL.add(res + ' ' + f); }
for (const f of indexed) if (!listed.includes(f)) bad.push('recette indexee mais absente : ' + f);
for (const m of (mc.read(`${J}UraniumArmory.java`) + FIRE).matchAll(/add\(Group\.\w+, "(\w+)", \d+, "([^"]+)"\)/g)) R.push([full(m[1]), m[2].split(', ').map(s => full(s.slice(s.indexOf(' ') + 1))), 'uranium:gunsmith_bench']);
{ const C = mc.read(`${J}UraniumCasting.java`), ingot = Object.fromEntries([...ARS.matchAll(/^ +m\("(\w+)", "[^"]+", "(\w+)"/gm)].map(m => [m[1], full(m[2])])); // coulee : armes, outils et armures
  for (const m of Object.keys(ingot)) for (const k of kinds) R.push([`uranium:${m}_${k}`, [ingot[m]], 'uranium:weapon_foundry']);
  for (const m of C.match(/TOOL_METALS = List\.of\(([^)]*)\)/)[1].match(/\w+/g)) for (const t of C.matchAll(/TOOLS\.put\("(\w+)"/g)) R.push([`uranium:${m}_${t[1]}`, [ingot[m]], 'uranium:weapon_foundry']);
  for (const m of Object.keys(ingot)) R.push([`uranium:${m}_mining_hammer`, [ingot[m]], 'uranium:weapon_foundry']);
  for (const m of ['thorium', 'uranium', 'radium', 'polonium', 'plutonium']) for (const p of ['helmet', 'chestplate', 'leggings', 'boots']) R.push([`uranium:${m === 'uranium' ? 'enriched_uranium_armor_armor' : m + '_armor'}_${p}`, [ingot[m], 'uranium:casting_liner'], 'uranium:casting_booth']); }
const flat = S.replace(/\n\s*/g, ' '), ings = s => [...s.matchAll(/ing\("([^"]+)"/g)].map(x => full(x[1]));
for (const m of flat.matchAll(new RegExp(`process\\("(\\w+)", "(\\w+)", \\d+, ${str}((?:, ing\\("[^"]+", \\d+\\))+)\\);`, 'g'))) R.push([N[m[1]].item, ings(m[4]), N[m[2]] ? N[m[2]].item : '?' + m[2]]);
const manual = []; for (const m of flat.matchAll(/addManual\("(\w+)", new Recipe\("([^"]+)", "([^"]+)", List\.of\(((?:ing\("[^"]+", \d+\)(?:, )?)+)\)/g)) { manual.push(m[1]); if (/Mining|Digging|Exploration/.test(m[2])) continue; R.push([N[m[1]].item, ings(m[4]), full(m[3])]); }
for (const x of MANUAL) if (!/ old_\w+$/.test(x) && !Object.values(N).some(n => manual.includes(n.id) && n.item === x.split(' ')[0])) bad.push('recette livree mais pas dans l\'arbre : ' + x);
// alambic : lu dans les classes que MCreator ecrit (le dernier objet nomme est le resultat) ; et la fiole, qu'on remplit d'un clic dans l'eau
for (const f of fs.readdirSync(mc.abs(J + 'recipe/brewing'))) { const q = [...mc.read(J + 'recipe/brewing/' + f).matchAll(/UraniumModItems\.(\w+)\.get/g)].map(m => 'uranium:' + m[1].toLowerCase()), o = q.pop(); if (o) R.push([o, [...new Set(q)], 'minecraft:brewing_stand']); }
R.push(['uranium:watervial', ['uranium:emptyvial'], 'minecraft:water_bucket']);
const noNode = [...new Set(R.map(r => r[0]).filter(o => o.startsWith('uranium:') && !byItem[o]))]; if (noNode.length) warn.push(`${noNode.length} objets fabricables sans noeud : ${noNode.map(x => x.slice(8)).join(' ')}`);

// ------------------------------------------------------------------ partie simulee
const drops = o => { const l = []; (function w(x) { if (Array.isArray(x)) x.forEach(w); else if (x && typeof x === 'object') { if (typeof x.name === 'string' && /item$/.test(x.type || '')) l.push(full(x.name, 'minecraft')); Object.values(x).forEach(w); } })(o); return l; };
const loot = (d, n) => { const f = `${D}loot_table/${d}/${n}.json`; return fs.existsSync(mc.abs(f)) ? drops(J2(f)) : []; };
const have = new Set(Object.values(N).filter(n => n.auto).map(n => n.id)), got = new Set(), src = {}, sysOf = n => ORDER.indexOf(n.sys), done = s => Object.values(N).every(n => n.sys !== s || n.bonus || have.has(n.id)), can = n => !n || n.auto || have.has(n.id) || (ORDER.slice(0, sysOf(n)).every(done) && n.parents.every(p => have.has(p)));
const has = i => !i.startsWith('uranium:') || got.has(i), take = (i, from) => { if (!i.startsWith('uranium:') || got.has(i)) return false; got.add(i); src[i] = from; return true; };
const waste = () => have.has('portal'), MARINE = ['glowfin', 'moon_drifter', 'brine_crawler', 'trench_maw'], bosses = Object.values(N).filter(n => n.kill).map(n => n.kill), mobs = files(`${D}loot_table/entities`);
// Un minerai reserve au Wasteland ne compte qu'une fois la porte ouverte ; ceux d'ardoise, seulement si son sous-sol en a.
const near = b => { const f = `${D}neoforge/biome_modifier/${b}_biome_modifier.json`; return fs.existsSync(mc.abs(f)) && !Array.isArray(JSON.parse(mc.read(f)).biomes) || waste() && (!/deepslate/.test(b) || mc.read(`${D}dimension/radioactivewasteland.json`).includes('minecraft:deepslate')); };
const placed = files(`${D}worldgen/placed_feature`).flatMap(f => fs.existsSync(mc.abs(`${D}worldgen/configured_feature/${f}.json`)) ? [...mc.read(`${D}worldgen/configured_feature/${f}.json`).matchAll(/"uranium:(\w+)"/g)].map(m => m[1]) : []);
const land = mc.read('tools/atelier/tabs.js').match(/\['Wastelandcreativetab'[^`]*`([^`]*)`/)[1].trim().split(/\s+/).map(x => x.toLowerCase()).filter(x => x !== 'radioactivewasteland');
const mobDrops = Object.fromEntries([...S.replace(/\n\s*/g, ' ').matchAll(/mob\("(\w+)", (.*?)\)\);/g)].map(m => [m[1], [...m[2].matchAll(/drop\("([^"]+)"/g)].map(x => full(x[1]))]));
let turn = 0; for (let more = true; more; turn++) {
  more = false; const add = (i, f) => { if (take(i, f)) more = true; };
  for (const b of placed) if (near(b)) for (const i of loot('blocks', b)) add(i, 'minerai ' + b);
  for (const m of mobs) if (!bosses.includes(m) && (MARINE.includes(m) || waste())) for (const i of loot('entities', m)) add(i, 'creature ' + m);
  if (waste()) { for (const b of [...land, 'rawuranium']) add('uranium:' + b, 'Wasteland'); for (const f of files(`${D}loot_table/chests`)) for (const i of loot('chests', f)) add(i, 'coffre ' + f); }
  if (got.has('uranium:rawuranium') || got.has('uranium:rawuranium_deepslate')) add('uranium:penchblende', 'dans le minerai d\'uranium');
  if (waste() && N.critical_assembly && can(N.critical_assembly) && !have.has('critical_assembly')) { have.add('critical_assembly'); more = true; }
  for (const [o, inp, at] of R) if (!got.has(o) && (can(byItem[o]) || at.startsWith('minecraft:')) && inp.every(has) && (at === 'craft' || !at.startsWith('uranium:') || got.has(at) && can(byItem[at]))) add(o, at + ' < ' + inp.join(' + '));
  for (const n of Object.values(N)) if (!have.has(n.id) && can(n) && (n.kill ? true : has(PROOF[n.id] || n.item))) { have.add(n.id); more = true; if (n.kill) for (const i of mobDrops[n.kill] || []) add(i, 'boss ' + n.kill); }
}
const lost = Object.values(N).filter(n => !have.has(n.id));
const why = i => { const l = R.filter(r => r[0] === i); return l.length ? l.map(([, inp, at]) => `${at.replace('uranium:', '')} : manque ${[...inp.filter(x => !has(x)), ...(at.startsWith('uranium:') && !got.has(at) ? [at] : [])].join(', ') || '(verrou de l\'arbre)'}`).join(' | ') : 'aucune source'; };
if (process.env.MANQUE) for (const i of ITEMS) if (!got.has(i) && !/spawn_egg|cable_|coolantpipe.|storage_cable_/.test(i)) console.log('  sans source :', i.slice(8), '—', why(i));
for (const n of lost.filter(n => n.parents.every(p => have.has(p)))) { const open = ORDER.slice(0, sysOf(n)).every(done); if (open) bad.push(`inaccessible en survie : ${n.id} (${n.item}) — ${why(n.item)}`); }
console.log(`${Object.keys(N).length} noeuds, ${R.length} recettes du mod ; partie simulee : ${have.size} noeuds decouverts, ${lost.length} jamais (${turn} tours)`);
console.log('ordre des portes :', Object.values(N).filter(n => n.kill && !n.bonus).map(n => `${n.sys.slice(4)}>${n.kill}`).join('  '));

if (/SYS_BASE|UraniumBaseTree|vb_\w+"|"minecraft:[^"]*", "[^"]*", "[^"]*", \d+, \d+, \w+, SYS_/.test(S)) bad.push('recettes du jeu de base revenues dans l\'arbre');
// ------------------------------------------------------------------ plans de montage : chaque structure a le sien, sur un noeud qui existe
const PLANS = mc.read(`${J}UraniumBlueprints.java`), planned = new Set([...PLANS.matchAll(/(?:large\(k, |new Plan\()"(\w+)"/g)].map(m => m[1]));
const big = [...mc.read(`${J}UraniumMultiblocks.java`).match(/enum Kind \{([\s\S]*?);/)[1].matchAll(/[A-Z]+\("(\w+)"/g)].map(m => m[1]).concat('turbine_controller', 'energy_core', 'horizon_frame', 'wireless_access_point');
for (const b of big) { const n = byItem['uranium:' + b]; if (!n) bad.push('structure sans noeud : ' + b); else if (!planned.has(n.id)) bad.push(`structure sans plan « How to build » : ${b} (noeud ${n.id})`); }
for (const p of planned) if (!N[p]) bad.push('plan sur un noeud absent : ' + p);
console.log(`${big.length} structures, ${planned.size} avec un plan de montage`);
for (const w of warn) console.log('- ' + w); for (const b of bad) console.log('ERREUR ' + b); console.log(bad.length ? `${bad.length} erreur(s)` : 'arbre correct'); process.exit(bad.length ? 1 : 0);
