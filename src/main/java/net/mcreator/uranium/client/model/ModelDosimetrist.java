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
public class ModelDosimetrist extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_dosimetrist"), "main");
	public final ModelPart figure;
	public final ModelPart leg_l;
	public final ModelPart shin_l;
	public final ModelPart leg_r;
	public final ModelPart shin_r;
	public final ModelPart body;
	public final ModelPart coat_f;
	public final ModelPart coat_b;
	public final ModelPart coat_l;
	public final ModelPart coat_r;
	public final ModelPart neck;
	public final ModelPart head;
	public final ModelPart ribbon;
	public final ModelPart array;
	public final ModelPart dish0;
	public final ModelPart dish1;
	public final ModelPart dish2;
	public final ModelPart dish3;
	public final ModelPart dish4;
	public final ModelPart arm_l;
	public final ModelPart fore_l;
	public final ModelPart arm_r;
	public final ModelPart fore_r;
	public final ModelPart censer;

	public ModelDosimetrist(ModelPart root) {
		super(root);
		this.figure = root.getChild("figure");
		this.leg_l = this.figure.getChild("leg_l");
		this.shin_l = this.leg_l.getChild("shin_l");
		this.leg_r = this.figure.getChild("leg_r");
		this.shin_r = this.leg_r.getChild("shin_r");
		this.body = this.figure.getChild("body");
		this.coat_f = this.body.getChild("coat_f");
		this.coat_b = this.body.getChild("coat_b");
		this.coat_l = this.body.getChild("coat_l");
		this.coat_r = this.body.getChild("coat_r");
		this.neck = this.body.getChild("neck");
		this.head = this.neck.getChild("head");
		this.ribbon = this.head.getChild("ribbon");
		this.array = this.head.getChild("array");
		this.dish0 = this.array.getChild("dish0");
		this.dish1 = this.array.getChild("dish1");
		this.dish2 = this.array.getChild("dish2");
		this.dish3 = this.array.getChild("dish3");
		this.dish4 = this.array.getChild("dish4");
		this.arm_l = this.body.getChild("arm_l");
		this.fore_l = this.arm_l.getChild("fore_l");
		this.arm_r = this.body.getChild("arm_r");
		this.fore_r = this.arm_r.getChild("fore_r");
		this.censer = this.fore_l.getChild("censer");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition figure = partdefinition.addOrReplaceChild("figure", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition leg_l = figure.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(118, 36).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 19.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(4.0F, -36.0F, 0.0F));
		PartDefinition shin_l = leg_l.addOrReplaceChild("shin_l", CubeListBuilder.create().texOffs(0, 61).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 16.0F, 4.0F, new CubeDeformation(0.056F)).texOffs(76, 169)
				.addBox(-2.6F, 2.0F, -3.0F, 5.0F, 6.0F, 2.0F, new CubeDeformation(0.021F)).texOffs(124, 116).addBox(-3.0F, 15.0F, -7.0F, 6.0F, 3.0F, 11.0F, new CubeDeformation(0.077F)), PartPose.offset(0.0F, 18.0F, 0.0F));
		PartDefinition leg_r = figure.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(134, 36).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 19.0F, 4.0F, new CubeDeformation(0.042F)), PartPose.offset(-4.0F, -36.0F, 0.0F));
		PartDefinition shin_r = leg_r.addOrReplaceChild("shin_r", CubeListBuilder.create().texOffs(16, 61).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 16.0F, 4.0F, new CubeDeformation(0.008F)).texOffs(90, 169)
				.addBox(-2.6F, 2.0F, -3.0F, 5.0F, 6.0F, 2.0F, new CubeDeformation(0.064F)).texOffs(158, 116).addBox(-3.0F, 15.0F, -7.0F, 6.0F, 3.0F, 11.0F, new CubeDeformation(0.029F)), PartPose.offset(0.0F, 18.0F, 0.0F));
		PartDefinition body = figure.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(36, 0).addBox(-7.0F, -24.0F, -4.0F, 14.0F, 26.0F, 8.0F, new CubeDeformation(0.085F)).texOffs(0, 36).addBox(-9.0F, -27.0F, -6.0F, 18.0F, 14.0F, 11.0F, new CubeDeformation(0.051F)).texOffs(0, 81)
						.addBox(-12.0F, -29.0F, -7.0F, 24.0F, 5.0F, 13.0F, new CubeDeformation(0.016F)).texOffs(0, 99).addBox(-13.0F, -25.0F, -8.0F, 26.0F, 2.0F, 15.0F, new CubeDeformation(0.072F)).texOffs(112, 132)
						.addBox(-5.0F, -21.0F, -8.4F, 10.0F, 9.0F, 3.0F, new CubeDeformation(0.037F)).texOffs(164, 169).addBox(-4.0F, -20.0F, -9.2F, 5.0F, 5.0F, 1.0F, new CubeDeformation(0.003F)).texOffs(104, 169)
						.addBox(2.0F, -20.0F, -9.0F, 2.0F, 7.0F, 1.0F, new CubeDeformation(0.059F)).texOffs(60, 132).addBox(-8.0F, -9.0F, -5.0F, 16.0F, 3.0F, 10.0F, new CubeDeformation(0.024F)).texOffs(134, 0)
						.addBox(-6.0F, -26.0F, 5.0F, 12.0F, 20.0F, 6.0F, new CubeDeformation(0.08F)).texOffs(0, 178).addBox(-4.0F, -23.0F, 10.4F, 8.0F, 5.0F, 1.0F, new CubeDeformation(0.046F)).texOffs(110, 169)
						.addBox(1.0F, -14.0F, 10.4F, 3.0F, 6.0F, 2.0F, new CubeDeformation(0.011F)).texOffs(120, 169).addBox(-4.0F, -14.0F, 10.4F, 3.0F, 6.0F, 2.0F, new CubeDeformation(0.067F)).texOffs(74, 81)
						.addBox(6.0F, -22.0F, 4.0F, 2.0F, 16.0F, 2.0F, new CubeDeformation(0.032F)).texOffs(82, 81).addBox(-8.0F, -22.0F, 4.0F, 2.0F, 16.0F, 2.0F, new CubeDeformation(0.088F)),
				PartPose.offset(0.0F, -36.0F, 0.0F));
		PartDefinition coat_f = body.addOrReplaceChild("coat_f",
				CubeListBuilder.create().texOffs(118, 0).addBox(-8.0F, 0.0F, -1.0F, 7.0F, 27.0F, 1.0F, new CubeDeformation(0.054F)).texOffs(58, 36).addBox(1.0F, 0.0F, -1.4F, 7.0F, 24.0F, 1.0F, new CubeDeformation(0.019F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, -4.0F, -0.0873F, 0.0F, 0.0F));
		PartDefinition coat_b = body.addOrReplaceChild("coat_b", CubeListBuilder.create().texOffs(80, 0).addBox(-9.0F, 0.0F, 0.0F, 18.0F, 32.0F, 1.0F, new CubeDeformation(0.075F)).texOffs(154, 169)
				.addBox(-5.0F, 30.0F, 0.2F, 4.0F, 6.0F, 1.0F, new CubeDeformation(0.04F)).texOffs(38, 178).addBox(3.0F, 30.0F, 0.2F, 5.0F, 4.0F, 1.0F, new CubeDeformation(0.006F)), PartPose.offsetAndRotation(0.0F, -2.0F, 4.0F, 0.1571F, 0.0F, 0.0F));
		PartDefinition coat_l = body.addOrReplaceChild("coat_l", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -4.0F, 1.0F, 28.0F, 8.0F, new CubeDeformation(0.062F)), PartPose.offsetAndRotation(7.0F, -2.0F, 0.0F, 0.0F, 0.0F, -0.1222F));
		PartDefinition coat_r = body.addOrReplaceChild("coat_r", CubeListBuilder.create().texOffs(18, 0).addBox(-1.0F, 0.0F, -4.0F, 1.0F, 28.0F, 8.0F, new CubeDeformation(0.027F)), PartPose.offsetAndRotation(-7.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.1222F));
		PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create().texOffs(0, 116).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.083F)).texOffs(130, 169)
				.addBox(-3.0F, -4.0F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.049F)).texOffs(138, 132).addBox(-1.0F, -9.0F, 1.6F, 2.0F, 10.0F, 2.0F, new CubeDeformation(0.014F)),
				PartPose.offsetAndRotation(0.0F, -28.0F, -3.0F, 0.2793F, 0.0F, 0.0F));
		PartDefinition head = neck.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(150, 36).addBox(-5.0F, -12.0F, -7.0F, 10.0F, 12.0F, 11.0F, new CubeDeformation(0.07F)).texOffs(16, 116).addBox(-5.6F, -8.0F, -7.6F, 11.0F, 4.0F, 12.0F, new CubeDeformation(0.035F)).texOffs(0, 158)
						.addBox(-4.0F, -1.0F, -7.0F, 8.0F, 4.0F, 7.0F, new CubeDeformation(0.001F)).texOffs(108, 178).addBox(-3.0F, 0.0F, -7.8F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.057F)).texOffs(112, 178)
						.addBox(-1.0F, 0.0F, -7.8F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.022F)).texOffs(116, 178).addBox(1.0F, 0.0F, -7.8F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.078F)).texOffs(30, 158)
						.addBox(-2.0F, -5.0F, -13.0F, 4.0F, 5.0F, 6.0F, new CubeDeformation(0.044F)).texOffs(50, 178).addBox(-1.5F, -4.4F, -14.0F, 3.0F, 4.0F, 1.0F, new CubeDeformation(0.009F)).texOffs(32, 61)
						.addBox(-6.6F, -14.0F, -5.0F, 13.0F, 9.0F, 11.0F, new CubeDeformation(0.065F)).texOffs(50, 158).addBox(-5.0F, -16.0F, -2.0F, 10.0F, 3.0F, 8.0F, new CubeDeformation(0.03F)),
				PartPose.offsetAndRotation(0.0F, -9.0F, 0.0F, -0.2443F, 0.0F, 0.0F));
		PartDefinition ribbon = head.addOrReplaceChild("ribbon",
				CubeListBuilder.create().texOffs(80, 61).addBox(-3.0F, 0.0F, 0.0F, 2.0F, 18.0F, 1.0F, new CubeDeformation(0.086F)).texOffs(62, 116).addBox(1.0F, 0.0F, 0.3F, 2.0F, 14.0F, 1.0F, new CubeDeformation(0.052F)),
				PartPose.offsetAndRotation(0.0F, -6.0F, 5.0F, 0.384F, 0.0F, 0.0F));
		PartDefinition array = head.addOrReplaceChild("array", CubeListBuilder.create().texOffs(114, 158).addBox(-3.0F, -3.0F, -1.0F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.017F)), PartPose.offset(0.0F, -7.0F, 5.0F));
		PartDefinition dish0 = array.addOrReplaceChild("dish0",
				CubeListBuilder.create().texOffs(86, 61).addBox(-1.0F, -17.0F, 0.0F, 2.0F, 17.0F, 2.0F, new CubeDeformation(0.073F)).texOffs(146, 132).addBox(-5.5F, -27.0F, -0.6F, 11.0F, 11.0F, 1.0F, new CubeDeformation(0.039F)).texOffs(132, 158)
						.addBox(-4.0F, -25.5F, -1.6F, 8.0F, 8.0F, 1.0F, new CubeDeformation(0.004F)).texOffs(58, 178).addBox(-1.5F, -23.0F, -3.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.06F)).texOffs(18, 178)
						.addBox(-0.5F, -31.0F, 0.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.025F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2443F, 0.0F, -1.3614F));
		PartDefinition dish1 = array.addOrReplaceChild("dish1",
				CubeListBuilder.create().texOffs(94, 61).addBox(-1.0F, -17.0F, 0.0F, 2.0F, 17.0F, 2.0F, new CubeDeformation(0.081F)).texOffs(0, 146).addBox(-5.5F, -27.0F, -0.6F, 11.0F, 11.0F, 1.0F, new CubeDeformation(0.047F)).texOffs(150, 158)
						.addBox(-4.0F, -25.5F, -1.6F, 8.0F, 8.0F, 1.0F, new CubeDeformation(0.012F)).texOffs(68, 178).addBox(-1.5F, -23.0F, -3.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.068F)).texOffs(22, 178)
						.addBox(-0.5F, -31.0F, 0.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.033F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2443F, 0.0F, -0.6807F));
		PartDefinition dish2 = array.addOrReplaceChild("dish2",
				CubeListBuilder.create().texOffs(102, 61).addBox(-1.0F, -17.0F, 0.0F, 2.0F, 17.0F, 2.0F, new CubeDeformation(0.089F)).texOffs(24, 146).addBox(-5.5F, -27.0F, -0.6F, 11.0F, 11.0F, 1.0F, new CubeDeformation(0.055F)).texOffs(168, 158)
						.addBox(-4.0F, -25.5F, -1.6F, 8.0F, 8.0F, 1.0F, new CubeDeformation(0.02F)).texOffs(78, 178).addBox(-1.5F, -23.0F, -3.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.076F)).texOffs(26, 178)
						.addBox(-0.5F, -31.0F, 0.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.042F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2443F, 0.0F, 0.0F));
		PartDefinition dish3 = array.addOrReplaceChild("dish3",
				CubeListBuilder.create().texOffs(110, 61).addBox(-1.0F, -17.0F, 0.0F, 2.0F, 17.0F, 2.0F, new CubeDeformation(0.007F)).texOffs(48, 146).addBox(-5.5F, -27.0F, -0.6F, 11.0F, 11.0F, 1.0F, new CubeDeformation(0.063F)).texOffs(0, 169)
						.addBox(-4.0F, -25.5F, -1.6F, 8.0F, 8.0F, 1.0F, new CubeDeformation(0.028F)).texOffs(88, 178).addBox(-1.5F, -23.0F, -3.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.084F)).texOffs(30, 178)
						.addBox(-0.5F, -31.0F, 0.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.05F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2443F, 0.0F, 0.6807F));
		PartDefinition dish4 = array.addOrReplaceChild("dish4",
				CubeListBuilder.create().texOffs(118, 61).addBox(-1.0F, -17.0F, 0.0F, 2.0F, 17.0F, 2.0F, new CubeDeformation(0.015F)).texOffs(72, 146).addBox(-5.5F, -27.0F, -0.6F, 11.0F, 11.0F, 1.0F, new CubeDeformation(0.071F)).texOffs(18, 169)
						.addBox(-4.0F, -25.5F, -1.6F, 8.0F, 8.0F, 1.0F, new CubeDeformation(0.037F)).texOffs(98, 178).addBox(-1.5F, -23.0F, -3.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.002F)).texOffs(34, 178)
						.addBox(-0.5F, -31.0F, 0.0F, 1.0F, 5.0F, 1.0F, new CubeDeformation(0.058F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.2443F, 0.0F, 1.3614F));
		PartDefinition arm_l = body.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(82, 99).addBox(-4.0F, -4.0F, -5.0F, 8.0F, 7.0F, 10.0F, new CubeDeformation(0.023F)).texOffs(74, 36).addBox(-2.5F, 1.0F, -3.0F, 5.0F, 18.0F, 6.0F, new CubeDeformation(0.079F)),
				PartPose.offset(11.0F, -24.0F, 0.0F));
		PartDefinition fore_l = arm_l.addOrReplaceChild("fore_l",
				CubeListBuilder.create().texOffs(68, 116).addBox(-3.4F, -1.0F, -3.4F, 7.0F, 8.0F, 7.0F, new CubeDeformation(0.045F)).texOffs(118, 99).addBox(-1.5F, 5.0F, -1.5F, 3.0F, 14.0F, 3.0F, new CubeDeformation(0.01F)).texOffs(36, 169)
						.addBox(-2.5F, 17.0F, -2.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.066F)).texOffs(0, 132).addBox(-2.4F, 20.0F, -2.2F, 1.0F, 13.0F, 1.0F, new CubeDeformation(0.032F)).texOffs(4, 132)
						.addBox(0.2F, 20.0F, -2.6F, 1.0F, 13.0F, 1.0F, new CubeDeformation(0.087F)).texOffs(8, 132).addBox(1.6F, 20.0F, -0.4F, 1.0F, 13.0F, 1.0F, new CubeDeformation(0.053F)).texOffs(12, 132)
						.addBox(-1.0F, 20.0F, 1.4F, 1.0F, 13.0F, 1.0F, new CubeDeformation(0.018F)),
				PartPose.offset(0.0F, 18.0F, 0.0F));
		PartDefinition arm_r = body.addOrReplaceChild("arm_r",
				CubeListBuilder.create().texOffs(130, 99).addBox(-4.0F, -4.0F, -5.0F, 8.0F, 7.0F, 10.0F, new CubeDeformation(0.074F)).texOffs(96, 36).addBox(-2.5F, 1.0F, -3.0F, 5.0F, 18.0F, 6.0F, new CubeDeformation(0.04F)),
				PartPose.offset(-11.0F, -24.0F, 0.0F));
		PartDefinition fore_r = arm_r.addOrReplaceChild("fore_r",
				CubeListBuilder.create().texOffs(96, 116).addBox(-3.4F, -1.0F, -3.4F, 7.0F, 8.0F, 7.0F, new CubeDeformation(0.005F)).texOffs(166, 99).addBox(-1.5F, 5.0F, -1.5F, 3.0F, 14.0F, 3.0F, new CubeDeformation(0.061F)).texOffs(56, 169)
						.addBox(-2.5F, 17.0F, -2.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.026F)).texOffs(16, 132).addBox(-2.4F, 20.0F, -2.2F, 1.0F, 13.0F, 1.0F, new CubeDeformation(0.082F)).texOffs(20, 132)
						.addBox(0.2F, 20.0F, -2.6F, 1.0F, 13.0F, 1.0F, new CubeDeformation(0.048F)).texOffs(24, 132).addBox(1.6F, 20.0F, -0.4F, 1.0F, 13.0F, 1.0F, new CubeDeformation(0.013F)).texOffs(28, 132)
						.addBox(-1.0F, 20.0F, 1.4F, 1.0F, 13.0F, 1.0F, new CubeDeformation(0.069F)),
				PartPose.offset(0.0F, 18.0F, 0.0F));
		PartDefinition censer = fore_l.addOrReplaceChild("censer",
				CubeListBuilder.create().texOffs(96, 146).addBox(-0.5F, 0.0F, -0.5F, 1.0F, 11.0F, 1.0F, new CubeDeformation(0.035F)).texOffs(90, 81).addBox(-4.0F, 10.0F, -4.0F, 8.0F, 10.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(100, 146)
						.addBox(-5.0F, 9.0F, -5.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.056F)).texOffs(140, 146).addBox(-5.0F, 19.0F, -5.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.021F)).texOffs(32, 132)
						.addBox(-2.5F, 12.0F, -4.6F, 5.0F, 5.0F, 9.0F, new CubeDeformation(0.077F)).texOffs(86, 158).addBox(-4.6F, 12.0F, -2.5F, 9.0F, 5.0F, 5.0F, new CubeDeformation(0.043F)),
				PartPose.offset(0.0F, 20.0F, -4.0F));
		return LayerDefinition.create(meshdefinition, 192, 192);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}