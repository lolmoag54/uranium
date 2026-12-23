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

import net.mcreator.uranium.procedures.VaelkorShadeProcedure;
import net.mcreator.uranium.procedures.VaelkorPhaseTwoProcedure;
import net.mcreator.uranium.procedures.VaelkorPhaseOneProcedure;
import net.mcreator.uranium.entity.VaelkorEntity;
import net.mcreator.uranium.client.model.animations.VaelkorAnimation;
import net.mcreator.uranium.client.model.ModelVaelkor;

import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;

public class VaelkorRenderer extends MobRenderer<VaelkorEntity, LivingEntityRenderState, ModelVaelkor> {
	private final Identifier entityTexture = Identifier.parse("uranium:textures/entities/vaelkor.png");

	public VaelkorRenderer(EntityRendererProvider.Context context) {
		super(context, new AnimatedModel(context.bakeLayer(ModelVaelkor.LAYER_LOCATION)), 1.3f);
		this.addLayer(new RenderLayer<>(this) {
			final Identifier LAYER_TEXTURE = Identifier.parse("uranium:textures/entities/vaelkor_glow.png");
			final RenderType RENDER_TYPE = RenderTypes.eyes(LAYER_TEXTURE);

			@Override
			public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, LivingEntityRenderState state, float headYaw, float headPitch) {
				Entity entity = state.getRenderData(ENTITY_KEY);
				Level world = entity.level();
				double x = entity.getX();
				double y = entity.getY();
				double z = entity.getZ();
				if (VaelkorPhaseOneProcedure.execute(entity)) {
					submitNodeCollector.submitModel(this.getParentModel(), state, poseStack, RENDER_TYPE, light, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
				}
			}
		});
		this.addLayer(new RenderLayer<>(this) {
			final Identifier LAYER_TEXTURE = Identifier.parse("uranium:textures/entities/vaelkor_glow_meltdown.png");
			final RenderType RENDER_TYPE = RenderTypes.eyes(LAYER_TEXTURE);

			@Override
			public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, LivingEntityRenderState state, float headYaw, float headPitch) {
				Entity entity = state.getRenderData(ENTITY_KEY);
				Level world = entity.level();
				double x = entity.getX();
				double y = entity.getY();
				double z = entity.getZ();
				if (VaelkorPhaseTwoProcedure.execute(entity)) {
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
	public void extractRenderState(VaelkorEntity entity, LivingEntityRenderState state, float partialTicks) {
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
		return !VaelkorShadeProcedure.execute(entity);
	}

	private static final class AnimatedModel extends ModelVaelkor {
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
			this.keyframeAnimation0 = safeBake(VaelkorAnimation.aura);
			this.keyframeAnimation1 = safeBake(VaelkorAnimation.meltdown_aura);
			this.keyframeAnimation2 = safeBake(VaelkorAnimation.idle);
			this.keyframeAnimation3 = safeBake(VaelkorAnimation.walk);
			this.keyframeAnimation4 = safeBake(VaelkorAnimation.attack_combo);
			this.keyframeAnimation5 = safeBake(VaelkorAnimation.attack_thrust);
			this.keyframeAnimation6 = safeBake(VaelkorAnimation.attack_leap);
			this.keyframeAnimation7 = safeBake(VaelkorAnimation.attack_wave);
			this.keyframeAnimation8 = safeBake(VaelkorAnimation.attack_rain);
			this.keyframeAnimation9 = safeBake(VaelkorAnimation.attack_criticality);
			this.keyframeAnimation10 = safeBake(VaelkorAnimation.attack_spin);
			this.keyframeAnimation11 = safeBake(VaelkorAnimation.attack_claw);
			this.keyframeAnimation12 = safeBake(VaelkorAnimation.quickstep);
			this.keyframeAnimation13 = safeBake(VaelkorAnimation.phase_two);
			this.keyframeAnimation14 = safeBake(VaelkorAnimation.stagger);
			this.keyframeAnimation15 = safeBake(VaelkorAnimation.intro);
			this.keyframeAnimation16 = safeBake(VaelkorAnimation.death);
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
			VaelkorEntity entity = state.getRenderData(ENTITY_KEY);
			this.keyframeAnimation0.apply(entity.animationState0, state.ageInTicks, 1f);
			this.keyframeAnimation1.apply(entity.animationState1, state.ageInTicks, 1f);
			this.keyframeAnimation2.apply(entity.animationState2, state.ageInTicks, 1f);
			this.keyframeAnimation3.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 1f, 1.6f);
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

	public static final ContextKey<VaelkorEntity> ENTITY_KEY = new ContextKey<>(Identifier.parse("uranium:vaelkor_entity"));

	@EventBusSubscriber(Dist.CLIENT)
	public static class EntityStateAdder {
		@SubscribeEvent
		private static void registerRenderStateModifiersEvent(RegisterRenderStateModifiersEvent event) {
			event.registerEntityModifier(VaelkorRenderer.class, (entity, state) -> state.setRenderData(ENTITY_KEY, entity));
		}
	}
}