package net.mcreator.uranium.item;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Accessoires et sons des armes. Les objets eux-memes sont des elements MCreator (dossier « armes »).
 * Sons : enregistrements reels CC0 (opengameart.org : the-free-firearm-sound-library, Walther PPQ, AK-47 et Benelli Nova ; handgun-reload-sound-effect).
 * Ils sont enregistres ici, dans assets/uranium_guns, car MCreator regenere sounds.json et ses fichiers « init ».
 */
@EventBusSubscriber
public class GunContent {
	public static SoundEvent FIRE_SILENCED, EMPTY, ATTACH;

	/** Accessoires, dans l'ordre ou un clic droit les retire. « key » : donnee de l'arme qui indique qu'il est monte. */
	public enum Attachment {
		SIGHT("red_dot_sight", "modSight"), SILENCER("silencer_9mm", "modSilencer"), MAGAZINE("extended_magazine_9mm", "modMagazine");

		public final String id, key;

		Attachment(String id, String key) {
			this.id = id;
			this.key = key;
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
	}

	static Item item(String id) {
		return BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("uranium", id));
	}

	@SubscribeEvent
	public static void register(RegisterEvent event) {
		event.register(Registries.SOUND_EVENT, helper -> {
			for (Gun gun : Gun.values()) {
				gun.fire = sound(helper, gun.id + "_fire");
				gun.reload = sound(helper, gun.id + "_reload");
				gun.reloadEmpty = gun.shells ? gun.reload : sound(helper, gun.id + "_reload_empty");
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
