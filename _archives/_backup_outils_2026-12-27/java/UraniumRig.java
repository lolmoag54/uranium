package net.mcreator.uranium;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;

import net.minecraft.world.phys.Vec3;

/**
 * Squelette et animations d'Uriel (boss optionnel, 2026-12-23), lus dans assets/uranium/rig/uriel.rig.
 * Ce modele n'est PAS fait de cubes MCreator : c'est un maillage avec 370 os (plumes, tissus, bijoux, doigts, paupieres). Le modele visible dans l'element
 * MCreator « Uriel » n'est qu'un remplacant ; PV, taille, butin et reglages de l'element restent bons.
 * Le serveur s'en sert aussi : les coups touchent la ou la lame passe vraiment.
 * Repere : pixels (1/16 de bloc), y vers le haut, z vers l'avant du boss, x vers sa gauche. Temps en ticks.
 */
public final class UraniumRig {
    /** Piste : type 0 = rotation (quaternions), 1 = deplacement, 2 = echelle. */
    record Track(int bone, int type, int[] time, float[] v) {}

    static final class Clip {
        String name;
        float len;
        boolean loop;
        int[] cuts;
        /** Avance du corps prevue par l'animation, en blocs, tick par tick (vide : sur place). */
        float[] go;
        Track[] tracks, rot, pos;
    }

    /** kind : 0 cheveux, 1 etoffe, 2 chaine, 3 panache. side : 1 devant les jambes, -1 derriere, 3 devant le buste, 4 pend toujours. */
    record Chain(String name, int kind, int side, int sx, int[] bones, float[] len) {}

    /** Pose : matrices locales (q, p, k) puis globales (m : 3x4 par os, en pixels). */
    static final class Pose {
        final float[] q, p, k, m;
        Pose(int n) { q = new float[n * 4]; p = new float[n * 3]; k = new float[n * 3]; m = new float[n * 12]; }
        void copy(Pose o) { System.arraycopy(o.q, 0, q, 0, q.length); System.arraycopy(o.p, 0, p, 0, p.length); System.arraycopy(o.k, 0, k, 0, k.length); }
    }

    String[] names;
    int[] parent;
    float[] piv;
    Chain[] chains;
    int[] eyes;
    final Map<String, Integer> index = new HashMap<>();
    final Map<String, Clip> clips = new HashMap<>();
    private static UraniumRig instance;

    static synchronized UraniumRig get() {
        if (instance == null) instance = load("/assets/uranium/rig/uriel.rig");
        return instance;
    }

    /** Lit un squelette et ses animations (uriel.rig, joueur.rig). */
    static UraniumRig load(String path) {
        try { return new UraniumRig(path); } catch (Exception e) { throw new IllegalStateException(path, e); }
    }

    static DataInputStream open(String path) throws java.io.IOException {
        InputStream in = UraniumRig.class.getResourceAsStream(path);
        if (in == null) throw new java.io.FileNotFoundException(path);
        return new DataInputStream(new BufferedInputStream(new GZIPInputStream(in), 1 << 16));
    }

    private UraniumRig(String path) throws Exception {
        try (DataInputStream in = open(path)) {
            in.readInt();
            int n = in.readUnsignedShort();
            names = new String[n];
            parent = new int[n];
            piv = new float[n * 3];
            for (int i = 0; i < n; i++) {
                names[i] = in.readUTF();
                index.put(names[i], i);
                parent[i] = in.readShort();
                for (int j = 0; j < 3; j++) piv[i * 3 + j] = in.readFloat();
            }
            chains = new Chain[in.readUnsignedShort()];
            for (int c = 0; c < chains.length; c++) {
                String nm = in.readUTF();
                int kind = in.readByte();
                int side = in.readByte(), sx = in.readByte(), m = in.readUnsignedByte();
                int[] b = new int[m];
                float[] l = new float[m];
                for (int i = 0; i < m; i++) { b[i] = in.readUnsignedShort(); l[i] = in.readFloat(); }
                chains[c] = new Chain(nm, kind, side, sx, b, l);
            }
            eyes = new int[in.readUnsignedShort()];
            for (int i = 0; i < eyes.length; i++) eyes[i] = in.readUnsignedShort();
            int na = in.readUnsignedShort();
            for (int a = 0; a < na; a++) {
                Clip c = new Clip();
                c.name = in.readUTF();
                c.len = in.readFloat();
                c.loop = in.readByte() == 1;
                c.cuts = new int[in.readUnsignedByte()];
                for (int i = 0; i < c.cuts.length; i++) c.cuts[i] = in.readUnsignedShort();
                c.go = new float[in.readUnsignedShort()];
                for (int i = 0; i < c.go.length; i++) c.go[i] = in.readFloat();
                c.tracks = new Track[in.readUnsignedShort()];
                c.rot = new Track[n];
                c.pos = new Track[n];
                for (int i = 0; i < c.tracks.length; i++) {
                    int bone = in.readUnsignedShort(), type = in.readByte(), nk = in.readUnsignedShort();
                    int[] t = new int[nk];
                    for (int k = 0; k < nk; k++) t[k] = in.readUnsignedShort();
                    float[] v = new float[nk * (type == 0 ? 4 : 3)];
                    for (int k = 0; k < v.length; k++) v[k] = type == 0 ? in.readShort() / 32767f : in.readFloat();
                    c.tracks[i] = new Track(bone, type, t, v);
                    if (type == 0) c.rot[bone] = c.tracks[i];
                    if (type == 1) c.pos[bone] = c.tracks[i];
                }
                clips.put(c.name, c);
            }
        }
    }

