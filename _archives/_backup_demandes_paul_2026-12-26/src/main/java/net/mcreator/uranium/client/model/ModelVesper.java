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
public class ModelVesper extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_vesper"), "main");
	public final ModelPart vesper;
	public final ModelPart hips;
	public final ModelPart torso;
	public final ModelPart chest;
	public final ModelPart head;
	public final ModelPart hood;
	public final ModelPart arm_r;
	public final ModelPart forearm_r;
	public final ModelPart hand_r;
	public final ModelPart blade_r;
	public final ModelPart arm_l;
	public final ModelPart forearm_l;
	public final ModelPart hand_l;
	public final ModelPart blade_l;
	public final ModelPart leg_r;
	public final ModelPart knee_r;
	public final ModelPart foot_r;
	public final ModelPart leg_l;
	public final ModelPart knee_l;
	public final ModelPart foot_l;
	public final ModelPart skirt;
	public final ModelPart side_r;
	public final ModelPart cloak_r;
	public final ModelPart cloak2_r;
	public final ModelPart side_l;
	public final ModelPart cloak_l;
	public final ModelPart cloak2_l;
	public final ModelPart ribbon;
	public final ModelPart ribbon2;

	public ModelVesper(ModelPart root) {
		super(root);
		this.vesper = root.getChild("vesper");
		this.hips = this.vesper.getChild("hips");
		this.torso = this.hips.getChild("torso");
		this.chest = this.torso.getChild("chest");
		this.head = this.chest.getChild("head");
		this.hood = this.head.getChild("hood");
		this.arm_r = this.chest.getChild("arm_r");
		this.forearm_r = this.arm_r.getChild("forearm_r");
		this.hand_r = this.forearm_r.getChild("hand_r");
		this.blade_r = this.hand_r.getChild("blade_r");
		this.arm_l = this.chest.getChild("arm_l");
		this.forearm_l = this.arm_l.getChild("forearm_l");
		this.hand_l = this.forearm_l.getChild("hand_l");
		this.blade_l = this.hand_l.getChild("blade_l");
		this.leg_r = this.vesper.getChild("leg_r");
		this.knee_r = this.leg_r.getChild("knee_r");
		this.foot_r = this.knee_r.getChild("foot_r");
		this.leg_l = this.vesper.getChild("leg_l");
		this.knee_l = this.leg_l.getChild("knee_l");
		this.foot_l = this.knee_l.getChild("foot_l");
		this.skirt = this.hips.getChild("skirt");
		this.side_r = this.hips.getChild("side_r");
		this.cloak_r = this.chest.getChild("cloak_r");
		this.cloak2_r = this.cloak_r.getChild("cloak2_r");
		this.side_l = this.hips.getChild("side_l");
		this.cloak_l = this.chest.getChild("cloak_l");
		this.cloak2_l = this.cloak_l.getChild("cloak2_l");
		this.ribbon = this.head.getChild("ribbon");
		this.ribbon2 = this.ribbon.getChild("ribbon2");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition vesper = partdefinition.addOrReplaceChild("vesper", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition hips = vesper.addOrReplaceChild("hips",
				CubeListBuilder.create().texOffs(88, 25).addBox(-4.0F, -3.0F, -3.0F, 8.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(52, 25).addBox(-5.0F, -4.0F, -4.0F, 10.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(444, 36)
						.addBox(-1.5F, -5.0F, -5.0F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(116, 44).addBox(-0.5F, -4.0F, -5.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(508, 36)
						.addBox(-4.6F, -3.0F, -4.9F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(172, 44).addBox(-4.6F, -4.2F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)).texOffs(58, 44)
						.addBox(-3.0F, -3.0F, -4.9F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(176, 44).addBox(-3.0F, -4.2F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)).texOffs(62, 44)
						.addBox(2.0F, -3.0F, -4.9F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(180, 44).addBox(2.0F, -4.2F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)).texOffs(66, 44)
						.addBox(3.6F, -3.0F, -4.9F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(184, 44).addBox(3.6F, -4.2F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.1F)),
				PartPose.offset(0.0F, -26.0F, 0.0F));
		PartDefinition torso = hips.addOrReplaceChild("torso",
				CubeListBuilder.create().texOffs(276, 0).addBox(-3.5F, -8.0F, -2.5F, 7.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(54, 36).addBox(-4.0F, -2.0F, -3.0F, 8.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(148, 44)
						.addBox(-1.5F, -7.0F, -3.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(156, 44).addBox(-1.5F, -5.0F, -3.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(164, 44)
						.addBox(-1.5F, -3.0F, -3.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(300, 0).addBox(-4.0F, -8.0F, -3.0F, 1.0F, 7.0F, 6.0F, new CubeDeformation(0.12F)).texOffs(314, 0)
						.addBox(3.0F, -8.0F, -3.0F, 1.0F, 7.0F, 6.0F, new CubeDeformation(0.12F)),
				PartPose.offset(0.0F, -3.0F, 0.0F));
		PartDefinition chest = torso.addOrReplaceChild("chest",
				CubeListBuilder.create().texOffs(188, 0).addBox(-5.0F, -9.0F, -3.0F, 10.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(448, 0).addBox(-5.5F, -10.0F, -3.5F, 11.0F, 4.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(10, 44)
						.addBox(1.5F, -9.5F, -4.6F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(86, 44).addBox(2.0F, -9.0F, -5.2F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.05F)).texOffs(120, 44)
						.addBox(0.6F, -8.6F, -4.3F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(202, 36).addBox(-2.0F, -11.0F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(398, 0)
						.addBox(-2.5F, -9.0F, 3.0F, 5.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(82, 36).addBox(-3.0F, -10.0F, 2.8F, 6.0F, 2.0F, 5.0F, new CubeDeformation(0.12F)).texOffs(104, 36)
						.addBox(-3.0F, -2.0F, 2.8F, 6.0F, 2.0F, 5.0F, new CubeDeformation(0.06F)).texOffs(226, 36).addBox(-3.1F, -8.0F, 6.4F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.12F)).texOffs(230, 36)
						.addBox(2.1F, -8.0F, 6.4F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.12F)),
				PartPose.offset(0.0F, -8.0F, 0.0F));
		PartDefinition chest_r1 = chest.addOrReplaceChild("chest_r1", CubeListBuilder.create().texOffs(324, 25).addBox(-6.0F, 0.0F, -3.6F, 12.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.4189F));
		PartDefinition chest_r2 = chest.addOrReplaceChild("chest_r2", CubeListBuilder.create().texOffs(70, 44).addBox(-4.0F, -2.0F, -4.7F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.4189F));
		PartDefinition chest_r3 = chest.addOrReplaceChild("chest_r3", CubeListBuilder.create().texOffs(188, 44).addBox(-4.0F, -3.0F, -4.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.16F)),
				PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.4189F));
		PartDefinition chest_r4 = chest.addOrReplaceChild("chest_r4", CubeListBuilder.create().texOffs(74, 44).addBox(-1.8F, -2.0F, -4.7F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.4189F));
		PartDefinition chest_r5 = chest.addOrReplaceChild("chest_r5", CubeListBuilder.create().texOffs(192, 44).addBox(-1.8F, -3.0F, -4.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.16F)),
				PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.4189F));
		PartDefinition chest_r6 = chest.addOrReplaceChild("chest_r6", CubeListBuilder.create().texOffs(78, 44).addBox(0.4F, -2.0F, -4.7F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.4189F));
		PartDefinition chest_r7 = chest.addOrReplaceChild("chest_r7", CubeListBuilder.create().texOffs(196, 44).addBox(0.4F, -3.0F, -4.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.16F)),
				PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.4189F));
		PartDefinition chest_r8 = chest.addOrReplaceChild("chest_r8", CubeListBuilder.create().texOffs(82, 44).addBox(2.6F, -2.0F, -4.7F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.4189F));
		PartDefinition chest_r9 = chest.addOrReplaceChild("chest_r9", CubeListBuilder.create().texOffs(200, 44).addBox(2.6F, -3.0F, -4.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.28F)),
				PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.4189F));
		PartDefinition chest_r10 = chest.addOrReplaceChild("chest_r10", CubeListBuilder.create().texOffs(116, 25).addBox(-0.5F, -4.0F, -1.0F, 2.0F, 5.0F, 5.0F, new CubeDeformation(0.18F)),
				PartPose.offsetAndRotation(-4.0F, -10.0F, 0.0F, 0.0F, 0.0F, -0.2443F));
		PartDefinition chest_r11 = chest.addOrReplaceChild("chest_r11", CubeListBuilder.create().texOffs(130, 25).addBox(-1.5F, -4.0F, -1.0F, 2.0F, 5.0F, 5.0F, new CubeDeformation(0.18F)),
				PartPose.offsetAndRotation(4.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.2443F));
		PartDefinition chest_r12 = chest.addOrReplaceChild("chest_r12", CubeListBuilder.create().texOffs(280, 36).addBox(-4.0F, -4.0F, 0.0F, 8.0F, 5.0F, 1.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, 3.0F, -0.2094F, 0.0F, 0.0F));
		PartDefinition chest_r13 = chest.addOrReplaceChild("chest_r13", CubeListBuilder.create().texOffs(144, 25).addBox(-2.5F, -1.0F, -3.5F, 5.0F, 2.0F, 7.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(-5.0F, -10.0F, 0.0F, 0.0F, 0.0F, -0.2793F));
		PartDefinition chest_r14 = chest.addOrReplaceChild("chest_r14", CubeListBuilder.create().texOffs(506, 25).addBox(-0.9F, -0.2F, -4.0F, 1.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.6F, -10.4F, 0.0F, -0.1047F, 0.0F, 0.4189F));
		PartDefinition chest_r15 = chest.addOrReplaceChild("chest_r15", CubeListBuilder.create().texOffs(12, 36).addBox(-0.9F, -0.2F, -2.0F, 1.0F, 6.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(-6.6F, -10.4F, 0.0F, -0.0349F, 0.0F, 0.5061F));
		PartDefinition chest_r16 = chest.addOrReplaceChild("chest_r16", CubeListBuilder.create().texOffs(18, 36).addBox(-0.9F, -0.2F, 0.0F, 1.0F, 6.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(-6.6F, -10.4F, 0.0F, 0.0349F, 0.0F, 0.4189F));
		PartDefinition chest_r17 = chest.addOrReplaceChild("chest_r17", CubeListBuilder.create().texOffs(24, 36).addBox(-0.9F, -0.2F, 2.0F, 1.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.6F, -10.4F, 0.0F, 0.1047F, 0.0F, 0.5061F));
		PartDefinition chest_r18 = chest.addOrReplaceChild("chest_r18", CubeListBuilder.create().texOffs(168, 25).addBox(-2.5F, -1.0F, -3.5F, 5.0F, 2.0F, 7.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(5.0F, -10.0F, 0.0F, 0.0F, 0.0F, 0.2793F));
		PartDefinition chest_r19 = chest.addOrReplaceChild("chest_r19", CubeListBuilder.create().texOffs(30, 36).addBox(-0.1F, -0.2F, -4.0F, 1.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.6F, -10.4F, 0.0F, -0.1047F, 0.0F, -0.4189F));
		PartDefinition chest_r20 = chest.addOrReplaceChild("chest_r20", CubeListBuilder.create().texOffs(36, 36).addBox(-0.1F, -0.2F, -2.0F, 1.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.6F, -10.4F, 0.0F, -0.0349F, 0.0F, -0.5061F));
		PartDefinition chest_r21 = chest.addOrReplaceChild("chest_r21", CubeListBuilder.create().texOffs(42, 36).addBox(-0.1F, -0.2F, 0.0F, 1.0F, 6.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(6.6F, -10.4F, 0.0F, 0.0349F, 0.0F, -0.4189F));
		PartDefinition chest_r22 = chest.addOrReplaceChild("chest_r22", CubeListBuilder.create().texOffs(48, 36).addBox(-0.1F, -0.2F, 2.0F, 1.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.6F, -10.4F, 0.0F, 0.1047F, 0.0F, -0.5061F));
		PartDefinition head = chest.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(220, 0).addBox(-3.5F, -8.0F, -3.5F, 7.0F, 8.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(438, 25).addBox(-3.0F, -7.4F, -4.2F, 6.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(92, 44)
						.addBox(-2.9F, -6.6F, -5.1F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(124, 44).addBox(-2.7F, -3.2F, -5.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(98, 44)
						.addBox(0.9F, -6.6F, -5.1F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(128, 44).addBox(1.7F, -3.2F, -5.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(132, 44)
						.addBox(-3.5F, -8.6F, -4.4F, 7.0F, 1.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(0, 25).addBox(-4.0F, -9.0F, -3.6F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(104, 0)
						.addBox(-5.0F, -8.0F, -4.0F, 2.0F, 9.0F, 8.0F, new CubeDeformation(0.06F)).texOffs(124, 0).addBox(3.0F, -8.0F, -4.0F, 2.0F, 9.0F, 8.0F, new CubeDeformation(0.06F)).texOffs(484, 0)
						.addBox(-4.0F, -8.0F, 3.0F, 8.0F, 9.0F, 2.0F, new CubeDeformation(0.24F)).texOffs(258, 36).addBox(-3.0F, -10.0F, -1.8F, 6.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(316, 25)
						.addBox(-4.6F, -7.0F, -4.6F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.28F)).texOffs(320, 25).addBox(3.6F, -7.0F, -4.6F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.28F)),
				PartPose.offset(0.0F, -11.0F, 0.0F));
		PartDefinition head_r23 = head.addOrReplaceChild("head_r23", CubeListBuilder.create().texOffs(326, 36).addBox(-1.5F, -1.0F, -2.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -4.0F, -4.0F, 0.1396F, 0.0F, 0.0F));
		PartDefinition head_r24 = head.addOrReplaceChild("head_r24", CubeListBuilder.create().texOffs(338, 36).addBox(-1.0F, -0.6F, -4.0F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -4.0F, -5.0F, 0.2793F, 0.0F, 0.0F));
		PartDefinition head_r25 = head.addOrReplaceChild("head_r25", CubeListBuilder.create().texOffs(434, 36).addBox(-0.5F, 0.4F, -6.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -4.0F, -6.0F, 0.4189F, 0.0F, 0.0F));
		PartDefinition head_r26 = head.addOrReplaceChild("head_r26", CubeListBuilder.create().texOffs(18, 44).addBox(-1.5F, -1.1F, -2.6F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(0.0F, -4.0F, -4.0F, 0.2094F, 0.0F, 0.0F));
		PartDefinition head_r27 = head.addOrReplaceChild("head_r27", CubeListBuilder.create().texOffs(234, 36).addBox(-4.0F, -0.6F, -2.4F, 8.0F, 2.0F, 4.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, -9.0F, -3.0F, 0.1745F, 0.0F, 0.0F));
		PartDefinition head_r28 = head.addOrReplaceChild("head_r28", CubeListBuilder.create().texOffs(484, 36).addBox(-2.0F, -1.2F, -2.8F, 4.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -9.0F, -3.0F, 0.2443F, 0.0F, 0.0F));
		PartDefinition hood = head.addOrReplaceChild("hood", CubeListBuilder.create().texOffs(232, 25).addBox(-3.0F, -1.0F, 0.0F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.18F)).texOffs(452, 25)
				.addBox(-2.0F, 1.0F, 2.0F, 4.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(218, 36).addBox(-1.0F, 4.0F, 4.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -7.0F, 4.0F));
		PartDefinition arm_r = chest.addOrReplaceChild("arm_r",
				CubeListBuilder.create().texOffs(248, 0).addBox(-2.0F, -2.0F, -2.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(166, 36).addBox(-2.5F, 5.0F, -2.4F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-6.5F, -8.0F, 0.0F));
		PartDefinition forearm_r = arm_r.addOrReplaceChild("forearm_r",
				CubeListBuilder.create().texOffs(328, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 10.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(250, 25).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(468, 36)
						.addBox(-0.5F, 3.0F, -2.8F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(370, 36).addBox(-2.2F, 7.0F, -2.2F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.1F)).texOffs(504, 0)
						.addBox(-1.0F, 0.0F, 1.6F, 2.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-0.5F, 9.0F, 0.0F));
		PartDefinition hand_r = forearm_r.addOrReplaceChild("hand_r", CubeListBuilder.create().texOffs(466, 25).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 9.0F, 0.0F));
		PartDefinition blade_r = hand_r.addOrReplaceChild("blade_r",
				CubeListBuilder.create().texOffs(406, 25).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(104, 44).addBox(-1.0F, -1.0F, 3.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(26, 44)
						.addBox(-1.5F, -1.5F, -4.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.12F)).texOffs(282, 25).addBox(-0.5F, -1.5F, -10.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(494, 25)
						.addBox(-0.5F, -1.9F, -15.0F, 1.0F, 3.0F, 5.0F, new CubeDeformation(-0.04F)).texOffs(350, 36).addBox(-0.5F, -2.2F, -19.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(-0.08F)).texOffs(34, 44)
						.addBox(-0.5F, -2.3F, -22.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.12F)).texOffs(298, 36).addBox(-1.0F, -0.4F, -8.0F, 2.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition arm_l = chest.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(262, 0).addBox(-1.0F, -2.0F, -2.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(184, 36).addBox(-1.5F, 5.0F, -2.4F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offset(6.5F, -8.0F, 0.0F));
		PartDefinition forearm_l = arm_l.addOrReplaceChild("forearm_l",
				CubeListBuilder.create().texOffs(340, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 10.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(266, 25).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(472, 36)
						.addBox(-0.5F, 3.0F, -2.8F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(386, 36).addBox(-2.2F, 7.0F, -2.2F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.1F)).texOffs(310, 25)
						.addBox(-1.0F, 0.0F, 1.6F, 2.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.5F, 9.0F, 0.0F));
		PartDefinition hand_l = forearm_l.addOrReplaceChild("hand_l", CubeListBuilder.create().texOffs(480, 25).addBox(-1.5F, 0.0F, -2.0F, 3.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 9.0F, 0.0F));
		PartDefinition blade_l = hand_l.addOrReplaceChild("blade_l",
				CubeListBuilder.create().texOffs(422, 25).addBox(-0.5F, -0.5F, -3.0F, 1.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(110, 44).addBox(-1.0F, -1.0F, 3.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(42, 44)
						.addBox(-1.5F, -1.5F, -4.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.12F)).texOffs(296, 25).addBox(-0.5F, -1.5F, -10.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 36)
						.addBox(-0.5F, -1.9F, -15.0F, 1.0F, 3.0F, 5.0F, new CubeDeformation(-0.04F)).texOffs(360, 36).addBox(-0.5F, -2.2F, -19.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(-0.08F)).texOffs(50, 44)
						.addBox(-0.5F, -2.3F, -22.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.12F)).texOffs(312, 36).addBox(-1.0F, -0.4F, -8.0F, 2.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 2.0F, 0.0F));
		PartDefinition leg_r = vesper.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(144, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(126, 36)
				.addBox(-2.4F, 3.0F, -2.4F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(476, 36).addBox(-2.9F, 4.0F, -1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.6F, -26.0F, 0.0F));
		PartDefinition knee_r = leg_r.addOrReplaceChild("knee_r",
				CubeListBuilder.create().texOffs(352, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(416, 0).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(452, 36)
						.addBox(-1.5F, -1.0F, -2.6F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(402, 36).addBox(-2.2F, 2.0F, -2.2F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.15F)),
				PartPose.offset(0.0F, 12.0F, 0.0F));
		PartDefinition foot_r = knee_r.addOrReplaceChild("foot_r", CubeListBuilder.create().texOffs(192, 25).addBox(-2.0F, 0.0F, -4.0F, 4.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(498, 36)
				.addBox(-1.5F, 1.0F, -6.0F, 3.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(362, 25).addBox(-2.0F, 3.0F, -4.4F, 4.0F, 1.0F, 7.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, 10.0F, 0.0F));
		PartDefinition leg_l = vesper.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(160, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(146, 36)
				.addBox(-2.4F, 3.0F, -2.4F, 5.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(480, 36).addBox(1.9F, 4.0F, -1.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(2.6F, -26.0F, 0.0F));
		PartDefinition knee_l = leg_l.addOrReplaceChild("knee_l",
				CubeListBuilder.create().texOffs(364, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 10.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(432, 0).addBox(-2.0F, 2.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(460, 36)
						.addBox(-1.5F, -1.0F, -2.6F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(418, 36).addBox(-2.2F, 2.0F, -2.2F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.15F)),
				PartPose.offset(0.0F, 12.0F, 0.0F));
		PartDefinition foot_l = knee_l.addOrReplaceChild("foot_l", CubeListBuilder.create().texOffs(212, 25).addBox(-2.0F, 0.0F, -4.0F, 4.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 44)
				.addBox(-1.5F, 1.0F, -6.0F, 3.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(384, 25).addBox(-2.0F, 3.0F, -4.4F, 4.0F, 1.0F, 7.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, 10.0F, 0.0F));
		PartDefinition skirt = hips.addOrReplaceChild("skirt", CubeListBuilder.create().texOffs(176, 0).addBox(-2.5F, 0.0F, -0.5F, 5.0F, 15.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -1.0F, -4.0F, -0.0873F, 0.0F, 0.0F));
		PartDefinition side_r = hips.addOrReplaceChild("side_r", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, 0.0F, -4.0F, 1.0F, 17.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.8F, -2.0F, 0.0F, 0.0F, 0.0F, 0.1745F));
		PartDefinition cloak_r = chest.addOrReplaceChild("cloak_r", CubeListBuilder.create().texOffs(72, 0).addBox(-3.5F, 0.0F, 0.0F, 7.0F, 17.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.0F, -9.0F, 4.0F, 0.1222F, 0.0F, 0.0524F));
		PartDefinition cloak2_r = cloak_r.addOrReplaceChild("cloak2_r", CubeListBuilder.create().texOffs(36, 0).addBox(-4.0F, 0.0F, -0.5F, 8.0F, 19.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 17.0F, 0.5F, 0.0698F, 0.0F, 0.0349F));
		PartDefinition side_l = hips.addOrReplaceChild("side_l", CubeListBuilder.create().texOffs(18, 0).addBox(-0.5F, 0.0F, -4.0F, 1.0F, 17.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.8F, -2.0F, 0.0F, 0.0F, 0.0F, -0.1745F));
		PartDefinition cloak_l = chest.addOrReplaceChild("cloak_l", CubeListBuilder.create().texOffs(88, 0).addBox(-3.5F, 0.0F, 0.0F, 7.0F, 17.0F, 1.0F, new CubeDeformation(0.18F)),
				PartPose.offsetAndRotation(3.0F, -9.0F, 4.0F, 0.1222F, 0.0F, -0.0524F));
		PartDefinition cloak2_l = cloak_l.addOrReplaceChild("cloak2_l", CubeListBuilder.create().texOffs(54, 0).addBox(-4.0F, 0.0F, -0.5F, 8.0F, 19.0F, 1.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, 17.0F, 0.5F, 0.0698F, 0.0F, -0.0349F));
		PartDefinition ribbon = head.addOrReplaceChild("ribbon", CubeListBuilder.create().texOffs(32, 25).addBox(-0.5F, -1.0F, 0.0F, 1.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.5F, -6.0F, 4.0F, 0.3491F, 0.2443F, 0.0F));
		PartDefinition ribbon2 = ribbon.addOrReplaceChild("ribbon2", CubeListBuilder.create().texOffs(376, 0).addBox(-0.4F, -1.0F, 0.0F, 1.0F, 2.0F, 10.0F, new CubeDeformation(-0.04F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 9.0F, -0.2443F, 0.1047F, 0.0F));
		return LayerDefinition.create(meshdefinition, 512, 112);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}