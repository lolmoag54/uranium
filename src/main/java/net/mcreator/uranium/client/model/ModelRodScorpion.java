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
public class ModelRodScorpion extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_rod_scorpion"), "main");
	public final ModelPart scorpion;
	public final ModelPart body;
	public final ModelPart head;
	public final ModelPart fang_r;
	public final ModelPart fang_l;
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
	public final ModelPart leg3_r;
	public final ModelPart leg3_r2;
	public final ModelPart leg3_l;
	public final ModelPart leg3_l2;
	public final ModelPart claw_r;
	public final ModelPart claw_r2;
	public final ModelPart claw_r3;
	public final ModelPart claw_l;
	public final ModelPart claw_l2;
	public final ModelPart claw_l3;
	public final ModelPart tail0;
	public final ModelPart tail1;
	public final ModelPart tail2;
	public final ModelPart tail3;
	public final ModelPart tail4;
	public final ModelPart tail5;
	public final ModelPart sting;

	public ModelRodScorpion(ModelPart root) {
		super(root);
		this.scorpion = root.getChild("scorpion");
		this.body = this.scorpion.getChild("body");
		this.head = this.body.getChild("head");
		this.fang_r = this.head.getChild("fang_r");
		this.fang_l = this.head.getChild("fang_l");
		this.leg0_r = this.scorpion.getChild("leg0_r");
		this.leg0_r2 = this.leg0_r.getChild("leg0_r2");
		this.leg0_l = this.scorpion.getChild("leg0_l");
		this.leg0_l2 = this.leg0_l.getChild("leg0_l2");
		this.leg1_r = this.scorpion.getChild("leg1_r");
		this.leg1_r2 = this.leg1_r.getChild("leg1_r2");
		this.leg1_l = this.scorpion.getChild("leg1_l");
		this.leg1_l2 = this.leg1_l.getChild("leg1_l2");
		this.leg2_r = this.scorpion.getChild("leg2_r");
		this.leg2_r2 = this.leg2_r.getChild("leg2_r2");
		this.leg2_l = this.scorpion.getChild("leg2_l");
		this.leg2_l2 = this.leg2_l.getChild("leg2_l2");
		this.leg3_r = this.scorpion.getChild("leg3_r");
		this.leg3_r2 = this.leg3_r.getChild("leg3_r2");
		this.leg3_l = this.scorpion.getChild("leg3_l");
		this.leg3_l2 = this.leg3_l.getChild("leg3_l2");
		this.claw_r = this.scorpion.getChild("claw_r");
		this.claw_r2 = this.claw_r.getChild("claw_r2");
		this.claw_r3 = this.claw_r2.getChild("claw_r3");
		this.claw_l = this.scorpion.getChild("claw_l");
		this.claw_l2 = this.claw_l.getChild("claw_l2");
		this.claw_l3 = this.claw_l2.getChild("claw_l3");
		this.tail0 = this.body.getChild("tail0");
		this.tail1 = this.tail0.getChild("tail1");
		this.tail2 = this.tail1.getChild("tail2");
		this.tail3 = this.tail2.getChild("tail3");
		this.tail4 = this.tail3.getChild("tail4");
		this.tail5 = this.tail4.getChild("tail5");
		this.sting = this.tail5.getChild("sting");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition scorpion = partdefinition.addOrReplaceChild("scorpion", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = scorpion.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -3.0F, -8.0F, 10.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(0, 35).addBox(-6.0F, -3.8F, -7.0F, 12.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(40, 24)
						.addBox(-6.0F, -3.2F, -1.0F, 12.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(88, 62).addBox(-5.0F, -4.0F, -0.4F, 10.0F, 2.0F, 4.0F, new CubeDeformation(0.06F)).texOffs(36, 35)
						.addBox(-5.0F, -2.8F, 4.0F, 10.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(0, 71).addBox(-4.0F, -3.6F, 4.4F, 8.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(24, 71)
						.addBox(-4.0F, -1.6F, 9.0F, 8.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(84, 86).addBox(-4.5F, -2.4F, -1.6F, 9.0F, 3.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(104, 86)
						.addBox(-4.5F, -2.4F, 3.5F, 9.0F, 3.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(0, 90).addBox(-4.5F, -2.4F, 8.6F, 9.0F, 3.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(56, 71)
						.addBox(-3.0F, -4.6F, -5.6F, 6.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -8.0F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(68, 62).addBox(-3.5F, -2.0F, -3.0F, 7.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(60, 94).addBox(-3.0F, -2.8F, -2.6F, 6.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(12, 98)
						.addBox(-2.6F, -1.6F, -3.6F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(18, 98).addBox(0.6F, -1.6F, -3.6F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(124, 35)
						.addBox(-3.8F, -0.6F, -2.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(124, 82).addBox(2.8F, -0.6F, -2.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -1.0F, -8.0F));
		PartDefinition fang_r = head.addOrReplaceChild("fang_r",
				CubeListBuilder.create().texOffs(116, 71).addBox(-1.0F, -0.6F, -3.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(122, 77).addBox(-0.5F, 0.0F, -4.4F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(-1.4F, 1.4F, -2.8F));
		PartDefinition fang_l = head.addOrReplaceChild("fang_l",
				CubeListBuilder.create().texOffs(68, 77).addBox(-1.0F, -0.6F, -3.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(120, 90).addBox(-0.5F, 0.0F, -4.4F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(1.4F, 1.4F, -2.8F));
		PartDefinition leg0_r = scorpion.addOrReplaceChild("leg0_r", CubeListBuilder.create().texOffs(20, 90).addBox(-8.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.0F, -7.4F, -6.0F, 0.0F, -0.5236F, 0.4538F));
		PartDefinition leg0_r2 = leg0_r.addOrReplaceChild("leg0_r2",
				CubeListBuilder.create().texOffs(94, 77).addBox(-12.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(90, 94).addBox(-11.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.4661F));
		PartDefinition leg0_l = scorpion.addOrReplaceChild("leg0_l", CubeListBuilder.create().texOffs(40, 90).addBox(0.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.0F, -7.4F, -6.0F, 0.0F, 0.5236F, -0.4538F));
		PartDefinition leg0_l2 = leg0_l.addOrReplaceChild("leg0_l2",
				CubeListBuilder.create().texOffs(0, 82).addBox(0.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(96, 94).addBox(10.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.4661F));
		PartDefinition leg1_r = scorpion.addOrReplaceChild("leg1_r", CubeListBuilder.create().texOffs(60, 90).addBox(-8.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.0F, -7.4F, -2.4F, 0.0F, -0.1745F, 0.4538F));
		PartDefinition leg1_r2 = leg1_r.addOrReplaceChild("leg1_r2",
				CubeListBuilder.create().texOffs(28, 82).addBox(-12.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(102, 94).addBox(-11.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.4661F));
		PartDefinition leg1_l = scorpion.addOrReplaceChild("leg1_l", CubeListBuilder.create().texOffs(80, 90).addBox(0.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.0F, -7.4F, -2.4F, 0.0F, 0.1745F, -0.4538F));
		PartDefinition leg1_l2 = leg1_l.addOrReplaceChild("leg1_l2",
				CubeListBuilder.create().texOffs(56, 82).addBox(0.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(108, 94).addBox(10.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.4661F));
		PartDefinition leg2_r = scorpion.addOrReplaceChild("leg2_r", CubeListBuilder.create().texOffs(100, 90).addBox(-8.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.0F, -7.4F, 1.6F, 0.0F, 0.2094F, 0.4538F));
		PartDefinition leg2_r2 = leg2_r.addOrReplaceChild("leg2_r2",
				CubeListBuilder.create().texOffs(84, 82).addBox(-12.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(114, 94).addBox(-11.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.4661F));
		PartDefinition leg2_l = scorpion.addOrReplaceChild("leg2_l", CubeListBuilder.create().texOffs(0, 94).addBox(0.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.0F, -7.4F, 1.6F, 0.0F, -0.2094F, -0.4538F));
		PartDefinition leg2_l2 = leg2_l.addOrReplaceChild("leg2_l2",
				CubeListBuilder.create().texOffs(0, 86).addBox(0.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(120, 94).addBox(10.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.4661F));
		PartDefinition leg3_r = scorpion.addOrReplaceChild("leg3_r", CubeListBuilder.create().texOffs(20, 94).addBox(-8.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.0F, -7.4F, 5.4F, 0.0F, 0.5934F, 0.4538F));
		PartDefinition leg3_r2 = leg3_r.addOrReplaceChild("leg3_r2",
				CubeListBuilder.create().texOffs(28, 86).addBox(-12.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(0, 98).addBox(-11.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-8.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.4661F));
		PartDefinition leg3_l = scorpion.addOrReplaceChild("leg3_l", CubeListBuilder.create().texOffs(40, 94).addBox(0.0F, -1.0F, -1.0F, 8.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.0F, -7.4F, 5.4F, 0.0F, -0.5934F, -0.4538F));
		PartDefinition leg3_l2 = leg3_l.addOrReplaceChild("leg3_l2",
				CubeListBuilder.create().texOffs(56, 86).addBox(0.0F, -1.0F, -1.0F, 12.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(6, 98).addBox(10.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(8.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.4661F));
		PartDefinition claw_r = scorpion.addOrReplaceChild("claw_r", CubeListBuilder.create().texOffs(0, 13).addBox(-1.5F, -1.5F, -7.0F, 3.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.6F, -7.6F, -7.0F, -0.1047F, 0.8029F, 0.0F));
		PartDefinition claw_r2 = claw_r.addOrReplaceChild("claw_r2",
				CubeListBuilder.create().texOffs(110, 0).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(22, 13).addBox(-2.5F, -2.4F, -10.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(88, 13)
						.addBox(0.4F, -1.4F, -17.0F, 2.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(118, 24).addBox(1.0F, -1.0F, -20.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(112, 82)
						.addBox(-1.5F, -2.9F, -9.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -6.4F, 0.0F, -1.0123F, 0.0F));
		PartDefinition claw_r3 = claw_r2.addOrReplaceChild("claw_r3",
				CubeListBuilder.create().texOffs(108, 13).addBox(-1.0F, -1.4F, -8.0F, 2.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(78, 77).addBox(-0.1F, -1.0F, -10.6F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.6F, 0.0F, -9.0F, 0.0F, 0.2094F, 0.0F));
		PartDefinition claw_l = scorpion.addOrReplaceChild("claw_l", CubeListBuilder.create().texOffs(44, 13).addBox(-1.5F, -1.5F, -7.0F, 3.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.6F, -7.6F, -7.0F, -0.1047F, -0.8029F, 0.0F));
		PartDefinition claw_l2 = claw_l.addOrReplaceChild("claw_l2",
				CubeListBuilder.create().texOffs(106, 35).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(66, 13).addBox(-2.5F, -2.4F, -10.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 24)
						.addBox(-2.4F, -1.4F, -17.0F, 2.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(46, 71).addBox(-2.0F, -1.0F, -20.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(78, 94)
						.addBox(-1.5F, -2.9F, -9.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -6.4F, 0.0F, 1.0123F, 0.0F));
		PartDefinition claw_l3 = claw_l2.addOrReplaceChild("claw_l3",
				CubeListBuilder.create().texOffs(20, 24).addBox(-1.0F, -1.4F, -8.0F, 2.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(86, 77).addBox(-0.9F, -1.0F, -10.6F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.6F, 0.0F, -9.0F, 0.0F, -0.2094F, 0.0F));
		PartDefinition tail0 = body.addOrReplaceChild("tail0",
				CubeListBuilder.create().texOffs(62, 0).addBox(-3.0F, -2.5F, 0.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(76, 71).addBox(-3.0F, -3.4F, 1.0F, 6.0F, 1.0F, 4.0F, new CubeDeformation(0.12F)).texOffs(0, 44)
						.addBox(-4.2F, -1.0F, -0.4F, 2.0F, 2.0F, 7.0F, new CubeDeformation(-0.12F)).texOffs(18, 44).addBox(2.2F, -1.0F, -0.4F, 2.0F, 2.0F, 7.0F, new CubeDeformation(-0.12F)),
				PartPose.offsetAndRotation(0.0F, -1.6F, 11.0F, 0.3491F, 0.0F, 0.0F));
		PartDefinition tail1 = tail0.addOrReplaceChild("tail1",
				CubeListBuilder.create().texOffs(86, 0).addBox(-3.0F, -2.5F, 0.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.06F)).texOffs(96, 71).addBox(-3.0F, -3.4F, 1.0F, 6.0F, 1.0F, 4.0F, new CubeDeformation(0.18F)).texOffs(36, 44)
						.addBox(-4.2F, -1.0F, -0.4F, 2.0F, 2.0F, 7.0F, new CubeDeformation(-0.06F)).texOffs(54, 44).addBox(2.2F, -1.0F, -0.4F, 2.0F, 2.0F, 7.0F, new CubeDeformation(-0.06F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 5.7F, 0.6283F, 0.0F, 0.0F));
		PartDefinition tail2 = tail1.addOrReplaceChild("tail2",
				CubeListBuilder.create().texOffs(74, 24).addBox(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 77).addBox(-2.5F, -2.9F, 1.0F, 5.0F, 1.0F, 4.0F, new CubeDeformation(0.12F)).texOffs(72, 44)
						.addBox(-3.7F, -1.0F, -0.4F, 2.0F, 2.0F, 7.0F, new CubeDeformation(-0.12F)).texOffs(90, 44).addBox(1.7F, -1.0F, -0.4F, 2.0F, 2.0F, 7.0F, new CubeDeformation(-0.12F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 5.7F, 0.6632F, 0.0F, 0.0F));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3",
				CubeListBuilder.create().texOffs(96, 24).addBox(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 6.0F, new CubeDeformation(0.06F)).texOffs(18, 77).addBox(-2.5F, -2.9F, 1.0F, 5.0F, 1.0F, 4.0F, new CubeDeformation(0.18F)).texOffs(108, 44)
						.addBox(-3.7F, -1.0F, -0.4F, 2.0F, 2.0F, 7.0F, new CubeDeformation(-0.06F)).texOffs(0, 53).addBox(1.7F, -1.0F, -0.4F, 2.0F, 2.0F, 7.0F, new CubeDeformation(-0.06F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 5.7F, 0.6283F, 0.0F, 0.0F));
		PartDefinition tail4 = tail3.addOrReplaceChild("tail4",
				CubeListBuilder.create().texOffs(66, 35).addBox(-2.0F, -1.5F, 0.0F, 4.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(36, 77).addBox(-2.0F, -2.4F, 1.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.12F)).texOffs(18, 53)
						.addBox(-3.2F, -1.0F, -0.4F, 2.0F, 2.0F, 7.0F, new CubeDeformation(-0.12F)).texOffs(36, 53).addBox(1.2F, -1.0F, -0.4F, 2.0F, 2.0F, 7.0F, new CubeDeformation(-0.12F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 5.7F, 0.5934F, 0.0F, 0.0F));
		PartDefinition tail5 = tail4.addOrReplaceChild("tail5",
				CubeListBuilder.create().texOffs(86, 35).addBox(-2.0F, -1.5F, 0.0F, 4.0F, 3.0F, 6.0F, new CubeDeformation(0.06F)).texOffs(52, 77).addBox(-2.0F, -2.4F, 1.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.12F)).texOffs(54, 53)
						.addBox(-3.2F, -1.0F, -0.4F, 2.0F, 2.0F, 7.0F, new CubeDeformation(-0.06F)).texOffs(72, 53).addBox(1.2F, -1.0F, -0.4F, 2.0F, 2.0F, 7.0F, new CubeDeformation(-0.06F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 5.7F, 0.5236F, 0.0F, 0.0F));
		PartDefinition sting = tail5.addOrReplaceChild("sting",
				CubeListBuilder.create().texOffs(36, 62).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(52, 62).addBox(-2.0F, -2.0F, 1.6F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(90, 53)
						.addBox(-1.7F, -1.7F, 5.0F, 1.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(108, 53).addBox(-1.7F, 0.7F, 5.0F, 1.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(0, 62)
						.addBox(0.7F, -1.7F, 5.0F, 1.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(18, 62).addBox(0.7F, 0.7F, 5.0F, 1.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(36, 0)
						.addBox(-0.5F, -0.5F, 5.0F, 1.0F, 1.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(116, 62).addBox(-2.5F, -2.5F, 8.0F, 5.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 5.6F, 0.5934F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 224);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}