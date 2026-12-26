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
public class ModelLeadGolem extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_lead_golem"), "main");
	public final ModelPart golem;
	public final ModelPart body;
	public final ModelPart head;
	public final ModelPart arm_r;
	public final ModelPart arm_r2;
	public final ModelPart arm_l;
	public final ModelPart arm_l2;
	public final ModelPart leg_r;
	public final ModelPart leg_r2;
	public final ModelPart leg_r3;
	public final ModelPart leg_l;
	public final ModelPart leg_l2;
	public final ModelPart leg_l3;

	public ModelLeadGolem(ModelPart root) {
		super(root);
		this.golem = root.getChild("golem");
		this.body = this.golem.getChild("body");
		this.head = this.body.getChild("head");
		this.arm_r = this.body.getChild("arm_r");
		this.arm_r2 = this.arm_r.getChild("arm_r2");
		this.arm_l = this.body.getChild("arm_l");
		this.arm_l2 = this.arm_l.getChild("arm_l2");
		this.leg_r = this.golem.getChild("leg_r");
		this.leg_r2 = this.leg_r.getChild("leg_r2");
		this.leg_r3 = this.leg_r2.getChild("leg_r3");
		this.leg_l = this.golem.getChild("leg_l");
		this.leg_l2 = this.leg_l.getChild("leg_l2");
		this.leg_l3 = this.leg_l2.getChild("leg_l3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition golem = partdefinition.addOrReplaceChild("golem", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = golem.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -15.0F, -5.0F, 16.0F, 11.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(0, 39).addBox(-6.0F, -5.0F, -4.0F, 12.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(104, 21)
						.addBox(-8.6F, -12.0F, -5.6F, 1.0F, 2.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(40, 39).addBox(7.6F, -12.0F, -5.6F, 1.0F, 2.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(0, 75)
						.addBox(-6.0F, -15.6F, -4.0F, 12.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(0, 84).addBox(-2.5F, -3.0F, -4.7F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(26, 64)
						.addBox(-7.0F, -14.0F, 4.4F, 14.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(122, 53).addBox(-7.0F, -13.6F, -5.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(88, 75)
						.addBox(-6.5F, -17.4F, 1.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(122, 64).addBox(5.0F, -13.6F, -5.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(100, 75)
						.addBox(3.5F, -17.4F, 1.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.06F)),
				PartPose.offset(0.0F, -15.0F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(28, 21).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(0, 53).addBox(-4.5F, -8.6F, -4.5F, 9.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(12, 84)
						.addBox(-3.0F, -5.0F, -4.6F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(60, 84).addBox(-2.6F, -4.8F, -4.9F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(66, 84)
						.addBox(0.6F, -4.8F, -4.9F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(112, 75).addBox(-1.0F, -3.0F, -5.4F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(124, 0)
						.addBox(-0.5F, -11.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(120, 75).addBox(-1.0F, -12.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(54, 84)
						.addBox(0.0F, -13.0F, -0.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(0.0F, -15.0F, -1.0F));
		PartDefinition arm_r = body.addOrReplaceChild("arm_r",
				CubeListBuilder.create().texOffs(52, 0).addBox(-2.5F, -3.0F, -3.0F, 5.0F, 13.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(96, 53).addBox(-3.5F, -3.6F, -3.5F, 6.0F, 4.0F, 7.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(-10.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.0698F));
		PartDefinition arm_r2 = arm_r.addOrReplaceChild("arm_r2",
				CubeListBuilder.create().texOffs(96, 0).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 11.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(58, 64).addBox(-4.0F, 2.0F, -4.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(40, 75)
						.addBox(-3.0F, 11.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(112, 39).addBox(-3.7F, 5.0F, -1.5F, 1.0F, 4.0F, 3.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 9.6F, 0.0F, -0.1745F, 0.0F, 0.0F));
		PartDefinition arm_l = body.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(74, 0).addBox(-2.5F, -3.0F, -3.0F, 5.0F, 13.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 64).addBox(-2.5F, -3.6F, -3.5F, 6.0F, 4.0F, 7.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(10.0F, -12.0F, 0.0F, 0.0F, 0.0F, -0.0698F));
		PartDefinition arm_l2 = arm_l.addOrReplaceChild("arm_l2",
				CubeListBuilder.create().texOffs(0, 21).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 11.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(90, 64).addBox(-4.0F, 2.0F, -4.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(64, 75)
						.addBox(-3.0F, 11.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(120, 39).addBox(2.7F, 5.0F, -1.5F, 1.0F, 4.0F, 3.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 9.6F, 0.0F, -0.1745F, 0.0F, 0.0F));
		PartDefinition leg_r = golem.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(60, 21).addBox(-2.5F, -1.0F, -3.0F, 5.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.0F, -15.0F, 0.0F, -0.1625F, 0.0F, 0.0F));
		PartDefinition leg_r2 = leg_r.addOrReplaceChild("leg_r2",
				CubeListBuilder.create().texOffs(64, 39).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(26, 84).addBox(-3.0F, 0.4F, -3.6F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.3523F, 0.0F, 0.0F));
		PartDefinition leg_r3 = leg_r2.addOrReplaceChild("leg_r3", CubeListBuilder.create().texOffs(36, 53).addBox(-3.5F, -0.8F, -4.6F, 7.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.1899F, 0.0F, 0.0F));
		PartDefinition leg_l = golem.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(82, 21).addBox(-2.5F, -1.0F, -3.0F, 5.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.0F, -15.0F, 0.0F, -0.1625F, 0.0F, 0.0F));
		PartDefinition leg_l2 = leg_l.addOrReplaceChild("leg_l2",
				CubeListBuilder.create().texOffs(88, 39).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(40, 84).addBox(-3.0F, 0.4F, -3.6F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.3523F, 0.0F, 0.0F));
		PartDefinition leg_l3 = leg_l2.addOrReplaceChild("leg_l3", CubeListBuilder.create().texOffs(66, 53).addBox(-3.5F, -0.8F, -4.6F, 7.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.1899F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 224);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.head.yRot += netHeadYaw * 0.01396F;
		this.head.xRot += headPitch * 0.01396F;
	}

}