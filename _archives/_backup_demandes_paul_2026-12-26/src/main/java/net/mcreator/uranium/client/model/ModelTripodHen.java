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
public class ModelTripodHen extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_tripod_hen"), "main");
	public final ModelPart hen;
	public final ModelPart body;
	public final ModelPart head;
	public final ModelPart wing_r;
	public final ModelPart wing_l;
	public final ModelPart leg_r;
	public final ModelPart leg_l;
	public final ModelPart leg_m;
	public final ModelPart egg;

	public ModelTripodHen(ModelPart root) {
		super(root);
		this.hen = root.getChild("hen");
		this.body = this.hen.getChild("body");
		this.head = this.body.getChild("head");
		this.wing_r = this.body.getChild("wing_r");
		this.wing_l = this.body.getChild("wing_l");
		this.leg_r = this.hen.getChild("leg_r");
		this.leg_l = this.hen.getChild("leg_l");
		this.leg_m = this.hen.getChild("leg_m");
		this.egg = this.body.getChild("egg");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hen = partdefinition.addOrReplaceChild("hen", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = hen.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -4.0F, -4.0F, 7.0F, 7.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(72, 0).addBox(-3.0F, -4.6F, -3.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(96, 0)
						.addBox(-2.5F, -6.0F, 3.0F, 5.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(0, 15).addBox(-2.0F, -8.0F, 4.0F, 1.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(122, 0)
						.addBox(-0.5F, -9.0F, 4.0F, 1.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(6, 15).addBox(1.0F, -8.0F, 4.0F, 1.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(76, 15)
						.addBox(-1.5F, 1.0F, -4.6F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.06F)),
				PartPose.offset(0.0F, -8.0F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(58, 0).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 7.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(68, 15).addBox(-1.0F, -4.0F, -4.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(84, 15)
						.addBox(-1.0F, -2.0F, -3.4F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(24, 15).addBox(-0.5F, -8.0F, -2.0F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(90, 15)
						.addBox(-2.4F, -5.0F, -1.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(94, 15).addBox(1.4F, -5.0F, -1.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(98, 15)
						.addBox(-0.5F, -5.6F, -2.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -3.0F, -3.4F));
		PartDefinition wing_r = body.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(30, 0).addBox(-1.0F, 0.0F, -3.0F, 1.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.5F, -3.0F, 0.0F));
		PartDefinition wing_l = body.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(44, 0).addBox(0.0F, 0.0F, -3.0F, 1.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(3.5F, -3.0F, 0.0F));
		PartDefinition leg_r = hen.addOrReplaceChild("leg_r",
				CubeListBuilder.create().texOffs(12, 15).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(32, 15).addBox(-1.5F, 4.0F, -2.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(-0.02F)),
				PartPose.offset(-2.0F, -5.0F, -1.0F));
		PartDefinition leg_l = hen.addOrReplaceChild("leg_l",
				CubeListBuilder.create().texOffs(16, 15).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(44, 15).addBox(-1.5F, 4.0F, -2.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(-0.02F)),
				PartPose.offset(2.0F, -5.0F, -1.0F));
		PartDefinition leg_m = hen.addOrReplaceChild("leg_m",
				CubeListBuilder.create().texOffs(20, 15).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(56, 15).addBox(-1.5F, 4.0F, -2.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(-0.02F)),
				PartPose.offset(0.0F, -5.0F, 2.4F));
		PartDefinition egg = body.addOrReplaceChild("egg", CubeListBuilder.create().texOffs(110, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, new CubeDeformation(-0.1F)), PartPose.offset(0.0F, 3.0F, 3.0F));
		return LayerDefinition.create(meshdefinition, 128, 64);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.head.yRot += netHeadYaw * 0.00873F;
		this.head.xRot += headPitch * 0.00873F;
	}

}