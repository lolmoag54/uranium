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

// Made with the mod's workshop script (tools/atelier)
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports
public class ModelGlassWidow extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_glass_widow"), "main");
	public final ModelPart widow;
	public final ModelPart body;
	public final ModelPart head;
	public final ModelPart abdomen;
	public final ModelPart plates;
	public final ModelPart leg_l0;
	public final ModelPart tip_l0;
	public final ModelPart leg_l1;
	public final ModelPart tip_l1;
	public final ModelPart leg_l2;
	public final ModelPart tip_l2;
	public final ModelPart leg_l3;
	public final ModelPart tip_l3;
	public final ModelPart leg_r0;
	public final ModelPart tip_r0;
	public final ModelPart leg_r1;
	public final ModelPart tip_r1;
	public final ModelPart leg_r2;
	public final ModelPart tip_r2;
	public final ModelPart leg_r3;
	public final ModelPart tip_r3;

	public ModelGlassWidow(ModelPart root) {
		super(root);
		this.widow = root.getChild("widow");
		this.body = this.widow.getChild("body");
		this.head = this.body.getChild("head");
		this.abdomen = this.body.getChild("abdomen");
		this.plates = this.abdomen.getChild("plates");
		this.leg_l0 = this.body.getChild("leg_l0");
		this.tip_l0 = this.leg_l0.getChild("tip_l0");
		this.leg_l1 = this.body.getChild("leg_l1");
		this.tip_l1 = this.leg_l1.getChild("tip_l1");
		this.leg_l2 = this.body.getChild("leg_l2");
		this.tip_l2 = this.leg_l2.getChild("tip_l2");
		this.leg_l3 = this.body.getChild("leg_l3");
		this.tip_l3 = this.leg_l3.getChild("tip_l3");
		this.leg_r0 = this.body.getChild("leg_r0");
		this.tip_r0 = this.leg_r0.getChild("tip_r0");
		this.leg_r1 = this.body.getChild("leg_r1");
		this.tip_r1 = this.leg_r1.getChild("tip_r1");
		this.leg_r2 = this.body.getChild("leg_r2");
		this.tip_r2 = this.leg_r2.getChild("tip_r2");
		this.leg_r3 = this.body.getChild("leg_r3");
		this.tip_r3 = this.leg_r3.getChild("tip_r3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition widow = partdefinition.addOrReplaceChild("widow", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = widow.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 27).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 8.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(76, 27).addBox(-4.0F, -5.0F, -6.0F, 8.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -13.0F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(48, 27).addBox(-4.0F, -4.0F, -6.0F, 8.0F, 7.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(132, 73).addBox(-3.0F, -3.0F, -6.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(138, 73)
						.addBox(1.0F, -3.0F, -6.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(144, 73).addBox(-1.5F, -0.5F, -6.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(148, 73)
						.addBox(0.5F, -0.5F, -6.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(100, 47).addBox(-3.0F, 2.0F, -7.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(108, 47)
						.addBox(1.0F, 2.0F, -7.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -1.0F, -7.0F));
		PartDefinition abdomen = body.addOrReplaceChild("abdomen",
				CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -9.0F, 0.0F, 14.0F, 13.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(110, 27).addBox(-4.0F, -6.0F, 13.6F, 8.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 5.0F, 0.2443F, 0.0F, 0.0F));
		PartDefinition plates = abdomen.addOrReplaceChild("plates",
				CubeListBuilder.create().texOffs(130, 27).addBox(-8.0F, -10.0F, -7.0F, 7.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(0, 47).addBox(1.0F, -10.0F, -7.0F, 7.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(28, 47)
						.addBox(-8.0F, -10.0F, 1.0F, 7.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(56, 47).addBox(1.0F, -10.0F, 1.0F, 7.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(56, 0)
						.addBox(-10.0F, -7.0F, -6.0F, 3.0F, 10.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(86, 0).addBox(7.0F, -7.0F, -6.0F, 3.0F, 10.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(116, 47)
						.addBox(-5.0F, -14.0F, -3.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(92, 47).addBox(3.0F, -15.0F, 2.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(84, 47)
						.addBox(-1.0F, -16.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -3.0F, 7.0F));
		PartDefinition leg_l0 = body.addOrReplaceChild("leg_l0", CubeListBuilder.create().texOffs(124, 47).addBox(0.0F, -1.5F, -1.5F, 12.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0F, 0.0F, -5.0F, 0.0F, 0.5585F, -0.5934F));
		PartDefinition tip_l0 = leg_l0.addOrReplaceChild("tip_l0", CubeListBuilder.create().texOffs(60, 63).addBox(-1.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(12.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.6057F));
		PartDefinition leg_l1 = body.addOrReplaceChild("leg_l1", CubeListBuilder.create().texOffs(0, 57).addBox(0.0F, -1.5F, -1.5F, 12.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0F, 0.0F, -1.6F, 0.0F, 0.1745F, -0.5934F));
		PartDefinition tip_l1 = leg_l1.addOrReplaceChild("tip_l1", CubeListBuilder.create().texOffs(104, 63).addBox(-1.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(12.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.6057F));
		PartDefinition leg_l2 = body.addOrReplaceChild("leg_l2", CubeListBuilder.create().texOffs(30, 57).addBox(0.0F, -1.5F, -1.5F, 12.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0F, 0.0F, 1.8F, 0.0F, -0.2094F, -0.5934F));
		PartDefinition tip_l2 = leg_l2.addOrReplaceChild("tip_l2", CubeListBuilder.create().texOffs(0, 69).addBox(-1.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(12.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.6057F));
		PartDefinition leg_l3 = body.addOrReplaceChild("leg_l3", CubeListBuilder.create().texOffs(60, 57).addBox(0.0F, -1.5F, -1.5F, 12.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0F, 0.0F, 5.2F, 0.0F, -0.5934F, -0.5934F));
		PartDefinition tip_l3 = leg_l3.addOrReplaceChild("tip_l3", CubeListBuilder.create().texOffs(44, 69).addBox(-1.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(12.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.6057F));
		PartDefinition leg_r0 = body.addOrReplaceChild("leg_r0", CubeListBuilder.create().texOffs(90, 57).addBox(-12.0F, -1.5F, -1.5F, 12.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0F, 0.0F, -5.0F, 0.0F, -0.5585F, 0.5934F));
		PartDefinition tip_r0 = leg_r0.addOrReplaceChild("tip_r0", CubeListBuilder.create().texOffs(88, 69).addBox(-19.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-12.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.6057F));
		PartDefinition leg_r1 = body.addOrReplaceChild("leg_r1", CubeListBuilder.create().texOffs(120, 57).addBox(-12.0F, -1.5F, -1.5F, 12.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0F, 0.0F, -1.6F, 0.0F, -0.1745F, 0.5934F));
		PartDefinition tip_r1 = leg_r1.addOrReplaceChild("tip_r1", CubeListBuilder.create().texOffs(0, 73).addBox(-19.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-12.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.6057F));
		PartDefinition leg_r2 = body.addOrReplaceChild("leg_r2", CubeListBuilder.create().texOffs(0, 63).addBox(-12.0F, -1.5F, -1.5F, 12.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0F, 0.0F, 1.8F, 0.0F, 0.2094F, 0.5934F));
		PartDefinition tip_r2 = leg_r2.addOrReplaceChild("tip_r2", CubeListBuilder.create().texOffs(44, 73).addBox(-19.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-12.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.6057F));
		PartDefinition leg_r3 = body.addOrReplaceChild("leg_r3", CubeListBuilder.create().texOffs(30, 63).addBox(-12.0F, -1.5F, -1.5F, 12.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0F, 0.0F, 5.2F, 0.0F, 0.5934F, 0.5934F));
		PartDefinition tip_r3 = leg_r3.addOrReplaceChild("tip_r3", CubeListBuilder.create().texOffs(88, 73).addBox(-19.0F, -1.0F, -1.0F, 20.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-12.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.6057F));
		return LayerDefinition.create(meshdefinition, 160, 96);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.head.yRot += netHeadYaw * 0.0122F;
		this.head.xRot += headPitch * 0.0122F;
	}

}