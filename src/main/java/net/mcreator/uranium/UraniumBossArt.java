package net.mcreator.uranium;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.BooleanSupplier;

import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.mcreator.uranium.entity.BakelEntity;
import net.mcreator.uranium.entity.DemonCoreEntity;
import net.mcreator.uranium.entity.OrlogarEntity;
import net.mcreator.uranium.entity.ThoriumbossEntity;
import net.mcreator.uranium.entity.UrielEntity;
import net.mcreator.uranium.entity.VaelkorEntity;
import net.mcreator.uranium.entity.VesperEntity;
import net.mcreator.uranium.entity.YlemEntity;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

/**
 * Le style de chaque boss : son sceau, sa matiere et ses sons, sur tous ses effets et ceux de son arme (demande du 2026-12-30). Code personnalise verrouille.
 *
 *  - Serveur : « style » dit a qui appartiennent l'effet et le son en cours d'envoi. UraniumBosses.fx, toPlayer, sound et later le lisent et le gardent :
 *    une attaque n'a rien a preciser. Il est pose par with(...) autour du tick d'un boss, d'un rituel ou de la competence d'une arme.
 *  - Client : tout ce qui porte un style est dessine par un seul shader (core/boss_art), en pixels nets a l'echelle du monde, avec deux images
 *    (tools/atelier/boss_art.py). Les effets sans style gardent le dessin simple de UraniumBosses.Client.
 *  - Sons : assets/uranium_boss (tools/atelier/boss_bruits.py). VOICE traduit le son du jeu demande par l'attaque en un son du boss ; sans equivalent, le son du jeu reste.
 *
 * Changer un effet ici ne change jamais les degats ni les minutages : ils sont dans les classes de combat.
 */
public final class UraniumBossArt {
    static final int VAELKOR = 1, DONAR = 2, BAKEL = 3, ORLOGAR = 4, VESPER = 5, RUFUS = 6, URIEL = 7, YLEM = 8;
    static final String[] ID = {"", "vaelkor", "donar", "bakel", "orlogar", "vesper", "rufus", "uriel", "ylem"};
    /** Couleur principale de chacun, pour ce qui n'a pas de phase (autels, armes). */
    static final int[] HUE = {0xFFFFFF, 0x8DFF3C, 0x5AB8FF, 0xFFA62E, 0x47E5A6, 0xB58CFF, 0x2EA8FF, 0xFFD98A, 0xB08CFF};

    /** Effets propres a ce moteur, a la suite de ceux de UraniumBosses. SCAR : marque au sol (rayon). GLYPH : sceau dresse (rayon, cap, inclinaison ; 90 = couche). SLASH : croissant qui vole (deplacement ; taille x 8 dans l'octet haut de la couleur). FLARE : eclat (taille). SWEEP : coup d'arme d'un joueur (centre de l'arc ; vecteur : son milieu ; roulis comme SLASH). */
    static final int SCAR = 31, GLYPH = 32, SLASH = 33, FLARE = 34, DART = 35, POOL = 36, ORB = 37, SWEEP = 38;

    /** Style en cours d'envoi (fil du serveur seulement). */
    static int style;

    static int of(Entity e) {
        return e instanceof VaelkorEntity ? VAELKOR : e instanceof ThoriumbossEntity ? DONAR : e instanceof BakelEntity ? BAKEL : e instanceof OrlogarEntity ? ORLOGAR : e instanceof VesperEntity ? VESPER : e instanceof DemonCoreEntity ? RUFUS : e instanceof UrielEntity ? URIEL : e instanceof YlemEntity ? YLEM : 0;
    }

    static void with(int s, Runnable r) {
        int old = style;
        style = s;
        try { r.run(); } finally { style = old; }
    }
    static boolean during(int s, BooleanSupplier r) {
        int old = style;
        style = s;
        try { return r.getAsBoolean(); } finally { style = old; }
    }

    // ------------------------------------------------------------------ raccourcis pour les attaques
    /** Marque au sol : elle brille, refroidit, puis s'efface. */
    static void scar(ServerLevel l, Vec3 p, double r, int life, int color) { UraniumBosses.fx(l, SCAR, p, r, 0, 0, life, color); }

    /** Sceau dresse, face au cap donne. */
    static void glyph(ServerLevel l, Vec3 p, double r, float yaw, double tilt, int life, int color) { UraniumBosses.fx(l, GLYPH, p, r, yaw, tilt, life, color); }

    /** L'eclat qui previent : le coup part juste apres. */
    static void glint(ServerLevel l, Vec3 p, double size, int color) {
        UraniumBosses.fx(l, FLARE, p, size, 0, 0, 9, color);
        cry(l, p, "ting", 2.2f, 1);
    }

    /** Croissant tranchant qui part de p et parcourt « way ». roll : inclinaison en radians, 0 = a plat, PI / 2 = de haut en bas. */
    static void crescent(ServerLevel l, Vec3 p, Vec3 way, double size, double roll, int life, int color) { crescent(l, p, way, size, roll, 0.6, life, color); }
    /** tilt : de combien il se redresse pour etre vu de face ou de dos (0 = par la tranche, PI / 2 = tout droit). */
    static void crescent(ServerLevel l, Vec3 p, Vec3 way, double size, double roll, double tilt, int life, int color) {
        UraniumBosses.fx(l, SLASH, p, way.x, way.y, way.z, (int) Math.round(tilt * 40) << 16 | ((int) Math.round(roll * 40) & 255) << 8 | life, (int) Mth.clamp(size * 8, 1, 255) << 24 | color & 0xFFFFFF);
    }

    /** Un coup porte : un eclat sur la cible, dans le sens du choc. Les degats continus (sans poussee) restent muets. */
    static void struck(ServerLevel l, Entity e, Vec3 push) {
        if (push.lengthSqr() < 0.01) return;
        Vec3 p = e.position().add(0, e.getBbHeight() * 0.6, 0);
        UraniumBosses.fx(l, FLARE, p, 1.5 + e.getBbWidth(), 0, 0, 7, HUE[style]);
        burst(l, "hit", p, push.normalize(), 1, HUE[style]);
        cry(l, p, "hit", 1.6f, 1);
    }

    /** Gerbe de particules du style (catalogue : art/ID_nom). */
    static void burst(ServerLevel l, String name, Vec3 p, Vec3 v, double size, int color) { if (style > 0) UraniumVfx.fx(l, "art/" + ID[style] + "_" + name, p, v, size, color); }

