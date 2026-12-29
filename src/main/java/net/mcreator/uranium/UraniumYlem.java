package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Ylem, the First Matter : le boss ultime (element MCreator Ylem, 2026-12-26). Code personnalise verrouille.
 * « Ylem » est le vrai mot des physiciens Gamow et Alpher pour la matiere d'avant les atomes : tout en vient, donc il a tous les boss en lui.
 *
 * Neuf phases (donnee « phase ») :
 *   1      lui-meme, avec Axis, sa lame
 *   2 a 7  un boss a la fois (Vaelkor, Donar, Orlogar, Vesper, Rufus, Uriel) : il se TRANSFORME en lui, puis revient avec ses propres attaques ;
 *          ensuite il rechange de forme quand il veut, parmi celles deja montrees
 *   8      les deux en meme temps : lui, et une forme a ses cotes
 *   9      The Big Crunch : l'arene se referme
 * Puis il tombe, on croit que c'est fini (FALL)... et il se releve (RISE). Deuxieme vie, neuf phases de plus (10 a 18, step() les ramene a 1..9) :
 *   10       ce qui reste de lui, avec sa faux : moisson, tombes, complainte, et toutes ses anciennes attaques en pire
 *   11 a 16  il se ramasse en une petite boule, une tombe sort la ou il se tenait, un des six boss en emerge EN MORCEAUX (poise = UraniumBosses.WRECK) et la boule le possede :
 *            jamais les deux en meme temps. Un cadavre a sa propre resistance (Wreck.left) et une signature a lui (signature)
 *   17       il saute d'un cadavre a l'autre sans reprendre corps ; 18 : l'arene se referme encore, tout tombe
 * Alors une grande tombe s'ouvre (FEAST) : ses six enfants en sortent, terrifies, il en sort derriere eux et les AVALE un par un. Troisieme vie, quatre phases (19 a 22) :
 *   un geant qui porte quelque chose de chacun (UraniumForge.TITAN), onze attaques a lui (28 a 38), et le choeur des six.
 *   21       a la moitie de sa vie il se DIVISE (split, demande de dolbe du 2026-12-28) : Orage (phase 21, l'entite d'origine) porte Vaelkor, Donar et Orlogar ;
 *            Aurore (phase 23, une deuxieme entite : twin) porte Vesper, Rufus et Uriel. Une barre de vie chacun, jamais deux grandes attaques a la fois (grand)
 *   22       des que l'une tombe, l'autre la reprend (reunite, union, reunion) : il est entier, il deborde de feu et l'arene se resserre
 * Le butin ne tombe qu'a la vraie fin (DEATH).
 *
 * Une forme est la vraie entite du boss (poise = UraniumBosses.ASPECT) : son propre code l'anime et la fait attaquer, dans sa derniere phase (Fight.embody).
 * Elle n'a pas de vie : tout ce qu'elle recoit va a Ylem (through). Tout ce que Ylem et ses formes infligent est multiplie par force().
 * Corps et animations : tools/atelier/ylem_corps.js. Dimension, temple et invocation : UraniumGenesis.
 * Test : /summon uranium:ylem   puis   /data merge entity @e[type=uranium:ylem,limit=1] {Dataattack:8}   ou   {Health:500f}
 * Reglages : FORCE, FORCE_DEAD, HARD, NEXT, CORPSE, DMG_*. Aller droit a la deuxieme vie : {Dataphase:9,Health:1f} puis un coup, ou {Dataattack:19}.
 */
public final class UraniumYlem extends UraniumBosses.Fight {
    static final int CLEAVE = 1, IMPALE = 2, STARFALL = 3, WELL = 4, ORBIT = 5, LANCES = 6, ECHOES = 7, GENESIS = 8, BLINK = 9, SHIFT = 10, STAGGER = 11, INTRO = 12, DEATH = 13, EMBODY = 14, ABSENT = 15, REFORM = 16, CRUNCH = 17,
            FALL = 18, RISE = 19, RAISE = 20, REAP = 21, GRAVES = 22, LAMENT = 23, POSSESS = 24, RETURN = 25,
            FEAST = 26, BIRTH = 27, SWEEP = 28, QUAKE = 29, BREATH = 30, STAMPEDE = 31, CHOIR = 32, DEVOUR = 33, POUNCE = 34, GUST = 35, DIAL = 36, NOVA = 37, SPIT = 38, SPLIT = 39, APART = 40, FUSE = 41, FALLEN = 42, REUNION = 43;
    /** Tick du rugissement dans RISE, apres son monologue. */
    static final int ROAR = 512;
    /** Encore releves le 2026-12-29 (demande de Frivolus : plus complique, memes phases) : +20 a 25 % de degats, +30 % de vie. Releves le 2026-12-26 : les armures du mod valent maintenant 3 a 4 fois la netherite. FORCE : degats infliges ; HARD : degats recus (1024 PV au maximum dans le jeu, donc environ 2400 en vrai). */
    static final float FORCE = 2.7f, FORCE_DEAD = 3.5f, FORCE_WRECK = 3.0f, HARD = 0.32f;
    /** Troisieme vie : degats infliges, degats recus, fins de phase, echelle de sa boite (le corps est dessine a sa taille). */
    static final float FORCE_TITAN = 3.9f, HARD_TITAN = 0.23f, WIDE = 1.9f;
    /** Chaque moitie : degats infliges et recus (sa barre pleine vaut environ un quart de la troisieme vie). Ecart entre les deux quand il se divise. */
    static final float FORCE_HALF = 2.9f, HARD_HALF = 0.85f, GAP = 9;
    /** Fins des phases 19 et 20, puis vie qui lui reste quand il se rejoint (22). La phase 21 a ses deux barres a elle. */
    static final float[] NEXT_TITAN = {1, 0.75f, 0.50f, 0.35f, 0};
    /** FEAST : la boule de lumiere eclate a FULL (les autres instants sont dans feast et dans ylem_corps.js). */
    static final int FULL = 900;
    static final float DMG_REAPER = 26, DMG_HAMMER = 28, DMG_BREATH = 13, DMG_CHARGE = 26, DMG_MAW = 40, DMG_FALL = 34, DMG_FEATHER = 15, DMG_HOUR = 26;
    /** Resistance d'un boss releve en morceaux (un coup compte pour 12 au plus), par joueur seul. */
    static final float CORPSE = 390;
    /** NEXT[p] : part de vie a laquelle la phase p se termine. */
    static final float[] NEXT = {1, 0.90f, 0.79f, 0.68f, 0.57f, 0.46f, 0.35f, 0.24f, 0.08f, 0};
    static final float DMG_CUT = 17, DMG_SLAM = 24, DMG_STAB = 26, DMG_STAR = 16, DMG_WELL = 30, DMG_ORB = 12, DMG_LANCE = 15, DMG_BLINK = 22, DMG_GENESIS = 42, DMG_RING = 10, DMG_GRAVE = 18, DMG_TOLL = 20, DMG_SOUL = 5;
    static final int WHITE = 0xF8F4FF, SAFE = 0x7FE0FF, SOUL = 0x5DFFF0;

    /** Phase dans sa vie : 10 -> 1, 18 -> 9, 19 -> 1. */
    static int step(int phase) { return phase == 23 ? 3 : phase > 18 ? phase - 18 : phase > 9 ? phase - 9 : phase; }
    static boolean titan(int phase) { return phase > 18; }
    /** La deuxieme moitie (Aurore), utilisable des deux cotes. */
    static boolean twin(Entity e) { return e instanceof net.mcreator.uranium.entity.YlemEntity && UraniumBosses.phase(e) == 23; }
    static boolean half(int phase) { return phase == 21 || phase == 23; }
    static float force(Entity src) { return src instanceof net.mcreator.uranium.entity.YlemEntity && half(UraniumBosses.phase(src)) ? FORCE_HALF : titan(UraniumBosses.phase(src)) ? FORCE_TITAN : UraniumBosses.wreck(src) ? FORCE_WRECK : UraniumBosses.aspect(src) || UraniumBosses.phase(src) < 10 ? FORCE : FORCE_DEAD; }
    static int blend(int a, int b) { return (a >> 16 & 255) + (b >> 16 & 255) >> 1 << 16 | (a >> 8 & 255) + (b >> 8 & 255) >> 1 << 8 | (a & 255) + (b & 255) >> 1; }

    /** Une forme : entite, derniere phase, couleur, titre, musique, sa capacite ultime (la premiere chose que fait son cadavre), puis ses attaques les plus fortes (toujours jouees). */
    record Mask(String id, int form, int color, int title, String theme, int ult, int... cues) {}
    static final Mask[] MASKS = {
        new Mask("vaelkor", 3, 0xFF8A1E, 41, "vaelkor_phase3", UraniumBosses.CRIT, 16, 15, UraniumBosses.CRIT), new Mask("thoriumboss", 3, 0x4FB4FF, 42, "thorium_phase3", UraniumDonar.STORM, 15, 16, 14), new Mask("orlogar", 3, 0x5DFFC4, 43, "orlogar_phase3", UraniumOrlogar.MIDNIGHT, 14, 16, 15),
        new Mask("vesper", 3, 0xFF4F98, 44, "vesper_phase3", UraniumVesper.FINALE, 15, 14, UraniumVesper.FINALE), new Mask("demon_core", 4, 0xFF3440, 45, "rufus_phase4", UraniumRufus.NOVA, 26, 25, UraniumRufus.CROSS), new Mask("uriel", 4, 0xFFD98A, 46, "uriel_phase4", UraniumUriel.COUNTDOWN, UraniumUriel.SUNS, UraniumUriel.SPLIT, UraniumUriel.APOCALYPSE)};
    /** Attaque unique des echos (ombres), par boss ; Uriel n'a pas d'ombre. */
    static final int[][] ECHO = {{UraniumBosses.LEAP, UraniumBosses.WAVE, UraniumBosses.SPIN}, {UraniumDonar.LEAP, UraniumDonar.SPIN}, {UraniumOrlogar.THRUST, UraniumOrlogar.PENDULUM}, {UraniumVesper.DASHES, UraniumVesper.FAN}, {UraniumRufus.LANCE, UraniumRufus.LEAP}};

    static int hue(int phase) { return titan(phase) ? phase == 21 ? 0x6FC4FF : phase == 23 ? 0xFF7A9C : phase == 22 ? 0xFF6A28 : 0xFFB648 : phase >= 10 ? phase >= 11 && phase <= 16 ? blend(MASKS[phase - 11].color, SOUL) : phase == 18 ? 0xC8FFF8 : SOUL : phase <= 1 ? 0xFFE2A0 : phase <= 7 ? MASKS[phase - 2].color : phase == 8 ? 0xCFE2FF : 0xFF8A3C; }

    // ================================================================== liens entre Ylem et ses formes
    private static final Map<Entity, UraniumYlem> MASTER = new WeakHashMap<>();
    static UraniumYlem of(Entity aspect) { return MASTER.get(aspect); }
    boolean holds(Entity e) { return (e == form || e == ally || corpse(e) != null) && b.isAlive() && !b.isRemoved(); }

    /** Un coup porte a une forme blesse Ylem. */
    static void through(LivingEntity aspect, DamageSource s, float amount) {
        UraniumYlem y = of(aspect);
        if (y == null || !y.holds(aspect) || !(aspect.level() instanceof ServerLevel l) || UraniumBosses.isBoss(s.getEntity()) || s.getEntity() == null) return;
        Wreck w = y.corpse(aspect);
        if (w != null) { y.chip(w, l, s, amount); return; }
        if (y.b.hurtServer(l, s, amount)) aspect.hurtTime = aspect.hurtDuration = 10;
    }

    /** Un boss releve en morceaux. */
    static final class Wreck { Mob m; int who, t, hitAt; float left; }

    /** Une tombe : des blocs decoratifs qui montent du sol, une dalle qui bascule, et tout redescend quand le mort retombe. */
    final class Tomb {
        record Part(Entity e, double f, double r, double u, double sx, double sy, double sz, net.minecraft.world.level.block.state.BlockState st) {}
        final Vec3 at;
        final float yaw;
        final double k;
        final List<Part> parts = new ArrayList<>();
        Part lid;

        Tomb(Vec3 at, float yaw, int who) { this(at, yaw, who, who == 4 ? 1.6 : who == 5 ? 1.3 : 1.1); }

        Tomb(Vec3 at, float yaw, int who, double k) {
            this.at = at;
            this.yaw = yaw;
            this.k = k;
            var stone = Blocks.POLISHED_DEEPSLATE.defaultBlockState();
            var tile = Blocks.CHISELED_DEEPSLATE.defaultBlockState();
            var lamp = Blocks.SOUL_LANTERN.defaultBlockState();
            for (int s = -1; s <= 1; s += 2) { add(0, s * 1.5, 0, 0.5, 0.8, 5.4, stone); add(-3.0, s * 1.35, 0, 0.7, 3.4, 0.7, Blocks.DEEPSLATE_TILES.defaultBlockState()); add(2.5, s * 1.5, 0.8, 0.7, 0.7, 0.7, lamp); }
            add(2.5, 0, 0, 3.4, 0.8, 0.5, stone);
            add(-3.0, 0, 0, 2.2, 4.2, 0.55, Blocks.DEEPSLATE_BRICKS.defaultBlockState()); // la stele
            add(-3.0, 0, 4.2, 1.5, 0.6, 0.55, tile);
            add(-2.85, 0, 2.3, 1.0, 1.0, 0.5, UraniumGenesis.light(who)); // la lumiere de celui qui y dort
            add(-2.8, 0, 1.1, 1.5, 0.35, 0.4, Blocks.BONE_BLOCK.defaultBlockState());
            lid = add(0, 0, 0.8, 2.7, 0.35, 4.9, tile);
        }

        Part add(double f, double r, double u, double sx, double sy, double sz, net.minecraft.world.level.block.state.BlockState st) {
            Entity e = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED);
            if (e == null) return null;
            Part p = new Part(e, f * k, r * k, u * k, sx * k, sy * k, sz * k, st);
            put(p, -7 * k, 0, 0, 0);
            l.addFreshEntity(e);
            parts.add(p);
            return p;
        }

