package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/** Dessin des fils de UraniumWires, du fil qu'on est en train de tendre, et l'ecran du multimetre (2026-12-29). Code personnalise verrouille. */
@EventBusSubscriber(modid = "uranium", value = Dist.CLIENT)
public final class UraniumWiresClient {
    private static final Identifier TEX = UraniumReactor.id("textures/block/wires.png");
    /** Au-dela, un fil n'est plus dessine ; a mi-chemin, il l'est plus simplement. */
    private static final double FAR = 160;

    private UraniumWiresClient() {}

    /** Un fil pret a dessiner : ses points, et leur lumiere relue de temps en temps. */
    private static final class Rope {
        final UraniumWires.View v;
        final Vec3[] at;
        final int[] light;
        float heat;
        long lit = -1000;
        Rope(UraniumWires.View v) {
            this.v = v;
            heat = v.heat();
            int n = Mth.clamp((int) (v.a().distanceTo(v.b()) * 1.3) + 2, 4, 48);
            at = new Vec3[n + 1];
            for (int i = 0; i <= n; i++) at[i] = UraniumWires.curve(v.a(), v.b(), v.sag(), (double) i / n);
            light = new int[n + 1];
        }
    }
    private static final Map<Integer, Rope> ROPES = new HashMap<>();
    private static UraniumWires.Wire held;
    private static Vec3 start = Vec3.ZERO;

