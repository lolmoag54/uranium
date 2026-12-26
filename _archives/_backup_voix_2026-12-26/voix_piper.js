// Les voix des boss. Lit les repliques dans UraniumBosses.Client.SPEECHES, les fait dire par Piper (voix neuronales, hors ligne), ajoute les effets avec ffmpeg,
// ecrit assets/uranium_voices et la table TALK (durees). node tools/atelier/voix.js <dossier de Piper> <ffmpeg.exe> [numeros, ex. 6,24]
// Le dossier contient piper/piper/piper.exe (github rhasspy/piper 2023.11.14-2) et modeles/*.onnx + .onnx.json (huggingface rhasspy/piper-voices).
// Credits : vctk = CSTR VCTK Corpus, CC BY 4.0 (Vaelkor, Rufus, Uriel, Ylem) ; talesyntese = NST, CC0 (Donar) ; norman et cori = LibriVox, domaine public (Orlogar, Vesper).
const fs = require('fs'), path = require('path'), { spawn, execFileSync } = require('child_process');
const D = process.argv[2], FF = process.argv[3], ONLY = process.argv[4] && process.argv[4].split(',').map(Number);
const ROOT = path.dirname(path.dirname(__dirname)), JAVA = ROOT + '/src/main/java/net/mcreator/uranium/UraniumBosses.java', OUT = ROOT + '/src/main/resources/assets/uranium_voices', TMP = D + '/tmp';
fs.mkdirSync(TMP, { recursive: true }); fs.mkdirSync(OUT + '/sounds', { recursive: true });
const java = fs.readFileSync(JAVA, 'utf8'), LINES = [...java.match(/SPEECHES = \{([\s\S]*?)\n\s*\};/)[1].matchAll(/^\s*"(.*)",?\s*$/gm)].map(m => m[1]);
const r = (n, w) => Array(n).fill(w), WHO = [...r(5, 6), 0, 1, 2, 3, 4, 5, 0, 1, 2, 3, 4, 5, ...r(5, 6), 0, 0, 1, 1, 2, 2, 3, 3, 4, 4, 4, 5, 5, 5, ...r(16, 6)];
if (LINES.length !== WHO.length) throw new Error(LINES.length + ' repliques, ' + WHO.length + ' attendues');

// ------------------------------------------------------------------ Piper
const conf = n => JSON.parse(fs.readFileSync(`${D}/modeles/${n}.onnx.json`));
const piper = (args, text) => new Promise((ok, ko) => { const p = spawn(D + '/piper/piper/piper.exe', args, { stdio: ['pipe', 'ignore', 'pipe'] }); let e = ''; p.stderr.setEncoding('utf8'); p.stderr.on('data', x => e += x); p.on('close', c => c ? ko(new Error('piper ' + c + ' ' + e.slice(-300))) : ok(e)); p.stdin.end(text + '\n'); });
// noms propres : ecrits comme ils se prononcent
const NAMES = { Vaelkor: 'Vailcore', Donar: 'Dohnar' }, spell = s => s.replace(/Vaelkor|Donar/g, m => NAMES[m]);
const RP = TMP + '/rp.json'; { const c = conf('en_US-norman-medium'); c.espeak.voice = 'en-gb-x-rp'; fs.writeFileSync(RP, JSON.stringify(c)); }
async function phonemes(text, i) { const e = await piper(['-m', D + '/modeles/en_US-norman-medium.onnx', '-c', RP, '-f', `${TMP}/ph${i}.wav`, '--debug'], text); return [...e.matchAll(/phoneme\(s\) to ids: (.*)/g)].map(m => m[1].trim()).join(' '); }
// ces modeles veulent chaque diphtongue en un seul symbole, que piper.exe ne sait pas lire : on lui en donne un d'une lettre
const DUO = { 'aɪ': '\uE000', 'aʊ': '\uE001', 'ɔɪ': '\uE002', 'eɪ': '\uE003', 'oʊ': '\uE004' }, fuse = s => { for (const k in DUO) s = s.split(k).join(DUO[k]); return s; };
function textConf(n) { const c = conf(n), m = {}; for (const [k, v] of Object.entries(c.phoneme_id_map)) if ([...k].length === 1) m[k] = v; else if (DUO[k]) m[DUO[k]] = v; c.phoneme_id_map = m; c.phoneme_type = 'text'; const f = `${TMP}/${n}.json`; if (!fs.existsSync(f)) fs.writeFileSync(f, JSON.stringify(c)); return f; }
/** L'accent de Donar : une voix norvegienne lit de l'anglais avec les seuls sons du norvegien. */
const nordic = s => { for (const [a, b] of [['əʊ', 'oː'], ['oʊ', 'oː'], ['aɪ', 'ɑɪ'], ['ð', 'd'], ['θ', 't'], ['w', 'v'], ['ɹ', 'r'], ['z', 's'], ['ʒ', 'ʃ'], ['dʃ', 'j'], ['tʃ', 'ʃ'], ['ɜː', 'øː'], ['ʌ', 'ɔ'], ['ɐ', 'a'], ['ɒ', 'ɔ'], ['æ', 'a'], ['ɚ', 'ər']]) s = s.split(a).join(b); return s; };

