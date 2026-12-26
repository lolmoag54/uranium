package net.mcreator.uranium.client.model.animations;

import net.minecraft.client.animation.KeyframeAnimations;
import net.minecraft.client.animation.Keyframe;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.animation.AnimationChannel;

// Save this class in your mod and generate all required imports
/**
 * Made with Blockbench 5.2.4
 * Exported for Minecraft version 1.19 or later with Mojang mappings
 * @author Author
 */
public class glock17Animation {
	public static final AnimationDefinition fire = AnimationDefinition.Builder.withLength(0.4F)
			.addAnimation("glock17", new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.04F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.09F, KeyframeAnimations.degreeVec(-7.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.2F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.3F, KeyframeAnimations.degreeVec(0.5F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.4F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("glock17",
					new AnimationChannel(AnimationChannel.Targets.POSITION, new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.04F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.08F, KeyframeAnimations.posVec(0.0F, 0.15F, 0.9F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.2F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.25F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.4F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("slide",
					new AnimationChannel(AnimationChannel.Targets.POSITION, new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(0.04F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR), new Keyframe(0.08F, KeyframeAnimations.posVec(0.0F, 0.0F, 3.9F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(0.1F, KeyframeAnimations.posVec(0.0F, 0.0F, 3.9F), AnimationChannel.Interpolations.LINEAR), new Keyframe(0.16F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("barrel",
					new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(0.04F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR), new Keyframe(0.06F, KeyframeAnimations.degreeVec(-1.2F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(0.14F, KeyframeAnimations.degreeVec(-1.2F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR), new Keyframe(0.16F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("barrel",
					new AnimationChannel(AnimationChannel.Targets.POSITION, new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(0.04F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR), new Keyframe(0.06F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.3F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(0.14F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.3F), AnimationChannel.Interpolations.LINEAR), new Keyframe(0.16F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("trigger",
					new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(0.04F, KeyframeAnimations.degreeVec(14.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR), new Keyframe(0.18F, KeyframeAnimations.degreeVec(14.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(0.28F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)))
			.build();
	public static final AnimationDefinition reload = AnimationDefinition.Builder.withLength(2.0F)
			.addAnimation("glock17", new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.2F, KeyframeAnimations.degreeVec(-15.0F, 0.0F, 13.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.85F, KeyframeAnimations.degreeVec(-18.0F, 0.0F, 16.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(1.31F, KeyframeAnimations.degreeVec(-16.0F, 0.0F, 15.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(1.37F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 15.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(1.5F, KeyframeAnimations.degreeVec(-14.0F, 0.0F, 10.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(1.8F, KeyframeAnimations.degreeVec(-2.0F, 0.0F, 1.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(2.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("glock17",
					new AnimationChannel(AnimationChannel.Targets.POSITION, new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.2F, KeyframeAnimations.posVec(0.0F, 1.2F, 0.3F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.85F, KeyframeAnimations.posVec(0.0F, 1.6F, 0.3F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.31F, KeyframeAnimations.posVec(0.0F, 1.4F, 0.3F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(1.37F, KeyframeAnimations.posVec(0.0F, 2.0F, 0.3F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, 1.2F, 0.2F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(1.8F, KeyframeAnimations.posVec(0.0F, 0.1F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(2.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("magazine",
					new AnimationChannel(AnimationChannel.Targets.POSITION, new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(0.2F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR), new Keyframe(0.32F, KeyframeAnimations.posVec(0.0F, -8.5F, 3.272F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(0.46F, KeyframeAnimations.posVec(0.0F, -22.0F, 8.47F), AnimationChannel.Interpolations.LINEAR), new Keyframe(0.85F, KeyframeAnimations.posVec(0.0F, -22.0F, 8.47F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(1.06F, KeyframeAnimations.posVec(0.0F, -9.5F, 3.658F), AnimationChannel.Interpolations.LINEAR), new Keyframe(1.16F, KeyframeAnimations.posVec(0.0F, -4.6F, 1.771F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(1.31F, KeyframeAnimations.posVec(0.0F, -4.6F, 1.771F), AnimationChannel.Interpolations.LINEAR), new Keyframe(1.36F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("arm_left", new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.2F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.5F, KeyframeAnimations.degreeVec(10.0F, 0.0F, -8.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.85F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR), new Keyframe(1.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("arm_left", new AnimationChannel(AnimationChannel.Targets.POSITION, new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.14F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.26F, KeyframeAnimations.posVec(0.3F, -0.6F, -4.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.42F, KeyframeAnimations.posVec(4.0F, -9.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.62F, KeyframeAnimations.posVec(3.0F, -22.0F, 4.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.85F, KeyframeAnimations.posVec(-0.45F, -22.87F, 11.274F), AnimationChannel.Interpolations.LINEAR), new Keyframe(1.06F, KeyframeAnimations.posVec(-0.45F, -10.37F, 6.462F), AnimationChannel.Interpolations.LINEAR),
					new Keyframe(1.16F, KeyframeAnimations.posVec(-0.45F, -5.47F, 4.575F), AnimationChannel.Interpolations.LINEAR), new Keyframe(1.26F, KeyframeAnimations.posVec(-2.2F, -11.5F, 5.428F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(1.31F, KeyframeAnimations.posVec(-2.6F, -11.0F, 5.235F), AnimationChannel.Interpolations.LINEAR), new Keyframe(1.36F, KeyframeAnimations.posVec(-2.6F, -6.3F, 4.042F), AnimationChannel.Interpolations.LINEAR),
					new Keyframe(1.42F, KeyframeAnimations.posVec(-2.6F, -6.5F, 4.119F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(1.56F, KeyframeAnimations.posVec(3.0F, -6.0F, -5.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(1.68F, KeyframeAnimations.posVec(0.5F, -0.6F, -4.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(1.8F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.build();
	public static final AnimationDefinition reload_empty = AnimationDefinition.Builder.withLength(2.3F)
			.addAnimation("magazine",
					new AnimationChannel(AnimationChannel.Targets.POSITION, new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(0.2F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR), new Keyframe(0.32F, KeyframeAnimations.posVec(0.0F, -8.5F, 3.272F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(0.46F, KeyframeAnimations.posVec(0.0F, -22.0F, 8.47F), AnimationChannel.Interpolations.LINEAR), new Keyframe(0.85F, KeyframeAnimations.posVec(0.0F, -22.0F, 8.47F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(1.06F, KeyframeAnimations.posVec(0.0F, -9.5F, 3.658F), AnimationChannel.Interpolations.LINEAR), new Keyframe(1.16F, KeyframeAnimations.posVec(0.0F, -4.6F, 1.771F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(1.31F, KeyframeAnimations.posVec(0.0F, -4.6F, 1.771F), AnimationChannel.Interpolations.LINEAR), new Keyframe(1.36F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("arm_left", new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.2F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.5F, KeyframeAnimations.degreeVec(10.0F, 0.0F, -8.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.85F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR), new Keyframe(1.8F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("arm_left", new AnimationChannel(AnimationChannel.Targets.POSITION, new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.14F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.26F, KeyframeAnimations.posVec(0.3F, -0.6F, -4.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.42F, KeyframeAnimations.posVec(4.0F, -9.0F, -3.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.62F, KeyframeAnimations.posVec(3.0F, -22.0F, 4.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.85F, KeyframeAnimations.posVec(-0.45F, -22.87F, 11.274F), AnimationChannel.Interpolations.LINEAR), new Keyframe(1.06F, KeyframeAnimations.posVec(-0.45F, -10.37F, 6.462F), AnimationChannel.Interpolations.LINEAR),
					new Keyframe(1.16F, KeyframeAnimations.posVec(-0.45F, -5.47F, 4.575F), AnimationChannel.Interpolations.LINEAR), new Keyframe(1.26F, KeyframeAnimations.posVec(-2.2F, -11.5F, 5.428F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(1.31F, KeyframeAnimations.posVec(-2.6F, -11.0F, 5.235F), AnimationChannel.Interpolations.LINEAR), new Keyframe(1.36F, KeyframeAnimations.posVec(-2.6F, -6.3F, 4.042F), AnimationChannel.Interpolations.LINEAR),
					new Keyframe(1.42F, KeyframeAnimations.posVec(-2.6F, -6.5F, 4.119F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(1.56F, KeyframeAnimations.posVec(3.0F, -6.0F, -5.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(1.68F, KeyframeAnimations.posVec(0.5F, -0.6F, -4.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(1.8F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("slide",
					new AnimationChannel(AnimationChannel.Targets.POSITION, new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 3.9F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(1.86F, KeyframeAnimations.posVec(0.0F, 0.0F, 3.9F), AnimationChannel.Interpolations.LINEAR), new Keyframe(1.91F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(2.3F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("barrel",
					new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(-1.2F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(1.89F, KeyframeAnimations.degreeVec(-1.2F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR), new Keyframe(1.91F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("barrel",
					new AnimationChannel(AnimationChannel.Targets.POSITION, new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.3F), AnimationChannel.Interpolations.LINEAR),
							new Keyframe(1.89F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.3F), AnimationChannel.Interpolations.LINEAR), new Keyframe(1.91F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.LINEAR)))
			.addAnimation("glock17", new AnimationChannel(AnimationChannel.Targets.ROTATION, new Keyframe(0.0F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(0.2F, KeyframeAnimations.degreeVec(-15.0F, 0.0F, 13.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.85F, KeyframeAnimations.degreeVec(-18.0F, 0.0F, 16.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(1.31F, KeyframeAnimations.degreeVec(-16.0F, 0.0F, 15.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(1.37F, KeyframeAnimations.degreeVec(-20.0F, 0.0F, 15.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(1.5F, KeyframeAnimations.degreeVec(-14.0F, 0.0F, 10.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(1.8F, KeyframeAnimations.degreeVec(-5.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(1.86F, KeyframeAnimations.degreeVec(-5.0F, 0.0F, 3.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(1.93F, KeyframeAnimations.degreeVec(-1.5F, 0.0F, 2.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(2.05F, KeyframeAnimations.degreeVec(-3.0F, 0.0F, 1.0F), AnimationChannel.Interpolations.CATMULLROM),
					new Keyframe(2.3F, KeyframeAnimations.degreeVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.addAnimation("glock17",
					new AnimationChannel(AnimationChannel.Targets.POSITION, new Keyframe(0.0F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(0.2F, KeyframeAnimations.posVec(0.0F, 1.2F, 0.3F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(0.85F, KeyframeAnimations.posVec(0.0F, 1.6F, 0.3F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.31F, KeyframeAnimations.posVec(0.0F, 1.4F, 0.3F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(1.37F, KeyframeAnimations.posVec(0.0F, 2.0F, 0.3F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.5F, KeyframeAnimations.posVec(0.0F, 1.2F, 0.2F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(1.8F, KeyframeAnimations.posVec(0.0F, 0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(1.86F, KeyframeAnimations.posVec(0.0F, 0.4F, 0.0F), AnimationChannel.Interpolations.CATMULLROM), new Keyframe(1.93F, KeyframeAnimations.posVec(0.0F, 0.3F, -0.4F), AnimationChannel.Interpolations.CATMULLROM),
							new Keyframe(2.3F, KeyframeAnimations.posVec(0.0F, 0.0F, 0.0F), AnimationChannel.Interpolations.CATMULLROM)))
			.build();
}