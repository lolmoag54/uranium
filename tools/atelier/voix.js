// Les voix des boss, deuxieme etape : prend les phrases jouees par voix_jouer.py (<voix_ia>/choix2/<n>.wav = version grave, sinon valide/ = ecoutees et choisies, sinon choix/),
// ajoute des effets LEGERS (ne jamais changer la hauteur : ca fait robot), ecrit assets/uranium_voices et la table TALK (durees) de UraniumBosses.
// node tools/atelier/voix.js B:/voix_ia <ffmpeg.exe> [numeros, ex. 6,24]
const fs = require('fs'), path = require('path'), { execFileSync } = require('child_process');
const D = process.argv[2], FF = process.argv[3], ONLY = process.argv[4] && process.argv[4].split(',').map(Number);
const ROOT = path.dirname(path.dirname(__dirname)), JAVA = ROOT + '/src/main/java/net/mcreator/uranium/UraniumBosses.java', OUT = ROOT + '/src/main/resources/assets/uranium_voices', TMP = D + '/tmp';
fs.mkdirSync(TMP, { recursive: true }); fs.mkdirSync(OUT + '/sounds', { recursive: true });
const java = fs.readFileSync(JAVA, 'utf8'), LINES = [...java.match(/SPEECHES = \{([\s\S]*?)\n\s*\};/)[1].matchAll(/^\s*"(.*)",?\s*$/gm)].map(m => m[1]);
const r = (n, w) => Array(n).fill(w), WHO = [...r(5, 6), 0, 1, 2, 3, 4, 5, 0, 1, 2, 3, 4, 5, ...r(5, 6), 0, 0, 1, 1, 2, 2, 3, 3, 4, 4, 4, 5, 5, 5, ...r(16, 6), 1, 3, 5, ...r(6, 6), ...r(12, 7), 6, 6];
if (LINES.length !== WHO.length) throw new Error(LINES.length + ' repliques, ' + WHO.length + ' attendues');

// ------------------------------------------------------------------ les effets : fx, puis une salle [duree s, coupure Hz, dosage]
const CAST = [
  { fx: 'equalizer=f=700:t=q:w=1.2:g=2,bass=g=2:f=130', ir: [0.35, 2600, 0.16] }, // Vaelkor : un casque
  { fx: 'bass=g=4:f=110', ir: [1.8, 3800, 0.16] }, // Donar : une grande salle
  { fx: 'anull', ir: [0.5, 4000, 0.09] }, // Orlogar : un atelier
  { fx: 'anull', ir: [0.7, 6500, 0.08] }, // Vesper : un petit salon
  { fx: 'bass=g=4:f=90', ir: [1.4, 2600, 0.16] }, // Rufus : une fosse
  { fx: 'anull', ir: [3.0, 5500, 0.2] }, // Uriel : une cathedrale
  { fx: 'asplit[a][b];[b]asetrate=34400,aresample=44100,atempo=1.282,lowpass=f=850,volume=0.42[c];[a][c]amix=2:duration=longest:normalize=0,bass=g=5:f=85,asplit[u][v];[v]aecho=1:1:330|660|990|1320:0.62|0.44|0.3|0.2,lowpass=f=2600,volume=0.3[z];[u][z]amix=2:duration=longest:normalize=0', ir: [5.5, 3600, 0.34], tail: 1.4 }, // Ylem : un double d'outre-tombe dessous, un echo monstrueux, une salle immense
  { fx: 'bass=g=4:f=100,equalizer=f=420:t=q:w=1.4:g=2.5,equalizer=f=3200:t=q:w=1:g=2', ir: [0.9, 2400, 0.2], tail: 0.5 } // Bakel : l'interieur d'un moule d'acier ; sa voix vient de voix_ia/bakel.py (2026-12-28 : plus de hauteur trafiquee ; voix_bakel.py n'est plus utilise)
];

