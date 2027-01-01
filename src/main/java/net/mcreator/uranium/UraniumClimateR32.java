package net.mcreator.uranium;

/*
 * Climatisation (2026-12-23) : fluide frigorigene R32 et cycle a compression de vapeur.
 * Aucune dependance a Minecraft : ce fichier ne fait que des calculs.
 *
 * Tables : proprietes de saturation du R32 (CoolProp 7, equation d'etat de Tillner-Roth et Yokozeki),
 * enthalpies avec la reference IIR (liquide a 0 C = 200 kJ/kg). Pression en bar absolu, temperature en C.
 * Pour un autre fluide : refaire les tables, rien d'autre a changer.
 */
final class UraniumClimateR32 {
    private UraniumClimateR32() {}

    static final double T_MIN = -30, T_MAX = 70, STEP = 5;
    /** Pression de saturation (bar), de -30 a 70 C par pas de 5. */
    private static final double[] P_SAT = { 2.734, 3.346, 4.058, 4.881, 5.826, 6.906, 8.131, 9.514, 11.069, 12.808, 14.746, 16.896, 19.275, 21.898, 24.783, 27.948, 31.412, 35.199, 39.332, 43.843, 48.768 };
    /** Enthalpie du liquide sature (kJ/kg). */
    private static final double[] H_LIQ = { 149.4, 157.7, 165.9, 174.3, 182.8, 191.3, 200.0, 208.8, 217.7, 226.8, 236.1, 245.6, 255.3, 265.3, 275.6, 286.3, 297.5, 309.3, 321.9, 335.8, 351.7 };
    /** Enthalpie de la vapeur saturee (kJ/kg). */
    private static final double[] H_VAP = { 506.3, 508.2, 510.0, 511.6, 513.0, 514.3, 515.3, 516.1, 516.7, 516.9, 516.9, 516.5, 515.7, 514.5, 512.7, 510.3, 507.1, 502.9, 497.4, 490.1, 479.5 };
    /** Masse volumique de la vapeur saturee (kg/m3). */
    private static final double[] D_VAP = { 7.64, 9.27, 11.16, 13.35, 15.87, 18.77, 22.09, 25.89, 30.23, 35.19, 40.86, 47.34, 54.78, 63.34, 73.27, 84.86, 98.55, 114.99, 135.21, 161.09, 196.69 };

    /** Compression : lignes = evaporation de -20 a 25 C, colonnes = condensation de 20 a 70 C, rendement 0,7, surchauffe 6 K. */
    private static final double TE0 = -20, TC0 = 20;
    private static final double[][] WORK = {
            { 78.1, 87.4, 96.5, 105.6, 114.5, 123.3, 132.1, 140.7, 149.3, 157.8, 166.2 },
            { 66.1, 75.1, 84.0, 92.8, 101.5, 110.1, 118.6, 127.0, 135.3, 143.6, 151.8 },
            { 54.8, 63.6, 72.3, 80.8, 89.3, 97.6, 105.9, 114.0, 122.1, 130.2, 138.1 },
            { 44.2, 52.7, 61.2, 69.5, 77.7, 85.8, 93.9, 101.8, 109.7, 117.5, 125.3 },
            { 34.2, 42.5, 50.7, 58.8, 66.8, 74.7, 82.5, 90.3, 97.9, 105.5, 113.1 },
            { 24.9, 32.9, 40.9, 48.8, 56.6, 64.3, 71.9, 79.4, 86.8, 94.2, 101.6 },
            { 16.0, 23.9, 31.7, 39.3, 46.9, 54.4, 61.8, 69.1, 76.3, 83.5, 90.7 },
            { 7.8, 15.4, 23.0, 30.4, 37.8, 45.1, 52.2, 59.4, 66.4, 73.4, 80.3 },
            { 3.0, 7.4, 14.8, 22.0, 29.2, 36.3, 43.3, 50.2, 57.0, 63.8, 70.6 },
            { 3.0, 2.9, 7.1, 14.2, 21.1, 28.0, 34.8, 41.5, 48.2, 54.8, 61.3 } };
    private static final double[][] T_DISCHARGE = {
            { 85.0, 96.2, 107.3, 118.1, 128.7, 139.1, 149.3, 159.3, 169.2, 179.0, 188.6 },
            { 75.6, 86.8, 97.8, 108.5, 119.1, 129.4, 139.6, 149.6, 159.5, 169.2, 178.9 },
            { 66.9, 78.0, 88.9, 99.6, 110.1, 120.4, 130.5, 140.5, 150.3, 160.0, 169.7 },
            { 58.7, 69.7, 80.5, 91.2, 101.6, 111.9, 122.0, 131.9, 141.7, 151.4, 161.0 },
            { 51.1, 62.0, 72.7, 83.3, 93.6, 103.9, 113.9, 123.8, 133.6, 143.2, 152.8 },
            { 44.0, 54.8, 65.4, 75.9, 86.2, 96.3, 106.3, 116.2, 125.9, 135.5, 145.1 },
            { 37.5, 48.1, 58.6, 69.0, 79.2, 89.3, 99.2, 109.0, 118.7, 128.2, 137.7 },
            { 31.5, 41.9, 52.3, 62.5, 72.6, 82.6, 92.5, 102.2, 111.8, 121.3, 130.8 },
            { 28.1, 36.2, 46.4, 56.5, 66.5, 76.4, 86.2, 95.8, 105.4, 114.8, 124.2 },
            { 28.1, 33.0, 41.0, 50.9, 60.8, 70.6, 80.2, 89.8, 99.3, 108.7, 118.0 } };

