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

// Made with Blockbench 5.2.4
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports
public class ModelLampMoth extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_lamp_moth"), "main");
	public final ModelPart moth;
	public final ModelPart body;
	public final ModelPart wing_r;
	public final ModelPart wing_r2;
	public final ModelPart wing_l;
	public final ModelPart wing_l2;

	public ModelLampMoth(ModelPart root) {
		super(root);
		this.moth = root.getChild("moth");
		this.body = this.moth.getChild("body");
		this.wing_r = this.body.getChild("wing_r");
		this.wing_r2 = this.wing_r.getChild("wing_r2");
		this.wing_l = this.body.getChild("wing_l");
		this.wing_l2 = this.wing_l.getChild("wing_l2");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition moth = partdefinition.addOrReplaceChild("moth", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = moth.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(88, 0).addBox(-2.5F, -2.5F, -4.0F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(108, 0).addBox(-2.0F, -2.0F, 1.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(40, 19)
						.addBox(-1.5F, -1.5F, 4.8F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(104, 10).addBox(-2.0F, -2.0F, -6.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(118, 19)
						.addBox(-2.8F, -1.6F, -6.4F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(12, 25).addBox(0.8F, -1.6F, -6.4F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(36, 25)
						.addBox(-1.6F, -2.3F, 1.6F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(44, 25).addBox(-1.6F, -2.3F, 3.6F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(52, 25)
						.addBox(-1.6F, -2.3F, 5.6F, 3.0F, 1.0F, 1.0F, new CubeDeformation(-0.04F)),
				PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, -0.2443F, 0.0F, 0.0F));
		PartDefinition body_r1 = body.addOrReplaceChild("body_r1", CubeListBuilder.create().texOffs(118, 10).addBox(-0.7F, -3.0F, -1.0F, 1.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.2F, -2.0F, -5.0F, 0.6981F, 0.0F, -0.4538F));
		PartDefinition body_r2 = body.addOrReplaceChild("body_r2", CubeListBuilder.create().texOffs(124, 0).addBox(-0.5F, 0.0F, -0.6F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.2F)),
				PartPose.offsetAndRotation(-1.6F, 1.6F, -3.0F, 0.1745F, 0.0F, 0.3142F));
		PartDefinition body_r3 = body.addOrReplaceChild("body_r3", CubeListBuilder.create().texOffs(124, 10).addBox(-0.5F, 0.0F, 1.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.2F)),
				PartPose.offsetAndRotation(-1.6F, 1.6F, -3.0F, 0.0F, 0.0F, 0.3142F));
		PartDefinition body_r4 = body.addOrReplaceChild("body_r4", CubeListBuilder.create().texOffs(20, 25).addBox(-0.5F, 0.0F, 2.6F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.2F)),
				PartPose.offsetAndRotation(-1.6F, 1.6F, -3.0F, -0.1745F, 0.0F, 0.3142F));
		PartDefinition body_r5 = body.addOrReplaceChild("body_r5", CubeListBuilder.create().texOffs(52, 19).addBox(-0.3F, -3.0F, -1.0F, 1.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.2F, -2.0F, -5.0F, 0.6981F, 0.0F, 0.4538F));
		PartDefinition body_r6 = body.addOrReplaceChild("body_r6", CubeListBuilder.create().texOffs(24, 25).addBox(-0.5F, 0.0F, -0.6F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.2F)),
				PartPose.offsetAndRotation(1.6F, 1.6F, -3.0F, 0.1745F, 0.0F, -0.3142F));
		PartDefinition body_r7 = body.addOrReplaceChild("body_r7", CubeListBuilder.create().texOffs(28, 25).addBox(-0.5F, 0.0F, 1.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.2F)), PartPose.offsetAndRotation(1.6F, 1.6F, -3.0F, 0.0F, 0.0F, -0.3142F));
		PartDefinition body_r8 = body.addOrReplaceChild("body_r8", CubeListBuilder.create().texOffs(32, 25).addBox(-0.5F, 0.0F, 2.6F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.2F)),
				PartPose.offsetAndRotation(1.6F, 1.6F, -3.0F, -0.1745F, 0.0F, -0.3142F));
		PartDefinition wing_r = body
				.addOrReplaceChild(
						"wing_r", CubeListBuilder.create().texOffs(0, 0).addBox(-13.0F, -0.5F, -7.0F, 13.0F, 1.0F, 9.0F, new CubeDeformation(-0.2F)).texOffs(68, 10).addBox(-15.0F, -0.5F, -6.0F, 3.0F, 1.0F, 6.0F, new CubeDeformation(-0.1F))
								.texOffs(82, 19).addBox(-10.0F, -0.8F, -5.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(-0.05F)).texOffs(0, 19).addBox(-11.0F, -0.7F, -6.0F, 5.0F, 1.0F, 5.0F, new CubeDeformation(-0.1F)),
						PartPose.offset(-2.0F, -2.0F, -2.0F));
		PartDefinition wing_r2 = wing_r.addOrReplaceChild("wing_r2", CubeListBuilder.create().texOffs(0, 10).addBox(-9.0F, -0.4F, 0.6F, 9.0F, 1.0F, 8.0F, new CubeDeformation(-0.24F)).texOffs(94, 19)
				.addBox(-6.0F, -0.7F, 3.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(-0.1F)).texOffs(58, 19).addBox(-5.0F, -0.4F, 8.0F, 2.0F, 1.0F, 4.0F, new CubeDeformation(-0.19F)), PartPose.offset(0.0F, 0.0F, 1.0F));
		PartDefinition wing_l = body
				.addOrReplaceChild(
						"wing_l", CubeListBuilder.create().texOffs(44, 0).addBox(0.0F, -0.5F, -7.0F, 13.0F, 1.0F, 9.0F, new CubeDeformation(-0.2F)).texOffs(86, 10).addBox(12.0F, -0.5F, -6.0F, 3.0F, 1.0F, 6.0F, new CubeDeformation(-0.1F))
								.texOffs(106, 19).addBox(7.0F, -0.8F, -5.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(-0.05F)).texOffs(20, 19).addBox(6.0F, -0.7F, -6.0F, 5.0F, 1.0F, 5.0F, new CubeDeformation(-0.1F)),
						PartPose.offset(2.0F, -2.0F, -2.0F));
		PartDefinition wing_l2 = wing_l.addOrReplaceChild("wing_l2", CubeListBuilder.create().texOffs(34, 10).addBox(0.0F, -0.4F, 0.6F, 9.0F, 1.0F, 8.0F, new CubeDeformation(-0.24F)).texOffs(0, 25)
				.addBox(3.0F, -0.7F, 3.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(-0.1F)).texOffs(70, 19).addBox(3.0F, -0.4F, 8.0F, 2.0F, 1.0F, 4.0F, new CubeDeformation(-0.19F)), PartPose.offset(0.0F, 0.0F, 1.0F));
		return LayerDefinition.create(meshdefinition, 128, 64);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}