// ------------------------------------------------------------------ wav
function read(f) { const b = fs.readFileSync(f); let o = 12; while (b.toString('ascii', o, o + 4) !== 'data') o += 8 + b.readUInt32LE(o + 4); const ch = b.readUInt16LE(22), n = Math.min(b.readUInt32LE(o + 4), b.length - o - 8) >> 1, s = new Float32Array(n); for (let i = 0; i < n; i++) s[i] = b.readInt16LE(o + 8 + i * 2) / 32768; return { s, sr: b.readUInt32LE(24), ch }; }
function write(f, s, sr, ch) { const b = Buffer.alloc(44 + s.length * 2); b.write('RIFF'); b.writeUInt32LE(36 + s.length * 2, 4); b.write('WAVEfmt ', 8); b.writeUInt32LE(16, 16); b.writeUInt16LE(1, 20); b.writeUInt16LE(ch, 22); b.writeUInt32LE(sr, 24); b.writeUInt32LE(sr * ch * 2, 28); b.writeUInt16LE(ch * 2, 32); b.writeUInt16LE(16, 34); b.write('data', 36); b.writeUInt32LE(s.length * 2, 40); s.forEach((v, i) => b.writeInt16LE(Math.max(-32767, Math.min(32767, Math.round(v * 32767))), 44 + i * 2)); fs.writeFileSync(f, b); }
/** Reverberation : du bruit qui s'eteint, plus sourd avec le temps ; energie totale ramenee a 1. */
function impulse(i, [sec, cut]) { let seed = 7 + i; const rnd = () => (seed = seed * 16807 % 2147483647) / 1073741823.5 - 1, n = Math.round(sec * 44100), s = new Float32Array(n * 2), y = [0, 0]; let e = 0; for (let k = 0; k < n; k++) for (let c = 0; c < 2; c++) { const a = 1 - Math.exp(-2 * Math.PI * cut * (1 - 0.6 * k / n) / 44100); y[c] += a * (rnd() - y[c]); e += (s[k * 2 + c] = k < 500 ? 0 : y[c] * Math.exp(-6.2 * k / n)) ** 2 / 2; } const g = 1 / Math.sqrt(e); write(`${TMP}/ir${i}.wav`, s.map(v => v * g), 44100, 2); }
/** Debut et fin de la parole (s), niveau moyen des passages parles. */
function level(f) { const { s, sr, ch } = read(f), w = Math.round(sr * 0.03) * ch, e = []; for (let i = 0; i + w <= s.length; i += w) { let a = 0; for (let k = 0; k < w; k++) a += s[i + k] ** 2; e.push(a / w); } const top = Math.max(...e), on = e.map((x, i) => x > top * 0.002 ? i : -1).filter(i => i >= 0), loud = e.filter(x => x > top * 0.03); return { from: on[0] * 0.03, to: (on.at(-1) + 1) * 0.03, rms: Math.sqrt(loud.reduce((a, b) => a + b, 0) / loud.length) }; }

CAST.forEach((c, i) => impulse(i, c.ir));
const talk = java.match(/TALK = \{([^}]*)\}/)[1].split(',').map(Number);
LINES.forEach((text, i) => {
  if (ONLY && !ONLY.includes(i)) return;
  const w = WHO[i], c = CAST[w], src = [`${D}/choix2/${i}.wav`, `${D}/valide/${i}.wav`, `${D}/choix/${i}.wav`].find(f => fs.existsSync(f)), raw = `${TMP}/sec${i}.wav`, wet = `${TMP}/fx${i}.wav`;
  if (!src) throw new Error('pas de prise pour ' + i + ' : ' + text);
  execFileSync(FF, ['-y', '-v', 'error', '-i', src, '-ar', '44100', '-ac', '1', '-c:a', 'pcm_s16le', raw]);
  const dry = level(raw), tail = c.ir[0] * 0.6 + (c.tail || 0.1), from = Math.max(0, dry.from - 0.04), len = dry.to - from + tail;
  execFileSync(FF, ['-y', '-v', 'error', '-ss', String(from), '-i', raw, '-i', `${TMP}/ir${w}.wav`, '-filter_complex', `[0:a]aformat=channel_layouts=stereo,apad=pad_dur=${tail.toFixed(2)},${c.fx},asplit[d][x];[x][1:a]afir=dry=1:wet=1,volume=${c.ir[2]}[w];[d][w]amix=2:duration=longest:normalize=0[o]`, '-map', '[o]', wet]);
  const g = 0.17 / level(wet).rms;
  execFileSync(FF, ['-y', '-v', 'error', '-i', wet, '-t', len.toFixed(2), '-af', `volume=${g.toFixed(3)},alimiter=limit=0.89:level=0,afade=t=out:st=${Math.max(0, len - (c.tail || 0.3)).toFixed(2)}:d=${c.tail || 0.3}`, '-map_metadata', '-1', '-c:a', 'vorbis', '-strict', '-2', '-q:a', '6', `${OUT}/sounds/line_${i}.ogg`]);
  talk[i] = Math.round((dry.to - from) * 20) + 10;
  console.log(String(i).padStart(2), w, String(talk[i]).padStart(4), path.basename(path.dirname(src)), text);
});
fs.writeFileSync(OUT + '/sounds.json', JSON.stringify(Object.fromEntries(LINES.map((_, i) => ['line_' + i, { sounds: ['uranium_voices:line_' + i] }])), null, 1));
fs.writeFileSync(JAVA, java.replace(/TALK = \{[^}]*\}/, 'TALK = {' + talk.join(', ') + '}'));
console.log((fs.readdirSync(OUT + '/sounds').reduce((a, f) => a + fs.statSync(OUT + '/sounds/' + f).size, 0) / 1e6).toFixed(2), 'Mo');
