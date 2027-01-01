package net.mcreator.uranium;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.data.AtlasIds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static net.mcreator.uranium.UraniumClimate.*;

/*
 * Climatisation, partie client : tableau de bord, telecommande, ecran des baies de calcul, flux d'air dans le monde.
 * Tout ce qui est affiche vient des paquets "View" du serveur (toutes les 10 ticks quand un ecran est ouvert).
 */
public final class UraniumClimateClient {
    private UraniumClimateClient() {}

    static CompoundTag air = new CompoundTag();
    static long airAt;

    static void accept(View v) {
        Minecraft mc = Minecraft.getInstance();
        if (v.kind() == V_AIR) {
            air = v.data();
            airAt = System.currentTimeMillis();
            return;
        }
        if (v.data().getBooleanOr("closed", false)) {
            if (mc.screen instanceof Base) mc.setScreen(null);
            return;
        }
        if (mc.screen instanceof Base b && b.kind == v.kind()) {
            b.data = v.data();
            return;
        }
        if (!v.open()) return;
        mc.setScreen(switch (v.kind()) {
            case V_UNIT -> new RemoteScreen(v.data());
            default -> new DashboardScreen(v.data());
        });
    }

    static void order(int op, long pos, int value) { ClientPacketDistributor.sendToServer(new Order(op, pos, value)); }

