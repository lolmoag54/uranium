package net.mcreator.uranium.client.renderer.item;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.joml.Vector3fc;

import com.google.gson.Gson;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.mcreator.uranium.client.Glock17Client;
import net.mcreator.uranium.client.GunMenu;
import net.mcreator.uranium.client.MeshFile;
import net.mcreator.uranium.client.model.Modelglock17;
import net.mcreator.uranium.client.model.animations.glock17Animation;
import net.mcreator.uranium.item.Glock17Item;
import net.mcreator.uranium.item.Gun;
import net.mcreator.uranium.item.GunContent.Attachment;
import net.mcreator.uranium.item.GunContent.Category;
import net.mcreator.uranium.item.GunContent.Skin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.AnimationChannel;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

/**
 * Rendu des armes a feu. Code personnalise verrouille.
 *
 * L'arme affichee est un maillage a facettes (client/MeshFile, tools/atelier/armes.js). Squelette et animations : Modelglock17 et glock17Animation pour le Glock,
 * le fichier gun_meshes/<arme>.json pour les autres.
 * Taille et position a l'ecran : bloc « display » de assets/uranium/models/item/<arme>.json.
 * En premiere personne, les vrais bras du joueur (son skin) suivent les os « arm_right » et « arm_left » des animations.
 * Les bras en cubes du modele Blockbench ne servent que de reperes : ils ne sont jamais affiches en jeu.
 */
@EventBusSubscriber(Dist.CLIENT)
public class Glock17ItemRenderer implements SpecialModelRenderer<ItemStack> {
	private static final Identifier ID = Identifier.fromNamespaceAndPath("uranium", "glock17");
	private static final int FULL_BRIGHT = 0xF000F0;
	/** Charge au premier affichage, puis relu apres un rechargement des ressources. */
	private static final Map<Gun, Data> DATA = new EnumMap<>(Gun.class);
	/** Decalage (en blocs, avant l'echelle 0,55 du bloc « display ») qui amene au centre de l'ecran un point de visee a la hauteur 0 de Blockbench. A recalculer si « display » change. */
	private static final float AIM_X = -0.2795f, AIM_Y = 0.2339f;
	/** Tenue a la hanche : lacet, tangage, roulis (degres), puis x, y, z (blocs) ; chaque paire a droite s'ajoute pour une crosse longue. */
	public static final float[] HIP = {9, 11, 3, 3, 0.17f, 0.22f, -0.15f, -0.14f, 0, 0.10f};
	private static final Identifier FLASH = Identifier.fromNamespaceAndPath("uranium", "textures/entities/muzzle_flash.png");
	/** Menu des accessoires : milieu de l'arme, puis position de ce point devant la camera (en blocs, compte tenu du bloc « display »). */
	private static final float MID_X = 0.5f, MID_Y = 0.40625f, MENU_X = 0.2205f, MENU_Y = 0.75f;
	/** Largeur du bras repere (5,5) / largeur d'un bras de joueur (4). */
	private static final float ARM_SCALE = 5.5f / 4;

	/**
	 * Placement propre a chaque arme, en unites Blockbench ou en blocs. sightY : hauteur des organes de visee ; mountY, mountZ : place des optiques (dessinees avec le dessus du rail a y = 3) ;
	 * aimZ : rapprochement pendant la visee ; midZ, menuZ : milieu de l'arme et distance dans le menu ; armLength : allongement du bras gauche ; back : bout de la crosse.
	 */
	private record View(String id, float sightY, float mountY, float mountZ, float aimZ, float midZ, float menuZ, float armLength, float back) {
		/** Le bloc « view » de la fiche, calcule sur le maillage par tools/atelier/armes.js. */
		static View of(Gun gun) {
			var d = gun.data;
			return new View(gun.item(), (float) d.num("view", "sight_y", 6), (float) d.num("view", "mount_y", 2), (float) d.num("view", "mount_z", -4.5), (float) d.num("view", "aim_z", 0.2), (float) d.num("view", "mid_z", 0), (float) d.num("view", "menu_z", -2.2), (float) d.num("view", "arm", 2.5), (float) d.num("view", "back", 20));
		}
	}

