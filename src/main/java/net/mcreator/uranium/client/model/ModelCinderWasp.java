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
public class ModelCinderWasp extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_cinder_wasp"), "main");
	public final ModelPart hull;
	public final ModelPart turret;
	public final ModelPart gun;
	public final ModelPart rotor0;
	public final ModelPart tail0;
	public final ModelPart wheel0;
	public final ModelPart wheel0b;
	public final ModelPart wheel1;
	public final ModelPart wheel1b;
	public final ModelPart wheel2;
	public final ModelPart wheel2b;

	public ModelCinderWasp(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.turret = this.hull.getChild("turret");
		this.gun = this.turret.getChild("gun");
		this.rotor0 = this.hull.getChild("rotor0");
		this.tail0 = this.hull.getChild("tail0");
		this.wheel0 = this.hull.getChild("wheel0");
		this.wheel0b = this.wheel0.getChild("wheel0b");
		this.wheel1 = this.hull.getChild("wheel1");
		this.wheel1b = this.wheel1.getChild("wheel1b");
		this.wheel2 = this.hull.getChild("wheel2");
		this.wheel2b = this.wheel2.getChild("wheel2b");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hull = partdefinition.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(242, 0).addBox(-9.0F, -28.0F, -26.0F, 18.0F, 18.0F, 40.0F, new CubeDeformation(0.0F)).texOffs(356, 117).addBox(-7.0F, -26.0F, -40.0F, 14.0F, 13.0F, 14.0F, new CubeDeformation(0.031F)).texOffs(270, 147)
						.addBox(-5.0F, -22.0F, -48.0F, 10.0F, 8.0F, 8.0F, new CubeDeformation(0.012F)).texOffs(52, 147).addBox(-6.0F, -33.0F, -36.0F, 12.0F, 8.0F, 14.0F, new CubeDeformation(0.043F)).texOffs(0, 147)
						.addBox(-6.0F, -37.0F, -20.0F, 12.0F, 10.0F, 14.0F, new CubeDeformation(0.024F)).texOffs(116, 117).addBox(-7.0F, -34.0F, -6.0F, 14.0F, 7.0F, 22.0F, new CubeDeformation(0.004F)).texOffs(0, 117)
						.addBox(7.0F, -35.0F, -4.0F, 7.0F, 8.0F, 22.0F, new CubeDeformation(0.035F)).texOffs(58, 117).addBox(-14.0F, -35.0F, -4.0F, 7.0F, 8.0F, 22.0F, new CubeDeformation(0.016F)).texOffs(434, 171)
						.addBox(8.0F, -34.0F, -5.0F, 5.0F, 6.0F, 1.0F, new CubeDeformation(0.047F)).texOffs(446, 171).addBox(-13.0F, -34.0F, -5.0F, 5.0F, 6.0F, 1.0F, new CubeDeformation(0.028F)).texOffs(350, 171)
						.addBox(8.0F, -34.0F, 18.0F, 5.0F, 5.0F, 3.0F, new CubeDeformation(0.009F)).texOffs(366, 171).addBox(-13.0F, -34.0F, 18.0F, 5.0F, 5.0F, 3.0F, new CubeDeformation(0.04F)).texOffs(188, 117)
						.addBox(-6.0F, -26.0F, 14.0F, 12.0F, 12.0F, 16.0F, new CubeDeformation(0.021F)).texOffs(358, 0).addBox(-4.0F, -25.0F, 30.0F, 8.0F, 8.0F, 40.0F, new CubeDeformation(0.002F)).texOffs(454, 0)
						.addBox(-1.0F, -46.0F, 64.0F, 3.0F, 24.0F, 10.0F, new CubeDeformation(0.033F)).texOffs(272, 171).addBox(-16.0F, -26.0F, 60.0F, 32.0F, 2.0F, 7.0F, new CubeDeformation(0.013F)).texOffs(306, 147)
						.addBox(-3.0F, -42.0F, -2.0F, 6.0F, 8.0F, 6.0F, new CubeDeformation(0.044F)).texOffs(356, 147).addBox(9.0F, -22.0F, -8.0F, 20.0F, 2.0F, 10.0F, new CubeDeformation(0.025F)).texOffs(416, 147)
						.addBox(-29.0F, -22.0F, -8.0F, 20.0F, 2.0F, 10.0F, new CubeDeformation(0.006F)).texOffs(244, 117).addBox(14.0F, -20.0F, -14.0F, 8.0F, 8.0F, 20.0F, new CubeDeformation(0.037F)).texOffs(300, 117)
						.addBox(-22.0F, -20.0F, -14.0F, 8.0F, 8.0F, 20.0F, new CubeDeformation(0.018F)).texOffs(458, 171).addBox(15.0F, -19.0F, -15.0F, 6.0F, 6.0F, 1.0F, new CubeDeformation(0.049F)).texOffs(472, 171)
						.addBox(-21.0F, -19.0F, -15.0F, 6.0F, 6.0F, 1.0F, new CubeDeformation(0.03F)).texOffs(104, 147).addBox(25.0F, -20.0F, -12.0F, 3.0F, 3.0F, 16.0F, new CubeDeformation(0.011F)).texOffs(142, 147)
						.addBox(-28.0F, -20.0F, -12.0F, 3.0F, 3.0F, 16.0F, new CubeDeformation(0.042F)).texOffs(32, 171).addBox(8.0F, -10.0F, -14.0F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.022F)).texOffs(44, 171)
						.addBox(-11.0F, -10.0F, -14.0F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.003F)).texOffs(476, 147).addBox(-1.0F, -16.0F, 62.0F, 2.0F, 10.0F, 2.0F, new CubeDeformation(0.034F)).texOffs(270, 183)
						.addBox(28.0F, -23.0F, -4.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.015F)).texOffs(280, 183).addBox(-30.0F, -23.0F, -4.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.046F)).texOffs(242, 183)
						.addBox(-4.0F, -24.0F, -49.0F, 8.0F, 4.0F, 1.0F, new CubeDeformation(0.027F)).texOffs(218, 147).addBox(9.0F, -26.0F, -20.0F, 1.0F, 6.0F, 12.0F, new CubeDeformation(0.008F)).texOffs(244, 147)
						.addBox(-10.0F, -26.0F, -20.0F, 1.0F, 6.0F, 12.0F, new CubeDeformation(0.039F)).texOffs(260, 183).addBox(-1.0F, -48.0F, 66.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.02F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition turret = hull.addOrReplaceChild("turret", CubeListBuilder.create().texOffs(0, 171).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 4.0F, 8.0F, new CubeDeformation(0.001F)), PartPose.offset(0.0F, -13.0F, -38.0F));
		PartDefinition gun = turret.addOrReplaceChild("gun", CubeListBuilder.create().texOffs(330, 147).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 9.0F, new CubeDeformation(0.031F)).texOffs(180, 147)
				.addBox(-1.0F, -1.0F, -22.0F, 2.0F, 2.0F, 17.0F, new CubeDeformation(0.012F)).texOffs(486, 171).addBox(-2.0F, -2.0F, -25.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.043F)), PartPose.offset(0.0F, 4.0F, -2.0F));
		PartDefinition rotor0 = hull.addOrReplaceChild("rotor0", CubeListBuilder.create().texOffs(56, 171).addBox(-4.0F, -2.0F, -4.0F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.024F)).texOffs(0, 183)
				.addBox(-58.0F, -1.0F, -3.0F, 116.0F, 1.0F, 5.0F, new CubeDeformation(0.005F)).texOffs(0, 0).addBox(-3.0F, -1.0F, -58.0F, 5.0F, 1.0F, 116.0F, new CubeDeformation(0.036F)), PartPose.offset(0.0F, -43.0F, 1.0F));
		PartDefinition tail0 = hull.addOrReplaceChild("tail0",
				CubeListBuilder.create().texOffs(412, 117).addBox(0.0F, -12.0F, -1.0F, 1.0F, 24.0F, 3.0F, new CubeDeformation(0.017F)).texOffs(420, 117).addBox(0.0F, -1.0F, -12.0F, 1.0F, 3.0F, 24.0F, new CubeDeformation(0.048F)),
				PartPose.offset(3.0F, -40.0F, 69.0F));
		PartDefinition wheel0 = hull.addOrReplaceChild("wheel0", CubeListBuilder.create().texOffs(88, 171).addBox(-1.0F, -3.0F, -2.0F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.029F)).texOffs(102, 171)
				.addBox(-1.0F, -2.0F, -3.0F, 3.0F, 4.0F, 6.0F, new CubeDeformation(0.01F)).texOffs(382, 171).addBox(-2.0F, -2.0F, -2.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.04F)), PartPose.offset(10.0F, -3.0F, -13.0F));
		PartDefinition wheel0b = wheel0.addOrReplaceChild("wheel0b",
				CubeListBuilder.create().texOffs(120, 171).addBox(-1.0F, -3.0F, -2.0F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.021F)).texOffs(134, 171).addBox(-1.0F, -2.0F, -3.0F, 3.0F, 4.0F, 6.0F, new CubeDeformation(0.002F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel1 = hull.addOrReplaceChild("wheel1", CubeListBuilder.create().texOffs(152, 171).addBox(-1.0F, -3.0F, -2.0F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.033F)).texOffs(166, 171)
				.addBox(-1.0F, -2.0F, -3.0F, 3.0F, 4.0F, 6.0F, new CubeDeformation(0.014F)).texOffs(400, 171).addBox(-2.0F, -2.0F, -2.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.045F)), PartPose.offset(-10.0F, -3.0F, -13.0F));
		PartDefinition wheel1b = wheel1.addOrReplaceChild("wheel1b",
				CubeListBuilder.create().texOffs(184, 171).addBox(-1.0F, -3.0F, -2.0F, 3.0F, 6.0F, 4.0F, new CubeDeformation(0.026F)).texOffs(198, 171).addBox(-1.0F, -2.0F, -3.0F, 3.0F, 4.0F, 6.0F, new CubeDeformation(0.007F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel2 = hull.addOrReplaceChild("wheel2", CubeListBuilder.create().texOffs(216, 171).addBox(-1.0F, -3.0F, -2.0F, 2.0F, 6.0F, 4.0F, new CubeDeformation(0.038F)).texOffs(228, 171)
				.addBox(-1.0F, -2.0F, -3.0F, 2.0F, 4.0F, 6.0F, new CubeDeformation(0.019F)).texOffs(418, 171).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.05F)), PartPose.offset(0.0F, -3.0F, 63.0F));
		PartDefinition wheel2b = wheel2.addOrReplaceChild("wheel2b",
				CubeListBuilder.create().texOffs(244, 171).addBox(-1.0F, -3.0F, -2.0F, 2.0F, 6.0F, 4.0F, new CubeDeformation(0.03F)).texOffs(256, 171).addBox(-1.0F, -2.0F, -3.0F, 2.0F, 4.0F, 6.0F, new CubeDeformation(0.011F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 512, 192);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}