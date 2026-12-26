package net.mcreator.uranium;

import java.io.DataInputStream;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Function;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.mcreator.uranium.entity.UrielEntity;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** Dessin d'Uriel : maillage articule, tissus et cheveux simules, plumes souples, trainees d'epee. Remplace le modele MCreator (voir UraniumRig). */
@EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
public final class UraniumRigClient {
    // ------------------------------------------------------------------ pipelines : couleur = texture x sommet, sans brouillard ni lumiere du monde
    static RenderPipeline.Builder pipe(String name, String shader, VertexFormat f, VertexFormat.Mode mode, boolean depth) {
        return RenderPipeline.builder().withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER).withUniform("Projection", UniformType.UNIFORM_BUFFER)
                .withLocation(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "pipeline/" + name)).withVertexShader("core/" + shader).withFragmentShader("core/" + shader)
                .withVertexFormat(f, mode).withCull(false).withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, depth));
    }

    static final RenderPipeline SOLID_P = pipe("uriel_solid", "position_tex_color", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, true).withSampler("Sampler0").build();
    static RenderPipeline.Builder light(String name) { return pipe(name, "position_tex_color", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, false).withVertexShader(id("core/uriel_glow")).withFragmentShader(id("core/uriel_glow")).withSampler("Sampler0").withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE)); }
    static final RenderPipeline GLOW_P = light("uriel_glow").build(), GHOST_P = light("uriel_ghost").withShaderDefine("CUT").build();
    static final RenderPipeline FADE_P = pipe("uriel_fade", "position_tex_color", DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS, true).withSampler("Sampler0").withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).build();
    static final RenderPipeline PAINT_P = pipe("uriel_paint", "position_color", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, true).build();
    static final RenderPipeline LIGHT_P = pipe("uriel_light", "position_color", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, false).withColorTargetState(new ColorTargetState(BlendFunction.LIGHTNING)).build();

    /** Matiere d'Uriel, une par forme : metal use en pixels nets, etoiles (3), braise (4) (assets/uranium/shaders/core/uriel). Format ENTITY : UV1/UV2 portent l'occultation et la position au repos. */
    static final RenderPipeline[] MATTER_P = new RenderPipeline[5];
    static {
        for (int i = 1; i <= 4; i++) MATTER_P[i] = RenderPipeline.builder().withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER).withUniform("Projection", UniformType.UNIFORM_BUFFER).withUniform("Globals", UniformType.UNIFORM_BUFFER)
                .withLocation(id("pipeline/uriel_matter_" + i)).withVertexShader(id("core/uriel")).withFragmentShader(id("core/uriel")).withShaderDefine("PHASE", i).withSampler("Sampler0").withSampler("Sampler1")
                .withVertexFormat(DefaultVertexFormat.ENTITY, VertexFormat.Mode.QUADS).withCull(false).withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, true)).build();
    }
    /** La forme 4 relevee en morceaux par Ylem. */
    static final RenderPipeline WRECK_P = RenderPipeline.builder().withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER).withUniform("Projection", UniformType.UNIFORM_BUFFER).withUniform("Globals", UniformType.UNIFORM_BUFFER)
            .withLocation(id("pipeline/uriel_wreck")).withVertexShader(id("core/uriel")).withFragmentShader(id("core/uriel")).withShaderDefine("PHASE", 4).withShaderDefine("WRECK").withSampler("Sampler0").withSampler("Sampler1")
            .withVertexFormat(DefaultVertexFormat.ENTITY, VertexFormat.Mode.QUADS).withCull(false).withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, true)).build();
    private static RenderType ruined;
    static RenderType ruin() { Atlas.need(4); if (ruined == null) ruined = RenderType.create("uriel_wreck", RenderSetup.builder(WRECK_P).withTexture("Sampler0", tex(4, false)).withTexture("Sampler1", tex(4, true)).bufferSize(1 << 22).createRenderSetup()); return ruined; }
    static Identifier id(String path) { return Identifier.fromNamespaceAndPath(UraniumBosses.MODID, path); }
    private static final RenderType[] MATTER = new RenderType[5];
    /** Matiere de la forme demandee ; ses textures sont chargees au besoin. */
    static RenderType matter(int phase) {
        int p = Mth.clamp(phase, 1, 4);
        Atlas.need(p);
        if (MATTER[p] == null) MATTER[p] = RenderType.create("uriel_matter_" + p, RenderSetup.builder(MATTER_P[p]).withTexture("Sampler0", tex(p, false)).withTexture("Sampler1", tex(p, true)).bufferSize(1 << 22).createRenderSetup());
        return MATTER[p];
    }
    static RenderType shine(int phase) { int p = Mth.clamp(phase, 1, 4); Atlas.need(p); return GLOW.apply(tex(p, true)); }

    static final Function<Identifier, RenderType> SOLID = Util.memoize(t -> RenderType.create("uriel_solid", RenderSetup.builder(SOLID_P).withTexture("Sampler0", t).bufferSize(1 << 18).createRenderSetup()));
    static final Function<Identifier, RenderType> GLOW = Util.memoize(t -> RenderType.create("uriel_glow", RenderSetup.builder(GLOW_P).withTexture("Sampler0", t).bufferSize(1 << 17).createRenderSetup()));
    static final Function<Identifier, RenderType> GHOST = Util.memoize(t -> RenderType.create("uriel_ghost", RenderSetup.builder(GHOST_P).withTexture("Sampler0", t).bufferSize(1 << 17).createRenderSetup()));
    static final Function<Identifier, RenderType> FADE = Util.memoize(t -> RenderType.create("uriel_fade", RenderSetup.builder(FADE_P).withTexture("Sampler0", t).bufferSize(1 << 17).createRenderSetup()));
    static final RenderType PAINT = RenderType.create("uriel_paint", RenderSetup.builder(PAINT_P).bufferSize(1 << 17).createRenderSetup());
    static final RenderType LIGHT = RenderType.create("uriel_light", RenderSetup.builder(LIGHT_P).bufferSize(1 << 17).createRenderSetup());

    @SubscribeEvent
    public static void onPipelines(RegisterRenderPipelinesEvent e) { for (RenderPipeline p : new RenderPipeline[]{SOLID_P, GLOW_P, GHOST_P, FADE_P, PAINT_P, LIGHT_P, MATTER_P[1], MATTER_P[2], MATTER_P[3], MATTER_P[4], WRECK_P}) e.registerPipeline(p); }

    /** Une minute sans Uriel ni ailes a l'ecran : les textures quittent la carte graphique. */
    @SubscribeEvent
    public static void onTick(net.neoforged.neoforge.client.event.ClientTickEvent.Post e) { if (Atlas.loaded() && Util.getMillis() - Atlas.used > 60000) Atlas.free(); }

    /** Apres MCreator : le dernier enregistre gagne. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    @SuppressWarnings("unchecked")
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers e) {
        e.registerEntityRenderer((EntityType<UrielEntity>) BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "uriel")), Renderer::new);
    }

    static Identifier tex(int phase, boolean glow) { return id("uriel_atlas_" + Mth.clamp(phase, 1, 4) + (glow ? "_glow" : "")); }

    // ------------------------------------------------------------------ textures : 1024 px avec niveaux reduits, rangees dans rig/uriel_N.tex (quatre PNG : couleur, decoupe, lueur, zone vivante)
    static final class Atlas {
        static final int LEVELS = 5;
        record Picture(int size, java.nio.ByteBuffer[] mips) {}
        private static final java.util.concurrent.CompletableFuture<?>[] JOBS = new java.util.concurrent.CompletableFuture<?>[5];
        private static final boolean[] READY = new boolean[5];
        private static long used;

        static final class Sheet extends net.minecraft.client.renderer.texture.AbstractTexture {
            Sheet(String label, Picture p) {
                var d = com.mojang.blaze3d.systems.RenderSystem.getDevice();
                texture = d.createTexture(label, com.mojang.blaze3d.textures.GpuTexture.USAGE_COPY_DST | com.mojang.blaze3d.textures.GpuTexture.USAGE_TEXTURE_BINDING, com.mojang.blaze3d.textures.TextureFormat.RGBA8, p.size, p.size, 1, p.mips.length);
                textureView = d.createTextureView(texture);
                sampler = com.mojang.blaze3d.systems.RenderSystem.getSamplerCache().getClampToEdge(com.mojang.blaze3d.textures.FilterMode.LINEAR, true);
                for (int i = 0; i < p.mips.length; i++) d.createCommandEncoder().writeToTexture(texture, p.mips[i], com.mojang.blaze3d.platform.NativeImage.Format.RGBA, i, 0, 0, 0, p.size >> i, p.size >> i);
            }
        }

        /** Lecture en tache de fond : la forme demandee, puis la suivante. */
        static void ahead(int phase) {
            for (int p : new int[]{phase, Math.min(4, phase + 1)}) if (JOBS[p] == null) { int q = p; JOBS[p] = java.util.concurrent.CompletableFuture.supplyAsync(() -> read(q), Util.backgroundExecutor()); }
        }

        /** Sur le fil du rendu : pose les textures d'une forme, en attendant la lecture si elle n'est pas finie. */
        static void need(int phase) {
            used = Util.getMillis();
            if (READY[phase]) return;
            ahead(phase);
            Picture[] a = (Picture[]) JOBS[phase].join();
            var t = net.minecraft.client.Minecraft.getInstance().getTextureManager();
            t.register(tex(phase, false), new Sheet("uriel " + phase, a[0]));
            t.register(tex(phase, true), new Sheet("uriel glow " + phase, a[1]));
            READY[phase] = true;
            JOBS[phase] = java.util.concurrent.CompletableFuture.completedFuture(null); // libere la memoire
        }

        /** Hors de l'Empyree : rend la memoire de la carte graphique. */
        static void free() {
            var t = net.minecraft.client.Minecraft.getInstance().getTextureManager();
            for (int p = 1; p <= 4; p++) if (READY[p]) {
                t.release(tex(p, false));
                t.release(tex(p, true));
                READY[p] = false;
                JOBS[p] = null;
            }
        }
        static boolean loaded() { for (boolean b : READY) if (b) return true; return false; }

        private static Picture[] read(int phase) {
            try (java.io.InputStream f = UraniumRig.class.getResourceAsStream("/assets/uranium/rig/uriel_" + phase + ".tex"); DataInputStream in = new DataInputStream(new java.io.BufferedInputStream(f, 1 << 16))) {
                Picture[] o = new Picture[2];
                for (int i = 0; i < o.length; i++) o[i] = picture(part(in), part(in));
                return o;
            } catch (Exception e) { throw new IllegalStateException("uriel_" + phase + ".tex", e); }
        }

        private static java.awt.image.BufferedImage part(DataInputStream in) throws java.io.IOException {
            byte[] b = new byte[in.readInt()];
            in.readFully(b);
            return javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(b));
        }

        private static Picture picture(java.awt.image.BufferedImage rgb, java.awt.image.BufferedImage mask) {
            int n = rgb.getWidth(), len = n * n;
            byte[] px = new byte[len * 4], a = mask.getRaster().getDataBuffer() instanceof java.awt.image.DataBufferByte d ? d.getData() : null;
            if (rgb.getType() == java.awt.image.BufferedImage.TYPE_3BYTE_BGR && rgb.getRaster().getDataBuffer() instanceof java.awt.image.DataBufferByte d) {
                byte[] c = d.getData();
                for (int i = 0; i < len; i++) { px[i * 4] = c[i * 3 + 2]; px[i * 4 + 1] = c[i * 3 + 1]; px[i * 4 + 2] = c[i * 3]; }
            } else {
                int[] c = rgb.getRGB(0, 0, n, n, null, 0, n);
                for (int i = 0; i < len; i++) { px[i * 4] = (byte) (c[i] >> 16); px[i * 4 + 1] = (byte) (c[i] >> 8); px[i * 4 + 2] = (byte) c[i]; }
            }
            if (a != null && a.length == len) for (int i = 0; i < len; i++) px[i * 4 + 3] = a[i];
            else { int[] c = mask.getRaster().getSamples(0, 0, n, n, 0, (int[]) null); for (int i = 0; i < len; i++) px[i * 4 + 3] = (byte) c[i]; }
            java.nio.ByteBuffer[] mips = new java.nio.ByteBuffer[LEVELS];
            for (int l = 0, s = n; l < LEVELS; l++, s /= 2) {
                mips[l] = java.nio.ByteBuffer.allocateDirect(px.length).order(java.nio.ByteOrder.nativeOrder()).put(px).flip();
                if (l == LEVELS - 1) break;
                int h = s / 2;
                byte[] q = new byte[h * h * 4];
                for (int y = 0; y < h; y++) for (int x = 0; x < h; x++) {
                    int o = (y * 2 * s + x * 2) * 4, r = o + s * 4, k = (y * h + x) * 4;
                    for (int j = 0; j < 4; j++) q[k + j] = (byte) ((px[o + j] & 255) + (px[o + 4 + j] & 255) + (px[r + j] & 255) + (px[r + 4 + j] & 255) + 2 >> 2);
                }
                px = q;
            }
            return new Picture(n, mips);
        }
    }

    // ------------------------------------------------------------------ maillage
    /** Sommets uniques (peau calculee une seule fois par image) puis quads ranges par groupe. */
    static final class Mesh {
        final int u, n;
        final String[] groups;
        final float[] p, w, flex, uv;
        final byte[] nor, ao, g, two, mask, turn;
        final int[] b0, b1, ix, vFrom, vTo, qFrom, qTo;
        final int[] rest0, rest1; // occultation + position au repos, prets pour le sommet
        private static Mesh instance;

        static Mesh get() {
            if (instance == null) try { instance = new Mesh(); } catch (Exception e) { throw new IllegalStateException("uriel.mesh", e); }
            return instance;
        }

        private Mesh() throws Exception {
            byte[] vg;
            try (DataInputStream in = UraniumRig.open("/assets/uranium/rig/uriel.mesh")) {
                if (in.readInt() != 0x55524D32) throw new java.io.IOException("ancien maillage");
                u = in.readInt();
                n = in.readInt();
                groups = new String[in.readUnsignedShort()];
                for (int i = 0; i < groups.length; i++) groups[i] = in.readUTF();
                p = new float[u * 3];
                w = new float[u];
                flex = new float[u];
                nor = new byte[u * 3];
                ao = new byte[u];
                b0 = new int[u];
                b1 = new int[u];
                vg = new byte[u];
                for (int i = 0; i < p.length; i++) p[i] = in.readFloat();
                in.readFully(nor);
                for (int i = 0; i < u; i++) b0[i] = in.readUnsignedShort() * 12;
                for (int i = 0; i < u; i++) b1[i] = in.readUnsignedShort() * 12;
                for (int i = 0; i < u; i++) w[i] = in.readUnsignedByte() / 255f;
                for (int i = 0; i < u; i++) flex[i] = in.readUnsignedByte() / 8f;
                in.readFully(ao);
                in.readFully(vg);
                ix = new int[n * 4];
                uv = new float[n * 8];
                g = new byte[n];
                two = new byte[n];
                mask = new byte[n];
                turn = new byte[n];
                for (int i = 0; i < ix.length; i++) ix[i] = in.readInt();
                for (int i = 0; i < uv.length; i++) uv[i] = in.readUnsignedShort() / 65535f;
                in.readFully(g);
                in.readFully(two);
                in.readFully(mask);
            }
            vFrom = new int[groups.length];
            vTo = new int[groups.length];
            qFrom = new int[groups.length];
            qTo = new int[groups.length];
            for (int i = u - 1; i >= 0; i--) { vFrom[vg[i]] = i; if (vTo[vg[i]] == 0) vTo[vg[i]] = i + 1; }
            for (int i = n - 1; i >= 0; i--) { qFrom[g[i]] = i; if (qTo[g[i]] == 0) qTo[g[i]] = i + 1; }
            rest0 = new int[u];
            rest1 = new int[u];
            for (int i = 0; i < u; i++) {
                rest0[i] = ao[i] & 255 | Math.round(p[i * 3 + 1] * 8) << 16;
                rest1[i] = Math.round(p[i * 3] * 8) & 0xFFFF | Math.round(p[i * 3 + 2] * 8) << 16;
            }
            for (int q = 0; q < n; q++) { // sens de la face par rapport a la normale
                int a = ix[q * 4] * 3, b = ix[q * 4 + 1] * 3, c = ix[q * 4 + 2] * 3, d = ix[q * 4 + 3] * 3;
                float ux = p[c] - p[a], uy = p[c + 1] - p[a + 1], uz = p[c + 2] - p[a + 2], vx = p[d] - p[b], vy = p[d + 1] - p[b + 1], vz = p[d + 2] - p[b + 2];
                float nx = uy * vz - uz * vy, ny = uz * vx - ux * vz, nz = ux * vy - uy * vx, s = 0;
                for (int i : new int[]{a, b, c, d}) s += nx * nor[i] + ny * nor[i + 1] + nz * nor[i + 2];
                turn[q] = (byte) (s < 0 ? -1 : 1);
            }
        }

        int group(String s) { for (int i = 0; i < groups.length; i++) if (groups[i].equals(s)) return i; return -1; }

        /** Peau des groupes visibles : positions en blocs et normales, dans le repere du monde (rotation cy, sy) par rapport a l'entite. */
        void skin(float[] M, long groups, float[] bend, float cy, float sy, float[] vp, float[] vn) {
            int wa = group("wA"), wb = group("wB");
            for (int gr = 0; gr < this.groups.length; gr++) {
                if ((groups >> gr & 1) == 0) continue;
                int wi = gr == wa ? 0 : gr == wb ? 2 : 4;
                for (int v = vFrom[gr], e = vTo[gr]; v < e; v++) {
                    int c = v * 3, k = b0[v];
                    float x = p[c], y = p[c + 1], z = p[c + 2], nx = nor[c], ny = nor[c + 1], nz = nor[c + 2], fx = flex[v], t = w[v];
                    if (fx > 0 && bend != null) z += fx * bend[wi + (x > 0 ? 0 : 1)] * 1.25f;
                    float m0 = M[k], m1 = M[k + 1], m2 = M[k + 2], m3 = M[k + 3], m4 = M[k + 4], m5 = M[k + 5], m6 = M[k + 6], m7 = M[k + 7], m8 = M[k + 8], m9 = M[k + 9], ma = M[k + 10], mb = M[k + 11];
                    if (t < 0.999f) {
                        int j = b1[v];
                        float s = 1 - t;
                        m0 = m0 * t + M[j] * s; m1 = m1 * t + M[j + 1] * s; m2 = m2 * t + M[j + 2] * s; m3 = m3 * t + M[j + 3] * s;
                        m4 = m4 * t + M[j + 4] * s; m5 = m5 * t + M[j + 5] * s; m6 = m6 * t + M[j + 6] * s; m7 = m7 * t + M[j + 7] * s;
                        m8 = m8 * t + M[j + 8] * s; m9 = m9 * t + M[j + 9] * s; ma = ma * t + M[j + 10] * s; mb = mb * t + M[j + 11] * s;
                    }
                    float X = (m0 * x + m1 * y + m2 * z + m3) / 16, Z = (m8 * x + m9 * y + ma * z + mb) / 16, A = m0 * nx + m1 * ny + m2 * nz, B = m4 * nx + m5 * ny + m6 * nz, C = m8 * nx + m9 * ny + ma * nz, l = (float) (1 / Math.sqrt(A * A + B * B + C * C + 1e-6f));
                    vp[c] = X * cy - Z * sy;
                    vp[c + 1] = (m4 * x + m5 * y + m6 * z + m7) / 16;
                    vp[c + 2] = X * sy + Z * cy;
                    vn[c] = (A * cy - C * sy) * l;
                    vn[c + 1] = B * l;
                    vn[c + 2] = (A * sy + C * cy) * l;
                }
            }
        }

        /** Silhouette de lumiere : la matiere, dessinee en additif d'une seule couleur. */
        void echo(PoseStack.Pose pose, VertexConsumer vc, float[] vp, long groups, int bit, int color, float ex, float ey, float ez) {
            float s = ex == 0 && ey == 0 && ez == 0 ? 1 : 0.9985f, u = 1 - s; // a peine devant la matiere
            for (int gr = 0; gr < this.groups.length; gr++) {
                if ((groups >> gr & 1) == 0) continue;
                for (int q = qFrom[gr], e = qTo[gr]; q < e; q++) if ((mask[q] & bit) != 0) for (int i = 0; i < 4; i++) {
                    int o = ix[q * 4 + i] * 3, t = q * 8 + i * 2;
                    vc.addVertex(pose, vp[o] * s + ex * u, vp[o + 1] * s + ey * u, vp[o + 2] * s + ez * u).setUv(uv[t], uv[t + 1]).setColor(color);
                }
            }
        }

        /** Envoie les quads : bit = matiere (1 a 8) ou pure lumiere (16 a 128). eye : oeil dans le repere des sommets ; flat = dans un ecran (pas de relief). */
        void emit(PoseStack.Pose pose, VertexConsumer vc, float[] vp, float[] vn, long groups, int bit, float ex, float ey, float ez, int color, float melt, boolean flat) { emit(pose, vc, vp, vn, groups, bit, ex, ey, ez, color, melt, flat, false); }

        void emit(PoseStack.Pose pose, VertexConsumer vc, float[] vp, float[] vn, long groups, int bit, float ex, float ey, float ez, int color, float melt, boolean flat, boolean hollow) {
            org.joml.Matrix4f m = pose.pose();
            org.joml.Matrix3f r = pose.normal();
            boolean glow = bit >= 16;
            for (int gr = 0; gr < this.groups.length; gr++) {
                if ((groups >> gr & 1) == 0) continue;
                for (int q = qFrom[gr], e = qTo[gr]; q < e; q++) {
                    if ((mask[q] & bit) == 0 || melt > 0 && (q * 7919L % 997) / 997f <= melt) continue;
                    int a = ix[q * 4] * 3, b = ix[q * 4 + 1] * 3, c = ix[q * 4 + 2] * 3, d = ix[q * 4 + 3] * 3;
                    float sg = 1;
                    if (!glow) {
                        float ux = vp[c] - vp[a], uy = vp[c + 1] - vp[a + 1], uz = vp[c + 2] - vp[a + 2], vx = vp[d] - vp[b], vy = vp[d + 1] - vp[b + 1], vz = vp[d + 2] - vp[b + 2];
                        float s = ((uy * vz - uz * vy) * (ex - (vp[a] + vp[c]) * 0.5f) + (uz * vx - ux * vz) * (ey - (vp[a + 1] + vp[c + 1]) * 0.5f) + (ux * vy - uy * vx) * (ez - (vp[a + 2] + vp[c + 2]) * 0.5f)) * turn[q];
                        if (s < 0) { if (two[q] == 0 && !hollow) continue; sg = -1; }
                    }
                    for (int i = 0; i < 4; i++) {
                        int v = ix[q * 4 + i], o = v * 3, t = q * 8 + i * 2;
                        float x = vp[o], y = vp[o + 1], z = vp[o + 2], X = m.m00() * x + m.m10() * y + m.m20() * z + m.m30(), Y = m.m01() * x + m.m11() * y + m.m21() * z + m.m31(), Z = m.m02() * x + m.m12() * y + m.m22() * z + m.m32();
                        if (glow) { vc.addVertex(X, Y, Z).setUv(uv[t], uv[t + 1]).setColor(color); continue; }
                        float nx = vn[o] * sg, ny = vn[o + 1] * sg, nz = vn[o + 2] * sg;
                        if (!flat) { float A = r.m00() * nx + r.m10() * ny + r.m20() * nz, B = r.m01() * nx + r.m11() * ny + r.m21() * nz, C = r.m02() * nx + r.m12() * ny + r.m22() * nz; nx = A; ny = B; nz = C; }
                        vc.addVertex(X, Y, Z, color, uv[t], uv[t + 1], flat ? rest0[v] + 1000 : rest0[v], rest1[v], nx, ny, nz);
                    }
                }
            }
        }
    }

    /** Tissus (cheveux, etoffe, chaine, panache) : gravite, rappel, amorti, vent ; puis gravite par phase. */
    static final double[][] SET = {{0.50, 0.060, 0.90, 0.10}, {0.72, 0.030, 0.90, 0.07}, {0.95, 0.010, 0.93, 0.025}, {0.34, 0.075, 0.90, 0.09}}, GRAV = {{0, 1, 0.35, -0.06, -0.22}, {0, 1, 0.45, 0.22, 0.12}, {0, 1, 0.75, 0.4, 0.5}, {0, 1, 1, 1, 1}};

    static final Map<Mob, Body> BODIES = new WeakHashMap<>();
    static Body body(Mob m) { return BODIES.computeIfAbsent(m, Body::new); }

    /** Etat d'affichage d'un Uriel. */
    static final class Body {
        final Mob mob;
        final UraniumRig rig = UraniumRig.get();
        final UraniumRig.Pose pose = rig.pose(), tick = rig.pose(), from = rig.pose(), other = rig.pose();
        UraniumRig.Clip clip = rig.clips.get("idle1");
        String name = "";
        double age, walk, walkO, fromAt = -99, fromLen = 4;
        float speed, speedO, lean, leanO, roll, rollO, hipYaw, hipYawO;
        final double[][] x, xp, xo;
        final double[] root0 = new double[3], root1 = new double[3];
        boolean ready;
        final float[] bend = new float[6], bendO = new float[6], bendV = new float[6];
        final Vec3[] tip = new Vec3[6];
        final UraniumBosses.Client.Seen right = new UraniumBosses.Client.Seen(), left = new UraniumBosses.Client.Seen();
        // resultat de la derniere image
        final float[] vp = new float[Mesh.get().u * 3], vn = new float[Mesh.get().u * 3], bow = new float[6];
        float ex, ey, ez;
        boolean flat;
        long groups;
        int phase = 1;
        float tint = 1, melt, dark, ember = 1, steel = -1;
        final ArrayDeque<Ghost> ghosts = new ArrayDeque<>();
        Vec3 lastPos, shown = Vec3.ZERO;
        /** Decalage de l'image : l'avance prevue par l'animation moins celle deja recue du serveur. Les pieds poses ne glissent pas. */
        Vec3 push = Vec3.ZERO, pushO = Vec3.ZERO;
        double gone, slack = 1;
        int frame = -1;
        float shownYaw;

        record Ghost(float[] p, long groups, Vec3 at, double born) {}

        Body(Mob m) {
            mob = m;
            int c = rig.chains.length;
            x = new double[c][];
            xp = new double[c][];
            xo = new double[c][];
            for (int i = 0; i < c; i++) { int n = (rig.chains[i].bones().length + 1) * 3; x[i] = new double[n]; xp[i] = new double[n]; xo[i] = new double[n]; }
        }

        static final String[] TORN = {"wA1L", "halo", "plu00", "plu20", "paL"};

        /** Nom de l'animation voulue et instant. */
        String want() {
            String c = UraniumCinema.Client.clip(mob);
            return c != null ? c : UraniumUriel.clip(UraniumBosses.attack(mob), UraniumBosses.phase(mob));
        }

        double time(double part) {
            double c = UraniumCinema.Client.clip(mob) != null ? UraniumCinema.Client.now(part) : -1;
            return c >= 0 ? c : model() ? mob.tickCount : age + part;
        }

        /** Vitrine de l'arbre technologique : l'entite n'est dans aucun monde, elle ne vit pas. */
        boolean model() { return !mob.isAddedToLevel(); }

        void clientTick() {
            String w = want();
            UraniumRig.Clip c = rig.clips.get(w);
            if (c == null) c = rig.clips.get("idle1");
            if (!w.equals(name)) {
                boolean cut = UraniumCinema.Client.clip(mob) != null || name.isEmpty() || UraniumCinema.Client.CINES.containsKey(name);
                from.copy(pose);
                fromAt = cut ? -99 : UraniumBosses.Client.clock;
                fromLen = c.loop ? 7 : 4.5;
                name = w;
                clip = c;
                age = 0;
            } else age++;
            if (UraniumBosses.attack(mob) == UraniumUriel.GRAB4) inhale();
            Vec3 v = mob.position().subtract(new Vec3(mob.xo, mob.yo, mob.zo));
            float yaw = mob.yBodyRot;
            Vec3 f = UraniumBosses.dir(yaw);
            double fw = v.x * f.x + v.z * f.z, sd = v.x * f.z - v.z * f.x;
            boolean ground = UraniumBosses.phase(mob) <= 1, idle = c.loop;
            pushO = push;
            if (c.go.length > 0 && !model() && UraniumCinema.Client.clip(mob) == null) {
                gone = (age == 0 ? 0 : gone) + fw;
                int i = (int) Math.min(age, c.go.length - 1), n = Math.min(i + 1, c.go.length - 1);
                slack = Math.max(Math.max(1, slack * 0.82), 1 + 4.5 * Math.abs(c.go[n] - c.go[i]));
                push = f.scale(Mth.clamp(c.go[n] - gone, -slack, slack));
            } else push = push.scale(0.72);
            speedO = speed;
            speed += ((float) Math.min(0.5, Math.hypot(v.x, v.z)) - speed) * 0.35f;
            walkO = walk;
            walk += (fw < -0.02 ? -1 : 1) * speed / 0.104;
            hipYawO = hipYaw;
            float hy = !ground || speed < 0.03 ? 0 : (float) Math.toDegrees(Math.atan2(sd, Math.abs(fw))) * (fw < -0.02 ? -1 : 1);
            hipYaw += (Mth.clamp(hy, -55, 55) - hipYaw) * 0.25f;
            leanO = lean;
            rollO = roll;
            lean += ((ground || !idle ? 0 : (float) Mth.clamp(fw * 60, -14, 28)) - lean) * 0.18f;
            roll += ((ground || !idle ? 0 : (float) Mth.clamp(sd * 55, -20, 20)) - roll) * 0.18f;
            phase = UraniumCinema.Client.look(mob, UraniumBosses.phase(mob));
            Atlas.ahead(Math.max(1, phase));
            build(tick, time(0), 0);
            Vec3 mark = UraniumCinema.Client.place(mob);
            simulate(tick, mark != null ? mark : mob.position().add(push), mark != null ? 0 : yaw);
            // trainees
            blades(yaw);
            if (UraniumBosses.phase(mob) >= 3 && lastPos != null && mob.position().distanceTo(lastPos) > 0.75 && mob.position().distanceTo(lastPos) < 6) ghost();
            while (!ghosts.isEmpty() && UraniumBosses.Client.clock - ghosts.peekFirst().born > 9) ghosts.pollFirst();
            lastPos = mob.position();
        }

        /** Prise de la forme 4 : les ailes aspirent. Calcule chez le joueur, pour que ses pas restent fluides ; en courant a l'oppose, on s'en sort. */
        void inhale() {
            var p = net.minecraft.client.Minecraft.getInstance().player;
            if (p == null || model() || age < 24 || age > 72 || p.isCreative() || p.isSpectator()) return;
            double x = mob.getX() - p.getX(), z = mob.getZ() - p.getZ(), d = Math.hypot(x, z);
            if (d < 1.5 || d > 20) return;
            double k = (0.030 + 0.045 * (age - 24) / 48.0) * (p.onGround() ? 1 : 0.22) * (d > 15 ? (20 - d) / 5 : 1);
            p.push(x / d * k, 0, z / d * k);
        }

        void ghost() {
            Mesh m = Mesh.get();
            long g = 0;
            for (String s : new String[]{"body", "hair", "etof", "bijo", "epee", "epe2"}) g |= 1L << m.group(s);
            ghosts.addLast(new Ghost(vp.clone(), g & groups, lastPos, UraniumBosses.Client.clock));
            while (ghosts.size() > 4) ghosts.pollFirst();
        }

        void blades(float yaw) {
            boolean two = UraniumBosses.phase(mob) >= 4;
            for (int h = 0; h < (two ? 2 : 1); h++) {
                UraniumBosses.Client.Seen s = h == 0 ? right : left;
                if (!clip.loop && mob.isAlive()) for (int j = 0; j < 8; j++) {
                    double k = j / 8.0;
                    Vec3 pos = new Vec3(Mth.lerp(k, mob.xo, mob.getX()), Mth.lerp(k, mob.yo, mob.getY()), Mth.lerp(k, mob.zo, mob.getZ())).add(pushO.lerp(push, k));
                    float y = Mth.rotLerp((float) k, mob.yBodyRotO, yaw);
                    double t = time(0) + k, st = UraniumUriel.reach(UraniumBosses.attack(mob), t);
                    Vec3 g = rig.blade(clip, t, h, false, 1, pos, y), p = rig.blade(clip, t, h, true, st, pos, y);
                    UraniumBosses.Client.Sample q = s.trail.peekLast();
                    s.trail.addLast(new UraniumBosses.Client.Sample(UraniumBosses.Client.clock + 1 + k, g, p, q == null ? 0 : (float) (q.p().distanceTo(p) * 8 / st)));
                }
                while (!s.trail.isEmpty() && UraniumBosses.Client.clock - s.trail.peekFirst().at() > 6) s.trail.pollFirst();
            }
        }

        // -------------------------------------------------------------- pose
        static void turn(float[] q, int i, double ax, double ay, double az, double deg, boolean before) {
            double h = Math.toRadians(deg) / 2, s = Math.sin(h), x = ax * s, y = ay * s, z = az * s, w = Math.cos(h), a = q[i], b = q[i + 1], c = q[i + 2], d = q[i + 3];
            if (before) { double t = x; x = a; a = t; t = y; y = b; b = t; t = z; z = c; c = t; t = w; w = d; d = t; double nx = d * x + a * w + b * z - c * y, ny = d * y - a * z + b * w + c * x, nz = d * z + a * y - b * x + c * w, nw = d * w - a * x - b * y - c * z; q[i] = (float) nx; q[i + 1] = (float) ny; q[i + 2] = (float) nz; q[i + 3] = (float) nw; return; }
            double nx = d * x + a * w + b * z - c * y, ny = d * y - a * z + b * w + c * x, nz = d * z + a * y - b * x + c * w, nw = d * w - a * x - b * y - c * z;
            q[i] = (float) nx;
            q[i + 1] = (float) ny;
            q[i + 2] = (float) nz;
            q[i + 3] = (float) nw;
        }

        static void mix(UraniumRig.Pose a, UraniumRig.Pose b, float t, UraniumRig.Pose o) {
            for (int i = 0; i < a.q.length; i += 4) UraniumRig.slerp(a.q, i, b.q, i, t, o.q, i);
            for (int i = 0; i < a.p.length; i++) { o.p[i] = a.p[i] + (b.p[i] - a.p[i]) * t; o.k[i] = a.k[i] + (b.k[i] - a.k[i]) * t; }
        }

        void build(UraniumRig.Pose o, double t, float part) {
            rig.sample(clip, t, o);
            if (name.equals("idle1")) {
                float s = Mth.clamp((Mth.lerp(part, speedO, speed) - 0.02f) / 0.05f, 0, 1);
                if (s > 0) { rig.sample(rig.clips.get("marche"), Mth.lerp(part, walkO, walk), other); mix(o, other, s * s * (3 - 2 * s), o); }
                turn(o.q, rig.bone("hips") * 4, 0, 1, 0, Mth.lerp(part, hipYawO, hipYaw) * s, false);
            }
            float ln = Mth.lerp(part, leanO, lean), rl = Mth.lerp(part, rollO, roll);
            if (Math.abs(ln) + Math.abs(rl) > 0.1) { int b = rig.bone("body") * 4; turn(o.q, b, 1, 0, 0, ln, true); turn(o.q, b, 0, 0, 1, -rl, true); }
            double f = (UraniumBosses.Client.clock + part - fromAt) / fromLen;
            if (f < 1) { float u = (float) Mth.clamp(f, 0, 1); u = u * u * (3 - 2 * u); mix(from, o, u, o); }
            // anneaux : trois axes differents
            double a = (UraniumBosses.Client.clock + part) * 3;
            ring(o, "ri1", 0, a, 0, 12, 0, 0);
            ring(o, "ri2", a * 0.8 + 30, 0, 1, 35, 0, 1);
            ring(o, "ri3", 0, -a * 0.6 + 60, 2, 64, 24, 0);
            ring(o, "ec1", 0, a * 0.45, 0, 6, 0, 0);
            ring(o, "ec2", 0, -a * 0.32 + 40, 0, -5, 0, 0);
            ring(o, "ec3", 0, a * 0.22 + 90, 0, 4, 0, 0);
            if (!UraniumCinema.Client.CINES.containsKey(name) || name.startsWith("juge")) face(o, UraniumBosses.Client.clock + part);
            UraniumCinema.Client.prop(this, o, t);
            if (UraniumBosses.wreck(mob)) { // une aile sur deux, plus de halo, la nuque cassee
                for (String s : TORN) { int b = rig.bone(s) * 3; o.k[b] = o.k[b + 1] = o.k[b + 2] = 0.001f; }
                double now = UraniumBosses.Client.clock + part, j = Math.sin(now * 2.7) * Math.pow(Math.max(0, Math.sin(now * 0.13)), 18);
                turn(o.q, rig.bone("head") * 4, 0, 0, 1, 26 + 12 * j, false);
                turn(o.q, rig.bone("chest") * 4, 0, 0, 1, -8 + 5 * j, false);
                if (UraniumBosses.poise(mob) == UraniumBosses.COWER) { // devant son pere : il se couvre la tete
                    double q = Math.sin(now * 2.9) * 3;
                    turn(o.q, rig.bone("chest") * 4, 1, 0, 0, 36 + q, false);
                    turn(o.q, rig.bone("head") * 4, 1, 0, 0, 18, false);
                    for (int s = -1; s <= 1; s += 2) { int u = rig.bone(s > 0 ? "uaL" : "uaR") * 4; turn(o.q, u, 1, 0, 0, -118 + q * 2, false); turn(o.q, u, 0, 0, 1, -s * 26, false); }
                }
            }
            rig.fk(o);
        }

        /** Visage hors film : l'ange chante les yeux clos (2), puis nous regarde (3 et 4). */
        void face(UraniumRig.Pose o, double t) {
            int ph = Math.max(1, phase);
            double open = ph < 3 ? 0 : 1, j = ph == 2 ? 0.30 * Math.max(0, Math.sin(t * 0.06)) * (0.6 + 0.4 * Math.sin(t * 0.31)) : ph == 4 ? 0.12 + 0.05 * Math.sin(t * 0.4) : 0;
            if (ph == 3) open *= 1 - Math.max(0, 1 - Math.abs(t % 74 - 3) / 2.2);
            double lx = ph >= 3 ? 9 * Math.sin(t * 0.05) : 0, ly = 3 * Math.sin(t * 0.037);
            only(o, "jaw", 1, 0, 0, 13 * j);
            for (String c : new String[]{"L", "R"}) {
                only(o, "oe" + c, 0, 1, 0, lx);
                turn(o.q, rig.bone("oe" + c) * 4, 1, 0, 0, -ly, false);
                only(o, "li" + c, 1, 0, 0, -52 * open);
            }
        }

        void only(UraniumRig.Pose o, String n, double x, double y, double z, double deg) {
            int i = rig.bone(n) * 4;
            o.q[i] = o.q[i + 1] = o.q[i + 2] = 0;
            o.q[i + 3] = 1;
            turn(o.q, i, x, y, z, deg, false);
        }

        void ring(UraniumRig.Pose o, String n, double rx, double ry, int kind, double fix, double rz, int d) {
            int i = rig.bone(n) * 4;
            o.q[i] = o.q[i + 1] = o.q[i + 2] = 0;
            o.q[i + 3] = 1;
            if (kind == 0) { turn(o.q, i, 0, 1, 0, ry, false); turn(o.q, i, 1, 0, 0, fix, false); }
            else if (kind == 1) { turn(o.q, i, 1, 0, 0, rx, false); turn(o.q, i, 0, 1, 0, fix, false); }
            else { turn(o.q, i, 0, 0, 1, rz, false); turn(o.q, i, 0, 1, 0, ry, false); turn(o.q, i, 1, 0, 0, fix, false); }
        }

        // -------------------------------------------------------------- tissus
        /** m d'un os applique a un point (pixels, repere du modele). */
        static double[] at(float[] m, int bone, double x, double y, double z) {
            int k = bone * 12;
            return new double[]{m[k] * x + m[k + 1] * y + m[k + 2] * z + m[k + 3], m[k + 4] * x + m[k + 5] * y + m[k + 6] * z + m[k + 7], m[k + 8] * x + m[k + 9] * y + m[k + 10] * z + m[k + 11]};
        }

        static double[] mul(double[] r, double x, double y, double z) { return new double[]{r[0] * x + r[1] * y + r[2] * z, r[3] * x + r[4] * y + r[5] * z, r[6] * x + r[7] * y + r[8] * z}; }
        static double[] mulT(double[] r, double x, double y, double z) { return new double[]{r[0] * x + r[3] * y + r[6] * z, r[1] * x + r[4] * y + r[7] * z, r[2] * x + r[5] * y + r[8] * z}; }
        static double[] mm(double[] a, double[] b) { double[] o = new double[9]; for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) o[i * 3 + j] = a[i * 3] * b[j] + a[i * 3 + 1] * b[3 + j] + a[i * 3 + 2] * b[6 + j]; return o; }

        static double[] rot(float[] m, int bone) { int k = bone * 12; double s = 1 / Math.sqrt(m[k] * m[k] + m[k + 4] * m[k + 4] + m[k + 8] * m[k + 8] + 1e-12); return new double[]{m[k] * s, m[k + 1] * s, m[k + 2] * s, m[k + 4] * s, m[k + 5] * s, m[k + 6] * s, m[k + 8] * s, m[k + 9] * s, m[k + 10] * s}; }

        /** Rotation minimale de a vers b (unitaires). */
        static double[] mini(double[] a, double[] b) {
            double vx = a[1] * b[2] - a[2] * b[1], vy = a[2] * b[0] - a[0] * b[2], vz = a[0] * b[1] - a[1] * b[0], c = a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
            if (c < -0.9999) return new double[]{1, 0, 0, 0, -1, 0, 0, 0, -1};
            double k = 1 / (1 + c);
            return new double[]{1 - k * (vy * vy + vz * vz), -vz + k * vx * vy, vy + k * vx * vz, vz + k * vx * vy, 1 - k * (vx * vx + vz * vz), -vx + k * vy * vz, -vy + k * vx * vz, vx + k * vy * vz, 1 - k * (vx * vx + vy * vy)};
        }

        static double[] unit(double[] v) { double l = 1 / Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2] + 1e-18); return new double[]{v[0] * l, v[1] * l, v[2] * l}; }

        double[] rest(UraniumRig.Chain c, int i) {
            int n = c.bones().length, a = c.bones()[Math.min(i, n - 2)] * 3, b = c.bones()[Math.min(i, n - 2) + 1] * 3;
            double[] d = {rig.piv[b] - rig.piv[a], rig.piv[b + 1] - rig.piv[a + 1], rig.piv[b + 2] - rig.piv[a + 2]};
            if (i < n - 1) return d;
            d = unit(d);
            double l = c.len()[n - 1];
            return new double[]{d[0] * l, d[1] * l, d[2] * l};
        }

        static double[] yawMat(float yaw) { double a = Math.toRadians(yaw), c = Math.cos(a), s = Math.sin(a); return new double[]{c, 0, -s, 0, 1, 0, s, 0, c}; }

        /** Hauteur du sol sous le boss, en px du monde ; rien dans le vide. */
        double ground() {
            if (UraniumCinema.Client.of(mob)) { double t = UraniumCinema.Client.now(0); return UraniumCinema.Client.place(t) == 0 ? -1e9 : UraniumCinema.Client.origin(t).y * 16; }
            if (UraniumEmpyrean.in(mob.level())) return UraniumEmpyrean.origin(UraniumEmpyrean.arena(mob.getY())).y * 16;
            return mob.onGround() ? mob.getY() * 16 : -1e9;
        }

        void simulate(UraniumRig.Pose o, Vec3 pos, float yaw) {
            double ground = ground();
            double[] rw = yawMat(yaw), pw = {pos.x * 16, pos.y * 16, pos.z * 16};
            System.arraycopy(root1, 0, root0, 0, 3);
            System.arraycopy(pw, 0, root1, 0, 3);
            boolean fresh = !ready || Math.abs(root0[0] - pw[0]) + Math.abs(root0[1] - pw[1]) + Math.abs(root0[2] - pw[2]) > 56;
            ready = true;
            double[][] legs = new double[8][];
            int li = 0;
            for (String s : new String[]{"L", "R"}) {
                double[] h = joint(o, "th" + s), k = joint(o, "sh" + s), a = joint(o, "ft" + s);
                legs[li++] = h;
                legs[li++] = k;
                legs[li++] = k;
                legs[li++] = a;
            }
            int hips = rig.bone("hips");
            double[] bR = rot(o.m, hips), bp = at(o.m, hips, rig.piv[hips * 3], rig.piv[hips * 3 + 1], rig.piv[hips * 3 + 2]);
            for (int i = 0; i < 8; i++) legs[i] = mulT(bR, legs[i][0] - bp[0], legs[i][1] - bp[1], legs[i][2] - bp[2]);
            int chest = rig.bone("chest");
            double[] cR = rot(o.m, chest), cp = at(o.m, chest, rig.piv[chest * 3], rig.piv[chest * 3 + 1], rig.piv[chest * 3 + 2]);
            int skull = rig.bone("head");
            double[] hR = rot(o.m, skull), hp = at(o.m, skull, rig.piv[skull * 3], rig.piv[skull * 3 + 1], rig.piv[skull * 3 + 2]);
            double dt = 1 / 3.0;
            for (int q = 0; q < rig.chains.length; q++) {
                UraniumRig.Chain c = rig.chains[q];
                int n = c.bones().length, par = rig.parent[c.bones()[0]], kd = c.kind();
                double[] X = x[q], P = xp[q], a = at(o.m, par, rig.piv[c.bones()[0] * 3], rig.piv[c.bones()[0] * 3 + 1], rig.piv[c.bones()[0] * 3 + 2]), w = mul(rw, a[0], a[1], a[2]);
                for (int i = 0; i < 3; i++) w[i] += pw[i];
                double[] W = mm(rw, rot(o.m, par));
                double[][] r = new double[n][];
                for (int i = 0; i < n; i++) r[i] = rest(c, i);
                if (fresh) {
                    System.arraycopy(w, 0, X, 0, 3);
                    for (int i = 0; i < n; i++) { double[] d = mul(W, r[i][0], r[i][1], r[i][2]); for (int j = 0; j < 3; j++) X[(i + 1) * 3 + j] = X[i * 3 + j] + d[j]; }
                    System.arraycopy(X, 0, P, 0, X.length);
                }
                System.arraycopy(X, 0, xo[q], 0, X.length);
                boolean braid = c.side() == 3, mane = kd == 0 && !braid && phase > 1; // nattes de devant : elles pendent toujours ; criniere : jamais devant le visage
                double[] base = braid ? mm(rw, cR) : W;
                double g = SET[kd][0] * (braid || c.side() == 4 ? Math.max(0.9, GRAV[kd][Mth.clamp(phase, 1, 4)]) : GRAV[kd][Mth.clamp(phase, 1, 4)]), kk = 1 - Math.pow(1 - SET[kd][1], dt), da = Math.pow(braid ? 0.84 : SET[kd][2], dt), wi = SET[kd][3];
                double[] o0 = {X[0], X[1], X[2]};
                for (int step = 1; step <= (fresh ? 30 : 3); step++) {
                    double st = UraniumBosses.Client.clock + step * dt;
                    for (int i = 0; i < X.length; i++) { double v = (X[i] - P[i]) * da; P[i] = X[i]; X[i] += v; }
                    for (int j = 0; j < 3; j++) X[j] = o0[j] + (w[j] - o0[j]) * Math.min(1, step / 3.0);
                    double[] R = base;
                    for (int i = 1; i <= n; i++) {
                        int b = i * 3;
                        double e = (0.4 + i * 0.25) * dt * dt;
                        X[b] += wi * Math.sin(st * 0.11 + i * 0.9 + q) * e;
                        X[b + 1] += -g * dt * dt + wi * 0.35 * Math.sin(st * 0.17 + i + q * 2) * e;
                        X[b + 2] += wi * Math.cos(st * 0.13 + i * 0.8 + q * 1.7) * e;
                        double[] tg = mul(R, r[i - 1][0], r[i - 1][1], r[i - 1][2]);
                        for (int j = 0; j < 3; j++) X[b + j] += (X[b - 3 + j] + tg[j] - X[b + j]) * kk;
                        if (Math.abs(c.side()) == 1 || c.sx() != 0) {
                            double[] pm = mulT(rw, X[b] - pw[0], X[b + 1] - pw[1], X[b + 2] - pw[2]), l = mulT(bR, pm[0] - bp[0], pm[1] - bp[1], pm[2] - bp[2]);
                            for (int s = 0; s < 4; s++) {
                                double[] h = legs[s * 2], k = legs[s * 2 + 1];
                                double d = k[1] - h[1], r0 = s % 2 == 0 ? 5.6 : 5.0, r1 = s % 2 == 0 ? 5.0 : 4.0;
                                if (Math.abs(d) < 1e-3) continue;
                                double t = (l[1] - h[1]) / d;
                                if (t < -0.05 || t > 1.05) continue;
                                t = Mth.clamp(t, 0, 1);
                                double rr = r0 + (r1 - r0) * t, ex = h[0] + (k[0] - h[0]) * t, ez = h[2] + (k[2] - h[2]) * t;
                                if (c.side() > 0) l[2] = Math.max(l[2], ez + rr);
                                else if (c.side() < 0) l[2] = Math.min(l[2], ez - rr);
                                else if (ex * c.sx() > 0) l[0] = c.sx() * Math.max(l[0] * c.sx(), ex * c.sx() + rr * 0.85);
                            }
                            double[] u = mul(bR, l[0], l[1], l[2]), nx = mul(rw, u[0] + bp[0], u[1] + bp[1], u[2] + bp[2]);
                            for (int j = 0; j < 3; j++) { nx[j] += pw[j]; P[b + j] += (nx[j] - X[b + j]) * 0.92; X[b + j] = nx[j]; }
                        }
                        if (c.side() == 3) { // nattes : devant le buste
                            double[] pm = mulT(rw, X[b] - pw[0], X[b + 1] - pw[1], X[b + 2] - pw[2]), l = mulT(cR, pm[0] - cp[0], pm[1] - cp[1], pm[2] - cp[2]);
                            double hy = l[1] + rig.piv[chest * 3 + 1], hz = l[2] + rig.piv[chest * 3 + 2], front = bust(Math.min(hy, 89.5));
                            if (hy > 89.5) { // jamais plus haut que le menton
                                l[1] -= hy - 89.5;
                                hy = 89.5;
                                double[] u = mul(cR, l[0], l[1], l[2]), nx = mul(rw, u[0] + cp[0], u[1] + cp[1], u[2] + cp[2]);
                                for (int j = 0; j < 3; j++) { nx[j] += pw[j]; P[b + j] += (nx[j] - X[b + j]) * 0.9; X[b + j] = nx[j]; }
                            }
                            if (hy > 48 && hy < 87 && hz < front && Math.abs(l[0] + rig.piv[chest * 3]) < 11) {
                                double[] u = mul(cR, l[0], l[1], front - rig.piv[chest * 3 + 2]), nx = mul(rw, u[0] + cp[0], u[1] + cp[1], u[2] + cp[2]);
                                for (int j = 0; j < 3; j++) { nx[j] += pw[j]; P[b + j] += (nx[j] - X[b + j]) * 0.85; X[b + j] = nx[j]; }
                                l[2] = front - rig.piv[chest * 3 + 2];
                            }
                            double sg = c.name().endsWith("L") ? 1 : -1, hx = l[0] + rig.piv[chest * 3], lx = hy < 65 ? Mth.lerp((hy - 58) / 7, 2.5, 6.6) : hy < 78 ? 6.6 : Mth.lerp((hy - 78) / 6, 6.6, 4.6);
                            if (hy > 58 && hy < 84 && hx * sg < lx) { // de chaque cote du coeur, jamais devant
                                double[] u = mul(cR, sg * lx - rig.piv[chest * 3], l[1], l[2]), nx = mul(rw, u[0] + cp[0], u[1] + cp[1], u[2] + cp[2]);
                                for (int j = 0; j < 3; j++) { nx[j] += pw[j]; P[b + j] += (nx[j] - X[b + j]) * 0.9; X[b + j] = nx[j]; }
                            }
                        }
                        if (mane) {
                            double[] pm = mulT(rw, X[b] - pw[0], X[b + 1] - pw[1], X[b + 2] - pw[2]), l = mulT(hR, pm[0] - hp[0], pm[1] - hp[1], pm[2] - hp[2]);
                            double back = nape(l[1] + rig.piv[skull * 3 + 1]) - rig.piv[skull * 3 + 2];
                            if (l[2] > back) {
                                double[] u = mul(hR, l[0], l[1], back), nx = mul(rw, u[0] + hp[0], u[1] + hp[1], u[2] + hp[2]);
                                for (int j = 0; j < 3; j++) { nx[j] += pw[j]; P[b + j] += (nx[j] - X[b + j]) * 0.85; X[b + j] = nx[j]; }
                            }
                            pm = mulT(rw, X[b] - pw[0], X[b + 1] - pw[1], X[b + 2] - pw[2]); // elle reste dans le dos, ou passe par-dessus l'epaule
                            l = mulT(cR, pm[0] - cp[0], pm[1] - cp[1], pm[2] - cp[2]);
                            double hy = l[1] + rig.piv[chest * 3 + 1], back2 = -6.5 + 18.5 * Mth.clamp((Math.abs(l[0] + rig.piv[chest * 3]) - 9) / 7, 0, 1) - rig.piv[chest * 3 + 2];
                            if (hy > 44 && hy < 86 && l[2] > back2) {
                                double[] u = mul(cR, l[0], l[1], back2), nx = mul(rw, u[0] + cp[0], u[1] + cp[1], u[2] + cp[2]);
                                for (int j = 0; j < 3; j++) { nx[j] += pw[j]; P[b + j] += (nx[j] - X[b + j]) * 0.85; X[b + j] = nx[j]; }
                            }
                        }
                        double[] d = unit(new double[]{X[b] - X[b - 3], X[b + 1] - X[b - 2], X[b + 2] - X[b - 1]}), f = unit(mul(R, r[i - 1][0], r[i - 1][1], r[i - 1][2]));
                        double cs = f[0] * d[0] + f[1] * d[1] + f[2] * d[2], lim = c.side() == 4 ? (i == 0 ? -0.95 : 0.1) : c.kind() == 1 ? 0.25 : 0.1;
                        if (cs < lim) { double[] t = unit(new double[]{d[0] - f[0] * cs, d[1] - f[1] * cs, d[2] - f[2] * cs}); double sn = Math.sqrt(1 - lim * lim); d = new double[]{f[0] * lim + t[0] * sn, f[1] * lim + t[1] * sn, f[2] * lim + t[2] * sn}; }
                        double len = c.len()[i - 1], fy = ground + 0.5 + q % 5 * 0.22;
                        if (X[b - 2] + d[1] * len < fy) { // au sol : l'etoffe s'etale au lieu de le traverser
                            double dy = Mth.clamp((fy - X[b - 2]) / len, -1, 0.6), hx = d[0], hz = d[2], hl = Math.hypot(hx, hz);
                            if (hl < 0.05) { double[] m = mul(rw, bp[0], bp[1], bp[2]); hx = X[b - 3] - m[0] - pw[0]; hz = X[b - 1] - m[2] - pw[2]; hl = Math.max(1e-6, Math.hypot(hx, hz)); }
                            double sn = Math.sqrt(1 - dy * dy);
                            d = new double[]{hx / hl * sn, dy, hz / hl * sn};
                            P[b] += (X[b] - P[b]) * 0.5;
                            P[b + 2] += (X[b + 2] - P[b + 2]) * 0.5;
                        }
                        for (int j = 0; j < 3; j++) { double nx = X[b - 3 + j] + d[j] * len; P[b + j] += (nx - X[b + j]) * 0.30; X[b + j] = nx; }
                        R = mm(mini(f, d), R);
                    }
                }
                if (fresh) System.arraycopy(X, 0, xo[q], 0, X.length);
            }
            // souplesse des plumes : les pointes trainent derriere le battement
            String[] wn = {"wA", "wB", "wC"};
            for (int i = 0; i < 6; i++) {
                int b = rig.bone(wn[i / 2] + "3" + (i % 2 == 0 ? "L" : "R"));
                double[] t = at(o.m, b, rig.piv[b * 3] + (i % 2 == 0 ? 24 : -24), rig.piv[b * 3 + 1], rig.piv[b * 3 + 2]), z = rot(o.m, b);
                Vec3 v = new Vec3(t[0], t[1], t[2]);
                double s = tip[i] == null || fresh ? 0 : (v.x - tip[i].x) * z[2] + (v.y - tip[i].y) * z[5] + (v.z - tip[i].z) * z[8];
                tip[i] = v;
                bendO[i] = bend[i];
                bendV[i] = bendV[i] * 0.62f + (float) (Mth.clamp(-s * 0.16, -1.6, 1.6) - bend[i]) * 0.34f;
                bend[i] += bendV[i];
            }
        }

        /** Avancee du buste (px) selon la hauteur. */
        static double bust(double y) {
            double[] h = {50, 57, 64, 72, 77, 81, 86}, z = {6.2, 5.6, 7.0, 8.6, 7.4, 5.2, 3.0};
            if (y <= h[0]) return z[0];
            for (int i = 1; i < h.length; i++) if (y <= h[i]) return z[i - 1] + (z[i] - z[i - 1]) * (y - h[i - 1]) / (h[i] - h[i - 1]);
            return z[6];
        }

        /** Limite avant de la criniere (px, z de la tete) selon la hauteur. */
        static double nape(double y) { return y <= 70 ? 8 : y <= 84 ? 8 - (y - 70) * 6 / 14 : y <= 92 ? 2 - (y - 84) * 8.5 / 8 : y <= 125 ? -6.5 - (y - 92) * 2.5 / 33 : -9; }

        double[] joint(UraniumRig.Pose o, String n) { int i = rig.bone(n); return at(o.m, i, rig.piv[i * 3], rig.piv[i * 3 + 1], rig.piv[i * 3 + 2]); }

        /** Oriente les os des tissus d'apres les points simules. */
        void cloth(UraniumRig.Pose o, Vec3 pos, float yaw, float part) {
            double[] rw = yawMat(yaw), pw = {pos.x * 16, pos.y * 16, pos.z * 16};
            for (int q = 0; q < rig.chains.length; q++) {
                UraniumRig.Chain c = rig.chains[q];
                int n = c.bones().length, par = rig.parent[c.bones()[0]];
                double[] a = at(o.m, par, rig.piv[c.bones()[0] * 3], rig.piv[c.bones()[0] * 3 + 1], rig.piv[c.bones()[0] * 3 + 2]), R = rot(o.m, c.side() == 3 ? rig.bone("chest") : par), w = mul(rw, a[0], a[1], a[2]);
                double[] off = new double[3], prev = a;
                for (int j = 0; j < 3; j++) off[j] = w[j] + pw[j] - Mth.lerp(part, xo[q][j], x[q][j]);
                for (int i = 0; i < n; i++) {
                    double[] e = new double[3], r = rest(c, i);
                    for (int j = 0; j < 3; j++) e[j] = Mth.lerp(part, xo[q][(i + 1) * 3 + j], x[q][(i + 1) * 3 + j]) + off[j] - pw[j];
                    e = mulT(rw, e[0], e[1], e[2]);
                    double[] d = unit(new double[]{e[0] - prev[0], e[1] - prev[1], e[2] - prev[2]}), f = unit(mul(R, r[0], r[1], r[2]));
                    R = mm(mini(f, d), R);
                    int b = c.bones()[i], k = b * 12;
                    double px = rig.piv[b * 3], py = rig.piv[b * 3 + 1], pz = rig.piv[b * 3 + 2];
                    for (int j = 0; j < 3; j++) {
                        o.m[k + j * 4] = (float) R[j * 3];
                        o.m[k + j * 4 + 1] = (float) R[j * 3 + 1];
                        o.m[k + j * 4 + 2] = (float) R[j * 3 + 2];
                        o.m[k + j * 4 + 3] = (float) (prev[j] - (R[j * 3] * px + R[j * 3 + 1] * py + R[j * 3 + 2] * pz));
                    }
                    double l = c.len()[i];
                    prev = new double[]{prev[0] + d[0] * l, prev[1] + d[1] * l, prev[2] + d[2] * l};
                }
            }
        }

        // -------------------------------------------------------------- image
        void prepare(float part, Vec3 cam) {
            Mesh m = Mesh.get();
            Vec3 mark = UraniumCinema.Client.place(mob), pos = mark != null ? mark : mob.getPosition(part).add(pushO.lerp(push, part));
            boolean model = model();
            float yaw = model ? 180 + 24 * Mth.sin(mob.tickCount * 0.03f) : mark != null ? 0 : Mth.rotLerp(part, mob.yBodyRotO, mob.yBodyRot);
            if (model) cam = pos.add(0, 3, -400); // l'ecran regarde de face
            shown = pos;
            shownYaw = yaw;
            double t = time(part);
            phase = UraniumCinema.Client.look(mob, UraniumBosses.phase(mob));
            if (model) phase = Math.max(1, phase); // almanach et arbre : pas encore de phase, et « bit » vaudrait 1 << -1 : la vitrine restait vide
            build(pose, t, part);
            if (ready && !model) cloth(pose, pos, yaw, part);
            groups = UraniumCinema.Client.groups(mob, phase, name, t);
            melt = UraniumCinema.Client.melt(mob, part);
            dark = UraniumCinema.Client.dark(mob, part);
            ember = UraniumCinema.Client.ember(mob, part);
            steel = UraniumCinema.Client.steel(mob, part);
            tint = mob.hurtTime > 0 ? 0.72f : 1;
            double[] rw = yawMat(yaw);
            double[] eye = mulT(rw, (cam.x - pos.x) * 16, (cam.y - pos.y) * 16, (cam.z - pos.z) * 16);
            int an = m.group("anne");
            if (an >= 0 && (groups >> an & 1) != 0) for (int e : rig.eyes) gaze(pose, e, eye);
            for (int i = 0; i < 6; i++) bow[i] = Mth.lerp(part, bendO[i], bend[i]);
            m.skin(pose.m, groups, bow, (float) rw[0], (float) rw[6], vp, vn);
            float sc = mob.isAddedToLevel() ? mob.getScale() : 1;
            ex = (float) (cam.x - pos.x) / sc;
            ey = (float) (cam.y - pos.y) / sc;
            ez = (float) (cam.z - pos.z) / sc;
            flat = model;
        }

        void gaze(UraniumRig.Pose o, int bone, double[] eye) {
            double[] c = at(o.m, bone, rig.piv[bone * 3], rig.piv[bone * 3 + 1], rig.piv[bone * 3 + 2]), z = unit(new double[]{eye[0] - c[0], eye[1] - c[1], eye[2] - c[2]}), xx = unit(new double[]{z[2], 0, -z[0]});
            double[] y = {z[1] * xx[2] - z[2] * xx[1], z[2] * xx[0] - z[0] * xx[2], z[0] * xx[1] - z[1] * xx[0]};
            int k = bone * 12;
            double s = Math.sqrt(o.m[k] * o.m[k] + o.m[k + 4] * o.m[k + 4] + o.m[k + 8] * o.m[k + 8]), px = rig.piv[bone * 3], py = rig.piv[bone * 3 + 1], pz = rig.piv[bone * 3 + 2];
            for (int j = 0; j < 3; j++) {
                o.m[k + j * 4] = (float) (xx[j] * s);
                o.m[k + j * 4 + 1] = (float) (y[j] * s);
                o.m[k + j * 4 + 2] = (float) (z[j] * s);
                o.m[k + j * 4 + 3] = (float) (c[j] - s * (xx[j] * px + y[j] * py + z[j] * pz));
            }
        }

        void submit(PoseStack ps, SubmitNodeCollector c, Vec3 at) {
            Mesh m = Mesh.get();
            if (UraniumBosses.poise(mob) < 0) { long all = groups; int g4 = 1 << phase - 1; UraniumShade.put(c, ps, GHOST.apply(tex(phase, false)), (pose, vc) -> m.echo(pose, vc, vp, all, g4, 0xFF1F7F78, 0, 0, 0)); return; } // apparition
            if (UraniumBosses.wreck(mob)) { long all = groups; int cw = tint < 1 ? 0xFFFFB8B8 : 0xFFFFFFFF; UraniumShade.put(c, ps, ruin(), (pose, vc) -> m.emit(pose, vc, vp, vn, all, 8, ex, ey, ez, cw, 0.06f, flat, true)); return; }
            int bit = 1 << phase - 1, gl = 16 << phase - 1, lit = grey(1 - dark), cl = tint < 1 ? 0xFFFFB8B8 : lit;
            long arms = steel < 0 ? 0 : (1L << m.group("epee") | 1L << m.group("epe2")) & groups, most = groups & ~arms;
            UraniumShade.put(c, ps, matter(phase), (pose, vc) -> m.emit(pose, vc, vp, vn, most, bit, ex, ey, ez, cl, melt, flat));
            UraniumShade.put(c, ps, shine(phase), (pose, vc) -> m.emit(pose, vc, vp, vn, most, gl, ex, ey, ez, lit, melt, flat));
            if (dark * ember > 0.004f) { int gc = grey(dark * ember); UraniumShade.put(c, ps, shine(phase), (pose, vc) -> m.echo(pose, vc, vp, most, bit, gc, ex, ey, ez)); }
            if (arms != 0) { // lames eteintes, puis embrasees
                float k = 0.07f + 0.93f * Math.min(1, steel), more = Math.max(0, steel - k) + (steel < 1 ? 0.35f * steel : 0);
                UraniumShade.put(c, ps, matter(phase), (pose, vc) -> m.emit(pose, vc, vp, vn, arms, bit, ex, ey, ez, grey(k), melt, flat));
                if (more > 0.004f) UraniumShade.put(c, ps, shine(phase), (pose, vc) -> m.echo(pose, vc, vp, arms, bit, grey(more), ex, ey, ez));
            }
            for (Ghost g : ghosts) {
                float k = (float) Mth.clamp(1 - (UraniumBosses.Client.clock + UraniumBosses.Client.part() - g.born) / 9, 0, 1) * 0.47f;
                int hue = phase >= 4 ? 0xFFB060 : 0xC080FF, gc = 0xFF000000 | (int) ((hue >> 16 & 255) * k) << 16 | (int) ((hue >> 8 & 255) * k) << 8 | (int) ((hue & 255) * k);
                Vec3 d = g.at.subtract(at);
                ps.pushPose();
                ps.translate(d.x, d.y, d.z);
                UraniumShade.put(c, ps, GHOST.apply(tex(phase, false)), (pose, vc) -> m.echo(pose, vc, g.p, g.groups, bit, gc, 0, 0, 0));
                ps.popPose();
            }
        }

        static int grey(float k) { int v = (int) (255 * Mth.clamp(k, 0, 1)); return 0xFF000000 | v << 16 | v << 8 | v; }

        /** Point d'un os dans le monde, a la derniere image dessinee. */
        Vec3 socket(int bone, double ox, double oy, double oz, float part) { return UraniumRig.world(UraniumRig.point(rig, pose, bone, ox, oy, oz), shown, shownYaw); }
    }

    // ------------------------------------------------------------------ un groupe seul (epees en l'air, ailes portees par un joueur)
    /** m : 3x4 (lignes) du repere de l'os vers la scene, en blocs ; le pivot de l'os est l'origine. */
    static void group(PoseStack.Pose pose, VertexConsumer vc, int group, int phase, boolean glow, float[] piv, float[] m, int color) {
        Mesh me = Mesh.get();
        int from = me.vFrom[group], to = me.vTo[group], bit = (glow ? 16 : 1) << phase - 1;
        float[] vp = LONE.computeIfAbsent(group, k -> new float[][]{new float[me.u * 3], new float[me.u * 3]})[0], vn = LONE.get(group)[1];
        for (int v = from; v < to; v++) {
            int a = v * 3;
            float x = (me.p[a] - piv[0]) / 16, y = (me.p[a + 1] - piv[1]) / 16, z = (me.p[a + 2] - piv[2]) / 16, nx = me.nor[a], ny = me.nor[a + 1], nz = me.nor[a + 2];
            vp[a] = m[0] * x + m[1] * y + m[2] * z + m[3];
            vp[a + 1] = m[4] * x + m[5] * y + m[6] * z + m[7];
            vp[a + 2] = m[8] * x + m[9] * y + m[10] * z + m[11];
            if (glow) continue;
            float A = m[0] * nx + m[1] * ny + m[2] * nz, B = m[4] * nx + m[5] * ny + m[6] * nz, C = m[8] * nx + m[9] * ny + m[10] * nz, l = (float) (1 / Math.sqrt(A * A + B * B + C * C + 1e-9f));
            vn[a] = A * l;
            vn[a + 1] = B * l;
            vn[a + 2] = C * l;
        }
        me.emit(pose, vc, vp, vn, 1L << group, bit, 0, 0, 0, color, 0, false);
    }
    private static final Map<Integer, float[][]> LONE = new java.util.HashMap<>();

    // ------------------------------------------------------------------ musique et barre de vie
    static String music(Mob m) {
        UraniumBosses.Client.Seen s = UraniumBosses.Client.BOSSES.get(m);
        if (s == null || s.age < 6 && !UraniumCinema.Client.playing()) return ""; // pendant une cinematique, la musique part sur la premiere image
        int a = UraniumBosses.attack(m), ph = Mth.clamp(UraniumBosses.phase(m), 1, 4);
        boolean late = UraniumCinema.Client.playing() && UraniumBosses.Client.clock - UraniumCinema.Client.startClock - s.since > 200; // arrivee abregee
        return switch (a) {
            case UraniumUriel.INTRO -> late ? "uriel_phase1" : "uriel_intro";
            case UraniumUriel.TO2 -> "uriel_to2";
            case UraniumUriel.TO3 -> "uriel_to3";
            case UraniumUriel.TO4 -> "uriel_to4";
            case UraniumUriel.JUDGMENT -> UraniumCinema.Client.filming() ? "uriel_judgment" + (ph == 2 ? "" : ph) : "uriel_phase" + ph;
            case UraniumUriel.DEATH -> "uriel_requiem";
            default -> UraniumBosses.phase(m) == 0 ? "" : "uriel_phase" + ph;
        };
    }

    /** L'Empyree sans Uriel : silence, ou la fin du requiem. */
    static String quiet() { return UraniumBosses.Client.playing != null && UraniumBosses.Client.playing.id.equals("uriel_requiem") ? "uriel_requiem" : ""; }

    static final int[][] BAR = {{}, {0xFFF6DC, 0xF3C95C, 0xB9772A}, {0xF4FAFF, 0xA9CFF6, 0x4A78C8}, {0xFFE0FF, 0xD070FF, 0x6A22A8}, {0xFFFBE8, 0xFF9A2C, 0xC23A08}};

    static boolean bar(net.minecraft.client.gui.GuiGraphicsExtractor g, net.minecraft.client.gui.Font f, Mob m, UraniumBosses.Client.Seen s, int x, int y) {
        int a = UraniumBosses.attack(m), ph = Mth.clamp(UraniumBosses.phase(m), 1, 4), now = UraniumBosses.Client.clock;
        if (a == UraniumUriel.DEATH || UraniumBosses.phase(m) == 0) return false;
        boolean stun = a == UraniumUriel.KNEEL || a == UraniumUriel.FALL;
        double t = now + UraniumBosses.Client.part();
        float max = Math.max(1, m.getMaxHealth()), hp = Mth.clamp((s.hp - 1) / (max - 1), 0, 1), gh = Mth.clamp((s.ghost - 1) / (max - 1), 0, 1);
        int full = (int) Math.ceil(182 * hp), ghost = (int) Math.ceil(182 * gh);
        g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, UraniumBosses.Client.BAR, x - 12, y - 4, 0f, 0f, 206, 13, 206, 13, 256, 64, 0xFFFFFFFF);
        if (ghost > full) g.fill(x + full, y, x + ghost, y + 5, 0xE0B02020);
        int[] c = stun ? new int[]{0xFFFBE0, 0xFFD35A, 0xC0902C} : BAR[ph];
        for (int i = 0; i < 5; i++) if (full > 0) g.fill(x, y + i, x + full, y + i + 1, 0xFF000000 | (i == 0 ? c[0] : i < 3 ? UraniumBosses.Client.mix(c[0], c[1], i * 0.5) : UraniumBosses.Client.mix(c[1], c[2], (i - 2) * 0.5)));
        int sx = (int) (t * 2.4 % 300) - 30;
        for (int i = 0; i < 16; i++) { int px = sx + i; if (px >= 0 && px < full) g.fill(x + px, y, x + px + 1, y + 5, (int) (120 * (1 - Math.abs(i - 8) / 8f)) << 24 | 0xFFFFFF); }
        double hit = 1 - (t - s.sumAt) / 5;
        if (hit > 0 && hit <= 1 && full > 0) g.fill(x, y, x + full, y + 5, (int) (120 * hit) << 24 | 0xFFFFFF);
        int pw = stun ? 91 : (int) (91 * Mth.clamp(UraniumBosses.poise(m) / 100f, 0, 1));
        if (pw > 0) g.fill(x + 91 - pw, y + 10, x + 91 + pw, y + 12, stun ? (now / 3 % 2 == 0 ? 0xFFFFF3B0 : 0xFFE8B030) : 0xFFC0902C);
        // quatre losanges : les vies qui restent
        for (int i = 0; i < 4; i++) {
            int cx = x + 91 + (i - 2) * 14 + 7, cy = y + 17, on = i + 1 == ph ? 0xFF000000 | BAR[ph][1] : i + 1 < ph ? 0xFF3A2A20 : 0xFFB9A98A;
            for (int k = -2; k <= 2; k++) g.fill(cx - (2 - Math.abs(k)), cy + k, cx + 3 - Math.abs(k), cy + k + 1, on);
        }
        net.minecraft.network.chat.Component name = m.getDisplayName();
        g.text(f, name, x + 91 - f.width(name) / 2, y - 13, 0xFF000000 | UraniumBosses.Client.mix(BAR[ph][0], BAR[ph][1], 0.4), true);
        if (now - s.sumAt < 45 && s.sum >= 0.5f) g.text(f, "-" + Math.round(s.sum), x + 198, y - 1, 0xFFFFE08A, true);
        return true;
    }

    // ------------------------------------------------------------------ effets propres a Uriel
    /** Compteur d'images : sert a savoir si le jeu a deja dessine le boss. */
    static int frame;

    @SubscribeEvent
    public static void onGeometry(net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent e) {
        double now = UraniumBosses.Client.clock + UraniumBosses.Client.part();
        // Le jeu ne dessine pas une entite dont la portion de monde n'est pas encore calculee : pendant une cinematique, on la dessine nous-memes.
        if (UraniumCinema.Client.playing() && UraniumCinema.Client.boss() instanceof UrielEntity u && body(u).frame != frame) {
            Body b = body(u);
            Vec3 eye = e.getLevelRenderState().cameraRenderState.pos;
            if (b.name.isEmpty()) b.clientTick();
            b.prepare(UraniumBosses.Client.part(), eye);
            PoseStack ps = e.getPoseStack();
            ps.pushPose();
            ps.translate(b.shown.x - eye.x, b.shown.y - eye.y, b.shown.z - eye.z);
            b.submit(ps, e.getSubmitNodeCollector(), b.shown);
            ps.popPose();
        }
        frame++;
        java.util.List<UraniumBosses.Client.Live> live = new java.util.ArrayList<>(), swords = new java.util.ArrayList<>();
        for (UraniumBosses.Client.Live l : UraniumBosses.Client.LIVE) if (l.f().kind() == UraniumBosses.SWORD) swords.add(l); else if (l.f().kind() >= UraniumBosses.QUILL) live.add(l);
        java.util.List<Vec3[]> giants = new java.util.ArrayList<>();
        for (Map.Entry<Mob, Body> x : BODIES.entrySet()) {
            Body b = x.getKey().isRemoved() ? null : x.getValue();
            if (b == null || b.name.isEmpty() || UraniumBosses.attack(b.mob) != UraniumUriel.SPLIT) continue;
            double t = b.time(UraniumBosses.Client.part()), k = Math.max(Math.min((t - 20) / 14, (60 - t) / 7), Math.min((t - 64) / 12, (106 - t) / 7));
            if (k <= 0) continue;
            Vec3 g = b.socket(b.rig.bone("swR"), 0, 0, 6, 0), p = b.socket(b.rig.bone("swR"), 0, 0, 86, 0);
            giants.add(new Vec3[]{g, g.add(p.subtract(g).normalize().scale(4.8 + 33.5 * Math.min(1, k)))});
        }
        if (live.isEmpty() && swords.isEmpty() && giants.isEmpty()) return;
        Vec3 cam = e.getLevelRenderState().cameraRenderState.pos;
        var c = e.getSubmitNodeCollector();
        UraniumShade.put(c, e.getPoseStack(), LIGHT, (pose, vc) -> {
            UraniumCinema.Client.Ink p = new UraniumCinema.Client.Ink(pose, vc, cam);
            for (UraniumBosses.Client.Live l : live) effect(p, l, now);
            for (UraniumBosses.Client.Live l : swords) { double[] s = flight(l, now); if (s != null) UraniumCinema.Client.disc(p, new Vec3(s[0], s[1], s[2]), 1.3 * s[6], l.f().color(), 0.45, 10); }
            for (Vec3[] g : giants) {
                UraniumCinema.Client.cone(p, g[0], g[1], 0.95, 0.30, 0xFF7A20, 0.45, 0.25, 12);
                UraniumCinema.Client.cone(p, g[0], g[1], 0.55, 0.12, 0xFFD890, 0.8, 0.5, 10);
                UraniumCinema.Client.cone(p, g[0], g[1], 0.24, 0.05, 0xFFFFFF, 1, 1, 8);
            }
        });
        if (swords.isEmpty()) return;
        UraniumRig rig = UraniumRig.get();
        int b = rig.bone("swL"), gr = Mesh.get().group("epe2");
        float[] piv = {rig.piv[b * 3], rig.piv[b * 3 + 1], rig.piv[b * 3 + 2]};
        for (boolean glow : new boolean[]{false, true}) UraniumShade.put(c, e.getPoseStack(), glow ? shine(4) : matter(4), (pose, vc) -> {
            for (UraniumBosses.Client.Live l : swords) {
                double[] s = flight(l, now);
                if (s != null) UraniumCinema.Client.blade(pose, vc, cam, new Vec3(s[0], s[1], s[2]), new Vec3(-s[3], -s[4], -s[5]), 0, 0.72 * s[6], gr, piv, glow, 4);
            }
        });
    }

    /** Pointe (3), direction (3), taille d'une epee lancee. */
    static double[] flight(UraniumBosses.Client.Live l, double now) {
        UraniumBosses.Fx f = l.f();
        double age = now - l.born(), wait = f.dur() >> 8, life = f.dur() & 255, n = Math.sqrt(f.a() * f.a() + f.b() * f.b() + f.c() * f.c());
        if (age < 0 || age > wait + life || n < 1e-4) return null;
        double k = Math.max(0, age - wait) / life, back = age < wait ? 0.35 * Math.sin(Math.min(1, age / Math.max(1, wait)) * Math.PI / 2) : 0;
        return new double[]{f.x() + f.a() * k - f.a() / n * back, f.y() + f.b() * k - f.b() / n * back, f.z() + f.c() * k - f.c() / n * back, f.a() / n, f.b() / n, f.c() / n, Math.min(1, age / 5) * Math.min(1, (wait + life - age) / 2 + 0.2)};
    }

    static void ribbon(UraniumCinema.Client.Ink p, Vec3 a, Vec3 b, double wa, double wb, int ca, int cb) {
        Vec3 s = b.subtract(a).cross(a.subtract(p.cam()));
        if (s.lengthSqr() < 1e-9) return;
        s = s.normalize();
        p.quad(a.add(s.scale(wa)), b.add(s.scale(wb)), b, a, ca & 0xFFFFFF, cb & 0xFFFFFF, cb, ca);
        p.quad(a.subtract(s.scale(wa)), b.subtract(s.scale(wb)), b, a, ca & 0xFFFFFF, cb & 0xFFFFFF, cb, ca);
    }

    static void effect(UraniumCinema.Client.Ink p, UraniumBosses.Client.Live l, double now) {
        UraniumBosses.Fx f = l.f();
        double age = now - l.born();
        Vec3 c = new Vec3(f.x(), f.y(), f.z()), v = new Vec3(f.a(), f.b(), f.c());
        switch (f.kind()) {
            case UraniumBosses.QUILL -> {
                if (age > f.dur()) return;
                Vec3 h = c.add(v.scale(age)), d = v.normalize(), tail = h.subtract(d.scale(1.7)), mid = h.subtract(d.scale(0.7));
                ribbon(p, h, mid, 0, 0.20, 0xFFFFFFFF, UraniumCinema.Client.argb(f.color(), 0.95));
                ribbon(p, mid, tail, 0.20, 0.03, UraniumCinema.Client.argb(f.color(), 0.95), UraniumCinema.Client.argb(f.color(), 0.1));
                ribbon(p, h, h.subtract(d.scale(Math.min(5, 1 + age * v.length()))), 0.09, 0.02, UraniumCinema.Client.argb(0xFFFFFF, 0.5), 0);
            }
            case UraniumBosses.HALO -> {
                if (age >= 1) return;
                Vec3 q = c.subtract(v.scale(1 - age));
                for (int i = 0; i < 28; i++) {
                    double a0 = Math.PI * 2 * i / 28 + now * 0.5, a1 = Math.PI * 2 * (i + 1) / 28 + now * 0.5;
                    int cl = UraniumCinema.Client.argb(f.color(), 0.95), z = UraniumCinema.Client.argb(f.color(), 0);
                    p.quad(UraniumCinema.Client.at(q, a0, 1.45, 0), UraniumCinema.Client.at(q, a1, 1.45, 0), UraniumCinema.Client.at(q, a1, 1.95, 0), UraniumCinema.Client.at(q, a0, 1.95, 0), 0xFFFFFFFF, 0xFFFFFFFF, cl, cl);
                    p.quad(UraniumCinema.Client.at(q, a0, 0.7, 0), UraniumCinema.Client.at(q, a1, 0.7, 0), UraniumCinema.Client.at(q, a1, 1.45, 0), UraniumCinema.Client.at(q, a0, 1.45, 0), z, z, cl, cl);
                    if (i % 2 == 0) { double m = (a0 + a1) / 2; p.quad(UraniumCinema.Client.at(q, m - 0.09, 1.9, 0), UraniumCinema.Client.at(q, m + 0.09, 1.9, 0), UraniumCinema.Client.at(q, m, i % 4 == 0 ? 2.9 : 2.4, 0), UraniumCinema.Client.at(q, m, i % 4 == 0 ? 2.9 : 2.4, 0), cl, cl, z, z); }
                }
            }
            case UraniumBosses.HAND -> {
                net.minecraft.client.multiplayer.ClientLevel w = net.minecraft.client.Minecraft.getInstance().level;
                if (w == null || !(w.getEntity((int) f.a()) instanceof Mob m) || age > f.dur()) return;
                Body b = body(m);
                Vec3 h = b.socket(b.rig.bone("haL"), 0, -5, 0, 0);
                double k = Math.min(1, age / 10) * Math.min(1, (f.dur() - age) / 4);
                UraniumCinema.Client.disc(p, h, 2.6 * k * (1 + 0.12 * Math.sin(now * 1.7)), 0xFFFFFF, 1, 20);
                UraniumCinema.Client.disc(p, h, 5.2 * k, 0xFF3020, 0.5, 20);
                for (int i = 0; i < 9; i++) {
                    double a = i * 0.698 + now * 0.11;
                    Vec3 fw = h.subtract(p.cam()).normalize(), rt = fw.cross(new Vec3(0, 1, 0)).normalize(), up = rt.cross(fw), d = rt.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
                    ribbon(p, h.add(d.scale(0.4)), h.add(d.scale((2.4 + (i % 3) * 1.1) * k)), 0.13, 0, 0xF0FFFFFF, 0x00FF3020);
                }
            }
            default -> { }
        }
    }

    // ------------------------------------------------------------------ les Ailes d'Uriel portees par un joueur
    @SubscribeEvent
    public static void onWearer(net.neoforged.neoforge.client.event.RenderLivingEvent.Post<?, ?, ?> e) {
        if (!(e.getRenderState() instanceof net.minecraft.client.renderer.entity.state.AvatarRenderState s)) return;
        net.minecraft.client.multiplayer.ClientLevel w = net.minecraft.client.Minecraft.getInstance().level;
        if (w == null || s.isInvisible || !(w.getEntity(s.id) instanceof net.minecraft.world.entity.player.Player pl) || !UraniumBosses.holds(pl.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST), UraniumEmpyrean.WINGS)) return;
        boolean fly = pl.getAbilities().flying || !pl.onGround();
        float part = UraniumBosses.Client.part();
        double t = (UraniumBosses.Client.clock + part) + s.id * 7, k = fly ? 1 : 0;
        float[] st = SPREAD.computeIfAbsent(pl, q -> new float[]{0});
        st[0] += ((float) k - st[0]) * 0.06f;
        Body b = WORN.get();
        b.rig.sample(b.rig.clips.get("idle1"), 0, b.pose);
        b.rig.sample(b.rig.clips.get("idle4"), t * (pl.getAbilities().flying ? 1.5 : 1), b.other);
        Body.mix(b.pose, b.other, st[0], b.pose);
        b.rig.fk(b.pose);
        PoseStack ps = e.getPoseStack();
        ps.pushPose();
        ps.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-s.bodyRot));
        if (s.isCrouching) ps.translate(0, -0.12, 0);
        ps.scale(0.30f, 0.30f, 0.30f);
        ps.translate(0, 0, 0.16);
        Mesh m = Mesh.get();
        long gs = 1L << m.group("wA") | 1L << m.group("wB") | 1L << m.group("wC");
        float[] vp = new float[m.u * 3], vn = new float[m.u * 3];
        m.skin(b.pose.m, gs, null, 1, 0, vp, vn);
        org.joml.Vector3f o = ps.last().pose().invert(new org.joml.Matrix4f()).transformPosition(new org.joml.Vector3f()); // la camera, vue par les ailes
        UraniumShade.put(e.getSubmitNodeCollector(), ps, matter(2), (pose, vc) -> m.emit(pose, vc, vp, vn, gs, 2, o.x, o.y, o.z, 0xFFFFFFFF, 0, false));
        ps.popPose();
    }
    static final Map<net.minecraft.world.entity.player.Player, float[]> SPREAD = new WeakHashMap<>();
    static final java.util.function.Supplier<Body> WORN = com.google.common.base.Suppliers.memoize(() -> new Body(null));

    // ------------------------------------------------------------------ rendu de l'entite
    static final class State extends EntityRenderState { Body body; Vec3 at = Vec3.ZERO; float scale = 1; }

    static final class Renderer extends EntityRenderer<UrielEntity, State> {
        Renderer(EntityRendererProvider.Context c) { super(c); shadowRadius = 1.4f; UraniumActor.equipment = c.getEquipmentAssets(); }
        @Override public State createRenderState() { return new State(); }
        @Override public boolean shouldRender(UrielEntity e, Frustum f, double x, double y, double z) { return true; }
        @Override protected boolean affectedByCulling(UrielEntity e) { return false; }

        @Override
        public void extractRenderState(UrielEntity e, State s, float part) {
            super.extractRenderState(e, s, part);
            s.body = body(e);
            s.at = e.getPosition(part);
            s.scale = e.isAddedToLevel() ? e.getScale() : 1;
            if (s.body.name.isEmpty()) s.body.clientTick();
            s.body.frame = frame;
            s.body.prepare(part, entityRenderDispatcher.camera == null ? s.at : entityRenderDispatcher.camera.position());
        }

        @Override
        public void submit(State s, PoseStack ps, SubmitNodeCollector c, CameraRenderState cam) {
            if (s.body != null) {
                Vec3 d = s.body.shown.subtract(s.at); // une cinematique place le boss sur sa marque
                ps.pushPose();
                ps.translate(d.x, d.y, d.z);
                float k = s.scale;
                ps.scale(k, k, k);
                s.body.submit(ps, c, s.body.shown);
                ps.popPose();
            }
            super.submit(s, ps, c, cam);
        }
    }
}
