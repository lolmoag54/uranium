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
public class ModelThoriumArmor extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_thorium_armor"), "main");
	public final ModelPart helmet;
	public final ModelPart body;
	public final ModelPart right_arm;
	public final ModelPart left_arm;
	public final ModelPart right_leg;
	public final ModelPart left_leg;
	public final ModelPart right_boot;
	public final ModelPart left_boot;

	public ModelThoriumArmor(ModelPart root) {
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
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.9F)).texOffs(28, 16).addBox(-5.0F, -9.4F, -5.2F, 10.0F, 2.0F, 11.0F, new CubeDeformation(0.031F)).texOffs(0, 16)
						.addBox(-1.0F, -10.8F, -5.6F, 2.0F, 3.0F, 12.0F, new CubeDeformation(0.012F)).texOffs(14, 31).addBox(-0.5F, -11.4F, -4.6F, 1.0F, 1.0F, 9.0F, new CubeDeformation(0.043F)).texOffs(44, 73)
						.addBox(-4.0F, -5.6F, -5.7F, 8.0F, 2.0F, 1.0F, new CubeDeformation(0.024F)).texOffs(104, 60).addBox(-1.0F, -4.0F, -6.0F, 2.0F, 5.0F, 1.0F, new CubeDeformation(0.004F)).texOffs(34, 67)
						.addBox(1.6F, -3.4F, -5.6F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.035F)).texOffs(42, 67).addBox(-4.6F, -3.4F, -5.6F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.016F)).texOffs(34, 31)
						.addBox(5.0F, -7.0F, -2.0F, 1.0F, 5.0F, 5.0F, new CubeDeformation(0.047F)).texOffs(46, 31).addBox(-6.0F, -7.0F, -2.0F, 1.0F, 5.0F, 5.0F, new CubeDeformation(0.028F)).texOffs(58, 31)
						.addBox(5.8F, -10.6F, -0.6F, 1.0F, 7.0F, 3.0F, new CubeDeformation(0.009F)).texOffs(66, 31).addBox(-6.8F, -10.6F, -0.6F, 1.0F, 7.0F, 3.0F, new CubeDeformation(0.04F)).texOffs(110, 60)
						.addBox(5.9F, -13.6F, 0.6F, 1.0F, 4.0F, 2.0F, new CubeDeformation(0.021F)).texOffs(116, 60).addBox(-6.9F, -13.6F, 0.6F, 1.0F, 4.0F, 2.0F, new CubeDeformation(0.002F)).texOffs(62, 73)
						.addBox(6.0F, -15.0F, 1.1F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.033F)).texOffs(66, 73).addBox(-7.0F, -15.0F, 1.1F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.013F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition body = partdefinition.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(0.944F)).texOffs(80, 52).addBox(0.4F, 0.8F, -4.2F, 4.0F, 5.0F, 2.0F, new CubeDeformation(0.025F)).texOffs(92, 52)
						.addBox(-4.4F, 0.8F, -4.2F, 4.0F, 5.0F, 2.0F, new CubeDeformation(0.006F)).texOffs(0, 67).addBox(-2.5F, 2.0F, -5.0F, 5.0F, 5.0F, 1.0F, new CubeDeformation(0.037F)).texOffs(78, 73)
						.addBox(-3.4F, 7.4F, -3.8F, 7.0F, 1.0F, 1.0F, new CubeDeformation(0.018F)).texOffs(94, 73).addBox(-3.0F, 9.2F, -3.7F, 6.0F, 1.0F, 1.0F, new CubeDeformation(0.049F)).texOffs(0, 52)
						.addBox(-4.8F, 10.8F, -3.2F, 10.0F, 2.0F, 6.0F, new CubeDeformation(0.03F)).texOffs(74, 31).addBox(-3.4F, 0.8F, 2.8F, 7.0F, 8.0F, 2.0F, new CubeDeformation(0.011F)).texOffs(32, 52)
						.addBox(1.0F, 1.6F, 4.6F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.042F)).texOffs(40, 52).addBox(-3.0F, 1.6F, 4.6F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.022F)).texOffs(70, 73)
						.addBox(1.5F, -0.6F, 5.1F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.003F)).texOffs(74, 73).addBox(-2.5F, -0.6F, 5.1F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.034F)).texOffs(12, 67)
						.addBox(-1.0F, 2.4F, 4.6F, 2.0F, 5.0F, 1.0F, new CubeDeformation(0.015F)).texOffs(26, 42).addBox(-5.0F, -1.0F, -3.0F, 10.0F, 2.0F, 7.0F, new CubeDeformation(0.046F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm",
				CubeListBuilder.create().texOffs(56, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.847F)).texOffs(92, 31).addBox(-5.4F, -4.0F, -3.4F, 6.0F, 3.0F, 7.0F, new CubeDeformation(0.008F)).texOffs(60, 42)
						.addBox(-6.2F, -1.6F, -3.0F, 5.0F, 3.0F, 6.0F, new CubeDeformation(0.039F)).texOffs(104, 52).addBox(-4.4F, -7.6F, -1.6F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.02F)).texOffs(16, 73)
						.addBox(-3.9F, -9.0F, -1.1F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.001F)).texOffs(70, 16).addBox(-4.4F, 4.2F, -3.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.031F)).texOffs(24, 73)
						.addBox(-5.0F, 5.6F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.012F)).texOffs(0, 60).addBox(-4.7F, 3.4F, -3.2F, 5.0F, 1.0F, 6.0F, new CubeDeformation(0.043F)),
				PartPose.offset(-5.0F, 2.0F, 0.0F));
		PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm",
				CubeListBuilder.create().texOffs(72, 0).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.844F)).texOffs(0, 42).addBox(-0.6F, -4.0F, -3.4F, 6.0F, 3.0F, 7.0F, new CubeDeformation(0.005F)).texOffs(82, 42)
						.addBox(1.2F, -1.6F, -3.0F, 5.0F, 3.0F, 6.0F, new CubeDeformation(0.036F)).texOffs(22, 60).addBox(1.4F, -7.6F, -1.6F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.017F)).texOffs(30, 73)
						.addBox(1.9F, -9.0F, -1.1F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.048F)).texOffs(92, 16).addBox(-0.6F, 4.2F, -3.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.029F)).texOffs(38, 73)
						.addBox(4.0F, 5.6F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.01F)).texOffs(34, 60).addBox(-0.3F, 3.4F, -3.2F, 5.0F, 1.0F, 6.0F, new CubeDeformation(0.04F)),
				PartPose.offset(5.0F, 2.0F, 0.0F));
		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg",
				CubeListBuilder.create().texOffs(88, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.481F)).texOffs(114, 16).addBox(-3.4F, 0.4F, -2.6F, 2.0F, 6.0F, 5.0F, new CubeDeformation(0.002F)).texOffs(50, 67)
						.addBox(-2.4F, 0.6F, -3.4F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.033F)).texOffs(60, 67).addBox(-2.6F, 5.2F, -3.8F, 5.0F, 3.0F, 2.0F, new CubeDeformation(0.014F)).texOffs(108, 73)
						.addBox(-0.9F, 6.0F, -4.4F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.045F)),
				PartPose.offset(-1.9F, 12.0F, 0.0F));
		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(104, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.486F)).texOffs(0, 31).addBox(1.4F, 0.4F, -2.6F, 2.0F, 6.0F, 5.0F, new CubeDeformation(0.007F)).texOffs(74, 67)
						.addBox(-1.6F, 0.6F, -3.4F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.038F)).texOffs(84, 67).addBox(-2.4F, 5.2F, -3.8F, 5.0F, 3.0F, 2.0F, new CubeDeformation(0.019F)).texOffs(114, 73)
						.addBox(-1.1F, 6.0F, -4.4F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.05F)),
				PartPose.offset(1.9F, 12.0F, 0.0F));
		PartDefinition right_boot = partdefinition.addOrReplaceChild("right_boot",
				CubeListBuilder.create().texOffs(48, 52).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.95F)).texOffs(56, 60).addBox(-3.0F, 7.0F, -3.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.011F)).texOffs(98, 67)
						.addBox(-2.4F, 10.4F, -5.0F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.042F)).texOffs(120, 73).addBox(-0.9F, 8.6F, -3.8F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.023F)).texOffs(18, 67)
						.addBox(-3.9F, 7.6F, -0.6F, 1.0F, 3.0F, 3.0F, new CubeDeformation(0.004F)),
				PartPose.offset(-1.9F, 12.0F, 0.0F));
		PartDefinition left_boot = partdefinition.addOrReplaceChild("left_boot",
				CubeListBuilder.create().texOffs(64, 52).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.955F)).texOffs(80, 60).addBox(-3.0F, 7.0F, -3.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.016F)).texOffs(0, 73)
						.addBox(-2.6F, 10.4F, -5.0F, 5.0F, 2.0F, 3.0F, new CubeDeformation(0.047F)).texOffs(0, 78).addBox(-1.1F, 8.6F, -3.8F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.028F)).texOffs(26, 67)
						.addBox(2.9F, 7.6F, -0.6F, 1.0F, 3.0F, 3.0F, new CubeDeformation(0.009F)),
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