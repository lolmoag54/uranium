package net.mcreator.uranium.client.renderer.item;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.Map;
import java.util.function.Consumer;

import org.joml.Vector3fc;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.mcreator.uranium.client.Glock17Client;
import net.mcreator.uranium.client.GunMenu;
import net.mcreator.uranium.client.model.Modelglock17;
import net.mcreator.uranium.client.model.animations.glock17Animation;
import net.mcreator.uranium.init.UraniumModItems;
import net.mcreator.uranium.item.Glock17Item;
import net.mcreator.uranium.item.GunContent.Attachment;

import net.minecraft.client.Minecraft;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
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
 * Rendu du Glock 17. Code personnalise verrouille.
 *
 * L'arme affichee est le maillage detaille de Blockbench ; Modelglock17 (en cubes) ne sert plus que de squelette aux animations.
 * Taille et position a l'ecran : bloc « display » de assets/uranium/models/item/glock17.json.
 * En premiere personne, les vrais bras du joueur (son skin) suivent les os « arm_right » et « arm_left » des animations.
 * Les bras en cubes du modele Blockbench ne servent que de reperes : ils ne sont jamais affiches en jeu.
 */
@EventBusSubscriber(Dist.CLIENT)
public class Glock17ItemRenderer implements SpecialModelRenderer<ItemStack> {
	private static final Identifier ID = Identifier.fromNamespaceAndPath("uranium", "glock17");
	private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("uranium", "textures/entities/glock17_hd.png");
	private static final Identifier ATTACHMENTS = Identifier.fromNamespaceAndPath("uranium", "textures/entities/gun_attachments.png");
	private static final Identifier MESH = Identifier.fromNamespaceAndPath("uranium", "gun_meshes/glock17.json");
	private static final int FULL_BRIGHT = 0xF000F0;
	/** Charge au premier affichage, puis relu apres un rechargement des ressources. */
	private static Map<String, float[]> meshes;
	/** Decalage (en blocs, avant l'echelle 0,55 du bloc « display ») qui amene les organes de visee au centre de l'ecran. A recalculer si « display » change. */
	private static final float AIM_X = -0.2795f, AIM_Y = 0.0420f, AIM_Z = 0.1f;
	/** Hauteur du point rouge au-dessus des organes de visee d'origine, en blocs. */
	private static final float SIGHT_RISE = 1.23f / 16;
	/** Menu des accessoires : milieu de l'arme, puis position de ce point devant la camera (en blocs, compte tenu du bloc « display »). */
	private static final float MID_X = 0.5f, MID_Y = 0.40625f, MID_Z = 0.4375f, MENU_X = 0.2205f, MENU_Y = 0.75f, MENU_Z = 0.08f;
	/** Largeur du bras repere (5,5) / largeur d'un bras de joueur (4). */
	private static final float ARM_SCALE = 5.5f / 4;

	private final AnimatedModel model;
	private final boolean firstPerson, leftHanded;

	private Glock17ItemRenderer(AnimatedModel model, ItemDisplayContext display) {
		this.model = model;
		this.firstPerson = display.firstPerson();
		this.leftHanded = display == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
	}

	@SubscribeEvent
	public static void registerRenderer(RegisterSpecialModelRendererEvent event) {
		event.register(ID, Unbaked.MAP_CODEC);
	}

	@SubscribeEvent
	public static void registerExtensions(RegisterClientExtensionsEvent event) {
		event.registerItem(new IClientItemExtensions() {
			@Override
			public HumanoidModel.ArmPose getArmPose(LivingEntity entity, InteractionHand hand, ItemStack stack) {
				return hand == InteractionHand.MAIN_HAND ? HumanoidModel.ArmPose.CROSSBOW_HOLD : null;
			}
		}, UraniumModItems.GLOCK17.get());
	}

