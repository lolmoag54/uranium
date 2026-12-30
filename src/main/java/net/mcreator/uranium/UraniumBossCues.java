package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/**
 * Mise en scene des attaques des boss (demande du 2026-12-30 : « retravaille les attaques des boss pour les rendre plus stylees »). Code personnalise verrouille.
 *
 * play() est appele apres chaque tick d'une attaque (Fight.act et shade, UraniumUriel, UraniumYlem). Il ajoute des sceaux, des eclats, des croissants et des marques.
 * Rien ici ne blesse, ne pousse, ni ne change un minutage : tout cela reste dans les classes de combat.
 *
 *  - Coups d'arme : BEATS donne l'instant de chaque coup d'une table de lame. swings() lit la table et place l'eclat qui previent,
 *    le croissant couche dans le sens du coup, et la marque si la pointe finit au sol. Une nouvelle table demande une ligne dans BEATS.
 *  - Grandes attaques : une ligne par instant, dans la methode du boss.
 */
final class UraniumBossCues {
    private static final int WHITE = 0xF8FBFF;
    // boss en cours (un seul fil : celui du serveur)
    private static UraniumBosses.Fight f;
    private static ServerLevel l;
    private static int t, c;
    private static double H;

    static void play(UraniumBosses.Fight x, int atk, int tick) {
        if (atk == 0 || x.atk != atk || x.t != tick || x.b.isRemoved()) return; // l'attaque vient de finir
        f = x;
        l = x.l;
        t = tick;
        c = x.color();
        H = x.b.getBbHeight();
        swings(table(x, atk));
        switch (UraniumBossArt.of(x.b)) {
            case UraniumBossArt.VAELKOR -> vaelkor(atk);
            case UraniumBossArt.DONAR -> donar(atk);
            case UraniumBossArt.BAKEL -> bakel(atk);
            case UraniumBossArt.ORLOGAR -> orlogar(atk);
            case UraniumBossArt.VESPER -> vesper(atk);
            case UraniumBossArt.RUFUS -> rufus(atk);
            case UraniumBossArt.URIEL -> uriel(atk);
            case UraniumBossArt.YLEM -> ylem(atk);
            default -> { }
        }
        if (UraniumFury.mine(x, atk) && atk == UraniumFury.last(x)) lastForm();
    }

    // ================================================================== outils
    private static Vec3 at(double front, double right, double up) { return UraniumBosses.local(f.pos(), f.yaw(), front, right, up); }
    private static Vec3 floor(Vec3 p) { return UraniumFury.floor(f, p); }
    private static void fx(int kind, Vec3 p, double a, double b, double d, int dur, int color) { UraniumBosses.fx(l, kind, p, a, b, d, dur, color); }

    /** Sceau dresse derriere le boss. */
    private static void back(double r, int life) { UraniumBossArt.glyph(l, at(-H * 0.26, 0, H * 0.62), r, f.yaw(), 0, life, c); }
    /** Sceau couche dans le ciel, au-dessus d'un point : ce qui en tombe vient de lui. */
    private static void sky(Vec3 p, double up, double r, int life) { UraniumBossArt.glyph(l, p.add(0, up, 0), r, f.yaw(), 90, life, c); }
    /** Sceau trace sous les pieds du boss. */
    private static void low(double r, int life) { UraniumBossArt.glyph(l, floor(f.pos()).add(0, 0.1, 0), r, f.yaw(), 90, life, c); }
    /** Sceau traverse par un coup ou un tir. */
    private static void gate(double front, double right, double up, double r, int life) { UraniumBossArt.glyph(l, at(front, right, up), r, f.yaw(), 0, life, c); }
    /** Colonnes en couronne. */
    private static void crown(Vec3 p, double r, int n, double w, double h, int dur, int color) {
        for (int i = 0; i < n; i++) fx(UraniumBosses.PILLAR, floor(p.add(UraniumBosses.dir(i * 360f / n + 12).scale(r))), w, h, 0, dur, color);
    }
    /** Traits de lumiere au ras du sol, en etoile. */
    private static void spokes(Vec3 p, double r, int n, int dur, int color) {
        for (int i = 0; i < n; i++) {
            Vec3 d = UraniumBosses.dir((i + 0.6f * f.rnd.nextFloat()) * 360f / n);
            double q = r * (0.7 + 0.5 * f.rnd.nextDouble());
            fx(UraniumBossArt.DART, p.add(d.x * 0.6, 0.2, d.z * 0.6), d.x * q, 0.15 + q * 0.1 * f.rnd.nextDouble(), d.z * q, (int) Math.min(38, 9 + r * 1.1) << 8 | dur + f.rnd.nextInt(5), color);
        }
    }
    /** Croissants lances en eventail devant le boss. */
    private static void fan(int n, double gap, double way, double size, double up, double roll) {
        for (int i = 0; i < n; i++) UraniumBossArt.crescent(l, at(1, 0, up), UraniumBosses.dir((float) (f.yaw() + (i - (n - 1) / 2.0) * gap)).scale(way), size, roll, 9, c);
    }
    /** Pile de sceaux de plus en plus petits, relies par un fil. */
    private static void tower(Vec3 p, double r, double up, int n, int life) {
        for (int i = 0; i < n; i++) sky(p, 1.2 + up * i, r * (1 - i * 0.24), life);
        fx(UraniumBosses.BEAM, p.add(0, 0.3, 0), 0, 1 + up * (n - 1), 0, 14 << 8 | Math.min(250, life), c);
    }
    private static void scar(Vec3 p, double r, int life) { UraniumBossArt.scar(l, floor(p), r, life, c); }
    private static void cry(String role, double pitch) { UraniumBossArt.cry(l, f.pos(), role, 3, (float) pitch); }

