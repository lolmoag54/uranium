package net.mcreator.radiocraft;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Map;
import java.util.WeakHashMap;
import net.mcreator.radiocraft.block.WindturbineBlock;
import net.mcreator.radiocraft.block.entity.WindturbineBlockEntity;
import net.mcreator.radiocraft.client.model.Modeleolienne;
import net.mcreator.radiocraft.init.RadiocraftModBlockEntities;
import net.mcreator.radiocraft.procedures.WindturbineConditionDeLectureFastProcedure;
import net.mcreator.radiocraft.procedures.WindturbineConditionDeLectureMediumProcedure;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jspecify.annotations.Nullable;

/**
 * Rendu de l'eolienne (code custom, 2026-12-08, demande de Frivolus). Remplace le WindturbineRenderer genere par
 * MCreator (enregistre en priorite LOWEST, donc APRES celui de MCreator : c'est le dernier enregistrement qui gagne).
 *
 * 1. Vitesse progressive : l'helice ne saute plus d'une animation a l'autre quand la meteo change. On garde un angle
 *    et une vitesse par eolienne ; la vitesse rejoint la cible en quelques secondes (constante de temps ~1,6 s).
 *    Cibles (degres/s) : temps calme 60, normal 180, pluie/orage avec ciel 360. Memes conditions que la production
 *    (procedures WindturbineConditionDeLecture*).
 * 2. Plus de disparition : le bloc ne fait qu'1 bloc mais le modele fait ~6 blocs de haut et ~6 de large ; Minecraft
 *    jugeait l'eolienne hors champ des que le pied sortait de l'ecran (en levant la tete pres d'elle). On declare une
 *    boite de rendu qui englobe tout le modele.
 *
 * Le modele (Modeleolienne) et la texture restent ceux de Paul. Voir vault : Energie / Modeles Blockbench.
 */
@EventBusSubscriber(Dist.CLIENT)
public class UraniumWindTurbineRenderer implements BlockEntityRenderer<WindturbineBlockEntity, UraniumWindTurbineRenderer.State> {
    private static final Identifier TEXTURE = Identifier.parse("radiocraft:textures/block/eolienne_allumee.png");
    private static final float SLOW = 60f, MEDIUM = 180f, FAST = 360f;
    private static final float SPIN_TAU = 1.6f;

    private static final class Spin {
        float angle, speed;
        double lastT = Double.NaN;
    }

    private static final Map<WindturbineBlockEntity, Spin> SPINS = new WeakHashMap<>();

    private final Modeleolienne model;
    private final float eliceBaseZ;

    public UraniumWindTurbineRenderer(BlockEntityRendererProvider.Context context) {
        this.model = new Modeleolienne(context.bakeLayer(Modeleolienne.LAYER_LOCATION));
        this.model.root().getAllParts().forEach(ModelPart::resetPose);
        this.eliceBaseZ = this.model.elice.zRot;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(RadiocraftModBlockEntities.WINDTURBINE.get(), UraniumWindTurbineRenderer::new);
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    private static float targetSpeed(Level level, BlockPos pos) {
        int x = pos.getX(), y = pos.getY(), z = pos.getZ();
        if (WindturbineConditionDeLectureFastProcedure.execute(level, x, y, z)) return FAST;
        if (WindturbineConditionDeLectureMediumProcedure.execute(level, x, y, z)) return MEDIUM;
        return SLOW;
    }

    @Override
    public void extractRenderState(WindturbineBlockEntity be, State state, float partialTicks, Vec3 cameraPosition,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderState.extractBase(be, state, breakProgress);
        state.blockState = be.getBlockState();
        Level level = be.getLevel();
        Spin spin = SPINS.computeIfAbsent(be, k -> new Spin());
        if (level != null) {
            double t = level.getGameTime() + partialTicks;
            float dt = Double.isNaN(spin.lastT) ? 0f : (float) Math.max(0.0, Math.min(0.25, (t - spin.lastT) / 20.0));
            spin.lastT = t;
            float target = targetSpeed(level, be.getBlockPos());
            float k = 1f - (float) Math.exp(-dt / SPIN_TAU);
            spin.speed += (target - spin.speed) * k;
            spin.angle = (spin.angle + spin.speed * dt) % 360f;
        }
        state.angleDeg = spin.angle;
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.scale(-1, -1, 1);
        poseStack.translate(-0.5, -0.5, 0.5);
        BlockState bs = state.blockState;
        Direction facing = bs != null && bs.hasProperty(WindturbineBlock.FACING) ? bs.getValue(WindturbineBlock.FACING) : Direction.NORTH;
        switch (facing) {
            case EAST -> poseStack.mulPose(Axis.YP.rotationDegrees(90));
            case WEST -> poseStack.mulPose(Axis.YP.rotationDegrees(-90));
            case SOUTH -> poseStack.mulPose(Axis.YP.rotationDegrees(180));
            default -> { }
        }
        poseStack.translate(0, -1, 0);
        model.root().getAllParts().forEach(ModelPart::resetPose);
        // Meme sens que l'animation Blockbench d'origine (rotation Z negative).
        model.elice.zRot = eliceBaseZ - (float) Math.toRadians(state.angleDeg);
        collector.submitModel(model, state.entityState, poseStack, RenderTypes.entityCutout(TEXTURE), state.lightCoords,
                OverlayTexture.NO_OVERLAY, 0, null);
        poseStack.popPose();
    }

    // Boite de rendu = tout le modele (~3 blocs autour de l'axe, ~7 de haut) : plus de disparition en levant la tete.
    @Override
    public AABB getRenderBoundingBox(WindturbineBlockEntity be) {
        BlockPos p = be.getBlockPos();
        return new AABB(p.getX() - 4, p.getY() - 1, p.getZ() - 4, p.getX() + 5, p.getY() + 8, p.getZ() + 5);
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    public static class State extends BlockEntityRenderState {
        final LivingEntityRenderState entityState = new LivingEntityRenderState();
        @Nullable BlockState blockState;
        float angleDeg;
    }
}
