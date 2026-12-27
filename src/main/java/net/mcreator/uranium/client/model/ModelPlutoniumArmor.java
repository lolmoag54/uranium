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
public class ModelPlutoniumArmor extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_plutonium_armor"), "main");
	public final ModelPart helmet;
	public final ModelPart body;
	public final ModelPart right_arm;
	public final ModelPart left_arm;
	public final ModelPart right_leg;
	public final ModelPart left_leg;
	public final ModelPart right_boot;
	public final ModelPart left_boot;

	public ModelPlutoniumArmor(ModelPart root) {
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
				CubeListBuilder.create().texOffs(10, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(1.0F)).texOffs(0, 78).addBox(-5.6F, -9.2F, -5.8F, 11.0F, 3.0F, 5.0F, new CubeDeformation(0.031F)).texOffs(18, 33)
						.addBox(-2.0F, -10.4F, -5.0F, 4.0F, 2.0F, 10.0F, new CubeDeformation(0.012F)).texOffs(0, 106).addBox(-4.4F, -5.8F, -5.9F, 9.0F, 2.0F, 1.0F, new CubeDeformation(0.043F)).texOffs(0, 94)
						.addBox(-3.0F, -3.2F, -6.8F, 6.0F, 4.0F, 3.0F, new CubeDeformation(0.024F)).texOffs(18, 94).addBox(2.9F, -3.6F, -6.0F, 2.0F, 4.0F, 3.0F, new CubeDeformation(0.004F)).texOffs(28, 94)
						.addBox(-4.9F, -3.6F, -6.0F, 2.0F, 4.0F, 3.0F, new CubeDeformation(0.035F)).texOffs(20, 106).addBox(-1.0F, -2.4F, -7.3F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.016F)).texOffs(46, 33)
						.addBox(5.0F, -8.0F, -2.4F, 1.0F, 6.0F, 6.0F, new CubeDeformation(0.047F)).texOffs(60, 33).addBox(-6.0F, -8.0F, -2.4F, 1.0F, 6.0F, 6.0F, new CubeDeformation(0.028F)).texOffs(90, 58)
						.addBox(5.8F, -11.0F, -1.6F, 1.0F, 8.0F, 2.0F, new CubeDeformation(0.009F)).texOffs(96, 58).addBox(-6.8F, -11.0F, -1.6F, 1.0F, 8.0F, 2.0F, new CubeDeformation(0.04F)).texOffs(74, 33)
						.addBox(5.8F, -13.0F, 1.2F, 1.0F, 10.0F, 2.0F, new CubeDeformation(0.021F)).texOffs(80, 33).addBox(-6.8F, -13.0F, 1.2F, 1.0F, 10.0F, 2.0F, new CubeDeformation(0.002F)).texOffs(86, 106)
						.addBox(6.0F, -14.0F, 1.7F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.033F)).texOffs(90, 106).addBox(-7.0F, -14.0F, 1.7F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.013F)).texOffs(38, 94)
						.addBox(-3.4F, -7.0F, 4.8F, 7.0F, 6.0F, 1.0F, new CubeDeformation(0.044F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition body = partdefinition.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(42, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(1.025F)).texOffs(32, 78).addBox(0.2F, 0.4F, -4.8F, 5.0F, 6.0F, 2.0F, new CubeDeformation(0.006F)).texOffs(46, 78)
						.addBox(-5.2F, 0.4F, -4.8F, 5.0F, 6.0F, 2.0F, new CubeDeformation(0.037F)).texOffs(60, 78).addBox(-3.0F, 0.8F, -5.6F, 6.0F, 6.0F, 2.0F, new CubeDeformation(0.018F)).texOffs(86, 94)
						.addBox(-2.0F, 1.8F, -6.3F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.049F)).texOffs(106, 101).addBox(-4.6F, 6.8F, -4.2F, 9.0F, 2.0F, 2.0F, new CubeDeformation(0.03F)).texOffs(26, 106)
						.addBox(-3.6F, 9.2F, -3.8F, 7.0F, 2.0F, 1.0F, new CubeDeformation(0.011F)).texOffs(0, 69).addBox(-4.8F, 10.8F, -3.3F, 10.0F, 2.0F, 7.0F, new CubeDeformation(0.042F)).texOffs(86, 33)
						.addBox(-6.0F, -2.2F, -4.4F, 12.0F, 3.0F, 9.0F, new CubeDeformation(0.022F)).texOffs(76, 78).addBox(-5.4F, -2.8F, -3.6F, 11.0F, 1.0F, 7.0F, new CubeDeformation(0.003F)).texOffs(60, 46)
						.addBox(-3.6F, 0.6F, 2.8F, 7.0F, 9.0F, 2.0F, new CubeDeformation(0.034F)).texOffs(32, 17).addBox(-4.2F, -0.2F, 4.4F, 1.0F, 9.0F, 4.0F, new CubeDeformation(0.015F)).texOffs(16, 17)
						.addBox(-2.2F, -1.6F, 4.4F, 1.0F, 11.0F, 3.0F, new CubeDeformation(0.046F)).texOffs(0, 0).addBox(-0.5F, -3.0F, 4.4F, 1.0F, 13.0F, 4.0F, new CubeDeformation(0.027F)).texOffs(24, 17)
						.addBox(1.2F, -1.6F, 4.4F, 1.0F, 11.0F, 3.0F, new CubeDeformation(0.008F)).texOffs(42, 17).addBox(3.2F, -0.2F, 4.4F, 1.0F, 9.0F, 4.0F, new CubeDeformation(0.039F)).texOffs(34, 69)
						.addBox(4.2F, -4.0F, 3.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.02F)).texOffs(42, 69).addBox(-6.2F, -4.0F, 3.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.001F)).texOffs(42, 106)
						.addBox(4.6F, -5.2F, 3.4F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.031F)).texOffs(46, 106).addBox(-5.6F, -5.2F, 3.4F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.012F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm",
				CubeListBuilder.create().texOffs(66, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.963F)).texOffs(0, 46).addBox(-6.6F, -5.0F, -4.2F, 7.0F, 4.0F, 8.0F, new CubeDeformation(0.024F)).texOffs(78, 46)
						.addBox(-7.0F, -1.8F, -4.4F, 6.0F, 2.0F, 9.0F, new CubeDeformation(0.005F)).texOffs(110, 94).addBox(-7.2F, -4.0F, -1.6F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.036F)).texOffs(118, 94)
						.addBox(-5.6F, -8.0F, -3.2F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.017F)).texOffs(0, 101).addBox(-5.6F, -8.0F, -0.6F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.048F)).texOffs(10, 101)
						.addBox(-5.6F, -8.0F, 2.0F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.029F)).texOffs(52, 17).addBox(-5.0F, 3.2F, -3.4F, 5.0F, 6.0F, 7.0F, new CubeDeformation(0.01F)).texOffs(54, 94)
						.addBox(-5.7F, 4.2F, -1.6F, 1.0F, 4.0F, 3.0F, new CubeDeformation(0.04F)).texOffs(0, 86).addBox(-5.2F, 8.6F, -3.6F, 6.0F, 1.0F, 7.0F, new CubeDeformation(0.021F)).texOffs(26, 86)
						.addBox(-4.4F, 0.8F, -3.0F, 4.0F, 2.0F, 6.0F, new CubeDeformation(0.002F)),
				PartPose.offset(-5.0F, 2.0F, 0.0F));
		PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm",
				CubeListBuilder.create().texOffs(82, 0).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.953F)).texOffs(30, 46).addBox(-0.4F, -5.0F, -4.2F, 7.0F, 4.0F, 8.0F, new CubeDeformation(0.014F)).texOffs(0, 58)
						.addBox(1.0F, -1.8F, -4.4F, 6.0F, 2.0F, 9.0F, new CubeDeformation(0.045F)).texOffs(20, 101).addBox(6.2F, -4.0F, -1.6F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.026F)).texOffs(28, 101)
						.addBox(1.6F, -8.0F, -3.2F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.007F)).texOffs(38, 101).addBox(1.6F, -8.0F, -0.6F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.038F)).texOffs(48, 101)
						.addBox(1.6F, -8.0F, 2.0F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.019F)).texOffs(76, 17).addBox(0.0F, 3.2F, -3.4F, 5.0F, 6.0F, 7.0F, new CubeDeformation(0.05F)).texOffs(62, 94)
						.addBox(4.7F, 4.2F, -1.6F, 1.0F, 4.0F, 3.0F, new CubeDeformation(0.03F)).texOffs(46, 86).addBox(-0.8F, 8.6F, -3.6F, 6.0F, 1.0F, 7.0F, new CubeDeformation(0.011F)).texOffs(72, 86)
						.addBox(0.4F, 0.8F, -3.0F, 4.0F, 2.0F, 6.0F, new CubeDeformation(0.042F)),
				PartPose.offset(5.0F, 2.0F, 0.0F));
		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg",
				CubeListBuilder.create().texOffs(98, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.523F)).texOffs(100, 17).addBox(-3.9F, 0.2F, -3.1F, 3.0F, 7.0F, 6.0F, new CubeDeformation(0.004F)).texOffs(70, 94)
						.addBox(-4.3F, 1.4F, -1.6F, 1.0F, 4.0F, 3.0F, new CubeDeformation(0.035F)).texOffs(58, 101).addBox(-1.8F, 0.8F, -3.6F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.016F)).texOffs(68, 101)
						.addBox(-2.5F, 5.0F, -4.2F, 5.0F, 3.0F, 2.0F, new CubeDeformation(0.047F)).texOffs(94, 106).addBox(-1.0F, 5.8F, -4.8F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.028F)),
				PartPose.offset(-1.9F, 12.0F, 0.0F));
		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(0, 17).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.509F)).texOffs(0, 33).addBox(0.9F, 0.2F, -3.1F, 3.0F, 7.0F, 6.0F, new CubeDeformation(0.039F)).texOffs(78, 94)
						.addBox(3.3F, 1.4F, -1.6F, 1.0F, 4.0F, 3.0F, new CubeDeformation(0.02F)).texOffs(82, 101).addBox(-2.2F, 0.8F, -3.6F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.001F)).texOffs(92, 101)
						.addBox(-2.5F, 5.0F, -4.2F, 5.0F, 3.0F, 2.0F, new CubeDeformation(0.032F)).texOffs(100, 106).addBox(-1.0F, 5.8F, -4.8F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.013F)),
				PartPose.offset(1.9F, 12.0F, 0.0F));
		PartDefinition right_boot = partdefinition.addOrReplaceChild("right_boot",
				CubeListBuilder.create().texOffs(92, 86).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(1.044F)).texOffs(50, 69).addBox(-3.3F, 6.8F, -3.3F, 6.0F, 2.0F, 7.0F, new CubeDeformation(0.025F)).texOffs(30, 58)
						.addBox(-3.0F, 10.2F, -5.4F, 6.0F, 2.0F, 9.0F, new CubeDeformation(0.006F)).texOffs(50, 106).addBox(-2.2F, 9.0F, -5.0F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.037F)).texOffs(98, 94)
						.addBox(-4.0F, 7.6F, -0.6F, 1.0F, 4.0F, 2.0F, new CubeDeformation(0.018F)).texOffs(62, 106).addBox(-1.0F, 8.9F, 3.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.048F)),
				PartPose.offset(-1.9F, 12.0F, 0.0F));
		PartDefinition left_boot = partdefinition.addOrReplaceChild("left_boot",
				CubeListBuilder.create().texOffs(108, 86).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(1.029F)).texOffs(76, 69).addBox(-2.7F, 6.8F, -3.3F, 6.0F, 2.0F, 7.0F, new CubeDeformation(0.01F)).texOffs(60, 58)
						.addBox(-3.0F, 10.2F, -5.4F, 6.0F, 2.0F, 9.0F, new CubeDeformation(0.041F)).texOffs(68, 106).addBox(-1.8F, 9.0F, -5.0F, 4.0F, 1.0F, 2.0F, new CubeDeformation(0.022F)).texOffs(104, 94)
						.addBox(3.0F, 7.6F, -0.6F, 1.0F, 4.0F, 2.0F, new CubeDeformation(0.003F)).texOffs(80, 106).addBox(-1.0F, 8.9F, 3.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.034F)),
				PartPose.offset(1.9F, 12.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}