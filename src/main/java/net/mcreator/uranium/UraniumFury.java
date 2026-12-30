package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Derniere forme et nouvelles attaques des boss (2026-12-24, demande de Paul : « ameliore les boss » ; ses choix : une phase en plus, nouvelles attaques,
 * un peu plus dur). Code personnalise verrouille. Vaelkor, Donar, Orlogar, Vesper : phases a 66 % puis 33 % de vie ; Rufus : quatrieme forme a 18 %.
 *
 * Numeros (donnee « attack ») : 14 des la phase 1, 15 des la phase 2, 16 en phase 3, 17 = passage en phase 3.
 * Rufus : 23 = passage en phase 4, 24 des la phase 2, 25 des la phase 3, 26 en phase 4.
 * Test en jeu : /data merge entity @e[type=uranium:vaelkor,limit=1] {Dataattack:15}
 * Reglages : DMG_* et CD_* ci-dessous. Les animations sont dans assets/uranium/rig (voir UraniumForge).
 */
public final class UraniumFury {
    private UraniumFury() {}

    static final int LAST = 17, R_LAST = 23;
    static final float DMG_FLARE = 13, DMG_COMET = 21, DMG_ORBIT = 12, DMG_SERPENT = 9, DMG_RAGNAROK = 34, DMG_NEEDLE = 11, DMG_METEOR = 20, DMG_HAND = 12, DMG_ECLIPSE = 24, DMG_MASK = 13, DMG_DIVE = 24, DMG_HALF = 30, DMG_PULSE = 11, DMG_ELECTRON = 14;
    /** Recharges en ticks : attaque 14, 15, 16. */
    static final int[] CD = {300, 420, 900};
    static final int CURE = 0x5DFFA0, SAFE = 0x7FE0FF, WHITE = 0xF4FBFF;

    /** Etat propre a ces attaques, un par boss. */
    static final class Mem {
        final int[] cd = {160, 200, 160};
        Vec3 c = Vec3.ZERO, h = Vec3.ZERO, from = Vec3.ZERO, to = Vec3.ZERO;
        float yaw;
        final List<Vec3> spots = new ArrayList<>();
        final List<Vec3> tail = new ArrayList<>();
        final List<Entity> props = new ArrayList<>();
        final Map<Entity, Integer> burned = new HashMap<>();
        void wipe() { for (Entity e : props) e.discard(); props.clear(); spots.clear(); tail.clear(); burned.clear(); }
    }
    private static final Map<UraniumBosses.Fight, Mem> MEMS = new WeakHashMap<>();
    static Mem mem(UraniumBosses.Fight f) { return MEMS.computeIfAbsent(f, k -> new Mem()); }

    static boolean rufus(UraniumBosses.Fight f) { return f instanceof UraniumRufus; }
    /** Uriel et Ylem gardent leur combat a eux : rien d'ici ne le concerne. */
    static boolean off(UraniumBosses.Fight f) { return f instanceof UraniumUriel || f instanceof UraniumYlem; }
    static boolean mine(UraniumBosses.Fight f, int a) { return off(f) ? false : rufus(f) ? a >= R_LAST : a >= 14 && a <= LAST; }
    static int last(UraniumBosses.Fight f) { return off(f) ? -1 : rufus(f) ? R_LAST : LAST; }
    static int hue(UraniumBosses.Fight f) { if (off(f)) return 0xFFE2A0; UraniumForge.Kind k = UraniumForge.of(f.b); return k.tint[Mth.clamp(UraniumBosses.phase(f.b), 1, k.phases) - 1]; }

    static int length(UraniumBosses.Fight f, int a) {
        var c = UraniumForge.of(f.b).rig().clips.get(UraniumForge.of(f.b).clip(a));
        return c == null ? 60 : (int) c.len;
    }

    static void tick(UraniumBosses.Fight f) {
        if (off(f)) return;
        Mem m = mem(f);
        for (int i = 0; i < 3; i++) if (m.cd[i] > 0) m.cd[i]--;
        if (!mine(f, f.atk) && (!m.props.isEmpty() || !m.tail.isEmpty())) m.wipe();
        if (f.b.isRemoved()) m.wipe();
    }

    /** Choisit une nouvelle attaque si elle est prete ; sinon le boss prend une ancienne. */
    static boolean choose(UraniumBosses.Fight f, double d) {
        if (off(f)) return false;
        Mem m = mem(f);
        int p = UraniumBosses.phase(f.b), base = rufus(f) ? 24 : 14, from = rufus(f) ? 2 : 1;
        if (UraniumBosses.poise(f.b) < 0 || d > (rufus(f) ? 40 : 24)) return false;
        for (int i = 2; i >= 0; i--) {
            if (p < from + i || m.cd[i] > 0 || f.rnd.nextInt(3) == 0) continue;
            m.cd[i] = (int) (CD[i] * (rufus(f) ? 1.7 : 1) * (p >= from + 2 ? 0.8 : 1)) + f.rnd.nextInt(80);
            for (int j = 0; j < 3; j++) if (j != i) m.cd[j] = Math.max(m.cd[j], rufus(f) ? 210 : 120);
            f.start(base + i);
            return true;
        }
        return false;
    }

    static void run(UraniumBosses.Fight f) {
        Mem m = mem(f);
        if (f.t == 1) m.wipe();
        if (f.atk == last(f)) { lastForm(f, m); return; }
        if (f instanceof UraniumBosses.Vaelkor v) { if (f.atk == 14) cage(v, m); else if (f.atk == 15) flare(f, m); else comet(f, m); }
        else if (f instanceof UraniumDonar d) { if (f.atk == 14) orbit(d, m); else if (f.atk == 15) serpent(d, m); else ragnarok(d, m); }
        else if (f instanceof UraniumOrlogar) { if (f.atk == 14) needles(f, m); else if (f.atk == 15) meteors(f, m); else hands(f, m); }
        else if (f instanceof UraniumVesper v) { if (f.atk == 14) petals(v, m); else if (f.atk == 15) masks(v, m); else rain(v, m); }
        else if (f instanceof UraniumBakel k) { if (f.atk == 14) k.threads(); else if (f.atk == 15) k.boil(); else k.mould(); }
        else if (f instanceof UraniumRufus r) { if (f.atk == 24) halves(r, m); else if (f.atk == 25) pulse(r); else electrons(r, m); }
    }

    // ================================================================== outils
    static int pale(int c) { return (c >> 16 & 255) + 255 >> 1 << 16 | (c >> 8 & 255) + 255 >> 1 << 8 | (c & 255) + 255 >> 1; }
    static Vec3 floor(UraniumBosses.Fight f, Vec3 p) { return f instanceof UraniumRufus r ? r.onFloor(p) : new Vec3(p.x, UraniumBosses.ground(f.l, p.x, p.y, p.z), p.z); }
    static void snd(UraniumBosses.Fight f, Vec3 p, String s, double v, double pitch) { UraniumBosses.sound(f.l, p, s, (float) v, (float) pitch); }
    static void fx(UraniumBosses.Fight f, int k, Vec3 p, double a, double b, double c, int dur, int col) { UraniumBosses.fx(f.l, k, p, a, b, c, dur, col); }
    static boolean alive(UraniumBosses.Fight f, int atk) { return f.b.isAlive() && f.atk == atk; }

