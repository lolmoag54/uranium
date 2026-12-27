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
public class ModelIodineGunboat extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_iodine_gunboat"), "main");
	public final ModelPart hull;
	public final ModelPart glass0;
	public final ModelPart radar0;
	public final ModelPart turret;
	public final ModelPart gun;
	public final ModelPart rudder;

	public ModelIodineGunboat(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.glass0 = this.hull.getChild("glass0");
		this.radar0 = this.hull.getChild("radar0");
		this.turret = this.hull.getChild("turret");
		this.gun = this.turret.getChild("gun");
		this.rudder = this.hull.getChild("rudder");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hull = partdefinition.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(0, 0).addBox(-19.0F, -10.0F, -48.0F, 38.0F, 8.0F, 104.0F, new CubeDeformation(0.0F)).texOffs(0, 112).addBox(-23.0F, -20.0F, -44.0F, 46.0F, 10.0F, 102.0F, new CubeDeformation(0.031F)).texOffs(288, 376)
						.addBox(-18.0F, -20.0F, -58.0F, 36.0F, 11.0F, 14.0F, new CubeDeformation(0.012F)).texOffs(30, 406).addBox(-12.0F, -20.0F, -68.0F, 24.0F, 9.0F, 10.0F, new CubeDeformation(0.043F)).texOffs(342, 406)
						.addBox(-6.0F, -20.0F, -75.0F, 12.0F, 7.0F, 7.0F, new CubeDeformation(0.024F)).texOffs(0, 224).addBox(-22.0F, -21.0F, -44.0F, 44.0F, 1.0F, 100.0F, new CubeDeformation(0.004F)).texOffs(0, 325)
						.addBox(21.0F, -26.0F, 10.0F, 1.0F, 5.0F, 46.0F, new CubeDeformation(0.035F)).texOffs(94, 325).addBox(-22.0F, -26.0F, 10.0F, 1.0F, 5.0F, 46.0F, new CubeDeformation(0.016F)).texOffs(388, 376)
						.addBox(21.0F, -26.0F, -40.0F, 1.0F, 5.0F, 20.0F, new CubeDeformation(0.047F)).texOffs(430, 376).addBox(-22.0F, -26.0F, -40.0F, 1.0F, 5.0F, 20.0F, new CubeDeformation(0.028F)).texOffs(188, 325)
						.addBox(-14.0F, -36.0F, -10.0F, 28.0F, 15.0F, 30.0F, new CubeDeformation(0.009F)).texOffs(472, 376).addBox(12.0F, -45.0F, -5.0F, 1.0F, 6.0F, 14.0F, new CubeDeformation(0.04F)).texOffs(0, 406)
						.addBox(-13.0F, -45.0F, -5.0F, 1.0F, 6.0F, 14.0F, new CubeDeformation(0.021F)).texOffs(172, 376).addBox(-2.0F, -70.0F, 6.0F, 4.0F, 22.0F, 4.0F, new CubeDeformation(0.002F)).texOffs(110, 426)
						.addBox(-8.0F, -58.0F, 7.0F, 16.0F, 2.0F, 2.0F, new CubeDeformation(0.033F)).texOffs(86, 426).addBox(-2.0F, -72.0F, 6.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.013F)).texOffs(304, 325)
						.addBox(6.0F, -46.0F, 18.0F, 8.0F, 25.0F, 8.0F, new CubeDeformation(0.044F)).texOffs(432, 406).addBox(6.0F, -48.0F, 18.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.025F)).texOffs(166, 406)
						.addBox(16.0F, -24.0F, 26.0F, 5.0F, 4.0F, 12.0F, new CubeDeformation(0.006F)).texOffs(200, 406).addBox(-21.0F, -24.0F, 26.0F, 5.0F, 4.0F, 12.0F, new CubeDeformation(0.037F)).texOffs(98, 406)
						.addBox(-10.0F, -26.0F, 28.0F, 20.0F, 5.0F, 14.0F, new CubeDeformation(0.018F)).texOffs(288, 224).addBox(-23.0F, -15.0F, -30.0F, 46.0F, 3.0F, 60.0F, new CubeDeformation(0.049F)).texOffs(146, 426)
						.addBox(16.0F, -23.0F, -46.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.03F)).texOffs(154, 426).addBox(-19.0F, -23.0F, -46.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.011F)).texOffs(162, 426)
						.addBox(18.0F, -18.0F, 58.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.042F)).texOffs(170, 426).addBox(-21.0F, -18.0F, 58.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.022F)).texOffs(84, 376)
						.addBox(-11.0F, -74.0F, 12.0F, 1.0F, 26.0F, 1.0F, new CubeDeformation(0.003F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition glass0 = hull.addOrReplaceChild("glass0", CubeListBuilder.create().texOffs(400, 325).addBox(-12.0F, -46.0F, -6.0F, 24.0F, 10.0F, 20.0F, new CubeDeformation(0.034F)).texOffs(0, 426)
				.addBox(-11.0F, -45.0F, -7.0F, 22.0F, 6.0F, 1.0F, new CubeDeformation(0.015F)).texOffs(188, 376).addBox(-13.0F, -48.0F, -8.0F, 26.0F, 2.0F, 24.0F, new CubeDeformation(0.046F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition radar0 = hull.addOrReplaceChild("radar0",
				CubeListBuilder.create().texOffs(46, 426).addBox(-9.0F, -5.0F, -1.0F, 18.0F, 5.0F, 2.0F, new CubeDeformation(0.027F)).texOffs(102, 426).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.008F)),
				PartPose.offset(0.0F, -62.0F, 8.0F));
		PartDefinition turret = hull.addOrReplaceChild("turret",
				CubeListBuilder.create().texOffs(0, 376).addBox(-11.0F, -10.0F, -10.0F, 22.0F, 10.0F, 20.0F, new CubeDeformation(0.039F)).texOffs(234, 406).addBox(-8.0F, -12.0F, -6.0F, 16.0F, 2.0F, 14.0F, new CubeDeformation(0.02F)).texOffs(88, 376)
						.addBox(-9.0F, -3.0F, -12.0F, 18.0F, 3.0F, 24.0F, new CubeDeformation(0.001F)).texOffs(464, 406).addBox(4.0F, -15.0F, 0.0F, 5.0F, 3.0F, 5.0F, new CubeDeformation(0.031F)).texOffs(178, 426)
						.addBox(4.0F, -14.0F, -1.0F, 5.0F, 2.0F, 1.0F, new CubeDeformation(0.012F)),
				PartPose.offset(0.0F, -21.0F, -34.0F));
		PartDefinition gun = turret.addOrReplaceChild(
				"gun", CubeListBuilder.create().texOffs(380, 406).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 7.0F, 6.0F, new CubeDeformation(0.043F)).texOffs(336, 325).addBox(-2.0F, -2.0F, -32.0F, 4.0F, 4.0F, 28.0F, new CubeDeformation(0.024F))
						.texOffs(408, 406).addBox(-3.0F, -3.0F, -38.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.005F)).texOffs(294, 406).addBox(5.0F, -1.0F, -16.0F, 2.0F, 2.0F, 14.0F, new CubeDeformation(0.036F)),
				PartPose.offset(0.0F, -5.0F, -10.0F));
		PartDefinition rudder = hull.addOrReplaceChild("rudder", CubeListBuilder.create().texOffs(326, 406).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 9.0F, 6.0F, new CubeDeformation(0.017F)), PartPose.offset(0.0F, -8.0F, 58.0F));
		return LayerDefinition.create(meshdefinition, 512, 448);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}