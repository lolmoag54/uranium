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
public class ModelBakel extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_bakel"), "main");
	public final ModelPart bakel;
	public final ModelPart hips;
	public final ModelPart chest;
	public final ModelPart head;
	public final ModelPart leg_l;
	public final ModelPart arm_l;
	public final ModelPart leg_r;
	public final ModelPart arm_r;

	public ModelBakel(ModelPart root) {
		super(root);
		this.bakel = root.getChild("bakel");
		this.hips = this.bakel.getChild("hips");
		this.chest = this.hips.getChild("chest");
		this.head = this.chest.getChild("head");
		this.leg_l = this.hips.getChild("leg_l");
		this.arm_l = this.chest.getChild("arm_l");
		this.leg_r = this.hips.getChild("leg_r");
		this.arm_r = this.chest.getChild("arm_r");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition bakel = partdefinition.addOrReplaceChild("bakel", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition hips = bakel.addOrReplaceChild("hips", CubeListBuilder.create().texOffs(0, 233).addBox(-16.0F, -8.0F, -9.0F, 32.0F, 12.0F, 18.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -46.0F, 0.0F));
		PartDefinition chest = hips.addOrReplaceChild("chest",
				CubeListBuilder.create().texOffs(100, 233).addBox(-14.0F, -12.0F, -9.0F, 28.0F, 12.0F, 18.0F, new CubeDeformation(0.056F)).texOffs(0, 62).addBox(-22.0F, -38.0F, -12.0F, 44.0F, 26.0F, 25.0F, new CubeDeformation(0.021F))
						.texOffs(168, 263).addBox(-7.0F, -30.0F, -14.0F, 14.0F, 14.0F, 3.0F, new CubeDeformation(0.077F)).texOffs(0, 0).addBox(-44.0F, -50.0F, 12.0F, 30.0F, 54.0F, 8.0F, new CubeDeformation(0.042F)).texOffs(76, 0)
						.addBox(14.0F, -50.0F, 12.0F, 30.0F, 54.0F, 8.0F, new CubeDeformation(0.008F)).texOffs(56, 263).addBox(-20.0F, -78.0F, 6.0F, 40.0F, 10.0F, 16.0F, new CubeDeformation(0.064F)).texOffs(152, 157)
						.addBox(-15.0F, -70.0F, 10.0F, 6.0F, 32.0F, 6.0F, new CubeDeformation(0.029F)).texOffs(176, 157).addBox(9.0F, -70.0F, 10.0F, 6.0F, 32.0F, 6.0F, new CubeDeformation(0.085F)),
				PartPose.offset(0.0F, -8.0F, 0.0F));
		PartDefinition head = chest.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 197).addBox(-8.0F, -20.0F, -9.0F, 16.0F, 20.0F, 16.0F, new CubeDeformation(0.051F)).texOffs(214, 263)
				.addBox(1.0F, -13.0F, -9.6F, 5.0F, 3.0F, 1.0F, new CubeDeformation(0.016F)).texOffs(202, 263).addBox(-6.0F, -12.0F, -9.6F, 5.0F, 4.0F, 1.0F, new CubeDeformation(0.072F)), PartPose.offset(0.0F, -38.0F, -2.0F));
		PartDefinition leg_l = hips.addOrReplaceChild("leg_l",
				CubeListBuilder.create().texOffs(72, 113).addBox(-8.0F, 0.0F, -8.0F, 16.0F, 26.0F, 16.0F, new CubeDeformation(0.037F)).texOffs(0, 157).addBox(-9.0F, 26.0F, -10.0F, 18.0F, 20.0F, 20.0F, new CubeDeformation(0.003F)),
				PartPose.offset(13.0F, 0.0F, 0.0F));
		PartDefinition arm_l = chest.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(64, 197).addBox(-10.0F, -8.0F, -10.0F, 20.0F, 16.0F, 20.0F, new CubeDeformation(0.059F)).texOffs(192, 233)
				.addBox(-7.0F, 8.0F, -7.0F, 14.0F, 14.0F, 14.0F, new CubeDeformation(0.024F)).texOffs(138, 62).addBox(-9.0F, 22.0F, -9.0F, 18.0F, 26.0F, 18.0F, new CubeDeformation(0.08F)), PartPose.offset(31.0F, -32.0F, 0.0F));
		PartDefinition leg_r = hips.addOrReplaceChild("leg_r",
				CubeListBuilder.create().texOffs(136, 113).addBox(-8.0F, 0.0F, -8.0F, 16.0F, 26.0F, 16.0F, new CubeDeformation(0.046F)).texOffs(76, 157).addBox(-9.0F, 26.0F, -10.0F, 18.0F, 20.0F, 20.0F, new CubeDeformation(0.011F)),
				PartPose.offset(-13.0F, 0.0F, 0.0F));
		PartDefinition arm_r = chest.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(144, 197).addBox(-10.0F, -8.0F, -10.0F, 20.0F, 16.0F, 20.0F, new CubeDeformation(0.067F)).texOffs(0, 263)
				.addBox(-7.0F, 8.0F, -7.0F, 14.0F, 14.0F, 14.0F, new CubeDeformation(0.032F)).texOffs(0, 113).addBox(-9.0F, 22.0F, -9.0F, 18.0F, 26.0F, 18.0F, new CubeDeformation(0.088F)), PartPose.offset(-31.0F, -32.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 256, 320);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}