    static void accept(UraniumWires.Sync p) { if (p.all()) ROPES.clear(); for (UraniumWires.View v : p.wires()) ROPES.put(v.id(), new Rope(v)); }
    static void accept(UraniumWires.Gone p) { for (int i : p.ids()) ROPES.remove(i); }
    static void accept(UraniumWires.Live p) { for (int i = 0; i < p.ids().length; i++) { Rope r = ROPES.get(p.ids()[i]); if (r != null) r.heat = p.heat()[i]; } }
    static void accept(UraniumWires.Start p) { held = p.wire() < 0 ? null : UraniumWires.Wire.values()[p.wire()]; start = p.at(); }
    static void accept(UraniumWires.Report p) { Minecraft.getInstance().setScreen(new Meter(p)); }

    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut e) { ROPES.clear(); held = null; }

    // ================================================================== les fils
    @SubscribeEvent
    public static void geometry(SubmitCustomGeometryEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || ROPES.isEmpty() && held == null) return;
        Vec3 cam = e.getLevelRenderState().cameraRenderState.pos;
        long now = mc.level.getGameTime();
        List<Rope> near = new ArrayList<>();
        for (Rope r : ROPES.values()) {
            double d = Math.min(cam.distanceTo(r.at[r.at.length / 2]), Math.min(cam.distanceTo(r.at[0]), cam.distanceTo(r.at[r.at.length - 1])));
            if (d > FAR) continue;
            if (now - r.lit > 20 || now < r.lit) { r.lit = now + (r.v.id() & 7); for (int i = 0; i < r.at.length; i++) r.light[i] = LevelRenderer.getLightCoords(mc.level, BlockPos.containing(r.at[i].x, r.at[i].y + 0.3, r.at[i].z)); }
            near.add(r);
        }
        Rope preview = preview(mc);
        if (near.isEmpty() && preview == null) return;
        e.getSubmitNodeCollector().submitCustomGeometry(e.getPoseStack(), RenderTypes.entityCutout(TEX), (pose, vc) -> {
            for (Rope r : near) {
                UraniumWires.Wire w = UraniumWires.Wire.values()[r.v.type()];
                boolean close = cam.distanceTo(r.at[r.at.length / 2]) < FAR / 2;
                rope(pose, vc, cam, r, w, close ? 1 : 2, tint(r.heat), r.heat > 45);
                if (r.v.knobA()) knob(pose, vc, cam, r.at[0], r.light[0]);
                if (r.v.knobB()) knob(pose, vc, cam, r.at[r.at.length - 1], r.light[r.light.length - 1]);
            }
            if (preview != null) rope(pose, vc, cam, preview, held == null ? UraniumWires.Wire.COPPER : held, 1, good ? 0xFF9CFF8A : 0xFFFF7060, true);
        });
    }

    /** Du metal au rouge, puis au jaune. */
    private static int tint(float heat) {
        if (heat <= 20) return -1;
        float k = Mth.clamp((heat - 20) / 45, 0, 1), y = Mth.clamp((heat - 70) / 30, 0, 1);
        return 0xFF000000 | 255 << 16 | (int) Mth.lerp(k, 255, 90 + 110 * y) << 8 | (int) Mth.lerp(k, 255, 40 + 60 * y);
    }

    private static void rope(PoseStack.Pose p, VertexConsumer v, Vec3 cam, Rope r, UraniumWires.Wire w, int step, int color, boolean glow) {
        float t = w.thick, row = w.ordinal() / 8f, wide = 0.125f;
        double run = 0;
        for (int i = 0; i + 1 < r.at.length; i += step) {
            int j = Math.min(r.at.length - 1, i + step);
            Vec3 a = r.at[i], b = r.at[j], d = b.subtract(a), side = new Vec3(-d.z, 0, d.x);
            side = side.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : side.normalize();
            Vec3 up = side.cross(d.normalize()).scale(-1);
            double len = d.length();
            int la = glow ? 0xF000F0 : r.light[i], lb = glow ? 0xF000F0 : r.light[j];
            Vec3 A = a.subtract(cam), B = b.subtract(cam);
            for (int q = 0; q < 4; q++) { // section carree, posee sur la pointe : une arete en haut
                Vec3 n0 = q == 0 ? up : q == 1 ? side : q == 2 ? up.scale(-1) : side.scale(-1), n1 = q == 0 ? side : q == 1 ? up.scale(-1) : q == 2 ? side.scale(-1) : up;
                Vec3 n = n0.add(n1).normalize();
                float u0 = (float) (run * 2 % 1), u1 = (float) (u0 + len * 2), v0 = row + 0.004f, v1 = row + wide - 0.004f;
                put(p, v, A.add(n0.scale(t)), color, u0, v0, la, n);
                put(p, v, B.add(n0.scale(t)), color, u1, v0, lb, n);
                put(p, v, B.add(n1.scale(t)), color, u1, v1, lb, n);
                put(p, v, A.add(n1.scale(t)), color, u0, v1, la, n);
            }
            run += len;
        }
    }
    private static void put(PoseStack.Pose p, VertexConsumer v, Vec3 a, int color, float u, float w, int light, Vec3 n) {
        v.addVertex(p, (float) a.x, (float) a.y, (float) a.z).setColor(color).setUv(u, w).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, (float) n.x, (float) n.y, (float) n.z);
    }

    /** La borne d'une machine : un isolateur de porcelaine et son boulon de cuivre. */
    private static void knob(PoseStack.Pose p, VertexConsumer v, Vec3 cam, Vec3 at, int light) {
        Vec3 o = at.subtract(cam);
        box(p, v, o, 0.035, -0.42, -0.10, 0xFF4A4F57, light); // la tige : certaines machines ont le dessus plus bas que leur boite
        box(p, v, o, 0.13, -0.10, -0.03, 0xFFE8DFCB, light);
        box(p, v, o, 0.09, -0.03, 0.03, 0xFFCDBFA3, light);
        box(p, v, o, 0.055, 0.03, 0.09, 0xFFD0713E, light);
    }
    private static void box(PoseStack.Pose p, VertexConsumer v, Vec3 o, double r, double y0, double y1, int c, int light) {
        double[][] s = {{-r, -r, r, -r, 0, -1}, {r, -r, r, r, 1, 0}, {r, r, -r, r, 0, 1}, {-r, r, -r, -r, -1, 0}};
        float u0 = 0.02f, u1 = 0.1f, w0 = 0.89f, w1 = 0.98f;
        for (double[] q : s) {
            Vec3 n = new Vec3(q[4], 0, q[5]);
            put(p, v, o.add(q[0], y1, q[1]), c, u0, w0, light, n); put(p, v, o.add(q[0], y0, q[1]), c, u0, w1, light, n);
            put(p, v, o.add(q[2], y0, q[3]), c, u1, w1, light, n); put(p, v, o.add(q[2], y1, q[3]), c, u1, w0, light, n);
        }
        Vec3 n = new Vec3(0, 1, 0);
        put(p, v, o.add(-r, y1, -r), c, u0, w0, light, n); put(p, v, o.add(-r, y1, r), c, u0, w1, light, n); put(p, v, o.add(r, y1, r), c, u1, w1, light, n); put(p, v, o.add(r, y1, -r), c, u1, w0, light, n);
    }

    // ================================================================== le fil qu'on tend
    private static boolean good;
    private static Rope preview(Minecraft mc) {
        if (held == null || UraniumWires.Wire.of(mc.player.getMainHandItem()) != held) return null;
        Vec3 to = target(mc);
        double d = start.distanceTo(to);
        if (d < 0.2 || d > 200) return null;
        good = d <= held.reach;
        Rope r = new Rope(new UraniumWires.View(-1, held.ordinal(), start, to, (float) Math.min(2.2, 0.08 + d * 0.035), 0, false, false));
        java.util.Arrays.fill(r.light, 0xF000F0);
        return r;
    }
    private static Vec3 target(Minecraft mc) {
        HitResult h = mc.hitResult;
        return h instanceof BlockHitResult && h.getType() == HitResult.Type.BLOCK ? h.getLocation() : mc.player.getEyePosition().add(mc.player.getLookAngle().scale(4));
    }

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (held == null || mc.player == null || mc.player.tickCount % 4 != 0 || UraniumWires.Wire.of(mc.player.getMainHandItem()) != held) return;
        double d = start.distanceTo(target(mc));
        mc.player.sendOverlayMessage(Component.literal(UraniumWires.num(d) + " / " + UraniumWires.num(held.reach) + " blocks, " + Math.max(1, (int) Math.ceil(d / UraniumWires.PER_ITEM)) + " x " + held.title + (d > held.reach ? ": too far" : "")).withStyle(d > held.reach ? net.minecraft.ChatFormatting.RED : net.minecraft.ChatFormatting.GREEN));
    }

    /** Les anciens cables disent eux-memes qu'ils ne servent plus. */
    @SubscribeEvent
    public static void old(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent e) {
        String n = UraniumWires.name(e.getItemStack());
        if (n.equals("cable") || n.startsWith("cable_")) e.getToolTip().add(Component.literal("Old cable: it no longer carries power. Four of them make a heavy wire.").withStyle(net.minecraft.ChatFormatting.GRAY));
    }

    // ================================================================== l'ecran du multimetre
    static final class Meter extends Screen {
        private static final int W = 300, H = 206, LINE = 22, BG = 0xFF161A1F, EDGE = 0xFF3A444E, INNER = 0xFF0F1215, WHITE = 0xFFE8EDF1, GREY = 0xFF8A939C;
        private static final String[] KINDS = {"Generators", "Batteries", "Transformers and breakers", "Machines", "", "Far away"};
        private final UraniumWires.Report r;
        private int left, top, scroll;

        Meter(UraniumWires.Report r) { super(Component.literal("Multimeter")); this.r = r; }
        @Override protected void init() { left = (width - W) / 2; top = (height - H) / 2; }
        @Override public boolean isPauseScreen() { return false; }
        private int rows() { return (H - 88 - r.notes().size() * 11) / LINE; }
        @Override public boolean mouseScrolled(double mx, double my, double dx, double dy) { scroll = Mth.clamp(scroll - (int) Math.signum(dy), 0, Math.max(0, r.rows().size() - rows())); return true; }

        private void gauge(GuiGraphicsExtractor g, int i, String name, String value, double k, int color) {
            int w = (W - 26) / 4, x = left + 8 + i * (w + 3), y = top + 24;
            g.fill(x, y, x + w, y + 30, INNER);
            g.outline(x, y, w, 30, EDGE);
            g.text(font, name, x + 4, y + 4, GREY, false);
            g.text(font, value, x + 4, y + 14, WHITE, false);
            g.fill(x + 4, y + 25, x + w - 4, y + 27, 0xFF252D35);
            g.fill(x + 4, y + 25, x + 4 + (int) ((w - 8) * Mth.clamp(k, 0, 1)), y + 27, color);
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float partial) {
            super.extractRenderState(g, mx, my, partial);
            int accent = r.volts() > 1000 ? 0xFF6AC8FF : r.volts() > 0 ? 0xFFFFB84A : 0xFF8A939C;
            g.fill(left - 2, top - 2, left + W + 2, top + H + 2, 0xFF07090B);
            g.fill(left, top, left + W, top + H, BG);
            g.outline(left, top, W, H, EDGE);
            g.fill(left + 1, top + 1, left + W - 1, top + 17, 0xFF20272E);
            g.fill(left + 1, top + 17, left + W - 1, top + 18, accent);
            g.fill(left + 7, top + 6, left + 12, top + 11, accent);
            g.text(font, r.volts() <= 0 ? "LINE WITHOUT POWER" : r.volts() > 1000 ? "HIGH VOLTAGE LINE" : "LOW VOLTAGE LINE", left + 17, top + 5, WHITE, false);
            String s = r.wires() + (r.wires() == 1 ? " wire, " : " wires, ") + UraniumWires.num(r.length()) + " blocks";
            g.text(font, s, left + W - 8 - font.width(s), top + 5, GREY, false);
            double worst = r.worst();
            gauge(g, 0, "Voltage", UraniumWires.num(r.volts()) + " V", r.volts() / (r.volts() > 1000 ? 2640 : 132), accent);
            gauge(g, 1, "Produced", UraniumWires.num(r.given()) + " FE/t", r.want() > 0 ? r.given() / r.want() : 1, r.given() < r.want() * 0.97 ? 0xFFFFB84A : 0xFF58D26E);
            gauge(g, 2, "Asked", UraniumWires.num(r.want()) + " FE/t", 1, 0xFF8A939C);
            gauge(g, 3, "Busiest wire", Math.round(worst * 100) + "%", worst, worst > 1 ? 0xFFFF5A3C : worst > 0.85 ? 0xFFFFB84A : 0xFF58D26E);
            int y = top + 59;
            for (Component c : r.notes()) { g.text(font, c, left + 9, y, WHITE, false); y += 11; }
            String lost = r.given() > 0 ? "Lost on the way: " + UraniumWires.num(r.lost()) + " FE/t (" + UraniumWires.num(100 * r.lost() / r.given()) + "%)" : "";
            g.text(font, lost, left + 9, y, GREY, false);
            y += 13;
            int n = rows();
            Component tip = null;
            for (int i = 0; i < n && i + scroll < r.rows().size(); i++, y += LINE) {
                UraniumWires.Row w = r.rows().get(i + scroll);
                boolean over = mx >= left + 8 && mx < left + W - 8 && my >= y && my < y + LINE - 2;
                g.fill(left + 8, y, left + W - 8, y + LINE - 2, over ? 0xFF1C232A : INNER);
                g.outline(left + 8, y, W - 16, LINE - 2, EDGE);
                g.item(w.icon(), left + 11, y + 2);
                Component name = w.icon().isEmpty() ? Component.literal(KINDS[w.order()]) : w.icon().getHoverName();
                g.text(font, font.plainSubstrByWidth(name.getString(), W - 50), left + 31, y + 2, WHITE, false);
                g.text(font, Component.literal(font.plainSubstrByWidth(w.text().getString(), W - 50)).withStyle(w.text().getStyle()), left + 31, y + 11, GREY, false);
                if (over) tip = Component.empty().append(name).append(" at " + w.pos().toShortString() + "\n").append(w.text());
            }
            int all = r.rows().size();
            if (all > n && n > 0) { int bar = n * LINE - 2, size = Math.max(10, bar * n / all), at = top + H - 8 - bar + (bar - size) * scroll / Math.max(1, all - n); g.fill(left + W - 6, top + H - 8 - bar, left + W - 4, top + H - 8, INNER); g.fill(left + W - 6, at, left + W - 4, at + size, accent); }
            if (tip != null) g.setTooltipForNextFrame(font, font.split(tip, 240), mx, my);
        }
    }
}
