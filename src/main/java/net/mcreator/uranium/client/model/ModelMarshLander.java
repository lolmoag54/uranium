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
public class ModelMarshLander extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_marsh_lander"), "main");
	public final ModelPart hull;
	public final ModelPart glass0;
	public final ModelPart ramp0;
	public final ModelPart rudder;

	public ModelMarshLander(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.glass0 = this.hull.getChild("glass0");
		this.ramp0 = this.hull.getChild("ramp0");
		this.rudder = this.hull.getChild("rudder");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hull = partdefinition.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(0, 119).addBox(-22.0F, -7.0F, -52.0F, 44.0F, 6.0F, 108.0F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(-25.0F, -14.0F, -54.0F, 50.0F, 7.0F, 112.0F, new CubeDeformation(0.031F)).texOffs(176, 328)
						.addBox(-22.0F, -15.0F, -52.0F, 44.0F, 1.0F, 78.0F, new CubeDeformation(0.012F)).texOffs(304, 119).addBox(22.0F, -27.0F, -54.0F, 4.0F, 13.0F, 82.0F, new CubeDeformation(0.043F)).texOffs(0, 233)
						.addBox(-26.0F, -27.0F, -54.0F, 4.0F, 13.0F, 82.0F, new CubeDeformation(0.024F)).texOffs(172, 233).addBox(21.0F, -28.0F, -54.0F, 6.0F, 1.0F, 82.0F, new CubeDeformation(0.004F)).texOffs(0, 328)
						.addBox(-27.0F, -28.0F, -54.0F, 6.0F, 1.0F, 82.0F, new CubeDeformation(0.035F)).texOffs(0, 411).addBox(-25.0F, -27.0F, 28.0F, 50.0F, 13.0F, 30.0F, new CubeDeformation(0.016F)).texOffs(412, 411)
						.addBox(12.0F, -42.0F, 34.0F, 1.0F, 8.0F, 12.0F, new CubeDeformation(0.047F)).texOffs(438, 411).addBox(-13.0F, -42.0F, 34.0F, 1.0F, 8.0F, 12.0F, new CubeDeformation(0.028F)).texOffs(464, 411)
						.addBox(-2.0F, -62.0F, 40.0F, 4.0F, 16.0F, 4.0F, new CubeDeformation(0.009F)).texOffs(46, 474).addBox(-3.0F, -64.0F, 39.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.04F)).texOffs(388, 454)
						.addBox(14.0F, -34.0F, 44.0F, 5.0F, 7.0F, 8.0F, new CubeDeformation(0.021F)).texOffs(414, 454).addBox(-19.0F, -34.0F, 44.0F, 5.0F, 7.0F, 8.0F, new CubeDeformation(0.002F)).texOffs(88, 454)
						.addBox(18.0F, -19.0F, -40.0F, 4.0F, 4.0F, 12.0F, new CubeDeformation(0.033F)).texOffs(120, 454).addBox(-22.0F, -19.0F, -40.0F, 4.0F, 4.0F, 12.0F, new CubeDeformation(0.013F)).texOffs(152, 454)
						.addBox(18.0F, -19.0F, -24.0F, 4.0F, 4.0F, 12.0F, new CubeDeformation(0.044F)).texOffs(184, 454).addBox(-22.0F, -19.0F, -24.0F, 4.0F, 4.0F, 12.0F, new CubeDeformation(0.025F)).texOffs(216, 454)
						.addBox(18.0F, -19.0F, -8.0F, 4.0F, 4.0F, 12.0F, new CubeDeformation(0.006F)).texOffs(248, 454).addBox(-22.0F, -19.0F, -8.0F, 4.0F, 4.0F, 12.0F, new CubeDeformation(0.037F)).texOffs(280, 454)
						.addBox(18.0F, -19.0F, 8.0F, 4.0F, 4.0F, 12.0F, new CubeDeformation(0.018F)).texOffs(312, 454).addBox(-22.0F, -19.0F, 8.0F, 4.0F, 4.0F, 12.0F, new CubeDeformation(0.049F)).texOffs(344, 411)
						.addBox(26.0F, -20.0F, -40.0F, 1.0F, 5.0F, 16.0F, new CubeDeformation(0.03F)).texOffs(378, 411).addBox(-27.0F, -20.0F, -40.0F, 1.0F, 5.0F, 16.0F, new CubeDeformation(0.011F)).texOffs(344, 454)
						.addBox(26.0F, -24.0F, 0.0F, 3.0F, 8.0F, 8.0F, new CubeDeformation(0.042F)).texOffs(366, 454).addBox(-29.0F, -24.0F, 0.0F, 3.0F, 8.0F, 8.0F, new CubeDeformation(0.022F)).texOffs(70, 474)
						.addBox(20.0F, -30.0F, -56.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.003F)).texOffs(84, 474).addBox(-24.0F, -30.0F, -56.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.034F)).texOffs(98, 474)
						.addBox(18.0F, -20.0F, 58.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.015F)).texOffs(108, 474).addBox(-22.0F, -20.0F, 58.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.046F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition glass0 = hull.addOrReplaceChild("glass0", CubeListBuilder.create().texOffs(160, 411).addBox(-12.0F, -44.0F, 32.0F, 24.0F, 17.0F, 18.0F, new CubeDeformation(0.027F)).texOffs(0, 474)
				.addBox(-11.0F, -42.0F, 31.0F, 22.0F, 8.0F, 1.0F, new CubeDeformation(0.008F)).texOffs(244, 411).addBox(-14.0F, -46.0F, 30.0F, 28.0F, 2.0F, 22.0F, new CubeDeformation(0.039F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition ramp0 = hull.addOrReplaceChild(
				"ramp0", CubeListBuilder.create().texOffs(0, 454).addBox(-21.0F, -18.0F, -2.0F, 42.0F, 18.0F, 2.0F, new CubeDeformation(0.02F)).texOffs(200, 474).addBox(-18.0F, -16.0F, -3.0F, 36.0F, 2.0F, 1.0F, new CubeDeformation(0.001F))
						.texOffs(274, 474).addBox(-18.0F, -9.0F, -3.0F, 36.0F, 2.0F, 1.0F, new CubeDeformation(0.031F)).texOffs(118, 474).addBox(-20.0F, -5.0F, -3.0F, 40.0F, 3.0F, 1.0F, new CubeDeformation(0.012F)),
				PartPose.offset(0.0F, -12.0F, -54.0F));
		PartDefinition rudder = hull.addOrReplaceChild("rudder",
				CubeListBuilder.create().texOffs(440, 454).addBox(-12.0F, -2.0F, 0.0F, 2.0F, 8.0F, 6.0F, new CubeDeformation(0.043F)).texOffs(456, 454).addBox(10.0F, -2.0F, 0.0F, 2.0F, 8.0F, 6.0F, new CubeDeformation(0.024F)),
				PartPose.offset(0.0F, -6.0F, 58.0F));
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