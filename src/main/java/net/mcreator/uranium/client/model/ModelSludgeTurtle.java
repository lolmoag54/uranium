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
public class ModelSludgeTurtle extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_sludge_turtle"), "main");
	public final ModelPart turtle;
	public final ModelPart body;
	public final ModelPart head;
	public final ModelPart tail;
	public final ModelPart front_l;
	public final ModelPart back_l;
	public final ModelPart front_r;
	public final ModelPart back_r;

	public ModelSludgeTurtle(ModelPart root) {
		super(root);
		this.turtle = root.getChild("turtle");
		this.body = this.turtle.getChild("body");
		this.head = this.body.getChild("head");
		this.tail = this.body.getChild("tail");
		this.front_l = this.body.getChild("front_l");
		this.back_l = this.body.getChild("back_l");
		this.front_r = this.body.getChild("front_r");
		this.back_r = this.body.getChild("back_r");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition turtle = partdefinition.addOrReplaceChild("turtle", CubeListBuilder.create(), PartPose.offset(0.0F, 18.0F, 0.0F));
		PartDefinition body = turtle.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-8.0F, -3.0F, -8.0F, 16.0F, 5.0F, 17.0F, new CubeDeformation(0.0F)).texOffs(0, 39).addBox(-6.0F, -6.0F, -6.0F, 12.0F, 3.0F, 13.0F, new CubeDeformation(0.056F)).texOffs(0, 22)
						.addBox(-7.0F, 2.0F, -7.0F, 14.0F, 2.0F, 15.0F, new CubeDeformation(0.021F)).texOffs(26, 55).addBox(-3.0F, -9.0F, -2.0F, 6.0F, 3.0F, 6.0F, new CubeDeformation(0.077F)).texOffs(52, 74)
						.addBox(-1.0F, -11.0F, 0.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.042F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 55).addBox(-3.0F, -3.0F, -7.0F, 6.0F, 5.0F, 7.0F, new CubeDeformation(0.008F)).texOffs(0, 80)
				.addBox(3.0F, -2.0F, -5.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.064F)).texOffs(6, 80).addBox(-4.0F, -2.0F, -5.0F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.029F)), PartPose.offset(0.0F, 1.0F, -8.0F));
		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(0, 74).addBox(-1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 4.0F, new CubeDeformation(0.085F)), PartPose.offset(0.0F, 1.0F, 9.0F));
		PartDefinition front_l = body.addOrReplaceChild("front_l", CubeListBuilder.create().texOffs(0, 67).addBox(0.0F, 0.0F, -2.0F, 10.0F, 2.0F, 5.0F, new CubeDeformation(0.051F)), PartPose.offset(7.0F, 2.0F, -5.0F));
		PartDefinition back_l = body.addOrReplaceChild("back_l", CubeListBuilder.create().texOffs(12, 74).addBox(0.0F, 0.0F, -1.0F, 6.0F, 2.0F, 4.0F, new CubeDeformation(0.016F)), PartPose.offset(6.0F, 2.0F, 6.0F));
		PartDefinition front_r = body.addOrReplaceChild("front_r", CubeListBuilder.create().texOffs(30, 67).addBox(-10.0F, 0.0F, -2.0F, 10.0F, 2.0F, 5.0F, new CubeDeformation(0.072F)), PartPose.offset(-7.0F, 2.0F, -5.0F));
		PartDefinition back_r = body.addOrReplaceChild("back_r", CubeListBuilder.create().texOffs(32, 74).addBox(-6.0F, 0.0F, -1.0F, 6.0F, 2.0F, 4.0F, new CubeDeformation(0.037F)), PartPose.offset(-6.0F, 2.0F, 6.0F));
		return LayerDefinition.create(meshdefinition, 64, 96);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}