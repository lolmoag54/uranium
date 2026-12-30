package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Uriel, the First Light : boss optionnel (2026-12-23, demande de Frivolus). Archange, quatre phases, quatre lieux, une vie entiere par phase.
 * Le corps est anime par UraniumRig ; les coups d'epee touchent la ou la lame passe. Cinematiques : UraniumCinema. Dimension : UraniumEmpyrean.
 * Pour equilibrer : HP (part de la vie MCreator par phase), DMG, GRAB_EVERY.
 */
final class UraniumUriel extends UraniumBosses.Fight {
    static final int LITANY = 1, VESPER = 2, STATIONS = 3, ANGELUS = 4, QUILLS = 5, ROSE = 6, TURN = 7, GRAB1 = 8;
    static final int SANCTUS = 10, ASSUMPTION = 11, TEMPEST = 12, LANCES = 13, CROSS = 14, NIMBUS = 15, GRAB2 = 16;
    static final int GAZE = 20, WHEELS = 21, SILENCE = 22, BEAMS = 23, ECLIPSE = 24, GRAB3 = 25;
    static final int APOCALYPSE = 30, SPLIT = 31, SUNS = 32, COUNTDOWN = 33, GRAB4 = 34;
    static final int KNEEL = 40, FALL = 41, INTRO = 50, TO2 = 51, TO3 = 52, TO4 = 53, JUDGMENT = 54, DEATH = 55;

    // ------------------------------------------------------------------ reglages
    /** Vie de chaque phase, en multiple des PV de l'element MCreator. */
    static final double[] HP = {1, 1, 1.1, 1.1, 1.4};
    static final float DMG = 1f;
    static final int GRAB_EVERY = 700;
    static final int[] COLOR = {0xFFD98A, 0xFFD98A, 0xCFE4FF, 0xD88CFF, 0xFFA850};

    static String clip(int a, int phase) {
        return switch (a) {
            case LITANY -> "litanie";
            case VESPER -> "vepres";
            case STATIONS -> "stations";
            case ANGELUS -> "angelus";
            case QUILLS -> "plumes";
            case ROSE -> "rosace";
            case TURN -> "volte";
            case GRAB1 -> "saisie1";
            case SANCTUS -> "sanctus";
            case ASSUMPTION -> "assomption";
            case TEMPEST -> "tempete";
            case LANCES -> "lances";
            case CROSS -> "croix";
            case NIMBUS -> "nimbe";
            case GRAB2 -> "saisie2";
            case GAZE -> "regard";
            case WHEELS -> "roues";
            case SILENCE -> "silence";
            case BEAMS -> "rayons";
            case ECLIPSE -> "eclipse";
            case GRAB3 -> "saisie3";
            case APOCALYPSE -> "apocalypse";
            case SPLIT -> "partage";
            case SUNS -> "soleils";
            case COUNTDOWN -> "compte";
            case GRAB4 -> "saisie4";
            case KNEEL -> "genou";
            case FALL -> "chute";
            case INTRO -> "intro";
            case TO2 -> "vers2";
            case TO3 -> "vers3";
            case TO4 -> "vers4";
            case JUDGMENT -> "juge" + Mth.clamp(phase, 1, 4);
            case DEATH -> "fin";
            default -> "idle" + Mth.clamp(phase, 1, 4);
        };
    }

    /** Longueur de la lame de lumiere (1 = l'epee seule). */
    static double reach(int a, double t) { return a == SPLIT && (t > 24 && t < 60 || t > 64 && t < 106) ? 7.2 : 1; }

    static boolean film(int a) { return a >= INTRO; }

    final UraniumRig rig = UraniumRig.get();
    int grabCd = 340, ultCd = 500, next, swap;
    float burn;
    boolean switched, overTold;
    ServerPlayer victim;
    Vec3 home, spot;
    List<ServerPlayer> cast = new ArrayList<>();
    final List<Bolt> bolts = new ArrayList<>();
    final List<Rotor> rotors = new ArrayList<>();

    UraniumUriel(Mob m) { super(m); }

    @Override int introId() { return INTRO; }
    @Override int phaseId() { return TO2; }
    @Override int staggerId() { return phase() <= 1 ? KNEEL : FALL; }
    @Override int deathId() { return DEATH; }
    @Override int length(int a) { return (int) rig.clips.get(clip(a, phase())).len; }
    @Override boolean untouchable() { return film(atk) || phase() == 0 || atk == ASSUMPTION && t > 16 && t < 58 || atk == GRAB2 && t > 17 && t < 70; }
    @Override int color() { return COLOR[Mth.clamp(phase(), 0, 4)]; }
    @Override float poiseFactor() { return phase() == 1 ? 0.8f : phase() == 4 ? 0.5f : 0.62f; }

    int phase() { return UraniumBosses.phase(b); }
    boolean over() { return atk == DEATH || !b.isAlive(); }
    boolean arena() { return UraniumEmpyrean.in(l); }
    Vec3 O() { return arena() ? UraniumEmpyrean.origin(Math.max(1, phase())) : home; }
    Vec3 floor(Vec3 p) { return new Vec3(p.x, O().y, p.z); }
    Vec3 at(double f, double r, double u) { return UraniumBosses.local(pos(), yaw(), f, r, u); }
    void snd(String s, double v, double p) { UraniumBosses.sound(l, pos(), s, (float) v, (float) p); }
    void fx(int k, Vec3 p, double a, double c, double d, int dur, int col) { UraniumBosses.fx(l, k, p, a, c, d, dur, col); }
    UraniumRig.Clip clip() { return rig.clips.get(clip(atk, phase())); }
    /** Point d'un os maintenant (pixels depuis son pivot). */
    Vec3 joint(String bone, double x, double y, double z) { return rig.socket(clip(), t, rig.bone(bone), x, y, z, pos(), yaw()); }
    List<ServerPlayer> here() { List<ServerPlayer> o = new ArrayList<>(); for (ServerPlayer p : l.players()) if (!p.isSpectator() && p.isAlive() && (arena() || p.distanceToSqr(b) < 60 * 60)) o.add(p); return o; }
    List<ServerPlayer> foes() { List<ServerPlayer> o = new ArrayList<>(); for (ServerPlayer p : here()) if (UraniumBosses.valid(p)) o.add(p); return o; }

    // ================================================================== boucle
    @Override
    void tick() {
        l = (ServerLevel) b.level();
        if (home == null) home = pos();
        if (UraniumBosses.aspect(b)) { // forme de Ylem
            tickBolts();
            tickRotors();
            embody();
            Vec3 v = b.getDeltaMovement();
            b.setNoGravity(true);
            b.setDeltaMovement(v.x, Mth.clamp((home.y - b.getY()) * 0.5, -1.2, 1.2), v.z);
            return;
        }
        boolean away = started ? l.getGameTime() - seenAt > 200 : phase() > 0;
        seenAt = l.getGameTime();
        if (!started) { started = true; UraniumBosses.data(b, 0, 0); }
        if (away) { giveUp(); return; }
        int ask = UraniumBosses.attack(b);
        if (ask != atk && ask != 0 && !film(atk) && phase() > 0) { // test par commande : /data merge entity ... {Dataattack:n}
            if (ask == JUDGMENT) { victim = here().isEmpty() ? null : here().getFirst(); if (victim != null) judge(); else set(0); }
            else if (film(ask)) film(ask, clip(ask, phase()), 0);
            else start(ask);
        }
        t++;
        sinceHit++;
        grabCd--;
        ultCd--;
        two = phase() >= 2;
        if (sinceHit > 110 && poise > 0) poise = Math.max(0, poise - 0.3f);
        UraniumBosses.data(b, 2, (int) poise);
        tickWaves();
        tickBolts();
        tickRotors();
        findTarget();
        b.setNoGravity(true);
        if (phase() == 0) {
            UraniumBosses.data(b, 1, 1);
            enlist();
            life(1);
            b.setHealth(b.getMaxHealth());
            b.setPersistenceRequired();
            film(INTRO, "intro", seen() ? 244 : 0);
        }
        if (lonely > 140 && !film(atk)) { giveUp(); return; }
        if (atk == 0) prowl();
        else {
            cued(false);
            if (atk != 0 && t >= length(atk)) finishAttack();
        }
        if (!film(atk)) keep();
        b.setYBodyRot(b.getYRot());
        b.setYHeadRot(b.getYRot());
        ambient();
    }

    void finishAttack() {
        if (film(atk)) { endFilm(); return; }
        end(phase() == 1 ? 14 + rnd.nextInt(14) : phase() == 2 ? 9 + rnd.nextInt(12) : phase() == 3 ? 8 + rnd.nextInt(10) : 4 + rnd.nextInt(8));
    }

    void life(int ph) {
        var a = b.getAttribute(Attributes.MAX_HEALTH);
        if (a == null) return;
        if (base <= 0) base = a.getBaseValue();
        a.setBaseValue(Math.min(1024, base * HP[ph]));
    }
    double base;

    /** Reste dans l'arene, a hauteur du sol (le vol est dans l'animation). */
    void keep() {
        Vec3 o = O(), v = b.getDeltaMovement();
        if (!arena()) return;
        double x = b.getX() - o.x, z = b.getZ() - o.z, r = Math.hypot(x, z), max = phase() == 1 ? 27 : 29;
        if (atk == ASSUMPTION && t > 14 && t < 58 || atk == GRAB2 && t > 15 && t < 70) return;
        double vy = Mth.clamp((o.y - b.getY()) * 0.5, -1.2, 1.2);
        b.setDeltaMovement(v.x, vy, v.z);
        if (r > max) b.setPos(o.x + x / r * max, b.getY(), o.z + z / r * max);
        b.fallDistance = 0;
    }

    void ambient() {
        if (film(atk) || t % 4 != 0) return;
        UraniumBosses.parts(l, UraniumBosses.dust(color(), 1.6f), pos().add(0, 3.6, 0), 2, 1.6, 0.01);
        if (phase() >= 2 && t % 40 == 0) snd("entity.ender_dragon.flap", 1.2, 0.7);
    }

    boolean seen() { for (ServerPlayer p : here()) if (!UraniumEmpyrean.kept(p).getBooleanOr(UraniumEmpyrean.SEEN, false)) return false; return true; }