	/** gun_meshes/<arme>.mesh (faces) et gun_meshes/<arme>.json (os et animations ; « rig » : ceux d'une autre arme). */
	private record Data(Map<String, float[]> meshes, Map<String, float[]> bones, Map<String, Anim> animations) {
	}

	private record Rig(Map<String, float[]> bones, Map<String, Anim> animations, String rig) {
	}

	/** bones : os -> « rotation » ou « position » -> cles « temps x y z lissage ». */
	private record Anim(float length, Map<String, Map<String, float[][]>> bones) {
		AnimationDefinition definition() {
			AnimationDefinition.Builder builder = AnimationDefinition.Builder.withLength(length);
			bones.forEach((bone, channels) -> channels.forEach((channel, keys) -> {
				boolean rotation = channel.equals("rotation");
				builder.addAnimation(bone, new AnimationChannel(rotation ? AnimationChannel.Targets.ROTATION : AnimationChannel.Targets.POSITION,
						Arrays.stream(keys).map(k -> new Keyframe(k[0], rotation ? KeyframeAnimations.degreeVec(k[1], k[2], k[3]) : KeyframeAnimations.posVec(k[1], k[2], k[3]),
								k[4] == 1 ? AnimationChannel.Interpolations.CATMULLROM : AnimationChannel.Interpolations.LINEAR)).toArray(Keyframe[]::new)));
			}));
			return builder.build();
		}
	}

	/** Points de montage des accessoires, par arme : « muzzle », « grip », « stock », « module » (gun_meshes/mounts.json, calcules par tools/atelier/guns.js). */
	private static Map<String, Map<String, float[]>> mounts;
	private static Map<String, float[]> parts;

