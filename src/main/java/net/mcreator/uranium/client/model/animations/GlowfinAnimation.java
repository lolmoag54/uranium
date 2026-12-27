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
public class GlowfinAnimation {
	public static final AnimationDefinition swim = AnimationDefinition.Builder.withLength(0.6F).looping()
			.addAnimation("body", new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.075F, KeyframeAnimations.degreeVec(0.0F, 4.9497F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.15F, KeyframeAnimations.degreeVec(0.0F, 7.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.225F, KeyframeAnimations.degreeVec(0.0F, 4.9497F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.3F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, -4.9497F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.45F, KeyframeAnimations.degreeVec(0.0F, -7.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.525F, KeyframeAnimations.degreeVec(0.0F, -4.9497F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("tail",
					new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, -21.8782F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.075F, KeyframeAnimations.degreeVec(0.0F, -5.5369F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.15F, KeyframeAnimations.degreeVec(0.0F, 14.0479F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.225F, KeyframeAnimations.degreeVec(0.0F, 25.4036F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.3F, KeyframeAnimations.degreeVec(0.0F, 21.8782F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, 5.5369F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.45F, KeyframeAnimations.degreeVec(0.0F, -14.0479F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.525F, KeyframeAnimations.degreeVec(0.0F, -25.4036F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.6F, KeyframeAnimations.degreeVec(0.0F, -21.8782F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("fin_l", new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 20.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.075F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 32.7279F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.15F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 38.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.225F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 32.7279F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.3F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 20.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.2721F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.45F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 2.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.525F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 7.2721F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 20.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("fin_r",
					new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -20.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.075F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -32.7279F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.15F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -38.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.225F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -32.7279F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.3F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -20.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.375F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -7.2721F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.45F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -2.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.525F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -7.2721F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.6F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -20.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.build();
}