    @Override
    void giveUp() {
        for (ServerPlayer p : l.players()) UraniumCinema.release(p);
        UraniumCinema.stop(l, b);
        fx(UraniumBosses.IMPLODE, pos().add(0, 3, 0), 7, 0, 0, 22, color());
        snd("block.bell.resonate", 3, 0.5);
        b.discard();
    }

    @Override
    void end(int cd) {
        super.end(cd);
        b.setNoGravity(true);
        bolts.removeIf(q -> q.life <= 0);
    }

    @Override
    void set(int a) {
        super.set(a);
        b.setNoGravity(true);
        burn = 0;
        swap = 0;
        spot = null;
    }

    // ================================================================== deplacement
    @Override
    void prowl() {
        if (target == null) { b.setDeltaMovement(b.getDeltaMovement().scale(0.6)); return; }
        double d = dist();
        int ph = phase();
        face(ph == 1 ? 12 : 18);
        double want = ph == 1 ? 4.6 : ph == 2 ? 6 : ph == 3 ? 7.5 : 5.5, sp = ph == 1 ? 0.19 : ph == 2 ? 0.30 : ph == 3 ? 0.30 : 0.38;
        if (rnd.nextInt(36) == 0) strafe = -strafe;
        Vec3 f = UraniumBosses.dir(yaw());
        double k = d > want + 1.2 ? Math.min(1, (d - want) / 3) : d < want - 1.6 ? -0.6 : 0, s = d < want + 5 ? 0.55 * strafe : 0;
        Vec3 v = new Vec3(f.x * k - f.z * s, 0, f.z * k + f.x * s).scale(sp), o = b.getDeltaMovement();
        b.setDeltaMovement(Mth.lerp(0.25, o.x, v.x), o.y, Mth.lerp(0.25, o.z, v.z));
        if (--cooldown <= 0) choose(d);
    }

    @Override
    void choose(double d) {
        int ph = phase();
        if (next != 0) { int n = next; next = 0; start(n); return; }
        if (grabCd <= 0 && d > (ph == 1 ? 3.5 : 0) && d < (ph == 1 ? 11 : ph == 4 ? 15 : 30) && !foes().isEmpty()) { grabCd = GRAB_EVERY; start(ph == 1 ? GRAB1 : ph == 2 ? GRAB2 : ph == 3 ? GRAB3 : GRAB4); return; }
        float hp = b.getHealth() / b.getMaxHealth();
        if (ultCd <= 0 && hp < 0.62f && ph != 2) { ultCd = 1200; start(ph == 1 ? ROSE : ph == 3 ? GAZE : COUNTDOWN); return; }
        boolean behind = target != null && UraniumBosses.dir(yaw()).dot(target.position().subtract(pos()).normalize()) < 0.1;
        if (ph == 1) start(d < 3.6 && (behind || rnd.nextInt(3) == 0) ? TURN : d < 8 ? pick(LITANY, 6, VESPER, 2, ANGELUS, 2, QUILLS, 2, STATIONS, 2) : pick(VESPER, 5, QUILLS, 3, STATIONS, 4, ANGELUS, 1));
        else if (ph == 2) start(d < 8 ? pick(SANCTUS, 6, TEMPEST, 2, NIMBUS, 3, CROSS, 2, ASSUMPTION, 2, LANCES, 1) : pick(ASSUMPTION, 4, LANCES, 4, NIMBUS, 3, CROSS, 2, SANCTUS, 2));
        else if (ph == 3) start(pick(ECLIPSE, 5, WHEELS, 3, SILENCE, 3, BEAMS, 3, GAZE, hp < 0.85f ? 2 : 0, LANCES, d > 9 ? 2 : 0));
        else start(d < 9 ? pick(APOCALYPSE, 6, SPLIT, 4, SUNS, 2, ECLIPSE, 3, NIMBUS, 0) : pick(SPLIT, 4, SUNS, 4, APOCALYPSE, 3, ECLIPSE, 3, LANCES, 2));
    }

    // ================================================================== outils de combat
    /** La lame touche tout ce que son segment traverse entre deux ticks. */
    void blade(int hand, int id, float dmg, double push, double lift) {
        window(id);
        UraniumRig.Clip c = clip();
        for (double k = 0; k < 1; k += 0.2) {
            double st = reach(atk, t - 1 + k);
            Vec3 g = rig.blade(c, t - 1 + k, hand, false, 1, pos(), yaw()), p = rig.blade(c, t - 1 + k, hand, true, st, pos(), yaw());
            cut(g, p, 0.45, dmg, push, lift);
        }
    }

