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
public class ModelSporeMother extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_spore_mother"), "main");
	public final ModelPart mother;
	public final ModelPart body;
	public final ModelPart cap;
	public final ModelPart sprout_l;
	public final ModelPart sprout_r;
	public final ModelPart arm_l;
	public final ModelPart claw_l;
	public final ModelPart hand_l;
	public final ModelPart arm_r;
	public final ModelPart claw_r;
	public final ModelPart hand_r;
	public final ModelPart root0;
	public final ModelPart root1;
	public final ModelPart root2;
	public final ModelPart root3;
	public final ModelPart root4;
	public final ModelPart root5;
	public final ModelPart root6;

	public ModelSporeMother(ModelPart root) {
		super(root);
		this.mother = root.getChild("mother");
		this.body = this.mother.getChild("body");
		this.cap = this.body.getChild("cap");
		this.sprout_l = this.body.getChild("sprout_l");
		this.sprout_r = this.body.getChild("sprout_r");
		this.arm_l = this.body.getChild("arm_l");
		this.claw_l = this.arm_l.getChild("claw_l");
		this.hand_l = this.body.getChild("hand_l");
		this.arm_r = this.body.getChild("arm_r");
		this.claw_r = this.arm_r.getChild("claw_r");
		this.hand_r = this.body.getChild("hand_r");
		this.root0 = this.mother.getChild("root0");
		this.root1 = this.mother.getChild("root1");
		this.root2 = this.mother.getChild("root2");
		this.root3 = this.mother.getChild("root3");
		this.root4 = this.mother.getChild("root4");
		this.root5 = this.mother.getChild("root5");
		this.root6 = this.mother.getChild("root6");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition mother = partdefinition.addOrReplaceChild("mother", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = mother.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 0).addBox(-10.0F, -46.0F, -10.0F, 20.0F, 49.0F, 20.0F, new CubeDeformation(0.0F)).texOffs(0, 178).addBox(-13.0F, -26.0F, -14.0F, 26.0F, 22.0F, 25.0F, new CubeDeformation(0.056F)).texOffs(84, 276)
						.addBox(-9.0F, -24.0F, -15.4F, 18.0F, 17.0F, 3.0F, new CubeDeformation(0.021F)).texOffs(208, 225).addBox(9.0F, -25.0F, -15.0F, 3.0F, 19.0F, 4.0F, new CubeDeformation(0.077F)).texOffs(222, 225)
						.addBox(-12.0F, -25.0F, -15.0F, 3.0F, 19.0F, 4.0F, new CubeDeformation(0.042F)).texOffs(130, 354).addBox(-10.0F, -8.0F, -15.0F, 20.0F, 3.0F, 4.0F, new CubeDeformation(0.008F)).texOffs(178, 354)
						.addBox(-10.0F, -27.0F, -15.0F, 20.0F, 3.0F, 4.0F, new CubeDeformation(0.064F)).texOffs(144, 365).addBox(2.0F, -39.0F, -11.4F, 5.0F, 3.0F, 2.0F, new CubeDeformation(0.029F)).texOffs(158, 365)
						.addBox(-7.0F, -39.0F, -11.4F, 5.0F, 3.0F, 2.0F, new CubeDeformation(0.085F)).texOffs(244, 365).addBox(6.4F, -42.4F, -11.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.051F)).texOffs(250, 365)
						.addBox(-8.4F, -42.4F, -11.0F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.016F)).texOffs(0, 372).addBox(1.0F, -43.0F, -11.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.072F)).texOffs(6, 372)
						.addBox(-3.0F, -43.0F, -11.0F, 2.0F, 1.0F, 1.0F, new CubeDeformation(0.037F)).texOffs(226, 354).addBox(-6.0F, -34.0F, -11.6F, 12.0F, 5.0F, 2.0F, new CubeDeformation(0.003F)).texOffs(228, 365)
						.addBox(-5.0F, -34.4F, -12.4F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.059F)).texOffs(232, 365).addBox(-2.0F, -34.4F, -12.4F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.024F)).texOffs(236, 365)
						.addBox(1.0F, -34.4F, -12.4F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.08F)).texOffs(240, 365).addBox(4.0F, -34.4F, -12.4F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.046F)).texOffs(0, 313)
						.addBox(10.0F, -38.0F, -5.0F, 9.0F, 3.0F, 12.0F, new CubeDeformation(0.011F)).texOffs(42, 313).addBox(-19.0F, -38.0F, -5.0F, 9.0F, 3.0F, 12.0F, new CubeDeformation(0.067F)).texOffs(0, 328)
						.addBox(12.0F, -15.0F, 2.0F, 8.0F, 3.0F, 11.0F, new CubeDeformation(0.032F)).texOffs(38, 328).addBox(-20.0F, -15.0F, 2.0F, 8.0F, 3.0F, 11.0F, new CubeDeformation(0.088F)).texOffs(0, 354)
						.addBox(-6.0F, -20.0F, 10.6F, 13.0F, 3.0F, 8.0F, new CubeDeformation(0.054F)).texOffs(216, 328).addBox(9.4F, -32.0F, -4.0F, 2.0F, 6.0F, 6.0F, new CubeDeformation(0.019F)).texOffs(232, 328)
						.addBox(-11.4F, -32.0F, -4.0F, 2.0F, 6.0F, 6.0F, new CubeDeformation(0.075F)),
				PartPose.offset(0.0F, -12.0F, 0.0F));
		PartDefinition cap = body.addOrReplaceChild("cap",
				CubeListBuilder.create().texOffs(0, 69).addBox(-26.0F, -9.0F, -26.0F, 52.0F, 9.0F, 52.0F, new CubeDeformation(0.04F)).texOffs(102, 178).addBox(-19.0F, -17.0F, -19.0F, 38.0F, 9.0F, 38.0F, new CubeDeformation(0.006F)).texOffs(0, 225)
						.addBox(-11.0F, -24.0F, -11.0F, 22.0F, 8.0F, 22.0F, new CubeDeformation(0.062F)).texOffs(76, 328).addBox(-4.0F, -29.0F, -4.0F, 8.0F, 6.0F, 8.0F, new CubeDeformation(0.027F)).texOffs(0, 130)
						.addBox(-23.0F, 0.0F, -23.0F, 46.0F, 2.0F, 46.0F, new CubeDeformation(0.083F)).texOffs(86, 354).addBox(-20.0F, 1.0F, -14.0F, 1.0F, 9.0F, 1.0F, new CubeDeformation(0.049F)).texOffs(24, 365)
						.addBox(-21.0F, 9.0F, -15.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.014F)).texOffs(84, 313).addBox(14.0F, 1.0F, -19.0F, 1.0F, 14.0F, 1.0F, new CubeDeformation(0.07F)).texOffs(36, 365)
						.addBox(13.0F, 14.0F, -20.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.035F)).texOffs(126, 276).addBox(-17.0F, 1.0F, 13.0F, 1.0F, 19.0F, 1.0F, new CubeDeformation(0.001F)).texOffs(48, 365)
						.addBox(-18.0F, 19.0F, 12.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.057F)).texOffs(248, 328).addBox(18.0F, 1.0F, 12.0F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.022F)).texOffs(60, 365)
						.addBox(17.0F, 11.0F, 11.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.078F)).texOffs(206, 276).addBox(2.0F, 1.0F, -23.0F, 1.0F, 16.0F, 1.0F, new CubeDeformation(0.044F)).texOffs(72, 365)
						.addBox(1.0F, 16.0F, -24.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.009F)).texOffs(236, 225).addBox(-23.0F, 1.0F, 2.0F, 1.0F, 21.0F, 1.0F, new CubeDeformation(0.065F)).texOffs(84, 365)
						.addBox(-24.0F, 21.0F, 1.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.03F)).texOffs(108, 328).addBox(21.0F, 1.0F, -4.0F, 1.0F, 13.0F, 1.0F, new CubeDeformation(0.086F)).texOffs(96, 365)
						.addBox(20.0F, 13.0F, -5.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.052F)).texOffs(130, 276).addBox(-6.0F, 1.0F, 21.0F, 1.0F, 18.0F, 1.0F, new CubeDeformation(0.017F)).texOffs(108, 365)
						.addBox(-7.0F, 18.0F, 20.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.073F)).texOffs(42, 354).addBox(8.0F, 1.0F, 19.0F, 1.0F, 10.0F, 1.0F, new CubeDeformation(0.039F)).texOffs(120, 365)
						.addBox(7.0F, 10.0F, 18.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.004F)).texOffs(210, 276).addBox(-12.0F, 1.0F, -22.0F, 1.0F, 15.0F, 1.0F, new CubeDeformation(0.06F)).texOffs(132, 365)
						.addBox(-13.0F, 15.0F, -23.0F, 3.0F, 3.0F, 3.0F, new CubeDeformation(0.025F)),
				PartPose.offset(0.0F, -44.0F, 0.0F));
		PartDefinition sprout_l = body.addOrReplaceChild("sprout_l",
				CubeListBuilder.create().texOffs(190, 276).addBox(-2.0F, -12.0F, -2.0F, 4.0F, 14.0F, 4.0F, new CubeDeformation(0.081F)).texOffs(136, 225).addBox(-9.0F, -17.0F, -9.0F, 18.0F, 6.0F, 18.0F, new CubeDeformation(0.047F)).texOffs(112, 328)
						.addBox(-5.0F, -20.0F, -5.0F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.012F)).texOffs(88, 313).addBox(-7.0F, -11.4F, -7.0F, 14.0F, 1.0F, 14.0F, new CubeDeformation(0.068F)),
				PartPose.offsetAndRotation(11.0F, -32.0F, 9.0F, -0.2094F, 0.0F, 0.6981F));
		PartDefinition sprout_r = body.addOrReplaceChild("sprout_r", CubeListBuilder.create().texOffs(144, 313).addBox(-2.0F, -9.0F, -2.0F, 4.0F, 11.0F, 4.0F, new CubeDeformation(0.033F)).texOffs(134, 276)
				.addBox(-7.0F, -13.0F, -7.0F, 14.0F, 5.0F, 14.0F, new CubeDeformation(0.089F)).texOffs(46, 354).addBox(-5.0F, -8.4F, -5.0F, 10.0F, 1.0F, 10.0F, new CubeDeformation(0.055F)),
				PartPose.offsetAndRotation(-11.0F, -20.0F, 9.0F, -0.1745F, 0.0F, -0.9076F));
		PartDefinition arm_l = body.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(88, 225).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 23.0F, 6.0F, new CubeDeformation(0.02F)).texOffs(0, 342).addBox(-4.0F, 5.0F, -4.0F, 8.0F, 4.0F, 8.0F, new CubeDeformation(0.076F)),
				PartPose.offsetAndRotation(10.0F, -31.0F, -3.0F, -0.1745F, 0.0F, -0.7679F));
		PartDefinition claw_l = arm_l.addOrReplaceChild("claw_l",
				CubeListBuilder.create().texOffs(0, 255).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 16.0F, 5.0F, new CubeDeformation(0.042F)).texOffs(152, 328).addBox(-4.0F, 13.0F, -4.0F, 8.0F, 5.0F, 8.0F, new CubeDeformation(0.007F)).texOffs(160, 313)
						.addBox(-4.0F, 17.0F, -4.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.063F)).texOffs(168, 313).addBox(-1.0F, 17.0F, -5.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.028F)).texOffs(176, 313)
						.addBox(2.0F, 17.0F, -4.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.084F)).texOffs(184, 313).addBox(-1.0F, 17.0F, 3.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.05F)),
				PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, -0.3142F, 0.0F, 0.6632F));
		PartDefinition hand_l = body.addOrReplaceChild("hand_l",
				CubeListBuilder.create().texOffs(214, 276).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 13.0F, 3.0F, new CubeDeformation(0.015F)).texOffs(90, 354).addBox(-2.5F, 11.0F, -2.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.071F)).texOffs(0, 365)
						.addBox(-2.5F, 14.0F, -2.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.037F)).texOffs(4, 365).addBox(-0.5F, 14.0F, -2.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.002F)).texOffs(8, 365)
						.addBox(1.5F, 14.0F, -2.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.058F)),
				PartPose.offsetAndRotation(12.0F, -20.0F, -8.0F, -1.0123F, -0.7679F, 0.0F));
		PartDefinition arm_r = body.addOrReplaceChild("arm_r",
				CubeListBuilder.create().texOffs(112, 225).addBox(-3.0F, -3.0F, -3.0F, 6.0F, 23.0F, 6.0F, new CubeDeformation(0.023F)).texOffs(32, 342).addBox(-4.0F, 5.0F, -4.0F, 8.0F, 4.0F, 8.0F, new CubeDeformation(0.079F)),
				PartPose.offsetAndRotation(-10.0F, -31.0F, -3.0F, -0.1745F, 0.0F, 0.7679F));
		PartDefinition claw_r = arm_r.addOrReplaceChild("claw_r",
				CubeListBuilder.create().texOffs(20, 255).addBox(-2.5F, -1.0F, -2.5F, 5.0F, 16.0F, 5.0F, new CubeDeformation(0.045F)).texOffs(184, 328).addBox(-4.0F, 13.0F, -4.0F, 8.0F, 5.0F, 8.0F, new CubeDeformation(0.01F)).texOffs(192, 313)
						.addBox(-4.0F, 17.0F, -4.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.066F)).texOffs(200, 313).addBox(-1.0F, 17.0F, -5.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.032F)).texOffs(208, 313)
						.addBox(2.0F, 17.0F, -4.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.087F)).texOffs(216, 313).addBox(-1.0F, 17.0F, 3.0F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.053F)),
				PartPose.offsetAndRotation(0.0F, 19.0F, 0.0F, -0.3142F, 0.0F, -0.6632F));
		PartDefinition hand_r = body.addOrReplaceChild("hand_r",
				CubeListBuilder.create().texOffs(226, 276).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 13.0F, 3.0F, new CubeDeformation(0.018F)).texOffs(110, 354).addBox(-2.5F, 11.0F, -2.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.074F)).texOffs(12, 365)
						.addBox(-2.5F, 14.0F, -2.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.04F)).texOffs(16, 365).addBox(-0.5F, 14.0F, -2.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.005F)).texOffs(20, 365)
						.addBox(1.5F, 14.0F, -2.0F, 1.0F, 6.0F, 1.0F, new CubeDeformation(0.061F)),
				PartPose.offsetAndRotation(-12.0F, -20.0F, -8.0F, -1.0123F, 0.7679F, 0.0F));
		PartDefinition root0 = mother.addOrReplaceChild("root0",
				CubeListBuilder.create().texOffs(40, 255).addBox(-4.0F, -3.0F, -2.0F, 8.0F, 8.0F, 13.0F, new CubeDeformation(0.026F)).texOffs(0, 297).addBox(-3.0F, 3.0F, 8.0F, 6.0F, 5.0F, 11.0F, new CubeDeformation(0.082F)).texOffs(64, 342)
						.addBox(-1.5F, 7.0F, 16.0F, 3.0F, 3.0F, 9.0F, new CubeDeformation(0.048F)).texOffs(172, 365).addBox(-1.0F, 1.0F, 5.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.013F)),
				PartPose.offsetAndRotation(0.0F, -11.0F, 8.0F, -0.2443F, 0.0F, 0.0F));
		PartDefinition root1 = mother.addOrReplaceChild("root1",
				CubeListBuilder.create().texOffs(82, 255).addBox(-4.0F, -3.0F, -2.0F, 8.0F, 8.0F, 13.0F, new CubeDeformation(0.069F)).texOffs(34, 297).addBox(-3.0F, 3.0F, 8.0F, 6.0F, 5.0F, 11.0F, new CubeDeformation(0.035F)).texOffs(88, 342)
						.addBox(-1.5F, 7.0F, 16.0F, 3.0F, 3.0F, 9.0F, new CubeDeformation(0.0F)).texOffs(180, 365).addBox(-1.0F, 1.0F, 5.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.056F)),
				PartPose.offsetAndRotation(6.2172F, -11.0F, 5.0346F, -0.2443F, 0.8901F, 0.0F));
		PartDefinition root2 = mother.addOrReplaceChild("root2",
				CubeListBuilder.create().texOffs(124, 255).addBox(-4.0F, -3.0F, -2.0F, 8.0F, 8.0F, 13.0F, new CubeDeformation(0.021F)).texOffs(68, 297).addBox(-3.0F, 3.0F, 8.0F, 6.0F, 5.0F, 11.0F, new CubeDeformation(0.077F)).texOffs(112, 342)
						.addBox(-1.5F, 7.0F, 16.0F, 3.0F, 3.0F, 9.0F, new CubeDeformation(0.043F)).texOffs(188, 365).addBox(-1.0F, 1.0F, 5.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.008F)),
				PartPose.offsetAndRotation(7.795F, -11.0F, -1.7996F, -0.2443F, 1.7977F, 0.0F));
		PartDefinition root3 = mother.addOrReplaceChild("root3",
				CubeListBuilder.create().texOffs(166, 255).addBox(-4.0F, -3.0F, -2.0F, 8.0F, 8.0F, 13.0F, new CubeDeformation(0.064F)).texOffs(102, 297).addBox(-3.0F, 3.0F, 8.0F, 6.0F, 5.0F, 11.0F, new CubeDeformation(0.03F)).texOffs(136, 342)
						.addBox(-1.5F, 7.0F, 16.0F, 3.0F, 3.0F, 9.0F, new CubeDeformation(0.085F)).texOffs(196, 365).addBox(-1.0F, 1.0F, 5.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.051F)),
				PartPose.offsetAndRotation(3.507F, -11.0F, -7.1904F, -0.2443F, 2.6878F, 0.0F));
		PartDefinition root4 = mother.addOrReplaceChild("root4",
				CubeListBuilder.create().texOffs(208, 255).addBox(-4.0F, -3.0F, -2.0F, 8.0F, 8.0F, 13.0F, new CubeDeformation(0.016F)).texOffs(136, 297).addBox(-3.0F, 3.0F, 8.0F, 6.0F, 5.0F, 11.0F, new CubeDeformation(0.072F)).texOffs(160, 342)
						.addBox(-1.5F, 7.0F, 16.0F, 3.0F, 3.0F, 9.0F, new CubeDeformation(0.038F)).texOffs(204, 365).addBox(-1.0F, 1.0F, 5.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.003F)),
				PartPose.offsetAndRotation(-3.507F, -11.0F, -7.1904F, -0.2443F, 3.5954F, 0.0F));
		PartDefinition root5 = mother.addOrReplaceChild("root5",
				CubeListBuilder.create().texOffs(0, 276).addBox(-4.0F, -3.0F, -2.0F, 8.0F, 8.0F, 13.0F, new CubeDeformation(0.059F)).texOffs(170, 297).addBox(-3.0F, 3.0F, 8.0F, 6.0F, 5.0F, 11.0F, new CubeDeformation(0.024F)).texOffs(184, 342)
						.addBox(-1.5F, 7.0F, 16.0F, 3.0F, 3.0F, 9.0F, new CubeDeformation(0.08F)).texOffs(212, 365).addBox(-1.0F, 1.0F, 5.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.046F)),
				PartPose.offsetAndRotation(-7.795F, -11.0F, -1.7996F, -0.2443F, 4.4855F, 0.0F));
		PartDefinition root6 = mother.addOrReplaceChild("root6",
				CubeListBuilder.create().texOffs(42, 276).addBox(-4.0F, -3.0F, -2.0F, 8.0F, 8.0F, 13.0F, new CubeDeformation(0.011F)).texOffs(204, 297).addBox(-3.0F, 3.0F, 8.0F, 6.0F, 5.0F, 11.0F, new CubeDeformation(0.067F)).texOffs(208, 342)
						.addBox(-1.5F, 7.0F, 16.0F, 3.0F, 3.0F, 9.0F, new CubeDeformation(0.033F)).texOffs(220, 365).addBox(-1.0F, 1.0F, 5.0F, 2.0F, 3.0F, 2.0F, new CubeDeformation(0.088F)),
				PartPose.offsetAndRotation(-6.2172F, -11.0F, 5.0346F, -0.2443F, 5.3931F, 0.0F));
		return LayerDefinition.create(meshdefinition, 256, 384);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}