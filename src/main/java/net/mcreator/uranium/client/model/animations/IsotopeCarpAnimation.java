package net.mcreator.uranium.client.model.animations;

import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.AnimationChannel;

// Save this class in your mod and generate all required imports
/**
 * Made with the mod's workshop script (tools/atelier) for Minecraft version 1.19
 * or later with Mojang mappings
 * 
 * @author Author
 */
public class IsotopeCarpAnimation {
	public static final AnimationDefinition swim = AnimationDefinition.Builder.withLength(0.9F).looping().addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.1125F, KeyframeAnimations.degreeVec(0.0F, 4.2426F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
			new Keyframe(0.225F, KeyframeAnimations.degreeVec(0.0F, 6.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.3375F, KeyframeAnimations.degreeVec(0.0F, 4.2426F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
			new Keyframe(0.45F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.5625F, KeyframeAnimations.degreeVec(0.0F, -4.2426F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
			new Keyframe(0.675F, KeyframeAnimations.degreeVec(0.0F, -6.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.7875F, KeyframeAnimations.degreeVec(0.0F, -4.2426F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
			new Keyframe(0.9F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("tail",
					new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, -20.1953F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.1125F, KeyframeAnimations.degreeVec(0.0F, -5.111F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.225F, KeyframeAnimations.degreeVec(0.0F, 12.9673F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.3375F, KeyframeAnimations.degreeVec(0.0F, 23.4495F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.45F, KeyframeAnimations.degreeVec(0.0F, 20.1953F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.5625F, KeyframeAnimations.degreeVec(0.0F, 5.111F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.675F, KeyframeAnimations.degreeVec(0.0F, -12.9673F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.7875F, KeyframeAnimations.degreeVec(0.0F, -23.4495F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.9F, KeyframeAnimations.degreeVec(0.0F, -20.1953F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("jaw",
					new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.1125F, KeyframeAnimations.degreeVec(15.6569F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.225F, KeyframeAnimations.degreeVec(18.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.3375F, KeyframeAnimations.degreeVec(15.6569F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.45F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.5625F, KeyframeAnimations.degreeVec(4.3431F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.675F, KeyframeAnimations.degreeVec(2.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.7875F, KeyframeAnimations.degreeVec(4.3431F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.9F, KeyframeAnimations.degreeVec(10.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("fin_l",
					new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 24.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.1125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 35.3137F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.225F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 40.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.3375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 35.3137F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.45F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 24.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.5625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 12.6863F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.675F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 8.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.7875F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 12.6863F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.9F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 24.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("fin_r",
					new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -24.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.1125F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -35.3137F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.225F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -40.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.3375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -35.3137F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.45F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -24.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.5625F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -12.6863F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.675F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -8.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.7875F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -12.6863F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.9F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -24.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.build();
}