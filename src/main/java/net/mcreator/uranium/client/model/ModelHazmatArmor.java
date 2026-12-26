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
public class ModelHazmatArmor extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_hazmat_armor"), "main");
	public final ModelPart helmet;
	public final ModelPart body;
	public final ModelPart right_arm;
	public final ModelPart left_arm;
	public final ModelPart right_leg;
	public final ModelPart left_leg;
	public final ModelPart right_boot;
	public final ModelPart left_boot;

	public ModelHazmatArmor(ModelPart root) {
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
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(1.25F)).texOffs(0, 49).addBox(-5.0F, -7.0F, -5.8F, 10.0F, 6.0F, 1.0F, new CubeDeformation(0.031F)).texOffs(56, 40)
						.addBox(-3.0F, -10.2F, -3.0F, 6.0F, 1.0F, 7.0F, new CubeDeformation(0.012F)).texOffs(20, 16).addBox(-5.6F, -1.0F, -4.8F, 11.0F, 2.0F, 10.0F, new CubeDeformation(0.043F)).texOffs(44, 56)
						.addBox(1.6F, -1.4F, -8.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.024F)).texOffs(56, 56).addBox(-4.6F, -1.4F, -8.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.004F)).texOffs(88, 56)
						.addBox(-1.5F, -1.8F, -7.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.035F)).texOffs(82, 40).addBox(-3.0F, -8.0F, 5.0F, 6.0F, 7.0F, 1.0F, new CubeDeformation(0.016F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition body = partdefinition.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, new CubeDeformation(1.097F)).texOffs(62, 16).addBox(-0.5F, 0.0F, -3.8F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.028F)).texOffs(114, 56)
						.addBox(-4.0F, 2.0F, -4.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.009F)).texOffs(98, 56).addBox(1.0F, 2.4F, -4.2F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.04F)).texOffs(28, 30)
						.addBox(-5.0F, 9.0F, -3.4F, 10.0F, 2.0F, 7.0F, new CubeDeformation(0.021F)).texOffs(0, 16).addBox(-3.0F, 0.4F, 3.0F, 6.0F, 10.0F, 4.0F, new CubeDeformation(0.002F)).texOffs(106, 56)
						.addBox(-1.0F, -1.8F, 4.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.033F)).texOffs(68, 56).addBox(2.6F, -1.4F, 1.6F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.013F)).texOffs(78, 56)
						.addBox(-3.6F, -1.4F, 1.6F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.044F)).texOffs(66, 16).addBox(2.4F, 0.0F, -3.8F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.025F)).texOffs(70, 16)
						.addBox(-3.4F, 0.0F, -3.8F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.006F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition right_arm = partdefinition.addOrReplaceChild("right_arm",
				CubeListBuilder.create().texOffs(56, 0).addBox(-3.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(1.017F)).texOffs(22, 49).addBox(-4.6F, 2.6F, -3.2F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.018F)).texOffs(46, 49)
						.addBox(-4.4F, 5.6F, -3.1F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.049F)).texOffs(62, 30).addBox(-3.5F, 6.8F, -2.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.98F)),
				PartPose.offset(-5.0F, 2.0F, 0.0F));
		PartDefinition left_arm = partdefinition.addOrReplaceChild("left_arm",
				CubeListBuilder.create().texOffs(72, 0).addBox(-1.0F, -2.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.991F)).texOffs(70, 49).addBox(-1.4F, 2.6F, -3.2F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.042F)).texOffs(94, 49)
						.addBox(-1.6F, 5.6F, -3.1F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.022F)).texOffs(82, 30).addBox(-1.5F, 6.8F, -2.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.953F)),
				PartPose.offset(5.0F, 2.0F, 0.0F));
		PartDefinition right_leg = partdefinition.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(88, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.594F)).texOffs(0, 56)
				.addBox(-2.8F, 5.0F, -2.8F, 5.0F, 1.0F, 6.0F, new CubeDeformation(0.015F)).texOffs(0, 63).addBox(-2.6F, 3.8F, -3.2F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.046F)), PartPose.offset(-1.9F, 12.0F, 0.0F));
		PartDefinition left_leg = partdefinition.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(104, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.587F)).texOffs(22, 56)
				.addBox(-2.2F, 5.0F, -2.8F, 5.0F, 1.0F, 6.0F, new CubeDeformation(0.008F)).texOffs(10, 63).addBox(-1.4F, 3.8F, -3.2F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.039F)), PartPose.offset(1.9F, 12.0F, 0.0F));
		PartDefinition right_boot = partdefinition.addOrReplaceChild("right_boot", CubeListBuilder.create().texOffs(96, 40).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(1.14F)).texOffs(0, 40)
				.addBox(-3.4F, 5.8F, -3.4F, 7.0F, 2.0F, 7.0F, new CubeDeformation(0.001F)).texOffs(74, 16).addBox(-3.0F, 10.4F, -5.0F, 6.0F, 2.0F, 8.0F, new CubeDeformation(0.031F)), PartPose.offset(-1.9F, 12.0F, 0.0F));
		PartDefinition left_boot = partdefinition.addOrReplaceChild("left_boot", CubeListBuilder.create().texOffs(112, 40).addBox(-2.0F, 8.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(1.132F)).texOffs(28, 40)
				.addBox(-3.6F, 5.8F, -3.4F, 7.0F, 2.0F, 7.0F, new CubeDeformation(0.043F)).texOffs(0, 30).addBox(-3.0F, 10.4F, -5.0F, 6.0F, 2.0F, 8.0F, new CubeDeformation(0.024F)), PartPose.offset(1.9F, 12.0F, 0.0F));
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