        void put(Part p, double down, double tilt, double slide, int interp) { UraniumBosses.display(l, p.e, UraniumBosses.local(at, yaw, p.f, p.r, 0), p.st, p.sx, p.sy, p.sz, p.u + down + slide, -Math.toRadians(yaw), tilt, interp, false); }
        void rise() { for (Part p : parts) put(p, 0, 0, 0, 24); }
        /** La dalle saute d'un coup, retombe a cote et se plante de travers. */
        void burst() { if (lid == null) return; put(lid, 11, -2.2, 0, 5); UraniumBosses.later(6, () -> UraniumBosses.display(l, lid.e, UraniumBosses.local(at, yaw, lid.f, lid.r + 8.5 * 1.0, 0), lid.st, lid.sx, lid.sy, lid.sz, 0.6, -Math.toRadians(yaw) + 0.5, -0.55, 8, false)); }
        void open() { if (lid != null) put(lid, 0, -1.15, 1.6 * k, 9); }
        void gone() { for (Part p : parts) { put(p, -7 * k, 0, 0, 22); UraniumBosses.later(26, p.e::discard); } }
    }
    final List<Wreck> wrecks = new ArrayList<>();
    int wreckCd, lastWreck = -1, again;
    Wreck corpse(Entity e) { for (Wreck w : wrecks) if (w.m == e) return w; return null; }
    /** Flaques de feu d'ame. */
    static final class Ember { Vec3 c; double r; int life, age; }
    final List<Ember> embers = new ArrayList<>();
    boolean dead() { return phase() > 9; }
    boolean titan() { return phase() > 18; }
    /** shown : la cinematique de possession a deja ete jouee ; torn : son cadavre vient d'etre detruit par les joueurs ; hops : cadavres a enchainer. */
    boolean shown, torn;
    int hops, signCd, lent;
    /** Ses deux moities : lord est vide chez l'entite d'origine, twin vide chez l'autre. */
    UraniumYlem lord, twin;
    Tomb tomb;
    /** Entites immobiles : cadavre qui sort de terre, apparitions du monologue. */
    static final java.util.Set<Entity> STILL = Collections.newSetFromMap(new WeakHashMap<>());
    final List<Mob> ghosts = new ArrayList<>();
    static void hold(Mob m) {
        m.setNoGravity(true);
        m.noPhysics = true;
        m.setDeltaMovement(Vec3.ZERO);
        m.setYBodyRot(m.getYRot());
        m.setYHeadRot(m.getYRot());
        if (m.level() instanceof ServerLevel l) for (ServerPlayer p : l.players()) m.stopSeenByPlayer(p);
    }
    void wake(Mob m) { STILL.remove(m); m.noPhysics = false; m.setNoGravity(false); }
    int step() { return step(phase()); }

    Mob form, ally;
    int mask = -1, formT, allyT, allyCd = 60, recast, echoCd = 200, genesisCd = 260, chain, players = 1, lastAlly = -1;
    float formHp;
    double limit = UraniumGenesis.RADIUS;
    Vec3 home, spot;
    float aimYaw;
    final List<Vec3> safe = new ArrayList<>(), slide = new ArrayList<>();
    final List<Orb> orbs = new ArrayList<>();
    final List<Beam> beams = new ArrayList<>();
    final Map<Entity, Integer> burned = new HashMap<>();

    UraniumYlem(Mob m) { super(m); }

    @Override int introId() { return INTRO; }
    @Override int phaseId() { return SHIFT; }
    @Override int staggerId() { return STAGGER; }
    @Override int deathId() { return DEATH; }
    @Override int length(int a) { if (titan()) return (int) UraniumForge.TITAN.rig().clips.get(UraniumForge.TITAN.clip(a)).len; var c = UraniumForge.YLEM.rig().clips.get(UraniumForge.YLEM.clip(a)); return c == null ? 40 : (int) c.len; }
    @Override boolean untouchable() { return atk == INTRO || atk == SHIFT || atk == DEATH || atk == FALL || atk == RISE || atk == EMBODY || atk == REFORM && t < 17 || atk == RAISE && t > 5 || atk == RETURN && t < 28 || atk == FEAST || atk == BIRTH || atk >= SPLIT || atk == POUNCE && t > 23 && t < 70; }
    @Override int color() { return hue(phase()); }
    @Override float poiseFactor() { return atk == POSSESS ? 0 : atk == GENESIS || atk == WELL || atk == DEVOUR || atk == NOVA ? 0.75f : 0.42f; }

    int phase() { return UraniumBosses.phase(b); }
    boolean arena() { return UraniumGenesis.in(l); }
    Vec3 floor(Vec3 p) { return new Vec3(p.x, arena() ? home.y : UraniumBosses.ground(l, p.x, p.y, p.z), p.z); }
    Vec3 heart() { return titan() ? UraniumBosses.local(pos(), yaw(), 1.2, 0, 13.4) : UraniumBosses.local(pos(), yaw(), 0.6, 0, 7); }
    void snd(String s, double v, double p) { UraniumBosses.sound(l, pos(), s, (float) v, (float) p); }
    void fx(int k, Vec3 p, double a, double c, double d, int dur, int col) { UraniumBosses.fx(l, k, p, a, c, d, dur, col); }
    List<ServerPlayer> foes(double r) { List<ServerPlayer> o = new ArrayList<>(); for (ServerPlayer p : l.players()) if (UraniumBosses.valid(p) && p.position().subtract(home).horizontalDistance() < r) o.add(p); return o; }
    /** La phase est finie : il doit changer avant de perdre plus de vie. */
    boolean due() { int p = step(); if (titan()) return p < 3 && b.getHealth() <= NEXT_TITAN[p] * b.getMaxHealth(); return p < 9 && b.getHealth() <= NEXT[p] * b.getMaxHealth(); }

    // ================================================================== boucle
    @Override void tick() {
        l = (ServerLevel) b.level();
        if (lord != null) { // la deuxieme moitie ne vit que par la premiere
            if (lord.twin != this || lord.b.isRemoved()) { b.discard(); return; }
            for (ServerPlayer p : l.players()) b.stopSeenByPlayer(p); // les deux vies sont dessinees dans une seule barre
        } else {
            if (twin != null && twin.b.isRemoved()) twin = null; // supprimee par une commande
            if (phase() == 21 && twin == null && atk != REUNION && atk != DEATH) set(REUNION);
        }
        if (home == null) home = arena() ? UraniumGenesis.CENTER : pos();
        boolean away = started ? l.getGameTime() - seenAt > 200 : phase() > 0;
        seenAt = l.getGameTime();
        if (!started) {
            started = true;
            if (away && UraniumBosses.attack(b) == DEATH) { set(DEATH); away = false; }
            else UraniumBosses.data(b, 0, 0);
        }
        if (away && atk != DEATH) { giveUp(); return; } // monde recharge en plein combat
        int ask = UraniumBosses.attack(b);
        if (ask != atk && ask != 0 && atk != DEATH && atk != ABSENT && atk != POSSESS) start(ask); // test par commande
        t++;
        sinceHit++;
        two = true;
        if (sinceHit > 120 && poise > 0) poise = Math.max(0, poise - 0.3f);
        UraniumBosses.data(b, 2, (int) poise);
        tickWaves();
        tickOrbs();
        tickBeams();
        tickMalice();
        tickEmbers();
        findTarget();
        if (phase() == 0) {
            UraniumBosses.data(b, 1, 1);
            players = Math.max(1, foes(60).size());
            b.setHealth(b.getMaxHealth());
            b.setPersistenceRequired();
            set(INTRO);
        }
        if (lonely > 160 && atk != DEATH && atk != FALL && atk != FEAST) { giveUp(); return; }
        if (form == null) recast--;
        echoCd--;
        genesisCd--;
        allies();
        corpses();
        closing();
        if (atk == 0) { if (due()) start(phase() == 20 ? SPLIT : SHIFT); else prowl(); }
        else {
            run();
            if (atk != 0 && atk != DEATH && atk != ABSENT && atk != POSSESS && t >= length(atk)) finishAttack();
        }
        if (b.isRemoved()) return;
        hover();
        spaced();
        b.setYBodyRot(b.getYRot());
        b.setYHeadRot(b.getYRot());
        if (atk != ABSENT && !b.isInvisible() && t % 3 == 0) UraniumBosses.parts(l, UraniumBosses.dust(color(), 2), pos().add(0, 5.5, 0), 3, 2.4, 0.01);
    }

    void finishAttack() {
        int was = atk, p = step();
        boolean dead = dead();
        if (half(phase())) { end(12 + rnd.nextInt(10)); return; } // ils sont deux : chacun laisse respirer
        if (titan()) { end(p == 4 ? 3 : 11 - p * 3 + rnd.nextInt(5)); if (was == BIRTH || was == SHIFT || was == REUNION) cooldown = 6; return; }
        end(p >= 9 ? 3 : p == 8 ? 3 + rnd.nextInt(4) : 8 - p / 2 + rnd.nextInt(6));
        // mort, il se sert aussi lui-meme de ce que ses six enfants savaient faire
        if (dead && (was == CLEAVE || was == IMPALE || was == REAP || was == GRAVES || was == LAMENT) && ++lent % (p == 9 ? 2 : 3) == 0) { int who = rnd.nextInt(6); fx(UraniumBosses.RAYS, heart(), 7, 0, 0, 20, MASKS[who].color); signature(who, floor(pos())); }
        if (was == INTRO) cooldown = 14;
        if (was == RISE) { cooldown = 10; chain = GRAVES; }
        if (was == RETURN) { wreckCd = p == 8 ? 140 : 460; if (torn && !due()) { torn = false; breakPosture(); return; } torn = false; }
        if (dead && was == SHIFT && p >= 2 && p <= 8) { mask = Math.min(5, p - 2); hops = p == 8 ? 1 : 0; chain = RAISE; return; }
        if (was == SHIFT && p >= 2 && p <= 7) { mask = p - 2; recast = 900; chain = EMBODY; }
        if (was == SHIFT && p == 9) chain = CRUNCH;
    }

    /** Il flotte toujours a la meme hauteur et ne quitte pas l'arene. */
    void hover() {
        b.setNoGravity(true);
        b.noPhysics = true;
        b.fallDistance = 0;
        if (atk == ABSENT || atk == POSSESS) return;
        Vec3 v = b.getDeltaMovement();
        b.setDeltaMovement(v.x, Mth.clamp((home.y - b.getY()) * 0.4, -1, 1), v.z);
        fence(b);
    }

    void fence(Mob m) {
        double x = m.getX() - home.x, z = m.getZ() - home.z, r = Math.hypot(x, z), max = Math.max(8, limit - (m == b && titan() ? 7 : 3));
        if (r > max) m.setPos(home.x + x / r * max, m.getY(), home.z + z / r * max);
        if (m.getY() < home.y - 3) { m.setPos(m.getX(), home.y + 0.1, m.getZ()); m.setDeltaMovement(Vec3.ZERO); m.fallDistance = 0; }
    }

    @Override void set(int a) {
        super.set(a);
        b.setNoGravity(true);
        burned.clear();
    }

    @Override void findTarget() {
        super.findTarget();
        if (lonely > 0 && !foes(70).isEmpty()) lonely = 0;
    }

    void glide(double x, double z) { b.setDeltaMovement(x, b.getDeltaMovement().y, z); }
    void still() { glide(0, 0); }

    @Override void prowl() {
        if (chain != 0 && t >= 3) { int c = chain; chain = 0; if (c == EMBODY || c == CRUNCH || c == RAISE || target != null) { start(c); return; } }
        if (target == null) { still(); return; }
        double d = dist(), sp = 0.20 + 0.018 * step() + (dead() ? 0.05 : 0);
        if (titan()) { // il marche : lourd, mais ses pas couvrent du terrain
            face(3.5f + step());
            Vec3 f = UraniumBosses.dir(yaw());
            if (d > 13) glide(f.x * (sp + 0.02), f.z * (sp + 0.02)); else glide(f.x * 0.04, f.z * 0.04);
            if (b.tickCount % 20 == 0 && d > 13) { snd("item.mace.smash_ground", 3, 0.4); shake(0.45, 8); }
            if (--cooldown <= 0) chooseTitan(d);
            return;
        }
        face(6 + step() * 0.5f + (dead() ? 2 : 0));
        Vec3 f = UraniumBosses.dir(yaw());
        if (rnd.nextInt(40) == 0) strafe = -strafe;
        if (d > 9) glide(f.x * sp, f.z * sp);
        else { double k = d < 5 ? -0.12 : 0; glide(-f.z * 0.12 * strafe + f.x * k, f.x * 0.12 * strafe + f.z * k); }
        if (--cooldown <= 0) choose(d);
    }

    @Override void choose(double d) {
        int p = phase();
        if (dead()) { chooseDead(d); return; }
        if (p >= 2 && p <= 7 && recast <= 0) { // il rechange de forme, parmi celles qu'on a deja vues
            int n = p - 1, i = rnd.nextInt(n);
            mask = i == mask && n > 1 ? (i + 1) % n : i;
            recast = 800;
            start(EMBODY);
            return;
        }
        if (p >= 4 && genesisCd <= 0) { genesisCd = p >= 8 ? 1000 : 1400; start(GENESIS); return; }
        if (p >= 2 && echoCd <= 0) { echoCd = p >= 9 ? 240 : p == 8 ? 420 : 460; start(ECHOES); return; }
        // il punit celui qui se soigne
        if (punish(d)) return;
        if (d < 11) start(pick(CLEAVE, 7, WELL, 2, ORBIT, 2, LANCES, 2, BLINK, 2, STARFALL, 1));
        else start(pick(IMPALE, 6, BLINK, 4, STARFALL, 3, ORBIT, 2, LANCES, 2, WELL, 2));
        if (p >= 3 && (atk == BLINK || atk == CLEAVE || atk == IMPALE) && rnd.nextInt(100) < 45 + p * 5) chain = pick(BLINK, 4, CLEAVE, 3, IMPALE, 3); // il enchaine
    }

    /** Deuxieme vie : ses trois nouvelles attaques d'abord, et presque toujours un enchainement. */
    void chooseDead(double d) {
        int s = step();
        if (genesisCd <= 0) { genesisCd = s >= 8 ? 900 : 1200; start(GENESIS); return; }
        if (echoCd <= 0) { echoCd = 420; start(ECHOES); return; }
        if (punish(d)) return;
        if (d < 12) start(pick(REAP, 6, CLEAVE, 5, GRAVES, 4, LAMENT, 3, WELL, 2, ORBIT, 2, LANCES, 2, BLINK, 2));
        else start(pick(GRAVES, 5, IMPALE, 5, LAMENT, 4, BLINK, 4, STARFALL, 3, ORBIT, 2, LANCES, 2, WELL, 2));
        again = atk == BLINK || atk == IMPALE ? 1 + rnd.nextInt(2) : 0; // il recommence aussitot, une ou deux fois
        if ((atk == CLEAVE || atk == GRAVES || atk == REAP) && rnd.nextInt(100) < 60 + s * 4) chain = pick(BLINK, 4, REAP, 3, IMPALE, 3, CLEAVE, 2);
    }

    @Override void run() {
        switch (atk) {
            case FEAST -> feast();
            case BIRTH -> birth();
            case SWEEP -> sweep();
            case QUAKE -> quake();
            case BREATH -> breath();
            case STAMPEDE -> stampede();
            case CHOIR -> choir();
            case DEVOUR -> devour();
            case POUNCE -> pounce();
            case GUST -> gust();
            case DIAL -> dial();
            case NOVA -> nova();
            case SPIT -> spit();
            case SPLIT -> split();
            case APART -> apart();
            case FUSE, FALLEN -> union();
            case REUNION -> reunion();
            case FALL -> fall();
            case RISE -> rise();
            case RAISE -> raise();
            case POSSESS -> possess();
            case RETURN -> comeBack();
            case REAP -> reap();
            case GRAVES -> graves();
            case LAMENT -> lament();
            case CLEAVE -> cleave();
            case IMPALE -> impale();
            case STARFALL -> starfall();
            case WELL -> well();
            case ORBIT -> orbit();
            case LANCES -> lances();
            case ECHOES -> echoes();
            case GENESIS -> genesis();
            case BLINK -> blink();
            case SHIFT -> shift();
            case STAGGER -> { still(); if (t == 18) { crash(floor(pos()), 1.2); } if (t % 6 == 0) UraniumBosses.parts(l, ParticleTypes.END_ROD, heart(), 8, 1, 0.08); }
            case INTRO -> intro();
            case DEATH -> finish();
            case EMBODY -> embodying();
            case ABSENT -> absent();
            case REFORM -> reform();
            case CRUNCH -> crunch();
            default -> { }
        }
    }

    // ================================================================== degats recus
    @Override float incoming(float amount, Entity src) {
        int p = step();
        if (src instanceof LivingEntity && src.position().subtract(pos()).horizontalDistance() > 17) shots += UraniumGuns.shooting() ? 1 : 3;
        float eff = super.incoming(amount, src) * (half(phase()) ? HARD_HALF : titan() ? HARD_TITAN : HARD) / (1 + 0.5f * (players - 1)), least = titan() ? p < 3 ? NEXT_TITAN[p] * b.getMaxHealth() - 1 : 0 : p < 9 ? NEXT[p] * b.getMaxHealth() - 1 : 0; // aucune phase ne peut etre sautee
        return Math.max(0, Math.min(eff, b.getHealth() - least));
    }

    /** Posture brisee pendant une transformation : la forme se dechire et il retombe. */
    @Override void breakPosture() {
        chain = 0;
        if (form != null) { Vec3 p = form.position(); dismiss(form); form = null; b.setInvisible(false); b.setPos(p.x, home.y, p.z); }
        orbs.clear();
        beams.clear();
        arcs.clear();
        unseal();
        again = 0;
        super.breakPosture();
    }

    // ================================================================== outils
    void crash(Vec3 c, double power) {
        UraniumBosses.sound(l, c, "item.mace.smash_ground_heavy", 3, 0.6f);
        UraniumBosses.sound(l, c, "entity.generic.explode", 2, 0.8f);
        shake(power, 12);
    }

    void swing(double pitch) { snd("entity.player.attack.sweep", 3, pitch * 0.6); snd("item.trident.riptide_2", 1.6, pitch); }

    /** Axis touche ce que la lame traverse vraiment entre deux ticks. */
    void blade(int id, float dmg, double push, double lift) {
        window(id);
        UraniumForge.Kind k = UraniumForge.YLEM;
        for (double q = 0; q < 1; q += 0.2) {
            Vec3 g = k.blade(atk, t - 1 + q, 0, false, pos(), yaw()), z = k.blade(atk, t - 1 + q, 0, true, pos(), yaw());
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(g, z).inflate(1.4))) {
                if (!UraniumBosses.valid(e) || hit.contains(e)) continue;
                AABB x = e.getBoundingBox().inflate(0.7);
                if (!x.contains(g) && !x.contains(z) && x.clip(g, z).isEmpty()) continue;
                hit.add(e);
                Vec3 d = e.position().subtract(pos()).multiply(1, 0, 1).normalize();
                if (UraniumBosses.hurt(l, b, e, dmg, new Vec3(d.x * push, lift, d.z * push), 0)) { UraniumBosses.sound(l, e.position(), "entity.player.attack.crit", 1.4f, 0.5f); fx(UraniumBosses.SHAKE, e.position(), 0.4, 0, 0, 6, 0); }
            }
        }
    }

    /** Impact au sol annonce ou non : colonne, eclats, onde. */
    void impact(Vec3 c, double r, float dmg, double wave) {
        window(90 + t);
        area(c, r, 3.5, dmg, 1.0, 0.6, 0);
        if (wave > 0) shock(c, r * 0.6, wave, 0.68, DMG_RING, color());
        fx(UraniumBosses.PILLAR, c, Math.min(2.4, r * 0.45), 16, 0, 14, color());
        if (titan()) fx(UraniumBosses.RING, c, 1, r * 1.5, 1.6, 12, color()); else fx(UraniumBosses.SPHERE, c.add(0, 1, 0), 0.5, r * 1.4, 0, 10, WHITE); // le geant est deja clair : pas d'eblouissement par-dessus
        UraniumBosses.rocks(l, c, r * 0.8, 14, 16, rnd);
        crash(c, 1.3);
        if (dead()) { ember(c, r * 0.7, 80); UraniumBosses.later(13, () -> { if (b.isAlive() && atk != FALL && atk != DEATH && wave > 0) shock(c, r * 0.6, wave, 0.80, DMG_RING, SOUL); }); }
    }

    /** Une etoile tombe apres un avertissement au sol. */
    void star(Vec3 at, double r, int wait, float dmg, int col) {
        Vec3 p = floor(at);
        if (p.subtract(home).horizontalDistance() > UraniumGenesis.RADIUS + 1) return;
        fx(UraniumBosses.CIRCLE, p, r, 0, 0, wait, col);
        Vec3 s = p.add(rnd.nextDouble() * 10 - 5, 34, rnd.nextDouble() * 10 - 5), v = p.subtract(s).scale(1.0 / wait);
        fx(UraniumBosses.QUILL, s, v.x, v.y, v.z, wait, col);
        UraniumBosses.later(wait, () -> {
            if (!b.isAlive() || atk == DEATH || atk == FALL || atk == STAGGER) return;
            fx(UraniumBosses.PILLAR, p, r * 0.5, 10, 0, 9, col);
            fx(UraniumBosses.SPHERE, p.add(0, 0.6, 0), 0.4, r * 1.2, 0, 9, WHITE);
            fx(UraniumBosses.SHAKE, p, 0.3, 0, 0, 7, 0);
            UraniumBosses.sound(l, p, "entity.generic.explode", 1.3f, 1.3f);
            UraniumBosses.sound(l, p, "block.amethyst_block.break", 1.6f, 0.6f);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(r + 1, 4, r + 1))) if (UraniumBosses.valid(e) && e.position().subtract(p).horizontalDistance() < r + e.getBbWidth() / 2) UraniumBosses.hurt(l, b, e, dmg, new Vec3(0, 0.45, 0), 0);
            if (dead() && rnd.nextInt(5) < 2) ember(p, r * 0.8, 70);
        });
    }

    boolean cool(Entity e, int ticks) { if (burned.getOrDefault(e, -999) > b.tickCount - ticks) return false; burned.put(e, b.tickCount); return true; }

    // ------------------------------------------------------------------ astres en spirale, lames de lumiere tournantes
    static final class Orb { Vec3 c, at; double a, w, v; int age, life, color; boolean white; ServerPlayer back; }

    void tickOrbs() {
        ServerPlayer from = null;
        for (Iterator<Orb> it = orbs.iterator(); it.hasNext(); ) {
            Orb o = it.next();
            if (o.back != null) { if (returning(o)) { from = o.back; it.remove(); } continue; }
            if (++o.age > o.life) { it.remove(); continue; }
            double r = 3 + o.v * o.age, a = o.a + o.w * o.age;
            Vec3 p = o.c.add(Math.cos(a) * r, 1.2, Math.sin(a) * r);
            o.at = p;
            if (o.white && struck(o)) continue;
            fx(UraniumBosses.SPHERE, p, o.white ? 1.6 : 1.25, 1.0, 0, 3, o.color);
            if (o.age % 4 == 0) UraniumBosses.parts(l, UraniumBosses.dust(o.color, 1.6f), p, 4, 0.3, 0.01);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(1.5))) if (UraniumBosses.valid(e) && cool(e, 14)) UraniumBosses.hurt(l, b, e, DMG_ORB, new Vec3(Math.cos(a) * 0.5, 0.3, Math.sin(a) * 0.5), 0);
        }
        if (from != null) landed(from); // apres la boucle : une posture brisee efface les astres
    }

    /** Memes angles que UraniumBosses.Client.rotor (sorte 1 : croix a hauteur de genou, il faut sauter). */
    static final class Beam {
        Vec3 c; double yaw, total, len; int arms, dur, age;
        double at(double x) { double k = Mth.clamp(x / dur, 0, 1); return yaw + total * k * (0.45 + 0.55 * k); }
    }

    void beam(double yaw, double total, double len, int arms, int dur, int col) {
        Beam q = new Beam();
        q.c = floor(pos());
        q.yaw = yaw;
        q.total = total;
        q.len = len;
        q.arms = arms;
        q.dur = dur;
        beams.add(q);
        fx(UraniumBosses.ROTOR, q.c.add(0, 0.55, 0), yaw, total, len, dur, 1 << 28 | arms << 24 | col & 0xFFFFFF);
    }

    void tickBeams() {
        for (Iterator<Beam> it = beams.iterator(); it.hasNext(); ) {
            Beam q = it.next();
            if (++q.age > q.dur) { it.remove(); continue; }
            for (ServerPlayer e : foes(60)) {
                double x = e.getX() - q.c.x, z = e.getZ() - q.c.z, r = Math.hypot(x, z);
                if (r > q.len || r < 1.6 || e.getY() - q.c.y > 0.95) continue;
                boolean touch = false;
                for (int i = 0; i < q.arms && !touch; i++) for (double s = 0; s < 1 && !touch; s += 0.34) { Vec3 d = UraniumBosses.dir((float) (q.at(q.age - s) + 360.0 * i / q.arms)); touch = x * d.x + z * d.z > 0 && Math.abs(x * d.z - z * d.x) < 0.6; }
                if (touch && cool(e, 11)) UraniumBosses.hurt(l, b, e, DMG_LANCE, new Vec3(x / r * 0.35, 0.3, z / r * 0.35), 0);
            }
        }
    }

    // ================================================================== 12 : naissance
    void intro() {
        speak(4, 17, 6, false);
        speak(80, 18, 6, true);
        still();
        face(6);
        if (t == 1) { snd("block.end_portal.spawn", 4, 0.5); snd("entity.warden.emerge", 3, 0.5); fx(UraniumBosses.IMPLODE, pos().add(0, 7, 0), 24, 0, 0, 72, WHITE); }
        if (t < 74 && t % 12 == 0) { snd("entity.warden.heartbeat", 5, 0.4 + t / 120.0); shake(0.2 + t / 140.0, 9); }
        if (t < 72 && t % 5 == 0) UraniumBosses.bolt(l, heart(), home.add(UraniumBosses.dir(rnd.nextInt(360)).scale(14 + rnd.nextInt(14))).add(0, 11, 0), 7, MASKS[rnd.nextInt(6)].color);
        if (t == 74) {
            fx(UraniumBosses.TITLE, pos(), 40, 0, 0, 110, 0xFFE2A0);
            burst(0xFFE2A0, 1.3);
            for (int i = 0; i < 6; i++) { Vec3 p = UraniumGenesis.pillar(i, home); fx(UraniumBosses.PILLAR, p, 1.6, 50, 0, 40, MASKS[i].color); UraniumBosses.bolt(l, heart(), p.add(0, 11, 0), 20, MASKS[i].color); }
        }
    }

    void burst(int c, double k) {
        Vec3 o = heart(), g = floor(pos());
        boolean big = titan();
        fx(UraniumBosses.FLASH, pos(), big ? 0.45 : 0.85, 0, 0, big ? 10 : 20, WHITE);
        fx(UraniumBosses.SPHERE, o, 1, 20 * k, 0, big ? 14 : 20, c);
        if (!big) fx(UraniumBosses.SPHERE, o, 0.5, 12 * k, 0, 24, WHITE);
        fx(UraniumBosses.RING, g, 2, 38, 3, 24, c);
        fx(UraniumBosses.PILLAR, g, big ? 1.6 : 3, 90, 0, big ? 20 : 44, c);
        fx(UraniumBosses.RAYS, o, (big ? 9 : 15) * k, 0, 0, big ? 24 : 44, big ? c : WHITE);
        UraniumBosses.rocks(l, g, 7, 26, 30, rnd);
        for (String s : new String[]{"entity.generic.explode", "entity.ender_dragon.growl", "entity.warden.roar", "entity.lightning_bolt.thunder"}) snd(s, 6, 0.45);
        shake(2.4, 44);
        shock(g, 4, 34, 0.8, DMG_RING, c);
        window(1);
        area(g, 9, 7, 8, 2.2, 0.8, 0);
    }

    // ================================================================== 1 : trois coups d'Axis
    void cleave() {
        if (t < 14 || t > 22 && t < 32 || t > 40 && t < 58) face(t > 40 ? 9 : 12);
        still();
        if (t == 15 || t == 33) swing(t == 15 ? 0.9 : 1.05);
        if (t >= 16 && t <= 21) { step(0.45); blade(1, DMG_CUT, 0.8, 0.25); }
        if (t >= 34 && t <= 39) { step(0.45); blade(2, DMG_CUT, 0.8, 0.25); }
        if (dead() && (t == 19 || t == 37)) for (int i = -1; i <= 1; i++) UraniumBosses.fissure(l, b, floor(pos()), yaw() + i * 28 + (t == 19 ? 14 : -14), 17, DMG_STAR * 0.7f, SOUL); // chaque coup de faux ouvre le sol
        if (t == 48) { fx(UraniumBosses.RAYS, heart(), 5, 0, 0, 12, color()); snd("block.beacon.power_select", 3, 1.4); }
        if (t == 60) swing(0.6);
        if (t >= 60 && t <= 63) { step(t < 63 ? 0.6 : 0); blade(3, DMG_SLAM, 0.7, 0.5); }
        if (t == 63) {
            Vec3 c = floor(UraniumForge.YLEM.blade(CLEAVE, 63, 0, true, pos(), yaw()));
            impact(c, 4.4, DMG_SLAM, 24);
            int n = dead() ? 7 : phase() >= 6 ? 5 : phase() >= 3 ? 3 : 1;
            for (int i = 0; i < n; i++) UraniumBosses.fissure(l, b, c, yaw() + (i - (n - 1) / 2f) * 26, 15, DMG_STAR * 0.8f, color());
        }
    }

    // ================================================================== 2 : estoc a travers l'arene
    void impale() {
        if (t < 17) face(16);
        if (t == 17) { if (target != null) b.setYRot(toward(pos(), ahead(target, 11))); from = floor(pos()); aimYaw = yaw(); fx(UraniumBosses.LINE, from, aimYaw, 26, 1.7, 9, color()); }
        if (t == 6) { fx(UraniumBosses.LINE, floor(pos()), yaw(), 26, 1.7, 20, color()); snd("block.respawn_anchor.charge", 3, 1.4); }
        if (t < 26) still();
        if (t == 25) { swing(1.3); snd("entity.warden.sonic_boom", 2, 1.4); shake(0.7, 10); }
        if (t >= 26 && t <= 34) {
            Vec3 d = UraniumBosses.dir(yaw());
            glide(d.x * 2.3, d.z * 2.3);
            window(1);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, b.getBoundingBox().inflate(9, 0, 9))) if (UraniumBosses.valid(e) && !hit.contains(e) && UraniumFury.inLane(e, pos(), yaw(), 11.5, 1.6)) { hit.add(e); UraniumBosses.hurt(l, b, e, DMG_STAB, new Vec3(d.x * 1.3, 0.45, d.z * 1.3), 0); }
            fx(UraniumBosses.RING, floor(pos()), 0.6, 4, 1.4, 6, color());
            if (dead() && t % 3 == 0) for (int i = -1; i <= 1; i += 2) UraniumBosses.fissure(l, b, floor(pos()), yaw() + 90 * i, 9, DMG_STAR * 0.7f, SOUL);
        }
        if (t == 35) { still(); if (phase() >= 4) for (int i = 1; i <= 7; i++) { int k = i; Vec3 d = UraniumBosses.dir(aimYaw); star(from.add(d.scale(k * 3.4)), 2.1, 10 + k * 2, DMG_STAR * 0.8f, color()); } }
        if (t > 35) still();
        if (dead() && t == 44 && again > 0) { again--; end(3); chain = IMPALE; }
    }

    // ================================================================== 3 : pluie d'etoiles
    void starfall() {
        still();
        if (t < 40) face(5);
        if (t == 14) { snd("block.beacon.activate", 4, 0.6); fx(UraniumBosses.PILLAR, heart(), 1, 50, 0, 50, color()); }
        int every = dead() ? 3 : phase() >= 8 ? 4 : phase() >= 5 ? 5 : 7;
        if (t >= 18 && t <= 66 && t % every == 0) {
            for (ServerPlayer p : foes(UraniumGenesis.RADIUS + 4)) star(ahead(p, 15), 2.6, 22, DMG_STAR, color());
            for (int i = 0; i < 2; i++) star(home.add(UraniumBosses.dir(rnd.nextInt(360)).scale(Math.sqrt(rnd.nextDouble()) * limit)), 3, 24, DMG_STAR, MASKS[rnd.nextInt(6)].color);
        }
        if (t == 68) shock(floor(pos()), 2, 30, 0.72, DMG_RING, color());
        if (t == 76 && step() >= 5) arc(floor(pos()), 2, 30, 0.72, DMG_RING * 1.4f);
    }

    // ================================================================== 4 : puits de gravite : il aspire, puis tout explose autour de lui
    void well() {
        still();
        if (t == 12 && step() >= 2) seals(10.5, 2);
        double r = step() >= 2 ? 9 + 2.6 * seals.size() : 11;
        if (t > 14 && step() >= 2 && seals.isEmpty()) { cut(); return; }
        if (t >= 12 && t < 72 && (t - 12) % 10 == 0) fx(UraniumBosses.CIRCLE, floor(pos()), r, 0, 0, 13, color());
        if (t == 12) { fx(UraniumBosses.IMPLODE, heart(), 28, 0, 0, 58, color()); fx(UraniumBosses.TITLE, pos(), 51, 0, 0, 56, color()); snd("block.respawn_anchor.charge", 4, 0.4); snd("entity.breeze.inhale", 4, 0.4); }
        if (t >= 14 && t < 71) {
            if (t % 8 == 0) { snd("entity.warden.heartbeat", 4, 0.5 + t / 90.0); shake(0.15 + t / 160.0, 8); }
            for (ServerPlayer p : foes(60)) {
                Vec3 d = pos().subtract(p.position()).multiply(1, 0, 1);
                if (d.length() < 2.5 || d.length() > 34) continue;
                p.setDeltaMovement(p.getDeltaMovement().add(d.normalize().scale((step() >= 2 ? 0.4 + 0.25 * seals.size() : 1) * (0.030 + 0.0004 * t) * (p.onGround() ? 1 : 0.4))));
                p.hurtMarked = true;
            }
        }
        if (t == 72) {
            Vec3 g = floor(pos());
            unseal();
            fx(UraniumBosses.FLASH, g, 0.7, 0, 0, 14, WHITE);
            fx(UraniumBosses.SPHERE, heart(), 1, r + 3, 0, 16, color());
            fx(UraniumBosses.SPHERE, heart(), 0.5, r, 0, 12, WHITE);
            snd("entity.warden.sonic_boom", 5, 0.5);
            impact(g, r, DMG_WELL, 34);
            shake(2, 24);
            if (dead()) for (int i = 0; i < 12; i++) { grave(g.add(UraniumBosses.dir(i * 30).scale(15)), 2.2, 16); grave(g.add(UraniumBosses.dir(i * 30 + 15).scale(21)), 2.2, 26); } // fuir trop loin ne suffit plus
        }
    }

    // ================================================================== 5 : les six astres partent en spirale
    void orbit() {
        still();
        face(3);
        if (t == 6) { snd("block.beacon.power_select", 4, 0.7); fx(UraniumBosses.CIRCLE, floor(pos()), 4, 0, 0, 14, color()); fx(UraniumBosses.TITLE, pos(), 82, 0, 0, 46, WHITE); }
        int p = phase();
        for (int k = 0; k < (dead() ? 4 : p >= 6 ? 3 : p >= 3 ? 2 : 1); k++) if (t == 20 + k * 22) {
            double a = rnd.nextDouble() * 6.28;
            for (int i = 0; i < 6; i++) {
                Orb o = new Orb();
                o.c = floor(pos());
                o.a = a + i * Math.PI / 3;
                o.w = (k % 2 == 0 ? 1 : -1) * 0.045;
                o.v = 0.40;
                o.life = 84;
                o.color = MASKS[i].color;
                if (o.white = i == k % 6) o.color = WHITE; // celui-la se renvoie d'un coup
                orbs.add(o);
            }
            snd("item.trident.throw", 4, 0.5);
            snd("block.amethyst_block.resonate", 4, 0.6 + k * 0.2);
            shake(0.5, 8);
        }
    }

    // ================================================================== 6 : deux lames de lumiere balaient l'arene
    void lances() {
        still();
        if (t < 16) face(6);
        int n = phase() >= 7 ? 4 : phase() >= 4 ? 3 : 2;
        if (t == 6) for (int i = 0; i < n; i++) fx(UraniumBosses.LINE, floor(pos()), yaw() + 360f * i / n, 38, 0.6, 20, color());
        if (t == 26) { beam(yaw(), (n == 4 ? 230 : 320) * strafe, 40, n, 78, color()); snd("entity.warden.sonic_boom", 4, 0.8); shake(0.9, 14); }
        if (dead() && t == 60) { beam(yaw() + 45, -200 * strafe, 40, 2, 44, 0xFF7A9C); snd("entity.warden.sonic_boom", 4, 1.1); } // une deuxieme croix, a contresens
        if (t > 26 && t < 104) { b.setYRot(b.getYRot() + 2.6f * strafe); if (t % 9 == 0) snd("block.beacon.ambient", 4, 1.6); if (t % 24 == 0) for (ServerPlayer p : foes(50)) star(ahead(p, 14), 2.3, 20, DMG_STAR * 0.8f, color()); }
    }

    // ================================================================== 7 : echos : des ombres de boss, une attaque chacune
    void echoes() {
        still();
        if (t == 4) { fx(UraniumBosses.IMPLODE, heart(), 14, 0, 0, 18, 0x9A70D8); snd("entity.wither.ambient", 4, 0.4); }
        if (t != 22) return;
        int p = phase(), n = p >= 8 ? 4 : p >= 5 ? 3 : 2, seen = Math.min(ECHO.length, Math.max(1, p - 1));
        fx(UraniumBosses.BLACKOUT, pos(), 0.55, 0, 0, 26, 0x05030A);
        snd("entity.warden.roar", 4, 0.5);
        shake(0.8, 16);
        double a = rnd.nextDouble() * 360;
        for (int i = 0; i < n; i++) { int who = (rnd.nextInt(seen) + i) % seen; Vec3 at = floor(home.add(UraniumBosses.dir((float) (a + i * 360.0 / n)).scale(Math.min(18, limit - 4)))); UraniumBosses.later(6 + i * 14, () -> { if (b.isAlive() && atk != DEATH && atk != FALL && atk != SHIFT) shade(at, who); }); }
    }

    void shade(Vec3 at, int who) {
        Mob m = create(MASKS[who].id, at, target == null ? home : target.position());
        if (m == null) return;
        UraniumBosses.data(m, 1, 2);
        UraniumBosses.data(m, 2, dead() ? -2 : -1);
        m.setInvulnerable(true);
        UraniumBosses.fight(m).plan = ECHO[who][rnd.nextInt(ECHO[who].length)];
        l.addFreshEntity(m);
        fx(UraniumBosses.PILLAR, at, 1.6, 14, 0, 16, MASKS[who].color);
        fx(UraniumBosses.SPHERE, at.add(0, 2.5, 0), 0.5, 5, 0, 12, 0x7A5AA8);
        UraniumBosses.sound(l, at, "entity.vex.charge", 3, 0.4f);
    }

    Mob create(String id, Vec3 at, Vec3 look) {
        Entity e = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, id)).create(l, EntitySpawnReason.TRIGGERED);
        if (!(e instanceof Mob m)) return null;
        Vec3 d = look.subtract(at);
        m.snapTo(at.x, at.y, at.z, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), 0);
        m.addTag(UraniumBosses.FX_TAG); // jamais garde dans la sauvegarde
        return m;
    }

    // ================================================================== 8 : genese : tout l'univers renait, sauf dans la lumiere
    void genesis() {
        still();
        if (t < 24) { Vec3 d = home.subtract(pos()).multiply(1, 0, 1); glide(d.x * 0.16, d.z * 0.16); }
        if (t == 8) { fx(UraniumBosses.TITLE, pos(), 52, 0, 0, 90, color()); snd("block.end_portal.spawn", 4, 0.6); }
        if (t == 24) { fx(UraniumBosses.LIFT, floor(home), UraniumGenesis.RADIUS, 1, 0, 98, color()); fx(UraniumBosses.CIRCLE, floor(home), UraniumGenesis.RADIUS, 0, 0, 100, color()); fx(UraniumBosses.IMPLODE, heart(), 32, 0, 0, 96, WHITE); refuge(phase() >= 7 ? 50 : 100); }
        if (t == 74 && phase() >= 7) { snd("block.beacon.deactivate", 4, 0.8); refuge(50); } // la lumiere change de place
        if (t > 28 && t < 112 && t % 9 == 0) for (ServerPlayer p : foes(50)) star(ahead(p, 12), 2.2, 18, DMG_STAR * 0.8f, color());
        if (t > 30 && t < 122 && t % Math.max(4, 14 - t / 12) == 0) { snd("entity.warden.heartbeat", 5, 0.4 + t / 130.0); shake(0.2 + t / 160.0, 7); }
        if (t == 124) bang(DMG_GENESIS);
    }

    /** Tout explose, sauf dans la lumiere (refuge). */
    void bang(float dmg) {
        Vec3 g = floor(home);
        fx(UraniumBosses.FLASH, g, 1, 0, 0, 30, WHITE);
        fx(UraniumBosses.SPHERE, g.add(0, 3, 0), 2, 42, 0, 22, color());
        fx(UraniumBosses.SPHERE, g.add(0, 3, 0), 1, 30, 0, 26, WHITE);
        fx(UraniumBosses.RING, g, 2, 42, 5, 20, WHITE);
        for (int i = 0; i < 6; i++) fx(UraniumBosses.PILLAR, UraniumGenesis.pillar(i, home), 2.2, 60, 0, 30, MASKS[i].color);
        for (String s : new String[]{"entity.generic.explode", "entity.warden.sonic_boom", "entity.lightning_bolt.thunder"}) snd(s, 7, 0.4);
        shake(3, 44);
        for (ServerPlayer p : foes(UraniumGenesis.RADIUS + 6)) {
            if (sheltered(p)) { fx(UraniumBosses.RAYS, p.position().add(0, 1, 0), 2, 0, 0, 12, SAFE); UraniumBosses.sound(l, p.position(), "item.shield.block", 2, 0.8f); continue; }
            Vec3 k = p.position().subtract(g).multiply(1, 0, 1).normalize();
            UraniumBosses.hurt(l, b, p, dmg, new Vec3(k.x * 1.2, 0.8, k.z * 1.2), 0);
        }
        safe.clear();
    }

    boolean sheltered(ServerPlayer p) { for (Vec3 s : safe) if (p.position().subtract(s).horizontalDistance() < 3.5) return true; return false; }

    void refuge(int dur) {
        safe.clear();
        slide.clear();
        float a = rnd.nextInt(360);
        for (int i = 0; i < 2 + players / 3; i++) { Vec3 p = floor(home.add(UraniumBosses.dir(a + i * 150).scale(Math.min(limit - 5, 9 + rnd.nextInt(12))))); Vec3 go = drift(p, dur * 0.095); safe.add(p); slide.add(go.scale(1.0 / dur)); fx(UraniumBosses.ANCHOR, p, 3.2, go.x, go.z, dur, SAFE); }
        snd("block.beacon.activate", 4, 1.4);
    }

    // ================================================================== 9 : il disparait et tombe du ciel sur sa proie
    void blink() {
        still();
        if (t == 2) { fx(UraniumBosses.IMPLODE, heart(), 7, 0, 0, 7, color()); snd("entity.breeze.inhale", 3, 0.6); }
        if (t == 8 && target != null) {
            Vec3 q = ahead(target, 10), look = target.getLookAngle().multiply(1, 0, 1), d = look.lengthSqr() < 0.01 ? UraniumBosses.dir(rnd.nextInt(360)) : look.normalize();
            Vec3 at = q.subtract(d.scale(8.8)); // dans son dos
            b.setPos(at.x, home.y, at.z);
            fence(b);
            face(360);
            spot = floor(UraniumForge.YLEM.blade(BLINK, 20, 0, true, pos(), yaw()));
            fx(UraniumBosses.CIRCLE, spot, 4.6, 0, 0, 12, color());
            fx(UraniumBosses.SPHERE, heart(), 6, 0.5, 0, 8, color());
            snd("entity.enderman.teleport", 4, 0.5);
            snd("block.end_portal_frame.fill", 4, 0.5);
        }
        if (t == 17) swing(0.7);
        if (t >= 17 && t <= 20) blade(1, DMG_BLINK, 0.8, 0.4);
        if (t == 20 && spot != null) { impact(spot, 4.6, DMG_BLINK, 20); spot = null; }
        if (dead() && t == 26 && again > 0) { again--; end(3); chain = BLINK; }
    }

    // ================================================================== 10 : changement de phase
    void shift() {
        if (titan()) { swell(); return; }
        still();
        int next = Math.min(dead() ? 18 : 9, phase() + (t <= 40 ? 1 : 0)), c = hue(next), st = step(next);
        speak(4, next > 9 ? 33 + next : 34 + next, 6, st >= 8);
        if (t == 1) { poise = 0; chain = 0; waves.clear(); orbs.clear(); beams.clear(); safe.clear(); if (ally != null) { dismiss(ally); ally = null; } while (!wrecks.isEmpty()) shatter(wrecks.getFirst(), false); embers.clear(); again = 0; snd("entity.wither.hurt", 5, 0.4); snd("block.beacon.deactivate", 4, 0.5); }
        if (t < 24) face(6);
        if (t == 8) { fx(UraniumBosses.IMPLODE, heart(), 22, 0, 0, 32, c); snd("entity.breeze.inhale", 4, 0.4); }
        if (t < 40 && t % 7 == 0) { snd("entity.warden.heartbeat", 5, 0.5 + t / 60.0); shake(0.2 + t / 90.0, 7); UraniumBosses.bolt(l, UraniumGenesis.pillar(Math.min(5, Math.max(0, st - 2)), home).add(0, 11, 0), heart(), 8, c); }
        if (t == 40) {
            UraniumBosses.data(b, 1, next);
            fx(UraniumBosses.TITLE, pos(), next > 9 ? 52 + st : next <= 7 ? MASKS[next - 2].title : next == 8 ? 47 : 48, 0, 0, 90, c);
            burst(c, st >= 8 ? 1.7 : 1);
            allyCd = 60;
            if (st == 9) genesisCd = 700;
        }
        if (t > 44 && t < 80 && t % (st >= 8 ? 5 : 10) == 0) star(home.add(UraniumBosses.dir(rnd.nextInt(360)).scale(rnd.nextDouble() * limit)), 2.6, 20, DMG_STAR * 0.8f, c);
    }

    // ================================================================== 14, 15, 16 : il devient un autre boss, puis il revient
    void embodying() {
        still();
        Mask m = MASKS[Mth.clamp(mask, 0, 5)];
        if (t == 1) { fx(UraniumBosses.CIRCLE, floor(pos()), 5, 0, 0, 32, m.color); fx(UraniumBosses.IMPLODE, heart(), 14, 0, 0, 32, m.color); snd("entity.illusioner.prepare_mirror", 4, 0.5); snd("block.portal.trigger", 1.2, 1.4); }
        if (t % 4 == 0) UraniumBosses.bolt(l, heart(), floor(pos()).add(UraniumBosses.dir(rnd.nextInt(360)).scale(5)), 5, m.color);
        if (t < 33) return;
        form = conjure(Mth.clamp(mask, 0, 5), floor(pos()), 3);
        formT = 0;
        formHp = b.getHealth();
        if (form == null) { end(10); return; }
        set(ABSENT);
        b.setInvisible(true);
    }

    /** Fait venir une vraie entite de boss, sous ses ordres, avec ses meilleures attaques en reserve. */
    Mob conjure(int i, Vec3 at, int cues) { return conjure(i, at, cues, UraniumBosses.ASPECT); }

    Mob conjure(int i, Vec3 at, int cues, int poise) {
        Mask k = MASKS[i];
        Mob m = create(k.id, at, target == null ? home.add(0, 0, 1) : target.position());
        if (m == null) return null;
        UraniumBosses.data(m, 1, k.form);
        UraniumBosses.data(m, 2, poise);
        MASTER.put(m, this);
        UraniumBosses.Fight f = UraniumBosses.fight(m);
        f.l = l;
        List<Integer> best = new ArrayList<>();
        for (int c : k.cues) best.add(c);
        if (phase() != i + 2) Collections.shuffle(best, rnd); // la premiere fois, toujours dans le meme ordre
        if (poise == UraniumBosses.WRECK) { f.cues.add(k.ult); best.remove((Integer) k.ult); }
        for (int c = 0; c < cues && c < best.size(); c++) f.cues.add(best.get(c));
        if (f instanceof UraniumRufus r) { r.novaCd = r.shadowCd = 99999; } // pas de monolithes de plomb ici
        if (f instanceof UraniumUriel u) { u.grabCd = u.ultCd = 99999; } // ni jugement ni cinematique
        l.addFreshEntity(m);
        fx(UraniumBosses.FLASH, at, 0.5, 0, 0, 10, k.color);
        fx(UraniumBosses.SPHERE, at.add(0, 2.4, 0), 0.5, 8, 0, 14, k.color);
        fx(UraniumBosses.PILLAR, at, 2.4, 50, 0, 24, k.color);
        fx(UraniumBosses.RING, at, 1, 16, 2, 16, k.color);
        UraniumBosses.sound(l, at, "entity.lightning_bolt.thunder", 5, 0.7f);
        UraniumBosses.sound(l, at, "entity.illusioner.mirror_move", 4, 0.5f);
        shake(1.2, 16);
        return m;
    }

    void absent() {
        if (form == null || form.isRemoved()) { back(floor(b.position())); return; }
        formT++;
        b.setDeltaMovement(Vec3.ZERO);
        b.setPos(form.getX(), home.y + 20, form.getZ()); // hors d'atteinte : c'est la forme qu'on frappe
        UraniumBosses.Fight f = UraniumBosses.fight(form);
        boolean shown = f.cues.isEmpty() && (formT > 480 || formHp - b.getHealth() > b.getMaxHealth() * 0.055f);
        if (f.atk == 0 && f.t > 1 && (due() || shown) || formT > 1300) { Vec3 p = form.position(); dismiss(form); form = null; back(p); }
    }

    void back(Vec3 p) {
        form = null;
        b.setPos(p.x, home.y, p.z);
        b.setInvisible(false);
        set(REFORM);
    }

    void dismiss(Mob m) {
        int c = color();
        for (Mask k : MASKS) if (BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getPath().equals(k.id)) c = k.color;
        fx(UraniumBosses.IMPLODE, m.position().add(0, 2.4, 0), 9, 0, 0, 16, c);
        UraniumBosses.sound(l, m.position(), "entity.illusioner.mirror_move", 4, 0.8f);
        tidy(UraniumBosses.fight(m));
        MASTER.remove(m);
        m.discard();
    }

    /** Range ce qu'un boss laisse derriere lui (marteaux, engrenages, couteaux, briques). */
    static void tidy(UraniumBosses.Fight f) {
        if (f.l == null) return;
        UraniumFury.mem(f).wipe();
        if (f instanceof UraniumDonar d) d.clear();
        if (f instanceof UraniumOrlogar o) { o.clearGears(); o.sweeps.clear(); o.safe.clear(); }
        if (f instanceof UraniumVesper v) { v.clear(); for (ServerPlayer p : f.l.players()) UraniumVesper.dose(p, -999); }
        if (f instanceof UraniumRufus r) { r.rotors.clear(); for (UraniumRufus.Brick k : r.bricks) k.e.discard(); r.bricks.clear(); }
    }

    void reform() {
        still();
        if (t == 1) { fx(UraniumBosses.IMPLODE, pos().add(0, 7, 0), 16, 0, 0, 14, color()); fx(UraniumBosses.CIRCLE, floor(pos()), 7, 0, 0, 16, color()); snd("block.end_portal.spawn", 2, 1.3); if (target != null) face(360); }
        if (t < 12) face(12);
        if (t == 17) impact(floor(pos()), 7, DMG_SLAM, 30);
    }

    // ------------------------------------------------------------------ phase 8 : une forme se bat a ses cotes
    void allies() {
        if (ally != null) {
            allyT++;
            UraniumBosses.Fight f = UraniumBosses.fight(ally);
            if (ally.isRemoved()) { ally = null; allyCd = 120; }
            else if (phase() != 8 || atk == DEATH || atk == STAGGER || f.atk == 0 && f.cues.isEmpty() && allyT > 200 || allyT > 900) { dismiss(ally); ally = null; allyCd = 130; }
            return;
        }
        if (phase() != 8 || atk == SHIFT || atk == GENESIS || atk == DEATH || atk == STAGGER || --allyCd > 0) return;
        int i = rnd.nextInt(6);
        if (i == lastAlly) i = (i + 1) % 6;
        lastAlly = i;
        allyT = 0;
        Vec3 d = pos().subtract(home).multiply(1, 0, 1), at = d.length() < 2 ? home.add(UraniumBosses.dir(rnd.nextInt(360)).scale(16)) : home.subtract(d.normalize().scale(16));
        ally = conjure(i, floor(at), 2);
    }

    // ================================================================== 17 et phase 9 : tout se referme
    void crunch() {
        Vec3 d = home.subtract(pos()).multiply(1, 0, 1);
        glide(d.x * 0.16, d.z * 0.16);
        for (int i = 0; i < 6; i++) if (t == 40 + i * 22) {
            shock(floor(home), 3, 38, 0.66 + i * 0.05, DMG_RING, MASKS[i].color);
            fx(UraniumBosses.SPHERE, heart(), 1, 10, 0, 10, MASKS[i].color);
            fx(UraniumBosses.FLASH, pos(), 0.22, 0, 0, 7, MASKS[i].color);
            snd("entity.warden.sonic_boom", 4, 0.5 + i * 0.08);
            shake(0.9, 10);
            for (ServerPlayer p : foes(50)) star(p.position(), 2.8, 18, DMG_STAR, MASKS[i].color);
            if (i < ECHO.length && i % 2 == 0) shade(floor(home.add(UraniumBosses.dir(i * 60).scale(Math.min(16, limit - 3)))), i);
        }
        if (t == 176) { shock(floor(home), 3, 38, 0.6, DMG_RING, WHITE); UraniumBosses.later(9, () -> { if (b.isAlive() && atk == CRUNCH) shock(floor(home), 3, 38, 0.6, DMG_RING, color()); }); }
    }

    /** Phase 9 : le bord de l'univers avance (de 36 a 15 blocs en 50 secondes) et brule ceux qu'il touche. */
    void closing() {
        double want = phase() == 22 ? 25 : step() == 9 ? 15 : UraniumGenesis.RADIUS;
        if (atk == DEATH || atk == FALL || atk == RISE || atk == FEAST || step() < 9 && phase() != 22) { limit = Math.min(UraniumGenesis.RADIUS, limit + 0.2); return; }
        if (atk != SHIFT) limit = Math.max(want, limit - 0.021);
        if (b.tickCount % 10 != 0) return;
        fx(UraniumBosses.RING, floor(home), limit - 0.3, limit, 4, 13, color());
        for (ServerPlayer p : l.players()) {
            Vec3 d = p.position().subtract(home).multiply(1, 0, 1);
            if (!UraniumBosses.valid(p) || UraniumCinematics.safe(p) || d.length() < limit || d.length() > UraniumGenesis.RADIUS + 8) continue;
            Vec3 k = d.normalize().scale(-0.55);
            UraniumBosses.hurt(l, b, p, 6, new Vec3(k.x, 0.2, k.z), 0);
        }
    }

    // ================================================================== mort, depart
    void clear() {
        waves.clear();
        orbs.clear();
        beams.clear();
        safe.clear();
        embers.clear();
        arcs.clear();
        unseal();
        again = 0;
        for (Wreck w : wrecks) dismiss(w.m);
        wrecks.clear();
        for (Mob m : ghosts) if (m != null) { STILL.remove(m); m.discard(); }
        ghosts.clear();
        if (tomb != null) { tomb.gone(); tomb = null; }
        torn = false;
        if (twin != null) { twin.b.discard(); twin = null; }
        if (form != null) { dismiss(form); form = null; }
        if (ally != null) { dismiss(ally); ally = null; }
        b.setInvisible(false);
        for (Mob m : l.getEntitiesOfClass(Mob.class, new AABB(home, home).inflate(70), x -> UraniumBosses.isBoss(x) && UraniumBosses.poise(x) < 0)) { tidy(UraniumBosses.fight(m)); m.discard(); }
    }

    @Override void giveUp() {
        if (lord != null) { lord.giveUp(); return; }
        clear();
        fx(UraniumBosses.IMPLODE, heart(), 14, 0, 0, 30, color());
        snd("entity.enderman.teleport", 3, 0.4);
        boolean owed = b.entityTags().contains(UraniumBosses.SUMMONED);
        b.discard();
        if (owed) UraniumGenesis.refund(l);
    }

    /** Le coup qui tuerait : la premiere fois, il se releve. */
    @Override void lethal() { if (half(phase())) { (lord == null ? this : lord).reunite(this); return; } if (atk != FALL && atk != RISE && atk != FEAST && atk != BIRTH) set(titan() ? DEATH : FALL); }

    /** Le corps s'effondre et la singularite le reprend (se referme a 176) : commun aux deux morts. */
    void collapse() {
        still();
        if (t == 1) { clear(); b.setHealth(1); snd("entity.wither.death", 6, 0.4); fx(UraniumBosses.FLASH, pos(), 0.7, 0, 0, 16, WHITE); shake(1.6, 24); }
        if (t == 22) crash(floor(pos()), 1.4);
        for (int i = 0; i < 6; i++) if (t == 44 + i * 14) { // chaque boss lui est repris
            Vec3 p = UraniumGenesis.pillar(i, home);
            fx(UraniumBosses.PILLAR, p, 1.8, 70, 0, 60, MASKS[i].color);
            for (int k = 0; k < 3; k++) UraniumBosses.bolt(l, heart().add(0, 3, 0), p.add(0, 11, 0), 14, k == 0 ? WHITE : MASKS[i].color);
            fx(UraniumBosses.SPHERE, heart().add(0, 3, 0), 1, 7, 0, 12, MASKS[i].color);
            snd("block.beacon.deactivate", 5, 0.5 + i * 0.1);
            snd("block.amethyst_block.break", 4, 0.5);
            shake(0.8, 10);
        }
        if (t == 126) { fx(UraniumBosses.RAYS, heart(), 24, 0, 0, 52, WHITE); fx(UraniumBosses.IMPLODE, heart(), 34, 0, 0, 50, WHITE); snd("block.end_portal.spawn", 5, 0.4); }
        if (t > 126 && t < 174 && t % 6 == 0) { snd("entity.warden.heartbeat", 6, 0.5 + t / 160.0); shake((t - 110) / 60.0, 8); }
        if (t == 164) fx(UraniumBosses.BLACKOUT, pos(), 1, 0, 0, 14, 0);
        if (t == 176) {
            Vec3 o = pos().add(0, 5, 0);
            fx(UraniumBosses.FLASH, pos(), 1, 0, 0, 60, WHITE);
            for (int i = 0; i < 6; i++) fx(UraniumBosses.SPHERE, o, 1, 20 + i * 8, 0, 26 + i * 6, MASKS[i].color);
            fx(UraniumBosses.RING, floor(pos()), 1, 60, 6, 44, WHITE);
            fx(UraniumBosses.PILLAR, floor(pos()), 5, 140, 0, 80, WHITE);
            UraniumBosses.parts(l, ParticleTypes.TOTEM_OF_UNDYING, o, 300, 2.5, 1.2);
            for (String s : new String[]{"entity.generic.explode", "entity.lightning_bolt.thunder", "entity.ender_dragon.death"}) snd(s, 7, 0.5);
            shake(3.4, 60);
        }
    }

    /** L'arme laissee a chaque joueur, pour un tirage de 0 a 99 : 60 % la lame de sa premiere vie, 30 % la faux de la deuxieme, 10 % l'epee du geant. */
    static String prize(int roll) { return roll < 10 ? "axis_dawn" : roll < 40 ? "axis_scythe" : "axis_blade"; }

    @Override void finish() {
        collapse();
        speak(10, 19, 6, false);
        speak(94, 20, 6, false);
        speak(164, 21, 6, false); // le noir tombe d'un claquement de doigts
        if (t == 164) for (String s : new String[]{"block.bamboo_wood.break", "block.note_block.snare", "entity.player.attack.crit"}) snd(s, 8, 1.7);
        if (t == 194) { fx(UraniumBosses.TITLE, pos(), 63, 0, 0, 170, 0xC8FFF8); snd("ui.toast.challenge_complete", 5, 0.6); }
        if (t < 199) return;
        for (LivingEntity x : foes(90)) if (x instanceof ServerPlayer p) UraniumRelics.award(p, "ylem");
        for (int i = 0; i < Math.max(1, foes(90).size()); i++) { loot(prize(rnd.nextInt(100)), 1); loot("ylem_trophy", 1); loot("black_hole", 1); } // une arme tiree au sort et une tete chacun ; le disque vient de UraniumDiscs
        loot("primordial_quintessence", 1);
        loot("plutoniumcore", 8);
        loot("enricheduranium", 32);
        ExperienceOrb.award(l, pos().add(0, 1, 0), 12000);
        if (b.entityTags().contains(UraniumBosses.SUMMONED)) UraniumGenesis.won(l);
        dieNow();
    }

    // ================================================================== deuxieme vie
    /** 18 : la fausse fin. Tout s'arrete, le titre de victoire s'affiche, rien ne tombe. */
    void fall() {
        collapse();
        if (t == 178 && !dead()) { fx(UraniumBosses.TITLE, pos(), 49, 0, 0, 50, 0xFFE2A0); snd("ui.toast.challenge_complete", 5, 0.6); }
        speak(26, 55, 6, false);
        if (t < 196) return;
        if (!dead()) b.setPos(home.x, home.y, home.z); // la deuxieme fois, la tombe s'ouvre la ou il est tombe
        set(dead() ? FEAST : RISE);
    }

    /** 19 : les piliers s'eteignent, la terre se souleve, il en sort, il parle (UraniumBosses.Client.SPEECHES), puis il rugit. */
    void rise() {
        still();
        if (t == 1) { UraniumBosses.data(b, 1, 10); b.setHealth(1); poise = 0; chain = 0; orbs.clear(); beams.clear(); waves.clear(); fx(UraniumBosses.BLACKOUT, home, 0.85, 0, 0, 80, 0x02060A); snd("block.beacon.deactivate", 6, 0.3); }
        if (t > 128) face(3);
        for (int i = 0; i < 6; i++) if (t == 20 + i * 7) { Vec3 p = UraniumGenesis.pillar(i, home).add(0, 11, 0); fx(UraniumBosses.IMPLODE, p, 9, 0, 0, 16, MASKS[i].color); fx(UraniumBosses.SPHERE, p, 4, 0.2, 0, 14, SOUL); snd("block.beacon.deactivate", 5, 0.9 - i * 0.1); }
        if (t > 58 && t < 146 && t % 11 == 0) { snd("entity.warden.heartbeat", 7, 0.4 + t / 400.0); shake(0.3 + t / 110.0, 9); }
        if (t >= 62 && t < 144 && t % 3 == 0) { double r = 30 * (1 - (t - 62) / 88.0) + 3; for (int k = 0; k < 3; k++) { double a = t * 9 + k * 120; Vec3 p = floor(home.add(UraniumBosses.dir((float) a).scale(r))); UraniumBosses.spike(l, p, Blocks.BONE_BLOCK.defaultBlockState(), 0.8, 2.6 + rnd.nextDouble() * 2.4, rnd.nextDouble() * 6, 0.3, 26, false); UraniumBosses.parts(l, ParticleTypes.SOUL_FIRE_FLAME, p.add(0, 0.4, 0), 8, 0.4, 0.05); } } // une spirale d'os qui se referme
        if (t == 84 || t == 128) { crash(floor(home), 1.8); fx(UraniumBosses.RING, floor(home), 1, 16, 2, 16, SOUL); UraniumBosses.rocks(l, floor(home), 6, 20, 22, rnd); snd("entity.warden.dig", 5, 0.5); }
        // il parle : « j'ai ete le premier... tu as battu mes six enfants... mais pas moi »
        say(34, 0);
        say(140, 1);
        say(266, 2);
        say(382, 3);
        say(446, 4);
        for (int i = 0; i < 6; i++) if (t == 266 + i * 5) { // les six apparaissent derriere lui, au pied de leur pilier
            Vec3 at = floor(home.add(UraniumGenesis.pillar(i, home).subtract(home).scale(0.55)));
            Mob m = create(MASKS[i].id, at, home);
            if (m == null) continue;
            UraniumBosses.data(m, 1, MASKS[i].form);
            UraniumBosses.data(m, 2, -2);
            m.setInvulnerable(true);
            STILL.add(m);
            ghosts.add(m);
            l.addFreshEntity(m);
            fx(UraniumBosses.PILLAR, at, 1.2, 14, 0, 14, blend(MASKS[i].color, SOUL));
            UraniumBosses.sound(l, at, "particle.soul_escape", 5, 0.6f + i * 0.08f);
        }
        if (t == 378) { for (Mob m : ghosts) { fx(UraniumBosses.IMPLODE, m.position().add(0, 2.4, 0), 6, 0, 0, 12, SOUL); m.discard(); } ghosts.clear(); snd("entity.vex.death", 5, 0.4); }
        if (t >= ROAR - 40 && t <= ROAR) b.setHealth(Math.max(1, b.getMaxHealth() * (t - ROAR + 40) / 40f)); // la barre se remplit de nouveau
        if (t == ROAR - 42) fx(UraniumBosses.IMPLODE, home.add(0, 6, 0), 34, 0, 0, 40, SOUL);
        if (t > ROAR - 40 && t < ROAR && t % 8 == 0) shake(0.3 + (t - ROAR + 40) / 40.0, 8);
        if (t == ROAR) {
            fx(UraniumBosses.TITLE, pos(), 53, 0, 0, 110, SOUL);
            burst(SOUL, 1.8);
            snd("entity.wither.spawn", 6, 0.5);
            for (int i = 0; i < 6; i++) { Vec3 p = UraniumGenesis.pillar(i, home); fx(UraniumBosses.PILLAR, p, 1.8, 60, 0, 44, SOUL); UraniumBosses.bolt(l, heart(), p.add(0, 11, 0), 18, SOUL); }
            players = Math.max(1, foes(60).size());
            genesisCd = 700;
            echoCd = 300;
        }
    }

    void say(int at, int line) {
        if (t != at) return;
        speak(at, line, 6, false);
        shake(0.25, 14);
    }

    // ------------------------------------------------------------------ 20 : la boule, la tombe, le mort, la possession
    /** Sa petite boule d'ame. */
    void ball(Vec3 p, double r) {
        fx(UraniumBosses.SPHERE, p, r * 1.15, r, 0, 3, SOUL);
        fx(UraniumBosses.SPHERE, p, r * 0.6, r * 0.5, 0, 3, WHITE);
        UraniumBosses.parts(l, ParticleTypes.SOUL_FIRE_FLAME, p, 3, r * 0.4, 0.02);
        if (t % 2 == 0) UraniumBosses.parts(l, ParticleTypes.END_ROD, p, 1, r * 0.3, 0.01);
    }

    static Vec3 chest(Mob m) { return m.position().add(0, m.getBbHeight() * 0.62, 0); }

    void raise() {
        still();
        int i = Mth.clamp(mask, 0, 5);
        Wreck w = wrecks.isEmpty() ? null : wrecks.getFirst();
        if (t == 1) { spot = floor(pos()); snd("entity.illusioner.prepare_mirror", 5, 0.4); snd("block.respawn_anchor.charge", 4, 0.5); fx(UraniumBosses.IMPLODE, heart(), 14, 0, 0, 24, SOUL); }
        if (spot == null) spot = floor(pos());
        if (t == 26) { // il n'y a plus de corps : une boule
            b.setInvisible(true);
            fx(UraniumBosses.SPHERE, spot.add(0, 6.8, 0), 5, 0.6, 0, 8, SOUL);
            fx(UraniumBosses.FLASH, pos(), 0.25, 0, 0, 8, SOUL);
            snd("entity.enderman.teleport", 4, 0.4);
        }
        Vec3 high = spot.add(Math.cos(t * 0.16) * 2.6, 6.8 + Math.sin(t * 0.2) * 0.5, Math.sin(t * 0.16) * 2.6);
        if (t >= 24 && t < 88) ball(t < 34 ? spot.add(0, 6.8, 0).lerp(high, (t - 24) / 10.0) : high, 0.7);
        if (t == 28) { if (tomb != null) tomb.gone(); tomb = new Tomb(spot, yaw(), i); }
        if (t == 30) { tomb.rise(); fx(UraniumBosses.CIRCLE, spot, 5, 0, 0, 34, blend(MASKS[i].color, SOUL)); UraniumBosses.sound(l, spot, "entity.warden.dig", 5, 0.5f); }
        if (t > 30 && t < 56 && t % 4 == 0) { UraniumBosses.rocks(l, spot, 3.4 * tomb.k, 6, 10, rnd); shake(0.4, 6); UraniumBosses.sound(l, spot, "block.deepslate.break", 4, 0.5f); }
        if (t == 56) { crash(spot, 0.8); snd("block.bell.use", 6, 0.4); }
        if (t == 62) { // la dalle bascule, le mort remonte
            tomb.open();
            fx(UraniumBosses.PILLAR, spot, 1.6, 30, 0, 40, blend(MASKS[i].color, SOUL));
            UraniumBosses.sound(l, spot, "block.vault.open_shutter", 5, 0.4f);
            UraniumBosses.sound(l, spot, "entity.wither_skeleton.death", 5, 0.4f);
            Mob m = conjure(i, spot, 2, UraniumBosses.WRECK);
            if (m == null) { back(pos()); return; }
            STILL.add(m);
            m.setYRot(yaw());
            m.setPos(spot.x, home.y - m.getBbHeight() - 1, spot.z);
            w = new Wreck();
            w.m = m;
            w.who = i;
            w.left = CORPSE * (1 + 0.6f * (players - 1));
            wrecks.add(w);
            lastWreck = i;
        }
        if (w == null) return;
        if (t > 62 && t <= 86) { double k = (t - 62) / 24.0; k = 1 - (1 - k) * (1 - k); w.m.setPos(spot.x, home.y - (w.m.getBbHeight() + 1) * (1 - k), spot.z); if (t % 3 == 0) UraniumBosses.parts(l, ParticleTypes.SCULK_SOUL, spot.add(0, 1, 0), 8, 1.2, 0.05); }
        if (t >= 88 && t < 106) { // la boule tourne, puis plonge dans sa poitrine
            double k = (t - 87) / 19.0, a = t * 0.16 + k * 9;
            ball(high.lerp(chest(w.m), k * k).add(Math.cos(a) * 2.4 * (1 - k), 0, Math.sin(a) * 2.4 * (1 - k)), 0.7 - 0.35 * k);
            if (t == 90) UraniumBosses.sound(l, spot, "entity.vex.charge", 5, 0.5f);
        }
        if (t == 106) {
            Vec3 c = chest(w.m);
            int hue = blend(MASKS[i].color, SOUL);
            fx(UraniumBosses.FLASH, spot, 0.55, 0, 0, 12, SOUL);
            fx(UraniumBosses.SPHERE, c, 0.4, 9, 0, 14, SOUL);
            fx(UraniumBosses.RAYS, c, 7, 0, 0, 22, hue);
            fx(UraniumBosses.RING, spot, 1, 20, 2, 18, hue);
            UraniumBosses.rocks(l, spot, 4, 16, 20, rnd);
            for (String s : new String[]{"entity.warden.roar", "entity.lightning_bolt.thunder", "entity.generic.explode"}) UraniumBosses.sound(l, spot, s, 5, 0.6f);
            shake(1.6, 24);
        }
        if (t < 116) return;
        w.m.setPos(spot.x, home.y, spot.z);
        wake(w.m);
        spot = null;
        signCd = 30;
        set(POSSESS);
    }

    /** 24 : il EST le cadavre. Son corps a lui n'existe plus ; tout passe par le mort. */
    void possess() {
        Wreck w = wrecks.isEmpty() ? null : wrecks.getFirst();
        b.setInvisible(true);
        b.setDeltaMovement(Vec3.ZERO);
        if (w == null || w.m.isRemoved()) { wrecks.clear(); leave(floor(b.position()), false); return; }
        w.t++;
        signCd--;
        b.setPos(w.m.getX(), home.y + 20, w.m.getZ());
        if (t % 5 == 0) UraniumBosses.parts(l, ParticleTypes.SOUL_FIRE_FLAME, chest(w.m), 4, 0.5, 0.04); // on voit qu'il est dedans
        if (t % 26 == 0) UraniumBosses.sound(l, w.m.position(), "entity.warden.heartbeat", 3, 0.7f);
        if (w.t > 1400 && UraniumBosses.fight(w.m).atk == 0) shatter(w, false);
    }

    /** Il quitte le cadavre : soit il saute dans une autre tombe, soit il reprend corps. */
    void leave(Vec3 p, boolean earned) {
        b.setPos(p.x, home.y, p.z);
        fence(b);
        if (hops > 0 && !due()) {
            hops--;
            mask = (lastWreck + 1 + rnd.nextInt(5)) % 6;
            set(RAISE);
            t = 24; // deja une boule
            spot = floor(pos());
            return;
        }
        torn = earned;
        spot = p;
        set(RETURN);
    }

    /** 25 : la boule ressort, monte, et il reprend corps autour d'elle. */
    void comeBack() {
        still();
        if (t <= 14) { Vec3 a = floor(pos()).add(0, 2.4, 0), z = heart(); ball(a.lerp(z, Math.min(1, t / 12.0)), 0.4 + 0.03 * t); }
        if (t == 1) { snd("particle.soul_escape", 6, 0.5); snd("entity.vex.death", 4, 0.5); }
        if (t == 12) { b.setInvisible(false); fx(UraniumBosses.IMPLODE, heart(), 16, 0, 0, 16, SOUL); if (target != null) face(360); }
        if (t == 28) { fx(UraniumBosses.SPHERE, heart(), 0.6, 13, 0, 14, SOUL); fx(UraniumBosses.RING, floor(pos()), 1, 14, 2, 14, SOUL); snd("entity.wither.ambient", 4, 0.4); shake(0.9, 12); }
    }

    /** Un coup sur un cadavre : sa resistance baisse, et Ylem en sent la moitie. */
    void chip(Wreck w, ServerLevel l, DamageSource s, float amount) {
        if (b.tickCount - w.hitAt < 8) return;
        w.hitAt = b.tickCount;
        w.left -= Math.min(12, amount);
        if (UraniumBosses.fight(w.m) instanceof UraniumUriel u && u.atk == UraniumUriel.COUNTDOWN) u.burn += Math.min(12, amount); // on peut encore casser son compte a rebours
        w.m.hurtTime = w.m.hurtDuration = 10;
        UraniumBosses.parts(l, ParticleTypes.SOUL, w.m.position().add(0, w.m.getBbHeight() * 0.6, 0), 6, 0.6, 0.05);
        UraniumBosses.sound(l, w.m.position(), "entity.skeleton.hurt", 1.6f, 0.5f);
        b.hurtServer(l, s, amount * 0.75f);
        if (w.left <= 0) shatter(w, true);
    }

    /** Le cadavre retombe en morceaux, sa tombe se referme, et la boule en ressort. Detruit par les joueurs, Ylem en revient etourdi. */
    void shatter(Wreck w, boolean earned) {
        wrecks.remove(w);
        STILL.remove(w.m);
        Vec3 p = floor(w.m.position());
        fx(UraniumBosses.SPHERE, p.add(0, 2, 0), 0.5, 7, 0, 14, SOUL);
        fx(UraniumBosses.RING, p, 0.6, 9, 1.4, 12, blend(MASKS[w.who].color, SOUL));
        UraniumBosses.rocks(l, p, 2.4, 12, 18, rnd);
        for (int i = 0; i < 6; i++) UraniumBosses.spike(l, floor(p.add(UraniumBosses.dir(i * 60 + rnd.nextInt(40)).scale(1.6))), Blocks.BONE_BLOCK.defaultBlockState(), 0.7, 1.4 + rnd.nextDouble(), rnd.nextDouble() * 6, 0.7, 30, false);
        UraniumBosses.sound(l, p, "entity.skeleton.death", 4, 0.4f);
        UraniumBosses.sound(l, p, "entity.generic.explode", 2, 0.7f);
        shake(0.9, 12);
        dismiss(w.m);
        if (tomb != null) { tomb.gone(); tomb = null; }
        if (atk == POSSESS) leave(p, earned);
    }

    /** Un cadavre ne tient pas : chaque attaque finie, la lumiere s'echappe de lui (cercle, puis explosion). */
    void leak(UraniumBosses.Fight f) {
        Vec3 p = floor(f.b.position());
        double r = 3.6;
        fx(UraniumBosses.CIRCLE, p, r, 0, 0, 16, SOUL);
        UraniumBosses.later(16, () -> {
            if (!b.isAlive() || atk == FALL || atk == DEATH || atk == STAGGER || corpse(f.b) == null) return;
            fx(UraniumBosses.SPHERE, p.add(0, 1, 0), 0.5, r * 1.3, 0, 10, SOUL);
            fx(UraniumBosses.PILLAR, p, r * 0.4, 9, 0, 9, SOUL);
            UraniumBosses.sound(l, p, "entity.generic.explode", 1.4f, 1.2f);
            for (ServerPlayer e : foes(60)) if (e.position().subtract(p).horizontalDistance() < r) UraniumBosses.hurt(l, b, e, DMG_STAR * 0.7f, new Vec3(0, 0.4, 0), 0);
            ember(p, 2.4, 80);
        });
        Wreck w = corpse(f.b);
        if (w != null && signCd <= 0) { signCd = 46; signature(w.who, p); }
    }

    /** Ce que la mort a fait de chacun : apres une attaque, Ylem ajoute la sienne, a la maniere du boss qu'il porte. */
    void signature(int who, Vec3 p) {
        switch (who) {
            case 0 -> { for (int i = 0; i < 8; i++) UraniumBosses.fissure(l, b, p, i * 45 + rnd.nextInt(20), 16, DMG_STAR * 0.8f, SOUL); crash(p, 0.9); } // Vaelkor : le corium est devenu feu d'ame
            case 1 -> { for (ServerPlayer q : foes(60)) { toll(ahead(q, 12)); for (int i = 0; i < 3; i++) { Vec3 g = floor(q.position().add(UraniumBosses.dir(i * 120 + rnd.nextInt(60)).scale(6))); UraniumBosses.bolt(l, g.add(0, 40, 0), g, 12, SOUL); toll(g); } } } // Donar : la foudre des morts, sur vous et autour
            case 2 -> { for (int i = 0; i < 4; i++) { double v = 0.5 + i * 0.14; UraniumBosses.later(1 + i * 11, () -> { if (b.isAlive() && atk != SHIFT && atk != DEATH) shock(p, 1.5, 32, v, DMG_RING, SOUL); }); } UraniumBosses.sound(l, p, "block.bell.use", 6, 0.5f); } // Orlogar : le temps bafouille, quatre ondes de plus en plus rapides
            case 3 -> { for (ServerPlayer q : foes(60)) for (int i = 0; i < 6; i++) { Vec3 g = q.position().add(UraniumBosses.dir(i * 60).scale(4.6)); star(g, 1.9, 18 + i * 3, DMG_STAR * 0.7f, 0xFF7AB8); if (i % 2 == 0) ember(g, 1.8, 110); } } // Vesper : une couronne de poison qui se ferme
            case 4 -> { for (int k = 0; k < 4; k++) { int n = 7 + k * 4; for (int i = 0; i < n; i++) grave(p.add(UraniumBosses.dir(i * 360f / n + k * 13).scale(5 + k * 4)), 1.8, 8 + k * 8); } shock(p, 2, 30, 0.7, DMG_RING, SOUL); } // Rufus : l'arene se couvre de tombes
            default -> { for (int i = 0; i < 14; i++) star(p.add(UraniumBosses.dir(rnd.nextInt(360)).scale(4 + rnd.nextInt(16))), 2.1, 14 + i * 2, DMG_STAR * 0.8f, 0xFFE9B0); for (ServerPlayer q : foes(60)) star(q.position(), 2.4, 20, DMG_STAR, 0xFFE9B0); } // Uriel : les plumes tombent, une a une
        }
    }

    /** Entre deux possessions, il se bat lui-meme ; puis il en appelle un autre. */
    void corpses() {
        int s = step();
        if (!dead() || titan() || s < 2 || s > 8 || !wrecks.isEmpty() || --wreckCd > 0 || atk != 0 || chain != 0 || due()) return;
        int n = Math.min(6, s - 1), i = rnd.nextInt(n);
        mask = i == lastWreck && n > 1 ? (i + 1) % n : i;
        hops = s == 8 ? 1 : 0;
        again = 0;
        chain = RAISE;
    }

    // ------------------------------------------------------------------ 21 : la moisson : trois tours de faux. Sous lui ou tres loin, rien d'autre.
    void reap() {
        if (t < 20) face(10);
        if (t == 4) { fx(UraniumBosses.TITLE, pos(), 62, 0, 0, 60, SOUL); fx(UraniumBosses.CIRCLE, floor(pos()), 11.5, 0, 0, 22, SOUL); snd("block.respawn_anchor.charge", 4, 0.6); snd("item.trident.riptide_3", 3, 0.5); }
        if (t < 26 || t > 74) { still(); if (t == 84) { shock(floor(pos()), 3, 32, 0.8, DMG_RING, SOUL); for (int i = 0; i < 8; i++) UraniumBosses.fissure(l, b, floor(pos()), i * 45, 18, DMG_STAR * 0.8f, SOUL); crash(floor(pos()), 1.2); } return; }
        if (target != null) { Vec3 d = target.position().subtract(pos()).multiply(1, 0, 1); double k = Math.min(0.30, d.length() * 0.05); Vec3 v = d.lengthSqr() < 0.04 ? Vec3.ZERO : d.normalize().scale(k); glide(v.x, v.z); }
        if ((t - 26) % 8 == 0) { swing(0.8 + (t - 26) / 120.0); fx(UraniumBosses.RING, floor(pos()), 3, 11, 1.2, 8, SOUL); }
        blade(1 + (t - 26) / 16, DMG_CUT, 0.9, 0.35);
    }

    // ------------------------------------------------------------------ 22 : les tombes : le sol se couvre d'os, en cercles puis sous les pieds
    void graves() {
        still();
        if (t < 24) face(8);
        if (t == 12) { fx(UraniumBosses.IMPLODE, heart(), 14, 0, 0, 16, SOUL); snd("entity.warden.roar", 4, 0.6); }
        if (t == 30) {
            Vec3 c = floor(pos());
            crash(c, 1.8);
            fx(UraniumBosses.RING, c, 1, 26, 2, 22, SOUL);
            for (int k = 0; k < 5; k++) { int n = 6 + k * 4; for (int i = 0; i < n; i++) grave(c.add(UraniumBosses.dir(i * 360f / n + k * 17).scale(4.5 + k * 4)), 1.7, 6 + k * 6); }
        }
        if (t == 42 || t == 54 || t == 66) for (ServerPlayer p : foes(50)) {
            Vec3 q = ahead(p, 18);
            grave(q, 2.0, 14);
            for (int i = 0; i < 5; i++) grave(q.add(UraniumBosses.dir(i * 72 + t * 5).scale(5)), 1.8, 20);
        }
    }

    /** Une tombe : cercle, puis un pic d'os qui projette en l'air. */
    void grave(Vec3 at, double r, int wait) {
        Vec3 p = floor(at);
        if (p.subtract(home).horizontalDistance() > UraniumGenesis.RADIUS + 1) return;
        fx(UraniumBosses.CIRCLE, p, r, 0, 0, wait, SOUL);
        UraniumBosses.later(wait, () -> {
            if (!b.isAlive() || atk == FALL || atk == DEATH || atk == STAGGER) return;
            for (int i = 0; i < 3; i++) UraniumBosses.spike(l, p.add(rnd.nextDouble() * 1.4 - 0.7, 0, rnd.nextDouble() * 1.4 - 0.7), (i == 0 ? Blocks.BONE_BLOCK : rnd.nextBoolean() ? Blocks.BONE_BLOCK : Blocks.SOUL_SOIL).defaultBlockState(), 0.8 - i * 0.12, 3.6 - i * 0.8 + rnd.nextDouble(), rnd.nextDouble() * 6, 0.12 + i * 0.22, 12, false);
            UraniumBosses.parts(l, ParticleTypes.SOUL_FIRE_FLAME, p.add(0, 0.5, 0), 6, 0.5, 0.06);
            UraniumBosses.sound(l, p, "entity.evoker_fangs.attack", 1.5f, 0.6f);
            UraniumBosses.sound(l, p, "block.bone_block.break", 2, 0.5f);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(r + 1, 4, r + 1))) if (UraniumBosses.valid(e) && e.position().subtract(p).horizontalDistance() < r + e.getBbWidth() / 2 && cool(e, 10)) UraniumBosses.hurt(l, b, e, DMG_GRAVE, new Vec3(0, 0.85, 0), 0);
        });
    }

    // ------------------------------------------------------------------ 23 : la complainte : quatre glas, chacun tombe la ou vous etiez ; entre deux, une onde a sauter
    void lament() {
        still();
        if (t < 24) face(6);
        if (t == 24) fx(UraniumBosses.TITLE, pos(), 83, 0, 0, 60, GOLD);
        for (int k = 0; k < 4; k++) {
            if (t == 24 + k * 20) {
                snd("block.bell.use", 6, 0.4);
                snd("entity.wither.ambient", 4, 0.4 + k * 0.08);
                fx(UraniumBosses.SPHERE, heart().add(0, 3, 0), 1, 16, 0, 16, SOUL);
                shake(0.6 + k * 0.15, 10);
                for (ServerPlayer p : foes(60)) toll(ahead(p, 9));
            }
            if (t == 34 + k * 20 && k < 3) { if (k % 2 == 1) arc(floor(pos()), 2, 34, 0.85, DMG_RING * 1.4f); else shock(floor(pos()), 2, 34, 0.85, DMG_RING, SOUL); }
        }
    }

    void toll(Vec3 at) {
        Vec3 p = floor(at);
        fx(UraniumBosses.CIRCLE, p, 3.8, 0, 0, 17, SOUL);
        fx(UraniumBosses.IMPLODE, p.add(0, 1, 0), 6, 0, 0, 16, SOUL);
        UraniumBosses.later(17, () -> {
            if (!b.isAlive() || atk == FALL || atk == DEATH || atk == STAGGER) return;
            fx(UraniumBosses.PILLAR, p, 1.9, 26, 0, 14, SOUL);
            fx(UraniumBosses.SPHERE, p.add(0, 1, 0), 0.5, 5, 0, 10, WHITE);
            UraniumBosses.sound(l, p, "entity.lightning_bolt.impact", 3, 0.6f);
            UraniumBosses.sound(l, p, "particle.soul_escape", 4, 0.6f);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(5, 5, 5))) if (UraniumBosses.valid(e) && e.position().subtract(p).horizontalDistance() < 3.8 + e.getBbWidth() / 2) UraniumBosses.hurt(l, b, e, DMG_TOLL, new Vec3(0, 0.5, 0), 0);
            ember(p, 3, 90);
        });
    }

    // ------------------------------------------------------------------ feu d'ame au sol
    void ember(Vec3 c, double r, int life) {
        if (embers.size() > 13) return; // il reste toujours de la place pour bouger
        Ember e = new Ember();
        e.c = floor(c);
        e.r = r;
        e.life = life;
        embers.add(e);
        fx(UraniumBosses.CLOUD, e.c.add(0, 0.05, 0), r, 0, 0, life, SOUL);
    }

    void tickEmbers() {
        for (Iterator<Ember> it = embers.iterator(); it.hasNext(); ) {
            Ember e = it.next();
            if (++e.age > e.life) { it.remove(); continue; }
            if (e.age % 4 == 0) UraniumBosses.parts(l, ParticleTypes.SOUL_FIRE_FLAME, e.c.add((rnd.nextDouble() - 0.5) * e.r, 0.2, (rnd.nextDouble() - 0.5) * e.r), 1, 0.2, 0.01);
            if (e.age % 10 == 0) for (ServerPlayer p : foes(60)) if (p.position().subtract(e.c).horizontalDistance() < e.r && p.getY() - e.c.y < 1.2) UraniumBosses.hurt(l, b, p, DMG_SOUL, Vec3.ZERO, 0);
        }
    }

    // ================================================================== 26 : la grande tombe. Les six en sortent, puis lui ; il les avale.
    void size(LivingEntity e, double k) { var a = e.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE); if (a != null) a.setBaseValue(k); }

    /** Direction dans laquelle l'enfant i sort de la tombe : les deux plus grands sur les cotes. */
    static final int[] SEAT = {0, 58, -20, 20, -104, 104};
    /** La tombe : la ou il est mort (jamais trop pres du bord). */
    Vec3 pit;
    Vec3 aside(double deg, double r) { return floor(pit.add(UraniumBosses.dir((float) deg).scale(r))); }
    Mob kid(int i) { Mob m = i < ghosts.size() ? ghosts.get(i) : null; return m == null || m.isRemoved() ? null : m; }
    void act(int i, int state) { Mob m = kid(i); if (m != null && UraniumBosses.poise(m) != state) UraniumBosses.data(m, 2, state); }
    static float toward(Vec3 a, Vec3 z) { return (float) Math.toDegrees(Math.atan2(-(z.x - a.x), z.z - a.z)); }
    /** Un pas vers un point, en le regardant (back : en lui tournant le dos). */
    void walk(Mob m, Vec3 to, double speed, boolean back) {
        Vec3 p = m.position(), d = to.subtract(p);
        double n = d.length();
        if (n < 0.05) return;
        Vec3 q = p.add(d.scale(Math.min(1, speed / n)));
        if (d.horizontalDistance() > 0.05) m.setYRot(back ? toward(to, p) : toward(p, to));
        m.setPos(q.x, q.y, q.z);
    }
    /** Point d'un os de Ylem dans le monde, a sa taille du moment. */
    Vec3 bone(String s, double y, double z) { return b.position().add(UraniumForge.YLEM.socket(FEAST, t, s, 0, y, z, b.position(), yaw()).subtract(b.position()).scale(b.getScale())); }
    /** L'enfant pend par le milieu du corps a ce point. */
    void hang(Mob m, Vec3 at, double k) { size(m, k); m.setPos(at.x, at.y - m.getBbHeight() * 0.55, at.z); }
    void cryOut(Vec3 p, int i, double pitch) { UraniumBosses.sound(l, p, i == 3 ? "entity.vex.death" : i == 5 ? "entity.allay.death" : i == 4 ? "entity.ravager.hurt" : "entity.zombie_villager.hurt", 6, (float) pitch); UraniumBosses.sound(l, p, "entity.ghast.scream", 2.4f, (float) pitch + 0.3f); }
    /** Il l'a mange : eclat de sa couleur, et il grandit. */
    void swallowed(int i, Vec3 at) {
        Mob m = kid(i);
        if (m != null) { STILL.remove(m); m.discard(); }
        size(b, b.getScale() + 0.1);
        fx(UraniumBosses.SPHERE, at, 0.5, 8, 0, 12, MASKS[i].color);
        fx(UraniumBosses.RING, floor(b.position()), 2, 22, 1.4, 14, MASKS[i].color);
        for (String q : new String[]{"entity.generic.eat", "entity.ravager.attack", "block.bone_block.break"}) snd(q, 8, 0.35);
        snd("entity.warden.heartbeat", 8, 0.4);
        shake(1.3 + i * 0.15, 12);
    }

    void feast() {
        still();
        if (t == 1) {
            Vec3 d = b.position().subtract(home).multiply(1, 0, 1);
            pit = floor(home.add(d.length() > 7 ? d.normalize().scale(7) : d));
            b.setPos(pit.x, pit.y, pit.z);
            b.setYRot(0);
            b.setHealth(1);
            poise = 0;
            chain = 0;
            b.setInvisible(false);
            size(b, 1.5);
            fx(UraniumBosses.BLACKOUT, pit, 0.9, 0, 0, 60, 0x030104);
            snd("block.beacon.deactivate", 6, 0.3);
        }
        if (pit == null) pit = floor(home); // lance par commande
        tombOpens();
        first();
        others();
        if (t >= 300) hunt();
        light();
        if (t < FULL) return;
        for (Mob m : ghosts) if (m != null) { STILL.remove(m); m.discard(); }
        ghosts.clear();
        b.setInvisible(false);
        b.setPos(pit.x, home.y, pit.z);
        UraniumBosses.data(b, 1, 19);
        size(b, WIDE);
        set(BIRTH);
        fx(UraniumBosses.FLASH, pit, 1, 0, 0, 34, 0xFFFFFF);
    }

    /** 0 a 80 : la terre se souleve, ca cogne de l'interieur, et la dalle saute. */
    void tombOpens() {
        if (t < 60 && t % 12 == 0) { snd("entity.warden.heartbeat", 7, 0.35 + t / 300.0); shake(0.3 + t / 90.0, 10); }
        if (t == 20) { if (tomb != null) tomb.gone(); tomb = new Tomb(pit, 0, 0, 3.0); }
        if (t == 22) { tomb.rise(); fx(UraniumBosses.CIRCLE, pit, 11, 0, 0, 34, SOUL); snd("entity.warden.dig", 7, 0.3); }
        if (t > 22 && t < 46 && t % 4 == 0) { UraniumBosses.rocks(l, pit, 11, 14, 14, rnd); shake(0.9, 7); snd("block.deepslate.break", 5, 0.4); }
        if (t == 46) { crash(pit, 2); snd("block.bell.use", 8, 0.3); fx(UraniumBosses.RING, pit, 4, 34, 2, 26, SOUL); }
        if (t == 56 || t == 62 || t == 67) { snd("entity.zombie.attack_iron_door", 7, 0.4); shake(0.8, 5); UraniumBosses.parts(l, ParticleTypes.SCULK_SOUL, pit.add(0, 3.4, 0), 14, 1.6, 0.05); if (tomb != null) { tomb.put(tomb.lid, 0.35, -0.05, 0, 2); UraniumBosses.later(3, () -> { if (tomb != null && atk == FEAST && t < 72) tomb.put(tomb.lid, 0, 0, 0, 2); }); } }
        if (t == 72 && tomb != null) { tomb.burst(); for (String s : new String[]{"entity.generic.explode", "block.vault.open_shutter", "item.mace.smash_ground_heavy"}) snd(s, 7, 0.4); fx(UraniumBosses.PILLAR, pit, 3.2, 60, 0, 60, SOUL); fx(UraniumBosses.SPHERE, pit.add(0, 3, 0), 1, 12, 0, 14, SOUL); shake(2.2, 20); UraniumBosses.later(14, () -> { if (atk == FEAST) crash(pit.add(UraniumBosses.local(Vec3.ZERO, 0, 0, 8.5, 0)), 1.2); }); }
    }

    Mob climb(int i) {
        Mob m = create(MASKS[i].id, pit.add(0, -9, 0), aside(SEAT[i], 20));
        while (ghosts.size() <= i) ghosts.add(null);
        ghosts.set(i, m);
        if (m == null) return null;
        UraniumBosses.data(m, 1, MASKS[i].form);
        UraniumBosses.data(m, 2, UraniumBosses.CRAWL);
        m.setInvulnerable(true);
        STILL.add(m);
        l.addFreshEntity(m);
        return m;
    }

    /** Sortie de la tombe : il se hisse sur le bord, bascule, roule, puis rampe. u : ticks depuis son apparition. */
    void escape(int i, int u, double far, double speed) {
        Mob m = kid(i);
        if (m == null) return;
        double a = Math.toRadians(SEAT[i]), rim = Math.min(7.8 / Math.max(0.01, Math.abs(Math.cos(a))), 5.4 / Math.max(0.01, Math.abs(Math.sin(a))));
        if (u == 1) { UraniumBosses.sound(l, pit, "particle.soul_escape", 6, 0.6f + i * 0.07f); fx(UraniumBosses.SPHERE, pit.add(0, 2.4, 0), 0.5, 4, 0, 10, blend(MASKS[i].color, SOUL)); }
        if (u <= 12) { double k = u / 12.0; Vec3 p = pit.lerp(aside(SEAT[i], rim), k); m.setPos(p.x, pit.y - 5 + 7.6 * Math.sqrt(k), p.z); m.setYRot(SEAT[i]); }
        else if (u <= 18) { double k = (u - 12) / 6.0; Vec3 p = aside(SEAT[i], rim + 2.2 * k); m.setPos(p.x, pit.y + 2.6 * (1 - k * k), p.z); act(i, UraniumBosses.ROLL); if (u == 18) { UraniumBosses.sound(l, p, "entity.generic.big_fall", 4, 0.6f); UraniumBosses.rocks(l, p, 1.4, 5, 10, rnd); fx(UraniumBosses.SHAKE, p, 0.5, 0, 0, 7, 0); } }
        else if (u <= 32) { Vec3 p = aside(SEAT[i], rim + 2.2 + (1 - Math.pow(1 - (u - 18) / 14.0, 2)) * 3.4); m.setPos(p.x, p.y, p.z); }
        else { act(i, UraniumBosses.CRAWL); walk(m, aside(SEAT[i], far), speed, false); if (u % 14 == 0) UraniumBosses.sound(l, m.position(), "block.gravel.step", 3, 0.5f); }
    }

    /** 76 a 184 : le premier s'echappe en rampant. La main de son pere jaillit, l'attrape par les jambes et le ramene au fond. */
    void first() {
        if (t < 76 || t > 186) return;
        if (t == 76) climb(0);
        Mob m = kid(0);
        if (m == null) return;
        if (t < 157) escape(0, t - 76, 14.6, 0.045);
        if (t >= 147 && t < 190) { double k = t < 155 ? (t - 147) / 8.0 : t < 160 ? 1 : Math.max(0, 1 - (t - 160) / 16.0); b.setPos(pit.x, pit.y, pit.z + 4.8 * k); } // il se jette a moitie hors de la tombe
        if (t == 120) UraniumBosses.sound(l, m.position(), "entity.zombie_villager.ambient", 4, 0.7f);
        if (t == 147) { crash(pit.add(0, 0, 7), 1.6); for (String s : new String[]{"entity.warden.roar", "entity.evoker_fangs.attack"}) snd(s, 7, 0.5); UraniumBosses.rocks(l, pit, 8, 14, 14, rnd); }
        Vec3 h = bone("fin_l", -6, 4);
        if (t == 157) { act(0, UraniumBosses.DRAG); cryOut(m.position(), 0, 0.7); from = m.position(); to = h; shake(1.4, 12); fx(UraniumBosses.RING, floor(m.position()), 0.5, 6, 1, 10, SOUL); }
        if (t >= 157 && t < 178) { // il gratte le sol, tire en arriere au rythme de la main
            Vec3 p = from == null ? h : from.add(h.subtract(to == null ? h : to).multiply(1, 0, 1).scale(1.35));
            double r = p.subtract(pit).horizontalDistance();
            m.setPos(p.x, r > 7.6 ? pit.y : pit.y + 2.4 - (7.6 - r) * 1.6, p.z);
            m.setYRot(0);
            if (t % 3 == 0) { UraniumBosses.sound(l, p, "block.deepslate.break", 4, 0.5f); UraniumBosses.rocks(l, floor(p), 1, 3, 8, rnd); }
        }
        if (t == 178) {
            STILL.remove(m);
            m.discard();
            cryOut(pit, 0, 0.45);
            for (String q : new String[]{"entity.generic.eat", "block.bone_block.break", "entity.ravager.attack"}) snd(q, 8, 0.3);
            fx(UraniumBosses.PILLAR, pit, 2.4, 22, 0, 20, MASKS[0].color);
            UraniumBosses.parts(l, UraniumBosses.dust(MASKS[0].color, 3), pit.add(0, 3, 0), 70, 1.6, 0.3);
            shake(1.6, 16);
            size(b, b.getScale() + 0.1);
        }
    }

    /** 188 a 480 : les cinq autres. Ils tombent, rampent, essaient de se relever, supplient. */
    void others() {
        for (int i = 1; i < 6; i++) {
            int at = 178 + i * 10 + (i == 5 ? 4 : 0);
            if (t == at) climb(i);
            Mob m = kid(i);
            if (m == null || t < at || t >= 480) continue;
            int u = t - at;
            double far = i == 4 ? 16 : 13.5;
            if (u < 104) escape(i, u, far, 0.09);
            else if (t < 392) { act(i, UraniumBosses.STAND); if (u == 104) m.setYRot(m.getYRot() + (i % 2 == 0 ? 70 : -70)); if ((t + i * 9) % 46 == 0) { UraniumBosses.sound(l, m.position(), "entity.generic.small_fall", 4, 0.5f); UraniumBosses.parts(l, ParticleTypes.SOUL, m.position(), 6, 0.6, 0.04); } }
            else { act(i, UraniumBosses.COWER); m.setYRot(toward(m.position(), b.position())); if (t < 440) { Vec3 p = m.position().add(m.position().subtract(pit).multiply(1, 0, 1).normalize().scale(0.05)); m.setPos(p.x, p.y, p.z); } }
        }
        speak(236, 52, 1, false);
        speak(342, 53, 3, false);
        speak(418, 56, 6, false);
    }

    /** 300 a 726 : il sort, a moitie efface, et les devore. */
    void hunt() {
        if (t == 300 || t == 324 || t == 360) { crash(pit, 1.6); UraniumBosses.rocks(l, pit, 7, 18, 20, rnd); fx(UraniumBosses.RING, pit, 2, 18, 2, 16, SOUL); snd("entity.warden.emerge", 5, 0.5); }
        if (t > 300 && t < 700 && t % 3 == 0) UraniumBosses.parts(l, t % 2 == 0 ? ParticleTypes.SOUL : ParticleTypes.SCULK_SOUL, b.position().add(0, 7, 0), 5, 2.6, 0.03);
        if (t == 398) { if (tomb != null) tomb.gone(); tomb = null; snd("entity.warden.roar", 7, 0.35); snd("entity.ghast.scream", 5, 0.3); shake(1.8, 26); }
        Vec3 left = bone("fin_l", -6, 4), right = bone("fin_r", -6, 4), mouth = bone("jawd", 2, 8);

        // le deuxieme (Donar) : pris a deux mains, dechire en deux, une moitie apres l'autre
        Mob d = kid(1);
        if (d != null && t >= 480 && t < 500) { turnTo(d.position(), 14); if (t == 490) { cryOut(d.position(), 1, 0.7); act(1, UraniumBosses.CRAWL); } if (t > 490) walk(d, aside(SEAT[1], 20), 0.05, false); }
        if (d != null && t >= 500 && t < 534) { if (t == 500) { from = d.position(); act(1, UraniumBosses.HELD); snd("entity.evoker_fangs.attack", 7, 0.4); shake(1, 8); } double k = Math.min(1, (t - 500) / 9.0); Vec3 mid = left.add(right).scale(0.5); hang(d, from.add(0, 2, 0).lerp(mid, k), 1); d.setYRot(yaw() + 180); if (t >= 516 && t % 5 == 0) { snd("block.bone_block.break", 6, 0.5 + (t - 516) / 40.0); shake(0.4 + (t - 516) / 18.0, 5); cryOut(mid, 1, 0.6 + (t - 516) / 30.0); } }
        if (d != null && t == 534) { // il se rompt
            act(1, UraniumBosses.TOP);
            Mob half = create(MASKS[1].id, d.position(), b.position());
            if (half != null) { UraniumBosses.data(half, 1, MASKS[1].form); UraniumBosses.data(half, 2, UraniumBosses.BOTTOM); half.setInvulnerable(true); STILL.add(half); l.addFreshEntity(half); while (ghosts.size() < 6) ghosts.add(null); ghosts.add(half); }
            Vec3 mid = left.add(right).scale(0.5);
            for (String q : new String[]{"entity.lightning_bolt.impact", "block.bone_block.break", "entity.ravager.hurt", "item.shield.break"}) snd(q, 8, 0.5);
            fx(UraniumBosses.SPHERE, mid, 0.5, 4, 0, 7, MASKS[1].color);
            for (int i = 0; i < 6; i++) UraniumBosses.bolt(l, mid, floor(pit.add(UraniumBosses.dir(rnd.nextInt(360)).scale(12))), 9, MASKS[1].color);
            UraniumBosses.parts(l, UraniumBosses.dust(MASKS[1].color, 3), mid, 80, 1.2, 0.4);
            UraniumBosses.parts(l, ParticleTypes.SOUL_FIRE_FLAME, mid, 40, 0.8, 0.2);
            shake(2.2, 18);
        }
        Mob half = ghosts.size() > 6 ? ghosts.get(6) : null;
        if (t >= 534 && d != null) { double k = Mth.clamp((t - 556) / 6.0, 0, 1); hang(d, t < 556 ? left : left.lerp(mouth, k), 1 - 0.75 * k); d.setYRot(yaw() + 180); if (t >= 562) swallowed(1, mouth); }
        if (t >= 534 && half != null && !half.isRemoved()) { double k = Mth.clamp((t - 567) / 6.0, 0, 1); size(half, 1 - 0.75 * k); Vec3 p = t < 567 ? right : right.lerp(mouth, k); half.setPos(p.x, p.y - half.getBbHeight() * 0.3, p.z); half.setYRot(yaw() + 180); if (t >= 573) { STILL.remove(half); half.discard(); for (String q : new String[]{"entity.generic.eat", "block.bone_block.break"}) snd(q, 8, 0.3); shake(1, 10); } }

        // la troisieme (Vesper) : gobee tout entiere, la tete en arriere
        Mob v = kid(3);
        if (v != null && t >= 574 && t < 594) { turnTo(v.position(), 18); if (t == 582) { act(3, UraniumBosses.CRAWL); cryOut(v.position(), 3, 0.9); } if (t > 582) walk(v, aside(SEAT[3], 24), 0.08, false); }
        if (v != null && t >= 594) { if (t == 594) { act(3, UraniumBosses.HELD); from = v.position(); snd("entity.evoker_fangs.attack", 7, 0.5); shake(0.8, 8); } double k = Math.min(1, (t - 594) / 6.0), z = Mth.clamp((t - 609) / 7.0, 0, 1); hang(v, from.add(0, 2, 0).lerp(left, k).lerp(mouth, z), 1 - 0.8 * z); if (t == 608) cryOut(left, 3, 1.1); if (t >= 616) swallowed(3, mouth); }

        // les trois autres ont compris : ils s'enfuient. Il les rattrape.
        int[] run = {2, 4, 5}, bite = {642, 670, 702};
        for (int j = 0; j < 3; j++) {
            Mob m = kid(run[j]);
            if (m == null || t < 540 + j * 6) continue;
            if (t < bite[j] - 5) {
                boolean fall = (t + j * 23) % 62 < 14 && t < bite[j] - 40; // ils trebuchent
                act(run[j], fall ? UraniumBosses.ROLL : UraniumBosses.FLEE);
                Vec3 out = m.position().subtract(b.position()).multiply(1, 0, 1).normalize(), side = new Vec3(-out.z, 0, out.x).scale(0.7 * Math.sin(t * 0.06 + j * 2)), q = m.position().add(out.add(side).scale(4)), c = q.subtract(home).multiply(1, 0, 1);
                if (c.length() > 26) q = home.add(c.normalize().scale(26)).add(side.scale(5)); // le bord du monde
                walk(m, new Vec3(q.x, home.y + (run[j] == 5 && t > 640 ? Math.min(6, (t - 640) * 0.2) : 0), q.z), fall ? 0.12 : run[j] == 4 ? 0.26 : 0.30, false);
                if (run[j] == 4 && t % 9 == 0) { UraniumBosses.sound(l, m.position(), "item.mace.smash_ground", 3, 0.5f); fx(UraniumBosses.SHAKE, m.position(), 0.5, 0, 0, 6, 0); }
            }
            if (t >= bite[j] - 22 && t < bite[j]) { // il fond sur lui
                Vec3 gap = m.position().subtract(b.position()).multiply(1, 0, 1);
                double stop = 5.5 * b.getScale() / 1.8, go = Math.max(0, gap.length() - stop);
                turnTo(m.position(), 30);
                if (t < bite[j] - 4) { Vec3 p = b.position().add(gap.normalize().scale(Math.min(go, Math.max(0.6, go / Math.max(1, bite[j] - 5 - t))))); b.setPos(p.x, home.y, p.z); }
                if (t == bite[j] - 18) { snd("entity.warden.roar", 7, 0.5); cryOut(m.position(), run[j], 0.8); }
                if (t % 3 == 0) UraniumBosses.rocks(l, floor(b.position()), 3, 5, 10, rnd);
            }
            if (t >= bite[j] - 5) { if (t == bite[j] - 5) { act(run[j], UraniumBosses.HELD); spot = m.position(); } double k = Mth.clamp((t - bite[j] + 5) / 5.0, 0, 1); size(m, 1 - 0.8 * k); Vec3 p = spot.lerp(mouth.add(0, -m.getBbHeight() * 0.5, 0), k); m.setPos(p.x, p.y, p.z); }
            if (t >= bite[j]) { swallowed(run[j], mouth); spot = null; }
        }
        speak(606, 54, 5, false); // Uriel, en fuyant
    }

    void turnTo(Vec3 p, float max) { b.setYRot(b.getYRot() + Mth.clamp(Mth.wrapDegrees(toward(b.position(), p) - b.getYRot()), -max, max)); }

    /** 706 a 900 : il gonfle, encore, encore, se recroqueville, et n'est plus qu'une boule de lumiere blanche. */
    void light() {
        if (t < 706) return;
        if (t < 740) turnTo(b.position().add(0, 0, 30), 9); // face a la camera
        if (t < 728) { Vec3 v = pit.subtract(b.position()).multiply(1, 0, 1); Vec3 p = b.position().add(v.scale(0.18)); b.setPos(p.x, home.y, p.z); }
        if (t == 728) { b.setPos(pit.x, home.y, pit.z); snd("entity.ravager.hurt", 8, 0.3); }
        if (t > 728 && t <= 802) {
            double k = (t - 728) / 74.0;
            size(b, 2.1 + 0.6 * k + 0.12 * Math.sin(t * 0.7) * k);
            if (t % 9 == 0) { int i = rnd.nextInt(6); Vec3 h = b.position().add(0, 7 * b.getScale() / 1.6, 0); fx(UraniumBosses.SPHERE, h.add(rnd.nextGaussian() * 3, rnd.nextGaussian() * 4, rnd.nextGaussian() * 3), 0.5, 5 + 5 * k, 0, 10, MASKS[i].color); UraniumBosses.bolt(l, h, floor(pit.add(UraniumBosses.dir(rnd.nextInt(360)).scale(18))), 8, MASKS[i].color); snd("entity.warden.heartbeat", 8, 0.4 + 0.7 * k); snd("entity.puffer_fish.blow_up", 7, 0.3 + 0.2 * k); shake(0.6 + 1.2 * k, 9); }
            if (t % 14 == 0) fx(UraniumBosses.RAYS, b.position().add(0, 7 * b.getScale() / 1.6, 0), 8 + 12 * k, 0, 0, 14, WHITE);
        }
        Vec3 c = pit.add(0, 8, 0);
        if (t == 803) { snd("entity.breeze.inhale", 8, 0.3); fx(UraniumBosses.IMPLODE, c, 36, 0, 0, 40, WHITE); }
        if (t == 827) { b.setInvisible(true); snd("block.beacon.activate", 8, 0.5); fx(UraniumBosses.FLASH, pit, 0.5, 0, 0, 12, 0xFFFFFF); }
        if (t < 818) return;
        double k = Mth.clamp((t - 818) / 40.0, 0, 1), beat = 0.35 * Math.sin(t * 0.5), r = t < 884 ? 1 + 4.6 * k * k * (3 - 2 * k) + beat : Math.max(0.7, 5.6 - (t - 884) * 0.5);
        for (int i = 0; i < 3; i++) fx(UraniumBosses.SPHERE, c, r * (1 - i * 0.24), r * (1 - i * 0.24), 0, 3, 0xFFFFFF);
        if (t % 6 == 0) fx(UraniumBosses.RAYS, c, 6 + r * 2.4, 0, 0, 12, 0xFFFFFF);
        if (t % 4 == 0) { UraniumBosses.parts(l, ParticleTypes.END_ROD, c, 10, r * 0.7, 0.12); int i = (t / 4) % 6; double a = t * 0.13; fx(UraniumBosses.SPHERE, c.add(Math.cos(a) * (r + 3), Math.sin(a * 0.7) * 2, Math.sin(a) * (r + 3)), 0.7, 0.5, 0, 6, MASKS[i].color); }
        if (t < 884 && t % 14 == 0) { snd("entity.warden.heartbeat", 8, 0.6 + k * 0.5); snd("block.amethyst_block.resonate", 6, 0.5 + k * 0.6); fx(UraniumBosses.RING, pit, r, 26, 0.6, 18, 0xFFFFFF); shake(0.5, 8); }
        if (t == 884) { snd("block.beacon.deactivate", 8, 1.4); fx(UraniumBosses.IMPLODE, c, 30, 0, 0, 14, 0xFFFFFF); }
    }

    // ================================================================== 27 : ce qu'il est devenu (se deploie a 46)
    void birth() {
        still();
        if (t == 1) { // la lumiere eclate
            Vec3 c = pos().add(0, 8, 0);
            for (int i = 0; i < 6; i++) fx(UraniumBosses.SPHERE, c, 1, 14 + i * 7, 0, 18 + i * 4, i == 0 ? 0xFFFFFF : MASKS[i].color);
            fx(UraniumBosses.RING, floor(pos()), 1, 60, 5, 34, 0xFFFFFF);
            fx(UraniumBosses.PILLAR, floor(pos()), 3, 140, 0, 18, 0xFFFFFF);
            for (String s : new String[]{"entity.generic.explode", "entity.warden.sonic_boom", "entity.lightning_bolt.thunder"}) snd(s, 8, 0.4);
            shake(3, 44);
        }
        if (t < 44 && t % 7 == 0) { snd("block.bone_block.break", 7, 0.3); snd("entity.ravager.hurt", 5, 0.4); shake(0.9, 8); }
        if (t == 46) {
            fx(UraniumBosses.TITLE, pos(), 65, 0, 0, 120, 0xFFE9B8);
            burst(0xFFE2A0, 2);
            for (int i = 0; i < 6; i++) { Vec3 p = UraniumGenesis.pillar(i, home); fx(UraniumBosses.PILLAR, p, 2, 70, 0, 50, MASKS[i].color); UraniumBosses.bolt(l, heart(), p.add(0, 11, 0), 20, MASKS[i].color); }
            for (String s : new String[]{"entity.ender_dragon.growl", "entity.wither.spawn", "entity.ravager.roar"}) snd(s, 8, 0.4);
            players = Math.max(1, foes(60).size());
            genesisCd = 500;
            echoCd = 260;
        }
        if (t >= 6 && t <= 46) b.setHealth(Math.max(1, b.getMaxHealth() * (t - 6) / 40f));
        speak(58, 57, 6, true);
    }

    /** Passage de la phase 19 a la phase 20 (eclate a 44). */
    void swell() {
        still();
        int next = 20, c = hue(next);
        if (t == 1) { poise = 0; chain = 0; waves.clear(); orbs.clear(); beams.clear(); safe.clear(); embers.clear(); again = 0; snd("entity.ravager.hurt", 7, 0.4); snd("entity.wither.hurt", 6, 0.4); }
        if (t < 30) face(4);
        speak(4, 38 + next, 6, true); // 20 -> 58
        if (t == 8) { fx(UraniumBosses.IMPLODE, heart(), 34, 0, 0, 36, c); snd("entity.breeze.inhale", 6, 0.3); }
        if (t < 44 && t % 5 == 0) { int i = rnd.nextInt(6); UraniumBosses.bolt(l, UraniumGenesis.pillar(i, home).add(0, 11, 0), heart(), 8, MASKS[i].color); shake(0.3 + t / 60.0, 7); }
        if (t == 44) {
            UraniumBosses.data(b, 1, next);
            fx(UraniumBosses.TITLE, pos(), 49 + next, 0, 0, 90, c); // 20 -> 69
            burst(c, 1.7);
            genesisCd = Math.min(genesisCd, 160);
            echoCd = Math.min(echoCd, 80);
        }
        if (t > 50 && t < 92 && t % 14 == 0) signature(rnd.nextInt(6), floor(pos()));
    }

    /** Les grandes attaques d'abord quand elles sont pretes, puis selon la distance ; il enchaine de plus en plus. */
    void chooseTitan(double d) {
        if (half(phase())) { chooseHalf(d); return; }
        int p = step();
        if (p >= 3 && genesisCd <= 0) { genesisCd = p == 4 ? 620 : 800; start(rnd.nextBoolean() || last == NOVA ? DEVOUR : NOVA); return; }
        if (p >= 2 && echoCd <= 0) { echoCd = p == 4 ? 420 : 560; start(p >= 3 && rnd.nextBoolean() ? CHOIR : DIAL); return; }
        again = 0;
        if (punish(d)) return;
        if (d < 15) start(pick(SWEEP, 6, QUAKE, 5, POUNCE, 2, SPIT, 2, GUST, p >= 2 ? 3 : 0, BREATH, p >= 2 ? 2 : 0));
        else start(pick(STAMPEDE, 6, POUNCE, 4, SPIT, 2, QUAKE, 1, GUST, p >= 2 ? 2 : 0, BREATH, p >= 2 ? 4 : 0));
        if (atk == STAMPEDE) again = p >= 3 ? 2 : p == 2 ? 1 : 0;
        if (atk == POUNCE) again = p == 4 ? 1 : 0;
        if (rnd.nextInt(100) < 28 + p * 17) chain = pick(SWEEP, 3, QUAKE, 3, STAMPEDE, 3, POUNCE, 2);
    }

    // ------------------------------------------------------------------ 39 a 43 : ce qui est eternel peut se diviser, et se rejoint toujours
    UraniumYlem other() { return lord != null ? lord : twin; }
    /** Une attaque qui remplit l'arene : pendant ce temps, l'autre moitie se contente d'approcher. */
    boolean grand() { return atk == DIAL || atk == NOVA || atk == DEVOUR || atk == BREATH; }

    /** Orage frappe de pres et charge ; Aurore vole, souffle et tient les joueurs a distance. */
    void chooseHalf(double d) {
        UraniumYlem o = other();
        if (o != null && o.grand()) { cooldown = 6; return; }
        again = 0;
        if (lord == null) {
            if (echoCd <= 0) { echoCd = 640; start(DIAL); return; }
            start(d < 15 ? pick(SWEEP, 6, QUAKE, 5, STAMPEDE, 2) : pick(STAMPEDE, 6, QUAKE, 3, SWEEP, 1));
            if (atk == STAMPEDE) again = 1;
        } else {
            if (genesisCd <= 0) { genesisCd = 760; hops++; start(hops % 2 == 1 ? NOVA : DEVOUR); return; }
            start(d < 15 ? pick(GUST, 5, SPIT, 3, POUNCE, 3, BREATH, 2) : pick(POUNCE, 5, BREATH, 4, GUST, 3, SPIT, 2));
        }
    }

    /** Les deux geants ne se marchent pas dessus. */
    void spaced() {
        UraniumYlem o = other();
        if (o == null || atk >= SPLIT || atk == POUNCE) return;
        Vec3 d = pos().subtract(o.pos()).multiply(1, 0, 1);
        if (d.length() > 13) return;
        d = d.lengthSqr() < 0.01 ? UraniumBosses.dir(yaw() + 90) : d.normalize();
        b.setPos(b.getX() + d.x * 0.18, b.getY(), b.getZ() + d.z * 0.18);
        fence(b);
    }

    void quiet() { poise = 0; chain = 0; again = 0; spot = null; waves.clear(); orbs.clear(); beams.clear(); safe.clear(); embers.clear(); arcs.clear(); unseal(); }

    /** 39 : au centre, il se tient le coeur, et se dechire en deux (60). */
    void split() {
        still();
        if (t == 1) { quiet(); snd("entity.wither.hurt", 7, 0.4); snd("block.beacon.deactivate", 6, 0.4); }
        if (t < 44) { Vec3 d = home.subtract(pos()).multiply(1, 0, 1); glide(d.x * 0.14, d.z * 0.14); }
        if (t < 30) face(5);
        speak(6, 73, 6, true);
        if (t == 12) { fx(UraniumBosses.IMPLODE, heart(), 34, 0, 0, 46, WHITE); snd("entity.breeze.inhale", 7, 0.3); }
        if (t > 14 && t < 60 && t % 7 == 0) { // trois astres tirent d'un cote, trois de l'autre
            for (int i = 0; i < 6; i++) if (rnd.nextInt(3) == 0) UraniumBosses.bolt(l, heart(), UraniumGenesis.pillar(i, home).add(0, 11, 0), 8, MASKS[i].color);
            snd("entity.warden.heartbeat", 8, 0.4 + t / 90.0);
            snd("block.amethyst_block.break", 6, 0.5);
            shake(0.4 + t / 50.0, 8);
        }
        if (t < 60) return;
        fx(UraniumBosses.FLASH, pos(), 0.6, 0, 0, 14, WHITE);
        fx(UraniumBosses.PILLAR, floor(pos()), 1.2, 120, 0, 26, WHITE);
        for (String s : new String[]{"item.shield.break", "entity.lightning_bolt.thunder", "entity.warden.sonic_boom", "block.glass.break"}) snd(s, 8, 0.5);
        shake(2.6, 30);
        Vec3 left = floor(UraniumBosses.local(pos(), yaw(), 0, -GAP, 0)), right = floor(UraniumBosses.local(pos(), yaw(), 0, GAP, 0));
        UraniumBosses.data(b, 1, 21);
        if (create("ylem", right, right.add(UraniumBosses.dir(yaw()))) instanceof Mob m && UraniumBosses.fight(m) instanceof UraniumYlem y) {
            twin = y;
            y.lord = this;
            y.l = l;
            y.home = home;
            y.started = true;
            y.seenAt = l.getGameTime();
            y.players = players;
            y.genesisCd = 460;
            UraniumBosses.data(m, 1, 23);
            size(m, WIDE);
            m.setHealth(1);
            m.setPersistenceRequired();
            l.addFreshEntity(m);
            y.set(APART);
        }
        b.setPos(left.x, home.y, left.z);
        b.setHealth(1);
        echoCd = 300;
        set(APART);
    }

    /** 40 : chaque moitie se redresse, sa barre se remplit (rugit a 14). */
    void apart() {
        still();
        if (t >= 6 && t <= 46) b.setHealth(Math.max(1, b.getMaxHealth() * (t - 6) / 40f));
        if (lord == null) speak(66, 59, 6, true);
        if (t != 14) return;
        Vec3 g = floor(pos());
        fx(UraniumBosses.SPHERE, heart(), 1, 18, 0, 16, color());
        fx(UraniumBosses.RING, g, 2, 30, 2.4, 20, color());
        fx(UraniumBosses.PILLAR, g, 2.2, 80, 0, 30, color());
        for (int i = lord == null ? 0 : 3, n = 0; n < 3; i++, n++) { Vec3 p = UraniumGenesis.pillar(i, home); fx(UraniumBosses.PILLAR, p, 2, 60, 0, 44, MASKS[i].color); UraniumBosses.bolt(l, heart(), p.add(0, 11, 0), 18, MASKS[i].color); } // ses trois enfants
        UraniumBosses.rocks(l, g, 7, 18, 24, rnd);
        snd(lord == null ? "entity.lightning_bolt.thunder" : "entity.ender_dragon.growl", 7, 0.5);
        if (lord != null) return;
        fx(UraniumBosses.TITLE, home, 70, 0, 0, 110, 0xFFF3D8);
        shake(2, 30);
    }

    /** Une moitie est a terre : l'autre vient la reprendre. */
    void reunite(UraniumYlem down) {
        if (atk >= SPLIT) return;
        quiet();
        if (twin == null) { set(REUNION); return; }
        twin.quiet();
        set(down == this ? FALLEN : FUSE);
        twin.set(down == twin ? FALLEN : FUSE);
    }

    /** 41 et 42, en meme temps : celle qui tombe se defait en lumiere, l'autre ouvre les bras. A 80 il n'y a plus qu'un corps, la ou se tenait celle qui restait. */
    void union() {
        still();
        UraniumYlem o = other();
        if (o == null) { set(REUNION); return; }
        boolean down = atk == FALLEN;
        turnTo(o.pos(), 7);
        if (lord == null) speak(12, 74, 6, true);
        if (down) {
            if (t == 1) { b.setHealth(1); snd("entity.wither.death", 7, 0.5); fx(UraniumBosses.FLASH, pos(), 0.35, 0, 0, 10, color()); }
            if (t == 20) crash(floor(pos()), 1.8);
            if (t > 26 && t < 80 && t % 2 == 0) { Vec3 a = heart(), v = o.heart().subtract(a); fx(UraniumBosses.BEAM, a, v.x, v.y, v.z, (30 + t / 2) << 8 | 4, t % 4 == 0 ? color() : WHITE); UraniumBosses.parts(l, ParticleTypes.END_ROD, a, 8, 1.6, 0.1); }
            if (t > 26 && t < 80 && t % 12 == 0) { snd("entity.warden.heartbeat", 8, 0.4 + t / 120.0); snd("block.amethyst_block.resonate", 6, 0.5 + t / 160.0); shake(0.5 + t / 60.0, 9); }
        } else if (t > 26 && t < 74) { Vec3 d = o.pos().subtract(pos()).multiply(1, 0, 1); if (d.length() > 10) { d = d.normalize().scale(Math.min(0.9, (d.length() - 10) * 0.12)); glide(d.x, d.z); } }
        if (lord != null || t < 80) return;
        Vec3 p = (down ? o : this).pos();
        float w = (down ? o : this).yaw();
        twin.b.discard();
        twin = null;
        b.setPos(p.x, home.y, p.z);
        b.setYRot(w);
        b.setHealth(1);
        UraniumBosses.data(b, 1, 22);
        set(REUNION);
    }

    /** 43 : une boule de lumiere, et il en sort entier (28), pour la derniere fois. */
    void reunion() {
        still();
        if (t == 1) { if (phase() != 22) UraniumBosses.data(b, 1, 22); fx(UraniumBosses.IMPLODE, pos().add(0, 8, 0), 40, 0, 0, 28, WHITE); snd("entity.breeze.inhale", 8, 0.3); }
        if (t < 28) {
            Vec3 c = pos().add(0, 8, 0);
            double r = 1.2 + 3.6 * t / 28.0;
            for (int i = 0; i < 3; i++) fx(UraniumBosses.SPHERE, c, r * (1 - i * 0.24), r * (1 - i * 0.24), 0, 3, 0xFFFFFF);
            for (int i = 0; i < 6; i++) if ((t + i) % 6 == 0) { double a = t * 0.3 + i * 1.047; fx(UraniumBosses.SPHERE, c.add(Math.cos(a) * (r + 4), Math.sin(a * 2) * 2, Math.sin(a) * (r + 4)), 0.9, 0.6, 0, 6, MASKS[i].color); } // les six tournent autour, en infini
        }
        if (t >= 4 && t <= 40) b.setHealth(Math.max(1, b.getMaxHealth() * NEXT_TITAN[3] * (t - 4) / 36f));
        if (t == 28) {
            fx(UraniumBosses.TITLE, pos(), 71, 0, 0, 110, hue(22));
            burst(hue(22), 2.2);
            for (int i = 0; i < 6; i++) { Vec3 p = UraniumGenesis.pillar(i, home); fx(UraniumBosses.PILLAR, p, 2, 70, 0, 50, MASKS[i].color); UraniumBosses.bolt(l, heart(), p.add(0, 11, 0), 20, MASKS[i].color); }
            players = Math.max(1, foes(60).size());
            genesisCd = 160;
            echoCd = 80;
        }
        speak(44, 60, 6, true);
    }

    // ------------------------------------------------------------------ 28 : la faux rase tout, de 6 a 21 blocs. Sous lui, elle passe au-dessus.
    void sweep() {
        still();
        if (t < 16) face(9);
        if (t == 4) { fx(UraniumBosses.TITLE, pos(), 72, 0, 0, 50, color()); fx(UraniumBosses.SECTOR, floor(pos()).add(0, 0.03, 0), yaw(), 115, 21, 22, 6 << 24 | color()); snd("block.respawn_anchor.charge", 5, 0.5); }
        if (t == 38) fx(UraniumBosses.SECTOR, floor(pos()).add(0, 0.03, 0), yaw(), 115, 21, 18, 6 << 24 | color());
        if (t == 24 || t == 54) { swing(0.5); snd("entity.warden.sonic_boom", 4, 0.6); shake(1.1, 14); }
        boolean one = t >= 24 && t <= 34, two = t >= 54 && t <= 64;
        if (one || two) {
            double k = (t - (one ? 24 : 54)) / 10.0, a = (one ? 1 : -1) * (115 - 230 * k), w = 27;
            window(one ? 1 : 2);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(pos(), pos()).inflate(23, 8, 23))) {
                if (!UraniumBosses.valid(e) || hit.contains(e)) continue;
                Vec3 v = e.position().subtract(pos()).multiply(1, 0, 1);
                double r = v.length(), off = Mth.wrapDegrees(Math.toDegrees(Math.atan2(-v.x, v.z)) - yaw() - a);
                if (r < 6 || r > 21.5 || Math.abs(off) > w) continue;
                hit.add(e);
                Vec3 q = v.normalize();
                UraniumBosses.hurt(l, b, e, DMG_REAPER, new Vec3(q.x * 1.2, 0.5, q.z * 1.2), 0);
            }
            Vec3 q = floor(pos().add(UraniumBosses.dir((float) (yaw() + a)).scale(14)));
            UraniumBosses.rocks(l, q, 1.6, 4, 10, rnd);
            if (step() >= 2 && t % 3 == 0) UraniumBosses.fissure(l, b, floor(pos()), (float) (yaw() + a), 20, DMG_STAR * 0.8f, color());
        }
    }

    // ------------------------------------------------------------------ 29 : le marteau de Donar (34), puis il se cabre et retombe de tout son poids (62)
    void quake() {
        still();
        if (t < 26 || t > 42 && t < 54) face(7);
        if (t == 10) { spot = floor(pos().add(UraniumBosses.dir(yaw()).scale(11))); fx(UraniumBosses.CIRCLE, spot, 7, 0, 0, 24, MASKS[1].color); snd("entity.lightning_bolt.thunder", 3, 1.6); }
        if (t < 26 && spot != null && t > 10) spot = floor(pos().add(UraniumBosses.dir(yaw()).scale(11)));
        if (t == 34 && spot != null) {
            impact(spot, 7, DMG_HAMMER, 36);
            for (int i = 0; i < 6; i++) { Vec3 g = floor(spot.add(UraniumBosses.dir(i * 60).scale(6))); UraniumBosses.bolt(l, g.add(0, 40, 0), g, 12, MASKS[1].color); }
            for (ServerPlayer p : foes(60)) toll(ahead(p, 12));
            spot = null;
        }
        if (t == 46) { fx(UraniumBosses.CIRCLE, floor(pos()), 12, 0, 0, 16, color()); snd("entity.ravager.roar", 5, 0.5); }
        if (t == 62) {
            Vec3 c = floor(pos());
            impact(c, 12, DMG_HAMMER, 0);
            for (int i = 0; i < 2 + step() / 2; i++) UraniumBosses.later(1 + i * 9, () -> { if (b.isAlive() && atk != DEATH && atk != SHIFT) shock(c, 6, 38, 0.8, DMG_RING, color()); });
            for (int k = 0; k < 3; k++) { int n = 12 + k * 4; for (int i = 0; i < n; i++) grave(c.add(UraniumBosses.dir(i * 360f / n + k * 11).scale(15 + k * 5)), 1.8, 8 + k * 8); }
            shake(2.4, 26);
        }
    }

    // ------------------------------------------------------------------ 30 : le souffle : sa tete traverse l'arene de sa droite a sa gauche (38 a 128) et creuse le sol a partir de 10 blocs
    void breath() {
        still();
        if (t < 24) face(6);
        if (t == 6) { fx(UraniumBosses.TITLE, pos(), 73, 0, 0, 60, color()); fx(UraniumBosses.IMPLODE, heart().add(0, 5, 0), 20, 0, 0, 30, color()); snd("entity.breeze.inhale", 6, 0.3); snd("entity.warden.sonic_charge", 6, 0.5); }
        if (t == 24) fx(UraniumBosses.LINE, floor(pos()), yaw() + 85, 40, 2, 14, color());
        if (t < 38 || t > 128) return;
        double k = (t - 38) / 90.0 * 2 - 1;
        float w = (float) (yaw() - 85 * k);
        Vec3 d = UraniumBosses.dir(w), g = floor(pos()), m = g.add(d.x * 2.6, 16.4, d.z * 2.6), a = g.add(d.scale(10)).add(0, 0.7, 0), z = g.add(d.scale(44)).add(0, 0.7, 0);
        if (t % 2 == 0) { fx(UraniumBosses.BEAM, m, a.x - m.x, a.y - m.y, a.z - m.z, 70 << 8 | 3, color()); fx(UraniumBosses.BEAM, a, z.x - a.x, 0, z.z - a.z, 110 << 8 | 3, color()); }
        if (t % 6 == 0) { snd("entity.warden.sonic_boom", 4, 0.5); shake(0.7, 8); UraniumBosses.rocks(l, floor(g.add(d.scale(14 + rnd.nextInt(18)))), 2, 5, 14, rnd); }
        if (t % 10 == 0) ember(g.add(d.scale(13 + rnd.nextInt(18))), 2.6, 90);
        for (ServerPlayer p : foes(60)) {
            Vec3 v = p.position().subtract(g);
            double f = v.x * d.x + v.z * d.z, s = Math.abs(v.x * d.z - v.z * d.x);
            if (f > 10 && f < 45 && s < 2.1 && cool(p, 8)) UraniumBosses.hurt(l, b, p, DMG_BREATH, new Vec3(d.x * 0.5, 0.25, d.z * 0.5), 0);
        }
        if (step() == 4 && t % 30 == 0) shock(g, 5, 36, 0.8, DMG_RING, color());
    }

    // ------------------------------------------------------------------ 31 : il charge a travers l'arene (24 a 50), une a trois fois
    void stampede() {
        if (t < 17) { still(); face(18); }
        if (t == 4) snd("entity.ravager.roar", 6, 0.5);
        if (t == 17) { aimYaw = yaw(); fx(UraniumBosses.LINE, floor(pos()), aimYaw, 46, 5, 12, color()); snd("block.respawn_anchor.charge", 5, 1.2); }
        if (t < 24) { still(); return; }
        if (t > 50) { still(); if (t == 52) { impact(floor(pos().add(UraniumBosses.dir(yaw()).scale(5))), 7, DMG_SLAM, 30); if (step() >= 3) for (int i = -2; i <= 2; i++) UraniumBosses.fissure(l, b, floor(pos()), yaw() + i * 24, 22, DMG_STAR * 0.8f, color()); } if (t == 60 && again > 0) { again--; end(3); chain = STAMPEDE; } return; }
        b.setYRot(aimYaw);
        Vec3 d = UraniumBosses.dir(aimYaw), c = floor(pos());
        glide(d.x * 1.7, d.z * 1.7);
        window(1);
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(11, 5, 11))) {
            if (!UraniumBosses.valid(e) || hit.contains(e) || !UraniumFury.inLane(e, c.subtract(d.scale(5)), aimYaw, 14, 4.6)) continue;
            hit.add(e);
            Vec3 v = e.position().subtract(c);
            double side = v.x * d.z - v.z * d.x >= 0 ? 1 : -1;
            UraniumBosses.hurt(l, b, e, DMG_CHARGE, new Vec3(d.x * 0.9 + d.z * side, 0.8, d.z * 0.9 - d.x * side), 0);
        }
        if (t % 4 == 0) { snd("item.mace.smash_ground_heavy", 4, 0.5); shake(1, 7); UraniumBosses.rocks(l, c, 5, 10, 14, rnd); }
        if (t % 8 == 0) ember(c, 3, 100);
    }

    // ------------------------------------------------------------------ 32 : le choeur : chacun de ses enfants hurle a son tour (20 + 26 i) et son pouvoir sort
    void choir() {
        still();
        face(2);
        if (t == 4) { fx(UraniumBosses.TITLE, pos(), 68, 0, 0, 60, color()); snd("entity.warden.sonic_charge", 6, 0.4); }
        for (int i = 0; i < 6; i++) if (t == 20 + i * 26) {
            Vec3 h = UraniumForge.TITAN.socket(CHOIR, t, "h" + i, 0, 0, 0, pos(), yaw());
            fx(UraniumBosses.RAYS, h, 7, 0, 0, 22, MASKS[i].color);
            fx(UraniumBosses.SPHERE, h, 0.5, 9, 0, 14, MASKS[i].color);
            for (int j = 0; j < 4; j++) UraniumBosses.bolt(l, h, floor(home.add(UraniumBosses.dir(rnd.nextInt(360)).scale(8 + rnd.nextInt(22)))), 9, MASKS[i].color);
            snd(switch (i) { case 0 -> "entity.blaze.shoot"; case 1 -> "entity.lightning_bolt.thunder"; case 2 -> "block.bell.use"; case 3 -> "entity.vex.charge"; case 4 -> "entity.warden.roar"; default -> "block.bell.resonate"; }, 7, 0.6);
            snd("entity.ghast.scream", 4, 0.4 + i * 0.06);
            shake(1, 14);
            signature(i, floor(pos()));
        }
        if (t == 176) shock(floor(pos()), 5, 38, 0.7, DMG_RING, color());
    }

    // ------------------------------------------------------------------ 33 : sa gueule s'ouvre, tout y tombe ; elle se referme a 100. Pris dedans, on le nourrit.
    void devour() {
        still();
        if (t < 14) face(10);
        if (t == 18) seals(15, 3);
        double r = 10 + 2.2 * seals.size();
        if (t > 20 && t < 98 && seals.isEmpty()) { cut(); return; }
        if (t >= 18 && t < 98 && (t - 18) % 10 == 0) fx(UraniumBosses.CIRCLE, floor(pos()), r, 0, 0, 13, color());
        if (t == 6) { fx(UraniumBosses.TITLE, pos(), 66, 0, 0, 70, color()); snd("entity.ravager.roar", 7, 0.3); }
        if (t == 18) { fx(UraniumBosses.IMPLODE, heart(), 36, 0, 0, 80, color()); snd("entity.breeze.inhale", 7, 0.3); }
        if (t >= 20 && t < 98) {
            if (t % 9 == 0) { snd("entity.warden.heartbeat", 6, 0.4 + t / 120.0); shake(0.3 + t / 140.0, 8); }
            if (t % 16 == 0) for (ServerPlayer p : foes(60)) star(ahead(p, 12), 2.4, 20, DMG_STAR * 0.8f, MASKS[rnd.nextInt(6)].color);
            for (ServerPlayer p : foes(60)) {
                Vec3 d = pos().subtract(p.position()).multiply(1, 0, 1);
                if (d.length() < 3) continue;
                p.setDeltaMovement(p.getDeltaMovement().add(d.normalize().scale((0.4 + 0.22 * seals.size()) * (0.038 + 0.0005 * t) * (p.onGround() ? 1 : 0.4))));
                p.hurtMarked = true;
            }
        }
        if (t != 100) return;
        Vec3 g = floor(pos());
        unseal();
        for (String s : new String[]{"entity.generic.eat", "entity.ravager.attack", "entity.evoker_fangs.attack"}) snd(s, 8, 0.3);
        fx(UraniumBosses.SPHERE, heart(), 8, 0.5, 0, 9, color());
        fx(UraniumBosses.RING, g, r, 2, 3, 10, color());
        shake(2.4, 22);
        int fed = 0;
        for (ServerPlayer p : foes(60)) if (p.position().subtract(g).horizontalDistance() < r) { Vec3 k = p.position().subtract(g).multiply(1, 0, 1).normalize(); if (UraniumBosses.hurt(l, b, p, DMG_MAW, new Vec3(k.x * 1.8, 0.9, k.z * 1.8), 0)) fed++; }
        if (fed > 0) { b.setHealth(Math.max(b.getHealth(), Math.min(b.getHealth() + 14 * fed, (half(phase()) ? 1 : NEXT_TITAN[step() - 1]) * b.getMaxHealth()))); fx(UraniumBosses.RAYS, heart(), 12, 0, 0, 26, 0x7CFF8A); } // jamais plus que le debut de la phase
    }

    // ------------------------------------------------------------------ 34 : il bondit hors de vue (24) et retombe sur sa proie (70)
    void pounce() {
        still();
        if (t < 16) face(12);
        if (t == 23) { crash(floor(pos()), 1.6); UraniumBosses.rocks(l, floor(pos()), 7, 20, 20, rnd); snd("entity.ender_dragon.flap", 7, 0.4); }
        if (t == 40) snd("entity.ender_dragon.growl", 5, 0.5);
        if (t == 44) { Vec3 q = target == null ? home : ahead(target, 15); b.setPos(q.x, home.y, q.z); fence(b); spot = floor(pos()); fx(UraniumBosses.CIRCLE, spot, 10, 0, 0, 26, color()); fx(UraniumBosses.IMPLODE, spot.add(0, 1, 0), 14, 0, 0, 24, color()); }
        if (t > 44 && t < 70 && t % 6 == 0) snd("entity.warden.heartbeat", 6, 0.4 + (t - 44) / 40.0);
        if (t != 70 || spot == null) { if (t == 92 && again > 0) { again--; end(3); chain = POUNCE; } return; }
        impact(spot, 10, DMG_FALL, 38);
        Vec3 c = spot;
        UraniumBosses.later(10, () -> { if (b.isAlive() && atk == POUNCE) shock(c, 6, 38, 0.62, DMG_RING, color()); });
        for (int i = 0; i < 8; i++) UraniumBosses.fissure(l, b, c, i * 45, 24, DMG_STAR * 0.8f, color());
        shake(2.8, 30);
        spot = null;
    }

    // ------------------------------------------------------------------ 35 : les ailes d'Uriel : quatre battements (24, 44, 64, 84) ; le vent pousse, les plumes suivent
    void gust() {
        still();
        face(4);
        for (int i = 0; i < 4; i++) {
            if (t == 12 + i * 20) for (int j = -2; j <= 2; j++) fx(UraniumBosses.LINE, floor(pos()), yaw() + j * 26 + (i % 2) * 13, 36, 0.9, 12, MASKS[5].color);
            if (t != 24 + i * 20) continue;
            snd("entity.ender_dragon.flap", 8, 0.5);
            snd("entity.breeze.wind_burst", 6, 0.5);
            shake(0.9, 12);
            if (i % 2 == 1) arc(floor(pos()), 5, 38, 0.95, DMG_RING); else shock(floor(pos()), 5, 38, 0.95, DMG_RING * 0.8f, MASKS[5].color);
            for (ServerPlayer p : foes(60)) { Vec3 v = p.position().subtract(pos()).multiply(1, 0, 1).normalize(); p.setDeltaMovement(p.getDeltaMovement().add(v.x * 0.85, 0.12, v.z * 0.85)); p.hurtMarked = true; }
            for (int j = -2; j <= 2; j++) {
                float w = yaw() + j * 26 + (i % 2) * 13;
                Vec3 d = UraniumBosses.dir(w), o = floor(pos()).add(d.scale(6)).add(0, 1.1, 0);
                for (int q = 0; q < 3; q++) fx(UraniumBosses.QUILL, o.add(0, q * 0.7, 0), d.x * 1.9, 0, d.z * 1.9, 16, 0xFFE9B0);
                window(10 + i);
                for (ServerPlayer p : foes(60)) if (!hit.contains(p) && UraniumFury.inLane(p, floor(pos()), w, 37, 1.0)) { hit.add(p); UraniumBosses.hurt(l, b, p, DMG_FEATHER, new Vec3(d.x * 0.6, 0.3, d.z * 0.6), 0); }
            }
        }
    }

    // ------------------------------------------------------------------ 36 : le cadran d'Orlogar : douze heures, trois fois ; seules trois ne brillent pas (coups a 50, 80, 110)
    int hours; // douze bits : les heures sures
    void dial() {
        still();
        if (t == 4) { fx(UraniumBosses.TITLE, pos(), 67, 0, 0, 60, MASKS[2].color); snd("block.bell.use", 7, 0.5); }
        if (t < 18) { Vec3 d = home.subtract(pos()).multiply(1, 0, 1); glide(d.x * 0.14, d.z * 0.14); }
        for (int k = 0; k < 3; k++) {
            int blow = 50 + k * 30;
            if (t == blow - 27) {
                hours = 0;
                int first = rnd.nextInt(12);
                for (int i = 0; i < 3; i++) hours |= 1 << (first + i * 4 + rnd.nextInt(2)) % 12;
                for (int i = 0; i < 12; i++) if ((hours >> i & 1) == 0) fx(UraniumBosses.SECTOR, floor(home).add(0, 0.03, 0), i * 30 + 15, 15, 36, 27, 4 << 24 | MASKS[2].color);
            }
            if (t > blow - 27 && t < blow && t % 5 == 0) snd("block.note_block.hat", 6, 0.6 + (t - blow + 27) / 40.0);
            if (t != blow) continue;
            snd("block.bell.use", 8, 0.4);
            snd("entity.generic.explode", 5, 0.7);
            shake(1.4, 16);
            for (int i = 0; i < 12; i++) if ((hours >> i & 1) == 0) for (int j = 0; j < 3; j++) fx(UraniumBosses.PILLAR, floor(home.add(UraniumBosses.dir(i * 30 + 15).scale(10 + j * 9))), 2.2, 16, 0, 12, MASKS[2].color);
            for (ServerPlayer p : foes(60)) {
                Vec3 v = p.position().subtract(home);
                int i = Mth.floor(((Math.toDegrees(Math.atan2(-v.x, v.z)) % 360 + 360) % 360) / 30) % 12;
                if ((hours >> i & 1) == 0 && v.horizontalDistance() > 1.5) UraniumBosses.hurt(l, b, p, DMG_HOUR, new Vec3(0, 0.7, 0), 0);
            }
        }
    }

    // ------------------------------------------------------------------ 37 : le noyau de Rufus passe prompt critique (130) : seule la lumiere bleue protege
    void nova() {
        still();
        if (t < 24) { Vec3 d = home.subtract(pos()).multiply(1, 0, 1); glide(d.x * 0.16, d.z * 0.16); }
        if (t == 8) { fx(UraniumBosses.TITLE, pos(), 64, 0, 0, 90, SAFE); snd("block.respawn_anchor.charge", 6, 0.3); }
        if (t == 24) { fx(UraniumBosses.CIRCLE, floor(home), UraniumGenesis.RADIUS, 0, 0, 106, color()); fx(UraniumBosses.IMPLODE, heart(), 36, 0, 0, 102, WHITE); refuge(step() == 4 ? 52 : 106); }
        if (t == 76 && step() == 4) { snd("block.beacon.deactivate", 5, 0.8); refuge(54); }
        if (t > 30 && t < 118 && t % 12 == 0) for (ServerPlayer p : foes(50)) star(ahead(p, 12), 2.2, 18, DMG_STAR * 0.8f, MASKS[4].color);
        if (t > 30 && t < 128 && t % Math.max(4, 14 - t / 12) == 0) { snd("entity.warden.heartbeat", 7, 0.4 + t / 130.0); shake(0.3 + t / 150.0, 7); }
        if (t == 130) bang(DMG_GENESIS * 1.1f);
    }

    // ------------------------------------------------------------------ 38 : il recrache ce qui reste d'eux : des ombres, une attaque chacune (30, 44, 58)
    void spit() {
        still();
        if (t < 24) face(8);
        if (t == 6) snd("entity.ravager.hurt", 6, 0.3);
        if (t != 30 && t != 44 && t != 58) return;
        for (int i = 0; i < (step() >= 3 ? 2 : 1); i++) {
            Vec3 at = floor(home.add(UraniumBosses.dir(rnd.nextInt(360)).scale(Math.min(20, limit - 5))));
            Vec3 v = at.add(0, 2, 0).subtract(heart());
            fx(UraniumBosses.BEAM, heart(), v.x, v.y, v.z, 60 << 8 | 8, SOUL);
            shade(at, rnd.nextInt(ECHO.length));
        }
        snd("entity.llama.spit", 8, 0.3);
        snd("entity.warden.sonic_boom", 4, 0.8);
        shake(0.9, 10);
        for (ServerPlayer p : foes(60)) { star(p.position(), 2.8, 18, DMG_STAR, color()); ember(p.position(), 2.2, 90); }
    }

    // ================================================================== sa malice (2026-12-29) : il lit les joueurs, et ses attaques ont des regles
    // Rien ici ne touche aux phases (NEXT, NEXT_TITAN). Regles, toutes annoncees par un titre :
    // sceaux (puits, gueule) : chacun nourrit l'attaque, tous casses elle est coupee ; astre blanc (astres) : un coup d'arme le lui renvoie ;
    // anneaux d'or (complainte, ailes, etoiles) : a hauteur de tete, il ne faut PAS sauter ; lumieres (genese, nova) : elles glissent, il faut les suivre.
    static final int GOLD = 0xFFD45A;
    /** Au plus un piege « vous fuyez, vous vous soignez, vous tirez de loin » toutes les GRUDGE ticks. */
    static final int GRUDGE = 110;
    int shots, grudge, farT, feint;

    private static final class Trail { final Vec3[] at = new Vec3[24]; int n; }
    private final Map<Entity, Trail> trails = new WeakHashMap<>();

    /** Ou sera ce joueur dans tant de ticks : sa vraie allure, moins ce qu'il perd quand il zigzague. Une fois sur quatre, il vise la ou l'on est. */
    Vec3 ahead(LivingEntity p, double ticks) {
        Trail r = trails.get(p);
        if (r == null || r.n < 6 || ++feint % 4 == 0) return p.position();
        Vec3 now = p.position(), v = now.subtract(r.at[Math.floorMod(r.n - 5, 24)]).scale(0.2), w = r.n < 20 ? v : now.subtract(r.at[Math.floorMod(r.n - 19, 24)]).scale(1 / 19.0);
        Vec3 m = (v.dot(w) > 0 ? v : v.add(w).scale(0.5)).multiply(1, 0, 1).scale(ticks);
        double q = m.length();
        return q > 26 ? now : q > 9 ? now.add(m.scale(9 / q)) : now.add(m);
    }

    static boolean healing(LivingEntity p) {
        if (!p.isUsingItem()) return false;
        var s = p.getUseItem();
        return s.has(net.minecraft.core.component.DataComponents.FOOD) || s.has(net.minecraft.core.component.DataComponents.POTION_CONTENTS);
    }

    /** Il ne laisse ni boire, ni fuir, ni tirer de loin sans repondre. */
    boolean punish(double d) {
        if (grudge > 0 || target == null) return false;
        boolean heal = healing(target) && d > 4, run = farT > 45, far = shots >= 14;
        if (!heal && !run && !far) return false;
        grudge = GRUDGE;
        farT = shots = 0;
        again = 0;
        if (titan()) { start(d > 14 ? rnd.nextBoolean() ? POUNCE : STAMPEDE : QUAKE); if (step() >= 3) chain = SWEEP; }
        else { start(heal && d < 14 && rnd.nextBoolean() ? IMPALE : BLINK); chain = far ? BLINK : CLEAVE; if (dead()) again = 1; }
        return true;
    }

    /** L'arrivee d'une lumiere qui glisse, sans quitter l'arene. */
    Vec3 drift(Vec3 p, double far) {
        for (int i = 0; i < 12; i++) { Vec3 d = UraniumBosses.dir(rnd.nextInt(360)).scale(far); if (p.add(d).subtract(home).horizontalDistance() < limit - 4) return d; }
        return home.subtract(p).multiply(1, 0, 1).normalize().scale(far);
    }

    // ------------------------------------------------------------------ anneaux d'or
    final class Arc { Vec3 c; double r, max, v; float dmg; final java.util.Set<Entity> done = new java.util.HashSet<>(); }
    final List<Arc> arcs = new ArrayList<>();
    void arc(Vec3 c, double r0, double max, double v, float dmg) {
        Arc a = new Arc();
        a.c = c; a.r = r0; a.max = max; a.v = v; a.dmg = dmg;
        arcs.add(a);
        for (double h : new double[]{1.75, 2.5}) fx(UraniumBosses.RING, c.add(0, h, 0), r0, max, 0.55, (int) Math.ceil((max - r0) / v), GOLD);
        snd("block.bell.resonate", 5, 1.5);
    }

    // ------------------------------------------------------------------ astre blanc
    boolean struck(Orb o) {
        for (ServerPlayer p : foes(60)) {
            if (!p.swinging || p.swingTime > 2) continue;
            Vec3 d = o.at.subtract(p.getEyePosition());
            if (d.length() > 5 || d.normalize().dot(p.getLookAngle()) < 0.25) continue;
            o.back = p;
            fx(UraniumBosses.RAYS, o.at, 4, 0, 0, 12, WHITE);
            UraniumBosses.sound(l, o.at, "block.amethyst_block.break", 3, 1.4f);
            UraniumBosses.sound(l, o.at, "item.trident.return", 3, 1.2f);
            return true;
        }
        return false;
    }

    void landed(ServerPlayer p) {
        if (atk == DEATH || atk == FALL || untouchable()) return;
        fx(UraniumBosses.SPHERE, heart(), 1, 6, 0, 12, WHITE);
        snd("entity.generic.explode", 4, 1.2);
        shake(0.8, 12);
        b.invulnerableTime = 0;
        poise += 16;
        b.hurtServer(l, l.damageSources().playerAttack(p), 60);
        if (poise >= 100) breakPosture();
    }

    /** Il retourne a celui qui l'a lance. Vrai quand il l'a touche. */
    boolean returning(Orb o) {
        Vec3 d = heart().subtract(o.at);
        if (d.length() < 2.4 || ++o.age > 400) {
            return true;
        }
        o.at = o.at.add(d.normalize().scale(1.5));
        fx(UraniumBosses.SPHERE, o.at, 1.5, 1.0, 0, 3, WHITE);
        UraniumBosses.parts(l, ParticleTypes.END_ROD, o.at, 3, 0.2, 0.02);
        return false;
    }

    // ------------------------------------------------------------------ sceaux : un cristal, et une creature invisible qui prend les coups
    static final class Seal { Mob m; Entity crystal; Vec3 at; int left, hitAt; UraniumYlem y; }
    static final Map<Entity, Seal> SEALS = new WeakHashMap<>();
    final List<Seal> seals = new ArrayList<>();

    void seals(double r, int hits) {
        unseal();
        float a = target == null ? rnd.nextInt(360) : toward(pos(), target.position()) - 50;
        for (int i = 0; i < 3 + players / 3; i++) {
            Vec3 p = floor(pos().add(UraniumBosses.dir(a + i * 50).scale(r)));
            double q = p.subtract(home).horizontalDistance();
            if (q > limit - 3) p = floor(home.add(p.subtract(home).scale((limit - 3) / q)));
            var s = EntityType.SLIME.create(l, EntitySpawnReason.TRIGGERED);
            Entity e = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED);
            if (s == null || e == null) continue;
            s.setSize(4, true);
            s.setNoAi(true);
            s.setSilent(true);
            s.setInvisible(true);
            s.setNoGravity(true);
            s.addTag(UraniumBosses.FX_TAG);
            s.snapTo(p.x, p.y, p.z, 0, 0);
            l.addFreshEntity(s);
            Seal z = new Seal();
            z.m = s; z.crystal = e; z.at = p; z.left = hits; z.y = this;
            UraniumBosses.display(l, e, p, Blocks.AMETHYST_BLOCK.defaultBlockState(), 1.1, 3.0, 1.1, 0.4, i, 0.25, 0, true);
            l.addFreshEntity(e);
            seals.add(z);
            SEALS.put(s, z);
            fx(UraniumBosses.PILLAR, p, 1, 12, 0, 14, 0xD07CFF);
            UraniumBosses.sound(l, p, "block.amethyst_cluster.place", 4, 0.6f);
        }
    }

    void unseal() {
        for (Seal z : seals) { SEALS.remove(z.m); z.m.discard(); z.crystal.discard(); }
        seals.clear();
    }

    /** Un coup sur un sceau. Appele par UraniumBosses.onIncoming. */
    static void chipSeal(LivingEntity m, DamageSource s) {
        Seal z = SEALS.get(m);
        if (z == null || !(s.getEntity() instanceof net.minecraft.world.entity.player.Player) || !(m.level() instanceof ServerLevel l) || m.tickCount - z.hitAt < 5) return;
        z.hitAt = m.tickCount;
        UraniumBosses.sound(l, z.at, "block.amethyst_block.hit", 3, 0.8f);
        UraniumBosses.fx(l, UraniumBosses.RAYS, z.at.add(0, 1.6, 0), 2, 0, 0, 8, 0xD07CFF);
        if (--z.left > 0) return;
        UraniumBosses.fx(l, UraniumBosses.SPHERE, z.at.add(0, 1.6, 0), 0.5, 4, 0, 10, 0xD07CFF);
        UraniumBosses.rocks(l, z.at, 1.2, 8, 12, z.y.rnd);
        UraniumBosses.sound(l, z.at, "block.amethyst_block.break", 4, 0.6f);
        UraniumBosses.sound(l, z.at, "item.shield.break", 2, 1.2f);
        SEALS.remove(m);
        z.y.seals.remove(z);
        m.discard();
        z.crystal.discard();
    }

    /** Tous les sceaux sont casses : l'attaque s'etouffe et sa posture prend un grand coup. */
    void cut() {
        fx(UraniumBosses.FLASH, pos(), 0.35, 0, 0, 10, 0xD07CFF);
        fx(UraniumBosses.RING, floor(pos()), 2, 22, 2, 16, 0xD07CFF);
        snd("block.beacon.deactivate", 6, 0.6);
        snd("entity.warden.hurt", 5, 0.5);
        shake(1.2, 16);
        poise += 45;
        if (poise >= 100) breakPosture(); else end(26);
    }

    // ------------------------------------------------------------------ chaque tick
    void tickMalice() {
        for (ServerPlayer p : l.players()) { Trail r = trails.computeIfAbsent(p, q -> new Trail()); r.at[r.n++ % 24] = p.position(); if (r.n > 48000) r.n -= 24000; }
        if (grudge > 0) grudge--;
        if (shots > 0 && b.tickCount % 12 == 0) shots--;
        if (target != null && dist() > (titan() ? 24 : 19)) farT++; else if (farT > 0) farT--;
        if (atk != GENESIS && atk != NOVA) slide.clear();
        for (int i = 0; i < Math.min(safe.size(), slide.size()); i++) safe.set(i, safe.get(i).add(slide.get(i)));
        for (Iterator<Seal> it = seals.iterator(); it.hasNext(); ) {
            Seal z = it.next();
            if (z.m.isRemoved()) { SEALS.remove(z.m); z.crystal.discard(); it.remove(); continue; }
            z.m.setPos(z.at);
            if (!z.m.isInvisible()) z.m.setInvisible(true); // le jeu l'efface au premier tick
            if (b.tickCount % 6 == 0) { Vec3 o = z.at.add(0, 2.2, 0), v = heart().subtract(o); fx(UraniumBosses.BEAM, o, v.x, v.y, v.z, 14 << 8 | 7, 0xD07CFF); }
        }
        if (!seals.isEmpty() && atk != WELL && atk != DEVOUR) unseal();
        for (Iterator<Arc> it = arcs.iterator(); it.hasNext(); ) {
            Arc a = it.next();
            double prev = a.r;
            a.r += a.v;
            for (ServerPlayer p : foes(60)) {
                double d = p.position().subtract(a.c).horizontalDistance();
                if (d < prev - 0.3 || d > a.r + 0.3 || !a.done.add(p) || p.onGround() || p.getY() - a.c.y < 0.3) continue; // les pieds au sol : il passe au-dessus
                UraniumBosses.hurt(l, b, p, a.dmg, new Vec3(0, -0.4, 0), 0);
            }
            if (a.r >= a.max) it.remove();
        }
        overlap();
    }

    /** Pendant ses attaques longues, une deuxieme commence avant la fin de la premiere. */
    void overlap() {
        int p = step();
        if (titan()) {
            if (half(phase())) return;
            if (atk == BREATH && p >= 2 && (t == 64 || t == 104)) arc(floor(pos()), 5, 38, 0.8, DMG_RING);
            if (atk == CHOIR && t > 40 && t < 170 && t % 38 == 0) for (ServerPlayer q : foes(60)) star(ahead(q, 14), 2.4, 20, DMG_STAR * 0.8f, color());
            if (atk == DIAL && p >= 3 && t == 95) arc(floor(home), 3, 38, 0.9, DMG_RING);
            if (atk == QUAKE && p >= 3 && t == 50) for (ServerPlayer q : foes(60)) toll(ahead(q, 10));
            return;
        }
        if (p < 4) return;
        if (atk == ORBIT && t == 60) { fx(UraniumBosses.LINE, floor(pos()), yaw(), 38, 0.6, 14, color()); fx(UraniumBosses.LINE, floor(pos()), yaw() + 180, 38, 0.6, 14, color()); }
        if (atk == ORBIT && t == 74) { beam(yaw(), 190 * strafe, 40, 2, 48, color()); snd("entity.warden.sonic_boom", 3, 1.2); }
        if (atk == LANCES && t == 58 && p >= 5) for (int i = 0; i < 6; i++) { Orb o = new Orb(); o.c = floor(pos()); o.a = i * Math.PI / 3; o.w = -0.03 * strafe; o.v = 0.38; o.life = 84; o.white = i == 0; o.color = i == 0 ? WHITE : MASKS[i].color; orbs.add(o); }
        if (atk == STARFALL && (t == 36 || t == 58)) for (ServerPlayer q : foes(60)) { if (dead()) toll(ahead(q, 10)); else star(ahead(q, 16), 3.4, 22, DMG_STAR, WHITE); }
        if (atk == GRAVES && p >= 5 && t == 58) arc(floor(pos()), 2, 34, 0.8, DMG_RING * 1.2f);
        if (atk == CLEAVE && p >= 6 && t == 44) for (ServerPlayer q : foes(60)) star(ahead(q, 16), 2.4, 20, DMG_STAR * 0.8f, color());
    }
}
