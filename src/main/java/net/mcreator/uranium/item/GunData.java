package net.mcreator.uranium.item;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Fiche JSON d'une arme (data/uranium/guns/<arme>.json) ou d'un accessoire (data/uranium/attachments/<objet>.json). Code personnalise verrouille.
 * Lue une fois au demarrage, dans le jar du mod : le serveur et le client ont donc les memes valeurs, sans paquet. Schema : data/uranium/guns/_schema.md.
 * Fichier absent, illisible ou champ manquant : la valeur ecrite dans Gun, GunContent ou ci-dessous sert de repli.
 * Generation et controle : tools/atelier/guns_data.js.
 */
public final class GunData {
	private final JsonObject json;

	/** Multiplicateur a la tete ; part de la portee ou les degats baissent, et part qu'il en reste au bout ; blocs fragiles (vitre, feuilles) traverses. */
	public final double head, falloffStart, falloffMin;
	public final int penetration;
	/** Dispersion : ajout par tir, plafond, baisse par tick, ajout en marchant, facteur accroupi. */
	public final double bloom, bloomMax, bloomDecay, moveSpread, crouchSpread;
	/** Recul lateral et part du recul qui revient seule, en fraction du recul vertical. */
	public final double recoilSide, recoilBack;
	public final int aimTicks;
	/** Projectile physique : blocs par tick (0 = tir instantane) et chute par tick. */
	public final double speed, gravity;
	/** Rayon de l'explosion, pour les effets blast et fission. */
	public final double radius;
	/** Chaque coup irradie, sans module ; le projectile monte sur l'arme (roquette) disparait quand elle est vide. */
	public final boolean irradiate, hideEmpty;
	/** Le projectile suit ce que visait le tireur ; ses explosions mettent le feu plus longtemps. */
	public final boolean guided, burn;
	public final boolean sprintCancels, casingOnReload;
	public final double flash, smoke;
	/** Couleur de la traceuse, -1 = aucune ; une balle sur « tracerEvery » en laisse une. */
	public final int tracer, tracerEvery, flashColor;
	/** Objet dont les miettes figurent la douille, vide = aucune. */
	public final String casing;

	private GunData(JsonObject json) {
		this.json = json;
		head = num("damage", "head", 1);
		falloffStart = num("damage", "falloff_start", 1);
		falloffMin = num("damage", "falloff_min", 1);
		penetration = (int) num("damage", "penetration", 0);
		bloom = num("spread", "bloom", 0);
		bloomMax = num("spread", "bloom_max", 1);
		bloomDecay = num("spread", "bloom_decay", 0.1);
		moveSpread = num("spread", "move", 0);
		crouchSpread = num("spread", "crouch", 1);
		recoilSide = num("recoil", "horizontal", 0);
		recoilBack = num("recoil", "recovery", 0);
		aimTicks = Math.max(1, (int) num("aim", "ticks", 4));
		speed = num("projectile", "speed", 0);
		gravity = num("projectile", "gravity", 0);
		radius = num("projectile", "radius", 3.6);
		guided = flag("projectile", "guided", false);
		burn = flag(null, "burn", false);
		irradiate = flag(null, "irradiate", false);
		hideEmpty = flag("visual", "hide_empty", false);
		sprintCancels = flag("reload", "sprint_cancels", false);
		casingOnReload = flag("visual", "casing_on_reload", false);
		flash = num("visual", "flash", 0);
		smoke = num("visual", "smoke", 0);
		tracer = color("visual", "tracer", -1);
		tracerEvery = Math.max(1, (int) num("visual", "tracer_every", 1));
		flashColor = color("visual", "flash_color", 0xFFD28A);
		casing = text("visual", "casing", "");
	}

	/** folder : « guns » ou « attachments ». */
	static GunData read(String folder, String id) {
		try (InputStream in = GunData.class.getResourceAsStream("/data/uranium/" + folder + "/" + id + ".json")) {
			if (in != null)
				return new GunData(JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject());
			com.mojang.logging.LogUtils.getLogger().warn("Fiche d'arme absente : {}/{}", folder, id);
		} catch (Exception e) {
			com.mojang.logging.LogUtils.getLogger().error("Fiche d'arme illisible : {}/{}, valeurs par defaut", folder, id, e);
		}
		return new GunData(new JsonObject());
	}

	private JsonElement get(String group, String key) {
		JsonElement in = group == null ? json : json.get(group);
		return in instanceof JsonObject o ? o.get(key) : null;
	}

	public double num(String group, String key, double fallback) {
		JsonElement e = get(group, key);
		return e == null ? fallback : e.getAsDouble();
	}

	public boolean flag(String group, String key, boolean fallback) {
		JsonElement e = get(group, key);
		return e == null ? fallback : e.getAsBoolean();
	}

	public String text(String group, String key, String fallback) {
		JsonElement e = get(group, key);
		return e == null ? fallback : e.getAsString();
	}

	/** « #RRGGBB » ; texte vide : aucune couleur (-1). */
	public int color(String group, String key, int fallback) {
		String s = text(group, key, null);
		return s == null ? fallback : s.isEmpty() ? -1 : Integer.parseInt(s.substring(1), 16);
	}

	/** Liste de textes, ou null si le champ est absent. */
	Set<String> list(String key) {
		if (!json.has(key))
			return null;
		Set<String> set = new HashSet<>();
		json.getAsJsonArray(key).forEach(e -> set.add(e.getAsString()));
		return set;
	}
}