    // ================================================================== coups d'arme
    /** Un mouvement de lame : premier tick, plus rapide, dernier ; roulis du croissant ; portee et hauteur de la pointe. */
    private record Strike(int from, int peak, int to, double roll, double reach, double height, boolean thrust, boolean ground) {}
    private static final Map<short[], List<Strike>> STRIKES = new IdentityHashMap<>();
    /** Tick le plus rapide de chaque coup qui touche ; negatif : un estoc. */
    private static final Map<short[], int[]> BEATS = new IdentityHashMap<>();
    static {
        BEATS.put(UraniumBosses.Blade.COMBO, new int[]{14, 26, 41}); BEATS.put(UraniumBosses.Blade.THRUST, new int[]{-21}); BEATS.put(UraniumBosses.Blade.LEAP, new int[]{27}); BEATS.put(UraniumBosses.Blade.WAVE, new int[]{20}); BEATS.put(UraniumBosses.Blade.SPIN, new int[]{12});
        BEATS.put(UraniumDonar.Blade.COMBO, new int[]{14, 28, 43}); BEATS.put(UraniumDonar.Blade.LEAP, new int[]{31}); BEATS.put(UraniumDonar.Blade.SPIN, new int[]{18});
        BEATS.put(UraniumOrlogar.Blade.COMBO, new int[]{14, 28, 43}); BEATS.put(UraniumOrlogar.Blade.THRUST, new int[]{-21});
        BEATS.put(UraniumVesper.Blade.FLURRY, new int[]{12, 18, 24, 30}); BEATS.put(UraniumVesper.Blade.DASHES, new int[]{18, 34, 50}); BEATS.put(UraniumVesper.Blade.VANISH, new int[]{-47}); BEATS.put(UraniumVesper.Blade.WALTZ, new int[]{33});
        BEATS.put(UraniumRufus.Tab.LANCE, new int[]{18, 34, -52}); BEATS.put(UraniumRufus.Tab.BLINK, new int[]{18}); BEATS.put(UraniumRufus.Tab.COUNTER, new int[]{6});
    }

    static short[] table(UraniumBosses.Fight x, int a) {
        return x instanceof UraniumBosses.Vaelkor ? UraniumBosses.Blade.table(a) : x instanceof UraniumDonar ? UraniumDonar.table(a) : x instanceof UraniumOrlogar ? UraniumOrlogar.table(a) : x instanceof UraniumVesper ? UraniumVesper.table(a) : x instanceof UraniumRufus ? UraniumRufus.trail(x.b, a) : null;
    }

    /** Autour de chaque instant de BEATS, la duree du mouvement, son roulis et sa portee. */
    private static List<Strike> read(short[] v) {
        List<Strike> o = new ArrayList<>();
        int n = v.length / 6 - 1;
        double far = 0;
        for (int i = 0; i <= n; i++) far = Math.max(far, UraniumBosses.Blade.at(v, i, true, Vec3.ZERO, 0).horizontalDistance());
        for (int beat : BEATS.getOrDefault(v, new int[0])) {
            int peak = Math.min(n, Math.abs(beat)), a = peak, z = peak;
            while (a > 1 && speed(v, a - 1) >= far * 0.2) a--;
            while (z < n && speed(v, z + 1) >= far * 0.2) z++;
            Vec3 p = UraniumBosses.Blade.at(v, peak, true, Vec3.ZERO, 0), d = p.subtract(UraniumBosses.Blade.at(v, peak - 1, true, Vec3.ZERO, 0));
            o.add(new Strike(a, peak, z, Math.atan2(d.y, -d.x), Math.max(p.horizontalDistance(), far * 0.6), p.y, beat < 0, UraniumBosses.Blade.at(v, z, true, Vec3.ZERO, 0).y < 0.9));
        }
        return o;
    }
    private static double speed(short[] v, int i) { return UraniumBosses.Blade.at(v, i, true, Vec3.ZERO, 0).distanceTo(UraniumBosses.Blade.at(v, i - 1, true, Vec3.ZERO, 0)); }

