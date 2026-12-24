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
public class ModelCoolantEel extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_coolant_eel"), "main");
	public final ModelPart eel;
	public final ModelPart head;
	public final ModelPart jaw;
	public final ModelPart seg0;
	public final ModelPart seg1;
	public final ModelPart seg2;
	public final ModelPart seg3;
	public final ModelPart seg4;
	public final ModelPart seg5;
	public final ModelPart seg6;

	public ModelCoolantEel(ModelPart root) {
		super(root);
		this.eel = root.getChild("eel");
		this.head = this.eel.getChild("head");
		this.jaw = this.head.getChild("jaw");
		this.seg0 = this.head.getChild("seg0");
		this.seg1 = this.seg0.getChild("seg1");
		this.seg2 = this.seg1.getChild("seg2");
		this.seg3 = this.seg2.getChild("seg3");
		this.seg4 = this.seg3.getChild("seg4");
		this.seg5 = this.seg4.getChild("seg5");
		this.seg6 = this.seg5.getChild("seg6");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition eel = partdefinition.addOrReplaceChild("eel", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition head = eel.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(12, 0).addBox(-3.0F, -3.0F, -7.0F, 6.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(86, 26).addBox(-2.5F, -2.0F, -10.0F, 5.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(122, 15)
						.addBox(-3.4F, -2.0F, -5.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(118, 35).addBox(2.4F, -2.0F, -5.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(0, 40)
						.addBox(-2.0F, 0.8F, -9.8F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -5.0F, -12.0F));
		PartDefinition head_r1 = head.addOrReplaceChild("head_r1", CubeListBuilder.create().texOffs(70, 26).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 4.0F, 3.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(-2.6F, 0.0F, 1.0F, 0.0F, -0.4189F, 0.0F));
		PartDefinition head_r2 = head.addOrReplaceChild("head_r2", CubeListBuilder.create().texOffs(78, 26).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 4.0F, 3.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(2.6F, 0.0F, 1.0F, 0.0F, 0.4189F, 0.0F));
		PartDefinition jaw = head.addOrReplaceChild("jaw",
				CubeListBuilder.create().texOffs(44, 15).addBox(-2.5F, 0.0F, -7.4F, 5.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(12, 40).addBox(-2.0F, -0.8F, -7.2F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offset(0.0F, 1.6F, -2.0F));
		PartDefinition seg0 = head.addOrReplaceChild("seg0", CubeListBuilder.create().texOffs(40, 0).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(112, 0)
				.addBox(-0.5F, -6.0F, 0.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(102, 26).addBox(-3.3F, -0.5F, 1.0F, 7.0F, 1.0F, 4.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, 0.0F, 1.0F));
		PartDefinition seg1 = seg0.addOrReplaceChild("seg1", CubeListBuilder.create().texOffs(64, 0).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.06F)).texOffs(108, 15)
				.addBox(-0.5F, -6.0F, 0.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.12F)).texOffs(0, 35).addBox(-3.3F, -0.5F, 1.0F, 7.0F, 1.0F, 4.0F, new CubeDeformation(-0.14F)), PartPose.offset(0.0F, 0.0F, 5.7F));
		PartDefinition seg2 = seg1.addOrReplaceChild("seg2", CubeListBuilder.create().texOffs(88, 0).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.12F)).texOffs(0, 26)
				.addBox(-0.5F, -6.0F, 0.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.18F)).texOffs(22, 35).addBox(-3.3F, -0.5F, 1.0F, 7.0F, 1.0F, 4.0F, new CubeDeformation(-0.08F)), PartPose.offset(0.0F, 0.0F, 5.7F));
		PartDefinition seg3 = seg2.addOrReplaceChild("seg3", CubeListBuilder.create().texOffs(0, 15).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(14, 26)
				.addBox(-0.5F, -5.5F, 0.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.12F)).texOffs(44, 35).addBox(-2.8F, -0.5F, 1.0F, 6.0F, 1.0F, 4.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, 0.0F, 5.7F));
		PartDefinition seg4 = seg3.addOrReplaceChild("seg4", CubeListBuilder.create().texOffs(22, 15).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.06F)).texOffs(28, 26)
				.addBox(-0.5F, -5.5F, 0.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.18F)).texOffs(64, 35).addBox(-2.8F, -0.5F, 1.0F, 6.0F, 1.0F, 4.0F, new CubeDeformation(-0.14F)), PartPose.offset(0.0F, 0.0F, 5.7F));
		PartDefinition seg5 = seg4.addOrReplaceChild("seg5", CubeListBuilder.create().texOffs(70, 15).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(42, 26)
				.addBox(-0.5F, -4.0F, 0.0F, 1.0F, 2.0F, 6.0F, new CubeDeformation(0.12F)).texOffs(84, 35).addBox(-2.3F, -0.5F, 1.0F, 5.0F, 1.0F, 4.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, 0.0F, 5.7F));
		PartDefinition seg6 = seg5.addOrReplaceChild("seg6",
				CubeListBuilder.create().texOffs(90, 15).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(56, 26).addBox(-0.5F, -3.5F, 0.0F, 1.0F, 2.0F, 6.0F, new CubeDeformation(0.18F)).texOffs(102, 35)
						.addBox(-1.8F, -0.5F, 1.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(-0.2F)).texOffs(0, 0).addBox(-0.5F, -5.0F, 3.0F, 1.0F, 10.0F, 5.0F, new CubeDeformation(0.05F)),
				PartPose.offset(0.0F, 0.0F, 5.7F));
		return LayerDefinition.create(meshdefinition, 128, 96);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}