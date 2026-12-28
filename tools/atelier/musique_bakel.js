// Musique de Bakel, le Colosse de plastique : une usine qui marche au pas. Memes instruments que musique_ylem.js, entierement synthetises.
// node tools/atelier/musique_bakel.js phase1|phase2|phase3|disque [ffmpeg]   (disque : les trois a la suite, apres les avoir calculees)
// Mi phrygien, 116 puis 132 puis 150 a la noire. La presse frappe le 1, le verin souffle le 3, la bande transporteuse tourne en doubles croches.
const fs = require('fs'), os = require('os'), path = require('path'), M = require('./musique_ylem.js'), { Track, I, KIT, G, drums, hit, rise, roll, mel, up, mix, save, noise, filt, sweep, sum, strike, SR } = M;
// ------------------------------------------------------------------ l'atelier : presse, vapeur, cliquet, rebond de plastique
KIT.press = sum([sweep(95, 34, 9, .5, 1.6, 2.6), 1], [filt(noise(.5, .06), 1800), 1.6], [strike(1, [[212, .5, .5], [331, .4, .42], [507, .35, .3], [803, .25, .22], [1290, .2, .12]], 1.4), .7]); G.press = .85;
{ const n = Math.round(.42 * SR), w = filt(filt(noise(.42, .16), 2600, 1), 9500); KIT.steam = w.map((v, i) => v * Math.min(1, i / 900) * (1 - i / n)); } G.steam = .5;
KIT.ratchet = sum([strike(1, [[1780, .6, .03], [2640, .5, .022], [4100, .3, .012]], .12), 1], [filt(noise(.02, .003), 4000, 1), .5]); G.ratchet = .22;
KIT.pop = sweep(190, 520, -7, .05, .16, 1.2); G.pop = .34; // une bulle qui creve
const E = 2; // les accords sont ecrits en re : + 2 = mi
// Le theme : une montee d'ecolier (un jouet), que la seconde mineure tord a chaque fois
const TH = mel('D4:1 F4:1 A4:1.5 Bb4:.5 | A4:2 G4:1 Eb4:1 | D4:1 F4:1 A4:1 D5:1 | Eb5:3 D5:1 | C5:1 Bb4:1 A4:1.5 G4:.5 | F4:2 G4:1 A4:1 | Bb4:1 A4:1 Eb4:1 F4:1 | D4:4'), TC = ['Dm', 'Eb', 'Dm', 'Eb', 'Cm', 'Dm', 'Gm', 'Dm'];
const B = mel('A4:3 G4:1 | Bb4:3 A4:1 | C5:2 Bb4:1 A4:1 | G4:2 Eb4:2 | A4:3 Bb4:1 | D5:2 Eb5:2 | F5:2 Eb5:1 D5:1 | Eb5:4'), BC = ['Dm', 'Gm', 'Cm', 'Eb', 'Dm', 'Bb', 'Gm', 'Eb'];
const plant = { press: '9.......5.......', steam: '....7.......6...', ratchet: '7.4.5.4.7.4.5.44', pop: '..........5..4..' };

