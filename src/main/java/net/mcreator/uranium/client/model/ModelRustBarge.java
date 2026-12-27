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
public class ModelRustBarge extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_rust_barge"), "main");
	public final ModelPart hull;
	public final ModelPart glass0;
	public final ModelPart rudder;

	public ModelRustBarge(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.glass0 = this.hull.getChild("glass0");
		this.rudder = this.hull.getChild("rudder");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hull = partdefinition.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(0, 227).addBox(-22.0F, -9.0F, -50.0F, 44.0F, 7.0F, 104.0F, new CubeDeformation(0.0F)).texOffs(0, 0).addBox(-25.0F, -15.0F, -52.0F, 50.0F, 6.0F, 108.0F, new CubeDeformation(0.031F)).texOffs(0, 338)
						.addBox(-23.0F, -16.0F, -48.0F, 46.0F, 1.0F, 100.0F, new CubeDeformation(0.012F)).texOffs(0, 114).addBox(23.0F, -20.0F, -52.0F, 2.0F, 5.0F, 108.0F, new CubeDeformation(0.043F)).texOffs(220, 114)
						.addBox(-25.0F, -20.0F, -52.0F, 2.0F, 5.0F, 108.0F, new CubeDeformation(0.024F)).texOffs(166, 475).addBox(-25.0F, -20.0F, -54.0F, 50.0F, 5.0F, 2.0F, new CubeDeformation(0.004F)).texOffs(270, 475)
						.addBox(-25.0F, -20.0F, 56.0F, 50.0F, 5.0F, 2.0F, new CubeDeformation(0.035F)).texOffs(0, 475).addBox(-20.0F, -12.0F, -56.0F, 40.0F, 5.0F, 4.0F, new CubeDeformation(0.016F)).texOffs(292, 338)
						.addBox(-13.0F, -36.0F, 24.0F, 26.0F, 20.0F, 20.0F, new CubeDeformation(0.047F)).texOffs(88, 475).addBox(-12.0F, -34.0F, 23.0F, 24.0F, 8.0F, 1.0F, new CubeDeformation(0.028F)).texOffs(188, 439)
						.addBox(13.0F, -34.0F, 26.0F, 1.0F, 8.0F, 12.0F, new CubeDeformation(0.009F)).texOffs(214, 439).addBox(-14.0F, -34.0F, 26.0F, 1.0F, 8.0F, 12.0F, new CubeDeformation(0.04F)).texOffs(308, 439)
						.addBox(6.0F, -50.0F, 38.0F, 5.0F, 12.0F, 5.0F, new CubeDeformation(0.021F)).texOffs(138, 475).addBox(5.0F, -52.0F, 37.0F, 7.0F, 2.0F, 7.0F, new CubeDeformation(0.002F)).texOffs(384, 338)
						.addBox(-18.0F, -30.0F, -44.0F, 16.0F, 14.0F, 24.0F, new CubeDeformation(0.033F)).texOffs(0, 439).addBox(2.0F, -28.0F, -44.0F, 16.0F, 12.0F, 24.0F, new CubeDeformation(0.013F)).texOffs(240, 439)
						.addBox(-16.0F, -24.0F, -14.0F, 12.0F, 8.0F, 12.0F, new CubeDeformation(0.044F)).texOffs(328, 439).addBox(-24.0F, -13.0F, -40.0F, 48.0F, 2.0F, 8.0F, new CubeDeformation(0.025F)).texOffs(390, 475)
						.addBox(20.0F, -23.0F, -53.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.006F)).texOffs(400, 475).addBox(-23.0F, -23.0F, -53.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.037F)).texOffs(374, 475)
						.addBox(-2.0F, -46.0F, 29.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.018F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition glass0 = hull.addOrReplaceChild("glass0",
				CubeListBuilder.create().texOffs(80, 439).addBox(-15.0F, -38.0F, 22.0F, 30.0F, 2.0F, 24.0F, new CubeDeformation(0.049F)).texOffs(440, 439).addBox(-1.0F, -44.0F, 30.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.03F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition rudder = hull.addOrReplaceChild("rudder", CubeListBuilder.create().texOffs(288, 439).addBox(-1.0F, -4.0F, 0.0F, 2.0F, 12.0F, 8.0F, new CubeDeformation(0.011F)), PartPose.offset(0.0F, -6.0F, 58.0F));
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