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
import net.mcreator.uranium.client.GunMotion;
import net.mcreator.uranium.client.MeshFile;
import net.mcreator.uranium.client.model.Modelglock17;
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
import net.minecraft.util.Mth;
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
 * L'arme affichee est un maillage a facettes (client/MeshFile, tools/atelier/armes.js). Squelette et gestes : gun_meshes/<arme>.json, calcules par tools/atelier/armes_gestes.js.
 * Place a l'ecran : bloc « view » de data/uranium/guns/<arme>.json (hip_x... : place devant la camera, en blocs). Balancement, course, recul : client/GunMotion.
 * Apercu hors du jeu : tools/atelier/vue_main.js, qui refait les memes calculs.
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
	/** Place de l'os « frame » devant la camera sans aucun reglage, en blocs : bras de Minecraft (0,56 -0,52 -0,72) et bloc « display ». */
	private static final float FRAME_X = 0.15375f, FRAME_Y = -0.12625f, FRAME_Z = -1.06375f, SCALE = 0.55f;
	private static final Identifier FLASH = Identifier.fromNamespaceAndPath("uranium", "textures/entities/muzzle_flash.png");
	/** Menu des accessoires : milieu de l'arme, puis position de ce point devant la camera (en blocs, compte tenu du bloc « display »). */
	private static final float MID_X = 0.5f, MID_Y = 0.40625f, MENU_X = 0.2205f, MENU_Y = 0.75f;
	/** Largeur du bras repere (5,5) / largeur d'un bras de joueur (4). */
	private static final float ARM_SCALE = 5.5f / 4, ARM_RIGHT = 1.35f;

	/**
	 * Placement propre a chaque arme, en unites Blockbench ou en blocs. sightY : hauteur des organes de visee ; mountY, mountZ : place des optiques (dessinees avec le dessus du rail a y = 3) ;
	 * aimZ : rapprochement pendant la visee ; midZ, menuZ : milieu de l'arme et distance dans le menu ; armLength : allongement du bras gauche ; hip... : place a la hanche (blocs devant la camera, puis degres).
	 */
	private record View(String id, float sightY, float mountY, float mountZ, float aimZ, float midZ, float menuZ, float armLength, float hipX, float hipY, float hipZ, float yaw, float pitch, float roll) {
		/** Le bloc « view » de la fiche, calcule sur le maillage par tools/atelier/armes.js. */
		static View of(Gun gun) {
			var d = gun.data;
			return new View(gun.item(), (float) d.num("view", "sight_y", 6), (float) d.num("view", "mount_y", 2), (float) d.num("view", "mount_z", -4.5), (float) d.num("view", "aim_z", 0.2), (float) d.num("view", "mid_z", 0), (float) d.num("view", "menu_z", -2.2), (float) d.num("view", "arm", 2.1),
					(float) d.num("view", "hip_x", 0.19), (float) d.num("view", "hip_y", -0.215), (float) d.num("view", "hip_z", -0.72), (float) d.num("view", "hip_yaw", 0), (float) d.num("view", "hip_pitch", 0), (float) d.num("view", "hip_roll", 0));
		}
	}

	/**
	 * gun_meshes/<arme>.mesh (faces) et gun_meshes/<arme>.json (os et gestes). lock : la culasse reste ouverte de tant d'unites quand l'arme est vide ;
	 * rounds : balles dessinees dans le chargeur (absent : chargeur ferme) ; swap : seconde du rechargement ou le chargeur neuf apparait ; events : bruits des inspections, « seconde, sorte ».
	 */
	private record Data(Map<String, float[]> meshes, Rig rig) {
	}

	private record Rig(Map<String, float[]> bones, Map<String, Anim> animations, float lock, Rounds rounds, float swap, Map<String, float[][]> events) {
	}

	/** cap : balles du chargeur plein ; at : place de chaque balle dessinee, « x y z angle », celle du dessus d'abord (moins que cap : une balle dessinee en vaut plusieurs) ; lift : place de la planchette sous 0, 1, 2... balles. */
	private record Rounds(int cap, float[][] at, float[][] lift) {
	}

	/** Les inspections d'une arme : l'une ou l'autre, au hasard. */
	private static final String[] INSPECT = {"inspect", "inspect2", "inspect3"};

	/** Nombre d'inspections differentes de cette arme. */
	public static int inspections(Gun gun) {
		return (int) Arrays.stream(INSPECT).filter(data(gun).rig.animations::containsKey).count();
	}

	/** Duree d'une inspection, en secondes. */
	public static float inspectLength(Gun gun, int variant) {
		return data(gun).rig.animations.get(INSPECT[variant]).length;
	}

	/** Bruits d'une inspection : « seconde, sorte » (0 chargeur sorti, 1 remis, 2 culasse tiree, 3 relachee, 4 cliquetis). */
	public static float[][] inspectEvents(Gun gun, int variant) {
		Map<String, float[][]> events = data(gun).rig.events;
		return events == null ? new float[0][] : events.getOrDefault(INSPECT[variant], new float[0][]);
	}

	/** Depart et arrivee doux : lissage 2. */
	private static final AnimationChannel.Interpolation SMOOTH = (vector, alpha, keys, prev, next, scale) -> AnimationChannel.Interpolations.LINEAR.apply(vector, alpha * alpha * (3 - 2 * alpha), keys, prev, next, scale);

	/** bones : os -> « rotation » ou « position » -> cles « temps x y z lissage ». */
	private record Anim(float length, Map<String, Map<String, float[][]>> bones) {
		AnimationDefinition definition() {
			AnimationDefinition.Builder builder = AnimationDefinition.Builder.withLength(length);
			bones.forEach((bone, channels) -> channels.forEach((channel, keys) -> {
				boolean rotation = channel.equals("rotation");
				builder.addAnimation(bone, new AnimationChannel(rotation ? AnimationChannel.Targets.ROTATION : AnimationChannel.Targets.POSITION,
						Arrays.stream(keys).map(k -> new Keyframe(k[0], rotation ? KeyframeAnimations.degreeVec(k[1], k[2], k[3]) : KeyframeAnimations.posVec(k[1], k[2], k[3]),
								k[4] == 2 ? SMOOTH : k[4] == 1 ? AnimationChannel.Interpolations.CATMULLROM : AnimationChannel.Interpolations.LINEAR)).toArray(Keyframe[]::new)));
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
		MeshFile.draw(parts.get(name), RenderTypes.entityCutout(texture), poseStack, collector, light, overlay, -1);
		MeshFile.draw(parts.get(name + "_glow"), RenderTypes.entityTranslucentEmissive(texture), poseStack, collector, FULL_BRIGHT, overlay, -1);
		poseStack.popPose();
	}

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

	/** Image des matieres : « view.texture » de la fiche (armes, ou armes_fines pour les armes refaites). Meme plan pour toutes : les accessoires prennent celle de l'arme. */
	private final String look;
	private final Identifier texture;

	private final Gun gun;
	private final View view;
	/** Construit au premier affichage : les donnees des armes viennent des ressources, pas encore toutes pretes pendant leur chargement. */
	private AnimatedModel model;
	private final boolean firstPerson, leftHanded;

	private Glock17ItemRenderer(Gun gun, ItemDisplayContext display) {
		this.gun = gun;
		this.view = View.of(gun);
		this.look = gun.data.text("view", "texture", "armes");
		this.texture = Identifier.fromNamespaceAndPath("uranium", "textures/entities/" + look + ".png");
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
			state.empty = data(gun).rig.lock > 0 && Glock17Item.ammo(stack) == 0;
			float ticks = mc.level.getGameTime() - tag.getLongOr("gunStart", 0) + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
			if (state.animation == Glock17Item.RELOAD || state.animation == Glock17Item.RELOAD_EMPTY)
				ticks *= (float) Glock17Item.reloadRate(stack);
			state.millis = (long) (Math.max(0, ticks) * 50);
		}
		float partialTick = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		if (firstPerson && stack != null && mc.player != null) {
			GunMotion.frame(mc.player, gun, partialTick);
			long shot = GunMotion.sinceShot(state.animation, tagTime(stack));
			if (shot >= 0) { // le tir se voit des le clic, sans attendre le serveur
				state.animation = Glock17Item.FIRE;
				state.millis = shot;
			} else if (state.animation == Glock17Item.FIRE)
				state.animation = 0;
			state.draw = GunMotion.sinceDraw();
			state.inspect = Glock17Client.inspecting(partialTick);
			state.variant = Glock17Client.variant();
			state.hold = Glock17Client.inspectHold(partialTick);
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
			state.hold *= (1 - aim) * (1 - menu);
			// A la hanche, l'arme est decalee en bas a droite mais presque parallele au regard : le canon fuit vers le viseur.
			float hip = (1 - aim) * (1 - menu), side = leftHanded ? -1 : 1;
			poseStack.translate((side * hip * (view.hipX - FRAME_X) + (leftHanded ? 2 * hip * view.hipX * GunMotion.cross() : 0)) / SCALE, hip * (view.hipY - FRAME_Y) / SCALE, hip * (view.hipZ - FRAME_Z) / SCALE);
			poseStack.translate(leftHanded ? -AIM_X * aim : AIM_X * aim, (AIM_Y - (stack != null && Attachment.in(stack, Category.OPTIC) instanceof Attachment sight ? (float) sight.sightY + view.mountY : view.sightY) / 16) * aim, view.aimZ * aim);
			poseStack.translate(0.5f, 0.5f, 0.5f);
			GunMotion.apply(poseStack, aim, menu, side, gun.sidearm());
			poseStack.mulPose(Axis.YP.rotationDegrees(side * hip * view.yaw));
			poseStack.mulPose(Axis.XP.rotationDegrees(hip * view.pitch));
			poseStack.mulPose(Axis.ZP.rotationDegrees(-side * hip * view.roll));
			poseStack.translate(-0.5f, -0.5f, -0.5f);
		}
		// Origine Blockbench au centre de l'item. Le modele exporte a X et Y inverses : on les remet a l'endroit (sinon l'arme est en miroir).
		poseStack.translate(0.5, 2, 0.5);
		poseStack.scale(-1, -1, 1);
		model.setupAnim(state);
		if (!firstPerson) // vue de l'exterieur : l'arme reste dans les mains, seules ses pieces bougent
			model.glock17.resetPose();
		if (gun == Gun.CENTRIFUGE_MINIGUN || gun == Gun.CYCLONE_LMG)
			model.barrel.zRot = spin(state.animation == Glock17Item.FIRE && state.millis < 250);
		ItemStack gun = stack == null ? ItemStack.EMPTY : stack;
		Identifier skin = Skin.on(gun) == null ? texture : Identifier.fromNamespaceAndPath("uranium", "textures/entities/" + look + "_" + Skin.on(gun).id + ".png");
		RenderType body = RenderTypes.entityCutout(skin), glow = RenderTypes.entityTranslucentEmissive(texture);
		boolean drum = Attachment.DRUM.on(gun), spent = this.gun.data.hideEmpty && Glock17Item.ammo(gun) == 0 && state.animation != Glock17Item.RELOAD && state.animation != Glock17Item.RELOAD_EMPTY;
		for (String name : BONES) {
			ModelPart bone = switch (name) {
				case "cover" -> model.cover;
				case "slide" -> model.slide;
				case "barrel" -> model.barrel;
				case "trigger" -> model.trigger;
				case "magazine" -> model.magazine;
				default -> model.frame;
			};
			if (bone == null || name.equals("magazine") && (drum || spent))
				continue;
			draw(name, body, poseStack, collector, light, overlay, bone);
			draw("glow_" + name, glow, poseStack, collector, FULL_BRIGHT, overlay, bone);
		}
		if (!drum && !spent && stack != null)
			rounds(gun, state, mc.player, poseStack, collector, light, overlay);
		if (drum)
			part("drum_magazine", poseStack, collector, light, overlay, model.magazine, ORIGIN);
		Attachment longer = Attachment.in(gun, Category.BARREL);
		float added = longer == null ? 0 : (float) longer.length / 16; // la bouche recule d'autant
		float[] muzzleAt = mount("muzzle") == null ? null : new float[]{mount("muzzle")[0], mount("muzzle")[1], mount("muzzle")[2] - added};
		if (state.animation == Glock17Item.FIRE && state.millis < 65)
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
			ModelPart on = model.cover == null ? model.frame : model.cover; // mitrailleuse : l'optique suit le couvercle
			PartPose at = on.getInitialPose();
			part(optic.id, poseStack, collector, light, overlay, on, new float[]{(model.frame.x - at.x()) / 16, (model.frame.y - view.mountY - at.y()) / 16, (model.frame.z + view.mountZ - at.z()) / 16});
		}
		if (firstPerson && menu < 0.3f && mc.player != null && !mc.player.isInvisible()) {
			submitArm(mc, mc.player, poseStack, collector, light, true);
			submitArm(mc, mc.player, poseStack, collector, light, false);
		}
		poseStack.popPose();
	}

	/** Les balles du chargeur, une par une : autant qu'il en reste, celle du dessus d'abord, la pointe a la couleur de la munition. Pendant un rechargement, le chargeur neuf arrive deja garni. */
	private void rounds(ItemStack stack, GunState state, net.minecraft.world.entity.player.Player player, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay) {
		Data data = data(gun);
		Rounds r = data.rig.rounds;
		if (r == null)
			return;
		int capacity = Math.max(1, Glock17Item.capacity(stack)), ammo = Glock17Item.ammo(stack);
		if (firstPerson && player != null && data.rig.swap > 0 && (state.animation == Glock17Item.RELOAD || state.animation == Glock17Item.RELOAD_EMPTY) && state.millis > data.rig.swap * 1000)
			ammo = player.hasInfiniteMaterials() ? capacity : Math.min(capacity, ammo + Glock17Item.reserve(player, stack));
		int seen = Math.min(r.at.length, r.at.length == capacity ? ammo : Mth.ceil((float) ammo * r.at.length / capacity));
		RenderType type = RenderTypes.entityCutout(texture);
		poseStack.pushPose();
		model.glock17.translateAndRotate(poseStack);
		model.magazine.translateAndRotate(poseStack);
		MeshFile.copies(data.meshes.get("rounds"), r.at, 0, seen, type, poseStack, collector, light, overlay, -1);
		MeshFile.copies(data.meshes.get("rounds_tip"), r.at, 0, seen, type, poseStack, collector, light, overlay, 0xFF000000 | Glock17Item.round(stack).color);
		if (r.lift != null)
			MeshFile.copies(data.meshes.get("rounds_lift"), r.lift, seen, seen + 1, type, poseStack, collector, light, overlay, -1);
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

	private static final String[] BONES = {"frame", "slide", "barrel", "trigger", "magazine", "cover"};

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
			Rig rig = read(gun.item(), Rig.class);
			data = new Data(meshes, rig);
			DATA.put(gun, data);
		}
		return data;
	}

	private AnimatedModel model() {
		if (model == null) {
			Data data = data(gun);
			MeshDefinition mesh = new MeshDefinition();
			PartDefinition root = mesh.getRoot().addOrReplaceChild("glock17", CubeListBuilder.create(), pose(data.rig.bones.get("glock17")));
			data.rig.bones.forEach((name, bone) -> {
				if (!name.equals("glock17"))
					root.addOrReplaceChild(name, CubeListBuilder.create(), pose(bone));
			});
			Map<String, Anim> a = data.rig.animations;
			model = new AnimatedModel(LayerDefinition.create(mesh, 16, 16).bakeRoot(), data.rig.lock, a.get(gun.data.text("animations", "fire", "fire")), a.get(gun.data.text("animations", "reload", "reload")), a.get(gun.data.text("animations", "reload_empty", "reload_empty")), Arrays.stream(INSPECT).map(a::get).filter(java.util.Objects::nonNull).toList(), a.get("draw"));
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
		poseStack.translate(0, 0, (right ? -3f : -2.7f) / 16);
		poseStack.scale(ARM_SCALE, ARM_SCALE, ARM_SCALE * (right ? ARM_RIGHT : view.armLength));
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
		/** Millisecondes depuis la sortie de l'arme (-1 : deja en main) ; inspection : secondes ecoulees, amplitude et variante. */
		long draw = -1;
		int variant;
		float inspect, hold;
	}

	private static final class AnimatedModel extends Modelglock17 {
		private final KeyframeAnimation fire, reload, reloadEmpty, draw;
		private final List<KeyframeAnimation> inspect;
		private final float lock;
		/** Couvercle d'alimentation, ou null : seules les mitrailleuses a bande en ont un. */
		final ModelPart cover;

		AnimatedModel(ModelPart root, float lock, Anim fire, Anim reload, Anim reloadEmpty, List<Anim> inspect, Anim draw) {
			super(root);
			this.lock = lock;
			this.fire = fire.definition().bake(root);
			this.reload = reload.definition().bake(root);
			this.reloadEmpty = reloadEmpty.definition().bake(root);
			this.inspect = inspect.stream().map(a -> a.definition().bake(root)).toList();
			this.draw = draw.definition().bake(root);
			cover = glock17.hasChild("cover") ? glock17.getChild("cover") : null;
			arm_right.visible = arm_left.visible = false;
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
			if (gun.hold > 0)
				inspect.get(Math.min(gun.variant, inspect.size() - 1)).apply((long) (gun.inspect * 1000), gun.hold);
			if (gun.draw >= 0 && gun.animation != Glock17Item.FIRE)
				draw.apply(gun.draw, 1);
			// Chargeur vide : la culasse reste en arriere apres le dernier tir, comme au debut de « reload_empty ».
			if (gun.empty && (gun.animation == 0 || gun.animation == Glock17Item.FIRE && gun.millis >= 45))
				slide.z = slide.getInitialPose().z() + lock;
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
			return new Glock17ItemRenderer(gun, display);
		}
	}
}
