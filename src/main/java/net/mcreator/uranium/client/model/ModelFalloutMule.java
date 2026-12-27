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
public class ModelFalloutMule extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_fallout_mule"), "main");
	public final ModelPart hull;
	public final ModelPart rudder;
	public final ModelPart prop0;
	public final ModelPart prop1;
	public final ModelPart wheel0;
	public final ModelPart wheel0b;
	public final ModelPart wheel1;
	public final ModelPart wheel1b;
	public final ModelPart wheel2;
	public final ModelPart wheel2b;

	public ModelFalloutMule(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.rudder = this.hull.getChild("rudder");
		this.prop0 = this.hull.getChild("prop0");
		this.prop1 = this.hull.getChild("prop1");
		this.wheel0 = this.hull.getChild("wheel0");
		this.wheel0b = this.wheel0.getChild("wheel0b");
		this.wheel1 = this.hull.getChild("wheel1");
		this.wheel1b = this.wheel1.getChild("wheel1b");
		this.wheel2 = this.hull.getChild("wheel2");
		this.wheel2b = this.wheel2.getChild("wheel2b");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hull = partdefinition.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(0, 0).addBox(-13.0F, -36.0F, -44.0F, 26.0F, 24.0F, 62.0F, new CubeDeformation(0.0F)).texOffs(0, 86).addBox(-11.0F, -34.0F, 18.0F, 22.0F, 19.0F, 22.0F, new CubeDeformation(0.031F)).texOffs(256, 86)
						.addBox(-7.0F, -33.0F, 40.0F, 14.0F, 12.0F, 18.0F, new CubeDeformation(0.012F)).texOffs(320, 86).addBox(-10.0F, -33.0F, -54.0F, 20.0F, 18.0F, 10.0F, new CubeDeformation(0.043F)).texOffs(144, 175)
						.addBox(-11.0F, -35.0F, -48.0F, 22.0F, 8.0F, 4.0F, new CubeDeformation(0.024F)).texOffs(348, 0).addBox(13.0F, -32.0F, -38.0F, 1.0F, 5.0F, 40.0F, new CubeDeformation(0.004F)).texOffs(430, 0)
						.addBox(-14.0F, -32.0F, -38.0F, 1.0F, 5.0F, 40.0F, new CubeDeformation(0.035F)).texOffs(176, 0).addBox(-13.0F, -20.0F, -40.0F, 26.0F, 2.0F, 60.0F, new CubeDeformation(0.016F)).texOffs(0, 127)
						.addBox(-72.0F, -39.0F, -22.0F, 36.0F, 3.0F, 22.0F, new CubeDeformation(0.047F)).texOffs(116, 127).addBox(-36.0F, -39.0F, -22.0F, 36.0F, 3.0F, 22.0F, new CubeDeformation(0.028F)).texOffs(232, 127)
						.addBox(0.0F, -39.0F, -22.0F, 36.0F, 3.0F, 22.0F, new CubeDeformation(0.009F)).texOffs(348, 127).addBox(36.0F, -39.0F, -22.0F, 36.0F, 3.0F, 22.0F, new CubeDeformation(0.04F)).texOffs(100, 86)
						.addBox(24.0F, -38.0F, -34.0F, 11.0F, 10.0F, 22.0F, new CubeDeformation(0.021F)).texOffs(166, 86).addBox(-35.0F, -38.0F, -34.0F, 11.0F, 10.0F, 22.0F, new CubeDeformation(0.002F)).texOffs(342, 175)
						.addBox(26.0F, -36.0F, -35.0F, 7.0F, 7.0F, 1.0F, new CubeDeformation(0.033F)).texOffs(358, 175).addBox(-33.0F, -36.0F, -35.0F, 7.0F, 7.0F, 1.0F, new CubeDeformation(0.013F)).texOffs(0, 152)
						.addBox(60.0F, -40.0F, -22.0F, 10.0F, 1.0F, 22.0F, new CubeDeformation(0.044F)).texOffs(64, 152).addBox(-70.0F, -40.0F, -22.0F, 10.0F, 1.0F, 22.0F, new CubeDeformation(0.025F)).texOffs(0, 175)
						.addBox(-30.0F, -31.0F, 46.0F, 60.0F, 2.0F, 12.0F, new CubeDeformation(0.006F)).texOffs(232, 86).addBox(-1.0F, -54.0F, 42.0F, 2.0F, 22.0F, 10.0F, new CubeDeformation(0.037F)).texOffs(128, 152)
						.addBox(13.0F, -14.0F, -6.0F, 3.0F, 7.0F, 12.0F, new CubeDeformation(0.018F)).texOffs(158, 152).addBox(-16.0F, -14.0F, -6.0F, 3.0F, 7.0F, 12.0F, new CubeDeformation(0.049F)).texOffs(328, 175)
						.addBox(-2.0F, -13.0F, -48.0F, 4.0F, 7.0F, 3.0F, new CubeDeformation(0.03F)).texOffs(442, 175).addBox(70.0F, -38.0F, -20.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.011F)).texOffs(452, 175)
						.addBox(-72.0F, -38.0F, -20.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.042F)).texOffs(422, 175).addBox(-3.0F, -56.0F, 46.0F, 6.0F, 2.0F, 4.0F, new CubeDeformation(0.022F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition rudder = hull.addOrReplaceChild("rudder", CubeListBuilder.create().texOffs(380, 86).addBox(-1.0F, -14.0F, 0.0F, 2.0F, 20.0F, 8.0F, new CubeDeformation(0.003F)), PartPose.offset(0.0F, -40.0F, 52.0F));
		PartDefinition prop0 = hull.addOrReplaceChild("prop0", CubeListBuilder.create().texOffs(394, 175).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.034F)).texOffs(88, 86)
				.addBox(-1.0F, -16.0F, -1.0F, 2.0F, 32.0F, 1.0F, new CubeDeformation(0.015F)).texOffs(0, 189).addBox(-16.0F, -1.0F, -1.0F, 32.0F, 2.0F, 1.0F, new CubeDeformation(0.046F)), PartPose.offset(29.0F, -33.0F, -36.0F));
		PartDefinition prop1 = hull.addOrReplaceChild("prop1", CubeListBuilder.create().texOffs(408, 175).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.027F)).texOffs(94, 86)
				.addBox(-1.0F, -16.0F, -1.0F, 2.0F, 32.0F, 1.0F, new CubeDeformation(0.008F)).texOffs(66, 189).addBox(-16.0F, -1.0F, -1.0F, 32.0F, 2.0F, 1.0F, new CubeDeformation(0.039F)), PartPose.offset(-29.0F, -33.0F, -36.0F));
		PartDefinition wheel0 = hull.addOrReplaceChild("wheel0", CubeListBuilder.create().texOffs(188, 152).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.02F)).texOffs(210, 152)
				.addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.001F)).texOffs(196, 175).addBox(-3.0F, -3.0F, -3.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.031F)), PartPose.offset(16.0F, -6.0F, 0.0F));
		PartDefinition wheel0b = wheel0.addOrReplaceChild("wheel0b",
				CubeListBuilder.create().texOffs(244, 152).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.012F)).texOffs(266, 152).addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.043F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel1 = hull.addOrReplaceChild("wheel1", CubeListBuilder.create().texOffs(300, 152).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.024F)).texOffs(322, 152)
				.addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.005F)).texOffs(222, 175).addBox(-3.0F, -3.0F, -3.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.036F)), PartPose.offset(-16.0F, -6.0F, 0.0F));
		PartDefinition wheel1b = wheel1.addOrReplaceChild("wheel1b",
				CubeListBuilder.create().texOffs(356, 152).addBox(-2.0F, -6.0F, -3.0F, 5.0F, 12.0F, 6.0F, new CubeDeformation(0.017F)).texOffs(378, 152).addBox(-2.0F, -3.0F, -6.0F, 5.0F, 6.0F, 12.0F, new CubeDeformation(0.048F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel2 = hull.addOrReplaceChild("wheel2", CubeListBuilder.create().texOffs(248, 175).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.029F)).texOffs(264, 175)
				.addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 8.0F, new CubeDeformation(0.01F)).texOffs(374, 175).addBox(-3.0F, -2.0F, -2.0F, 6.0F, 4.0F, 4.0F, new CubeDeformation(0.04F)), PartPose.offset(0.0F, -4.0F, -46.0F));
		PartDefinition wheel2b = wheel2.addOrReplaceChild("wheel2b",
				CubeListBuilder.create().texOffs(288, 175).addBox(-2.0F, -4.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.021F)).texOffs(304, 175).addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 8.0F, new CubeDeformation(0.002F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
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