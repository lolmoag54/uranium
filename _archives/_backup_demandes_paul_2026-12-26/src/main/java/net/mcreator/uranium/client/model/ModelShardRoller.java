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
public class ModelShardRoller extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_shard_roller"), "main");
	public final ModelPart shard;
	public final ModelPart ball;
	public final ModelPart c0;
	public final ModelPart c1;
	public final ModelPart c2;
	public final ModelPart c3;
	public final ModelPart c4;
	public final ModelPart c5;
	public final ModelPart c6;
	public final ModelPart c8;
	public final ModelPart c9;
	public final ModelPart c10;
	public final ModelPart c11;
	public final ModelPart c13;
	public final ModelPart c14;
	public final ModelPart c15;
	public final ModelPart c16;
	public final ModelPart c17;
	public final ModelPart c18;
	public final ModelPart c19;

	public ModelShardRoller(ModelPart root) {
		super(root);
		this.shard = root.getChild("shard");
		this.ball = this.shard.getChild("ball");
		this.c0 = this.ball.getChild("c0");
		this.c1 = this.ball.getChild("c1");
		this.c2 = this.ball.getChild("c2");
		this.c3 = this.ball.getChild("c3");
		this.c4 = this.ball.getChild("c4");
		this.c5 = this.ball.getChild("c5");
		this.c6 = this.ball.getChild("c6");
		this.c8 = this.ball.getChild("c8");
		this.c9 = this.ball.getChild("c9");
		this.c10 = this.ball.getChild("c10");
		this.c11 = this.ball.getChild("c11");
		this.c13 = this.ball.getChild("c13");
		this.c14 = this.ball.getChild("c14");
		this.c15 = this.ball.getChild("c15");
		this.c16 = this.ball.getChild("c16");
		this.c17 = this.ball.getChild("c17");
		this.c18 = this.ball.getChild("c18");
		this.c19 = this.ball.getChild("c19");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition shard = partdefinition.addOrReplaceChild("shard", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition ball = shard.addOrReplaceChild("ball",
				CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -4.0F, -4.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(64, 0).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 10.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(88, 0)
						.addBox(-5.0F, -3.0F, -3.0F, 10.0F, 6.0F, 6.0F, new CubeDeformation(0.06F)).texOffs(32, 0).addBox(-3.0F, -3.0F, -5.0F, 6.0F, 6.0F, 10.0F, new CubeDeformation(0.12F)).texOffs(36, 27)
						.addBox(-2.0F, -1.6F, -5.6F, 4.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -7.0F, 0.0F));
		PartDefinition c0 = ball.addOrReplaceChild("c0",
				CubeListBuilder.create().texOffs(84, 16).addBox(-1.5F, -5.0F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(124, 16).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.0961F, 3.8F, 0.5988F, -0.1503F, 0.0F, 2.8608F));
		PartDefinition c1 = ball.addOrReplaceChild("c1",
				CubeListBuilder.create().texOffs(120, 0).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(46, 27).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.0459F, 3.4F, 0.5042F, -0.1264F, 0.0F, -2.5999F));
		PartDefinition c2 = ball.addOrReplaceChild("c2",
				CubeListBuilder.create().texOffs(36, 16).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(50, 27).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.4666F, 3.0F, -2.2021F, 0.583F, 0.0F, 2.6869F));
		PartDefinition c3 = ball.addOrReplaceChild("c3",
				CubeListBuilder.create().texOffs(96, 16).addBox(-1.5F, -5.0F, -1.5F, 3.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(54, 27).addBox(-0.5F, -6.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.4666F, 2.6F, 3.0037F, -0.8495F, 0.0F, 2.964F));
		PartDefinition c4 = ball.addOrReplaceChild("c4",
				CubeListBuilder.create().texOffs(20, 27).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(58, 27).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.6079F, 2.2F, -2.0877F, 0.5491F, 0.0F, -2.2715F));
		PartDefinition c5 = ball.addOrReplaceChild("c5",
				CubeListBuilder.create().texOffs(108, 16).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(62, 27).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.5642F, 1.8F, -0.2376F, 0.0594F, 0.0F, 2.0385F));
		PartDefinition c6 = ball.addOrReplaceChild("c6",
				CubeListBuilder.create().texOffs(12, 16).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 7.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(66, 27).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.5884F, 1.4F, 2.7093F, -0.7441F, 0.0F, -2.0666F));
		PartDefinition c8 = ball.addOrReplaceChild("c8",
				CubeListBuilder.create().texOffs(44, 16).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(70, 27).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.6097F, 0.6F, 2.9714F, -0.8373F, 0.0F, 1.7968F));
		PartDefinition c9 = ball.addOrReplaceChild("c9",
				CubeListBuilder.create().texOffs(24, 16).addBox(-1.5F, -6.0F, -1.5F, 3.0F, 7.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(74, 27).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.9715F, 0.2F, -0.4326F, 0.1084F, 0.0F, -1.6211F));
		PartDefinition c10 = ball.addOrReplaceChild("c10",
				CubeListBuilder.create().texOffs(116, 16).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(78, 27).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.2207F, -0.2F, -2.3638F, 0.6322F, 0.0F, 1.5088F));
		PartDefinition c11 = ball.addOrReplaceChild("c11",
				CubeListBuilder.create().texOffs(52, 16).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(82, 27).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-0.7703F, -0.6F, 3.879F, -1.3242F, 0.0F, -0.909F));
		PartDefinition c13 = ball.addOrReplaceChild("c13",
				CubeListBuilder.create().texOffs(60, 16).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(86, 27).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.5974F, -1.4F, 1.0483F, -0.2652F, 0.0F, 1.1997F));
		PartDefinition c14 = ball.addOrReplaceChild("c14",
				CubeListBuilder.create().texOffs(68, 16).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(90, 27).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.2038F, -1.8F, 1.5797F, -0.406F, 0.0F, -1.0589F));
		PartDefinition c15 = ball.addOrReplaceChild("c15",
				CubeListBuilder.create().texOffs(0, 16).addBox(-1.5F, -7.0F, -1.5F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(94, 27).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.2114F, -2.2F, -3.1133F, 0.892F, 0.0F, 0.5033F));
		PartDefinition c16 = ball.addOrReplaceChild("c16",
				CubeListBuilder.create().texOffs(0, 27).addBox(-1.0F, -6.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(98, 27).addBox(-0.5F, -7.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.1008F, -2.6F, 2.8334F, -0.7872F, 0.0F, 0.4005F));
		PartDefinition c17 = ball.addOrReplaceChild("c17",
				CubeListBuilder.create().texOffs(76, 16).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 8.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(102, 27).addBox(-0.5F, -8.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.3724F, -3.0F, -1.1713F, 0.2972F, 0.0F, -0.6691F));
		PartDefinition c18 = ball.addOrReplaceChild("c18",
				CubeListBuilder.create().texOffs(8, 27).addBox(-1.5F, -4.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(106, 27).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.0233F, -3.4F, -0.5884F, 0.1476F, 0.0F, 0.5368F));
		PartDefinition c19 = ball.addOrReplaceChild("c19",
				CubeListBuilder.create().texOffs(28, 27).addBox(-1.0F, -4.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(110, 27).addBox(-0.5F, -5.0F, -0.5F, 1.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-0.6487F, -3.8F, 1.0673F, -0.2701F, 0.0F, -0.1691F));
		return LayerDefinition.create(meshdefinition, 128, 64);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}