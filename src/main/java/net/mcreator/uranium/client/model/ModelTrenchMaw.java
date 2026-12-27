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
public class ModelTrenchMaw extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_trench_maw"), "main");
	public final ModelPart fish;
	public final ModelPart body;
	public final ModelPart head;
	public final ModelPart jaw;
	public final ModelPart lure;
	public final ModelPart mid;
	public final ModelPart tail;
	public final ModelPart fin_l;
	public final ModelPart fin_r;

	public ModelTrenchMaw(ModelPart root) {
		super(root);
		this.fish = root.getChild("fish");
		this.body = this.fish.getChild("body");
		this.head = this.body.getChild("head");
		this.jaw = this.body.getChild("jaw");
		this.lure = this.head.getChild("lure");
		this.mid = this.body.getChild("mid");
		this.tail = this.mid.getChild("tail");
		this.fin_l = this.body.getChild("fin_l");
		this.fin_r = this.body.getChild("fin_r");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition fish = partdefinition.addOrReplaceChild("fish", CubeListBuilder.create(), PartPose.offset(0.0F, 14.0F, 0.0F));
		PartDefinition body = fish.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-7.0F, -8.0F, -8.0F, 14.0F, 15.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(0, 53).addBox(-1.0F, -14.0F, -4.0F, 2.0F, 6.0F, 10.0F, new CubeDeformation(0.056F)).texOffs(0, 109)
						.addBox(7.0F, -5.0F, -6.0F, 1.0F, 3.0F, 3.0F, new CubeDeformation(0.021F)).texOffs(8, 109).addBox(-8.0F, -5.0F, -6.0F, 1.0F, 3.0F, 3.0F, new CubeDeformation(0.077F)).texOffs(0, 94)
						.addBox(-5.0F, -10.0F, -2.0F, 10.0F, 2.0F, 6.0F, new CubeDeformation(0.042F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 69).addBox(-6.0F, -5.0F, -7.0F, 12.0F, 6.0F, 7.0F, new CubeDeformation(0.008F)).texOffs(28, 109).addBox(-5.0F, 1.0F, -7.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.064F)).texOffs(32, 109)
						.addBox(-2.0F, 1.0F, -7.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.029F)).texOffs(36, 109).addBox(1.0F, 1.0F, -7.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.085F)).texOffs(40, 109)
						.addBox(4.0F, 1.0F, -7.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.051F)).texOffs(56, 109).addBox(5.0F, 1.0F, -4.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.016F)).texOffs(60, 109)
						.addBox(-6.0F, 1.0F, -4.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.072F)),
				PartPose.offset(0.0F, -2.0F, -8.0F));
		PartDefinition jaw = body.addOrReplaceChild("jaw",
				CubeListBuilder.create().texOffs(0, 82).addBox(-6.0F, 0.0F, -9.0F, 12.0F, 3.0F, 9.0F, new CubeDeformation(0.037F)).texOffs(44, 109).addBox(-4.0F, -4.0F, -9.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.003F)).texOffs(48, 109)
						.addBox(-1.0F, -4.0F, -9.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.059F)).texOffs(52, 109).addBox(2.0F, -4.0F, -9.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.024F)).texOffs(0, 115)
						.addBox(5.0F, -3.0F, -6.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.08F)).texOffs(4, 115).addBox(-6.0F, -3.0F, -6.0F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.046F)),
				PartPose.offset(0.0F, 4.0F, -7.0F));
		PartDefinition lure = head.addOrReplaceChild("lure", CubeListBuilder.create().texOffs(32, 94).addBox(0.0F, -7.0F, 0.0F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.011F)).texOffs(36, 94)
				.addBox(0.0F, -7.0F, -6.0F, 1.0F, 1.0F, 6.0F, new CubeDeformation(0.067F)).texOffs(16, 109).addBox(-1.0F, -8.0F, -9.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.032F)), PartPose.offset(0.0F, -5.0F, -5.0F));
		PartDefinition mid = body.addOrReplaceChild("mid", CubeListBuilder.create().texOffs(16, 29).addBox(-5.0F, -6.0F, 0.0F, 10.0F, 11.0F, 8.0F, new CubeDeformation(0.088F)), PartPose.offset(0.0F, 0.0F, 6.0F));
		PartDefinition tail = mid.addOrReplaceChild("tail",
				CubeListBuilder.create().texOffs(24, 53).addBox(-3.0F, -4.0F, 0.0F, 6.0F, 7.0F, 7.0F, new CubeDeformation(0.054F)).texOffs(0, 29).addBox(-1.0F, -10.0F, 5.0F, 2.0F, 18.0F, 6.0F, new CubeDeformation(0.019F)),
				PartPose.offset(0.0F, 0.0F, 8.0F));
		PartDefinition fin_l = body.addOrReplaceChild("fin_l", CubeListBuilder.create().texOffs(0, 102).addBox(0.0F, 0.0F, 0.0F, 9.0F, 1.0F, 6.0F, new CubeDeformation(0.075F)), PartPose.offset(7.0F, 3.0F, -1.0F));
		PartDefinition fin_r = body.addOrReplaceChild("fin_r", CubeListBuilder.create().texOffs(30, 102).addBox(-9.0F, 0.0F, 0.0F, 9.0F, 1.0F, 6.0F, new CubeDeformation(0.04F)), PartPose.offset(-7.0F, 3.0F, -1.0F));
		return LayerDefinition.create(meshdefinition, 64, 128);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}