    int bone(String n) { return index.get(n); }
    Pose pose() { return new Pose(names.length); }

    // ------------------------------------------------------------------ echantillonnage
    static void slerp(float[] a, int i, float[] b, int j, float t, float[] o, int k) {
        float c = a[i] * b[j] + a[i + 1] * b[j + 1] + a[i + 2] * b[j + 2] + a[i + 3] * b[j + 3], s = c < 0 ? -1 : 1, u, v;
        c *= s;
        if (c > 0.9995f) { u = 1 - t; v = t * s; }
        else {
            double w = Math.acos(Math.min(1, c)), sn = Math.sin(w);
            u = (float) (Math.sin((1 - t) * w) / sn);
            v = (float) (Math.sin(t * w) / sn) * s;
        }
        float x = a[i] * u + b[j] * v, y = a[i + 1] * u + b[j + 1] * v, z = a[i + 2] * u + b[j + 2] * v, w = a[i + 3] * u + b[j + 3] * v, l = (float) (1 / Math.sqrt(x * x + y * y + z * z + w * w + 1e-20));
        o[k] = x * l;
        o[k + 1] = y * l;
        o[k + 2] = z * l;
        o[k + 3] = w * l;
    }

    /** Valeur d'une piste ; x = temps en tiers de tick. Une coupe de cinematique ne s'interpole pas. */
    static void eval(Track tr, int[] cuts, float x, float[] o, int k) {
        int[] t = tr.time;
        int lo = 0, hi = t.length - 1, n = tr.type == 0 ? 4 : 3;
        if (x >= t[hi]) { System.arraycopy(tr.v, hi * n, o, k, n); return; }
        if (x <= t[0]) { System.arraycopy(tr.v, 0, o, k, n); return; }
        while (hi - lo > 1) { int m = (lo + hi) >>> 1; if (t[m] <= x) lo = m; else hi = m; }
        float f = (x - t[lo]) / Math.max(1, t[hi] - t[lo]);
        for (int c : cuts) if (c > t[lo] && c <= t[hi]) f = 0;
        if (n == 4) slerp(tr.v, lo * 4, tr.v, hi * 4, f, o, k);
        else for (int i = 0; i < 3; i++) o[k + i] = tr.v[lo * 3 + i] + (tr.v[hi * 3 + i] - tr.v[lo * 3 + i]) * f;
    }

    static float wrap(Clip c, double t) { return (float) (c.loop ? ((t % c.len) + c.len) % c.len : Math.max(0, Math.min(c.len, t))) * 3; }

    void sample(Clip c, double t, Pose o) {
        java.util.Arrays.fill(o.q, 0);
        java.util.Arrays.fill(o.p, 0);
        java.util.Arrays.fill(o.k, 1);
        for (int i = 3; i < o.q.length; i += 4) o.q[i] = 1;
        float x = wrap(c, t);
        for (Track tr : c.tracks) eval(tr, c.cuts, x, tr.type == 0 ? o.q : tr.type == 1 ? o.p : o.k, tr.bone * (tr.type == 0 ? 4 : 3));
    }

