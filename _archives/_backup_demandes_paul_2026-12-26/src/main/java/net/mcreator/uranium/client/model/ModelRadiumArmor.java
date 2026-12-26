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
public class ModelRadiumArmor extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_radium_armor"), "main");
	public final ModelPart helmet;
	public final ModelPart body;
	public final ModelPart right_arm;
	public final ModelPart left_arm;
	public final ModelPart right_leg;
	public final ModelPart left_leg;
	public final ModelPart right_boot;
	public final ModelPart left_boot;

	public ModelRadiumArmor(ModelPart root) {
		super(root);
		this.helmet = root.getChild("helmet");
		this.body = root.getChild("body");
		this.right_arm = root.getChild("right_arm");
		this.left_arm = root.getChild("left_arm");
		this.right_leg = root.getChild("right_leg");
		this.left_leg = root.getChild("left_leg");
		this.right_boot = root.getChild("right_boot");
		this.left_boot = root.getChild("left_boot");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition helmet = partdefinition.addOrReplaceChild("helmet",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(1.0F)).texOffs(40, 35).addBox(-4.0F, -6.0F, -5.8F, 8.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(24, 42)
						.addBox(-5.0F, -7.0F, -5.6F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(58, 35).addBox(-1.5F, -2.0F, -6.4F, 3.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(68, 35)
						.addBox(-4.4F, -2.0F, -6.8F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(76, 35).addBox(2.4F, -2.0F, -6.8F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(0, 27)
						.addBox(-6.0F, -6.0F, -2.0F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(10, 27).addBox(5.0F, -6.0F, -2.0F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(48, 16)
						.addBox(-1.0F, -10.0F, -4.0F, 2.0F, 1.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(24, 35).addBox(5.0F, -11.0F, 0.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(48, 42)
						.addBox(5.0F, -12.0F, 0.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition body = partdefinition.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(1.0F)).texOffs(72, 27).addBox(-4.0F, 1.0F, -4.0F, 8.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(84, 35)
						.addBox(-3.0F, 8.0F, -3.6F, 6.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(70, 16).addBox(-3.0F, 1.0F, 3.0F, 6.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(90, 27)
						.addBox(-3.0F, 2.0F, 4.6F, 2.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(96, 27).addBox(1.0F, 2.0F, 4.6F, 2.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(120, 0)
						.addBox(-1.0F, 0.0F, 3.4F, 2.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm",
				CubeListBuilder.create().texOffs(56, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.92F)).texOffs(0, 16).addBox(-5.0F, -4.0F, -3.5F, 5.0F, 4.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(20, 27)
						.addBox(-5.6F, -5.0F, -2.0F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(86, 16).addBox(-5.0F, 4.0F, -2.0F, 1.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(28, 35)
						.addBox(-5.6F, 5.0F, -1.0F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-5.0F, 2.0F, 0.0F));
		PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm",
				CubeListBuilder.create().texOffs(72, 0).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.92F)).texOffs(24, 16).addBox(0.0F, -4.0F, -3.5F, 5.0F, 4.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(30, 27)
						.addBox(4.6F, -5.0F, -2.0F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(96, 16).addBox(4.0F, 4.0F, -2.0F, 1.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(34, 35)
						.addBox(4.6F, 5.0F, -1.0F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(5.0F, 2.0F, 0.0F));
		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg",
				CubeListBuilder.create().texOffs(88, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.5F)).texOffs(106, 16).addBox(-3.2F, 1.0F, -2.0F, 1.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(98, 35)
						.addBox(-2.0F, 4.0F, -3.4F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(52, 42).addBox(-1.0F, 5.0F, -3.9F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-1.9F, 12.0F, 0.0F));
		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(104, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.46F)).texOffs(116, 16).addBox(2.2F, 1.0F, -2.0F, 1.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(108, 35)
						.addBox(-2.0F, 4.0F, -3.4F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(58, 42).addBox(-1.0F, 5.0F, -3.9F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(1.9F, 12.0F, 0.0F));
		PartDefinition right_boot = partdefinition.addOrReplaceChild("right_boot",
				CubeListBuilder.create().texOffs(40, 27).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(1.0F)).texOffs(102, 27).addBox(-3.0F, 6.6F, -3.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.2F)).texOffs(0, 42)
						.addBox(-2.0F, 10.6F, -4.6F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.2F)).texOffs(64, 42).addBox(-1.0F, 8.4F, -3.7F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-1.9F, 12.0F, 0.0F));
		PartDefinition left_boot = partdefinition.addOrReplaceChild("left_boot",
				CubeListBuilder.create().texOffs(56, 27).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.96F)).texOffs(0, 35).addBox(-3.0F, 6.6F, -3.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.16F)).texOffs(12, 42)
						.addBox(-2.0F, 10.6F, -4.6F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.16F)).texOffs(70, 42).addBox(-1.0F, 8.4F, -3.7F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(1.9F, 12.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 64);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}