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
 *
 * Une forme est la vraie entite du boss (poise = UraniumBosses.ASPECT) : son propre code l'anime et la fait attaquer, dans sa derniere phase (Fight.embody).
 * Elle n'a pas de vie : tout ce qu'elle recoit va a Ylem (through). Tout ce que Ylem et ses formes infligent est multiplie par FORCE.
 * Corps et animations : tools/atelier/ylem_corps.js. Dimension, temple et invocation : UraniumGenesis.
 * Test : /summon uranium:ylem   puis   /data merge entity @e[type=uranium:ylem,limit=1] {Dataattack:8}   ou   {Health:500f}
 * Reglages : FORCE, HARD, NEXT, DMG_*.
 */
public final class UraniumYlem extends UraniumBosses.Fight {
    static final int CLEAVE = 1, IMPALE = 2, STARFALL = 3, WELL = 4, ORBIT = 5, LANCES = 6, ECHOES = 7, GENESIS = 8, BLINK = 9, SHIFT = 10, STAGGER = 11, INTRO = 12, DEATH = 13, EMBODY = 14, ABSENT = 15, REFORM = 16, CRUNCH = 17;
    /** FORCE : degats infliges ; HARD : degats recus (1024 PV au maximum dans le jeu, donc environ 2400 en vrai). */
    static final float FORCE = 1.25f, HARD = 0.42f;
    /** NEXT[p] : part de vie a laquelle la phase p se termine. */
    static final float[] NEXT = {1, 0.90f, 0.79f, 0.68f, 0.57f, 0.46f, 0.35f, 0.24f, 0.08f, 0};
    static final float DMG_CUT = 17, DMG_SLAM = 24, DMG_STAB = 26, DMG_STAR = 16, DMG_WELL = 30, DMG_ORB = 12, DMG_LANCE = 15, DMG_BLINK = 22, DMG_GENESIS = 42, DMG_RING = 10;
    static final int WHITE = 0xF8F4FF, SAFE = 0x7FE0FF;

    /** Une forme : entite, derniere phase, couleur, titre, musique, puis ses attaques les plus fortes (toujours jouees). */
    record Mask(String id, int form, int color, int title, String theme, int... cues) {}
    static final Mask[] MASKS = {
        new Mask("vaelkor", 3, 0xFF8A1E, 41, "vaelkor_phase3", 16, 15, UraniumBosses.CRIT), new Mask("thoriumboss", 3, 0x4FB4FF, 42, "thorium_phase3", 15, 16, 14), new Mask("orlogar", 3, 0x5DFFC4, 43, "orlogar_phase3", 14, 16, 15),
        new Mask("vesper", 3, 0xFF4F98, 44, "vesper_phase3", 15, 14, UraniumVesper.FINALE), new Mask("demon_core", 4, 0xFF3440, 45, "rufus_phase4", 26, 25, UraniumRufus.CROSS), new Mask("uriel", 4, 0xFFD98A, 46, "uriel_phase4", UraniumUriel.SUNS, UraniumUriel.SPLIT, UraniumUriel.APOCALYPSE)};
    /** Attaque unique des echos (ombres), par boss ; Uriel n'a pas d'ombre. */
    static final int[][] ECHO = {{UraniumBosses.LEAP, UraniumBosses.WAVE, UraniumBosses.SPIN}, {UraniumDonar.LEAP, UraniumDonar.SPIN}, {UraniumOrlogar.THRUST, UraniumOrlogar.PENDULUM}, {UraniumVesper.DASHES, UraniumVesper.FAN}, {UraniumRufus.LANCE, UraniumRufus.LEAP}};

    static int hue(int phase) { return phase <= 1 ? 0xFFE2A0 : phase <= 7 ? MASKS[phase - 2].color : phase == 8 ? 0xCFE2FF : 0xFF8A3C; }