	private static <T> T read(String name, java.lang.reflect.Type type) {
		try (Reader reader = Minecraft.getInstance().getResourceManager().openAsReader(Identifier.fromNamespaceAndPath("uranium", "gun_meshes/" + name + ".json"))) {
			return new Gson().fromJson(reader, type);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private float[] mount(String point) {
		if (mounts == null)
			mounts = read("mounts", new com.google.gson.reflect.TypeToken<Map<String, Map<String, float[]>>>() {
			}.getType());
		return mounts.getOrDefault(view.id, Map.of()).get(point);
	}

	/** Accessoire fabrique par tools/atelier : dessine au point de montage, avec ses parties lumineuses. */
	private void part(String name, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, ModelPart bone, float[] at) {
		if (at == null)
			return;
		if (parts == null)
			parts = MeshFile.read("gun_meshes/parts");
		poseStack.pushPose();
		model.glock17.translateAndRotate(poseStack);
		bone.translateAndRotate(poseStack);
		poseStack.translate(at[0], at[1], at[2]);
		MeshFile.draw(parts.get(name), RenderTypes.entityCutout(TEXTURE), poseStack, collector, light, overlay, -1);
		MeshFile.draw(parts.get(name + "_glow"), RenderTypes.entityTranslucentEmissive(TEXTURE), poseStack, collector, FULL_BRIGHT, overlay, -1);
		poseStack.popPose();
	}

	private long flashShot, flashAt;

	private static long tagTime(ItemStack gun) {
		return Glock17Item.data(gun).getLongOr("gunStart", 0);
	}

	/** Flash de bouche : une etoile face au tireur et deux flammes croisees, a la bouche du canon ou de l'accessoire. Presque rien avec un silencieux. */
	private void flash(PoseStack poseStack, SubmitNodeCollector collector, int overlay, Attachment muzzle, float longer, long seed) {
		float[] at = mount("muzzle");
		boolean quiet = muzzle != null && muzzle.noise < 0.5;
		float size = (float) gun.data.flash * (quiet ? 0.25f : muzzle == Attachment.BRAKE ? 1.25f : 1) * 0.34f;
		if (at == null || size <= 0)
			return;
		int color = 0xFF000000 | gun.data.flashColor;
		float turn = (seed * 47 % 90), z = at[2] - longer - (muzzle == null ? 0.02f : muzzle == Attachment.BRAKE || muzzle == Attachment.COMPENSATOR ? 0.3f : muzzle == Attachment.RIFLE_SILENCER ? 0.95f : 0.6f), l = size * 2.4f, w = size * 0.55f;
		poseStack.pushPose();
		model.glock17.translateAndRotate(poseStack);
		model.barrel.translateAndRotate(poseStack);
		poseStack.translate(at[0], at[1], z);
		poseStack.mulPose(Axis.ZP.rotationDegrees(turn));
		collector.submitCustomGeometry(poseStack, RenderTypes.entityTranslucentEmissive(FLASH), (pose, buffer) -> {
			float[][] q = {{-size, -size, -0.02f, 0, 0}, {size, -size, -0.02f, 0.5f, 0}, {size, size, -0.02f, 0.5f, 1}, {-size, size, -0.02f, 0, 1}, // etoile : moitie gauche de l'image
					{0, -w, 0, 0.5f, 0}, {0, -w, -l, 1, 0}, {0, w, -l, 1, 1}, {0, w, 0, 0.5f, 1}, {-w, 0, 0, 0.5f, 0}, {-w, 0, -l, 1, 0}, {w, 0, -l, 1, 1}, {w, 0, 0, 0.5f, 1}}; // flammes : moitie droite
			for (int i = 0; i < q.length; i += 4)
				for (int side = 0; side < 2; side++)
					for (int j = 0; j < 4; j++) {
						float[] v = q[i + (side == 0 ? j : 3 - j)];
						buffer.addVertex(pose, v[0], v[1], v[2]).setColor(color).setUv(v[3], v[4]).setOverlay(overlay).setLight(FULL_BRIGHT).setNormal(pose, 0, 0, 1);
					}
		});
		poseStack.popPose();
	}

	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("uranium", "textures/entities/armes.png");

	/** Inspection : cles « avancement, x y z (blocs), rotation x y z (degres) » autour du milieu de l'arme, une suite par famille. */
	private static final float[][] LOOK_PISTOL = {{0, 0, 0, 0, 0, 0, 0}, {.16f, -.10f, .10f, .05f, 8, 38, 12}, {.40f, -.12f, .12f, .05f, 4, 44, -22}, {.52f, -.06f, .16f, .02f, -26, 6, -8}, {.62f, .02f, .12f, .05f, 6, -34, 30}, {.84f, .02f, .10f, .05f, 2, -38, 44}, {1, 0, 0, 0, 0, 0, 0}},
			LOOK_RIFLE = {{0, 0, 0, 0, 0, 0, 0}, {.18f, -.22f, .16f, -.10f, 10, 34, 14}, {.42f, -.24f, .18f, -.10f, 6, 40, 30}, {.60f, .05f, .16f, -.05f, 12, -20, -34}, {.82f, .06f, .14f, -.05f, 6, -24, -46}, {1, 0, 0, 0, 0, 0, 0}},
			LOOK_HEAVY = {{0, 0, 0, 0, 0, 0, 0}, {.22f, -.18f, .20f, -.12f, 16, 24, 8}, {.50f, -.20f, .22f, -.12f, 12, 28, 20}, {.72f, .04f, .16f, -.06f, 4, -14, -16}, {.86f, .02f, .02f, 0, -5, -4, -4}, {1, 0, 0, 0, 0, 0, 0}},
			LOOK_ENERGY = {{0, 0, 0, 0, 0, 0, 0}, {.20f, -.20f, .18f, -.10f, 26, 30, 0}, {.38f, -.20f, .20f, -.10f, 30, 34, 0}, {.56f, 0, .22f, -.10f, -18, 0, 0}, {.80f, .04f, .18f, -.06f, 8, -26, -30}, {1, 0, 0, 0, 0, 0, 0}};

	private void inspect(PoseStack poseStack, float t, float hold) {
		if (hold <= 0)
			return;
		float[][] keys = switch (gun.style()) {
			case "pistol" -> LOOK_PISTOL;
			case "energy" -> LOOK_ENERGY;
			case "heavy" -> LOOK_HEAVY;
			default -> LOOK_RIFLE;
		};
		int i = 1;
		while (i < keys.length - 1 && keys[i][0] < t)
			i++;
		float[] a = keys[i - 1], b = keys[i], v = new float[7];
		float k = Math.clamp((t - a[0]) / (b[0] - a[0]), 0, 1);
		k = k * k * (3 - 2 * k);
		for (int j = 1; j < 7; j++)
			v[j] = (a[j] + (b[j] - a[j]) * k) * hold * (leftHanded && (j == 1 || j > 4) ? -1 : 1);
		poseStack.translate(MID_X + v[1], MID_Y + v[2], view.midZ + v[3]);
		poseStack.mulPose(Axis.YP.rotationDegrees(v[5]));
		poseStack.mulPose(Axis.XP.rotationDegrees(v[4]));
		poseStack.mulPose(Axis.ZP.rotationDegrees(v[6]));
		poseStack.translate(-MID_X, -MID_Y, -view.midZ);
	}

	private final Gun gun;
	private final View view;
	private final ModelPart glockRoot;
	/** Construit au premier affichage : les donnees des armes viennent des ressources, pas encore toutes pretes pendant leur chargement. */
	private AnimatedModel model;
	private final boolean firstPerson, leftHanded;

	private Glock17ItemRenderer(Gun gun, ModelPart glockRoot, ItemDisplayContext display) {
		this.gun = gun;
		this.view = View.of(gun);
		this.glockRoot = glockRoot;
		this.firstPerson = display.firstPerson();
		this.leftHanded = display == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
	}

	@SubscribeEvent
	public static void registerRenderer(RegisterSpecialModelRendererEvent event) {
		event.register(ID, Unbaked.MAP_CODEC);
	}

	@SubscribeEvent
	public static void registerExtensions(RegisterClientExtensionsEvent event) {
		IClientItemExtensions twoHands = new IClientItemExtensions() {
			@Override
			public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
				return hand == InteractionHand.MAIN_HAND ? HumanoidModel.ArmPose.CROSSBOW_HOLD : null;
			}
		};
		for (Gun gun : Gun.values())
			event.registerItem(twoHands, net.mcreator.uranium.item.GunContent.item(gun.item()));
	}

	@Override
	public void submit(ItemStack stack, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, boolean glint, int outline) {
		AnimatedModel model = model();
		GunState state = new GunState();
		Minecraft mc = Minecraft.getInstance();
		if (stack != null && mc.level != null) {
			CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
			state.animation = tag.getIntOr("gunAnim", 0);
			state.empty = gun == Gun.GLOCK17 && Glock17Item.ammo(stack) == 0;
			float ticks = mc.level.getGameTime() - tag.getLongOr("gunStart", 0) + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
			if (state.animation == Glock17Item.RELOAD || state.animation == Glock17Item.RELOAD_EMPTY)
				ticks *= (float) Glock17Item.reloadRate(stack);
			state.millis = (long) (Math.max(0, ticks) * 50);
		}
		if (firstPerson && Glock17Client.scoped(stack, mc.getDeltaTracker().getGameTimeDeltaPartialTick(false)))
			return;
		poseStack.pushPose();
		float menu = 0;
		if (firstPerson) {
			float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
			menu = Glock17Client.menu(partial);
			poseStack.translate(MID_X + menu * ((leftHanded ? 1 - MENU_X : MENU_X) - MID_X), MID_Y + menu * (MENU_Y - MID_Y), view.midZ + menu * (view.menuZ - view.midZ));
			poseStack.mulPose(Axis.XP.rotationDegrees(menu * (10 + GunMenu.pitch())));
			poseStack.mulPose(Axis.YP.rotationDegrees(menu * (78 + GunMenu.yaw())));
			poseStack.translate(-MID_X, -MID_Y, -view.midZ);
			float aim = Glock17Client.aim(partial);
			inspect(poseStack, Glock17Client.inspecting(gun, partial), Glock17Client.inspectHold(partial) * (1 - aim) * (1 - menu));
			// A la hanche : l'arme est en bas a droite, un peu de trois quarts pour montrer son flanc, et la crosse passe a cote de la camera.
			float hip = (1 - aim) * (1 - menu), side = leftHanded ? -1 : 1, away = Math.clamp((view.back - 2) / 22, 0, 1.3f);
			poseStack.translate(MID_X, MID_Y, 0.2f);
			poseStack.mulPose(Axis.YP.rotationDegrees(side * hip * (HIP[0] + HIP[1] * away)));
			poseStack.mulPose(Axis.XP.rotationDegrees(hip * HIP[2]));
			poseStack.mulPose(Axis.ZP.rotationDegrees(-side * hip * HIP[3]));
			poseStack.translate(-MID_X + side * hip * (HIP[4] + HIP[5] * away), -MID_Y + hip * (HIP[6] + HIP[7] * away), -0.2f + hip * (HIP[8] + HIP[9] * away));
			poseStack.translate(leftHanded ? -AIM_X * aim : AIM_X * aim, (AIM_Y - (stack != null && Attachment.in(stack, Category.OPTIC) instanceof Attachment sight ? (float) sight.sightY + view.mountY : view.sightY) / 16) * aim, view.aimZ * aim);
		}
		// Origine Blockbench au centre de l'item. Le modele exporte a X et Y inverses : on les remet a l'endroit (sinon l'arme est en miroir).
		poseStack.translate(0.5, 2, 0.5);
		poseStack.scale(-1, -1, 1);
		model.setupAnim(state);
		if (gun == Gun.CENTRIFUGE_MINIGUN || gun == Gun.CYCLONE_LMG)
			model.barrel.zRot = spin(state.animation == Glock17Item.FIRE && state.millis < 250);
		ItemStack gun = stack == null ? ItemStack.EMPTY : stack;
		Identifier skin = Skin.on(gun) == null ? TEXTURE : Identifier.fromNamespaceAndPath("uranium", "textures/entities/armes_" + Skin.on(gun).id + ".png");
		RenderType body = RenderTypes.entityCutout(skin), glow = RenderTypes.entityTranslucentEmissive(TEXTURE);
		boolean drum = Attachment.DRUM.on(gun), spent = this.gun.data.hideEmpty && Glock17Item.ammo(gun) == 0 && state.animation != Glock17Item.RELOAD && state.animation != Glock17Item.RELOAD_EMPTY;
		for (String name : BONES) {
			ModelPart bone = switch (name) {
				case "slide" -> model.slide;
				case "barrel" -> model.barrel;
				case "trigger" -> model.trigger;
				case "magazine" -> model.magazine;
				default -> model.frame;
			};
			if (name.equals("magazine") && (drum || spent))
				continue;
			draw(name, body, poseStack, collector, light, overlay, bone);
			draw("glow_" + name, glow, poseStack, collector, FULL_BRIGHT, overlay, bone);
		}
		if (drum)
			part("drum_magazine", poseStack, collector, light, overlay, model.magazine, ORIGIN);
		Attachment longer = Attachment.in(gun, Category.BARREL);
		float added = longer == null ? 0 : (float) longer.length / 16; // la bouche recule d'autant
		float[] muzzleAt = mount("muzzle") == null ? null : new float[]{mount("muzzle")[0], mount("muzzle")[1], mount("muzzle")[2] - added};
		if (state.animation == Glock17Item.FIRE && state.millis < 250 && tagTime(gun) != flashShot) { // premier affichage de ce tir : l'heure du serveur a deja un ou deux ticks de retard
			flashShot = tagTime(gun);
			flashAt = System.nanoTime();
		}
		if (state.animation == Glock17Item.FIRE && System.nanoTime() - flashAt < 50_000_000L)
			flash(poseStack, collector, overlay, Attachment.in(gun, Category.MUZZLE), added, tagTime(gun));
		Attachment optic = Attachment.in(gun, Category.OPTIC);
		for (Attachment a : Attachment.on(Glock17Item.data(gun)))
			switch (a) {
				case LONG_BARREL, MATCH_BARREL, HEAVY_BARREL -> part(a.id, poseStack, collector, light, overlay, model.barrel, mount("muzzle"));
				case BRAKE, COMPENSATOR, SILENCER, RIFLE_SILENCER -> part(a.id, poseStack, collector, light, overlay, model.barrel, muzzleAt);
				case MAGAZINE, EXTENDED, QUICK -> part(a.id, poseStack, collector, light, overlay, model.magazine, mount("magazine"));
				case KIT_AP, KIT_HE, KIT_INC, KIT_SUB, KIT_OP -> part(a.id, poseStack, collector, light, overlay, model.frame, mount("module") == null ? null : new float[]{-mount("module")[0], mount("module")[1], mount("module")[2]});
				case VERTICAL_GRIP, ANGLED_GRIP, LASER -> part(a.id, poseStack, collector, light, overlay, model.frame, mount("grip"));
				case SKELETON_STOCK, HEAVY_STOCK, TACTICAL_STOCK -> part(a.id, poseStack, collector, light, overlay, model.frame, mount("stock"));
				case COOLANT, ISOTOPE, OVERCLOCK -> part(a.id, poseStack, collector, light, overlay, model.frame, mount("module"));
				default -> {
				}
			}
		if (optic != null) {
			ModelPart mount = new ModelPart(List.of(), Map.of());
			mount.setPos(model.frame.x, model.frame.y - view.mountY, model.frame.z + view.mountZ);
			part(optic.id, poseStack, collector, light, overlay, mount, ORIGIN);
		}
		if (firstPerson && menu < 0.3f && mc.player != null && !mc.player.isInvisible()) {
			submitArm(mc, mc.player, poseStack, collector, light, true);
			submitArm(mc, mc.player, poseStack, collector, light, false);
		}
		poseStack.popPose();
	}

	private static final float[] ORIGIN = {0, 0, 0};
	private static float spin, spinSpeed;
	private static long spinAt;

	/** Canons de la minigun : ils prennent leur elan, puis ralentissent apres le dernier tir. */
	private static float spin(boolean firing) {
		long now = System.nanoTime();
		float dt = Math.min(0.1f, (now - spinAt) / 1e9f);
		spinAt = now;
		spinSpeed += ((firing ? 26 : 0) - spinSpeed) * Math.min(1, dt * (firing ? 9 : 2.2f));
		return spin = (spin + spinSpeed * dt) % (float) (Math.PI * 2);
	}

	private static final String[] BONES = {"frame", "slide", "barrel", "trigger", "magazine"};

	/** Dessine un objet du maillage, attache a un os du modele anime. */
	private void draw(String name, RenderType type, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, ModelPart bone) {
		float[] v = data(gun).meshes.get(name);
		if (v == null)
			return;
		poseStack.pushPose();
		model.glock17.translateAndRotate(poseStack);
		bone.translateAndRotate(poseStack);
		MeshFile.draw(v, type, poseStack, collector, light, overlay, -1);
		poseStack.popPose();
	}

	private static Data data(Gun gun) {
		Data data = DATA.get(gun);
		if (data == null) {
			Map<String, float[]> meshes = MeshFile.read("gun_meshes/" + gun.item());
			if (gun == Gun.GLOCK17) {
				data = new Data(meshes, Map.of(), Map.of());
			} else {
				Rig rig = read(gun.item(), Rig.class);
				data = new Data(meshes, rig.bones, rig.animations != null ? rig.animations : ((Rig) read(rig.rig, Rig.class)).animations);
			}
			DATA.put(gun, data);
		}
		return data;
	}

	private AnimatedModel model() {
		if (model == null) {
			if (gun == Gun.GLOCK17) {
				model = new AnimatedModel(glockRoot, glock17Animation.fire, glock17Animation.reload, glock17Animation.reload_empty);
			} else {
				Data data = data(gun);
				MeshDefinition mesh = new MeshDefinition();
				PartDefinition root = mesh.getRoot().addOrReplaceChild("glock17", CubeListBuilder.create(), pose(data.bones.get("glock17")));
				data.bones.forEach((name, bone) -> {
					if (!name.equals("glock17"))
						root.addOrReplaceChild(name, CubeListBuilder.create(), pose(bone));
				});
				Map<String, Anim> a = data.animations;
				model = new AnimatedModel(LayerDefinition.create(mesh, 16, 16).bakeRoot(), a.get(gun.data.text("animations", "fire", "fire")).definition(), a.get(gun.data.text("animations", "reload", "reload")).definition(), a.get(gun.data.text("animations", "reload_empty", "reload_empty")).definition());
			}
		}
		return model;
	}

	private static PartPose pose(float[] bone) {
		return PartPose.offsetAndRotation(bone[0], bone[1], bone[2], bone[3], bone[4], bone[5]);
	}

	/** Place le bras du joueur sur le bras repere : meme axe, bout de la main au meme endroit. */
	private void submitArm(Minecraft mc, AbstractClientPlayer player, PoseStack poseStack, SubmitNodeCollector collector, int light, boolean right) {
		AvatarRenderer<AbstractClientPlayer> renderer = mc.getEntityRenderDispatcher().getPlayerRenderer(player);
		Identifier skin = player.getSkin().body().texturePath();
		int side = right ? -1 : 1;
		poseStack.pushPose();
		model.glock17.translateAndRotate(poseStack);
		(right ? model.arm_right : model.arm_left).translateAndRotate(poseStack);
		(right ? model.armRightAxis : model.armLeftAxis).translateAndRotate(poseStack);
		poseStack.translate(0, 0, (right ? -3f : -2.7f) / 16);
		poseStack.scale(ARM_SCALE, ARM_SCALE, ARM_SCALE * (right ? 1 : view.armLength));
		poseStack.mulPose(Axis.XP.rotationDegrees(-90));
		// Annule la pose que renderHand donne au bras (epaule en +-5, 2, 0 et inclinaison de 0,1 rad) ; la main finit a y = 10.
		poseStack.translate(-side / 16f, -10 / 16f, 0);
		poseStack.mulPose(Axis.ZP.rotation(side * 0.1f));
		poseStack.translate(-side * 5 / 16f, -2 / 16f, 0);
		if (right)
			renderer.renderRightHand(poseStack, collector, light, skin, player.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE), player);
		else
			renderer.renderLeftHand(poseStack, collector, light, skin, player.isModelPartShown(PlayerModelPart.LEFT_SLEEVE), player);
		poseStack.popPose();
	}