function phase1() {
  const s = new Track(116, 40), O = '0 0 2 0 1 0 2 0 0 0 3 0 2 0 1 0';
  hit(s, 'boom', 0); drums(s, 0, 4, plant); I.low(s, 0, ['Dm', 'Dm', 'Eb', 'Dm'], E, 'X..X..X.X..X..x.', .9); I.arp(s, 0, ['Dm', 'Dm', 'Eb', 'Dm'], E, 'box', 72, '0 . 2 . 3 . 2 .', .7); rise(s, 16, 4);
  let b = 16; I.low(s, b, TC, E, 'X..X..X.X..X..x.', .95); I.lead(s, b, up(TH, 12), 'box', E, 1.3); I.lead(s, b, TH, 'tromb', E, .8); drums(s, b, 8, { ...plant, kick: '9.......9.......' }); hit(s, 'crash', b, .7);
  b = 48; I.low(s, b, TC, E, 'X.xX.xX.X.xX.xXx', 1); I.spic(s, b, TC, E, O, 57, .9); I.lead(s, b, TH, 'tromb', E, 1.1); I.lead(s, b, up(TH, 12), 'brass', E, .9); I.lead(s, b, TH, 'men', E + 12, .7); drums(s, b, 8, { ...plant, kick: '9..6..9.9..6..9.', snare: '....9.......9...', taiko: '9..5..6.9..5.66.' }); hit(s, 'crash', b); hit(s, 'crash', b + 16, .7); rise(s, b + 32, 4);
  b = 80; I.pad(s, b, BC, E, 53, 1); I.low(s, b, BC, E, 'X.......X..x....', .8); I.lead(s, b, B, 'str', E, 1.1); I.arp(s, b, BC, E, 'box', 72, '0 2 1 3 2 4 1 2', .9); I.choir(s, b, BC, E, 'u', 57, .7); drums(s, b, 8, { press: '9...............', ratchet: '7.4.5.4.7.4.5.4.', steam: '........6.......', pop: '..4.......5...4.' }); rise(s, b + 32, 8, 1.1); roll(s, b + 28, 4);
  b = 112; I.low(s, b, TC, E, 'XxxXxxXxXxxXxxXx', 1); I.spic(s, b, TC, E, O, 62, 1); I.organ(s, b, TC, E, .8); I.lead(s, b, up(TH, 12), 'brass', E, 1.1); I.lead(s, b, TH, 'tromb', E, 1.1); I.lead(s, b, up(TH, 12), 'choir', E, 1.1); I.lead(s, b, up(TH, 24), 'box', E, .9); drums(s, b, 8, { ...plant, kick: ['9..9..9...9.9...', '9..9..9...9.9.99'], snare: '....9.......9..6', taiko: '9..6..6.9..6.6.6', hat: '6.4.6.4.6.4.6.4.' }); hit(s, 'crash', b); hit(s, 'gong', b, .7); hit(s, 'crash', b + 16, .8);
  b = 144; ['Dm', 'Eb', 'Dm', 'Eb'].forEach((c, i) => I.braam(s, b + i * 4, c, E, 3.4, .8)); drums(s, b, 4, { press: '9...9...9...9.9.', steam: '..7...7...7...7.', ratchet: '7777777777777777' }); I.low(s, b, ['Dm', 'Eb', 'Dm', 'Eb'], E, 'X...X...X...X.X.', 1); rise(s, b + 16, 6);
  return [s, -12.6];
}
function phase2() {
  const s = new Track(132, 44), O = '0 1 2 1 3 1 2 1 0 1 2 1 4 3 2 1', K = { press: '9.......9.......', steam: '....6.......6...', kick: ['9..9..9.9..9.9..', '9..9..9.9..9.999'], snare: '....9.......9..5', hat: '7.5.7.5.7.5.7.5.', metal: '..5...6...5...6.' };
  hit(s, 'gong', 0); hit(s, 'boom', 0); ['Dm', 'Eb', 'Dm', 'Eb'].forEach((c, i) => I.braam(s, i * 4, c, E, 3.4, 1)); I.spic(s, 0, ['Dm', 'Eb', 'Dm', 'Eb'], E, O, 57, .8); drums(s, 0, 4, { press: '9...9...9.9.9...', taiko: ['9..6..6.9..6.6.6', '9..6..6.99999999'], ratchet: '7.7.7.7.7.7.7.7.' }); rise(s, 16, 4);
  const go = (b, k, big) => { I.low(s, b, TC, k, 'XxXxxXxxXxXxxXxx', 1); I.spic(s, b, TC, k, O, 62, .9); I.lead(s, b, TH, 'tromb', k, 1.15); I.lead(s, b, up(TH, 12), 'edge', k, .9); I.lead(s, b, up(TH, 12), 'brass', k, 1); if (big) { I.lead(s, b, up(TH, 12), 'choir', k, 1.2); I.organ(s, b, TC, k, .8); I.lead(s, b, up(TH, 24), 'str', k, .8); } drums(s, b, 8, { ...K, taiko: big ? '9..6..6.9..6.6.6' : '7.......7.......' }); hit(s, 'crash', b); hit(s, 'crash', b + 16, .8); };
  go(16, E); let b = 48; I.low(s, b, BC, E, 'X..X..X.X..X..X.', 1); I.pad(s, b, BC, E, 55, .9); I.lead(s, b, up(B, 12), 'str', E, 1.1); I.lead(s, b, B, 'men', E + 12, .9); I.arp(s, b, BC, E, 'bell', 74, '0 2 4 3 1 2 4 2', .9); drums(s, b, 8, { press: '9...............', kick: '9.....9...9.....', snare: '........9.......', ratchet: '6.4.6.4.6.4.6.4.' }); rise(s, b + 32, 8, 1.2); roll(s, b + 28, 4);
  go(80, E, 1); b = 112; const q = ['Dm', 'Eb', 'F', 'Gb', 'Gm', 'Ab', 'A', 'A']; I.low(s, b, q, E, 'XX.XX.XX.XX.XXXX', 1); I.choir(s, b, q, E, 'e', 60, 1, 'X.X.X.XX'); I.spic(s, b, q, E, O, 60, 1); drums(s, b, 8, { press: '9...9...9...9...', kick: '99.99.99.99.9999', metal: '9...7...9...7...', steam: '..6...6...6...6.' }); rise(s, b + 32, 10, 1.2); roll(s, b + 24, 8);
  go(144, E + 2, 1); return [s, -12];
}
function phase3() {
  const s = new Track(150, 48), O = '0 1 2 1 3 1 2 1 0 1 2 1 4 3 2 1', slow = TH.map(([t, d, p]) => [t * 2, d * 2, p]), C2 = TC.flatMap(c => [c, c]), Z = { press: '9.......9.......', kick: ['9.99.99.9.99.99.', '9.99.99.9.999999'], snare: '....9.......9...', hat: '7.7.7.7.7.7.7.7.', taiko: '9..6..6.9..6.6.6', ratchet: '..5...5...5...5.' };
  hit(s, 'gong', 0); hit(s, 'boom', 0); I.organ(s, 0, ['Dm', 'Eb', 'Dm', 'Eb'], E, 1.2); I.choir(s, 0, ['Dm', 'Eb', 'Dm', 'Eb'], E, 'a', 62, 1.2); ['Dm', 'Eb', 'Dm', 'Eb'].forEach((c, i) => I.braam(s, i * 4, c, E, 3.6, .9)); drums(s, 0, 4, { press: '9...9...9...9...', taiko: ['9.9.9...9.9.9.9.', '9999999999999999'] }); rise(s, 16, 6);
  let b = 16; I.low(s, b, C2, E, 'XxxXxxXxXxxXxxXx', 1); I.spic(s, b, C2, E, O, 62, .85); I.lead(s, b, up(slow, 12), 'brass', E, 1.15); I.lead(s, b, slow, 'tromb', E, 1.1); I.lead(s, b, up(slow, 12), 'choir', E, 1.3); I.organ(s, b, C2, E, .7); I.arp(s, b, C2, E, 'box', 76, '0 2 4 2 3 2 4 2', .7); drums(s, b, 16, Z); for (let i = 0; i < 4; i++) hit(s, 'crash', b + i * 16);
  b = 80; const w = ['Dm', 'Eb', 'E', 'F', 'Gb', 'G', 'Ab', 'A']; I.low(s, b, w, E, 'XX.XX.XX.XX.XXXX', 1); I.choir(s, b, w, E, 'e', 60, 1.1, 'XX.XX.XX'); I.spic(s, b, w, E, O, 60, 1); drums(s, b, 8, { press: '9...9...9...9...', kick: '99.99.99.99.9999', taiko: '99.99.99.99.9999', steam: '..7...7...7...7.' }); rise(s, b + 32, 12, 1.3); roll(s, b + 24, 8);
  for (const [t, k] of [[112, E + 1], [144, E + 3]]) { I.low(s, t, TC, k, 'XxxXxxXxXxxXxxXx', 1); I.spic(s, t, TC, k, O, 63, .9); I.organ(s, t, TC, k, .9); I.lead(s, t, up(TH, 12), 'brass', k, 1.15); I.lead(s, t, TH, 'tromb', k, 1.1); I.lead(s, t, up(TH, 12), 'choir', k, 1.3); I.lead(s, t, up(TH, 24), 'str', k, .9); drums(s, t, 8, Z); hit(s, 'crash', t); hit(s, 'crash', t + 16); }
  b = 176; ['Dm', 'Eb', 'Dm', 'Eb'].forEach((c, i) => I.braam(s, b + i * 4, c, E, 3.4, 1)); I.low(s, b, ['Dm', 'Eb', 'Dm', 'Eb'], E, 'X..XX...X..XX.X.', 1); drums(s, b, 4, { ...Z, press: '9...9...9.9.9.9.' }); roll(s, b + 12, 4); rise(s, b + 16, 8, 1.2);
  return [s, -11.8];
}
const what = process.argv[2] || 'phase1', make = { phase1, phase2, phase3 };
if (make[what]) { const [s, l] = make[what](), y = mix(s, l); console.log(JSON.stringify(s.info)); save('bakel_' + what, y); }
else { // disque : les trois morceaux, fondus l'un dans l'autre
  const T = ['phase1', 'phase2', 'phase3'].map(n => { const b = fs.readFileSync(path.join(os.tmpdir(), `bakel_${n}.wav`)), N = (b.length - 44) / 4; return [0, 2].map(c => Float32Array.from({ length: N }, (_, i) => b.readInt16LE(44 + i * 4 + c) / 32768)); }), F = 3 * SR, total = T.reduce((a, t) => a + t[0].length, 0) + 5 * SR, y = [new Float32Array(total), new Float32Array(total)]; let at = 0;
  T.forEach((t, k) => { const N = t[0].length, tail = k < 2 ? F : 5 * SR; for (let c = 0; c < 2; c++) for (let i = 0; i < N + tail && at + i < total; i++) y[c][at + i] += t[c][i % N] * (i < N ? 1 : (1 - (i - N) / tail) ** 2) * (i < 400 && k ? i / 400 : 1); at += N; }); for (const x of y) for (let i = 0; i < x.length; i++) x[i] = Math.tanh(x[i] * .95); save('disc_bakel', y);
}
