package net.mcreator.uranium.client;

import org.lwjgl.glfw.GLFW;

import net.mcreator.uranium.client.renderer.item.Glock17ItemRenderer;
import net.mcreator.uranium.item.Glock17Item;
import net.mcreator.uranium.item.Gun;
import net.mcreator.uranium.item.GunContent.Attachment;
import net.mcreator.uranium.item.GunContent.Category;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

/** Commandes, visee et compteur de balles des armes. Code personnalise verrouille (element MCreator Glock17). */
@EventBusSubscriber(Dist.CLIENT)
public class Glock17Client {
	private static final KeyMapping RELOAD = new KeyMapping("Reload weapon", GLFW.GLFW_KEY_R, KeyMapping.Category.GAMEPLAY);
	static final KeyMapping MENU = new KeyMapping("Weapon attachments", GLFW.GLFW_KEY_V, KeyMapping.Category.GAMEPLAY);
	static final KeyMapping INSPECT = new KeyMapping("Inspect weapon", GLFW.GLFW_KEY_X, KeyMapping.Category.GAMEPLAY);
	/** Selecteur de tir : automatique, rafale, coup par coup. */
	private static final KeyMapping SELECT = new KeyMapping("Weapon fire mode", GLFW.GLFW_KEY_B, KeyMapping.Category.GAMEPLAY);
	private static final float ZOOM = 0.75f, ZOOM_SCOPE = 0.16f, AIM_SPEED = 0.25f;
	private static final Identifier SCOPE = Identifier.fromNamespaceAndPath("uranium", "textures/gui/gun_scope.png");
	private static int cooldown;
	private static float aim, aimOld, menu, menuOld;

	/** Avancement de la visee : 0 = a la hanche, 1 = dans les organes de visee. */
	public static float aim(float partial) {
		return smooth(Mth.lerp(partial, aimOld, aim));
	}

	/** Avancement de l'ouverture du menu des accessoires, de 0 a 1. */
	public static float menu(float partial) {
		return smooth(Mth.lerp(partial, menuOld, menu));
	}

	/** Inspection de l'arme : ticks ecoules (-1 = aucune) et amplitude, qui retombe a 0 quand on l'interrompt. */
	private static int inspect = -1, variant;
	private static float hold, holdOld;
	private static net.minecraft.world.item.Item inspected;

	/** Lance l'inspection : seul le joueur la voit, elle ne change rien a l'arme. */
	static void inspect() {
		ItemStack gun = gun(Minecraft.getInstance().player);
		if (gun == null || inspect >= 0)
			return;
		int kinds = Glock17ItemRenderer.inspections(Gun.of(gun)), next = Minecraft.getInstance().player.getRandom().nextInt(kinds);
		variant = kinds > 1 && next == variant ? (next + 1) % kinds : next; // jamais deux fois la meme de suite
		inspect = 0;
		inspected = gun.getItem();
	}

	/** Secondes ecoulees depuis le debut de l'inspection. */
	public static float inspecting(float partial) {
		return inspect < 0 ? 0 : (inspect + partial) / 20;
	}

	/** L'inspection en cours, parmi celles de l'arme. */
	public static int variant() {
		return variant;
	}

	public static float inspectHold(float partial) {
		return smooth(Mth.lerp(partial, holdOld, hold));
	}

	private static void tickInspect(Minecraft mc, ItemStack gun, boolean busy) {
		holdOld = hold;
		boolean stop = gun == null || gun.getItem() != inspected || busy || mc.options.keyJump.isDown() || mc.player.isSprinting() || mc.player.hurtTime > 0;
		hold = Mth.clamp(hold + (inspect >= 0 && !stop ? 0.2f : -0.25f), 0, 1);
		if (inspect < 0)
			return;
		if (stop) {
			if (hold == 0)
				inspect = -1;
			return;
		}
		Gun type = Gun.of(gun);
		for (float[] e : Glock17ItemRenderer.inspectEvents(type, variant))
			if (Math.round(e[0] * 20) == inspect)
				mc.player.playSound(net.mcreator.uranium.item.GunContent.HANDLING[(int) e[1]], 0.4f, (type.sidearm() ? 1.14f : type.style().equals("heavy") ? 0.84f : 1) * (0.96f + 0.08f * mc.player.getRandom().nextFloat()));
		if (++inspect > Glock17ItemRenderer.inspectLength(type, variant) * 20)
			inspect = -1;
	}

	private static float smooth(float t) {
		return t * t * (3 - 2 * t);
	}

