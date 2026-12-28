package net.mcreator.uranium.item;

import net.mcreator.uranium.UraniumGuns.Effect;
import net.mcreator.uranium.item.GunContent.Attachment;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Reglages de chaque arme. LA source est la fiche data/uranium/guns/<arme>.json (voir GunData) ; les nombres ci-dessous servent de repli si elle manque. Durees en ticks (20 = 1 s) ; un coeur = 2 points de degats, comptes par projectile. */
public enum Gun {
	// Degats : volontairement proches d'une epee vanilla. Une arme automatique ne doit pas depasser 30 a 40 points par seconde.
	//      sons       munition     balles degats projectiles portee | dispersion : hanche, visee, point rouge | cadence, rafale, recul | insertion, reload, reload_empty, une par une
	GLOCK17("glock", "ammo_9mm", 17, 4, 1, 80, 0.03, 0.003, 0.0015, 3, false, 1.5f, 28, 40, 46, false), //
	AK47("ak47", "ammo_762", 30, 3, 1, 110, 0.05, 0.006, 0.003, 2, true, 0.9f, 33, 46, 60, false), //
	SHOTGUN("shotgun", "ammo_12g", 6, 2, 8, 35, 0.11, 0.07, 0.07, 16, false, 5, 14, 14, 14, true), //
	NEUTRON_SMG("neutron_smg", "ammo_9mm", 32, 2.2f, 1, 60, 0.06, 0.014, 0.008, 2, true, 0.6f, 30, 42, 54, false), //
	HALF_LIFE_REVOLVER("half_life_revolver", "ammo_762", 6, 9, 1, 90, 0.03, 0.003, 0.0015, 10, false, 4, 33, 44, 44, false), //
	TWIN_ROD("twin_rod", "ammo_12g", 2, 3, 10, 26, 0.15, 0.11, 0.11, 5, false, 7, 26, 38, 38, false), //
	FALLOUT_CARBINE("fallout_carbine", "ammo_762", 30, 3.5f, 1, 120, 0.04, 0.004, 0.002, 11, false, 0.9f, 33, 46, 60, false), //
	CHERENKOV_RIFLE("cherenkov_rifle", "ammo_762", 5, 18, 1, 200, 0.09, 0, 0, 32, false, 5, 36, 51, 66, false), //
	CENTRIFUGE_MINIGUN("centrifuge_minigun", "ammo_762", 150, 1.8f, 1, 70, 0.08, 0.05, 0.05, 1, true, 0.25f, 49, 69, 90, false), //
	THORIUM_COIL_GUN("thorium_coil_gun", "energy_cell", 16, 5, 1, 40, 0.03, 0.005, 0.005, 9, false, 1.6f, 33, 46, 60, false), //
	CORIUM_LAUNCHER("corium_launcher", "corium_shell", 4, 12, 1, 70, 0.03, 0.006, 0.003, 22, false, 7, 16, 16, 16, true), //
	RADIUM_PLASMA_PISTOL("radium_plasma_pistol", "energy_cell", 20, 5, 1, 50, 0.03, 0.004, 0.002, 6, false, 1.8f, 27, 36, 36, false), //
	POLONIUM_RAILGUN("polonium_railgun", "energy_cell", 3, 24, 1, 160, 0.05, 0, 0, 50, false, 8, 39, 55, 72, false), //
	// 2026-12-26 : armurerie. Les cinq dernieres demandent le materiau d'un mini-boss.
	PIPE_RIFLE("pipe_rifle", "ammo_762", 1, 9, 1, 70, 0.05, 0.01, 0.006, 12, false, 4, 33, 46, 60, false), //
	LEAD_SLINGER("lead_slinger", "ammo_12g", 5, 14, 1, 70, 0.06, 0.008, 0.005, 18, false, 5, 14, 14, 14, true), //
	ISOTOPE_PISTOL("isotope_pistol", "ammo_9mm", 18, 2.6f, 1, 60, 0.035, 0.006, 0.004, 9, false, 1.2f, 27, 36, 36, false), //
	CYCLONE_LMG("cyclone_lmg", "ammo_762", 100, 2.6f, 1, 90, 0.07, 0.03, 0.02, 2, true, 0.5f, 33, 46, 60, false), //
	WHISPER_CARBINE("whisper_carbine", "ammo_9mm", 24, 4, 1, 70, 0.04, 0.004, 0.002, 4, true, 0.7f, 33, 46, 60, false), //
	PRISM_RIFLE("prism_rifle", "energy_cell", 12, 8, 1, 90, 0.03, 0.002, 0.002, 14, false, 2, 33, 46, 60, false), //
	SLAGTHROWER("slagthrower", "slag_charge", 60, 1.6f, 1, 10, 0.12, 0.1, 0.1, 2, true, 0.15f, 33, 46, 60, false), //
	BLIGHT_LAUNCHER("blight_launcher", "spore_shell", 4, 8, 1, 60, 0.03, 0.006, 0.003, 24, false, 6, 16, 16, 16, true), //
	// 2026-12-27 : deuxieme serie. Tout est dans la fiche JSON ; objets, recettes et noeuds : UraniumFirearms. Formes : tools/atelier/guns_plus.js.
	SERVICE_PISTOL("service_pistol"), HEAVY_PISTOL("heavy_pistol"), SNUB_REVOLVER("snub_revolver"), MAGNUM_REVOLVER("magnum_revolver"), //
	MACHINE_PISTOL("machine_pistol"), STAMPED_SMG("stamped_smg"), COMPACT_SMG("compact_smg"), BULLPUP_PDW("bullpup_pdw"), //
	MARSH_RIFLE("marsh_rifle"), FIELD_CARBINE("field_carbine"), BURST_RIFLE("burst_rifle"), BATTLE_RIFLE("battle_rifle"), //
	BULLPUP_RIFLE("bullpup_rifle"), LEVER_RIFLE("lever_rifle"), HUNTING_RIFLE("hunting_rifle"), MARKSMAN_RIFLE("marksman_rifle"), //
	ANTI_MATERIEL_RIFLE("anti_materiel_rifle"), SAWED_OFF("sawed_off"), COMBAT_SHOTGUN("combat_shotgun"), DRUM_SHOTGUN("drum_shotgun"), //
	SQUAD_LMG("squad_lmg"), GENERAL_MG("general_mg"), HEAVY_MG("heavy_mg"), GRENADE_LAUNCHER("grenade_launcher"), //
	REVOLVING_LAUNCHER("revolving_launcher"), ROCKET_LAUNCHER("rocket_launcher"), ARC_SMG("arc_smg"), GAMMA_RIFLE("gamma_rifle"), //
	FISSION_LANCE("fission_lance"), //
	// 2026-12-27, troisieme serie : cent armes inspirees d'armes reelles (tools/atelier/armes_reelles.js). Ajouter a la fin.
	CENTURION("centurion"), LIBERTY45("liberty45"), NEEDLE57("needle57"), COMPACT19("compact19"), MODULAR320("modular320"), //
	MARINER226("mariner226"), BOHEMIAN75("bohemian75"), POWER35("power35"), TOGGLE08("toggle08"), BROOMHANDLE("broomhandle"), //
	AGENT380("agent380"), BOULDER50("boulder50"), OFFICER18("officer18"), VOLLEY18("volley18"), TACTICAL45("tactical45"), //
	UNIVERSAL9("universal9"), TEMPEST9("tempest9"), SILENT_ROD("silent_rod"), VIPER357("viper357"), DRAGON44("dragon44"), //
	BEHEMOTH500("behemoth500"), FRONTIER45("frontier45"), GAS_SEAL95("gas_seal95"), BULL454("bull454"), HORNET9("hornet9"), //
	CLASSIC5("classic5"), WASP46("wasp46"), CROSSFLOW57("crossflow57"), KRAKEN45("kraken45"), BREATH10("breath10"), //
	TRENCH45("trench45"), BISON19("bison19"), DRUMFIRE41("drumfire41"), SIDEWINDER9("sidewinder9"), PIPEWORKS9("pipeworks9"), //
	QUARTER45("quarter45"), STINGER_EVO("stinger_evo"), FIELD40("field40"), STEPPE74("steppe74"), STEPPE12("steppe12"), //
	SHORTY74U("shorty74u"), DUPLEX94("duplex94"), BALANCE971("balance971"), COLUMN2("column2"), LONGLINE4("longline4"), //
	CAVALIER4("cavalier4"), SENTINEL416("sentinel416"), SCOUT_LIGHT("scout_light"), ALPINE_PUP("alpine_pup"), CLARION("clarion"), //
	SHORT36("short36"), JADE95("jade95"), DESERT_FOX("desert_fox"), ADRIATIC_PUP("adriatic_pup"), HELVETIA550("helvetia550"), //
	MORAVIA2("moravia2"), ALBION85("albion85"), RISING89("rising89"), SCOUT_HEAVY("scout_heavy"), RIGHT_ARM("right_arm"), //
	ROLLER3("roller3"), CLASSIC14("classic14"), PATHFINDER14("pathfinder14"), TAIGA_DMR("taiga_dmr"), PRECISION1("precision1"), //
	BOLT98("bolt98"), BOLT1903("bolt1903"), BOLT1891("bolt1891"), BOLT303("bolt303"), LONGSIGHT_AW("longsight_aw"), //
	FIFTY82("fifty82"), OUTREACH200("outreach200"), PUMP870("pump870"), PUMP500("pump500"), AUTO1014("auto1014"), //
	VERSATILE12("versatile12"), AUTO_AA12("auto_aa12"), CRUSHER23("crusher23"), TAIGA12("taiga12"), COACHGUN("coachgun"), //
	SUPPORT249("support249"), GENERALIST240("generalist240"), VETERAN60("veteran60"), REAPER54("reaper54"), SQUAD47("squad47"), //
	CADENCE3("cadence3"), HEAVY_FIFTY("heavy_fifty"), TWELVE_SEVEN("twelve_seven"), BLEEDER7("bleeder7"), LAUNCHER320("launcher320"), //
	THUMPER79("thumper79"), SHOULDER4("shoulder4"), RECOILLESS84("recoilless84"), HAWK_MISSILE("hawk_missile"), FURNACE202("furnace202"), //
	AUTO_GRENADE19("auto_grenade19"), POCKET_ROCKET("pocket_rocket"), CLIP_RIFLE1("clip_rifle1"), CARBINE39("carbine39"), SILENT39("silent39"), //
	// 2026-12-28, quatrieme serie : soixante armes de plus, inspirees d'armes reelles (tools/atelier/armes_inspirees.js). Ajouter a la fin.
	ROOK443("rook443"), VETERAN38("veteran38"), TULA33("tula33"), TRIAD93("triad93"), VERTEX9("vertex9"), HERON14("heron14"), //
	FRENZY18("frenzy18"), AUTOMAG44("automag44"), RACE2011("race2011"), RHINO357("rhino357"), DRAGOON47("dragoon47"), //
	CONSTABLE455("constable455"), MAGISTRATE410("magistrate410"), KNIGHT19("knight19"), KESTREL9("kestrel9"), //
	SPECTRE12("spectre12"), NORDIC31("nordic31"), SIEGE43("siege43"), GREASE3("grease3"), SCORPION61("scorpion61"), //
	ALPINE9("alpine9"), FOLDER2000("folder2000"), NOMAD47("nomad47"), THUNDER14("thunder14"), SHADE9("shade9"), //
	JADE191("jade191"), ADAPTIVE6("adaptive6"), CASELESS11("caseless11"), SAND_PUP95("sand_pup95"), SMOOTH2000("smooth2000"), //
	STORM44("storm44"), FUTURE8("future8"), SPEAR7("spear7"), DAWN2("dawn2"), JUNGLE16("jungle16"), HONEY300("honey300"), //
	MODULAR338("modular338"), SHRIKE54("shrike54"), SCOUT308("scout308"), HUSH127("hush127"), TUNDRA50("tundra50"), //
	CREST5000("crest5000"), RANCHER94("rancher94"), DROP_CARBINE("drop_carbine"), FROST43("frost43"), BLOSSOM99("blossom99"), //
	TWINTUBE14("twintube14"), SHOCKWAVE12("shockwave12"), BROOM97("broom97"), ORIGIN12("origin12"), //
	STAGECOACH87("stagecoach87"), OVERUNDER12("overunder12"), LANCER14("lancer14"), GRAMOPHONE27("gramophone27"), //
	IRONCLAD18("ironclad18"), TEMPEST_PK("tempest_pk"), OASIS7("oasis7"), POCKET72("pocket72"), LAKESIDE40("lakeside40"), //
	SKY_NEEDLE("sky_needle");

