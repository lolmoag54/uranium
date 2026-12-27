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
public class ModelTrinititeIfv extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_trinitite_ifv"), "main");
	public final ModelPart hull;
	public final ModelPart nose;
	public final ModelPart ramp0;
	public final ModelPart treadT;
	public final ModelPart treadB;
	public final ModelPart turret;
	public final ModelPart glass0;
	public final ModelPart gun;
	public final ModelPart wheel0;
	public final ModelPart wheel0b;
	public final ModelPart wheel1;
	public final ModelPart wheel1b;
	public final ModelPart wheel2;
	public final ModelPart wheel2b;
	public final ModelPart wheel3;
	public final ModelPart wheel3b;
	public final ModelPart wheel4;
	public final ModelPart wheel4b;
	public final ModelPart wheel5;
	public final ModelPart wheel5b;
	public final ModelPart wheel6;
	public final ModelPart wheel6b;
	public final ModelPart wheel7;
	public final ModelPart wheel7b;
	public final ModelPart wheel8;
	public final ModelPart wheel8b;
	public final ModelPart wheel9;
	public final ModelPart wheel9b;
	public final ModelPart wheel10;
	public final ModelPart wheel10b;
	public final ModelPart wheel11;
	public final ModelPart wheel11b;

	public ModelTrinititeIfv(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.nose = this.hull.getChild("nose");
		this.ramp0 = this.hull.getChild("ramp0");
		this.treadT = this.hull.getChild("treadT");
		this.treadB = this.hull.getChild("treadB");
		this.turret = this.hull.getChild("turret");
		this.glass0 = this.turret.getChild("glass0");
		this.gun = this.turret.getChild("gun");
		this.wheel0 = this.hull.getChild("wheel0");
		this.wheel0b = this.wheel0.getChild("wheel0b");
		this.wheel1 = this.hull.getChild("wheel1");
		this.wheel1b = this.wheel1.getChild("wheel1b");
		this.wheel2 = this.hull.getChild("wheel2");
		this.wheel2b = this.wheel2.getChild("wheel2b");
		this.wheel3 = this.hull.getChild("wheel3");
		this.wheel3b = this.wheel3.getChild("wheel3b");
		this.wheel4 = this.hull.getChild("wheel4");
		this.wheel4b = this.wheel4.getChild("wheel4b");
		this.wheel5 = this.hull.getChild("wheel5");
		this.wheel5b = this.wheel5.getChild("wheel5b");
		this.wheel6 = this.hull.getChild("wheel6");
		this.wheel6b = this.wheel6.getChild("wheel6b");
		this.wheel7 = this.hull.getChild("wheel7");
		this.wheel7b = this.wheel7.getChild("wheel7b");
		this.wheel8 = this.hull.getChild("wheel8");
		this.wheel8b = this.wheel8.getChild("wheel8b");
		this.wheel9 = this.hull.getChild("wheel9");
		this.wheel9b = this.wheel9.getChild("wheel9b");
		this.wheel10 = this.hull.getChild("wheel10");
		this.wheel10b = this.wheel10.getChild("wheel10b");
		this.wheel11 = this.hull.getChild("wheel11");
		this.wheel11b = this.wheel11.getChild("wheel11b");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hull = partdefinition.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(208, 0).addBox(14.0F, -16.0F, -35.0F, 9.0F, 2.0F, 70.0F, new CubeDeformation(0.0F)).texOffs(0, 85).addBox(-23.0F, -16.0F, -35.0F, 9.0F, 2.0F, 70.0F, new CubeDeformation(0.031F)).texOffs(0, 157)
						.addBox(14.0F, -2.0F, -33.0F, 9.0F, 2.0F, 66.0F, new CubeDeformation(0.012F)).texOffs(150, 157).addBox(-23.0F, -2.0F, -33.0F, 9.0F, 2.0F, 66.0F, new CubeDeformation(0.043F)).texOffs(334, 323)
						.addBox(14.0F, -14.0F, -38.0F, 9.0F, 11.0F, 3.0F, new CubeDeformation(0.024F)).texOffs(358, 323).addBox(-23.0F, -14.0F, -38.0F, 9.0F, 11.0F, 3.0F, new CubeDeformation(0.004F)).texOffs(382, 323)
						.addBox(14.0F, -14.0F, 35.0F, 9.0F, 11.0F, 3.0F, new CubeDeformation(0.035F)).texOffs(406, 323).addBox(-23.0F, -14.0F, 35.0F, 9.0F, 11.0F, 3.0F, new CubeDeformation(0.016F)).texOffs(182, 351)
						.addBox(14.0F, -15.0F, -37.0F, 9.0F, 2.0F, 3.0F, new CubeDeformation(0.047F)).texOffs(206, 351).addBox(-23.0F, -15.0F, -37.0F, 9.0F, 2.0F, 3.0F, new CubeDeformation(0.028F)).texOffs(230, 351)
						.addBox(14.0F, -15.0F, 34.0F, 9.0F, 2.0F, 3.0F, new CubeDeformation(0.009F)).texOffs(254, 351).addBox(-23.0F, -15.0F, 34.0F, 9.0F, 2.0F, 3.0F, new CubeDeformation(0.04F)).texOffs(0, 0)
						.addBox(-14.0F, -15.0F, -38.0F, 28.0F, 9.0F, 76.0F, new CubeDeformation(0.021F)).texOffs(158, 85).addBox(-22.0F, -25.0F, -24.0F, 44.0F, 8.0F, 62.0F, new CubeDeformation(0.002F)).texOffs(300, 157)
						.addBox(-18.0F, -29.0F, -10.0F, 36.0F, 4.0F, 48.0F, new CubeDeformation(0.033F)).texOffs(132, 270).addBox(-20.0F, -21.0F, -37.0F, 40.0F, 5.0F, 14.0F, new CubeDeformation(0.013F)).texOffs(126, 351)
						.addBox(14.0F, -22.0F, -39.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.044F)).texOffs(138, 351).addBox(-18.0F, -22.0F, -39.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.025F)).texOffs(144, 225)
						.addBox(22.0F, -24.0F, -30.0F, 2.0F, 11.0F, 30.0F, new CubeDeformation(0.006F)).texOffs(208, 225).addBox(-24.0F, -24.0F, -30.0F, 2.0F, 11.0F, 30.0F, new CubeDeformation(0.037F)).texOffs(0, 225)
						.addBox(22.0F, -24.0F, 2.0F, 2.0F, 11.0F, 34.0F, new CubeDeformation(0.018F)).texOffs(72, 225).addBox(-24.0F, -24.0F, 2.0F, 2.0F, 11.0F, 34.0F, new CubeDeformation(0.049F)).texOffs(430, 323)
						.addBox(4.0F, -30.0F, -20.0F, 10.0F, 2.0F, 12.0F, new CubeDeformation(0.03F)).texOffs(0, 351).addBox(-13.0F, -30.0F, -19.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.011F)).texOffs(352, 351)
						.addBox(-12.0F, -28.0F, -21.0F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.042F)).texOffs(278, 351).addBox(17.0F, -23.0F, 38.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.022F)).texOffs(288, 351)
						.addBox(-21.0F, -23.0F, 38.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.003F)).texOffs(474, 323).addBox(20.0F, -22.0F, 30.0F, 5.0F, 5.0F, 9.0F, new CubeDeformation(0.034F)).texOffs(410, 339)
						.addBox(-20.0F, -26.0F, 24.0F, 10.0F, 1.0F, 10.0F, new CubeDeformation(0.015F)).texOffs(52, 351).addBox(18.0F, -28.0F, 8.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.046F)).texOffs(66, 351)
						.addBox(-19.0F, -28.0F, 8.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.027F)).texOffs(80, 351).addBox(18.0F, -28.0F, 20.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.008F)).texOffs(94, 351)
						.addBox(-19.0F, -28.0F, 20.0F, 1.0F, 3.0F, 6.0F, new CubeDeformation(0.039F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition nose = hull.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(240, 270).addBox(-20.0F, 0.0F, 0.0F, 40.0F, 2.0F, 15.0F, new CubeDeformation(0.02F)),
				PartPose.offsetAndRotation(0.0F, -21.0F, -37.0F, 0.4887F, 0.0F, 0.0F));
		PartDefinition ramp0 = hull.addOrReplaceChild("ramp0",
				CubeListBuilder.create().texOffs(0, 270).addBox(-12.0F, -19.0F, 0.0F, 24.0F, 19.0F, 2.0F, new CubeDeformation(0.001F)).texOffs(298, 351).addBox(-10.0F, -16.0F, 2.0F, 20.0F, 3.0F, 1.0F, new CubeDeformation(0.031F)),
				PartPose.offset(0.0F, -8.0F, 38.0F));
		PartDefinition treadT = hull.addOrReplaceChild("treadT",
				CubeListBuilder.create().texOffs(366, 351).addBox(14.0F, -1.0F, -33.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.012F)).texOffs(388, 351).addBox(-23.0F, -1.0F, -33.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.043F)).texOffs(410, 351)
						.addBox(14.0F, -1.0F, -28.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.024F)).texOffs(432, 351).addBox(-23.0F, -1.0F, -28.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.005F)).texOffs(454, 351)
						.addBox(14.0F, -1.0F, -23.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.036F)).texOffs(476, 351).addBox(-23.0F, -1.0F, -23.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.017F)).texOffs(0, 361)
						.addBox(14.0F, -1.0F, -18.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.048F)).texOffs(22, 361).addBox(-23.0F, -1.0F, -18.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.029F)).texOffs(44, 361)
						.addBox(14.0F, -1.0F, -13.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.01F)).texOffs(66, 361).addBox(-23.0F, -1.0F, -13.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.04F)).texOffs(88, 361)
						.addBox(14.0F, -1.0F, -8.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.021F)).texOffs(110, 361).addBox(-23.0F, -1.0F, -8.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.002F)).texOffs(132, 361)
						.addBox(14.0F, -1.0F, -3.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.033F)).texOffs(154, 361).addBox(-23.0F, -1.0F, -3.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.014F)).texOffs(176, 361)
						.addBox(14.0F, -1.0F, 2.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.045F)).texOffs(198, 361).addBox(-23.0F, -1.0F, 2.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.026F)).texOffs(220, 361)
						.addBox(14.0F, -1.0F, 7.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.007F)).texOffs(242, 361).addBox(-23.0F, -1.0F, 7.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.038F)).texOffs(264, 361)
						.addBox(14.0F, -1.0F, 12.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.019F)).texOffs(286, 361).addBox(-23.0F, -1.0F, 12.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.05F)).texOffs(308, 361)
						.addBox(14.0F, -1.0F, 17.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.03F)).texOffs(330, 361).addBox(-23.0F, -1.0F, 17.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.011F)).texOffs(352, 361)
						.addBox(14.0F, -1.0F, 22.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.042F)).texOffs(374, 361).addBox(-23.0F, -1.0F, 22.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.023F)).texOffs(396, 361)
						.addBox(14.0F, -1.0F, 27.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.004F)).texOffs(418, 361).addBox(-23.0F, -1.0F, 27.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.035F)),
				PartPose.offset(0.0F, -16.0F, 0.0F));
		PartDefinition treadB = hull.addOrReplaceChild("treadB",
				CubeListBuilder.create().texOffs(440, 361).addBox(14.0F, -1.0F, -31.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.016F)).texOffs(462, 361).addBox(-23.0F, -1.0F, -31.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.047F)).texOffs(484, 361)
						.addBox(14.0F, -1.0F, -26.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.028F)).texOffs(0, 364).addBox(-23.0F, -1.0F, -26.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.009F)).texOffs(22, 364)
						.addBox(14.0F, -1.0F, -21.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.039F)).texOffs(44, 364).addBox(-23.0F, -1.0F, -21.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)).texOffs(66, 364)
						.addBox(14.0F, -1.0F, -16.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.001F)).texOffs(88, 364).addBox(-23.0F, -1.0F, -16.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.032F)).texOffs(110, 364)
						.addBox(14.0F, -1.0F, -11.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.013F)).texOffs(132, 364).addBox(-23.0F, -1.0F, -11.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.044F)).texOffs(154, 364)
						.addBox(14.0F, -1.0F, -6.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.025F)).texOffs(176, 364).addBox(-23.0F, -1.0F, -6.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.006F)).texOffs(198, 364)
						.addBox(14.0F, -1.0F, -1.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.037F)).texOffs(220, 364).addBox(-23.0F, -1.0F, -1.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.018F)).texOffs(242, 364)
						.addBox(14.0F, -1.0F, 4.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.048F)).texOffs(264, 364).addBox(-23.0F, -1.0F, 4.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.029F)).texOffs(286, 364)
						.addBox(14.0F, -1.0F, 9.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.01F)).texOffs(308, 364).addBox(-23.0F, -1.0F, 9.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.041F)).texOffs(330, 364)
						.addBox(14.0F, -1.0F, 14.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.022F)).texOffs(352, 364).addBox(-23.0F, -1.0F, 14.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.003F)).texOffs(374, 364)
						.addBox(14.0F, -1.0F, 19.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.034F)).texOffs(396, 364).addBox(-23.0F, -1.0F, 19.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.015F)).texOffs(418, 364)
						.addBox(14.0F, -1.0F, 24.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.046F)).texOffs(440, 364).addBox(-23.0F, -1.0F, 24.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.027F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition turret = hull.addOrReplaceChild("turret",
				CubeListBuilder.create().texOffs(272, 225).addBox(-13.0F, -10.0F, -12.0F, 26.0F, 10.0F, 24.0F, new CubeDeformation(0.007F)).texOffs(56, 270).addBox(-10.0F, -12.0F, -8.0F, 20.0F, 2.0F, 18.0F, new CubeDeformation(0.038F))
						.texOffs(450, 339).addBox(-9.0F, -15.0F, -2.0F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.019F)).texOffs(424, 225).addBox(13.0F, -12.0F, -8.0F, 7.0F, 7.0F, 18.0F, new CubeDeformation(0.0F)).texOffs(150, 351)
						.addBox(14.0F, -11.0F, -9.0F, 5.0F, 5.0F, 1.0F, new CubeDeformation(0.031F)).texOffs(52, 270).addBox(-11.0F, -30.0F, 9.0F, 1.0F, 20.0F, 1.0F, new CubeDeformation(0.012F)).texOffs(162, 351)
						.addBox(10.0F, -9.0F, -14.0F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.043F)).texOffs(172, 351).addBox(-12.0F, -9.0F, -14.0F, 2.0F, 3.0F, 3.0F, new CubeDeformation(0.024F)),
				PartPose.offset(0.0F, -29.0F, 4.0F));
		PartDefinition glass0 = turret.addOrReplaceChild("glass0",
				CubeListBuilder.create().texOffs(32, 351).addBox(4.0F, -17.0F, -6.0F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.005F)).texOffs(340, 351).addBox(4.0F, -16.0F, -7.0F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.036F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition gun = turret.addOrReplaceChild("gun",
				CubeListBuilder.create().texOffs(0, 339).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 7.0F, 5.0F, new CubeDeformation(0.016F)).texOffs(26, 339).addBox(-2.0F, -2.0F, -12.0F, 4.0F, 4.0F, 8.0F, new CubeDeformation(0.047F)).texOffs(372, 225)
						.addBox(-1.0F, -1.0F, -36.0F, 2.0F, 2.0F, 24.0F, new CubeDeformation(0.028F)).texOffs(108, 351).addBox(-2.0F, -2.0F, -41.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.009F)).texOffs(350, 270)
						.addBox(4.0F, -1.0F, -18.0F, 2.0F, 2.0F, 14.0F, new CubeDeformation(0.04F)),
				PartPose.offset(0.0F, -5.0F, -12.0F));
		PartDefinition wheel0 = hull.addOrReplaceChild("wheel0", CubeListBuilder.create().texOffs(382, 270).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.021F)).texOffs(408, 270)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.002F)).texOffs(50, 339).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.033F)), PartPose.offset(18.0F, -7.0F, -27.0F));
		PartDefinition wheel0b = wheel0.addOrReplaceChild("wheel0b",
				CubeListBuilder.create().texOffs(442, 270).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.014F)).texOffs(468, 270).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.045F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel1 = hull.addOrReplaceChild("wheel1", CubeListBuilder.create().texOffs(0, 291).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.025F)).texOffs(26, 291)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.006F)).texOffs(80, 339).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.037F)), PartPose.offset(18.0F, -7.0F, -16.0F));
		PartDefinition wheel1b = wheel1.addOrReplaceChild("wheel1b",
				CubeListBuilder.create().texOffs(60, 291).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.018F)).texOffs(86, 291).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.049F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel2 = hull.addOrReplaceChild("wheel2", CubeListBuilder.create().texOffs(120, 291).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.03F)).texOffs(146, 291)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.011F)).texOffs(110, 339).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.042F)), PartPose.offset(18.0F, -7.0F, -5.0F));
		PartDefinition wheel2b = wheel2.addOrReplaceChild("wheel2b",
				CubeListBuilder.create().texOffs(180, 291).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.023F)).texOffs(206, 291).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.003F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel3 = hull.addOrReplaceChild("wheel3", CubeListBuilder.create().texOffs(240, 291).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.034F)).texOffs(266, 291)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.015F)).texOffs(140, 339).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.046F)), PartPose.offset(18.0F, -7.0F, 6.0F));
		PartDefinition wheel3b = wheel3.addOrReplaceChild("wheel3b",
				CubeListBuilder.create().texOffs(300, 291).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.027F)).texOffs(326, 291).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.008F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel4 = hull.addOrReplaceChild("wheel4", CubeListBuilder.create().texOffs(360, 291).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.039F)).texOffs(386, 291)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.02F)).texOffs(170, 339).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.001F)), PartPose.offset(18.0F, -7.0F, 17.0F));
		PartDefinition wheel4b = wheel4.addOrReplaceChild("wheel4b",
				CubeListBuilder.create().texOffs(420, 291).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.032F)).texOffs(446, 291).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.013F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel5 = hull.addOrReplaceChild("wheel5", CubeListBuilder.create().texOffs(480, 291).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.043F)).texOffs(0, 307)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.024F)).texOffs(200, 339).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.005F)), PartPose.offset(18.0F, -7.0F, 28.0F));
		PartDefinition wheel5b = wheel5.addOrReplaceChild("wheel5b",
				CubeListBuilder.create().texOffs(34, 307).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.036F)).texOffs(60, 307).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.017F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel6 = hull.addOrReplaceChild("wheel6", CubeListBuilder.create().texOffs(94, 307).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.048F)).texOffs(120, 307)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.029F)).texOffs(230, 339).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.01F)), PartPose.offset(-18.0F, -7.0F, -27.0F));
		PartDefinition wheel6b = wheel6.addOrReplaceChild("wheel6b",
				CubeListBuilder.create().texOffs(154, 307).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.041F)).texOffs(180, 307).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.021F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel7 = hull.addOrReplaceChild("wheel7", CubeListBuilder.create().texOffs(214, 307).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.002F)).texOffs(240, 307)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.033F)).texOffs(260, 339).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.014F)), PartPose.offset(-18.0F, -7.0F, -16.0F));
		PartDefinition wheel7b = wheel7.addOrReplaceChild("wheel7b",
				CubeListBuilder.create().texOffs(274, 307).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.045F)).texOffs(300, 307).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.026F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel8 = hull.addOrReplaceChild("wheel8", CubeListBuilder.create().texOffs(334, 307).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.007F)).texOffs(360, 307)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.038F)).texOffs(290, 339).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.019F)), PartPose.offset(-18.0F, -7.0F, -5.0F));
		PartDefinition wheel8b = wheel8.addOrReplaceChild("wheel8b",
				CubeListBuilder.create().texOffs(394, 307).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.05F)).texOffs(420, 307).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.03F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel9 = hull.addOrReplaceChild("wheel9", CubeListBuilder.create().texOffs(454, 307).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.011F)).texOffs(0, 323)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.042F)).texOffs(320, 339).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.023F)), PartPose.offset(-18.0F, -7.0F, 6.0F));
		PartDefinition wheel9b = wheel9.addOrReplaceChild("wheel9b",
				CubeListBuilder.create().texOffs(34, 323).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.004F)).texOffs(60, 323).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.035F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel10 = hull.addOrReplaceChild("wheel10", CubeListBuilder.create().texOffs(94, 323).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.016F)).texOffs(120, 323)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.047F)).texOffs(350, 339).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.028F)), PartPose.offset(-18.0F, -7.0F, 17.0F));
		PartDefinition wheel10b = wheel10.addOrReplaceChild("wheel10b",
				CubeListBuilder.create().texOffs(154, 323).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.009F)).texOffs(180, 323).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.039F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel11 = hull.addOrReplaceChild("wheel11", CubeListBuilder.create().texOffs(214, 323).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.02F)).texOffs(240, 323)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.001F)).texOffs(380, 339).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.032F)), PartPose.offset(-18.0F, -7.0F, 28.0F));
		PartDefinition wheel11b = wheel11.addOrReplaceChild("wheel11b",
				CubeListBuilder.create().texOffs(274, 323).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.013F)).texOffs(300, 323).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.044F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 512, 384);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}