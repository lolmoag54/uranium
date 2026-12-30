package net.mcreator.uranium;

import java.util.Locale;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

import static net.mcreator.uranium.UraniumReactorClient.*;

/**
 * Pupitres dessines (2026-12-29, demande de Paul : « ameliore le gui aussi ») : reacteur a fusion, station de pompage, pompe a petrole. Code personnalise verrouille, client seulement.
 * Meme style que la salle de controle du reacteur a fission (UraniumReactorClient), dont viennent les outils de dessin.
 * Les nombres arrivent par UraniumMultiblocks.Menu.info ; les boutons partent par clickMenuButton.
 */
final class UraniumConsoles {
    static final int W = 256, H = 236, PLASMA = 0xFFC77DFF, OILY = 0xFFE0A040;

    private UraniumConsoles() {}

    static final class Console extends AbstractContainerScreen<UraniumMultiblocks.Menu> {
        final Board b = new Board();
        final UraniumMultiblocks.Kind kind;
        /** valeurs affichees, amorties */
        double heat, water, valve, glow, tank, swing, level;

        Console(UraniumMultiblocks.Menu m, Inventory inv, Component title) { super(m, inv, title, W, H); kind = m.kind; }

        private int v(int i) { return menu.info.get(i); }
        private Runnable press(int id) { return () -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id); }

