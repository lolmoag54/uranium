package net.mcreator.uranium;

import java.io.DataInputStream;
import java.util.ArrayDeque;
import java.util.Map;
import java.util.WeakHashMap;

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

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** Dessin des boss de UraniumForge : maillage articule, matiere et lueurs par phase, tissus simules, silhouettes de vitesse. */
@EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
public final class UraniumForgeClient {
    static final String[] IDS = {"vaelkor", "donar", "orlogar", "vesper", "rufus", "ylem", "titan", "bakel"}, ENTITIES = {"vaelkor", "thoriumboss", "orlogar", "vesper", "demon_core", "ylem", "titan", "bakel"};
    static final int[] PHASES = {3, 3, 3, 3, 4, 5, 4, 3};

    static Identifier id(String p) { return Identifier.fromNamespaceAndPath(UraniumBosses.MODID, p); }

    // ------------------------------------------------------------------ matiere : une variante de shader par boss et par phase (assets/uranium/shaders/core/forge)
    static final RenderPipeline[][] MATTER_P = new RenderPipeline[IDS.length][];
    /** Les cinq boss releves en morceaux par Ylem (derniere forme + WRECK) ; Ylem n'en a pas. */
    static final RenderPipeline[] WRECK_P = new RenderPipeline[IDS.length];
    static final RenderPipeline GLOW_P = add("forge_glow", false), GHOST_P = add("forge_ghost", true);
    static {
        for (int k = 0; k < IDS.length; k++) {
            MATTER_P[k] = new RenderPipeline[PHASES[k] + 1];
            for (int p = 1; p <= PHASES[k]; p++) MATTER_P[k][p] = matter(k, p, false);
            if (k < 6) WRECK_P[k] = matter(k, PHASES[k], true); // Ylem : le spectre qui sort de la grande tombe
        }
    }

