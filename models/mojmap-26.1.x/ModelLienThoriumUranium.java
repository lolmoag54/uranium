// Made with Blockbench 5.2.3
// Exported for Minecraft version 1.17 or later with Mojang mappings
// Paste this class into your mod and generate all required imports

public class ModelLienThoriumUranium<T extends Entity> extends EntityModel<T> {
	// This layer location should be baked with EntityRendererProvider.Context in
	// the entity renderer and passed into this model's constructor
	public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
			new ResourceLocation("modid", "lienthoriumuranium"), "main");
	private final ModelPart boss;
	private final ModelPart bassin;
	private final ModelPart torse;
	private final ModelPart plastron_g;
	private final ModelPart plastron_d;
	private final ModelPart noyau_fusion;
	private final ModelPart coeur_vert;
	private final ModelPart coeur_bleu;
	private final ModelPart anneau_vert;
	private final ModelPart anneau_bleu;
	private final ModelPart cristaux_noyau;
	private final ModelPart tete_pivot;
	private final ModelPart machoire;
	private final ModelPart debris_corne_g;
	private final ModelPart debris_corne_d;
	private final ModelPart brow_angry_g;
	private final ModelPart brow_angry_d;
	private final ModelPart dos;
	private final ModelPart debris_dos_1;
	private final ModelPart debris_dos_2;
	private final ModelPart debris_dos_3;
	private final ModelPart epaule_g;
	private final ModelPart debris_epaule_g;
	private final ModelPart spikes_epaule_g;
	private final ModelPart bras_g_haut;
	private final ModelPart coude_g;
	private final ModelPart avant_bras_g;
	private final ModelPart canon_uranium;
	private final ModelPart bobines_canon;
	private final ModelPart ailettes_canon;
	private final ModelPart bouche_canon;
	private final ModelPart loc_bouche;
	private final ModelPart epaule_d;
	private final ModelPart debris_epaule_d;
	private final ModelPart spikes_epaule_d;
	private final ModelPart bras_d_haut;
	private final ModelPart coude_d;
	private final ModelPart avant_bras_d;
	private final ModelPart pince_thorium;
	private final ModelPart doigt_haut;
	private final ModelPart doigt_bas;
	private final ModelPart loc_impact;
	private final ModelPart queue_1;
	private final ModelPart queue_2;
	private final ModelPart queue_3;
	private final ModelPart queue_4;
	private final ModelPart queue_5;
	private final ModelPart queue_6;
	private final ModelPart queue_pointe;
	private final ModelPart jambe_av_g;
	private final ModelPart debris_cuisse_av_g;
	private final ModelPart genou_av_g;
	private final ModelPart pied_av_g;
	private final ModelPart jambe_av_d;
	private final ModelPart debris_cuisse_av_d;
	private final ModelPart genou_av_d;
	private final ModelPart pied_av_d;
	private final ModelPart epave;

	public ModelLienThoriumUranium(ModelPart root) {
		this.boss = root.getChild("boss");
		this.bassin = this.boss.getChild("bassin");
		this.torse = this.bassin.getChild("torse");
		this.plastron_g = this.torse.getChild("plastron_g");
		this.plastron_d = this.torse.getChild("plastron_d");
		this.noyau_fusion = this.torse.getChild("noyau_fusion");
		this.coeur_vert = this.noyau_fusion.getChild("coeur_vert");
		this.coeur_bleu = this.noyau_fusion.getChild("coeur_bleu");
		this.anneau_vert = this.noyau_fusion.getChild("anneau_vert");
		this.anneau_bleu = this.noyau_fusion.getChild("anneau_bleu");
		this.cristaux_noyau = this.noyau_fusion.getChild("cristaux_noyau");
		this.tete_pivot = this.torse.getChild("tete_pivot");
		this.machoire = this.tete_pivot.getChild("machoire");
		this.debris_corne_g = this.tete_pivot.getChild("debris_corne_g");
		this.debris_corne_d = this.tete_pivot.getChild("debris_corne_d");
		this.brow_angry_g = this.tete_pivot.getChild("brow_angry_g");
		this.brow_angry_d = this.tete_pivot.getChild("brow_angry_d");
		this.dos = this.torse.getChild("dos");
		this.debris_dos_1 = this.dos.getChild("debris_dos_1");
		this.debris_dos_2 = this.dos.getChild("debris_dos_2");
		this.debris_dos_3 = this.dos.getChild("debris_dos_3");
		this.epaule_g = this.torse.getChild("epaule_g");
		this.debris_epaule_g = this.epaule_g.getChild("debris_epaule_g");
		this.spikes_epaule_g = this.debris_epaule_g.getChild("spikes_epaule_g");
		this.bras_g_haut = this.epaule_g.getChild("bras_g_haut");
		this.coude_g = this.bras_g_haut.getChild("coude_g");
		this.avant_bras_g = this.coude_g.getChild("avant_bras_g");
		this.canon_uranium = this.avant_bras_g.getChild("canon_uranium");
		this.bobines_canon = this.canon_uranium.getChild("bobines_canon");
		this.ailettes_canon = this.canon_uranium.getChild("ailettes_canon");
		this.bouche_canon = this.canon_uranium.getChild("bouche_canon");
		this.loc_bouche = this.bouche_canon.getChild("loc_bouche");
		this.epaule_d = this.torse.getChild("epaule_d");
		this.debris_epaule_d = this.epaule_d.getChild("debris_epaule_d");
		this.spikes_epaule_d = this.debris_epaule_d.getChild("spikes_epaule_d");
		this.bras_d_haut = this.epaule_d.getChild("bras_d_haut");
		this.coude_d = this.bras_d_haut.getChild("coude_d");
		this.avant_bras_d = this.coude_d.getChild("avant_bras_d");
		this.pince_thorium = this.avant_bras_d.getChild("pince_thorium");
		this.doigt_haut = this.pince_thorium.getChild("doigt_haut");
		this.doigt_bas = this.pince_thorium.getChild("doigt_bas");
		this.loc_impact = this.pince_thorium.getChild("loc_impact");
		this.queue_1 = this.bassin.getChild("queue_1");
		this.queue_2 = this.queue_1.getChild("queue_2");
		this.queue_3 = this.queue_2.getChild("queue_3");
		this.queue_4 = this.queue_3.getChild("queue_4");
		this.queue_5 = this.queue_4.getChild("queue_5");
		this.queue_6 = this.queue_5.getChild("queue_6");
		this.queue_pointe = this.queue_6.getChild("queue_pointe");
		this.jambe_av_g = this.boss.getChild("jambe_av_g");
		this.debris_cuisse_av_g = this.jambe_av_g.getChild("debris_cuisse_av_g");
		this.genou_av_g = this.jambe_av_g.getChild("genou_av_g");
		this.pied_av_g = this.genou_av_g.getChild("pied_av_g");
		this.jambe_av_d = this.boss.getChild("jambe_av_d");
		this.debris_cuisse_av_d = this.jambe_av_d.getChild("debris_cuisse_av_d");
		this.genou_av_d = this.jambe_av_d.getChild("genou_av_d");
		this.pied_av_d = this.genou_av_d.getChild("pied_av_d");
		this.epave = this.boss.getChild("epave");
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition partdefinition = meshdefinition.getRoot();

		PartDefinition boss = partdefinition.addOrReplaceChild("boss", CubeListBuilder.create(),
				PartPose.offset(0.0F, 16.6038F, 0.0F));

		PartDefinition bassin = boss.addOrReplaceChild("bassin", CubeListBuilder.create().texOffs(264, 8)
				.addBox(-8.3851F, -2.1132F, -4.7336F, 16.7703F, 4.9308F, 9.4671F, new CubeDeformation(0.0F))
				.texOffs(264, 8)
				.addBox(-8.9092F, -1.4088F, -5.4098F, 17.8184F, 2.1132F, 10.8195F, new CubeDeformation(0.0F))
				.texOffs(8, 8).addBox(-2.8824F, -3.522F, -5.7479F, 5.7648F, 8.4528F, 1.6906F, new CubeDeformation(0.0F))
				.texOffs(8, 8)
				.addBox(-2.3583F, -2.4654F, -6.4241F, 4.7166F, 6.3396F, 1.3524F, new CubeDeformation(0.0F))
				.texOffs(8, 8)
				.addBox(-11.1365F, -1.4088F, -2.7049F, 0.6551F, 3.522F, 1.3524F, new CubeDeformation(0.0F))
				.texOffs(8, 8).addBox(10.4814F, -1.4088F, -2.7049F, 0.6551F, 3.522F, 1.3524F, new CubeDeformation(0.0F))
				.texOffs(8, 136)
				.addBox(-11.1365F, 1.4088F, -4.7336F, 1.9653F, 4.9308F, 9.4671F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(9.1713F, 1.4088F, -4.7336F, 1.9653F, 4.9308F, 9.4671F, new CubeDeformation(0.0F))
				.texOffs(264, 8)
				.addBox(-3.1444F, -1.4088F, 4.7336F, 6.2889F, 2.8176F, 1.0143F, new CubeDeformation(0.0F))
				.texOffs(8, 136)
				.addBox(-10.7435F, -2.1132F, -6.086F, 2.8824F, 7.044F, 10.1433F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(7.8611F, -2.1132F, -6.086F, 2.8824F, 7.044F, 10.1433F, new CubeDeformation(0.0F))
				.texOffs(264, 136)
				.addBox(-11.0055F, -0.7044F, -2.0287F, 0.262F, 4.2264F, 4.7336F, new CubeDeformation(0.0F))
				.texOffs(264, 136).addBox(10.7435F, -0.7044F, -2.0287F, 0.262F, 4.2264F, 4.7336F,
						new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -21.1319F, 0.0F));

		PartDefinition torse = bassin.addOrReplaceChild("torse", CubeListBuilder.create().texOffs(264, 8)
				.addBox(-6.4657F, -17.6099F, -4.2196F, 12.9315F, 17.6099F, 8.4392F, new CubeDeformation(0.0F))
				.texOffs(8, 8).addBox(-4.6184F, -3.522F, -5.1934F, 9.2368F, 4.9308F, 0.9738F, new CubeDeformation(0.0F))
				.texOffs(8, 136)
				.addBox(-7.6973F, -15.4967F, -2.5967F, 1.2316F, 12.6792F, 5.1934F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(6.4657F, -15.4967F, -2.5967F, 1.2316F, 12.6792F, 5.1934F, new CubeDeformation(0.0F))
				.texOffs(8, 136)
				.addBox(-10.4683F, -18.3143F, -3.895F, 4.0026F, 4.9308F, 7.7901F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(6.4657F, -18.3143F, -3.895F, 4.0026F, 4.9308F, 7.7901F, new CubeDeformation(0.0F))
				.texOffs(8, 136)
				.addBox(-8.621F, -18.3143F, -4.5442F, 2.4631F, 2.1132F, 9.0884F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(6.1578F, -18.3143F, -4.5442F, 2.4631F, 2.1132F, 9.0884F, new CubeDeformation(0.0F))
				.texOffs(776, 392)
				.addBox(-6.1578F, -3.1698F, 4.5442F, 6.1578F, 1.0566F, 0.9738F, new CubeDeformation(0.0F))
				.texOffs(776, 8).addBox(0.0F, -3.1698F, 4.5442F, 6.1578F, 1.0566F, 0.9738F, new CubeDeformation(0.0F))
				.texOffs(776, 392)
				.addBox(-6.1578F, -6.3396F, 4.5442F, 6.1578F, 1.0566F, 0.9738F, new CubeDeformation(0.0F))
				.texOffs(776, 8).addBox(0.0F, -6.3396F, 4.5442F, 6.1578F, 1.0566F, 0.9738F, new CubeDeformation(0.0F))
				.texOffs(776, 392)
				.addBox(-6.1578F, -9.5094F, 4.5442F, 6.1578F, 1.0566F, 0.9738F, new CubeDeformation(0.0F))
				.texOffs(776, 8).addBox(0.0F, -9.5094F, 4.5442F, 6.1578F, 1.0566F, 0.9738F, new CubeDeformation(0.0F))
				.texOffs(776, 392)
				.addBox(-6.1578F, -12.6792F, 4.5442F, 6.1578F, 1.0566F, 0.9738F, new CubeDeformation(0.0F))
				.texOffs(776, 8).addBox(0.0F, -12.6792F, 4.5442F, 6.1578F, 1.0566F, 0.9738F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-10.566F, -26.4149F, -3.1698F, 1.4088F, 3.8742F, 6.3396F, new CubeDeformation(0.0F))
				.texOffs(364, 224).addBox(-10.7773F, -25.3583F, -0.7044F, 0.3874F, 1.761F, 1.4088F,
						new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -2.1132F, 0.0F));

		PartDefinition plastron_g = torse.addOrReplaceChild("plastron_g", CubeListBuilder.create().texOffs(8, 136)
				.addBox(0.9747F, -6.3396F, -1.2364F, 2.1552F, 12.6792F, 2.2721F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(0.9747F, -6.3396F, -1.5609F, 0.6158F, 12.6792F, 0.6492F, new CubeDeformation(0.0F))
				.texOffs(8, 8).addBox(1.8984F, -4.2264F, -1.5609F, 0.6158F, 8.4528F, 0.6492F, new CubeDeformation(0.0F))
				.texOffs(8, 8).addBox(1.2826F, -0.3522F, -1.8855F, 5.5421F, 0.7044F, 0.6492F, new CubeDeformation(0.0F))
				.texOffs(520, 8).addBox(1.761F, -0.2818F, -1.9899F, 4.5786F, 0.5283F, 0.088F,
						new CubeDeformation(0.0F)),
				PartPose.offset(-7.7484F, -9.1572F, -4.9308F));

		PartDefinition plastron_d = torse.addOrReplaceChild("plastron_d",
				CubeListBuilder.create().texOffs(264, 264)
						.addBox(-3.13F, -6.3396F, -1.2364F, 2.1552F, 12.6792F, 2.2721F, new CubeDeformation(0.0F))
						.texOffs(520, 8)
						.addBox(-1.5905F, -6.3396F, -1.5609F, 0.6158F, 12.6792F, 0.6492F, new CubeDeformation(0.0F))
						.texOffs(8, 8)
						.addBox(-2.5142F, -4.2264F, -1.5609F, 0.6158F, 8.4528F, 0.6492F, new CubeDeformation(0.0F))
						.texOffs(8, 8)
						.addBox(-6.8247F, -0.3522F, -1.8855F, 5.5421F, 0.7044F, 0.6492F, new CubeDeformation(0.0F))
						.texOffs(520, 8).addBox(-6.3396F, -0.2818F, -1.9899F, 4.5786F, 0.5283F, 0.088F,
								new CubeDeformation(0.0F)),
				PartPose.offset(7.7484F, -9.1572F, -4.9308F));

		PartDefinition noyau_fusion = torse.addOrReplaceChild("noyau_fusion", CubeListBuilder.create().texOffs(8, 136)
				.addBox(-8.2767F, -3.5911F, -2.6415F, 2.4062F, 3.5911F, 1.761F, new CubeDeformation(0.0F))
				.texOffs(8, 136).addBox(-7.457F, -6.471F, -2.6415F, 3.3946F, 3.6439F, 1.761F, new CubeDeformation(0.0F))
				.texOffs(8, 136)
				.addBox(-5.1604F, -8.0692F, -2.6415F, 3.7105F, 2.975F, 1.761F, new CubeDeformation(0.0F))
				.texOffs(264, 8)
				.addBox(-1.8417F, -8.0692F, -2.6415F, 3.6835F, 1.7168F, 1.761F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(1.4499F, -8.0692F, -2.6415F, 3.7105F, 2.975F, 1.761F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(4.0625F, -6.471F, -2.6415F, 3.3946F, 3.6439F, 1.761F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(5.8704F, -3.5911F, -2.6415F, 2.4062F, 3.5911F, 1.761F, new CubeDeformation(0.0F))
				.texOffs(264, 264).addBox(5.8704F, 0.0F, -2.6415F, 2.4062F, 3.5911F, 1.761F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(4.0625F, 2.827F, -2.6415F, 3.3946F, 3.6439F, 1.761F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(1.4499F, 5.0942F, -2.6415F, 3.7105F, 2.975F, 1.761F, new CubeDeformation(0.0F)).texOffs(264, 8)
				.addBox(-1.8417F, 6.3523F, -2.6415F, 3.6835F, 1.7168F, 1.761F, new CubeDeformation(0.0F))
				.texOffs(8, 136).addBox(-5.1604F, 5.0942F, -2.6415F, 3.7105F, 2.975F, 1.761F, new CubeDeformation(0.0F))
				.texOffs(8, 136).addBox(-7.457F, 2.827F, -2.6415F, 3.3946F, 3.6439F, 1.761F, new CubeDeformation(0.0F))
				.texOffs(8, 136).addBox(-8.2767F, 0.0F, -2.6415F, 2.4062F, 3.5911F, 1.761F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -9.1572F, -6.3396F));

		PartDefinition coeur_vert = noyau_fusion
				.addOrReplaceChild(
						"coeur_vert", CubeListBuilder.create().texOffs(798, 150)
								.addBox(4.3105F, 0.7044F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(798, 150)
								.addBox(4.3105F, -0.7044F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(798, 150)
								.addBox(4.3105F, -2.1132F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(812, 156)
								.addBox(3.0789F, 2.1132F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(798, 150)
								.addBox(3.0789F, 2.1132F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(819, 159)
								.addBox(3.0789F, 0.7044F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(802, 152)
								.addBox(3.0789F, 0.7044F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(826, 162)
								.addBox(3.0789F, -0.7044F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(821, 160)
								.addBox(3.0789F, -0.7044F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(804, 153)
								.addBox(3.0789F, -0.7044F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(819, 159)
								.addBox(3.0789F, -2.1132F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(802, 152)
								.addBox(3.0789F, -2.1132F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(812, 156)
								.addBox(3.0789F, -3.522F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(798, 150)
								.addBox(3.0789F, -3.522F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(812, 156)
								.addBox(1.8474F, 3.522F, -1.5119F, 1.2316F, 1.4088F, 0.7141F, new CubeDeformation(0.0F))
								.texOffs(798, 150)
								.addBox(1.8474F, 3.522F, -0.7978F, 1.2316F, 1.4088F, 0.7141F, new CubeDeformation(0.0F))
								.texOffs(829, 164)
								.addBox(1.8474F, 2.1132F, -2.226F, 1.2316F, 1.4088F, 0.7141F, new CubeDeformation(0.0F))
								.texOffs(823, 161)
								.addBox(1.8474F, 2.1132F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(806, 153)
								.addBox(1.8474F, 2.1132F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(839, 168)
								.addBox(1.8474F, 0.7044F, -2.226F, 1.2316F, 1.4088F, 0.7141F, new CubeDeformation(0.0F))
								.texOffs(832, 165)
								.addBox(1.8474F, 0.7044F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(844, 170)
								.addBox(1.8474F, -0.7044F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(835, 166)
								.addBox(1.8474F, -0.7044F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(839, 168)
								.addBox(1.8474F, -2.1132F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(832, 165)
								.addBox(1.8474F, -2.1132F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(829, 164)
								.addBox(1.8474F, -3.522F, -2.226F, 1.2316F, 1.4088F, 0.7141F, new CubeDeformation(0.0F))
								.texOffs(823, 161)
								.addBox(1.8474F, -3.522F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(806, 153)
								.addBox(1.8474F, -3.522F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(812, 156)
								.addBox(1.8474F, -4.9308F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(798, 150)
								.addBox(1.8474F, -4.9308F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(798, 150)
								.addBox(0.6158F, 4.9308F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(818, 159)
								.addBox(0.6158F, 3.522F, -1.5119F, 1.2316F, 1.4088F, 0.7141F, new CubeDeformation(0.0F))
								.texOffs(802, 152)
								.addBox(0.6158F, 3.522F, -0.7978F, 1.2316F, 1.4088F, 0.7141F, new CubeDeformation(0.0F))
								.texOffs(839, 168)
								.addBox(0.6158F, 2.1132F, -2.226F, 1.2316F, 1.4088F, 0.7141F, new CubeDeformation(0.0F))
								.texOffs(831, 165)
								.addBox(0.6158F, 2.1132F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(834, 166)
								.addBox(0.6158F, 0.7044F, -2.94F, 1.2316F, 1.4088F, 0.7141F, new CubeDeformation(0.0F))
								.texOffs(855, 175)
								.addBox(0.6158F, 0.7044F, -2.226F, 1.2316F, 1.4088F, 0.7141F, new CubeDeformation(0.0F))
								.texOffs(838, 168)
								.addBox(0.6158F, -0.7044F, -2.94F, 1.2316F, 1.4088F, 0.7141F, new CubeDeformation(0.0F))
								.texOffs(864, 179)
								.addBox(0.6158F, -0.7044F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(834, 166)
								.addBox(0.6158F, -2.1132F, -2.94F, 1.2316F, 1.4088F, 0.7141F, new CubeDeformation(0.0F))
								.texOffs(855, 175)
								.addBox(0.6158F, -2.1132F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(839, 168)
								.addBox(0.6158F, -3.522F, -2.226F, 1.2316F, 1.4088F, 0.7141F, new CubeDeformation(0.0F))
								.texOffs(831, 165)
								.addBox(0.6158F, -3.522F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(818, 159)
								.addBox(0.6158F, -4.9308F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(802, 152)
								.addBox(0.6158F, -4.9308F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(798, 150)
								.addBox(0.6158F, -6.3396F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(286, 150)
								.addBox(-0.6158F, 4.9308F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(313, 162)
								.addBox(-0.6158F, 3.522F, -2.226F, 1.2316F, 1.4088F, 0.7141F, new CubeDeformation(0.0F))
								.texOffs(308, 160)
								.addBox(-0.6158F, 3.522F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(291, 152)
								.addBox(-0.6158F, 3.522F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(331, 170)
								.addBox(-0.6158F, 2.1132F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(323, 166)
								.addBox(-0.6158F, 2.1132F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(326, 168)
								.addBox(-0.6158F, 0.7044F, -2.94F, 1.2316F, 1.4088F, 0.7141F, new CubeDeformation(0.0F))
								.texOffs(351, 179)
								.addBox(-0.6158F, 0.7044F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(330, 169)
								.addBox(-0.6158F, -0.7044F, -2.94F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(371, 188)
								.addBox(-0.6158F, -0.7044F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(326, 168)
								.addBox(-0.6158F, -2.1132F, -2.94F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(351, 179)
								.addBox(-0.6158F, -2.1132F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(331, 170)
								.addBox(-0.6158F, -3.522F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(323, 166)
								.addBox(-0.6158F, -3.522F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(313, 162)
								.addBox(-0.6158F, -4.9308F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(308, 160)
								.addBox(-0.6158F, -4.9308F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(291, 152)
								.addBox(-0.6158F, -4.9308F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(286, 150)
								.addBox(-0.6158F, -6.3396F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(286, 150)
								.addBox(-1.8474F, 4.9308F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(306, 159)
								.addBox(-1.8474F, 3.522F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(290, 152)
								.addBox(-1.8474F, 3.522F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(327, 168)
								.addBox(-1.8474F, 2.1132F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(319, 165)
								.addBox(-1.8474F, 2.1132F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(322, 166)
								.addBox(-1.8474F, 0.7044F, -2.94F, 1.2316F, 1.4088F, 0.7141F, new CubeDeformation(0.0F))
								.texOffs(343, 175)
								.addBox(-1.8474F, 0.7044F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(326, 168)
								.addBox(-1.8474F, -0.7044F, -2.94F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(352, 179)
								.addBox(-1.8474F, -0.7044F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(322, 166)
								.addBox(-1.8474F, -2.1132F, -2.94F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(343, 175)
								.addBox(-1.8474F, -2.1132F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(327, 168)
								.addBox(-1.8474F, -3.522F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(319, 165)
								.addBox(-1.8474F, -3.522F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(306, 159)
								.addBox(-1.8474F, -4.9308F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(290, 152)
								.addBox(-1.8474F, -4.9308F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(286, 150)
								.addBox(-1.8474F, -6.3396F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(300, 156)
								.addBox(-3.0789F, 3.522F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(286, 150)
								.addBox(-3.0789F, 3.522F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(317, 164)
								.addBox(-3.0789F, 2.1132F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(311, 161)
								.addBox(-3.0789F, 2.1132F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(294, 153)
								.addBox(-3.0789F, 2.1132F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(327, 168)
								.addBox(-3.0789F, 0.7044F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(320, 165)
								.addBox(-3.0789F, 0.7044F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(332, 170)
								.addBox(-3.0789F, -0.7044F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(323, 166)
								.addBox(-3.0789F, -0.7044F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(327, 168)
								.addBox(-3.0789F, -2.1132F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(320, 165)
								.addBox(-3.0789F, -2.1132F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(317, 164)
								.addBox(-3.0789F, -3.522F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(311, 161)
								.addBox(-3.0789F, -3.522F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(294, 153)
								.addBox(-3.0789F, -3.522F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(300, 156)
								.addBox(-3.0789F, -4.9308F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(286, 150)
								.addBox(-3.0789F, -4.9308F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(300, 156)
								.addBox(-4.3105F, 2.1132F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(286, 150)
								.addBox(-4.3105F, 2.1132F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(307, 159)
								.addBox(-4.3105F, 0.7044F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(290, 152)
								.addBox(-4.3105F, 0.7044F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(314, 162)
								.addBox(-4.3105F, -0.7044F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(309, 160)
								.addBox(-4.3105F, -0.7044F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(292, 153)
								.addBox(-4.3105F, -0.7044F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(307, 159)
								.addBox(-4.3105F, -2.1132F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(290, 152)
								.addBox(-4.3105F, -2.1132F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(300, 156)
								.addBox(-4.3105F, -3.522F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(286, 150)
								.addBox(-4.3105F, -3.522F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(286, 150)
								.addBox(-5.5421F, 0.7044F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(286, 150)
								.addBox(-5.5421F, -0.7044F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(286, 150)
								.addBox(-5.5421F, -2.1132F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(364, 224)
								.addBox(-4.6184F, -1.761F, -2.4045F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(-1.8474F, -5.283F, -2.4045F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(-4.0026F, 2.8176F, -2.226F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(364, 224)
								.addBox(-3.3868F, -3.8742F, -2.7615F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(-0.6158F, -0.7044F, -3.4756F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(4.6184F, -1.4088F, -1.6904F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(364, 224)
								.addBox(1.5395F, -5.6352F, -2.0474F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8).addBox(3.6947F, 2.1132F, -1.8689F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F)),
						PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition coeur_bleu = noyau_fusion
				.addOrReplaceChild(
						"coeur_bleu", CubeListBuilder.create().texOffs(811, 156)
								.addBox(1.8474F, 0.7044F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(813, 157)
								.addBox(1.8474F, -0.7044F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(811, 156)
								.addBox(1.8474F, -2.1132F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(811, 156)
								.addBox(0.6158F, 2.1132F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(843, 170)
								.addBox(0.6158F, 0.7044F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(817, 159)
								.addBox(0.6158F, 0.7044F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(848, 172)
								.addBox(0.6158F, -0.7044F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(820, 160)
								.addBox(0.6158F, -0.7044F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(843, 170)
								.addBox(0.6158F, -2.1132F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(817, 159)
								.addBox(0.6158F, -2.1132F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(811, 156)
								.addBox(0.6158F, -3.522F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(301, 157)
								.addBox(-0.6158F, 2.1132F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(336, 172)
								.addBox(-0.6158F, 0.7044F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(308, 160)
								.addBox(-0.6158F, 0.7044F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(343, 175)
								.addBox(-0.6158F, -0.7044F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(310, 161)
								.addBox(-0.6158F, -0.7044F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(336, 172)
								.addBox(-0.6158F, -2.1132F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(308, 160)
								.addBox(-0.6158F, -2.1132F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(301, 157)
								.addBox(-0.6158F, -3.522F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(299, 156)
								.addBox(-1.8474F, 2.1132F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(331, 170)
								.addBox(-1.8474F, 0.7044F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(305, 159)
								.addBox(-1.8474F, 0.7044F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(336, 172)
								.addBox(-1.8474F, -0.7044F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(308, 160)
								.addBox(-1.8474F, -0.7044F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(331, 170)
								.addBox(-1.8474F, -2.1132F, -1.5119F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(305, 159)
								.addBox(-1.8474F, -2.1132F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(299, 156)
								.addBox(-1.8474F, -3.522F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(299, 156)
								.addBox(-3.0789F, 0.7044F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(301, 157)
								.addBox(-3.0789F, -0.7044F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(299, 156)
								.addBox(-3.0789F, -2.1132F, -0.7978F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(3.3868F, -2.1132F, -2.4045F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(364, 224)
								.addBox(0.9237F, 3.8742F, -2.4045F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(2.771F, -4.2264F, -2.226F, 1.2316F, 1.4088F, 0.7141F, new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(2.1552F, 2.1132F, -2.583F, 1.2316F, 1.4088F, 0.7141F, new CubeDeformation(0.0F))
								.texOffs(364, 224)
								.addBox(-5.5421F, 0.3522F, -1.6904F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(-2.771F, 4.2264F, -2.0474F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8).addBox(-4.9263F, -3.522F, -1.8689F, 1.2316F, 1.4088F, 0.7141F,
										new CubeDeformation(0.0F)),
						PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition anneau_vert = noyau_fusion.addOrReplaceChild("anneau_vert",
				CubeListBuilder.create().texOffs(520, 136)
						.addBox(-7.3894F, -0.7044F, -2.0997F, 1.5395F, 1.761F, 1.6229F, new CubeDeformation(0.0F))
						.texOffs(520, 136)
						.addBox(-5.5421F, -6.3396F, -2.0997F, 1.5395F, 1.761F, 1.6229F, new CubeDeformation(0.0F))
						.texOffs(520, 136)
						.addBox(-0.6158F, -8.4528F, -2.0997F, 1.5395F, 1.761F, 1.6229F, new CubeDeformation(0.0F))
						.texOffs(520, 136)
						.addBox(4.3105F, -6.3396F, -2.0997F, 1.5395F, 1.761F, 1.6229F, new CubeDeformation(0.0F))
						.texOffs(520, 136)
						.addBox(6.1578F, -0.7044F, -2.0997F, 1.5395F, 1.761F, 1.6229F, new CubeDeformation(0.0F))
						.texOffs(520, 136)
						.addBox(4.3105F, 4.9308F, -2.0997F, 1.5395F, 1.761F, 1.6229F, new CubeDeformation(0.0F))
						.texOffs(520, 136)
						.addBox(-0.6158F, 7.044F, -2.0997F, 1.5395F, 1.761F, 1.6229F, new CubeDeformation(0.0F))
						.texOffs(520, 136).addBox(-5.5421F, 4.9308F, -2.0997F, 1.5395F, 1.761F, 1.6229F,
								new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition anneau_bleu = noyau_fusion.addOrReplaceChild("anneau_bleu",
				CubeListBuilder.create().texOffs(776, 136)
						.addBox(-8.621F, -4.5786F, -3.398F, 1.2316F, 1.4088F, 1.2983F, new CubeDeformation(0.0F))
						.texOffs(776, 136)
						.addBox(-4.0026F, -9.8616F, -3.398F, 1.2316F, 1.4088F, 1.2983F, new CubeDeformation(0.0F))
						.texOffs(776, 136)
						.addBox(2.771F, -9.8616F, -3.398F, 1.2316F, 1.4088F, 1.2983F, new CubeDeformation(0.0F))
						.texOffs(776, 136)
						.addBox(7.3894F, -4.5786F, -3.398F, 1.2316F, 1.4088F, 1.2983F, new CubeDeformation(0.0F))
						.texOffs(776, 136)
						.addBox(7.3894F, 3.1698F, -3.398F, 1.2316F, 1.4088F, 1.2983F, new CubeDeformation(0.0F))
						.texOffs(776, 136)
						.addBox(2.771F, 8.4528F, -3.398F, 1.2316F, 1.4088F, 1.2983F, new CubeDeformation(0.0F))
						.texOffs(776, 136)
						.addBox(-4.0026F, 8.4528F, -3.398F, 1.2316F, 1.4088F, 1.2983F, new CubeDeformation(0.0F))
						.texOffs(776, 136).addBox(-8.621F, 3.1698F, -3.398F, 1.2316F, 1.4088F, 1.2983F,
								new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cristaux_noyau = noyau_fusion.addOrReplaceChild("cristaux_noyau", CubeListBuilder.create(),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cristal_noyau_2_r1 = cristaux_noyau.addOrReplaceChild("cristal_noyau_2_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.6158F, -2.1132F, -0.6492F, 1.2316F, 4.2264F,
						1.2983F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 7.7484F, -0.8013F, -0.1745F, 0.0F, 0.0F));

		PartDefinition cristal_noyau_1_r1 = cristaux_noyau.addOrReplaceChild("cristal_noyau_1_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.6158F, -2.1132F, -0.6492F, 1.2316F, 4.2264F,
						1.2983F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -7.7484F, -0.8013F, -0.1745F, 0.0F, 0.0F));

		PartDefinition tete_pivot = torse
				.addOrReplaceChild(
						"tete_pivot", CubeListBuilder.create().texOffs(264, 8)
								.addBox(-2.7612F, -5.8178F, -1.0854F, 5.5225F, 9.9253F, 3.153F,
										new CubeDeformation(0.0F))
								.texOffs(264, 8)
								.addBox(-7.4948F, -12.4187F, -3.3587F, 14.9896F, 4.4852F, 7.3978F,
										new CubeDeformation(0.0F))
								.texOffs(264, 8)
								.addBox(-7.8893F, -17.117F, -4.5744F, 15.7785F, 5.7559F, 8.0366F,
										new CubeDeformation(0.0F))
								.texOffs(264, 8)
								.addBox(-6.7059F, -20.5445F, -5.5428F, 13.4117F, 4.5332F, 7.7893F,
										new CubeDeformation(0.0F))
								.texOffs(264, 8)
								.addBox(-4.7336F, -22.7494F, -5.1924F, 9.4671F, 3.1183F, 5.9759F,
										new CubeDeformation(0.0F))
								.texOffs(264, 264)
								.addBox(0.3945F, -17.0862F, -8.4827F, 7.4948F, 3.0256F, 3.6027F,
										new CubeDeformation(0.0F))
								.texOffs(8, 136)
								.addBox(-7.8893F, -17.0862F, -8.4827F, 7.4948F, 3.0256F, 3.6027F,
										new CubeDeformation(0.0F))
								.texOffs(264, 8)
								.addBox(-1.5779F, -15.6678F, -8.754F, 3.1557F, 2.6341F, 3.6508F,
										new CubeDeformation(0.0F))
								.texOffs(264, 8)
								.addBox(-5.128F, -20.7096F, -7.1089F, 10.256F, 4.8906F, 0.9892F,
										new CubeDeformation(0.0F))
								.texOffs(264, 8)
								.addBox(-0.9862F, -21.3965F, -8.1873F, 1.9723F, 6.5047F, 1.1884F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(-6.7059F, -14.349F, -8.0981F, 5.5225F, 3.4206F, 1.9646F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(1.1834F, -14.349F, -8.0981F, 5.5225F, 3.4206F, 1.9646F,
										new CubeDeformation(0.0F))
								.texOffs(264, 136)
								.addBox(-5.7592F, -13.2384F, -8.5802F, 3.6291F, 1.2961F, 0.1985F,
										new CubeDeformation(0.0F))
								.texOffs(776, 136)
								.addBox(2.1301F, -13.2384F, -8.5802F, 3.6291F, 1.2961F, 0.1985F,
										new CubeDeformation(0.0F))
								.texOffs(264, 8)
								.addBox(-3.1557F, -12.3434F, -9.7672F, 6.3114F, 4.0044F, 3.4826F,
										new CubeDeformation(0.0F))
								.texOffs(264, 8)
								.addBox(-2.1695F, -11.2238F, -10.077F, 1.1834F, 1.3332F, 1.1478F,
										new CubeDeformation(0.0F))
								.texOffs(264, 8)
								.addBox(0.9862F, -11.2238F, -10.077F, 1.1834F, 1.3332F, 1.1478F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(-4.3391F, -9.6027F, -9.1594F, 8.6782F, 2.9776F, 3.2112F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(-4.3391F, -7.8374F, -8.0879F, 8.6782F, 3.4652F, 3.9462F,
										new CubeDeformation(0.0F))
								.texOffs(8, 136)
								.addBox(-6.3114F, -8.8127F, -6.7211F, 2.3668F, 5.8624F, 4.0493F,
										new CubeDeformation(0.0F))
								.texOffs(264, 264)
								.addBox(3.9446F, -8.8127F, -6.7211F, 2.3668F, 5.8624F, 4.0493F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(-2.3668F, -5.0006F, -7.7274F, 4.7336F, 3.5648F, 3.1391F,
										new CubeDeformation(0.0F))
								.texOffs(354, 232)
								.addBox(-3.9446F, -7.1128F, -8.5515F, 7.8893F, 2.2014F, 0.1271F,
										new CubeDeformation(0.0F))
								.texOffs(8, 136)
								.addBox(-8.6782F, -13.8064F, -7.5143F, 2.3668F, 4.396F, 3.4345F,
										new CubeDeformation(0.0F))
								.texOffs(264, 264)
								.addBox(6.3114F, -13.8064F, -7.5143F, 2.3668F, 4.396F, 3.4345F,
										new CubeDeformation(0.0F))
								.texOffs(8, 136)
								.addBox(-9.0726F, -11.9999F, -8.5411F, 2.3668F, 2.3182F, 2.6961F,
										new CubeDeformation(0.0F))
								.texOffs(264, 264)
								.addBox(6.7059F, -11.9999F, -8.5411F, 2.3668F, 2.3182F, 2.6961F,
										new CubeDeformation(0.0F))
								.texOffs(776, 264)
								.addBox(-8.6782F, -16.6843F, -3.4959F, 4.3391F, 4.396F, 3.4345F,
										new CubeDeformation(0.0F))
								.texOffs(776, 264)
								.addBox(4.3391F, -16.6843F, -3.4959F, 4.3391F, 4.396F, 3.4345F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(-8.4809F, -17.172F, -2.5206F, 0.9862F, 6.3536F, 3.1941F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(7.4948F, -17.172F, -2.5206F, 0.9862F, 6.3536F, 3.1941F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(-4.3391F, -17.7574F, -7.6206F, 1.1834F, 1.0076F, 0.1147F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(3.1557F, -17.7574F, -7.6206F, 1.1834F, 1.0076F, 0.1147F,
										new CubeDeformation(0.0F))
								.texOffs(776, 264)
								.addBox(2.888F, -8.0565F, -9.1386F, 1.0566F, 2.5358F, 0.7748F,
										new CubeDeformation(0.0F))
								.texOffs(776, 264)
								.addBox(1.3454F, -8.0565F, -9.1386F, 1.0566F, 2.5358F, 0.7748F,
										new CubeDeformation(0.0F))
								.texOffs(776, 264)
								.addBox(-0.1972F, -8.0565F, -9.1386F, 1.0566F, 2.5358F, 0.7748F,
										new CubeDeformation(0.0F))
								.texOffs(776, 264)
								.addBox(-1.7399F, -8.0565F, -9.1386F, 1.0566F, 2.5358F, 0.7748F,
										new CubeDeformation(0.0F))
								.texOffs(776, 264)
								.addBox(-3.2825F, -8.0565F, -9.1386F, 1.0566F, 2.5358F, 0.7748F,
										new CubeDeformation(0.0F))
								.texOffs(776, 264)
								.addBox(-4.8251F, -8.0565F, -9.1386F, 1.0566F, 2.5358F, 0.7748F,
										new CubeDeformation(0.0F))
								.texOffs(264, 8)
								.addBox(-5.9169F, -17.6767F, 3.8434F, 11.8339F, 5.2821F, 0.9411F,
										new CubeDeformation(0.0F))
								.texOffs(264, 8)
								.addBox(-4.7336F, -21.5439F, 2.8269F, 9.4671F, 4.1075F, 1.0854F,
										new CubeDeformation(0.0F))
								.texOffs(264, 8)
								.addBox(-5.128F, -12.7312F, 4.5679F, 10.256F, 4.6192F, 2.0161F,
										new CubeDeformation(0.0F))
								.texOffs(264, 8)
								.addBox(-3.9446F, -8.864F, 5.5638F, 7.8893F, 4.0079F, 1.8924F,
										new CubeDeformation(0.0F))
								.texOffs(264, 8)
								.addBox(-2.7612F, -5.7318F, 6.3159F, 5.5225F, 3.7641F, 1.525F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(-0.71F, -14.2732F, 6.1305F, 1.4201F, 7.5591F, 0.0654F,
										new CubeDeformation(0.0F))
								.texOffs(364, 230)
								.addBox(-0.4339F, -13.519F, 7.1004F, 0.8678F, 6.2884F, -0.5734F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(-3.5502F, -14.7053F, 5.3044F, 7.1003F, 0.939F, 0.2027F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(-3.5502F, -16.4671F, 5.0881F, 7.1003F, 0.939F, 0.2027F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(-3.5502F, -18.229F, 4.8717F, 7.1003F, 0.939F, 0.2027F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(-4.3785F, -13.2458F, -8.5598F, 0.7495F, 1.3408F, -0.0851F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(3.6291F, -13.2458F, -8.5598F, 0.7495F, 1.3408F, -0.0851F,
										new CubeDeformation(0.0F))
								.texOffs(8, 392)
								.addBox(-5.8465F, -5.4793F, -9.6708F, 1.4792F, 3.0118F, 1.1205F,
										new CubeDeformation(0.0F))
								.texOffs(264, 392)
								.addBox(-5.3886F, -2.8323F, -9.6703F, 0.7044F, 2.1035F, 0.9482F,
										new CubeDeformation(0.0F))
								.texOffs(8, 392)
								.addBox(4.3673F, -5.4793F, -9.6708F, 1.4792F, 3.0118F, 1.1205F,
										new CubeDeformation(0.0F))
								.texOffs(264, 392).addBox(4.6842F, -2.8323F, -9.6703F, 0.7044F, 2.1035F, 0.9482F,
										new CubeDeformation(0.0F)),
						PartPose.offset(0.0F, -17.0201F, 0.0167F));

		PartDefinition horn_d_9_r1 = tete_pivot.addOrReplaceChild("horn_d_9_r1",
				CubeListBuilder.create().texOffs(264, 392).addBox(-0.8883F, -0.5419F, -0.4234F, 1.7766F, 1.0838F,
						0.8468F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(12.8003F, -23.7964F, -5.176F, 0.0F, 0.0F, 2.4786F));

		PartDefinition horn_d_8_r1 = tete_pivot.addOrReplaceChild("horn_d_8_r1",
				CubeListBuilder.create().texOffs(264, 392).addBox(-0.9446F, -0.6596F, -0.5154F, 1.8892F, 1.3193F,
						1.0307F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(11.9719F, -23.1062F, -4.9196F, 0.0F, 0.0F, 2.3826F));

		PartDefinition horn_d_7_r1 = tete_pivot.addOrReplaceChild("horn_d_7_r1",
				CubeListBuilder.create().texOffs(264, 392).addBox(-1.0016F, -0.7795F, -0.609F, 2.0032F, 1.5589F, 1.218F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(11.1436F, -22.2809F, -4.6657F, 0.0F, 0.0F, 2.3069F));

		PartDefinition horn_d_6_r1 = tete_pivot.addOrReplaceChild("horn_d_6_r1",
				CubeListBuilder.create().texOffs(8, 392).addBox(-1.0566F, -0.9017F, -0.7045F, 2.1131F, 1.8035F, 1.409F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(10.3152F, -21.3318F, -4.4156F, 0.0F, 0.0F, 2.2478F));

		PartDefinition horn_d_5_r1 = tete_pivot.addOrReplaceChild("horn_d_5_r1",
				CubeListBuilder.create().texOffs(8, 392).addBox(-1.1072F, -1.0269F, -0.8023F, 2.2143F, 2.0538F, 1.6046F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(9.4868F, -20.2715F, -4.1709F, 0.0F, 0.0F, 2.2019F));

		PartDefinition horn_d_4_r1 = tete_pivot.addOrReplaceChild("horn_d_4_r1",
				CubeListBuilder.create().texOffs(8, 392).addBox(-1.1517F, -1.1556F, -0.9028F, 2.3034F, 2.3112F, 1.8057F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(8.6585F, -19.1143F, -3.9335F, 0.0F, 0.0F, 2.1667F));

		PartDefinition horn_d_3_r1 = tete_pivot.addOrReplaceChild("horn_d_3_r1",
				CubeListBuilder.create().texOffs(8, 392).addBox(-1.1888F, -1.2887F, -1.0069F, 2.3777F, 2.5774F, 2.0137F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(7.8301F, -17.8756F, -3.7051F, 0.0F, 0.0F, 2.1405F));

		PartDefinition horn_d_2_r1 = tete_pivot.addOrReplaceChild("horn_d_2_r1",
				CubeListBuilder.create().texOffs(8, 392).addBox(-1.2175F, -1.4279F, -1.1156F, 2.435F, 2.8559F, 2.2313F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(7.0017F, -16.5719F, -3.4878F, 0.0F, 0.0F, 2.1219F));

		PartDefinition horn_d_1_r1 = tete_pivot.addOrReplaceChild("horn_d_1_r1",
				CubeListBuilder.create().texOffs(8, 392).addBox(-1.237F, -1.5766F, -1.2318F, 2.4741F, 3.1531F, 2.4635F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.1733F, -15.2205F, -3.2837F, 0.0F, 0.0F, 2.1099F));

		PartDefinition horn_d_0_r1 = tete_pivot.addOrReplaceChild("horn_d_0_r1",
				CubeListBuilder.create().texOffs(8, 392).addBox(-1.2469F, -1.7501F, -1.3673F, 2.4939F, 3.5001F, 2.7346F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.345F, -13.8393F, -3.095F, 0.0F, 0.0F, 2.1041F));

		PartDefinition horn_g_9_r1 = tete_pivot.addOrReplaceChild("horn_g_9_r1",
				CubeListBuilder.create().texOffs(264, 392).addBox(-0.8883F, -0.5419F, -0.4234F, 1.7766F, 1.0838F,
						0.8468F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-12.8003F, -23.7964F, -5.176F, 0.0F, 0.0F, 0.663F));

		PartDefinition horn_g_8_r1 = tete_pivot.addOrReplaceChild("horn_g_8_r1",
				CubeListBuilder.create().texOffs(264, 392).addBox(-0.9446F, -0.6596F, -0.5154F, 1.8892F, 1.3193F,
						1.0307F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-11.9719F, -23.1062F, -4.9196F, 0.0F, 0.0F, 0.759F));

		PartDefinition horn_g_7_r1 = tete_pivot.addOrReplaceChild("horn_g_7_r1",
				CubeListBuilder.create().texOffs(264, 392).addBox(-1.0016F, -0.7795F, -0.609F, 2.0032F, 1.5589F, 1.218F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-11.1436F, -22.2809F, -4.6657F, 0.0F, 0.0F, 0.8347F));

		PartDefinition horn_g_6_r1 = tete_pivot.addOrReplaceChild("horn_g_6_r1",
				CubeListBuilder.create().texOffs(8, 392).addBox(-1.0566F, -0.9017F, -0.7045F, 2.1131F, 1.8035F, 1.409F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-10.3152F, -21.3318F, -4.4156F, 0.0F, 0.0F, 0.8938F));

		PartDefinition horn_g_5_r1 = tete_pivot.addOrReplaceChild("horn_g_5_r1",
				CubeListBuilder.create().texOffs(8, 392).addBox(-1.1072F, -1.0269F, -0.8023F, 2.2143F, 2.0538F, 1.6046F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-9.4868F, -20.2715F, -4.1709F, 0.0F, 0.0F, 0.9397F));

		PartDefinition horn_g_4_r1 = tete_pivot.addOrReplaceChild("horn_g_4_r1",
				CubeListBuilder.create().texOffs(8, 392).addBox(-1.1517F, -1.1556F, -0.9028F, 2.3034F, 2.3112F, 1.8057F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-8.6585F, -19.1143F, -3.9335F, 0.0F, 0.0F, 0.9749F));

		PartDefinition horn_g_3_r1 = tete_pivot.addOrReplaceChild("horn_g_3_r1",
				CubeListBuilder.create().texOffs(8, 392).addBox(-1.1888F, -1.2887F, -1.0069F, 2.3777F, 2.5774F, 2.0137F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-7.8301F, -17.8756F, -3.7051F, 0.0F, 0.0F, 1.0011F));

		PartDefinition horn_g_2_r1 = tete_pivot.addOrReplaceChild("horn_g_2_r1",
				CubeListBuilder.create().texOffs(8, 392).addBox(-1.2175F, -1.4279F, -1.1156F, 2.435F, 2.8559F, 2.2313F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-7.0017F, -16.5719F, -3.4878F, 0.0F, 0.0F, 1.0197F));

		PartDefinition horn_g_1_r1 = tete_pivot.addOrReplaceChild("horn_g_1_r1",
				CubeListBuilder.create().texOffs(8, 392).addBox(-1.237F, -1.5766F, -1.2318F, 2.4741F, 3.1531F, 2.4635F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.1733F, -15.2205F, -3.2837F, 0.0F, 0.0F, 1.0317F));

		PartDefinition horn_g_0_r1 = tete_pivot.addOrReplaceChild("horn_g_0_r1",
				CubeListBuilder.create().texOffs(8, 392).addBox(-1.2469F, -1.7501F, -1.3673F, 2.4939F, 3.5001F, 2.7346F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.345F, -13.8393F, -3.095F, 0.0F, 0.0F, 1.0375F));

		PartDefinition tusk_r_r1 = tete_pivot.addOrReplaceChild("tusk_r_r1",
				CubeListBuilder.create().texOffs(776, 264).addBox(-0.9862F, -2.8248F, -0.3487F, 1.9723F, 5.6496F,
						0.6973F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.9308F, -5.7786F, -7.9625F, 0.0F, 0.0F, -0.1396F));

		PartDefinition tusk_l_r1 = tete_pivot.addOrReplaceChild("tusk_l_r1",
				CubeListBuilder.create().texOffs(776, 264).addBox(-0.9862F, -2.8248F, -0.3487F, 1.9723F, 5.6496F,
						0.6973F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.9308F, -5.7786F, -7.9625F, 0.0F, 0.0F, 0.1396F));

		PartDefinition machoire = tete_pivot.addOrReplaceChild("machoire", CubeListBuilder.create(),
				PartPose.offset(0.0F, -1.2777F, -2.5414F));

		PartDefinition debris_corne_g = tete_pivot.addOrReplaceChild("debris_corne_g", CubeListBuilder.create(),
				PartPose.offset(-4.7336F, -6.9513F, -1.6484F));

		PartDefinition debris_corne_d = tete_pivot.addOrReplaceChild("debris_corne_d", CubeListBuilder.create(),
				PartPose.offset(4.7336F, -6.9513F, -1.6484F));

		PartDefinition brow_angry_g = tete_pivot.addOrReplaceChild("brow_angry_g",
				CubeListBuilder.create().texOffs(8, 8).addBox(-2.6823F, -0.5323F, -0.4513F, 5.3252F, 1.0646F, 0.9026F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.6291F, -13.7344F, -9.1977F, 0.0F, 0.0F, 0.1745F));

		PartDefinition brow_angry_d = tete_pivot.addOrReplaceChild("brow_angry_d", CubeListBuilder.create(),
				PartPose.offsetAndRotation(3.6291F, -13.7344F, -9.1977F, 0.0F, 0.0F, -0.1745F));

		PartDefinition brow_angry_bar_d_r1 = brow_angry_d.addOrReplaceChild("brow_angry_bar_d_r1",
				CubeListBuilder.create().texOffs(8, 8).addBox(-2.7319F, -6.5704F, -17.018F, 5.3252F, 1.0646F, 0.9026F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.3709F, 5.8768F, 16.5667F, 0.0F, 0.0F, -0.1309F));

		PartDefinition dos = torse.addOrReplaceChild("dos",
				CubeListBuilder.create().texOffs(264, 8)
						.addBox(-3.6947F, -5.6352F, -0.0068F, 7.3894F, 13.3836F, 0.9738F, new CubeDeformation(0.0F))
						.texOffs(264, 8)
						.addBox(-1.5395F, -4.9308F, 0.6424F, 3.0789F, 11.9748F, 1.2983F, new CubeDeformation(0.0F))
						.texOffs(264, 8)
						.addBox(-0.6158F, -3.522F, 1.6162F, 1.2316F, 9.1572F, 0.6492F, new CubeDeformation(0.0F))
						.texOffs(8, 136)
						.addBox(-5.2342F, -2.8176F, -0.0068F, 1.5395F, 9.1572F, 1.9475F, new CubeDeformation(0.0F))
						.texOffs(264, 264)
						.addBox(3.6947F, -2.8176F, -0.0068F, 1.5395F, 9.1572F, 1.9475F, new CubeDeformation(0.0F))
						.texOffs(8, 136)
						.addBox(-4.9263F, -2.8176F, 0.3178F, 0.9237F, 0.7044F, 1.2983F, new CubeDeformation(0.0F))
						.texOffs(264, 264).addBox(4.0026F, -2.8176F, 0.3178F, 0.9237F, 0.7044F, 1.2983F,
								new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -9.8616F, 4.2264F));

		PartDefinition debris_dos_1 = dos.addOrReplaceChild("debris_dos_1", CubeListBuilder.create(),
				PartPose.offset(-4.9308F, -5.6352F, 0.0F));

		PartDefinition cristal_dos_3_r1 = debris_dos_1.addOrReplaceChild("cristal_dos_3_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.7697F, -4.2264F, -0.8115F, 1.5395F, 8.4528F,
						1.6229F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.9295F, -2.8176F, 0.8047F, -0.5236F, 0.0F, -0.1396F));

		PartDefinition cristal_dos_2_r1 = debris_dos_1.addOrReplaceChild("cristal_dos_2_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.7697F, -3.8742F, -0.8115F, 1.5395F, 7.7484F,
						1.6229F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-0.7652F, 1.761F, 0.8047F, -0.3491F, 0.0F, -0.6109F));

		PartDefinition cristal_dos_1_r1 = debris_dos_1.addOrReplaceChild("cristal_dos_1_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.7697F, -4.2264F, -0.8115F, 1.5395F, 8.4528F,
						1.6229F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.0821F, -1.4088F, 0.8047F, -0.4363F, 0.0F, -0.3491F));

		PartDefinition debris_dos_2 = dos.addOrReplaceChild("debris_dos_2", CubeListBuilder.create(),
				PartPose.offset(4.9308F, -5.6352F, 0.0F));

		PartDefinition cristal_dos_6_r1 = debris_dos_2.addOrReplaceChild("cristal_dos_6_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.7697F, -4.2264F, -0.8115F, 1.5395F, 8.4528F,
						1.6229F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.9295F, -2.8176F, 0.8047F, -0.5236F, 0.0F, 0.1396F));

		PartDefinition cristal_dos_5_r1 = debris_dos_2.addOrReplaceChild("cristal_dos_5_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.7697F, -3.8742F, -0.8115F, 1.5395F, 7.7484F,
						1.6229F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.7652F, 1.761F, 0.8047F, -0.3491F, 0.0F, 0.6109F));

		PartDefinition cristal_dos_4_r1 = debris_dos_2.addOrReplaceChild("cristal_dos_4_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.7697F, -4.2264F, -0.8115F, 1.5395F, 8.4528F,
						1.6229F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.0821F, -1.4088F, 0.8047F, -0.4363F, 0.0F, 0.3491F));

		PartDefinition debris_dos_3 = dos.addOrReplaceChild("debris_dos_3", CubeListBuilder.create(),
				PartPose.offset(0.0F, -6.3396F, 0.0F));

		PartDefinition cristal_dos_7_r1 = debris_dos_3.addOrReplaceChild("cristal_dos_7_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.9237F, -4.9308F, -0.9738F, 1.8474F, 9.8616F,
						1.9475F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -3.522F, 0.967F, -0.4363F, 0.0F, 0.0F));

		PartDefinition epaule_g = torse.addOrReplaceChild("epaule_g", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-13.3836F, -22.1885F, 0.0F, 0.0F, 0.0F, 0.1745F));

		PartDefinition debris_epaule_g = epaule_g.addOrReplaceChild("debris_epaule_g",
				CubeListBuilder.create().texOffs(520, 8)
						.addBox(-0.2658F, -3.522F, -4.1807F, 6.3019F, 1.761F, 8.3613F, new CubeDeformation(0.0F))
						.texOffs(520, 264)
						.addBox(1.0846F, -4.5786F, -1.7917F, 3.6011F, 1.0566F, 3.5834F, new CubeDeformation(0.0F))
						.texOffs(520, 8)
						.addBox(0.8382F, -5.1069F, -3.1698F, 4.2405F, 1.5849F, 6.3396F, new CubeDeformation(0.0F))
						.texOffs(520, 8)
						.addBox(-0.3733F, -4.2264F, -2.8176F, 1.2116F, 0.7044F, 5.6352F, new CubeDeformation(0.0F))
						.texOffs(8, 136)
						.addBox(1.1411F, -3.3107F, -4.4377F, 3.3318F, 1.1975F, 0.2818F, new CubeDeformation(0.0F))
						.texOffs(520, 8)
						.addBox(0.1409F, -5.1069F, -3.3459F, 0.7044F, 3.3459F, 6.6918F, new CubeDeformation(0.0F))
						.texOffs(520, 8)
						.addBox(0.7044F, -5.4239F, -3.1698F, 4.5786F, 0.4931F, 6.3396F, new CubeDeformation(0.0F))
						.texOffs(520, 8)
						.addBox(2.6063F, -5.6704F, -2.8176F, 0.5635F, 0.2289F, 5.6352F, new CubeDeformation(0.0F))
						.texOffs(264, 136)
						.addBox(0.4226F, -6.5861F, -3.3459F, 3.6276F, 0.2465F, 0.2113F, new CubeDeformation(0.0F))
						.texOffs(264, 136).addBox(-1.2679F, -6.8327F, -2.8176F, 0.2113F, 1.4792F, 5.6352F,
								new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cristal_epaule_g4_r1 = debris_epaule_g.addOrReplaceChild("cristal_epaule_g4_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.5627F, -1.761F, -0.8959F, 1.1253F, 3.522F, 1.7917F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.9236F, -5.283F, -0.2986F, 0.0F, 0.0F, 0.2094F));

		PartDefinition cristal_epaule_g3_r1 = debris_epaule_g.addOrReplaceChild("cristal_epaule_g3_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.5627F, -1.4088F, -0.7465F, 1.1253F, 2.8176F,
						1.4931F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.4222F, -4.9308F, -1.3438F, 0.1396F, 0.0F, -0.5236F));

		PartDefinition cristal_epaule_g2_r1 = debris_epaule_g.addOrReplaceChild("cristal_epaule_g2_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.6752F, -2.1132F, -0.8959F, 1.3504F, 4.2264F,
						1.7917F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(2.6601F, -5.6352F, 1.4931F, -0.1745F, 0.0F, -0.384F));

		PartDefinition cristal_epaule_g1_r1 = debris_epaule_g.addOrReplaceChild("cristal_epaule_g1_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.6752F, -2.8176F, -0.8959F, 1.3504F, 5.6352F,
						1.7917F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.4607F, -6.3396F, -0.5972F, 0.0F, 0.0F, -0.1745F));

		PartDefinition spikes_epaule_g = debris_epaule_g.addOrReplaceChild("spikes_epaule_g", CubeListBuilder.create()
				.texOffs(520, 8)
				.addBox(-1.5849F, -3.1698F, -1.127F, 2.4654F, 3.3459F, 2.2541F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-1.127F, -6.6918F, -0.7748F, 1.5497F, 3.8742F, 1.5497F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(-0.7044F, -9.1572F, -0.4226F, 0.7044F, 2.8176F, 0.8453F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-0.0704F, -2.2893F, -3.0993F, 2.2541F, 2.4654F, 1.9019F, new CubeDeformation(0.0F))
				.texOffs(8, 8).addBox(0.4931F, -5.8113F, -2.6767F, 1.127F, 3.8742F, 1.127F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-0.0704F, -2.2893F, 1.1975F, 2.2541F, 2.4654F, 1.9019F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(0.4931F, -5.8113F, 1.5497F, 1.127F, 3.8742F, 1.127F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.761F, -6.8679F, 0.0F, -0.1745F, 0.0F, -0.3142F));

		PartDefinition bras_g_haut = epaule_g
				.addOrReplaceChild(
						"bras_g_haut", CubeListBuilder.create().texOffs(8, 136)
								.addBox(0.4094F, -1.761F, -3.2848F, 4.9515F, 15.4967F, 6.5696F,
										new CubeDeformation(0.0F))
								.texOffs(8, 136)
								.addBox(4.9108F, -2.1132F, -3.8821F, 0.9003F, 16.2011F, 1.1945F,
										new CubeDeformation(0.0F))
								.texOffs(8, 136)
								.addBox(-0.0407F, -2.1132F, -3.8821F, 0.9003F, 16.2011F, 1.1945F,
										new CubeDeformation(0.0F))
								.texOffs(8, 136)
								.addBox(4.9108F, -2.1132F, 2.6876F, 0.9003F, 16.2011F, 1.1945F,
										new CubeDeformation(0.0F))
								.texOffs(8, 136)
								.addBox(-0.0407F, -2.1132F, 2.6876F, 0.9003F, 16.2011F, 1.1945F,
										new CubeDeformation(0.0F))
								.texOffs(520, 8)
								.addBox(-0.0407F, 12.6792F, -3.8821F, 5.8518F, 1.4088F, 7.7641F,
										new CubeDeformation(0.0F))
								.texOffs(520, 8)
								.addBox(-0.0407F, -1.761F, -3.8821F, 5.8518F, 1.4088F, 7.7641F,
										new CubeDeformation(0.0F))
								.texOffs(520, 8)
								.addBox(1.5348F, 4.2264F, -4.4793F, 2.7008F, 4.9308F, 1.1945F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(1.0846F, 9.8616F, -3.8821F, 3.6011F, 2.8176F, 0.5972F,
										new CubeDeformation(0.0F))
								.texOffs(264, 136)
								.addBox(0.1843F, 10.2138F, -1.7917F, 0.2251F, 1.0566F, 3.5834F,
										new CubeDeformation(0.0F))
								.texOffs(264, 136)
								.addBox(0.1843F, 7.044F, -1.7917F, 0.2251F, 1.0566F, 3.5834F, new CubeDeformation(0.0F))
								.texOffs(264, 136)
								.addBox(0.1843F, 3.8742F, -1.7917F, 0.2251F, 1.0566F, 3.5834F,
										new CubeDeformation(0.0F))
								.texOffs(264, 136)
								.addBox(0.1843F, 0.7044F, -1.7917F, 0.2251F, 1.0566F, 3.5834F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(5.8111F, -0.3522F, -0.5972F, 0.4501F, 10.566F, 1.1945F,
										new CubeDeformation(0.0F))
								.texOffs(8, 8)
								.addBox(5.8111F, -0.7044F, -2.389F, 0.4501F, 12.6792F, 0.5972F,
										new CubeDeformation(0.0F))
								.texOffs(520, 8)
								.addBox(-1.3911F, -0.7044F, -3.8821F, 1.3504F, 12.6792F, 7.1669F,
										new CubeDeformation(0.0F))
								.texOffs(520, 8)
								.addBox(-0.4909F, 6.3396F, -4.7779F, 7.2022F, 2.8176F, 8.9586F,
										new CubeDeformation(0.0F))
								.texOffs(520, 8)
								.addBox(-0.4909F, 1.761F, -4.7779F, 7.2022F, 2.8176F, 8.9586F,
										new CubeDeformation(0.0F))
								.texOffs(8, 136)
								.addBox(0.3522F, 14.7923F, -4.2264F, 5.6352F, 1.761F, 0.5635F,
										new CubeDeformation(0.0F))
								.texOffs(8, 136)
								.addBox(0.3522F, 14.7923F, 3.6629F, 5.6352F, 1.761F, 0.5635F, new CubeDeformation(0.0F))
								.texOffs(8, 136)
								.addBox(-0.2113F, 14.7923F, -3.6629F, 0.634F, 1.761F, 7.3257F,
										new CubeDeformation(0.0F))
								.texOffs(520, 8)
								.addBox(0.1057F, -0.7044F, -0.4226F, 0.317F, 12.6792F, 0.8453F,
										new CubeDeformation(0.0F))
								.texOffs(520, 8)
								.addBox(-0.1761F, 9.1572F, -4.649F, 4.5786F, 0.8805F, 0.2465F,
										new CubeDeformation(0.0F))
								.texOffs(520, 8)
								.addBox(-0.1761F, 5.1069F, -4.649F, 4.5786F, 0.8805F, 0.2465F,
										new CubeDeformation(0.0F))
								.texOffs(520, 8)
								.addBox(-0.1761F, 1.0566F, -4.649F, 4.5786F, 0.8805F, 0.2465F,
										new CubeDeformation(0.0F))
								.texOffs(520, 264)
								.addBox(1.127F, 2.6415F, -4.6842F, 2.6063F, 2.2893F, 0.1409F, new CubeDeformation(0.0F))
								.texOffs(264, 136)
								.addBox(-1.9019F, 7.3257F, -4.0503F, 1.0214F, 0.7748F, 0.2113F,
										new CubeDeformation(0.0F))
								.texOffs(264, 136)
								.addBox(-1.9019F, 5.2125F, -4.0503F, 1.0214F, 0.7748F, 0.2113F,
										new CubeDeformation(0.0F))
								.texOffs(264, 136)
								.addBox(-1.9019F, 3.0993F, -4.0503F, 1.0214F, 0.7748F, 0.2113F,
										new CubeDeformation(0.0F))
								.texOffs(264, 136).addBox(-1.9019F, 0.9862F, -4.0503F, 1.0214F, 0.7748F, 0.2113F,
										new CubeDeformation(0.0F)),
						PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1047F));

		PartDefinition coude_g = bras_g_haut.addOrReplaceChild("coude_g", CubeListBuilder.create().texOffs(8, 8)
				.addBox(0.6345F, -0.7044F, -2.9862F, 4.5014F, 3.522F, 5.9724F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(0.1843F, -2.1132F, -1.1945F, 0.4501F, 5.6352F, 2.389F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(0.1843F, -0.7044F, -2.389F, 0.4501F, 2.8176F, 4.7779F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(-0.2658F, -0.3522F, -0.5972F, 0.4501F, 1.4088F, 1.1945F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 13.3836F, 0.0F, 0.0F, 0.0F, -0.1396F));

		PartDefinition avant_bras_g = coude_g.addOrReplaceChild("avant_bras_g", CubeListBuilder.create().texOffs(520, 8)
				.addBox(-0.5283F, -0.3522F, -3.5924F, 5.4239F, 11.6226F, 7.1849F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-0.0407F, 2.1132F, -3.8821F, 5.8518F, 2.1132F, 7.7641F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-0.0352F, 8.4528F, -3.8742F, 5.8465F, 1.4088F, 7.7484F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(4.6857F, 2.8176F, -4.1912F, 0.4564F, 6.3396F, 0.6077F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(0.6345F, 2.8176F, -4.1912F, 0.4573F, 6.3396F, 0.6077F, new CubeDeformation(0.0F))
				.texOffs(8, 136).addBox(1.5348F, 3.522F, -4.4729F, 2.6916F, 4.2264F, 0.8895F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-0.7159F, 2.8176F, -4.7779F, 7.2022F, 2.8176F, 8.9586F, new CubeDeformation(0.0F))
				.texOffs(520, 8).addBox(0.0F, 9.1572F, -4.2264F, 5.9874F, 1.761F, 8.4528F, new CubeDeformation(0.0F))
				.texOffs(520, 264)
				.addBox(0.9862F, 2.1132F, -4.6138F, 2.3245F, 3.522F, 0.1761F, new CubeDeformation(0.0F))
				.texOffs(264, 136).addBox(0.0F, -0.634F, -2.4654F, 4.2264F, 0.2818F, 2.8176F, new CubeDeformation(0.0F))
				.texOffs(8, 8).addBox(-0.5283F, 5.6352F, -7.5723F, 4.4025F, 6.3396F, 4.332F, new CubeDeformation(0.0F))
				.texOffs(520, 8).addBox(-0.3522F, 7.3962F, -7.8188F, 4.0503F, 1.0566F, 0.2818F,
						new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cristal_reacteur_g_r1 = avant_bras_g.addOrReplaceChild("cristal_reacteur_g_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.5627F, -2.8176F, -0.8959F, 1.1253F, 5.6352F,
						1.7917F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0718F, 1.4088F, -0.2986F, 0.0F, 0.0F, -0.3142F));

		PartDefinition canon_uranium = avant_bras_g.addOrReplaceChild("canon_uranium", CubeListBuilder.create()
				.texOffs(520, 8)
				.addBox(1.3097F, -3.522F, -10.7046F, 3.151F, 5.6352F, 13.1393F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(0.8596F, -4.9308F, -8.9129F, 4.0512F, 1.4088F, 8.9586F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-0.0407F, -2.8176F, -7.7184F, 0.9003F, 4.2264F, 7.7641F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(4.9108F, -2.8176F, -7.7184F, 0.9003F, 4.2264F, 7.7641F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(1.9849F, 2.1132F, -8.9129F, 1.8006F, 1.4088F, 10.1531F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(0.9509F, -3.9446F, -8.9811F, 3.8742F, 0.4226F, 0.6692F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(0.9509F, 2.1132F, -8.9811F, 3.8742F, 0.4226F, 0.6692F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(4.4729F, -3.522F, -8.9811F, 0.3522F, 5.6352F, 0.6692F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(0.9509F, -3.522F, -8.9811F, 0.3522F, 5.6352F, 0.6692F, new CubeDeformation(0.0F))
				.texOffs(520, 8).addBox(0.1761F, -5.7761F, -8.171F, 4.0151F, 6.6213F, 0.634F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(0.1761F, -5.7761F, -6.0578F, 4.0151F, 6.6213F, 0.634F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(0.1761F, -5.7761F, -3.9446F, 4.0151F, 6.6213F, 0.634F, new CubeDeformation(0.0F))
				.texOffs(264, 136)
				.addBox(1.7258F, -5.9874F, -8.0654F, 0.7748F, 0.2113F, 0.4226F, new CubeDeformation(0.0F))
				.texOffs(264, 136)
				.addBox(1.7258F, -5.9874F, -5.9522F, 0.7748F, 0.2113F, 0.4226F, new CubeDeformation(0.0F))
				.texOffs(264, 136).addBox(1.7258F, -5.9874F, -3.839F, 0.7748F, 0.2113F, 0.4226F,
						new CubeDeformation(0.0F)),
				PartPose.offset(-0.7044F, 9.5094F, -8.4528F));

		PartDefinition bobines_canon = canon_uranium.addOrReplaceChild("bobines_canon",
				CubeListBuilder.create().texOffs(8, 136)
						.addBox(-1.8309F, -3.522F, -1.9761F, 4.5014F, 7.044F, 0.8959F, new CubeDeformation(0.0F))
						.texOffs(8, 136)
						.addBox(-1.8309F, -3.522F, 0.4129F, 4.5014F, 7.044F, 0.8959F, new CubeDeformation(0.0F))
						.texOffs(8, 136).addBox(-1.8309F, -3.522F, 2.8019F, 4.5014F, 7.044F, 0.8959F,
								new CubeDeformation(0.0F)),
				PartPose.offset(2.4654F, -0.7044F, -6.3396F));

		PartDefinition ailettes_canon = canon_uranium.addOrReplaceChild("ailettes_canon", CubeListBuilder.create()
				.texOffs(8, 8).addBox(2.6601F, -5.9874F, -1.3788F, 0.4501F, 2.8176F, 4.7779F, new CubeDeformation(0.0F))
				.texOffs(8, 8).addBox(2.6601F, 3.1698F, -1.3788F, 0.4501F, 2.8176F, 4.7779F, new CubeDeformation(0.0F))
				.texOffs(8, 8)
				.addBox(-0.7159F, -0.3522F, -1.3788F, 1.5755F, 0.7044F, 4.7779F, new CubeDeformation(0.0F))
				.texOffs(8, 8).addBox(4.9108F, -0.3522F, -1.3788F, 1.5755F, 0.7044F, 4.7779F,
						new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -0.7044F, -6.3396F));

		PartDefinition bouche_canon = canon_uranium.addOrReplaceChild("bouche_canon", CubeListBuilder.create()
				.texOffs(8, 8).addBox(0.8596F, -3.1698F, 2.0817F, 4.0512F, 6.3396F, 1.4931F, new CubeDeformation(0.0F))
				.texOffs(364, 224)
				.addBox(1.3097F, -2.4654F, 1.4845F, 3.151F, 4.9308F, 1.1945F, new CubeDeformation(0.0F)).texOffs(520, 8)
				.addBox(0.4094F, 2.4654F, 3.5748F, 4.9515F, 1.4088F, 0.8959F, new CubeDeformation(0.0F)).texOffs(520, 8)
				.addBox(0.4094F, -3.8742F, 3.5748F, 4.9515F, 1.4088F, 0.8959F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(1.0214F, -2.6415F, 1.2327F, 3.6981F, 0.5635F, 0.2818F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(1.0214F, 2.078F, 1.2327F, 3.6981F, 0.5635F, 0.2818F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(4.1559F, -2.078F, 1.2327F, 0.5635F, 4.1559F, 0.2818F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(1.0214F, -2.078F, 1.2327F, 0.5635F, 4.1559F, 0.2818F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(2.2189F, -0.8101F, 1.0918F, 1.3384F, 1.6201F, 0.317F, new CubeDeformation(0.0F))
				.texOffs(264, 136)
				.addBox(2.6415F, -0.317F, 0.9509F, 0.4931F, 0.634F, 0.1409F, new CubeDeformation(0.0F)).texOffs(520, 8)
				.addBox(0.5459F, -2.888F, -0.1761F, 1.1975F, 1.127F, 1.5145F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(0.7572F, -2.6767F, -1.761F, 0.7748F, 0.7044F, 1.5849F, new CubeDeformation(0.0F))
				.texOffs(520, 8).addBox(0.5459F, 1.761F, -0.1761F, 1.1975F, 1.127F, 1.5145F, new CubeDeformation(0.0F))
				.texOffs(8, 8).addBox(0.7572F, 1.9723F, -1.761F, 0.7748F, 0.7044F, 1.5849F, new CubeDeformation(0.0F))
				.texOffs(520, 8).addBox(3.9975F, -2.888F, -0.1761F, 1.1975F, 1.127F, 1.5145F, new CubeDeformation(0.0F))
				.texOffs(8, 8).addBox(4.2088F, -2.6767F, -1.761F, 0.7748F, 0.7044F, 1.5849F, new CubeDeformation(0.0F))
				.texOffs(520, 8).addBox(3.9975F, 1.761F, -0.1761F, 1.1975F, 1.127F, 1.5145F, new CubeDeformation(0.0F))
				.texOffs(8, 8).addBox(4.2088F, 1.9723F, -1.761F, 0.7748F, 0.7044F, 1.5849F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -0.7044F, -13.3836F));

		PartDefinition loc_bouche = bouche_canon.addOrReplaceChild("loc_bouche", CubeListBuilder.create(),
				PartPose.offset(0.0F, 0.0F, -1.761F));

		PartDefinition epaule_d = torse.addOrReplaceChild("epaule_d", CubeListBuilder.create(),
				PartPose.offsetAndRotation(11.2704F, -23.9495F, 0.0F, 0.0F, 0.0F, -0.384F));

		PartDefinition debris_epaule_d = epaule_d.addOrReplaceChild("debris_epaule_d",
				CubeListBuilder.create().texOffs(520, 8)
						.addBox(-5.5276F, -3.522F, -4.1807F, 6.3019F, 1.761F, 8.3613F, new CubeDeformation(0.0F))
						.texOffs(520, 264)
						.addBox(-3.2769F, -4.5786F, -1.7917F, 3.6011F, 1.0566F, 3.5834F, new CubeDeformation(0.0F))
						.texOffs(520, 8)
						.addBox(-3.6699F, -5.1069F, -3.1698F, 4.2405F, 1.5849F, 6.3396F, new CubeDeformation(0.0F))
						.texOffs(520, 8)
						.addBox(0.5706F, -4.2264F, -2.8176F, 1.2116F, 0.7044F, 5.6352F, new CubeDeformation(0.0F))
						.texOffs(264, 264)
						.addBox(-3.0641F, -3.3107F, -4.4377F, 3.3318F, 1.1975F, 0.2818F, new CubeDeformation(0.0F))
						.texOffs(520, 8)
						.addBox(0.5635F, -5.1069F, -3.3459F, 0.7044F, 3.3459F, 6.6918F, new CubeDeformation(0.0F))
						.texOffs(520, 8)
						.addBox(-3.8742F, -5.4239F, -3.1698F, 4.5786F, 0.4931F, 6.3396F, new CubeDeformation(0.0F))
						.texOffs(520, 8)
						.addBox(-0.3522F, -5.6704F, -2.8176F, 0.5635F, 0.2289F, 5.6352F, new CubeDeformation(0.0F))
						.texOffs(776, 136)
						.addBox(-1.9371F, -4.8251F, -3.3459F, 3.6276F, 0.2465F, 0.2113F, new CubeDeformation(0.0F))
						.texOffs(776, 136).addBox(3.1698F, -5.0717F, -2.8176F, 0.2113F, 1.4792F, 5.6352F,
								new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cristal_epaule_d4_r1 = debris_epaule_d.addOrReplaceChild("cristal_epaule_d4_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.5627F, -2.1132F, -0.8959F, 1.1253F, 4.2264F,
						1.7917F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-4.5148F, -5.6352F, -0.2986F, 0.0F, 0.0F, -0.2094F));

		PartDefinition cristal_epaule_d3_r1 = debris_epaule_d.addOrReplaceChild("cristal_epaule_d3_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.5627F, -1.761F, -0.7465F, 1.1253F, 3.522F, 1.4931F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-0.0134F, -5.283F, -1.3438F, 0.1396F, 0.0F, 0.5236F));

		PartDefinition cristal_epaule_d2_r1 = debris_epaule_d.addOrReplaceChild("cristal_epaule_d2_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.6752F, -2.4654F, -0.8959F, 1.3504F, 4.9308F,
						1.7917F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.2513F, -5.9874F, 1.4931F, -0.1745F, 0.0F, 0.384F));

		PartDefinition cristal_epaule_d1_r1 = debris_epaule_d.addOrReplaceChild("cristal_epaule_d1_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.6752F, -3.1698F, -0.8959F, 1.3504F, 6.3396F,
						1.7917F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-3.0519F, -6.6918F, -0.5972F, 0.0F, 0.0F, 0.1745F));

		PartDefinition spikes_epaule_d = debris_epaule_d.addOrReplaceChild("spikes_epaule_d", CubeListBuilder.create()
				.texOffs(520, 8)
				.addBox(-0.8805F, -3.1698F, -1.127F, 2.4654F, 3.3459F, 2.2541F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-0.4226F, -6.6918F, -0.7748F, 1.5497F, 3.8742F, 1.5497F, new CubeDeformation(0.0F))
				.texOffs(8, 8).addBox(0.0F, -9.1572F, -0.4226F, 0.7044F, 2.8176F, 0.8453F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-2.1836F, -2.2893F, -3.0993F, 2.2541F, 2.4654F, 1.9019F, new CubeDeformation(0.0F))
				.texOffs(8, 8).addBox(-1.6201F, -5.8113F, -2.6767F, 1.127F, 3.8742F, 1.127F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-2.1836F, -2.2893F, 1.1975F, 2.2541F, 2.4654F, 1.9019F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(-1.6201F, -5.8113F, 1.5497F, 1.127F, 3.8742F, 1.127F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.3522F, -5.1069F, 0.0F, -0.1745F, 0.0F, 0.3142F));

		PartDefinition bras_d_haut = epaule_d.addOrReplaceChild("bras_d_haut", CubeListBuilder.create().texOffs(8, 8)
				.addBox(0.9994F, 9.5094F, -1.7917F, 0.2251F, 1.0566F, 3.5834F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(0.9994F, 6.3396F, -1.7917F, 0.2251F, 1.0566F, 3.5834F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(0.9994F, 3.1698F, -1.7917F, 0.2251F, 1.0566F, 3.5834F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(0.9994F, 0.0F, -1.7917F, 0.2251F, 1.0566F, 3.5834F, new CubeDeformation(0.0F)).texOffs(8, 264)
				.addBox(-4.8524F, -1.761F, -3.2848F, 5.4017F, 19.0187F, 6.5696F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(-5.3026F, -2.1132F, -3.8821F, 0.9003F, 19.7231F, 1.1945F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(-0.351F, -2.1132F, -3.8821F, 0.9003F, 19.7231F, 1.1945F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(-5.3026F, -2.1132F, 2.6876F, 0.9003F, 19.7231F, 1.1945F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(-0.351F, -2.1132F, 2.6876F, 0.9003F, 19.7231F, 1.1945F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-5.3026F, 16.2011F, -3.8821F, 5.8518F, 1.4088F, 7.7641F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-5.3026F, -1.761F, -3.8821F, 5.8518F, 1.4088F, 7.7641F, new CubeDeformation(0.0F))
				.texOffs(8, 264)
				.addBox(-3.502F, 4.9308F, -4.4793F, 2.7008F, 5.6352F, 1.1945F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(-3.0519F, 11.2704F, -3.8821F, 1.8006F, 4.9308F, 0.5972F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(0.5492F, 0.7044F, -1.4931F, 0.4501F, 14.7923F, 2.9862F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(-4.4023F, 0.0F, -3.8821F, 4.5014F, 4.2264F, 0.5972F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(-4.8524F, -0.3522F, -0.5972F, 0.4501F, 10.566F, 1.1945F, new CubeDeformation(0.0F))
				.texOffs(8, 8)
				.addBox(-4.8524F, -0.7044F, -2.389F, 0.4501F, 12.6792F, 0.5972F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(1.4495F, -0.7044F, -3.8821F, 1.3504F, 12.6792F, 7.1669F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-5.3026F, 6.3396F, -4.7779F, 7.2022F, 2.8176F, 8.9586F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-5.3026F, 1.761F, -4.7779F, 7.2022F, 2.8176F, 8.9586F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(-4.5786F, 14.7923F, -4.2264F, 5.6352F, 1.761F, 0.5635F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(-4.5786F, 14.7923F, 3.6629F, 5.6352F, 1.761F, 0.5635F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(0.9862F, 14.7923F, -3.6629F, 0.634F, 1.761F, 7.3257F, new CubeDeformation(0.0F)).texOffs(520, 8)
				.addBox(2.4302F, -0.7044F, -0.4226F, 0.2818F, 15.8489F, 0.8453F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition coude_d = bras_d_haut.addOrReplaceChild("coude_d", CubeListBuilder.create().texOffs(264, 264)
				.addBox(-5.0775F, -1.4088F, -3.5834F, 5.4017F, 4.2264F, 7.1669F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(-3.7271F, -1.4088F, -4.4793F, 2.7008F, 3.522F, 0.8959F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(0.3242F, -2.1132F, -1.1945F, 1.3504F, 5.6352F, 2.389F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(0.3242F, -0.7044F, -2.389F, 1.3504F, 2.8176F, 4.7779F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(1.6746F, -0.3522F, -0.5972F, 0.4501F, 1.4088F, 1.1945F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 16.9055F, 0.0F, 0.0F, 0.0F, 0.2443F));

		PartDefinition avant_bras_d = coude_d.addOrReplaceChild("avant_bras_d",
				CubeListBuilder.create().texOffs(264, 264)
						.addBox(-4.6273F, 0.7044F, -2.9862F, 4.5014F, 4.2264F, 5.9724F, new CubeDeformation(0.0F))
						.texOffs(264, 264)
						.addBox(-4.8524F, 2.4654F, -3.2848F, 4.9515F, 1.0566F, 6.5696F, new CubeDeformation(0.0F))
						.texOffs(264, 264)
						.addBox(-0.126F, 0.7044F, -0.8959F, 1.1253F, 2.1132F, 1.7917F, new CubeDeformation(0.0F))
						.texOffs(264, 264)
						.addBox(0.0991F, 2.8176F, -0.5972F, 0.9003F, 2.1132F, 1.1945F, new CubeDeformation(0.0F))
						.texOffs(520, 8)
						.addBox(-5.0775F, -0.7044F, -4.7779F, 7.2022F, 2.8176F, 8.9586F, new CubeDeformation(0.0F))
						.texOffs(8, 8).addBox(-4.5786F, 5.6352F, -4.2264F, 5.9874F, 1.761F, 8.4528F,
								new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cristal_reacteur_d_r1 = avant_bras_d.addOrReplaceChild("cristal_reacteur_d_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.4501F, -2.8176F, -0.8959F, 0.9003F, 5.6352F,
						1.7917F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.7743F, 0.7044F, -0.2986F, 0.0F, 0.0F, 0.3491F));

		PartDefinition pince_thorium = avant_bras_d.addOrReplaceChild("pince_thorium", CubeListBuilder.create()
				.texOffs(264, 264)
				.addBox(-3.502F, -0.7044F, -2.389F, 2.2507F, 2.8176F, 4.7779F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(-4.1772F, 1.4088F, -2.9862F, 3.6011F, 4.9308F, 5.9724F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(-0.5761F, 2.1132F, -2.389F, 0.9003F, 2.1132F, 4.7779F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(-2.0428F, 3.8742F, -1.2327F, 1.0566F, 8.4528F, 2.4654F, new CubeDeformation(0.0F))
				.texOffs(364, 224)
				.addBox(-1.0214F, 5.283F, -0.4226F, 0.3874F, 4.9308F, 0.8453F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(-4.2616F, 1.4088F, -3.3459F, 3.7685F, 1.0566F, 6.6918F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 4.9308F, 0.0F));

		PartDefinition griffe_ext_2_r1 = pince_thorium.addOrReplaceChild("griffe_ext_2_r1",
				CubeListBuilder.create().texOffs(776, 264).addBox(-0.6752F, -3.522F, -0.8959F, 1.3504F, 7.044F, 1.7917F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.7743F, 7.044F, 2.6876F, 0.0F, 0.0F, 0.3491F));

		PartDefinition griffe_ext_1_r1 = pince_thorium.addOrReplaceChild("griffe_ext_1_r1",
				CubeListBuilder.create().texOffs(776, 264).addBox(-0.6752F, -3.522F, -0.8959F, 1.3504F, 7.044F, 1.7917F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.7743F, 6.3396F, -2.6876F, 0.0F, 0.0F, 0.3491F));

		PartDefinition cristal_paume_2_r1 = pince_thorium.addOrReplaceChild("cristal_paume_2_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.4501F, -1.4088F, -0.5972F, 0.9003F, 2.8176F,
						1.1945F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.3767F, 0.0F, 1.1945F, 0.0F, 0.0F, -0.2618F));

		PartDefinition cristal_paume_1_r1 = pince_thorium.addOrReplaceChild("cristal_paume_1_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.4501F, -1.761F, -0.5972F, 0.9003F, 3.522F, 1.1945F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.4764F, -0.3522F, -1.1945F, 0.0F, 0.0F, 0.2618F));

		PartDefinition pouce_r1 = pince_thorium.addOrReplaceChild("pouce_r1",
				CubeListBuilder.create().texOffs(264, 264).addBox(-0.9003F, -3.1698F, -1.1945F, 1.8006F, 6.3396F,
						2.389F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.3242F, 4.5786F, 0.0F, 0.0F, 0.0F, 0.4363F));

		PartDefinition doigt_haut = pince_thorium.addOrReplaceChild("doigt_haut",
				CubeListBuilder.create().texOffs(264, 264)
						.addBox(-3.6629F, -0.7044F, -2.4654F, 2.5358F, 3.1698F, 3.1698F, new CubeDeformation(0.0F))
						.texOffs(264, 264)
						.addBox(-3.522F, 1.9371F, -4.5786F, 2.2541F, 2.9937F, 3.1698F, new CubeDeformation(0.0F))
						.texOffs(264, 264)
						.addBox(-3.3107F, 4.5786F, -3.8742F, 1.8314F, 2.8176F, 2.8176F, new CubeDeformation(0.0F))
						.texOffs(776, 264).addBox(-3.0993F, 7.044F, -2.8176F, 1.4088F, 2.4654F, 2.4654F,
								new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 4.9308F, -2.8176F));

		PartDefinition doigt_bas = pince_thorium.addOrReplaceChild("doigt_bas",
				CubeListBuilder.create().texOffs(264, 264)
						.addBox(-3.6629F, -0.7044F, -0.7044F, 2.5358F, 3.1698F, 3.1698F, new CubeDeformation(0.0F))
						.texOffs(264, 264)
						.addBox(-3.522F, 1.9371F, 1.4088F, 2.2541F, 2.9937F, 3.1698F, new CubeDeformation(0.0F))
						.texOffs(264, 264)
						.addBox(-3.3107F, 4.5786F, 1.0566F, 1.8314F, 2.8176F, 2.8176F, new CubeDeformation(0.0F))
						.texOffs(776, 264).addBox(-3.0993F, 7.044F, 0.3522F, 1.4088F, 2.4654F, 2.4654F,
								new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 4.9308F, 2.8176F));

		PartDefinition loc_impact = pince_thorium.addOrReplaceChild("loc_impact", CubeListBuilder.create(),
				PartPose.offset(0.0F, 15.4967F, 0.0F));

		PartDefinition queue_1 = bassin.addOrReplaceChild("queue_1", CubeListBuilder.create().texOffs(264, 8)
				.addBox(-2.9479F, -3.1698F, -0.1972F, 5.8958F, 6.3396F, 4.0573F, new CubeDeformation(0.0F))
				.texOffs(264, 8).addBox(-3.603F, -3.522F, 2.5077F, 7.206F, 7.044F, 0.6762F, new CubeDeformation(0.0F))
				.texOffs(520, 136)
				.addBox(-2.6204F, -3.522F, 0.479F, 2.2928F, 0.7044F, 1.6906F, new CubeDeformation(0.0F))
				.texOffs(520, 136)
				.addBox(0.3275F, -3.522F, 0.479F, 2.2928F, 0.7044F, 1.6906F, new CubeDeformation(0.0F)).texOffs(8, 136)
				.addBox(-3.603F, -1.4088F, 0.479F, 0.6551F, 2.8176F, 2.3668F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(2.9479F, -1.4088F, 0.479F, 0.6551F, 2.8176F, 2.3668F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 2.1132F, 4.9308F, -0.6109F, 0.0F, 0.0F));

		PartDefinition queue_pique_1_r1 = queue_1.addOrReplaceChild("queue_pique_1_r1",
				CubeListBuilder.create().texOffs(264, 8).addBox(-0.6551F, -1.0566F, -0.6762F, 1.3102F, 2.1132F, 1.3524F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -4.2264F, 1.4933F, 0.2618F, 0.0F, 0.0F));

		PartDefinition queue_2 = queue_1.addOrReplaceChild("queue_2", CubeListBuilder.create().texOffs(264, 8)
				.addBox(-2.6204F, -2.8176F, -0.3522F, 5.2407F, 5.6352F, 4.0573F, new CubeDeformation(0.0F))
				.texOffs(264, 8)
				.addBox(-3.2754F, -3.1698F, 2.3527F, 6.5509F, 6.3396F, 0.6762F, new CubeDeformation(0.0F))
				.texOffs(520, 136)
				.addBox(-2.2928F, -3.1698F, 0.324F, 1.9653F, 0.7044F, 1.6906F, new CubeDeformation(0.0F))
				.texOffs(520, 136)
				.addBox(0.3275F, -3.1698F, 0.324F, 1.9653F, 0.7044F, 1.6906F, new CubeDeformation(0.0F)).texOffs(8, 136)
				.addBox(-3.2754F, -1.4088F, 0.324F, 0.6551F, 2.8176F, 2.3668F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(2.6204F, -1.4088F, 0.324F, 0.6551F, 2.8176F, 2.3668F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 3.8742F, -0.2618F, 0.0F, 0.0F));

		PartDefinition queue_pique_2_r1 = queue_2.addOrReplaceChild("queue_pique_2_r1",
				CubeListBuilder.create().texOffs(264, 8).addBox(-0.6551F, -1.0566F, -0.6762F, 1.3102F, 2.1132F, 1.3524F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -3.8742F, 1.3384F, 0.2618F, 0.0F, 0.0F));

		PartDefinition queue_3 = queue_2.addOrReplaceChild("queue_3",
				CubeListBuilder.create().texOffs(264, 8)
						.addBox(-2.2928F, -2.4654F, -0.5072F, 4.5856F, 4.9308F, 4.0573F, new CubeDeformation(0.0F))
						.texOffs(264, 8)
						.addBox(-2.9479F, -2.8176F, 2.1977F, 5.8958F, 5.6352F, 0.6762F, new CubeDeformation(0.0F))
						.texOffs(520, 136)
						.addBox(-1.9653F, -2.8176F, 0.1691F, 1.6377F, 0.7044F, 1.6906F, new CubeDeformation(0.0F))
						.texOffs(520, 136)
						.addBox(0.3275F, -2.8176F, 0.1691F, 1.6377F, 0.7044F, 1.6906F, new CubeDeformation(0.0F))
						.texOffs(8, 136)
						.addBox(-2.9479F, -1.4088F, 0.1691F, 0.6551F, 2.8176F, 2.3668F, new CubeDeformation(0.0F))
						.texOffs(264, 264).addBox(2.2928F, -1.4088F, 0.1691F, 0.6551F, 2.8176F, 2.3668F,
								new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 3.8742F));

		PartDefinition queue_pique_3_r1 = queue_3.addOrReplaceChild("queue_pique_3_r1",
				CubeListBuilder.create().texOffs(264, 8).addBox(-0.6551F, -1.0566F, -0.6762F, 1.3102F, 2.1132F, 1.3524F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -3.522F, 1.1834F, 0.2618F, 0.0F, 0.0F));

		PartDefinition queue_4 = queue_3.addOrReplaceChild("queue_4",
				CubeListBuilder.create().texOffs(264, 8)
						.addBox(-1.9653F, -2.1132F, -0.6621F, 3.9305F, 4.2264F, 4.0573F, new CubeDeformation(0.0F))
						.texOffs(264, 8)
						.addBox(-2.6204F, -2.4654F, 2.0428F, 5.2407F, 4.9308F, 0.6762F, new CubeDeformation(0.0F))
						.texOffs(520, 136)
						.addBox(-1.6377F, -2.4654F, 0.0141F, 1.3102F, 0.7044F, 1.6906F, new CubeDeformation(0.0F))
						.texOffs(520, 136)
						.addBox(0.3275F, -2.4654F, 0.0141F, 1.3102F, 0.7044F, 1.6906F, new CubeDeformation(0.0F))
						.texOffs(8, 136)
						.addBox(-2.6204F, -1.4088F, 0.0141F, 0.6551F, 2.8176F, 2.3668F, new CubeDeformation(0.0F))
						.texOffs(264, 264)
						.addBox(1.9653F, -1.4088F, 0.0141F, 0.6551F, 2.8176F, 2.3668F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 3.8742F, 0.1745F, 0.0F, 0.0F));

		PartDefinition queue_pique_4_r1 = queue_4.addOrReplaceChild("queue_pique_4_r1",
				CubeListBuilder.create().texOffs(264, 8).addBox(-0.6551F, -1.0566F, -0.6762F, 1.3102F, 2.1132F, 1.3524F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -3.1698F, 1.0284F, 0.2618F, 0.0F, 0.0F));

		PartDefinition queue_5 = queue_4.addOrReplaceChild("queue_5",
				CubeListBuilder.create().texOffs(264, 8)
						.addBox(-1.6377F, -1.761F, -0.8171F, 3.2754F, 3.522F, 4.0573F, new CubeDeformation(0.0F))
						.texOffs(264, 8)
						.addBox(-2.2928F, -2.1132F, 1.8878F, 4.5856F, 4.2264F, 0.6762F, new CubeDeformation(0.0F))
						.texOffs(520, 136)
						.addBox(-1.3102F, -2.1132F, -0.1409F, 0.9826F, 0.7044F, 1.6906F, new CubeDeformation(0.0F))
						.texOffs(520, 136)
						.addBox(0.3275F, -2.1132F, -0.1409F, 0.9826F, 0.7044F, 1.6906F, new CubeDeformation(0.0F))
						.texOffs(264, 8)
						.addBox(-2.2928F, -1.4088F, -0.1409F, 0.6551F, 2.8176F, 2.3668F, new CubeDeformation(0.0F))
						.texOffs(264, 8)
						.addBox(1.6377F, -1.4088F, -0.1409F, 0.6551F, 2.8176F, 2.3668F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 3.8742F, 0.2618F, 0.0F, 0.0F));

		PartDefinition queue_pique_5_r1 = queue_5.addOrReplaceChild("queue_pique_5_r1",
				CubeListBuilder.create().texOffs(264, 8).addBox(-0.6551F, -1.0566F, -0.6762F, 1.3102F, 2.1132F, 1.3524F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.8176F, 0.8735F, 0.2618F, 0.0F, 0.0F));

		PartDefinition queue_6 = queue_5.addOrReplaceChild("queue_6",
				CubeListBuilder.create().texOffs(264, 8)
						.addBox(-1.3102F, -1.4088F, -0.9721F, 2.6204F, 2.8176F, 4.0573F, new CubeDeformation(0.0F))
						.texOffs(264, 8)
						.addBox(-1.9653F, -1.761F, 1.7328F, 3.9305F, 3.522F, 0.6762F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 3.8742F, 0.3491F, 0.0F, 0.0F));

		PartDefinition queue_pointe = queue_6.addOrReplaceChild("queue_pointe", CubeListBuilder.create(),
				PartPose.offset(0.0F, 0.0F, 3.8742F));

		PartDefinition pointe_cristal_4_r1 = queue_pointe.addOrReplaceChild("pointe_cristal_4_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.4913F, -1.761F, -0.6762F, 0.9826F, 3.522F, 1.3524F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.1464F, -1.761F, -1.4651F, 0.3491F, 0.0F, -0.3491F));

		PartDefinition pointe_cristal_3_r1 = queue_pointe.addOrReplaceChild("pointe_cristal_3_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.4913F, -1.761F, -0.6762F, 0.9826F, 3.522F, 1.3524F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.4913F, -1.4088F, -2.1414F, 0.2618F, 0.0F, 0.2618F));

		PartDefinition pointe_cristal_2_r1 = queue_pointe.addOrReplaceChild("pointe_cristal_2_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.6551F, -1.4088F, -1.0143F, 1.3102F, 2.8176F,
						2.0287F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-0.3275F, 0.0F, -1.4651F, -0.3491F, 0.0F, -0.2618F));

		PartDefinition pointe_cristal_1_r1 = queue_pointe.addOrReplaceChild("pointe_cristal_1_r1",
				CubeListBuilder.create().texOffs(520, 136).addBox(-0.6551F, -2.1132F, -0.6762F, 1.3102F, 4.2264F,
						1.3524F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -2.8176F, -1.8033F, 0.5236F, 0.0F, 0.0F));

		PartDefinition jambe_av_g = boss.addOrReplaceChild("jambe_av_g", CubeListBuilder.create().texOffs(8, 136)
				.addBox(-3.0377F, -1.4968F, -4.3673F, 8.083F, 11.6226F, 8.6993F, new CubeDeformation(0.0F))
				.texOffs(520, 136)
				.addBox(0.7343F, -0.5283F, -5.371F, 0.5389F, 9.6855F, 1.0038F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-3.5766F, -0.5283F, -3.0289F, 0.5389F, 7.7484F, 6.0226F, new CubeDeformation(0.0F))
				.texOffs(8, 136).addBox(0.4649F, 0.4402F, 4.332F, 1.0777F, 9.6855F, 1.0038F, new CubeDeformation(0.0F))
				.texOffs(8, 136)
				.addBox(-4.0855F, -0.7044F, -3.522F, 1.0566F, 9.5094F, 7.044F, new CubeDeformation(0.0F))
				.texOffs(8, 136).addBox(-1.761F, -0.3522F, -5.283F, 5.6352F, 8.805F, 0.9157F, new CubeDeformation(0.0F))
				.texOffs(8, 8)
				.addBox(-2.8176F, -1.6201F, -3.8742F, 7.7484F, 0.8453F, 7.7484F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-0.3522F, 2.1132F, -5.4415F, 2.8176F, 2.1132F, 0.1409F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-0.3522F, 4.9308F, -5.4415F, 2.8176F, 2.1132F, 0.1409F, new CubeDeformation(0.0F))
				.texOffs(264, 136).addBox(-4.2616F, 1.0566F, -1.761F, 0.2113F, 5.6352F, 2.8176F,
						new CubeDeformation(0.0F)),
				PartPose.offset(-6.6918F, -21.1319F, 0.3522F));

		PartDefinition debris_cuisse_av_g = jambe_av_g
				.addOrReplaceChild(
						"debris_cuisse_av_g", CubeListBuilder.create().texOffs(8, 136).addBox(-3.3071F, 0.4402F,
								-4.7019F, 8.6218F, 5.8113F, 9.3685F, new CubeDeformation(0.0F)),
						PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition genou_av_g = jambe_av_g.addOrReplaceChild("genou_av_g", CubeListBuilder.create().texOffs(8, 136)
				.addBox(-2.4989F, 1.4088F, -3.6981F, 7.0052F, 4.8427F, 7.361F, new CubeDeformation(0.0F))
				.texOffs(8, 136).addBox(-3.0377F, 5.283F, -4.0327F, 8.083F, 10.654F, 8.0301F, new CubeDeformation(0.0F))
				.texOffs(8, 136)
				.addBox(-3.3071F, 9.1572F, -4.3673F, 8.6218F, 5.8113F, 8.6993F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(0.7343F, 6.2515F, -5.0364F, 0.5389F, 8.7169F, 1.0038F, new CubeDeformation(0.0F))
				.texOffs(8, 136)
				.addBox(-0.3434F, 1.4088F, -5.7056F, 2.6943F, 4.3585F, 2.0075F, new CubeDeformation(0.0F))
				.texOffs(8, 136).addBox(0.4649F, 1.8931F, -7.044F, 1.0777F, 2.4214F, 1.6729F, new CubeDeformation(0.0F))
				.texOffs(520, 136)
				.addBox(-3.846F, 10.1257F, -1.0214F, 1.0777F, 4.8427F, 2.0075F, new CubeDeformation(0.0F))
				.texOffs(8, 136)
				.addBox(-2.4989F, 1.4088F, -8.3823F, 7.0052F, 8.7169F, 1.3384F, new CubeDeformation(0.0F))
				.texOffs(264, 136)
				.addBox(-1.2327F, 5.7761F, -8.7698F, 4.4025F, 0.9157F, 0.3874F, new CubeDeformation(0.0F))
				.texOffs(8, 136)
				.addBox(-2.1132F, 2.1132F, -8.5937F, 6.3396F, 3.8742F, 0.2818F, new CubeDeformation(0.0F))
				.texOffs(8, 136)
				.addBox(-1.0566F, 2.8176F, -8.8754F, 4.2264F, 2.1132F, 0.2818F, new CubeDeformation(0.0F))
				.texOffs(520, 392)
				.addBox(0.3522F, 3.1698F, -9.1219F, 1.4088F, 1.0566F, 0.2465F, new CubeDeformation(0.0F))
				.texOffs(8, 136).addBox(-1.761F, 10.566F, -5.283F, 5.6352F, 3.8742F, 1.2679F, new CubeDeformation(0.0F))
				.texOffs(8, 136).addBox(0.0F, 9.8616F, -5.9874F, 2.1132F, 4.5786F, 0.7044F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-0.3522F, 11.2704F, -4.1736F, 2.8176F, 2.4654F, 0.1409F, new CubeDeformation(0.0F))
				.texOffs(264, 136).addBox(-3.4868F, 10.2138F, -2.4654F, 0.2113F, 3.8742F, 1.4088F,
						new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 7.7484F, 0.0F));

		PartDefinition pied_av_g = genou_av_g.addOrReplaceChild("pied_av_g", CubeListBuilder.create().texOffs(8, 136)
				.addBox(-3.5766F, 5.5912F, -6.0402F, 9.1607F, 5.327F, 9.7031F, new CubeDeformation(0.0F))
				.texOffs(264, 8).addBox(3.6981F, 7.5282F, -7.3786F, 1.886F, 3.3899F, 1.3384F, new CubeDeformation(0.0F))
				.texOffs(8, 136)
				.addBox(0.1955F, 7.5282F, -7.3786F, 1.6166F, 3.3899F, 1.3384F, new CubeDeformation(0.0F))
				.texOffs(8, 136)
				.addBox(-3.5766F, 7.5282F, -7.3786F, 1.886F, 3.3899F, 1.3384F, new CubeDeformation(0.0F))
				.texOffs(8, 136).addBox(-0.8823F, 6.5597F, 3.6629F, 3.772F, 3.3899F, 1.0038F, new CubeDeformation(0.0F))
				.texOffs(8, 136)
				.addBox(2.8898F, 7.5282F, -9.3861F, 2.1555F, 3.3899F, 2.0075F, new CubeDeformation(0.0F))
				.texOffs(8, 136)
				.addBox(-0.3434F, 7.5282F, -9.3861F, 2.9638F, 3.3899F, 2.0075F, new CubeDeformation(0.0F))
				.texOffs(8, 136)
				.addBox(-3.0377F, 7.5282F, -9.3861F, 2.4249F, 3.3899F, 2.0075F, new CubeDeformation(0.0F))
				.texOffs(8, 136)
				.addBox(-1.761F, 4.7547F, -4.9308F, 5.6352F, 1.9371F, 7.7484F, new CubeDeformation(0.0F))
				.texOffs(8, 136).addBox(-1.0566F, 7.7484F, 3.522F, 4.9308F, 3.1698F, 1.4088F,
						new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 9.8616F, 0.0F));

		PartDefinition jambe_av_d = boss.addOrReplaceChild("jambe_av_d", CubeListBuilder.create().texOffs(264, 264)
				.addBox(-5.0452F, -1.4968F, -4.3673F, 8.083F, 11.6226F, 8.6993F, new CubeDeformation(0.0F))
				.texOffs(520, 136)
				.addBox(-2.3509F, -0.5283F, -5.371F, 2.6943F, 9.6855F, 1.0038F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(3.0377F, -0.5283F, -3.0289F, 0.5389F, 7.7484F, 6.0226F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(-1.5426F, 0.4402F, 4.332F, 1.0777F, 9.6855F, 1.0038F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(4.0855F, -0.7044F, -3.522F, -1.0566F, 9.5094F, 7.044F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(1.761F, -0.3522F, -5.283F, -5.6352F, 8.805F, 0.9157F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(2.8176F, -1.6201F, -3.8742F, -7.7484F, 0.8453F, 7.7484F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-2.4654F, 2.1132F, -5.4415F, 2.8176F, 2.1132F, 0.1409F, new CubeDeformation(0.0F))
				.texOffs(520, 8)
				.addBox(-2.4654F, 4.9308F, -5.4415F, 2.8176F, 2.1132F, 0.1409F, new CubeDeformation(0.0F))
				.texOffs(776, 136).addBox(4.0503F, 1.0566F, -1.761F, 0.2113F, 5.6352F, 2.8176F,
						new CubeDeformation(0.0F)),
				PartPose.offset(6.6918F, -21.1319F, 0.3522F));

		PartDefinition debris_cuisse_av_d = jambe_av_d
				.addOrReplaceChild(
						"debris_cuisse_av_d", CubeListBuilder.create().texOffs(264, 264).addBox(-5.3147F, 0.4402F,
								-4.7019F, 8.6218F, 5.8113F, 9.3685F, new CubeDeformation(0.0F)),
						PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition genou_av_d = jambe_av_d.addOrReplaceChild("genou_av_d", CubeListBuilder.create()
				.texOffs(264, 264)
				.addBox(-4.5064F, 1.4088F, -3.6981F, 7.0052F, 4.8427F, 7.361F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(-5.0452F, 5.283F, -4.0327F, 8.083F, 10.654F, 8.0301F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(-5.3147F, 9.1572F, -4.3673F, 8.6218F, 5.8113F, 8.6993F, new CubeDeformation(0.0F)).texOffs(8, 8)
				.addBox(-1.2732F, 6.2515F, -5.0364F, 0.5389F, 8.7169F, 1.0038F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(-2.3509F, 1.4088F, -5.7056F, 2.6943F, 4.3585F, 2.0075F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(-1.5426F, 1.8931F, -7.044F, 1.0777F, 2.4214F, 1.6729F, new CubeDeformation(0.0F))
				.texOffs(520, 136)
				.addBox(2.7683F, 10.1257F, -1.0214F, 1.0777F, 4.8427F, 2.0075F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(-4.5064F, 1.4088F, -8.3823F, 7.0052F, 8.7169F, 1.3384F, new CubeDeformation(0.0F))
				.texOffs(264, 136)
				.addBox(-3.1698F, 5.7761F, -8.7698F, 4.4025F, 0.9157F, 0.3874F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(2.1132F, 2.1132F, -8.5937F, -6.3396F, 3.8742F, 0.2818F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(1.0566F, 2.8176F, -8.8754F, -4.2264F, 2.1132F, 0.2818F, new CubeDeformation(0.0F))
				.texOffs(520, 392)
				.addBox(-0.3522F, 3.1698F, -9.1219F, -1.4088F, 1.0566F, 0.2465F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(1.761F, 10.566F, -5.283F, -5.6352F, 3.8742F, 1.2679F, new CubeDeformation(0.0F))
				.texOffs(264, 264)
				.addBox(0.0F, 9.8616F, -5.9874F, -2.1132F, 4.5786F, 0.7044F, new CubeDeformation(0.0F)).texOffs(520, 8)
				.addBox(-2.4654F, 11.2704F, -4.1736F, 2.8176F, 2.4654F, 0.1409F, new CubeDeformation(0.0F))
				.texOffs(776, 136).addBox(3.2754F, 10.2138F, -2.4654F, 0.2113F, 3.8742F, 1.4088F,
						new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 7.7484F, 0.0F));

		PartDefinition pied_av_d = genou_av_d.addOrReplaceChild("pied_av_d",
				CubeListBuilder.create().texOffs(264, 264)
						.addBox(-5.5841F, 5.5912F, -6.0402F, 9.1607F, 5.327F, 9.7031F, new CubeDeformation(0.0F))
						.texOffs(264, 8)
						.addBox(-5.5841F, 7.5282F, -7.3786F, 1.886F, 3.3899F, 1.3384F, new CubeDeformation(0.0F))
						.texOffs(264, 264)
						.addBox(-1.8121F, 7.5282F, -7.3786F, 1.6166F, 3.3899F, 1.3384F, new CubeDeformation(0.0F))
						.texOffs(264, 264)
						.addBox(1.6906F, 7.5282F, -7.3786F, 1.886F, 3.3899F, 1.3384F, new CubeDeformation(0.0F))
						.texOffs(264, 264)
						.addBox(-2.8898F, 6.5597F, 3.6629F, 3.772F, 3.3899F, 1.0038F, new CubeDeformation(0.0F))
						.texOffs(264, 264)
						.addBox(-5.0452F, 7.5282F, -9.3861F, 2.1555F, 3.3899F, 2.0075F, new CubeDeformation(0.0F))
						.texOffs(264, 264)
						.addBox(-2.6204F, 7.5282F, -9.3861F, 2.9638F, 3.3899F, 2.0075F, new CubeDeformation(0.0F))
						.texOffs(264, 264)
						.addBox(0.6128F, 7.5282F, -9.3861F, 2.4249F, 3.3899F, 2.0075F, new CubeDeformation(0.0F))
						.texOffs(264, 264)
						.addBox(1.761F, 4.7547F, -4.9308F, -5.6352F, 1.9371F, 7.7484F, new CubeDeformation(0.0F))
						.texOffs(264, 264).addBox(1.0566F, 7.7484F, 3.522F, -4.9308F, 3.1698F, 1.4088F,
								new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 9.8616F, 0.0F));

		PartDefinition epave = boss.addOrReplaceChild("epave", CubeListBuilder.create(),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition epave_14_r1 = epave.addOrReplaceChild("epave_14_r1",
				CubeListBuilder.create().texOffs(264, 264).addBox(-0.7044F, -1.2327F, -0.7044F, 1.4088F, 2.4654F,
						1.4088F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.3396F, 6.1635F, 4.2264F, -0.1745F, 0.0F, -0.3491F));

		PartDefinition epave_13_r1 = epave.addOrReplaceChild("epave_13_r1",
				CubeListBuilder.create().texOffs(8, 136).addBox(-0.7044F, -0.8805F, -0.7044F, 1.4088F, 1.761F, 1.4088F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-7.044F, 6.5157F, -3.522F, 0.0F, 0.0F, 0.4363F));

		PartDefinition epave_12_r1 = epave.addOrReplaceChild("epave_12_r1",
				CubeListBuilder.create().texOffs(264, 8).addBox(-1.0566F, -1.0566F, -1.0566F, 2.1132F, 2.1132F, 2.1132F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.3522F, 6.3396F, 7.3962F, 0.1745F, 0.0F, -0.1745F));

		PartDefinition epave_11_r1 = epave.addOrReplaceChild("epave_11_r1",
				CubeListBuilder.create().texOffs(8, 136).addBox(-1.0566F, -1.4088F, -1.0566F, 2.1132F, 2.8176F, 2.1132F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.9874F, 5.9874F, 3.1698F, -0.1745F, 0.0F, 0.2618F));

		PartDefinition epave_10_r1 = epave.addOrReplaceChild("epave_10_r1",
				CubeListBuilder.create().texOffs(264, 264).addBox(-0.7044F, -1.5849F, -0.7044F, 1.4088F, 3.1698F,
						1.4088F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.9308F, 5.8113F, -2.1132F, 0.0F, 0.0F, -0.3491F));

		PartDefinition epave_9_r1 = epave.addOrReplaceChild("epave_9_r1",
				CubeListBuilder.create().texOffs(8, 136).addBox(-0.8805F, -1.761F, -0.7044F, 1.761F, 3.522F, 1.4088F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.2893F, 5.6352F, -1.4088F, 0.0F, 0.0F, 0.3491F));

		PartDefinition epave_8_r1 = epave.addOrReplaceChild("epave_8_r1",
				CubeListBuilder.create().texOffs(264, 8).addBox(-2.1132F, -0.8805F, -1.4088F, 4.2264F, 1.761F, 2.8176F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.4088F, 6.5157F, 9.1572F, 0.0F, 0.4363F, 0.0F));

		PartDefinition epave_7_r1 = epave.addOrReplaceChild("epave_7_r1",
				CubeListBuilder.create().texOffs(264, 8).addBox(-2.1132F, -0.8805F, -1.761F, 4.2264F, 1.761F, 3.522F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 6.5157F, -2.4654F, 0.0F, -0.5236F, 0.0F));

		PartDefinition epave_6_r1 = epave.addOrReplaceChild("epave_6_r1",
				CubeListBuilder.create().texOffs(8, 136).addBox(-2.4654F, -1.0566F, -2.8176F, 4.9308F, 2.1132F, 5.6352F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.6918F, 6.3396F, 4.9308F, 0.0F, 0.2618F, 0.0F));

		PartDefinition epave_5_r1 = epave.addOrReplaceChild("epave_5_r1",
				CubeListBuilder.create().texOffs(264, 8).addBox(-3.1698F, -2.1132F, -2.8176F, 6.3396F, 4.2264F, 5.6352F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.0566F, 5.283F, 4.2264F, 0.0F, -0.1745F, 0.0F));

		PartDefinition epave_4_r1 = epave.addOrReplaceChild("epave_4_r1",
				CubeListBuilder.create().texOffs(264, 264).addBox(-2.4654F, -1.4088F, -2.4654F, 4.9308F, 2.8176F,
						4.9308F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(7.3962F, 5.9874F, 2.4654F, 0.0F, 0.3491F, 0.0F));

		PartDefinition epave_3_r1 = epave.addOrReplaceChild("epave_3_r1",
				CubeListBuilder.create().texOffs(8, 136).addBox(-2.8176F, -1.2327F, -2.4654F, 5.6352F, 2.4654F, 4.9308F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.3396F, 6.1635F, -3.8742F, 0.0F, -0.4363F, 0.0F));

		PartDefinition epave_2_r1 = epave.addOrReplaceChild("epave_2_r1",
				CubeListBuilder.create().texOffs(264, 8).addBox(-2.8176F, -1.5849F, -2.4654F, 5.6352F, 3.1698F, 4.9308F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 5.8113F, -5.9874F, 0.0F, 0.1745F, 0.0F));

		PartDefinition epave_1_r1 = epave.addOrReplaceChild("epave_1_r1",
				CubeListBuilder.create().texOffs(264, 264).addBox(-2.4654F, -1.0566F, -2.4654F, 4.9308F, 2.1132F,
						4.9308F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(5.9874F, 6.3396F, -4.5786F, 0.0F, -0.2618F, 0.0F));

		return LayerDefinition.create(meshdefinition, 1024, 512);
	}

	@Override
	public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
			float headPitch) {

	}

	@Override
	public void renderToBuffer(PoseStack poseStack, VertexConsumer vertexConsumer, int packedLight, int packedOverlay,
			float red, float green, float blue, float alpha) {
		boss.render(poseStack, vertexConsumer, packedLight, packedOverlay, red, green, blue, alpha);
	}
}