    /** Boule lancee de a vers b en « dur » ticks, en cloche de « high » blocs. */
    static void orb(ServerLevel l, Vec3 a, Vec3 b, double size, double high, int dur, int color) {
        UraniumBosses.fx(l, ORB, a, b.x - a.x, b.y - a.y, b.z - a.z, (int) (size * 32) << 8 | dur, (int) Mth.clamp(high * 8, 0, 255) << 24 | color & 0xFFFFFF);
    }

    // ================================================================== sons
    static final String SOUNDS = "uranium_boss";
    /** Son du jeu demande par une attaque -> role joue par le boss. */
    private static final Map<String, String> VOICE = new HashMap<>();
    private static void role(String role, String... ids) { for (String s : ids) VOICE.put(s, role); }
    static {
        role("swing", "entity.player.attack.sweep", "item.trident.throw", "item.mace.smash_air", "entity.phantom.swoop", "entity.ender_dragon.flap", "entity.player.attack.nodamage", "entity.fishing_bobber.throw", "entity.arrow.shoot", "entity.splash_potion.throw", "item.trident.return");
        role("rush", "item.trident.riptide_1", "item.trident.riptide_2", "item.trident.riptide_3", "entity.breeze.jump", "entity.breeze.slide", "entity.breeze.whirl", "entity.enderman.teleport", "entity.player.teleport", "entity.vex.charge", "entity.illusioner.mirror_move", "entity.breeze.shoot");
        role("slam", "item.mace.smash_ground", "item.mace.smash_ground_heavy", "item.trident.hit_ground", "entity.generic.big_fall", "entity.player.big_fall", "block.anvil.land", "block.netherite_block.break", "block.deepslate.break", "entity.warden.dig", "entity.player.splash.high_speed");
        role("blast", "entity.generic.explode", "entity.breeze.wind_burst", "entity.puffer_fish.blow_up", "entity.creeper.primed");
        role("nova", "entity.warden.sonic_boom", "entity.ender_dragon.death", "block.end_portal.spawn", "block.portal.trigger");
        role("bolt", "entity.lightning_bolt.impact", "entity.lightning_bolt.thunder", "item.trident.thunder", "entity.guardian.attack", "block.redstone_torch.burnout");
        role("charge", "block.respawn_anchor.charge", "entity.breeze.inhale", "entity.warden.sonic_charge", "entity.guardian.attack_loop", "entity.elder_guardian.curse", "entity.ravager.attack");
        role("cast", "block.beacon.activate", "block.beacon.power_select", "block.end_portal_frame.fill", "entity.illusioner.prepare_mirror", "item.firecharge.use", "entity.blaze.shoot", "block.vault.open_shutter", "entity.evoker_fangs.attack");
        role("heart", "entity.warden.heartbeat");
        role("hum", "block.beacon.ambient");
        role("roar", "entity.warden.roar", "entity.ender_dragon.growl", "entity.ravager.roar", "entity.wither.spawn", "entity.warden.emerge", "entity.wither.ambient", "entity.enderman.scream");
        role("pain", "entity.wither.hurt", "item.shield.break", "entity.ravager.hurt", "entity.warden.hurt", "entity.witch.hurt", "entity.iron_golem.damage");
        role("fall", "entity.wither.death", "entity.warden.death");
        role("off", "block.beacon.deactivate", "block.fire.extinguish", "block.lava.extinguish");
        role("sign", "block.bell.use", "block.bell.resonate", "block.note_block.bell", "block.note_block.chime", "block.amethyst_block.chime", "block.amethyst_block.resonate", "block.note_block.harp");
        role("tick", "block.note_block.hat", "block.piston.contract", "block.piston.extend", "block.iron_door.close", "block.iron_door.open", "block.chain.step", "block.chain.place", "block.iron_trapdoor.close", "block.anvil.use", "block.grindstone.use", "block.note_block.bit", "block.note_block.basedrum");
        role("hit", "entity.player.attack.crit", "block.glass.break", "block.amethyst_block.break", "block.chain.break", "block.bone_block.break", "entity.slime.squish", "block.honey_block.break", "entity.splash_potion.break", "entity.llama.spit", "item.shield.block");
        role("win", "ui.toast.challenge_complete", "item.totem.use", "entity.player.levelup");
    }
    private static final Map<String, SoundEvent> EVENTS = new HashMap<>();

