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
public class ModelLeadBadger extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_lead_badger"), "main");
	public final ModelPart hull;
	public final ModelPart turret;
	public final ModelPart gun;
	public final ModelPart steer0;
	public final ModelPart steer0b;
	public final ModelPart steer1;
	public final ModelPart steer1b;
	public final ModelPart wheel0;
	public final ModelPart wheel0b;
	public final ModelPart wheel1;
	public final ModelPart wheel1b;

	public ModelLeadBadger(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.turret = this.hull.getChild("turret");
		this.gun = this.turret.getChild("gun");
		this.steer0 = this.hull.getChild("steer0");
		this.steer0b = this.steer0.getChild("steer0b");
		this.steer1 = this.hull.getChild("steer1");
		this.steer1b = this.steer1.getChild("steer1b");
		this.wheel0 = this.hull.getChild("wheel0");
		this.wheel0b = this.wheel0.getChild("wheel0b");
		this.wheel1 = this.hull.getChild("wheel1");
		this.wheel1b = this.wheel1.getChild("wheel1b");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hull = partdefinition.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(0, 0).addBox(-13.0F, -12.0F, -30.0F, 26.0F, 5.0F, 60.0F, new CubeDeformation(0.0F)).texOffs(172, 0).addBox(-15.0F, -24.0F, -20.0F, 30.0F, 12.0F, 44.0F, new CubeDeformation(0.031F)).texOffs(320, 0)
						.addBox(-12.0F, -28.0F, -14.0F, 24.0F, 4.0F, 34.0F, new CubeDeformation(0.012F)).texOffs(136, 89).addBox(-13.0F, -21.0F, -30.0F, 26.0F, 9.0F, 10.0F, new CubeDeformation(0.043F)).texOffs(0, 112)
						.addBox(-9.0F, -24.0F, -26.0F, 18.0F, 3.0F, 6.0F, new CubeDeformation(0.024F)).texOffs(258, 112).addBox(-7.0F, -27.0F, -15.0F, 14.0F, 3.0F, 1.0F, new CubeDeformation(0.004F)).texOffs(370, 89)
						.addBox(15.0F, -21.0F, -12.0F, 1.0F, 4.0F, 8.0F, new CubeDeformation(0.035F)).texOffs(388, 89).addBox(-16.0F, -21.0F, -12.0F, 1.0F, 4.0F, 8.0F, new CubeDeformation(0.016F)).texOffs(238, 112)
						.addBox(8.0F, -18.0F, -31.0F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.047F)).texOffs(248, 112).addBox(-12.0F, -18.0F, -31.0F, 4.0F, 4.0F, 1.0F, new CubeDeformation(0.028F)).texOffs(116, 112)
						.addBox(-13.0F, -10.0F, -32.0F, 26.0F, 4.0F, 3.0F, new CubeDeformation(0.009F)).texOffs(0, 89).addBox(15.0F, -20.0F, 0.0F, 2.0F, 7.0F, 16.0F, new CubeDeformation(0.04F)).texOffs(36, 89)
						.addBox(-17.0F, -20.0F, 0.0F, 2.0F, 7.0F, 16.0F, new CubeDeformation(0.021F)).texOffs(288, 112).addBox(9.0F, -18.0F, 24.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.002F)).texOffs(298, 112)
						.addBox(-13.0F, -18.0F, 24.0F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.033F)).texOffs(48, 112).addBox(-8.0F, -22.0F, 24.0F, 16.0F, 8.0F, 1.0F, new CubeDeformation(0.013F)).texOffs(174, 112)
						.addBox(-14.0F, -14.0F, -8.0F, 28.0F, 2.0F, 4.0F, new CubeDeformation(0.044F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition turret = hull
				.addOrReplaceChild("turret",
						CubeListBuilder.create().texOffs(72, 89).addBox(-8.0F, -6.0F, -8.0F, 16.0F, 6.0F, 16.0F, new CubeDeformation(0.025F)).texOffs(406, 89).addBox(-5.0F, -8.0F, -4.0F, 10.0F, 2.0F, 9.0F, new CubeDeformation(0.006F))
								.texOffs(444, 89).addBox(-9.0F, -4.0F, -5.0F, 1.0F, 3.0F, 8.0F, new CubeDeformation(0.037F)).texOffs(462, 89).addBox(8.0F, -4.0F, -5.0F, 1.0F, 3.0F, 8.0F, new CubeDeformation(0.018F)),
						PartPose.offset(0.0F, -28.0F, 0.0F));
		PartDefinition gun = turret.addOrReplaceChild("gun", CubeListBuilder.create().texOffs(82, 112).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 5.0F, new CubeDeformation(0.049F)).texOffs(208, 89)
				.addBox(-1.0F, -1.0F, -20.0F, 2.0F, 2.0F, 15.0F, new CubeDeformation(0.03F)).texOffs(100, 112).addBox(2.0F, -1.0F, -4.0F, 3.0F, 4.0F, 5.0F, new CubeDeformation(0.011F)), PartPose.offset(0.0F, -3.0F, -8.0F));
		PartDefinition steer0 = hull.addOrReplaceChild("steer0", CubeListBuilder.create().texOffs(436, 0).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.042F)).texOffs(464, 0)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.022F)).texOffs(242, 89).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.003F)), PartPose.offset(15.0F, -8.0F, -21.0F));
		PartDefinition steer0b = steer0.addOrReplaceChild("steer0b",
				CubeListBuilder.create().texOffs(0, 65).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.034F)).texOffs(28, 65).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.015F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition steer1 = hull.addOrReplaceChild("steer1", CubeListBuilder.create().texOffs(72, 65).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.046F)).texOffs(100, 65)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.027F)).texOffs(274, 89).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.008F)), PartPose.offset(-15.0F, -8.0F, -21.0F));
		PartDefinition steer1b = steer1.addOrReplaceChild("steer1b",
				CubeListBuilder.create().texOffs(144, 65).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.039F)).texOffs(172, 65).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.02F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel0 = hull.addOrReplaceChild("wheel0", CubeListBuilder.create().texOffs(216, 65).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.001F)).texOffs(244, 65)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.031F)).texOffs(306, 89).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.012F)), PartPose.offset(15.0F, -8.0F, 17.0F));
		PartDefinition wheel0b = wheel0.addOrReplaceChild("wheel0b",
				CubeListBuilder.create().texOffs(288, 65).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.043F)).texOffs(316, 65).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.024F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel1 = hull.addOrReplaceChild("wheel1", CubeListBuilder.create().texOffs(360, 65).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.005F)).texOffs(388, 65)
				.addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.036F)).texOffs(338, 89).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.017F)), PartPose.offset(-15.0F, -8.0F, 17.0F));
		PartDefinition wheel1b = wheel1.addOrReplaceChild("wheel1b",
				CubeListBuilder.create().texOffs(432, 65).addBox(-3.0F, -8.0F, -4.0F, 6.0F, 16.0F, 8.0F, new CubeDeformation(0.048F)).texOffs(460, 65).addBox(-3.0F, -4.0F, -8.0F, 6.0F, 8.0F, 16.0F, new CubeDeformation(0.029F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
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