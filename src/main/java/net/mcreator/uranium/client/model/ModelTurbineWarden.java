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
public class ModelTurbineWarden extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_turbine_warden"), "main");
	public final ModelPart warden;
	public final ModelPart leg_l;
	public final ModelPart shin_l;
	public final ModelPart leg_r;
	public final ModelPart shin_r;
	public final ModelPart body;
	public final ModelPart ring0;
	public final ModelPart ring1;
	public final ModelPart ring2;
	public final ModelPart ring3;
	public final ModelPart ring4;
	public final ModelPart ring5;
	public final ModelPart ring6;
	public final ModelPart ring7;
	public final ModelPart ring8;
	public final ModelPart ring9;
	public final ModelPart ring10;
	public final ModelPart ring11;
	public final ModelPart rotor;
	public final ModelPart rotor2;
	public final ModelPart head;
	public final ModelPart arm_l;
	public final ModelPart fore_l;
	public final ModelPart arm_r;
	public final ModelPart fore_r;

	public ModelTurbineWarden(ModelPart root) {
		super(root);
		this.warden = root.getChild("warden");
		this.leg_l = this.warden.getChild("leg_l");
		this.shin_l = this.leg_l.getChild("shin_l");
		this.leg_r = this.warden.getChild("leg_r");
		this.shin_r = this.leg_r.getChild("shin_r");
		this.body = this.warden.getChild("body");
		this.ring0 = this.body.getChild("ring0");
		this.ring1 = this.body.getChild("ring1");
		this.ring2 = this.body.getChild("ring2");
		this.ring3 = this.body.getChild("ring3");
		this.ring4 = this.body.getChild("ring4");
		this.ring5 = this.body.getChild("ring5");
		this.ring6 = this.body.getChild("ring6");
		this.ring7 = this.body.getChild("ring7");
		this.ring8 = this.body.getChild("ring8");
		this.ring9 = this.body.getChild("ring9");
		this.ring10 = this.body.getChild("ring10");
		this.ring11 = this.body.getChild("ring11");
		this.rotor = this.body.getChild("rotor");
		this.rotor2 = this.rotor.getChild("rotor2");
		this.head = this.body.getChild("head");
		this.arm_l = this.body.getChild("arm_l");
		this.fore_l = this.arm_l.getChild("fore_l");
		this.arm_r = this.body.getChild("arm_r");
		this.fore_r = this.arm_r.getChild("fore_r");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition warden = partdefinition.addOrReplaceChild("warden", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition leg_l = warden.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(212, 0).addBox(-5.0F, -3.0F, -6.0F, 10.0F, 18.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(184, 253)
				.addBox(-1.5F, 1.0F, -8.0F, 3.0F, 13.0F, 3.0F, new CubeDeformation(0.056F)).texOffs(96, 253).addBox(4.0F, 0.0F, -3.0F, 3.0F, 12.0F, 6.0F, new CubeDeformation(0.021F)), PartPose.offset(11.0F, -34.0F, 0.0F));
		PartDefinition shin_l = leg_l.addOrReplaceChild("shin_l",
				CubeListBuilder.create().texOffs(72, 210).addBox(-6.0F, -4.0F, -7.5F, 12.0F, 7.0F, 14.0F, new CubeDeformation(0.077F)).texOffs(60, 165).addBox(-4.5F, 1.0F, -5.0F, 9.0F, 12.0F, 10.0F, new CubeDeformation(0.042F)).texOffs(0, 272)
						.addBox(-1.0F, 1.0F, 4.0F, 2.0F, 12.0F, 3.0F, new CubeDeformation(0.008F)).texOffs(98, 165).addBox(-7.0F, 13.0F, -9.0F, 14.0F, 5.0F, 17.0F, new CubeDeformation(0.064F)).texOffs(214, 301)
						.addBox(-7.5F, 14.0F, -13.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.029F)).texOffs(234, 301).addBox(-2.0F, 14.0F, -14.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.085F)).texOffs(0, 315)
						.addBox(3.5F, 14.0F, -13.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.051F)),
				PartPose.offset(0.0F, 16.0F, 0.0F));
		PartDefinition leg_r = warden.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(0, 35).addBox(-5.0F, -3.0F, -6.0F, 10.0F, 18.0F, 12.0F, new CubeDeformation(0.016F)).texOffs(196, 253)
				.addBox(-1.5F, 1.0F, -8.0F, 3.0F, 13.0F, 3.0F, new CubeDeformation(0.072F)).texOffs(114, 253).addBox(-7.0F, 0.0F, -3.0F, 3.0F, 12.0F, 6.0F, new CubeDeformation(0.037F)), PartPose.offset(-11.0F, -34.0F, 0.0F));
		PartDefinition shin_r = leg_r.addOrReplaceChild("shin_r",
				CubeListBuilder.create().texOffs(124, 210).addBox(-6.0F, -4.0F, -7.5F, 12.0F, 7.0F, 14.0F, new CubeDeformation(0.003F)).texOffs(160, 165).addBox(-4.5F, 1.0F, -5.0F, 9.0F, 12.0F, 10.0F, new CubeDeformation(0.059F)).texOffs(10, 272)
						.addBox(-1.0F, 1.0F, 4.0F, 2.0F, 12.0F, 3.0F, new CubeDeformation(0.024F)).texOffs(0, 188).addBox(-7.0F, 13.0F, -9.0F, 14.0F, 5.0F, 17.0F, new CubeDeformation(0.08F)).texOffs(20, 315)
						.addBox(-7.5F, 14.0F, -13.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.046F)).texOffs(40, 315).addBox(-2.0F, 14.0F, -14.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.011F)).texOffs(60, 315)
						.addBox(3.5F, 14.0F, -13.0F, 4.0F, 4.0F, 6.0F, new CubeDeformation(0.067F)),
				PartPose.offset(0.0F, 16.0F, 0.0F));
		PartDefinition body = warden.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(62, 188).addBox(-11.0F, -4.0F, -7.0F, 22.0F, 8.0F, 14.0F, new CubeDeformation(0.032F)).texOffs(114, 232).addBox(-12.0F, -1.0F, -8.0F, 24.0F, 3.0F, 16.0F, new CubeDeformation(0.088F)).texOffs(194, 232)
						.addBox(-8.0F, -10.0F, -6.0F, 16.0F, 7.0F, 12.0F, new CubeDeformation(0.054F)).texOffs(190, 301).addBox(5.0F, -10.0F, -8.0F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.019F)).texOffs(202, 301)
						.addBox(-8.0F, -10.0F, -8.0F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.075F)).texOffs(150, 0).addBox(-14.0F, -43.0F, 5.0F, 28.0F, 28.0F, 3.0F, new CubeDeformation(0.04F)).texOffs(0, 0)
						.addBox(-11.0F, -42.0F, 8.0F, 22.0F, 26.0F, 9.0F, new CubeDeformation(0.006F)).texOffs(20, 272).addBox(-12.0F, -36.0F, 7.4F, 24.0F, 3.0F, 11.0F, new CubeDeformation(0.062F)).texOffs(90, 272)
						.addBox(-12.0F, -24.0F, 7.4F, 24.0F, 3.0F, 11.0F, new CubeDeformation(0.027F)).texOffs(80, 315).addBox(-6.0F, -33.0F, 16.4F, 12.0F, 8.0F, 2.0F, new CubeDeformation(0.083F)).texOffs(0, 333)
						.addBox(-7.0F, -31.0F, 16.8F, 14.0F, 1.0F, 2.0F, new CubeDeformation(0.049F)).texOffs(32, 333).addBox(-7.0F, -28.0F, 16.8F, 14.0F, 1.0F, 2.0F, new CubeDeformation(0.014F)).texOffs(94, 0)
						.addBox(12.0F, -56.0F, 7.0F, 7.0F, 26.0F, 7.0F, new CubeDeformation(0.07F)).texOffs(122, 0).addBox(-19.0F, -56.0F, 7.0F, 7.0F, 26.0F, 7.0F, new CubeDeformation(0.035F)).texOffs(118, 301)
						.addBox(11.0F, -58.0F, 6.0F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.001F)).texOffs(154, 301).addBox(-20.0F, -58.0F, 6.0F, 9.0F, 3.0F, 9.0F, new CubeDeformation(0.057F)).texOffs(158, 325)
						.addBox(13.0F, -58.8F, 8.0F, 5.0F, 1.0F, 5.0F, new CubeDeformation(0.022F)).texOffs(178, 325).addBox(-18.0F, -58.8F, 8.0F, 5.0F, 1.0F, 5.0F, new CubeDeformation(0.078F)).texOffs(30, 301)
						.addBox(10.0F, -50.0F, 2.0F, 14.0F, 5.0F, 8.0F, new CubeDeformation(0.044F)).texOffs(74, 301).addBox(-24.0F, -50.0F, 2.0F, 14.0F, 5.0F, 8.0F, new CubeDeformation(0.009F)),
				PartPose.offset(0.0F, -34.0F, 0.0F));
		PartDefinition ring0 = body.addOrReplaceChild("ring0", CubeListBuilder.create().texOffs(50, 95).addBox(-6.5F, -23.0F, -8.0F, 13.0F, 6.0F, 17.0F, new CubeDeformation(0.065F)).texOffs(160, 272)
				.addBox(-2.0F, -25.0F, -5.0F, 4.0F, 3.0F, 11.0F, new CubeDeformation(0.03F)).texOffs(64, 333).addBox(-5.0F, -17.6F, -7.0F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.086F)), PartPose.offset(0.0F, -29.0F, -1.0F));
		PartDefinition ring1 = body.addOrReplaceChild("ring1", CubeListBuilder.create().texOffs(110, 95).addBox(-6.5F, -23.0F, -8.0F, 13.0F, 6.0F, 17.0F, new CubeDeformation(0.052F)).texOffs(190, 272)
				.addBox(-2.0F, -25.0F, -5.0F, 4.0F, 3.0F, 11.0F, new CubeDeformation(0.017F)).texOffs(88, 333).addBox(-5.0F, -17.6F, -7.0F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.073F)),
				PartPose.offsetAndRotation(0.0F, -29.0F, -1.0F, 0.0F, 0.0F, 0.5236F));
		PartDefinition ring2 = body.addOrReplaceChild("ring2", CubeListBuilder.create().texOffs(170, 95).addBox(-6.5F, -23.0F, -8.0F, 13.0F, 6.0F, 17.0F, new CubeDeformation(0.039F)).texOffs(220, 272)
				.addBox(-2.0F, -25.0F, -5.0F, 4.0F, 3.0F, 11.0F, new CubeDeformation(0.004F)).texOffs(112, 333).addBox(-5.0F, -17.6F, -7.0F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(0.0F, -29.0F, -1.0F, 0.0F, 0.0F, 1.0472F));
		PartDefinition ring3 = body.addOrReplaceChild("ring3", CubeListBuilder.create().texOffs(0, 119).addBox(-6.5F, -23.0F, -8.0F, 13.0F, 6.0F, 17.0F, new CubeDeformation(0.025F)).texOffs(0, 287)
				.addBox(-2.0F, -25.0F, -5.0F, 4.0F, 3.0F, 11.0F, new CubeDeformation(0.081F)).texOffs(136, 333).addBox(-5.0F, -17.6F, -7.0F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.047F)),
				PartPose.offsetAndRotation(0.0F, -29.0F, -1.0F, 0.0F, 0.0F, 1.5708F));
		PartDefinition ring4 = body.addOrReplaceChild("ring4", CubeListBuilder.create().texOffs(60, 119).addBox(-6.5F, -23.0F, -8.0F, 13.0F, 6.0F, 17.0F, new CubeDeformation(0.012F)).texOffs(30, 287)
				.addBox(-2.0F, -25.0F, -5.0F, 4.0F, 3.0F, 11.0F, new CubeDeformation(0.068F)).texOffs(160, 333).addBox(-5.0F, -17.6F, -7.0F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.033F)),
				PartPose.offsetAndRotation(0.0F, -29.0F, -1.0F, 0.0F, 0.0F, 2.0944F));
		PartDefinition ring5 = body.addOrReplaceChild("ring5", CubeListBuilder.create().texOffs(120, 119).addBox(-6.5F, -23.0F, -8.0F, 13.0F, 6.0F, 17.0F, new CubeDeformation(0.089F)).texOffs(60, 287)
				.addBox(-2.0F, -25.0F, -5.0F, 4.0F, 3.0F, 11.0F, new CubeDeformation(0.055F)).texOffs(184, 333).addBox(-5.0F, -17.6F, -7.0F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.02F)),
				PartPose.offsetAndRotation(0.0F, -29.0F, -1.0F, 0.0F, 0.0F, 2.618F));
		PartDefinition ring6 = body.addOrReplaceChild("ring6", CubeListBuilder.create().texOffs(180, 119).addBox(-6.5F, -23.0F, -8.0F, 13.0F, 6.0F, 17.0F, new CubeDeformation(0.076F)).texOffs(90, 287)
				.addBox(-2.0F, -25.0F, -5.0F, 4.0F, 3.0F, 11.0F, new CubeDeformation(0.042F)).texOffs(208, 333).addBox(-5.0F, -17.6F, -7.0F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.007F)),
				PartPose.offsetAndRotation(0.0F, -29.0F, -1.0F, 0.0F, 0.0F, 3.1416F));
		PartDefinition ring7 = body.addOrReplaceChild("ring7", CubeListBuilder.create().texOffs(0, 142).addBox(-6.5F, -23.0F, -8.0F, 13.0F, 6.0F, 17.0F, new CubeDeformation(0.063F)).texOffs(120, 287)
				.addBox(-2.0F, -25.0F, -5.0F, 4.0F, 3.0F, 11.0F, new CubeDeformation(0.028F)).texOffs(232, 333).addBox(-5.0F, -17.6F, -7.0F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.084F)),
				PartPose.offsetAndRotation(0.0F, -29.0F, -1.0F, 0.0F, 0.0F, 3.6652F));
		PartDefinition ring8 = body.addOrReplaceChild("ring8", CubeListBuilder.create().texOffs(60, 142).addBox(-6.5F, -23.0F, -8.0F, 13.0F, 6.0F, 17.0F, new CubeDeformation(0.05F)).texOffs(150, 287)
				.addBox(-2.0F, -25.0F, -5.0F, 4.0F, 3.0F, 11.0F, new CubeDeformation(0.015F)).texOffs(0, 336).addBox(-5.0F, -17.6F, -7.0F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.071F)),
				PartPose.offsetAndRotation(0.0F, -29.0F, -1.0F, 0.0F, 0.0F, 4.1888F));
		PartDefinition ring9 = body.addOrReplaceChild("ring9", CubeListBuilder.create().texOffs(120, 142).addBox(-6.5F, -23.0F, -8.0F, 13.0F, 6.0F, 17.0F, new CubeDeformation(0.037F)).texOffs(180, 287)
				.addBox(-2.0F, -25.0F, -5.0F, 4.0F, 3.0F, 11.0F, new CubeDeformation(0.002F)).texOffs(24, 336).addBox(-5.0F, -17.6F, -7.0F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.058F)),
				PartPose.offsetAndRotation(0.0F, -29.0F, -1.0F, 0.0F, 0.0F, 4.7124F));
		PartDefinition ring10 = body.addOrReplaceChild("ring10", CubeListBuilder.create().texOffs(180, 142).addBox(-6.5F, -23.0F, -8.0F, 13.0F, 6.0F, 17.0F, new CubeDeformation(0.023F)).texOffs(210, 287)
				.addBox(-2.0F, -25.0F, -5.0F, 4.0F, 3.0F, 11.0F, new CubeDeformation(0.079F)).texOffs(48, 336).addBox(-5.0F, -17.6F, -7.0F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.045F)),
				PartPose.offsetAndRotation(0.0F, -29.0F, -1.0F, 0.0F, 0.0F, 5.236F));
		PartDefinition ring11 = body.addOrReplaceChild("ring11", CubeListBuilder.create().texOffs(0, 165).addBox(-6.5F, -23.0F, -8.0F, 13.0F, 6.0F, 17.0F, new CubeDeformation(0.01F)).texOffs(0, 301)
				.addBox(-2.0F, -25.0F, -5.0F, 4.0F, 3.0F, 11.0F, new CubeDeformation(0.066F)).texOffs(72, 336).addBox(-5.0F, -17.6F, -7.0F, 10.0F, 1.0F, 2.0F, new CubeDeformation(0.032F)),
				PartPose.offsetAndRotation(0.0F, -29.0F, -1.0F, 0.0F, 0.0F, 5.7596F));
		PartDefinition rotor = body.addOrReplaceChild("rotor",
				CubeListBuilder.create().texOffs(0, 253).addBox(-5.0F, -5.0F, -5.0F, 10.0F, 10.0F, 9.0F, new CubeDeformation(0.087F)).texOffs(108, 315).addBox(-3.0F, -3.0F, -8.0F, 6.0F, 6.0F, 4.0F, new CubeDeformation(0.053F)).texOffs(198, 325)
						.addBox(-1.5F, -1.5F, -9.4F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.018F)).texOffs(0, 325).addBox(-16.0F, -3.0F, -1.0F, 32.0F, 6.0F, 2.0F, new CubeDeformation(0.074F)).texOffs(62, 0)
						.addBox(-3.0F, -16.0F, -1.0F, 6.0F, 32.0F, 2.0F, new CubeDeformation(0.04F)),
				PartPose.offset(0.0F, -29.0F, -4.0F));
		PartDefinition rotor2 = rotor.addOrReplaceChild("rotor2",
				CubeListBuilder.create().texOffs(68, 325).addBox(-16.0F, -3.0F, -1.0F, 32.0F, 6.0F, 2.0F, new CubeDeformation(0.005F)).texOffs(78, 0).addBox(-3.0F, -16.0F, -1.0F, 6.0F, 32.0F, 2.0F, new CubeDeformation(0.061F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.0F, 0.0F, 0.7854F));
		PartDefinition head = body.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 95).addBox(-6.0F, -9.0F, -7.0F, 12.0F, 11.0F, 13.0F, new CubeDeformation(0.026F)).texOffs(38, 253).addBox(-7.0F, -11.0F, -8.0F, 14.0F, 4.0F, 15.0F, new CubeDeformation(0.082F)).texOffs(208, 325)
						.addBox(-5.0F, -6.0F, -7.8F, 10.0F, 3.0F, 2.0F, new CubeDeformation(0.048F)).texOffs(136, 325).addBox(-4.0F, -2.0F, -8.4F, 8.0F, 4.0F, 3.0F, new CubeDeformation(0.013F)).texOffs(132, 253)
						.addBox(-1.5F, -16.0F, -6.0F, 3.0F, 7.0F, 11.0F, new CubeDeformation(0.069F)).texOffs(236, 315).addBox(6.0F, -13.0F, -2.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.035F)).texOffs(244, 315)
						.addBox(-8.0F, -13.0F, -2.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(232, 325).addBox(6.0F, -15.0F, -2.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.056F)).texOffs(240, 325)
						.addBox(-8.0F, -15.0F, -2.0F, 2.0F, 2.0F, 2.0F, new CubeDeformation(0.021F)),
				PartPose.offset(0.0F, -51.0F, -6.0F));
		PartDefinition arm_l = body.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(44, 35).addBox(-8.0F, -9.0F, -9.0F, 16.0F, 12.0F, 18.0F, new CubeDeformation(0.077F)).texOffs(134, 188).addBox(-8.6F, -11.0F, -9.6F, 17.0F, 3.0F, 19.0F, new CubeDeformation(0.043F)).texOffs(208, 253)
						.addBox(4.0F, -17.0F, -4.0F, 4.0F, 8.0F, 8.0F, new CubeDeformation(0.008F)).texOffs(162, 65).addBox(-4.5F, 2.0F, -5.0F, 9.0F, 16.0F, 10.0F, new CubeDeformation(0.064F)).texOffs(160, 253)
						.addBox(-1.5F, 2.0F, -7.0F, 3.0F, 14.0F, 3.0F, new CubeDeformation(0.03F)),
				PartPose.offset(27.0F, -43.0F, 0.0F));
		PartDefinition fore_l = arm_l.addOrReplaceChild("fore_l",
				CubeListBuilder.create().texOffs(66, 65).addBox(-6.0F, -2.0F, -6.0F, 12.0F, 16.0F, 12.0F, new CubeDeformation(0.085F)).texOffs(70, 232).addBox(5.0F, 0.0F, -4.0F, 3.0F, 12.0F, 8.0F, new CubeDeformation(0.051F)).texOffs(112, 35)
						.addBox(-8.0F, 13.0F, -8.5F, 16.0F, 13.0F, 17.0F, new CubeDeformation(0.016F)).texOffs(176, 210).addBox(-8.6F, 15.0F, -9.0F, 17.0F, 3.0F, 18.0F, new CubeDeformation(0.072F)).texOffs(128, 315)
						.addBox(-7.0F, 21.0F, -11.0F, 4.0F, 5.0F, 5.0F, new CubeDeformation(0.038F)).texOffs(146, 315).addBox(-2.0F, 21.0F, -11.0F, 4.0F, 5.0F, 5.0F, new CubeDeformation(0.003F)).texOffs(164, 315)
						.addBox(3.0F, 21.0F, -11.0F, 4.0F, 5.0F, 5.0F, new CubeDeformation(0.059F)),
				PartPose.offset(0.0F, 18.0F, 0.0F));
		PartDefinition arm_r = body.addOrReplaceChild("arm_r",
				CubeListBuilder.create().texOffs(178, 35).addBox(-8.0F, -9.0F, -9.0F, 16.0F, 12.0F, 18.0F, new CubeDeformation(0.024F)).texOffs(0, 210).addBox(-8.6F, -11.0F, -9.6F, 17.0F, 3.0F, 19.0F, new CubeDeformation(0.08F)).texOffs(232, 253)
						.addBox(-8.0F, -17.0F, -4.0F, 4.0F, 8.0F, 8.0F, new CubeDeformation(0.046F)).texOffs(200, 65).addBox(-4.5F, 2.0F, -5.0F, 9.0F, 16.0F, 10.0F, new CubeDeformation(0.011F)).texOffs(172, 253)
						.addBox(-1.5F, 2.0F, -7.0F, 3.0F, 14.0F, 3.0F, new CubeDeformation(0.067F)),
				PartPose.offset(-27.0F, -43.0F, 0.0F));
		PartDefinition fore_r = arm_r.addOrReplaceChild("fore_r",
				CubeListBuilder.create().texOffs(114, 65).addBox(-6.0F, -2.0F, -6.0F, 12.0F, 16.0F, 12.0F, new CubeDeformation(0.033F)).texOffs(92, 232).addBox(-8.0F, 0.0F, -4.0F, 3.0F, 12.0F, 8.0F, new CubeDeformation(0.088F)).texOffs(0, 65)
						.addBox(-8.0F, 13.0F, -8.5F, 16.0F, 13.0F, 17.0F, new CubeDeformation(0.054F)).texOffs(0, 232).addBox(-8.6F, 15.0F, -9.0F, 17.0F, 3.0F, 18.0F, new CubeDeformation(0.019F)).texOffs(182, 315)
						.addBox(-7.0F, 21.0F, -11.0F, 4.0F, 5.0F, 5.0F, new CubeDeformation(0.075F)).texOffs(200, 315).addBox(-2.0F, 21.0F, -11.0F, 4.0F, 5.0F, 5.0F, new CubeDeformation(0.041F)).texOffs(218, 315)
						.addBox(3.0F, 21.0F, -11.0F, 4.0F, 5.0F, 5.0F, new CubeDeformation(0.006F)),
				PartPose.offset(0.0F, 18.0F, 0.0F));
		return LayerDefinition.create(meshdefinition, 256, 352);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

		this.head.yRot += netHeadYaw * 0.0122F;
		this.head.xRot += headPitch * 0.0122F;
	}

}