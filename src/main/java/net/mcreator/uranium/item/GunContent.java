package net.mcreator.uranium.item;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToDoubleFunction;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Accessoires, peintures et sons des armes. Les objets eux-memes sont des elements MCreator (dossier « armes »).
 * Un accessoire par emplacement (Category) ; Gun.fits dit ce que chaque arme accepte. Les effets sont des multiplicateurs, appliques par Glock17Item.
 * Sons : enregistrements reels CC0 (opengameart.org : the-free-firearm-sound-library, Walther PPQ, AK-47 et Benelli Nova ; handgun-reload-sound-effect).
 * Ils sont enregistres ici, dans assets/uranium_guns, car MCreator regenere sounds.json et ses fichiers « init ».
 */
@EventBusSubscriber
public class GunContent {
	public static SoundEvent FIRE_SILENCED, EMPTY, ATTACH;
	/** Bruits de manipulation (tools/atelier/armes_bruits.js) : chargeur sorti, remis, culasse tiree, relachee, cliquetis. */
	public static final SoundEvent[] HANDLING = new SoundEvent[5];

	/** Emplacements d'une arme, dans l'ordre du menu. */
	public enum Category {
		OPTIC("Optic"), MUZZLE("Muzzle"), BARREL("Barrel"), MAGAZINE("Magazine"), GRIP("Grip"), STOCK("Stock"), CONVERTER("Converter"), MODULE("Module");

		public final String title;

		Category(String title) {
			this.title = title;
		}
	}

	/** Accessoires, dans l'ordre ou un clic droit les retire. « key » : donnee de l'arme qui indique qu'il est monte. */
	public enum Attachment {
		//                                                                 degats portee hanche visee recul cadence recharge capacite bruit
		SIGHT("red_dot_sight", "modSight", Category.OPTIC, 1, 1, 1, 1, 1, 1, 1, 1, 1), //
		SILENCER("silencer_9mm", "modSilencer", Category.MUZZLE, 1, 1, 1, 1, 1, 1, 1, 1, 0.25), //
		MAGAZINE("extended_magazine_9mm", "modMagazine", Category.MAGAZINE, 1, 1, 1, 1, 1, 1, 1, 1, 1), //
		SCOPE("marksman_scope", "modScope", Category.OPTIC, 1, 1, 1.15, 0.15, 1, 1, 1, 1, 1), //
		VITRIFIED("vitrified_optic", "modVitrified", Category.OPTIC, 1, 1, 1, 0.6, 1, 1, 1, 1, 1), //
		BRAKE("muzzle_brake", "modBrake", Category.MUZZLE, 1, 1, 1, 1, 0.6, 1, 1, 1, 1.5), //
		LONG_BARREL("long_barrel", "modBarrel", Category.BARREL, 1.1, 1.35, 1.25, 0.85, 1, 1, 1, 1, 1), //
		DRUM("drum_magazine", "modDrum", Category.MAGAZINE, 1, 1, 1.1, 1, 1, 1, 0.8, 1.6, 1), //
		VERTICAL_GRIP("vertical_grip", "modVertical", Category.GRIP, 1, 1, 0.65, 1, 0.95, 1, 1, 1, 1), //
		ANGLED_GRIP("angled_grip", "modAngled", Category.GRIP, 1, 1, 1, 1, 0.85, 1, 1.25, 1, 1), //
		SKELETON_STOCK("skeleton_stock", "modSkeleton", Category.STOCK, 1, 1, 0.9, 0.8, 0.7, 1, 1, 1, 1), //
		HEAVY_STOCK("heavy_stock", "modHeavy", Category.STOCK, 1, 1, 1.2, 0.7, 0.55, 1, 1, 1, 1), //
		COOLANT("coolant_module", "modCoolant", Category.MODULE, 1, 1, 1, 1, 1, 0.82, 1, 1, 1), //
		ISOTOPE("isotope_module", "modIsotope", Category.MODULE, 1, 1, 1, 1, 1, 1, 1, 1, 1), //
		// 2026-12-27 : tout est dans data/uranium/attachments/<objet>.json. Ajouter a la FIN : le numero voyage dans le paquet du menu.
		PRECISION_SCOPE("precision_scope", "modPrecisionScope", Category.OPTIC), //
		THERMAL("thermal_optic", "modThermalOptic", Category.OPTIC), //
		COMPENSATOR("compensator", "modCompensator", Category.MUZZLE), //
		RIFLE_SILENCER("rifle_silencer", "modRifleSilencer", Category.MUZZLE), //
		MATCH_BARREL("match_barrel", "modMatchBarrel", Category.BARREL), //
		HEAVY_BARREL("heavy_barrel", "modHeavyBarrel", Category.BARREL), //
		EXTENDED("extended_magazine", "modExtendedMagazine", Category.MAGAZINE), //
		QUICK("quick_magazine", "modQuickMagazine", Category.MAGAZINE), //
		TACTICAL_STOCK("tactical_stock", "modTacticalStock", Category.STOCK), //
		LASER("laser_grip", "modLaserGrip", Category.GRIP), //
		OVERCLOCK("overclock_module", "modOverclockModule", Category.MODULE), //
		KIT_AP("kit_ap", "modKitAp", Category.CONVERTER), //
		KIT_HE("kit_he", "modKitHe", Category.CONVERTER), //
		KIT_INC("kit_inc", "modKitInc", Category.CONVERTER), //
		KIT_SUB("kit_sub", "modKitSub", Category.CONVERTER), //
		KIT_OP("kit_op", "modKitOp", Category.CONVERTER);

