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
public class ModelCableCentipede extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_cable_centipede"), "main");
	public final ModelPart centi;
	public final ModelPart head;
	public final ModelPart pin_r;
	public final ModelPart pin_l;
	public final ModelPart seg0;
	public final ModelPart leg0_r;
	public final ModelPart leg0_l;
	public final ModelPart seg1;
	public final ModelPart leg1_r;
	public final ModelPart leg1_l;
	public final ModelPart seg2;
	public final ModelPart leg2_r;
	public final ModelPart leg2_l;
	public final ModelPart seg3;
	public final ModelPart leg3_r;
	public final ModelPart leg3_l;
	public final ModelPart seg4;
	public final ModelPart leg4_r;
	public final ModelPart leg4_l;
	public final ModelPart seg5;
	public final ModelPart leg5_r;
	public final ModelPart leg5_l;
	public final ModelPart seg6;
	public final ModelPart leg6_r;
	public final ModelPart leg6_l;
	public final ModelPart seg7;
	public final ModelPart leg7_r;
	public final ModelPart leg7_l;

	public ModelCableCentipede(ModelPart root) {
		super(root);
		this.centi = root.getChild("centi");
		this.head = this.centi.getChild("head");
		this.pin_r = this.head.getChild("pin_r");
		this.pin_l = this.head.getChild("pin_l");
		this.seg0 = this.head.getChild("seg0");
		this.leg0_r = this.seg0.getChild("leg0_r");
		this.leg0_l = this.seg0.getChild("leg0_l");
		this.seg1 = this.seg0.getChild("seg1");
		this.leg1_r = this.seg1.getChild("leg1_r");
		this.leg1_l = this.seg1.getChild("leg1_l");
		this.seg2 = this.seg1.getChild("seg2");
		this.leg2_r = this.seg2.getChild("leg2_r");
		this.leg2_l = this.seg2.getChild("leg2_l");
		this.seg3 = this.seg2.getChild("seg3");
		this.leg3_r = this.seg3.getChild("leg3_r");
		this.leg3_l = this.seg3.getChild("leg3_l");
		this.seg4 = this.seg3.getChild("seg4");
		this.leg4_r = this.seg4.getChild("leg4_r");
		this.leg4_l = this.seg4.getChild("leg4_l");
		this.seg5 = this.seg4.getChild("seg5");
		this.leg5_r = this.seg5.getChild("leg5_r");
		this.leg5_l = this.seg5.getChild("leg5_l");
		this.seg6 = this.seg5.getChild("seg6");
		this.leg6_r = this.seg6.getChild("leg6_r");
		this.leg6_l = this.seg6.getChild("leg6_l");
		this.seg7 = this.seg6.getChild("seg7");
		this.leg7_r = this.seg7.getChild("leg7_r");
		this.leg7_l = this.seg7.getChild("leg7_l");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition centi = partdefinition.addOrReplaceChild("centi", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition head = centi.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -2.5F, -5.0F, 7.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(14, 28).addBox(-3.0F, -3.2F, -4.0F, 6.0F, 1.0F, 5.0F, new CubeDeformation(0.06F)).texOffs(88, 35)
						.addBox(-2.6F, -1.6F, -5.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(94, 35).addBox(0.6F, -1.6F, -5.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -5.0F, -16.0F));
		PartDefinition head_r1 = head.addOrReplaceChild("head_r1", CubeListBuilder.create().texOffs(88, 11).addBox(-0.5F, -1.0F, -6.0F, 1.0F, 1.0F, 7.0F, new CubeDeformation(-0.15F)),
				PartPose.offsetAndRotation(-2.0F, -3.0F, -4.0F, -0.3491F, 0.3491F, 0.0F));
		PartDefinition head_r2 = head.addOrReplaceChild("head_r2", CubeListBuilder.create().texOffs(104, 11).addBox(-0.5F, -1.0F, -6.0F, 1.0F, 1.0F, 7.0F, new CubeDeformation(-0.15F)),
				PartPose.offsetAndRotation(2.0F, -3.0F, -4.0F, -0.3491F, -0.3491F, 0.0F));
		PartDefinition pin_r = head.addOrReplaceChild("pin_r",
				CubeListBuilder.create().texOffs(114, 0).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(100, 35).addBox(-0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.05F)),
				PartPose.offsetAndRotation(-2.0F, 1.0F, -4.6F, 0.0F, 0.1745F, 0.0F));
		PartDefinition pin_l = head.addOrReplaceChild("pin_l",
				CubeListBuilder.create().texOffs(0, 28).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(106, 35).addBox(-0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.05F)),
				PartPose.offsetAndRotation(2.0F, 1.0F, -4.6F, 0.0F, -0.1745F, 0.0F));
		PartDefinition seg0 = head.addOrReplaceChild("seg0",
				CubeListBuilder.create().texOffs(26, 0).addBox(-3.0F, -2.5F, 0.2F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(0, 21).addBox(-3.5F, -3.0F, 0.0F, 7.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(104, 28)
						.addBox(-1.5F, -3.2F, 1.6F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(122, 35).addBox(-0.5F, -3.6F, 2.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 1.0F));
		PartDefinition leg0_r = seg0.addOrReplaceChild("leg0_r",
				CubeListBuilder.create().texOffs(112, 35).addBox(-4.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(120, 11).addBox(-4.0F, -0.2F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-3.0F, 1.0F, 2.6F, 0.0F, 0.0F, 0.1745F));
		PartDefinition leg0_l = seg0.addOrReplaceChild("leg0_l",
				CubeListBuilder.create().texOffs(0, 39).addBox(0.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(124, 11).addBox(3.0F, -0.2F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(3.0F, 1.0F, 2.6F, 0.0F, 0.0F, -0.1745F));
		PartDefinition seg1 = seg0.addOrReplaceChild("seg1",
				CubeListBuilder.create().texOffs(48, 0).addBox(-3.0F, -2.5F, 0.2F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(16, 21).addBox(-3.5F, -3.0F, 0.0F, 7.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(116, 28)
						.addBox(-1.5F, -3.2F, 1.6F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(120, 39).addBox(-0.5F, -3.6F, 2.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 5.4F));
		PartDefinition leg1_r = seg1.addOrReplaceChild("leg1_r",
				CubeListBuilder.create().texOffs(10, 39).addBox(-4.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(48, 28).addBox(-4.0F, -0.2F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-3.0F, 1.0F, 2.6F, 0.0F, 0.0F, 0.1745F));
		PartDefinition leg1_l = seg1.addOrReplaceChild("leg1_l",
				CubeListBuilder.create().texOffs(20, 39).addBox(0.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(52, 28).addBox(3.0F, -0.2F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(3.0F, 1.0F, 2.6F, 0.0F, 0.0F, -0.1745F));
		PartDefinition seg2 = seg1.addOrReplaceChild("seg2",
				CubeListBuilder.create().texOffs(70, 0).addBox(-3.0F, -2.5F, 0.2F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(32, 21).addBox(-3.5F, -3.0F, 0.0F, 7.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 35)
						.addBox(-1.5F, -3.2F, 1.6F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(124, 39).addBox(-0.5F, -3.6F, 2.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 5.4F));
		PartDefinition leg2_r = seg2.addOrReplaceChild("leg2_r",
				CubeListBuilder.create().texOffs(30, 39).addBox(-4.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(56, 28).addBox(-4.0F, -0.2F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-3.0F, 1.0F, 2.6F, 0.0F, 0.0F, 0.1745F));
		PartDefinition leg2_l = seg2.addOrReplaceChild("leg2_l",
				CubeListBuilder.create().texOffs(40, 39).addBox(0.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(60, 28).addBox(3.0F, -0.2F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(3.0F, 1.0F, 2.6F, 0.0F, 0.0F, -0.1745F));
		PartDefinition seg3 = seg2.addOrReplaceChild("seg3",
				CubeListBuilder.create().texOffs(92, 0).addBox(-3.0F, -2.5F, 0.2F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(48, 21).addBox(-3.5F, -3.0F, 0.0F, 7.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(12, 35)
						.addBox(-1.5F, -3.2F, 1.6F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(30, 41).addBox(-0.5F, -3.6F, 2.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 5.4F));
		PartDefinition leg3_r = seg3.addOrReplaceChild("leg3_r",
				CubeListBuilder.create().texOffs(50, 39).addBox(-4.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(64, 28).addBox(-4.0F, -0.2F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-3.0F, 1.0F, 2.6F, 0.0F, 0.0F, 0.1745F));
		PartDefinition leg3_l = seg3.addOrReplaceChild("leg3_l",
				CubeListBuilder.create().texOffs(60, 39).addBox(0.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(68, 28).addBox(3.0F, -0.2F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(3.0F, 1.0F, 2.6F, 0.0F, 0.0F, -0.1745F));
		PartDefinition seg4 = seg3.addOrReplaceChild("seg4",
				CubeListBuilder.create().texOffs(0, 11).addBox(-3.0F, -2.5F, 0.2F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(64, 21).addBox(-3.5F, -3.0F, 0.0F, 7.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(24, 35)
						.addBox(-1.5F, -3.2F, 1.6F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(34, 41).addBox(-0.5F, -3.6F, 2.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 5.4F));
		PartDefinition leg4_r = seg4.addOrReplaceChild("leg4_r",
				CubeListBuilder.create().texOffs(70, 39).addBox(-4.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(72, 28).addBox(-4.0F, -0.2F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-3.0F, 1.0F, 2.6F, 0.0F, 0.0F, 0.1745F));
		PartDefinition leg4_l = seg4.addOrReplaceChild("leg4_l",
				CubeListBuilder.create().texOffs(80, 39).addBox(0.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(76, 28).addBox(3.0F, -0.2F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(3.0F, 1.0F, 2.6F, 0.0F, 0.0F, -0.1745F));
		PartDefinition seg5 = seg4.addOrReplaceChild("seg5",
				CubeListBuilder.create().texOffs(22, 11).addBox(-3.0F, -2.5F, 0.2F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(80, 21).addBox(-3.5F, -3.0F, 0.0F, 7.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(36, 35)
						.addBox(-1.5F, -3.2F, 1.6F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(38, 41).addBox(-0.5F, -3.6F, 2.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 5.4F));
		PartDefinition leg5_r = seg5.addOrReplaceChild("leg5_r",
				CubeListBuilder.create().texOffs(90, 39).addBox(-4.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(80, 28).addBox(-4.0F, -0.2F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-3.0F, 1.0F, 2.6F, 0.0F, 0.0F, 0.1745F));
		PartDefinition leg5_l = seg5.addOrReplaceChild("leg5_l",
				CubeListBuilder.create().texOffs(100, 39).addBox(0.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(84, 28).addBox(3.0F, -0.2F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(3.0F, 1.0F, 2.6F, 0.0F, 0.0F, -0.1745F));
		PartDefinition seg6 = seg5.addOrReplaceChild("seg6",
				CubeListBuilder.create().texOffs(44, 11).addBox(-3.0F, -2.5F, 0.2F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(96, 21).addBox(-3.5F, -3.0F, 0.0F, 7.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(48, 35)
						.addBox(-1.5F, -3.2F, 1.6F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(42, 41).addBox(-0.5F, -3.6F, 2.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 5.4F));
		PartDefinition leg6_r = seg6.addOrReplaceChild("leg6_r",
				CubeListBuilder.create().texOffs(110, 39).addBox(-4.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(88, 28).addBox(-4.0F, -0.2F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-3.0F, 1.0F, 2.6F, 0.0F, 0.0F, 0.1745F));
		PartDefinition leg6_l = seg6.addOrReplaceChild("leg6_l",
				CubeListBuilder.create().texOffs(0, 41).addBox(0.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(92, 28).addBox(3.0F, -0.2F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(3.0F, 1.0F, 2.6F, 0.0F, 0.0F, -0.1745F));
		PartDefinition seg7 = seg6.addOrReplaceChild("seg7",
				CubeListBuilder.create().texOffs(66, 11).addBox(-3.0F, -2.5F, 0.2F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(112, 21).addBox(-3.5F, -3.0F, 0.0F, 7.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(60, 35)
						.addBox(-1.5F, -3.2F, 1.6F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(46, 41).addBox(-0.5F, -3.6F, 2.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(36, 28)
						.addBox(-1.5F, -1.5F, 5.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(72, 35).addBox(-1.5F, -1.0F, 7.6F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(80, 35)
						.addBox(0.5F, -1.0F, 7.6F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.06F)),
				PartPose.offset(0.0F, 0.0F, 5.4F));
		PartDefinition leg7_r = seg7.addOrReplaceChild("leg7_r",
				CubeListBuilder.create().texOffs(10, 41).addBox(-4.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(96, 28).addBox(-4.0F, -0.2F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-3.0F, 1.0F, 2.6F, 0.0F, 0.0F, 0.1745F));
		PartDefinition leg7_l = seg7.addOrReplaceChild("leg7_l",
				CubeListBuilder.create().texOffs(20, 41).addBox(0.0F, -0.5F, -0.5F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(100, 28).addBox(3.0F, -0.2F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(3.0F, 1.0F, 2.6F, 0.0F, 0.0F, -0.1745F));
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