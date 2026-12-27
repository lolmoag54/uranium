package net.mcreator.uranium;

import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleLimit;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ParticleStatus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Effets visuels communs du mod (2026-12-27, demande de Paul) : armes, vehicules, reseau de stockage, machines, boss. Code personnalise verrouille.
 *
 * Le serveur nomme un effet (UraniumVfx.play) : un seul petit paquet. Le client en fait des particules « mote », teintees, avec les textures de tools/atelier/vfx.js.
 * Ce sont des particules ordinaires du jeu, sans post-traitement : Iris et les autres shaders les dessinent comme les leurs.
 * Budgets : BUDGET paquets par tick et par monde, LIMIT particules vivantes, moins avec la distance et avec le reglage « Particules » du joueur.
 * Les rayons, spheres et eclairs restent dans UraniumBosses.fx ; Client.accent leur ajoute etincelles et braises.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumVfx {
    // ------------------------------------------------------------------ effets. v : direction ou normale ; size : taille ou rayon ; color : teinte
    static final int MUZZLE = 0, METAL = 1, DUST = 2, BLAST = 3, EXHAUST = 4, WHEELS = 5, WAKE = 6, WRECK = 7, EMBERS = 8, LINK = 9, STREAM = 10, CRACKLE = 11, VAPOR = 12, FLARE = 13, HULL = 14;
    /** Palette du mod. */
    static final int URANIUM = 0x7BE83A, THORIUM = 0x4DA3FF, RADIUM = 0x47E5A6, POLONIUM = 0xB58CFF, PLUTONIUM = 0xFF6A4D, STEEL = 0x9AA4B0, FIRE = 0xFFA040, FAULT = 0xFF3B24;
    static final int BUDGET = 160, LIMIT = 2400;
    static final double RANGE = 72;

    public record Play(int kind, Vec3 at, Vec3 v, float size, int color) implements CustomPacketPayload {
        public static final Type<Play> TYPE = new Type<>(UraniumReactor.id("vfx"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Play> CODEC = StreamCodec.of((b, p) -> {
            b.writeByte(p.kind);
            b.writeDouble(p.at.x); b.writeDouble(p.at.y); b.writeDouble(p.at.z);
            b.writeFloat((float) p.v.x); b.writeFloat((float) p.v.y); b.writeFloat((float) p.v.z);
            b.writeFloat(p.size);
            b.writeInt(p.color);
        }, b -> new Play(b.readByte(), new Vec3(b.readDouble(), b.readDouble(), b.readDouble()), new Vec3(b.readFloat(), b.readFloat(), b.readFloat()), b.readFloat(), b.readInt()));
        @Override public Type<Play> type() { return TYPE; }
    }

    static final SimpleParticleType MOTE = new SimpleParticleType(false);
    private static final Map<Level, long[]> SPENT = new WeakHashMap<>(); // [tick, paquets]

    /** Joue un effet pour tous les joueurs proches. Au-dela du budget du tick, les effets courants sont oublies ; explosions et liaisons passent toujours. */
    static void play(ServerLevel l, int kind, Vec3 at, Vec3 v, double size, int color) {
        long[] s = SPENT.computeIfAbsent(l, k -> new long[2]);
        if (s[0] != l.getGameTime()) { s[0] = l.getGameTime(); s[1] = 0; }
        if (++s[1] > BUDGET && kind != BLAST && kind != WRECK && kind != LINK) return;
        PacketDistributor.sendToPlayersNear(l, null, at.x, at.y, at.z, RANGE, new Play(kind, at, v, (float) size, color));
    }

    static void play(ServerLevel l, int kind, BlockPos at, Vec3 v, double size, int color) { play(l, kind, Vec3.atCenterOf(at), v, size, color); }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) { e.registrar("vfx1").playToClient(Play.TYPE, Play.CODEC, (p, ctx) -> ctx.enqueueWork(() -> Client.play(p.kind, p.at, p.v, p.size, p.color))); }

    @SubscribeEvent
    public static void register(RegisterEvent e) { e.register(Registries.PARTICLE_TYPE, h -> h.register(UraniumReactor.id("mote"), MOTE)); }

    private UraniumVfx() {}

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        /** Numeros des textures, dans l'ordre de tools/atelier/vfx.js. */
        static final int SPARK = 0, GLOW = 1, STAR = 2, SMOKE = 3, RING = 6, SCORCH = 7, DROP = 8, BIT = 9, SHARD = 10, FLAME = 11, COUNT = 12;
        private static final ParticleLimit CAP = new ParticleLimit(LIMIT);
        private static final Vec3 UP = new Vec3(0, 1, 0);
        private static SpriteSet sprites;
        private static final RandomSource R = RandomSource.create();
        private static double detail; // part des particules gardees pour l'effet en cours

        @SubscribeEvent
        public static void providers(RegisterParticleProvidersEvent e) { e.registerSpriteSet(MOTE, s -> { sprites = s; return (o, l, x, y, z, a, b, c, r) -> new Mote(l, GLOW, new Vec3(x, y, z), new Vec3(a, b, c), 20, 0.1, 0, 0xFFFFFF, 0xFFFFFF); }); }

        private static int n(double base) { double k = base * detail; int i = (int) k; return R.nextDouble() < k - i ? i + 1 : i; }
        private static double rnd(double a, double b) { return a + R.nextDouble() * (b - a); }
        private static Vec3 jitter(double k) { return new Vec3((R.nextDouble() - 0.5) * 2 * k, (R.nextDouble() - 0.5) * 2 * k, (R.nextDouble() - 0.5) * 2 * k); }
        private static int mix(int a, int b, double k) { return UraniumBosses.Client.mix(a, b, k); }
        private static Mote add(int sprite, Vec3 p, Vec3 v, double life, double s0, double s1, int c0, int c1) {
            Minecraft m = Minecraft.getInstance();
            Mote q = new Mote(m.level, sprite, p, v, (int) Math.max(1, life), s0, s1, c0, c1);
            m.particleEngine.add(q);
            return q;
        }
        private static Mote smoke(Vec3 p, Vec3 v, double life, double s0, double s1, int color, double alpha) { Mote q = add(SMOKE + R.nextInt(3), p, v, life, s0, s1, color, mix(color, 0x202226, 0.4)); q.alpha(alpha).dull(); return q; }
        private static Mote spark(Vec3 p, Vec3 v, double life, double s, int color) { return add(SPARK, p, v, life, s, s * 0.4, mix(color, 0xFFFFFF, 0.65), color).streak().falls(0.7, true); }
        private static void scorch(Vec3 p, Vec3 n, double size, double life) { add(SCORCH, p.add(n.scale(0.012 + R.nextDouble() * 0.01)), Vec3.ZERO, life, size, size, 0xFFFFFF, 0xFFFFFF).flat(n).alpha(0.8).dull().still(); }

        /** Le sol sous un point, a moins de h blocs ; null sinon. */
        private static Vec3 below(Vec3 p, double h) {
            BlockHitResult r = Minecraft.getInstance().level.clip(new ClipContext(p.add(0, 0.2, 0), p.add(0, -h, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
            return r.getType() == HitResult.Type.MISS ? null : r.getLocation();
        }

        /** Colle a l'oeil du joueur : une lueur la remplirait l'ecran. */
        private static boolean near(Vec3 p) { return Minecraft.getInstance().gameRenderer.getMainCamera().position().distanceToSqr(p) < 6; }

        /** Vrai si l'effet peut se voir ; regle le detail selon la distance et l'option « Particules ». */
        private static boolean ready(Vec3 at) {
            Minecraft m = Minecraft.getInstance();
            if (m.level == null || m.player == null || sprites == null) return false;
            double d = m.gameRenderer.getMainCamera().position().distanceTo(at);
            ParticleStatus s = m.options.particles().get();
            detail = (s == ParticleStatus.ALL ? 1 : s == ParticleStatus.DECREASED ? 0.5 : 0.2) * Mth.clamp(1.3 - d / RANGE, 0.2, 1);
            return d < RANGE * 1.3;
        }

        static void play(int kind, Vec3 p, Vec3 v, double k, int c) {
            if (!ready(p)) return;
            switch (kind) {
                case MUZZLE -> {
                    Minecraft m = Minecraft.getInstance();
                    boolean mine = m.options.getCameraType().isFirstPerson() && near(p); // l'arme tenue a deja son eclair : ne pas aveugler le tireur
                    if (!mine) { add(STAR, p, Vec3.ZERO, 2, 0.34 * k, 0.5 * k, mix(c, 0xFFFFFF, 0.7), c).turn(rnd(0, 6.28)); add(GLOW, p, Vec3.ZERO, 3, 0.7 * k, 0.4 * k, c, c).alpha(0.6); }
                    for (int i = n(mine ? 2 : 5 * k); i > 0; i--) spark(p, v.scale(rnd(0.35, 0.8)).add(jitter(0.12)), rnd(3, 7), 0.05 + 0.03 * k, c);
                    for (int i = n(mine ? 1 : 1.5 + k); i > 0; i--) smoke(p.add(v.scale(0.1)), v.scale(rnd(0.05, 0.16)).add(jitter(0.015)).add(0, 0.012, 0), rnd(14, 26), 0.05 * k, 0.24 * k, 0xB9BDC2, 0.34);
                }
                case METAL -> {
                    add(GLOW, p, Vec3.ZERO, 3, 0.16 * k, 0.05, FIRE, FIRE);
                    for (int i = n(7 * k); i > 0; i--) spark(p, v.scale(rnd(0.08, 0.3)).add(jitter(0.16)), rnd(5, 13), 0.05, c);
                    scorch(p, v, 0.07 * k, 80);
                }
                case DUST -> {
                    for (int i = n(3 * k); i > 0; i--) smoke(p, v.scale(rnd(0.02, 0.09)).add(jitter(0.02)), rnd(10, 22), 0.05, 0.2 * k, c, 0.6);
                    for (int i = n(3 * k); i > 0; i--) add(SHARD, p, v.scale(rnd(0.08, 0.2)).add(jitter(0.07)), rnd(10, 20), 0.035, 0.03, c, c).falls(1, true).alpha(1).dull();
                    scorch(p, v, 0.06 * k, 80);
                }
                case HULL -> {
                    add(GLOW, p, Vec3.ZERO, 4, 0.5 * k, 0.1, FIRE, c);
                    for (int i = n(16 * k); i > 0; i--) spark(p, v.scale(rnd(0.1, 0.4)).add(jitter(0.28)), rnd(7, 18), 0.07, FIRE);
                    for (int i = n(3); i > 0; i--) smoke(p, v.scale(0.04).add(jitter(0.03)), rnd(16, 30), 0.1, 0.5 * k, 0x6A6E74, 0.5);
                }
                case BLAST, WRECK -> {
                    boolean big = kind == WRECK;
                    add(GLOW, p, Vec3.ZERO, 6, k * 0.9, k * 1.5, mix(c, 0xFFFFFF, 0.6), c);
                    for (int i = n(10 + 3 * k); i > 0; i--) { Vec3 d = jitter(1).normalize(); add(FLAME, p.add(d.scale(k * 0.16)), d.scale(rnd(0.05, 0.13) * k * 0.6).add(0, 0.03, 0), rnd(7, 14), 0.18 * k, 0.34 * k, mix(c, 0xFFF2C0, 0.7), mix(c, 0x2A1208, 0.4)).turn(rnd(0, 6.28)).slows(0.84); }
                    for (int i = n(16 + 5 * k); i > 0; i--) spark(p, jitter(1).normalize().scale(rnd(0.25, 0.75)).add(0, 0.2, 0), rnd(12, 30), 0.09, c);
                    for (int i = n(8 + 3 * k); i > 0; i--) smoke(p.add(jitter(k * 0.3)), jitter(0.05).add(0, rnd(0.03, 0.09), 0), rnd(34, big ? 110 : 64), 0.2 * k, 0.6 * k, big ? 0x35373B : 0x5A5C60, 0.55).slows(0.95);
                    if (big) for (int i = n(18); i > 0; i--) add(SHARD, p, jitter(0.45).add(0, 0.45, 0), rnd(30, 60), 0.12, 0.1, STEEL, 0x3A3E44).falls(1, true).alpha(1).dull().turn(rnd(0, 6.28));
                    Vec3 g = below(p, 2.5 + k * 0.4);
                    if (g != null) {
                        add(RING, g.add(0, 0.06, 0), Vec3.ZERO, 9, 0.3, k * 1.25, mix(c, 0xFFFFFF, 0.5), c).flat(UP).alpha(0.9).still();
                        scorch(g, UP, k * 0.5, 240);
                        for (int i = n(12); i > 0; i--) { double a = rnd(0, 6.28); Vec3 d = new Vec3(Math.cos(a), 0, Math.sin(a)); smoke(g.add(d.scale(0.4)).add(0, 0.15, 0), d.scale(0.14 * k * 0.5).add(0, 0.01, 0), rnd(14, 26), 0.16, 0.12 * k + 0.2, 0x8A8274, 0.42).slows(0.86); }
                    }
                }
                case EXHAUST -> { for (int i = n(1 + k); i > 0; i--) smoke(p.add(jitter(0.05)), v.scale(rnd(0.04, 0.1)).add(jitter(0.012)).add(0, 0.025, 0), rnd(18, 36), 0.07 * k, 0.32 * k, c, 0.42); }
                case WHEELS -> { for (int i = n(1.6 * k); i > 0; i--) smoke(p.add(jitter(0.25)), v.scale(rnd(0.02, 0.09)).add(jitter(0.03)).add(0, 0.035, 0), rnd(16, 34), 0.14, 0.55 * k, c, 0.38).slows(0.93); if (R.nextDouble() < 0.5 * detail) add(SHARD, p, v.scale(0.12).add(jitter(0.06)).add(0, 0.14, 0), rnd(10, 18), 0.045, 0.04, c, c).falls(1, true).alpha(1).dull(); }
                case WAKE -> {
                    for (int i = n(2.5 * k); i > 0; i--) add(DROP, p.add(jitter(0.3)), v.scale(rnd(0.04, 0.16)).add(jitter(0.05)).add(0, rnd(0.08, 0.2), 0), rnd(10, 20), 0.05, 0.03, 0xE6F6FF, 0x9AD0F0).falls(1, false).alpha(0.8).dull();
                    for (int i = n(k); i > 0; i--) add(SMOKE + R.nextInt(3), p.add(jitter(0.35)).add(0, 0.05, 0), v.scale(0.02), rnd(20, 40), 0.2, 0.6 * k, 0xF2FAFF, 0xBFE0F2).flat(UP).alpha(0.34).dull();
                }
                case EMBERS -> { for (int i = n(6 * Math.max(1, k)); i > 0; i--) add(R.nextInt(3) == 0 ? GLOW : BIT, p.add(jitter(k)), new Vec3(0, rnd(0.02, 0.07), 0).add(jitter(0.012)).add(v), rnd(18, 44), 0.035, 0.01, mix(c, 0xFFFFFF, 0.5), c); }
                case LINK -> { // trait fin de lumiere, donnees qui filent, eclat aux deux bouts
                    double len = v.length();
                    if (len < 0.2) return;
                    Vec3 d = v.scale(1 / len);
                    for (double q = 0; q < len; q += Math.max(0.35, len / 40)) add(GLOW, p.add(d.scale(q)), Vec3.ZERO, 7 + q * 0.4, 0.05, 0.02, mix(c, 0xFFFFFF, 0.5), c);
                    for (int i = n(8 + len * 0.8); i > 0; i--) { double q = rnd(0, len * 0.6), t = rnd(8, 16); add(BIT, p.add(d.scale(q)).add(jitter(0.07)), d.scale((len - q) / t), t, 0.045, 0.03, 0xFFFFFF, c).slows(1).alpha(1).dull(); }
                    for (Vec3 e : new Vec3[]{p, p.add(v)}) { if (near(e)) continue; add(GLOW, e, Vec3.ZERO, 8, 0.12 * k, 0.5 * k, 0xFFFFFF, c); for (int i = n(6 * k); i > 0; i--) spark(e, jitter(0.16), rnd(5, 11), 0.045, c); }
                }
                case STREAM -> { double t = Math.max(3, v.length() / 0.4); for (int i = n(1 + k); i > 0; i--) add(BIT, p.add(jitter(0.05)), v.scale(1 / t), t, 0.05, 0.035, 0xFFFFFF, c).slows(1).alpha(1).dull(); }
                case CRACKLE -> { for (int i = n(3 * k); i > 0; i--) spark(p.add(jitter(0.3 * k)), jitter(0.07).add(v), rnd(4, 10), 0.045, c); if (R.nextDouble() < 0.4) add(GLOW, p, Vec3.ZERO, 4, 0.16 * k, 0.04, c, c); }
                case VAPOR -> { for (int i = n(2 * k); i > 0; i--) smoke(p.add(jitter(0.15 * k)), v.add(jitter(0.02)), rnd(18, 34), 0.12 * k, 0.5 * k, c, 0.3); }
                case FLARE -> { add(GLOW, p, Vec3.ZERO, 7, 0.2 * k, 0.8 * k, mix(c, 0xFFFFFF, 0.6), c); add(RING, p, Vec3.ZERO, 8, 0.1 * k, 0.7 * k, c, c); for (int i = n(8 * k); i > 0; i--) add(BIT, p, jitter(0.09 * k), rnd(10, 22), 0.05, 0.02, 0xFFFFFF, c); }
                default -> { }
            }
        }

        /** Etincelles et braises ajoutees aux rayons, spheres et eclairs existants : tous les boss et toutes les armes en profitent d'un coup. */
        static void accent(UraniumBosses.Fx f) {
            Vec3 p = new Vec3(f.x(), f.y(), f.z()), e = p.add(f.a(), f.b(), f.c());
            int c = f.color() & 0xFFFFFF;
            switch (f.kind()) {
                case UraniumBosses.RING -> { if (f.b() < 2.5 || !ready(p)) return; for (int i = n(Math.min(26, 6 + f.b() * 1.6)); i > 0; i--) { double a = rnd(0, 6.28); Vec3 d = new Vec3(Math.cos(a), 0, Math.sin(a)); double v = (f.b() - f.a()) / Math.max(1, f.dur()); if (i % 2 == 0) smoke(p.add(d.scale(f.a())).add(0, 0.2, 0), d.scale(v * 0.8).add(0, 0.02, 0), f.dur() * 1.4, 0.2, 0.7, 0x7C766C, 0.35).slows(0.96); else spark(p.add(d.scale(f.a())).add(0, 0.2, 0), d.scale(v).add(0, rnd(0.05, 0.3), 0), f.dur() + 4, 0.08, c); } }
                case UraniumBosses.SPHERE -> { if (!ready(p)) return; double r = Math.min(6, f.b()); add(GLOW, p, Vec3.ZERO, Math.min(10, f.dur()), r * 0.5, r * 0.9, mix(c, 0xFFFFFF, 0.5), c).alpha(0.7); for (int i = n(Math.min(30, 4 + r * 5)); i > 0; i--) spark(p, jitter(1).normalize().scale(rnd(0.08, 0.16) * (1 + r * 0.4)), rnd(8, 18), 0.05 + 0.012 * r, c); }
                case UraniumBosses.BEAM -> { if ((f.dur() >> 8) < 10 || !ready(e)) return; Vec3 back = p.subtract(e).normalize(); add(GLOW, e, Vec3.ZERO, 5, 0.6, 0.2, mix(c, 0xFFFFFF, 0.6), c); for (int i = n(8); i > 0; i--) spark(e, back.scale(rnd(0.1, 0.35)).add(jitter(0.2)), rnd(6, 14), 0.07, c); }
                case UraniumBosses.BOLT -> { if (!ready(e)) return; add(GLOW, e, Vec3.ZERO, 4, 0.5, 0.1, 0xFFFFFF, c); for (int i = n(7); i > 0; i--) spark(e, jitter(0.26).add(0, 0.08, 0), rnd(5, 12), 0.055, c); }
                case UraniumBosses.PILLAR -> { if (!ready(p)) return; for (int i = n(18); i > 0; i--) { double a = rnd(0, 6.28), r = f.a() * rnd(0.6, 1.8); add(i % 3 == 0 ? BIT : GLOW, p.add(Math.cos(a) * r, 0.1, Math.sin(a) * r), new Vec3(0, rnd(0.12, 0.42), 0), rnd(14, 34), 0.08, 0.02, mix(c, 0xFFFFFF, 0.5), c); } }
                default -> { }
            }
        }

        // ------------------------------------------------------------------ une particule
        static final class Mote extends SingleQuadParticle {
            private final double s0, s1;
            private final int c0, c1;
            private double alpha0 = 1;
            private boolean lit = true, streak;
            private Vec3 normal;

            Mote(ClientLevel l, int sprite, Vec3 p, Vec3 v, int life, double s0, double s1, int c0, int c1) {
                super(l, p.x, p.y, p.z, sprites.get(sprite, COUNT - 1));
                this.s0 = s0; this.s1 = s1; this.c0 = c0; this.c1 = c1;
                xd = v.x; yd = v.y; zd = v.z;
                lifetime = life;
                hasPhysics = false;
                friction = 0.96f;
                setSize(0.05f, 0.05f);
                look();
            }

            Mote streak() { streak = true; return this; }
            Mote flat(Vec3 n) { normal = n; return this; }
            /** Tombe ; bounce : heurte les blocs. */
            Mote falls(double g, boolean solid) { gravity = (float) g; hasPhysics = solid; return this; }
            Mote slows(double f) { friction = (float) f; return this; }
            Mote still() { xd = yd = zd = 0; return this; }
            Mote turn(double a) { roll = oRoll = (float) a; return this; }
            Mote alpha(double a) { alpha0 = a; look(); return this; }
            /** Recoit la lumiere du monde au lieu de briller seule : fumee, poussiere, debris. */
            Mote dull() { lit = false; return this; }

            private void look() {
                double k = Mth.clamp((double) age / lifetime, 0, 1);
                quadSize = (float) Mth.lerp(1 - (1 - k) * (1 - k), s0, s1);
                int c = mix(c0, c1, k);
                setColor((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f);
                setAlpha((float) (alpha0 * Math.min(1, (1 - k) * 2.2)));
            }

            @Override public void tick() { super.tick(); look(); }
            @Override protected Layer getLayer() { return Layer.TRANSLUCENT; }
            @Override protected int getLightCoords(float a) { return lit ? 0xF000F0 : super.getLightCoords(a); }
            @Override public Optional<ParticleLimit> getParticleLimit() { return Optional.of(CAP); }

            @Override
            public void extract(QuadParticleRenderState out, Camera cam, float t) {
                if (!streak && normal == null) { super.extract(out, cam, t); return; }
                Vector3f up, n;
                if (normal != null) {
                    n = normal.toVector3f().normalize();
                    up = Math.abs(n.y) > 0.9f ? new Vector3f(0, 0, 1) : new Vector3f(0, 1, 0);
                } else {
                    up = new Vector3f((float) xd, (float) yd, (float) zd);
                    if (up.lengthSquared() < 1e-6f) up.set(0, 1, 0);
                    up.normalize();
                    n = cam.position().subtract(Mth.lerp(t, xo, x), Mth.lerp(t, yo, y), Mth.lerp(t, zo, z)).toVector3f();
                }
                Vector3f right = new Vector3f(up).cross(n);
                if (right.lengthSquared() < 1e-6f) { super.extract(out, cam, t); return; }
                right.normalize();
                if (normal != null) up = new Vector3f(n).cross(right).normalize(); else n = new Vector3f(right).cross(up).normalize();
                extractRotatedQuad(out, cam, new Quaternionf().setFromNormalized(new Matrix3f(right, up, n)), t);
            }
        }
    }
}
