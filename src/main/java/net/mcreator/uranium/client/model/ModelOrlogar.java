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
public class ModelOrlogar extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_orlogar"), "main");
	public final ModelPart orlogar;
	public final ModelPart hips;
	public final ModelPart torso;
	public final ModelPart pendulum;
	public final ModelPart chest;
	public final ModelPart hour_hand;
	public final ModelPart minute_hand;
	public final ModelPart gear_big;
	public final ModelPart gear_small;
	public final ModelPart winding_key;
	public final ModelPart head;
	public final ModelPart hammer;
	public final ModelPart arm_r;
	public final ModelPart forearm_r;
	public final ModelPart hand_r;
	public final ModelPart arm_l;
	public final ModelPart forearm_l;
	public final ModelPart hand_l;
	public final ModelPart lance;
	public final ModelPart chain;
	public final ModelPart watch;
	public final ModelPart leg_r;
	public final ModelPart knee_r;
	public final ModelPart foot_r;
	public final ModelPart leg_l;
	public final ModelPart knee_l;
	public final ModelPart foot_l;
	public final ModelPart apron;
	public final ModelPart coat_r;
	public final ModelPart side_r;
	public final ModelPart coat_l;
	public final ModelPart side_l;

	public ModelOrlogar(ModelPart root) {
		super(root);
		this.orlogar = root.getChild("orlogar");
		this.hips = this.orlogar.getChild("hips");
		this.torso = this.hips.getChild("torso");
		this.pendulum = this.torso.getChild("pendulum");
		this.chest = this.torso.getChild("chest");
		this.hour_hand = this.chest.getChild("hour_hand");
		this.minute_hand = this.chest.getChild("minute_hand");
		this.gear_big = this.chest.getChild("gear_big");
		this.gear_small = this.chest.getChild("gear_small");
		this.winding_key = this.chest.getChild("winding_key");
		this.head = this.chest.getChild("head");
		this.hammer = this.head.getChild("hammer");
		this.arm_r = this.chest.getChild("arm_r");
		this.forearm_r = this.arm_r.getChild("forearm_r");
		this.hand_r = this.forearm_r.getChild("hand_r");
		this.arm_l = this.chest.getChild("arm_l");
		this.forearm_l = this.arm_l.getChild("forearm_l");
		this.hand_l = this.forearm_l.getChild("hand_l");
		this.lance = this.hand_r.getChild("lance");
		this.chain = this.hand_l.getChild("chain");
		this.watch = this.chain.getChild("watch");
		this.leg_r = this.orlogar.getChild("leg_r");
		this.knee_r = this.leg_r.getChild("knee_r");
		this.foot_r = this.knee_r.getChild("foot_r");
		this.leg_l = this.orlogar.getChild("leg_l");
		this.knee_l = this.leg_l.getChild("knee_l");
		this.foot_l = this.knee_l.getChild("foot_l");
		this.apron = this.hips.getChild("apron");
		this.coat_r = this.hips.getChild("coat_r");
		this.side_r = this.hips.getChild("side_r");
		this.coat_l = this.hips.getChild("coat_l");
		this.side_l = this.hips.getChild("side_l");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition orlogar = partdefinition.addOrReplaceChild("orlogar", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition hips = orlogar.addOrReplaceChild("hips",
				CubeListBuilder.create().texOffs(472, 0).addBox(-6.0F, -3.0F, -4.0F, 12.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(308, 38).addBox(-7.0F, -4.0F, -5.0F, 14.0F, 2.0F, 10.0F, new CubeDeformation(0.2F)).texOffs(350, 71)
						.addBox(-3.0F, -4.8F, -6.0F, 6.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(486, 82).addBox(-1.0F, -4.0F, -7.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(110, 62)
						.addBox(-9.0F, -3.0F, -3.3F, 2.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(106, 71).addBox(7.0F, -3.0F, -2.0F, 2.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(262, 82)
						.addBox(7.4F, -6.0F, -1.4F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(108, 86).addBox(7.4F, -5.0F, 0.4F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -26.0F, 0.0F));
		PartDefinition torso = hips.addOrReplaceChild("torso",
				CubeListBuilder.create().texOffs(356, 0).addBox(-7.0F, -11.0F, 2.0F, 14.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(292, 38).addBox(-7.0F, -11.0F, -5.0F, 2.0F, 11.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(300, 38)
						.addBox(5.0F, -11.0F, -5.0F, 2.0F, 11.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(260, 51).addBox(-7.0F, -2.2F, -5.5F, 14.0F, 2.0F, 8.0F, new CubeDeformation(0.1F)).texOffs(304, 51)
						.addBox(-7.0F, -12.0F, -5.2F, 14.0F, 2.0F, 8.0F, new CubeDeformation(0.2F)).texOffs(268, 38).addBox(-6.6F, -10.0F, -3.0F, 1.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(280, 38)
						.addBox(5.6F, -10.0F, -3.0F, 1.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(122, 62).addBox(-1.0F, -10.0F, 0.9F, 2.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -3.0F, 0.0F));
		PartDefinition pendulum = torso.addOrReplaceChild("pendulum", CubeListBuilder.create().texOffs(134, 71).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(158, 71)
				.addBox(-2.0F, 5.0F, -1.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(492, 82).addBox(-1.0F, 6.0F, -1.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -10.0F, -1.6F));
		PartDefinition chest = torso.addOrReplaceChild("chest",
				CubeListBuilder.create().texOffs(100, 51).addBox(-5.0F, -20.0F, -4.0F, 10.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(466, 38).addBox(-7.0F, -18.0F, -4.0F, 14.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(412, 38)
						.addBox(-9.0F, -16.0F, -4.0F, 18.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(202, 0).addBox(-10.0F, -14.0F, -4.0F, 20.0F, 8.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(0, 51)
						.addBox(-9.0F, -6.0F, -4.0F, 18.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(54, 51).addBox(-7.0F, -4.0F, -4.0F, 14.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(138, 51)
						.addBox(-5.0F, -2.0F, -4.0F, 10.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(116, 78).addBox(-5.0F, -21.0F, -6.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(476, 71)
						.addBox(-8.0F, -19.0F, -6.0F, 16.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(0, 78).addBox(-9.0F, -17.0F, -6.0F, 18.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(388, 71)
						.addBox(-10.0F, -15.0F, -6.0F, 20.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(190, 62).addBox(-11.0F, -13.0F, -6.0F, 22.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(432, 71)
						.addBox(-10.0F, -7.0F, -6.0F, 20.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(40, 78).addBox(-9.0F, -5.0F, -6.0F, 18.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(80, 78)
						.addBox(-8.0F, -3.0F, -6.0F, 16.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(140, 78).addBox(-5.0F, -1.0F, -6.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(356, 38)
						.addBox(-11.0F, -18.8F, -3.4F, 22.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(132, 62).addBox(-12.0F, -17.7F, -2.6F, 24.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(232, 51)
						.addBox(-3.0F, -24.45F, -3.0F, 6.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(348, 51).addBox(-4.0F, -22.6F, -3.8F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -11.0F, 0.0F));
		PartDefinition chest_r1 = chest.addOrReplaceChild("chest_r1", CubeListBuilder.create().texOffs(164, 78).addBox(-2.5F, -11.6F, 0.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -10.0F, -7.4F));
		PartDefinition chest_r2 = chest.addOrReplaceChild("chest_r2", CubeListBuilder.create().texOffs(178, 78).addBox(-2.5F, -11.6F, -0.15F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, -7.4F, 0.0F, 0.0F, 0.3927F));
		PartDefinition chest_r3 = chest.addOrReplaceChild("chest_r3", CubeListBuilder.create().texOffs(192, 78).addBox(-2.5F, -11.6F, 0.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, -7.4F, 0.0F, 0.0F, 0.7854F));
		PartDefinition chest_r4 = chest.addOrReplaceChild("chest_r4", CubeListBuilder.create().texOffs(206, 78).addBox(-2.5F, -11.6F, -0.15F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, -7.4F, 0.0F, 0.0F, 1.1781F));
		PartDefinition chest_r5 = chest.addOrReplaceChild("chest_r5", CubeListBuilder.create().texOffs(220, 78).addBox(-2.5F, -11.6F, 0.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, -7.4F, 0.0F, 0.0F, 1.5708F));
		PartDefinition chest_r6 = chest.addOrReplaceChild("chest_r6", CubeListBuilder.create().texOffs(234, 78).addBox(-2.5F, -11.6F, -0.15F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, -7.4F, 0.0F, 0.0F, 1.9635F));
		PartDefinition chest_r7 = chest.addOrReplaceChild("chest_r7", CubeListBuilder.create().texOffs(248, 78).addBox(-2.5F, -11.6F, 0.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, -7.4F, 0.0F, 0.0F, 2.3562F));
		PartDefinition chest_r8 = chest.addOrReplaceChild("chest_r8", CubeListBuilder.create().texOffs(262, 78).addBox(-2.5F, -11.6F, -0.15F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, -7.4F, 0.0F, 0.0F, 2.7489F));
		PartDefinition chest_r9 = chest.addOrReplaceChild("chest_r9", CubeListBuilder.create().texOffs(276, 78).addBox(-2.5F, -11.6F, 0.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, -7.4F, 0.0F, 0.0F, 3.1416F));
		PartDefinition chest_r10 = chest.addOrReplaceChild("chest_r10", CubeListBuilder.create().texOffs(290, 78).addBox(-2.5F, -11.6F, -0.15F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, -7.4F, 0.0F, 0.0F, 3.5343F));
		PartDefinition chest_r11 = chest.addOrReplaceChild("chest_r11", CubeListBuilder.create().texOffs(304, 78).addBox(-2.5F, -11.6F, 0.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, -7.4F, 0.0F, 0.0F, 3.927F));
		PartDefinition chest_r12 = chest.addOrReplaceChild("chest_r12", CubeListBuilder.create().texOffs(318, 78).addBox(-2.5F, -11.6F, -0.15F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, -7.4F, 0.0F, 0.0F, 4.3197F));
		PartDefinition chest_r13 = chest.addOrReplaceChild("chest_r13", CubeListBuilder.create().texOffs(332, 78).addBox(-2.5F, -11.6F, 0.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, -7.4F, 0.0F, 0.0F, 4.7124F));
		PartDefinition chest_r14 = chest.addOrReplaceChild("chest_r14", CubeListBuilder.create().texOffs(346, 78).addBox(-2.5F, -11.6F, -0.15F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, -7.4F, 0.0F, 0.0F, 5.1051F));
		PartDefinition chest_r15 = chest.addOrReplaceChild("chest_r15", CubeListBuilder.create().texOffs(360, 78).addBox(-2.5F, -11.6F, 0.0F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, -7.4F, 0.0F, 0.0F, 5.4978F));
		PartDefinition chest_r16 = chest.addOrReplaceChild("chest_r16", CubeListBuilder.create().texOffs(374, 78).addBox(-2.5F, -11.6F, -0.15F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, -7.4F, 0.0F, 0.0F, 5.8905F));
		PartDefinition chest_r17 = chest.addOrReplaceChild("chest_r17", CubeListBuilder.create().texOffs(142, 82).addBox(-1.0F, -8.6F, -6.7F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -10.0F, 0.0F));
		PartDefinition chest_r18 = chest.addOrReplaceChild("chest_r18", CubeListBuilder.create().texOffs(112, 86).addBox(-0.5F, -8.6F, -6.7F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.5236F));
		PartDefinition chest_r19 = chest.addOrReplaceChild("chest_r19", CubeListBuilder.create().texOffs(116, 86).addBox(-0.5F, -8.6F, -6.7F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 1.0472F));
		PartDefinition chest_r20 = chest.addOrReplaceChild("chest_r20", CubeListBuilder.create().texOffs(148, 82).addBox(-1.0F, -8.6F, -6.7F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 1.5708F));
		PartDefinition chest_r21 = chest.addOrReplaceChild("chest_r21", CubeListBuilder.create().texOffs(120, 86).addBox(-0.5F, -8.6F, -6.7F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 2.0944F));
		PartDefinition chest_r22 = chest.addOrReplaceChild("chest_r22", CubeListBuilder.create().texOffs(124, 86).addBox(-0.5F, -8.6F, -6.7F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 2.618F));
		PartDefinition chest_r23 = chest.addOrReplaceChild("chest_r23", CubeListBuilder.create().texOffs(154, 82).addBox(-1.0F, -8.6F, -6.7F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 3.1416F));
		PartDefinition chest_r24 = chest.addOrReplaceChild("chest_r24", CubeListBuilder.create().texOffs(128, 86).addBox(-0.5F, -8.6F, -6.7F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 3.6652F));
		PartDefinition chest_r25 = chest.addOrReplaceChild("chest_r25", CubeListBuilder.create().texOffs(132, 86).addBox(-0.5F, -8.6F, -6.7F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 4.1888F));
		PartDefinition chest_r26 = chest.addOrReplaceChild("chest_r26", CubeListBuilder.create().texOffs(160, 82).addBox(-1.0F, -8.6F, -6.7F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 4.7124F));
		PartDefinition chest_r27 = chest.addOrReplaceChild("chest_r27", CubeListBuilder.create().texOffs(136, 86).addBox(-0.5F, -8.6F, -6.7F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 5.236F));
		PartDefinition chest_r28 = chest.addOrReplaceChild("chest_r28", CubeListBuilder.create().texOffs(140, 86).addBox(-0.5F, -8.6F, -6.7F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, 0.0F, 0.0F, 5.7596F));
		PartDefinition hour_hand = chest.addOrReplaceChild("hour_hand",
				CubeListBuilder.create().texOffs(116, 71).addBox(-1.0F, -5.0F, -0.4F, 2.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(382, 82).addBox(-1.5F, -4.6F, -0.6F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, -7.1F, 0.0F, 0.0F, -1.0472F));
		PartDefinition minute_hand = chest.addOrReplaceChild("minute_hand",
				CubeListBuilder.create().texOffs(256, 51).addBox(-0.5F, -8.0F, -0.4F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(498, 82).addBox(-1.0F, -1.0F, -0.7F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, -8.0F, 0.0F, 0.0F, 1.0472F));
		PartDefinition gear_big = chest.addOrReplaceChild("gear_big", CubeListBuilder.create().texOffs(76, 0).addBox(-1.0F, -11.0F, -0.2F, 2.0F, 22.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(266, 82)
				.addBox(-11.0F, -1.0F, -0.05F, 22.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(414, 62).addBox(-3.0F, -3.0F, -0.7F, 6.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -13.0F, 6.4F));
		PartDefinition gear_big_r29 = gear_big.addOrReplaceChild("gear_big_r29", CubeListBuilder.create().texOffs(416, 78).addBox(-2.5F, -13.5F, 0.0F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -0.6F));
		PartDefinition gear_big_r30 = gear_big.addOrReplaceChild("gear_big_r30", CubeListBuilder.create().texOffs(428, 78).addBox(-2.5F, -13.5F, -0.2F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 0.3927F));
		PartDefinition gear_big_r31 = gear_big.addOrReplaceChild("gear_big_r31", CubeListBuilder.create().texOffs(440, 78).addBox(-2.5F, -13.5F, 0.0F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 0.7854F));
		PartDefinition gear_big_r32 = gear_big.addOrReplaceChild("gear_big_r32", CubeListBuilder.create().texOffs(452, 78).addBox(-2.5F, -13.5F, -0.2F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 1.1781F));
		PartDefinition gear_big_r33 = gear_big.addOrReplaceChild("gear_big_r33", CubeListBuilder.create().texOffs(464, 78).addBox(-2.5F, -13.5F, 0.0F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 1.5708F));
		PartDefinition gear_big_r34 = gear_big.addOrReplaceChild("gear_big_r34", CubeListBuilder.create().texOffs(476, 78).addBox(-2.5F, -13.5F, -0.2F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 1.9635F));
		PartDefinition gear_big_r35 = gear_big.addOrReplaceChild("gear_big_r35", CubeListBuilder.create().texOffs(488, 78).addBox(-2.5F, -13.5F, 0.0F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 2.3562F));
		PartDefinition gear_big_r36 = gear_big.addOrReplaceChild("gear_big_r36", CubeListBuilder.create().texOffs(500, 78).addBox(-2.5F, -13.5F, -0.2F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 2.7489F));
		PartDefinition gear_big_r37 = gear_big.addOrReplaceChild("gear_big_r37", CubeListBuilder.create().texOffs(0, 82).addBox(-2.5F, -13.5F, 0.0F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 3.1416F));
		PartDefinition gear_big_r38 = gear_big.addOrReplaceChild("gear_big_r38", CubeListBuilder.create().texOffs(12, 82).addBox(-2.5F, -13.5F, -0.2F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 3.5343F));
		PartDefinition gear_big_r39 = gear_big.addOrReplaceChild("gear_big_r39", CubeListBuilder.create().texOffs(24, 82).addBox(-2.5F, -13.5F, 0.0F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 3.927F));
		PartDefinition gear_big_r40 = gear_big.addOrReplaceChild("gear_big_r40", CubeListBuilder.create().texOffs(36, 82).addBox(-2.5F, -13.5F, -0.2F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 4.3197F));
		PartDefinition gear_big_r41 = gear_big.addOrReplaceChild("gear_big_r41", CubeListBuilder.create().texOffs(48, 82).addBox(-2.5F, -13.5F, 0.0F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 4.7124F));
		PartDefinition gear_big_r42 = gear_big.addOrReplaceChild("gear_big_r42", CubeListBuilder.create().texOffs(60, 82).addBox(-2.5F, -13.5F, -0.2F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 5.1051F));
		PartDefinition gear_big_r43 = gear_big.addOrReplaceChild("gear_big_r43", CubeListBuilder.create().texOffs(72, 82).addBox(-2.5F, -13.5F, 0.0F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 5.4978F));
		PartDefinition gear_big_r44 = gear_big.addOrReplaceChild("gear_big_r44", CubeListBuilder.create().texOffs(84, 82).addBox(-2.5F, -13.5F, -0.2F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 5.8905F));
		PartDefinition gear_big_r45 = gear_big.addOrReplaceChild("gear_big_r45", CubeListBuilder.create().texOffs(166, 82).addBox(-1.0F, -16.1F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.45F, 0.0F, 0.0F, 0.1963F));
		PartDefinition gear_big_r46 = gear_big.addOrReplaceChild("gear_big_r46", CubeListBuilder.create().texOffs(172, 82).addBox(-1.0F, -16.1F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.45F, 0.0F, 0.0F, 0.589F));
		PartDefinition gear_big_r47 = gear_big.addOrReplaceChild("gear_big_r47", CubeListBuilder.create().texOffs(178, 82).addBox(-1.0F, -16.1F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.45F, 0.0F, 0.0F, 0.9817F));
		PartDefinition gear_big_r48 = gear_big.addOrReplaceChild("gear_big_r48", CubeListBuilder.create().texOffs(184, 82).addBox(-1.0F, -16.1F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.45F, 0.0F, 0.0F, 1.3744F));
		PartDefinition gear_big_r49 = gear_big.addOrReplaceChild("gear_big_r49", CubeListBuilder.create().texOffs(190, 82).addBox(-1.0F, -16.1F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.45F, 0.0F, 0.0F, 1.7671F));
		PartDefinition gear_big_r50 = gear_big.addOrReplaceChild("gear_big_r50", CubeListBuilder.create().texOffs(196, 82).addBox(-1.0F, -16.1F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.45F, 0.0F, 0.0F, 2.1598F));
		PartDefinition gear_big_r51 = gear_big.addOrReplaceChild("gear_big_r51", CubeListBuilder.create().texOffs(202, 82).addBox(-1.0F, -16.1F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.45F, 0.0F, 0.0F, 2.5525F));
		PartDefinition gear_big_r52 = gear_big.addOrReplaceChild("gear_big_r52", CubeListBuilder.create().texOffs(208, 82).addBox(-1.0F, -16.1F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.45F, 0.0F, 0.0F, 2.9452F));
		PartDefinition gear_big_r53 = gear_big.addOrReplaceChild("gear_big_r53", CubeListBuilder.create().texOffs(214, 82).addBox(-1.0F, -16.1F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.45F, 0.0F, 0.0F, 3.3379F));
		PartDefinition gear_big_r54 = gear_big.addOrReplaceChild("gear_big_r54", CubeListBuilder.create().texOffs(220, 82).addBox(-1.0F, -16.1F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.45F, 0.0F, 0.0F, 3.7306F));
		PartDefinition gear_big_r55 = gear_big.addOrReplaceChild("gear_big_r55", CubeListBuilder.create().texOffs(226, 82).addBox(-1.0F, -16.1F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.45F, 0.0F, 0.0F, 4.1233F));
		PartDefinition gear_big_r56 = gear_big.addOrReplaceChild("gear_big_r56", CubeListBuilder.create().texOffs(232, 82).addBox(-1.0F, -16.1F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.45F, 0.0F, 0.0F, 4.516F));
		PartDefinition gear_big_r57 = gear_big.addOrReplaceChild("gear_big_r57", CubeListBuilder.create().texOffs(238, 82).addBox(-1.0F, -16.1F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.45F, 0.0F, 0.0F, 4.9087F));
		PartDefinition gear_big_r58 = gear_big.addOrReplaceChild("gear_big_r58", CubeListBuilder.create().texOffs(244, 82).addBox(-1.0F, -16.1F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.45F, 0.0F, 0.0F, 5.3014F));
		PartDefinition gear_big_r59 = gear_big.addOrReplaceChild("gear_big_r59", CubeListBuilder.create().texOffs(250, 82).addBox(-1.0F, -16.1F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.45F, 0.0F, 0.0F, 5.6941F));
		PartDefinition gear_big_r60 = gear_big.addOrReplaceChild("gear_big_r60", CubeListBuilder.create().texOffs(256, 82).addBox(-1.0F, -16.1F, 0.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.45F, 0.0F, 0.0F, 6.0868F));
		PartDefinition gear_small = chest.addOrReplaceChild("gear_small",
				CubeListBuilder.create().texOffs(344, 82).addBox(-3.0F, -1.0F, -0.3F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(122, 71).addBox(-1.0F, -3.0F, -0.15F, 2.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(9.0F, -1.0F, 7.6F));
		PartDefinition gear_small_r61 = gear_small.addOrReplaceChild("gear_small_r61", CubeListBuilder.create().texOffs(390, 82).addBox(-1.5F, -5.0F, 0.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -0.6F));
		PartDefinition gear_small_r62 = gear_small.addOrReplaceChild("gear_small_r62", CubeListBuilder.create().texOffs(398, 82).addBox(-1.5F, -5.0F, -0.15F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 0.7854F));
		PartDefinition gear_small_r63 = gear_small.addOrReplaceChild("gear_small_r63", CubeListBuilder.create().texOffs(406, 82).addBox(-1.5F, -5.0F, 0.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 1.5708F));
		PartDefinition gear_small_r64 = gear_small.addOrReplaceChild("gear_small_r64", CubeListBuilder.create().texOffs(414, 82).addBox(-1.5F, -5.0F, -0.15F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 2.3562F));
		PartDefinition gear_small_r65 = gear_small.addOrReplaceChild("gear_small_r65", CubeListBuilder.create().texOffs(422, 82).addBox(-1.5F, -5.0F, 0.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 3.1416F));
		PartDefinition gear_small_r66 = gear_small.addOrReplaceChild("gear_small_r66", CubeListBuilder.create().texOffs(430, 82).addBox(-1.5F, -5.0F, -0.15F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 3.927F));
		PartDefinition gear_small_r67 = gear_small.addOrReplaceChild("gear_small_r67", CubeListBuilder.create().texOffs(438, 82).addBox(-1.5F, -5.0F, 0.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 4.7124F));
		PartDefinition gear_small_r68 = gear_small.addOrReplaceChild("gear_small_r68", CubeListBuilder.create().texOffs(446, 82).addBox(-1.5F, -5.0F, -0.15F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.6F, 0.0F, 0.0F, 5.4978F));
		PartDefinition gear_small_r69 = gear_small.addOrReplaceChild("gear_small_r69", CubeListBuilder.create().texOffs(144, 86).addBox(-0.5F, -6.4F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.4F, 0.0F, 0.0F, 0.3927F));
		PartDefinition gear_small_r70 = gear_small.addOrReplaceChild("gear_small_r70", CubeListBuilder.create().texOffs(148, 86).addBox(-0.5F, -6.4F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.4F, 0.0F, 0.0F, 1.1781F));
		PartDefinition gear_small_r71 = gear_small.addOrReplaceChild("gear_small_r71", CubeListBuilder.create().texOffs(152, 86).addBox(-0.5F, -6.4F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.4F, 0.0F, 0.0F, 1.9635F));
		PartDefinition gear_small_r72 = gear_small.addOrReplaceChild("gear_small_r72", CubeListBuilder.create().texOffs(156, 86).addBox(-0.5F, -6.4F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.4F, 0.0F, 0.0F, 2.7489F));
		PartDefinition gear_small_r73 = gear_small.addOrReplaceChild("gear_small_r73", CubeListBuilder.create().texOffs(160, 86).addBox(-0.5F, -6.4F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.4F, 0.0F, 0.0F, 3.5343F));
		PartDefinition gear_small_r74 = gear_small.addOrReplaceChild("gear_small_r74", CubeListBuilder.create().texOffs(164, 86).addBox(-0.5F, -6.4F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.4F, 0.0F, 0.0F, 4.3197F));
		PartDefinition gear_small_r75 = gear_small.addOrReplaceChild("gear_small_r75", CubeListBuilder.create().texOffs(168, 86).addBox(-0.5F, -6.4F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.4F, 0.0F, 0.0F, 5.1051F));
		PartDefinition gear_small_r76 = gear_small.addOrReplaceChild("gear_small_r76", CubeListBuilder.create().texOffs(172, 86).addBox(-0.5F, -6.4F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -0.4F, 0.0F, 0.0F, 5.8905F));
		PartDefinition winding_key = chest.addOrReplaceChild("winding_key",
				CubeListBuilder.create().texOffs(92, 62).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(62, 71).addBox(-3.0F, -6.0F, 3.5F, 6.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(454, 82)
						.addBox(-1.5F, -4.5F, 3.2F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(78, 71).addBox(-3.0F, 1.0F, 3.5F, 6.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(462, 82)
						.addBox(-1.5F, 2.5F, 3.2F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -13.0F, 8.0F));
		PartDefinition head = chest.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(260, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(0, 38).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(0, 71)
						.addBox(-4.5F, -2.85F, -5.0F, 9.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(430, 62).addBox(-4.6F, -6.2F, -7.4F, 5.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(170, 71)
						.addBox(-4.0F, -5.6F, -9.4F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(126, 82).addBox(-3.5F, -5.1F, -9.9F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(504, 82)
						.addBox(1.2F, -5.0F, -4.7F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(96, 82).addBox(-2.0F, -0.2F, -3.6F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -24.0F, 0.0F));
		PartDefinition head_r77 = head.addOrReplaceChild("head_r77", CubeListBuilder.create().texOffs(192, 86).addBox(0.4F, -0.1F, 0.0F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.5F, -6.0F, 0.0F, 0.0F, 0.2793F));
		PartDefinition head_r78 = head.addOrReplaceChild("head_r78", CubeListBuilder.create().texOffs(204, 86).addBox(-5.4F, -0.1F, 0.0F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.5F, -6.0F, 0.0F, 0.0F, -0.2793F));
		PartDefinition head_r79 = head.addOrReplaceChild("head_r79", CubeListBuilder.create().texOffs(176, 86).addBox(4.6F, -2.1F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.5F, -6.0F, 0.0F, 0.0F, 0.2793F));
		PartDefinition head_r80 = head.addOrReplaceChild("head_r80", CubeListBuilder.create().texOffs(180, 86).addBox(-5.6F, -2.1F, 0.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.5F, -6.0F, 0.0F, 0.0F, -0.2793F));
		PartDefinition head_r81 = head.addOrReplaceChild("head_r81", CubeListBuilder.create().texOffs(468, 51).addBox(-4.6F, -5.0F, -3.13F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.0F, -0.5236F));
		PartDefinition head_r82 = head.addOrReplaceChild("head_r82", CubeListBuilder.create().texOffs(318, 71).addBox(-3.6F, -6.0F, -2.13F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.0F, -0.5236F));
		PartDefinition head_r83 = head.addOrReplaceChild("head_r83", CubeListBuilder.create().texOffs(470, 82).addBox(-2.6F, -7.0F, -1.13F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.0F, -0.5236F));
		PartDefinition head_r84 = head.addOrReplaceChild("head_r84", CubeListBuilder.create().texOffs(380, 71).addBox(-2.1F, -3.0F, -0.63F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.0F, -0.5236F));
		PartDefinition head_r85 = head.addOrReplaceChild("head_r85", CubeListBuilder.create().texOffs(0, 62).addBox(-1.4F, -5.0F, -2.87F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.0F, 0.5236F));
		PartDefinition head_r86 = head.addOrReplaceChild("head_r86", CubeListBuilder.create().texOffs(334, 71).addBox(-0.4F, -6.0F, -1.87F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.0F, 0.5236F));
		PartDefinition head_r87 = head.addOrReplaceChild("head_r87", CubeListBuilder.create().texOffs(478, 82).addBox(0.6F, -7.0F, -0.87F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.0F, 0.5236F));
		PartDefinition head_r88 = head.addOrReplaceChild("head_r88", CubeListBuilder.create().texOffs(384, 71).addBox(1.1F, -3.0F, -0.37F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.0F, 0.0F, 0.5236F));
		PartDefinition hammer = head.addOrReplaceChild("hammer",
				CubeListBuilder.create().texOffs(128, 62).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(106, 82).addBox(-1.5F, -10.0F, -1.05F, 3.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -9.0F, 0.0F));
		PartDefinition arm_r = chest
				.addOrReplaceChild(
						"arm_r", CubeListBuilder.create().texOffs(390, 0).addBox(-4.0F, -4.0F, -4.0F, 7.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(334, 62).addBox(-3.0F, -6.0F, -3.0F, 5.0F, 2.0F, 6.0F, new CubeDeformation(0.0F))
								.texOffs(188, 38).addBox(-2.5F, 2.0F, -2.5F, 5.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(238, 62).addBox(-3.0F, 5.0F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)),
						PartPose.offset(-13.0F, -16.0F, 0.0F));
		PartDefinition arm_r_r89 = arm_r.addOrReplaceChild("arm_r_r89", CubeListBuilder.create().texOffs(0, 86).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-0.5F, -1.0F, -4.8F));
		PartDefinition arm_r_r90 = arm_r.addOrReplaceChild("arm_r_r90", CubeListBuilder.create().texOffs(6, 86).addBox(-1.0F, -4.0F, -0.1F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-0.5F, -1.0F, -4.8F, 0.0F, 0.0F, 0.7854F));
		PartDefinition arm_r_r91 = arm_r.addOrReplaceChild("arm_r_r91", CubeListBuilder.create().texOffs(12, 86).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-0.5F, -1.0F, -4.8F, 0.0F, 0.0F, 1.5708F));
		PartDefinition arm_r_r92 = arm_r.addOrReplaceChild("arm_r_r92", CubeListBuilder.create().texOffs(18, 86).addBox(-1.0F, -4.0F, -0.1F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-0.5F, -1.0F, -4.8F, 0.0F, 0.0F, 2.3562F));
		PartDefinition arm_r_r93 = arm_r.addOrReplaceChild("arm_r_r93", CubeListBuilder.create().texOffs(24, 86).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-0.5F, -1.0F, -4.8F, 0.0F, 0.0F, 3.1416F));
		PartDefinition arm_r_r94 = arm_r.addOrReplaceChild("arm_r_r94", CubeListBuilder.create().texOffs(30, 86).addBox(-1.0F, -4.0F, -0.1F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-0.5F, -1.0F, -4.8F, 0.0F, 0.0F, 3.927F));
		PartDefinition arm_r_r95 = arm_r.addOrReplaceChild("arm_r_r95", CubeListBuilder.create().texOffs(36, 86).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-0.5F, -1.0F, -4.8F, 0.0F, 0.0F, 4.7124F));
		PartDefinition arm_r_r96 = arm_r.addOrReplaceChild("arm_r_r96", CubeListBuilder.create().texOffs(42, 86).addBox(-1.0F, -4.0F, -0.1F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-0.5F, -1.0F, -4.8F, 0.0F, 0.0F, 5.4978F));
		PartDefinition forearm_r = arm_r.addOrReplaceChild("forearm_r",
				CubeListBuilder.create().texOffs(24, 62).addBox(-3.0F, -1.5F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(208, 38).addBox(-2.5F, 1.0F, -2.5F, 5.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(176, 51)
						.addBox(-3.5F, 4.0F, -3.5F, 7.0F, 4.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(302, 71).addBox(-4.3F, 4.6F, -1.5F, 1.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 10.0F, 0.0F));
		PartDefinition hand_r = forearm_r.addOrReplaceChild("hand_r",
				CubeListBuilder.create().texOffs(492, 51).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(388, 78).addBox(-2.6F, 1.8F, -3.6F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 9.0F, 0.0F));
		PartDefinition arm_l = chest.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(420, 0).addBox(-3.0F, -4.0F, -4.0F, 7.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(356, 62).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(228, 38)
						.addBox(-2.5F, 2.0F, -2.5F, 5.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(262, 62).addBox(-3.0F, 5.0F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offset(13.0F, -16.0F, 0.0F));
		PartDefinition arm_l_r97 = arm_l.addOrReplaceChild("arm_l_r97", CubeListBuilder.create().texOffs(48, 86).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.5F, -1.0F, -4.8F));
		PartDefinition arm_l_r98 = arm_l.addOrReplaceChild("arm_l_r98", CubeListBuilder.create().texOffs(54, 86).addBox(-1.0F, -4.0F, -0.1F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.5F, -1.0F, -4.8F, 0.0F, 0.0F, 0.7854F));
		PartDefinition arm_l_r99 = arm_l.addOrReplaceChild("arm_l_r99", CubeListBuilder.create().texOffs(60, 86).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.5F, -1.0F, -4.8F, 0.0F, 0.0F, 1.5708F));
		PartDefinition arm_l_r100 = arm_l.addOrReplaceChild("arm_l_r100", CubeListBuilder.create().texOffs(66, 86).addBox(-1.0F, -4.0F, -0.1F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.5F, -1.0F, -4.8F, 0.0F, 0.0F, 2.3562F));
		PartDefinition arm_l_r101 = arm_l.addOrReplaceChild("arm_l_r101", CubeListBuilder.create().texOffs(72, 86).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.5F, -1.0F, -4.8F, 0.0F, 0.0F, 3.1416F));
		PartDefinition arm_l_r102 = arm_l.addOrReplaceChild("arm_l_r102", CubeListBuilder.create().texOffs(78, 86).addBox(-1.0F, -4.0F, -0.1F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.5F, -1.0F, -4.8F, 0.0F, 0.0F, 3.927F));
		PartDefinition arm_l_r103 = arm_l.addOrReplaceChild("arm_l_r103", CubeListBuilder.create().texOffs(84, 86).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.5F, -1.0F, -4.8F, 0.0F, 0.0F, 4.7124F));
		PartDefinition arm_l_r104 = arm_l.addOrReplaceChild("arm_l_r104", CubeListBuilder.create().texOffs(90, 86).addBox(-1.0F, -4.0F, -0.1F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.5F, -1.0F, -4.8F, 0.0F, 0.0F, 5.4978F));
		PartDefinition forearm_l = arm_l.addOrReplaceChild("forearm_l",
				CubeListBuilder.create().texOffs(48, 62).addBox(-3.0F, -1.5F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(248, 38).addBox(-2.5F, 1.0F, -2.5F, 5.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(204, 51)
						.addBox(-3.5F, 4.0F, -3.5F, 7.0F, 4.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(310, 71).addBox(3.3F, 4.6F, -1.5F, 1.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 10.0F, 0.0F));
		PartDefinition hand_l = forearm_l.addOrReplaceChild("hand_l",
				CubeListBuilder.create().texOffs(72, 62).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(402, 78).addBox(-2.6F, 1.8F, -3.6F, 5.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 9.0F, 0.0F));
		PartDefinition lance = hand_r.addOrReplaceChild("lance",
				CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -22.0F, 2.0F, 2.0F, 36.0F, new CubeDeformation(0.0F)).texOffs(182, 71).addBox(-1.5F, -1.5F, -5.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(194, 71)
						.addBox(-1.5F, -1.5F, 3.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(404, 51).addBox(-1.0F, -4.0F, 14.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(128, 71)
						.addBox(-1.0F, -3.0F, 16.0F, 2.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(94, 71).addBox(-1.4F, -2.0F, -24.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.08F)).texOffs(478, 62)
						.addBox(-0.5F, -1.0F, -33.0F, 1.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(292, 0).addBox(-1.0F, -2.5F, -46.0F, 2.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(492, 62)
						.addBox(-0.9F, -1.5F, -51.0F, 2.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(116, 82).addBox(-0.8F, -0.5F, -54.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(380, 51)
						.addBox(-1.4F, -0.5F, -45.8F, 3.0F, 1.0F, 9.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition lance_r105 = lance.addOrReplaceChild("lance_r105", CubeListBuilder.create().texOffs(206, 71).addBox(-1.0F, -6.0F, -2.0F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -29.8F));
		PartDefinition lance_r106 = lance.addOrReplaceChild("lance_r106", CubeListBuilder.create().texOffs(218, 71).addBox(-1.1F, -6.0F, -2.0F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -29.8F, 0.7854F, 0.0F, 0.0F));
		PartDefinition lance_r107 = lance.addOrReplaceChild("lance_r107", CubeListBuilder.create().texOffs(230, 71).addBox(-1.0F, -6.0F, -2.0F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -29.8F, 1.5708F, 0.0F, 0.0F));
		PartDefinition lance_r108 = lance.addOrReplaceChild("lance_r108", CubeListBuilder.create().texOffs(242, 71).addBox(-1.1F, -6.0F, -2.0F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -29.8F, 2.3562F, 0.0F, 0.0F));
		PartDefinition lance_r109 = lance.addOrReplaceChild("lance_r109", CubeListBuilder.create().texOffs(254, 71).addBox(-1.0F, -6.0F, -2.0F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -29.8F, 3.1416F, 0.0F, 0.0F));
		PartDefinition lance_r110 = lance.addOrReplaceChild("lance_r110", CubeListBuilder.create().texOffs(266, 71).addBox(-1.1F, -6.0F, -2.0F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -29.8F, 3.927F, 0.0F, 0.0F));
		PartDefinition lance_r111 = lance.addOrReplaceChild("lance_r111", CubeListBuilder.create().texOffs(278, 71).addBox(-1.0F, -6.0F, -2.0F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -29.8F, 4.7124F, 0.0F, 0.0F));
		PartDefinition lance_r112 = lance.addOrReplaceChild("lance_r112", CubeListBuilder.create().texOffs(290, 71).addBox(-1.1F, -6.0F, -2.0F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -29.8F, 5.4978F, 0.0F, 0.0F));
		PartDefinition chain = hand_l.addOrReplaceChild("chain", CubeListBuilder.create().texOffs(506, 62).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 4.0F, 0.0F));
		PartDefinition watch = chain.addOrReplaceChild("watch",
				CubeListBuilder.create().texOffs(134, 82).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(358, 82).addBox(-2.0F, 1.0F, -1.0F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(312, 82)
						.addBox(-3.0F, 2.0F, -1.0F, 6.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(138, 71).addBox(-4.0F, 3.0F, -1.0F, 8.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(328, 82)
						.addBox(-3.0F, 7.0F, -1.0F, 6.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(370, 82).addBox(-2.0F, 8.0F, -1.0F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 7.0F, 0.0F));
		PartDefinition leg_r = orlogar.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(154, 0).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 12.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(378, 62)
				.addBox(-3.5F, 3.0F, -3.8F, 7.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(412, 51).addBox(-3.4F, 9.5F, -3.4F, 7.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.2F, -26.0F, 0.0F));
		PartDefinition knee_r = leg_r.addOrReplaceChild("knee_r",
				CubeListBuilder.create().texOffs(316, 0).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(26, 71).addBox(-3.2F, -2.0F, -4.2F, 6.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(446, 62)
						.addBox(-3.0F, 3.0F, -3.6F, 6.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(96, 86).addBox(-1.0F, -1.0F, -4.9F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 12.0F, 0.0F));
		PartDefinition foot_r = knee_r.addOrReplaceChild("foot_r", CubeListBuilder.create().texOffs(120, 38).addBox(-3.5F, 0.0F, -6.0F, 7.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(40, 38)
				.addBox(-4.0F, 3.0F, -7.0F, 8.0F, 1.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(286, 62).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 10.0F, 0.0F));
		PartDefinition leg_l = orlogar.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(178, 0).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 12.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(396, 62)
				.addBox(-3.5F, 3.0F, -3.8F, 7.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(440, 51).addBox(-3.4F, 9.5F, -3.4F, 7.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(5.2F, -26.0F, 0.0F));
		PartDefinition knee_l = leg_l.addOrReplaceChild("knee_l",
				CubeListBuilder.create().texOffs(336, 0).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(44, 71).addBox(-3.2F, -2.0F, -4.2F, 6.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(462, 62)
						.addBox(-3.0F, 3.0F, -3.6F, 6.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(102, 86).addBox(-1.0F, -1.0F, -4.9F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 12.0F, 0.0F));
		PartDefinition foot_l = knee_l.addOrReplaceChild("foot_l", CubeListBuilder.create().texOffs(154, 38).addBox(-3.5F, 0.0F, -6.0F, 7.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(80, 38)
				.addBox(-4.0F, 3.0F, -7.0F, 8.0F, 1.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(310, 62).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 10.0F, 0.0F));
		PartDefinition apron = hips.addOrReplaceChild("apron",
				CubeListBuilder.create().texOffs(450, 0).addBox(-5.0F, 0.0F, -0.5F, 10.0F, 13.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(364, 71).addBox(-4.0F, 4.0F, -1.4F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(372, 71)
						.addBox(1.0F, 4.0F, -1.4F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(184, 86).addBox(-3.5F, 2.2F, -1.3F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(188, 86)
						.addBox(2.0F, 2.2F, -1.3F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -5.2F, -0.0524F, 0.0F, 0.0F));
		PartDefinition coat_r = hips.addOrReplaceChild("coat_r", CubeListBuilder.create().texOffs(118, 0).addBox(-4.0F, 0.0F, -0.5F, 8.0F, 18.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.6F, -2.0F, 4.6F, 0.1222F, 0.0F, 0.0524F));
		PartDefinition side_r = hips.addOrReplaceChild("side_r", CubeListBuilder.create().texOffs(82, 0).addBox(-0.5F, 0.0F, -4.0F, 1.0F, 13.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-7.4F, -1.0F, 0.0F, 0.0F, 0.0F, 0.1571F));
		PartDefinition coat_l = hips.addOrReplaceChild("coat_l", CubeListBuilder.create().texOffs(136, 0).addBox(-4.0F, 0.0F, -0.5F, 8.0F, 18.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.6F, -2.0F, 4.6F, 0.1222F, 0.0F, -0.0524F));
		PartDefinition side_l = hips.addOrReplaceChild("side_l", CubeListBuilder.create().texOffs(100, 0).addBox(-0.5F, 0.0F, -4.0F, 1.0F, 13.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(7.4F, -1.0F, 0.0F, 0.0F, 0.0F, -0.1571F));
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