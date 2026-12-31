package net.mcreator.uranium;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Cinematiques d'Uriel : camera libre, bandes noires, textes, effets, joueurs figes.
 * La mise en scene (plans, positions, textes, effets) est dans assets/uranium/rig/uriel_cine.json, en coordonnees de l'arene
 * (0,0,0 = centre, y = 0 aux pieds, sud = +z). Accroupi maintenu une seconde = passer.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumCinema {
    // ------------------------------------------------------------------ paquets
    public record Play(String name, int boss, int from, int[] cast, int phase) implements CustomPacketPayload {
        public static final Type<Play> TYPE = new Type<>(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "cinema_play"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Play> CODEC = StreamCodec.of((b, v) -> { b.writeUtf(v.name); b.writeVarInt(v.boss); b.writeVarInt(v.from); b.writeVarIntArray(v.cast); b.writeVarInt(v.phase); }, b -> new Play(b.readUtf(), b.readVarInt(), b.readVarInt(), b.readVarIntArray(), b.readVarInt()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record Skip(boolean on) implements CustomPacketPayload {
        public static final Type<Skip> TYPE = new Type<>(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "cinema_skip"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Skip> CODEC = StreamCodec.of((b, v) -> b.writeBoolean(v.on), b -> new Skip(b.readBoolean()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) {
        e.registrar("cinema1").playToClient(Play.TYPE, Play.CODEC, (p, c) -> c.enqueueWork(() -> Client.start(p)))
                .playToServer(Skip.TYPE, Skip.CODEC, (p, c) -> c.enqueueWork(() -> { if (c.player() instanceof ServerPlayer sp) SKIP.put(sp.getUUID(), sp.level().getGameTime()); }));
    }

    // ------------------------------------------------------------------ serveur
    /** Joueurs figes : jusqu'a quand, et ou. */
    record Hold(long until, Vec3 at, float yaw, boolean floating) {}
    static final Map<UUID, Hold> HELD = new HashMap<>();
    static final Map<UUID, Long> SKIP = new HashMap<>();

    static void play(ServerLevel l, Mob boss, String name, int from, List<ServerPlayer> cast, int phase) {
        int[] ids = cast.stream().mapToInt(Entity::getId).toArray();
        for (ServerPlayer p : l.players()) PacketDistributor.sendToPlayer(p, new Play(name, boss.getId(), from, ids, phase));
    }

    static void stop(ServerLevel l, Mob boss) { for (ServerPlayer p : l.players()) PacketDistributor.sendToPlayer(p, new Play("", boss.getId(), 0, new int[0], 0)); }

    /** Decalage de chaque joueur autour de la marque ecrite dans la mise en scene. */
    static Vec3 spread(int i) { return i == 0 ? Vec3.ZERO : new Vec3((i % 2 == 0 ? 1.5 : -1.5) * ((i + 1) / 2), 0, i / 4 * 1.2); }

    static void hold(ServerPlayer p, Vec3 at, float yaw, int ticks, boolean floating) {
        p.setNoGravity(floating);
        p.setDeltaMovement(Vec3.ZERO);
        p.fallDistance = 0;
        p.stopUsingItem();
        p.stopRiding();
        p.connection.teleport(at.x, at.y, at.z, yaw, 0);
        HELD.put(p.getUUID(), new Hold(p.level().getGameTime() + ticks, at, yaw, floating));
    }

    static void release(ServerPlayer p) { if (HELD.remove(p.getUUID()) != null) { p.setNoGravity(false); p.fallDistance = 0; } }

    static boolean held(Player p) { Hold h = HELD.get(p.getUUID()); return h != null && p.level().getGameTime() <= h.until; }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        Hold h = HELD.get(p.getUUID());
        if (h == null) return;
        if (p.level().getGameTime() > h.until || p.isDeadOrDying()) { release(p); return; }
        p.setDeltaMovement(Vec3.ZERO);
        p.fallDistance = 0;
        if (p.position().distanceToSqr(h.at) > 0.6 && p.tickCount % 4 == 0) p.connection.teleport(h.at.x, h.at.y, h.at.z, h.yaw, 0);
    }

    /** Personne ne prend de degats pendant une cinematique (sauf le jugement lui-meme, inflige par le combat). */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onIncoming(LivingIncomingDamageEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && held(p) && !e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) e.setCanceled(true);
    }

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        // -------------------------------------------------------------- donnees
        record Ref(String bone, Vec3 at) {}
        record Key(double t, Ref pos, Ref look, double fov, double roll) {}
        record Shot(double t0, double t1, List<Key> keys) {}
        record Actor(double t, Ref at, double yaw, double tilt) {}
        static final class Cine {
            String name;
            double len;
            int prop = -1;
            Vec3 mark;
            final List<Shot> shots = new ArrayList<>();
            final List<double[]> tex = new ArrayList<>(), lieu = new ArrayList<>(), fire = new ArrayList<>(), dim = new ArrayList<>(), dawn = new ArrayList<>(), melt = new ArrayList<>(), shake = new ArrayList<>(), invert = new ArrayList<>(), dark = new ArrayList<>(), eyes = new ArrayList<>(), light = new ArrayList<>(), armed = new ArrayList<>(), ember = new ArrayList<>(), steel = new ArrayList<>(), doors = new ArrayList<>();
            String actor;
            final List<Object[]> vis = new ArrayList<>();
            final List<Actor> actors = new ArrayList<>();
            JsonArray fx, veil, text;
        }

        static final Map<String, Cine> CINES = new HashMap<>();
        static final Map<Integer, Long> VIS = new HashMap<>();
        static final Map<String, List<double[]>> HIDE = new HashMap<>();
        static final List<String> KINDS = List.of("intro", "vers2", "vers3", "vers4", "juge1", "juge2", "juge3", "juge4", "fin");

        static long bits(JsonArray a) { long m = 0; for (JsonElement x : a) m |= 1L << x.getAsInt(); return m; }
        static Vec3 vec(JsonArray a) { return new Vec3(a.get(0).getAsDouble(), a.get(1).getAsDouble(), a.get(2).getAsDouble()); }
        static Ref ref(JsonElement e) { JsonArray a = e.getAsJsonArray(); return a.get(0).isJsonPrimitive() && a.get(0).getAsJsonPrimitive().isString() ? new Ref(a.get(0).getAsString(), vec(a.get(1).getAsJsonArray())) : new Ref(null, vec(a)); }
        static void track(JsonObject o, String k, List<double[]> to) {
            if (o.has(k)) for (JsonElement e : o.getAsJsonArray(k)) { JsonArray a = e.getAsJsonArray(); double[] d = new double[a.size()]; for (int i = 0; i < d.length; i++) d[i] = a.get(i).getAsDouble(); to.add(d); }
        }

        static {
            try (InputStreamReader r = new InputStreamReader(UraniumCinema.class.getResourceAsStream("/assets/uranium/rig/uriel_cine.json"), StandardCharsets.UTF_8)) {
                JsonObject o = JsonParser.parseReader(r).getAsJsonObject();
                for (String k : o.keySet()) {
                    if (k.equals("_vis")) { for (var x : o.getAsJsonObject(k).entrySet()) VIS.put(Integer.parseInt(x.getKey()), bits(x.getValue().getAsJsonArray())); continue; }
                    if (k.equals("_cache")) {
                        for (var x : o.getAsJsonObject(k).entrySet()) { List<double[]> l = new ArrayList<>(); for (JsonElement e : x.getValue().getAsJsonArray()) { JsonArray a = e.getAsJsonArray(); l.add(new double[]{a.get(0).getAsDouble(), a.get(1).getAsDouble(), Double.longBitsToDouble(bits(a.get(2).getAsJsonArray()))}); } HIDE.put(x.getKey(), l); }
                        continue;
                    }
                    JsonObject c = o.getAsJsonObject(k);
                    Cine n = new Cine();
                    n.name = k;
                    n.len = c.get("len").getAsDouble();
                    n.mark = vec(c.getAsJsonArray("mark"));
                    if (c.has("prop")) n.prop = c.get("prop").getAsInt();
                    for (JsonElement s : c.getAsJsonArray("shots")) {
                        JsonArray a = s.getAsJsonArray();
                        List<Key> keys = new ArrayList<>();
                        for (JsonElement x : a.get(2).getAsJsonArray()) { JsonArray q = x.getAsJsonArray(); keys.add(new Key(q.get(0).getAsDouble(), ref(q.get(1)), ref(q.get(2)), q.get(3).getAsDouble(), q.size() > 4 ? q.get(4).getAsDouble() : 0)); }
                        n.shots.add(new Shot(a.get(0).getAsDouble(), a.get(1).getAsDouble(), keys));
                    }
                    track(c, "tex", n.tex);
                    track(c, "lieu", n.lieu);
                    track(c, "feu", n.fire);
                    track(c, "dim", n.dim);
                    track(c, "aube", n.dawn);
                    track(c, "fonte", n.melt);
                    track(c, "secousse", n.shake);
                    track(c, "inverse", n.invert);
                    track(c, "noir", n.dark);
                    track(c, "oeil", n.eyes);
                    track(c, "objet", n.armed);
                    track(c, "braise", n.ember);
                    track(c, "lames", n.steel);
                    track(c, "portes", n.doors);
                    if (c.has("acteur")) n.actor = c.get("acteur").getAsString();
                    if (c.has("jlum")) for (JsonElement e : c.getAsJsonArray("jlum")) { JsonArray a = e.getAsJsonArray(), q = a.get(1).getAsJsonArray(); n.light.add(new double[]{a.get(0).getAsDouble(), q.get(0).getAsDouble(), q.get(1).getAsDouble(), q.get(2).getAsDouble()}); }
                    for (JsonElement e : c.getAsJsonArray("vis")) { JsonArray a = e.getAsJsonArray(); n.vis.add(new Object[]{a.get(0).getAsDouble(), a.get(1).isJsonNull() ? null : bits(a.get(1).getAsJsonArray())}); }
                    for (JsonElement e : c.getAsJsonArray("joueur")) {
                        JsonArray a = e.getAsJsonArray();
                        if (a.get(1).isJsonNull()) n.actors.add(new Actor(a.get(0).getAsDouble(), null, 0, 0));
                        else if (a.get(1).isJsonArray()) n.actors.add(new Actor(a.get(0).getAsDouble(), ref(a.get(1)), a.get(2).getAsDouble(), a.get(3).getAsDouble()));
                    }
                    n.fx = c.has("fx") ? c.getAsJsonArray("fx") : new JsonArray();
                    n.veil = c.has("voile") ? c.getAsJsonArray("voile") : new JsonArray();
                    n.text = c.has("texte") ? c.getAsJsonArray("texte") : new JsonArray();
                    CINES.put(k, n);
                }
            } catch (Exception e) { throw new IllegalStateException("uriel_cine.json", e); }
        }

        // -------------------------------------------------------------- etat
        static Cine cur;
        static int startClock, bossId, phase, skipTicks, seenFor;
        static int[] cast = {};
        static boolean mine;
        static CameraType saved;

        static double part() { return UraniumBosses.Client.part(); }
        static double now(double part) { return UraniumBosses.Client.clock - startClock + part; }
        static boolean playing() { return cur != null; }
        static boolean filming() { return cur != null && mine; }
        /** Une des quatre executions (juge1 a juge4). */
        static boolean judging() { return cur != null && cur.name.startsWith("juge"); }
        /** Ouverture des portes de la cathedrale, en degres. */
        static double doors(double t) { return cur == null ? 0 : line(cur.doors, t, 0); }
        static Mob boss() { Minecraft mc = Minecraft.getInstance(); return mc.level != null && mc.level.getEntity(bossId) instanceof Mob m ? m : null; }

        static void start(Play p) {
            Minecraft mc = Minecraft.getInstance();
            Cine c = CINES.get(p.name);
            if (c == null) { finish(); return; }
            cur = c;
            lastCam = null;
            bossId = p.boss;
            phase = p.phase;
            cast = p.cast;
            startClock = UraniumBosses.Client.clock - p.from;
            skipTicks = 0;
            boolean was = mine;
            mine = false;
            for (int i : cast) if (mc.player != null && mc.player.getId() == i) mine = true;
            if (mine && !was) { saved = mc.options.getCameraType(); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); }
            if (!mine && was) restore();
            MEM.clear();
            TIPS.clear();
        }

        static void restore() { if (saved != null) Minecraft.getInstance().options.setCameraType(saved == CameraType.THIRD_PERSON_FRONT ? CameraType.FIRST_PERSON : saved); saved = null; }

        static void finish() {
            if (mine) restore();
            mine = false;
            cur = null;
            MEM.clear();
            TIPS.clear();
        }

        static double step(List<double[]> l, double t, double def) { double v = def; for (double[] d : l) if (t >= d[0]) v = d[1]; return v; }
        static double line(List<double[]> l, double t, double def) {
            if (l.isEmpty()) return def;
            if (t <= l.getFirst()[0]) return l.getFirst()[1];
            for (int i = 1; i < l.size(); i++) if (t <= l.get(i)[0]) return Mth.lerp((t - l.get(i - 1)[0]) / (l.get(i)[0] - l.get(i - 1)[0]), l.get(i - 1)[1], l.get(i)[1]);
            return l.getLast()[1];
        }

        /** Lieu montre maintenant : -1 = celui du combat, 0 = le vide. */
        static int place(double t) { return cur == null ? -1 : (int) step(cur.lieu, t, -1); }

        static Vec3 origin(double t) {
            int p = place(t);
            if (p == 0 && (cur.name.equals("juge2") || cur.name.equals("vers4") && t >= 98)) return UraniumEmpyrean.VOID; // rien autour : vide du jugement, nuit du desert
            if (p <= 0) { p = phase; if (cur != null) for (double[] d : cur.lieu) if (d[0] <= t && d[1] > 0) p = (int) d[1]; }
            return UraniumEmpyrean.origin(p);
        }

        // -------------------------------------------------------------- ce que le rendu du boss demande
        static boolean of(Mob m) { return cur != null && m.getId() == bossId; }
        static String clip(Mob m) { return of(m) ? cur.name : null; }
        static Vec3 place(Mob m) { return of(m) ? origin(now(part())).add(cur.mark) : null; }
        static int look(Mob m, int ph) { if (!of(m)) return ph; int v = (int) step(cur.tex, now(part()), 0); return v == 0 ? phase : v; }
        static float melt(Mob m, float part) { return of(m) ? (float) line(cur.melt, now(part), 0) : 0; }

        /** 1 = l'ange n'est plus que ses lueurs, dans le noir. */
        static float dark(Mob m, float part) { return of(m) ? (float) line(cur.dark, now(part), 0) : 0; }

        /** Force des lueurs du corps quand il est dans le noir. */
        static float ember(Mob m, float part) { return of(m) ? (float) line(cur.ember, now(part), 1) : 1; }

        /** Chaleur des lames, a part du corps ; -1 : comme le reste. */
        static float steel(Mob m, float part) { return of(m) && !cur.steel.isEmpty() ? (float) line(cur.steel, now(part), 1) : -1; }

        /** Les yeux du ciel s'ouvrent l'un apres l'autre. */
        static double sky(int i, double t) {
            if (cur == null || cur.eyes.isEmpty()) return 1;
            for (double[] d : cur.eyes) if (d[1] > i) return UraniumDecor.sm(d[0] + i * 1.4, d[0] + i * 1.4 + 7, t);
            return 0;
        }

        static long groups(Mob m, int ph, String name, double t) {
            long g = VIS.getOrDefault(Mth.clamp(ph, 1, 4), 0L);
            if (of(m)) {
                Object v = null;
                for (Object[] o : cur.vis) if (t >= (Double) o[0]) v = o[1];
                return v == null ? VIS.getOrDefault(phase, 0L) : (Long) v;
            }
            List<double[]> h = HIDE.get(name);
            if (h != null) for (double[] d : h) if (t >= d[0] && t < d[1]) g &= ~Double.doubleToRawLongBits(d[2]);
            return g;
        }

        /** L'epee plantee de l'arrivee reste immobile jusqu'a ce que la main la prenne. */
        static void prop(UraniumRigClient.Body b, UraniumRig.Pose o, double t) {
            if (cur == null || cur.prop < 0 || !b.name.equals(cur.name) || t > cur.prop + 1) return;
            UraniumRig r = b.rig;
            if (HELDPOSE == null) { HELDPOSE = r.pose(); r.sample(b.clip, cur.prop, HELDPOSE); r.fk(HELDPOSE); }
            r.fk(o, r.bone("root"));
            int p = r.bone("prop"), s = r.bone("swR") * 12, k = r.bone("root") * 12;
            float[] A = o.m, G = HELDPOSE.m; // racine sans rotation dans cette scene : prop = garde - deplacement de la racine
            double[] q = quat(G, s);
            for (int i = 0; i < 4; i++) o.q[p * 4 + i] = (float) q[i];
            double[] at = UraniumRigClient.Body.at(G, r.bone("swR"), r.piv[r.bone("swR") * 3], r.piv[r.bone("swR") * 3 + 1], r.piv[r.bone("swR") * 3 + 2]);
            for (int i = 0; i < 3; i++) o.p[p * 3 + i] = (float) (at[i] - r.piv[p * 3 + i] - A[k + i * 4 + 3]);
        }
        static UraniumRig.Pose HELDPOSE;

        static double[] quat(float[] m, int k) {
            org.joml.Quaternionf q = new org.joml.Matrix3f(m[k], m[k + 4], m[k + 8], m[k + 1], m[k + 5], m[k + 9], m[k + 2], m[k + 6], m[k + 10]).getNormalizedRotation(new org.joml.Quaternionf());
            return new double[]{q.x, q.y, q.z, q.w};
        }

        static Vec3 socket(String bone, double ox, double oy, double oz, double t) {
            UraniumRig r = UraniumRig.get();
            UraniumRig.Clip c = r.clips.get(cur.name);
            return r.socket(c, t, r.bone(bone), ox, oy, oz, origin(t).add(cur.mark), 0);
        }

        static Vec3 res(Ref r, double t) { return r.bone == null ? origin(t).add(r.at) : socket(r.bone, 0, 0, 0, t).add(r.at); }

        // -------------------------------------------------------------- camera
        /** Point suivi par la camera : moyenne de sept instants du meme plan, pour que le cadre glisse au lieu de sursauter aux impacts. */
        static Vec3 follow(Ref r, double t, double a, double b) {
            if (r.bone == null) return origin(t).add(r.at);
            Vec3 s = SOFT.get(r.bone);
            if (s == null) {
                s = Vec3.ZERO;
                for (int w = -3; w <= 3; w++) { double u = Mth.clamp(t + w, a, Math.max(a, b - 0.05)); s = s.add(socket(r.bone, 0, 0, 0, u).subtract(origin(u))); }
                s = s.scale(1 / 7.0).add(origin(t));
                SOFT.put(r.bone, s);
            }
            return s.add(r.at);
        }
        static final Map<String, Vec3> SOFT = new HashMap<>();
        static double[] lastCam;
        static double lastCamAt = Double.NaN;

        static double herm(double[] x, double[] T, int i, double u) {
            int n = x.length;
            if (n == 2) { double w = u + (u * u * (3 - 2 * u) - u) * 0.75; return x[0] + (x[1] - x[0]) * w; }
            double d = T[i + 1] - T[i], ma = slope(x, T, i) * d, mb = slope(x, T, i + 1) * d, u2 = u * u, u3 = u2 * u;
            return x[i] * (2 * u3 - 3 * u2 + 1) + ma * (u3 - 2 * u2 + u) + x[i + 1] * (-2 * u3 + 3 * u2) + mb * (u3 - u2);
        }

        static double slope(double[] x, double[] T, int j) {
            int n = x.length;
            return j > 0 && j < n - 1 ? (x[j + 1] - x[j - 1]) / (T[j + 1] - T[j - 1]) : j == 0 ? (x[1] - x[0]) / (T[1] - T[0]) * 0.6 : (x[n - 1] - x[n - 2]) / (T[n - 1] - T[n - 2]) * 0.25;
        }

        /** position (3), cible (3), champ, roulis */
        static double[] camera(double t) {
            if (t == lastCamAt && lastCam != null) return lastCam;
            SOFT.clear();
            Shot s = cur.shots.getFirst();
            for (Shot x : cur.shots) if (x.t0 <= t) s = x;
            int n = s.keys.size(), i = 0;
            double[] T = new double[n];
            double[][] v = new double[8][n];
            for (int k = 0; k < n; k++) {
                Key q = s.keys.get(k);
                T[k] = q.t;
                Vec3 a = follow(q.pos, t, s.t0, s.t1), b = follow(q.look, t, s.t0, s.t1);
                double[] r = {a.x, a.y, a.z, b.x, b.y, b.z, q.fov, q.roll};
                for (int j = 0; j < 8; j++) v[j][k] = r[j];
                if (q.t <= t && k < n - 1) i = k;
            }
            double[] o = new double[8];
            double u = n == 1 ? 0 : Mth.clamp((t - T[i]) / (T[i + 1] - T[i]), 0, 1);
            for (int j = 0; j < 8; j++) o[j] = n == 1 ? v[j][0] : herm(v[j], T, i, u);
            double k = 0;
            for (double[] q : cur.shake) if (t >= q[0] && t < q[0] + q[2]) k = Math.max(k, q[1] * Math.pow(1 - (t - q[0]) / q[2], 1.5));
            k *= UraniumBosses.Client.effects();
            double[] w = {Math.sin(t * 2.9) * k * 0.22, Math.sin(t * 3.7 + 1) * k * 0.22, Math.sin(t * 3.3 + 2) * k * 0.22};
            for (int j = 0; j < 3; j++) { o[j] += w[j]; o[3 + j] += w[j] * 0.6; }
            o[7] += k * 1.6 * Math.sin(t * 2.3);
            lastCamAt = t;
            return lastCam = o;
        }

        static java.lang.reflect.Method setPos, setRot;

        /** Evenement du champ de vision : la camera vient d'etre posee sur le joueur, et rien n'est encore calcule avec elle. */
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void onFov(ViewportEvent.ComputeFov e) {
            if (!filming() || boss() == null) return;
            double[] c = camera(now(e.getPartialTick()));
            double dx = c[3] - c[0], dy = c[4] - c[1], dz = c[5] - c[2];
            float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz)), pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
            try {
                if (setPos == null) {
                    setPos = net.minecraft.client.Camera.class.getDeclaredMethod("setPosition", Vec3.class);
                    setRot = net.minecraft.client.Camera.class.getDeclaredMethod("setRotation", float.class, float.class, float.class);
                    setPos.setAccessible(true);
                    setRot.setAccessible(true);
                }
                setPos.invoke(e.getCamera(), new Vec3(c[0], c[1], c[2]));
                setRot.invoke(e.getCamera(), yaw, pitch, (float) c[7]);
            } catch (ReflectiveOperationException x) { throw new IllegalStateException(x); }
            e.setFOV((float) c[6]);
        }

        // -------------------------------------------------------------- commandes gelees
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void onInput(MovementInputUpdateEvent e) {
            if (!filming() && !stopped()) return;
            skipHeld = UraniumKeys.SKIP.isDown();
            freeze(e.getInput());
        }

        /** Le joueur ne bouge plus (cinematiques, cabine de coulee). */
        static void freeze(net.minecraft.client.player.ClientInput i) {
            i.keyPresses = net.minecraft.world.entity.player.Input.EMPTY;
            try {
                if (MOVE == null) { MOVE = net.minecraft.client.player.ClientInput.class.getDeclaredField("moveVector"); MOVE.setAccessible(true); }
                MOVE.set(i, net.minecraft.world.phys.Vec2.ZERO);
            } catch (ReflectiveOperationException x) { throw new IllegalStateException(x); }
        }
        static java.lang.reflect.Field MOVE;
        /** Arret du temps et compte a rebours (hors cinematique). */
        static int stopUntil = -99, stopFrom = -99, countAt = -99, countDur = 1, countN, countColor;
        static void freeze(int d) { stopFrom = UraniumBosses.Client.clock; stopUntil = stopFrom + d; }
        static void count(int n, int d, int c) { countN = n; countDur = d; countColor = c; countAt = UraniumBosses.Client.clock; }
        static boolean stopped() { return UraniumBosses.Client.clock < stopUntil; }
        static boolean skipHeld;

        @SubscribeEvent
        public static void onClick(InputEvent.InteractionKeyMappingTriggered e) { if (filming() || stopped()) { e.setCanceled(true); e.setSwingHand(false); } }

        @SubscribeEvent
        public static void onTurn(CalculatePlayerTurnEvent e) { if (filming()) e.setMouseSensitivity(-1 / 3.0); }

        @SubscribeEvent
        public static void onTick(ClientTickEvent.Post e) {
            Minecraft mc = Minecraft.getInstance();
            if (cur == null) return;
            if (mc.level == null || mc.player == null) { finish(); return; }
            if (mc.isPaused()) return;
            if (now(0) > cur.len + 30 || !UraniumEmpyrean.in(mc.level)) { finish(); return; }
            if (mine) {
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                if (now(0) > cur.len) { restore(); mine = false; return; }
                if (!judging() && !cur.name.equals("fin")) {
                    if (skipHeld) { if (++skipTicks == 22) net.neoforged.neoforge.client.network.ClientPacketDistributor.sendToServer(new Skip(true)); }
                    else skipTicks = 0;
                }
            }
        }

        // -------------------------------------------------------------- joueurs places par la mise en scene
        static Object[] actor(double t) {
            List<Actor> l = cur.actors;
            int i = 0;
            for (int k = 0; k < l.size(); k++) if (l.get(k).t <= t) i = k;
            Actor a = l.get(i), b = l.get(Math.min(i + 1, l.size() - 1));
            if (a.at == null) return null;
            Vec3 p = res(a.at, t);
            double yaw = a.yaw, tilt = a.tilt, sp = 0;
            if (b != a && b.at != null && (a.at.bone == null) == (b.at.bone == null)) {
                double u = (t - a.t) / (b.t - a.t);
                Vec3 q = res(b.at, t);
                sp = q.distanceTo(p) / (b.t - a.t);
                p = p.lerp(q, u);
                yaw += (b.yaw - yaw) * u;
                tilt += (b.tilt - tilt) * u;
            }
            return new Object[]{p, yaw, tilt, sp};
        }

        @SubscribeEvent
        public static void onLiving(RenderLivingEvent.Pre<?, ?, ?> e) {
            if (cur == null || !(e.getRenderState() instanceof net.minecraft.client.renderer.entity.state.AvatarRenderState s)) return;
            int idx = -1;
            for (int i = 0; i < cast.length; i++) if (cast[i] == s.id) idx = i;
            if (idx >= 0) e.setCanceled(true); // le film dessine lui-meme ses acteurs
        }

        /** Dessine les joueurs du film avec leur jeu d'acteur. */
        static void cast(SubmitCustomGeometryEvent e, Vec3 cam, double t) {
            Minecraft mc = Minecraft.getInstance();
            Object[] a = actor(t);
            if (a == null || cur.actor == null || mc.level == null) return;
            double[] L = {1, 1, 1};
            List<double[]> l = cur.light;
            for (int i = 0; i < l.size(); i++) if (t >= l.get(i)[0] || i == 0) {
                double[] x = l.get(i), y = l.get(Math.min(i + 1, l.size() - 1));
                double u = y == x ? 0 : Mth.clamp((t - x[0]) / (y[0] - x[0]), 0, 1);
                for (int j = 0; j < 3; j++) L[j] = Mth.lerp(u, x[j + 1], y[j + 1]);
            }
            int tint = 0xFF000000 | (int) (Math.min(1, L[0]) * 255) << 16 | (int) (Math.min(1, L[1]) * 255) << 8 | (int) (Math.min(1, L[2]) * 255);
            for (int i = 0; i < cast.length; i++) if (mc.level.getEntity(cast[i]) instanceof net.minecraft.client.player.AbstractClientPlayer p && !p.isSpectator())
                UraniumActor.draw(e, cam, p, cur.actor, Math.max(0, t - i * 1.5), ((Vec3) a[0]).add(spread(i)), ((Double) a[1]).floatValue(), tint, step(cur.armed, t, 1) > 0.5);
        }

        // -------------------------------------------------------------- interface
        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void onLayer(RenderGuiLayerEvent.Pre e) { if (filming() && !e.getName().getNamespace().equals(UraniumBosses.MODID)) e.setCanceled(true); }

        @SubscribeEvent
        public static void layers(RegisterGuiLayersEvent e) { e.registerAboveAll(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "cinema"), Client::hud); }

        static int rgb(String s) { return Integer.parseInt(s, 16); }
        static double wideAt = -99;

        static void hud(GuiGraphicsExtractor g, DeltaTracker dt) {
            int w = g.guiWidth(), h = g.guiHeight();
            double c = UraniumBosses.Client.clock + part();
            if (!filming()) {
                double s = c - stopFrom, left = stopUntil - c;
                if (left > 0) {
                    if (s < 2.5) g.fill(net.minecraft.client.renderer.RenderPipelines.GUI_INVERT, 0, 0, w, h, 0xFFFFFFFF);
                    int a = (int) (Math.min(1, left / 5) * 120);
                    g.fill(0, 0, w, h, a << 24 | 0x2A2438);
                    g.fillGradient(0, 0, w, h / 3, a << 24 | 0x0A0614, 0);
                    g.fillGradient(0, h * 2 / 3, w, h, 0, a << 24 | 0x0A0614);
                }
                double q = (c - countAt) / countDur;
                if (q >= 0 && q < 1) spaced(g, Minecraft.getInstance().font, countN < 0 ? "INTERRUPTED" : countN == 0 ? "ZERO" : String.valueOf(countN), w / 2.0, h * 0.30, h * 0.0058 * (countN < 0 ? 1.6 : 3.2 - q * 0.5), 1.5, countColor, Math.min(1, (1 - q) * 1.6), w);
                return;
            }
            double t = now(part());
            for (double[] d : cur.invert) if (t >= d[0] && t < d[1]) g.fill(net.minecraft.client.renderer.RenderPipelines.GUI_INVERT, 0, 0, w, h, 0xFFFFFFFF);
            for (JsonElement x : cur.veil) {
                JsonArray f = x.getAsJsonArray();
                double t0 = f.get(0).getAsDouble(), t1 = f.get(1).getAsDouble();
                if (t < t0 || t >= t1) continue;
                int a = (int) (Mth.lerp((t - t0) / (t1 - t0), f.get(3).getAsDouble(), f.get(4).getAsDouble()) * 255);
                if (a > 2) g.fill(0, 0, w, h, a << 24 | rgb(f.get(2).getAsString()));
            }
            int b = (int) (h * 0.11 * Math.min(1, Math.min(t / 8 + 0.35, (cur.len - t) / 8)));
            if (b > 0) { g.fill(0, 0, w, b, 0xFF000000); g.fill(0, h - b, w, h, 0xFF000000); }
            Font f = Minecraft.getInstance().font;
            for (JsonElement x : cur.text) {
                JsonArray q = x.getAsJsonArray();
                double t0 = q.get(0).getAsDouble(), t1 = q.get(1).getAsDouble(), size = q.get(3).getAsDouble();
                if (t < t0 || t >= t1) continue;
                double al = Math.min(1, (t - t0) / (size > 1.4 ? 7 : 5)) * Math.min(1, (t1 - t) / 6 + (t1 >= cur.len - 1 ? 0 : 0.0));
                if (cur.name.equals("vers4") && t1 < 200) al = Math.min(1, (t - t0) / 3); // la date ne s'efface pas : elle bascule
                if (q.size() > 7) { // bandeau sombre : le titre reste lisible devant le feu
                    int c0 = (int) (al * q.get(7).getAsDouble() * 255) << 24, m = (int) (h * q.get(4).getAsDouble() - size * h * 0.0203), d = (int) (h * 0.16);
                    g.fillGradient(0, m - d, w, m, 0, c0);
                    g.fillGradient(0, m, w, Math.min(h - b, m + d), c0, 0);
                }
                spaced(g, f, q.get(2).getAsString(), w * (q.size() > 6 ? q.get(6).getAsDouble() : 0.5), h * q.get(4).getAsDouble(), size * h * 0.0058, size > 1.4 ? 2.2 : 0.6, rgb(q.get(5).getAsString()), al, w);
            }
            if (!judging() && !cur.name.equals("fin") && (t < 70 || skipTicks > 0)) {
                String s = "Hold " + UraniumKeys.SKIP.shown() + " to skip";
                int x = w - f.width(s) - 8, y = h - b / 2 - 4;
                g.text(f, s, x, y, 0x80FFFFFF, false);
                if (skipTicks > 0) g.fill(x, y + 10, x + (int) (f.width(s) * Math.min(1, skipTicks / 22.0)), y + 11, 0xFFFFE0A0);
            }
        }

        static void spaced(GuiGraphicsExtractor g, Font f, String s, double cx, double cy, double sc, double gap, int color, double al, int w) {
            int a = (int) (Mth.clamp(al, 0, 1) * 255);
            if (a < 6) return;
            double tot = 0;
            for (int i = 0; i < s.length(); i++) tot += f.width(s.substring(i, i + 1)) + (i < s.length() - 1 ? gap : 0);
            sc = Math.min(sc, (w - 24) / tot);
            g.pose().pushMatrix();
            g.pose().translate((float) (cx - tot * sc / 2), (float) (cy - 7 * sc));
            g.pose().scale((float) sc, (float) sc);
            double x = 0;
            for (int i = 0; i < s.length(); i++) {
                String c = s.substring(i, i + 1);
                g.pose().pushMatrix();
                g.pose().translate((float) x, 0);
                g.text(f, c, 0, 0, a << 24 | color, true);
                g.pose().popMatrix();
                x += f.width(c) + gap;
            }
            g.pose().popMatrix();
        }

        // -------------------------------------------------------------- effets (memes formules que l'apercu hors ligne)
        static final Map<Integer, Vec3> MEM = new HashMap<>();

        /** Dessin de quads colores, coordonnees du monde. */
        record Ink(PoseStack.Pose pose, VertexConsumer vc, Vec3 cam) {
            void v(double x, double y, double z, int c) { vc.addVertex(pose, (float) (x - cam.x), (float) (y - cam.y), (float) (z - cam.z)).setColor(c); }
            void quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, int ca, int cb, int cc, int cd) { v(a.x, a.y, a.z, ca); v(b.x, b.y, b.z, cb); v(c.x, c.y, c.z, cc); v(d.x, d.y, d.z, cd); }
        }

        static double rnd(int i, int k) { return UraniumEmpyrean.hash(i * 7 + k * 131 + 5, k * 17 + i, 3); }
        static int argb(int rgb, double a) { return (int) (Mth.clamp(a, 0, 1) * 255) << 24 | rgb & 0xFFFFFF; }
        static int shade(int rgb, double k) { return 0xFF000000 | (int) ((rgb >> 16 & 255) * k) << 16 | (int) ((rgb >> 8 & 255) * k) << 8 | (int) ((rgb & 255) * k); }

        /** Halo additif face a la camera. */
        static void disc(Ink p, Vec3 c, double r, int rgb, double k, int n) {
            Vec3 f = c.subtract(p.cam).normalize(), rt = f.cross(Math.abs(f.y) > 0.98 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0)).normalize(), up = rt.cross(f);
            double[] rg = {0, 0.18, 0.4, 0.7, 1};
            for (int i = 0; i < n; i++) {
                double a0 = Math.PI * 2 * i / n, a1 = Math.PI * 2 * (i + 1) / n;
                Vec3 d0 = rt.scale(Math.cos(a0) * r).add(up.scale(Math.sin(a0) * r)), d1 = rt.scale(Math.cos(a1) * r).add(up.scale(Math.sin(a1) * r));
                for (int j = 0; j < 4; j++) {
                    int c0 = argb(rgb, k * Math.pow(1 - rg[j], 2)), c1 = argb(rgb, k * Math.pow(1 - rg[j + 1], 2));
                    p.quad(c.add(d0.scale(rg[j])), c.add(d1.scale(rg[j])), c.add(d1.scale(rg[j + 1])), c.add(d0.scale(rg[j + 1])), c0, c0, c1, c1);
                }
            }
        }

        static void cone(Ink p, Vec3 a, Vec3 b, double r0, double r1, int rgb, double k0, double k1, int n) {
            Vec3 d = b.subtract(a).normalize(), x = d.cross(new Vec3(0, 0, 1));
            x = x.length() > 0.05 ? x.normalize() : new Vec3(1, 0, 0);
            Vec3 z = d.cross(x);
            for (int i = 0; i < n; i++) {
                double t0 = Math.PI * 2 * i / n, t1 = Math.PI * 2 * (i + 1) / n;
                Vec3 c0 = x.scale(Math.cos(t0)).add(z.scale(Math.sin(t0))), c1 = x.scale(Math.cos(t1)).add(z.scale(Math.sin(t1)));
                p.quad(a.add(c0.scale(r0)), a.add(c1.scale(r0)), b.add(c1.scale(r1)), b.add(c0.scale(r1)), argb(rgb, k0), argb(rgb, k0), argb(rgb, k1), argb(rgb, k1));
            }
        }

        static void feather(Ink p, Vec3 c, org.joml.Quaternionf q, double z, int rgb) {
            org.joml.Vector3f u = q.transform(new org.joml.Vector3f(1, 0, 0)), n = q.transform(new org.joml.Vector3f(0, 1, 0)), v = q.transform(new org.joml.Vector3f(0, 0, 1));
            Vec3 U = new Vec3(u.x, u.y, u.z).scale(z * 2.4), V = new Vec3(v.x, v.y, v.z).scale(z * 1.5);
            int cl = shade(rgb, 0.72 + 0.28 * Math.abs(n.y));
            p.quad(c.subtract(U.scale(0.5)).subtract(V.scale(0.13)), c.add(U.scale(0.5)).subtract(V.scale(0.02)), c.add(U.scale(0.5)).add(V.scale(0.02)), c.subtract(U.scale(0.5)).add(V.scale(0.13)), cl, cl, cl, cl);
        }

        static org.joml.Quaternionf eul(double pitch, double yaw, double roll) { return new org.joml.Quaternionf().rotateY((float) Math.toRadians(yaw)).rotateX((float) Math.toRadians(pitch)).rotateZ((float) Math.toRadians(roll)); }

        static void light(Ink p, double t) {
            for (int fi = 0; fi < cur.fx.size(); fi++) {
                JsonArray f = cur.fx.get(fi).getAsJsonArray();
                String k = f.get(0).getAsString();
                double t0 = f.get(1).getAsDouble();
                switch (k) {
                    case "rayon" -> {
                        double t1 = f.get(2).getAsDouble();
                        if (t < t0 || t >= t1) break;
                        double e = Math.min(1, Math.min((t - t0) / 14, (t1 - t) / 14)), r0 = f.get(4).getAsDouble(), r1 = f.get(5).getAsDouble(), h = f.get(6).getAsDouble(), a = f.get(8).getAsDouble() * e;
                        Vec3 b = origin(t).add(vec(f.get(3).getAsJsonArray()));
                        double[][] w = {{1, 0.5}, {0.62, 0.5}, {0.3, 0.6}};
                        for (double[] q : w) cone(p, b, b.add(0, h, 0), r0 * q[0], r1 * q[0], rgb(f.get(7).getAsString()), a * q[1], a * q[1] * 0.25, 20);
                    }
                    case "halo" -> {
                        double t1 = f.get(2).getAsDouble();
                        if (t < t0 || t >= t1) break;
                        JsonArray o = f.get(4).getAsJsonArray();
                        disc(p, f.get(3).isJsonNull() ? origin(t).add(vec(o)) : socket(f.get(3).getAsString(), o.get(0).getAsDouble(), o.get(1).getAsDouble(), o.get(2).getAsDouble(), t), f.get(5).getAsDouble(), rgb(f.get(6).getAsString()), f.get(7).getAsDouble() * Math.min(1, Math.min((t - t0) / 5, (t1 - t) / 6)), 24);
                    }
                    case "onde" -> {
                        double d = f.get(4).getAsDouble();
                        if (t < t0 || t >= t0 + d) break;
                        double u = (t - t0) / d, r = f.get(3).getAsDouble() * (1 - Math.pow(1 - u, 2.2));
                        Vec3 c = origin(t).add(vec(f.get(2).getAsJsonArray()));
                        int cl = rgb(f.get(5).getAsString());
                        for (int i = 0; i < 48; i++) {
                            double a0 = Math.PI * 2 * i / 48, a1 = Math.PI * 2 * (i + 1) / 48, a = Math.pow(1 - u, 1.3) * Mth.clamp((p.cam.distanceTo(at(c, (a0 + a1) / 2, r, 0.3)) - 1) / 4, 0, 1); // efface tout pres de la camera
                            p.quad(at(c, a0, r * 0.80, 0.02), at(c, a1, r * 0.80, 0.02), at(c, a1, r, 0.02), at(c, a0, r, 0.02), argb(cl, 0), argb(cl, 0), argb(cl, a), argb(cl, a));
                            p.quad(at(c, a0, r, 0), at(c, a1, r, 0), at(c, a1, r * 1.05, 0.55 * (1 - u) + 0.1), at(c, a0, r * 1.05, 0.55 * (1 - u) + 0.1), argb(cl, a * 0.28), argb(cl, a * 0.28), argb(cl, 0), argb(cl, 0));
                        }
                    }
                    case "epees" -> {
                        double t1 = f.get(2).getAsDouble(), r = f.get(5).getAsDouble();
                        if (t < t0 || t >= t1) break;
                        Vec3 c = origin(t).add(vec(f.get(3).getAsJsonArray()));
                        int n = f.get(4).getAsInt();
                        for (int i = 0; i < n; i++) { double[] s = sword(i, n, t, t0, t1, r); if (s != null) disc(p, c.add(new Vec3(s[0], s[1], s[2]).scale(s[3] + 2.2)), 1.0 * s[4], 0xFFB050, 0.30, 8); }
                    }
                    case "croix" -> {
                        double t1 = f.get(2).getAsDouble(), r = f.get(4).getAsDouble();
                        if (t < t0 || t >= t1) break;
                        double u = (t - t0) / (t1 - t0), a = Math.pow(1 - u, 1.6), L = r * Math.min(1, (t - t0) / 4 + 0.2);
                        Vec3 c = res(ref(f.get(3)), t);
                        int cl = rgb(f.get(5).getAsString());
                        disc(p, c, r * 0.55 * (0.4 + 0.6 * Math.min(1, (t - t0) / 5)), cl, a, 24);
                        Vec3 fw = c.subtract(p.cam).normalize(), rt = fw.cross(new Vec3(0, 1, 0)).normalize(), up = rt.cross(fw);
                        Vec3[] D = {up, up.scale(-1), rt, rt.scale(-1)};
                        for (int i = 0; i < 4; i++) {
                            Vec3 n = D[i].cross(fw).normalize().scale(0.9 * a + 0.1), e = c.add(D[i].scale(L * (i < 2 ? 1.3 : 0.85)));
                            for (int s = -1; s <= 1; s += 2) p.quad(c.add(n.scale(s)), c, e, e, argb(cl, a), argb(0xFFFFFF, a), argb(cl, 0), argb(cl, 0));
                        }
                    }
                    case "orbe" -> {
                        if (t < t0 || t >= f.get(2).getAsDouble()) break;
                        Vec3 o = orb(t);
                        double e = Math.min(1, (t - t0) / 20) * (1 - 0.35 * UraniumDecor.sm(292, 326, t));
                        disc(p, o, 1.9 * e, 0xFFD890, 0.8, 24);
                        disc(p, o, 0.5 * e, 0xFFFFFF, 1, 16);
                    }
                    case "sillon" -> groove(p, t, t0, f.get(2).getAsDouble(), f.get(3).getAsString());
                    case "pas" -> footprint(p, t - t0, t0, f.get(2).getAsString());
                    default -> { }
                }
            }
        }

        // ---- la marche de Trinity : la pointe raye le verre, le pied le fait fondre
        static final Map<Long, Vec3> TIPS = new HashMap<>();
        /** Un point du squelette a un autre instant du film, garde en memoire (quart de tic). */
        static Vec3 tip(String bone, double oz, double t) {
            long q = Math.round(t * 4);
            return TIPS.computeIfAbsent((long) UraniumRig.get().bone(bone) << 40 | (long) oz << 32 | q, k -> socket(bone, 0, 0, oz, q / 4.0));
        }

        static final double[][] HOT = {{0, 0, 0, 0}, {0.18, 0x4A, 0x0A, 0x02}, {0.42, 0xC8, 0x34, 0x0A}, {0.66, 0xFF, 0x8A, 0x24}, {0.86, 0xFF, 0xD0, 0x68}, {1, 0xFF, 0xF6, 0xD0}};
        static int heat(double h) {
            h = Mth.clamp(h, 0, 1);
            int i = 1;
            while (i < HOT.length - 1 && h > HOT[i][0]) i++;
            double u = (h - HOT[i - 1][0]) / (HOT[i][0] - HOT[i - 1][0]);
            return (int) Mth.lerp(u, HOT[i - 1][1], HOT[i][1]) << 16 | (int) Mth.lerp(u, HOT[i - 1][2], HOT[i][2]) << 8 | (int) Mth.lerp(u, HOT[i - 1][3], HOT[i][3]);
        }

        static void groove(Ink p, double t, double t0, double t1, String bone) {
            if (t < t0 || t > t1 + 100) return;
            double te = Math.min(t, t1), fl = origin(t).y, ta = 0;
            Vec3 a = null;
            for (int i = (int) Math.max(0, Math.ceil(t - 96 - t0)), n = (int) (te - t0); i <= n + 1; i++) {
                double tc = i <= n ? t0 + i : te;
                Vec3 c = tip(bone, 87, tc);
                c = new Vec3(c.x, fl + 0.035, c.z);
                if (a != null) {
                    double dx = c.x - a.x, dz = c.z - a.z, L = Math.hypot(dx, dz);
                    if (L > 1e-4 && L < 1.2) {
                        int ca = heat(Math.exp(-(t - ta) / 30)), cc = heat(Math.exp(-(t - tc) / 30));
                        for (int k = 0; k < 4; k++) {
                            double w = (k < 2 ? 0.085 : 0.34) * (k % 2 == 0 ? 1 : -1), in = k < 2 ? 1 : 0.30, out = k < 2 ? 0.6 : 0;
                            Vec3 s = new Vec3(dz / L * w, 0, -dx / L * w);
                            p.quad(a, c, c.add(s), a.add(s), argb(ca, in), argb(cc, in), argb(cc, out), argb(ca, out));
                        }
                    }
                }
                a = c;
                ta = tc;
            }
            for (int tk = Math.max((int) t0, (int) t - 16); tk <= (int) te; tk++) for (int i = 0; i < 7; i++) {
                int j = tk * 7 + i;
                double u = t - tk - rnd(j, 1), L = 6 + 10 * rnd(j, 2);
                if (u < 0 || u >= L) continue;
                Vec3 o = tip(bone, 87, Math.min(t1, tk + 0.5)), v = new Vec3((rnd(j, 3) - 0.5) * 0.20, 0.06 + 0.24 * Math.pow(rnd(j, 4), 1.5), -0.03 - 0.20 * rnd(j, 5)), x = spark(o, v, Math.max(0, u - 1.3), fl), y = spark(o, v, u, fl);
                Vec3 n = y.subtract(x).cross(x.add(y).scale(0.5).subtract(p.cam));
                if (n.lengthSqr() < 1e-12) continue;
                n = n.normalize().scale(0.012 + 0.02 * rnd(j, 6));
                double k = 1 - u / L;
                int cl = heat(0.55 + 0.45 * k);
                p.quad(x.subtract(n), x.add(n), y.add(n), y.subtract(n), argb(cl, 0), argb(cl, 0), argb(cl, k), argb(cl, k));
            }
            if (t <= t1) disc(p, tip(bone, 85, t), 0.75 + 0.15 * Math.sin(t * 2.7), 0xFF9238, 0.55 + 0.15 * Math.sin(t * 3.9 + 1), 12);
        }

        static Vec3 spark(Vec3 o, Vec3 v, double u, double floor) { return new Vec3(o.x + v.x * u, Math.max(floor + 0.03, floor + 0.05 + v.y * u - 0.013 * u * u), o.z + v.z * u); }

        static void footprint(Ink p, double u, double t0, String bone) {
            if (u < 0 || u >= 80) return;
            Vec3 f = tip(bone, 0, t0 + 1), c = new Vec3(f.x, origin(t0).y + 0.03, f.z + 0.16);
            double h = Math.exp(-u / 26) * Math.min(1, u / 1.5 + 0.3);
            int in = argb(heat(h * 0.72), 0.9), rim = argb(heat(h), 0.9);
            for (int k = 0; k < 10; k++) {
                double a0 = Math.PI * 2 * k / 10, a1 = Math.PI * 2 * (k + 1) / 10;
                p.quad(c, c, sole(c, a1, 0.8), sole(c, a0, 0.8), in, in, rim, rim);
                p.quad(sole(c, a0, 0.8), sole(c, a1, 0.8), sole(c, a1, 1.9), sole(c, a0, 1.9), rim, rim, 0, 0);
            }
            if (u >= 11) return;
            double r = 2.6 * (1 - Math.pow(1 - u / 11, 2.2)), al = Math.pow(1 - u / 11, 1.4) * 0.8;
            for (int k = 0; k < 20; k++) {
                double a0 = Math.PI * 2 * k / 20, a1 = Math.PI * 2 * (k + 1) / 20;
                p.quad(at(c, a0, r * 0.7, 0), at(c, a1, r * 0.7, 0), at(c, a1, r, 0), at(c, a0, r, 0), argb(0xFFB060, 0), argb(0xFFB060, 0), argb(0xFFB060, al), argb(0xFFB060, al));
            }
        }
        static Vec3 sole(Vec3 c, double a, double k) { return c.add(Math.cos(a) * 0.36 * k, 0, Math.sin(a) * 0.74 * k); }

        static Vec3 at(Vec3 c, double a, double r, double y) { return new Vec3(c.x + Math.cos(a) * r, c.y + y, c.z + Math.sin(a) * r); }
        /** La derniere lumiere : entre les mains de l'ange, puis dans celles du joueur. */
        static Vec3 orb(double t) {
            double u = UraniumDecor.sm(292, 326, t), q = Math.min(t, 326);
            Vec3 a = socket("haR", 0, 0, 0, q).lerp(socket("haL", 0, 0, 0, q), 0.5).add(0, 0.55, 0.25);
            Object[] j = u > 0 ? actor(t) : null;
            if (j != null) a = a.lerp(UraniumActor.hands(cur.actor, t, (Vec3) j[0], ((Double) j[1]).floatValue()).add(0, 0.26, 0), u);
            return a.add(0, 0.05 * Math.sin(t * 0.12) + 0.9 * u * (1 - u), 0);
        }

        /** direction, distance, taille d'une des epees qui entourent le condamne. */
        static double[] sword(int i, int n, double t, double t0, double t1, double r) {
            double u = t - (t0 + i * (t1 - t0 - 26) / n);
            if (u < 0) return null;
            double y = 1 - 2 * (i + 0.5) / n, a = i * 2.39996, s = Math.sqrt(1 - y * y), e = Math.min(1, u / 6), d = r + 2.2 * (1 - e) * (1 - e) + 0.105 * Math.sin(t * 0.09 + i);
            if (t > t1 - 3) d = r * (t1 - t) / 3;
            return new double[]{Math.cos(a) * s, y, Math.sin(a) * s, d, e};
        }

        static void paint(Ink p, double t) {
            for (int fi = 0; fi < cur.fx.size(); fi++) {
                JsonArray f = cur.fx.get(fi).getAsJsonArray();
                String k = f.get(0).getAsString();
                double t0 = f.get(1).getAsDouble();
                if (k.equals("eclats")) {
                    double u = t - t0;
                    if (u < 0 || u >= 46) continue;
                    Vec3 o = MEM.get(fi);
                    if (o == null) { Vec3 q = vec(f.get(3).getAsJsonArray()); MEM.put(fi, o = f.get(2).isJsonNull() ? origin(t).add(q) : socket(f.get(2).getAsString(), q.x, q.y, q.z, t0)); }
                    double v = f.get(5).getAsDouble(), floor = origin(t).y + 0.06;
                    String m = f.get(6).getAsString();
                    int[] c = m.equals("porc") ? new int[]{0xF4EFE8, 0xE8B64A} : m.equals("or") ? new int[]{0xFFD873, 0xFFF3C4} : new int[]{0xFFFFFF, 0xE8DCEA};
                    for (int i = 0; i < f.get(4).getAsInt(); i++) {
                        double a = rnd(i, 0) * 6.283, e = (rnd(i, 1) - 0.25) * 1.9, sp = v * (0.35 + 0.9 * rnd(i, 2)) * (1 - Math.pow(0.955, u)) / 0.045;
                        Vec3 q = o.add(Math.cos(a) * Math.cos(e) * sp, Math.sin(e) * sp - 0.011 * u * u, Math.sin(a) * Math.cos(e) * sp);
                        if (q.y < floor) q = new Vec3(q.x, floor, q.z);
                        double w = (0.10 + 0.22 * rnd(i, 3)) * (1 - Math.max(0, u - 32) / 14);
                        org.joml.Quaternionf r = eul(rnd(i, 4) * 360 + u * (9 + 20 * rnd(i, 5)), rnd(i, 6) * 360 + u * 13, 0);
                        org.joml.Vector3f nn = r.transform(new org.joml.Vector3f(0, 0, 1));
                        int cl = shade(c[rnd(i, 7) < 0.3 ? 1 : 0], 0.65 + 0.35 * Math.abs(nn.y));
                        float[][] s = {{-0.6f, -0.5f}, {0.5f, -0.6f}, {0.7f, 0.3f}, {-0.3f, 0.8f}};
                        Vec3[] z = new Vec3[4];
                        for (int j = 0; j < 4; j++) { org.joml.Vector3f h = r.transform(new org.joml.Vector3f(s[j][0], s[j][1], 0)); z[j] = q.add(h.x * w, h.y * w, h.z * w); }
                        p.quad(z[0], z[1], z[2], z[3], cl, cl, cl, cl);
                    }
                } else if (k.equals("plumes")) {
                    double t1 = f.get(2).getAsDouble(), r = f.get(4).getAsDouble();
                    if (t < t0 || t > t1 + 30) continue;
                    feathers(p, origin(t).add(vec(f.get(3).getAsJsonArray())), r, rgb(f.get(5).getAsString()), t, t0, t1);
                } else if (k.equals("envol")) {
                    double t1 = f.get(2).getAsDouble();
                    if (t < t0 || t > t1 + 20) continue;
                    Vec3 c = origin(t).add(vec(f.get(3).getAsJsonArray()));
                    int cl = rgb(f.get(4).getAsString());
                    for (int i = 0; i < 260; i++) {
                        double u = t - t0 - rnd(i, 9) * 82;
                        if (u < 0 || u >= 70) continue;
                        double a = rnd(i, 0) * 6.283 + u * 0.045, rr = 0.5 + u * 0.035 * (1 + rnd(i, 2));
                        feather(p, c.add(Math.cos(a) * rr, rnd(i, 1) * 4.2 - 2.4 + u * 0.10 + u * u * 0.0016, Math.sin(a) * rr - u * 0.03), eul(60 * Math.sin(u * 0.1 + i), i * 47 + u * 6, 50 * Math.sin(u * 0.08 + i)), (0.13 + 0.16 * rnd(i, 3)) * Math.min(1, Math.min(u / 6, (70 - u) / 20)), cl);
                    }
                }
            }
        }

        static void feathers(Ink p, Vec3 c, double r, int cl, double t, double t0, double t1) {
            for (int i = 0; i < (int) (r * 9); i++) for (int w = 0; w < 3; w++) {
                double u = t - (t0 - 40 + rnd(i, 9) * (t1 - t0 + 20)) - w * 110;
                if (u < 0 || u >= 110) continue;
                double a = rnd(i, 0) * 6.283, rr = r * Math.sqrt(rnd(i, 1));
                feather(p, c.add(Math.cos(a) * rr + 0.9 * Math.sin(u * 0.06 + i), 6 - u * 0.085 + rnd(i, 2) * 4, Math.sin(a) * rr + 0.9 * Math.cos(u * 0.05 + i * 2)), eul(60 * Math.sin(u * 0.07 + i), i * 47 + u * 2.2, 50 * Math.sin(u * 0.05 + i * 1.7)), (0.16 + 0.20 * rnd(i, 3)) * Math.min(1, Math.min(u / 10, (110 - u) / 14)), cl);
            }
        }

        static void swords(PoseStack.Pose pose, VertexConsumer vc, Vec3 cam, double t, boolean glow) {
            UraniumRig rig = UraniumRig.get();
            int b = rig.bone("swL"), g = UraniumRigClient.Mesh.get().group("epe2");
            float[] piv = {rig.piv[b * 3], rig.piv[b * 3 + 1], rig.piv[b * 3 + 2]};
            for (int fi = 0; fi < cur.fx.size(); fi++) {
                JsonArray f = cur.fx.get(fi).getAsJsonArray();
                if (!f.get(0).getAsString().equals("epees")) continue;
                double t0 = f.get(1).getAsDouble(), t1 = f.get(2).getAsDouble();
                if (t < t0 || t >= t1) continue;
                Vec3 c = origin(t).add(vec(f.get(3).getAsJsonArray()));
                int n = f.get(4).getAsInt();
                for (int i = 0; i < n; i++) {
                    double[] s = sword(i, n, t, t0, t1, f.get(5).getAsDouble());
                    if (s != null) blade(pose, vc, cam, c, new Vec3(s[0], s[1], s[2]), s[3], 0.62 * s[4], g, piv, glow, 4);
                }
            }
        }

        /** Une epee de lumiere pointee vers c, venant de la direction d. */
        static void blade(PoseStack.Pose pose, VertexConsumer vc, Vec3 cam, Vec3 c, Vec3 d, double dist, double size, int group, float[] piv, boolean glow, int look) {
            Vec3 z = d.scale(-1), y = d.cross(new Vec3(0.3, 1, 0.2)).normalize(), x = y.cross(z);
            Vec3 o = c.add(d.scale(dist)).subtract(cam).add(z.scale(-5.4 * size));
            float s = (float) size;
            UraniumRigClient.group(pose, vc, group, look, glow, piv, new float[]{(float) x.x * s, (float) y.x * s, (float) z.x * s, (float) o.x, (float) x.y * s, (float) y.y * s, (float) z.y * s, (float) o.y, (float) x.z * s, (float) y.z * s, (float) z.z * s, (float) o.z}, glow ? 0xFFCCCCCC : 0xFFFFFFFF);
        }

        @SubscribeEvent
        public static void onGeometry(SubmitCustomGeometryEvent e) {
            if (cur == null) return;
            Vec3 cam = e.getLevelRenderState().cameraRenderState.pos;
            double t = now(part());
            if (boss() == null) return;
            var c = e.getSubmitNodeCollector();
            cast(e, cam, t);
            UraniumShade.put(c, e.getPoseStack(), UraniumRigClient.PAINT, (pose, vc) -> paint(new Ink(pose, vc, cam), t));
            UraniumShade.put(c, e.getPoseStack(), UraniumRigClient.LIGHT, (pose, vc) -> light(new Ink(pose, vc, cam), t));
            if (cur.name.equals("juge2")) {
                UraniumShade.put(c, e.getPoseStack(), UraniumRigClient.matter(4), (pose, vc) -> swords(pose, vc, cam, t, false));
                UraniumShade.put(c, e.getPoseStack(), UraniumRigClient.shine(4), (pose, vc) -> swords(pose, vc, cam, t, true));
            }
        }
    }
}
