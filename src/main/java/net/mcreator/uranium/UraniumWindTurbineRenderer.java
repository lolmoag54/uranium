package net.mcreator.uranium;

import java.util.Map;
import java.util.WeakHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.mcreator.uranium.UraniumStructures.Client.Mesh;
import net.mcreator.uranium.init.UraniumModBlockEntities;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import org.jspecify.annotations.Nullable;

/**
 * Dessin de l'eolienne a assembler et du panneau solaire (refaits le 2026-12-29, demande de Frivolus). Code personnalise verrouille.
 *
 *  - Socle (windturbine) et tete (wind_rotor) : modele « wind_turbine » de tools/atelier/structures.js. Les pales accelerent et ralentissent doucement ;
 *    leur vitesse suit le vent a la tete (UraniumWind.gust), et elles s'arretent si la tour n'est pas complete.
 *  - Panneau solaire : modele « solar_panel ». Le pied suit l'orientation du bloc, le panneau suit le soleil d'est en ouest, et se couche la nuit.
 *
 * Enregistre en priorite LOWEST, donc apres le rendu genere par MCreator pour l'eolienne : le dernier gagne. Les boites de rendu englobent les pales.
 */
@EventBusSubscriber(modid = "uranium", value = Dist.CLIENT)
public final class UraniumWindTurbineRenderer implements BlockEntityRenderer<BlockEntity, UraniumWindTurbineRenderer.State> {
    static final class State extends BlockEntityRenderState { String id = ""; int turn, light; float angle; }

    /** angle, vitesse (degres par tick), dernier instant, prochaine lecture du vent, vitesse voulue. */
    private static final Map<BlockEntity, double[]> SPIN = new WeakHashMap<>();
    /** Bascule la plus forte du panneau : au-dela, il toucherait son pied. */
    private static final float TILT = 45;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void register(EntityRenderersEvent.RegisterRenderers e) {
        e.registerBlockEntityRenderer(UraniumModBlockEntities.WINDTURBINE.get(), c -> cast(new UraniumWindTurbineRenderer()));
        e.registerBlockEntityRenderer(UraniumModBlockEntities.SOLARPANEL.get(), c -> cast(new UraniumWindTurbineRenderer()));
        e.registerBlockEntityRenderer(UraniumWind.TYPE, c -> cast(new UraniumWindTurbineRenderer()));
    }
    @SuppressWarnings("unchecked")
    private static <T extends BlockEntity> BlockEntityRenderer<T, State> cast(UraniumWindTurbineRenderer r) { return (BlockEntityRenderer<T, State>) (BlockEntityRenderer<?, ?>) r; }

    @Override public State createRenderState() { return new State(); }

    @Override
    public void extractRenderState(BlockEntity be, State s, float part, Vec3 cam, ModelFeatureRenderer.@Nullable CrumblingOverlay crack) {
        BlockEntityRenderState.extractBase(be, s, crack);
        Level l = be.getLevel();
        s.id = UraniumReactor.path(be.getBlockState());
        if (l == null) { s.id = ""; return; }
        BlockPos p = be.getBlockPos();
        s.turn = UraniumStructures.turn(UraniumReactor.facing(be.getBlockState()));
        s.light = LevelRenderer.getLightCoords(l, s.id.equals(UraniumWind.ROTOR) ? p.above() : p);
        if (s.id.equals(UraniumWind.BASE)) return;
        double t = l.getGameTime() % 720000 + part;
        double[] q = SPIN.computeIfAbsent(be, k -> new double[]{s.id.equals(UraniumWind.ROTOR) ? Math.floorMod(p.hashCode(), 120) : 0, 0, t, 0, 0});
        double dt = Mth.clamp(t - q[2], 0, 10);
        q[2] = t;
        if (s.id.equals(UraniumWind.ROTOR)) {
            if (t >= q[3] || t < q[3] - 40) {
                q[3] = t + 20;
                BlockPos b = UraniumWind.base(l, p);
                q[4] = b != null && UraniumWind.tower(l, b).runs() ? 1.2 + 0.36 * UraniumWind.gust(l, p) : 0;
            }
            q[1] += (q[4] - q[1]) * (1 - Math.exp(-dt / 32));
            q[0] = (q[0] + q[1] * dt) % 360;
        } else {
            float sun = Mth.wrapDegrees(l.environmentAttributes().getValue(EnvironmentAttributes.SUN_ANGLE, p));
            double want = Math.abs(sun) > 95 ? 0 : Mth.clamp(sun, -TILT, TILT);
            q[0] = q[1] == 0 ? want : q[0] + (want - q[0]) * (1 - Math.exp(-dt / 40)); // q[1] : premier passage
            q[1] = 1;
        }
        s.angle = (float) q[0];
    }

