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
public class ModelTwinVulture extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_twin_vulture"), "main");
	public final ModelPart vulture;
	public final ModelPart body;
	public final ModelPart tail;
	public final ModelPart wing_r;
	public final ModelPart wing_r2;
	public final ModelPart wing_l;
	public final ModelPart wing_l2;
	public final ModelPart neck_r;
	public final ModelPart neck_r2;
	public final ModelPart neck_r3;
	public final ModelPart neck_r4;
	public final ModelPart neck_l;
	public final ModelPart neck_l2;
	public final ModelPart neck_l3;
	public final ModelPart neck_l4;
	public final ModelPart leg_r;
	public final ModelPart leg_r2;
	public final ModelPart leg_l;
	public final ModelPart leg_l2;

	public ModelTwinVulture(ModelPart root) {
		super(root);
		this.vulture = root.getChild("vulture");
		this.body = this.vulture.getChild("body");
		this.tail = this.body.getChild("tail");
		this.wing_r = this.body.getChild("wing_r");
		this.wing_r2 = this.wing_r.getChild("wing_r2");
		this.wing_l = this.body.getChild("wing_l");
		this.wing_l2 = this.wing_l.getChild("wing_l2");
		this.neck_r = this.body.getChild("neck_r");
		this.neck_r2 = this.neck_r.getChild("neck_r2");
		this.neck_r3 = this.neck_r2.getChild("neck_r3");
		this.neck_r4 = this.neck_r3.getChild("neck_r4");
		this.neck_l = this.body.getChild("neck_l");
		this.neck_l2 = this.neck_l.getChild("neck_l2");
		this.neck_l3 = this.neck_l2.getChild("neck_l3");
		this.neck_l4 = this.neck_l3.getChild("neck_l4");
		this.leg_r = this.body.getChild("leg_r");
		this.leg_r2 = this.leg_r.getChild("leg_r2");
		this.leg_l = this.body.getChild("leg_l");
		this.leg_l2 = this.leg_l.getChild("leg_l2");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition vulture = partdefinition.addOrReplaceChild("vulture", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = vulture.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-3.5F, -4.0F, -5.0F, 7.0F, 7.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(106, 0).addBox(-3.0F, -3.0F, 4.0F, 6.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(114, 17)
						.addBox(-2.5F, -2.6F, -6.0F, 5.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(54, 36).addBox(-4.0F, -4.4F, -5.6F, 8.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(16, 36)
						.addBox(-1.5F, 2.4F, -3.0F, 3.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(98, 53).addBox(-2.0F, -0.6F, -6.4F, 4.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, 0.1047F, 0.0F, 0.0F));
		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create(), PartPose.offsetAndRotation(0.0F, -1.6F, 7.4F, 0.1396F, 0.0F, 0.0F));
		PartDefinition tail_r1 = tail.addOrReplaceChild("tail_r1", CubeListBuilder.create().texOffs(34, 0).addBox(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.4538F, 0.0F));
		PartDefinition tail_r2 = tail.addOrReplaceChild("tail_r2", CubeListBuilder.create().texOffs(58, 0).addBox(-1.5F, -0.3F, 0.0F, 3.0F, 1.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, -0.1571F, 0.0F));
		PartDefinition tail_r3 = tail.addOrReplaceChild("tail_r3", CubeListBuilder.create().texOffs(82, 0).addBox(-1.5F, -0.5F, 0.0F, 3.0F, 1.0F, 9.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.1571F, 0.0F));
		PartDefinition tail_r4 = tail.addOrReplaceChild("tail_r4", CubeListBuilder.create().texOffs(0, 17).addBox(-1.5F, -0.3F, 0.0F, 3.0F, 1.0F, 9.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.4538F, 0.0F));
		PartDefinition wing_r = body.addOrReplaceChild("wing_r", CubeListBuilder.create().texOffs(0, 44).addBox(-10.0F, -1.0F, -2.0F, 10.0F, 2.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(24, 17)
				.addBox(-10.0F, -0.4F, 0.6F, 10.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(74, 49).addBox(-9.0F, -1.3F, -1.4F, 8.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)), PartPose.offset(-3.4F, -2.6F, -2.6F));
		PartDefinition wing_r2 = wing_r.addOrReplaceChild("wing_r2",
				CubeListBuilder.create().texOffs(30, 49).addBox(-9.0F, -0.8F, -1.2F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.1F)).texOffs(18, 27).addBox(-8.0F, -0.4F, 0.6F, 8.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-10.0F, 0.0F, -0.6F));
		PartDefinition wing_r2_r5 = wing_r2.addOrReplaceChild("wing_r2_r5", CubeListBuilder.create().texOffs(114, 49).addBox(-5.0F, -0.3F, -1.0F, 5.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-9.0F, 0.0F, -0.2F, 0.0F, -0.1396F, 0.0F));
		PartDefinition wing_r2_r6 = wing_r2.addOrReplaceChild("wing_r2_r6", CubeListBuilder.create().texOffs(0, 53).addBox(-5.0F, -0.18F, -1.0F, 5.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-7.8F, 0.0F, 1.8F, 0.0F, 0.0698F, 0.0F));
		PartDefinition wing_r2_r7 = wing_r2.addOrReplaceChild("wing_r2_r7", CubeListBuilder.create().texOffs(14, 53).addBox(-5.0F, -0.06F, -1.0F, 5.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.6F, 0.0F, 3.8F, 0.0F, 0.2793F, 0.0F));
		PartDefinition wing_r2_r8 = wing_r2.addOrReplaceChild("wing_r2_r8", CubeListBuilder.create().texOffs(28, 53).addBox(-5.0F, 0.06F, -1.0F, 5.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.4F, 0.0F, 5.8F, 0.0F, 0.4887F, 0.0F));
		PartDefinition wing_l = body.addOrReplaceChild("wing_l", CubeListBuilder.create().texOffs(26, 44).addBox(0.0F, -1.0F, -2.0F, 10.0F, 2.0F, 3.0F, new CubeDeformation(0.06F)).texOffs(60, 17)
				.addBox(0.0F, -0.4F, 0.6F, 10.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(94, 49).addBox(1.0F, -1.3F, -1.4F, 8.0F, 1.0F, 2.0F, new CubeDeformation(-0.1F)), PartPose.offset(3.4F, -2.6F, -2.6F));
		PartDefinition wing_l2 = wing_l.addOrReplaceChild("wing_l2",
				CubeListBuilder.create().texOffs(52, 49).addBox(0.0F, -0.8F, -1.2F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.1F)).texOffs(48, 27).addBox(0.0F, -0.4F, 0.6F, 8.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offset(10.0F, 0.0F, -0.6F));
		PartDefinition wing_l2_r9 = wing_l2.addOrReplaceChild("wing_l2_r9", CubeListBuilder.create().texOffs(42, 53).addBox(0.0F, -0.3F, -1.0F, 5.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(9.0F, 0.0F, -0.2F, 0.0F, 0.1396F, 0.0F));
		PartDefinition wing_l2_r10 = wing_l2.addOrReplaceChild("wing_l2_r10", CubeListBuilder.create().texOffs(56, 53).addBox(0.0F, -0.18F, -1.0F, 5.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(7.8F, 0.0F, 1.8F, 0.0F, -0.0698F, 0.0F));
		PartDefinition wing_l2_r11 = wing_l2.addOrReplaceChild("wing_l2_r11", CubeListBuilder.create().texOffs(70, 53).addBox(0.0F, -0.06F, -1.0F, 5.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.6F, 0.0F, 3.8F, 0.0F, -0.2793F, 0.0F));
		PartDefinition wing_l2_r12 = wing_l2.addOrReplaceChild("wing_l2_r12", CubeListBuilder.create().texOffs(84, 53).addBox(0.0F, 0.06F, -1.0F, 5.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.4F, 0.0F, 5.8F, 0.0F, -0.4887F, 0.0F));
		PartDefinition neck_r = body.addOrReplaceChild("neck_r",
				CubeListBuilder.create().texOffs(96, 17).addBox(-1.5F, -1.5F, -5.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(104, 36).addBox(-2.0F, -2.0F, -1.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(-1.9F, -2.6F, -5.0F, -0.5934F, 0.2443F, 0.0F));
		PartDefinition neck_r2 = neck_r.addOrReplaceChild("neck_r2", CubeListBuilder.create().texOffs(78, 27).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -4.6F, 1.0123F, -0.0698F, 0.0F));
		PartDefinition neck_r3 = neck_r2.addOrReplaceChild("neck_r3",
				CubeListBuilder.create().texOffs(94, 27).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(76, 36).addBox(-1.5F, -1.4F, -7.0F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(8, 49)
						.addBox(-1.0F, -0.8F, -8.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(14, 49).addBox(-2.4F, -1.6F, -3.4F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(116, 53)
						.addBox(1.4F, -1.2F, -2.8F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(76, 44).addBox(-0.5F, -2.6F, -3.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -4.6F, -0.3142F, -0.0349F, 0.0F));
		PartDefinition neck_r4 = neck_r3.addOrReplaceChild("neck_r4", CubeListBuilder.create().texOffs(52, 44).addBox(-1.0F, 0.0F, -4.0F, 2.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.8F, -3.6F, 0.0698F, 0.0F, 0.0F));
		PartDefinition neck_l = body.addOrReplaceChild("neck_l",
				CubeListBuilder.create().texOffs(0, 27).addBox(-1.5F, -1.5F, -5.0F, 3.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(116, 36).addBox(-2.0F, -2.0F, -1.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(1.9F, -2.6F, -5.0F, -0.5934F, -0.2443F, 0.0F));
		PartDefinition neck_l2 = neck_l.addOrReplaceChild("neck_l2", CubeListBuilder.create().texOffs(110, 27).addBox(-1.0F, -1.0F, -5.0F, 2.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -4.6F, 1.0123F, 0.0698F, 0.0F));
		PartDefinition neck_l3 = neck_l2.addOrReplaceChild("neck_l3",
				CubeListBuilder.create().texOffs(0, 36).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(90, 36).addBox(-1.5F, -1.4F, -7.0F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(20, 49)
						.addBox(-1.0F, -0.8F, -8.0F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(120, 53).addBox(1.4F, -1.2F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(124, 53)
						.addBox(-2.4F, -1.2F, -3.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(108, 53).addBox(-1.5F, -3.0F, -3.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(112, 53)
						.addBox(0.2F, -3.4F, -2.0F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -4.6F, -0.3142F, 0.0349F, 0.0F));
		PartDefinition neck_l4 = neck_l3.addOrReplaceChild("neck_l4", CubeListBuilder.create().texOffs(64, 44).addBox(-1.0F, 0.0F, -4.0F, 2.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.8F, -3.6F, 0.0698F, 0.0F, 0.0F));
		PartDefinition leg_r = body.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(34, 36).addBox(-1.0F, -0.6F, -1.0F, 2.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-1.8F, 2.2F, 2.0F, 0.4887F, 0.0F, 0.0F));
		PartDefinition leg_r2 = leg_r.addOrReplaceChild("leg_r2", CubeListBuilder.create().texOffs(124, 44).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, -0.4189F, 0.0F, 0.0F));
		PartDefinition leg_r2_r13 = leg_r2.addOrReplaceChild("leg_r2_r13", CubeListBuilder.create().texOffs(84, 44).addBox(-1.4F, -0.4F, -2.6F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.2443F, 0.2793F, 0.0F));
		PartDefinition leg_r2_r14 = leg_r2.addOrReplaceChild("leg_r2_r14", CubeListBuilder.create().texOffs(92, 44).addBox(-0.5F, -0.4F, -2.6F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.2443F, 0.0F, 0.0F));
		PartDefinition leg_r2_r15 = leg_r2.addOrReplaceChild("leg_r2_r15", CubeListBuilder.create().texOffs(100, 44).addBox(0.4F, -0.4F, -2.6F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.2443F, -0.2793F, 0.0F));
		PartDefinition leg_l = body.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(44, 36).addBox(-1.0F, -0.6F, -1.0F, 2.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(1.8F, 2.2F, 2.0F, 0.4887F, 0.0F, 0.0F));
		PartDefinition leg_l2 = leg_l.addOrReplaceChild("leg_l2", CubeListBuilder.create().texOffs(26, 49).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, -0.4189F, 0.0F, 0.0F));
		PartDefinition leg_l2_r16 = leg_l2.addOrReplaceChild("leg_l2_r16", CubeListBuilder.create().texOffs(108, 44).addBox(-1.4F, -0.4F, -2.6F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.2443F, 0.2793F, 0.0F));
		PartDefinition leg_l2_r17 = leg_l2.addOrReplaceChild("leg_l2_r17", CubeListBuilder.create().texOffs(116, 44).addBox(-0.5F, -0.4F, -2.6F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.2443F, 0.0F, 0.0F));
		PartDefinition leg_l2_r18 = leg_l2.addOrReplaceChild("leg_l2_r18", CubeListBuilder.create().texOffs(0, 49).addBox(0.4F, -0.4F, -2.6F, 1.0F, 1.0F, 3.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.2443F, -0.2793F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 96);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.neck_r.yRot += netHeadYaw * 0.00698F;
		this.neck_r.xRot += headPitch * 0.00698F;
		this.neck_l.yRot += netHeadYaw * 0.00698F;
		this.neck_l.xRot += headPitch * 0.00698F;
	}

}