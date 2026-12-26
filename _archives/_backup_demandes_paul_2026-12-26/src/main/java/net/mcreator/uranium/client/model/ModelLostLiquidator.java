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
public class ModelLostLiquidator extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_lost_liquidator"), "main");
	public final ModelPart liquidator;
	public final ModelPart torso;
	public final ModelPart apron;
	public final ModelPart coat;
	public final ModelPart head;
	public final ModelPart hose;
	public final ModelPart arm_r;
	public final ModelPart arm_r2;
	public final ModelPart arm_l;
	public final ModelPart arm_l2;
	public final ModelPart shovel;
	public final ModelPart leg_r;
	public final ModelPart leg_r2;
	public final ModelPart leg_r3;
	public final ModelPart leg_l;
	public final ModelPart leg_l2;
	public final ModelPart leg_l3;

	public ModelLostLiquidator(ModelPart root) {
		super(root);
		this.liquidator = root.getChild("liquidator");
		this.torso = this.liquidator.getChild("torso");
		this.apron = this.torso.getChild("apron");
		this.coat = this.torso.getChild("coat");
		this.head = this.torso.getChild("head");
		this.hose = this.head.getChild("hose");
		this.arm_r = this.torso.getChild("arm_r");
		this.arm_r2 = this.arm_r.getChild("arm_r2");
		this.arm_l = this.torso.getChild("arm_l");
		this.arm_l2 = this.arm_l.getChild("arm_l2");
		this.shovel = this.arm_r2.getChild("shovel");
		this.leg_r = this.liquidator.getChild("leg_r");
		this.leg_r2 = this.leg_r.getChild("leg_r2");
		this.leg_r3 = this.leg_r2.getChild("leg_r3");
		this.leg_l = this.liquidator.getChild("leg_l");
		this.leg_l2 = this.leg_l.getChild("leg_l2");
		this.leg_l3 = this.leg_l2.getChild("leg_l3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition liquidator = partdefinition.addOrReplaceChild("liquidator", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition torso = liquidator.addOrReplaceChild("torso",
				CubeListBuilder.create().texOffs(36, 0).addBox(-4.0F, -12.0F, -2.5F, 8.0F, 12.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(60, 30).addBox(-4.5F, -2.0F, -3.0F, 9.0F, 2.0F, 6.0F, new CubeDeformation(0.06F)).texOffs(62, 54)
						.addBox(-1.5F, -2.2F, -3.4F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(90, 30).addBox(-4.5F, -12.4F, -3.0F, 9.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(46, 54)
						.addBox(1.0F, -9.0F, -3.2F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(96, 54).addBox(1.5F, -8.5F, -3.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(120, 47)
						.addBox(-3.4F, -9.4F, -3.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(32, 18).addBox(-3.5F, -11.0F, 2.4F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(30, 54)
						.addBox(-3.0F, -12.2F, 2.9F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(80, 47).addBox(-3.5F, -7.0F, 2.2F, 3.0F, 1.0F, 4.0F, new CubeDeformation(0.12F)).texOffs(44, 18)
						.addBox(0.5F, -11.0F, 2.4F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(38, 54).addBox(1.0F, -12.2F, 2.9F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(94, 47)
						.addBox(0.5F, -7.0F, 2.2F, 3.0F, 1.0F, 4.0F, new CubeDeformation(0.12F)).texOffs(90, 54).addBox(-1.0F, -13.0F, 4.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.1745F, 0.0F, 0.0F));
		PartDefinition torso_r1 = torso.addOrReplaceChild("torso_r1", CubeListBuilder.create().texOffs(120, 30).addBox(0.0F, -0.6F, -0.4F, 1.0F, 4.0F, 3.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(-4.0F, -12.0F, 2.0F, 0.5236F, 0.0F, 0.0F));
		PartDefinition apron = torso.addOrReplaceChild("apron", CubeListBuilder.create().texOffs(56, 18).addBox(-4.5F, 0.0F, -0.5F, 9.0F, 9.0F, 1.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, -1.0F, -3.1F, -0.1047F, 0.0F, 0.0F));
		PartDefinition coat = torso.addOrReplaceChild("coat", CubeListBuilder.create().texOffs(76, 18).addBox(-4.5F, 0.0F, -0.5F, 9.0F, 9.0F, 1.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, -1.0F, 2.8F, 0.1396F, 0.0F, 0.0F));
		PartDefinition head = torso.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(62, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(32, 47).addBox(-3.5F, -6.6F, -4.7F, 7.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(108, 47)
						.addBox(-2.0F, -3.2F, -5.6F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(0, 54).addBox(-1.5F, -2.8F, -7.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(0, 30)
						.addBox(-4.5F, -5.0F, -3.6F, 1.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(18, 30).addBox(3.5F, -5.0F, -3.6F, 1.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(40, 39)
						.addBox(-4.0F, -8.4F, -3.0F, 8.0F, 1.0F, 6.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.0698F, 0.0F, -0.1222F));
		PartDefinition head_r2 = head.addOrReplaceChild("head_r2", CubeListBuilder.create().texOffs(10, 54).addBox(0.0F, -0.6F, -1.6F, 3.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.0F, -2.0F, -4.0F, 0.0F, -0.3491F, 0.0F));
		PartDefinition hose = head.addOrReplaceChild("hose", CubeListBuilder.create(), PartPose.offset(-2.0F, -1.0F, -5.0F));
		PartDefinition hose_r3 = hose.addOrReplaceChild("hose_r3", CubeListBuilder.create().texOffs(122, 39).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.6632F, 0.0F, 0.3142F));
		PartDefinition arm_r = torso.addOrReplaceChild("arm_r",
				CubeListBuilder.create().texOffs(94, 0).addBox(-2.0F, -1.6F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(48, 47).addBox(-2.0F, 2.6F, -2.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(-5.5F, -10.6F, 0.0F, -0.4189F, 0.0F, -0.0524F));
		PartDefinition arm_r2 = arm_r.addOrReplaceChild("arm_r2",
				CubeListBuilder.create().texOffs(36, 30).addBox(-1.5F, -0.6F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(90, 39).addBox(-2.0F, 3.6F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.5934F, 0.0F, 0.0F));
		PartDefinition arm_l = torso.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(110, 0).addBox(-2.0F, -1.6F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(64, 47).addBox(-2.0F, 2.6F, -2.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(5.5F, -10.6F, 0.0F, -0.5934F, 0.0F, 0.0524F));
		PartDefinition arm_l2 = arm_l.addOrReplaceChild("arm_l2",
				CubeListBuilder.create().texOffs(48, 30).addBox(-1.5F, -0.6F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(106, 39).addBox(-2.0F, 3.6F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(70, 54)
						.addBox(-1.7F, 6.0F, -1.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.12F)).texOffs(74, 54).addBox(-0.5F, 6.0F, -1.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.12F)).texOffs(78, 54)
						.addBox(0.7F, 6.0F, -1.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.12F)),
				PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.384F, 0.0F, 0.0F));
		PartDefinition shovel = arm_r2.addOrReplaceChild("shovel",
				CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -0.5F, -11.0F, 1.0F, 1.0F, 17.0F, new CubeDeformation(0.0F)).texOffs(82, 54).addBox(-1.5F, -0.5F, 5.6F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.12F)).texOffs(68, 39)
						.addBox(-2.5F, -0.6F, -17.0F, 5.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(52, 54).addBox(-1.5F, -0.7F, -19.0F, 3.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F)).texOffs(20, 54)
						.addBox(-1.0F, -1.0F, -12.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 5.4F, -1.0F, 1.2915F, 0.0F, 0.0F));
		PartDefinition leg_r = liquidator.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(0, 18).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.1F, -12.0F, 0.0F, -0.2529F, 0.0F, 0.0F));
		PartDefinition leg_r2 = leg_r.addOrReplaceChild("leg_r2",
				CubeListBuilder.create().texOffs(96, 18).addBox(-2.0F, -0.4F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.06F)).texOffs(0, 47).addBox(-2.0F, 2.4F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.34F)),
				PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.3133F, 0.0F, 0.0F));
		PartDefinition leg_r3 = leg_r2.addOrReplaceChild("leg_r3", CubeListBuilder.create().texOffs(0, 39).addBox(-2.0F, -1.0F, -3.4F, 4.0F, 2.0F, 6.0F, new CubeDeformation(0.16F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, -0.0603F, 0.0F, 0.0F));
		PartDefinition leg_l = liquidator.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(16, 18).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.1F, -12.0F, 0.0F, -0.0316F, 0.0F, 0.0F));
		PartDefinition leg_l2 = leg_l.addOrReplaceChild("leg_l2",
				CubeListBuilder.create().texOffs(112, 18).addBox(-2.0F, -0.4F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.06F)).texOffs(16, 47).addBox(-2.0F, 2.4F, -2.0F, 4.0F, 3.0F, 4.0F, new CubeDeformation(0.34F)),
				PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.3133F, 0.0F, 0.0F));
		PartDefinition leg_l3 = leg_l2.addOrReplaceChild("leg_l3", CubeListBuilder.create().texOffs(20, 39).addBox(-2.0F, -1.0F, -3.4F, 4.0F, 2.0F, 6.0F, new CubeDeformation(0.22F)),
				PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, -0.2816F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 96);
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