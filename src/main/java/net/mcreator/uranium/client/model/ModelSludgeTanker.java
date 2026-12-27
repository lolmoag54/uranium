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
public class ModelSludgeTanker extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_sludge_tanker"), "main");
	public final ModelPart hull;
	public final ModelPart glass0;
	public final ModelPart steer0;
	public final ModelPart steer0b;
	public final ModelPart steer1;
	public final ModelPart steer1b;
	public final ModelPart wheel0;
	public final ModelPart wheel0b;
	public final ModelPart wheel1;
	public final ModelPart wheel1b;
	public final ModelPart wheel2;
	public final ModelPart wheel2b;
	public final ModelPart wheel3;
	public final ModelPart wheel3b;

	public ModelSludgeTanker(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.glass0 = this.hull.getChild("glass0");
		this.steer0 = this.hull.getChild("steer0");
		this.steer0b = this.steer0.getChild("steer0b");
		this.steer1 = this.hull.getChild("steer1");
		this.steer1b = this.steer1.getChild("steer1b");
		this.wheel0 = this.hull.getChild("wheel0");
		this.wheel0b = this.wheel0.getChild("wheel0b");
		this.wheel1 = this.hull.getChild("wheel1");
		this.wheel1b = this.wheel1.getChild("wheel1b");
		this.wheel2 = this.hull.getChild("wheel2");
		this.wheel2b = this.wheel2.getChild("wheel2b");
		this.wheel3 = this.hull.getChild("wheel3");
		this.wheel3b = this.wheel3.getChild("wheel3b");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hull = partdefinition.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(0, 0).addBox(-12.0F, -14.0F, -46.0F, 24.0F, 4.0F, 94.0F, new CubeDeformation(0.0F)).texOffs(0, 184).addBox(-15.0F, -31.0F, -46.0F, 30.0F, 17.0F, 20.0F, new CubeDeformation(0.031F)).texOffs(36, 269)
						.addBox(13.0F, -40.0F, -42.0F, 1.0F, 8.0F, 11.0F, new CubeDeformation(0.012F)).texOffs(0, 290).addBox(-11.0F, -27.0F, -47.0F, 22.0F, 10.0F, 1.0F, new CubeDeformation(0.043F)).texOffs(286, 290)
						.addBox(11.0F, -25.0F, -48.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.024F)).texOffs(298, 290).addBox(-15.0F, -25.0F, -48.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.004F)).texOffs(168, 290)
						.addBox(-15.0F, -15.0F, -49.0F, 30.0F, 5.0F, 3.0F, new CubeDeformation(0.035F)).texOffs(192, 269).addBox(-14.0F, -44.0F, -43.0F, 28.0F, 2.0F, 15.0F, new CubeDeformation(0.016F)).texOffs(310, 290)
						.addBox(4.0F, -46.0F, -42.0F, 4.0F, 2.0F, 3.0F, new CubeDeformation(0.047F)).texOffs(324, 290).addBox(-8.0F, -46.0F, -42.0F, 4.0F, 2.0F, 3.0F, new CubeDeformation(0.028F)).texOffs(0, 98)
						.addBox(-12.0F, -36.0F, -20.0F, 24.0F, 22.0F, 64.0F, new CubeDeformation(0.009F)).texOffs(176, 98).addBox(-15.0F, -33.0F, -20.0F, 30.0F, 16.0F, 64.0F, new CubeDeformation(0.04F)).texOffs(236, 0)
						.addBox(-9.0F, -38.0F, -20.0F, 18.0F, 26.0F, 64.0F, new CubeDeformation(0.021F)).texOffs(60, 269).addBox(-13.0F, -34.0F, -21.0F, 26.0F, 18.0F, 1.0F, new CubeDeformation(0.002F)).texOffs(114, 269)
						.addBox(-13.0F, -34.0F, 44.0F, 26.0F, 18.0F, 1.0F, new CubeDeformation(0.033F)).texOffs(188, 245).addBox(-16.0F, -35.0F, -14.0F, 32.0F, 20.0F, 2.0F, new CubeDeformation(0.013F)).texOffs(256, 245)
						.addBox(-16.0F, -35.0F, 4.0F, 32.0F, 20.0F, 2.0F, new CubeDeformation(0.044F)).texOffs(324, 245).addBox(-16.0F, -35.0F, 22.0F, 32.0F, 20.0F, 2.0F, new CubeDeformation(0.025F)).texOffs(392, 245)
						.addBox(-16.0F, -35.0F, 38.0F, 32.0F, 20.0F, 2.0F, new CubeDeformation(0.006F)).texOffs(46, 290).addBox(-5.0F, -40.0F, -12.0F, 10.0F, 2.0F, 8.0F, new CubeDeformation(0.037F)).texOffs(82, 290)
						.addBox(-5.0F, -40.0F, 14.0F, 10.0F, 2.0F, 8.0F, new CubeDeformation(0.018F)).texOffs(364, 98).addBox(-4.0F, -39.0F, -20.0F, 8.0F, 1.0F, 64.0F, new CubeDeformation(0.049F)).texOffs(124, 184)
						.addBox(-15.0F, -28.0F, -6.0F, 30.0F, 7.0F, 24.0F, new CubeDeformation(0.03F)).texOffs(474, 269).addBox(-6.0F, -25.0F, 45.0F, 12.0F, 8.0F, 4.0F, new CubeDeformation(0.011F)).texOffs(258, 290)
						.addBox(-4.0F, -22.0F, 49.0F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.042F)).texOffs(272, 290).addBox(1.0F, -22.0F, 49.0F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.022F)).texOffs(460, 245)
						.addBox(13.0F, -16.0F, -18.0F, 4.0F, 7.0F, 14.0F, new CubeDeformation(0.003F)).texOffs(0, 269).addBox(-17.0F, -16.0F, -18.0F, 4.0F, 7.0F, 14.0F, new CubeDeformation(0.034F)).texOffs(100, 184)
						.addBox(-15.0F, -48.0F, -25.0F, 3.0F, 34.0F, 3.0F, new CubeDeformation(0.015F)).texOffs(112, 184).addBox(12.0F, -48.0F, -25.0F, 3.0F, 34.0F, 3.0F, new CubeDeformation(0.046F)).texOffs(338, 290)
						.addBox(11.0F, -14.0F, 47.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.027F)).texOffs(346, 290).addBox(-14.0F, -14.0F, 47.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.008F)).texOffs(470, 269)
						.addBox(13.0F, -58.0F, -30.0F, 1.0F, 14.0F, 1.0F, new CubeDeformation(0.039F)).texOffs(234, 290).addBox(14.0F, -40.0F, -45.0F, 5.0F, 7.0F, 1.0F, new CubeDeformation(0.02F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition glass0 = hull.addOrReplaceChild("glass0",
				CubeListBuilder.create().texOffs(232, 184).addBox(-13.0F, -42.0F, -44.0F, 26.0F, 11.0F, 17.0F, new CubeDeformation(0.001F)).texOffs(118, 290).addBox(-12.0F, -41.0F, -45.0F, 24.0F, 9.0F, 1.0F, new CubeDeformation(0.031F))
						.texOffs(168, 269).addBox(-14.0F, -40.0F, -42.0F, 1.0F, 8.0F, 11.0F, new CubeDeformation(0.012F)).texOffs(246, 290).addBox(-19.0F, -40.0F, -45.0F, 5.0F, 7.0F, 1.0F, new CubeDeformation(0.043F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition steer0 = hull.addOrReplaceChild("steer0", CubeListBuilder.create().texOffs(318, 184).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.024F)).texOffs(346, 184)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.005F)).texOffs(278, 269).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.036F)), PartPose.offset(15.0F, -8.0F, -35.0F));
		PartDefinition steer0b = steer0.addOrReplaceChild("steer0b",
				CubeListBuilder.create().texOffs(390, 184).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.017F)).texOffs(418, 184).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.048F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition steer1 = hull.addOrReplaceChild("steer1", CubeListBuilder.create().texOffs(462, 184).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.029F)).texOffs(0, 221)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.01F)).texOffs(310, 269).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.04F)), PartPose.offset(-15.0F, -8.0F, -35.0F));
		PartDefinition steer1b = steer1.addOrReplaceChild("steer1b",
				CubeListBuilder.create().texOffs(44, 221).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.021F)).texOffs(72, 221).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.002F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel0 = hull.addOrReplaceChild("wheel0", CubeListBuilder.create().texOffs(116, 221).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.033F)).texOffs(144, 221)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.014F)).texOffs(342, 269).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.045F)), PartPose.offset(15.0F, -8.0F, 14.0F));
		PartDefinition wheel0b = wheel0.addOrReplaceChild("wheel0b",
				CubeListBuilder.create().texOffs(188, 221).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.026F)).texOffs(216, 221).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.007F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel1 = hull.addOrReplaceChild("wheel1", CubeListBuilder.create().texOffs(260, 221).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.038F)).texOffs(288, 221)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.019F)).texOffs(374, 269).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.05F)), PartPose.offset(-15.0F, -8.0F, 14.0F));
		PartDefinition wheel1b = wheel1.addOrReplaceChild("wheel1b",
				CubeListBuilder.create().texOffs(332, 221).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.03F)).texOffs(360, 221).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.011F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel2 = hull.addOrReplaceChild("wheel2", CubeListBuilder.create().texOffs(404, 221).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.042F)).texOffs(432, 221)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.023F)).texOffs(406, 269).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.004F)), PartPose.offset(15.0F, -8.0F, 33.0F));
		PartDefinition wheel2b = wheel2.addOrReplaceChild("wheel2b",
				CubeListBuilder.create().texOffs(476, 221).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.035F)).texOffs(0, 245).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.016F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel3 = hull.addOrReplaceChild("wheel3", CubeListBuilder.create().texOffs(44, 245).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.047F)).texOffs(72, 245)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.028F)).texOffs(438, 269).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.009F)), PartPose.offset(-15.0F, -8.0F, 33.0F));
		PartDefinition wheel3b = wheel3.addOrReplaceChild("wheel3b",
				CubeListBuilder.create().texOffs(116, 245).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.039F)).texOffs(144, 245).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.02F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 512, 320);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}