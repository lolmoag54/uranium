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
public class ModelBrineCrawler extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_brine_crawler"), "main");
	public final ModelPart crab;
	public final ModelPart body;
	public final ModelPart arm_l;
	public final ModelPart claw_l;
	public final ModelPart leg0_l;
	public final ModelPart leg1_l;
	public final ModelPart leg2_l;
	public final ModelPart arm_r;
	public final ModelPart claw_r;
	public final ModelPart leg0_r;
	public final ModelPart leg1_r;
	public final ModelPart leg2_r;

	public ModelBrineCrawler(ModelPart root) {
		super(root);
		this.crab = root.getChild("crab");
		this.body = this.crab.getChild("body");
		this.arm_l = this.body.getChild("arm_l");
		this.claw_l = this.arm_l.getChild("claw_l");
		this.leg0_l = this.body.getChild("leg0_l");
		this.leg1_l = this.body.getChild("leg1_l");
		this.leg2_l = this.body.getChild("leg2_l");
		this.arm_r = this.body.getChild("arm_r");
		this.claw_r = this.arm_r.getChild("claw_r");
		this.leg0_r = this.body.getChild("leg0_r");
		this.leg1_r = this.body.getChild("leg1_r");
		this.leg2_r = this.body.getChild("leg2_r");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition crab = partdefinition.addOrReplaceChild("crab", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = crab.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -4.0F, -5.0F, 16.0F, 5.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(0, 27).addBox(-6.0F, -6.0F, -3.0F, 12.0F, 2.0F, 8.0F, new CubeDeformation(0.056F)).texOffs(0, 37)
						.addBox(-6.0F, 1.0F, -4.0F, 12.0F, 1.0F, 8.0F, new CubeDeformation(0.021F)).texOffs(18, 54).addBox(-5.0F, -8.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.077F)).texOffs(26, 54)
						.addBox(0.0F, -8.0F, 0.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.042F)).texOffs(34, 54).addBox(4.0F, -8.0F, 1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.008F)).texOffs(10, 54)
						.addBox(2.0F, -7.0F, -6.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.064F)).texOffs(14, 54).addBox(-3.0F, -7.0F, -6.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.029F)).texOffs(42, 54)
						.addBox(2.0F, -9.0F, -6.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.085F)).texOffs(46, 54).addBox(-3.0F, -9.0F, -6.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.051F)),
				PartPose.offset(0.0F, -7.0F, 0.0F));
		PartDefinition arm_l = body.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(0, 46).addBox(0.0F, -1.0F, -4.0F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.016F)), PartPose.offset(7.0F, -1.0F, -5.0F));
		PartDefinition claw_l = arm_l.addOrReplaceChild("claw_l", CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, -3.0F, -6.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.072F)).texOffs(32, 46)
				.addBox(-2.0F, -3.0F, -9.0F, 2.0F, 4.0F, 3.0F, new CubeDeformation(0.037F)).texOffs(52, 46).addBox(1.0F, -2.0F, -9.0F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.003F)), PartPose.offset(2.0F, 0.0F, -4.0F));
		PartDefinition leg0_l = body.addOrReplaceChild("leg0_l",
				CubeListBuilder.create().texOffs(50, 54).addBox(0.0F, -1.0F, 0.0F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.059F)).texOffs(40, 37).addBox(5.0F, -1.0F, 0.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.024F)),
				PartPose.offset(8.0F, 0.0F, -2.0F));
		PartDefinition leg1_l = body.addOrReplaceChild("leg1_l",
				CubeListBuilder.create().texOffs(0, 60).addBox(0.0F, -1.0F, 0.0F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.08F)).texOffs(44, 37).addBox(5.0F, -1.0F, 0.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.046F)),
				PartPose.offset(8.0F, 0.0F, 1.0F));
		PartDefinition leg2_l = body.addOrReplaceChild("leg2_l",
				CubeListBuilder.create().texOffs(12, 60).addBox(0.0F, -1.0F, 0.0F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.011F)).texOffs(48, 37).addBox(5.0F, -1.0F, 0.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.067F)),
				PartPose.offset(8.0F, 0.0F, 4.0F));
		PartDefinition arm_r = body.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(16, 46).addBox(-3.0F, -1.0F, -4.0F, 3.0F, 3.0F, 5.0F, new CubeDeformation(0.032F)), PartPose.offset(-7.0F, -1.0F, -5.0F));
		PartDefinition claw_r = arm_r.addOrReplaceChild("claw_r", CubeListBuilder.create().texOffs(22, 16).addBox(-3.0F, -3.0F, -6.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.088F)).texOffs(42, 46)
				.addBox(0.0F, -3.0F, -9.0F, 2.0F, 4.0F, 3.0F, new CubeDeformation(0.054F)).texOffs(0, 54).addBox(-3.0F, -2.0F, -9.0F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.019F)), PartPose.offset(-2.0F, 0.0F, -4.0F));
		PartDefinition leg0_r = body.addOrReplaceChild("leg0_r",
				CubeListBuilder.create().texOffs(24, 60).addBox(-5.0F, -1.0F, 0.0F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.075F)).texOffs(52, 37).addBox(-6.0F, -1.0F, 0.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.04F)),
				PartPose.offset(-8.0F, 0.0F, -2.0F));
		PartDefinition leg1_r = body.addOrReplaceChild("leg1_r",
				CubeListBuilder.create().texOffs(36, 60).addBox(-5.0F, -1.0F, 0.0F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.006F)).texOffs(56, 37).addBox(-6.0F, -1.0F, 0.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.062F)),
				PartPose.offset(-8.0F, 0.0F, 1.0F));
		PartDefinition leg2_r = body.addOrReplaceChild("leg2_r",
				CubeListBuilder.create().texOffs(48, 60).addBox(-5.0F, -1.0F, 0.0F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.027F)).texOffs(60, 37).addBox(-6.0F, -1.0F, 0.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.083F)),
				PartPose.offset(-8.0F, 0.0F, 4.0F));
		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}