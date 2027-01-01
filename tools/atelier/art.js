// Atelier de textures du mod : PNG sans dependance, matieres usees de la DA, icones 16x16 a contour sombre.
// Utilise par mob.js, items.js, blocks.js. Rien d'aleatoire : meme graine = meme image.
const zlib = require('zlib'), fs = require('fs'), path = require('path');

// ------------------------------------------------------------------ PNG
const CRC = (() => { const t = new Uint32Array(256); for (let n = 0; n < 256; n++) { let c = n; for (let k = 0; k < 8; k++) c = c & 1 ? 0xEDB88320 ^ (c >>> 1) : c >>> 1; t[n] = c >>> 0; } return t; })();
const crc = b => { let c = 0xFFFFFFFF; for (const x of b) c = CRC[(c ^ x) & 255] ^ (c >>> 8); return (c ^ 0xFFFFFFFF) >>> 0; };
class Img {
  constructor(w, h, d) { this.w = w; this.h = h; this.d = d || new Uint8ClampedArray(w * h * 4); }
  get(x, y) { const i = (y * this.w + x) * 4; return [this.d[i], this.d[i + 1], this.d[i + 2], this.d[i + 3]]; }
  set(x, y, c, a = 255) { if (x < 0 || y < 0 || x >= this.w || y >= this.h) return; const i = (y * this.w + x) * 4; this.d[i] = c[0]; this.d[i + 1] = c[1]; this.d[i + 2] = c[2]; this.d[i + 3] = c[3] ?? a; }
  blit(o, x, y) { for (let j = 0; j < o.h; j++) for (let i = 0; i < o.w; i++) { const c = o.get(i, j); if (c[3]) this.set(x + i, y + j, c); } return this; }
  save(file) {
    if (fs.existsSync(file) && fs.statSync(file).size) { const o = Img.load(file); if (o.w === this.w && o.h === this.h && !Buffer.compare(Buffer.from(o.d.buffer), Buffer.from(this.d.buffer))) return this; } // memes pixels : le fichier ne bouge pas
    const raw = Buffer.alloc((this.w * 4 + 1) * this.h);
    for (let y = 0; y < this.h; y++) Buffer.from(this.d.buffer, y * this.w * 4, this.w * 4).copy(raw, y * (this.w * 4 + 1) + 1);
    const chunk = (t, b) => { const o = Buffer.alloc(b.length + 12); o.writeUInt32BE(b.length, 0); o.write(t, 4, 'ascii'); b.copy(o, 8); o.writeUInt32BE(crc(o.subarray(4, b.length + 8)), b.length + 8); return o; };
    const h = Buffer.alloc(13); h.writeUInt32BE(this.w, 0); h.writeUInt32BE(this.h, 4); h[8] = 8; h[9] = 6;
    fs.mkdirSync(path.dirname(file), { recursive: true });
    fs.writeFileSync(file, Buffer.concat([Buffer.from([137, 80, 78, 71, 13, 10, 26, 10]), chunk('IHDR', h), chunk('IDAT', zlib.deflateSync(raw, { level: 9 })), chunk('IEND', Buffer.alloc(0))]));
    return this;
  }
  /** PNG 8 bits (gris, RVB, palette, alpha), non entrelace : tout ce que le mod contient. */
  static load(file) {
    const b = fs.readFileSync(file); let o = 8, w, h, bits, type, lace, pal, trns; const idat = [];
    while (o < b.length) { const n = b.readUInt32BE(o), t = b.toString('ascii', o + 4, o + 8), d = b.subarray(o + 8, o + 8 + n); o += n + 12; if (t === 'IHDR') { w = d.readUInt32BE(0); h = d.readUInt32BE(4); bits = d[8]; type = d[9]; lace = d[12]; } else if (t === 'PLTE') pal = d; else if (t === 'tRNS') trns = d; else if (t === 'IDAT') idat.push(d); }
    if (lace) throw new Error('PNG entrelace ' + file);
    const ch = { 0: 1, 2: 3, 3: 1, 4: 2, 6: 4 }[type], raw = zlib.inflateSync(Buffer.concat(idat)), line = Math.ceil(w * ch * bits / 8), bpp = Math.max(1, ch * bits >> 3), cur = Buffer.alloc(line * h);
    for (let y = 0; y < h; y++) { const f = raw[y * (line + 1)]; for (let x = 0; x < line; x++) { const a = x >= bpp ? cur[y * line + x - bpp] : 0, u = y ? cur[(y - 1) * line + x] : 0, c = x >= bpp && y ? cur[(y - 1) * line + x - bpp] : 0; let p = 0; if (f === 1) p = a; else if (f === 2) p = u; else if (f === 3) p = (a + u) >> 1; else if (f === 4) { const q = a + u - c, pa = Math.abs(q - a), pb = Math.abs(q - u), pc = Math.abs(q - c); p = pa <= pb && pa <= pc ? a : pb <= pc ? u : c; } cur[y * line + x] = raw[y * (line + 1) + 1 + x] + p; } }
    const im = new Img(w, h), s = (x, y, k) => bits === 8 ? cur[y * line + x * ch + k] : bits === 16 ? cur[y * line + (x * ch + k) * 2] : (cur[y * line + (x * bits >> 3)] >> (8 - bits - (x * bits & 7))) & ((1 << bits) - 1);
    for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) { const v = s(x, y, 0), g = type === 0 || type === 4 ? (bits < 8 ? v * 255 / ((1 << bits) - 1) : v) : 0; im.set(x, y, type === 3 ? [pal[v * 3], pal[v * 3 + 1], pal[v * 3 + 2], trns && v < trns.length ? trns[v] : 255] : type === 0 ? [g, g, g, 255] : type === 4 ? [g, g, g, s(x, y, 1)] : [v, s(x, y, 1), s(x, y, 2), type === 6 ? s(x, y, 3) : 255]); }
    return im;
  }
}