    static List<LivingEntity> foes(UraniumBosses.Fight f, Vec3 c, double r) {
        List<LivingEntity> o = new ArrayList<>();
        for (LivingEntity e : f.l.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(r, 8, r))) if (UraniumBosses.valid(e)) o.add(e);
        return o;
    }

    static List<ServerPlayer> players(UraniumBosses.Fight f, double r) {
        List<ServerPlayer> o = new ArrayList<>();
        for (ServerPlayer p : f.l.players()) if (UraniumBosses.valid(p) && p.distanceToSqr(f.b) < r * r) o.add(p);
        return o;
    }

    /** Sur une bande : distance le long (0 a len) et ecart au milieu. */
    static boolean inLane(Entity e, Vec3 from, float yaw, double len, double half) {
        Vec3 d = UraniumBosses.dir(yaw), v = e.position().subtract(from);
        double a = v.x * d.x + v.z * d.z, s = Math.abs(v.x * d.z - v.z * d.x);
        return a > -0.5 && a < len + 0.3 && s < half + e.getBbWidth() / 2 && Math.abs(v.y) < 4;
    }

    static void push(UraniumBosses.Fight f, LivingEntity e, Vec3 from, float dmg, double push, double lift, double dose) {
        Vec3 d = e.position().subtract(from).multiply(1, 0, 1);
        d = d.lengthSqr() < 0.01 ? UraniumBosses.dir(f.yaw()) : d.normalize();
        UraniumBosses.hurt(f.l, f.b, e, dmg, new Vec3(d.x * push, lift, d.z * push), dose);
    }

    /** Explosion annoncee par un cercle : on a « wait » ticks pour en sortir. */
    static void blast(UraniumBosses.Fight f, Vec3 where, double r, int wait, float dmg, int col) {
        Vec3 p = floor(f, where);
        int atk = f.atk;
        fx(f, UraniumBosses.CIRCLE, p, r, 0, 0, wait, col);
        UraniumBosses.later(wait, () -> {
            if (!alive(f, atk)) return;
            fx(f, UraniumBosses.PILLAR, p, r * 0.45, 8 + r, 0, 9, col);
            fx(f, UraniumBosses.RING, p, 0.4, r * 1.5, 0.8, 8, col);
            UraniumBossArt.scar(f.l, p, r * 0.95, 70, col);
            UraniumBosses.parts(f.l, new BlockParticleOption(ParticleTypes.BLOCK, UraniumBosses.floor(f.l, p)), p.add(0, 0.2, 0), 16, r * 0.3, 0.2);
            snd(f, p, "entity.generic.explode", 0.9, 1.3);
            for (LivingEntity e : foes(f, p, r + 1)) if (e.position().subtract(p).horizontalDistance() < r + e.getBbWidth() / 2) push(f, e, p, dmg, 0.6, 0.5, 15);
        });
    }

    static void beat(UraniumBosses.Fight f, double k) { snd(f, f.pos(), "entity.warden.heartbeat", 4, 0.6 + k * 0.6); f.shake(0.2 + k * 0.5, 6); }

    static Entity prop(UraniumBosses.Fight f, Mem m) {
        Entity e = EntityType.BLOCK_DISPLAY.create(f.l, EntitySpawnReason.TRIGGERED);
        if (e != null) m.props.add(e);
        return e;
    }

    static void show(UraniumBosses.Fight f, Entity e, Vec3 p, Block b, double sx, double sy, double sz, double yaw, double tilt, int slide) {
        UraniumBosses.slide = slide;
        UraniumBosses.middle = true;
        UraniumBosses.display(f.l, e, p, b.defaultBlockState(), sx, sy, sz, 0, yaw, tilt, slide, true);
        UraniumBosses.middle = false;
        UraniumBosses.slide = 0;
    }

    /** Le boss saute jusqu'a la cible (duree en ticks) et s'ecrase. k va de 0 a 1. */
    static void fly(UraniumBosses.Fight f, Mem m, double k, double height) {
        f.b.setNoGravity(true);
        Vec3 w = new Vec3(Mth.lerp(k, m.from.x, m.to.x), Mth.lerp(k, m.from.y, m.to.y) + Math.sin(Math.PI * k) * height, Mth.lerp(k, m.from.z, m.to.z));
        f.b.setDeltaMovement(w.subtract(f.pos()));
        f.b.fallDistance = 0;
    }

    static void aim(UraniumBosses.Fight f, Mem m, double lead) {
        if (f.target == null) { m.to = m.from; return; }
        Vec3 g = f.target.position().add(f.target.getDeltaMovement().multiply(lead, 0, lead)).subtract(m.from).multiply(1, 0, 1);
        double d = g.length();
        Vec3 p = d < 0.1 ? m.from : m.from.add(g.scale(Math.min(20, Math.max(0.5, d - 0.8)) / d));
        m.to = new Vec3(p.x, UraniumBosses.ground(f.l, p.x, f.target.getY(), p.z), p.z);
    }

    static void land(UraniumBosses.Fight f) { f.b.setNoGravity(false); f.b.setDeltaMovement(0, -0.6, 0); f.b.fallDistance = 0; }

    // ================================================================== derniere forme
    static void lastForm(UraniumBosses.Fight f, Mem m) {
        boolean big = rufus(f);
        int t = f.t, mark = mark(f), next = big ? 4 : 3, col = UraniumForge.of(f.b).tint[next - 1];
        double k = big ? 1.9 : 1, h = f.b.getBbHeight() * 0.58;
        if (big) ((UraniumRufus) f).still();
        int who = f instanceof UraniumBosses.Vaelkor ? 0 : f instanceof UraniumDonar ? 1 : f instanceof UraniumOrlogar ? 2 : f instanceof UraniumVesper ? 3 : f instanceof UraniumBakel ? UraniumBakel.WHO : 4;
        f.speak(8, big ? 32 : who == UraniumBakel.WHO ? UraniumBakel.L_LAST : 23 + 2 * who, who, true);
        if (t == 1) {
            f.poise = 0;
            f.waves.clear();
            if (f instanceof UraniumDonar d) d.clear();
            if (f instanceof UraniumOrlogar o) { o.clearGears(); o.sweeps.clear(); o.safe.clear(); }
            if (f instanceof UraniumVesper v) v.clear();
            if (f instanceof UraniumBakel q) { q.clear(); q.cold = 0; q.vent = -1; q.ventT = 170; }
            if (f instanceof UraniumRufus r) r.rotors.clear();
            snd(f, f.pos(), "entity.wither.hurt", 4, 0.4);
            snd(f, f.pos(), "block.beacon.deactivate", 4, 0.5);
        }
        if (t == 14) { snd(f, f.pos(), "item.mace.smash_ground_heavy", 3, 0.5); f.shake(0.7, 9); }
        if (t == mark - 40) fx(f, UraniumBosses.IMPLODE, f.pos().add(0, h, 0), 14 * k, 0, 0, 40, col);
        if (t > 16 && t < mark && (mark - t) % Math.max(3, (mark - t) / 5) == 0) beat(f, t / (double) mark);
        if (t > mark - 26 && t < mark && t % 3 == 0) {
            Vec3 a = f.pos().add(0, h, 0), z = a.add((f.rnd.nextDouble() - 0.5) * 9 * k, f.rnd.nextDouble() * 5 * k, (f.rnd.nextDouble() - 0.5) * 9 * k);
            UraniumBosses.bolt(f.l, a, z, 6, col);
        }
        if (t == mark) {
            UraniumBosses.data(f.b, 1, next);
            f.two = true;
            int title = f instanceof UraniumBosses.Vaelkor ? 28 : f instanceof UraniumDonar ? 29 : f instanceof UraniumOrlogar ? 32 : f instanceof UraniumVesper ? 33 : f instanceof UraniumBakel ? UraniumBakel.T_LAST : 34;
            fx(f, UraniumBosses.TITLE, f.pos(), title, 0, 0, big ? 110 : 84, col);
            fx(f, UraniumBosses.FLASH, f.pos(), 0.9, 0, 0, 20, pale(col));
            fx(f, UraniumBosses.SPHERE, f.pos().add(0, h, 0), 1, 12 * k, 0, 16, col);
            fx(f, UraniumBosses.SPHERE, f.pos().add(0, h, 0), 0.5, 6 * k, 0, 12, WHITE);
            fx(f, UraniumBosses.PILLAR, f.pos(), 1.5 * k, 60, 0, 24, col);
            fx(f, UraniumBosses.RAYS, f.pos().add(0, h, 0), 9 * k, 0, 0, 22, WHITE);
            f.shock(f.pos(), 2, 22 * k, 0.8, 8, col);
            UraniumBosses.rocks(f.l, f.pos(), 5 * k, 20, 24, f.rnd);
            for (int i = 0; i < 8; i++) UraniumBosses.bolt(f.l, f.pos().add(0, h, 0), f.pos().add(UraniumBosses.dir(i * 45).scale(10 * k)).add(0, 0.3, 0), 14, i % 2 == 0 ? WHITE : col);
            UraniumBosses.parts(f.l, ParticleTypes.EXPLOSION_EMITTER, f.pos().add(0, h, 0), 2, 1, 0);
            for (String s : new String[]{"entity.generic.explode", "entity.ender_dragon.growl", "entity.warden.sonic_boom", "entity.lightning_bolt.thunder"}) snd(f, f.pos(), s, 5, 0.55);
            f.shake(2.4, 46);
            f.window(1);
            f.area(f.pos(), 7 * k, 5, 6, 1.7, 0.7, 20);
        }
        if (t == mark + 14) f.shock(f.pos(), 2, 24 * k, 0.7, 8, col);
        if (t > mark && t < mark + 34 && t % 5 == 0) {
            Vec3 p = floor(f, f.pos().add(UraniumBosses.dir(f.rnd.nextInt(360)).scale(3 + f.rnd.nextDouble() * 9 * k)));
            fx(f, UraniumBosses.PILLAR, p, 0.8 * k, 14, 0, 14, col);
            UraniumBosses.bolt(f.l, p.add(0, 10, 0), p, 7, WHITE);
        }
        if (big && t == mark + 46) { UraniumRufus r = (UraniumRufus) f; r.crash(r.onFloor(f.pos()), 2); }
    }

    /** Tick de l'explosion (sert aussi a la cinematique). */
    static int mark(UraniumBosses.Fight f) { return rufus(f) ? 104 : f instanceof UraniumBosses.Vaelkor ? 66 : f instanceof UraniumVesper ? 67 : 68; }

    // ================================================================== Vaelkor
    /** 14 : une cage de barres de controle se referme autour du joueur, puis les barres tombent dedans. */
    static void cage(UraniumBosses.Vaelkor f, Mem m) {
        int t = f.t, p = UraniumBosses.phase(f.b);
        if (t < 24) f.face(12);
        if (t == 12 && f.target != null) {
            m.c = f.target.position();
            snd(f, f.pos(), "block.beacon.power_select", 3, 0.6);
            fx(f, UraniumBosses.RING, floor(f, m.c), 9, 6.4, 0.8, 16, hue(f));
        }
        if (f.target == null) return;
        int n = 12;
        if (t >= 14 && t < 14 + n) { Vec3 q = m.c.add(UraniumBosses.dir((t - 14) * 360f / n).scale(6)); f.rod(q); }
        if (t == 24) { snd(f, f.pos(), "block.anvil.land", 2, 0.6); f.shake(0.4, 6); }
        if (t >= 36 && t <= 60 && (t - 36) % (p >= 3 ? 5 : p == 2 ? 6 : 8) == 0) for (ServerPlayer q : players(f, 32)) f.rod(q.position().add(q.getDeltaMovement().multiply(7, 0, 7)));
        if (t == 54) for (int i = 0; i < 4; i++) blast(f, m.c.add(UraniumBosses.dir(i * 90 + 45).scale(2.6)), 2.0, 18, DMG_FLARE, hue(f));
    }

    /** 15 : epee plantee, trois etoiles de failles, chacune decalee. */
    static void flare(UraniumBosses.Fight f, Mem m) {
        int t = f.t, arms = UraniumBosses.phase(f.b) >= 3 ? 8 : 6;
        if (t < 14) f.face(10);
        if (t == 20) { ((UraniumBosses.Vaelkor) f).crash(f.pos(), 1.2); fx(f, UraniumBosses.PILLAR, f.pos(), 1.6, 20, 0, 60, hue(f)); m.yaw = f.yaw(); }
        for (int i = 0; i < 3; i++) {
            int at = 36 + i * 16;
            float off = m.yaw + i * (360f / arms) * 0.5f;
            if (t == at - 14) { for (int k = 0; k < arms; k++) fx(f, UraniumBosses.LINE, f.pos(), off + k * 360f / arms, 18, 1.1, 13, hue(f)); snd(f, f.pos(), "block.beacon.ambient", 3, 0.8 + i * 0.25); }
            if (t == at) {
                for (int k = 0; k < arms; k++) UraniumBosses.fissure(f.l, f.b, f.pos(), off + k * 360f / arms, 17, DMG_FLARE, hue(f));
                snd(f, f.pos(), "entity.warden.sonic_boom", 2, 1.1);
                f.shake(0.9, 10);
            }
        }
        if (t == 80) f.shock(f.pos(), 2, 16, 0.6, 10, hue(f));
    }

    /** 16 : trois plongeons de comete ; chaque impact ouvre un pentagone d'eruptions. */
    static void comet(UraniumBosses.Fight f, Mem m) {
        int t = f.t - 12;
        if (f.t == 4) fx(f, UraniumBosses.TITLE, f.pos(), 35, 0, 0, 60, hue(f));
        if (f.t < 12) f.face(16);
        if (t < 0 || t >= 120) return;
        int o = t % 40;
        if (o == 4) { m.from = f.pos(); aim(f, m, 6); snd(f, f.pos(), "entity.breeze.jump", 3, 0.5); fx(f, UraniumBosses.RING, f.pos(), 0.5, 5, 1, 8, hue(f)); UraniumBosses.rocks(f.l, f.pos(), 2, 8, 8, f.rnd); }
        if (o >= 5 && o < 25) {
            if (o < 14) aim(f, m, 7);
            if (o == 14) fx(f, UraniumBosses.CIRCLE, m.to, 4.8, 0, 0, 11, hue(f));
            f.face(22);
            fly(f, m, (o - 4) / 21.0, 9.5);
            UraniumBosses.parts(f.l, ParticleTypes.FLAME, f.pos().add(0, 1.5, 0), 14, 0.7, 0.04);
            UraniumBosses.parts(f.l, ParticleTypes.LAVA, f.pos().add(0, 1.5, 0), 2, 0.5, 0);
        }
        if (o == 25) {
            land(f);
            Vec3 c = floor(f, f.pos());
            f.window(1 + t / 40);
            f.area(c, 4.8, 3, DMG_COMET, 1.0, 0.6, 20);
            f.shock(c, 3, 16, 0.62, 10, hue(f));
            fx(f, UraniumBosses.PILLAR, c, 2.2, 18, 0, 16, hue(f));
            fx(f, UraniumBosses.SPHERE, c.add(0, 1, 0), 0.5, 6, 0, 10, WHITE);
            UraniumBosses.rocks(f.l, c, 4, 14, 16, f.rnd);
            ((UraniumBosses.Vaelkor) f).crash(c, 1.5);
            for (int i = 0; i < 5; i++) blast(f, c.add(UraniumBosses.dir(i * 72 + t).scale(7.5)), 2.1, 15, DMG_FLARE, hue(f));
        }
    }

    // ================================================================== Donar
    /** 14 : le marteau part en spirale autour de lui et revient ; des arcs le relient au dieu. */
    static void orbit(UraniumDonar f, Mem m) {
        int t = f.t, p = UraniumBosses.phase(f.b), n = p >= 3 ? 3 : p >= 2 ? 2 : 1;
        if (t < 16) f.face(12);
        if (t == 8) { m.yaw = f.yaw(); m.from = f.pos(); fx(f, UraniumBosses.CIRCLE, floor(f, f.pos()), 13, 0, 0, 14, hue(f)); }
        if (t == 18) {
            f.swing(0.7f);
            f.lockYaw = m.yaw;
            snd(f, f.pos(), "item.trident.throw", 3, 0.5);
            for (int i = 0; i < 3; i++) if ((f.mallet[i] = EntityType.BLOCK_DISPLAY.create(f.l, EntitySpawnReason.TRIGGERED)) != null) { f.place(f.pos().add(0, 1.4, 0), 0, i, 0); f.l.addFreshEntity(f.mallet[i]); }
        }
        if (t > 18 && t < 83) {
            double k = (t - 18) / 65.0, r = 1.8 + 11.5 * Math.sin(Math.PI * k), a = Math.toRadians(m.yaw + 90) + (t - 18) * (p >= 3 ? 0.27 : 0.23);
            for (int j = 0; j < n; j++) {
                double b = a + j * Math.PI * 2 / n;
                Vec3 q = f.pos().add(Math.cos(b) * r, 1.1, Math.sin(b) * r), g = floor(f, q).add(0, 1.0, 0);
                if (j == 0) for (int i = 0; i < 3; i++) if (f.mallet[i] != null) f.place(g, t * 0.8, i, 1);
                if (j > 0) { fx(f, UraniumBosses.SPHERE, g, 0.5, 1.0, 0, 3, hue(f)); UraniumBosses.parts(f.l, ParticleTypes.ELECTRIC_SPARK, g, 5, 0.35, 0.2); }
                if (t % 4 == j) UraniumBosses.bolt(f.l, g, f.pos().add(0, 3, 0), 5, hue(f));
                for (LivingEntity e : foes(f, g, 2.4)) if (e.position().subtract(g).horizontalDistance() < 1.35 && m.burned.getOrDefault(e, -99) < t - 14) { m.burned.put(e, t); push(f, e, f.pos(), DMG_ORBIT, 0.9, 0.4, 6); snd(f, g, "block.anvil.land", 1.4, 1.1); }
            }
            if (t % 5 == 0) snd(f, f.pos(), "item.trident.riptide_1", 1.2, 1.3);
        }
        if (t == 83) { f.clearMallet(); snd(f, f.pos(), "item.trident.return", 3, 0.6); fx(f, UraniumBosses.RAYS, f.pos().add(0, 3, 0), 3, 0, 0, 10, hue(f)); }
    }

    /** 15 : le serpent de foudre rampe vers le joueur ; il tourne mal, on le seme dans les virages. */
    static void serpent(UraniumDonar f, Mem m) {
        int t = f.t, p = UraniumBosses.phase(f.b);
        if (t < 16) f.face(12);
        if (t == 17) { f.crash(floor(f, f.pos()), 1.0); f.thunder(f.pos(), 1); m.h = floor(f, UraniumBosses.local(f.pos(), f.yaw(), 3, 0, 0)); m.yaw = f.yaw(); fx(f, UraniumBosses.RING, floor(f, f.pos()), 1, 7, 1, 10, hue(f)); }
        if (t < 18 || t > 86) return;
        LivingEntity q = f.target;
        if (q != null) {
            float want = (float) Math.toDegrees(Math.atan2(-(q.getX() - m.h.x), q.getZ() - m.h.z));
            m.yaw += Mth.clamp(Mth.wrapDegrees(want - m.yaw), -(p >= 3 ? 9.5f : 7.5f), p >= 3 ? 9.5f : 7.5f);
        }
        Vec3 was = m.h, d = UraniumBosses.dir(m.yaw + 26 * Mth.sin(t * 0.55f)).scale(p >= 3 ? 0.56 : 0.48);
        m.h = floor(f, was.add(d));
        m.tail.add(m.h);
        if (m.tail.size() > 22) m.tail.remove(0);
        if (t % 2 == 0) for (int i = 4; i < m.tail.size(); i += 4) UraniumBosses.bolt(f.l, m.tail.get(i - 4).add(0, 0.5, 0), m.tail.get(i).add(0, 0.7 + 0.5 * Math.sin(i + t * 0.4), 0), 4, i > 14 ? WHITE : hue(f));
        fx(f, UraniumBosses.SPHERE, m.h.add(0, 0.9, 0), 0.7, 1.2, 0, 3, WHITE);
        UraniumBosses.parts(f.l, ParticleTypes.ELECTRIC_SPARK, m.h.add(0, 0.8, 0), 6, 0.4, 0.25);
        if (t % 6 == 0) snd(f, m.h, "entity.lightning_bolt.impact", 1.2, 1.4);
        if (t % 14 == 0) fx(f, UraniumBosses.CIRCLE, m.h, 1.5, 0, 0, 6, hue(f));
        for (LivingEntity e : foes(f, m.h, 14)) {
            boolean head = e.position().subtract(m.h).horizontalDistance() < 1.5, body = false;
            for (Vec3 v : m.tail) if (!head && e.position().distanceToSqr(v) < 0.8) { body = true; break; }
            if ((head || body) && m.burned.getOrDefault(e, -99) < t - 13) { m.burned.put(e, t); push(f, e, m.h, head ? DMG_SERPENT + 4 : DMG_SERPENT, 0.4, 0.35, 6); }
        }
    }

    /** 16 : dernier coup : trois anneaux bleus au sol, il faut etre dans l'un d'eux quand le marteau tombe. */
    static void ragnarok(UraniumDonar f, Mem m) {
        int t = f.t;
        if (t < 80) f.face(6);
        if (t == 6) fx(f, UraniumBosses.TITLE, f.pos(), 38, 0, 0, 80, hue(f));
        if (t == 14) {
            fx(f, UraniumBosses.LIFT, floor(f, f.pos()), 24, 1, 0, 76, hue(f));
            float a = f.rnd.nextInt(360);
            for (int i = 0; i < 3; i++) { Vec3 q = floor(f, f.pos().add(UraniumBosses.dir(a + i * 120).scale(10 + f.rnd.nextInt(4)))); m.spots.add(q); fx(f, UraniumBosses.ANCHOR, q, 2.4, 0, 0, 78, SAFE); }
            snd(f, f.pos(), "block.beacon.power_select", 5, 0.5);
        }
        if (t > 22 && t < 84 && t % 6 == 0) for (ServerPlayer q : players(f, 40)) f.strike(q.position().add(q.getDeltaMovement().multiply(6, 0, 6)), 1.7, 14, UraniumDonar.DMG_BOLT * 0.8f);
        if (t > 20 && t < 90 && t % 4 == 0) { Vec3 q = floor(f, f.pos().add(UraniumBosses.dir(f.rnd.nextInt(360)).scale(4 + f.rnd.nextDouble() * 15))); UraniumBosses.bolt(f.l, q.add(0, 12, 0), q, 5, hue(f)); }
        if (t >= 50 && t < 90 && t % 8 == 0) beat(f, t / 90.0);
        if (t == 66) fx(f, UraniumBosses.CIRCLE, floor(f, f.pos()), 25, 0, 0, 25, hue(f));
        if (t == 91) {
            Vec3 c = floor(f, f.pos());
            f.crash(c, 2.2);
            f.thunder(c, 1.6f);
            fx(f, UraniumBosses.FLASH, c, 0.9, 0, 0, 16, WHITE);
            fx(f, UraniumBosses.RING, c, 1, 28, 3, 14, WHITE);
            fx(f, UraniumBosses.SPHERE, c.add(0, 1, 0), 1, 20, 0, 14, hue(f));
            fx(f, UraniumBosses.PILLAR, c, 3, 60, 0, 30, WHITE);
            UraniumBosses.rocks(f.l, c, 6, 20, 20, f.rnd);
            for (int i = 0; i < 16; i++) UraniumBosses.bolt(f.l, c.add(0, 1, 0), floor(f, c.add(UraniumBosses.dir(i * 22.5f).scale(22))).add(0, 0.4, 0), 12, i % 2 == 0 ? WHITE : hue(f));
            for (LivingEntity e : foes(f, c, 26)) {
                boolean ok = false;
                for (Vec3 q : m.spots) if (e.position().subtract(q).horizontalDistance() < 2.7) ok = true;
                if (!ok) push(f, e, c, DMG_RAGNAROK, 1.4, 0.8, 10);
                else { fx(f, UraniumBosses.RAYS, e.position().add(0, 1, 0), 2, 0, 0, 12, SAFE); snd(f, e.position(), "item.shield.block", 2, 0.8); }
            }
        }
    }

    // ================================================================== Orlogar
    /** 14 : le temps s'arrete, des aiguilles se figent autour du joueur, puis partent l'une apres l'autre. */
    static void needles(UraniumBosses.Fight f, Mem m) {
        int t = f.t, p = UraniumBosses.phase(f.b), n = p >= 3 ? 14 : p == 2 ? 11 : 8;
        if (t < 60) f.face(8);
        if (t == 18) {
            snd(f, f.pos(), "block.bell.resonate", 4, 1.4);
            snd(f, f.pos(), "block.end_portal_frame.fill", 4, 0.5);
            fx(f, UraniumBosses.FLASH, f.pos(), 0.35, 0, 0, 10, hue(f));
            fx(f, UraniumBosses.RING, f.pos(), 1, 24, 2, 10, hue(f));
            m.c = f.target == null ? f.pos() : f.target.position();
        }
        if (t >= 20 && t < 20 + n && f.target != null) {
            int i = t - 20;
            float a = i * 360f / n * (i % 2 == 0 ? 1 : 1) + (i % 2) * 180;
            Vec3 s = floor(f, m.c.add(UraniumBosses.dir(a).scale(8.5))), aim = m.c.add((f.rnd.nextDouble() - 0.5) * 2.6, 0, (f.rnd.nextDouble() - 0.5) * 2.6);
            float yaw = (float) Math.toDegrees(Math.atan2(-(aim.x - s.x), aim.z - s.z));
            int wait = 58 + i * 2 - t;
            fx(f, UraniumBosses.LINE, s, yaw, 17, 0.42, wait, hue(f));
            Entity e = prop(f, m);
            if (e != null) { show(f, e, s.add(0, 1.3, 0), Blocks.GOLD_BLOCK, 0.16, 0.16, 2.6, Math.toRadians(-yaw), 0, 0); f.l.addFreshEntity(e); }
            snd(f, s, "block.note_block.hat", 2, 0.7 + i * 0.08);
            UraniumBosses.later(wait, () -> {
                if (!alive(f, 14)) return;
                Vec3 d = UraniumBosses.dir(yaw);
                if (e != null) show(f, e, s.add(d.x * 17, 1.3, d.z * 17), Blocks.GOLD_BLOCK, 0.16, 0.16, 2.6, Math.toRadians(-yaw), 0, 4);
                snd(f, s, "item.trident.throw", 1.6, 1.5);
                fx(f, UraniumBosses.RING, s, 0.3, 1.8, 0.6, 5, hue(f));
                for (LivingEntity x : foes(f, m.c, 20)) if (inLane(x, s, yaw, 17, 0.45) && m.burned.getOrDefault(x, -99) < f.t - 5) { m.burned.put(x, f.t); push(f, x, s, DMG_NEEDLE, 0.35, 0.2, 10); }
            });
            UraniumBosses.later(wait + 7, () -> { if (e != null) e.discard(); });
        }
        if (t == 56) { snd(f, f.pos(), "block.bell.use", 4, 0.6); fx(f, UraniumBosses.RAYS, f.pos().add(0, 3, 0), 5, 0, 0, 14, hue(f)); }
        if (t == 68) { Vec3 c = floor(f, UraniumBosses.local(f.pos(), f.yaw(), 3.4, 0, 0)); f.shock(c, 1, 14, 0.62, 9, hue(f)); snd(f, c, "item.mace.smash_ground_heavy", 2.5, 0.8); f.shake(0.8, 8); }
    }

    /** 15 : l'impact d'abord (cratere, poussiere), le rocher ensuite, a l'endroit marque. */
    static void meteors(UraniumBosses.Fight f, Mem m) {
        int t = f.t, p = UraniumBosses.phase(f.b), step = p >= 3 ? 9 : 12;
        if (t < 56) f.face(6);
        if (t == 12) { snd(f, f.pos(), "block.bell.use", 4, 0.5); fx(f, UraniumBosses.PILLAR, f.pos(), 1, 30, 0, 40, hue(f)); }
        if (t >= 14 && t <= 50 && (t - 14) % step == 0) for (ServerPlayer q : players(f, 36)) {
            Vec3 c = floor(f, q.position().add(q.getDeltaMovement().multiply(10, 0, 10)));
            fx(f, UraniumBosses.CIRCLE, c, 3.3, 0, 0, 30, hue(f));
            UraniumBosses.rocks(f.l, c, 2.6, 9, 28, f.rnd); // les debris montent avant le choc
            snd(f, c, "entity.generic.explode", 0.8, 0.5);
            Entity e = prop(f, m);
            if (e != null) {
                show(f, e, c.add(7, 26, 3), Blocks.CRYING_OBSIDIAN, 2.6, 2.6, 2.6, 0.6, 0.5, 0);
                f.l.addFreshEntity(e);
                UraniumBosses.later(18, () -> { if (!e.isRemoved()) show(f, e, c.add(0, 1.0, 0), Blocks.CRYING_OBSIDIAN, 2.6, 2.6, 2.6, 2.2, 1.9, 12); });
            }
            UraniumBosses.later(30, () -> {
                if (e != null) e.discard();
                if (!alive(f, 15)) return;
                fx(f, UraniumBosses.SPHERE, c.add(0, 1, 0), 0.6, 5, 0, 10, hue(f));
                fx(f, UraniumBosses.PILLAR, c, 1.6, 16, 0, 12, hue(f));
                fx(f, UraniumBosses.RING, c, 0.6, 6, 1.4, 9, WHITE);
                UraniumBosses.parts(f.l, new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CRYING_OBSIDIAN.defaultBlockState()), c.add(0, 0.6, 0), 40, 1.1, 0.3);
                snd(f, c, "entity.generic.explode", 2.4, 0.8);
                fx(f, UraniumBosses.SHAKE, c, 0.9, 0, 0, 9, 0);
                for (LivingEntity x : foes(f, c, 4.5)) if (x.position().subtract(c).horizontalDistance() < 3.4) push(f, x, c, DMG_METEOR, 0.9, 0.6, 15);
            });
        }
    }

    /** 16 : il devient l'horloge : deux aiguilles de lumiere balaient la salle (sauter), les heures explosent une a une. */
    static void hands(UraniumBosses.Fight f, Mem m) {
        int t = f.t;
        if (t == 6) fx(f, UraniumBosses.TITLE, f.pos(), 36, 0, 0, 80, hue(f));
        if (t == 14) { m.yaw = f.yaw() + 90; m.c = floor(f, f.pos()); fx(f, UraniumBosses.LIFT, m.c, 22, 1, 0, 96, hue(f)); }
        f.b.setDeltaMovement(0, f.b.getDeltaMovement().y, 0);
        if (t == 24) for (int k = 0; k < 2; k++) fx(f, UraniumBosses.LINE, m.c, m.yaw + k * 180, 21, 0.9, 15, hue(f));
        if (t >= 40 && t < 118) {
            double k = (t - 40) / 78.0;
            m.yaw += (float) (2.2 + 3.4 * k);
            int n = 2;
            for (int j = 0; j < n; j++) {
                float a = m.yaw + j * 180;
                Vec3 tip = m.c.add(UraniumBosses.dir(a).scale(21)).add(0, 0.45, 0);
                fx(f, UraniumBosses.BEAM, m.c.add(0, 0.45, 0), tip.x - m.c.x, 0, tip.z - m.c.z, 2 + 26 * 256, j == 0 ? WHITE : hue(f));
                if (t % 6 == j) UraniumBosses.bolt(f.l, m.c.add(0, 0.45, 0), tip, 4, hue(f));
                if (t % 2 == 0) fx(f, UraniumBosses.LINE, m.c, a, 21, 0.55, 3, hue(f));
                for (LivingEntity e : foes(f, m.c, 22)) {
                    if (!inLane(e, m.c, a, 21, 0.75) || m.burned.getOrDefault(e, -99) > t - 12) continue;
                    if (e.getY() > m.c.y + 0.35 && !e.onGround()) continue; // saute
                    m.burned.put(e, t);
                    push(f, e, m.c, DMG_HAND, 0.3, 0.45, 10);
                }
            }
            if (t % 10 == 0) snd(f, m.c, "block.note_block.hat", 4, t % 20 == 0 ? 0.6 : 0.9);
            if (t % 7 == 0) { int h = (t - 40) / 7; blast(f, m.c.add(UraniumBosses.dir(h * 30).scale(13)), 2.8, 18, DMG_NEEDLE, hue(f)); }
        }
        if (t == 114) fx(f, UraniumBosses.CIRCLE, m.c, 9, 0, 0, 14, hue(f));
        if (t == 128) {
            f.window(3);
            f.area(m.c, 9, 4, DMG_ECLIPSE, 1.2, 0.7, 20);
            f.shock(m.c, 4, 24, 0.7, 10, hue(f));
            UraniumBosses.later(10, () -> { if (alive(f, 16)) f.shock(m.c, 3, 24, 0.7, 10, WHITE); });
            fx(f, UraniumBosses.PILLAR, m.c, 3, 44, 0, 24, hue(f));
            fx(f, UraniumBosses.FLASH, m.c, 0.5, 0, 0, 12, WHITE);
            snd(f, m.c, "block.bell.use", 5, 0.4);
            snd(f, m.c, "entity.generic.explode", 3, 0.6);
            f.shake(1.7, 18);
        }
    }

    // ================================================================== Vesper
    /** 14 : elle tourne sur elle-meme et seme des couteaux en spirale. */
    static void petals(UraniumVesper f, Mem m) {
        int t = f.t, p = UraniumBosses.phase(f.b), arms = p >= 3 ? 4 : p == 2 ? 3 : 2;
        if (t == 4) { fx(f, UraniumBosses.CIRCLE, floor(f, f.pos()), 3, 0, 0, 10, hue(f)); m.yaw = f.yaw(); snd(f, f.pos(), "entity.breeze.inhale", 2, 1.5); }
        f.b.setDeltaMovement(0, f.b.getDeltaMovement().y, 0);
        if (t < 14 || t > 68) return;
        if (t % 2 == 0) {
            for (int i = 0; i < arms; i++) {
                UraniumVesper.Knife k = new UraniumVesper.Knife();
                k.v = UraniumBosses.dir(m.yaw + (t - 14) * 8.5f * ((t / 28) % 2 == 0 ? 1 : -1) + i * 360f / arms).scale(0.72);
                k.p = f.pos().add(0, 1.2, 0).add(k.v.scale(1.2));
                k.e = EntityType.BLOCK_DISPLAY.create(f.l, EntitySpawnReason.TRIGGERED);
                if (k.e == null) return;
                f.place(k, 0);
                f.l.addFreshEntity(k.e);
                f.knives.add(k);
            }
            if (t % 4 == 0) snd(f, f.pos(), "entity.arrow.shoot", 1.2, 1.7);
        }
        if (t % 9 == 0) { UraniumBosses.parts(f.l, ParticleTypes.CHERRY_LEAVES, f.pos().add(0, 1.6, 0), 14, 1.6, 0.05); for (LivingEntity e : foes(f, f.pos(), 2.6)) if (e.position().distanceTo(f.pos()) < 2.6) f.cut(e, DMG_MASK * 0.7f, UraniumVesper.DOSE_CUT, e.position().subtract(f.pos()).multiply(0.3, 0, 0.3).add(0, 0.2, 0)); }
    }

    /** 15 : bal masque : cinq passages en eventail autour du joueur, une ligne chaque fois. */
    static void masks(UraniumVesper f, Mem m) {
        int t = f.t - 8, p = UraniumBosses.phase(f.b);
        if (t < 0 || t >= 90 || f.target == null) return;
        int i = t / 18, o = t % 18;
        if (o == 0) {
            Vec3 q = f.target.position();
            fx(f, UraniumBosses.IMPLODE, f.pos().add(0, 1.4, 0), 3, 0, 0, 8, hue(f));
            for (int k = 0; k < 8; k++) {
                Vec3 s = floor(f, q.add(UraniumBosses.dir(m.yaw + i * 144 + k * 45).scale(8)));
                if (Math.abs(s.y - q.y) > 2.5 || !f.l.noCollision(f.b, f.b.getBoundingBox().move(s.subtract(f.pos())).deflate(0.1).move(0, 0.1, 0))) continue;
                f.b.teleportTo(s.x, s.y, s.z);
                break;
            }
            f.b.setDeltaMovement(Vec3.ZERO);
            f.face(360);
            m.from = f.pos();
            m.h = m.from.add(UraniumBosses.dir(f.yaw()).scale(15));
            fx(f, UraniumBosses.LINE, floor(f, m.from), f.yaw(), 15, 0.9, 10, hue(f));
            fx(f, UraniumBosses.RAYS, f.pos().add(0, 2.4, 0), 2, 0, 0, 8, hue(f));
            snd(f, f.pos(), "entity.enderman.teleport", 1.6, 1.5);
        }
        if (o > 0 && o < 10) f.b.setDeltaMovement(0, f.b.getDeltaMovement().y, 0);
        if (o >= 10 && o <= 13) {
            Vec3 d = UraniumBosses.dir(f.yaw());
            f.b.setDeltaMovement(d.x * 3.2, 0, d.z * 3.2);
            if (o == 10) { f.window(40 + i); snd(f, f.pos(), "entity.player.attack.sweep", 2.4, 1.3); }
            for (LivingEntity e : foes(f, f.pos(), 5)) if (!f.hit.contains(e) && inLane(e, m.from, f.yaw(), 15, 0.95) && e.distanceTo(f.b) < 4.2) { f.hit.add(e); f.cut(e, DMG_MASK, UraniumVesper.DOSE_CUT, new Vec3(d.x * 0.5, 0.25, d.z * 0.5)); }
        }
        if (o == 14) { f.b.setDeltaMovement(Vec3.ZERO); if (p >= 3) blast(f, m.from.add(UraniumBosses.dir(f.yaw()).scale(7)), 2.0, 14, DMG_MASK * 0.7f, hue(f)); }
    }

    /** 16 : pluie de poison : seules deux lumieres vertes protegent, et elles se deplacent. Puis elle fond sur sa proie. */
    static void rain(UraniumVesper f, Mem m) {
        int t = f.t;
        if (t == 6) fx(f, UraniumBosses.TITLE, f.pos(), 37, 0, 0, 80, hue(f));
        if (t < 100) f.b.setDeltaMovement(0, f.b.getDeltaMovement().y, 0);
        if (t == 14) {
            m.c = UraniumArenas.in(f.l) ? floor(f, UraniumArenas.nearest(f.pos())) : floor(f, f.pos());
            m.yaw = f.rnd.nextInt(360);
            fx(f, UraniumBosses.LIFT, m.c, 24, -1, 0, 92, hue(f));
            snd(f, f.pos(), "entity.elder_guardian.curse", 2, 1.2);
        }
        if (t >= 20 && t < 104) {
            m.yaw += 1.5f;
            m.spots.clear();
            for (int i = 0; i < 2; i++) m.spots.add(floor(f, m.c.add(UraniumBosses.dir(m.yaw + i * 180).scale(8.5))));
            if (t % 4 == 0) for (Vec3 s : m.spots) fx(f, UraniumBosses.ANCHOR, s, 2.6, 0, 0, 7, CURE);
            if (t >= 38 && t % 6 == 0) for (ServerPlayer q : players(f, 40)) {
                boolean ok = false;
                for (Vec3 s : m.spots) if (q.position().subtract(s).horizontalDistance() < 2.9) ok = true;
                if (!ok) { UraniumVesper.dose(q, 7.5f); UraniumBossArt.burst(f.l, "hit", q.position().add(0, 0.9, 0), Vec3.ZERO, 0.6, hue(f)); }
            }
            if (t % 3 == 0) for (int i = 0; i < 4; i++) { Vec3 q = floor(f, m.c.add(UraniumBosses.dir(f.rnd.nextInt(360)).scale(f.rnd.nextDouble() * 20))); UraniumBosses.parts(f.l, ParticleTypes.CHERRY_LEAVES, q.add(0, 7, 0), 3, 1.5, 0.02); fx(f, UraniumBosses.RING, q, 0.1, 0.9, 0.2, 6, hue(f)); }
            if (t % 12 == 0) snd(f, m.c, "weather.rain", 1.2, 0.7);
        }
        if (t == 102) { m.from = f.pos(); aim(f, m, 5); fx(f, UraniumBosses.CIRCLE, m.to, 3.6, 0, 0, 16, hue(f)); snd(f, f.pos(), "entity.breeze.jump", 2.5, 0.9); }
        if (t > 102 && t < 118) { f.face(24); fly(f, m, (t - 102) / 16.0, 6); }
        if (t == 118) {
            land(f);
            Vec3 c = floor(f, f.pos());
            for (LivingEntity e : foes(f, c, 4.6)) if (e.position().subtract(c).horizontalDistance() < 3.8) f.cut(e, DMG_DIVE, UraniumVesper.DOSE_BIG, e.position().subtract(c).multiply(0.3, 0, 0.3).add(0, 0.6, 0));
            f.shock(c, 2, 17, 0.62, 9, hue(f));
            fx(f, UraniumBosses.PILLAR, c, 1.4, 14, 0, 12, hue(f));
            fx(f, UraniumBosses.SPHERE, c.add(0, 1, 0), 0.4, 5, 0, 10, WHITE);
            snd(f, c, "item.mace.smash_ground_heavy", 2.4, 1.1);
            f.shake(1, 10);
        }
    }

    // ================================================================== Rufus
    /** 24 : les deux moities se referment : il faut rester dans la fente, puis changer de fente. */
    static void halves(UraniumRufus f, Mem m) {
        int t = f.t;
        f.still();
        if (t < 16) f.face(5);
        if (t == 6) fx(f, UraniumBosses.TITLE, f.pos(), 39, 0, 0, 76, hue(f));
        if (t == 16) { m.yaw = f.yaw(); m.c = f.onFloor(f.pos()); }
        for (int i = 0; i < 2; i++) {
            int at = i == 0 ? 54 : 84, warn = i == 0 ? 38 : 24;
            float a = m.yaw + i * 90;
            if (t == at - warn) {
                for (int s = 0; s < 2; s++) {
                    fx(f, UraniumBosses.SECTOR, m.c, a + 90 + s * 180, 78, 30, warn, hue(f));
                    fx(f, UraniumBosses.LINE, m.c, a + s * 180, 30, 2.1, warn, SAFE);
                }
                snd(f, f.pos(), "block.piston.contract", 5, 0.4);
                snd(f, f.pos(), "block.beacon.power_select", 5, 0.5);
            }
            if (t > at - warn && t < at && t % 6 == 0) beat(f, 1 - (at - t) / (double) warn);
            if (t == at) {
                snd(f, m.c, "block.anvil.land", 5, 0.4);
                snd(f, m.c, "entity.generic.explode", 5, 0.6);
                f.shake(2, 20);
                fx(f, UraniumBosses.FLASH, m.c, 0.6, 0, 0, 12, WHITE);
                fx(f, UraniumBosses.RAYS, f.core(), 14, 0, 0, 16, WHITE);
                for (int s = 0; s < 2; s++) for (int k = -2; k <= 2; k++) { Vec3 q = f.onFloor(m.c.add(UraniumBosses.dir(a + 90 + s * 180 + k * 26).scale(9 + Math.abs(k) * 3))); fx(f, UraniumBosses.PILLAR, q, 2.4, 22, 0, 16, hue(f)); UraniumBosses.bolt(f.l, f.core(), q, 10, WHITE); }
                for (LivingEntity e : foes(f, m.c, 31)) if (!inLane(e, m.c, a, 31, 1.9) && !inLane(e, m.c, a + 180, 31, 1.9) && e.position().subtract(m.c).horizontalDistance() < 30) push(f, e, m.c, DMG_HALF, 1.2, 0.8, 30);
            }
        }
    }

    /** 25 : l'eclair bleu : cinq battements, une onde a chaque fois ; la cadence accelere. */
    static void pulse(UraniumRufus f) {
        int t = f.t;
        f.still();
        f.face(3);
        if (t == 8) fx(f, UraniumBosses.IMPLODE, f.core(), 20, 0, 0, 18, hue(f));
        for (int i = 0; i < 5; i++) {
            int at = 26 + i * 16;
            if (t == at - 6) snd(f, f.pos(), "block.note_block.bell", 5, 0.8 + i * 0.15);
            if (t != at) continue;
            f.shock(f.onFloor(f.pos()), 3, 32, 0.62 + i * 0.09, DMG_PULSE, i % 2 == 0 ? hue(f) : WHITE);
            fx(f, UraniumBosses.SPHERE, f.core(), 2, 9, 0, 9, hue(f));
            fx(f, UraniumBosses.FLASH, f.pos(), 0.22, 0, 0, 6, hue(f));
            beat(f, 0.4 + i * 0.12);
            snd(f, f.pos(), "entity.warden.sonic_boom", 2, 0.8 + i * 0.1);
            for (ServerPlayer q : f.foes(40)) if (i % 2 == 1) blast(f, q.position(), 2.6, 15, DMG_PULSE + 2, hue(f));
        }
    }

    /** 26 : trois electrons sur leurs orbites, de plus en plus vite ; on passe entre les tours. */
    static void electrons(UraniumRufus f, Mem m) {
        int t = f.t;
        f.still();
        f.face(2);
        double[] rad = {8, 14, 20.5};
        if (t == 10) { m.c = f.onFloor(f.pos()); m.yaw = f.yaw(); for (double r : rad) fx(f, UraniumBosses.RING, m.c, r - 0.4, r, 0.3, 26, hue(f)); snd(f, f.pos(), "block.beacon.activate", 5, 1.4); }
        if (t == 22) for (int i = 0; i < 6; i++) { Entity e = prop(f, m); if (e != null) { show(f, e, m.c.add(0, 1.6, 0), Blocks.SEA_LANTERN, 1.7, 1.7, 1.7, 0, 0, 0); f.l.addFreshEntity(e); } }
        if (t < 22 || t > 146) return;
        double k = (t - 22) / 124.0, turn = (t - 22) * 3.0 + 190 * k * k;
        for (int i = 0; i < 6 && i < m.props.size(); i++) {
            int ring = i / 2;
            float a = (float) (m.yaw + (ring % 2 == 0 ? 1 : -1) * turn * (1.35 - ring * 0.2) + (i % 2) * 180 + ring * 50);
            Vec3 q = f.onFloor(m.c.add(UraniumBosses.dir(a).scale(rad[ring]))).add(0, 1.4, 0);
            show(f, m.props.get(i), q, Blocks.SEA_LANTERN, 1.7, 1.7, 1.7, t * 0.3, t * 0.2, 1);
            if (t % 3 == 0) { fx(f, UraniumBosses.SPHERE, q, 0.9, 1.7, 0, 5, hue(f)); UraniumBosses.parts(f.l, ParticleTypes.ELECTRIC_SPARK, q, 6, 0.5, 0.2); }
            if (t % 9 == ring * 3) UraniumBosses.bolt(f.l, q, f.core(), 5, hue(f));
            for (LivingEntity e : foes(f, q, 2.6)) if (e.position().add(0, 1, 0).distanceTo(q) < 2.0 && m.burned.getOrDefault(e, -99) < t - 14) { m.burned.put(e, t); push(f, e, q, DMG_ELECTRON, 1.0, 0.6, 20); snd(f, q, "entity.lightning_bolt.impact", 2, 1.2); }
        }
        if (t % 16 == 0) snd(f, f.pos(), "block.beacon.ambient", 4, 1 + k);
        if (t % 26 == 0) for (ServerPlayer q : f.foes(40)) blast(f, q.position().add(q.getDeltaMovement().multiply(8, 0, 8)), 2.6, 20, DMG_PULSE + 3, hue(f));
        if (t == 146) { for (Entity e : m.props) e.discard(); m.props.clear(); f.shock(m.c, 3, 32, 0.8, DMG_PULSE, WHITE); fx(f, UraniumBosses.FLASH, m.c, 0.4, 0, 0, 10, WHITE); }
    }
}
