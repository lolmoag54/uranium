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
public class ModelVaelkor extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_vaelkor"), "main");
	public final ModelPart vaelkor;
	public final ModelPart hips;
	public final ModelPart torso;
	public final ModelPart chest;
	public final ModelPart head;
	public final ModelPart leg_r;
	public final ModelPart knee_r;
	public final ModelPart foot_r;
	public final ModelPart leg_l;
	public final ModelPart knee_l;
	public final ModelPart foot_l;
	public final ModelPart skirt_f;
	public final ModelPart skirt_b;
	public final ModelPart skirt_r;
	public final ModelPart skirt_l;
	public final ModelPart core;
	public final ModelPart shutter_r;
	public final ModelPart shutter_l;
	public final ModelPart rods;
	public final ModelPart halo;
	public final ModelPart halo_blade0;
	public final ModelPart halo_blade1;
	public final ModelPart halo_blade2;
	public final ModelPart arm_r;
	public final ModelPart forearm_r;
	public final ModelPart hand_r;
	public final ModelPart sword;
	public final ModelPart arm_l;
	public final ModelPart forearm_l;
	public final ModelPart hand_l;
	public final ModelPart claws;
	public final ModelPart cape_1;
	public final ModelPart cape_2;
	public final ModelPart cape_3;

	public ModelVaelkor(ModelPart root) {
		super(root);
		this.vaelkor = root.getChild("vaelkor");
		this.hips = this.vaelkor.getChild("hips");
		this.torso = this.hips.getChild("torso");
		this.chest = this.torso.getChild("chest");
		this.head = this.chest.getChild("head");
		this.leg_r = this.vaelkor.getChild("leg_r");
		this.knee_r = this.leg_r.getChild("knee_r");
		this.foot_r = this.knee_r.getChild("foot_r");
		this.leg_l = this.vaelkor.getChild("leg_l");
		this.knee_l = this.leg_l.getChild("knee_l");
		this.foot_l = this.knee_l.getChild("foot_l");
		this.skirt_f = this.hips.getChild("skirt_f");
		this.skirt_b = this.hips.getChild("skirt_b");
		this.skirt_r = this.hips.getChild("skirt_r");
		this.skirt_l = this.hips.getChild("skirt_l");
		this.core = this.chest.getChild("core");
		this.shutter_r = this.core.getChild("shutter_r");
		this.shutter_l = this.core.getChild("shutter_l");
		this.rods = this.chest.getChild("rods");
		this.halo = this.chest.getChild("halo");
		this.halo_blade0 = this.halo.getChild("halo_blade0");
		this.halo_blade1 = this.halo.getChild("halo_blade1");
		this.halo_blade2 = this.halo.getChild("halo_blade2");
		this.arm_r = this.chest.getChild("arm_r");
		this.forearm_r = this.arm_r.getChild("forearm_r");
		this.hand_r = this.forearm_r.getChild("hand_r");
		this.sword = this.hand_r.getChild("sword");
		this.arm_l = this.chest.getChild("arm_l");
		this.forearm_l = this.arm_l.getChild("forearm_l");
		this.hand_l = this.forearm_l.getChild("hand_l");
		this.claws = this.hand_l.getChild("claws");
		this.cape_1 = this.chest.getChild("cape_1");
		this.cape_2 = this.cape_1.getChild("cape_2");
		this.cape_3 = this.cape_2.getChild("cape_3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition vaelkor = partdefinition.addOrReplaceChild("vaelkor", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition hips = vaelkor.addOrReplaceChild("hips",
				CubeListBuilder.create().texOffs(466, 64).addBox(-6.0F, -3.0F, -3.5F, 12.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(0, 79).addBox(-7.0F, -4.0F, -4.5F, 14.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(278, 101)
						.addBox(-2.5F, -5.0F, -5.5F, 5.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(432, 79).addBox(-7.5F, -2.0F, -4.0F, 2.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(452, 79)
						.addBox(5.5F, -2.0F, -4.0F, 2.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -32.0F, 0.0F));
		PartDefinition torso = hips
				.addOrReplaceChild(
						"torso", CubeListBuilder.create().texOffs(404, 44).addBox(-5.5F, -8.0F, -3.5F, 11.0F, 8.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(22, 91).addBox(-6.0F, -3.0F, -4.0F, 12.0F, 2.0F, 8.0F, new CubeDeformation(0.35F))
								.texOffs(62, 91).addBox(-6.0F, -5.5F, -4.0F, 12.0F, 2.0F, 8.0F, new CubeDeformation(0.2F)).texOffs(102, 91).addBox(-6.0F, -8.0F, -4.0F, 12.0F, 2.0F, 8.0F, new CubeDeformation(0.35F)),
						PartPose.offset(0.0F, -2.0F, 0.0F));
		PartDefinition chest = torso.addOrReplaceChild("chest",
				CubeListBuilder.create().texOffs(286, 0).addBox(-9.0F, -14.0F, -5.0F, 18.0F, 14.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(46, 79).addBox(-8.5F, -13.5F, -7.0F, 17.0F, 9.0F, 3.0F, new CubeDeformation(0.1F)).texOffs(290, 101)
						.addBox(-7.0F, -4.5F, -6.0F, 14.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(86, 79).addBox(-9.5F, -5.0F, -5.5F, 19.0F, 1.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(142, 91)
						.addBox(-9.5F, -14.5F, -4.0F, 19.0F, 2.0F, 8.0F, new CubeDeformation(0.2F)).texOffs(146, 79).addBox(-5.0F, -18.0F, -4.0F, 10.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(322, 101)
						.addBox(-9.4F, -11.0F, -2.5F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(334, 101).addBox(-9.4F, -8.8F, -2.5F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(346, 101)
						.addBox(-9.4F, -6.6F, -2.5F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(358, 101).addBox(8.4F, -11.0F, -2.5F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(370, 101)
						.addBox(8.4F, -8.8F, -2.5F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(382, 101).addBox(8.4F, -6.6F, -2.5F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(246, 44)
						.addBox(-6.0F, -15.0F, 5.0F, 12.0F, 13.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(0, 109).addBox(-7.0F, -13.0F, 5.0F, 14.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(36, 109)
						.addBox(-7.0F, -5.0F, 5.0F, 14.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(210, 114).addBox(-3.0F, -11.5F, 7.6F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(224, 114)
						.addBox(-3.0F, -9.5F, 7.6F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(238, 114).addBox(-3.0F, -7.5F, 7.6F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -8.0F, 0.0F));
		PartDefinition head = chest.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(106, 44).addBox(-4.0F, -10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(182, 79).addBox(-4.5F, -11.0F, -4.5F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.1F)).texOffs(302, 109)
						.addBox(-4.5F, -8.0F, -5.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(252, 114).addBox(-3.5F, -6.7F, -4.6F, 7.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)).texOffs(92, 101)
						.addBox(-4.5F, -5.4F, -5.0F, 9.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(104, 109).addBox(-0.5F, -8.0F, -5.6F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(114, 101)
						.addBox(-2.0F, -4.5F, -7.5F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(150, 109).addBox(-1.5F, -4.0F, -8.2F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(326, 64)
						.addBox(-5.2F, -9.0F, -2.0F, 1.0F, 8.0F, 5.0F, new CubeDeformation(0.1F)).texOffs(338, 64).addBox(4.2F, -9.0F, -2.0F, 1.0F, 8.0F, 5.0F, new CubeDeformation(0.1F)),
				PartPose.offset(0.0F, -16.0F, -1.0F));
		PartDefinition leg_r = vaelkor
				.addOrReplaceChild(
						"leg_r", CubeListBuilder.create().texOffs(408, 0).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 15.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(92, 64).addBox(-3.5F, 1.0F, -4.0F, 7.0F, 11.0F, 3.0F, new CubeDeformation(0.0F))
								.texOffs(174, 44).addBox(-4.0F, 1.0F, -3.0F, 2.0F, 11.0F, 6.0F, new CubeDeformation(0.1F)).texOffs(190, 109).addBox(-3.5F, 8.0F, -4.5F, 7.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
						PartPose.offset(-4.5F, -32.0F, 0.0F));
		PartDefinition knee_r = leg_r.addOrReplaceChild("knee_r",
				CubeListBuilder.create().texOffs(456, 0).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 15.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(112, 64).addBox(-3.0F, 2.0F, -3.5F, 6.0F, 11.0F, 3.0F, new CubeDeformation(0.1F)).texOffs(438, 64)
						.addBox(-2.5F, 2.0F, 1.0F, 5.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(374, 91).addBox(-3.0F, -2.5F, -4.5F, 6.0F, 5.0F, 3.0F, new CubeDeformation(0.2F)).texOffs(262, 101)
						.addBox(-1.0F, -2.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(392, 91).addBox(-3.5F, 11.5F, -4.0F, 7.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 15.0F, 0.0F));
		PartDefinition foot_r = knee_r.addOrReplaceChild("foot_r", CubeListBuilder.create().texOffs(266, 64).addBox(-3.0F, -1.0F, -6.0F, 6.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(446, 101)
				.addBox(-2.5F, 0.0F, -8.0F, 5.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(60, 101).addBox(-1.5F, -1.5F, -6.5F, 3.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 14.0F, 0.0F));
		PartDefinition knee_r_r1 = knee_r.addOrReplaceChild("knee_r_r1", CubeListBuilder.create().texOffs(442, 101).addBox(-0.5F, -3.5F, -1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -5.0F, -0.6109F, 0.0F, 0.0F));
		PartDefinition leg_l = vaelkor.addOrReplaceChild("leg_l",
				CubeListBuilder.create().texOffs(432, 0).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 15.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(130, 64).addBox(-3.5F, 1.0F, -4.0F, 7.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(190, 44)
						.addBox(2.0F, 1.0F, -3.0F, 2.0F, 11.0F, 6.0F, new CubeDeformation(0.1F)).texOffs(206, 109).addBox(-3.5F, 8.0F, -4.5F, 7.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(4.5F, -32.0F, 0.0F));
		PartDefinition knee_l = leg_l.addOrReplaceChild("knee_l",
				CubeListBuilder.create().texOffs(476, 0).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 15.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(150, 64).addBox(-3.0F, 2.0F, -3.5F, 6.0F, 11.0F, 3.0F, new CubeDeformation(0.1F)).texOffs(452, 64)
						.addBox(-2.5F, 2.0F, 1.0F, 5.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(420, 91).addBox(-3.0F, -2.5F, -4.5F, 6.0F, 5.0F, 3.0F, new CubeDeformation(0.2F)).texOffs(270, 101)
						.addBox(-1.0F, -2.0F, -6.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(438, 91).addBox(-3.5F, 11.5F, -4.0F, 7.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 15.0F, 0.0F));
		PartDefinition foot_l = knee_l.addOrReplaceChild("foot_l", CubeListBuilder.create().texOffs(296, 64).addBox(-3.0F, -1.0F, -6.0F, 6.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(464, 101)
				.addBox(-2.5F, 0.0F, -8.0F, 5.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(76, 101).addBox(-1.5F, -1.5F, -6.5F, 3.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 14.0F, 0.0F));
		PartDefinition knee_l_r2 = knee_l.addOrReplaceChild("knee_l_r2", CubeListBuilder.create().texOffs(460, 101).addBox(-0.5F, -3.5F, -1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -5.0F, -0.6109F, 0.0F, 0.0F));
		PartDefinition skirt_f = hips.addOrReplaceChild("skirt_f",
				CubeListBuilder.create().texOffs(228, 44).addBox(-4.0F, 0.0F, -1.0F, 8.0F, 15.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(478, 101).addBox(-5.0F, 0.0F, -0.5F, 10.0F, 4.0F, 1.0F, new CubeDeformation(0.1F)),
				PartPose.offset(0.0F, -1.0F, -4.5F));
		PartDefinition skirt_b = hips.addOrReplaceChild("skirt_b", CubeListBuilder.create().texOffs(64, 44).addBox(-6.0F, 0.0F, 0.0F, 12.0F, 17.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -1.0F, 4.5F));
		PartDefinition skirt_r = hips.addOrReplaceChild("skirt_r", CubeListBuilder.create().texOffs(168, 64).addBox(-1.5F, 0.0F, -4.0F, 2.0F, 6.0F, 8.0F, new CubeDeformation(0.2F)).texOffs(360, 44)
				.addBox(-2.0F, 5.0F, -4.5F, 2.0F, 6.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(472, 79).addBox(-2.3F, 10.5F, -4.5F, 2.0F, 1.0F, 9.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(-7.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.1396F));
		PartDefinition skirt_l = hips.addOrReplaceChild("skirt_l", CubeListBuilder.create().texOffs(188, 64).addBox(-0.5F, 0.0F, -4.0F, 2.0F, 6.0F, 8.0F, new CubeDeformation(0.2F)).texOffs(382, 44)
				.addBox(0.0F, 5.0F, -4.5F, 2.0F, 6.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(0, 91).addBox(0.3F, 10.5F, -4.5F, 2.0F, 1.0F, 9.0F, new CubeDeformation(0.1F)), PartPose.offsetAndRotation(7.0F, -1.0F, 0.0F, 0.0F, 0.0F, -0.1396F));
		PartDefinition chest_r3 = chest.addOrReplaceChild("chest_r3", CubeListBuilder.create().texOffs(240, 91).addBox(-7.0F, -8.0F, -1.0F, 14.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -15.0F, 4.0F, -0.2094F, 0.0F, 0.0F));
		PartDefinition chest_r4 = chest.addOrReplaceChild("chest_r4", CubeListBuilder.create().texOffs(196, 91).addBox(-3.0F, -8.0F, -1.0F, 5.0F, 9.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-8.0F, -15.0F, 3.0F, -0.2094F, 0.4887F, -0.1745F));
		PartDefinition chest_r5 = chest.addOrReplaceChild("chest_r5", CubeListBuilder.create().texOffs(208, 91).addBox(-2.0F, -8.0F, -1.0F, 5.0F, 9.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(8.0F, -15.0F, 3.0F, -0.2094F, -0.4887F, 0.1745F));
		PartDefinition core = chest.addOrReplaceChild("core",
				CubeListBuilder.create().texOffs(270, 91).addBox(-4.0F, -4.0F, -0.6F, 8.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(394, 101).addBox(-2.5F, -2.5F, -1.1F, 5.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(222, 109)
						.addBox(-5.0F, -5.0F, -1.0F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(246, 109).addBox(-5.0F, 4.0F, -1.0F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(220, 91)
						.addBox(-5.0F, -4.0F, -1.0F, 1.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(226, 91).addBox(4.0F, -4.0F, -1.0F, 1.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -7.0F, -7.0F));
		PartDefinition shutter_r = core.addOrReplaceChild("shutter_r", CubeListBuilder.create().texOffs(288, 91).addBox(0.0F, -4.0F, -0.6F, 3.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-4.0F, 0.0F, -1.6F));
		PartDefinition shutter_l = core.addOrReplaceChild("shutter_l", CubeListBuilder.create().texOffs(296, 91).addBox(-3.0F, -4.0F, -0.6F, 3.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(4.0F, 0.0F, -1.6F));
		PartDefinition rods = chest.addOrReplaceChild("rods",
				CubeListBuilder.create().texOffs(208, 64).addBox(-7.0F, -6.0F, -1.5F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(72, 109).addBox(-7.0F, -9.0F, -1.5F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.15F)).texOffs(270, 109)
						.addBox(-7.0F, -4.0F, -1.5F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.35F)).texOffs(90, 44).addBox(-4.0F, -10.0F, -1.5F, 2.0F, 16.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(80, 109)
						.addBox(-4.0F, -13.0F, -1.5F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.15F)).texOffs(278, 109).addBox(-4.0F, -8.0F, -1.5F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.35F)).texOffs(98, 44)
						.addBox(2.0F, -10.0F, -1.5F, 2.0F, 16.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(88, 109).addBox(2.0F, -13.0F, -1.5F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.15F)).texOffs(286, 109)
						.addBox(2.0F, -8.0F, -1.5F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.35F)).texOffs(216, 64).addBox(5.0F, -6.0F, -1.5F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(96, 109)
						.addBox(5.0F, -9.0F, -1.5F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.15F)).texOffs(294, 109).addBox(5.0F, -4.0F, -1.5F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.35F)),
				PartPose.offset(0.0F, -14.0F, 7.0F));
		PartDefinition head_r6 = head.addOrReplaceChild("head_r6", CubeListBuilder.create().texOffs(128, 101).addBox(-2.0F, -1.5F, -2.6F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.0F, -2.5F, -5.0F, 0.2094F, 0.6632F, 0.0F));
		PartDefinition head_r7 = head.addOrReplaceChild("head_r7", CubeListBuilder.create().texOffs(142, 101).addBox(-1.0F, -1.5F, -2.6F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.0F, -2.5F, -5.0F, 0.2094F, -0.6632F, 0.0F));
		PartDefinition head_r8 = head.addOrReplaceChild("head_r8", CubeListBuilder.create().texOffs(206, 44).addBox(-0.5F, -6.0F, -3.0F, 1.0F, 7.0F, 10.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -11.0F, -1.0F, -0.1396F, 0.0F, 0.0F));
		PartDefinition head_r9 = head.addOrReplaceChild("head_r9", CubeListBuilder.create().texOffs(350, 64).addBox(-1.0F, -1.5F, -3.5F, 2.0F, 2.0F, 11.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -11.0F, -1.0F, -0.1396F, 0.0F, 0.0F));
		PartDefinition head_r10 = head.addOrReplaceChild("head_r10", CubeListBuilder.create().texOffs(406, 101).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.7F, -10.0F, -3.1F, 0.1396F, 0.0F, -0.2443F));
		PartDefinition head_r11 = head.addOrReplaceChild("head_r11", CubeListBuilder.create().texOffs(410, 101).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.7F, -10.0F, -3.1F, 0.1396F, 0.0F, 0.2443F));
		PartDefinition head_r12 = head.addOrReplaceChild("head_r12", CubeListBuilder.create().texOffs(466, 91).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.2F, -10.0F, 0.9F, 0.0F, 0.0F, -0.3491F));
		PartDefinition head_r13 = head.addOrReplaceChild("head_r13", CubeListBuilder.create().texOffs(470, 91).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.2F, -10.0F, 0.9F, 0.0F, 0.0F, 0.3491F));
		PartDefinition head_r14 = head.addOrReplaceChild("head_r14", CubeListBuilder.create().texOffs(156, 101).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.7F, -10.0F, 3.9F, -0.2443F, 0.0F, -0.2793F));
		PartDefinition head_r15 = head.addOrReplaceChild("head_r15", CubeListBuilder.create().texOffs(160, 101).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.7F, -10.0F, 3.9F, -0.2443F, 0.0F, 0.2793F));
		PartDefinition halo = chest.addOrReplaceChild("halo", CubeListBuilder.create().texOffs(158, 109).addBox(-1.5F, -1.5F, -0.5F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -24.0F, 8.5F));
		PartDefinition halo_r16 = halo.addOrReplaceChild("halo_r16", CubeListBuilder.create().texOffs(324, 109).addBox(-3.0F, -15.0F, -0.5F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition halo_r17 = halo.addOrReplaceChild("halo_r17", CubeListBuilder.create().texOffs(338, 109).addBox(-3.0F, -15.0F, -0.5F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.3927F));
		PartDefinition halo_r18 = halo.addOrReplaceChild("halo_r18", CubeListBuilder.create().texOffs(352, 109).addBox(-3.0F, -15.0F, -0.5F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.7854F));
		PartDefinition halo_r19 = halo.addOrReplaceChild("halo_r19", CubeListBuilder.create().texOffs(366, 109).addBox(-3.0F, -15.0F, -0.5F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.1781F));
		PartDefinition halo_r20 = halo.addOrReplaceChild("halo_r20", CubeListBuilder.create().texOffs(380, 109).addBox(-3.0F, -15.0F, -0.5F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.5708F));
		PartDefinition halo_r21 = halo.addOrReplaceChild("halo_r21", CubeListBuilder.create().texOffs(394, 109).addBox(-3.0F, -15.0F, -0.5F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.9635F));
		PartDefinition halo_r22 = halo.addOrReplaceChild("halo_r22", CubeListBuilder.create().texOffs(408, 109).addBox(-3.0F, -15.0F, -0.5F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.3562F));
		PartDefinition halo_r23 = halo.addOrReplaceChild("halo_r23", CubeListBuilder.create().texOffs(422, 109).addBox(-3.0F, -15.0F, -0.5F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.7489F));
		PartDefinition halo_r24 = halo.addOrReplaceChild("halo_r24", CubeListBuilder.create().texOffs(436, 109).addBox(-3.0F, -15.0F, -0.5F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.1416F));
		PartDefinition halo_r25 = halo.addOrReplaceChild("halo_r25", CubeListBuilder.create().texOffs(450, 109).addBox(-3.0F, -15.0F, -0.5F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.5343F));
		PartDefinition halo_r26 = halo.addOrReplaceChild("halo_r26", CubeListBuilder.create().texOffs(464, 109).addBox(-3.0F, -15.0F, -0.5F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.927F));
		PartDefinition halo_r27 = halo.addOrReplaceChild("halo_r27", CubeListBuilder.create().texOffs(478, 109).addBox(-3.0F, -15.0F, -0.5F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 4.3197F));
		PartDefinition halo_r28 = halo.addOrReplaceChild("halo_r28", CubeListBuilder.create().texOffs(492, 109).addBox(-3.0F, -15.0F, -0.5F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 4.7124F));
		PartDefinition halo_r29 = halo.addOrReplaceChild("halo_r29", CubeListBuilder.create().texOffs(0, 114).addBox(-3.0F, -15.0F, -0.5F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.1051F));
		PartDefinition halo_r30 = halo.addOrReplaceChild("halo_r30", CubeListBuilder.create().texOffs(14, 114).addBox(-3.0F, -15.0F, -0.5F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.4978F));
		PartDefinition halo_r31 = halo.addOrReplaceChild("halo_r31", CubeListBuilder.create().texOffs(28, 114).addBox(-3.0F, -15.0F, -0.5F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.8905F));
		PartDefinition halo_blade0 = halo.addOrReplaceChild("halo_blade0",
				CubeListBuilder.create().texOffs(42, 114).addBox(-1.5F, -5.0F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(50, 114).addBox(-2.5F, -7.0F, -0.5F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(62, 114)
						.addBox(-3.5F, -9.0F, -0.5F, 7.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(78, 114).addBox(-4.5F, -11.0F, -0.5F, 9.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0472F));
		PartDefinition halo_blade1 = halo.addOrReplaceChild("halo_blade1",
				CubeListBuilder.create().texOffs(98, 114).addBox(-1.5F, -5.0F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(106, 114).addBox(-2.5F, -7.0F, -0.5F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(118, 114)
						.addBox(-3.5F, -9.0F, -0.5F, 7.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(134, 114).addBox(-4.5F, -11.0F, -0.5F, 9.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.1416F));
		PartDefinition halo_blade2 = halo.addOrReplaceChild("halo_blade2",
				CubeListBuilder.create().texOffs(154, 114).addBox(-1.5F, -5.0F, -0.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(162, 114).addBox(-2.5F, -7.0F, -0.5F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(174, 114)
						.addBox(-3.5F, -9.0F, -0.5F, 7.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(190, 114).addBox(-4.5F, -11.0F, -0.5F, 9.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.236F));
		PartDefinition halo_r32 = halo.addOrReplaceChild("halo_r32", CubeListBuilder.create().texOffs(166, 109).addBox(-0.5F, -18.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1963F));
		PartDefinition halo_r33 = halo.addOrReplaceChild("halo_r33", CubeListBuilder.create().texOffs(414, 101).addBox(-0.5F, -20.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.9817F));
		PartDefinition halo_r34 = halo.addOrReplaceChild("halo_r34", CubeListBuilder.create().texOffs(170, 109).addBox(-0.5F, -18.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.7671F));
		PartDefinition halo_r35 = halo.addOrReplaceChild("halo_r35", CubeListBuilder.create().texOffs(418, 101).addBox(-0.5F, -20.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.5525F));
		PartDefinition halo_r36 = halo.addOrReplaceChild("halo_r36", CubeListBuilder.create().texOffs(174, 109).addBox(-0.5F, -18.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.3379F));
		PartDefinition halo_r37 = halo.addOrReplaceChild("halo_r37", CubeListBuilder.create().texOffs(422, 101).addBox(-0.5F, -20.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 4.1233F));
		PartDefinition halo_r38 = halo.addOrReplaceChild("halo_r38", CubeListBuilder.create().texOffs(178, 109).addBox(-0.5F, -18.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 4.9087F));
		PartDefinition halo_r39 = halo.addOrReplaceChild("halo_r39", CubeListBuilder.create().texOffs(426, 101).addBox(-0.5F, -20.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.6941F));
		PartDefinition arm_r = chest.addOrReplaceChild("arm_r",
				CubeListBuilder.create().texOffs(0, 44).addBox(-3.0F, -2.0F, -3.0F, 5.0F, 14.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(276, 44).addBox(-6.0F, -6.0F, -5.0F, 9.0F, 6.0F, 10.0F, new CubeDeformation(0.2F)).texOffs(218, 79)
						.addBox(-5.5F, 0.0F, -4.5F, 8.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(354, 79).addBox(-5.0F, 3.0F, -4.0F, 7.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(252, 79)
						.addBox(-6.5F, -1.0F, -5.5F, 10.0F, 1.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(294, 79).addBox(-4.5F, 5.5F, -3.5F, 2.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-11.0F, -12.0F, 0.0F));
		PartDefinition forearm_r = arm_r.addOrReplaceChild("forearm_r",
				CubeListBuilder.create().texOffs(314, 44).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(440, 44).addBox(-3.0F, 3.0F, -3.5F, 6.0F, 8.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(474, 91)
						.addBox(-3.0F, 2.0F, -3.5F, 6.0F, 1.0F, 7.0F, new CubeDeformation(0.3F)).texOffs(0, 101).addBox(-2.5F, -2.0F, 0.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-0.5F, 11.0F, 0.0F));
		PartDefinition hand_r = forearm_r.addOrReplaceChild("hand_r", CubeListBuilder.create().texOffs(384, 79).addBox(-2.5F, -1.0F, -3.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.1F)), PartPose.offset(0.0F, 11.0F, 0.0F));
		PartDefinition sword = hand_r.addOrReplaceChild("sword",
				CubeListBuilder.create().texOffs(138, 44).addBox(-1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 16.0F, new CubeDeformation(0.0F)).texOffs(168, 101).addBox(-2.0F, -2.0F, 10.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(182, 109)
						.addBox(-1.5F, -1.5F, 13.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(466, 44).addBox(-2.0F, -6.0F, -9.0F, 4.0F, 12.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(182, 101)
						.addBox(-1.5F, -9.0F, -10.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(194, 101).addBox(-1.5F, 5.0F, -10.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(304, 91)
						.addBox(-2.5F, -2.5F, -10.0F, 5.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(72, 0).addBox(-1.0F, -3.5F, -44.0F, 2.0F, 7.0F, 35.0F, new CubeDeformation(0.0F)).texOffs(0, 0)
						.addBox(-0.5F, -4.5F, -45.0F, 1.0F, 9.0F, 35.0F, new CubeDeformation(0.0F)).texOffs(146, 0).addBox(-1.5F, -2.0F, -42.0F, 3.0F, 1.0F, 32.0F, new CubeDeformation(0.0F)).texOffs(216, 0)
						.addBox(-1.5F, 1.0F, -42.0F, 3.0F, 1.0F, 32.0F, new CubeDeformation(0.0F)).texOffs(322, 91).addBox(-2.0F, -4.0F, -19.0F, 4.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(332, 91)
						.addBox(-2.0F, -4.0F, -28.0F, 4.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(342, 91).addBox(-2.0F, -4.0F, -37.0F, 4.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(406, 79)
						.addBox(-1.0F, -3.0F, -49.0F, 2.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(376, 64).addBox(-0.5F, -4.0F, -50.0F, 1.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(352, 91)
						.addBox(-1.0F, -2.0F, -54.0F, 2.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(420, 79).addBox(-0.5F, -3.0F, -55.0F, 1.0F, 6.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(18, 101)
						.addBox(-0.5F, -2.0F, -59.0F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(126, 109).addBox(-0.5F, -1.0F, -62.0F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition arm_r_r40 = arm_r.addOrReplaceChild("arm_r_r40", CubeListBuilder.create().texOffs(108, 109).addBox(-1.0F, -5.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.0F, -5.0F, -3.0F, 0.0F, 0.0F, -0.4189F));
		PartDefinition arm_r_r41 = arm_r.addOrReplaceChild("arm_r_r41", CubeListBuilder.create().texOffs(164, 101).addBox(-1.0F, -7.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.0F, -5.0F, 0.0F, 0.0F, 0.0F, -0.4189F));
		PartDefinition arm_r_r42 = arm_r.addOrReplaceChild("arm_r_r42", CubeListBuilder.create().texOffs(112, 109).addBox(-1.0F, -5.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.0F, -5.0F, 3.0F, 0.0F, 0.0F, -0.4189F));
		PartDefinition forearm_r_r43 = forearm_r.addOrReplaceChild("forearm_r_r43", CubeListBuilder.create().texOffs(116, 109).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.6981F, 0.0F, 0.0F));
		PartDefinition arm_l = chest.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(342, 0).addBox(-2.5F, -3.0F, -4.0F, 7.0F, 16.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(0, 64).addBox(-1.5F, -6.0F, -5.0F, 8.0F, 5.0F, 10.0F, new CubeDeformation(0.1F)).texOffs(312, 79)
						.addBox(-2.0F, -1.5F, -5.5F, 10.0F, 1.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(388, 64).addBox(3.0F, 0.0F, -3.0F, 3.0F, 7.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(28, 101)
						.addBox(-1.0F, 6.0F, -5.0F, 5.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(11.0F, -12.0F, 0.0F));
		PartDefinition forearm_l = arm_l.addOrReplaceChild("forearm_l",
				CubeListBuilder.create().texOffs(372, 0).addBox(-4.5F, -1.0F, -4.5F, 9.0F, 14.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(334, 44).addBox(-5.0F, 3.0F, -5.0F, 3.0F, 6.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(36, 64)
						.addBox(3.0F, 1.0F, -3.0F, 3.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(134, 109).addBox(-3.0F, 0.0F, -5.5F, 6.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(1.5F, 13.0F, 0.0F));
		PartDefinition hand_l = forearm_l.addOrReplaceChild("hand_l", CubeListBuilder.create().texOffs(406, 64).addBox(-4.0F, -1.0F, -4.0F, 8.0F, 5.0F, 8.0F, new CubeDeformation(0.1F)), PartPose.offset(0.0F, 13.0F, 0.0F));
		PartDefinition arm_l_r44 = arm_l.addOrReplaceChild("arm_l_r44", CubeListBuilder.create().texOffs(44, 101).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.0F, -5.0F, -3.0F, 0.1745F, 0.0F, 0.4363F));
		PartDefinition arm_l_r45 = arm_l.addOrReplaceChild("arm_l_r45", CubeListBuilder.create().texOffs(232, 91).addBox(-1.0F, -8.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.0F, -5.0F, 1.0F, -0.1745F, 0.0F, 0.6109F));
		PartDefinition arm_l_r46 = arm_l.addOrReplaceChild("arm_l_r46", CubeListBuilder.create().texOffs(206, 101).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.5F, -5.0F, 3.0F, -0.3491F, 0.0F, 0.2094F));
		PartDefinition forearm_l_r47 = forearm_l.addOrReplaceChild("forearm_l_r47", CubeListBuilder.create().texOffs(366, 91).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.5F, 3.0F, 0.0F, 0.0F, 0.0F, 1.0472F));
		PartDefinition forearm_l_r48 = forearm_l.addOrReplaceChild("forearm_l_r48", CubeListBuilder.create().texOffs(214, 101).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.5F, 7.0F, 2.0F, -0.3491F, 0.0F, 1.2217F));
		PartDefinition forearm_l_r49 = forearm_l.addOrReplaceChild("forearm_l_r49", CubeListBuilder.create().texOffs(52, 101).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.5F, 4.0F, 4.0F, -1.0472F, 0.0F, 0.3491F));
		PartDefinition forearm_l_r50 = forearm_l.addOrReplaceChild("forearm_l_r50", CubeListBuilder.create().texOffs(222, 101).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.5F, 10.0F, 4.0F, -1.2217F, 0.0F, 0.0F));
		PartDefinition claws = hand_l.addOrReplaceChild("claws", CubeListBuilder.create(), PartPose.offset(0.0F, 4.0F, -1.0F));
		PartDefinition claws_r51 = claws.addOrReplaceChild("claws_r51", CubeListBuilder.create().texOffs(230, 101).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.5F, 0.0F, -2.0F, -0.384F, 0.0F, 0.0F));
		PartDefinition claws_r52 = claws.addOrReplaceChild("claws_r52", CubeListBuilder.create().texOffs(430, 101).addBox(-0.5F, -0.5F, -0.6F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.5F, 4.0F, -3.6F, 0.2094F, 0.0F, 0.0F));
		PartDefinition claws_r53 = claws.addOrReplaceChild("claws_r53", CubeListBuilder.create().texOffs(238, 101).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-0.5F, 0.0F, -2.0F, -0.384F, 0.0F, 0.0F));
		PartDefinition claws_r54 = claws.addOrReplaceChild("claws_r54", CubeListBuilder.create().texOffs(434, 101).addBox(-0.5F, -0.5F, -0.6F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-0.5F, 4.0F, -3.6F, 0.2094F, 0.0F, 0.0F));
		PartDefinition claws_r55 = claws.addOrReplaceChild("claws_r55", CubeListBuilder.create().texOffs(246, 101).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.5F, 0.0F, -2.0F, -0.384F, 0.0F, 0.0F));
		PartDefinition claws_r56 = claws.addOrReplaceChild("claws_r56", CubeListBuilder.create().texOffs(438, 101).addBox(-0.5F, -0.5F, -0.6F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.5F, 4.0F, -3.6F, 0.2094F, 0.0F, 0.0F));
		PartDefinition claws_r57 = claws.addOrReplaceChild("claws_r57", CubeListBuilder.create().texOffs(254, 101).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.5F, -1.0F, 4.0F, 0.4363F, 0.0F, 0.2618F));
		PartDefinition cape_1 = chest.addOrReplaceChild("cape_1", CubeListBuilder.create().texOffs(54, 64).addBox(-9.0F, 0.0F, 0.1F, 18.0F, 14.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -14.0F, 8.5F));
		PartDefinition cape_2 = cape_1.addOrReplaceChild("cape_2", CubeListBuilder.create().texOffs(224, 64).addBox(-10.0F, 0.0F, -0.4F, 20.0F, 13.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 13.8F, 0.5F));
		PartDefinition cape_3 = cape_2.addOrReplaceChild("cape_3", CubeListBuilder.create().texOffs(22, 44).addBox(-10.0F, 0.0F, -0.4F, 20.0F, 18.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 12.8F, 0.0F));
		return LayerDefinition.create(meshdefinition, 512, 128);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}