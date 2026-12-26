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
public class ModelUraniumArmor extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_uranium_armor"), "main");
	public final ModelPart helmet;
	public final ModelPart body;
	public final ModelPart right_arm;
	public final ModelPart left_arm;
	public final ModelPart right_leg;
	public final ModelPart left_leg;
	public final ModelPart right_boot;
	public final ModelPart left_boot;

	public ModelUraniumArmor(ModelPart root) {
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
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(1.0F)).texOffs(56, 52).addBox(-5.6F, -9.0F, -5.4F, 11.0F, 3.0F, 6.0F, new CubeDeformation(0.031F)).texOffs(76, 79)
						.addBox(-4.4F, -5.8F, -5.9F, 9.0F, 3.0F, 1.0F, new CubeDeformation(0.012F)).texOffs(80, 71).addBox(-3.4F, -2.4F, -6.4F, 7.0F, 3.0F, 3.0F, new CubeDeformation(0.043F)).texOffs(44, 30)
						.addBox(-3.2F, -11.0F, -2.25F, 1.0F, 2.0F, 8.0F, new CubeDeformation(0.024F)).texOffs(62, 30).addBox(-0.7F, -11.0F, -3.5F, 1.0F, 2.0F, 8.0F, new CubeDeformation(0.004F)).texOffs(80, 30)
						.addBox(1.8F, -11.0F, -2.45F, 1.0F, 2.0F, 8.0F, new CubeDeformation(0.035F)).texOffs(28, 79).addBox(-4.0F, -9.8F, 3.0F, 8.0F, 3.0F, 2.0F, new CubeDeformation(0.016F)).texOffs(98, 30)
						.addBox(4.6F, -6.0F, -2.4F, 2.0F, 5.0F, 5.0F, new CubeDeformation(0.047F)).texOffs(112, 30).addBox(-6.6F, -6.0F, -2.4F, 2.0F, 5.0F, 5.0F, new CubeDeformation(0.028F)).texOffs(48, 79)
						.addBox(5.0F, -2.4F, -5.0F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.009F)).texOffs(56, 79).addBox(-6.0F, -2.4F, -5.0F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.04F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition body = partdefinition.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(1.021F)).texOffs(36, 62).addBox(-4.4F, 0.6F, -4.6F, 9.0F, 6.0F, 2.0F, new CubeDeformation(0.002F)).texOffs(100, 71)
						.addBox(-2.5F, 1.0F, -5.4F, 5.0F, 5.0F, 1.0F, new CubeDeformation(0.033F)).texOffs(96, 79).addBox(-4.8F, 6.8F, -4.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.013F)).texOffs(42, 85)
						.addBox(-3.4F, 9.2F, -3.7F, 7.0F, 2.0F, 1.0F, new CubeDeformation(0.044F)).texOffs(88, 16).addBox(-4.4F, -0.4F, 2.8F, 9.0F, 9.0F, 3.0F, new CubeDeformation(0.025F)).texOffs(90, 52)
						.addBox(-3.4F, 0.4F, 5.0F, 1.0F, 7.0F, 2.0F, new CubeDeformation(0.006F)).texOffs(96, 52).addBox(-0.5F, 0.4F, 5.0F, 1.0F, 7.0F, 2.0F, new CubeDeformation(0.037F)).texOffs(102, 52)
						.addBox(2.4F, 0.4F, 5.0F, 1.0F, 7.0F, 2.0F, new CubeDeformation(0.018F)).texOffs(58, 85).addBox(-4.8F, 1.8F, 5.4F, 10.0F, 1.0F, 1.0F, new CubeDeformation(0.049F)).texOffs(80, 85)
						.addBox(-4.8F, 5.6F, 5.4F, 10.0F, 1.0F, 1.0F, new CubeDeformation(0.03F)).texOffs(112, 71).addBox(3.4F, -4.6F, 3.2F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.011F)).texOffs(116, 71)
						.addBox(-4.4F, -4.6F, 3.2F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.042F)).texOffs(0, 62).addBox(-5.4F, -1.0F, -3.6F, 11.0F, 2.0F, 7.0F, new CubeDeformation(0.022F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm",
				CubeListBuilder.create().texOffs(56, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.923F)).texOffs(0, 16).addBox(-6.4F, -4.4F, -4.0F, 6.0F, 6.0F, 8.0F, new CubeDeformation(0.034F)).texOffs(0, 42)
						.addBox(-6.8F, -3.4F, -4.4F, 7.0F, 1.0F, 9.0F, new CubeDeformation(0.015F)).texOffs(32, 42).addBox(-6.8F, -0.6F, -4.4F, 7.0F, 1.0F, 9.0F, new CubeDeformation(0.046F)).texOffs(120, 79)
						.addBox(-7.2F, -2.4F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.027F)).texOffs(0, 30).addBox(-4.8F, 3.6F, -3.2F, 5.0F, 6.0F, 6.0F, new CubeDeformation(0.008F)).texOffs(64, 71)
						.addBox(-5.4F, 4.6F, -1.6F, 1.0F, 4.0F, 3.0F, new CubeDeformation(0.039F)).texOffs(58, 62).addBox(-5.0F, 8.4F, -3.4F, 5.0F, 1.0F, 7.0F, new CubeDeformation(0.02F)),
				PartPose.offset(-5.0F, 2.0F, 0.0F));
		PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm",
				CubeListBuilder.create().texOffs(72, 0).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.921F)).texOffs(28, 16).addBox(0.4F, -4.4F, -4.0F, 6.0F, 6.0F, 8.0F, new CubeDeformation(0.031F)).texOffs(64, 42)
						.addBox(-0.2F, -3.4F, -4.4F, 7.0F, 1.0F, 9.0F, new CubeDeformation(0.012F)).texOffs(96, 42).addBox(-0.2F, -0.6F, -4.4F, 7.0F, 1.0F, 9.0F, new CubeDeformation(0.043F)).texOffs(0, 85)
						.addBox(6.2F, -2.4F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.024F)).texOffs(22, 30).addBox(-0.2F, 3.6F, -3.2F, 5.0F, 6.0F, 6.0F, new CubeDeformation(0.005F)).texOffs(72, 71)
						.addBox(4.4F, 4.6F, -1.6F, 1.0F, 4.0F, 3.0F, new CubeDeformation(0.036F)).texOffs(82, 62).addBox(0.0F, 8.4F, -3.4F, 5.0F, 1.0F, 7.0F, new CubeDeformation(0.017F)),
				PartPose.offset(5.0F, 2.0F, 0.0F));
		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg",
				CubeListBuilder.create().texOffs(88, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.548F)).texOffs(56, 16).addBox(-3.8F, 0.6F, -2.8F, 2.0F, 7.0F, 6.0F, new CubeDeformation(0.029F)).texOffs(64, 79)
						.addBox(-4.2F, 2.0F, -1.0F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.01F)).texOffs(0, 79).addBox(-2.6F, 4.4F, -4.0F, 5.0F, 4.0F, 2.0F, new CubeDeformation(0.04F)).texOffs(102, 85)
						.addBox(-2.2F, 5.6F, -4.6F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.021F)),
				PartPose.offset(-1.9F, 12.0F, 0.0F));
		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(104, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.502F)).texOffs(72, 16).addBox(1.8F, 0.6F, -2.8F, 2.0F, 7.0F, 6.0F, new CubeDeformation(0.033F)).texOffs(70, 79)
						.addBox(3.2F, 2.0F, -1.0F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.014F)).texOffs(14, 79).addBox(-2.4F, 4.4F, -4.0F, 5.0F, 4.0F, 2.0F, new CubeDeformation(0.045F)).texOffs(112, 85)
						.addBox(-1.8F, 5.6F, -4.6F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.026F)),
				PartPose.offset(1.9F, 12.0F, 0.0F));
		PartDefinition right_boot = partdefinition.addOrReplaceChild("right_boot",
				CubeListBuilder.create().texOffs(106, 62).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(1.007F)).texOffs(0, 71).addBox(-3.2F, 6.8F, -3.2F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.038F)).texOffs(0, 52)
						.addBox(-3.0F, 10.0F, -5.2F, 6.0F, 2.0F, 8.0F, new CubeDeformation(0.019F)).texOffs(6, 85).addBox(-3.1F, 9.4F, -5.3F, 6.0F, 1.0F, 3.0F, new CubeDeformation(0.05F)).texOffs(122, 85)
						.addBox(-1.0F, 8.8F, -3.6F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.03F)),
				PartPose.offset(-1.9F, 12.0F, 0.0F));
		PartDefinition left_boot = partdefinition.addOrReplaceChild("left_boot",
				CubeListBuilder.create().texOffs(24, 71).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(1.011F)).texOffs(40, 71).addBox(-2.8F, 6.8F, -3.2F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.042F)).texOffs(28, 52)
						.addBox(-3.0F, 10.0F, -5.2F, 6.0F, 2.0F, 8.0F, new CubeDeformation(0.023F)).texOffs(24, 85).addBox(-2.9F, 9.4F, -5.3F, 6.0F, 1.0F, 3.0F, new CubeDeformation(0.004F)).texOffs(0, 89)
						.addBox(-1.0F, 8.8F, -3.6F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.035F)),
				PartPose.offset(1.9F, 12.0F, 0.0F));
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