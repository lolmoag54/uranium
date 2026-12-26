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
public class ModelWasteRoach extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_waste_roach"), "main");
	public final ModelPart roach;
	public final ModelPart body;
	public final ModelPart abdomen;
	public final ModelPart wing_r;
	public final ModelPart wing_l;
	public final ModelPart head;
	public final ModelPart mand_r;
	public final ModelPart mand_l;
	public final ModelPart ant_r;
	public final ModelPart ant_r2;
	public final ModelPart ant_l;
	public final ModelPart ant_l2;
	public final ModelPart leg0_r;
	public final ModelPart leg0_r2;
	public final ModelPart leg0_l;
	public final ModelPart leg0_l2;
	public final ModelPart leg1_r;
	public final ModelPart leg1_r2;
	public final ModelPart leg1_l;
	public final ModelPart leg1_l2;
	public final ModelPart leg2_r;
	public final ModelPart leg2_r2;
	public final ModelPart leg2_l;
	public final ModelPart leg2_l2;

	public ModelWasteRoach(ModelPart root) {
		super(root);
		this.roach = root.getChild("roach");
		this.body = this.roach.getChild("body");
		this.abdomen = this.body.getChild("abdomen");
		this.wing_r = this.body.getChild("wing_r");
		this.wing_l = this.body.getChild("wing_l");
		this.head = this.body.getChild("head");
		this.mand_r = this.head.getChild("mand_r");
		this.mand_l = this.head.getChild("mand_l");
		this.ant_r = this.head.getChild("ant_r");
		this.ant_r2 = this.ant_r.getChild("ant_r2");
		this.ant_l = this.head.getChild("ant_l");
		this.ant_l2 = this.ant_l.getChild("ant_l2");
		this.leg0_r = this.roach.getChild("leg0_r");
		this.leg0_r2 = this.leg0_r.getChild("leg0_r2");
		this.leg0_l = this.roach.getChild("leg0_l");
		this.leg0_l2 = this.leg0_l.getChild("leg0_l2");
		this.leg1_r = this.roach.getChild("leg1_r");
		this.leg1_r2 = this.leg1_r.getChild("leg1_r2");
		this.leg1_l = this.roach.getChild("leg1_l");
		this.leg1_l2 = this.leg1_l.getChild("leg1_l2");
		this.leg2_r = this.roach.getChild("leg2_r");
		this.leg2_r2 = this.leg2_r.getChild("leg2_r2");
		this.leg2_l = this.roach.getChild("leg2_l");
		this.leg2_l2 = this.leg2_l.getChild("leg2_l2");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition roach = partdefinition.addOrReplaceChild("roach", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = roach.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(60, 0).addBox(-3.0F, -1.5F, -4.0F, 6.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(70, 12).addBox(-4.0F, -2.4F, -5.0F, 8.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(32, 21)
						.addBox(-3.0F, -2.9F, -4.4F, 6.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(120, 21).addBox(-1.5F, -1.0F, -5.4F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -4.0F, 0.0F));
		PartDefinition abdomen = body.addOrReplaceChild("abdomen",
				CubeListBuilder.create().texOffs(96, 12).addBox(-3.5F, -1.4F, 0.0F, 7.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(94, 21).addBox(-3.0F, -1.2F, 2.6F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.3F)).texOffs(0, 21)
						.addBox(-3.0F, -1.3F, 3.3F, 6.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(108, 21).addBox(-2.5F, -1.0F, 5.8F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(52, 21)
						.addBox(-2.0F, -1.1F, 6.5F, 4.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -0.2F, 3.6F, -0.0873F, 0.0F, 0.0F));
		PartDefinition abdomen_r1 = abdomen.addOrReplaceChild("abdomen_r1", CubeListBuilder.create().texOffs(66, 21).addBox(-0.5F, -0.6F, 0.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.2F)),
				PartPose.offsetAndRotation(-1.4F, 0.0F, 9.0F, 0.0F, -0.2793F, 0.0F));
		PartDefinition abdomen_r2 = abdomen.addOrReplaceChild("abdomen_r2", CubeListBuilder.create().texOffs(74, 21).addBox(-0.5F, -0.6F, 0.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.2F)),
				PartPose.offsetAndRotation(1.4F, 0.0F, 9.0F, 0.0F, 0.2793F, 0.0F));
		PartDefinition wing_r = body.addOrReplaceChild("wing_r",
				CubeListBuilder.create().texOffs(0, 0).addBox(-3.4F, -0.6F, 0.0F, 4.0F, 1.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(88, 0).addBox(-2.8F, -1.0F, 0.6F, 3.0F, 1.0F, 8.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(-1.4F, -2.2F, -0.6F, 0.0873F, -0.0873F, -0.0698F));
		PartDefinition wing_l = body.addOrReplaceChild("wing_l",
				CubeListBuilder.create().texOffs(30, 0).addBox(-0.6F, -0.6F, 0.0F, 4.0F, 1.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(0, 12).addBox(-0.2F, -1.0F, 0.6F, 3.0F, 1.0F, 8.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(1.4F, -2.2F, -0.6F, 0.0873F, 0.0873F, 0.0698F));
		PartDefinition head = body.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(18, 21).addBox(-2.0F, -1.2F, -3.0F, 4.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(82, 21).addBox(-2.6F, -1.0F, -2.4F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(88, 21)
						.addBox(1.6F, -1.0F, -2.4F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(116, 12).addBox(-1.5F, -1.8F, -2.6F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -0.4F, -5.0F));
		PartDefinition mand_r = head.addOrReplaceChild("mand_r", CubeListBuilder.create(), PartPose.offset(-1.2F, 1.0F, -2.8F));
		PartDefinition mand_r_r3 = mand_r.addOrReplaceChild("mand_r_r3", CubeListBuilder.create().texOffs(0, 27).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.2443F, 0.0F));
		PartDefinition mand_l = head.addOrReplaceChild("mand_l", CubeListBuilder.create(), PartPose.offset(1.2F, 1.0F, -2.8F));
		PartDefinition mand_l_r4 = mand_l.addOrReplaceChild("mand_l_r4", CubeListBuilder.create().texOffs(6, 27).addBox(-0.5F, -0.5F, -2.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.2443F, 0.0F));
		PartDefinition ant_r = head.addOrReplaceChild("ant_r", CubeListBuilder.create().texOffs(110, 0).addBox(-0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 7.0F, new CubeDeformation(-0.25F)),
				PartPose.offsetAndRotation(-1.1F, -1.0F, -2.8F, -0.4538F, 0.4189F, 0.0F));
		PartDefinition ant_r2 = ant_r.addOrReplaceChild("ant_r2", CubeListBuilder.create().texOffs(22, 12).addBox(-0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 7.0F, new CubeDeformation(-0.3F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -6.6F, 0.5236F, 0.2094F, 0.0F));
		PartDefinition ant_l = head.addOrReplaceChild("ant_l", CubeListBuilder.create().texOffs(38, 12).addBox(-0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 7.0F, new CubeDeformation(-0.25F)),
				PartPose.offsetAndRotation(1.1F, -1.0F, -2.8F, -0.4538F, -0.4189F, 0.0F));
		PartDefinition ant_l2 = ant_l.addOrReplaceChild("ant_l2", CubeListBuilder.create().texOffs(54, 12).addBox(-0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 7.0F, new CubeDeformation(-0.3F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -6.6F, 0.5236F, -0.2094F, 0.0F));
		PartDefinition leg0_r = roach.addOrReplaceChild("leg0_r", CubeListBuilder.create().texOffs(0, 30).addBox(-5.0F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.8F, -3.4F, -3.0F, 0.0F, -0.4189F, 0.4887F));
		PartDefinition leg0_r2 = leg0_r.addOrReplaceChild("leg0_r2",
				CubeListBuilder.create().texOffs(44, 27).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)).texOffs(48, 30).addBox(-5.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-5.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5359F));
		PartDefinition leg0_l = roach.addOrReplaceChild("leg0_l", CubeListBuilder.create().texOffs(12, 30).addBox(0.0F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.8F, -3.4F, -3.0F, 0.0F, 0.4189F, -0.4887F));
		PartDefinition leg0_l2 = leg0_l.addOrReplaceChild("leg0_l2",
				CubeListBuilder.create().texOffs(58, 27).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)).texOffs(52, 30).addBox(4.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5359F));
		PartDefinition leg1_r = roach.addOrReplaceChild("leg1_r", CubeListBuilder.create().texOffs(24, 30).addBox(-5.0F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.8F, -3.4F, 0.0F, 0.0F, 0.0698F, 0.4887F));
		PartDefinition leg1_r2 = leg1_r.addOrReplaceChild("leg1_r2",
				CubeListBuilder.create().texOffs(72, 27).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)).texOffs(56, 30).addBox(-5.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-5.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5359F));
		PartDefinition leg1_l = roach.addOrReplaceChild("leg1_l", CubeListBuilder.create().texOffs(36, 30).addBox(0.0F, -0.5F, -0.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.8F, -3.4F, 0.0F, 0.0F, -0.0698F, -0.4887F));
		PartDefinition leg1_l2 = leg1_l.addOrReplaceChild("leg1_l2",
				CubeListBuilder.create().texOffs(86, 27).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)).texOffs(60, 30).addBox(4.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5359F));
		PartDefinition leg2_r = roach.addOrReplaceChild("leg2_r", CubeListBuilder.create().texOffs(100, 27).addBox(-6.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.8F, -3.4F, 2.6F, 0.0F, 0.5934F, 0.4887F));
		PartDefinition leg2_r2 = leg2_r.addOrReplaceChild("leg2_r2",
				CubeListBuilder.create().texOffs(12, 27).addBox(-7.0F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)).texOffs(64, 30).addBox(-6.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.5359F));
		PartDefinition leg2_l = roach.addOrReplaceChild("leg2_l", CubeListBuilder.create().texOffs(114, 27).addBox(0.0F, -0.5F, -0.5F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.8F, -3.4F, 2.6F, 0.0F, -0.5934F, -0.4887F));
		PartDefinition leg2_l2 = leg2_l.addOrReplaceChild("leg2_l2",
				CubeListBuilder.create().texOffs(28, 27).addBox(0.0F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F, new CubeDeformation(-0.12F)).texOffs(68, 30).addBox(5.5F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5359F));
		return LayerDefinition.create(meshdefinition, 128, 64);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.head.yRot += netHeadYaw * 0.00698F;
		this.head.xRot += headPitch * 0.00698F;
	}

}