    private static void swings(short[] v) {
        if (v == null) return;
        for (Strike s : STRIKES.computeIfAbsent(v, UraniumBossCues::read)) {
            if (t == Math.max(1, s.from - 5)) UraniumBossArt.glint(l, UraniumBosses.Blade.at(v, t, true, f.pos(), f.yaw()), 0.5 + H * 0.22, c);
            if (s.to - s.from > 9) { // la lame tourne sans s'arreter : un croissant tous les quatre ticks, vers l'exterieur
                if (t >= s.from && t <= s.to && (t - s.from) % 4 == 1) {
                    Vec3 tip = UraniumBosses.Blade.at(v, t, true, f.pos(), f.yaw()), d = tip.subtract(f.pos()).multiply(1, 0, 1).normalize();
                    UraniumBossArt.crescent(l, f.pos().add(0, tip.y - f.pos().y, 0), d.scale(2.4), s.reach * 0.95, 0, 7, c);
                }
                continue;
            }
            if (t == s.peak) {
                Vec3 d = UraniumBosses.dir(f.yaw());
                if (s.thrust) {
                    fx(UraniumBosses.BEAM, at(1, 0, s.height), d.x * (s.reach + 3), 0, d.z * (s.reach + 3), 34 << 8 | 6, c);
                    for (int i = 0; i < 3; i++) gate(s.reach + i * 1.7, 0, s.height, 1.5 - i * 0.35, 10 + i * 2);
                } else UraniumBossArt.crescent(l, at(0.6, 0, Math.max(s.height, H * 0.3)), d.scale(2.6 + H * 0.35), s.reach, s.roll, 8, c);
            }
            if (t == s.to && s.ground) {
                Vec3 p = floor(UraniumBosses.Blade.at(v, t, true, f.pos(), f.yaw()));
                scar(p, 0.6 + H * 0.42, 80);
                spokes(p, 1.4 + H * 0.5, 5, 7, c);
            }
        }
    }

    // ================================================================== communs
    /** Entree en scene, changement de phase, posture brisee. */
    private static void grand(int atk, int intro, int phase, int stagger, int boom, double r) {
        if (atk == intro && t == boom - 14) back(r, 54);
        if (atk == intro && t == boom || atk == phase && t == boom) { crown(f.pos(), r * 1.35, 8, 0.5 + H * 0.08, H * 2.6, 20, c); scar(f.pos(), r * 1.7, 160); }
        if (atk == phase && t == Math.max(2, boom - 34)) tower(floor(f.pos()), r * 1.25, H * 0.62, 3, 40);
        if (atk == phase && t == boom) { back(r * 1.35, 44); spokes(floor(f.pos()), r * 3.2, 9, 14, WHITE); }
        if (atk == stagger && t == 1) { fx(UraniumBossArt.FLARE, at(0.4, 0, H * 0.6), 1.2 + H * 0.6, 0, 0, 12, WHITE); back(r * 0.8, 12); }
    }

    /** Derniere forme (UraniumFury.lastForm) : trois sceaux montent au-dessus de lui, puis tout eclate. */
    private static void lastForm() {
        int mark = UraniumFury.mark(f);
        double k = f instanceof UraniumRufus ? 1.8 : 1;
        if (t == mark - 40) tower(floor(f.pos()), 5.2 * k, 3.4 * k, 4, 42);
        if (t == mark - 18) back(3.6 * k, 22);
        if (t == mark) { crown(f.pos(), 7 * k, 12, 0.5 + 0.3 * k, 16 * k, 24, c); spokes(floor(f.pos()), 15 * k, 12, 16, WHITE); scar(f.pos(), 8.5 * k, 220); back(5 * k, 50); }
        if (t == mark + 10) crown(f.pos(), 12 * k, 14, 0.35 + 0.3 * k, 9 * k, 18, c);
    }

    // ================================================================== Vaelkor : corium et trefle
    private static void vaelkor(int a) {
        grand(a, UraniumBosses.INTRO, UraniumBosses.PHASE, UraniumBosses.STAGGER, a == UraniumBosses.INTRO ? 40 : 47, 3.6);
        switch (a) {
            case UraniumBosses.COMBO -> { if (t == 30) back(2.6, 14); }
            case UraniumBosses.THRUST -> { if (t == 6) gate(3.4, 0, 1.9, 1.5, 15); }
            case UraniumBosses.LEAP -> {
                if (t == 19 && f.to != null) sky(f.to, 9.5, 3.6, 11);
                if (t > 19 && t < 28) fx(UraniumBosses.BEAM, f.pos().add(0, 2, 0), -f.b.getDeltaMovement().x * 1.4, 2.6, -f.b.getDeltaMovement().z * 1.4, 60 << 8 | 5, c);
                if (t == 28) { crown(f.pos(), 3.6, 7, 0.5, 5.5, 13, c); scar(f.pos(), 4.8, 120); spokes(floor(f.pos()), 6, 7, 9, WHITE); }
            }
            case UraniumBosses.WAVE -> { if (t == 10) back(2.8, 14); if (t == 20) fan(f.two ? 3 : 1, 22, 9, 3.2, 1.2, 0); }
            case UraniumBosses.RAIN -> { if (t == 12) { sky(floor(f.target == null ? f.pos() : f.target.position()), 14, 9, 46); back(2.6, 40); } }
            case UraniumBosses.CRIT -> {
                if (t == 12) tower(floor(f.pos()), 6.5, 2.9, 4, 62);
                if (t == 40) back(4.2, 34);
                if (t == 72) { crown(f.pos(), 8, 12, 1.1, 14, 24, c); spokes(floor(f.pos()), 17, 14, 16, WHITE); scar(f.pos(), 11, 260); }
            }
            case UraniumBosses.SPIN -> { if (t == 7) low(3.6, 28); }
            case UraniumBosses.CLAW -> { if (t == 18) { Vec3 p = at(2.2, -0.7, 0); for (int i = -1; i <= 1; i++) UraniumBossArt.crescent(l, at(0.4, i * 1.1 - 0.7, 2.6), UraniumBosses.dir(f.yaw()).scale(2.6).add(0, -2.2, 0), 2.4, Math.PI / 2, 8, c); scar(p, 3.4, 110); } }
            case UraniumBosses.STEP -> { if (t == 1) fx(UraniumBossArt.FLARE, at(0, 0, 2), 2.6, 0, 0, 7, c); }
            case 14 -> { if (t == 12 && f.target != null) sky(floor(f.target.position()), 10, 6.8, 48); }
            case 15 -> { if (t == 20) { low(5.5, 62); back(3.6, 60); scar(f.pos(), 4.5, 140); } }
            case 16 -> { int o = (f.t - 12) % 40; if (f.t >= 12 && f.t < 132 && o == 14) sky(UraniumFury.mem(f).to, 11, 4, 12); if (f.t >= 12 && f.t < 132 && o == 25) { scar(f.pos(), 5.2, 130); spokes(floor(f.pos()), 7, 9, 10, WHITE); } }
            default -> { }
        }
    }

