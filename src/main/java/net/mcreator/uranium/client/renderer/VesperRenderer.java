package net.mcreator.uranium.client.renderer;

import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.api.distmarker.Dist;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.util.context.ContextKey;
import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.animation.KeyframeAnimation;
import net.minecraft.client.animation.AnimationDefinition;

import net.mcreator.uranium.procedures.VesperShadeProcedure;
import net.mcreator.uranium.procedures.VesperPhaseTwoProcedure;
import net.mcreator.uranium.procedures.VesperPhaseOneProcedure;
import net.mcreator.uranium.entity.VesperEntity;
import net.mcreator.uranium.client.model.animations.*;
import net.mcreator.uranium.client.model.ModelVesper;

import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;

public class VesperRenderer extends MobRenderer<VesperEntity, LivingEntityRenderState, ModelVesper> {
	private final Identifier entityTexture = Identifier.parse("uranium:textures/entities/vesper.png");

	public VesperRenderer(EntityRendererProvider.Context context) {
		super(context, new AnimatedModel(context.bakeLayer(ModelVesper.LAYER_LOCATION)), 0.8f);
		this.addLayer(new RenderLayer<>(this) {
			final Identifier LAYER_TEXTURE = Identifier.parse("uranium:textures/entities/vesper_glow.png");
			final RenderType RENDER_TYPE = RenderTypes.eyes(LAYER_TEXTURE);

			@Override
			public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, LivingEntityRenderState state, float headYaw, float headPitch) {
				Entity entity = state.getRenderData(ENTITY_KEY);
				Level world = entity.level();
				double x = entity.getX();
				double y = entity.getY();
				double z = entity.getZ();
				if (VesperPhaseOneProcedure.execute(entity)) {
					submitNodeCollector.submitModel(this.getParentModel(), state, poseStack, RENDER_TYPE, light, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
				}
			}
		});
		this.addLayer(new RenderLayer<>(this) {
			final Identifier LAYER_TEXTURE = Identifier.parse("uranium:textures/entities/vesper_glow_lethal.png");
			final RenderType RENDER_TYPE = RenderTypes.eyes(LAYER_TEXTURE);

			@Override
			public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, LivingEntityRenderState state, float headYaw, float headPitch) {
				Entity entity = state.getRenderData(ENTITY_KEY);
				Level world = entity.level();
				double x = entity.getX();
				double y = entity.getY();
				double z = entity.getZ();
				if (VesperPhaseTwoProcedure.execute(entity)) {
					submitNodeCollector.submitModel(this.getParentModel(), state, poseStack, RENDER_TYPE, light, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
				}
			}
		});
	}

	@Override
	public LivingEntityRenderState createRenderState() {
		return new LivingEntityRenderState();
	}

	@Override
	public void extractRenderState(VesperEntity entity, LivingEntityRenderState state, float partialTicks) {
		super.extractRenderState(entity, state, partialTicks);
	}

	@Override
	public Identifier getTextureLocation(LivingEntityRenderState state) {
		return entityTexture;
	}

	@Override
	protected boolean isBodyVisible(LivingEntityRenderState state) {
		Entity entity = state.getRenderData(ENTITY_KEY);
		Level world = entity.level();
		double x = entity.getX();
		double y = entity.getY();
		double z = entity.getZ();
		return !VesperShadeProcedure.execute(entity);
	}

	private static final class AnimatedModel extends ModelVesper {
		private final KeyframeAnimation keyframeAnimation0;
		private final KeyframeAnimation keyframeAnimation1;
		private final KeyframeAnimation keyframeAnimation2;
		private final KeyframeAnimation keyframeAnimation3;
		private final KeyframeAnimation keyframeAnimation4;
		private final KeyframeAnimation keyframeAnimation5;
		private final KeyframeAnimation keyframeAnimation6;
		private final KeyframeAnimation keyframeAnimation7;
		private final KeyframeAnimation keyframeAnimation8;
		private final KeyframeAnimation keyframeAnimation9;
		private final KeyframeAnimation keyframeAnimation10;
		private final KeyframeAnimation keyframeAnimation11;
		private final KeyframeAnimation keyframeAnimation12;
		private final KeyframeAnimation keyframeAnimation13;
		private final KeyframeAnimation keyframeAnimation14;
		private final KeyframeAnimation keyframeAnimation15;
		private final KeyframeAnimation keyframeAnimation16;

