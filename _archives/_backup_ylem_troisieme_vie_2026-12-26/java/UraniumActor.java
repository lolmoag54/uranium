package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentAssetManager;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Le joueur dans les films d'Uriel (2026-12-23) : corps articule (coudes, genoux, taille) avec sa vraie peau, son armure et son arme.
 * Le jeu d'acteur (marche, bras devant les yeux, recul, etranglement...) est dans assets/uranium/rig/joueur.rig, un mouvement par film.
 * Pendant un film, le dessin normal du joueur est remplace par celui-ci (voir UraniumCinema.Client.onLiving).
 */
final class UraniumActor {
    static final float SCALE = 0.9375f / 16;
    static EquipmentAssetManager equipment;
    private static UraniumRig rig;
    static UraniumRig rig() { if (rig == null) rig = UraniumRig.load("/assets/uranium/rig/joueur.rig"); return rig; }

    /** Quads deformables : positions (px), texture, deux os et un poids par sommet. */
    record Skin(float[] p, float[] uv, int[] b0, int[] b1, float[] w, int n) {}

    private static final class Builder {
        final List<float[]> v = new ArrayList<>();

        /** Boite a pli : u, v = coin de la piece dans la peau, b0 os du haut, b1 os du bas, yj hauteur du pli, r rayon du pli. */
        void box(double x0, double x1, double y0, double y1, double z0, double z1, double u, double vv, String b0, String b1, double yj, double r, double inf, double tw, double th, boolean mir) {
            double w = x1 - x0, h = y1 - y0, d = z1 - z0, X0 = x0 - inf, X1 = x1 + inf, Y0 = y0 - inf, Y1 = y1 + inf, Z0 = z0 - inf, Z1 = z1 + inf;
            double[] H = b1 == null ? new double[]{Y1, Y0} : new double[]{Y1, yj + r, yj + r / 2, yj, yj - r / 2, yj - r, Y0};
            double[][] F = {{X0, Z1, X1, Z1, u + d, u + d + w}, {X1, Z1, X1, Z0, u + d + w, u + 2 * d + w}, {X1, Z0, X0, Z0, u + 2 * d + w, u + 2 * d + 2 * w}, {X0, Z0, X0, Z1, u, u + d}};
            if (mir) F = new double[][]{{X0, Z1, X1, Z1, u + d + w, u + d}, {X1, Z1, X1, Z0, u + d, u}, {X1, Z0, X0, Z0, u + 2 * d + 2 * w, u + 2 * d + w}, {X0, Z0, X0, Z1, u + 2 * d + w, u + d + w}};
            int a = rig().bone(b0), b = b1 == null ? a : rig().bone(b1);
            for (double[] f : F) for (int i = 0; i + 1 < H.length; i++) {
                double ta = vv + d + (Y1 - H[i]) / (Y1 - Y0) * h, tb = vv + d + (Y1 - H[i + 1]) / (Y1 - Y0) * h;
                v(f[0], H[i], f[1], f[4] / tw, ta / th, a, b, b1, yj, r);
                v(f[2], H[i], f[3], f[5] / tw, ta / th, a, b, b1, yj, r);
                v(f[2], H[i + 1], f[3], f[5] / tw, tb / th, a, b, b1, yj, r);
                v(f[0], H[i + 1], f[1], f[4] / tw, tb / th, a, b, b1, yj, r);
            }
            double ul = mir ? u + d + w : u + d, ur = mir ? u + d : u + d + w;
            double[][] T = {{X0, Y1, Z0, ul, vv}, {X1, Y1, Z0, ur, vv}, {X1, Y1, Z1, ur, vv + d}, {X0, Y1, Z1, ul, vv + d}, {X0, Y0, Z1, ul + w, vv}, {X1, Y0, Z1, ur + w, vv}, {X1, Y0, Z0, ur + w, vv + d}, {X0, Y0, Z0, ul + w, vv + d}};
            for (double[] t : T) v(t[0], t[1], t[2], t[3] / tw, t[4] / th, a, b, b1, yj, r);
        }