    // ===================================================================== evenements client
    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static final class Events {
        /** Le terminal de stockage garde son interface : on lui ajoute seulement un onglet "Climate" au-dessus du cadre. */
        @SubscribeEvent
        public static void terminal(ScreenEvent.Init.Post e) {
            if (!(e.getScreen() instanceof UraniumStorage.TerminalScreen s)) return;
            int x = (s.width - UraniumStorage.TerminalScreen.W) / 2, y = (s.height - UraniumStorage.TerminalScreen.H) / 2;
            e.addListener(Button.builder(Component.literal("Climate"), b -> order(OPEN_FROM_TERMINAL, 0, 0))
                    .bounds(x + UraniumStorage.TerminalScreen.W - 54, Math.max(0, y - 14), 50, 14)
                    .tooltip(Tooltip.create(Component.literal("Climate control: rooms, R32 circuits, power, alarms"))).build(UraniumReactorClient.Steel::new));
        }

        @SubscribeEvent
        public static void tooltip(ItemTooltipEvent e) {
            if (!UraniumStorage.is(e.getItemStack(), REMOTE)) return;
            UraniumStorage.Binding b = e.getItemStack().get(UraniumStorage.BINDING);
            e.getToolTip().add(Component.literal(b == null ? "Not paired: right-click an indoor cooling unit"
                    : "Paired with the unit at " + BlockPos.of(b.pos()).toShortString()).withStyle(ChatFormatting.GRAY));
        }

        @SubscribeEvent
        public static void tick(ClientTickEvent.Post e) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null && mc.player != null && System.currentTimeMillis() - airAt < 1500) for (var t : air.getListOrEmpty("air")) if (t instanceof CompoundTag c && c.getIntOr("k", 0) != 1) {
                BlockPos p = BlockPos.of(c.getLongOr("p", 0));
                Hum h = HUMS.get(p);
                if (h == null || h.isStopped()) { HUMS.put(p, h = new Hum(p, c.getIntOr("k", 0) == 2)); mc.getSoundManager().play(h); }
                h.hear(c);
            }
            HUMS.values().removeIf(Hum::isStopped);
            if (mc.level == null || mc.player == null || mc.isPaused() || System.currentTimeMillis() - airAt > 1500) return;
            RandomSource r = mc.level.getRandom();
            for (var t : air.getListOrEmpty("air")) if (t instanceof CompoundTag c) blow(mc, r, c);
        }
    }

    // ===================================================================== bruit : souffle dedans, compresseur dehors, qui montent et descendent avec leur vitesse
    static final java.util.Map<BlockPos, Hum> HUMS = new java.util.HashMap<>();

    static final class Hum extends net.minecraft.client.resources.sounds.AbstractTickableSoundInstance {
        final boolean outdoor;
        double want, rate;
        long heard = System.currentTimeMillis();

        Hum(BlockPos p, boolean outdoor) {
            super(outdoor ? net.minecraft.sounds.SoundEvent.createVariableRangeEvent(id("turbine_hum")) : SoundEvents.ELYTRA_FLYING, net.minecraft.sounds.SoundSource.BLOCKS, net.minecraft.client.resources.sounds.SoundInstance.createUnseededRandom());
            this.outdoor = outdoor;
            x = p.getX() + 0.5; y = p.getY() + 0.5; z = p.getZ() + 0.5;
            looping = true;
            volume = 0.001f;
        }

        void hear(CompoundTag c) {
            heard = System.currentTimeMillis();
            rate = outdoor ? Math.max(c.getFloatOr("s", 0), c.getFloatOr("v", 0) * 0.5) : c.getFloatOr("v", 0);
            want = (outdoor ? 0.10 + 0.25 * rate : 0.015 + 0.07 * rate) * (c.getBooleanOr("big", false) ? 1.6 : 1);
        }

        @Override public boolean canStartSilent() { return true; }
        @Override public void tick() {
            boolean gone = System.currentTimeMillis() - heard > 1500;
            volume += (float) (((gone ? 0 : want) - volume) * 0.1);
            pitch += (float) (((outdoor ? 0.7 + 0.5 * rate : 0.9 + 0.4 * rate) - pitch) * 0.08);
            if (gone && volume < 0.004) stop();
        }
    }

    // ===================================================================== flux d'air dans le monde : bleu = air souffle froid, rouge = air chaud
    static void blow(Minecraft mc, RandomSource r, CompoundTag c) {
        BlockPos p = BlockPos.of(c.getLongOr("p", 0));
        Direction f = Direction.values()[Math.floorMod(c.getIntOr("f", 2), 6)];
        double v = c.getFloatOr("v", 0), x = p.getX() + 0.5, y = p.getY(), z = p.getZ() + 0.5;
        double side = (r.nextDouble() - 0.5) * 0.7, sx = f.getStepZ() * side, sz = f.getStepX() * side;
        switch (c.getIntOr("k", 0)) {
            case 0 -> { // unite interieure : souffle par le bas de la face avant
                if (r.nextDouble() > 0.25 + v * 0.6) return;
                boolean cold = c.getBooleanOr("cold", false);
                int tint = cold ? 0x5AB8FF : c.getBooleanOr("warm", false) ? 0xFF9A4A : 0xD8E4EC;
                double s = 0.05 + 0.13 * v;
                if (c.getBooleanOr("big", false)) { // unite de plafond : quatre bouches, vers le bas et les cotes
                    for (int i = 0; i < 4; i++) { Direction q = Direction.from2DDataValue(i); add(mc, new Air(mc.level, x + q.getStepX() * 0.4 + q.getStepZ() * side, y + 0.45, z + q.getStepZ() * 0.4 + q.getStepX() * side, q.getStepX() * s * 0.8, -0.03 - 0.03 * v, q.getStepZ() * s * 0.8, null, tint, 40)); }
                    return;
                }
                add(mc, new Air(mc.level, x + f.getStepX() * 0.55 + sx, y + 0.15 + r.nextDouble() * 0.25, z + f.getStepZ() * 0.55 + sz,
                        f.getStepX() * s, -0.004, f.getStepZ() * s, null, tint, 34));
            }
            case 1 -> { // baie : l'air chaud monte et retourne vers la reprise de l'unite la plus proche
                if (r.nextDouble() > v * 0.35) return;
                BlockPos to = c.contains("to") ? BlockPos.of(c.getLongOr("to", 0)) : null;
                add(mc, new Air(mc.level, x - f.getStepX() * 0.45 + sx, y + 1.02, z - f.getStepZ() * 0.45 + sz, 0, 0.035, 0, to, 0xFF5A32, 60));
            }
            default -> { // groupe exterieur : rejet d'air chaud vers le haut
                if (c.getBooleanOr("big", false)) return; // la centrale : UraniumMultiblocks.effects
                if (c.getBooleanOr("steam", false)) { // degivrage : vapeur blanche tout autour
                    if (r.nextDouble() < 0.7) add(mc, new Air(mc.level, x + (r.nextDouble() - 0.5) * 1.1, y + 0.3 + r.nextDouble() * 0.7, z + (r.nextDouble() - 0.5) * 1.1, 0, 0.03, 0, null, 0xF2F8FF, 40));
                    return;
                }
                if (r.nextDouble() > v * 0.6) return;
                double a = r.nextDouble() * Math.PI * 2, d = r.nextDouble() * 0.3;
                add(mc, new Air(mc.level, x + Math.cos(a) * d, y + 1.05, z + Math.sin(a) * d, 0, 0.06 + 0.1 * v, 0, null, c.getBooleanOr("cold", false) ? 0x7AC8FF : 0xFF7A48, 26));
            }
        }
    }

    static void add(Minecraft mc, Air a) { mc.particleEngine.add(a); }

    static final class Air extends SingleQuadParticle {
        final BlockPos to;

        Air(ClientLevel l, double x, double y, double z, double vx, double vy, double vz, BlockPos to, int rgb, int life) {
            super(l, x, y, z, sprite());
            this.to = to;
            xd = vx;
            yd = vy;
            zd = vz;
            friction = 0.985f;
            hasPhysics = true;
            setSize(0.1f, 0.1f);
            lifetime = life + random.nextInt(life / 2);
            quadSize = 0.09f + random.nextFloat() * 0.05f;
            setColor((rgb >> 16 & 255) / 255f, (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f);
            alpha = 0;
        }

        private static TextureAtlasSprite sprite() {
            return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.PARTICLES).getSprite(Identifier.withDefaultNamespace("generic_5"));
        }

        @Override public void tick() {
            super.tick();
            float k = age / (float) lifetime;
            alpha = 0.55f * Math.min(1, k * 6) * (1 - k);
            quadSize += 0.0022f;
            if (to != null) {
                double dx = to.getX() + 0.5 - x, dy = to.getY() + 1.1 - y, dz = to.getZ() + 0.5 - z, d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (d < 0.6) { remove(); return; }
                if (age > 14) {
                    xd += dx / d * 0.006;
                    yd += (dy / d - 0.3) * 0.004;
                    zd += dz / d * 0.006;
                }
            }
        }

        @Override protected SingleQuadParticle.Layer getLayer() { return UraniumShade.MOTE; }
        @Override public ParticleRenderType getGroup() { return ParticleRenderType.SINGLE_QUADS; }
        @Override protected int getLightCoords(float a) { return 0xF000F0; }
    }

    // ===================================================================== outils de dessin (memes teintes que le panneau du reacteur)
    static final int INK = 0xFFD8DEE6, DIM = 0xFF8C98A6, DARK = 0xFF14181E, MID = 0xFF2A3038, LINEC = 0xFF4A5462,
            COLD = 0xFF4FB4FF, HOT = 0xFFFF5A3C, GOOD = 0xFF57D66B, WARN = 0xFFF0B93A, BAD = 0xFFFF4B4B, CYAN = 0xFF5FE0E0;
    static final int[] SERIES = { 0xFF4FB4FF, 0xFFF0B93A, 0xFF57D66B, 0xFFE07AE0, 0xFFFF7A4A, 0xFF5FE0E0, 0xFFC8D060, 0xFFB58CFF, 0xFFFF9AB0, 0xFF9AA4B0, 0xFF80FFB0, 0xFFFFE08A };

    static float f(CompoundTag t, String k) { return t.getFloatOr(k, 0); }
    static String n1(double v) { return Double.isNaN(v) ? "--" : String.format(Locale.ROOT, "%.1f", v); }
    static String fe(double kw) { return n1(kw * FE_PER_KW); }

    static int mix(int a, int b, double k) {
        k = clamp(k, 0, 1);
        int r = 0xFF000000;
        for (int s = 0; s <= 16; s += 8) r |= (int) Math.round((a >> s & 255) * (1 - k) + (b >> s & 255) * k) << s;
        return r;
    }

    /** Bleu froid, vert, orange, rouge : temperature d'une salle ou d'une baie. */
    static int heatColor(double t, double cold, double hot) {
        double k = clamp((t - cold) / (hot - cold), 0, 1);
        return k < 0.4 ? mix(COLD, GOOD, k / 0.4) : k < 0.7 ? mix(GOOD, WARN, (k - 0.4) / 0.3) : mix(WARN, BAD, (k - 0.7) / 0.3);
    }

    /** Couleur du fluide : bleu froid vers rouge chaud. */
    static int fluid(double t) { return mix(0xFF2F8CFF, 0xFFFF3B2A, (t - 5) / 60); }

    static void bar(GuiGraphicsExtractor g, int x, int y, int w, int h, double k, int col) {
        g.fill(x, y, x + w, y + h, 0xFF0D0F13);
        g.fill(x + 1, y + 1, x + 1 + (int) Math.round((w - 2) * clamp(k, 0, 1)), y + h - 1, col);
    }

    static void frame(GuiGraphicsExtractor g, int x, int y, int w, int h, int fill) {
        g.fill(x, y, x + w, y + h, LINEC);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, fill);
    }

    /** Ventilateur vu de face : un disque et des pales qui tournent a la vitesse simulee. */
    static void fan(GuiGraphicsExtractor g, int cx, int cy, int r, double angle, int col) {
        for (int dy = -r; dy <= r; dy++) {
            int w = (int) Math.sqrt(r * r - dy * dy);
            g.fill(cx - w, cy + dy, cx + w + 1, cy + dy + 1, 0xFF0D0F13);
        }
        for (int b = 0; b < 5; b++) for (int i = 2; i < r; i++) {
            double a = angle + b * Math.PI * 2 / 5 + i * 0.09;
            for (int t = 0; t < 2; t++) {
                int px = cx + (int) Math.round(Math.cos(a + t * 0.2) * i), py = cy + (int) Math.round(Math.sin(a + t * 0.2) * i);
                g.fill(px, py, px + 1, py + 1, col);
            }
        }
        g.fill(cx - 1, cy - 1, cx + 2, cy + 2, INK);
    }

    // ===================================================================== base des ecrans
    abstract static class Base extends Screen {
        record Zone(int x, int y, int w, int h, Runnable run, String tip) {
            boolean in(double mx, double my) { return mx >= x && my >= y && mx < x + w && my < y + h; }
        }

        final int kind, w, h;
        CompoundTag data;
        final List<Zone> zones = new ArrayList<>();
        int left, top, ticks;
        double spin; // angle des ventilateurs, avance a chaque image
        long last = System.nanoTime();
        double seconds, frame;

        Base(int kind, String title, int w, int h, CompoundTag data) {
            super(Component.literal(title));
            this.kind = kind;
            this.w = w;
            this.h = h;
            this.data = data;
        }

        @Override protected void init() {
            left = (width - w) / 2;
            top = (height - h) / 2;
        }

        @Override public boolean isPauseScreen() { return false; }
        @Override public void tick() { if (++ticks % 10 == 0) order(REFRESH, 0, 0); }

        @Override public void onClose() {
            if (back()) order(BACK, 0, 0);
            else {
                order(CLOSE, 0, 0);
                super.onClose();
            }
        }

        boolean back() { return data.getIntOr("tab", 0) >= 100; }

        @Override public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractRenderState(g, mx, my, a);
            long now = System.nanoTime();
            frame = Math.min(0.1, (now - last) / 1e9);
            last = now;
            seconds += frame;
            zones.clear();
            UraniumReactorClient.steel(g, left, top, w, h, 17, CYAN);
            g.text(font, title.getString().toUpperCase(Locale.ROOT), left + 8, top + 7, INK, false);
            g.fill(left + w - 14, top + 7, left + w - 7, top + 14, CYAN);
            draw(g, mx, my);
            for (Zone z : zones) if (z.in(mx, my) && z.tip() != null) g.setTooltipForNextFrame(font, Component.literal(z.tip()), mx, my);
        }

        abstract void draw(GuiGraphicsExtractor g, int mx, int my);

        /** Panneau sombre a liseré clair et quatre vis. */
        void panel(GuiGraphicsExtractor g, int x, int y, int pw, int ph) {
            frame(g, x, y, pw, ph, DARK);
            for (int i = 0; i < 4; i++) {
                int sx = i % 2 == 0 ? x + 2 : x + pw - 3, sy = i < 2 ? y + 2 : y + ph - 3;
                g.fill(sx, sy, sx + 1, sy + 1, DIM);
            }
        }

        void button(GuiGraphicsExtractor g, int mx, int my, int x, int y, int bw, int bh, String label, boolean lit, int col, String tip, Runnable run) {
            boolean over = mx >= x && my >= y && mx < x + bw && my < y + bh;
            frame(g, x, y, bw, bh, lit ? mix(MID, col, 0.45) : over ? 0xFF3A424D : MID);
            if (lit) g.fill(x + 1, y + bh - 2, x + bw - 1, y + bh - 1, col);
            g.text(font, label, x + (bw - font.width(label) + 1) / 2, y + (bh - 7) / 2, lit || over ? 0xFFFFFFFF : INK, false);
            zones.add(new Zone(x, y, bw, bh, run, tip));
        }

        void small(GuiGraphicsExtractor g, String s, int x, int y, int col) { scaled(g, s, x, y, col, 0.75f); }

        void scaled(GuiGraphicsExtractor g, String s, int x, int y, int col, float k) {
            g.pose().pushMatrix();
            g.pose().translate(x, y);
            g.pose().scale(k, k);
            g.text(font, s, 0, 0, col, false);
            g.pose().popMatrix();
        }

        int smallWidth(String s) { return Math.round(font.width(s) * 0.75f); }

        @Override public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
            for (Zone z : new ArrayList<>(zones)) if (z.run() != null && z.in(e.x(), e.y())) {
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1));
                z.run().run();
                return true;
            }
            return super.mouseClicked(e, dbl);
        }

        @Override public boolean keyPressed(KeyEvent e) {
            if (minecraft.options.keyInventory.matches(e)) { onClose(); return true; }
            return super.keyPressed(e);
        }
    }

    // ===================================================================== telecommande : une par unite interieure (refaite le 2026-12-29 : thermostat rond, chauffage)
    static final class RemoteScreen extends Base {
        static final String[] MODES = { "COOL", "AUTO", "FAN", "HEAT", "DRY" }, FANS = { "AUTO", "LOW", "MED", "HIGH" };
        static final int[] ORDER = { AUTO, COOL, HEAT, DRY, FAN };
        double needle = 20, ring;
        boolean drag;

        RemoteScreen(CompoundTag d) { super(V_UNIT, d.getFloatOr("kw", 15) > 20 ? "Ceiling unit" : "Climate unit", 196, 236, d); needle = f(d, "t"); }

        private static int tint(int mode, boolean heat) { return mode == COOL ? COLD : mode == HEAT ? HOT : mode == FAN ? INK : mode == DRY ? CYAN : heat ? HOT : COLD; }
        private int cx() { return left + 98; }
        private int cy() { return top + 78; }
        private double angle(double t) { return Math.toRadians(150 + 240 * clamp((t - 10) / 26, 0, 1)); } // de 10 a 36 degres

        @Override void draw(GuiGraphicsExtractor g, int mx, int my) {
            long p = data.getLongOr("p", 0);
            boolean on = data.getBooleanOr("on", false), run = data.getBooleanOr("run", false), heat = data.getBooleanOr("heat", false), nice = data.getBooleanOr("nice", false);
            int mode = Math.floorMod(data.getIntOr("mode", 0), 5), set = data.getIntOr("set", 22), fan = data.getIntOr("fan", 0), faults = data.getIntOr("faults", 0);
            double v = f(data, "v"), t = f(data, "t"), kw = f(data, "cool");
            int col = on ? tint(mode, heat) : DIM, x = left + 7, pw = w - 14, cx = cx(), cy = cy();
            spin += frame * v * 18;
            if (!Double.isNaN(t)) needle = Double.isNaN(needle) ? t : needle + (t - needle) * Math.min(1, frame * 5);
            ring += (set - ring) * Math.min(1, frame * 12);
            panel(g, x, top + 20, pw, 118);
            small(g, data.getStringOr("room", ""), x + 6, top + 25, DIM);
            String power = Math.round(f(data, "kw")) + " kW unit";
            small(g, power, x + pw - 6 - smallWidth(power), top + 25, DIM);
            // couronne : du froid au chaud, allumee entre la salle et la consigne ; la bande verte est la zone de confort
            double lo = Math.min(needle, ring), hi = Math.max(needle, ring);
            for (int i = 0; i <= 78; i++) {
                double q = 10 + i / 3.0;
                boolean in = on && q >= lo && q <= hi;
                int base = heatColor(q, 12, 34);
                UraniumReactorClient.ray(g, cx, cy, angle(q), 42, 49, 1.35f, in ? mix(base, 0xFFFFFFFF, 0.25 + 0.2 * Math.sin(seconds * 5 - i * 0.4 * (heat ? 1 : -1))) : mix(0xFF101318, base, 0.32));
                if (q >= NICE_LOW && q <= NICE_HIGH) UraniumReactorClient.ray(g, cx, cy, angle(q), 51, 53, 1.4f, mix(0xFF101318, GOOD, nice ? 1 : 0.45));
            }
            for (int k = 10; k <= 36; k += 2) UraniumReactorClient.ray(g, cx, cy, angle(k), k % 10 == 0 ? 36 : 38, 41, 0.4f, DIM);
            UraniumReactorClient.ray(g, cx, cy, angle(ring), 39, 55, 1.6f, 0xFFFFFFFF); // la consigne
            if (!Double.isNaN(t)) UraniumReactorClient.ray(g, cx, cy, angle(needle), 32, 41, 1, heatColor(needle, 12, 34));
            zones.add(new Zone(cx - 56, cy - 56, 112, 28, null, "White mark: the set point, drag it. Colored mark: the room.\nGreen: comfortable, " + (int) NICE_LOW + " to " + (int) NICE_HIGH + " °C."));
            String s = Integer.toString(set);
            float k = 2.6f;
            scaled(g, s, Math.round(cx - font.width(s) * k / 2 - 3), cy - 17, on ? 0xFFFFFFFF : DIM, k);
            scaled(g, "°C", Math.round(cx + font.width(s) * k / 2 - 1), cy - 16, DIM, 1);
            String room = "room " + n1(t) + "°  " + Math.round(f(data, "rh") * 100) + "%";
            small(g, room, cx - smallWidth(room) / 2, cy + 8, on ? INK : DIM);
            fan(g, cx, cy + 27, 9, spin, run && v > 0.02 ? col : DIM);
            // etat, en clair
            String st;
            int sc = GOOD;
            if (faults != 0) { st = fault(faults); sc = BAD; }
            else if (data.getIntOr("circuit", 0) == 0) { st = "Not linked to an outdoor unit"; sc = WARN; }
            else if (!data.getBooleanOr("power", false)) { st = "The outdoor unit has no power"; sc = WARN; }
            else if (!on) { st = "Off"; sc = DIM; }
            else if (mode == FAN) { st = "Moving the air only"; sc = INK; }
            else if (data.getBooleanOr("wait", false)) { st = "Waiting: the circuit is " + (heat ? "cooling" : "heating") + " another room"; sc = WARN; }
            else if (data.getBooleanOr("defrost", false)) { st = "Outdoor unit defrosting, back in a moment"; sc = WARN; }
            else if (data.getBooleanOr("preheat", false)) { st = "Warming up before blowing"; sc = HOT; }
            else if (mode == DRY) { st = f(data, "water") > 0.05 ? "Drying the air, " + n1(f(data, "water")) + " L of water per hour" : kw > 0.2 ? "Drying the air" : "The air is dry enough"; sc = CYAN; }
            else if (data.getBooleanOr("save", false) && Math.abs(kw) < 0.2) { st = "Eco: nobody here, saving power"; sc = GOOD; }
            else if (f(data, "rec") > 0.2) { st = (kw < 0 ? "Heated" : "Cooled") + " for free by another room, " + n1(Math.abs(kw)) + " kW"; sc = GOOD; }
            else if (kw > 0.2) { st = "Cooling " + n1(kw) + " kW, air at " + n1(f(data, "sup")) + "°"; sc = COLD; }
            else if (kw < -0.2) { st = "Heating " + n1(-kw) + " kW, air at " + n1(f(data, "sup")) + "°"; sc = HOT; }
            else st = nice ? "Set point reached, comfortable" : "Set point reached";
            small(g, st, left + w / 2 - smallWidth(st) / 2, top + 128, sc);
            // moins et plus, de part et d'autre du cadran
            button(g, mx, my, x + 5, top + 106, 22, 18, "-", false, COLD, "Lower the set point (min " + SET_MIN + ")", () -> order(SETPOINT, p, set - 1));
            button(g, mx, my, x + pw - 27, top + 106, 22, 18, "+", false, HOT, "Raise the set point (max " + SET_MAX + ")", () -> order(SETPOINT, p, set + 1));
            button(g, mx, my, x + 5, top + 36, 26, 16, on ? "ON" : "OFF", on, GOOD, "Turn this unit on or off", () -> order(POWER, p, 0));
            boolean eco = data.getBooleanOr("eco", false);
            int boost = data.getIntOr("boost", 0);
            button(g, mx, my, x + pw - 31, top + 36, 26, 16, "ECO", eco, GOOD, "Nobody in the room for 30 seconds: lets it drift 3 °C from the set point, to save power.\nNever in a room with servers.", () -> order(ECO, p, 0));
            button(g, mx, my, x + pw - 39, top + 54, 34, 14, "TURBO", boost > 0, mode == HEAT ? HOT : COLD, boost > 0 ? boost + " s left. Stops at the set point." : "Half as much power again, until the set point, 5 minutes at most. Uses far more FE.", () -> order(TURBO, p, 0));
            double dirt = f(data, "filter");
            button(g, mx, my, x + 5, top + 54, 36, 14, "CLEAN", dirt > 0.9, BAD, "Filter " + Math.round(dirt * 100) + "% clogged: " + Math.round(dirt * CLOG * 100) + "% less air.\nClick to clean it.", () -> order(CLEAN, p, 0));
            int y = top + 143;
            small(g, "MODE", x, y, DIM);
            String[] tips = { "Cools to the set point.", "Heats and cools by itself, to stay at the set point.", "Moves the air, without heating or cooling.", "Heats to the set point: the circuit runs backwards, as a heat pump.\nIn the cold, ice forms outside and the unit stops a moment to melt it.", "Dries the air down to 45%: gentle cold and slow air.", };
            for (int i = 0; i < 5; i++) { int m = ORDER[i]; button(g, mx, my, x + i * 37, y + 8, 34, 18, MODES[m], mode == m, m == COOL ? COLD : m == HEAT ? HOT : m == AUTO ? GOOD : m == DRY ? CYAN : INK, tips[m], () -> order(MODE, p, m)); }
            y += 32;
            small(g, "FAN SPEED", x, y, DIM);
            for (int i = 0; i < 4; i++) { int m = i; button(g, mx, my, x + i * 46, y + 8, 44, 16, FANS[i], fan == i, CYAN, null, () -> order(FAN_SPEED, p, m)); }
            y += 29;
            small(g, "Fan " + Math.round(v * 100) + "%", x, y + 1, DIM);
            String de = "Demand " + Math.round(f(data, "dem") * 100) + "%", u = fe(f(data, "fkw")) + " FE/t";
            small(g, de, left + w / 2 - smallWidth(de) / 2, y + 1, DIM);
            small(g, u, x + pw - smallWidth(u), y + 1, DIM);
            button(g, mx, my, x, y + 10, pw, 13, back() ? "Back to the dashboard" : "Close", false, INK, null, this::onClose);
        }

        /** Tirer le repere blanc autour du cadran. */
        private boolean turn(double mx, double my, boolean first) {
            double dx = mx - cx(), dy = my - cy(), d = Math.hypot(dx, dy);
            if (first && (d < 36 || d > 58)) return false;
            int a = Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(dy, dx))) - 150, 360), to = a > 300 ? SET_MIN : (int) clamp(Math.round(a / 240.0 * 26 + 10), SET_MIN, SET_MAX); // au-dela de 300 : l'ouverture du bas, cote froid
            if (to != data.getIntOr("set", 22)) { data.putInt("set", to); order(SETPOINT, data.getLongOr("p", 0), to); }
            return true;
        }
        @Override public boolean mouseClicked(MouseButtonEvent e, boolean dbl) { for (Zone z : zones) if (z.run() != null && z.in(e.x(), e.y())) return super.mouseClicked(e, dbl); return (drag = turn(e.x(), e.y(), true)) || super.mouseClicked(e, dbl); }
        @Override public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) { return drag && turn(e.x(), e.y(), false) || super.mouseDragged(e, dx, dy); }
        @Override public boolean mouseReleased(MouseButtonEvent e) { drag = false; return super.mouseReleased(e); }
        @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) { order(SETPOINT, data.getLongOr("p", 0), data.getIntOr("set", 22) + (int) Math.signum(sy)); return true; }

        static String fault(int faults) {
            for (int f : INDOOR_FAULTS) if ((faults & f) != 0) {
                String s = faultName(f, false);
                return Character.toUpperCase(s.charAt(0)) + s.substring(1);
            }
            return "Fault";
        }
    }

    // ===================================================================== tableau de bord
    static final class DashboardScreen extends Base {
        static final String[] TABS = { "ROOMS", "R32", "POWER", "HISTORY", "ALARMS" };
        int tab, room, circuit, scroll;
        double drift; // avancee du fluide dans le schema
        net.minecraft.client.gui.components.EditBox name; // ouverte le temps de nommer une salle

        private void name(int id, String now, int x, int y) {
            if (name != null) removeWidget(name);
            name = new net.minecraft.client.gui.components.EditBox(font, x, y, 120, 14, Component.literal("Name of the room"));
            name.setMaxLength(24);
            name.setValue(now);
            naming = id;
            addRenderableWidget(name);
            setFocused(name);
        }
        private int naming;
        private void named(boolean keep) {
            if (name == null) return;
            if (keep) ClientPacketDistributor.sendToServer(new Rename(naming, name.getValue()));
            removeWidget(name);
            name = null;
        }
        @Override protected void init() { super.init(); name = null; }
        @Override public boolean keyPressed(KeyEvent e) {
            if (name == null) return super.keyPressed(e);
            if (e.isEscape() || e.isConfirmation()) named(e.isConfirmation()); else name.keyPressed(e);
            return true;
        }
        @Override public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
            if (name != null && !name.isMouseOver(e.x(), e.y())) { named(true); return true; }
            return super.mouseClicked(e, dbl);
        }

        DashboardScreen(CompoundTag d) {
            super(V_DASHBOARD, "Climate control", 331, 236, d);
            tab = Math.floorMod(d.getIntOr("tab", 0), 100);
        }

        List<CompoundTag> list(CompoundTag t, String k) {
            List<CompoundTag> l = new ArrayList<>();
            for (var e : t.getListOrEmpty(k)) if (e instanceof CompoundTag c) l.add(c);
            return l;
        }

        @Override void draw(GuiGraphicsExtractor g, int mx, int my) {
            List<CompoundTag> rooms = list(data, "rooms"), circuits = list(data, "circuits"), alerts = list(data, "alerts");
            int crit = 0;
            for (CompoundTag a : alerts) if (a.getIntOr("l", 0) == 2) crit++;
            int x = left + 6, y = top + 20;
            for (int i = 0; i < TABS.length; i++) {
                int t = i;
                String label = i == 4 && !alerts.isEmpty() ? TABS[i] + " " + alerts.size() : TABS[i];
                button(g, mx, my, x + i * 64, y, 62, 14, label, tab == i, i == 4 && crit > 0 ? BAD : CYAN, null, () -> { tab = t; scroll = 0; });
            }
            if (crit > 0 && tab != 4 && seconds % 1 < 0.5) g.fill(x + 4 * 64 + 56, y + 3, x + 4 * 64 + 59, y + 6, BAD);
            room = rooms.isEmpty() ? 0 : Math.min(room, rooms.size() - 1);
            circuit = circuits.isEmpty() ? 0 : Math.min(circuit, circuits.size() - 1);
            y += 18;
            switch (tab) {
                case 0 -> rooms(g, mx, my, x, y, rooms, circuits);
                case 1 -> r32(g, mx, my, x, y, circuits);
                case 2 -> power(g, x, y, rooms, circuits);
                case 3 -> history(g, mx, my, x, y, rooms);
                default -> alarms(g, mx, my, x, y, circuits, alerts, rooms);
            }
        }

        void none(GuiGraphicsExtractor g, int x, int y, String a, String b) {
            panel(g, x, y, 319, 192);
            g.text(font, a, x + (319 - font.width(a)) / 2, y + 80, INK, false);
            small(g, b, x + (319 - smallWidth(b)) / 2, y + 94, DIM);
        }

        // ---- salles : liste a gauche, plan de la salle choisie a droite
        void rooms(GuiGraphicsExtractor g, int mx, int my, int x, int y, List<CompoundTag> rooms, List<CompoundTag> circuits) {
            if (rooms.isEmpty()) { none(g, x, y, "No room nearby", "Place an indoor unit in any closed room: a base, a greenhouse, a workshop, a server room."); return; }
            int per = 5;
            scroll = Math.max(0, Math.min(scroll, rooms.size() - per));
            for (int i = 0; i < per && i + scroll < rooms.size(); i++) {
                int k = i + scroll;
                CompoundTag r = rooms.get(k);
                int ry = y + i * 33, stage = r.getIntOr("stage", 0);
                double t = f(r, "t"), set = f(r, "set");
                frame(g, x, ry, 132, 31, k == room ? 0xFF2D3641 : DARK);
                if (k == room) g.fill(x, ry, x + 2, ry + 31, CYAN);
                g.fill(x + 6, ry + 5, x + 10, ry + 9, stage == 2 ? BAD : stage == 1 || r.getBooleanOr("open", false) ? WARN : r.getBooleanOr("nice", false) ? GOOD : COLD);
                small(g, r.getStringOr("n", ""), x + 13, ry + 5, INK);
                scaled(g, n1(t) + "°", x + 6, ry + 15, heatColor(t, 16, 50), 1.4f);
                int id = r.getIntOr("id", 0);
                if (!Double.isNaN(set)) {
                    small(g, "set " + n1(set) + "°", x + 53, ry + 21, DIM);
                    small(g, Math.round(f(r, "rh") * 100) + "% humid", x + 53, ry + 13, DIM);
                    button(g, mx, my, x + 102, ry + 15, 12, 12, "-", false, COLD, "Lower the set point of every unit in this room", () -> order(ROOM_SETPOINT, -1, id));
                    button(g, mx, my, x + 116, ry + 15, 12, 12, "+", false, HOT, "Raise the set point of every unit in this room", () -> order(ROOM_SETPOINT, 1, id));
                } else small(g, "no indoor unit", x + 53, ry + 19, DIM);
                boolean nice = r.getBooleanOr("nice", false), open = r.getBooleanOr("open", false);
                String st = stage == 2 ? "STOPPED" : stage == 1 ? "SLOWED" : open ? "NOT CLOSED" : nice ? "COMFORT" : t < NICE_LOW ? "COLD" : t > NICE_HIGH ? "WARM" : "";
                small(g, st, x + 128 - smallWidth(st), ry + 5, stage == 2 ? BAD : stage == 1 || open ? WARN : nice ? GOOD : t < NICE_LOW ? COLD : HOT);
                zones.add(new Zone(x, ry, 100, 31, () -> room = k, null));
            }
            // resume de l'installation
            int on = 0, all = 0, comp = 0;
            double cool = 0, kw = 0;
            for (CompoundTag r : rooms) for (CompoundTag u : list(r, "units")) { all++; if (u.getBooleanOr("run", false)) on++; }
            double warm = 0, back = 0;
            for (CompoundTag c : circuits) {
                back += f(c, "rec");
                if (c.getBooleanOr("rev", false)) warm += f(c, "heat"); else cool += f(c, "cool"); kw += f(c, "comp") + f(c, "ofan") + f(c, "ifan"); if (f(c, "speed") > 0) comp++; }
            panel(g, x, y + 166, 132, 26);
            small(g, back > 0.2 ? n1(back) + " kW moved between rooms" : "Units " + on + "/" + all + "   Compressors " + comp + "/" + circuits.size(), x + 6, y + 171, back > 0.2 ? GOOD : INK);
            small(g, (warm > cool ? "Heating " + n1(warm) : "Cooling " + n1(cool)) + " kW   " + fe(kw) + " FE/t", x + 6, y + 181, warm > cool ? HOT : COLD);
            plan(g, mx, my, x + 136, y, rooms.get(room));
        }

        /** Plan vu du dessus : murs, baies colorees par temperature, unites interieures et courants d'air animes. */
        void plan(GuiGraphicsExtractor g, int mx, int my, int x, int y, CompoundTag r) {
            panel(g, x, y, 183, 192);
            int w = r.getIntOr("w", 0), h = r.getIntOr("h", 0), x0 = r.getIntOr("x0", 0), z0 = r.getIntOr("z0", 0);
            byte[] plan = r.getByteArray("plan").orElse(new byte[0]);
            List<CompoundTag> units = list(r, "units"), bays = list(r, "bays");
            int areaW = 173, areaH = 86, px = x + 5, py = y + 5;
            if (w > 0 && h > 0 && plan.length >= w * h) {
                int s = Math.max(3, Math.min(18, Math.min(areaW / (w + 2), areaH / (h + 2))));
                int ox = px + (areaW - s * w) / 2, oy = py + (areaH - s * h) / 2;
                g.enableScissor(px, py, px + areaW, py + areaH);
                int floor = mix(0xFF20262E, heatColor(f(r, "t"), 16, 50), 0.16);
                boolean open = r.getBooleanOr("open", false);
                for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) if (plan[j * w + i] != 0) {
                    int a = ox + i * s, b = oy + j * s;
                    g.fill(a, b, a + s, b + s, floor);
                    if (!open) { // mur la ou l'air s'arrete
                        if (i == 0 || plan[j * w + i - 1] == 0) g.fill(a - 2, b, a, b + s, 0xFF76808C);
                        if (i == w - 1 || plan[j * w + i + 1] == 0) g.fill(a + s, b, a + s + 2, b + s, 0xFF76808C);
                        if (j == 0 || plan[(j - 1) * w + i] == 0) g.fill(a, b - 2, a + s, b, 0xFF76808C);
                        if (j == h - 1 || plan[(j + 1) * w + i] == 0) g.fill(a, b + s, a + s, b + s + 2, 0xFF76808C);
                    }
                }
                // air froid : part de l'unite et s'etale ; air chaud : revient des baies vers l'unite
                for (CompoundTag u : units) {
                    double v = f(u, "v");
                    if (v < 0.05) continue;
                    BlockPos p = BlockPos.of(u.getLongOr("p", 0));
                    double ux = ox + (p.getX() - x0 + 0.5) * s, uz = oy + (p.getZ() - z0 + 0.5) * s;
                    boolean cold = f(u, "cool") > 0.2, hot = f(u, "cool") < -0.2;
                    int i = 0;
                    if (bays.isEmpty()) for (int k = 0; k < 8; k++) stream(g, ux, uz, ux + Math.cos(k * 0.785) * s * 4, uz + Math.sin(k * 0.785) * s * 4, v, cold ? COLD : hot ? HOT : INK, k, 1); // une piece sans machines
                    for (CompoundTag b : bays) {
                        BlockPos q = BlockPos.of(b.getLongOr("p", 0));
                        double bx = ox + (q.getX() - x0 + 0.5) * s, bz = oy + (q.getZ() - z0 + 0.5) * s, d = Math.hypot(bx - ux, bz - uz);
                        if (d < 3 || i++ > 14) continue;
                        stream(g, ux, uz, bx, bz, v, cold ? COLD : hot ? HOT : INK, i, 1);
                        if (f(b, "kw") > 0.2) stream(g, bx, bz, ux, uz, v, HOT, i + 7, -1);
                    }
                }
                for (CompoundTag b : bays) {
                    BlockPos p = BlockPos.of(b.getLongOr("p", 0));
                    int a = ox + (p.getX() - x0) * s, c = oy + (p.getZ() - z0) * s;
                    double t = f(b, "t");
                    boolean rack = b.contains("cpu");
                    g.fill(a, c, a + s, c + s, 0xFF0D0F13);
                    g.fill(a + 1, c + 1, a + s - 1, c + s - 1, heatColor(t, 20, rack ? 95 : 65));
                    String tip = b.getStringOr("n", "") + ": " + n1(t) + " °C, " + n1(f(b, "kw")) + " kW" + (rack ? " (CPU " + Math.round(f(b, "cpu") * 100) + "%, GPU " + Math.round(f(b, "gpu") * 100) + "%), click to open" : "");
                    long at = p.asLong();
                    zones.add(new Zone(a, c, s, s, rack ? () -> order(OPEN_RACK, at, 0) : null, tip));
                }
                for (CompoundTag u : units) {
                    BlockPos p = BlockPos.of(u.getLongOr("p", 0));
                    int a = ox + (p.getX() - x0) * s, c = oy + (p.getZ() - z0) * s;
                    boolean bad = u.getIntOr("faults", 0) != 0;
                    g.fill(a, c, a + s, c + s, bad ? BAD : u.getBooleanOr("run", false) ? COLD : DIM);
                    g.fill(a + 1, c + 1, a + s - 1, c + s - 1, 0xFF14202B);
                    if (s >= 8) fan(g, a + s / 2, c + s / 2, s / 2 - 2, seconds * f(u, "v") * 14, bad ? BAD : CYAN);
                    else g.fill(a + 1, c + 1, a + s - 1, c + s - 1, bad ? BAD : COLD);
                    long at = p.asLong();
                    zones.add(new Zone(a, c, s, s, () -> order(OPEN_UNIT, at, 0), "Indoor unit: click for its remote"));
                }
                g.disableScissor();
            }
            int id = r.getIntOr("id", 0), on = 0, eco = 0, boost = 0;
            for (CompoundTag u : units) { if (u.getBooleanOr("on", false)) on++; if (u.getBooleanOr("eco", false)) eco++; if (u.getIntOr("boost", 0) > 0) boost++; }
            if (!units.isEmpty()) { // toute la salle d'un coup
                int mode = units.getFirst().getIntOr("mode", 0), at = 0, all = units.size(), ry = y + 93;
                boolean same = units.stream().allMatch(u -> u.getIntOr("mode", 0) == mode), lit = on == all, green = eco == all, fast = boost > 0;
                for (int i = 0; i < 5; i++) if (RemoteScreen.ORDER[i] == mode) at = i;
                int next = RemoteScreen.ORDER[(at + 1) % 5];
                button(g, mx, my, x + 5, ry, 26, 13, on > 0 ? "ON" : "OFF", on > 0, GOOD, "Every unit of this room on or off", () -> order(ROOM + POWER, lit ? 0 : 1, id));
                button(g, mx, my, x + 33, ry, 36, 13, same ? RemoteScreen.MODES[mode] : "MIXED", same, mode == COOL ? COLD : mode == HEAT ? HOT : mode == AUTO ? GOOD : INK, "Mode of every unit of this room. Click: " + RemoteScreen.MODES[next], () -> order(ROOM + MODE, next, id));
                button(g, mx, my, x + 71, ry, 28, 13, "ECO", green, GOOD, "Saves power when nobody is in the room", () -> order(ROOM + ECO, green ? 0 : 1, id));
                button(g, mx, my, x + 101, ry, 40, 13, "TURBO", fast, COLD, "Half as much power again until the set point, 5 minutes at most", () -> order(ROOM + TURBO, fast ? 0 : 1, id));
            }
            button(g, mx, my, x + 143, y + 93, 35, 13, "NAME", false, INK, "Name this room. Empty: its number again.", () -> name(id, r.getStringOr("label", ""), x + 30, y + 40));
            int ty = y + 111;
            g.fill(x + 5, ty - 2, x + 178, ty - 1, LINEC);
            double heat = f(r, "heat"), cool = f(r, "cool"), warm = f(r, "warm"), max = Math.max(6, Math.max(heat, Math.max(cool, warm)));
            boolean heating = warm > cool;
            if (heating) cool = warm;
            small(g, "Heat", x + 6, ty + 2, INK);
            bar(g, x + 40, ty + 1, 92, 7, heat / max, HOT);
            small(g, n1(heat) + " kW", x + 137, ty + 2, HOT);
            zones.add(new Zone(x + 5, ty, 173, 9, null, "Storage " + n1(f(r, "skw")) + " kW, compute racks " + n1(f(r, "rkw")) + " kW,\nfurnaces, fires, lava and large machines " + n1(f(r, "bkw")) + " kW"));
            small(g, heating ? "Heating" : "Cooling", x + 6, ty + 12, INK);
            bar(g, x + 40, ty + 11, 92, 7, cool / max, heating ? HOT : COLD);
            small(g, n1(cool) + " kW", x + 137, ty + 12, heating ? HOT : COLD);
            if (!heating) zones.add(new Zone(x + 5, ty + 10, 173, 9, null, n1(f(r, "cool") - f(r, "latent")) + " kW cool the air, " + n1(f(r, "latent")) + " kW take water out of it"));
            // conseil : ce que la salle demande, et ce qu'il manque
            double need = Math.abs(f(r, "need")) * 1.15, can = f(r, "can");
            boolean closed = !r.getBooleanOr("open", false);
            int more = (int) Math.ceil((need - can) / UNIT_KW);
            String advice = !closed ? "The air escapes: close the walls and doors." : more > 0 ? "Needs " + n1(need) + " kW: add " + (more > 2 ? (int) Math.ceil(more / CEILING_SIZE) + " ceiling unit(s), 45 kW" : more + " indoor unit(s), 15 kW") : "Needs " + n1(need) + " kW, has " + n1(can) + " kW: enough.";
            small(g, advice, x + 6, ty + 32, !closed || more > 0 ? WARN : GOOD);
            zones.add(new Zone(x + 5, ty + 30, 173, 9, null, "To hold the set point with the heat of the machines and of the walls.\nComfortable rooms (" + (int) NICE_LOW + " to " + (int) NICE_HIGH + " °C): you heal, large machines run 25% faster, crops grow twice as fast."));
            small(g, (r.getBooleanOr("open", false) ? "Not closed" : r.getIntOr("vol", 0) + " m³") + "   walls " + (f(r, "leak") >= 0 ? "+" : "") + n1(f(r, "leak")) + " kW   outside " + n1(f(r, "amb")) + "°", x + 6, ty + 22, DIM);
            int n = 0;
            for (CompoundTag u : units) {
                if (n == 3) break;
                int by = ty + 41 + n++ * 13;
                boolean run = u.getBooleanOr("run", false), bad = u.getIntOr("faults", 0) != 0;
                String l = "Unit " + n + "  " + (bad ? RemoteScreen.fault(u.getIntOr("faults", 0)) : !u.getBooleanOr("on", false) ? "off" : !run ? "no power"
                        : RemoteScreen.MODES[u.getIntOr("mode", 0)] + " " + u.getIntOr("set", 0) + "°, air " + n1(f(u, "sup")) + "°");
                small(g, l, x + 6, by + 3, bad ? BAD : run ? INK : DIM);
                long at = u.getLongOr("p", 0);
                button(g, mx, my, x + 136, by, 42, 11, "Remote", false, CYAN, "Open the remote of this unit", () -> order(OPEN_UNIT, at, 0));
            }
            if (units.isEmpty()) small(g, "No indoor unit in this room.", x + 6, ty + 46, WARN);
            else if (units.size() > 3) small(g, "+" + (units.size() - 3), x + 124, ty + 70, DIM);
        }

        void stream(GuiGraphicsExtractor g, double ax, double ay, double bx, double by, double v, int col, int seed, int side) {
            double d = Math.hypot(bx - ax, by - ay), nx = -(by - ay) / d, ny = (bx - ax) / d;
            int n = Math.max(2, (int) (d / 11));
            for (int i = 0; i < n; i++) {
                double k = (i / (double) n + seconds * (0.15 + 0.35 * v) + seed * 0.37) % 1, bend = Math.sin(k * Math.PI) * Math.min(9, d * 0.18) * side;
                int px = (int) Math.round(ax + (bx - ax) * k + nx * bend), py = (int) Math.round(ay + (by - ay) * k + ny * bend);
                g.fill(px, py, px + 2, py + 2, col & 0xFFFFFF | (int) (230 * Math.sin(k * Math.PI)) << 24);
            }
        }

        // ---- schema anime du circuit R32
        void r32(GuiGraphicsExtractor g, int mx, int my, int x, int y, List<CompoundTag> circuits) {
            if (circuits.isEmpty()) { none(g, x, y, "No refrigerant circuit nearby", "Link an outdoor unit to an indoor unit with refrigerant lines."); return; }
            CompoundTag c = circuits.get(circuit);
            panel(g, x, y, 319, 192);
            double sp = f(c, "speed"), flow = f(c, "flow");
            drift = (drift + frame * (sp > 0 ? 14 + flow * 0.22 : 0)) % 100000;
            spin += frame * sp * 14;
            boolean run = sp > 0;
            g.text(font, "Circuit " + c.getIntOr("i", 1), x + 8, y + 7, INK, false);
            if (circuits.size() > 1) {
                button(g, mx, my, x + 62, y + 4, 12, 12, "<", false, CYAN, null, () -> circuit = Math.floorMod(circuit - 1, circuits.size()));
                button(g, mx, my, x + 76, y + 4, 12, 12, ">", false, CYAN, null, () -> circuit = (circuit + 1) % circuits.size());
            }
            List<CompoundTag> outs = list(c, "out"), ins = list(c, "in");
            int of = 0, inf = 0;
            for (CompoundTag o : outs) of |= o.getIntOr("faults", 0);
            for (CompoundTag u : ins) inf |= u.getIntOr("faults", 0);
            int limit = c.getIntOr("limit", 0);
            String st = !c.getBooleanOr("power", false) ? "NO POWER" : (of & F_COMPRESSOR) != 0 && !run ? "COMPRESSOR FAULT" : c.getBooleanOr("defrost", false) ? "DEFROSTING" : limit > 0 ? limit == 1 ? "HIGH PRESSURE LIMIT" : "LOW PRESSURE LIMIT" : run ? c.getBooleanOr("rev", false) ? "HEATING" : "COOLING" : "IDLE";
            int stc = run && limit == 0 ? GOOD : st.equals("IDLE") ? DIM : BAD;
            g.text(font, st, x + 311 - font.width(st), y + 7, stc, false);
            small(g, outs.size() + " outdoor, " + ins.size() + " indoor, " + c.getIntOr("pipes", 0) + " m of line", x + 118, y + 8, DIM);
            double t1 = f(c, "t1"), t2 = f(c, "t2"), t3 = f(c, "t3"), te = f(c, "te"), tc = f(c, "tc"), xq = f(c, "x"), pl = f(c, "pl"), ph = f(c, "ph");
            // boucle : evaporateur a gauche, compresseur en haut, condenseur a droite, detendeur en bas
            int lx = x + 58, rx = x + 260, ty = y + 48, by = y + 150;
            pipe(g, lx, ty + 14, lx, ty, t1, t1, 1, 1, 0, run);
            pipe(g, lx, ty, x + 146, ty, t1, t1, 1, 1, 14, run);
            pipe(g, x + 172, ty, rx, ty, t2, t2, 1, 1, 128, run);
            pipe(g, rx, ty, rx, ty + 14, t2, tc, 1, 1, 216, run);
            pipe(g, rx, ty + 14, rx, by - 14, tc, tc, 1, 0, 230, run);
            pipe(g, rx, by - 14, rx, by, t3, t3, 0, 0, 304, run);
            pipe(g, rx, by, x + 170, by, t3, t3, 0, 0, 318, run);
            pipe(g, x + 148, by, lx, by, te, te, xq, xq, 430, run);
            pipe(g, lx, by, lx, by - 14, te, te, xq, xq, 520, run);
            pipe(g, lx, by - 14, lx, ty + 14, te, te, xq, 1, 534, run);
            // echangeurs : ailettes et ventilateurs
            coil(g, lx, ty + 14, by - 14, COLD, run);
            coil(g, rx, ty + 14, by - 14, HOT, run);
            double iv = 0, ov = 0;
            for (CompoundTag u : ins) iv = Math.max(iv, f(u, "v"));
            for (CompoundTag o : outs) ov = Math.max(ov, f(o, "v"));
            boolean rev = c.getBooleanOr("rev", false); // en chauffage, l'evaporateur est dehors et le condenseur dedans
            fan(g, x + 28, y + 99, 13, seconds * (rev ? ov : iv) * 14, ((rev ? of : inf) & F_FAN) != 0 ? BAD : CYAN);
            fan(g, x + 291, y + 99, 13, -seconds * (rev ? iv : ov) * 14, ((rev ? inf : of) & F_FAN) != 0 ? BAD : 0xFFFF9A6A);
            small(g, rev ? "outside" : "inside", x + 28 - smallWidth(rev ? "outside" : "inside") / 2, y + 116, DIM);
            small(g, rev ? "inside" : "outside", x + 291 - smallWidth(rev ? "inside" : "outside") / 2, y + 116, DIM);
            // compresseur
            int cx = x + 159, col = (of & F_COMPRESSOR) != 0 ? BAD : run ? INK : DIM;
            for (int dy = -13; dy <= 13; dy++) {
                int hw = (int) Math.sqrt(169 - dy * dy);
                g.fill(cx - hw, ty + dy, cx + hw + 1, ty + dy + 1, col);
                if (Math.abs(dy) < 12) { int iw = (int) Math.sqrt(144 - dy * dy); g.fill(cx - iw, ty + dy, cx + iw + 1, ty + dy + 1, 0xFF11151A); }
            }
            for (int i = 0; i < 26; i++) { // spirale du compresseur scroll
                double a = spin + i * 0.42, d = 1 + i * 0.36;
                g.fill(cx + (int) Math.round(Math.cos(a) * d), ty + (int) Math.round(Math.sin(a) * d), cx + (int) Math.round(Math.cos(a) * d) + 1, ty + (int) Math.round(Math.sin(a) * d) + 1, col);
            }
            // detendeur : deux triangles
            for (int i = 0; i < 10; i++) {
                g.fill(cx - 11 + i, by - 7 + i * 7 / 10, cx - 10 + i, by + 8 - i * 7 / 10, INK);
                g.fill(cx + 10 - i, by - 7 + i * 7 / 10, cx + 11 - i, by + 8 - i * 7 / 10, INK);
            }
            label(g, "COMPRESSOR", Math.round(sp * 100) + "%  " + n1(f(c, "comp")) + " kW", cx, ty - 28, INK);
            label(g, "EXPANSION VALVE", Math.round(xq * 100) + "% vapour after", cx, by + 12, INK);
            label(g, "EVAPORATOR", n1(te) + " °C  " + n1(f(c, "cool")) + " kW", x + 46, y + 26, COLD);
            label(g, "CONDENSER", n1(tc) + " °C  " + n1(f(c, "heat")) + " kW", x + 270, y + 26, HOT);
            point(g, "1", "Vapour", t1, pl, x + 74, ty + 5);
            point(g, "2", "Hot vapour", t2, ph, x + 184, ty + 5);
            point(g, "3", "Liquid", t3, ph, x + 184, by - 28);
            point(g, "4", "Liquid + vapour", te, pl, x + 74, by - 28);
            small(g, "R32", cx - 6, y + 92, INK);
            small(g, n1(flow) + " g/s", cx - smallWidth(n1(flow) + " g/s") / 2, y + 101, DIM);
            if (run && f(c, "cop") > 0.1) { String s = "COP " + n1(f(c, "cop")); small(g, s, cx - smallWidth(s) / 2, y + 110, GOOD); }
            if (f(c, "frost") > 0.02) { String s = "ice " + Math.round(f(c, "frost") * 100) + "%"; small(g, s, x + (rev ? 28 : 291) - smallWidth(s) / 2, y + 124, COLD); }
            // legende
            int ly = y + 182;
            for (int i = 0; i < 60; i++) g.fill(x + 26 + i, ly, x + 27 + i, ly + 5, fluid(5 + i));
            small(g, "cold", x + 8, ly, DIM);
            small(g, "hot", x + 90, ly, DIM);
            g.fill(x + 122, ly, x + 134, ly + 4, INK);
            small(g, "liquid", x + 137, ly, DIM);
            for (int i = 0; i < 3; i++) g.fill(x + 170 + i * 5, ly + 1, x + 172 + i * 5, ly + 3, INK);
            small(g, "vapour", x + 187, ly, DIM);
            small(g, "outside " + n1(f(c, "amb")) + " °C", x + 312 - smallWidth("outside " + n1(f(c, "amb")) + " °C"), ly, DIM);
        }

        void label(GuiGraphicsExtractor g, String a, String b, int cx, int y, int col) {
            small(g, a, cx - smallWidth(a) / 2, y, col);
            small(g, b, cx - smallWidth(b) / 2, y + 7, INK);
        }

        void point(GuiGraphicsExtractor g, String n, String state, double t, double p, int x, int y) {
            g.fill(x, y, x + 7, y + 8, fluid(t));
            small(g, n, x + 2, y + 1, 0xFFFFFFFF);
            small(g, state, x + 10, y + 1, INK);
            small(g, n1(t) + " °C  " + n1(p) + " bar", x, y + 10, fluid(t));
        }

        /** Un tube : le liquide le remplit, la vapeur y passe en bulles separees. 'q' = part de vapeur aux deux bouts. */
        void pipe(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, double ta, double tb, double qa, double qb, int start, boolean run) {
            int len = Math.abs(x1 - x0) + Math.abs(y1 - y0), sx = Integer.signum(x1 - x0), sy = Integer.signum(y1 - y0);
            for (int i = 0; i <= len; i++) {
                double k = i / (double) Math.max(1, len);
                int px = x0 + sx * i, py = y0 + sy * i, col = fluid(ta + (tb - ta) * k);
                double q = qa + (qb - qa) * k;
                int ax = sy != 0 ? 3 : 0, ay = sx != 0 ? 3 : 0;
                g.fill(px - ax, py - ay, px + ax + 1, py + ay + 1, 0xFF59636F);
                g.fill(px - ax * 2 / 3, py - ay * 2 / 3, px + ax * 2 / 3 + 1, py + ay * 2 / 3 + 1, mix(0xFF0D0F13, col, run ? 0.35 : 0.2));
                double phase = Math.floorMod((long) (start + i - drift), 10L);
                boolean full = phase >= 10 * q * 0.72;
                if (full) g.fill(px - ax * 2 / 3, py - ay * 2 / 3, px + ax * 2 / 3 + 1, py + ay * 2 / 3 + 1, run ? col : mix(col, 0xFF0D0F13, 0.45));
            }
        }

        void coil(GuiGraphicsExtractor g, int x, int y0, int y1, int col, boolean run) {
            for (int y = y0 + 2; y < y1 - 1; y += 5) {
                g.fill(x - 12, y, x - 3, y + 2, mix(0xFF59636F, col, run ? 0.5 : 0.1));
                g.fill(x + 4, y, x + 13, y + 2, mix(0xFF59636F, col, run ? 0.5 : 0.1));
            }
        }

        // ---- electricite
        void power(GuiGraphicsExtractor g, int x, int y, List<CompoundTag> rooms, List<CompoundTag> circuits) {
            double comp = 0, of = 0, inf = 0, cool = 0, sto = 0, rack = 0;
            for (CompoundTag c : circuits) { comp += f(c, "comp"); of += f(c, "ofan"); inf += f(c, "ifan"); cool += f(c, c.getBooleanOr("rev", false) ? "heat" : "cool"); }
            for (CompoundTag r : rooms) { sto += f(r, "skw"); rack += f(r, "rkw"); }
            double ac = comp + of + inf, max = Math.max(2, Math.max(ac, Math.max(sto, rack)));
            panel(g, x, y, 319, 92);
            String[] n = { "Compressors", "Outdoor fans", "Indoor fans", "Climate total", "Storage network", "Compute racks" };
            double[] v = { comp, of, inf, ac, sto, rack };
            int[] col = { 0xFFFF9A5A, 0xFFF0B93A, CYAN, COLD, 0xFF9AA4B0, 0xFFB58CFF };
            for (int i = 0; i < 6; i++) {
                int ry = y + 7 + i * 14;
                g.text(font, n[i], x + 8, ry, i == 3 ? 0xFFFFFFFF : INK, false);
                bar(g, x + 100, ry - 1, 110, 9, v[i] / max, col[i]);
                String s = fe(v[i]) + " FE/t";
                g.text(font, s, x + 311 - font.width(s), ry, i == 3 ? 0xFFFFFFFF : INK, false);
            }
            panel(g, x, y + 95, 100, 97);
            small(g, "HEAT MOVED", x + 7, y + 102, DIM);
            scaled(g, n1(cool) + " kW", x + 7, y + 111, COLD, 1.4f);
            small(g, "EFFICIENCY", x + 7, y + 131, DIM);
            scaled(g, ac > 0.2 && cool > 0.2 ? n1(cool / ac) : "--", x + 7, y + 140, GOOD, 1.4f);
            small(g, "kW moved per kW used", x + 7, y + 155, DIM);
            long stored = 0;
            for (CompoundTag c : circuits) for (CompoundTag o : list(c, "out")) stored += o.getLongOr("fe", 0);
            small(g, "OUTDOOR UNIT BUFFER", x + 7, y + 169, DIM);
            g.text(font, UraniumStorage.Ui.fmt(stored) + " FE", x + 7, y + 178, INK, false);
            panel(g, x + 103, y + 95, 216, 97);
            int[] cx = { 109, 186, 224, 268 };
            String[] h = { "ROOM", "HEAT", "CLIMATE", "USES" };
            for (int i = 0; i < 4; i++) small(g, h[i], x + cx[i], y + 102, DIM);
            for (int i = 0; i < Math.min(6, rooms.size()); i++) {
                CompoundTag r = rooms.get(i);
                int ry = y + 113 + i * 13;
                small(g, r.getStringOr("n", ""), x + cx[0], ry, INK);
                small(g, n1(f(r, "heat")) + " kW", x + cx[1], ry, HOT);
                boolean hot = f(r, "warm") > f(r, "cool");
                small(g, (hot ? "+" + n1(f(r, "warm")) : "-" + n1(f(r, "cool"))) + " kW", x + cx[2], ry, hot ? HOT : COLD);
                small(g, fe(f(r, "ac")) + " FE/t", x + cx[3], ry, INK);
            }
        }

        // ---- courbes de temperature (15 minutes)
        void history(GuiGraphicsExtractor g, int mx, int my, int x, int y, List<CompoundTag> rooms) {
            if (rooms.isEmpty()) { none(g, x, y, "No room nearby", "The curves start as soon as a room is found."); return; }
            panel(g, x, y, 319, 192);
            int gx = x + 28, gy = y + 10, gw = 282, gh = 134;
            double lo = 100, hi = 0;
            for (CompoundTag r : rooms) for (int v : r.getIntArray("hist").orElse(new int[0])) { lo = Math.min(lo, v / 10.0); hi = Math.max(hi, v / 10.0); }
            for (CompoundTag r : rooms) if (!Double.isNaN(f(r, "set"))) { lo = Math.min(lo, f(r, "set")); hi = Math.max(hi, f(r, "set")); }
            if (lo > hi) { lo = 15; hi = 30; }
            lo = Math.floor((lo - 1) / 5) * 5;
            hi = Math.max(lo + 10, Math.ceil((hi + 1) / 5) * 5);
            int step = hi - lo > 40 ? 10 : 5;
            g.fill(gx, gy, gx + gw, gy + gh, 0xFF12161B);
            for (double t = lo; t <= hi + 0.01; t += step) {
                int py = gy + gh - (int) Math.round((t - lo) / (hi - lo) * gh);
                g.fill(gx, py, gx + gw, py + 1, 0xFF2A323B);
                String s = Math.round(t) + "°";
                small(g, s, gx - 3 - smallWidth(s), py - 2, DIM);
            }
            for (int m = 0; m <= 15; m += 5) {
                int px = gx + gw - (int) Math.round(m * 12 / (double) HISTORY * gw);
                g.fill(px, gy, px + 1, gy + gh, 0xFF222932);
                String s = m == 0 ? "now" : "-" + m + " min";
                small(g, s, Math.max(gx, px - smallWidth(s)), gy + gh + 4, DIM);
            }
            if (SLOW_AT < hi) {
                int py = gy + gh - (int) Math.round((SLOW_AT - lo) / (hi - lo) * gh);
                for (int i = 0; i < gw; i += 6) g.fill(gx + i, py, gx + i + 3, py + 1, BAD);
                small(g, "servers slow down", gx + 3, py - 7, BAD);
            }
            g.enableScissor(gx, gy, gx + gw, gy + gh);
            for (int i = 0; i < rooms.size(); i++) {
                CompoundTag r = rooms.get(i);
                int[] v = r.getIntArray("hist").orElse(new int[0]);
                int col = SERIES[i % SERIES.length];
                double set = f(r, "set");
                if (i == room && !Double.isNaN(set)) {
                    int py = gy + gh - (int) Math.round((set - lo) / (hi - lo) * gh);
                    for (int k = 0; k < gw; k += 4) g.fill(gx + k, py, gx + k + 2, py + 1, mix(DARK, col, 0.6));
                }
                int pp = -1;
                for (int px = 0; px < gw; px++) {
                    double at = v.length - (gw - 1 - px) / (double) gw * HISTORY - 1;
                    if (at < 0 || v.length == 0) continue;
                    int a = (int) at, b = Math.min(v.length - 1, a + 1);
                    double t = (v[a] + (v[b] - v[a]) * (at - a)) / 10.0;
                    int py = gy + gh - (int) Math.round((t - lo) / (hi - lo) * gh);
                    int from = pp < 0 ? py : Math.min(pp, py), to = pp < 0 ? py : Math.max(pp, py);
                    g.fill(gx + px, from, gx + px + 1, to + (i == room ? 2 : 1), col);
                    pp = py;
                }
            }
            g.disableScissor();
            for (int i = 0; i < Math.min(9, rooms.size()); i++) {
                int bx = x + 8 + i % 3 * 103, by = y + 158 + i / 3 * 11, k = i;
                g.fill(bx, by + 1, bx + 6, by + 5, SERIES[i % SERIES.length]);
                small(g, rooms.get(i).getStringOr("n", "") + "  " + n1(f(rooms.get(i), "t")) + "°", bx + 9, by, i == room ? 0xFFFFFFFF : INK);
                zones.add(new Zone(bx, by - 1, 100, 9, () -> room = k, "Show the set point of this room"));
            }
        }

        // ---- alarmes et pannes d'essai
        void alarms(GuiGraphicsExtractor g, int mx, int my, int x, int y, List<CompoundTag> circuits, List<CompoundTag> alerts, List<CompoundTag> rooms) {
            panel(g, x, y, 319, 84);
            if (alerts.isEmpty()) g.text(font, "No alarm", x + 8, y + 8, GOOD, false);
            for (int i = 0; i < Math.min(7, alerts.size()); i++) {
                CompoundTag a = alerts.get(i);
                int lvl = a.getIntOr("l", 0), ry = y + 7 + i * 11, s = a.getIntOr("s", 0);
                g.fill(x + 7, ry, x + 11, ry + 5, lvl == 2 ? seconds % 1 < 0.6 ? BAD : 0xFF6A2020 : WARN);
                small(g, a.getStringOr("m", ""), x + 15, ry, lvl == 2 ? 0xFFFFB0A8 : INK);
                String t = s < 60 ? s + " s" : s / 60 + " min";
                small(g, t, x + 312 - smallWidth(t), ry, DIM);
            }
            panel(g, x, y + 87, 319, 105);
            small(g, "TEST FAULTS", x + 7, y + 93, DIM);
            boolean random = data.getBooleanOr("random", false);
            button(g, mx, my, x + 199, y + 90, 114, 12, "Random faults: " + (random ? "on" : "off"), random, WARN, "Breakdowns can happen on their own, about once every 2 hours of use", () -> order(RANDOM, 0, 0));
            List<CompoundTag> dev = new ArrayList<>();
            List<Boolean> out = new ArrayList<>();
            for (CompoundTag c : circuits) for (CompoundTag o : list(c, "out")) { dev.add(o); out.add(true); }
            for (CompoundTag r : rooms) for (CompoundTag u : list(r, "units")) { dev.add(u); out.add(false); }
            scroll = Math.max(0, Math.min(scroll, dev.size() - 5));
            if (dev.isEmpty()) small(g, "No climate unit nearby.", x + 7, y + 110, DIM);
            for (int i = 0; i < 5 && i + scroll < dev.size(); i++) {
                CompoundTag d = dev.get(i + scroll);
                boolean o = out.get(i + scroll);
                BlockPos p = BlockPos.of(d.getLongOr("p", 0));
                int ry = y + 105 + i * 17, faults = d.getIntOr("faults", 0), tests = d.getIntOr("tests", 0);
                small(g, o ? "Outdoor" : "Indoor", x + 7, ry + 1, INK);
                small(g, p.getX() + " " + p.getY() + " " + p.getZ(), x + 7, ry + 8, DIM);
                int[] fs = o ? OUTDOOR_FAULTS : INDOOR_FAULTS;
                String[] n = o ? new String[] { "Compressor", "Fan", "R32 leak" } : new String[] { "Fan", "Probe", "Unit", "Comms" };
                int bw = o ? 74 : 55;
                for (int k = 0; k < fs.length; k++) {
                    int q = fs[k];
                    boolean on = (faults & q) != 0;
                    String s = faultName(q, o);
                    s = Character.toUpperCase(s.charAt(0)) + s.substring(1);
                    String tip = !on ? "Trigger: " + s : (tests & q) != 0 ? s + " (test): click to clear" : s + ": repair the unit with " + partName(q);
                    button(g, mx, my, x + 86 + k * (bw + 2), ry, bw, 14, n[k], on, BAD, tip, () -> order(FAULT, p.asLong(), q));
                }
            }
            if (dev.size() > 5) small(g, "scroll", x + 60, y + 93, DIM);
        }

        @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) {
            scroll -= (int) Math.signum(sy);
            return true;
        }
    }
}
