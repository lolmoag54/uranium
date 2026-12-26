package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Portail de sortie a la fin des boss (2026-12-26, demande de Paul : « une animation pour l'apparition d'un portail a la fin des
 * boss principaux »). Code personnalise verrouille.
 *
 *  - open(...) lance l'animation : la lumiere converge (0), une fissure se dessine (CRACK), le voile se dechire (TEAR), le portail
 *    est stable (READY). Entrer dedans ramene chacun a son point de depart apres un court compte a rebours.
 *  - Vaelkor, Donar, Orlogar, Vesper : ouvert par UraniumArenas. Rufus : fin de UraniumRufus. Uriel : UraniumUriel.rewards.
 *  - Rien n'est pose dans le monde : le serveur renvoie l'etat toutes les secondes (joueurs qui arrivent en cours de route compris)
 *    et le client dessine. Un portail qui n'est plus rafraichi se referme tout seul.
 *  - Style : STYLE_* choisit le motif, la couleur est celle du boss.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumBossPortal {
    /** Numero d'effet dans UraniumBosses.Fx : a = cap, b = style, c = age, dur = 1 quand il se ferme. */
    static final int KIND = 30;
    /** Instants de l'animation, en ticks. */
    static final int CRACK = 22, TEAR = 44, READY = 70;
    /** Compte a rebours en entrant ; plus long pour ceux qui etaient deja la a l'ouverture (le temps de ramasser le butin). */
    static final int LEAVE = 41, GRACE = 241;
    static final double WIDE = 1.35, TALL = 1.95;
    static final int STYLE_RUFUS = 4, STYLE_URIEL = 5, STYLE_YLEM = 6; // Horizon Gate : 1,75 fois plus grande, avec son monument (Client.monument). Les autres : 0 a 3 : l'ordre de UraniumArenas.Room

    static double size(int style) { return style == STYLE_YLEM ? 1.75 : 1; }

    static final class Gate {
        final ServerLevel l; final Vec3 at; final float yaw; final int color, style;
        final BooleanSupplier alive; final Consumer<ServerPlayer> exit;
        final Map<UUID, Integer> leaving = new HashMap<>();
        int t;
        String hint = "The way back is open. Step into the portal to leave.";
        Gate(ServerLevel l, Vec3 at, float yaw, int color, int style, BooleanSupplier alive, Consumer<ServerPlayer> exit) { this.l = l; this.at = at; this.yaw = yaw; this.color = color; this.style = style; this.alive = alive; this.exit = exit; }

        void send(int closing) { UraniumBosses.fx(l, KIND, at, yaw, style, t, closing, color); }

        boolean in(ServerPlayer p) {
            Vec3 d = p.position().subtract(at), n = UraniumBosses.dir(yaw);
            return Math.abs(d.x * n.x + d.z * n.z) < 0.8 && Math.abs(d.x * n.z - d.z * n.x) < WIDE * size(style) && Math.abs(d.y) < 3 * size(style);
        }

        /** false : ferme. */
        boolean tick() {
            if (!alive.getAsBoolean()) { send(1); return false; }
            Vec3 c = at.add(0, TALL * size(style), 0);
            if (t % 20 == 0) send(0);
            if (t == 0) {
                UraniumBosses.fx(l, UraniumBosses.IMPLODE, c, 9, 0, 0, TEAR, color);
                UraniumBosses.fx(l, UraniumBosses.CIRCLE, at, 2.6, 0, 0, TEAR, color);
                UraniumBosses.sound(l, at, "block.respawn_anchor.charge", 3, 0.5f);
            }
            if (t == CRACK) {
                UraniumBosses.fx(l, UraniumBosses.SHAKE, at, 0.35, 0, 0, 22, 0);
                UraniumBosses.sound(l, at, "block.glass.break", 3, 0.5f);
                UraniumBosses.sound(l, at, "entity.lightning_bolt.impact", 2, 0.5f);
            }
            if (t >= CRACK && t < TEAR && t % 5 == 0) {
                Vec3 q = c.add(UraniumBosses.dir(l.getRandom().nextFloat() * 360).scale(2.6)).add(0, l.getRandom().nextDouble() * 3 - 1.5, 0);
                UraniumBosses.bolt(l, c, q, 5, color);
            }
            if (t == TEAR) {
                UraniumBosses.fx(l, UraniumBosses.FLASH, at, 0.45, 0, 0, 14, UraniumBosses.PALE);
                UraniumBosses.fx(l, UraniumBosses.SPHERE, c, 0.4, 7, 0, 14, color);
                UraniumBosses.fx(l, UraniumBosses.RING, at, 0.5, 11, 1.6, 18, color);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, at, 0.9, 0, 0, 16, 0);
                UraniumBosses.sound(l, at, "block.end_portal.spawn", 1.4f, 0.8f);
            }
            if (t == READY) {
                UraniumBosses.fx(l, UraniumBosses.RING, at, 0.5, 6, 1, 14, color);
                UraniumBosses.sound(l, at, "block.beacon.activate", 3, 1);
            }
            if (t > READY && t % 90 == 0) UraniumBosses.sound(l, at, "block.portal.ambient", 0.5f, 0.7f);
            for (ServerPlayer p : List.copyOf(l.players())) {
                boolean on = p.isAlive() && !p.isSpectator() && !UraniumCinema.held(p) && in(p);
                if (t < READY) { if (on) leaving.put(p.getUUID(), GRACE); else leaving.remove(p.getUUID()); continue; }
                if ((style == STYLE_YLEM ? t == READY : (t - READY) % 200 == 0) && p.position().distanceTo(at) < 96) UraniumArenas.say(p, hint, ChatFormatting.GREEN);
                if (!on) { leaving.remove(p.getUUID()); continue; }
                int left = leaving.getOrDefault(p.getUUID(), LEAVE) - 1;
                leaving.put(p.getUUID(), left);
                if (left % 20 == 0 && left > 0) UraniumArenas.say(p, "Leaving in " + left / 20 + "... (step out to stay)", ChatFormatting.GREEN);
                if (left > 0) continue;
                leaving.remove(p.getUUID());
                UraniumBosses.fx(l, UraniumBosses.SPHERE, c, 0.3, 2.4, 0, 9, color);
                exit.accept(p);
            }
            t++;
            return true;
        }
    }

    static final List<Gate> GATES = new ArrayList<>();

    /** at : au sol, au milieu du portail ; yaw : la direction qu'il regarde ; alive : il se ferme des que c'est faux. */
    static void open(ServerLevel l, Vec3 at, float yaw, int color, int style, BooleanSupplier alive, Consumer<ServerPlayer> exit) {
        GATES.removeIf(g -> g.l == l && g.at.distanceToSqr(at) < 1);
        GATES.add(new Gate(l, at, yaw, color, style, alive, exit));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post e) {
        if (GATES.isEmpty()) return;
        List<Gate> now = List.copyOf(GATES); // une sortie peut fermer ou ouvrir un portail
        for (Gate g : now) if (GATES.contains(g) && !g.tick()) GATES.remove(g);
    }

    @SubscribeEvent
    public static void onStopped(ServerStoppedEvent e) { GATES.clear(); }

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        static final class Seen { UraniumBosses.Fx f; int born, last, shut = -1; }
        static final Map<Vec3, Seen> SEEN = new HashMap<>();
        static Level where;

        static void accept(UraniumBosses.Fx f) {
            int clock = UraniumBosses.Client.clock;
            Seen s = SEEN.computeIfAbsent(new Vec3(f.x(), f.y(), f.z()), k -> { Seen n = new Seen(); n.born = clock - (int) f.c(); return n; });
            if (f.c() == 0 && clock - s.born > 5) { s.born = clock; s.shut = -1; } // reouvert au meme endroit
            s.f = f;
            s.last = clock;
            if (f.dur() == 1 && s.shut < 0) s.shut = clock;
        }

        @SubscribeEvent
        public static void onTick(ClientTickEvent.Post e) {
            Level l = Minecraft.getInstance().level;
            if (l != where) { where = l; SEEN.clear(); }
            int clock = UraniumBosses.Client.clock;
            for (Iterator<Seen> i = SEEN.values().iterator(); i.hasNext(); ) {
                Seen s = i.next();
                if (s.shut < 0 && clock - s.last > 60) s.shut = clock;
                if (s.shut >= 0 && clock - s.shut > 14) i.remove();
            }
        }

        static int col(int rgb, double a) { return UraniumBosses.Client.col(rgb, a); }
        static int mix(int a, int b, double k) { return UraniumBosses.Client.mix(a, b, k); }
        static double ease(double k) { k = Mth.clamp(k, 0, 1); return 1 - Math.pow(1 - k, 3); }

        /** Le portail a un instant donne : centre, axe horizontal, demi-largeur et demi-hauteur. */
        record Oval(Vec3 c, Vec3 s, Vec3 n, double w, double h, double age, Vec3 cam) {
            Vec3 at(double u, double v) { return c.add(s.scale(u * w)).add(0, v * h, 0); }
            Vec3 rim(double a, double k) { return at(Math.cos(a) * k, Math.sin(a) * k); }
            /** Point vu a travers le portail, a « depth » blocs derriere lui, ramene sur sa surface ; null s'il est cache par le bord. */
            Vec3 deep(double a, double k, double depth) {
                double side = cam.subtract(c).dot(n), sg = side < 0 ? -1 : 1;
                Vec3 p = rim(a, k).subtract(n.scale(depth * sg)), d = p.subtract(cam);
                double q = d.dot(n);
                if (Math.abs(q) < 1e-4) return null;
                Vec3 z = cam.add(d.scale(-side / q)).add(n.scale(0.02 * sg)), r = z.subtract(c);
                double u = r.dot(s) / w, v = r.y / h;
                return u * u + v * v > 0.98 ? null : z;
            }
        }

        static Oval oval(Seen s, double now, Vec3 cam) {
            double age = now - s.born, shut = s.shut < 0 ? 1 : 1 - Mth.clamp((now - s.shut) / 14, 0, 1);
            double tall = ease((age - CRACK) / (TEAR - CRACK)), wide = age < TEAR ? 0.03 * tall : 0.03 + 0.97 * ease((age - TEAR) / (READY - TEAR));
            if (age > TEAR && age < READY) wide *= 1 + 0.12 * Math.sin((age - TEAR) * 0.7) * (READY - age) / (READY - TEAR);
            Vec3 n = UraniumBosses.dir(s.f.a());
            double k = size((int) s.f.b());
            return new Oval(new Vec3(s.f.x(), s.f.y() + TALL * k, s.f.z()), new Vec3(n.z, 0, -n.x), n, Math.max(0.01, k * WIDE * wide * shut * shut), Math.max(0.01, k * TALL * tall * (0.3 + 0.7 * shut)), age, cam);
        }

        @SubscribeEvent
        public static void onGeometry(SubmitCustomGeometryEvent e) {
            if (SEEN.isEmpty()) return;
            Vec3 cam = e.getLevelRenderState().cameraRenderState.pos;
            double now = UraniumBosses.Client.clock + UraniumBosses.Client.part();
            List<Seen> all = new ArrayList<>(SEEN.values());
            // le vide, sombre et presque opaque, puis la lumiere par-dessus
            UraniumShade.put(e.getSubmitNodeCollector(), e.getPoseStack(), RenderTypes.debugQuads(), (pose, vc) -> {
                UraniumBosses.Client.Pen p = new UraniumBosses.Client.Pen(pose, vc, cam);
                for (Seen s : all) {
                    Oval o = oval(s, now, cam);
                    if ((int) s.f.b() == STYLE_YLEM) stones(p, s, o, now);
                    if (o.age < CRACK) continue;
                    int core = col(mix(s.f.color(), 0x000000, 0.94), 0.97), edge = col(mix(s.f.color(), 0x000000, 0.72), 0.9);
                    for (int i = 0; i < 40; i++) {
                        Vec3 a = o.rim(Math.PI * 2 * i / 40, 1), b = o.rim(Math.PI * 2 * (i + 1) / 40, 1);
                        p.v(o.c, core); p.v(a, edge); p.v(b, edge); p.v(o.c, core);
                        p.v(o.c, core); p.v(b, edge); p.v(a, edge); p.v(o.c, core);
                    }
                }
            });
            UraniumShade.put(1, e.getSubmitNodeCollector().order(1), e.getPoseStack(), RenderTypes.dragonRays(), (pose, vc) -> {
                UraniumBosses.Client.Pen p = new UraniumBosses.Client.Pen(pose, vc, cam);
                for (Seen s : all) light(p, s, oval(s, now, cam), now);
            });
        }

        static void light(UraniumBosses.Client.Pen p, Seen s, Oval o, double now) {
            int c = s.f.color(), hot = mix(c, 0xFFFFFF, 0.65);
            Vec3 foot = new Vec3(s.f.x(), s.f.y(), s.f.z());
            double age = o.age, in = Mth.clamp(age / 12, 0, 1), shut = s.shut < 0 ? 1 : 1 - Mth.clamp((now - s.shut) / 14, 0, 1), full = ease((age - TEAR) / (READY - TEAR)) * shut;
            // lueur au sol, des le debut
            UraniumBosses.Client.band(p, foot, 0, 2.6, col(c, 0.5 * in * shut), col(c, 0), 36, 0.05);
            if ((int) s.f.b() == STYLE_YLEM) monument(p, s, o, now, ease(age / READY) * shut, full, c, hot);
            if (age < CRACK) return;
            // tunnel : anneaux qui avancent vers nous, vus a travers le portail
            if (full > 0.02) {
                for (int i = 0; i < 9; i++) {
                    double k = ((i / 9.0) - now * 0.012) % 1;
                    if (k < 0) k += 1;
                    double depth = 0.2 + k * 7, al = full * (1 - k) * 0.75;
                    Vec3 prev = null;
                    for (int j = 0; j <= 30; j++) {
                        double a = Math.PI * 2 * j / 30 + i * 0.4;
                        Vec3 q = o.deep(a, 0.94 + 0.05 * Math.sin(a * 5 + i + now * 0.08), depth);
                        if (prev != null && q != null) p.line(prev, q, 0.05 * (1.2 - k), col(c, al), col(c, al));
                        prev = q;
                    }
                }
                for (int i = 0; i < 70; i++) { // eclats aspires vers le fond
                    double k = (i * 0.618 + now * 0.017) % 1, a = i * 2.399 + now * 0.03 + k * 2.4;
                    Vec3 q = o.deep(a, 0.9 - 0.5 * k, k * 6), z = o.deep(a - 0.22, 0.93 - 0.5 * k, Math.max(0, k * 6 - 0.6));
                    if (q != null && z != null) p.line(z, q, 0.035, col(c, 0), col(hot, full * (1 - k)));
                }
            }
            // bord dechire
            for (int l = 0; l < 3; l++) {
                Vec3 prev = null;
                for (int i = 0; i <= 44; i++) {
                    double a = Math.PI * 2 * i / 44, k = 1 + 0.035 * l + 0.03 * Math.sin(a * 7 + now * (0.21 + 0.06 * l) + l * 2) + 0.018 * Math.sin(a * 17 - now * 0.33);
                    Vec3 q = o.rim(a, k);
                    int cc = col(l == 0 ? hot : c, (l == 0 ? 0.95 : 0.6) * shut);
                    if (prev != null) p.line(prev, q, l == 0 ? 0.06 : 0.13, cc, cc);
                    prev = q;
                }
            }
            if (full > 0.02) motif(p, s, o, now, full, c, hot);
        }

        // -------------------------------------------------------------- Horizon Gate
        /** Pierre dressee i : son pied, dans le monde. Trois de chaque cote, en arc devant et derriere la porte. */
        static Vec3 stone(Seen s, Oval o, int i, double now, double rise) {
            double side = i % 2 == 0 ? -1 : 1, z = (i / 2 - 1) * 5.2, x = side * (6.6 + (i / 2 == 1 ? 1.4 : 0));
            return new Vec3(s.f.x(), s.f.y() - 5 * (1 - rise) + 1.0 + 0.35 * Math.sin(now * 0.05 + i * 1.7), s.f.z()).add(o.s.scale(x)).add(o.n.scale(z));
        }

        /** Six obelisques d'obsidienne sortent du sol et flottent. */
        static void stones(UraniumBosses.Client.Pen p, Seen s, Oval o, double now) {
            double shut = s.shut < 0 ? 1 : 1 - Mth.clamp((now - s.shut) / 14, 0, 1);
            for (int i = 0; i < 6; i++) {
                double rise = ease((o.age - i * 6) / 60) * shut;
                if (rise <= 0.02) continue;
                Vec3 f = stone(s, o, i, now, rise);
                double[] w = {0.12, 0.55, 0.42, 0}, h = {0, 0.9, 4.2, 5.2};
                for (int k = 0; k < 3; k++) for (int q = 0; q < 4; q++) {
                    double a = Math.PI / 2 * q + Math.PI / 4 + now * 0.004, b = a + Math.PI / 2, lit = 0.10 + 0.07 * q;
                    int lo = 0xFF000000 | mix(0x05030A, 0x5A4A86, lit), hi = 0xFF000000 | mix(0x0A0714, 0x8A76C8, lit);
                    p.v(UraniumBosses.Client.polar(f, w[k], a, h[k]), lo); p.v(UraniumBosses.Client.polar(f, w[k], b, h[k]), lo); p.v(UraniumBosses.Client.polar(f, w[k + 1], b, h[k + 1]), hi); p.v(UraniumBosses.Client.polar(f, w[k + 1], a, h[k + 1]), hi);
                }
            }
        }

        /** Tout ce qui entoure la porte : sceau au sol, deux grandes roues, six astres, colonne vers le ciel, rayons, singularite. */
        static void monument(UraniumBosses.Client.Pen p, Seen s, Oval o, double now, double on, double full, int c, int hot) {
            if (on < 0.01) return;
            Vec3 foot = new Vec3(s.f.x(), s.f.y() + 0.02, s.f.z()), up = new Vec3(0, 1, 0);
            // sceau : trois cercles, six rayons aux couleurs des boss, des graduations qui tournent
            for (double r : new double[]{4.4, 8.2, 9.4}) UraniumBosses.Client.band(p, foot, r * on - 0.10, r * on + 0.06, col(c, 0.75 * on), col(hot, 0.75 * on), 64, 0.05);
            UraniumBosses.Client.band(p, foot, 0, 9.4 * on, col(c, 0.20 * on), col(c, 0.03), 48, 0.04);
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI / 3 + now * 0.004;
                int k = UraniumYlem.MASKS[i].color();
                p.line(UraniumBosses.Client.polar(foot, 4.4 * on, a, 0.07), UraniumBosses.Client.polar(foot, 8.2 * on, a, 0.07), 0.16, col(k, 0.85 * on), col(k, 0.35 * on));
                UraniumBosses.Client.band(p, UraniumBosses.Client.polar(foot, 8.8 * on, a, 0), 0, 0.55, col(mix(k, 0xFFFFFF, 0.5), 0.9 * on), col(k, 0.1), 14, 0.08);
                Vec3 f = stone(s, o, i, now, ease((o.age - i * 6) / 60) * (s.shut < 0 ? 1 : on)); // rune sur chaque pierre
                p.line(f.add(0, 1.1, 0), f.add(0, 4.0, 0), 0.62, col(k, 0.22 * on), col(k, 0.10 * on));
                p.line(f.add(0, 5.2, 0), f.add(0, 9.5, 0), 0.10, col(k, 0.7 * on), col(k, 0));
            }
            for (int i = 0; i < 48; i++) { double a = i * Math.PI / 24 - now * 0.007; p.line(UraniumBosses.Client.polar(foot, 8.3 * on, a, 0.06), UraniumBosses.Client.polar(foot, (i % 4 == 0 ? 9.3 : 8.7) * on, a, 0.06), 0.05, col(hot, 0.7 * on), col(c, 0.4 * on)); }
            // deux roues dressees, qui basculent et tournent en sens contraire
            for (int q = 0; q < 2; q++) {
                double R = (6.2 + q * 1.2) * on, tilt = (0.30 + 0.12 * q) * Math.sin(now * 0.013 + q * 2.4), lean = 0.22 * Math.sin(now * 0.009 + q * 1.3), spin = now * 0.012 * (q == 0 ? 1 : -1);
                Vec3 u = o.s.scale(Math.cos(tilt)).add(o.n.scale(Math.sin(tilt))), v = up.scale(Math.cos(lean)).add(o.n.scale(Math.sin(lean)));
                Vec3 prev = null;
                for (int i = 0; i <= 72; i++) {
                    double a = Math.PI * 2 * i / 72 + spin;
                    Vec3 d = u.scale(Math.cos(a)).add(v.scale(Math.sin(a))), z = o.c.add(d.scale(R));
                    if (prev != null && (q == 0 || i % 12 > 1)) { p.line(prev, z, 0.16, col(c, 0.55 * on), col(c, 0.55 * on)); p.line(prev, z, 0.05, col(hot, on), col(hot, on)); }
                    if (i % 3 == 0) p.line(z, o.c.add(d.scale(R * (i % 12 == 0 ? 1.10 : 1.04))), 0.05, col(hot, 0.9 * on), col(c, 0));
                    prev = z;
                }
                if (q == 1) for (int i = 0; i < 6; i++) { // les six astres, avec leur trainee
                    int k = UraniumYlem.MASKS[i].color();
                    for (int j = 0; j < 9; j++) { double a = i * Math.PI / 3 + spin * 2.2 + j * 0.05, b = a + 0.05; p.line(o.c.add(u.scale(Math.cos(a) * R)).add(v.scale(Math.sin(a) * R)), o.c.add(u.scale(Math.cos(b) * R)).add(v.scale(Math.sin(b) * R)), 0.34 * (1 - j / 9.0), col(j == 0 ? mix(k, 0xFFFFFF, 0.8) : k, on * (1 - j / 9.0)), col(k, on * (1 - (j + 1) / 9.0))); }
                }
            }
            // colonne vers le ciel, visible de loin
            Vec3 top = o.c.add(0, 4.4, 0);
            p.line(top, top.add(0, 110 * on, 0), 1.5 * (0.9 + 0.1 * Math.sin(now * 0.2)), col(c, 0.42 * on), col(c, 0));
            p.line(top, top.add(0, 80 * on, 0), 0.42, col(hot, 0.85 * on), col(c, 0));
            if (full < 0.02) return;
            // rayons qui sortent de la porte, des deux cotes
            for (int g = -1; g <= 1; g += 2) for (int i = 0; i < 18; i++) {
                double a = i * Math.PI / 9 + now * 0.006 * g, b = a + 0.10 + 0.05 * Math.sin(now * 0.05 + i), len = 3.6 + 1.6 * Math.sin(i * 2.3 + now * 0.03);
                p.tri(o.rim(a, 0.72), o.rim(b, 0.72), o.rim((a + b) / 2, 1.35).add(o.n.scale(len * g)), col(i % 3 == 0 ? UraniumYlem.MASKS[i / 3].color() : c, 0.26 * full), col(c, 0.26 * full), col(c, 0));
            }
            // la singularite au fond, et son disque
            double r0 = 0.62 * (1 + 0.04 * Math.sin(now * 0.12)), side = o.cam.subtract(o.c).dot(o.n) < 0 ? -1 : 1;
            Vec3 m = o.c.add(o.n.scale(0.05 * side));
            for (int i = 0; i < 48; i++) {
                double a = Math.PI * 2 * i / 48, b = Math.PI * 2 * (i + 1) / 48;
                Vec3 da = o.s.scale(Math.cos(a)).add(0, Math.sin(a), 0), db = o.s.scale(Math.cos(b)).add(0, Math.sin(b), 0);
                p.quad(m.add(da.scale(r0)), m.add(db.scale(r0)), m.add(db.scale(r0 * 1.12)), m.add(da.scale(r0 * 1.12)), col(hot, full), col(hot, full), col(c, 0.6 * full), col(c, 0.6 * full));
                p.quad(m.add(da.scale(r0 * 1.12)), m.add(db.scale(r0 * 1.12)), m.add(db.scale(r0 * 2.2)), m.add(da.scale(r0 * 2.2)), col(c, 0.5 * full), col(c, 0.5 * full), col(c, 0), col(c, 0));
                for (int k = 0; k < 4; k++) { // disque incline, un cote plus clair
                    double x0 = r0 * (1.35 + k * 0.42), x1 = x0 + r0 * 0.36, g0 = (0.55 + 0.45 * Math.cos(a)) * (0.6 + 0.4 * Math.sin(a * 5 - now * 0.35 / (1 + k * 0.4) + k)) * full;
                    p.quad(disk(m, o, x0, a), disk(m, o, x0, b), disk(m, o, x1, b), disk(m, o, x1, a), col(k == 0 ? hot : c, g0), col(k == 0 ? hot : c, g0), col(c, g0 * 0.3), col(c, g0 * 0.3));
                }
            }
        }

        static Vec3 disk(Vec3 m, Oval o, double r, double a) { double x = Math.cos(a) * r, y = Math.sin(a) * r * 0.2; return m.add(o.s.scale(x * 0.95 - y * 0.3)).add(0, y * 0.95 + x * 0.3, 0); }

        /** Le motif propre a chaque boss, autour du bord. */
        static void motif(UraniumBosses.Client.Pen p, Seen s, Oval o, double now, double al, int c, int hot) {
            switch ((int) s.f.b()) {
                case 0 -> { // Vaelkor : le corium coule du bord
                    for (int i = 0; i < 16; i++) {
                        double a = Math.PI * 2 * i / 16 + 0.2, k = (now * 0.02 + i * 0.37) % 1, len = 0.25 + 0.55 * k;
                        Vec3 q = o.rim(a, 1.03);
                        p.line(q, q.add(0, -len, 0), 0.07 * (1.1 - k), col(hot, al * (1 - k)), col(c, 0));
                    }
                }
                case 1 -> { // Donar : trois bobines et des arcs
                    for (int i = 0; i < 3; i++) {
                        Vec3 prev = null;
                        for (int j = 0; j <= 60; j++) {
                            double a = Math.PI * 2 * j / 60, w = a * 14 + now * 0.4 + i * 2.094;
                            Vec3 q = o.rim(a, 1.1 + 0.07 * Math.cos(w)).add(o.n.scale(0.16 * Math.sin(w)));
                            if (prev != null) p.line(prev, q, 0.03, col(i == 0 ? hot : c, al * 0.8), col(i == 0 ? hot : c, al * 0.8));
                            prev = q;
                        }
                    }
                }
                case 2 -> { // Orlogar : un cadran, dont les aiguilles reculent
                    for (int i = 0; i < 12; i++) { double a = Math.PI / 6 * i; p.line(o.rim(a, 1.1), o.rim(a, i % 3 == 0 ? 1.34 : 1.22), i % 3 == 0 ? 0.07 : 0.04, col(hot, al), col(c, al * 0.6)); }
                    for (int side = -1; side <= 1; side += 2) {
                        Vec3 z = o.n.scale(0.05 * side);
                        p.line(o.c.add(z), o.rim(now * 0.05, 0.86).add(z), 0.045, col(hot, al), col(hot, al * 0.7));
                        p.line(o.c.add(z), o.rim(now * 0.05 / 12, 0.55).add(z), 0.07, col(hot, al), col(hot, al * 0.7));
                    }
                }
                case 3 -> { // Vesper : une rose s'ouvre autour du voile
                    for (int r = 0; r < 2; r++) for (int i = 0; i < 9; i++) {
                        double a = Math.PI * 2 * (i + r * 0.5) / 9 + now * 0.006 * (r == 0 ? 1 : -1), open = 1.24 + r * 0.14 + 0.04 * Math.sin(now * 0.06 + i);
                        Vec3 m = o.rim(a, open), l = o.rim(a - 0.3, 1.04), q = o.rim(a + 0.3, 1.04);
                        p.tri(l, m, q, col(c, al * 0.4), col(hot, al * 0.65), col(c, al * 0.4));
                    }
                }
                case STYLE_RUFUS -> { // Rufus : l'eclair bleu des deux hemispheres
                    double beat = Math.pow(Math.max(0, Math.sin(now * 0.11)), 8);
                    for (int i = 0; i < 28; i++) {
                        double a = Math.PI * 2 * i / 28, len = 0.2 + 0.12 * Math.sin(i * 2.7 + now * 0.2) + 0.45 * beat;
                        p.line(o.rim(a, 1.05), o.rim(a, 1.05 + len), 0.06, col(hot, al * (0.5 + 0.5 * beat)), col(c, 0));
                    }
                }
                case STYLE_YLEM -> { // Ylem : six astres en orbite, un par boss
                    for (int i = 0; i < 6; i++) {
                        int k = UraniumYlem.MASKS[i].color(), w = mix(k, 0xFFFFFF, 0.6);
                        Vec3 prev = null;
                        for (int j = 0; j <= 10; j++) {
                            double a = now * 0.035 + i * Math.PI / 3 - j * 0.07;
                            Vec3 q = o.rim(a, 1.17 + 0.04 * Math.sin(now * 0.1 + i));
                            if (prev != null) p.line(prev, q, 0.13 * (1 - j / 11.0), col(j == 1 ? w : k, al * (1 - j / 10.0)), col(k, al * (1 - (j + 1) / 11.0)));
                            prev = q;
                        }
                    }
                }
                default -> { // Uriel : aureole et rayons
                    Vec3 top = o.c.add(0, o.h + 0.55, 0);
                    Vec3 prev = null;
                    for (int i = 0; i <= 32; i++) {
                        double a = Math.PI * 2 * i / 32;
                        Vec3 q = top.add(o.s.scale(Math.cos(a) * 0.75)).add(o.n.scale(Math.sin(a) * 0.75));
                        if (prev != null) p.line(prev, q, 0.06, col(hot, al), col(hot, al));
                        prev = q;
                    }
                    for (int i = 0; i < 14; i++) { double a = Math.PI * (i + 0.5) / 14, len = 0.35 + (i % 2) * 0.3; p.line(o.rim(a, 1.08), o.rim(a, 1.08 + len), 0.05, col(hot, al * 0.9), col(c, 0)); }
                }
            }
        }
    }
}
