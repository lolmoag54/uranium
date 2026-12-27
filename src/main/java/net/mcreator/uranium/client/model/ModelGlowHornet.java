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
public class ModelGlowHornet extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_glow_hornet"), "main");
	public final ModelPart hull;
	public final ModelPart rotor0;
	public final ModelPart tail0;

	public ModelGlowHornet(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.rotor0 = this.hull.getChild("rotor0");
		this.tail0 = this.hull.getChild("tail0");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hull = partdefinition.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(376, 0).addBox(-9.0F, -24.0F, -22.0F, 18.0F, 16.0F, 26.0F, new CubeDeformation(0.0F)).texOffs(192, 93).addBox(-8.0F, -26.0F, -18.0F, 16.0F, 2.0F, 20.0F, new CubeDeformation(0.031F)).texOffs(284, 93)
						.addBox(-7.0F, -22.0F, -30.0F, 14.0F, 12.0F, 8.0F, new CubeDeformation(0.012F)).texOffs(452, 93).addBox(-8.0F, -23.0F, -24.0F, 16.0F, 12.0F, 3.0F, new CubeDeformation(0.043F)).texOffs(132, 93)
						.addBox(9.0F, -22.0F, -18.0F, 1.0F, 9.0F, 14.0F, new CubeDeformation(0.024F)).texOffs(162, 93).addBox(-10.0F, -22.0F, -18.0F, 1.0F, 9.0F, 14.0F, new CubeDeformation(0.004F)).texOffs(0, 133)
						.addBox(-7.0F, -10.0F, -28.0F, 14.0F, 3.0F, 8.0F, new CubeDeformation(0.035F)).texOffs(80, 93).addBox(-7.0F, -23.0F, 4.0F, 14.0F, 12.0F, 12.0F, new CubeDeformation(0.016F)).texOffs(372, 93)
						.addBox(-5.0F, -21.0F, 16.0F, 10.0F, 8.0F, 10.0F, new CubeDeformation(0.047F)).texOffs(0, 93).addBox(-3.0F, -20.0F, 26.0F, 6.0F, 6.0F, 34.0F, new CubeDeformation(0.028F)).texOffs(264, 93)
						.addBox(-1.0F, -32.0F, 54.0F, 2.0F, 14.0F, 8.0F, new CubeDeformation(0.009F)).texOffs(264, 133).addBox(-12.0F, -18.0F, 48.0F, 24.0F, 1.0F, 6.0F, new CubeDeformation(0.04F)).texOffs(88, 133)
						.addBox(-2.0F, -32.0F, -6.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.021F)).texOffs(412, 93).addBox(-4.0F, -28.0F, 0.0F, 8.0F, 4.0F, 12.0F, new CubeDeformation(0.002F)).texOffs(192, 0)
						.addBox(10.0F, -2.0F, -26.0F, 2.0F, 2.0F, 44.0F, new CubeDeformation(0.033F)).texOffs(284, 0).addBox(-12.0F, -2.0F, -26.0F, 2.0F, 2.0F, 44.0F, new CubeDeformation(0.013F)).texOffs(104, 133)
						.addBox(8.0F, -9.0F, -16.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.044F)).texOffs(112, 133).addBox(-10.0F, -9.0F, -16.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.025F)).texOffs(120, 133)
						.addBox(8.0F, -9.0F, 6.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.006F)).texOffs(128, 133).addBox(-10.0F, -9.0F, 6.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.037F)).texOffs(208, 144)
						.addBox(6.0F, -9.0F, -30.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.018F)).texOffs(214, 144).addBox(-8.0F, -9.0F, -30.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.049F)).texOffs(136, 133)
						.addBox(-8.0F, -13.0F, -16.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.03F)).texOffs(200, 133).addBox(-8.0F, -20.0F, -10.0F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.011F)).texOffs(168, 133)
						.addBox(0.0F, -13.0F, -16.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.042F)).texOffs(220, 133).addBox(0.0F, -20.0F, -10.0F, 8.0F, 7.0F, 2.0F, new CubeDeformation(0.022F)).texOffs(192, 144)
						.addBox(-1.0F, -33.0F, 60.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.003F)).texOffs(44, 133).addBox(-7.0F, -16.0F, 5.0F, 14.0F, 3.0F, 8.0F, new CubeDeformation(0.034F)).texOffs(220, 144)
						.addBox(0.0F, -10.0F, 20.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.015F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition rotor0 = hull.addOrReplaceChild("rotor0", CubeListBuilder.create().texOffs(240, 133).addBox(-3.0F, -2.0F, -3.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.046F)).texOffs(0, 144)
				.addBox(-46.0F, -1.0F, -2.0F, 92.0F, 1.0F, 4.0F, new CubeDeformation(0.027F)).texOffs(0, 0).addBox(-2.0F, -1.0F, -46.0F, 4.0F, 1.0F, 92.0F, new CubeDeformation(0.008F)), PartPose.offset(0.0F, -33.0F, -4.0F));
		PartDefinition tail0 = hull.addOrReplaceChild("tail0", CubeListBuilder.create().texOffs(328, 93).addBox(0.0F, -9.0F, -1.0F, 1.0F, 18.0F, 2.0F, new CubeDeformation(0.039F)).texOffs(334, 93)
				.addBox(0.0F, -1.0F, -9.0F, 1.0F, 2.0F, 18.0F, new CubeDeformation(0.02F)).texOffs(200, 144).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.001F)), PartPose.offset(2.0F, -27.0F, 58.0F));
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