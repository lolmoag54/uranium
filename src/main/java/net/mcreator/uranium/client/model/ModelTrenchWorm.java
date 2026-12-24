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
public class ModelTrenchWorm extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_trench_worm"), "main");
	public final ModelPart worm;
	public final ModelPart seg0;
	public final ModelPart seg1;
	public final ModelPart seg2;
	public final ModelPart seg3;
	public final ModelPart seg4;
	public final ModelPart seg5;
	public final ModelPart head;
	public final ModelPart jaw0;
	public final ModelPart jaw0b;
	public final ModelPart jaw1;
	public final ModelPart jaw1b;
	public final ModelPart jaw2;
	public final ModelPart jaw2b;
	public final ModelPart jaw3;
	public final ModelPart jaw3b;

	public ModelTrenchWorm(ModelPart root) {
		super(root);
		this.worm = root.getChild("worm");
		this.seg0 = this.worm.getChild("seg0");
		this.seg1 = this.seg0.getChild("seg1");
		this.seg2 = this.seg1.getChild("seg2");
		this.seg3 = this.seg2.getChild("seg3");
		this.seg4 = this.seg3.getChild("seg4");
		this.seg5 = this.seg4.getChild("seg5");
		this.head = this.seg5.getChild("head");
		this.jaw0 = this.head.getChild("jaw0");
		this.jaw0b = this.jaw0.getChild("jaw0b");
		this.jaw1 = this.head.getChild("jaw1");
		this.jaw1b = this.jaw1.getChild("jaw1b");
		this.jaw2 = this.head.getChild("jaw2");
		this.jaw2b = this.jaw2.getChild("jaw2b");
		this.jaw3 = this.head.getChild("jaw3");
		this.jaw3b = this.jaw3.getChild("jaw3b");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition worm = partdefinition.addOrReplaceChild("worm", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition worm_r1 = worm.addOrReplaceChild("worm_r1", CubeListBuilder.create().texOffs(100, 64).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 7.0F, 0.2443F, 0.0F, 0.0F));
		PartDefinition worm_r2 = worm.addOrReplaceChild("worm_r2", CubeListBuilder.create().texOffs(116, 0).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.4728F, 0.0F, 4.3644F, 0.1523F, 0.8976F, -0.191F));
		PartDefinition worm_r3 = worm.addOrReplaceChild("worm_r3", CubeListBuilder.create().texOffs(112, 64).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.8245F, 0.0F, -1.5576F, -0.0544F, 1.7952F, -0.2382F));
		PartDefinition worm_r4 = worm.addOrReplaceChild("worm_r4", CubeListBuilder.create().texOffs(116, 52).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.0372F, 0.0F, -6.3068F, -0.2201F, 2.6928F, -0.106F));
		PartDefinition worm_r5 = worm.addOrReplaceChild("worm_r5", CubeListBuilder.create().texOffs(0, 75).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.0372F, 0.0F, -6.3068F, -0.2201F, 3.5904F, 0.106F));
		PartDefinition worm_r6 = worm.addOrReplaceChild("worm_r6", CubeListBuilder.create().texOffs(88, 64).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.8245F, 0.0F, -1.5576F, -0.0544F, 4.488F, 0.2382F));
		PartDefinition worm_r7 = worm.addOrReplaceChild("worm_r7", CubeListBuilder.create().texOffs(12, 75).addBox(-1.5F, -3.0F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.4728F, 0.0F, 4.3644F, 0.1523F, 5.3856F, 0.191F));
		PartDefinition seg0 = worm.addOrReplaceChild("seg0",
				CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 9.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(36, 37).addBox(-5.5F, -8.4F, -5.5F, 11.0F, 2.0F, 11.0F, new CubeDeformation(0.02F)).texOffs(0, 81)
						.addBox(-4.0F, -5.0F, 4.4F, 8.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(24, 75).addBox(-5.5F, -4.6F, -1.5F, 1.0F, 2.0F, 3.0F, new CubeDeformation(-0.1F)).texOffs(32, 75)
						.addBox(4.5F, -4.6F, -1.5F, 1.0F, 2.0F, 3.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition seg1 = seg0.addOrReplaceChild("seg1",
				CubeListBuilder.create().texOffs(40, 0).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 9.0F, 10.0F, new CubeDeformation(0.06F)).texOffs(80, 37).addBox(-5.5F, -8.4F, -5.5F, 11.0F, 2.0F, 11.0F, new CubeDeformation(0.02F)).texOffs(18, 81)
						.addBox(-4.0F, -5.0F, 4.4F, 8.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(40, 75).addBox(-5.5F, -4.6F, -1.5F, 1.0F, 2.0F, 3.0F, new CubeDeformation(-0.1F)).texOffs(48, 75)
						.addBox(4.5F, -4.6F, -1.5F, 1.0F, 2.0F, 3.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, -8.4F, 0.0F, 0.0698F, 0.0F, 0.0F));
		PartDefinition seg2 = seg1.addOrReplaceChild("seg2",
				CubeListBuilder.create().texOffs(80, 0).addBox(-4.5F, -9.0F, -4.5F, 9.0F, 9.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(0, 52).addBox(-5.0F, -8.4F, -5.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.02F)).texOffs(36, 81)
						.addBox(-3.5F, -5.0F, 3.9F, 7.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(56, 75).addBox(-5.0F, -4.6F, -1.5F, 1.0F, 2.0F, 3.0F, new CubeDeformation(-0.1F)).texOffs(64, 75)
						.addBox(4.0F, -4.6F, -1.5F, 1.0F, 2.0F, 3.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, -8.4F, 0.0F, 0.1396F, 0.0F, 0.0F));
		PartDefinition seg3 = seg2.addOrReplaceChild("seg3",
				CubeListBuilder.create().texOffs(0, 19).addBox(-4.5F, -9.0F, -4.5F, 9.0F, 9.0F, 9.0F, new CubeDeformation(0.06F)).texOffs(40, 52).addBox(-5.0F, -8.4F, -5.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.02F)).texOffs(52, 81)
						.addBox(-3.5F, -5.0F, 3.9F, 7.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(72, 75).addBox(-5.0F, -4.6F, -1.5F, 1.0F, 2.0F, 3.0F, new CubeDeformation(-0.1F)).texOffs(80, 75)
						.addBox(4.0F, -4.6F, -1.5F, 1.0F, 2.0F, 3.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, -8.4F, 0.0F, 0.1745F, 0.0F, 0.0F));
		PartDefinition seg4 = seg3.addOrReplaceChild("seg4",
				CubeListBuilder.create().texOffs(36, 19).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 9.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(80, 52).addBox(-4.5F, -8.4F, -4.5F, 9.0F, 2.0F, 9.0F, new CubeDeformation(0.02F)).texOffs(68, 81)
						.addBox(-3.0F, -5.0F, 3.4F, 6.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(88, 75).addBox(-4.5F, -4.6F, -1.5F, 1.0F, 2.0F, 3.0F, new CubeDeformation(-0.1F)).texOffs(96, 75)
						.addBox(3.5F, -4.6F, -1.5F, 1.0F, 2.0F, 3.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, -8.4F, 0.0F, 0.2443F, 0.0F, 0.0F));
		PartDefinition seg5 = seg4.addOrReplaceChild("seg5",
				CubeListBuilder.create().texOffs(68, 19).addBox(-4.0F, -9.0F, -4.0F, 8.0F, 9.0F, 8.0F, new CubeDeformation(0.06F)).texOffs(0, 64).addBox(-4.5F, -8.4F, -4.5F, 9.0F, 2.0F, 9.0F, new CubeDeformation(0.08F)).texOffs(82, 81)
						.addBox(-3.0F, -5.0F, 3.4F, 6.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(104, 75).addBox(-4.5F, -4.6F, -1.5F, 1.0F, 2.0F, 3.0F, new CubeDeformation(-0.1F)).texOffs(112, 75)
						.addBox(3.5F, -4.6F, -1.5F, 1.0F, 2.0F, 3.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, -8.4F, 0.0F, 0.5236F, 0.0F, 0.0F));
		PartDefinition head = seg5.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 37).addBox(-4.5F, -5.0F, -4.5F, 9.0F, 6.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(64, 64).addBox(-3.0F, -5.4F, -3.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.4538F, 0.0F, 0.0F));
		PartDefinition jaw0 = head.addOrReplaceChild("jaw0", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
		PartDefinition jaw0b = jaw0.addOrReplaceChild("jaw0b",
				CubeListBuilder.create().texOffs(100, 19).addBox(-2.5F, -8.0F, -1.0F, 5.0F, 9.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(120, 75).addBox(-1.5F, -10.0F, -0.6F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(124, 37)
						.addBox(-1.5F, -6.6F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(124, 64).addBox(0.5F, -6.6F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(120, 81)
						.addBox(-1.5F, -4.4F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(124, 81).addBox(0.5F, -4.4F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 85)
						.addBox(-1.5F, -2.2F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(4, 85).addBox(0.5F, -2.2F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -3.6F, 0.4189F, 0.0F, 0.0F));
		PartDefinition jaw1 = head.addOrReplaceChild("jaw1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 2.3562F, 0.0F));
		PartDefinition jaw1b = jaw1.addOrReplaceChild("jaw1b",
				CubeListBuilder.create().texOffs(114, 19).addBox(-2.5F, -8.0F, -1.0F, 5.0F, 9.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(96, 81).addBox(-1.5F, -10.0F, -0.6F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(8, 85)
						.addBox(-1.5F, -6.6F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(12, 85).addBox(0.5F, -6.6F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(16, 85)
						.addBox(-1.5F, -4.4F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(20, 85).addBox(0.5F, -4.4F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(24, 85)
						.addBox(-1.5F, -2.2F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(28, 85).addBox(0.5F, -2.2F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -3.6F, 0.4189F, 0.0F, 0.0F));
		PartDefinition jaw2 = head.addOrReplaceChild("jaw2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 3.927F, 0.0F));
		PartDefinition jaw2b = jaw2.addOrReplaceChild("jaw2b",
				CubeListBuilder.create().texOffs(36, 64).addBox(-2.5F, -8.0F, -1.0F, 5.0F, 9.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(104, 81).addBox(-1.5F, -10.0F, -0.6F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(32, 85)
						.addBox(-1.5F, -6.6F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(36, 85).addBox(0.5F, -6.6F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(40, 85)
						.addBox(-1.5F, -4.4F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(44, 85).addBox(0.5F, -4.4F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(48, 85)
						.addBox(-1.5F, -2.2F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(52, 85).addBox(0.5F, -2.2F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -3.6F, 0.4189F, 0.0F, 0.0F));
		PartDefinition jaw3 = head.addOrReplaceChild("jaw3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 5.4978F, 0.0F));
		PartDefinition jaw3b = jaw3.addOrReplaceChild("jaw3b",
				CubeListBuilder.create().texOffs(50, 64).addBox(-2.5F, -8.0F, -1.0F, 5.0F, 9.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(112, 81).addBox(-1.5F, -10.0F, -0.6F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(56, 85)
						.addBox(-1.5F, -6.6F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(60, 85).addBox(0.5F, -6.6F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(64, 85)
						.addBox(-1.5F, -4.4F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(68, 85).addBox(0.5F, -4.4F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(72, 85)
						.addBox(-1.5F, -2.2F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(76, 85).addBox(0.5F, -2.2F, 0.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -3.6F, 0.4189F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 192);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}