        @Override
        public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractBackground(g, mx, my, a);
            b.frameTime();
            int x = leftPos, y = topPos, state = v(7);
            boolean formed = v(4) != 0, fusion = kind == UraniumMultiblocks.Kind.FUSION;
            int lamp = !formed ? DIM : fusion ? new int[]{DIM, WARN, GOOD, BAD}[state & 3] : new int[]{DIM, BAD, GOOD, BAD, WARN}[Math.min(4, state)];
            b.shell(g, x, y, W, H, kind.title.toUpperCase(Locale.ROOT), lamp);
            panel(g, x + 6, y + 20, 116, 130);
            panel(g, x + 125, y + 20, 125, 130);
            panel(g, x + 6, y + 153, 38, 77);
            panel(g, x + 213, y + 153, 37, 77);
            inventory(g, x + 47, y + 153);
            if (fusion) fusion(g, x, y, mx, my, formed, state);
            else { if (kind == UraniumMultiblocks.Kind.OIL) oil(g, x, y, state); else water(g, x, y, state); side(g, x, y, mx, my, formed, state); }
            energy(g, x + 219, y + 158, fusion);
            boolean on = state != 0;
            b.button(g, mx, my, x + 217, y + 213, 29, 13, on ? "ON" : "OFF", on, GOOD, on ? "Click to stop. A redstone signal on the controller stops it too." : "Stopped, by you or by redstone.\nClick to start.", press(0));
            b.button(g, mx, my, x + 232, y + 197, 14, 13, "?", false, DIM, UraniumFactory.how(kind).substring(UraniumFactory.how(kind).indexOf('\n') + 1), () -> {});
        }

        // ------------------------------------------------------------------ fusion
        private void fusion(GuiGraphicsExtractor g, int x, int y, int mx, int my, boolean formed, int state) {
            int out = v(3), charge = state == 2 ? 1000 : v(0), wet = v(13), all = v(14);
            boolean burning = state == 2 && out > 0;
            heat = b.ease(heat, v(6), 5);
            water = b.ease(water, v(9), 5);
            valve = b.ease(valve, v(10), 6);
            glow = b.ease(glow, burning ? 1 : state == 1 ? 0.15 + 0.5 * charge / 1000 : 0, 3);

            tokamak(g, x + 64, y + 77, wet, all);
            String s = !formed ? "NOT COMPLETE" : state == 0 ? "STOPPED" : state == 3 ? "OVERHEATED: COOLING" : state == 1 ? (out > 0 ? "IGNITION " + charge / 10 + "%" : charge > 0 ? "NO POWER, " + charge / 10 + "%" : "NEEDS FUEL AND POWER") : burning ? "PLASMA STABLE" : "STORAGE FULL OR NO FUEL";
            small(g, font, s, x + 64 - font.width(s) * 0.375f, y + 139, state == 3 ? BAD : burning ? GOOD : WARN, 0.75f);

            // chaleur : la plage verte est celle du bonus
            double lo = UraniumMultiblocks.FU_LOW / 100, hi = UraniumMultiblocks.FU_HIGH / 100;
            boolean good = heat >= lo * 100 && heat <= hi * 100;
            dial(g, font, x + 160, y + 53, 27, heat / 100, q -> q < lo ? COLD : q <= hi ? GOOD : q < 0.9 ? WARN : BAD, Math.round(heat) + "%", "HEAT");
            b.zones.add(new Zone(x + 130, y + 24, 60, 50, null, "Heat of the reactor.\nGreen, " + (int) UraniumMultiblocks.FU_LOW + " to " + (int) UraniumMultiblocks.FU_HIGH + "%: 15% more power.\n100%: it shuts down and rests for a minute."));
            small(g, font, burning ? "OUTPUT" : state == 1 ? "IGNITION" : "OUTPUT", x + 194, y + 27, DIM, 0.75f);
            small(g, font, state == 1 ? charge / 10 + "%" : fe(burning ? out : 0), x + 194, y + 35, INK, 1);
            small(g, font, state == 1 ? "of 4 M FE" : "FE/t", x + 194, y + 45, DIM, 0.75f);
            frame(g, x + 194, y + 55, 50, 13, burning && good ? mix(DARK, GOOD, 0.35) : DEEP);
            small(g, font, "BONUS +15%", x + 197, y + 59, burning && good ? 0xFFFFFFFF : 0xFF5A636E, 0.75f);

            bar(g, x + 130, y + 77, 115, "WATER  " + wet + "/" + all + " condensers", Math.round(water) + "%", water / 100, water < 10 ? BAD : COLD, "Water in the condensers.\nA coolant pipe against any side fills them, a water bucket too.");
            bar(g, x + 130, y + 92, 115, "COOLANT FLOW", String.format(Locale.ROOT, "%.1f mB/t", v(15) / 10.0), valve / 100, STEAMY, "How far the valve is open: " + v(10) + "%.\nThe hotter the reactor, the more heat the water takes away.");

            small(g, font, "POWER", x + 130, y + 113, DIM, 0.75f);
            String[] p = {"50", "100", "150"}, tip = {"Half the output, half the heat, half the fuel.", "Normal output. One condenser is enough, with the valve open.", "Half more output, heat and fuel. Needs two condensers with water."};
            for (int i = 0; i < 3; i++) b.button(g, mx, my, x + 157 + i * 30, y + 109, 28, 13, p[i], v(11) == i, i == 2 ? HOT : i == 1 ? GOOD : COLD, tip[i], press(1 + i));
            small(g, font, "VALVE", x + 130, y + 131, DIM, 0.75f);
            String[] f = {"AUTO", "33", "66", "MAX"};
            for (int i = 0; i < 4; i++) b.button(g, mx, my, x + 157 + (i == 0 ? 0 : 9 + i * 20), y + 127, i == 0 ? 27 : 19, 13, f[i], v(12) == i, COLD, i == 0 ? "Opens just enough to hold " + (int) UraniumMultiblocks.FU_AIM + "%, in the green." : "Fixed opening. Too far open and the reactor runs too cold for the bonus.", press(4 + i));

            // combustible et purge
            slot(g, x + 17, y + 169);
            small(g, font, "FUEL", x + 17, y + 159, DIM, 0.75f);
            if (state == 2) { g.fill(x + 17, y + 189, x + 35, y + 191, 0xFF0B0D10); g.fill(x + 17, y + 189, x + 17 + 18 * (1000 - v(0)) / 1000, y + 191, PLASMA); }
            boolean can = v(9) * 80L * all >= UraniumMultiblocks.FU_FLUSH && v(6) > 5;
            b.button(g, mx, my, x + 9, y + 197, 32, 28, "FLUSH", can && v(6) > 75 && b.time % 0.6 < 0.3, BAD, "Emergency flush: " + (int) UraniumMultiblocks.FU_FLUSH + " mB of water at once, heat down by " + (int) UraniumMultiblocks.FU_DROP + "%." + (can ? "" : "\nNot now: too little water, or already cold."), can ? press(8) : null);
        }

        /** Le tore vu de dessus : coque, seize aimants, plasma qui tourne, condenseurs au fond. */
        private void tokamak(GuiGraphicsExtractor g, int cx, int cy, int wet, int all) {
            int hot = mix(PLASMA, HOT, (heat - 55) / 45);
            for (int i = 0; i < 64; i++) {
                double an = Math.PI * 2 * i / 64;
                ray(g, cx, cy, an, 44, 50, 2.6f, i % 8 == 0 ? 0xFF6A7684 : 0xFF4A5462);
                ray(g, cx, cy, an, 23, 43, 2.3f, mix(0xFF14171C, 0xFF3A2A50, glow * 0.6));
                double wave = 0.5 + 0.5 * Math.sin(an * 3 - b.time * 9) * Math.sin(an * 2 + b.time * 5);
                if (glow > 0.02) {
                    ray(g, cx, cy, an, 26 + (float) wave * 2, 40 - (float) wave * 2, 2, alpha(hot, glow * (0.35 + 0.3 * wave)));
                    ray(g, cx, cy, an, 30 + (float) wave, 36 - (float) wave, 1.8f, alpha(mix(hot, 0xFFFFFFFF, 0.45 + 0.4 * wave), glow));
                }
            }
            for (int i = 0; i < 16; i++) {
                double an = Math.PI * 2 * (i + 0.5) / 16;
                ray(g, cx, cy, an, 20, 26, 2.6f, 0xFF7A4A24);
                ray(g, cx, cy, an, 40, 46, 3.4f, 0xFFA8652E);
                ray(g, cx, cy, an, 42, 44, 3.4f, 0xFFD08A48);
            }
            for (int i = 0; i < 32; i++) ray(g, cx, cy, Math.PI * 2 * i / 32, 0, 19, 2, i % 4 == 0 ? 0xFF3F4853 : 0xFF333B45);
            for (int i = 0; i < 32; i++) ray(g, cx, cy, Math.PI * 2 * i / 32, 0, 7, 0.9f, mix(0xFF20252C, hot, glow * 0.8));
            // condenseurs : bleus s'ils ont de l'eau, avec la vapeur quand la vanne est ouverte
            for (int i = 0; i < Math.min(all, 6); i++) {
                int px = cx + (i % 2 == 0 ? -1 : 1) * (12 + 14 * (i / 2)) - 6, py = cy - 55;
                frame(g, px, py, 12, 10, i < wet ? mix(DEEP, COLD, 0.3) : DEEP);
                int h = (int) Math.round(8 * Math.min(1, water / 100));
                if (i < wet) g.fill(px + 1, py + 9 - Math.max(1, h), px + 11, py + 9, COLD);
                if (i < wet && v(15) > 0) for (int k = 0; k < 3; k++) { double t = (b.time * 0.9 + k / 3.0 + i * 0.17) % 1; int q = px + 3 + k * 3; g.fill(q, cy - 44 + (int) (t * 9), q + 1, cy - 42 + (int) (t * 9), alpha(COLD, 1 - t)); }
            }
        }

        // ------------------------------------------------------------------ pompes
        /** Panneau de droite, commun aux deux pompes. */
        private void side(GuiGraphicsExtractor g, int x, int y, int mx, int my, boolean formed, int state) {
            boolean oil = kind == UraniumMultiblocks.Kind.OIL;
            int col = oil ? OILY : COLD, most = oil ? UraniumOil.OIL_FLOW : UraniumOil.WATER_FLOW;
            level = b.ease(level, v(5), 5);
            dial(g, font, x + 160, y + 55, 27, level / most, q -> col, String.valueOf(v(5)), "mB/t");
            String s = !formed ? "Not complete" : switch (state) { case UraniumOil.NO_POWER -> "No power"; case UraniumOil.RUNNING -> oil && v(10) == 0 ? "Almost dry" : "Pumping"; case UraniumOil.DRY -> oil ? "No oil below" : "No water"; case UraniumOil.FULL -> oil ? "Tank full" : v(8) == 0 ? "No pipe" : "Pipes full"; default -> "Stopped"; };
            small(g, font, "STATUS", x + 194, y + 27, DIM, 0.75f);
            small(g, font, s, x + 194, y + 35, state == UraniumOil.RUNNING ? GOOD : state == UraniumOil.OFF ? DIM : WARN, 0.75f);
            small(g, font, oil ? "MACHINES FED" : "PIPES FED", x + 194, y + 48, DIM, 0.75f);
            small(g, font, String.valueOf(v(8)), x + 194, y + 56, INK, 1);
            if (oil) {
                bar(g, x + 130, y + 84, 115, "CRUDE OIL TANK", fe(v(0) * UraniumOil.TANK / 1000.0) + " mB", v(0) / 1000.0, OILY, "Goes out by oil pipelines, against any side.\nAlso to a fluid cabinet or an import bus.\nOr put an empty bucket in the left slot.");
                bar(g, x + 130, y + 101, 115, "OIL FIELD", v(11) == 0 ? "none" : fe(v(10)) + " buckets", v(11) == 0 ? 0 : (double) v(10) / v(11), 0xFF8A6A3A, "What is left under the drill pipe.\nOutside a field: the oil blocks right below, one bucket each.\nAn empty field still gives " + UraniumOil.OIL_TRICKLE + " mB/t, for ever.");
                small(g, font, state == UraniumOil.DRY ? "Find a field with a seismic" : "Feeds oil refineries and", x + 130, y + 124, DIM, 0.75f);
                small(g, font, state == UraniumOil.DRY ? "prospector, drill within " + UraniumOil.WELL + " blocks." : "oil generators by pipeline.", x + 130, y + 132, DIM, 0.75f);
                slot(g, x + 17, y + 165);
                slot(g, x + 17, y + 203);
                small(g, font, "EMPTY", x + 15, y + 157, DIM, 0.7f);
                small(g, font, "CRUDE", x + 15, y + 195, DIM, 0.7f);
                for (int i = 0; i < 4; i++) g.fill(x + 22 + i, y + 186 + i, x + 30 - i, y + 187 + i, DIM);
            } else {
                bar(g, x + 130, y + 84, 115, "WATER INTAKE", v(6) + " / " + UraniumOil.WATER_FULL + " sources", (double) v(6) / UraniumOil.WATER_FULL, COLD, "Water source blocks that touch the station, on the sides or below.\n" + UraniumOil.WATER_FULL + " give the full flow.");
                small(g, font, "Coolant pipes against any side", x + 130, y + 108, DIM, 0.75f);
                small(g, font, "are filled, all at the same time.", x + 130, y + 116, DIM, 0.75f);
                small(g, font, "Right-click it with an empty", x + 130, y + 128, DIM, 0.75f);
                small(g, font, "bucket to take water.", x + 130, y + 136, DIM, 0.75f);
                for (int i = 0; i < 9; i++) { double t = (b.time * (state == UraniumOil.RUNNING ? 0.5 : 0) + i / 9.0) % 1; int px = x + 14 + i * 7 % 24, py = y + 222 - (int) (t * 60); frame(g, px, py, 3, 3, mix(DARK, COLD, 0.7 * (1 - t))); }
            }
        }

        /** Coupe du terrain : le balancier, la gaine, et le gisement qui baisse. */
        private void oil(GuiGraphicsExtractor g, int x, int y, int state) {
            int l = x + 7, r = x + 121, top = y + 21, soil = y + 92, low = y + 149;
            boolean run = state == UraniumOil.RUNNING;
            tank = b.ease(tank, v(11) == 0 ? 0 : (double) v(10) / v(11), 4);
            if (run) swing += b.dt * 1.8;
            g.fill(l, top, r, soil, 0xFF1C2733);
            for (int i = 0; i < 4; i++) g.fill(l, soil - 12 + i * 3, r, soil - 9 + i * 3, alpha(0xE0A040, 0.04 + i * 0.03));
            g.fill(l, soil, r, low, 0xFF3A2E22);
            g.fill(l, soil, r, soil + 3, 0xFF5A4A30);
            for (int i = 0; i < 40; i++) g.fill(l + i * 37 % 113, soil + 6 + i * 23 % 48, l + i * 37 % 113 + 2, soil + 7 + i * 23 % 48, 0xFF2E241A);
            int well = x + 96, cy = y + 133;
            if (v(11) > 0) for (int i = -10; i <= 10; i++) { // la poche
                int w = (int) Math.round(Math.sqrt(Math.max(0, 1 - i * i / 121.0)) * 42), px = Math.max(l, well - 14 - w), pr = Math.min(r, well - 14 + w);
                boolean full = 10 - i <= 20 * tank + 1;
                g.fill(px, cy + i, pr, cy + i + 1, full ? (i == 10 - (int) (20 * tank) ? 0xFF6A5230 : 0xFF0C0A08) : 0xFF241C14);
            }
            g.fill(well - 2, soil - 6, well + 3, cy, 0xFF6A7684);
            g.fill(well - 1, soil - 6, well + 2, cy, 0xFF20252C);
            if (run) for (int i = 0; i < 5; i++) { int q = cy - (int) ((b.time * 14 + i * 9) % 44); g.fill(well - 1, q, well + 2, q + 4, OILY); }
            // la pompe
            double a = Math.sin(swing) * 0.22;
            float px = x + 62, py = y + 48;
            g.fill(x + 24, soil - 3, x + 104, soil, 0xFF4A5462);
            for (int i = 0; i < 2; i++) ray(g, px, py, Math.PI / 2 + (i == 0 ? 0.24 : -0.24), 0, 43, 1.6f, 0xFFC8642E);
            g.fill(x + 24, soil - 17, x + 42, soil - 3, 0xFF5D6446);
            g.fill(x + 26, soil - 15, x + 40, soil - 9, 0xFF3F4530);
            for (int i = 0; i < 4; i++) ray(g, x + 33, soil - 20, swing + Math.PI * i / 2, 0, 9, 1.4f, 0xFF8A949E);
            ray(g, px, py, a, -36, 32, 2.6f, 0xFFE07A2E);
            ray(g, px, py, a, -36, 32, 0.6f, 0xFFFFB070);
            for (int i = -4; i <= 4; i++) ray(g, px, py, a + i * 0.055, 31, 36, 1.6f, 0xFFE07A2E); // la tete de cheval
            float bx = px - (float) Math.cos(a) * 32, by = py - (float) Math.sin(a) * 32, kx = x + 33 + (float) Math.cos(swing) * 8, ky = soil - 20 + (float) Math.sin(swing) * 8;
            ray(g, bx, by, Math.atan2(ky - by, kx - bx), 0, (float) Math.hypot(kx - bx, ky - by), 0.8f, 0xFFB9C2CC);
            int head = Math.round(py + (float) Math.sin(a) * 34);
            g.fill(well, head, well + 1, soil - 6, 0xFFB9C2CC);
            g.fill(well - 5, soil - 9, well + 6, soil - 3, 0xFF8A3A2A);
            g.outline(x + 6, y + 20, 116, 130, LINE);
        }

        /** La station : deux turbines dans l'eau, et le debit vers les tuyaux. */
        private void water(GuiGraphicsExtractor g, int x, int y, int state) {
            int l = x + 7, r = x + 121, sea = y + 104, low = y + 149;
            boolean run = state == UraniumOil.RUNNING;
            if (run) swing += b.dt * 7;
            tank = b.ease(tank, Math.min(1, (double) v(6) / UraniumOil.WATER_FULL), 4);
            g.fill(l, y + 21, r, low, 0xFF18212B);
            int up = low - (int) Math.round((low - sea) * tank);
            for (int px = l; px < r; px++) { int q = up + (tank < 0.02 ? 0 : (int) Math.round(Math.sin(px * 0.16 + b.time * 2) * 1.5)); if (q < low) { g.fill(px, q, px + 1, low, 0xFF1F5E94); g.fill(px, q, px + 1, Math.min(low, q + 2), 0xFF6AC8FF); } }
            frame(g, x + 16, y + 52, 96, 48, 0xFF3A4C5C);
            g.fill(x + 17, y + 53, x + 111, y + 56, 0xFF6A8298);
            for (int i = 0; i < 2; i++) {
                int cx = x + 40 + i * 48, cy = y + 77;
                for (int k = 0; k < 24; k++) ray(g, cx, cy, Math.PI * 2 * k / 24, 0, 17, 2.4f, k % 6 == 0 ? 0xFF56687A : 0xFF20272F);
                for (int k = 0; k < 6; k++) ray(g, cx, cy, swing * (i == 0 ? 1 : -1) + Math.PI * k / 3, 2, 14, 2.4f, mix(0xFF5A6672, COLD, run ? 0.55 : 0));
                for (int k = 0; k < 8; k++) ray(g, cx, cy, Math.PI * k / 4, 0, 3.4f, 1.4f, 0xFFB9C2CC);
                g.fill(cx - 5, y + 100, cx + 5, y + 138, 0xFF56687A); // crepine
                g.fill(cx - 3, y + 100, cx + 3, y + 138, 0xFF20272F);
                if (run) for (int k = 0; k < 4; k++) { int q = y + 134 - (int) ((b.time * 30 + k * 9) % 34); g.fill(cx - 2, q, cx + 2, q + 3, COLD); }
                g.fill(cx - 7, y + 136, cx + 7, y + 140, 0xFF8A949E);
            }
            g.fill(x + 14, y + 36, x + 114, y + 45, 0xFF56687A); // collecteur
            g.fill(x + 14, y + 38, x + 114, y + 43, 0xFF20272F);
            for (int i = 0; i < 2; i++) g.fill(x + 36 + i * 48, y + 45, x + 44 + i * 48, y + 52, 0xFF56687A);
            if (run) for (int k = 0; k < 9; k++) { int q = (int) ((b.time * 40 + k * 11) % 98); g.fill(x + 15 + q, y + 39, x + 15 + q + 5, y + 42, COLD); }
            g.outline(x + 6, y + 20, 116, 130, LINE);
        }

        // ------------------------------------------------------------------ communs
        private void bar(GuiGraphicsExtractor g, int x, int y, int w, String name, String value, double k, int col, String tip) {
            small(g, font, name, x, y, DIM, 0.75f);
            small(g, font, value, x + w - font.width(value) * 0.75f, y, INK, 0.75f);
            g.fill(x, y + 7, x + w, y + 12, 0xFF0B0D10);
            int n = (int) Math.round((w - 2) * Math.max(0, Math.min(1, k)));
            g.fill(x + 1, y + 8, x + 1 + n, y + 11, col);
            if (n > 0) g.fill(x + 1, y + 8, x + 1 + n, y + 9, mix(col, 0xFFFFFFFF, 0.4));
            b.zones.add(new Zone(x, y, w, 13, null, tip));
        }

        /** Reserve du port : sortie pour la fusion, entree pour les pompes. */
        private void energy(GuiGraphicsExtractor g, int x, int y, boolean out) {
            double k = (double) v(1) / Math.max(1, v(2));
            small(g, font, "FE", x + 13, y + 1, DIM, 0.75f);
            g.fill(x, y, x + 10, y + 52, 0xFF0B0D10);
            for (int i = 0; i < 13; i++) g.fill(x + 1, y + 48 - i * 4, x + 9, y + 51 - i * 4, i < Math.round(13 * k) ? mix(0xFFB03A2A, 0xFFFFD24A, i / 12.0) : 0xFF1E232A);
            b.zones.add(new Zone(x, y, 12, 52, null, (out ? "Power port: " : "Energy port: ") + fe(v(1) * 10.0) + " / " + fe(v(2) * 10.0) + " FE" + (out ? "" : "\nUses " + (kind == UraniumMultiblocks.Kind.OIL ? UraniumOil.OIL_FE : UraniumOil.WATER_FE) + " FE/t.")));
        }

        private void slot(GuiGraphicsExtractor g, int x, int y) {
            g.fill(x, y, x + 18, y + 18, 0xFFE6E6E6);
            g.fill(x, y, x + 17, y + 17, 0xFF3A3F46);
            g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
        }
        private void inventory(GuiGraphicsExtractor g, int x, int y) { for (int r = 0; r < 4; r++) for (int c = 0; c < 9; c++) slot(g, x + c * 18, y + (r == 3 ? 58 : r * 18)); }

        @Override protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {}
        @Override protected void extractTooltip(GuiGraphicsExtractor g, int mx, int my) { super.extractTooltip(g, mx, my); if (hoveredSlot == null && menu.getCarried().isEmpty()) b.tips(g, mx, my); }
        @Override public boolean mouseClicked(MouseButtonEvent e, boolean dbl) { return menu.getCarried().isEmpty() && b.click(e) || super.mouseClicked(e, dbl); }
    }
}
