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
 * Menu d'armurerie (touche V). A gauche les emplacements de l'arme, a droite les pieces compatibles et les statistiques avant/apres.
 * L'arme affichee est celle tenue en main : Glock17ItemRenderer la place de profil tant que ce menu est ouvert.
 */
public class GunMenu extends Screen {
	private static final int W = 128, GAP = 3, TOP = 26, ROUNDS = Category.values().length, PAINT = ROUNDS + 1, ROWS = PAINT + 1;
	/** Hauteur d'une ligne a gauche : tout tient, meme avec une grande echelle d'interface. */
	private int h() {
		return Math.clamp((height - TOP - 18) / ROWS - GAP, 12, 22);
	}

	/** Hauteur d'une piece a droite, au-dessus des statistiques. */
	private int h(int count) {
		return Math.clamp((height - 112 - TOP) / Math.max(1, count) - GAP, 12, 22);
	}

	private static final int GREEN = 0xFF6FDC6F, GREY = 0xFF8A8F98, WHITE = 0xFFFFFFFF, RED = 0xFFFF7A6B, ACCENT = 0xFFE0903A;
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

	private int right() {
		return width - W - 8;
	}

	private int rowAt(double x, double y) {
		int H = h(), i = (int) Math.floor((y - TOP) / (H + GAP));
		return x >= 8 && x < 8 + W && i >= 0 && i < ROWS && y < TOP + i * (H + GAP) + H ? i : -1;
	}

	private int pieceAt(double x, double y, int count) {
		int H = h(count), i = (int) Math.floor((y - TOP) / (H + GAP));
		return x >= right() && x < right() + W && i >= 0 && i < count && y < TOP + i * (H + GAP) + H ? i : -1;
	}

	private boolean overInspect(double x, double y) {
		return x >= width / 2 - 40 && x < width / 2 + 40 && y >= height - 26 && y < height - 10;
	}

	@Override
	public void tick() {
		if (gun() == null || !minecraft.player.isAlive())
			onClose();
	}