    private static double lookup(double[] t, double x) {
        double i = Math.max(0, Math.min(t.length - 1.0001, (x - T_MIN) / STEP));
        int k = (int) i;
        return t[k] + (t[k + 1] - t[k]) * (i - k);
    }

    private static double lookup(double[][] t, double te, double tc) {
        double i = Math.max(0, Math.min(t.length - 1.0001, (te - TE0) / STEP)), j = Math.max(0, Math.min(t[0].length - 1.0001, (tc - TC0) / STEP));
        int a = (int) i, b = (int) j;
        double u = i - a, v = j - b;
        return (t[a][b] * (1 - u) + t[a + 1][b] * u) * (1 - v) + (t[a][b + 1] * (1 - u) + t[a + 1][b + 1] * u) * v;
    }

    /** Pression de saturation (bar) : interpolation du logarithme, presque lineaire en temperature. */
    static double pressure(double t) {
        double i = Math.max(0, Math.min(P_SAT.length - 1.0001, (t - T_MIN) / STEP));
        int k = (int) i;
        return Math.exp(Math.log(P_SAT[k]) + (Math.log(P_SAT[k + 1]) - Math.log(P_SAT[k])) * (i - k));
    }

    /** Air humide : grammes d'eau par kg d'air sature a t C (formule de Magnus, au niveau de la mer). */
    static double saturation(double t) { double p = 6.112 * Math.exp(17.62 * t / (243.12 + t)); return 622 * p / (1013.25 - p); }

    static double density(double t) { return lookup(D_VAP, t); }

    /** Les quatre points du cycle, pour 1 kg de fluide. */
    static final class Cycle {
        /** Evaporation, condensation (C), surchauffe et sous-refroidissement (K), rendement du compresseur. */
        double te, tc, superheat, subcool, eff;
        /** Pressions basse et haute (bar). */
        double pLow, pHigh;
        /** Temperatures : aspiration, refoulement, liquide avant detente (C). */
        double tSuction, tDischarge, tLiquid;
        /** Enthalpies (kJ/kg) : 1 aspiration, 2 refoulement, 3 = 4 liquide puis melange detendu. */
        double h1, h2, h3;
        /** Part de vapeur a la sortie du detendeur (0 a 1). */
        double quality;

        /** Froid produit et travail du compresseur par kg (kJ/kg). */
        double cooling() { return h1 - h3; }
        double work() { return h2 - h1; }
        double heat() { return h2 - h3; }
    }

    static Cycle cycle(double te, double tc, double superheat, double subcool, double eff) {
        Cycle c = new Cycle();
        c.te = Math.max(-20, Math.min(25, te));
        c.tc = Math.max(c.te + 2, Math.min(70, tc));
        c.superheat = superheat;
        c.subcool = subcool;
        c.eff = eff;
        c.pLow = pressure(c.te);
        c.pHigh = pressure(c.tc);
        c.tSuction = c.te + superheat;
        c.tLiquid = c.tc - subcool;
        c.h1 = lookup(H_VAP, c.te) + 1.25 * superheat;
        c.h3 = lookup(H_LIQ, c.tLiquid);
        double w07 = Math.max(1, lookup(WORK, c.te, c.tc)), w = w07 * 0.7 / eff;
        c.h2 = c.h1 + w;
        c.tDischarge = Math.max(c.tc, lookup(T_DISCHARGE, c.te, c.tc) + (w - w07) / 1.4 + (superheat - 6));
        double hl = lookup(H_LIQ, c.te), hv = lookup(H_VAP, c.te);
        c.quality = Math.max(0, Math.min(1, (c.h3 - hl) / (hv - hl)));
        return c;
    }
}
