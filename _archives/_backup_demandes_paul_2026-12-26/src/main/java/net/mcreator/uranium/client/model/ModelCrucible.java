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
public class ModelCrucible extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_crucible"), "main");
	public final ModelPart crucible;
	public final ModelPart leg_fl;
	public final ModelPart foot_fl;
	public final ModelPart leg_bl;
	public final ModelPart foot_bl;
	public final ModelPart leg_fr;
	public final ModelPart foot_fr;
	public final ModelPart leg_br;
	public final ModelPart foot_br;
	public final ModelPart body;
	public final ModelPart arm_l;
	public final ModelPart hook_l;
	public final ModelPart arm_r;
	public final ModelPart hook_r;

	public ModelCrucible(ModelPart root) {
		super(root);
		this.crucible = root.getChild("crucible");
		this.leg_fl = this.crucible.getChild("leg_fl");
		this.foot_fl = this.leg_fl.getChild("foot_fl");
		this.leg_bl = this.crucible.getChild("leg_bl");
		this.foot_bl = this.leg_bl.getChild("foot_bl");
		this.leg_fr = this.crucible.getChild("leg_fr");
		this.foot_fr = this.leg_fr.getChild("foot_fr");
		this.leg_br = this.crucible.getChild("leg_br");
		this.foot_br = this.leg_br.getChild("foot_br");
		this.body = this.crucible.getChild("body");
		this.arm_l = this.body.getChild("arm_l");
		this.hook_l = this.arm_l.getChild("hook_l");
		this.arm_r = this.body.getChild("arm_r");
		this.hook_r = this.arm_r.getChild("hook_r");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition crucible = partdefinition.addOrReplaceChild("crucible", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition leg_fl = crucible.addOrReplaceChild("leg_fl",
				CubeListBuilder.create().texOffs(60, 72).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 103).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(9.0F, -14.0F, -7.0F, 0.0F, 0.0F, -0.1396F));
		PartDefinition foot_fl = leg_fl.addOrReplaceChild("foot_fl",
				CubeListBuilder.create().texOffs(28, 103).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(6, 89).addBox(-4.0F, 5.0F, -4.5F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.1396F));
		PartDefinition leg_bl = crucible.addOrReplaceChild("leg_bl",
				CubeListBuilder.create().texOffs(84, 72).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(48, 103).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(9.0F, -14.0F, 7.0F, 0.0F, 0.0F, -0.1396F));
		PartDefinition foot_bl = leg_bl.addOrReplaceChild("foot_bl",
				CubeListBuilder.create().texOffs(76, 103).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(38, 89).addBox(-4.0F, 5.0F, -4.5F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.1396F));
		PartDefinition leg_fr = crucible.addOrReplaceChild("leg_fr",
				CubeListBuilder.create().texOffs(108, 72).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(96, 103).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-9.0F, -14.0F, -7.0F, 0.0F, 0.0F, 0.1396F));
		PartDefinition foot_fr = leg_fr.addOrReplaceChild("foot_fr",
				CubeListBuilder.create().texOffs(124, 103).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(70, 89).addBox(-4.0F, 5.0F, -4.5F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, -0.1396F));
		PartDefinition leg_br = crucible.addOrReplaceChild("leg_br",
				CubeListBuilder.create().texOffs(132, 72).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 9.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 113).addBox(-3.5F, -3.0F, -3.5F, 7.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-9.0F, -14.0F, 7.0F, 0.0F, 0.0F, 0.1396F));
		PartDefinition foot_br = leg_br.addOrReplaceChild("foot_br",
				CubeListBuilder.create().texOffs(28, 113).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(102, 89).addBox(-4.0F, 5.0F, -4.5F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, -0.1396F));
		PartDefinition body = crucible.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(76, 0).addBox(-10.0F, -4.0F, -9.0F, 20.0F, 4.0F, 18.0F, new CubeDeformation(0.0F)).texOffs(84, 32).addBox(-12.0F, -20.0F, -11.0F, 24.0F, 16.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(0, 53)
						.addBox(-12.0F, -20.0F, 8.0F, 24.0F, 16.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(-12.0F, -20.0F, -8.0F, 3.0F, 16.0F, 16.0F, new CubeDeformation(0.0F)).texOffs(38, 0)
						.addBox(9.0F, -20.0F, -8.0F, 3.0F, 16.0F, 16.0F, new CubeDeformation(0.0F)).texOffs(54, 53).addBox(-9.0F, -17.0F, -8.0F, 18.0F, 3.0F, 16.0F, new CubeDeformation(0.0F)).texOffs(0, 123)
						.addBox(-13.0F, -22.0F, -12.0F, 26.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(58, 123).addBox(-13.0F, -22.0F, 9.0F, 26.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(0, 32)
						.addBox(-13.0F, -22.0F, -9.0F, 3.0F, 3.0F, 18.0F, new CubeDeformation(0.0F)).texOffs(42, 32).addBox(10.0F, -22.0F, -9.0F, 3.0F, 3.0F, 18.0F, new CubeDeformation(0.0F)).texOffs(96, 113)
						.addBox(-3.0F, -23.0F, -15.0F, 6.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(0, 129).addBox(-5.0F, -13.0F, -11.8F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(8, 129)
						.addBox(2.0F, -13.0F, -11.8F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(16, 129).addBox(-5.0F, -8.0F, -11.6F, 10.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 89)
						.addBox(-9.0F, -19.0F, -11.6F, 2.0F, 13.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(48, 113).addBox(6.0F, -19.0F, -11.6F, 3.0F, 9.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -14.0F, 0.0F));
		PartDefinition arm_l = body.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(56, 113).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(28, 72).addBox(-2.0F, 1.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offset(14.0F, -16.0F, -1.0F));
		PartDefinition hook_l = arm_l.addOrReplaceChild("hook_l", CubeListBuilder.create().texOffs(122, 53).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 9.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(116, 123)
				.addBox(-3.4F, 6.0F, -5.6F, 7.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(116, 113).addBox(-1.0F, 8.0F, -8.0F, 2.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 12.0F, 0.0F));
		PartDefinition arm_r = body.addOrReplaceChild("arm_r",
				CubeListBuilder.create().texOffs(76, 113).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(44, 72).addBox(-2.0F, 1.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-14.0F, -16.0F, -1.0F));
		PartDefinition hook_r = arm_r.addOrReplaceChild("hook_r", CubeListBuilder.create().texOffs(0, 72).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 9.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(136, 123)
				.addBox(-3.4F, 6.0F, -5.6F, 7.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(130, 113).addBox(-1.0F, 8.0F, -8.0F, 2.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 12.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 160, 160);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}