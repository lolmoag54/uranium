package net.mcreator.uranium.client;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

/**
 * Maillages des armes (gun_meshes) et des vehicules (vehicle_meshes), ecrits par tools/atelier/facettes.js. Code personnalise verrouille.
 * Fichier .mesh : gzip de « nombre d'objets, puis nom, nombre de faces, 4 x (x y z u v), normale ». Nombre d'objets negatif : chaque sommet a en plus son ombre (0 a 255). En memoire : 8 nombres par sommet, x y z u v nx ny nz ;
 * l'ombre est rangee avec nx, qui ne sort jamais de -1..1 : nx + 4 x (255 - ombre).
 */
public final class MeshFile {
	/** Taille de l'image des matieres, en pixels (facettes.js : 8 x 10 cases de 128). */
	private static final float WIDTH = 1024, HEIGHT = 1280;

	public static Map<String, float[]> read(String path) {
		Map<String, float[]> meshes = new HashMap<>();
		try (DataInputStream in = new DataInputStream(new BufferedInputStream(new GZIPInputStream(Minecraft.getInstance().getResourceManager().open(Identifier.fromNamespaceAndPath("uranium", path + ".mesh")))))) {
			int count = in.readInt();
			boolean dark = count < 0;
			for (int n = Math.abs(count); n > 0; n--) {
				String name = in.readUTF();
				float[] v = new float[in.readInt() * 32];
				for (int i = 0; i < v.length; i += 32) {
					for (int k = 0; k < 4; k++) {
						int o = i + k * 8;
						for (int a = 0; a < 3; a++)
							v[o + a] = in.readShort() / 2048f;
						v[o + 3] = in.readUnsignedShort() / 32f / WIDTH;
						v[o + 4] = in.readUnsignedShort() / 32f / HEIGHT;
						if (dark)
							v[o + 5] = 4 * (255 - in.readUnsignedByte());
					}
					for (int a = 0; a < 3; a++) {
						float c = in.readByte() / 127f;
						for (int k = 0; k < 4; k++)
							v[i + k * 8 + 5 + a] += c;
					}
				}
				meshes.put(name, v);
			}
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		return meshes;
	}

	/** Dessine un objet dans la pose courante ; rien s'il est absent. */
	public static void draw(float[] v, RenderType type, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, int color) {
		draw(v, 1, type, poseStack, collector, light, overlay, color);
	}

	/** share : part des faces a dessiner, de 0 a 1. Les vehicules rangent leurs grosses pieces d'abord : de loin, le debut suffit. */
	public static void draw(float[] v, float share, RenderType type, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, int color) {
		if (v == null)
			return;
		int end = (int) Math.ceil(v.length / 32 * share) * 32;
		if (end > 0)
			collector.submitCustomGeometry(poseStack, type, (pose, buffer) -> {
				for (int i = 0; i < end; i += 8) {
					int shade = Math.round(v[i + 5] / 4);
					buffer.addVertex(pose, v[i], v[i + 1], v[i + 2]).setColor(shade == 0 ? color : darker(color, 255 - shade)).setUv(v[i + 3], v[i + 4]).setOverlay(overlay).setLight(light).setNormal(pose, v[i + 5] - 4 * shade, v[i + 6], v[i + 7]);
				}
			});
	}

	/** Le meme objet a plusieurs places « x y z angle » (bascule autour de x), de from a to (exclu) : les balles d'un chargeur. */
	public static void copies(float[] v, float[][] at, int from, int to, RenderType type, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, int color) {
		if (v == null || to <= from)
			return;
		collector.submitCustomGeometry(poseStack, type, (pose, buffer) -> {
			for (int n = from; n < to; n++) {
				float[] p = at[n];
				float c = (float) Math.cos(p[3]), s = (float) Math.sin(p[3]);
				for (int i = 0; i < v.length; i += 8) {
					int shade = Math.round(v[i + 5] / 4);
					buffer.addVertex(pose, p[0] + v[i], p[1] + v[i + 1] * c - v[i + 2] * s, p[2] + v[i + 1] * s + v[i + 2] * c).setColor(shade == 0 ? color : darker(color, 255 - shade)).setUv(v[i + 3], v[i + 4]).setOverlay(overlay).setLight(light).setNormal(pose, v[i + 5] - 4 * shade, v[i + 6] * c - v[i + 7] * s, v[i + 6] * s + v[i + 7] * c);
				}
			}
		});
	}

	private static int darker(int color, int k) {
		return color & 0xFF000000 | (color >> 16 & 255) * k / 255 << 16 | (color >> 8 & 255) * k / 255 << 8 | (color & 255) * k / 255;
	}

	private MeshFile() {
	}
}