    static RenderPipeline matter(int k, int p, boolean wreck) {
        RenderPipeline.Builder b = RenderPipeline.builder().withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER).withUniform("Projection", UniformType.UNIFORM_BUFFER).withUniform("Globals", UniformType.UNIFORM_BUFFER)
                        .withLocation(id("pipeline/forge_" + IDS[k] + "_" + p + (wreck ? "_wreck" : ""))).withVertexShader(id("core/forge")).withFragmentShader(id("core/forge")).withShaderDefine("LOOK", (k + 1) * 10 + p).withSampler("Sampler0").withSampler("Sampler1")
                        .withVertexFormat(DefaultVertexFormat.ENTITY, VertexFormat.Mode.QUADS).withCull(false).withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, true));
        if (wreck && k == 5) b.withShaderDefine("SPECTRE");
        return (wreck ? b.withShaderDefine("WRECK") : b).build();
    }

    static RenderPipeline add(String name, boolean cut) {
        RenderPipeline.Builder b = RenderPipeline.builder().withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER).withUniform("Projection", UniformType.UNIFORM_BUFFER).withLocation(id("pipeline/" + name)).withVertexShader(id("core/forge_glow")).withFragmentShader(id("core/forge_glow"))
                .withVertexFormat(DefaultVertexFormat.POSITION_TEX_COLOR, VertexFormat.Mode.QUADS).withCull(false).withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false)).withSampler("Sampler0").withColorTargetState(new ColorTargetState(BlendFunction.ADDITIVE));
        return (cut ? b.withShaderDefine("CUT") : b).build();
    }

    @SubscribeEvent
    public static void onPipelines(RegisterRenderPipelinesEvent e) {
        e.registerPipeline(GLOW_P);
        e.registerPipeline(GHOST_P);
        for (RenderPipeline[] a : MATTER_P) for (RenderPipeline p : a) if (p != null) e.registerPipeline(p);
        for (RenderPipeline p : WRECK_P) if (p != null) e.registerPipeline(p);
    }

    /** Apres MCreator : le dernier enregistre gagne. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    @SuppressWarnings("unchecked")
    public static void onRenderers(EntityRenderersEvent.RegisterRenderers e) {
        for (int k = 0; k < ENTITIES.length; k++) { // « titan » est un autre corps de Ylem
            if (k == 6) continue;
            float shadow = k == 7 ? 1.9f : k == 5 ? 0 : k == 4 ? 2.2f : k == 3 ? 0.6f : 1.1f;
            e.registerEntityRenderer((EntityType<Mob>) (EntityType<?>) BuiltInRegistries.ENTITY_TYPE.getValue(id(ENTITIES[k])), c -> new Renderer(c, shadow));
        }
    }

    // ------------------------------------------------------------------ maillage et textures d'un boss
    static final Map<String, Body3> LOOKS = new java.util.HashMap<>();
    static Body3 look(UraniumForge.Kind k) { return LOOKS.computeIfAbsent(k.id, i -> new Body3(k)); }

    static final class Body3 {
        final UraniumForge.Kind kind;
        final int ki, u, n;
        final String[] groups;
        final int[] visible; // masque des groupes par phase
        final float[] p, w, uv;
        final byte[] nor, ao, two, light;
        final int[] b0, b1, ix, vFrom, vTo, qFrom, qTo, rest0, rest1;
        final byte[] turn;
        final RenderType[] matter = new RenderType[6], glow = new RenderType[6], flash = new RenderType[6], ghost = new RenderType[6];
        RenderType wreck;
        final boolean[] ready = new boolean[6];
        final java.util.concurrent.CompletableFuture<?>[] jobs = new java.util.concurrent.CompletableFuture<?>[6];
        long used;

        Body3(UraniumForge.Kind k) {
            kind = k;
            int q = 0;
            for (int i = 0; i < IDS.length; i++) if (IDS[i].equals(k.id)) q = i;
            ki = q;
            try (DataInputStream in = UraniumRig.open("/assets/uranium/rig/" + k.id + ".mesh")) {
                if (in.readInt() != 0x464F5247) throw new java.io.IOException("ancien maillage");
                u = in.readInt();
                n = in.readInt();
                groups = new String[in.readUnsignedByte()];
                for (int i = 0; i < groups.length; i++) groups[i] = in.readUTF();
                visible = new int[in.readUnsignedByte() + 1];
                for (int i = 1; i < visible.length; i++) visible[i] = in.readInt();
                p = new float[u * 3];
                w = new float[u];
                nor = new byte[u * 3];
                ao = new byte[u];
                b0 = new int[u];
                b1 = new int[u];
                byte[] vg = new byte[u];
                for (int i = 0; i < p.length; i++) p[i] = in.readFloat();
                in.readFully(nor);
                for (int i = 0; i < u; i++) b0[i] = in.readUnsignedShort() * 12;
                for (int i = 0; i < u; i++) b1[i] = in.readUnsignedShort() * 12;
                for (int i = 0; i < u; i++) w[i] = in.readUnsignedByte() / 255f;
                in.readFully(ao);
                in.readFully(vg);
                ix = new int[n * 4];
                uv = new float[n * 8];
                byte[] g = new byte[n];
                two = new byte[n];
                light = new byte[n];
                for (int i = 0; i < ix.length; i++) ix[i] = in.readInt();
                for (int i = 0; i < uv.length; i++) uv[i] = in.readUnsignedShort() / 65535f;
                in.readFully(g);
                in.readFully(two);
                in.readFully(light);
                int c = groups.length;
                vFrom = new int[c];
                vTo = new int[c];
                qFrom = new int[c];
                qTo = new int[c];
                for (int i = u - 1; i >= 0; i--) { vFrom[vg[i]] = i; if (vTo[vg[i]] == 0) vTo[vg[i]] = i + 1; }
                for (int i = n - 1; i >= 0; i--) { qFrom[g[i]] = i; if (qTo[g[i]] == 0) qTo[g[i]] = i + 1; }
            } catch (Exception e) { throw new IllegalStateException(k.id + ".mesh", e); }
            rest0 = new int[u];
            rest1 = new int[u];
            for (int i = 0; i < u; i++) {
                rest0[i] = ao[i] & 255 | Math.round(p[i * 3 + 1] * 8) << 16;
                rest1[i] = Math.round(p[i * 3] * 8) & 0xFFFF | Math.round(p[i * 3 + 2] * 8) << 16;
            }
            turn = new byte[n];
            for (int q2 = 0; q2 < n; q2++) {
                int a = ix[q2 * 4] * 3, b = ix[q2 * 4 + 1] * 3, c = ix[q2 * 4 + 2] * 3, d = ix[q2 * 4 + 3] * 3;
                float ux = p[c] - p[a], uy = p[c + 1] - p[a + 1], uz = p[c + 2] - p[a + 2], vx = p[d] - p[b], vy = p[d + 1] - p[b + 1], vz = p[d + 2] - p[b + 2];
                turn[q2] = (byte) ((uy * vz - uz * vy) * nor[a] + (uz * vx - ux * vz) * nor[a + 1] + (ux * vy - uy * vx) * nor[a + 2] < 0 ? -1 : 1);
            }
        }

        Identifier tex(int phase, boolean g) { return id("forge_" + kind.id + "_" + phase + (g ? "_glow" : "")); }

        void ahead(int phase) {
            for (int q : new int[]{phase, Math.min(kind.phases, phase + 1)}) if (jobs[q] == null) { int f = q; jobs[q] = java.util.concurrent.CompletableFuture.supplyAsync(() -> read(f), Util.backgroundExecutor()); }
        }

        private UraniumRigClient.Atlas.Picture[] read(int phase) {
            try (java.io.InputStream f = UraniumRig.class.getResourceAsStream("/assets/uranium/rig/" + kind.id + "_" + phase + ".tex"); DataInputStream in = new DataInputStream(new java.io.BufferedInputStream(f, 1 << 16))) {
                return new UraniumRigClient.Atlas.Picture[]{picture(in), picture(in)};
            } catch (Exception e) { throw new IllegalStateException(kind.id + "_" + phase + ".tex", e); }
        }

        /** Couleur puis decoupe (deux PNG), avec niveaux reduits. */
        private static UraniumRigClient.Atlas.Picture picture(DataInputStream in) throws java.io.IOException {
            java.awt.image.BufferedImage[] im = new java.awt.image.BufferedImage[2];
            for (int i = 0; i < 2; i++) { byte[] b = new byte[in.readInt()]; in.readFully(b); im[i] = javax.imageio.ImageIO.read(new java.io.ByteArrayInputStream(b)); }
            int n = im[0].getWidth();
            int[] c = im[0].getRGB(0, 0, n, n, null, 0, n), a = im[1].getRaster().getSamples(0, 0, n, n, 0, (int[]) null);
            byte[] px = new byte[n * n * 4];
            for (int i = 0; i < c.length; i++) { px[i * 4] = (byte) (c[i] >> 16); px[i * 4 + 1] = (byte) (c[i] >> 8); px[i * 4 + 2] = (byte) c[i]; px[i * 4 + 3] = (byte) a[i]; }
            java.nio.ByteBuffer[] mips = new java.nio.ByteBuffer[4];
            for (int l = 0, s = n; l < mips.length; l++, s /= 2) {
                mips[l] = java.nio.ByteBuffer.allocateDirect(px.length).order(java.nio.ByteOrder.nativeOrder()).put(px).flip();
                if (l == mips.length - 1) break;
                int h = s / 2;
                byte[] q = new byte[h * h * 4];
                for (int y = 0; y < h; y++) for (int x = 0; x < h; x++) {
                    int o = (y * 2 * s + x * 2) * 4, r = o + s * 4, k = (y * h + x) * 4;
                    for (int j = 0; j < 4; j++) q[k + j] = (byte) ((px[o + j] & 255) + (px[o + 4 + j] & 255) + (px[r + j] & 255) + (px[r + 4 + j] & 255) + 2 >> 2);
                }
                px = q;
            }
            return new UraniumRigClient.Atlas.Picture(n, mips);
        }

        void need(int phase) {
            used = Util.getMillis();
            if (ready[phase]) return;
            ahead(phase);
            UraniumRigClient.Atlas.Picture[] a = (UraniumRigClient.Atlas.Picture[]) jobs[phase].join();
            var t = Minecraft.getInstance().getTextureManager();
            t.register(tex(phase, false), new UraniumRigClient.Atlas.Sheet(kind.id + " " + phase, a[0]));
            t.register(tex(phase, true), new UraniumRigClient.Atlas.Sheet(kind.id + " glow " + phase, a[1]));
            ready[phase] = true;
            jobs[phase] = java.util.concurrent.CompletableFuture.completedFuture(null);
            if (matter[phase] == null) {
                matter[phase] = RenderType.create("forge_" + kind.id + "_" + phase, RenderSetup.builder(MATTER_P[ki][phase]).withTexture("Sampler0", tex(phase, false)).withTexture("Sampler1", tex(phase, true)).bufferSize(1 << 21).createRenderSetup());
                glow[phase] = RenderType.create("forge_glow_" + kind.id + "_" + phase, RenderSetup.builder(GLOW_P).withTexture("Sampler0", tex(phase, true)).bufferSize(1 << 17).createRenderSetup());
                ghost[phase] = RenderType.create("forge_ghost_" + kind.id + "_" + phase, RenderSetup.builder(GHOST_P).withTexture("Sampler0", tex(phase, false)).bufferSize(1 << 19).createRenderSetup());
            }
        }

        RenderType ruin() {
            need(kind.phases);
            if (wreck == null) wreck = RenderType.create("forge_" + kind.id + "_wreck", RenderSetup.builder(WRECK_P[ki]).withTexture("Sampler0", tex(kind.phases, false)).withTexture("Sampler1", tex(kind.phases, true)).bufferSize(1 << 21).createRenderSetup());
            return wreck;
        }

        void free() {
            var t = Minecraft.getInstance().getTextureManager();
            for (int q = 1; q <= kind.phases; q++) if (ready[q]) { t.release(tex(q, false)); t.release(tex(q, true)); ready[q] = false; jobs[q] = null; }
        }

        /** Peau : positions en blocs autour du boss, tournees dans le monde. */
        void skin(float[] M, int vis, float cy, float sy, float[] vp, float[] vn) {
            for (int gr = 0; gr < groups.length; gr++) {
                if ((vis >> gr & 1) == 0) continue;
                for (int v = vFrom[gr], e = vTo[gr]; v < e; v++) {
                    int c = v * 3, k = b0[v];
                    float x = p[c], y = p[c + 1], z = p[c + 2], nx = nor[c], ny = nor[c + 1], nz = nor[c + 2], t = w[v];
                    float X = M[k] * x + M[k + 1] * y + M[k + 2] * z + M[k + 3], Y = M[k + 4] * x + M[k + 5] * y + M[k + 6] * z + M[k + 7], Z = M[k + 8] * x + M[k + 9] * y + M[k + 10] * z + M[k + 11];
                    float A = M[k] * nx + M[k + 1] * ny + M[k + 2] * nz, B = M[k + 4] * nx + M[k + 5] * ny + M[k + 6] * nz, C = M[k + 8] * nx + M[k + 9] * ny + M[k + 10] * nz;
                    if (t < 0.999f) {
                        int j = b1[v];
                        float s = 1 - t;
                        X = X * t + (M[j] * x + M[j + 1] * y + M[j + 2] * z + M[j + 3]) * s;
                        Y = Y * t + (M[j + 4] * x + M[j + 5] * y + M[j + 6] * z + M[j + 7]) * s;
                        Z = Z * t + (M[j + 8] * x + M[j + 9] * y + M[j + 10] * z + M[j + 11]) * s;
                    }
                    float l = (float) (1 / Math.sqrt(A * A + B * B + C * C + 1e-6f));
                    vp[c] = (X * cy - Z * sy) / 16;
                    vp[c + 1] = Y / 16;
                    vp[c + 2] = (X * sy + Z * cy) / 16;
                    vn[c] = (A * cy - C * sy) * l;
                    vn[c + 1] = B * l;
                    vn[c + 2] = (A * sy + C * cy) * l;
                }
            }
        }

        /** mode 0 : matiere ; 1 : lumieres ajoutees ; 2 : toute la matiere en silhouette de lumiere. */
        void emit(PoseStack.Pose pose, VertexConsumer vc, float[] vp, float[] vn, int vis, int mode, float ex, float ey, float ez, int color, float melt, boolean flat) { emit(pose, vc, vp, vn, vis, mode, ex, ey, ez, color, melt, flat, false); }

        /** hollow : on voit aussi l'interieur (corps troue). */
        void emit(PoseStack.Pose pose, VertexConsumer vc, float[] vp, float[] vn, int vis, int mode, float ex, float ey, float ez, int color, float melt, boolean flat, boolean hollow) {
            org.joml.Matrix4f m = pose.pose();
            org.joml.Matrix3f r = pose.normal();
            for (int gr = 0; gr < groups.length; gr++) {
                if ((vis >> gr & 1) == 0) continue;
                for (int q = qFrom[gr], e = qTo[gr]; q < e; q++) {
                    if ((light[q] != 0) != (mode == 1) || melt > 0 && (q * 7919L % 997) / 997f <= melt) continue;
                    float sg = 1;
                    if (mode == 0) {
                        int a = ix[q * 4] * 3, b = ix[q * 4 + 1] * 3, c = ix[q * 4 + 2] * 3, d = ix[q * 4 + 3] * 3;
                        float ux = vp[c] - vp[a], uy = vp[c + 1] - vp[a + 1], uz = vp[c + 2] - vp[a + 2], vx = vp[d] - vp[b], vy = vp[d + 1] - vp[b + 1], vz = vp[d + 2] - vp[b + 2];
                        float s = ((uy * vz - uz * vy) * (ex - (vp[a] + vp[c]) * 0.5f) + (uz * vx - ux * vz) * (ey - (vp[a + 1] + vp[c + 1]) * 0.5f) + (ux * vy - uy * vx) * (ez - (vp[a + 2] + vp[c + 2]) * 0.5f)) * turn[q];
                        if (s < 0) { if (two[q] == 0 && !hollow) continue; sg = -1; }
                    }
                    for (int i = 0; i < 4; i++) {
                        int v = ix[q * 4 + i], o = v * 3, t = q * 8 + i * 2;
                        float x = vp[o], y = vp[o + 1], z = vp[o + 2], X = m.m00() * x + m.m10() * y + m.m20() * z + m.m30(), Y = m.m01() * x + m.m11() * y + m.m21() * z + m.m31(), Z = m.m02() * x + m.m12() * y + m.m22() * z + m.m32();
                        if (mode != 0) { vc.addVertex(X, Y, Z).setUv(uv[t], uv[t + 1]).setColor(color); continue; }
                        float nx = vn[o] * sg, ny = vn[o + 1] * sg, nz = vn[o + 2] * sg;
                        if (!flat) { float A = r.m00() * nx + r.m10() * ny + r.m20() * nz, B = r.m01() * nx + r.m11() * ny + r.m21() * nz, C = r.m02() * nx + r.m12() * ny + r.m22() * nz; nx = A; ny = B; nz = C; }
                        vc.addVertex(X, Y, Z, color, uv[t], uv[t + 1], flat ? rest0[v] + 1000 : rest0[v], rest1[v], nx, ny, nz);
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------ etat d'affichage d'un boss
    static final Map<Mob, Body> BODIES = new WeakHashMap<>();
    static Body body(Mob m) { Body b = BODIES.get(m); if (b == null || b.kind != UraniumForge.of(m)) BODIES.put(m, b = new Body(m)); return b; } // Ylem change de corps en plein combat

    /** Tissus : gravite, rappel, amorti, vent (0 etoffe, 1 inutilise, 2 chaine, 3 barbe). */
    static final double[][] SET = {{0.72, 0.030, 0.90, 0.075}, {0.72, 0.03, 0.9, 0.07}, {0.95, 0.010, 0.93, 0.02}, {0.50, 0.090, 0.86, 0.05}};

    static final class Body {
        final Mob mob;
        final UraniumForge.Kind kind;
        final Body3 mesh;
        final UraniumRig rig;
        final UraniumRig.Pose pose, tick, from, other;
        UraniumRig.Clip clip;
        String name = "";
        double age, walk, walkO, fromAt = -99, fromLen = 4;
        float speed, speedO, lean, leanO, roll, rollO, back, backO;
        final double[][] x, xp, xo;
        final int[] near; // colonne voisine de la meme nappe
        boolean ready;
        final float[] vp, vn;
        float ex, ey, ez, tint = 1, melt, shownYaw, size = 1;
        boolean flat, hidden, shade, wreck;
        double[] plight;
        int vis, phase = 1;
        Vec3 lastPos;
        double[] root = new double[3];
        final ArrayDeque<Ghost> ghosts = new ArrayDeque<>();
        record Ghost(float[] p, int vis, int phase, Vec3 at, double born) {}

        Body(Mob m) {
            mob = m;
            kind = UraniumForge.of(m);
            mesh = look(kind);
            rig = kind.rig();
            pose = rig.pose();
            tick = rig.pose();
            from = rig.pose();
            other = rig.pose();
            clip = rig.clips.get("idle");
            vp = new float[mesh.u * 3];
            vn = new float[mesh.u * 3];
            int c = rig.chains.length;
            x = new double[c][];
            xp = new double[c][];
            xo = new double[c][];
            near = new int[c];
            for (int i = 0; i < c; i++) {
                int n = (rig.chains[i].bones().length + 1) * 3;
                x[i] = new double[n];
                xp[i] = new double[n];
                xo[i] = new double[n];
                near[i] = i > 0 && base(i).equals(base(i - 1)) ? i - 1 : -1;
            }
        }

        private String base(int i) { String s = rig.chains[i].name(); int k = s.lastIndexOf('_'); return k < 0 ? s + i : s.substring(0, k); }

        /** Vitrine de l'arbre technologique : l'entite n'est dans aucun monde. */
        boolean model() { return !mob.isAddedToLevel(); }

        int phase() { return kind.look(UraniumBosses.phase(mob)); }

        void clientTick() {
            int atk = UraniumBosses.attack(mob);
            String w = kind.clip(atk);
            if (kind == UraniumForge.RUFUS && UraniumBosses.phase(mob) == 0 && atk == 0) w = "dormant";
            UraniumRig.Clip c = rig.clips.get(w);
            if (c == null) { w = "idle"; c = rig.clips.get(w); }
            if (!w.equals(name)) {
                boolean cut = name.isEmpty();
                from.copy(pose);
                fromAt = cut ? -99 : UraniumBosses.Client.clock;
                fromLen = c.loop ? 7 : 4;
                name = w;
                clip = c;
                age = 0;
            } else age++;
            Vec3 v = mob.position().subtract(new Vec3(mob.xo, mob.yo, mob.zo)), f = UraniumBosses.dir(mob.yBodyRot);
            double fw = v.x * f.x + v.z * f.z, sd = v.x * f.z - v.z * f.x;
            speedO = speed;
            speed += ((float) Math.min(0.6, Math.hypot(v.x, v.z)) - speed) * 0.35f;
            walkO = walk;
            double len = rig.clips.get("walk").len;
            walk += (fw < -0.02 ? -1 : 1) * speed * (kind == UraniumForge.RUFUS ? 3.2 : 5.2) * len / 28;
            leanO = lean;
            rollO = roll;
            lean += ((c.loop ? (float) Mth.clamp(fw * 26, -7, 11) : 0) - lean) * 0.2f;
            roll += ((c.loop ? (float) Mth.clamp(sd * 24, -7, 7) : 0) - roll) * 0.2f;
            phase = phase();
            mesh.ahead(phase);
            build(tick, model() ? mob.tickCount : age, 0);
            simulate(tick, mob.position(), mob.yBodyRot);
            if (kind == UraniumForge.YLEM ? atk == UraniumYlem.CLEAVE || atk == UraniumYlem.IMPALE || atk == UraniumYlem.BLINK || atk == UraniumYlem.REFORM || atk == UraniumYlem.REAP || atk == UraniumYlem.GRAVES : kind == UraniumForge.TITAN ? atk == UraniumYlem.SWEEP || atk == UraniumYlem.QUAKE : kind == UraniumForge.BAKEL ? UraniumBakel.trail(atk) >= 0 : atk >= 14 && atk != 17 && kind != UraniumForge.RUFUS || kind == UraniumForge.RUFUS && atk >= 24) trail(atk);
            if (lastPos != null) {
                double d = mob.position().distanceTo(lastPos);
                if (d > 0.62 && d < 7 && !model()) { ghosts.addLast(new Ghost(vp.clone(), vis, phase, lastPos, UraniumBosses.Client.clock)); if (ghosts.size() > 5) ghosts.pollFirst(); }
            }
            while (!ghosts.isEmpty() && UraniumBosses.Client.clock - ghosts.peekFirst().born > 9) ghosts.pollFirst();
            lastPos = mob.position();
            if (!model()) embers();
        }

        /** Trainee des armes pour les nouvelles attaques (les anciennes ont leur table de lame). */
        void trail(int atk) {
            UraniumBosses.Client.Seen s = UraniumBosses.Client.BOSSES.get(mob);
            if (s == null || !mob.isAlive()) return;
            s.exact = true;
            for (int j = 0; j < 6; j++) {
                double k = j / 6.0;
                Vec3 pos = new Vec3(Mth.lerp(k, mob.xo, mob.getX()), Mth.lerp(k, mob.yo, mob.getY()), Mth.lerp(k, mob.zo, mob.getZ()));
                float y = Mth.rotLerp((float) k, mob.yBodyRotO, mob.yBodyRot);
                int w = kind == UraniumForge.BAKEL ? UraniumBakel.trail(atk) : 0;
                Vec3 g = kind.blade(atk, age + k, w, false, pos, y), p = kind.blade(atk, age + k, w, true, pos, y);
                UraniumBosses.Client.Sample q = s.trail.peekLast();
                s.trail.addLast(new UraniumBosses.Client.Sample(UraniumBosses.Client.clock + k, g, p, q == null ? 0 : (float) (q.p().distanceTo(p) * 6)));
            }
        }

        /** Braises, etincelles, petales : la derniere phase se voit de loin. */
        void embers() {
            if (hidden || shade || UraniumBosses.phase(mob) < 2) return;
            int n = phase >= 3 ? 2 : mob.tickCount % 3 == 0 ? 1 : 0;
            if (kind == UraniumForge.TITAN) n = 5;
            boolean soul = kind == UraniumForge.YLEM ? phase == 5 : UraniumBosses.wreck(mob);
            ParticleOptions o = soul ? mob.tickCount % 5 == 0 ? ParticleTypes.SOUL : ParticleTypes.SOUL_FIRE_FLAME : switch (kind.id) {
                case "vaelkor" -> phase >= 3 ? mob.tickCount % 4 == 0 ? ParticleTypes.LAVA : ParticleTypes.FLAME : ParticleTypes.SMALL_FLAME;
                case "donar" -> ParticleTypes.ELECTRIC_SPARK;
                default -> UraniumBosses.dust(kind.tint[phase - 1], 1.1f);
            };
            for (int i = 0; i < n; i++) {
                int q = mob.getRandom().nextInt(rig.names.length);
                Vec3 a = UraniumRig.world(UraniumRig.point(rig, tick, q, 0, 0, 0), mob.position(), mob.yBodyRot);
                mob.level().addParticle(o, a.x, a.y, a.z, 0, 0.03, 0);
            }
        }

        // -------------------------------------------------------------- pose
        /** Ajoute une animation relative (aura, marche, poigne) par-dessus la pose. */
        void over(UraniumRig.Pose o, String nm, double t, float w) {
            UraniumRig.Clip c = rig.clips.get(nm);
            if (c == null || w <= 0.001f) return;
            float x = UraniumRig.wrap(c, t);
            float[] v = new float[4], a = new float[4];
            for (UraniumRig.Track tr : c.tracks) {
                UraniumRig.eval(tr, c.cuts, x, v, 0);
                int i = tr.bone() * 3;
                if (tr.type() == 1) for (int j = 0; j < 3; j++) o.p[i + j] += v[j] * w;
                else if (tr.type() == 2) for (int j = 0; j < 3; j++) o.k[i + j] *= 1 + (v[j] - 1) * w;
                else {
                    int q = tr.bone() * 4;
                    float[] id = {0, 0, 0, 1};
                    UraniumRig.slerp(id, 0, v, 0, w, a, 0);
                    float ax = o.q[q], ay = o.q[q + 1], az = o.q[q + 2], aw = o.q[q + 3];
                    o.q[q] = aw * a[0] + ax * a[3] + ay * a[2] - az * a[1];
                    o.q[q + 1] = aw * a[1] - ax * a[2] + ay * a[3] + az * a[0];
                    o.q[q + 2] = aw * a[2] + ax * a[1] - ay * a[0] + az * a[3];
                    o.q[q + 3] = aw * a[3] - ax * a[0] - ay * a[1] - az * a[2];
                }
            }
        }

        void build(UraniumRig.Pose o, double t, float part) {
            rig.sample(clip, t, o);
            double now = UraniumBosses.Client.clock + part;
            int ph = phase();
            if (name.equals("idle") && UraniumBosses.poise(mob) <= UraniumBosses.WRECK) over(o, "walk", Mth.lerp(part, walkO, walk), Mth.clamp((Mth.lerp(part, speedO, speed) - 0.015f) / 0.07f, 0, 1));
            if (kind == UraniumForge.RUFUS && ph >= 2) over(o, name + "_grip", t, 1);
            float ln = Mth.lerp(part, leanO, lean), rl = Mth.lerp(part, rollO, roll);
            if (Math.abs(ln) + Math.abs(rl) > 0.05) { UraniumRigClient.Body.turn(o.q, 0, 1, 0, 0, ln, true); UraniumRigClient.Body.turn(o.q, 0, 0, 0, 1, -rl, true); }
            double f = (now - fromAt) / fromLen;
            if (f < 1) { float u = (float) Mth.clamp(f, 0, 1); u = u * u * (3 - 2 * u); UraniumRigClient.Body.mix(from, o, u, o); }
            if (part == 0 || true) {
                over(o, kind.aura[ph - 1], now, 1);
                for (UraniumForge.Spin s : kind.spins) if (ph >= s.from()) {
                    int b = rig.bone(s.bone()) * 4;
                    double l = Math.sqrt(s.x() * s.x() + s.y() * s.y() + s.z() * s.z());
                    UraniumRigClient.Body.turn(o.q, b, s.x() / l, s.y() / l, s.z() / l, s.swing() > 0 ? s.swing() * Math.sin(now * s.dps()) : now * s.dps() % 360, false);
                }
            }
            if (UraniumBosses.wreck(mob)) ruin(o, now);
            int woe = UraniumBosses.poise(mob);
            if (woe > UraniumBosses.WRECK) {
                plight = Plight.step(plight, woe, now, mob.getId());
                Plight.apply(plight, o, rig, new String[]{"hips", "chest", "head", "arm_l", "arm_r", "leg_l", "leg_r", "knee_l", "knee_r"}, kind == UraniumForge.RUFUS ? 20 : 9);
                for (String s : woe == UraniumBosses.TOP ? new String[]{"leg_l", "leg_r"} : woe == UraniumBosses.BOTTOM ? new String[]{"torso"} : new String[0]) { int b = rig.bone(s) * 3; o.k[b] = o.k[b + 1] = o.k[b + 2] = 0.001f; }
            }
            rig.fk(o);
        }

        /** Boss releve en morceaux : membres arraches, nuque cassee, spasmes. */
        void ruin(UraniumRig.Pose o, double now) {
            for (String s : UraniumForge.TORN.getOrDefault(kind.id, new String[0])) { int b = rig.bone(s) * 3; o.k[b] = o.k[b + 1] = o.k[b + 2] = 0.001f; }
            int seed = mob.getId() * 31;
            double fit = Math.pow(Math.max(0, Math.sin(now * 0.13 + seed)), 18), j = Math.sin(now * 2.7) * fit;
            UraniumRigClient.Body.turn(o.q, rig.bone("head") * 4, 0, 0, 1, 24 + 14 * j, false);
            UraniumRigClient.Body.turn(o.q, rig.bone("head") * 4, 1, 0, 0, 14 + 5 * Math.sin(now * 0.09), false);
            UraniumRigClient.Body.turn(o.q, rig.bone("chest") * 4, 0, 0, 1, -7 + 5 * j, false);
            UraniumRigClient.Body.turn(o.q, rig.bone("chest") * 4, 1, 0, 0, 9, false);
            UraniumRigClient.Body.turn(o.q, rig.bone("arm_l") * 4, 0, 0, 1, 10 * j, false);
        }

        // -------------------------------------------------------------- tissus
        void simulate(UraniumRig.Pose o, Vec3 pos, float yaw) {
            if (rig.chains.length == 0) return;
            double[] rw = UraniumRigClient.Body.yawMat(yaw), pw = {pos.x * 16, pos.y * 16, pos.z * 16};
            boolean fresh = !ready || Math.abs(root[0] - pw[0]) + Math.abs(root[1] - pw[1]) + Math.abs(root[2] - pw[2]) > 80;
            root = pw;
            ready = true;
            double floor = mob.onGround() || model() ? pw[1] + 0.6 : -1e9, dt = 1 / 3.0;
            double[][] ha = new double[kind.hull.length][], hb = new double[kind.hull.length][];
            for (int i = 0; i < ha.length; i++) { ha[i] = at(o, kind.hull[i].a(), rw, pw); hb[i] = at(o, kind.hull[i].b(), rw, pw); }
            int nc = rig.chains.length;
            double[][] w = new double[nc][], W = new double[nc][], o0 = new double[nc][];
            for (int q = 0; q < nc; q++) {
                UraniumRig.Chain c = rig.chains[q];
                int b = c.bones()[0], par = rig.parent[b];
                double[] a = UraniumRigClient.Body.at(o.m, par, rig.piv[b * 3], rig.piv[b * 3 + 1], rig.piv[b * 3 + 2]);
                w[q] = UraniumRigClient.Body.mul(rw, a[0], a[1], a[2]);
                for (int i = 0; i < 3; i++) w[q][i] += pw[i];
                W[q] = UraniumRigClient.Body.mm(rw, UraniumRigClient.Body.rot(o.m, par));
                double[] X = x[q];
                if (fresh) {
                    System.arraycopy(w[q], 0, X, 0, 3);
                    for (int i = 0; i < c.bones().length; i++) { double[] r = rest(c, i), d = UraniumRigClient.Body.mul(W[q], r[0], r[1], r[2]); for (int j = 0; j < 3; j++) X[(i + 1) * 3 + j] = X[i * 3 + j] + d[j]; }
                    System.arraycopy(X, 0, xp[q], 0, X.length);
                }
                System.arraycopy(X, 0, xo[q], 0, X.length);
                o0[q] = new double[]{X[0], X[1], X[2]};
            }
            for (int step = 1; step <= (fresh ? 24 : 3); step++) {
                double st = UraniumBosses.Client.clock + step * dt;
                for (int q = 0; q < nc; q++) {
                    UraniumRig.Chain c = rig.chains[q];
                    double[] X = x[q], P = xp[q], s = SET[Mth.clamp(c.kind(), 0, 3)];
                    double g = s[0], kk = 1 - Math.pow(1 - s[1], dt), da = Math.pow(s[2], dt);
                    for (int i = 0; i < X.length; i++) { double v = (X[i] - P[i]) * da; P[i] = X[i]; X[i] += v; }
                    for (int j = 0; j < 3; j++) X[j] = o0[q][j] + (w[q][j] - o0[q][j]) * Math.min(1, step / 3.0);
                    double[] R = W[q];
                    for (int i = 1; i <= c.bones().length; i++) {
                        int b = i * 3;
                        double e = (0.4 + i * 0.25) * dt * dt, len = c.len()[i - 1];
                        X[b] += s[3] * Math.sin(st * 0.11 + i * 0.9 + q * 0.6) * e;
                        X[b + 1] -= g * dt * dt;
                        X[b + 2] += s[3] * Math.cos(st * 0.13 + i * 0.8 + q * 0.7) * e;
                        double[] r = rest(c, i - 1), tg = UraniumRigClient.Body.mul(R, r[0], r[1], r[2]);
                        for (int j = 0; j < 3; j++) X[b + j] += (X[b - 3 + j] + tg[j] - X[b + j]) * kk;
                        for (int h = 0; h < ha.length; h++) push(X, P, b, ha[h], hb[h], kind.hull[h].r());
                        if (near[q] >= 0) { // les colonnes d'une meme nappe restent voisines
                            double[] Y = x[near[q]];
                            if (Y.length > b + 2) {
                                double dx = X[b] - Y[b], dy = X[b + 1] - Y[b + 1], dz = X[b + 2] - Y[b + 2], l = Math.sqrt(dx * dx + dy * dy + dz * dz) + 1e-9, l0 = gap(q, i), k = l > l0 * 1.12 ? (l - l0 * 1.12) / l : l < l0 * 0.7 ? (l - l0 * 0.7) / l : 0;
                                if (k != 0) { X[b] -= dx * k * 0.5; X[b + 1] -= dy * k * 0.5; X[b + 2] -= dz * k * 0.5; Y[b] += dx * k * 0.5; Y[b + 1] += dy * k * 0.5; Y[b + 2] += dz * k * 0.5; }
                            }
                        }
                        double[] d = UraniumRigClient.Body.unit(new double[]{X[b] - X[b - 3], X[b + 1] - X[b - 2], X[b + 2] - X[b - 1]}), f = UraniumRigClient.Body.unit(tg);
                        double cs = f[0] * d[0] + f[1] * d[1] + f[2] * d[2], lim = i == 1 ? -0.2 : 0.2;
                        if (cs < lim) { double[] t = UraniumRigClient.Body.unit(new double[]{d[0] - f[0] * cs, d[1] - f[1] * cs, d[2] - f[2] * cs}); double sn = Math.sqrt(1 - lim * lim); d = new double[]{f[0] * lim + t[0] * sn, f[1] * lim + t[1] * sn, f[2] * lim + t[2] * sn}; }
                        if (X[b - 2] + d[1] * len < floor) {
                            double dy = Mth.clamp((floor - X[b - 2]) / len, -1, 0.6), hl = Math.max(1e-6, Math.hypot(d[0], d[2])), sn = Math.sqrt(1 - dy * dy);
                            d = new double[]{d[0] / hl * sn, dy, d[2] / hl * sn};
                            P[b] += (X[b] - P[b]) * 0.5;
                            P[b + 2] += (X[b + 2] - P[b + 2]) * 0.5;
                        }
                        for (int j = 0; j < 3; j++) { double nx = X[b - 3 + j] + d[j] * len; P[b + j] += (nx - X[b + j]) * 0.3; X[b + j] = nx; }
                        R = UraniumRigClient.Body.mm(UraniumRigClient.Body.mini(f, d), R);
                    }
                }
            }
            if (fresh) for (int q = 0; q < nc; q++) System.arraycopy(x[q], 0, xo[q], 0, x[q].length);
        }

        private double[] at(UraniumRig.Pose o, String bone, double[] rw, double[] pw) {
            int i = rig.bone(bone);
            double[] a = UraniumRigClient.Body.at(o.m, i, rig.piv[i * 3], rig.piv[i * 3 + 1], rig.piv[i * 3 + 2]), r = UraniumRigClient.Body.mul(rw, a[0], a[1], a[2]);
            return new double[]{r[0] + pw[0], r[1] + pw[1], r[2] + pw[2]};
        }

        private static void push(double[] X, double[] P, int b, double[] a, double[] c, double r) {
            double ux = c[0] - a[0], uy = c[1] - a[1], uz = c[2] - a[2], t = Mth.clamp(((X[b] - a[0]) * ux + (X[b + 1] - a[1]) * uy + (X[b + 2] - a[2]) * uz) / (ux * ux + uy * uy + uz * uz + 1e-9), 0, 1);
            double dx = X[b] - a[0] - ux * t, dy = X[b + 1] - a[1] - uy * t, dz = X[b + 2] - a[2] - uz * t, l = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (l >= r || l < 1e-6) return;
            double k = (r - l) / l;
            X[b] += dx * k; X[b + 1] += dy * k; X[b + 2] += dz * k;
            P[b] += dx * k * 0.9; P[b + 1] += dy * k * 0.9; P[b + 2] += dz * k * 0.9;
        }

        private double gap(int q, int i) {
            int[] a = rig.chains[q].bones(), c = rig.chains[near[q]].bones();
            int u = a[Math.min(i, a.length - 1)] * 3, v = c[Math.min(i, c.length - 1)] * 3;
            double x = rig.piv[u] - rig.piv[v], y = rig.piv[u + 1] - rig.piv[v + 1], z = rig.piv[u + 2] - rig.piv[v + 2];
            return Math.sqrt(x * x + y * y + z * z);
        }

        double[] rest(UraniumRig.Chain c, int i) {
            int n = c.bones().length;
            if (n == 1) return new double[]{0, -c.len()[0], 0};
            int a = c.bones()[Math.min(i, n - 2)] * 3, b = c.bones()[Math.min(i, n - 2) + 1] * 3;
            double[] d = UraniumRigClient.Body.unit(new double[]{rig.piv[b] - rig.piv[a], rig.piv[b + 1] - rig.piv[a + 1], rig.piv[b + 2] - rig.piv[a + 2]});
            double l = c.len()[i];
            return new double[]{d[0] * l, d[1] * l, d[2] * l};
        }

        void cloth(UraniumRig.Pose o, Vec3 pos, float yaw, float part) {
            double[] rw = UraniumRigClient.Body.yawMat(yaw), pw = {pos.x * 16, pos.y * 16, pos.z * 16};
            for (int q = 0; q < rig.chains.length; q++) {
                UraniumRig.Chain c = rig.chains[q];
                int first = c.bones()[0], par = rig.parent[first];
                double[] a = UraniumRigClient.Body.at(o.m, par, rig.piv[first * 3], rig.piv[first * 3 + 1], rig.piv[first * 3 + 2]), R = UraniumRigClient.Body.rot(o.m, par), w = UraniumRigClient.Body.mul(rw, a[0], a[1], a[2]), prev = a;
                double[] off = new double[3];
                for (int j = 0; j < 3; j++) off[j] = w[j] + pw[j] - Mth.lerp(part, xo[q][j], x[q][j]);
                for (int i = 0; i < c.bones().length; i++) {
                    double[] e = new double[3], r = rest(c, i);
                    for (int j = 0; j < 3; j++) e[j] = Mth.lerp(part, xo[q][(i + 1) * 3 + j], x[q][(i + 1) * 3 + j]) + off[j] - pw[j];
                    e = UraniumRigClient.Body.mulT(rw, e[0], e[1], e[2]);
                    double[] d = UraniumRigClient.Body.unit(new double[]{e[0] - prev[0], e[1] - prev[1], e[2] - prev[2]}), f = UraniumRigClient.Body.unit(UraniumRigClient.Body.mul(R, r[0], r[1], r[2]));
                    R = UraniumRigClient.Body.mm(UraniumRigClient.Body.mini(f, d), R);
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
            Vec3 pos = mob.getPosition(part);
            boolean model = model();
            float yaw = model ? 180 + 24 * Mth.sin(mob.tickCount * 0.03f) : Mth.rotLerp(part, mob.yBodyRotO, mob.yBodyRot);
            if (model) cam = pos.add(0, 3, -400);
            shownYaw = yaw;
            phase = phase();
            shade = UraniumBosses.poise(mob) < 0;
            wreck = UraniumBosses.wreck(mob) || kind == UraniumForge.YLEM && UraniumBosses.attack(mob) == UraniumYlem.FEAST;
            hidden = mob.isInvisible();
            build(pose, model ? mob.tickCount : age + part, part);
            if (ready && !model) cloth(pose, pos, yaw, part);
            vis = mesh.visible[phase];
            tint = mob.hurtTime > 0 ? 0.72f : 1;
            boolean dying = UraniumBosses.attack(mob) == (kind == UraniumForge.RUFUS ? UraniumRufus.DEATH : UraniumBosses.DEATH);
            double end = clip.len;
            melt = dying && !model ? (float) Mth.clamp((age + part - (end - 34)) / 32, 0, 1) : 0;
            if (kind == UraniumForge.TITAN && dying) melt = 0; // il se referme sur lui-meme
            if (kind == UraniumForge.YLEM && !model) { int a = UraniumBosses.attack(mob); melt = a == UraniumYlem.EMBODY ? (float) Mth.clamp((age + part - 12) / 22, 0, 1) : a == UraniumYlem.REFORM ? (float) Mth.clamp(1 - (age + part) / 12, 0, 1) : a == UraniumYlem.RAISE ? (float) Mth.clamp((age + part - 6) / 19, 0, 1) : a == UraniumYlem.RETURN ? (float) Mth.clamp(1 - (age + part - 12) / 18, 0, 1) : a == UraniumYlem.INTRO ? (float) Mth.clamp(1 - (age + part) / 60, 0, 1) : 0; }
            double[] rw = UraniumRigClient.Body.yawMat(yaw);
            mesh.skin(pose.m, vis, (float) rw[0], (float) rw[6], vp, vn);
            size = model || kind == UraniumForge.TITAN ? 1 : mob.getScale();
            ex = (float) (cam.x - pos.x) / size;
            ey = (float) (cam.y - pos.y) / size;
            ez = (float) (cam.z - pos.z) / size;
            flat = model;
        }

        void submit(PoseStack ps, SubmitNodeCollector c, Vec3 at) {
            int v = vis, ph = phase;
            float mt = melt;
            mesh.need(ph);
            if (hidden && kind == UraniumForge.YLEM) return; // il est devenu un autre
            if (shade) { // ombre invoquee par Rufus : une silhouette de lumiere violette
                UraniumShade.put(c, ps, mesh.ghost[ph], (pose, vc) -> mesh.emit(pose, vc, vp, vn, v, 2, 0, 0, 0, UraniumBosses.poise(mob) == -2 ? 0xFF1F7F78 : 0xFF5A3090, 0, false));
                return;
            }
            if (hidden) { // Vesper disparait : il ne reste que ses yeux, ses fioles et ses lames
                UraniumShade.put(c, ps, mesh.glow[ph], (pose, vc) -> { mesh.emit(pose, vc, vp, vn, v, 2, 0, 0, 0, 0xFF8A8A8A, 0, false); mesh.emit(pose, vc, vp, vn, v, 1, 0, 0, 0, 0xFF909090, 0, false); });
                return;
            }
            int cl = tint < 1 ? 0xFFFFB8B8 : 0xFFFFFFFF;
            if (wreck) { UraniumShade.put(c, ps, mesh.ruin(), (pose, vc) -> mesh.emit(pose, vc, vp, vn, v, 0, ex, ey, ez, cl, 0.06f, flat, true)); UraniumShade.put(c, ps, mesh.glow[ph], (pose, vc) -> mesh.emit(pose, vc, vp, vn, v, 1, 0, 0, 0, 0xFF1C5A55, 0.5f, false)); if (kind == UraniumForge.YLEM) { double q = 0.5 + 0.5 * Math.sin((UraniumBosses.Client.clock + UraniumBosses.Client.part()) * 0.23); int g = 26 + (int) (22 * q); ps.pushPose(); ps.scale(1.02f + 0.03f * (float) q, 1.01f, 1.02f + 0.03f * (float) q); UraniumShade.put(c, ps, mesh.ghost[ph], (pose, vc) -> mesh.emit(pose, vc, vp, vn, v, 2, 0, 0, 0, 0xFF000000 | g / 4 << 16 | g << 8 | g, 0, false)); ps.popPose(); } return; }
            UraniumShade.put(c, ps, mesh.matter[ph], (pose, vc) -> mesh.emit(pose, vc, vp, vn, v, 0, ex, ey, ez, cl, mt, flat));
            double now = UraniumBosses.Client.clock + UraniumBosses.Client.part();
            int b = (int) (255 * (0.80 + 0.14 * Math.sin(now * 0.45) + 0.06 * Math.sin(now * 1.7)) * (1 - mt));
            UraniumShade.put(c, ps, mesh.glow[ph], (pose, vc) -> mesh.emit(pose, vc, vp, vn, v, 1, 0, 0, 0, 0xFF000000 | b << 16 | b << 8 | b, mt, false));
            for (Ghost g : ghosts) {
                double k = 1 - (now - g.born) / 9;
                if (k <= 0 || g.phase != ph) continue;
                int t = kind.tint[ph - 1], q = (int) (150 * k * k);
                int rgb = 0xFF000000 | (t >> 16 & 255) * q / 255 << 16 | (t >> 8 & 255) * q / 255 << 8 | (t & 255) * q / 255;
                ps.pushPose();
                ps.translate(g.at.x - at.x, g.at.y - at.y, g.at.z - at.z);
                UraniumShade.put(c, ps, mesh.ghost[ph], (pose, vc) -> mesh.emit(pose, vc, g.p, null, g.vis, 2, 0, 0, 0, rgb, 0, false));
                ps.popPose();
            }
        }
    }

    // ------------------------------------------------------------------ la detresse des enfants
    /** Attitudes calculees, communes aux six (Uriel a un autre squelette, meme principe). Valeurs en degres, glissees d'une attitude a l'autre. */
    static final class Plight {
        /** 0 bascule vers l'avant, 1 roule sur lui-meme, 2 zigzag, 3 buste, 4 tete, 5-6 bras, 7 ecart des bras, 8-9 cuisses, 10-11 genoux, 12 bassin baisse (part de sa taille) ; 13 : dernier instant. */
        static double[] want(int s, double t, int id) {
            double w = t * 0.36 + id, r = t * 0.9 + id, j = Math.sin(t * 2.9 + id) * 3, a = Math.sin(w), b = Math.sin(r);
            return switch (s) {
                case UraniumBosses.CRAWL -> new double[]{80, 0, 9 * a, -14, -34, -140 + 38 * a, -140 - 38 * a, 16, -16 + 30 * a, -16 - 30 * a, 46 - 34 * a, 46 + 34 * a, 0};
                case UraniumBosses.ROLL -> new double[]{86, t * 27 % 360, 0, 14, 24, -70, -70, 20, -50, -40, 70, 80, 0};
                case UraniumBosses.STAND -> { // il pousse sur ses bras, y arrive presque, et retombe
                    double u = (t * 0.022 + id * 0.37) % 1, up = u < 0.62 ? Math.pow(u / 0.62, 1.6) : u < 0.72 ? 1 : Math.pow(1 - (u - 0.72) / 0.28, 2);
                    yield new double[]{74 - 60 * up + j, 0, 6 * a * up, 16 + 10 * up, -20 + 20 * up + j, -76 + 40 * up, -90 + 30 * up, 12, -60 + 20 * up, -20 - 30 * up, 88 - 40 * up, 70 - 10 * up, 0.18 * up};
                }
                case UraniumBosses.FLEE -> new double[]{22 + 8 * Math.sin(r * 0.5), 0, 10 * Math.sin(r * 0.5), 12, -16, -120 + 50 * b, -110 - 50 * b, 34, -46 * b, 46 * b, 44 + 30 * b, 44 - 30 * b, 0.06};
                case UraniumBosses.HELD -> new double[]{-14 + 9 * a, 0, 8 * Math.sin(w * 1.3), -10, -26 + 8 * b, -60 + 50 * b, -50 - 50 * b, 40, -24 + 36 * b, -24 - 36 * b, 40 + 24 * b, 40 - 24 * b, 0};
                case UraniumBosses.DRAG -> new double[]{84, 0, 14 * b, -22, -44, -168 + 10 * b, -168 - 10 * b, 20, 4, 8, 10, 6, 0};
                case UraniumBosses.TOP -> new double[]{26, 0, 0, 20, 46, -20 + j, -8, 10, 0, 0, 0, 0, 0};
                case UraniumBosses.BOTTOM -> new double[]{-10, 0, 0, 0, 0, 0, 0, 0, -10 + 3 * j, 8, 20, 30 + 4 * j, 0};
                default -> new double[]{0, 0, 0, 34 + j, 16 + 6 * a, -118 + j * 2, -118 + j * 2, -26, -12, -4, 24, 16, 0.08};
            };
        }

        static double[] step(double[] c, int s, double t, int id) {
            double[] w = want(s, t, id);
            if (c == null) { c = java.util.Arrays.copyOf(w, 14); c[13] = t; return c; }
            double k = 1 - Math.exp(-Math.max(0, t - c[13]) * 0.2);
            for (int i = 0; i < 13; i++) c[i] = i == 1 ? s == UraniumBosses.ROLL ? w[1] : c[1] > 180 ? c[1] + (360 - c[1]) * k : c[1] * (1 - k) : c[i] + (w[i] - c[i]) * k;
            if (c[1] > 359.5) c[1] = 0;
            c[13] = t;
            return c;
        }

        /** n : bassin, buste, tete, bras g d, cuisses g d, genoux g d. thick : epaisseur du corps couche, en pixels. */
        static void apply(double[] c, UraniumRig.Pose o, UraniumRig rig, String[] n, double thick) {
            double hip = rig.piv[rig.bone(n[0]) * 3 + 1], lie = Math.sin(Math.toRadians(Mth.clamp(c[0], 0, 90)));
            o.p[1] += (float) (thick * lie - hip * c[12]);
            o.p[2] -= (float) (hip * lie * 0.8);
            t(o, 0, 0, 1, 0, c[2]);
            t(o, 0, 1, 0, 0, c[0]);
            t(o, 0, 0, 1, 0, c[1]);
            t(o, rig.bone(n[1]), 1, 0, 0, c[3]);
            t(o, rig.bone(n[2]), 1, 0, 0, c[4]);
            for (int i = 0; i < 2; i++) {
                t(o, rig.bone(n[3 + i]), 0, 0, 1, (i == 0 ? 1 : -1) * c[7]);
                t(o, rig.bone(n[3 + i]), 1, 0, 0, c[5 + i]);
                t(o, rig.bone(n[5 + i]), 1, 0, 0, c[8 + i]);
                t(o, rig.bone(n[7 + i]), 1, 0, 0, c[10 + i]);
            }
        }

        private static void t(UraniumRig.Pose o, int bone, double x, double y, double z, double deg) { if (Math.abs(deg) > 0.01) UraniumRigClient.Body.turn(o.q, bone * 4, x, y, z, deg, false); }
    }

    // ------------------------------------------------------------------ boucle
    @SubscribeEvent
    public static void onTick(net.neoforged.neoforge.client.event.ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) BODIES.clear();
        else if (!mc.isPaused()) {
            BODIES.keySet().removeIf(m -> m.isRemoved());
            for (Mob m : java.util.List.copyOf(BODIES.keySet())) { Body b = body(m); if (!b.model()) b.clientTick(); }
        }
        for (Body3 b : LOOKS.values()) if (b.used > 0 && Util.getMillis() - b.used > 60000) { b.free(); b.used = 0; }
    }

    static final class State extends EntityRenderState { Body body; Vec3 at = Vec3.ZERO; }

    static final class Renderer extends EntityRenderer<Mob, State> {
        Renderer(EntityRendererProvider.Context c, float shadow) { super(c); shadowRadius = shadow; }
        @Override public State createRenderState() { return new State(); }
        @Override public boolean shouldRender(Mob e, Frustum f, double x, double y, double z) { return true; }
        @Override protected boolean affectedByCulling(Mob e) { return false; }

        @Override
        public void extractRenderState(Mob e, State s, float part) {
            super.extractRenderState(e, s, part);
            s.body = body(e);
            s.at = e.getPosition(part);
            if (s.body.name.isEmpty()) s.body.clientTick();
            s.body.prepare(part, entityRenderDispatcher.camera == null ? s.at : entityRenderDispatcher.camera.position());
        }

        @Override
        public void submit(State s, PoseStack ps, SubmitNodeCollector c, CameraRenderState cam) {
            if (s.body != null) { ps.pushPose(); ps.scale(s.body.size, s.body.size, s.body.size); s.body.submit(ps, c, s.at); ps.popPose(); }
            super.submit(s, ps, c, cam);
        }
    }
}
