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
public class ModelTurbineWarden extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_turbine_warden"), "main");
	public final ModelPart warden;
	public final ModelPart leg_l;
	public final ModelPart shin_l;
	public final ModelPart leg_r;
	public final ModelPart shin_r;
	public final ModelPart body;
	public final ModelPart rotor;
	public final ModelPart rotor2;
	public final ModelPart head;
	public final ModelPart arm_l;
	public final ModelPart fore_l;
	public final ModelPart arm_r;
	public final ModelPart fore_r;

	public ModelTurbineWarden(ModelPart root) {
		super(root);
		this.warden = root.getChild("warden");
		this.leg_l = this.warden.getChild("leg_l");
		this.shin_l = this.leg_l.getChild("shin_l");
		this.leg_r = this.warden.getChild("leg_r");
		this.shin_r = this.leg_r.getChild("shin_r");
		this.body = this.warden.getChild("body");
		this.rotor = this.body.getChild("rotor");
		this.rotor2 = this.rotor.getChild("rotor2");
		this.head = this.body.getChild("head");
		this.arm_l = this.body.getChild("arm_l");
		this.fore_l = this.arm_l.getChild("fore_l");
		this.arm_r = this.body.getChild("arm_r");
		this.fore_r = this.arm_r.getChild("fore_r");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition warden = partdefinition.addOrReplaceChild("warden", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition leg_l = warden.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(60, 0).addBox(-3.0F, 0.0F, -3.5F, 6.0F, 10.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(5.5F, -20.0F, 0.0F));
		PartDefinition shin_l = leg_l.addOrReplaceChild("shin_l", CubeListBuilder.create().texOffs(8, 27).addBox(-3.5F, -1.0F, -4.0F, 7.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(118, 60)
				.addBox(-4.0F, 7.0F, -6.0F, 8.0F, 3.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(126, 102).addBox(-1.0F, -2.0F, -5.0F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 10.0F, 0.0F));
		PartDefinition leg_r = warden.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(86, 0).addBox(-3.0F, 0.0F, -3.5F, 6.0F, 10.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offset(-5.5F, -20.0F, 0.0F));
		PartDefinition shin_r = leg_r.addOrReplaceChild("shin_r", CubeListBuilder.create().texOffs(38, 27).addBox(-3.5F, -1.0F, -4.0F, 7.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(0, 76)
				.addBox(-4.0F, 7.0F, -6.0F, 8.0F, 3.0F, 11.0F, new CubeDeformation(0.0F)).texOffs(132, 102).addBox(-1.0F, -2.0F, -5.0F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 10.0F, 0.0F));
		PartDefinition body = warden.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 90).addBox(-7.0F, -4.0F, -4.0F, 14.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(68, 27).addBox(-11.0F, -8.0F, -6.0F, 22.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(0, 44)
						.addBox(-11.0F, -27.0F, -6.0F, 22.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(-11.0F, -23.0F, -6.0F, 3.0F, 15.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(30, 0)
						.addBox(8.0F, -23.0F, -6.0F, 3.0F, 15.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(112, 0).addBox(-8.0F, -23.0F, 3.0F, 16.0F, 15.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(44, 90)
						.addBox(-4.0F, -19.0F, 4.0F, 8.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(94, 60).addBox(-9.0F, -30.0F, 3.0F, 3.0F, 12.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(106, 60)
						.addBox(6.0F, -30.0F, 3.0F, 3.0F, 12.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(78, 76).addBox(-11.5F, -29.0F, -5.0F, 6.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(110, 76)
						.addBox(5.5F, -29.0F, -5.0F, 6.0F, 3.0F, 10.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -20.0F, 0.0F));
		PartDefinition rotor = body.addOrReplaceChild("rotor", CubeListBuilder.create().texOffs(0, 102).addBox(-2.5F, -2.5F, -4.5F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 113)
				.addBox(-8.0F, -1.5F, -2.0F, 16.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(148, 0).addBox(-1.5F, -8.0F, -2.0F, 3.0F, 16.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -15.5F, -2.0F));
		PartDefinition rotor2 = rotor.addOrReplaceChild("rotor2",
				CubeListBuilder.create().texOffs(34, 113).addBox(-8.0F, -1.5F, -1.0F, 16.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 27).addBox(-1.5F, -8.0F, -1.0F, 3.0F, 16.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 1.5F, 0.0F, 0.0F, 0.7854F));
		PartDefinition head = body
				.addOrReplaceChild(
						"head", CubeListBuilder.create().texOffs(68, 44).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(68, 113).addBox(-3.0F, -6.0F, -4.6F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.0F))
								.texOffs(22, 102).addBox(-4.5F, -9.0F, -4.5F, 9.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(138, 102).addBox(-1.0F, -12.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
						PartPose.offset(0.0F, -27.0F, -1.0F));
		PartDefinition arm_l = body.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(100, 44).addBox(-3.5F, -3.0F, -4.0F, 7.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(58, 102).addBox(-4.0F, -4.0F, -4.5F, 8.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)),
				PartPose.offset(13.5F, -24.0F, 0.0F));
		PartDefinition fore_l = arm_l.addOrReplaceChild("fore_l", CubeListBuilder.create().texOffs(38, 76).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 9.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(0, 60)
				.addBox(-4.0F, 8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(68, 90).addBox(-4.5F, 10.0F, -4.5F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 5.0F, 0.0F));
		PartDefinition arm_r = body.addOrReplaceChild("arm_r",
				CubeListBuilder.create().texOffs(32, 60).addBox(-3.5F, -3.0F, -4.0F, 7.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(92, 102).addBox(-4.0F, -4.0F, -4.5F, 8.0F, 2.0F, 9.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-13.5F, -24.0F, 0.0F));
		PartDefinition fore_r = arm_r.addOrReplaceChild("fore_r", CubeListBuilder.create().texOffs(58, 76).addBox(-2.5F, 0.0F, -2.5F, 5.0F, 9.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(62, 60)
				.addBox(-4.0F, 8.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(104, 90).addBox(-4.5F, 10.0F, -4.5F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 5.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 160, 128);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.head.yRot += netHeadYaw * 0.0122F;
		this.head.xRot += headPitch * 0.0122F;
	}

}