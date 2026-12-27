package net.mcreator.uranium.item;

import java.util.function.Consumer;

import net.mcreator.uranium.GunBehaviors;
import net.mcreator.uranium.UraniumGuns;
import net.mcreator.uranium.UraniumMod;
import net.mcreator.uranium.item.GunContent.Attachment;
import net.mcreator.uranium.item.GunContent.Skin;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.level.Level;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/**
 * Toutes les armes a feu : le Glock 17 (element MCreator verrouille) et celles que GunContent enregistre. Reglages par arme : Gun.
 *
 * Clic gauche : tir. Clic droit maintenu : visee. R : rechargement (munitions de l'inventaire, gratuit en creatif).
 * Accessoires (GunContent) : menu client/GunMenu (touche V), ou dans l'inventaire, clic gauche avec l'accessoire sur l'arme pour le monter, clic droit a vide pour le retirer.
 * Commandes, zoom et compteur : client/Glock17Client. Rendu : client/renderer/item/Glock17ItemRenderer.
 *
 * Donnees de l'item : « gunAmmo » (balles, plein si absent), « gunAnim » + « gunStart » (animation et heure du monde au depart),
 * « gunLoad » (heure a laquelle le chargeur est insere, 0 = pas de rechargement), « mod... » (accessoires montes), « gunSkin » (peinture).
 * L'inspection (touche X) est une animation du client seul : client/Glock17Client et le rendu.
 */
@EventBusSubscriber
public class Glock17Item extends Item {
	public static final int FIRE = 1, RELOAD = 2, RELOAD_EMPTY = 3;
	private static final int EXTENDED_MAGAZINE = 33;
	public final Gun gun;

	/** Appele par le code genere de MCreator. */
	public Glock17Item(Item.Properties properties) {
		this(properties, Gun.GLOCK17);
	}

	public Glock17Item(Item.Properties properties, Gun gun) {
		super(properties.stacksTo(1).component(DataComponents.USE_EFFECTS, new UseEffects(false, false, 0.6f)));
		this.gun = gun;
	}

	/** Demande du client : tirer, recharger, monter/retirer l'accessoire « kind - ATTACHMENT » ou la peinture « kind - SKIN ». Tout est verifie cote serveur. */
	public record Action(int kind) implements CustomPacketPayload {
		public static final int FIRE = 0, RELOAD = 1, ATTACHMENT = 2, SKIN = 100;
		public static final Type<Action> TYPE = new Type<>(Identifier.fromNamespaceAndPath("uranium", "glock17_action"));
		public static final StreamCodec<RegistryFriendlyByteBuf, Action> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Action::kind, Action::new);

