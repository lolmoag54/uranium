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
public class ModelHauntedGlovebox extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_haunted_glovebox"), "main");
	public final ModelPart glovebox;
	public final ModelPart box;
	public final ModelPart arm_r;
	public final ModelPart arm_r2;
	public final ModelPart arm_r3;
	public final ModelPart arm_l;
	public final ModelPart arm_l2;
	public final ModelPart arm_l3;
	public final ModelPart cab0;
	public final ModelPart cab1;
	public final ModelPart cab2;
	public final ModelPart cab3;

	public ModelHauntedGlovebox(ModelPart root) {
		super(root);
		this.glovebox = root.getChild("glovebox");
		this.box = this.glovebox.getChild("box");
		this.arm_r = this.box.getChild("arm_r");
		this.arm_r2 = this.arm_r.getChild("arm_r2");
		this.arm_r3 = this.arm_r2.getChild("arm_r3");
		this.arm_l = this.box.getChild("arm_l");
		this.arm_l2 = this.arm_l.getChild("arm_l2");
		this.arm_l3 = this.arm_l2.getChild("arm_l3");
		this.cab0 = this.box.getChild("cab0");
		this.cab1 = this.box.getChild("cab1");
		this.cab2 = this.box.getChild("cab2");
		this.cab3 = this.box.getChild("cab3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition glovebox = partdefinition.addOrReplaceChild("glovebox", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition box = glovebox.addOrReplaceChild("box",
				CubeListBuilder.create().texOffs(32, 0).addBox(-9.0F, 3.0F, -5.0F, 18.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(26, 15).addBox(-9.0F, -8.0F, -5.0F, 18.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(82, 15)
						.addBox(-9.0F, -6.0F, 3.0F, 18.0F, 9.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(-9.0F, -6.0F, -3.0F, 2.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(16, 0)
						.addBox(7.0F, -6.0F, -3.0F, 2.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(44, 28).addBox(-7.0F, -6.0F, -4.0F, 14.0F, 9.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 39)
						.addBox(-8.0F, -9.0F, -3.0F, 16.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(120, 39).addBox(-9.4F, -1.0F, -1.5F, 1.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(84, 46)
						.addBox(-4.0F, -10.0F, -1.0F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(60, 46).addBox(2.0F, -12.0F, 0.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(96, 46)
						.addBox(-5.0F, -4.4F, -2.6F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(104, 46).addBox(2.0F, -4.4F, -2.6F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 52)
						.addBox(-2.5F, 0.4F, -2.6F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(112, 46).addBox(-1.5F, 3.4F, -5.4F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(114, 28)
						.addBox(-7.5F, 0.2F, -5.6F, 5.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(44, 39).addBox(2.5F, 0.2F, -5.6F, 5.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -14.0F, 0.0F));
		PartDefinition arm_r = box.addOrReplaceChild("arm_r",
				CubeListBuilder.create().texOffs(88, 0).addBox(-2.0F, -2.0F, -8.0F, 4.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(56, 39).addBox(-2.5F, -2.5F, -3.0F, 5.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.0F, 2.6F, -5.0F, 0.2443F, 0.1047F, 0.0F));
		PartDefinition arm_r2 = arm_r.addOrReplaceChild("arm_r2",
				CubeListBuilder.create().texOffs(0, 28).addBox(-1.5F, -1.5F, -7.0F, 3.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(40, 46).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -7.6F, -0.4189F, -0.1745F, 0.0F));
		PartDefinition arm_r3 = arm_r2.addOrReplaceChild("arm_r3",
				CubeListBuilder.create().texOffs(74, 28).addBox(-2.5F, -1.5F, -4.0F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(80, 39).addBox(-2.5F, -1.0F, -8.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(-0.05F)).texOffs(90, 39)
						.addBox(-1.2F, -1.0F, -8.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(-0.05F)).texOffs(100, 39).addBox(0.1F, -1.0F, -8.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(-0.05F)).texOffs(110, 39)
						.addBox(1.4F, -1.0F, -8.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -6.8F, 0.1047F, 0.0F, 0.0F));
		PartDefinition arm_r3_r1 = arm_r3.addOrReplaceChild("arm_r3_r1", CubeListBuilder.create().texOffs(68, 46).addBox(-0.3F, -1.0F, -2.4F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.4F, 0.0F, -2.0F, 0.0F, -0.5236F, 0.0F));
		PartDefinition arm_l = box.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(0, 15).addBox(-2.0F, -2.0F, -8.0F, 4.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(68, 39).addBox(-2.5F, -2.5F, -3.0F, 5.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.0F, 2.6F, -5.0F, 0.2443F, -0.1047F, 0.0F));
		PartDefinition arm_l2 = arm_l.addOrReplaceChild("arm_l2",
				CubeListBuilder.create().texOffs(22, 28).addBox(-1.5F, -1.5F, -7.0F, 3.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(50, 46).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -7.6F, -0.4189F, 0.1745F, 0.0F));
		PartDefinition arm_l3 = arm_l2.addOrReplaceChild("arm_l3",
				CubeListBuilder.create().texOffs(94, 28).addBox(-2.5F, -1.5F, -4.0F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(0, 46).addBox(-2.5F, -1.0F, -8.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(-0.05F)).texOffs(10, 46)
						.addBox(-1.2F, -1.0F, -8.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(-0.05F)).texOffs(20, 46).addBox(0.1F, -1.0F, -8.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(-0.05F)).texOffs(30, 46)
						.addBox(1.4F, -1.0F, -8.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -6.8F, 0.1047F, 0.0F, 0.0F));
		PartDefinition arm_l3_r2 = arm_l3.addOrReplaceChild("arm_l3_r2", CubeListBuilder.create().texOffs(76, 46).addBox(-0.7F, -1.0F, -2.4F, 1.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.4F, 0.0F, -2.0F, 0.0F, 0.5236F, 0.0F));
		PartDefinition cab0 = box.addOrReplaceChild("cab0",
				CubeListBuilder.create().texOffs(122, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(120, 46).addBox(-0.5F, 3.8F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(-6.0F, 6.0F, 1.0F));
		PartDefinition cab1 = box.addOrReplaceChild("cab1",
				CubeListBuilder.create().texOffs(118, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(124, 46).addBox(-0.5F, 5.8F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(-3.0F, 6.0F, 1.0F));
		PartDefinition cab2 = box.addOrReplaceChild("cab2",
				CubeListBuilder.create().texOffs(114, 0).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(12, 52).addBox(-0.5F, 7.8F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(4.0F, 6.0F, 1.0F));
		PartDefinition cab3 = box.addOrReplaceChild("cab3",
				CubeListBuilder.create().texOffs(122, 15).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(16, 52).addBox(-0.5F, 3.8F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(6.4F, 6.0F, 1.0F));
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