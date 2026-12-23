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

import net.mcreator.uranium.procedures.DemonCoreShadeProcedure;
import net.mcreator.uranium.procedures.DemonCorePhaseTwoAuraProcedure;
import net.mcreator.uranium.procedures.DemonCorePhaseThreeAuraProcedure;
import net.mcreator.uranium.procedures.DemonCorePhaseOneProcedure;
import net.mcreator.uranium.procedures.DemonCoreIdleProcedure;
import net.mcreator.uranium.entity.DemonCoreEntity;
import net.mcreator.uranium.client.model.animations.*;
import net.mcreator.uranium.client.model.ModelDemonCore;

import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;

public class DemonCoreRenderer extends MobRenderer<DemonCoreEntity, LivingEntityRenderState, ModelDemonCore> {
	private final Identifier entityTexture = Identifier.parse("uranium:textures/entities/demon_core.png");

	public DemonCoreRenderer(EntityRendererProvider.Context context) {
		super(context, new AnimatedModel(context.bakeLayer(ModelDemonCore.LAYER_LOCATION)), 2.6f);
		this.addLayer(new RenderLayer<>(this) {
			final Identifier LAYER_TEXTURE = Identifier.parse("uranium:textures/entities/demon_core_glow.png");
			final RenderType RENDER_TYPE = RenderTypes.eyes(LAYER_TEXTURE);

			@Override
			public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, LivingEntityRenderState state, float headYaw, float headPitch) {
				Entity entity = state.getRenderData(ENTITY_KEY);
				Level world = entity.level();
				double x = entity.getX();
				double y = entity.getY();
				double z = entity.getZ();
				if (DemonCorePhaseOneProcedure.execute(entity)) {
					submitNodeCollector.submitModel(this.getParentModel(), state, poseStack, RENDER_TYPE, light, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
				}
			}
		});
		this.addLayer(new RenderLayer<>(this) {
			final Identifier LAYER_TEXTURE = Identifier.parse("uranium:textures/entities/demon_core_glow_critical.png");
			final RenderType RENDER_TYPE = RenderTypes.eyes(LAYER_TEXTURE);

			@Override
			public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, LivingEntityRenderState state, float headYaw, float headPitch) {
				Entity entity = state.getRenderData(ENTITY_KEY);
				Level world = entity.level();
				double x = entity.getX();
				double y = entity.getY();
				double z = entity.getZ();
				if (DemonCorePhaseTwoAuraProcedure.execute(entity)) {
					submitNodeCollector.submitModel(this.getParentModel(), state, poseStack, RENDER_TYPE, light, OverlayTexture.NO_OVERLAY, state.outlineColor, null);
				}
			}
		});
		this.addLayer(new RenderLayer<>(this) {
			final Identifier LAYER_TEXTURE = Identifier.parse("uranium:textures/entities/demon_core_glow_supercritical.png");
			final RenderType RENDER_TYPE = RenderTypes.eyes(LAYER_TEXTURE);

			@Override
			public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, LivingEntityRenderState state, float headYaw, float headPitch) {
				Entity entity = state.getRenderData(ENTITY_KEY);
				Level world = entity.level();
				double x = entity.getX();
				double y = entity.getY();
				double z = entity.getZ();
				if (DemonCorePhaseThreeAuraProcedure.execute(entity)) {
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
	public void extractRenderState(DemonCoreEntity entity, LivingEntityRenderState state, float partialTicks) {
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
		return !DemonCoreShadeProcedure.execute(entity);
	}

	private static final class AnimatedModel extends ModelDemonCore {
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
		private final KeyframeAnimation keyframeAnimation17;
		private final KeyframeAnimation keyframeAnimation18;
		private final KeyframeAnimation keyframeAnimation19;
		private final KeyframeAnimation keyframeAnimation20;
		private final KeyframeAnimation keyframeAnimation21;
		private final KeyframeAnimation keyframeAnimation22;
		private final KeyframeAnimation keyframeAnimation23;
		private final KeyframeAnimation keyframeAnimation24;
		private final KeyframeAnimation keyframeAnimation25;
		private final KeyframeAnimation keyframeAnimation26;
		private final KeyframeAnimation keyframeAnimation27;
		private final KeyframeAnimation keyframeAnimation28;
		private final KeyframeAnimation keyframeAnimation29;
		private final KeyframeAnimation keyframeAnimation30;
		private final KeyframeAnimation keyframeAnimation31;
		private final KeyframeAnimation keyframeAnimation32;
		private final KeyframeAnimation keyframeAnimation33;
		private final KeyframeAnimation keyframeAnimation34;
		private final KeyframeAnimation keyframeAnimation35;
		private final KeyframeAnimation keyframeAnimation36;

		public AnimatedModel(ModelPart root) {
			super(root);
			this.keyframeAnimation0 = safeBake(DemonCoreIdleAnimation.aura_one);
			this.keyframeAnimation1 = safeBake(DemonCoreIdleAnimation.aura_two);
			this.keyframeAnimation2 = safeBake(DemonCoreIdleAnimation.aura_three);
			this.keyframeAnimation3 = safeBake(DemonCoreIdleAnimation.idle);
			this.keyframeAnimation4 = safeBake(DemonCoreIdleAnimation.dormant);
			this.keyframeAnimation5 = safeBake(DemonCoreIdleAnimation.walk);
			this.keyframeAnimation6 = safeBake(DemonCoreGripAnimation.idle_grip);
			this.keyframeAnimation7 = safeBake(DemonCoreFistsAnimation.combo);
			this.keyframeAnimation8 = safeBake(DemonCoreFistsAnimation.stomp);
			this.keyframeAnimation9 = safeBake(DemonCoreLeapAnimation.leap);
			this.keyframeAnimation10 = safeBake(DemonCoreLeapAnimation.guard);
			this.keyframeAnimation11 = safeBake(DemonCoreGuardAnimation.counter);
			this.keyframeAnimation12 = safeBake(DemonCoreGuardAnimation.beam);
			this.keyframeAnimation13 = safeBake(DemonCoreBricksAnimation.meteors);
			this.keyframeAnimation14 = safeBake(DemonCoreBricksAnimation.bricks);
			this.keyframeAnimation15 = safeBake(DemonCoreLanceAnimation.lance);
			this.keyframeAnimation16 = safeBake(DemonCoreGroundAnimation.impale);
			this.keyframeAnimation17 = safeBake(DemonCoreGroundAnimation.collapse);
			this.keyframeAnimation18 = safeBake(DemonCoreGravityAnimation.gravity);
			this.keyframeAnimation19 = safeBake(DemonCoreGravityAnimation.shadows);
			this.keyframeAnimation20 = safeBake(DemonCoreNovaAnimation.nova);
			this.keyframeAnimation21 = safeBake(DemonCoreGuardAnimation.cross);
			this.keyframeAnimation22 = safeBake(DemonCoreLanceAnimation.blink);
			this.keyframeAnimation23 = safeBake(DemonCorePhaseTwoAnimation.phase_two);
			this.keyframeAnimation24 = safeBake(DemonCorePhaseThreeAnimation.phase_three);
			this.keyframeAnimation25 = safeBake(DemonCorePhaseTwoAnimation.stagger);
			this.keyframeAnimation26 = safeBake(DemonCoreIntroAnimation.intro);
			this.keyframeAnimation27 = safeBake(DemonCoreDeathAnimation.death);
			this.keyframeAnimation28 = safeBake(DemonCoreGripAnimation.combo_grip);
			this.keyframeAnimation29 = safeBake(DemonCoreGripAnimation.stomp_grip);
			this.keyframeAnimation30 = safeBake(DemonCoreGripAnimation.leap_grip);
			this.keyframeAnimation31 = safeBake(DemonCoreGripAnimation.guard_grip);
			this.keyframeAnimation32 = safeBake(DemonCoreGripAnimation.counter_grip);
			this.keyframeAnimation33 = safeBake(DemonCoreGripAnimation.beam_grip);
			this.keyframeAnimation34 = safeBake(DemonCoreGripAnimation.meteors_grip);
			this.keyframeAnimation35 = safeBake(DemonCoreGripAnimation.bricks_grip);
			this.keyframeAnimation36 = safeBake(DemonCoreGripAnimation.stagger_grip);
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
			DemonCoreEntity entity = state.getRenderData(ENTITY_KEY);
			this.keyframeAnimation0.apply(entity.animationState0, state.ageInTicks, 1f);
			this.keyframeAnimation1.apply(entity.animationState1, state.ageInTicks, 1f);
			this.keyframeAnimation2.apply(entity.animationState2, state.ageInTicks, 1f);
			this.keyframeAnimation3.apply(entity.animationState3, state.ageInTicks, 1f);
			this.keyframeAnimation4.apply(entity.animationState4, state.ageInTicks, 1f);
			if (DemonCoreIdleProcedure.execute(entity))
				this.keyframeAnimation5.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 1f, 2.6f);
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
			this.keyframeAnimation17.apply(entity.animationState17, state.ageInTicks, 1f);
			this.keyframeAnimation18.apply(entity.animationState18, state.ageInTicks, 1f);
			this.keyframeAnimation19.apply(entity.animationState19, state.ageInTicks, 1f);
			this.keyframeAnimation20.apply(entity.animationState20, state.ageInTicks, 1f);
			this.keyframeAnimation21.apply(entity.animationState21, state.ageInTicks, 1f);
			this.keyframeAnimation22.apply(entity.animationState22, state.ageInTicks, 1f);
			this.keyframeAnimation23.apply(entity.animationState23, state.ageInTicks, 1f);
			this.keyframeAnimation24.apply(entity.animationState24, state.ageInTicks, 1f);
			this.keyframeAnimation25.apply(entity.animationState25, state.ageInTicks, 1f);
			this.keyframeAnimation26.apply(entity.animationState26, state.ageInTicks, 1f);
			this.keyframeAnimation27.apply(entity.animationState27, state.ageInTicks, 1f);
			this.keyframeAnimation28.apply(entity.animationState28, state.ageInTicks, 1f);
			this.keyframeAnimation29.apply(entity.animationState29, state.ageInTicks, 1f);
			this.keyframeAnimation30.apply(entity.animationState30, state.ageInTicks, 1f);
			this.keyframeAnimation31.apply(entity.animationState31, state.ageInTicks, 1f);
			this.keyframeAnimation32.apply(entity.animationState32, state.ageInTicks, 1f);
			this.keyframeAnimation33.apply(entity.animationState33, state.ageInTicks, 1f);
			this.keyframeAnimation34.apply(entity.animationState34, state.ageInTicks, 1f);
			this.keyframeAnimation35.apply(entity.animationState35, state.ageInTicks, 1f);
			this.keyframeAnimation36.apply(entity.animationState36, state.ageInTicks, 1f);
			super.setupAnim(state);
		}
	}

	public static final ContextKey<DemonCoreEntity> ENTITY_KEY = new ContextKey<>(Identifier.parse("uranium:demon_core_entity"));

	@EventBusSubscriber(Dist.CLIENT)
	public static class EntityStateAdder {
		@SubscribeEvent
		private static void registerRenderStateModifiersEvent(RegisterRenderStateModifiersEvent event) {
			event.registerEntityModifier(DemonCoreRenderer.class, (entity, state) -> state.setRenderData(ENTITY_KEY, entity));
		}
	}
}