    // ================================================================== Donar : bobines, runes et foudre
    private static void donar(int a) {
        grand(a, UraniumDonar.INTRO, UraniumDonar.PHASE, UraniumDonar.STAGGER, a == UraniumDonar.INTRO ? 40 : 47, 4);
        switch (a) {
            case UraniumDonar.COMBO -> { if (t == 33) sky(f.pos(), 7.5, 2.8, 12); if (t == 43) spokes(floor(at(3.6, 0, 0)), 5.5, 9, 9, WHITE); }
            case UraniumDonar.THROW -> { if (t == 9) gate(2.6, 1, 2.4, 2, 14); if (t == 18) for (int i = 0; i < 3; i++) gate(5 + i * 3.6, 0, 1.5, 1.7 - i * 0.3, 14 + i * 3); if (t == 40) gate(2.2, 1, 2.8, 1.8, 10); }
            case UraniumDonar.LEAP -> { if (t == 21 && f.to != null) sky(f.to, 10, 4.2, 12); if (t == 31) { crown(f.pos(), 4, 6, 0.5, 9, 12, c); scar(f.pos(), 5.2, 120); spokes(floor(f.pos()), 8, 11, 10, WHITE); } }
            case UraniumDonar.BOLTS -> { if (t == 12) { sky(f.pos(), 9.5, 7.5, 46); back(3, 44); } }
            case UraniumDonar.RODS -> { if (t == 16) { back(3.2, 60); scar(at(2.6, 0.6, 0), 3.6, 100); } if (t == 18 && f instanceof UraniumDonar d && d.rodsAt != null) UraniumBossArt.glyph(l, d.rodsAt.add(0, 0.1, 0), 9.4, f.yaw(), 90, 78, c); }
            case UraniumDonar.SPIN -> { if (t == 9) low(4.6, 42); }
            case UraniumDonar.STORM -> { if (t == 14) { sky(f.pos(), 10, 14, 118); back(4.4, 116); } for (int i = 0; i < 5; i++) if (t == 50 + i * 18) { spokes(floor(f.pos()), 20, 12, 8, i % 2 == 0 ? WHITE : c); crown(f.pos(), 5 + i, 6, 0.45, 9, 10, c); } }
            case UraniumDonar.CLAP -> { if (t == 7) gate(1.9, 0, 3, 2.1, 9); if (t == 15) fan(3, 34, 7.5, 3.4, 1.6, 0); }
            case UraniumDonar.DASH -> { if (t == 1 || t == 5) fx(UraniumBossArt.FLARE, at(0, 0, 2.4), 3.4, 0, 0, 8, WHITE); if (t == 5) back(2.8, 14); }
            case 14 -> { if (t == 18) low(6, 62); }
            case 15 -> { if (t == 17) { scar(f.pos(), 4, 120); back(3.4, 60); } }
            case 16 -> { if (t == 14) sky(f.pos(), 13, 17, 78); if (t == 52) tower(floor(f.pos()), 7, 3.6, 3, 40); if (t == 91) { crown(f.pos(), 9, 12, 0.9, 20, 20, c); scar(f.pos(), 12, 260); } }
            default -> { }
        }
    }

