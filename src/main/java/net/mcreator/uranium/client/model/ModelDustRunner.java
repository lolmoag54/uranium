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
public class ModelDustRunner extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_dust_runner"), "main");
	public final ModelPart hull;
	public final ModelPart glass0;
	public final ModelPart steer0;
	public final ModelPart steer0b;
	public final ModelPart steer1;
	public final ModelPart steer1b;
	public final ModelPart wheel0;
	public final ModelPart wheel0b;
	public final ModelPart wheel1;
	public final ModelPart wheel1b;

	public ModelDustRunner(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.glass0 = this.hull.getChild("glass0");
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
				CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -11.0F, -25.0F, 24.0F, 4.0F, 50.0F, new CubeDeformation(0.0F)).texOffs(268, 0).addBox(-11.0F, -18.0F, -24.0F, 22.0F, 7.0F, 17.0F, new CubeDeformation(0.031F)).texOffs(108, 72)
						.addBox(-12.0F, -19.0F, -8.0F, 24.0F, 8.0F, 2.0F, new CubeDeformation(0.012F)).texOffs(470, 72).addBox(-9.0F, -17.0F, -25.0F, 18.0F, 5.0F, 1.0F, new CubeDeformation(0.043F)).texOffs(0, 84)
						.addBox(6.0F, -17.0F, -26.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.024F)).texOffs(12, 84).addBox(-10.0F, -17.0F, -26.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.004F)).texOffs(148, 0)
						.addBox(11.0F, -18.0F, -6.0F, 2.0F, 7.0F, 28.0F, new CubeDeformation(0.035F)).texOffs(208, 0).addBox(-13.0F, -18.0F, -6.0F, 2.0F, 7.0F, 28.0F, new CubeDeformation(0.016F)).texOffs(288, 72)
						.addBox(-13.0F, -18.0F, 21.0F, 26.0F, 7.0F, 2.0F, new CubeDeformation(0.047F)).texOffs(24, 84).addBox(-11.0F, -8.0F, -26.0F, 22.0F, 3.0F, 2.0F, new CubeDeformation(0.028F)).texOffs(72, 84)
						.addBox(-11.0F, -8.0F, 24.0F, 22.0F, 3.0F, 2.0F, new CubeDeformation(0.009F)).texOffs(120, 84).addBox(9.0F, -16.0F, 23.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.04F)).texOffs(128, 84)
						.addBox(-12.0F, -16.0F, 23.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.021F)).texOffs(78, 72).addBox(11.0F, -28.0F, -7.0F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.002F)).texOffs(450, 54)
						.addBox(11.0F, -30.0F, 8.0F, 1.0F, 14.0F, 1.0F, new CubeDeformation(0.033F)).texOffs(454, 54).addBox(-12.0F, -30.0F, 8.0F, 1.0F, 14.0F, 1.0F, new CubeDeformation(0.013F)).texOffs(154, 84)
						.addBox(-12.0F, -31.0F, 8.0F, 24.0F, 1.0F, 1.0F, new CubeDeformation(0.044F)).texOffs(160, 72).addBox(2.0F, -13.0F, -6.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.025F)).texOffs(192, 72)
						.addBox(-10.0F, -13.0F, -6.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.006F)).texOffs(224, 72).addBox(2.0F, -13.0F, 9.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.037F)).texOffs(256, 72)
						.addBox(-10.0F, -13.0F, 9.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.018F)).texOffs(344, 72).addBox(2.0F, -20.0F, 1.0F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.049F)).texOffs(364, 72)
						.addBox(-10.0F, -20.0F, 1.0F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.03F)).texOffs(384, 72).addBox(2.0F, -20.0F, 16.0F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.011F)).texOffs(404, 72)
						.addBox(-10.0F, -20.0F, 16.0F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.042F)).texOffs(136, 84).addBox(-9.0F, -19.0F, -5.0F, 6.0F, 1.0F, 3.0F, new CubeDeformation(0.022F)).texOffs(314, 54)
						.addBox(12.0F, -14.0F, -23.0F, 4.0F, 3.0F, 13.0F, new CubeDeformation(0.003F)).texOffs(348, 54).addBox(-16.0F, -14.0F, -23.0F, 4.0F, 3.0F, 13.0F, new CubeDeformation(0.034F)).texOffs(382, 54)
						.addBox(12.0F, -14.0F, 9.0F, 4.0F, 3.0F, 13.0F, new CubeDeformation(0.015F)).texOffs(416, 54).addBox(-16.0F, -14.0F, 9.0F, 4.0F, 3.0F, 13.0F, new CubeDeformation(0.046F)).texOffs(82, 72)
						.addBox(-4.0F, -19.0F, 23.0F, 8.0F, 8.0F, 3.0F, new CubeDeformation(0.027F)).texOffs(458, 54).addBox(9.0F, -16.0F, -4.0F, 1.0F, 4.0F, 8.0F, new CubeDeformation(0.008F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition glass0 = hull.addOrReplaceChild("glass0", CubeListBuilder.create().texOffs(204, 84).addBox(-12.0F, -28.0F, -7.0F, 24.0F, 1.0F, 1.0F, new CubeDeformation(0.039F)).texOffs(424, 72)
				.addBox(-11.0F, -27.0F, -7.0F, 22.0F, 8.0F, 1.0F, new CubeDeformation(0.02F)).texOffs(104, 72).addBox(-12.0F, -28.0F, -7.0F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.001F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition steer0 = hull.addOrReplaceChild("steer0", CubeListBuilder.create().texOffs(346, 0).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.031F)).texOffs(368, 0)
				.addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.012F)).texOffs(476, 54).addBox(-3.0F, -3.0F, -3.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.043F)), PartPose.offset(13.0F, -6.0F, -17.0F));
		PartDefinition steer0b = steer0.addOrReplaceChild("steer0b",
				CubeListBuilder.create().texOffs(402, 0).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.024F)).texOffs(424, 0).addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.005F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition steer1 = hull.addOrReplaceChild("steer1", CubeListBuilder.create().texOffs(458, 0).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.036F)).texOffs(0, 54)
				.addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.017F)).texOffs(0, 72).addBox(-3.0F, -3.0F, -3.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.048F)), PartPose.offset(-13.0F, -6.0F, -17.0F));
		PartDefinition steer1b = steer1.addOrReplaceChild("steer1b",
				CubeListBuilder.create().texOffs(34, 54).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.029F)).texOffs(56, 54).addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.01F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel0 = hull.addOrReplaceChild("wheel0", CubeListBuilder.create().texOffs(90, 54).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.04F)).texOffs(112, 54)
				.addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.021F)).texOffs(26, 72).addBox(-3.0F, -3.0F, -3.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.002F)), PartPose.offset(13.0F, -6.0F, 15.0F));
		PartDefinition wheel0b = wheel0.addOrReplaceChild("wheel0b",
				CubeListBuilder.create().texOffs(146, 54).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.033F)).texOffs(168, 54).addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.014F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel1 = hull.addOrReplaceChild("wheel1", CubeListBuilder.create().texOffs(202, 54).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.045F)).texOffs(224, 54)
				.addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.026F)).texOffs(52, 72).addBox(-3.0F, -3.0F, -3.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.007F)), PartPose.offset(-13.0F, -6.0F, 15.0F));
		PartDefinition wheel1b = wheel1.addOrReplaceChild("wheel1b",
				CubeListBuilder.create().texOffs(258, 54).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.038F)).texOffs(280, 54).addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.019F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 512, 96);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}