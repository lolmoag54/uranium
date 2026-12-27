# Fiches des armes (`guns/`) et des accessoires (`attachments/`)

Lues une fois au démarrage par `item/GunData.java`, dans le jar du mod : pas de rechargement à chaud, pas de datapack. Un champ absent reprend la valeur de repli du code.
Contrôle : `node tools/atelier/guns_data.js` (noms, types, sons, munitions, durées calées sur les animations). 20 ticks = 1 s.

## `guns/<arme>.json`
| Champ | Sens |
|---|---|
| `ammo`, `magazine` | objet munition, balles par chargeur |
| `mode`, `burst` | `semi`, `auto` (clic maintenu), `burst` (nombre de balles par pression) |
| `cooldown`, `range`, `noise` | ticks entre deux tirs, portée en blocs, distance à laquelle on entend le tir (les monstres réagissent à la moitié) |
| `damage.base`, `.pellets` | dégâts par projectile, projectiles par tir |
| `damage.head` | multiplicateur à la tête (1 = aucun ; jamais sur les boss) |
| `damage.falloff_start`, `.falloff_min` | part de la portée où les dégâts commencent à baisser, part qu'il en reste au bout |
| `damage.penetration` | vitres et feuilles traversées (dégâts ×0,7 à chacune) |
| `spread.hip`, `.aim`, `.sight` | dispersion à la hanche, en visée, avec le point rouge |
| `spread.bloom`, `.bloom_max`, `.bloom_decay` | ajout par tir, plafond, baisse par tick (0,1 = +10 % de dispersion) |
| `spread.move`, `.crouch` | ajout en marchant (double en courant), facteur accroupi |
| `recoil.vertical`, `.horizontal`, `.recovery` | degrés vers le haut ; part sur le côté ; part qui revient seule |
| `aim.ticks`, `.zoom`, `.scope` | temps pour viser, champ de vision (plus petit = plus de zoom), lunette plein écran |
| `reload.type` | `magazine`, `shells` (une par une, un tir l'interrompt), `revolver`, `break`, `bolt` ; seul `shells` change la mécanique |
| `reload.load_at`, `.ticks`, `.empty_ticks`, `.rate` | munitions en place, durée normale, durée chargeur vide, vitesse |
| `reload.sprint_cancels` | se mettre à courir annule tant que les munitions ne sont pas en place |
| `projectile` | `hitscan`, ou `physical` avec `speed` (blocs par tick) et `gravity` |
| `projectile.guided` | `true` : le projectile suit la cible visee au depart du tir |
| `burn` | `true` : l'explosion brule 9 s au lieu de 4 |
| `projectile.radius` | rayon de l'explosion pour `blast` et `fission` (3,6 par défaut) |
| `irradiate` | chaque coup irradie, sans module |
| `effect`, `color` | comportement (`GunBehaviors.java`) et couleur de ses effets |
| `visual.*` | flash de bouche, fumée, traçante (`tracer_every` : une balle sur N), douille |
| `visual.hide_empty` | le projectile monté (roquette) disparaît quand l'arme est vide |
| `sidearm`, `style` | arme de poing ; famille de gestes : `pistol`, `rifle`, `heavy`, `energy` |
| `view.*` | placement à l'écran, réécrit par `tools/atelier/armes.js`. `hip_x`, `hip_y`, `hip_z` : place à la hanche, en blocs devant la caméra ; `hip_yaw`, `hip_pitch`, `hip_roll` : degrés ; `aim_z` : rapprochement en visée ; `arm` : longueur du bras gauche. Valeurs par famille : tableau `HIP` d'`armes.js` |
| `sounds`, `animations` | sons de `assets/uranium_guns/sounds.json`, animations de `gun_meshes/<arme>.json` |
| `attachments` | accessoires acceptés (points de montage : `gun_meshes/mounts.json`) |

## `attachments/<objet>.json`
Multiplicateurs (1 = inchangé) : `damage`, `range`, `hip`, `aim`, `recoil`, `cooldown`, `reload` (vitesse), `capacity`, `noise`.
Optiques : `zoom`, `sight_y` (hauteur du point de visée dans le modèle), `scope` (plein écran). `category` est indicatif : l'emplacement réel est dans `GunContent.java`.
`side` : recul latéral. `heat` : chaleur par tir (surcadence). `length` : longueur ajoutée au canon, en unités Blockbench. `round` : ce que deviennent les balles ordinaires (`ap`, `he`, `inc`, `sub`, `op`).

## Balles
Une variante est un objet `<munition>_<type>`. Types et effets : `GunContent.Round`. Calibres, variantes, recettes et icônes : `tools/atelier/guns_plus.js`, puis `node tools/atelier/guns.js plus`.
