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
public class ModelGlowfin extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_glowfin"), "main");
	public final ModelPart fish;
	public final ModelPart body;
	public final ModelPart tail;
	public final ModelPart fin_l;
	public final ModelPart fin_r;

	public ModelGlowfin(ModelPart root) {
		super(root);
		this.fish = root.getChild("fish");
		this.body = this.fish.getChild("body");
		this.tail = this.body.getChild("tail");
		this.fin_l = this.body.getChild("fin_l");
		this.fin_r = this.body.getChild("fin_r");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition fish = partdefinition.addOrReplaceChild("fish", CubeListBuilder.create(), PartPose.offset(0.0F, 21.0F, 0.0F));
		PartDefinition body = fish.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -3.0F, -5.0F, 3.0F, 5.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(50, 0).addBox(-1.0F, -2.0F, -6.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.056F)).texOffs(30, 0)
						.addBox(0.0F, -5.0F, -3.0F, 1.0F, 2.0F, 5.0F, new CubeDeformation(0.021F)).texOffs(20, 13).addBox(2.0F, -2.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.077F)).texOffs(24, 13)
						.addBox(-3.0F, -2.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.042F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition tail = body.addOrReplaceChild("tail",
				CubeListBuilder.create().texOffs(42, 0).addBox(0.0F, -2.0F, 0.0F, 1.0F, 3.0F, 3.0F, new CubeDeformation(0.008F)).texOffs(22, 0).addBox(0.0F, -4.0F, 3.0F, 1.0F, 7.0F, 3.0F, new CubeDeformation(0.064F)),
				PartPose.offset(0.0F, 0.0F, 3.0F));
		PartDefinition fin_l = body.addOrReplaceChild("fin_l", CubeListBuilder.create().texOffs(0, 13).addBox(0.0F, 0.0F, 0.0F, 3.0F, 1.0F, 2.0F, new CubeDeformation(0.029F)), PartPose.offset(2.0F, 0.0F, -1.0F));
		PartDefinition fin_r = body.addOrReplaceChild("fin_r", CubeListBuilder.create().texOffs(10, 13).addBox(-3.0F, 0.0F, 0.0F, 3.0F, 1.0F, 2.0F, new CubeDeformation(0.085F)), PartPose.offset(-2.0F, 0.0F, -1.0F));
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