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
public class ModelCrucible extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_crucible"), "main");
	public final ModelPart crucible;
	public final ModelPart leg_fl;
	public final ModelPart foot_fl;
	public final ModelPart leg_bl;
	public final ModelPart foot_bl;
	public final ModelPart leg_fr;
	public final ModelPart foot_fr;
	public final ModelPart leg_br;
	public final ModelPart foot_br;
	public final ModelPart body;
	public final ModelPart eye_l;
	public final ModelPart eye_r;
	public final ModelPart maw;
	public final ModelPart jaw;
	public final ModelPart stack0;
	public final ModelPart stack1;
	public final ModelPart stack2;
	public final ModelPart chain_l;
	public final ModelPart arm_l;
	public final ModelPart hook_l;
	public final ModelPart chain_r;
	public final ModelPart arm_r;
	public final ModelPart hook_r;

	public ModelCrucible(ModelPart root) {
		super(root);
		this.crucible = root.getChild("crucible");
		this.leg_fl = this.crucible.getChild("leg_fl");
		this.foot_fl = this.leg_fl.getChild("foot_fl");
		this.leg_bl = this.crucible.getChild("leg_bl");
		this.foot_bl = this.leg_bl.getChild("foot_bl");
		this.leg_fr = this.crucible.getChild("leg_fr");
		this.foot_fr = this.leg_fr.getChild("foot_fr");
		this.leg_br = this.crucible.getChild("leg_br");
		this.foot_br = this.leg_br.getChild("foot_br");
		this.body = this.crucible.getChild("body");
		this.eye_l = this.body.getChild("eye_l");
		this.eye_r = this.body.getChild("eye_r");
		this.maw = this.body.getChild("maw");
		this.jaw = this.body.getChild("jaw");
		this.stack0 = this.body.getChild("stack0");
		this.stack1 = this.body.getChild("stack1");
		this.stack2 = this.body.getChild("stack2");
		this.chain_l = this.body.getChild("chain_l");
		this.arm_l = this.body.getChild("arm_l");
		this.hook_l = this.arm_l.getChild("hook_l");
		this.chain_r = this.body.getChild("chain_r");
		this.arm_r = this.body.getChild("arm_r");
		this.hook_r = this.arm_r.getChild("hook_r");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition crucible = partdefinition.addOrReplaceChild("crucible", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition leg_fl = crucible.addOrReplaceChild("leg_fl", CubeListBuilder.create().texOffs(148, 191).addBox(-5.0F, -4.0F, -5.0F, 10.0F, 15.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(0, 285)
				.addBox(-6.0F, -7.0F, -6.0F, 12.0F, 6.0F, 12.0F, new CubeDeformation(0.056F)).texOffs(162, 320).addBox(4.0F, -1.0F, -2.0F, 3.0F, 9.0F, 4.0F, new CubeDeformation(0.021F)),
				PartPose.offsetAndRotation(15.0F, -25.0F, -11.0F, 0.0F, 0.0F, -0.1571F));
		PartDefinition foot_fl = leg_fl.addOrReplaceChild("foot_fl",
				CubeListBuilder.create().texOffs(74, 265).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 11.0F, 8.0F, new CubeDeformation(0.077F)).texOffs(12, 303).addBox(-6.0F, 9.0F, -6.5F, 12.0F, 3.0F, 13.0F, new CubeDeformation(0.042F)).texOffs(66, 244)
						.addBox(-7.0F, 11.0F, -8.0F, 14.0F, 4.0F, 16.0F, new CubeDeformation(0.008F)).texOffs(132, 368).addBox(-6.0F, 12.0F, -10.6F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.064F)).texOffs(146, 368)
						.addBox(-1.5F, 12.0F, -10.6F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.029F)).texOffs(160, 368).addBox(3.0F, 12.0F, -10.6F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.085F)),
				PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.1571F));
		PartDefinition leg_bl = crucible.addOrReplaceChild("leg_bl", CubeListBuilder.create().texOffs(188, 191).addBox(-5.0F, -4.0F, -5.0F, 10.0F, 15.0F, 10.0F, new CubeDeformation(0.051F)).texOffs(48, 285)
				.addBox(-6.0F, -7.0F, -6.0F, 12.0F, 6.0F, 12.0F, new CubeDeformation(0.016F)).texOffs(176, 320).addBox(4.0F, -1.0F, -2.0F, 3.0F, 9.0F, 4.0F, new CubeDeformation(0.072F)),
				PartPose.offsetAndRotation(15.0F, -25.0F, 11.0F, 0.0F, 0.0F, -0.1571F));
		PartDefinition foot_bl = leg_bl.addOrReplaceChild("foot_bl",
				CubeListBuilder.create().texOffs(106, 265).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 11.0F, 8.0F, new CubeDeformation(0.037F)).texOffs(62, 303).addBox(-6.0F, 9.0F, -6.5F, 12.0F, 3.0F, 13.0F, new CubeDeformation(0.003F)).texOffs(126, 244)
						.addBox(-7.0F, 11.0F, -8.0F, 14.0F, 4.0F, 16.0F, new CubeDeformation(0.059F)).texOffs(174, 368).addBox(-6.0F, 12.0F, -10.6F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.024F)).texOffs(188, 368)
						.addBox(-1.5F, 12.0F, -10.6F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.08F)).texOffs(202, 368).addBox(3.0F, 12.0F, -10.6F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.046F)),
				PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.1571F));
		PartDefinition leg_fr = crucible.addOrReplaceChild("leg_fr", CubeListBuilder.create().texOffs(0, 219).addBox(-5.0F, -4.0F, -5.0F, 10.0F, 15.0F, 10.0F, new CubeDeformation(0.011F)).texOffs(96, 285)
				.addBox(-6.0F, -7.0F, -6.0F, 12.0F, 6.0F, 12.0F, new CubeDeformation(0.067F)).texOffs(190, 320).addBox(-7.0F, -1.0F, -2.0F, 3.0F, 9.0F, 4.0F, new CubeDeformation(0.032F)),
				PartPose.offsetAndRotation(-15.0F, -25.0F, -11.0F, 0.0F, 0.0F, 0.1571F));
		PartDefinition foot_fr = leg_fr.addOrReplaceChild("foot_fr",
				CubeListBuilder.create().texOffs(138, 265).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 11.0F, 8.0F, new CubeDeformation(0.088F)).texOffs(112, 303).addBox(-6.0F, 9.0F, -6.5F, 12.0F, 3.0F, 13.0F, new CubeDeformation(0.054F)).texOffs(186, 244)
						.addBox(-7.0F, 11.0F, -8.0F, 14.0F, 4.0F, 16.0F, new CubeDeformation(0.019F)).texOffs(216, 368).addBox(-6.0F, 12.0F, -10.6F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.075F)).texOffs(230, 368)
						.addBox(-1.5F, 12.0F, -10.6F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.04F)).texOffs(0, 376).addBox(3.0F, 12.0F, -10.6F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.006F)),
				PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, -0.1571F));
		PartDefinition leg_br = crucible.addOrReplaceChild("leg_br", CubeListBuilder.create().texOffs(40, 219).addBox(-5.0F, -4.0F, -5.0F, 10.0F, 15.0F, 10.0F, new CubeDeformation(0.062F)).texOffs(144, 285)
				.addBox(-6.0F, -7.0F, -6.0F, 12.0F, 6.0F, 12.0F, new CubeDeformation(0.027F)).texOffs(204, 320).addBox(-7.0F, -1.0F, -2.0F, 3.0F, 9.0F, 4.0F, new CubeDeformation(0.083F)),
				PartPose.offsetAndRotation(-15.0F, -25.0F, 11.0F, 0.0F, 0.0F, 0.1571F));
		PartDefinition foot_br = leg_br.addOrReplaceChild("foot_br",
				CubeListBuilder.create().texOffs(170, 265).addBox(-4.0F, 0.0F, -4.0F, 8.0F, 11.0F, 8.0F, new CubeDeformation(0.049F)).texOffs(162, 303).addBox(-6.0F, 9.0F, -6.5F, 12.0F, 3.0F, 13.0F, new CubeDeformation(0.014F)).texOffs(0, 265)
						.addBox(-7.0F, 11.0F, -8.0F, 14.0F, 4.0F, 16.0F, new CubeDeformation(0.07F)).texOffs(14, 376).addBox(-6.0F, 12.0F, -10.6F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.035F)).texOffs(28, 376)
						.addBox(-1.5F, 12.0F, -10.6F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.001F)).texOffs(42, 376).addBox(3.0F, 12.0F, -10.6F, 3.0F, 3.0F, 4.0F, new CubeDeformation(0.057F)),
				PartPose.offsetAndRotation(0.0F, 10.0F, 0.0F, 0.0F, 0.0F, -0.1571F));
		PartDefinition body = crucible.addOrReplaceChild("body",
				CubeListBuilder.create().texOffs(0, 92).addBox(-15.0F, -6.0F, -13.0F, 30.0F, 9.0F, 26.0F, new CubeDeformation(0.022F)).texOffs(112, 92).addBox(-19.0F, -34.0F, -17.0F, 38.0F, 29.0F, 5.0F, new CubeDeformation(0.078F)).texOffs(0, 127)
						.addBox(-19.0F, -34.0F, 12.0F, 38.0F, 29.0F, 5.0F, new CubeDeformation(0.044F)).texOffs(0, 0).addBox(-19.0F, -34.0F, -12.0F, 5.0F, 29.0F, 24.0F, new CubeDeformation(0.009F)).texOffs(58, 0)
						.addBox(14.0F, -34.0F, -12.0F, 5.0F, 29.0F, 24.0F, new CubeDeformation(0.065F)).texOffs(0, 191).addBox(-14.0F, -31.0F, -12.0F, 28.0F, 4.0F, 24.0F, new CubeDeformation(0.03F)).texOffs(56, 348)
						.addBox(-21.0F, -37.0F, -19.0F, 42.0F, 4.0F, 5.0F, new CubeDeformation(0.086F)).texOffs(150, 348).addBox(-21.0F, -37.0F, 14.0F, 42.0F, 4.0F, 5.0F, new CubeDeformation(0.052F)).texOffs(86, 127)
						.addBox(-21.0F, -37.0F, -14.0F, 5.0F, 4.0F, 28.0F, new CubeDeformation(0.017F)).texOffs(152, 127).addBox(16.0F, -37.0F, -14.0F, 5.0F, 4.0F, 28.0F, new CubeDeformation(0.073F)).texOffs(0, 53)
						.addBox(-20.0F, -12.0F, -18.0F, 40.0F, 3.0F, 36.0F, new CubeDeformation(0.039F)).texOffs(120, 161).addBox(11.0F, -36.0F, -19.6F, 3.0F, 27.0F, 2.0F, new CubeDeformation(0.004F)).texOffs(130, 161)
						.addBox(-14.0F, -36.0F, -19.6F, 3.0F, 27.0F, 2.0F, new CubeDeformation(0.06F)).texOffs(192, 285).addBox(-5.0F, -40.0F, -25.0F, 10.0F, 6.0F, 11.0F, new CubeDeformation(0.025F)).texOffs(164, 335)
						.addBox(-3.0F, -34.0F, -20.4F, 5.0F, 9.0F, 2.0F, new CubeDeformation(0.081F)).texOffs(202, 265).addBox(-17.0F, -33.0F, -19.8F, 3.0F, 17.0F, 2.0F, new CubeDeformation(0.047F)).texOffs(104, 191)
						.addBox(18.4F, -34.0F, -6.0F, 2.0F, 22.0F, 4.0F, new CubeDeformation(0.012F)).texOffs(60, 265).addBox(-20.4F, -34.0F, 3.0F, 2.0F, 15.0F, 5.0F, new CubeDeformation(0.068F)).texOffs(144, 219)
						.addBox(-6.0F, -34.0F, 16.4F, 5.0F, 19.0F, 2.0F, new CubeDeformation(0.033F)),
				PartPose.offset(0.0F, -25.0F, 0.0F));
		PartDefinition eye_l = body.addOrReplaceChild("eye_l",
				CubeListBuilder.create().texOffs(128, 359).addBox(-4.0F, -2.5F, -2.0F, 8.0F, 5.0F, 3.0F, new CubeDeformation(0.089F)).texOffs(0, 359).addBox(-5.5F, -5.5F, -4.0F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.055F)),
				PartPose.offsetAndRotation(8.0F, -26.0F, -17.0F, 0.0F, 0.0F, 0.2793F));
		PartDefinition eye_r = body.addOrReplaceChild("eye_r",
				CubeListBuilder.create().texOffs(150, 359).addBox(-4.0F, -2.5F, -2.0F, 8.0F, 5.0F, 3.0F, new CubeDeformation(0.02F)).texOffs(32, 359).addBox(-5.5F, -5.5F, -4.0F, 11.0F, 4.0F, 5.0F, new CubeDeformation(0.076F)),
				PartPose.offsetAndRotation(-8.0F, -26.0F, -17.0F, 0.0F, 0.0F, -0.2793F));
		PartDefinition maw = body.addOrReplaceChild("maw",
				CubeListBuilder.create().texOffs(172, 359).addBox(-11.0F, 0.0F, -4.0F, 22.0F, 3.0F, 5.0F, new CubeDeformation(0.042F)).texOffs(178, 335).addBox(-9.0F, 2.0F, -2.4F, 18.0F, 8.0F, 3.0F, new CubeDeformation(0.007F)).texOffs(56, 376)
						.addBox(-9.0F, 2.0F, -4.2F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.063F)).texOffs(64, 376).addBox(-5.0F, 2.0F, -4.2F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.028F)).texOffs(72, 376)
						.addBox(-1.0F, 2.0F, -4.2F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.084F)).texOffs(80, 376).addBox(3.0F, 2.0F, -4.2F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.05F)).texOffs(88, 376)
						.addBox(7.0F, 2.0F, -4.2F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.015F)),
				PartPose.offset(0.0F, -21.0F, -16.0F));
		PartDefinition jaw = body.addOrReplaceChild("jaw",
				CubeListBuilder.create().texOffs(0, 348).addBox(-11.0F, 0.0F, -5.0F, 22.0F, 5.0F, 6.0F, new CubeDeformation(0.071F)).texOffs(96, 376).addBox(-7.0F, -4.0F, -4.6F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.037F)).texOffs(104, 376)
						.addBox(-3.0F, -4.0F, -4.6F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.002F)).texOffs(112, 376).addBox(1.0F, -4.0F, -4.6F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.058F)).texOffs(120, 376)
						.addBox(5.0F, -4.0F, -4.6F, 2.0F, 5.0F, 2.0F, new CubeDeformation(0.023F)),
				PartPose.offset(0.0F, -10.0F, -16.0F));
		PartDefinition stack0 = body.addOrReplaceChild("stack0", CubeListBuilder.create().texOffs(218, 127).addBox(-4.0F, -22.0F, -4.0F, 8.0F, 24.0F, 8.0F, new CubeDeformation(0.079F)).texOffs(42, 320)
				.addBox(-5.0F, -23.0F, -5.0F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.045F)).texOffs(226, 359).addBox(-3.0F, -23.8F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.01F)),
				PartPose.offsetAndRotation(-13.0F, -34.0F, 13.0F, -0.1396F, 0.0F, -0.1222F));
		PartDefinition stack1 = body.addOrReplaceChild("stack1", CubeListBuilder.create().texOffs(116, 0).addBox(-4.0F, -30.0F, -4.0F, 8.0F, 32.0F, 8.0F, new CubeDeformation(0.066F)).texOffs(82, 320)
				.addBox(-5.0F, -31.0F, -5.0F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.032F)).texOffs(0, 368).addBox(-3.0F, -31.8F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.087F)),
				PartPose.offsetAndRotation(2.0F, -34.0F, 14.0F, -0.1396F, 0.0F, 0.0F));
		PartDefinition stack2 = body.addOrReplaceChild("stack2", CubeListBuilder.create().texOffs(116, 191).addBox(-4.0F, -16.0F, -4.0F, 8.0F, 18.0F, 8.0F, new CubeDeformation(0.053F)).texOffs(122, 320)
				.addBox(-5.0F, -17.0F, -5.0F, 10.0F, 4.0F, 10.0F, new CubeDeformation(0.018F)).texOffs(24, 368).addBox(-3.0F, -17.8F, -3.0F, 6.0F, 2.0F, 6.0F, new CubeDeformation(0.074F)),
				PartPose.offsetAndRotation(11.0F, -34.0F, 12.0F, -0.1396F, 0.0F, 0.1222F));
		PartDefinition chain_l = body.addOrReplaceChild("chain_l",
				CubeListBuilder.create().texOffs(128, 376).addBox(-1.5F, 0.0F, -0.5F, 3.0F, 6.0F, 1.0F, new CubeDeformation(0.04F)).texOffs(64, 359).addBox(-0.5F, 5.0F, -1.5F, 1.0F, 6.0F, 3.0F, new CubeDeformation(0.005F)).texOffs(136, 376)
						.addBox(-1.5F, 10.0F, -0.5F, 3.0F, 6.0F, 1.0F, new CubeDeformation(0.061F)).texOffs(72, 359).addBox(-0.5F, 15.0F, -1.5F, 1.0F, 6.0F, 3.0F, new CubeDeformation(0.026F)).texOffs(80, 359)
						.addBox(-2.0F, 20.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.082F)),
				PartPose.offset(15.0F, -34.0F, -20.0F));
		PartDefinition arm_l = body.addOrReplaceChild("arm_l",
				CubeListBuilder.create().texOffs(0, 161).addBox(-7.0F, -8.0F, -8.0F, 14.0F, 14.0F, 16.0F, new CubeDeformation(0.048F)).texOffs(0, 335).addBox(-7.6F, -10.0F, -5.0F, 15.0F, 3.0F, 10.0F, new CubeDeformation(0.013F)).texOffs(100, 335)
						.addBox(3.0F, -16.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.069F)).texOffs(80, 219).addBox(-4.0F, 5.0F, -4.0F, 8.0F, 16.0F, 8.0F, new CubeDeformation(0.035F)).texOffs(234, 285)
						.addBox(-1.5F, 5.0F, -6.4F, 3.0F, 14.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(25.0F, -28.0F, -2.0F));
		PartDefinition hook_l = arm_l.addOrReplaceChild("hook_l",
				CubeListBuilder.create().texOffs(140, 161).addBox(-7.0F, -2.0F, -8.0F, 14.0F, 14.0F, 15.0F, new CubeDeformation(0.056F)).texOffs(158, 219).addBox(-7.8F, 5.0F, -8.8F, 16.0F, 4.0F, 17.0F, new CubeDeformation(0.021F)).texOffs(212, 303)
						.addBox(-6.5F, 11.0F, -9.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(0.077F)).texOffs(226, 303).addBox(-1.5F, 11.0F, -9.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(0.043F)).texOffs(240, 303)
						.addBox(3.5F, 11.0F, -9.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(0.008F)).texOffs(48, 368).addBox(-6.0F, 20.0F, -7.0F, 2.0F, 3.0F, 5.0F, new CubeDeformation(0.064F)).texOffs(62, 368)
						.addBox(-1.0F, 20.0F, -7.0F, 2.0F, 3.0F, 5.0F, new CubeDeformation(0.03F)).texOffs(76, 368).addBox(4.0F, 20.0F, -7.0F, 2.0F, 3.0F, 5.0F, new CubeDeformation(0.085F)).texOffs(116, 335)
						.addBox(-2.0F, 11.0F, 3.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.051F)),
				PartPose.offset(0.0F, 20.0F, 0.0F));
		PartDefinition chain_r = body.addOrReplaceChild("chain_r",
				CubeListBuilder.create().texOffs(144, 376).addBox(-1.5F, 0.0F, -0.5F, 3.0F, 6.0F, 1.0F, new CubeDeformation(0.016F)).texOffs(96, 359).addBox(-0.5F, 5.0F, -1.5F, 1.0F, 6.0F, 3.0F, new CubeDeformation(0.072F)).texOffs(152, 376)
						.addBox(-1.5F, 10.0F, -0.5F, 3.0F, 6.0F, 1.0F, new CubeDeformation(0.038F)).texOffs(104, 359).addBox(-0.5F, 15.0F, -1.5F, 1.0F, 6.0F, 3.0F, new CubeDeformation(0.003F)).texOffs(112, 359)
						.addBox(-2.0F, 20.0F, -2.0F, 4.0F, 5.0F, 4.0F, new CubeDeformation(0.059F)),
				PartPose.offset(-15.0F, -34.0F, -20.0F));
		PartDefinition arm_r = body.addOrReplaceChild("arm_r",
				CubeListBuilder.create().texOffs(60, 161).addBox(-7.0F, -8.0F, -8.0F, 14.0F, 14.0F, 16.0F, new CubeDeformation(0.024F)).texOffs(50, 335).addBox(-7.6F, -10.0F, -5.0F, 15.0F, 3.0F, 10.0F, new CubeDeformation(0.08F)).texOffs(132, 335)
						.addBox(-7.0F, -16.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.046F)).texOffs(112, 219).addBox(-4.0F, 5.0F, -4.0F, 8.0F, 16.0F, 8.0F, new CubeDeformation(0.011F)).texOffs(0, 303)
						.addBox(-1.5F, 5.0F, -6.4F, 3.0F, 14.0F, 3.0F, new CubeDeformation(0.067F)),
				PartPose.offset(-25.0F, -28.0F, -2.0F));
		PartDefinition hook_r = arm_r.addOrReplaceChild("hook_r",
				CubeListBuilder.create().texOffs(198, 161).addBox(-7.0F, -2.0F, -8.0F, 14.0F, 14.0F, 15.0F, new CubeDeformation(0.033F)).texOffs(0, 244).addBox(-7.8F, 5.0F, -8.8F, 16.0F, 4.0F, 17.0F, new CubeDeformation(0.088F)).texOffs(0, 320)
						.addBox(-6.5F, 11.0F, -9.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(0.054F)).texOffs(14, 320).addBox(-1.5F, 11.0F, -9.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(0.019F)).texOffs(28, 320)
						.addBox(3.5F, 11.0F, -9.0F, 3.0F, 11.0F, 4.0F, new CubeDeformation(0.075F)).texOffs(90, 368).addBox(-6.0F, 20.0F, -7.0F, 2.0F, 3.0F, 5.0F, new CubeDeformation(0.041F)).texOffs(104, 368)
						.addBox(-1.0F, 20.0F, -7.0F, 2.0F, 3.0F, 5.0F, new CubeDeformation(0.006F)).texOffs(118, 368).addBox(4.0F, 20.0F, -7.0F, 2.0F, 3.0F, 5.0F, new CubeDeformation(0.062F)).texOffs(148, 335)
						.addBox(-2.0F, 11.0F, 3.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.028F)),
				PartPose.offset(0.0F, 20.0F, 0.0F));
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