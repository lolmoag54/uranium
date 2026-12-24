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
public class ModelAshmane extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_ashmane"), "main");
	public final ModelPart horse;
	public final ModelPart body;
	public final ModelPart neck;
	public final ModelPart head;
	public final ModelPart mane0;
	public final ModelPart mane1;
	public final ModelPart mane2;
	public final ModelPart mane3;
	public final ModelPart mane4;
	public final ModelPart mane5;
	public final ModelPart tail;
	public final ModelPart tail2;
	public final ModelPart tail3;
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

	public ModelAshmane(ModelPart root) {
		super(root);
		this.horse = root.getChild("horse");
		this.body = this.horse.getChild("body");
		this.neck = this.body.getChild("neck");
		this.head = this.neck.getChild("head");
		this.mane0 = this.neck.getChild("mane0");
		this.mane1 = this.neck.getChild("mane1");
		this.mane2 = this.neck.getChild("mane2");
		this.mane3 = this.neck.getChild("mane3");
		this.mane4 = this.neck.getChild("mane4");
		this.mane5 = this.neck.getChild("mane5");
		this.tail = this.body.getChild("tail");
		this.tail2 = this.tail.getChild("tail2");
		this.tail3 = this.tail2.getChild("tail3");
		this.fr = this.horse.getChild("fr");
		this.fr2 = this.fr.getChild("fr2");
		this.fr3 = this.fr2.getChild("fr3");
		this.fl = this.horse.getChild("fl");
		this.fl2 = this.fl.getChild("fl2");
		this.fl3 = this.fl2.getChild("fl3");
		this.br = this.horse.getChild("br");
		this.br2 = this.br.getChild("br2");
		this.br3 = this.br2.getChild("br3");
		this.bl = this.horse.getChild("bl");
		this.bl2 = this.bl.getChild("bl2");
		this.bl3 = this.bl2.getChild("bl3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition horse = partdefinition.addOrReplaceChild("horse", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = horse.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.5F, -5.0F, -10.0F, 9.0F, 10.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(70, 0).addBox(-4.0F, -4.6F, 0.0F, 8.0F, 9.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(42, 20)
						.addBox(-4.5F, -5.0F, 6.0F, 9.0F, 9.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(100, 35).addBox(-4.7F, -2.0F, -7.0F, 1.0F, 4.0F, 3.0F, new CubeDeformation(-0.1F)).texOffs(80, 35)
						.addBox(-4.5F, -1.0F, 3.0F, 1.0F, 3.0F, 4.0F, new CubeDeformation(-0.1F)).texOffs(102, 45).addBox(-4.9F, 0.0F, 8.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(108, 35)
						.addBox(3.7F, -2.0F, -7.0F, 1.0F, 4.0F, 3.0F, new CubeDeformation(-0.1F)).texOffs(90, 35).addBox(3.5F, -1.0F, 3.0F, 1.0F, 3.0F, 4.0F, new CubeDeformation(-0.1F)).texOffs(108, 45)
						.addBox(3.9F, 0.0F, 8.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -19.0F, 0.0F));
		PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(38, 0).addBox(-2.0F, -4.0F, -10.0F, 4.0F, 7.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.0F, -8.0F, -0.5934F, 0.0F, 0.0F));
		PartDefinition head = neck.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(70, 20).addBox(-2.5F, -3.0F, -5.0F, 5.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(94, 20).addBox(-2.0F, -1.4F, -10.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.06F)).texOffs(94, 45)
						.addBox(-1.5F, -1.0F, -10.6F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(114, 45).addBox(-2.9F, -1.6F, -3.4F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(120, 45)
						.addBox(1.9F, -1.6F, -3.4F, 1.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(122, 20).addBox(-2.4F, -6.0F, 0.4F, 2.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(88, 45)
						.addBox(0.4F, -6.0F, 0.4F, 2.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(52, 35).addBox(-0.5F, -3.6F, -7.0F, 1.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, -9.6F, 1.117F, 0.0F, 0.0F));
		PartDefinition mane0 = neck.addOrReplaceChild("mane0", CubeListBuilder.create().texOffs(116, 35).addBox(-0.5F, -4.0F, -1.0F, 1.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.6F, -9.0F, 0.3491F, 0.0F, 0.0F));
		PartDefinition mane1 = neck.addOrReplaceChild("mane1", CubeListBuilder.create().texOffs(0, 45).addBox(-0.5F, -4.0F, -1.0F, 1.0F, 4.0F, 3.0F, new CubeDeformation(0.06F)), PartPose.offsetAndRotation(0.0F, -3.6F, -6.9F, 0.3491F, 0.0F, 0.0F));
		PartDefinition mane2 = neck.addOrReplaceChild("mane2", CubeListBuilder.create().texOffs(8, 45).addBox(-0.5F, -4.0F, -1.0F, 1.0F, 4.0F, 3.0F, new CubeDeformation(0.12F)), PartPose.offsetAndRotation(0.0F, -3.6F, -4.8F, 0.3491F, 0.0F, 0.0F));
		PartDefinition mane3 = neck.addOrReplaceChild("mane3", CubeListBuilder.create().texOffs(16, 45).addBox(-0.5F, -4.0F, -1.0F, 1.0F, 4.0F, 3.0F, new CubeDeformation(0.18F)), PartPose.offsetAndRotation(0.0F, -3.6F, -2.7F, 0.3491F, 0.0F, 0.0F));
		PartDefinition mane4 = neck.addOrReplaceChild("mane4", CubeListBuilder.create().texOffs(24, 45).addBox(-0.5F, -3.0F, -1.0F, 1.0F, 3.0F, 3.0F, new CubeDeformation(0.24F)), PartPose.offsetAndRotation(0.0F, -3.6F, -0.6F, 0.3491F, 0.0F, 0.0F));
		PartDefinition mane5 = neck.addOrReplaceChild("mane5", CubeListBuilder.create().texOffs(32, 45).addBox(-0.5F, -3.0F, -1.0F, 1.0F, 3.0F, 3.0F, new CubeDeformation(0.3F)), PartPose.offsetAndRotation(0.0F, -3.6F, 1.5F, 0.3491F, 0.0F, 0.0F));
		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(66, 35).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.0F, 10.6F, -0.6981F, 0.0F, 0.0F));
		PartDefinition tail2 = tail.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(0, 35).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 7.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 4.6F, -0.4538F, 0.0F, 0.0F));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3", CubeListBuilder.create().texOffs(36, 35).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 0.0F, 6.6F, -0.1745F, 0.0F, 0.0F));
		PartDefinition fr = horse.addOrReplaceChild("fr", CubeListBuilder.create().texOffs(102, 0).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.8F, -16.0F, -7.0F, 0.0483F, 0.0F, 0.0F));
		PartDefinition fr2 = fr.addOrReplaceChild("fr2", CubeListBuilder.create().texOffs(116, 0).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, -0.1035F, 0.0F, 0.0F));
		PartDefinition fr3 = fr2.addOrReplaceChild("fr3", CubeListBuilder.create().texOffs(40, 45).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0552F, 0.0F, 0.0F));
		PartDefinition fl = horse.addOrReplaceChild("fl", CubeListBuilder.create().texOffs(0, 20).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.8F, -16.0F, -7.0F, 0.0483F, 0.0F, 0.0F));
		PartDefinition fl2 = fl.addOrReplaceChild("fl2", CubeListBuilder.create().texOffs(114, 20).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, -0.1035F, 0.0F, 0.0F));
		PartDefinition fl3 = fl2.addOrReplaceChild("fl3", CubeListBuilder.create().texOffs(52, 45).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0552F, 0.0F, 0.0F));
		PartDefinition br = horse.addOrReplaceChild("br", CubeListBuilder.create().texOffs(14, 20).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.8F, -16.0F, 8.0F, -0.0483F, 0.0F, 0.0F));
		PartDefinition br2 = br.addOrReplaceChild("br2", CubeListBuilder.create().texOffs(20, 35).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.1035F, 0.0F, 0.0F));
		PartDefinition br3 = br2.addOrReplaceChild("br3", CubeListBuilder.create().texOffs(64, 45).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.0552F, 0.0F, 0.0F));
		PartDefinition bl = horse.addOrReplaceChild("bl", CubeListBuilder.create().texOffs(28, 20).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.8F, -16.0F, 8.0F, -0.0483F, 0.0F, 0.0F));
		PartDefinition bl2 = bl.addOrReplaceChild("bl2", CubeListBuilder.create().texOffs(28, 35).addBox(-1.0F, -1.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 8.0F, 0.0F, 0.1035F, 0.0F, 0.0F));
		PartDefinition bl3 = bl2.addOrReplaceChild("bl3", CubeListBuilder.create().texOffs(76, 45).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.0552F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 128);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.neck.yRot += netHeadYaw * 0.00524F;
		this.neck.xRot += headPitch * 0.00524F;
	}

}