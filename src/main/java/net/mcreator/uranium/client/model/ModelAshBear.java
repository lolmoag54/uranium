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
public class ModelAshBear extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_ash_bear"), "main");
	public final ModelPart bear;
	public final ModelPart body;
	public final ModelPart neck;
	public final ModelPart head;
	public final ModelPart jaw;
	public final ModelPart fr;
	public final ModelPart fr2;
	public final ModelPart fr3;
	public final ModelPart fl;
	public final ModelPart fl2;
	public final ModelPart fl3;
	public final ModelPart br;
	public final ModelPart br2;
	public final ModelPart br3;
	public final ModelPart bl;
	public final ModelPart bl2;
	public final ModelPart bl3;

	public ModelAshBear(ModelPart root) {
		super(root);
		this.bear = root.getChild("bear");
		this.body = this.bear.getChild("body");
		this.neck = this.body.getChild("neck");
		this.head = this.neck.getChild("head");
		this.jaw = this.head.getChild("jaw");
		this.fr = this.bear.getChild("fr");
		this.fr2 = this.fr.getChild("fr2");
		this.fr3 = this.fr2.getChild("fr3");
		this.fl = this.bear.getChild("fl");
		this.fl2 = this.fl.getChild("fl2");
		this.fl3 = this.fl2.getChild("fl3");
		this.br = this.bear.getChild("br");
		this.br2 = this.br.getChild("br2");
		this.br3 = this.br2.getChild("br3");
		this.bl = this.bear.getChild("bl");
		this.bl2 = this.bl.getChild("bl2");
		this.bl3 = this.bl2.getChild("bl3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition bear = partdefinition.addOrReplaceChild("bear", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = bear
				.addOrReplaceChild(
						"body", CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -8.0F, -12.0F, 14.0F, 14.0F, 13.0F, new CubeDeformation(0.0F)).texOffs(54, 0).addBox(-6.5F, -7.0F, 1.0F, 13.0F, 13.0F, 10.0F, new CubeDeformation(0.0F))
								.texOffs(32, 45).addBox(-6.0F, -10.0F, -10.0F, 12.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(66, 81).addBox(-1.0F, -7.0F, 10.8F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.06F)),
						PartPose.offset(0.0F, -17.0F, 2.0F));
		PartDefinition body_r1 = body.addOrReplaceChild("body_r1", CubeListBuilder.create().texOffs(116, 45).addBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(-0.12F)),
				PartPose.offsetAndRotation(-7.4F, -4.0F, -6.0F, 0.1396F, 0.0F, 0.0F));
		PartDefinition body_r2 = body.addOrReplaceChild("body_r2", CubeListBuilder.create().texOffs(114, 60).addBox(0.0F, 2.6F, 1.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(-0.12F)),
				PartPose.offsetAndRotation(-7.4F, -4.0F, -6.0F, 0.1396F, 0.0F, 0.0F));
		PartDefinition body_r3 = body.addOrReplaceChild("body_r3", CubeListBuilder.create().texOffs(74, 72).addBox(0.0F, 5.2F, 2.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(-0.12F)),
				PartPose.offsetAndRotation(-7.4F, -4.0F, -6.0F, 0.1396F, 0.0F, 0.0F));
		PartDefinition body_r4 = body.addOrReplaceChild("body_r4", CubeListBuilder.create().texOffs(86, 72).addBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(-0.12F)),
				PartPose.offsetAndRotation(-7.4F, -5.0F, 3.0F, -0.1745F, 0.0F, 0.0F));
		PartDefinition body_r5 = body.addOrReplaceChild("body_r5", CubeListBuilder.create().texOffs(98, 72).addBox(0.0F, 2.6F, 1.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(-0.12F)),
				PartPose.offsetAndRotation(-7.4F, -5.0F, 3.0F, -0.1745F, 0.0F, 0.0F));
		PartDefinition body_r6 = body.addOrReplaceChild("body_r6", CubeListBuilder.create().texOffs(110, 72).addBox(0.0F, 5.2F, 2.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(-0.12F)),
				PartPose.offsetAndRotation(-7.4F, -5.0F, 3.0F, -0.1745F, 0.0F, 0.0F));
		PartDefinition body_r7 = body.addOrReplaceChild("body_r7", CubeListBuilder.create().texOffs(0, 81).addBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(-0.12F)), PartPose.offsetAndRotation(6.4F, -6.0F, -3.0F, 0.1047F, 0.0F, 0.0F));
		PartDefinition body_r8 = body.addOrReplaceChild("body_r8", CubeListBuilder.create().texOffs(12, 81).addBox(0.0F, 2.6F, 1.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(-0.12F)), PartPose.offsetAndRotation(6.4F, -6.0F, -3.0F, 0.1047F, 0.0F, 0.0F));
		PartDefinition body_r9 = body.addOrReplaceChild("body_r9", CubeListBuilder.create().texOffs(24, 81).addBox(0.0F, 5.2F, 2.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(-0.12F)), PartPose.offsetAndRotation(6.4F, -6.0F, -3.0F, 0.1047F, 0.0F, 0.0F));
		PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(78, 27).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.0F, -11.0F, 0.1047F, 0.0F, 0.0F));
		PartDefinition head = neck.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 45).addBox(-4.5F, -5.0F, -6.0F, 9.0F, 8.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(40, 60).addBox(-2.5F, -1.4F, -11.0F, 5.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(56, 81)
						.addBox(-1.5F, -2.0F, -11.4F, 3.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(98, 81).addBox(-3.4F, -3.0F, -6.6F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(74, 81)
						.addBox(1.4F, -3.4F, -6.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(80, 81).addBox(-2.0F, 2.0F, -10.8F, 4.0F, 1.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(36, 81)
						.addBox(-5.1F, -7.4F, -2.6F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(46, 81).addBox(2.1F, -7.4F, -2.6F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(112, 27)
						.addBox(2.4F, -6.0F, -5.0F, 3.0F, 4.0F, 4.0F, new CubeDeformation(-0.1F)).texOffs(122, 72).addBox(3.0F, -1.4F, -6.2F, 2.0F, 3.0F, 1.0F, new CubeDeformation(-0.05F)),
				PartPose.offsetAndRotation(0.0F, -0.5F, -4.6F, 0.0349F, 0.0F, 0.0F));
		PartDefinition jaw = head.addOrReplaceChild("jaw",
				CubeListBuilder.create().texOffs(52, 72).addBox(-2.0F, 0.0F, -6.6F, 4.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(90, 81).addBox(-1.5F, -0.8F, -6.4F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 2.2F, -4.0F));
		PartDefinition fr = bear.addOrReplaceChild("fr", CubeListBuilder.create().texOffs(100, 0).addBox(-3.0F, -2.0F, -3.5F, 6.0F, 11.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.4F, -15.0F, -6.0F, 0.0463F, 0.0F, 0.0F));
		PartDefinition fr2 = fr.addOrReplaceChild("fr2", CubeListBuilder.create().texOffs(76, 45).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 7.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, -0.108F, 0.0F, 0.0F));
		PartDefinition fr3 = fr2.addOrReplaceChild("fr3",
				CubeListBuilder.create().texOffs(62, 60).addBox(-3.0F, -1.0F, -4.0F, 6.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(104, 81).addBox(-2.1667F, 0.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(108, 81)
						.addBox(-0.5F, 0.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(112, 81).addBox(1.1667F, 0.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0617F, 0.0F, 0.0F));
		PartDefinition fl = bear.addOrReplaceChild("fl", CubeListBuilder.create().texOffs(0, 27).addBox(-3.0F, -2.0F, -3.5F, 6.0F, 11.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.4F, -15.0F, -6.0F, 0.0463F, 0.0F, 0.0F));
		PartDefinition fl2 = fl.addOrReplaceChild("fl2", CubeListBuilder.create().texOffs(96, 45).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 7.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, -0.108F, 0.0F, 0.0F));
		PartDefinition fl3 = fl2.addOrReplaceChild("fl3",
				CubeListBuilder.create().texOffs(88, 60).addBox(-3.0F, -1.0F, -4.0F, 6.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(116, 81).addBox(-2.1667F, 0.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(120, 81)
						.addBox(-0.5F, 0.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(124, 81).addBox(1.1667F, 0.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.0617F, 0.0F, 0.0F));
		PartDefinition br = bear.addOrReplaceChild("br", CubeListBuilder.create().texOffs(26, 27).addBox(-3.0F, -2.0F, -3.5F, 6.0F, 11.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-4.4F, -15.0F, 9.0F, -0.0463F, 0.0F, 0.0F));
		PartDefinition br2 = br.addOrReplaceChild("br2", CubeListBuilder.create().texOffs(0, 60).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 7.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.108F, 0.0F, 0.0F));
		PartDefinition br3 = br2.addOrReplaceChild("br3",
				CubeListBuilder.create().texOffs(0, 72).addBox(-3.0F, -1.0F, -4.0F, 6.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(0, 87).addBox(-2.1667F, 0.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(4, 87)
						.addBox(-0.5F, 0.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(8, 87).addBox(1.1667F, 0.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.0617F, 0.0F, 0.0F));
		PartDefinition bl = bear.addOrReplaceChild("bl", CubeListBuilder.create().texOffs(52, 27).addBox(-3.0F, -2.0F, -3.5F, 6.0F, 11.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(4.4F, -15.0F, 9.0F, -0.0463F, 0.0F, 0.0F));
		PartDefinition bl2 = bl.addOrReplaceChild("bl2", CubeListBuilder.create().texOffs(20, 60).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 7.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.108F, 0.0F, 0.0F));
		PartDefinition bl3 = bl2.addOrReplaceChild("bl3",
				CubeListBuilder.create().texOffs(26, 72).addBox(-3.0F, -1.0F, -4.0F, 6.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(12, 87).addBox(-2.1667F, 0.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(16, 87)
						.addBox(-0.5F, 0.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(20, 87).addBox(1.1667F, 0.0F, -5.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.0617F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 256);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.neck.yRot += netHeadYaw * 0.00698F;
		this.neck.xRot += headPitch * 0.00698F;
		this.head.yRot += netHeadYaw * 0.00698F;
		this.head.xRot += headPitch * 0.00698F;
	}

}