	/** Pas de flou : il masquerait l'arme. */
	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		g.fillGradient(0, 0, width, height / 2, 0xD0101216, 0x60101216);
		g.fillGradient(0, height / 2, width, height, 0x60101216, 0xD0101216);
	}

	private void card(GuiGraphicsExtractor g, int x, int y, int H, Item icon, String name, String state, int color, boolean lit, boolean dim) {
		g.fill(x, y, x + W, y + H, lit ? 0xE0343A44 : 0xE01B1E24);
		g.outline(x, y, W, H, lit ? ACCENT : 0xFF4A505B);
		if (icon != null) {
			g.fill(x + 2, y + 2, x + H - 2, y + H - 2, 0xFF5B616C);
			g.pose().pushMatrix();
			g.pose().translate(x + 2, y + 2);
			g.pose().scale((H - 4) / 16f, (H - 4) / 16f);
			g.item(new ItemStack(icon), 0, 0);
			g.pose().popMatrix();
			if (dim)
				g.fill(x + 2, y + 2, x + H - 2, y + H - 2, 0xA01B1E24);
		}
		if (H < 20) { // une seule ligne : le nom de la piece montee, sinon l'emplacement
			g.text(font, font.plainSubstrByWidth(state.equals("Empty") || state.equals("Not available") || state.equals("Available") || state.equals("Not owned") || state.equals("Fitted") ? name : state, W - H - 6), x + H + 2, y + (H - 8) / 2, color);
			return;
		}
		g.text(font, font.plainSubstrByWidth(name, W - 28), x + 24, y + 3, WHITE);
		g.text(font, font.plainSubstrByWidth(state, W - 28), x + 24, y + 12, color);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		super.extractRenderState(g, mouseX, mouseY, partial);
		ItemStack gun = gun();
		if (gun == null)
			return;
		g.centeredText(font, gun.getHoverName(), width / 2, 9, WHITE);
		int hoveredRow = rowAt(mouseX, mouseY), H = h();
		for (int i = 0; i < ROWS; i++) {
			Attachment a = i >= ROUNDS ? null : Attachment.in(gun, Category.values()[i]);
			Skin skin = i == PAINT ? Skin.on(gun) : null;
			Item icon = i == ROUNDS ? Glock17Item.ammoItem(gun) : a != null ? a.item() : skin != null ? skin.item() : null;
			boolean none = icon == null && pieces(gun, i).isEmpty();
			card(g, 8, TOP + i * (H + GAP), H, icon, i == PAINT ? "Paint" : i == ROUNDS ? "Ammunition" : Category.values()[i].title, icon != null ? new ItemStack(icon).getHoverName().getString() : none ? "Not available" : "Empty", icon != null ? GREEN : GREY, i == row || i == hoveredRow, false);
		}
		List<Piece> list = pieces(gun, row);
		int over = pieceAt(mouseX, mouseY, list.size()), S = h(list.size());
		if (list.isEmpty())
			g.textWithWordWrap(font, Component.literal("This weapon has no mount for that."), right(), TOP + 4, W, GREY);
		for (int i = 0; i < list.size(); i++) {
			Piece p = list.get(i);
			boolean on = p.on(gun), owned = owned(p.item());
			card(g, right(), TOP + i * (S + GAP), S, p.item(), new ItemStack(p.item()).getHoverName().getString(), on ? "Fitted" : owned ? "Available" : "Not owned", on ? GREEN : owned ? WHITE : GREY, i == over && (on || owned), !on && !owned);
		}
		// statistiques : arme nue, arme actuelle, et ce que donnerait la piece survolee
		ItemStack after = gun;
		if (over >= 0 && list.get(over).part != null)
			after = Glock17Item.preview(gun, list.get(over).part, !list.get(over).on(gun));
		int y = height - 104;
		g.fill(right(), y - 4, right() + W, y + 92, 0xC01B1E24);
		Gun type = Gun.of(gun);
		int shots = type.pellets * type.burst();
		y = stat(g, y, "Damage", Glock17Item.damage(gun) * shots, Glock17Item.damage(after) * shots, true, "", 1);
		y = stat(g, y, "Range", Glock17Item.range(gun), Glock17Item.range(after), true, " m", 0);
		y = stat(g, y, "Magazine", Glock17Item.capacity(gun), Glock17Item.capacity(after), true, "", 0);
		y = stat(g, y, "Fire rate", 1200.0 / Glock17Item.cooldown(gun), 1200.0 / Glock17Item.cooldown(after), true, " rpm", 0);
		y = stat(g, y, "Recoil", Glock17Item.recoil(gun), Glock17Item.recoil(after), false, "°", 1);
		y = stat(g, y, "Hip spread", Glock17Item.spread(gun, false) * 100, Glock17Item.spread(after, false) * 100, false, "", 1);
		y = stat(g, y, "Aim spread", Glock17Item.spread(gun, true) * 100, Glock17Item.spread(after, true) * 100, false, "", 2);
		y = stat(g, y, "Reload", type.reloadTicks / 20.0 / Glock17Item.reloadRate(gun), type.reloadTicks / 20.0 / Glock17Item.reloadRate(after), false, " s", 1);
		stat(g, y, "Noise", Glock17Item.noise(gun), Glock17Item.noise(after), false, " m", 0);
		boolean inspect = overInspect(mouseX, mouseY);
		g.fill(width / 2 - 40, height - 26, width / 2 + 40, height - 10, inspect ? 0xE0343A44 : 0xE01B1E24);
		g.outline(width / 2 - 40, height - 26, 80, 16, inspect ? ACCENT : 0xFF4A505B);
		g.centeredText(font, "Inspect (" + Glock17Client.INSPECT.getTranslatedKeyMessage().getString() + ")", width / 2, height - 22, WHITE);
		g.text(font, "Drag to rotate", 10, height - 14, GREY);
		if (over >= 0) {
			Piece p = list.get(over);
			boolean swap = p.part != null && Attachment.in(gun, p.part.category) != null;
			String action = p.round != null ? p.on(gun) ? "Loaded" : owned(p.item()) ? "Click to load. Sneak + " + Glock17Client.reloadKey() + " does the same" : "You need this ammo in your inventory" : p.on(gun) ? "Click to remove" : !owned(p.item()) ? "You need this item in your inventory" : swap ? "Click to swap" : "Click to fit";
			String about = p.item().getDescriptionId() + ".description_0";
			g.setTooltipForNextFrame(font, List.<Component>of(new ItemStack(p.item()).getHoverName(), Component.literal(net.minecraft.locale.Language.getInstance().has(about) ? net.minecraft.locale.Language.getInstance().getOrDefault(about) : "Ordinary rounds.").withStyle(ChatFormatting.GRAY), Component.literal(action).withStyle(ChatFormatting.YELLOW)), Optional.empty(), mouseX, mouseY);
		}
	}

	private static String number(double v, int digits) {
		String s = String.format(java.util.Locale.ROOT, "%." + digits + "f", v);
		return digits > 0 ? s.replaceAll("0+$", "").replaceAll("\\.$", "") : s;
	}

	private int stat(GuiGraphicsExtractor g, int y, String name, double now, double after, boolean moreIsBetter, String unit, int digits) {
		int x = right() + 4;
		g.text(font, name, x, y, GREY);
		String text = number(after, digits) + unit, old = number(now, digits);
		boolean changed = !number(after, digits).equals(old);
		g.text(font, text, x + W - 8 - font.width(text), y, !changed ? WHITE : after > now == moreIsBetter ? GREEN : RED);
		return y + 10;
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
