// Cadre des infobulles : plaque d'acier use, tete sombre sous le nom, quatre rivets. `node tools/atelier/infobulles.js`
// Decoupe en neuf par le jeu : 100 x 100 points d'interface, dessines a quatre pixels par point. Le texte commence a 12 points du bord.
const fs = require('fs'), path = require('path');
const { Img, mix, mul, fbm, h2 } = require('./art.js');
const D = path.join(__dirname, '../../src/main/resources/assets/uranium/textures/gui/sprites/tooltip/'), K = 4, N = 100 * K, R = 7 * K; // R : bord exterieur du cadre
fs.mkdirSync(D, { recursive: true });

for (const head of [true, false]) {
  const top = head ? 24 : 13, name = head ? 'steel' : 'steel_line', back = new Img(N, N), rim = new Img(N, N);
  const out = (x, y) => Math.min(x - R, y - R, N - 1 - R - x, N - 1 - R - y); // distance au bord du cadre
  for (let y = 0; y < N; y++) for (let x = 0; x < N; x++) {
    const d = out(x, y), cx = Math.min(x - R, N - 1 - R - x), cy = Math.min(y - R, N - 1 - R - y);
    if (d < 0 || cx + cy < 6) { const s = 6 - cx - cy; if (d >= -4 && s < 10) back.set(x, y, [0, 0, 0], 90); continue; } // coins coupes, ombre courte
    back.set(x, y, mul([15, 18, 23], .92 + .16 * h2(x >> 2, y >> 2, 3)), 246);
    const w = 3 * K, rust = fbm(x / 23, y / 23, 9), grain = .9 + .2 * fbm(x / 7, y / 40, 5);
    if (d < 2 || cx + cy < 8) rim.set(x, y, [6, 8, 11], 255);
    else if (d < w) { // acier : arete claire en haut et a gauche, ombre dessous, rouille par taches
      const lit = (d < 5 ? (d === y - R ? 1.45 : d === x - R ? 1.2 : d === N - 1 - R - x ? .9 : .75) : d > w - 3 ? .62 : 1) * grain;
      rim.set(x, y, mul(rust > .64 ? mix([64, 73, 84], [110, 66, 42], Math.min(1, (rust - .64) * 9)) : [64, 73, 84], lit), 255);
    } else if (d < w + 2) rim.set(x, y, [5, 7, 10], 255);
    else if (head && y < 22 * K) rim.set(x, y, [70, 82, 96], 46);            // tete, derriere le nom
    else if (head && y < 22 * K + 2) rim.set(x, y, [96, 108, 122], 210);
    else if (head && y < 22 * K + 4) rim.set(x, y, [4, 6, 9], 200);
  }
  for (const [sx, sy] of [[0, 0], [1, 0], [0, 1], [1, 1]]) { // equerres et rivets
    const X = v => sx ? N - 1 - v : v, Y = v => sy ? N - 1 - v : v;
    for (let v = 0; v < 5 * K; v++) for (let u = 0; u < 5 * K; u++) {
      const x = R + u, y = R + v; if (u + v < 8 || u + v > 7 * K) continue;
      const e = u + v > 7 * K - 3 || u + v < 11, r = Math.hypot(u - 2 * K - .5, v - 2 * K - .5);
      let c = mul([88, 98, 110], (e ? .5 : 1.02) * (.92 + .16 * h2(u >> 1, v >> 1, 7)));
      if (r < 5) c = r > 4 ? [16, 19, 24] : mul([168, 178, 188], 1.05 - .1 * (sx ? 2 * K - u : u - 2 * K) - .12 * (sy ? 2 * K - v : v - 2 * K) * .8);
      rim.set(X(x), Y(y), c.map(q => Math.max(0, Math.min(255, q))), 255);
    }
  }
  const meta = b => JSON.stringify({ gui: { scaling: { type: 'nine_slice', width: 100, height: 100, border: b } } }, null, 2);
  back.save(`${D}${name}_background.png`); fs.writeFileSync(`${D}${name}_background.png.mcmeta`, meta(13));
  rim.save(`${D}${name}_frame.png`); fs.writeFileSync(`${D}${name}_frame.png.mcmeta`, meta({ left: 13, top, right: 13, bottom: 13 }));
}