    // ================================================================== liens entre Ylem et ses formes
    private static final Map<Entity, UraniumYlem> MASTER = new WeakHashMap<>();
    static UraniumYlem of(Entity aspect) { return MASTER.get(aspect); }
    boolean holds(Entity e) { return (e == form || e == ally) && b.isAlive() && !b.isRemoved(); }

    /** Un coup porte a une forme blesse Ylem. */
    static void through(LivingEntity aspect, DamageSource s, float amount) {
        UraniumYlem y = of(aspect);
        if (y == null || !y.holds(aspect) || !(aspect.level() instanceof ServerLevel l) || UraniumBosses.isBoss(s.getEntity()) || s.getEntity() == null) return;
        if (y.b.hurtServer(l, s, amount)) aspect.hurtTime = aspect.hurtDuration = 10;
    }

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
    @Override int length(int a) { var c = UraniumForge.YLEM.rig().clips.get(UraniumForge.YLEM.clip(a)); return c == null ? 40 : (int) c.len; }
    @Override boolean untouchable() { return atk == INTRO || atk == SHIFT || atk == DEATH || atk == EMBODY || atk == REFORM && t < 17; }
    @Override int color() { return hue(phase()); }
    @Override float poiseFactor() { return atk == GENESIS || atk == WELL ? 0.9f : 0.5f; }

