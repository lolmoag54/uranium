// Audit des textures : taille, poids, transparence, usage, noms provisoires, doublons. node tools/atelier/audit_textures.js [json]
const fs = require('fs'), path = require('path'), crypto = require('crypto'), { Img } = require('./art.js');
const ROOT = path.resolve(__dirname, '../..').replace(/\\/g, '/'), T = ROOT + '/src/main/resources/assets/uranium/textures/', walk = d => fs.readdirSync(d, { withFileTypes: true }).flatMap(e => e.isDirectory() ? walk(d + '/' + e.name) : [d + '/' + e.name]);
// tout ce qui peut citer une texture : modeles, etats, elements, code
const text = [...walk(ROOT + '/src/main/resources/assets/uranium').filter(f => /\.(json|mcmeta)$/.test(f) && !/gun_meshes|\/lang\//.test(f)), ...walk(ROOT + '/src/main/java'), ...walk(ROOT + '/elements'), ...walk(ROOT + '/models').filter(f => /\.(json|textures)$/.test(f))].map(f => fs.readFileSync(f, 'utf8')).join('\n');
const words = new Set(text.match(/[A-Za-z0-9_]+/g)), rows = [], hash = {};
for (const f of walk(T.slice(0, -1)).filter(f => f.endsWith('.png'))) {
  const rel = f.slice(T.length), dir = rel.split('/')[0], name = path.basename(f, '.png'), im = Img.load(f), anim = fs.existsSync(f + '.mcmeta'); let clear = 0, semi = 0; const cols = new Set();
  for (let i = 0; i < im.d.length; i += 4) { const a = im.d[i + 3]; if (!a) clear++; else { if (a < 255) semi++; if (cols.size < 5000) cols.add(im.d[i] << 16 | im.d[i + 1] << 8 | im.d[i + 2]); } }
  const h = crypto.createHash('md5').update(im.d).digest('hex'); (hash[h] ??= []).push(rel);
  // pixels plus gros que le pixel : l'image a ete agrandie, elle peut etre reduite sans rien perdre
  let up = 1; for (const k of [8, 4, 2]) { if (im.w % k || im.h % k || im.w / k < 16) continue; let same = true; for (let y = 0; y < im.h && same; y += k) for (let x = 0; x < im.w && same; x += k) { const p = (y * im.w + x) * 4; for (let v = 0; v < k && same; v++) for (let u = 0; u < k; u++) { const q = ((y + v) * im.w + x + u) * 4; if (im.d[p] !== im.d[q] || im.d[p + 1] !== im.d[q + 1] || im.d[p + 2] !== im.d[q + 2] || im.d[p + 3] !== im.d[q + 3]) { same = false; break; } } } if (same) { up = k; break; } }
  rows.push({ rel, dir, name, w: im.w, h: im.h, ko: Math.round(fs.statSync(f).size / 1024), colors: cols.size, clear: clear / (im.w * im.h), semi: semi / (im.w * im.h), anim, up, used: words.has(name) || rel.startsWith('models/') });
}
if (process.argv[2]) fs.writeFileSync(process.argv[2], JSON.stringify(rows));
const by = {}; for (const r of rows) (by[r.dir] ??= []).push(r);
for (const [d, l] of Object.entries(by)) { const s = {}; for (const r of l) { const k = r.w + 'x' + (r.anim ? 'anim' : r.h); s[k] = (s[k] || 0) + 1; } console.log(`\n${d} : ${l.length} textures, ${Math.round(l.reduce((n, r) => n + r.ko, 0) / 1024)} Mo ; ${Object.entries(s).sort((a, b) => b[1] - a[1]).slice(0, 14).map(([k, v]) => k + ' x' + v).join(', ')}`); }
const list = (t, l) => console.log(`\n${t} (${l.length}) : ` + l.map(r => `${r.rel.replace('.png', '')}[${r.w}x${r.h} ${r.ko}k]`).join(' '));
list('LOURDES >= 1024', rows.filter(r => r.w >= 1024 && r.dir !== 'screens')); list('AGRANDIES SANS DETAIL', rows.filter(r => r.up > 1).map(r => ({ ...r, ko: r.up + 'x,' + r.ko })));
list('JAMAIS CITEES', rows.filter(r => !r.used)); list('NOMS PROVISOIRES', rows.filter(r => /faire|test|texure|^[0-9a-f]{12,}|copy|copie|untitled|dildo/i.test(r.name)));
list('BLOCS AVEC TROUS', rows.filter(r => r.dir === 'block' && (r.clear > 0 || r.semi > 0)));
console.log('\nDOUBLONS : ' + Object.values(hash).filter(l => l.length > 1).map(l => l.join(' = ')).join(' ; '));
