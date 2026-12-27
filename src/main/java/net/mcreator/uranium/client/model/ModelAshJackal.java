package net.mcreator.uranium.client.model;

import net.minecraft.resources.Identifier;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.EntityModel;

// Made with the mod's workshop script (tools/atelier)
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports
public class ModelAshJackal extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_ash_jackal"), "main");
	public final ModelPart hull;
	public final ModelPart glass0;
	public final ModelPart door0;
	public final ModelPart door1;
	public final ModelPart steer0;
	public final ModelPart steer0b;
	public final ModelPart steer1;
	public final ModelPart steer1b;
	public final ModelPart wheel0;
	public final ModelPart wheel0b;
	public final ModelPart wheel1;
	public final ModelPart wheel1b;

	public ModelAshJackal(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.glass0 = this.hull.getChild("glass0");
		this.door0 = this.hull.getChild("door0");
		this.door1 = this.hull.getChild("door1");
		this.steer0 = this.hull.getChild("steer0");
		this.steer0b = this.steer0.getChild("steer0b");
		this.steer1 = this.hull.getChild("steer1");
		this.steer1b = this.steer1.getChild("steer1b");
		this.wheel0 = this.hull.getChild("wheel0");
		this.wheel0b = this.wheel0.getChild("wheel0b");
		this.wheel1 = this.hull.getChild("wheel1");
		this.wheel1b = this.wheel1.getChild("wheel1b");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hull = partdefinition.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(0, 0).addBox(-10.0F, -10.0F, -27.0F, 20.0F, 4.0F, 54.0F, new CubeDeformation(0.0F)).texOffs(0, 58).addBox(-10.0F, -18.0F, -27.0F, 20.0F, 8.0F, 17.0F, new CubeDeformation(0.031F)).texOffs(258, 83)
						.addBox(-9.0F, -19.0F, -26.0F, 18.0F, 1.0F, 15.0F, new CubeDeformation(0.012F)).texOffs(74, 117).addBox(-8.0F, -17.0F, -28.0F, 16.0F, 6.0F, 1.0F, new CubeDeformation(0.043F)).texOffs(122, 117)
						.addBox(5.0F, -17.0F, -29.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.024F)).texOffs(134, 117).addBox(-9.0F, -17.0F, -29.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.004F)).texOffs(276, 117)
						.addBox(9.0F, -13.0F, -29.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.035F)).texOffs(282, 117).addBox(-11.0F, -13.0F, -29.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.016F)).texOffs(148, 0)
						.addBox(-11.0F, -12.0F, -10.0F, 22.0F, 2.0F, 36.0F, new CubeDeformation(0.047F)).texOffs(160, 101).addBox(-10.0F, -20.0F, -11.0F, 20.0F, 8.0F, 2.0F, new CubeDeformation(0.028F)).texOffs(48, 101)
						.addBox(10.0F, -30.0F, -11.0F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.009F)).texOffs(40, 101).addBox(10.0F, -30.0F, 4.0F, 1.0F, 12.0F, 1.0F, new CubeDeformation(0.04F)).texOffs(44, 101)
						.addBox(-11.0F, -30.0F, 4.0F, 1.0F, 12.0F, 1.0F, new CubeDeformation(0.021F)).texOffs(304, 117).addBox(-11.0F, -30.0F, 4.0F, 22.0F, 1.0F, 1.0F, new CubeDeformation(0.002F)).texOffs(32, 101)
						.addBox(10.0F, -31.0F, 24.0F, 1.0F, 14.0F, 1.0F, new CubeDeformation(0.033F)).texOffs(36, 101).addBox(-11.0F, -31.0F, 24.0F, 1.0F, 14.0F, 1.0F, new CubeDeformation(0.013F)).texOffs(74, 58)
						.addBox(10.0F, -31.0F, 6.0F, 1.0F, 7.0F, 18.0F, new CubeDeformation(0.044F)).texOffs(112, 58).addBox(-11.0F, -31.0F, 6.0F, 1.0F, 7.0F, 18.0F, new CubeDeformation(0.025F)).texOffs(378, 0)
						.addBox(10.0F, -19.0F, 4.0F, 1.0F, 7.0F, 22.0F, new CubeDeformation(0.006F)).texOffs(424, 0).addBox(-11.0F, -19.0F, 4.0F, 1.0F, 7.0F, 22.0F, new CubeDeformation(0.037F)).texOffs(28, 117)
						.addBox(-11.0F, -19.0F, 25.0F, 22.0F, 7.0F, 1.0F, new CubeDeformation(0.018F)).texOffs(204, 101).addBox(-9.0F, -13.0F, -4.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.049F)).texOffs(426, 101)
						.addBox(-9.0F, -20.0F, 2.0F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.03F)).texOffs(236, 101).addBox(1.0F, -13.0F, -4.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.011F)).texOffs(446, 101)
						.addBox(1.0F, -20.0F, 2.0F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.042F)).texOffs(268, 101).addBox(-9.0F, -13.0F, 12.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.022F)).texOffs(466, 101)
						.addBox(-9.0F, -20.0F, 18.0F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.003F)).texOffs(300, 101).addBox(1.0F, -13.0F, 12.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.034F)).texOffs(486, 101)
						.addBox(1.0F, -20.0F, 18.0F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.015F)).texOffs(222, 117).addBox(-8.0F, -21.0F, -8.0F, 6.0F, 1.0F, 3.0F, new CubeDeformation(0.046F)).texOffs(324, 83)
						.addBox(10.0F, -14.0F, -25.0F, 6.0F, 2.0F, 14.0F, new CubeDeformation(0.027F)).texOffs(364, 83).addBox(-16.0F, -14.0F, -25.0F, 6.0F, 2.0F, 14.0F, new CubeDeformation(0.008F)).texOffs(404, 83)
						.addBox(10.0F, -14.0F, 10.0F, 6.0F, 2.0F, 14.0F, new CubeDeformation(0.039F)).texOffs(444, 83).addBox(-16.0F, -14.0F, 10.0F, 6.0F, 2.0F, 14.0F, new CubeDeformation(0.02F)).texOffs(210, 58)
						.addBox(11.0F, -9.0F, -9.0F, 3.0F, 1.0F, 17.0F, new CubeDeformation(0.001F)).texOffs(250, 58).addBox(-14.0F, -9.0F, -9.0F, 3.0F, 1.0F, 17.0F, new CubeDeformation(0.031F)).texOffs(146, 117)
						.addBox(-12.0F, -10.0F, -31.0F, 24.0F, 3.0F, 3.0F, new CubeDeformation(0.012F)).texOffs(200, 117).addBox(-4.0F, -12.0F, -31.0F, 8.0F, 2.0F, 3.0F, new CubeDeformation(0.043F)).texOffs(0, 101)
						.addBox(-6.0F, -20.0F, 26.0F, 12.0F, 12.0F, 4.0F, new CubeDeformation(0.024F)).texOffs(108, 117).addBox(-3.0F, -17.0F, 30.0F, 6.0F, 6.0F, 1.0F, new CubeDeformation(0.005F)).texOffs(332, 101)
						.addBox(8.0F, -19.0F, 27.0F, 4.0F, 7.0F, 3.0F, new CubeDeformation(0.036F)).texOffs(350, 117).addBox(9.0F, -20.0F, 28.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.017F)).texOffs(346, 101)
						.addBox(-12.0F, -19.0F, 27.0F, 4.0F, 7.0F, 3.0F, new CubeDeformation(0.048F)).texOffs(356, 117).addBox(-11.0F, -20.0F, 28.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.029F)).texOffs(240, 117)
						.addBox(12.0F, -23.0F, -10.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.01F)).texOffs(250, 117).addBox(-16.0F, -23.0F, -10.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.04F)).texOffs(360, 101)
						.addBox(8.0F, -9.0F, 22.0F, 2.0F, 2.0F, 8.0F, new CubeDeformation(0.021F)).texOffs(150, 58).addBox(-11.0F, -40.0F, 22.0F, 1.0F, 22.0F, 1.0F, new CubeDeformation(0.002F)).texOffs(288, 117)
						.addBox(8.0F, -11.0F, 26.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.033F)).texOffs(296, 117).addBox(-11.0F, -11.0F, 26.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.014F)).texOffs(0, 117)
						.addBox(-9.0F, -20.0F, -24.0F, 6.0F, 1.0F, 8.0F, new CubeDeformation(0.045F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition glass0 = hull.addOrReplaceChild("glass0",
				CubeListBuilder.create().texOffs(380, 101).addBox(-11.0F, -29.0F, -11.0F, 22.0F, 9.0F, 1.0F, new CubeDeformation(0.026F)).texOffs(52, 101).addBox(-11.0F, -30.0F, -11.0F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.007F))
						.texOffs(362, 117).addBox(-11.0F, -30.0F, -11.0F, 22.0F, 1.0F, 1.0F, new CubeDeformation(0.038F)).texOffs(264, 0).addBox(-11.0F, -32.0F, -10.0F, 22.0F, 1.0F, 35.0F, new CubeDeformation(0.019F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition door0 = hull.addOrReplaceChild("door0",
				CubeListBuilder.create().texOffs(154, 58).addBox(0.0F, 0.0F, 0.0F, 1.0F, 8.0F, 13.0F, new CubeDeformation(0.05F)).texOffs(260, 117).addBox(1.0F, 3.0F, 9.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.03F)),
				PartPose.offset(11.0F, -19.0F, -9.0F));
		PartDefinition door1 = hull.addOrReplaceChild("door1",
				CubeListBuilder.create().texOffs(182, 58).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 8.0F, 13.0F, new CubeDeformation(0.011F)).texOffs(268, 117).addBox(-2.0F, 3.0F, 9.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.042F)),
				PartPose.offset(-11.0F, -19.0F, -9.0F));
		PartDefinition steer0 = hull.addOrReplaceChild("steer0", CubeListBuilder.create().texOffs(290, 58).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.023F)).texOffs(312, 58)
				.addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.004F)).texOffs(56, 101).addBox(-3.0F, -3.0F, -3.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.035F)), PartPose.offset(13.0F, -6.0F, -18.0F));
		PartDefinition steer0b = steer0.addOrReplaceChild("steer0b",
				CubeListBuilder.create().texOffs(346, 58).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.016F)).texOffs(368, 58).addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.047F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition steer1 = hull.addOrReplaceChild("steer1", CubeListBuilder.create().texOffs(402, 58).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.028F)).texOffs(424, 58)
				.addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.009F)).texOffs(82, 101).addBox(-3.0F, -3.0F, -3.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.039F)), PartPose.offset(-13.0F, -6.0F, -18.0F));
		PartDefinition steer1b = steer1.addOrReplaceChild("steer1b",
				CubeListBuilder.create().texOffs(458, 58).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.02F)).texOffs(0, 83).addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.001F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel0 = hull.addOrReplaceChild("wheel0", CubeListBuilder.create().texOffs(34, 83).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.032F)).texOffs(56, 83)
				.addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.013F)).texOffs(108, 101).addBox(-3.0F, -3.0F, -3.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.044F)), PartPose.offset(13.0F, -6.0F, 17.0F));
		PartDefinition wheel0b = wheel0.addOrReplaceChild("wheel0b",
				CubeListBuilder.create().texOffs(90, 83).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.025F)).texOffs(112, 83).addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.006F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel1 = hull.addOrReplaceChild("wheel1", CubeListBuilder.create().texOffs(146, 83).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.037F)).texOffs(168, 83)
				.addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.018F)).texOffs(134, 101).addBox(-3.0F, -3.0F, -3.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.048F)), PartPose.offset(-13.0F, -6.0F, 17.0F));
		PartDefinition wheel1b = wheel1.addOrReplaceChild("wheel1b",
				CubeListBuilder.create().texOffs(202, 83).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.029F)).texOffs(224, 83).addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.01F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 512, 128);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}