	public final String id, ammoId;
	public final float damage;
	public final int magazine, pellets, cooldown, loadAt, reloadTicks, reloadEmptyTicks;
	public final double range, spreadHip, spreadAim, spreadSight;
	/** « automatic » : tire tant que le clic est maintenu. « shells » : rechargement cartouche par cartouche, qu'un tir interrompt. */
	public final boolean automatic, shells;
	public final float recoil;
	/** Deuxieme serie : l'objet est enregistre par GunContent, pas par MCreator. */
	public final boolean second;
	/** Fiche JSON : tout ce qui n'a pas de colonne ci-dessus. */
	public final GunData data;
	/** Remplis a l'enregistrement, par GunContent. */
	public SoundEvent fire, reload, reloadEmpty;

	/** Arme de la deuxieme serie : la fiche est obligatoire, les nombres ici ne servent qu'a demarrer si elle est illisible. */
	Gun(String id) {
		this(id, "ammo_9mm", 10, 1, 1, 40, 0.05, 0.01, 0.006, 6, false, 1, 33, 46, 60, false, true);
	}

	Gun(String id, String ammoId, int magazine, float damage, int pellets, double range, double spreadHip, double spreadAim, double spreadSight, int cooldown, boolean automatic, float recoil, int loadAt, int reloadTicks, int reloadEmptyTicks,
			boolean shells) {
		this(id, ammoId, magazine, damage, pellets, range, spreadHip, spreadAim, spreadSight, cooldown, automatic, recoil, loadAt, reloadTicks, reloadEmptyTicks, shells, false);
	}