    int phase() { return UraniumBosses.phase(b); }
    boolean arena() { return UraniumGenesis.in(l); }
    Vec3 floor(Vec3 p) { return new Vec3(p.x, arena() ? home.y : UraniumBosses.ground(l, p.x, p.y, p.z), p.z); }
    Vec3 heart() { return UraniumBosses.local(pos(), yaw(), 0.6, 0, 7); }
    void snd(String s, double v, double p) { UraniumBosses.sound(l, pos(), s, (float) v, (float) p); }
    void fx(int k, Vec3 p, double a, double c, double d, int dur, int col) { UraniumBosses.fx(l, k, p, a, c, d, dur, col); }
    List<ServerPlayer> foes(double r) { List<ServerPlayer> o = new ArrayList<>(); for (ServerPlayer p : l.players()) if (UraniumBosses.valid(p) && p.position().subtract(home).horizontalDistance() < r) o.add(p); return o; }
    /** La phase est finie : il doit changer avant de perdre plus de vie. */
    boolean due() { int p = phase(); return p < 9 && b.getHealth() <= NEXT[p] * b.getMaxHealth(); }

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
        if (ask != atk && ask != 0 && atk != DEATH && atk != ABSENT) start(ask); // test par commande
        t++;
        sinceHit++;
        two = true;
        if (sinceHit > 120 && poise > 0) poise = Math.max(0, poise - 0.3f);
        UraniumBosses.data(b, 2, (int) poise);
        tickWaves();
        tickOrbs();
        tickBeams();
        findTarget();
        if (phase() == 0) {
            UraniumBosses.data(b, 1, 1);
            players = Math.max(1, foes(60).size());
            b.setHealth(b.getMaxHealth());
            b.setPersistenceRequired();
            set(INTRO);
        }
        if (lonely > 160 && atk != DEATH) { giveUp(); return; }
        if (form == null) recast--;
        echoCd--;
        genesisCd--;
        allies();
        closing();
        if (atk == 0) { if (due()) start(SHIFT); else prowl(); }
        else {
            run();
            if (atk != 0 && atk != DEATH && atk != ABSENT && t >= length(atk)) finishAttack();
        }
        if (b.isRemoved()) return;
        hover();
        b.setYBodyRot(b.getYRot());
        b.setYHeadRot(b.getYRot());
        if (atk != ABSENT && t % 3 == 0) UraniumBosses.parts(l, UraniumBosses.dust(color(), 2), pos().add(0, 5.5, 0), 3, 2.4, 0.01);
    }

    void finishAttack() {
        int was = atk, p = phase();
        end(p >= 9 ? 3 + rnd.nextInt(4) : p == 8 ? 4 + rnd.nextInt(7) : 12 - p + rnd.nextInt(10));
        if (was == INTRO) cooldown = 14;
        if (was == SHIFT && p >= 2 && p <= 7) { mask = p - 2; recast = 900; chain = EMBODY; }
        if (was == SHIFT && p == 9) chain = CRUNCH;
    }

    /** Il flotte toujours a la meme hauteur et ne quitte pas l'arene. */
    void hover() {
        b.setNoGravity(true);
        b.noPhysics = true;
        b.fallDistance = 0;
        if (atk == ABSENT) return;
        Vec3 v = b.getDeltaMovement();
        b.setDeltaMovement(v.x, Mth.clamp((home.y - b.getY()) * 0.4, -1, 1), v.z);
        fence(b);
    }

    void fence(Mob m) {
        double x = m.getX() - home.x, z = m.getZ() - home.z, r = Math.hypot(x, z), max = Math.max(8, limit - 3);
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
        if (chain != 0 && t >= 3) { int c = chain; chain = 0; if (c == EMBODY || c == CRUNCH || target != null) { start(c); return; } }
        if (target == null) { still(); return; }
        double d = dist(), sp = 0.20 + 0.018 * phase();
        face(6 + phase() * 0.5f);
        Vec3 f = UraniumBosses.dir(yaw());
        if (rnd.nextInt(40) == 0) strafe = -strafe;
        if (d > 9) glide(f.x * sp, f.z * sp);
        else { double k = d < 5 ? -0.12 : 0; glide(-f.z * 0.12 * strafe + f.x * k, f.x * 0.12 * strafe + f.z * k); }
        if (--cooldown <= 0) choose(d);
    }

    @Override void choose(double d) {
        int p = phase();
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

    @Override void run() {
        switch (atk) {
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
        int p = phase();
        float eff = super.incoming(amount, src) * HARD / (1 + 0.5f * (players - 1)), least = p < 9 ? NEXT[p] * b.getMaxHealth() - 1 : 0; // aucune phase ne peut etre sautee
        return Math.max(0, Math.min(eff, b.getHealth() - least));
    }

    /** Posture brisee pendant une transformation : la forme se dechire et il retombe. */
    @Override void breakPosture() {
        chain = 0;
        if (form != null) { Vec3 p = form.position(); dismiss(form); form = null; b.setInvisible(false); b.setPos(p.x, home.y, p.z); }
        orbs.clear();
        beams.clear();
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
        fx(UraniumBosses.PILLAR, c, r * 0.45, 16, 0, 14, color());
        fx(UraniumBosses.SPHERE, c.add(0, 1, 0), 0.5, r * 1.4, 0, 10, WHITE);
        UraniumBosses.rocks(l, c, r * 0.8, 14, 16, rnd);
        crash(c, 1.3);
    }

    /** Une etoile tombe apres un avertissement au sol. */
    void star(Vec3 at, double r, int wait, float dmg, int col) {
        Vec3 p = floor(at);
        if (p.subtract(home).horizontalDistance() > UraniumGenesis.RADIUS + 1) return;
        fx(UraniumBosses.CIRCLE, p, r, 0, 0, wait, col);
        Vec3 s = p.add(rnd.nextDouble() * 10 - 5, 34, rnd.nextDouble() * 10 - 5), v = p.subtract(s).scale(1.0 / wait);
        fx(UraniumBosses.QUILL, s, v.x, v.y, v.z, wait, col);
        UraniumBosses.later(wait, () -> {
            if (!b.isAlive() || atk == DEATH || atk == STAGGER) return;
            fx(UraniumBosses.PILLAR, p, r * 0.5, 10, 0, 9, col);
            fx(UraniumBosses.SPHERE, p.add(0, 0.6, 0), 0.4, r * 1.2, 0, 9, WHITE);
            fx(UraniumBosses.SHAKE, p, 0.3, 0, 0, 7, 0);
            UraniumBosses.sound(l, p, "entity.generic.explode", 1.3f, 1.3f);
            UraniumBosses.sound(l, p, "block.amethyst_block.break", 1.6f, 0.6f);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(r + 1, 4, r + 1))) if (UraniumBosses.valid(e) && e.position().subtract(p).horizontalDistance() < r + e.getBbWidth() / 2) UraniumBosses.hurt(l, b, e, dmg, new Vec3(0, 0.45, 0), 0);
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
        if (t == 48) { fx(UraniumBosses.RAYS, heart(), 5, 0, 0, 12, color()); snd("block.beacon.power_select", 3, 1.4); }
        if (t == 60) swing(0.6);
        if (t >= 60 && t <= 63) { step(t < 63 ? 0.6 : 0); blade(3, DMG_SLAM, 0.7, 0.5); }
        if (t == 63) {
            Vec3 c = floor(UraniumForge.YLEM.blade(CLEAVE, 63, 0, true, pos(), yaw()));
            impact(c, 4.4, DMG_SLAM, 24);
            int n = phase() >= 6 ? 5 : phase() >= 3 ? 3 : 1;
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
        }
        if (t == 35) { still(); if (phase() >= 4) for (int i = 1; i <= 7; i++) { int k = i; Vec3 d = UraniumBosses.dir(aimYaw); star(from.add(d.scale(k * 3.4)), 2.1, 10 + k * 2, DMG_STAR * 0.8f, color()); } }
        if (t > 35) still();
    }

    // ================================================================== 3 : pluie d'etoiles
    void starfall() {
        still();
        if (t < 40) face(5);
        if (t == 14) { snd("block.beacon.activate", 4, 0.6); fx(UraniumBosses.PILLAR, heart(), 1, 50, 0, 50, color()); }
        int every = phase() >= 8 ? 4 : phase() >= 5 ? 5 : 7;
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
        }
    }

    // ================================================================== 5 : les six astres partent en spirale
    void orbit() {
        still();
        face(3);
        if (t == 6) { snd("block.beacon.power_select", 4, 0.7); fx(UraniumBosses.CIRCLE, floor(pos()), 4, 0, 0, 14, color()); }
        int p = phase();
        for (int k = 0; k < (p >= 6 ? 3 : p >= 3 ? 2 : 1); k++) if (t == 20 + k * 22) {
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
        for (int i = 0; i < n; i++) { int who = (rnd.nextInt(seen) + i) % seen; Vec3 at = floor(home.add(UraniumBosses.dir((float) (a + i * 360.0 / n)).scale(Math.min(18, limit - 4)))); UraniumBosses.later(6 + i * 14, () -> { if (b.isAlive() && atk != DEATH && atk != SHIFT) shade(at, who); }); }
    }

    void shade(Vec3 at, int who) {
        Mob m = create(MASKS[who].id, at, target == null ? home : target.position());
        if (m == null) return;
        UraniumBosses.data(m, 1, 2);
        UraniumBosses.data(m, 2, -1);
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
        if (t != 124) return;
        Vec3 g = floor(home);
        fx(UraniumBosses.FLASH, g, 1, 0, 0, 30, WHITE);
        fx(UraniumBosses.SPHERE, g.add(0, 3, 0), 2, 42, 0, 22, color());
        fx(UraniumBosses.SPHERE, g.add(0, 3, 0), 1, 30, 0, 26, WHITE);
        fx(UraniumBosses.RING, g, 2, 42, 5, 20, WHITE);
        for (int i = 0; i < 6; i++) fx(UraniumBosses.PILLAR, UraniumGenesis.pillar(i, home), 2.2, 60, 0, 30, MASKS[i].color);
        for (String s : new String[]{"entity.generic.explode", "entity.warden.sonic_boom", "entity.lightning_bolt.thunder"}) snd(s, 7, 0.4);
        shake(3, 44);
        for (ServerPlayer p : foes(UraniumGenesis.RADIUS + 6)) {
            boolean ok = false;
            for (Vec3 s : safe) ok |= p.position().subtract(s).horizontalDistance() < 3.5;
            if (ok) { fx(UraniumBosses.RAYS, p.position().add(0, 1, 0), 2, 0, 0, 12, SAFE); UraniumBosses.sound(l, p.position(), "item.shield.block", 2, 0.8f); continue; }
            Vec3 k = p.position().subtract(g).multiply(1, 0, 1).normalize();
            UraniumBosses.hurt(l, b, p, DMG_GENESIS, new Vec3(k.x * 1.2, 0.8, k.z * 1.2), 0);
        }
        safe.clear();
    }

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
    }

    // ================================================================== 10 : changement de phase
    void shift() {
        still();
        int next = Math.min(9, phase() + (t <= 40 ? 1 : 0)), c = hue(next);
        if (t == 1) { poise = 0; chain = 0; waves.clear(); orbs.clear(); beams.clear(); safe.clear(); if (ally != null) { dismiss(ally); ally = null; } snd("entity.wither.hurt", 5, 0.4); snd("block.beacon.deactivate", 4, 0.5); }
        if (t < 24) face(6);
        if (t == 8) { fx(UraniumBosses.IMPLODE, heart(), 22, 0, 0, 32, c); snd("entity.breeze.inhale", 4, 0.4); }
        if (t < 40 && t % 7 == 0) { snd("entity.warden.heartbeat", 5, 0.5 + t / 60.0); shake(0.2 + t / 90.0, 7); UraniumBosses.bolt(l, UraniumGenesis.pillar(Math.min(5, Math.max(0, next - 2)), home).add(0, 11, 0), heart(), 8, c); }
        if (t == 40) {
            UraniumBosses.data(b, 1, next);
            fx(UraniumBosses.TITLE, pos(), next <= 7 ? MASKS[next - 2].title : next == 8 ? 47 : 48, 0, 0, 90, c);
            burst(c, next >= 8 ? 1.7 : 1);
            allyCd = 60;
            if (next == 9) genesisCd = 700;
        }
        if (t > 44 && t < 80 && t % (next >= 8 ? 5 : 10) == 0) star(home.add(UraniumBosses.dir(rnd.nextInt(360)).scale(rnd.nextDouble() * limit)), 2.6, 20, DMG_STAR * 0.8f, c);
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
    Mob conjure(int i, Vec3 at, int cues) {
        Mask k = MASKS[i];
        Mob m = create(k.id, at, target == null ? home.add(0, 0, 1) : target.position());
        if (m == null) return null;
        UraniumBosses.data(m, 1, k.form);
        UraniumBosses.data(m, 2, UraniumBosses.ASPECT);
        MASTER.put(m, this);
        UraniumBosses.Fight f = UraniumBosses.fight(m);
        f.l = l;
        List<Integer> best = new ArrayList<>();
        for (int c : k.cues) best.add(c);
        if (phase() != i + 2) Collections.shuffle(best, rnd); // la premiere fois, toujours dans le meme ordre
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
        double want = phase() >= 9 ? 15 : UraniumGenesis.RADIUS;
        if (atk == DEATH || phase() < 9) { limit = Math.min(UraniumGenesis.RADIUS, limit + 0.2); return; }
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

    @Override void finish() {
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
        if (t == 194) { fx(UraniumBosses.TITLE, pos(), 49, 0, 0, 170, 0xFFE2A0); snd("ui.toast.challenge_complete", 5, 0.6); }
        if (t < 199) return;
        for (int i = 0; i < Math.max(1, foes(90).size()); i++) { loot("axis_blade", 1); loot("ylem_trophy", 1); } // une lame et une tete chacun ; le disque vient de UraniumDiscs
        loot("primordial_quintessence", 1);
        loot("plutoniumcore", 8);
        loot("enricheduranium", 32);
        ExperienceOrb.award(l, pos().add(0, 1, 0), 12000);
        if (b.entityTags().contains(UraniumBosses.SUMMONED)) UraniumGenesis.won(l);
        dieNow();
    }
}
