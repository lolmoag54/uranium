package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Le calcul d'un reseau electrique (2026-12-29, demande de Frivolus). Aucune classe du jeu ici : il se teste seul. Code personnalise verrouille ; tout le reste est dans UraniumWires.
 *
 * Un reseau = des bornes reliees par des fils. Loi des noeuds : en chaque borne, ce qui arrive repart. Loi d'Ohm : un fil laisse passer (Va - Vb) / R et perd R x I x I.
 *  - Source : tient sa tension tant qu'on ne lui demande pas plus que sa puissance ; au-dela, elle donne tout ce qu'elle a.
 *  - Load (appareil) : veut une puissance, dans une plage de tension. Tension trop haute ou d'une autre classe : il se coupe. Chute de tension en bout de ligne : il ralentit jusqu'a ce qu'elle remonte.
 *  - Pas assez de puissance : tous les appareils recoivent la meme part (share).
 * Volts, amperes, watts. Le retour du courant est sous-entendu : un seul fil par liaison, pas de boucle a fermer.
 */
public final class UraniumCircuit {
    /** Une tension plus basse que cela (part de la tension du reseau) ne fait plus monter le courant : le calcul reste stable. */
    private static final double FLOOR = 0.5;
    private static final double INNER = 0.002;

    public enum State { OK, IDLE, NO_POWER, SHARED, DROP, TOO_HIGH, TOO_LOW }

    public static final class Source {
        public final int node;
        public final double volts, max;
        /** Resultat : puissance donnee (W) ; tripped : branchee sur un reseau d'une autre tension. */
        public double watts;
        public boolean tripped;
        private boolean limited, off;
        public Source(int node, double volts, double max) { this.node = node; this.volts = volts; this.max = max; }
    }

    public static final class Load {
        public final int node;
        public final double low, high, want;
        /** Resultat : puissance recue (W) et etat. */
        public double got;
        public State state = State.NO_POWER;
        private double cut = 1;
        public Load(int node, double low, double high, double want) { this.node = node; this.low = low; this.high = high; this.want = want; }
    }

    public static final class Line {
        public final int a, b;
        public final double ohms;
        public double amps;
        public Line(int a, int b, double ohms) { this.a = a; this.b = b; this.ohms = Math.max(1e-5, ohms); }
        public double lost() { return amps * amps * ohms; }
    }

    public final int size;
    public final List<Source> sources = new ArrayList<>();
    public final List<Load> loads = new ArrayList<>();
    public final List<Line> lines = new ArrayList<>();
    /** Resultats : tension de chaque borne, tension de reference, part servie (0 a 1), pertes et total donne (W). */
    public double[] volts;
    public double reference, share = 1, lost, given;

    public UraniumCircuit(int size) { this.size = size; volts = new double[size]; }

