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
public class ModelInsulatedArmor extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_insulated_armor"), "main");
	public final ModelPart helmet;
	public final ModelPart body;
	public final ModelPart right_arm;
	public final ModelPart left_arm;
	public final ModelPart right_leg;
	public final ModelPart left_leg;
	public final ModelPart right_boot;
	public final ModelPart left_boot;

	public ModelInsulatedArmor(ModelPart root) {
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
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(1.1F)).texOffs(72, 70).addBox(-3.0F, -10.0F, -3.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.031F)).texOffs(104, 85)
						.addBox(-1.5F, -10.8F, -1.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.012F)).texOffs(94, 78).addBox(-4.6F, -6.6F, -6.0F, 9.0F, 5.0F, 1.0F, new CubeDeformation(0.043F)).texOffs(36, 85)
						.addBox(-3.8F, -6.0F, -7.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.024F)).texOffs(46, 85).addBox(0.8F, -6.0F, -7.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.004F)).texOffs(116, 85)
						.addBox(-1.0F, -9.0F, -6.6F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.035F)).texOffs(56, 85).addBox(-2.0F, -2.8F, -6.8F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.016F)).texOffs(44, 61)
						.addBox(5.0F, -6.4F, -1.6F, 2.0F, 4.0F, 4.0F, new CubeDeformation(0.047F)).texOffs(56, 61).addBox(-7.0F, -6.4F, -1.6F, 2.0F, 4.0F, 4.0F, new CubeDeformation(0.028F)).texOffs(96, 70)
						.addBox(2.4F, -1.6F, -6.0F, 2.0F, 2.0F, 5.0F, new CubeDeformation(0.009F)).texOffs(110, 70).addBox(-4.4F, -1.6F, -6.0F, 2.0F, 2.0F, 5.0F, new CubeDeformation(0.04F)).texOffs(0, 78)
						.addBox(-3.0F, -7.0F, 4.8F, 6.0F, 5.0F, 2.0F, new CubeDeformation(0.021F)).texOffs(68, 85).addBox(1.0F, -6.4F, 6.4F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.002F)).texOffs(72, 85)
						.addBox(-2.0F, -6.4F, 6.4F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.033F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition body = partdefinition.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(1.014F)).texOffs(76, 29).addBox(-4.6F, 0.4F, -4.8F, 9.0F, 8.0F, 2.0F, new CubeDeformation(0.044F)).texOffs(16, 78)
						.addBox(-2.5F, 1.6F, -5.8F, 5.0F, 5.0F, 2.0F, new CubeDeformation(0.025F)).texOffs(0, 91).addBox(-3.6F, 9.0F, -4.0F, 7.0F, 2.0F, 2.0F, new CubeDeformation(0.006F)).texOffs(76, 85)
						.addBox(-6.0F, -2.6F, -4.8F, 12.0F, 3.0F, 2.0F, new CubeDeformation(0.037F)).texOffs(0, 85).addBox(-6.0F, -3.4F, 3.0F, 12.0F, 4.0F, 2.0F, new CubeDeformation(0.018F)).texOffs(98, 29)
						.addBox(5.0F, -3.0F, -3.4F, 2.0F, 3.0F, 7.0F, new CubeDeformation(0.049F)).texOffs(0, 41).addBox(-7.0F, -3.0F, -3.4F, 2.0F, 3.0F, 7.0F, new CubeDeformation(0.03F)).texOffs(56, 16)
						.addBox(-6.4F, -0.4F, -5.2F, 13.0F, 1.0F, 11.0F, new CubeDeformation(0.011F)).texOffs(104, 16).addBox(-4.0F, 0.8F, 2.8F, 8.0F, 9.0F, 3.0F, new CubeDeformation(0.042F)).texOffs(0, 29)
						.addBox(0.7F, 0.2F, 5.0F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.022F)).texOffs(12, 29).addBox(-3.7F, 0.2F, 5.0F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.003F)).texOffs(18, 91)
						.addBox(0.5F, 1.2F, 5.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.334F)).texOffs(30, 91).addBox(-3.5F, 1.2F, 5.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.315F)).texOffs(42, 91)
						.addBox(0.5F, 6.6F, 5.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.346F)).texOffs(54, 91).addBox(-3.5F, 6.6F, 5.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.327F)).texOffs(68, 61)
						.addBox(-4.8F, 10.6F, -3.2F, 10.0F, 2.0F, 6.0F, new CubeDeformation(0.008F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm",
				CubeListBuilder.create().texOffs(56, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.989F)).texOffs(0, 16).addBox(-5.8F, -3.8F, -3.8F, 6.0F, 5.0F, 8.0F, new CubeDeformation(0.02F)).texOffs(30, 78)
						.addBox(-6.4F, -3.0F, -2.0F, 1.0F, 3.0F, 4.0F, new CubeDeformation(0.001F)).texOffs(56, 51).addBox(-6.0F, 0.8F, -4.0F, 6.0F, 1.0F, 8.0F, new CubeDeformation(0.031F)).texOffs(18, 41)
						.addBox(-4.8F, 2.6F, -3.4F, 5.0F, 3.0F, 7.0F, new CubeDeformation(0.012F)).texOffs(42, 41).addBox(-4.8F, 6.2F, -3.4F, 5.0F, 3.0F, 7.0F, new CubeDeformation(0.043F)).texOffs(40, 78)
						.addBox(-5.0F, 9.0F, -3.2F, 5.0F, 1.0F, 6.0F, new CubeDeformation(0.024F)).texOffs(28, 85).addBox(-5.4F, 3.6F, -0.6F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.005F)),
				PartPose.offset(-5.0F, 2.0F, 0.0F));
		PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm",
				CubeListBuilder.create().texOffs(72, 0).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.986F)).texOffs(28, 16).addBox(-0.2F, -3.8F, -3.8F, 6.0F, 5.0F, 8.0F, new CubeDeformation(0.017F)).texOffs(62, 78)
						.addBox(5.4F, -3.0F, -2.0F, 1.0F, 3.0F, 4.0F, new CubeDeformation(0.048F)).texOffs(84, 51).addBox(0.0F, 0.8F, -4.0F, 6.0F, 1.0F, 8.0F, new CubeDeformation(0.029F)).texOffs(66, 41)
						.addBox(-0.2F, 2.6F, -3.4F, 5.0F, 3.0F, 7.0F, new CubeDeformation(0.01F)).texOffs(90, 41).addBox(-0.2F, 6.2F, -3.4F, 5.0F, 3.0F, 7.0F, new CubeDeformation(0.04F)).texOffs(72, 78)
						.addBox(0.0F, 9.0F, -3.2F, 5.0F, 1.0F, 6.0F, new CubeDeformation(0.021F)).texOffs(32, 85).addBox(4.4F, 3.6F, -0.6F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.002F)),
				PartPose.offset(5.0F, 2.0F, 0.0F));
		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg",
				CubeListBuilder.create().texOffs(88, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.553F)).texOffs(24, 29).addBox(-3.8F, 0.6F, -3.5F, 6.0F, 4.0F, 7.0F, new CubeDeformation(0.014F)).texOffs(0, 61)
						.addBox(-3.6F, 4.8F, -2.8F, 5.0F, 3.0F, 6.0F, new CubeDeformation(0.045F)).texOffs(66, 91).addBox(-2.2F, 4.8F, -4.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.026F)).texOffs(110, 91)
						.addBox(-1.0F, 5.6F, -4.6F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.007F)),
				PartPose.offset(-1.9F, 12.0F, 0.0F));
		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(104, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.558F)).texOffs(50, 29).addBox(-2.2F, 0.6F, -3.5F, 6.0F, 4.0F, 7.0F, new CubeDeformation(0.019F)).texOffs(22, 61)
						.addBox(-1.4F, 4.8F, -2.8F, 5.0F, 3.0F, 6.0F, new CubeDeformation(0.05F)).texOffs(76, 91).addBox(-1.8F, 4.8F, -4.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.03F)).texOffs(116, 91)
						.addBox(-1.0F, 5.6F, -4.6F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.011F)),
				PartPose.offset(1.9F, 12.0F, 0.0F));
		PartDefinition right_boot = partdefinition
				.addOrReplaceChild(
						"right_boot", CubeListBuilder.create().texOffs(100, 61).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(1.142F)).texOffs(0, 70).addBox(-3.4F, 6.8F, -3.4F, 7.0F, 1.0F, 7.0F, new CubeDeformation(0.023F))
								.texOffs(0, 51).addBox(-3.2F, 10.2F, -5.0F, 6.0F, 2.0F, 8.0F, new CubeDeformation(0.004F)).texOffs(86, 91).addBox(-2.4F, 9.0F, -4.4F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.035F)),
						PartPose.offset(-1.9F, 12.0F, 0.0F));
		PartDefinition left_boot = partdefinition
				.addOrReplaceChild(
						"left_boot", CubeListBuilder.create().texOffs(28, 70).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(1.116F)).texOffs(44, 70).addBox(-3.6F, 6.8F, -3.4F, 7.0F, 1.0F, 7.0F, new CubeDeformation(0.047F))
								.texOffs(28, 51).addBox(-2.8F, 10.2F, -5.0F, 6.0F, 2.0F, 8.0F, new CubeDeformation(0.028F)).texOffs(98, 91).addBox(-1.6F, 9.0F, -4.4F, 4.0F, 2.0F, 2.0F, new CubeDeformation(0.009F)),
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