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
public class ModelThunderer extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_thunderer"), "main");
	public final ModelPart donar;
	public final ModelPart hips;
	public final ModelPart torso;
	public final ModelPart chest;
	public final ModelPart ring;
	public final ModelPart coil_r;
	public final ModelPart coil_l;
	public final ModelPart head;
	public final ModelPart beard;
	public final ModelPart hair;
	public final ModelPart arm_r;
	public final ModelPart forearm_r;
	public final ModelPart hand_r;
	public final ModelPart arm_l;
	public final ModelPart forearm_l;
	public final ModelPart hand_l;
	public final ModelPart grip;
	public final ModelPart hammer;
	public final ModelPart leg_r;
	public final ModelPart knee_r;
	public final ModelPart foot_r;
	public final ModelPart leg_l;
	public final ModelPart knee_l;
	public final ModelPart foot_l;
	public final ModelPart tabard;
	public final ModelPart side_r;
	public final ModelPart side_l;
	public final ModelPart cape;
	public final ModelPart cape2;

	public ModelThunderer(ModelPart root) {
		super(root);
		this.donar = root.getChild("donar");
		this.hips = this.donar.getChild("hips");
		this.torso = this.hips.getChild("torso");
		this.chest = this.torso.getChild("chest");
		this.ring = this.chest.getChild("ring");
		this.coil_r = this.chest.getChild("coil_r");
		this.coil_l = this.chest.getChild("coil_l");
		this.head = this.chest.getChild("head");
		this.beard = this.head.getChild("beard");
		this.hair = this.head.getChild("hair");
		this.arm_r = this.chest.getChild("arm_r");
		this.forearm_r = this.arm_r.getChild("forearm_r");
		this.hand_r = this.forearm_r.getChild("hand_r");
		this.arm_l = this.chest.getChild("arm_l");
		this.forearm_l = this.arm_l.getChild("forearm_l");
		this.hand_l = this.forearm_l.getChild("hand_l");
		this.grip = this.hand_r.getChild("grip");
		this.hammer = this.grip.getChild("hammer");
		this.leg_r = this.donar.getChild("leg_r");
		this.knee_r = this.leg_r.getChild("knee_r");
		this.foot_r = this.knee_r.getChild("foot_r");
		this.leg_l = this.donar.getChild("leg_l");
		this.knee_l = this.leg_l.getChild("knee_l");
		this.foot_l = this.knee_l.getChild("foot_l");
		this.tabard = this.hips.getChild("tabard");
		this.side_r = this.hips.getChild("side_r");
		this.side_l = this.hips.getChild("side_l");
		this.cape = this.chest.getChild("cape");
		this.cape2 = this.cape.getChild("cape2");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition donar = partdefinition.addOrReplaceChild("donar", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition hips = donar.addOrReplaceChild("hips",
				CubeListBuilder.create().texOffs(332, 56).addBox(-8.0F, -4.0F, -5.0F, 16.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(212, 56).addBox(-9.0F, -6.0F, -6.0F, 18.0F, 3.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(370, 112)
						.addBox(-4.0F, -8.0F, -7.0F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(0, 130).addBox(-3.0F, -7.0F, -8.0F, 6.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(356, 136)
						.addBox(-1.0F, -6.0F, -9.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(296, 136).addBox(-9.0F, -6.0F, -7.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(306, 136)
						.addBox(5.0F, -6.0F, -7.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(272, 56).addBox(-9.0F, -3.0F, -6.0F, 18.0F, 3.0F, 12.0F, new CubeDeformation(0.35F)),
				PartPose.offset(0.0F, -26.0F, 0.0F));
		PartDefinition torso = hips.addOrReplaceChild("torso",
				CubeListBuilder.create().texOffs(264, 0).addBox(-8.0F, -10.0F, -4.0F, 16.0F, 11.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(418, 73).addBox(-9.0F, -3.0F, -5.0F, 18.0F, 2.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(0, 88)
						.addBox(-9.0F, -7.0F, -5.0F, 18.0F, 2.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(498, 0).addBox(-2.0F, -9.0F, -5.6F, 4.0F, 9.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(390, 136)
						.addBox(-1.0F, -9.0F, -6.3F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(396, 136).addBox(-1.0F, -5.0F, -6.3F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(402, 136)
						.addBox(-1.0F, -1.0F, -6.3F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.06F)),
				PartPose.offset(0.0F, -5.0F, 0.0F));
		PartDefinition chest = torso.addOrReplaceChild("chest",
				CubeListBuilder.create().texOffs(120, 0).addBox(-12.0F, -15.0F, -6.0F, 24.0F, 13.0F, 13.0F, new CubeDeformation(0.0F)).texOffs(150, 56).addBox(-10.0F, -3.0F, -5.0F, 20.0F, 4.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(52, 73)
						.addBox(-13.0F, -17.0F, -5.0F, 26.0F, 3.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(224, 101).addBox(-12.0F, -14.0F, -7.6F, 6.0F, 9.0F, 2.0F, new CubeDeformation(0.12F)).texOffs(240, 101)
						.addBox(6.0F, -14.0F, -7.6F, 6.0F, 9.0F, 2.0F, new CubeDeformation(0.12F)).texOffs(14, 130).addBox(-12.0F, -4.5F, -7.2F, 5.0F, 4.0F, 2.0F, new CubeDeformation(0.06F)).texOffs(28, 130)
						.addBox(7.0F, -4.5F, -7.2F, 5.0F, 4.0F, 2.0F, new CubeDeformation(0.06F)).texOffs(202, 88).addBox(-6.0F, -12.0F, -6.6F, 12.0F, 12.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(308, 88)
						.addBox(-5.0F, -20.0F, -4.0F, 10.0F, 4.0F, 8.0F, new CubeDeformation(0.18F)).texOffs(58, 88).addBox(-7.0F, -19.0F, -5.0F, 14.0F, 3.0F, 10.0F, new CubeDeformation(0.06F)).texOffs(28, 56)
						.addBox(-15.0F, -20.0F, -6.0F, 30.0F, 3.0F, 13.0F, new CubeDeformation(0.1F)).texOffs(228, 88).addBox(-8.0F, -20.5F, 5.0F, 16.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(114, 56)
						.addBox(-7.0F, -15.0F, 7.0F, 14.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(348, 112).addBox(-5.0F, -13.0F, 10.4F, 10.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -10.0F, 0.0F));
		PartDefinition chest_r1 = chest.addOrReplaceChild("chest_r1", CubeListBuilder.create().texOffs(140, 130).addBox(-2.5F, -8.4F, 0.0F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -6.0F, -7.4F));
		PartDefinition chest_r2 = chest.addOrReplaceChild("chest_r2", CubeListBuilder.create().texOffs(156, 130).addBox(-2.5F, -8.4F, -0.15F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -6.0F, -7.4F, 0.0F, 0.0F, 0.5236F));
		PartDefinition chest_r3 = chest.addOrReplaceChild("chest_r3", CubeListBuilder.create().texOffs(172, 130).addBox(-2.5F, -8.4F, 0.0F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -6.0F, -7.4F, 0.0F, 0.0F, 1.0472F));
		PartDefinition chest_r4 = chest.addOrReplaceChild("chest_r4", CubeListBuilder.create().texOffs(188, 130).addBox(-2.5F, -8.4F, -0.15F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -6.0F, -7.4F, 0.0F, 0.0F, 1.5708F));
		PartDefinition chest_r5 = chest.addOrReplaceChild("chest_r5", CubeListBuilder.create().texOffs(204, 130).addBox(-2.5F, -8.4F, 0.0F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -6.0F, -7.4F, 0.0F, 0.0F, 2.0944F));
		PartDefinition chest_r6 = chest.addOrReplaceChild("chest_r6", CubeListBuilder.create().texOffs(220, 130).addBox(-2.5F, -8.4F, -0.15F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -6.0F, -7.4F, 0.0F, 0.0F, 2.618F));
		PartDefinition chest_r7 = chest.addOrReplaceChild("chest_r7", CubeListBuilder.create().texOffs(236, 130).addBox(-2.5F, -8.4F, 0.0F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -6.0F, -7.4F, 0.0F, 0.0F, 3.1416F));
		PartDefinition chest_r8 = chest.addOrReplaceChild("chest_r8", CubeListBuilder.create().texOffs(252, 130).addBox(-2.5F, -8.4F, -0.15F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -6.0F, -7.4F, 0.0F, 0.0F, 3.6652F));
		PartDefinition chest_r9 = chest.addOrReplaceChild("chest_r9", CubeListBuilder.create().texOffs(268, 130).addBox(-2.5F, -8.4F, 0.0F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -6.0F, -7.4F, 0.0F, 0.0F, 4.1888F));
		PartDefinition chest_r10 = chest.addOrReplaceChild("chest_r10", CubeListBuilder.create().texOffs(284, 130).addBox(-2.5F, -8.4F, -0.15F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -6.0F, -7.4F, 0.0F, 0.0F, 4.7124F));
		PartDefinition chest_r11 = chest.addOrReplaceChild("chest_r11", CubeListBuilder.create().texOffs(300, 130).addBox(-2.5F, -8.4F, 0.0F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -6.0F, -7.4F, 0.0F, 0.0F, 5.236F));
		PartDefinition chest_r12 = chest.addOrReplaceChild("chest_r12", CubeListBuilder.create().texOffs(316, 130).addBox(-2.5F, -8.4F, -0.15F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -6.0F, -7.4F, 0.0F, 0.0F, 5.7596F));
		PartDefinition chest_r13 = chest.addOrReplaceChild("chest_r13", CubeListBuilder.create().texOffs(314, 0).addBox(-6.0F, -0.5F, -7.0F, 8.0F, 5.0F, 15.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-10.0F, -18.0F, 0.0F, 0.0F, 0.0F, -0.2443F));
		PartDefinition chest_r14 = chest.addOrReplaceChild("chest_r14", CubeListBuilder.create().texOffs(360, 0).addBox(-2.0F, -0.5F, -7.0F, 8.0F, 5.0F, 15.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(10.0F, -18.0F, 0.0F, 0.0F, 0.0F, 0.2443F));
		PartDefinition ring = chest.addOrReplaceChild("ring", CubeListBuilder.create(), PartPose.offset(0.0F, -6.0F, -9.0F));
		PartDefinition ring_r15 = ring.addOrReplaceChild("ring_r15", CubeListBuilder.create().texOffs(208, 136).addBox(-1.0F, -8.7F, 0.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition ring_r16 = ring.addOrReplaceChild("ring_r16", CubeListBuilder.create().texOffs(216, 136).addBox(-1.0F, -8.7F, 0.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0472F));
		PartDefinition ring_r17 = ring.addOrReplaceChild("ring_r17", CubeListBuilder.create().texOffs(224, 136).addBox(-1.0F, -8.7F, 0.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 2.0944F));
		PartDefinition ring_r18 = ring.addOrReplaceChild("ring_r18", CubeListBuilder.create().texOffs(232, 136).addBox(-1.0F, -8.7F, 0.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.1416F));
		PartDefinition ring_r19 = ring.addOrReplaceChild("ring_r19", CubeListBuilder.create().texOffs(240, 136).addBox(-1.0F, -8.7F, 0.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 4.1888F));
		PartDefinition ring_r20 = ring.addOrReplaceChild("ring_r20", CubeListBuilder.create().texOffs(248, 136).addBox(-1.0F, -8.7F, 0.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 5.236F));
		PartDefinition coil_r = chest.addOrReplaceChild("coil_r",
				CubeListBuilder.create().texOffs(136, 112).addBox(-2.5F, -3.0F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(188, 112).addBox(-3.5F, -6.0F, -3.5F, 7.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(346, 122)
						.addBox(-2.0F, -4.5F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(456, 112).addBox(-3.0F, -9.5F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(362, 122)
						.addBox(-2.0F, -8.0F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(216, 112).addBox(-3.5F, -13.0F, -3.5F, 7.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(378, 122)
						.addBox(-2.0F, -11.5F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(480, 112).addBox(-3.0F, -16.5F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(394, 122)
						.addBox(-2.0F, -15.0F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(504, 112).addBox(-1.0F, -21.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(132, 122)
						.addBox(-2.0F, -21.5F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(314, 122).addBox(-1.5F, -25.0F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-8.5F, -15.0F, 9.0F, -0.2094F, 0.0F, -0.2269F));
		PartDefinition coil_r_r21 = coil_r.addOrReplaceChild("coil_r_r21", CubeListBuilder.create().texOffs(364, 130).addBox(-2.0F, 0.0F, -5.4F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -21.0F, 0.0F));
		PartDefinition coil_r_r22 = coil_r.addOrReplaceChild("coil_r_r22", CubeListBuilder.create().texOffs(376, 130).addBox(-2.0F, -0.1F, -5.4F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -21.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
		PartDefinition coil_r_r23 = coil_r.addOrReplaceChild("coil_r_r23", CubeListBuilder.create().texOffs(388, 130).addBox(-2.0F, 0.0F, -5.4F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -21.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
		PartDefinition coil_r_r24 = coil_r.addOrReplaceChild("coil_r_r24", CubeListBuilder.create().texOffs(400, 130).addBox(-2.0F, -0.1F, -5.4F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -21.0F, 0.0F, 0.0F, 2.3562F, 0.0F));
		PartDefinition coil_r_r25 = coil_r.addOrReplaceChild("coil_r_r25", CubeListBuilder.create().texOffs(412, 130).addBox(-2.0F, 0.0F, -5.4F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -21.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
		PartDefinition coil_r_r26 = coil_r.addOrReplaceChild("coil_r_r26", CubeListBuilder.create().texOffs(424, 130).addBox(-2.0F, -0.1F, -5.4F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -21.0F, 0.0F, 0.0F, 3.927F, 0.0F));
		PartDefinition coil_r_r27 = coil_r.addOrReplaceChild("coil_r_r27", CubeListBuilder.create().texOffs(436, 130).addBox(-2.0F, 0.0F, -5.4F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -21.0F, 0.0F, 0.0F, 4.7124F, 0.0F));
		PartDefinition coil_r_r28 = coil_r.addOrReplaceChild("coil_r_r28", CubeListBuilder.create().texOffs(448, 130).addBox(-2.0F, -0.1F, -5.4F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -21.0F, 0.0F, 0.0F, 5.4978F, 0.0F));
		PartDefinition coil_l = chest.addOrReplaceChild("coil_l",
				CubeListBuilder.create().texOffs(156, 112).addBox(-2.5F, -3.0F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(244, 112).addBox(-3.5F, -6.0F, -3.5F, 7.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(410, 122)
						.addBox(-2.0F, -4.5F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(0, 122).addBox(-3.0F, -9.5F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(426, 122)
						.addBox(-2.0F, -8.0F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(272, 112).addBox(-3.5F, -13.0F, -3.5F, 7.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(442, 122)
						.addBox(-2.0F, -11.5F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(24, 122).addBox(-3.0F, -16.5F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(458, 122)
						.addBox(-2.0F, -15.0F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(338, 122).addBox(-1.0F, -21.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(148, 122)
						.addBox(-2.0F, -21.5F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(326, 122).addBox(-1.5F, -25.0F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(8.5F, -15.0F, 9.0F, -0.2094F, 0.0F, 0.2269F));
		PartDefinition coil_l_r29 = coil_l.addOrReplaceChild("coil_l_r29", CubeListBuilder.create().texOffs(460, 130).addBox(-2.0F, 0.0F, -5.4F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -21.0F, 0.0F));
		PartDefinition coil_l_r30 = coil_l.addOrReplaceChild("coil_l_r30", CubeListBuilder.create().texOffs(472, 130).addBox(-2.0F, -0.1F, -5.4F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -21.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
		PartDefinition coil_l_r31 = coil_l.addOrReplaceChild("coil_l_r31", CubeListBuilder.create().texOffs(484, 130).addBox(-2.0F, 0.0F, -5.4F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -21.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
		PartDefinition coil_l_r32 = coil_l.addOrReplaceChild("coil_l_r32", CubeListBuilder.create().texOffs(496, 130).addBox(-2.0F, -0.1F, -5.4F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -21.0F, 0.0F, 0.0F, 2.3562F, 0.0F));
		PartDefinition coil_l_r33 = coil_l.addOrReplaceChild("coil_l_r33", CubeListBuilder.create().texOffs(0, 136).addBox(-2.0F, 0.0F, -5.4F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -21.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
		PartDefinition coil_l_r34 = coil_l.addOrReplaceChild("coil_l_r34", CubeListBuilder.create().texOffs(12, 136).addBox(-2.0F, -0.1F, -5.4F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -21.0F, 0.0F, 0.0F, 3.927F, 0.0F));
		PartDefinition coil_l_r35 = coil_l.addOrReplaceChild("coil_l_r35", CubeListBuilder.create().texOffs(24, 136).addBox(-2.0F, 0.0F, -5.4F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -21.0F, 0.0F, 0.0F, 4.7124F, 0.0F));
		PartDefinition coil_l_r36 = coil_l.addOrReplaceChild("coil_l_r36", CubeListBuilder.create().texOffs(36, 136).addBox(-2.0F, -0.1F, -5.4F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -21.0F, 0.0F, 0.0F, 5.4978F, 0.0F));
		PartDefinition head = chest.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(194, 0).addBox(-5.0F, -11.0F, -5.0F, 10.0F, 11.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(436, 36).addBox(-6.0F, -13.0F, -6.0F, 12.0F, 5.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(268, 88)
						.addBox(-5.0F, -15.0F, -5.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(234, 0).addBox(-1.0F, -16.0F, -6.4F, 2.0F, 8.0F, 13.0F, new CubeDeformation(0.12F)).texOffs(384, 56)
						.addBox(-6.4F, -9.0F, -6.4F, 13.0F, 2.0F, 13.0F, new CubeDeformation(0.0F)).texOffs(66, 130).addBox(-1.0F, -8.0F, -7.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(374, 136)
						.addBox(-4.0F, -7.0F, -5.6F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(382, 136).addBox(1.0F, -7.0F, -5.6F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(382, 73)
						.addBox(-6.6F, -8.0F, -3.0F, 2.0F, 7.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(400, 73).addBox(4.6F, -8.0F, -3.0F, 2.0F, 7.0F, 7.0F, new CubeDeformation(0.06F)),
				PartPose.offset(0.0F, -20.0F, -1.0F));
		PartDefinition head_r37 = head.addOrReplaceChild("head_r37", CubeListBuilder.create().texOffs(390, 112).addBox(-2.5F, -4.0F, -2.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0F, -10.0F, 0.0F, 0.0F, 0.0F, -0.5934F));
		PartDefinition head_r38 = head.addOrReplaceChild("head_r38", CubeListBuilder.create().texOffs(260, 122).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0F, -10.0F, 0.0F, 0.0F, 0.0F, -0.5934F));
		PartDefinition head_r39 = head.addOrReplaceChild("head_r39", CubeListBuilder.create().texOffs(48, 136).addBox(-1.5F, -8.4F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0F, -10.0F, 0.0F, 0.0F, 0.0F, -0.5934F));
		PartDefinition head_r40 = head.addOrReplaceChild("head_r40", CubeListBuilder.create().texOffs(474, 122).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0F, -10.0F, 0.0F, 0.0F, 0.0F, -0.5934F));
		PartDefinition head_r41 = head.addOrReplaceChild("head_r41", CubeListBuilder.create().texOffs(60, 136).addBox(-1.5F, -11.4F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0F, -10.0F, 0.0F, 0.0F, 0.0F, -0.5934F));
		PartDefinition head_r42 = head.addOrReplaceChild("head_r42", CubeListBuilder.create().texOffs(72, 136).addBox(-1.5F, -13.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(-6.0F, -10.0F, 0.0F, 0.0F, 0.0F, -0.5934F));
		PartDefinition head_r43 = head.addOrReplaceChild("head_r43", CubeListBuilder.create().texOffs(84, 136).addBox(-1.5F, -14.4F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(-6.0F, -10.0F, 0.0F, 0.0F, 0.0F, -0.5934F));
		PartDefinition head_r44 = head.addOrReplaceChild("head_r44", CubeListBuilder.create().texOffs(74, 130).addBox(-0.5F, -18.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0F, -10.0F, 0.0F, 0.0F, 0.0F, -0.5934F));
		PartDefinition head_r45 = head.addOrReplaceChild("head_r45", CubeListBuilder.create().texOffs(316, 136).addBox(-1.0F, -19.6F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0F, -10.0F, 0.0F, 0.0F, 0.0F, -0.5934F));
		PartDefinition head_r46 = head.addOrReplaceChild("head_r46", CubeListBuilder.create().texOffs(410, 112).addBox(-2.5F, -4.0F, -2.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.5934F));
		PartDefinition head_r47 = head.addOrReplaceChild("head_r47", CubeListBuilder.create().texOffs(280, 122).addBox(-2.5F, -7.0F, -2.5F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.5934F));
		PartDefinition head_r48 = head.addOrReplaceChild("head_r48", CubeListBuilder.create().texOffs(96, 136).addBox(-1.5F, -8.4F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.5934F));
		PartDefinition head_r49 = head.addOrReplaceChild("head_r49", CubeListBuilder.create().texOffs(490, 122).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.5934F));
		PartDefinition head_r50 = head.addOrReplaceChild("head_r50", CubeListBuilder.create().texOffs(108, 136).addBox(-1.5F, -11.4F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.5934F));
		PartDefinition head_r51 = head.addOrReplaceChild("head_r51", CubeListBuilder.create().texOffs(120, 136).addBox(-1.5F, -13.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(6.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.5934F));
		PartDefinition head_r52 = head.addOrReplaceChild("head_r52", CubeListBuilder.create().texOffs(132, 136).addBox(-1.5F, -14.4F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(6.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.5934F));
		PartDefinition head_r53 = head.addOrReplaceChild("head_r53", CubeListBuilder.create().texOffs(78, 130).addBox(-0.5F, -18.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.5934F));
		PartDefinition head_r54 = head.addOrReplaceChild("head_r54", CubeListBuilder.create().texOffs(324, 136).addBox(-1.0F, -19.6F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.5934F));
		PartDefinition beard = head.addOrReplaceChild("beard",
				CubeListBuilder.create().texOffs(164, 122).addBox(-5.0F, -2.0F, -1.4F, 10.0F, 4.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(238, 122).addBox(-4.0F, 2.0F, -1.2F, 8.0F, 4.0F, 3.0F, new CubeDeformation(0.36F)).texOffs(42, 130)
						.addBox(-1.5F, 5.0F, -1.35F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.42F)).texOffs(332, 130).addBox(-2.0F, 6.2F, -1.8F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.06F)).texOffs(256, 136)
						.addBox(-3.0F, -3.0F, -2.2F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -2.0F, -5.0F));
		PartDefinition beard_r55 = beard.addOrReplaceChild("beard_r55", CubeListBuilder.create().texOffs(504, 101).addBox(-1.0F, 0.0F, -0.6F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(-4.0F, 2.0F, -1.0F, 0.0F, 0.0F, 0.1396F));
		PartDefinition beard_r56 = beard.addOrReplaceChild("beard_r56", CubeListBuilder.create().texOffs(272, 136).addBox(-1.5F, 3.0F, -1.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.0F, 2.0F, -1.0F, 0.0F, 0.0F, 0.1396F));
		PartDefinition beard_r57 = beard.addOrReplaceChild("beard_r57", CubeListBuilder.create().texOffs(448, 112).addBox(-1.0F, 0.0F, -0.6F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(4.0F, 2.0F, -1.0F, 0.0F, 0.0F, -0.1396F));
		PartDefinition beard_r58 = beard.addOrReplaceChild("beard_r58", CubeListBuilder.create().texOffs(284, 136).addBox(-1.5F, 3.0F, -1.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.0F, 2.0F, -1.0F, 0.0F, 0.0F, -0.1396F));
		PartDefinition hair = head.addOrReplaceChild("hair", CubeListBuilder.create().texOffs(416, 88).addBox(-5.0F, -1.0F, 0.0F, 10.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(176, 112)
				.addBox(-2.0F, 8.0F, 0.0F, 4.0F, 8.0F, 2.0F, new CubeDeformation(0.18F)).texOffs(348, 130).addBox(-2.5F, 12.0F, -0.5F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, -7.0F, 5.0F));
		PartDefinition arm_r = chest.addOrReplaceChild("arm_r",
				CubeListBuilder.create().texOffs(470, 0).addBox(-4.0F, -3.0F, -3.5F, 7.0F, 13.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(352, 36).addBox(-6.0F, -7.0F, -5.5F, 10.0F, 7.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(116, 101)
						.addBox(-5.0F, -9.0F, -4.5F, 8.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(126, 73).addBox(-6.5F, -1.0F, -6.0F, 11.0F, 2.0F, 12.0F, new CubeDeformation(0.06F)).texOffs(144, 136)
						.addBox(-2.5F, -11.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(332, 136).addBox(-2.0F, -13.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(72, 112)
						.addBox(-4.5F, 5.0F, -4.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-15.0F, -13.0F, 0.0F));
		PartDefinition forearm_r = arm_r.addOrReplaceChild("forearm_r",
				CubeListBuilder.create().texOffs(136, 36).addBox(-3.5F, -2.0F, -3.5F, 7.0F, 12.0F, 7.0F, new CubeDeformation(0.06F)).texOffs(288, 101).addBox(-4.5F, 1.0F, -4.5F, 9.0F, 1.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(324, 101)
						.addBox(-4.5F, 3.0F, -4.5F, 9.0F, 1.0F, 9.0F, new CubeDeformation(0.12F)).texOffs(360, 101).addBox(-4.5F, 5.0F, -4.5F, 9.0F, 1.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(396, 101)
						.addBox(-4.5F, 7.0F, -4.5F, 9.0F, 1.0F, 9.0F, new CubeDeformation(0.12F)).texOffs(184, 101).addBox(-4.2F, 0.0F, -5.6F, 8.0F, 9.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(506, 56)
						.addBox(-1.0F, 2.0F, -6.4F, 2.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-0.5F, 10.0F, 0.0F));
		PartDefinition hand_r = forearm_r.addOrReplaceChild("hand_r",
				CubeListBuilder.create().texOffs(142, 88).addBox(-4.0F, 0.0F, -3.5F, 8.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(82, 130).addBox(-4.2F, 2.0F, -4.6F, 8.0F, 3.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offset(0.0F, 10.0F, 0.0F));
		PartDefinition arm_l = chest.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(0, 36).addBox(-3.0F, -3.0F, -3.5F, 7.0F, 13.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(394, 36).addBox(-4.0F, -7.0F, -5.5F, 10.0F, 7.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(150, 101)
						.addBox(-3.0F, -9.0F, -4.5F, 8.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(172, 73).addBox(-4.5F, -1.0F, -6.0F, 11.0F, 2.0F, 12.0F, new CubeDeformation(0.06F)).texOffs(156, 136)
						.addBox(-0.5F, -11.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(340, 136).addBox(0.0F, -13.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(104, 112)
						.addBox(-3.5F, 5.0F, -4.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offset(15.0F, -13.0F, 0.0F));
		PartDefinition forearm_l = arm_l.addOrReplaceChild("forearm_l",
				CubeListBuilder.create().texOffs(164, 36).addBox(-3.5F, -2.0F, -3.5F, 7.0F, 12.0F, 7.0F, new CubeDeformation(0.06F)).texOffs(432, 101).addBox(-4.5F, 1.0F, -4.5F, 9.0F, 1.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(468, 101)
						.addBox(-4.5F, 3.0F, -4.5F, 9.0F, 1.0F, 9.0F, new CubeDeformation(0.12F)).texOffs(0, 112).addBox(-4.5F, 5.0F, -4.5F, 9.0F, 1.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(36, 112)
						.addBox(-4.5F, 7.0F, -4.5F, 9.0F, 1.0F, 9.0F, new CubeDeformation(0.12F)).texOffs(204, 101).addBox(-4.2F, 0.0F, -5.6F, 8.0F, 9.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(506, 122)
						.addBox(-1.0F, 2.0F, -6.4F, 2.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.5F, 10.0F, 0.0F));
		PartDefinition hand_l = forearm_l.addOrReplaceChild("hand_l",
				CubeListBuilder.create().texOffs(172, 88).addBox(-4.0F, 0.0F, -3.5F, 8.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(102, 130).addBox(-4.2F, 2.0F, -4.6F, 8.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 10.0F, 0.0F));
		PartDefinition grip = hand_r.addOrReplaceChild("grip", CubeListBuilder.create(), PartPose.offset(0.0F, 3.0F, 0.0F));
		PartDefinition hammer = grip.addOrReplaceChild("hammer",
				CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -22.0F, 2.0F, 2.0F, 34.0F, new CubeDeformation(0.0F)).texOffs(168, 136).addBox(-1.5F, -1.5F, -6.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(178, 136)
						.addBox(-1.5F, -1.5F, 4.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(54, 130).addBox(-1.5F, -1.5F, -20.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(300, 122)
						.addBox(-2.0F, -2.0F, 11.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(348, 136).addBox(-1.0F, -1.0F, 13.4F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(72, 0)
						.addBox(-6.0F, -9.0F, -34.0F, 12.0F, 18.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(240, 36).addBox(-7.0F, -12.0F, -35.0F, 14.0F, 4.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(296, 36)
						.addBox(-7.0F, 8.0F, -35.0F, 14.0F, 4.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(436, 56).addBox(-6.5F, -4.0F, -34.5F, 13.0F, 2.0F, 13.0F, new CubeDeformation(0.0F)).texOffs(0, 73)
						.addBox(-6.5F, 2.0F, -34.5F, 13.0F, 2.0F, 13.0F, new CubeDeformation(0.0F)).texOffs(0, 101).addBox(-5.0F, -13.0F, -33.0F, 10.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(40, 101)
						.addBox(-5.0F, 12.0F, -33.0F, 10.0F, 1.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(440, 88).addBox(-6.6F, -2.0F, -32.0F, 1.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(458, 88)
						.addBox(5.6F, -2.0F, -32.0F, 1.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(122, 130).addBox(-4.0F, -2.0F, -34.8F, 8.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(430, 112)
						.addBox(-3.0F, -3.0F, -36.4F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(188, 136).addBox(-1.5F, -1.5F, -37.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition leg_r = donar.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(406, 0).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 12.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(300, 112)
				.addBox(-4.5F, 2.0F, -4.8F, 9.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(476, 88).addBox(-4.4F, 9.0F, -4.4F, 9.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(-6.0F, -26.0F, 0.0F));
		PartDefinition knee_r = leg_r.addOrReplaceChild("knee_r",
				CubeListBuilder.create().texOffs(484, 36).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 10.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(48, 122).addBox(-4.0F, -2.0F, -5.6F, 8.0F, 5.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(362, 136)
						.addBox(-1.0F, -1.0F, -6.4F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(92, 122).addBox(-4.0F, 3.0F, -4.8F, 8.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(476, 73)
						.addBox(-4.4F, 6.0F, -4.4F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.06F)),
				PartPose.offset(0.0F, 12.0F, 0.0F));
		PartDefinition foot_r = knee_r
				.addOrReplaceChild(
						"foot_r", CubeListBuilder.create().texOffs(306, 73).addBox(-4.0F, 0.0F, -7.0F, 8.0F, 3.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(218, 73).addBox(-4.5F, 3.0F, -8.0F, 9.0F, 1.0F, 13.0F, new CubeDeformation(0.0F))
								.texOffs(190, 122).addBox(-4.2F, -0.4F, -8.0F, 8.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(344, 88).addBox(-4.4F, -2.0F, -4.0F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.12F)),
						PartPose.offset(0.0F, 10.0F, 0.0F));
		PartDefinition leg_l = donar.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(438, 0).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 12.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(324, 112)
				.addBox(-4.5F, 2.0F, -4.8F, 9.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(80, 101).addBox(-4.4F, 9.0F, -4.4F, 9.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(6.0F, -26.0F, 0.0F));
		PartDefinition knee_l = leg_l.addOrReplaceChild("knee_l",
				CubeListBuilder.create().texOffs(0, 56).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 10.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(70, 122).addBox(-4.0F, -2.0F, -5.6F, 8.0F, 5.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(368, 136)
						.addBox(-1.0F, -1.0F, -6.4F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(112, 122).addBox(-4.0F, 3.0F, -4.8F, 8.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(106, 88)
						.addBox(-4.4F, 6.0F, -4.4F, 9.0F, 4.0F, 9.0F, new CubeDeformation(0.06F)),
				PartPose.offset(0.0F, 12.0F, 0.0F));
		PartDefinition foot_l = knee_l
				.addOrReplaceChild(
						"foot_l", CubeListBuilder.create().texOffs(344, 73).addBox(-4.0F, 0.0F, -7.0F, 8.0F, 3.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(262, 73).addBox(-4.5F, 3.0F, -8.0F, 9.0F, 1.0F, 13.0F, new CubeDeformation(0.0F))
								.texOffs(214, 122).addBox(-4.2F, -0.4F, -8.0F, 8.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(380, 88).addBox(-4.4F, -2.0F, -4.0F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.12F)),
						PartPose.offset(0.0F, 10.0F, 0.0F));
		PartDefinition tabard = hips.addOrReplaceChild("tabard",
				CubeListBuilder.create().texOffs(488, 56).addBox(-4.0F, 0.0F, -0.5F, 8.0F, 14.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(198, 136).addBox(-2.0F, 3.0F, -1.2F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -6.6F, -0.0698F, 0.0F, 0.0F));
		PartDefinition side_r = hips.addOrReplaceChild("side_r",
				CubeListBuilder.create().texOffs(192, 36).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 9.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(256, 101).addBox(-1.4F, 1.0F, -3.0F, 2.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-9.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.1222F));
		PartDefinition side_l = hips.addOrReplaceChild("side_l",
				CubeListBuilder.create().texOffs(216, 36).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 9.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(272, 101).addBox(-0.6F, 1.0F, -3.0F, 2.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(9.0F, -2.0F, 0.0F, 0.0F, 0.0F, -0.1222F));
		PartDefinition cape = chest.addOrReplaceChild("cape", CubeListBuilder.create().texOffs(28, 36).addBox(-13.0F, 0.0F, 0.0F, 26.0F, 18.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -17.0F, 8.0F, 0.1396F, 0.0F, 0.0F));
		PartDefinition cape2 = cape.addOrReplaceChild("cape2", CubeListBuilder.create().texOffs(82, 36).addBox(-13.0F, 0.0F, -0.5F, 26.0F, 18.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 18.0F, 0.5F, 0.0698F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 512, 176);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}