    // ================================================================== Bakel : resine, moules et hexagones
    private static void bakel(int a) {
        grand(a, UraniumBakel.INTRO, UraniumBakel.PHASE, UraniumBakel.STAGGER, a == UraniumBakel.INTRO ? 58 : 46, 4.6);
        switch (a) {
            case UraniumBakel.MAUL -> {
                if (t == 8 || t == 24 || t == 46) UraniumBossArt.glint(l, at(1.2, 1.8, 4.6), 2.2, c);
                if (t == 15) UraniumBossArt.crescent(l, at(0.8, 0, 2), UraniumBosses.dir(f.yaw()).scale(3.8), 5.4, 0.25, 9, c);
                if (t == 31) UraniumBossArt.crescent(l, at(0.8, 0, 2.2), UraniumBosses.dir(f.yaw()).scale(3.8), 5.4, -0.25, 9, c);
                if (t == 53) UraniumBossArt.crescent(l, at(0.8, 1, 3), UraniumBosses.dir(f.yaw()).scale(3), 5.6, Math.PI / 2, 8, c);
                if (t == 55) { Vec3 p = at(5.2, 1.1, 0); scar(p, 4.2, 150); crown(p, 2.8, 6, 0.5, 4, 12, c); }
            }
            case UraniumBakel.LUNGE -> {
                if (t == 12) gate(2.8, 0.8, 2.4, 2.1, 14);
                if (t == 25) for (int i = 0; i < 3; i++) gate(6 + i * 4, 0, 2, 2 - i * 0.35, 12 + i * 3);
                if (t == 47) { UraniumBossArt.crescent(l, at(0.5, 0, 2), UraniumBosses.dir(f.yaw()).scale(3.4), 7.6, 0, 9, c); UraniumBossArt.crescent(l, at(0.5, 0, 2.6), UraniumBosses.dir(f.yaw()).scale(2.2), 6, 0.2, 10, WHITE); }
            }
            case UraniumBakel.MELT -> { if (t == 14) low(4.4, 20); if (t == 56) { crown(f.pos(), 3.6, 9, 0.7, 7, 16, c); scar(f.pos(), 5.4, 180); } }
            case UraniumBakel.SPIT -> { if (t == 3) gate(2.6, 0.6, 3.6, 1.7, 52); }
            case UraniumBakel.CAST -> { if (t == 18) back(4.4, 44); if (t == 34) low(4.2, 24); }
            case UraniumBakel.PRESS -> { if (t == 14) { sky(f.pos(), 13, 17, 108); back(4.6, 100); } for (int s : UraniumBakel.STROKES) if (t == s) spokes(floor(f.pos()), 21, 12, 9, WHITE); }
            case UraniumBakel.SPIN -> { if (t == 6) low(6.4, 52); if (t >= 15 && t <= 56 && t % 5 == 0) UraniumBossArt.crescent(l, f.pos().add(0, 1.7, 0), UraniumBosses.dir(t * 63).scale(2.6), 6.2, 0, 7, c); }
            case UraniumBakel.CLAP -> { if (t == 3) for (int s = -1; s <= 1; s += 2) UraniumBossArt.glyph(l, at(2.4, s * 2.8, 2.8), 2.6, f.yaw() + 90, 0, 12, c); if (t == 14) fan(3, 38, 6.4, 4.2, 2, 0); }
            case UraniumBakel.OOZE -> { if (t % 4 == 1 && t < 16) scar(f.pos(), 2, 50); }
            case UraniumBakel.THREADS -> { if (t == 5) gate(2.4, 0, 3.4, 2.4, 40); if (t == 60) scar(at(5.2, 1.1, 0), 4.4, 150); }
            case UraniumBakel.BOIL -> { if (t == 20) { low(8.5, 66); scar(f.pos(), 4.6, 160); } }
            case UraniumBakel.MOULD -> { if (t == 4) { back(5.4, 70); sky(f.pos(), 12, 9, 70); } }
            default -> { }
        }
    }

    // ================================================================== Orlogar : cadran, engrenages, heures
    private static void orlogar(int a) {
        grand(a, UraniumOrlogar.INTRO, UraniumOrlogar.PHASE, UraniumOrlogar.STAGGER, a == UraniumOrlogar.INTRO ? 40 : 51, 4);
        switch (a) {
            case UraniumOrlogar.COMBO -> { if (t == 30) back(2.8, 15); }
            case UraniumOrlogar.THRUST -> { if (t == 8) gate(3.4, 0, 2.2, 1.7, 14); }
            case UraniumOrlogar.PENDULUM -> { if (t == 3) back(4.2, 70); if (t > 18 && t < 86 && t % 15 == 9) UraniumBossArt.crescent(l, at(0.6, 0, 1.8), UraniumBosses.dir(f.yaw()).scale(4.5), 5.4, (t / 15 % 2 == 0 ? 0.35 : -0.35), 9, c); }
            case UraniumOrlogar.GEARS -> { if (t == 6) { gate(2, 0, 2.6, 2.6, 36); back(3, 38); } }
            case UraniumOrlogar.HANDS -> { if (t == 12) { sky(f.pos(), 8.5, 9, 80); back(3.4, 78); } if (t == 18) scar(f.pos(), 3.4, 140); }
            case UraniumOrlogar.CHIMES -> { if (t == 8) sky(floor(f.target == null ? f.pos() : f.target.position()), 11.5, 7, 60); if (t == 70) spokes(floor(f.target == null ? f.pos() : f.target.position()), 8, 12, 10, WHITE); }
            case UraniumOrlogar.ECHO -> { if (t == 8) { back(4.6, 28); low(3.4, 26); } }
            case UraniumOrlogar.MIDNIGHT -> { if (t == 12) { back(7.5, 78); tower(floor(f.pos()), 9, 4, 3, 76); } if (t == 88) { crown(f.pos(), 9, 12, 1.1, 18, 24, c); spokes(floor(f.pos()), 21, 12, 18, WHITE); scar(f.pos(), 12, 260); } }
            case UraniumOrlogar.SKIP -> { if (t == 1) back(2.6, 8); if (t == 6) { back(2.6, 14); fx(UraniumBossArt.FLARE, at(0, 0, 2.4), 3.6, 0, 0, 8, WHITE); } }
            case 14 -> { if (t == 16) back(4.4, 52); if (t == 20) sky(floor(UraniumFury.mem(f).c), 7, 9, 44); }
            case 15 -> { if (t == 12) { back(3.8, 46); sky(floor(f.target == null ? f.pos() : f.target.position()), 17, 10, 60); } }
            case 16 -> { if (t == 14) { back(6, 112); sky(f.pos(), 12, 14, 112); } if (t == 128) { crown(f.pos(), 9, 12, 1, 18, 22, c); scar(f.pos(), 10, 240); } }
            default -> { }
        }
    }

