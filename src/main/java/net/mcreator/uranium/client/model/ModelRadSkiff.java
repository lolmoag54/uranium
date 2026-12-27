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
public class ModelRadSkiff extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_rad_skiff"), "main");
	public final ModelPart hull;
	public final ModelPart rudder;
	public final ModelPart prop0;
	public final ModelPart prop1;

	public ModelRadSkiff(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.rudder = this.hull.getChild("rudder");
		this.prop0 = this.hull.getChild("prop0");
		this.prop1 = this.hull.getChild("prop1");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hull = partdefinition.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(0, 0).addBox(-9.0F, -6.0F, -24.0F, 18.0F, 5.0F, 50.0F, new CubeDeformation(0.0F)).texOffs(136, 0).addBox(-12.0F, -12.0F, -22.0F, 24.0F, 6.0F, 48.0F, new CubeDeformation(0.031F)).texOffs(156, 55)
						.addBox(-9.0F, -12.0F, -32.0F, 18.0F, 6.0F, 10.0F, new CubeDeformation(0.012F)).texOffs(314, 55).addBox(-5.0F, -12.0F, -39.0F, 10.0F, 5.0F, 7.0F, new CubeDeformation(0.043F)).texOffs(88, 90)
						.addBox(-2.0F, -12.0F, -43.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.024F)).texOffs(190, 90).addBox(-12.0F, -13.0F, -22.0F, 24.0F, 1.0F, 4.0F, new CubeDeformation(0.004F)).texOffs(280, 0)
						.addBox(11.0F, -15.0F, -20.0F, 2.0F, 3.0F, 46.0F, new CubeDeformation(0.035F)).texOffs(376, 0).addBox(-13.0F, -15.0F, -20.0F, 2.0F, 3.0F, 46.0F, new CubeDeformation(0.016F)).texOffs(266, 55)
						.addBox(7.0F, -15.0F, -30.0F, 2.0F, 3.0F, 10.0F, new CubeDeformation(0.047F)).texOffs(290, 55).addBox(-9.0F, -15.0F, -30.0F, 2.0F, 3.0F, 10.0F, new CubeDeformation(0.028F)).texOffs(0, 55)
						.addBox(-10.0F, -13.0F, -8.0F, 20.0F, 1.0F, 34.0F, new CubeDeformation(0.009F)).texOffs(348, 55).addBox(-9.0F, -20.0F, -10.0F, 18.0F, 7.0F, 4.0F, new CubeDeformation(0.04F)).texOffs(140, 90)
						.addBox(-9.0F, -26.0F, -9.0F, 18.0F, 6.0F, 1.0F, new CubeDeformation(0.021F)).texOffs(246, 90).addBox(-3.0F, -20.0F, -6.0F, 6.0F, 2.0F, 3.0F, new CubeDeformation(0.002F)).texOffs(456, 55)
						.addBox(-9.0F, -15.0F, 0.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.033F)).texOffs(32, 90).addBox(-9.0F, -22.0F, 6.0F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.013F)).texOffs(0, 90)
						.addBox(1.0F, -15.0F, 0.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.044F)).texOffs(52, 90).addBox(1.0F, -22.0F, 6.0F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.025F)).texOffs(212, 55)
						.addBox(-9.0F, -18.0F, 14.0F, 18.0F, 5.0F, 9.0F, new CubeDeformation(0.006F)).texOffs(112, 55).addBox(3.0F, -20.0F, 24.0F, 5.0F, 13.0F, 6.0F, new CubeDeformation(0.037F)).texOffs(134, 55)
						.addBox(-8.0F, -20.0F, 24.0F, 5.0F, 13.0F, 6.0F, new CubeDeformation(0.018F)).texOffs(104, 90).addBox(4.0F, -22.0F, 24.0F, 3.0F, 2.0F, 6.0F, new CubeDeformation(0.049F)).texOffs(122, 90)
						.addBox(-7.0F, -22.0F, 24.0F, 3.0F, 2.0F, 6.0F, new CubeDeformation(0.03F)).texOffs(72, 90).addBox(5.0F, -7.0F, 26.0F, 1.0F, 6.0F, 3.0F, new CubeDeformation(0.011F)).texOffs(80, 90)
						.addBox(-6.0F, -7.0F, 26.0F, 1.0F, 6.0F, 3.0F, new CubeDeformation(0.042F)).texOffs(264, 90).addBox(8.0F, -13.0F, -30.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.022F)).texOffs(270, 90)
						.addBox(-10.0F, -13.0F, -30.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.003F)).texOffs(108, 55).addBox(-11.0F, -33.0F, 12.0F, 1.0F, 20.0F, 1.0F, new CubeDeformation(0.034F)).texOffs(392, 55)
						.addBox(-8.0F, -13.0F, -20.0F, 16.0F, 1.0F, 10.0F, new CubeDeformation(0.015F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition rudder = hull.addOrReplaceChild("rudder", CubeListBuilder.create().texOffs(444, 55).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 7.0F, 4.0F, new CubeDeformation(0.046F)), PartPose.offset(0.0F, -6.0F, 30.0F));
		PartDefinition prop0 = hull.addOrReplaceChild("prop0",
				CubeListBuilder.create().texOffs(178, 90).addBox(-1.0F, -3.0F, 0.0F, 2.0F, 6.0F, 1.0F, new CubeDeformation(0.027F)).texOffs(276, 90).addBox(-3.0F, -1.0F, 0.0F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.008F)),
				PartPose.offset(5.0F, -3.0F, 30.0F));
		PartDefinition prop1 = hull.addOrReplaceChild("prop1",
				CubeListBuilder.create().texOffs(184, 90).addBox(-1.0F, -3.0F, 0.0F, 2.0F, 6.0F, 1.0F, new CubeDeformation(0.039F)).texOffs(290, 90).addBox(-3.0F, -1.0F, 0.0F, 6.0F, 2.0F, 1.0F, new CubeDeformation(0.02F)),
				PartPose.offset(-5.0F, -3.0F, 30.0F));
		return LayerDefinition.create(meshdefinition, 512, 128);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}