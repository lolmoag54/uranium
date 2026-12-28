package net.mcreator.uranium.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.mcreator.uranium.item.Glock17Item;
import net.mcreator.uranium.item.Gun;
import net.mcreator.uranium.item.GunContent.Attachment;
import net.mcreator.uranium.item.GunContent.Category;
import net.mcreator.uranium.item.GunContent.Round;
import net.mcreator.uranium.item.GunContent.Skin;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/**
 * Menu d'armurerie (touche V). En bas les emplacements de l'arme et, au-dessus, les pieces compatibles ; a gauche les statistiques, avec l'effet de la piece survolee.
 * L'arme affichee est celle tenue en main : Glock17ItemRenderer la place de profil tant que ce menu est ouvert.
 */
public class GunMenu extends Screen {
	/** Case d'un emplacement ou d'une piece, en pixels d'interface. */
	private static final int S = 24, GAP = 4, ROUNDS = Category.values().length, PAINT = ROUNDS + 1, ROWS = PAINT + 1, PANEL = 124;

	private static final int GREEN = 0xFF7BE07B, GREY = 0xFF9098A2, WHITE = 0xFFF2F4F6, RED = 0xFFFF6E60, ACCENT = 0xFFFFB347, BOX = 0xB0121417;
	/** Rotation choisie a la souris, en degres. */
	static float yaw, pitch;
	private static int row;

	/** Une piece proposee a droite : accessoire, type de balles ou peinture. */
	private record Piece(Attachment part, Skin skin, Item ammo, Round round) {
		Item item() {
			return ammo != null ? ammo : part != null ? part.item() : skin.item();
		}

		int kind() {
			return round != null ? Glock17Item.Action.ROUND + round.ordinal() : part != null ? Glock17Item.Action.ATTACHMENT + part.ordinal() : Glock17Item.Action.SKIN + skin.ordinal();
		}

		boolean on(ItemStack gun) {
			return round != null ? Glock17Item.loaded(gun) == round : part != null ? part.on(gun) : Skin.on(gun) == skin;
		}
	}

	public GunMenu() {
		super(Component.literal("Weapon workshop"));
		yaw = pitch = 0;
	}

	public static float yaw() {
		return yaw;
	}

	public static float pitch() {
		return pitch;
	}

	private ItemStack gun() {
		return Glock17Client.gun(minecraft.player);
	}

	private boolean owned(Item item) {
		return minecraft.player.hasInfiniteMaterials() || minecraft.player.getInventory().contains(s -> s.is(item));
	}

	private static List<Piece> pieces(ItemStack gun, int row) {
		List<Piece> list = new ArrayList<>();
		if (row == PAINT)
			for (Skin s : Skin.values())
				list.add(new Piece(null, s, null, null));
		else if (row == ROUNDS)
			for (Round r : Round.all(Gun.of(gun).ammoId))
				list.add(new Piece(null, null, r.item(Gun.of(gun).ammoId), r));
		else
			for (Attachment a : Attachment.values())
				if (a.category.ordinal() == row && Gun.of(gun).fits(a))
					list.add(new Piece(a, null, null, null));
		return list;
	}

	private int slotX(int i) {
		return width / 2 - (ROWS * (S + GAP) - GAP) / 2 + i * (S + GAP);
	}

	private int slotY() {
		return height - S - 18;
	}

	/** Pieces : au-dessus des emplacements, sur autant de lignes qu'il faut. */
	private int perLine() {
		return Math.clamp((width - 24) / (S + GAP), 4, 14);
	}

	private int pieceX(int k, int count) {
		int per = perLine(), line = k / per, inLine = Math.min(per, count - line * per);
		return width / 2 - (inLine * (S + GAP) - GAP) / 2 + k % per * (S + GAP);
	}

	private int pieceY(int k, int count) {
		return slotY() - 20 - ((count - 1) / perLine() - k / perLine() + 1) * (S + GAP) + GAP;
	}