    @Override
    public void submit(State s, PoseStack ps, SubmitNodeCollector out, @Nullable CameraRenderState cam) {
        if (s.id.isEmpty()) return;
        ps.pushPose();
        ps.translate(0.5, 0.5, 0.5);
        switch (s.id) {
            case UraniumWind.BASE -> { ps.mulPose(Axis.YP.rotationDegrees(-90 * s.turn)); draw(ps, out, "wind_turbine", "base", s.light); }
            case UraniumWind.ROTOR -> {
                ps.mulPose(Axis.YP.rotationDegrees(-90 * s.turn));
                ps.translate(0, 11 / 16.0, 0); // le bas du cou touche le mat
                draw(ps, out, "wind_turbine", "nacelle", s.light);
                ps.mulPose(Axis.ZP.rotationDegrees(-s.angle));
                draw(ps, out, "wind_turbine", "blades", s.light);
            }
            default -> {
                ps.pushPose();
                ps.mulPose(Axis.YP.rotationDegrees(-90 * s.turn));
                draw(ps, out, "solar_panel", "", s.light);
                ps.popPose();
                ps.translate(0, 5.6 / 16, 0);
                ps.mulPose(Axis.ZP.rotationDegrees(s.angle)); // a midi : a plat ; le matin vers l'est, le soir vers l'ouest
                draw(ps, out, "solar_panel", "panel", s.light);
            }
        }
        ps.popPose();
    }

    /** Pour les guides (UraniumPonderPip) : ps au coin du bloc ; faux si ce bloc n'est pas dessine ici. */
    static boolean preview(String id, PoseStack ps, SubmitNodeCollector out) {
        if (!id.equals(UraniumWind.BASE) && !id.equals(UraniumWind.ROTOR) && !id.equals("solarpanel")) return false;
        State s = new State();
        s.id = id;
        s.light = 0xF000F0;
        double t = System.nanoTime() / 5e7 % 72000;
        s.angle = id.equals("solarpanel") ? 28 * Mth.sin((float) t * 0.03f) : (float) (t * 5 % 360);
        new UraniumWindTurbineRenderer().submit(s, ps, out, null);
        return true;
    }

    /** part vide : la case du milieu du modele. */
    private static void draw(PoseStack ps, SubmitNodeCollector out, String model, String part, int light) {
        Mesh m = UraniumStructures.Client.mesh(model);
        int[] a = part.isEmpty() ? m.cells().get(new UraniumStructures.Cell(0, 0, 0)) : m.parts().get(part);
        if (a != null) out.submitCustomGeometry(ps, RenderTypes.entityCutout(UraniumStructures.Client.Draw.TEX), (p, v) -> UraniumStructures.Client.Draw.emit(p, v, a, m.size(), m.high(), 0, 0, 0, -1, light, false));
    }

    @Override
    public AABB getRenderBoundingBox(BlockEntity be) {
        AABB b = new AABB(be.getBlockPos());
        return UraniumReactor.path(be.getBlockState()).equals(UraniumWind.ROTOR) ? b.inflate(6) : b.inflate(0.3);
    }
    @Override public boolean shouldRenderOffScreen() { return true; } // sinon, un panneau charge avec sa zone restait parfois invisible jusqu'au prochain changement
    @Override public int getViewDistance() { return 160; }
}
