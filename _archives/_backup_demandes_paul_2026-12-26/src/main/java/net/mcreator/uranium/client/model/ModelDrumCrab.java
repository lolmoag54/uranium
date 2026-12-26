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
public class ModelDrumCrab extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_drum_crab"), "main");
	public final ModelPart crab;
	public final ModelPart carapace;
	public final ModelPart eye_r;
	public final ModelPart eye_l;
	public final ModelPart drum;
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
	public final ModelPart claw_r;
	public final ModelPart claw_r2;
	public final ModelPart claw_r3;
	public final ModelPart claw_l;
	public final ModelPart claw_l2;
	public final ModelPart claw_l3;

	public ModelDrumCrab(ModelPart root) {
		super(root);
		this.crab = root.getChild("crab");
		this.carapace = this.crab.getChild("carapace");
		this.eye_r = this.carapace.getChild("eye_r");
		this.eye_l = this.carapace.getChild("eye_l");
		this.drum = this.crab.getChild("drum");
		this.leg0_r = this.crab.getChild("leg0_r");
		this.leg0_r2 = this.leg0_r.getChild("leg0_r2");
		this.leg0_l = this.crab.getChild("leg0_l");
		this.leg0_l2 = this.leg0_l.getChild("leg0_l2");
		this.leg1_r = this.crab.getChild("leg1_r");
		this.leg1_r2 = this.leg1_r.getChild("leg1_r2");
		this.leg1_l = this.crab.getChild("leg1_l");
		this.leg1_l2 = this.leg1_l.getChild("leg1_l2");
		this.leg2_r = this.crab.getChild("leg2_r");
		this.leg2_r2 = this.leg2_r.getChild("leg2_r2");
		this.leg2_l = this.crab.getChild("leg2_l");
		this.leg2_l2 = this.leg2_l.getChild("leg2_l2");
		this.claw_r = this.crab.getChild("claw_r");
		this.claw_r2 = this.claw_r.getChild("claw_r2");
		this.claw_r3 = this.claw_r2.getChild("claw_r3");
		this.claw_l = this.crab.getChild("claw_l");
		this.claw_l2 = this.claw_l.getChild("claw_l2");
		this.claw_l3 = this.claw_l2.getChild("claw_l3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition crab = partdefinition.addOrReplaceChild("crab", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition carapace = crab.addOrReplaceChild("carapace",
				CubeListBuilder.create().texOffs(88, 28).addBox(-5.0F, -2.0F, -6.0F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.06F)).texOffs(88, 56).addBox(-6.0F, -1.4F, -5.0F, 12.0F, 3.0F, 8.0F, new CubeDeformation(0.12F)).texOffs(88, 80)
						.addBox(-4.0F, 1.6F, -5.0F, 8.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(116, 113).addBox(-2.0F, 0.2F, -6.8F, 4.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(124, 100)
						.addBox(-1.6F, 1.4F, -6.9F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.15F)).texOffs(22, 117).addBox(-0.5F, 1.4F, -6.9F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.15F)).texOffs(26, 117)
						.addBox(0.6F, 1.4F, -6.9F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.15F)),
				PartPose.offset(0.0F, -7.0F, -1.0F));
		PartDefinition eye_r = carapace.addOrReplaceChild("eye_r",
				CubeListBuilder.create().texOffs(124, 90).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(64, 113).addBox(-1.0F, -5.6F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.2F, -1.6F, -5.6F, 0.3142F, 0.0F, -0.1745F));
		PartDefinition eye_l = carapace.addOrReplaceChild("eye_l",
				CubeListBuilder.create().texOffs(72, 100).addBox(-0.5F, -4.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(72, 113).addBox(-1.0F, -5.6F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.2F, -1.6F, -5.6F, 0.3142F, 0.0F, 0.1745F));
		PartDefinition drum = crab.addOrReplaceChild("drum",
				CubeListBuilder.create().texOffs(80, 0).addBox(-6.0F, -16.0F, -4.0F, 12.0F, 16.0F, 8.0F, new CubeDeformation(0.06F)).texOffs(0, 0).addBox(-4.0F, -16.0F, -6.0F, 8.0F, 16.0F, 12.0F, new CubeDeformation(0.12F)).texOffs(40, 0)
						.addBox(-5.0F, -16.0F, -5.0F, 10.0F, 16.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(0, 80).addBox(-6.5F, -15.6F, -4.5F, 13.0F, 1.0F, 9.0F, new CubeDeformation(0.01F)).texOffs(0, 28)
						.addBox(-4.5F, -15.6F, -6.5F, 9.0F, 1.0F, 13.0F, new CubeDeformation(0.07F)).texOffs(0, 56).addBox(-5.5F, -15.6F, -5.5F, 11.0F, 1.0F, 11.0F, new CubeDeformation(-0.05F)).texOffs(44, 80)
						.addBox(-6.5F, -11.0F, -4.5F, 13.0F, 1.0F, 9.0F, new CubeDeformation(0.01F)).texOffs(44, 28).addBox(-4.5F, -11.0F, -6.5F, 9.0F, 1.0F, 13.0F, new CubeDeformation(0.07F)).texOffs(44, 56)
						.addBox(-5.5F, -11.0F, -5.5F, 11.0F, 1.0F, 11.0F, new CubeDeformation(-0.05F)).texOffs(0, 90).addBox(-6.5F, -6.0F, -4.5F, 13.0F, 1.0F, 9.0F, new CubeDeformation(0.01F)).texOffs(0, 42)
						.addBox(-4.5F, -6.0F, -6.5F, 9.0F, 1.0F, 13.0F, new CubeDeformation(0.07F)).texOffs(0, 68).addBox(-5.5F, -6.0F, -5.5F, 11.0F, 1.0F, 11.0F, new CubeDeformation(-0.05F)).texOffs(44, 90)
						.addBox(-6.5F, -1.2F, -4.5F, 13.0F, 1.0F, 9.0F, new CubeDeformation(0.01F)).texOffs(44, 42).addBox(-4.5F, -1.2F, -6.5F, 9.0F, 1.0F, 13.0F, new CubeDeformation(0.07F)).texOffs(44, 68)
						.addBox(-5.5F, -1.2F, -5.5F, 11.0F, 1.0F, 11.0F, new CubeDeformation(-0.05F)).texOffs(0, 117).addBox(2.0F, -16.8F, 1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.06F)).texOffs(8, 117)
						.addBox(-3.0F, -16.5F, -3.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(120, 80).addBox(4.2F, -10.0F, -3.6F, 2.0F, 4.0F, 2.0F, new CubeDeformation(-0.08F)).texOffs(120, 0)
						.addBox(4.6F, -7.0F, -3.2F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.12F)).texOffs(16, 117).addBox(4.4F, -2.2F, -3.4F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.32F)).texOffs(124, 0)
						.addBox(-5.5F, -3.0F, 1.6F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -6.4F, 1.5F, -0.3491F, 0.0F, 0.0F));
		PartDefinition leg0_r = crab.addOrReplaceChild("leg0_r", CubeListBuilder.create().texOffs(96, 109).addBox(-6.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.4F, -6.4F, -3.4F, 0.0F, -0.384F, 0.384F));
		PartDefinition leg0_r2 = leg0_r.addOrReplaceChild("leg0_r2",
				CubeListBuilder.create().texOffs(76, 100).addBox(-10.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(80, 113).addBox(-9.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.501F));
		PartDefinition leg0_l = crab.addOrReplaceChild("leg0_l", CubeListBuilder.create().texOffs(112, 109).addBox(0.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.4F, -6.4F, -3.4F, 0.0F, 0.384F, -0.384F));
		PartDefinition leg0_l2 = leg0_l.addOrReplaceChild("leg0_l2",
				CubeListBuilder.create().texOffs(100, 100).addBox(0.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(86, 113).addBox(8.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.501F));
		PartDefinition leg1_r = crab.addOrReplaceChild("leg1_r", CubeListBuilder.create().texOffs(0, 113).addBox(-6.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.4F, -6.4F, 0.0F, 0.0F, 0.0F, 0.384F));
		PartDefinition leg1_r2 = leg1_r.addOrReplaceChild("leg1_r2",
				CubeListBuilder.create().texOffs(0, 109).addBox(-10.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(92, 113).addBox(-9.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.501F));
		PartDefinition leg1_l = crab.addOrReplaceChild("leg1_l", CubeListBuilder.create().texOffs(16, 113).addBox(0.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.4F, -6.4F, 0.0F, 0.0F, 0.0F, -0.384F));
		PartDefinition leg1_l2 = leg1_l.addOrReplaceChild("leg1_l2",
				CubeListBuilder.create().texOffs(24, 109).addBox(0.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(98, 113).addBox(8.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.501F));
		PartDefinition leg2_r = crab.addOrReplaceChild("leg2_r", CubeListBuilder.create().texOffs(32, 113).addBox(-6.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.4F, -6.4F, 3.2F, 0.0F, 0.4189F, 0.384F));
		PartDefinition leg2_r2 = leg2_r.addOrReplaceChild("leg2_r2",
				CubeListBuilder.create().texOffs(48, 109).addBox(-10.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(104, 113).addBox(-9.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(-6.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.501F));
		PartDefinition leg2_l = crab.addOrReplaceChild("leg2_l", CubeListBuilder.create().texOffs(48, 113).addBox(0.0F, -1.0F, -1.0F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.4F, -6.4F, 3.2F, 0.0F, -0.4189F, -0.384F));
		PartDefinition leg2_l2 = leg2_l.addOrReplaceChild("leg2_l2",
				CubeListBuilder.create().texOffs(72, 109).addBox(0.0F, -1.0F, -1.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(110, 113).addBox(8.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(6.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.501F));
		PartDefinition claw_r = crab.addOrReplaceChild("claw_r", CubeListBuilder.create().texOffs(88, 90).addBox(-1.5F, -1.5F, -6.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.2F, -6.6F, -6.0F, -0.0698F, 0.8029F, 0.0F));
		PartDefinition claw_r2 = claw_r.addOrReplaceChild("claw_r2", CubeListBuilder.create().texOffs(88, 68).addBox(-2.5F, -2.0F, -6.0F, 5.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(52, 100)
				.addBox(-3.0F, -2.6F, -5.0F, 6.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(114, 42).addBox(0.5F, -1.5F, -11.0F, 2.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -5.6F, 0.0698F, -0.9425F, 0.0F));
		PartDefinition claw_r3 = claw_r2.addOrReplaceChild("claw_r3", CubeListBuilder.create().texOffs(16, 100).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(30, 117)
				.addBox(1.1F, -0.5F, -2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(34, 117).addBox(1.1F, -0.5F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.5F, 0.0F, -5.6F, 0.0F, 0.1745F, 0.0F));
		PartDefinition claw_l = crab.addOrReplaceChild("claw_l", CubeListBuilder.create().texOffs(106, 90).addBox(-1.5F, -1.5F, -6.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.2F, -6.6F, -6.0F, -0.0698F, -0.8029F, 0.0F));
		PartDefinition claw_l2 = claw_l.addOrReplaceChild("claw_l2", CubeListBuilder.create().texOffs(88, 42).addBox(-3.0F, -2.5F, -7.0F, 6.0F, 5.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(30, 100)
				.addBox(-3.5F, -3.1F, -5.0F, 7.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(110, 68).addBox(-3.0F, -2.0F, -13.0F, 2.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -5.6F, 0.0698F, 0.9425F, 0.0F));
		PartDefinition claw_l3 = claw_l2.addOrReplaceChild("claw_l3", CubeListBuilder.create().texOffs(0, 100).addBox(-1.0F, -1.5F, -6.0F, 2.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(38, 117)
				.addBox(-2.1F, -0.5F, -2.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(42, 117).addBox(-2.1F, -0.5F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, 0.0F, -6.6F, 0.0F, -0.1745F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 192);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}