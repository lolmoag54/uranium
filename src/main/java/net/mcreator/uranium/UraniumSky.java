package net.mcreator.uranium;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.shaders.UniformType;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexFormat;

import java.util.Map;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.Random;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.state.LightmapRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.CustomSkyboxRenderer;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector4f;

/**
 * Le ciel du Wasteland : nuages de cendre, soleil voile, aurores, eclairs et ruines a l'horizon (assets/uranium/shaders/core/wasteland_sky),
 * la brume et la lumiere qui vont avec, et les tempetes de cendre quand il pleut dans les autres dimensions.
 *
 * Tout se passe sur l'ecran du joueur, rien n'est ecrit dans les fichiers de la dimension : les mondes deja crees en profitent et MCreator n'efface rien.
 * Chaque biome a son humeur (MOODS) et on glisse de l'une a l'autre. Avec un pack de shaders, ce ciel est dessine apres l'image du pack, sauf au ras de l'horizon.
 * Les textures viennent de tools/atelier/ciel.js.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
public final class UraniumSky {
    private static final int COVER = 8, STORM = 9, RUINS = 10;
    private static final Map<String, float[]> MOODS = Map.ofEntries(
            Map.entry("sulfuricwasteland", mood(0x7CFF5A, .8f, 0xC8FF6A, .25f, .62f, 0, .8f)), Map.entry("red_forest", mood(0xFF7A3A, .4f, 0xFF6A20, .6f, .5f, 0, .5f)),
            Map.entry("trinitite_desert", mood(0x4CFFB0, 1, 0x7CFFC0, .4f, .3f, 0, .35f)), Map.entry("yellowcake_flats", mood(0xFFE45A, .45f, 0xFFC23A, .4f, .4f, 0, .5f)),
            Map.entry("coolant_marsh", mood(0x4AF0FF, .9f, 0x3AD0FF, .4f, .6f, 0, .6f)), Map.entry("coolant_sea", mood(0x39C8FF, 1.1f, 0x2AA8FF, .5f, .45f, 0, .25f)),
            Map.entry("nuclear_winter", mood(0xA8C8FF, .35f, 0x8098B0, .15f, .9f, .25f, .5f)), Map.entry("dead_city", mood(0x9AB0A0, .3f, 0xFF9A4A, .8f, .72f, 0, 1)),
            Map.entry("corium_badlands", mood(0xFF4A1A, .3f, 0xFF5A14, 1.2f, .82f, .5f, .8f)), Map.entry("mutant_grove", mood(0xC05AFF, .9f, 0x6AF0E0, .3f, .4f, 0, .3f)));

    /** Aurore (couleur, force), feux de l'horizon (couleur, force), nuages, orage, ruines ; forces de 0 a 1. */
    private static float[] mood(int aurora, float veil, int fire, float glow, float cover, float storm, float ruins) {
        return new float[]{ARGB.redFloat(aurora), ARGB.greenFloat(aurora), ARGB.blueFloat(aurora), veil, ARGB.redFloat(fire), ARGB.greenFloat(fire), ARGB.blueFloat(fire), glow, cover, storm, ruins};
    }

    /** Humeur a l'ecran, entre deux biomes. */
    private static final float[] now = MOODS.get("sulfuricwasteland").clone();
    /** Couleur de la brume, sans la lueur de la nuit. */
    private static final float[] haze = {.5f, .6f, .5f};
    private static final Random R = new Random();
    private static long last;
    private static float day = 1, flash, flashAt;
    private static int again, rumble;

    static boolean here(Level l) { return l != null && l.dimension().identifier().getNamespace().equals(UraniumBosses.MODID) && l.dimension().identifier().getPath().equals(UraniumBiomes.DIM); }

    private static float step(float a, float b, float x) { float t = Math.clamp((x - a) / (b - a), 0, 1); return t * t * (3 - 2 * t); }

    // ------------------------------------------------------------------ brume et lumiere
    /** Couleurs d'origine un peu ternies ; la nuit n'est jamais noire, elle garde la lueur des aurores et des feux. */
    @SubscribeEvent
    static void fog(ViewportEvent.ComputeFogColor e) {
        Minecraft mc = Minecraft.getInstance();
        if (!here(mc.level) || e.getCamera().getFluidInCamera() != FogType.NONE || e.getCamera().entity() instanceof LivingEntity x && (x.hasEffect(MobEffects.BLINDNESS) || x.hasEffect(MobEffects.DARKNESS))) return;
        long t = System.nanoTime();
        float k = t - last > 2_000_000_000L ? 1 : (t - last) / 1.5e9f; // premiere image : pas de glissement
        last = t;
        float[] want = MOODS.getOrDefault(UraniumBiomes.biome(mc.level.getBiome(e.getCamera().blockPosition())), MOODS.get("sulfuricwasteland"));
        for (int i = 0; i < now.length; i++) now[i] += (want[i] - now[i]) * k;
        float pt = (float) e.getPartialTick(), up = Mth.cos(e.getCamera().attributeProbe().getValue(EnvironmentAttributes.SUN_ANGLE, pt) * Mth.DEG_TO_RAD), rain = mc.level.getRainLevel(pt);
        day = step(-.18f, .22f, up);
        float r = e.getRed(), g = e.getGreen(), b = e.getBlue(), grey = r * .30f + g * .59f + b * .11f, keep = .76f - .2f * rain, dim = .92f + .4f * rain + .7f * mc.level.getThunderLevel(pt); // le jeu noircit deja la brume sous la pluie : une tempete de cendre reste claire
        haze[0] = (grey + (r - grey) * keep) * dim;
        haze[1] = (grey + (g - grey) * keep) * dim;
        haze[2] = (grey + (b - grey) * keep) * dim;
        e.setRed(haze[0] + glow(0));
        e.setGreen(haze[1] + glow(1));
        e.setBlue(haze[2] + glow(2));
    }

    private static float glow(int i) { return (1 - day) * (.012f + now[i] * now[3] * .035f + now[4 + i] * now[7] * .05f); }

    /** Teinte la lumiere du ciel : brume le jour, or au couchant, aurore la nuit. Un eclair eclaire tout le paysage. */
    private static void light(float sunY, float rain, float bolt) {
        LightmapRenderState l = Minecraft.getInstance().gameRenderer.getGameRenderState().lightmapRenderState;
        if (!l.needsUpdate) return; // sinon la teinte s'ajouterait a celle de l'image d'avant
        float top = Math.max(.05f, Math.max(haze[0], Math.max(haze[1], haze[2]))), low = step(.45f, .02f, sunY) * step(-.2f, .02f, sunY) * (1 - rain * .7f);
        Vector3f c = new Vector3f(l.skyLightColor).mul(new Vector3f(1).lerp(new Vector3f(haze[0], haze[1], haze[2]).div(top), .30f * day));
        c.lerp(new Vector3f(1, .72f, .46f).mul(Math.max(c.x, Math.max(c.y, c.z))), .7f * low); // l'or du couchant remplace le bleu du soir
        Vector3f gleam = new Vector3f(now[0], now[1], now[2]).mul(now[3] * .8f).add(new Vector3f(now[4], now[5], now[6]).mul(now[7] * .6f)).add(.22f, .24f, .32f);
        l.skyLightColor = c.lerp(gleam.div(Math.max(gleam.x, Math.max(gleam.y, gleam.z))), (1 - day) * .6f);
        l.skyFactor += bolt * .5f;
    }

    // ------------------------------------------------------------------ ciel
    static final RenderPipeline PIPE = RenderPipeline.builder().withUniform("DynamicTransforms", UniformType.UNIFORM_BUFFER).withUniform("Projection", UniformType.UNIFORM_BUFFER).withUniform("Fog", UniformType.UNIFORM_BUFFER)
            .withLocation(UraniumRigClient.id("pipeline/wasteland_sky")).withVertexShader(UraniumRigClient.id("core/wasteland_sky")).withFragmentShader(UraniumRigClient.id("core/wasteland_sky")).withSampler("Sampler0").withSampler("Sampler1")
            .withVertexFormat(DefaultVertexFormat.POSITION, VertexFormat.Mode.TRIANGLES).withCull(false).withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).withDepthStencilState(new DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false)).build();
    private static final Identifier NOISE = UraniumRigClient.id("textures/environment/wasteland_noise.png"), RUIN = UraniumRigClient.id("textures/environment/wasteland_skyline.png");
    private static final Vector4f sky = new Vector4f();
    private static final Vector3f sun = new Vector3f();
    private static final Matrix4f data = new Matrix4f();
    private static GpuBuffer box;
    /** Brouillard de l'image en cours, garde pour le dessin apres le pack de shaders. */
    private static GpuBufferSlice mist;

    @SubscribeEvent
    static void onPipelines(RegisterRenderPipelinesEvent e) { e.registerPipeline(PIPE); }

    /** Variantes des sols, plantes et minerais (tools/atelier/sols.js) : un pack integre, toujours actif, que MCreator ne reecrit pas. */
    @SubscribeEvent
    static void packs(AddPackFindersEvent e) { e.addPackFinders(UraniumRigClient.id("resourcepacks/wasteland"), PackType.CLIENT_RESOURCES, Component.literal("Wasteland"), PackSource.BUILT_IN, true, Pack.Position.TOP); }

    private static final CustomSkyboxRenderer SKY = new CustomSkyboxRenderer() {
        @Override
        public boolean renderSky(net.minecraft.client.renderer.state.level.LevelRenderState l, net.minecraft.client.renderer.state.level.SkyRenderState s, Matrix4fc view, Runnable fog) {
            fog.run();
            mist = RenderSystem.getShaderFog();
            if (UraniumShade.active()) return false;
            draw(view, 1);
            mist = null;
            return true;
        }
    };

    @SubscribeEvent
    static void extract(ExtractLevelRenderStateEvent e) {
        ClientLevel level = e.getLevel();
        mist = null;
        if (!here(level)) return;
        var s = e.getRenderState().skyRenderState;
        float pt = e.getDeltaTracker().getGameTimeDeltaPartialTick(false), rain = level.getRainLevel(pt), bolt = flash * (float) Math.pow(.7, pt) * (Minecraft.getInstance().options.hideLightningFlash().get() ? .15f : 1);
        sun.set(-Mth.sin(s.sunAngle), Mth.cos(s.sunAngle), 0);
        sky.set(ARGB.redFloat(s.skyColor), ARGB.greenFloat(s.skyColor), ARGB.blueFloat(s.skyColor), 1);
        float grey = sky.x * .30f + sky.y * .59f + sky.z * .11f;
        sky.set(Mth.lerp(.8f, grey, sky.x) + glow(0) * .9f, Mth.lerp(.8f, grey, sky.y) + glow(1) * .9f, Mth.lerp(.8f, grey, sky.z) + glow(2) * .9f, 1);
        data.set(now[0], now[1], now[2], now[3], now[4], now[5], now[6], now[7], Mth.lerp(rain * .85f, now[COVER], 1), day, Math.min(1, s.starBrightness * 1.9f) * (1 - rain), bolt,
                flashAt, (level.getGameTime() % 1_728_000 + pt) / 20, Math.max(now[STORM], rain), now[RUINS]);
        e.getRenderState().customSkyboxRenderer = SKY;
        light(sun.y, rain, bolt);
    }

    @SubscribeEvent
    static void afterPack(RenderLevelStageEvent.AfterLevel e) {
        if (mist == null) return;
        GpuBufferSlice old = RenderSystem.getShaderFog();
        RenderSystem.setShaderFog(mist);
        mist = null;
        draw(e.getModelViewMatrix(), 0);
        RenderSystem.setShaderFog(old);
    }

    /** full : 1, le ciel entier ; 0, par-dessus celui d'un pack. */
    private static void draw(Matrix4fc view, float full) {
        Minecraft mc = Minecraft.getInstance();
        if (box == null) box = cube();
        sky.w = full;
        GpuBufferSlice values = RenderSystem.getDynamicUniforms().writeTransform(view, sky, sun, data);
        var to = mc.getMainRenderTarget();
        var noise = mc.getTextureManager().getTexture(NOISE).getTextureView(); // avant la passe : le premier appel charge l'image
        var ruin = mc.getTextureManager().getTexture(RUIN).getTextureView();
        try (RenderPass p = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Wasteland sky", to.getColorTextureView(), OptionalInt.empty(), to.getDepthTextureView(), OptionalDouble.empty())) {
            p.setPipeline(PIPE);
            RenderSystem.bindDefaultUniforms(p);
            p.setUniform("DynamicTransforms", values);
            p.bindTexture("Sampler0", noise, RenderSystem.getSamplerCache().getRepeat(FilterMode.LINEAR));
            p.bindTexture("Sampler1", ruin, RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST));
            p.setVertexBuffer(0, box);
            p.draw(0, 36);
        }
    }

    private static GpuBuffer cube() {
        try (ByteBufferBuilder bytes = ByteBufferBuilder.exactlySized(36 * DefaultVertexFormat.POSITION.getVertexSize())) {
            BufferBuilder b = new BufferBuilder(bytes, VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION);
            for (int face = 0; face < 6; face++) for (int k : new int[]{0, 1, 2, 2, 1, 3}) {
                float u = (k & 1) * 20 - 10, v = (k >> 1) * 20 - 10, w = face % 2 * 20 - 10;
                b.addVertex(face < 2 ? w : u, face < 2 ? u : face < 4 ? w : v, face < 4 ? v : w);
            }
            try (MeshData mesh = b.buildOrThrow()) { return RenderSystem.getDevice().createBuffer(() -> "Wasteland sky box", GpuBuffer.USAGE_VERTEX, mesh.vertexBuffer()); }
        }
    }

    // ------------------------------------------------------------------ eclairs, cendre au vent
    @SubscribeEvent
    static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        ClientLevel l = mc.level;
        if (!here(l) || mc.isPaused()) return;
        Vec3 cam = mc.gameRenderer.getMainCamera().position();
        float rain = l.getRainLevel(1), rage = Math.max(now[STORM], rain * .8f);
        flash = flash < .01f ? 0 : flash * .7f;
        if (again > 0 && --again == 0) flash = .75f;
        if (R.nextFloat() < rage * .008f) { flash = 1; flashAt = R.nextFloat() * Mth.TWO_PI - Mth.PI; again = 3 + R.nextInt(3); rumble = 25 + R.nextInt(70); }
        if (rumble > 0 && --rumble == 0) l.playLocalSound(cam.x + Mth.cos(flashAt) * 24, cam.y + 8, cam.z + Mth.sin(flashAt) * 24, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.WEATHER, .5f + rage, .45f + R.nextFloat() * .2f, false);

        double rate = UraniumVfx.Client.quality().rate;
        int tint = ARGB.colorFromFloat(1, Math.min(1, haze[0] + glow(0)), Math.min(1, haze[1] + glow(1)), Math.min(1, haze[2] + glow(2)));
        for (double n = rain * 13 * rate; n > R.nextDouble(); n--) {
            Vec3 at = cam.add(R.nextGaussian() * 7 - 6, R.nextDouble() * 10 - 3, R.nextGaussian() * 7 - 2); // nait du cote d'ou vient le vent
            BlockPos p = BlockPos.containing(at);
            if (l.getBrightness(LightLayer.SKY, p) > 9 && l.getBlockState(p).isAir()) UraniumVfx.Client.run("storm/ash", at, new Vec3(1, -.12, .3), 1, tint);
        }
    }

    private UraniumSky() {}
}
