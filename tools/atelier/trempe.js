// Aspect des pieces coulees (2027-01-01) : maitresse = metal clair aux reflets dores ; fissuree = metal terni, parcouru de fissures. Moteur : UraniumCasting.forged.
// node tools/atelier/trempe.js     a relancer apres arsenal.js ou apres un changement des outils. N'ecrit rien dans uranium.mcreator.
const mc = require('./mc.js'), { A } = mc, { Img } = require('./art.js');
const h = (x, y, k) => { const s = Math.sin(x * 127.1 + y * 311.7 + k * 74.7) * 43758.5453; return s - Math.floor(s); };
/** Distance a la frontiere entre deux cellules : les fissures suivent ces frontieres. */
const edge = (x, y, c) => { const i = Math.floor(x / c), j = Math.floor(y / c); let a = 1e9, b = 1e9; for (let u = -1; u < 2; u++) for (let v = -1; v < 2; v++) { const d = Math.hypot((i + u + h(i + u, j + v, 1)) * c - x, (j + v + h(i + u, j + v, 2)) * c - y); if (d < a) { b = a; a = d; } else if (d < b) b = d; } return b - a; };
const LOOK = {
  cracked: (c, x, y, cell) => { const l = (c[0] * .3 + c[1] * .59 + c[2] * .11), e = edge(x, y, cell) + (edge(x + 500, y + 300, cell * 2.3) < cell * .55 ? 9 : 0), k = .62 + h(x >> 1, y >> 1, 3) * .12, r = [l * .5 + c[0] * .5, l * .55 + c[1] * .45, l * .55 + c[2] * .45].map((v, i) => v * k * [1.08, .95, .86][i]); return e < .9 ? [18, 12, 10] : e < 1.9 ? r.map((v, i) => v * .6 + [70, 34, 16][i]) : r; },
  masterwork: (c, x, y) => { const l = (c[0] * .3 + c[1] * .59 + c[2] * .11) / 255, g = Math.max(0, Math.min(.6, (l - .2) * 1.1)) + (((x + y) % 23) < 2 ? .15 : 0); return c.slice(0, 3).map((v, i) => Math.min(255, v * 1.18 + 8) * (1 - g) + [255, 208, 96][i] * Math.min(1, l * 1.35 + .1) * g); },
};
const look = (from, to, q, cell) => { const s = Img.load(mc.abs(from)), o = new Img(s.w, s.h); for (let y = 0; y < s.h; y++) for (let x = 0; x < s.w; x++) { const c = s.get(x, y); if (c[3]) o.set(x, y, LOOK[q](c, x, y, cell), c[3]); } o.save(mc.abs(to)); return o; };

for (const q of Object.keys(LOOK)) {
  look(`${A}textures/entities/melee_fines.png`, `${A}textures/entities/melee_fines_${q}.png`, q, 30);
  for (const m of ['uranium', 'radium', 'polonium', 'plutonium']) for (const t of ['sword', 'pickaxe', 'axe', 'shovel', 'hoe']) {
    const id = `${m}_${t}`, def = JSON.parse(mc.read(`${A}items/${id}.json`)), file = JSON.parse(mc.read(`${A}models/item/${id}.json`)).textures['0'].replace('uranium:', '');
    look(`${A}textures/${file}.png`, `${A}textures/block/${id}_${q}.png`, q, Math.max(6, Img.load(mc.abs(`${A}textures/${file}.png`)).w / 5));
    mc.json(`${A}models/item/${id}_${q}.json`, { parent: `uranium:item/${id}`, textures: { 0: `uranium:block/${id}_${q}` } });
    def.model.fallback.model = `uranium:item/${id}_${q}`; mc.json(`${A}items/${id}_${q}.json`, def);
  }
  // armure portee : une teinte (DYED_COLOR), la texture reste celle de l'armure
}
mc.json(`${A}equipment/cast_armor.json`, { layers: { humanoid: [{ texture: 'uranium:thorium_armor', dyeable: {} }], humanoid_leggings: [{ texture: 'uranium:thorium_armor', dyeable: {} }] } });
