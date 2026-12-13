// Made with Blockbench 5.2.4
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

		PartDefinition bassin = boss.addOrReplaceChild("bassin",
				CubeListBuilder.create().texOffs(16, 16)
						.addBox(-5.2F, -2.8719F, -4.4F, 10.4F, 5.0F, 8.8F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-4.9F, -2.6719F, -5.2F, 9.8F, 4.0F, 0.9F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-4.9F, -2.6719F, -5.3F, 9.8F, 0.8F, 1.1F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-4.7F, 0.8781F, -5.3F, 9.4F, 0.45F, 0.85F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-6.6F, -4.8719F, -5.0F, 13.2F, 2.2F, 10.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-6.4F, -5.0219F, -4.8F, 12.8F, 0.45F, 9.6F, new CubeDeformation(0.0F)).texOffs(608, 400)
						.addBox(-6.45F, -4.0719F, -5.12F, 12.9F, 0.7F, 10.24F, new CubeDeformation(0.0F))
						.texOffs(544, 16).addBox(-1.8F, -4.9719F, -5.35F, 3.6F, 2.6F, 0.35F, new CubeDeformation(0.0F))
						.texOffs(32, 112).addBox(-1.0F, -4.5719F, -5.45F, 2.0F, 1.7F, 0.15F, new CubeDeformation(0.0F))
						.texOffs(16, 16).addBox(-4.4F, -5.8719F, -3.6F, 8.8F, 1.1F, 7.2F, new CubeDeformation(0.0F))
						.texOffs(272, 48).addBox(-4.2F, -6.0719F, -3.4F, 8.4F, 0.4F, 6.8F, new CubeDeformation(0.0F))
						.texOffs(16, 16).addBox(-2.8F, -2.3719F, -5.5F, 5.6F, 3.5F, 1.0F, new CubeDeformation(0.0F))
						.texOffs(272, 48).addBox(-2.3F, 0.9281F, -5.65F, 4.6F, 2.1F, 1.0F, new CubeDeformation(0.0F))
						.texOffs(272, 48).addBox(-1.5F, 2.8281F, -5.55F, 3.0F, 1.6F, 0.85F, new CubeDeformation(0.0F))
						.texOffs(544, 16).addBox(-1.2F, 4.1281F, -5.6F, 2.4F, 0.4F, 0.8F, new CubeDeformation(0.0F))
						.texOffs(544, 16).addBox(-0.55F, -1.7719F, -5.7F, 1.1F, 5.3F, 0.3F, new CubeDeformation(0.0F))
						.texOffs(16, 16).addBox(-8.6F, -3.3719F, -4.9F, 4.4F, 2.7F, 8.8F, new CubeDeformation(0.0F))
						.texOffs(528, 80).addBox(-8.6F, -3.3719F, -4.8F, 4.4F, 0.4F, 8.6F, new CubeDeformation(0.0F))
						.texOffs(16, 16).addBox(-8.0F, -0.8719F, -5.1F, 4.1F, 2.8F, 8.8F, new CubeDeformation(0.0F))
						.texOffs(544, 16).addBox(-7.8F, 1.5281F, -5.2F, 3.8F, 0.5F, 8.8F, new CubeDeformation(0.0F))
						.texOffs(16, 16).addBox(-6.9F, -0.2719F, -5.4F, 3.9F, 2.9F, 1.6F, new CubeDeformation(0.0F))
						.texOffs(544, 16).addBox(-6.7F, 2.3281F, -5.5F, 3.5F, 0.4F, 1.6F, new CubeDeformation(0.0F))
						.texOffs(16, 16).addBox(4.2F, -3.3719F, -4.9F, 4.4F, 2.7F, 8.8F, new CubeDeformation(0.0F))
						.texOffs(528, 80).addBox(4.2F, -3.3719F, -4.8F, 4.4F, 0.4F, 8.6F, new CubeDeformation(0.0F))
						.texOffs(16, 16).addBox(3.9F, -0.8719F, -5.1F, 4.1F, 2.8F, 8.8F, new CubeDeformation(0.0F))
						.texOffs(544, 16).addBox(4.0F, 1.5281F, -5.2F, 3.8F, 0.5F, 8.8F, new CubeDeformation(0.0F))
						.texOffs(16, 16).addBox(3.0F, -0.2719F, -5.4F, 3.9F, 2.9F, 1.6F, new CubeDeformation(0.0F))
						.texOffs(544, 16).addBox(3.2F, 2.3281F, -5.5F, 3.5F, 0.4F, 1.6F, new CubeDeformation(0.0F))
						.texOffs(16, 16).addBox(-10.4F, -3.4719F, -4.2F, 3.4F, 4.0F, 8.4F, new CubeDeformation(0.0F))
						.texOffs(544, 16).addBox(-10.4F, -3.4719F, -4.0F, 3.4F, 0.4F, 8.0F, new CubeDeformation(0.0F))
						.texOffs(608, 400).addBox(-9.8F, -1.2719F, -4.35F, 1.8F, 0.6F, 0.15F, new CubeDeformation(0.0F))
						.texOffs(16, 16).addBox(7.0F, -3.4719F, -4.2F, 3.4F, 4.0F, 8.4F, new CubeDeformation(0.0F))
						.texOffs(544, 16).addBox(7.0F, -3.4719F, -4.0F, 3.4F, 0.4F, 8.0F, new CubeDeformation(0.0F))
						.texOffs(608, 400).addBox(8.0F, -1.2719F, -4.35F, 1.8F, 0.6F, 0.15F, new CubeDeformation(0.0F))
						.texOffs(16, 16).addBox(-4.7F, -2.8719F, 4.2F, 9.4F, 4.6F, 1.5F, new CubeDeformation(0.0F))
						.texOffs(608, 400).addBox(-4.5F, -0.8719F, 5.6F, 9.0F, 0.8F, 0.25F, new CubeDeformation(0.0F))
						.texOffs(16, 16).addBox(-3.6F, -2.4719F, 4.4F, 7.2F, 5.4F, 2.1F, new CubeDeformation(0.0F))
						.texOffs(544, 16).addBox(-3.2F, -1.8719F, 6.4F, 6.4F, 4.2F, 0.4F, new CubeDeformation(0.0F))
						.texOffs(32, 112).addBox(-7.6F, -1.6719F, -2.6F, 2.4F, 3.4F, 5.2F, new CubeDeformation(0.0F))
						.texOffs(544, 16).addBox(-7.9F, -1.0719F, -1.8F, 0.4F, 2.2F, 3.6F, new CubeDeformation(0.0F))
						.texOffs(32, 112).addBox(5.2F, -1.6719F, -2.6F, 2.4F, 3.4F, 5.2F, new CubeDeformation(0.0F))
						.texOffs(544, 16).addBox(7.5F, -1.0719F, -1.8F, 0.4F, 2.2F, 3.6F, new CubeDeformation(0.0F))
						.texOffs(16, 16).addBox(-3.3F, 1.3281F, -4.6F, 6.6F, 5.0F, 2.4F, new CubeDeformation(0.0F))
						.texOffs(272, 48).addBox(-2.0F, 6.1281F, -4.25F, 4.0F, 1.5F, 1.85F, new CubeDeformation(0.0F))
						.texOffs(544, 16).addBox(-1.55F, 7.3781F, -4.35F, 3.1F, 0.45F, 1.85F, new CubeDeformation(0.0F))
						.texOffs(544, 16).addBox(-0.5F, 1.5281F, -4.82F, 1.0F, 6.0F, 0.24F, new CubeDeformation(0.0F))
						.texOffs(272, 48).addBox(-2.95F, 1.1781F, -4.7F, 5.9F, 0.45F, 2.3F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -21.1319F, 0.0F));

		PartDefinition torse = bassin.addOrReplaceChild("torse", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-4.6F, -6.5587F, -4.7F, 9.2F, 3.6F, 8.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-4.2F, -4.5587F, -5.2F, 8.4F, 1.4F, 0.7F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-4.0F, -3.3587F, -5.25F, 8.0F, 0.4F, 0.65F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-5.8F, -9.9587F, -5.6F, 11.6F, 4.2F, 9.8F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-3.9F, -6.1587F, -5.9F, 7.8F, 1.6F, 1.3F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.75F, -4.9087F, -6.0F, 7.5F, 0.35F, 1.3F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-4.3F, -7.7587F, -5.9F, 8.6F, 1.6F, 1.3F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-4.15F, -6.5087F, -6.0F, 8.3F, 0.35F, 1.3F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-4.7F, -9.5587F, -5.9F, 9.4F, 1.8F, 1.3F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-4.55F, -8.1087F, -6.0F, 9.1F, 0.35F, 1.3F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-5.1F, -11.1587F, -5.9F, 10.2F, 1.6F, 1.3F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-4.95F, -9.9087F, -6.0F, 9.9F, 0.35F, 1.3F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-7.0F, -10.7587F, -4.9F, 2.4F, 5.2F, 8.1F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-6.8F, -6.9587F, -5.0F, 2.0F, 0.4F, 0.15F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-6.8F, -8.7587F, -5.0F, 2.0F, 0.4F, 0.15F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(4.6F, -10.7587F, -4.9F, 2.4F, 5.2F, 8.1F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(4.8F, -6.9587F, -5.0F, 2.0F, 0.4F, 0.15F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(4.8F, -8.7587F, -5.0F, 2.0F, 0.4F, 0.15F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-8.4F, -22.3587F, -6.5F, 16.8F, 12.6F, 11.4F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-9.2F, -17.1587F, -4.6F, 2.6F, 7.2F, 8.2F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(6.6F, -17.1587F, -4.6F, 2.6F, 7.2F, 8.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-9.1F, -11.0587F, -4.4F, 1.7F, 0.5F, 7.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-9.1F, -13.0587F, -4.4F, 1.7F, 0.5F, 7.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-9.1F, -15.0587F, -4.4F, 1.7F, 0.5F, 7.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(7.4F, -11.0587F, -4.4F, 1.7F, 0.5F, 7.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(7.4F, -13.0587F, -4.4F, 1.7F, 0.5F, 7.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(7.4F, -15.0587F, -4.4F, 1.7F, 0.5F, 7.0F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-9.05F, -11.9587F, 2.6F, 1.15F, 0.6F, 0.5F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(7.9F, -11.9587F, 2.6F, 1.15F, 0.6F, 0.5F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.05F, -21.1587F, -7.35F, 0.9F, 11.6F, 1.85F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(2.15F, -21.1587F, -7.35F, 0.9F, 11.6F, 1.85F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.35F, -20.1587F, -7.45F, 0.25F, 9.6F, 1.55F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(2.1F, -20.1587F, -7.45F, 0.25F, 9.6F, 1.55F, new CubeDeformation(0.0F)).texOffs(528, 80)
				.addBox(-2.6F, -21.9587F, -7.1F, 5.2F, 1.0F, 1.7F, new CubeDeformation(0.0F)).texOffs(528, 80)
				.addBox(-2.2F, -9.7587F, -7.0F, 4.4F, 1.2F, 1.5F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-8.8F, -22.7587F, -5.8F, 5.8F, 1.6F, 9.4F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(3.0F, -22.7587F, -5.8F, 5.8F, 1.6F, 9.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-8.6F, -23.0587F, -5.7F, 5.4F, 0.5F, 9.1F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(3.2F, -23.0587F, -5.7F, 5.4F, 0.5F, 9.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-4.4F, -23.5587F, -6.2F, 8.8F, 1.4F, 2.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-4.2F, -23.8087F, -6.1F, 8.4F, 0.45F, 1.8F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-2.6F, -23.0587F, -6.3F, 5.2F, 0.7F, 0.3F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-7.2F, -23.7587F, -4.9F, 3.0F, 2.6F, 8.5F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-7.0F, -24.0587F, -4.7F, 2.9F, 0.5F, 8.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(4.2F, -23.7587F, -4.9F, 3.0F, 2.6F, 8.5F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(4.1F, -24.0587F, -4.7F, 2.9F, 0.5F, 8.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-10.2F, -22.7587F, -3.6F, 3.2F, 2.6F, 8.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-10.0F, -23.1587F, -3.4F, 3.0F, 0.6F, 7.6F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(7.0F, -22.7587F, -3.6F, 3.2F, 2.6F, 8.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(7.0F, -23.1587F, -3.4F, 3.0F, 0.6F, 7.6F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-10.2F, -22.1587F, -4.4F, 2.0F, 4.8F, 8.8F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-10.35F, -21.5587F, -4.1F, 0.45F, 3.6F, 8.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-10.0F, -17.9587F, -4.2F, 1.4F, 1.2F, 8.4F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(8.2F, -22.1587F, -4.4F, 2.0F, 4.8F, 8.8F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(9.9F, -21.5587F, -4.1F, 0.45F, 3.6F, 8.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(8.6F, -17.9587F, -4.2F, 1.4F, 1.2F, 8.4F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-7.4F, -21.3587F, 4.2F, 14.8F, 11.6F, 1.5F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-7.2F, -15.2587F, 5.6F, 14.4F, 0.5F, 0.3F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-5.4F, -9.9587F, 3.8F, 10.8F, 6.4F, 1.3F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-5.2F, -3.8587F, 3.9F, 10.4F, 0.4F, 1.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-4.0F, -25.9587F, -4.2F, 8.0F, 3.8F, 7.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-4.2F, -24.5587F, -4.3F, 8.4F, 0.8F, 7.8F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-5.0F, -24.6587F, -3.9F, 10.0F, 1.0F, 7.8F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-4.5F, -25.4587F, -3.4F, 9.0F, 1.0F, 6.9F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-3.9F, -25.9587F, -2.8F, 7.8F, 0.7F, 5.8F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-4.05F, -26.1087F, -2.95F, 8.1F, 0.25F, 6.05F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -2.1132F, 0.0F));

		PartDefinition plastron_g = torse.addOrReplaceChild("plastron_g", CubeListBuilder.create().texOffs(16, 16)
				.addBox(1.1484F, -6.8015F, -1.8692F, 3.4F, 2.8F, 2.1F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(1.2984F, -4.3515F, -1.9692F, 3.05F, 0.45F, 2.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(2.1984F, -9.6015F, -2.3692F, 2.35F, 3.0F, 2.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.0516F, -9.6015F, -1.7692F, 3.25F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(2.0984F, -12.4015F, -2.1692F, 2.55F, 3.0F, 2.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-0.9016F, -12.4015F, -1.5692F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(1.1984F, -12.8515F, -2.0692F, 3.35F, 0.45F, 2.1F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(0.8984F, -7.8015F, -2.4192F, 0.7F, 0.6F, 0.15F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(1.9984F, -6.9515F, -2.3892F, 2.5F, 0.35F, 2.57F, new CubeDeformation(0.0F)),
				PartPose.offset(-7.7484F, -9.1572F, -4.9308F));

		PartDefinition plastron_d = torse.addOrReplaceChild("plastron_d", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-4.5484F, -6.8015F, -1.8692F, 3.4F, 2.8F, 2.1F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-4.3484F, -4.3515F, -1.9692F, 3.05F, 0.45F, 2.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-4.5484F, -9.6015F, -2.3692F, 2.35F, 3.0F, 2.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.1984F, -9.6015F, -1.7692F, 3.25F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-4.6484F, -12.4015F, -2.1692F, 2.55F, 3.0F, 2.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.0984F, -12.4015F, -1.5692F, 3.0F, 3.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-4.5484F, -12.8515F, -2.0692F, 3.35F, 0.45F, 2.1F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-1.5984F, -7.8015F, -2.4192F, 0.7F, 0.6F, 0.15F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-4.4984F, -6.9515F, -2.3892F, 2.5F, 0.35F, 2.57F, new CubeDeformation(0.0F)),
				PartPose.offset(7.7484F, -9.1572F, -4.9308F));

		PartDefinition noyau_fusion = torse.addOrReplaceChild("noyau_fusion", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-3.2F, -12.5015F, -0.9604F, 6.4F, 1.8F, 2.0F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-3.2F, -2.0015F, -0.9604F, 6.4F, 1.8F, 2.0F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.3F, -10.9015F, -0.9604F, 1.2F, 9.1F, 2.0F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(2.1F, -10.9015F, -0.9604F, 1.2F, 9.1F, 2.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.35F, -10.8015F, -1.2604F, 4.7F, 0.4F, 1.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.35F, -2.1015F, -1.2604F, 4.7F, 0.4F, 1.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(2.0F, -10.6015F, -1.2604F, 0.35F, 8.7F, 1.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.35F, -10.6015F, -1.2604F, 0.35F, 8.7F, 1.6F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-1.9F, -10.5015F, -0.6104F, 3.8F, 0.4F, 0.85F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-1.9F, -2.4015F, -0.6104F, 3.8F, 0.4F, 0.85F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-0.12F, -10.2015F, -0.7104F, 0.24F, 7.9F, 0.65F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -9.1572F, -6.3396F));

		PartDefinition coeur_vert = noyau_fusion.addOrReplaceChild("coeur_vert", CubeListBuilder.create()
				.texOffs(288, 192).addBox(0.12F, -10.2015F, -0.6604F, 1.83F, 7.9F, 0.55F, new CubeDeformation(0.0F))
				.texOffs(320, 176).addBox(0.35F, -8.0015F, -0.7204F, 1.4F, 3.4F, 0.66F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition coeur_bleu = noyau_fusion.addOrReplaceChild("coeur_bleu", CubeListBuilder.create()
				.texOffs(864, 160).addBox(-1.95F, -10.2015F, -0.6604F, 1.83F, 7.9F, 0.55F, new CubeDeformation(0.0F))
				.texOffs(280, 272).addBox(-1.75F, -8.0015F, -0.7204F, 1.4F, 3.4F, 0.66F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition anneau_vert = noyau_fusion.addOrReplaceChild("anneau_vert", CubeListBuilder.create()
				.texOffs(528, 80).addBox(0.15F, -3.7215F, -0.7404F, 1.8F, 0.32F, 0.73F, new CubeDeformation(0.0F))
				.texOffs(528, 80).addBox(0.15F, -6.0715F, -0.7404F, 1.8F, 0.32F, 0.73F, new CubeDeformation(0.0F))
				.texOffs(528, 80).addBox(0.15F, -8.4215F, -0.7404F, 1.8F, 0.32F, 0.73F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition anneau_bleu = noyau_fusion.addOrReplaceChild("anneau_bleu", CubeListBuilder.create()
				.texOffs(528, 80).addBox(-1.95F, -3.7215F, -0.7404F, 1.8F, 0.32F, 0.73F, new CubeDeformation(0.0F))
				.texOffs(528, 80).addBox(-1.95F, -6.0715F, -0.7404F, 1.8F, 0.32F, 0.73F, new CubeDeformation(0.0F))
				.texOffs(528, 80).addBox(-1.95F, -8.4215F, -0.7404F, 1.8F, 0.32F, 0.73F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition cristaux_noyau = noyau_fusion.addOrReplaceChild("cristaux_noyau", CubeListBuilder.create()
				.texOffs(320, 176).addBox(0.9F, -11.0015F, -0.8104F, 0.6F, 0.7F, 0.65F, new CubeDeformation(0.0F))
				.texOffs(280, 272).addBox(-1.5F, -11.0015F, -0.8104F, 0.6F, 0.7F, 0.65F, new CubeDeformation(0.0F))
				.texOffs(320, 176).addBox(0.8F, -2.2015F, -0.8104F, 0.5F, 0.6F, 0.65F, new CubeDeformation(0.0F))
				.texOffs(280, 272).addBox(-1.3F, -2.2015F, -0.8104F, 0.5F, 0.6F, 0.65F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition tete_pivot = torse.addOrReplaceChild("tete_pivot", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-2.64F, -11.7746F, 1.1113F, 5.28F, 9.116F, 4.32F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-1.87F, -10.9266F, 0.4633F, 3.74F, 7.632F, 1.188F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.355F, -4.5136F, 0.7873F, 6.71F, 0.583F, 4.86F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.355F, -6.7396F, 0.7873F, 6.71F, 0.583F, 4.86F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-3.465F, -11.1386F, 5.3233F, 0.44F, 4.24F, 0.702F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(3.025F, -11.1386F, 5.3233F, 0.44F, 4.24F, 0.702F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-1.485F, -10.7146F, -0.5627F, 2.97F, 4.876F, 0.864F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-4.51F, -18.5586F, -7.9607F, 9.02F, 6.36F, 11.232F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-4.862F, -18.1346F, -6.8807F, 0.407F, 5.512F, 9.72F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(4.455F, -18.1346F, -6.8807F, 0.407F, 5.512F, 9.72F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-4.29F, -19.6186F, -7.3127F, 8.58F, 1.166F, 10.152F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-4.158F, -19.7776F, -6.4487F, 0.253F, 0.159F, 8.856F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(3.905F, -19.7776F, -6.4487F, 0.253F, 0.159F, 8.856F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(-4.07F, -18.5586F, 3.1633F, 8.14F, 6.36F, 1.188F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(-3.74F, -18.1346F, 4.2433F, 7.48F, 5.406F, 0.432F, new CubeDeformation(0.0F))
				.texOffs(32, 112).addBox(-1.98F, -16.0146F, 4.2973F, 3.96F, 2.756F, 0.432F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(-1.76F, -13.6826F, 4.6753F, 3.52F, 0.159F, 0.108F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(-1.76F, -14.4776F, 4.6753F, 3.52F, 0.159F, 0.108F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(-1.76F, -15.2726F, 4.6753F, 3.52F, 0.159F, 0.108F, new CubeDeformation(0.0F))
				.texOffs(528, 80).addBox(-0.605F, -19.9896F, -6.6647F, 1.21F, 0.583F, 9.72F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(-5.665F, -16.3326F, 0.8953F, 0.715F, 1.59F, 2.16F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(-5.555F, -16.7566F, 2.8393F, 0.385F, 1.166F, 0.972F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(-5.72F, -13.4706F, 1.4353F, 0.66F, 1.06F, 1.728F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(-4.95F, -14.8486F, -8.7707F, 0.22F, 3.286F, 1.188F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(-5.06F, -11.3506F, -5.1527F, 0.55F, 1.908F, 1.512F, new CubeDeformation(0.0F))
				.texOffs(608, 400)
				.addBox(-5.258F, -10.9266F, -4.8287F, 0.198F, 0.954F, 0.864F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(4.95F, -16.3326F, 0.8953F, 0.715F, 1.59F, 2.16F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(5.17F, -16.7566F, 2.8393F, 0.385F, 1.166F, 0.972F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(5.06F, -13.4706F, 1.4353F, 0.66F, 1.06F, 1.728F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(4.73F, -14.8486F, -8.7707F, 0.22F, 3.286F, 1.188F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(4.51F, -11.3506F, -5.1527F, 0.55F, 1.908F, 1.512F, new CubeDeformation(0.0F))
				.texOffs(608, 400).addBox(5.06F, -10.9266F, -4.8287F, 0.198F, 0.954F, 0.864F, new CubeDeformation(0.0F))
				.texOffs(16, 16).addBox(-4.895F, -18.5586F, -9.7967F, 3.685F, 1.59F, 2.808F, new CubeDeformation(0.0F))
				.texOffs(16, 16).addBox(-2.2F, -17.1806F, -9.8615F, 1.595F, 1.378F, 2.7648F, new CubeDeformation(0.0F))
				.texOffs(544, 16)
				.addBox(-2.75F, -16.5446F, -10.1855F, 2.068F, 0.371F, 0.4968F, new CubeDeformation(0.0F))
				.texOffs(544, 16)
				.addBox(-4.895F, -16.9686F, -10.0775F, 2.145F, 0.371F, 0.3888F, new CubeDeformation(0.0F))
				.texOffs(16, 16).addBox(-4.9F, -16.7386F, -9.7167F, 3.5F, 1.9F, 1.0F, new CubeDeformation(0.0F))
				.texOffs(288, 192)
				.addBox(-2.475F, -16.1736F, -9.7967F, 0.825F, 0.901F, 0.2376F, new CubeDeformation(0.0F))
				.texOffs(288, 192)
				.addBox(-3.3F, -16.3856F, -9.7967F, 0.825F, 0.954F, 0.2376F, new CubeDeformation(0.0F))
				.texOffs(288, 192).addBox(-4.78F, -16.5386F, -9.8167F, 1.48F, 0.9F, 0.3F, new CubeDeformation(0.0F))
				.texOffs(16, 16)
				.addBox(-3.267F, -16.3326F, -9.8831F, 0.462F, 1.007F, 0.1188F, new CubeDeformation(0.0F))
				.texOffs(320, 176)
				.addBox(-3.828F, -16.4174F, -9.8723F, 0.22F, 0.212F, 0.1404F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(-5.06F, -17.8166F, -8.8247F, 0.44F, 1.59F, 1.944F, new CubeDeformation(0.0F))
				.texOffs(16, 16).addBox(1.21F, -18.5586F, -9.7967F, 3.685F, 1.59F, 2.808F, new CubeDeformation(0.0F))
				.texOffs(16, 16).addBox(0.605F, -17.1806F, -9.8615F, 1.595F, 1.378F, 2.7648F, new CubeDeformation(0.0F))
				.texOffs(544, 16)
				.addBox(0.682F, -16.5446F, -10.1855F, 2.068F, 0.371F, 0.4968F, new CubeDeformation(0.0F))
				.texOffs(544, 16)
				.addBox(2.75F, -16.9686F, -10.0775F, 2.145F, 0.371F, 0.3888F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(1.4F, -16.7386F, -9.7167F, 3.5F, 1.9F, 1.0F, new CubeDeformation(0.0F)).texOffs(288, 192)
				.addBox(1.65F, -16.1736F, -9.7967F, 0.825F, 0.901F, 0.2376F, new CubeDeformation(0.0F))
				.texOffs(288, 192)
				.addBox(2.475F, -16.3856F, -9.7967F, 0.825F, 0.954F, 0.2376F, new CubeDeformation(0.0F))
				.texOffs(288, 192).addBox(3.3F, -16.5386F, -9.8167F, 1.48F, 0.9F, 0.3F, new CubeDeformation(0.0F))
				.texOffs(16, 16).addBox(2.805F, -16.3326F, -9.8831F, 0.462F, 1.007F, 0.1188F, new CubeDeformation(0.0F))
				.texOffs(320, 176)
				.addBox(3.608F, -16.4174F, -9.8723F, 0.22F, 0.212F, 0.1404F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(4.62F, -17.8166F, -8.8247F, 0.44F, 1.59F, 1.944F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.87F, -15.2726F, -11.8487F, 3.74F, 0.954F, 2.592F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-0.385F, -15.6966F, -12.4967F, 0.77F, 0.53F, 3.294F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-3.2F, -15.7386F, -11.6167F, 1.3F, 0.6F, 2.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(1.9F, -15.7386F, -11.6167F, 1.3F, 0.6F, 2.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-3.8F, -14.3386F, -14.0167F, 7.6F, 2.1F, 5.4F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.5F, -14.8386F, -13.8167F, 7.0F, 0.6F, 5.0F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-3.0F, -14.2386F, -15.9167F, 6.0F, 2.0F, 2.1F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.8F, -14.7386F, -15.7167F, 5.6F, 0.6F, 2.1F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-0.385F, -15.2196F, -13.1447F, 0.77F, 0.318F, 4.104F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(-0.4F, -14.8386F, -15.5167F, 0.8F, 0.5F, 2.4F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(-4.0F, -14.5386F, -13.9167F, 0.3F, 1.9F, 5.1F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(-2.7F, -13.3386F, -16.8167F, 0.3F, 0.7F, 1.3F, new CubeDeformation(0.0F))
				.texOffs(32, 112).addBox(-3.2F, -13.5386F, -15.6167F, 0.2F, 0.8F, 1.6F, new CubeDeformation(0.0F))
				.texOffs(32, 112).addBox(-3.2F, -13.1386F, -15.4167F, 0.1F, 0.2F, 1.2F, new CubeDeformation(0.0F))
				.texOffs(32, 112).addBox(-3.2F, -13.4386F, -15.4167F, 0.1F, 0.1F, 1.2F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(3.7F, -14.5386F, -13.9167F, 0.3F, 1.9F, 5.1F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(2.4F, -13.3386F, -16.8167F, 0.3F, 0.7F, 1.3F, new CubeDeformation(0.0F))
				.texOffs(32, 112).addBox(3.0F, -13.5386F, -15.6167F, 0.2F, 0.8F, 1.6F, new CubeDeformation(0.0F))
				.texOffs(32, 112).addBox(3.1F, -13.1386F, -15.4167F, 0.1F, 0.2F, 1.2F, new CubeDeformation(0.0F))
				.texOffs(32, 112).addBox(3.1F, -13.4386F, -15.4167F, 0.1F, 0.1F, 1.2F, new CubeDeformation(0.0F))
				.texOffs(16, 16).addBox(-2.9F, -12.6886F, -17.3167F, 5.8F, 0.3F, 8.4F, new CubeDeformation(0.0F))
				.texOffs(32, 112).addBox(-2.8F, -12.3886F, -17.2167F, 5.6F, 0.3F, 8.1F, new CubeDeformation(0.0F))
				.texOffs(16, 16).addBox(-0.77F, -20.0426F, -4.9367F, 1.54F, 0.848F, 8.424F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(-1.5F, -21.5386F, 0.4833F, 3.0F, 1.8F, 2.9F, new CubeDeformation(0.0F))
				.texOffs(528, 80).addBox(-1.15F, -22.7386F, 1.4833F, 2.3F, 1.4F, 1.8F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(-0.7F, -23.9386F, 1.9833F, 1.4F, 1.4F, 1.2F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(-1.2F, -21.2386F, -2.3167F, 2.4F, 1.7F, 2.8F, new CubeDeformation(0.0F))
				.texOffs(528, 80).addBox(-0.9F, -22.3386F, -1.5167F, 1.8F, 1.3F, 1.9F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(-0.55F, -22.9386F, -0.8167F, 1.1F, 0.8F, 1.1F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(-1.0F, -20.5386F, -5.1167F, 2.0F, 1.3F, 2.6F, new CubeDeformation(0.0F))
				.texOffs(528, 80).addBox(-0.75F, -21.3386F, -4.3167F, 1.5F, 0.9F, 1.6F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(-0.352F, -10.7146F, 0.2689F, 0.704F, 6.996F, 0.216F, new CubeDeformation(0.0F))
				.texOffs(16, 16).addBox(-5.478F, -15.3786F, -7.3127F, 0.913F, 3.604F, 5.4F, new CubeDeformation(0.0F))
				.texOffs(272, 48)
				.addBox(-5.192F, -16.5446F, -6.8807F, 0.682F, 1.272F, 4.968F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(-5.632F, -12.6226F, -6.2327F, 0.682F, 1.166F, 4.32F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(-5.115F, -16.4386F, -2.1287F, 0.715F, 4.24F, 3.564F, new CubeDeformation(0.0F))
				.texOffs(544, 16)
				.addBox(-5.148F, -16.2266F, -2.2907F, 0.715F, 4.028F, 0.216F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(-5.522F, -14.9546F, -4.5047F, 0.132F, 2.968F, 0.27F, new CubeDeformation(0.0F))
				.texOffs(16, 16).addBox(-5.17F, -18.4526F, -7.3127F, 2.42F, 1.06F, 2.16F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(-3.74F, -18.7176F, -6.6647F, 1.87F, 0.265F, 4.968F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(-3.1F, -13.7386F, -15.6167F, 0.3F, 1.1F, 1.8F, new CubeDeformation(0.0F))
				.texOffs(16, 16).addBox(4.565F, -15.3786F, -7.3127F, 0.913F, 3.604F, 5.4F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(4.51F, -16.5446F, -6.8807F, 0.682F, 1.272F, 4.968F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(4.95F, -12.6226F, -6.2327F, 0.682F, 1.166F, 4.32F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(4.4F, -16.4386F, -2.1287F, 0.715F, 4.24F, 3.564F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(4.433F, -16.2266F, -2.2907F, 0.715F, 4.028F, 0.216F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(5.39F, -14.9546F, -4.5047F, 0.132F, 2.968F, 0.27F, new CubeDeformation(0.0F))
				.texOffs(16, 16).addBox(2.75F, -18.4526F, -7.3127F, 2.42F, 1.06F, 2.16F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(1.87F, -18.7176F, -6.6647F, 1.87F, 0.265F, 4.968F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(2.8F, -13.7386F, -15.6167F, 0.3F, 1.1F, 1.8F, new CubeDeformation(0.0F))
				.texOffs(16, 16).addBox(-2.4F, -13.9386F, -17.2167F, 4.8F, 1.7F, 1.5F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(-2.3F, -14.3386F, -17.1167F, 4.6F, 0.5F, 1.5F, new CubeDeformation(0.0F))
				.texOffs(16, 16).addBox(-2.4F, -12.6886F, -17.2167F, 4.8F, 0.3F, 1.5F, new CubeDeformation(0.0F))
				.texOffs(32, 112).addBox(-2.3F, -12.3886F, -17.2167F, 4.6F, 0.3F, 1.5F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(-2.0F, -14.2386F, -17.4167F, 4.0F, 0.7F, 0.3F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(-0.5F, -14.5386F, -17.4167F, 1.0F, 0.4F, 0.35F, new CubeDeformation(0.0F))
				.texOffs(32, 112).addBox(-1.2F, -14.0386F, -17.5167F, 0.6F, 0.3F, 0.2F, new CubeDeformation(0.0F))
				.texOffs(32, 112).addBox(0.6F, -14.0386F, -17.5167F, 0.6F, 0.3F, 0.2F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(-0.4F, -14.5386F, -17.0167F, 0.8F, 0.3F, 1.7F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(-1.5F, -16.3386F, -10.6167F, 3.0F, 1.7F, 2.2F, new CubeDeformation(0.0F))
				.texOffs(528, 80).addBox(-0.9F, -16.9386F, -10.2167F, 1.8F, 0.7F, 1.6F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(-0.3F, -17.0386F, -10.3167F, 0.6F, 0.7F, 1.8F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(-2.6F, -12.6386F, -15.9167F, 0.6F, 1.1F, 0.6F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(2.0F, -12.6386F, -15.9167F, 0.6F, 1.1F, 0.6F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(-1.6F, -12.6386F, -15.2167F, 0.6F, 1.0F, 0.6F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(1.0F, -12.6386F, -15.2167F, 0.6F, 1.0F, 0.6F, new CubeDeformation(0.0F))
				.texOffs(32, 112).addBox(-5.75F, -15.5386F, -6.4167F, 0.25F, 2.6F, 3.6F, new CubeDeformation(0.0F))
				.texOffs(32, 112).addBox(5.5F, -15.5386F, -6.4167F, 0.25F, 2.6F, 3.6F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(-5.9F, -13.4786F, -6.0167F, 0.15F, 0.14F, 2.8F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(5.75F, -13.4786F, -6.0167F, 0.15F, 0.14F, 2.8F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(-5.9F, -14.1786F, -6.0167F, 0.15F, 0.14F, 2.8F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(5.75F, -14.1786F, -6.0167F, 0.15F, 0.14F, 2.8F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(-5.9F, -14.8786F, -6.0167F, 0.15F, 0.14F, 2.8F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(5.75F, -14.8786F, -6.0167F, 0.15F, 0.14F, 2.8F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -17.0201F, 0.0167F));

		PartDefinition machoire = tete_pivot.addOrReplaceChild("machoire",
				CubeListBuilder.create().texOffs(16, 16)
						.addBox(-2.8F, -4.2F, -11.4F, 5.6F, 2.8F, 9.5F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-2.4F, -1.6F, -11.8F, 4.8F, 0.6F, 9.4F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-3.15F, -4.0F, -11.2F, 0.35F, 2.4F, 8.8F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(2.8F, -4.0F, -11.2F, 0.35F, 2.4F, 8.8F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-3.2F, -4.25F, -11.2F, 0.4F, 0.25F, 8.7F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(2.8F, -4.25F, -11.2F, 0.4F, 0.25F, 8.7F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-2.5F, -3.4F, -12.8F, 5.0F, 2.5F, 1.8F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.2F, -0.95F, -12.9F, 4.4F, 0.35F, 1.8F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-2.6F, -1.6F, -12.6F, 5.2F, 0.6F, 10.2F, new CubeDeformation(0.0F)).texOffs(32, 112)
						.addBox(-2.5F, -4.25F, -12.6F, 5.0F, 0.25F, 10.0F, new CubeDeformation(0.0F)).texOffs(320, 176)
						.addBox(-1.3F, -4.4F, -9.8F, 2.6F, 0.18F, 3.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.3F, -5.0F, -12.3F, 0.7F, 1.0F, 0.7F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(1.6F, -5.0F, -12.3F, 0.7F, 1.0F, 0.7F, new CubeDeformation(0.0F)).texOffs(608, 400)
						.addBox(-3.35F, -2.8F, -4.0F, 0.25F, 1.0F, 1.4F, new CubeDeformation(0.0F)).texOffs(608, 400)
						.addBox(3.1F, -2.8F, -4.0F, 0.25F, 1.0F, 1.4F, new CubeDeformation(0.0F)).texOffs(32, 112)
						.addBox(-3.3F, -3.6F, -9.6F, 0.15F, 1.4F, 4.8F, new CubeDeformation(0.0F)).texOffs(32, 112)
						.addBox(3.15F, -3.6F, -9.6F, 0.15F, 1.4F, 4.8F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, -8.5386F, -3.6167F, 0.1396F, 0.0F, 0.0F));

		PartDefinition debris_corne_g = tete_pivot.addOrReplaceChild("debris_corne_g", CubeListBuilder.create()
				.texOffs(272, 48).addBox(0.4336F, -9.1874F, 2.6317F, 0.9F, 2.6F, 2.4F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(0.6336F, -10.3874F, 4.0317F, 0.5F, 1.8F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(528, 80).addBox(0.7336F, -11.3874F, 5.4317F, 0.25F, 1.4F, 1.4F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(0.6836F, -10.9874F, 6.5317F, 0.2F, 1.4F, 0.3F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(8.1335F, -9.1874F, 2.6317F, 0.9F, 2.6F, 2.4F, new CubeDeformation(0.0F))
				.texOffs(272, 48).addBox(8.3336F, -10.3874F, 4.0317F, 0.5F, 1.8F, 2.0F, new CubeDeformation(0.0F))
				.texOffs(528, 80).addBox(8.4836F, -11.3874F, 5.4317F, 0.25F, 1.4F, 1.4F, new CubeDeformation(0.0F))
				.texOffs(544, 16).addBox(8.5836F, -10.9874F, 6.5317F, 0.2F, 1.4F, 0.3F, new CubeDeformation(0.0F)),
				PartPose.offset(-4.7336F, -6.9513F, -1.6484F));

		PartDefinition debris_corne_d = tete_pivot.addOrReplaceChild("debris_corne_d", CubeListBuilder.create(),
				PartPose.offset(4.7336F, -6.9513F, -1.6484F));

		PartDefinition brow_angry_g = tete_pivot.addOrReplaceChild("brow_angry_g", CubeListBuilder.create(),
				PartPose.offset(-3.6291F, -13.7344F, -9.1977F));

		PartDefinition brow_angry_d = tete_pivot.addOrReplaceChild("brow_angry_d", CubeListBuilder.create(),
				PartPose.offset(3.6291F, -13.7344F, -9.1977F));

		PartDefinition dos = torse.addOrReplaceChild("dos", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-1.4F, -16.4971F, 0.3736F, 2.8F, 23.5F, 1.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.8F, 5.8529F, 1.6736F, 3.6F, 0.65F, 0.55F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.8F, 3.3529F, 1.6736F, 3.6F, 0.65F, 0.55F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.8F, 0.8529F, 1.6736F, 3.6F, 0.65F, 0.55F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.8F, -1.6471F, 1.6736F, 3.6F, 0.65F, 0.55F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.8F, -4.1471F, 1.6736F, 3.6F, 0.65F, 0.55F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.8F, -6.6471F, 1.6736F, 3.6F, 0.65F, 0.55F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.8F, -9.1471F, 1.6736F, 3.6F, 0.65F, 0.55F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.8F, -11.6471F, 1.6736F, 3.6F, 0.65F, 0.55F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.8F, -14.1471F, 1.6736F, 3.6F, 0.65F, 0.55F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.8F, -16.3471F, 1.6736F, 3.6F, 0.65F, 0.55F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-7.4F, -11.6971F, 0.4736F, 5.6F, 7.4F, 1.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-7.4F, -11.9971F, 1.3736F, 5.6F, 0.6F, 0.5F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-7.1F, -6.4971F, 1.7236F, 0.6F, 0.6F, 0.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(1.8F, -11.6971F, 0.4736F, 5.6F, 7.4F, 1.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(1.8F, -11.9971F, 1.3736F, 5.6F, 0.6F, 0.5F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(6.5F, -6.4971F, 1.7236F, 0.6F, 0.6F, 0.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-6.4F, -1.4971F, 0.1736F, 4.8F, 8.0F, 1.1F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-6.2F, 2.6029F, 1.1736F, 4.4F, 0.5F, 0.3F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(1.6F, -1.4971F, 0.1736F, 4.8F, 8.0F, 1.1F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(1.8F, 2.6029F, 1.1736F, 4.4F, 0.5F, 0.3F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-1.35F, 5.4029F, 0.4736F, 2.7F, 1.2F, 1.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.05F, 3.3029F, 0.8736F, 2.1F, 2.6F, 2.3F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-0.8F, 1.5029F, 1.6736F, 1.6F, 2.28F, 2.1F, new CubeDeformation(0.0F)).texOffs(528, 80)
				.addBox(-0.5F, 0.3029F, 2.5736F, 1.0F, 1.68F, 1.7F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.28F, -0.4971F, 3.6736F, 0.56F, 1.4F, 0.9F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.34F, -0.0971F, 4.5136F, 0.68F, 3.4F, 0.4F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-1.35F, 0.4029F, 0.4736F, 2.7F, 1.2F, 1.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.05F, -2.7971F, 0.8736F, 2.1F, 3.7F, 2.52F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-0.8F, -5.2571F, 1.6736F, 1.6F, 3.116F, 2.44F, new CubeDeformation(0.0F)).texOffs(528, 80)
				.addBox(-0.5F, -6.8971F, 2.5736F, 1.0F, 2.296F, 2.14F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.28F, -7.6971F, 3.6736F, 0.56F, 1.62F, 1.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.34F, -7.2971F, 5.0016F, 0.68F, 4.5F, 0.48F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-1.35F, -4.7971F, 0.4736F, 2.7F, 1.2F, 1.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.05F, -8.6971F, 0.8736F, 2.1F, 4.4F, 2.685F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-0.8F, -11.5771F, 1.6736F, 1.6F, 3.648F, 2.695F, new CubeDeformation(0.0F)).texOffs(528, 80)
				.addBox(-0.5F, -13.4971F, 2.5736F, 1.0F, 2.688F, 2.47F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.28F, -14.2971F, 3.6736F, 0.56F, 1.76F, 1.775F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.34F, -13.8971F, 5.3676F, 0.68F, 5.2F, 0.54F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-1.35F, -9.7971F, 0.4736F, 2.7F, 1.2F, 1.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.05F, -12.5971F, 0.8736F, 2.1F, 3.3F, 2.52F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-0.8F, -14.8171F, 1.6736F, 1.6F, 2.812F, 2.44F, new CubeDeformation(0.0F)).texOffs(528, 80)
				.addBox(-0.5F, -16.2971F, 2.5736F, 1.0F, 2.072F, 2.14F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.28F, -17.0971F, 3.6736F, 0.56F, 1.54F, 1.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.34F, -16.6971F, 5.0016F, 0.68F, 4.1F, 0.48F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-1.35F, -14.1971F, 0.4736F, 2.7F, 1.2F, 1.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.05F, -15.8971F, 0.8736F, 2.1F, 2.2F, 2.3F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-0.8F, -17.4571F, 1.6736F, 1.6F, 1.976F, 2.1F, new CubeDeformation(0.0F)).texOffs(528, 80)
				.addBox(-0.5F, -18.4971F, 2.5736F, 1.0F, 1.456F, 1.7F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.28F, -19.2971F, 3.6736F, 0.56F, 1.32F, 0.9F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.34F, -18.8971F, 4.5136F, 0.68F, 3.0F, 0.4F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.4F, 5.9029F, 0.3736F, 4.8F, 2.4F, 1.8F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.0F, -15.8971F, 1.1736F, 2.0F, 1.2F, 1.8F, new CubeDeformation(0.0F)).texOffs(528, 80)
				.addBox(-0.3F, -16.8971F, 2.3736F, 0.6F, 1.2F, 1.4F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.0F, -17.4971F, 0.7736F, 2.0F, 1.0F, 1.8F, new CubeDeformation(0.0F)).texOffs(528, 80)
				.addBox(-0.3F, -18.2971F, 1.9736F, 0.6F, 1.0F, 1.3F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -9.8616F, 4.2264F));

		PartDefinition debris_dos_1 = dos.addOrReplaceChild("debris_dos_1",
				CubeListBuilder.create().texOffs(608, 400)
						.addBox(-1.0692F, 0.738F, 1.6736F, 1.6F, 1.6F, 1.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-1.2692F, -0.462F, 2.2736F, 1.2F, 1.4F, 1.1F, new CubeDeformation(0.0F)),
				PartPose.offset(-4.9308F, -5.6352F, 0.0F));

		PartDefinition debris_dos_2 = dos.addOrReplaceChild("debris_dos_2",
				CubeListBuilder.create().texOffs(608, 400)
						.addBox(-0.5308F, 0.738F, 1.6736F, 1.6F, 1.6F, 1.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(0.0692F, -0.462F, 2.2736F, 1.2F, 1.4F, 1.1F, new CubeDeformation(0.0F)),
				PartPose.offset(4.9308F, -5.6352F, 0.0F));

		PartDefinition debris_dos_3 = dos.addOrReplaceChild("debris_dos_3", CubeListBuilder.create().texOffs(608, 400)
				.addBox(-0.8F, -4.3576F, 2.9736F, 1.6F, 1.6F, 1.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -6.3396F, 0.0F));

		PartDefinition epaule_g = torse.addOrReplaceChild("epaule_g", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-2.6165F, 4.2298F, -5.6F, 6.8F, 1.6F, 10.6F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-3.2165F, -1.9702F, -5.8F, 7.6F, 6.4F, 11.0F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.7165F, -1.7702F, -4.8F, 1.1F, 5.4F, 9.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.8164F, -1.1702F, -3.4F, 0.2F, 4.0F, 6.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.8164F, -2.7702F, -5.2F, 6.8F, 1.2F, 9.8F, new CubeDeformation(0.0F)).texOffs(528, 80)
				.addBox(-2.2165F, -3.5702F, -4.4F, 5.6F, 1.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.2165F, -4.1702F, -3.6F, 3.6F, 0.7F, 6.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.0165F, -4.2202F, -3.2F, 3.2F, 0.25F, 5.2F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(3.9835F, -2.1702F, -4.6F, 0.6F, 6.0F, 8.4F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.6165F, -1.9702F, -6.8F, 6.6F, 6.2F, 1.1F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.4165F, 3.8298F, -6.9F, 6.2F, 0.3F, 1.1F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-1.0165F, -0.5702F, -7.0F, 3.4F, 3.2F, 0.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.8164F, 2.0898F, -7.12F, 3.0F, 0.14F, 0.14F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.8164F, 1.1898F, -7.12F, 3.0F, 0.14F, 0.14F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.8164F, 0.2898F, -7.12F, 3.0F, 0.14F, 0.14F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.8164F, -1.5702F, 5.0F, 6.6F, 5.6F, 1.4F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-1.6165F, -3.1702F, 5.2F, 4.2F, 2.4F, 1.8F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.0165F, -4.7702F, 6.6F, 3.0F, 2.4F, 1.8F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.5165F, -6.3702F, 8.0F, 2.0F, 2.2F, 1.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.0165F, -6.4702F, 9.4F, 1.0F, 1.7F, 0.6F, new CubeDeformation(0.0F)).texOffs(288, 192)
				.addBox(3.6836F, -0.9702F, -6.85F, 0.3F, 3.4F, 0.23F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-2.4165F, 0.2298F, -6.92F, 0.6F, 0.6F, 0.2F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-3.9165F, -0.7702F, -2.8F, 0.2F, 3.2F, 5.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.9565F, 1.6898F, -2.4F, 0.12F, 0.14F, 4.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.9565F, 0.8898F, -2.4F, 0.12F, 0.14F, 4.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.9565F, 0.0898F, -2.4F, 0.12F, 0.14F, 4.2F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(2.9835F, 4.4298F, -4.6F, 1.5F, 2.8F, 9.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(3.1836F, 6.6298F, -4.2F, 1.1F, 0.4F, 8.4F, new CubeDeformation(0.0F)),
				PartPose.offset(-13.3835F, -22.1885F, 0.0F));

		PartDefinition debris_epaule_g = epaule_g.addOrReplaceChild("debris_epaule_g", CubeListBuilder.create(),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition spikes_epaule_g = debris_epaule_g.addOrReplaceChild("spikes_epaule_g", CubeListBuilder.create(),
				PartPose.offsetAndRotation(1.761F, -6.8679F, 0.0F, -0.1745F, 0.0F, -0.3142F));

		PartDefinition bras_g_haut = epaule_g.addOrReplaceChild("bras_g_haut", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-2.4165F, 4.0298F, -3.0F, 5.0F, 7.8F, 6.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.3164F, 4.6298F, -4.15F, 5.1F, 5.8F, 1.25F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.0165F, 4.5298F, -4.2F, 4.5F, 0.5F, 1.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.0165F, 4.8298F, -2.5F, 3.7F, 6.0F, 5.3F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.2165F, 5.8298F, -1.9F, 0.4F, 4.0F, 3.8F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.0165F, 4.4298F, 3.1F, 4.3F, 6.2F, 1.0F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-1.9665F, 5.4298F, -4.3F, 0.8F, 4.4F, 0.22F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(1.9835F, 4.8298F, -2.5F, 0.9F, 5.6F, 5.3F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-2.5165F, 1.6298F, -2.6F, 5.2F, 2.8F, 5.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.3164F, 4.1298F, -2.8F, 4.8F, 0.5F, 5.8F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-0.8164F, 6.4298F, -4.24F, 2.0F, 2.2F, 0.14F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.6165F, 7.9798F, -4.3F, 1.6F, 0.25F, 0.06F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.6165F, 7.0798F, -4.3F, 1.6F, 0.25F, 0.06F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition coude_g = bras_g_haut.addOrReplaceChild("coude_g",
				CubeListBuilder.create().texOffs(16, 16)
						.addBox(-2.4165F, -1.7537F, -3.2F, 4.8F, 3.4F, 6.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.3164F, 0.5463F, -3.3F, 4.6F, 0.9F, 6.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-3.3164F, -0.7537F, -1.7F, 1.0F, 1.6F, 3.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-3.4165F, -0.5537F, -1.3F, 0.3F, 1.2F, 2.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(2.2835F, -0.7537F, -1.7F, 1.0F, 1.6F, 3.4F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-0.9165F, -0.9537F, 3.2F, 2.0F, 1.4F, 1.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-0.8164F, -0.7537F, 4.6F, 1.8F, 0.8F, 0.8F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 13.3835F, 0.0F));

		PartDefinition avant_bras_g = coude_g.addOrReplaceChild("avant_bras_g", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-3.0164F, 0.8463F, -4.8F, 6.0F, 9.6F, 9.0F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.7165F, 0.0463F, -4.4F, 5.4F, 1.2F, 8.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.5165F, -0.0037F, -4.0F, 5.0F, 0.2F, 7.4F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.9165F, 1.0463F, -6.0F, 5.8F, 9.0F, 1.4F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.2165F, 2.6463F, -6.2F, 4.4F, 5.6F, 0.2F, new CubeDeformation(0.0F)).texOffs(288, 192)
				.addBox(-1.4165F, 3.4463F, -6.34F, 2.8F, 4.0F, 0.16F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.5165F, 6.5063F, -6.37F, 3.0F, 0.14F, 0.07F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.5165F, 5.4063F, -6.37F, 3.0F, 0.14F, 0.07F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.5165F, 4.3063F, -6.37F, 3.0F, 0.14F, 0.07F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(2.0335F, 2.4463F, -6.3F, 0.35F, 6.0F, 0.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.4165F, 2.4463F, -6.3F, 0.35F, 6.0F, 0.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-4.1165F, 1.4463F, -3.8F, 1.2F, 8.0F, 7.4F, new CubeDeformation(0.0F)).texOffs(32, 144)
				.addBox(-4.3665F, 1.8463F, -3.0F, 0.3F, 7.2F, 6.0F, new CubeDeformation(0.0F)).texOffs(288, 192)
				.addBox(-4.4764F, 3.4463F, -1.2F, 0.14F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-4.4764F, 2.0463F, -0.18F, 0.1F, 6.8F, 0.36F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-4.4964F, 2.6463F, -2.4F, 0.12F, 0.4F, 0.4F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-4.4964F, 8.2463F, -2.4F, 0.12F, 0.4F, 0.4F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(2.9835F, 1.4463F, -3.8F, 0.45F, 7.8F, 7.4F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.6165F, 1.6463F, 3.9F, 5.2F, 7.4F, 1.0F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-1.8164F, 3.0463F, 4.72F, 3.6F, 4.4F, 0.26F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.6165F, 6.7063F, 4.98F, 3.2F, 0.14F, 0.1F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.6165F, 5.7063F, 4.98F, 3.2F, 0.14F, 0.1F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.6165F, 4.7063F, 4.98F, 3.2F, 0.14F, 0.1F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.4165F, 10.2463F, -5.0F, 6.8F, 1.8F, 9.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.5164F, 10.2463F, -5.1F, 7.0F, 0.2F, 9.6F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-3.0164F, 11.9463F, -4.6F, 6.0F, 0.5F, 8.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-5.1165F, 4.4463F, 2.0F, 1.2F, 4.0F, 1.8F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-4.9165F, 5.4463F, 3.7F, 0.7F, 2.0F, 0.7F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(2.4835F, 9.0463F, -6.15F, 0.4F, 0.4F, 0.2F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition canon_uranium = avant_bras_g.addOrReplaceChild("canon_uranium",
				CubeListBuilder.create().texOffs(16, 16)
						.addBox(-3.1F, -2.8F, -2.4F, 6.2F, 5.6F, 3.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-3.2F, -2.85F, -2.2F, 6.4F, 0.25F, 2.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-2.1F, -1.8F, -11.8F, 4.2F, 3.6F, 10.0F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-2.5F, -2.2F, -8.6F, 5.0F, 4.4F, 6.7F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(2.25F, -1.7F, -11.6F, 0.3F, 3.3F, 9.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.55F, -1.7F, -11.6F, 0.3F, 3.3F, 9.4F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-1.9F, 1.85F, -11.2F, 3.8F, 0.85F, 9.1F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.35F, -2.4F, -10.8F, 4.7F, 4.8F, 0.35F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.35F, -2.4F, -9.4F, 4.7F, 4.8F, 0.35F, new CubeDeformation(0.0F)).texOffs(320, 176)
						.addBox(2.44F, -1.3F, -9.0F, 0.12F, 2.5F, 6.8F, new CubeDeformation(0.0F)),
				PartPose.offset(-0.0165F, 8.3463F, -3.5F));

		PartDefinition bobines_canon = canon_uranium.addOrReplaceChild("bobines_canon",
				CubeListBuilder.create().texOffs(608, 400)
						.addBox(-2.6F, -2.5F, -5.42F, 5.2F, 5.0F, 0.44F, new CubeDeformation(0.0F)).texOffs(608, 400)
						.addBox(-2.6F, -2.5F, -3.62F, 5.2F, 5.0F, 0.44F, new CubeDeformation(0.0F)).texOffs(608, 400)
						.addBox(-2.6F, -2.5F, -1.82F, 5.2F, 5.0F, 0.44F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, -2.4F));

		PartDefinition ailettes_canon = canon_uranium.addOrReplaceChild("ailettes_canon",
				CubeListBuilder.create().texOffs(608, 400)
						.addBox(-0.7F, -2.4F, -6.6F, 1.4F, 0.6F, 8.6F, new CubeDeformation(0.0F)).texOffs(528, 80)
						.addBox(-1.0F, -3.8F, -3.4F, 2.0F, 1.6F, 3.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-0.6F, -4.3F, -2.0F, 1.2F, 0.7F, 1.8F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(2.1F, -2.6F, -3.2F, 0.6F, 1.4F, 3.0F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-2.7F, -2.6F, -3.2F, 0.6F, 1.4F, 3.0F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, -3.6F));

		PartDefinition bouche_canon = canon_uranium.addOrReplaceChild("bouche_canon",
				CubeListBuilder.create().texOffs(544, 16)
						.addBox(-2.9F, -2.7F, -5.2F, 5.8F, 5.4F, 1.9F, new CubeDeformation(0.0F)).texOffs(32, 112)
						.addBox(-1.9F, -1.3F, -5.4F, 3.8F, 2.7F, 0.25F, new CubeDeformation(0.0F)).texOffs(320, 176)
						.addBox(-1.3F, -0.75F, -5.52F, 2.6F, 1.6F, 0.17F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.4F, -3.3F, -5.8F, 4.8F, 0.7F, 1.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.4F, 2.5F, -5.8F, 4.8F, 0.7F, 1.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(2.6F, -1.1F, -5.8F, 0.6F, 2.3F, 1.5F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-3.2F, -1.1F, -5.8F, 0.6F, 2.3F, 1.5F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, -9.2F));

		PartDefinition loc_bouche = bouche_canon.addOrReplaceChild("loc_bouche", CubeListBuilder.create(),
				PartPose.offset(-0.6879F, -0.0413F, -8.3973F));

		PartDefinition epaule_d = torse.addOrReplaceChild("epaule_d",
				CubeListBuilder.create().texOffs(16, 16)
						.addBox(-4.2F, 6.0F, -5.6F, 6.8F, 1.6F, 10.6F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-4.4F, -0.2F, -5.8F, 7.6F, 6.4F, 11.0F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(2.6F, 0.0F, -4.8F, 1.1F, 5.4F, 9.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(3.6F, 0.6F, -3.4F, 0.2F, 4.0F, 6.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-4.0F, -1.0F, -5.2F, 6.8F, 1.2F, 9.8F, new CubeDeformation(0.0F)).texOffs(528, 80)
						.addBox(-3.4F, -1.8F, -4.4F, 5.6F, 1.0F, 8.0F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-2.4F, -2.4F, -3.6F, 3.6F, 0.7F, 6.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.2F, -2.45F, -3.2F, 3.2F, 0.25F, 5.2F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-4.6F, -0.4F, -4.6F, 0.6F, 6.0F, 8.4F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-4.0F, -0.2F, -6.8F, 6.6F, 6.2F, 1.1F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-3.8F, 5.6F, -6.9F, 6.2F, 0.3F, 1.1F, new CubeDeformation(0.0F)).texOffs(32, 112)
						.addBox(-2.4F, 1.2F, -7.0F, 3.4F, 3.2F, 0.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.2F, 3.86F, -7.12F, 3.0F, 0.14F, 0.14F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.2F, 2.96F, -7.12F, 3.0F, 0.14F, 0.14F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.2F, 2.06F, -7.12F, 3.0F, 0.14F, 0.14F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-3.8F, 0.2F, 5.0F, 6.6F, 5.6F, 1.4F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-2.6F, -1.4F, 5.2F, 4.2F, 2.4F, 1.8F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-2.0F, -3.0F, 6.6F, 3.0F, 2.4F, 1.8F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-1.5F, -4.6F, 8.0F, 2.0F, 2.2F, 1.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-1.0F, -4.7F, 9.4F, 1.0F, 1.7F, 0.6F, new CubeDeformation(0.0F)).texOffs(864, 160)
						.addBox(-4.0F, 0.8F, -6.85F, 0.3F, 3.4F, 0.23F, new CubeDeformation(0.0F)).texOffs(608, 400)
						.addBox(1.8F, 2.0F, -6.92F, 0.6F, 0.6F, 0.2F, new CubeDeformation(0.0F)).texOffs(32, 112)
						.addBox(3.7F, 1.0F, -2.8F, 0.2F, 3.2F, 5.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(3.82F, 3.46F, -2.4F, 0.12F, 0.14F, 4.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(3.82F, 2.66F, -2.4F, 0.12F, 0.14F, 4.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(3.82F, 1.86F, -2.4F, 0.12F, 0.14F, 4.2F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-4.5F, 6.2F, -4.6F, 1.5F, 2.8F, 9.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-4.3F, 8.4F, -4.2F, 1.1F, 0.4F, 8.4F, new CubeDeformation(0.0F)),
				PartPose.offset(13.4F, -23.9587F, 0.0F));

		PartDefinition debris_epaule_d = epaule_d.addOrReplaceChild("debris_epaule_d", CubeListBuilder.create(),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition spikes_epaule_d = debris_epaule_d.addOrReplaceChild("spikes_epaule_d", CubeListBuilder.create(),
				PartPose.offsetAndRotation(-1.7774F, -5.0977F, 0.0F, -0.1745F, 0.0F, 0.3142F));

		PartDefinition bras_d_haut = epaule_d.addOrReplaceChild("bras_d_haut",
				CubeListBuilder.create().texOffs(16, 16)
						.addBox(-2.6F, 5.8F, -3.0F, 5.0F, 7.8F, 6.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-2.8F, 6.4F, -4.15F, 5.1F, 5.8F, 1.25F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.5F, 6.3F, -4.2F, 4.5F, 0.5F, 1.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-1.7F, 6.6F, -2.5F, 3.7F, 6.0F, 5.3F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(1.8F, 7.6F, -1.9F, 0.4F, 4.0F, 3.8F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-2.3F, 6.2F, 3.1F, 4.3F, 6.2F, 1.0F, new CubeDeformation(0.0F)).texOffs(608, 400)
						.addBox(1.15F, 7.2F, -4.3F, 0.8F, 4.4F, 0.22F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-2.9F, 6.6F, -2.5F, 0.9F, 5.6F, 5.3F, new CubeDeformation(0.0F)).texOffs(32, 112)
						.addBox(-2.7F, 3.4F, -2.6F, 5.2F, 2.8F, 5.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.5F, 5.9F, -2.8F, 4.8F, 0.5F, 5.8F, new CubeDeformation(0.0F)).texOffs(32, 112)
						.addBox(-0.8F, 8.2F, -4.24F, 2.0F, 2.2F, 0.14F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-0.6F, 9.75F, -4.3F, 1.6F, 0.25F, 0.06F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-0.6F, 8.85F, -4.3F, 1.6F, 0.25F, 0.06F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition coude_d = bras_d_haut.addOrReplaceChild("coude_d",
				CubeListBuilder.create().texOffs(16, 16)
						.addBox(-2.4F, -3.5F, -3.2F, 4.8F, 3.4F, 6.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.3F, -1.2F, -3.3F, 4.6F, 0.9F, 6.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(2.3F, -2.5F, -1.7F, 1.0F, 1.6F, 3.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(3.1F, -2.3F, -1.3F, 0.3F, 1.2F, 2.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-3.3F, -2.5F, -1.7F, 1.0F, 1.6F, 3.4F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-1.1F, -2.7F, 3.2F, 2.0F, 1.4F, 1.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-1.0F, -2.5F, 4.6F, 1.8F, 0.8F, 0.8F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 16.9F, 0.0F));

		PartDefinition avant_bras_d = coude_d.addOrReplaceChild("avant_bras_d",
				CubeListBuilder.create().texOffs(16, 16)
						.addBox(-3.0F, -0.9F, -4.8F, 6.0F, 9.6F, 9.0F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-2.7F, -1.7F, -4.4F, 5.4F, 1.2F, 8.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.5F, -1.75F, -4.0F, 5.0F, 0.2F, 7.4F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-2.9F, -0.7F, -6.0F, 5.8F, 9.0F, 1.4F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-2.2F, 0.9F, -6.2F, 4.4F, 5.6F, 0.2F, new CubeDeformation(0.0F)).texOffs(864, 160)
						.addBox(-1.4F, 1.7F, -6.34F, 2.8F, 4.0F, 0.16F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-1.5F, 4.76F, -6.37F, 3.0F, 0.14F, 0.07F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-1.5F, 3.66F, -6.37F, 3.0F, 0.14F, 0.07F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-1.5F, 2.56F, -6.37F, 3.0F, 0.14F, 0.07F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.4F, 0.7F, -6.3F, 0.35F, 6.0F, 0.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(2.05F, 0.7F, -6.3F, 0.35F, 6.0F, 0.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(2.9F, -0.3F, -3.8F, 1.2F, 8.0F, 7.4F, new CubeDeformation(0.0F)).texOffs(32, 272)
						.addBox(4.05F, 0.1F, -3.0F, 0.3F, 7.2F, 6.0F, new CubeDeformation(0.0F)).texOffs(864, 160)
						.addBox(4.32F, 1.7F, -1.2F, 0.14F, 4.0F, 2.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(4.36F, 0.3F, -0.18F, 0.1F, 6.8F, 0.36F, new CubeDeformation(0.0F)).texOffs(608, 400)
						.addBox(4.36F, 0.9F, -2.4F, 0.12F, 0.4F, 0.4F, new CubeDeformation(0.0F)).texOffs(608, 400)
						.addBox(4.36F, 6.5F, -2.4F, 0.12F, 0.4F, 0.4F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-3.45F, -0.3F, -3.8F, 0.45F, 7.8F, 7.4F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-2.6F, -0.1F, 3.9F, 5.2F, 7.4F, 1.0F, new CubeDeformation(0.0F)).texOffs(32, 112)
						.addBox(-1.8F, 1.3F, 4.72F, 3.6F, 4.4F, 0.26F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-1.6F, 4.96F, 4.98F, 3.2F, 0.14F, 0.1F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-1.6F, 3.96F, 4.98F, 3.2F, 0.14F, 0.1F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-1.6F, 2.96F, 4.98F, 3.2F, 0.14F, 0.1F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-3.4F, 8.5F, -5.0F, 6.8F, 1.8F, 9.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-3.5F, 8.5F, -5.1F, 7.0F, 0.2F, 9.6F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-3.0F, 10.2F, -4.6F, 6.0F, 0.5F, 8.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(3.9F, 2.7F, 2.0F, 1.2F, 4.0F, 1.8F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(4.2F, 3.7F, 3.7F, 0.7F, 2.0F, 0.7F, new CubeDeformation(0.0F)).texOffs(608, 400)
						.addBox(-2.9F, 7.3F, -6.15F, 0.4F, 0.4F, 0.2F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition pince_thorium = avant_bras_d.addOrReplaceChild("pince_thorium",
				CubeListBuilder.create().texOffs(16, 16)
						.addBox(-3.7F, -4.6F, -5.2F, 7.4F, 7.6F, 6.4F, new CubeDeformation(0.0F)).texOffs(32, 272)
						.addBox(-3.1F, -3.8F, -5.45F, 6.2F, 6.0F, 0.3F, new CubeDeformation(0.0F)).texOffs(864, 160)
						.addBox(-1.6F, -2.6F, -5.6F, 3.2F, 3.2F, 0.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(2.5F, -3.4F, -5.55F, 0.5F, 5.2F, 0.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-3.0F, -3.4F, -5.55F, 0.5F, 5.2F, 0.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-3.7F, -5.8F, -3.4F, 7.4F, 1.6F, 4.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-3.8F, -5.8F, -3.5F, 7.6F, 0.2F, 4.6F, new CubeDeformation(0.0F)).texOffs(608, 400)
						.addBox(-3.3F, -1.4F, -4.6F, 0.3F, 1.4F, 1.6F, new CubeDeformation(0.0F)).texOffs(608, 400)
						.addBox(3.0F, -1.4F, -4.6F, 0.3F, 1.4F, 1.6F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 7.7F, -2.0F));

		PartDefinition doigt_haut = pince_thorium.addOrReplaceChild("doigt_haut",
				CubeListBuilder.create().texOffs(16, 16)
						.addBox(-2.5F, -3.0F, -3.8F, 5.0F, 3.4F, 4.0F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-2.15F, -2.4F, -8.2F, 4.3F, 3.1F, 4.6F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-1.8F, -1.4F, -12.2F, 3.6F, 2.4F, 4.2F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-1.25F, -0.1F, -14.6F, 2.5F, 1.5F, 2.6F, new CubeDeformation(0.0F)).texOffs(32, 272)
						.addBox(2.4F, -2.6F, -3.6F, 0.45F, 2.6F, 3.6F, new CubeDeformation(0.0F)).texOffs(32, 272)
						.addBox(-2.85F, -2.6F, -3.6F, 0.45F, 2.6F, 3.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.55F, -3.0F, -3.6F, 5.1F, 0.3F, 3.6F, new CubeDeformation(0.0F)).texOffs(864, 160)
						.addBox(2.75F, -2.0F, -7.8F, 0.15F, 1.8F, 3.8F, new CubeDeformation(0.0F)).texOffs(864, 160)
						.addBox(-2.9F, -2.0F, -7.8F, 0.15F, 1.8F, 3.8F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-0.8F, 0.3F, -5.28F, 1.6F, 0.6F, 0.56F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-0.8F, 0.3F, -7.28F, 1.6F, 0.6F, 0.56F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-0.8F, 0.3F, -9.28F, 1.6F, 0.6F, 0.56F, new CubeDeformation(0.0F)).texOffs(608, 400)
						.addBox(2.85F, -1.0F, -1.8F, 0.2F, 1.2F, 1.6F, new CubeDeformation(0.0F)).texOffs(608, 400)
						.addBox(-3.05F, -1.0F, -1.8F, 0.2F, 1.2F, 1.6F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, -1.8F, -2.6F));

		PartDefinition doigt_bas = pince_thorium.addOrReplaceChild("doigt_bas",
				CubeListBuilder.create().texOffs(16, 16)
						.addBox(-2.5F, -1.0F, -4.0F, 5.0F, 3.3F, 4.2F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-2.15F, -1.2F, -8.4F, 4.3F, 2.9F, 4.6F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-1.8F, -1.5F, -12.4F, 3.6F, 2.7F, 4.2F, new CubeDeformation(0.0F)).texOffs(16, 16)
						.addBox(-1.25F, -1.1F, -14.8F, 2.5F, 1.9F, 2.6F, new CubeDeformation(0.0F)).texOffs(32, 272)
						.addBox(2.4F, -0.8F, -3.8F, 0.45F, 2.6F, 3.8F, new CubeDeformation(0.0F)).texOffs(32, 272)
						.addBox(-2.85F, -0.8F, -3.8F, 0.45F, 2.6F, 3.8F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-2.55F, 2.3F, -3.8F, 5.1F, 0.3F, 3.8F, new CubeDeformation(0.0F)).texOffs(864, 160)
						.addBox(2.75F, -0.2F, -8.0F, 0.15F, 1.8F, 3.8F, new CubeDeformation(0.0F)).texOffs(864, 160)
						.addBox(-2.9F, -0.2F, -8.0F, 0.15F, 1.8F, 3.8F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-0.8F, -1.1F, -5.68F, 1.6F, 0.6F, 0.56F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-0.8F, -1.1F, -7.68F, 1.6F, 0.6F, 0.56F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-0.8F, -1.1F, -9.68F, 1.6F, 0.6F, 0.56F, new CubeDeformation(0.0F)).texOffs(608, 400)
						.addBox(2.85F, 0.0F, -2.0F, 0.2F, 1.2F, 1.6F, new CubeDeformation(0.0F)).texOffs(608, 400)
						.addBox(-3.05F, 0.0F, -2.0F, 0.2F, 1.2F, 1.6F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 1.0F, -2.4F));

		PartDefinition loc_impact = pince_thorium.addOrReplaceChild("loc_impact", CubeListBuilder.create(),
				PartPose.offset(-2.1296F, 12.7423F, 2.0F));

		PartDefinition queue_1 = bassin.addOrReplaceChild("queue_1", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-3.3F, -5.5851F, 0.0492F, 6.6F, 7.4F, 4.02F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-2.772F, 1.2649F, 0.1992F, 5.544F, 0.55F, 3.57F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.64F, -5.8851F, 0.2792F, 5.28F, 0.75F, 3.41F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.6F, -4.9851F, 0.3492F, 0.3F, 6.0F, 3.27F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.72F, -4.5851F, 0.6992F, 0.18F, 5.2F, 2.57F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(3.3F, -4.9851F, 0.3492F, 0.3F, 6.0F, 3.27F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(3.54F, -4.5851F, 0.6992F, 0.18F, 5.2F, 2.57F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.36F, -5.3851F, -0.0008F, 6.72F, 7.0F, 0.3F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-3.42F, -0.0851F, 0.8992F, 0.37F, 1.0F, 1.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-1.815F, -6.2351F, 0.3492F, 3.63F, 0.95F, 3.32F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.386F, -8.3171F, 0.7992F, 2.772F, 2.232F, 2.77F, new CubeDeformation(0.0F)).texOffs(528, 80)
				.addBox(-0.924F, -9.7571F, 1.1492F, 1.848F, 1.584F, 1.7F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.528F, -9.7571F, 2.3492F, 1.056F, 3.372F, 0.55F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.355F, -5.0851F, 1.4992F, 0.55F, 0.6F, 0.3F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(2.805F, -5.0851F, 1.4992F, 0.55F, 0.6F, 0.3F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 2.1132F, 4.9308F, -0.3491F, 0.0175F, 0.0F));

		PartDefinition queue_2 = queue_1.addOrReplaceChild("queue_2", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-2.95F, -4.9851F, 0.045F, 5.9F, 6.4F, 4.02F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-2.478F, 0.8649F, 0.195F, 4.956F, 0.55F, 3.57F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.36F, -5.2851F, 0.275F, 4.72F, 0.75F, 3.41F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.25F, -4.3851F, 0.345F, 0.3F, 5.0F, 3.27F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.37F, -3.9851F, 0.695F, 0.18F, 4.2F, 2.57F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(2.95F, -4.3851F, 0.345F, 0.3F, 5.0F, 3.27F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(3.19F, -3.9851F, 0.695F, 0.18F, 4.2F, 2.57F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.01F, -4.7851F, -0.005F, 6.02F, 6.0F, 0.3F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-3.07F, -0.4851F, 0.895F, 0.37F, 1.0F, 1.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-1.6225F, -5.6351F, 0.345F, 3.245F, 0.95F, 3.32F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.239F, -7.4691F, 0.795F, 2.478F, 1.984F, 2.77F, new CubeDeformation(0.0F)).texOffs(528, 80)
				.addBox(-0.826F, -8.7491F, 1.145F, 1.652F, 1.408F, 1.7F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.472F, -8.7491F, 2.345F, 0.944F, 2.964F, 0.55F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.0575F, -4.4851F, 1.495F, 0.55F, 0.6F, 0.3F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(2.5075F, -4.4851F, 1.495F, 0.55F, 0.6F, 0.3F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 3.8742F, -0.2618F, 0.0349F, 0.0F));

		PartDefinition queue_3 = queue_2.addOrReplaceChild("queue_3", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-2.6F, -4.3851F, 0.0508F, 5.2F, 5.4F, 4.02F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-2.184F, 0.4649F, 0.2008F, 4.368F, 0.55F, 3.57F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.08F, -4.6851F, 0.2808F, 4.16F, 0.75F, 3.41F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.9F, -3.7851F, 0.3508F, 0.3F, 4.0F, 3.27F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.02F, -3.3851F, 0.7008F, 0.18F, 3.2F, 2.57F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(2.6F, -3.7851F, 0.3508F, 0.3F, 4.0F, 3.27F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(2.84F, -3.3851F, 0.7008F, 0.18F, 3.2F, 2.57F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.66F, -4.1851F, 0.0008F, 5.32F, 5.0F, 0.3F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-2.72F, -0.8851F, 0.9008F, 0.37F, 1.0F, 1.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-1.43F, -5.0351F, 0.3508F, 2.86F, 0.95F, 3.32F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.092F, -6.6211F, 0.8008F, 2.184F, 1.736F, 2.77F, new CubeDeformation(0.0F)).texOffs(528, 80)
				.addBox(-0.728F, -7.7411F, 1.1508F, 1.456F, 1.232F, 1.7F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.416F, -7.7411F, 2.3508F, 0.832F, 2.556F, 0.55F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.76F, -3.8851F, 1.5008F, 0.55F, 0.6F, 0.3F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(2.21F, -3.8851F, 1.5008F, 0.55F, 0.6F, 0.3F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 3.8742F, -0.192F, 0.0349F, 0.0F));

		PartDefinition queue_4 = queue_3.addOrReplaceChild("queue_4", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-2.25F, -3.7851F, 0.0467F, 4.5F, 4.4F, 4.02F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-1.89F, 0.0649F, 0.1967F, 3.78F, 0.55F, 3.57F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.8F, -4.0851F, 0.2767F, 3.6F, 0.75F, 3.41F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.55F, -3.1851F, 0.3467F, 0.3F, 3.0F, 3.27F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.67F, -2.7851F, 0.6967F, 0.18F, 2.2F, 2.57F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(2.25F, -3.1851F, 0.3467F, 0.3F, 3.0F, 3.27F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(2.49F, -2.7851F, 0.6967F, 0.18F, 2.2F, 2.57F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.31F, -3.5851F, -0.0033F, 4.62F, 4.0F, 0.3F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-2.37F, -1.2851F, 0.8967F, 0.37F, 1.0F, 1.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-1.2375F, -4.4351F, 0.3467F, 2.475F, 0.95F, 3.32F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-0.945F, -5.7731F, 0.7967F, 1.89F, 1.488F, 2.77F, new CubeDeformation(0.0F)).texOffs(528, 80)
				.addBox(-0.63F, -6.7331F, 1.1467F, 1.26F, 1.056F, 1.7F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.36F, -6.7331F, 2.3467F, 0.72F, 2.148F, 0.55F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.4625F, -3.2851F, 1.4967F, 0.55F, 0.6F, 0.3F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(1.9125F, -3.2851F, 1.4967F, 0.55F, 0.6F, 0.3F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 3.8742F, -0.1396F, 0.0349F, 0.0F));

		PartDefinition queue_5 = queue_4.addOrReplaceChild("queue_5", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-1.95F, -3.1851F, 0.0525F, 3.9F, 3.4F, 4.02F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-1.638F, -0.3351F, 0.2025F, 3.276F, 0.55F, 3.57F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.56F, -3.4851F, 0.2825F, 3.12F, 0.75F, 3.41F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.25F, -2.5851F, 0.3525F, 0.3F, 2.0F, 3.27F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.37F, -2.1851F, 0.7025F, 0.18F, 1.2F, 2.57F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(1.95F, -2.5851F, 0.3525F, 0.3F, 2.0F, 3.27F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(2.19F, -2.1851F, 0.7025F, 0.18F, 1.2F, 2.57F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.01F, -2.9851F, 0.0025F, 4.02F, 3.0F, 0.3F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-2.07F, -1.6851F, 0.9025F, 0.37F, 1.0F, 1.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-1.0725F, -3.8351F, 0.3525F, 2.145F, 0.95F, 3.32F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-0.819F, -4.9251F, 0.8025F, 1.638F, 1.24F, 2.77F, new CubeDeformation(0.0F)).texOffs(528, 80)
				.addBox(-0.546F, -5.7251F, 1.1525F, 1.092F, 0.88F, 1.7F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.312F, -5.7251F, 2.3525F, 0.624F, 1.74F, 0.55F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.2075F, -2.6851F, 1.5025F, 0.55F, 0.6F, 0.3F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(1.6575F, -2.6851F, 1.5025F, 0.55F, 0.6F, 0.3F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 3.8742F, -0.0873F, 0.0175F, 0.0F));

		PartDefinition queue_6 = queue_5.addOrReplaceChild("queue_6", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-1.65F, -2.5851F, 0.0483F, 3.3F, 2.4F, 4.02F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-1.386F, -0.7351F, 0.1983F, 2.772F, 0.55F, 3.57F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.32F, -2.8851F, 0.2783F, 2.64F, 0.75F, 3.41F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.95F, -1.9851F, 0.3483F, 0.3F, 1.0F, 3.27F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.07F, -1.5851F, 0.6983F, 0.18F, 0.2F, 2.57F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(1.65F, -1.9851F, 0.3483F, 0.3F, 1.0F, 3.27F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(1.89F, -1.5851F, 0.6983F, 0.18F, 0.2F, 2.57F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.71F, -2.3851F, -0.0017F, 3.42F, 2.0F, 0.3F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-1.77F, -2.0851F, 0.8983F, 0.37F, 1.0F, 1.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-0.9075F, -3.2351F, 0.3483F, 1.815F, 0.95F, 3.32F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-0.693F, -4.0771F, 0.7983F, 1.386F, 0.992F, 2.77F, new CubeDeformation(0.0F)).texOffs(528, 80)
				.addBox(-0.462F, -4.7171F, 1.1483F, 0.924F, 0.704F, 1.7F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.264F, -4.7171F, 2.3483F, 0.528F, 1.332F, 0.55F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.9525F, -2.0851F, 1.4983F, 0.55F, 0.6F, 0.3F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(1.4025F, -2.0851F, 1.4983F, 0.55F, 0.6F, 0.3F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 3.8742F, -0.0524F, 0.0175F, 0.0F));

		PartDefinition queue_pointe = queue_6.addOrReplaceChild("queue_pointe",
				CubeListBuilder.create().texOffs(16, 16)
						.addBox(-1.2F, -2.4851F, 0.8241F, 2.4F, 2.1F, 3.8F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-1.0F, -2.9351F, 1.0241F, 2.0F, 0.65F, 3.4F, new CubeDeformation(0.0F)).texOffs(32, 112)
						.addBox(-0.9F, -0.4351F, 1.1241F, 1.8F, 0.65F, 3.1F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-1.5F, -2.1851F, 1.2241F, 0.3F, 1.4F, 3.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(1.2F, -2.1851F, 1.2241F, 0.3F, 1.4F, 3.0F, new CubeDeformation(0.0F)).texOffs(272, 48)
						.addBox(-0.7F, -4.9851F, 3.8241F, 1.4F, 2.5F, 2.2F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-0.45F, -5.5851F, 5.8241F, 0.9F, 1.2F, 1.2F, new CubeDeformation(0.0F)).texOffs(528, 80)
						.addBox(-0.55F, -6.6851F, 1.9241F, 1.1F, 1.9F, 1.8F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-0.35F, -7.2851F, 3.0241F, 0.7F, 0.9F, 0.7F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-0.3F, -6.6851F, 3.5741F, 0.6F, 1.6F, 0.15F, new CubeDeformation(0.0F)).texOffs(544, 16)
						.addBox(-1.26F, -2.5851F, 0.8241F, 2.52F, 2.4F, 0.3F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 0.0F, 3.8742F, -0.0524F, 0.0175F, 0.0F));

		PartDefinition jambe_av_g = boss.addOrReplaceChild("jambe_av_g", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-2.3982F, -0.0719F, -3.1522F, 4.8F, 7.4F, 5.8F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.8982F, 0.3281F, -3.4522F, 1.7F, 6.4F, 6.3F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.9482F, 1.7281F, -2.2522F, 0.25F, 3.8F, 3.8F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.3982F, 0.0281F, -5.0522F, 4.6F, 3.5F, 2.2F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.1982F, 3.3281F, -4.7522F, 4.2F, 3.6F, 1.9F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.9982F, 6.5281F, -4.8522F, 3.8F, 0.5F, 1.8F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.1982F, -0.0719F, -4.9522F, 4.2F, 0.5F, 2.0F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(1.7018F, 0.5281F, -2.9522F, 0.7F, 6.0F, 5.4F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.1982F, 0.4281F, 2.5478F, 4.4F, 5.7F, 1.3F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-2.3982F, 1.1281F, 1.3478F, 0.7F, 4.8F, 1.2F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.7982F, -1.2719F, -4.4522F, 5.6F, 1.5F, 8.1F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.5982F, -0.0719F, -4.5522F, 5.2F, 0.4F, 8.3F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-2.1982F, 7.0281F, -4.1522F, 4.4F, 0.9F, 7.2F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-0.5F, 3.6281F, -5.0322F, 2.3F, 2.2F, 0.18F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.4F, 5.6281F, -5.1022F, 2.1F, 0.3F, 0.2F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-0.2F, 4.9281F, -5.1322F, 1.5F, 0.4F, 0.18F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-0.2F, 4.1281F, -5.1322F, 1.5F, 0.4F, 0.18F, new CubeDeformation(0.0F)),
				PartPose.offset(-6.6918F, -21.1319F, 0.3522F));

		PartDefinition debris_cuisse_av_g = jambe_av_g
				.addOrReplaceChild(
						"debris_cuisse_av_g", CubeListBuilder.create().texOffs(608, 400).addBox(-3.1982F, -1.1719F,
								-5.2522F, 1.2F, 0.8F, 0.7F, new CubeDeformation(0.0F)),
						PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition genou_av_g = jambe_av_g.addOrReplaceChild("genou_av_g", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-2.91F, -0.6203F, -4.2522F, 5.824F, 2.8F, 7.8F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.574F, -0.8203F, -5.6522F, 5.152F, 1.9F, 1.7F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.238F, 0.8797F, -6.0522F, 4.48F, 1.6F, 1.7F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.342F, 2.1797F, -5.5522F, 2.688F, 1.3F, 1.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.014F, 0.3797F, -5.9022F, 4.032F, 0.5F, 0.3F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.806F, -0.1203F, -2.1522F, 0.896F, 1.7F, 3.7F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.918F, 0.0797F, -1.7522F, 0.336F, 1.3F, 2.9F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(2.914F, -0.1203F, -2.1522F, 0.896F, 1.7F, 3.7F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.118F, -1.0203F, 3.4478F, 2.24F, 1.6F, 1.4F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.574F, 1.9797F, -3.7522F, 5.152F, 8.0F, 6.9F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.798F, 2.2797F, -5.2522F, 5.6F, 6.5F, 1.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.574F, 2.3797F, -5.3022F, 5.152F, 1.6F, 1.55F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-0.3082F, 2.7797F, -5.4522F, 0.7F, 5.6F, 0.3F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-2.238F, 8.1797F, -5.2022F, 4.48F, 0.6F, 1.35F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.806F, 3.0797F, -4.2522F, 1.232F, 4.7F, 6.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.918F, 3.5797F, -3.3522F, 0.336F, 3.6F, 5.0F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.686F, 2.6797F, 3.0478F, 5.376F, 5.9F, 1.5F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.238F, 3.1797F, 4.4478F, 4.48F, 4.2F, 0.35F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-2.574F, 3.3797F, 1.7478F, 0.784F, 4.4F, 1.3F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.462F, 8.7797F, -3.7522F, 4.928F, 2.6F, 6.8F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.574F, 9.9797F, -3.8522F, 5.152F, 0.9F, 7.0F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.6F, 7.5797F, -4.3522F, 1.0F, 2.4F, 4.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.4F, 7.0797F, -3.7522F, 0.6F, 0.7F, 3.6F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 7.7484F, 0.0F));

		PartDefinition pied_av_g = genou_av_g.addOrReplaceChild("pied_av_g", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-2.8982F, 7.7182F, -6.7522F, 5.8F, 2.6F, 11.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.0982F, 5.5182F, -6.1522F, 6.2F, 2.6F, 10.8F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.5982F, 2.7182F, -4.9522F, 5.2F, 3.2F, 8.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.2982F, 2.8182F, -5.0522F, 4.6F, 1.7F, 7.5F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.5982F, 2.4182F, -4.7522F, 1.2F, 0.8F, 7.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.7482F, 1.9182F, -4.3522F, 5.5F, 1.0F, 7.2F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.4982F, 6.9182F, 4.2478F, 5.0F, 3.4F, 2.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.7982F, 8.3182F, 6.4478F, 3.6F, 2.0F, 1.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.4982F, 8.9182F, 7.8478F, 3.0F, 1.2F, 0.7F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.4482F, 4.1182F, -4.3522F, 0.55F, 4.2F, 8.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.5482F, 4.5182F, -3.9522F, 0.2F, 3.4F, 7.8F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(2.9018F, 4.1182F, -4.3522F, 0.55F, 4.2F, 8.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(3.3518F, 4.5182F, -3.9522F, 0.2F, 3.4F, 7.8F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(1.0018F, 8.5182F, -11.9522F, 1.5F, 1.9F, 5.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(1.1518F, 7.9682F, -10.2522F, 1.2F, 0.65F, 3.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(1.0018F, 8.8182F, -13.1522F, 1.5F, 1.6F, 1.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(1.3318F, 9.2182F, -14.2522F, 0.84F, 1.0F, 1.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(1.1018F, 7.6182F, -7.4522F, 1.3F, 1.1F, 1.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-0.7982F, 8.5182F, -12.7522F, 1.6F, 1.9F, 6.4F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-0.6482F, 7.9682F, -11.0522F, 1.3F, 0.65F, 4.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.7982F, 8.8182F, -13.9522F, 1.6F, 1.6F, 1.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.4182F, 9.2182F, -15.1522F, 0.84F, 1.0F, 1.3F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-0.6982F, 7.6182F, -7.4522F, 1.4F, 1.1F, 1.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.4982F, 8.5182F, -11.9522F, 1.5F, 1.9F, 5.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.3482F, 7.9682F, -10.2522F, 1.2F, 0.65F, 3.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.4982F, 8.8182F, -13.1522F, 1.5F, 1.6F, 1.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.1682F, 9.2182F, -14.2522F, 0.84F, 1.0F, 1.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.3982F, 7.6182F, -7.4522F, 1.3F, 1.1F, 1.1F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 9.8616F, 0.0F));

		PartDefinition jambe_av_d = boss.addOrReplaceChild("jambe_av_d", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-2.4018F, -0.0719F, -3.1522F, 4.8F, 7.4F, 5.8F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(2.1982F, 0.3281F, -3.4522F, 1.7F, 6.4F, 6.3F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(3.6982F, 1.7281F, -2.2522F, 0.25F, 3.8F, 3.8F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.2018F, 0.0281F, -5.0522F, 4.6F, 3.5F, 2.2F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.0018F, 3.3281F, -4.7522F, 4.2F, 3.6F, 1.9F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.8018F, 6.5281F, -4.8522F, 3.8F, 0.5F, 1.8F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.0018F, -0.0719F, -4.9522F, 4.2F, 0.5F, 2.0F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.4018F, 0.5281F, -2.9522F, 0.7F, 6.0F, 5.4F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.2018F, 0.4281F, 2.5478F, 4.4F, 5.7F, 1.3F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(1.6982F, 1.1281F, 1.3478F, 0.7F, 4.8F, 1.2F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.8018F, -1.2719F, -4.4522F, 5.6F, 1.5F, 8.1F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.6018F, -0.0719F, -4.5522F, 5.2F, 0.4F, 8.3F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-2.2018F, 7.0281F, -4.1522F, 4.4F, 0.9F, 7.2F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-0.5F, 3.6281F, -5.0322F, 2.3F, 2.2F, 0.18F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.4F, 5.6281F, -5.1022F, 2.1F, 0.3F, 0.2F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-0.2F, 4.9281F, -5.1322F, 1.5F, 0.4F, 0.18F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(-0.2F, 4.1281F, -5.1322F, 1.5F, 0.4F, 0.18F, new CubeDeformation(0.0F)),
				PartPose.offset(6.6918F, -21.1319F, 0.3522F));

		PartDefinition debris_cuisse_av_d = jambe_av_d
				.addOrReplaceChild(
						"debris_cuisse_av_d", CubeListBuilder.create().texOffs(608, 400).addBox(1.9982F, -1.1719F,
								-5.2522F, 1.2F, 0.8F, 0.7F, new CubeDeformation(0.0F)),
						PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition genou_av_d = jambe_av_d.addOrReplaceChild("genou_av_d", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-2.914F, -0.6203F, -4.2522F, 5.824F, 2.8F, 7.8F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.578F, -0.8203F, -5.6522F, 5.152F, 1.9F, 1.7F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.242F, 0.8797F, -6.0522F, 4.48F, 1.6F, 1.7F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.346F, 2.1797F, -5.5522F, 2.688F, 1.3F, 1.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.018F, 0.3797F, -5.9022F, 4.032F, 0.5F, 0.3F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(2.91F, -0.1203F, -2.1522F, 0.896F, 1.7F, 3.7F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(3.582F, 0.0797F, -1.7522F, 0.336F, 1.3F, 2.9F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.81F, -0.1203F, -2.1522F, 0.896F, 1.7F, 3.7F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.122F, -1.0203F, 3.4478F, 2.24F, 1.6F, 1.4F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.578F, 1.9797F, -3.7522F, 5.152F, 8.0F, 6.9F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.802F, 2.2797F, -5.2522F, 5.6F, 6.5F, 1.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.578F, 2.3797F, -5.3022F, 5.152F, 1.6F, 1.55F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(0.3082F, 2.7797F, -5.4522F, -0.7F, 5.6F, 0.3F, new CubeDeformation(0.0F)).texOffs(32, 112)
				.addBox(-2.242F, 8.1797F, -5.2022F, 4.48F, 0.6F, 1.35F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(2.574F, 3.0797F, -4.2522F, 1.232F, 4.7F, 6.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(3.582F, 3.5797F, -3.3522F, 0.336F, 3.6F, 5.0F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.69F, 2.6797F, 3.0478F, 5.376F, 5.9F, 1.5F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.242F, 3.1797F, 4.4478F, 4.48F, 4.2F, 0.35F, new CubeDeformation(0.0F)).texOffs(608, 400)
				.addBox(1.79F, 3.3797F, 1.7478F, 0.784F, 4.4F, 1.3F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.466F, 8.7797F, -3.7522F, 4.928F, 2.6F, 6.8F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.578F, 9.9797F, -3.8522F, 5.152F, 0.9F, 7.0F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.6F, 7.5797F, -4.3522F, 1.0F, 2.4F, 4.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.4F, 7.0797F, -3.7522F, 0.6F, 0.7F, 3.6F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 7.7484F, 0.0F));

		PartDefinition pied_av_d = genou_av_d.addOrReplaceChild("pied_av_d", CubeListBuilder.create().texOffs(16, 16)
				.addBox(-2.9018F, 7.7182F, -6.7522F, 5.8F, 2.6F, 11.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.1018F, 5.5182F, -6.1522F, 6.2F, 2.6F, 10.8F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.6018F, 2.7182F, -4.9522F, 5.2F, 3.2F, 8.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.3018F, 2.8182F, -5.0522F, 4.6F, 1.7F, 7.5F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.6018F, 2.4182F, -4.7522F, 1.2F, 0.8F, 7.0F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.7518F, 1.9182F, -4.3522F, 5.5F, 1.0F, 7.2F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.5018F, 6.9182F, 4.2478F, 5.0F, 3.4F, 2.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-1.8018F, 8.3182F, 6.4478F, 3.6F, 2.0F, 1.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-1.5018F, 8.9182F, 7.8478F, 3.0F, 1.2F, 0.7F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(2.8982F, 4.1182F, -4.3522F, 0.55F, 4.2F, 8.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(3.3482F, 4.5182F, -3.9522F, 0.2F, 3.4F, 7.8F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-3.4518F, 4.1182F, -4.3522F, 0.55F, 4.2F, 8.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-3.5518F, 4.5182F, -3.9522F, 0.2F, 3.4F, 7.8F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-2.5018F, 8.5182F, -11.9522F, 1.5F, 1.9F, 5.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.3518F, 7.9682F, -10.2522F, 1.2F, 0.65F, 3.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.5018F, 8.8182F, -13.1522F, 1.5F, 1.6F, 1.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-2.1718F, 9.2182F, -14.2522F, 0.84F, 1.0F, 1.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-2.4018F, 7.6182F, -7.4522F, 1.3F, 1.1F, 1.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(-0.8018F, 8.5182F, -12.7522F, 1.6F, 1.9F, 6.4F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-0.6518F, 7.9682F, -11.0522F, 1.3F, 0.65F, 4.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.8018F, 8.8182F, -13.9522F, 1.6F, 1.6F, 1.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(-0.4218F, 9.2182F, -15.1522F, 0.84F, 1.0F, 1.3F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(-0.7018F, 7.6182F, -7.4522F, 1.4F, 1.1F, 1.1F, new CubeDeformation(0.0F)).texOffs(16, 16)
				.addBox(0.9982F, 8.5182F, -11.9522F, 1.5F, 1.9F, 5.6F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(1.1482F, 7.9682F, -10.2522F, 1.2F, 0.65F, 3.6F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(0.9982F, 8.8182F, -13.1522F, 1.5F, 1.6F, 1.4F, new CubeDeformation(0.0F)).texOffs(544, 16)
				.addBox(1.3282F, 9.2182F, -14.2522F, 0.84F, 1.0F, 1.2F, new CubeDeformation(0.0F)).texOffs(272, 48)
				.addBox(1.0982F, 7.6182F, -7.4522F, 1.3F, 1.1F, 1.1F, new CubeDeformation(0.0F)),
				PartPose.offset(0.0F, 9.8616F, 0.0F));

		PartDefinition epave = boss.addOrReplaceChild("epave", CubeListBuilder.create(),
				PartPose.offset(0.0F, 0.0F, 0.0F));

		PartDefinition epave_14_r1 = epave.addOrReplaceChild("epave_14_r1",
				CubeListBuilder.create().texOffs(264, 392).addBox(-0.7044F, -1.2327F, -0.7044F, 1.4088F, 2.4654F,
						1.4088F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(6.3396F, 6.1635F, 4.2264F, -0.1745F, 0.0F, -0.3491F));

		PartDefinition epave_13_r1 = epave.addOrReplaceChild("epave_13_r1",
				CubeListBuilder.create().texOffs(264, 392).addBox(-0.7044F, -0.8805F, -0.7044F, 1.4088F, 1.761F,
						1.4088F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-7.044F, 6.5157F, -3.522F, 0.0F, 0.0F, 0.4363F));

		PartDefinition epave_12_r1 = epave.addOrReplaceChild("epave_12_r1",
				CubeListBuilder.create().texOffs(8, 8).addBox(-1.0566F, -1.0566F, -1.0566F, 2.1132F, 2.1132F, 2.1132F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.3522F, 6.3396F, 7.3962F, 0.1745F, 0.0F, -0.1745F));

		PartDefinition epave_11_r1 = epave.addOrReplaceChild("epave_11_r1",
				CubeListBuilder.create().texOffs(264, 392).addBox(-1.0566F, -1.4088F, -1.0566F, 2.1132F, 2.8176F,
						2.1132F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-5.9874F, 5.9874F, 3.1698F, -0.1745F, 0.0F, 0.2618F));

		PartDefinition epave_10_r1 = epave.addOrReplaceChild("epave_10_r1",
				CubeListBuilder.create().texOffs(264, 392).addBox(-0.7044F, -1.5849F, -0.7044F, 1.4088F, 3.1698F,
						1.4088F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(4.9308F, 5.8113F, -2.1132F, 0.0F, 0.0F, -0.3491F));

		PartDefinition epave_9_r1 = epave.addOrReplaceChild("epave_9_r1",
				CubeListBuilder.create().texOffs(264, 392).addBox(-0.8805F, -1.761F, -0.7044F, 1.761F, 3.522F, 1.4088F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-2.2893F, 5.6352F, -1.4088F, 0.0F, 0.0F, 0.3491F));

		PartDefinition epave_8_r1 = epave.addOrReplaceChild("epave_8_r1",
				CubeListBuilder.create().texOffs(8, 8).addBox(-2.1132F, -0.8805F, -1.4088F, 4.2264F, 1.761F, 2.8176F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-1.4088F, 6.5157F, 9.1572F, 0.0F, 0.4363F, 0.0F));

		PartDefinition epave_7_r1 = epave.addOrReplaceChild("epave_7_r1",
				CubeListBuilder.create().texOffs(8, 8).addBox(-2.1132F, -0.8805F, -1.761F, 4.2264F, 1.761F, 3.522F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 6.5157F, -2.4654F, 0.0F, -0.5236F, 0.0F));

		PartDefinition epave_6_r1 = epave.addOrReplaceChild("epave_6_r1",
				CubeListBuilder.create().texOffs(264, 392).addBox(-2.4654F, -1.0566F, -2.8176F, 4.9308F, 2.1132F,
						5.6352F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.6918F, 6.3396F, 4.9308F, 0.0F, 0.2618F, 0.0F));

		PartDefinition epave_5_r1 = epave.addOrReplaceChild("epave_5_r1",
				CubeListBuilder.create().texOffs(8, 8).addBox(-3.1698F, -2.1132F, -2.8176F, 6.3396F, 4.2264F, 5.6352F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(1.0566F, 5.283F, 4.2264F, 0.0F, -0.1745F, 0.0F));

		PartDefinition epave_4_r1 = epave.addOrReplaceChild("epave_4_r1",
				CubeListBuilder.create().texOffs(264, 392).addBox(-2.4654F, -1.4088F, -2.4654F, 4.9308F, 2.8176F,
						4.9308F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(7.3962F, 5.9874F, 2.4654F, 0.0F, 0.3491F, 0.0F));

		PartDefinition epave_3_r1 = epave.addOrReplaceChild("epave_3_r1",
				CubeListBuilder.create().texOffs(264, 392).addBox(-2.8176F, -1.2327F, -2.4654F, 5.6352F, 2.4654F,
						4.9308F, new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(-6.3396F, 6.1635F, -3.8742F, 0.0F, -0.4363F, 0.0F));

		PartDefinition epave_2_r1 = epave.addOrReplaceChild("epave_2_r1",
				CubeListBuilder.create().texOffs(8, 8).addBox(-2.8176F, -1.5849F, -2.4654F, 5.6352F, 3.1698F, 4.9308F,
						new CubeDeformation(0.0F)),
				PartPose.offsetAndRotation(0.0F, 5.8113F, -5.9874F, 0.0F, 0.1745F, 0.0F));

		PartDefinition epave_1_r1 = epave.addOrReplaceChild("epave_1_r1",
				CubeListBuilder.create().texOffs(264, 392).addBox(-2.4654F, -1.0566F, -2.4654F, 4.9308F, 2.1132F,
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