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
public class ModelPlasmaMosquito extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_plasma_mosquito"), "main");
	public final ModelPart mosquito;
	public final ModelPart body;
	public final ModelPart belly;
	public final ModelPart head;
	public final ModelPart beak;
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
	public final ModelPart wing_r;
	public final ModelPart wing_r2;
	public final ModelPart wing_l;
	public final ModelPart wing_l2;

	public ModelPlasmaMosquito(ModelPart root) {
		super(root);
		this.mosquito = root.getChild("mosquito");
		this.body = this.mosquito.getChild("body");
		this.belly = this.body.getChild("belly");
		this.head = this.body.getChild("head");
		this.beak = this.head.getChild("beak");
		this.leg0_r = this.body.getChild("leg0_r");
		this.leg0_r2 = this.leg0_r.getChild("leg0_r2");
		this.leg0_l = this.body.getChild("leg0_l");
		this.leg0_l2 = this.leg0_l.getChild("leg0_l2");
		this.leg1_r = this.body.getChild("leg1_r");
		this.leg1_r2 = this.leg1_r.getChild("leg1_r2");
		this.leg1_l = this.body.getChild("leg1_l");
		this.leg1_l2 = this.leg1_l.getChild("leg1_l2");
		this.leg2_r = this.body.getChild("leg2_r");
		this.leg2_r2 = this.leg2_r.getChild("leg2_r2");
		this.leg2_l = this.body.getChild("leg2_l");
		this.leg2_l2 = this.leg2_l.getChild("leg2_l2");
		this.wing_r = this.body.getChild("wing_r");
		this.wing_r2 = this.wing_r.getChild("wing_r2");
		this.wing_l = this.body.getChild("wing_l");
		this.wing_l2 = this.wing_l.getChild("wing_l2");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition mosquito = partdefinition.addOrReplaceChild("mosquito", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = mosquito.addOrReplaceChild("body", CubeListBuilder.create().texOffs(34, 0).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, -0.3491F, 0.0F, 0.0F));
		PartDefinition belly = body.addOrReplaceChild("belly", CubeListBuilder.create().texOffs(116, 0).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(18, 0)
				.addBox(-1.5F, -1.4F, 2.6F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(20, 9).addBox(-1.0F, -1.0F, 7.4F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 1.8F, -0.4189F, 0.0F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(48, 0).addBox(-1.5F, -1.5F, -2.6F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(28, 9)
				.addBox(-2.2F, -1.4F, -2.8F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(36, 9).addBox(0.2F, -1.4F, -2.8F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -0.6F, -2.2F, 0.4189F, 0.0F, 0.0F));
		PartDefinition head_r1 = head.addOrReplaceChild("head_r1", CubeListBuilder.create().texOffs(0, 9).addBox(-0.5F, -2.0F, -3.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(-0.3F)),
				PartPose.offsetAndRotation(-0.9F, -1.0F, -2.0F, -0.5236F, 0.4189F, 0.0F));
		PartDefinition head_r2 = head.addOrReplaceChild("head_r2", CubeListBuilder.create().texOffs(10, 9).addBox(-0.5F, -2.0F, -3.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(-0.3F)),
				PartPose.offsetAndRotation(0.9F, -1.0F, -2.0F, -0.5236F, -0.4189F, 0.0F));
		PartDefinition beak = head.addOrReplaceChild("beak",
				CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -0.5F, -8.0F, 1.0F, 1.0F, 8.0F, new CubeDeformation(-0.2F)).texOffs(44, 9).addBox(-0.5F, -0.5F, -9.4F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.28F)),
				PartPose.offsetAndRotation(0.0F, 0.8F, -2.4F, 0.4538F, 0.0F, 0.0F));
		PartDefinition leg0_r = body.addOrReplaceChild("leg0_r", CubeListBuilder.create().texOffs(36, 14).addBox(-7.0F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F, new CubeDeformation(-0.28F)),
				PartPose.offsetAndRotation(-1.2F, 1.6F, -1.0F, 0.0F, -0.3142F, 0.5236F));
		PartDefinition leg0_r2 = leg0_r.addOrReplaceChild("leg0_r2", CubeListBuilder.create().texOffs(50, 9).addBox(-8.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F, new CubeDeformation(-0.3F)),
				PartPose.offsetAndRotation(-6.6F, 0.0F, 0.0F, 0.0F, 0.0F, -1.501F));
		PartDefinition leg0_l = body.addOrReplaceChild("leg0_l", CubeListBuilder.create().texOffs(52, 14).addBox(0.0F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F, new CubeDeformation(-0.28F)),
				PartPose.offsetAndRotation(1.2F, 1.6F, -1.0F, 0.0F, 0.3142F, -0.5236F));
		PartDefinition leg0_l2 = leg0_l.addOrReplaceChild("leg0_l2", CubeListBuilder.create().texOffs(68, 9).addBox(0.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F, new CubeDeformation(-0.3F)), PartPose.offsetAndRotation(6.6F, 0.0F, 0.0F, 0.0F, 0.0F, 1.501F));
		PartDefinition leg1_r = body.addOrReplaceChild("leg1_r", CubeListBuilder.create().texOffs(68, 14).addBox(-7.0F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F, new CubeDeformation(-0.28F)), PartPose.offsetAndRotation(-1.2F, 1.6F, 0.2F, 0.0F, 0.0F, 0.5236F));
		PartDefinition leg1_r2 = leg1_r.addOrReplaceChild("leg1_r2", CubeListBuilder.create().texOffs(86, 9).addBox(-8.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F, new CubeDeformation(-0.3F)),
				PartPose.offsetAndRotation(-6.6F, 0.0F, 0.0F, 0.0F, 0.0F, -1.501F));
		PartDefinition leg1_l = body.addOrReplaceChild("leg1_l", CubeListBuilder.create().texOffs(84, 14).addBox(0.0F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F, new CubeDeformation(-0.28F)), PartPose.offsetAndRotation(1.2F, 1.6F, 0.2F, 0.0F, 0.0F, -0.5236F));
		PartDefinition leg1_l2 = leg1_l.addOrReplaceChild("leg1_l2", CubeListBuilder.create().texOffs(104, 9).addBox(0.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F, new CubeDeformation(-0.3F)), PartPose.offsetAndRotation(6.6F, 0.0F, 0.0F, 0.0F, 0.0F, 1.501F));
		PartDefinition leg2_r = body.addOrReplaceChild("leg2_r", CubeListBuilder.create().texOffs(100, 14).addBox(-7.0F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F, new CubeDeformation(-0.28F)),
				PartPose.offsetAndRotation(-1.2F, 1.6F, 1.4F, 0.0F, 0.3142F, 0.5236F));
		PartDefinition leg2_r2 = leg2_r.addOrReplaceChild("leg2_r2", CubeListBuilder.create().texOffs(0, 14).addBox(-8.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F, new CubeDeformation(-0.3F)),
				PartPose.offsetAndRotation(-6.6F, 0.0F, 0.0F, 0.0F, 0.0F, -1.501F));
		PartDefinition leg2_l = body.addOrReplaceChild("leg2_l", CubeListBuilder.create().texOffs(0, 16).addBox(0.0F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F, new CubeDeformation(-0.28F)),
				PartPose.offsetAndRotation(1.2F, 1.6F, 1.4F, 0.0F, -0.3142F, -0.5236F));
		PartDefinition leg2_l2 = leg2_l.addOrReplaceChild("leg2_l2", CubeListBuilder.create().texOffs(18, 14).addBox(0.0F, -0.5F, -0.5F, 8.0F, 1.0F, 1.0F, new CubeDeformation(-0.3F)), PartPose.offsetAndRotation(6.6F, 0.0F, 0.0F, 0.0F, 0.0F, 1.501F));
		PartDefinition wing_r = body.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(60, 0).addBox(-10.0F, -0.5F, -1.5F, 10.0F, 1.0F, 4.0F, new CubeDeformation(-0.36F)),
				PartPose.offsetAndRotation(-1.0F, -2.0F, -0.4F, 0.0F, 0.3491F, 0.0F));
		PartDefinition wing_r2 = wing_r.addOrReplaceChild("wing_r2", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition wing_l = body.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(88, 0).addBox(0.0F, -0.5F, -1.5F, 10.0F, 1.0F, 4.0F, new CubeDeformation(-0.36F)),
				PartPose.offsetAndRotation(1.0F, -2.0F, -0.4F, 0.0F, -0.3491F, 0.0F));
		PartDefinition wing_l2 = wing_l.addOrReplaceChild("wing_l2", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 48);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}