	Gun(String id, String ammoId, int magazine, float damage, int pellets, double range, double spreadHip, double spreadAim, double spreadSight, int cooldown, boolean automatic, float recoil, int loadAt, int reloadTicks, int reloadEmptyTicks,
			boolean shells, boolean second) {
		this.id = id;
		this.second = second;
		data = GunData.read("guns", id.equals("glock") ? "glock17" : id);
		this.ammoId = data.text(null, "ammo", ammoId);
		this.magazine = (int) data.num(null, "magazine", magazine);
		this.damage = (float) data.num("damage", "base", damage);
		this.pellets = (int) data.num("damage", "pellets", pellets);
		this.range = data.num(null, "range", range);
		this.spreadHip = data.num("spread", "hip", spreadHip);
		this.spreadAim = data.num("spread", "aim", spreadAim);
		this.spreadSight = data.num("spread", "sight", spreadSight);
		this.cooldown = (int) data.num(null, "cooldown", cooldown);
		this.automatic = data.text(null, "mode", automatic ? "auto" : "semi").equals("auto");
		this.recoil = (float) data.num("recoil", "vertical", recoil);
		this.loadAt = (int) data.num("reload", "load_at", loadAt);
		this.reloadTicks = (int) data.num("reload", "ticks", reloadTicks);
		this.reloadEmptyTicks = (int) data.num("reload", "empty_ticks", reloadEmptyTicks);
		this.shells = data.text("reload", "type", shells ? "shells" : "magazine").equals("shells");
	}

