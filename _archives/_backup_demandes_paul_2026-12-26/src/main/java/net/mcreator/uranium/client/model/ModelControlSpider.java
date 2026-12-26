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
public class ModelControlSpider extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_control_spider"), "main");
	public final ModelPart spider;
	public final ModelPart body;
	public final ModelPart abdomen;
	public final ModelPart fang_r;
	public final ModelPart fang_l;
	public final ModelPart leg0_r;
	public final ModelPart leg0_r2;
	public final ModelPart leg0_l;
	public final ModelPart leg0_l2;
	public final ModelPart leg1_r;
	public final ModelPart leg1_r2;
	public final ModelPart leg1_l;
	public final ModelPart leg1_l2;
	public final ModelPart leg2_r;
	public final ModelPart leg2_r2;
	public final ModelPart leg2_l;
	public final ModelPart leg2_l2;
	public final ModelPart leg3_r;
	public final ModelPart leg3_r2;
	public final ModelPart leg3_l;
	public final ModelPart leg3_l2;

	public ModelControlSpider(ModelPart root) {
		super(root);
		this.spider = root.getChild("spider");
		this.body = this.spider.getChild("body");
		this.abdomen = this.body.getChild("abdomen");
		this.fang_r = this.body.getChild("fang_r");
		this.fang_l = this.body.getChild("fang_l");
		this.leg0_r = this.spider.getChild("leg0_r");
		this.leg0_r2 = this.leg0_r.getChild("leg0_r2");
		this.leg0_l = this.spider.getChild("leg0_l");
		this.leg0_l2 = this.leg0_l.getChild("leg0_l2");
		this.leg1_r = this.spider.getChild("leg1_r");
		this.leg1_r2 = this.leg1_r.getChild("leg1_r2");
		this.leg1_l = this.spider.getChild("leg1_l");
		this.leg1_l2 = this.leg1_l.getChild("leg1_l2");
		this.leg2_r = this.spider.getChild("leg2_r");
		this.leg2_r2 = this.leg2_r.getChild("leg2_r2");
		this.leg2_l = this.spider.getChild("leg2_l");
		this.leg2_l2 = this.leg2_l.getChild("leg2_l2");
		this.leg3_r = this.spider.getChild("leg3_r");
		this.leg3_r2 = this.leg3_r.getChild("leg3_r2");
		this.leg3_l = this.spider.getChild("leg3_l");
		this.leg3_l2 = this.leg3_l.getChild("leg3_l2");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition spider = partdefinition.addOrReplaceChild("spider", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = spider.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(40, 0).addBox(-4.0F, -3.0F, -5.0F, 8.0F, 6.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(100, 19).addBox(-3.0F, -4.0F, -4.0F, 6.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(116, 48)
						.addBox(-3.0F, -1.4F, -5.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(122, 48).addBox(1.0F, -1.4F, -5.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(120, 52)
						.addBox(-4.2F, -2.4F, -5.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(124, 52).addBox(3.2F, -2.4F, -5.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(0, 64)
						.addBox(-0.5F, -2.8F, -5.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(4, 64).addBox(-1.6F, 0.6F, -5.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(8, 64)
						.addBox(0.6F, 0.6F, -5.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -20.0F, 0.0F));
		PartDefinition abdomen = body.addOrReplaceChild("abdomen",
				CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -5.0F, 0.0F, 10.0F, 9.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(0, 19).addBox(-4.0F, -6.0F, 1.0F, 8.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(70, 0)
						.addBox(-6.0F, -3.0F, 2.0F, 12.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(106, 0).addBox(-2.0F, -7.0F, 2.0F, 4.0F, 1.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(102, 34)
						.addBox(-1.5F, 3.4F, 3.0F, 3.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, 2.0F, -0.2443F, 0.0F, 0.0F));
		PartDefinition fang_r = body.addOrReplaceChild("fang_r",
				CubeListBuilder.create().texOffs(102, 28).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(124, 28).addBox(-0.5F, 3.6F, -0.8F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-1.6F, 2.0F, -4.6F));
		PartDefinition fang_l = body.addOrReplaceChild("fang_l",
				CubeListBuilder.create().texOffs(110, 28).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(116, 52).addBox(-0.5F, 3.6F, -0.8F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(1.6F, 2.0F, -4.6F));
		PartDefinition leg0_r = spider.addOrReplaceChild("leg0_r", CubeListBuilder.create().texOffs(0, 56).addBox(-14.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.6F, -20.0F, -3.6F, 0.0F, -0.733F, 0.6981F));
		PartDefinition leg0_r2 = leg0_r.addOrReplaceChild("leg0_r2", CubeListBuilder.create().texOffs(0, 40).addBox(-27.0F, -1.0F, -1.0F, 27.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(122, 19)
				.addBox(-26.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)).texOffs(32, 19).addBox(-19.0F, -1.5F, -1.5F, 14.0F, 3.0F, 3.0F, new CubeDeformation(-0.2F)),
				PartPose.offsetAndRotation(-14.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.9548F));
		PartDefinition leg0_l = spider.addOrReplaceChild("leg0_l", CubeListBuilder.create().texOffs(32, 56).addBox(0.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.6F, -20.0F, -3.6F, 0.0F, 0.733F, -0.6981F));
		PartDefinition leg0_l2 = leg0_l.addOrReplaceChild("leg0_l2", CubeListBuilder.create().texOffs(58, 40).addBox(0.0F, -1.0F, -1.0F, 27.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(118, 28)
				.addBox(25.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)).texOffs(66, 19).addBox(5.0F, -1.5F, -1.5F, 14.0F, 3.0F, 3.0F, new CubeDeformation(-0.2F)),
				PartPose.offsetAndRotation(14.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.9548F));
		PartDefinition leg1_r = spider.addOrReplaceChild("leg1_r", CubeListBuilder.create().texOffs(64, 56).addBox(-14.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.6F, -20.0F, -1.4F, 0.0F, -0.2443F, 0.6981F));
		PartDefinition leg1_r2 = leg1_r.addOrReplaceChild("leg1_r2", CubeListBuilder.create().texOffs(0, 44).addBox(-27.0F, -1.0F, -1.0F, 27.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(114, 34)
				.addBox(-26.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)).texOffs(0, 28).addBox(-19.0F, -1.5F, -1.5F, 14.0F, 3.0F, 3.0F, new CubeDeformation(-0.2F)),
				PartPose.offsetAndRotation(-14.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.9548F));
		PartDefinition leg1_l = spider.addOrReplaceChild("leg1_l", CubeListBuilder.create().texOffs(96, 56).addBox(0.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.6F, -20.0F, -1.4F, 0.0F, 0.2443F, -0.6981F));
		PartDefinition leg1_l2 = leg1_l.addOrReplaceChild("leg1_l2", CubeListBuilder.create().texOffs(58, 44).addBox(0.0F, -1.0F, -1.0F, 27.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(120, 34)
				.addBox(25.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)).texOffs(34, 28).addBox(5.0F, -1.5F, -1.5F, 14.0F, 3.0F, 3.0F, new CubeDeformation(-0.2F)),
				PartPose.offsetAndRotation(14.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.9548F));
		PartDefinition leg2_r = spider.addOrReplaceChild("leg2_r", CubeListBuilder.create().texOffs(0, 60).addBox(-14.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.6F, -20.0F, 0.8F, 0.0F, 0.2443F, 0.6981F));
		PartDefinition leg2_r2 = leg2_r.addOrReplaceChild("leg2_r2", CubeListBuilder.create().texOffs(0, 48).addBox(-27.0F, -1.0F, -1.0F, 27.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(116, 40)
				.addBox(-26.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)).texOffs(68, 28).addBox(-19.0F, -1.5F, -1.5F, 14.0F, 3.0F, 3.0F, new CubeDeformation(-0.2F)),
				PartPose.offsetAndRotation(-14.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.9548F));
		PartDefinition leg2_l = spider.addOrReplaceChild("leg2_l", CubeListBuilder.create().texOffs(32, 60).addBox(0.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.6F, -20.0F, 0.8F, 0.0F, -0.2443F, -0.6981F));
		PartDefinition leg2_l2 = leg2_l.addOrReplaceChild("leg2_l2", CubeListBuilder.create().texOffs(58, 48).addBox(0.0F, -1.0F, -1.0F, 27.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(122, 40)
				.addBox(25.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)).texOffs(0, 34).addBox(5.0F, -1.5F, -1.5F, 14.0F, 3.0F, 3.0F, new CubeDeformation(-0.2F)), PartPose.offsetAndRotation(14.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.9548F));
		PartDefinition leg3_r = spider.addOrReplaceChild("leg3_r", CubeListBuilder.create().texOffs(64, 60).addBox(-14.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(-3.6F, -20.0F, 2.4F, 0.0F, 0.7679F, 0.6981F));
		PartDefinition leg3_r2 = leg3_r.addOrReplaceChild("leg3_r2", CubeListBuilder.create().texOffs(0, 52).addBox(-27.0F, -1.0F, -1.0F, 27.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(116, 44)
				.addBox(-26.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)).texOffs(34, 34).addBox(-19.0F, -1.5F, -1.5F, 14.0F, 3.0F, 3.0F, new CubeDeformation(-0.2F)),
				PartPose.offsetAndRotation(-14.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.9548F));
		PartDefinition leg3_l = spider.addOrReplaceChild("leg3_l", CubeListBuilder.create().texOffs(96, 60).addBox(0.0F, -1.0F, -1.0F, 14.0F, 2.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(3.6F, -20.0F, 2.4F, 0.0F, -0.7679F, -0.6981F));
		PartDefinition leg3_l2 = leg3_l.addOrReplaceChild("leg3_l2", CubeListBuilder.create().texOffs(58, 52).addBox(0.0F, -1.0F, -1.0F, 27.0F, 2.0F, 2.0F, new CubeDeformation(-0.12F)).texOffs(122, 44)
				.addBox(25.5F, -1.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(-0.05F)).texOffs(68, 34).addBox(5.0F, -1.5F, -1.5F, 14.0F, 3.0F, 3.0F, new CubeDeformation(-0.2F)),
				PartPose.offsetAndRotation(14.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.9548F));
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