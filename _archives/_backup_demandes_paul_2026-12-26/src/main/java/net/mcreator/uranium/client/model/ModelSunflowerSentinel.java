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
public class ModelSunflowerSentinel extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_sunflower_sentinel"), "main");
	public final ModelPart sunflower;
	public final ModelPart stem;
	public final ModelPart leaf0;
	public final ModelPart leaf1;
	public final ModelPart leaf2;
	public final ModelPart stem2;
	public final ModelPart head;
	public final ModelPart pet0;
	public final ModelPart pet0b;
	public final ModelPart pet1;
	public final ModelPart pet1b;
	public final ModelPart pet2;
	public final ModelPart pet2b;
	public final ModelPart pet3;
	public final ModelPart pet3b;
	public final ModelPart pet4;
	public final ModelPart pet4b;
	public final ModelPart pet5;
	public final ModelPart pet5b;
	public final ModelPart pet6;
	public final ModelPart pet6b;
	public final ModelPart pet7;
	public final ModelPart pet7b;
	public final ModelPart pet8;
	public final ModelPart pet8b;
	public final ModelPart pet9;
	public final ModelPart pet9b;
	public final ModelPart pet10;
	public final ModelPart pet10b;
	public final ModelPart pet11;
	public final ModelPart pet11b;

	public ModelSunflowerSentinel(ModelPart root) {
		super(root);
		this.sunflower = root.getChild("sunflower");
		this.stem = this.sunflower.getChild("stem");
		this.leaf0 = this.stem.getChild("leaf0");
		this.leaf1 = this.stem.getChild("leaf1");
		this.leaf2 = this.stem.getChild("leaf2");
		this.stem2 = this.stem.getChild("stem2");
		this.head = this.stem2.getChild("head");
		this.pet0 = this.head.getChild("pet0");
		this.pet0b = this.pet0.getChild("pet0b");
		this.pet1 = this.head.getChild("pet1");
		this.pet1b = this.pet1.getChild("pet1b");
		this.pet2 = this.head.getChild("pet2");
		this.pet2b = this.pet2.getChild("pet2b");
		this.pet3 = this.head.getChild("pet3");
		this.pet3b = this.pet3.getChild("pet3b");
		this.pet4 = this.head.getChild("pet4");
		this.pet4b = this.pet4.getChild("pet4b");
		this.pet5 = this.head.getChild("pet5");
		this.pet5b = this.pet5.getChild("pet5b");
		this.pet6 = this.head.getChild("pet6");
		this.pet6b = this.pet6.getChild("pet6b");
		this.pet7 = this.head.getChild("pet7");
		this.pet7b = this.pet7.getChild("pet7b");
		this.pet8 = this.head.getChild("pet8");
		this.pet8b = this.pet8.getChild("pet8b");
		this.pet9 = this.head.getChild("pet9");
		this.pet9b = this.pet9.getChild("pet9b");
		this.pet10 = this.head.getChild("pet10");
		this.pet10b = this.pet10.getChild("pet10b");
		this.pet11 = this.head.getChild("pet11");
		this.pet11b = this.pet11.getChild("pet11b");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition sunflower = partdefinition.addOrReplaceChild("sunflower", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition sunflower_r1 = sunflower.addOrReplaceChild("sunflower_r1", CubeListBuilder.create().texOffs(102, 0).addBox(-1.5F, -1.5F, -8.0F, 3.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1745F, 0.3F, 0.0F));
		PartDefinition sunflower_r2 = sunflower.addOrReplaceChild("sunflower_r2", CubeListBuilder.create().texOffs(0, 15).addBox(-1.5F, -1.5F, -8.0F, 3.0F, 2.0F, 8.0F, new CubeDeformation(0.12F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1745F, 1.5566F, 0.0F));
		PartDefinition sunflower_r3 = sunflower.addOrReplaceChild("sunflower_r3", CubeListBuilder.create().texOffs(22, 15).addBox(-1.5F, -1.5F, -8.0F, 3.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1745F, 2.8133F, 0.0F));
		PartDefinition sunflower_r4 = sunflower.addOrReplaceChild("sunflower_r4", CubeListBuilder.create().texOffs(44, 15).addBox(-1.5F, -1.5F, -8.0F, 3.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1745F, 4.0699F, 0.0F));
		PartDefinition sunflower_r5 = sunflower.addOrReplaceChild("sunflower_r5", CubeListBuilder.create().texOffs(66, 15).addBox(-1.5F, -1.5F, -8.0F, 3.0F, 2.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1745F, 5.3265F, 0.0F));
		PartDefinition stem = sunflower.addOrReplaceChild("stem",
				CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -12.0F, -1.5F, 3.0F, 12.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(70, 0).addBox(-1.0F, -11.0F, -1.8F, 1.0F, 10.0F, 1.0F, new CubeDeformation(-0.08F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition leaf0 = stem.addOrReplaceChild("leaf0",
				CubeListBuilder.create().texOffs(88, 15).addBox(-2.5F, -0.5F, -9.0F, 5.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(60, 34).addBox(-1.5F, -0.5F, -11.0F, 3.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, -0.4189F, 0.5236F, 0.0F));
		PartDefinition leaf1 = stem.addOrReplaceChild("leaf1",
				CubeListBuilder.create().texOffs(0, 25).addBox(-2.5F, -0.5F, -9.0F, 5.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(70, 34).addBox(-1.5F, -0.5F, -11.0F, 3.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, -0.4189F, 2.618F, 0.0F));
		PartDefinition leaf2 = stem.addOrReplaceChild("leaf2",
				CubeListBuilder.create().texOffs(26, 25).addBox(-2.5F, -0.5F, -9.0F, 5.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(80, 34).addBox(-1.5F, -0.5F, -11.0F, 3.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(0.0F, -9.6F, 0.0F, -0.4189F, 4.7124F, 0.0F));
		PartDefinition stem2 = stem.addOrReplaceChild("stem2",
				CubeListBuilder.create().texOffs(58, 0).addBox(-1.5F, -10.0F, -1.5F, 3.0F, 10.0F, 3.0F, new CubeDeformation(-0.1F)).texOffs(124, 0).addBox(-1.0F, -9.0F, -1.7F, 1.0F, 8.0F, 1.0F, new CubeDeformation(-0.2F)),
				PartPose.offsetAndRotation(0.0F, -11.4F, 0.0F, 0.1047F, 0.0F, 0.0F));
		PartDefinition head = stem2.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(70, 25).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(32, 0).addBox(-5.0F, -5.0F, -4.0F, 10.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(12, 0)
						.addBox(-4.0F, -6.0F, -3.8F, 8.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(74, 0).addBox(-6.0F, -4.0F, -3.8F, 12.0F, 8.0F, 2.0F, new CubeDeformation(0.06F)).texOffs(0, 34)
						.addBox(-2.5F, -2.5F, -4.8F, 5.0F, 5.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(52, 25).addBox(-4.0F, -4.0F, -1.6F, 8.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(122, 15)
						.addBox(-3.6F, -2.8F, -4.7F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(90, 34).addBox(1.6F, -2.8F, -4.7F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, -10.0F, 0.0F, -0.1047F, 0.0F, 0.0F));
		PartDefinition pet0 = head.addOrReplaceChild("pet0", CubeListBuilder.create(), PartPose.offset(0.0F, 0.0F, -3.0F));
		PartDefinition pet0b = pet0.addOrReplaceChild("pet0b", CubeListBuilder.create().texOffs(114, 15).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.4F, 0.0F, 0.1745F, 0.0F, 0.0F));
		PartDefinition pet1 = head.addOrReplaceChild("pet1", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.0F, 0.0F, 0.5236F));
		PartDefinition pet1b = pet1.addOrReplaceChild("pet1b", CubeListBuilder.create().texOffs(12, 34).addBox(-1.5F, -5.0F, -0.5F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.4F, 0.0F, -0.1396F, 0.0F, 0.0F));
		PartDefinition pet2 = head.addOrReplaceChild("pet2", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.0F, 0.0F, 1.0472F));
		PartDefinition pet2b = pet2.addOrReplaceChild("pet2b", CubeListBuilder.create().texOffs(86, 25).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.4F, 0.0F, 0.1745F, 0.0F, 0.0F));
		PartDefinition pet3 = head.addOrReplaceChild("pet3", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.0F, 0.0F, 1.5708F));
		PartDefinition pet3b = pet3.addOrReplaceChild("pet3b", CubeListBuilder.create().texOffs(20, 34).addBox(-1.5F, -5.0F, -0.5F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.4F, 0.0F, -0.1396F, 0.0F, 0.0F));
		PartDefinition pet4 = head.addOrReplaceChild("pet4", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.0F, 0.0F, 2.0944F));
		PartDefinition pet4b = pet4.addOrReplaceChild("pet4b", CubeListBuilder.create().texOffs(94, 25).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.4F, 0.0F, 0.1745F, 0.0F, 0.0F));
		PartDefinition pet5 = head.addOrReplaceChild("pet5", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.0F, 0.0F, 2.618F));
		PartDefinition pet5b = pet5.addOrReplaceChild("pet5b", CubeListBuilder.create().texOffs(28, 34).addBox(-1.5F, -5.0F, -0.5F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.4F, 0.0F, -0.1396F, 0.0F, 0.0F));
		PartDefinition pet6 = head.addOrReplaceChild("pet6", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.0F, 0.0F, 3.1416F));
		PartDefinition pet6b = pet6.addOrReplaceChild("pet6b", CubeListBuilder.create().texOffs(102, 25).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.4F, 0.0F, 0.1745F, 0.0F, 0.0F));
		PartDefinition pet7 = head.addOrReplaceChild("pet7", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.0F, 0.0F, 3.6652F));
		PartDefinition pet7b = pet7.addOrReplaceChild("pet7b", CubeListBuilder.create().texOffs(36, 34).addBox(-1.5F, -5.0F, -0.5F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.4F, 0.0F, -0.1396F, 0.0F, 0.0F));
		PartDefinition pet8 = head.addOrReplaceChild("pet8", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.0F, 0.0F, 4.1888F));
		PartDefinition pet8b = pet8.addOrReplaceChild("pet8b", CubeListBuilder.create().texOffs(110, 25).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.4F, 0.0F, 0.1745F, 0.0F, 0.0F));
		PartDefinition pet9 = head.addOrReplaceChild("pet9", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.0F, 0.0F, 4.7124F));
		PartDefinition pet9b = pet9.addOrReplaceChild("pet9b", CubeListBuilder.create().texOffs(44, 34).addBox(-1.5F, -5.0F, -0.5F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.4F, 0.0F, -0.1396F, 0.0F, 0.0F));
		PartDefinition pet10 = head.addOrReplaceChild("pet10", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.0F, 0.0F, 5.236F));
		PartDefinition pet10b = pet10.addOrReplaceChild("pet10b", CubeListBuilder.create().texOffs(118, 25).addBox(-1.5F, -6.0F, -0.5F, 3.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.4F, 0.0F, 0.1745F, 0.0F, 0.0F));
		PartDefinition pet11 = head.addOrReplaceChild("pet11", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, 0.0F, -3.0F, 0.0F, 0.0F, 5.7596F));
		PartDefinition pet11b = pet11.addOrReplaceChild("pet11b", CubeListBuilder.create().texOffs(52, 34).addBox(-1.5F, -5.0F, -0.5F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -5.4F, 0.0F, -0.1396F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 96);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.head.yRot += netHeadYaw * 0.01745F;
		this.head.xRot += headPitch * 0.01745F;
	}

}