// ------------------------------------------------------------------ couleur et bruit
const hex = s => Array.isArray(s) ? s : [parseInt(s.slice(1, 3), 16), parseInt(s.slice(3, 5), 16), parseInt(s.slice(5, 7), 16)];
const mix = (a, b, k) => [0, 1, 2].map(i => a[i] + (b[i] - a[i]) * k);
const mul = (c, k) => c.map(v => v * k);
const clamp = (v, a = 0, b = 1) => Math.max(a, Math.min(b, v));
const h2 = (x, y, s) => { let n = Math.imul(x | 0, 374761393) ^ Math.imul(y | 0, 668265263) ^ Math.imul(s | 0, 1274126177); n = Math.imul(n ^ (n >>> 13), 1103515245); return ((n ^ (n >>> 16)) >>> 0) / 4294967296; };
const vn = (x, y, s) => { const i = Math.floor(x), j = Math.floor(y), u = x - i, v = y - j, a = u * u * (3 - 2 * u), b = v * v * (3 - 2 * v); return (h2(i, j, s) * (1 - a) + h2(i + 1, j, s) * a) * (1 - b) + (h2(i, j + 1, s) * (1 - a) + h2(i + 1, j + 1, s) * a) * b; };
const fbm = (x, y, s) => vn(x, y, s) * .5 + vn(x * 2.1, y * 2.1, s + 7) * .3 + vn(x * 4.3, y * 4.3, s + 13) * .2;
/** Cellules : distance au bord le plus proche (0 = sur la fissure), numero de cellule. */
const cells = (x, y, s) => { let a = 9, b = 9, id = 0; const i = Math.floor(x), j = Math.floor(y); for (let u = -1; u < 2; u++) for (let v = -1; v < 2; v++) { const px = i + u + h2(i + u, j + v, s), py = j + v + h2(i + u, j + v, s + 5), d = Math.hypot(px - x, py - y); if (d < a) { b = a; a = d; id = h2(i + u, j + v, s + 9); } else if (d < b) b = d; } return [b - a, id]; };

