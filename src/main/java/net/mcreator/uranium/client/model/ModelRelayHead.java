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
public class ModelRelayHead extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_relay_head"), "main");
	public final ModelPart whip;
	public final ModelPart card0;
	public final ModelPart card1;
	public final ModelPart card2;
	public final ModelPart card3;
	public final ModelPart tube;
	public final ModelPart hub;
	public final ModelPart yoke;
	public final ModelPart head;
	public final ModelPart petal0;
	public final ModelPart petal1;
	public final ModelPart petal2;
	public final ModelPart petal3;
	public final ModelPart petal4;
	public final ModelPart petal5;
	public final ModelPart petal6;
	public final ModelPart petal7;
	public final ModelPart ringA;
	public final ModelPart ringA0;
	public final ModelPart ringA1;
	public final ModelPart ringA2;
	public final ModelPart ringA3;
	public final ModelPart ringA4;
	public final ModelPart ringA5;
	public final ModelPart ringA6;
	public final ModelPart ringA7;
	public final ModelPart ringB;
	public final ModelPart ringB0;
	public final ModelPart ringB1;
	public final ModelPart ringB2;
	public final ModelPart ringB3;
	public final ModelPart ringB4;
	public final ModelPart ringB5;
	public final ModelPart ringB6;
	public final ModelPart ringB7;

	public ModelRelayHead(ModelPart root) {
		super(root);
		this.whip = root.getChild("whip");
		this.card0 = root.getChild("card0");
		this.card1 = root.getChild("card1");
		this.card2 = root.getChild("card2");
		this.card3 = root.getChild("card3");
		this.tube = root.getChild("tube");
		this.hub = this.tube.getChild("hub");
		this.yoke = this.hub.getChild("yoke");
		this.head = this.yoke.getChild("head");
		this.petal0 = this.head.getChild("petal0");
		this.petal1 = this.head.getChild("petal1");
		this.petal2 = this.head.getChild("petal2");
		this.petal3 = this.head.getChild("petal3");
		this.petal4 = this.head.getChild("petal4");
		this.petal5 = this.head.getChild("petal5");
		this.petal6 = this.head.getChild("petal6");
		this.petal7 = this.head.getChild("petal7");
		this.ringA = this.hub.getChild("ringA");
		this.ringA0 = this.ringA.getChild("ringA0");
		this.ringA1 = this.ringA.getChild("ringA1");
		this.ringA2 = this.ringA.getChild("ringA2");
		this.ringA3 = this.ringA.getChild("ringA3");
		this.ringA4 = this.ringA.getChild("ringA4");
		this.ringA5 = this.ringA.getChild("ringA5");
		this.ringA6 = this.ringA.getChild("ringA6");
		this.ringA7 = this.ringA.getChild("ringA7");
		this.ringB = this.hub.getChild("ringB");
		this.ringB0 = this.ringB.getChild("ringB0");
		this.ringB1 = this.ringB.getChild("ringB1");
		this.ringB2 = this.ringB.getChild("ringB2");
		this.ringB3 = this.ringB.getChild("ringB3");
		this.ringB4 = this.ringB.getChild("ringB4");
		this.ringB5 = this.ringB.getChild("ringB5");
		this.ringB6 = this.ringB.getChild("ringB6");
		this.ringB7 = this.ringB.getChild("ringB7");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition whip = partdefinition.addOrReplaceChild("whip",
				CubeListBuilder.create().texOffs(124, 26).addBox(-2.0F, -1.0F, -2.0F, 4.0F, 1.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(28, 26).addBox(-1.0F, -5.0F, -1.0F, 2.0F, 4.0F, 2.0F, new CubeDeformation(0.031F)).texOffs(140, 26)
						.addBox(-1.0F, -7.0F, -1.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.012F)).texOffs(100, 45).addBox(-3.0F, -4.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.043F)).texOffs(106, 45)
						.addBox(1.0F, -3.0F, 0.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.024F)),
				PartPose.offset(0.0F, 8.0F, 0.0F));
		PartDefinition card0 = partdefinition.addOrReplaceChild("card0", CubeListBuilder.create().texOffs(36, 26).addBox(-2.0F, -8.0F, -8.0F, 4.0F, 5.0F, 1.0F, new CubeDeformation(0.004F)).texOffs(112, 45)
				.addBox(-1.0F, -7.0F, -9.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.035F)).texOffs(118, 45).addBox(-1.0F, -5.0F, -9.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.016F)), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition card1 = partdefinition.addOrReplaceChild("card1", CubeListBuilder.create().texOffs(46, 26).addBox(-2.0F, -8.0F, -8.0F, 4.0F, 5.0F, 1.0F, new CubeDeformation(0.047F)).texOffs(124, 45)
				.addBox(-1.0F, -7.0F, -9.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.028F)).texOffs(130, 45).addBox(-1.0F, -5.0F, -9.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.009F)),
				PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
		PartDefinition card2 = partdefinition.addOrReplaceChild("card2", CubeListBuilder.create().texOffs(56, 26).addBox(-2.0F, -8.0F, -8.0F, 4.0F, 5.0F, 1.0F, new CubeDeformation(0.04F)).texOffs(136, 45)
				.addBox(-1.0F, -7.0F, -9.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.021F)).texOffs(142, 45).addBox(-1.0F, -5.0F, -9.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.002F)),
				PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
		PartDefinition card3 = partdefinition.addOrReplaceChild("card3", CubeListBuilder.create().texOffs(66, 26).addBox(-2.0F, -8.0F, -8.0F, 4.0F, 5.0F, 1.0F, new CubeDeformation(0.033F)).texOffs(148, 45)
				.addBox(-1.0F, -7.0F, -9.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.013F)).texOffs(154, 45).addBox(-1.0F, -5.0F, -9.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.044F)),
				PartPose.offsetAndRotation(0.0F, 24.0F, 0.0F, 0.0F, 4.7124F, 0.0F));
		PartDefinition tube = partdefinition.addOrReplaceChild("tube",
				CubeListBuilder.create().texOffs(0, 0).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 14.0F, 4.0F, new CubeDeformation(0.025F)).texOffs(198, 0).addBox(-3.0F, 12.0F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.006F)),
				PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition hub = tube
				.addOrReplaceChild(
						"hub", CubeListBuilder.create().texOffs(148, 0).addBox(-4.0F, -3.0F, -4.0F, 8.0F, 3.0F, 8.0F, new CubeDeformation(0.037F)).texOffs(160, 41).addBox(-5.0F, -2.0F, -1.0F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.018F))
								.texOffs(222, 0).addBox(-3.0F, -5.0F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.049F)).texOffs(160, 45).addBox(-1.0F, -4.0F, -4.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.03F)),
						PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition yoke = hub.addOrReplaceChild("yoke",
				CubeListBuilder.create().texOffs(16, 0).addBox(-6.0F, -10.0F, -2.0F, 2.0F, 10.0F, 4.0F, new CubeDeformation(0.011F)).texOffs(28, 0).addBox(4.0F, -10.0F, -2.0F, 2.0F, 10.0F, 4.0F, new CubeDeformation(0.042F)).texOffs(76, 26)
						.addBox(-4.0F, -2.0F, -2.0F, 8.0F, 2.0F, 4.0F, new CubeDeformation(0.022F)).texOffs(148, 26).addBox(-7.0F, -10.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.003F)).texOffs(154, 26)
						.addBox(6.0F, -10.0F, -1.0F, 1.0F, 2.0F, 2.0F, new CubeDeformation(0.034F)),
				PartPose.offset(0.0F, -5.0F, 0.0F));
		PartDefinition head = yoke.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(40, 0).addBox(-4.0F, -4.0F, -2.0F, 8.0F, 8.0F, 6.0F, new CubeDeformation(0.015F)).texOffs(0, 18).addBox(-3.0F, -3.0F, 4.0F, 6.0F, 6.0F, 2.0F, new CubeDeformation(0.046F)).texOffs(100, 26)
						.addBox(-2.0F, -2.0F, -4.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.027F)).texOffs(180, 0).addBox(-1.0F, -1.0F, -11.0F, 2.0F, 2.0F, 7.0F, new CubeDeformation(0.008F)).texOffs(112, 26)
						.addBox(-2.0F, -2.0F, -13.0F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.039F)).texOffs(184, 41).addBox(-1.0F, -1.0F, -14.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.02F)).texOffs(160, 26)
						.addBox(-3.0F, -5.0F, 0.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.001F)).texOffs(170, 26).addBox(1.0F, -5.0F, 0.0F, 2.0F, 1.0F, 3.0F, new CubeDeformation(0.031F)),
				PartPose.offset(0.0F, -9.0F, 0.0F));
		PartDefinition petal0 = head.addOrReplaceChild("petal0",
				CubeListBuilder.create().texOffs(160, 18).addBox(-3.0F, -9.0F, -1.0F, 6.0F, 6.0F, 1.0F, new CubeDeformation(0.012F)).texOffs(16, 18).addBox(-4.0F, -16.0F, -1.0F, 8.0F, 7.0F, 1.0F, new CubeDeformation(0.043F)).texOffs(190, 41)
						.addBox(-4.0F, -17.0F, -2.0F, 8.0F, 1.0F, 2.0F, new CubeDeformation(0.024F)).texOffs(68, 0).addBox(-1.0F, -16.0F, 0.0F, 2.0F, 13.0F, 1.0F, new CubeDeformation(0.005F)).texOffs(116, 0)
						.addBox(0.0F, -15.0F, -2.0F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.036F)),
				PartPose.offset(0.0F, 0.0F, -2.0F));
		PartDefinition petal1 = head.addOrReplaceChild("petal1",
				CubeListBuilder.create().texOffs(174, 18).addBox(-3.0F, -9.0F, -1.0F, 6.0F, 6.0F, 1.0F, new CubeDeformation(0.017F)).texOffs(34, 18).addBox(-4.0F, -16.0F, -1.0F, 8.0F, 7.0F, 1.0F, new CubeDeformation(0.048F)).texOffs(210, 41)
						.addBox(-4.0F, -17.0F, -2.0F, 8.0F, 1.0F, 2.0F, new CubeDeformation(0.029F)).texOffs(74, 0).addBox(-1.0F, -16.0F, 0.0F, 2.0F, 13.0F, 1.0F, new CubeDeformation(0.01F)).texOffs(120, 0)
						.addBox(0.0F, -15.0F, -2.0F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.04F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, 0.7854F));
		PartDefinition petal2 = head.addOrReplaceChild("petal2",
				CubeListBuilder.create().texOffs(188, 18).addBox(-3.0F, -9.0F, -1.0F, 6.0F, 6.0F, 1.0F, new CubeDeformation(0.021F)).texOffs(52, 18).addBox(-4.0F, -16.0F, -1.0F, 8.0F, 7.0F, 1.0F, new CubeDeformation(0.002F)).texOffs(230, 41)
						.addBox(-4.0F, -17.0F, -2.0F, 8.0F, 1.0F, 2.0F, new CubeDeformation(0.033F)).texOffs(80, 0).addBox(-1.0F, -16.0F, 0.0F, 2.0F, 13.0F, 1.0F, new CubeDeformation(0.014F)).texOffs(124, 0)
						.addBox(0.0F, -15.0F, -2.0F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.045F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, 1.5708F));
		PartDefinition petal3 = head.addOrReplaceChild("petal3",
				CubeListBuilder.create().texOffs(202, 18).addBox(-3.0F, -9.0F, -1.0F, 6.0F, 6.0F, 1.0F, new CubeDeformation(0.026F)).texOffs(70, 18).addBox(-4.0F, -16.0F, -1.0F, 8.0F, 7.0F, 1.0F, new CubeDeformation(0.007F)).texOffs(0, 45)
						.addBox(-4.0F, -17.0F, -2.0F, 8.0F, 1.0F, 2.0F, new CubeDeformation(0.038F)).texOffs(86, 0).addBox(-1.0F, -16.0F, 0.0F, 2.0F, 13.0F, 1.0F, new CubeDeformation(0.019F)).texOffs(128, 0)
						.addBox(0.0F, -15.0F, -2.0F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.05F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, 2.3562F));
		PartDefinition petal4 = head.addOrReplaceChild("petal4",
				CubeListBuilder.create().texOffs(216, 18).addBox(-3.0F, -9.0F, -1.0F, 6.0F, 6.0F, 1.0F, new CubeDeformation(0.03F)).texOffs(88, 18).addBox(-4.0F, -16.0F, -1.0F, 8.0F, 7.0F, 1.0F, new CubeDeformation(0.011F)).texOffs(20, 45)
						.addBox(-4.0F, -17.0F, -2.0F, 8.0F, 1.0F, 2.0F, new CubeDeformation(0.042F)).texOffs(92, 0).addBox(-1.0F, -16.0F, 0.0F, 2.0F, 13.0F, 1.0F, new CubeDeformation(0.023F)).texOffs(132, 0)
						.addBox(0.0F, -15.0F, -2.0F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.004F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, 3.1416F));
		PartDefinition petal5 = head.addOrReplaceChild("petal5",
				CubeListBuilder.create().texOffs(230, 18).addBox(-3.0F, -9.0F, -1.0F, 6.0F, 6.0F, 1.0F, new CubeDeformation(0.035F)).texOffs(106, 18).addBox(-4.0F, -16.0F, -1.0F, 8.0F, 7.0F, 1.0F, new CubeDeformation(0.016F)).texOffs(40, 45)
						.addBox(-4.0F, -17.0F, -2.0F, 8.0F, 1.0F, 2.0F, new CubeDeformation(0.047F)).texOffs(98, 0).addBox(-1.0F, -16.0F, 0.0F, 2.0F, 13.0F, 1.0F, new CubeDeformation(0.028F)).texOffs(136, 0)
						.addBox(0.0F, -15.0F, -2.0F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.009F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, 3.927F));
		PartDefinition petal6 = head.addOrReplaceChild("petal6",
				CubeListBuilder.create().texOffs(0, 26).addBox(-3.0F, -9.0F, -1.0F, 6.0F, 6.0F, 1.0F, new CubeDeformation(0.039F)).texOffs(124, 18).addBox(-4.0F, -16.0F, -1.0F, 8.0F, 7.0F, 1.0F, new CubeDeformation(0.02F)).texOffs(60, 45)
						.addBox(-4.0F, -17.0F, -2.0F, 8.0F, 1.0F, 2.0F, new CubeDeformation(0.001F)).texOffs(104, 0).addBox(-1.0F, -16.0F, 0.0F, 2.0F, 13.0F, 1.0F, new CubeDeformation(0.032F)).texOffs(140, 0)
						.addBox(0.0F, -15.0F, -2.0F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.013F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, 4.7124F));
		PartDefinition petal7 = head.addOrReplaceChild("petal7",
				CubeListBuilder.create().texOffs(14, 26).addBox(-3.0F, -9.0F, -1.0F, 6.0F, 6.0F, 1.0F, new CubeDeformation(0.044F)).texOffs(142, 18).addBox(-4.0F, -16.0F, -1.0F, 8.0F, 7.0F, 1.0F, new CubeDeformation(0.025F)).texOffs(80, 45)
						.addBox(-4.0F, -17.0F, -2.0F, 8.0F, 1.0F, 2.0F, new CubeDeformation(0.006F)).texOffs(110, 0).addBox(-1.0F, -16.0F, 0.0F, 2.0F, 13.0F, 1.0F, new CubeDeformation(0.037F)).texOffs(144, 0)
						.addBox(0.0F, -15.0F, -2.0F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.018F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, 5.4978F));
		PartDefinition ringA = hub.addOrReplaceChild("ringA", CubeListBuilder.create(), PartPose.offset(0.0F, -14.0F, 0.0F));
		PartDefinition ringA0 = ringA.addOrReplaceChild("ringA0",
				CubeListBuilder.create().texOffs(180, 26).addBox(-11.0F, -1.0F, 25.0F, 22.0F, 2.0F, 2.0F, new CubeDeformation(0.048F)).texOffs(166, 45).addBox(-9.0F, -1.0F, 24.0F, 18.0F, 1.0F, 1.0F, new CubeDeformation(0.029F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition ringA1 = ringA.addOrReplaceChild("ringA1",
				CubeListBuilder.create().texOffs(0, 33).addBox(-11.0F, -1.0F, 25.0F, 22.0F, 2.0F, 2.0F, new CubeDeformation(0.01F)).texOffs(204, 45).addBox(-9.0F, -1.0F, 24.0F, 18.0F, 1.0F, 1.0F, new CubeDeformation(0.041F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
		PartDefinition ringA2 = ringA.addOrReplaceChild("ringA2",
				CubeListBuilder.create().texOffs(48, 33).addBox(-11.0F, -1.0F, 25.0F, 22.0F, 2.0F, 2.0F, new CubeDeformation(0.022F)).texOffs(0, 48).addBox(-9.0F, -1.0F, 24.0F, 18.0F, 1.0F, 1.0F, new CubeDeformation(0.003F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
		PartDefinition ringA3 = ringA.addOrReplaceChild("ringA3",
				CubeListBuilder.create().texOffs(96, 33).addBox(-11.0F, -1.0F, 25.0F, 22.0F, 2.0F, 2.0F, new CubeDeformation(0.034F)).texOffs(38, 48).addBox(-9.0F, -1.0F, 24.0F, 18.0F, 1.0F, 1.0F, new CubeDeformation(0.015F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.3562F, 0.0F));
		PartDefinition ringA4 = ringA.addOrReplaceChild("ringA4",
				CubeListBuilder.create().texOffs(144, 33).addBox(-11.0F, -1.0F, 25.0F, 22.0F, 2.0F, 2.0F, new CubeDeformation(0.046F)).texOffs(76, 48).addBox(-9.0F, -1.0F, 24.0F, 18.0F, 1.0F, 1.0F, new CubeDeformation(0.027F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
		PartDefinition ringA5 = ringA.addOrReplaceChild("ringA5",
				CubeListBuilder.create().texOffs(192, 33).addBox(-11.0F, -1.0F, 25.0F, 22.0F, 2.0F, 2.0F, new CubeDeformation(0.007F)).texOffs(114, 48).addBox(-9.0F, -1.0F, 24.0F, 18.0F, 1.0F, 1.0F, new CubeDeformation(0.038F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.927F, 0.0F));
		PartDefinition ringA6 = ringA.addOrReplaceChild("ringA6",
				CubeListBuilder.create().texOffs(0, 37).addBox(-11.0F, -1.0F, 25.0F, 22.0F, 2.0F, 2.0F, new CubeDeformation(0.019F)).texOffs(152, 48).addBox(-9.0F, -1.0F, 24.0F, 18.0F, 1.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 4.7124F, 0.0F));
		PartDefinition ringA7 = ringA.addOrReplaceChild("ringA7",
				CubeListBuilder.create().texOffs(48, 37).addBox(-11.0F, -1.0F, 25.0F, 22.0F, 2.0F, 2.0F, new CubeDeformation(0.031F)).texOffs(190, 48).addBox(-9.0F, -1.0F, 24.0F, 18.0F, 1.0F, 1.0F, new CubeDeformation(0.012F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 5.4978F, 0.0F));
		PartDefinition ringB = hub.addOrReplaceChild("ringB", CubeListBuilder.create(), PartPose.offset(0.0F, -14.0F, 0.0F));
		PartDefinition ringB0 = ringB.addOrReplaceChild("ringB0",
				CubeListBuilder.create().texOffs(96, 37).addBox(-9.0F, -1.0F, 20.0F, 18.0F, 2.0F, 2.0F, new CubeDeformation(0.043F)).texOffs(0, 50).addBox(-7.0F, -1.0F, 19.0F, 14.0F, 1.0F, 1.0F, new CubeDeformation(0.024F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition ringB1 = ringB.addOrReplaceChild("ringB1",
				CubeListBuilder.create().texOffs(136, 37).addBox(-9.0F, -1.0F, 20.0F, 18.0F, 2.0F, 2.0F, new CubeDeformation(0.005F)).texOffs(30, 50).addBox(-7.0F, -1.0F, 19.0F, 14.0F, 1.0F, 1.0F, new CubeDeformation(0.036F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.7854F, 0.0F));
		PartDefinition ringB2 = ringB.addOrReplaceChild("ringB2",
				CubeListBuilder.create().texOffs(176, 37).addBox(-9.0F, -1.0F, 20.0F, 18.0F, 2.0F, 2.0F, new CubeDeformation(0.016F)).texOffs(60, 50).addBox(-7.0F, -1.0F, 19.0F, 14.0F, 1.0F, 1.0F, new CubeDeformation(0.047F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 1.5708F, 0.0F));
		PartDefinition ringB3 = ringB.addOrReplaceChild("ringB3",
				CubeListBuilder.create().texOffs(216, 37).addBox(-9.0F, -1.0F, 20.0F, 18.0F, 2.0F, 2.0F, new CubeDeformation(0.028F)).texOffs(90, 50).addBox(-7.0F, -1.0F, 19.0F, 14.0F, 1.0F, 1.0F, new CubeDeformation(0.009F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 2.3562F, 0.0F));
		PartDefinition ringB4 = ringB.addOrReplaceChild("ringB4",
				CubeListBuilder.create().texOffs(0, 41).addBox(-9.0F, -1.0F, 20.0F, 18.0F, 2.0F, 2.0F, new CubeDeformation(0.04F)).texOffs(120, 50).addBox(-7.0F, -1.0F, 19.0F, 14.0F, 1.0F, 1.0F, new CubeDeformation(0.021F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.1416F, 0.0F));
		PartDefinition ringB5 = ringB.addOrReplaceChild("ringB5",
				CubeListBuilder.create().texOffs(40, 41).addBox(-9.0F, -1.0F, 20.0F, 18.0F, 2.0F, 2.0F, new CubeDeformation(0.002F)).texOffs(150, 50).addBox(-7.0F, -1.0F, 19.0F, 14.0F, 1.0F, 1.0F, new CubeDeformation(0.033F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 3.927F, 0.0F));
		PartDefinition ringB6 = ringB.addOrReplaceChild("ringB6",
				CubeListBuilder.create().texOffs(80, 41).addBox(-9.0F, -1.0F, 20.0F, 18.0F, 2.0F, 2.0F, new CubeDeformation(0.014F)).texOffs(180, 50).addBox(-7.0F, -1.0F, 19.0F, 14.0F, 1.0F, 1.0F, new CubeDeformation(0.045F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 4.7124F, 0.0F));
		PartDefinition ringB7 = ringB.addOrReplaceChild("ringB7",
				CubeListBuilder.create().texOffs(120, 41).addBox(-9.0F, -1.0F, 20.0F, 18.0F, 2.0F, 2.0F, new CubeDeformation(0.025F)).texOffs(210, 50).addBox(-7.0F, -1.0F, 19.0F, 14.0F, 1.0F, 1.0F, new CubeDeformation(0.006F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 5.4978F, 0.0F));
		return LayerDefinition.create(meshdefinition, 256, 64);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}