    // ================================================================== Vesper : encre, epines et masques
    private static void vesper(int a) {
        grand(a, UraniumVesper.INTRO, UraniumVesper.PHASE, UraniumVesper.STAGGER, a == UraniumVesper.INTRO ? 40 : 47, 3.3);
        switch (a) {
            case UraniumVesper.FLURRY -> { if (t == 26) back(2.4, 14); if (t == 38) for (int s = -1; s <= 1; s += 2) UraniumBossArt.crescent(l, at(0.8, 0, 1.6), UraniumBosses.dir(f.yaw()).scale(3.4), 3.6, s * Math.PI / 4, 10, s > 0 ? WHITE : c); }
            case UraniumVesper.DASHES -> { if (t == 3) low(2.4, 40); if (Math.abs(f.b.getDeltaMovement().x) + Math.abs(f.b.getDeltaMovement().z) > 1.4) UraniumBossArt.crescent(l, f.pos().add(0, 1.4, 0), f.b.getDeltaMovement().multiply(0.5, 0, 0.5), 2.6, t % 2 == 0 ? 0.7 : -0.7, 11, c); }
            case UraniumVesper.FAN -> { if (t == 8) { gate(1.2, 0, 1.6, 2, 26); back(2.4, 26); } }
            case UraniumVesper.VIALS -> { if (t == 6) back(2.8, 36); }
            case UraniumVesper.VANISH -> { if (t == 12) { fx(UraniumBossArt.FLARE, at(0, 0, 1.7), 3.4, 0, 0, 9, c); scar(f.pos(), 2.2, 60); } if (t == 38) back(2.5, 12); }
            case UraniumVesper.WALTZ -> { if (t == 8) { low(3.6, 68); sky(f.pos(), 5.6, 3, 66); } }
            case UraniumVesper.DOUBLES -> { if (t == 8) { back(4, 30); low(3.6, 30); } }
            case UraniumVesper.FINALE -> { if (t == 22) sky(f.pos(), 12, 16, 116); if (t == 137) sky(floor(f.pos()), 0.2, 6, 16); if (t == 154) { crown(f.pos(), 4.6, 9, 0.7, 10, 16, c); scar(f.pos(), 7.5, 240); spokes(floor(f.pos()), 11, 11, 13, WHITE); } }
            case UraniumVesper.STEP -> { if (t == 1 || t == 4) fx(UraniumBossArt.FLARE, at(0, 0, 1.7), 2.2, 0, 0, 7, c); }
            case 14 -> { if (t == 4) low(5.2, 66); if (t == 14) sky(f.pos(), 5.4, 4, 54); }
            case 15 -> { int o = (t - 8) % 18; if (t >= 8 && t < 98) { if (o == 0) back(2.5, 11); if (o == 11) UraniumBossArt.crescent(l, at(0, 0, 1.4), UraniumBosses.dir(f.yaw()).scale(5), 3.4, (t / 18 % 2 == 0 ? 0.8 : -0.8), 10, c); } }
            case 16 -> { if (t == 14) sky(UraniumFury.mem(f).c, 14, 19, 92); if (t == 118) { crown(f.pos(), 4, 8, 0.6, 8, 14, c); scar(f.pos(), 5.4, 180); } }
            default -> { }
        }
    }

