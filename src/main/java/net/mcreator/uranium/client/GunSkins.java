package net.mcreator.uranium.client;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import com.mojang.blaze3d.platform.NativeImage;

import net.mcreator.uranium.UraniumMod;
import net.mcreator.uranium.item.GunContent.Skin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/**
 * Peintures d'armes : la texture d'origine est repeinte en memoire au premier affichage, donc chaque peinture va sur chaque arme sans fichier de plus.
 * Le relief (clair/sombre) est garde, les parties lumineuses et colorees aussi. tools/atelier/guns.js applique la meme formule aux icones.
 */
public final class GunSkins {
	private static final Map<String, Identifier> DONE = new HashMap<>();

	private GunSkins() {
	}

	/** Apres un rechargement des ressources, les textures sont recalculees. */
	public static void clear() {
		DONE.clear();
	}

	public static Identifier texture(String name, Skin skin) {
		Identifier plain = Identifier.fromNamespaceAndPath("uranium", "textures/entities/" + name + ".png");
		return skin == null ? plain : DONE.computeIfAbsent(name + "/" + skin.id, k -> make(plain, name, skin));
	}

	private static Identifier make(Identifier plain, String name, Skin skin) {
		try (InputStream in = Minecraft.getInstance().getResourceManager().open(plain)) {
			NativeImage image = NativeImage.read(in);
			int w = image.getWidth(), h = image.getHeight();
			for (int y = 0; y < h; y++)
				for (int x = 0; x < w; x++)
					image.setPixel(x, y, paint(image.getPixel(x, y), x * 1024 / w, y * 1024 / h, skin));
			Identifier id = Identifier.fromNamespaceAndPath("uranium", "gun_skins/" + name + "_" + skin.id);
			Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(() -> "gun skin " + id, image));
			return id;
		} catch (IOException e) {
			UraniumMod.LOGGER.warn("Weapon skin {} could not be applied to {}", skin.id, name, e);
			return plain;
		}
	}

	/** argb : pixel d'origine ; x, y : position ramenee a une texture de 1024. */
	static int paint(int argb, int x, int y, Skin skin) {
		int r = argb >> 16 & 255, g = argb >> 8 & 255, b = argb & 255, max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
		if (argb >>> 24 == 0 || max > 150 && max - min > 0.55 * max)
			return argb;
		double k = Math.min(1.35, (0.3 * r + 0.59 * g + 0.11 * b) / 255 * 1.9 + 0.2);
		int c = skin.base;
		double shade = 1;
		if (skin == Skin.HAZARD) {
			c = (x + y) % 96 < 48 ? skin.base : skin.accent;
		} else {
			double[] cell = cells(x / 38.0, y / 38.0);
			switch (skin) {
				case TRINITITE -> {
					c = cell[0] < 0.07 ? skin.accent : skin.base;
					shade = cell[0] < 0.07 ? 1 : 0.6 + 0.9 * cell[1];
				}
				case CORIUM -> c = cell[0] < 0.1 ? skin.accent : skin.base;
				default -> c = cell[1] > 0.62 && cell[0] > 0.28 ? skin.accent : skin.base;
			}
			if (cell[0] < 0.1 && skin == Skin.CORIUM)
				k = 1;
		}
		k *= shade;
		return argb & 0xFF000000 | clamp((c >> 16 & 255) * k) << 16 | clamp((c >> 8 & 255) * k) << 8 | clamp((c & 255) * k);
	}

	private static int clamp(double v) {
		return (int) Math.max(0, Math.min(255, v));
	}

	/** Cellules irregulieres : distance au bord le plus proche, numero de la cellule (0 a 1). */
	private static double[] cells(double x, double y) {
		double a = 9, b = 9, id = 0;
		int i = (int) Math.floor(x), j = (int) Math.floor(y);
		for (int u = -1; u < 2; u++)
			for (int v = -1; v < 2; v++) {
				double d = Math.hypot(i + u + hash(i + u, j + v, 40) - x, j + v + hash(i + u, j + v, 45) - y);
				if (d < a) {
					b = a;
					a = d;
					id = hash(i + u, j + v, 49);
				} else if (d < b)
					b = d;
			}
		return new double[] {b - a, id};
	}

	private static double hash(int x, int y, int s) {
		int n = x * 374761393 ^ y * 668265263 ^ s * 1274126177;
		n = (n ^ n >>> 13) * 1103515245;
		return ((n ^ n >>> 16) & 0xFFFFFFFFL) / 4294967296.0;
	}
}