	/** Balles tirees par pression : trois pour la carabine. */
	public int burst() {
		return (int) data.num(null, "burst", this == FALLOUT_CARBINE || this == ISOTOPE_PISTOL ? 3 : 1);
	}

	/** Lunette : la visee remplit l'ecran. */
	public boolean scope() {
		return data.flag("aim", "scope", this == CHERENKOV_RIFLE);
	}

	private Effect effect;

	public Effect effect() {
		if (effect == null)
			effect = Effect.valueOf(data.text(null, "effect", defaultEffect().name()).toUpperCase(java.util.Locale.ROOT));
		return effect;
	}

	private Effect defaultEffect() {
		return switch (this) {
			case CHERENKOV_RIFLE -> Effect.PIERCE;
			case THORIUM_COIL_GUN -> Effect.CHAIN;
			case CORIUM_LAUNCHER -> Effect.BLAST;
			case RADIUM_PLASMA_PISTOL -> Effect.PLASMA;
			case POLONIUM_RAILGUN -> Effect.RAIL;
			case CYCLONE_LMG -> Effect.GUST;
			case WHISPER_CARBINE -> Effect.SILENT;
			case PRISM_RIFLE -> Effect.PRISM;
			case SLAGTHROWER -> Effect.FLAME;
			case BLIGHT_LAUNCHER -> Effect.SPORE;
			default -> Effect.NONE;
		};
	}

	/** Couleur des effets speciaux. */
	public int color() {
		return data.color(null, "color", defaultColor());
	}

