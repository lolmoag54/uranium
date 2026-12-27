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
public class ModelAshKestrel extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_ash_kestrel"), "main");
	public final ModelPart hull;
	public final ModelPart glass0;
	public final ModelPart rudder;
	public final ModelPart prop0;
	public final ModelPart wheel0;
	public final ModelPart wheel0b;
	public final ModelPart wheel1;
	public final ModelPart wheel1b;

	public ModelAshKestrel(ModelPart root) {
		super(root);
		this.hull = root.getChild("hull");
		this.glass0 = this.hull.getChild("glass0");
		this.rudder = this.hull.getChild("rudder");
		this.prop0 = this.hull.getChild("prop0");
		this.wheel0 = this.hull.getChild("wheel0");
		this.wheel0b = this.wheel0.getChild("wheel0b");
		this.wheel1 = this.hull.getChild("wheel1");
		this.wheel1b = this.wheel1.getChild("wheel1b");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hull = partdefinition.addOrReplaceChild("hull",
				CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -20.0F, -26.0F, 12.0F, 12.0F, 34.0F, new CubeDeformation(0.0F)).texOffs(98, 0).addBox(-5.0F, -19.0F, 8.0F, 10.0F, 9.0F, 20.0F, new CubeDeformation(0.031F)).texOffs(250, 0)
						.addBox(-3.0F, -18.0F, 28.0F, 6.0F, 6.0F, 14.0F, new CubeDeformation(0.012F)).texOffs(190, 0).addBox(-7.0F, -21.0F, -34.0F, 14.0F, 14.0F, 8.0F, new CubeDeformation(0.043F)).texOffs(108, 62)
						.addBox(-5.0F, -19.0F, -35.0F, 10.0F, 10.0F, 1.0F, new CubeDeformation(0.024F)).texOffs(304, 0).addBox(-48.0F, -9.0F, -20.0F, 48.0F, 1.0F, 15.0F, new CubeDeformation(0.004F)).texOffs(0, 46)
						.addBox(0.0F, -9.0F, -20.0F, 48.0F, 1.0F, 15.0F, new CubeDeformation(0.035F)).texOffs(158, 0).addBox(34.0F, -33.0F, -19.0F, 1.0F, 24.0F, 1.0F, new CubeDeformation(0.016F)).texOffs(162, 0)
						.addBox(-35.0F, -33.0F, -19.0F, 1.0F, 24.0F, 1.0F, new CubeDeformation(0.047F)).texOffs(166, 0).addBox(34.0F, -33.0F, -9.0F, 1.0F, 24.0F, 1.0F, new CubeDeformation(0.028F)).texOffs(170, 0)
						.addBox(-35.0F, -33.0F, -9.0F, 1.0F, 24.0F, 1.0F, new CubeDeformation(0.009F)).texOffs(174, 0).addBox(14.0F, -33.0F, -9.0F, 1.0F, 24.0F, 1.0F, new CubeDeformation(0.04F)).texOffs(178, 0)
						.addBox(-15.0F, -33.0F, -9.0F, 1.0F, 24.0F, 1.0F, new CubeDeformation(0.021F)).texOffs(126, 46).addBox(38.0F, -35.0F, -22.0F, 8.0F, 1.0F, 15.0F, new CubeDeformation(0.002F)).texOffs(172, 46)
						.addBox(-46.0F, -35.0F, -22.0F, 8.0F, 1.0F, 15.0F, new CubeDeformation(0.033F)).texOffs(390, 62).addBox(-5.0F, -25.0F, -11.0F, 10.0F, 5.0F, 1.0F, new CubeDeformation(0.013F)).texOffs(412, 62)
						.addBox(-5.0F, -25.0F, 5.0F, 10.0F, 5.0F, 1.0F, new CubeDeformation(0.044F)).texOffs(130, 62).addBox(-4.0F, -21.0F, -9.0F, 8.0F, 1.0F, 9.0F, new CubeDeformation(0.025F)).texOffs(164, 62)
						.addBox(-4.0F, -21.0F, 7.0F, 8.0F, 1.0F, 9.0F, new CubeDeformation(0.006F)).texOffs(198, 62).addBox(-16.0F, -18.0F, 34.0F, 32.0F, 1.0F, 9.0F, new CubeDeformation(0.037F)).texOffs(290, 0)
						.addBox(-1.0F, -30.0F, 32.0F, 1.0F, 12.0F, 6.0F, new CubeDeformation(0.018F)).texOffs(364, 62).addBox(6.0F, -8.0F, -19.0F, 1.0F, 5.0F, 2.0F, new CubeDeformation(0.049F)).texOffs(370, 62)
						.addBox(-7.0F, -8.0F, -19.0F, 1.0F, 5.0F, 2.0F, new CubeDeformation(0.03F)).texOffs(0, 74).addBox(-7.0F, -4.0F, -19.0F, 14.0F, 1.0F, 1.0F, new CubeDeformation(0.011F)).texOffs(280, 62)
						.addBox(-1.0F, -12.0F, 38.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.042F)).texOffs(288, 62).addBox(8.0F, -18.0F, -30.0F, 2.0F, 2.0F, 8.0F, new CubeDeformation(0.022F)).texOffs(308, 62)
						.addBox(-10.0F, -18.0F, -30.0F, 2.0F, 2.0F, 8.0F, new CubeDeformation(0.003F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition glass0 = hull
				.addOrReplaceChild("glass0",
						CubeListBuilder.create().texOffs(218, 46).addBox(-48.0F, -34.0F, -22.0F, 48.0F, 1.0F, 15.0F, new CubeDeformation(0.034F)).texOffs(344, 46).addBox(0.0F, -34.0F, -22.0F, 48.0F, 1.0F, 15.0F, new CubeDeformation(0.015F))
								.texOffs(182, 0).addBox(14.0F, -33.0F, -19.0F, 1.0F, 24.0F, 1.0F, new CubeDeformation(0.046F)).texOffs(186, 0).addBox(-15.0F, -33.0F, -19.0F, 1.0F, 24.0F, 1.0F, new CubeDeformation(0.027F)),
						PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition rudder = hull.addOrReplaceChild("rudder", CubeListBuilder.create().texOffs(234, 0).addBox(-1.0F, -13.0F, 0.0F, 1.0F, 14.0F, 7.0F, new CubeDeformation(0.008F)), PartPose.offset(0.0F, -19.0F, 38.0F));
		PartDefinition prop0 = hull.addOrReplaceChild("prop0", CubeListBuilder.create().texOffs(376, 62).addBox(-2.0F, -2.0F, -2.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.039F)).texOffs(92, 0)
				.addBox(-1.0F, -15.0F, -1.0F, 2.0F, 30.0F, 1.0F, new CubeDeformation(0.02F)).texOffs(434, 62).addBox(-15.0F, -1.0F, -1.0F, 30.0F, 2.0F, 1.0F, new CubeDeformation(0.001F)), PartPose.offset(0.0F, -14.0F, -36.0F));
		PartDefinition wheel0 = hull.addOrReplaceChild("wheel0", CubeListBuilder.create().texOffs(470, 46).addBox(-1.0F, -4.0F, -2.0F, 3.0F, 8.0F, 4.0F, new CubeDeformation(0.031F)).texOffs(484, 46)
				.addBox(-1.0F, -2.0F, -4.0F, 3.0F, 4.0F, 8.0F, new CubeDeformation(0.012F)).texOffs(328, 62).addBox(-2.0F, -2.0F, -2.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.043F)), PartPose.offset(8.0F, -4.0F, -18.0F));
		PartDefinition wheel0b = wheel0.addOrReplaceChild("wheel0b",
				CubeListBuilder.create().texOffs(0, 62).addBox(-1.0F, -4.0F, -2.0F, 3.0F, 8.0F, 4.0F, new CubeDeformation(0.024F)).texOffs(14, 62).addBox(-1.0F, -2.0F, -4.0F, 3.0F, 4.0F, 8.0F, new CubeDeformation(0.005F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		PartDefinition wheel1 = hull.addOrReplaceChild("wheel1", CubeListBuilder.create().texOffs(36, 62).addBox(-1.0F, -4.0F, -2.0F, 3.0F, 8.0F, 4.0F, new CubeDeformation(0.036F)).texOffs(50, 62)
				.addBox(-1.0F, -2.0F, -4.0F, 3.0F, 4.0F, 8.0F, new CubeDeformation(0.017F)).texOffs(346, 62).addBox(-2.0F, -2.0F, -2.0F, 5.0F, 4.0F, 4.0F, new CubeDeformation(0.048F)), PartPose.offset(-8.0F, -4.0F, -18.0F));
		PartDefinition wheel1b = wheel1.addOrReplaceChild("wheel1b",
				CubeListBuilder.create().texOffs(72, 62).addBox(-1.0F, -4.0F, -2.0F, 3.0F, 8.0F, 4.0F, new CubeDeformation(0.029F)).texOffs(86, 62).addBox(-1.0F, -2.0F, -4.0F, 3.0F, 4.0F, 8.0F, new CubeDeformation(0.01F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.7854F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 512, 96);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}