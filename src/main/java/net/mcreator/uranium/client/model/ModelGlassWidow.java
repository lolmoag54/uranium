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
public class ModelGlassWidow extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_glass_widow"), "main");
	public final ModelPart widow;
	public final ModelPart body;
	public final ModelPart torso;
	public final ModelPart head;
	public final ModelPart veil;
	public final ModelPart arm_l;
	public final ModelPart scythe_l;
	public final ModelPart arm_r;
	public final ModelPart scythe_r;
	public final ModelPart abdomen;
	public final ModelPart plates;
	public final ModelPart plate0;
	public final ModelPart plate1;
	public final ModelPart plate2;
	public final ModelPart plate3;
	public final ModelPart plate4;
	public final ModelPart plate5;
	public final ModelPart plate6;
	public final ModelPart leg_l0;
	public final ModelPart tip_l0;
	public final ModelPart leg_l1;
	public final ModelPart tip_l1;
	public final ModelPart leg_l2;
	public final ModelPart tip_l2;
	public final ModelPart leg_l3;
	public final ModelPart tip_l3;
	public final ModelPart leg_r0;
	public final ModelPart tip_r0;
	public final ModelPart leg_r1;
	public final ModelPart tip_r1;
	public final ModelPart leg_r2;
	public final ModelPart tip_r2;
	public final ModelPart leg_r3;
	public final ModelPart tip_r3;

	public ModelGlassWidow(ModelPart root) {
		super(root);
		this.widow = root.getChild("widow");
		this.body = this.widow.getChild("body");
		this.torso = this.body.getChild("torso");
		this.head = this.torso.getChild("head");
		this.veil = this.head.getChild("veil");
		this.arm_l = this.torso.getChild("arm_l");
		this.scythe_l = this.arm_l.getChild("scythe_l");
		this.arm_r = this.torso.getChild("arm_r");
		this.scythe_r = this.arm_r.getChild("scythe_r");
		this.abdomen = this.body.getChild("abdomen");
		this.plates = this.abdomen.getChild("plates");
		this.plate0 = this.plates.getChild("plate0");
		this.plate1 = this.plates.getChild("plate1");
		this.plate2 = this.plates.getChild("plate2");
		this.plate3 = this.plates.getChild("plate3");
		this.plate4 = this.plates.getChild("plate4");
		this.plate5 = this.plates.getChild("plate5");
		this.plate6 = this.plates.getChild("plate6");
		this.leg_l0 = this.body.getChild("leg_l0");
		this.tip_l0 = this.leg_l0.getChild("tip_l0");
		this.leg_l1 = this.body.getChild("leg_l1");
		this.tip_l1 = this.leg_l1.getChild("tip_l1");
		this.leg_l2 = this.body.getChild("leg_l2");
		this.tip_l2 = this.leg_l2.getChild("tip_l2");
		this.leg_l3 = this.body.getChild("leg_l3");
		this.tip_l3 = this.leg_l3.getChild("tip_l3");
		this.leg_r0 = this.body.getChild("leg_r0");
		this.tip_r0 = this.leg_r0.getChild("tip_r0");
		this.leg_r1 = this.body.getChild("leg_r1");
		this.tip_r1 = this.leg_r1.getChild("tip_r1");
		this.leg_r2 = this.body.getChild("leg_r2");
		this.tip_r2 = this.leg_r2.getChild("tip_r2");
		this.leg_r3 = this.body.getChild("leg_r3");
		this.tip_r3 = this.leg_r3.getChild("tip_r3");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition widow = partdefinition.addOrReplaceChild("widow", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition body = widow.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(106, 0).addBox(-10.0F, -6.0F, -13.0F, 20.0F, 12.0F, 22.0F, new CubeDeformation(0.0F)).texOffs(118, 99).addBox(-8.0F, -9.0F, -9.0F, 16.0F, 4.0F, 15.0F, new CubeDeformation(0.056F)).texOffs(196, 119)
						.addBox(-6.0F, 0.0F, -17.0F, 12.0F, 6.0F, 6.0F, new CubeDeformation(0.021F)).texOffs(104, 138).addBox(1.0F, 4.0F, -19.0F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.077F)).texOffs(116, 138)
						.addBox(-4.0F, 4.0F, -19.0F, 3.0F, 8.0F, 3.0F, new CubeDeformation(0.042F)).texOffs(232, 194).addBox(5.0F, -4.0F, -14.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.008F)).texOffs(242, 194)
						.addBox(-8.0F, -4.0F, -14.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.064F)).texOffs(168, 205).addBox(2.0F, 1.0F, -17.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.029F)).texOffs(174, 205)
						.addBox(-4.0F, 1.0F, -17.6F, 2.0F, 2.0F, 1.0F, new CubeDeformation(0.085F)),
				PartPose.offset(0.0F, -28.0F, 0.0F));
		PartDefinition torso = body.addOrReplaceChild("torso",
				CubeListBuilder.create().texOffs(200, 77).addBox(-3.5F, -13.0F, -3.0F, 7.0F, 14.0F, 6.0F, new CubeDeformation(0.051F)).texOffs(172, 50).addBox(-7.0F, -27.0F, -5.0F, 14.0F, 15.0F, 9.0F, new CubeDeformation(0.016F)).texOffs(240, 161)
						.addBox(-3.0F, -23.0F, -6.0F, 6.0F, 7.0F, 2.0F, new CubeDeformation(0.072F)).texOffs(128, 138).addBox(-7.6F, -25.0F, -5.6F, 15.0F, 1.0F, 10.0F, new CubeDeformation(0.037F)).texOffs(178, 138)
						.addBox(-7.6F, -21.0F, -5.6F, 15.0F, 1.0F, 10.0F, new CubeDeformation(0.003F)).texOffs(0, 150).addBox(-7.6F, -17.0F, -5.6F, 15.0F, 1.0F, 10.0F, new CubeDeformation(0.059F)).texOffs(142, 119)
						.addBox(-9.0F, -29.0F, -5.0F, 18.0F, 4.0F, 9.0F, new CubeDeformation(0.024F)),
				PartPose.offsetAndRotation(0.0F, -5.0F, -8.0F, -0.1396F, 0.0F, 0.0F));
		PartDefinition head = torso.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 171).addBox(-2.0F, -3.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.08F)).texOffs(0, 99).addBox(-5.0F, -13.0F, -5.0F, 10.0F, 11.0F, 9.0F, new CubeDeformation(0.046F)).texOffs(180, 205)
						.addBox(1.0F, -9.0F, -5.8F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.011F)).texOffs(188, 205).addBox(-4.0F, -9.0F, -5.8F, 3.0F, 2.0F, 1.0F, new CubeDeformation(0.067F)).texOffs(196, 205)
						.addBox(1.5F, -6.0F, -5.7F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.032F)).texOffs(200, 205).addBox(-2.5F, -6.0F, -5.7F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.088F)).texOffs(204, 205)
						.addBox(3.0F, -11.4F, -5.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.054F)).texOffs(208, 205).addBox(-4.0F, -11.4F, -5.6F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.019F)).texOffs(224, 200)
						.addBox(-0.5F, -5.0F, -5.9F, 1.0F, 3.0F, 1.0F, new CubeDeformation(0.075F)),
				PartPose.offset(0.0F, -28.0F, 0.0F));
		PartDefinition veil = head.addOrReplaceChild("veil",
				CubeListBuilder.create().texOffs(90, 119).addBox(-6.5F, -2.0F, -6.5F, 13.0F, 3.0F, 13.0F, new CubeDeformation(0.04F)).texOffs(190, 0).addBox(-6.0F, 0.0F, 5.0F, 12.0F, 26.0F, 2.0F, new CubeDeformation(0.006F)).texOffs(128, 50)
						.addBox(5.4F, 0.0F, -4.0F, 2.0F, 17.0F, 9.0F, new CubeDeformation(0.062F)).texOffs(150, 50).addBox(-7.4F, 0.0F, -4.0F, 2.0F, 17.0F, 9.0F, new CubeDeformation(0.027F)).texOffs(50, 150)
						.addBox(-1.0F, -10.0F, -6.0F, 2.0F, 9.0F, 2.0F, new CubeDeformation(0.083F)).texOffs(16, 171).addBox(3.0F, -7.0F, -6.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.049F)).texOffs(24, 171)
						.addBox(-5.0F, -7.0F, -6.0F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.014F)).texOffs(176, 180).addBox(5.6F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.07F)).texOffs(184, 180)
						.addBox(-7.6F, -5.0F, -1.0F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.035F)),
				PartPose.offset(0.0F, -13.0F, 0.0F));
		PartDefinition arm_l = torso.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(50, 119).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 15.0F, 3.0F, new CubeDeformation(0.001F)).texOffs(58, 150).addBox(-2.4F, -3.0F, -2.6F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.057F)),
				PartPose.offsetAndRotation(9.0F, -26.0F, 0.0F, -0.5934F, 0.0F, -0.2793F));
		PartDefinition scythe_l = arm_l.addOrReplaceChild("scythe_l", CubeListBuilder.create().texOffs(32, 171).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.022F)).texOffs(218, 0)
				.addBox(-1.0F, 3.0F, -2.0F, 2.0F, 24.0F, 4.0F, new CubeDeformation(0.078F)).texOffs(74, 119).addBox(-0.5F, 10.0F, -4.0F, 1.0F, 14.0F, 3.0F, new CubeDeformation(0.044F)),
				PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, -1.0821F, 0.0F, 0.0F));
		PartDefinition arm_r = torso.addOrReplaceChild("arm_r",
				CubeListBuilder.create().texOffs(62, 119).addBox(-1.5F, -1.5F, -1.5F, 3.0F, 15.0F, 3.0F, new CubeDeformation(0.009F)).texOffs(78, 150).addBox(-2.4F, -3.0F, -2.6F, 5.0F, 5.0F, 5.0F, new CubeDeformation(0.065F)),
				PartPose.offsetAndRotation(-9.0F, -26.0F, 0.0F, -0.5934F, 0.0F, 0.2793F));
		PartDefinition scythe_r = arm_r.addOrReplaceChild("scythe_r", CubeListBuilder.create().texOffs(44, 171).addBox(-1.5F, -1.0F, -1.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.03F)).texOffs(230, 0)
				.addBox(-1.0F, 3.0F, -2.0F, 2.0F, 24.0F, 4.0F, new CubeDeformation(0.086F)).texOffs(82, 119).addBox(-0.5F, 10.0F, -4.0F, 1.0F, 14.0F, 3.0F, new CubeDeformation(0.052F)),
				PartPose.offsetAndRotation(0.0F, 13.0F, 0.0F, -1.0821F, 0.0F, 0.0F));
		PartDefinition abdomen = body.addOrReplaceChild("abdomen",
				CubeListBuilder.create().texOffs(0, 0).addBox(-13.0F, -17.0F, 0.0F, 26.0F, 23.0F, 27.0F, new CubeDeformation(0.017F)).texOffs(0, 77).addBox(-9.0F, -20.0F, 4.0F, 18.0F, 4.0F, 18.0F, new CubeDeformation(0.073F)).texOffs(192, 180)
						.addBox(-6.0F, -12.0F, 26.4F, 12.0F, 5.0F, 2.0F, new CubeDeformation(0.039F)).texOffs(0, 188).addBox(-2.0F, -8.0F, 26.4F, 4.0F, 4.0F, 2.0F, new CubeDeformation(0.004F)).texOffs(220, 180)
						.addBox(-6.0F, -5.0F, 26.4F, 12.0F, 5.0F, 2.0F, new CubeDeformation(0.06F)).texOffs(232, 119).addBox(-3.0F, -3.0F, 27.0F, 6.0F, 6.0F, 6.0F, new CubeDeformation(0.025F)),
				PartPose.offsetAndRotation(0.0F, -4.0F, 8.0F, 0.3491F, 0.0F, 0.0F));
		PartDefinition plates = abdomen.addOrReplaceChild("plates", CubeListBuilder.create(), PartPose.offset(0.0F, -18.0F, 13.0F));
		PartDefinition plate0 = plates.addOrReplaceChild("plate0",
				CubeListBuilder.create().texOffs(180, 99).addBox(-6.5F, -7.0F, -6.0F, 13.0F, 7.0F, 12.0F, new CubeDeformation(0.081F)).texOffs(0, 138).addBox(-4.5F, -12.0F, -4.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.047F)),
				PartPose.offsetAndRotation(-8.0F, 0.0F, -8.0F, 0.3142F, 0.0F, -0.3491F));
		PartDefinition plate1 = plates.addOrReplaceChild("plate1",
				CubeListBuilder.create().texOffs(0, 119).addBox(-6.5F, -7.0F, -6.0F, 13.0F, 7.0F, 12.0F, new CubeDeformation(0.012F)).texOffs(26, 138).addBox(-4.5F, -12.0F, -4.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.068F)),
				PartPose.offsetAndRotation(8.0F, 0.0F, -7.0F, 0.3142F, 0.0F, 0.3491F));
		PartDefinition plate2 = plates.addOrReplaceChild("plate2",
				CubeListBuilder.create().texOffs(72, 77).addBox(-6.5F, -9.0F, -6.0F, 13.0F, 9.0F, 12.0F, new CubeDeformation(0.033F)).texOffs(52, 138).addBox(-4.5F, -14.0F, -4.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.089F)),
				PartPose.offsetAndRotation(-8.0F, 1.0F, 7.0F, -0.2443F, 0.0F, -0.384F));
		PartDefinition plate3 = plates.addOrReplaceChild("plate3",
				CubeListBuilder.create().texOffs(122, 77).addBox(-6.5F, -9.0F, -6.0F, 13.0F, 9.0F, 12.0F, new CubeDeformation(0.055F)).texOffs(78, 138).addBox(-4.5F, -14.0F, -4.0F, 7.0F, 6.0F, 6.0F, new CubeDeformation(0.02F)),
				PartPose.offsetAndRotation(8.0F, 1.0F, 8.0F, -0.2443F, 0.0F, 0.384F));
		PartDefinition plate4 = plates.addOrReplaceChild("plate4",
				CubeListBuilder.create().texOffs(0, 50).addBox(-6.0F, -7.0F, -10.0F, 12.0F, 7.0F, 20.0F, new CubeDeformation(0.076F)).texOffs(38, 99).addBox(-4.0F, -12.0F, -8.0F, 6.0F, 6.0F, 14.0F, new CubeDeformation(0.042F)),
				PartPose.offsetAndRotation(-14.0F, 10.0F, 0.0F, 0.0F, 0.0F, -1.3614F));
		PartDefinition plate5 = plates.addOrReplaceChild("plate5",
				CubeListBuilder.create().texOffs(64, 50).addBox(-6.0F, -7.0F, -10.0F, 12.0F, 7.0F, 20.0F, new CubeDeformation(0.007F)).texOffs(78, 99).addBox(-4.0F, -12.0F, -8.0F, 6.0F, 6.0F, 14.0F, new CubeDeformation(0.063F)),
				PartPose.offsetAndRotation(14.0F, 10.0F, 0.0F, 0.0F, 0.0F, 1.3614F));
		PartDefinition plate6 = plates.addOrReplaceChild("plate6",
				CubeListBuilder.create().texOffs(172, 77).addBox(-3.5F, -14.0F, -3.5F, 7.0F, 14.0F, 7.0F, new CubeDeformation(0.028F)).texOffs(56, 171).addBox(-1.5F, -19.0F, -1.5F, 2.0F, 6.0F, 2.0F, new CubeDeformation(0.084F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, -0.1396F, 0.3491F, 0.0698F));
		PartDefinition leg_l0 = body.addOrReplaceChild("leg_l0",
				CubeListBuilder.create().texOffs(98, 150).addBox(0.0F, -2.5F, -2.5F, 19.0F, 5.0F, 5.0F, new CubeDeformation(0.05F)).texOffs(0, 200).addBox(5.0F, -4.0F, -1.5F, 11.0F, 2.0F, 3.0F, new CubeDeformation(0.015F)),
				PartPose.offsetAndRotation(9.0F, -1.0F, -9.0F, 0.0F, 0.6283F, -0.6632F));
		PartDefinition tip_l0 = leg_l0.addOrReplaceChild("tip_l0", CubeListBuilder.create().texOffs(64, 171).addBox(-2.0F, -2.0F, -2.0F, 18.0F, 4.0F, 4.0F, new CubeDeformation(0.071F)).texOffs(12, 188)
				.addBox(14.0F, -1.5F, -1.5F, 26.0F, 3.0F, 3.0F, new CubeDeformation(0.037F)).texOffs(228, 200).addBox(3.0F, -4.0F, -1.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.002F)),
				PartPose.offsetAndRotation(18.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.8151F));
		PartDefinition leg_l1 = body.addOrReplaceChild("leg_l1",
				CubeListBuilder.create().texOffs(146, 150).addBox(0.0F, -2.5F, -2.5F, 19.0F, 5.0F, 5.0F, new CubeDeformation(0.058F)).texOffs(28, 200).addBox(5.0F, -4.0F, -1.5F, 11.0F, 2.0F, 3.0F, new CubeDeformation(0.023F)),
				PartPose.offsetAndRotation(9.0F, -1.0F, -3.4F, 0.0F, 0.192F, -0.6632F));
		PartDefinition tip_l1 = leg_l1.addOrReplaceChild("tip_l1", CubeListBuilder.create().texOffs(108, 171).addBox(-2.0F, -2.0F, -2.0F, 18.0F, 4.0F, 4.0F, new CubeDeformation(0.079F)).texOffs(70, 188)
				.addBox(14.0F, -1.5F, -1.5F, 26.0F, 3.0F, 3.0F, new CubeDeformation(0.045F)).texOffs(0, 205).addBox(3.0F, -4.0F, -1.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.01F)),
				PartPose.offsetAndRotation(18.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.8151F));
		PartDefinition leg_l2 = body.addOrReplaceChild("leg_l2",
				CubeListBuilder.create().texOffs(194, 150).addBox(0.0F, -2.5F, -2.5F, 19.0F, 5.0F, 5.0F, new CubeDeformation(0.066F)).texOffs(56, 200).addBox(5.0F, -4.0F, -1.5F, 11.0F, 2.0F, 3.0F, new CubeDeformation(0.032F)),
				PartPose.offsetAndRotation(9.0F, -1.0F, 2.2F, 0.0F, -0.2443F, -0.6632F));
		PartDefinition tip_l2 = leg_l2.addOrReplaceChild("tip_l2", CubeListBuilder.create().texOffs(152, 171).addBox(-2.0F, -2.0F, -2.0F, 18.0F, 4.0F, 4.0F, new CubeDeformation(0.087F)).texOffs(128, 188)
				.addBox(14.0F, -1.5F, -1.5F, 26.0F, 3.0F, 3.0F, new CubeDeformation(0.053F)).texOffs(24, 205).addBox(3.0F, -4.0F, -1.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.018F)),
				PartPose.offsetAndRotation(18.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.8151F));
		PartDefinition leg_l3 = body.addOrReplaceChild("leg_l3",
				CubeListBuilder.create().texOffs(0, 161).addBox(0.0F, -2.5F, -2.5F, 19.0F, 5.0F, 5.0F, new CubeDeformation(0.074F)).texOffs(84, 200).addBox(5.0F, -4.0F, -1.5F, 11.0F, 2.0F, 3.0F, new CubeDeformation(0.04F)),
				PartPose.offsetAndRotation(9.0F, -1.0F, 7.8F, 0.0F, -0.6807F, -0.6632F));
		PartDefinition tip_l3 = leg_l3.addOrReplaceChild("tip_l3", CubeListBuilder.create().texOffs(196, 171).addBox(-2.0F, -2.0F, -2.0F, 18.0F, 4.0F, 4.0F, new CubeDeformation(0.005F)).texOffs(186, 188)
				.addBox(14.0F, -1.5F, -1.5F, 26.0F, 3.0F, 3.0F, new CubeDeformation(0.061F)).texOffs(48, 205).addBox(3.0F, -4.0F, -1.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.026F)),
				PartPose.offsetAndRotation(18.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.8151F));
		PartDefinition leg_r0 = body.addOrReplaceChild("leg_r0",
				CubeListBuilder.create().texOffs(48, 161).addBox(-19.0F, -2.5F, -2.5F, 19.0F, 5.0F, 5.0F, new CubeDeformation(0.082F)).texOffs(112, 200).addBox(-16.0F, -4.0F, -1.5F, 11.0F, 2.0F, 3.0F, new CubeDeformation(0.048F)),
				PartPose.offsetAndRotation(-9.0F, -1.0F, -9.0F, 0.0F, -0.6283F, 0.6632F));
		PartDefinition tip_r0 = leg_r0.addOrReplaceChild("tip_r0", CubeListBuilder.create().texOffs(0, 180).addBox(-16.0F, -2.0F, -2.0F, 18.0F, 4.0F, 4.0F, new CubeDeformation(0.013F)).texOffs(0, 194)
				.addBox(-40.0F, -1.5F, -1.5F, 26.0F, 3.0F, 3.0F, new CubeDeformation(0.069F)).texOffs(72, 205).addBox(-13.0F, -4.0F, -1.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.035F)),
				PartPose.offsetAndRotation(-18.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.8151F));
		PartDefinition leg_r1 = body.addOrReplaceChild("leg_r1",
				CubeListBuilder.create().texOffs(96, 161).addBox(-19.0F, -2.5F, -2.5F, 19.0F, 5.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(140, 200).addBox(-16.0F, -4.0F, -1.5F, 11.0F, 2.0F, 3.0F, new CubeDeformation(0.056F)),
				PartPose.offsetAndRotation(-9.0F, -1.0F, -3.4F, 0.0F, -0.192F, 0.6632F));
		PartDefinition tip_r1 = leg_r1.addOrReplaceChild("tip_r1", CubeListBuilder.create().texOffs(44, 180).addBox(-16.0F, -2.0F, -2.0F, 18.0F, 4.0F, 4.0F, new CubeDeformation(0.021F)).texOffs(58, 194)
				.addBox(-40.0F, -1.5F, -1.5F, 26.0F, 3.0F, 3.0F, new CubeDeformation(0.077F)).texOffs(96, 205).addBox(-13.0F, -4.0F, -1.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.043F)),
				PartPose.offsetAndRotation(-18.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.8151F));
		PartDefinition leg_r2 = body.addOrReplaceChild("leg_r2",
				CubeListBuilder.create().texOffs(144, 161).addBox(-19.0F, -2.5F, -2.5F, 19.0F, 5.0F, 5.0F, new CubeDeformation(0.008F)).texOffs(168, 200).addBox(-16.0F, -4.0F, -1.5F, 11.0F, 2.0F, 3.0F, new CubeDeformation(0.064F)),
				PartPose.offsetAndRotation(-9.0F, -1.0F, 2.2F, 0.0F, 0.2443F, 0.6632F));
		PartDefinition tip_r2 = leg_r2.addOrReplaceChild("tip_r2", CubeListBuilder.create().texOffs(88, 180).addBox(-16.0F, -2.0F, -2.0F, 18.0F, 4.0F, 4.0F, new CubeDeformation(0.03F)).texOffs(116, 194)
				.addBox(-40.0F, -1.5F, -1.5F, 26.0F, 3.0F, 3.0F, new CubeDeformation(0.085F)).texOffs(120, 205).addBox(-13.0F, -4.0F, -1.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.051F)),
				PartPose.offsetAndRotation(-18.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.8151F));
		PartDefinition leg_r3 = body.addOrReplaceChild("leg_r3",
				CubeListBuilder.create().texOffs(192, 161).addBox(-19.0F, -2.5F, -2.5F, 19.0F, 5.0F, 5.0F, new CubeDeformation(0.016F)).texOffs(196, 200).addBox(-16.0F, -4.0F, -1.5F, 11.0F, 2.0F, 3.0F, new CubeDeformation(0.072F)),
				PartPose.offsetAndRotation(-9.0F, -1.0F, 7.8F, 0.0F, 0.6807F, 0.6632F));
		PartDefinition tip_r3 = leg_r3.addOrReplaceChild("tip_r3", CubeListBuilder.create().texOffs(132, 180).addBox(-16.0F, -2.0F, -2.0F, 18.0F, 4.0F, 4.0F, new CubeDeformation(0.038F)).texOffs(174, 194)
				.addBox(-40.0F, -1.5F, -1.5F, 26.0F, 3.0F, 3.0F, new CubeDeformation(0.003F)).texOffs(144, 205).addBox(-13.0F, -4.0F, -1.0F, 10.0F, 2.0F, 2.0F, new CubeDeformation(0.059F)),
				PartPose.offsetAndRotation(-18.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.8151F));
		return LayerDefinition.create(meshdefinition, 256, 224);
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