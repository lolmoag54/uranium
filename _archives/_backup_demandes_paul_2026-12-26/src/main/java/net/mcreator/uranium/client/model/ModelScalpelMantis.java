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
public class ModelScalpelMantis extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_scalpel_mantis"), "main");
	public final ModelPart mantis;
	public final ModelPart abdomen;
	public final ModelPart wing_r;
	public final ModelPart wing_l;
	public final ModelPart thorax;
	public final ModelPart head;
	public final ModelPart arm_r;
	public final ModelPart arm_r2;
	public final ModelPart arm_r3;
	public final ModelPart arm_l;
	public final ModelPart arm_l2;
	public final ModelPart arm_l3;
	public final ModelPart leg0_r;
	public final ModelPart leg0_r2;
	public final ModelPart leg0_l;
	public final ModelPart leg0_l2;
	public final ModelPart leg1_r;
	public final ModelPart leg1_r2;
	public final ModelPart leg1_l;
	public final ModelPart leg1_l2;

	public ModelScalpelMantis(ModelPart root) {
		super(root);
		this.mantis = root.getChild("mantis");
		this.abdomen = this.mantis.getChild("abdomen");
		this.wing_r = this.abdomen.getChild("wing_r");
		this.wing_l = this.abdomen.getChild("wing_l");
		this.thorax = this.abdomen.getChild("thorax");
		this.head = this.thorax.getChild("head");
		this.arm_r = this.thorax.getChild("arm_r");
		this.arm_r2 = this.arm_r.getChild("arm_r2");
		this.arm_r3 = this.arm_r2.getChild("arm_r3");
		this.arm_l = this.thorax.getChild("arm_l");
		this.arm_l2 = this.arm_l.getChild("arm_l2");
		this.arm_l3 = this.arm_l2.getChild("arm_l3");
		this.leg0_r = this.mantis.getChild("leg0_r");
		this.leg0_r2 = this.leg0_r.getChild("leg0_r2");
		this.leg0_l = this.mantis.getChild("leg0_l");
		this.leg0_l2 = this.leg0_l.getChild("leg0_l2");
		this.leg1_r = this.mantis.getChild("leg1_r");
		this.leg1_r2 = this.leg1_r.getChild("leg1_r2");
		this.leg1_l = this.mantis.getChild("leg1_l");
		this.leg1_l2 = this.leg1_l.getChild("leg1_l2");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition mantis = partdefinition.addOrReplaceChild("mantis", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition abdomen = mantis.addOrReplaceChild("abdomen",
				CubeListBuilder.create().texOffs(96, 16).addBox(-2.5F, -2.5F, 0.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(70, 16).addBox(-3.0F, -2.0F, 5.0F, 6.0F, 4.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(54, 40)
						.addBox(-2.0F, -1.5F, 11.6F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(44, 29).addBox(-1.0F, 1.6F, 2.0F, 2.0F, 1.0F, 9.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -14.0F, 1.0F, -0.1396F, 0.0F, 0.0F));
		PartDefinition wing_r = abdomen.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(30, 0).addBox(-2.0F, -0.4F, 0.0F, 4.0F, 1.0F, 13.0F, new CubeDeformation(-0.3F)),
				PartPose.offsetAndRotation(-1.4F, -2.8F, 1.0F, 0.0698F, -0.1047F, 0.0F));
		PartDefinition wing_l = abdomen.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(64, 0).addBox(-2.0F, -0.4F, 0.0F, 4.0F, 1.0F, 13.0F, new CubeDeformation(-0.3F)),
				PartPose.offsetAndRotation(1.4F, -2.8F, 1.0F, 0.0698F, 0.1047F, 0.0F));
		PartDefinition thorax = abdomen.addOrReplaceChild("thorax",
				CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -2.0F, -11.0F, 3.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(106, 29).addBox(-1.0F, -2.6F, -9.0F, 2.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, 1.0F, -0.8029F, 0.0F, 0.0F));
		PartDefinition head = thorax.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(32, 40).addBox(-3.5F, -3.0F, -3.0F, 7.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(108, 40).addBox(-2.0F, 0.0F, -2.6F, 4.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(0, 48)
						.addBox(-1.0F, 1.6F, -2.4F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(68, 40).addBox(-4.4F, -3.4F, -3.0F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(78, 40)
						.addBox(2.4F, -3.4F, -3.0F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -10.6F, 0.9774F, 0.0F, 0.0F));
		PartDefinition head_r1 = head.addOrReplaceChild("head_r1", CubeListBuilder.create().texOffs(124, 0).addBox(-0.5F, -6.0F, 0.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(-0.3F)),
				PartPose.offsetAndRotation(-1.0F, -3.0F, -2.0F, 0.4189F, 0.0F, -0.3142F));
		PartDefinition head_r2 = head.addOrReplaceChild("head_r2", CubeListBuilder.create().texOffs(118, 16).addBox(-0.5F, -6.0F, 0.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(-0.3F)),
				PartPose.offsetAndRotation(1.0F, -3.0F, -2.0F, 0.4189F, 0.0F, 0.3142F));
		PartDefinition arm_r = thorax.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(66, 29).addBox(-1.0F, -1.0F, -7.0F, 2.0F, 2.0F, 8.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(-1.8F, 1.0F, -8.6F, 0.4538F, 0.384F, 0.0F));
		PartDefinition arm_r2 = arm_r.addOrReplaceChild("arm_r2",
				CubeListBuilder.create().texOffs(0, 29).addBox(-1.0F, -1.0F, -8.0F, 2.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(0, 40).addBox(-0.5F, 0.6F, -7.6F, 1.0F, 1.0F, 7.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -6.6F, 2.0595F, 0.0F, 0.0F));
		PartDefinition arm_r3 = arm_r2.addOrReplaceChild("arm_r3", CubeListBuilder.create().texOffs(26, 16).addBox(-0.5F, -2.0F, -10.0F, 1.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(88, 40)
				.addBox(-0.5F, -1.6F, -14.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(-0.08F)).texOffs(98, 0).addBox(-0.5F, 0.6F, -12.0F, 1.0F, 1.0F, 12.0F, new CubeDeformation(0.08F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -7.6F, -2.3038F, 0.0F, 0.0F));
		PartDefinition arm_l = thorax.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(86, 29).addBox(-1.0F, -1.0F, -7.0F, 2.0F, 2.0F, 8.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(1.8F, 1.0F, -8.6F, 0.4538F, -0.384F, 0.0F));
		PartDefinition arm_l2 = arm_l.addOrReplaceChild("arm_l2",
				CubeListBuilder.create().texOffs(22, 29).addBox(-1.0F, -1.0F, -8.0F, 2.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(16, 40).addBox(-0.5F, 0.6F, -7.6F, 1.0F, 1.0F, 7.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -6.6F, 2.0595F, 0.0F, 0.0F));
		PartDefinition arm_l3 = arm_l2.addOrReplaceChild("arm_l3", CubeListBuilder.create().texOffs(48, 16).addBox(-0.5F, -2.0F, -10.0F, 1.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(98, 40)
				.addBox(-0.5F, -1.6F, -14.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(-0.08F)).texOffs(0, 16).addBox(-0.5F, 0.6F, -12.0F, 1.0F, 1.0F, 12.0F, new CubeDeformation(0.08F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -7.6F, -2.3038F, 0.0F, 0.0F));
		PartDefinition leg0_r = mantis.addOrReplaceChild("leg0_r", CubeListBuilder.create().texOffs(92, 48).addBox(-10.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.0F, -14.0F, 1.6F, 0.0F, -0.3491F, 0.5934F));
		PartDefinition leg0_r2 = leg0_r.addOrReplaceChild("leg0_r2",
				CubeListBuilder.create().texOffs(8, 48).addBox(-20.0F, -0.5F, -0.5F, 20.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)).texOffs(122, 16).addBox(-19.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-10.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.9548F));
		PartDefinition leg0_l = mantis.addOrReplaceChild("leg0_l", CubeListBuilder.create().texOffs(84, 52).addBox(0.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.0F, -14.0F, 1.6F, 0.0F, 0.3491F, -0.5934F));
		PartDefinition leg0_l2 = leg0_l.addOrReplaceChild("leg0_l2",
				CubeListBuilder.create().texOffs(50, 48).addBox(0.0F, -0.5F, -0.5F, 20.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)).texOffs(122, 40).addBox(18.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(10.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.9548F));
		PartDefinition leg1_r = mantis.addOrReplaceChild("leg1_r", CubeListBuilder.create().texOffs(106, 52).addBox(-10.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.0F, -14.0F, 5.4F, 0.0F, 0.5236F, 0.5934F));
		PartDefinition leg1_r2 = leg1_r.addOrReplaceChild("leg1_r2",
				CubeListBuilder.create().texOffs(0, 52).addBox(-20.0F, -0.5F, -0.5F, 20.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)).texOffs(114, 48).addBox(-19.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-10.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.9548F));
		PartDefinition leg1_l = mantis.addOrReplaceChild("leg1_l", CubeListBuilder.create().texOffs(0, 54).addBox(0.0F, -0.5F, -0.5F, 10.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.0F, -14.0F, 5.4F, 0.0F, -0.5236F, -0.5934F));
		PartDefinition leg1_l2 = leg1_l.addOrReplaceChild("leg1_l2",
				CubeListBuilder.create().texOffs(42, 52).addBox(0.0F, -0.5F, -0.5F, 20.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)).texOffs(118, 48).addBox(18.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(10.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.9548F));
		return LayerDefinition.create(meshdefinition, 128, 80);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.head.yRot += netHeadYaw * 0.01222F;
		this.head.xRot += headPitch * 0.01222F;
	}

}