// ------------------------------------------------------------------ matieres : (x, y, w, h, graine) -> [r, v, b, lueur 0..1]
const RUST = ['#6b3517', '#8a4a20', '#4a2413', '#a35d2a'].map(hex);
const wear = (c, x, y, w, h, s, amount) => { // rouille en plaques et coulures, plus forte vers le bas
  const n = fbm(x / 7, y / 9, s + 3) + (y / Math.max(1, h)) * .12, k = n - (1 - amount);
  if (k > 0) c = mix(c, RUST[Math.floor(h2(x, y, s) * 4)], clamp(k * 6, 0, .92));
  else if (k > -.03) c = mul(c, .82);
  return c;
};
const plate = (col, { rust = .36, seam = 0, rivet = true, vary = .16 } = {}) => (x, y, w, h, s) => {
  let c = mul(hex(col), 1 - vary + 2 * vary * fbm(x / 3, y / 11, s) + (h2(x, y, s) - .5) * .07);
  if (seam && x % seam === seam - 1) c = mul(c, .58); else if (seam && x % seam === 0) c = mul(c, 1.14);
  if (h2(Math.floor((x + y) / 5), Math.floor((x - y) / 1.0), s + 21) > .985) c = mul(c, 1.35);            // rayures
  if (rivet && w >= 9 && h >= 9 && (x === 2 || x === w - 3) && (y === 2 || y === h - 3)) return [...mul(hex(col), 1.45), 0];
  if (rivet && w >= 9 && h >= 9 && (x === 2 || x === w - 3) && (y === 3 || y === h - 2)) return [...mul(hex(col), .5), 0];
  return [...wear(c, x, y, w, h, s, rust), 0];
};
const M = {
  steel: plate('#7b848d'), dark: plate('#363b43', { rust: .33 }), lead: plate('#596069', { rust: .18, vary: .22 }), white: plate('#b9bcb8', { rust: .42 }), panel: plate('#59626c', { seam: 6, rust: .4 }),
  copper: plate('#a8623a', { rust: .1, rivet: false, vary: .24 }), brass: plate('#a88a3f', { rust: .16, rivet: false }), gun: plate('#24282e', { rust: .06, rivet: false, vary: .12 }), poly: plate('#2b2e2c', { rust: 0, rivet: false, vary: .1 }),
  paint: (col, rust = .4) => plate(col, { rust }),
  rust: (x, y, w, h, s) => [...mul(RUST[Math.floor(fbm(x / 4, y / 4, s) * 3.99)], .75 + .5 * h2(x, y, s)), 0],
  hazard: (x, y, w, h, s) => { const c = ((x + y) % 8) < 4 ? hex('#d3a017') : hex('#1b1c1f'); return [...wear(mul(c, .8 + .3 * fbm(x / 4, y / 4, s)), x, y, w, h, s, .34), 0]; },
  concrete: (x, y, w, h, s) => { const n = fbm(x / 6, y / 6, s), [e] = cells(x / 9, y / 9, s); return [...mul(hex('#83827b'), (.72 + .5 * n) * (e < .035 ? .55 : 1) * (.95 + .1 * h2(x, y, s))), 0]; },
  grate: (x, y) => (x % 4 === 0 || y % 4 === 0) ? [...hex('#59616a'), 0] : [...hex('#0d0f12'), 0],
  vent: (x, y, w, h) => { const e = x < 1 || y < 1 || x >= w - 1 || y >= h - 1; return e ? [...hex('#4b525a'), 0] : y % 3 === 0 ? [...hex('#5d656e'), 0] : [...hex('#111317'), 0]; },
  cloth: col => (x, y, w, h, s) => { const n = fbm(x / 3, y / 12, s), t = (x + y) % 2 ? 1.05 : .93; return [...mul(hex(col), (.6 + .75 * n) * t * (1 - .25 * y / h)), 0]; },
  bone: (x, y, w, h, s) => [...mul(mix(hex('#d8cfb4'), hex('#8a7a58'), fbm(x / 4, y / 5, s) * .9), .92 + .14 * h2(x, y, s)), 0],
  glass: (x, y, w, h, s) => { const [e, id] = cells(x / 5.5, y / 5.5, s), k = .5 + .7 * id; return e < .07 ? [...hex('#c9ffe0'), .75] : [...mix(mul(hex('#2f8f5b'), k), hex('#7fe0a8'), clamp(1 - e * 3) * .35), 0]; },
  corium: (x, y, w, h, s) => { const [e] = cells(x / 6, y / 6, s), hot = clamp(1 - e / .16); return hot > .05 ? [...mix(hex('#c23a08'), hex('#ffd35a'), hot), clamp(.35 + hot)] : [...mul(hex('#2a201c'), .7 + .6 * fbm(x / 3, y / 3, s)), 0]; },
  melt: (x, y, w, h, s) => { const n = fbm(x / 4, y / 4, s); return [...mix(hex('#e2560e'), hex('#ffe27a'), clamp(n * 1.7 - .35)), 1]; },
  cap: col => (x, y, w, h, s) => { const [e, id] = cells(x / 7, y / 7, s); return id > .62 && e > .3 ? [...hex('#e8f5c0'), .55] : [...mul(hex(col), .7 + .55 * fbm(x / 5, y / 5, s)), 0]; },
  gill: (x, y, w, h, s) => x % 3 === 0 ? [...hex('#3d2a3a'), 0] : [...mul(hex('#b79a86'), .8 + .3 * h2(x, y >> 1, s)), 0],
  stem: (x, y, w, h, s) => [...mul(mix(hex('#b9ad93'), hex('#6a5a55'), fbm(x / 2.5, y / 14, s)), .9 + .14 * h2(x, y, s)), 0],
  glow: col => (x, y, w, h, s) => { const d = Math.hypot((x + .5) / w - .5, (y + .5) / h - .5) * 2; return [...mix([255, 255, 255], hex(col), clamp(.25 + d * .9)), 1]; },
  dial: col => (x, y, w, h) => { const d = Math.hypot(x + .5 - w / 2, y + .5 - h / 2) / (Math.min(w, h) / 2), a = Math.atan2(y + .5 - h / 2, x + .5 - w / 2); return d > 1 ? [...hex('#23262b'), 0] : d > .82 ? [...hex('#8d959c'), 0] : Math.abs(a + .9) < .28 && d > .1 ? [...hex('#ff4a2a'), .9] : [...mul(hex(col), .75 + .25 * (1 - d)), .5]; },
  lamps: cols => (x, y, w, h, s) => { const i = Math.floor(x / 3), j = Math.floor(y / 3); if (x % 3 === 2 || y % 3 === 2) return [...hex('#1a1c20'), 0]; const c = hex(cols[Math.floor(h2(i, j, s) * cols.length)]), on = h2(i, j, s + 4) > .35; return on ? [...c, .8] : [...mul(c, .35), 0]; },
};