    void cut(Vec3 a, Vec3 z, double fat, float dmg, double push, double lift) {
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(a, z).inflate(1.2))) {
            if (!UraniumBosses.valid(e) || hit.contains(e)) continue;
            AABB q = e.getBoundingBox().inflate(fat);
            if (!q.contains(a) && !q.contains(z) && q.clip(a, z).isEmpty()) continue;
            hit.add(e);
            Vec3 d = e.position().subtract(pos()).multiply(1, 0, 1).normalize();
            UraniumBosses.hurt(l, b, e, dmg * DMG, new Vec3(d.x * push, lift, d.z * push), 0);
            UraniumBosses.sound(l, e.position(), "entity.player.attack.crit", 1, 0.8f);
        }
    }

    void swing(double pitch) { snd("entity.player.attack.sweep", 2.4, pitch * 0.62); snd("item.trident.throw", 1.6, pitch * 0.7); }

    /** Trait lance (plume, lance de lumiere, epee) : vole en ligne droite, peut revenir. */
    final class Bolt {
        Vec3 p, v;
        int wait, life;
        final double r;
        final float dmg;
        final Set<Entity> done = new HashSet<>();
        Bolt(Vec3 p, Vec3 v, int wait, int life, double r, float dmg) { this.p = p; this.v = v; this.wait = wait; this.life = life; this.r = r; this.dmg = dmg; }
    }

    void quill(Vec3 p, Vec3 v, int life, float dmg, int col) {
        bolts.add(new Bolt(p, v, 0, life, 0.55, dmg));
        fx(UraniumBosses.QUILL, p, v.x, v.y, v.z, life, col);
    }

    /** Epee ou lance de lumiere : apparait, vise, puis part. */
    void spear(Vec3 p, Vec3 v, int wait, int life, float dmg, int col) {
        bolts.add(new Bolt(p, v, wait, life, 0.7, dmg));
        fx(UraniumBosses.SWORD, p, v.x * life, v.y * life, v.z * life, wait << 8 | life, col);
    }

    void tickBolts() {
        for (Iterator<Bolt> it = bolts.iterator(); it.hasNext(); ) {
            Bolt q = it.next();
            if (q.wait > 0) { q.wait--; continue; }
            Vec3 a = q.p, z = a.add(q.v);
            q.p = z;
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(a, z).inflate(1.4))) {
                if (!UraniumBosses.valid(e) || q.done.contains(e)) continue;
                AABB x = e.getBoundingBox().inflate(q.r);
                if (!x.contains(a) && !x.contains(z) && x.clip(a, z).isEmpty()) continue;
                q.done.add(e);
                Vec3 d = q.v.normalize();
                UraniumBosses.hurt(l, b, e, q.dmg * DMG, new Vec3(d.x * 0.45, 0.2, d.z * 0.45), 0);
            }
            if (--q.life <= 0) it.remove();
        }
    }

    /** Rayons qui tournent au ras du sol, autour d'un point. */
    final class Rotor {
        Vec3 c;
        double yaw, total, len, in;
        int arms, dur, t;
        float dmg;
        final java.util.Map<Entity, Integer> last = new java.util.HashMap<>();
    }

    void rotor(Vec3 c, double yaw, double total, double in, double len, int arms, int dur, float dmg) {
        Rotor r = new Rotor();
        r.c = c;
        r.yaw = yaw;
        r.total = total;
        r.len = len;
        r.in = in;
        r.arms = arms;
        r.dur = dur;
        r.dmg = dmg;
        rotors.add(r);
        fx(UraniumBosses.ROTOR, c, yaw, total, len, dur, arms << 24 | color() & 0xFFFFFF);
    }

    void tickRotors() {
        for (Iterator<Rotor> it = rotors.iterator(); it.hasNext(); ) {
            Rotor r = it.next();
            if (++r.t > r.dur || atk == 0) { it.remove(); continue; }
            double y = r.yaw + r.total * r.t / r.dur;
            for (ServerPlayer p : foes()) {
                Vec3 q = p.position().subtract(r.c);
                double d = Math.hypot(q.x, q.z);
                if (d < r.in || d > r.len || Math.abs(q.y) > 3 || r.t - r.last.getOrDefault(p, -99) < 14) continue;
                for (int i = 0; i < r.arms; i++) {
                    Vec3 f = UraniumBosses.dir((float) (y + 360.0 * i / r.arms));
                    if (q.x * f.x + q.z * f.z > 0 && Math.abs(q.x * f.z - q.z * f.x) < 0.95) {
                        r.last.put(p, r.t);
                        UraniumBosses.hurt(l, b, p, r.dmg * DMG, new Vec3(-f.z * 0.4 * Math.signum(-r.total), 0.25, f.x * 0.4 * Math.signum(-r.total)), 0);
                        break;
                    }
                }
            }
        }
    }

    /** Cercle au sol, puis colonne de lumiere. */
    void pillar(Vec3 at, double r, int delay, float dmg, double h) {
        Vec3 g = floor(at);
        fx(UraniumBosses.CIRCLE, g, r, 0, 0, delay, color());
        UraniumBosses.later(delay, () -> {
            if (!b.isAlive() || film(atk)) return;
            fx(UraniumBosses.PILLAR, g, r * 0.8, h, 0, 12, color());
            fx(UraniumBosses.SHAKE, g, 0.22, 0, 0, 7, 0);
            UraniumBosses.sound(l, g, "entity.lightning_bolt.impact", 1.1f, 1.2f + rnd.nextFloat() * 0.3f);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(g.x - r, g.y - 1, g.z - r, g.x + r, g.y + 4, g.z + r)))
                if (UraniumBosses.valid(e) && Math.hypot(e.getX() - g.x, e.getZ() - g.z) < r + 0.3) UraniumBosses.hurt(l, b, e, dmg * DMG, new Vec3(0, 0.5, 0), 0);
        });
    }

    Vec3 lead(LivingEntity e, double k) { return e.position().add(new Vec3(e.getX() - e.xo, 0, e.getZ() - e.zo).scale(k)); }

    // ================================================================== attaques
    @Override void finish() { }

    @Override
    void run() {
        switch (atk) {
            case LITANY -> litany();
            case VESPER -> vesper();
            case STATIONS -> stations();
            case ANGELUS -> angelus();
            case QUILLS -> quills();
            case ROSE -> rose();
            case TURN -> { if (t < 18) face(8); if (t == 6) fx(UraniumBosses.CIRCLE, floor(pos()), 6.4, 0, 0, 14, color()); if (t == 21 || t == 29) swing(t == 21 ? 0.8 : 0.95); if (t >= 20 && t <= 36) blade(0, 1, 18, 1.0, 0.35); if (t == 25) shake(0.4, 8); }
            case SANCTUS -> sanctus();
            case ASSUMPTION -> assumption();
            case TEMPEST -> tempest();
            case LANCES -> lances();
            case CROSS -> cross();
            case NIMBUS -> nimbus();
            case GAZE -> gaze();
            case WHEELS -> wheels();
            case SILENCE -> silence();
            case BEAMS -> beams();
            case ECLIPSE -> eclipse();
            case APOCALYPSE -> apocalypse();
            case SPLIT -> split();
            case SUNS -> suns();
            case COUNTDOWN -> countdown();
            case GRAB1, GRAB2, GRAB3, GRAB4 -> grab();
            case KNEEL, FALL -> { slow(); if (t == 18) { shake(0.7, 10); snd("item.mace.smash_ground_heavy", 2.4, 0.6); fx(UraniumBosses.RING, floor(pos()), 0.5, 7, 0.8, 12, color()); } }
            case INTRO, TO2, TO3, TO4, JUDGMENT, DEATH -> filming();
            default -> { }
        }
    }

    /** Avance prevue par l'animation : le corps suit les pas, tick par tick. through : meme si quelqu'un est devant. */
    void stride(boolean through) {
        float[] g = clip().go;
        if (t < 0 || t + 1 >= g.length) return;
        double v = g[t + 1] - g[t];
        if (Math.abs(v) < 0.004) return;
        if (!through) { step(v); return; }
        Vec3 d = UraniumBosses.dir(yaw());
        b.setDeltaMovement(d.x * v, b.getDeltaMovement().y, d.z * v);
    }

    void slow() { Vec3 v = b.getDeltaMovement(); b.setDeltaMovement(v.x * 0.6, v.y, v.z * 0.6); }

    void litany() {
        if (t < 18 || t > 32 && t < 42 || t > 56 && t < 71 || t > 82 && t < 98) face(t < 18 ? 14 : 9);
        slow();
        stride(false);
        if (t == 22) swing(1.05);
        if (t == 45) swing(1.15);
        if (t == 73) swing(0.8);
        if (t == 99) swing(1.4);
        if (t >= 22 && t <= 30) blade(0, 1, 16, 0.5, 0.2);
        if (t >= 45 && t <= 54) blade(0, 2, 16, 0.6, 0.2);
        if (t >= 73 && t <= 78) blade(0, 3, 22, 0.4, 0.35);
        if (t == 77) { Vec3 p = floor(at(6.6, 0, 0)); shock(p, 0.6, 11, 0.62, 14, color()); UraniumBosses.rocks(l, p, 2.4, 9, 16, rnd); shake(0.8, 10); snd("item.mace.smash_ground_heavy", 2.4, 0.8); snd("block.bell.use", 2, 0.5); }
        if (t >= 99 && t <= 106) blade(0, 4, 24, 1.1, 0.3);
        // trop loin : la litanie s'arrete, et parfois repart en vepres
        if ((t == 55 || t == 82) && dist() > 11) { next = rnd.nextBoolean() ? VESPER : 0; end(6); }
    }

    void vesper() {
        slow();
        stride(true);
        if (t < 26) { face(16); from = pos(); }
        if (t == 4) snd("item.trident.riptide_1", 2, 0.5);
        if (t == 14) { double len = 17; fx(UraniumBosses.LINE, floor(pos()), yaw(), len, 1.0, 14, color()); snd("block.beacon.power_select", 2.4, 1.6); }
        if (t == 27) { from = pos(); snd("item.trident.riptide_3", 3, 1.2); snd("entity.lightning_bolt.thunder", 1.4, 1.8); }
        if (t >= 28 && t <= 32) {
            Vec3 d = UraniumBosses.dir(yaw());
            window(1);
            cut(pos().add(0, 1, 0), pos().add(d.x * 5, 1.4, d.z * 5), 1.0, 22, 0.7, 0.35);
        }
        if (t == 33) {
            to = pos();
            b.setDeltaMovement(Vec3.ZERO);
            Vec3 v = to.subtract(from);
            fx(UraniumBosses.BEAM, floor(from).add(0, 0.6, 0), v.x, 0, v.z, 20 << 8 | 14, color());
            shake(0.5, 8);
        }
        if (t == 47 && from != null && to != null) {
            Vec3 v = to.subtract(from);
            int n = Math.max(3, (int) (v.length() / 2.1));
            window(2);
            for (int i = 0; i <= n; i++) {
                Vec3 p = floor(from.add(v.scale(i / (double) n)));
                fx(UraniumBosses.PILLAR, p, 1.0, 6, 0, 10, color());
                area(p, 1.7, 4, 18 * DMG, 0.3, 0.55, 0);
            }
            shake(0.6, 9);
            snd("entity.generic.explode", 2.2, 1.3);
        }
    }

    void stations() {
        slow();
        face(5);
        if (t == 16) snd("block.bell.use", 3, 0.7);
        if (t == 34 || t == 52) {
            snd("block.beacon.activate", 2.2, t == 34 ? 1.2 : 1.4);
            for (ServerPlayer p : foes()) {
                pillar(lead(p, 6), 2.3, 17, 20, 16);
                for (int i = 0; i < 3; i++) pillar(p.position().add((rnd.nextDouble() - 0.5) * 13, 0, (rnd.nextDouble() - 0.5) * 13), 2.0, 20 + i * 3, 18, 14);
            }
        }
        if (t == 71) {
            snd("block.beacon.activate", 2.6, 0.8);
            for (int i = 0; i < 8; i++) for (int k = 1; k <= 3; k++) pillar(pos().add(Math.cos(i * Math.PI / 4) * k * 5.2, 0, Math.sin(i * Math.PI / 4) * k * 5.2), 2.0, 12 + k * 6, 20, 18);
        }
    }

    void angelus() {
        slow();
        if (t < 18) face(8);
        if (t == 28) { fx(UraniumBosses.FLASH, pos(), 0.2, 0, 0, 6, 0xFFF3D0); shock(floor(pos()), 0.6, 9, 0.7, 20, color()); UraniumBosses.rocks(l, floor(pos()), 3, 12, 20, rnd); shake(0.9, 12); snd("item.mace.smash_ground_heavy", 3, 0.7); }
        int[] toll = {56, 80, 104};
        for (int i = 0; i < 3; i++) if (t == toll[i]) {
            snd("block.bell.use", 6, 0.5 + 0.08 * i);
            snd("block.bell.resonate", 3, 0.8);
            shock(floor(pos()), 1, 30, 0.62 + 0.16 * i, 18, color());
            if (i == 2) UraniumBosses.later(9, () -> { if (atk == ANGELUS) shock(floor(pos()), 1, 30, 0.94, 18, color()); });
            shake(0.5, 9);
        }
    }

    void quills() {
        slow();
        if (t < 24) face(14);
        if (t == 8) snd("entity.ender_dragon.flap", 2, 1.2);
        if (t == 26) {
            snd("entity.breeze.shoot", 3, 0.8);
            snd("entity.ender_dragon.flap", 3, 0.8);
            from = pos().add(0, 1.0, 0);
            for (int i = -5; i <= 5; i++) quill(from.add(UraniumBosses.dir(yaw() + i * 11).scale(1.6)), UraniumBosses.dir(yaw() + i * 11).scale(1.35), 17, 12, color());
            for (int i = -4; i <= 4; i++) quill(from.add(0, 0.2, 0).add(UraniumBosses.dir(yaw() + i * 13 + 6).scale(1.6)), UraniumBosses.dir(yaw() + i * 13 + 6).scale(0.95), 20, 12, color());
        }
        if (t == 50 && from != null) { // elles reviennent
            snd("item.trident.return", 3, 0.8);
            for (int i = -5; i <= 5; i++) { Vec3 d = UraniumBosses.dir(yaw() + i * 11), p = from.add(d.scale(24.5)); quill(p, pos().add(0, 1.0, 0).subtract(p).scale(1 / 13.0), 13, 12, color()); }
        }
    }

    /** Vitrail : seule la part d'or du sol est sure ; elle change de place trois fois. */
    void rose() {
        slow();
        if (t == 4 && arena()) { spot = O(); }
        if (t < 20 && arena() && spot != null) { Vec3 v = spot.subtract(pos()).multiply(1, 0, 1).scale(0.16); b.setDeltaMovement(v.x, b.getDeltaMovement().y, v.z); }
        Vec3 c = arena() ? O() : pos();
        if (t == 24 || t == 52 || t == 80) {
            int old = swap;
            do swap = rnd.nextInt(6); while (swap == old);
            int dur = t == 80 ? 22 : 24;
            for (int i = 0; i < 6; i++) fx(UraniumBosses.SECTOR, c.add(0, 0.02, 0), i * 60, i == swap ? 27 : 30, 30, dur, i == swap ? 0xFFE27A : new int[]{0xD03030, 0x3060D0, 0x9030C0}[i % 3]);
            snd("block.beacon.power_select", 3, t == 24 ? 0.8 : t == 52 ? 1.0 : 1.2);
            snd("block.amethyst_block.chime", 4, 0.7);
        }
        if (t == 48 || t == 76 || t == 102) {
            fx(UraniumBosses.FLASH, c, 0.35, 0, 0, 8, 0xFFE9C0);
            shake(0.9, 12);
            snd("block.glass.break", 4, 0.6);
            snd("entity.generic.explode", 2.6, 1.1);
            for (int i = 0; i < 6; i++) if (i != swap) for (int k = 0; k < 3; k++) { Vec3 d = UraniumBosses.dir(i * 60 + (k - 1) * 18); fx(UraniumBosses.PILLAR, c.add(d.scale(9 + 7 * k)), 2.6, 12, 0, 12, new int[]{0xFF5040, 0x5090FF, 0xC060FF}[i % 3]); }
            for (ServerPlayer p : foes()) {
                Vec3 q = p.position().subtract(c);
                double a = Math.toDegrees(Math.atan2(-q.x, q.z)), off = Math.abs(Mth.wrapDegrees(a - swap * 60));
                if (off > 31 && Math.hypot(q.x, q.z) < 31) UraniumBosses.hurt(l, b, p, 30 * DMG, new Vec3(0, 0.6, 0), 0);
            }
        }
    }

    // ------------------------------------------------------------------ phase 2
    void sanctus() {
        slow();
        if (t < 18 || t > 28 && t < 44 || t > 56 && t < 74) face(16);
        if (t >= 19 && t <= 24) step(0.95);
        if (t >= 44 && t <= 49) step(0.9);
        if (t >= 73 && t <= 78) step(0.85);
        if (t == 21 || t == 46 || t == 76) { swing(t == 76 ? 0.8 : 1.15); snd("entity.ender_dragon.flap", 2, 1.3); }
        if (t >= 21 && t <= 29) blade(0, 1, 18, 0.7, 0.25);
        if (t >= 46 && t <= 55) blade(0, 2, 18, 0.7, 0.25);
        if (t >= 75 && t <= 80) blade(0, 3, 26, 0.6, 0.4);
        if (t == 79) { Vec3 p = floor(at(5, 0, 0)); shock(p, 0.8, 14, 0.75, 16, color()); UraniumBosses.rocks(l, p, 3, 10, 16, rnd); shake(0.9, 11); snd("item.mace.smash_ground_heavy", 2.6, 0.8); }
        if (t == 24 || t == 50) for (int i = -1; i <= 1; i++) quill(at(2, 0, 1.0), UraniumBosses.dir(yaw() + i * 24).scale(1.2), 18, 12, color());
    }

    void assumption() {
        if (t < 14) { slow(); face(12); }
        if (t == 8) snd("entity.ender_dragon.growl", 1.6, 1.6);
        if (t >= 14 && t < 26) b.setDeltaMovement(0, 3.0, 0);
        if (t == 15) { shock(floor(pos()), 0.6, 8, 0.7, 12, color()); snd("entity.ender_dragon.flap", 3, 0.6); shake(0.6, 9); }
        if (t >= 26 && t < 50) {
            b.setDeltaMovement(Vec3.ZERO);
            LivingEntity g = target;
            Vec3 w = g == null ? O() : floor(lead(g, 5));
            spot = spot == null ? w : spot.add(w.subtract(spot).scale(0.30));
            b.setPos(spot.x, O().y + 34, spot.z);
            if (t % 3 == 0) fx(UraniumBosses.CIRCLE, spot, 4.6, 0, 0, 5, color());
            if (t == 46) { fx(UraniumBosses.CIRCLE, spot, 5.2, 0, 0, 12, 0xFF6040); snd("item.trident.thunder", 2, 1.4); UraniumBosses.sound(l, spot, "entity.phantom.swoop", 4, 0.5f); }
        }
        if (t >= 50 && t < 58 && spot != null) { b.setDeltaMovement(Vec3.ZERO); b.setPos(spot.x, O().y + 34 * (1 - Math.pow((t - 49) / 9.0, 1.4)), spot.z); }
        if (t == 58 && spot != null) {
            b.setPos(spot.x, O().y, spot.z);
            window(1);
            area(spot, 5.0, 5, 32 * DMG, 0.9, 0.6, 0);
            shock(spot, 4, 20, 0.85, 18, color());
            fx(UraniumBosses.PILLAR, spot, 2.4, 34, 0, 14, 0xFFFFFF);
            fx(UraniumBosses.FLASH, spot, 0.35, 0, 0, 8, 0xFFFFFF);
            UraniumBosses.rocks(l, spot, 4.4, 16, 24, rnd);
            shake(1.3, 16);
            snd("item.mace.smash_ground_heavy", 4, 0.5);
            snd("entity.generic.explode", 3, 0.7);
            for (int i = 0; i < 12; i++) quill(spot.add(0, 1, 0), UraniumBosses.dir(i * 30).scale(0.9), 24, 12, color());
        }
    }

    void tempest() {
        slow();
        face(6);
        int[] beat = {22, 41, 60, 80};
        for (int i = 0; i < 4; i++) {
            if (t == beat[i] - 8) for (int k = 0; k < 7; k++) fx(UraniumBosses.LINE, floor(pos()), yaw() + (k - 3) * 26 + (i % 2) * 13, 26, 0.5, 8, color());
            if (t == beat[i]) {
                snd("entity.ender_dragon.flap", 4, 0.55);
                snd("entity.breeze.wind_burst", 3, 0.8);
                shake(0.4, 8);
                fx(UraniumBosses.RING, floor(pos()), 1, 22, 2.2, 14, 0xE8F2FF);
                for (int k = 0; k < 7; k++) quill(at(1.4, 0, 1.0), UraniumBosses.dir((float) (yaw() + (k - 3) * 26 + (i % 2) * 13)).scale(1.7), 16, 14, color());
                for (ServerPlayer p : foes()) {
                    Vec3 d = p.position().subtract(pos()).multiply(1, 0, 1);
                    if (d.length() > 24) continue;
                    d = d.normalize();
                    p.setDeltaMovement(p.getDeltaMovement().add(d.x * 1.0, 0.22, d.z * 1.0));
                    p.hurtMarked = true;
                }
            }
        }
    }

    void lances() {
        slow();
        face(10);
        if (t == 12) snd("block.portal.trigger", 1.6, 1.8);
        for (int i = 0; i < 8; i++) if (t == 20 + i * 8 && target != null) {
            double a = (i % 2 == 0 ? 1 : -1) * (1.6 + (i / 2) * 1.5);
            Vec3 p = at(-1.6, a, 5.4 + (i / 2) * 0.9), g = lead(target, 7).add(0, 0.9, 0);
            Vec3 v = g.subtract(p);
            double n = v.length();
            v = v.scale(3.4 / n);
            fx(UraniumBosses.IMPLODE, p, 1.6, 0, 0, 13, color());
            spear(p, v, 14, (int) Math.ceil(n / 3.4) + 3, 18, color());
            UraniumBosses.sound(l, p, "block.amethyst_block.chime", 3, 0.8f + i * 0.08f);
            Vec3 at = floor(g);
            UraniumBosses.later(14 + (int) (n / 3.4), () -> { fx(UraniumBosses.RING, at, 0.3, 2.6, 0.6, 7, color()); UraniumBosses.sound(l, at, "item.trident.hit_ground", 2, 0.7f); });
        }
    }

    void cross() {
        slow();
        if (arena()) { Vec3 v = O().subtract(pos()).multiply(1, 0, 1).scale(t < 30 ? 0.12 : 0); if (t < 30) b.setDeltaMovement(v.x, b.getDeltaMovement().y, v.z); }
        if (t == 12) for (int i = 0; i < 4; i++) fx(UraniumBosses.LINE, floor(O()), yaw() + 90 * i, 30, 0.6, 22, color());
        if (t == 34) { rotor(floor(pos()).add(0, 0.9, 0), yaw(), 105 * strafe, 1.5, 30, 4, 54, 15); snd("block.beacon.activate", 4, 0.7); shake(0.5, 10); }
        if (t == 90) { rotor(floor(pos()).add(0, 0.9, 0), yaw() + 105 * strafe, -190 * strafe, 1.5, 30, 4, 50, 15); snd("block.beacon.activate", 4, 1.0); }
        if (t == 100 || t == 124) shock(floor(pos()), 1, 28, 0.7, 14, color());
        if (t == 146) { snd("item.mace.smash_ground_heavy", 2.6, 0.9); window(1); area(at(4, 0, 0), 4, 4, 22 * DMG, 0.9, 0.4, 0); shake(0.7, 9); }
    }

    /** L'aureole lancee : part, tourne au bout, revient par le cote. */
    void nimbus() {
        slow();
        if (t < 24) face(14);
        if (t == 14) snd("item.trident.return", 3, 0.6);
        if (t == 27) { from = pos().add(0, 1.1, 0); to = from.add(UraniumBosses.dir(yaw()).scale(19)); snd("item.trident.throw", 3, 0.6); snd("block.amethyst_block.resonate", 3, 1.2); }
        if (t >= 27 && t < 68 && from != null) {
            double k = t < 46 ? 1 - Math.pow(1 - (t - 27) / 19.0, 2) : t < 52 ? 1 : 1 - Math.pow((t - 52) / 16.0, 1.6), side = t < 52 ? 0 : Math.sin(Math.PI * (t - 52) / 16.0) * 6 * strafe;
            Vec3 d = to.subtract(from), n = new Vec3(-d.z, 0, d.x).normalize(), p = from.add(d.scale(k)).add(n.scale(side));
            if (t == 46) window(2);
            else if (t == 27) window(1);
            fx(UraniumBosses.HALO, p, spot == null ? 0 : p.x - spot.x, spot == null ? 0 : p.y - spot.y, spot == null ? 0 : p.z - spot.z, 2, color());
            spot = p;
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(2.4, 1.0, 2.4)))
                if (UraniumBosses.valid(e) && !hit.contains(e)) { hit.add(e); UraniumBosses.hurt(l, b, e, 20 * DMG, new Vec3(n.x * 0.5, 0.3, n.z * 0.5), 0); }
            if (t % 5 == 0) UraniumBosses.sound(l, p, "entity.player.attack.sweep", 1.4f, 1.6f);
        }
    }

    // ------------------------------------------------------------------ phase 3
    void gaze() {
        slow();
        if (t == 6) { fx(UraniumBosses.TITLE, pos(), 30, 0, 0, 60, 0xF0C8FF); snd("entity.warden.sonic_charge", 3, 0.7); }
        if (t == 39) { fx(UraniumBosses.FLASH, pos(), 0.4, 0, 0, 8, 0xE0A0FF); fx(UraniumBosses.RAYS, joint("head", 0, 6, 0), 9, 0, 0, 56, color()); snd("entity.elder_guardian.curse", 4, 0.6); shake(0.6, 50); }
        if (t >= 42 && t < 98 && t % 7 == 0) {
            Vec3 e = joint("head", 0, 6, 0);
            for (ServerPlayer p : foes()) if (p.getLookAngle().dot(e.subtract(p.getEyePosition()).normalize()) > 0.30 && p.hasLineOfSight(b)) {
                UraniumBosses.hurt(l, b, p, 9 * DMG, Vec3.ZERO, 0);
                p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 60, 0, false, false));
                Vec3 v = p.getEyePosition().subtract(e);
                fx(UraniumBosses.BEAM, e, v.x, v.y, v.z, 8 << 8 | 6, 0xFF90F0);
                UraniumBosses.sound(l, p.position(), "entity.guardian.attack", 1.5f, 1.4f);
            }
        }
        if (t == 60 || t == 80) for (ServerPlayer p : foes()) pillar(lead(p, 4), 2.4, 18, 18, 14); // on ne regarde pas, mais il faut bouger
    }

    void wheels() {
        slow();
        face(6);
        for (int i = 0; i < 3; i++) {
            int a = 26 + i * 26;
            if (t == a) {
                shock(floor(pos()), 1, 32, 0.72, 18, color());
                snd("item.mace.smash_ground_heavy", 3, 0.7);
                snd("block.bell.use", 3, 0.5);
                shake(0.6, 9);
            }
            if (t == a + 8) shock(floor(pos()), 1, 32, 0.80, 18, 0xFFB0F0);
            if (i == 2 && t == a + 15) shock(floor(pos()), 1, 32, 0.90, 18, color());
        }
    }

    /** Le temps s'arrete : dix epees entourent chaque joueur, une ouverture. */
    void silence() {
        slow();
        if (t < 20) face(10);
        if (t == 20) {
            snd("block.beacon.deactivate", 4, 0.5);
            snd("block.bell.use", 5, 0.4);
            for (ServerPlayer p : foes()) UraniumBosses.toPlayer(p, UraniumBosses.STOP, p.position(), 0, 0, 0, 40, 0);
            next2 = l.getGameTime() + 40;
            frozen.clear();
            for (ServerPlayer p : foes()) frozen.add(new Object[]{p, p.position()});
        }
        if (t > 20 && t <= 60) for (Object[] f : frozen) { ServerPlayer p = (ServerPlayer) f[0]; Vec3 q = (Vec3) f[1]; p.setDeltaMovement(Vec3.ZERO); p.fallDistance = 0; if (p.position().distanceToSqr(q) > 0.3) p.teleportTo(q.x, q.y, q.z); }
        if (t >= 26 && t < 58 && (t - 26) % 3 == 0) {
            int i = (t - 26) / 3;
            for (Object[] f : frozen) {
                Vec3 q = ((Vec3) f[1]);
                double gap = hash(q), a = gap + Math.toRadians(40 + i * 28);
                Vec3 p = q.add(Math.cos(a) * 6.5, 1.0, Math.sin(a) * 6.5), v = q.add(0, 0.8, 0).subtract(p);
                spear(p, v.scale(1 / 5.0), 90 - t, 9, 17, color());
                UraniumBosses.sound(l, p, "block.amethyst_block.chime", 2.4f, 0.7f + i * 0.09f);
            }
        }
        if (t == 60) { snd("block.beacon.activate", 4, 1.4); fx(UraniumBosses.FLASH, pos(), 0.25, 0, 0, 6, 0xE8D0FF); }
        if (t == 90) { snd("item.trident.throw", 4, 0.8); snd("entity.lightning_bolt.thunder", 1.5, 1.7); }
    }
    long next2;
    final List<Object[]> frozen = new ArrayList<>();
    static double hash(Vec3 p) { return UraniumEmpyrean.hash((int) (p.x * 31), (int) (p.z * 17), 5) * 6.283; }

    void beams() {
        slow();
        if (arena() && t < 34) { Vec3 v = O().subtract(pos()).multiply(1, 0, 1).scale(0.12); b.setDeltaMovement(v.x, b.getDeltaMovement().y, v.z); }
        if (t == 18) for (int i = 0; i < 5; i++) fx(UraniumBosses.LINE, floor(O()), yaw() + 72 * i, 30, 0.5, 18, color());
        if (t == 36) { rotor(floor(pos()).add(0, 0.9, 0), yaw(), 80 * strafe, 2, 31, 5, 34, 16); snd("entity.warden.sonic_boom", 3, 1.5); shake(0.6, 60); }
        if (t == 71) { rotor(floor(pos()).add(0, 0.9, 0), yaw() + 80 * strafe, -120 * strafe, 2, 31, 5, 36, 16); snd("entity.warden.sonic_boom", 3, 1.8); }
        if (t > 36 && t < 104 && t % 12 == 0) for (ServerPlayer p : foes()) pillar(lead(p, 5), 1.9, 16, 16, 12);
    }

    void eclipse() {
        slow();
        int[] cut = {16, 36, 56, 80};
        int ph = phase();
        for (int i = 0; i < 4; i++) {
            int c = cut[i];
            if (t == c - 9 && target != null) {
                Vec3 old = pos();
                fx(UraniumBosses.IMPLODE, old.add(0, 3, 0), 4, 0, 0, 8, color());
                double a = i == 3 ? Math.toRadians(-target.getYRot()) : rnd.nextDouble() * 6.283, d = i == 3 ? 6 : 4.6;
                Vec3 q = floor(target.position()).add(Math.sin(a) * d, 0, Math.cos(a) * d), o = O();
                double r = Math.hypot(q.x - o.x, q.z - o.z);
                if (arena() && r > 27) q = new Vec3(o.x + (q.x - o.x) / r * 27, q.y, o.z + (q.z - o.z) / r * 27);
                b.teleportTo(q.x, q.y, q.z);
                face(360);
                fx(UraniumBosses.SPHERE, q.add(0, 3, 0), 3.4, 0.4, 0, 8, color());
                UraniumBosses.sound(l, q, "entity.enderman.teleport", 3, 0.6f + 0.1f * i);
                UraniumBosses.sound(l, q, "block.amethyst_block.chime", 3, 1.4f);
            }
            if (t > c - 8 && t < c - 1) face(16);
            if (t == c) swing(i == 3 ? 0.8 : 1.2);
            if (t >= c - 1 && t <= c + 3) step(0.8);
            if (t >= c - 1 && t <= c + 7) blade(0, i + 1, i == 3 ? 26 : 19, 0.6, 0.25);
            if (i == 3 && t == c + 3) { Vec3 p = floor(at(5, 0, 0)); shock(p, 0.8, 16, 0.8, 16, color()); shake(0.9, 10); snd("item.mace.smash_ground_heavy", 2.6, 0.7); UraniumBosses.rocks(l, p, 3, 10, 16, rnd); }
        }
        if (ph == 4 && (t == 20 || t == 40 || t == 60)) for (int k = -1; k <= 1; k++) quill(at(2, 0, 1), UraniumBosses.dir(yaw() + k * 20).scale(1.5), 16, 13, color());
    }

    // ------------------------------------------------------------------ phase 4
    void apocalypse() {
        slow();
        if (t < 13 || t > 26 && t < 43 || t > 82 && t < 105) face(18);
        if (t >= 12 && t <= 21) step(0.75);
        if (t >= 43 && t <= 47) step(1.2);
        if (t >= 66 && t <= 80) step(0.55);
        if (t >= 105 && t <= 110) step(1.2);
        if (t == 14 || t == 19 || t == 45 || t == 68 || t == 75 || t == 107) swing(t == 107 ? 0.75 : 1.1);
        if (t >= 14 && t <= 22) blade(0, 1, 18, 0.4, 0.2);
        if (t >= 19 && t <= 27) blade(1, 2, 18, 0.5, 0.2);
        if (t >= 44 && t <= 52) { blade(0, 3, 24, 0.9, 0.3); blade(1, 3, 24, 0.9, 0.3); }
        if (t >= 66 && t <= 82) { int w = t < 74 ? 4 : 5; blade(0, w, 20, 0.8, 0.35); blade(1, w, 20, 0.8, 0.35); }
        if (t == 48) for (int i = -2; i <= 2; i++) quill(at(2, 0, 1), UraniumBosses.dir(yaw() + i * 14).scale(1.6), 16, 14, color());
        if (t == 72) shock(floor(pos()), 1, 20, 0.85, 16, color());
        if (t >= 107 && t <= 115) { blade(0, 6, 28, 1.0, 0.45); blade(1, 6, 28, 1.0, 0.45); }
        if (t == 94) for (int i = -1; i <= 1; i += 2) fx(UraniumBosses.LINE, floor(at(0, 0, 0)), yaw() + i * 16, 30, 1.1, 15, 0xFF6030);
        if (t == 110) { // croix de lumiere qui file au sol
            shake(1.1, 13);
            snd("entity.generic.explode", 3, 0.8);
            fx(UraniumBosses.FLASH, pos(), 0.3, 0, 0, 7, 0xFFE0A0);
            for (int s = -1; s <= 1; s += 2) {
                float y = yaw() + s * 16;
                Vec3 o = floor(pos()), d = UraniumBosses.dir(y);
                Set<Entity> done = new HashSet<>();
                for (int i = 1; i <= 14; i++) {
                    Vec3 p = o.add(d.scale(2 + i * 2.0));
                    UraniumBosses.later(1 + i / 2, () -> {
                        fx(UraniumBosses.PILLAR, p, 1.1, 7, 0, 9, color());
                        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(1.7, 3, 1.7))) if (UraniumBosses.valid(e) && done.add(e)) UraniumBosses.hurt(l, b, e, 24 * DMG, new Vec3(d.x * 0.5, 0.5, d.z * 0.5), 0);
                    });
                }
            }
        }
    }

    void split() {
        slow();
        if (t < 36) face(t < 28 ? 12 : 3);
        if (t == 16) { fx(UraniumBosses.LINE, floor(pos()), yaw(), 42, 1.8, 27, 0xFF6030); snd("block.beacon.activate", 4, 0.5); snd("entity.warden.sonic_charge", 3, 1.3); }
        if (t == 42) swing(0.5);
        if (t >= 43 && t <= 49) blade(0, 1, 38, 0.3, 0.5);
        if (t == 46) {
            window(2);
            Vec3 d = UraniumBosses.dir(yaw()), a = floor(pos()).add(d.scale(3)).add(0, 0.8, 0);
            hit.clear();
            cut(a, a.add(d.scale(38)), 1.5, 38, 0.2, 0.7);
            for (int i = 0; i < 13; i++) fx(UraniumBosses.PILLAR, floor(pos()).add(d.scale(4 + i * 3)), 1.5, 9 + rnd.nextInt(6), 0, 14, color());
            fx(UraniumBosses.FLASH, pos(), 0.45, 0, 0, 8, 0xFFE8C0);
            shake(1.6, 18);
            snd("entity.generic.explode", 4, 0.5);
            snd("entity.lightning_bolt.thunder", 3, 0.7);
        }
        // tour d'horizon : il faut sauter
        if (t > 56 && t < 84) face(8);
        if (t == 64) { fx(UraniumBosses.SECTOR, floor(pos()).add(0, 0.03, 0), yaw(), 130, 34, 28, 0xFF6030); snd("block.beacon.power_select", 4, 0.6); }
        if (t == 90) swing(0.55);
        if (t == 93) {
            snd("entity.generic.explode", 3, 0.9);
            shake(1.0, 12);
            fx(UraniumBosses.RING, floor(pos()), 2, 36, 1.0, 8, color());
            for (ServerPlayer p : foes()) {
                Vec3 q = p.position().subtract(pos());
                double a = Math.abs(Mth.wrapDegrees(Math.toDegrees(Math.atan2(-q.x, q.z)) - yaw()));
                if (a < 131 && Math.hypot(q.x, q.z) < 35 && (p.onGround() || p.getY() < O().y + 0.55)) UraniumBosses.hurt(l, b, p, 32 * DMG, new Vec3(q.x, 0, q.z).normalize().scale(0.8).add(0, 0.4, 0), 0);
            }
        }
    }

    void suns() {
        slow();
        if (t == 14) { snd("block.beacon.ambient", 4, 0.6); snd("entity.blaze.ambient", 3, 0.5); }
        if (t >= 24 && t <= 112 && t % 6 == 0) {
            Vec3 o = O();
            List<ServerPlayer> f = foes();
            Vec3 g = t % 12 == 0 && !f.isEmpty() ? lead(f.get(rnd.nextInt(f.size())), 9) : o.add((rnd.nextDouble() - 0.5) * 50, 0, (rnd.nextDouble() - 0.5) * 50);
            Vec3 p = floor(g), s = p.add(0, 30, 0);
            fx(UraniumBosses.CIRCLE, p, 3.4, 0, 0, 26, 0xFF7030);
            fx(UraniumBosses.QUILL, s, 0, -30 / 26.0, 0, 26, 0xFFC060);
            fx(UraniumBosses.SPHERE, s, 0.2, 1.8, 0, 6, 0xFFD890);
            UraniumBosses.later(26, () -> {
                fx(UraniumBosses.SPHERE, p.add(0, 0.5, 0), 0.6, 4.2, 0, 11, 0xFFB060);
                fx(UraniumBosses.SHAKE, p, 0.35, 0, 0, 8, 0);
                UraniumBosses.sound(l, p, "entity.generic.explode", 1.8f, 1.2f);
                if (b.isAlive() && !film(atk)) for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(3.6))) if (UraniumBosses.valid(e) && e.position().distanceTo(p) < 3.7) { UraniumBosses.hurt(l, b, e, 24 * DMG, e.position().subtract(p).normalize().scale(0.6).add(0, 0.4, 0), 0); e.igniteForSeconds(4); }
            });
        }
        if (t == 126) { shock(floor(pos()), 1, 34, 0.95, 20, color()); shake(0.9, 12); snd("item.mace.smash_ground_heavy", 3, 0.6); }
    }

    /** Dix secondes. Il faut le frapper assez fort pour briser le compte, sinon c'est Trinity. */
    void countdown() {
        slow();
        if (arena() && t < 34) { Vec3 v = O().subtract(pos()).multiply(1, 0, 1).scale(0.14); b.setDeltaMovement(v.x, b.getDeltaMovement().y, v.z); }
        if (t == 6) { fx(UraniumBosses.TITLE, pos(), 31, 0, 0, 60, 0xFFD8A0); fx(UraniumBosses.IMPLODE, pos().add(0, 5, 0), 26, 0, 0, 205, color()); }
        if (t >= 20 && t <= 220 && (t - 20) % 20 == 0) {
            int n = 10 - (t - 20) / 20;
            fx(UraniumBosses.COUNT, pos(), n, 0, 0, 20, 0xFFE0B0);
            snd("block.note_block.hat", 4, 0.5);
            snd("entity.warden.heartbeat", 4, 0.7 + (10 - n) * 0.06);
            shake(0.12 * (11 - n) * 0.5, 9);
        }
        if (t > 40 && t < 205 && t % 26 == 0) { shock(floor(pos()), 2, 26, 0.55 + t * 0.0016, 14, color()); }
        if (burn >= 62 * (1 + 0.45 * (Math.max(1, here().size()) - 1)) && t < 214) {
            fx(UraniumBosses.COUNT, pos(), -1, 0, 0, 34, 0xFFFFFF);
            if (UraniumBosses.aspect(b)) set(FALL); else breakPosture();
            return;
        }
        if (t == 220) {
            Vec3 c = floor(pos());
            fx(UraniumBosses.FLASH, c, 1, 0, 0, 40, 0xFFFFFF);
            fx(UraniumBosses.SPHERE, c.add(0, 4, 0), 1, 46, 0, 26, 0xFFD890);
            fx(UraniumBosses.RING, c, 1, 46, 7, 24, 0xFFFFFF);
            shake(2.4, 40);
            snd("entity.generic.explode", 8, 0.4);
            snd("entity.lightning_bolt.thunder", 6, 0.5);
            for (ServerPlayer p : foes()) { Vec3 q = p.position().subtract(c).normalize(); UraniumBosses.hurt(l, b, p, (UraniumBosses.aspect(b) ? 48 : 90) * DMG, new Vec3(q.x * 1.6, 0.9, q.z * 1.6), 0); p.igniteForSeconds(6); }
        }
    }

    @Override
    float incoming(float amount, Entity src) {
        float e = super.incoming(amount, src);
        if (atk == COUNTDOWN) burn += e * UraniumSquad.TOUGH[squad]; // la resistance ne compte pas ici : on doit pouvoir le casser a temps
        return e;
    }

    // ------------------------------------------------------------------ les prises : une par forme, chacune s'esquive autrement
    /** Signal commun aux quatre : ni ce son, ni cette lumiere dans la main, nulle part ailleurs dans le combat. */
    void omen(int dur) {
        snd("block.bell.resonate", 6, 1.6);
        snd("entity.elder_guardian.curse", 2, 1.7);
        fx(UraniumBosses.HAND, pos(), b.getId(), 0, 0, dur, 0xFFFFFF);
    }

    void grab() {
        switch (atk) {
            case GRAB1 -> palm();
            case GRAB2 -> raptor();
            case GRAB3 -> noose();
            default -> embrace();
        }
        if (victim != null && atk != JUDGMENT) judge();
    }

    void miss() { if (victim == null) snd("entity.player.attack.nodamage", 2, 0.5); }

    /** Forme 1 : il montre sa paume, l'arme derriere la hanche, puis se fend de dix blocs. On l'evite de cote. */
    void palm() {
        slow();
        if (t < 37) face(t < 28 ? 14 : 6);
        stride(true);
        if (t == 4) omen(46);
        if (t == 22) fx(UraniumBosses.LINE, floor(pos()), yaw(), 13, 1.2, 14, 0xFFFFFF);
        if (t == 36) { fx(UraniumBosses.LINE, floor(pos()), yaw(), 12, 1.2, 8, 0xFF6040); snd("item.trident.riptide_1", 3, 0.6); }
        if (t == 42) { snd("entity.breeze.shoot", 4, 0.5); snd("item.trident.riptide_2", 3, 0.7); }
        if (t >= 43 && t <= 51 && victim == null) {
            // tout ce que le corps et le bras ont balaye depuis le tick d'avant : quelqu'un de tres pres est pris aussi
            Vec3 h = joint("haL", 0, -6, 0), a = new Vec3(b.xo, 0, b.zo), z = new Vec3(h.x, 0, h.z), d = z.subtract(a);
            for (ServerPlayer p : foes()) {
                Vec3 q = new Vec3(p.getX(), 0, p.getZ());
                double k = Mth.clamp(q.subtract(a).dot(d) / Math.max(1e-6, d.lengthSqr()), 0, 1);
                if (p.getY() > O().y + 2.4 || q.distanceTo(a.add(d.scale(k))) > 1.25) continue;
                victim = p;
                break;
            }
        }
        if (t == 53) miss();
    }

    /** Forme 2 : il s'envole, un cercle suit sa proie, puis il fond dessus. On sort du cercle quand il rougit. */
    void raptor() {
        if (t < 15) { slow(); face(12); }
        if (t == 4) omen(66);
        if (t == 17) { snd("entity.ender_dragon.flap", 3, 0.6); shock(floor(pos()), 0.6, 7, 0.5, 8, color()); shake(0.5, 8); }
        if (t >= 16 && t < 28) b.setDeltaMovement(0, 2.1, 0);
        if (t >= 28 && t < 62) {
            b.setDeltaMovement(Vec3.ZERO);
            Vec3 w = target == null ? O() : floor(lead(target, 3));
            if (spot == null) spot = w;
            else if (t < 56) spot = spot.add(w.subtract(spot).scale(0.24));
            if (target != null) face(20);
            b.setPos(spot.x, O().y + 24, spot.z);
            if (t < 56 && t % 3 == 1) fx(UraniumBosses.CIRCLE, spot, 2.8, 0, 0, 5, 0xFFFFFF);
            if (t % 11 == 0) snd("entity.ender_dragon.flap", 2, 0.9);
            if (t == 56) { fx(UraniumBosses.CIRCLE, spot, 2.8, 0, 0, 15, 0xFF6040); UraniumBosses.sound(l, spot, "entity.phantom.swoop", 4, 0.5f); snd("item.trident.thunder", 2, 1.4); }
        }
        if (t >= 62 && t < 70 && spot != null) { b.setDeltaMovement(Vec3.ZERO); b.setPos(spot.x, O().y + 24 * (1 - Math.pow((t - 61) / 9.0, 1.5)), spot.z); }
        if (t == 70 && spot != null) {
            b.setPos(spot.x, O().y, spot.z);
            UraniumBosses.rocks(l, spot, 2.6, 10, 18, rnd);
            shake(1.0, 12);
            snd("item.mace.smash_ground_heavy", 3.4, 0.6);
        }
        if (t >= 70 && t <= 72 && spot != null && victim == null) for (ServerPlayer p : foes()) if (Math.hypot(p.getX() - spot.x, p.getZ() - spot.z) < 2.7 && p.getY() < O().y + 3) { victim = p; break; }
        if (t == 73 && victim == null && spot != null) { miss(); shock(spot, 2.5, 11, 0.6, 14, color()); }
        if (t > 73) slow();
    }

    /** Forme 3 : un anneau de lumiere se referme sur le joueur, ou qu'il soit. Il cesse de le suivre juste avant la fin : c'est la qu'il faut sortir. */
    void noose() {
        slow();
        face(8);
        if (t == 4) omen(56);
        if (t >= 12 && t < 62) {
            Vec3 w = target == null ? O() : floor(target.position());
            if (spot == null) spot = w;
            else if (t < 48) spot = spot.add(w.subtract(spot).scale(0.30));
            double u = (t - 12) / 50.0, r = 7.5 - 5.5 * u * u;
            if (t % 2 == 0) fx(UraniumBosses.CIRCLE, spot, r, 0, 0, 4, t < 48 ? 0xFFFFFF : 0xFF6040);
            if (t == 48) { fx(UraniumBosses.IMPLODE, spot.add(0, 1.2, 0), 5, 0, 0, 14, 0xE0A0FF); UraniumBosses.sound(l, spot, "block.beacon.power_select", 4, 0.6f); }
            if (t % 10 == 2) UraniumBosses.sound(l, spot, "block.bell.use", 2.2f, 0.7f + 0.012f * t);
        }
        if (t == 62 && spot != null) {
            fx(UraniumBosses.RING, spot, 2.0, 0.3, 2.4, 8, 0xE0A0FF);
            fx(UraniumBosses.PILLAR, spot, 1.6, 14, 0, 12, 0xE0A0FF);
            shake(0.7, 10);
            UraniumBosses.sound(l, spot, "entity.warden.sonic_boom", 2.4f, 1.5f);
            for (ServerPlayer p : foes()) if (Math.hypot(p.getX() - spot.x, p.getZ() - spot.z) < 2.15 && p.getY() < O().y + 5) { victim = p; break; }
            miss();
        }
    }

    /** Forme 4 : les six ailes s'ouvrent et aspirent (le souffle est cote client, UraniumRigClient.inhale), puis se referment. On court loin de lui. */
    void embrace() {
        slow();
        if (t < 66) face(5);
        if (t == 4) omen(68);
        if (t == 20) { fx(UraniumBosses.CIRCLE, floor(pos()), 5.0, 0, 0, 54, 0xFF6040); snd("entity.breeze.inhale", 5, 0.5); }
        if (t >= 24 && t < 72 && t % 8 == 0) { fx(UraniumBosses.RING, floor(pos()), 17, 3, 0.7, 12, 0xFFB060); fx(UraniumBosses.IMPLODE, pos().add(0, 3, 0), 15, 0, 0, 14, 0xFFC070); snd("entity.breeze.inhale", 4, 0.5 + 0.008 * t); }
        if (t == 40 || t == 58) snd("entity.ender_dragon.flap", 3, 0.5);
        if (t == 72) snd("entity.ender_dragon.flap", 5, 0.7);
        if (t >= 74 && t <= 77 && victim == null) for (ServerPlayer p : foes()) if (Math.hypot(p.getX() - b.getX(), p.getZ() - b.getZ()) < 4.7 && p.getY() < O().y + 7) { victim = p; break; }
        if (t == 74) { shake(0.8, 10); snd("item.mace.smash_ground_heavy", 2.6, 0.9); }
        if (t == 78) miss();
    }

    void judge() {
        grabCd = GRAB_EVERY;
        snd("block.bell.use", 6, 0.35);
        fx(UraniumBosses.FLASH, victim.position(), 0.8, 0, 0, 10, 0xFFF6DC);
        cast = new ArrayList<>(List.of(victim));
        film(JUDGMENT, clip(JUDGMENT, phase()), 0);
    }

    static DamageSource sentence(ServerLevel l, Mob b) {
        return new DamageSource(l.damageSources().genericKill().typeHolder(), b) {
            @Override public Component getLocalizedDeathMessage(LivingEntity v) { return Component.literal(v.getDisplayName().getString() + " was judged by Uriel, the First Light"); }
        };
    }

    // ================================================================== cinematiques
    void film(int id, String name, int from) {
        set(id);
        rotors.clear();
        bolts.clear();
        waves.clear();
        switched = false;
        t = from;
        if (id != JUDGMENT) { cast = here(); victim = null; }
        Vec3 o = O(), mark = mark(id);
        b.setDeltaMovement(Vec3.ZERO);
        b.setYRot(0);
        b.teleportTo(o.x + mark.x, o.y + mark.y, o.z + mark.z);
        double[] m = player(id);
        for (int i = 0; i < cast.size(); i++) UraniumCinema.hold(cast.get(i), o.add(m[0], 0.05, m[1]).add(UraniumCinema.spread(i)), 180, length(id) - from + 4, false);
        if (arena()) UraniumCinema.play(l, b, name, from, cast, Math.max(1, phase()));
        UraniumCinema.SKIP.clear();
    }

    static Vec3 mark(int id) { return switch (id) { case INTRO -> new Vec3(0, 0, -13); case TO2, TO3 -> new Vec3(0, 0, -4); case TO4, DEATH -> new Vec3(0, 0, -6); default -> Vec3.ZERO; }; }
    /** Ou attendent les joueurs (x, z). */
    static double[] player(int id) { return switch (id) { case INTRO -> new double[]{1.2, 23}; case TO2 -> new double[]{1.0, 13}; case TO3 -> new double[]{-1.0, 13}; case TO4 -> new double[]{0.8, 14}; case DEATH -> new double[]{0, 10}; default -> new double[]{0, 3}; }; }

    void filming() {
        b.setDeltaMovement(Vec3.ZERO);
        b.setYRot(0);
        sounds();
        if (atk == JUDGMENT) { judgment(); return; }
        // passer : tous les acteurs doivent le demander
        if (atk != DEATH && t % 5 == 0 && !cast.isEmpty()) {
            boolean all = true;
            for (ServerPlayer p : cast) if (!p.isRemoved() && p.level() == l) all &= UraniumCinema.SKIP.getOrDefault(p.getUUID(), 0L) + 200 > l.getGameTime();
            if (all) { if (!switched) change(); endFilm(); return; }
        }
        if (!switched && (atk == TO2 && t >= 197 || atk == TO3 && t >= 105 || atk == TO4 && t >= 108)) change();
        if (switched && atk != DEATH) { float k = Mth.clamp((t - (length(atk) - 60)) / 50f, 0, 1); b.setHealth(Math.max(1, b.getMaxHealth() * k)); }
    }

    /** Passage au lieu suivant, derriere un ecran blanc ou noir. */
    void change() {
        switched = true;
        int n = atk == TO2 ? 2 : atk == TO3 ? 3 : atk == TO4 ? 4 : 0;
        if (n == 0) return;
        UraniumBosses.data(b, 1, n);
        life(n);
        b.setHealth(1);
        poise = 0;
        Vec3 o = O(), k = mark(atk);
        double[] m = player(atk);
        if (!arena()) return;
        b.teleportTo(o.x + k.x, o.y + k.y, o.z + k.z);
        for (int i = 0; i < cast.size(); i++) { ServerPlayer p = cast.get(i); if (!p.isRemoved() && p.level() == l) UraniumCinema.hold(p, o.add(m[0], 0.05, m[1]).add(UraniumCinema.spread(i)), 180, Math.max(4, length(atk) - t + 4), false); }
    }

    void endFilm() {
        int was = atk;
        if (was == TO2 || was == TO3 || was == TO4) { if (!switched) change(); b.setHealth(b.getMaxHealth()); }
        for (ServerPlayer p : cast) { UraniumCinema.release(p); if (was == INTRO) UraniumEmpyrean.kept(p).putBoolean(UraniumEmpyrean.SEEN, true); }
        UraniumCinema.stop(l, b);
        if (was == DEATH) { rewards(); return; }
        victim = null;
        grabCd = Math.max(grabCd, was == JUDGMENT ? GRAB_EVERY : 260);
        ultCd = Math.max(ultCd, 260);
        set(0);
        cooldown = was == INTRO ? 16 : 20;
    }

    void judgment() {
        ServerPlayer p = victim;
        boolean gone = p == null || p.isRemoved() || p.level() != l || p.isDeadOrDying();
        if (t == 52 && phase() == 2 && !gone && arena()) { // seul le jugement de la forme 2 se passe dans le ciel
            Vec3 v = UraniumEmpyrean.VOID;
            b.teleportTo(v.x, v.y, v.z);
            UraniumCinema.hold(p, v.add(0, 0, 3), 180, length(JUDGMENT) - 40, true);
        }
        if (t >= length(JUDGMENT) - 3 || gone) {
            Vec3 o = O();
            b.teleportTo(o.x, o.y, o.z);
            if (!gone) {
                UraniumCinema.release(p);
                if (UraniumBosses.valid(p)) { DamageSource s = sentence(l, b); p.getCombatTracker().recordDamage(s, p.getHealth()); p.setHealth(0); p.die(s); }
                else { p.connection.teleport(o.x, o.y + 0.1, o.z + 12, 180, 0); }
            }
            for (ServerPlayer q : l.players()) if (q != p) { UraniumBosses.toPlayer(q, UraniumBosses.PILLAR, o, 3, 40, 0, 20, 0xFFF3D0); }
            UraniumCinema.stop(l, b);
            victim = null;
            set(0);
            cooldown = 40;
        }
    }

    /** Un coup mortel ne tue pas : il fait tomber la phase. */
    @Override
    void lethal() {
        if (film(atk)) return;
        int ph = phase();
        shake(1.2, 14);
        snd("block.glass.break", 4, 0.5);
        if (ph <= 1) film(TO2, "vers2", 0);
        else if (ph == 2) film(TO3, "vers3", 0);
        else if (ph == 3) film(TO4, "vers4", 0);
        else film(DEATH, "fin", 0);
    }

    void snap(int at, String s, double v, double p) { if (t == at) for (ServerPlayer q : cast) UraniumBosses.sound(l, q.position(), s, (float) v, (float) p); }

    /** Bruitages des cinematiques (la musique, elle, est calee sur les memes images). */
    void sounds() {
        switch (atk) {
            case INTRO -> {
                speak(248, 10, 5, false);
                snap(2, "ambient.cave", 1, 0.6); snap(11, "block.iron_door.open", 1, 0.5); snap(12, "block.vault.open_shutter", 1, 0.5); snap(26, "block.grindstone.use", 0.5, 0.5); snap(44, "block.piston.contract", 0.8, 0.5);
                for (int i = 0; i < 15; i++) snap(56 + i * 7, "block.stone.step", 0.7, 0.8); // les pas dans la nef vide
                snap(132, "block.grindstone.use", 0.4, 0.5); snap(146, "block.iron_door.close", 1, 0.5); snap(146, "item.mace.smash_ground_heavy", 0.9, 0.5);
                snap(178, "item.armor.equip_netherite", 1, 0.5); snap(208, "item.armor.equip_netherite", 1, 0.7); snap(214, "item.trident.return", 1, 0.5); snap(214, "item.mace.smash_ground_heavy", 1, 0.7); snap(216, "block.beacon.activate", 1, 1.3);
                snap(232, "entity.ender_dragon.flap", 1, 0.6); snap(250, "entity.player.attack.sweep", 0.8, 0.6); snap(301, "entity.player.attack.sweep", 1, 0.45); snap(302, "entity.ender_dragon.flap", 1, 0.7); snap(303, "entity.lightning_bolt.thunder", 0.8, 0.8);
            }
            case TO2 -> { speak(170, 33, 5, false); snap(4, "entity.warden.heartbeat", 1, 0.6); snap(30, "block.glass.hit", 1, 0.6); snap(44, "block.glass.hit", 1, 0.5); snap(60, "block.glass.hit", 1, 0.7); snap(76, "block.glass.break", 1, 0.6); snap(76, "item.shield.break", 1, 0.6); snap(97, "item.mace.smash_ground_heavy", 1, 0.8); snap(97, "block.glass.break", 1, 0.5); snap(116, "entity.ender_dragon.flap", 1, 0.6); snap(128, "entity.ender_dragon.flap", 1, 0.7); snap(140, "entity.ender_dragon.flap", 1, 0.8); snap(158, "item.trident.riptide_3", 1, 0.6); snap(216, "entity.breeze.wind_burst", 1, 0.5); snap(238, "entity.ender_dragon.flap", 1, 0.7); snap(262, "entity.ender_dragon.flap", 1, 0.8); }
            case TO3 -> { speak(150, 34, 5, false); snap(10, "entity.warden.heartbeat", 1, 0.5); snap(34, "entity.warden.heartbeat", 1, 0.5); snap(56, "entity.warden.heartbeat", 1, 0.6); snap(75, "entity.elder_guardian.curse", 1, 0.5); snap(106, "entity.lightning_bolt.thunder", 1, 0.5); snap(128, "block.bell.use", 1, 0.4); snap(150, "block.bell.use", 1, 0.45); snap(172, "block.bell.use", 1, 0.5); snap(180, "entity.warden.roar", 1, 0.5); }
            case TO4 -> {
                speak(200, 35, 5, false);
                snap(8, "entity.warden.heartbeat", 1, 0.8); snap(20, "block.glass.hit", 1, 0.5); snap(42, "block.glass.break", 1, 0.5); snap(42, "entity.generic.explode", 1, 0.8);
                snap(108, "ui.button.click", 1, 0.6); snap(122, "ui.button.click", 1, 0.6); snap(136, "ui.button.click", 1, 0.6); snap(146, "block.note_block.hat", 1, 0.5); snap(156, "block.note_block.hat", 1, 0.5); snap(166, "block.note_block.hat", 1, 0.5);
                for (int i = 0; i < 6; i++) { snap(228 + i * 20, "item.mace.smash_ground", 0.7 + 0.05 * i, 0.5); snap(228 + i * 20, "block.glass.break", 0.35, 0.5); } // chaque pas pese
                for (int i = 0; i < 6; i++) snap(216 + i * 21, "block.grindstone.use", 0.45, 0.5); // les lames rayent le verre
                snap(309, "item.firecharge.use", 1, 0.5); snap(310, "entity.blaze.ambient", 1, 0.5); snap(344, "item.armor.equip_netherite", 1, 0.5);
                snap(351, "entity.blaze.shoot", 1, 0.5); snap(352, "item.trident.thunder", 0.8, 0.7); snap(352, "entity.player.attack.sweep", 1, 0.5); snap(366, "entity.breeze.inhale", 1, 0.5);
                snap(377, "entity.ender_dragon.flap", 1, 0.5); snap(378, "entity.generic.explode", 1, 0.4); snap(378, "entity.lightning_bolt.thunder", 1, 0.5); snap(400, "entity.ender_dragon.flap", 1, 0.6);
            }
            case JUDGMENT -> {
                switch (phase()) {
                    case 2 -> { snap(2, "item.armor.equip_netherite", 1, 0.5); snap(40, "item.trident.riptide_3", 1, 0.6); for (int i = 0; i < 20; i++) snap(58 + i * 3, "block.amethyst_block.chime", 1, 0.6 + i * 0.05); snap(131, "item.armor.equip_netherite", 1, 0.8); snap(134, "item.trident.throw", 1, 0.5); snap(136, "entity.generic.explode", 1, 0.7); snap(137, "block.bell.use", 1, 0.35); snap(138, "block.glass.break", 1, 0.5); }
                    case 3 -> { snap(2, "block.beacon.activate", 1, 0.5); for (int i = 0; i < 9; i++) snap(24 + i * 12, "block.bell.use", 0.7, 0.5 + i * 0.06); snap(112, "entity.warden.sonic_charge", 1, 0.8); snap(132, "entity.warden.sonic_boom", 1, 0.6); snap(132, "entity.generic.explode", 1, 0.6); snap(133, "block.glass.break", 1, 0.5); }
                    case 4 -> { snap(2, "entity.ender_dragon.flap", 1, 0.5); for (int i = 0; i < 6; i++) snap(16 + i * 14, "entity.warden.heartbeat", 1, 0.6 + i * 0.06); snap(84, "item.firecharge.use", 1, 0.5); snap(105, "entity.generic.explode", 1, 0.5); snap(105, "entity.blaze.shoot", 1, 0.5); snap(110, "entity.ender_dragon.flap", 1, 0.6); }
                    default -> { snap(2, "item.armor.equip_netherite", 1, 0.5); snap(78, "item.trident.return", 1, 0.6); snap(97, "item.trident.throw", 1, 0.5); snap(98, "entity.player.attack.crit", 1, 0.5); snap(98, "entity.generic.explode", 1, 0.8); snap(98, "block.bell.use", 1, 0.35); snap(127, "item.armor.equip_netherite", 1, 0.8); }
                }
            }
            case DEATH -> { speak(200, 16, 5, false); snap(1, "block.glass.break", 1, 0.5); snap(1, "entity.generic.explode", 1, 0.6); snap(26, "block.glass.break", 1, 0.9); snap(71, "item.mace.smash_ground_heavy", 1, 0.5); snap(84, "block.fire.extinguish", 1, 0.6); snap(100, "block.fire.extinguish", 1, 0.55); snap(118, "block.fire.extinguish", 1, 0.5); snap(232, "block.amethyst_block.resonate", 1, 1.2); snap(334, "block.amethyst_block.chime", 1, 1.4); snap(350, "block.amethyst_block.chime", 1, 1.6); }
            default -> { }
        }
    }

    // ================================================================== recompenses
    void rewards() {
        UraniumEmpyrean.won = true;
        UraniumBossPortal.open(l, UraniumEmpyrean.RIFT, 180, UraniumEmpyrean.GOLD, UraniumBossPortal.STYLE_URIEL, () -> UraniumEmpyrean.won, UraniumEmpyrean::home);
        Vec3 c = O().add(0, 1.2, 2);
        loot(UraniumEmpyrean.LUX, 1, c);
        loot(UraniumEmpyrean.WINGS, 1, c);
        loot("uriel_essence", Math.max(1, here().size()), c);
        loot("first_light_prism", 2 * Math.max(1, here().size()), c);
        loot("trinitite", 16, c);
        loot("plutoniumcore", 2, c);
        for (int i = 0; i < 12; i++) l.addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(l, c.x + (rnd.nextDouble() - 0.5) * 3, c.y + 0.5, c.z + (rnd.nextDouble() - 0.5) * 3, 834));
        for (ServerPlayer p : here()) {
            p.setHealth(p.getMaxHealth());
            UraniumRelics.award(p, "uriel");
            var h = l.getServer().getAdvancements().get(net.minecraft.resources.Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "adv_uriel"));
            if (h != null) for (String s : p.getAdvancements().getOrStartProgress(h).getRemainingCriteria()) p.getAdvancements().award(h, s);
        }
        b.setNoGravity(false);
        b.die(killer instanceof Player p ? l.damageSources().playerAttack(p) : l.damageSources().generic());
        b.remove(Entity.RemovalReason.KILLED);
    }

    void loot(String id, int n, Vec3 c) {
        var it = UraniumBosses.item(id);
        if (it == net.minecraft.world.item.Items.AIR) return;
        var e = new net.minecraft.world.entity.item.ItemEntity(l, c.x, c.y, c.z, new net.minecraft.world.item.ItemStack(it, n));
        e.setDeltaMovement((rnd.nextDouble() - 0.5) * 0.2, 0.3, (rnd.nextDouble() - 0.5) * 0.2);
        e.setGlowingTag(true);
        e.setUnlimitedLifetime();
        l.addFreshEntity(e);
    }
}
