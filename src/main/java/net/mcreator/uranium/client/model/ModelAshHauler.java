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
public class ModelAshHauler extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_ash_hauler"), "main");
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

	public ModelAshHauler(ModelPart root) {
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
				CubeListBuilder.create().texOffs(0, 0).addBox(-13.0F, -14.0F, -42.0F, 26.0F, 4.0F, 84.0F, new CubeDeformation(0.0F)).texOffs(0, 143).addBox(-15.0F, -30.0F, -30.0F, 30.0F, 16.0F, 18.0F, new CubeDeformation(0.031F)).texOffs(116, 201)
						.addBox(15.0F, -39.0F, -27.0F, 1.0F, 8.0F, 10.0F, new CubeDeformation(0.012F)).texOffs(138, 201).addBox(-16.0F, -39.0F, -27.0F, 1.0F, 8.0F, 10.0F, new CubeDeformation(0.043F)).texOffs(112, 143)
						.addBox(-11.0F, -26.0F, -42.0F, 22.0F, 12.0F, 12.0F, new CubeDeformation(0.024F)).texOffs(138, 225).addBox(-9.0F, -25.0F, -43.0F, 18.0F, 9.0F, 1.0F, new CubeDeformation(0.004F)).texOffs(322, 225)
						.addBox(9.0F, -23.0F, -44.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.035F)).texOffs(334, 225).addBox(-13.0F, -23.0F, -44.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.016F)).texOffs(260, 225)
						.addBox(-14.0F, -13.0F, -45.0F, 28.0F, 4.0F, 3.0F, new CubeDeformation(0.047F)).texOffs(412, 201).addBox(-16.0F, -41.0F, -28.0F, 32.0F, 1.0F, 14.0F, new CubeDeformation(0.028F)).texOffs(0, 88)
						.addBox(-16.0F, -17.0F, -10.0F, 32.0F, 3.0F, 52.0F, new CubeDeformation(0.009F)).texOffs(220, 0).addBox(14.0F, -26.0F, -10.0F, 2.0F, 9.0F, 52.0F, new CubeDeformation(0.04F)).texOffs(328, 0)
						.addBox(-16.0F, -26.0F, -10.0F, 2.0F, 9.0F, 52.0F, new CubeDeformation(0.021F)).texOffs(70, 225).addBox(-16.0F, -26.0F, 40.0F, 32.0F, 9.0F, 2.0F, new CubeDeformation(0.002F)).texOffs(312, 88)
						.addBox(-15.0F, -42.0F, 6.0F, 30.0F, 2.0F, 35.0F, new CubeDeformation(0.033F)).texOffs(168, 88).addBox(14.0F, -40.0F, 6.0F, 1.0F, 14.0F, 35.0F, new CubeDeformation(0.013F)).texOffs(240, 88)
						.addBox(-15.0F, -40.0F, 6.0F, 1.0F, 14.0F, 35.0F, new CubeDeformation(0.044F)).texOffs(346, 225).addBox(11.0F, -14.0F, 41.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.025F)).texOffs(354, 225)
						.addBox(-14.0F, -14.0F, 41.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.006F)).texOffs(96, 143).addBox(15.0F, -44.0F, -14.0F, 2.0F, 30.0F, 2.0F, new CubeDeformation(0.037F)).texOffs(104, 143)
						.addBox(-17.0F, -44.0F, -14.0F, 2.0F, 30.0F, 2.0F, new CubeDeformation(0.018F)).texOffs(0, 225).addBox(-13.0F, -20.0F, -9.0F, 26.0F, 3.0F, 9.0F, new CubeDeformation(0.049F)).texOffs(160, 201)
						.addBox(16.0F, -14.0F, -8.0F, 3.0F, 6.0F, 12.0F, new CubeDeformation(0.03F)).texOffs(190, 201).addBox(-19.0F, -14.0F, -8.0F, 3.0F, 6.0F, 12.0F, new CubeDeformation(0.011F)).texOffs(176, 225)
						.addBox(-6.0F, -36.0F, 41.0F, 12.0F, 8.0F, 1.0F, new CubeDeformation(0.042F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition glass0 = hull.addOrReplaceChild("glass0",
				CubeListBuilder.create().texOffs(180, 143).addBox(-15.0F, -40.0F, -28.0F, 30.0F, 10.0F, 14.0F, new CubeDeformation(0.022F)).texOffs(202, 225).addBox(-14.0F, -39.0F, -29.0F, 28.0F, 8.0F, 1.0F, new CubeDeformation(0.003F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition steer0 = hull.addOrReplaceChild("steer0", CubeListBuilder.create().texOffs(268, 143).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.034F)).texOffs(296, 143)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.015F)).texOffs(220, 201).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.046F)), PartPose.offset(15.0F, -8.0F, -33.0F));
		PartDefinition steer0b = steer0.addOrReplaceChild("steer0b",
				CubeListBuilder.create().texOffs(340, 143).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.027F)).texOffs(368, 143).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.008F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition steer1 = hull.addOrReplaceChild("steer1", CubeListBuilder.create().texOffs(412, 143).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.039F)).texOffs(440, 143)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.02F)).texOffs(252, 201).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.001F)), PartPose.offset(-15.0F, -8.0F, -33.0F));
		PartDefinition steer1b = steer1.addOrReplaceChild("steer1b",
				CubeListBuilder.create().texOffs(484, 143).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.031F)).texOffs(0, 177).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.012F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel0 = hull.addOrReplaceChild("wheel0", CubeListBuilder.create().texOffs(44, 177).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.043F)).texOffs(72, 177)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.024F)).texOffs(284, 201).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.005F)), PartPose.offset(15.0F, -8.0F, 14.0F));
		PartDefinition wheel0b = wheel0.addOrReplaceChild("wheel0b",
				CubeListBuilder.create().texOffs(116, 177).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.036F)).texOffs(144, 177).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.017F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel1 = hull.addOrReplaceChild("wheel1", CubeListBuilder.create().texOffs(188, 177).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.048F)).texOffs(216, 177)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.029F)).texOffs(316, 201).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.01F)), PartPose.offset(-15.0F, -8.0F, 14.0F));
		PartDefinition wheel1b = wheel1.addOrReplaceChild("wheel1b",
				CubeListBuilder.create().texOffs(260, 177).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.04F)).texOffs(288, 177).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.021F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel2 = hull.addOrReplaceChild("wheel2", CubeListBuilder.create().texOffs(332, 177).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.002F)).texOffs(360, 177)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.033F)).texOffs(348, 201).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.014F)), PartPose.offset(15.0F, -8.0F, 32.0F));
		PartDefinition wheel2b = wheel2.addOrReplaceChild("wheel2b",
				CubeListBuilder.create().texOffs(404, 177).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.045F)).texOffs(432, 177).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.026F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel3 = hull.addOrReplaceChild("wheel3", CubeListBuilder.create().texOffs(476, 177).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.007F)).texOffs(0, 201)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.038F)).texOffs(380, 201).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.019F)), PartPose.offset(-15.0F, -8.0F, 32.0F));
		PartDefinition wheel3b = wheel3.addOrReplaceChild("wheel3b",
				CubeListBuilder.create().texOffs(44, 201).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.05F)).texOffs(72, 201).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.03F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 512, 256);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}