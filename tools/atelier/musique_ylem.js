// Musique de Ylem, entierement synthetisee (aucun echantillon). node tools/atelier/musique_ylem.js phase1|phase2|phase3|disque [ffmpeg.exe]
// phase1 : quand il est lui-meme (phases 1 a 7) ; phase2 : phase 8 ; phase3 : The Big Crunch ; disque : les trois a la suite.
// phase6 : sa troisieme vie, quand il a avale les six (phases 19 a 22).
// phase4 et phase5 : sa deuxieme vie (phases 10 a 16, puis 17 et 18). Son theme y redescend au lieu de s'ouvrir (TD), sur un glas.
// Son theme (TH) lui appartient ; QUOTE cite le debut du theme de chacun des six boss (outils/musiques_sources.zip), ramene dans sa tonalite.
// Tout est circulaire : une note qui depasse la fin revient au debut, donc la boucle est parfaite.
const fs = require('fs'), os = require('os'), path = require('path'), { execFileSync } = require('child_process');
const SR = 44100, TAU = Math.PI * 2, OUT = path.resolve(__dirname, '../../src/main/resources/assets/uranium/sounds'), FF = process.argv[3] || process.env.FFMPEG || 'ffmpeg';
const hz = m => 440 * 2 ** ((m - 69) / 12), clamp = (v, a, b) => Math.max(a, Math.min(b, v)), PC = { C: 0, D: 2, E: 4, F: 5, G: 7, A: 9, B: 11 };
const note = s => { const q = s.match(/^([A-G])([#b]?)(-?\d)$/); return 12 * (+q[3] + 1) + PC[q[1]] + (q[2] === '#' ? 1 : q[2] === 'b' ? -1 : 0); };
/** « D4:3 A4:1 | - :2 » -> [[temps, duree, note], ...] */
const mel = t => { let b = 0; const o = []; for (const w of t.replace(/\|/g, ' ').trim().split(/\s+/)) { const [n, d] = w.split(':'); if (n !== '-') o.push([b, +d, note(n)]); b += +d; } return o; };
let seed = 7; const rnd = () => (seed = seed * 16807 % 2147483647) / 2147483647, nz = () => rnd() * 2 - 1;

// ------------------------------------------------------------------ morceau
class Track {
  constructor(bpm, bars) { this.b = 60 / bpm; this.L = Math.round(bars * 4 * this.b * SR); this.bus = {}; this.kicks = []; }
  add(bus, x, beat, g = 1, pan = 0) { const B = this.bus[bus] = this.bus[bus] || [new Float32Array(this.L), new Float32Array(this.L)], l = g * Math.cos((pan + 1) * Math.PI / 4) * 1.414, r = g * Math.sin((pan + 1) * Math.PI / 4) * 1.414; let i = Math.round((beat * this.b + nz() * .003) * SR) % this.L; if (i < 0) i += this.L; for (let n = 0; n < x.length; n++) { B[0][i] += x[n] * l; B[1][i] += x[n] * r; if (++i === this.L) i = 0; } }
}

// ------------------------------------------------------------------ voix : dents de scie desaccordees, filtre qui s'ouvre, enveloppe
/** o : v voix, det desaccord (demi-tons), a/r attaque et relachement (s), c0/c1 coupure debut et fin (Hz), ct vitesse, q resonance, vib, drive, sq (carre), air (souffle) */
function voice(m, dur, o) {
  const { v = 3, det = .09, a = .01, r = .08, dec = 0, c0 = 800, c1 = 2400, ct = .08, q = .5, vib = 0, drive = 0, sq = 0, air = 0, up = 0 } = o, n = Math.round((dur + r) * SR), x = new Float32Array(n), f = hz(m), P = [], V = [];
  for (let i = 0; i < v; i++) { P.push(rnd()); V.push(f * 2 ** ((v === 1 ? 0 : (i / (v - 1) * 2 - 1) * det + nz() * det * .2) / 12) / SR); }
  let s1 = 0, s2 = 0, s3 = 0, s4 = 0, g = 0, k = 1 / (1 - q * .85), vb = 1; const D = Math.round(dur * SR), A = a * SR, Rr = r * SR, ph0 = rnd() * TAU;
  for (let i = 0; i < n; i++) {
    if ((i & 15) === 0) { const t = i / SR, w = Math.exp(-t / ct), fc = clamp((c1 + (c0 - c1) * w) * (up ? 1 + up * t / dur : 1), 40, 15000); g = Math.tan(Math.PI * fc / SR); if (vib) vb = 1 + vib * Math.min(1, t * 2.5) * Math.sin(TAU * 5.4 * t + ph0) * .0058; }
    let y = 0; for (let j = 0; j < v; j++) { const d = V[j] * vb; let p = P[j] += d; if (p >= 1) p = P[j] -= 1; let s = 2 * p - 1; if (p < d) { const u = p / d; s -= u + u - u * u - 1; } else if (p > 1 - d) { const u = (p - 1) / d; s -= u * u + u + u + 1; } y += s; if (sq) { let p2 = p + .5; if (p2 >= 1) p2 -= 1; y -= sq * (2 * p2 - 1); } }
    y /= Math.sqrt(v); if (air) y += nz() * air;
    // deux filtres passe-bas du second ordre
    const kk = 1 / k + .55; let h = (y - (kk + g) * s1 - s2) / (1 + g * (g + kk)), bp = g * h + s1; s1 = g * h + bp; let lp = g * bp + s2; s2 = g * bp + lp; h = (lp - (1.4 + g) * s3 - s4) / (1 + g * (g + 1.4)); bp = g * h + s3; s3 = g * h + bp; lp = g * bp + s4; s4 = g * bp + lp;
    let e = Math.min(1, i / A); e = e * e * (3 - 2 * e); if (dec) e *= Math.exp(-i / SR * dec); if (i > D) { const u = 1 - (i - D) / Rr; e *= u * u; }
    x[i] = (drive ? Math.tanh(lp * drive) / Math.tanh(drive) : lp) * e;
  }
  return x;
}
const VOW = { a: [[780, 1, 90], [1180, .62, 110], [2850, .34, 160], [3500, .2, 200]], o: [[450, 1, 80], [820, .55, 90], [2750, .16, 150], [3300, .1, 200]], u: [[330, 1, 70], [640, .3, 80], [2500, .07, 150], [3200, .04, 200]], e: [[430, 1, 80], [1750, .5, 120], [2550, .4, 160], [3400, .2, 200]] };
/** Un pupitre de choeur : quatre chanteurs par note, formants de la voyelle, souffle. */
function sing(m, dur, vow = 'a', a = .09, r = .28) {
  const n = Math.round((dur + r) * SR), src = new Float32Array(n), f = hz(m), x = new Float32Array(n);
  for (let j = 0; j < 5; j++) { let p = rnd(); const d0 = f * 2 ** (nz() * .13 / 12) / SR, vr = 4.7 + rnd() * 1.3, vp = rnd() * TAU, late = rnd() * .035 * SR; let d = d0; for (let i = 0; i < n; i++) { if ((i & 31) === 0) { const t = i / SR; d = d0 * (1 + .0085 * Math.min(1, t * 2) * Math.sin(TAU * vr * t + vp) - .03 * Math.exp(-t / .05)); } p += d; if (p >= 1) p -= 1; let s = 2 * p - 1; if (p < d) { const u = p / d; s -= u + u - u * u - 1; } else if (p > 1 - d) { const u = (p - 1) / d; s -= u * u + u + u + 1; } src[i] += s * .45 * clamp((i - late) / 900, 0, 1); } }
  for (let i = 0; i < n; i++) src[i] += nz() * .10;
  for (const [fc, g, bw] of VOW[vow]) { const w = TAU * fc / SR, al = Math.sin(w) * Math.sinh(Math.log(2) / 2 * (bw * 1.44 / fc) * w / Math.sin(w)), a0 = 1 + al, b0 = al / a0, a1 = -2 * Math.cos(w) / a0, a2 = (1 - al) / a0; let x1 = 0, x2 = 0, y1 = 0, y2 = 0; for (let i = 0; i < n; i++) { const s = src[i], y = b0 * (s - x2) - a1 * y1 - a2 * y2; x2 = x1; x1 = s; y2 = y1; y1 = y; x[i] += y * g * 2.6; } }
  const A = a * SR, D = dur * SR; let lp = 0; for (let i = 0; i < n; i++) { lp += (src[i] - lp) * .035; let e = Math.min(1, i / A); if (i > D) e *= (1 - (i - D) / (r * SR)) ** 2; x[i] = (x[i] + lp * .35) * e; } return x;
}
/** Partiels qui s'eteignent : cloches, boite a musique, gongs, metal. [rapport, niveau, duree] */
function strike(f, parts, len, bloom = 0) { const n = Math.round(len * SR), x = new Float32Array(n); for (const [k, g, d] of parts) { const w = TAU * f * k / SR; if (f * k > 16000) continue; const p = rnd() * TAU, c = 2 * Math.cos(w); let y1 = Math.sin(p - w), y2 = Math.sin(p - 2 * w), e = g; const de = Math.exp(-1 / (d * SR)); for (let i = 0; i < n; i++) { const y = c * y1 - y2; y2 = y1; y1 = y; e *= de; x[i] += y * e; } } if (bloom) for (let i = 0; i < n; i++) x[i] *= 1 - Math.exp(-i / SR / bloom); for (let i = 0; i < Math.min(n, 60); i++) x[i] *= i / 60; const q = Math.min(n, 2000); for (let i = 0; i < q; i++) x[n - 1 - i] *= i / q; return x; }
const bell = m => strike(hz(m), [[.5, .35, 1.6], [1, 1, 1.4], [1.19, .55, 1.1], [1.5, .4, .9], [2, .7, .8], [2.74, .35, .5], [3.76, .25, .3], [5.4, .15, .16]], 3.2), box = m => strike(hz(m), [[1, 1, .7], [2.01, .3, .4], [3.9, .35, .16], [6.7, .12, .06]], 1.4);
function organ(m, dur) { const n = Math.round((dur + .12) * SR), x = new Float32Array(n), f = hz(m); for (const [k, g] of [[.5, .55], [1, 1], [1.5, .3], [2, .75], [3, .45], [4, .5], [6, .2], [8, .28]]) for (const d of [-.03, .035]) { if (f * k > 12000) continue; const w = TAU * f * k * 2 ** (d / 12) / SR, c = 2 * Math.cos(w), p = rnd() * TAU; let y1 = Math.sin(p - w), y2 = Math.sin(p - 2 * w); for (let i = 0; i < n; i++) { const y = c * y1 - y2; y2 = y1; y1 = y; x[i] += y * g * .3; } } const D = dur * SR; for (let i = 0; i < n; i++) x[i] *= Math.min(1, i / 500) * (i > D ? 1 - (i - D) / (.12 * SR) : 1); return x; }

// ------------------------------------------------------------------ percussions, fabriquees une fois
const filt = (x, fc, hp) => { const k = 1 - Math.exp(-TAU * fc / SR); let l = 0; return x.map(v => { l += (v - l) * k; return hp ? v - l : l; }); }, noise = (len, d) => Float32Array.from({ length: Math.round(len * SR) }, (_, i) => nz() * Math.exp(-i / SR / d));
const sweep = (f0, f1, k, d, len, drv = 1.6) => { let p = 0; return Float32Array.from({ length: Math.round(len * SR) }, (_, i) => { const t = i / SR; p += (f1 + (f0 - f1) * Math.exp(-t * k)) / SR; return Math.tanh(Math.sin(TAU * p) * drv) * Math.exp(-t / d) * Math.min(1, i / 40); }); };
const sum = (...l) => { const o = new Float32Array(Math.max(...l.map(e => e[0].length))); for (const [x, g] of l) for (let i = 0; i < x.length; i++) o[i] += x[i] * g; return o; };
const inharm = (n, lo, hi, d0, d1) => Array.from({ length: n }, () => { const u = rnd(); return [lo * (hi / lo) ** u, .4 + rnd() * .6, d0 + (d1 - d0) * (1 - u)]; });
const KIT = {
  kick: sum([sweep(190, 47, 38, .16, .5, 2.4), 1], [filt(noise(.03, .006), 2500, 1), .5]), taiko: sum([sweep(118, 56, 20, .34, 1.4, 1.8), 1], [sweep(185, 101, 24, .16, .8), .42], [filt(noise(.25, .045), 900), 1.3], [filt(noise(.02, .005), 2000, 1), .35]), tom: sum([sweep(190, 104, 22, .2, .8, 1.6), 1], [filt(noise(.2, .04), 1500), .9]),
  snare: sum([sweep(270, 178, 40, .08, .35), .8], [filt(filt(noise(.5, .11), 1400, 1), 9000), 1.3], [filt(noise(.02, .004), 3000, 1), .8]), hat: filt(filt(noise(.12, .022), 7000, 1), 7000, 1), crash: sum([filt(filt(noise(3.2, .75), 3200, 1), 2500, 1), 1], [strike(1, inharm(46, 420, 9500, .3, 1.3), 3), .05]),
  gong: sum([strike(1, inharm(38, 62, 1900, .6, 4.5), 7, .12), .11], [sweep(80, 41, 9, .9, 3), .8]), metal: sum([strike(1, inharm(20, 520, 6800, .05, .34), .9), .13], [filt(noise(.03, .006), 3000, 1), .6]), tick: filt(noise(.02, .0035), 3500, 1),
  boom: sum([sweep(120, 31, 5.5, 1.1, 4, 2.2), 1], [filt(noise(2.6, .5), 260), 2.4], [filt(noise(.5, .09), 2600), .8]),
};
const riser = len => { const n = Math.round(len * SR), x = new Float32Array(n); let a = 0, b = 0; for (let i = 0; i < n; i++) { const u = i / n, k = 1 - Math.exp(-TAU * (250 * 26 ** u) / SR); a += (nz() - a) * k; b += (a - b) * k * .5; x[i] = (a - b) * u ** 2.4 * 2.2; } return x; };

// ------------------------------------------------------------------ harmonie
const Q = { '': [0, 4, 7], m: [0, 3, 7], d: [0, 3, 6], s: [0, 5, 7], 5: [0, 7] }, chord = (s, k = 0) => { const q = s.match(/^([A-G][#b]?)(.*)$/), r = (note(q[1] + '4') + k) % 12; return Q[q[2]].map(i => (r + i) % 12); };
const above = (c, lo, n) => { const o = []; for (let p = lo; o.length < n; p++) if (c.includes(p % 12)) o.push(p); return o; }, root = (c, lo) => { let p = lo; while (p % 12 !== c[0]) p++; return p; };

// ------------------------------------------------------------------ pupitres (s : morceau, b : temps de depart, c : accords d'une mesure, k : transposition)
const each = (c, f, k) => c.forEach((n, i) => f(chord(n, k), i * 4)), steps = (p, f) => [...p].forEach((ch, i) => { if (ch !== '.') f(i, ch === 'X' ? 1 : ch === 'x' ? .66 : +ch / 9); });
const I = {
  lead(s, b, mm, ins, tr = 0, g = 1) { for (const [t, d, p] of mm) { const D = d * s.b, m = p + tr;
    if (ins === 'brass') { s.add('brs', voice(m, D * .94, { v: 4, det: .07, a: .025, r: .1, c0: 420, c1: hz(m) * 5 + 500, ct: .07, vib: .5, drive: 1.5 }), b + t, .30 * g, -.18); s.add('brs', voice(m - 12, D * .94, { v: 3, det: .08, a: .03, r: .1, c0: 300, c1: hz(m) * 3.4 + 300, ct: .09, drive: 1.9 }), b + t, .26 * g, .2); }
    if (ins === 'tromb') { s.add('brs', voice(m, D * .95, { v: 4, det: .06, a: .02, r: .1, c0: 300, c1: hz(m) * 7 + 350, ct: .06, drive: 2.4 }), b + t, .30 * g, .1); s.add('low', voice(m - 12, D * .95, { v: 2, det: .05, a: .02, r: .1, c0: 240, c1: 900, drive: 2.2 }), b + t, .20 * g); }
    if (ins === 'str') for (const [q, pan] of [[0, -.45], [.03, .35]]) s.add('str', voice(m, D + .02, { v: 5, det: .13, a: .07, r: .22, c0: 1300, c1: 4600, ct: .2, vib: 1.1, air: .02 }), b + t + q, .19 * g, pan);
    if (ins === 'choir') for (const [v, pan] of [['a', -.4], ['o', .4]]) s.add('cho', sing(m, D * .96, v, .05, .22), b + t, .30 * g, pan);
    if (ins === 'men') s.add('cho', sing(m - 12, D * .96, 'o', .05, .22), b + t, .42 * g, .1);
    if (ins === 'bell') s.add('bel', bell(m), b + t, .20 * g, .25); if (ins === 'box') s.add('bel', box(m), b + t, .34 * g, -.3); if (ins === 'organ') s.add('org', organ(m, D * .97), b + t, .24 * g);
    if (ins === 'edge') s.add('syn', voice(m, D * .93, { v: 5, det: .16, a: .006, r: .1, c0: 5200, c1: 2600, ct: .3, q: .4, vib: .9, drive: 2.6 }), b + t, .22 * g, -.05);
  } },
  low(s, b, c, k, pat, g = 1) { each(c, (h, o) => steps(pat, (i, v) => { const r = root(h, 26), d = s.b * .25 * .9; s.add('low', voice(r + 12, d, { v: 3, det: .08, a: .004, r: .05, c0: 2600, c1: 380, ct: .07, drive: 2.6 }), b + o + i / 4, .30 * g * v); s.add('sub', voice(r, d, { v: 1, a: .004, r: .05, c0: 160, c1: 120 }), b + o + i / 4, .5 * g * v); }), k); },
  /** Ostinato de cordes staccato : chiffres = degres de l'accord */
  spic(s, b, c, k, pat, lo = 57, g = 1) { each(c, (h, o) => { const n = above(h, lo, 7); pat.split(' ').forEach((ch, i) => { if (ch !== '.') s.add('str', voice(n[+ch], .10, { v: 4, det: .11, a: .003, r: .09, dec: 6, c0: 6500, c1: 1500, ct: .035, air: .05 }), b + o + i / 4, (i % 4 === 0 ? .27 : .19) * g, i % 2 ? .4 : -.4); }); }, k); },
  pad(s, b, c, k, lo = 55, g = 1) { each(c, (h, o) => above(h, lo, 4).forEach((m, i) => s.add('str', voice(m, 4 * s.b, { v: 5, det: .14, a: .22, r: .4, c0: 700, c1: 2300, ct: .7, vib: .8 }), b + o, .10 * g, i / 1.5 - 1)), k); },
  choir(s, b, c, k, v = 'a', lo = 58, g = 1, pat = 'X') { each(c, (h, o) => steps(pat, (i, a) => { const L = 4 / pat.length, d = Math.max(.12, (pat.slice(i + 1).search(/[^.]/) + 1 || pat.length - i) * L * s.b * .92); above(h, lo, 4).forEach((m, j) => s.add('cho', sing(m, pat.length > 4 ? Math.min(d, .2) : d, v, pat.length > 4 ? .012 : .09, .2), b + o + i * L, .20 * g * a, j / 1.5 - 1)); s.add('cho', sing(root(h, 38), pat.length > 4 ? Math.min(d, .22) : d, v, .015, .2), b + o + i * L, .30 * g * a); }), k); },
  organ(s, b, c, k, g = 1) { each(c, (h, o) => { for (const m of [root(h, 26), root(h, 38), ...above(h, 55, 4)]) s.add('org', organ(m, 4 * s.b * .98), b + o, .085 * g); }, k); },
  braam(s, b, c, k, beats = 3.6, g = 1) { const h = chord(c, k), r = root(h, 26); for (const [m, a] of [[r, .5], [r + 12, .42], [r + 19, .22], [r + 24, .2]]) s.add('brm', voice(m, beats * s.b, { v: 6, det: .15, a: .03, r: .5, c0: 260, c1: 1500, ct: .5, up: .8, drive: 3.4 }), b, a * g, 0); s.add('drm', KIT.boom, b, .8 * g); s.kicks.push(b); },
  arp(s, b, c, k, ins, lo = 74, pat = '0 2 4 3 1 2 4 2', g = 1) { each(c, (h, o) => { const n = above(h, lo, 6); pat.split(' ').forEach((ch, i, a) => ch !== '.' && s.add('bel', (ins === 'box' ? box : bell)(n[+ch]), b + o + i * 4 / a.length, (ins === 'box' ? .20 : .07) * g, i % 2 ? .5 : -.5)); }, k); },
};
const G = { kick: .95, taiko: .8, tom: .5, snare: .55, hat: .16, crash: .30, gong: .9, metal: .30, tick: .5, boom: .9 }, PAN = { taiko: -.15, tom: .3, metal: .35, hat: .25, crash: -.1, tick: -.4 };
function drums(s, b, bars, p) { for (const [k, v] of Object.entries(p)) for (let n = 0; n < bars; n++) { const q = Array.isArray(v) ? v[n % v.length] : v; steps(q, (i, a) => { const t = b + n * 4 + i * 4 / q.length; s.add(k === 'crash' || k === 'gong' ? 'cym' : 'drm', KIT[k], t, G[k] * a ** 1.4, PAN[k] || 0); if (k === 'kick' && a > .5) s.kicks.push(t); }); } }
const hit = (s, k, b, a = 1) => s.add(k === 'crash' || k === 'gong' ? 'cym' : 'drm', KIT[k], b, G[k] * a, 0), rise = (s, end, beats, g = 1) => s.add('fx', riser(beats * s.b), end - beats, .5 * g), roll = (s, b, beats) => { for (let i = 0; i < beats * 8; i++) s.add('drm', KIT.snare, b + i / 8, .05 + .34 * (i / beats / 8) ** 2, .1); };
const up = (m, k) => m.map(([t, d, p]) => [t, d, p + k]);

// ------------------------------------------------------------------ les themes
// Le sien : une quinte qui s'ouvre (la naissance), la sixte mineure qui retombe, puis la gamme jusqu'a l'octave.
const TH = mel('D4:3 A4:1 | Bb4:2 A4:1 G4:1 | F4:1.5 G4:.5 E4:1 D4:1 | C#4:3 A3:1 | D4:3 A4:1 | D5:2 C5:1 Bb4:1 | A4:1 Bb4:1 G4:1 C#5:1 | D5:4'), TC = ['Dm', 'Bb', 'Gm', 'A', 'Dm', 'Bb', 'A', 'Dm'];
const TB = mel('F5:3 G5:1 | A5:2 G5:1 E5:1 | D5:3 F5:1 | E5:2 D5:2 | D5:3 E5:1 | F5:2 A5:2 | Bb5:2 A5:1 G5:1 | A5:3 C#5:1'), BC = ['Bb', 'F', 'Gm', 'Am', 'Bb', 'F', 'Gm', 'A'];
const QUOTE = [['D4:3 Eb4:1 | A4:2 F4:1 G4:1', ['Dm', 'Dm']], ['D4:1.5 E4:.5 F4:1 A4:1 | G4:2 D4:2', ['Dm', 'G']], ['D5:1 A4:1 F5:1.5 E5:.5 | D5:1 Bb4:1 G4:2', ['Dm', 'Gm']], ['D5:2 A5:1 G5:1 | F5:1 E5:1 F5:2', ['Dm', 'Bb']], ['D4:2 Ab4:1 G4:1 | F4:3 D4:1', ['Dm', 'Bb']], ['A4:.5 Bb4:.5 D5:3 | C5:1 Bb4:1 A4:2', ['Gm', 'A']]].map(([m, c]) => [mel(m), c]); // Vaelkor, Donar, Orlogar, Vesper, Rufus, Uriel

function phase1() {
  const s = new Track(144, 56), O = '0 2 1 2 3 2 1 2 0 2 1 2 4 3 2 1';
  // le premier instant
  hit(s, 'gong', 0); hit(s, 'crash', 0); ['Dm', 'Bb', 'Gm', 'A'].forEach((c, i) => I.braam(s, i * 4, c, 0, 3.4, .9)); I.choir(s, 0, ['Dm', 'Bb', 'Gm', 'A'], 0, 'a', 62, .9); drums(s, 0, 4, { taiko: ['9.....6.9..6..6.', '9.....6.9..6.666'] }); I.spic(s, 8, ['Gm', 'A'], 0, O, 57, .7); rise(s, 16, 6);
  // le theme, dans les cuivres graves
  let b = 16; I.low(s, b, TC, 0, 'X..x..x.X..x..x.', .9); I.spic(s, b, TC, 0, O, 57, .85); I.lead(s, b, TH, 'tromb', 0, 1); drums(s, b, 8, { taiko: ['9..5..6.9..5.5..', '9..5..6.9..5.665'], kick: '9.......9.......', metal: ['....6...........', '....6.......5...'] }); hit(s, 'crash', b, .8); rise(s, b + 32, 4);
  // tout le monde
  b = 48; I.low(s, b, TC, 0, 'X.xXx.xXX.xXx.xX', 1); I.spic(s, b, TC, 0, O, 62, .9); I.lead(s, b, TH, 'tromb', 0, .9); I.lead(s, b, up(TH, 12), 'brass', 0, .95); I.lead(s, b, up(TH, 12), 'choir', 0, 1); I.lead(s, b, TH, 'men', 12, .7); I.pad(s, b, TC, 0, 55, .8); drums(s, b, 8, { kick: ['9..6..9...9.....', '9..6..9...9..66.'], snare: ['........9.......', '........9......5'], taiko: '7..5..5.7..5.5.5', hat: '6.4.6.4.6.4.6.4.' }); hit(s, 'crash', b); hit(s, 'crash', b + 16, .8);
  // la nostalgie d'avant : cordes, choeur, cloches
  b = 80; I.pad(s, b, BC, 0, 53, 1.1); I.low(s, b, BC, 0, 'X...x...X...x...', .7); I.lead(s, b, TB, 'str', 0, 1.15); I.lead(s, b, up(TB, -12), 'str', 0, .8); I.choir(s, b, BC, 0, 'o', 57, .7); I.arp(s, b, BC, 0, 'bell', 74, '0 2 4 3 1 2 4 2'); drums(s, b, 8, { taiko: ['7.......5.......', '7.......5...4.4.'] }); drums(s, b + 16, 4, { kick: '7.......7.......', tom: '....4..4....4.44' }); hit(s, 'gong', b, .5); rise(s, b + 32, 4); roll(s, b + 28, 4);
  // il se souvient des six
  b = 112; QUOTE.forEach(([m, c], i) => { const t = b + i * 8; hit(s, 'crash', t, .7); I.low(s, t, c, 0, i === 3 ? 'X.....x...x.....' : 'X.xX.xX.X.xX.xXx', .85); I.pad(s, t, c, 0, 55, .7);
    if (i === 0) { I.lead(s, t, m, 'tromb', 0, 1.1); I.lead(s, t, m, 'men', 12, .8); drums(s, t, 2, { metal: '9..7..9...7.9...', taiko: '9..6..6.9..6..66', kick: '9.......9.......' }); }
    if (i === 1) { I.lead(s, t, up(m, 12), 'edge', 0, 1.2); I.lead(s, t, m, 'brass', 0, 1); drums(s, t, 2, { kick: '9.9...9.9.9...9.', snare: '....9.......9..6', hat: '6.6.6.6.6.6.6.6.' }); hit(s, 'boom', t, .7); }
    if (i === 2) { I.lead(s, t, up(m, 12), 'box', 0, 1.3); I.lead(s, t, m, 'str', 0, .8); I.spic(s, t, c, 0, '0 . 2 . 1 . 2 . 0 . 2 . 1 . 2 .', 62, .8); drums(s, t, 2, { tick: '9...5...9...5...', kick: '8.......8.......' }); }
    if (i === 3) { I.lead(s, t, m, 'str', 0, 1.1); I.lead(s, t, m, 'box', 0, .8); I.arp(s, t, c, 0, 'box', 69, '0 2 4 1 3 5', .9); I.choir(s, t, c, 0, 'u', 62, .8); drums(s, t, 2, { taiko: '7....4....4.', tick: '..5..5..5..5' }); }
    if (i === 4) { I.lead(s, t, m, 'tromb', 0, 1.2); I.braam(s, t, 'Dm', 0, 3.2, .8); drums(s, t, 2, { kick: '9.7.....9.7.....', metal: '......7.......7.', taiko: '9..9..9.9.9.9999' }); }
    if (i === 5) { I.organ(s, t, c, 0, 1.2); I.lead(s, t, up(m, 12), 'choir', 0, 1.2); I.lead(s, t, up(m, 12), 'organ', 0, .9); drums(s, t, 2, { kick: '9.......9.......', snare: '........9.......' }); I.lead(s, t, up(m, 12), 'bell', 0, .8); } });
  // tout remonte
  b = 160; ['Gm', 'A', 'Bb', 'C'].forEach((c, i) => { I.low(s, b + i * 4, [c], 0, 'XxXxXxXxXxXxXxXx', .7 + i * .1); I.choir(s, b + i * 4, [c], 0, 'e', 57 + i, .8, i < 3 ? 'X...X...' : 'X.X.XXXX'); I.spic(s, b + i * 4, [c], 0, O, 60 + i * 2, 1); }); drums(s, b, 4, { taiko: ['9...9...9...9...', '9.9.9.9.9.9.9.9.', '99.99.9999.99.99', '9999999999999999'] }); roll(s, b + 8, 8); rise(s, b + 16, 12, 1.2);
  // le theme, une tierce plus haut, puis le retour
  b = 176; const k = 3; hit(s, 'gong', b); hit(s, 'crash', b); hit(s, 'boom', b); I.low(s, b, TC, k, 'XxxXxxXxXxxXxxXx', 1); I.spic(s, b, TC, k, O, 65, .9); I.organ(s, b, TC, k, .9); I.lead(s, b, up(TH, 12), 'brass', k, 1.1); I.lead(s, b, TH, 'tromb', k, 1); I.lead(s, b, up(TH, 12), 'choir', k, 1.25); I.lead(s, b, TH, 'men', k + 12, .8); I.lead(s, b, up(TH, 24), 'str', k, .8); I.pad(s, b, TC, k, 58, .8); I.arp(s, b, TC, k, 'bell', 77, '0 2 4 2 3 2 4 2', .8);
  drums(s, b, 8, { kick: ['9..9..9...9.9...', '9..9..9...9.9.99'], snare: ['....9.......9...', '....9.......9.67'], taiko: '9..6..6.9..6.6.6', hat: '7.5.7.5.7.5.7.5.' }); hit(s, 'crash', b + 16);
  b = 208; const t4 = ['Bb', 'C', 'Gm', 'A']; t4.forEach((c, i) => I.braam(s, b + i * 4, c, 0, 3.4, .8)); I.choir(s, b, t4, 0, 'a', 62, 1); I.spic(s, b, t4, 0, O, 62, .9); I.lead(s, b, mel('F5:4 | G5:4 | Bb5:2 A5:2 | A5:4'), 'brass', 0, 1); I.lead(s, b, mel('F5:4 | G5:4 | Bb5:2 A5:2 | A5:4'), 'str', 0, 1); drums(s, b, 4, { taiko: ['9..6..6.9..6.666', '9..6..6.9.669999'], kick: '9.......9.......' }); roll(s, b + 12, 4); rise(s, b + 16, 6);
  return [s, -12.6];
}

function phase2() { // les six a la fois : leurs themes se superposent au sien
  const s = new Track(160, 60), k = 2, O = '0 2 3 2 4 2 3 2 0 2 3 2 5 4 3 2', full = { kick: ['9.99.99.9.99.99.', '9.99.99.9.999999'], snare: '....9.......9...', hat: '7.7.7.7.7.7.7.7.', taiko: '9..6..6.9..6.6.6' };
  const theme = (b, q, extra) => { I.low(s, b, TC, q, 'XxxXxxXxXxxXxxXx', 1); I.spic(s, b, TC, q, O, 62, .85); I.organ(s, b, TC, q, .8); I.lead(s, b, up(TH, 12), 'brass', q, 1.1); I.lead(s, b, TH, 'tromb', q, 1.05); I.lead(s, b, up(TH, 12), 'choir', q, 1.2); I.pad(s, b, TC, q, 57, .7); drums(s, b, 8, full); hit(s, 'crash', b); hit(s, 'crash', b + 16, .85); if (extra) extra(b, q); };
  hit(s, 'gong', 0); hit(s, 'crash', 0); ['Dm', 'Eb', 'Dm', 'A'].forEach((c, i) => I.braam(s, i * 4, c, k, 3.5, 1)); I.choir(s, 0, ['Dm', 'Eb', 'Dm', 'A'], k, 'a', 62, 1.1, 'X...X.X.'); drums(s, 0, 4, { taiko: ['9..9..9.9..9..99', '9..9..9.99999999'], kick: '9.......9.......' }); rise(s, 16, 6);
  theme(16, k); theme(48, k, (b, q) => { I.lead(s, b, up(TH, 24), 'str', q, .9); I.arp(s, b, TC, q, 'bell', 76, '0 2 4 2 3 2 4 2', .8); I.lead(s, b, TH, 'men', q + 12, .8); });
  // deux boss a la fois, l'un sur l'autre
  let b = 80; [[0, 5], [1, 2], [4, 3], [0, 1]].forEach(([x, y], i) => { const t = b + i * 8, c = QUOTE[x][1]; I.low(s, t, c, k, 'X.xX.xX.X.xX.xXx', 1); I.spic(s, t, c, k, O, 60, .9); I.lead(s, t, QUOTE[x][0], 'tromb', k, 1.2); I.lead(s, t, QUOTE[x][0], 'men', k + 12, .8); const h = QUOTE[y][0], u = h[0][2] < 67 ? 12 : 0; I.lead(s, t, up(h, u), 'edge', k, 1); I.lead(s, t, up(h, u), 'choir', k, 1); I.lead(s, t, up(h, u), 'bell', k, .8); drums(s, t, 2, { ...full, metal: '9.....7...9..7..' }); hit(s, 'crash', t, .8); });
  b = 112; I.low(s, b, BC, k, 'X..x..x.X..x..x.', .9); I.pad(s, b, BC, k, 53, 1); I.organ(s, b, BC, k, .7); I.lead(s, b, TB, 'choir', k, 1.2); I.lead(s, b, TB, 'str', k, 1.1); I.lead(s, b, up(TB, -12), 'brass', k, .9); I.arp(s, b, BC, k, 'bell', 74, '0 2 4 3 1 2 4 2', 1); drums(s, b, 8, { kick: '9.....9.9.......', snare: '........9.......', taiko: '7..5..5.7..5.5.5', hat: '6.6.6.6.6.6.6.6.' }); hit(s, 'crash', b); rise(s, b + 32, 4); roll(s, b + 28, 4);
  // respiration : le coeur, le tic-tac, un murmure
  b = 144; const q4 = ['Dm', 'Dm', 'Bb', 'A']; I.choir(s, b, q4, k, 'u', 57, 1); I.low(s, b, q4, k, 'X.......x.......', .8); I.lead(s, b, TH.filter(n => n[0] < 16), 'box', k + 12, 1.1); drums(s, b, 4, { kick: '9.6.............', tick: '7...4...7...4...' }); hit(s, 'gong', b, .7); I.spic(s, b + 8, q4.slice(2), k, O, 57, .7); rise(s, b + 16, 8, 1.2); roll(s, b + 8, 8); drums(s, b + 8, 2, { taiko: ['9...9...9.9.9.9.', '9999999999999999'] });
  theme(160, k + 3, (a, q) => { hit(s, 'boom', a); hit(s, 'gong', a); I.lead(s, a, up(TH, 24), 'str', q, 1); I.lead(s, a, TH, 'men', q + 12, .9); I.arp(s, a, TC, q, 'bell', 78, '0 2 4 2 3 2 4 2', .9); });
  b = 192; const c8 = ['Bb', 'C', 'Dm', 'Dm', 'Gm', 'Bb', 'A', 'A'], up8 = mel('D5:4 | E5:4 | F5:2 A5:2 | D6:4 | Bb5:3 A5:1 | G5:2 F5:2 | E5:4 | C#5:4'); I.low(s, b, c8, k, 'XxXxXxXxXxXxXxXx', 1); I.spic(s, b, c8, k, O, 62, .9); I.organ(s, b, c8, k, .9); I.choir(s, b, c8, k, 'a', 60, .9, 'X...X...'); I.lead(s, b, up8, 'brass', k, 1.1); I.lead(s, b, up8, 'choir', k, 1.1); I.lead(s, b, up8, 'str', k, 1); drums(s, b, 8, { ...full, taiko: ['9.6.9.6.9.6.9.6.', '9.6.9.6.9.6.9999'] }); hit(s, 'crash', b); hit(s, 'crash', b + 16);
  b = 224; ['Dm', 'Eb', 'Bb', 'A'].forEach((c, i) => I.braam(s, b + i * 4, c, k, 3.5, .9)); I.choir(s, b, ['Dm', 'Eb', 'Bb', 'A'], k, 'e', 62, 1, 'X.X.X.X.'); I.spic(s, b, ['Dm', 'Eb', 'Bb', 'A'], k, O, 62, 1); drums(s, b, 4, { kick: '9.......9.......', taiko: ['9.9.9.6.9.9.9.99', '9.9.9.6.99999999'] }); roll(s, b + 12, 4); rise(s, b + 16, 6);
  return [s, -12];
}

function phase3() { // l'effondrement : son theme deux fois plus lent, sur la batterie la plus rapide
  const s = new Track(176, 64), k = 4, slow = TH.map(([t, d, p]) => [t * 2, d * 2, p]), C2 = TC.flatMap(c => [c, c]), O = '0 1 2 1 3 1 2 1 0 1 2 1 4 3 2 1', blast = { kick: ['9999999999999999', '9.99.99.99999999'], snare: '....9.......9...', hat: '7.7.7.7.7.7.7.7.', taiko: '9..6..6.9..6.6.6' };
  hit(s, 'gong', 0); hit(s, 'boom', 0); I.organ(s, 0, ['Dm', 'Eb', 'Dm', 'A'], k, 1.3); I.choir(s, 0, ['Dm', 'Eb', 'Dm', 'A'], k, 'a', 64, 1.2); ['Dm', 'Eb', 'Dm', 'A'].forEach((c, i) => I.braam(s, i * 4, c, k, 3.6, .9)); drums(s, 0, 4, { taiko: ['9.9.9...9.9.9.9.', '9999999999999999'], metal: '9...9...9...9...' }); rise(s, 16, 6);
  let b = 16; I.low(s, b, C2, k, 'XxxxXxxxXxxxXxxx', 1); I.spic(s, b, C2, k, O, 62, .85); I.lead(s, b, up(slow, 12), 'brass', k, 1.15); I.lead(s, b, slow, 'tromb', k, 1.1); I.lead(s, b, up(slow, 12), 'choir', k, 1.35); I.lead(s, b, up(slow, 12), 'organ', k, .8); I.organ(s, b, C2, k, .7); I.pad(s, b, C2, k, 57, .6); drums(s, b, 16, blast); for (let i = 0; i < 4; i++) hit(s, 'crash', b + i * 16);
  // les parois se rapprochent : les accords se resserrent
  b = 80; const w = ['Dm', 'Eb', 'E', 'F', 'Gb', 'G', 'Ab', 'A']; I.low(s, b, w, k, 'XX.XX.XX.XX.XXXX', 1); I.choir(s, b, w, k, 'e', 60, 1.1, 'XX.XX.XX'); I.spic(s, b, w, k, O, 60, 1); w.forEach((c, i) => i % 2 === 0 && I.braam(s, b + i * 4, c, k, 6.5, .7)); drums(s, b, 8, { kick: '99.99.99.99.9999', taiko: '99.99.99.99.9999', metal: '9...7...9...7...' }); rise(s, b + 32, 12, 1.3); roll(s, b + 24, 8);
  const go = (t, q) => { I.low(s, t, TC, q, 'XxxxXxxxXxxxXxxx', 1); I.spic(s, t, TC, q, O, 63, .9); I.organ(s, t, TC, q, .9); I.lead(s, t, up(TH, 12), 'brass', q, 1.15); I.lead(s, t, TH, 'tromb', q, 1.1); I.lead(s, t, up(TH, 12), 'choir', q, 1.3); I.lead(s, t, up(TH, 24), 'str', q, .9); I.arp(s, t, TC, q, 'bell', 78, '0 2 4 2 3 2 4 2', .8); drums(s, t, 8, blast); hit(s, 'crash', t); hit(s, 'crash', t + 16); };
  go(112, k); hit(s, 'boom', 144); go(144, k + 2);
  // tous les themes des boss en une fois, un par mesure double, tandis que le sien continue
  b = 176; const cc = ['Dm', 'Dm', 'Gm', 'G', 'Dm', 'Bb', 'Gm', 'A']; I.low(s, b, cc, k, 'XxxXxxXxXxxXxxXx', 1); I.spic(s, b, cc, k, O, 62, .8); I.organ(s, b, cc, k, .8); [[0, 'tromb', 0], [1, 'edge', 12], [4, 'tromb', 0], [5, 'choir', 12]].forEach(([i, n, u], j) => { I.lead(s, b + j * 8, up(QUOTE[i][0], u), n, k, 1.3); I.lead(s, b + j * 8, up(QUOTE[i][0], 12), 'brass', k, .9); }); [2, 3].forEach((i, j) => I.lead(s, b + 8 + j * 16, QUOTE[i][0], 'bell', k, 1.2)); I.lead(s, b, slow.filter(n => n[0] < 32), 'men', k + 12, 1.1); drums(s, b, 8, blast); hit(s, 'crash', b); hit(s, 'crash', b + 16);
  b = 208; I.pad(s, b, BC, k, 55, 1); I.low(s, b, BC, k, 'XxxxXxxxXxxxXxxx', .9); I.organ(s, b, BC, k, 1); I.lead(s, b, TB, 'choir', k, 1.35); I.lead(s, b, TB, 'str', k, 1.2); I.lead(s, b, up(TB, -12), 'brass', k, 1.1); I.arp(s, b, BC, k, 'bell', 76, '0 2 4 3 1 2 4 2', 1); drums(s, b, 8, { ...blast, snare: '........9.......' }); hit(s, 'gong', b, .8); hit(s, 'crash', b + 16);
  b = 240; const z = ['Bb', 'Gm', 'A', 'A']; z.forEach((c, i) => I.braam(s, b + i * 4, c, k, 3.5, .9)); I.choir(s, b, z, k, 'a', 62, 1.2, 'X.X.X.X.'); I.spic(s, b, z, k, O, 64, 1); drums(s, b, 4, { kick: '9999999999999999', taiko: '9.9.9.9.9.9.9999' }); roll(s, b + 8, 8); rise(s, b + 16, 8, 1.2);
  return [s, -11.8];
}

// ------------------------------------------------------------------ deuxieme vie
const TD = mel('D4:3 A3:1 | Bb3:2 A3:1 G3:1 | Eb4:1.5 D4:.5 Bb3:1 A3:1 | G3:4 | D4:3 A3:1 | F4:2 Eb4:1 D4:1 | Eb4:1 D4:1 C4:1 Bb3:1 | A3:4'), DC = ['Dm', 'Bb', 'Eb', 'Gm', 'Dm', 'Bb', 'Eb', 'A'];
function phase4() { // une procession qui devient une charge
  const s = new Track(138, 60), k = -2, O = '0 1 2 1 0 1 3 1 0 1 2 1 4 3 1 0', knell = (b, n, g = 1) => { for (let i = 0; i < n; i++) { I.lead(s, b + i * 4, mel('D3:4'), 'bell', k, 1.5 * g); I.lead(s, b + i * 4, mel('D4:4'), 'bell', k, .7 * g); } };
  // le glas, sous la terre
  hit(s, 'gong', 0); hit(s, 'boom', 0); knell(0, 6); I.choir(s, 0, ['Dm', 'Eb', 'Dm', 'Eb', 'Gm', 'A'], k, 'u', 53, 1.2); I.pad(s, 8, ['Dm', 'Eb', 'Gm', 'A'], k, 50, .8); drums(s, 0, 6, { kick: ['9.6.............', '9.6.............'], tick: '4...4...4...4...' }); drums(s, 16, 2, { taiko: ['9.....6.9..6..6.', '9.6.9.6.9.6.9999'] }); rise(s, 24, 8);
  // son theme, a l'envers
  let b = 24; hit(s, 'crash', b); I.low(s, b, DC, k, 'X..x..X...x.X...', 1); I.spic(s, b, DC, k, O, 55, .8); I.lead(s, b, TD, 'tromb', k, 1.2); I.lead(s, b, TD, 'men', k + 12, 1.1); knell(b, 8, .7); drums(s, b, 8, { taiko: ['9..6..9...6.9...', '9..6..9...6.9.66'], metal: ['....7.......7...', '....7.......7.5.'], kick: '9.....9.....9...' }); rise(s, b + 32, 4);
  b = 56; hit(s, 'crash', b); hit(s, 'boom', b); I.low(s, b, DC, k, 'X.xX.xX.X.xX.xXx', 1); I.spic(s, b, DC, k, O, 60, .9); I.lead(s, b, up(TD, 12), 'brass', k, 1.1); I.lead(s, b, TD, 'tromb', k, 1); I.lead(s, b, up(TD, 12), 'choir', k, 1.25); I.organ(s, b, DC, k, .8); knell(b, 8, .6); drums(s, b, 8, { kick: ['9..9..9...9.9...', '9..9..9...9.9.99'], snare: ['........9.......', '........9.....67'], taiko: '9..6..6.9..6.6.6', hat: '6.4.6.4.6.4.6.4.' }); hit(s, 'crash', b + 16, .8); rise(s, b + 32, 4);
  // les six, casses : chacun ne retrouve que le debut de son theme
  b = 88; [0, 1, 2, 3, 4, 5].forEach(i => { const [m, c] = QUOTE[i], t = b + i * 8, part = m.filter(n => n[0] < 4), low = part[0][2] < 67 ? 0 : -12; hit(s, 'boom', t, .7); I.low(s, t, c, k, 'X...x.X...x.X...', .9); I.lead(s, t, up(part, low + 12), 'box', k, 1.3); I.lead(s, t, up(part, low), 'tromb', k, .9); I.lead(s, t + 4, up(part, low - 1), 'men', k + 12, 1); I.lead(s, t + 4, up(part, low + 11), 'box', k, .8); I.choir(s, t, c, k, 'u', 53, .9); drums(s, t, 2, { kick: '9.....9.9.....9.', metal: '7...7..7..7...7.', tick: '6..6..6..6..6..6' }); knell(t, 1, .9); });
  // respiration : la chambre vide
  b = 136; I.pad(s, b, ['Gm', 'Dm', 'Eb', 'A'], k, 50, 1); I.lead(s, b, TH.filter(n => n[0] < 16), 'box', k + 12, 1.2); I.choir(s, b, ['Gm', 'Dm', 'Eb', 'A'], k, 'o', 55, .9); drums(s, b, 4, { kick: '9.6.............' }); knell(b, 4, .8); roll(s, b + 8, 8); rise(s, b + 16, 10, 1.3); drums(s, b + 12, 1, { taiko: '9.9.9.9.99999999' });
  // tout se releve
  b = 152; const go = (t, q) => { hit(s, 'crash', t); I.low(s, t, DC, q, 'XxxXxxXxXxxXxxXx', 1); I.spic(s, t, DC, q, O, 62, .95); I.organ(s, t, DC, q, .9); I.lead(s, t, up(TD, 12), 'brass', q, 1.15); I.lead(s, t, TD, 'tromb', q, 1.1); I.lead(s, t, up(TD, 24), 'str', q, .9); I.lead(s, t, up(TD, 12), 'choir', q, 1.35); I.lead(s, t, up(TH, 12), 'edge', q, .5); knell(t, 8, .7); drums(s, t, 8, { kick: ['9.99.99.9.99.99.', '9.99.99.9.999999'], snare: '....9.......9...', taiko: '9..6..6.9..6.6.6', hat: '7.7.7.7.7.7.7.7.' }); hit(s, 'crash', t + 16, .8); };
  go(b, k); go(184, k + 1);
  b = 216; const z = ['Dm', 'Eb', 'Dm', 'Eb', 'Gm', 'A']; z.forEach((c, i) => I.braam(s, b + i * 4, c, k, 3.5, .9)); I.choir(s, b, z, k, 'a', 57, 1.1, 'X...X.X.'); I.spic(s, b, z, k, O, 58, .9); drums(s, b, 6, { taiko: ['9..9..9.9..9..9.', '9..9..9.9.9.9999'], kick: '9.......9.......' }); knell(b, 6, .8); rise(s, b + 24, 6);
  return [s, -12.2];
}
function phase5() { // le dernier echo : les deux themes l'un contre l'autre, l'un monte, l'autre descend
  const s = new Track(184, 68), k = 0, O = '0 1 2 3 2 1 2 1 0 1 2 3 4 3 2 1', blast = { kick: ['9999999999999999', '99.99.99.9999999'], snare: '....9.......9...', hat: '7.7.7.7.7.7.7.7.', taiko: '9..9..6.9..9.6.6' }, slow = TD.map(([t, d, p]) => [t * 2, d * 2, p]), C2 = DC.flatMap(c => [c, c]);
  hit(s, 'gong', 0); hit(s, 'boom', 0); ['Dm', 'Eb', 'Dm', 'Eb'].forEach((c, i) => I.braam(s, i * 4, c, k, 3.6, 1)); I.choir(s, 0, ['Dm', 'Eb', 'Dm', 'Eb'], k, 'a', 62, 1.2, 'X.X.X.X.'); I.organ(s, 0, ['Dm', 'Eb', 'Dm', 'Eb'], k, 1.2); drums(s, 0, 4, { taiko: ['9.9.9.9.9.9.9.9.', '9999999999999999'], metal: '9...9...9...9...' }); for (let i = 0; i < 4; i++) I.lead(s, i * 4, mel('D3:4'), 'bell', k, 1.6); rise(s, 16, 6);
  let b = 16; I.low(s, b, C2, k, 'XxxxXxxxXxxxXxxx', 1); I.spic(s, b, C2, k, O, 60, .9); I.organ(s, b, C2, k, .8); I.lead(s, b, up(slow, 12), 'brass', k, 1.2); I.lead(s, b, slow, 'tromb', k, 1.15); I.lead(s, b, up(slow, 12), 'choir', k, 1.4); I.lead(s, b, up(TH, 12), 'edge', k, .75); I.lead(s, b + 32, up(TH, 24), 'str', k, .9); drums(s, b, 16, blast); for (let i = 0; i < 4; i++) hit(s, 'crash', b + i * 16);
  // les cadavres reviennent deux par deux
  b = 80; [[0, 1], [4, 2], [3, 5], [1, 4]].forEach(([x, y], i) => { const t = b + i * 8, c = QUOTE[x][1], h = QUOTE[y][0], u = h[0][2] < 67 ? 12 : 0; I.low(s, t, c, k, 'XxXxXxXxXxXxXxXx', 1); I.spic(s, t, c, k, O, 60, .9); I.lead(s, t, up(QUOTE[x][0], QUOTE[x][0][0][2] < 67 ? 0 : -12), 'tromb', k, 1.3); I.lead(s, t, up(h, u), 'choir', k, 1.2); I.lead(s, t, up(h, u), 'edge', k, 1); I.lead(s, t, up(h, u), 'bell', k, .9); drums(s, t, 2, { ...blast, metal: '9..7..9..7..9.7.' }); hit(s, 'crash', t, .8); });
  b = 112; I.pad(s, b, BC, k, 55, 1); I.low(s, b, BC, k, 'X..xX..xX..xX.xx', .9); I.organ(s, b, BC, k, 1); I.lead(s, b, TB, 'choir', k, 1.4); I.lead(s, b, TB, 'str', k, 1.3); I.lead(s, b, up(TB, -12), 'brass', k, 1.1); I.arp(s, b, BC, k, 'bell', 74, '0 2 4 3 1 2 4 2', 1.1); drums(s, b, 8, { kick: '9..9..9.9..9..9.', snare: '........9.......', taiko: '7..5..5.7..5.5.5', hat: '6.6.6.6.6.6.6.6.' }); hit(s, 'gong', b); rise(s, b + 32, 10, 1.3); roll(s, b + 24, 8);
  const go = (t, q) => { I.low(s, t, TC, q, 'XxxxXxxxXxxxXxxx', 1); I.spic(s, t, TC, q, O, 63, 1); I.organ(s, t, TC, q, 1); I.lead(s, t, up(TH, 12), 'brass', q, 1.2); I.lead(s, t, TH, 'tromb', q, 1.15); I.lead(s, t, up(TH, 12), 'choir', q, 1.4); I.lead(s, t, up(TH, 24), 'str', q, 1); I.lead(s, t, TH, 'men', q + 12, .9); I.arp(s, t, TC, q, 'bell', 78, '0 2 4 2 3 2 4 2', .9); drums(s, t, 8, blast); hit(s, 'crash', t); hit(s, 'crash', t + 16); };
  go(144, k); hit(s, 'boom', 176); go(176, k + 1); hit(s, 'boom', 208); go(208, k + 3);
  b = 240; const z = ['Bb', 'C', 'Dm', 'Dm', 'Bb', 'Gm', 'A', 'A']; z.forEach((c, i) => i % 2 === 0 && I.braam(s, b + i * 4, c, k, 7, .8)); I.low(s, b, z, k, 'XxXxXxXxXxXxXxXx', .9); I.choir(s, b, z, k, 'a', 62, 1.2, 'X.X.X.X.'); I.spic(s, b, z, k, O, 63, 1); I.lead(s, b, mel('D5:4 | E5:4 | F5:2 A5:2 | D6:4 | D6:2 Bb5:2 | G5:2 Bb5:2 | A5:4 | C#5:4'), 'brass', k, 1.1); I.lead(s, b, mel('D5:4 | E5:4 | F5:2 A5:2 | D6:4 | D6:2 Bb5:2 | G5:2 Bb5:2 | A5:4 | C#5:4'), 'str', k, 1.1); drums(s, b, 8, { ...blast, taiko: ['9.6.9.6.9.6.9.6.', '9.6.9.6.9.6.9999'] }); hit(s, 'crash', b); hit(s, 'crash', b + 16); roll(s, b + 24, 8); rise(s, b + 32, 8);
  return [s, -11.6];
}

// ------------------------------------------------------------------ troisieme vie
function phase6() { // il les a tous avales : son theme est ecrase dans le grave, et les six se debattent dessus, l'un apres l'autre, sans jamais finir leur phrase
  const s = new Track(168, 72), k = -3, O = '0 1 0 2 0 1 0 3 0 1 0 2 4 3 2 1', stomp = { kick: ['9..99...9..99.9.', '9..99...9.99.999'], taiko: ['9..9..9.9..9..9.', '9..9..9.9.9.9999'], snare: '........9.......', metal: '9.....7...9.....' }, blast = { kick: ['99.99.9999.99.99', '9999999999999999'], snare: '....9.......9...', hat: '7.7.7.7.7.7.7.7.', taiko: '9..9..6.9..9.6.6' }, slow = TH.map(([t, d, p]) => [t * 2, d * 2, p]), C2 = TC.flatMap(c => [c, c]);
  // la machoire se referme
  hit(s, 'gong', 0); hit(s, 'boom', 0); hit(s, 'boom', 2, .8); ['Dm', 'Dm', 'Eb', 'Ab'].forEach((c, i) => { I.braam(s, i * 4, c, k, 1.7, 1.1); I.braam(s, i * 4 + 2, c, k, 1.7, .9); }); I.choir(s, 0, ['Dm', 'Dm', 'Eb', 'Ab'], k, 'a', 57, 1.3, 'X...X...'); drums(s, 0, 4, { taiko: ['9...9...9...9...', '9.9.9.9.99999999'], metal: '9...9...9...9...' }); rise(s, 16, 6, 1.2);
  // il marche
  let b = 16; hit(s, 'crash', b); I.low(s, b, C2.slice(0, 8), k, 'X..XX...X..XX.X.', 1.1); I.spic(s, b, C2.slice(0, 8), k, O, 55, .8); I.lead(s, b, slow.filter(n => n[0] < 32), 'tromb', k, 1.3); I.lead(s, b, slow.filter(n => n[0] < 32), 'men', k + 12, 1.3); drums(s, b, 8, stomp); for (let i = 0; i < 8; i += 2) I.lead(s, b + i * 4, mel('D3:4'), 'bell', k, 1.3); rise(s, b + 32, 4);
  b = 48; hit(s, 'crash', b); hit(s, 'boom', b); I.low(s, b, C2.slice(8), k, 'X.xXX.x.X.xXX.xX', 1.1); I.spic(s, b, C2.slice(8), k, O, 60, .9); I.organ(s, b, C2.slice(8), k, 1); I.lead(s, b, slow.filter(n => n[0] >= 32).map(([t, d, p]) => [t - 32, d, p + 12]), 'brass', k, 1.2); I.lead(s, b, slow.filter(n => n[0] >= 32).map(([t, d, p]) => [t - 32, d, p]), 'tromb', k, 1.2); I.lead(s, b, slow.filter(n => n[0] >= 32).map(([t, d, p]) => [t - 32, d, p + 12]), 'choir', k, 1.4); drums(s, b, 8, { ...stomp, snare: ['....9.......9...', '....9.......9.67'] }); rise(s, b + 32, 6);
  // les six, coupes net : chacun commence son theme, il l'ecrase d'un coup
  b = 80; [0, 1, 2, 3, 4, 5].forEach(i => { const [m, c] = QUOTE[i], t = b + i * 8, part = m.filter(n => n[0] < 5), u = part[0][2] < 67 ? 12 : 0; I.low(s, t, c, k, 'XxXxXxXxXxXx....', 1); I.lead(s, t, up(part, u), ['edge', 'edge', 'box', 'str', 'organ', 'choir'][i], k, 1.5); I.lead(s, t, up(part, u), 'choir', k, 1); I.lead(s, t, up(part, u - 12), 'brass', k, .9); I.spic(s, t, c.slice(0, 1), k, O, 62, .9); drums(s, t, 1, blast); I.braam(s, t + 5, 'Dm', k, 2.6, 1.2); I.lead(s, t + 5, mel('D3:2'), 'men', k + 12, 1.6); hit(s, 'gong', t + 5, .9); hit(s, 'crash', t, .7); drums(s, t + 4, 1, { taiko: '....9..9..9.9999' }); });
  // le ventre : ils chantent dedans
  b = 128; I.pad(s, b, ['Gm', 'Dm', 'Eb', 'A'], k, 50, 1); I.choir(s, b, ['Gm', 'Dm', 'Eb', 'A'], k, 'u', 57, 1.3); [0, 2, 3, 5].forEach((i, j) => I.lead(s, b + j * 4, up(QUOTE[i][0].filter(n => n[0] < 4), 0), 'box', k + 12, 1.1)); drums(s, b, 4, { kick: '9.6.....9.6.....', tick: '5...5...5...5...' }); hit(s, 'gong', b, .7); roll(s, b + 8, 8); rise(s, b + 16, 10, 1.4); drums(s, b + 12, 1, { taiko: '9.9.9.9.99999999' });
  // tout a la fois
  const go = (t, q) => { hit(s, 'boom', t); hit(s, 'crash', t); I.low(s, t, TC, q, 'XxxXXxxXXxxXXxXx', 1.1); I.spic(s, t, TC, q, O, 62, .95); I.organ(s, t, TC, q, 1); I.lead(s, t, up(TH, 12), 'brass', q, 1.25); I.lead(s, t, TH, 'tromb', q, 1.2); I.lead(s, t, up(TH, 12), 'choir', q, 1.45); I.lead(s, t, TH, 'men', q + 12, 1); I.lead(s, t, TD, 'edge', q + 12, .7); I.lead(s, t, up(TH, 24), 'str', q, .9); drums(s, t, 8, { ...blast, metal: '9..7..9..7..9.7.' }); hit(s, 'crash', t + 16); };
  go(144, k); go(176, k + 2);
  b = 208; [[0, 1, 2], [3, 4, 5]].forEach((g, j) => { const t = b + j * 8, c = QUOTE[g[0]][1]; I.low(s, t, c, k + 2, 'XxXxXxXxXxXxXxXx', 1); g.forEach((i, n) => { const m = QUOTE[i][0], u = m[0][2] < 67 ? 12 : 0; I.lead(s, t, up(m, u), ['edge', 'choir', 'bell'][n], k + 2, 1.2); }); I.lead(s, t, QUOTE[g[0]][0], 'tromb', k + 2, 1.2); drums(s, t, 2, blast); hit(s, 'crash', t); });
  go(224, k + 4);
  b = 256; const z = ['Dm', 'Eb', 'Dm', 'Eb', 'Gm', 'Ab', 'A', 'A']; z.forEach((c, i) => I.braam(s, b + i * 4, c, k, 3.4, 1)); I.choir(s, b, z, k, 'a', 57, 1.3, 'X.X.X.X.'); I.spic(s, b, z, k, O, 58, 1); I.low(s, b, z, k, 'X..XX...X..XX.X.', 1); drums(s, b, 8, { ...stomp, taiko: ['9.9.9.6.9.9.9.99', '9.9.9.6.99999999'] }); roll(s, b + 24, 8); rise(s, b + 32, 8, 1.2);
  return [s, -11.6];
}

// ------------------------------------------------------------------ mixage : [niveau vise en dB quand le pupitre joue, envoi reverb, coupe-bas, coupe-haut]
const MIX = { low: [-14.5, .05, 34, 6000], sub: [-14.5, 0, 24, 170], str: [-15.5, .34, 150, 14000], brs: [-14.5, .26, 80, 11000], cho: [-14.5, .42, 110, 13000], bel: [-20, .5, 300, 15000], org: [-20.5, .34, 60, 11000], syn: [-19, .2, 150, 11000], brm: [-18, .22, 34, 6000], drm: [-12.5, .11, 28, 16000], cym: [-19.5, .25, 60, 17000], fx: [-26, .3, 200, 15000] };
const DUCK = { low: .55, sub: .6, brm: .35, str: .2, cho: .15, org: .3, brs: .12 };
function mix(s, lufs) {
  const L = s.L, dry = [new Float32Array(L), new Float32Array(L)], wet = new Float32Array(L), duck = new Float32Array(L).fill(1);
  for (const k of s.kicks) { const i0 = Math.round(k * s.b * SR); for (let n = 0; n < .2 * SR; n++) { const i = (i0 + n) % L, d = Math.exp(-n / SR / .07) * Math.min(1, n / 60); duck[i] = Math.min(duck[i], 1 - d); } }
  for (const [n, B] of Object.entries(s.bus)) { const [lv, rv, lo, hi] = MIX[n], dk = DUCK[n] || 0, a = 1 - Math.exp(-TAU * lo / SR), c = 1 - Math.exp(-TAU * hi / SR); let e = 0; const bl = 8820, E = []; for (let i = 0; i + bl <= L; i += bl) { let q = 0; for (let j = i; j < i + bl; j += 3) q += B[0][j] ** 2 + B[1][j] ** 2; E.push(q * 1.5 / bl); } const top = Math.max(...E), on = E.filter(q => q > top * .02), g = 10 ** (lv / 20) / Math.sqrt(on.reduce((p, q) => p + q, 0) / on.length); /* mesure seulement quand il joue */ for (let ch = 0; ch < 2; ch++) { let l = 0, l2 = 0, h = 0; const x = B[ch]; for (let i = L - 20000; i < L; i++) { l += (x[i] - l) * a; l2 += (x[i] - l - l2) * a; } for (let i = 0; i < L; i++) { l += (x[i] - l) * a; const u = x[i] - l; l2 += (u - l2) * a; h += (u - l2 - h) * c; const y = h * g * (1 - dk * (1 - duck[i])); dry[ch][i] += y; wet[i] += y * rv; e += y * y; } } s.info = { ...s.info, [n]: +(10 * Math.log10(e / L / 2 + 1e-9)).toFixed(1) }; }
  // reverberation : seize retards croises, deux tours de boucle pour que la fin sonne dans le debut
  const T = [1433, 1601, 1867, 2053, 2251, 2399, 2617, 2797, 2999, 3209, 3407, 3617, 3821, 4027, 4259, 4513], N = T.length, buf = T.map(t => new Float32Array(t)), p = new Int32Array(N), lp = new Float32Array(N), gn = T.map(t => 10 ** (-3 * t / SR / 2.7)), v = new Float32Array(N), pre = Math.round(.022 * SR);
  let hpL = 0; for (let turn = 0; turn < 2; turn++) for (let i = 0; i < L; i++) { let sm = 0; for (let j = 0; j < N; j++) { const o = buf[j][p[j]]; lp[j] += (o - lp[j]) * .42; v[j] = lp[j] * gn[j]; sm += v[j]; } sm *= 2 / N; const w = wet[(i - pre + L) % L]; hpL += (w - hpL) * .022; const q = w - hpL; let l = 0, r = 0; for (let j = 0; j < N; j++) { buf[j][p[j]] = q * (j & 1 ? -1 : 1) + v[j] - sm; if (++p[j] === T[j]) p[j] = 0; if (j & 1) r += v[j] * (j & 2 ? 1 : -1); else l += v[j] * (j & 2 ? 1 : -1); } if (turn) { dry[0][i] += l * .55; dry[1][i] += r * .55; } }
  // compression douce, brillance, volume, limiteur
  const e2 = new Float32Array(L); let ev = 0; for (let t = 0; t < 2; t++) for (let i = 0; i < L; i++) { const m = (dry[0][i] ** 2 + dry[1][i] ** 2) / 2; ev += (m - ev) * (m > ev ? .0016 : .00016); e2[i] = ev; } let avg = 0; for (let i = 0; i < L; i++) avg += e2[i] / L; for (let i = 0; i < L; i++) { const g = (Math.max(e2[i], avg * .5) / avg) ** -.22; dry[0][i] *= g; dry[1][i] *= g; }
  for (const x of dry) { let l = 0, m = 0; for (let i = 0; i < L; i++) { l += (x[i] - l) * .28; m += (x[i] - m) * .55; x[i] += (x[i] - l) * .75 + (x[i] - m) * 1.6; } }
  const loud = () => { let z = 0; for (const x of dry) { let x1 = 0, x2 = 0, y1 = 0, y2 = 0, a1 = 0, a2 = 0, b1 = 0, b2 = 0; for (let i = 0; i < L; i++) { const y = 1.53512485958697 * x[i] - 2.69169618940638 * x1 + 1.19839281085285 * x2 + 1.69065929318241 * y1 - .73248077421585 * y2; x2 = x1; x1 = x[i]; y2 = y1; y1 = y; const w = y - 2 * a1 + a2 + 1.99004745483398 * b1 - .99007225036621 * b2; a2 = a1; a1 = y; b2 = b1; b1 = w; z += w * w; } } return -.691 + 10 * Math.log10(z / L); };
  for (let pass = 0; pass < 3; pass++) { const g = 10 ** ((lufs - loud()) / 20); for (const x of dry) for (let i = 0; i < L; i++) x[i] *= g; const W = 220, pk = new Float32Array(L), ga = new Float32Array(L); for (let i = 0; i < L; i++) pk[i] = Math.min(1, .90 / Math.max(1e-6, Math.abs(dry[0][i]), Math.abs(dry[1][i]))); let cur = 1; for (let t = 0; t < 2; t++) for (let i = L - 1; i >= 0; i--) { cur = Math.min(pk[i], cur + (1 - cur) / W + 1e-6); ga[i] = cur; } cur = 1; for (let t = 0; t < 2; t++) for (let i = 0; i < L; i++) { cur = Math.min(ga[i], cur + (1 - cur) * .00035); ga[i] = cur; } for (const x of dry) for (let i = 0; i < L; i++) x[i] *= ga[i]; }
  return dry;
}
function save(name, y) { const n = y[0].length, b = Buffer.alloc(44 + n * 4); b.write('RIFF', 0); b.writeUInt32LE(36 + n * 4, 4); b.write('WAVEfmt ', 8); b.writeUInt32LE(16, 16); b.writeUInt16LE(1, 20); b.writeUInt16LE(2, 22); b.writeUInt32LE(SR, 24); b.writeUInt32LE(SR * 4, 28); b.writeUInt16LE(4, 32); b.writeUInt16LE(16, 34); b.write('data', 36); b.writeUInt32LE(n * 4, 40); for (let i = 0; i < n; i++) { b.writeInt16LE(Math.round(clamp(y[0][i], -1, 1) * 32700), 44 + i * 4); b.writeInt16LE(Math.round(clamp(y[1][i], -1, 1) * 32700), 46 + i * 4); }
  const w = path.join(os.tmpdir(), name + '.wav'), o = path.join(OUT, name + '.ogg'); fs.writeFileSync(w, b); execFileSync(FF, ['-y', '-v', 'error', '-i', w, '-map_metadata', '-1', '-c:a', 'vorbis', '-strict', '-2', '-q:a', '6', o]); console.log(name, (n / SR).toFixed(1) + ' s', (fs.statSync(o).size / 1024 | 0) + ' Ko'); }

if (require.main === module) {
  const what = process.argv[2] || 'phase1', make = { phase1, phase2, phase3, phase4, phase5, phase6 };
  if (make[what]) { const [s, l] = make[what](), y = mix(s, l); console.log(JSON.stringify(s.info)); save('ylem_' + what, y); }
  else { // disque : les trois morceaux, fondus l'un dans l'autre, a partir des .wav deja calcules
    const T = ['phase1', 'phase2', 'phase3'].map(n => { const b = fs.readFileSync(path.join(os.tmpdir(), `ylem_${n}.wav`)), N = (b.length - 44) / 4; return [0, 2].map(c => Float32Array.from({ length: N }, (_, i) => b.readInt16LE(44 + i * 4 + c) / 32768)); }), F = 3 * SR, total = T.reduce((a, t) => a + t[0].length, 0) + 5 * SR, y = [new Float32Array(total), new Float32Array(total)]; let at = 0;
    T.forEach((t, k) => { const N = t[0].length, tail = k < 2 ? F : 5 * SR; for (let c = 0; c < 2; c++) for (let i = 0; i < N + tail && at + i < total; i++) y[c][at + i] += t[c][i % N] * (i < N ? 1 : (1 - (i - N) / tail) ** 2) * (i < 400 && k ? i / 400 : 1); at += N; }); for (const x of y) for (let i = 0; i < x.length; i++) x[i] = Math.tanh(x[i] * .95); save('disc_ylem', y);
  }
}

module.exports = { Track, I, KIT, G, drums, hit, rise, roll, mel, up, mix, save, chord, root, voice, noise, filt, sweep, sum, strike, SR }; // musique_bakel.js reprend ces instruments
