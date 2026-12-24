package net.mcreator.uranium.client;

import java.util.List;
import java.util.Optional;

import net.mcreator.uranium.item.Glock17Item;
import net.mcreator.uranium.item.Gun;
import net.mcreator.uranium.item.GunContent.Attachment;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Menu des accessoires. L'arme affichee est celle tenue en main : Glock17ItemRenderer la place de profil tant que ce menu est ouvert. */
public class GunMenu extends Screen {
	/** Ordre d'affichage, de la bouche du canon a la crosse. */
	private static final Attachment[] SLOTS = {Attachment.SILENCER, Attachment.SIGHT, Attachment.MAGAZINE};
	private static final String[] NAMES = {"Muzzle", "Sight", "Magazine"};
	private static final int W = 112, H = 26, GAP = 8, TOP = 24;
	private static final int GREEN = 0xFF6FDC6F, GREY = 0xFF8A8F98, WHITE = 0xFFFFFFFF, RED = 0xFFFF7A6B;
	/** Rotation choisie a la souris, en degres. */
	static float yaw, pitch;

	public GunMenu() {
		super(Component.literal("Weapon attachments"));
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

	/** Compatible avec l'arme et disponible dans l'inventaire. */
	private boolean owned(Attachment a) {
		return Gun.of(gun()).fits(a) && (minecraft.player.hasInfiniteMaterials() || minecraft.player.getInventory().contains(s -> s.is(a.item())));
	}

	private int left(int slot) {
		return width / 2 - (W * 3 + GAP * 2) / 2 + slot * (W + GAP);
	}

	private int slotAt(double x, double y) {
		for (int i = 0; i < SLOTS.length; i++)
			if (x >= left(i) && x < left(i) + W && y >= TOP && y < TOP + H)
				return i;
		return -1;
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

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partial) {
		super.extractRenderState(g, mouseX, mouseY, partial);
		ItemStack gun = gun();
		if (gun == null)
			return;
		g.centeredText(font, title, width / 2, 9, WHITE);
		int hovered = slotAt(mouseX, mouseY);
		for (int i = 0; i < SLOTS.length; i++) {
			Attachment a = SLOTS[i];
			boolean on = a.on(gun), owned = owned(a);
			int x = left(i), color = on ? GREEN : owned ? WHITE : GREY;
			g.fill(x, TOP, x + W, TOP + H, i == hovered && (on || owned) ? 0xE0343A44 : 0xE01B1E24);
			g.outline(x, TOP, W, H, on ? GREEN : i == hovered && owned ? WHITE : 0xFF4A505B);
			g.fill(x + 3, TOP + 3, x + 23, TOP + 23, 0xFF5B616C);
			g.item(new ItemStack(a.item()), x + 5, TOP + 5);
			if (!on && !owned)
				g.fill(x + 3, TOP + 3, x + 23, TOP + 23, 0xA01B1E24);
			g.text(font, NAMES[i], x + 28, TOP + 4, WHITE);
			g.text(font, on ? "Equipped" : owned ? "Available" : Gun.of(gun).fits(a) ? "Not owned" : "Incompatible", x + 28, TOP + 14, color);
		}
		int y = height - 74, pellets = Gun.of(gun).pellets * Gun.of(gun).burst();
		ItemStack base = new ItemStack(gun.getItem());
		y = stat(g, y, "Damage", Math.round(Glock17Item.damage(gun) * pellets), Math.round(Glock17Item.damage(base) * pellets), true, "");
		y = stat(g, y, "Magazine", Glock17Item.capacity(gun), Glock17Item.capacity(base), true, "");
		y = stat(g, y, "Noise", Glock17Item.noise(gun), Glock17Item.noise(base), false, "m");
		stat(g, y, "Zoom", Math.round(100 / Glock17Client.zoom(gun)), Math.round(100 / Glock17Client.zoom(base)), true, "%");
		String help = "Drag to rotate";
		g.text(font, help, width - font.width(help) - 10, height - 34, GREY);
		if (hovered >= 0) {
			Attachment a = SLOTS[hovered];
			String action = a.on(gun) ? "Click to remove" : owned(a) ? "Click to attach" : Gun.of(gun).fits(a) ? "You need this item in your inventory" : "Does not fit this weapon";
			g.setTooltipForNextFrame(font, List.<Component>of(new ItemStack(a.item()).getHoverName(), Component.translatable("item.uranium." + a.id + ".description_0").withStyle(ChatFormatting.GRAY), Component.literal(action).withStyle(ChatFormatting.YELLOW)), Optional.empty(), mouseX, mouseY);
		}
	}

	private int stat(GuiGraphicsExtractor g, int y, String name, int value, int base, boolean moreIsBetter, String unit) {
		g.text(font, name, 10, y, GREY);
		String text = value + unit;
		g.text(font, text, 62, y, WHITE);
		if (value != base)
			g.text(font, (value > base ? "+" : "") + (value - base), 66 + font.width(text), y, value > base == moreIsBetter ? GREEN : RED);
		return y + 11;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		int slot = event.button() == 0 ? slotAt(event.x(), event.y()) : -1;
		ItemStack gun = gun();
		if (slot >= 0 && gun != null && (SLOTS[slot].on(gun) || owned(SLOTS[slot]))) {
			ClientPacketDistributor.sendToServer(new Glock17Item.Action(Glock17Item.Action.ATTACHMENT + SLOTS[slot].ordinal()));
			return true;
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
		if (Glock17Client.MENU.matches(event)) {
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
