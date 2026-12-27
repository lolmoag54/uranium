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
public class ModelCoolantLeech extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_coolant_leech"), "main");
	public final ModelPart leech;
	public final ModelPart s0;
	public final ModelPart s1;
	public final ModelPart s2;
	public final ModelPart s3;
	public final ModelPart s4;
	public final ModelPart mouth;

	public ModelCoolantLeech(ModelPart root) {
		super(root);
		this.leech = root.getChild("leech");
		this.s0 = this.leech.getChild("s0");
		this.s1 = this.s0.getChild("s1");
		this.s2 = this.s1.getChild("s2");
		this.s3 = this.s2.getChild("s3");
		this.s4 = this.s3.getChild("s4");
		this.mouth = this.s0.getChild("mouth");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition leech = partdefinition.addOrReplaceChild("leech", CubeListBuilder.create(), PartPose.offset(0.0F, 21.0F, -7.0F));
		PartDefinition s0 = leech.addOrReplaceChild("s0", CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition s1 = s0.addOrReplaceChild("s1", CubeListBuilder.create().texOffs(14, 0).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.056F)), PartPose.offset(0.0F, 0.0F, 3.0F));
		PartDefinition s2 = s1.addOrReplaceChild("s2", CubeListBuilder.create().texOffs(28, 0).addBox(-2.0F, -2.0F, 0.0F, 4.0F, 4.0F, 3.0F, new CubeDeformation(0.021F)), PartPose.offset(0.0F, 0.0F, 3.0F));
		PartDefinition s3 = s2.addOrReplaceChild("s3", CubeListBuilder.create().texOffs(0, 7).addBox(-1.0F, -1.0F, 0.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.077F)), PartPose.offset(0.0F, 0.0F, 3.0F));
		PartDefinition s4 = s3.addOrReplaceChild("s4", CubeListBuilder.create().texOffs(12, 7).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.042F)), PartPose.offset(0.0F, 0.0F, 3.0F));
		PartDefinition mouth = s0.addOrReplaceChild("mouth",
				CubeListBuilder.create().texOffs(42, 0).addBox(-3.0F, -3.0F, -2.0F, 5.0F, 5.0F, 2.0F, new CubeDeformation(0.008F)).texOffs(22, 7).addBox(-2.0F, -2.0F, -3.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.064F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 64, 32);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}