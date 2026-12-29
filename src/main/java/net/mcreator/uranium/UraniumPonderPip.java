package net.mcreator.uranium;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.BlockModelRenderState;
import net.minecraft.client.renderer.block.BlockModelResolver;
import net.minecraft.client.renderer.block.model.BlockDisplayContext;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

/**
 * PONDER 3D : rendu de VRAIS blocs (modeles, etats, eclairage) dans un ecran GUI, avec camera orbitale.
 *
 * Principe (MC 26.1 / NeoForge 26.1.2.95) : un "picture-in-picture" (PiP) est une sous-scene 3D rendue dans une
 * texture hors-ecran puis collee dans le GUI (c'est ce que Minecraft fait pour l'entite du joueur dans
 * l'inventaire : GuiEntityRenderer). Ici on enregistre notre propre PiP, {@link Renderer}, via
 * RegisterPictureInPictureRenderersEvent, et PonderScreen lui envoie un {@link State} par image avec
 * GuiGraphicsExtractor#submitPictureInPictureRenderState.
 *
 * Chaque {@link Box} = un BlockState dessine avec son modele reel (BlockModelResolver -> BlockModelRenderState),
 * translate/etire dans l'espace monde (1 unite = 1 bloc, origine = coin du bloc). Les boites etirees servent aussi
 * aux dalles de la plateforme (0.5 de haut) et aux cables/tuyaux (barres fines).
 *
 * Reference des sources lues : voir Projets/Mod Uranium/Ponder - animations (vault Obsidian).
 */
@EventBusSubscriber(Dist.CLIENT)
public final class UraniumPonderPip {
    private UraniumPonderPip() {}

    /** Lumiere pleine (15,15) et pas de surcouche rouge de degats. */
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final int NO_OVERLAY = 0xA0000;

    @SubscribeEvent
    public static void onRegisterPip(RegisterPictureInPictureRenderersEvent event) {
        event.register(State.class, Renderer::new);
    }

    /**
     * Rotation de camera partagee entre le rendu 3D et la projection 2D des overlays (objets qui circulent, bulles) :
     * Z(180 deg) pour remettre le Y vers le haut dans le repere GUI (comme InventoryScreen), puis pitch (X), puis yaw (Y).
     */
    public static Quaternionf cameraRotation(float yawDeg, float pitchDeg) {
        // Pitch NEGATIF : apres rotateZ(PI) et le scale(s, s, -s) du PiP, l'observateur est du cote -Z ; un pitch positif
        // faisait regarder la scene PAR EN DESSOUS (bug 2026-12-08 : blocs caches sous la plateforme).
        return new Quaternionf().rotateZ((float) Math.PI)
                .rotateX((float) Math.toRadians(-pitchDeg))
                .rotateY((float) Math.toRadians(yawDeg));
    }

    /** Un bloc a dessiner : position du coin min, echelle par axe. */
    public record Box(BlockState state, float x, float y, float z, float sx, float sy, float sz) {}

    /** Une structure finie : modele d'un seul tenant (id de UraniumStructures), « turbine » (aubes) ou « relay1 », « relay2 » (parabole). x, y, z : coin du bloc central ; t : ticks ; grow : apparition. */
    public record Show(String id, java.util.Set<UraniumStructures.Cell> keep, float x, float y, float z, float t, float grow) {}

    /** Etat envoye au PiP a chaque image (record : l'egalite sert au pool de renderers de NeoForge). */
    public record State(List<Box> boxes, List<Show> shows, float yaw, float pitch, float cx, float cy, float cz,
                        int x0, int y0, int x1, int y1, float scale,
                        @Nullable ScreenRectangle scissorArea, @Nullable ScreenRectangle bounds)
            implements PictureInPictureRenderState {
        public State(List<Box> boxes, List<Show> shows, float yaw, float pitch, float cx, float cy, float cz,
                     int x0, int y0, int x1, int y1, float scale, @Nullable ScreenRectangle scissorArea) {
            this(boxes, shows, yaw, pitch, cx, cy, cz, x0, y0, x1, y1, scale, scissorArea,
                    PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea));
        }
    }

    public static final class Renderer extends PictureInPictureRenderer<State> {
        private final BlockModelResolver resolver = new BlockModelResolver(Minecraft.getInstance().getModelManager());
        private final BlockModelRenderState blockState = new BlockModelRenderState();

        public Renderer(MultiBufferSource.BufferSource bufferSource) {
            super(bufferSource);
        }

        @Override
        public Class<State> getRenderStateClass() {
            return State.class;
        }

        @Override
        protected float getTranslateY(int height, int guiScale) {
            return height / 2.0F;
        }

        @Override
        protected String getTextureLabel() {
            return "uranium_ponder";
        }

        @Override
        protected void renderToTexture(State state, PoseStack pose) {
            Minecraft mc = Minecraft.getInstance();
            // Eclairage "entite dans l'UI" (directions fixes dans le repere ecran), comme GuiEntityRenderer.
            mc.gameRenderer.getLighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
            FeatureRenderDispatcher dispatcher = mc.gameRenderer.getFeatureRenderDispatcher();
            SubmitNodeCollector collector = dispatcher.getSubmitNodeStorage();

            pose.mulPose(cameraRotation(state.yaw(), state.pitch()));
            pose.translate(-state.cx(), -state.cy(), -state.cz());

            BlockDisplayContext context = BlockDisplayContext.create();
            for (Box box : state.boxes()) {
                pose.pushPose();
                pose.translate(box.x(), box.y(), box.z());
                pose.scale(box.sx(), box.sy(), box.sz());
                boolean own = UraniumWindTurbineRenderer.preview(UraniumReactor.path(box.state()), pose, collector); // eolienne et panneau solaire : pas de modele de bloc
                if (!own) resolver.update(blockState, box.state(), context);
                if (own || blockState.isEmpty()) { pose.popPose(); continue; }
                blockState.submitMultiLayer(pose, collector, FULL_BRIGHT, NO_OVERLAY, 0);
                pose.popPose();
            }
            for (Show w : state.shows()) {
                pose.pushPose();
                pose.translate(w.x() + 0.5f, w.y() + 0.5f, w.z() + 0.5f);
                pose.scale(w.grow(), w.grow(), w.grow());
                pose.translate(-0.5f, -0.5f, -0.5f);
                if (w.id().equals("turbine")) UraniumReactorClient.Rotor.preview(w.t(), pose, collector);
                else if (w.id().startsWith("relay")) UraniumRelay.Client.preview(w.id().charAt(5) - '0', w.t(), pose, collector);
                else UraniumStructures.Client.Draw.preview(w.id(), w.keep(), w.t(), pose, collector);
                pose.popPose();
            }
            dispatcher.renderAllFeatures();
        }
    }
}
