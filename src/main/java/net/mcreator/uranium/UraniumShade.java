package net.mcreator.uranium;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/**
 * Compatibilite avec les shaders (Iris).
 *
 * Quand un pack de shaders est actif, Iris n'affiche que les objets dessines avec ses propres programmes : les boss, leurs attaques,
 * les ciels et les ailes d'Uriel, qui ont chacun leur programme, disparaissaient. Tous ces dessins passent donc par put() :
 * sans shaders ils suivent le chemin normal ; avec shaders ils sont mis de cote, puis dessines juste apres l'image du pack,
 * avec la profondeur du monde (le decor passe bien devant). Cela marche avec tous les packs.
 *
 * Les effets (UraniumVfx) suivent la meme route des qu'un boss est a l'ecran : dessines avant lui dans l'image du pack, leurs pixels presque invisibles
 * ecrivaient dans la profondeur et le boss, dessine apres, y laissait des trous (« certains effets rendent les boss transparents », 2026-12-28).
 *
 * Iris n'est pas obligatoire : on ne lui parle que par reflexion.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
public class UraniumShade {
    private record Job(PoseStack.Pose pose, SubmitNodeCollector.CustomGeometryRenderer draw) {}

    /** ordre -> type de rendu -> dessins ; les ordres de 1000 et plus sont transparents, donc dessines apres les opaques. */
    private static final TreeMap<Integer, Map<RenderType, List<Job>>> LATER = new TreeMap<>();
    private static MultiBufferSource.BufferSource buffers;
    private static Object api;
    private static Method inUse, shadows;
    private static boolean looked, open;
    /** Un boss (ou un ciel de boss) opaque a ete dessine apres le pack a l'image precedente. */
    private static boolean busy;

    // ------------------------------------------------------------------ effets
    /** Comme la particule translucide du jeu, mais sans ecrire dans la profondeur : une lueur ne cache plus ce qui est dessine apres elle. */
    static final com.mojang.blaze3d.pipeline.RenderPipeline MOTE_P = com.mojang.blaze3d.pipeline.RenderPipeline.builder(net.minecraft.client.renderer.RenderPipelines.PARTICLE_SNIPPET).withLocation(UraniumRigClient.id("pipeline/mote"))
            .withColorTargetState(new com.mojang.blaze3d.pipeline.ColorTargetState(com.mojang.blaze3d.pipeline.BlendFunction.TRANSLUCENT)).withDepthStencilState(new com.mojang.blaze3d.pipeline.DepthStencilState(com.mojang.blaze3d.platform.CompareOp.LESS_THAN_OR_EQUAL, false)).build();
    static final net.minecraft.client.particle.SingleQuadParticle.Layer MOTE = new net.minecraft.client.particle.SingleQuadParticle.Layer(true, net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_PARTICLES, MOTE_P);
    private static final com.mojang.blaze3d.pipeline.RenderPipeline LATE_P = UraniumRigClient.pipe("mote_late", "position_tex_color", com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX_COLOR, com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, false)
            .withSampler("Sampler0").withColorTargetState(new com.mojang.blaze3d.pipeline.ColorTargetState(com.mojang.blaze3d.pipeline.BlendFunction.TRANSLUCENT)).build();
    private static final RenderType LATE = RenderType.create("uranium_mote_late", net.minecraft.client.renderer.rendertype.RenderSetup.builder(LATE_P).withTexture("Sampler0", net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_PARTICLES).bufferSize(1 << 18).createRenderSetup());

    /** Une particule deja orientee, relative a la camera. */
    private record Quad(float x, float y, float z, org.joml.Quaternionf turn, float size, float u0, float u1, float v0, float v1, int color) {}
    private static final List<Quad> QUADS = new ArrayList<>();

    @SubscribeEvent
    public static void onPipelines(net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent e) { e.registerPipeline(MOTE_P); e.registerPipeline(LATE_P); }

    /** Les boss proches : centre et rayon, releves a chaque tick. */
    private static final List<net.minecraft.world.phys.Vec3> WHO = new ArrayList<>();
    private static final List<Double> WIDE = new ArrayList<>();

    /** Un grand effet qui passe devant un boss s'allege : on doit toujours voir ce qu'il prepare. x, y, z : par rapport a la camera. */
    static float veil(float x, float y, float z, float size, net.minecraft.world.phys.Vec3 cam) {
        double k = Math.clamp((0.75 - size / Math.sqrt(x * x + y * y + z * z + 1e-4)) / 0.35, 0, 1); // collee a l'oeil, elle boucherait la vue
        if (size < 0.3f || WHO.isEmpty()) return (float) k;
        for (int i = 0; i < WHO.size(); i++) {
            net.minecraft.world.phys.Vec3 b = WHO.get(i).subtract(cam);
            double far = b.length(), r = WIDE.get(i);
            if (far < 1) continue;
            double along = (x * b.x + y * b.y + z * b.z) / far;
            if (along < 0.2 || along > far - r * 0.3) continue; // derriere la camera, ou derriere le boss
            double px = x - b.x / far * along, py = y - b.y / far * along, pz = z - b.z / far * along, zoom = far / along;
            double gap = Math.sqrt(px * px + py * py + pz * pz) * zoom - r - size * zoom * 0.6; // ce qui le separe de la silhouette, a la distance du boss
            k = Math.min(k, Math.clamp(0.22 + gap / Math.max(1, r) * 0.78, 0.22, 1));
        }
        return (float) k;
    }

    /** Garde la particule pour la dessiner apres les boss ; faux : qu'elle suive le chemin normal. light : lumiere du monde a cet endroit. */
    static boolean later(float x, float y, float z, org.joml.Quaternionf turn, float size, float u0, float u1, float v0, float v1, int color, int light) {
        // les particules sont relevees avant onFrame : « open » ne dit rien ici, et la liste n'est videe qu'une fois dessinee
        if (!busy || !active()) return false;
        if (QUADS.size() > 60000) QUADS.clear();
        var level = Minecraft.getInstance().level;
        float day = level == null ? 1 : 1 - level.getSkyDarken() / 15f, k = 0.12f + 0.88f * Math.max(light >> 4 & 15, (light >> 20 & 15) * day) / 15f;
        int c = color & 0xFF000000 | (int) ((color >> 16 & 255) * k) << 16 | (int) ((color >> 8 & 255) * k) << 8 | (int) ((color & 255) * k);
        QUADS.add(new Quad(x, y, z, new org.joml.Quaternionf(turn), size, u0, u1, v0, v1, c));
        return true;
    }

    private static void motes() {
        var vc = buffers.getBuffer(LATE);
        var v = new org.joml.Vector3f();
        for (Quad q : QUADS) for (int i = 0; i < 4; i++) {
            boolean right = i < 2, up = i == 1 || i == 2;
            v.set(right ? 1 : -1, up ? 1 : -1, 0).rotate(q.turn).mul(q.size).add(q.x, q.y, q.z);
            vc.addVertex(v.x, v.y, v.z).setUv(right ? q.u1 : q.u0, up ? q.v0 : q.v1).setColor(q.color);
        }
        buffers.endBatch(LATE);
    }

    static {
        // Dans MCreator (pas dans le jeu final), un controle OpenGL plante des qu'Iris dessine des yeux lumineux, meme ceux d'une araignee.
        if (ModList.get().isLoaded("iris")) System.setProperty("neoforge.disableGlValidation", "true");
    }

    /** Un pack de shaders dessine-t-il le monde en ce moment ? */
    public static boolean active() {
        if (!looked) {
            looked = true;
            if (ModList.get().isLoaded("iris")) try {
                Class<?> c = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                inUse = c.getMethod("isShaderPackInUse");
                shadows = c.getMethod("isRenderingShadowPass");
                api = c.getMethod("getInstance").invoke(null);
                // Iris doit savoir que nos particules sont des particules
                Class<?> program = Class.forName("net.irisshaders.iris.api.v0.IrisProgram");
                c.getMethod("assignPipeline", com.mojang.blaze3d.pipeline.RenderPipeline.class, program).invoke(api, MOTE_P, program.getField("PARTICLES_TRANSLUCENT").get(null));
            } catch (ReflectiveOperationException | LinkageError e) {
                UraniumMod.LOGGER.warn("Iris is present but its API could not be used: custom boss rendering may be hidden by shader packs", e);
                api = null;
            }
        }
        return api != null && ask(inUse);
    }

    private static boolean ask(Method m) {
        try { return (boolean) m.invoke(api); } catch (ReflectiveOperationException e) { return false; }
    }

    public static void put(OrderedSubmitNodeCollector c, PoseStack ps, RenderType type, SubmitNodeCollector.CustomGeometryRenderer draw) { put(0, c, ps, type, draw); }

    /** « open » : pendant le rendu du monde seulement ; un apercu dans un menu (inventaire, arbre technologique) garde le chemin normal. */
    public static void put(int order, OrderedSubmitNodeCollector c, PoseStack ps, RenderType type, SubmitNodeCollector.CustomGeometryRenderer draw) {
        if (!open || !active()) { c.submitCustomGeometry(ps, type, draw); return; }
        if (ask(shadows)) return; // pas d'ombre portee : le pack ne sait pas dessiner ces formes
        LATER.computeIfAbsent(order + (type.hasBlending() ? 1000 : 0), k -> new LinkedHashMap<>()).computeIfAbsent(type, k -> new ArrayList<>()).add(new Job(ps.last().copy(), draw));
    }

    @SubscribeEvent
    public static void onFrame(RenderFrameEvent.Pre e) {
        LATER.clear();
        active();
        open = Minecraft.getInstance().level != null;
    }

    @SubscribeEvent
    public static void onAfterLevel(RenderLevelStageEvent.AfterLevel e) {
        open = false;
        busy = !LATER.isEmpty() && LATER.firstKey() < 1000;
        if (LATER.isEmpty() && QUADS.isEmpty()) return;
        if (buffers == null) buffers = MultiBufferSource.immediate(new ByteBufferBuilder(1 << 20));
        var view = RenderSystem.getModelViewStack();
        view.pushMatrix();
        view.set(e.getModelViewMatrix());
        try {
            for (Map<RenderType, List<Job>> step : LATER.values()) for (Map.Entry<RenderType, List<Job>> t : step.entrySet()) {
                var vc = buffers.getBuffer(t.getKey());
                for (Job j : t.getValue()) j.draw.render(j.pose, vc);
                buffers.endBatch(t.getKey());
            }
            if (!QUADS.isEmpty()) motes();
        } finally {
            view.popMatrix();
            LATER.clear();
            QUADS.clear();
        }
    }

    /** La pluie du monde normal ne doit pas assombrir les dimensions des boss (les packs s'en servent pour leur brouillard). */
    @SubscribeEvent
    public static void onTick(ClientTickEvent.Pre e) {
        var level = Minecraft.getInstance().level;
        WHO.clear();
        WIDE.clear();
        var who = Minecraft.getInstance().player;
        if (level != null && who != null) for (var mob : level.entitiesForRendering()) if (mob instanceof net.minecraft.world.entity.LivingEntity b && UraniumBosses.isBoss(b) && b.distanceToSqr(who) < 96 * 96) { WHO.add(b.getBoundingBox().getCenter()); WIDE.add(b.getBbHeight() * 0.5); }
        if (level != null && UraniumNight.here(level)) { level.setRainLevel(0); level.setThunderLevel(0); }
    }
}
