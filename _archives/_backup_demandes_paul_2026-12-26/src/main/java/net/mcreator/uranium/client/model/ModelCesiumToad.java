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

// Made with Blockbench 5.2.4
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports
public class ModelCesiumToad extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_cesium_toad"), "main");
	public final ModelPart toad;
	public final ModelPart body;
	public final ModelPart head;
	public final ModelPart jaw;
	public final ModelPart throat;
	public final ModelPart tongue;
	public final ModelPart fr;
	public final ModelPart fl;
	public final ModelPart br;
	public final ModelPart br2;
	public final ModelPart bl;
	public final ModelPart bl2;

	public ModelCesiumToad(ModelPart root) {
		super(root);
		this.toad = root.getChild("toad");
		this.body = this.toad.getChild("body");
		this.head = this.body.getChild("head");
		this.jaw = this.head.getChild("jaw");
		this.throat = this.jaw.getChild("throat");
		this.tongue = this.head.getChild("tongue");
		this.fr = this.toad.getChild("fr");
		this.fl = this.toad.getChild("fl");
		this.br = this.toad.getChild("br");
		this.br2 = this.br.getChild("br2");
		this.bl = this.toad.getChild("bl");
		this.bl2 = this.bl.getChild("bl2");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition toad = partdefinition.addOrReplaceChild("toad", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = toad.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -5.0F, -6.0F, 12.0F, 8.0F, 13.0F, new CubeDeformation(0.0F)).texOffs(0, 21).addBox(-5.0F, -6.0F, -4.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(50, 0)
						.addBox(-5.0F, 2.0F, -6.0F, 10.0F, 2.0F, 11.0F, new CubeDeformation(0.06F)).texOffs(48, 43).addBox(-4.0F, -7.0F, -1.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.1F)).texOffs(60, 43)
						.addBox(1.0F, -8.0F, 2.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(-0.1F)).texOffs(118, 21).addBox(3.4F, -6.4F, -2.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F)).texOffs(108, 43)
						.addBox(-2.0F, -7.4F, 4.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F)).texOffs(116, 43).addBox(-6.6F, -3.0F, 2.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F)).texOffs(0, 51)
						.addBox(5.0F, -3.0F, 1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F)).texOffs(8, 51).addBox(-5.6F, -5.0F, -3.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, -6.0F, 1.0F, -0.2094F, 0.0F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(64, 21).addBox(-5.5F, -4.0F, -5.0F, 11.0F, 4.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(72, 43).addBox(-5.3F, -6.4F, -3.6F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(16, 51)
						.addBox(-5.3F, -6.0F, -4.2F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(84, 43).addBox(2.3F, -6.4F, -3.6F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(24, 51)
						.addBox(2.3F, -6.0F, -4.2F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -6.0F, 0.2094F, 0.0F, 0.0F));
		PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(20, 33).addBox(-5.5F, 0.0F, -5.6F, 11.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.6F));
		PartDefinition throat = jaw.addOrReplaceChild("throat", CubeListBuilder.create().texOffs(54, 33).addBox(-3.5F, -1.0F, -2.5F, 7.0F, 3.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 1.6F, -2.0F));
		PartDefinition tongue = head.addOrReplaceChild("tongue",
				CubeListBuilder.create().texOffs(96, 43).addBox(-1.0F, -0.5F, -4.0F, 2.0F, 1.0F, 4.0F, new CubeDeformation(0.12F)).texOffs(32, 51).addBox(-1.5F, -0.6F, -5.0F, 3.0F, 1.0F, 1.0F, new CubeDeformation(0.12F)),
				PartPose.offset(0.0F, -0.2F, -1.0F));
		PartDefinition fr = toad.addOrReplaceChild("fr",
				CubeListBuilder.create().texOffs(116, 0).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(12, 43).addBox(-2.0F, 4.0F, -3.4F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.0F, -5.0F, -3.0F, 0.0F, 0.0F, 0.2443F));
		PartDefinition fl = toad.addOrReplaceChild("fl",
				CubeListBuilder.create().texOffs(0, 43).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(30, 43).addBox(-2.0F, 4.0F, -3.4F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.0F, -5.0F, -3.0F, 0.0F, 0.0F, -0.2443F));
		PartDefinition br = toad.addOrReplaceChild("br", CubeListBuilder.create().texOffs(92, 0).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-5.4F, -5.0F, 6.0F, 0.0F, 0.4189F, 0.0F));
		PartDefinition br2 = br.addOrReplaceChild("br2",
				CubeListBuilder.create().texOffs(98, 21).addBox(-1.5F, -1.0F, -1.0F, 3.0F, 3.0F, 7.0F, new CubeDeformation(0.06F)).texOffs(78, 33).addBox(-2.5F, 2.4F, -3.0F, 5.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-0.6F, 1.0F, -3.0F));
		PartDefinition bl = toad.addOrReplaceChild("bl", CubeListBuilder.create().texOffs(40, 21).addBox(-2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(5.4F, -5.0F, 6.0F, 0.0F, -0.4189F, 0.0F));
		PartDefinition bl2 = bl.addOrReplaceChild("bl2",
				CubeListBuilder.create().texOffs(0, 33).addBox(-1.5F, -1.0F, -1.0F, 3.0F, 3.0F, 7.0F, new CubeDeformation(0.06F)).texOffs(102, 33).addBox(-2.5F, 2.4F, -3.0F, 5.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.6F, 1.0F, -3.0F));
		return LayerDefinition.create(meshdefinition, 128, 96);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}