	@Override
	public void submit(ItemStack stack, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, boolean glint, int outline) {
		GunState state = new GunState();
		Minecraft mc = Minecraft.getInstance();
		if (stack != null && mc.level != null) {
			CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
			state.animation = tag.getIntOr("gunAnim", 0);
			state.empty = Glock17Item.ammo(stack) == 0;
			float ticks = mc.level.getGameTime() - tag.getLongOr("gunStart", 0) + mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
			state.millis = (long) (Math.max(0, ticks) * 50);
		}
		poseStack.pushPose();
		float menu = 0;
		if (firstPerson) {
			float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
			menu = Glock17Client.menu(partial);
			poseStack.translate(MID_X + menu * ((leftHanded ? 1 - MENU_X : MENU_X) - MID_X), MID_Y + menu * (MENU_Y - MID_Y), MID_Z + menu * (MENU_Z - MID_Z));
			poseStack.mulPose(Axis.XP.rotationDegrees(menu * (10 + GunMenu.pitch())));
			poseStack.mulPose(Axis.YP.rotationDegrees(menu * (78 + GunMenu.yaw())));
			poseStack.translate(-MID_X, -MID_Y, -MID_Z);
			float aim = Glock17Client.aim(partial);
			poseStack.translate(leftHanded ? -AIM_X * aim : AIM_X * aim, (AIM_Y - (stack != null && Attachment.SIGHT.on(stack) ? SIGHT_RISE : 0)) * aim, AIM_Z * aim);
		}
		// Origine Blockbench au centre de l'item. Le modele exporte a X et Y inverses : on les remet a l'endroit (sinon l'arme est en miroir).
		poseStack.translate(0.5, 2, 0.5);
		poseStack.scale(-1, -1, 1);
		model.setupAnim(state);
		ItemStack gun = stack == null ? ItemStack.EMPTY : stack;
		RenderType body = RenderTypes.entityCutout(TEXTURE), parts = RenderTypes.entityCutout(ATTACHMENTS);
		draw("frame", body, poseStack, collector, light, overlay, model.frame);
		draw("slide", body, poseStack, collector, light, overlay, model.slide);
		draw("barrel", body, poseStack, collector, light, overlay, model.barrel);
		draw("trigger", body, poseStack, collector, light, overlay, model.trigger);
		draw("magazine", body, poseStack, collector, light, overlay, model.magazine);
		draw("magazine_round", parts, poseStack, collector, light, overlay, model.magazine);
		if (Attachment.MAGAZINE.on(gun))
			draw("magazine_ext", parts, poseStack, collector, light, overlay, model.magazine);
		else
			draw("magazine_base", body, poseStack, collector, light, overlay, model.magazine);
		if (Attachment.SILENCER.on(gun))
			draw("silencer", parts, poseStack, collector, light, overlay, model.barrel);
		if (Attachment.SIGHT.on(gun)) {
			draw("red_dot", parts, poseStack, collector, light, overlay, model.slide);
			draw("red_dot_glass", RenderTypes.entityTranslucent(ATTACHMENTS), poseStack, collector, light, overlay, model.slide);
			draw("red_dot_light", RenderTypes.entityTranslucentEmissive(ATTACHMENTS), poseStack, collector, FULL_BRIGHT, overlay, model.slide);
		}
		if (firstPerson && menu < 0.3f && mc.player != null && !mc.player.isInvisible()) {
			submitArm(mc, mc.player, poseStack, collector, light, true);
			submitArm(mc, mc.player, poseStack, collector, light, false);
		}
		poseStack.popPose();
	}

	/** Dessine un objet du maillage detaille, attache a un os du modele anime. */
	private void draw(String name, RenderType type, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, ModelPart bone) {
		float[] v = meshes().get(name);
		poseStack.pushPose();
		model.glock17.translateAndRotate(poseStack);
		bone.translateAndRotate(poseStack);
		collector.submitCustomGeometry(poseStack, type, (pose, buffer) -> {
			for (int i = 0; i < v.length; i += 8)
				buffer.addVertex(pose, v[i], v[i + 1], v[i + 2]).setColor(-1).setUv(v[i + 3], v[i + 4]).setOverlay(overlay).setLight(light).setNormal(pose, v[i + 5], v[i + 6], v[i + 7]);
		});
		poseStack.popPose();
	}

	/** Maillage exporte de Blockbench par tools/export_gun_mesh.js : par objet, des quadrilateres de sommets « x y z u v nx ny nz ». */
	private static Map<String, float[]> meshes() {
		if (meshes == null) {
			try (Reader reader = Minecraft.getInstance().getResourceManager().openAsReader(MESH)) {
				meshes = new Gson().fromJson(reader, new TypeToken<Map<String, float[]>>() {
				}.getType());
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		}
		return meshes;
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
		poseStack.scale(ARM_SCALE, ARM_SCALE, ARM_SCALE);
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
		model.root().getExtentsForGui(new PoseStack(), output);
	}

	private static final class GunState extends LivingEntityRenderState {
		int animation;
		long millis;
		boolean empty;
	}

	private static final class AnimatedModel extends Modelglock17 {
		private final KeyframeAnimation fire, reload, reloadEmpty;
		/** Sous-os crees par l'export Blockbench : ils portent l'inclinaison des bras. */
		final ModelPart armRightAxis, armLeftAxis, magazineAxis;

		AnimatedModel(ModelPart root) {
			super(root);
			fire = glock17Animation.fire.bake(root);
			reload = glock17Animation.reload.bake(root);
			reloadEmpty = glock17Animation.reload_empty.bake(root);
			armRightAxis = arm_right.getChild("sleeve_right_r1");
			armLeftAxis = arm_left.getChild("sleeve_left_r1");
			magazineAxis = magazine.getChild("magazine_base_r1");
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
			// Chargeur vide : la culasse reste en arriere apres le dernier tir (recul de 3,9 comme au debut de « reload_empty »).
			if (gun.empty && (gun.animation == 0 || gun.animation == Glock17Item.FIRE && gun.millis >= 90))
				slide.z = slide.getInitialPose().z() + 3.9f;
		}
	}

	public record Unbaked(ItemDisplayContext display) implements SpecialModelRenderer.Unbaked<ItemStack> {
		public static final MapCodec<Unbaked> MAP_CODEC = RecordCodecBuilder
				.mapCodec(instance -> instance.group(ItemDisplayContext.CODEC.optionalFieldOf("display", ItemDisplayContext.NONE).forGetter(Unbaked::display)).apply(instance, Unbaked::new));

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public SpecialModelRenderer<ItemStack> bake(BakingContext context) {
			meshes = null;
			return new Glock17ItemRenderer(new AnimatedModel(context.entityModelSet().bakeLayer(Modelglock17.LAYER_LOCATION)), display);
		}
	}
}
