// La porte de Ground Zero, le lieu de Rufus (premiere version le 2026-12-26 ; refaite le 2026-12-30). MCreator FERME.
// node tools/atelier/porte_zero.js     Comportements : UraniumGroundZero.java et UraniumShrines.java. N'ecrit que le monument : le coffre, l'oeil critique et l'assemblage, faits ici au depart, ont change depuis et vivent dans leurs fichiers.
const mc = require('./mc.js'), F = require('./sanctuaires_formes.js'), { Site, publish } = require('./batir.js');

// ------------------------------------------------------------------ le monument (sanctuaires_formes.js, « rufus ») : 43 x 52 x 43, la porte regarde le sud (+z). Dimension radioactivewasteland seulement (ses biomes n'existent que la). La grille ou il apparait est celle des sanctuaires (sanctuaires.js)
const site = new Site(43, 52, 6, 6 * 131 + 7); F.rufus.call({ loot: 'wasteland_gate' }, site, 6);
publish(mc, site.finish(), { id: 'ground_zero_gate', el: 'GroundZeroGate', bio: ['Sulfuricwasteland', 'CoriumBadlands', 'TrinititeDesert'] });
mc.save();
