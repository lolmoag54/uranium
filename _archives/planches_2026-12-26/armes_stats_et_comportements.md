# Armes : stats avant/après et comportements

Avant = colonnes de `Gun.java` ; après = fiche JSON. Une seule valeur : rien n'a changé.

| Arme | Dégâts | Chargeur | Portée | Cadence (ticks) | Dispersion hanche/visée/point | Recul | Rechargement | Dégâts/s |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| glock17 | 4 | 17 | 80 | 3 | 0.03 / 0.003 / 0.0015 | 1.5 | 28 / 40 / 46 | 26.7 |
| ak47 | 3 | 30 | 110 | 2 | 0.05 / 0.006 / 0.003 | 0.9 | 33 / 46 / 60 | 30 |
| shotgun | 2 ×8 | 6 | 35 | 16 | 0.11 / 0.07 / 0.07 | 5 | 14 / 14 / 14 | 20 |
| neutron_smg | 2.2 | 32 | 60 | 2 | 0.06 / 0.014 / 0.008 | 0.6 | 30 / 42 / 54 | 22 |
| half_life_revolver | 9 | 6 | 90 | 10 | 0.03 / 0.003 / 0.0015 | 4 | 33 / 44 / 44 | 18 |
| twin_rod | 3 ×10 | 2 | 26 | 5 | 0.15 / 0.11 / 0.11 | 7 | 26 / 38 / 38 | 120 |
| fallout_carbine | 3.5 | 30 | 120 | 11 | 0.04 / 0.004 / 0.002 | 0.9 | 33 / 46 / 60 | 19.1 |
| cherenkov_rifle | 18 | 5 | 200 | 32 | 0.09 / 0 / 0 | 5 | 36 / 51 / 66 | 11.3 |
| centrifuge_minigun | 1.8 | 150 | 70 | 1 | 0.08 / 0.05 / 0.05 | 0.25 | 49 / 69 / 90 | 36 |
| thorium_coil_gun | 5 | 16 | 40 | 9 | 0.03 / 0.005 / 0.005 | 1.6 | 33 / 46 / 60 | 11.1 |
| corium_launcher | 12 | 4 | 70 | 22 | 0.03 / 0.006 / 0.003 | 7 | 16 / 16 / 16 | 10.9 |
| radium_plasma_pistol | 5 | 20 | 50 | 6 | 0.03 / 0.004 / 0.002 | 1.8 | 27 / 36 / 36 | 16.7 |
| polonium_railgun | 24 | 3 | 160 | 50 | 0.05 / 0 / 0 | 8 | 39 / 55 / 72 | 9.6 |
| pipe_rifle | 9 | 1 | 70 | 12 | 0.05 / 0.01 / 0.006 | 4 | 33 / 46 / 60 | 15 |
| lead_slinger | 14 | 5 | 70 | 18 | 0.06 / 0.008 / 0.005 | 5 | 14 / 14 / 14 | 15.6 |
| isotope_pistol | 2.6 | 18 | 60 | 9 | 0.035 / 0.006 / 0.004 | 1.2 | 27 / 36 / 36 | 17.3 |
| cyclone_lmg | 2.6 | 100 | 90 | 2 | 0.07 / 0.03 / 0.02 | 0.5 | 33 / 46 / 60 | 26 |
| whisper_carbine | 4 | 24 | 70 | 4 | 0.04 / 0.004 / 0.002 | 0.7 | 33 / 46 / 60 | 20 |
| prism_rifle | 8 | 12 | 90 | 14 | 0.03 / 0.002 / 0.002 | 2 | 33 / 46 / 60 | 11.4 |
| slagthrower | 1.6 | 60 | 10 | 2 | 0.12 / 0.1 / 0.1 | 0.15 | 33 / 46 / 60 | 16 |
| blight_launcher | 8 | 4 | 60 | 24 | 0.03 / 0.006 / 0.003 | 6 | 16 / 16 / 16 | 6.7 |

Écarts : **0**

| Arme | Projectile | Effet | Tête | Dégâts au bout de la portée | Vitres traversées | Recul latéral / retour | Dispersion par tir (max) | Traçante | Douille |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| glock17 | instantané | none | ×1.5 | 70 % | 0 | 30 % / 70 % | +10 % (100 %) | #ffdca0 | ammo_9mm |
| ak47 | instantané | none | ×1.5 | 70 % | 1 | 45 % / 55 % | +9 % (100 %) | #ffd08a | ammo_762 |
| shotgun | instantané | none | ×1.2 | 50 % | 0 | 25 % / 75 % | aucune | - | ammo_12g |
| neutron_smg | instantané | none | ×1.5 | 70 % | 0 | 40 % / 50 % | +7 % (100 %) | #9affc0 | ammo_9mm |
| half_life_revolver | instantané | none | ×1.6 | 70 % | 1 | 30 % / 70 % | +10 % (100 %) | #ffdca0 | ammo_762 (au rechargement) |
| twin_rod | instantané | none | ×1.2 | 50 % | 0 | 25 % / 75 % | aucune | - | ammo_12g (au rechargement) |
| fallout_carbine | instantané | none | ×1.5 | 70 % | 1 | 20 % / 55 % | +9 % (100 %) | #ffd08a | ammo_762 |
| cherenkov_rifle | instantané | pierce | ×1.5 | 100 % | 2 | 10 % / 80 % | aucune | - | ammo_762 |
| centrifuge_minigun | instantané | none | ×1.25 | 70 % | 1 | 35 % / 30 % | +2 % (60 %) | #ffd08a | ammo_762 |
| thorium_coil_gun | instantané | chain | ×1.25 | 100 % | 0 | 15 % / 80 % | aucune | - | - |
| corium_launcher | physique, 2.4 blocs/tick, chute 0.035 | blast | ×1 | 100 % | 0 | 15 % / 80 % | aucune | - | - |
| radium_plasma_pistol | physique, 3.2 blocs/tick, chute 0 | plasma | ×1.25 | 100 % | 0 | 15 % / 80 % | aucune | - | - |
| polonium_railgun | instantané | rail | ×1.25 | 100 % | 3 | 15 % / 90 % | aucune | - | - |
| pipe_rifle | instantané | none | ×1.5 | 70 % | 1 | 35 % / 55 % | +9 % (100 %) | #ffd08a | ammo_762 (au rechargement) |
| lead_slinger | instantané | none | ×1.4 | 60 % | 0 | 25 % / 75 % | aucune | #ffd08a | ammo_12g |
| isotope_pistol | instantané | none | ×1.5 | 70 % | 0 | 30 % / 70 % | +10 % (100 %) | #9dff2e | ammo_9mm |
| cyclone_lmg | instantané | gust | ×1.25 | 70 % | 1 | 35 % / 35 % | +4 % (80 %) | #ffd08a | ammo_762 |
| whisper_carbine | instantané | silent | ×1.5 | 70 % | 1 | 25 % / 55 % | +9 % (100 %) | - | ammo_9mm |
| prism_rifle | instantané | prism | ×1.25 | 100 % | 0 | 15 % / 80 % | aucune | - | - |
| slagthrower | instantané | flame | ×1 | 100 % | 0 | 15 % / 80 % | aucune | - | - |
| blight_launcher | physique, 1.9 blocs/tick, chute 0.04 | spore | ×1 | 100 % | 0 | 15 % / 80 % | aucune | - | - |
