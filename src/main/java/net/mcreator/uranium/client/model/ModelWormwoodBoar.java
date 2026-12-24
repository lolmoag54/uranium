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
public class ModelWormwoodBoar extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_wormwood_boar"), "main");
	public final ModelPart boar;
	public final ModelPart body;
	public final ModelPart head;
	public final ModelPart tail;
	public final ModelPart fr;
	public final ModelPart fr2;
	public final ModelPart fr3;
	public final ModelPart fl;
	public final ModelPart fl2;
	public final ModelPart fl3;
	public final ModelPart br;
	public final ModelPart br2;
	public final ModelPart br3;
	public final ModelPart bl;
	public final ModelPart bl2;
	public final ModelPart bl3;

	public ModelWormwoodBoar(ModelPart root) {
		super(root);
		this.boar = root.getChild("boar");
		this.body = this.boar.getChild("body");
		this.head = this.body.getChild("head");
		this.tail = this.body.getChild("tail");
		this.fr = this.boar.getChild("fr");
		this.fr2 = this.fr.getChild("fr2");
		this.fr3 = this.fr2.getChild("fr3");
		this.fl = this.boar.getChild("fl");
		this.fl2 = this.fl.getChild("fl2");
		this.fl3 = this.fl2.getChild("fl3");
		this.br = this.boar.getChild("br");
		this.br2 = this.br.getChild("br2");
		this.br3 = this.br2.getChild("br3");
		this.bl = this.boar.getChild("bl");
		this.bl2 = this.bl.getChild("bl2");
		this.bl3 = this.bl2.getChild("bl3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition boar = partdefinition.addOrReplaceChild("boar", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = boar.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -6.0F, -8.0F, 9.0F, 10.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(36, 0).addBox(-4.0F, -5.0F, 1.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(68, 0)
						.addBox(-1.5F, -9.0F, -7.0F, 3.0F, 4.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(92, 40).addBox(-1.0F, -6.0F, 8.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(118, 19)
						.addBox(4.0F, -3.0F, -5.0F, 1.0F, 3.0F, 3.0F, new CubeDeformation(-0.1F)).texOffs(96, 32).addBox(-5.0F, 0.0F, -1.0F, 1.0F, 3.0F, 3.0F, new CubeDeformation(-0.1F)).texOffs(104, 32)
						.addBox(3.4F, -2.0F, 4.0F, 1.0F, 3.0F, 3.0F, new CubeDeformation(-0.1F)).texOffs(112, 32).addBox(-4.6F, -4.0F, 3.0F, 1.0F, 3.0F, 3.0F, new CubeDeformation(-0.1F)),
				PartPose.offset(0.0F, -10.0F, 0.0F));
		PartDefinition body_r1 = body.addOrReplaceChild("body_r1", CubeListBuilder.create().texOffs(52, 40).addBox(-0.5F, -3.0F, 0.0F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -8.0F, -6.0F, -0.4538F, 0.0F, 0.0F));
		PartDefinition body_r2 = body.addOrReplaceChild("body_r2", CubeListBuilder.create().texOffs(58, 40).addBox(-0.5F, -2.4F, 0.0F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -8.0F, -3.0F, -0.4538F, 0.0F, 0.0F));
		PartDefinition body_r3 = body.addOrReplaceChild("body_r3", CubeListBuilder.create().texOffs(64, 40).addBox(-0.5F, -1.8F, 0.0F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, -0.4538F, 0.0F, 0.0F));
		PartDefinition body_r4 = body.addOrReplaceChild("body_r4", CubeListBuilder.create().texOffs(70, 40).addBox(-0.5F, -1.2F, 0.0F, 1.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -8.0F, 3.0F, -0.4538F, 0.0F, 0.0F));
		PartDefinition head = body.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(98, 0).addBox(-3.5F, -4.0F, -6.0F, 7.0F, 7.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(72, 19).addBox(-2.5F, -1.0F, -11.0F, 5.0F, 4.0F, 6.0F, new CubeDeformation(0.06F)).texOffs(4, 40)
						.addBox(-2.5F, -1.4F, -11.6F, 5.0F, 4.0F, 1.0F, new CubeDeformation(0.12F)).texOffs(110, 40).addBox(-1.6F, 0.0F, -11.9F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(114, 40)
						.addBox(0.6F, 0.0F, -11.9F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(98, 40).addBox(-3.2F, -2.4F, -6.6F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(104, 40)
						.addBox(1.2F, -2.4F, -6.6F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -7.4F, 0.2094F, 0.0F, 0.0F));
		PartDefinition head_r5 = head.addOrReplaceChild("head_r5", CubeListBuilder.create().texOffs(16, 40).addBox(-0.5F, -0.6F, -3.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.6F, 2.0F, -7.0F, 0.0F, 0.4189F, 0.0F));
		PartDefinition head_r6 = head.addOrReplaceChild("head_r6", CubeListBuilder.create().texOffs(120, 32).addBox(-0.7F, -5.0F, -0.4F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.6F, 2.0F, -10.0F, 0.2793F, 0.0F, -0.2443F));
		PartDefinition head_r7 = head.addOrReplaceChild("head_r7", CubeListBuilder.create().texOffs(84, 40).addBox(-0.7F, -2.6F, -0.6F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.6F, -0.4F, -7.0F, 0.4189F, 0.0F, -0.384F));
		PartDefinition head_r8 = head.addOrReplaceChild("head_r8", CubeListBuilder.create().texOffs(36, 40).addBox(-1.5F, -2.8F, -0.4F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.0F, -3.6F, -2.0F, -0.3491F, 0.0F, -0.4538F));
		PartDefinition head_r9 = head.addOrReplaceChild("head_r9", CubeListBuilder.create().texOffs(26, 40).addBox(-0.5F, -0.6F, -3.0F, 1.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.6F, 2.0F, -7.0F, 0.0F, -0.4189F, 0.0F));
		PartDefinition head_r10 = head.addOrReplaceChild("head_r10", CubeListBuilder.create().texOffs(124, 32).addBox(-0.3F, -5.0F, -0.4F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.6F, 2.0F, -10.0F, 0.2793F, 0.0F, 0.2443F));
		PartDefinition head_r11 = head.addOrReplaceChild("head_r11", CubeListBuilder.create().texOffs(88, 40).addBox(-0.3F, -2.6F, -0.6F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.6F, -0.4F, -7.0F, 0.4189F, 0.0F, 0.384F));
		PartDefinition head_r12 = head.addOrReplaceChild("head_r12", CubeListBuilder.create().texOffs(44, 40).addBox(-1.5F, -2.8F, -0.4F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.0F, -3.6F, -2.0F, -0.3491F, 0.0F, 0.4538F));
		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(76, 40).addBox(-1.0F, 4.6F, 1.4F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -4.0F, 9.0F));
		PartDefinition tail_r13 = tail.addOrReplaceChild("tail_r13", CubeListBuilder.create().texOffs(0, 40).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.4189F, 0.0F, 0.0F));
		PartDefinition fr = boar.addOrReplaceChild("fr", CubeListBuilder.create().texOffs(0, 19).addBox(-2.0F, -2.0F, -2.5F, 4.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, -8.0F, -5.0F, 0.5942F, 0.0F, 0.0F));
		PartDefinition fr2 = fr.addOrReplaceChild("fr2", CubeListBuilder.create().texOffs(94, 19).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, -1.3694F, 0.0F, 0.0F));
		PartDefinition fr3 = fr2.addOrReplaceChild("fr3", CubeListBuilder.create().texOffs(24, 32).addBox(-2.0F, -1.0F, -3.0F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.7752F, 0.0F, 0.0F));
		PartDefinition fl = boar.addOrReplaceChild("fl", CubeListBuilder.create().texOffs(18, 19).addBox(-2.0F, -2.0F, -2.5F, 4.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, -8.0F, -5.0F, 0.5942F, 0.0F, 0.0F));
		PartDefinition fl2 = fl.addOrReplaceChild("fl2", CubeListBuilder.create().texOffs(106, 19).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, -1.3694F, 0.0F, 0.0F));
		PartDefinition fl3 = fl2.addOrReplaceChild("fl3", CubeListBuilder.create().texOffs(42, 32).addBox(-2.0F, -1.0F, -3.0F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, 0.7752F, 0.0F, 0.0F));
		PartDefinition br = boar.addOrReplaceChild("br", CubeListBuilder.create().texOffs(36, 19).addBox(-2.0F, -2.0F, -2.5F, 4.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.0F, -8.0F, 6.0F, -0.5942F, 0.0F, 0.0F));
		PartDefinition br2 = br.addOrReplaceChild("br2", CubeListBuilder.create().texOffs(0, 32).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 1.3694F, 0.0F, 0.0F));
		PartDefinition br3 = br2.addOrReplaceChild("br3", CubeListBuilder.create().texOffs(60, 32).addBox(-2.0F, -1.0F, -3.0F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.7752F, 0.0F, 0.0F));
		PartDefinition bl = boar.addOrReplaceChild("bl", CubeListBuilder.create().texOffs(54, 19).addBox(-2.0F, -2.0F, -2.5F, 4.0F, 8.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.0F, -8.0F, 6.0F, -0.5942F, 0.0F, 0.0F));
		PartDefinition bl2 = bl.addOrReplaceChild("bl2", CubeListBuilder.create().texOffs(12, 32).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 5.0F, 0.0F, 1.3694F, 0.0F, 0.0F));
		PartDefinition bl3 = bl2.addOrReplaceChild("bl3", CubeListBuilder.create().texOffs(78, 32).addBox(-2.0F, -1.0F, -3.0F, 4.0F, 2.0F, 5.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, 4.0F, 0.0F, -0.7752F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.head.yRot += netHeadYaw * 0.00873F;
		this.head.xRot += headPitch * 0.00873F;
	}

}