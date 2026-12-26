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
public class ModelSarcophagusTortoise extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_sarcophagus_tortoise"), "main");
	public final ModelPart tortoise;
	public final ModelPart body;
	public final ModelPart neck;
	public final ModelPart head;
	public final ModelPart fr;
	public final ModelPart fl;
	public final ModelPart br;
	public final ModelPart bl;
	public final ModelPart tail;

	public ModelSarcophagusTortoise(ModelPart root) {
		super(root);
		this.tortoise = root.getChild("tortoise");
		this.body = this.tortoise.getChild("body");
		this.neck = this.body.getChild("neck");
		this.head = this.neck.getChild("head");
		this.fr = this.tortoise.getChild("fr");
		this.fl = this.tortoise.getChild("fl");
		this.br = this.tortoise.getChild("br");
		this.bl = this.tortoise.getChild("bl");
		this.tail = this.body.getChild("tail");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition tortoise = partdefinition.addOrReplaceChild("tortoise", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = tortoise.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-11.0F, -2.0F, -13.0F, 22.0F, 6.0F, 26.0F, new CubeDeformation(0.0F)).texOffs(0, 64).addBox(-12.0F, -4.0F, -14.0F, 24.0F, 3.0F, 28.0F, new CubeDeformation(0.0F)).texOffs(0, 32)
						.addBox(-10.0F, -12.0F, -12.0F, 20.0F, 8.0F, 24.0F, new CubeDeformation(0.0F)).texOffs(88, 32).addBox(-8.0F, -17.0F, -10.0F, 16.0F, 5.0F, 20.0F, new CubeDeformation(0.0F)).texOffs(96, 0)
						.addBox(-5.0F, -20.0F, -7.0F, 10.0F, 3.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(48, 127).addBox(-10.0F, -12.6F, -9.5F, 20.0F, 1.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(156, 0)
						.addBox(-10.7F, -12.0F, -9.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.12F)).texOffs(56, 110).addBox(9.7F, -12.0F, -9.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.12F)).texOffs(90, 127)
						.addBox(-10.0F, -12.6F, -3.5F, 20.0F, 1.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(60, 110).addBox(-10.7F, -12.0F, -3.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.12F)).texOffs(64, 110)
						.addBox(9.7F, -12.0F, -3.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.12F)).texOffs(0, 130).addBox(-10.0F, -12.6F, 2.5F, 20.0F, 1.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(68, 110)
						.addBox(-10.7F, -12.0F, 2.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.12F)).texOffs(72, 110).addBox(9.7F, -12.0F, 2.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.12F)).texOffs(42, 130)
						.addBox(-10.0F, -12.6F, 8.5F, 20.0F, 1.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(76, 110).addBox(-10.7F, -12.0F, 8.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.12F)).texOffs(80, 110)
						.addBox(9.7F, -12.0F, 8.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.12F)).texOffs(144, 0).addBox(4.0F, -29.0F, 3.0F, 3.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(18, 120)
						.addBox(3.5F, -27.0F, 2.5F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(34, 120).addBox(3.5F, -23.0F, 2.5F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(100, 120)
						.addBox(4.5F, -29.6F, 3.5F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(102, 110).addBox(-10.8F, -9.0F, -7.0F, 1.0F, 4.0F, 4.0F, new CubeDeformation(-0.05F)).texOffs(112, 110)
						.addBox(9.8F, -10.0F, -1.0F, 1.0F, 5.0F, 3.0F, new CubeDeformation(-0.05F)).texOffs(76, 120).addBox(-4.0F, -14.0F, -12.7F, 5.0F, 3.0F, 1.0F, new CubeDeformation(-0.05F)).texOffs(144, 110)
						.addBox(-10.8F, -8.0F, 5.0F, 1.0F, 3.0F, 3.0F, new CubeDeformation(-0.05F)).texOffs(50, 120).addBox(2.0F, -10.0F, 11.7F, 4.0F, 4.0F, 1.0F, new CubeDeformation(-0.05F)).texOffs(152, 110)
						.addBox(-6.0F, -12.0F, -12.8F, 3.0F, 5.0F, 1.0F, new CubeDeformation(0.12F)),
				PartPose.offset(0.0F, -10.0F, 0.0F));
		PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 95).addBox(-3.0F, -3.0F, -7.0F, 6.0F, 6.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 1.0F, -12.0F, -0.1745F, 0.0F, 0.0F));
		PartDefinition head = neck.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(104, 64).addBox(-4.0F, -4.0F, -7.0F, 8.0F, 7.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(0, 120).addBox(-3.0F, -1.0F, -9.0F, 6.0F, 4.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(88, 120)
						.addBox(-4.4F, -2.6F, -5.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(94, 120).addBox(3.4F, -2.6F, -5.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(60, 120)
						.addBox(-2.5F, 2.4F, -9.2F, 5.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(120, 110).addBox(-3.0F, -4.8F, -6.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -6.4F, 0.2443F, 0.0F, 0.0F));
		PartDefinition fr = tortoise.addOrReplaceChild("fr",
				CubeListBuilder.create().texOffs(136, 64).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(102, 95).addBox(-3.5F, 5.0F, -3.8F, 7.0F, 3.0F, 7.0F, new CubeDeformation(0.05F)).texOffs(108, 120)
						.addBox(-3.0F, 6.6F, -5.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)).texOffs(116, 120).addBox(-1.0F, 6.6F, -5.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)).texOffs(124, 120)
						.addBox(1.0F, 6.6F, -5.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(-9.0F, -8.0F, -9.0F));
		PartDefinition fl = tortoise.addOrReplaceChild("fl",
				CubeListBuilder.create().texOffs(30, 95).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(130, 95).addBox(-3.5F, 5.0F, -3.8F, 7.0F, 3.0F, 7.0F, new CubeDeformation(0.05F)).texOffs(132, 120)
						.addBox(-3.0F, 6.6F, -5.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)).texOffs(140, 120).addBox(-1.0F, 6.6F, -5.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)).texOffs(148, 120)
						.addBox(1.0F, 6.6F, -5.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(9.0F, -8.0F, -9.0F));
		PartDefinition br = tortoise.addOrReplaceChild("br",
				CubeListBuilder.create().texOffs(54, 95).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 110).addBox(-3.5F, 5.0F, -3.8F, 7.0F, 3.0F, 7.0F, new CubeDeformation(0.05F)).texOffs(0, 127)
						.addBox(-3.0F, 6.6F, -5.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)).texOffs(8, 127).addBox(-1.0F, 6.6F, -5.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)).texOffs(16, 127)
						.addBox(1.0F, 6.6F, -5.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(-9.0F, -8.0F, 9.0F));
		PartDefinition bl = tortoise.addOrReplaceChild("bl",
				CubeListBuilder.create().texOffs(78, 95).addBox(-3.0F, -1.0F, -3.0F, 6.0F, 8.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(28, 110).addBox(-3.5F, 5.0F, -3.8F, 7.0F, 3.0F, 7.0F, new CubeDeformation(0.05F)).texOffs(24, 127)
						.addBox(-3.0F, 6.6F, -5.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)).texOffs(32, 127).addBox(-1.0F, 6.6F, -5.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)).texOffs(40, 127)
						.addBox(1.0F, 6.6F, -5.0F, 2.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(9.0F, -8.0F, 9.0F));
		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(84, 110).addBox(-1.5F, -1.0F, 0.0F, 3.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 2.0F, 12.0F, -0.5236F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 160, 288);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.neck.yRot += netHeadYaw * 0.00873F;
		this.neck.xRot += headPitch * 0.00873F;
	}

}