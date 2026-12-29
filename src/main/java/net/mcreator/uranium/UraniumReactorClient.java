package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.mcreator.uranium.client.gui.ReactorcontrolguiScreen;
import net.mcreator.uranium.world.inventory.ReactorcontrolguiMenu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.jspecify.annotations.Nullable;

import static net.mcreator.uranium.UraniumReactor.*;

/**
 * Reacteur et turbine, partie client (2026-12-25). Element MCreator « Code personnalise » verrouille.
 *
 * - Salle de controle : remplace l'ancien ecran du reacteur (l'element Reactorcontrolgui garde seulement les quatre cases).
 *   Tout est dessine par le code : coupe du coeur en direct, cadran de chaleur, jauges, bilan electrique, securites.
 *   Les barres se reglent en cliquant dans le coeur, a la molette ou avec les boutons.
 * - Le meme panneau s'ouvre a distance depuis un ecran de controle (reactor_monitor), sans les cases, avec la courbe de chaleur.
 * - Ecran de la turbine, et rotor anime.
 */
@EventBusSubscriber(modid = UraniumReactor.MODID, value = Dist.CLIENT)
public final class UraniumReactorClient {
    static final int INK = 0xFFD8DEE6, DIM = 0xFF8C98A6, DARK = 0xFF1B1F26, DEEP = 0xFF101318, MID = 0xFF2A3038, LINE = 0xFF4A5462,
            COLD = 0xFF4FB4FF, HOT = 0xFFFF5A3C, GOOD = 0xFF57D66B, WARN = 0xFFF0B93A, BAD = 0xFFFF4B4B, STEAMY = 0xFFC9D6E2;
    static final int W = 331, H = 240;

    private UraniumReactorClient() {}

    static CompoundTag last = new CompoundTag();
    static long lastPos;

    static void accept(View v) {
        Minecraft mc = Minecraft.getInstance();
        if (v.data().getBooleanOr("closed", false)) {
            if (mc.screen instanceof Remote || mc.screen instanceof TurbineScreen) mc.setScreen(null);
            return;
        }
        if (v.kind() == V_REACTOR) {
            last = v.data();
            lastPos = v.pos();
            if (mc.screen instanceof ControlRoom c) c.deck.feed(v.data(), v.pos());
            else if (mc.screen instanceof Remote r) r.deck.feed(v.data(), v.pos());
            else if (v.open()) mc.setScreen(new Remote(v.data(), v.pos()));
        } else if (mc.screen instanceof TurbineScreen t) t.v = v.data();
        else if (v.open()) mc.setScreen(new TurbineScreen(v.data(), v.pos()));
    }

    static void order(int op, long pos, int value) { ClientPacketDistributor.sendToServer(new Order(op, pos, value)); }

    @SubscribeEvent
    public static void swap(ScreenEvent.Opening e) {
        if (e.getNewScreen() instanceof ReactorcontrolguiScreen s) {
            Minecraft mc = Minecraft.getInstance();
            e.setNewScreen(new ControlRoom(s.getMenu(), mc.player.getInventory(), s.getTitle()));
        }
    }

    // ================================================================== outils de dessin
    static float f(CompoundTag t, String k) { return t.getFloatOr(k, 0); }

    static int mix(int a, int b, double k) {
        k = clamp(k, 0, 1);
        int r = 0;
        for (int s = 0; s < 32; s += 8) r |= (int) Math.round((a >>> s & 255) + ((b >>> s & 255) - (a >>> s & 255)) * k) << s;
        return r;
    }

    static int alpha(int c, double a) { return (int) (clamp(a, 0, 1) * 255) << 24 | c & 0xFFFFFF; }
    static int heat(double h) { return h < 50 ? mix(GOOD, WARN, h / 50) : mix(WARN, BAD, (h - 50) / 40); }
    static String fe(double v) { return String.format(Locale.ROOT, "%,d", Math.round(v)).replace(',', ' '); }

    static void frame(GuiGraphicsExtractor g, int x, int y, int w, int h, int fill) {
        g.fill(x, y, x + w, y + h, LINE);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    }