/** Peint une face avec relief : lumiere selon l'orientation, arete claire en haut, sombre en bas. glow : image des lueurs (ou null). */
const LIGHT = { up: 1.14, north: 1, south: .92, east: .86, west: .86, down: .62 };
function face(img, glow, x0, y0, w, h, mat, dir, seed) {
  for (let y = 0; y < h; y++) for (let x = 0; x < w; x++) {
    let [r, g, b, e] = mat(x, y, w, h, seed), k = LIGHT[dir] ?? 1;
    if (e < .3 && w > 3 && h > 3 && !mat.smooth) { if (y === 0 || x === 0) k *= 1.2; if (y === h - 1 || x === w - 1) k *= .72; }
    if (e >= .3) k = 1;
    img.set(x0 + x, y0 + y, [r * k, g * k, b * k, 255]);
    if (glow && e > .02) glow.set(x0 + x, y0 + y, [r, g, b, Math.round(255 * clamp(e))]);
  }
}

// ------------------------------------------------------------------ icones 16x16
/** rows : 16 chaines ; chaque lettre est une couleur de pal, « . » vide. Le contour sombre est ajoute tout seul. */
function icon(rows, pal, { outline = '#14161a' } = {}) {
  const h = rows.length, w = Math.max(...rows.map(r => r.length)), im = new Img(16, 16), ox = (16 - w) >> 1, oy = (16 - h) >> 1, at = (x, y) => rows[y - oy]?.[x - ox] ?? '.';
  for (let y = 0; y < 16; y++) for (let x = 0; x < 16; x++) {
    const c = at(x, y);
    if (c !== '.' && c !== ' ') { if (!pal[c]) throw new Error('couleur ' + c); im.set(x, y, [...hex(pal[c]), 255]); }
    else if ([[1, 0], [-1, 0], [0, 1], [0, -1]].some(([a, b]) => { const q = at(x + a, y + b); return q !== '.' && q !== ' '; })) im.set(x, y, [...hex(outline), 255]);
  }
  return im;
}
/** Planche de controle : [[nom, Img], ...] agrandis sur fond gris. */
function sheet(list, file, { cols = 6, cell = 168 } = {}) {
  const im = new Img(cols * cell, Math.ceil(list.length / cols) * cell);
  for (let i = 0; i < im.w * im.h; i++) im.d.set([62, 62, 68, 255], i * 4);
  list.forEach(([, s], n) => { const k = Math.min((cell - 8) / s.w, (cell - 8) / s.h), ks = k >= 1 ? Math.floor(k) : k, X = (n % cols) * cell + 4, Y = Math.floor(n / cols) * cell + 4; for (let y = 0; y < Math.floor(s.h * ks); y++) for (let x = 0; x < Math.floor(s.w * ks); x++) { const c = s.get(Math.floor(x / ks), Math.floor(y / ks)); if (c[3] > 8) im.set(X + x, Y + y, [...mix(im.get(X + x, Y + y), c, c[3] / 255), 255]); } });
  return im.save(file);
}
/** Direction artistique du mod (2026-12-30) : ternit une matiere. Les gris deviennent l'acier bleu-noir d'io_port, les peintures vives s'usent, les lueurs baissent un peu. */
const DULL = new Map(), dull = m => { // m.raw : deja dans la DA (plaques)
  if (m.raw) return m;
  if (!DULL.has(m)) DULL.set(m, (...a) => {
    const [r, g, b, e] = m(...a), L = .3 * r + .59 * g + .11 * b, hi = Math.max(r, g, b), sat = hi ? (hi - Math.min(r, g, b)) / hi : 0;
    if (e >= .3) return [...mul(mix([L, L, L], [r, g, b], .85), .86), e];
    const l = L < 90 ? L * .6 : 54 + (L - 90) * .38, k = l / Math.max(1, L);
    return [...mix([l * .92, l, l * 1.18], mul(mix([L, L, L], [r, g, b], .52), Math.min(.66, k * 1.08)), clamp((sat - .2) / .2)), e];
  });
  return DULL.get(m);
};
module.exports = { dull, Img, M, face, icon, sheet, hex, mix, mul, clamp, h2, vn, fbm, cells };

if (require.main === module) { // auto-controle : un PNG relu est identique
  const assert = require('assert'), t = new Img(24, 9), f = require('os').tmpdir() + '/atelier_test.png';
  face(t, null, 0, 0, 24, 9, M.corium, 'up', 3); t.save(f); assert.deepStrictEqual(Buffer.from(Img.load(f).d), Buffer.from(t.d)); fs.unlinkSync(f); console.log('art.js ok');
}