		@Override
		public Type<Action> type() {
			return TYPE;
		}
	}

	@SubscribeEvent
	public static void registerPayload(RegisterPayloadHandlersEvent event) {
		event.registrar("1").playToServer(Action.TYPE, Action.STREAM_CODEC, (message, context) -> context.enqueueWork(() -> {
			if (context.player() instanceof ServerPlayer player && player.isAlive() && !player.isSpectator() && player.getMainHandItem().getItem() instanceof Glock17Item) {
				ItemStack gun = player.getMainHandItem();
				int attachment = message.kind() - Action.ATTACHMENT, skin = message.kind() - Action.SKIN;
				if (message.kind() == Action.FIRE)
					fire(player, gun);
				else if (message.kind() == Action.RELOAD)
					reload(player, gun, false);
				else if (attachment >= 0 && attachment < Attachment.values().length)
					toggle(player, gun, Attachment.values()[attachment]);
				else if (skin >= 0 && skin < Skin.values().length)
					paint(player, gun, Skin.values()[skin]);
			}
		}));
	}

	public static CompoundTag data(ItemStack stack) {
		return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
	}

	public static int ammo(ItemStack stack) {
		return data(stack).getIntOr("gunAmmo", Gun.of(stack).magazine);
	}

	public static int capacity(ItemStack stack) {
		return Attachment.MAGAZINE.on(stack) ? EXTENDED_MAGAZINE : (int) Math.round(Gun.of(stack).magazine * Attachment.product(stack, a -> a.capacity));
	}

	/** Degats d'un projectile. */
	public static float damage(ItemStack stack) {
		float d = (float) (Gun.of(stack).damage * Attachment.product(stack, a -> a.damage));
		return Attachment.SILENCER.on(stack) ? Math.max(1, d - 1) : d;
	}

	/** Distance a laquelle on entend un tir, en blocs. */
	public static int noise(ItemStack stack) {
		return (int) Math.round(Gun.of(stack).data.num(null, "noise", Gun.of(stack) == Gun.WHISPER_CARBINE ? 10 : 64) * Attachment.product(stack, a -> a.noise));
	}

	public static double range(ItemStack stack) {
		return Gun.of(stack).range * Attachment.product(stack, a -> a.range);
	}

	/** Ticks entre deux tirs. */
	public static int cooldown(ItemStack stack) {
		return Math.max(1, (int) Math.round(Gun.of(stack).cooldown * Attachment.product(stack, a -> a.cooldown)));
	}

	public static float recoil(ItemStack stack) {
		return (float) (Gun.of(stack).recoil * Attachment.product(stack, a -> a.recoil));
	}

	public static double spread(ItemStack stack, boolean aiming) {
		Gun gun = Gun.of(stack);
		return aiming ? (Attachment.SIGHT.on(stack) ? gun.spreadSight : gun.spreadAim) * Attachment.product(stack, a -> a.aim) : gun.spreadHip * Attachment.product(stack, a -> a.hip);
	}

	/** Vitesse de rechargement : 1.25 = 25 % plus rapide. L'animation et le son la suivent. */
	public static double reloadRate(ItemStack stack) {
		return Gun.of(stack).reloadRate() * Attachment.product(stack, a -> a.reload);
	}

	/** L'arme telle qu'elle serait avec (ou sans) cet accessoire, pour le menu. */
	public static ItemStack preview(ItemStack gun, Attachment attachment, boolean on) {
		ItemStack copy = gun.copy();
		Attachment old = Attachment.in(copy, attachment.category);
		if (on && old != null)
			set(copy, old, false);
		set(copy, attachment, on);
		return copy;
	}

	/** Monte ou retire un accessoire. Renvoie le nombre de balles qui ne tiennent plus dans le chargeur. */
	private static int set(ItemStack gun, Attachment attachment, boolean on) {
		CustomData.update(DataComponents.CUSTOM_DATA, gun, tag -> {
			if (on)
				tag.putBoolean(attachment.key, true);
			else
				tag.remove(attachment.key);
		});
		int extra = data(gun).contains("gunAmmo") ? Math.max(0, ammo(gun) - capacity(gun)) : 0;
		if (extra > 0)
			CustomData.update(DataComponents.CUSTOM_DATA, gun, tag -> tag.putInt("gunAmmo", capacity(gun)));
		return extra;
	}

	/** Depuis le menu : l'accessoire vient de l'inventaire et y retourne. En creatif, rien n'est consomme ni rendu. */
	private static void toggle(ServerPlayer player, ItemStack gun, Attachment attachment) {
		if (isReloading(gun, player.level()) || !Gun.of(gun).fits(attachment))
			return;
		boolean on = !attachment.on(gun), free = player.hasInfiniteMaterials();
		if (on && !free && !take(player, attachment.item()))
			return;
		// un seul accessoire par emplacement : l'ancien revient dans l'inventaire
		Attachment old = on ? Attachment.in(gun, attachment.category) : attachment;
		int extra = old == null ? 0 : set(gun, old, false);
		if (on)
			extra += set(gun, attachment, true);
		if (!free) {
			if (old != null)
				player.getInventory().placeItemBackInInventory(new ItemStack(old.item()));
			if (extra > 0)
				player.getInventory().placeItemBackInInventory(new ItemStack(Gun.of(gun).ammo(), extra));
		}
		sound(player.level(), player, GunContent.ATTACH, 0.7f, on ? 1 : 0.85f);
	}

	private static boolean take(ServerPlayer player, Item item) {
		for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++)
			if (player.getInventory().getItem(slot).is(item)) {
				player.getInventory().getItem(slot).shrink(1);
				return true;
			}
		return false;
	}

	/** Pose, change ou retire la peinture ; l'ancien kit revient dans l'inventaire. */
	private static void paint(ServerPlayer player, ItemStack gun, Skin skin) {
		Skin old = Skin.on(gun);
		boolean on = old != skin, free = player.hasInfiniteMaterials();
		if (on && !free && !take(player, skin.item()))
			return;
		setSkin(gun, on ? skin : null);
		if (old != null && !free)
			player.getInventory().placeItemBackInInventory(new ItemStack(old.item()));
		sound(player.level(), player, GunContent.ATTACH, 0.7f, 1.3f);
	}

	/** « custom_model_data » choisit l'icone peinte (assets/uranium/items/<arme>.json). */
	public static void setSkin(ItemStack gun, Skin skin) {
		CustomData.update(DataComponents.CUSTOM_DATA, gun, tag -> {
			if (skin == null)
				tag.remove(Skin.KEY);
			else
				tag.putString(Skin.KEY, skin.id);
		});
		if (skin == null)
			gun.remove(DataComponents.CUSTOM_MODEL_DATA);
		else
			gun.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(java.util.List.of(), java.util.List.of(), java.util.List.of(skin.id), java.util.List.of()));
	}

	/** Vrai tant que l'animation de rechargement n'est pas finie. */
	public static boolean isReloading(ItemStack stack, Level level) {
		CompoundTag tag = data(stack);
		int anim = tag.getIntOr("gunAnim", 0);
		long elapsed = level.getGameTime() - tag.getLongOr("gunStart", 0);
		return anim == RELOAD && elapsed * reloadRate(stack) < Gun.of(stack).reloadTicks || anim == RELOAD_EMPTY && elapsed * reloadRate(stack) < Gun.of(stack).reloadEmptyTicks;
	}

	/** Le rechargement empeche de tirer, sauf cartouche par cartouche quand il en reste deja une. */
	public static boolean canFire(ItemStack stack, Level level) {
		return !isReloading(stack, level) || Gun.of(stack).shells && ammo(stack) > 0;
	}

	public static int reserve(Player player, Gun gun) {
		int count = 0;
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (stack.is(gun.ammo()))
				count += stack.getCount();
		}
		return count;
	}

	private static void play(ItemStack stack, Level level, int animation, int ammo, long loadAt) {
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
			tag.putInt("gunAnim", animation);
			tag.putLong("gunStart", level.getGameTime());
			tag.putInt("gunAmmo", ammo);
			tag.putLong("gunLoad", loadAt);
		});
	}

	private static void sound(ServerLevel level, Player player, SoundEvent sound, float volume, float pitch) {
		level.playSound(null, player, sound, SoundSource.PLAYERS, volume, pitch);
	}

	private static void fire(ServerPlayer player, ItemStack stack) {
		ServerLevel level = player.level();
		CompoundTag tag = data(stack);
		Gun gun = Gun.of(stack);
		if (!canFire(stack, level) || tag.getIntOr("gunAnim", 0) == FIRE && level.getGameTime() - tag.getLongOr("gunStart", 0) < cooldown(stack))
			return;
		int ammo = ammo(stack);
		if (ammo <= 0) {
			sound(level, player, GunContent.EMPTY, 0.6f, 1);
			return;
		}
		shot(level, player, stack);
		for (int i = 1; i < gun.burst(); i++)
			UraniumMod.queueServerWork(2 * i, () -> {
				if (player.isAlive() && player.level() == level && player.getMainHandItem() == stack && ammo(stack) > 0 && !isReloading(stack, level))
					shot(level, player, stack);
			});
	}

	private static void shot(ServerLevel level, ServerPlayer player, ItemStack stack) {
		Gun gun = Gun.of(stack);
		play(stack, level, FIRE, ammo(stack) - 1, 0);
		// Au-dela de 1, le volume augmente la portee du son : 4 = 64 blocs, contre 16 avec le silencieux.
		sound(level, player, Attachment.SILENCER.on(stack) ? GunContent.FIRE_SILENCED : gun.fire, noise(stack) <= 16 ? 0.6f : noise(stack) / 16f, 0.96f + player.getRandom().nextFloat() * 0.08f);

		boolean aiming = player.isUsingItem(), silenced = Attachment.SILENCER.on(stack);
		double spread = spread(stack, aiming) * UraniumGuns.bloom(player, gun);
		boolean isotope = gun == Gun.ISOTOPE_PISTOL || Attachment.ISOTOPE.on(stack);
		for (int i = 0; i < gun.pellets; i++)
			UraniumGuns.shoot(level, player, gun, spread, range(stack), damage(stack), aiming, isotope, i == 0 && ammo(stack) % gun.data.tracerEvery == 0, i == 0);
		UraniumGuns.fired(level, player, gun, aiming, silenced, noise(stack));
	}

	/** « chained » : cartouche suivante d'un rechargement une par une ; l'arme est deja inclinee, alors que « reload_empty » part du repos. */
	private static void reload(ServerPlayer player, ItemStack stack, boolean chained) {
		ServerLevel level = player.level();
		Gun gun = Gun.of(stack);
		int ammo = ammo(stack);
		if (ammo >= capacity(stack) || isReloading(stack, level))
			return;
		if (!player.hasInfiniteMaterials() && reserve(player, gun) == 0) {
			player.sendOverlayMessage(Component.literal("No ").append(new ItemStack(gun.ammo()).getHoverName()));
			return;
		}
		player.stopUsingItem();
		play(stack, level, (gun.shells ? !chained : ammo == 0) ? RELOAD_EMPTY : RELOAD, ammo, level.getGameTime() + Math.max(1, Math.round(gun.loadAt / reloadRate(stack))));
		// Le son dure tout le rechargement, cale sur l'animation.
		if (!chained)
			UraniumGuns.reloading(level, player, gun, gun.magazine - ammo);
		sound(level, player, ammo == 0 ? gun.reloadEmpty : gun.reload, 0.8f, (float) Math.clamp(reloadRate(stack), 0.6, 1.8));
	}

	/** Fin du rechargement, ou annulation si le joueur change d'objet avant l'insertion du chargeur. */
	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, EquipmentSlot slot) {
		if (slot == EquipmentSlot.MAINHAND && level.getGameTime() % 5 == 0 && owner instanceof ServerPlayer seer && seer.isUsingItem() && Attachment.VITRIFIED.on(stack))
			UraniumGuns.mark(level, seer);
		if (slot == EquipmentSlot.MAINHAND && level.getGameTime() % 10 == 0 && owner instanceof ServerPlayer holder)
			GunBehaviors.tick(level, holder, stack);
		boolean dash = slot == EquipmentSlot.MAINHAND && owner instanceof ServerPlayer runner && UraniumGuns.startedSprint(runner);
		long loadAt = data(stack).getLongOr("gunLoad", 0);
		if (loadAt == 0 || !(owner instanceof Player player))
			return;
		int ammo = ammo(stack);
		if (slot != EquipmentSlot.MAINHAND || dash && level.getGameTime() < loadAt && Gun.of(stack).data.sprintCancels) { // partir en courant annule aussi
			play(stack, level, 0, ammo, 0);
		} else if (level.getGameTime() >= loadAt) {
			Gun gun = Gun.of(stack);
			int missing = Math.min(gun.shells ? 1 : Integer.MAX_VALUE, Math.max(0, capacity(stack) - ammo)), taken = player.hasInfiniteMaterials() ? missing : 0;
			for (int i = 0; i < player.getInventory().getContainerSize() && taken < missing; i++) {
				ItemStack other = player.getInventory().getItem(i);
				if (other.is(gun.ammo())) {
					int n = Math.min(missing - taken, other.getCount());
					other.shrink(n);
					taken += n;
				}
			}
			int loaded = ammo + taken;
			CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
				tag.putInt("gunAmmo", loaded);
				tag.putLong("gunLoad", 0);
			});
			if (gun.shells && taken > 0 && loaded < capacity(stack) && player instanceof ServerPlayer shooter && (player.hasInfiniteMaterials() || reserve(player, gun) > 0))
				reload(shooter, stack, true);
		}
	}

	@Override
	public boolean overrideOtherStackedOnMe(ItemStack gun, ItemStack held, Slot slot, ClickAction click, Player player, SlotAccess cursor) {
		if (!slot.allowModification(player))
			return false;
		if (click == ClickAction.PRIMARY) {
			Attachment attachment = Attachment.of(held);
			if (attachment == null || Attachment.in(gun, attachment.category) != null || !Gun.of(gun).fits(attachment))
				return false;
			set(gun, attachment, true);
			held.shrink(1);
			player.playSound(GunContent.ATTACH, 0.7f, 1);
			return true;
		}
		if (!held.isEmpty())
			return false;
		for (Attachment attachment : Attachment.values()) {
			if (!attachment.on(gun))
				continue;
			int extra = set(gun, attachment, false);
			cursor.set(new ItemStack(attachment.item()));
			if (extra > 0 && !player.hasInfiniteMaterials())
				player.getInventory().placeItemBackInInventory(new ItemStack(Gun.of(gun).ammo(), extra));
			player.playSound(GunContent.ATTACH, 0.7f, 0.85f);
			return true;
		}
		return false;
	}

	/** Clic droit maintenu = visee. */
	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		if (hand != InteractionHand.MAIN_HAND)
			return InteractionResult.PASS;
		player.startUsingItem(hand);
		return InteractionResult.CONSUME;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity user) {
		return 72000;
	}

	/** La visee continue quand les donnees de l'arme changent (a chaque tir). */
	@Override
	public boolean canContinueUsing(ItemStack oldStack, ItemStack newStack) {
		return ItemStack.isSameItem(oldStack, newStack);
	}

	/** Sans cela, l'arme plonge hors de l'ecran a chaque tir, car ses donnees changent. */
	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
		return slotChanged || !ItemStack.isSameItem(oldStack, newStack);
	}

	@Override
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display, Consumer<Component> lines, TooltipFlag flag) {
		super.appendHoverText(stack, context, display, lines, flag);
		Gun type = Gun.of(stack);
		String damage = damage(stack) == (int) damage(stack) ? "" + (int) damage(stack) : "" + Math.round(damage(stack) * 10) / 10f;
		lines.accept(Component.literal("Damage: " + damage + (type.pellets * type.burst() > 1 ? " x" + type.pellets * type.burst() : "")));
		lines.accept(Component.literal("Ammo: " + ammo(stack) + " / " + capacity(stack)));
		for (int i = 0; Language.getInstance().has(getDescriptionId() + ".description_" + i); i++)
			lines.accept(Component.translatable(getDescriptionId() + ".description_" + i).withStyle(ChatFormatting.GRAY));
		for (Attachment attachment : Attachment.values())
			if (attachment.on(stack))
				lines.accept(Component.literal("+ ").append(new ItemStack(attachment.item()).getHoverName()));
		if (Skin.on(stack) != null)
			lines.accept(new ItemStack(Skin.on(stack).item()).getHoverName().copy().withStyle(ChatFormatting.GOLD));
	}
}