	private int defaultColor() {
		return switch (this) {
			case THORIUM_COIL_GUN, CHERENKOV_RIFLE -> 0x5AC8FF;
			case CORIUM_LAUNCHER -> 0xFF7A18;
			case RADIUM_PLASMA_PISTOL -> 0x8DFF3C;
			case CYCLONE_LMG -> 0x9FE0FF;
			case PRISM_RIFLE -> 0x7DFFB0;
			case SLAGTHROWER -> 0xFF7A1E;
			case BLIGHT_LAUNCHER -> 0xC8FF7A;
			default -> 0xB45CFF;
		};
	}

	/** Nom de l'objet dans le registre. */
	public String item() {
		return this == GLOCK17 ? "glock17" : id;
	}

	public Item ammo() {
		return GunContent.item(ammoId);
	}

	/** Tient dans une main : crosse a monter, pas de poignee avant ni de lunette. */
	public boolean sidearm() {
		return second ? data.flag(null, "sidearm", false) : this == GLOCK17 || this == HALF_LIFE_REVOLVER || this == RADIUM_PLASMA_PISTOL || this == ISOTOPE_PISTOL || this == TWIN_ROD;
	}

	/** Famille de gestes : pistol, rifle, heavy ou energy. */
	public String style() {
		return data.text(null, "style", sidearm() ? "pistol" : ammoId.equals("energy_cell") ? "energy" : this == CENTRIFUGE_MINIGUN || this == CYCLONE_LMG || this == CORIUM_LAUNCHER || this == BLIGHT_LAUNCHER ? "heavy" : "rifle");
	}

	/** Tire de vraies balles : la bouche du canon accepte un accessoire. */
	private boolean ballistic() {
		return ammoId.startsWith("ammo_") && this != CENTRIFUGE_MINIGUN && this != WHISPER_CARBINE;
	}

	/** Durees de rechargement divisees par ce nombre (l'animation suit). */
	public double reloadRate() {
		return data.num("reload", "rate", this == PIPE_RIFLE ? 1.6 : this == CYCLONE_LMG ? 0.65 : 1);
	}

	/** Compatibilite des accessoires. Les points de montage dessines sont dans gun_meshes/mounts.json (tools/atelier/guns.js). */
	public boolean fits(Attachment a) {
		if (attachments == null) {
			attachments = data.list("attachments");
			if (attachments == null) {
				attachments = new java.util.HashSet<>();
				for (Attachment x : Attachment.values())
					if (defaultFits(x))
						attachments.add(x.id);
			}
		}
		return attachments.contains(a.id);
	}

	private java.util.Set<String> attachments;

	private boolean defaultFits(Attachment a) {
		boolean pump = this == SHOTGUN || this == LEAD_SLINGER || this == BLIGHT_LAUNCHER, optic = switch (this) {
			case CHERENKOV_RIFLE, CENTRIFUGE_MINIGUN, THORIUM_COIL_GUN, POLONIUM_RAILGUN -> false;
			default -> true;
		};
		return switch (a) {
			case SIGHT, VITRIFIED -> optic;
			case SCOPE -> optic && !sidearm() && this != SLAGTHROWER;
			case SILENCER -> this == GLOCK17 || this == NEUTRON_SMG || this == ISOTOPE_PISTOL;
			case BRAKE, LONG_BARREL -> ballistic();
			case MAGAZINE -> this == GLOCK17;
			case DRUM -> this == AK47 || this == FALLOUT_CARBINE || this == NEUTRON_SMG || this == WHISPER_CARBINE;
			case VERTICAL_GRIP, ANGLED_GRIP -> !sidearm() && !pump && this != CENTRIFUGE_MINIGUN && this != CORIUM_LAUNCHER;
			case SKELETON_STOCK -> sidearm();
			case HEAVY_STOCK -> !sidearm() && this != CENTRIFUGE_MINIGUN && this != WHISPER_CARBINE;
			case COOLANT -> !shells && this != PIPE_RIFLE;
			case ISOTOPE -> this != ISOTOPE_PISTOL && this != SLAGTHROWER;
			default -> false; // accessoires de 2026-12-27 : seulement par la fiche
		};
	}

	public static Gun of(ItemStack stack) {
		return stack.getItem() instanceof Glock17Item item ? item.gun : GLOCK17;
	}
}
