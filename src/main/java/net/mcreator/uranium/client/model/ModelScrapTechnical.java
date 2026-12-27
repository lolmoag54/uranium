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
public class ModelScrapTechnical extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_scrap_technical"), "main");
	public final ModelPart hull;
	public final ModelPart glass0;
	public final ModelPart door0;
	public final ModelPart door1;
	public final ModelPart glass1;
	public final ModelPart turret;
	public final ModelPart glass2;
	public final ModelPart gun;
	public final ModelPart steer0;
	public final ModelPart steer0b;
	public final ModelPart steer1;
	public final ModelPart steer1b;
	public final ModelPart wheel0;
	public final ModelPart wheel0b;
	public final ModelPart wheel1;
	public final ModelPart wheel1b;

	public ModelScrapTechnical(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.glass0 = this.hull.getChild("glass0");
		this.door0 = this.hull.getChild("door0");
		this.door1 = this.hull.getChild("door1");
		this.glass1 = this.door1.getChild("glass1");
		this.turret = this.hull.getChild("turret");
		this.glass2 = this.turret.getChild("glass2");
		this.gun = this.turret.getChild("gun");
		this.steer0 = this.hull.getChild("steer0");
		this.steer0b = this.steer0.getChild("steer0b");
		this.steer1 = this.hull.getChild("steer1");
		this.steer1b = this.steer1.getChild("steer1b");
		this.wheel0 = this.hull.getChild("wheel0");
		this.wheel0b = this.wheel0.getChild("wheel0b");
		this.wheel1 = this.hull.getChild("wheel1");
		this.wheel1b = this.wheel1.getChild("wheel1b");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hull = partdefinition.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(0, 0).addBox(-11.0F, -11.0F, -34.0F, 22.0F, 4.0F, 70.0F, new CubeDeformation(0.0F)).texOffs(0, 74).addBox(-12.0F, -20.0F, -34.0F, 24.0F, 9.0F, 18.0F, new CubeDeformation(0.031F)).texOffs(150, 123)
						.addBox(-11.0F, -21.0F, -33.0F, 22.0F, 1.0F, 16.0F, new CubeDeformation(0.012F)).texOffs(370, 142).addBox(-10.0F, -19.0F, -35.0F, 20.0F, 7.0F, 1.0F, new CubeDeformation(0.043F)).texOffs(484, 142)
						.addBox(8.0F, -18.0F, -36.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.024F)).texOffs(496, 142).addBox(-12.0F, -18.0F, -36.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.004F)).texOffs(412, 142)
						.addBox(-13.0F, -13.0F, -37.0F, 26.0F, 4.0F, 3.0F, new CubeDeformation(0.035F)).texOffs(410, 123).addBox(5.0F, -20.0F, -38.0F, 2.0F, 9.0F, 2.0F, new CubeDeformation(0.016F)).texOffs(418, 123)
						.addBox(-7.0F, -20.0F, -38.0F, 2.0F, 9.0F, 2.0F, new CubeDeformation(0.047F)).texOffs(82, 152).addBox(-9.0F, -20.0F, -38.0F, 18.0F, 2.0F, 2.0F, new CubeDeformation(0.028F)).texOffs(172, 74)
						.addBox(-12.0F, -14.0F, -16.0F, 24.0F, 3.0F, 22.0F, new CubeDeformation(0.009F)).texOffs(182, 142).addBox(-12.0F, -21.0F, 4.0F, 24.0F, 7.0F, 2.0F, new CubeDeformation(0.04F)).texOffs(0, 142)
						.addBox(-11.0F, -31.0F, 4.0F, 22.0F, 9.0F, 1.0F, new CubeDeformation(0.021F)).texOffs(366, 123).addBox(11.0F, -32.0F, -14.0F, 1.0F, 12.0F, 1.0F, new CubeDeformation(0.002F)).texOffs(370, 123)
						.addBox(11.0F, -32.0F, 4.0F, 1.0F, 12.0F, 1.0F, new CubeDeformation(0.033F)).texOffs(374, 123).addBox(-12.0F, -32.0F, 4.0F, 1.0F, 12.0F, 1.0F, new CubeDeformation(0.013F)).texOffs(46, 142)
						.addBox(-9.0F, -15.0F, -8.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.044F)).texOffs(234, 142).addBox(-9.0F, -22.0F, -2.0F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.025F)).texOffs(78, 142)
						.addBox(1.0F, -15.0F, -8.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.006F)).texOffs(254, 142).addBox(1.0F, -22.0F, -2.0F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.037F)).texOffs(20, 152)
						.addBox(-9.0F, -23.0F, -13.0F, 6.0F, 2.0F, 3.0F, new CubeDeformation(0.018F)).texOffs(320, 0).addBox(-13.0F, -14.0F, 6.0F, 26.0F, 2.0F, 32.0F, new CubeDeformation(0.049F)).texOffs(184, 0)
						.addBox(12.0F, -21.0F, 6.0F, 2.0F, 7.0F, 32.0F, new CubeDeformation(0.03F)).texOffs(252, 0).addBox(-14.0F, -21.0F, 6.0F, 2.0F, 7.0F, 32.0F, new CubeDeformation(0.011F)).texOffs(274, 142)
						.addBox(-13.0F, -21.0F, 36.0F, 26.0F, 7.0F, 2.0F, new CubeDeformation(0.042F)).texOffs(350, 123).addBox(10.0F, -34.0F, 7.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.022F)).texOffs(358, 123)
						.addBox(-12.0F, -34.0F, 7.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.003F)).texOffs(122, 152).addBox(-12.0F, -35.0F, 7.0F, 24.0F, 2.0F, 2.0F, new CubeDeformation(0.034F)).texOffs(38, 152)
						.addBox(4.0F, -37.0F, 7.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.015F)).texOffs(50, 152).addBox(-8.0F, -37.0F, 7.0F, 4.0F, 3.0F, 2.0F, new CubeDeformation(0.046F)).texOffs(464, 101)
						.addBox(12.0F, -15.0F, -33.0F, 3.0F, 3.0F, 16.0F, new CubeDeformation(0.027F)).texOffs(0, 123).addBox(-15.0F, -15.0F, -33.0F, 3.0F, 3.0F, 16.0F, new CubeDeformation(0.008F)).texOffs(38, 123)
						.addBox(12.0F, -15.0F, 14.0F, 3.0F, 3.0F, 16.0F, new CubeDeformation(0.039F)).texOffs(76, 123).addBox(-15.0F, -15.0F, 14.0F, 3.0F, 3.0F, 16.0F, new CubeDeformation(0.02F)).texOffs(382, 123)
						.addBox(5.0F, -19.0F, 28.0F, 7.0F, 5.0F, 7.0F, new CubeDeformation(0.001F)).texOffs(174, 152).addBox(11.0F, -17.0F, 38.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.031F)).texOffs(182, 152)
						.addBox(-14.0F, -17.0F, 38.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.012F)).texOffs(62, 152).addBox(12.0F, -26.0F, -13.0F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.043F)).texOffs(72, 152)
						.addBox(-16.0F, -26.0F, -13.0F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.024F)).texOffs(110, 142).addBox(-10.0F, -9.0F, 34.0F, 2.0F, 2.0F, 8.0F, new CubeDeformation(0.005F)).texOffs(330, 142)
						.addBox(-6.0F, -34.0F, -10.0F, 12.0F, 1.0F, 8.0F, new CubeDeformation(0.036F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition glass0 = hull.addOrReplaceChild("glass0",
				CubeListBuilder.create().texOffs(426, 123).addBox(-11.0F, -31.0F, -14.0F, 22.0F, 10.0F, 1.0F, new CubeDeformation(0.017F)).texOffs(264, 74).addBox(-12.0F, -33.0F, -15.0F, 24.0F, 2.0F, 21.0F, new CubeDeformation(0.048F))
						.texOffs(378, 123).addBox(-12.0F, -32.0F, -14.0F, 1.0F, 12.0F, 1.0F, new CubeDeformation(0.029F)).texOffs(226, 123).addBox(11.0F, -48.0F, 2.0F, 1.0F, 16.0F, 1.0F, new CubeDeformation(0.01F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition door0 = hull.addOrReplaceChild("door0", CubeListBuilder.create().texOffs(100, 74).addBox(0.0F, 0.0F, 0.0F, 1.0F, 9.0F, 17.0F, new CubeDeformation(0.04F)).texOffs(354, 74)
				.addBox(0.0F, -8.0F, 1.0F, 1.0F, 8.0F, 15.0F, new CubeDeformation(0.021F)).texOffs(190, 152).addBox(1.0F, 3.0F, 13.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.002F)), PartPose.offset(11.0F, -21.0F, -14.0F));
		PartDefinition door1 = hull.addOrReplaceChild("door1",
				CubeListBuilder.create().texOffs(136, 74).addBox(-1.0F, 0.0F, 0.0F, 1.0F, 9.0F, 17.0F, new CubeDeformation(0.033F)).texOffs(198, 152).addBox(-2.0F, 3.0F, 13.0F, 1.0F, 1.0F, 3.0F, new CubeDeformation(0.014F)),
				PartPose.offset(-11.0F, -21.0F, -14.0F));
		PartDefinition glass1 = door1.addOrReplaceChild("glass1", CubeListBuilder.create().texOffs(386, 74).addBox(-1.0F, -8.0F, 1.0F, 1.0F, 8.0F, 15.0F, new CubeDeformation(0.045F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition turret = hull.addOrReplaceChild("turret",
				CubeListBuilder.create().texOffs(84, 74).addBox(-2.0F, -23.0F, -2.0F, 4.0F, 23.0F, 4.0F, new CubeDeformation(0.026F)).texOffs(130, 142).addBox(-4.0F, -2.0F, -4.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.007F)),
				PartPose.offset(0.0F, -14.0F, 18.0F));
		PartDefinition glass2 = turret.addOrReplaceChild("glass2",
				CubeListBuilder.create().texOffs(472, 123).addBox(-8.0F, -30.0F, -6.0F, 7.0F, 10.0F, 1.0F, new CubeDeformation(0.038F)).texOffs(488, 123).addBox(1.0F, -30.0F, -6.0F, 7.0F, 10.0F, 1.0F, new CubeDeformation(0.019F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition gun = turret.addOrReplaceChild("gun",
				CubeListBuilder.create().texOffs(114, 123).addBox(-2.0F, -2.0F, -7.0F, 4.0F, 4.0F, 14.0F, new CubeDeformation(0.05F)).texOffs(422, 101).addBox(-1.0F, -1.0F, -26.0F, 2.0F, 2.0F, 19.0F, new CubeDeformation(0.03F)).texOffs(470, 142)
						.addBox(-2.0F, -2.0F, -29.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.011F)).texOffs(162, 142).addBox(2.0F, -2.0F, -4.0F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.042F)).texOffs(0, 152)
						.addBox(1.0F, -1.0F, 7.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.023F)).texOffs(10, 152).addBox(-2.0F, -1.0F, 7.0F, 1.0F, 2.0F, 4.0F, new CubeDeformation(0.004F)),
				PartPose.offset(0.0F, -25.0F, -2.0F));
		PartDefinition steer0 = hull.addOrReplaceChild("steer0", CubeListBuilder.create().texOffs(418, 74).addBox(-2.0F, -7.0F, -4.0F, 5.0F, 14.0F, 8.0F, new CubeDeformation(0.035F)).texOffs(444, 74)
				.addBox(-2.0F, -4.0F, -7.0F, 5.0F, 8.0F, 14.0F, new CubeDeformation(0.016F)).texOffs(230, 123).addBox(-3.0F, -4.0F, -4.0F, 7.0F, 8.0F, 8.0F, new CubeDeformation(0.047F)), PartPose.offset(13.0F, -7.0F, -24.0F));
		PartDefinition steer0b = steer0.addOrReplaceChild("steer0b",
				CubeListBuilder.create().texOffs(482, 74).addBox(-2.0F, -7.0F, -4.0F, 5.0F, 14.0F, 8.0F, new CubeDeformation(0.028F)).texOffs(0, 101).addBox(-2.0F, -4.0F, -7.0F, 5.0F, 8.0F, 14.0F, new CubeDeformation(0.009F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition steer1 = hull.addOrReplaceChild("steer1", CubeListBuilder.create().texOffs(38, 101).addBox(-2.0F, -7.0F, -4.0F, 5.0F, 14.0F, 8.0F, new CubeDeformation(0.039F)).texOffs(64, 101)
				.addBox(-2.0F, -4.0F, -7.0F, 5.0F, 8.0F, 14.0F, new CubeDeformation(0.02F)).texOffs(260, 123).addBox(-3.0F, -4.0F, -4.0F, 7.0F, 8.0F, 8.0F, new CubeDeformation(0.001F)), PartPose.offset(-13.0F, -7.0F, -24.0F));
		PartDefinition steer1b = steer1.addOrReplaceChild("steer1b",
				CubeListBuilder.create().texOffs(102, 101).addBox(-2.0F, -7.0F, -4.0F, 5.0F, 14.0F, 8.0F, new CubeDeformation(0.032F)).texOffs(128, 101).addBox(-2.0F, -4.0F, -7.0F, 5.0F, 8.0F, 14.0F, new CubeDeformation(0.013F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel0 = hull.addOrReplaceChild("wheel0", CubeListBuilder.create().texOffs(166, 101).addBox(-2.0F, -7.0F, -4.0F, 5.0F, 14.0F, 8.0F, new CubeDeformation(0.044F)).texOffs(192, 101)
				.addBox(-2.0F, -4.0F, -7.0F, 5.0F, 8.0F, 14.0F, new CubeDeformation(0.025F)).texOffs(290, 123).addBox(-3.0F, -4.0F, -4.0F, 7.0F, 8.0F, 8.0F, new CubeDeformation(0.006F)), PartPose.offset(13.0F, -7.0F, 22.0F));
		PartDefinition wheel0b = wheel0.addOrReplaceChild("wheel0b",
				CubeListBuilder.create().texOffs(230, 101).addBox(-2.0F, -7.0F, -4.0F, 5.0F, 14.0F, 8.0F, new CubeDeformation(0.037F)).texOffs(256, 101).addBox(-2.0F, -4.0F, -7.0F, 5.0F, 8.0F, 14.0F, new CubeDeformation(0.018F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel1 = hull.addOrReplaceChild("wheel1", CubeListBuilder.create().texOffs(294, 101).addBox(-2.0F, -7.0F, -4.0F, 5.0F, 14.0F, 8.0F, new CubeDeformation(0.048F)).texOffs(320, 101)
				.addBox(-2.0F, -4.0F, -7.0F, 5.0F, 8.0F, 14.0F, new CubeDeformation(0.029F)).texOffs(320, 123).addBox(-3.0F, -4.0F, -4.0F, 7.0F, 8.0F, 8.0F, new CubeDeformation(0.01F)), PartPose.offset(-13.0F, -7.0F, 22.0F));
		PartDefinition wheel1b = wheel1.addOrReplaceChild("wheel1b",
				CubeListBuilder.create().texOffs(358, 101).addBox(-2.0F, -7.0F, -4.0F, 5.0F, 14.0F, 8.0F, new CubeDeformation(0.041F)).texOffs(384, 101).addBox(-2.0F, -4.0F, -7.0F, 5.0F, 8.0F, 14.0F, new CubeDeformation(0.022F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 512, 160);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}