    /** Panneau sombre a quatre vis, comme les autres machines. */
    static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        frame(g, x, y, w, h, DARK);
        for (int i = 0; i < 4; i++) {
            int sx = i % 2 == 0 ? x + 2 : x + w - 3, sy = i < 2 ? y + 2 : y + h - 3;
            g.fill(sx, sy, sx + 1, sy + 1, DIM);
        }
    }

    static void small(GuiGraphicsExtractor g, Font font, String s, float x, float y, int col, float k) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(k, k);
        g.text(font, s, 0, 0, col, false);
        g.pose().popMatrix();
    }

    static void ray(GuiGraphicsExtractor g, float cx, float cy, double angle, float r0, float r1, float half, int col) {
        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().rotate((float) angle);
        g.pose().scale(0.25f, 0.25f);
        g.fill(Math.round(r0 * 4), Math.round(-half * 4), Math.round(r1 * 4), Math.max(Math.round(-half * 4) + 1, Math.round(half * 4)), col);
        g.pose().popMatrix();
    }

    /** Cadran : arc de 210 degres, zones colorees, aiguille amortie. */
    static void dial(GuiGraphicsExtractor g, Font font, float cx, float cy, float r, double k, java.util.function.DoubleFunction<Integer> zones, String value, String unit) {
        double from = Math.toRadians(165), sweep = Math.toRadians(210);
        int n = 70;
        for (int i = 0; i <= n; i++) {
            double q = i / (double) n;
            ray(g, cx, cy, from + sweep * q, r - 5, r, r * 0.032f, q <= k ? zones.apply(q) : mix(zones.apply(q), DEEP, 0.78));
        }
        for (int i = 0; i <= 10; i++) ray(g, cx, cy, from + sweep * i / 10, r - (i % 5 == 0 ? 10 : 8), r - 6, 0.4f, DIM);
        ray(g, cx, cy, from + sweep * clamp(k, 0, 1.02), -4, r - 9, 0.75f, 0xFFF2F5F8);
        g.fill(Math.round(cx) - 2, Math.round(cy) - 2, Math.round(cx) + 2, Math.round(cy) + 2, 0xFFB9C2CC);
        g.text(font, value, Math.round(cx - font.width(value) / 2f), Math.round(cy + r * 0.28f), INK, false);
        small(g, font, unit, cx - font.width(unit) * 0.35f, cy + r * 0.28f + 10, DIM, 0.7f);
    }

    record Zone(int x, int y, int w, int h, Runnable run, String tip) { boolean in(double mx, double my) { return mx >= x && my >= y && mx < x + w && my < y + h; } }

    /** Boutons et infobulles communs aux trois ecrans. */
    static class Board {
        final Font font = Minecraft.getInstance().font;
        final List<Zone> zones = new ArrayList<>();
        long before = System.nanoTime();
        double dt, time;

        void frameTime() {
            long now = System.nanoTime();
            dt = Math.min(0.1, (now - before) / 1e9);
            before = now;
            time += dt;
            zones.clear();
        }

        double ease(double from, double to, double speed) { return from + (to - from) * (1 - Math.exp(-dt * speed)); }

        void button(GuiGraphicsExtractor g, int mx, int my, int x, int y, int w, int h, String label, boolean lit, int col, String tip, Runnable run) {
            boolean over = run != null && mx >= x && my >= y && mx < x + w && my < y + h;
            frame(g, x, y, w, h, lit ? mix(MID, col, 0.45) : over ? 0xFF3A424D : MID);
            if (lit) g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, col);
            g.text(font, label, x + (w - font.width(label) + 1) / 2, y + (h - 7) / 2, run == null && !lit ? 0xFF6B7480 : lit || over ? 0xFFFFFFFF : INK, false);
            zones.add(new Zone(x, y, w, h, run, tip));
        }

        boolean click(MouseButtonEvent e) {
            for (Zone z : new ArrayList<>(zones)) if (z.run != null && z.in(e.x(), e.y())) {
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
                z.run.run();
                return true;
            }
            return false;
        }

        void tips(GuiGraphicsExtractor g, int mx, int my) {
            for (Zone z : zones) if (z.tip != null && z.in(mx, my)) {
                List<Component> lines = new ArrayList<>();
                for (String s : z.tip.split("\n")) lines.add(Component.literal(s));
                g.setComponentTooltipForNextFrame(font, lines, mx, my);
            }
        }

        void shell(GuiGraphicsExtractor g, int left, int top, int w, int h, String title, int lamp) {
            g.fill(left, top, left + w, top + h, 0xFF000000);
            g.fill(left + 1, top + 1, left + w - 1, top + h - 1, 0xFFC6C6C6);
            g.fill(left + 1, top + 1, left + w - 2, top + 2, 0xFFFFFFFF);
            g.fill(left + 1, top + 1, left + 2, top + h - 2, 0xFFFFFFFF);
            g.fill(left + 2, top + h - 2, left + w - 1, top + h - 1, 0xFF555555);
            g.fill(left + w - 2, top + 2, left + w - 1, top + h - 1, 0xFF555555);
            g.fill(left + 4, top + 4, left + w - 4, top + 17, DARK);
            g.text(font, title, left + 8, top + 7, INK, false);
            g.fill(left + w - 14, top + 7, left + w - 7, top + 14, lamp);
        }
    }

    // ================================================================== salle de controle
    private static final Map<Long, List<float[]>> HISTORY = new HashMap<>(); // chaleur et FE, un point par demi-seconde

    static final class Deck extends Board {
        final boolean remote;
        CompoundTag v;
        long pos, sampled;
        double heat, tank, water, fuel, depth, fe;
        boolean first = true, dragging;
        int left, top, sent = -1;
        final double[] bubbles = new double[26 * 3];

        Deck(boolean remote, CompoundTag v, long pos) {
            this.remote = remote;
            this.v = v;
            this.pos = pos;
            java.util.Random r = new java.util.Random(7);
            for (int i = 0; i < bubbles.length; i++) bubbles[i] = r.nextDouble();
        }

        void feed(CompoundTag t, long p) {
            if (p != pos) first = true;
            v = t;
            pos = p;
        }

        double total() { return v.getIntOr("fe", 0) + v.getIntOr("turbineFe", 0); }
        void send(int op, int value) { order(op, pos, value); }

        void depth(int d) {
            d = (int) clamp(d, 0, 15);
            if (d == sent && d == Math.round(f(v, "rcDepth"))) return;
            sent = d;
            v.putFloat("rcDepth", d);
            send(DEPTH, d);
        }

        boolean inCore(double mx, double my) { return mx >= left + 8 && mx < left + 100 && my >= top + 22 && my < top + 148; }
        void pull(double my) { depth((int) Math.round((my - (top + 34)) / 78 * 15)); }

        void draw(GuiGraphicsExtractor g, int left, int top, int mx, int my) {
            this.left = left;
            this.top = top;
            frameTime();
            double sp = first ? 1e6 : 6;
            heat = ease(heat, f(v, "rcHeat"), sp);
            tank = ease(tank, f(v, "rcTank") / TANK, sp);
            water = ease(water, f(v, "rcWater") / WATER, sp);
            fuel = ease(fuel, f(v, "burnTime") / BURN, sp);
            depth = ease(depth, f(v, "rcDepth"), first ? 1e6 : 4);
            fe = ease(fe, total(), sp);
            if (!v.isEmpty()) first = false;
            List<float[]> hist = HISTORY.computeIfAbsent(pos, k -> new ArrayList<>());
            if (!v.isEmpty() && System.currentTimeMillis() - sampled > 500) {
                sampled = System.currentTimeMillis();
                hist.add(new float[]{f(v, "rcHeat"), (float) total()});
                if (hist.size() > 240) hist.remove(0);
            }
            boolean scram = v.getBooleanOr("scram", false), on = v.getBooleanOr("on", false);
            int melt = v.getIntOr("melt", 0);
            boolean blink = (int) (time * 3) % 2 == 0;
            boolean formed = v.getBooleanOr("formed", true);
            String state = melt > 0 ? "CORE LOST" : !formed ? "INCOMPLETE" : scram ? "SCRAM" : on ? "RUNNING" : "STOPPED";
            int lamp = melt > 0 ? blink ? BAD : 0xFF501818 : !formed ? BAD : scram ? WARN : on ? GOOD : DIM;
            shell(g, left, top, W, H, "REACTOR CONTROL", lamp);
            g.text(font, state, left + W - 20 - font.width(state), top + 7, lamp, false);
            if (remote && !v.isEmpty()) {
                String at = v.getIntOr("x", 0) + " " + v.getIntOr("y", 0) + " " + v.getIntOr("z", 0);
                g.text(font, at, left + 112, top + 7, DIM, false);
            }

            panel(g, left + 6, top + 20, 96, 130);
            core(g, left + 8, top + 22, on, melt > 0);
            zones.add(new Zone(left + 8, top + 22, 92, 126, null, "Control rods: " + Math.round(f(v, "rcDepth")) + " / 15 inserted\nClick, drag or scroll to move them.\nRods out = more steam, more heat."));

            // chaleur
            panel(g, left + 105, top + 20, 104, 76);
            dial(g, font, left + 157, top + 64, 34, heat / 100, q -> heat(q * 100), String.format(Locale.ROOT, "%.0f%%", heat), "CORE HEAT");
            double was = hist.size() > 6 ? hist.get(hist.size() - 7)[0] : heat, drift = f(v, "rcHeat") - was;
            g.text(font, drift > 0.8 ? "▲" : drift < -0.8 ? "▼" : "=", left + 111, top + 24, drift > 0.8 ? HOT : drift < -0.8 ? COLD : DIM, false);
            zones.add(new Zone(left + 105, top + 20, 104, 76, null, "At 100% the core is lost.\nWater cools above 50%, a turbine cools too.\nMOX runs hotter."));

            panel(g, left + 105, top + 99, 104, 51);
            gauge(g, left + 109, top + 103, "STEAM", tank, STEAMY, Math.round(f(v, "rcTank")) + "", "Steam in the vessel: " + fe(f(v, "rcTank")) + " / 16 000\nMade: " + Math.round(f(v, "steam")) + " per tick. A steam turbine turns it into power.");
            gauge(g, left + 109, top + 119, "WATER", water, COLD, Math.round(f(v, "rcWater")) + "", "Coolant: " + fe(f(v, "rcWater")) + " / 8 000\nPipes, a water pump or buckets.");
            int sec = (int) (f(v, "burnTime") / 20);
            gauge(g, left + 109, top + 135, f(v, "rcMox") > 0 ? "MOX" : "FUEL", fuel, f(v, "rcMox") > 0 ? 0xFFE08A40 : GOOD, sec / 60 + ":" + String.format("%02d", sec % 60), "Current fuel rod. It does not burn while the rods are fully in.");

            // combustible et eau
            panel(g, left + 212, top + 20, 113, 60);
            if (!remote) {
                slot(g, left + 218, top + 35, "ROD");
                slot(g, left + 218, top + 57, "SPENT");
                slot(g, left + 272, top + 35, "WATER");
                slot(g, left + 272, top + 57, "EMPTY");
                small(g, font, "FUEL AND WATER", left + 218, top + 25, DIM, 0.75f);
            } else {
                small(g, font, "REMOTE LINK", left + 218, top + 25, DIM, 0.75f);
                g.text(font, "Reactor " + v.getIntOr("index", 1) + " / " + Math.max(1, v.getIntOr("count", 1)), left + 218, top + 36, INK, false);
                boolean many = v.getIntOr("count", 1) > 1;
                button(g, mx, my, left + 218, top + 54, 48, 18, "<", false, COLD, many ? "Previous reactor" : null, many ? () -> send(NEXT, -1) : null);
                button(g, mx, my, left + 271, top + 54, 48, 18, ">", false, COLD, many ? "Next reactor" : null, many ? () -> send(NEXT, 1) : null);
            }

            // bilan electrique
            panel(g, left + 212, top + 83, 113, 67);
            small(g, font, "OUTPUT", left + 218, top + 88, DIM, 0.75f);
            String out = fe(fe);
            g.pose().pushMatrix();
            g.pose().translate(left + 218, top + 97);
            g.pose().scale(1.6f, 1.6f);
            g.text(font, out, 0, 0, fe > 1 ? 0xFFFFE27A : DIM, false);
            g.pose().popMatrix();
            g.text(font, "FE/t", left + 222 + Math.round(font.width(out) * 1.6f), top + 102, DIM, false);
            int n = v.getIntOr("turbines", 0);
            small(g, font, "Direct", left + 218, top + 117, DIM, 0.75f);
            small(g, font, fe(v.getIntOr("fe", 0)) + " FE/t", left + 262, top + 117, INK, 0.75f);
            small(g, font, n == 0 ? "No turbine" : n + (n > 1 ? " turbines" : " turbine"), left + 218, top + 127, n == 0 ? WARN : DIM, 0.75f);
            if (n > 0) small(g, font, fe(v.getIntOr("turbineFe", 0)) + " FE/t", left + 262, top + 127, INK, 0.75f);
            small(g, font, n == 0 ? "Steam is wasted" : Math.round(f(v, "turbineRpm")) + " rpm", left + 218, top + 137, DIM, 0.75f);
            zones.add(new Zone(left + 212, top + 83, 113, 67, null, n == 0 ? "Link a steam turbine with steam ducts:\nabout eight times more power." : "Direct output + turbines fed by this reactor."));

            // en bas a gauche : barres et event
            panel(g, left + 6, top + 153, 74, 81);
            small(g, font, "CONTROL RODS", left + 11, top + 158, DIM, 0.7f);
            int d = Math.round(f(v, "rcDepth"));
            boolean dead = scram || melt > 0;
            button(g, mx, my, left + 10, top + 166, 18, 16, "-", false, COLD, "Raise the rods: more power", dead ? null : () -> depth(d - 1));
            button(g, mx, my, left + 58, top + 166, 18, 16, "+", false, COLD, "Lower the rods: less power", dead ? null : () -> depth(d + 1));
            String dd = d + "/15";
            g.text(font, dd, left + 43 - font.width(dd) / 2, top + 170, INK, false);
            small(g, font, "STEAM VENT", left + 11, top + 188, DIM, 0.7f);
            int vent = Math.round(f(v, "rcVent"));
            String[] names = {"AUTO", "OPEN", "SHUT"}, tips = {"Vents by itself when the vessel is almost full", "Throws steam away all the time", "Never vents. A full vessel stops cooling!"};
            for (int i = 0; i < 3; i++) {
                int op = i;
                button(g, mx, my, left + 10, top + 195 + i * 12, 66, 11, names[i], vent == i, i == 2 ? BAD : GOOD, tips[i], () -> { v.putFloat("rcVent", op); send(VENT, op); });
            }

            // en bas a droite : securites
            panel(g, left + 251, top + 153, 74, 81);
            scramButton(g, mx, my, left + 255, top + 157, scram, melt > 0, blink);
            boolean alarm = v.getBooleanOr("alarm", false), auto = v.getBooleanOr("auto", false) && alarm;
            button(g, mx, my, left + 255, top + 199, 66, 14, auto ? "AUTO ON" : "AUTO OFF", auto, GOOD,
                    alarm ? "Auto-SCRAM: stops the reactor at " + AUTO_SCRAM_AT + "% heat." : "Auto-SCRAM needs a reactor alarm\nwithin " + ALARM_RANGE + " blocks of the reactor.", alarm ? () -> send(AUTO, 0) : null);
            boolean can = !remote && scram && f(v, "rcHeat") < 20 && melt == 0;
            button(g, mx, my, left + 255, top + 216, 66, 14, "DISMANTLE", false, WARN, remote ? "Only at the reactor itself." : "Takes the reactor down.\nNeeds SCRAM and less than 20% heat.", can ? () -> send(DISMANTLE, 0) : null);

            if (remote) graph(g, left + 83, top + 153, 165, 81, hist);
            else inventory(g, left, top);
            if (!formed && melt == 0) { // la structure 5 x 5 x 5 n'est pas complete : ce qui manque, a la place du cadran
                panel(g, left + 105, top + 20, 104, 76);
                small(g, font, "STILL MISSING", left + 111, top + 25, WARN, 0.75f);
                int row = 0;
                for (String part : v.getStringOr("need", "").split(";")) {
                    int k = part.indexOf('=');
                    if (k < 0) continue;
                    String name = part.substring(0, k);
                    small(g, font, part.substring(k + 1) + " x " + (name.equals("empty") ? "block to remove inside" : new net.minecraft.world.item.ItemStack(item(name)).getHoverName().getString()), left + 111, top + 34 + row++ * 9, INK, 0.7f);
                }
                zones.removeIf(z -> z.x() == left + 105 && z.y() == top + 20);
                zones.add(new Zone(left + 105, top + 20, 104, 60, null, "5 wide, 5 high, 5 deep.\nThe controller is on the floor, in the middle of the front face.\nTurbine glass can replace any casing."));
                button(g, mx, my, left + 111, top + 80, 92, 12, "SHOW ME", false, WARN, remote ? "Only at the reactor itself." : "Outlines the missing block in the world", remote ? null : () -> { send(SHOW, 0); Minecraft.getInstance().player.closeContainer(); });
            }
            if (melt > 0) {
                g.fill(left + 105, top + 20, left + 209, top + 96, alpha(0x400808, blink ? 0.86 : 0.7));
                g.centeredText(font, "MELTDOWN", left + 157, top + 34, blink ? 0xFFFFFFFF : BAD);
                g.pose().pushMatrix();
                g.pose().translate(left + 157, top + 50);
                g.pose().scale(2, 2);
                g.centeredText(font, String.format(Locale.ROOT, "%.0f", Math.ceil(melt / 20.0)), 0, 0, 0xFFFFE070);
                g.pose().popMatrix();
                g.centeredText(font, "RUN!", left + 157, top + 76, WARN);
            }
        }

        /** Coupe du coeur : cuve, eau, crayons, barres de controle, bulles et vapeur. */
        void core(GuiGraphicsExtractor g, int x, int y, boolean on, boolean lost) {
            double p = on ? (15 - depth) / 15 : 0, shake = lost ? 2 : heat > 88 ? 1 : 0;
            int ox = (int) Math.round(Math.sin(time * 61) * shake * 0.6), oy = (int) Math.round(Math.cos(time * 47) * shake * 0.6);
            g.enableScissor(x, y, x + 92, y + 126);
            g.fill(x, y, x + 92, y + 126, DEEP);
            int vx = x + 10 + ox, vy = y + 8 + oy, vw = 72, vh = 112;
            // cuve en acier, coins arrondis
            for (int i = 0; i < 4; i++) {
                int c = mix(0xFF59636F, 0xFF2C333B, i / 4.0);
                g.fill(vx + i + (i == 0 ? 3 : 0), vy + i, vx + vw - i - (i == 0 ? 3 : 0), vy + vh - i, c);
            }
            int ix = vx + 4, iy = vy + 4, iw = vw - 8, ih = vh - 8, bottom = iy + ih;
            g.fill(ix, iy, ix + iw, bottom, 0xFF0A0D12);
            // vapeur en haut
            for (int i = 0; i < 12; i++) g.fill(ix, iy + i * 3, ix + iw, iy + i * 3 + 3, alpha(0xD8E4F0, tank * 0.55 * (1 - i / 13.0) * (0.85 + 0.15 * Math.sin(time * 2 + i))));
            int wh = (int) Math.round((ih - 24) * water), wy = bottom - wh;
            double glow = p * (0.75 + 0.25 * Math.sin(time * 2.3));
            if (wh > 0) {
                g.fillGradient(ix, wy, ix + iw, bottom, mix(0xFF16405E, 0xFF2A8CD8, glow * 0.7), mix(0xFF0C2438, 0xFF1766C8, glow));
                for (int i = 0; i < iw; i += 2) { int s = (int) Math.round(Math.sin(time * 2.4 + i * 0.35)); g.fill(ix + i, wy + s, ix + i + 2, wy + s + 1, 0x90BFE6FF); }
            }
            int rodTop = iy + 40, rodBottom = bottom - 6;
            for (int i = 0; i < 5; i++) { // crayons de combustible
                int rx = ix + 5 + i * 12;
                double h = clamp(heat / 100 + 0.04 * Math.sin(time * 3 + i), 0, 1);
                int c = fuel <= 0 && !on ? 0xFF3B4249 : h < 0.5 ? mix(0xFF4C7A4A, 0xFFE09028, h * 2) : mix(0xFFE09028, 0xFFFFF0C0, (h - 0.5) * 2);
                if (p > 0.02) {
                    int halo = heat > 60 ? 0xFF8030 : 0x58B8FF;
                    for (int k = 4; k >= 1; k--) g.fill(rx - k, rodTop - k, rx + 6 + k, rodBottom + k, alpha(halo, 0.10 * p + 0.03));
                }
                g.fill(rx, rodTop, rx + 6, rodBottom, mix(c, 0xFF000000, 0.35));
                g.fill(rx + 1, rodTop, rx + 4, rodBottom, c);
                for (int k = rodTop + 6; k < rodBottom; k += 9) g.fill(rx, k, rx + 6, k + 1, 0x80000000);
            }
            int len = rodBottom - rodTop, down = rodTop - 6 + (int) Math.round(len * depth / 15);
            for (int i = 0; i < 4; i++) { // barres de controle entre les crayons
                int rx = ix + 12 + i * 12;
                g.fill(rx, iy, rx + 4, down, 0xFF7D8894);
                g.fill(rx + 1, iy, rx + 2, down, 0xFFB7C1CB);
                g.fill(rx - 1, down - 3, rx + 5, down, 0xFFD0A030);
            }
            int busy = (int) (bubbles.length / 3 * clamp(p * 0.8 + (heat - 50) / 90, 0, 1));
            if (wh > 4) for (int i = 0; i < busy; i++) {
                double q = (bubbles[i * 3] + time * (0.25 + 0.5 * bubbles[i * 3 + 1])) % 1;
                int bx = ix + 2 + (int) (bubbles[i * 3 + 2] * (iw - 5) + Math.sin(time * 4 + i) * 1.5), by = bottom - 3 - (int) (q * (wh - 4)), s = i % 3 == 0 ? 2 : 1;
                g.fill(bx, by, bx + s, by + s, 0xB0D8F2FF);
            }
            if (heat > 70) g.fill(x, y, x + 92, y + 126, alpha(0xFF3010, (heat - 70) / 30 * 0.20 * (0.6 + 0.4 * Math.sin(time * 7))));
            g.disableScissor();
        }

        void gauge(GuiGraphicsExtractor g, int x, int y, String name, double k, int col, String value, String tip) {
            small(g, font, name, x, y + 1, DIM, 0.75f);
            small(g, font, value, x + 96 - font.width(value) * 0.75f, y + 1, INK, 0.75f);
            g.fill(x, y + 8, x + 96, y + 13, 0xFF0B0D10);
            int w = (int) Math.round(94 * clamp(k, 0, 1));
            g.fill(x + 1, y + 9, x + 1 + w, y + 12, col);
            if (w > 0) g.fill(x + 1, y + 9, x + 1 + w, y + 10, mix(col, 0xFFFFFFFF, 0.4));
            for (int i = 1; i < 4; i++) g.fill(x + 24 * i, y + 9, x + 24 * i + 1, y + 12, 0x70000000);
            zones.add(new Zone(x, y, 96, 14, null, tip));
        }

        void slot(GuiGraphicsExtractor g, int x, int y, String name) {
            g.fill(x, y, x + 18, y + 18, 0xFFE6E6E6);
            g.fill(x, y, x + 17, y + 17, 0xFF3A3F46);
            g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
            small(g, font, name, x + 21, y + 7, DIM, 0.75f);
        }

        void inventory(GuiGraphicsExtractor g, int left, int top) {
            for (int r = 0; r < 4; r++) for (int c = 0; c < 9; c++) {
                int x = left + 85 + c * 18, y = top + (r == 3 ? 217 : 159 + r * 18);
                g.fill(x, y, x + 18, y + 18, 0xFFFFFFFF);
                g.fill(x, y, x + 17, y + 17, 0xFF373737);
                g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
            }
        }

        /** Gros bouton rouge sous capot raye. */
        void scramButton(GuiGraphicsExtractor g, int mx, int my, int x, int y, boolean scram, boolean lost, boolean blink) {
            boolean over = mx >= x && my >= y && mx < x + 66 && my < y + 38;
            g.enableScissor(x, y, x + 66, y + 38);
            g.fill(x, y, x + 66, y + 38, 0xFF17191D);
            for (int i = -40; i < 70; i += 12) for (int k = 0; k < 38; k++) g.fill(x + i + k, y + k, x + i + k + 6, y + k + 1, 0xFFD9A520);
            g.disableScissor();
            int c = lost ? 0xFF4A4A4A : scram ? blink ? 0xFFFF4030 : 0xFFA01C14 : over ? 0xFFF04438 : 0xFFCC2A20;
            g.fill(x + 5, y + 5, x + 61, y + 33, 0xFF0C0D0F);
            g.fill(x + 7, y + 7, x + 59, y + 31, mix(c, 0xFF000000, 0.45));
            g.fill(x + 7, y + (scram ? 9 : 7), x + 59, y + (scram ? 31 : 28), c);
            g.fill(x + 8, y + (scram ? 10 : 8), x + 58, y + (scram ? 11 : 9), mix(c, 0xFFFFFFFF, 0.4));
            String s = scram ? "RESET" : "SCRAM";
            g.text(font, s, x + 33 - font.width(s) / 2, y + (scram ? 17 : 14), 0xFFFFFFFF, true);
            zones.add(new Zone(x, y, 66, 38, lost ? null : () -> send(SCRAM, 0), scram ? "Allows the reactor to start again.\nThe rods stay in: raise them yourself." : "Emergency stop: every rod drops in.\nA redstone signal does the same."));
        }

        void graph(GuiGraphicsExtractor g, int x, int y, int w, int h, List<float[]> hist) {
            panel(g, x, y, w, h);
            small(g, font, "HEAT", x + 6, y + 5, HOT, 0.75f);
            small(g, font, "POWER", x + 30, y + 5, 0xFFFFE27A, 0.75f);
            small(g, font, "last 2 min", x + w - 44, y + 5, DIM, 0.75f);
            int gx = x + 5, gy = y + 13, gw = w - 10, gh = h - 19;
            g.fill(gx, gy, gx + gw, gy + gh, DEEP);
            for (int i = 1; i < 4; i++) g.fill(gx, gy + gh * i / 4, gx + gw, gy + gh * i / 4 + 1, 0x30FFFFFF);
            int danger = gy + (int) (gh * (1 - AUTO_SCRAM_AT / 100.0));
            for (int i = 0; i < gw; i += 6) g.fill(gx + i, danger, gx + i + 3, danger + 1, 0x90FF4B4B);
            float max = 100;
            for (float[] p : hist) max = Math.max(max, p[1]);
            int n = hist.size();
            for (int px = 0; px < gw; px++) {
                int i = n - 1 - (gw - 1 - px) * 240 / gw;
                if (i < 0) continue;
                float[] p = hist.get(i), q = hist.get(Math.min(n - 1, i + 1));
                line(g, gx + px, gy, gh, p[1] / max, q[1] / max, 0xC0FFE27A);
                line(g, gx + px, gy, gh, p[0] / 100, q[0] / 100, 0xFFFF6A48);
            }
        }

        private static void line(GuiGraphicsExtractor g, int x, int y, int h, double a, double b, int col) {
            int ya = y + h - 1 - (int) (clamp(a, 0, 1) * (h - 2)), yb = y + h - 1 - (int) (clamp(b, 0, 1) * (h - 2));
            g.fill(x, Math.min(ya, yb), x + 1, Math.max(ya, yb) + 1, col);
        }

        boolean press(MouseButtonEvent e) {
            if (click(e)) return true;
            if (!inCore(e.x(), e.y()) || v.getBooleanOr("scram", false)) return false;
            dragging = true;
            pull(e.y());
            return true;
        }

        boolean scroll(double mx, double my, double by) {
            if (!inCore(mx, my) || v.getBooleanOr("scram", false)) return false;
            depth(Math.round(f(v, "rcDepth")) + (by > 0 ? -1 : 1));
            return true;
        }
    }

    /** Au reacteur : avec les quatre cases et l'inventaire. */
    static final class ControlRoom extends AbstractContainerScreen<ReactorcontrolguiMenu> {
        final Deck deck;

        ControlRoom(ReactorcontrolguiMenu m, Inventory inv, Component title) {
            super(m, inv, title, W, H);
            long at = new BlockPos(m.x, m.y, m.z).asLong();
            deck = new Deck(false, lastPos == at ? last : new CompoundTag(), at);
        }

        @Override public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractBackground(g, mx, my, a);
            deck.draw(g, leftPos, topPos, mx, my);
        }

        @Override protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {}

        @Override protected void extractTooltip(GuiGraphicsExtractor g, int mx, int my) {
            super.extractTooltip(g, mx, my);
            if (hoveredSlot == null && menu.getCarried().isEmpty()) deck.tips(g, mx, my);
        }

        @Override public boolean mouseClicked(MouseButtonEvent e, boolean dbl) { return deck.press(e) || super.mouseClicked(e, dbl); }
        @Override public boolean mouseReleased(MouseButtonEvent e) { deck.dragging = false; return super.mouseReleased(e); }

        @Override public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
            if (!deck.dragging) return super.mouseDragged(e, dx, dy);
            deck.pull(e.y());
            return true;
        }

        @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) { return deck.scroll(mx, my, sy) || super.mouseScrolled(mx, my, sx, sy); }
    }

    /** Depuis un ecran de controle, a distance. */
    static final class Remote extends Screen {
        final Deck deck;

        Remote(CompoundTag v, long pos) {
            super(Component.literal("Reactor monitor"));
            deck = new Deck(true, v, pos);
        }

        @Override public boolean isPauseScreen() { return false; }

        @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractRenderState(g, mx, my, a);
            deck.draw(g, (width - W) / 2, (height - H) / 2, mx, my);
            deck.tips(g, mx, my);
        }

        @Override public void onClose() {
            order(CLOSE, 0, 0);
            super.onClose();
        }

        @Override public boolean mouseClicked(MouseButtonEvent e, boolean dbl) { return deck.press(e) || super.mouseClicked(e, dbl); }
        @Override public boolean mouseReleased(MouseButtonEvent e) { deck.dragging = false; return super.mouseReleased(e); }

        @Override public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
            if (!deck.dragging) return super.mouseDragged(e, dx, dy);
            deck.pull(e.y());
            return true;
        }

        @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) { return deck.scroll(mx, my, sy) || super.mouseScrolled(mx, my, sx, sy); }

        @Override public boolean keyPressed(KeyEvent e) {
            if (minecraft.options.keyInventory.matches(e)) { onClose(); return true; }
            return super.keyPressed(e);
        }
    }

    // ================================================================== turbine
    static final class TurbineScreen extends Screen {
        static final int TW = 256, TH = 158;
        final Board b = new Board();
        final long pos;
        CompoundTag v;
        double rpm, spin, fe, flow;

        TurbineScreen(CompoundTag v, long pos) {
            super(Component.literal("Steam turbine"));
            this.v = v;
            this.pos = pos;
        }

        @Override public boolean isPauseScreen() { return false; }

        @Override public void onClose() {
            order(CLOSE, 0, 0);
            super.onClose();
        }

        @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractRenderState(g, mx, my, a);
            b.frameTime();
            Font font = b.font;
            int left = (width - TW) / 2, top = (height - TH) / 2;
            boolean formed = v.getBooleanOr("formed", false), wet = v.getBooleanOr("wet", true), full = v.getBooleanOr("full", false);
            int reactors = v.getIntOr("reactors", 0);
            rpm = b.ease(rpm, f(v, "rpm"), 5);
            fe = b.ease(fe, v.getIntOr("fe", 0), 5);
            flow = b.ease(flow, f(v, "flow"), 5);
            spin += b.dt * rpm / RPM * 14;
            String state = !formed ? "INCOMPLETE" : reactors == 0 ? "NO REACTOR" : full ? "GRID FULL" : f(v, "flow") < 0.5 ? "NO STEAM" : !wet ? "NO WATER" : "RUNNING";
            int lamp = state.equals("RUNNING") ? GOOD : !formed || !wet ? BAD : WARN;
            b.shell(g, left, top, TW, TH, "STEAM TURBINE", lamp);
            g.text(font, state, left + TW - 20 - font.width(state), top + 7, lamp, false);
            if (!formed) build(g, font, left, top, mx, my);
            else {
                panel(g, left + 6, top + 20, 104, 84);
                dial(g, font, left + 58, top + 68, 38, rpm / RPM, q -> q < 0.85 ? mix(COLD, GOOD, q / 0.85) : WARN, Math.round(rpm) + "", "RPM");
                panel(g, left + 113, top + 20, 137, 84);
                rotor(g, left + 116, top + 23, 131, 40);
                small(g, font, "OUTPUT", left + 119, top + 68, DIM, 0.75f);
                String out = fe(fe);
                g.pose().pushMatrix();
                g.pose().translate(left + 119, top + 77);
                g.pose().scale(1.6f, 1.6f);
                g.text(font, out, 0, 0, fe > 1 ? 0xFFFFE27A : DIM, false);
                g.pose().popMatrix();
                g.text(font, "FE/t", left + 124 + Math.round(font.width(out) * 1.6f), top + 82, DIM, false);
                small(g, font, String.format(Locale.ROOT, "Efficiency %.0f%%", f(v, "eff") * 100), left + 119, top + 95, wet ? DIM : BAD, 0.75f);
                panel(g, left + 6, top + 107, 244, 45);
                double cap = Math.max(1, v.getLongOr("cap", 1));
                bar(g, font, left + 11, top + 111, "STEAM FLOW", flow / MAX_FLOW, STEAMY, String.format(Locale.ROOT, "%.0f / %.0f", flow, MAX_FLOW), "Steam taken from " + reactors + " reactor" + (reactors > 1 ? "s" : "") + ".\nOne uranium reactor makes 160 per tick, MOX 240.");
                bar(g, font, left + 11, top + 124, "CONDENSER WATER", f(v, "water"), COLD, Math.round(f(v, "water") * 100) + "%", "Without water, efficiency drops to 35%.\nLink coolant pipes to a condenser.");
                bar(g, font, left + 11, top + 137, "POWER BUFFER", v.getLongOr("stored", 0) / cap, 0xFFFFE27A, fe(v.getLongOr("stored", 0)), "Link a power port with high voltage wire.\nWhen it is full, the turbine lets the steam go.");
            }
            b.tips(g, mx, my);
        }

        void bar(GuiGraphicsExtractor g, Font font, int x, int y, String name, double k, int col, String value, String tip) {
            small(g, font, name, x, y + 2, DIM, 0.75f);
            g.fill(x + 78, y + 1, x + 186, y + 9, 0xFF0B0D10);
            int w = (int) Math.round(106 * clamp(k, 0, 1));
            g.fill(x + 79, y + 2, x + 79 + w, y + 8, col);
            if (w > 0) g.fill(x + 79, y + 2, x + 79 + w, y + 3, mix(col, 0xFFFFFFFF, 0.4));
            small(g, font, value, x + 191, y + 2, INK, 0.75f);
            b.zones.add(new Zone(x, y, 236, 11, null, tip));
        }

        /** Rotor vu de cote : les aubes defilent a la vitesse simulee. */
        void rotor(GuiGraphicsExtractor g, int x, int y, int w, int h) {
            g.enableScissor(x, y, x + w, y + h);
            g.fill(x, y, x + w, y + h, DEEP);
            int cy = y + h / 2;
            double k = clamp(flow / MAX_FLOW * 2, 0, 1);
            for (int i = 0; i < 24; i++) {
                double q = (i / 24.0 + b.time * 0.5) % 1;
                int px = x + (int) (q * w);
                g.fill(px, y + 2 + i * 7 % (h - 4), px + 10, y + 3 + i * 7 % (h - 4), alpha(0xD8E4F0, 0.55 * k * (1 - q)));
            }
            g.fill(x, cy - 2, x + w, cy + 2, 0xFF7D8894);
            g.fill(x, cy - 2, x + w, cy - 1, 0xFFC3CCD5);
            for (int s = 0; s < 9; s++) {
                int bx = x + 10 + s * 13, r = 8 + s * 10 / 9;
                for (int i = 0; i < 9; i++) {
                    double an = spin + i * Math.PI * 2 / 9 + s * 0.2, z = Math.cos(an);
                    if (z < 0) continue;
                    int yy = cy + (int) Math.round(Math.sin(an) * r);
                    g.fill(bx, Math.min(cy, yy), bx + 5, Math.max(cy, yy) + 1, mix(0xFF46505C, 0xFFB9C4CF, z));
                }
            }
            g.disableScissor();
        }

        /** Tant qu'elle n'est pas complete : ce qui manque, et le plan par tranches. */
        void build(GuiGraphicsExtractor g, Font font, int left, int top, int mx, int my) {
            panel(g, left + 6, top + 20, 244, 132);
            g.text(font, v.getStringOr("problem", "") + (v.contains("at") ? " at " + v.getStringOr("at", "") : ""), left + 12, top + 26, WARN, false);
            String[] title = {"1 FRONT", "2 - 4 MIDDLE", "5 BACK"};
            for (int s = 0; s < 3; s++) {
                int x = left + 20 + s * 78, y = top + 53;
                small(g, font, title[s], x, y - 9, DIM, 0.75f);
                for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) {
                    boolean mid = r == 1 && c == 1;
                    int col = !mid ? 0xFF5A6470 : s == 0 ? 0xFFF0B93A : s == 1 ? 0xFFB9C4CF : 0xFFFF8A4A;
                    g.fill(x + c * 16, y + r * 16, x + c * 16 + 15, y + r * 16 + 15, col);
                    if (mid) g.centeredText(font, s == 0 ? "C" : s == 1 ? "R" : "S", x + 24, y + 20, 0xFF14171C);
                }
            }
            small(g, font, "C controller   R rotor (x3)   S steam inlet", left + 12, top + 107, INK, 0.75f);
            small(g, font, "Grey: casing or glass. Swap at least one for a condenser, one for a power port.", left + 12, top + 116, INK, 0.7f);
            small(g, font, "Shell " + v.getIntOr("casings", 0) + "/40   Rotors " + v.getIntOr("rotors", 0) + "/3   Condensers " + v.getIntOr("condensers", 0) + "   Ports " + v.getIntOr("ports", 0), left + 12, top + 127, DIM, 0.75f);
            b.button(g, mx, my, left + 170, top + 135, 74, 13, "SHOW ME", false, WARN, "Outlines the missing block in the world", v.contains("at") ? () -> { order(SHOW, pos, 0); onClose(); } : null);
        }

        @Override public boolean mouseClicked(MouseButtonEvent e, boolean dbl) { return b.click(e) || super.mouseClicked(e, dbl); }

        @Override public boolean keyPressed(KeyEvent e) {
            if (minecraft.options.keyInventory.matches(e)) { onClose(); return true; }
            return super.keyPressed(e);
        }
    }

    // ================================================================== rotor anime dans le monde
    static final class RotorState extends BlockEntityRenderState {
        double angle;
        boolean formed;
        Direction front = Direction.NORTH;
        int light;
    }

    static final class Rotor implements BlockEntityRenderer<BlockEntity, RotorState> {
        static final Identifier TEX = id("textures/block/turbine_blade.png");
        static final Map<BlockEntity, double[]> SPIN = new WeakHashMap<>(); // angle, vitesse, dernier instant

        Rotor(BlockEntityRendererProvider.Context c) {}

        @Override public RotorState createRenderState() { return new RotorState(); }

        @Override public void extractRenderState(BlockEntity be, RotorState s, float part, Vec3 cam, ModelFeatureRenderer.@Nullable CrumblingOverlay crack) {
            BlockEntityRenderState.extractBase(be, s, crack);
            s.formed = UraniumReactor.is(be.getBlockState(), "formed");
            s.front = facing(be.getBlockState());
            if (be.getLevel() == null) return;
            BlockPos mid = part(be.getBlockPos(), s.front, 2, 0, 0);
            s.light = LightCoordsUtil.withBlock(LevelRenderer.getLightCoords(be.getLevel(), mid.above()), Math.max(9, LightCoordsUtil.block(LevelRenderer.getLightCoords(be.getLevel(), mid))));
            double[] q = SPIN.computeIfAbsent(be, k -> new double[]{0, 0, Double.NaN});
            double now = be.getLevel().getGameTime() + part, dt = Double.isNaN(q[2]) ? 0 : clamp((now - q[2]) / 20, 0, 0.25);
            q[2] = now;
            q[1] += (be.getPersistentData().getDoubleOr("rpm", 0) / RPM * 900 - q[1]) * (1 - Math.exp(-dt / 0.8)); // 2,5 tours par seconde a plein regime : lisible a l'oeil
            q[0] = (q[0] + q[1] * dt) % 360;
            s.angle = q[0];
        }

        @Override public void submit(RotorState s, PoseStack ps, SubmitNodeCollector c, CameraRenderState cam) {
            if (!s.formed) return;
            Direction back = s.front.getOpposite();
            ps.pushPose();
            ps.translate(0.5, 0.5, 0.5);
            ps.mulPose(Axis.YP.rotationDegrees(-back.toYRot())); // +Z = vers l'arriere
            ps.mulPose(Axis.ZP.rotationDegrees((float) s.angle));
            c.submitCustomGeometry(ps, RenderTypes.entityCutout(TEX), (pose, vc) -> blades(pose, vc, s.light));
            ps.popPose();
        }

        /** Le rotor lance, pour le plan de montage : la turbine regarde le nord. */
        static void preview(float t, PoseStack ps, SubmitNodeCollector c) {
            RotorState s = new RotorState();
            s.formed = true;
            s.angle = t * 9 % 360;
            s.light = 0xF000F0;
            ps.pushPose();
            ps.translate(0.5, 0.5, 0.5);
            ps.mulPose(Axis.ZP.rotationDegrees((float) s.angle));
            c.submitCustomGeometry(ps, RenderTypes.entityCutout(TEX), (pose, vc) -> blades(pose, vc, s.light));
            ps.popPose();
        }

        /** Six etages d'aubes entre z = 0,5 et z = 3,5, de plus en plus grandes : la vapeur se detend. */
        static void blades(PoseStack.Pose p, VertexConsumer v, int light) {
            for (int st = 0; st < 6; st++) {
                float z = 0.78f + st * 0.49f, r = 1.36f - 0.055f * st;
                int n = 12;
                for (int i = 0; i < n; i++) {
                    double a = Math.PI * 2 * i / n + st * 0.26;
                    float cx = (float) Math.cos(a), cy = (float) Math.sin(a), w = 0.105f, tw = 0.13f;
                    float px = -cy * w, py = cx * w;
                    // une aube vrillee : deux faces
                    float x0 = cx * 0.2f, y0 = cy * 0.2f, x1 = cx * r, y1 = cy * r;
                    quad(p, v, light, x0 - px * 0.7f, y0 - py * 0.7f, z - tw, x0 + px * 0.7f, y0 + py * 0.7f, z + tw, x1 + px * 1.5f, y1 + py * 1.5f, z + tw * 0.45f, x1 - px * 1.5f, y1 - py * 1.5f, z - tw * 0.45f);
                }
                // moyeu de l'etage
                for (int i = 0; i < 8; i++) {
                    double a0 = Math.PI / 4 * i, a1 = Math.PI / 4 * (i + 1);
                    float h = 0.27f, ax = (float) Math.cos(a0) * h, ay = (float) Math.sin(a0) * h, bx = (float) Math.cos(a1) * h, by = (float) Math.sin(a1) * h;
                    quad(p, v, light, ax, ay, z - 0.15f, bx, by, z - 0.15f, bx, by, z + 0.15f, ax, ay, z + 0.15f);
                    quad(p, v, light, 0, 0, z - 0.15f, ax, ay, z - 0.15f, bx, by, z - 0.15f, 0, 0, z - 0.15f);
                    quad(p, v, light, 0, 0, z + 0.15f, ax, ay, z + 0.15f, bx, by, z + 0.15f, 0, 0, z + 0.15f);
                }
            }
        }

        static void quad(PoseStack.Pose p, VertexConsumer v, int light, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz) {
            float ux = bx - ax, uy = by - ay, uz = bz - az, wx = cx - ax, wy = cy - ay, wz = cz - az;
            float nx = uy * wz - uz * wy, ny = uz * wx - ux * wz, nz = ux * wy - uy * wx, l = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (l < 1e-6f) return;
            nx /= l; ny /= l; nz /= l;
            vert(p, v, light, ax, ay, az, 0, 1, nx, ny, nz);
            vert(p, v, light, bx, by, bz, 1, 1, nx, ny, nz);
            vert(p, v, light, cx, cy, cz, 1, 0, nx, ny, nz);
            vert(p, v, light, dx, dy, dz, 0, 0, nx, ny, nz);
        }

        static void vert(PoseStack.Pose p, VertexConsumer v, int light, float x, float y, float z, float u, float w, float nx, float ny, float nz) {
            v.addVertex(p, x, y, z).setColor(-1).setUv(u, w).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, nx, ny, nz);
        }

        @Override public AABB getRenderBoundingBox(BlockEntity be) { return new AABB(be.getBlockPos()).inflate(5); }
        @Override public boolean shouldRenderOffScreen() { return true; }
        @Override public int getViewDistance() { return 96; }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    @SuppressWarnings("unchecked")
    public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
        BlockEntityType<?> t = BuiltInRegistries.BLOCK_ENTITY_TYPE.getValue(id("turbine_controller"));
        if (t != null) e.registerBlockEntityRenderer((BlockEntityType<BlockEntity>) t, Rotor::new);
    }
}
