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
public class MoonDrifterAnimation {
	public static final AnimationDefinition swim = AnimationDefinition.Builder.withLength(2.5F).looping()
			.addAnimation("bell", new AnimationChannel(AnimationChannel.Targets.SCALE, new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
					new Keyframe(0.3125F, KeyframeAnimations.scaleVec(1.0707F, 0.901F, 1.0707F), AnimationChannel.Interpolations.LINEAR), new Keyframe(0.625F, KeyframeAnimations.scaleVec(1.1F, 0.86F, 1.1F), AnimationChannel.Interpolations.LINEAR),
					new Keyframe(0.9375F, KeyframeAnimations.scaleVec(1.0707F, 0.901F, 1.0707F), AnimationChannel.Interpolations.LINEAR), new Keyframe(1.25F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
					new Keyframe(1.5625F, KeyframeAnimations.scaleVec(0.9293F, 1.099F, 0.9293F), AnimationChannel.Interpolations.LINEAR), new Keyframe(1.875F, KeyframeAnimations.scaleVec(0.9F, 1.14F, 0.9F), AnimationChannel.Interpolations.LINEAR),
					new Keyframe(2.1875F, KeyframeAnimations.scaleVec(0.9293F, 1.099F, 0.9293F), AnimationChannel.Interpolations.LINEAR), new Keyframe(2.5F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("bell", new AnimationChannel(AnimationChannel.Targets.POSITION, new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 1.0098F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.3125F, KeyframeAnimations.posVec(0.0F, 1.1725F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.625F, KeyframeAnimations.posVec(0.0F, 0.6484F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.9375F, KeyframeAnimations.posVec(0.0F, -0.2556F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(1.25F, KeyframeAnimations.posVec(0.0F, -1.0098F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(1.5625F, KeyframeAnimations.posVec(0.0F, -1.1725F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(1.875F, KeyframeAnimations.posVec(0.0F, -0.6484F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(2.1875F, KeyframeAnimations.posVec(0.0F, 0.2556F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(2.5F, KeyframeAnimations.posVec(0.0F, 1.0098F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("arms",
					new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.985F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.3125F, KeyframeAnimations.degreeVec(4.2426F, 0.0F, 4.5321F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.625F, KeyframeAnimations.degreeVec(6.0F, 0.0F, 0.4244F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.9375F, KeyframeAnimations.degreeVec(4.2426F, 0.0F, -3.9319F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.25F, KeyframeAnimations.degreeVec(0.0F, 0.0F, -5.985F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.5625F, KeyframeAnimations.degreeVec(-4.2426F, 0.0F, -4.5321F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.875F, KeyframeAnimations.degreeVec(-6.0F, 0.0F, -0.4244F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(2.1875F, KeyframeAnimations.degreeVec(-4.2426F, 0.0F, 3.9319F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(2.5F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 5.985F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("t0",
					new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(-5.2243F, 0.0F, 5.2243F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.3125F, KeyframeAnimations.degreeVec(-14.2121F, 0.0F, 14.2121F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.625F, KeyframeAnimations.degreeVec(-21.904F, 0.0F, 21.904F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.9375F, KeyframeAnimations.degreeVec(-23.7944F, 0.0F, 23.7944F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.25F, KeyframeAnimations.degreeVec(-18.7757F, 0.0F, 18.7757F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.5625F, KeyframeAnimations.degreeVec(-9.7879F, 0.0F, 9.7879F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.875F, KeyframeAnimations.degreeVec(-2.096F, 0.0F, 2.096F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(2.1875F, KeyframeAnimations.degreeVec(-0.2056F, 0.0F, 0.2056F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(2.5F, KeyframeAnimations.degreeVec(-5.2243F, 0.0F, 5.2243F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("t1",
					new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(-5.2243F, 0.0F, -5.2243F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.3125F, KeyframeAnimations.degreeVec(-14.2121F, 0.0F, -14.2121F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.625F, KeyframeAnimations.degreeVec(-21.904F, 0.0F, -21.904F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.9375F, KeyframeAnimations.degreeVec(-23.7944F, 0.0F, -23.7944F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.25F, KeyframeAnimations.degreeVec(-18.7757F, 0.0F, -18.7757F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.5625F, KeyframeAnimations.degreeVec(-9.7879F, 0.0F, -9.7879F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.875F, KeyframeAnimations.degreeVec(-2.096F, 0.0F, -2.096F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(2.1875F, KeyframeAnimations.degreeVec(-0.2056F, 0.0F, -0.2056F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(2.5F, KeyframeAnimations.degreeVec(-5.2243F, 0.0F, -5.2243F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("t2",
					new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(5.2243F, 0.0F, -5.2243F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.3125F, KeyframeAnimations.degreeVec(14.2121F, 0.0F, -14.2121F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.625F, KeyframeAnimations.degreeVec(21.904F, 0.0F, -21.904F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.9375F, KeyframeAnimations.degreeVec(23.7944F, 0.0F, -23.7944F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.25F, KeyframeAnimations.degreeVec(18.7757F, 0.0F, -18.7757F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.5625F, KeyframeAnimations.degreeVec(9.7879F, 0.0F, -9.7879F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.875F, KeyframeAnimations.degreeVec(2.096F, 0.0F, -2.096F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(2.1875F, KeyframeAnimations.degreeVec(0.2056F, 0.0F, -0.2056F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(2.5F, KeyframeAnimations.degreeVec(5.2243F, 0.0F, -5.2243F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("t3",
					new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(5.2243F, 0.0F, 5.2243F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.3125F, KeyframeAnimations.degreeVec(14.2121F, 0.0F, 14.2121F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.625F, KeyframeAnimations.degreeVec(21.904F, 0.0F, 21.904F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.9375F, KeyframeAnimations.degreeVec(23.7944F, 0.0F, 23.7944F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.25F, KeyframeAnimations.degreeVec(18.7757F, 0.0F, 18.7757F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.5625F, KeyframeAnimations.degreeVec(9.7879F, 0.0F, 9.7879F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.875F, KeyframeAnimations.degreeVec(2.096F, 0.0F, 2.096F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(2.1875F, KeyframeAnimations.degreeVec(0.2056F, 0.0F, 0.2056F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(2.5F, KeyframeAnimations.degreeVec(5.2243F, 0.0F, 5.2243F), AnimationChannel.Interpolations.CATMULLROM)))
			.build();
	public static final AnimationDefinition sting = AnimationDefinition.Builder.withLength(1.0F)
			.addAnimation("bell",
					new AnimationChannel(AnimationChannel.Targets.SCALE, new Keyframe(0.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(0.15F, KeyframeAnimations.scaleVec(1.3F, 0.7F, 1.3F), AnimationChannel.Interpolations.LINEAR), new Keyframe(0.5F, KeyframeAnimations.scaleVec(0.9F, 1.15F, 0.9F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(1.0F, KeyframeAnimations.scaleVec(1.0F, 1.0F, 1.0F), AnimationChannel.Interpolations.LINEAR)))
			.build();
}