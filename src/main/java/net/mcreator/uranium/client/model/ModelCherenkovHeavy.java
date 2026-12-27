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
public class ModelCherenkovHeavy extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_cherenkov_heavy"), "main");
	public final ModelPart hull;
	public final ModelPart nose;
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
	public final ModelPart wheel12;
	public final ModelPart wheel12b;
	public final ModelPart wheel13;
	public final ModelPart wheel13b;

	public ModelCherenkovHeavy(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.nose = this.hull.getChild("nose");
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
		this.wheel12 = this.hull.getChild("wheel12");
		this.wheel12b = this.wheel12.getChild("wheel12b");
		this.wheel13 = this.hull.getChild("wheel13");
		this.wheel13b = this.wheel13.getChild("wheel13b");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hull = partdefinition.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(284, 0).addBox(19.0F, -20.0F, -49.0F, 12.0F, 2.0F, 98.0F, new CubeDeformation(0.0F)).texOffs(0, 116).addBox(-31.0F, -20.0F, -49.0F, 12.0F, 2.0F, 98.0F, new CubeDeformation(0.031F)).texOffs(220, 116)
						.addBox(19.0F, -2.0F, -47.0F, 12.0F, 2.0F, 94.0F, new CubeDeformation(0.012F)).texOffs(0, 216).addBox(-31.0F, -2.0F, -47.0F, 12.0F, 2.0F, 94.0F, new CubeDeformation(0.043F)).texOffs(256, 530)
						.addBox(19.0F, -18.0F, -52.0F, 12.0F, 15.0F, 3.0F, new CubeDeformation(0.024F)).texOffs(286, 530).addBox(-31.0F, -18.0F, -52.0F, 12.0F, 15.0F, 3.0F, new CubeDeformation(0.004F)).texOffs(316, 530)
						.addBox(19.0F, -18.0F, 49.0F, 12.0F, 15.0F, 3.0F, new CubeDeformation(0.035F)).texOffs(346, 530).addBox(-31.0F, -18.0F, 49.0F, 12.0F, 15.0F, 3.0F, new CubeDeformation(0.016F)).texOffs(206, 586)
						.addBox(19.0F, -19.0F, -51.0F, 12.0F, 2.0F, 3.0F, new CubeDeformation(0.047F)).texOffs(236, 586).addBox(-31.0F, -19.0F, -51.0F, 12.0F, 2.0F, 3.0F, new CubeDeformation(0.028F)).texOffs(266, 586)
						.addBox(19.0F, -19.0F, 48.0F, 12.0F, 2.0F, 3.0F, new CubeDeformation(0.009F)).texOffs(296, 586).addBox(-31.0F, -19.0F, 48.0F, 12.0F, 2.0F, 3.0F, new CubeDeformation(0.04F)).texOffs(0, 0)
						.addBox(-19.0F, -19.0F, -52.0F, 38.0F, 12.0F, 104.0F, new CubeDeformation(0.021F)).texOffs(212, 216).addBox(-31.0F, -31.0F, -42.0F, 62.0F, 10.0F, 86.0F, new CubeDeformation(0.002F)).texOffs(128, 416)
						.addBox(-26.0F, -28.0F, -54.0F, 52.0F, 9.0F, 14.0F, new CubeDeformation(0.033F)).texOffs(30, 586).addBox(19.0F, -30.0F, -56.0F, 6.0F, 5.0F, 2.0F, new CubeDeformation(0.013F)).texOffs(46, 586)
						.addBox(-25.0F, -30.0F, -56.0F, 6.0F, 5.0F, 2.0F, new CubeDeformation(0.044F)).texOffs(278, 312).addBox(31.0F, -30.0F, -46.0F, 2.0F, 15.0F, 30.0F, new CubeDeformation(0.025F)).texOffs(342, 312)
						.addBox(-33.0F, -30.0F, -46.0F, 2.0F, 15.0F, 30.0F, new CubeDeformation(0.006F)).texOffs(64, 371).addBox(31.0F, -30.0F, -14.0F, 2.0F, 15.0F, 28.0F, new CubeDeformation(0.037F)).texOffs(124, 371)
						.addBox(-33.0F, -30.0F, -14.0F, 2.0F, 15.0F, 28.0F, new CubeDeformation(0.018F)).texOffs(406, 312).addBox(31.0F, -30.0F, 16.0F, 2.0F, 15.0F, 30.0F, new CubeDeformation(0.049F)).texOffs(0, 371)
						.addBox(-33.0F, -30.0F, 16.0F, 2.0F, 15.0F, 30.0F, new CubeDeformation(0.03F)).texOffs(0, 416).addBox(-20.0F, -33.0F, 18.0F, 40.0F, 2.0F, 24.0F, new CubeDeformation(0.011F)).texOffs(74, 586)
						.addBox(-14.0F, -34.0F, 22.0F, 28.0F, 1.0F, 5.0F, new CubeDeformation(0.042F)).texOffs(140, 586).addBox(-14.0F, -34.0F, 31.0F, 28.0F, 1.0F, 5.0F, new CubeDeformation(0.022F)).texOffs(72, 552)
						.addBox(20.0F, -33.0F, 36.0F, 8.0F, 8.0F, 9.0F, new CubeDeformation(0.003F)).texOffs(106, 552).addBox(-28.0F, -33.0F, 36.0F, 8.0F, 8.0F, 9.0F, new CubeDeformation(0.034F)).texOffs(326, 586)
						.addBox(22.0F, -31.0F, 45.0F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.015F)).texOffs(336, 586).addBox(-26.0F, -31.0F, 45.0F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.046F)).texOffs(364, 586)
						.addBox(22.0F, -25.0F, 52.0F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.027F)).texOffs(376, 586).addBox(-27.0F, -25.0F, 52.0F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.008F)).texOffs(402, 570)
						.addBox(-28.0F, -32.0F, -34.0F, 14.0F, 1.0F, 10.0F, new CubeDeformation(0.039F)).texOffs(312, 570).addBox(8.0F, -33.0F, -36.0F, 12.0F, 2.0F, 11.0F, new CubeDeformation(0.02F)).texOffs(388, 586)
						.addBox(9.0F, -33.0F, -38.0F, 10.0F, 2.0F, 1.0F, new CubeDeformation(0.001F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition nose = hull.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(376, 530).addBox(-26.0F, 0.0F, 0.0F, 52.0F, 2.0F, 16.0F, new CubeDeformation(0.031F)),
				PartPose.offsetAndRotation(0.0F, -28.0F, -54.0F, 0.384F, 0.0F, 0.0F));
		PartDefinition treadT = hull.addOrReplaceChild("treadT",
				CubeListBuilder.create().texOffs(410, 586).addBox(19.0F, -1.0F, -47.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.012F)).texOffs(438, 586).addBox(-31.0F, -1.0F, -47.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.043F)).texOffs(466, 586)
						.addBox(19.0F, -1.0F, -42.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.024F)).texOffs(0, 595).addBox(-31.0F, -1.0F, -42.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.005F)).texOffs(28, 595)
						.addBox(19.0F, -1.0F, -37.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.036F)).texOffs(56, 595).addBox(-31.0F, -1.0F, -37.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.017F)).texOffs(84, 595)
						.addBox(19.0F, -1.0F, -32.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.048F)).texOffs(112, 595).addBox(-31.0F, -1.0F, -32.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.029F)).texOffs(140, 595)
						.addBox(19.0F, -1.0F, -27.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.01F)).texOffs(168, 595).addBox(-31.0F, -1.0F, -27.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.04F)).texOffs(196, 595)
						.addBox(19.0F, -1.0F, -22.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.021F)).texOffs(224, 595).addBox(-31.0F, -1.0F, -22.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.002F)).texOffs(252, 595)
						.addBox(19.0F, -1.0F, -17.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.033F)).texOffs(280, 595).addBox(-31.0F, -1.0F, -17.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.014F)).texOffs(308, 595)
						.addBox(19.0F, -1.0F, -12.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.045F)).texOffs(336, 595).addBox(-31.0F, -1.0F, -12.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.026F)).texOffs(364, 595)
						.addBox(19.0F, -1.0F, -7.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.007F)).texOffs(392, 595).addBox(-31.0F, -1.0F, -7.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.038F)).texOffs(420, 595)
						.addBox(19.0F, -1.0F, -2.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.019F)).texOffs(448, 595).addBox(-31.0F, -1.0F, -2.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.05F)).texOffs(476, 595)
						.addBox(19.0F, -1.0F, 3.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.03F)).texOffs(0, 598).addBox(-31.0F, -1.0F, 3.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.011F)).texOffs(28, 598)
						.addBox(19.0F, -1.0F, 8.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.042F)).texOffs(56, 598).addBox(-31.0F, -1.0F, 8.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.023F)).texOffs(84, 598)
						.addBox(19.0F, -1.0F, 13.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.004F)).texOffs(112, 598).addBox(-31.0F, -1.0F, 13.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.035F)).texOffs(140, 598)
						.addBox(19.0F, -1.0F, 18.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.016F)).texOffs(168, 598).addBox(-31.0F, -1.0F, 18.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.047F)).texOffs(196, 598)
						.addBox(19.0F, -1.0F, 23.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.028F)).texOffs(224, 598).addBox(-31.0F, -1.0F, 23.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.009F)).texOffs(252, 598)
						.addBox(19.0F, -1.0F, 28.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.039F)).texOffs(280, 598).addBox(-31.0F, -1.0F, 28.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)).texOffs(308, 598)
						.addBox(19.0F, -1.0F, 33.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.001F)).texOffs(336, 598).addBox(-31.0F, -1.0F, 33.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.032F)).texOffs(364, 598)
						.addBox(19.0F, -1.0F, 38.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.013F)).texOffs(392, 598).addBox(-31.0F, -1.0F, 38.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.044F)),
				PartPose.offset(0.0F, -20.0F, 0.0F));
		PartDefinition treadB = hull.addOrReplaceChild("treadB",
				CubeListBuilder.create().texOffs(420, 598).addBox(19.0F, -1.0F, -45.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.025F)).texOffs(448, 598).addBox(-31.0F, -1.0F, -45.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.006F)).texOffs(476, 598)
						.addBox(19.0F, -1.0F, -40.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.037F)).texOffs(0, 601).addBox(-31.0F, -1.0F, -40.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.018F)).texOffs(28, 601)
						.addBox(19.0F, -1.0F, -35.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.048F)).texOffs(56, 601).addBox(-31.0F, -1.0F, -35.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.029F)).texOffs(84, 601)
						.addBox(19.0F, -1.0F, -30.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.01F)).texOffs(112, 601).addBox(-31.0F, -1.0F, -30.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.041F)).texOffs(140, 601)
						.addBox(19.0F, -1.0F, -25.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.022F)).texOffs(168, 601).addBox(-31.0F, -1.0F, -25.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.003F)).texOffs(196, 601)
						.addBox(19.0F, -1.0F, -20.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.034F)).texOffs(224, 601).addBox(-31.0F, -1.0F, -20.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.015F)).texOffs(252, 601)
						.addBox(19.0F, -1.0F, -15.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.046F)).texOffs(280, 601).addBox(-31.0F, -1.0F, -15.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.027F)).texOffs(308, 601)
						.addBox(19.0F, -1.0F, -10.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.007F)).texOffs(336, 601).addBox(-31.0F, -1.0F, -10.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.038F)).texOffs(364, 601)
						.addBox(19.0F, -1.0F, -5.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.019F)).texOffs(392, 601).addBox(-31.0F, -1.0F, -5.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(420, 601)
						.addBox(19.0F, -1.0F, 0.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.031F)).texOffs(448, 601).addBox(-31.0F, -1.0F, 0.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.012F)).texOffs(476, 601)
						.addBox(19.0F, -1.0F, 5.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.043F)).texOffs(0, 604).addBox(-31.0F, -1.0F, 5.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.024F)).texOffs(28, 604)
						.addBox(19.0F, -1.0F, 10.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.005F)).texOffs(56, 604).addBox(-31.0F, -1.0F, 10.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.036F)).texOffs(84, 604)
						.addBox(19.0F, -1.0F, 15.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.016F)).texOffs(112, 604).addBox(-31.0F, -1.0F, 15.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.047F)).texOffs(140, 604)
						.addBox(19.0F, -1.0F, 20.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.028F)).texOffs(168, 604).addBox(-31.0F, -1.0F, 20.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.009F)).texOffs(196, 604)
						.addBox(19.0F, -1.0F, 25.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.04F)).texOffs(224, 604).addBox(-31.0F, -1.0F, 25.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.021F)).texOffs(252, 604)
						.addBox(19.0F, -1.0F, 30.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.002F)).texOffs(280, 604).addBox(-31.0F, -1.0F, 30.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.033F)).texOffs(308, 604)
						.addBox(19.0F, -1.0F, 35.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.014F)).texOffs(336, 604).addBox(-31.0F, -1.0F, 35.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.045F)).texOffs(364, 604)
						.addBox(19.0F, -1.0F, 40.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.025F)).texOffs(392, 604).addBox(-31.0F, -1.0F, 40.0F, 12.0F, 1.0F, 2.0F, new CubeDeformation(0.006F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition turret = hull.addOrReplaceChild("turret",
				CubeListBuilder.create().texOffs(118, 312).addBox(-20.0F, -15.0F, -18.0F, 40.0F, 15.0F, 40.0F, new CubeDeformation(0.037F)).texOffs(320, 371).addBox(-15.0F, -17.0F, -13.0F, 30.0F, 2.0F, 32.0F, new CubeDeformation(0.018F))
						.texOffs(84, 530).addBox(-17.0F, -13.0F, 22.0F, 34.0F, 11.0F, 9.0F, new CubeDeformation(0.049F)).texOffs(358, 570).addBox(-13.0F, -18.0F, 0.0F, 11.0F, 1.0F, 11.0F, new CubeDeformation(0.03F)).texOffs(346, 586)
						.addBox(4.0F, -21.0F, -9.0F, 8.0F, 4.0F, 1.0F, new CubeDeformation(0.011F)).texOffs(184, 371).addBox(20.0F, -12.0F, -14.0F, 3.0F, 9.0F, 30.0F, new CubeDeformation(0.042F)).texOffs(250, 371)
						.addBox(-23.0F, -12.0F, -14.0F, 3.0F, 9.0F, 30.0F, new CubeDeformation(0.023F)).texOffs(0, 552).addBox(20.0F, -16.0F, 4.0F, 6.0F, 6.0F, 12.0F, new CubeDeformation(0.003F)).texOffs(36, 552)
						.addBox(-26.0F, -16.0F, 4.0F, 6.0F, 6.0F, 12.0F, new CubeDeformation(0.034F)).texOffs(316, 371).addBox(-16.0F, -49.0F, 18.0F, 1.0F, 34.0F, 1.0F, new CubeDeformation(0.015F)).texOffs(444, 371)
						.addBox(15.0F, -41.0F, 18.0F, 1.0F, 26.0F, 1.0F, new CubeDeformation(0.046F)).texOffs(450, 570).addBox(-5.0F, -20.0F, 12.0F, 10.0F, 3.0F, 8.0F, new CubeDeformation(0.027F)).texOffs(62, 586)
						.addBox(14.0F, -19.0F, -14.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.008F)),
				PartPose.offset(0.0F, -31.0F, -6.0F));
		PartDefinition glass0 = turret.addOrReplaceChild("glass0", CubeListBuilder.create().texOffs(280, 570).addBox(4.0F, -23.0F, -8.0F, 8.0F, 7.0F, 8.0F, new CubeDeformation(0.039F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition gun = turret.addOrReplaceChild("gun",
				CubeListBuilder.create().texOffs(170, 530).addBox(-8.0F, -6.0F, -7.0F, 16.0F, 12.0F, 8.0F, new CubeDeformation(0.02F)).texOffs(0, 312).addBox(-3.0F, -3.0F, -60.0F, 6.0F, 6.0F, 53.0F, new CubeDeformation(0.001F)).texOffs(140, 552)
						.addBox(-4.0F, -4.0F, -36.0F, 8.0F, 8.0F, 9.0F, new CubeDeformation(0.032F)).texOffs(218, 530).addBox(-5.0F, -5.0F, -69.0F, 10.0F, 10.0F, 9.0F, new CubeDeformation(0.013F)).texOffs(0, 586)
						.addBox(-6.0F, -3.0F, -66.0F, 12.0F, 6.0F, 3.0F, new CubeDeformation(0.043F)).texOffs(174, 552).addBox(8.0F, -2.0F, -20.0F, 2.0F, 2.0F, 14.0F, new CubeDeformation(0.024F)),
				PartPose.offset(0.0F, -7.0F, -18.0F));
		PartDefinition wheel0 = hull.addOrReplaceChild("wheel0", CubeListBuilder.create().texOffs(260, 416).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.005F)).texOffs(296, 416)
				.addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.036F)).texOffs(206, 552).addBox(-6.0F, -4.0F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.017F)), PartPose.offset(25.0F, -8.0F, -40.0F));
		PartDefinition wheel0b = wheel0.addOrReplaceChild("wheel0b",
				CubeListBuilder.create().texOffs(344, 416).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.048F)).texOffs(380, 416).addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.029F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel1 = hull.addOrReplaceChild("wheel1", CubeListBuilder.create().texOffs(428, 416).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.01F)).texOffs(464, 416)
				.addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.041F)).texOffs(246, 552).addBox(-6.0F, -4.0F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.021F)), PartPose.offset(25.0F, -8.0F, -27.0F));
		PartDefinition wheel1b = wheel1.addOrReplaceChild("wheel1b",
				CubeListBuilder.create().texOffs(0, 442).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.002F)).texOffs(36, 442).addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.033F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel2 = hull.addOrReplaceChild("wheel2", CubeListBuilder.create().texOffs(84, 442).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.014F)).texOffs(120, 442)
				.addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.045F)).texOffs(286, 552).addBox(-6.0F, -4.0F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.026F)), PartPose.offset(25.0F, -8.0F, -14.0F));
		PartDefinition wheel2b = wheel2.addOrReplaceChild("wheel2b",
				CubeListBuilder.create().texOffs(168, 442).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.007F)).texOffs(204, 442).addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.038F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel3 = hull.addOrReplaceChild("wheel3", CubeListBuilder.create().texOffs(252, 442).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.019F)).texOffs(288, 442)
				.addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.05F)).texOffs(326, 552).addBox(-6.0F, -4.0F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.03F)), PartPose.offset(25.0F, -8.0F, -1.0F));
		PartDefinition wheel3b = wheel3.addOrReplaceChild("wheel3b",
				CubeListBuilder.create().texOffs(336, 442).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.011F)).texOffs(372, 442).addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.042F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel4 = hull.addOrReplaceChild("wheel4", CubeListBuilder.create().texOffs(420, 442).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.023F)).texOffs(456, 442)
				.addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.004F)).texOffs(366, 552).addBox(-6.0F, -4.0F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.035F)), PartPose.offset(25.0F, -8.0F, 12.0F));
		PartDefinition wheel4b = wheel4.addOrReplaceChild("wheel4b",
				CubeListBuilder.create().texOffs(0, 464).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.016F)).texOffs(36, 464).addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.047F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel5 = hull.addOrReplaceChild("wheel5", CubeListBuilder.create().texOffs(84, 464).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.028F)).texOffs(120, 464)
				.addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.009F)).texOffs(406, 552).addBox(-6.0F, -4.0F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.039F)), PartPose.offset(25.0F, -8.0F, 25.0F));
		PartDefinition wheel5b = wheel5.addOrReplaceChild("wheel5b",
				CubeListBuilder.create().texOffs(168, 464).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.02F)).texOffs(204, 464).addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.001F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel6 = hull.addOrReplaceChild("wheel6", CubeListBuilder.create().texOffs(252, 464).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.032F)).texOffs(288, 464)
				.addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.013F)).texOffs(446, 552).addBox(-6.0F, -4.0F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.044F)), PartPose.offset(25.0F, -8.0F, 38.0F));
		PartDefinition wheel6b = wheel6.addOrReplaceChild("wheel6b",
				CubeListBuilder.create().texOffs(336, 464).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.025F)).texOffs(372, 464).addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.006F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel7 = hull.addOrReplaceChild("wheel7", CubeListBuilder.create().texOffs(420, 464).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.037F)).texOffs(456, 464)
				.addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.018F)).texOffs(0, 570).addBox(-6.0F, -4.0F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.048F)), PartPose.offset(-25.0F, -8.0F, -40.0F));
		PartDefinition wheel7b = wheel7.addOrReplaceChild("wheel7b",
				CubeListBuilder.create().texOffs(0, 486).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.029F)).texOffs(36, 486).addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.01F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel8 = hull.addOrReplaceChild("wheel8", CubeListBuilder.create().texOffs(84, 486).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.041F)).texOffs(120, 486)
				.addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.022F)).texOffs(40, 570).addBox(-6.0F, -4.0F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.003F)), PartPose.offset(-25.0F, -8.0F, -27.0F));
		PartDefinition wheel8b = wheel8.addOrReplaceChild("wheel8b",
				CubeListBuilder.create().texOffs(168, 486).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.034F)).texOffs(204, 486).addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.015F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel9 = hull.addOrReplaceChild("wheel9", CubeListBuilder.create().texOffs(252, 486).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.046F)).texOffs(288, 486)
				.addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.027F)).texOffs(80, 570).addBox(-6.0F, -4.0F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.008F)), PartPose.offset(-25.0F, -8.0F, -14.0F));
		PartDefinition wheel9b = wheel9.addOrReplaceChild("wheel9b",
				CubeListBuilder.create().texOffs(336, 486).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.038F)).texOffs(372, 486).addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.019F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel10 = hull.addOrReplaceChild("wheel10", CubeListBuilder.create().texOffs(420, 486).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(456, 486)
				.addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.031F)).texOffs(120, 570).addBox(-6.0F, -4.0F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.012F)), PartPose.offset(-25.0F, -8.0F, -1.0F));
		PartDefinition wheel10b = wheel10.addOrReplaceChild("wheel10b",
				CubeListBuilder.create().texOffs(0, 508).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.043F)).texOffs(36, 508).addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.024F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel11 = hull.addOrReplaceChild("wheel11", CubeListBuilder.create().texOffs(84, 508).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.005F)).texOffs(120, 508)
				.addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.036F)).texOffs(160, 570).addBox(-6.0F, -4.0F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.016F)), PartPose.offset(-25.0F, -8.0F, 12.0F));
		PartDefinition wheel11b = wheel11.addOrReplaceChild("wheel11b",
				CubeListBuilder.create().texOffs(168, 508).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.047F)).texOffs(204, 508).addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.028F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel12 = hull.addOrReplaceChild("wheel12", CubeListBuilder.create().texOffs(252, 508).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.009F)).texOffs(288, 508)
				.addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.04F)).texOffs(200, 570).addBox(-6.0F, -4.0F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.021F)), PartPose.offset(-25.0F, -8.0F, 25.0F));
		PartDefinition wheel12b = wheel12.addOrReplaceChild("wheel12b",
				CubeListBuilder.create().texOffs(336, 508).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.002F)).texOffs(372, 508).addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.033F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel13 = hull.addOrReplaceChild("wheel13", CubeListBuilder.create().texOffs(420, 508).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.014F)).texOffs(456, 508)
				.addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.045F)).texOffs(240, 570).addBox(-6.0F, -4.0F, -4.0F, 12.0F, 8.0F, 8.0F, new CubeDeformation(0.026F)), PartPose.offset(-25.0F, -8.0F, 38.0F));
		PartDefinition wheel13b = wheel13.addOrReplaceChild("wheel13b",
				CubeListBuilder.create().texOffs(0, 530).addBox(-5.0F, -7.0F, -4.0F, 10.0F, 14.0F, 8.0F, new CubeDeformation(0.006F)).texOffs(36, 530).addBox(-5.0F, -4.0F, -7.0F, 10.0F, 8.0F, 14.0F, new CubeDeformation(0.037F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 512, 608);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}