	static float zoom(ItemStack gun) {
		Attachment optic = Attachment.in(gun, Category.OPTIC);
		return optic != null && optic.zoom > 0 ? (float) optic.zoom : (float) Gun.of(gun).data.num("aim", "zoom", Gun.of(gun).scope() ? ZOOM_SCOPE : ZOOM);
	}

	/** L'oeil est dans la lunette : l'arme n'est plus dessinee, le reticule plein ecran la remplace. */
	public static boolean scoped(ItemStack gun, float partial) {
		return gun != null && (Gun.of(gun).scope() || Attachment.in(gun, Category.OPTIC) instanceof Attachment a && a.scope) && aim(partial) > 0.85f;
	}

	static String reloadKey() {
		return RELOAD.getTranslatedKeyMessage().getString();
	}

	static ItemStack gun(LocalPlayer player) {
		return player != null && player.getMainHandItem().getItem() instanceof Glock17Item ? player.getMainHandItem() : null;
	}

	@SubscribeEvent
	public static void registerKeys(RegisterKeyMappingsEvent event) {
		event.register(RELOAD);
		event.register(MENU);
		event.register(INSPECT);
		event.register(SELECT);
	}

	/** Avant Minecraft, qui ignore le clic gauche pendant qu'un objet est utilise (donc pendant la visee). */
	@SubscribeEvent
	public static void onTick(ClientTickEvent.Pre event) {
		Minecraft mc = Minecraft.getInstance();
		ItemStack gun = gun(mc.player);
		boolean reloading = gun != null && Glock17Item.isReloading(gun, mc.player.level());
		aimOld = aim;
		aim = Mth.clamp(aim + (gun != null && mc.player.isUsingItem() && !reloading ? 1f / Gun.of(gun).data.aimTicks : -AIM_SPEED), 0, 1);
		settle(mc.player, gun);
		cooldown = Math.max(0, cooldown - 1);
		menuOld = menu;
		menu = Mth.clamp(menu + (mc.screen instanceof GunMenu ? AIM_SPEED : -AIM_SPEED), 0, 1);
		tickInspect(mc, gun, reloading || mc.screen != null || gun != null && (mc.player.isUsingItem() || mc.options.keyAttack.isDown()));
		if (gun == null) {
			while (RELOAD.consumeClick() || MENU.consumeClick() || INSPECT.consumeClick() || SELECT.consumeClick()) {
			}
			return;
		}
		// Iris prend aussi R pour « recharger les shaders » : arme en main, cette touche ne sert qu'a l'arme (sinon le jeu se fige a chaque rechargement).
		KeyMapping iris = KeyMapping.get("iris.keybind.reload");
		if (iris != null && iris.getKey().equals(RELOAD.getKey()))
			while (iris.consumeClick()) {
			}
		if (mc.screen != null || mc.player.isSpectator())
			return;
		while (RELOAD.consumeClick())
			ClientPacketDistributor.sendToServer(new Glock17Item.Action(mc.player.isShiftKeyDown() ? Glock17Item.Action.NEXT_ROUND : Glock17Item.Action.RELOAD)); // accroupi + R : type de balles suivant
		while (MENU.consumeClick())
			if (!reloading && mc.screen == null)
				mc.setScreen(new GunMenu());
		while (SELECT.consumeClick())
			ClientPacketDistributor.sendToServer(new Glock17Item.Action(Glock17Item.Action.NEXT_MODE));
		while (INSPECT.consumeClick())
			if (!reloading && aim == 0)
				inspect();
		Gun type = Gun.of(gun);
		boolean loaded = Glock17Item.ammo(gun) > 0, shoot = Glock17Item.mode(gun) == Glock17Item.Mode.AUTO && loaded && mc.options.keyAttack.isDown();
		while (mc.options.keyAttack.consumeClick())
			shoot = true;
		if (mc.player.getVehicle() instanceof net.mcreator.uranium.UraniumVehicles.Vehicle v && v.gunner() == mc.player)
			shoot = false; // au poste de tir d'un vehicule, le clic sert a l'arme de bord
		if (shoot && cooldown == 0 && Glock17Item.canFire(gun, mc.player.level())) {
			ClientPacketDistributor.sendToServer(new Glock17Item.Action(Glock17Item.Action.FIRE));
			if (loaded) {
				cooldown = Glock17Item.cooldown(gun);
				kick(mc.player, gun);
			}
		}
	}

	/** Recul : ce qui doit revenir tout seul (degres), derniere visee connue, et tirs de la rafale en cours. */
	private static float backX, backY, seenX;
	private static int burst, quiet;

