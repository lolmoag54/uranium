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
public class ModelRoofRover extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_roof_rover"), "main");
	public final ModelPart rover;
	public final ModelPart body;
	public final ModelPart track_r;
	public final ModelPart track_rw0;
	public final ModelPart track_rw1;
	public final ModelPart track_rw2;
	public final ModelPart track_rw3;
	public final ModelPart track_l;
	public final ModelPart track_lw0;
	public final ModelPart track_lw1;
	public final ModelPart track_lw2;
	public final ModelPart track_lw3;
	public final ModelPart arm;
	public final ModelPart blade;
	public final ModelPart beacon;
	public final ModelPart hatch;

	public ModelRoofRover(ModelPart root) {
		super(root);
		this.rover = root.getChild("rover");
		this.body = this.rover.getChild("body");
		this.track_r = this.rover.getChild("track_r");
		this.track_rw0 = this.track_r.getChild("track_rw0");
		this.track_rw1 = this.track_r.getChild("track_rw1");
		this.track_rw2 = this.track_r.getChild("track_rw2");
		this.track_rw3 = this.track_r.getChild("track_rw3");
		this.track_l = this.rover.getChild("track_l");
		this.track_lw0 = this.track_l.getChild("track_lw0");
		this.track_lw1 = this.track_l.getChild("track_lw1");
		this.track_lw2 = this.track_l.getChild("track_lw2");
		this.track_lw3 = this.track_l.getChild("track_lw3");
		this.arm = this.body.getChild("arm");
		this.blade = this.arm.getChild("blade");
		this.beacon = this.body.getChild("beacon");
		this.hatch = this.body.getChild("hatch");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition rover = partdefinition.addOrReplaceChild("rover", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = rover.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 52).addBox(-6.0F, -4.0F, -8.0F, 12.0F, 6.0F, 17.0F, new CubeDeformation(0.0F)).texOffs(88, 27).addBox(-5.0F, -8.0F, 0.0F, 10.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(0, 75)
						.addBox(-5.5F, -8.6F, -0.6F, 11.0F, 1.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(94, 85).addBox(-4.0F, -7.0F, -1.0F, 8.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(42, 85)
						.addBox(-5.0F, -3.0F, -9.0F, 10.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(80, 85).addBox(-3.0F, -3.0F, 8.6F, 6.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(120, 52)
						.addBox(2.6F, -11.0F, 5.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(112, 85).addBox(2.1F, -12.0F, 4.5F, 3.0F, 1.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(120, 75)
						.addBox(-5.0F, -5.4F, -7.6F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(122, 0).addBox(-5.0F, -5.4F, -8.2F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(0, 85)
						.addBox(-6.4F, -6.0F, 2.0F, 1.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(44, 92).addBox(3.0F, -5.4F, -7.6F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(104, 92)
						.addBox(3.0F, -5.4F, -8.2F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(10, 85).addBox(5.4F, -6.0F, 2.0F, 1.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -9.0F, 0.0F));
		PartDefinition track_r = rover.addOrReplaceChild("track_r",
				CubeListBuilder.create().texOffs(0, 27).addBox(-2.0F, -3.0F, -9.0F, 4.0F, 7.0F, 18.0F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(-2.0F, -2.0F, -11.0F, 4.0F, 5.0F, 22.0F, new CubeDeformation(0.06F)).texOffs(110, 92)
						.addBox(-2.5F, 3.2F, -10.0F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 96).addBox(-2.5F, -3.4F, -8.0F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.12F)).texOffs(12, 96)
						.addBox(-2.5F, 3.2F, -7.4F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(24, 96).addBox(-2.5F, -3.4F, -5.9F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(36, 96)
						.addBox(-2.5F, 3.2F, -4.8F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(48, 96).addBox(-2.5F, -3.4F, -3.8F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(60, 96)
						.addBox(-2.5F, 3.2F, -2.2F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(72, 96).addBox(-2.5F, -3.4F, -1.7F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(84, 96)
						.addBox(-2.5F, 3.2F, 0.4F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(96, 96).addBox(-2.5F, -3.4F, 0.4F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(108, 96)
						.addBox(-2.5F, 3.2F, 3.0F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 98).addBox(-2.5F, -3.4F, 2.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(12, 98)
						.addBox(-2.5F, 3.2F, 5.6F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(24, 98).addBox(-2.5F, -3.4F, 4.6F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(36, 98)
						.addBox(-2.5F, 3.2F, 8.2F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(48, 98).addBox(-2.5F, -3.4F, 6.7F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-8.0F, -4.0F, 0.0F));
		PartDefinition track_rw0 = track_r.addOrReplaceChild("track_rw0",
				CubeListBuilder.create().texOffs(40, 75).addBox(-0.5F, -2.0F, -2.0F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(124, 27).addBox(-0.6F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.16F)),
				PartPose.offset(-2.0F, 0.6F, -7.2F));
		PartDefinition track_rw1 = track_r.addOrReplaceChild("track_rw1",
				CubeListBuilder.create().texOffs(50, 75).addBox(-0.5F, -2.0F, -2.0F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(124, 85).addBox(-0.6F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.16F)),
				PartPose.offset(-2.0F, 0.6F, -2.4F));
		PartDefinition track_rw2 = track_r.addOrReplaceChild("track_rw2",
				CubeListBuilder.create().texOffs(60, 75).addBox(-0.5F, -2.0F, -2.0F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(122, 92).addBox(-0.6F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.16F)),
				PartPose.offset(-2.0F, 0.6F, 2.4F));
		PartDefinition track_rw3 = track_r.addOrReplaceChild("track_rw3",
				CubeListBuilder.create().texOffs(70, 75).addBox(-0.5F, -2.0F, -2.0F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(120, 96).addBox(-0.6F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.16F)),
				PartPose.offset(-2.0F, 0.6F, 7.2F));
		PartDefinition track_l = rover.addOrReplaceChild("track_l",
				CubeListBuilder.create().texOffs(44, 27).addBox(-2.0F, -3.0F, -9.0F, 4.0F, 7.0F, 18.0F, new CubeDeformation(0.0F)).texOffs(52, 0).addBox(-2.0F, -2.0F, -11.0F, 4.0F, 5.0F, 22.0F, new CubeDeformation(0.06F)).texOffs(60, 98)
						.addBox(-2.5F, 3.2F, -10.0F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(72, 98).addBox(-2.5F, -3.4F, -8.0F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.12F)).texOffs(84, 98)
						.addBox(-2.5F, 3.2F, -7.4F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(96, 98).addBox(-2.5F, -3.4F, -5.9F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(108, 98)
						.addBox(-2.5F, 3.2F, -4.8F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 100).addBox(-2.5F, -3.4F, -3.8F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(12, 100)
						.addBox(-2.5F, 3.2F, -2.2F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(24, 100).addBox(-2.5F, -3.4F, -1.7F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(36, 100)
						.addBox(-2.5F, 3.2F, 0.4F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(48, 100).addBox(-2.5F, -3.4F, 0.4F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(60, 100)
						.addBox(-2.5F, 3.2F, 3.0F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(72, 100).addBox(-2.5F, -3.4F, 2.5F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(84, 100)
						.addBox(-2.5F, 3.2F, 5.6F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(96, 100).addBox(-2.5F, -3.4F, 4.6F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(108, 100)
						.addBox(-2.5F, 3.2F, 8.2F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 102).addBox(-2.5F, -3.4F, 6.7F, 5.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(8.0F, -4.0F, 0.0F));
		PartDefinition track_lw0 = track_l.addOrReplaceChild("track_lw0",
				CubeListBuilder.create().texOffs(80, 75).addBox(-0.5F, -2.0F, -2.0F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(124, 96).addBox(-0.4F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.16F)),
				PartPose.offset(2.0F, 0.6F, -7.2F));
		PartDefinition track_lw1 = track_l.addOrReplaceChild("track_lw1",
				CubeListBuilder.create().texOffs(90, 75).addBox(-0.5F, -2.0F, -2.0F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(120, 98).addBox(-0.4F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.16F)),
				PartPose.offset(2.0F, 0.6F, -2.4F));
		PartDefinition track_lw2 = track_l.addOrReplaceChild("track_lw2",
				CubeListBuilder.create().texOffs(100, 75).addBox(-0.5F, -2.0F, -2.0F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(124, 98).addBox(-0.4F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.16F)),
				PartPose.offset(2.0F, 0.6F, 2.4F));
		PartDefinition track_lw3 = track_l.addOrReplaceChild("track_lw3",
				CubeListBuilder.create().texOffs(110, 75).addBox(-0.5F, -2.0F, -2.0F, 1.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(120, 100).addBox(-0.4F, -0.5F, -0.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.16F)),
				PartPose.offset(2.0F, 0.6F, 7.2F));
		PartDefinition arm = body.addOrReplaceChild("arm",
				CubeListBuilder.create().texOffs(104, 0).addBox(-6.0F, 0.0F, -6.0F, 2.0F, 2.0F, 7.0F, new CubeDeformation(0.06F)).texOffs(102, 52).addBox(4.0F, 0.0F, -6.0F, 2.0F, 2.0F, 7.0F, new CubeDeformation(0.06F)),
				PartPose.offset(0.0F, 0.0F, -8.0F));
		PartDefinition blade = arm.addOrReplaceChild("blade", CubeListBuilder.create().texOffs(58, 52).addBox(-10.0F, -5.0F, -1.4F, 20.0F, 9.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(0, 92)
				.addBox(-10.0F, 3.4F, -2.4F, 20.0F, 2.0F, 2.0F, new CubeDeformation(0.06F)).texOffs(60, 92).addBox(-10.0F, -5.4F, -1.8F, 20.0F, 1.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, 2.0F, -6.0F, -0.1396F, 0.0F, 0.0F));
		PartDefinition beacon = body.addOrReplaceChild("beacon", CubeListBuilder.create().texOffs(52, 92).addBox(-1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(-3.0F, -8.6F, 3.0F));
		PartDefinition hatch = body.addOrReplaceChild("hatch",
				CubeListBuilder.create().texOffs(20, 85).addBox(-3.0F, -0.6F, -5.0F, 6.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(64, 85).addBox(-2.0F, 0.0F, -4.4F, 4.0F, 1.0F, 4.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(0.0F, -8.4F, 7.6F));
		return LayerDefinition.create(meshdefinition, 128, 192);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}