        void v(double x, double y, double z, double u, double t, int a, int b, String b1, double yj, double r) {
            double k = b1 == null ? 0 : Mth.clamp((yj + r - y) / (2 * r), 0, 1);
            v.add(new float[]{(float) x, (float) y, (float) z, (float) u, (float) t, a, b, (float) (1 - k * k * (3 - 2 * k))});
        }

        Skin build() {
            int n = v.size();
            float[] p = new float[n * 3], uv = new float[n * 2], w = new float[n];
            int[] b0 = new int[n], b1 = new int[n];
            for (int i = 0; i < n; i++) { float[] q = v.get(i); System.arraycopy(q, 0, p, i * 3, 3); uv[i * 2] = q[3]; uv[i * 2 + 1] = q[4]; b0[i] = (int) q[5] * 12; b1[i] = (int) q[6] * 12; w[i] = q[7]; }
            return new Skin(p, uv, b0, b1, w, n);
        }
    }

    private static final Map<String, Skin> SKINS = new HashMap<>();

    static Skin body(boolean slim) {
        return SKINS.computeIfAbsent("corps" + slim, k -> {
            Builder b = new Builder();
            int a = slim ? 3 : 4;
            for (int o = 0; o < 2; o++) {
                double i = o * 0.26;
                b.box(-4, 4, 24, 32, -4, 4, o * 32, 0, "tete", null, 0, 1, o * 0.5, 64, 64, false);
                b.box(-4, 4, 12, 24, -2, 2, 16, 16 + o * 16, "buste", "bassin", 14, 2, i, 64, 64, false);
                b.box(4, 4 + a, 12, 24, -2, 2, 32 + o * 16, 48, "brasL", "avbL", 17.5, 1.8, i, 64, 64, false);
                b.box(-4 - a, -4, 12, 24, -2, 2, 40, 16 + o * 16, "brasR", "avbR", 17.5, 1.8, i, 64, 64, false);
                b.box(-0.1, 3.9, 0, 12, -2, 2, 16 - o * 16, 48, "cuiL", "tibL", 6, 1.8, i, 64, 64, false);
                b.box(-3.9, 0.1, 0, 12, -2, 2, 0, 16 + o * 16, "cuiR", "tibR", 6, 1.8, i, 64, 64, false);
            }
            return b.build();
        });
    }

    /** Piece d'armure : memes boites que le jeu, gonflees de 1 (0,5 pour les jambieres). */
    static Skin armor(EquipmentSlot s) {
        return SKINS.computeIfAbsent(s.getName(), k -> {
            Builder b = new Builder();
            double i = s == EquipmentSlot.LEGS ? 0.5 : 1;
            if (s == EquipmentSlot.HEAD) { b.box(-4, 4, 24, 32, -4, 4, 0, 0, "tete", null, 0, 1, 1, 64, 32, false); b.box(-4, 4, 24, 32, -4, 4, 32, 0, "tete", null, 0, 1, 1.5, 64, 32, false); }
            if (s == EquipmentSlot.CHEST || s == EquipmentSlot.LEGS) b.box(-4, 4, 12, 24, -2, 2, 16, 16, "buste", "bassin", 14, 2, i, 64, 32, false);
            if (s == EquipmentSlot.CHEST) { b.box(-8, -4, 12, 24, -2, 2, 40, 16, "brasR", "avbR", 17.5, 1.8, i, 64, 32, false); b.box(4, 8, 12, 24, -2, 2, 40, 16, "brasL", "avbL", 17.5, 1.8, i, 64, 32, true); }
            if (s == EquipmentSlot.LEGS || s == EquipmentSlot.FEET) { b.box(-3.9, 0.1, 0, 12, -2, 2, 0, 16, "cuiR", "tibR", 6, 1.8, i, 64, 32, false); b.box(-0.1, 3.9, 0, 12, -2, 2, 0, 16, "cuiL", "tibL", 6, 1.8, i, 64, 32, true); }
            return b.build();
        });
    }