    // ================================================================== Rufus : deux demi-spheres et l'eclair bleu
    private static void rufus(int a) {
        grand(a, UraniumRufus.INTRO, UraniumRufus.PHASE_TWO, UraniumRufus.STAGGER, a == UraniumRufus.INTRO ? 92 : 60, 7);
        Vec3 core = at(0.6, 0, 4.4);
        switch (a) {
            case UraniumRufus.COMBO -> { if (t == 9 || t == 21 || t == 37) UraniumBossArt.glint(l, at(1.4, t == 21 ? -3 : 3, 5), 3.2, c); if (t == 16 || t == 28) UraniumBossArt.crescent(l, at(1, 0, 3), UraniumBosses.dir(f.yaw()).scale(5), 6.4, t == 16 ? 0.2 : -0.2, 9, c); if (t == 45) { Vec3 p = at(5.2, 0, 0); scar(p, 5.4, 160); spokes(floor(p), 8, 9, 10, WHITE); } }
            case UraniumRufus.STOMP -> { if (t == 5) low(4.6, 13); if (t == 17) { scar(f.pos(), 6, 150); spokes(floor(f.pos()), 9, 9, 10, WHITE); } }
            case UraniumRufus.LEAP -> { if (t == 21 && f.to != null) sky(f.to, 16, 6.4, 12); if (t == 32) { crown(f.pos(), 6, 9, 0.9, 11, 16, c); scar(f.pos(), 8, 200); spokes(floor(f.pos()), 12, 11, 12, WHITE); } }
            case UraniumRufus.GUARD -> { if (t == 7) gate(2.6, 0, 4.2, 4, 38); }
            case UraniumRufus.COUNTER -> { if (t == 1) gate(2.4, 0, 4.4, 4.4, 7); if (t == 7) UraniumBossArt.crescent(l, at(1, 0, 3), UraniumBosses.dir(f.yaw()).scale(7), 7.4, 0, 10, WHITE); }
            case UraniumRufus.BEAM -> { if (t == 4) { gate(2.8, 0, 4.4, 3, 84); gate(4.2, 0, 4.4, 2, 82); } }
            case UraniumRufus.METEORS -> { if (t == 14) { back(7, 60); sky(f.pos(), 20, 14, 90); } }
            case UraniumRufus.BRICKS -> { if (t == 8) back(6, 44); }
            case UraniumRufus.LANCE -> { if (t == 44) gate(5, 0, 4, 3, 12); if (t == 50) for (int i = 0; i < 4; i++) gate(8 + i * 3.4, 0, 3.4, 3 - i * 0.45, 12 + i * 2); }
            case UraniumRufus.IMPALE -> { if (t == 8) low(6, 30); if (t == 22) { scar(f.pos(), 6.5, 200); back(6.5, 40); } }
            case UraniumRufus.COLLAPSE -> { if (t == 24) { scar(f.pos(), 7.5, 160); back(7, 40); } }
            case UraniumRufus.GRAVITY -> { if (t == 24) { low(9, 56); sky(f.pos(), 19, 13, 54); } }
            case UraniumRufus.SHADOWS -> { if (t == 6) { back(8, 46); low(6.5, 44); } }
            case UraniumRufus.NOVA -> { if (t == 26) tower(floor(f.pos()), 13, 5.4, 4, 112); if (t == 70) back(8.5, 68); if (t == 140) { crown(f.pos(), 14, 14, 0.9, 30, 30, c); spokes(floor(f.pos()), 32, 16, 26, WHITE); scar(f.pos(), 18, 400); } }
            case UraniumRufus.CROSS -> { if (t == 6) { back(7.5, 122); low(8, 124); } }
            case UraniumRufus.PHASE_THREE -> { if (t == 36) tower(floor(f.pos()), 10, 4.6, 4, 44); if (t == 80) { crown(f.pos(), 11, 12, 0.9, 22, 26, c); scar(f.pos(), 14, 300); back(8.5, 60); } }
            case 24 -> { if (t == 14) sky(f.pos(), 16, 16, 72); }
            case 25 -> { if (t == 8) { UraniumBossArt.glyph(l, core, 5, f.yaw(), 0, 90, c); low(8, 88); } }
            case 26 -> { if (t == 10) { low(9, 138); back(7.5, 136); } }
            default -> { }
        }
    }

    // ================================================================== Uriel : lumiere, rosaces, plumes
    private static final int[][] CUTS = {{UraniumUriel.LITANY, 22, 45, 73, 99}, {UraniumUriel.SANCTUS, 21, 46, 76}, {UraniumUriel.APOCALYPSE, 14, 19, 45, 68, 75, 107}, {UraniumUriel.SPLIT, 42, 90}};

    private static void uriel(int a) {
        for (int[] q : CUTS) if (q[0] == a) for (int i = 1; i < q.length; i++) { // ses deux epees n'ont pas de table : les instants viennent de swing()
            if (t == q[i] - 6) UraniumBossArt.glint(l, at(1.5, i % 2 == 0 ? -2.6 : 2.6, 5.6), 3, WHITE);
            if (t == q[i] + 3) UraniumBossArt.crescent(l, at(1, 0, 2.6), UraniumBosses.dir(f.yaw()).scale(6), a == UraniumUriel.SPLIT ? 10 : 6.4, i == 3 ? Math.PI / 2 : i % 2 == 0 ? 0.35 : -0.35, 10, c);
        }
        switch (a) {
            case UraniumUriel.LITANY -> { if (t == 62) back(4.4, 22); if (t == 77) { Vec3 p = at(6.6, 0, 0); scar(p, 4, 160); spokes(floor(p), 7, 8, 10, WHITE); } }
            case UraniumUriel.VESPER -> { if (t == 12) gate(3, 0, 2.6, 2.8, 16); if (t == 28) for (int i = 0; i < 4; i++) gate(3 + i * 3.4, 0, 2.2, 2.4 - i * 0.3, 14 + i * 2); }
            case UraniumUriel.STATIONS -> { if (t == 16) { back(6, 74); sky(f.pos(), 13, 11, 72); } }
            case UraniumUriel.ANGELUS -> { if (t == 20) back(6.5, 92); if (t == 28) scar(f.pos(), 5, 200); if (t == 56 || t == 80 || t == 104) { low(6.5, 18); crown(f.pos(), 5.5, 8, 0.6, 14, 14, c); } }
            case UraniumUriel.QUILLS -> { if (t == 10) back(5, 20); }
            case UraniumUriel.ROSE -> { if (t == 6) { back(9, 104); sky(f.pos(), 17, 15, 102); } }
            case UraniumUriel.TURN -> { if (t == 6) low(5, 26); }
            case UraniumUriel.SANCTUS -> { if (t == 60) back(5, 22); if (t == 79) { Vec3 p = at(5, 0, 0); scar(p, 4.6, 160); spokes(floor(p), 8, 8, 10, WHITE); } }
            case UraniumUriel.ASSUMPTION -> { if (t == 58) { crown(f.pos(), 5, 12, 0.7, 16, 18, c); scar(f.pos(), 8, 240); spokes(floor(f.pos()), 15, 12, 14, WHITE); } }
            case UraniumUriel.TEMPEST -> { if (t == 10) back(6.5, 76); }
            case UraniumUriel.LANCES -> { if (t == 10) back(7.5, 72); }
            case UraniumUriel.CROSS -> { if (t == 12) { back(7.5, 128); low(8, 126); } if (t == 146) scar(at(4, 0, 0), 4.6, 160); }
            case UraniumUriel.NIMBUS -> { if (t == 12) gate(1.6, 0, 3, 3, 18); if (t == 62) gate(1.6, 0, 3, 2.6, 14); }
            case UraniumUriel.GAZE -> { if (t == 24) back(9, 78); if (t == 39) spokes(floor(f.pos()), 16, 12, 12, WHITE); }
            case UraniumUriel.WHEELS -> { if (t == 4) { low(8, 60); back(6, 60); } }
            case UraniumUriel.SILENCE -> { if (t == 18) { back(10, 46); low(9, 44); } if (t == 60) spokes(floor(f.pos()), 20, 14, 12, WHITE); }
            case UraniumUriel.BEAMS -> { if (t == 16) { back(7.5, 92); sky(f.pos(), 16, 12, 90); } }
            case UraniumUriel.ECLIPSE -> { if (t == 4) sky(f.pos(), 17, 14, 80); }
            case UraniumUriel.APOCALYPSE -> { if (t == 56) back(6.5, 26); if (t == 110) { Vec3 p = at(5, 0, 0); scar(p, 7, 240); spokes(floor(p), 14, 12, 14, WHITE); } }
            case UraniumUriel.SPLIT -> { if (t == 10) back(8, 90); if (t == 46 || t == 93) scar(at(9, 0, 0), 5.5, 200); }
            case UraniumUriel.SUNS -> { if (t == 12) { back(9, 112); sky(f.pos(), 18, 17, 110); } }
            case UraniumUriel.COUNTDOWN -> { if (t == 6) { back(10, 212); tower(floor(f.pos()), 11, 5.4, 3, 212); } if (t == 220) { crown(f.pos(), 12, 14, 0.9, 26, 26, c); scar(f.pos(), 16, 300); } }
            case UraniumUriel.KNEEL -> { if (t == 1) { fx(UraniumBossArt.FLARE, at(0.4, 0, 3), 5, 0, 0, 14, WHITE); back(4.5, 14); } }
            default -> { }
        }
    }

