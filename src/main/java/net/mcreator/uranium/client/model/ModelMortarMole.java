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
public class ModelMortarMole extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_mortar_mole"), "main");
	public final ModelPart hull;
	public final ModelPart glass0;
	public final ModelPart nose;
	public final ModelPart nose2;
	public final ModelPart treadT;
	public final ModelPart treadB;
	public final ModelPart turret;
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

	public ModelMortarMole(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.glass0 = this.hull.getChild("glass0");
		this.nose = this.hull.getChild("nose");
		this.nose2 = this.hull.getChild("nose2");
		this.treadT = this.hull.getChild("treadT");
		this.treadB = this.hull.getChild("treadB");
		this.turret = this.hull.getChild("turret");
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
				CubeListBuilder.create().texOffs(236, 0).addBox(15.0F, -17.0F, -41.0F, 11.0F, 2.0F, 82.0F, new CubeDeformation(0.0F)).texOffs(0, 98).addBox(-26.0F, -17.0F, -41.0F, 11.0F, 2.0F, 82.0F, new CubeDeformation(0.031F)).texOffs(0, 182)
						.addBox(15.0F, -2.0F, -39.0F, 11.0F, 2.0F, 78.0F, new CubeDeformation(0.012F)).texOffs(178, 182).addBox(-26.0F, -2.0F, -39.0F, 11.0F, 2.0F, 78.0F, new CubeDeformation(0.043F)).texOffs(188, 439)
						.addBox(15.0F, -15.0F, -44.0F, 11.0F, 12.0F, 3.0F, new CubeDeformation(0.024F)).texOffs(216, 439).addBox(-26.0F, -15.0F, -44.0F, 11.0F, 12.0F, 3.0F, new CubeDeformation(0.004F)).texOffs(244, 439)
						.addBox(15.0F, -15.0F, 41.0F, 11.0F, 12.0F, 3.0F, new CubeDeformation(0.035F)).texOffs(272, 439).addBox(-26.0F, -15.0F, 41.0F, 11.0F, 12.0F, 3.0F, new CubeDeformation(0.016F)).texOffs(116, 467)
						.addBox(15.0F, -16.0F, -43.0F, 11.0F, 2.0F, 3.0F, new CubeDeformation(0.047F)).texOffs(144, 467).addBox(-26.0F, -16.0F, -43.0F, 11.0F, 2.0F, 3.0F, new CubeDeformation(0.028F)).texOffs(172, 467)
						.addBox(15.0F, -16.0F, 40.0F, 11.0F, 2.0F, 3.0F, new CubeDeformation(0.009F)).texOffs(200, 467).addBox(-26.0F, -16.0F, 40.0F, 11.0F, 2.0F, 3.0F, new CubeDeformation(0.04F)).texOffs(0, 0)
						.addBox(-15.0F, -16.0F, -44.0F, 30.0F, 10.0F, 88.0F, new CubeDeformation(0.021F)).texOffs(186, 98).addBox(-25.0F, -26.0F, -34.0F, 50.0F, 8.0F, 76.0F, new CubeDeformation(0.002F)).texOffs(0, 262)
						.addBox(-20.0F, -38.0F, -14.0F, 40.0F, 12.0F, 44.0F, new CubeDeformation(0.033F)).texOffs(92, 318).addBox(-17.0F, -40.0F, -8.0F, 34.0F, 2.0F, 34.0F, new CubeDeformation(0.013F)).texOffs(0, 364)
						.addBox(-22.0F, -23.0F, -46.0F, 44.0F, 7.0F, 14.0F, new CubeDeformation(0.044F)).texOffs(88, 467).addBox(16.0F, -25.0F, -48.0F, 5.0F, 4.0F, 2.0F, new CubeDeformation(0.025F)).texOffs(102, 467)
						.addBox(-21.0F, -25.0F, -48.0F, 5.0F, 4.0F, 2.0F, new CubeDeformation(0.006F)).texOffs(168, 262).addBox(25.0F, -25.0F, -36.0F, 2.0F, 12.0F, 36.0F, new CubeDeformation(0.037F)).texOffs(244, 262)
						.addBox(-27.0F, -25.0F, -36.0F, 2.0F, 12.0F, 36.0F, new CubeDeformation(0.018F)).texOffs(320, 262).addBox(25.0F, -25.0F, 3.0F, 2.0F, 12.0F, 36.0F, new CubeDeformation(0.049F)).texOffs(396, 262)
						.addBox(-27.0F, -25.0F, 3.0F, 2.0F, 12.0F, 36.0F, new CubeDeformation(0.03F)).texOffs(440, 439).addBox(-15.0F, -42.0F, 8.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.011F)).texOffs(0, 455)
						.addBox(5.0F, -42.0F, 8.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.042F)).texOffs(34, 467).addBox(8.0F, -44.0F, -6.0F, 6.0F, 4.0F, 6.0F, new CubeDeformation(0.022F)).texOffs(352, 439)
						.addBox(-16.0F, -27.0F, 31.0F, 32.0F, 1.0F, 12.0F, new CubeDeformation(0.003F)).texOffs(300, 439).addBox(18.0F, -26.0F, 36.0F, 5.0F, 6.0F, 8.0F, new CubeDeformation(0.034F)).texOffs(326, 439)
						.addBox(-23.0F, -26.0F, 36.0F, 5.0F, 6.0F, 8.0F, new CubeDeformation(0.015F)).texOffs(228, 467).addBox(18.0F, -22.0F, 42.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.046F)).texOffs(238, 467)
						.addBox(-22.0F, -22.0F, 42.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.027F)).texOffs(40, 455).addBox(-20.0F, -36.0F, 30.0F, 40.0F, 9.0F, 3.0F, new CubeDeformation(0.008F)).texOffs(228, 318)
						.addBox(-17.0F, -66.0F, 24.0F, 1.0F, 26.0F, 1.0F, new CubeDeformation(0.039F)).texOffs(116, 364).addBox(20.0F, -34.0F, -6.0F, 1.0F, 5.0F, 14.0F, new CubeDeformation(0.02F)).texOffs(146, 364)
						.addBox(-21.0F, -34.0F, -6.0F, 1.0F, 5.0F, 14.0F, new CubeDeformation(0.001F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition glass0 = hull.addOrReplaceChild("glass0", CubeListBuilder.create().texOffs(248, 467).addBox(8.0F, -43.0F, -7.0F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.031F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition nose = hull.addOrReplaceChild("nose", CubeListBuilder.create().texOffs(232, 318).addBox(-20.0F, 0.0F, 0.0F, 40.0F, 2.0F, 24.0F, new CubeDeformation(0.012F)),
				PartPose.offsetAndRotation(0.0F, -26.0F, -34.0F, 0.5411F, 0.0F, 0.0F));
		PartDefinition nose2 = hull.addOrReplaceChild("nose2", CubeListBuilder.create().texOffs(0, 439).addBox(-22.0F, 0.0F, 0.0F, 44.0F, 2.0F, 14.0F, new CubeDeformation(0.043F)),
				PartPose.offsetAndRotation(0.0F, -23.0F, -46.0F, 0.3142F, 0.0F, 0.0F));
		PartDefinition treadT = hull.addOrReplaceChild("treadT",
				CubeListBuilder.create().texOffs(262, 467).addBox(15.0F, -1.0F, -39.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.024F)).texOffs(288, 467).addBox(-26.0F, -1.0F, -39.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.005F)).texOffs(314, 467)
						.addBox(15.0F, -1.0F, -34.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.036F)).texOffs(340, 467).addBox(-26.0F, -1.0F, -34.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.017F)).texOffs(366, 467)
						.addBox(15.0F, -1.0F, -29.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.048F)).texOffs(392, 467).addBox(-26.0F, -1.0F, -29.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.029F)).texOffs(418, 467)
						.addBox(15.0F, -1.0F, -24.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.01F)).texOffs(444, 467).addBox(-26.0F, -1.0F, -24.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.04F)).texOffs(470, 467)
						.addBox(15.0F, -1.0F, -19.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.021F)).texOffs(0, 479).addBox(-26.0F, -1.0F, -19.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.002F)).texOffs(26, 479)
						.addBox(15.0F, -1.0F, -14.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.033F)).texOffs(52, 479).addBox(-26.0F, -1.0F, -14.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.014F)).texOffs(78, 479)
						.addBox(15.0F, -1.0F, -9.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.045F)).texOffs(104, 479).addBox(-26.0F, -1.0F, -9.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.026F)).texOffs(130, 479)
						.addBox(15.0F, -1.0F, -4.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.007F)).texOffs(156, 479).addBox(-26.0F, -1.0F, -4.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.038F)).texOffs(182, 479)
						.addBox(15.0F, -1.0F, 1.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.019F)).texOffs(208, 479).addBox(-26.0F, -1.0F, 1.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.05F)).texOffs(234, 479)
						.addBox(15.0F, -1.0F, 6.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.03F)).texOffs(260, 479).addBox(-26.0F, -1.0F, 6.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.011F)).texOffs(286, 479)
						.addBox(15.0F, -1.0F, 11.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.042F)).texOffs(312, 479).addBox(-26.0F, -1.0F, 11.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.023F)).texOffs(338, 479)
						.addBox(15.0F, -1.0F, 16.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.004F)).texOffs(364, 479).addBox(-26.0F, -1.0F, 16.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.035F)).texOffs(390, 479)
						.addBox(15.0F, -1.0F, 21.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.016F)).texOffs(416, 479).addBox(-26.0F, -1.0F, 21.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.047F)).texOffs(442, 479)
						.addBox(15.0F, -1.0F, 26.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.028F)).texOffs(468, 479).addBox(-26.0F, -1.0F, 26.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.009F)).texOffs(0, 482)
						.addBox(15.0F, -1.0F, 31.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.039F)).texOffs(26, 482).addBox(-26.0F, -1.0F, 31.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)),
				PartPose.offset(0.0F, -17.0F, 0.0F));
		PartDefinition treadB = hull.addOrReplaceChild("treadB",
				CubeListBuilder.create().texOffs(52, 482).addBox(15.0F, -1.0F, -37.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.001F)).texOffs(78, 482).addBox(-26.0F, -1.0F, -37.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.032F)).texOffs(104, 482)
						.addBox(15.0F, -1.0F, -32.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.013F)).texOffs(130, 482).addBox(-26.0F, -1.0F, -32.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.044F)).texOffs(156, 482)
						.addBox(15.0F, -1.0F, -27.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.025F)).texOffs(182, 482).addBox(-26.0F, -1.0F, -27.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.006F)).texOffs(208, 482)
						.addBox(15.0F, -1.0F, -22.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.037F)).texOffs(234, 482).addBox(-26.0F, -1.0F, -22.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.018F)).texOffs(260, 482)
						.addBox(15.0F, -1.0F, -17.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.048F)).texOffs(286, 482).addBox(-26.0F, -1.0F, -17.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.029F)).texOffs(312, 482)
						.addBox(15.0F, -1.0F, -12.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.01F)).texOffs(338, 482).addBox(-26.0F, -1.0F, -12.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.041F)).texOffs(364, 482)
						.addBox(15.0F, -1.0F, -7.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.022F)).texOffs(390, 482).addBox(-26.0F, -1.0F, -7.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.003F)).texOffs(416, 482)
						.addBox(15.0F, -1.0F, -2.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.034F)).texOffs(442, 482).addBox(-26.0F, -1.0F, -2.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.015F)).texOffs(468, 482)
						.addBox(15.0F, -1.0F, 3.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.046F)).texOffs(0, 485).addBox(-26.0F, -1.0F, 3.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.027F)).texOffs(26, 485)
						.addBox(15.0F, -1.0F, 8.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.007F)).texOffs(52, 485).addBox(-26.0F, -1.0F, 8.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.038F)).texOffs(78, 485)
						.addBox(15.0F, -1.0F, 13.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.019F)).texOffs(104, 485).addBox(-26.0F, -1.0F, 13.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(130, 485)
						.addBox(15.0F, -1.0F, 18.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.031F)).texOffs(156, 485).addBox(-26.0F, -1.0F, 18.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.012F)).texOffs(182, 485)
						.addBox(15.0F, -1.0F, 23.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.043F)).texOffs(208, 485).addBox(-26.0F, -1.0F, 23.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.024F)).texOffs(234, 485)
						.addBox(15.0F, -1.0F, 28.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.005F)).texOffs(260, 485).addBox(-26.0F, -1.0F, 28.0F, 11.0F, 1.0F, 2.0F, new CubeDeformation(0.036F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition turret = hull.addOrReplaceChild("turret",
				CubeListBuilder.create().texOffs(360, 318).addBox(-9.0F, -7.0F, -9.0F, 18.0F, 14.0F, 12.0F, new CubeDeformation(0.016F)).texOffs(116, 439).addBox(-7.0F, -5.0F, -14.0F, 14.0F, 10.0F, 6.0F, new CubeDeformation(0.047F)),
				PartPose.offset(0.0F, -30.0F, -14.0F));
		PartDefinition gun = turret.addOrReplaceChild("gun",
				CubeListBuilder.create().texOffs(214, 364).addBox(-5.0F, -5.0F, -6.0F, 10.0F, 10.0F, 8.0F, new CubeDeformation(0.028F)).texOffs(0, 318).addBox(-3.0F, -3.0F, -46.0F, 6.0F, 6.0F, 40.0F, new CubeDeformation(0.009F)).texOffs(156, 439)
						.addBox(-4.0F, -4.0F, -26.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.04F)).texOffs(176, 364).addBox(-5.0F, -5.0F, -55.0F, 10.0F, 10.0F, 9.0F, new CubeDeformation(0.021F)).texOffs(58, 467)
						.addBox(-6.0F, -3.0F, -52.0F, 12.0F, 6.0F, 3.0F, new CubeDeformation(0.002F)),
				PartPose.offset(0.0F, 0.0F, -12.0F));
		PartDefinition wheel0 = hull.addOrReplaceChild("wheel0", CubeListBuilder.create().texOffs(250, 364).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.033F)).texOffs(280, 364)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.014F)).texOffs(126, 455).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.045F)), PartPose.offset(20.0F, -7.0F, -32.0F));
		PartDefinition wheel0b = wheel0.addOrReplaceChild("wheel0b",
				CubeListBuilder.create().texOffs(322, 364).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.025F)).texOffs(352, 364).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.006F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel1 = hull.addOrReplaceChild("wheel1", CubeListBuilder.create().texOffs(394, 364).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.037F)).texOffs(424, 364)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.018F)).texOffs(160, 455).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.049F)), PartPose.offset(20.0F, -7.0F, -19.0F));
		PartDefinition wheel1b = wheel1.addOrReplaceChild("wheel1b",
				CubeListBuilder.create().texOffs(466, 364).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.03F)).texOffs(0, 385).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.011F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel2 = hull.addOrReplaceChild("wheel2", CubeListBuilder.create().texOffs(42, 385).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.042F)).texOffs(72, 385)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.023F)).texOffs(194, 455).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.003F)), PartPose.offset(20.0F, -7.0F, -6.0F));
		PartDefinition wheel2b = wheel2.addOrReplaceChild("wheel2b",
				CubeListBuilder.create().texOffs(114, 385).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.034F)).texOffs(144, 385).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.015F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel3 = hull.addOrReplaceChild("wheel3", CubeListBuilder.create().texOffs(186, 385).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.046F)).texOffs(216, 385)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.027F)).texOffs(228, 455).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.008F)), PartPose.offset(20.0F, -7.0F, 7.0F));
		PartDefinition wheel3b = wheel3.addOrReplaceChild("wheel3b",
				CubeListBuilder.create().texOffs(258, 385).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.039F)).texOffs(288, 385).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.02F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel4 = hull.addOrReplaceChild("wheel4", CubeListBuilder.create().texOffs(330, 385).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.001F)).texOffs(360, 385)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.032F)).texOffs(262, 455).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.013F)), PartPose.offset(20.0F, -7.0F, 20.0F));
		PartDefinition wheel4b = wheel4.addOrReplaceChild("wheel4b",
				CubeListBuilder.create().texOffs(402, 385).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.043F)).texOffs(432, 385).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.024F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel5 = hull.addOrReplaceChild("wheel5", CubeListBuilder.create().texOffs(474, 385).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.005F)).texOffs(0, 403)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.036F)).texOffs(296, 455).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.017F)), PartPose.offset(20.0F, -7.0F, 33.0F));
		PartDefinition wheel5b = wheel5.addOrReplaceChild("wheel5b",
				CubeListBuilder.create().texOffs(42, 403).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.048F)).texOffs(72, 403).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.029F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel6 = hull.addOrReplaceChild("wheel6", CubeListBuilder.create().texOffs(114, 403).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.01F)).texOffs(144, 403)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.041F)).texOffs(330, 455).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.021F)), PartPose.offset(-20.0F, -7.0F, -32.0F));
		PartDefinition wheel6b = wheel6.addOrReplaceChild("wheel6b",
				CubeListBuilder.create().texOffs(186, 403).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.002F)).texOffs(216, 403).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.033F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel7 = hull.addOrReplaceChild("wheel7", CubeListBuilder.create().texOffs(258, 403).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.014F)).texOffs(288, 403)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.045F)).texOffs(364, 455).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.026F)), PartPose.offset(-20.0F, -7.0F, -19.0F));
		PartDefinition wheel7b = wheel7.addOrReplaceChild("wheel7b",
				CubeListBuilder.create().texOffs(330, 403).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.007F)).texOffs(360, 403).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.038F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel8 = hull.addOrReplaceChild("wheel8", CubeListBuilder.create().texOffs(402, 403).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.019F)).texOffs(432, 403)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.05F)).texOffs(398, 455).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.03F)), PartPose.offset(-20.0F, -7.0F, -6.0F));
		PartDefinition wheel8b = wheel8.addOrReplaceChild("wheel8b",
				CubeListBuilder.create().texOffs(474, 403).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.011F)).texOffs(0, 421).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.042F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel9 = hull.addOrReplaceChild("wheel9", CubeListBuilder.create().texOffs(42, 421).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.023F)).texOffs(72, 421)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.004F)).texOffs(432, 455).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.035F)), PartPose.offset(-20.0F, -7.0F, 7.0F));
		PartDefinition wheel9b = wheel9.addOrReplaceChild("wheel9b",
				CubeListBuilder.create().texOffs(114, 421).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.016F)).texOffs(144, 421).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.047F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel10 = hull.addOrReplaceChild("wheel10", CubeListBuilder.create().texOffs(186, 421).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.028F)).texOffs(216, 421)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.009F)).texOffs(466, 455).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.039F)), PartPose.offset(-20.0F, -7.0F, 20.0F));
		PartDefinition wheel10b = wheel10.addOrReplaceChild("wheel10b",
				CubeListBuilder.create().texOffs(258, 421).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.02F)).texOffs(288, 421).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.001F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel11 = hull.addOrReplaceChild("wheel11", CubeListBuilder.create().texOffs(330, 421).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.032F)).texOffs(360, 421)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.013F)).texOffs(0, 467).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.044F)), PartPose.offset(-20.0F, -7.0F, 33.0F));
		PartDefinition wheel11b = wheel11.addOrReplaceChild("wheel11b",
				CubeListBuilder.create().texOffs(402, 421).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.025F)).texOffs(432, 421).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.006F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 512, 512);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}