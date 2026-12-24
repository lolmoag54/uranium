package net.mcreator.uranium.item;

import java.util.function.Consumer;
import java.util.function.Function;

import net.mcreator.uranium.init.UraniumModTabs;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Munitions, accessoires et sons des armes.
 * Sons : enregistrements reels CC0 (opengameart.org : the-free-firearm-sound-library, Walther PPQ ; handgun-reload-sound-effect).
 * Enregistres ici, et non dans les fichiers « init », car MCreator regenere ceux-ci. Noms et sons : assets/uranium_guns.
 */
@EventBusSubscriber
public class GunContent {
	public static Item AMMO_9MM;
	public static SoundEvent FIRE, FIRE_SILENCED, EMPTY, RELOAD, RELOAD_EMPTY, ATTACH;

	/** Accessoires, dans l'ordre ou un clic droit les retire. « key » : donnee de l'arme qui indique qu'il est monte. */
	public enum Attachment {
		SIGHT("red_dot_sight", "modSight", "Bigger zoom, more accurate when aiming"), //
		SILENCER("silencer_9mm", "modSilencer", "Much quieter shots, slightly less damage"), //
		MAGAZINE("extended_magazine_9mm", "modMagazine", "33 rounds instead of 17");

		public final String id, key, help;
		public Item item;

		Attachment(String id, String key, String help) {
			this.id = id;
			this.key = key;
			this.help = help;
		}

		public boolean on(ItemStack gun) {
			return Glock17Item.data(gun).getBooleanOr(key, false);
		}

		public static Attachment of(ItemStack stack) {
			for (Attachment a : values())
				if (stack.is(a.item))
					return a;
			return null;
		}
	}

	@SubscribeEvent
	public static void register(RegisterEvent event) {
		event.register(Registries.SOUND_EVENT, helper -> {
			FIRE = sound(helper, "glock_fire");
			FIRE_SILENCED = sound(helper, "glock_fire_silenced");
			EMPTY = sound(helper, "glock_empty");
			RELOAD = sound(helper, "glock_reload");
			RELOAD_EMPTY = sound(helper, "glock_reload_empty");
			ATTACH = sound(helper, "gun_attach");
		});
		event.register(Registries.ITEM, helper -> {
			AMMO_9MM = item(helper, "ammo_9mm", Item::new);
			for (Attachment a : Attachment.values())
				a.item = item(helper, a.id, p -> new AttachmentItem(p.stacksTo(1), a.help));
		});
	}

	private static SoundEvent sound(RegisterEvent.RegisterHelper<SoundEvent> helper, String name) {
		Identifier id = Identifier.fromNamespaceAndPath("uranium_guns", name);
		SoundEvent sound = SoundEvent.createVariableRangeEvent(id);
		helper.register(id, sound);
		return sound;
	}

	private static Item item(RegisterEvent.RegisterHelper<Item> helper, String name, Function<Item.Properties, Item> factory) {
		Identifier id = Identifier.fromNamespaceAndPath("uranium", name);
		Item item = factory.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)));
		helper.register(id, item);
		return item;
	}

	@SubscribeEvent
	public static void fillTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey().equals(UraniumModTabs.URANIUMCREATIVETAB.getKey())) {
			event.accept(AMMO_9MM);
			for (Attachment a : Attachment.values())
				event.accept(a.item);
		}
	}

	private static class AttachmentItem extends Item {
		private final String help;

		AttachmentItem(Item.Properties properties, String help) {
			super(properties);
			this.help = help;
		}

		@Override
		public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
			super.appendHoverText(stack, context, display, lines, flag);
			lines.accept(Component.literal(help));
			lines.accept(Component.literal("Hold a Glock 17 and press V to attach it"));
		}
	}
}
