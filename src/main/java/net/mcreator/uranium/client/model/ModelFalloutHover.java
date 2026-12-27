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
public class ModelFalloutHover extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_fallout_hover"), "main");
	public final ModelPart hull;
	public final ModelPart glass0;
	public final ModelPart prop0;
	public final ModelPart prop1;
	public final ModelPart rudder;
	public final ModelPart turret;
	public final ModelPart glass1;
	public final ModelPart gun;

	public ModelFalloutHover(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.glass0 = this.hull.getChild("glass0");
		this.prop0 = this.hull.getChild("prop0");
		this.prop1 = this.hull.getChild("prop1");
		this.rudder = this.hull.getChild("rudder");
		this.turret = this.hull.getChild("turret");
		this.glass1 = this.turret.getChild("glass1");
		this.gun = this.turret.getChild("gun");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hull = partdefinition.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(0, 102).addBox(-24.0F, -8.0F, -44.0F, 48.0F, 8.0F, 88.0F, new CubeDeformation(0.0F)).texOffs(0, 286).addBox(-26.0F, -7.0F, -40.0F, 52.0F, 5.0F, 80.0F, new CubeDeformation(0.031F)).texOffs(0, 0)
						.addBox(-20.0F, -7.0F, -48.0F, 40.0F, 6.0F, 96.0F, new CubeDeformation(0.012F)).texOffs(0, 198).addBox(-23.0F, -12.0F, -42.0F, 46.0F, 4.0F, 84.0F, new CubeDeformation(0.043F)).texOffs(264, 286)
						.addBox(-21.0F, -13.0F, -40.0F, 42.0F, 1.0F, 80.0F, new CubeDeformation(0.024F)).texOffs(0, 450).addBox(-11.0F, -27.0F, -31.0F, 22.0F, 8.0F, 1.0F, new CubeDeformation(0.004F)).texOffs(400, 371)
						.addBox(12.0F, -27.0F, -28.0F, 1.0F, 8.0F, 24.0F, new CubeDeformation(0.035F)).texOffs(450, 371).addBox(-13.0F, -27.0F, -28.0F, 1.0F, 8.0F, 24.0F, new CubeDeformation(0.016F)).texOffs(282, 450)
						.addBox(8.0F, -18.0F, -32.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.047F)).texOffs(292, 450).addBox(-12.0F, -18.0F, -32.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.028F)).texOffs(116, 371)
						.addBox(14.0F, -18.0F, -20.0F, 6.0F, 5.0F, 34.0F, new CubeDeformation(0.009F)).texOffs(196, 371).addBox(-20.0F, -18.0F, -20.0F, 6.0F, 5.0F, 34.0F, new CubeDeformation(0.04F)).texOffs(284, 420)
						.addBox(-10.0F, -22.0F, 6.0F, 20.0F, 9.0F, 12.0F, new CubeDeformation(0.021F)).texOffs(440, 420).addBox(-6.0F, -24.0F, 8.0F, 12.0F, 2.0F, 8.0F, new CubeDeformation(0.002F)).texOffs(70, 450)
						.addBox(4.0F, -40.0F, 25.0F, 18.0F, 2.0F, 5.0F, new CubeDeformation(0.033F)).texOffs(116, 450).addBox(-22.0F, -40.0F, 25.0F, 18.0F, 2.0F, 5.0F, new CubeDeformation(0.013F)).texOffs(162, 450)
						.addBox(4.0F, -14.0F, 25.0F, 18.0F, 2.0F, 5.0F, new CubeDeformation(0.044F)).texOffs(208, 450).addBox(-22.0F, -14.0F, 25.0F, 18.0F, 2.0F, 5.0F, new CubeDeformation(0.025F)).texOffs(36, 420)
						.addBox(2.0F, -38.0F, 25.0F, 2.0F, 24.0F, 5.0F, new CubeDeformation(0.006F)).texOffs(50, 420).addBox(-4.0F, -38.0F, 25.0F, 2.0F, 24.0F, 5.0F, new CubeDeformation(0.037F)).texOffs(64, 420)
						.addBox(22.0F, -38.0F, 25.0F, 2.0F, 24.0F, 5.0F, new CubeDeformation(0.018F)).texOffs(78, 420).addBox(-24.0F, -38.0F, 25.0F, 2.0F, 24.0F, 5.0F, new CubeDeformation(0.049F)).texOffs(348, 420)
						.addBox(12.0F, -26.0F, 26.0F, 2.0F, 13.0F, 3.0F, new CubeDeformation(0.03F)).texOffs(358, 420).addBox(-14.0F, -26.0F, 26.0F, 2.0F, 13.0F, 3.0F, new CubeDeformation(0.011F)).texOffs(108, 420)
						.addBox(-23.0F, -11.0F, -20.0F, 46.0F, 2.0F, 20.0F, new CubeDeformation(0.042F)).texOffs(302, 450).addBox(20.0F, -11.0F, 43.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.022F)).texOffs(310, 450)
						.addBox(-23.0F, -11.0F, 43.0F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.003F)).texOffs(92, 420).addBox(-10.0F, -52.0F, 0.0F, 1.0F, 22.0F, 1.0F, new CubeDeformation(0.034F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition glass0 = hull.addOrReplaceChild("glass0",
				CubeListBuilder.create().texOffs(0, 371).addBox(-12.0F, -28.0F, -30.0F, 24.0F, 15.0F, 34.0F, new CubeDeformation(0.015F)).texOffs(276, 371).addBox(-13.0F, -30.0F, -31.0F, 26.0F, 2.0F, 36.0F, new CubeDeformation(0.046F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition prop0 = hull.addOrReplaceChild("prop0", CubeListBuilder.create().texOffs(254, 450).addBox(-2.0F, -2.0F, -1.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.027F)).texOffs(96, 420)
				.addBox(-1.0F, -11.0F, 0.0F, 2.0F, 22.0F, 1.0F, new CubeDeformation(0.008F)).texOffs(318, 450).addBox(-11.0F, -1.0F, 0.0F, 22.0F, 2.0F, 1.0F, new CubeDeformation(0.039F)), PartPose.offset(13.0F, -26.0F, 27.0F));
		PartDefinition prop1 = hull.addOrReplaceChild("prop1", CubeListBuilder.create().texOffs(268, 450).addBox(-2.0F, -2.0F, -1.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.02F)).texOffs(102, 420)
				.addBox(-1.0F, -11.0F, 0.0F, 2.0F, 22.0F, 1.0F, new CubeDeformation(0.001F)).texOffs(364, 450).addBox(-11.0F, -1.0F, 0.0F, 22.0F, 2.0F, 1.0F, new CubeDeformation(0.031F)), PartPose.offset(-13.0F, -26.0F, 27.0F));
		PartDefinition rudder = hull.addOrReplaceChild("rudder",
				CubeListBuilder.create().texOffs(0, 420).addBox(12.0F, -22.0F, 0.0F, 1.0F, 22.0F, 8.0F, new CubeDeformation(0.012F)).texOffs(18, 420).addBox(-13.0F, -22.0F, 0.0F, 1.0F, 22.0F, 8.0F, new CubeDeformation(0.043F)),
				PartPose.offset(0.0F, -14.0F, 32.0F));
		PartDefinition turret = hull.addOrReplaceChild("turret", CubeListBuilder.create(), PartPose.offset(0.0F, -30.0F, -14.0F));
		PartDefinition glass1 = turret.addOrReplaceChild("glass1", CubeListBuilder.create().texOffs(400, 420).addBox(-5.0F, -4.0F, -5.0F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.024F)).texOffs(46, 450)
				.addBox(-7.0F, -10.0F, -5.0F, 5.0F, 7.0F, 1.0F, new CubeDeformation(0.005F)).texOffs(58, 450).addBox(2.0F, -10.0F, -5.0F, 5.0F, 7.0F, 1.0F, new CubeDeformation(0.036F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition gun = turret.addOrReplaceChild("gun", CubeListBuilder.create().texOffs(368, 420).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 12.0F, new CubeDeformation(0.017F)).texOffs(240, 420)
				.addBox(-1.0F, -1.0F, -25.0F, 2.0F, 2.0F, 20.0F, new CubeDeformation(0.048F)).texOffs(480, 420).addBox(2.0F, -2.0F, -3.0F, 4.0F, 5.0F, 5.0F, new CubeDeformation(0.029F)), PartPose.offset(0.0F, -6.0F, -3.0F));
		return LayerDefinition.create(meshdefinition, 512, 480);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}