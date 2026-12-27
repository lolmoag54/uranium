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
public class ModelIsotopeTank extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_isotope_tank"), "main");
	public final ModelPart hull;
	public final ModelPart turret;
	public final ModelPart treadT;
	public final ModelPart treadB;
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

	public ModelIsotopeTank(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.turret = this.hull.getChild("turret");
		this.treadT = this.hull.getChild("treadT");
		this.treadB = this.hull.getChild("treadB");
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
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hull = partdefinition.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(176, 0).addBox(13.0F, -15.0F, -32.0F, 9.0F, 3.0F, 64.0F, new CubeDeformation(0.0F)).texOffs(322, 0).addBox(-22.0F, -15.0F, -32.0F, 9.0F, 3.0F, 64.0F, new CubeDeformation(0.031F)).texOffs(0, 70)
						.addBox(13.0F, -3.0F, -30.0F, 9.0F, 3.0F, 60.0F, new CubeDeformation(0.012F)).texOffs(138, 70).addBox(-22.0F, -3.0F, -30.0F, 9.0F, 3.0F, 60.0F, new CubeDeformation(0.043F)).texOffs(234, 201)
						.addBox(13.0F, -12.0F, -34.0F, 9.0F, 9.0F, 3.0F, new CubeDeformation(0.024F)).texOffs(258, 201).addBox(-22.0F, -12.0F, -34.0F, 9.0F, 9.0F, 3.0F, new CubeDeformation(0.004F)).texOffs(282, 201)
						.addBox(13.0F, -12.0F, 31.0F, 9.0F, 9.0F, 3.0F, new CubeDeformation(0.035F)).texOffs(306, 201).addBox(-22.0F, -12.0F, 31.0F, 9.0F, 9.0F, 3.0F, new CubeDeformation(0.016F)).texOffs(0, 0)
						.addBox(-13.0F, -13.0F, -31.0F, 26.0F, 8.0F, 62.0F, new CubeDeformation(0.047F)).texOffs(276, 70).addBox(-20.0F, -21.0F, -26.0F, 40.0F, 6.0F, 54.0F, new CubeDeformation(0.028F)).texOffs(154, 201)
						.addBox(-16.0F, -18.0F, -33.0F, 32.0F, 6.0F, 8.0F, new CubeDeformation(0.009F)).texOffs(348, 217).addBox(11.0F, -20.0F, -34.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.04F)).texOffs(360, 217)
						.addBox(-15.0F, -20.0F, -34.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.021F)).texOffs(364, 133).addBox(-14.0F, -22.0F, 10.0F, 28.0F, 1.0F, 16.0F, new CubeDeformation(0.002F)).texOffs(100, 133)
						.addBox(20.0F, -20.0F, -10.0F, 2.0F, 5.0F, 30.0F, new CubeDeformation(0.033F)).texOffs(164, 133).addBox(-22.0F, -20.0F, -10.0F, 2.0F, 5.0F, 30.0F, new CubeDeformation(0.013F)).texOffs(260, 217)
						.addBox(6.0F, -19.0F, 28.0F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.044F)).texOffs(280, 217).addBox(-11.0F, -19.0F, 28.0F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.025F)).texOffs(384, 217)
						.addBox(-14.0F, -16.0F, -34.0F, 6.0F, 2.0F, 2.0F, new CubeDeformation(0.006F)).texOffs(324, 217).addBox(-20.0F, -22.0F, 4.0F, 6.0F, 1.0F, 6.0F, new CubeDeformation(0.037F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition turret = hull.addOrReplaceChild("turret",
				CubeListBuilder.create().texOffs(0, 133).addBox(-12.0F, -10.0F, -12.0F, 24.0F, 10.0F, 26.0F, new CubeDeformation(0.018F)).texOffs(292, 133).addBox(-9.0F, -12.0F, -8.0F, 18.0F, 2.0F, 18.0F, new CubeDeformation(0.049F))
						.texOffs(330, 201).addBox(-8.0F, -8.0F, 14.0F, 16.0F, 7.0F, 5.0F, new CubeDeformation(0.03F)).texOffs(180, 217).addBox(2.0F, -15.0F, -1.0F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.011F)).texOffs(300, 217)
						.addBox(-8.0F, -14.0F, 0.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.042F)).texOffs(372, 217).addBox(-10.0F, -7.0F, -13.0F, 5.0F, 4.0F, 1.0F, new CubeDeformation(0.022F)).texOffs(288, 133)
						.addBox(11.0F, -32.0F, 8.0F, 1.0F, 22.0F, 1.0F, new CubeDeformation(0.003F)),
				PartPose.offset(0.0F, -21.0F, -1.0F));
		PartDefinition treadT = hull.addOrReplaceChild("treadT",
				CubeListBuilder.create().texOffs(400, 217).addBox(13.0F, -1.0F, -29.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.034F)).texOffs(422, 217).addBox(-22.0F, -1.0F, -29.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.015F)).texOffs(444, 217)
						.addBox(13.0F, -1.0F, -24.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.046F)).texOffs(466, 217).addBox(-22.0F, -1.0F, -24.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.027F)).texOffs(488, 217)
						.addBox(13.0F, -1.0F, -19.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.008F)).texOffs(0, 229).addBox(-22.0F, -1.0F, -19.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.039F)).texOffs(22, 229)
						.addBox(13.0F, -1.0F, -14.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)).texOffs(44, 229).addBox(-22.0F, -1.0F, -14.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.001F)).texOffs(66, 229)
						.addBox(13.0F, -1.0F, -9.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.031F)).texOffs(88, 229).addBox(-22.0F, -1.0F, -9.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.012F)).texOffs(110, 229)
						.addBox(13.0F, -1.0F, -4.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.043F)).texOffs(132, 229).addBox(-22.0F, -1.0F, -4.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.024F)).texOffs(154, 229)
						.addBox(13.0F, -1.0F, 1.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.005F)).texOffs(176, 229).addBox(-22.0F, -1.0F, 1.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.036F)).texOffs(198, 229)
						.addBox(13.0F, -1.0F, 6.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.017F)).texOffs(220, 229).addBox(-22.0F, -1.0F, 6.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.048F)).texOffs(242, 229)
						.addBox(13.0F, -1.0F, 11.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.029F)).texOffs(264, 229).addBox(-22.0F, -1.0F, 11.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.01F)).texOffs(286, 229)
						.addBox(13.0F, -1.0F, 16.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.04F)).texOffs(308, 229).addBox(-22.0F, -1.0F, 16.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.021F)).texOffs(330, 229)
						.addBox(13.0F, -1.0F, 21.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.002F)).texOffs(352, 229).addBox(-22.0F, -1.0F, 21.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.033F)),
				PartPose.offset(0.0F, -15.0F, 0.0F));
		PartDefinition treadB = hull.addOrReplaceChild("treadB",
				CubeListBuilder.create().texOffs(374, 229).addBox(13.0F, -1.0F, -27.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.014F)).texOffs(396, 229).addBox(-22.0F, -1.0F, -27.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.045F)).texOffs(418, 229)
						.addBox(13.0F, -1.0F, -22.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.026F)).texOffs(440, 229).addBox(-22.0F, -1.0F, -22.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.007F)).texOffs(462, 229)
						.addBox(13.0F, -1.0F, -17.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.038F)).texOffs(484, 229).addBox(-22.0F, -1.0F, -17.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.019F)).texOffs(0, 232)
						.addBox(13.0F, -1.0F, -12.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.05F)).texOffs(22, 232).addBox(-22.0F, -1.0F, -12.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.03F)).texOffs(44, 232)
						.addBox(13.0F, -1.0F, -7.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.011F)).texOffs(66, 232).addBox(-22.0F, -1.0F, -7.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.042F)).texOffs(88, 232)
						.addBox(13.0F, -1.0F, -2.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.023F)).texOffs(110, 232).addBox(-22.0F, -1.0F, -2.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.004F)).texOffs(132, 232)
						.addBox(13.0F, -1.0F, 3.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.035F)).texOffs(154, 232).addBox(-22.0F, -1.0F, 3.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.016F)).texOffs(176, 232)
						.addBox(13.0F, -1.0F, 8.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.047F)).texOffs(198, 232).addBox(-22.0F, -1.0F, 8.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.028F)).texOffs(220, 232)
						.addBox(13.0F, -1.0F, 13.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.009F)).texOffs(242, 232).addBox(-22.0F, -1.0F, 13.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.039F)).texOffs(264, 232)
						.addBox(13.0F, -1.0F, 18.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)).texOffs(286, 232).addBox(-22.0F, -1.0F, 18.0F, 9.0F, 1.0F, 2.0F, new CubeDeformation(0.001F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition gun = turret.addOrReplaceChild("gun", CubeListBuilder.create().texOffs(212, 217).addBox(-4.0F, -3.0F, -5.0F, 8.0F, 6.0F, 5.0F, new CubeDeformation(0.032F)).texOffs(228, 133)
				.addBox(-2.0F, -2.0F, -31.0F, 4.0F, 4.0F, 26.0F, new CubeDeformation(0.013F)).texOffs(238, 217).addBox(-3.0F, -3.0F, -36.0F, 6.0F, 6.0F, 5.0F, new CubeDeformation(0.044F)), PartPose.offset(0.0F, -5.0F, -12.0F));
		PartDefinition wheel0 = hull.addOrReplaceChild("wheel0", CubeListBuilder.create().texOffs(452, 133).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.025F)).texOffs(478, 133)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.006F)).texOffs(372, 201).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.037F)), PartPose.offset(17.0F, -8.0F, -24.0F));
		PartDefinition wheel0b = wheel0.addOrReplaceChild("wheel0b",
				CubeListBuilder.create().texOffs(0, 169).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.018F)).texOffs(26, 169).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.048F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel1 = hull.addOrReplaceChild("wheel1", CubeListBuilder.create().texOffs(60, 169).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.029F)).texOffs(86, 169)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.01F)).texOffs(402, 201).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.041F)), PartPose.offset(17.0F, -8.0F, -12.0F));
		PartDefinition wheel1b = wheel1.addOrReplaceChild("wheel1b",
				CubeListBuilder.create().texOffs(120, 169).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.022F)).texOffs(146, 169).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.003F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel2 = hull.addOrReplaceChild("wheel2", CubeListBuilder.create().texOffs(180, 169).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.034F)).texOffs(206, 169)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.015F)).texOffs(432, 201).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.046F)), PartPose.offset(17.0F, -8.0F, 0.0F));
		PartDefinition wheel2b = wheel2.addOrReplaceChild("wheel2b",
				CubeListBuilder.create().texOffs(240, 169).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.027F)).texOffs(266, 169).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.007F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel3 = hull.addOrReplaceChild("wheel3", CubeListBuilder.create().texOffs(300, 169).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.038F)).texOffs(326, 169)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.019F)).texOffs(462, 201).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(17.0F, -8.0F, 12.0F));
		PartDefinition wheel3b = wheel3.addOrReplaceChild("wheel3b",
				CubeListBuilder.create().texOffs(360, 169).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.031F)).texOffs(386, 169).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.012F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel4 = hull.addOrReplaceChild("wheel4", CubeListBuilder.create().texOffs(420, 169).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.043F)).texOffs(446, 169)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.024F)).texOffs(0, 217).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.005F)), PartPose.offset(17.0F, -8.0F, 24.0F));
		PartDefinition wheel4b = wheel4.addOrReplaceChild("wheel4b",
				CubeListBuilder.create().texOffs(480, 169).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.036F)).texOffs(0, 185).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.016F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel5 = hull.addOrReplaceChild("wheel5", CubeListBuilder.create().texOffs(34, 185).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.047F)).texOffs(60, 185)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.028F)).texOffs(30, 217).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.009F)), PartPose.offset(-17.0F, -8.0F, -24.0F));
		PartDefinition wheel5b = wheel5.addOrReplaceChild("wheel5b",
				CubeListBuilder.create().texOffs(94, 185).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.04F)).texOffs(120, 185).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.021F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel6 = hull.addOrReplaceChild("wheel6", CubeListBuilder.create().texOffs(154, 185).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.002F)).texOffs(180, 185)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.033F)).texOffs(60, 217).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.014F)), PartPose.offset(-17.0F, -8.0F, -12.0F));
		PartDefinition wheel6b = wheel6.addOrReplaceChild("wheel6b",
				CubeListBuilder.create().texOffs(214, 185).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.045F)).texOffs(240, 185).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.025F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel7 = hull.addOrReplaceChild("wheel7", CubeListBuilder.create().texOffs(274, 185).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.006F)).texOffs(300, 185)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.037F)).texOffs(90, 217).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.018F)), PartPose.offset(-17.0F, -8.0F, 0.0F));
		PartDefinition wheel7b = wheel7.addOrReplaceChild("wheel7b",
				CubeListBuilder.create().texOffs(334, 185).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.049F)).texOffs(360, 185).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.03F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel8 = hull.addOrReplaceChild("wheel8", CubeListBuilder.create().texOffs(394, 185).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.011F)).texOffs(420, 185)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.042F)).texOffs(120, 217).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.023F)), PartPose.offset(-17.0F, -8.0F, 12.0F));
		PartDefinition wheel8b = wheel8.addOrReplaceChild("wheel8b",
				CubeListBuilder.create().texOffs(454, 185).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.003F)).texOffs(0, 201).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.034F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel9 = hull.addOrReplaceChild("wheel9", CubeListBuilder.create().texOffs(34, 201).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.015F)).texOffs(60, 201)
				.addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.046F)).texOffs(150, 217).addBox(-4.0F, -3.0F, -3.0F, 9.0F, 6.0F, 6.0F, new CubeDeformation(0.027F)), PartPose.offset(-17.0F, -8.0F, 24.0F));
		PartDefinition wheel9b = wheel9.addOrReplaceChild("wheel9b",
				CubeListBuilder.create().texOffs(94, 201).addBox(-3.0F, -5.0F, -3.0F, 7.0F, 10.0F, 6.0F, new CubeDeformation(0.008F)).texOffs(120, 201).addBox(-3.0F, -3.0F, -5.0F, 7.0F, 6.0F, 10.0F, new CubeDeformation(0.039F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 512, 256);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}