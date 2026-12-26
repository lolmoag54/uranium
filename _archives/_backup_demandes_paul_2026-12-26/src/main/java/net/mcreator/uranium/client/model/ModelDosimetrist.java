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
public class ModelDosimetrist extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_dosimetrist"), "main");
	public final ModelPart figure;
	public final ModelPart leg_l;
	public final ModelPart shin_l;
	public final ModelPart leg_r;
	public final ModelPart shin_r;
	public final ModelPart body;
	public final ModelPart neck;
	public final ModelPart head;
	public final ModelPart dish_l;
	public final ModelPart dish_r;
	public final ModelPart arm_l;
	public final ModelPart fore_l;
	public final ModelPart arm_r;
	public final ModelPart fore_r;

	public ModelDosimetrist(ModelPart root) {
		super(root);
		this.figure = root.getChild("figure");
		this.leg_l = this.figure.getChild("leg_l");
		this.shin_l = this.leg_l.getChild("shin_l");
		this.leg_r = this.figure.getChild("leg_r");
		this.shin_r = this.leg_r.getChild("shin_r");
		this.body = this.figure.getChild("body");
		this.neck = this.body.getChild("neck");
		this.head = this.neck.getChild("head");
		this.dish_l = this.head.getChild("dish_l");
		this.dish_r = this.head.getChild("dish_r");
		this.arm_l = this.body.getChild("arm_l");
		this.fore_l = this.arm_l.getChild("fore_l");
		this.arm_r = this.body.getChild("arm_r");
		this.fore_r = this.arm_r.getChild("fore_r");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition figure = partdefinition.addOrReplaceChild("figure", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition leg_l = figure.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(42, 21).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(2.6F, -18.0F, 0.0F));
		PartDefinition shin_l = leg_l.addOrReplaceChild("shin_l",
				CubeListBuilder.create().texOffs(70, 37).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(0, 48).addBox(-2.0F, 7.0F, -3.5F, 4.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 9.0F, 0.0F));
		PartDefinition leg_r = figure.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(54, 21).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(-2.6F, -18.0F, 0.0F));
		PartDefinition shin_r = leg_r.addOrReplaceChild("shin_r",
				CubeListBuilder.create().texOffs(82, 37).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(20, 48).addBox(-2.0F, 7.0F, -3.5F, 4.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 9.0F, 0.0F));
		PartDefinition body = figure.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -15.0F, -3.0F, 10.0F, 15.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(76, 0).addBox(-5.5F, -4.0F, -3.5F, 11.0F, 11.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(0, 37)
						.addBox(-6.0F, -16.0F, -3.5F, 12.0F, 4.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(94, 37).addBox(-3.5F, -11.0F, -6.0F, 7.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(118, 48)
						.addBox(-2.5F, -10.0F, -6.6F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(112, 48).addBox(1.0F, -10.0F, -6.4F, 2.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(66, 21)
						.addBox(-3.0F, -14.0F, 3.0F, 6.0F, 9.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -18.0F, 0.0F));
		PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(40, 48).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -16.0F, -1.0F));
		PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(14, 21).addBox(-3.5F, -8.0F, -4.0F, 7.0F, 8.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(38, 37)
				.addBox(-3.9F, -6.0F, -4.4F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(20, 56).addBox(-2.0F, -2.0F, -4.6F, 4.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -4.0F, 0.0F));
		PartDefinition dish_l = head.addOrReplaceChild("dish_l", CubeListBuilder.create().texOffs(0, 56).addBox(0.0F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(32, 0)
				.addBox(2.5F, -5.0F, -5.0F, 1.0F, 10.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(52, 48).addBox(3.6F, -2.0F, -2.0F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.6F, -5.0F, 0.0F, 0.0F, -0.4887F, 0.0F));
		PartDefinition dish_r = head.addOrReplaceChild("dish_r", CubeListBuilder.create().texOffs(10, 56).addBox(-3.0F, -1.0F, -1.0F, 3.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(54, 0)
				.addBox(-3.5F, -5.0F, -5.0F, 1.0F, 10.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(62, 48).addBox(-4.6F, -2.0F, -2.0F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.6F, -5.0F, 0.0F, 0.0F, 0.4887F, 0.0F));
		PartDefinition arm_l = body.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(112, 0).addBox(-1.5F, -1.5F, -2.0F, 3.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(6.5F, -14.0F, 0.0F));
		PartDefinition fore_l = arm_l.addOrReplaceChild("fore_l",
				CubeListBuilder.create().texOffs(84, 21).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(72, 48).addBox(-1.5F, 9.0F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(114, 37)
						.addBox(-0.5F, 11.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(84, 48).addBox(-1.6F, 11.0F, -1.2F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(88, 48)
						.addBox(0.7F, 11.0F, -1.2F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 10.0F, 0.0F));
		PartDefinition arm_r = body.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(0, 21).addBox(-1.5F, -1.5F, -2.0F, 3.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(-6.5F, -14.0F, 0.0F));
		PartDefinition fore_r = arm_r.addOrReplaceChild("fore_r",
				CubeListBuilder.create().texOffs(92, 21).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(92, 48).addBox(-1.5F, 9.0F, -1.5F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(118, 37)
						.addBox(-0.5F, 11.0F, -0.5F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(104, 48).addBox(-1.6F, 11.0F, -1.2F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(108, 48)
						.addBox(0.7F, 11.0F, -1.2F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 10.0F, 0.0F));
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