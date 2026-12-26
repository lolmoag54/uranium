package net.mcreator.uranium;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;

import com.google.gson.JsonArray;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Ce qui vit dans l'Empyree (2026-12-23), pendant le combat comme pendant les films : lustres qui se balancent, bannieres, rais de vitraux, colombes,
 * pierres qui tombent, ruines flottantes, yeux du ciel, braises et sable, nuit de Trinity. Dessin seulement : aucun bloc, aucune entite.
 */
final class UraniumDecor {
    /** Vraies textures du jeu pour les pierres, comme les blocs de l'arene. */
    static final String[] TILES = {"calcite", "quartz_bricks", "gold_block", "polished_blackstone_bricks", "gilded_blackstone", "polished_diorite"};
    static final int CALCITE = 0, QUARTZ = 1, GOLD = 2, BLACK = 3, GILDED = 4, DIORITE = 5;

    /** Quads colores accumules : matiere (opaque), pierre (texturee) et lumiere (additif). */
    static final class Ink {
        float[] p = new float[12 * 4096], l = new float[12 * 3072];
        int[] c = new int[4 * 4096], k = new int[4 * 3072];
        final float[][] tp = new float[TILES.length][20 * 512];
        final int[][] tc = new int[TILES.length][512];
        final int[] tn = new int[TILES.length];
        int n, m;
        Vec3 cam = Vec3.ZERO, fw = new Vec3(0, 0, 1), rt = new Vec3(1, 0, 0), up = new Vec3(0, 1, 0), o = Vec3.ZERO;

        void quad(Vec3 a, Vec3 b, Vec3 d, Vec3 e, int ca, int cb, int cd, int ce, boolean add) {
            if (add) {
                if (m * 12 + 12 > l.length) { l = java.util.Arrays.copyOf(l, l.length * 2); k = java.util.Arrays.copyOf(k, k.length * 2); }
                put(l, m * 12, a, b, d, e);
                k[m * 4] = ca; k[m * 4 + 1] = cb; k[m * 4 + 2] = cd; k[m * 4 + 3] = ce;
                m++;
            } else {
                if (n * 12 + 12 > p.length) { p = java.util.Arrays.copyOf(p, p.length * 2); c = java.util.Arrays.copyOf(c, c.length * 2); }
                put(p, n * 12, a, b, d, e);
                c[n * 4] = ca; c[n * 4 + 1] = cb; c[n * 4 + 2] = cd; c[n * 4 + 3] = ce;
                n++;
            }
        }
        void quad(Vec3 a, Vec3 b, Vec3 d, Vec3 e, int col) { quad(a, b, d, e, col, col, col, col, false); }
        void clear() { n = m = 0; java.util.Arrays.fill(tn, 0); }

        /** Face de pierre : morceau (u0, v0, cote w) de la texture k, eclairee par shade. */
        void tile(int k, Vec3 a, Vec3 b, Vec3 d, Vec3 e, float u0, float v0, float w, int shade) {
            int i = tn[k]++;
            if (i * 20 + 20 > tp[k].length) { tp[k] = java.util.Arrays.copyOf(tp[k], tp[k].length * 2); tc[k] = java.util.Arrays.copyOf(tc[k], tc[k].length * 2); }
            tc[k][i] = shade;
            float[] f = tp[k];
            corner(f, i * 20, a, u0, v0 + w);
            corner(f, i * 20 + 5, b, u0 + w, v0 + w);
            corner(f, i * 20 + 10, d, u0 + w, v0);
            corner(f, i * 20 + 15, e, u0, v0);
        }
        private void corner(float[] f, int i, Vec3 q, float u, float v) { f[i] = (float) (q.x + o.x - cam.x); f[i + 1] = (float) (q.y + o.y - cam.y); f[i + 2] = (float) (q.z + o.z - cam.z); f[i + 3] = u; f[i + 4] = v; }

        /** Coordonnees du lieu -> relatives a la camera. */
        private void put(float[] f, int i, Vec3... v) {
            for (Vec3 q : v) { f[i++] = (float) (q.x + o.x - cam.x); f[i++] = (float) (q.y + o.y - cam.y); f[i++] = (float) (q.z + o.z - cam.z); }
        }
        /** Camera dans le repere du lieu. */
        Vec3 eye() { return cam.subtract(o); }
    }

    // ------------------------------------------------------------------ outils
    static double h1(int i, int k) { double x = Math.sin(i * 127.1 + k * 311.7 + 7.3) * 43758.5453; return x - Math.floor(x); }
    static double sm(double a, double b, double x) { double u = Mth.clamp((x - a) / (b - a), 0, 1); return u * u * (3 - 2 * u); }
    static Vec3 v(double x, double y, double z) { return new Vec3(x, y, z); }
    static int c(double r, double g, double b) { return 0xFF000000 | (int) (Mth.clamp(r, 0, 1) * 255) << 16 | (int) (Mth.clamp(g, 0, 1) * 255) << 8 | (int) (Mth.clamp(b, 0, 1) * 255); }
    static int k(int rgb, double k) { return c((rgb >> 16 & 255) / 255.0 * k, (rgb >> 8 & 255) / 255.0 * k, (rgb & 255) / 255.0 * k); }
    static int a(int rgb, double a) { return (int) (Mth.clamp(a, 0, 1) * 255) << 24 | rgb & 0xFFFFFF; }
    static int mix(int a, int b, double t) { return c(Mth.lerp(t, a >> 16 & 255, b >> 16 & 255) / 255, Mth.lerp(t, a >> 8 & 255, b >> 8 & 255) / 255, Mth.lerp(t, a & 255, b & 255) / 255); }
    static double mod(double x, double m) { return x - Math.floor(x / m) * m; }

    /** Balancement laisse par les secousses : amplitude signee. */
    static double swing(double t, List<double[]> shake) { double s = 0; for (double[] q : shake) if (t > q[0]) s += q[1] * Math.exp(-(t - q[0]) / 34) * Math.sin((t - q[0]) * 0.17); return s; }
    static double gust(double t, List<double[]> shake) { double s = 0; for (double[] q : shake) if (t > q[0]) s += q[1] * Math.exp(-(t - q[0]) / 22); return s; }

    static Vec3[] eul(double pitch, double yaw, double roll) {
        org.joml.Quaternionf q = UraniumCinema.Client.eul(pitch, yaw, roll);
        org.joml.Vector3f x = q.transform(new org.joml.Vector3f(1, 0, 0)), y = q.transform(new org.joml.Vector3f(0, 1, 0)), z = q.transform(new org.joml.Vector3f(0, 0, 1));
        return new Vec3[]{v(x.x, x.y, x.z), v(y.x, y.y, y.z), v(z.x, z.y, z.z)};
    }