    static SoundEvent event(String name) { return EVENTS.computeIfAbsent(name, k -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(SOUNDS, k))); }

    /** Joue le son du boss a la place de ce son du jeu ; faux s'il n'en a pas. Les hauteurs ont ete choisies pour les sons du jeu : on garde la variation, resserree. */
    static boolean say(Level l, Vec3 p, String vanilla, float vol, float pitch) {
        String r = style > 0 ? VOICE.get(vanilla) : null;
        if (r == null || !(l instanceof ServerLevel s)) return false;
        cry(s, p, r, vol, (float) Math.pow(Mth.clamp(pitch, 0.5f, 2), 0.32));
        return true;
    }

    private static final Map<String, Integer> SAID = new HashMap<>();
    private static long saidAt;

    /** Son du style en cours, par son role. Deux fois par tick au plus : une pluie d'impacts ne sature pas le son. */
    static void cry(ServerLevel l, Vec3 p, String role, float vol, float pitch) {
        if (style > 0) once(l, p, ID[style] + "_" + role, SoundSource.HOSTILE, vol, pitch);
    }
    static void once(ServerLevel l, Vec3 p, String id, SoundSource from, float vol, float pitch) {
        if (saidAt != l.getGameTime()) { saidAt = l.getGameTime(); SAID.clear(); }
        if (SAID.merge(id, 1, Integer::sum) <= 2) l.playSound(null, p.x, p.y, p.z, event(id), from, vol, pitch);
    }

    private UraniumBossArt() {}

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        /** Formes du shader : memes numeros que core/boss_art.fsh. */
        static final int SIGIL = 0, WAVE = 1, BAND = 2, COLUMN = 3, BEAM = 4, BALL = 5, CUT = 6, MARK = 7, STAR = 8, SEAL = 9, LANE = 10, STREAK = 11, PUFF = 12, WALL = 13;
        private static final double TAU = Math.PI * 2;

        static final RenderPipeline ART_P = RenderPipeline.builder().withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER).withUniform("Projection", UniformType.UNIFORM_BUFFER).withUniform("Globals", UniformType.UNIFORM_BUFFER)
                .withLocation(UraniumRigClient.id("pipeline/boss_art")).withVertexShader(UraniumRigClient.id("core/boss_art")).withFragmentShader(UraniumRigClient.id("core/boss_art")).withSampler("Sampler0").withSampler("Sampler1")
                .withVertexFormat(DefaultVertexFormat.ENTITY, VertexFormat.Mode.QUADS).withCull(false).withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false))
                .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT_PREMULTIPLIED_ALPHA)).build();
        private static RenderType art;

        static RenderType type() {
            if (art == null) art = RenderType.create("uranium_boss_art", RenderSetup.builder(ART_P)
                    .withTexture("Sampler0", UraniumRigClient.id("textures/vfx/boss_sigils.png"), () -> RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR))
                    .withTexture("Sampler1", UraniumRigClient.id("textures/vfx/boss_noise.png"), () -> RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR)).bufferSize(1 << 20).createRenderSetup());
            return art;
        }

        @SubscribeEvent
        public static void pipelines(RegisterRenderPipelinesEvent e) { e.registerPipeline(ART_P); }

        /** Cet effet est-il dessine ici ? Les titres, tremblements et eclairs d'ecran restent dans UraniumBosses.Client. */
        static boolean mine(UraniumBosses.Fx f) {
            return f.style() > 0 && switch (f.kind()) {
                case UraniumBosses.SHAKE, UraniumBosses.TITLE, UraniumBosses.FLASH, UraniumBosses.BLACKOUT, UraniumBosses.STOP, UraniumBosses.COUNT, UraniumBosses.SPEECH, UraniumBosses.SCAN, UraniumBosses.SWORD, UraniumBosses.HAND, UraniumBossPortal.KIND -> false;
                default -> true;
            };
        }

        /** Ecrit les quads du shader : forme, style, avancement, age, taille et graine voyagent dans les sommets. */
        static final class Pen {
            final PoseStack.Pose pose;
            final VertexConsumer vc;
            final Vec3 cam;
            int mode, style, color;
            double k, age, size = 1, seed, wide;
            private double nx, ny, nz;
            private boolean normal;

            Pen(PoseStack.Pose pose, VertexConsumer vc, Vec3 cam) { this.pose = pose; this.vc = vc; this.cam = cam; }

            Pen with(int style, int rgb, double alpha, double k, double age, double seed) { this.style = style; color = UraniumBosses.Client.col(rgb, alpha); this.k = Mth.clamp(k, 0, 1); this.age = age; this.seed = seed; wide = 0; return this; }
            Pen shape(int mode, double size) { this.mode = mode; this.size = size; return this; }

            void v(double x, double y, double z, double u, double w) {
                vc.addVertex(pose, (float) (x - cam.x), (float) (y - cam.y), (float) (z - cam.z)).setColor(color).setUv((float) u, (float) w).setUv1(mode | style << 5, (int) (k * 10000))
                        .setUv2((int) Mth.clamp(age * 8, 0, 32000), (int) Mth.clamp(size * 16, 1, 32000));
                if (normal) vc.setNormal((float) nx, (float) ny, (float) nz); else vc.setNormal((float) seed, (float) wide, 0);
            }

            /** Couche sur le sol, tourne de « yaw » radians. */
            void flat(Vec3 c, double r, double yaw) {
                double s = Math.sin(yaw) * r, q = Math.cos(yaw) * r;
                v(c.x - q - s, c.y, c.z - s + q, -1, -1); v(c.x + q - s, c.y, c.z + s + q, 1, -1); v(c.x + q + s, c.y, c.z + s - q, 1, 1); v(c.x - q + s, c.y, c.z - s - q, -1, 1);
            }

            /** Carre dans le plan (s, u), de demi-cote r. */
            void plane(Vec3 c, Vec3 s, Vec3 u, double r) {
                for (int i = 0; i < 4; i++) { double a = i == 0 || i == 3 ? -1 : 1, b = i < 2 ? -1 : 1; v(c.x + (s.x * a + u.x * b) * r, c.y + (s.y * a + u.y * b) * r, c.z + (s.z * a + u.z * b) * r, a, b); }
            }

            void bill(Vec3 c, double r) {
                Vec3 n = cam.subtract(c);
                if (n.lengthSqr() < 1e-6) return;
                n = n.normalize();
                Vec3 s = new Vec3(0, 1, 0).cross(n);
                s = s.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : s.normalize();
                plane(c, s, n.cross(s), r);
            }

            /** Rideau en rond : onde de choc ou bord de zone. */
            void hoop(Vec3 c, double r, double h, double lean) {
                int n = (int) Mth.clamp(r * 7, 20, 96);
                for (int i = 0; i < n; i++) {
                    double a = TAU * i / n, b = TAU * (i + 1) / n, ca = Math.cos(a), sa = Math.sin(a), cb = Math.cos(b), sb = Math.sin(b);
                    v(c.x + ca * r, c.y, c.z + sa * r, a * r, 0); v(c.x + cb * r, c.y, c.z + sb * r, b * r, 0); v(c.x + cb * (r + lean), c.y + h, c.z + sb * (r + lean), b * r, 1); v(c.x + ca * (r + lean), c.y + h, c.z + sa * (r + lean), a * r, 1);
                }
            }

            /** Bande au sol, de r0 (y 0) a r1 (y 1). */
            void band(Vec3 c, double r0, double r1, double up) {
                int n = (int) Mth.clamp(r1 * 7, 20, 96);
                for (int i = 0; i < n; i++) {
                    double a = TAU * i / n, b = TAU * (i + 1) / n, ca = Math.cos(a), sa = Math.sin(a), cb = Math.cos(b), sb = Math.sin(b), y = c.y + up;
                    v(c.x + ca * r0, y, c.z + sa * r0, a * r1, 0); v(c.x + cb * r0, y, c.z + sb * r0, b * r1, 0); v(c.x + cb * r1, y, c.z + sb * r1, b * r1, 1); v(c.x + ca * r1, y, c.z + sa * r1, a * r1, 1);
                }
            }

            void column(Vec3 c, double w, double h) {
                double dx = cam.x - c.x, dz = cam.z - c.z, L = Math.hypot(dx, dz);
                if (L < 1e-4) return;
                double sx = -dz / L * w, sz = dx / L * w;
                shape(COLUMN, h);
                v(c.x - sx, c.y, c.z - sz, -1, 0); v(c.x + sx, c.y, c.z + sz, 1, 0); v(c.x + sx, c.y + h, c.z + sz, 1, h); v(c.x - sx, c.y + h, c.z - sz, -1, h);
            }

            /** Ruban face a la camera ; u : position le long (u0 a u1). */
            void ribbon(Vec3 a, Vec3 b, double wa, double wb, double u0, double u1) {
                Vec3 s = b.subtract(a).cross(a.subtract(cam));
                if (s.lengthSqr() < 1e-9) return;
                s = s.normalize();
                v(a.x + s.x * wa, a.y + s.y * wa, a.z + s.z * wa, u0, 1); v(a.x - s.x * wa, a.y - s.y * wa, a.z - s.z * wa, u0, -1); v(b.x - s.x * wb, b.y - s.y * wb, b.z - s.z * wb, u1, -1); v(b.x + s.x * wb, b.y + s.y * wb, b.z + s.z * wb, u1, 1);
            }

            void beam(Vec3 a, Vec3 b, double w) { double L = a.distanceTo(b); shape(BEAM, L); ribbon(a, b, w, w, 0, L); }
            /** Trait effile : tete en a, queue en b. */
            void streak(Vec3 a, Vec3 b, double w) { shape(STREAK, 1); ribbon(a, b, w, w, 0, 1); }
            void star(Vec3 c, double r) { shape(STAR, r); bill(c, r); }

            void ball(Vec3 c, double r) {
                shape(BALL, r);
                normal = true;
                int keep = color;
                if (cam.distanceToSqr(c) < r * r) color = (int) ((color >>> 24) * 0.3) << 24 | color & 0xFFFFFF; // vue du dedans, elle ne doit pas aveugler
                int A = r > 5 ? 26 : r > 1.5 ? 18 : 12, B = A * 2;
                for (int i = 0; i < A; i++) for (int j = 0; j < B; j++) { pole(c, r, i + 1, j, A, B); pole(c, r, i + 1, j + 1, A, B); pole(c, r, i, j + 1, A, B); pole(c, r, i, j, A, B); }
                color = keep;
                normal = false;
            }
            private void pole(Vec3 c, double r, int i, int j, int A, int B) {
                double a = Math.PI * i / A, b = TAU * j / B;
                nx = Math.sin(a) * Math.cos(b); ny = Math.cos(a); nz = Math.sin(a) * Math.sin(b);
                v(c.x + nx * r, c.y + ny * r, c.z + nz * r, (double) j / B, (double) i / A);
            }

            /** Part de sceau : l'axe du dessin suit le cap. */
            void sector(Vec3 c, double yaw, double half, double in, double r, double up) {
                Vec3 d = UraniumBosses.dir((float) yaw);
                int n = Math.max(6, (int) (half / 4)) * 2;
                double h = Math.toRadians(half);
                wide = Math.min(1, half / 180);
                for (int i = 0; i < n; i++) for (int e = 0; e < 1; e++) {
                    double a = -h + 2 * h * i / n, b = -h + 2 * h * (i + 1) / n;
                    fan(c, d, a, in, r, up); fan(c, d, b, in, r, up); fan(c, d, b, r, r, up); fan(c, d, a, r, r, up);
                }
                wide = 0;
            }
            private void fan(Vec3 c, Vec3 d, double a, double at, double r, double up) {
                double x = Math.sin(a) * at, y = Math.cos(a) * at; // x : a droite du cap, y : devant
                v(c.x + d.x * y - d.z * x, c.y + up, c.z + d.z * y + d.x * x, x / r, y / r);
            }

            void lane(Vec3 c, double yaw, double len, double w, double up) {
                Vec3 d = UraniumBosses.dir((float) yaw);
                shape(LANE, len);
                wide = Mth.clamp((w - 8) / 8, -1, 1);
                double sx = -d.z * w, sz = d.x * w, y = c.y + up, ex = c.x + d.x * len, ez = c.z + d.z * len;
                v(c.x - sx, y, c.z - sz, 0, -1); v(c.x + sx, y, c.z + sz, 0, 1); v(ex + sx, y, ez + sz, len, 1); v(ex - sx, y, ez - sz, len, -1);
                wide = 0;
            }
        }

        private static double ease(double k) { return 1 - Math.pow(1 - k, 2.2); }

        /** Tous les effets a style, du sol vers la camera, puis les trainees de lame. */
        static void draw(PoseStack.Pose pose, VertexConsumer vc, Vec3 cam, List<UraniumBosses.Client.Live> live, List<UraniumBosses.Client.Seen> blades, List<Integer> colors, List<Integer> styles, double now) {
            Pen p = new Pen(pose, vc, cam);
            live.sort(Comparator.comparingDouble(l -> { UraniumBosses.Fx f = l.f(); double d = cam.distanceToSqr(f.x(), f.y(), f.z()); return ground(f.kind()) ? -1e9 - d : -d; }));
            for (UraniumBosses.Client.Live l : live) one(p, l, now);
            for (int i = 0; i < blades.size(); i++) trail(p, blades.get(i), styles.get(i), colors.get(i), now);
        }

        /** Matiere du boss projetee par ses effets (catalogue : art/ID_nom). Remplace les etincelles communes de UraniumVfx.Client.accent. */
        static void accept(UraniumBosses.Fx f) {
            Vec3 p = new Vec3(f.x(), f.y(), f.z());
            switch (f.kind()) {
                case UraniumBosses.RING -> { if (f.b() > 2.4) matter(f, "ring", p, Vec3.ZERO, f.b() / 7); }
                case UraniumBosses.PILLAR -> matter(f, "rise", p, Vec3.ZERO, f.a());
                case UraniumBosses.SPHERE -> { if (f.b() > 2) matter(f, "burst", p, Vec3.ZERO, f.b() / 7); }
                case SLASH -> matter(f, "cut", p, new Vec3(f.a(), f.b(), f.c()), 0.8);
                default -> UraniumVfx.Client.accent(f);
            }
        }
        private static void matter(UraniumBosses.Fx f, String name, Vec3 p, Vec3 v, double k) { UraniumVfx.Client.run("art/" + ID[f.style()] + "_" + name, p, v, Mth.clamp(k, 0.5, 2.4), f.color() & 0xFFFFFF); }

        /** Duree sur l'octet bas de dur, autre valeur (largeur, inclinaison) au-dessus. */
        static boolean packed(int kind) { return kind == UraniumBosses.BEAM || kind == SLASH || kind == DART || kind == ORB || kind == SWEEP; }

        private static boolean ground(int kind) { return kind == SCAR || kind == UraniumBosses.CIRCLE || kind == UraniumBosses.LINE || kind == UraniumBosses.SECTOR || kind == POOL; }

        static void one(Pen p, UraniumBosses.Client.Live l, double now) {
            UraniumBosses.Fx f = l.f();
            Vec3 c = new Vec3(f.x(), f.y(), f.z());
            int dur = packed(f.kind()) ? f.dur() & 255 : f.dur(), rgb = f.color() & 0xFFFFFF, s = f.style();
            double age = now - l.born(), k = Mth.clamp(age / Math.max(1, dur), 0, 1), out = 1 - k;
            if (age < 0) return;
            Random r = new Random(l.seed());
            double seed = r.nextDouble() * 2 - 1;
            p.with(s, rgb, 1, k, age, seed);
            switch (f.kind()) {
                case UraniumBosses.RING -> {
                    double rad = f.a() + (f.b() - f.a()) * k, h = Math.max(0.45, f.c() * 1.4), tail = Math.min(3.4, 0.8 + rad * 0.35);
                    p.shape(BAND, tail).band(c, Math.max(0, rad - tail), rad, 0.07);
                    p.shape(WAVE, h).hoop(c, rad, h, 0.35);
                    if (f.b() > 8 && rad > 3) { p.with(s, rgb, 0.55, Math.min(1, k + 0.15), age, -seed); p.shape(WAVE, h * 0.55).hoop(c, rad * 0.80, h * 0.55, 0.2); }
                }
                case UraniumBosses.CIRCLE -> {
                    p.shape(SIGIL, f.a()).flat(c.add(0, 0.06, 0), f.a(), 0);
                    double h = 0.35 + Math.min(0.75, f.a() * 0.06);
                    p.with(s, rgb, 0.42 * Math.min(1, age / 4) * Math.min(1, out * 6), 0, age, seed); // un liseré debout : la limite se voit aussi au ras du sol
                    p.shape(WALL, h).hoop(c, f.a(), h, 0);
                }
                case UraniumBosses.LINE -> p.lane(c, f.a(), f.b(), f.c(), 0.06);
                case UraniumBosses.SECTOR -> { double in = f.color() >>> 24 == 0 ? 1.2 : f.color() >>> 24; p.shape(SIGIL, f.c()).sector(c, f.a(), f.b(), Math.min(in, f.c() * 0.9), f.c(), 0.065); }
                case UraniumBosses.PILLAR -> {
                    double dim = Mth.clamp((Math.hypot(p.cam.x - c.x, p.cam.z - c.z) - f.a()) / (f.a() + 1.5), 0.12, 1), w = f.a() * 1.75;
                    p.with(s, rgb, dim, Math.min(1, k * 0.8 + 0.1), age, seed).shape(STAR, w).flat(c.add(0, 0.09, 0), w * (1.1 + 0.9 * ease(k)), seed);
                    p.with(s, rgb, dim, k, age, seed).column(c, w, f.b() * 1.2);
                    if (f.a() > 1.4) { p.with(s, rgb, dim * 0.8, k, age, -seed); p.shape(WAVE, 0.8 + f.a() * 0.3).hoop(c, f.a() * (0.9 + 1.3 * ease(k)), 0.8 + f.a() * 0.3, 0.2); }
                }
                case UraniumBosses.BEAM -> {
                    double w = (f.dur() >> 8) / 100.0, fl = 0.92 + 0.08 * Math.sin(now * 5);
                    Vec3 e = c.add(f.a(), f.b(), f.c());
                    if (w < 0.1) { p.with(s, rgb, 0.8, k, age, seed).beam(c, e, 0.09); return; }
                    p.beam(c, e, w * 2.1 * fl);
                    p.with(s, rgb, 1, 0.30 + 0.12 * Math.sin(now * 2.3), age, seed + now * 0.03).star(e, Math.max(1.1, w * 4));
                    p.with(s, rgb, 0.9, 0.35, age, seed).star(c, Math.max(0.7, w * 2.6));
                }
                case UraniumBosses.SPHERE -> {
                    double rad = f.a() + (f.b() - f.a()) * ease(k);
                    if (rad > 0.05) p.ball(c, rad);
                    if (k < 0.7 && f.b() > f.a()) p.with(s, rgb, 1, k / 0.7, age, seed).star(c, Mth.clamp(f.b() * 1.15, 1, 13));
                }
                case UraniumBosses.RAYS -> {
                    double al = Math.min(1, age / 4) * Math.min(1, out * 3), len = f.a() * (0.45 + 0.65 * k);
                    int n = (int) Math.min(30, 10 + k * 22);
                    for (int i = 0; i < n; i++) {
                        double a = r.nextDouble() * Math.PI, b = r.nextDouble() * TAU + age * 0.03 * (r.nextBoolean() ? 1 : -1), L = len * (0.5 + r.nextDouble() * 0.6);
                        Vec3 d = UraniumBosses.Client.sph(Vec3.ZERO, 1, a, b);
                        p.with(s, rgb, al * (0.55 + 0.45 * Math.sin(age * 0.6 + i)), k, age, seed).streak(c.add(d.scale(0.15 * L)), c.add(d.scale(L)), 0.05 + L * 0.022);
                    }
                    p.with(s, rgb, al, 0.28 + 0.08 * Math.sin(age * 0.8), age, seed + age * 0.02).star(c, Math.max(0.8, f.a() * 0.42));
                }
                case UraniumBosses.IMPLODE -> {
                    double al = Math.min(1, age / 6) * Math.min(1, out * 6);
                    for (int i = 0; i < 44; i++) { // la matiere est aspiree en spirale
                        double sp = 10 + r.nextInt(10), ph = (age + r.nextInt(20)) % sp / sp, q = 1 - ph * ph, a = 0.25 + r.nextDouble() * 1.9, b = r.nextDouble() * TAU + ph * 1.5;
                        double r0 = f.a() * q, r1 = f.a() * Math.min(1, q + 0.14 + 0.16 * ph);
                        p.with(s, rgb, al * (0.25 + 0.75 * ph), k, age, seed).streak(UraniumBosses.Client.sph(c, r0, a, b), UraniumBosses.Client.sph(c, r1, a, b - 0.22), 0.06 + f.a() * 0.006);
                    }
                    if (f.a() > 4.5) p.with(s, rgb, al * 0.85, 0.5, age, seed).shape(SEAL, f.a()).flat(c, Math.max(0.6, f.a() * (1 - 0.82 * k * k)), 0); // un sceau se referme sur lui
                    p.with(s, rgb, al, 0.25 - 0.20 * k, age, seed).ball(c, 0.3 + 0.9 * k + 0.1 * Math.sin(age));
                    p.with(s, rgb, al * k, 0.25, age, seed + age * 0.05).star(c, 1 + 2.2 * k);
                }
                case UraniumBosses.ROTOR -> rotor(p, f, c, age, dur, s, seed);
                case UraniumBosses.LIFT -> {
                    double al = Math.min(1, age / 6) * Math.min(1, out * 6);
                    for (int i = 0; i < 120; i++) {
                        double a = r.nextDouble() * TAU, rad = Math.sqrt(r.nextDouble()) * f.a(), sp = f.b() > 0 ? 0.35 + r.nextDouble() * 0.4 : 2.4, h = (age * sp + r.nextDouble() * 16) % 16, y = f.b() > 0 ? h : 16 - h, len = f.b() > 0 ? 1.8 : 4.5;
                        double x = c.x + Math.cos(a) * rad, z = c.z + Math.sin(a) * rad;
                        Vec3 lo = new Vec3(x, c.y + y, z), hi = new Vec3(x, c.y + y + len, z);
                        p.with(s, rgb, Math.sin(Math.PI * h / 16) * al, k, age, seed).streak(f.b() > 0 ? hi : lo, f.b() > 0 ? lo : hi, 0.07);
                    }
                }
                case UraniumBosses.ANCHOR -> { // abri : traits calmes et rideau, jamais le remplissage d'une zone de danger
                    c = c.add(f.b() * k, 0, f.c() * k);
                    double al = Math.min(1, age / 5) * Math.min(1, out * 8);
                    p.with(s, rgb, al, 0, age, 0.2).shape(SIGIL, f.a()).flat(c.add(0, 0.08, 0), f.a(), 0);
                    p.with(s, rgb, al, 0, age, seed).shape(WALL, 3.2).hoop(c, f.a(), 3.2, 0);
                    for (int i = 0; i < 10; i++) { double a = i * 2.4, rad = f.a() * (0.3 + 0.6 * (i % 4) / 4), y = (age * 0.07 + i * 0.7) % 3.2; Vec3 q = UraniumBosses.Client.polar(c, rad, a, y); p.with(s, 0xFFFFFF, al * (1 - y / 3.2), 0, age, seed).streak(q.add(0, 0.6, 0), q, 0.05); }
                }
                case UraniumBosses.BOLT -> bolt(p, c, new Vec3(f.a(), f.b(), f.c()), age, out, s, rgb, r);
                case UraniumBosses.CLOUD -> {
                    double al = Math.min(1, age / 8) * Math.min(1, (dur - age) / 14.0);
                    p.with(s, rgb, al * 0.8, 0.97, Math.max(8, age), 0.3).shape(SIGIL, f.a()).flat(c.add(0, 0.07, 0), f.a(), 0);
                    int n = (int) Mth.clamp(f.a() * 3.4, 7, 20);
                    for (int i = 0; i < n; i++) {
                        double a = i * 2.399 + age * 0.010 * (i % 2 == 0 ? 1 : -1), rad = f.a() * Math.sqrt((i + 0.5) / n) * 0.88, w = f.a() * (0.30 + 0.05 * Math.sin(age * 0.07 + i));
                        p.with(s, rgb, al * 0.75, 0.5, age, i * 0.37).shape(PUFF, w).bill(UraniumBosses.Client.polar(c, rad, a, 0.35 + w * 0.35 + 0.2 * Math.sin(age * 0.05 + i * 1.7)), w);
                    }
                }
                case UraniumBosses.QUILL -> {
                    Vec3 v = new Vec3(f.a(), f.b(), f.c()), h = c.add(v.scale(age)), d = v.normalize();
                    p.with(s, rgb, 1, k, age, seed).streak(h, h.subtract(d.scale(Math.min(6, 1.4 + age * v.length()))), 0.24);
                    p.with(s, 0xFFFFFF, 1, k, age, seed).streak(h.add(d.scale(0.5)), h.subtract(d.scale(1.3)), 0.13);
                    p.with(s, rgb, 1, 0.3, age, seed + age * 0.2).star(h, 0.62);
                }
                case UraniumBosses.HALO -> {
                    if (age >= 1) return;
                    Vec3 q = c.subtract(new Vec3(f.a(), f.b(), f.c()).scale(1 - age));
                    p.with(s, rgb, 1, 0.5, 40, seed).shape(SEAL, 2.7).flat(q, 2.7, now * 0.5);
                    p.with(s, rgb, 0.8, 0.2, 40, seed).shape(WAVE, 0.5).hoop(q.add(0, -0.25, 0), 1.7, 0.5, 0.15);
                }
                case SCAR -> p.shape(MARK, f.a()).flat(c.add(0, 0.045 + 0.01 * Math.abs(seed), 0), f.a(), seed * 3);
                case GLYPH -> {
                    Vec3 n = UraniumBosses.dir(f.b());
                    double t = Math.toRadians(f.c());
                    Vec3 u = new Vec3(-n.x * Math.sin(t), Math.cos(t), -n.z * Math.sin(t)), side = new Vec3(n.z, 0, -n.x);
                    p.shape(SEAL, f.a()).plane(c, side, u, f.a() * (0.85 + 0.15 * Math.min(1, age / 5)));
                }
                case FLARE -> p.star(c, f.a());
                case POOL -> { // flaque : tranche apres tranche (b : 0 elle s'etale, 1 elle reste, 2 elle se retire)
                    double g = f.b() == 0 ? ease(Math.min(1, age / 7)) : f.b() == 2 ? 1 - k * k : 1;
                    p.with(s, rgb, Math.min(1, g * 2), 0.10, age, Math.sin(c.x * 3 + c.z * 5)).shape(MARK, f.a()).flat(c.add(0, 0.05, 0), f.a() * Math.max(0.05, g), 0);
                }
                case ORB -> {
                    Vec3 d = new Vec3(f.a(), f.b(), f.c());
                    double size = (f.dur() >> 8) / 32.0, high = (f.color() >>> 24) / 8.0, step = Math.min(0.05, 1.0 / Math.max(1, dur));
                    Vec3 head = c.add(d.scale(k)).add(0, Math.sin(Math.PI * k) * high, 0), prev = head;
                    for (int i = 1; i <= 6; i++) {
                        double q = Math.max(0, k - i * step);
                        Vec3 z = c.add(d.scale(q)).add(0, Math.sin(Math.PI * q) * high, 0);
                        p.with(s, rgb, 0.8 - i * 0.11, 0.3, age, seed).streak(prev, z, size * (1.0 - i * 0.12));
                        prev = z;
                    }
                    p.with(s, rgb, 1, 0.1, age, seed).ball(head, size);
                }
                case DART -> { // trait effile qui file, sa queue le rattrape
                    Vec3 d = new Vec3(f.a(), f.b(), f.c());
                    p.with(s, rgb, Math.min(1, out * 2.5), k, age, seed).streak(c.add(d.scale(ease(k))), c.add(d.scale(ease(Math.max(0, k * 1.25 - 0.25)))), (f.dur() >> 8) / 100.0);
                }
                case SLASH -> crescent(p, c, new Vec3(f.a(), f.b(), f.c()), (f.color() >>> 24) / 8.0, (byte) (f.dur() >> 8) / 40.0, (f.dur() >> 16) / 40.0, k, age, s, rgb, seed);
                case SWEEP -> sweep(p, c, new Vec3(f.a(), f.b(), f.c()), (byte) (f.dur() >> 8) / 40.0, age, dur, s, rgb, seed);
                default -> { }
            }
        }

        /** Coup d'arme d'un joueur : la lame balaie l'arc en trois ticks, sa trainee s'efface derriere elle. */
        private static void sweep(Pen p, Vec3 o, Vec3 way, double roll, double age, int dur, int s, int rgb, double seed) {
            double R = way.length();
            if (R < 1e-4) return;
            Vec3 d = way.scale(1 / R), side = side(d, roll);
            p.with(s, rgb, Math.min(1, (dur - age) / 3), age / dur, age, seed).shape(CUT, R);
            int n = 28;
            for (int i = 0; i < n && age * n / 3 > i; i++) {
                double x0 = i / (double) n, x1 = Math.min((i + 1) / (double) n, age / 3), u0 = (age - x0 * 3) / (dur - 3), u1 = (age - x1 * 3) / (dur - 3);
                arc(p, o, d, side, x0, R, 0, u0); arc(p, o, d, side, x0, R, 1, u0); arc(p, o, d, side, x1, R, 1, u1); arc(p, o, d, side, x1, R, 0, u1);
            }
        }
        /** L'autre axe du plan de coupe : a droite de la route, tourne de « roll » autour d'elle. */
        private static Vec3 side(Vec3 d, double roll) {
            Vec3 h = new Vec3(-d.z, 0, d.x);
            h = h.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : h.normalize();
            return h.scale(Math.cos(roll)).add(h.cross(d).scale(Math.sin(roll)));
        }
        /** Ou passe la pointe d'un SWEEP, de 0 (depart) a 1 (fin). */
        static Vec3 tip(UraniumBosses.Fx f, double x) {
            Vec3 way = new Vec3(f.a(), f.b(), f.c()), s = side(way.normalize(), (byte) (f.dur() >> 8) / 40.0);
            double a = (x - 0.5) * 2.7;
            return new Vec3(f.x(), f.y(), f.z()).add(way.scale(Math.cos(a))).add(s.scale(Math.sin(a) * way.length()));
        }
        private static void arc(Pen p, Vec3 o, Vec3 d, Vec3 side, double x, double R, int tip, double u) {
            double a = (x - 0.5) * 2.7, rad = R * (tip == 1 ? 1 : 1 - 0.62 * Math.pow(Math.sin(Math.PI * (0.06 + 0.88 * x)), 0.8)), sx = Math.sin(a) * rad, sy = Math.cos(a) * rad;
            p.v(o.x + d.x * sy + side.x * sx, o.y + d.y * sy + side.y * sx, o.z + d.z * sy + side.z * sx, Mth.clamp(u, 0, 1), tip);
        }

        /** Croissant face a sa route, couche ou dresse selon « roll ». */
        private static void crescent(Pen p, Vec3 c, Vec3 way, double R, double roll, double tilt, double k, double age, int s, int rgb, double seed) {
            double L = way.length();
            if (L < 1e-4) return;
            Vec3 d = way.scale(1 / L), side = side(d, roll), front = d.scale(Math.cos(tilt)).add(side.cross(d).scale(Math.sin(tilt))), o = c.add(way.scale(k)).subtract(front.scale(R * 0.75));
            for (int e = 0; e < 3; e++) { // l'image nette, puis deux fantomes derriere
                Vec3 q = o.subtract(d.scale(e * 0.55));
                p.with(s, rgb, (e == 0 ? 1 : 0.45 / e) * Math.min(1, age / 2) * Math.min(1, (1 - k) * 5), k, age, seed).shape(CUT, R);
                int n = 20;
                for (int i = 0; i < n; i++) {
                    double a = (i / (double) n - 0.5) * 2.5, b = ((i + 1) / (double) n - 0.5) * 2.5;
                    edge(p, q, front, side, a, R, 0); edge(p, q, front, side, a, R, 1); edge(p, q, front, side, b, R, 1); edge(p, q, front, side, b, R, 0);
                }
            }
        }
        private static void edge(Pen p, Vec3 o, Vec3 d, Vec3 side, double a, double R, int tip) {
            double thick = 0.42 * Math.cos(a * 1.25), rad = tip == 1 ? R : R * (1 - thick), x = Math.sin(a) * rad, y = Math.cos(a) * rad - (tip == 1 ? 0 : R * 0.04);
            p.v(o.x + d.x * y + side.x * x, o.y + d.y * y + side.y * x, o.z + d.z * y + side.z * x, 0.06 + 0.34 * Math.abs(a), tip);
        }

        /** Eclair : une ligne brisee qui change tous les deux ticks, avec ses branches. */
        private static void bolt(Pen p, Vec3 c, Vec3 d, double age, double out, int s, int rgb, Random r) {
            Random q = new Random(r.nextLong() + (long) (age / 2) * 7919L);
            double len = d.length(), al = Math.min(1, out * 1.8) * (0.8 + 0.2 * q.nextDouble()), amp = Math.min(0.9, 0.12 + len * 0.045), at = 0;
            int n = (int) Mth.clamp(len * 1.4, 4, 26);
            Vec3 prev = c;
            for (int i = 1; i <= n; i++) {
                Vec3 z = i == n ? c.add(d) : c.add(d.scale(i / (double) n)).add((q.nextDouble() - 0.5) * 2 * amp, (q.nextDouble() - 0.5) * 2 * amp, (q.nextDouble() - 0.5) * 2 * amp);
                double step = prev.distanceTo(z);
                p.with(s, rgb, al, 0.3, age, 0.2).shape(BEAM, len * 2);
                p.ribbon(prev, z, 0.34, 0.34, at + 1, at + step + 1);
                if (len > 5 && q.nextInt(4) == 0) {
                    Vec3 w = z, g = d.scale(1 / len).add((q.nextDouble() - 0.5) * 2.2, (q.nextDouble() - 0.5) * 1.4, (q.nextDouble() - 0.5) * 2.2).normalize();
                    for (int j = 0; j < 3; j++) { Vec3 w2 = w.add(g.scale(0.8)).add((q.nextDouble() - 0.5) * 0.7, (q.nextDouble() - 0.5) * 0.7, (q.nextDouble() - 0.5) * 0.7); p.with(s, rgb, al * (0.8 - j * 0.2), 0.3, age, 0.2).streak(w, w2, 0.12 - j * 0.02); w = w2; }
                }
                prev = z;
                at += step;
            }
            p.with(s, rgb, al, 0.25 + 0.5 * (1 - out), age, q.nextDouble()).star(prev, 1.5);
        }

        /** Rayon du coeur (0), croix (1) ou murs de feu (2) qui tournent ; meme formule d'angle que UraniumRufus.Rotor. */
        private static void rotor(Pen p, UraniumBosses.Fx f, Vec3 c, double age, int dur, int s, double seed) {
            int kind = f.color() >>> 28, arms = f.color() >>> 24 & 15, rgb = f.color() & 0xFFFFFF;
            double al = Math.min(1, age / 3) * Math.min(1, (dur - age) / 5), len = f.c() * Math.min(1, age / 5);
            for (int a = 0; a < arms; a++) for (int g = kind == 0 ? 4 : 5; g >= 0; g--) {
                double k = Mth.clamp((age - g * 0.8) / dur, 0, 1), q = f.a() + f.b() * (kind == 0 ? k * k * (3 - 2 * k) : kind == 1 ? k * (0.45 + 0.55 * k) : k) + 360.0 * a / arms, fade = al * (g == 0 ? 1 : 0.26 * (1 - g / 6.0));
                Vec3 d = UraniumBosses.dir((float) q);
                p.with(s, rgb, fade, 0.4, age, seed);
                if (kind == 0) {
                    Vec3 e = new Vec3(c.x + d.x * len, c.y - 5.3 * Math.min(1, age / 5), c.z + d.z * len);
                    p.beam(c, e, g == 0 ? 1.35 : 0.9);
                    if (g == 0) p.with(s, rgb, fade, 0.3, age, seed + age * 0.1).star(e, 3.2);
                } else if (kind == 1) {
                    Vec3 o = new Vec3(c.x, c.y, c.z);
                    p.beam(o.add(d.scale(0.8)), o.add(d.scale(len)), g == 0 ? 0.95 : 0.6);
                } else {
                    double h = 2.6 * (g == 0 ? 1 : 0.7);
                    p.shape(WALL, h);
                    double x0 = c.x + d.x, z0 = c.z + d.z, x1 = c.x + d.x * len, z1 = c.z + d.z * len;
                    p.v(x0, c.y, z0, 0, 0); p.v(x1, c.y, z1, len, 0); p.v(x1, c.y + h, z1, len, 1); p.v(x0, c.y + h, z0, 0, 1);
                }
            }
        }

        /** Trainee de lame d'un boss : la matiere de son style, du bord de la garde a la pointe. */
        static void trail(Pen p, UraniumBosses.Client.Seen s, int style, int rgb, double now) {
            // table de lame : un point par tick suffit, ceux d'entre deux sont en ligne droite ; squelette anime (exact) : tous comptent
            List<UraniumBosses.Client.Sample> z = new ArrayList<>();
            for (UraniumBosses.Client.Sample x : s.trail) if (s.exact || x.at() == Math.rint(x.at()) || x == s.trail.peekLast()) z.add(x);
            for (int i = 0; i + 1 < z.size(); i++) {
                UraniumBosses.Client.Sample a = z.get(Math.max(0, i - 1)), b = z.get(i), c = z.get(i + 1), d = z.get(Math.min(z.size() - 1, i + 2));
                double step = c.at() - b.at();
                if (b.at() > now || step > 1.5 || step <= 0) continue;
                double v0 = a == b ? b.p().distanceTo(c.p()) / step : b.p().distanceTo(a.p()) / Math.max(0.01, b.at() - a.at()), v1 = c.p().distanceTo(b.p()) / step, f0 = Mth.clamp((v0 - 0.35) / 0.9, 0, 1), f1 = Mth.clamp((v1 - 0.35) / 0.9, 0, 1);
                if (f0 <= 0 && f1 <= 0) continue;
                int n = s.exact ? 2 : 8;
                for (int j = 0; j < n; j++) {
                    double k0 = j / (double) n, k1 = (j + 1) / (double) n;
                    if (b.at() + k0 * step > now) break;
                    k1 = Math.min(k1, (now - b.at()) / step);
                    blade(p, a, b, c, d, k0, style, rgb, Mth.lerp(k0, f0, f1), now - b.at() - k0 * step, 0);
                    blade(p, a, b, c, d, k1, style, rgb, Mth.lerp(k1, f0, f1), now - b.at() - k1 * step, 1);
                }
            }
        }
        private static void blade(Pen p, UraniumBosses.Client.Sample a, UraniumBosses.Client.Sample b, UraniumBosses.Client.Sample c, UraniumBosses.Client.Sample d, double k, int style, int rgb, double al, double old, int side) {
            Vec3 g = spline(a.g(), b.g(), c.g(), d.g(), k), t = spline(a.p(), b.p(), c.p(), d.p(), k), lo = g.lerp(t, 0.12), hi = g.lerp(t, 1.08);
            double u = Mth.clamp(old / 6.5, 0, 1);
            p.with(style, rgb, al, 0.2, 10, 0.3).shape(CUT, 6);
            p.v((side == 0 ? lo : hi).x, (side == 0 ? lo : hi).y, (side == 0 ? lo : hi).z, u, side);
            p.v((side == 0 ? hi : lo).x, (side == 0 ? hi : lo).y, (side == 0 ? hi : lo).z, u, 1 - side);
        }
        /** Catmull-Rom entre b et c. */
        private static Vec3 spline(Vec3 a, Vec3 b, Vec3 c, Vec3 d, double k) {
            double k2 = k * k, k3 = k2 * k, wa = -0.5 * k3 + k2 - 0.5 * k, wb = 1.5 * k3 - 2.5 * k2 + 1, wc = -1.5 * k3 + 2 * k2 + 0.5 * k, wd = 0.5 * k3 - 0.5 * k2;
            return new Vec3(a.x * wa + b.x * wb + c.x * wc + d.x * wd, a.y * wa + b.y * wb + c.y * wc + d.y * wd, a.z * wa + b.z * wb + c.z * wc + d.z * wd);
        }
    }
}