    public UraniumCircuit solve() {
        for (Source s : sources) if (s.max > 0) reference = Math.max(reference, s.volts);
        if (reference <= 0) return this; // rien n'alimente ce reseau
        double supply = 0, want = 0;
        for (Source s : sources) {
            s.tripped = s.volts > 0 && s.max > 0 && s.volts < reference * 0.9;
            s.off = s.tripped || s.max <= 0;
            if (!s.off) supply += s.max;
        }
        for (Load d : loads) {
            if (reference > d.high) { d.state = State.TOO_HIGH; d.cut = 0; }
            else if (reference < d.low) { d.state = State.TOO_LOW; d.cut = 0; }
            else want += d.want;
        }
        share = want > 0 ? Math.min(1, supply / want) : 1;
        java.util.Arrays.fill(volts, reference);
        for (int round = 0; round < 60; round++) {
            double[] next = nodes();
            double move = 0;
            for (int i = 0; i < size; i++) { move = Math.max(move, Math.abs(next[i] - volts[i])); volts[i] = next[i]; }
            boolean calm = move < reference * 2e-5;
            // les sources : qui depasse sa puissance, qui recoit du courant au lieu d'en donner
            Source strongest = null;
            boolean held = false;
            for (Source s : sources) {
                if (s.off) { s.watts = 0; continue; }
                double i = s.limited ? s.max / Math.max(volts[s.node], reference * FLOOR) : (s.volts - volts[s.node]) / INNER;
                s.watts = i * volts[s.node];
                if (!s.limited && s.watts > s.max * 1.0005) { s.limited = true; s.watts = s.max; calm = false; }
                else if (!s.limited) held = true;
                if (!s.limited && s.watts < -1e-3) s.watts = 0;
                if (strongest == null || s.max > strongest.max) strongest = s;
            }
            if (!held && strongest != null) { // toutes a fond : une reste la reference, et tout le monde recoit un peu moins
                strongest.limited = false;
                share *= 0.97;
                calm = false;
            }
            // chute de tension : l'appareil au bout de la ligne ralentit
            for (Load d : loads) if (d.cut > 0 && d.state != State.TOO_HIGH && d.state != State.TOO_LOW) {
                double v = volts[d.node];
                if (v < d.low * 0.999) { d.cut *= Math.max(0.5, 1 - 3 * (d.low - v) / reference - 0.02); calm = false; }
            }
            if (calm) break;
        }
        given = lost = 0;
        for (Source s : sources) given += s.watts;
        for (Line w : lines) { w.amps = (volts[w.a] - volts[w.b]) / w.ohms; lost += w.lost(); }
        for (Load d : loads) {
            if (d.state == State.TOO_HIGH || d.state == State.TOO_LOW) continue;
            d.got = d.want * d.cut * share;
            d.state = d.want <= 0 ? State.IDLE : d.cut < 0.97 ? State.DROP : share < 0.97 ? State.SHARED : State.OK;
        }
        return this;
    }

    /** Systeme lineaire des noeuds, resolu par elimination, les bornes les moins reliees d'abord : presque gratuit pour des lignes et des etoiles. */
    private double[] nodes() {
        double[] diag = new double[size], right = new double[size];
        List<Map<Integer, Double>> row = new ArrayList<>(size);
        for (int i = 0; i < size; i++) { row.add(new HashMap<>()); diag[i] = 1e-9; }
        for (Line w : lines) {
            if (w.a == w.b) continue;
            double g = 1 / w.ohms;
            diag[w.a] += g; diag[w.b] += g;
            row.get(w.a).merge(w.b, -g, Double::sum);
            row.get(w.b).merge(w.a, -g, Double::sum);
        }
        for (Source s : sources) {
            if (s.off) continue;
            if (s.limited) right[s.node] += s.max / Math.max(volts[s.node], reference * FLOOR);
            else { diag[s.node] += 1 / INNER; right[s.node] += s.volts / INNER; }
        }
        for (Load d : loads) if (d.cut > 0) right[d.node] -= d.want * d.cut * share / Math.max(volts[d.node], reference * FLOOR);

        int[] order = new int[size];
        boolean[] done = new boolean[size];
        PriorityQueue<long[]> todo = new PriorityQueue<>((x, y) -> x[0] != y[0] ? Long.compare(x[0], y[0]) : Long.compare(x[1], y[1]));
        for (int i = 0; i < size; i++) todo.add(new long[]{row.get(i).size(), i});
        for (int n = 0; n < size; ) {
            long[] t = todo.poll();
            int i = (int) t[1];
            if (done[i]) continue;
            if (t[0] != row.get(i).size()) { todo.add(new long[]{row.get(i).size(), i}); continue; }
            done[i] = true;
            order[n++] = i;
            List<Map.Entry<Integer, Double>> near = new ArrayList<>(row.get(i).entrySet());
            for (Map.Entry<Integer, Double> a : near) {
                int j = a.getKey();
                double k = a.getValue() / diag[i];
                Map<Integer, Double> r = row.get(j);
                r.remove(i);
                diag[j] -= k * a.getValue();
                right[j] -= k * right[i];
                for (Map.Entry<Integer, Double> b : near) if (b.getKey() != j) r.merge(b.getKey(), -k * b.getValue(), Double::sum);
                todo.add(new long[]{r.size(), j});
            }
        }
        double[] v = new double[size];
        for (int n = size - 1; n >= 0; n--) {
            int i = order[n];
            double s = right[i];
            for (Map.Entry<Integer, Double> e : row.get(i).entrySet()) s -= e.getValue() * v[e.getKey()];
            v[i] = s / diag[i];
        }
        return v;
    }
}
