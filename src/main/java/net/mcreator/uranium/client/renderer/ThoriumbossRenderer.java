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

import net.mcreator.uranium.procedures.ThoriumbossShadeProcedure;
import net.mcreator.uranium.procedures.ThoriumbossGlowProcedure;
import net.mcreator.uranium.entity.ThoriumbossEntity;
import net.mcreator.uranium.client.model.animations.LienThoriumUraniumAnimation;
import net.mcreator.uranium.client.model.animations.LienThoriumCombatAnimation;
import net.mcreator.uranium.client.model.ModelLienThoriumUranium;

import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;

public class ThoriumbossRenderer extends MobRenderer<ThoriumbossEntity, LivingEntityRenderState, ModelLienThoriumUranium> {
	private final Identifier entityTexture = Identifier.parse("uranium:textures/entities/lien_thorium_uranium.png");

	public ThoriumbossRenderer(EntityRendererProvider.Context context) {
		super(context, new AnimatedModel(context.bakeLayer(ModelLienThoriumUranium.LAYER_LOCATION)), 1f);
		this.addLayer(new RenderLayer<>(this) {
			final Identifier LAYER_TEXTURE = Identifier.parse("uranium:textures/entities/lien_thorium_uranium_glow.png");
			final RenderType RENDER_TYPE = RenderTypes.eyes(LAYER_TEXTURE);

			@Override
			public void submit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int light, LivingEntityRenderState state, float headYaw, float headPitch) {
				Entity entity = state.getRenderData(ENTITY_KEY);
				Level world = entity.level();
				double x = entity.getX();
				double y = entity.getY();
				double z = entity.getZ();
				if (ThoriumbossGlowProcedure.execute(entity)) {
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
	public void extractRenderState(ThoriumbossEntity entity, LivingEntityRenderState state, float partialTicks) {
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
		return !ThoriumbossShadeProcedure.execute(entity);
	}

	private static final class AnimatedModel extends ModelLienThoriumUranium {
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

		public AnimatedModel(ModelPart root) {
			super(root);
			this.keyframeAnimation0 = safeBake(LienThoriumUraniumAnimation.death_sequence);
			this.keyframeAnimation1 = safeBake(LienThoriumUraniumAnimation.idle);
			this.keyframeAnimation2 = safeBake(LienThoriumUraniumAnimation.walk);
			this.keyframeAnimation3 = safeBake(LienThoriumUraniumAnimation.attack_slam);
			this.keyframeAnimation4 = safeBake(LienThoriumUraniumAnimation.attack_beam_cannon);
			this.keyframeAnimation5 = safeBake(LienThoriumUraniumAnimation.attack_particle_burst);
			this.keyframeAnimation6 = safeBake(LienThoriumCombatAnimation.tail_sweep);
			this.keyframeAnimation7 = safeBake(LienThoriumCombatAnimation.charge);
			this.keyframeAnimation8 = safeBake(LienThoriumCombatAnimation.roar);
			this.keyframeAnimation9 = safeBake(LienThoriumCombatAnimation.stagger);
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
			ThoriumbossEntity entity = state.getRenderData(ENTITY_KEY);
			this.keyframeAnimation0.apply(entity.animationState0, state.ageInTicks, 1f);
			this.keyframeAnimation1.apply(entity.animationState1, state.ageInTicks, 1f);
			this.keyframeAnimation2.applyWalk(state.walkAnimationPos, state.walkAnimationSpeed, 1f, 2f);
			this.keyframeAnimation3.apply(entity.animationState3, state.ageInTicks, 1f);
			this.keyframeAnimation4.apply(entity.animationState4, state.ageInTicks, 1f);
			this.keyframeAnimation5.apply(entity.animationState5, state.ageInTicks, 1f);
			this.keyframeAnimation6.apply(entity.animationState6, state.ageInTicks, 1f);
			this.keyframeAnimation7.apply(entity.animationState7, state.ageInTicks, 1f);
			this.keyframeAnimation8.apply(entity.animationState8, state.ageInTicks, 1f);
			this.keyframeAnimation9.apply(entity.animationState9, state.ageInTicks, 1f);
			super.setupAnim(state);
		}
	}

	public static final ContextKey<ThoriumbossEntity> ENTITY_KEY = new ContextKey<>(Identifier.parse("uranium:thoriumboss_entity"));

	@EventBusSubscriber(Dist.CLIENT)
	public static class EntityStateAdder {
		@SubscribeEvent
		private static void registerRenderStateModifiersEvent(RegisterRenderStateModifiersEvent event) {
			event.registerEntityModifier(ThoriumbossRenderer.class, (entity, state) -> state.setRenderData(ENTITY_KEY, entity));
		}
	}
}