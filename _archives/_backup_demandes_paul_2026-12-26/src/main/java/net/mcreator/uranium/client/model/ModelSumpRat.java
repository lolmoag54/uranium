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
public class ModelSumpRat extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_sump_rat"), "main");
	public final ModelPart rat;
	public final ModelPart body;
	public final ModelPart head;
	public final ModelPart t0;
	public final ModelPart t0b;
	public final ModelPart t1;
	public final ModelPart t1b;
	public final ModelPart t2;
	public final ModelPart t2b;
	public final ModelPart fr;
	public final ModelPart fl;
	public final ModelPart br;
	public final ModelPart bl;
	public final ModelPart sack;

	public ModelSumpRat(ModelPart root) {
		super(root);
		this.rat = root.getChild("rat");
		this.body = this.rat.getChild("body");
		this.head = this.body.getChild("head");
		this.t0 = this.body.getChild("t0");
		this.t0b = this.t0.getChild("t0b");
		this.t1 = this.body.getChild("t1");
		this.t1b = this.t1.getChild("t1b");
		this.t2 = this.body.getChild("t2");
		this.t2b = this.t2.getChild("t2b");
		this.fr = this.rat.getChild("fr");
		this.fl = this.rat.getChild("fl");
		this.br = this.rat.getChild("br");
		this.bl = this.rat.getChild("bl");
		this.sack = this.body.getChild("sack");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition rat = partdefinition.addOrReplaceChild("rat", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = rat.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(26, 0).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(-3.5F, -3.5F, 0.4F, 7.0F, 7.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 20)
						.addBox(-2.0F, -4.4F, 1.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.06F)).texOffs(52, 20).addBox(-1.0F, -4.8F, 2.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -4.6F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(50, 0).addBox(-2.5F, -2.5F, -4.0F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(98, 13).addBox(-1.5F, -0.8F, -7.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(124, 0)
						.addBox(-0.5F, -1.2F, -7.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(68, 20).addBox(-1.0F, 1.9F, -6.8F, 2.0F, 2.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(104, 20)
						.addBox(-2.6F, -1.6F, -4.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(108, 20).addBox(1.6F, -1.6F, -4.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(112, 20)
						.addBox(-0.5F, -2.4F, -4.4F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(92, 20).addBox(-2.8F, 0.6F, -7.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(-0.36F)).texOffs(98, 20)
						.addBox(0.8F, 0.6F, -7.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(-0.36F)),
				PartPose.offset(0.0F, -1.0F, -4.6F));
		PartDefinition head_r1 = head.addOrReplaceChild("head_r1", CubeListBuilder.create().texOffs(36, 20).addBox(-2.1F, -2.6F, -0.4F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.0F, -2.4F, -1.0F, 0.0F, 0.2443F, -0.2443F));
		PartDefinition head_r2 = head.addOrReplaceChild("head_r2", CubeListBuilder.create().texOffs(44, 20).addBox(-0.9F, -2.6F, -0.4F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.0F, -2.4F, -1.0F, 0.0F, -0.2443F, 0.2443F));
		PartDefinition t0 = body.addOrReplaceChild("t0", CubeListBuilder.create().texOffs(110, 0).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.6F, 6.0F, -0.1047F, 0.0F, 0.0F));
		PartDefinition t0b = t0.addOrReplaceChild("t0b",
				CubeListBuilder.create().texOffs(0, 13).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F, new CubeDeformation(-0.1F)).texOffs(74, 20).addBox(-0.5F, -0.5F, 5.6F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 5.8F, 0.2094F, 0.0F, 0.0F));
		PartDefinition t1 = body.addOrReplaceChild("t1", CubeListBuilder.create().texOffs(14, 13).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.875F, 0.6F, 6.0F, -0.2094F, 0.5236F, 0.0F));
		PartDefinition t1b = t1.addOrReplaceChild("t1b",
				CubeListBuilder.create().texOffs(28, 13).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F, new CubeDeformation(-0.1F)).texOffs(80, 20).addBox(-0.5F, -0.5F, 5.6F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 5.8F, 0.2094F, 0.1745F, 0.0F));
		PartDefinition t2 = body.addOrReplaceChild("t2", CubeListBuilder.create().texOffs(42, 13).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.875F, 0.6F, 6.0F, -0.2094F, -0.5236F, 0.0F));
		PartDefinition t2b = t2.addOrReplaceChild("t2b",
				CubeListBuilder.create().texOffs(56, 13).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 6.0F, new CubeDeformation(-0.1F)).texOffs(86, 20).addBox(-0.5F, -0.5F, 5.6F, 1.0F, 1.0F, 2.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 5.8F, 0.2094F, -0.1745F, 0.0F));
		PartDefinition fr = rat.addOrReplaceChild("fr",
				CubeListBuilder.create().texOffs(110, 13).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(16, 20).addBox(-1.0F, 2.2F, -2.4F, 2.0F, 1.0F, 3.0F, new CubeDeformation(-0.05F)),
				PartPose.offset(-2.4F, -3.0F, -3.4F));
		PartDefinition fl = rat.addOrReplaceChild("fl",
				CubeListBuilder.create().texOffs(118, 13).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(26, 20).addBox(-1.0F, 2.2F, -2.4F, 2.0F, 1.0F, 3.0F, new CubeDeformation(-0.05F)),
				PartPose.offset(2.4F, -3.0F, -3.4F));
		PartDefinition br = rat.addOrReplaceChild("br",
				CubeListBuilder.create().texOffs(86, 0).addBox(-1.0F, -1.6F, -2.0F, 2.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(70, 13).addBox(-1.0F, 2.4F, -3.4F, 2.0F, 1.0F, 5.0F, new CubeDeformation(-0.05F)),
				PartPose.offset(-3.0F, -3.4F, 4.0F));
		PartDefinition bl = rat.addOrReplaceChild("bl",
				CubeListBuilder.create().texOffs(98, 0).addBox(-1.0F, -1.6F, -2.0F, 2.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(84, 13).addBox(-1.0F, 2.4F, -3.4F, 2.0F, 1.0F, 5.0F, new CubeDeformation(-0.05F)),
				PartPose.offset(3.0F, -3.4F, 4.0F));
		PartDefinition sack = body.addOrReplaceChild("sack",
				CubeListBuilder.create().texOffs(70, 0).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(60, 20).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -3.6F, 2.4F));
		return LayerDefinition.create(meshdefinition, 128, 64);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.head.yRot += netHeadYaw * 0.01047F;
		this.head.xRot += headPitch * 0.01047F;
	}

}