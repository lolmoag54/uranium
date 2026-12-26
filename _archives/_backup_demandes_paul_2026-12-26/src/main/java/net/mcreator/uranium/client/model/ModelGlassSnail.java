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
public class ModelGlassSnail extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_glass_snail"), "main");
	public final ModelPart snail;
	public final ModelPart foot;
	public final ModelPart neck;
	public final ModelPart st_r;
	public final ModelPart st_l;
	public final ModelPart shell;

	public ModelGlassSnail(ModelPart root) {
		super(root);
		this.snail = root.getChild("snail");
		this.foot = this.snail.getChild("foot");
		this.neck = this.foot.getChild("neck");
		this.st_r = this.neck.getChild("st_r");
		this.st_l = this.neck.getChild("st_l");
		this.shell = this.snail.getChild("shell");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition snail = partdefinition.addOrReplaceChild("snail", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition foot = snail.addOrReplaceChild("foot",
				CubeListBuilder.create().texOffs(0, 45).addBox(-3.0F, -3.0F, -8.0F, 6.0F, 3.0F, 16.0F, new CubeDeformation(0.0F)).texOffs(0, 25).addBox(-3.5F, -1.0F, -9.0F, 7.0F, 1.0F, 19.0F, new CubeDeformation(0.06F)).texOffs(0, 64)
						.addBox(-2.0F, -2.0F, 8.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.24F)).texOffs(52, 25).addBox(-3.4F, -0.6F, -8.6F, 7.0F, 1.0F, 18.0F, new CubeDeformation(-0.24F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition neck = foot.addOrReplaceChild("neck",
				CubeListBuilder.create().texOffs(102, 25).addBox(-2.5F, -4.0F, -5.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(40, 64).addBox(-2.0F, -1.0F, -6.0F, 4.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(50, 64)
						.addBox(-2.3F, -0.6F, -7.4F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(56, 64).addBox(1.3F, -0.6F, -7.4F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, -6.0F, -0.4538F, 0.0F, 0.0F));
		PartDefinition st_r = neck.addOrReplaceChild("st_r",
				CubeListBuilder.create().texOffs(112, 45).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(24, 64).addBox(-1.0F, -7.6F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.5F, -3.6F, -4.0F, 0.2443F, 0.0F, -0.2094F));
		PartDefinition st_l = neck.addOrReplaceChild("st_l",
				CubeListBuilder.create().texOffs(116, 45).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(32, 64).addBox(-1.0F, -7.6F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.5F, -3.6F, -4.0F, 0.2443F, 0.0F, 0.2094F));
		PartDefinition shell = snail.addOrReplaceChild("shell",
				CubeListBuilder.create().texOffs(42, 0).addBox(-3.5F, -12.0F, -6.0F, 7.0F, 13.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(80, 0).addBox(-3.5F, -13.0F, -5.0F, 7.0F, 14.0F, 10.0F, new CubeDeformation(0.12F)).texOffs(0, 0)
						.addBox(-3.5F, -11.0F, -7.0F, 7.0F, 11.0F, 14.0F, new CubeDeformation(0.06F)).texOffs(44, 45).addBox(-4.5F, -10.0F, -4.0F, 9.0F, 9.0F, 9.0F, new CubeDeformation(0.06F)).texOffs(80, 45)
						.addBox(-5.0F, -8.6F, -2.4F, 10.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(120, 45).addBox(-5.7F, -7.0F, -1.0F, 1.0F, 3.0F, 3.0F, new CubeDeformation(-0.05F)).texOffs(114, 0)
						.addBox(-5.1F, -9.6F, -3.6F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(118, 0).addBox(-5.1F, -9.6F, 4.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.12F)).texOffs(16, 64)
						.addBox(4.7F, -7.0F, -1.0F, 1.0F, 3.0F, 3.0F, new CubeDeformation(-0.05F)).texOffs(122, 0).addBox(4.1F, -9.6F, -3.6F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(124, 25)
						.addBox(4.1F, -9.6F, 4.0F, 1.0F, 8.0F, 1.0F, new CubeDeformation(0.12F)).texOffs(62, 64).addBox(-4.0F, -13.4F, -0.6F, 8.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(80, 64)
						.addBox(-4.0F, -7.0F, -7.4F, 8.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(98, 64).addBox(-4.0F, -7.0F, 6.6F, 8.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -3.0F, 2.0F, -0.1047F, 0.0F, 0.0F));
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