	private static boolean in(double x, double y, int left, int top) {
		return x >= left && x < left + S && y >= top && y < top + S;
	}

	private int rowAt(double x, double y) {
		for (int i = 0; i < ROWS; i++)
			if (in(x, y, slotX(i), slotY()))
				return i;
		return -1;
	}

	private int pieceAt(double x, double y, int count) {
		for (int k = 0; k < count; k++)
			if (in(x, y, pieceX(k, count), pieceY(k, count)))
				return k;
		return -1;
	}

	private boolean overInspect(double x, double y) {
		return x >= width - 92 && x < width - 10 && y >= 10 && y < 26;
	}

	@Override
	public void tick() {
		if (gun() == null || !minecraft.player.isAlive())
			onClose();
	}

	/** Pas de flou : il masquerait l'arme. */
	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		g.fillGradient(0, 0, width, 60, 0xC008090B, 0x0008090B);
		g.fillGradient(0, height - 110, width, height, 0x0008090B, 0xE008090B);
		g.fill(4, 4, 146, 208, 0xA008090B); // les chiffres se lisent aussi sur un ciel clair
	}

	/** Coins de cadre plutot qu'un rectangle plein : la case respire et l'etat se lit d'un coup d'oeil. */
	private void box(GuiGraphicsExtractor g, int x, int y, Item icon, boolean lit, boolean on, boolean dim) {
		g.fill(x, y, x + S, y + S, lit ? 0xC02A2F36 : BOX);
		int c = on ? GREEN : lit ? ACCENT : 0x70FFFFFF, n = on || lit ? S : 5;
		g.fill(x, y, x + n, y + 1, c);
		g.fill(x + S - n, y + S - 1, x + S, y + S, c);
		g.fill(x, y, x + 1, y + n, c);
		g.fill(x + S - 1, y + S - n, x + S, y + S, c);
		if (icon != null)
			g.item(new ItemStack(icon), x + 4, y + 4);
		if (dim)
			g.fill(x + 1, y + 1, x + S - 1, y + S - 1, 0xA0121417);
	}

	/** Emplacement vide : un dessin simple dit a quoi il sert. */
	private void sign(GuiGraphicsExtractor g, int x, int y, int i, boolean none) {
		int c = none ? 0x30FFFFFF : 0x90FFFFFF, a = x + 12, b = y + 12;
		if (i == ROUNDS || i == PAINT)
			return;
		switch (Category.values()[i]) {
			case OPTIC -> { g.outline(a - 5, b - 5, 10, 10, c); g.fill(a - 1, b - 1, a + 1, b + 1, c); }
			case MUZZLE -> { g.fill(a - 7, b - 1, a - 1, b + 1, c); g.outline(a - 1, b - 3, 8, 6, c); }
			case BARREL -> { g.fill(a - 7, b - 2, a + 7, b, c); g.fill(a - 7, b + 1, a + 3, b + 2, c); }
			case MAGAZINE -> { g.outline(a - 3, b - 6, 6, 12, c); g.fill(a - 1, b - 3, a + 1, b + 3, c); }
			case CONVERTER -> { g.fill(a - 1, b - 6, a + 1, b + 1, c); g.fill(a - 3, b + 1, a + 3, b + 6, c); }
			default -> { g.fill(a - 5, b - 1, a + 5, b + 1, c); g.fill(a - 1, b - 5, a + 1, b + 5, c); }
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		super.extractRenderState(g, mouseX, mouseY, partial);
		ItemStack gun = gun();
		if (gun == null)
			return;
		Gun type = Gun.of(gun);
		// titre
		g.pose().pushMatrix();
		g.pose().translate(12, 10);
		g.pose().scale(1.5f, 1.5f);
		g.text(font, gun.getHoverName(), 0, 0, WHITE, true);
		g.pose().popMatrix();
		g.text(font, new ItemStack(Glock17Item.ammoItem(gun)).getHoverName().getString() + "  ·  " + Glock17Item.mode(gun).title, 12, 25, GREY);
		g.fill(12, 36, 12 + 40, 37, ACCENT);
		// emplacements
		int hoveredRow = rowAt(mouseX, mouseY);
		for (int i = 0; i < ROWS; i++) {
			Attachment a = i >= ROUNDS ? null : Attachment.in(gun, Category.values()[i]);
			Skin skin = i == PAINT ? Skin.on(gun) : null;
			Item icon = i == ROUNDS ? Glock17Item.ammoItem(gun) : a != null ? a.item() : skin != null ? skin.item() : i == PAINT ? Skin.values()[0].item() : null;
			boolean none = pieces(gun, i).isEmpty();
			box(g, slotX(i), slotY(), icon, i == row || i == hoveredRow, false, none || i == PAINT && skin == null);
			if (icon == null)
				sign(g, slotX(i), slotY(), i, none);
			if (i == row)
				g.fill(slotX(i) + S / 2 - 2, slotY() - 4, slotX(i) + S / 2 + 2, slotY() - 2, ACCENT);
			if (a != null || skin != null)
				g.fill(slotX(i) + S - 4, slotY() + 2, slotX(i) + S - 2, slotY() + 4, GREEN);
		}
		int show = hoveredRow >= 0 ? hoveredRow : row;
		g.centeredText(font, title(show), slotX(show) + S / 2, slotY() + S + 4, hoveredRow >= 0 ? WHITE : GREY);
		// pieces
		List<Piece> list = pieces(gun, row);
		int over = pieceAt(mouseX, mouseY, list.size());
		if (list.isEmpty())
			g.centeredText(font, "No mount for that on this weapon", width / 2, slotY() - 22, GREY);
		for (int i = 0; i < list.size(); i++) {
			Piece p = list.get(i);
			boolean on = p.on(gun), owned = owned(p.item());
			box(g, pieceX(i, list.size()), pieceY(i, list.size()), p.item(), i == over, on, !on && !owned);
		}
		// statistiques : arme actuelle, et ce que donnerait la piece survolee
		ItemStack after = gun;
		if (over >= 0 && list.get(over).part != null)
			after = Glock17Item.preview(gun, list.get(over).part, !list.get(over).on(gun));
		int y = 46, shots = type.pellets * type.burst();
		y = stat(g, y, "Damage", Glock17Item.damage(gun) * shots, Glock17Item.damage(after) * shots, 40, true, "", 1);
		y = stat(g, y, "Fire rate", 1200.0 / Glock17Item.cooldown(gun), 1200.0 / Glock17Item.cooldown(after), 1200, true, " rpm", 0);
		y = stat(g, y, "Range", Glock17Item.range(gun), Glock17Item.range(after), 220, true, " m", 0);
		y = stat(g, y, "Magazine", Glock17Item.capacity(gun), Glock17Item.capacity(after), 100, true, "", 0);
		y = stat(g, y, "Recoil", Glock17Item.recoil(gun), Glock17Item.recoil(after), 8, false, "°", 1);
		y = stat(g, y, "Hip spread", Glock17Item.spread(gun, false) * 100, Glock17Item.spread(after, false) * 100, 15, false, "", 1);
		y = stat(g, y, "Aim spread", Glock17Item.spread(gun, true) * 100, Glock17Item.spread(after, true) * 100, 8, false, "", 2);
		y = stat(g, y, "Reload", type.reloadTicks / 20.0 / Glock17Item.reloadRate(gun), type.reloadTicks / 20.0 / Glock17Item.reloadRate(after), 5, false, " s", 1);
		stat(g, y, "Noise", Glock17Item.noise(gun), Glock17Item.noise(after), 100, false, " m", 0);
		// inspection
		boolean inspect = overInspect(mouseX, mouseY);
		g.fill(width - 92, 10, width - 10, 26, inspect ? 0xC02A2F36 : BOX);
		g.fill(width - 92, 25, width - 10, 26, inspect ? ACCENT : 0x70FFFFFF);
		g.centeredText(font, "Inspect (" + Glock17Client.INSPECT.getTranslatedKeyMessage().getString() + ")", width - 51, 14, WHITE);
		g.text(font, "Drag to rotate", width - 10 - font.width("Drag to rotate"), 32, GREY);
		if (over >= 0) {
			Piece p = list.get(over);
			boolean swap = p.part != null && Attachment.in(gun, p.part.category) != null;
			String action = p.round != null ? p.on(gun) ? "Loaded" : owned(p.item()) ? "Click to load. Sneak + " + Glock17Client.reloadKey() + " does the same" : "You need this ammo in your inventory" : p.on(gun) ? "Click to remove" : !owned(p.item()) ? "You need this item in your inventory" : swap ? "Click to swap" : "Click to fit";
			String about = p.item().getDescriptionId() + ".description_0";
			g.setTooltipForNextFrame(font, List.<Component>of(new ItemStack(p.item()).getHoverName(), Component.literal(net.minecraft.locale.Language.getInstance().has(about) ? net.minecraft.locale.Language.getInstance().getOrDefault(about) : "Ordinary rounds.").withStyle(ChatFormatting.GRAY), Component.literal(action).withStyle(ChatFormatting.YELLOW)), Optional.empty(), mouseX, mouseY);
		}
	}

	private String title(int i) {
		return i == PAINT ? "Paint" : i == ROUNDS ? "Ammunition" : Category.values()[i].title;
	}

	private static String number(double v, int digits) {
		String s = String.format(java.util.Locale.ROOT, "%." + digits + "f", v);
		return digits > 0 ? s.replaceAll("0+$", "").replaceAll("\\.$", "") : s;
	}

	/** Nom, valeur et barre ; en vert ou en rouge, ce que la piece survolee change. full : valeur qui remplit la barre. */
	private int stat(GuiGraphicsExtractor g, int y, String name, double now, double after, double full, boolean moreIsBetter, String unit, int digits) {
		int x = 12, right = x + PANEL, step = height < 270 ? 13 : 16;
		String text = number(after, digits) + unit;
		boolean changed = !number(after, digits).equals(number(now, digits));
		int color = !changed ? WHITE : after > now == moreIsBetter ? GREEN : RED;
		g.text(font, name, x, y, GREY, true);
		g.text(font, text, right - font.width(text), y, color, true);
		int a = Math.round(PANEL * (float) Mth.clamp(now / full, 0, 1)), b = Math.round(PANEL * (float) Mth.clamp(after / full, 0, 1)), low = Math.min(a, b);
		g.fill(x, y + 9, right, y + 11, 0x40FFFFFF);
		g.fill(x, y + 9, x + low, y + 11, 0xFFD5DAE0);
		if (changed)
			g.fill(x + low, y + 9, x + Math.max(a, b), y + 11, color);
		return y + step;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		ItemStack gun = gun();
		if (event.button() == 0 && gun != null) {
			int i = rowAt(event.x(), event.y());
			if (i >= 0) {
				row = i;
				return true;
			}
			List<Piece> list = pieces(gun, row);
			int k = pieceAt(event.x(), event.y(), list.size());
			if (k >= 0 && (list.get(k).on(gun) || owned(list.get(k).item()))) {
				ClientPacketDistributor.sendToServer(new Glock17Item.Action(list.get(k).kind()));
				return true;
			}
			if (overInspect(event.x(), event.y())) {
				onClose();
				Glock17Client.inspect();
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		yaw += (float) dx;
		pitch = Mth.clamp(pitch + (float) dy, -60, 60);
		return true;
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (Glock17Client.MENU.matches(event) || Minecraft.getInstance().options.keyInventory.matches(event)) {
			onClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
