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
public class ModelPoloniumArmor extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_polonium_armor"), "main");
	public final ModelPart helmet;
	public final ModelPart body;
	public final ModelPart right_arm;
	public final ModelPart left_arm;
	public final ModelPart right_leg;
	public final ModelPart left_leg;
	public final ModelPart right_boot;
	public final ModelPart left_boot;

	public ModelPoloniumArmor(ModelPart root) {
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
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.9F)).texOffs(38, 29).addBox(-5.0F, -9.4F, -5.0F, 4.0F, 7.0F, 2.0F, new CubeDeformation(0.031F)).texOffs(50, 29)
						.addBox(1.0F, -9.4F, -5.0F, 4.0F, 7.0F, 2.0F, new CubeDeformation(0.012F)).texOffs(120, 0).addBox(-0.5F, -10.0F, -6.0F, 1.0F, 11.0F, 2.0F, new CubeDeformation(0.043F)).texOffs(24, 61)
						.addBox(0.9F, -5.6F, -5.8F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.024F)).texOffs(34, 61).addBox(-4.9F, -5.6F, -5.8F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.004F)).texOffs(0, 56)
						.addBox(1.4F, -3.4F, -5.4F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.035F)).texOffs(8, 56).addBox(-4.4F, -3.4F, -5.4F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.016F)).texOffs(16, 56)
						.addBox(-3.8F, -12.6F, -1.96F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.047F)).texOffs(106, 40).addBox(-1.6F, -14.6F, -2.84F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.028F)).texOffs(110, 40)
						.addBox(0.8F, -14.6F, -3.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.009F)).texOffs(20, 56).addBox(2.8F, -12.6F, -2.2F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.04F)).texOffs(44, 61)
						.addBox(-1.6F, -15.8F, -2.84F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.021F)).texOffs(48, 61).addBox(0.8F, -15.8F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.002F)).texOffs(0, 16)
						.addBox(4.7F, -8.4F, -1.0F, 1.0F, 8.0F, 5.0F, new CubeDeformation(0.033F)).texOffs(12, 16).addBox(-5.7F, -8.4F, -1.0F, 1.0F, 8.0F, 5.0F, new CubeDeformation(0.013F)).texOffs(34, 40)
						.addBox(5.2F, -11.6F, 2.6F, 1.0F, 6.0F, 2.0F, new CubeDeformation(0.044F)).texOffs(40, 40).addBox(-6.2F, -11.6F, 2.6F, 1.0F, 6.0F, 2.0F, new CubeDeformation(0.025F)).texOffs(62, 29)
						.addBox(-2.6F, -7.4F, 4.8F, 5.0F, 8.0F, 1.0F, new CubeDeformation(0.006F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition body = partdefinition.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.937F)).texOffs(46, 40).addBox(0.6F, 0.4F, -4.0F, 4.0F, 6.0F, 2.0F, new CubeDeformation(0.018F)).texOffs(58, 40)
						.addBox(-4.6F, 0.4F, -4.0F, 4.0F, 6.0F, 2.0F, new CubeDeformation(0.049F)).texOffs(34, 29).addBox(-0.5F, 0.0F, -4.8F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.03F)).texOffs(112, 56)
						.addBox(1.0F, 6.8F, -3.6F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.011F)).texOffs(120, 56).addBox(-4.0F, 6.8F, -3.6F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.042F)).texOffs(0, 61)
						.addBox(0.8F, 9.2F, -3.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.022F)).texOffs(8, 61).addBox(-3.8F, 9.2F, -3.5F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.003F)).texOffs(0, 49)
						.addBox(-4.8F, 11.0F, -3.1F, 10.0F, 1.0F, 6.0F, new CubeDeformation(0.034F)).texOffs(72, 16).addBox(-3.0F, 0.4F, 2.8F, 6.0F, 9.0F, 2.0F, new CubeDeformation(0.015F)).texOffs(24, 16)
						.addBox(1.2F, 0.0F, 4.0F, 1.0F, 9.0F, 4.0F, new CubeDeformation(0.046F)).texOffs(34, 16).addBox(-2.2F, 0.0F, 4.0F, 1.0F, 9.0F, 4.0F, new CubeDeformation(0.027F)).texOffs(88, 16)
						.addBox(2.8F, 2.6F, 3.6F, 1.0F, 8.0F, 3.0F, new CubeDeformation(0.008F)).texOffs(96, 16).addBox(-3.8F, 2.6F, 3.6F, 1.0F, 8.0F, 3.0F, new CubeDeformation(0.039F)).texOffs(74, 29)
						.addBox(4.4F, 5.2F, 3.2F, 1.0F, 7.0F, 2.0F, new CubeDeformation(0.02F)).texOffs(80, 29).addBox(-5.4F, 5.2F, 3.2F, 1.0F, 7.0F, 2.0F, new CubeDeformation(0.001F)).texOffs(70, 40)
						.addBox(-0.5F, 1.0F, 4.6F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.031F)).texOffs(96, 56).addBox(3.0F, -3.0F, -3.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.012F)).texOffs(104, 56)
						.addBox(-6.0F, -3.0F, -3.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.043F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm",
				CubeListBuilder.create().texOffs(56, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.864F)).texOffs(86, 29).addBox(-5.2F, -4.6F, -3.0F, 5.0F, 3.0F, 6.0F, new CubeDeformation(0.005F)).texOffs(108, 29)
						.addBox(-6.4F, -6.6F, -2.2F, 2.0F, 5.0F, 4.0F, new CubeDeformation(0.036F)).texOffs(32, 49).addBox(-7.2F, -9.4F, -1.4F, 1.0F, 5.0F, 2.0F, new CubeDeformation(0.017F)).texOffs(52, 61)
						.addBox(-7.3F, -10.4F, -0.9F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.048F)).texOffs(38, 49).addBox(-5.6F, -1.6F, -2.4F, 3.0F, 2.0F, 5.0F, new CubeDeformation(0.029F)).texOffs(104, 16)
						.addBox(-4.4F, 3.6F, -2.8F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.01F)).texOffs(0, 29).addBox(-5.6F, 1.4F, -1.0F, 1.0F, 9.0F, 2.0F, new CubeDeformation(0.04F)).texOffs(112, 49)
						.addBox(-6.0F, 4.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.021F)),
				PartPose.offset(-5.0F, 2.0F, 0.0F));
		PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm",
				CubeListBuilder.create().texOffs(72, 0).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.842F)).texOffs(0, 40).addBox(0.2F, -4.6F, -3.0F, 5.0F, 3.0F, 6.0F, new CubeDeformation(0.033F)).texOffs(22, 40)
						.addBox(4.4F, -6.6F, -2.2F, 2.0F, 5.0F, 4.0F, new CubeDeformation(0.014F)).texOffs(54, 49).addBox(6.2F, -9.4F, -1.4F, 1.0F, 5.0F, 2.0F, new CubeDeformation(0.045F)).texOffs(56, 61)
						.addBox(6.3F, -10.4F, -0.9F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.026F)).texOffs(60, 49).addBox(2.6F, -1.6F, -2.4F, 3.0F, 2.0F, 5.0F, new CubeDeformation(0.007F)).texOffs(6, 29)
						.addBox(-0.6F, 3.6F, -2.8F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.038F)).texOffs(28, 29).addBox(4.6F, 1.4F, -1.0F, 1.0F, 9.0F, 2.0F, new CubeDeformation(0.019F)).texOffs(116, 49)
						.addBox(5.0F, 4.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.05F)),
				PartPose.offset(5.0F, 2.0F, 0.0F));
		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg",
				CubeListBuilder.create().texOffs(88, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.49F)).texOffs(44, 16).addBox(-3.2F, 0.0F, -2.6F, 2.0F, 8.0F, 5.0F, new CubeDeformation(0.011F)).texOffs(76, 49)
						.addBox(-1.8F, 2.0F, -3.4F, 4.0F, 6.0F, 1.0F, new CubeDeformation(0.042F)).texOffs(120, 49).addBox(-0.6F, 3.6F, -4.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.023F)).texOffs(16, 61)
						.addBox(-3.8F, 5.0F, -0.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.004F)),
				PartPose.offset(-1.9F, 12.0F, 0.0F));
		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(104, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.495F)).texOffs(58, 16).addBox(1.2F, 0.0F, -2.6F, 2.0F, 8.0F, 5.0F, new CubeDeformation(0.016F)).texOffs(86, 49)
						.addBox(-2.2F, 2.0F, -3.4F, 4.0F, 6.0F, 1.0F, new CubeDeformation(0.047F)).texOffs(124, 49).addBox(-0.4F, 3.6F, -4.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.028F)).texOffs(20, 61)
						.addBox(2.8F, 5.0F, -0.6F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.009F)),
				PartPose.offset(1.9F, 12.0F, 0.0F));
		PartDefinition right_boot = partdefinition.addOrReplaceChild("right_boot",
				CubeListBuilder.create().texOffs(74, 40).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.939F)).texOffs(24, 56).addBox(-2.6F, 6.0F, -3.4F, 5.0F, 3.0F, 2.0F, new CubeDeformation(0.02F)).texOffs(38, 56)
						.addBox(-2.2F, 10.6F, -5.4F, 4.0F, 2.0F, 3.0F, new CubeDeformation(0.001F)).texOffs(52, 56).addBox(-0.6F, 9.4F, -6.0F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.032F)).texOffs(96, 49)
						.addBox(-3.6F, 7.4F, 0.6F, 1.0F, 4.0F, 3.0F, new CubeDeformation(0.013F)).texOffs(60, 61).addBox(-3.9F, 8.0F, 1.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.044F)),
				PartPose.offset(-1.9F, 12.0F, 0.0F));
		PartDefinition left_boot = partdefinition.addOrReplaceChild("left_boot",
				CubeListBuilder.create().texOffs(90, 40).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.925F)).texOffs(60, 56).addBox(-2.4F, 6.0F, -3.4F, 5.0F, 3.0F, 2.0F, new CubeDeformation(0.006F)).texOffs(74, 56)
						.addBox(-1.8F, 10.6F, -5.4F, 4.0F, 2.0F, 3.0F, new CubeDeformation(0.037F)).texOffs(88, 56).addBox(-0.4F, 9.4F, -6.0F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.018F)).texOffs(104, 49)
						.addBox(2.6F, 7.4F, 0.6F, 1.0F, 4.0F, 3.0F, new CubeDeformation(0.048F)).texOffs(64, 61).addBox(2.9F, 8.0F, 1.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.029F)),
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