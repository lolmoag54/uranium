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
public class ModelBoneSeeker extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_bone_seeker"), "main");
	public final ModelPart skeleton;
	public final ModelPart hips;
	public final ModelPart spine;
	public final ModelPart head;
	public final ModelPart jaw;
	public final ModelPart arm_r;
	public final ModelPart arm_r2;
	public final ModelPart arm_l;
	public final ModelPart arm_l2;
	public final ModelPart leg_r;
	public final ModelPart leg_r2;
	public final ModelPart leg_r3;
	public final ModelPart leg_l;
	public final ModelPart leg_l2;
	public final ModelPart leg_l3;

	public ModelBoneSeeker(ModelPart root) {
		super(root);
		this.skeleton = root.getChild("skeleton");
		this.hips = this.skeleton.getChild("hips");
		this.spine = this.hips.getChild("spine");
		this.head = this.spine.getChild("head");
		this.jaw = this.head.getChild("jaw");
		this.arm_r = this.spine.getChild("arm_r");
		this.arm_r2 = this.arm_r.getChild("arm_r2");
		this.arm_l = this.spine.getChild("arm_l");
		this.arm_l2 = this.arm_l.getChild("arm_l2");
		this.leg_r = this.skeleton.getChild("leg_r");
		this.leg_r2 = this.leg_r.getChild("leg_r2");
		this.leg_r3 = this.leg_r2.getChild("leg_r3");
		this.leg_l = this.skeleton.getChild("leg_l");
		this.leg_l2 = this.leg_l.getChild("leg_l2");
		this.leg_l3 = this.leg_l2.getChild("leg_l3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition skeleton = partdefinition.addOrReplaceChild("skeleton", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition hips = skeleton.addOrReplaceChild("hips",
				CubeListBuilder.create().texOffs(76, 14).addBox(-3.5F, -2.0F, -1.5F, 7.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(56, 27).addBox(-1.0F, -1.0F, -2.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -12.0F, 0.0F));
		PartDefinition spine = hips.addOrReplaceChild("spine",
				CubeListBuilder.create().texOffs(32, 0).addBox(-1.0F, -10.0F, -0.5F, 2.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(56, 0).addBox(-0.5F, -10.0F, 1.2F, 1.0F, 9.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(98, 27)
						.addBox(-4.5F, -10.0F, -3.0F, 9.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(86, 21).addBox(-4.5F, -10.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.06F)).texOffs(96, 21)
						.addBox(3.5F, -10.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.06F)).texOffs(0, 32).addBox(-4.5F, -8.0F, -3.0F, 9.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(106, 21)
						.addBox(-4.5F, -8.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(116, 21).addBox(3.5F, -8.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(20, 32)
						.addBox(-4.5F, -6.0F, -3.0F, 9.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 27).addBox(-4.5F, -6.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(10, 27)
						.addBox(3.5F, -6.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(40, 32).addBox(-3.5F, -4.0F, -3.0F, 7.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(20, 27)
						.addBox(-3.5F, -4.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(30, 27).addBox(2.5F, -4.0F, -2.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(96, 14)
						.addBox(-1.5F, -8.6F, -1.4F, 3.0F, 4.0F, 2.0F, new CubeDeformation(-0.35F)).texOffs(12, 21).addBox(-5.0F, -11.4F, -1.0F, 10.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.1745F, 0.0F, 0.0F));
		PartDefinition spine_r1 = spine.addOrReplaceChild("spine_r1", CubeListBuilder.create().texOffs(114, 14).addBox(0.0F, -4.0F, -0.6F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.0F, -11.0F, 2.0F, -0.6981F, 0.0F, -0.5236F));
		PartDefinition spine_r2 = spine.addOrReplaceChild("spine_r2", CubeListBuilder.create().texOffs(118, 14).addBox(0.0F, -4.0F, -0.6F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.4F, -12.0F, 2.0F, -0.6981F, 0.0F, 0.4189F));
		PartDefinition spine_r3 = spine.addOrReplaceChild("spine_r3", CubeListBuilder.create().texOffs(122, 14).addBox(0.0F, -4.0F, -0.6F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -9.0F, 2.0F, -0.6981F, 0.0F, -0.0698F));
		PartDefinition spine_r4 = spine.addOrReplaceChild("spine_r4", CubeListBuilder.create().texOffs(0, 21).addBox(0.0F, -4.0F, -0.6F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.0F, -8.0F, 2.0F, -0.6981F, 0.0F, 0.6981F));
		PartDefinition head = spine.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(54, 14).addBox(-3.0F, -2.4F, -4.0F, 6.0F, 1.0F, 5.0F, new CubeDeformation(0.12F)).texOffs(86, 27)
						.addBox(-3.0F, -6.0F, -4.4F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(92, 27).addBox(1.0F, -6.0F, -4.4F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(118, 27)
						.addBox(-0.5F, -4.0F, -4.3F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -11.4F, 0.0F, -0.1047F, 0.0F, 0.1047F));
		PartDefinition head_r5 = head.addOrReplaceChild("head_r5", CubeListBuilder.create().texOffs(40, 27).addBox(-1.0F, -2.4F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.4189F));
		PartDefinition head_r6 = head.addOrReplaceChild("head_r6", CubeListBuilder.create().texOffs(48, 27).addBox(-0.6F, -2.4F, 0.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.0F, -7.0F, 1.0F, -0.2443F, 0.0F, 0.6981F));
		PartDefinition jaw = head.addOrReplaceChild("jaw",
				CubeListBuilder.create().texOffs(0, 14).addBox(-3.0F, 0.0F, -5.0F, 6.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(56, 32).addBox(-2.5F, -0.8F, -4.8F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.06F)),
				PartPose.offset(0.0F, -1.6F, 1.0F));
		PartDefinition arm_r = spine.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(40, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.6F, -10.4F, 0.0F, -0.2793F, 0.0F, 0.0873F));
		PartDefinition arm_r2 = arm_r.addOrReplaceChild("arm_r2",
				CubeListBuilder.create().texOffs(60, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.06F)).texOffs(4, 21).addBox(-0.5F, 1.0F, 1.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.2F)).texOffs(38, 21)
						.addBox(-1.5F, 6.4F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(62, 27).addBox(-1.5F, 8.0F, -1.4F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.18F)).texOffs(66, 27)
						.addBox(-0.5F, 8.0F, -1.4F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.18F)).texOffs(70, 27).addBox(0.5F, 8.0F, -1.4F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.18F)),
				PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.5236F, 0.0F, 0.0F));
		PartDefinition arm_l = spine.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(48, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(92, 0).addBox(-2.5F, -3.0F, -2.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.6F, -10.4F, 0.0F, -0.2793F, 0.0F, -0.0873F));
		PartDefinition arm_l_r7 = arm_l.addOrReplaceChild("arm_l_r7", CubeListBuilder.create().texOffs(106, 14).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.3491F));
		PartDefinition arm_l2 = arm_l.addOrReplaceChild("arm_l2",
				CubeListBuilder.create().texOffs(68, 0).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.06F)).texOffs(8, 21).addBox(-0.5F, 1.0F, 1.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(-0.2F)).texOffs(50, 21)
						.addBox(-1.5F, 6.4F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(74, 27).addBox(-1.5F, 8.0F, -1.4F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.18F)).texOffs(78, 27)
						.addBox(-0.5F, 8.0F, -1.4F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.18F)).texOffs(82, 27).addBox(0.5F, 8.0F, -1.4F, 1.0F, 3.0F, 1.0F, new CubeDeformation(-0.18F)),
				PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.5236F, 0.0F, 0.0F));
		PartDefinition leg_r = skeleton.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(76, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.1F, -12.0F, 0.0F, -0.1741F, 0.0F, 0.0F));
		PartDefinition leg_r2 = leg_r.addOrReplaceChild("leg_r2",
				CubeListBuilder.create().texOffs(38, 14).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.06F)).texOffs(62, 21).addBox(-1.5F, -1.0F, -1.6F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.3836F, 0.0F, 0.0F));
		PartDefinition leg_r3 = leg_r2.addOrReplaceChild("leg_r3", CubeListBuilder.create().texOffs(110, 0).addBox(-1.5F, -0.6F, -3.4F, 3.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, -0.2094F, 0.0F, 0.0F));
		PartDefinition leg_l = skeleton.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(84, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.1F, -12.0F, 0.0F, -0.1741F, 0.0F, 0.0F));
		PartDefinition leg_l2 = leg_l.addOrReplaceChild("leg_l2",
				CubeListBuilder.create().texOffs(46, 14).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.06F)).texOffs(74, 21).addBox(-1.5F, -1.0F, -1.6F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.3836F, 0.0F, 0.0F));
		PartDefinition leg_l3 = leg_l2.addOrReplaceChild("leg_l3", CubeListBuilder.create().texOffs(22, 14).addBox(-1.5F, -0.6F, -3.4F, 3.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, -0.2094F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 80);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.head.yRot += netHeadYaw * 0.01396F;
		this.head.xRot += headPitch * 0.01396F;
	}

}