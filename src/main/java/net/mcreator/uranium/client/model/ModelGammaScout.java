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
public class ModelGammaScout extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_gamma_scout"), "main");
	public final ModelPart hull;
	public final ModelPart nose;
	public final ModelPart turret;
	public final ModelPart gun;
	public final ModelPart steer0;
	public final ModelPart steer0b;
	public final ModelPart steer1;
	public final ModelPart steer1b;
	public final ModelPart wheel0;
	public final ModelPart wheel0b;
	public final ModelPart wheel1;
	public final ModelPart wheel1b;

	public ModelGammaScout(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.nose = this.hull.getChild("nose");
		this.turret = this.hull.getChild("turret");
		this.gun = this.turret.getChild("gun");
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
				CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -12.0F, -34.0F, 24.0F, 5.0F, 68.0F, new CubeDeformation(0.0F)).texOffs(184, 0).addBox(-15.0F, -23.0F, -22.0F, 30.0F, 11.0F, 46.0F, new CubeDeformation(0.031F)).texOffs(336, 0)
						.addBox(-11.0F, -28.0F, -12.0F, 22.0F, 5.0F, 32.0F, new CubeDeformation(0.012F)).texOffs(216, 99).addBox(-13.0F, -20.0F, -34.0F, 26.0F, 8.0F, 13.0F, new CubeDeformation(0.043F)).texOffs(72, 73)
						.addBox(15.0F, -19.0F, -8.0F, 2.0F, 7.0F, 18.0F, new CubeDeformation(0.024F)).texOffs(112, 73).addBox(-17.0F, -19.0F, -8.0F, 2.0F, 7.0F, 18.0F, new CubeDeformation(0.004F)).texOffs(488, 123)
						.addBox(9.0F, -19.0F, -35.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.035F)).texOffs(498, 123).addBox(-13.0F, -19.0F, -35.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.016F)).texOffs(426, 123)
						.addBox(-14.0F, -11.0F, -37.0F, 28.0F, 3.0F, 3.0F, new CubeDeformation(0.047F)).texOffs(0, 137).addBox(-9.0F, -26.0F, -15.0F, 7.0F, 3.0F, 1.0F, new CubeDeformation(0.028F)).texOffs(16, 137)
						.addBox(2.0F, -26.0F, -15.0F, 7.0F, 3.0F, 1.0F, new CubeDeformation(0.009F)).texOffs(192, 123).addBox(11.0F, -26.0F, -6.0F, 1.0F, 3.0F, 7.0F, new CubeDeformation(0.04F)).texOffs(208, 123)
						.addBox(-12.0F, -26.0F, -6.0F, 1.0F, 3.0F, 7.0F, new CubeDeformation(0.021F)).texOffs(248, 123).addBox(-8.0F, -22.0F, 24.0F, 16.0F, 8.0F, 1.0F, new CubeDeformation(0.002F)).texOffs(32, 137)
						.addBox(10.0F, -18.0F, 25.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.033F)).texOffs(42, 137).addBox(-14.0F, -18.0F, 25.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.013F)).texOffs(224, 123)
						.addBox(11.0F, -30.0F, 14.0F, 3.0F, 7.0F, 3.0F, new CubeDeformation(0.044F)).texOffs(236, 123).addBox(-14.0F, -30.0F, 14.0F, 3.0F, 7.0F, 3.0F, new CubeDeformation(0.025F)).texOffs(500, 0)
						.addBox(-13.0F, -49.0F, 20.0F, 1.0F, 26.0F, 1.0F, new CubeDeformation(0.006F)).texOffs(294, 99).addBox(12.0F, -41.0F, 20.0F, 1.0F, 18.0F, 1.0F, new CubeDeformation(0.037F)).texOffs(54, 123)
						.addBox(12.0F, -27.0F, 4.0F, 3.0F, 3.0F, 8.0F, new CubeDeformation(0.018F)).texOffs(76, 123).addBox(-15.0F, -27.0F, 4.0F, 3.0F, 3.0F, 8.0F, new CubeDeformation(0.049F)).texOffs(282, 123)
						.addBox(-6.0F, -28.0F, 13.0F, 12.0F, 2.0F, 7.0F, new CubeDeformation(0.03F)).texOffs(98, 123).addBox(-14.0F, -23.0F, 6.0F, 6.0F, 1.0F, 10.0F, new CubeDeformation(0.011F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition nose = hull.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(298, 99).addBox(-13.0F, 0.0F, 0.0F, 26.0F, 2.0F, 15.0F, new CubeDeformation(0.042F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -34.0F, 0.5585F, 0.0F, 0.0F));
		PartDefinition turret = hull.addOrReplaceChild("turret",
				CubeListBuilder.create().texOffs(0, 73).addBox(-9.0F, -8.0F, -9.0F, 18.0F, 8.0F, 18.0F, new CubeDeformation(0.022F)).texOffs(0, 123).addBox(-7.0F, -9.0F, -6.0F, 14.0F, 1.0F, 13.0F, new CubeDeformation(0.003F)).texOffs(370, 123)
						.addBox(-6.0F, -11.0F, -2.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.034F)).texOffs(410, 123).addBox(3.0F, -12.0F, -4.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.015F)).texOffs(52, 137)
						.addBox(3.0F, -11.0F, -5.0F, 4.0F, 2.0F, 1.0F, new CubeDeformation(0.046F)).texOffs(130, 123).addBox(9.0F, -6.0F, -7.0F, 2.0F, 3.0F, 8.0F, new CubeDeformation(0.027F)).texOffs(150, 123)
						.addBox(-11.0F, -6.0F, -7.0F, 2.0F, 3.0F, 8.0F, new CubeDeformation(0.008F)).texOffs(320, 123).addBox(-6.0F, -6.0F, 9.0F, 12.0F, 5.0F, 4.0F, new CubeDeformation(0.039F)),
				PartPose.offset(0.0F, -28.0F, 2.0F));
		PartDefinition gun = turret
				.addOrReplaceChild("gun",
						CubeListBuilder.create().texOffs(170, 123).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 6.0F, 5.0F, new CubeDeformation(0.02F)).texOffs(444, 0).addBox(-1.0F, -1.0F, -30.0F, 2.0F, 2.0F, 26.0F, new CubeDeformation(0.001F))
								.texOffs(394, 123).addBox(-2.0F, -2.0F, -34.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.031F)).texOffs(352, 123).addBox(-2.0F, -2.0F, -14.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.012F)),
						PartPose.offset(0.0F, -4.0F, -9.0F));
		PartDefinition steer0 = hull.addOrReplaceChild("steer0", CubeListBuilder.create().texOffs(152, 73).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.043F)).texOffs(180, 73)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.024F)).texOffs(380, 99).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.005F)), PartPose.offset(15.0F, -8.0F, -22.0F));
		PartDefinition steer0b = steer0.addOrReplaceChild("steer0b",
				CubeListBuilder.create().texOffs(224, 73).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.036F)).texOffs(252, 73).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.017F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition steer1 = hull.addOrReplaceChild("steer1", CubeListBuilder.create().texOffs(296, 73).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.048F)).texOffs(324, 73)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.029F)).texOffs(412, 99).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.01F)), PartPose.offset(-15.0F, -8.0F, -22.0F));
		PartDefinition steer1b = steer1.addOrReplaceChild("steer1b",
				CubeListBuilder.create().texOffs(368, 73).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.04F)).texOffs(396, 73).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.021F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel0 = hull.addOrReplaceChild("wheel0", CubeListBuilder.create().texOffs(440, 73).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.002F)).texOffs(468, 73)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.033F)).texOffs(444, 99).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.014F)), PartPose.offset(15.0F, -8.0F, 18.0F));
		PartDefinition wheel0b = wheel0.addOrReplaceChild("wheel0b",
				CubeListBuilder.create().texOffs(0, 99).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.045F)).texOffs(28, 99).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.026F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel1 = hull.addOrReplaceChild("wheel1", CubeListBuilder.create().texOffs(72, 99).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.007F)).texOffs(100, 99)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.038F)).texOffs(476, 99).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.019F)), PartPose.offset(-15.0F, -8.0F, 18.0F));
		PartDefinition wheel1b = wheel1.addOrReplaceChild("wheel1b",
				CubeListBuilder.create().texOffs(144, 99).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.05F)).texOffs(172, 99).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.03F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 512, 160);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}