    static void cube(Ink e, Vec3 p, double rx, double ry, double rz, Vec3[] R, int col) {
        Vec3 X = R[0].scale(rx), Y = R[1].scale(ry), Z = R[2].scale(rz);
        Vec3[][] f = {{X, Y, Z, R[0]}, {Y, Z, X, R[1]}, {Z, X, Y, R[2]}};
        for (Vec3[] q : f) for (int s = -1; s <= 1; s += 2) {
            Vec3 n = q[3].scale(s), o = p.add(q[0].scale(s));
            int cl = k(col, 0.60 + 0.28 * Math.max(0, n.y) + 0.16 * Math.max(0, n.x * 0.5 + n.z * 0.6) - 0.14 * Math.max(0, -n.y));
            e.quad(o.subtract(q[1]).subtract(q[2]), o.add(q[1]).subtract(q[2]), o.add(q[1]).add(q[2]), o.subtract(q[1]).add(q[2]), cl);
        }
    }

    /** Bloc de pierre texture, demi-cote r : meme grain (16 pixels par bloc) que l'arene. */
    static void stone(Ink e, Vec3 p, double r, Vec3[] R, int tex, int seed, double lr, double lg, double lb) {
        Vec3 X = R[0].scale(r), Y = R[1].scale(r), Z = R[2].scale(r);
        Vec3[][] f = {{X, Y, Z, R[0]}, {Y, Z, X, R[1]}, {Z, X, Y, R[2]}};
        float w = (float) Math.max(0.0625, Math.min(1, Math.round(r * 32) / 16.0)), u0 = (float) (Math.floor(h1(seed, 91) * (1 - w) * 16) / 16), v0 = (float) (Math.floor(h1(seed, 92) * (1 - w) * 16) / 16);
        for (Vec3[] q : f) for (int s = -1; s <= 1; s += 2) {
            Vec3 n = q[3].scale(s), o = p.add(q[0].scale(s));
            double k = 0.60 + 0.30 * Math.max(0, n.y) + 0.18 * Math.max(0, n.x * 0.5 + n.z * 0.6) - 0.14 * Math.max(0, -n.y);
            e.tile(tex, o.subtract(q[1]).subtract(q[2]), o.add(q[1]).subtract(q[2]), o.add(q[1]).add(q[2]), o.subtract(q[1]).add(q[2]), u0, v0, w, c(k * lr, k * lg, k * lb));
        }
    }

    static void line(Ink e, Vec3 a, Vec3 b, double w, int col, boolean add, double k0, double k1) {
        Vec3 s = b.subtract(a).cross(a.add(b).scale(0.5).subtract(e.eye()));
        if (s.lengthSqr() < 1e-10) return;
        s = s.normalize().scale(w / 2);
        int c0 = add ? a(col, k0) : 0xFF000000 | col, c1 = add ? a(col, k1) : 0xFF000000 | col;
        e.quad(a.subtract(s), a.add(s), b.add(s), b.subtract(s), c0, c0, c1, c1, add);
    }

    static void glow(Ink e, Vec3 p, double r, int col, double k) {
        Vec3[] n = new Vec3[6];
        for (int i = 0; i < 6; i++) n[i] = p.add(e.rt.scale(r * Math.cos(i * Math.PI / 3))).add(e.up.scale(r * Math.sin(i * Math.PI / 3)));
        for (int i = 0; i < 6; i += 2) e.quad(p, n[i], n[(i + 1) % 6], n[(i + 2) % 6], a(col, k), a(col, 0), a(col, 0), a(col, 0), true);
    }