    // ================================================================== Ylem : le vide et ses etoiles
    private static void ylem(int a) {
        Vec3 o = f.pos();
        switch (a) {
            case UraniumYlem.INTRO -> { if (t == 34) tower(floor(o), 9, 4.6, 4, 42); if (t == 74) { back(8, 60); crown(o, 9, 12, 1, 24, 26, c); scar(o, 12, 260); } }
            case UraniumYlem.CLEAVE -> {
                if (t == 9 || t == 27 || t == 54) UraniumBossArt.glint(l, at(1.6, t == 27 ? -4 : 4, 8), 3.6, c);
                if (t == 18 || t == 36) UraniumBossArt.crescent(l, at(1, 0, 3), UraniumBosses.dir(f.yaw()).scale(8), 8, t == 18 ? 0.3 : -0.3, 11, c);
                if (t == 46) back(6, 18);
                if (t == 63) { Vec3 p = at(6, 0, 0); scar(p, 6, 220); spokes(floor(p), 11, 10, 12, WHITE); UraniumBossArt.crescent(l, at(1, 0, 4), UraniumBosses.dir(f.yaw()).scale(6), 8, Math.PI / 2, 11, c); }
            }
            case UraniumYlem.IMPALE -> { if (t == 8) gate(4, 0, 4, 3.6, 20); if (t == 26) for (int i = 0; i < 4; i++) gate(8 + i * 4.5, 0, 3.4, 3.2 - i * 0.45, 14 + i * 3); }
            case UraniumYlem.STARFALL -> { if (t == 12) { back(7.5, 66); sky(o, 22, 17, 66); } }
            case UraniumYlem.WELL -> { if (t == 12) { low(8, 62); back(7, 60); } if (t == 72) { spokes(floor(o), 18, 14, 16, WHITE); scar(o, 9, 260); } }
            case UraniumYlem.ORBIT -> { if (t == 6) back(7.5, 130); }
            case UraniumYlem.LANCES -> { if (t == 6) { back(7, 96); low(7, 96); } }
            case UraniumYlem.ECHOES -> { if (t == 4) { back(8, 50); low(7, 48); } }
            case UraniumYlem.GENESIS -> { if (t == 8) { back(9, 114); tower(floor(o), 13, 6, 4, 114); } if (t == 124) { crown(o, 13, 16, 0.9, 34, 32, c); spokes(floor(o), 30, 16, 24, WHITE); scar(o, 17, 360); } }
            case UraniumYlem.BLINK -> { if (t == 2) fx(UraniumBossArt.FLARE, at(0, 0, 4.6), 7, 0, 0, 11, c); if (t == 20) { scar(o, 6.5, 180); spokes(floor(o), 11, 10, 11, WHITE); } }
            case UraniumYlem.SHIFT -> { if (t == 8) tower(floor(o), 10, 5, 3, 32); if (t == 40) { crown(o, 9, 12, 1.1, 24, 24, c); scar(o, 11, 240); back(8, 40); } }
            case UraniumYlem.STAGGER -> { if (t == 1) { fx(UraniumBossArt.FLARE, at(0.4, 0, 5.4), 7, 0, 0, 14, WHITE); back(6, 14); } }
            default -> { }
        }
    }

    private UraniumBossCues() {}
}
