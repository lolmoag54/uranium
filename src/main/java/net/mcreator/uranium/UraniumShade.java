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
        open = Minecraft.getInstance().level != null;
    }

    @SubscribeEvent
    public static void onAfterLevel(RenderLevelStageEvent.AfterLevel e) {
        open = false;
        if (LATER.isEmpty()) return;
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
        } finally {
            view.popMatrix();
            LATER.clear();
        }
    }

    /** La pluie du monde normal ne doit pas assombrir les dimensions des boss (les packs s'en servent pour leur brouillard). */
    @SubscribeEvent
    public static void onTick(ClientTickEvent.Pre e) {
        var level = Minecraft.getInstance().level;
        if (level != null && UraniumNight.here(level)) { level.setRainLevel(0); level.setThunderLevel(0); }
    }
}