		public final String id, key;
		public final Category category;
		public final double damage, range, hip, aim, recoil, cooldown, reload, capacity, noise;
		/** Optiques : champ de vision pendant la visee (0 = ne change rien), hauteur du point de visee dans le modele, et lunette plein ecran. */
		public final double zoom, sightY;
		public final boolean scope;
		/** Recul lateral, chaleur par tir (0 = ne chauffe pas), longueur ajoutee au canon (unites Blockbench). */
		public final double side, heat, length;
		/** Convertisseur : ce que deviennent les balles ordinaires, ou null. */
		public final Round round;

		Attachment(String id, String key, Category category) {
			this(id, key, category, 1, 1, 1, 1, 1, 1, 1, 1, 1);
		}

		Attachment(String id, String key, Category category, double damage, double range, double hip, double aim, double recoil, double cooldown, double reload, double capacity, double noise) {
			this.id = id;
			this.key = key;
			this.category = category;
			GunData data = GunData.read("attachments", id); // LA source ; les nombres ci-dessus servent de repli
			this.damage = data.num(null, "damage", damage);
			this.range = data.num(null, "range", range);
			this.hip = data.num(null, "hip", hip);
			this.aim = data.num(null, "aim", aim);
			this.recoil = data.num(null, "recoil", recoil);
			this.cooldown = data.num(null, "cooldown", cooldown);
			this.reload = data.num(null, "reload", reload);
			this.capacity = data.num(null, "capacity", capacity);
			this.noise = data.num(null, "noise", noise);
			this.zoom = data.num(null, "zoom", key.equals("modScope") ? 0.25 : category == Category.OPTIC ? 0.55 : 0);
			this.sightY = data.num(null, "sight_y", 4.3);
			this.scope = data.flag(null, "scope", key.equals("modScope"));
			this.side = data.num(null, "side", 1);
			this.heat = data.num(null, "heat", 0);
			this.length = data.num(null, "length", key.equals("modBarrel") ? 12 : 0);
			String r = data.text(null, "round", null);
			this.round = r == null ? null : Round.of(r);
		}

		public Item item() {
			return GunContent.item(id);
		}

		public boolean on(ItemStack gun) {
			return Glock17Item.data(gun).getBooleanOr(key, false);
		}

		public static Attachment of(ItemStack stack) {
			for (Attachment a : values())
				if (stack.is(a.item()))
					return a;
			return null;
		}

		/** Tous les accessoires montes. */
		public static List<Attachment> on(CompoundTag tag) {
			List<Attachment> list = new ArrayList<>();
			for (Attachment a : values())
				if (tag.getBooleanOr(a.key, false))
					list.add(a);
			return list;
		}

		/** Celui qui occupe cet emplacement, ou null. */
		public static Attachment in(ItemStack gun, Category category) {
			for (Attachment a : on(Glock17Item.data(gun)))
				if (a.category == category)
					return a;
			return null;
		}

		static double product(ItemStack gun, ToDoubleFunction<Attachment> value) {
			double p = 1;
			for (Attachment a : on(Glock17Item.data(gun)))
				p *= value.applyAsDouble(a);
			return p;
		}
	}

	/** Types de balles. Une variante existe pour un calibre si l'objet « <munition>_<id> » est enregistre (UraniumFirearms.ITEMS, tire de tools/atelier/guns_plus.js). */
	public enum Round {
		//                      degats portee recul bruit
		STANDARD("", "Standard", 1, 1, 1, 1, 0xC98A4B), AP("ap", "AP", 0.95, 1, 1, 1, 0xC4CCD2), HE("he", "HE", 0.9, 1, 1, 1.1, 0xFFD23A), INC("inc", "Incendiary", 0.95, 1, 1, 1, 0xFF6A1E), OP("op", "Overcharged", 1.25, 1.15, 1.3, 1.2, 0xFF4D6A), SUB("sub", "Subsonic", 0.92, 0.75, 0.9, 0.33, 0x5AC8FF), DU("du", "Depleted uranium", 1.12, 1, 1.05, 1, 0x9DFF2E);

		public final String id, title;
		public final double damage, range, recoil, noise;
		public final int color;

		Round(String id, String title, double damage, double range, double recoil, double noise, int color) {
			this.id = id;
			this.title = title;
			this.damage = damage;
			this.range = range;
			this.recoil = recoil;
			this.noise = noise;
			this.color = color;
		}

		public static Round of(String id) {
			for (Round r : values())
				if (r.id.equals(id))
					return r;
			return STANDARD;
		}

		/** Perforante : une creature de plus, et la moitie de l'armure. */
		public boolean pierces() {
			return this == AP || this == DU;
		}