	@Override
	public ItemStack extractArgument(ItemStack stack) {
		return stack;
	}

	@Override
	public void getExtents(Consumer<Vector3fc> output) {
		model().root().getExtentsForGui(new PoseStack(), output);
	}

	private static final class GunState extends LivingEntityRenderState {
		int animation;
		long millis;
		boolean empty;
	}

	private static final class AnimatedModel extends Modelglock17 {
		private final KeyframeAnimation fire, reload, reloadEmpty;
		/** Le Glock porte l'inclinaison des bras dans un sous-os cree par l'export Blockbench ; les autres armes, dans l'os lui-meme. */
		final ModelPart armRightAxis, armLeftAxis;

		AnimatedModel(ModelPart root, AnimationDefinition fire, AnimationDefinition reload, AnimationDefinition reloadEmpty) {
			super(root);
			this.fire = fire.bake(root);
			this.reload = reload.bake(root);
			this.reloadEmpty = reloadEmpty.bake(root);
			armRightAxis = axis(arm_right, "sleeve_right_r1");
			armLeftAxis = axis(arm_left, "sleeve_left_r1");
			arm_right.visible = arm_left.visible = false;
		}

		private static ModelPart axis(ModelPart arm, String name) {
			return arm.hasChild(name) ? arm.getChild(name) : new ModelPart(List.of(), Map.of());
		}