		public AnimatedModel(ModelPart root) {
			super(root);
			this.keyframeAnimation0 = safeBake(VesperAnimation.aura);
			this.keyframeAnimation1 = safeBake(VesperAnimation.lethal_aura);
			this.keyframeAnimation2 = safeBake(VesperAnimation.idle);
			this.keyframeAnimation3 = safeBake(VesperAnimation.walk);
			this.keyframeAnimation4 = safeBake(VesperBladesAnimation.attack_flurry);
			this.keyframeAnimation5 = safeBake(VesperDashAnimation.attack_dashes);
			this.keyframeAnimation6 = safeBake(VesperBladesAnimation.attack_fan);
			this.keyframeAnimation7 = safeBake(VesperDanceAnimation.attack_vials);
			this.keyframeAnimation8 = safeBake(VesperDanceAnimation.attack_vanish);
			this.keyframeAnimation9 = safeBake(VesperDanceAnimation.attack_waltz);
			this.keyframeAnimation10 = safeBake(VesperDanceAnimation.attack_doubles);
			this.keyframeAnimation11 = safeBake(VesperFinaleAnimation.attack_finale);
			this.keyframeAnimation12 = safeBake(VesperBladesAnimation.step);
			this.keyframeAnimation13 = safeBake(VesperFinaleAnimation.phase_lethal);
			this.keyframeAnimation14 = safeBake(VesperSceneAnimation.stagger);
			this.keyframeAnimation15 = safeBake(VesperSceneAnimation.intro);
			this.keyframeAnimation16 = safeBake(VesperSceneAnimation.death);
		}

		private KeyframeAnimation safeBake(AnimationDefinition source) {
			try {
				return source.bake(root);
			} catch (IllegalArgumentException e) {
				return new AnimationDefinition(0, false, Map.of()).bake(root);
			}
		}

		@Override
		public void setupAnim(LivingEntityRenderState state) {
			this.root().getAllParts().forEach(ModelPart::resetPose);
			VesperEntity entity = state.getRenderData(ENTITY_KEY);
			this.keyframeAnimation0.apply(entity.animationState0, state.ageInTicks, 1f);
			this.keyframeAnimation1.apply(entity.animationState1, state.ageInTicks, 1f);
			this.keyframeAnimation2.apply(entity.animationState2, state.ageInTicks, 1f);
			this.keyframeAnimation3.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 1f, 1.5f);
			this.keyframeAnimation4.apply(entity.animationState4, state.ageInTicks, 1f);
			this.keyframeAnimation5.apply(entity.animationState5, state.ageInTicks, 1f);
			this.keyframeAnimation6.apply(entity.animationState6, state.ageInTicks, 1f);
			this.keyframeAnimation7.apply(entity.animationState7, state.ageInTicks, 1f);
			this.keyframeAnimation8.apply(entity.animationState8, state.ageInTicks, 1f);
			this.keyframeAnimation9.apply(entity.animationState9, state.ageInTicks, 1f);
			this.keyframeAnimation10.apply(entity.animationState10, state.ageInTicks, 1f);
			this.keyframeAnimation11.apply(entity.animationState11, state.ageInTicks, 1f);
			this.keyframeAnimation12.apply(entity.animationState12, state.ageInTicks, 1f);
			this.keyframeAnimation13.apply(entity.animationState13, state.ageInTicks, 1f);
			this.keyframeAnimation14.apply(entity.animationState14, state.ageInTicks, 1f);
			this.keyframeAnimation15.apply(entity.animationState15, state.ageInTicks, 1f);
			this.keyframeAnimation16.apply(entity.animationState16, state.ageInTicks, 1f);
			super.setupAnim(state);
		}
	}

	public static final ContextKey<VesperEntity> ENTITY_KEY = new ContextKey<>(Identifier.parse("uranium:vesper_entity"));

	@EventBusSubscriber(Dist.CLIENT)
	public static class EntityStateAdder {
		@SubscribeEvent
		private static void registerRenderStateModifiersEvent(RegisterRenderStateModifiersEvent event) {
			event.registerEntityModifier(VesperRenderer.class, (entity, state) -> state.setRenderData(ENTITY_KEY, entity));
		}
	}
}