	/** Le tir leve l'arme de Gun.recoil degres et la pousse sur le cote, selon un motif qui se repete a chaque rafale : il s'apprend. */
	private static void kick(LocalPlayer player, ItemStack gun) {
		float up = Glock17Item.recoil(gun), side = up * (float) (Glock17Item.recoilSide(gun) * (0.8 * Math.sin(burst * 0.7 + 0.5) + 0.4 * (player.getRandom().nextFloat() - 0.5))), back = (float) Gun.of(gun).data.recoilBack;
		player.setXRot(Mth.clamp(player.getXRot() - up, -90, 90));
		player.setYRot(player.getYRot() + side);
		backX += up * back;
		backY -= side * back;
		seenX = player.getXRot();
		burst++;
		GunMotion.shot(gun, up);
		quiet = 0;
	}

	/** Entre deux rafales, la visee redescend. Ce que le joueur a deja corrige a la souris est deduit. */
	private static void settle(LocalPlayer player, ItemStack gun) {
		if (gun == null) {
			backX = backY = burst = 0;
			return;
		}
		backX = Math.max(0, backX - Math.max(0, player.getXRot() - seenX));
		if (++quiet > Glock17Item.cooldown(gun) + 1) {
			burst = 0;
			if (backX > 0.01f || Math.abs(backY) > 0.01f) {
				player.setXRot(Mth.clamp(player.getXRot() + backX * 0.3f, -90, 90));
				player.setYRot(player.getYRot() + backY * 0.3f);
				backX *= 0.7f;
				backY *= 0.7f;
			}
		}
		seenX = player.getXRot();
	}

	/** Le clic gauche ne casse pas de bloc avec l'arme en main. */
	@SubscribeEvent
	public static void onClick(InputEvent.InteractionKeyMappingTriggered event) {
		if (event.isAttack() && gun(Minecraft.getInstance().player) != null) {
			event.setSwingHand(false);
			event.setCanceled(true);
		}
	}

	/** Souris ralentie dans la lunette. */
	@SubscribeEvent
	public static void onTurn(CalculatePlayerTurnEvent event) {
		if (scoped(gun(Minecraft.getInstance().player), 1))
			event.setMouseSensitivity(event.getMouseSensitivity() * 0.35);
	}

	@SubscribeEvent
	public static void onFov(ComputeFovModifierEvent event) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (event.getPlayer() == player && gun(player) != null)
			event.setNewFovModifier(event.getNewFovModifier() * Mth.lerp(aim, 1, zoom(gun(player))));
	}

	@SubscribeEvent
	public static void onGui(RenderGuiLayerEvent.Pre event) {
		Minecraft mc = Minecraft.getInstance();
		ItemStack gun = gun(mc.player);
		if (gun == null)
			return;
		if (event.getName().equals(VanillaGuiLayers.CROSSHAIR)) {
			if (mc.options.getCameraType().isFirstPerson())
				event.setCanceled(true); // GunHud dessine le sien
			if (mc.options.getCameraType().isFirstPerson() && scoped(gun, event.getPartialTick().getGameTimeDeltaPartialTick(false))) {
				int w = event.getGuiGraphics().guiWidth(), h = event.getGuiGraphics().guiHeight(), x = (w - h) / 2;
				event.getGuiGraphics().blit(RenderPipelines.GUI_TEXTURED, SCOPE, x, 0, 0, 0, h, h, h, h);
				event.getGuiGraphics().fill(0, 0, x, h, 0xFF000000);
				event.getGuiGraphics().fill(x + h, 0, w, h, 0xFF000000);
			}
			if (!mc.player.isSpectator() && !(mc.player.getVehicle() instanceof net.mcreator.uranium.UraniumVehicles.Vehicle v && v.gunner() == mc.player))
				GunHud.center(event.getGuiGraphics(), mc.player, gun, aim(event.getPartialTick().getGameTimeDeltaPartialTick(false)), mc.screen instanceof GunMenu, event.getPartialTick().getGameTimeDeltaPartialTick(false));
		} else if (event.getName().equals(VanillaGuiLayers.HOTBAR) && !mc.player.isSpectator()) {
			if (!(mc.screen instanceof GunMenu))
				GunHud.panel(event.getGuiGraphics(), mc.player, gun);
		}
	}

	/** Le tir secoue un peu la tete. */
	@SubscribeEvent
	public static void onCamera(ViewportEvent.ComputeCameraAngles event) {
		if (gun(Minecraft.getInstance().player) != null && Minecraft.getInstance().options.getCameraType().isFirstPerson())
			event.setRoll(event.getRoll() + GunMotion.roll() * (float) (double) Minecraft.getInstance().options.screenEffectScale().get());
	}
}
