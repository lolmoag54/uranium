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
public class ModelDemonCore extends EntityModel<LivingEntityRenderState> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(Identifier.fromNamespaceAndPath("uranium", "model_demon_core"), "main");
	public final ModelPart demon;
	public final ModelPart hips;
	public final ModelPart torso;
	public final ModelPart chest;
	public final ModelPart neck;
	public final ModelPart head;
	public final ModelPart jaw;
	public final ModelPart leg_r;
	public final ModelPart knee_r;
	public final ModelPart foot_r;
	public final ModelPart leg_l;
	public final ModelPart knee_l;
	public final ModelPart foot_l;
	public final ModelPart tasset_r;
	public final ModelPart tassetf_r;
	public final ModelPart tasset_l;
	public final ModelPart tassetf_l;
	public final ModelPart tabard_1;
	public final ModelPart train_1;
	public final ModelPart tabard_2;
	public final ModelPart train_2;
	public final ModelPart tabard_3;
	public final ModelPart train_3;
	public final ModelPart chain_r1;
	public final ModelPart chain_r2;
	public final ModelPart chain_l1;
	public final ModelPart chain_l2;
	public final ModelPart ribs_r;
	public final ModelPart ribs_l;
	public final ModelPart core;
	public final ModelPart core_spin;
	public final ModelPart shell_t;
	public final ModelPart shell_b;
	public final ModelPart driver_c;
	public final ModelPart halo;
	public final ModelPart brick_0;
	public final ModelPart brick_1;
	public final ModelPart brick_2;
	public final ModelPart brick_3;
	public final ModelPart brick_4;
	public final ModelPart brick_5;
	public final ModelPart brick_6;
	public final ModelPart brick_7;
	public final ModelPart brick_8;
	public final ModelPart brick_9;
	public final ModelPart brick_10;
	public final ModelPart brick_11;
	public final ModelPart rod_r1;
	public final ModelPart feather_r1;
	public final ModelPart rod_r2;
	public final ModelPart feather_r2;
	public final ModelPart rod_r3;
	public final ModelPart feather_r3;
	public final ModelPart rod_r4;
	public final ModelPart feather_r4;
	public final ModelPart rod_r5;
	public final ModelPart feather_r5;
	public final ModelPart rod_l1;
	public final ModelPart feather_l1;
	public final ModelPart rod_l2;
	public final ModelPart feather_l2;
	public final ModelPart rod_l3;
	public final ModelPart feather_l3;
	public final ModelPart rod_l4;
	public final ModelPart feather_l4;
	public final ModelPart rod_l5;
	public final ModelPart feather_l5;
	public final ModelPart arm_r;
	public final ModelPart forearm_r;
	public final ModelPart hand_r;
	public final ModelPart pauldron_r;
	public final ModelPart pchain_r;
	public final ModelPart fingers_r;
	public final ModelPart ftips_r;
	public final ModelPart thumb_r;
	public final ModelPart arm_l;
	public final ModelPart forearm_l;
	public final ModelPart hand_l;
	public final ModelPart pauldron_l;
	public final ModelPart pchain_l;
	public final ModelPart fingers_l;
	public final ModelPart ftips_l;
	public final ModelPart thumb_l;
	public final ModelPart driver;

	public ModelDemonCore(ModelPart root) {
		super(root);
		this.demon = root.getChild("demon");
		this.hips = this.demon.getChild("hips");
		this.torso = this.hips.getChild("torso");
		this.chest = this.torso.getChild("chest");
		this.neck = this.chest.getChild("neck");
		this.head = this.neck.getChild("head");
		this.jaw = this.head.getChild("jaw");
		this.leg_r = this.demon.getChild("leg_r");
		this.knee_r = this.leg_r.getChild("knee_r");
		this.foot_r = this.knee_r.getChild("foot_r");
		this.leg_l = this.demon.getChild("leg_l");
		this.knee_l = this.leg_l.getChild("knee_l");
		this.foot_l = this.knee_l.getChild("foot_l");
		this.tasset_r = this.hips.getChild("tasset_r");
		this.tassetf_r = this.hips.getChild("tassetf_r");
		this.tasset_l = this.hips.getChild("tasset_l");
		this.tassetf_l = this.hips.getChild("tassetf_l");
		this.tabard_1 = this.hips.getChild("tabard_1");
		this.train_1 = this.hips.getChild("train_1");
		this.tabard_2 = this.tabard_1.getChild("tabard_2");
		this.train_2 = this.train_1.getChild("train_2");
		this.tabard_3 = this.tabard_2.getChild("tabard_3");
		this.train_3 = this.train_2.getChild("train_3");
		this.chain_r1 = this.hips.getChild("chain_r1");
		this.chain_r2 = this.chain_r1.getChild("chain_r2");
		this.chain_l1 = this.hips.getChild("chain_l1");
		this.chain_l2 = this.chain_l1.getChild("chain_l2");
		this.ribs_r = this.chest.getChild("ribs_r");
		this.ribs_l = this.chest.getChild("ribs_l");
		this.core = this.chest.getChild("core");
		this.core_spin = this.core.getChild("core_spin");
		this.shell_t = this.chest.getChild("shell_t");
		this.shell_b = this.chest.getChild("shell_b");
		this.driver_c = this.shell_b.getChild("driver_c");
		this.halo = this.chest.getChild("halo");
		this.brick_0 = this.halo.getChild("brick_0");
		this.brick_1 = this.halo.getChild("brick_1");
		this.brick_2 = this.halo.getChild("brick_2");
		this.brick_3 = this.halo.getChild("brick_3");
		this.brick_4 = this.halo.getChild("brick_4");
		this.brick_5 = this.halo.getChild("brick_5");
		this.brick_6 = this.halo.getChild("brick_6");
		this.brick_7 = this.halo.getChild("brick_7");
		this.brick_8 = this.halo.getChild("brick_8");
		this.brick_9 = this.halo.getChild("brick_9");
		this.brick_10 = this.halo.getChild("brick_10");
		this.brick_11 = this.halo.getChild("brick_11");
		this.rod_r1 = this.chest.getChild("rod_r1");
		this.feather_r1 = this.rod_r1.getChild("feather_r1");
		this.rod_r2 = this.chest.getChild("rod_r2");
		this.feather_r2 = this.rod_r2.getChild("feather_r2");
		this.rod_r3 = this.chest.getChild("rod_r3");
		this.feather_r3 = this.rod_r3.getChild("feather_r3");
		this.rod_r4 = this.chest.getChild("rod_r4");
		this.feather_r4 = this.rod_r4.getChild("feather_r4");
		this.rod_r5 = this.chest.getChild("rod_r5");
		this.feather_r5 = this.rod_r5.getChild("feather_r5");
		this.rod_l1 = this.chest.getChild("rod_l1");
		this.feather_l1 = this.rod_l1.getChild("feather_l1");
		this.rod_l2 = this.chest.getChild("rod_l2");
		this.feather_l2 = this.rod_l2.getChild("feather_l2");
		this.rod_l3 = this.chest.getChild("rod_l3");
		this.feather_l3 = this.rod_l3.getChild("feather_l3");
		this.rod_l4 = this.chest.getChild("rod_l4");
		this.feather_l4 = this.rod_l4.getChild("feather_l4");
		this.rod_l5 = this.chest.getChild("rod_l5");
		this.feather_l5 = this.rod_l5.getChild("feather_l5");
		this.arm_r = this.chest.getChild("arm_r");
		this.forearm_r = this.arm_r.getChild("forearm_r");
		this.hand_r = this.forearm_r.getChild("hand_r");
		this.pauldron_r = this.arm_r.getChild("pauldron_r");
		this.pchain_r = this.pauldron_r.getChild("pchain_r");
		this.fingers_r = this.hand_r.getChild("fingers_r");
		this.ftips_r = this.fingers_r.getChild("ftips_r");
		this.thumb_r = this.hand_r.getChild("thumb_r");
		this.arm_l = this.chest.getChild("arm_l");
		this.forearm_l = this.arm_l.getChild("forearm_l");
		this.hand_l = this.forearm_l.getChild("hand_l");
		this.pauldron_l = this.arm_l.getChild("pauldron_l");
		this.pchain_l = this.pauldron_l.getChild("pchain_l");
		this.fingers_l = this.hand_l.getChild("fingers_l");
		this.ftips_l = this.fingers_l.getChild("ftips_l");
		this.thumb_l = this.hand_l.getChild("thumb_l");
		this.driver = this.hand_r.getChild("driver");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();
		PartDefinition demon = partdefinition.addOrReplaceChild("demon", CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));
		PartDefinition hips = demon.addOrReplaceChild("hips",
				CubeListBuilder.create().texOffs(80, 192).addBox(-12.0F, -8.0F, -8.0F, 24.0F, 11.0F, 16.0F, new CubeDeformation(0.0F)).texOffs(394, 192).addBox(-14.0F, -10.0F, -10.0F, 28.0F, 5.0F, 20.0F, new CubeDeformation(0.0F)).texOffs(200, 220)
						.addBox(-13.0F, -11.0F, -11.0F, 26.0F, 2.0F, 22.0F, new CubeDeformation(0.0F)).texOffs(336, 311).addBox(-7.0F, -14.0F, -13.0F, 14.0F, 13.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(112, 369)
						.addBox(-5.0F, -1.0F, -12.0F, 10.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -54.0F, 0.0F));
		PartDefinition torso = hips.addOrReplaceChild("torso",
				CubeListBuilder.create().texOffs(238, 329).addBox(-6.0F, -5.0F, -5.0F, 12.0F, 3.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(220, 345).addBox(-5.0F, -2.5F, -4.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(238, 329)
						.addBox(-6.0F, -10.0F, -5.0F, 12.0F, 3.0F, 12.0F, new CubeDeformation(0.1F)).texOffs(220, 345).addBox(-5.0F, -7.5F, -4.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(238, 329)
						.addBox(-6.0F, -15.0F, -5.0F, 12.0F, 3.0F, 12.0F, new CubeDeformation(0.2F)).texOffs(220, 345).addBox(-5.0F, -12.5F, -4.0F, 10.0F, 2.0F, 10.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -6.0F, 1.0F));
		PartDefinition chest = torso.addOrReplaceChild("chest",
				CubeListBuilder.create().texOffs(188, 0).addBox(-13.0F, -42.0F, 4.0F, 26.0F, 44.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(110, 83).addBox(-9.0F, -40.0F, 15.0F, 18.0F, 38.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(296, 220)
						.addBox(-14.0F, -6.0F, -4.0F, 28.0F, 8.0F, 16.0F, new CubeDeformation(0.1F)).texOffs(404, 269).addBox(-15.0F, -1.0F, -5.0F, 30.0F, 2.0F, 18.0F, new CubeDeformation(0.0F)).texOffs(170, 127)
						.addBox(-20.0F, -45.0F, -5.0F, 40.0F, 13.0F, 19.0F, new CubeDeformation(0.0F)).texOffs(362, 291).addBox(-21.0F, -34.0F, -4.0F, 42.0F, 2.0F, 17.0F, new CubeDeformation(0.0F)).texOffs(346, 245)
						.addBox(-9.0F, -49.0F, -4.0F, 18.0F, 8.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(218, 269).addBox(-32.0F, -40.0F, -2.0F, 64.0F, 9.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(258, 83)
						.addBox(-21.0F, -34.0F, -2.0F, 6.0F, 26.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(258, 83).addBox(15.0F, -34.0F, -2.0F, 6.0F, 26.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(314, 358)
						.addBox(-2.0F, -44.0F, 18.0F, 4.0F, 5.0F, 3.0F, new CubeDeformation(0.05F)).texOffs(328, 358).addBox(-3.0F, -37.0F, 18.0F, 6.0F, 5.0F, 3.0F, new CubeDeformation(0.05F)).texOffs(314, 358)
						.addBox(-2.0F, -30.0F, 18.0F, 4.0F, 5.0F, 3.0F, new CubeDeformation(0.05F)).texOffs(328, 358).addBox(-3.0F, -23.0F, 18.0F, 6.0F, 5.0F, 3.0F, new CubeDeformation(0.05F)).texOffs(314, 358)
						.addBox(-2.0F, -16.0F, 18.0F, 4.0F, 5.0F, 3.0F, new CubeDeformation(0.05F)).texOffs(328, 358).addBox(-3.0F, -9.0F, 18.0F, 6.0F, 5.0F, 3.0F, new CubeDeformation(0.05F)),
				PartPose.offset(0.0F, -14.0F, 1.0F));
		PartDefinition neck = chest.addOrReplaceChild("neck",
				CubeListBuilder.create().texOffs(0, 245).addBox(-6.0F, -9.0F, -6.0F, 12.0F, 12.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(42, 311).addBox(-8.0F, -3.0F, -7.0F, 16.0F, 3.0F, 15.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -40.0F, -2.0F));
		PartDefinition head = neck.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(144, 161).addBox(-8.0F, -15.0F, -5.0F, 16.0F, 14.0F, 15.0F, new CubeDeformation(0.0F)).texOffs(44, 269).addBox(-9.0F, -17.0F, -6.0F, 18.0F, 5.0F, 17.0F, new CubeDeformation(0.1F)).texOffs(18, 369)
						.addBox(-9.0F, -12.0F, -7.5F, 18.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(180, 369).addBox(-7.0F, -9.5F, -6.5F, 14.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(346, 358)
						.addBox(-8.5F, -7.0F, -8.0F, 17.0F, 3.0F, 5.0F, new CubeDeformation(0.05F)).texOffs(178, 345).addBox(-2.5F, -11.0F, -9.0F, 5.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(62, 369)
						.addBox(-7.0F, -4.0F, -7.5F, 14.0F, 3.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(92, 220).addBox(-1.0F, -20.0F, -7.0F, 2.0F, 9.0F, 16.0F, new CubeDeformation(0.0F)).texOffs(486, 245)
						.addBox(-10.0F, -11.0F, -2.0F, 3.0F, 11.0F, 10.0F, new CubeDeformation(0.0F)).texOffs(486, 245).addBox(7.0F, -11.0F, -2.0F, 3.0F, 11.0F, 10.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -5.0F, -5.0F));
		PartDefinition jaw = head
				.addOrReplaceChild("jaw",
						CubeListBuilder.create().texOffs(216, 311).addBox(-7.0F, -1.0F, -6.0F, 14.0F, 5.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(220, 369).addBox(-6.0F, -2.0F, -5.5F, 12.0F, 2.0F, 2.0F, new CubeDeformation(0.0F))
								.texOffs(226, 358).addBox(-3.0F, 2.0F, -7.5F, 6.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(246, 358).addBox(-5.0F, -1.5F, -3.0F, 10.0F, 1.0F, 8.0F, new CubeDeformation(0.0F)),
						PartPose.offset(0.0F, -1.0F, -1.0F));
		PartDefinition leg_r = demon.addOrReplaceChild("leg_r",
				CubeListBuilder.create().texOffs(0, 83).addBox(-8.0F, -3.0F, -7.0F, 14.0F, 30.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(56, 83).addBox(-11.0F, -4.0F, -9.0F, 9.0F, 24.0F, 18.0F, new CubeDeformation(0.0F)).texOffs(114, 269)
						.addBox(-9.0F, -1.0F, -10.0F, 15.0F, 17.0F, 4.0F, new CubeDeformation(0.1F)).texOffs(152, 269).addBox(-9.0F, 16.0F, -9.0F, 15.0F, 3.0F, 18.0F, new CubeDeformation(0.0F)).texOffs(128, 220)
						.addBox(-6.0F, 2.0F, 7.0F, 9.0F, 20.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(472, 220).addBox(-12.0F, 2.0F, -5.0F, 2.0F, 12.0F, 10.0F, new CubeDeformation(0.1F)),
				PartPose.offset(-11.0F, -54.0F, 0.0F));
		PartDefinition knee_r = leg_r.addOrReplaceChild("knee_r",
				CubeListBuilder.create().texOffs(236, 161).addBox(-8.0F, -5.0F, -9.0F, 14.0F, 12.0F, 16.0F, new CubeDeformation(0.0F)).texOffs(224, 291).addBox(-9.0F, -8.0F, -13.0F, 16.0F, 13.0F, 6.0F, new CubeDeformation(0.2F)).texOffs(104, 311)
						.addBox(-4.0F, -12.0F, -15.0F, 6.0F, 14.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(296, 161).addBox(-7.0F, 6.0F, -6.0F, 12.0F, 16.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(154, 220)
						.addBox(-9.0F, 6.0F, -10.0F, 16.0F, 17.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(476, 329).addBox(-6.0F, 9.0F, -11.0F, 10.0F, 11.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(268, 291)
						.addBox(-8.0F, 7.0F, 3.0F, 14.0F, 13.0F, 6.0F, new CubeDeformation(0.1F)).texOffs(126, 245).addBox(-10.0F, 18.0F, -11.0F, 18.0F, 3.0F, 20.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-2.0F, 26.0F, 0.0F));
		PartDefinition foot_r = knee_r.addOrReplaceChild("foot_r", CubeListBuilder.create().texOffs(72, 161).addBox(-8.0F, -2.0F, -12.0F, 16.0F, 9.0F, 20.0F, new CubeDeformation(0.0F)).texOffs(162, 329)
				.addBox(-7.0F, 1.0F, -20.0F, 14.0F, 6.0F, 9.0F, new CubeDeformation(0.1F)).texOffs(122, 311).addBox(-6.0F, -4.0F, -9.0F, 12.0F, 3.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.0F, 21.0F, 0.0F));
		PartDefinition leg_r_q1 = leg_r.addOrReplaceChild("leg_r_q1", CubeListBuilder.create().texOffs(496, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 24.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.0F, 2.0F, 6.0F, 0.0000F, 0.0000F, 0.0416F));
		PartDefinition knee_r_q2 = knee_r.addOrReplaceChild("knee_r_q2", CubeListBuilder.create().texOffs(320, 311).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.0F, -6.0F, -13.0F, -0.6632F, 0.0000F, 0.0000F));
		PartDefinition knee_r_q3 = knee_r.addOrReplaceChild("knee_r_q3", CubeListBuilder.create().texOffs(370, 269).addBox(-7.0F, -3.0F, -3.0F, 14.0F, 17.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.0F, 6.0F, -10.0F, -0.1571F, 0.0000F, 0.0000F));
		PartDefinition knee_r_q4 = knee_r.addOrReplaceChild("knee_r_q4", CubeListBuilder.create().texOffs(502, 192).addBox(-1.0F, -8.0F, -4.5F, 2.0F, 20.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.0F, 6.0F, -10.0F, -0.1571F, 0.0000F, 0.0000F));
		PartDefinition knee_r_q5 = knee_r.addOrReplaceChild("knee_r_q5", CubeListBuilder.create().texOffs(480, 291).addBox(-2.0F, -14.0F, -1.0F, 4.0F, 14.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.0F, 8.0F, 8.0F, -0.6981F, 0.0000F, 0.0000F));
		PartDefinition foot_r_q6 = foot_r.addOrReplaceChild("foot_r_q6", CubeListBuilder.create().texOffs(0, 345).addBox(-2.0F, -1.0F, -8.0F, 4.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.5F, 3.0F, -19.0F, 0.2443F, 0.0000F, 0.0000F));
		PartDefinition foot_r_q7 = foot_r.addOrReplaceChild("foot_r_q7", CubeListBuilder.create().texOffs(0, 345).addBox(-2.0F, -1.0F, -8.0F, 4.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 3.0F, -19.0F, 0.2443F, 0.0000F, 0.0000F));
		PartDefinition foot_r_q8 = foot_r.addOrReplaceChild("foot_r_q8", CubeListBuilder.create().texOffs(0, 345).addBox(-2.0F, -1.0F, -8.0F, 4.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.5F, 3.0F, -19.0F, 0.2443F, 0.0000F, 0.0000F));
		PartDefinition foot_r_q9 = foot_r.addOrReplaceChild("foot_r_q9", CubeListBuilder.create().texOffs(478, 345).addBox(-2.0F, -2.0F, -1.0F, 4.0F, 4.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 3.0F, 8.0F, -0.3142F, 0.0000F, 0.0000F));
		PartDefinition leg_l = demon.addOrReplaceChild("leg_l",
				CubeListBuilder.create().texOffs(0, 83).addBox(-6.0F, -3.0F, -7.0F, 14.0F, 30.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(56, 83).addBox(2.0F, -4.0F, -9.0F, 9.0F, 24.0F, 18.0F, new CubeDeformation(0.0F)).texOffs(114, 269)
						.addBox(-6.0F, -1.0F, -10.0F, 15.0F, 17.0F, 4.0F, new CubeDeformation(0.1F)).texOffs(152, 269).addBox(-6.0F, 16.0F, -9.0F, 15.0F, 3.0F, 18.0F, new CubeDeformation(0.0F)).texOffs(128, 220)
						.addBox(-3.0F, 2.0F, 7.0F, 9.0F, 20.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(472, 220).addBox(10.0F, 2.0F, -5.0F, 2.0F, 12.0F, 10.0F, new CubeDeformation(0.1F)),
				PartPose.offset(11.0F, -54.0F, 0.0F));
		PartDefinition knee_l = leg_l.addOrReplaceChild("knee_l",
				CubeListBuilder.create().texOffs(236, 161).addBox(-6.0F, -5.0F, -9.0F, 14.0F, 12.0F, 16.0F, new CubeDeformation(0.0F)).texOffs(224, 291).addBox(-7.0F, -8.0F, -13.0F, 16.0F, 13.0F, 6.0F, new CubeDeformation(0.2F)).texOffs(104, 311)
						.addBox(-2.0F, -12.0F, -15.0F, 6.0F, 14.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(296, 161).addBox(-5.0F, 6.0F, -6.0F, 12.0F, 16.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(154, 220)
						.addBox(-7.0F, 6.0F, -10.0F, 16.0F, 17.0F, 7.0F, new CubeDeformation(0.0F)).texOffs(476, 329).addBox(-4.0F, 9.0F, -11.0F, 10.0F, 11.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(268, 291)
						.addBox(-6.0F, 7.0F, 3.0F, 14.0F, 13.0F, 6.0F, new CubeDeformation(0.1F)).texOffs(126, 245).addBox(-8.0F, 18.0F, -11.0F, 18.0F, 3.0F, 20.0F, new CubeDeformation(0.0F)),
				PartPose.offset(2.0F, 26.0F, 0.0F));
		PartDefinition foot_l = knee_l.addOrReplaceChild("foot_l", CubeListBuilder.create().texOffs(72, 161).addBox(-8.0F, -2.0F, -12.0F, 16.0F, 9.0F, 20.0F, new CubeDeformation(0.0F)).texOffs(162, 329)
				.addBox(-7.0F, 1.0F, -20.0F, 14.0F, 6.0F, 9.0F, new CubeDeformation(0.1F)).texOffs(122, 311).addBox(-6.0F, -4.0F, -9.0F, 12.0F, 3.0F, 14.0F, new CubeDeformation(0.0F)), PartPose.offset(1.0F, 21.0F, 0.0F));
		PartDefinition leg_l_q10 = leg_l.addOrReplaceChild("leg_l_q10", CubeListBuilder.create().texOffs(496, 0).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 24.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.0F, 2.0F, 6.0F, 0.0000F, 0.0000F, -0.0416F));
		PartDefinition knee_l_q11 = knee_l.addOrReplaceChild("knee_l_q11", CubeListBuilder.create().texOffs(320, 311).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.0F, -6.0F, -13.0F, -0.6632F, 0.0000F, 0.0000F));
		PartDefinition knee_l_q12 = knee_l.addOrReplaceChild("knee_l_q12", CubeListBuilder.create().texOffs(370, 269).addBox(-7.0F, -3.0F, -3.0F, 14.0F, 17.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.0F, 6.0F, -10.0F, -0.1571F, 0.0000F, 0.0000F));
		PartDefinition knee_l_q13 = knee_l.addOrReplaceChild("knee_l_q13", CubeListBuilder.create().texOffs(502, 192).addBox(-1.0F, -8.0F, -4.5F, 2.0F, 20.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.0F, 6.0F, -10.0F, -0.1571F, 0.0000F, 0.0000F));
		PartDefinition knee_l_q14 = knee_l.addOrReplaceChild("knee_l_q14", CubeListBuilder.create().texOffs(480, 291).addBox(-2.0F, -14.0F, -1.0F, 4.0F, 14.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.0F, 8.0F, 8.0F, -0.6981F, 0.0000F, 0.0000F));
		PartDefinition foot_l_q15 = foot_l.addOrReplaceChild("foot_l_q15", CubeListBuilder.create().texOffs(0, 345).addBox(-2.0F, -1.0F, -8.0F, 4.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.5F, 3.0F, -19.0F, 0.2443F, 0.0000F, 0.0000F));
		PartDefinition foot_l_q16 = foot_l.addOrReplaceChild("foot_l_q16", CubeListBuilder.create().texOffs(0, 345).addBox(-2.0F, -1.0F, -8.0F, 4.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 3.0F, -19.0F, 0.2443F, 0.0000F, 0.0000F));
		PartDefinition foot_l_q17 = foot_l.addOrReplaceChild("foot_l_q17", CubeListBuilder.create().texOffs(0, 345).addBox(-2.0F, -1.0F, -8.0F, 4.0F, 4.0F, 9.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.5F, 3.0F, -19.0F, 0.2443F, 0.0000F, 0.0000F));
		PartDefinition foot_l_q18 = foot_l.addOrReplaceChild("foot_l_q18", CubeListBuilder.create().texOffs(478, 345).addBox(-2.0F, -2.0F, -1.0F, 4.0F, 4.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 3.0F, 8.0F, -0.3142F, 0.0000F, 0.0000F));
		PartDefinition tasset_r = hips.addOrReplaceChild("tasset_r", CubeListBuilder.create().texOffs(452, 127).addBox(-4.0F, -1.0F, -9.0F, 4.0F, 13.0F, 18.0F, new CubeDeformation(0.1F)).texOffs(0, 161)
				.addBox(-6.0F, 10.0F, -10.0F, 4.0F, 11.0F, 20.0F, new CubeDeformation(0.0F)).texOffs(298, 245).addBox(-6.0F, 20.0F, -10.0F, 4.0F, 2.0F, 20.0F, new CubeDeformation(0.15F)),
				PartPose.offsetAndRotation(-13.0F, -7.0F, 0.0F, 0.0000F, 0.0000F, 0.2443F));
		PartDefinition tasset_r_q19 = tasset_r.addOrReplaceChild("tasset_r_q19", CubeListBuilder.create().texOffs(370, 311).addBox(-2.0F, -12.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.0F, 7.0F, 0.0F, 0.0000F, 0.0000F, 0.5236F));
		PartDefinition tassetf_r = hips.addOrReplaceChild("tassetf_r",
				CubeListBuilder.create().texOffs(0, 311).addBox(-5.0F, -1.0F, -3.0F, 9.0F, 15.0F, 3.0F, new CubeDeformation(0.1F)).texOffs(136, 369).addBox(-5.0F, 13.0F, -3.0F, 9.0F, 2.0F, 3.0F, new CubeDeformation(0.15F)),
				PartPose.offsetAndRotation(-11.0F, -7.0F, -10.0F, -0.1396F, 0.0000F, 0.0698F));
		PartDefinition tasset_l = hips.addOrReplaceChild("tasset_l", CubeListBuilder.create().texOffs(452, 127).addBox(0.0F, -1.0F, -9.0F, 4.0F, 13.0F, 18.0F, new CubeDeformation(0.1F)).texOffs(0, 161)
				.addBox(2.0F, 10.0F, -10.0F, 4.0F, 11.0F, 20.0F, new CubeDeformation(0.0F)).texOffs(298, 245).addBox(2.0F, 20.0F, -10.0F, 4.0F, 2.0F, 20.0F, new CubeDeformation(0.15F)),
				PartPose.offsetAndRotation(13.0F, -7.0F, 0.0F, 0.0000F, 0.0000F, -0.2443F));
		PartDefinition tasset_l_q20 = tasset_l.addOrReplaceChild("tasset_l_q20", CubeListBuilder.create().texOffs(370, 311).addBox(-2.0F, -12.0F, -2.0F, 4.0F, 12.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.0F, 7.0F, 0.0F, 0.0000F, 0.0000F, -0.5236F));
		PartDefinition tassetf_l = hips.addOrReplaceChild("tassetf_l",
				CubeListBuilder.create().texOffs(0, 311).addBox(-4.0F, -1.0F, -3.0F, 9.0F, 15.0F, 3.0F, new CubeDeformation(0.1F)).texOffs(136, 369).addBox(-4.0F, 13.0F, -3.0F, 9.0F, 2.0F, 3.0F, new CubeDeformation(0.15F)),
				PartPose.offsetAndRotation(11.0F, -7.0F, -10.0F, -0.1396F, 0.0000F, -0.0698F));
		PartDefinition tabard_1 = hips.addOrReplaceChild("tabard_1", CubeListBuilder.create().texOffs(386, 311).addBox(-6.0F, 0.0F, -0.5F, 12.0F, 15.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -2.0F, -11.5F));
		PartDefinition train_1 = hips.addOrReplaceChild("train_1", CubeListBuilder.create().texOffs(412, 311).addBox(-11.0F, 0.0F, -0.5F, 22.0F, 15.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -5.0F, 10.0F));
		PartDefinition tabard_2 = tabard_1.addOrReplaceChild("tabard_2", CubeListBuilder.create().texOffs(458, 311).addBox(-7.0F, 0.0F, -0.5F, 14.0F, 15.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, 0.0F));
		PartDefinition train_2 = train_1.addOrReplaceChild("train_2", CubeListBuilder.create().texOffs(0, 329).addBox(-12.0F, 0.0F, -0.5F, 24.0F, 15.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, 0.0F));
		PartDefinition tabard_3 = tabard_2.addOrReplaceChild("tabard_3", CubeListBuilder.create().texOffs(208, 329).addBox(-7.0F, 0.0F, -0.5F, 14.0F, 14.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, 0.0F));
		PartDefinition train_3 = train_2.addOrReplaceChild("train_3", CubeListBuilder.create().texOffs(308, 291).addBox(-13.0F, 0.0F, -0.5F, 26.0F, 18.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 15.0F, 0.0F));
		PartDefinition chain_r1 = hips.addOrReplaceChild("chain_r1", CubeListBuilder.create().texOffs(302, 329).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 13.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(-10.0F, -9.0F, -10.5F));
		PartDefinition chain_r2 = chain_r1.addOrReplaceChild("chain_r2",
				CubeListBuilder.create().texOffs(70, 358).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(140, 358).addBox(-2.0F, 8.0F, -3.0F, 4.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 13.0F, 0.0F));
		PartDefinition chain_l1 = hips.addOrReplaceChild("chain_l1", CubeListBuilder.create().texOffs(302, 329).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 13.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(10.0F, -9.0F, -10.5F));
		PartDefinition chain_l2 = chain_l1.addOrReplaceChild("chain_l2",
				CubeListBuilder.create().texOffs(70, 358).addBox(-1.0F, 0.0F, -2.0F, 2.0F, 9.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(154, 358).addBox(-2.0F, 8.0F, -3.0F, 4.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 13.0F, 0.0F));
		PartDefinition torso_q21 = torso.addOrReplaceChild("torso_q21", CubeListBuilder.create().texOffs(496, 220).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 18.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-10.0F, 0.0F, -4.0F, 0.0547F, 0.0000F, 2.9764F));
		PartDefinition torso_q22 = torso.addOrReplaceChild("torso_q22", CubeListBuilder.create().texOffs(496, 220).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 18.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-8.0F, 0.0F, 3.0F, 0.0547F, 0.0000F, 2.9764F));
		PartDefinition torso_q23 = torso.addOrReplaceChild("torso_q23", CubeListBuilder.create().texOffs(496, 220).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 18.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0F, 0.0F, 7.0F, 0.0547F, 0.0000F, 2.9764F));
		PartDefinition torso_q24 = torso.addOrReplaceChild("torso_q24", CubeListBuilder.create().texOffs(490, 192).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 20.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-13.0F, -1.0F, -1.0F, 0.1026F, 0.0000F, 2.9341F));
		PartDefinition torso_q25 = torso.addOrReplaceChild("torso_q25", CubeListBuilder.create().texOffs(496, 220).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 18.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(10.0F, 0.0F, -4.0F, 0.0547F, 0.0000F, -2.9764F));
		PartDefinition torso_q26 = torso.addOrReplaceChild("torso_q26", CubeListBuilder.create().texOffs(496, 220).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 18.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(8.0F, 0.0F, 3.0F, 0.0547F, 0.0000F, -2.9764F));
		PartDefinition torso_q27 = torso.addOrReplaceChild("torso_q27", CubeListBuilder.create().texOffs(496, 220).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 18.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0F, 0.0F, 7.0F, 0.0547F, 0.0000F, -2.9764F));
		PartDefinition torso_q28 = torso.addOrReplaceChild("torso_q28", CubeListBuilder.create().texOffs(490, 192).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 20.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(13.0F, -1.0F, -1.0F, 0.1026F, 0.0000F, -2.9341F));
		PartDefinition chest_q29 = chest.addOrReplaceChild("chest_q29", CubeListBuilder.create().texOffs(294, 0).addBox(-4.0F, 0.0F, -8.0F, 8.0F, 34.0F, 16.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-24.0F, -34.0F, 4.0F, 0.0000F, 0.0000F, -0.2967F));
		PartDefinition chest_q30 = chest.addOrReplaceChild("chest_q30", CubeListBuilder.create().texOffs(48, 161).addBox(-5.5F, 4.0F, -5.0F, 2.0F, 20.0F, 10.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-24.0F, -34.0F, 4.0F, 0.0000F, 0.0000F, -0.2967F));
		PartDefinition chest_q31 = chest.addOrReplaceChild("chest_q31", CubeListBuilder.create().texOffs(0, 220).addBox(-13.0F, -5.0F, -10.0F, 26.0F, 5.0F, 20.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-30.0F, -42.0F, 2.0F, 0.0000F, 0.0000F, 0.2793F));
		PartDefinition chest_q32 = chest.addOrReplaceChild("chest_q32", CubeListBuilder.create().texOffs(294, 0).addBox(-4.0F, 0.0F, -8.0F, 8.0F, 34.0F, 16.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(24.0F, -34.0F, 4.0F, 0.0000F, 0.0000F, 0.2967F));
		PartDefinition chest_q33 = chest.addOrReplaceChild("chest_q33", CubeListBuilder.create().texOffs(48, 161).addBox(3.5F, 4.0F, -5.0F, 2.0F, 20.0F, 10.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(24.0F, -34.0F, 4.0F, 0.0000F, 0.0000F, 0.2967F));
		PartDefinition chest_q34 = chest.addOrReplaceChild("chest_q34", CubeListBuilder.create().texOffs(0, 220).addBox(-13.0F, -5.0F, -10.0F, 26.0F, 5.0F, 20.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(30.0F, -42.0F, 2.0F, 0.0000F, 0.0000F, -0.2793F));
		PartDefinition chest_q35 = chest.addOrReplaceChild("chest_q35", CubeListBuilder.create().texOffs(260, 345).addBox(-4.5F, -23.0F, -6.0F, 9.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 0.1963F));
		PartDefinition chest_q36 = chest.addOrReplaceChild("chest_q36", CubeListBuilder.create().texOffs(260, 345).addBox(-4.5F, -23.0F, -6.0F, 9.0F, 4.0F, 8.0F, new CubeDeformation(0.02F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 0.5890F));
		PartDefinition chest_q37 = chest.addOrReplaceChild("chest_q37", CubeListBuilder.create().texOffs(260, 345).addBox(-4.5F, -23.0F, -6.0F, 9.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 0.9817F));
		PartDefinition chest_q38 = chest.addOrReplaceChild("chest_q38", CubeListBuilder.create().texOffs(260, 345).addBox(-4.5F, -23.0F, -6.0F, 9.0F, 4.0F, 8.0F, new CubeDeformation(0.02F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 1.3744F));
		PartDefinition chest_q39 = chest.addOrReplaceChild("chest_q39", CubeListBuilder.create().texOffs(260, 345).addBox(-4.5F, -23.0F, -6.0F, 9.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 1.7671F));
		PartDefinition chest_q40 = chest.addOrReplaceChild("chest_q40", CubeListBuilder.create().texOffs(260, 345).addBox(-4.5F, -23.0F, -6.0F, 9.0F, 4.0F, 8.0F, new CubeDeformation(0.02F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 2.1598F));
		PartDefinition chest_q41 = chest.addOrReplaceChild("chest_q41", CubeListBuilder.create().texOffs(260, 345).addBox(-4.5F, -23.0F, -6.0F, 9.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 2.5525F));
		PartDefinition chest_q42 = chest.addOrReplaceChild("chest_q42", CubeListBuilder.create().texOffs(260, 345).addBox(-4.5F, -23.0F, -6.0F, 9.0F, 4.0F, 8.0F, new CubeDeformation(0.02F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 2.9452F));
		PartDefinition chest_q43 = chest.addOrReplaceChild("chest_q43", CubeListBuilder.create().texOffs(260, 345).addBox(-4.5F, -23.0F, -6.0F, 9.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 3.3379F));
		PartDefinition chest_q44 = chest.addOrReplaceChild("chest_q44", CubeListBuilder.create().texOffs(260, 345).addBox(-4.5F, -23.0F, -6.0F, 9.0F, 4.0F, 8.0F, new CubeDeformation(0.02F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 3.7306F));
		PartDefinition chest_q45 = chest.addOrReplaceChild("chest_q45", CubeListBuilder.create().texOffs(260, 345).addBox(-4.5F, -23.0F, -6.0F, 9.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 4.1233F));
		PartDefinition chest_q46 = chest.addOrReplaceChild("chest_q46", CubeListBuilder.create().texOffs(260, 345).addBox(-4.5F, -23.0F, -6.0F, 9.0F, 4.0F, 8.0F, new CubeDeformation(0.02F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 4.5160F));
		PartDefinition chest_q47 = chest.addOrReplaceChild("chest_q47", CubeListBuilder.create().texOffs(260, 345).addBox(-4.5F, -23.0F, -6.0F, 9.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 4.9087F));
		PartDefinition chest_q48 = chest.addOrReplaceChild("chest_q48", CubeListBuilder.create().texOffs(260, 345).addBox(-4.5F, -23.0F, -6.0F, 9.0F, 4.0F, 8.0F, new CubeDeformation(0.02F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 5.3014F));
		PartDefinition chest_q49 = chest.addOrReplaceChild("chest_q49", CubeListBuilder.create().texOffs(260, 345).addBox(-4.5F, -23.0F, -6.0F, 9.0F, 4.0F, 8.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 5.6941F));
		PartDefinition chest_q50 = chest.addOrReplaceChild("chest_q50", CubeListBuilder.create().texOffs(260, 345).addBox(-4.5F, -23.0F, -6.0F, 9.0F, 4.0F, 8.0F, new CubeDeformation(0.02F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 6.0868F));
		PartDefinition chest_q51 = chest.addOrReplaceChild("chest_q51", CubeListBuilder.create().texOffs(168, 358).addBox(-1.5F, -26.0F, -8.0F, 3.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 0.3927F));
		PartDefinition chest_q52 = chest.addOrReplaceChild("chest_q52", CubeListBuilder.create().texOffs(168, 358).addBox(-1.5F, -26.0F, -8.0F, 3.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 1.1781F));
		PartDefinition chest_q53 = chest.addOrReplaceChild("chest_q53", CubeListBuilder.create().texOffs(168, 358).addBox(-1.5F, -26.0F, -8.0F, 3.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 1.9635F));
		PartDefinition chest_q54 = chest.addOrReplaceChild("chest_q54", CubeListBuilder.create().texOffs(168, 358).addBox(-1.5F, -26.0F, -8.0F, 3.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 2.7489F));
		PartDefinition chest_q55 = chest.addOrReplaceChild("chest_q55", CubeListBuilder.create().texOffs(168, 358).addBox(-1.5F, -26.0F, -8.0F, 3.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 3.5343F));
		PartDefinition chest_q56 = chest.addOrReplaceChild("chest_q56", CubeListBuilder.create().texOffs(168, 358).addBox(-1.5F, -26.0F, -8.0F, 3.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 4.3197F));
		PartDefinition chest_q57 = chest.addOrReplaceChild("chest_q57", CubeListBuilder.create().texOffs(168, 358).addBox(-1.5F, -26.0F, -8.0F, 3.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 5.1051F));
		PartDefinition chest_q58 = chest.addOrReplaceChild("chest_q58", CubeListBuilder.create().texOffs(168, 358).addBox(-1.5F, -26.0F, -8.0F, 3.0F, 5.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -20.0F, -2.0F, 0.0000F, 0.0000F, 5.8905F));
		PartDefinition chest_q59 = chest.addOrReplaceChild("chest_q59", CubeListBuilder.create().texOffs(298, 83).addBox(-17.0F, -17.0F, 3.0F, 34.0F, 34.0F, 3.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -20.0F, -2.0F));
		PartDefinition ribs_r = chest.addOrReplaceChild("ribs_r", CubeListBuilder.create(), PartPose.offset(-19.0F, -20.0F, 0.0F));
		PartDefinition ribs_r_q60 = ribs_r.addOrReplaceChild("ribs_r_q60", CubeListBuilder.create().texOffs(174, 311).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 12.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.0F, -14.0F, 0.0F, -1.4251F, 0.0000F, 0.7117F));
		PartDefinition ribs_r_q61 = ribs_r.addOrReplaceChild("ribs_r_q61", CubeListBuilder.create().texOffs(488, 311).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 13.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.15F, -12.667F, -12.0F, -1.1071F, 0.0000F, -1.3467F));
		PartDefinition ribs_r_q62 = ribs_r.addOrReplaceChild("ribs_r_q62", CubeListBuilder.create().texOffs(500, 345).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.7F, -11.333F, -24.0F, -0.5929F, 0.0000F, -1.3901F));
		PartDefinition ribs_r_q63 = ribs_r.addOrReplaceChild("ribs_r_q63", CubeListBuilder.create().texOffs(24, 311).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 13.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, -1.1993F, 0.0000F, 1.5708F));
		PartDefinition ribs_r_q64 = ribs_r.addOrReplaceChild("ribs_r_q64", CubeListBuilder.create().texOffs(500, 269).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.675F, 0.0F, -12.0F, -1.0537F, 0.0000F, -1.5708F));
		PartDefinition ribs_r_q65 = ribs_r.addOrReplaceChild("ribs_r_q65", CubeListBuilder.create().texOffs(500, 329).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.15F, 0.0F, -24.0F, -0.4697F, 0.0000F, -1.5708F));
		PartDefinition ribs_r_q66 = ribs_r.addOrReplaceChild("ribs_r_q66", CubeListBuilder.create().texOffs(174, 311).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 12.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.0F, 13.0F, 0.0F, -1.4251F, 0.0000F, 2.4299F));
		PartDefinition ribs_r_q67 = ribs_r.addOrReplaceChild("ribs_r_q67", CubeListBuilder.create().texOffs(488, 311).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 13.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.15F, 11.667F, -12.0F, -1.1071F, 0.0000F, -1.7949F));
		PartDefinition ribs_r_q68 = ribs_r.addOrReplaceChild("ribs_r_q68", CubeListBuilder.create().texOffs(500, 345).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.7F, 10.333F, -24.0F, -0.5929F, 0.0000F, -1.7515F));
		PartDefinition ribs_l = chest.addOrReplaceChild("ribs_l", CubeListBuilder.create(), PartPose.offset(19.0F, -20.0F, 0.0F));
		PartDefinition ribs_l_q69 = ribs_l.addOrReplaceChild("ribs_l_q69", CubeListBuilder.create().texOffs(174, 311).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 12.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.0F, -14.0F, 0.0F, -1.4251F, 0.0000F, -0.7117F));
		PartDefinition ribs_l_q70 = ribs_l.addOrReplaceChild("ribs_l_q70", CubeListBuilder.create().texOffs(488, 311).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 13.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.15F, -12.667F, -12.0F, -1.1071F, 0.0000F, 1.3467F));
		PartDefinition ribs_l_q71 = ribs_l.addOrReplaceChild("ribs_l_q71", CubeListBuilder.create().texOffs(500, 345).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.7F, -11.333F, -24.0F, -0.5929F, 0.0000F, 1.3901F));
		PartDefinition ribs_l_q72 = ribs_l.addOrReplaceChild("ribs_l_q72", CubeListBuilder.create().texOffs(24, 311).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 13.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, -1.1993F, 0.0000F, -1.5708F));
		PartDefinition ribs_l_q73 = ribs_l.addOrReplaceChild("ribs_l_q73", CubeListBuilder.create().texOffs(500, 269).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 14.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.675F, 0.0F, -12.0F, -1.0537F, 0.0000F, 1.5708F));
		PartDefinition ribs_l_q74 = ribs_l.addOrReplaceChild("ribs_l_q74", CubeListBuilder.create().texOffs(500, 329).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.15F, 0.0F, -24.0F, -0.4697F, 0.0000F, 1.5708F));
		PartDefinition ribs_l_q75 = ribs_l.addOrReplaceChild("ribs_l_q75", CubeListBuilder.create().texOffs(174, 311).addBox(-2.0F, 0.0F, -2.5F, 4.0F, 12.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.0F, 13.0F, 0.0F, -1.4251F, 0.0000F, -2.4299F));
		PartDefinition ribs_l_q76 = ribs_l.addOrReplaceChild("ribs_l_q76", CubeListBuilder.create().texOffs(488, 311).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 13.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.15F, 11.667F, -12.0F, -1.1071F, 0.0000F, 1.7949F));
		PartDefinition ribs_l_q77 = ribs_l.addOrReplaceChild("ribs_l_q77", CubeListBuilder.create().texOffs(500, 345).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.7F, 10.333F, -24.0F, -0.5929F, 0.0000F, 1.7515F));
		PartDefinition core = chest.addOrReplaceChild("core", CubeListBuilder.create(), PartPose.offset(0.0F, -20.0F, -9.0F));
		PartDefinition core_spin = core.addOrReplaceChild("core_spin",
				CubeListBuilder.create().texOffs(50, 329).addBox(-7.0F, -4.0F, -4.0F, 14.0F, 8.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(410, 245).addBox(-4.0F, -7.0F, -4.0F, 8.0F, 14.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(442, 245)
						.addBox(-4.0F, -4.0F, -7.0F, 8.0F, 8.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(0, 291).addBox(-6.0F, -6.0F, -4.0F, 12.0F, 12.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(40, 291)
						.addBox(-6.0F, -4.0F, -6.0F, 12.0F, 8.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(384, 220).addBox(-4.0F, -6.0F, -6.0F, 8.0F, 12.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(0, 269)
						.addBox(-5.5F, -5.5F, -5.5F, 11.0F, 11.0F, 11.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition shell_t = chest.addOrReplaceChild("shell_t",
				CubeListBuilder.create().texOffs(98, 345).addBox(-5.0F, -17.5F, -20.0F, 10.0F, 3.0F, 10.0F, new CubeDeformation(0.1F)).texOffs(182, 358).addBox(-2.5F, -20.5F, -17.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -21.0F, 6.0F, -0.0873F, 0.0000F, 0.0000F));
		PartDefinition shell_b = chest.addOrReplaceChild("shell_b",
				CubeListBuilder.create().texOffs(138, 345).addBox(-5.0F, 14.5F, -20.0F, 10.0F, 3.0F, 10.0F, new CubeDeformation(0.1F)).texOffs(182, 358).addBox(-2.5F, 16.5F, -17.5F, 5.0F, 4.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -19.0F, 6.0F, 0.0873F, 0.0000F, 0.0000F));
		PartDefinition shell_t_q78 = shell_t.addOrReplaceChild("shell_t_q78", CubeListBuilder.create().texOffs(308, 329).addBox(-6.5F, -5.5F, -17.5F, 13.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, -0.4189F, 0.0000F, 0.0000F));
		PartDefinition shell_t_q79 = shell_t.addOrReplaceChild("shell_t_q79", CubeListBuilder.create().texOffs(26, 345).addBox(-4.5F, -5.0F, -17.5F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, -0.9774F, 0.0000F, 0.0000F));
		PartDefinition shell_t_q80 = shell_t.addOrReplaceChild("shell_t_q80", CubeListBuilder.create().texOffs(418, 358).addBox(-7.5F, -3.0F, -19.5F, 15.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 1.0F, -15.0F));
		PartDefinition shell_t_q81 = shell_t.addOrReplaceChild("shell_t_q81", CubeListBuilder.create().texOffs(456, 358).addBox(-1.5F, -4.5F, -22.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, 0.0000F, 0.3927F, 0.0000F));
		PartDefinition shell_t_q82 = shell_t.addOrReplaceChild("shell_t_q82", CubeListBuilder.create().texOffs(340, 329).addBox(-6.5F, -5.5F, -17.5F, 13.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, -0.4189F, 0.7854F, 0.0000F));
		PartDefinition shell_t_q83 = shell_t.addOrReplaceChild("shell_t_q83", CubeListBuilder.create().texOffs(50, 345).addBox(-4.5F, -5.0F, -17.5F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, -0.9774F, 0.7854F, 0.0000F));
		PartDefinition shell_t_q84 = shell_t.addOrReplaceChild("shell_t_q84", CubeListBuilder.create().texOffs(418, 358).addBox(-7.5F, -3.0F, -19.5F, 15.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, 0.0000F, 0.7854F, 0.0000F));
		PartDefinition shell_t_q85 = shell_t.addOrReplaceChild("shell_t_q85", CubeListBuilder.create().texOffs(372, 329).addBox(-6.5F, -5.5F, -17.5F, 13.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, -0.4189F, 1.5708F, 0.0000F));
		PartDefinition shell_t_q86 = shell_t.addOrReplaceChild("shell_t_q86", CubeListBuilder.create().texOffs(74, 345).addBox(-4.5F, -5.0F, -17.5F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, -0.9774F, 1.5708F, 0.0000F));
		PartDefinition shell_t_q87 = shell_t.addOrReplaceChild("shell_t_q87", CubeListBuilder.create().texOffs(418, 358).addBox(-7.5F, -3.0F, -19.5F, 15.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, 0.0000F, 1.5708F, 0.0000F));
		PartDefinition shell_t_q88 = shell_t.addOrReplaceChild("shell_t_q88", CubeListBuilder.create().texOffs(456, 358).addBox(-1.5F, -4.5F, -22.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, 0.0000F, 1.9635F, 0.0000F));
		PartDefinition shell_t_q89 = shell_t.addOrReplaceChild("shell_t_q89", CubeListBuilder.create().texOffs(340, 329).addBox(-6.5F, -5.5F, -17.5F, 13.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, -0.4189F, 2.3562F, 0.0000F));
		PartDefinition shell_t_q90 = shell_t.addOrReplaceChild("shell_t_q90", CubeListBuilder.create().texOffs(74, 345).addBox(-4.5F, -5.0F, -17.5F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, -0.9774F, 2.3562F, 0.0000F));
		PartDefinition shell_t_q91 = shell_t.addOrReplaceChild("shell_t_q91", CubeListBuilder.create().texOffs(418, 358).addBox(-7.5F, -3.0F, -19.5F, 15.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, 0.0000F, 2.3562F, 0.0000F));
		PartDefinition shell_t_q92 = shell_t.addOrReplaceChild("shell_t_q92", CubeListBuilder.create().texOffs(340, 329).addBox(-6.5F, -5.5F, -17.5F, 13.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, -0.4189F, 3.1416F, 0.0000F));
		PartDefinition shell_t_q93 = shell_t.addOrReplaceChild("shell_t_q93", CubeListBuilder.create().texOffs(74, 345).addBox(-4.5F, -5.0F, -17.5F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, -0.9774F, 3.1416F, 0.0000F));
		PartDefinition shell_t_q94 = shell_t.addOrReplaceChild("shell_t_q94", CubeListBuilder.create().texOffs(418, 358).addBox(-7.5F, -3.0F, -19.5F, 15.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, 0.0000F, 3.1416F, 0.0000F));
		PartDefinition shell_t_q95 = shell_t.addOrReplaceChild("shell_t_q95", CubeListBuilder.create().texOffs(456, 358).addBox(-1.5F, -4.5F, -22.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, 0.0000F, 3.5343F, 0.0000F));
		PartDefinition shell_t_q96 = shell_t.addOrReplaceChild("shell_t_q96", CubeListBuilder.create().texOffs(372, 329).addBox(-6.5F, -5.5F, -17.5F, 13.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, -0.4189F, 3.9270F, 0.0000F));
		PartDefinition shell_t_q97 = shell_t.addOrReplaceChild("shell_t_q97", CubeListBuilder.create().texOffs(26, 345).addBox(-4.5F, -5.0F, -17.5F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, -0.9774F, 3.9270F, 0.0000F));
		PartDefinition shell_t_q98 = shell_t.addOrReplaceChild("shell_t_q98", CubeListBuilder.create().texOffs(418, 358).addBox(-7.5F, -3.0F, -19.5F, 15.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, 0.0000F, 3.9270F, 0.0000F));
		PartDefinition shell_t_q99 = shell_t.addOrReplaceChild("shell_t_q99", CubeListBuilder.create().texOffs(372, 329).addBox(-6.5F, -5.5F, -17.5F, 13.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, -0.4189F, 4.7124F, 0.0000F));
		PartDefinition shell_t_q100 = shell_t.addOrReplaceChild("shell_t_q100", CubeListBuilder.create().texOffs(26, 345).addBox(-4.5F, -5.0F, -17.5F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, -0.9774F, 4.7124F, 0.0000F));
		PartDefinition shell_t_q101 = shell_t.addOrReplaceChild("shell_t_q101", CubeListBuilder.create().texOffs(418, 358).addBox(-7.5F, -3.0F, -19.5F, 15.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, 0.0000F, 4.7124F, 0.0000F));
		PartDefinition shell_t_q102 = shell_t.addOrReplaceChild("shell_t_q102", CubeListBuilder.create().texOffs(456, 358).addBox(-1.5F, -4.5F, -22.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, 0.0000F, 5.1051F, 0.0000F));
		PartDefinition shell_t_q103 = shell_t.addOrReplaceChild("shell_t_q103", CubeListBuilder.create().texOffs(308, 329).addBox(-6.5F, -5.5F, -17.5F, 13.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, -0.4189F, 5.4978F, 0.0000F));
		PartDefinition shell_t_q104 = shell_t.addOrReplaceChild("shell_t_q104", CubeListBuilder.create().texOffs(50, 345).addBox(-4.5F, -5.0F, -17.5F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, -0.9774F, 5.4978F, 0.0000F));
		PartDefinition shell_t_q105 = shell_t.addOrReplaceChild("shell_t_q105", CubeListBuilder.create().texOffs(418, 358).addBox(-7.5F, -3.0F, -19.5F, 15.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 1.0F, -15.0F, 0.0000F, 5.4978F, 0.0000F));
		PartDefinition shell_b_q106 = shell_b.addOrReplaceChild("shell_b_q106", CubeListBuilder.create().texOffs(372, 329).addBox(-6.5F, -5.5F, -17.5F, 13.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.4189F, 0.0000F, 0.0000F));
		PartDefinition shell_b_q107 = shell_b.addOrReplaceChild("shell_b_q107", CubeListBuilder.create().texOffs(26, 345).addBox(-4.5F, -5.0F, -17.5F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.9774F, 0.0000F, 0.0000F));
		PartDefinition shell_b_q108 = shell_b.addOrReplaceChild("shell_b_q108", CubeListBuilder.create().texOffs(418, 358).addBox(-7.5F, 0.0F, -19.5F, 15.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -1.0F, -15.0F));
		PartDefinition shell_b_q109 = shell_b.addOrReplaceChild("shell_b_q109", CubeListBuilder.create().texOffs(456, 358).addBox(-1.5F, 0.5F, -22.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.0000F, 0.3927F, 0.0000F));
		PartDefinition shell_b_q110 = shell_b.addOrReplaceChild("shell_b_q110", CubeListBuilder.create().texOffs(308, 329).addBox(-6.5F, -5.5F, -17.5F, 13.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.4189F, 0.7854F, 0.0000F));
		PartDefinition shell_b_q111 = shell_b.addOrReplaceChild("shell_b_q111", CubeListBuilder.create().texOffs(50, 345).addBox(-4.5F, -5.0F, -17.5F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.9774F, 0.7854F, 0.0000F));
		PartDefinition shell_b_q112 = shell_b.addOrReplaceChild("shell_b_q112", CubeListBuilder.create().texOffs(418, 358).addBox(-7.5F, 0.0F, -19.5F, 15.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.0000F, 0.7854F, 0.0000F));
		PartDefinition shell_b_q113 = shell_b.addOrReplaceChild("shell_b_q113", CubeListBuilder.create().texOffs(308, 329).addBox(-6.5F, -5.5F, -17.5F, 13.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.4189F, 1.5708F, 0.0000F));
		PartDefinition shell_b_q114 = shell_b.addOrReplaceChild("shell_b_q114", CubeListBuilder.create().texOffs(50, 345).addBox(-4.5F, -5.0F, -17.5F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.9774F, 1.5708F, 0.0000F));
		PartDefinition shell_b_q115 = shell_b.addOrReplaceChild("shell_b_q115", CubeListBuilder.create().texOffs(418, 358).addBox(-7.5F, 0.0F, -19.5F, 15.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.0000F, 1.5708F, 0.0000F));
		PartDefinition shell_b_q116 = shell_b.addOrReplaceChild("shell_b_q116", CubeListBuilder.create().texOffs(456, 358).addBox(-1.5F, 0.5F, -22.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.0000F, 1.9635F, 0.0000F));
		PartDefinition shell_b_q117 = shell_b.addOrReplaceChild("shell_b_q117", CubeListBuilder.create().texOffs(340, 329).addBox(-6.5F, -5.5F, -17.5F, 13.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.4189F, 2.3562F, 0.0000F));
		PartDefinition shell_b_q118 = shell_b.addOrReplaceChild("shell_b_q118", CubeListBuilder.create().texOffs(74, 345).addBox(-4.5F, -5.0F, -17.5F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.9774F, 2.3562F, 0.0000F));
		PartDefinition shell_b_q119 = shell_b.addOrReplaceChild("shell_b_q119", CubeListBuilder.create().texOffs(418, 358).addBox(-7.5F, 0.0F, -19.5F, 15.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.0000F, 2.3562F, 0.0000F));
		PartDefinition shell_b_q120 = shell_b.addOrReplaceChild("shell_b_q120", CubeListBuilder.create().texOffs(340, 329).addBox(-6.5F, -5.5F, -17.5F, 13.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.4189F, 3.1416F, 0.0000F));
		PartDefinition shell_b_q121 = shell_b.addOrReplaceChild("shell_b_q121", CubeListBuilder.create().texOffs(74, 345).addBox(-4.5F, -5.0F, -17.5F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.9774F, 3.1416F, 0.0000F));
		PartDefinition shell_b_q122 = shell_b.addOrReplaceChild("shell_b_q122", CubeListBuilder.create().texOffs(418, 358).addBox(-7.5F, 0.0F, -19.5F, 15.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.0000F, 3.1416F, 0.0000F));
		PartDefinition shell_b_q123 = shell_b.addOrReplaceChild("shell_b_q123", CubeListBuilder.create().texOffs(456, 358).addBox(-1.5F, 0.5F, -22.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.0000F, 3.5343F, 0.0000F));
		PartDefinition shell_b_q124 = shell_b.addOrReplaceChild("shell_b_q124", CubeListBuilder.create().texOffs(372, 329).addBox(-6.5F, -5.5F, -17.5F, 13.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.4189F, 3.9270F, 0.0000F));
		PartDefinition shell_b_q125 = shell_b.addOrReplaceChild("shell_b_q125", CubeListBuilder.create().texOffs(26, 345).addBox(-4.5F, -5.0F, -17.5F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.9774F, 3.9270F, 0.0000F));
		PartDefinition shell_b_q126 = shell_b.addOrReplaceChild("shell_b_q126", CubeListBuilder.create().texOffs(418, 358).addBox(-7.5F, 0.0F, -19.5F, 15.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.0000F, 3.9270F, 0.0000F));
		PartDefinition shell_b_q127 = shell_b.addOrReplaceChild("shell_b_q127", CubeListBuilder.create().texOffs(372, 329).addBox(-6.5F, -5.5F, -17.5F, 13.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.4189F, 4.7124F, 0.0000F));
		PartDefinition shell_b_q128 = shell_b.addOrReplaceChild("shell_b_q128", CubeListBuilder.create().texOffs(26, 345).addBox(-4.5F, -5.0F, -17.5F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.9774F, 4.7124F, 0.0000F));
		PartDefinition shell_b_q129 = shell_b.addOrReplaceChild("shell_b_q129", CubeListBuilder.create().texOffs(418, 358).addBox(-7.5F, 0.0F, -19.5F, 15.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.0000F, 4.7124F, 0.0000F));
		PartDefinition shell_b_q130 = shell_b.addOrReplaceChild("shell_b_q130", CubeListBuilder.create().texOffs(456, 358).addBox(-1.5F, 0.5F, -22.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.0000F, 5.1051F, 0.0000F));
		PartDefinition shell_b_q131 = shell_b.addOrReplaceChild("shell_b_q131", CubeListBuilder.create().texOffs(308, 329).addBox(-6.5F, -5.5F, -17.5F, 13.0F, 11.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.4189F, 5.4978F, 0.0000F));
		PartDefinition shell_b_q132 = shell_b.addOrReplaceChild("shell_b_q132", CubeListBuilder.create().texOffs(50, 345).addBox(-4.5F, -5.0F, -17.5F, 9.0F, 10.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.9774F, 5.4978F, 0.0000F));
		PartDefinition shell_b_q133 = shell_b.addOrReplaceChild("shell_b_q133", CubeListBuilder.create().texOffs(418, 358).addBox(-7.5F, 0.0F, -19.5F, 15.0F, 3.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, 0.0000F, 5.4978F, 0.0000F));
		PartDefinition driver_c = shell_b.addOrReplaceChild("driver_c",
				CubeListBuilder.create().texOffs(212, 369).addBox(-1.5F, -1.5F, 56.0F, 3.0F, 3.0F, 1.0F, new CubeDeformation(0.0F)).texOffs(160, 369).addBox(-1.5F, -1.5F, 44.0F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(170, 369)
						.addBox(-1.0F, -1.0F, 42.0F, 2.0F, 2.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(424, 220).addBox(-0.5F, -0.5F, 19.0F, 1.0F, 1.0F, 23.0F, new CubeDeformation(0.0F)).texOffs(492, 358)
						.addBox(-1.5F, -0.5F, 14.0F, 3.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(0, 369).addBox(-2.0F, -0.5F, 10.0F, 4.0F, 1.0F, 5.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -15.0F, -0.1571F, 2.4784F, 0.0000F));
		PartDefinition driver_c_q134 = driver_c.addOrReplaceChild("driver_c_q134", CubeListBuilder.create().texOffs(404, 329).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 11.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 45.0F));
		PartDefinition driver_c_q135 = driver_c.addOrReplaceChild("driver_c_q135", CubeListBuilder.create().texOffs(404, 329).addBox(-1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 11.0F, new CubeDeformation(0.02F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 45.0F, 0.0000F, 0.0000F, 0.7854F));
		PartDefinition head_q136 = head.addOrReplaceChild("head_q136", CubeListBuilder.create().texOffs(202, 358).addBox(-4.0F, -2.0F, -1.5F, 5.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0F, -6.0F, -6.0F, 0.0000F, 0.4887F, 0.0000F));
		PartDefinition head_q137 = head.addOrReplaceChild("head_q137", CubeListBuilder.create().texOffs(94, 329).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 9.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-8.0F, -13.0F, 2.0F, 0.0000F, 0.0000F, 2.1294F));
		PartDefinition head_q138 = head.addOrReplaceChild("head_q138", CubeListBuilder.create().texOffs(192, 311).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 11.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-16.0F, -18.0F, 2.0F, -0.2751F, 0.0000F, 2.4228F));
		PartDefinition head_q139 = head.addOrReplaceChild("head_q139", CubeListBuilder.create().texOffs(286, 329).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-23.0F, -26.0F, -1.0F, -0.4558F, 0.0000F, 2.9442F));
		PartDefinition head_q140 = head.addOrReplaceChild("head_q140", CubeListBuilder.create().texOffs(294, 345).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-25.0F, -36.0F, -6.0F, -0.6122F, 0.0000F, -2.7828F));
		PartDefinition head_q141 = head.addOrReplaceChild("head_q141", CubeListBuilder.create().texOffs(302, 345).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-8.0F, -8.0F, 5.0F, 0.4049F, 0.0000F, 1.5708F));
		PartDefinition head_q142 = head.addOrReplaceChild("head_q142", CubeListBuilder.create().texOffs(76, 358).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-15.0F, -8.0F, 8.0F, 0.0000F, 0.0000F, 2.3562F));
		PartDefinition head_q143 = head.addOrReplaceChild("head_q143", CubeListBuilder.create().texOffs(196, 345).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-9.0F, -4.0F, -1.0F, -0.7529F, 0.0000F, 0.8961F));
		PartDefinition head_q144 = head.addOrReplaceChild("head_q144", CubeListBuilder.create().texOffs(218, 358).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-14.0F, 0.0F, -7.0F, -1.0857F, 0.0000F, -0.3218F));
		PartDefinition head_q145 = head.addOrReplaceChild("head_q145", CubeListBuilder.create().texOffs(202, 358).addBox(-1.0F, -2.0F, -1.5F, 5.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0F, -6.0F, -6.0F, 0.0000F, -0.4887F, 0.0000F));
		PartDefinition head_q146 = head.addOrReplaceChild("head_q146", CubeListBuilder.create().texOffs(94, 329).addBox(-3.5F, 0.0F, -3.5F, 7.0F, 9.0F, 7.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(8.0F, -13.0F, 2.0F, 0.0000F, 0.0000F, -2.1294F));
		PartDefinition head_q147 = head.addOrReplaceChild("head_q147", CubeListBuilder.create().texOffs(192, 311).addBox(-3.0F, 0.0F, -3.0F, 6.0F, 11.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(16.0F, -18.0F, 2.0F, -0.2751F, 0.0000F, -2.4228F));
		PartDefinition head_q148 = head.addOrReplaceChild("head_q148", CubeListBuilder.create().texOffs(286, 329).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 11.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(23.0F, -26.0F, -1.0F, -0.4558F, 0.0000F, -2.9442F));
		PartDefinition head_q149 = head.addOrReplaceChild("head_q149", CubeListBuilder.create().texOffs(294, 345).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(25.0F, -36.0F, -6.0F, -0.6122F, 0.0000F, 2.7828F));
		PartDefinition head_q150 = head.addOrReplaceChild("head_q150", CubeListBuilder.create().texOffs(302, 345).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(8.0F, -8.0F, 5.0F, 0.4049F, 0.0000F, -1.5708F));
		PartDefinition head_q151 = head.addOrReplaceChild("head_q151", CubeListBuilder.create().texOffs(76, 358).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 7.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(15.0F, -8.0F, 8.0F, 0.0000F, 0.0000F, -2.3562F));
		PartDefinition head_q152 = head.addOrReplaceChild("head_q152", CubeListBuilder.create().texOffs(196, 345).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 9.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(9.0F, -4.0F, -1.0F, -0.7529F, 0.0000F, -0.8961F));
		PartDefinition head_q153 = head.addOrReplaceChild("head_q153", CubeListBuilder.create().texOffs(218, 358).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(14.0F, 0.0F, -7.0F, -1.0857F, 0.0000F, 0.3218F));
		PartDefinition head_q154 = head.addOrReplaceChild("head_q154", CubeListBuilder.create().texOffs(218, 358).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.0F, -16.0F, -3.0F, 0.2793F, 0.0000F, -0.2094F));
		PartDefinition head_q155 = head.addOrReplaceChild("head_q155", CubeListBuilder.create().texOffs(212, 345).addBox(-1.0F, -11.0F, -1.0F, 2.0F, 11.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -16.0F, -3.0F, 0.2793F, 0.0000F, 0.0000F));
		PartDefinition head_q156 = head.addOrReplaceChild("head_q156", CubeListBuilder.create().texOffs(218, 358).addBox(-1.0F, -7.0F, -1.0F, 2.0F, 7.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.0F, -16.0F, -3.0F, 0.2793F, 0.0000F, 0.2094F));
		PartDefinition chest_q157 = chest.addOrReplaceChild("chest_q157", CubeListBuilder.create().texOffs(88, 291).addBox(-8.0F, -15.0F, -1.0F, 16.0F, 18.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-15.0F, -42.0F, 10.0F, -0.2793F, 0.4189F, -0.2443F));
		PartDefinition chest_q158 = chest.addOrReplaceChild("chest_q158", CubeListBuilder.create().texOffs(88, 291).addBox(-8.0F, -15.0F, -1.0F, 16.0F, 18.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -42.0F, 10.0F, -0.2793F, 0.0000F, 0.0000F));
		PartDefinition chest_q159 = chest.addOrReplaceChild("chest_q159", CubeListBuilder.create().texOffs(88, 291).addBox(-8.0F, -15.0F, -1.0F, 16.0F, 18.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(15.0F, -42.0F, 10.0F, -0.2793F, -0.4189F, 0.2443F));
		PartDefinition halo = chest.addOrReplaceChild("halo", CubeListBuilder.create(), PartPose.offset(0.0F, -48.0F, 22.0F));
		PartDefinition brick_0 = halo.addOrReplaceChild("brick_0", CubeListBuilder.create().texOffs(318, 345).addBox(-5.0F, -34.0F, -3.0F, 10.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, 0.0F));
		PartDefinition brick_1 = halo.addOrReplaceChild("brick_1", CubeListBuilder.create().texOffs(350, 345).addBox(-5.0F, -34.0F, -3.0F, 10.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 0.5236F));
		PartDefinition brick_2 = halo.addOrReplaceChild("brick_2", CubeListBuilder.create().texOffs(382, 345).addBox(-5.0F, -34.0F, -3.0F, 10.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 1.0472F));
		PartDefinition brick_3 = halo.addOrReplaceChild("brick_3", CubeListBuilder.create().texOffs(382, 345).addBox(-5.0F, -34.0F, -3.0F, 10.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 1.5708F));
		PartDefinition brick_4 = halo.addOrReplaceChild("brick_4", CubeListBuilder.create().texOffs(318, 345).addBox(-5.0F, -34.0F, -3.0F, 10.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 2.0944F));
		PartDefinition brick_5 = halo.addOrReplaceChild("brick_5", CubeListBuilder.create().texOffs(350, 345).addBox(-5.0F, -34.0F, -3.0F, 10.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 2.6180F));
		PartDefinition brick_6 = halo.addOrReplaceChild("brick_6", CubeListBuilder.create().texOffs(382, 345).addBox(-5.0F, -34.0F, -3.0F, 10.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 3.1416F));
		PartDefinition brick_7 = halo.addOrReplaceChild("brick_7", CubeListBuilder.create().texOffs(318, 345).addBox(-5.0F, -34.0F, -3.0F, 10.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 3.6652F));
		PartDefinition brick_8 = halo.addOrReplaceChild("brick_8", CubeListBuilder.create().texOffs(350, 345).addBox(-5.0F, -34.0F, -3.0F, 10.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 4.1888F));
		PartDefinition brick_9 = halo.addOrReplaceChild("brick_9", CubeListBuilder.create().texOffs(382, 345).addBox(-5.0F, -34.0F, -3.0F, 10.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 4.7124F));
		PartDefinition brick_10 = halo.addOrReplaceChild("brick_10", CubeListBuilder.create().texOffs(318, 345).addBox(-5.0F, -34.0F, -3.0F, 10.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 5.2360F));
		PartDefinition brick_11 = halo.addOrReplaceChild("brick_11", CubeListBuilder.create().texOffs(350, 345).addBox(-5.0F, -34.0F, -3.0F, 10.0F, 6.0F, 6.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 5.7596F));
		PartDefinition halo_q160 = halo.addOrReplaceChild("halo_q160", CubeListBuilder.create().texOffs(248, 369).addBox(-6.0F, -27.0F, -1.0F, 12.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 0.2618F));
		PartDefinition halo_q161 = halo.addOrReplaceChild("halo_q161", CubeListBuilder.create().texOffs(248, 369).addBox(-6.0F, -27.0F, -1.0F, 12.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 0.7854F));
		PartDefinition halo_q162 = halo.addOrReplaceChild("halo_q162", CubeListBuilder.create().texOffs(248, 369).addBox(-6.0F, -27.0F, -1.0F, 12.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 1.3090F));
		PartDefinition halo_q163 = halo.addOrReplaceChild("halo_q163", CubeListBuilder.create().texOffs(248, 369).addBox(-6.0F, -27.0F, -1.0F, 12.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 1.8326F));
		PartDefinition halo_q164 = halo.addOrReplaceChild("halo_q164", CubeListBuilder.create().texOffs(248, 369).addBox(-6.0F, -27.0F, -1.0F, 12.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 2.3562F));
		PartDefinition halo_q165 = halo.addOrReplaceChild("halo_q165", CubeListBuilder.create().texOffs(248, 369).addBox(-6.0F, -27.0F, -1.0F, 12.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 2.8798F));
		PartDefinition halo_q166 = halo.addOrReplaceChild("halo_q166", CubeListBuilder.create().texOffs(248, 369).addBox(-6.0F, -27.0F, -1.0F, 12.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 3.4034F));
		PartDefinition halo_q167 = halo.addOrReplaceChild("halo_q167", CubeListBuilder.create().texOffs(248, 369).addBox(-6.0F, -27.0F, -1.0F, 12.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 3.9270F));
		PartDefinition halo_q168 = halo.addOrReplaceChild("halo_q168", CubeListBuilder.create().texOffs(248, 369).addBox(-6.0F, -27.0F, -1.0F, 12.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 4.4506F));
		PartDefinition halo_q169 = halo.addOrReplaceChild("halo_q169", CubeListBuilder.create().texOffs(248, 369).addBox(-6.0F, -27.0F, -1.0F, 12.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 4.9742F));
		PartDefinition halo_q170 = halo.addOrReplaceChild("halo_q170", CubeListBuilder.create().texOffs(248, 369).addBox(-6.0F, -27.0F, -1.0F, 12.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 5.4978F));
		PartDefinition halo_q171 = halo.addOrReplaceChild("halo_q171", CubeListBuilder.create().texOffs(248, 369).addBox(-6.0F, -27.0F, -1.0F, 12.0F, 2.0F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0000F, 0.0000F, 6.0214F));
		PartDefinition rod_r1 = chest.addOrReplaceChild("rod_r1",
				CubeListBuilder.create().texOffs(472, 0).addBox(-1.5F, -36.0F, -1.0F, 3.0F, 40.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(500, 311).addBox(-1.0F, -48.0F, -0.5F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.1F)).texOffs(96, 369)
						.addBox(-2.0F, -37.0F, -1.5F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(390, 358).addBox(-2.0F, 2.0F, -1.5F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(468, 358)
						.addBox(-1.5F, -51.0F, -1.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-4.0F, -38.0F, 18.0F));
		PartDefinition feather_r1 = rod_r1.addOrReplaceChild("feather_r1", CubeListBuilder.create().texOffs(264, 0).addBox(-4.0F, -54.0F, -0.5F, 8.0F, 54.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -20.0F, 0.5F));
		PartDefinition rod_r2 = chest.addOrReplaceChild("rod_r2",
				CubeListBuilder.create().texOffs(342, 0).addBox(-1.5F, -41.0F, -1.0F, 3.0F, 45.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(500, 311).addBox(-1.0F, -53.0F, -0.5F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.1F)).texOffs(96, 369)
						.addBox(-2.0F, -42.0F, -1.5F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(390, 358).addBox(-2.0F, 2.0F, -1.5F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(468, 358)
						.addBox(-1.5F, -56.0F, -1.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-8.2F, -34.0F, 18.0F));
		PartDefinition feather_r2 = rod_r2.addOrReplaceChild("feather_r2", CubeListBuilder.create().texOffs(36, 0).addBox(-4.0F, -70.0F, -0.5F, 8.0F, 70.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -20.0F, 0.5F));
		PartDefinition rod_r3 = chest.addOrReplaceChild("rod_r3",
				CubeListBuilder.create().texOffs(282, 0).addBox(-1.5F, -44.0F, -1.0F, 3.0F, 48.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(500, 311).addBox(-1.0F, -56.0F, -0.5F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.1F)).texOffs(96, 369)
						.addBox(-2.0F, -45.0F, -1.5F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(390, 358).addBox(-2.0F, 2.0F, -1.5F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(468, 358)
						.addBox(-1.5F, -59.0F, -1.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-12.4F, -30.0F, 18.0F));
		PartDefinition feather_r3 = rod_r3.addOrReplaceChild("feather_r3", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -82.0F, -0.5F, 8.0F, 82.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -20.0F, 0.5F));
		PartDefinition rod_r4 = chest.addOrReplaceChild("rod_r4",
				CubeListBuilder.create().texOffs(354, 0).addBox(-1.5F, -40.0F, -1.0F, 3.0F, 44.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(500, 311).addBox(-1.0F, -52.0F, -0.5F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.1F)).texOffs(96, 369)
						.addBox(-2.0F, -41.0F, -1.5F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(390, 358).addBox(-2.0F, 2.0F, -1.5F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(468, 358)
						.addBox(-1.5F, -55.0F, -1.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-16.6F, -26.0F, 18.0F));
		PartDefinition feather_r4 = rod_r4.addOrReplaceChild("feather_r4", CubeListBuilder.create().texOffs(18, 0).addBox(-4.0F, -74.0F, -0.5F, 8.0F, 74.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -20.0F, 0.5F));
		PartDefinition rod_r5 = chest.addOrReplaceChild("rod_r5",
				CubeListBuilder.create().texOffs(484, 0).addBox(-1.5F, -32.0F, -1.0F, 3.0F, 36.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(500, 311).addBox(-1.0F, -44.0F, -0.5F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.1F)).texOffs(96, 369)
						.addBox(-2.0F, -33.0F, -1.5F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(390, 358).addBox(-2.0F, 2.0F, -1.5F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(468, 358)
						.addBox(-1.5F, -47.0F, -1.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-20.8F, -22.0F, 18.0F));
		PartDefinition feather_r5 = rod_r5.addOrReplaceChild("feather_r5", CubeListBuilder.create().texOffs(170, 0).addBox(-4.0F, -56.0F, -0.5F, 8.0F, 56.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -20.0F, 0.5F));
		PartDefinition rod_l1 = chest.addOrReplaceChild("rod_l1",
				CubeListBuilder.create().texOffs(472, 0).addBox(-1.5F, -36.0F, -1.0F, 3.0F, 40.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(500, 311).addBox(-1.0F, -48.0F, -0.5F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.1F)).texOffs(96, 369)
						.addBox(-2.0F, -37.0F, -1.5F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(390, 358).addBox(-2.0F, 2.0F, -1.5F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(468, 358)
						.addBox(-1.5F, -51.0F, -1.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(4.0F, -38.0F, 18.0F));
		PartDefinition feather_l1 = rod_l1.addOrReplaceChild("feather_l1", CubeListBuilder.create().texOffs(264, 0).addBox(-4.0F, -54.0F, -0.5F, 8.0F, 54.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -20.0F, 0.5F));
		PartDefinition rod_l2 = chest.addOrReplaceChild("rod_l2",
				CubeListBuilder.create().texOffs(342, 0).addBox(-1.5F, -41.0F, -1.0F, 3.0F, 45.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(500, 311).addBox(-1.0F, -53.0F, -0.5F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.1F)).texOffs(96, 369)
						.addBox(-2.0F, -42.0F, -1.5F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(390, 358).addBox(-2.0F, 2.0F, -1.5F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(468, 358)
						.addBox(-1.5F, -56.0F, -1.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(8.2F, -34.0F, 18.0F));
		PartDefinition feather_l2 = rod_l2.addOrReplaceChild("feather_l2", CubeListBuilder.create().texOffs(36, 0).addBox(-4.0F, -70.0F, -0.5F, 8.0F, 70.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -20.0F, 0.5F));
		PartDefinition rod_l3 = chest.addOrReplaceChild("rod_l3",
				CubeListBuilder.create().texOffs(282, 0).addBox(-1.5F, -44.0F, -1.0F, 3.0F, 48.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(500, 311).addBox(-1.0F, -56.0F, -0.5F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.1F)).texOffs(96, 369)
						.addBox(-2.0F, -45.0F, -1.5F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(390, 358).addBox(-2.0F, 2.0F, -1.5F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(468, 358)
						.addBox(-1.5F, -59.0F, -1.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(12.4F, -30.0F, 18.0F));
		PartDefinition feather_l3 = rod_l3.addOrReplaceChild("feather_l3", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -82.0F, -0.5F, 8.0F, 82.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -20.0F, 0.5F));
		PartDefinition rod_l4 = chest.addOrReplaceChild("rod_l4",
				CubeListBuilder.create().texOffs(354, 0).addBox(-1.5F, -40.0F, -1.0F, 3.0F, 44.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(500, 311).addBox(-1.0F, -52.0F, -0.5F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.1F)).texOffs(96, 369)
						.addBox(-2.0F, -41.0F, -1.5F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(390, 358).addBox(-2.0F, 2.0F, -1.5F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(468, 358)
						.addBox(-1.5F, -55.0F, -1.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(16.6F, -26.0F, 18.0F));
		PartDefinition feather_l4 = rod_l4.addOrReplaceChild("feather_l4", CubeListBuilder.create().texOffs(18, 0).addBox(-4.0F, -74.0F, -0.5F, 8.0F, 74.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -20.0F, 0.5F));
		PartDefinition rod_l5 = chest.addOrReplaceChild("rod_l5",
				CubeListBuilder.create().texOffs(484, 0).addBox(-1.5F, -32.0F, -1.0F, 3.0F, 36.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(500, 311).addBox(-1.0F, -44.0F, -0.5F, 2.0F, 13.0F, 2.0F, new CubeDeformation(0.1F)).texOffs(96, 369)
						.addBox(-2.0F, -33.0F, -1.5F, 4.0F, 2.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(390, 358).addBox(-2.0F, 2.0F, -1.5F, 4.0F, 4.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(468, 358)
						.addBox(-1.5F, -47.0F, -1.0F, 3.0F, 4.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(20.8F, -22.0F, 18.0F));
		PartDefinition feather_l5 = rod_l5.addOrReplaceChild("feather_l5", CubeListBuilder.create().texOffs(170, 0).addBox(-4.0F, -56.0F, -0.5F, 8.0F, 56.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, -20.0F, 0.5F));
		PartDefinition arm_r = chest.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(154, 83).addBox(-9.0F, 0.0F, -7.0F, 11.0F, 28.0F, 13.0F, new CubeDeformation(0.0F)).texOffs(464, 83)
				.addBox(-11.0F, 4.0F, -8.0F, 8.0F, 18.0F, 15.0F, new CubeDeformation(0.0F)).texOffs(124, 291).addBox(-10.0F, 21.0F, -9.0F, 13.0F, 3.0F, 17.0F, new CubeDeformation(0.0F)), PartPose.offset(-34.0F, -34.0F, 2.0F));
		PartDefinition forearm_r = arm_r.addOrReplaceChild("forearm_r",
				CubeListBuilder.create().texOffs(202, 245).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 10.0F, 13.0F, new CubeDeformation(0.0F)).texOffs(202, 83).addBox(-7.0F, 4.0F, -9.0F, 13.0F, 26.0F, 15.0F, new CubeDeformation(0.0F)).texOffs(418, 0)
						.addBox(-10.0F, 1.0F, -11.0F, 8.0F, 27.0F, 19.0F, new CubeDeformation(0.0F)).texOffs(252, 245).addBox(-9.0F, 10.0F, -13.0F, 17.0F, 17.0F, 6.0F, new CubeDeformation(0.1F)).texOffs(184, 291)
						.addBox(-8.0F, 12.0F, 4.0F, 15.0F, 15.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(206, 161).addBox(-12.0F, 7.0F, -8.0F, 3.0F, 17.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(160, 192)
						.addBox(-10.0F, 25.0F, -14.0F, 19.0F, 4.0F, 23.0F, new CubeDeformation(0.0F)).texOffs(48, 245).addBox(-11.0F, 1.0F, -12.0F, 18.0F, 3.0F, 21.0F, new CubeDeformation(0.0F)).texOffs(0, 358)
						.addBox(-6.0F, 14.0F, -14.0F, 11.0F, 9.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-4.0F, 28.0F, 0.0F));
		PartDefinition hand_r = forearm_r.addOrReplaceChild("hand_r",
				CubeListBuilder.create().texOffs(244, 192).addBox(-8.0F, -2.0F, -8.0F, 15.0F, 13.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(448, 161).addBox(-10.0F, -1.0F, -9.0F, 6.0F, 12.0F, 16.0F, new CubeDeformation(0.1F)),
				PartPose.offset(-1.0F, 30.0F, -2.0F));
		PartDefinition pauldron_r = arm_r.addOrReplaceChild("pauldron_r", CubeListBuilder.create(), PartPose.offset(2.0F, -6.0F, 0.0F));
		PartDefinition pauldron_r_q172 = pauldron_r.addOrReplaceChild("pauldron_r_q172", CubeListBuilder.create().texOffs(74, 127).addBox(-17.0F, -9.0F, -12.0F, 24.0F, 9.0F, 24.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0000F, 0.0000F, -0.0698F));
		PartDefinition pauldron_r_q173 = pauldron_r.addOrReplaceChild("pauldron_r_q173", CubeListBuilder.create().texOffs(344, 161).addBox(-18.0F, -1.0F, -13.0F, 26.0F, 2.0F, 26.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0000F, 0.0000F, -0.0698F));
		PartDefinition pauldron_r_q174 = pauldron_r.addOrReplaceChild("pauldron_r_q174", CubeListBuilder.create().texOffs(372, 83).addBox(-22.0F, -1.0F, -14.0F, 18.0F, 9.0F, 28.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0000F, 0.0000F, -0.2793F));
		PartDefinition pauldron_r_q175 = pauldron_r.addOrReplaceChild("pauldron_r_q175", CubeListBuilder.create().texOffs(288, 127).addBox(-23.0F, 7.0F, -15.0F, 20.0F, 2.0F, 30.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0000F, 0.0000F, -0.2793F));
		PartDefinition pauldron_r_q176 = pauldron_r.addOrReplaceChild("pauldron_r_q176", CubeListBuilder.create().texOffs(0, 127).addBox(-24.0F, 7.0F, -12.0F, 13.0F, 10.0F, 24.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0000F, 0.0000F, -0.5236F));
		PartDefinition pauldron_r_q177 = pauldron_r.addOrReplaceChild("pauldron_r_q177", CubeListBuilder.create().texOffs(0, 192).addBox(-25.0F, 16.0F, -13.0F, 14.0F, 2.0F, 26.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0000F, 0.0000F, -0.5236F));
		PartDefinition pauldron_r_q178 = pauldron_r.addOrReplaceChild("pauldron_r_q178", CubeListBuilder.create().texOffs(268, 311).addBox(-13.0F, -11.0F, -7.0F, 12.0F, 3.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0000F, 0.0000F, -0.0698F));
		PartDefinition pauldron_r_q179 = pauldron_r.addOrReplaceChild("pauldron_r_q179", CubeListBuilder.create().texOffs(432, 329).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-8.0F, -8.0F, -8.0F, 0.0000F, 0.0000F, -0.1745F));
		PartDefinition pauldron_r_q180 = pauldron_r.addOrReplaceChild("pauldron_r_q180", CubeListBuilder.create().texOffs(492, 161).addBox(-2.0F, -20.0F, -2.0F, 4.0F, 20.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-11.0F, -8.0F, 0.0F, 0.0000F, 0.0000F, -0.3142F));
		PartDefinition pauldron_r_q181 = pauldron_r.addOrReplaceChild("pauldron_r_q181", CubeListBuilder.create().texOffs(432, 329).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-8.0F, -8.0F, 8.0F, 0.0000F, 0.0000F, -0.1745F));
		PartDefinition pauldron_r_q182 = pauldron_r.addOrReplaceChild("pauldron_r_q182", CubeListBuilder.create().texOffs(496, 291).addBox(-2.0F, -13.0F, -2.0F, 4.0F, 13.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-19.0F, -8.0F, 0.0F, 0.0000F, 0.0000F, -0.6981F));
		PartDefinition pchain_r = pauldron_r.addOrReplaceChild("pchain_r",
				CubeListBuilder.create().texOffs(448, 329).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(88, 358).addBox(-2.0F, 11.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offset(-17.0F, 5.0F, -1.0F));
		PartDefinition arm_r_q183 = arm_r.addOrReplaceChild("arm_r_q183", CubeListBuilder.create().texOffs(302, 192).addBox(-2.5F, -7.0F, -6.0F, 5.0F, 14.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(-1.0F, 1.0F, 0.0F));
		PartDefinition arm_r_q184 = arm_r.addOrReplaceChild("arm_r_q184", CubeListBuilder.create().texOffs(302, 192).addBox(-2.5F, -7.0F, -6.0F, 5.0F, 14.0F, 12.0F, new CubeDeformation(0.03F)),
				PartPose.offsetAndRotation(-1.0F, 1.0F, 0.0F, 0.0000F, 0.7854F, 0.0000F));
		PartDefinition arm_r_q185 = arm_r.addOrReplaceChild("arm_r_q185", CubeListBuilder.create().texOffs(302, 192).addBox(-2.5F, -7.0F, -6.0F, 5.0F, 14.0F, 12.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(-1.0F, 1.0F, 0.0F, 0.0000F, 1.5708F, 0.0000F));
		PartDefinition arm_r_q186 = arm_r.addOrReplaceChild("arm_r_q186", CubeListBuilder.create().texOffs(302, 192).addBox(-2.5F, -7.0F, -6.0F, 5.0F, 14.0F, 12.0F, new CubeDeformation(0.09F)),
				PartPose.offsetAndRotation(-1.0F, 1.0F, 0.0F, 0.0000F, 2.3562F, 0.0000F));
		PartDefinition arm_r_q187 = arm_r.addOrReplaceChild("arm_r_q187", CubeListBuilder.create().texOffs(496, 127).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 22.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.0F, 4.0F, -7.0F, 0.0000F, 0.0000F, 0.1355F));
		PartDefinition forearm_r_q188 = forearm_r.addOrReplaceChild("forearm_r_q188", CubeListBuilder.create().texOffs(492, 161).addBox(-2.0F, -20.0F, -2.0F, 4.0F, 20.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.0F, 4.0F, 5.0F, -0.5236F, 0.0000F, -0.1745F));
		PartDefinition forearm_r_q189 = forearm_r.addOrReplaceChild("forearm_r_q189", CubeListBuilder.create().texOffs(480, 291).addBox(-2.0F, -14.0F, -2.0F, 4.0F, 14.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.0F, 12.0F, 5.0F, -0.9076F, 0.0000F, -0.1745F));
		PartDefinition forearm_r_q190 = forearm_r.addOrReplaceChild("forearm_r_q190", CubeListBuilder.create().texOffs(366, 0).addBox(-2.0F, -2.0F, -11.0F, 4.0F, 25.0F, 22.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-9.0F, 6.0F, -2.0F, 0.0000F, 0.0000F, -0.1571F));
		PartDefinition forearm_r_q191 = forearm_r.addOrReplaceChild("forearm_r_q191", CubeListBuilder.create().texOffs(336, 192).addBox(-3.0F, 22.0F, -12.0F, 5.0F, 2.0F, 24.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-9.0F, 6.0F, -2.0F, 0.0000F, 0.0000F, -0.1571F));
		PartDefinition fingers_r = hand_r.addOrReplaceChild("fingers_r",
				CubeListBuilder.create().texOffs(26, 358).addBox(-6.0F, -1.0F, -7.5F, 8.0F, 8.0F, 3.0F, new CubeDeformation(0.1F)).texOffs(406, 358).addBox(-7.5F, 1.0F, -7.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.15F)).texOffs(26, 358)
						.addBox(-6.0F, -1.0F, -3.5F, 8.0F, 8.0F, 3.0F, new CubeDeformation(0.1F)).texOffs(406, 358).addBox(-7.5F, 1.0F, -3.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.15F)).texOffs(26, 358)
						.addBox(-6.0F, -1.0F, 0.5F, 8.0F, 8.0F, 3.0F, new CubeDeformation(0.1F)).texOffs(406, 358).addBox(-7.5F, 1.0F, 0.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.15F)).texOffs(26, 358)
						.addBox(-6.0F, -1.0F, 4.5F, 8.0F, 8.0F, 3.0F, new CubeDeformation(0.1F)).texOffs(406, 358).addBox(-7.5F, 1.0F, 4.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.15F)),
				PartPose.offset(-1.0F, 11.0F, -1.0F));
		PartDefinition ftips_r = fingers_r.addOrReplaceChild("ftips_r",
				CubeListBuilder.create().texOffs(282, 358).addBox(-5.0F, 0.0F, -7.5F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(480, 358).addBox(-4.0F, 5.0F, -7.0F, 4.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(282, 358)
						.addBox(-5.0F, 0.0F, -3.5F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(480, 358).addBox(-4.0F, 5.0F, -3.0F, 4.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(282, 358)
						.addBox(-5.0F, 0.0F, 0.5F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(480, 358).addBox(-4.0F, 5.0F, 1.0F, 4.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(282, 358)
						.addBox(-5.0F, 0.0F, 4.5F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(480, 358).addBox(-4.0F, 5.0F, 5.0F, 4.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 7.0F, 0.0F));
		PartDefinition thumb_r = hand_r.addOrReplaceChild("thumb_r",
				CubeListBuilder.create().texOffs(456, 329).addBox(-3.0F, -1.0F, -4.0F, 6.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(300, 358).addBox(-2.0F, 8.0F, -3.5F, 4.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.0F, 4.0F, -7.0F, 0.4189F, 0.0000F, -0.2793F));
		PartDefinition arm_l = chest.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(154, 83).addBox(-2.0F, 0.0F, -7.0F, 11.0F, 28.0F, 13.0F, new CubeDeformation(0.0F)).texOffs(464, 83)
				.addBox(3.0F, 4.0F, -8.0F, 8.0F, 18.0F, 15.0F, new CubeDeformation(0.0F)).texOffs(124, 291).addBox(-3.0F, 21.0F, -9.0F, 13.0F, 3.0F, 17.0F, new CubeDeformation(0.0F)), PartPose.offset(34.0F, -34.0F, 2.0F));
		PartDefinition forearm_l = arm_l.addOrReplaceChild("forearm_l",
				CubeListBuilder.create().texOffs(202, 245).addBox(-6.0F, -4.0F, -7.0F, 12.0F, 10.0F, 13.0F, new CubeDeformation(0.0F)).texOffs(202, 83).addBox(-6.0F, 4.0F, -9.0F, 13.0F, 26.0F, 15.0F, new CubeDeformation(0.0F)).texOffs(418, 0)
						.addBox(2.0F, 1.0F, -11.0F, 8.0F, 27.0F, 19.0F, new CubeDeformation(0.0F)).texOffs(252, 245).addBox(-8.0F, 10.0F, -13.0F, 17.0F, 17.0F, 6.0F, new CubeDeformation(0.1F)).texOffs(184, 291)
						.addBox(-7.0F, 12.0F, 4.0F, 15.0F, 15.0F, 5.0F, new CubeDeformation(0.0F)).texOffs(206, 161).addBox(9.0F, 7.0F, -8.0F, 3.0F, 17.0F, 12.0F, new CubeDeformation(0.0F)).texOffs(160, 192)
						.addBox(-9.0F, 25.0F, -14.0F, 19.0F, 4.0F, 23.0F, new CubeDeformation(0.0F)).texOffs(48, 245).addBox(-7.0F, 1.0F, -12.0F, 18.0F, 3.0F, 21.0F, new CubeDeformation(0.0F)).texOffs(0, 358)
						.addBox(-5.0F, 14.0F, -14.0F, 11.0F, 9.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(4.0F, 28.0F, 0.0F));
		PartDefinition hand_l = forearm_l.addOrReplaceChild("hand_l",
				CubeListBuilder.create().texOffs(244, 192).addBox(-7.0F, -2.0F, -8.0F, 15.0F, 13.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(448, 161).addBox(4.0F, -1.0F, -9.0F, 6.0F, 12.0F, 16.0F, new CubeDeformation(0.1F)),
				PartPose.offset(1.0F, 30.0F, -2.0F));
		PartDefinition pauldron_l = arm_l.addOrReplaceChild("pauldron_l", CubeListBuilder.create(), PartPose.offset(-2.0F, -6.0F, 0.0F));
		PartDefinition pauldron_l_q192 = pauldron_l.addOrReplaceChild("pauldron_l_q192", CubeListBuilder.create().texOffs(74, 127).addBox(-7.0F, -9.0F, -12.0F, 24.0F, 9.0F, 24.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0000F, 0.0000F, 0.0698F));
		PartDefinition pauldron_l_q193 = pauldron_l.addOrReplaceChild("pauldron_l_q193", CubeListBuilder.create().texOffs(344, 161).addBox(-8.0F, -1.0F, -13.0F, 26.0F, 2.0F, 26.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0000F, 0.0000F, 0.0698F));
		PartDefinition pauldron_l_q194 = pauldron_l.addOrReplaceChild("pauldron_l_q194", CubeListBuilder.create().texOffs(372, 83).addBox(4.0F, -1.0F, -14.0F, 18.0F, 9.0F, 28.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0000F, 0.0000F, 0.2793F));
		PartDefinition pauldron_l_q195 = pauldron_l.addOrReplaceChild("pauldron_l_q195", CubeListBuilder.create().texOffs(288, 127).addBox(3.0F, 7.0F, -15.0F, 20.0F, 2.0F, 30.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0000F, 0.0000F, 0.2793F));
		PartDefinition pauldron_l_q196 = pauldron_l.addOrReplaceChild("pauldron_l_q196", CubeListBuilder.create().texOffs(0, 127).addBox(11.0F, 7.0F, -12.0F, 13.0F, 10.0F, 24.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0000F, 0.0000F, 0.5236F));
		PartDefinition pauldron_l_q197 = pauldron_l.addOrReplaceChild("pauldron_l_q197", CubeListBuilder.create().texOffs(0, 192).addBox(11.0F, 16.0F, -13.0F, 14.0F, 2.0F, 26.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0000F, 0.0000F, 0.5236F));
		PartDefinition pauldron_l_q198 = pauldron_l.addOrReplaceChild("pauldron_l_q198", CubeListBuilder.create().texOffs(268, 311).addBox(1.0F, -11.0F, -7.0F, 12.0F, 3.0F, 14.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 0.0F, 0.0000F, 0.0000F, 0.0698F));
		PartDefinition pauldron_l_q199 = pauldron_l.addOrReplaceChild("pauldron_l_q199", CubeListBuilder.create().texOffs(432, 329).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(8.0F, -8.0F, -8.0F, 0.0000F, 0.0000F, 0.1745F));
		PartDefinition pauldron_l_q200 = pauldron_l.addOrReplaceChild("pauldron_l_q200", CubeListBuilder.create().texOffs(492, 161).addBox(-2.0F, -20.0F, -2.0F, 4.0F, 20.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(11.0F, -8.0F, 0.0F, 0.0000F, 0.0000F, 0.3142F));
		PartDefinition pauldron_l_q201 = pauldron_l.addOrReplaceChild("pauldron_l_q201", CubeListBuilder.create().texOffs(432, 329).addBox(-2.0F, -10.0F, -2.0F, 4.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(8.0F, -8.0F, 8.0F, 0.0000F, 0.0000F, 0.1745F));
		PartDefinition pauldron_l_q202 = pauldron_l.addOrReplaceChild("pauldron_l_q202", CubeListBuilder.create().texOffs(496, 291).addBox(-2.0F, -13.0F, -2.0F, 4.0F, 13.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(19.0F, -8.0F, 0.0F, 0.0000F, 0.0000F, 0.6981F));
		PartDefinition pchain_l = pauldron_l.addOrReplaceChild("pchain_l",
				CubeListBuilder.create().texOffs(448, 329).addBox(-1.0F, 0.0F, -1.0F, 2.0F, 12.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(104, 358).addBox(-2.0F, 11.0F, -2.0F, 4.0F, 6.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offset(17.0F, 5.0F, -1.0F));
		PartDefinition arm_l_q203 = arm_l.addOrReplaceChild("arm_l_q203", CubeListBuilder.create().texOffs(302, 192).addBox(-2.5F, -7.0F, -6.0F, 5.0F, 14.0F, 12.0F, new CubeDeformation(0.0F)), PartPose.offset(1.0F, 1.0F, 0.0F));
		PartDefinition arm_l_q204 = arm_l.addOrReplaceChild("arm_l_q204", CubeListBuilder.create().texOffs(302, 192).addBox(-2.5F, -7.0F, -6.0F, 5.0F, 14.0F, 12.0F, new CubeDeformation(0.03F)),
				PartPose.offsetAndRotation(1.0F, 1.0F, 0.0F, 0.0000F, 0.7854F, 0.0000F));
		PartDefinition arm_l_q205 = arm_l.addOrReplaceChild("arm_l_q205", CubeListBuilder.create().texOffs(302, 192).addBox(-2.5F, -7.0F, -6.0F, 5.0F, 14.0F, 12.0F, new CubeDeformation(0.06F)),
				PartPose.offsetAndRotation(1.0F, 1.0F, 0.0F, 0.0000F, 1.5708F, 0.0000F));
		PartDefinition arm_l_q206 = arm_l.addOrReplaceChild("arm_l_q206", CubeListBuilder.create().texOffs(302, 192).addBox(-2.5F, -7.0F, -6.0F, 5.0F, 14.0F, 12.0F, new CubeDeformation(0.09F)),
				PartPose.offsetAndRotation(1.0F, 1.0F, 0.0F, 0.0000F, 2.3562F, 0.0000F));
		PartDefinition arm_l_q207 = arm_l.addOrReplaceChild("arm_l_q207", CubeListBuilder.create().texOffs(496, 127).addBox(-1.5F, 0.0F, -1.5F, 3.0F, 22.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.0F, 4.0F, -7.0F, 0.0000F, 0.0000F, -0.1355F));
		PartDefinition forearm_l_q208 = forearm_l.addOrReplaceChild("forearm_l_q208", CubeListBuilder.create().texOffs(492, 161).addBox(-2.0F, -20.0F, -2.0F, 4.0F, 20.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.0F, 4.0F, 5.0F, -0.5236F, 0.0000F, 0.1745F));
		PartDefinition forearm_l_q209 = forearm_l.addOrReplaceChild("forearm_l_q209", CubeListBuilder.create().texOffs(480, 291).addBox(-2.0F, -14.0F, -2.0F, 4.0F, 14.0F, 4.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.0F, 12.0F, 5.0F, -0.9076F, 0.0000F, 0.1745F));
		PartDefinition forearm_l_q210 = forearm_l.addOrReplaceChild("forearm_l_q210", CubeListBuilder.create().texOffs(366, 0).addBox(-2.0F, -2.0F, -11.0F, 4.0F, 25.0F, 22.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(9.0F, 6.0F, -2.0F, 0.0000F, 0.0000F, 0.1571F));
		PartDefinition forearm_l_q211 = forearm_l.addOrReplaceChild("forearm_l_q211", CubeListBuilder.create().texOffs(336, 192).addBox(-3.0F, 22.0F, -12.0F, 5.0F, 2.0F, 24.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(9.0F, 6.0F, -2.0F, 0.0000F, 0.0000F, 0.1571F));
		PartDefinition fingers_l = hand_l.addOrReplaceChild("fingers_l",
				CubeListBuilder.create().texOffs(26, 358).addBox(-2.0F, -1.0F, -7.5F, 8.0F, 8.0F, 3.0F, new CubeDeformation(0.1F)).texOffs(406, 358).addBox(4.5F, 1.0F, -7.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.15F)).texOffs(26, 358)
						.addBox(-2.0F, -1.0F, -3.5F, 8.0F, 8.0F, 3.0F, new CubeDeformation(0.1F)).texOffs(406, 358).addBox(4.5F, 1.0F, -3.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.15F)).texOffs(26, 358)
						.addBox(-2.0F, -1.0F, 0.5F, 8.0F, 8.0F, 3.0F, new CubeDeformation(0.1F)).texOffs(406, 358).addBox(4.5F, 1.0F, 0.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.15F)).texOffs(26, 358)
						.addBox(-2.0F, -1.0F, 4.5F, 8.0F, 8.0F, 3.0F, new CubeDeformation(0.1F)).texOffs(406, 358).addBox(4.5F, 1.0F, 4.5F, 3.0F, 5.0F, 3.0F, new CubeDeformation(0.15F)),
				PartPose.offset(1.0F, 11.0F, -1.0F));
		PartDefinition ftips_l = fingers_l.addOrReplaceChild("ftips_l",
				CubeListBuilder.create().texOffs(282, 358).addBox(-1.0F, 0.0F, -7.5F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(480, 358).addBox(0.0F, 5.0F, -7.0F, 4.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(282, 358)
						.addBox(-1.0F, 0.0F, -3.5F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(480, 358).addBox(0.0F, 5.0F, -3.0F, 4.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(282, 358)
						.addBox(-1.0F, 0.0F, 0.5F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(480, 358).addBox(0.0F, 5.0F, 1.0F, 4.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(282, 358)
						.addBox(-1.0F, 0.0F, 4.5F, 6.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(480, 358).addBox(0.0F, 5.0F, 5.0F, 4.0F, 5.0F, 2.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 7.0F, 0.0F));
		PartDefinition thumb_l = hand_l.addOrReplaceChild("thumb_l",
				CubeListBuilder.create().texOffs(456, 329).addBox(-3.0F, -1.0F, -4.0F, 6.0F, 10.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(300, 358).addBox(-2.0F, 8.0F, -3.5F, 4.0F, 6.0F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.0F, 4.0F, -7.0F, 0.4189F, 0.0000F, 0.2793F));
		PartDefinition driver = hand_r.addOrReplaceChild("driver",
				CubeListBuilder.create().texOffs(120, 358).addBox(-3.5F, -3.5F, 13.0F, 7.0F, 7.0F, 3.0F, new CubeDeformation(0.0F)).texOffs(414, 345).addBox(-4.0F, -4.0F, -16.0F, 8.0F, 8.0F, 4.0F, new CubeDeformation(0.0F)).texOffs(48, 358)
						.addBox(-2.5F, -2.5F, -21.0F, 5.0F, 5.0F, 6.0F, new CubeDeformation(0.0F)).texOffs(54, 0).addBox(-1.5F, -1.5F, -75.0F, 3.0F, 3.0F, 55.0F, new CubeDeformation(0.0F)).texOffs(122, 329)
						.addBox(-3.5F, -1.5F, -87.0F, 7.0F, 3.0F, 13.0F, new CubeDeformation(0.0F)).texOffs(438, 345).addBox(-4.5F, -0.5F, -97.0F, 9.0F, 1.0F, 11.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 15.0F, -1.0F));
		PartDefinition driver_q212 = driver.addOrReplaceChild("driver_q212", CubeListBuilder.create().texOffs(388, 127).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 26.0F, new CubeDeformation(0.0F)), PartPose.offset(0.0F, 0.0F, -13.0F));
		PartDefinition driver_q213 = driver.addOrReplaceChild("driver_q213", CubeListBuilder.create().texOffs(388, 127).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 26.0F, new CubeDeformation(0.02F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -13.0F, 0.0000F, 0.0000F, 0.7854F));
		return LayerDefinition.create(meshdefinition, 512, 384);
	}

	public void setupAnim(LivingEntityRenderState state) {
		float limbSwing = state.walkAnimationPos;
		float limbSwingAmount = state.walkAnimationSpeed;
		float ageInTicks = state.ageInTicks;
		float netHeadYaw = state.yRot;
		float headPitch = state.xRot;

	}

}