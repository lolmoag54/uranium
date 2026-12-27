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
public class ModelThornDrifter extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_thorn_drifter"), "main");
	public final ModelPart hull;
	public final ModelPart glass0;
	public final ModelPart ramp0;
	public final ModelPart tilt0;
	public final ModelPart rotor0;
	public final ModelPart tilt1;
	public final ModelPart rotor1;
	public final ModelPart wheel0;
	public final ModelPart wheel0b;
	public final ModelPart wheel1;
	public final ModelPart wheel1b;
	public final ModelPart wheel2;
	public final ModelPart wheel2b;

	public ModelThornDrifter(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.glass0 = this.hull.getChild("glass0");
		this.ramp0 = this.hull.getChild("ramp0");
		this.tilt0 = this.hull.getChild("tilt0");
		this.rotor0 = this.tilt0.getChild("rotor0");
		this.tilt1 = this.hull.getChild("tilt1");
		this.rotor1 = this.tilt1.getChild("rotor1");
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
				CubeListBuilder.create().texOffs(0, 0).addBox(-15.0F, -38.0F, -48.0F, 30.0F, 28.0F, 78.0F, new CubeDeformation(0.0F)).texOffs(0, 183).addBox(-13.0F, -41.0F, -42.0F, 26.0F, 3.0F, 68.0F, new CubeDeformation(0.031F)).texOffs(224, 254)
						.addBox(-12.0F, -34.0F, -58.0F, 24.0F, 20.0F, 10.0F, new CubeDeformation(0.012F)).texOffs(408, 292).addBox(-9.0F, -31.0F, -64.0F, 18.0F, 13.0F, 6.0F, new CubeDeformation(0.043F)).texOffs(48, 254)
						.addBox(-13.0F, -36.0F, 30.0F, 26.0F, 20.0F, 16.0F, new CubeDeformation(0.024F)).texOffs(292, 254).addBox(-9.0F, -35.0F, 46.0F, 18.0F, 12.0F, 18.0F, new CubeDeformation(0.004F)).texOffs(432, 316)
						.addBox(15.0F, -32.0F, -34.0F, 1.0F, 6.0F, 7.0F, new CubeDeformation(0.035F)).texOffs(448, 316).addBox(-16.0F, -32.0F, -34.0F, 1.0F, 6.0F, 7.0F, new CubeDeformation(0.016F)).texOffs(464, 316)
						.addBox(15.0F, -32.0F, -20.0F, 1.0F, 6.0F, 7.0F, new CubeDeformation(0.047F)).texOffs(480, 316).addBox(-16.0F, -32.0F, -20.0F, 1.0F, 6.0F, 7.0F, new CubeDeformation(0.028F)).texOffs(496, 316)
						.addBox(15.0F, -32.0F, -6.0F, 1.0F, 6.0F, 7.0F, new CubeDeformation(0.009F)).texOffs(0, 332).addBox(-16.0F, -32.0F, -6.0F, 1.0F, 6.0F, 7.0F, new CubeDeformation(0.04F)).texOffs(16, 332)
						.addBox(15.0F, -32.0F, 8.0F, 1.0F, 6.0F, 7.0F, new CubeDeformation(0.021F)).texOffs(32, 332).addBox(-16.0F, -32.0F, 8.0F, 1.0F, 6.0F, 7.0F, new CubeDeformation(0.002F)).texOffs(0, 292)
						.addBox(-62.0F, -44.0F, -12.0F, 124.0F, 4.0F, 20.0F, new CubeDeformation(0.033F)).texOffs(264, 316).addBox(-36.0F, -40.0F, 52.0F, 72.0F, 2.0F, 12.0F, new CubeDeformation(0.013F)).texOffs(364, 183)
						.addBox(34.0F, -56.0F, 52.0F, 2.0F, 28.0F, 12.0F, new CubeDeformation(0.044F)).texOffs(392, 183).addBox(-36.0F, -56.0F, 52.0F, 2.0F, 28.0F, 12.0F, new CubeDeformation(0.025F)).texOffs(132, 254)
						.addBox(-10.0F, -46.0F, -8.0F, 20.0F, 5.0F, 26.0F, new CubeDeformation(0.006F)).texOffs(318, 332).addBox(-7.0F, -47.0F, -4.0F, 14.0F, 1.0F, 6.0F, new CubeDeformation(0.037F)).texOffs(358, 332)
						.addBox(-7.0F, -47.0F, 6.0F, 14.0F, 1.0F, 6.0F, new CubeDeformation(0.018F)).texOffs(188, 183).addBox(15.0F, -14.0F, -30.0F, 4.0F, 6.0F, 40.0F, new CubeDeformation(0.049F)).texOffs(276, 183)
						.addBox(-19.0F, -14.0F, -30.0F, 4.0F, 6.0F, 40.0F, new CubeDeformation(0.03F)).texOffs(162, 106).addBox(-15.0F, -20.0F, -46.0F, 30.0F, 2.0F, 72.0F, new CubeDeformation(0.011F)).texOffs(350, 345)
						.addBox(7.0F, -16.0F, -60.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.042F)).texOffs(358, 345).addBox(-10.0F, -16.0F, -60.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.022F)).texOffs(398, 332)
						.addBox(35.0F, -58.0F, 56.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.003F)).texOffs(408, 332).addBox(-36.0F, -58.0F, 56.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.034F)).texOffs(260, 316)
						.addBox(0.0F, -60.0F, 24.0F, 1.0F, 14.0F, 1.0F, new CubeDeformation(0.015F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition glass0 = hull.addOrReplaceChild("glass0", CubeListBuilder.create().texOffs(336, 292).addBox(-12.0F, -40.0F, -57.0F, 24.0F, 9.0F, 12.0F, new CubeDeformation(0.046F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition ramp0 = hull.addOrReplaceChild("ramp0",
				CubeListBuilder.create().texOffs(288, 292).addBox(-11.0F, -20.0F, 0.0F, 22.0F, 20.0F, 2.0F, new CubeDeformation(0.027F)).texOffs(366, 345).addBox(-9.0F, -17.0F, 2.0F, 18.0F, 2.0F, 1.0F, new CubeDeformation(0.008F)),
				PartPose.offset(0.0F, -12.0F, 44.0F));
		PartDefinition tilt0 = hull.addOrReplaceChild(
				"tilt0", CubeListBuilder.create().texOffs(420, 183).addBox(-6.0F, -10.0F, -6.0F, 12.0F, 26.0F, 12.0F, new CubeDeformation(0.039F)).texOffs(48, 332).addBox(-5.0F, 16.0F, -5.0F, 10.0F, 3.0F, 10.0F, new CubeDeformation(0.02F))
						.texOffs(88, 332).addBox(-4.0F, -15.0F, -4.0F, 8.0F, 5.0F, 8.0F, new CubeDeformation(0.001F)).texOffs(418, 332).addBox(-6.0F, 2.0F, -7.0F, 12.0F, 5.0F, 1.0F, new CubeDeformation(0.031F)),
				PartPose.offset(64.0F, -42.0F, -2.0F));
		PartDefinition rotor0 = tilt0.addOrReplaceChild("rotor0", CubeListBuilder.create().texOffs(270, 332).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.012F)).texOffs(0, 345)
				.addBox(-38.0F, -1.0F, -3.0F, 76.0F, 1.0F, 5.0F, new CubeDeformation(0.043F)).texOffs(216, 0).addBox(-3.0F, -1.0F, -38.0F, 5.0F, 1.0F, 76.0F, new CubeDeformation(0.024F)), PartPose.offset(0.0F, -16.0F, 0.0F));
		PartDefinition tilt1 = hull.addOrReplaceChild(
				"tilt1", CubeListBuilder.create().texOffs(0, 254).addBox(-6.0F, -10.0F, -6.0F, 12.0F, 26.0F, 12.0F, new CubeDeformation(0.005F)).texOffs(120, 332).addBox(-5.0F, 16.0F, -5.0F, 10.0F, 3.0F, 10.0F, new CubeDeformation(0.036F))
						.texOffs(160, 332).addBox(-4.0F, -15.0F, -4.0F, 8.0F, 5.0F, 8.0F, new CubeDeformation(0.017F)).texOffs(162, 345).addBox(-6.0F, 2.0F, -7.0F, 12.0F, 5.0F, 1.0F, new CubeDeformation(0.048F)),
				PartPose.offset(-64.0F, -42.0F, -2.0F));
		PartDefinition rotor1 = tilt1.addOrReplaceChild("rotor1", CubeListBuilder.create().texOffs(294, 332).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.029F)).texOffs(188, 345)
				.addBox(-38.0F, -1.0F, -3.0F, 76.0F, 1.0F, 5.0F, new CubeDeformation(0.01F)).texOffs(0, 106).addBox(-3.0F, -1.0F, -38.0F, 5.0F, 1.0F, 76.0F, new CubeDeformation(0.04F)), PartPose.offset(0.0F, -16.0F, 0.0F));
		PartDefinition wheel0 = hull.addOrReplaceChild("wheel0", CubeListBuilder.create().texOffs(456, 292).addBox(-2.0F, -5.0F, -3.0F, 5.0F, 10.0F, 6.0F, new CubeDeformation(0.021F)).texOffs(478, 292)
				.addBox(-2.0F, -3.0F, -5.0F, 5.0F, 6.0F, 10.0F, new CubeDeformation(0.002F)).texOffs(192, 332).addBox(-3.0F, -3.0F, -3.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.033F)), PartPose.offset(17.0F, -5.0F, 6.0F));
		PartDefinition wheel0b = wheel0.addOrReplaceChild("wheel0b",
				CubeListBuilder.create().texOffs(0, 316).addBox(-2.0F, -5.0F, -3.0F, 5.0F, 10.0F, 6.0F, new CubeDeformation(0.014F)).texOffs(22, 316).addBox(-2.0F, -3.0F, -5.0F, 5.0F, 6.0F, 10.0F, new CubeDeformation(0.045F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel1 = hull.addOrReplaceChild("wheel1", CubeListBuilder.create().texOffs(52, 316).addBox(-2.0F, -5.0F, -3.0F, 5.0F, 10.0F, 6.0F, new CubeDeformation(0.026F)).texOffs(74, 316)
				.addBox(-2.0F, -3.0F, -5.0F, 5.0F, 6.0F, 10.0F, new CubeDeformation(0.007F)).texOffs(218, 332).addBox(-3.0F, -3.0F, -3.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.038F)), PartPose.offset(-17.0F, -5.0F, 6.0F));
		PartDefinition wheel1b = wheel1.addOrReplaceChild("wheel1b",
				CubeListBuilder.create().texOffs(104, 316).addBox(-2.0F, -5.0F, -3.0F, 5.0F, 10.0F, 6.0F, new CubeDeformation(0.019F)).texOffs(126, 316).addBox(-2.0F, -3.0F, -5.0F, 5.0F, 6.0F, 10.0F, new CubeDeformation(0.05F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel2 = hull.addOrReplaceChild("wheel2", CubeListBuilder.create().texOffs(156, 316).addBox(-2.0F, -5.0F, -3.0F, 5.0F, 10.0F, 6.0F, new CubeDeformation(0.03F)).texOffs(178, 316)
				.addBox(-2.0F, -3.0F, -5.0F, 5.0F, 6.0F, 10.0F, new CubeDeformation(0.011F)).texOffs(244, 332).addBox(-3.0F, -3.0F, -3.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.042F)), PartPose.offset(0.0F, -5.0F, -48.0F));
		PartDefinition wheel2b = wheel2.addOrReplaceChild("wheel2b",
				CubeListBuilder.create().texOffs(208, 316).addBox(-2.0F, -5.0F, -3.0F, 5.0F, 10.0F, 6.0F, new CubeDeformation(0.023F)).texOffs(230, 316).addBox(-2.0F, -3.0F, -5.0F, 5.0F, 6.0F, 10.0F, new CubeDeformation(0.004F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 512, 352);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}