// ------------------------------------------------------------------ les sept voix : modele, debit, puis effets (tone = hauteur)
const VCTK = 'en_GB-vctk-medium', tone = k => `asetrate=${Math.round(44100 * k)},aresample=44100,atempo=${(1 / k).toFixed(4)}`;
const room = (dry, wet) => `asplit[d][x];[x][1:a]afir=dry=1:wet=1[w];[d]volume=${dry}[d1];[w]volume=${wet}[w1];[d1][w1]amix=2:duration=longest:normalize=0`;
const CAST = [
  { m: VCTK, s: 'p237', len: 1.32, ir: [0.8, 3200], fx: `${tone(0.93)},bass=g=3:f=140,equalizer=f=900:t=q:w=1.4:g=3,acrusher=bits=10:mix=0.1:mode=log,asplit[a][b];[b]${tone(0.75)},lowpass=f=700,volume=0.22[c];[a][c]amix=2:normalize=0,${room(1, 0.13)}` }, // Vaelkor : grave, dans son heaume
  { m: 'no_NO-talesyntese-medium', nordic: true, len: 1.3, ir: [1.2, 5000], fx: `${tone(0.88)},bass=g=4:f=130,treble=g=2:f=3500,acompressor=threshold=0.1:ratio=3:makeup=2,${room(1, 0.13)}` }, // Donar : norvegien, large, il tonne
  { m: 'en_US-norman-medium', plain: true, len: 1.14, ir: [0.6, 3800], fx: `${tone(1.06)},vibrato=f=5.6:d=0.16,tremolo=f=6.3:d=0.24,highpass=f=170,equalizer=f=2200:t=q:w=1:g=3,${room(1, 0.12)}` }, // Orlogar : un vieil homme, la voix qui tremble
  { m: 'en_GB-cori-high', plain: true, len: 1.14, ir: [1.1, 6500], fx: `${tone(0.97)},treble=g=3:f=5200,acompressor=threshold=0.12:ratio=3:makeup=1.6,${room(1, 0.17)}` }, // Vesper : une femme, tout pres
  { m: VCTK, s: 'p254', len: 1.45, ir: [1.4, 3000], fx: `${tone(0.88)},asplit[a][b];[b]${tone(0.75)},adelay=18|18,lowpass=f=1200,volume=0.32[c];[a][c]amix=2:normalize=0,bass=g=4:f=110,treble=g=2:f=3000,${room(1, 0.14)}` }, // Rufus : deux moities qui parlent presque ensemble
  { m: VCTK, s: 'p246', len: 1.24, ir: [3.2, 5200], fx: `${tone(0.97)},asplit=3[a][b][e];[b]${tone(1.5)},adelay=14|14,volume=0.16[c];[e]${tone(0.75)},adelay=20|20,volume=0.22[f];[a][c][f]amix=3:normalize=0,${room(0.95, 0.34)}` }, // Uriel : un choeur dans une cathedrale
  { m: VCTK, s: 'p245', len: 1.42, ir: [3.6, 4200], fx: `${tone(0.92)},asplit[a][b];[b]${tone(0.7)},lowpass=f=1000,volume=0.3[c];[a][c]amix=2:normalize=0,bass=g=4:f=100,treble=g=2:f=3000,asplit[u][v];[v]aecho=0.9:0.9:340|680|1020:0.5|0.3|0.16,volume=0.2[z];[u][z]amix=2:duration=longest:normalize=0,${room(1, 0.17)}` } // Ylem : une voix de dieu, un double grave, un echo, et une salle sans murs
];