    /** Grains en suspension autour de la camera, fixes dans le monde. */
    static void dust(Ink e, double t, int n, int col, double size, double vx, double vy, double vz, double B, double k, int seed) {
        Vec3 cam = e.eye();
        for (int i = 0; i < n; i++) {
            double x = mod(h1(i, seed) * B + vx * t + 0.5 * Math.sin(t * 0.031 + i) - cam.x, B) - B / 2, y = mod(h1(i, seed + 1) * B + vy * t + 0.35 * Math.sin(t * 0.043 + i * 2) - cam.y, B) - B / 2, z = mod(h1(i, seed + 2) * B + vz * t + 0.5 * Math.cos(t * 0.027 + i * 3) - cam.z, B) - B / 2;
            if (x * e.fw.x + y * e.fw.y + z * e.fw.z < 0.1) continue;
            double d = Math.sqrt(x * x + y * y + z * z), f = Mth.clamp((B / 2 - Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z)))) / 1.2, 0, 1) * Mth.clamp((d - 0.55) / 0.8, 0, 1);
            if (f <= 0) continue;
            double r = size * (0.5 + 1.1 * h1(i, seed + 4)) * (d < 1.8 ? 1.7 : 1), al = k * f * (0.55 + 0.45 * Math.sin(t * (0.08 + 0.07 * h1(i, 9)) + i * 1.7)) * (d < 1.8 ? 0.55 : 1);
            Vec3 p = cam.add(x, y, z), R = e.rt.scale(r), U = e.up.scale(r);
            int c1 = a(col, al), c0 = a(col, 0);
            e.quad(p, p.add(R), p.add(U), p.subtract(R), c1, c0, c0, c0, true);
            e.quad(p, p.subtract(R), p.subtract(U), p.add(R), c1, c0, c0, c0, true);
        }
    }

    // ------------------------------------------------------------------ I. la cathedrale
    static final int[] GLASS = {0x4F6CFF, 0x7FC4FF, 0xFFE07A, 0xFFAE5A, 0xFF6A7A, 0xB98AFF};

    static void beams(Ink e, double t) {
        Vec3 L = v(-0.80, -0.60, 0.06).normalize();
        int j = 0;
        for (int th = 60; th <= 120; th += 30, j++) {
            double cs = Math.sin(Math.toRadians(th)), sn = -Math.cos(Math.toRadians(th)), a0 = 0.75 + 0.25 * Math.sin(t * 0.021 + j * 2.1);
            Vec3 tg = v(-sn, 0, cs), o = v(cs * 38.2, 0, sn * 38.2);
            for (int m = -1; m <= 1; m++) {
                int g = GLASS[(j * 2 + m + 2) % 6], col = mix(0xFFDB9E, g, 0.55) & 0xFFFFFF;
                Vec3 b = o.add(tg.scale(m * 3.0)), u0 = b.add(0, 31 - Math.abs(m) * 3, 0), u1 = b.add(0, 6, 0), f0 = u0.add(L.scale(u0.y / -L.y)), f1 = u1.add(L.scale(u1.y / -L.y)), m0 = u0.lerp(f0, 0.5), m1 = u1.lerp(f1, 0.5);
                double al = 0.112 * a0;
                e.quad(u0, u1, m1, m0, a(col, al * 1.5), a(col, al * 1.5), a(col, al), a(col, al), true);
                e.quad(m0, m1, f1, f0, a(col, al), a(col, al), a(col, al * 0.35), a(col, al * 0.35), true);
                for (int iy = 0; iy < 9; iy++) for (int ix = -1; ix < 1; ix++) { // vitrail projete au sol
                    double y0 = 7 + iy * 2.6, y1 = y0 + 2.3, x0 = ix * 1.45 + 0.08, x1 = ix * 1.45 + 1.36;
                    int cc = a(GLASS[(iy / 2 + ix + j * 2 + m + 6) % 6], 0.24 * a0 * (0.8 + 0.2 * Math.sin(t * 0.03 + iy)));
                    e.quad(floor(b, tg, L, x0, y0), floor(b, tg, L, x1, y0), floor(b, tg, L, x1, y1), floor(b, tg, L, x0, y1), cc, cc, cc, cc, true);
                }
            }
        }
    }
    private static Vec3 floor(Vec3 b, Vec3 tg, Vec3 L, double x, double y) { Vec3 q = b.add(tg.scale(x)).add(0, y, 0); return q.add(L.scale(q.y / -L.y)).add(0, 0.035, 0); }

    static final double[][] LAMPS = {{13.5, 15.5, 7}, {-13.5, 15.5, 7}, {13.5, 17.5, -9}, {-13.5, 17.5, -9}, {0, 21, 15}};

    /** Roue d'or suspendue, huit cierges. */
    static void lamp(Ink e, double t, double[] p, double sw, int i) {
        double r = 3, al = 0.012 * Math.sin(t * 0.05 + i * 1.7) + sw * 0.16 * Math.cos(i * 1.3), be = 0.010 * Math.cos(t * 0.043 + i) + sw * 0.16 * Math.sin(i * 1.3 + 0.6);
        Vec3 top = v(p[0], 46, p[2]);
        org.joml.Quaternionf q = new org.joml.Quaternionf().rotateX((float) be).rotateZ((float) al);
        org.joml.Vector3f x = q.transform(new org.joml.Vector3f(1, 0, 0)), y = q.transform(new org.joml.Vector3f(0, 1, 0)), z = q.transform(new org.joml.Vector3f(0, 0, 1));
        Vec3 X = v(x.x, x.y, x.z), Y = v(y.x, y.y, y.z), Z = v(z.x, z.y, z.z), c = top.subtract(Y.scale(46 - p[1]));
        Vec3[] R = {X, Y, Z};
        int g = 0xD9A441, n = 16;
        Vec3[] d = new Vec3[n + 1];
        for (int k = 0; k <= n; k++) { double a = 2 * Math.PI * k / n + t * 0.002; d[k] = X.scale(Math.cos(a)).add(Z.scale(Math.sin(a))); }
        for (int k = 0; k < n; k++) {
            int cl = k(g, 0.62 + 0.38 * Math.abs(Math.cos(2 * Math.PI * k / n))), hi = k(g, 1.15), lo = k(g, 0.45);
            for (double rr : new double[]{r, r * 0.55}) {
                Vec3 a0 = c.add(d[k].scale(rr)), a1 = c.add(d[k + 1].scale(rr)), b0 = c.add(d[k].scale(rr - 0.28)), b1 = c.add(d[k + 1].scale(rr - 0.28)), h = Y.scale(0.16);
                e.quad(a0.subtract(h), a1.subtract(h), a1.add(h), a0.add(h), cl);
                e.quad(a0.add(h), a1.add(h), b1.add(h), b0.add(h), hi);
                e.quad(a0.subtract(h), a1.subtract(h), b1.subtract(h), b0.subtract(h), lo);
            }
            if (k % 2 == 0) {
                Vec3 o = c.add(d[k].scale(r - 0.14)).add(Y.scale(0.16)), f = o.add(Y.scale(0.72)).add(0.02 * Math.sin(t * 0.5 + k), 0, 0);
                cube(e, o.add(Y.scale(0.28)), 0.10, 0.28, 0.10, R, 0xF3EAD8);
                e.quad(f.add(0, -0.16, 0), f.add(e.rt.scale(0.07)), f.add(0, 0.20, 0), f.subtract(e.rt.scale(0.07)), 0xFFFFDB80);
                glow(e, f, 0.55, 0xFFB850, 0.45 + 0.10 * Math.sin(t * 0.4 + k * 2));
            }
            if (k % 4 == 0) { line(e, c.add(d[k].scale(r)).add(Y.scale(0.1)), c.add(Y.scale(2.6)), 0.07, k(g, 0.8), false, 1, 1); line(e, c.add(d[k].scale(0.2)), c.add(d[k].scale(r)), 0.16, k(g, 0.7), false, 1, 1); }
        }
        line(e, c.add(Y.scale(2.6)), top, 0.10, k(g, 0.55), false, 1, 1);
        glow(e, c, r * 1.5, 0xFFC870, 0.16);
    }

    /** Les deux grands battants du portail sud ; a : ouverture en degres, vers l'interieur. */
    static void doors(Ink e, double a) {
        double ca = Math.cos(Math.toRadians(a)), sa = Math.sin(Math.toRadians(a));
        int g = 0xD9A441;
        for (int sg = -1; sg <= 1; sg += 2) {
            Vec3 d = v(-sg * ca, 0, -sa), u = v(0, 1, 0), n = d.cross(u), o = v(sg * 5.25, 0, 39.3);
            Vec3[] R = {d, u, n};
            for (int i = 0; i < 5; i++) { double q = 0.54 + i * 1.04, H = 15.9 + q * 1.2; cube(e, o.add(d.scale(q)).add(0, H / 2, 0), 0.50, H / 2, 0.20, R, i % 2 == 1 ? 0x6A4526 : 0x5A391F); }
            for (double y : new double[]{2.2, 8.6, 14.6}) cube(e, o.add(d.scale(2.6)).add(0, y, 0), 2.62, 0.28, 0.30, R, g);
            cube(e, o.add(d.scale(5.05)).add(0, 8.4, 0), 0.16, 8.4, 0.30, R, 0x3A3D46);
            for (double y : new double[]{3.6, 5.0, 6.4, 7.8}) cube(e, o.add(d.scale(2.6)).add(0, y, 0), y < 4 || y > 7 ? 1.1 : 1.7, 0.10, 0.27, R, k(g, 0.85));
            Vec3 c = o.add(d.scale(4.35)).add(0, 1.55, 0);
            for (int s = -1; s <= 1; s += 2) for (int i = 0; i < 8; i++) { // anneau du heurtoir
                double t0 = Math.PI * 2 * i / 8, t1 = Math.PI * 2 * (i + 1) / 8;
                Vec3 m = c.add(n.scale(s * 0.36)), x = d.scale(Math.cos(t0)).add(u.scale(Math.sin(t0))), y = d.scale(Math.cos(t1)).add(u.scale(Math.sin(t1)));
                e.quad(m.add(x.scale(0.24)), m.add(y.scale(0.24)), m.add(y.scale(0.38)), m.add(x.scale(0.38)), 0xFF000000 | g);
            }
        }
    }

    /** Etendard bleu et or, soleil brode, queue d'aronde. */
    static void banner(Ink e, double t, double th, double w, double sw, int i) {
        double cs = Math.sin(Math.toRadians(th)), sn = -Math.cos(Math.toRadians(th)), H = 12, W = 3.4;
        Vec3 tg = v(-sn, 0, cs), n = v(-cs, 0, -sn), o = v(cs * 27.6, 25, sn * 27.6), sun = v(0.7, 0.5, 0.3).normalize();
        int nx = 6, ny = 12, bl = 0x1D2F86, go = 0xE8B546, cr = 0xF6E6BD;
        Vec3[][] P = new Vec3[nx + 1][ny + 1];
        for (int y = 0; y <= ny; y++) for (int x = 0; x <= nx; x++) {
            double u = x / (double) nx - 0.5, vv = y / (double) ny, q = vv * vv, d = Math.max(-0.55, q * (0.32 * Math.sin(t * 0.055 + i * 1.9 + vv * 3.2 + u * 1.4) + w * 1.5 * Math.sin(t * 0.31 + i + vv * 5 - u * 2) + sw * 1.3)); // jamais dans le pilier
            P[x][y] = o.add(tg.scale(u * W + q * 0.12 * Math.sin(t * 0.04 + i))).add(0, -vv * H, 0).add(n.scale(d + 0.25));
        }
        for (int y = 0; y < ny; y++) for (int x = 0; x < nx; x++) {
            double u = (x + 0.5) / nx - 0.5, vv = (y + 0.5) / ny;
            int col = Math.hypot(u * W, (vv - 0.42) * H) < 0.62 ? cr : x == 0 || x == nx - 1 || y == 0 ? go : bl;
            Vec3 nn = P[x + 1][y].subtract(P[x][y]).cross(P[x][y + 1].subtract(P[x][y])).normalize();
            int cl = k(col, 0.50 + 0.42 * Math.abs(nn.dot(sun)));
            Vec3 c0 = P[x + 1][y + 1], c1 = P[x][y + 1];
            if (y == ny - 1 && x == 2) c0 = c0.lerp(P[x + 1][y], 0.45);
            if (y == ny - 1 && x == 3) c1 = c1.lerp(P[x][y], 0.45);
            e.quad(P[x][y], P[x + 1][y], c0, c1, cl);
        }
        Vec3 ce = P[3][5].add(n.scale(0.06));
        for (int k = 0; k < 12; k++) {
            double a0 = 2 * Math.PI * k / 12, L = k % 2 == 0 ? 1.45 : 1;
            Vec3 d = tg.scale(Math.cos(a0)).add(0, -Math.sin(a0), 0), f = tg.scale(-Math.sin(a0)).add(0, -Math.cos(a0), 0);
            e.quad(ce.add(d.scale(0.66)).subtract(f.scale(0.13)), ce.add(d.scale(0.66)).add(f.scale(0.13)), ce.add(d.scale(L)), ce.add(d.scale(L)), 0xFF000000 | go);
        }
        Vec3 b0 = P[0][0].subtract(tg.scale(0.5)).add(n.scale(0.1)), b1 = P[nx][0].add(tg.scale(0.5)).add(n.scale(0.1));
        e.quad(b0.add(0, 0.14, 0), b1.add(0, 0.14, 0), b1.add(0, -0.10, 0), b0.add(0, -0.10, 0), k(go, 0.85));
    }

    /** Vol de colombes de a vers b, parti a t0. */
    static void doves(Ink e, double t, double t0, Vec3 a, Vec3 b, int n, double sp, double vel, int seed) {
        Vec3 D = b.subtract(a);
        double L = D.length(), T = L / (0.42 * vel);
        D = D.scale(1 / L);
        Vec3 x = v(0, 1, 0).cross(D).normalize(), y = D.cross(x);
        for (int i = 0; i < n; i++) {
            double u = (t - t0 - h1(i, seed) * 16) / (T * (0.85 + 0.3 * h1(i, seed + 5)));
            if (u <= 0 || u >= 1) continue;
            double k = 2 * sp * (1 + 1.3 * u), f = Math.sin(t * (1.05 + 0.35 * h1(i, seed + 6)) + i * 2.1), s = 0.30 * Math.min(1, Math.min(u * 8, (1 - u) * 8));
            Vec3 p = a.add(D.scale(u * L)).add((h1(i, seed + 1) - 0.5) * k + 0.5 * Math.sin(t * 0.09 + i), (h1(i, seed + 2) - 0.5) * k + Math.sin(u * 3.14) * (1 + h1(i, 3)) + 0.4 * Math.sin(t * 0.13 + i * 2), (h1(i, seed + 3) - 0.5) * k + 0.5 * Math.cos(t * 0.08 + i));
            int body = 0xFFF2F2F2, under = 0xFFC7C7C7, wing = k(0xFFFFFF, 0.80 + 0.18 * f), tip = k(0xFFFFFF, 0.88 + 0.1 * f);
            e.quad(p.add(D.scale(s)), p.add(x.scale(s * 0.24)), p.subtract(D.scale(s * 1.25)), p.subtract(x.scale(s * 0.24)), body);
            e.quad(p.add(D.scale(s)), p.add(y.scale(s * 0.22)), p.subtract(D.scale(s * 1.25)), p.subtract(y.scale(s * 0.20)), under);
            for (int g = -1; g <= 1; g += 2) {
                Vec3 w0 = wing(p, x, y, D, g, 1.0, 0.55, f, s), w1 = wing(p, x, y, D, g, 1.0, -0.35, f, s);
                e.quad(p.add(D.scale(s * 0.45)), w0, w1, p.subtract(D.scale(s * 0.45)), wing);
                e.quad(w0, wing(p, x, y, D, g, 2.1, 0.05, f, s), wing(p, x, y, D, g, 1.9, -0.35, f, s), w1, tip);
            }
        }
    }
    private static Vec3 wing(Vec3 p, Vec3 x, Vec3 y, Vec3 z, int g, double e, double dz, double f, double s) { return p.add(x.scale(g * e * s * (1 - 0.12 * Math.abs(f)))).add(y.scale(Math.pow(e, 1.3) * f * 0.85 * s)).add(z.scale(dz * s)); }

    /** Pierres qui tombent de la voute. */
    static void rubble(Ink e, double t, double t0, Vec3 c, double r, double h, int n, double dur, int seed) {
        for (int i = 0; i < n; i++) {
            double u = t - t0 - h1(i, seed) * dur * 0.55;
            if (u < 0 || u > dur) continue;
            double a = h1(i, seed + 1) * 6.283, q = r * Math.sqrt(h1(i, seed + 2)), y = c.y + h - 0.022 * u * u, s = 0.08 + 0.34 * Math.pow(h1(i, seed + 3), 2.2), x = c.x + Math.cos(a) * q, z = c.z + Math.sin(a) * q;
            if (y < s) { double k = u - Math.sqrt(Math.max(0, (h - s + c.y) / 0.022)); x += Math.cos(a * 3) * Math.min(k, 9) * 0.05; z += Math.sin(a * 3) * Math.min(k, 9) * 0.05; y = s + Math.max(0, 0.30 * Math.sin(Math.min(1, k / 7) * Math.PI)); if (k > 7) u = u - k + 7; }
            stone(e, v(x, y, z), s, eul(u * (5 + 9 * h1(i, 4)), u * 7 + i * 40, i * 70), h1(i, seed + 5) < 0.10 ? GOLD : h1(i, seed + 5) < 0.45 ? CALCITE : h1(i, seed + 5) < 0.6 ? DIORITE : QUARTZ, i + seed, 1.15, 1.10, 1.02);
        }
    }

    // ------------------------------------------------------------------ II et III. ruines a la derive
    private record Stone(double x, double y, double z, int tex, int[] faces) {}
    private static final Map<Integer, Stone[]> WRECKS = new HashMap<>();
    private static final int[][] SIDE = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

    private static Stone[] wreck(int k, boolean dark) {
        return WRECKS.computeIfAbsent(k * 2 + (dark ? 1 : 0), q -> {
            Random r = new Random(100 + k);
            List<int[]> l = new java.util.ArrayList<>();
            HashSet<Integer> set = new HashSet<>();
            int[] p = {0, 0, 0};
            int n = 9 + r.nextInt(11);
            for (int i = 0; i < n; i++) {
                if (set.add((p[0] + 32) * 4096 + (p[1] + 32) * 64 + p[2] + 32)) l.add(p);
                int[] o = l.get(r.nextInt(l.size())), d = SIDE[r.nextInt(8) % 6 == 5 && r.nextBoolean() ? 2 : r.nextInt(6)];
                p = new int[]{o[0] + d[0], o[1] + d[1], o[2] + d[2]};
            }
            double mx = 0, my = 0, mz = 0;
            for (int[] a : l) { mx += a[0]; my += a[1]; mz += a[2]; }
            Stone[] o = new Stone[l.size()];
            for (int i = 0; i < o.length; i++) {
                int[] a = l.get(i);
                float g = r.nextFloat();
                int tex = dark ? g < 0.30f ? GILDED : BLACK : g < 0.12f ? GOLD : g < 0.45f ? CALCITE : QUARTZ;
                java.util.stream.IntStream.Builder f = java.util.stream.IntStream.builder();
                for (int s = 0; s < 6; s++) if (!set.contains((a[0] + SIDE[s][0] + 32) * 4096 + (a[1] + SIDE[s][1] + 32) * 64 + a[2] + SIDE[s][2] + 32)) f.add(s);
                o[i] = new Stone(a[0] - mx / o.length, a[1] - my / o.length, a[2] - mz / o.length, tex, f.build().toArray());
            }
            return o;
        });
    }

    static void wrecks(Ink e, double t, boolean dark, int n, double r0, double r1, double y0, double y1, double lr, double lg, double lb) {
        Vec3 sun = v(0.4, 0.25, 0.88).normalize();
        for (int k = 0; k < n; k++) {
            double a = h1(k, 1) * 6.283 + t * 0.00045 * (k % 2 == 1 ? 1 : -1) * (1 + h1(k, 2)), r = r0 + (r1 - r0) * h1(k, 3), s = 0.8 + 1.5 * h1(k, 8);
            Vec3 p = v(Math.sin(a) * r, y0 + (y1 - y0) * h1(k, 4) + 1.2 * Math.sin(t * 0.018 + k), -Math.cos(a) * r);
            Vec3[] R = eul(14 * Math.sin(t * 0.011 + k) + h1(k, 5) * 50 - 25, h1(k, 6) * 360 + t * 0.12 * (h1(k, 7) - 0.5), 18 * Math.sin(t * 0.013 + k * 2));
            for (Stone q : wreck(k % 9, dark)) {
                Vec3 c = p.add(R[0].scale(q.x * s)).add(R[1].scale(q.y * s)).add(R[2].scale(q.z * s));
                for (int f : q.faces) {
                    int ax = f / 2, sg = f % 2 == 0 ? 1 : -1;
                    Vec3 N = R[ax].scale(sg), u = R[(ax + 1) % 3].scale(s / 2), w = R[(ax + 2) % 3].scale(s / 2), o = c.add(N.scale(s / 2));
                    double li = 0.55 + 0.35 * Math.max(0, N.y) + 0.25 * Math.max(0, N.dot(sun));
                    e.tile(q.tex, o.subtract(u).subtract(w), o.add(u).subtract(w), o.add(u).add(w), o.subtract(u).add(w), 0, 0, 1, c(li * lr, li * lg, li * lb));
                }
            }
        }
    }

    /** Voiles de nuage autour de la camera. */
    static void mist(Ink e, double t) {
        Vec3 cam = e.eye();
        double B = 46;
        for (int i = 0; i < 9; i++) {
            double x = mod(h1(i, 21) * B + t * 0.055 - cam.x, B) - B / 2, z = mod(h1(i, 23) * B - cam.z, B) - B / 2, y = -3 + 8 * h1(i, 22) - cam.y, f = x * e.fw.x + y * e.fw.y + z * e.fw.z, r = 4 + 5 * h1(i, 24);
            if (f < 1.2) continue;
            double al = 0.10 * Math.min(1, (f - 1.2) / 5) * Math.min(1, (B / 2 - Math.max(Math.abs(x), Math.abs(z))) / 6);
            if (al <= 0) continue;
            Vec3 p = cam.add(x, y, z);
            Vec3[] q = new Vec3[8];
            for (int j = 0; j < 8; j++) q[j] = p.add(e.rt.scale(r * 1.9 * Math.cos(j * Math.PI / 4))).add(e.up.scale(r * 0.5 * Math.sin(j * Math.PI / 4)));
            for (int j = 0; j < 8; j += 2) e.quad(p, q[j], q[(j + 1) % 8], q[(j + 2) % 8], a(0xFFF2E2, al), a(0xFFF2E2, 0), a(0xFFF2E2, 0), a(0xFFF2E2, 0), true);
        }
    }

    // ------------------------------------------------------------------ III. les yeux du ciel
    static final double[][] EYES = {{18, 24, 9}, {-26, 19, 7}, {52, 30, 8}, {-58, 27, 9}, {84, 17, 6}, {-88, 22, 7}, {118, 28, 8}, {-122, 18, 6}, {152, 24, 8}, {-154, 30, 7}, {34, 46, 6}, {-40, 48, 6.5}, {70, 52, 5}, {-74, 50, 5.5}};

    interface Open { double at(int i); }

    static void eyes(Ink e, double t, Open open) {
        Vec3 cam = e.eye();
        for (int i = 0; i < EYES.length; i++) {
            double az = Math.toRadians(EYES[i][0]), el = Math.toRadians(EYES[i][1]), D = Math.min(118, 66 / Math.max(0.05, Math.sin(el))), r = EYES[i][2] * D / 118, o = open.at(i) * (1 - Math.max(0, 1 - Math.abs(mod(t + i * 37, 190) - 4) / 3)), h = 0.52 * o + 0.015;
            Vec3 d = v(Math.sin(az) * Math.cos(el), Math.sin(el), -Math.cos(az) * Math.cos(el)), c = cam.add(d.scale(D)), x = v(0, 1, 0).cross(d).normalize(), y = d.cross(x);
            int n = 16, g = 0xFFCF70, w = 0xF7ECFF;
            for (int j = 0; j < n; j++) {
                double u0 = -1 + 2.0 * j / n, u1 = u0 + 2.0 / n, s0 = 0.62 + 0.38 * (1 - u0 * u0), s1 = 0.62 + 0.38 * (1 - u1 * u1);
                e.quad(lid(c, x, y, r, h, u0, -1), lid(c, x, y, r, h, u1, -1), lid(c, x, y, r, h, u1, 1), lid(c, x, y, r, h, u0, 1), k(w, s0 * 0.9), k(w, s1 * 0.9), k(w, s1), k(w, s0), false);
                for (int s = -1; s <= 1; s += 2) { Vec3 a = lid(c, x, y, r, h, u0, s), b = lid(c, x, y, r, h, u1, s), f = y.scale(s * r * 0.075); e.quad(a, b, b.add(f), a.add(f), 0xFF000000 | g, 0xFF000000 | g, k(g, 0.55), k(g, 0.55), false); }
                if (j % 2 == 0 && o > 0.05) { double um = (u0 + u1) / 2; Vec3 q = lid(c, x, y, r, h, um, 1).add(y.scale(r * 0.07)), l = y.add(x.scale(um * 0.9)).normalize().scale(r * (0.30 + 0.12 * (1 - Math.abs(um)))); e.quad(q.subtract(x.scale(r * 0.022)), q.add(x.scale(r * 0.022)), q.add(l), q.add(l), 0xFF000000 | g); }
            }
            if (o <= 0.06) continue;
            Vec3 q0 = c.subtract(d.scale(0.6)).add(x.scale(0.10 * Math.sin(t * 0.021 + i) * r)).add(y.scale(0.05 * Math.sin(t * 0.027 + i * 2) * r)), q1 = q0.subtract(d.scale(0.4));
            double ir = 0.44 * r, lim = h * r * 0.98, hp = Math.min(lim, ir * 0.86);
            for (int j = 0; j < 18; j++) {
                double a0 = 2 * Math.PI * j / 18, a1 = 2 * Math.PI * (j + 1) / 18, s = 0.8 + 0.2 * Math.cos(j * 2.7);
                e.quad(iris(q0, x, y, a0, ir * 0.3, lim), iris(q0, x, y, a1, ir * 0.3, lim), iris(q0, x, y, a1, ir, lim), iris(q0, x, y, a0, ir, lim), k(0xE59BFF, s), k(0xE59BFF, s), k(0x5A16C0, s), k(0x5A16C0, s), false);
            }
            e.quad(q1.subtract(y.scale(hp)), q1.add(x.scale(ir * 0.17)), q1.add(y.scale(hp)), q1.subtract(x.scale(ir * 0.17)), 0xFF080012);
            glow(e, c.subtract(d.scale(1.2)), r * 1.3, 0xB050FF, 0.26 * o);
        }
    }
    private static Vec3 lid(Vec3 c, Vec3 x, Vec3 y, double r, double h, double u, int s) { return c.add(x.scale(u * r)).add(y.scale(s * h * r * (1 - Math.pow(Math.abs(u), 2.1)))); }
    private static Vec3 iris(Vec3 c, Vec3 x, Vec3 y, double a, double r, double lim) { return c.add(x.scale(Math.cos(a) * r)).add(y.scale(Mth.clamp(Math.sin(a) * r, -lim, lim))); }

    // ------------------------------------------------------------------ IV. le desert
    static void ridge(Ink e, double light, boolean night) {
        int n = 96;
        double[] R = night ? new double[]{214, 170} : new double[]{285, 238}, H = night ? new double[]{16, 8.5} : new double[]{22, 12};
        int[][] C = night ? new int[][]{{0x05070F, 0x0A0E1C}, {0x030409, 0x070A14}} : new int[][]{{0x2A1720, 0x5E2F2C}, {0x1C0F16, 0x43211F}};
        for (int l = 0; l < 2; l++) for (int i = 0; i < n; i++) {
            double a0 = 2 * Math.PI * i / n, a1 = 2 * Math.PI * (i + 1) / n, k0 = 1 + 1.3 * Math.max(0, Math.cos(a0)) * light, k1 = 1 + 1.3 * Math.max(0, Math.cos(a1)) * light;
            e.quad(ring(a0, R[l], -6), ring(a1, R[l], -6), ring(a1, R[l], H[l] * crest((i + 1) % n, l) - 5), ring(a0, R[l], H[l] * crest(i, l) - 5), k(C[l][1], k0), k(C[l][1], k1), k(C[l][0], k1), k(C[l][0], k0), false);
        }
    }
    private static double crest(int i, int l) { return 0.35 + 0.65 * Math.abs(Math.sin(i * 0.37 + l) * Math.sin(i * 0.113 + l * 2) + 0.35 * Math.sin(i * 1.31 + l * 5) * 0.6); }
    private static Vec3 ring(double a, double r, double y) { return v(Math.sin(a) * r, y, -Math.cos(a) * r); }

    /** Sable (ou poussiere) chasse au ras du sol. */
    static void sand(Ink e, double t, int n, int col, double k, double vel) {
        Vec3 cam = e.eye();
        double B = 22;
        for (int i = 0; i < n; i++) {
            double x = mod(h1(i, 31) * B + 0.25 * Math.sin(t * 0.1 + i) - cam.x, B) - B / 2, z = mod(h1(i, 32) * B + t * vel * (0.7 + 0.6 * h1(i, 34)) - cam.z, B) - B / 2, y = 0.05 + 2.6 * Math.pow(h1(i, 33), 2.6), al = k * Math.min(1, (B / 2 - Math.max(Math.abs(x), Math.abs(z))) / 3) * (1 - y / 3.4);
            if (al <= 0 || x * e.fw.x + (y - cam.y) * e.fw.y + z * e.fw.z < 0.5) continue;
            Vec3 p = v(cam.x + x, y, cam.z + z);
            line(e, p, p.subtract(0.04, 0.02 * Math.sin(i), 1.1 + 1.3 * h1(i, 35)), 0.022 + 0.03 * h1(i, 36), col, true, al, 0);
        }
    }

    /** Front de poussiere du souffle, parti de l'explosion. */
    static void wall(Ink e, double u) {
        if (u < 0 || u >= 26) return;
        double r = 150 + u * 9.4, al = Math.min(1, u / 3) * (1 - Math.max(0, (u - 14) / 12));
        int n = 40;
        double[][] D = {{0, 0.75}, {-7, 0.5}, {-16, 0.35}};
        for (int i = 0; i < n; i++) for (double[] q : D) {
            double a0 = -0.42 + 0.84 * i / n, a1 = -0.42 + 0.84 * (i + 1) / n, t = u + 198;
            e.quad(far(a0, r + q[0], -0.5), far(a1, r + q[0], -0.5), far(a1, r + q[0] - 2, 7 + 4 * Math.sin((i + 1) * 1.7 + t * 0.4) + 2.5 * Math.sin((i + 1) * 0.61 - t * 0.7)), far(a0, r + q[0] - 2, 7 + 4 * Math.sin(i * 1.7 + t * 0.4) + 2.5 * Math.sin(i * 0.61 - t * 0.7)), a(0xFFB070, al * q[1]), a(0xFFB070, al * q[1]), a(0x8A4A2A, 0), a(0x8A4A2A, 0), true);
        }
    }
    private static Vec3 far(double a, double r, double y) { return v(Math.sin(a) * r, y, -215 + Math.cos(a) * r); }

    /** Avant l'aube du 16 juillet 1945 : plaine, etoiles, poteaux, la tour et sa lampe. */
    static void night(Ink e, double t) {
        Vec3 cam = e.eye();
        int[] sky = {0x131223, 0x0A0B1B, 0x060713, 0x03040C, 0x020309};
        double[][] el = {{-3, 6}, {6, 16}, {16, 40}, {40, 90}};
        for (int i = 0; i < 24; i++) {
            double a0 = 2 * Math.PI * i / 24, a1 = 2 * Math.PI * (i + 1) / 24;
            e.quad(ring(a0, 0, -0.02), ring(a1, 0, -0.02), ring(a1, 60, -0.02), ring(a0, 60, -0.02), 0xFF10131F, 0xFF10131F, 0xFF0B0E18, 0xFF0B0E18, false);
            e.quad(ring(a0, 60, -0.02), ring(a1, 60, -0.02), ring(a1, 226, -0.02), ring(a0, 226, -0.02), 0xFF0B0E18, 0xFF0B0E18, 0xFF070913, 0xFF070913, false);
            for (int k = 0; k < 4; k++) e.quad(dome(cam, a0, el[k][0], 232), dome(cam, a1, el[k][0], 232), dome(cam, a1, el[k][1], 232), dome(cam, a0, el[k][1], 232), 0xFF000000 | sky[k], 0xFF000000 | sky[k], 0xFF000000 | sky[k + 1], 0xFF000000 | sky[k + 1], false);
            e.quad(dome(cam, a0, -3, 232), dome(cam, a1, -3, 232), dome(cam, a1, -90, 232), dome(cam, a0, -90, 232), 0xFF070913);
        }
        for (int i = 0; i < 190; i++) {
            Vec3 p = dome(cam, h1(i, 41) * 6.283, 4 + Math.toDegrees(Math.asin(h1(i, 42))) * 0.95, 225);
            double r = 0.22 + 0.52 * Math.pow(h1(i, 43), 4), b = (0.35 + 0.65 * h1(i, 44)) * (0.8 + 0.2 * Math.sin(t * 0.2 + i));
            e.quad(p.subtract(e.rt.scale(r)), p.add(e.up.scale(r)), p.add(e.rt.scale(r)), p.subtract(e.up.scale(r)), c(b, b * 0.97, b * 0.92));
        }
        ridge(e, 1, true);
        int st = 0x101118;
        Vec3 T = v(-9, 0, -74);
        double H = 30;
        double[][] C = {{-1, -1}, {1, -1}, {1, 1}, {-1, 1}};
        for (int l = 0; l < 10; l++) {
            double y0 = H * l / 10, y1 = H * (l + 1) / 10, w0 = 2.7 - 1.2 * l / 10, w1 = 2.7 - 1.2 * (l + 1) / 10;
            for (int k = 0; k < 4; k++) {
                double[] a = C[k], b = C[(k + 1) % 4];
                Vec3 a0 = T.add(a[0] * w0, y0, a[1] * w0), a1 = T.add(a[0] * w1, y1, a[1] * w1), b0 = T.add(b[0] * w0, y0, b[1] * w0), b1 = T.add(b[0] * w1, y1, b[1] * w1);
                line(e, a0, a1, 0.24, st, false, 1, 1);
                line(e, a0, b1, 0.11, st, false, 1, 1);
                line(e, b0, a1, 0.11, st, false, 1, 1);
                line(e, a1, b1, 0.13, st, false, 1, 1);
            }
        }
        Vec3[] I = {v(1, 0, 0), v(0, 1, 0), v(0, 0, 1)};
        cube(e, T.add(0, H + 1.4, 0), 1.9, 1.4, 1.9, I, 0x13141D);
        cube(e, T.add(0, H + 3.1, 0), 2.2, 0.25, 2.2, I, 0x11131A);
        double on = 0.75 + 0.25 * Math.sin(t * 0.9) * Math.sin(t * 0.37);
        glow(e, T.add(0, H + 1.6, 2.2), 1.4, 0xFFB468, 0.95 * on);
        glow(e, T.add(0, H + 1.6, 2.2), 7, 0xFF9A4A, 0.20 * on);
        Vec3 prev = null;
        for (int i = 0; i < 7; i++) { // ligne de poteaux vers la tour
            double u = (i + 0.2) / 7.4;
            Vec3 q = v(T.x * (1 - u) + (7.5 - i * 0.15) * u, 0, T.z * (1 - u) + 11 * u);
            line(e, q, q.add(0, 5.4, 0), 0.20, st, false, 1, 1);
            line(e, q.add(-0.8, 4.9, 0), q.add(0.8, 4.9, 0), 0.13, st, false, 1, 1);
            if (prev != null) for (double sx : new double[]{-0.75, 0.75}) for (int j = 0; j < 6; j++) {
                double u0 = j / 6.0, u1 = (j + 1) / 6.0;
                line(e, prev.lerp(q, u0).add(sx, 4.95 - 4.4 * u0 * (1 - u0), 0), prev.lerp(q, u1).add(sx, 4.95 - 4.4 * u1 * (1 - u1), 0), 0.035, 0x12131B, false, 1, 1);
            }
            prev = q;
        }
    }
    private static Vec3 dome(Vec3 c, double a, double el, double r) { double e = Math.toRadians(el); return c.add(Math.sin(a) * Math.cos(e) * r, Math.sin(e) * r, -Math.cos(a) * Math.cos(e) * r); }

    // ------------------------------------------------------------------ par lieu
    /** place : 1 a 4, 0 = le vide. t : horloge ; film : instant du film ou -1. */
    static void draw(Ink e, int place, double t, double film, List<double[]> shake, Open open, double fire) {
        double sw = film >= 0 ? swing(film, shake) : 0, w = film >= 0 ? gust(film, shake) : 0;
        if (place == 1) {
            doors(e, film >= 0 ? UraniumCinema.Client.doors(film) : 0);
            beams(e, t);
            for (int i = 0; i < LAMPS.length; i++) lamp(e, t, LAMPS[i], sw, i);
            int[] th = {25, 45, 75, 105, 135, 225, 255, 285, 315, 335};
            for (int i = 0; i < th.length; i++) banner(e, t, th[i], w * 0.5, sw * 0.6, i);
            dust(e, t, 110, 0xFFE3B0, 0.022, 0.002, 0.004, 0.001, 11, 0.60, 0);
            for (double[] q : shake) if (film >= 0 && q[1] >= 0.3 && film >= q[0] && film < q[0] + 90) rubble(e, film, q[0] + 2, v(0, 0, -6), 20, 34, (int) (60 * q[1]), 62, (int) q[0] % 50);
            if (w > 0.06) sand(e, t, 60, 0xF2E4CC, Math.min(0.5, w * 0.9), 1.9);
        }
        if (place == 2) {
            wrecks(e, t, false, 16, 34, 92, -14, 40, 1, 0.94, 0.86);
            mist(e, t);
            dust(e, t, 60, 0xFFFFFF, 0.022, 0.03, 0.006, 0.004, 12, 0.55, 0);
            for (int j = 0; j < 3; j++) doves(e, mod(t, 420), j * 140, v(-60, 8 + j * 5, -50 - j * 8), v(60, 16 + j * 3, -62 + j * 20), 9, 4, 0.8, 60 + j * 10);
        }
        if (place == 3) {
            eyes(e, t, open);
            wrecks(e, t, true, 14, 30, 80, -16, 34, 1.25, 1.05, 1.45);
            dust(e, t, 110, 0xD99BFF, 0.024, 0.004, 0.011, 0.003, 12, 0.70, 0);
        }
        if (place == 4) {
            ridge(e, 0.6 + fire, false);
            sand(e, t, 70, 0xFFCF96, 0.34, 1.15);
            dust(e, t, 90, 0xFF8A34, 0.030, 0.012, 0.050, 0.060, 12, 0.95, 50);
            dust(e, t, 40, 0xFFD9A0, 0.045, 0.006, 0.028, 0.090, 12, 0.45, 70);
        }
        if (place == 0 && film >= 0) dust(e, t, 70, 0xFFDFA8, 0.024, 0.002, -0.006, 0.002, 12, 0.60, 90);
    }

    /** Effets propres a un film (colombes, gravats, nuit, souffle). */
    static void film(Ink e, JsonArray fx, double t) {
        for (var x : fx) {
            JsonArray f = x.getAsJsonArray();
            String k = f.get(0).getAsString();
            double t0 = f.get(1).getAsDouble();
            if (t < t0) continue;
            switch (k) {
                case "colombes" -> doves(e, t, t0, UraniumCinema.Client.vec(f.get(2).getAsJsonArray()), UraniumCinema.Client.vec(f.get(3).getAsJsonArray()), f.get(4).getAsInt(), f.get(5).getAsDouble(), f.get(6).getAsDouble(), f.get(7).getAsInt());
                case "gravats" -> rubble(e, t, t0, UraniumCinema.Client.vec(f.get(2).getAsJsonArray()), f.get(3).getAsDouble(), f.get(4).getAsDouble(), f.get(5).getAsInt(), f.get(6).getAsDouble(), f.get(7).getAsInt());
                case "nuit" -> { if (t < f.get(2).getAsDouble()) night(e, t); }
                case "mur" -> wall(e, t - t0);
                default -> { }
            }
        }
    }
}