		/** L'objet de ce type pour un calibre, ou null. */
		public Item item(String ammo) {
			Identifier key = Identifier.fromNamespaceAndPath("uranium", this == STANDARD ? ammo : ammo + "_" + id);
			return BuiltInRegistries.ITEM.containsKey(key) ? BuiltInRegistries.ITEM.getValue(key) : null;
		}

		public static List<Round> all(String ammo) {
			List<Round> list = new ArrayList<>();
			for (Round r : values())
				if (r.item(ammo) != null)
					list.add(r);
			return list;
		}
	}

	/** Munition ou accessoire de la deuxieme serie : un objet avec son texte (item.uranium.<id>.description_N). */
	public static class Plain extends Item {
		Plain(Item.Properties properties) {
			super(properties);
		}

		@Override
		public void appendHoverText(ItemStack stack, Item.TooltipContext context, net.minecraft.world.item.component.TooltipDisplay display, java.util.function.Consumer<net.minecraft.network.chat.Component> lines, net.minecraft.world.item.TooltipFlag flag) {
			for (int i = 0; net.minecraft.locale.Language.getInstance().has(getDescriptionId() + ".description_" + i); i++)
				lines.accept(net.minecraft.network.chat.Component.translatable(getDescriptionId() + ".description_" + i).withStyle(net.minecraft.ChatFormatting.GRAY));
		}
	}

	/** Peintures : purement cosmetiques. Une image par peinture : textures/entities/armes_<id>.png, faite par tools/atelier/armes_pieces.js (FINISH). */
	public enum Skin {
		HAZARD("hazard"), TRINITITE("trinitite"), CORIUM("corium"), OVERGROWN("overgrown"), DESERT("desert"), ARCTIC("arctic"), COBALT("cobalt");

		public static final String KEY = "gunSkin";
		public final String id;

		Skin(String id) {
			this.id = id;
		}

		public Item item() {
			return GunContent.item("paint_kit_" + id);
		}

		/** La peinture de cette arme, ou null. */
		public static Skin on(ItemStack gun) {
			String id = Glock17Item.data(gun).getStringOr(KEY, "");
			for (Skin s : values())
				if (s.id.equals(id))
					return s;
			return null;
		}
	}

	public static Item item(String id) {
		return BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("uranium", id));
	}

	/** Objets de la deuxieme serie, a la suite de l'onglet des armes. */
	@SubscribeEvent
	public static void tab(net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent event) {
		if (!event.getTabKey().identifier().equals(Identifier.fromNamespaceAndPath("uranium", "weaponscreativetab")))
			return;
		for (Gun gun : Gun.values())
			if (gun.second)
				event.accept(item(gun.item()));
		for (String id : net.mcreator.uranium.UraniumFirearms.ITEMS)
			event.accept(item(id));
	}

	@SubscribeEvent
	public static void register(RegisterEvent event) {
		event.register(Registries.ITEM, helper -> {
			for (Gun gun : Gun.values())
				if (gun.second)
					helper.register(id(gun.item()), new Glock17Item(properties(gun.item()), gun));
			for (String id : net.mcreator.uranium.UraniumFirearms.ITEMS)
				helper.register(id(id), new Plain(properties(id).stacksTo(id.startsWith("ammo_") || id.startsWith("energy_cell") || id.startsWith("autocannon_round") ? 64 : id.startsWith("grenade_40") || id.startsWith("rocket") || id.startsWith("tank_shell") || id.startsWith("shell_84") || id.startsWith("paint_kit") ? 16 : id.equals("missile") ? 4 : 1)));
		});
		event.register(Registries.SOUND_EVENT, helper -> {
			for (Gun gun : Gun.values()) {
				gun.fire = sound(helper, gun.data.text("sounds", "fire", gun.id + "_fire"));
				gun.reload = sound(helper, gun.data.text("sounds", "reload", gun.id + "_reload"));
				gun.reloadEmpty = gun.shells ? gun.reload : sound(helper, gun.data.text("sounds", "reload_empty", gun.id + "_reload_empty"));
			}
			FIRE_SILENCED = sound(helper, "glock_fire_silenced");
			EMPTY = sound(helper, "glock_empty");
			ATTACH = sound(helper, "gun_attach");
			for (int i = 0; i < HANDLING.length; i++)
				HANDLING[i] = sound(helper, new String[]{"gun_mag_out", "gun_mag_in", "gun_bolt_back", "gun_bolt_forward", "gun_rattle"}[i]);
		});
	}

	private static Identifier id(String id) {
		return Identifier.fromNamespaceAndPath("uranium", id);
	}

	private static Item.Properties properties(String id) {
		return new Item.Properties().setId(net.minecraft.resources.ResourceKey.create(Registries.ITEM, id(id)));
	}

	private static SoundEvent sound(RegisterEvent.RegisterHelper<SoundEvent> helper, String name) {
		Identifier id = Identifier.fromNamespaceAndPath("uranium_guns", name);
		SoundEvent sound = SoundEvent.createVariableRangeEvent(id);
		helper.register(id, sound);
		return sound;
	}
}
