package net.mcreator.uranium.client;

import net.mcreator.uranium.item.Glock17Item;
import net.mcreator.uranium.item.Glock17Item.Mode;
import net.mcreator.uranium.item.Gun;
import net.mcreator.uranium.item.GunContent;
import net.mcreator.uranium.item.GunContent.Round;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * Affichage des armes a feu : silhouette, balles, mode de tir, chaleur (en bas a droite) ; reticule qui s'ouvre avec la dispersion, marqueur de touche, elimination et avancement du rechargement (au centre).
 * Code personnalise verrouille. Appele par Glock17Client. Silhouettes : planche textures/gui/guns.png (ordre de Gun), faite par tools/atelier/armes_hud.js.
 */
public final class GunHud {
	private static final int WHITE = 0xFFF2F4F6, SOFT = 0xFFA9B0B8, DIM = 0x66FFFFFF, SHADE = 0x70000000, LOW = 0xFFFFB347, OUT = 0xFFFF5548, GOLD = 0xFFFFD23F;
	/** Taille des silhouettes. */
	private static final int SW = 128, SH = 44;
	private static long hitAt, killAt, countAt;
	private static boolean hitHead;
	private static int kills;
	private static float open, lastHeat;
	private static long frameAt, modeAt;
	private static Mode lastMode;
	private static Gun lastGun;

	private GunHud() {
	}

