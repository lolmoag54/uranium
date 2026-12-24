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
public class ModelRedPine extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_red_pine"), "main");
	public final ModelPart pine;
	public final ModelPart trunk;
	public final ModelPart jaw;
	public final ModelPart crown0;
	public final ModelPart crown1;
	public final ModelPart crown2;
	public final ModelPart crown3;
	public final ModelPart crown4;
	public final ModelPart tip;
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

	public ModelRedPine(ModelPart root) {
		super(root);
		this.pine = root.getChild("pine");
		this.trunk = this.pine.getChild("trunk");
		this.jaw = this.trunk.getChild("jaw");
		this.crown0 = this.trunk.getChild("crown0");
		this.crown1 = this.trunk.getChild("crown1");
		this.crown2 = this.trunk.getChild("crown2");
		this.crown3 = this.trunk.getChild("crown3");
		this.crown4 = this.trunk.getChild("crown4");
		this.tip = this.trunk.getChild("tip");
		this.arm_r = this.trunk.getChild("arm_r");
		this.arm_r2 = this.arm_r.getChild("arm_r2");
		this.arm_l = this.trunk.getChild("arm_l");
		this.arm_l2 = this.arm_l.getChild("arm_l2");
		this.leg_r = this.pine.getChild("leg_r");
		this.leg_r2 = this.leg_r.getChild("leg_r2");
		this.leg_r3 = this.leg_r2.getChild("leg_r3");
		this.leg_l = this.pine.getChild("leg_l");
		this.leg_l2 = this.leg_l.getChild("leg_l2");
		this.leg_l3 = this.leg_l2.getChild("leg_l3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition pine = partdefinition.addOrReplaceChild("pine", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition trunk = pine.addOrReplaceChild("trunk",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -20.0F, -4.0F, 8.0F, 22.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(72, 76).addBox(-5.0F, -8.0F, -5.0F, 10.0F, 9.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(88, 30)
						.addBox(-3.0F, -34.0F, -3.0F, 6.0F, 15.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(56, 111).addBox(-2.0F, -44.0F, -2.0F, 4.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(122, 146)
						.addBox(-3.6F, -15.0F, -4.9F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(14, 155).addBox(1.6F, -15.0F, -4.9F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 155)
						.addBox(-3.0F, -10.0F, -5.4F, 6.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(124, 126).addBox(-2.9F, -10.4F, -5.7F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(20, 155)
						.addBox(-0.5F, -10.4F, -5.7F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(24, 155).addBox(1.5F, -10.4F, -5.7F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(0.0F, -16.0F, 0.0F));
		PartDefinition trunk_r1 = trunk.addOrReplaceChild("trunk_r1", CubeListBuilder.create().texOffs(28, 155).addBox(-2.6F, -1.0F, -0.2F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.0F, -16.0F, -5.0F, 0.0F, 0.0F, 0.3142F));
		PartDefinition trunk_r2 = trunk.addOrReplaceChild("trunk_r2", CubeListBuilder.create().texOffs(40, 155).addBox(-1.4F, -1.0F, -0.2F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.0F, -16.0F, -5.0F, 0.0F, 0.0F, -0.3142F));
		PartDefinition jaw = trunk.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(92, 146).addBox(-4.0F, 0.0F, -2.4F, 8.0F, 3.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offset(0.0F, -6.4F, -4.0F));
		PartDefinition crown0 = trunk.addOrReplaceChild("crown0",
				CubeListBuilder.create().texOffs(0, 30).addBox(-12.0F, -1.0F, -10.0F, 24.0F, 3.0F, 20.0F, new CubeDeformation(0.0F)).texOffs(32, 0).addBox(-10.0F, -1.4F, -12.0F, 20.0F, 3.0F, 24.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -18.0F, 0.0F));
		PartDefinition crown1 = trunk.addOrReplaceChild("crown1",
				CubeListBuilder.create().texOffs(0, 76).addBox(-10.0F, -1.0F, -8.0F, 20.0F, 3.0F, 16.0F, new CubeDeformation(0.0F)).texOffs(0, 53).addBox(-8.0F, -1.4F, -10.0F, 16.0F, 3.0F, 20.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 0.0F, 0.3142F, 0.0F));
		PartDefinition crown2 = trunk.addOrReplaceChild("crown2",
				CubeListBuilder.create().texOffs(0, 111).addBox(-8.0F, -1.0F, -6.0F, 16.0F, 3.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(72, 53).addBox(-6.0F, -1.4F, -8.0F, 12.0F, 3.0F, 16.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -30.0F, 0.0F, 0.0F, 0.6283F, 0.0F));
		PartDefinition crown3 = trunk.addOrReplaceChild("crown3",
				CubeListBuilder.create().texOffs(0, 126).addBox(-6.0F, -1.0F, -4.0F, 12.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(80, 95).addBox(-4.0F, -1.4F, -6.0F, 8.0F, 3.0F, 12.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -36.0F, 0.0F, 0.0F, 0.9425F, 0.0F));
		PartDefinition crown4 = trunk.addOrReplaceChild("crown4",
				CubeListBuilder.create().texOffs(48, 146).addBox(-4.0F, -1.0F, -2.0F, 8.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(40, 126).addBox(-2.0F, -1.4F, -4.0F, 4.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -41.0F, 0.0F, 0.0F, 1.2566F, 0.0F));
		PartDefinition tip = trunk.addOrReplaceChild("tip",
				CubeListBuilder.create().texOffs(100, 126).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.06F)).texOffs(114, 146).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -44.0F, 0.0F));
		PartDefinition arm_r = trunk.addOrReplaceChild("arm_r",
				CubeListBuilder.create().texOffs(112, 30).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 13.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(72, 146).addBox(-4.0F, 2.0F, -1.0F, 3.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.0F, -13.0F, 0.0F, -0.1396F, 0.0F, 0.4189F));
		PartDefinition arm_r2 = arm_r.addOrReplaceChild("arm_r2",
				CubeListBuilder.create().texOffs(0, 95).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(64, 126).addBox(-3.0F, 2.0F, 1.0F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, -0.4887F, 0.0F, -0.2443F));
		PartDefinition arm_r2_r3 = arm_r2.addOrReplaceChild("arm_r2_r3", CubeListBuilder.create().texOffs(120, 0).addBox(-0.5F, 0.0F, -0.5F, 2.0F, 6.0F, 2.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(-2.0F, 10.0F, -2.0F, -0.1745F, 0.0F, 0.1745F));
		PartDefinition arm_r2_r4 = arm_r2.addOrReplaceChild("arm_r2_r4", CubeListBuilder.create().texOffs(120, 95).addBox(-0.5F, 0.0F, -0.5F, 2.0F, 6.0F, 2.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(1.4F, 10.0F, -2.0F, -0.1745F, 0.0F, -0.1222F));
		PartDefinition arm_r2_r5 = arm_r2.addOrReplaceChild("arm_r2_r5", CubeListBuilder.create().texOffs(120, 111).addBox(-0.5F, 0.0F, -0.5F, 2.0F, 6.0F, 2.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(-0.4F, 10.0F, 1.6F, 0.1745F, 0.0F, 0.0349F));
		PartDefinition arm_l = trunk.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(112, 76).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 13.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(82, 146).addBox(1.0F, 2.0F, -1.0F, 3.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.0F, -13.0F, 0.0F, -0.1396F, 0.0F, -0.4189F));
		PartDefinition arm_l2 = arm_l.addOrReplaceChild("arm_l2",
				CubeListBuilder.create().texOffs(20, 95).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 11.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(82, 126).addBox(-3.0F, 2.0F, 1.0F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 11.0F, 0.0F, -0.4887F, 0.0F, 0.2443F));
		PartDefinition arm_l2_r6 = arm_l2.addOrReplaceChild("arm_l2_r6", CubeListBuilder.create().texOffs(116, 126).addBox(-0.5F, 0.0F, -0.5F, 2.0F, 6.0F, 2.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(-2.0F, 10.0F, -2.0F, -0.1745F, 0.0F, 0.1745F));
		PartDefinition arm_l2_r7 = arm_l2.addOrReplaceChild("arm_l2_r7", CubeListBuilder.create().texOffs(32, 146).addBox(-0.5F, 0.0F, -0.5F, 2.0F, 6.0F, 2.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(1.4F, 10.0F, -2.0F, -0.1745F, 0.0F, -0.1222F));
		PartDefinition arm_l2_r8 = arm_l2.addOrReplaceChild("arm_l2_r8", CubeListBuilder.create().texOffs(40, 146).addBox(-0.5F, 0.0F, -0.5F, 2.0F, 6.0F, 2.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(-0.4F, 10.0F, 1.6F, 0.1745F, 0.0F, 0.0349F));
		PartDefinition leg_r = pine.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(40, 95).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 11.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.4F, -16.0F, 0.0F, -0.2048F, 0.0F, 0.0F));
		PartDefinition leg_r2 = leg_r.addOrReplaceChild("leg_r2", CubeListBuilder.create().texOffs(72, 111).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 7.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.3095F, 0.0F, 0.0F));
		PartDefinition leg_r3 = leg_r2.addOrReplaceChild("leg_r3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.1047F, 0.0F, 0.0F));
		PartDefinition leg_r3_r9 = leg_r3.addOrReplaceChild("leg_r3_r9", CubeListBuilder.create().texOffs(0, 137).addBox(-1.0F, -0.6F, -6.0F, 2.0F, 3.0F, 6.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2094F, 0.0F, 0.0F));
		PartDefinition leg_r3_r10 = leg_r3.addOrReplaceChild("leg_r3_r10", CubeListBuilder.create().texOffs(16, 137).addBox(-1.0F, -0.6F, -6.0F, 2.0F, 3.0F, 6.0F, new CubeDeformation(-0.15F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2094F, 1.2566F, 0.0F));
		PartDefinition leg_r3_r11 = leg_r3.addOrReplaceChild("leg_r3_r11", CubeListBuilder.create().texOffs(32, 137).addBox(-1.0F, -0.6F, -6.0F, 2.0F, 3.0F, 6.0F, new CubeDeformation(-0.25F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2094F, 2.5133F, 0.0F));
		PartDefinition leg_r3_r12 = leg_r3.addOrReplaceChild("leg_r3_r12", CubeListBuilder.create().texOffs(48, 137).addBox(-1.0F, -0.6F, -6.0F, 2.0F, 3.0F, 6.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2094F, 3.7699F, 0.0F));
		PartDefinition leg_r3_r13 = leg_r3.addOrReplaceChild("leg_r3_r13", CubeListBuilder.create().texOffs(64, 137).addBox(-1.0F, -0.6F, -6.0F, 2.0F, 3.0F, 6.0F, new CubeDeformation(-0.2F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2094F, 5.0265F, 0.0F));
		PartDefinition leg_l = pine.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(60, 95).addBox(-2.5F, -2.0F, -2.5F, 5.0F, 11.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.4F, -16.0F, 0.0F, -0.0601F, 0.0F, 0.0F));
		PartDefinition leg_l2 = leg_l.addOrReplaceChild("leg_l2", CubeListBuilder.create().texOffs(96, 111).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 7.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.3095F, 0.0F, 0.0F));
		PartDefinition leg_l3 = leg_l2.addOrReplaceChild("leg_l3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.2493F, 0.0F, 0.0F));
		PartDefinition leg_l3_r14 = leg_l3.addOrReplaceChild("leg_l3_r14", CubeListBuilder.create().texOffs(80, 137).addBox(-1.0F, -0.6F, -6.0F, 2.0F, 3.0F, 6.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2094F, 0.0F, 0.0F));
		PartDefinition leg_l3_r15 = leg_l3.addOrReplaceChild("leg_l3_r15", CubeListBuilder.create().texOffs(96, 137).addBox(-1.0F, -0.6F, -6.0F, 2.0F, 3.0F, 6.0F, new CubeDeformation(-0.15F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2094F, 1.2566F, 0.0F));
		PartDefinition leg_l3_r16 = leg_l3.addOrReplaceChild("leg_l3_r16", CubeListBuilder.create().texOffs(112, 137).addBox(-1.0F, -0.6F, -6.0F, 2.0F, 3.0F, 6.0F, new CubeDeformation(-0.25F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2094F, 2.5133F, 0.0F));
		PartDefinition leg_l3_r17 = leg_l3.addOrReplaceChild("leg_l3_r17", CubeListBuilder.create().texOffs(0, 146).addBox(-1.0F, -0.6F, -6.0F, 2.0F, 3.0F, 6.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2094F, 3.7699F, 0.0F));
		PartDefinition leg_l3_r18 = leg_l3.addOrReplaceChild("leg_l3_r18", CubeListBuilder.create().texOffs(16, 146).addBox(-1.0F, -0.6F, -6.0F, 2.0F, 3.0F, 6.0F, new CubeDeformation(-0.2F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.2094F, 5.0265F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 320);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}