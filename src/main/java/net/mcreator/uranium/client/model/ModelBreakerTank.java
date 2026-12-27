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
public class ModelBreakerTank extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_breaker_tank"), "main");
	public final ModelPart hull;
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

	public ModelBreakerTank(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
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
				CubeListBuilder.create().texOffs(220, 0).addBox(16.0F, -19.0F, -40.0F, 12.0F, 3.0F, 80.0F, new CubeDeformation(0.0F)).texOffs(0, 88).addBox(-28.0F, -19.0F, -40.0F, 12.0F, 3.0F, 80.0F, new CubeDeformation(0.031F)).texOffs(184, 88)
						.addBox(16.0F, -3.0F, -37.0F, 12.0F, 3.0F, 74.0F, new CubeDeformation(0.012F)).texOffs(0, 171).addBox(-28.0F, -3.0F, -37.0F, 12.0F, 3.0F, 74.0F, new CubeDeformation(0.043F)).texOffs(100, 375)
						.addBox(16.0F, -16.0F, -42.0F, 12.0F, 13.0F, 3.0F, new CubeDeformation(0.024F)).texOffs(130, 375).addBox(-28.0F, -16.0F, -42.0F, 12.0F, 13.0F, 3.0F, new CubeDeformation(0.004F)).texOffs(160, 375)
						.addBox(16.0F, -16.0F, 39.0F, 12.0F, 13.0F, 3.0F, new CubeDeformation(0.035F)).texOffs(190, 375).addBox(-28.0F, -16.0F, 39.0F, 12.0F, 13.0F, 3.0F, new CubeDeformation(0.016F)).texOffs(0, 0)
						.addBox(-16.0F, -16.0F, -39.0F, 32.0F, 10.0F, 78.0F, new CubeDeformation(0.047F)).texOffs(172, 171).addBox(-26.0F, -26.0F, -33.0F, 52.0F, 7.0F, 68.0F, new CubeDeformation(0.028F)).texOffs(0, 375)
						.addBox(-20.0F, -22.0F, -42.0F, 40.0F, 7.0F, 10.0F, new CubeDeformation(0.009F)).texOffs(406, 392).addBox(15.0F, -25.0F, -43.0F, 5.0F, 5.0F, 2.0F, new CubeDeformation(0.04F)).texOffs(420, 392)
						.addBox(-20.0F, -25.0F, -43.0F, 5.0F, 5.0F, 2.0F, new CubeDeformation(0.021F)).texOffs(140, 293).addBox(-18.0F, -27.0F, 14.0F, 36.0F, 1.0F, 20.0F, new CubeDeformation(0.002F)).texOffs(128, 248)
						.addBox(26.0F, -25.0F, -30.0F, 2.0F, 12.0F, 30.0F, new CubeDeformation(0.033F)).texOffs(192, 248).addBox(-28.0F, -25.0F, -30.0F, 2.0F, 12.0F, 30.0F, new CubeDeformation(0.013F)).texOffs(256, 248)
						.addBox(26.0F, -25.0F, 2.0F, 2.0F, 12.0F, 30.0F, new CubeDeformation(0.044F)).texOffs(320, 248).addBox(-28.0F, -25.0F, 2.0F, 2.0F, 12.0F, 30.0F, new CubeDeformation(0.025F)).texOffs(424, 375)
						.addBox(8.0F, -24.0F, 35.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.006F)).texOffs(448, 375).addBox(-14.0F, -24.0F, 35.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.037F)).texOffs(434, 392)
						.addBox(-24.0F, -27.0F, 6.0F, 8.0F, 1.0F, 6.0F, new CubeDeformation(0.018F)).texOffs(476, 392).addBox(10.0F, -20.0F, 39.0F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.049F)).texOffs(488, 392)
						.addBox(-15.0F, -20.0F, 39.0F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.03F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition turret = hull.addOrReplaceChild("turret",
				CubeListBuilder.create().texOffs(0, 248).addBox(-16.0F, -13.0F, -14.0F, 32.0F, 13.0F, 32.0F, new CubeDeformation(0.011F)).texOffs(44, 293).addBox(-12.0F, -15.0F, -10.0F, 24.0F, 2.0F, 24.0F, new CubeDeformation(0.042F))
						.texOffs(220, 375).addBox(-13.0F, -11.0F, 18.0F, 26.0F, 9.0F, 7.0F, new CubeDeformation(0.022F)).texOffs(316, 375).addBox(3.0F, -19.0F, -1.0F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.003F)).texOffs(374, 392)
						.addBox(-11.0F, -17.0F, 0.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.034F)).texOffs(468, 248).addBox(16.0F, -10.0F, -10.0F, 2.0F, 8.0F, 20.0F, new CubeDeformation(0.015F)).texOffs(0, 293)
						.addBox(-18.0F, -10.0F, -10.0F, 2.0F, 8.0F, 20.0F, new CubeDeformation(0.046F)).texOffs(462, 392).addBox(-12.0F, -9.0F, -15.0F, 6.0F, 5.0F, 1.0F, new CubeDeformation(0.027F)).texOffs(356, 375)
						.addBox(15.0F, -26.0F, 12.0F, 1.0F, 13.0F, 1.0F, new CubeDeformation(0.008F)),
				PartPose.offset(0.0F, -26.0F, -2.0F));
		PartDefinition gun = turret.addOrReplaceChild(
				"gun", CubeListBuilder.create().texOffs(360, 375).addBox(-6.0F, -4.0F, -6.0F, 12.0F, 8.0F, 6.0F, new CubeDeformation(0.039F)).texOffs(384, 248).addBox(-3.0F, -3.0F, -42.0F, 6.0F, 6.0F, 36.0F, new CubeDeformation(0.02F))
						.texOffs(396, 375).addBox(-4.0F, -4.0F, -28.0F, 8.0F, 8.0F, 6.0F, new CubeDeformation(0.001F)).texOffs(286, 375).addBox(-4.0F, -4.0F, -49.0F, 8.0F, 8.0F, 7.0F, new CubeDeformation(0.031F)),
				PartPose.offset(0.0F, -6.0F, -14.0F));
		PartDefinition wheel0 = hull.addOrReplaceChild("wheel0", CubeListBuilder.create().texOffs(252, 293).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.012F)).texOffs(282, 293)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.043F)).texOffs(472, 375).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.024F)), PartPose.offset(21.0F, -10.0F, -30.0F));
		PartDefinition wheel0b = wheel0.addOrReplaceChild("wheel0b",
				CubeListBuilder.create().texOffs(324, 293).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.005F)).texOffs(354, 293).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.036F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel1 = hull.addOrReplaceChild("wheel1", CubeListBuilder.create().texOffs(396, 293).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.017F)).texOffs(426, 293)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.048F)).texOffs(0, 392).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.029F)), PartPose.offset(21.0F, -10.0F, -18.0F));
		PartDefinition wheel1b = wheel1.addOrReplaceChild("wheel1b",
				CubeListBuilder.create().texOffs(468, 293).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.01F)).texOffs(0, 321).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.04F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel2 = hull.addOrReplaceChild("wheel2", CubeListBuilder.create().texOffs(42, 321).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.021F)).texOffs(72, 321)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.002F)).texOffs(34, 392).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.033F)), PartPose.offset(21.0F, -10.0F, -6.0F));
		PartDefinition wheel2b = wheel2.addOrReplaceChild("wheel2b",
				CubeListBuilder.create().texOffs(114, 321).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.014F)).texOffs(144, 321).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.045F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel3 = hull.addOrReplaceChild("wheel3", CubeListBuilder.create().texOffs(186, 321).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.026F)).texOffs(216, 321)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.007F)).texOffs(68, 392).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.038F)), PartPose.offset(21.0F, -10.0F, 6.0F));
		PartDefinition wheel3b = wheel3.addOrReplaceChild("wheel3b",
				CubeListBuilder.create().texOffs(258, 321).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.019F)).texOffs(288, 321).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.05F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel4 = hull.addOrReplaceChild("wheel4", CubeListBuilder.create().texOffs(330, 321).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.03F)).texOffs(360, 321)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.011F)).texOffs(102, 392).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.042F)), PartPose.offset(21.0F, -10.0F, 18.0F));
		PartDefinition wheel4b = wheel4.addOrReplaceChild("wheel4b",
				CubeListBuilder.create().texOffs(402, 321).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.023F)).texOffs(432, 321).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.004F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel5 = hull.addOrReplaceChild("wheel5", CubeListBuilder.create().texOffs(474, 321).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.035F)).texOffs(0, 339)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.016F)).texOffs(136, 392).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.047F)), PartPose.offset(21.0F, -10.0F, 30.0F));
		PartDefinition wheel5b = wheel5.addOrReplaceChild("wheel5b",
				CubeListBuilder.create().texOffs(42, 339).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.028F)).texOffs(72, 339).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.009F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel6 = hull.addOrReplaceChild("wheel6", CubeListBuilder.create().texOffs(114, 339).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.039F)).texOffs(144, 339)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.02F)).texOffs(170, 392).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.001F)), PartPose.offset(-21.0F, -10.0F, -30.0F));
		PartDefinition wheel6b = wheel6.addOrReplaceChild("wheel6b",
				CubeListBuilder.create().texOffs(186, 339).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.032F)).texOffs(216, 339).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.013F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel7 = hull.addOrReplaceChild("wheel7", CubeListBuilder.create().texOffs(258, 339).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.044F)).texOffs(288, 339)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.025F)).texOffs(204, 392).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.006F)), PartPose.offset(-21.0F, -10.0F, -18.0F));
		PartDefinition wheel7b = wheel7.addOrReplaceChild("wheel7b",
				CubeListBuilder.create().texOffs(330, 339).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.037F)).texOffs(360, 339).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.018F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel8 = hull.addOrReplaceChild("wheel8", CubeListBuilder.create().texOffs(402, 339).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.048F)).texOffs(432, 339)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.029F)).texOffs(238, 392).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.01F)), PartPose.offset(-21.0F, -10.0F, -6.0F));
		PartDefinition wheel8b = wheel8.addOrReplaceChild("wheel8b",
				CubeListBuilder.create().texOffs(474, 339).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.041F)).texOffs(0, 357).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.022F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel9 = hull.addOrReplaceChild("wheel9", CubeListBuilder.create().texOffs(42, 357).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.003F)).texOffs(72, 357)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.034F)).texOffs(272, 392).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.015F)), PartPose.offset(-21.0F, -10.0F, 6.0F));
		PartDefinition wheel9b = wheel9.addOrReplaceChild("wheel9b",
				CubeListBuilder.create().texOffs(114, 357).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.046F)).texOffs(144, 357).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.027F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel10 = hull.addOrReplaceChild("wheel10", CubeListBuilder.create().texOffs(186, 357).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.007F)).texOffs(216, 357)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.038F)).texOffs(306, 392).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.019F)), PartPose.offset(-21.0F, -10.0F, 18.0F));
		PartDefinition wheel10b = wheel10.addOrReplaceChild("wheel10b",
				CubeListBuilder.create().texOffs(258, 357).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(288, 357).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.031F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel11 = hull.addOrReplaceChild("wheel11", CubeListBuilder.create().texOffs(330, 357).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.012F)).texOffs(360, 357)
				.addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.043F)).texOffs(340, 392).addBox(-5.0F, -3.0F, -3.0F, 11.0F, 6.0F, 6.0F, new CubeDeformation(0.024F)), PartPose.offset(-21.0F, -10.0F, 30.0F));
		PartDefinition wheel11b = wheel11.addOrReplaceChild("wheel11b",
				CubeListBuilder.create().texOffs(402, 357).addBox(-4.0F, -6.0F, -3.0F, 9.0F, 12.0F, 6.0F, new CubeDeformation(0.005F)).texOffs(432, 357).addBox(-4.0F, -3.0F, -6.0F, 9.0F, 6.0F, 12.0F, new CubeDeformation(0.036F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 512, 416);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}