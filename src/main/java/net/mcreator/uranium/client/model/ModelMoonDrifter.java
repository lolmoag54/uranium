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
public class ModelMoonDrifter extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_moon_drifter"), "main");
	public final ModelPart jelly;
	public final ModelPart bell;
	public final ModelPart arms;
	public final ModelPart t0;
	public final ModelPart t1;
	public final ModelPart t2;
	public final ModelPart t3;

	public ModelMoonDrifter(ModelPart root) {
		super(root);
		this.jelly = root.getChild("jelly");
		this.bell = this.jelly.getChild("bell");
		this.arms = this.bell.getChild("arms");
		this.t0 = this.bell.getChild("t0");
		this.t1 = this.bell.getChild("t1");
		this.t2 = this.bell.getChild("t2");
		this.t3 = this.bell.getChild("t3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition jelly = partdefinition.addOrReplaceChild("jelly", CubeListBuilder.create(), PartPose.offset(0.0F, 12.0F, 0.0F));
		PartDefinition bell = jelly.addOrReplaceChild("bell",
				CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -4.0F, -5.0F, 10.0F, 5.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(0, 28).addBox(-4.0F, -6.0F, -4.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.056F)).texOffs(0, 15)
						.addBox(-6.0F, 0.0F, -6.0F, 12.0F, 1.0F, 12.0F, new CubeDeformation(0.021F)).texOffs(44, 28).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.077F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition arms = bell.addOrReplaceChild("arms",
				CubeListBuilder.create().texOffs(36, 28).addBox(-2.0F, 0.0F, -1.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.042F)).texOffs(32, 28).addBox(1.0F, 0.0F, 0.0F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.008F)).texOffs(60, 28)
						.addBox(0.0F, 0.0F, -2.0F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.064F)).texOffs(40, 28).addBox(-1.0F, 0.0F, 2.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.029F)),
				PartPose.offset(0.0F, 1.0F, 0.0F));
		PartDefinition t0 = bell.addOrReplaceChild("t0", CubeListBuilder.create().texOffs(48, 15).addBox(-1.0F, 0.0F, -1.0F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.085F)), PartPose.offset(-4.0F, 1.0F, -4.0F));
		PartDefinition t1 = bell.addOrReplaceChild("t1", CubeListBuilder.create().texOffs(52, 15).addBox(-1.0F, 0.0F, -1.0F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.051F)), PartPose.offset(4.0F, 1.0F, -4.0F));
		PartDefinition t2 = bell.addOrReplaceChild("t2", CubeListBuilder.create().texOffs(56, 15).addBox(-1.0F, 0.0F, -1.0F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.016F)), PartPose.offset(4.0F, 1.0F, 4.0F));
		PartDefinition t3 = bell.addOrReplaceChild("t3", CubeListBuilder.create().texOffs(60, 15).addBox(-1.0F, 0.0F, -1.0F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.072F)), PartPose.offset(-4.0F, 1.0F, 4.0F));
		return LayerDefinition.create(meshdefinition, 64, 64);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}