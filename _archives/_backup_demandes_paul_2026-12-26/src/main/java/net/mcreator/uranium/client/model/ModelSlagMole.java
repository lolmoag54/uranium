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
public class ModelSlagMole extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_slag_mole"), "main");
	public final ModelPart mole;
	public final ModelPart body;
	public final ModelPart head;
	public final ModelPart arm_r;
	public final ModelPart arm_l;
	public final ModelPart leg_r;
	public final ModelPart leg_l;
	public final ModelPart tail;

	public ModelSlagMole(ModelPart root) {
		super(root);
		this.mole = root.getChild("mole");
		this.body = this.mole.getChild("body");
		this.head = this.body.getChild("head");
		this.arm_r = this.mole.getChild("arm_r");
		this.arm_l = this.mole.getChild("arm_l");
		this.leg_r = this.mole.getChild("leg_r");
		this.leg_l = this.mole.getChild("leg_l");
		this.tail = this.body.getChild("tail");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition mole = partdefinition.addOrReplaceChild("mole", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = mole.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 9.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(52, 0)
				.addBox(-5.0F, -6.0F, -4.0F, 10.0F, 1.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(36, 23).addBox(-4.0F, -4.0F, 7.6F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -6.0F, 0.0F));
		PartDefinition body_r1 = body.addOrReplaceChild("body_r1", CubeListBuilder.create().texOffs(120, 23).addBox(-1.0F, -3.0F, 0.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.0F, -5.0F, -2.0F, -0.3491F, 0.0F, -0.3142F));
		PartDefinition body_r2 = body.addOrReplaceChild("body_r2", CubeListBuilder.create().texOffs(120, 0).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.0F, 1.0F, -0.3491F, 0.0F, 0.0F));
		PartDefinition body_r3 = body.addOrReplaceChild("body_r3", CubeListBuilder.create().texOffs(56, 40).addBox(-1.0F, -3.0F, 0.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.6F, -5.0F, 4.0F, -0.3491F, 0.0F, 0.2723F));
		PartDefinition body_r4 = body.addOrReplaceChild("body_r4", CubeListBuilder.create().texOffs(64, 40).addBox(-1.0F, -2.0F, 0.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.0F, -5.0F, 5.0F, -0.3491F, 0.0F, -0.2094F));
		PartDefinition head = body.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(94, 0).addBox(-4.0F, -3.0F, -4.0F, 8.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(0, 33).addBox(-2.5F, -1.0F, -7.0F, 5.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(8, 47)
						.addBox(-1.0F, -0.5F, -7.8F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(14, 47).addBox(-3.4F, -2.0F, -4.3F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(18, 47)
						.addBox(2.4F, -2.0F, -4.3F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -1.0F, -6.0F));
		PartDefinition head_r5 = head.addOrReplaceChild("head_r5", CubeListBuilder.create().texOffs(72, 40).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.4F, 0.5F, -6.6F, 0.0F, -0.2443F, 0.0F));
		PartDefinition head_r6 = head.addOrReplaceChild("head_r6", CubeListBuilder.create().texOffs(80, 40).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.6971F, 2.0556F, -6.6F, -0.1728F, -0.1728F, 0.0F));
		PartDefinition head_r7 = head.addOrReplaceChild("head_r7", CubeListBuilder.create().texOffs(88, 40).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 2.7F, -6.6F, -0.2443F, 0.0F, 0.0F));
		PartDefinition head_r8 = head.addOrReplaceChild("head_r8", CubeListBuilder.create().texOffs(96, 40).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.6971F, 2.0556F, -6.6F, -0.1728F, 0.1728F, 0.0F));
		PartDefinition head_r9 = head.addOrReplaceChild("head_r9", CubeListBuilder.create().texOffs(104, 40).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.4F, 0.5F, -6.6F, 0.0F, 0.2443F, 0.0F));
		PartDefinition head_r10 = head.addOrReplaceChild("head_r10", CubeListBuilder.create().texOffs(112, 40).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.6971F, -1.0556F, -6.6F, 0.1728F, 0.1728F, 0.0F));
		PartDefinition head_r11 = head.addOrReplaceChild("head_r11", CubeListBuilder.create().texOffs(120, 40).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.7F, -6.6F, 0.2443F, 0.0F, 0.0F));
		PartDefinition head_r12 = head.addOrReplaceChild("head_r12", CubeListBuilder.create().texOffs(0, 47).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.6971F, -1.0556F, -6.6F, 0.1728F, -0.1728F, 0.0F));
		PartDefinition arm_r = mole.addOrReplaceChild("arm_r",
				CubeListBuilder.create().texOffs(0, 23).addBox(-2.5F, -2.0F, -3.0F, 4.0F, 5.0F, 5.0F, new CubeDeformation(0.06F)).texOffs(56, 23).addBox(-4.0F, -1.0F, -6.0F, 6.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(32, 33)
						.addBox(-3.9F, 0.8F, -9.2F, 1.0F, 2.0F, 5.0F, new CubeDeformation(-0.05F)).texOffs(44, 33).addBox(-2.7F, 1.2F, -9.6F, 1.0F, 2.0F, 5.0F, new CubeDeformation(-0.05F)).texOffs(56, 33)
						.addBox(-1.5F, 1.6F, -10.0F, 1.0F, 2.0F, 5.0F, new CubeDeformation(-0.05F)).texOffs(68, 33).addBox(-0.3F, 1.2F, -9.6F, 1.0F, 2.0F, 5.0F, new CubeDeformation(-0.05F)).texOffs(80, 33)
						.addBox(0.9F, 0.8F, -9.2F, 1.0F, 2.0F, 5.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-5.4F, -5.0F, -4.0F, 0.0F, 0.4538F, 0.0F));
		PartDefinition arm_l = mole.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(18, 23).addBox(-1.5F, -2.0F, -3.0F, 4.0F, 5.0F, 5.0F, new CubeDeformation(0.06F)).texOffs(74, 23).addBox(-2.0F, -1.0F, -6.0F, 6.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(92, 33)
						.addBox(-1.9F, 0.8F, -9.2F, 1.0F, 2.0F, 5.0F, new CubeDeformation(-0.05F)).texOffs(104, 33).addBox(-0.7F, 1.2F, -9.6F, 1.0F, 2.0F, 5.0F, new CubeDeformation(-0.05F)).texOffs(116, 33)
						.addBox(0.5F, 1.6F, -10.0F, 1.0F, 2.0F, 5.0F, new CubeDeformation(-0.05F)).texOffs(0, 40).addBox(1.7F, 1.2F, -9.6F, 1.0F, 2.0F, 5.0F, new CubeDeformation(-0.05F)).texOffs(12, 40)
						.addBox(2.9F, 0.8F, -9.2F, 1.0F, 2.0F, 5.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(5.4F, -5.0F, -4.0F, 0.0F, -0.4538F, 0.0F));
		PartDefinition leg_r = mole.addOrReplaceChild("leg_r",
				CubeListBuilder.create().texOffs(92, 23).addBox(-1.5F, -1.0F, -2.0F, 3.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(24, 40).addBox(-1.5F, 2.0F, -3.4F, 3.0F, 1.0F, 5.0F, new CubeDeformation(0.06F)),
				PartPose.offset(-4.0F, -3.0F, 5.0F));
		PartDefinition leg_l = mole.addOrReplaceChild("leg_l",
				CubeListBuilder.create().texOffs(106, 23).addBox(-1.5F, -1.0F, -2.0F, 3.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(40, 40).addBox(-1.5F, 2.0F, -3.4F, 3.0F, 1.0F, 5.0F, new CubeDeformation(0.06F)),
				PartPose.offset(4.0F, -3.0F, 5.0F));
		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(18, 33).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 9.0F, 0.2793F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 96);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.head.yRot += netHeadYaw * 0.00873F;
		this.head.xRot += headPitch * 0.00873F;
	}

}