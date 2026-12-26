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
public class ModelCherenkovJelly extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_cherenkov_jelly"), "main");
	public final ModelPart jelly;
	public final ModelPart bell;
	public final ModelPart rim;
	public final ModelPart core;
	public final ModelPart arm0;
	public final ModelPart arm0b;
	public final ModelPart arm1;
	public final ModelPart arm1b;
	public final ModelPart arm2;
	public final ModelPart arm2b;
	public final ModelPart arm3;
	public final ModelPart arm3b;
	public final ModelPart ten0;
	public final ModelPart ten0b;
	public final ModelPart ten1;
	public final ModelPart ten1b;
	public final ModelPart ten2;
	public final ModelPart ten2b;
	public final ModelPart ten3;
	public final ModelPart ten3b;
	public final ModelPart ten4;
	public final ModelPart ten4b;
	public final ModelPart ten5;
	public final ModelPart ten5b;
	public final ModelPart ten6;
	public final ModelPart ten6b;
	public final ModelPart ten7;
	public final ModelPart ten7b;

	public ModelCherenkovJelly(ModelPart root) {
		super(root);
		this.jelly = root.getChild("jelly");
		this.bell = this.jelly.getChild("bell");
		this.rim = this.bell.getChild("rim");
		this.core = this.bell.getChild("core");
		this.arm0 = this.bell.getChild("arm0");
		this.arm0b = this.arm0.getChild("arm0b");
		this.arm1 = this.bell.getChild("arm1");
		this.arm1b = this.arm1.getChild("arm1b");
		this.arm2 = this.bell.getChild("arm2");
		this.arm2b = this.arm2.getChild("arm2b");
		this.arm3 = this.bell.getChild("arm3");
		this.arm3b = this.arm3.getChild("arm3b");
		this.ten0 = this.bell.getChild("ten0");
		this.ten0b = this.ten0.getChild("ten0b");
		this.ten1 = this.bell.getChild("ten1");
		this.ten1b = this.ten1.getChild("ten1b");
		this.ten2 = this.bell.getChild("ten2");
		this.ten2b = this.ten2.getChild("ten2b");
		this.ten3 = this.bell.getChild("ten3");
		this.ten3b = this.ten3.getChild("ten3b");
		this.ten4 = this.bell.getChild("ten4");
		this.ten4b = this.ten4.getChild("ten4b");
		this.ten5 = this.bell.getChild("ten5");
		this.ten5b = this.ten5.getChild("ten5b");
		this.ten6 = this.bell.getChild("ten6");
		this.ten6b = this.ten6.getChild("ten6b");
		this.ten7 = this.bell.getChild("ten7");
		this.ten7b = this.ten7.getChild("ten7b");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition jelly = partdefinition.addOrReplaceChild("jelly", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition bell = jelly.addOrReplaceChild("bell", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 5.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(0, 17)
				.addBox(-5.0F, -7.0F, -5.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(24, 29).addBox(-3.0F, -8.0F, -3.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -19.0F, 0.0F));
		PartDefinition rim = bell.addOrReplaceChild("rim", CubeListBuilder.create().texOffs(48, 0).addBox(-7.0F, -1.0F, -7.0F, 14.0F, 2.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition rim_r1 = rim.addOrReplaceChild("rim_r1", CubeListBuilder.create().texOffs(80, 29).addBox(-1.0F, 0.6F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 7.0F));
		PartDefinition rim_r2 = rim.addOrReplaceChild("rim_r2", CubeListBuilder.create().texOffs(86, 29).addBox(-1.0F, 0.6F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5F, 0.0F, 6.0622F, 0.0F, 0.5236F, 0.0F));
		PartDefinition rim_r3 = rim.addOrReplaceChild("rim_r3", CubeListBuilder.create().texOffs(92, 29).addBox(-1.0F, 0.6F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.0622F, 0.0F, 3.5F, 0.0F, 1.0472F, 0.0F));
		PartDefinition rim_r4 = rim.addOrReplaceChild("rim_r4", CubeListBuilder.create().texOffs(98, 29).addBox(-1.0F, 0.6F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
		PartDefinition rim_r5 = rim.addOrReplaceChild("rim_r5", CubeListBuilder.create().texOffs(104, 29).addBox(-1.0F, 0.6F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(6.0622F, 0.0F, -3.5F, 0.0F, 2.0944F, 0.0F));
		PartDefinition rim_r6 = rim.addOrReplaceChild("rim_r6", CubeListBuilder.create().texOffs(110, 29).addBox(-1.0F, 0.6F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5F, 0.0F, -6.0622F, 0.0F, 2.618F, 0.0F));
		PartDefinition rim_r7 = rim.addOrReplaceChild("rim_r7", CubeListBuilder.create().texOffs(116, 29).addBox(-1.0F, 0.6F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, -7.0F, 0.0F, 3.1416F, 0.0F));
		PartDefinition rim_r8 = rim.addOrReplaceChild("rim_r8", CubeListBuilder.create().texOffs(122, 29).addBox(-1.0F, 0.6F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.5F, 0.0F, -6.0622F, 0.0F, 3.6652F, 0.0F));
		PartDefinition rim_r9 = rim.addOrReplaceChild("rim_r9", CubeListBuilder.create().texOffs(0, 37).addBox(-1.0F, 0.6F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.0622F, 0.0F, -3.5F, 0.0F, 4.1888F, 0.0F));
		PartDefinition rim_r10 = rim.addOrReplaceChild("rim_r10", CubeListBuilder.create().texOffs(6, 37).addBox(-1.0F, 0.6F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-7.0F, 0.0F, 0.0F, 0.0F, 4.7124F, 0.0F));
		PartDefinition rim_r11 = rim.addOrReplaceChild("rim_r11", CubeListBuilder.create().texOffs(12, 37).addBox(-1.0F, 0.6F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-6.0622F, 0.0F, 3.5F, 0.0F, 5.236F, 0.0F));
		PartDefinition rim_r12 = rim.addOrReplaceChild("rim_r12", CubeListBuilder.create().texOffs(18, 37).addBox(-1.0F, 0.6F, -0.5F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.5F, 0.0F, 6.0622F, 0.0F, 5.7596F, 0.0F));
		PartDefinition core = bell.addOrReplaceChild("core", CubeListBuilder.create().texOffs(80, 17).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(-0.2F)), PartPose.offset(0.0F, -3.0F, 0.0F));
		PartDefinition core_r13 = core.addOrReplaceChild("core_r13", CubeListBuilder.create().texOffs(48, 29).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.9799F, 0.0F, 1.9799F, 0.0F, 0.7854F, 0.0F));
		PartDefinition core_r14 = core.addOrReplaceChild("core_r14", CubeListBuilder.create().texOffs(56, 29).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.9799F, 0.0F, -1.9799F, 0.0F, 2.3562F, 0.0F));
		PartDefinition core_r15 = core.addOrReplaceChild("core_r15", CubeListBuilder.create().texOffs(64, 29).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.9799F, 0.0F, -1.9799F, 0.0F, 3.927F, 0.0F));
		PartDefinition core_r16 = core.addOrReplaceChild("core_r16", CubeListBuilder.create().texOffs(72, 29).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.9799F, 0.0F, 1.9799F, 0.0F, 5.4978F, 0.0F));
		PartDefinition arm0 = bell.addOrReplaceChild("arm0", CubeListBuilder.create().texOffs(96, 17).addBox(-1.5F, 0.0F, -0.5F, 3.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 1.8F));
		PartDefinition arm0b = arm0.addOrReplaceChild("arm0b", CubeListBuilder.create().texOffs(0, 29).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 7.0F, 1.0F, new CubeDeformation(-0.05F)), PartPose.offset(0.0F, 7.0F, 0.0F));
		PartDefinition arm1 = bell.addOrReplaceChild("arm1", CubeListBuilder.create().texOffs(104, 17).addBox(-1.5F, 0.0F, -0.5F, 3.0F, 7.0F, 1.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(1.8F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
		PartDefinition arm1b = arm1.addOrReplaceChild("arm1b", CubeListBuilder.create().texOffs(6, 29).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 7.0F, 1.0F, new CubeDeformation(-0.05F)), PartPose.offset(0.0F, 7.0F, 0.0F));
		PartDefinition arm2 = bell.addOrReplaceChild("arm2", CubeListBuilder.create().texOffs(112, 17).addBox(-1.5F, 0.0F, -0.5F, 3.0F, 7.0F, 1.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, 0.0F, -1.8F, 0.0F, 3.1416F, 0.0F));
		PartDefinition arm2b = arm2.addOrReplaceChild("arm2b", CubeListBuilder.create().texOffs(12, 29).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 7.0F, 1.0F, new CubeDeformation(-0.05F)), PartPose.offset(0.0F, 7.0F, 0.0F));
		PartDefinition arm3 = bell.addOrReplaceChild("arm3", CubeListBuilder.create().texOffs(120, 17).addBox(-1.5F, 0.0F, -0.5F, 3.0F, 7.0F, 1.0F, new CubeDeformation(0.18F)), PartPose.offsetAndRotation(-1.8F, 0.0F, 0.0F, 0.0F, 4.7124F, 0.0F));
		PartDefinition arm3b = arm3.addOrReplaceChild("arm3b", CubeListBuilder.create().texOffs(18, 29).addBox(-1.0F, 0.0F, -0.5F, 2.0F, 7.0F, 1.0F, new CubeDeformation(-0.05F)), PartPose.offset(0.0F, 7.0F, 0.0F));
		PartDefinition ten0 = bell.addOrReplaceChild("ten0", CubeListBuilder.create().texOffs(104, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(2.143F, 0.6F, 5.1737F, 0.0F, 0.3927F, 0.0F));
		PartDefinition ten0b = ten0.addOrReplaceChild("ten0b",
				CubeListBuilder.create().texOffs(108, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.22F)).texOffs(24, 37).addBox(-0.5F, 7.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)),
				PartPose.offset(0.0F, 8.0F, 0.0F));
		PartDefinition ten1 = bell.addOrReplaceChild("ten1", CubeListBuilder.create().texOffs(112, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(5.1737F, 0.6F, 2.143F, 0.0F, 1.1781F, 0.0F));
		PartDefinition ten1b = ten1.addOrReplaceChild("ten1b",
				CubeListBuilder.create().texOffs(116, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.22F)).texOffs(28, 37).addBox(-0.5F, 7.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)),
				PartPose.offset(0.0F, 8.0F, 0.0F));
		PartDefinition ten2 = bell.addOrReplaceChild("ten2", CubeListBuilder.create().texOffs(120, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(5.1737F, 0.6F, -2.143F, 0.0F, 1.9635F, 0.0F));
		PartDefinition ten2b = ten2.addOrReplaceChild("ten2b",
				CubeListBuilder.create().texOffs(124, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.22F)).texOffs(32, 37).addBox(-0.5F, 7.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)),
				PartPose.offset(0.0F, 8.0F, 0.0F));
		PartDefinition ten3 = bell.addOrReplaceChild("ten3", CubeListBuilder.create().texOffs(40, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(2.143F, 0.6F, -5.1737F, 0.0F, 2.7489F, 0.0F));
		PartDefinition ten3b = ten3.addOrReplaceChild("ten3b",
				CubeListBuilder.create().texOffs(44, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.22F)).texOffs(36, 37).addBox(-0.5F, 7.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)),
				PartPose.offset(0.0F, 8.0F, 0.0F));
		PartDefinition ten4 = bell.addOrReplaceChild("ten4", CubeListBuilder.create().texOffs(48, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.15F)),
				PartPose.offsetAndRotation(-2.143F, 0.6F, -5.1737F, 0.0F, 3.5343F, 0.0F));
		PartDefinition ten4b = ten4.addOrReplaceChild("ten4b",
				CubeListBuilder.create().texOffs(52, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.22F)).texOffs(40, 37).addBox(-0.5F, 7.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)),
				PartPose.offset(0.0F, 8.0F, 0.0F));
		PartDefinition ten5 = bell.addOrReplaceChild("ten5", CubeListBuilder.create().texOffs(56, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.15F)),
				PartPose.offsetAndRotation(-5.1737F, 0.6F, -2.143F, 0.0F, 4.3197F, 0.0F));
		PartDefinition ten5b = ten5.addOrReplaceChild("ten5b",
				CubeListBuilder.create().texOffs(60, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.22F)).texOffs(44, 37).addBox(-0.5F, 7.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)),
				PartPose.offset(0.0F, 8.0F, 0.0F));
		PartDefinition ten6 = bell.addOrReplaceChild("ten6", CubeListBuilder.create().texOffs(64, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(-5.1737F, 0.6F, 2.143F, 0.0F, 5.1051F, 0.0F));
		PartDefinition ten6b = ten6.addOrReplaceChild("ten6b",
				CubeListBuilder.create().texOffs(68, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.22F)).texOffs(48, 37).addBox(-0.5F, 7.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)),
				PartPose.offset(0.0F, 8.0F, 0.0F));
		PartDefinition ten7 = bell.addOrReplaceChild("ten7", CubeListBuilder.create().texOffs(72, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(-2.143F, 0.6F, 5.1737F, 0.0F, 5.8905F, 0.0F));
		PartDefinition ten7b = ten7.addOrReplaceChild("ten7b",
				CubeListBuilder.create().texOffs(76, 17).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.22F)).texOffs(52, 37).addBox(-0.5F, 7.0F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)),
				PartPose.offset(0.0F, 8.0F, 0.0F));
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