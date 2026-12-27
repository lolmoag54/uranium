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
public class ModelHailSpitter extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_hail_spitter"), "main");
	public final ModelPart hull;
	public final ModelPart treadT;
	public final ModelPart treadB;
	public final ModelPart turret;
	public final ModelPart radar0;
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

	public ModelHailSpitter(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.treadT = this.hull.getChild("treadT");
		this.treadB = this.hull.getChild("treadB");
		this.turret = this.hull.getChild("turret");
		this.radar0 = this.turret.getChild("radar0");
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
				CubeListBuilder.create().texOffs(0, 84).addBox(14.0F, -15.0F, -35.0F, 9.0F, 2.0F, 70.0F, new CubeDeformation(0.0F)).texOffs(158, 84).addBox(-23.0F, -15.0F, -35.0F, 9.0F, 2.0F, 70.0F, new CubeDeformation(0.031F)).texOffs(316, 84)
						.addBox(14.0F, -2.0F, -33.0F, 9.0F, 2.0F, 66.0F, new CubeDeformation(0.012F)).texOffs(0, 156).addBox(-23.0F, -2.0F, -33.0F, 9.0F, 2.0F, 66.0F, new CubeDeformation(0.043F)).texOffs(222, 302)
						.addBox(14.0F, -13.0F, -38.0F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.024F)).texOffs(246, 302).addBox(-23.0F, -13.0F, -38.0F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.004F)).texOffs(270, 302)
						.addBox(14.0F, -13.0F, 35.0F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.035F)).texOffs(294, 302).addBox(-23.0F, -13.0F, 35.0F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.016F)).texOffs(432, 318)
						.addBox(14.0F, -14.0F, -37.0F, 9.0F, 2.0F, 3.0F, new CubeDeformation(0.047F)).texOffs(456, 318).addBox(-23.0F, -14.0F, -37.0F, 9.0F, 2.0F, 3.0F, new CubeDeformation(0.028F)).texOffs(480, 318)
						.addBox(14.0F, -14.0F, 34.0F, 9.0F, 2.0F, 3.0F, new CubeDeformation(0.009F)).texOffs(0, 330).addBox(-23.0F, -14.0F, 34.0F, 9.0F, 2.0F, 3.0F, new CubeDeformation(0.04F)).texOffs(0, 0)
						.addBox(-14.0F, -14.0F, -38.0F, 28.0F, 8.0F, 76.0F, new CubeDeformation(0.021F)).texOffs(208, 0).addBox(-22.0F, -23.0F, -34.0F, 44.0F, 8.0F, 70.0F, new CubeDeformation(0.002F)).texOffs(134, 302)
						.addBox(-18.0F, -20.0F, -40.0F, 36.0F, 6.0F, 8.0F, new CubeDeformation(0.033F)).texOffs(408, 318).addBox(13.0F, -21.0F, -42.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.013F)).texOffs(420, 318)
						.addBox(-17.0F, -21.0F, -42.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.044F)).texOffs(408, 224).addBox(-13.0F, -24.0F, 18.0F, 26.0F, 1.0F, 16.0F, new CubeDeformation(0.025F)).texOffs(150, 156)
						.addBox(22.0F, -22.0F, -26.0F, 2.0F, 9.0F, 56.0F, new CubeDeformation(0.006F)).texOffs(266, 156).addBox(-24.0F, -22.0F, -26.0F, 2.0F, 9.0F, 56.0F, new CubeDeformation(0.037F)).texOffs(46, 330)
						.addBox(17.0F, -20.0F, 36.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.018F)).texOffs(56, 330).addBox(-21.0F, -20.0F, 36.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.049F)).texOffs(248, 318)
						.addBox(-20.0F, -24.0F, -28.0F, 12.0F, 1.0F, 8.0F, new CubeDeformation(0.03F)).texOffs(180, 318).addBox(6.0F, -25.0F, -28.0F, 9.0F, 2.0F, 9.0F, new CubeDeformation(0.011F)).texOffs(0, 254)
						.addBox(18.0F, -24.0F, 24.0F, 4.0F, 4.0F, 12.0F, new CubeDeformation(0.042F)).texOffs(32, 254).addBox(-22.0F, -24.0F, 24.0F, 4.0F, 4.0F, 12.0F, new CubeDeformation(0.022F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition treadT = hull.addOrReplaceChild("treadT",
				CubeListBuilder.create().texOffs(66, 330).addBox(14.0F, -1.0F, -33.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.003F)).texOffs(88, 330).addBox(-23.0F, -1.0F, -33.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.034F)).texOffs(110, 330)
						.addBox(14.0F, -1.0F, -28.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.015F)).texOffs(132, 330).addBox(-23.0F, -1.0F, -28.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.046F)).texOffs(154, 330)
						.addBox(14.0F, -1.0F, -23.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.027F)).texOffs(176, 330).addBox(-23.0F, -1.0F, -23.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.008F)).texOffs(198, 330)
						.addBox(14.0F, -1.0F, -18.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.039F)).texOffs(220, 330).addBox(-23.0F, -1.0F, -18.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)).texOffs(242, 330)
						.addBox(14.0F, -1.0F, -13.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.001F)).texOffs(264, 330).addBox(-23.0F, -1.0F, -13.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.031F)).texOffs(286, 330)
						.addBox(14.0F, -1.0F, -8.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.012F)).texOffs(308, 330).addBox(-23.0F, -1.0F, -8.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.043F)).texOffs(330, 330)
						.addBox(14.0F, -1.0F, -3.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.024F)).texOffs(352, 330).addBox(-23.0F, -1.0F, -3.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.005F)).texOffs(374, 330)
						.addBox(14.0F, -1.0F, 2.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.036F)).texOffs(396, 330).addBox(-23.0F, -1.0F, 2.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.017F)).texOffs(418, 330)
						.addBox(14.0F, -1.0F, 7.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.048F)).texOffs(440, 330).addBox(-23.0F, -1.0F, 7.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.029F)).texOffs(462, 330)
						.addBox(14.0F, -1.0F, 12.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.01F)).texOffs(484, 330).addBox(-23.0F, -1.0F, 12.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.04F)).texOffs(0, 335)
						.addBox(14.0F, -1.0F, 17.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.021F)).texOffs(22, 335).addBox(-23.0F, -1.0F, 17.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.002F)).texOffs(44, 335)
						.addBox(14.0F, -1.0F, 22.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.033F)).texOffs(66, 335).addBox(-23.0F, -1.0F, 22.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.014F)).texOffs(88, 335)
						.addBox(14.0F, -1.0F, 27.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.045F)).texOffs(110, 335).addBox(-23.0F, -1.0F, 27.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.026F)),
				PartPose.offset(0.0F, -15.0F, 0.0F));
		PartDefinition treadB = hull.addOrReplaceChild("treadB",
				CubeListBuilder.create().texOffs(132, 335).addBox(14.0F, -1.0F, -31.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.007F)).texOffs(154, 335).addBox(-23.0F, -1.0F, -31.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.038F)).texOffs(176, 335)
						.addBox(14.0F, -1.0F, -26.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.019F)).texOffs(198, 335).addBox(-23.0F, -1.0F, -26.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.05F)).texOffs(220, 335)
						.addBox(14.0F, -1.0F, -21.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.03F)).texOffs(242, 335).addBox(-23.0F, -1.0F, -21.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.011F)).texOffs(264, 335)
						.addBox(14.0F, -1.0F, -16.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.042F)).texOffs(286, 335).addBox(-23.0F, -1.0F, -16.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.023F)).texOffs(308, 335)
						.addBox(14.0F, -1.0F, -11.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.004F)).texOffs(330, 335).addBox(-23.0F, -1.0F, -11.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.035F)).texOffs(352, 335)
						.addBox(14.0F, -1.0F, -6.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.016F)).texOffs(374, 335).addBox(-23.0F, -1.0F, -6.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.047F)).texOffs(396, 335)
						.addBox(14.0F, -1.0F, -1.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.028F)).texOffs(418, 335).addBox(-23.0F, -1.0F, -1.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.009F)).texOffs(440, 335)
						.addBox(14.0F, -1.0F, 4.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.039F)).texOffs(462, 335).addBox(-23.0F, -1.0F, 4.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)).texOffs(484, 335)
						.addBox(14.0F, -1.0F, 9.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.001F)).texOffs(0, 338).addBox(-23.0F, -1.0F, 9.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.032F)).texOffs(22, 338)
						.addBox(14.0F, -1.0F, 14.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.013F)).texOffs(44, 338).addBox(-23.0F, -1.0F, 14.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.044F)).texOffs(66, 338)
						.addBox(14.0F, -1.0F, 19.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.025F)).texOffs(88, 338).addBox(-23.0F, -1.0F, 19.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.006F)).texOffs(110, 338)
						.addBox(14.0F, -1.0F, 24.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.037F)).texOffs(132, 338).addBox(-23.0F, -1.0F, 24.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.018F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition turret = hull.addOrReplaceChild("turret",
				CubeListBuilder.create().texOffs(382, 156).addBox(-13.0F, -12.0F, -12.0F, 26.0F, 12.0F, 28.0F, new CubeDeformation(0.048F)).texOffs(328, 224).addBox(-10.0F, -14.0F, -8.0F, 20.0F, 2.0F, 20.0F, new CubeDeformation(0.029F))
						.texOffs(24, 330).addBox(-9.0F, -10.0F, -13.0F, 5.0F, 4.0F, 1.0F, new CubeDeformation(0.01F)).texOffs(64, 254).addBox(-2.0F, -24.0F, 12.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.041F)).texOffs(80, 254)
						.addBox(13.0F, -9.0F, -5.0F, 3.0F, 6.0F, 10.0F, new CubeDeformation(0.022F)).texOffs(106, 254).addBox(-16.0F, -9.0F, -5.0F, 3.0F, 6.0F, 10.0F, new CubeDeformation(0.003F)).texOffs(216, 318)
						.addBox(-6.0F, -16.0F, -4.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.034F)),
				PartPose.offset(0.0F, -23.0F, 0.0F));
		PartDefinition radar0 = turret.addOrReplaceChild("radar0", CubeListBuilder.create().texOffs(288, 318).addBox(-11.0F, -7.0F, -1.0F, 22.0F, 7.0F, 2.0F, new CubeDeformation(0.015F)).texOffs(154, 338)
				.addBox(-8.0F, -8.0F, -2.0F, 16.0F, 1.0F, 1.0F, new CubeDeformation(0.046F)).texOffs(36, 330).addBox(-1.0F, -4.0F, -4.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.027F)), PartPose.offset(0.0F, -25.0F, 14.0F));
		PartDefinition gun = turret.addOrReplaceChild("gun",
				CubeListBuilder.create().texOffs(240, 224).addBox(16.0F, -4.0F, -10.0F, 6.0F, 9.0F, 16.0F, new CubeDeformation(0.007F)).texOffs(284, 224).addBox(-22.0F, -4.0F, -10.0F, 6.0F, 9.0F, 16.0F, new CubeDeformation(0.038F)).texOffs(0, 224)
						.addBox(17.0F, -3.0F, -38.0F, 2.0F, 2.0F, 28.0F, new CubeDeformation(0.019F)).texOffs(60, 224).addBox(-19.0F, -3.0F, -38.0F, 2.0F, 2.0F, 28.0F, new CubeDeformation(0.0F)).texOffs(120, 224)
						.addBox(17.0F, 2.0F, -38.0F, 2.0F, 2.0F, 28.0F, new CubeDeformation(0.031F)).texOffs(180, 224).addBox(-19.0F, 2.0F, -38.0F, 2.0F, 2.0F, 28.0F, new CubeDeformation(0.012F)).texOffs(336, 318)
						.addBox(16.0F, -4.0F, -43.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.043F)).texOffs(354, 318).addBox(-20.0F, -4.0F, -43.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.024F)).texOffs(372, 318)
						.addBox(16.0F, 1.0F, -43.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.005F)).texOffs(390, 318).addBox(-20.0F, 1.0F, -43.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.036F)).texOffs(94, 302)
						.addBox(22.0F, -3.0F, -6.0F, 2.0F, 7.0F, 8.0F, new CubeDeformation(0.016F)).texOffs(114, 302).addBox(-24.0F, -3.0F, -6.0F, 2.0F, 7.0F, 8.0F, new CubeDeformation(0.047F)),
				PartPose.offset(0.0F, -6.0F, 0.0F));
		PartDefinition wheel0 = hull.addOrReplaceChild("wheel0", CubeListBuilder.create().texOffs(132, 254).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.028F)).texOffs(158, 254)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.009F)).texOffs(318, 302).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.04F)), PartPose.offset(18.0F, -6.0F, -27.0F));
		PartDefinition wheel0b = wheel0.addOrReplaceChild("wheel0b",
				CubeListBuilder.create().texOffs(192, 254).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.021F)).texOffs(218, 254).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.002F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel1 = hull.addOrReplaceChild("wheel1", CubeListBuilder.create().texOffs(252, 254).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.033F)).texOffs(278, 254)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.014F)).texOffs(348, 302).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.045F)), PartPose.offset(18.0F, -6.0F, -16.0F));
		PartDefinition wheel1b = wheel1.addOrReplaceChild("wheel1b",
				CubeListBuilder.create().texOffs(312, 254).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.025F)).texOffs(338, 254).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.006F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel2 = hull.addOrReplaceChild("wheel2", CubeListBuilder.create().texOffs(372, 254).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.037F)).texOffs(398, 254)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.018F)).texOffs(378, 302).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.049F)), PartPose.offset(18.0F, -6.0F, -5.0F));
		PartDefinition wheel2b = wheel2.addOrReplaceChild("wheel2b",
				CubeListBuilder.create().texOffs(432, 254).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.03F)).texOffs(458, 254).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.011F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel3 = hull.addOrReplaceChild("wheel3", CubeListBuilder.create().texOffs(0, 270).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.042F)).texOffs(26, 270)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.023F)).texOffs(408, 302).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.003F)), PartPose.offset(18.0F, -6.0F, 6.0F));
		PartDefinition wheel3b = wheel3.addOrReplaceChild("wheel3b",
				CubeListBuilder.create().texOffs(60, 270).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.034F)).texOffs(86, 270).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.015F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel4 = hull.addOrReplaceChild("wheel4", CubeListBuilder.create().texOffs(120, 270).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.046F)).texOffs(146, 270)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.027F)).texOffs(438, 302).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.008F)), PartPose.offset(18.0F, -6.0F, 17.0F));
		PartDefinition wheel4b = wheel4.addOrReplaceChild("wheel4b",
				CubeListBuilder.create().texOffs(180, 270).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.039F)).texOffs(206, 270).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.02F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel5 = hull.addOrReplaceChild("wheel5", CubeListBuilder.create().texOffs(240, 270).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.001F)).texOffs(266, 270)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.032F)).texOffs(468, 302).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.013F)), PartPose.offset(18.0F, -6.0F, 28.0F));
		PartDefinition wheel5b = wheel5.addOrReplaceChild("wheel5b",
				CubeListBuilder.create().texOffs(300, 270).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.043F)).texOffs(326, 270).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.024F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel6 = hull.addOrReplaceChild("wheel6", CubeListBuilder.create().texOffs(360, 270).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.005F)).texOffs(386, 270)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.036F)).texOffs(0, 318).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.017F)), PartPose.offset(-18.0F, -6.0F, -27.0F));
		PartDefinition wheel6b = wheel6.addOrReplaceChild("wheel6b",
				CubeListBuilder.create().texOffs(420, 270).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.048F)).texOffs(446, 270).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.029F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel7 = hull.addOrReplaceChild("wheel7", CubeListBuilder.create().texOffs(480, 270).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.01F)).texOffs(0, 286)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.041F)).texOffs(30, 318).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.021F)), PartPose.offset(-18.0F, -6.0F, -16.0F));
		PartDefinition wheel7b = wheel7.addOrReplaceChild("wheel7b",
				CubeListBuilder.create().texOffs(34, 286).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.002F)).texOffs(60, 286).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.033F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel8 = hull.addOrReplaceChild("wheel8", CubeListBuilder.create().texOffs(94, 286).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.014F)).texOffs(120, 286)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.045F)).texOffs(60, 318).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.026F)), PartPose.offset(-18.0F, -6.0F, -5.0F));
		PartDefinition wheel8b = wheel8.addOrReplaceChild("wheel8b",
				CubeListBuilder.create().texOffs(154, 286).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.007F)).texOffs(180, 286).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.038F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel9 = hull.addOrReplaceChild("wheel9", CubeListBuilder.create().texOffs(214, 286).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.019F)).texOffs(240, 286)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.05F)).texOffs(90, 318).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.03F)), PartPose.offset(-18.0F, -6.0F, 6.0F));
		PartDefinition wheel9b = wheel9.addOrReplaceChild("wheel9b",
				CubeListBuilder.create().texOffs(274, 286).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.011F)).texOffs(300, 286).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.042F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel10 = hull.addOrReplaceChild("wheel10", CubeListBuilder.create().texOffs(334, 286).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.023F)).texOffs(360, 286)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.004F)).texOffs(120, 318).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.035F)), PartPose.offset(-18.0F, -6.0F, 17.0F));
		PartDefinition wheel10b = wheel10.addOrReplaceChild("wheel10b",
				CubeListBuilder.create().texOffs(394, 286).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.016F)).texOffs(420, 286).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.047F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel11 = hull.addOrReplaceChild("wheel11", CubeListBuilder.create().texOffs(454, 286).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.028F)).texOffs(0, 302)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.009F)).texOffs(150, 318).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.039F)), PartPose.offset(-18.0F, -6.0F, 28.0F));
		PartDefinition wheel11b = wheel11.addOrReplaceChild("wheel11b",
				CubeListBuilder.create().texOffs(34, 302).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.02F)).texOffs(60, 302).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.001F)),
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