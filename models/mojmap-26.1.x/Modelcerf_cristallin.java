// Made with Blockbench 5.2.3
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports

public class Modelcerf_cristallin<T extends Entity> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
			new ResourceLocation("modid", "cerf_cristallin"), "main");
	private final ModelPart root;
	private final ModelPart body;
	private final ModelPart neck;
	private final ModelPart neck_crest;
	private final ModelPart throat_spikes;
	private final ModelPart head;
	private final ModelPart ear_left;
	private final ModelPart ear_right;
	private final ModelPart jaw;
	private final ModelPart antlers_left;
	private final ModelPart antlers_right;
	private final ModelPart head_crystals;
	private final ModelPart tail;
	private final ModelPart tail_mid;
	private final ModelPart tail_tip;
	private final ModelPart back_crystals;
	private final ModelPart side_crystals;
	private final ModelPart front_left_leg;
	private final ModelPart front_left_lower;
	private final ModelPart front_left_hoof;
	private final ModelPart rear_left_leg;
	private final ModelPart rear_left_lower;
	private final ModelPart rear_left_foot;
	private final ModelPart front_right_leg;
	private final ModelPart front_right_lower;
	private final ModelPart front_right_hoof;
	private final ModelPart rear_right_leg;
	private final ModelPart rear_right_lower;
	private final ModelPart rear_right_foot;

	public Modelcerf_cristallin(ModelPart root) {
		this.root = root.getChild("root");
		this.body = this.root.getChild("body");
		this.neck = this.body.getChild("neck");
		this.neck_crest = this.neck.getChild("neck_crest");
		this.throat_spikes = this.neck.getChild("throat_spikes");
		this.head = this.neck.getChild("head");
		this.ear_left = this.head.getChild("ear_left");
		this.ear_right = this.head.getChild("ear_right");
		this.jaw = this.head.getChild("jaw");
		this.antlers_left = this.head.getChild("antlers_left");
		this.antlers_right = this.head.getChild("antlers_right");
		this.head_crystals = this.head.getChild("head_crystals");
		this.tail = this.body.getChild("tail");
		this.tail_mid = this.tail.getChild("tail_mid");
		this.tail_tip = this.tail_mid.getChild("tail_tip");
		this.back_crystals = this.body.getChild("back_crystals");
		this.side_crystals = this.body.getChild("side_crystals");
		this.front_left_leg = this.root.getChild("front_left_leg");
		this.front_left_lower = this.front_left_leg.getChild("front_left_lower");
		this.front_left_hoof = this.front_left_lower.getChild("front_left_hoof");
		this.rear_left_leg = this.root.getChild("rear_left_leg");
		this.rear_left_lower = this.rear_left_leg.getChild("rear_left_lower");
		this.rear_left_foot = this.rear_left_lower.getChild("rear_left_foot");
		this.front_right_leg = this.root.getChild("front_right_leg");
		this.front_right_lower = this.front_right_leg.getChild("front_right_lower");
		this.front_right_hoof = this.front_right_lower.getChild("front_right_hoof");
		this.rear_right_leg = this.root.getChild("rear_right_leg");
		this.rear_right_lower = this.rear_right_leg.getChild("rear_right_lower");
		this.rear_right_foot = this.rear_right_lower.getChild("rear_right_foot");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create(),
				PartPose.offset(0.0F, 24.0F, 0.0F));

		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0)
				.addBox(-9.2F, -15.0F, -23.0F, 18.4F, 27.0F, 17.0F, new CubeDeformation(0.0F)).texOffs(73, 0)
				.addBox(-8.4F, -12.6F, -6.0F, 16.8F, 23.0F, 14.0F, new CubeDeformation(0.0F)).texOffs(0, 77)
				.addBox(-7.2F, -12.2F, 8.0F, 14.4F, 21.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(71, 44).mirror()
				.addBox(-8.8F, -13.0F, 16.0F, 17.6F, 23.0F, 9.0F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(136, 0).addBox(-6.8F, 8.2F, -18.0F, 13.6F, 5.0F, 28.0F, new CubeDeformation(0.0F))
				.texOffs(128, 106).addBox(-6.4F, -19.2F, -19.0F, 12.8F, 6.0F, 12.0F, new CubeDeformation(0.0F))
				.texOffs(0, 44).addBox(-2.8F, -15.0F, -7.0F, 5.6F, 4.0F, 29.0F, new CubeDeformation(0.0F))
				.texOffs(25, 106).addBox(-3.2F, 9.0F, -22.0F, 6.4F, 5.0F, 14.0F, new CubeDeformation(0.0F))
				.texOffs(159, 44).addBox(-11.0F, -11.0F, -21.0F, 2.2F, 17.0F, 12.6F, new CubeDeformation(0.0F))
				.texOffs(126, 44).addBox(-10.8F, -9.0F, 11.6F, 2.8F, 19.0F, 12.4F, new CubeDeformation(0.0F))
				.texOffs(198, 106).mirror().addBox(-9.8F, -8.0F, -5.0F, 1.4F, 11.0F, 6.0F, new CubeDeformation(0.0F))
				.mirror(false).texOffs(198, 106).mirror()
				.addBox(-9.8F, -8.0F, 3.0F, 1.4F, 11.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false).texOffs(159, 44)
				.addBox(8.8F, -11.0F, -21.0F, 2.2F, 17.0F, 12.6F, new CubeDeformation(0.0F)).texOffs(126, 44).mirror()
				.addBox(8.0F, -9.0F, 11.6F, 2.8F, 19.0F, 12.4F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(198, 106).addBox(8.4F, -8.0F, -5.0F, 1.4F, 11.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(198, 106).addBox(8.4F, -8.0F, 3.0F, 1.4F, 11.0F, 6.0F, new CubeDeformation(0.0F))
				.texOffs(241, 143).addBox(-2.4F, -3.0F, -24.4F, 4.8F, 8.0F, 1.4F, new CubeDeformation(0.0F))
				.texOffs(58, 165).mirror().addBox(-3.4F, -3.6F, -24.6F, 6.8F, 2.0F, 1.8F, new CubeDeformation(0.0F))
				.mirror(false).texOffs(58, 165).mirror()
				.addBox(-3.4F, 4.2F, -24.6F, 6.8F, 2.0F, 1.8F, new CubeDeformation(0.0F)).mirror(false).texOffs(44, 155)
				.mirror().addBox(-3.4F, -3.0F, -24.6F, 1.0F, 8.0F, 1.8F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(44, 155).mirror().addBox(2.4F, -3.0F, -24.6F, 1.0F, 8.0F, 1.8F, new CubeDeformation(0.0F))
				.mirror(false), PartPose.offset(0.0F, -36.0F, 0.0F));

		PartDefinition st_croup_slope_r1 = body.addOrReplaceChild("st_croup_slope_r1",
				CubeListBuilder.create().texOffs(124, 127).addBox(-7.2F, -3.4F, 0.0F, 14.4F, 4.0F, 9.0F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -11.0F, 17.0F, -0.1745F, 0.0F, 0.0F));

		PartDefinition neck = body.addOrReplaceChild("neck", CubeListBuilder.create(),
				PartPose.offset(0.0F, -8.0F, -18.0F));

		PartDefinition st_neck_b_r1 = neck.addOrReplaceChild("st_neck_b_r1",
				CubeListBuilder.create().texOffs(47, 77).mirror()
						.addBox(-4.8F, -16.0F, -5.0F, 9.6F, 16.0F, 10.0F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, -10.0F, -6.4F, 0.5698F, 0.0F, 0.0F));

		PartDefinition st_neck_a_r1 = neck.addOrReplaceChild(
				"st_neck_a_r1", CubeListBuilder.create().texOffs(192, 44).addBox(-6.6F, -16.0F, -6.4F, 13.2F, 16.0F,
						12.8F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.4939F, 0.0F, 0.0F));

		PartDefinition neck_crest = neck.addOrReplaceChild("neck_crest", CubeListBuilder.create(),
				PartPose.offset(0.0F, -10.0F, -6.0F));

		PartDefinition cr_nk3_c_b_r1 = neck_crest.addOrReplaceChild("cr_nk3_c_b_r1",
				CubeListBuilder.create().texOffs(105, 165).addBox(-0.605F, -2.0F, -0.462F, 1.21F, 2.0F, 0.924F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -14.9659F, -1.5406F, -0.2933F, 0.0F, 0.1585F));

		PartDefinition cr_nk3_c_a_r1 = neck_crest.addOrReplaceChild("cr_nk3_c_a_r1",
				CubeListBuilder.create().texOffs(31, 165).mirror()
						.addBox(-1.1F, -3.0F, -0.858F, 2.2F, 3.0F, 1.716F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, -13.1056F, -2.3778F, -0.4229F, 0.0F, 0.0F));

		PartDefinition cr_nk2_r_b_r1 = neck_crest.addOrReplaceChild("cr_nk2_r_b_r1",
				CubeListBuilder.create().texOffs(117, 165).addBox(-0.44F, -2.0F, -0.336F, 0.88F, 2.0F, 0.672F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.3579F, -7.2259F, 2.9663F, -0.2559F, 0.0F, 0.6335F));

		PartDefinition cr_nk2_r_a_r1 = neck_crest.addOrReplaceChild("cr_nk2_r_a_r1",
				CubeListBuilder.create().texOffs(77, 165).mirror()
						.addBox(-0.8F, -3.0F, -0.624F, 1.6F, 3.0F, 1.248F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(1.6F, -5.71F, 2.36F, -0.3436F, 0.0F, 0.4636F));

		PartDefinition cr_nk2_l_b_r1 = neck_crest.addOrReplaceChild("cr_nk2_l_b_r1",
				CubeListBuilder.create().texOffs(117, 165).mirror()
						.addBox(-0.44F, -2.0F, -0.336F, 0.88F, 2.0F, 0.672F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-2.3579F, -7.2259F, 2.9663F, -0.2583F, 0.0F, -0.596F));

		PartDefinition cr_nk2_l_a_r1 = neck_crest.addOrReplaceChild("cr_nk2_l_a_r1",
				CubeListBuilder.create().texOffs(77, 165).addBox(-0.8F, -3.0F, -0.624F, 1.6F, 3.0F, 1.248F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.6F, -5.71F, 2.36F, -0.3436F, 0.0F, -0.4636F));

		PartDefinition cr_nk2_c_b_r1 = neck_crest.addOrReplaceChild("cr_nk2_c_b_r1",
				CubeListBuilder.create().texOffs(105, 165).addBox(-0.605F, -3.0F, -0.462F, 1.21F, 3.0F, 0.924F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -8.1175F, 3.4434F, -0.3688F, 0.0F, -0.079F));

		PartDefinition cr_nk2_c_a_r1 = neck_crest.addOrReplaceChild("cr_nk2_c_a_r1",
				CubeListBuilder.create().texOffs(31, 165).mirror()
						.addBox(-1.1F, -4.0F, -0.858F, 2.2F, 4.0F, 1.716F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, -5.71F, 2.36F, -0.4229F, 0.0F, 0.0F));

		PartDefinition cr_nk1_c_b_r1 = neck_crest.addOrReplaceChild("cr_nk1_c_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.605F, -3.0F, -0.462F, 1.21F, 3.0F, 0.924F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, -3.6504F, 7.9492F, -0.5332F, 0.0F, 0.0335F));

		PartDefinition cr_nk1_c_a_r1 = neck_crest.addOrReplaceChild("cr_nk1_c_a_r1",
				CubeListBuilder.create().texOffs(235, 155).addBox(-1.1F, -4.0F, -0.858F, 2.2F, 4.0F, 1.716F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -0.6958F, 6.6196F, -0.4229F, 0.0F, 0.0F));

		PartDefinition cr_nk0_r_b_r1 = neck_crest.addOrReplaceChild("cr_nk0_r_b_r1",
				CubeListBuilder.create().texOffs(117, 165).mirror()
						.addBox(-0.44F, -3.0F, -0.336F, 0.88F, 3.0F, 0.672F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(2.5601F, 3.5295F, 10.6968F, -0.2692F, 0.0F, 0.5321F));

		PartDefinition cr_nk0_r_a_r1 = neck_crest.addOrReplaceChild("cr_nk0_r_a_r1",
				CubeListBuilder.create().texOffs(42, 165).mirror()
						.addBox(-0.8F, -3.0F, -0.624F, 1.6F, 3.0F, 1.248F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(1.6F, 5.4496F, 9.9287F, -0.3436F, 0.0F, 0.4636F));

		PartDefinition cr_nk0_l_b_r1 = neck_crest.addOrReplaceChild("cr_nk0_l_b_r1",
				CubeListBuilder.create().texOffs(117, 165).addBox(-0.44F, -3.0F, -0.336F, 0.88F, 3.0F, 0.672F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.5601F, 3.5295F, 10.6968F, -0.454F, 0.0F, -0.4958F));

		PartDefinition cr_nk0_l_a_r1 = neck_crest.addOrReplaceChild("cr_nk0_l_a_r1",
				CubeListBuilder.create().texOffs(42, 165).mirror()
						.addBox(-0.8F, -3.0F, -0.624F, 1.6F, 3.0F, 1.248F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-1.6F, 5.4496F, 9.9287F, -0.3436F, 0.0F, -0.4636F));

		PartDefinition cr_nk0_c_b_r1 = neck_crest.addOrReplaceChild("cr_nk0_c_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.605F, -4.0F, -0.462F, 1.21F, 4.0F, 0.924F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, 1.9479F, 11.5045F, -0.3823F, 0.0F, 0.0034F));

		PartDefinition cr_nk0_c_a_r1 = neck_crest.addOrReplaceChild("cr_nk0_c_a_r1",
				CubeListBuilder.create().texOffs(235, 155).addBox(-1.1F, -5.0F, -0.858F, 2.2F, 5.0F, 1.716F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 5.4496F, 9.9287F, -0.4229F, 0.0F, 0.0F));

		PartDefinition dk_mane_3_r1 = neck_crest.addOrReplaceChild("dk_mane_3_r1",
				CubeListBuilder.create().texOffs(220, 155).addBox(-1.6F, -3.0F, -1.1F, 3.2F, 3.0F, 2.2F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -12.3056F, -2.3778F, -0.9273F, 0.0F, 0.0F));

		PartDefinition dk_mane_2_r1 = neck_crest.addOrReplaceChild("dk_mane_2_r1",
				CubeListBuilder.create().texOffs(220, 155).mirror()
						.addBox(-1.8F, -4.0F, -1.1F, 3.6F, 4.0F, 2.2F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, -4.91F, 2.36F, -0.9273F, 0.0F, 0.0F));

		PartDefinition dk_mane_1_r1 = neck_crest.addOrReplaceChild("dk_mane_1_r1",
				CubeListBuilder.create().texOffs(220, 155).mirror()
						.addBox(-2.0F, -4.0F, -1.1F, 4.0F, 4.0F, 2.2F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, 0.1042F, 6.6196F, -0.9273F, 0.0F, 0.0F));

		PartDefinition dk_mane_0_r1 = neck_crest.addOrReplaceChild("dk_mane_0_r1",
				CubeListBuilder.create().texOffs(142, 155).mirror()
						.addBox(-2.2F, -4.0F, -1.1F, 4.4F, 4.0F, 2.2F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, 6.2496F, 9.9287F, -0.9273F, 0.0F, 0.0F));

		PartDefinition throat_spikes = neck.addOrReplaceChild("throat_spikes", CubeListBuilder.create(),
				PartPose.offset(0.0F, -16.0F, -16.0F));

		PartDefinition dk_throat_4_r1 = throat_spikes.addOrReplaceChild("dk_throat_4_r1",
				CubeListBuilder.create().texOffs(20, 165).addBox(-1.1F, -4.0F, -1.0F, 2.2F, 4.0F, 2.0F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.4F, 2.0F, 1.6F, 0.5239F, 0.0F, -2.7504F));

		PartDefinition dk_throat_3_r1 = throat_spikes.addOrReplaceChild("dk_throat_3_r1",
				CubeListBuilder.create().texOffs(189, 155).mirror()
						.addBox(-1.1F, -5.0F, -1.0F, 2.2F, 5.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-2.2F, 0.4F, 1.4F, 0.5493F, 0.0F, -2.9382F));

		PartDefinition dk_throat_2_r1 = throat_spikes.addOrReplaceChild("dk_throat_2_r1",
				CubeListBuilder.create().texOffs(111, 155).addBox(-1.1F, -7.0F, -1.0F, 2.2F, 7.0F, 2.0F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.2F, 1.2F, 0.5586F, 0.0F, -3.1416F));

		PartDefinition dk_throat_1_r1 = throat_spikes.addOrReplaceChild("dk_throat_1_r1",
				CubeListBuilder.create().texOffs(189, 155).mirror()
						.addBox(-1.1F, -5.0F, -1.0F, 2.2F, 5.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(2.2F, 0.4F, 1.4F, 0.5493F, 0.0F, 2.9382F));

		PartDefinition dk_throat_0_r1 = throat_spikes.addOrReplaceChild("dk_throat_0_r1",
				CubeListBuilder.create().texOffs(20, 165).mirror()
						.addBox(-1.1F, -4.0F, -1.0F, 2.2F, 4.0F, 2.0F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(4.4F, 2.0F, 1.6F, 0.5239F, 0.0F, 2.7504F));

		PartDefinition head = neck.addOrReplaceChild("head", CubeListBuilder.create().texOffs(156, 77)
				.addBox(-4.6F, -7.2F, -10.0F, 9.2F, 10.0F, 10.8F, new CubeDeformation(0.0F)).texOffs(147, 143).mirror()
				.addBox(-4.8F, -8.2F, -10.8F, 9.6F, 3.0F, 5.8F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(40, 127).addBox(-6.0F, -5.6F, -7.6F, 1.4F, 8.0F, 6.4F, new CubeDeformation(0.0F))
				.texOffs(61, 143).addBox(-5.8F, -5.6F, -10.6F, 2.8F, 5.0F, 5.4F, new CubeDeformation(0.0F))
				.texOffs(180, 143).mirror().addBox(-6.2F, -1.4F, -11.0F, 3.4F, 2.0F, 6.2F, new CubeDeformation(0.0F))
				.mirror(false).texOffs(40, 127).addBox(4.6F, -5.6F, -7.6F, 1.4F, 8.0F, 6.4F, new CubeDeformation(0.0F))
				.texOffs(61, 143).mirror().addBox(3.0F, -5.6F, -10.6F, 2.8F, 5.0F, 5.4F, new CubeDeformation(0.0F))
				.mirror(false).texOffs(180, 143).addBox(2.8F, -1.4F, -11.0F, 3.4F, 2.0F, 6.2F,
						new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -23.6F, -16.0F));

		PartDefinition dk_lid_top_r_r1 = head.addOrReplaceChild("dk_lid_top_r_r1",
				CubeListBuilder.create().texOffs(180, 143).mirror()
						.addBox(-1.7F, -1.4F, -3.0F, 3.4F, 2.0F, 6.2F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(4.5F, -5.2F, -8.0F, 0.0F, 0.0F, 0.192F));

		PartDefinition dk_lid_top_l_r1 = head.addOrReplaceChild("dk_lid_top_l_r1",
				CubeListBuilder.create().texOffs(180, 143).addBox(-1.7F, -1.4F, -3.0F, 3.4F, 2.0F, 6.2F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.5F, -5.2F, -8.0F, 0.0F, 0.0F, -0.2356F));

		PartDefinition dk_nostril_r_r1 = head.addOrReplaceChild("dk_nostril_r_r1", CubeListBuilder.create()
				.texOffs(98, 165).addBox(0.8F, 1.0F, -18.6F, 1.6F, 3.0F, 0.8F, new CubeDeformation(0.0F))
				.texOffs(98, 165).mirror().addBox(-2.4F, 1.0F, -18.6F, 1.6F, 3.0F, 0.8F, new CubeDeformation(0.0F))
				.mirror(false).texOffs(51, 155).mirror()
				.addBox(-2.8F, 1.8F, -18.2F, 5.6F, 5.0F, 2.4F, new CubeDeformation(0.0F)).mirror(false).texOffs(59, 127)
				.mirror().addBox(-2.5F, -0.6F, -16.0F, 5.0F, 7.0F, 6.0F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(68, 106).addBox(-3.4F, -3.4F, -10.0F, 6.8F, 9.0F, 10.0F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -0.4F, -10.0F, 0.1745F, 0.0F, 0.0F));

		PartDefinition ear_left = head.addOrReplaceChild("ear_left", CubeListBuilder.create(),
				PartPose.offset(-4.4F, -4.8F, -0.8F));

		PartDefinition dk_earin_l_r1 = ear_left.addOrReplaceChild("dk_earin_l_r1",
				CubeListBuilder.create().texOffs(26, 155).addBox(-1.0F, -8.0F, -0.9F, 2.0F, 8.0F, 1.8F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.2F, -0.6F, 0.2F, -0.3612F, 0.0F, -1.079F));

		PartDefinition st_ear_l_r1 = ear_left.addOrReplaceChild("st_ear_l_r1",
				CubeListBuilder.create().texOffs(190, 127).addBox(-1.8F, -11.0F, -0.8F, 3.6F, 11.0F, 1.6F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3371F, 0.0F, -1.068F));

		PartDefinition ear_right = head.addOrReplaceChild("ear_right", CubeListBuilder.create(),
				PartPose.offset(4.4F, -4.8F, -0.8F));

		PartDefinition dk_earin_r_r1 = ear_right.addOrReplaceChild("dk_earin_r_r1",
				CubeListBuilder.create().texOffs(26, 155).mirror()
						.addBox(-1.0F, -8.0F, -0.9F, 2.0F, 8.0F, 1.8F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(1.2F, -0.6F, 0.2F, -0.3612F, 0.0F, 1.079F));

		PartDefinition st_ear_r_r1 = ear_right.addOrReplaceChild("st_ear_r_r1",
				CubeListBuilder.create().texOffs(190, 127).mirror()
						.addBox(-1.8F, -11.0F, -0.8F, 3.6F, 11.0F, 1.6F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3371F, 0.0F, 1.068F));

		PartDefinition jaw = head.addOrReplaceChild("jaw", CubeListBuilder.create(),
				PartPose.offset(0.0F, 3.2F, -8.0F));

		PartDefinition tt_tooth_3_r1 = jaw.addOrReplaceChild("tt_tooth_3_r1",
				CubeListBuilder.create().texOffs(112, 165).mirror()
						.addBox(-2.4F, -1.8F, -15.0F, 0.8F, 2.0F, 0.8F, new CubeDeformation(0.0F)).mirror(false)
						.texOffs(112, 165).addBox(-1.2F, -1.8F, -15.8F, 0.8F, 2.0F, 0.8F, new CubeDeformation(0.0F))
						.texOffs(112, 165).addBox(0.0F, -1.8F, -15.0F, 0.8F, 2.0F, 0.8F, new CubeDeformation(0.0F))
						.texOffs(112, 165).addBox(1.2F, -1.8F, -15.8F, 0.8F, 2.0F, 0.8F, new CubeDeformation(0.0F))
						.texOffs(159, 155).mirror()
						.addBox(-2.0F, 1.2F, -17.0F, 4.0F, 4.0F, 3.2F, new CubeDeformation(0.0F)).mirror(false)
						.texOffs(199, 77).addBox(-2.6F, -1.2F, -15.4F, 5.2F, 5.0F, 15.4F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.4F, -1.0F, 0.1745F, 0.0F, 0.0F));

		PartDefinition antlers_left = head.addOrReplaceChild("antlers_left", CubeListBuilder.create().texOffs(133, 155)
				.mirror().addBox(-6.56F, -3.9891F, 0.04F, 1.12F, 6.0F, 1.12F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(77, 165).mirror()
				.addBox(-6.84F, 0.8109F, -0.24F, 1.68F, 3.0F, 1.68F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(11, 165).addBox(-14.56F, -8.1041F, 0.44F, 1.12F, 5.0F, 1.12F, new CubeDeformation(0.0F))
				.texOffs(77, 165).addBox(-14.84F, -4.3041F, 0.16F, 1.68F, 3.0F, 1.68F, new CubeDeformation(0.0F))
				.texOffs(35, 155).mirror()
				.addBox(-22.16F, -10.369F, -0.36F, 1.12F, 8.0F, 1.12F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(77, 165).mirror()
				.addBox(-22.44F, -3.569F, -0.64F, 1.68F, 3.0F, 1.68F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(138, 143).addBox(-7.76F, -8.9076F, -1.36F, 1.12F, 8.0F, 1.12F, new CubeDeformation(0.0F))
				.texOffs(77, 165).mirror()
				.addBox(-8.04F, -2.1076F, -1.64F, 1.68F, 3.0F, 1.68F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(133, 155).mirror()
				.addBox(-16.16F, -12.7705F, -1.36F, 1.12F, 7.0F, 1.12F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(77, 165).addBox(-16.44F, -6.9705F, -1.64F, 1.68F, 3.0F, 1.68F, new CubeDeformation(0.0F))
				.texOffs(138, 143).addBox(-31.36F, -16.3981F, -1.16F, 1.12F, 9.0F, 1.12F, new CubeDeformation(0.0F))
				.texOffs(77, 165).addBox(-31.64F, -8.5981F, -1.44F, 1.68F, 3.0F, 1.68F, new CubeDeformation(0.0F)),
				PartPose.offset(-3.2F, -6.0F, -3.0F));

		PartDefinition cr_bt5_l_b_r1 = antlers_left.addOrReplaceChild("cr_bt5_l_b_r1",
				CubeListBuilder.create().texOffs(105, 165).mirror()
						.addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-31.6276F, -18.9585F, -0.6F, -0.1322F, 0.0F, -0.2355F));

		PartDefinition cr_bt5_l_a_r1 = antlers_left.addOrReplaceChild("cr_bt5_l_a_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-30.8F, -16.2F, -0.6F, 0.0F, 0.0F, -0.2915F));

		PartDefinition cr_tip5_l_b_r1 = antlers_left.addOrReplaceChild("cr_tip5_l_b_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-0.77F, -4.0F, -0.588F, 1.54F, 4.0F, 1.176F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-33.2002F, -23.2008F, -1.0F, -0.1181F, 0.0F, -0.0749F));

		PartDefinition cr_tip5_l_a_r1 = antlers_left.addOrReplaceChild("cr_tip5_l_a_r1",
				CubeListBuilder.create().texOffs(85, 155).addBox(-1.4F, -5.0F, -1.092F, 2.8F, 5.0F, 2.184F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-32.4F, -19.2F, -1.0F, 0.0F, 0.0F, -0.1974F));

		PartDefinition br_l_5_1_r1 = antlers_left.addOrReplaceChild("br_l_5_1_r1",
				CubeListBuilder.create().texOffs(0, 165).addBox(-1.1F, -4.0F, -0.935F, 2.2F, 4.0F, 1.87F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-30.8F, -16.2F, -0.6F, 0.1171F, 0.0F, -0.49F));

		PartDefinition br_l_5_0_r1 = antlers_left.addOrReplaceChild("br_l_5_0_r1",
				CubeListBuilder.create().texOffs(98, 155).addBox(-1.3F, -6.0F, -1.105F, 2.6F, 6.0F, 2.21F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-28.4F, -12.3F, -0.6F, 0.0F, 0.0F, -0.5517F));

		PartDefinition cr_bt4_l_b_r1 = antlers_left.addOrReplaceChild("cr_bt4_l_b_r1",
				CubeListBuilder.create().texOffs(105, 165).addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-24.3175F, -14.3917F, 7.235F, -0.4853F, 0.0F, -0.2075F));

		PartDefinition cr_bt4_l_a_r1 = antlers_left.addOrReplaceChild("cr_bt4_l_a_r1",
				CubeListBuilder.create().texOffs(42, 165).mirror()
						.addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-23.6F, -12.0F, 5.8F, -0.5216F, 0.0F, -0.2915F));

		PartDefinition cr_tip4_l_b_r1 = antlers_left.addOrReplaceChild("cr_tip4_l_b_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-0.77F, -4.0F, -0.588F, 1.54F, 4.0F, 1.176F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-25.5635F, -15.3174F, 14.6348F, -1.1162F, 0.0F, -0.3F));

		PartDefinition cr_tip4_l_a_r1 = antlers_left.addOrReplaceChild("cr_tip4_l_a_r1",
				CubeListBuilder.create().texOffs(85, 155).addBox(-1.4F, -5.0F, -1.092F, 2.8F, 5.0F, 2.184F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-25.2F, -13.5F, 11.0F, -1.0993F, 0.0F, -0.1974F));

		PartDefinition br_l_4_1_r1 = antlers_left.addOrReplaceChild("br_l_4_1_r1",
				CubeListBuilder.create().texOffs(0, 155).addBox(-1.3F, -7.0F, -1.105F, 2.6F, 7.0F, 2.21F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-23.6F, -12.0F, 5.8F, -1.1717F, 0.0F, -0.8176F));

		PartDefinition br_l_4_0_r1 = antlers_left.addOrReplaceChild("br_l_4_0_r1",
				CubeListBuilder.create().texOffs(99, 143).addBox(-1.5F, -7.0F, -1.275F, 3.0F, 7.0F, 2.55F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-21.6F, -10.8F, 0.2F, -1.1762F, 0.0F, -1.0304F));

		PartDefinition cr_bt3_l_b_r1 = antlers_left.addOrReplaceChild("cr_bt3_l_b_r1",
				CubeListBuilder.create().texOffs(105, 165).addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.7175F, -5.6917F, -7.435F, 0.4712F, 0.0F, -0.4811F));

		PartDefinition cr_bt3_l_a_r1 = antlers_left.addOrReplaceChild("cr_bt3_l_a_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0F, -3.3F, -6.0F, 0.5216F, 0.0F, -0.2915F));

		PartDefinition cr_tip3_l_b_r1 = antlers_left.addOrReplaceChild("cr_tip3_l_b_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-0.77F, -4.0F, -0.588F, 1.54F, 4.0F, 1.176F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-8.389F, -5.067F, -15.2901F, 1.1673F, 0.0F, -0.2969F));

		PartDefinition cr_tip3_l_a_r1 = antlers_left.addOrReplaceChild("cr_tip3_l_a_r1",
				CubeListBuilder.create().texOffs(85, 155).addBox(-1.4F, -5.0F, -1.092F, 2.8F, 5.0F, 2.184F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-8.0F, -3.9F, -11.4F, 1.2645F, 0.0F, -0.3218F));

		PartDefinition br_l_3_1_r1 = antlers_left.addOrReplaceChild("br_l_3_1_r1",
				CubeListBuilder.create().texOffs(0, 155).addBox(-1.5F, -7.0F, -1.275F, 3.0F, 7.0F, 2.55F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0F, -3.3F, -6.0F, 1.2018F, 0.0F, -1.2793F));

		PartDefinition br_l_3_0_r1 = antlers_left.addOrReplaceChild("br_l_3_0_r1",
				CubeListBuilder.create().texOffs(216, 127).addBox(-1.8F, -7.0F, -1.53F, 3.6F, 7.0F, 3.06F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.4F, -4.2F, 0.0F, 1.2739F, 0.0F, -2.0832F));

		PartDefinition cr_bt2_l_b_r1 = antlers_left.addOrReplaceChild("cr_bt2_l_b_r1",
				CubeListBuilder.create().texOffs(105, 165).mirror()
						.addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-16.4276F, -15.6585F, -0.8F, 0.0538F, 0.0F, -0.1488F));

		PartDefinition cr_bt2_l_a_r1 = antlers_left.addOrReplaceChild("cr_bt2_l_a_r1",
				CubeListBuilder.create().texOffs(42, 165).mirror()
						.addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-15.6F, -12.9F, -0.8F, 0.0F, 0.0F, -0.2915F));

		PartDefinition cr_tip2_l_b_r1 = antlers_left.addOrReplaceChild("cr_tip2_l_b_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-0.77F, -4.0F, -0.588F, 1.54F, 4.0F, 1.176F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-17.4002F, -20.5008F, -2.0F, 0.0187F, 0.0F, -0.0654F));

		PartDefinition cr_tip2_l_a_r1 = antlers_left.addOrReplaceChild("cr_tip2_l_a_r1",
				CubeListBuilder.create().texOffs(85, 155).mirror()
						.addBox(-1.4F, -5.0F, -1.092F, 2.8F, 5.0F, 2.184F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-16.6F, -16.5F, -2.0F, 0.0F, 0.0F, -0.1974F));

		PartDefinition br_l_2_1_r1 = antlers_left.addOrReplaceChild("br_l_2_1_r1",
				CubeListBuilder.create().texOffs(176, 155).mirror()
						.addBox(-1.4F, -5.0F, -1.19F, 2.8F, 5.0F, 2.38F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-15.6F, -12.9F, -0.8F, 0.3108F, 0.0F, -0.2709F));

		PartDefinition br_l_2_0_r1 = antlers_left.addOrReplaceChild("br_l_2_0_r1",
				CubeListBuilder.create().texOffs(70, 155).mirror()
						.addBox(-1.7F, -6.0F, -1.445F, 3.4F, 6.0F, 2.89F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-14.0F, -8.7F, 1.0F, 0.3809F, 0.0F, -0.364F));

		PartDefinition cr_bt1_l_b_r1 = antlers_left.addOrReplaceChild("cr_bt1_l_b_r1",
				CubeListBuilder.create().texOffs(105, 165).addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-8.0276F, -12.3585F, -0.8F, 0.1118F, 0.0F, -0.4332F));

		PartDefinition cr_bt1_l_a_r1 = antlers_left.addOrReplaceChild("cr_bt1_l_a_r1",
				CubeListBuilder.create().texOffs(42, 165).mirror()
						.addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-7.2F, -9.6F, -0.8F, 0.0F, 0.0F, -0.2915F));

		PartDefinition cr_tip1_l_b_r1 = antlers_left.addOrReplaceChild("cr_tip1_l_b_r1",
				CubeListBuilder.create().texOffs(42, 165).mirror()
						.addBox(-0.77F, -4.0F, -0.588F, 1.54F, 4.0F, 1.176F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-9.2002F, -17.8008F, -2.2F, -0.088F, 0.0F, -0.2585F));

		PartDefinition cr_tip1_l_a_r1 = antlers_left.addOrReplaceChild("cr_tip1_l_a_r1",
				CubeListBuilder.create().texOffs(85, 155).mirror()
						.addBox(-1.4F, -5.0F, -1.092F, 2.8F, 5.0F, 2.184F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-8.4F, -13.8F, -2.2F, 0.0F, 0.0F, -0.1974F));

		PartDefinition br_l_1_1_r1 = antlers_left.addOrReplaceChild("br_l_1_1_r1",
				CubeListBuilder.create().texOffs(70, 155).addBox(-1.6F, -6.0F, -1.36F, 3.2F, 6.0F, 2.72F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-7.2F, -9.6F, -0.8F, 0.3102F, 0.0F, -0.2783F));

		PartDefinition br_l_1_0_r1 = antlers_left.addOrReplaceChild("br_l_1_0_r1",
				CubeListBuilder.create().texOffs(224, 143).mirror()
						.addBox(-2.0F, -6.0F, -1.7F, 4.0F, 6.0F, 3.4F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-6.0F, -5.1F, 0.6F, 0.292F, 0.0F, -0.2606F));

		PartDefinition cr_bm4_l_b_r1 = antlers_left.addOrReplaceChild("cr_bm4_l_b_r1",
				CubeListBuilder.create().texOffs(86, 165).addBox(-0.605F, -3.0F, -0.462F, 1.21F, 3.0F, 0.924F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-29.4205F, -15.2158F, -0.1626F, -0.1617F, 0.0F, -0.3253F));

		PartDefinition cr_bm4_l_a_r1 = antlers_left.addOrReplaceChild("cr_bm4_l_a_r1",
				CubeListBuilder.create().texOffs(235, 155).mirror()
						.addBox(-1.1F, -4.0F, -0.858F, 2.2F, 4.0F, 1.716F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-28.4F, -12.3F, -0.6F, -0.1406F, 0.0F, -0.3367F));

		PartDefinition cr_bm3_l_b_r1 = antlers_left.addOrReplaceChild("cr_bm3_l_b_r1",
				CubeListBuilder.create().texOffs(86, 165).addBox(-0.605F, -4.0F, -0.462F, 1.21F, 4.0F, 0.924F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-22.9345F, -14.6129F, 0.7719F, -0.2066F, 0.0F, -0.2719F));

		PartDefinition cr_bm3_l_a_r1 = antlers_left.addOrReplaceChild("cr_bm3_l_a_r1",
				CubeListBuilder.create().texOffs(200, 155).mirror()
						.addBox(-1.1F, -5.0F, -0.858F, 2.2F, 5.0F, 1.716F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-21.6F, -10.8F, 0.2F, -0.1406F, 0.0F, -0.3367F));

		PartDefinition cr_bm2_l_b_r1 = antlers_left.addOrReplaceChild("cr_bm2_l_b_r1",
				CubeListBuilder.create().texOffs(86, 165).addBox(-0.605F, -3.0F, -0.462F, 1.21F, 3.0F, 0.924F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-15.0205F, -11.6158F, 1.4374F, -0.1198F, 0.0F, -0.3866F));

		PartDefinition cr_bm2_l_a_r1 = antlers_left.addOrReplaceChild("cr_bm2_l_a_r1",
				CubeListBuilder.create().texOffs(235, 155).mirror()
						.addBox(-1.1F, -4.0F, -0.858F, 2.2F, 4.0F, 1.716F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-14.0F, -8.7F, 1.0F, -0.1406F, 0.0F, -0.3367F));

		PartDefinition cr_bm1_l_b_r1 = antlers_left.addOrReplaceChild("cr_bm1_l_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.605F, -4.0F, -0.462F, 1.21F, 4.0F, 0.924F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-7.3345F, -8.9129F, 1.1719F, -0.1112F, 0.0F, -0.3878F));

		PartDefinition cr_bm1_l_a_r1 = antlers_left.addOrReplaceChild("cr_bm1_l_a_r1",
				CubeListBuilder.create().texOffs(200, 155).addBox(-1.1F, -5.0F, -0.858F, 2.2F, 5.0F, 1.716F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0F, -5.1F, 0.6F, -0.1406F, 0.0F, -0.3367F));

		PartDefinition cr_tip0_l_b_r1 = antlers_left.addOrReplaceChild("cr_tip0_l_b_r1",
				CubeListBuilder.create().texOffs(11, 165).mirror()
						.addBox(-0.77F, -4.0F, -0.588F, 1.54F, 4.0F, 1.176F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-36.4903F, -17.3289F, -1.4F, 0.0443F, 0.0F, -0.7568F));

		PartDefinition cr_tip0_l_a_r1 = antlers_left.addOrReplaceChild("cr_tip0_l_a_r1",
				CubeListBuilder.create().texOffs(13, 155).addBox(-1.4F, -6.0F, -1.092F, 2.8F, 6.0F, 2.184F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-33.6F, -13.2F, -1.4F, 0.0F, 0.0F, -0.6107F));

		PartDefinition br_l_0_4_r1 = antlers_left.addOrReplaceChild("br_l_0_4_r1",
				CubeListBuilder.create().texOffs(0, 155).addBox(-1.4F, -6.0F, -1.19F, 2.8F, 6.0F, 2.38F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-28.4F, -12.3F, -0.6F, 0.1504F, 0.0F, -1.3994F));

		PartDefinition br_l_0_3_r1 = antlers_left.addOrReplaceChild("br_l_0_3_r1",
				CubeListBuilder.create().texOffs(233, 127).addBox(-1.7F, -8.0F, -1.445F, 3.4F, 8.0F, 2.89F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-21.6F, -10.8F, 0.2F, 0.1144F, 0.0F, -1.3537F));

		PartDefinition br_l_0_2_r1 = antlers_left.addOrReplaceChild("br_l_0_2_r1",
				CubeListBuilder.create().texOffs(173, 127).addBox(-2.0F, -9.0F, -1.7F, 4.0F, 9.0F, 3.4F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-14.0F, -8.7F, 1.0F, 0.1011F, 0.0F, -1.3012F));

		PartDefinition br_l_0_1_r1 = antlers_left.addOrReplaceChild("br_l_0_1_r1",
				CubeListBuilder.create().texOffs(105, 127).mirror()
						.addBox(-2.3F, -10.0F, -1.955F, 4.6F, 10.0F, 3.91F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-6.0F, -5.1F, 0.6F, -0.0456F, 0.0F, -1.1479F));

		PartDefinition br_l_0_0_r1 = antlers_left.addOrReplaceChild("br_l_0_0_r1",
				CubeListBuilder.create().texOffs(82, 127).addBox(-2.6F, -9.0F, -2.21F, 5.2F, 9.0F, 4.42F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.076F, 0.0F, -0.8663F));

		PartDefinition antlers_right = head.addOrReplaceChild("antlers_right", CubeListBuilder.create()
				.texOffs(133, 155).mirror()
				.addBox(5.44F, -4.0378F, 0.04F, 1.12F, 7.0F, 1.12F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(77, 165).mirror().addBox(5.16F, 1.7622F, -0.24F, 1.68F, 3.0F, 1.68F, new CubeDeformation(0.0F))
				.mirror(false).texOffs(133, 155).mirror()
				.addBox(13.44F, -8.139F, 0.44F, 1.12F, 7.0F, 1.12F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(77, 165).mirror().addBox(13.16F, -2.339F, 0.16F, 1.68F, 3.0F, 1.68F, new CubeDeformation(0.0F))
				.mirror(false).texOffs(133, 155)
				.addBox(21.04F, -10.4701F, -0.36F, 1.12F, 7.0F, 1.12F, new CubeDeformation(0.0F)).texOffs(77, 165)
				.addBox(20.76F, -4.6701F, -0.64F, 1.68F, 3.0F, 1.68F, new CubeDeformation(0.0F)).texOffs(211, 155)
				.mirror().addBox(6.64F, -9.2213F, -1.36F, 1.12F, 6.0F, 1.12F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(77, 165).mirror()
				.addBox(6.36F, -4.4213F, -1.64F, 1.68F, 3.0F, 1.68F, new CubeDeformation(0.0F)).mirror(false)
				.texOffs(211, 155).addBox(15.04F, -12.4631F, -1.36F, 1.12F, 5.0F, 1.12F, new CubeDeformation(0.0F))
				.texOffs(77, 165).addBox(14.76F, -8.6631F, -1.64F, 1.68F, 3.0F, 1.68F, new CubeDeformation(0.0F))
				.texOffs(138, 143).addBox(30.24F, -16.3913F, -1.16F, 1.12F, 9.0F, 1.12F, new CubeDeformation(0.0F))
				.texOffs(77, 165).addBox(29.96F, -8.5913F, -1.44F, 1.68F, 3.0F, 1.68F, new CubeDeformation(0.0F)),
				PartPose.offset(3.2F, -6.0F, -3.0F));

		PartDefinition cr_bt5_r_b_r1 = antlers_right.addOrReplaceChild("cr_bt5_r_b_r1",
				CubeListBuilder.create().texOffs(105, 165).addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(31.6276F, -18.9585F, -0.6F, -0.1277F, 0.0F, 0.1394F));

		PartDefinition cr_bt5_r_a_r1 = antlers_right.addOrReplaceChild("cr_bt5_r_a_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(30.8F, -16.2F, -0.6F, 0.0F, 0.0F, 0.2915F));

		PartDefinition cr_tip5_r_b_r1 = antlers_right.addOrReplaceChild("cr_tip5_r_b_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-0.77F, -4.0F, -0.588F, 1.54F, 4.0F, 1.176F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(33.2002F, -23.2008F, -1.0F, -0.0181F, 0.0F, 0.2529F));

		PartDefinition cr_tip5_r_a_r1 = antlers_right.addOrReplaceChild("cr_tip5_r_a_r1",
				CubeListBuilder.create().texOffs(85, 155).addBox(-1.4F, -5.0F, -1.092F, 2.8F, 5.0F, 2.184F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(32.4F, -19.2F, -1.0F, 0.0F, 0.0F, 0.1974F));

		PartDefinition br_r_5_1_r1 = antlers_right.addOrReplaceChild("br_r_5_1_r1",
				CubeListBuilder.create().texOffs(0, 165).mirror()
						.addBox(-1.1F, -4.0F, -0.935F, 2.2F, 4.0F, 1.87F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(30.8F, -16.2F, -0.6F, 0.1171F, 0.0F, 0.49F));

		PartDefinition br_r_5_0_r1 = antlers_right.addOrReplaceChild("br_r_5_0_r1",
				CubeListBuilder.create().texOffs(98, 155).addBox(-1.3F, -6.0F, -1.105F, 2.6F, 6.0F, 2.21F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(28.4F, -12.3F, -0.6F, 0.0F, 0.0F, 0.5517F));

		PartDefinition cr_bt4_r_b_r1 = antlers_right.addOrReplaceChild("cr_bt4_r_b_r1",
				CubeListBuilder.create().texOffs(105, 165).addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(24.3175F, -14.3917F, 7.235F, -0.6035F, 0.0F, 0.2583F));

		PartDefinition cr_bt4_r_a_r1 = antlers_right.addOrReplaceChild("cr_bt4_r_a_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(23.6F, -12.0F, 5.8F, -0.5216F, 0.0F, 0.2915F));

		PartDefinition cr_tip4_r_b_r1 = antlers_right.addOrReplaceChild("cr_tip4_r_b_r1",
				CubeListBuilder.create().texOffs(42, 165).mirror()
						.addBox(-0.77F, -4.0F, -0.588F, 1.54F, 4.0F, 1.176F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(25.5635F, -15.3174F, 14.6348F, -1.0883F, 0.0F, 0.2932F));

		PartDefinition cr_tip4_r_a_r1 = antlers_right.addOrReplaceChild("cr_tip4_r_a_r1",
				CubeListBuilder.create().texOffs(85, 155).addBox(-1.4F, -5.0F, -1.092F, 2.8F, 5.0F, 2.184F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(25.2F, -13.5F, 11.0F, -1.0993F, 0.0F, 0.1974F));

		PartDefinition br_r_4_1_r1 = antlers_right.addOrReplaceChild("br_r_4_1_r1",
				CubeListBuilder.create().texOffs(0, 155).mirror()
						.addBox(-1.3F, -7.0F, -1.105F, 2.6F, 7.0F, 2.21F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(23.6F, -12.0F, 5.8F, -1.1717F, 0.0F, 0.8176F));

		PartDefinition br_r_4_0_r1 = antlers_right.addOrReplaceChild("br_r_4_0_r1",
				CubeListBuilder.create().texOffs(99, 143).mirror()
						.addBox(-1.5F, -7.0F, -1.275F, 3.0F, 7.0F, 2.55F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(21.6F, -10.8F, 0.2F, -1.1762F, 0.0F, 1.0304F));

		PartDefinition cr_bt3_r_b_r1 = antlers_right.addOrReplaceChild("cr_bt3_r_b_r1",
				CubeListBuilder.create().texOffs(105, 165).addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.7175F, -5.6917F, -7.435F, 0.579F, 0.0F, 0.2859F));

		PartDefinition cr_bt3_r_a_r1 = antlers_right.addOrReplaceChild("cr_bt3_r_a_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0F, -3.3F, -6.0F, 0.5216F, 0.0F, 0.2915F));

		PartDefinition cr_tip3_r_b_r1 = antlers_right.addOrReplaceChild("cr_tip3_r_b_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-0.77F, -4.0F, -0.588F, 1.54F, 4.0F, 1.176F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(8.389F, -5.067F, -15.2901F, 1.3075F, 0.0F, 0.3451F));

		PartDefinition cr_tip3_r_a_r1 = antlers_right.addOrReplaceChild("cr_tip3_r_a_r1",
				CubeListBuilder.create().texOffs(85, 155).addBox(-1.4F, -5.0F, -1.092F, 2.8F, 5.0F, 2.184F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(8.0F, -3.9F, -11.4F, 1.2645F, 0.0F, 0.3218F));

		PartDefinition br_r_3_1_r1 = antlers_right.addOrReplaceChild("br_r_3_1_r1",
				CubeListBuilder.create().texOffs(0, 155).addBox(-1.5F, -7.0F, -1.275F, 3.0F, 7.0F, 2.55F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0F, -3.3F, -6.0F, 1.2018F, 0.0F, 1.2793F));

		PartDefinition br_r_3_0_r1 = antlers_right.addOrReplaceChild("br_r_3_0_r1",
				CubeListBuilder.create().texOffs(216, 127).addBox(-1.8F, -7.0F, -1.53F, 3.6F, 7.0F, 3.06F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.4F, -4.2F, 0.0F, 1.2739F, 0.0F, 2.0832F));

		PartDefinition cr_bt2_r_b_r1 = antlers_right.addOrReplaceChild("cr_bt2_r_b_r1",
				CubeListBuilder.create().texOffs(105, 165).mirror()
						.addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(16.4276F, -15.6585F, -0.8F, 0.1176F, 0.0F, 0.3586F));

		PartDefinition cr_bt2_r_a_r1 = antlers_right.addOrReplaceChild("cr_bt2_r_a_r1",
				CubeListBuilder.create().texOffs(42, 165).mirror()
						.addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(15.6F, -12.9F, -0.8F, 0.0F, 0.0F, 0.2915F));

		PartDefinition cr_tip2_r_b_r1 = antlers_right.addOrReplaceChild("cr_tip2_r_b_r1",
				CubeListBuilder.create().texOffs(42, 165).mirror()
						.addBox(-0.77F, -4.0F, -0.588F, 1.54F, 4.0F, 1.176F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(17.4002F, -20.5008F, -2.0F, 0.1004F, 0.0F, 0.0707F));

		PartDefinition cr_tip2_r_a_r1 = antlers_right.addOrReplaceChild("cr_tip2_r_a_r1",
				CubeListBuilder.create().texOffs(85, 155).addBox(-1.4F, -5.0F, -1.092F, 2.8F, 5.0F, 2.184F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(16.6F, -16.5F, -2.0F, 0.0F, 0.0F, 0.1974F));

		PartDefinition br_r_2_1_r1 = antlers_right.addOrReplaceChild("br_r_2_1_r1",
				CubeListBuilder.create().texOffs(176, 155).addBox(-1.4F, -5.0F, -1.19F, 2.8F, 5.0F, 2.38F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(15.6F, -12.9F, -0.8F, 0.3108F, 0.0F, 0.2709F));

		PartDefinition br_r_2_0_r1 = antlers_right.addOrReplaceChild("br_r_2_0_r1",
				CubeListBuilder.create().texOffs(70, 155).addBox(-1.7F, -6.0F, -1.445F, 3.4F, 6.0F, 2.89F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(14.0F, -8.7F, 1.0F, 0.3809F, 0.0F, 0.364F));

		PartDefinition cr_bt1_r_b_r1 = antlers_right.addOrReplaceChild("cr_bt1_r_b_r1",
				CubeListBuilder.create().texOffs(105, 165).mirror()
						.addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(8.0276F, -12.3585F, -0.8F, -0.0839F, 0.0F, 0.2226F));

		PartDefinition cr_bt1_r_a_r1 = antlers_right.addOrReplaceChild("cr_bt1_r_a_r1",
				CubeListBuilder.create().texOffs(42, 165).mirror()
						.addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(7.2F, -9.6F, -0.8F, 0.0F, 0.0F, 0.2915F));

		PartDefinition cr_tip1_r_b_r1 = antlers_right.addOrReplaceChild("cr_tip1_r_b_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-0.77F, -4.0F, -0.588F, 1.54F, 4.0F, 1.176F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(9.2002F, -17.8008F, -2.2F, 0.056F, 0.0F, 0.0663F));

		PartDefinition cr_tip1_r_a_r1 = antlers_right.addOrReplaceChild("cr_tip1_r_a_r1",
				CubeListBuilder.create().texOffs(85, 155).mirror()
						.addBox(-1.4F, -5.0F, -1.092F, 2.8F, 5.0F, 2.184F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(8.4F, -13.8F, -2.2F, 0.0F, 0.0F, 0.1974F));

		PartDefinition br_r_1_1_r1 = antlers_right.addOrReplaceChild("br_r_1_1_r1",
				CubeListBuilder.create().texOffs(70, 155).addBox(-1.6F, -6.0F, -1.36F, 3.2F, 6.0F, 2.72F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(7.2F, -9.6F, -0.8F, 0.3102F, 0.0F, 0.2783F));

		PartDefinition br_r_1_0_r1 = antlers_right.addOrReplaceChild("br_r_1_0_r1",
				CubeListBuilder.create().texOffs(224, 143).mirror()
						.addBox(-2.0F, -6.0F, -1.7F, 4.0F, 6.0F, 3.4F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(6.0F, -5.1F, 0.6F, 0.292F, 0.0F, 0.2606F));

		PartDefinition cr_bm4_r_b_r1 = antlers_right.addOrReplaceChild("cr_bm4_r_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.605F, -3.0F, -0.462F, 1.21F, 3.0F, 0.924F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(29.4205F, -15.2158F, -0.1626F, -0.1603F, 0.0F, 0.3661F));

		PartDefinition cr_bm4_r_a_r1 = antlers_right.addOrReplaceChild("cr_bm4_r_a_r1",
				CubeListBuilder.create().texOffs(235, 155).addBox(-1.1F, -4.0F, -0.858F, 2.2F, 4.0F, 1.716F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(28.4F, -12.3F, -0.6F, -0.1406F, 0.0F, 0.3367F));

		PartDefinition cr_bm3_r_b_r1 = antlers_right.addOrReplaceChild("cr_bm3_r_b_r1",
				CubeListBuilder.create().texOffs(86, 165).addBox(-0.605F, -4.0F, -0.462F, 1.21F, 4.0F, 0.924F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(22.9345F, -14.6129F, 0.7719F, -0.0747F, 0.0F, 0.2493F));

		PartDefinition cr_bm3_r_a_r1 = antlers_right.addOrReplaceChild("cr_bm3_r_a_r1",
				CubeListBuilder.create().texOffs(200, 155).addBox(-1.1F, -5.0F, -0.858F, 2.2F, 5.0F, 1.716F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(21.6F, -10.8F, 0.2F, -0.1406F, 0.0F, 0.3367F));

		PartDefinition cr_bm2_r_b_r1 = antlers_right.addOrReplaceChild("cr_bm2_r_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.605F, -3.0F, -0.462F, 1.21F, 3.0F, 0.924F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(15.0205F, -11.6158F, 1.4374F, -0.0494F, 0.0F, 0.3729F));

		PartDefinition cr_bm2_r_a_r1 = antlers_right.addOrReplaceChild("cr_bm2_r_a_r1",
				CubeListBuilder.create().texOffs(235, 155).mirror()
						.addBox(-1.1F, -4.0F, -0.858F, 2.2F, 4.0F, 1.716F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(14.0F, -8.7F, 1.0F, -0.1406F, 0.0F, 0.3367F));

		PartDefinition cr_bm1_r_b_r1 = antlers_right.addOrReplaceChild("cr_bm1_r_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.605F, -4.0F, -0.462F, 1.21F, 4.0F, 0.924F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(7.3345F, -8.9129F, 1.1719F, -0.1906F, 0.0F, 0.2238F));

		PartDefinition cr_bm1_r_a_r1 = antlers_right.addOrReplaceChild("cr_bm1_r_a_r1",
				CubeListBuilder.create().texOffs(200, 155).mirror()
						.addBox(-1.1F, -5.0F, -0.858F, 2.2F, 5.0F, 1.716F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(6.0F, -5.1F, 0.6F, -0.1406F, 0.0F, 0.3367F));

		PartDefinition cr_tip0_r_b_r1 = antlers_right.addOrReplaceChild("cr_tip0_r_b_r1",
				CubeListBuilder.create().texOffs(11, 165).addBox(-0.77F, -4.0F, -0.588F, 1.54F, 4.0F, 1.176F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(36.4903F, -17.3289F, -1.4F, 0.098F, 0.0F, 0.5613F));

		PartDefinition cr_tip0_r_a_r1 = antlers_right.addOrReplaceChild("cr_tip0_r_a_r1",
				CubeListBuilder.create().texOffs(13, 155).mirror()
						.addBox(-1.4F, -6.0F, -1.092F, 2.8F, 6.0F, 2.184F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(33.6F, -13.2F, -1.4F, 0.0F, 0.0F, 0.6107F));

		PartDefinition br_r_0_4_r1 = antlers_right.addOrReplaceChild("br_r_0_4_r1",
				CubeListBuilder.create().texOffs(0, 155).mirror()
						.addBox(-1.4F, -6.0F, -1.19F, 2.8F, 6.0F, 2.38F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(28.4F, -12.3F, -0.6F, 0.1504F, 0.0F, 1.3994F));

		PartDefinition br_r_0_3_r1 = antlers_right.addOrReplaceChild("br_r_0_3_r1",
				CubeListBuilder.create().texOffs(233, 127).mirror()
						.addBox(-1.7F, -8.0F, -1.445F, 3.4F, 8.0F, 2.89F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(21.6F, -10.8F, 0.2F, 0.1144F, 0.0F, 1.3537F));

		PartDefinition br_r_0_2_r1 = antlers_right.addOrReplaceChild("br_r_0_2_r1",
				CubeListBuilder.create().texOffs(173, 127).mirror()
						.addBox(-2.0F, -9.0F, -1.7F, 4.0F, 9.0F, 3.4F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(14.0F, -8.7F, 1.0F, 0.1011F, 0.0F, 1.3012F));

		PartDefinition br_r_0_1_r1 = antlers_right.addOrReplaceChild("br_r_0_1_r1",
				CubeListBuilder.create().texOffs(105, 127).addBox(-2.3F, -10.0F, -1.955F, 4.6F, 10.0F, 3.91F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0F, -5.1F, 0.6F, -0.0456F, 0.0F, 1.1479F));

		PartDefinition br_r_0_0_r1 = antlers_right.addOrReplaceChild("br_r_0_0_r1",
				CubeListBuilder.create().texOffs(82, 127).addBox(-2.6F, -9.0F, -2.21F, 5.2F, 9.0F, 4.42F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.076F, 0.0F, 0.8663F));

		PartDefinition head_crystals = head.addOrReplaceChild("head_crystals", CubeListBuilder.create(),
				PartPose.offset(0.0F, -6.0F, -6.0F));

		PartDefinition cr_brow_r_b_r1 = head_crystals.addOrReplaceChild("cr_brow_r_b_r1",
				CubeListBuilder.create().texOffs(117, 165).mirror()
						.addBox(-0.385F, -3.0F, -0.294F, 0.77F, 3.0F, 0.588F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(3.3791F, -3.2259F, -1.6452F, 0.2514F, 0.0F, 0.296F));

		PartDefinition cr_brow_r_a_r1 = head_crystals.addOrReplaceChild("cr_brow_r_a_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-0.7F, -3.0F, -0.546F, 1.4F, 3.0F, 1.092F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.6F, -1.0F, -1.2F, 0.1866F, 0.0F, 0.3367F));

		PartDefinition cr_brow_l_b_r1 = head_crystals.addOrReplaceChild("cr_brow_l_b_r1",
				CubeListBuilder.create().texOffs(117, 165).addBox(-0.385F, -3.0F, -0.294F, 0.77F, 3.0F, 0.588F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.3791F, -3.2259F, -1.6452F, 0.1366F, 0.0F, -0.3128F));

		PartDefinition cr_brow_l_a_r1 = head_crystals.addOrReplaceChild("cr_brow_l_a_r1",
				CubeListBuilder.create().texOffs(42, 165).mirror()
						.addBox(-0.7F, -3.0F, -0.546F, 1.4F, 3.0F, 1.092F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-2.6F, -1.0F, -1.2F, 0.1866F, 0.0F, -0.3367F));

		PartDefinition cr_brow_c_b_r1 = head_crystals.addOrReplaceChild("cr_brow_c_b_r1",
				CubeListBuilder.create().texOffs(93, 165).mirror()
						.addBox(-0.495F, -3.0F, -0.378F, 0.99F, 3.0F, 0.756F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, -4.0268F, -2.3567F, 0.2347F, 0.0F, -0.1075F));

		PartDefinition cr_brow_c_a_r1 = head_crystals.addOrReplaceChild("cr_brow_c_a_r1",
				CubeListBuilder.create().texOffs(11, 165).mirror()
						.addBox(-0.9F, -4.0F, -0.702F, 1.8F, 4.0F, 1.404F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, -1.0F, -1.6F, 0.245F, 0.0F, 0.0F));

		PartDefinition tail = body.addOrReplaceChild("tail", CubeListBuilder.create(),
				PartPose.offset(0.0F, -9.0F, 25.2F));

		PartDefinition st_tail_a_r1 = tail.addOrReplaceChild("st_tail_a_r1",
				CubeListBuilder.create().texOffs(215, 106).addBox(-2.8F, -9.0F, -2.6F, 5.6F, 9.0F, 5.2F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -0.6F, 0.0F, -0.8199F, 0.0F, -3.1416F));

		PartDefinition tail_mid = tail.addOrReplaceChild("tail_mid", CubeListBuilder.create(),
				PartPose.offset(0.0F, 5.0F, 6.0F));

		PartDefinition cr_tm_r_b_r1 = tail_mid.addOrReplaceChild("cr_tm_r_b_r1",
				CubeListBuilder.create().texOffs(117, 165).mirror()
						.addBox(-0.44F, -3.0F, -0.336F, 0.88F, 3.0F, 0.672F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(2.119F, 1.5858F, 2.2714F, -0.3323F, 0.0F, 0.3886F));

		PartDefinition cr_tm_r_a_r1 = tail_mid.addOrReplaceChild("cr_tm_r_a_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-0.8F, -3.0F, -0.624F, 1.6F, 3.0F, 1.248F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.0F, 3.6F, 1.6F, -0.2835F, 0.0F, 0.5071F));

		PartDefinition cr_tm_l_b_r1 = tail_mid.addOrReplaceChild("cr_tm_l_b_r1",
				CubeListBuilder.create().texOffs(117, 165).addBox(-0.44F, -3.0F, -0.336F, 0.88F, 3.0F, 0.672F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.119F, 1.5858F, 2.2714F, -0.2698F, 0.0F, -0.4458F));

		PartDefinition cr_tm_l_a_r1 = tail_mid.addOrReplaceChild("cr_tm_l_a_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-0.8F, -3.0F, -0.624F, 1.6F, 3.0F, 1.248F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.0F, 3.6F, 1.6F, -0.2835F, 0.0F, -0.5071F));

		PartDefinition st_tail_b_r1 = tail_mid.addOrReplaceChild("st_tail_b_r1",
				CubeListBuilder.create().texOffs(19, 127).mirror()
						.addBox(-2.2F, -10.0F, -2.1F, 4.4F, 10.0F, 4.2F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.4229F, 0.0F, -3.1416F));

		PartDefinition tail_tip = tail_mid.addOrReplaceChild("tail_tip", CubeListBuilder.create().texOffs(159, 155)
				.addBox(-1.8F, 4.8F, 0.0F, 3.6F, 4.0F, 3.2F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 8.0F, 3.6F));

		PartDefinition cr_tuft4_b_r1 = tail_tip.addOrReplaceChild("cr_tuft4_b_r1",
				CubeListBuilder.create().texOffs(105, 165).mirror()
						.addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-2.1566F, 8.4193F, 4.0819F, -0.797F, 0.0F, -2.7044F));

		PartDefinition cr_tuft4_a_r1 = tail_tip.addOrReplaceChild("cr_tuft4_a_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.0F, 6.8F, 2.0F, -0.808F, 0.0F, -2.5213F));

		PartDefinition cr_tuft3_b_r1 = tail_tip.addOrReplaceChild("cr_tuft3_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-1.2566F, 8.6159F, 4.7239F, -0.8546F, 0.0F, -2.5792F));

		PartDefinition cr_tuft3_a_r1 = tail_tip.addOrReplaceChild("cr_tuft3_a_r1",
				CubeListBuilder.create().texOffs(11, 165).addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-0.5F, 6.8F, 2.0F, -0.9453F, 0.0F, -2.7468F));

		PartDefinition cr_tuft2_b_r1 = tail_tip.addOrReplaceChild("cr_tuft2_b_r1",
				CubeListBuilder.create().texOffs(86, 165).addBox(-0.55F, -4.0F, -0.42F, 1.1F, 4.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 8.6649F, 5.3568F, -1.1126F, 0.0F, -3.084F));

		PartDefinition cr_tuft2_a_r1 = tail_tip.addOrReplaceChild("cr_tuft2_a_r1",
				CubeListBuilder.create().texOffs(11, 165).addBox(-1.0F, -5.0F, -0.78F, 2.0F, 5.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 6.8F, 2.0F, -1.0637F, 0.0F, -3.1416F));

		PartDefinition cr_tuft1_b_r1 = tail_tip.addOrReplaceChild("cr_tuft1_b_r1",
				CubeListBuilder.create().texOffs(86, 165).addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.2566F, 8.6159F, 4.7239F, -0.8436F, 0.0F, 2.6173F));

		PartDefinition cr_tuft1_a_r1 = tail_tip.addOrReplaceChild("cr_tuft1_a_r1",
				CubeListBuilder.create().texOffs(11, 165).mirror()
						.addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.5F, 6.8F, 2.0F, -0.9453F, 0.0F, 2.7468F));

		PartDefinition cr_tuft0_b_r1 = tail_tip.addOrReplaceChild("cr_tuft0_b_r1",
				CubeListBuilder.create().texOffs(105, 165).addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.1566F, 8.4193F, 4.0819F, -0.7894F, 0.0F, 2.5738F));

		PartDefinition cr_tuft0_a_r1 = tail_tip.addOrReplaceChild("cr_tuft0_a_r1",
				CubeListBuilder.create().texOffs(42, 165).mirror()
						.addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(1.0F, 6.8F, 2.0F, -0.808F, 0.0F, 2.5213F));

		PartDefinition dk_tail_c_r1 = tail_tip.addOrReplaceChild("dk_tail_c_r1",
				CubeListBuilder.create().texOffs(112, 143).addBox(-1.5F, -8.0F, -1.4F, 3.0F, 8.0F, 2.8F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.245F, 0.0F, -3.1416F));

		PartDefinition back_crystals = body.addOrReplaceChild("back_crystals", CubeListBuilder.create(),
				PartPose.offset(0.0F, -14.0F, 4.0F));

		PartDefinition cr_sp6_r_b_r1 = back_crystals.addOrReplaceChild("cr_sp6_r_b_r1",
				CubeListBuilder.create().texOffs(105, 165).addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.8511F, -2.6279F, 17.3198F, -0.3382F, 0.0F, 0.4785F));

		PartDefinition cr_sp6_r_a_r1 = back_crystals.addOrReplaceChild("cr_sp6_r_a_r1",
				CubeListBuilder.create().texOffs(42, 165).mirror()
						.addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(1.8F, 0.0F, 16.4F, -0.3142F, 0.0F, 0.3805F));

		PartDefinition cr_sp6_l_b_r1 = back_crystals.addOrReplaceChild("cr_sp6_l_b_r1",
				CubeListBuilder.create().texOffs(105, 165).addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.8511F, -2.6279F, 17.3198F, -0.1568F, 0.0F, -0.4723F));

		PartDefinition cr_sp6_l_a_r1 = back_crystals.addOrReplaceChild("cr_sp6_l_a_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.8F, 0.0F, 16.4F, -0.3142F, 0.0F, -0.3805F));

		PartDefinition cr_sp6_c_b_r1 = back_crystals.addOrReplaceChild("cr_sp6_c_b_r1",
				CubeListBuilder.create().texOffs(11, 165).mirror()
						.addBox(-0.77F, -4.0F, -0.588F, 1.54F, 4.0F, 1.176F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, -4.5305F, 17.5857F, -0.4427F, 0.0F, -0.0701F));

		PartDefinition cr_sp6_c_a_r1 = back_crystals.addOrReplaceChild("cr_sp6_c_a_r1",
				CubeListBuilder.create().texOffs(85, 155).mirror()
						.addBox(-1.4F, -6.0F, -1.092F, 2.8F, 6.0F, 2.184F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, 0.0F, 16.0F, -0.3367F, 0.0F, 0.0F));

		PartDefinition cr_sp5_r_b_r1 = back_crystals.addOrReplaceChild("cr_sp5_r_b_r1",
				CubeListBuilder.create().texOffs(86, 165).addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.1361F, -3.3403F, 11.3464F, -0.3022F, 0.0F, 0.4231F));

		PartDefinition cr_sp5_r_a_r1 = back_crystals.addOrReplaceChild("cr_sp5_r_a_r1",
				CubeListBuilder.create().texOffs(11, 165).mirror()
						.addBox(-1.0F, -5.0F, -0.78F, 2.0F, 5.0F, 1.56F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(1.8F, 0.0F, 10.4F, -0.2572F, 0.0F, 0.3805F));

		PartDefinition cr_sp5_l_b_r1 = back_crystals.addOrReplaceChild("cr_sp5_l_b_r1",
				CubeListBuilder.create().texOffs(86, 165).addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.1361F, -3.3403F, 11.3464F, -0.2859F, 0.0F, -0.4288F));

		PartDefinition cr_sp5_l_a_r1 = back_crystals.addOrReplaceChild("cr_sp5_l_a_r1",
				CubeListBuilder.create().texOffs(11, 165).addBox(-1.0F, -5.0F, -0.78F, 2.0F, 5.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.8F, 0.0F, 10.4F, -0.2572F, 0.0F, -0.3805F));

		PartDefinition cr_sp5_c_b_r1 = back_crystals.addOrReplaceChild("cr_sp5_c_b_r1",
				CubeListBuilder.create().texOffs(11, 165).mirror()
						.addBox(-0.77F, -5.0F, -0.588F, 1.54F, 5.0F, 1.176F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, -5.7728F, 11.6356F, -0.1506F, 0.0F, -0.0259F));

		PartDefinition cr_sp5_c_a_r1 = back_crystals.addOrReplaceChild("cr_sp5_c_a_r1",
				CubeListBuilder.create().texOffs(13, 155).addBox(-1.4F, -7.0F, -1.092F, 2.8F, 7.0F, 2.184F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 10.0F, -0.2761F, 0.0F, 0.0F));

		PartDefinition cr_sp4_r_b_r1 = back_crystals.addOrReplaceChild("cr_sp4_r_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.55F, -4.0F, -0.42F, 1.1F, 4.0F, 0.84F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(3.4253F, -4.0633F, 5.2804F, -0.211F, 0.0F, 0.3373F));

		PartDefinition cr_sp4_r_a_r1 = back_crystals.addOrReplaceChild("cr_sp4_r_a_r1",
				CubeListBuilder.create().texOffs(211, 155).addBox(-1.0F, -5.0F, -0.78F, 2.0F, 5.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.8F, 0.0F, 4.4F, -0.1985F, 0.0F, 0.3805F));

		PartDefinition cr_sp4_l_b_r1 = back_crystals.addOrReplaceChild("cr_sp4_l_b_r1",
				CubeListBuilder.create().texOffs(86, 165).addBox(-0.55F, -4.0F, -0.42F, 1.1F, 4.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.4253F, -4.0633F, 5.2804F, -0.0931F, 0.0F, -0.2607F));

		PartDefinition cr_sp4_l_a_r1 = back_crystals.addOrReplaceChild("cr_sp4_l_a_r1",
				CubeListBuilder.create().texOffs(211, 155).addBox(-1.0F, -5.0F, -0.78F, 2.0F, 5.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.8F, 0.0F, 4.4F, -0.1985F, 0.0F, -0.3805F));

		PartDefinition cr_sp4_c_b_r1 = back_crystals.addOrReplaceChild("cr_sp4_c_b_r1",
				CubeListBuilder.create().texOffs(211, 155).mirror()
						.addBox(-0.77F, -6.0F, -0.588F, 1.54F, 6.0F, 1.176F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, -7.0367F, 5.5246F, -0.3368F, 0.0F, -0.1232F));

		PartDefinition cr_sp4_c_a_r1 = back_crystals.addOrReplaceChild("cr_sp4_c_a_r1",
				CubeListBuilder.create().texOffs(0, 143).mirror()
						.addBox(-1.4F, -8.0F, -1.092F, 2.8F, 8.0F, 2.184F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, 0.0F, 4.0F, -0.2134F, 0.0F, 0.0F));

		PartDefinition cr_sp3_r_b_r1 = back_crystals.addOrReplaceChild("cr_sp3_r_b_r1",
				CubeListBuilder.create().texOffs(51, 165).addBox(-0.55F, -4.0F, -0.42F, 1.1F, 4.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.661F, -4.6524F, -0.9021F, -0.0715F, 0.0F, 0.2544F));

		PartDefinition cr_sp3_r_a_r1 = back_crystals.addOrReplaceChild("cr_sp3_r_a_r1",
				CubeListBuilder.create().texOffs(133, 155).addBox(-1.0F, -6.0F, -0.78F, 2.0F, 6.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.8F, 0.0F, -1.6F, -0.1384F, 0.0F, 0.3805F));

		PartDefinition cr_sp3_l_b_r1 = back_crystals.addOrReplaceChild("cr_sp3_l_b_r1",
				CubeListBuilder.create().texOffs(51, 165).addBox(-0.55F, -4.0F, -0.42F, 1.1F, 4.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.661F, -4.6524F, -0.9021F, -0.1436F, 0.0F, -0.4355F));

		PartDefinition cr_sp3_l_a_r1 = back_crystals.addOrReplaceChild("cr_sp3_l_a_r1",
				CubeListBuilder.create().texOffs(133, 155).addBox(-1.0F, -6.0F, -0.78F, 2.0F, 6.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.8F, 0.0F, -1.6F, -0.1384F, 0.0F, -0.3805F));

		PartDefinition cr_sp3_c_b_r1 = back_crystals.addOrReplaceChild("cr_sp3_c_b_r1",
				CubeListBuilder.create().texOffs(133, 155).addBox(-0.77F, -6.0F, -0.588F, 1.54F, 6.0F, 1.176F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -8.0697F, -0.7895F, -0.0272F, 0.0F, -0.0999F));

		PartDefinition cr_sp3_c_a_r1 = back_crystals.addOrReplaceChild("cr_sp3_c_a_r1",
				CubeListBuilder.create().texOffs(203, 127).mirror()
						.addBox(-1.4F, -9.0F, -1.092F, 2.8F, 9.0F, 2.184F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, -0.1489F, 0.0F, 0.0F));

		PartDefinition cr_sp2_r_b_r1 = back_crystals.addOrReplaceChild("cr_sp2_r_b_r1",
				CubeListBuilder.create().texOffs(51, 165).mirror()
						.addBox(-0.55F, -4.0F, -0.42F, 1.1F, 4.0F, 0.84F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(3.7284F, -4.8211F, -7.1982F, -0.1601F, 0.0F, 0.5476F));

		PartDefinition cr_sp2_r_a_r1 = back_crystals.addOrReplaceChild("cr_sp2_r_a_r1",
				CubeListBuilder.create().texOffs(133, 155).addBox(-1.0F, -6.0F, -0.78F, 2.0F, 6.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.8F, 0.0F, -7.6F, -0.0772F, 0.0F, 0.3805F));

		PartDefinition cr_sp2_l_b_r1 = back_crystals.addOrReplaceChild("cr_sp2_l_b_r1",
				CubeListBuilder.create().texOffs(51, 165).mirror()
						.addBox(-0.55F, -4.0F, -0.42F, 1.1F, 4.0F, 0.84F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-3.7284F, -4.8211F, -7.1982F, 0.0388F, 0.0F, -0.502F));

		PartDefinition cr_sp2_l_a_r1 = back_crystals.addOrReplaceChild("cr_sp2_l_a_r1",
				CubeListBuilder.create().texOffs(133, 155).addBox(-1.0F, -6.0F, -0.78F, 2.0F, 6.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.8F, 0.0F, -7.6F, -0.0772F, 0.0F, -0.3805F));

		PartDefinition cr_sp2_c_b_r1 = back_crystals.addOrReplaceChild("cr_sp2_c_b_r1",
				CubeListBuilder.create().texOffs(133, 155).addBox(-0.77F, -7.0F, -0.588F, 1.54F, 7.0F, 1.176F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -8.371F, -7.3024F, 0.0257F, 0.0F, -0.0161F));

		PartDefinition cr_sp2_c_a_r1 = back_crystals.addOrReplaceChild("cr_sp2_c_a_r1",
				CubeListBuilder.create().texOffs(203, 127).addBox(-1.4F, -9.0F, -1.092F, 2.8F, 9.0F, 2.184F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, -8.0F, -0.0831F, 0.0F, 0.0F));

		PartDefinition cr_sp1_r_b_r1 = back_crystals.addOrReplaceChild("cr_sp1_r_b_r1",
				CubeListBuilder.create().texOffs(86, 165).addBox(-0.55F, -4.0F, -0.42F, 1.1F, 4.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.4024F, -8.0061F, -13.5332F, 0.0745F, 0.0F, 0.2767F));

		PartDefinition cr_sp1_r_a_r1 = back_crystals.addOrReplaceChild("cr_sp1_r_a_r1",
				CubeListBuilder.create().texOffs(211, 155).addBox(-1.0F, -5.0F, -0.78F, 2.0F, 5.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.8F, -4.0F, -13.6F, -0.0155F, 0.0F, 0.3805F));

		PartDefinition cr_sp1_l_b_r1 = back_crystals.addOrReplaceChild("cr_sp1_l_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.55F, -4.0F, -0.42F, 1.1F, 4.0F, 0.84F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-3.4024F, -8.0061F, -13.5332F, -0.0469F, 0.0F, -0.2931F));

		PartDefinition cr_sp1_l_a_r1 = back_crystals.addOrReplaceChild("cr_sp1_l_a_r1",
				CubeListBuilder.create().texOffs(211, 155).mirror()
						.addBox(-1.0F, -5.0F, -0.78F, 2.0F, 5.0F, 1.56F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-1.8F, -4.0F, -13.6F, -0.0155F, 0.0F, -0.3805F));

		PartDefinition cr_sp1_c_b_r1 = back_crystals.addOrReplaceChild("cr_sp1_c_b_r1",
				CubeListBuilder.create().texOffs(211, 155).addBox(-0.77F, -6.0F, -0.588F, 1.54F, 6.0F, 1.176F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -10.959F, -13.884F, 0.1142F, 0.0F, -0.0868F));

		PartDefinition cr_sp1_c_a_r1 = back_crystals.addOrReplaceChild("cr_sp1_c_a_r1",
				CubeListBuilder.create().texOffs(125, 143).addBox(-1.4F, -8.0F, -1.092F, 2.8F, 8.0F, 2.184F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -4.0F, -14.0F, -0.0167F, 0.0F, 0.0F));

		PartDefinition cr_sp0_r_b_r1 = back_crystals.addOrReplaceChild("cr_sp0_r_b_r1",
				CubeListBuilder.create().texOffs(86, 165).addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.0697F, -7.1742F, -19.7587F, 0.0746F, 0.0F, 0.3321F));

		PartDefinition cr_sp0_r_a_r1 = back_crystals.addOrReplaceChild("cr_sp0_r_a_r1",
				CubeListBuilder.create().texOffs(11, 165).addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.8F, -4.0F, -19.6F, 0.0464F, 0.0F, 0.3805F));

		PartDefinition cr_sp0_l_b_r1 = back_crystals.addOrReplaceChild("cr_sp0_l_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-3.0697F, -7.1742F, -19.7587F, 0.015F, 0.0F, -0.5425F));

		PartDefinition cr_sp0_l_a_r1 = back_crystals.addOrReplaceChild("cr_sp0_l_a_r1",
				CubeListBuilder.create().texOffs(11, 165).mirror()
						.addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-1.8F, -4.0F, -19.6F, 0.0464F, 0.0F, -0.3805F));

		PartDefinition cr_sp0_c_b_r1 = back_crystals.addOrReplaceChild("cr_sp0_c_b_r1",
				CubeListBuilder.create().texOffs(11, 165).addBox(-0.77F, -5.0F, -0.588F, 1.54F, 5.0F, 1.176F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -9.5131F, -20.2757F, 0.0249F, 0.0F, -0.0382F));

		PartDefinition cr_sp0_c_a_r1 = back_crystals.addOrReplaceChild("cr_sp0_c_a_r1",
				CubeListBuilder.create().texOffs(13, 155).mirror()
						.addBox(-1.4F, -7.0F, -1.092F, 2.8F, 7.0F, 2.184F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, -4.0F, -20.0F, 0.05F, 0.0F, 0.0F));

		PartDefinition side_crystals = body.addOrReplaceChild("side_crystals", CubeListBuilder.create(),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cr_hau2_r_b_r1 = side_crystals.addOrReplaceChild("cr_hau2_r_b_r1",
				CubeListBuilder.create().texOffs(105, 165).mirror()
						.addBox(-0.605F, -3.0F, -0.462F, 1.21F, 3.0F, 0.924F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(12.1416F, -7.4928F, 23.3416F, -0.7271F, 0.0F, 0.6748F));

		PartDefinition cr_hau2_r_a_r1 = side_crystals.addOrReplaceChild("cr_hau2_r_a_r1",
				CubeListBuilder.create().texOffs(31, 165).mirror()
						.addBox(-1.1F, -4.0F, -0.858F, 2.2F, 4.0F, 1.716F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(10.4F, -6.0F, 21.6F, -0.6494F, 0.0F, 0.8622F));

		PartDefinition cr_hau1_r_b_r1 = side_crystals.addOrReplaceChild("cr_hau1_r_b_r1",
				CubeListBuilder.create().texOffs(86, 165).addBox(-0.605F, -3.0F, -0.462F, 1.21F, 3.0F, 0.924F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(12.5769F, -7.866F, 21.7769F, -0.7701F, 0.0F, 0.8935F));

		PartDefinition cr_hau1_r_a_r1 = side_crystals.addOrReplaceChild("cr_hau1_r_a_r1",
				CubeListBuilder.create().texOffs(235, 155).addBox(-1.1F, -5.0F, -0.858F, 2.2F, 5.0F, 1.716F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(10.4F, -6.0F, 19.6F, -0.6494F, 0.0F, 0.8622F));

		PartDefinition cr_hau0_r_b_r1 = side_crystals.addOrReplaceChild("cr_hau0_r_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.605F, -4.0F, -0.462F, 1.21F, 4.0F, 0.924F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(13.0123F, -8.2391F, 20.0123F, -0.6059F, 0.0F, 0.8802F));

		PartDefinition cr_hau0_r_a_r1 = side_crystals.addOrReplaceChild("cr_hau0_r_a_r1",
				CubeListBuilder.create().texOffs(200, 155).addBox(-1.1F, -5.0F, -0.858F, 2.2F, 5.0F, 1.716F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(10.4F, -6.0F, 17.4F, -0.6494F, 0.0F, 0.8622F));

		PartDefinition cr_low1_r_b_r1 = side_crystals.addOrReplaceChild("cr_low1_r_b_r1",
				CubeListBuilder.create().texOffs(117, 165).addBox(-0.495F, -3.0F, -0.378F, 0.99F, 3.0F, 0.756F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(10.7466F, 1.356F, 9.6587F, -0.3807F, 0.0F, 1.2223F));

		PartDefinition cr_low1_r_a_r1 = side_crystals.addOrReplaceChild("cr_low1_r_a_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-0.9F, -3.0F, -0.702F, 1.8F, 3.0F, 1.404F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(8.6F, 2.0F, 8.8F, -0.3659F, 0.0F, 1.2793F));

		PartDefinition cr_low0_r_b_r1 = side_crystals.addOrReplaceChild("cr_low0_r_b_r1",
				CubeListBuilder.create().texOffs(117, 165).addBox(-0.495F, -3.0F, -0.378F, 0.99F, 3.0F, 0.756F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(11.176F, 1.2272F, 7.0304F, -0.5256F, 0.0F, 1.2402F));

		PartDefinition cr_low0_r_a_r1 = side_crystals.addOrReplaceChild("cr_low0_r_a_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-0.9F, -4.0F, -0.702F, 1.8F, 4.0F, 1.404F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(8.6F, 2.0F, 6.0F, -0.3659F, 0.0F, 1.2793F));

		PartDefinition cr_rib2_r_b_r1 = side_crystals.addOrReplaceChild("cr_rib2_r_b_r1",
				CubeListBuilder.create().texOffs(105, 165).mirror()
						.addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(11.1682F, -7.3009F, 4.1589F, -0.3791F, 0.0F, 1.0986F));

		PartDefinition cr_rib2_r_a_r1 = side_crystals.addOrReplaceChild("cr_rib2_r_a_r1",
				CubeListBuilder.create().texOffs(42, 165).addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(9.0F, -6.0F, 3.4F, -0.2916F, 0.0F, 1.0304F));

		PartDefinition cr_rib1_r_b_r1 = side_crystals.addOrReplaceChild("cr_rib1_r_b_r1",
				CubeListBuilder.create().texOffs(86, 165).addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(11.5625F, -7.5375F, 2.2969F, -0.2852F, 0.0F, 1.0004F));

		PartDefinition cr_rib1_r_a_r1 = side_crystals.addOrReplaceChild("cr_rib1_r_a_r1",
				CubeListBuilder.create().texOffs(11, 165).mirror()
						.addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(9.0F, -6.0F, 1.4F, -0.2916F, 0.0F, 1.0304F));

		PartDefinition cr_rib0_r_b_r1 = side_crystals.addOrReplaceChild("cr_rib0_r_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.55F, -4.0F, -0.42F, 1.1F, 4.0F, 0.84F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(12.1538F, -7.8923F, 0.5038F, -0.193F, 0.0F, 1.0401F));

		PartDefinition cr_rib0_r_a_r1 = side_crystals.addOrReplaceChild("cr_rib0_r_a_r1",
				CubeListBuilder.create().texOffs(11, 165).addBox(-1.0F, -5.0F, -0.78F, 2.0F, 5.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(9.0F, -6.0F, -0.6F, -0.2916F, 0.0F, 1.0304F));

		PartDefinition cr_sho2_r_b_r1 = side_crystals.addOrReplaceChild("cr_sho2_r_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.605F, -3.0F, -0.462F, 1.21F, 3.0F, 0.924F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(11.734F, -12.8175F, -14.0132F, -0.0736F, 0.0F, 0.6049F));

		PartDefinition cr_sho2_r_a_r1 = side_crystals.addOrReplaceChild("cr_sho2_r_a_r1",
				CubeListBuilder.create().texOffs(235, 155).addBox(-1.1F, -4.0F, -0.858F, 2.2F, 4.0F, 1.716F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(9.8F, -10.4F, -14.4F, -0.1243F, 0.0F, 0.6747F));

		PartDefinition cr_sho1_r_b_r1 = side_crystals.addOrReplaceChild("cr_sho1_r_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.605F, -4.0F, -0.462F, 1.21F, 4.0F, 0.924F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(12.1988F, -13.3985F, -16.0F, 0.1513F, 0.0F, 0.5971F));

		PartDefinition cr_sho1_r_a_r1 = side_crystals.addOrReplaceChild("cr_sho1_r_a_r1",
				CubeListBuilder.create().texOffs(235, 155).addBox(-1.1F, -5.0F, -0.858F, 2.2F, 5.0F, 1.716F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(9.8F, -10.4F, -16.0F, 0.0F, 0.0F, 0.6747F));

		PartDefinition cr_sho0_r_b_r1 = side_crystals.addOrReplaceChild("cr_sho0_r_b_r1",
				CubeListBuilder.create().texOffs(51, 165).addBox(-0.605F, -4.0F, -0.462F, 1.21F, 4.0F, 0.924F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(12.7754F, -14.1193F, -18.1951F, 0.0238F, 0.0F, 0.6204F));

		PartDefinition cr_sho0_r_a_r1 = side_crystals.addOrReplaceChild("cr_sho0_r_a_r1",
				CubeListBuilder.create().texOffs(200, 155).mirror()
						.addBox(-1.1F, -6.0F, -0.858F, 2.2F, 6.0F, 1.716F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(9.8F, -10.4F, -17.6F, 0.1243F, 0.0F, 0.6747F));

		PartDefinition cr_hau2_l_b_r1 = side_crystals.addOrReplaceChild("cr_hau2_l_b_r1",
				CubeListBuilder.create().texOffs(105, 165).mirror()
						.addBox(-0.605F, -3.0F, -0.462F, 1.21F, 3.0F, 0.924F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-12.1416F, -7.4928F, 23.3416F, -0.6174F, 0.0F, -0.8235F));

		PartDefinition cr_hau2_l_a_r1 = side_crystals.addOrReplaceChild("cr_hau2_l_a_r1",
				CubeListBuilder.create().texOffs(31, 165).addBox(-1.1F, -4.0F, -0.858F, 2.2F, 4.0F, 1.716F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-10.4F, -6.0F, 21.6F, -0.6494F, 0.0F, -0.8622F));

		PartDefinition cr_hau1_l_b_r1 = side_crystals.addOrReplaceChild("cr_hau1_l_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.605F, -3.0F, -0.462F, 1.21F, 3.0F, 0.924F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-12.5769F, -7.866F, 21.7769F, -0.6759F, 0.0F, -0.7507F));

		PartDefinition cr_hau1_l_a_r1 = side_crystals.addOrReplaceChild("cr_hau1_l_a_r1",
				CubeListBuilder.create().texOffs(235, 155).mirror()
						.addBox(-1.1F, -5.0F, -0.858F, 2.2F, 5.0F, 1.716F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-10.4F, -6.0F, 19.6F, -0.6494F, 0.0F, -0.8622F));

		PartDefinition cr_hau0_l_b_r1 = side_crystals.addOrReplaceChild("cr_hau0_l_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.605F, -4.0F, -0.462F, 1.21F, 4.0F, 0.924F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-13.0123F, -8.2391F, 20.0123F, -0.7198F, 0.0F, -0.8743F));

		PartDefinition cr_hau0_l_a_r1 = side_crystals.addOrReplaceChild("cr_hau0_l_a_r1",
				CubeListBuilder.create().texOffs(200, 155).addBox(-1.1F, -5.0F, -0.858F, 2.2F, 5.0F, 1.716F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-10.4F, -6.0F, 17.4F, -0.6494F, 0.0F, -0.8622F));

		PartDefinition cr_low1_l_b_r1 = side_crystals.addOrReplaceChild("cr_low1_l_b_r1",
				CubeListBuilder.create().texOffs(117, 165).mirror()
						.addBox(-0.495F, -3.0F, -0.378F, 0.99F, 3.0F, 0.756F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-10.7466F, 1.356F, 9.6587F, -0.3936F, 0.0F, -1.2916F));

		PartDefinition cr_low1_l_a_r1 = side_crystals.addOrReplaceChild("cr_low1_l_a_r1",
				CubeListBuilder.create().texOffs(42, 165).mirror()
						.addBox(-0.9F, -3.0F, -0.702F, 1.8F, 3.0F, 1.404F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-8.6F, 2.0F, 8.8F, -0.3659F, 0.0F, -1.2793F));

		PartDefinition cr_low0_l_b_r1 = side_crystals.addOrReplaceChild("cr_low0_l_b_r1",
				CubeListBuilder.create().texOffs(117, 165).addBox(-0.495F, -3.0F, -0.378F, 0.99F, 3.0F, 0.756F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-11.176F, 1.2272F, 7.0304F, -0.1953F, 0.0F, -1.2296F));

		PartDefinition cr_low0_l_a_r1 = side_crystals.addOrReplaceChild("cr_low0_l_a_r1",
				CubeListBuilder.create().texOffs(42, 165).mirror()
						.addBox(-0.9F, -4.0F, -0.702F, 1.8F, 4.0F, 1.404F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-8.6F, 2.0F, 6.0F, -0.3659F, 0.0F, -1.2793F));

		PartDefinition cr_rib2_l_b_r1 = side_crystals.addOrReplaceChild("cr_rib2_l_b_r1",
				CubeListBuilder.create().texOffs(105, 165).addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-11.1682F, -7.3009F, 4.1589F, -0.33F, 0.0F, -0.9878F));

		PartDefinition cr_rib2_l_a_r1 = side_crystals.addOrReplaceChild("cr_rib2_l_a_r1",
				CubeListBuilder.create().texOffs(42, 165).mirror()
						.addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-9.0F, -6.0F, 3.4F, -0.2916F, 0.0F, -1.0304F));

		PartDefinition cr_rib1_l_b_r1 = side_crystals.addOrReplaceChild("cr_rib1_l_b_r1",
				CubeListBuilder.create().texOffs(86, 165).addBox(-0.55F, -3.0F, -0.42F, 1.1F, 3.0F, 0.84F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-11.5625F, -7.5375F, 2.2969F, -0.4256F, 0.0F, -1.056F));

		PartDefinition cr_rib1_l_a_r1 = side_crystals.addOrReplaceChild("cr_rib1_l_a_r1",
				CubeListBuilder.create().texOffs(11, 165).mirror()
						.addBox(-1.0F, -4.0F, -0.78F, 2.0F, 4.0F, 1.56F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-9.0F, -6.0F, 1.4F, -0.2916F, 0.0F, -1.0304F));

		PartDefinition cr_rib0_l_b_r1 = side_crystals.addOrReplaceChild("cr_rib0_l_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.55F, -4.0F, -0.42F, 1.1F, 4.0F, 0.84F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-12.1538F, -7.8923F, 0.5038F, -0.1887F, 0.0F, -1.0077F));

		PartDefinition cr_rib0_l_a_r1 = side_crystals.addOrReplaceChild("cr_rib0_l_a_r1",
				CubeListBuilder.create().texOffs(11, 165).addBox(-1.0F, -5.0F, -0.78F, 2.0F, 5.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-9.0F, -6.0F, -0.6F, -0.2916F, 0.0F, -1.0304F));

		PartDefinition cr_sho2_l_b_r1 = side_crystals.addOrReplaceChild("cr_sho2_l_b_r1",
				CubeListBuilder.create().texOffs(86, 165).addBox(-0.605F, -3.0F, -0.462F, 1.21F, 3.0F, 0.924F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-11.734F, -12.8175F, -14.0132F, -0.2056F, 0.0F, -0.7054F));

		PartDefinition cr_sho2_l_a_r1 = side_crystals.addOrReplaceChild("cr_sho2_l_a_r1",
				CubeListBuilder.create().texOffs(235, 155).addBox(-1.1F, -4.0F, -0.858F, 2.2F, 4.0F, 1.716F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-9.8F, -10.4F, -14.4F, -0.1243F, 0.0F, -0.6747F));

		PartDefinition cr_sho1_l_b_r1 = side_crystals.addOrReplaceChild("cr_sho1_l_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.605F, -4.0F, -0.462F, 1.21F, 4.0F, 0.924F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-12.1988F, -13.3985F, -16.0F, 0.141F, 0.0F, -0.6523F));

		PartDefinition cr_sho1_l_a_r1 = side_crystals.addOrReplaceChild("cr_sho1_l_a_r1",
				CubeListBuilder.create().texOffs(235, 155).mirror()
						.addBox(-1.1F, -5.0F, -0.858F, 2.2F, 5.0F, 1.716F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-9.8F, -10.4F, -16.0F, 0.0F, 0.0F, -0.6747F));

		PartDefinition cr_sho0_l_b_r1 = side_crystals.addOrReplaceChild("cr_sho0_l_b_r1",
				CubeListBuilder.create().texOffs(51, 165).addBox(-0.605F, -4.0F, -0.462F, 1.21F, 4.0F, 0.924F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-12.7754F, -14.1193F, -18.1951F, 0.0265F, 0.0F, -0.7284F));

		PartDefinition cr_sho0_l_a_r1 = side_crystals.addOrReplaceChild("cr_sho0_l_a_r1",
				CubeListBuilder.create().texOffs(200, 155).addBox(-1.1F, -6.0F, -0.858F, 2.2F, 6.0F, 1.716F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-9.8F, -10.4F, -17.6F, 0.1243F, 0.0F, -0.6747F));

		PartDefinition front_left_leg = root.addOrReplaceChild("front_left_leg", CubeListBuilder.create(),
				PartPose.offset(-8.2F, -38.0F, -16.4F));

		PartDefinition cr_elb_l_b_r1 = front_left_leg.addOrReplaceChild("cr_elb_l_b_r1",
				CubeListBuilder.create().texOffs(93, 165).addBox(-0.495F, -3.0F, -0.378F, 0.99F, 3.0F, 0.756F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.0022F, 1.3996F, 1.0004F, -0.277F, 0.0F, -1.4122F));

		PartDefinition cr_elb_l_a_r1 = front_left_leg.addOrReplaceChild("cr_elb_l_a_r1",
				CubeListBuilder.create().texOffs(11, 165).mirror()
						.addBox(-0.9F, -4.0F, -0.702F, 1.8F, 4.0F, 1.404F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-3.0F, 2.0F, 0.4F, -0.1937F, 0.0F, -1.3734F));

		PartDefinition st_fupper_b_l_r1 = front_left_leg.addOrReplaceChild("st_fupper_b_l_r1",
				CubeListBuilder.create().texOffs(103, 106).addBox(-2.7F, -12.0F, -3.0F, 5.4F, 12.0F, 6.0F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 12.8F, -0.2F, 0.0357F, 0.0F, -3.1416F));

		PartDefinition st_fupper_a_l_r1 = front_left_leg.addOrReplaceChild("st_fupper_a_l_r1",
				CubeListBuilder.create().texOffs(125, 77).mirror()
						.addBox(-3.4F, -16.0F, -3.8F, 6.8F, 16.0F, 7.6F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, -1.6F, 0.0F, 0.0137F, 0.0F, -3.1416F));

		PartDefinition front_left_lower = front_left_leg.addOrReplaceChild("front_left_lower",
				CubeListBuilder.create().texOffs(13, 143).mirror()
						.addBox(-3.0F, -3.0F, -2.8F, 6.0F, 5.0F, 5.6F, new CubeDeformation(0.0F)).mirror(false)
						.texOffs(122, 155).addBox(-3.8F, -2.4F, -1.8F, 1.0F, 4.0F, 3.6F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 24.0F, -0.6F));

		PartDefinition cr_fkn_l_b_r1 = front_left_lower.addOrReplaceChild("cr_fkn_l_b_r1",
				CubeListBuilder.create().texOffs(93, 165).mirror()
						.addBox(-0.495F, -3.0F, -0.378F, 0.99F, 3.0F, 0.756F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-3.5698F, -1.5698F, -4.9245F, 1.0515F, 0.0F, -0.8578F));

		PartDefinition cr_fkn_l_a_r1 = front_left_lower.addOrReplaceChild("cr_fkn_l_a_r1",
				CubeListBuilder.create().texOffs(11, 165).addBox(-0.9F, -4.0F, -0.702F, 1.8F, 4.0F, 1.404F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.4F, -0.4F, -2.0F, 1.056F, 0.0F, -0.7854F));

		PartDefinition st_fcannon_l_r1 = front_left_lower.addOrReplaceChild("st_fcannon_l_r1",
				CubeListBuilder.create().texOffs(0, 127).addBox(-2.0F, -10.0F, -2.3F, 4.0F, 10.0F, 4.6F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0435F, 0.0F, -3.1416F));

		PartDefinition front_left_hoof = front_left_lower.addOrReplaceChild("front_left_hoof",
				CubeListBuilder.create().texOffs(203, 143)
						.addBox(-2.4F, -2.0F, -2.4F, 4.8F, 4.0F, 4.8F, new CubeDeformation(0.0F)).texOffs(80, 143)
						.addBox(0.1F, 0.8F, -3.0F, 2.7F, 4.0F, 5.8F, new CubeDeformation(0.0F)).texOffs(80, 143)
						.mirror().addBox(-2.8F, 0.8F, -3.0F, 2.7F, 4.0F, 5.8F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offset(0.0F, 9.2F, -0.4F));

		PartDefinition rear_left_leg = root.addOrReplaceChild("rear_left_leg", CubeListBuilder.create(),
				PartPose.offset(-8.8F, -41.0F, 19.0F));

		PartDefinition cr_stif_l_b_r1 = rear_left_leg.addOrReplaceChild("cr_stif_l_b_r1",
				CubeListBuilder.create().texOffs(93, 165).addBox(-0.495F, -3.0F, -0.378F, 0.99F, 3.0F, 0.756F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.4722F, 6.1383F, -2.1383F, -0.2684F, 0.0F, -1.3338F));

		PartDefinition cr_stif_l_a_r1 = rear_left_leg.addOrReplaceChild("cr_stif_l_a_r1",
				CubeListBuilder.create().texOffs(11, 165).mirror()
						.addBox(-0.9F, -4.0F, -0.702F, 1.8F, 4.0F, 1.404F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(-1.6F, 7.0F, -3.0F, -0.2798F, 0.0F, -1.2793F));

		PartDefinition st_rthigh_l_r1 = rear_left_leg.addOrReplaceChild("st_rthigh_l_r1",
				CubeListBuilder.create().texOffs(88, 77).mirror()
						.addBox(-3.6F, -15.0F, -4.6F, 7.2F, 15.0F, 9.2F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, -1.0F, -0.4F, 0.238F, 0.0F, -3.0988F));

		PartDefinition rear_left_lower = rear_left_leg.addOrReplaceChild("rear_left_lower", CubeListBuilder.create(),
				PartPose.offset(-0.6F, 13.0F, -3.8F));

		PartDefinition st_rgaskin_l_r1 = rear_left_lower.addOrReplaceChild("st_rgaskin_l_r1",
				CubeListBuilder.create().texOffs(0, 106).addBox(-2.8F, -15.0F, -3.0F, 5.6F, 15.0F, 6.0F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.489F, 0.0F, 3.075F));

		PartDefinition rear_left_foot = rear_left_lower.addOrReplaceChild("rear_left_foot",
				CubeListBuilder.create().texOffs(38, 143).mirror()
						.addBox(-2.8F, -3.6F, -1.2F, 5.6F, 6.0F, 4.4F, new CubeDeformation(0.0F)).mirror(false)
						.texOffs(122, 155).addBox(-3.6F, -2.6F, -0.8F, 1.0F, 4.0F, 3.2F, new CubeDeformation(0.0F))
						.texOffs(203, 143).addBox(-2.4F, 8.8F, -3.2F, 4.8F, 4.0F, 4.8F, new CubeDeformation(0.0F))
						.texOffs(80, 143).addBox(0.1F, 12.0F, -3.8F, 2.7F, 4.0F, 5.8F, new CubeDeformation(0.0F))
						.texOffs(80, 143).mirror()
						.addBox(-2.8F, 12.0F, -3.8F, 2.7F, 4.0F, 5.8F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offset(0.8F, 12.0F, 6.4F));

		PartDefinition cr_hock_l_b_r1 = rear_left_foot.addOrReplaceChild("cr_hock_l_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.55F, -4.0F, -0.42F, 1.1F, 4.0F, 0.84F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, -3.3478F, 6.6509F, -1.2782F, 0.0F, -0.2688F));

		PartDefinition cr_hock_l_a_r1 = rear_left_foot.addOrReplaceChild("cr_hock_l_a_r1",
				CubeListBuilder.create().texOffs(211, 155).addBox(-1.0F, -5.0F, -0.78F, 2.0F, 5.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 2.8F, -1.2341F, 0.0F, 0.0F));

		PartDefinition st_rcannon_l_r1 = rear_left_foot.addOrReplaceChild("st_rcannon_l_r1",
				CubeListBuilder.create().texOffs(179, 106).addBox(-2.0F, -12.0F, -2.2F, 4.0F, 12.0F, 4.4F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0739F, 0.0F, -3.1416F));

		PartDefinition front_right_leg = root.addOrReplaceChild("front_right_leg", CubeListBuilder.create(),
				PartPose.offset(8.2F, -38.0F, -16.4F));

		PartDefinition cr_elb_r_b_r1 = front_right_leg.addOrReplaceChild("cr_elb_r_b_r1",
				CubeListBuilder.create().texOffs(93, 165).addBox(-0.495F, -3.0F, -0.378F, 0.99F, 3.0F, 0.756F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.0022F, 1.3996F, 1.0004F, -0.049F, 0.0F, 1.3799F));

		PartDefinition cr_elb_r_a_r1 = front_right_leg.addOrReplaceChild("cr_elb_r_a_r1",
				CubeListBuilder.create().texOffs(11, 165).addBox(-0.9F, -4.0F, -0.702F, 1.8F, 4.0F, 1.404F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(3.0F, 2.0F, 0.4F, -0.1937F, 0.0F, 1.3734F));

		PartDefinition st_fupper_b_r_r1 = front_right_leg.addOrReplaceChild("st_fupper_b_r_r1",
				CubeListBuilder.create().texOffs(103, 106).addBox(-2.7F, -12.0F, -3.0F, 5.4F, 12.0F, 6.0F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 12.8F, -0.2F, 0.0357F, 0.0F, -3.1416F));

		PartDefinition st_fupper_a_r_r1 = front_right_leg.addOrReplaceChild("st_fupper_a_r_r1",
				CubeListBuilder.create().texOffs(125, 77).addBox(-3.4F, -16.0F, -3.8F, 6.8F, 16.0F, 7.6F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.6F, 0.0F, 0.0137F, 0.0F, -3.1416F));

		PartDefinition front_right_lower = front_right_leg.addOrReplaceChild("front_right_lower",
				CubeListBuilder.create().texOffs(13, 143)
						.addBox(-3.0F, -3.0F, -2.8F, 6.0F, 5.0F, 5.6F, new CubeDeformation(0.0F)).texOffs(122, 155)
						.mirror().addBox(2.8F, -2.4F, -1.8F, 1.0F, 4.0F, 3.6F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offset(0.0F, 24.0F, -0.6F));

		PartDefinition cr_fkn_r_b_r1 = front_right_lower.addOrReplaceChild("cr_fkn_r_b_r1",
				CubeListBuilder.create().texOffs(93, 165).mirror()
						.addBox(-0.495F, -3.0F, -0.378F, 0.99F, 3.0F, 0.756F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(3.5698F, -1.5698F, -4.9245F, 0.8735F, 0.0F, 0.7659F));

		PartDefinition cr_fkn_r_a_r1 = front_right_lower.addOrReplaceChild("cr_fkn_r_a_r1",
				CubeListBuilder.create().texOffs(11, 165).addBox(-0.9F, -4.0F, -0.702F, 1.8F, 4.0F, 1.404F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.4F, -0.4F, -2.0F, 1.056F, 0.0F, 0.7854F));

		PartDefinition st_fcannon_r_r1 = front_right_lower.addOrReplaceChild("st_fcannon_r_r1",
				CubeListBuilder.create().texOffs(0, 127).addBox(-2.0F, -10.0F, -2.3F, 4.0F, 10.0F, 4.6F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0435F, 0.0F, -3.1416F));

		PartDefinition front_right_hoof = front_right_lower.addOrReplaceChild("front_right_hoof",
				CubeListBuilder.create().texOffs(203, 143)
						.addBox(-2.4F, -2.0F, -2.4F, 4.8F, 4.0F, 4.8F, new CubeDeformation(0.0F)).texOffs(80, 143)
						.addBox(0.1F, 0.8F, -3.0F, 2.7F, 4.0F, 5.8F, new CubeDeformation(0.0F)).texOffs(80, 143)
						.addBox(-2.8F, 0.8F, -3.0F, 2.7F, 4.0F, 5.8F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 9.2F, -0.4F));

		PartDefinition rear_right_leg = root.addOrReplaceChild("rear_right_leg", CubeListBuilder.create(),
				PartPose.offset(8.8F, -41.0F, 19.0F));

		PartDefinition cr_stif_r_b_r1 = rear_right_leg.addOrReplaceChild("cr_stif_r_b_r1",
				CubeListBuilder.create().texOffs(93, 165).addBox(-0.495F, -3.0F, -0.378F, 0.99F, 3.0F, 0.756F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.4722F, 6.1383F, -2.1383F, -0.4168F, 0.0F, 1.2886F));

		PartDefinition cr_stif_r_a_r1 = rear_right_leg.addOrReplaceChild("cr_stif_r_a_r1",
				CubeListBuilder.create().texOffs(11, 165).mirror()
						.addBox(-0.9F, -4.0F, -0.702F, 1.8F, 4.0F, 1.404F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(1.6F, 7.0F, -3.0F, -0.2798F, 0.0F, 1.2793F));

		PartDefinition st_rthigh_r_r1 = rear_right_leg.addOrReplaceChild("st_rthigh_r_r1",
				CubeListBuilder.create().texOffs(88, 77).addBox(-3.6F, -15.0F, -4.6F, 7.2F, 15.0F, 9.2F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -1.0F, -0.4F, 0.238F, 0.0F, 3.0988F));

		PartDefinition rear_right_lower = rear_right_leg.addOrReplaceChild("rear_right_lower", CubeListBuilder.create(),
				PartPose.offset(0.6F, 13.0F, -3.8F));

		PartDefinition st_rgaskin_r_r1 = rear_right_lower.addOrReplaceChild("st_rgaskin_r_r1",
				CubeListBuilder.create().texOffs(0, 106).addBox(-2.8F, -15.0F, -3.0F, 5.6F, 15.0F, 6.0F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.489F, 0.0F, -3.075F));

		PartDefinition rear_right_foot = rear_right_lower.addOrReplaceChild("rear_right_foot", CubeListBuilder.create()
				.texOffs(38, 143).mirror().addBox(-2.8F, -3.6F, -1.2F, 5.6F, 6.0F, 4.4F, new CubeDeformation(0.0F))
				.mirror(false).texOffs(122, 155).mirror()
				.addBox(2.6F, -2.6F, -0.8F, 1.0F, 4.0F, 3.2F, new CubeDeformation(0.0F)).mirror(false).texOffs(203, 143)
				.addBox(-2.4F, 8.8F, -3.2F, 4.8F, 4.0F, 4.8F, new CubeDeformation(0.0F)).texOffs(80, 143).mirror()
				.addBox(0.1F, 12.0F, -3.8F, 2.7F, 4.0F, 5.8F, new CubeDeformation(0.0F)).mirror(false).texOffs(80, 143)
				.mirror().addBox(-2.8F, 12.0F, -3.8F, 2.7F, 4.0F, 5.8F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offset(-0.8F, 12.0F, 6.4F));

		PartDefinition cr_hock_r_b_r1 = rear_right_foot.addOrReplaceChild("cr_hock_r_b_r1",
				CubeListBuilder.create().texOffs(86, 165).mirror()
						.addBox(-0.55F, -4.0F, -0.42F, 1.1F, 4.0F, 0.84F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, -3.3478F, 6.6509F, -1.3041F, 0.0F, -0.2463F));

		PartDefinition cr_hock_r_a_r1 = rear_right_foot.addOrReplaceChild("cr_hock_r_a_r1",
				CubeListBuilder.create().texOffs(211, 155).addBox(-1.0F, -5.0F, -0.78F, 2.0F, 5.0F, 1.56F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.0F, 2.8F, -1.2341F, 0.0F, 0.0F));

		PartDefinition st_rcannon_r_r1 = rear_right_foot.addOrReplaceChild("st_rcannon_r_r1",
				CubeListBuilder.create().texOffs(179, 106).mirror()
						.addBox(-2.0F, -12.0F, -2.2F, 4.0F, 12.0F, 4.4F, new CubeDeformation(0.0F)).mirror(false),
				PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0739F, 0.0F, -3.1416F));

		return LayerDefinition.create(meshdefinition, 256, 256);
	}

	@Override
	public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
			float headPitch) {

	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay,
			float red, float green, float blue, float alpha) {
		root.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}