    static UraniumRig.Pose pose(String clip, double t) {
        UraniumRig r = rig();
        UraniumRig.Pose o = r.pose();
        UraniumRig.Clip c = r.clips.get(clip);
        if (c == null) c = r.clips.get("intro");
        r.sample(c, t, o);
        r.fk(o);
        return o;
    }

    /** Milieu des deux mains, dans le monde (la lumiere que l'ange lui remet s'y pose). */
    static Vec3 hands(String clip, double t, Vec3 at, float yaw) {
        UraniumRig r = rig();
        UraniumRig.Pose o = pose(clip, t);
        Vec3 m = UraniumRig.point(r, o, r.bone("mainL"), 0, 0, 0).lerp(UraniumRig.point(r, o, r.bone("mainR"), 0, 0, 0), 0.5).scale(0.9375);
        return UraniumRig.world(m, at, yaw);
    }

    /** Dessine un joueur : at = pieds dans le monde, tint = lumiere du film, armed = son arme est en main. */
    static void draw(SubmitCustomGeometryEvent e, Vec3 cam, AbstractClientPlayer pl, String clip, double t, Vec3 at, float yaw, int tint, boolean armed) {
        UraniumRig.Pose o = pose(clip, t);
        var c = e.getSubmitNodeCollector();
        PoseStack ps = e.getPoseStack();
        var skin = pl.getSkin();
        double a = Math.toRadians(yaw);
        float cy = (float) Math.cos(a), sy = (float) Math.sin(a), ox = (float) (at.x - cam.x), oy = (float) (at.y - cam.y), oz = (float) (at.z - cam.z);
        layer(c, ps, RenderTypes.entityTranslucent(skin.body().texturePath()), body(skin.model() == PlayerModelType.SLIM), o.m, cy, sy, ox, oy, oz, tint);
        for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.CHEST, EquipmentSlot.HEAD}) {
            ItemStack st = pl.getItemBySlot(s);
            var q = st.get(DataComponents.EQUIPPABLE);
            if (q == null || q.slot() != s || q.assetId().isEmpty() || equipment == null) continue;
            var type = s == EquipmentSlot.LEGS ? EquipmentClientInfo.LayerType.HUMANOID_LEGGINGS : EquipmentClientInfo.LayerType.HUMANOID;
            for (EquipmentClientInfo.Layer l : equipment.get(q.assetId().get()).getLayers(type)) {
                Identifier id = l.getTextureLocation(type);
                if (!EXISTS.computeIfAbsent(id, k -> Minecraft.getInstance().getResourceManager().getResource(k).isPresent())) continue;
                int col = tint;
                if (l.dyeable().isPresent()) {
                    var dye = st.get(DataComponents.DYED_COLOR);
                    int rgb = dye != null ? dye.rgb() : l.dyeable().get().colorWhenUndyed().orElse(0);
                    if (rgb == 0) continue;
                    col = 0xFF000000 | (tint >> 16 & 255) * (rgb >> 16 & 255) / 255 << 16 | (tint >> 8 & 255) * (rgb >> 8 & 255) / 255 << 8 | (tint & 255) * (rgb & 255) / 255;
                }
                layer(c, ps, RenderTypes.armorCutoutNoCull(id), armor(s), o.m, cy, sy, ox, oy, oz, col);
            }
        }
        if (!armed) return;
        for (boolean left : new boolean[]{false, true}) {
            ItemStack st = left ? pl.getOffhandItem() : pl.getMainHandItem();
            if (st.isEmpty()) continue;
            ItemStackRenderState r = new ItemStackRenderState();
            Minecraft.getInstance().getItemModelResolver().updateForLiving(r, st, left ? ItemDisplayContext.THIRD_PERSON_LEFT_HAND : ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, pl);
            if (r.isEmpty()) continue;
            int b = rig().bone(left ? "avbL" : "avbR") * 12;
            float[] m = o.m;
            ps.pushPose();
            ps.translate(ox, oy, oz);
            ps.mulPose(Axis.YP.rotationDegrees(-yaw));
            ps.scale(0.9375f, 0.9375f, 0.9375f);
            ps.translate(m[b + 3] / 16, m[b + 7] / 16, m[b + 11] / 16);
            ps.mulPose(new org.joml.Matrix3f(m[b], m[b + 4], m[b + 8], m[b + 1], m[b + 5], m[b + 9], m[b + 2], m[b + 6], m[b + 10]).getNormalizedRotation(new org.joml.Quaternionf()));
            ps.translate((left ? 5 : -5) / 16f, 22 / 16f, 0); // epaule du modele du jeu, puis exactement ses transformations
            ps.mulPose(Axis.XP.rotationDegrees(180));
            ps.mulPose(Axis.XP.rotationDegrees(-90));
            ps.mulPose(Axis.YP.rotationDegrees(180));
            ps.translate((left ? -1 : 1) / 16f, 0.125f, -0.625f);
            r.submit(ps, c, 0xF000F0, OverlayTexture.NO_OVERLAY, 0);
            ps.popPose();
        }
    }
    private static final Map<Identifier, Boolean> EXISTS = new HashMap<>();

    private static void layer(net.minecraft.client.renderer.SubmitNodeCollector c, PoseStack ps, RenderType type, Skin s, float[] M, float cy, float sy, float ox, float oy, float oz, int col) {
        float[] q = new float[s.n * 3];
        for (int i = 0; i < s.n; i++) {
            float x = s.p[i * 3], y = s.p[i * 3 + 1], z = s.p[i * 3 + 2], w = s.w[i];
            int k = s.b0[i], j = s.b1[i];
            float X = M[k] * x + M[k + 1] * y + M[k + 2] * z + M[k + 3], Y = M[k + 4] * x + M[k + 5] * y + M[k + 6] * z + M[k + 7], Z = M[k + 8] * x + M[k + 9] * y + M[k + 10] * z + M[k + 11];
            if (w < 0.999f) {
                X = X * w + (M[j] * x + M[j + 1] * y + M[j + 2] * z + M[j + 3]) * (1 - w);
                Y = Y * w + (M[j + 4] * x + M[j + 5] * y + M[j + 6] * z + M[j + 7]) * (1 - w);
                Z = Z * w + (M[j + 8] * x + M[j + 9] * y + M[j + 10] * z + M[j + 11]) * (1 - w);
            }
            q[i * 3] = ox + (X * cy - Z * sy) * SCALE;
            q[i * 3 + 1] = oy + Y * SCALE;
            q[i * 3 + 2] = oz + (X * sy + Z * cy) * SCALE;
        }
        c.submitCustomGeometry(ps, type, (pose, vc) -> {
            for (int i = 0; i < s.n; i += 4) {
                int a = i * 3;
                float ux = q[a + 6] - q[a], uy = q[a + 7] - q[a + 1], uz = q[a + 8] - q[a + 2], vx = q[a + 9] - q[a + 3], vy = q[a + 10] - q[a + 4], vz = q[a + 11] - q[a + 5];
                float nx = uz * vy - uy * vz, ny = ux * vz - uz * vx, nz = uy * vx - ux * vy, l = (float) (1 / Math.sqrt(nx * nx + ny * ny + nz * nz + 1e-12f));
                for (int v = i; v < i + 4; v++) vc.addVertex(pose, q[v * 3], q[v * 3 + 1], q[v * 3 + 2]).setColor(col).setUv(s.uv[v * 2], s.uv[v * 2 + 1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(pose, nx * l, ny * l, nz * l);
            }
        });
    }
}
