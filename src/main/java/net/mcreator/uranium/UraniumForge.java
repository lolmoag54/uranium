package net.mcreator.uranium;

import java.util.HashMap;
import java.util.Map;

import net.mcreator.uranium.entity.BakelEntity;
import net.mcreator.uranium.entity.DemonCoreEntity;
import net.mcreator.uranium.entity.OrlogarEntity;
import net.mcreator.uranium.entity.ThoriumbossEntity;
import net.mcreator.uranium.entity.VaelkorEntity;
import net.mcreator.uranium.entity.VesperEntity;
import net.mcreator.uranium.entity.YlemEntity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * Nouveaux corps de Vaelkor, Donar, Orlogar, Vesper et Rufus (2026-12-24, demande de Paul : « ameliore les boss », meme niveau qu'Uriel).
 * Code personnalise verrouille. Chaque boss a un squelette et ses animations (assets/uranium/rig/NOM.rig, lus par UraniumRig) ; le dessin est dans
 * UraniumForgeClient. Le modele visible dans l'element MCreator ne sert plus que de remplacant : PV, taille, vitesse et butin de l'element restent bons.
 * Les anciennes animations sont reprises telles quelles : les coups gardent leur rythme. Les attaques a partir du numero 14 sont nouvelles.
 * Sources des modeles : outils/boss_sources.zip (Python).
 */
public final class UraniumForge {
    private UraniumForge() {}

    /** Bone qui tourne tout seul (dps = degres par tick) ou qui bat (swing > 0 : amplitude, dps = vitesse), a partir de la phase from. */
    record Spin(String bone, double x, double y, double z, double dps, double swing, int from) {}

    /** Etui de collision des tissus : segment entre deux os, rayon en pixels. */
    record Bone2(String a, String b, double r) {}

    /** weapon : os de l'arme, garde et pointe (pixels vers l'avant). aura : animation de fond par phase. grip : la main se referme (Rufus arme). */
    static final class Kind {
        final String id;
        final int phases;
        final String[] clips, aura;
        final String weapon, weapon2;
        final double guard, tip;
        final int[] tint;
        final Spin[] spins;
        final Bone2[] hull;
        private UraniumRig rig;

        Kind(String id, String[] aura, String weapon, String weapon2, double guard, double tip, int[] tint, Spin[] spins, Bone2[] hull, String... clips) {
            this.id = id;
            this.phases = aura.length;
            this.aura = aura;
            this.weapon = weapon;
            this.weapon2 = weapon2;
            this.guard = guard;
            this.tip = tip;
            this.tint = tint;
            this.spins = spins;
            this.hull = hull;
            this.clips = clips;
        }

        synchronized UraniumRig rig() {
            if (rig == null) rig = UraniumRig.load("/assets/uranium/rig/" + id + ".rig");
            return rig;
        }

        /** Texture d'une phase du combat (Ylem a vingt-deux phases, 23 = sa deuxieme moitie ; cinq corps, puis quatre pour TITAN). */
        int look(int phase) { return this == YLEM ? phase >= 10 ? 5 : phase <= 3 ? 1 : phase <= 7 ? 2 : phase == 8 ? 3 : 4 : this == TITAN ? phase == 22 ? 2 : phase == 21 ? 3 : phase == 23 ? 4 : 1 : Math.max(1, Math.min(phases, phase)); }

        /** Nom de l'animation d'une attaque. */
        String clip(int atk) { return atk <= 0 || atk >= clips.length ? "idle" : clips[atk]; }

        /** Point d'une arme dans le monde (hand 0 droite, 1 gauche), a l'instant t de l'attaque. */
        Vec3 blade(int atk, double t, int hand, boolean end, Vec3 pos, float yaw) {
            UraniumRig r = rig();
            return r.socket(r.clips.get(clip(atk)), t, r.bone(hand == 1 && weapon2 != null ? weapon2 : weapon), 0, 0, this == BAKEL && hand == 1 ? end ? 94 : 14 : end ? tip : guard, pos, yaw);
        }

        Vec3 socket(int atk, double t, String bone, double x, double y, double z, Vec3 pos, float yaw) {
            UraniumRig r = rig();
            return r.socket(r.clips.get(clip(atk)), t, r.bone(bone), x, y, z, pos, yaw);
        }
    }

    static Bone2[] body(String root, double chest, double leg) {
        return new Bone2[]{new Bone2("hips", "chest", chest), new Bone2("leg_l", "knee_l", leg), new Bone2("leg_r", "knee_r", leg), new Bone2("knee_l", "foot_l", leg * 0.86), new Bone2("knee_r", "foot_r", leg * 0.86)};
    }

    static final Kind VAELKOR = new Kind("vaelkor", new String[]{"aura", "meltdown_aura", "meltdown_aura"}, "sword", null, 8, 62, new int[]{0x8DFF3C, 0xFF8A1E, 0xFF5A14}, new Spin[0], body("vaelkor", 7.5, 4.6),
            "idle", "attack_combo", "attack_thrust", "attack_leap", "attack_wave", "attack_rain", "attack_criticality", "attack_spin", "attack_claw", "quickstep", "phase_two", "stagger", "intro", "death", "cage", "flare", "comet", "phase_three");
    static final Kind DONAR = new Kind("donar", new String[]{"aura", "storm_aura", "storm_aura"}, "hammer", null, 14, 36, new int[]{0x7DFF5A, 0x4FB4FF, 0xBFE4FF}, new Spin[0], body("donar", 9.5, 5.6),
            "idle", "attack_combo", "attack_throw", "attack_leap", "attack_bolts", "attack_rods", "attack_spin", "attack_storm", "attack_clap", "dash", "phase_storm", "stagger", "intro", "death", "orbit", "serpent", "ragnarok", "phase_three");
    static final Kind ORLOGAR = new Kind("orlogar", new String[]{"aura", "midnight_aura", "midnight_aura"}, "lance", null, 14, 54, new int[]{0x5DFFC4, 0xA87CFF, 0xFFD878},
            new Spin[]{new Spin("arm1", 0, 1, 0, 1.1, 0, 3), new Spin("arm2", 0.3, 1, 0.2, -1.6, 0, 3)}, body("orlogar", 7.5, 4.4),
            "idle", "attack_combo", "attack_thrust", "attack_pendulum", "attack_gears", "attack_hands", "attack_chimes", "attack_echo", "attack_midnight", "time_skip", "phase_midnight", "stagger", "intro", "death", "frozen", "meteor", "eclipse", "phase_three");
    static final Kind VESPER = new Kind("vesper", new String[]{"aura", "lethal_aura", "lethal_aura"}, "blade_r", "blade_l", 5, 29, new int[]{0xB47CFF, 0xFF4F98, 0xFF3352},
            new Spin[]{new Spin("mw0l", 0, 1, 0.25, 0.16, 13, 3), new Spin("mw0r", 0, -1, -0.25, 0.16, 13, 3), new Spin("mw1l", 0, 1, -0.2, 0.16, 9, 3), new Spin("mw1r", 0, -1, 0.2, 0.16, 9, 3)}, body("vesper", 4.4, 2.8),
            "idle", "attack_flurry", "attack_dashes", "attack_fan", "attack_vials", "attack_vanish", "attack_waltz", "attack_doubles", "attack_finale", "step", "phase_lethal", "stagger", "intro", "death", "petals", "masks", "eclipse", "phase_three");
    static final Kind RUFUS = new Kind("rufus", new String[]{"aura_one", "aura_two", "aura_three", "aura_three"}, "driver", null, 20, 96, new int[]{0x5AD0FF, 0xB45CFF, 0xFF3440, 0xC8F0FF},
            new Spin[]{new Spin("orb1", 0.2, 1, 0.1, 2.4, 0, 4), new Spin("orb2", -0.2, 1, 0.3, -3.1, 0, 4)}, body("rufus", 15, 9.5),
            "idle", "combo", "stomp", "leap", "guard", "counter", "beam", "meteors", "bricks", "lance", "impale", "collapse", "gravity", "shadows", "nova", "cross", "blink", "phase_two", "phase_three", "stagger", "intro", "death", "dormant", "phase_four", "halves", "pulse", "orbitals");

    static final Kind YLEM = new Kind("ylem", new String[]{"aura_one", "aura_two", "aura_three", "aura_four", "aura_five"}, "axis", null, 22, 118, new int[]{0xFFE2A0, 0xD0A0FF, 0xCFE2FF, 0xFF8A3C, 0x5DFFF0},
            new Spin[]{new Spin("wheel", 0, 0, 1, 0.45, 0, 1), new Spin("disk", 0, -0.951, 0.309, 7, 0, 1), new Spin("nova", 0.3, 1, 0.2, 3.1, 0, 4)}, new Bone2[]{new Bone2("hips", "chest", 11), new Bone2("tail0", "tail2", 5)},
            "idle", "cleave", "impale", "starfall", "well", "orbit", "lances", "echoes", "genesis", "blink", "shift", "stagger", "intro", "death", "embody", "absent", "reform", "crunch", "death", "rise", "raise", "reap", "graves", "lament", "absent", "return", "feast");

    /** Troisieme vie : le geant ne de la lumiere, qui porte quelque chose de chacun de ses enfants (tools/atelier/ylem_titan.js). Meme entite, memes numeros d'attaque ; ceux qui ne lui servent pas renvoient a « idle ». */
    static final Kind TITAN = new Kind("titan", new String[]{"aura_one", "aura_two", "aura_one", "aura_one"}, "axis", null, 35, 189, new int[]{0xFFE2A0, 0xFFB45A, 0x7FD4FF, 0xFF7F9C},
            new Spin[]{new Spin("wheel", 0, 0, 1, 0.35, 0, 1), new Spin("gear", 0, 0, 1, -0.8, 0, 1), new Spin("hand1", 0, 0, 1, -0.5, 0, 1), new Spin("hand2", 0, 0, 1, -6, 0, 1), new Spin("h4", 0.2, 1, 0.1, 2.2, 0, 1)}, new Bone2[]{new Bone2("leg_l", "kne_l", 15), new Bone2("leg_r", "kne_r", 15), new Bone2("kne_l", "fot_l", 12), new Bone2("kne_r", "fot_r", 12), new Bone2("hips", "chest", 19)},
            "idle", "idle", "idle", "idle", "idle", "idle", "idle", "idle", "idle", "idle", "shift", "stagger", "birth", "death", "idle", "idle", "idle", "idle", "idle", "idle", "idle", "idle", "idle", "idle", "idle", "idle", "idle", "birth", "sweep", "quake", "breath", "stampede", "choir", "devour", "leap", "gust", "dial", "nova", "spit", "split", "apart", "fuse", "fallen", "reunion");

    /** Le colosse de plastique (tools/atelier/bakel_corps.js) : masse, ou lame quand sa main se remoule. */
    static final Kind BAKEL = new Kind("bakel", new String[]{"aura_one", "aura_two", "aura_three"}, "maul", "blade", 26, 52, new int[]{0xFFB43C, 0xFF4F6A, 0xFFF0C0},
            new Spin[]{new Spin("screw", 0, 1, 0, 5, 0, 1)}, body("bakel", 14, 8.5),
            "idle", "maul", "lunge", "melt", "spit", "cast", "press", "spin", "clap", "ooze", "phase_two", "stagger", "intro", "death", "threads", "boil", "mould", "phase_three");

    /** Os arraches quand Ylem releve ce boss (UraniumBosses.WRECK), puis tete, cou tordu (degres) et buste penche. */
    static final Map<String, String[]> TORN = Map.of("vaelkor", new String[]{"forearm_l", "halo_blade1", "halo_blade2", "rods"}, "donar", new String[]{"forearm_l", "coil_l"}, "orlogar", new String[]{"forearm_l", "arm1", "gear_big", "hammer"},
            "vesper", new String[]{"mw0l", "mw1l", "mw1r"}, "rufus", new String[]{"pauldron_l", "rod_l1", "rod_l2", "rod_l4", "rod_l5", "rod_r3", "brick_1", "brick_4", "brick_5", "brick_8", "brick_10", "jaw"});

    static final Map<String, Kind> ALL = new HashMap<>();
    static { for (Kind k : new Kind[]{VAELKOR, DONAR, ORLOGAR, VESPER, RUFUS, YLEM, TITAN, BAKEL}) ALL.put(k.id, k); }

    static Kind of(Entity e) {
        return e instanceof VaelkorEntity ? VAELKOR : e instanceof ThoriumbossEntity ? DONAR : e instanceof OrlogarEntity ? ORLOGAR : e instanceof VesperEntity ? VESPER : e instanceof DemonCoreEntity ? RUFUS : e instanceof YlemEntity ? UraniumBosses.phase(e) >= 19 ? TITAN : YLEM : e instanceof BakelEntity ? BAKEL : null;
    }
}
