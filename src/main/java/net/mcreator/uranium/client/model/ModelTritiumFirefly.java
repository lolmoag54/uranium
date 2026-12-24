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
public class ModelTritiumFirefly extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_tritium_firefly"), "main");
	public final ModelPart fly;
	public final ModelPart body;
	public final ModelPart wing_r;
	public final ModelPart wing_r2;
	public final ModelPart wing_l;
	public final ModelPart wing_l2;

	public ModelTritiumFirefly(ModelPart root) {
		super(root);
		this.fly = root.getChild("fly");
		this.body = this.fly.getChild("body");
		this.wing_r = this.body.getChild("wing_r");
		this.wing_r2 = this.wing_r.getChild("wing_r2");
		this.wing_l = this.body.getChild("wing_l");
		this.wing_l2 = this.wing_l.getChild("wing_l2");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition fly = partdefinition.addOrReplaceChild("fly", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = fly.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(54, 0).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(40, 0).addBox(-1.5F, -1.4F, 1.0F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(8, 7)
						.addBox(-1.0F, -1.0F, 4.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 7).addBox(-1.0F, -1.4F, -4.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(46, 7)
						.addBox(-1.6F, -1.2F, -3.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(50, 7).addBox(0.6F, -1.2F, -3.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -6.0F, 0.0F, -0.3491F, 0.0F, 0.0F));
		PartDefinition body_r1 = body.addOrReplaceChild("body_r1", CubeListBuilder.create().texOffs(14, 7).addBox(-0.5F, -1.6F, -1.4F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.3F)),
				PartPose.offsetAndRotation(-0.6F, -1.4F, -3.6F, 0.5236F, 0.0F, -0.2793F));
		PartDefinition body_r2 = body.addOrReplaceChild("body_r2", CubeListBuilder.create().texOffs(18, 7).addBox(-0.5F, -1.6F, -1.4F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.3F)),
				PartPose.offsetAndRotation(0.6F, -1.4F, -3.6F, 0.5236F, 0.0F, 0.2793F));
		PartDefinition body_r3 = body.addOrReplaceChild("body_r3", CubeListBuilder.create().texOffs(22, 7).addBox(-0.5F, -0.2F, -1.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.3F)), PartPose.offsetAndRotation(-1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.4189F));
		PartDefinition body_r4 = body.addOrReplaceChild("body_r4", CubeListBuilder.create().texOffs(26, 7).addBox(-0.5F, -0.2F, -1.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.3F)), PartPose.offsetAndRotation(1.0F, 1.0F, 0.0F, 0.0F, 0.0F, -0.4189F));
		PartDefinition body_r5 = body.addOrReplaceChild("body_r5", CubeListBuilder.create().texOffs(30, 7).addBox(-0.5F, -0.2F, -0.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.3F)), PartPose.offsetAndRotation(-1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.4189F));
		PartDefinition body_r6 = body.addOrReplaceChild("body_r6", CubeListBuilder.create().texOffs(34, 7).addBox(-0.5F, -0.2F, -0.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.3F)), PartPose.offsetAndRotation(1.0F, 1.0F, 0.0F, 0.0F, 0.0F, -0.4189F));
		PartDefinition body_r7 = body.addOrReplaceChild("body_r7", CubeListBuilder.create().texOffs(38, 7).addBox(-0.5F, -0.2F, 0.4F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.3F)), PartPose.offsetAndRotation(-1.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.4189F));
		PartDefinition body_r8 = body.addOrReplaceChild("body_r8", CubeListBuilder.create().texOffs(42, 7).addBox(-0.5F, -0.2F, 0.4F, 1.0F, 2.0F, 1.0F, new CubeDeformation(-0.3F)), PartPose.offsetAndRotation(1.0F, 1.0F, 0.0F, 0.0F, 0.0F, -0.4189F));
		PartDefinition wing_r = body.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -0.5F, -0.5F, 4.0F, 1.0F, 6.0F, new CubeDeformation(-0.35F)),
				PartPose.offsetAndRotation(-0.8F, -1.2F, -1.0F, 0.1745F, 0.2094F, 0.0F));
		PartDefinition wing_r2 = wing_r.addOrReplaceChild("wing_r2", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition wing_l = body.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(20, 0).addBox(0.0F, -0.5F, -0.5F, 4.0F, 1.0F, 6.0F, new CubeDeformation(-0.35F)),
				PartPose.offsetAndRotation(0.8F, -1.2F, -1.0F, 0.1745F, -0.2094F, 0.0F));
		PartDefinition wing_l2 = wing_l.addOrReplaceChild("wing_l2", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 64, 48);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}