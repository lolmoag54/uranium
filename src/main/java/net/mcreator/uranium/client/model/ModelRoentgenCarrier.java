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
public class ModelRoentgenCarrier extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_roentgen_carrier"), "main");
	public final ModelPart hull;
	public final ModelPart nose;
	public final ModelPart ramp0;
	public final ModelPart turret;
	public final ModelPart gun;
	public final ModelPart steer0;
	public final ModelPart steer0b;
	public final ModelPart steer1;
	public final ModelPart steer1b;
	public final ModelPart steer2;
	public final ModelPart steer2b;
	public final ModelPart steer3;
	public final ModelPart steer3b;
	public final ModelPart wheel0;
	public final ModelPart wheel0b;
	public final ModelPart wheel1;
	public final ModelPart wheel1b;
	public final ModelPart wheel2;
	public final ModelPart wheel2b;
	public final ModelPart wheel3;
	public final ModelPart wheel3b;

	public ModelRoentgenCarrier(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.nose = this.hull.getChild("nose");
		this.ramp0 = this.hull.getChild("ramp0");
		this.turret = this.hull.getChild("turret");
		this.gun = this.turret.getChild("gun");
		this.steer0 = this.hull.getChild("steer0");
		this.steer0b = this.steer0.getChild("steer0b");
		this.steer1 = this.hull.getChild("steer1");
		this.steer1b = this.steer1.getChild("steer1b");
		this.steer2 = this.hull.getChild("steer2");
		this.steer2b = this.steer2.getChild("steer2b");
		this.steer3 = this.hull.getChild("steer3");
		this.steer3b = this.steer3.getChild("steer3b");
		this.wheel0 = this.hull.getChild("wheel0");
		this.wheel0b = this.wheel0.getChild("wheel0b");
		this.wheel1 = this.hull.getChild("wheel1");
		this.wheel1b = this.wheel1.getChild("wheel1b");
		this.wheel2 = this.hull.getChild("wheel2");
		this.wheel2b = this.wheel2.getChild("wheel2b");
		this.wheel3 = this.hull.getChild("wheel3");
		this.wheel3b = this.wheel3.getChild("wheel3b");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hull = partdefinition.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(0, 0).addBox(-13.0F, -14.0F, -52.0F, 26.0F, 6.0F, 104.0F, new CubeDeformation(0.0F)).texOffs(260, 0).addBox(-17.0F, -28.0F, -36.0F, 34.0F, 14.0F, 88.0F, new CubeDeformation(0.031F)).texOffs(0, 110)
						.addBox(-13.0F, -36.0F, -26.0F, 26.0F, 8.0F, 76.0F, new CubeDeformation(0.012F)).texOffs(204, 110).addBox(13.0F, -33.0F, -24.0F, 3.0F, 5.0F, 72.0F, new CubeDeformation(0.043F)).texOffs(354, 110)
						.addBox(-16.0F, -33.0F, -24.0F, 3.0F, 5.0F, 72.0F, new CubeDeformation(0.024F)).texOffs(216, 194).addBox(-15.0F, -24.0F, -52.0F, 30.0F, 10.0F, 17.0F, new CubeDeformation(0.004F)).texOffs(56, 316)
						.addBox(10.0F, -23.0F, -53.0F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.035F)).texOffs(66, 316).addBox(-14.0F, -23.0F, -53.0F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.016F)).texOffs(428, 300)
						.addBox(-16.0F, -13.0F, -55.0F, 32.0F, 4.0F, 3.0F, new CubeDeformation(0.047F)).texOffs(0, 316).addBox(-10.0F, -34.0F, -29.0F, 8.0F, 4.0F, 3.0F, new CubeDeformation(0.028F)).texOffs(22, 316)
						.addBox(2.0F, -34.0F, -29.0F, 8.0F, 4.0F, 3.0F, new CubeDeformation(0.009F)).texOffs(284, 300).addBox(16.0F, -31.0F, -14.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.04F)).texOffs(298, 300)
						.addBox(-17.0F, -31.0F, -14.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.021F)).texOffs(312, 300).addBox(16.0F, -31.0F, 2.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.002F)).texOffs(326, 300)
						.addBox(-17.0F, -31.0F, 2.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.033F)).texOffs(340, 300).addBox(16.0F, -31.0F, 18.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.013F)).texOffs(354, 300)
						.addBox(-17.0F, -31.0F, 18.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.044F)).texOffs(368, 300).addBox(16.0F, -31.0F, 34.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.025F)).texOffs(382, 300)
						.addBox(-17.0F, -31.0F, 34.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.006F)).texOffs(108, 194).addBox(17.0F, -24.0F, -8.0F, 2.0F, 8.0F, 24.0F, new CubeDeformation(0.037F)).texOffs(160, 194)
						.addBox(-19.0F, -24.0F, -8.0F, 2.0F, 8.0F, 24.0F, new CubeDeformation(0.018F)).texOffs(0, 194).addBox(17.0F, -25.0F, 20.0F, 1.0F, 9.0F, 26.0F, new CubeDeformation(0.049F)).texOffs(54, 194)
						.addBox(-18.0F, -25.0F, 20.0F, 1.0F, 9.0F, 26.0F, new CubeDeformation(0.03F)).texOffs(206, 277).addBox(12.0F, -38.0F, 34.0F, 4.0F, 5.0F, 12.0F, new CubeDeformation(0.011F)).texOffs(238, 277)
						.addBox(-16.0F, -38.0F, 34.0F, 4.0F, 5.0F, 12.0F, new CubeDeformation(0.042F)).texOffs(140, 300).addBox(16.0F, -36.0F, -22.0F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.022F)).texOffs(152, 300)
						.addBox(-19.0F, -36.0F, -22.0F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.003F)).texOffs(32, 300).addBox(-7.0F, -37.0F, 20.0F, 14.0F, 1.0F, 14.0F, new CubeDeformation(0.034F)).texOffs(212, 194)
						.addBox(-12.0F, -64.0F, 46.0F, 1.0F, 28.0F, 1.0F, new CubeDeformation(0.015F)).texOffs(146, 277).addBox(11.0F, -56.0F, 46.0F, 1.0F, 20.0F, 1.0F, new CubeDeformation(0.046F)).texOffs(76, 316)
						.addBox(13.0F, -20.0F, 52.0F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.027F)).texOffs(84, 316).addBox(-16.0F, -20.0F, 52.0F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.008F)).texOffs(164, 300)
						.addBox(-17.0F, -21.0F, -30.0F, 34.0F, 3.0F, 8.0F, new CubeDeformation(0.039F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition nose = hull.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(0, 277).addBox(-15.0F, 0.0F, 0.0F, 30.0F, 2.0F, 21.0F, new CubeDeformation(0.02F)), PartPose.offsetAndRotation(0.0F, -24.0F, -52.0F, 0.5934F, 0.0F, 0.0F));
		PartDefinition ramp0 = hull.addOrReplaceChild("ramp0", CubeListBuilder.create().texOffs(102, 277).addBox(-10.0F, -20.0F, 0.0F, 20.0F, 20.0F, 2.0F, new CubeDeformation(0.001F)).texOffs(130, 316)
				.addBox(-3.0F, -12.0F, 2.0F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.031F)).texOffs(92, 316).addBox(-9.0F, -18.0F, 2.0F, 18.0F, 3.0F, 1.0F, new CubeDeformation(0.012F)), PartPose.offset(0.0F, -14.0F, 52.0F));
		PartDefinition turret = hull
				.addOrReplaceChild("turret",
						CubeListBuilder.create().texOffs(150, 277).addBox(-7.0F, -6.0F, -7.0F, 14.0F, 6.0F, 14.0F, new CubeDeformation(0.043F)).texOffs(268, 300).addBox(-9.0F, -5.0F, -3.0F, 2.0F, 4.0F, 6.0F, new CubeDeformation(0.024F))
								.texOffs(396, 300).addBox(-5.0F, -8.0F, 0.0F, 10.0F, 2.0F, 6.0F, new CubeDeformation(0.005F)).texOffs(44, 316).addBox(5.0F, -10.0F, -3.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.036F)),
						PartPose.offset(0.0F, -36.0F, -8.0F));
		PartDefinition gun = turret
				.addOrReplaceChild("gun",
						CubeListBuilder.create().texOffs(88, 300).addBox(-3.0F, -3.0F, -4.0F, 6.0F, 5.0F, 8.0F, new CubeDeformation(0.017F)).texOffs(310, 194).addBox(-1.0F, -1.0F, -26.0F, 2.0F, 2.0F, 22.0F, new CubeDeformation(0.048F))
								.texOffs(116, 300).addBox(-2.0F, -2.0F, -14.0F, 4.0F, 4.0F, 8.0F, new CubeDeformation(0.029F)).texOffs(248, 300).addBox(3.0F, -2.0F, -3.0F, 4.0F, 5.0F, 6.0F, new CubeDeformation(0.01F)),
						PartPose.offset(0.0F, -5.0F, -7.0F));
		PartDefinition steer0 = hull.addOrReplaceChild("steer0", CubeListBuilder.create().texOffs(358, 194).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.04F)).texOffs(386, 194)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.021F)).texOffs(270, 277).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.002F)), PartPose.offset(16.0F, -8.0F, -36.0F));
		PartDefinition steer0b = steer0.addOrReplaceChild("steer0b",
				CubeListBuilder.create().texOffs(430, 194).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.033F)).texOffs(458, 194).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.014F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition steer1 = hull.addOrReplaceChild("steer1", CubeListBuilder.create().texOffs(0, 229).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.045F)).texOffs(28, 229)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.026F)).texOffs(302, 277).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.007F)), PartPose.offset(-16.0F, -8.0F, -36.0F));
		PartDefinition steer1b = steer1.addOrReplaceChild("steer1b",
				CubeListBuilder.create().texOffs(72, 229).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.038F)).texOffs(100, 229).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.019F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition steer2 = hull.addOrReplaceChild("steer2", CubeListBuilder.create().texOffs(144, 229).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.05F)).texOffs(172, 229)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.03F)).texOffs(334, 277).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.011F)), PartPose.offset(16.0F, -8.0F, -16.0F));
		PartDefinition steer2b = steer2.addOrReplaceChild("steer2b",
				CubeListBuilder.create().texOffs(216, 229).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.042F)).texOffs(244, 229).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.023F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition steer3 = hull.addOrReplaceChild("steer3", CubeListBuilder.create().texOffs(288, 229).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.004F)).texOffs(316, 229)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.035F)).texOffs(366, 277).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.016F)), PartPose.offset(-16.0F, -8.0F, -16.0F));
		PartDefinition steer3b = steer3.addOrReplaceChild("steer3b",
				CubeListBuilder.create().texOffs(360, 229).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.047F)).texOffs(388, 229).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.028F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel0 = hull.addOrReplaceChild("wheel0", CubeListBuilder.create().texOffs(432, 229).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.009F)).texOffs(460, 229)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.039F)).texOffs(398, 277).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.02F)), PartPose.offset(16.0F, -8.0F, 14.0F));
		PartDefinition wheel0b = wheel0.addOrReplaceChild("wheel0b",
				CubeListBuilder.create().texOffs(0, 253).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.001F)).texOffs(28, 253).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.032F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel1 = hull.addOrReplaceChild("wheel1", CubeListBuilder.create().texOffs(72, 253).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.013F)).texOffs(100, 253)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.044F)).texOffs(430, 277).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.025F)), PartPose.offset(-16.0F, -8.0F, 14.0F));
		PartDefinition wheel1b = wheel1.addOrReplaceChild("wheel1b",
				CubeListBuilder.create().texOffs(144, 253).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.006F)).texOffs(172, 253).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.037F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel2 = hull.addOrReplaceChild("wheel2", CubeListBuilder.create().texOffs(216, 253).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.018F)).texOffs(244, 253)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.048F)).texOffs(462, 277).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.029F)), PartPose.offset(16.0F, -8.0F, 34.0F));
		PartDefinition wheel2b = wheel2.addOrReplaceChild("wheel2b",
				CubeListBuilder.create().texOffs(288, 253).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.01F)).texOffs(316, 253).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.041F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel3 = hull.addOrReplaceChild("wheel3", CubeListBuilder.create().texOffs(360, 253).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.022F)).texOffs(388, 253)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.003F)).texOffs(0, 300).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.034F)), PartPose.offset(-16.0F, -8.0F, 34.0F));
		PartDefinition wheel3b = wheel3.addOrReplaceChild("wheel3b",
				CubeListBuilder.create().texOffs(432, 253).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.015F)).texOffs(460, 253).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.046F)),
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