	/** Le serveur confirme une touche. */
	public static void mark(Glock17Item.Mark m) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null)
			return;
		long now = System.nanoTime();
		hitAt = now;
		hitHead = m.head();
		if (m.kill()) {
			killAt = now;
			kills = now - countAt < 6_000_000_000L ? kills + 1 : 1;
			countAt = now;
		}
		mc.player.playSound(GunContent.EMPTY, m.kill() ? 0.55f : 0.28f, m.kill() ? 0.7f : m.head() ? 2 : 1.75f);
	}

	private static float since(long at, float seconds) {
		return Mth.clamp((System.nanoTime() - at) / 1e9f / seconds, 0, 1);
	}

	private static int fade(int color, float a) {
		return (int) ((color >>> 24) * Mth.clamp(a, 0, 1)) << 24 | color & 0xFFFFFF;
	}

	private static void big(GuiGraphicsExtractor g, Font font, String text, float x, float y, float scale, int color) {
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(scale, scale);
		g.text(font, text, 0, 0, color, true);
		g.pose().popMatrix();
	}

	// ---------------------------------------------------------------- en bas a droite
	public static void panel(GuiGraphicsExtractor g, LocalPlayer player, ItemStack stack) {
		Minecraft mc = Minecraft.getInstance();
		Font font = mc.font;
		Gun gun = Gun.of(stack);
		int right = g.guiWidth() - 8, base = g.guiHeight() - 8, ammo = Glock17Item.ammo(stack), room = Glock17Item.capacity(stack);
		boolean narrow = g.guiWidth() / 2 - 100 < 132; // grande echelle d'interface : au-dessus de la barre d'objets
		if (narrow)
			base -= 40;
		boolean out = ammo == 0, low = ammo <= Math.max(1, room / 4), hot = Glock17Item.overheated(stack, player.level());
		String now = String.format(java.util.Locale.ROOT, room >= 100 ? "%03d" : "%02d", ammo), rest = player.hasInfiniteMaterials() ? "∞" : "" + Math.min(9999, Glock17Item.reserve(player, stack));
		int color = out ? OUT : low ? LOW : WHITE;
		float blink = out ? 0.6f + 0.4f * Mth.sin(System.nanoTime() / 1e9f * 9) : 1;

		// balles : le chargeur en grand, la reserve en petit
		int restW = Math.max(18, font.width(rest)), nowW = Math.round(font.width(now) * 2f), x = right - restW - 5 - nowW;
		g.fillGradient(x - 24, base - 25, right + 8, base + 3, 0x00000000, SHADE);
		big(g, font, now, x, base - 17, 2, fade(color, blink));
		g.fill(right - restW - 2, base - 16, right - restW - 1, base - 1, DIM);
		g.text(font, rest, right - font.width(rest), base - 9, SOFT, true);
		mode(g, right - 8, base - 17, Glock17Item.mode(stack));

		// jauge du chargeur : un trait par balle quand il y en a peu
		int w = right - x, y = base + 1;
		if (room <= 40 && w >= room * 2) {
			float cell = (float) w / room;
			for (int i = 0; i < room; i++)
				g.fill(x + Math.round(i * cell), y, x + Math.max(Math.round(i * cell) + 1, Math.round((i + 1) * cell) - 1), y + 2, i < ammo ? color : 0x50FFFFFF);
		} else {
			g.fill(x, y, right, y + 2, 0x50FFFFFF);
			g.fill(x, y, x + Math.round((float) w * Math.min(ammo, room) / room), y + 2, color);
		}

		// silhouette, nom et munition speciale
		Identifier shape = Identifier.fromNamespaceAndPath("uranium", "textures/gui/guns.png");
		int at = gun.ordinal(), col = at % 8, row = at / 8, rows = (Gun.values().length + 7) / 8;
		int sw = 96, sh = sw * SH / SW, sy = base - 28 - sh;
		g.blit(RenderPipelines.GUI_TEXTURED, shape, right - sw + 1, sy + 1, col * sw, row * sh, sw, sh, 8 * sw, rows * sh, 0x90000000);
		g.blit(RenderPipelines.GUI_TEXTURED, shape, right - sw, sy, col * sw, row * sh, sw, sh, 8 * sw, rows * sh, out ? 0xFFE8A098 : 0xFFE9ECEF);
		Round round = Glock17Item.round(stack);
		if (round != Round.STANDARD) {
			int rw = font.width(round.title);
			g.fill(right - rw - 6, sy - 10, right, sy - 1, SHADE);
			g.fill(right - rw - 8, sy - 10, right - rw - 6, sy - 1, 0xFF000000 | round.color);
			g.text(font, round.title, right - rw - 3, sy - 9, 0xFF000000 | round.color, false);
		}

		// chaleur
		float heat = hot ? 1 : Glock17Item.heat(stack, player.level());
		lastHeat += (heat - lastHeat) * 0.25f;
		if (lastHeat > 0.01f) {
			int h = 26, hx = right + 3;
			g.fill(hx, base - h, hx + 3, base, 0x90000000);
			g.fill(hx, base - Math.round(h * lastHeat), hx + 3, base, hot ? fade(OUT, 0.55f + 0.45f * Mth.sin(System.nanoTime() / 1e9f * 14)) : lastHeat > 0.7f ? 0xFFFF7A2E : LOW);
		}
	}

	/** Trois, deux ou une cartouche : automatique, rafale, coup par coup. */
	private static void mode(GuiGraphicsExtractor g, int x, int y, Mode mode) {
		int n = mode == Mode.AUTO ? 3 : mode == Mode.BURST ? 2 : 1;
		for (int i = 0; i < 3; i++) {
			int c = i < n ? WHITE : 0x48FFFFFF, a = x + i * 3;
			g.fill(a, y + 1, a + 2, y + 6, c);
			g.fill(a, y, a + 1, y + 1, c);
		}
	}

	// ---------------------------------------------------------------- au centre
	/** Vrai si le reticule du jeu doit disparaitre. */
	public static void center(GuiGraphicsExtractor g, LocalPlayer player, ItemStack stack, float aim, boolean menu, float partial) {
		long now = System.nanoTime();
		float dt = Mth.clamp((now - frameAt) / 1e9f, 0, 0.1f);
		frameAt = now;
		Gun gun = Gun.of(stack);
		float cx = g.guiWidth() / 2f, cy = g.guiHeight() / 2f;
		if (!menu && Minecraft.getInstance().options.getCameraType().isFirstPerson()) {
			// ouverture : la vraie dispersion a la hanche, vue a l'ecran, plus le mouvement et le tir
			double move = Math.sqrt(player.getDeltaMovement().horizontalDistanceSqr());
			float want = (float) (Glock17Item.spread(stack, false) * 95 * (1 + gun.data.moveSpread * Math.min(2, move * 9) + (player.onGround() ? 0 : gun.data.moveSpread)) * (player.isCrouching() ? gun.data.crouchSpread : 1)) + 1.5f;
			open += (Mth.clamp(want, 2, 34) - open) * (1 - (float) Math.exp(-dt * 12));
			open = Math.min(40, open + GunMotion.takeBloom() * 3.2f);
			float a = 1 - Mth.clamp(aim * 2.2f, 0, 1);
			if (a > 0.02f && !player.isSprinting())
				reticle(g, cx, cy, open, fade(WHITE, a * 0.96f), fade(0xFF000000, a * 0.8f), gun);
		}
		if (Glock17Item.isReloading(stack, player.level()))
			reload(g, cx, cy, player, stack, gun, partial);
		// marqueur de touche : quatre traits en croix qui s'ouvrent
		float hit = since(hitAt, 0.28f), dead = since(killAt, 0.5f);
		if (dead < 1)
			cross(g, cx, cy, 4 + 5 * dead, 6, 1.5f, fade(OUT, 1 - dead * dead));
		else if (hit < 1)
			cross(g, cx, cy, 3 + 2.5f * hit, 5, 1, fade(hitHead ? GOLD : WHITE, 1 - hit * hit));
		float shown = since(countAt, 2.4f);
		if (shown < 1 && kills > 0) {
			Font font = Minecraft.getInstance().font;
			String text = kills > 1 ? "✕ " + kills : "✕";
			float pop = 1 + 0.6f * (1 - since(countAt, 0.18f));
			big(g, font, text, cx - font.width(text) * pop / 2, cy + 24, pop, fade(OUT, shown > 0.7f ? (1 - shown) / 0.3f : 1));
		}
		// changement de mode de tir : le nom passe sous le viseur
		Mode mode = Glock17Item.mode(stack);
		if (gun != lastGun || mode != lastMode) {
			if (gun == lastGun)
				modeAt = now;
			lastGun = gun;
			lastMode = mode;
		}
		float said = since(modeAt, 1.1f);
		if (said < 1) {
			Font font = Minecraft.getInstance().font;
			g.text(font, mode.title, Math.round(cx - font.width(mode.title) / 2f), Math.round(cy + 36), fade(WHITE, said > 0.6f ? (1 - said) / 0.4f : 1), true);
		}
	}

	private static void bar(GuiGraphicsExtractor g, float x, float y, float w, float h, int color, int shade) {
		g.pose().pushMatrix();
		g.pose().translate(x, y);
		g.pose().scale(0.5f, 0.5f);
		int a = Math.round(w), b = Math.round(h);
		g.fill(-1, -1, a + 1, b + 1, shade);
		g.fill(0, 0, a, b, color);
		g.pose().popMatrix();
	}

	/** Fusils : quatre traits ; fusils a pompe : un cercle ; tubes et lance-grenades : traits et graduations. Epaisseurs en demi-pixels. */
	private static void reticle(GuiGraphicsExtractor g, float cx, float cy, float gap, int color, int shade, Gun gun) {
		if (gun.pellets > 1) {
			float r = gap + 2;
			for (int i = 0; i < 4; i++)
				for (int k = -3; k <= 3; k++) {
					double a = Math.PI / 4 + i * Math.PI / 2 + k * 0.11;
					bar(g, cx + (float) Math.cos(a) * r - 0.5f, cy + (float) Math.sin(a) * r - 0.5f, 2, 2, color, shade);
				}
			bar(g, cx - 0.5f, cy - 0.5f, 2, 2, color, shade);
			return;
		}
		int len = gun.sidearm() ? 7 : 10;
		bar(g, cx - gap - len / 2f, cy - 0.5f, len, 2, color, shade);
		bar(g, cx + gap, cy - 0.5f, len, 2, color, shade);
		bar(g, cx - 0.5f, cy + gap, 2, len, color, shade);
		if (gun.data.speed > 0) // projectile qui tombe : reperes de hausse a la place du trait du haut
			for (int i = 1; i <= 3; i++)
				bar(g, cx - 3 + i * 0.5f, cy + gap + len / 2f + i * 4, 12 - i * 2, 1, color, shade);
		else
			bar(g, cx - 0.5f, cy - gap - len / 2f, 2, len, color, shade);
		bar(g, cx - 0.5f, cy - 0.5f, 2, 2, color, shade);
	}

	private static void cross(GuiGraphicsExtractor g, float cx, float cy, float gap, float len, float thick, int color) {
		for (int i = 0; i < 4; i++) {
			g.pose().pushMatrix();
			g.pose().translate(cx, cy);
			g.pose().rotate((float) (Math.PI / 4 + i * Math.PI / 2));
			g.pose().scale(0.5f, 0.5f);
			int a = Math.round(gap * 2), b = Math.round((gap + len) * 2), t = Math.max(1, Math.round(thick));
			g.fill(a - 1, -t - 1, b + 1, t + 1, fade(0xFF000000, (color >>> 24) / 255f * 0.45f));
			g.fill(a, -t, b, t, color);
			g.pose().popMatrix();
		}
	}

	/** Anneau qui se remplit ; le repere clair est l'instant ou le chargeur est en place. */
	private static void reload(GuiGraphicsExtractor g, float cx, float cy, LocalPlayer player, ItemStack stack, Gun gun, float partial) {
		var tag = Glock17Item.data(stack);
		boolean empty = tag.getIntOr("gunAnim", 0) == Glock17Item.RELOAD_EMPTY;
		float total = empty ? gun.reloadEmptyTicks : gun.reloadTicks, t = Mth.clamp((float) ((player.level().getGameTime() - tag.getLongOr("gunStart", 0) + partial) * Glock17Item.reloadRate(stack)) / Math.max(1, total), 0, 1), load = gun.loadAt / Math.max(1, total);
		int n = 32;
		for (int i = 0; i < n; i++) {
			float k = (i + 0.5f) / n;
			double a = k * Math.PI * 2 - Math.PI / 2;
			boolean on = k <= t, mark = Math.abs(k - load) < 0.5f / n;
			bar(g, cx + (float) Math.cos(a) * 13 - (mark ? 0.75f : 0.5f), cy + (float) Math.sin(a) * 13 - (mark ? 0.75f : 0.5f), mark ? 3 : 2, mark ? 3 : 2, on ? t >= load ? 0xFF9BE27A : WHITE : 0x55FFFFFF, 0x40000000);
		}
	}
}
