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
public class ModelYellowcakeSlime extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_yellowcake_slime"), "main");
	public final ModelPart slime;
	public final ModelPart body;
	public final ModelPart face;
	public final ModelPart hat;

	public ModelYellowcakeSlime(ModelPart root) {
		super(root);
		this.slime = root.getChild("slime");
		this.body = this.slime.getChild("body");
		this.face = this.body.getChild("face");
		this.hat = this.body.getChild("hat");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition slime = partdefinition.addOrReplaceChild("slime", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = slime.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -11.0F, -7.0F, 14.0F, 11.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(56, 25).addBox(-6.0F, -13.0F, -6.0F, 12.0F, 3.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(0, 25)
						.addBox(-8.0F, -9.0F, -6.0F, 16.0F, 8.0F, 12.0F, new CubeDeformation(-0.1F)).texOffs(56, 0).addBox(-6.0F, -9.0F, -8.0F, 12.0F, 8.0F, 16.0F, new CubeDeformation(-0.04F)).texOffs(112, 0)
						.addBox(-9.0F, -7.0F, 1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(120, 0).addBox(8.0F, -4.0F, -3.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(104, 25)
						.addBox(3.0F, -3.0F, 8.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(112, 25).addBox(-4.0F, -10.0F, 7.6F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition face = body.addOrReplaceChild("face",
				CubeListBuilder.create().texOffs(120, 25).addBox(-4.0F, -3.0F, -0.6F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(116, 45).addBox(2.0F, -3.0F, -0.6F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(0, 56)
						.addBox(-2.5F, 1.4F, -0.6F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(122, 45).addBox(-3.6F, -2.8F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(12, 56)
						.addBox(2.4F, -2.8F, -1.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(0.0F, -6.0F, -8.0F));
		PartDefinition hat = body.addOrReplaceChild("hat",
				CubeListBuilder.create().texOffs(58, 45).addBox(-4.0F, -2.0F, -3.0F, 8.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 45).addBox(-3.0F, -2.0F, -4.0F, 6.0F, 3.0F, 8.0F, new CubeDeformation(0.06F)).texOffs(86, 45)
						.addBox(-4.5F, 0.4F, -3.0F, 9.0F, 1.0F, 6.0F, new CubeDeformation(0.06F)).texOffs(28, 45).addBox(-3.0F, 0.4F, -4.5F, 6.0F, 1.0F, 9.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(1.0F, -13.0F, 0.0F, 0.1396F, 0.3491F, -0.1745F));
		return LayerDefinition.create(meshdefinition, 128, 96);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}