// ------------------------------------------------------------------ wav
function read(f) { const b = fs.readFileSync(f); let o = 12; while (b.toString('ascii', o, o + 4) !== 'data') o += 8 + b.readUInt32LE(o + 4); const ch = b.readUInt16LE(22), n = Math.min(b.readUInt32LE(o + 4), b.length - o - 8) >> 1, s = new Float32Array(n); for (let i = 0; i < n; i++) s[i] = b.readInt16LE(o + 8 + i * 2) / 32768; return { s, sr: b.readUInt32LE(24), ch }; }
function write(f, s, sr, ch) { const b = Buffer.alloc(44 + s.length * 2); b.write('RIFF'); b.writeUInt32LE(36 + s.length * 2, 4); b.write('WAVEfmt ', 8); b.writeUInt32LE(16, 16); b.writeUInt16LE(1, 20); b.writeUInt16LE(ch, 22); b.writeUInt32LE(sr, 24); b.writeUInt32LE(sr * ch * 2, 28); b.writeUInt16LE(ch * 2, 32); b.writeUInt16LE(16, 34); b.write('data', 36); b.writeUInt32LE(s.length * 2, 40); s.forEach((v, i) => b.writeInt16LE(Math.max(-32767, Math.min(32767, Math.round(v * 32767))), 44 + i * 2)); fs.writeFileSync(f, b); }
/** Reverberation : du bruit qui s'eteint, plus sourd avec le temps ; energie totale ramenee a 1. */
function impulse(i, [sec, cut]) { let seed = 7 + i; const rnd = () => (seed = seed * 16807 % 2147483647) / 1073741823.5 - 1, n = Math.round(sec * 44100), s = new Float32Array(n * 2), y = [0, 0]; let e = 0; for (let k = 0; k < n; k++) for (let c = 0; c < 2; c++) { const a = 1 - Math.exp(-2 * Math.PI * cut * (1 - 0.6 * k / n) / 44100); y[c] += a * (rnd() - y[c]); e += (s[k * 2 + c] = k < 500 ? 0 : y[c] * Math.exp(-6.2 * k / n)) ** 2 / 2; } const g = 1 / Math.sqrt(e); write(`${TMP}/ir${i}.wav`, s.map(v => v * g), 44100, 2); }
/** Debut et fin de la parole (s), niveau moyen des passages parles. */
function level(f) { const { s, sr, ch } = read(f), w = Math.round(sr * 0.03) * ch, e = []; for (let i = 0; i + w <= s.length; i += w) { let a = 0; for (let k = 0; k < w; k++) a += s[i + k] ** 2; e.push(a / w); } const top = Math.max(...e), on = e.map((x, i) => x > top * 0.003 ? i : -1).filter(i => i >= 0), loud = e.filter(x => x > top * 0.03); return { from: on[0] * 0.03, to: (on.at(-1) + 1) * 0.03, rms: Math.sqrt(loud.reduce((a, b) => a + b, 0) / loud.length) }; }

(async () => {
  CAST.forEach((c, i) => impulse(i, c.ir));
  const talk = java.match(/TALK = \{([^}]*)\}/)[1].split(',').map(Number), q = LINES.map((_, i) => i).filter(i => !ONLY || ONLY.includes(i)), ids = conf(VCTK).speaker_id_map;
  async function line(i) {
    const w = WHO[i], c = CAST[w], raw = `${TMP}/sec${i}.wav`, wet = `${TMP}/fx${i}.wav`, a = ['-m', `${D}/modeles/${c.m}.onnx`, '-f', raw, '-q', '--sentence_silence', w === 6 ? '0.45' : '0.3', '--length_scale', String(c.len)];
    if (c.s) a.push('-s', String(ids[c.s]));
    if (c.plain) await piper(a, spell(LINES[i])); else { const p = await phonemes(spell(LINES[i]), i); await piper([...a, '-c', textConf(c.m)], fuse(c.nordic ? nordic(p) : p)); }
    const dry = level(raw), tail = c.ir[0] * 0.6 + (w === 6 ? 0.8 : 0), from = Math.max(0, dry.from - 0.03);
    execFileSync(FF, ['-y', '-v', 'error', '-ss', String(from), '-i', raw, '-i', `${TMP}/ir${w}.wav`, '-filter_complex', `[0:a]aresample=44100,aformat=channel_layouts=stereo,apad=pad_dur=${tail.toFixed(2)},${c.fx}[o]`, '-map', '[o]', wet]);
    const g = 0.17 / level(wet).rms, len = dry.to - from + tail;
    execFileSync(FF, ['-y', '-v', 'error', '-i', wet, '-t', len.toFixed(2), '-af', `volume=${g.toFixed(3)},alimiter=limit=0.89:level=0,afade=t=out:st=${(len - 0.4).toFixed(2)}:d=0.4`, '-map_metadata', '-1', '-c:a', 'vorbis', '-strict', '-2', '-q:a', '4', `${OUT}/sounds/line_${i}.ogg`]);
    talk[i] = Math.round((dry.to - from) * 20) + 10;
  }
  await Promise.all(Array.from({ length: 5 }, async () => { while (q.length) await line(q.shift()); }));
  fs.writeFileSync(OUT + '/sounds.json', JSON.stringify(Object.fromEntries(LINES.map((_, i) => ['line_' + i, { sounds: ['uranium_voices:line_' + i] }])), null, 1));
  fs.writeFileSync(JAVA, fs.readFileSync(JAVA, 'utf8').replace(/TALK = \{[^}]*\}/, 'TALK = {' + talk.join(', ') + '}'));
  LINES.forEach((s, i) => { if (!ONLY || ONLY.includes(i)) console.log(String(i).padStart(2), WHO[i], String(talk[i]).padStart(4), s); });
  console.log((fs.readdirSync(OUT + '/sounds').reduce((a, f) => a + fs.statSync(OUT + '/sounds/' + f).size, 0) / 1e6).toFixed(2), 'Mo');
})().catch(e => { console.error(e.message); process.exit(1); });
