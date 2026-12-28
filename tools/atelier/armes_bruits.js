// Bruits de manipulation des armes (inspection) : chargeur sorti, chargeur remis, culasse tiree, culasse relachee, cran du barillet, balles qui tintent. Sons originaux, calcules : chocs courts (bruit filtre) et metal qui resonne (partiels amortis).
// node tools/atelier/armes_bruits.js     Demande ffmpeg. Ecrit assets/uranium_guns/sounds/gun_*.ogg et complete sounds.json. Joues par Glock17Client selon « events » de gun_meshes/<arme>.json.
const fs = require('fs'), { execFileSync } = require('child_process'), mc = require('./mc.js'), R = 44100, DIR = 'src/main/resources/assets/uranium_guns/';
let seed = 7; const rnd = () => (seed = seed * 16807 % 2147483647) / 2147483647 * 2 - 1;
const song = (len, f) => { const b = new Float32Array(Math.ceil(len * R)); f({
  /** choc : bruit entre lo et hi Hz, qui s'eteint en d secondes */
  hit: (t, v, lo, hi, d) => { let l = 0, h = 0; const a = 1 - Math.exp(-2 * Math.PI * hi / R), c = 1 - Math.exp(-2 * Math.PI * lo / R); for (let i = 0, s = t * R | 0; i < d * 6 * R && s + i < b.length; i++) { l += a * (rnd() - l); h += c * (l - h); b[s + i] += v * (l - h) * Math.exp(-i / R / d) * Math.min(1, i / 20) * 2.2; } },
  /** metal : partiels inharmoniques d'une petite piece d'acier */
  ring: (t, v, f, d, parts = [1, 1.83, 2.71, 3.94, 5.2]) => { for (const [k, p] of parts.entries()) { const w = 2 * Math.PI * f * p * (1 + .012 * rnd()), dd = d / (1 + k * .7), a = v / (1 + k * .8), ph = rnd() * 3; for (let i = 0, s = t * R | 0; i < dd * 7 * R && s + i < b.length; i++) b[s + i] += a * Math.sin(w * i / R + ph) * Math.exp(-i / R / dd) * Math.min(1, i / 12); } },
  /** glissement : frottement irregulier de t a t + d */
  slide: (t, d, v, lo, hi) => { let l = 0, h = 0, g = 0; const a = 1 - Math.exp(-2 * Math.PI * hi / R), c = 1 - Math.exp(-2 * Math.PI * lo / R); for (let i = 0, s = t * R | 0; i < d * R && s + i < b.length; i++) { const u = i / (d * R); if (i % 180 === 0) g = .55 + .45 * Math.abs(rnd()); l += a * (rnd() - l); h += c * (l - h); b[s + i] += v * g * (l - h) * Math.sin(Math.PI * Math.min(1, u * 1.15)) ** .7 * 1.8; } },
  thump: (t, v, f, d) => { for (let i = 0, s = t * R | 0; i < d * 6 * R && s + i < b.length; i++) b[s + i] += v * Math.sin(2 * Math.PI * f * (1 + .7 * Math.exp(-i / R / .012)) * i / R) * Math.exp(-i / R / d); },
}); let m = 0; for (const x of b) m = Math.max(m, Math.abs(x)); const n = b.length; return b.map((x, i) => Math.tanh(x / m * 1.25) * .82 * Math.min(1, (n - i) / 900)); };
const S = {
  gun_mag_out: song(.42, s => { s.hit(0, .9, 1400, 8000, .006); s.ring(.002, .22, 2350, .02); s.slide(.03, .16, .32, 700, 4200); s.hit(.17, .55, 500, 4500, .012); s.ring(.172, .12, 1180, .035); s.hit(.215, .16, 1800, 9000, .008); }),
  gun_mag_in: song(.4, s => { s.slide(0, .09, .26, 700, 4000); s.hit(.09, .5, 600, 5000, .01); s.thump(.13, .55, 145, .03); s.hit(.13, 1, 500, 6500, .012); s.ring(.132, .26, 1420, .035); s.hit(.158, .45, 2200, 9500, .005); s.ring(.16, .14, 3100, .02); }),
  gun_bolt_back: song(.4, s => { s.hit(0, .4, 1500, 7000, .006); s.slide(.01, .15, .5, 900, 6000); s.hit(.16, .85, 700, 6500, .01); s.ring(.161, .26, 1750, .045); s.hit(.19, .2, 2500, 9000, .006); }),
  gun_bolt_forward: song(.45, s => { s.slide(0, .045, .4, 1000, 7000); s.thump(.045, .5, 170, .028); s.hit(.045, 1.1, 700, 8000, .011); s.ring(.046, .34, 1980, .06); s.ring(.047, .16, 3350, .035); s.hit(.075, .3, 2400, 9500, .006); }),
  gun_rattle: song(.5, s => { for (const [t, v] of [[0, .6], [.045, .35], [.08, .5], [.14, .25], [.17, .32], [.25, .16]]) { s.hit(t, v, 2200, 9500, .005); s.ring(t, v * .4, 3300 + 700 * rnd(), .05, [1, 1.52, 2.33, 3.1]); } }),
};
const json = JSON.parse(mc.read(`${DIR}sounds.json`));
for (const [k, b] of Object.entries(S)) { const pcm = Buffer.alloc(b.length * 2); b.forEach((x, i) => pcm.writeInt16LE(Math.round(x * 32767), i * 2)); execFileSync('ffmpeg', ['-y', '-v', 'error', '-f', 's16le', '-ar', '44100', '-ac', '1', '-i', 'pipe:0', '-c:a', 'libvorbis', '-q:a', '5', '-map_metadata', '-1', '-fflags', '+bitexact', '-flags:a', '+bitexact', mc.abs(`${DIR}sounds/${k}.ogg`)], { input: pcm }); json[k] = { sounds: [`uranium_guns:${k}`] }; }
mc.write(`${DIR}sounds.json`, JSON.stringify(json)); console.log(Object.keys(S).join(' '));