		@Override
		public void setupAnim(LivingEntityRenderState state) {
			resetPose();
			if (!(state instanceof GunState gun))
				return;
			switch (gun.animation) {
				case Glock17Item.FIRE -> fire.apply(gun.millis, 1);
				case Glock17Item.RELOAD -> reload.apply(gun.millis, 1);
				case Glock17Item.RELOAD_EMPTY -> reloadEmpty.apply(gun.millis, 1);
				default -> {
				}
			}
			// Glock, chargeur vide : la culasse reste en arriere apres le dernier tir (recul de 3,9 comme au debut de « reload_empty »).
			if (gun.empty && (gun.animation == 0 || gun.animation == Glock17Item.FIRE && gun.millis >= 90))
				slide.z = slide.getInitialPose().z() + 3.9f;
		}
	}

	public record Unbaked(ItemDisplayContext display, Gun gun) implements SpecialModelRenderer.Unbaked<ItemStack> {
		public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder
				.mapCodec(instance -> instance.group(ItemDisplayContext.CODEC.optionalFieldOf("display", ItemDisplayContext.NONE).forGetter(Unbaked::display),
						Codec.STRING.xmap(Gun::valueOf, Gun::name).optionalFieldOf("gun", Gun.GLOCK17).forGetter(Unbaked::gun)).apply(instance, Unbaked::new));

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public SpecialModelRenderer<ItemStack> bake(BakingContext context) {
			DATA.clear();
			mounts = null;
			parts = null;
			return new Glock17ItemRenderer(gun, context.entityModelSet().bakeLayer(Modelglock17.LAYER_LOCATION), display);
		}
	}
}