    /** Matrice 3x4 locale puis composition avec le parent. */
    void fk(Pose o, int i) {
        float x = o.q[i * 4], y = o.q[i * 4 + 1], z = o.q[i * 4 + 2], w = o.q[i * 4 + 3], a = o.k[i * 3], b = o.k[i * 3 + 1], c = o.k[i * 3 + 2];
        float r00 = (1 - 2 * (y * y + z * z)) * a, r01 = 2 * (x * y - z * w) * b, r02 = 2 * (x * z + y * w) * c, r10 = 2 * (x * y + z * w) * a, r11 = (1 - 2 * (x * x + z * z)) * b, r12 = 2 * (y * z - x * w) * c, r20 = 2 * (x * z - y * w) * a, r21 = 2 * (y * z + x * w) * b, r22 = (1 - 2 * (x * x + y * y)) * c;
        float px = piv[i * 3], py = piv[i * 3 + 1], pz = piv[i * 3 + 2];
        float tx = px + o.p[i * 3] - (r00 * px + r01 * py + r02 * pz), ty = py + o.p[i * 3 + 1] - (r10 * px + r11 * py + r12 * pz), tz = pz + o.p[i * 3 + 2] - (r20 * px + r21 * py + r22 * pz);
        float[] m = o.m;
        int k = i * 12, p = parent[i] * 12;
        if (p < 0) {
            m[k] = r00; m[k + 1] = r01; m[k + 2] = r02; m[k + 3] = tx;
            m[k + 4] = r10; m[k + 5] = r11; m[k + 6] = r12; m[k + 7] = ty;
            m[k + 8] = r20; m[k + 9] = r21; m[k + 10] = r22; m[k + 11] = tz;
            return;
        }
        for (int r = 0; r < 3; r++) {
            float g0 = m[p + r * 4], g1 = m[p + r * 4 + 1], g2 = m[p + r * 4 + 2];
            m[k + r * 4] = g0 * r00 + g1 * r10 + g2 * r20;
            m[k + r * 4 + 1] = g0 * r01 + g1 * r11 + g2 * r21;
            m[k + r * 4 + 2] = g0 * r02 + g1 * r12 + g2 * r22;
            m[k + r * 4 + 3] = g0 * tx + g1 * ty + g2 * tz + m[p + r * 4 + 3];
        }
    }

    void fk(Pose o) { for (int i = 0; i < names.length; i++) fk(o, i); }

    /** Point d'un os (decalage en pixels depuis son pivot) dans le repere du modele, en blocs. */
    static Vec3 point(UraniumRig r, Pose o, int i, double ox, double oy, double oz) {
        double x = r.piv[i * 3] + ox, y = r.piv[i * 3 + 1] + oy, z = r.piv[i * 3 + 2] + oz;
        float[] m = o.m;
        int k = i * 12;
        return new Vec3((m[k] * x + m[k + 1] * y + m[k + 2] * z + m[k + 3]) / 16, (m[k + 4] * x + m[k + 5] * y + m[k + 6] * z + m[k + 7]) / 16, (m[k + 8] * x + m[k + 9] * y + m[k + 10] * z + m[k + 11]) / 16);
    }

    static Vec3 world(Vec3 v, Vec3 pos, float yaw) {
        double a = Math.toRadians(yaw), c = Math.cos(a), s = Math.sin(a);
        return new Vec3(pos.x + v.x * c - v.z * s, pos.y + v.y, pos.z + v.x * s + v.z * c);
    }

    // ------------------------------------------------------------------ serveur : un seul os a la fois, sans calculer tout le corps
    private final float[] tq = new float[4], tp = new float[3];

    /** Position monde d'un point attache a un os, a l'instant t de l'animation. */
    synchronized Vec3 socket(Clip c, double t, int bone, double ox, double oy, double oz, Vec3 pos, float yaw) {
        float x = wrap(c, t);
        double px = piv[bone * 3] + ox, py = piv[bone * 3 + 1] + oy, pz = piv[bone * 3 + 2] + oz;
        for (int i = bone; i >= 0; i = parent[i]) {
            double a = px - piv[i * 3], b = py - piv[i * 3 + 1], d = pz - piv[i * 3 + 2];
            if (c.rot[i] != null) {
                eval(c.rot[i], c.cuts, x, tq, 0);
                double qx = tq[0], qy = tq[1], qz = tq[2], w = tq[3], ux = 2 * (qy * d - qz * b), uy = 2 * (qz * a - qx * d), uz = 2 * (qx * b - qy * a);
                double na = a + w * ux + qy * uz - qz * uy, nb = b + w * uy + qz * ux - qx * uz, nd = d + w * uz + qx * uy - qy * ux;
                a = na;
                b = nb;
                d = nd;
            }
            if (c.pos[i] != null) { eval(c.pos[i], c.cuts, x, tp, 0); a += tp[0]; b += tp[1]; d += tp[2]; }
            px = piv[i * 3] + a;
            py = piv[i * 3 + 1] + b;
            pz = piv[i * 3 + 2] + d;
        }
        return world(new Vec3(px / 16, py / 16, pz / 16), pos, yaw);
    }

    /** Garde (tip = false) ou pointe (tip = true) de l'epee droite (hand 0) ou gauche (hand 1). */
    Vec3 blade(Clip c, double t, int hand, boolean tip, double stretch, Vec3 pos, float yaw) { return socket(c, t, bone(hand == 0 ? "swR" : "swL"), 0, 0, tip ? 86 * stretch : 6, pos, yaw); }
}
