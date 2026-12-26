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

	/** Emplacements d'une arme, dans l'ordre du menu. */
	public enum Category {
		OPTIC("Optic"), MUZZLE("Muzzle"), MAGAZINE("Magazine"), GRIP("Grip"), STOCK("Stock"), MODULE("Module");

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
		LONG_BARREL("long_barrel", "modBarrel", Category.MUZZLE, 1.1, 1.35, 1.25, 0.85, 1, 1, 1, 1, 1), //
		DRUM("drum_magazine", "modDrum", Category.MAGAZINE, 1, 1, 1.1, 1, 1, 1, 0.8, 1.6, 1), //
		VERTICAL_GRIP("vertical_grip", "modVertical", Category.GRIP, 1, 1, 0.65, 1, 0.95, 1, 1, 1, 1), //
		ANGLED_GRIP("angled_grip", "modAngled", Category.GRIP, 1, 1, 1, 1, 0.85, 1, 1.25, 1, 1), //
		SKELETON_STOCK("skeleton_stock", "modSkeleton", Category.STOCK, 1, 1, 0.9, 0.8, 0.7, 1, 1, 1, 1), //
		HEAVY_STOCK("heavy_stock", "modHeavy", Category.STOCK, 1, 1, 1.2, 0.7, 0.55, 1, 1, 1, 1), //
		COOLANT("coolant_module", "modCoolant", Category.MODULE, 1, 1, 1, 1, 1, 0.82, 1, 1, 1), //
		ISOTOPE("isotope_module", "modIsotope", Category.MODULE, 1, 1, 1, 1, 1, 1, 1, 1, 1);

		public final String id, key;
		public final Category category;
		public final double damage, range, hip, aim, recoil, cooldown, reload, capacity, noise;
		/** Optiques : champ de vision pendant la visee (0 = ne change rien), hauteur du point de visee dans le modele, et lunette plein ecran. */
		public final double zoom, sightY;
		public final boolean scope;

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

	/** Peintures : purement cosmetiques. Le motif est calcule par client/GunSkins a partir de la texture de l'arme. */
	public enum Skin {
		HAZARD("hazard", 0xD3A017, 0x1B1C1F), TRINITITE("trinitite", 0x2F8F5B, 0xC9FFE0), CORIUM("corium", 0x2A201C, 0xFF8A2A), OVERGROWN("overgrown", 0x7A2F6A, 0xE8F5C0);

		public static final String KEY = "gunSkin";
		public final String id;
		public final int base, accent;

		Skin(String id, int base, int accent) {
			this.id = id;
			this.base = base;
			this.accent = accent;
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

	static Item item(String id) {
		return BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("uranium", id));
	}

	@SubscribeEvent
	public static void register(RegisterEvent event) {
		event.register(Registries.SOUND_EVENT, helper -> {
			for (Gun gun : Gun.values()) {
				gun.fire = sound(helper, gun.data.text("sounds", "fire", gun.id + "_fire"));
				gun.reload = sound(helper, gun.data.text("sounds", "reload", gun.id + "_reload"));
				gun.reloadEmpty = gun.shells ? gun.reload : sound(helper, gun.data.text("sounds", "reload_empty", gun.id + "_reload_empty"));
			}
			FIRE_SILENCED = sound(helper, "glock_fire_silenced");
			EMPTY = sound(helper, "glock_empty");
			ATTACH = sound(helper, "gun_attach");
		});
	}

	private static SoundEvent sound(RegisterEvent.RegisterHelper<SoundEvent> helper, String name) {
		Identifier id = Identifier.fromNamespaceAndPath("uranium_guns", name);
		SoundEvent sound = SoundEvent.createVariableRangeEvent(id);
		helper.register(id, sound);
		return sound;
	}
}
