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
public class ModelCoolantCutter extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_coolant_cutter"), "main");
	public final ModelPart hull;
	public final ModelPart turret;
	public final ModelPart glass0;
	public final ModelPart gun;
	public final ModelPart rudder;

	public ModelCoolantCutter(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.turret = this.hull.getChild("turret");
		this.glass0 = this.turret.getChild("glass0");
		this.gun = this.turret.getChild("gun");
		this.rudder = this.hull.getChild("rudder");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hull = partdefinition.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -9.0F, -30.0F, 24.0F, 7.0F, 66.0F, new CubeDeformation(0.0F)).texOffs(180, 0).addBox(-15.0F, -16.0F, -26.0F, 30.0F, 7.0F, 62.0F, new CubeDeformation(0.031F)).texOffs(160, 136)
						.addBox(-11.0F, -16.0F, -36.0F, 22.0F, 9.0F, 10.0F, new CubeDeformation(0.012F)).texOffs(368, 136).addBox(-7.0F, -16.0F, -43.0F, 14.0F, 7.0F, 7.0F, new CubeDeformation(0.043F)).texOffs(460, 136)
						.addBox(-3.0F, -16.0F, -48.0F, 6.0F, 5.0F, 5.0F, new CubeDeformation(0.024F)).texOffs(120, 73).addBox(-14.0F, -17.0F, -26.0F, 28.0F, 1.0F, 60.0F, new CubeDeformation(0.004F)).texOffs(364, 0)
						.addBox(14.0F, -21.0F, -24.0F, 2.0F, 5.0F, 58.0F, new CubeDeformation(0.035F)).texOffs(0, 73).addBox(-16.0F, -21.0F, -24.0F, 2.0F, 5.0F, 58.0F, new CubeDeformation(0.016F)).texOffs(280, 136)
						.addBox(9.0F, -21.0F, -36.0F, 2.0F, 5.0F, 12.0F, new CubeDeformation(0.047F)).texOffs(308, 136).addBox(-11.0F, -21.0F, -36.0F, 2.0F, 5.0F, 12.0F, new CubeDeformation(0.028F)).texOffs(296, 73)
						.addBox(-16.0F, -10.0F, -25.0F, 32.0F, 1.0F, 60.0F, new CubeDeformation(0.009F)).texOffs(224, 136).addBox(-9.0F, -29.0F, -9.0F, 18.0F, 12.0F, 6.0F, new CubeDeformation(0.04F)).texOffs(114, 161)
						.addBox(-8.0F, -28.0F, -10.0F, 16.0F, 7.0F, 1.0F, new CubeDeformation(0.021F)).texOffs(0, 136).addBox(-10.0F, -35.0F, -8.0F, 20.0F, 1.0F, 24.0F, new CubeDeformation(0.002F)).texOffs(272, 136)
						.addBox(9.0F, -34.0F, 13.0F, 1.0F, 17.0F, 1.0F, new CubeDeformation(0.033F)).texOffs(276, 136).addBox(-10.0F, -34.0F, 13.0F, 1.0F, 17.0F, 1.0F, new CubeDeformation(0.013F)).texOffs(148, 161)
						.addBox(9.0F, -34.0F, -8.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.044F)).texOffs(152, 161).addBox(-10.0F, -34.0F, -8.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.025F)).texOffs(0, 161)
						.addBox(3.0F, -19.0F, 14.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.006F)).texOffs(32, 161).addBox(-11.0F, -19.0F, 14.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.037F)).texOffs(80, 161)
						.addBox(-5.0F, -19.0F, 26.0F, 10.0F, 2.0F, 7.0F, new CubeDeformation(0.018F)).texOffs(120, 136).addBox(-7.0F, -22.0F, 36.0F, 14.0F, 14.0F, 6.0F, new CubeDeformation(0.049F)).texOffs(88, 136)
						.addBox(3.0F, -20.0F, 38.0F, 3.0F, 16.0F, 5.0F, new CubeDeformation(0.03F)).texOffs(104, 136).addBox(-6.0F, -20.0F, 38.0F, 3.0F, 16.0F, 5.0F, new CubeDeformation(0.011F)).texOffs(452, 136)
						.addBox(-1.0F, -45.0F, 2.0F, 2.0F, 10.0F, 2.0F, new CubeDeformation(0.042F)).texOffs(198, 161).addBox(-2.0F, -47.0F, 1.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.022F)).texOffs(214, 161)
						.addBox(12.0F, -20.0F, -27.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.003F)).texOffs(220, 161).addBox(-14.0F, -20.0F, -27.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.034F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition turret = hull.addOrReplaceChild("turret", CubeListBuilder.create().texOffs(64, 161).addBox(-2.0F, -6.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.015F)), PartPose.offset(0.0F, -17.0F, -26.0F));
		PartDefinition glass0 = turret.addOrReplaceChild("glass0", CubeListBuilder.create().texOffs(156, 161).addBox(-6.0F, -11.0F, -4.0F, 12.0F, 5.0F, 2.0F, new CubeDeformation(0.046F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition gun = turret.addOrReplaceChild("gun", CubeListBuilder.create().texOffs(410, 136).addBox(-2.0F, -2.0F, -6.0F, 4.0F, 4.0F, 10.0F, new CubeDeformation(0.027F)).texOffs(336, 136)
				.addBox(-1.0F, -1.0F, -20.0F, 2.0F, 2.0F, 14.0F, new CubeDeformation(0.008F)).texOffs(184, 161).addBox(2.0F, -1.0F, -3.0F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.039F)), PartPose.offset(0.0F, -8.0F, 0.0F));
		PartDefinition rudder = hull.addOrReplaceChild("rudder", CubeListBuilder.create().texOffs(438, 136).addBox(-1.0F, -2.0F, 0.0F, 2.0F, 8.0F, 5.0F, new CubeDeformation(0.02F)), PartPose.offset(0.0F, -6.0F, 42.0F));
		return LayerDefinition.create(meshdefinition, 512, 192);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}