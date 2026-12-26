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
 *   un seul corps a quatre pattes fait des sept (UraniumForge.TITAN), onze attaques a lui (28 a 38), et le choeur des six. En phase 22 il deborde de feu et l'arene se resserre.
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
            FEAST = 26, BIRTH = 27, SWEEP = 28, QUAKE = 29, BREATH = 30, STAMPEDE = 31, CHOIR = 32, DEVOUR = 33, POUNCE = 34, GUST = 35, DIAL = 36, NOVA = 37, SPIT = 38;
    /** Tick du rugissement dans RISE, apres son monologue. */
    static final int ROAR = 512;
    /** Releves le 2026-12-26 : les armures du mod valent maintenant 3 a 4 fois la netherite. FORCE : degats infliges ; HARD : degats recus (1024 PV au maximum dans le jeu, donc environ 2400 en vrai). */
    static final float FORCE = 2.2f, FORCE_DEAD = 2.9f, FORCE_WRECK = 2.5f, HARD = 0.42f;
    /** Troisieme vie : degats infliges, degats recus, fins de phase, echelle de sa boite (le corps est dessine a sa taille). */
    static final float FORCE_TITAN = 3.2f, HARD_TITAN = 0.30f, WIDE = 1.9f;
    static final float[] NEXT_TITAN = {1, 0.75f, 0.50f, 0.22f, 0};
    /** FEAST : les enfants sortent (OUT + 12 i), Ylem parle, puis en avale un tous les BITE ticks a partir de EAT, et il eclate a FULL. */
    static final int OUT = 72, EAT = 500, BITE = 34, FULL = 770;
    static final float DMG_REAPER = 26, DMG_HAMMER = 28, DMG_BREATH = 13, DMG_CHARGE = 26, DMG_MAW = 40, DMG_FALL = 34, DMG_FEATHER = 15, DMG_HOUR = 26;
    /** Resistance d'un boss releve en morceaux (un coup compte pour 12 au plus), par joueur seul. */
    static final float CORPSE = 300;
    /** NEXT[p] : part de vie a laquelle la phase p se termine. */
    static final float[] NEXT = {1, 0.90f, 0.79f, 0.68f, 0.57f, 0.46f, 0.35f, 0.24f, 0.08f, 0};
    static final float DMG_CUT = 17, DMG_SLAM = 24, DMG_STAB = 26, DMG_STAR = 16, DMG_WELL = 30, DMG_ORB = 12, DMG_LANCE = 15, DMG_BLINK = 22, DMG_GENESIS = 42, DMG_RING = 10, DMG_GRAVE = 18, DMG_TOLL = 20, DMG_SOUL = 5;
    static final int WHITE = 0xF8F4FF, SAFE = 0x7FE0FF, SOUL = 0x5DFFF0;

    /** Phase dans sa vie : 10 -> 1, 18 -> 9, 19 -> 1. */
    static int step(int phase) { return phase > 18 ? phase - 18 : phase > 9 ? phase - 9 : phase; }
    static boolean titan(int phase) { return phase > 18; }
    static float force(Entity src) { return titan(UraniumBosses.phase(src)) ? FORCE_TITAN : UraniumBosses.wreck(src) ? FORCE_WRECK : UraniumBosses.aspect(src) || UraniumBosses.phase(src) < 10 ? FORCE : FORCE_DEAD; }
    static int blend(int a, int b) { return (a >> 16 & 255) + (b >> 16 & 255) >> 1 << 16 | (a >> 8 & 255) + (b >> 8 & 255) >> 1 << 8 | (a & 255) + (b & 255) >> 1; }

    /** Une forme : entite, derniere phase, couleur, titre, musique, sa capacite ultime (la premiere chose que fait son cadavre), puis ses attaques les plus fortes (toujours jouees). */
    record Mask(String id, int form, int color, int title, String theme, int ult, int... cues) {}
    static final Mask[] MASKS = {
        new Mask("vaelkor", 3, 0xFF8A1E, 41, "vaelkor_phase3", UraniumBosses.CRIT, 16, 15, UraniumBosses.CRIT), new Mask("thoriumboss", 3, 0x4FB4FF, 42, "thorium_phase3", UraniumDonar.STORM, 15, 16, 14), new Mask("orlogar", 3, 0x5DFFC4, 43, "orlogar_phase3", UraniumOrlogar.MIDNIGHT, 14, 16, 15),
        new Mask("vesper", 3, 0xFF4F98, 44, "vesper_phase3", UraniumVesper.FINALE, 15, 14, UraniumVesper.FINALE), new Mask("demon_core", 4, 0xFF3440, 45, "rufus_phase4", UraniumRufus.NOVA, 26, 25, UraniumRufus.CROSS), new Mask("uriel", 4, 0xFFD98A, 46, "uriel_phase4", UraniumUriel.COUNTDOWN, UraniumUriel.SUNS, UraniumUriel.SPLIT, UraniumUriel.APOCALYPSE)};
    /** Attaque unique des echos (ombres), par boss ; Uriel n'a pas d'ombre. */
    static final int[][] ECHO = {{UraniumBosses.LEAP, UraniumBosses.WAVE, UraniumBosses.SPIN}, {UraniumDonar.LEAP, UraniumDonar.SPIN}, {UraniumOrlogar.THRUST, UraniumOrlogar.PENDULUM}, {UraniumVesper.DASHES, UraniumVesper.FAN}, {UraniumRufus.LANCE, UraniumRufus.LEAP}};

    static int hue(int phase) { return titan(phase) ? phase >= 22 ? 0xFFB26A : 0xFF4660 : phase >= 10 ? phase >= 11 && phase <= 16 ? blend(MASKS[phase - 11].color, SOUL) : phase == 18 ? 0xC8FFF8 : SOUL : phase <= 1 ? 0xFFE2A0 : phase <= 7 ? MASKS[phase - 2].color : phase == 8 ? 0xCFE2FF : 0xFF8A3C; }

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
    final List<Vec3> safe = new ArrayList<>();
    final List<Orb> orbs = new ArrayList<>();
    final List<Beam> beams = new ArrayList<>();
    final Map<Entity, Integer> burned = new HashMap<>();

    UraniumYlem(Mob m) { super(m); }

    @Override int introId() { return INTRO; }
    @Override int phaseId() { return SHIFT; }
    @Override int staggerId() { return STAGGER; }
    @Override int deathId() { return DEATH; }
    @Override int length(int a) { if (titan()) return (int) UraniumForge.TITAN.rig().clips.get(UraniumForge.TITAN.clip(a)).len; var c = UraniumForge.YLEM.rig().clips.get(UraniumForge.YLEM.clip(a)); return c == null ? 40 : (int) c.len; }
    @Override boolean untouchable() { return atk == INTRO || atk == SHIFT || atk == DEATH || atk == FALL || atk == RISE || atk == EMBODY || atk == REFORM && t < 17 || atk == RAISE && t > 5 || atk == RETURN && t < 28 || atk == FEAST || atk == BIRTH || atk == POUNCE && t > 23 && t < 70; }
    @Override int color() { return hue(phase()); }
    @Override float poiseFactor() { return atk == POSSESS ? 0 : atk == GENESIS || atk == WELL || atk == DEVOUR || atk == NOVA ? 0.9f : 0.5f; }

    int phase() { return UraniumBosses.phase(b); }
    boolean arena() { return UraniumGenesis.in(l); }
    Vec3 floor(Vec3 p) { return new Vec3(p.x, arena() ? home.y : UraniumBosses.ground(l, p.x, p.y, p.z), p.z); }
    Vec3 heart() { return titan() ? UraniumBosses.local(pos(), yaw(), 2.4, 0, 12.8) : UraniumBosses.local(pos(), yaw(), 0.6, 0, 7); }
    void snd(String s, double v, double p) { UraniumBosses.sound(l, pos(), s, (float) v, (float) p); }
    void fx(int k, Vec3 p, double a, double c, double d, int dur, int col) { UraniumBosses.fx(l, k, p, a, c, d, dur, col); }
    List<ServerPlayer> foes(double r) { List<ServerPlayer> o = new ArrayList<>(); for (ServerPlayer p : l.players()) if (UraniumBosses.valid(p) && p.position().subtract(home).horizontalDistance() < r) o.add(p); return o; }
    /** La phase est finie : il doit changer avant de perdre plus de vie. */
    boolean due() { int p = step(); if (titan()) return p < 4 && b.getHealth() <= NEXT_TITAN[p] * b.getMaxHealth(); return p < 9 && b.getHealth() <= NEXT[p] * b.getMaxHealth(); }

    // ================================================================== boucle
    @Override void tick() {
        l = (ServerLevel) b.level();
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
        if (atk == 0) { if (due()) start(SHIFT); else prowl(); }
        else {
            run();
            if (atk != 0 && atk != DEATH && atk != ABSENT && atk != POSSESS && t >= length(atk)) finishAttack();
        }
        if (b.isRemoved()) return;
        hover();
        b.setYBodyRot(b.getYRot());
        b.setYHeadRot(b.getYRot());
        if (atk != ABSENT && !b.isInvisible() && t % 3 == 0) UraniumBosses.parts(l, UraniumBosses.dust(color(), 2), pos().add(0, 5.5, 0), 3, 2.4, 0.01);
    }

    void finishAttack() {
        int was = atk, p = step();
        boolean dead = dead();
        if (titan()) { end(p == 4 ? 3 + rnd.nextInt(4) : 16 - p * 4 + rnd.nextInt(8)); if (was == BIRTH || was == SHIFT) cooldown = 6; return; }
        end(p >= 9 ? 3 + rnd.nextInt(4) : p == 8 ? 4 + rnd.nextInt(7) : 12 - p + rnd.nextInt(10));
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
        if (target.isUsingItem() && target.getUseItem().has(net.minecraft.core.component.DataComponents.FOOD) && d > 5) { start(rnd.nextBoolean() ? BLINK : IMPALE); return; }
        if (d < 11) start(pick(CLEAVE, 7, WELL, 2, ORBIT, 2, LANCES, 2, BLINK, 2, STARFALL, 1));
        else start(pick(IMPALE, 6, BLINK, 4, STARFALL, 3, ORBIT, 2, LANCES, 2, WELL, 2));
        if (p >= 3 && (atk == BLINK || atk == CLEAVE || atk == IMPALE) && rnd.nextInt(100) < 28 + p * 5) chain = pick(BLINK, 4, CLEAVE, 3, IMPALE, 3); // il enchaine
    }

    /** Deuxieme vie : ses trois nouvelles attaques d'abord, et presque toujours un enchainement. */
    void chooseDead(double d) {
        int s = step();
        if (genesisCd <= 0) { genesisCd = s >= 8 ? 900 : 1200; start(GENESIS); return; }
        if (echoCd <= 0) { echoCd = 420; start(ECHOES); return; }
        if (target.isUsingItem() && target.getUseItem().has(net.minecraft.core.component.DataComponents.FOOD) && d > 5) { again = 0; start(BLINK); return; }
        if (d < 12) start(pick(REAP, 6, CLEAVE, 5, GRAVES, 4, LAMENT, 3, WELL, 2, ORBIT, 2, LANCES, 2, BLINK, 2));
        else start(pick(GRAVES, 5, IMPALE, 5, LAMENT, 4, BLINK, 4, STARFALL, 3, ORBIT, 2, LANCES, 2, WELL, 2));
        again = atk == BLINK || atk == IMPALE ? 1 + rnd.nextInt(2) : 0; // il recommence aussitot, une ou deux fois
        if ((atk == CLEAVE || atk == GRAVES || atk == REAP) && rnd.nextInt(100) < 45 + s * 4) chain = pick(BLINK, 4, REAP, 3, IMPALE, 3, CLEAVE, 2);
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
        float eff = super.incoming(amount, src) * (titan() ? HARD_TITAN : HARD) / (1 + 0.5f * (players - 1)), least = titan() ? p < 4 ? NEXT_TITAN[p] * b.getMaxHealth() - 1 : 0 : p < 9 ? NEXT[p] * b.getMaxHealth() - 1 : 0; // aucune phase ne peut etre sautee
        return Math.max(0, Math.min(eff, b.getHealth() - least));
    }

    /** Posture brisee pendant une transformation : la forme se dechire et il retombe. */
    @Override void breakPosture() {
        chain = 0;
        if (form != null) { Vec3 p = form.position(); dismiss(form); form = null; b.setInvisible(false); b.setPos(p.x, home.y, p.z); }
        orbs.clear();
        beams.clear();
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
        fx(UraniumBosses.SPHERE, c.add(0, 1, 0), 0.5, r * 1.4, 0, 10, WHITE);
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
    static final class Orb { Vec3 c; double a, w, v; int age, life, color; }

    void tickOrbs() {
        for (Iterator<Orb> it = orbs.iterator(); it.hasNext(); ) {
            Orb o = it.next();
            if (++o.age > o.life) { it.remove(); continue; }
            double r = 3 + o.v * o.age, a = o.a + o.w * o.age;
            Vec3 p = o.c.add(Math.cos(a) * r, 1.2, Math.sin(a) * r);
            fx(UraniumBosses.SPHERE, p, 1.25, 1.0, 0, 3, o.color);
            if (o.age % 4 == 0) UraniumBosses.parts(l, UraniumBosses.dust(o.color, 1.6f), p, 4, 0.3, 0.01);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(1.5))) if (UraniumBosses.valid(e) && cool(e, 14)) UraniumBosses.hurt(l, b, e, DMG_ORB, new Vec3(Math.cos(a) * 0.5, 0.3, Math.sin(a) * 0.5), 0);
        }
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
        fx(UraniumBosses.FLASH, pos(), 0.85, 0, 0, 20, WHITE);
        fx(UraniumBosses.SPHERE, o, 1, 20 * k, 0, 20, c);
        fx(UraniumBosses.SPHERE, o, 0.5, 12 * k, 0, 24, WHITE);
        fx(UraniumBosses.RING, g, 2, 38, 3, 24, c);
        fx(UraniumBosses.PILLAR, g, 3, 90, 0, 44, c);
        fx(UraniumBosses.RAYS, o, 15 * k, 0, 0, 44, WHITE);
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
        if (t < 18) face(16);
        if (t == 16) { from = floor(pos()); aimYaw = yaw(); }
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
            for (ServerPlayer p : foes(UraniumGenesis.RADIUS + 4)) star(p.position().add(p.getDeltaMovement().multiply(10, 0, 10)), 2.6, 22, DMG_STAR, color());
            for (int i = 0; i < 2; i++) star(home.add(UraniumBosses.dir(rnd.nextInt(360)).scale(Math.sqrt(rnd.nextDouble()) * limit)), 3, 24, DMG_STAR, MASKS[rnd.nextInt(6)].color);
        }
        if (t == 68) shock(floor(pos()), 2, 30, 0.72, DMG_RING, color());
    }

    // ================================================================== 4 : puits de gravite : il aspire, puis tout explose autour de lui
    void well() {
        still();
        double r = 11;
        if (t == 12) { fx(UraniumBosses.CIRCLE, floor(pos()), r, 0, 0, 60, color()); fx(UraniumBosses.IMPLODE, heart(), 28, 0, 0, 58, color()); fx(UraniumBosses.TITLE, pos(), 51, 0, 0, 56, color()); snd("block.respawn_anchor.charge", 4, 0.4); snd("entity.breeze.inhale", 4, 0.4); }
        if (t >= 14 && t < 71) {
            if (t % 8 == 0) { snd("entity.warden.heartbeat", 4, 0.5 + t / 90.0); shake(0.15 + t / 160.0, 8); }
            for (ServerPlayer p : foes(60)) {
                Vec3 d = pos().subtract(p.position()).multiply(1, 0, 1);
                if (d.length() < 2.5 || d.length() > 34) continue;
                p.setDeltaMovement(p.getDeltaMovement().add(d.normalize().scale((0.030 + 0.0004 * t) * (p.onGround() ? 1 : 0.4))));
                p.hurtMarked = true;
            }
        }
        if (t == 72) {
            Vec3 g = floor(pos());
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
        if (t == 6) { snd("block.beacon.power_select", 4, 0.7); fx(UraniumBosses.CIRCLE, floor(pos()), 4, 0, 0, 14, color()); }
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
        if (t > 26 && t < 104) { b.setYRot(b.getYRot() + 2.6f * strafe); if (t % 9 == 0) snd("block.beacon.ambient", 4, 1.6); if (t % 24 == 0) for (ServerPlayer p : foes(50)) star(p.position(), 2.3, 20, DMG_STAR * 0.8f, color()); }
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
        if (t > 28 && t < 112 && t % 9 == 0) for (ServerPlayer p : foes(50)) star(p.position().add(p.getDeltaMovement().multiply(8, 0, 8)), 2.2, 18, DMG_STAR * 0.8f, color());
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
        float a = rnd.nextInt(360);
        for (int i = 0; i < 2 + players / 3; i++) { Vec3 p = floor(home.add(UraniumBosses.dir(a + i * 150).scale(Math.min(limit - 5, 9 + rnd.nextInt(12))))); safe.add(p); fx(UraniumBosses.ANCHOR, p, 3.2, 0, 0, dur, SAFE); }
        snd("block.beacon.activate", 4, 1.4);
    }

    // ================================================================== 9 : il disparait et tombe du ciel sur sa proie
    void blink() {
        still();
        if (t == 2) { fx(UraniumBosses.IMPLODE, heart(), 7, 0, 0, 7, color()); snd("entity.breeze.inhale", 3, 0.6); }
        if (t == 8 && target != null) {
            Vec3 q = target.position().add(target.getDeltaMovement().multiply(7, 0, 7)), look = target.getLookAngle().multiply(1, 0, 1), d = look.lengthSqr() < 0.01 ? UraniumBosses.dir(rnd.nextInt(360)) : look.normalize();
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
        again = 0;
        for (Wreck w : wrecks) dismiss(w.m);
        wrecks.clear();
        for (Mob m : ghosts) if (m != null) { STILL.remove(m); m.discard(); }
        ghosts.clear();
        if (tomb != null) { tomb.gone(); tomb = null; }
        torn = false;
        if (form != null) { dismiss(form); form = null; }
        if (ally != null) { dismiss(ally); ally = null; }
        b.setInvisible(false);
        for (Mob m : l.getEntitiesOfClass(Mob.class, new AABB(home, home).inflate(70), x -> UraniumBosses.isBoss(x) && UraniumBosses.poise(x) < 0)) { tidy(UraniumBosses.fight(m)); m.discard(); }
    }

    @Override void giveUp() {
        clear();
        fx(UraniumBosses.IMPLODE, heart(), 14, 0, 0, 30, color());
        snd("entity.enderman.teleport", 3, 0.4);
        boolean owed = b.entityTags().contains(UraniumBosses.SUMMONED);
        b.discard();
        if (owed) UraniumGenesis.refund(l);
    }

    /** Le coup qui tuerait : la premiere fois, il se releve. */
    @Override void lethal() { if (atk != FALL && atk != RISE && atk != FEAST && atk != BIRTH) set(titan() ? DEATH : FALL); }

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

    @Override void finish() {
        collapse();
        speak(10, 19, 6, false);
        speak(94, 20, 6, false);
        speak(164, 21, 6, false); // le noir tombe d'un claquement de doigts
        if (t == 164) for (String s : new String[]{"block.bamboo_wood.break", "block.note_block.snare", "entity.player.attack.crit"}) snd(s, 8, 1.7);
        if (t == 194) { fx(UraniumBosses.TITLE, pos(), 63, 0, 0, 170, 0xC8FFF8); snd("ui.toast.challenge_complete", 5, 0.6); }
        if (t < 199) return;
        for (int i = 0; i < Math.max(1, foes(90).size()); i++) { loot("axis_blade", 1); loot("ylem_trophy", 1); } // une lame et une tete chacun ; le disque vient de UraniumDiscs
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
        if (t < 196) return;
        b.setPos(home.x, home.y, home.z);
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
            case 1 -> { for (ServerPlayer q : foes(60)) { toll(q.position().add(q.getDeltaMovement().multiply(8, 0, 8))); for (int i = 0; i < 3; i++) { Vec3 g = floor(q.position().add(UraniumBosses.dir(i * 120 + rnd.nextInt(60)).scale(6))); UraniumBosses.bolt(l, g.add(0, 40, 0), g, 12, SOUL); toll(g); } } } // Donar : la foudre des morts, sur vous et autour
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
            Vec3 q = p.position().add(p.getDeltaMovement().multiply(12, 0, 12));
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
        for (int k = 0; k < 4; k++) {
            if (t == 24 + k * 20) {
                snd("block.bell.use", 6, 0.4);
                snd("entity.wither.ambient", 4, 0.4 + k * 0.08);
                fx(UraniumBosses.SPHERE, heart().add(0, 3, 0), 1, 16, 0, 16, SOUL);
                shake(0.6 + k * 0.15, 10);
                for (ServerPlayer p : foes(60)) toll(p.position().add(p.getDeltaMovement().multiply(6, 0, 6)));
            }
            if (t == 34 + k * 20 && k < 3) shock(floor(pos()), 2, 34, 0.85, DMG_RING, SOUL);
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

    /** Place de l'enfant i, en demi-cercle devant la tombe : les deux plus grands sur les cotes. */
    static final int[] SEAT = {-58, 58, -20, 20, -104, 104};
    Vec3 seat(int i) { return floor(home.add(UraniumBosses.dir(SEAT[i]).scale(i >= 4 ? 17 : 15))); }

    void feast() {
        still();
        b.setPos(home.x, home.y, home.z);
        if (t == 1) { b.setHealth(1); poise = 0; chain = 0; b.setYRot(0); b.setInvisible(false); size(b, 1.3); fx(UraniumBosses.BLACKOUT, home, 0.9, 0, 0, 60, 0x030104); snd("block.beacon.deactivate", 6, 0.3); }
        if (t > 12 && t < 70 && t % 12 == 0) { snd("entity.warden.heartbeat", 7, 0.35 + t / 300.0); shake(0.3 + t / 90.0, 10); }
        // la tombe
        if (t == 24) { if (tomb != null) tomb.gone(); tomb = new Tomb(floor(home), 0, 0, 3.0); }
        if (t == 26) { tomb.rise(); fx(UraniumBosses.CIRCLE, floor(home), 11, 0, 0, 40, 0xFF4660); snd("entity.warden.dig", 7, 0.3); }
        if (t > 26 && t < 52 && t % 4 == 0) { UraniumBosses.rocks(l, floor(home), 11, 14, 14, rnd); shake(0.9, 7); snd("block.deepslate.break", 5, 0.4); }
        if (t == 52) { crash(floor(home), 2); snd("block.bell.use", 8, 0.3); fx(UraniumBosses.RING, floor(home), 4, 34, 2, 26, 0xFF4660); }
        if (t == 66) { tomb.open(); snd("block.vault.open_shutter", 7, 0.3); fx(UraniumBosses.PILLAR, floor(home), 3.4, 60, 0, 90, SOUL); }
        // les six en sortent, reculent, et se couvrent la tete
        for (int i = 0; i < 6; i++) {
            int at = OUT + i * 12;
            if (t == at) {
                Mob m = create(MASKS[i].id, floor(home).add(0, -9, 0), seat(i));
                if (m != null) {
                    UraniumBosses.data(m, 1, MASKS[i].form);
                    UraniumBosses.data(m, 2, UraniumBosses.WRECK);
                    m.setInvulnerable(true);
                    STILL.add(m);
                    l.addFreshEntity(m);
                    fx(UraniumBosses.SPHERE, floor(home).add(0, 3, 0), 0.5, 5, 0, 12, blend(MASKS[i].color, SOUL));
                    snd("particle.soul_escape", 6, 0.6 + i * 0.07);
                }
                ghosts.add(m); // toujours six places, meme si l'une est vide
            }
            Mob m = i < ghosts.size() ? ghosts.get(i) : null;
            if (m == null || m.isRemoved()) continue;
            int u = t - at;
            Vec3 s = seat(i), o = floor(home), out = s.subtract(o).normalize();
            int bite = EAT + i * BITE;
            if (u <= 12) m.setPos(o.x, o.y - (m.getBbHeight() + 1) * (1 - u / 12.0), o.z);
            else if (u <= 46) { Vec3 p = o.lerp(s, (u - 12) / 34.0); m.setPos(p.x, p.y, p.z); m.setYRot((float) Math.toDegrees(Math.atan2(-out.x, out.z))); }
            else if (t < bite + 2) { // il fait face a la tombe et recule petit a petit
                if (u == 50) UraniumBosses.data(m, 2, UraniumBosses.COWER);
                double back = Mth.clamp((t - 216) / 160.0, 0, 1) * 4;
                Vec3 p = s.add(out.scale(back)).add(Math.sin(t * 1.9 + i) * 0.04, 0, Math.cos(t * 2.3 + i) * 0.04);
                m.setPos(p.x, p.y, p.z);
                m.setYRot((float) Math.toDegrees(Math.atan2(out.x, -out.z)));
            }
            // il l'attrape, l'aspire et referme la machoire
            if (t >= bite - 7 && t < bite + 5) { double w = Math.toDegrees(Math.atan2(-(m.getX() - b.getX()), m.getZ() - b.getZ())); b.setYRot(b.getYRot() + Mth.clamp(Mth.wrapDegrees((float) w - b.getYRot()), -26, 26)); }
            Vec3 mouth = b.position().add(UraniumForge.YLEM.socket(FEAST, t, "jawd", 0, 2, 8, b.position(), yaw()).subtract(b.position()).scale(b.getScale()));
            if (t == bite) { snd("entity.breeze.inhale", 6, 0.4); UraniumBosses.sound(l, m.position(), i == 3 ? "entity.vex.death" : i == 5 ? "entity.allay.death" : "entity.ravager.hurt", 6, 0.5f + i * 0.06f); fx(UraniumBosses.IMPLODE, mouth, 9, 0, 0, 20, MASKS[i].color); }
            if (t >= bite + 2 && t < bite + 25) { // arrive un peu avant la machoire : le client a quelques ticks de retard
                double k = Math.min(1, (t - bite - 2) / 18.0), e = Math.pow(k, 1.5);
                Vec3 from = s.add(out.scale(4)), p = from.lerp(mouth, e).add(0, Math.sin(Math.PI * k) * 3, 0);
                double sz = 1 - 0.86 * e;
                size(m, sz);
                m.setPos(p.x, p.y - m.getBbHeight() * 0.5 * e, p.z);
                m.setYRot(m.getYRot() + 14 + 30 * (float) k);
                Vec3 v = mouth.subtract(p);
                fx(UraniumBosses.BEAM, p.add(0, 1.6 * sz, 0), v.x, v.y - 1.6 * sz, v.z, 9 << 8 | 3, blend(MASKS[i].color, 0xFF4660));
                UraniumBosses.parts(l, UraniumBosses.dust(MASKS[i].color, 2.4f), p.add(0, 2 * sz, 0), 10, 1.2 * sz, 0.05);
            }
            if (t == bite + 25) {
                STILL.remove(m);
                m.discard();
                size(b, b.getScale() + 0.11);
                fx(UraniumBosses.SPHERE, mouth, 0.5, 9, 0, 12, MASKS[i].color);
                fx(UraniumBosses.RAYS, heart().scale(1), 8 + i, 0, 0, 20, MASKS[i].color);
                fx(UraniumBosses.RING, floor(home), 3, 26, 1.4, 14, MASKS[i].color);
                for (String q : new String[]{"entity.generic.eat", "entity.ravager.attack", "block.bone_block.break"}) snd(q, 8, 0.35);
                snd("entity.warden.heartbeat", 8, 0.4);
                shake(1.2 + i * 0.2, 12);
            }
        }
        speak(146, 52, 1, false);
        speak(250, 53, 3, false);
        // lui
        if (t == 214 || t == 238 || t == 284) { crash(floor(home), 1.6); UraniumBosses.rocks(l, floor(home), 7, 18, 20, rnd); fx(UraniumBosses.RING, floor(home), 2, 18, 2, 16, 0xFF4660); snd("entity.warden.emerge", 5, 0.5); }
        if (t == 306) { tomb.gone(); tomb = null; snd("entity.warden.roar", 7, 0.4); shake(1.8, 26); fx(UraniumBosses.SPHERE, heart(), 1, 22, 0, 18, 0xFF4660); }
        speak(320, 55, 6, false);
        speak(446, 56, 6, false);
        speak(EAT + 5 * BITE - 86, 54, 5, false); // le dernier supplie encore, il finit sa phrase
        // il a tout avale : ca se bat la-dedans
        if (t > EAT + 6 * BITE && t < FULL && t % 6 == 0) { int i = rnd.nextInt(6); fx(UraniumBosses.SPHERE, heart().add(rnd.nextGaussian() * 3, rnd.nextGaussian() * 4, rnd.nextGaussian() * 3), 0.4, 6, 0, 9, MASKS[i].color); UraniumBosses.bolt(l, heart(), floor(home.add(UraniumBosses.dir(rnd.nextInt(360)).scale(18))), 7, MASKS[i].color); snd("entity.warden.heartbeat", 8, 0.4 + (t - 700) / 120.0); shake(0.6 + (t - 700) / 50.0, 8); }
        if (t == FULL - 46) fx(UraniumBosses.IMPLODE, heart(), 38, 0, 0, 44, 0xFF4660);
        if (t < FULL) return;
        for (Mob m : ghosts) if (m != null) { STILL.remove(m); m.discard(); }
        ghosts.clear();
        UraniumBosses.data(b, 1, 19);
        size(b, WIDE);
        set(BIRTH);
        fx(UraniumBosses.FLASH, home, 1, 0, 0, 26, 0xFFE9E2);
    }

    // ================================================================== 27 : ce qu'il est devenu (se deploie a 46)
    void birth() {
        still();
        if (t == 1) { for (int i = 0; i < 6; i++) fx(UraniumBosses.SPHERE, home.add(0, 6, 0), 1, 14 + i * 6, 0, 18 + i * 4, MASKS[i].color); snd("entity.generic.explode", 8, 0.4); shake(2.4, 40); }
        if (t < 44 && t % 7 == 0) { snd("block.bone_block.break", 7, 0.3); snd("entity.ravager.hurt", 5, 0.4); shake(0.9, 8); }
        if (t == 46) {
            fx(UraniumBosses.TITLE, pos(), 65, 0, 0, 120, 0xFF4660);
            burst(0xFF4660, 2);
            for (int i = 0; i < 6; i++) { Vec3 p = UraniumGenesis.pillar(i, home); fx(UraniumBosses.PILLAR, p, 2, 70, 0, 50, MASKS[i].color); UraniumBosses.bolt(l, heart(), p.add(0, 11, 0), 20, MASKS[i].color); }
            for (String s : new String[]{"entity.ender_dragon.growl", "entity.wither.spawn", "entity.ravager.roar"}) snd(s, 8, 0.4);
            players = Math.max(1, foes(60).size());
            genesisCd = 500;
            echoCd = 260;
        }
        if (t >= 6 && t <= 46) b.setHealth(Math.max(1, b.getMaxHealth() * (t - 6) / 40f));
        speak(58, 57, 6, true);
    }

    /** Changement de phase de la troisieme vie (eclate a 44). */
    void swell() {
        still();
        int next = Math.min(22, phase() + (t <= 44 ? 1 : 0)), c = hue(next);
        if (t == 1) { poise = 0; chain = 0; waves.clear(); orbs.clear(); beams.clear(); safe.clear(); embers.clear(); again = 0; snd("entity.ravager.hurt", 7, 0.4); snd("entity.wither.hurt", 6, 0.4); }
        if (t < 30) face(4);
        speak(4, 38 + next, 6, true); // 20 -> 58
        if (t == 8) { fx(UraniumBosses.IMPLODE, heart(), 34, 0, 0, 36, c); snd("entity.breeze.inhale", 6, 0.3); }
        if (t < 44 && t % 5 == 0) { int i = rnd.nextInt(6); UraniumBosses.bolt(l, UraniumGenesis.pillar(i, home).add(0, 11, 0), heart(), 8, MASKS[i].color); shake(0.3 + t / 60.0, 7); }
        if (t == 44) {
            UraniumBosses.data(b, 1, next);
            fx(UraniumBosses.TITLE, pos(), 49 + next, 0, 0, 90, c); // 20 -> 69
            burst(c, next == 22 ? 2.2 : 1.7);
            genesisCd = Math.min(genesisCd, 160);
            echoCd = Math.min(echoCd, 80);
        }
        if (t > 50 && t < 92 && t % 14 == 0) signature(rnd.nextInt(6), floor(pos()));
    }

    /** Les grandes attaques d'abord quand elles sont pretes, puis selon la distance ; il enchaine de plus en plus. */
    void chooseTitan(double d) {
        int p = step();
        if (p >= 3 && genesisCd <= 0) { genesisCd = p == 4 ? 620 : 800; start(rnd.nextBoolean() || last == NOVA ? DEVOUR : NOVA); return; }
        if (p >= 2 && echoCd <= 0) { echoCd = p == 4 ? 420 : 560; start(p >= 3 && rnd.nextBoolean() ? CHOIR : DIAL); return; }
        again = 0;
        if (d < 15) start(pick(SWEEP, 6, QUAKE, 5, POUNCE, 2, SPIT, 2, GUST, p >= 2 ? 3 : 0, BREATH, p >= 2 ? 2 : 0));
        else start(pick(STAMPEDE, 6, POUNCE, 4, SPIT, 2, QUAKE, 1, GUST, p >= 2 ? 2 : 0, BREATH, p >= 2 ? 4 : 0));
        if (atk == STAMPEDE) again = p >= 3 ? 2 : p == 2 ? 1 : 0;
        if (atk == POUNCE) again = p == 4 ? 1 : 0;
        if (rnd.nextInt(100) < 12 + p * 16) chain = pick(SWEEP, 3, QUAKE, 3, STAMPEDE, 3, POUNCE, 2);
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
            for (ServerPlayer p : foes(60)) toll(p.position().add(p.getDeltaMovement().multiply(8, 0, 8)));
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
        Vec3 d = UraniumBosses.dir(w), g = floor(pos()), m = g.add(d.x * 5, 16, d.z * 5), a = g.add(d.scale(10)).add(0, 0.7, 0), z = g.add(d.scale(44)).add(0, 0.7, 0);
        if (t % 2 == 0) { fx(UraniumBosses.BEAM, m, a.x - m.x, a.y - m.y, a.z - m.z, 150 << 8 | 3, color()); fx(UraniumBosses.BEAM, a, z.x - a.x, 0, z.z - a.z, 190 << 8 | 3, color()); }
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
        double r = 13;
        if (t == 6) { fx(UraniumBosses.TITLE, pos(), 66, 0, 0, 70, color()); snd("entity.ravager.roar", 7, 0.3); }
        if (t == 18) { fx(UraniumBosses.CIRCLE, floor(pos()), r, 0, 0, 82, color()); fx(UraniumBosses.IMPLODE, heart(), 36, 0, 0, 80, color()); snd("entity.breeze.inhale", 7, 0.3); }
        if (t >= 20 && t < 98) {
            if (t % 9 == 0) { snd("entity.warden.heartbeat", 6, 0.4 + t / 120.0); shake(0.3 + t / 140.0, 8); }
            if (t % 16 == 0) for (ServerPlayer p : foes(60)) star(p.position().add(p.getDeltaMovement().multiply(8, 0, 8)), 2.4, 20, DMG_STAR * 0.8f, MASKS[rnd.nextInt(6)].color);
            for (ServerPlayer p : foes(60)) {
                Vec3 d = pos().subtract(p.position()).multiply(1, 0, 1);
                if (d.length() < 3) continue;
                p.setDeltaMovement(p.getDeltaMovement().add(d.normalize().scale((0.038 + 0.0005 * t) * (p.onGround() ? 1 : 0.4))));
                p.hurtMarked = true;
            }
        }
        if (t != 100) return;
        Vec3 g = floor(pos());
        for (String s : new String[]{"entity.generic.eat", "entity.ravager.attack", "entity.evoker_fangs.attack"}) snd(s, 8, 0.3);
        fx(UraniumBosses.SPHERE, heart(), 8, 0.5, 0, 9, color());
        fx(UraniumBosses.RING, g, r, 2, 3, 10, color());
        shake(2.4, 22);
        int fed = 0;
        for (ServerPlayer p : foes(60)) if (p.position().subtract(g).horizontalDistance() < r) { Vec3 k = p.position().subtract(g).multiply(1, 0, 1).normalize(); if (UraniumBosses.hurt(l, b, p, DMG_MAW, new Vec3(k.x * 1.8, 0.9, k.z * 1.8), 0)) fed++; }
        if (fed > 0) { b.setHealth(Math.max(b.getHealth(), Math.min(b.getHealth() + 14 * fed, NEXT_TITAN[step() - 1] * b.getMaxHealth()))); fx(UraniumBosses.RAYS, heart(), 12, 0, 0, 26, 0x7CFF8A); } // jamais plus que le debut de la phase
    }

    // ------------------------------------------------------------------ 34 : il bondit hors de vue (24) et retombe sur sa proie (70)
    void pounce() {
        still();
        if (t < 16) face(12);
        if (t == 23) { crash(floor(pos()), 1.6); UraniumBosses.rocks(l, floor(pos()), 7, 20, 20, rnd); snd("entity.ender_dragon.flap", 7, 0.4); }
        if (t == 40) snd("entity.ender_dragon.growl", 5, 0.5);
        if (t == 44) { Vec3 q = target == null ? home : target.position().add(target.getDeltaMovement().multiply(10, 0, 10)); b.setPos(q.x, home.y, q.z); fence(b); spot = floor(pos()); fx(UraniumBosses.CIRCLE, spot, 10, 0, 0, 26, color()); fx(UraniumBosses.IMPLODE, spot.add(0, 1, 0), 14, 0, 0, 24, color()); }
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
            shock(floor(pos()), 5, 38, 0.95, DMG_RING * 0.8f, MASKS[5].color);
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
        if (t > 30 && t < 118 && t % 12 == 0) for (ServerPlayer p : foes(50)) star(p.position().add(p.getDeltaMovement().multiply(8, 0, 8)), 2.2, 18, DMG_STAR * 0.8f, MASKS[4].color);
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
}
