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
public class CoolantLeechAnimation {
	public static final AnimationDefinition swim = AnimationDefinition.Builder.withLength(0.7F).looping().addAnimation("s1", new AnimationChannel(AnimationChannel.Targets.ROTATION,
			new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, -18.5124F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.0875F, KeyframeAnimations.degreeVec(0.0F, -4.6851F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
			new Keyframe(0.175F, KeyframeAnimations.degreeVec(0.0F, 11.8867F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.2625F, KeyframeAnimations.degreeVec(0.0F, 21.4953F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
			new Keyframe(0.35F, KeyframeAnimations.degreeVec(0.0F, 18.5124F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.4375F, KeyframeAnimations.degreeVec(0.0F, 4.6851F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
			new Keyframe(0.525F, KeyframeAnimations.degreeVec(0.0F, -11.8867F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.6125F, KeyframeAnimations.degreeVec(0.0F, -21.4953F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
			new Keyframe(0.7F, KeyframeAnimations.degreeVec(0.0F, -18.5124F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("s2",
					new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, -20.0045F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.0875F, KeyframeAnimations.degreeVec(0.0F, -20.6191F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.175F, KeyframeAnimations.degreeVec(0.0F, -9.1552F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.2625F, KeyframeAnimations.degreeVec(0.0F, 7.6716F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.35F, KeyframeAnimations.degreeVec(0.0F, 20.0045F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.4375F, KeyframeAnimations.degreeVec(0.0F, 20.6191F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.525F, KeyframeAnimations.degreeVec(0.0F, 9.1552F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.6125F, KeyframeAnimations.degreeVec(0.0F, -7.6716F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.7F, KeyframeAnimations.degreeVec(0.0F, -20.0045F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("s3",
					new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, -3.1046F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.0875F, KeyframeAnimations.degreeVec(0.0F, -17.596F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.175F, KeyframeAnimations.degreeVec(0.0F, -21.7798F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.2625F, KeyframeAnimations.degreeVec(0.0F, -13.2054F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.35F, KeyframeAnimations.degreeVec(0.0F, 3.1046F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.4375F, KeyframeAnimations.degreeVec(0.0F, 17.596F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.525F, KeyframeAnimations.degreeVec(0.0F, 21.7798F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.6125F, KeyframeAnimations.degreeVec(0.0F, 13.2054F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.7F, KeyframeAnimations.degreeVec(0.0F, -3.1046F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("s4",
					new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 16.6497F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.0875F, KeyframeAnimations.degreeVec(0.0F, 1.6048F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.175F, KeyframeAnimations.degreeVec(0.0F, -14.3802F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.2625F, KeyframeAnimations.degreeVec(0.0F, -21.9414F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.35F, KeyframeAnimations.degreeVec(0.0F, -16.6497F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.4375F, KeyframeAnimations.degreeVec(0.0F, -1.6048F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.525F, KeyframeAnimations.degreeVec(0.0F, 14.3802F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.6125F, KeyframeAnimations.degreeVec(0.0F, 21.9414F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.7F, KeyframeAnimations.degreeVec(0.0F, 16.6497F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.build();
	public static final AnimationDefinition bite = AnimationDefinition.Builder.withLength(0.6F)
			.addAnimation("mouth",
					new AnimationChannel(AnimationChannel.Targets.SCALE, new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(0.18F, KeyframeAnimations.scaleVec(1.7F, 1.7F, 0.7F), AnimationChannel.Interpolations.LINEAR), new Keyframe(0.28F, KeyframeAnimations.scaleVec(0.8F, 0.8F, 1.5F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(0.6F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("s0",
					new AnimationChannel(AnimationChannel.Targets.POSITION, new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.18F, KeyframeAnimations.posVec(0.0F, 0.0F, 2.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.28F, KeyframeAnimations.posVec(0.0F, 0.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.6F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.build();
}