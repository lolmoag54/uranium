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
public class ModelElephantFoot extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_elephant_foot"), "main");
	public final ModelPart mass;
	public final ModelPart base;
	public final ModelPart mid;
	public final ModelPart top;
	public final ModelPart face;
	public final ModelPart jaw;
	public final ModelPart arm_r;
	public final ModelPart arm_r2;
	public final ModelPart arm_l;
	public final ModelPart arm_l2;

	public ModelElephantFoot(ModelPart root) {
		super(root);
		this.mass = root.getChild("mass");
		this.base = this.mass.getChild("base");
		this.mid = this.mass.getChild("mid");
		this.top = this.mid.getChild("top");
		this.face = this.top.getChild("face");
		this.jaw = this.face.getChild("jaw");
		this.arm_r = this.mid.getChild("arm_r");
		this.arm_r2 = this.arm_r.getChild("arm_r2");
		this.arm_l = this.mid.getChild("arm_l");
		this.arm_l2 = this.arm_l.getChild("arm_l2");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition mass = partdefinition.addOrReplaceChild("mass", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition base = mass
				.addOrReplaceChild(
						"base", CubeListBuilder.create().texOffs(0, 78).addBox(-10.0F, -4.0F, -9.0F, 20.0F, 4.0F, 18.0F, new CubeDeformation(0.06F)).texOffs(0, 28).addBox(-9.0F, -4.0F, -11.0F, 18.0F, 4.0F, 22.0F, new CubeDeformation(0.0F))
								.texOffs(0, 122).addBox(-12.0F, -2.0F, -7.0F, 24.0F, 2.0F, 14.0F, new CubeDeformation(0.18F)).texOffs(0, 0).addBox(-7.0F, -2.0F, -13.0F, 14.0F, 2.0F, 26.0F, new CubeDeformation(0.12F)),
						PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition mid = mass.addOrReplaceChild("mid",
				CubeListBuilder.create().texOffs(0, 100).addBox(-8.5F, -6.0F, -8.0F, 17.0F, 6.0F, 16.0F, new CubeDeformation(0.0F)).texOffs(0, 54).addBox(-7.5F, -7.0F, -9.0F, 15.0F, 6.0F, 18.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -4.0F, 0.0F));
		PartDefinition mid_r1 = mid.addOrReplaceChild("mid_r1", CubeListBuilder.create().texOffs(116, 0).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.18F)), PartPose.offsetAndRotation(0.9185F, 0.0F, 9.154F, 0.0F, 0.1F, 0.0F));
		PartDefinition mid_r2 = mid.addOrReplaceChild("mid_r2", CubeListBuilder.create().texOffs(114, 100).addBox(-1.0F, -3.5F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.3412F, 0.0F, 9.0085F, 0.0F, 0.4491F, 0.0F));
		PartDefinition mid_r3 = mid.addOrReplaceChild("mid_r3", CubeListBuilder.create().texOffs(114, 148).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.5877F, 0.0F, 6.422F, 0.0F, 0.7981F, 0.0F));
		PartDefinition mid_r4 = mid.addOrReplaceChild("mid_r4", CubeListBuilder.create().texOffs(0, 157).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.24F)),
				PartPose.offsetAndRotation(9.1162F, 0.0F, 4.1104F, 0.0F, 1.1472F, 0.0F));
		PartDefinition mid_r5 = mid.addOrReplaceChild("mid_r5", CubeListBuilder.create().texOffs(8, 157).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(9.1745F, 0.0F, 0.6851F, 0.0F, 1.4963F, 0.0F));
		PartDefinition mid_r6 = mid.addOrReplaceChild("mid_r6", CubeListBuilder.create().texOffs(84, 138).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(9.6255F, 0.0F, -2.711F, 0.0F, 1.8453F, 0.0F));
		PartDefinition mid_r7 = mid.addOrReplaceChild("mid_r7", CubeListBuilder.create().texOffs(16, 157).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.24F)),
				PartPose.offsetAndRotation(7.4684F, 0.0F, -5.3724F, 0.0F, 2.1944F, 0.0F));
		PartDefinition mid_r8 = mid.addOrReplaceChild("mid_r8", CubeListBuilder.create().texOffs(58, 148).addBox(-1.0F, -1.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.631F, 0.0F, -8.2639F, 0.0F, 2.5435F, 0.0F));
		PartDefinition mid_r9 = mid.addOrReplaceChild("mid_r9", CubeListBuilder.create().texOffs(24, 157).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.2678F, 0.0F, -8.9161F, 0.0F, 2.8925F, 0.0F));
		PartDefinition mid_r10 = mid.addOrReplaceChild("mid_r10", CubeListBuilder.create().texOffs(66, 148).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.18F)),
				PartPose.offsetAndRotation(-0.9983F, 0.0F, -9.95F, 0.0F, 3.2416F, 0.0F));
		PartDefinition mid_r11 = mid.addOrReplaceChild("mid_r11", CubeListBuilder.create().texOffs(34, 148).addBox(-1.0F, -2.5F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.9939F, 0.0F, -8.2878F, 0.0F, 3.5907F, 0.0F));
		PartDefinition mid_r12 = mid.addOrReplaceChild("mid_r12", CubeListBuilder.create().texOffs(92, 138).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-7.1605F, 0.0F, -6.9805F, 0.0F, 3.9397F, 0.0F));
		PartDefinition mid_r13 = mid.addOrReplaceChild("mid_r13", CubeListBuilder.create().texOffs(32, 157).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.24F)),
				PartPose.offsetAndRotation(-8.3869F, 0.0F, -3.7816F, 0.0F, 4.2888F, 0.0F));
		PartDefinition mid_r14 = mid.addOrReplaceChild("mid_r14", CubeListBuilder.create().texOffs(120, 28).addBox(-1.0F, -4.5F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-9.9722F, 0.0F, -0.7446F, 0.0F, 4.6379F, 0.0F));
		PartDefinition mid_r15 = mid.addOrReplaceChild("mid_r15", CubeListBuilder.create().texOffs(40, 157).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-8.8555F, 0.0F, 2.4941F, 0.0F, 4.9869F, 0.0F));
		PartDefinition mid_r16 = mid.addOrReplaceChild("mid_r16", CubeListBuilder.create().texOffs(48, 157).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.24F)),
				PartPose.offsetAndRotation(-8.1178F, 0.0F, 5.8396F, 0.0F, 5.336F, 0.0F));
		PartDefinition mid_r17 = mid.addOrReplaceChild("mid_r17", CubeListBuilder.create().texOffs(116, 54).addBox(-1.0F, -4.5F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.1805F, 0.0F, 7.6028F, 0.0F, 5.6851F, 0.0F));
		PartDefinition mid_r18 = mid.addOrReplaceChild("mid_r18", CubeListBuilder.create().texOffs(42, 148).addBox(-1.0F, -3.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.465F, 0.0F, 9.6914F, 0.0F, 6.0341F, 0.0F));
		PartDefinition mid_r19 = mid.addOrReplaceChild("mid_r19", CubeListBuilder.create().texOffs(16, 148).addBox(-1.0F, -3.0F, -1.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(8.0F, -6.0F, 3.0F, 0.1745F, 0.5236F, 0.3491F));
		PartDefinition mid_r20 = mid.addOrReplaceChild("mid_r20", CubeListBuilder.create().texOffs(68, 138).addBox(-2.0F, -2.0F, -1.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-8.0F, -6.0F, -2.0F, 0.3491F, 0.2443F, -0.4189F));
		PartDefinition top = mid
				.addOrReplaceChild(
						"top", CubeListBuilder.create().texOffs(76, 78).addBox(-6.5F, -6.0F, -6.0F, 13.0F, 6.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(66, 54).addBox(-5.5F, -7.0F, -7.0F, 11.0F, 6.0F, 14.0F, new CubeDeformation(0.0F))
								.texOffs(80, 0).addBox(-4.5F, -10.0F, -4.0F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(104, 122).addBox(-2.5F, -12.0F, -2.0F, 5.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
						PartPose.offset(0.0F, -6.0F, 0.5F));
		PartDefinition top_r21 = top.addOrReplaceChild("top_r21", CubeListBuilder.create().texOffs(100, 138).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(1.6329F, 0.0F, 6.3948F, 0.0F, 0.25F, 0.0F));
		PartDefinition top_r22 = top.addOrReplaceChild("top_r22", CubeListBuilder.create().texOffs(74, 148).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(5.0307F, 0.0F, 5.1509F, 0.0F, 0.7736F, 0.0F));
		PartDefinition top_r23 = top.addOrReplaceChild("top_r23", CubeListBuilder.create().texOffs(108, 138).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(6.3545F, 0.0F, 1.7833F, 0.0F, 1.2972F, 0.0F));
		PartDefinition top_r24 = top.addOrReplaceChild("top_r24", CubeListBuilder.create().texOffs(56, 157).addBox(-1.0F, 1.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(6.9762F, 0.0F, -1.7813F, 0.0F, 1.8208F, 0.0F));
		PartDefinition top_r25 = top.addOrReplaceChild("top_r25", CubeListBuilder.create().texOffs(116, 138).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(4.7216F, 0.0F, -4.6115F, 0.0F, 2.3444F, 0.0F));
		PartDefinition top_r26 = top.addOrReplaceChild("top_r26", CubeListBuilder.create().texOffs(82, 148).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(1.9454F, 0.0F, -6.9322F, 0.0F, 2.868F, 0.0F));
		PartDefinition top_r27 = top.addOrReplaceChild("top_r27", CubeListBuilder.create().texOffs(64, 157).addBox(-1.0F, 1.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(-1.6329F, 0.0F, -6.3948F, 0.0F, 3.3916F, 0.0F));
		PartDefinition top_r28 = top.addOrReplaceChild("top_r28", CubeListBuilder.create().texOffs(90, 148).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(-5.0307F, 0.0F, -5.1509F, 0.0F, 3.9152F, 0.0F));
		PartDefinition top_r29 = top.addOrReplaceChild("top_r29", CubeListBuilder.create().texOffs(98, 148).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(-6.3545F, 0.0F, -1.7833F, 0.0F, 4.4388F, 0.0F));
		PartDefinition top_r30 = top.addOrReplaceChild("top_r30", CubeListBuilder.create().texOffs(106, 148).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(-6.9762F, 0.0F, 1.7813F, 0.0F, 4.9624F, 0.0F));
		PartDefinition top_r31 = top.addOrReplaceChild("top_r31", CubeListBuilder.create().texOffs(50, 148).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(-4.7216F, 0.0F, 4.6115F, 0.0F, 5.486F, 0.0F));
		PartDefinition top_r32 = top.addOrReplaceChild("top_r32", CubeListBuilder.create().texOffs(0, 148).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(-1.9454F, 0.0F, 6.9322F, 0.0F, 6.0096F, 0.0F));
		PartDefinition top_r33 = top.addOrReplaceChild("top_r33", CubeListBuilder.create().texOffs(124, 0).addBox(0.0F, -8.0F, 0.0F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, -7.0F, 1.0F, 0.2094F, 0.0F, 0.4189F));
		PartDefinition top_r34 = top.addOrReplaceChild("top_r34", CubeListBuilder.create().texOffs(124, 54).addBox(0.6F, -6.0F, 0.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.0F, -7.0F, 3.0F, -0.3142F, 0.0F, 0.5236F));
		PartDefinition top_r35 = top.addOrReplaceChild("top_r35", CubeListBuilder.create().texOffs(8, 148).addBox(-2.0F, -4.0F, 0.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.0F, -7.0F, 2.0F, -0.2793F, 0.0F, -0.5934F));
		PartDefinition face = top.addOrReplaceChild("face",
				CubeListBuilder.create().texOffs(122, 100).addBox(-3.8F, -2.0F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(122, 148).addBox(1.8F, -2.3F, -1.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(30, 163)
						.addBox(-4.0F, 1.2F, -0.5F, 8.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(124, 138).addBox(-3.0F, 1.2F, -1.2F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(48, 163)
						.addBox(-0.6F, 1.2F, -1.2F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(52, 163).addBox(1.8F, 1.2F, -1.2F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(56, 163)
						.addBox(4.0F, 1.2F, -1.2F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(0.0F, -4.6F, -7.1F));
		PartDefinition face_r36 = face.addOrReplaceChild("face_r36", CubeListBuilder.create().texOffs(76, 163).addBox(-1.4F, -0.4F, -1.4F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.2793F));
		PartDefinition face_r37 = face.addOrReplaceChild("face_r37", CubeListBuilder.create().texOffs(84, 163).addBox(-1.6F, -0.8F, -1.4F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.0F, -3.0F, 0.0F, 0.0F, 0.0F, -0.2443F));
		PartDefinition jaw = face.addOrReplaceChild("jaw",
				CubeListBuilder.create().texOffs(72, 157).addBox(-5.0F, 0.0F, -2.4F, 10.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(60, 163).addBox(-4.1F, -1.4F, -2.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(64, 163)
						.addBox(-1.7F, -1.4F, -2.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(68, 163).addBox(0.7F, -1.4F, -2.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(72, 163)
						.addBox(2.9F, -1.4F, -2.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(0.0F, 3.4F, 0.2F));
		PartDefinition arm_r = mid.addOrReplaceChild("arm_r",
				CubeListBuilder.create().texOffs(80, 28).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(28, 138).addBox(-2.0F, 2.0F, -3.0F, 4.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-7.6F, -3.0F, -4.0F, -0.2443F, 0.3491F, 0.4538F));
		PartDefinition arm_r2 = arm_r.addOrReplaceChild("arm_r2",
				CubeListBuilder.create().texOffs(66, 100).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(76, 122).addBox(-3.5F, 2.4F, -3.5F, 7.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(98, 157)
						.addBox(-3.0F, 4.4F, -4.4F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(108, 157).addBox(-1.0F, 4.4F, -4.4F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(118, 157)
						.addBox(1.0F, 4.4F, -4.4F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, 5.4F, 0.0F, -0.8029F, 0.0F, -0.3491F));
		PartDefinition arm_l = mid.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(100, 28).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(48, 138).addBox(-2.0F, 2.0F, -3.0F, 4.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(7.6F, -3.0F, -4.0F, -0.2443F, -0.3491F, -0.4538F));
		PartDefinition arm_l2 = arm_l.addOrReplaceChild("arm_l2",
				CubeListBuilder.create().texOffs(90, 100).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 138).addBox(-3.5F, 2.4F, -3.5F, 7.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(0, 163)
						.addBox(-3.0F, 4.4F, -4.4F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(10, 163).addBox(-1.0F, 4.4F, -4.4F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(20, 163)
						.addBox(1.0F, 4.4F, -4.4F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, 5.4F, 0.0F, -0.8029F, 0.0F, 0.3491F));
		return LayerDefinition.create(meshdefinition, 128, 288);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.top.yRot += netHeadYaw * 0.00611F;
		this.top.xRot += headPitch * 0.00611F;
	}

}