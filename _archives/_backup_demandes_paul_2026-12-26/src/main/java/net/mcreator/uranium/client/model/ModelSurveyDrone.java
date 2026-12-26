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
public class ModelSurveyDrone extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_survey_drone"), "main");
	public final ModelPart drone;
	public final ModelPart body;
	public final ModelPart eye;
	public final ModelPart rot0;
	public final ModelPart rot1;
	public final ModelPart rot2;
	public final ModelPart rot3;
	public final ModelPart probe;

	public ModelSurveyDrone(ModelPart root) {
		super(root);
		this.drone = root.getChild("drone");
		this.body = this.drone.getChild("body");
		this.eye = this.body.getChild("eye");
		this.rot0 = this.body.getChild("rot0");
		this.rot1 = this.body.getChild("rot1");
		this.rot2 = this.body.getChild("rot2");
		this.rot3 = this.body.getChild("rot3");
		this.probe = this.body.getChild("probe");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition drone = partdefinition.addOrReplaceChild("drone", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = drone.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -3.0F, -4.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(32, 0).addBox(-5.0F, -2.0F, -3.0F, 10.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(36, 14)
						.addBox(-3.0F, -4.0F, -3.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(60, 14).addBox(-2.5F, 3.0F, -2.5F, 5.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(32, 24)
						.addBox(-4.2F, -0.4F, 1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.06F)).texOffs(38, 24).addBox(3.2F, -0.4F, 1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.06F)).texOffs(44, 24)
						.addBox(-1.0F, -3.4F, 3.6F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(124, 0).addBox(1.6F, -9.0F, 1.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(50, 24)
						.addBox(1.2F, -10.0F, 0.6F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(0.0F, -10.0F, 0.0F));
		PartDefinition body_r1 = body.addOrReplaceChild("body_r1", CubeListBuilder.create().texOffs(20, 28).addBox(-6.3F, -1.5F, -0.5F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -3.3F, 0.0F, -0.4049F, 0.0F));
		PartDefinition body_r2 = body.addOrReplaceChild("body_r2", CubeListBuilder.create().texOffs(34, 28).addBox(1.0F, -1.5F, -0.5F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -3.3F, 0.0F, 0.4049F, 0.0F));
		PartDefinition body_r3 = body.addOrReplaceChild("body_r3", CubeListBuilder.create().texOffs(48, 28).addBox(-6.3F, -1.5F, -0.5F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 3.3F, 0.0F, 0.4049F, 0.0F));
		PartDefinition body_r4 = body.addOrReplaceChild("body_r4", CubeListBuilder.create().texOffs(62, 28).addBox(1.0F, -1.5F, -0.5F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 3.3F, 0.0F, -0.4049F, 0.0F));
		PartDefinition eye = body.addOrReplaceChild("eye", CubeListBuilder.create().texOffs(20, 14).addBox(-2.5F, -2.5F, -1.6F, 5.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(118, 14)
				.addBox(-1.5F, -1.5F, -2.4F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(100, 14).addBox(-3.0F, -3.4F, -2.0F, 6.0F, 1.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, 0.0F, -3.6F));
		PartDefinition rot0 = body.addOrReplaceChild("rot0", CubeListBuilder.create().texOffs(0, 24).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(62, 24)
				.addBox(-4.5F, -0.6F, -0.5F, 9.0F, 1.0F, 1.0F, new CubeDeformation(-0.25F)).texOffs(64, 0).addBox(-0.5F, -0.6F, -4.5F, 1.0F, 1.0F, 9.0F, new CubeDeformation(-0.19F)), PartPose.offset(-7.0F, -2.4F, -6.0F));
		PartDefinition rot1 = body.addOrReplaceChild("rot1", CubeListBuilder.create().texOffs(8, 24).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(82, 24)
				.addBox(-4.5F, -0.6F, -0.5F, 9.0F, 1.0F, 1.0F, new CubeDeformation(-0.25F)).texOffs(84, 0).addBox(-0.5F, -0.6F, -4.5F, 1.0F, 1.0F, 9.0F, new CubeDeformation(-0.19F)), PartPose.offset(7.0F, -2.4F, -6.0F));
		PartDefinition rot2 = body.addOrReplaceChild("rot2", CubeListBuilder.create().texOffs(16, 24).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(102, 24)
				.addBox(-4.5F, -0.6F, -0.5F, 9.0F, 1.0F, 1.0F, new CubeDeformation(-0.25F)).texOffs(104, 0).addBox(-0.5F, -0.6F, -4.5F, 1.0F, 1.0F, 9.0F, new CubeDeformation(-0.19F)), PartPose.offset(-7.0F, -2.4F, 6.0F));
		PartDefinition rot3 = body.addOrReplaceChild("rot3", CubeListBuilder.create().texOffs(24, 24).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(0, 28)
				.addBox(-4.5F, -0.6F, -0.5F, 9.0F, 1.0F, 1.0F, new CubeDeformation(-0.25F)).texOffs(0, 14).addBox(-0.5F, -0.6F, -4.5F, 1.0F, 1.0F, 9.0F, new CubeDeformation(-0.19F)), PartPose.offset(7.0F, -2.4F, 6.0F));
		PartDefinition probe = body.addOrReplaceChild("probe", CubeListBuilder.create().texOffs(92, 14).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(80, 14)
				.addBox(-1.5F, 2.6F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(58, 24).addBox(-0.5F, 4.4F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 4.0F, 0.0F));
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