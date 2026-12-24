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
public class ModelIsotopeHound extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_isotope_hound"), "main");
	public final ModelPart hound;
	public final ModelPart body;
	public final ModelPart neck;
	public final ModelPart head;
	public final ModelPart jaw_r;
	public final ModelPart jaw_l;
	public final ModelPart tongue;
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

	public ModelIsotopeHound(ModelPart root) {
		super(root);
		this.hound = root.getChild("hound");
		this.body = this.hound.getChild("body");
		this.neck = this.body.getChild("neck");
		this.head = this.neck.getChild("head");
		this.jaw_r = this.head.getChild("jaw_r");
		this.jaw_l = this.head.getChild("jaw_l");
		this.tongue = this.head.getChild("tongue");
		this.tail = this.body.getChild("tail");
		this.tail2 = this.tail.getChild("tail2");
		this.tail3 = this.tail2.getChild("tail3");
		this.fr = this.hound.getChild("fr");
		this.fr2 = this.fr.getChild("fr2");
		this.fr3 = this.fr2.getChild("fr3");
		this.fl = this.hound.getChild("fl");
		this.fl2 = this.fl.getChild("fl2");
		this.fl3 = this.fl2.getChild("fl3");
		this.br = this.hound.getChild("br");
		this.br2 = this.br.getChild("br2");
		this.br3 = this.br2.getChild("br3");
		this.bl = this.hound.getChild("bl");
		this.bl2 = this.bl.getChild("bl2");
		this.bl3 = this.bl2.getChild("bl3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition hound = partdefinition.addOrReplaceChild("hound", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = hound.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -5.0F, -9.0F, 8.0F, 9.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(32, 0).addBox(-3.0F, -4.0F, -1.0F, 6.0F, 7.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(28, 17)
						.addBox(-3.5F, -4.6F, 6.0F, 7.0F, 7.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(52, 30).addBox(-3.0F, -6.4F, -8.5F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(104, 17)
						.addBox(-2.0F, -5.6F, -3.0F, 4.0F, 2.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(76, 17).addBox(-4.2F, -3.0F, -8.0F, 1.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(90, 17)
						.addBox(3.2F, -3.0F, -8.0F, 1.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -14.0F, 0.0F));
		PartDefinition body_r1 = body.addOrReplaceChild("body_r1", CubeListBuilder.create().texOffs(122, 30).addBox(-0.9F, -0.6F, -0.6F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.0F, -3.0F, -8.0F, -0.1396F, 0.0F, -0.0698F));
		PartDefinition body_r2 = body.addOrReplaceChild("body_r2", CubeListBuilder.create().texOffs(50, 39).addBox(-0.9F, -0.6F, 1.3F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.0F, -3.0F, -8.0F, -0.1396F, 0.0F, -0.0698F));
		PartDefinition body_r3 = body.addOrReplaceChild("body_r3", CubeListBuilder.create().texOffs(54, 39).addBox(-0.9F, -0.6F, 3.2F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.0F, -3.0F, -8.0F, -0.1396F, 0.0F, -0.0698F));
		PartDefinition body_r4 = body.addOrReplaceChild("body_r4", CubeListBuilder.create().texOffs(58, 39).addBox(-0.9F, -0.6F, 5.1F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.0F, -3.0F, -8.0F, -0.1396F, 0.0F, -0.0698F));
		PartDefinition body_r5 = body.addOrReplaceChild("body_r5", CubeListBuilder.create().texOffs(62, 39).addBox(-0.1F, -0.6F, -0.6F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.0F, -3.0F, -8.0F, -0.1396F, 0.0F, 0.0698F));
		PartDefinition body_r6 = body.addOrReplaceChild("body_r6", CubeListBuilder.create().texOffs(66, 39).addBox(-0.1F, -0.6F, 1.3F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.0F, -3.0F, -8.0F, -0.1396F, 0.0F, 0.0698F));
		PartDefinition body_r7 = body.addOrReplaceChild("body_r7", CubeListBuilder.create().texOffs(70, 39).addBox(-0.1F, -0.6F, 3.2F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.0F, -3.0F, -8.0F, -0.1396F, 0.0F, 0.0698F));
		PartDefinition body_r8 = body.addOrReplaceChild("body_r8", CubeListBuilder.create().texOffs(74, 39).addBox(-0.1F, -0.6F, 5.1F, 1.0F, 7.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.0F, -3.0F, -8.0F, -0.1396F, 0.0F, 0.0698F));
		PartDefinition body_r9 = body.addOrReplaceChild("body_r9", CubeListBuilder.create().texOffs(92, 39).addBox(-1.4F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -5.0F, -6.0F, -0.4189F, 0.0F, -0.1745F));
		PartDefinition body_r10 = body.addOrReplaceChild("body_r10", CubeListBuilder.create().texOffs(118, 0).addBox(-0.5F, -6.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -5.0F, -3.4F, -0.4189F, 0.0F, 0.1745F));
		PartDefinition body_r11 = body.addOrReplaceChild("body_r11", CubeListBuilder.create().texOffs(114, 30).addBox(-1.4F, -5.0F, -1.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -5.0F, -0.6F, -0.4189F, 0.0F, -0.1745F));
		PartDefinition body_r12 = body.addOrReplaceChild("body_r12", CubeListBuilder.create().texOffs(100, 39).addBox(-0.5F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -5.0F, 2.4F, -0.4189F, 0.0F, 0.1745F));
		PartDefinition body_r13 = body.addOrReplaceChild("body_r13", CubeListBuilder.create().texOffs(108, 47).addBox(-1.4F, -3.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -5.0F, 5.2F, -0.4189F, 0.0F, -0.1745F));
		PartDefinition body_r14 = body.addOrReplaceChild("body_r14", CubeListBuilder.create().texOffs(116, 47).addBox(-0.5F, -3.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -5.0F, 8.0F, -0.4189F, 0.0F, 0.1745F));
		PartDefinition neck = body.addOrReplaceChild("neck",
				CubeListBuilder.create().texOffs(60, 0).addBox(-2.5F, -3.0F, -6.0F, 5.0F, 6.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(76, 30).addBox(-2.0F, -4.0F, -4.0F, 4.0F, 2.0F, 6.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, -2.6F, -8.0F, -0.384F, 0.0F, 0.0F));
		PartDefinition head = neck.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(52, 17).addBox(-3.0F, -4.0F, -5.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(0, 30).addBox(-2.0F, -2.2F, -10.0F, 4.0F, 3.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(68, 53)
						.addBox(-1.0F, -2.8F, -10.4F, 2.0F, 1.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(0, 47).addBox(-1.5F, -3.2F, -9.0F, 3.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(108, 39)
						.addBox(-2.0F, 0.6F, -9.8F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.06F)).texOffs(76, 53).addBox(1.4F, -3.2F, -5.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(82, 53)
						.addBox(-3.2F, -3.4F, -5.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(88, 53).addBox(-2.6F, -1.2F, -5.5F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -0.6F, -5.6F, 0.4189F, 0.0F, 0.0F));
		PartDefinition head_r15 = head.addOrReplaceChild("head_r15", CubeListBuilder.create().texOffs(0, 53).addBox(-1.0F, -4.0F, -0.6F, 2.0F, 5.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.4F, -4.0F, -1.0F, -0.2443F, 0.0F, -0.2793F));
		PartDefinition head_r16 = head.addOrReplaceChild("head_r16", CubeListBuilder.create().texOffs(62, 53).addBox(-0.8F, -2.0F, -0.6F, 2.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.4F, -4.0F, -1.0F, -0.3491F, 0.0F, 0.384F));
		PartDefinition head_r17 = head.addOrReplaceChild("head_r17", CubeListBuilder.create().texOffs(124, 47).addBox(-0.5F, -3.0F, 0.0F, 1.0F, 4.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -4.0F, -3.0F, -0.5236F, 0.0F, 0.0F));
		PartDefinition jaw_r = head.addOrReplaceChild("jaw_r",
				CubeListBuilder.create().texOffs(96, 30).addBox(-2.0F, 0.0F, -6.0F, 2.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(72, 47).addBox(-1.2F, -1.0F, -5.8F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.6F, -3.6F, 0.1745F, 0.1047F, 0.0F));
		PartDefinition jaw_l = head.addOrReplaceChild("jaw_l",
				CubeListBuilder.create().texOffs(0, 39).addBox(0.0F, 0.0F, -6.0F, 2.0F, 1.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(84, 47).addBox(0.2F, -1.0F, -5.8F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.6F, -3.6F, 0.1745F, -0.1047F, 0.0F));
		PartDefinition tongue = head.addOrReplaceChild("tongue", CubeListBuilder.create().texOffs(78, 39).addBox(-0.5F, 0.0F, -6.0F, 1.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, 1.0F, -4.0F, 0.2793F, 0.0F, 0.0F));
		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create().texOffs(18, 39).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(0.0F, -3.0F, 10.6F, -0.4887F, 0.0F, 0.0F));
		PartDefinition tail2 = tail.addOrReplaceChild("tail2", CubeListBuilder.create().texOffs(34, 39).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F, new CubeDeformation(-0.15F)), PartPose.offsetAndRotation(0.0F, 0.0F, 5.6F, 0.2793F, 0.0F, 0.0F));
		PartDefinition tail3 = tail2.addOrReplaceChild("tail3",
				CubeListBuilder.create().texOffs(96, 47).addBox(-0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(54, 53).addBox(-1.0F, -1.0F, 4.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 5.6F, 0.3491F, 0.0F, 0.0F));
		PartDefinition fr = hound.addOrReplaceChild("fr", CubeListBuilder.create().texOffs(0, 17).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-3.2F, -13.0F, -6.0F, 0.3639F, 0.0F, 0.0F));
		PartDefinition fr2 = fr.addOrReplaceChild("fr2",
				CubeListBuilder.create().texOffs(20, 30).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(6, 53).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.7921F, 0.0F, 0.0F));
		PartDefinition fr3 = fr2.addOrReplaceChild("fr3",
				CubeListBuilder.create().texOffs(16, 47).addBox(-1.5F, -1.0F, -3.0F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(92, 53).addBox(-1.6F, 0.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(96, 53)
						.addBox(-0.5F, 0.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(100, 53).addBox(0.6F, 0.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.4282F, 0.0F, 0.0F));
		PartDefinition fl = hound.addOrReplaceChild("fl", CubeListBuilder.create().texOffs(14, 17).addBox(-1.5F, -2.0F, -2.0F, 3.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(3.2F, -13.0F, -6.0F, 0.3639F, 0.0F, 0.0F));
		PartDefinition fl2 = fl.addOrReplaceChild("fl2",
				CubeListBuilder.create().texOffs(28, 30).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(18, 53).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, -0.7921F, 0.0F, 0.0F));
		PartDefinition fl3 = fl2.addOrReplaceChild("fl3",
				CubeListBuilder.create().texOffs(30, 47).addBox(-1.5F, -1.0F, -3.0F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(104, 53).addBox(-1.6F, 0.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(108, 53)
						.addBox(-0.5F, 0.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(112, 53).addBox(0.6F, 0.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, 0.4282F, 0.0F, 0.0F));
		PartDefinition br = hound.addOrReplaceChild("br", CubeListBuilder.create().texOffs(86, 0).addBox(-1.5F, -2.0F, -2.5F, 3.0F, 9.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(-2.8F, -13.0F, 8.0F, -0.3639F, 0.0F, 0.0F));
		PartDefinition br2 = br.addOrReplaceChild("br2",
				CubeListBuilder.create().texOffs(36, 30).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(30, 53).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.7921F, 0.0F, 0.0F));
		PartDefinition br3 = br2.addOrReplaceChild("br3",
				CubeListBuilder.create().texOffs(44, 47).addBox(-1.5F, -1.0F, -3.0F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(116, 53).addBox(-1.6F, 0.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(120, 53)
						.addBox(-0.5F, 0.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(124, 53).addBox(0.6F, 0.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.4282F, 0.0F, 0.0F));
		PartDefinition bl = hound.addOrReplaceChild("bl", CubeListBuilder.create().texOffs(102, 0).addBox(-1.5F, -2.0F, -2.5F, 3.0F, 9.0F, 5.0F, new CubeDeformation(0.0F)), PartPose.offsetAndRotation(2.8F, -13.0F, 8.0F, -0.3639F, 0.0F, 0.0F));
		PartDefinition bl2 = bl.addOrReplaceChild("bl2",
				CubeListBuilder.create().texOffs(44, 30).addBox(-1.0F, -0.5F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(42, 53).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.7921F, 0.0F, 0.0F));
		PartDefinition bl3 = bl2.addOrReplaceChild("bl3",
				CubeListBuilder.create().texOffs(58, 47).addBox(-1.5F, -1.0F, -3.0F, 3.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(0, 59).addBox(-1.6F, 0.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(4, 59)
						.addBox(-0.5F, 0.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)).texOffs(8, 59).addBox(0.6F, 0.0F, -4.0F, 1.0F, 1.0F, 1.0F, new CubeDeformation(-0.1F)),
				PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, -0.4282F, 0.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 96);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.neck.yRot += netHeadYaw * 0.00698F;
		this.neck.xRot += headPitch * 0.00698F;
		this.head.yRot += netHeadYaw * 0.00873F;
		this.head.xRot += headPitch * 0.00873F;
	}

}