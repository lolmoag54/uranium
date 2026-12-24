package net.mcreator.uranium.item;

import java.util.function.Consumer;

import net.mcreator.uranium.item.GunContent.Attachment;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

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
 * « gunLoad » (heure a laquelle le chargeur est insere, 0 = pas de rechargement).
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

	/** Demande du client : tirer, recharger, ou monter/retirer l'accessoire « kind - ATTACHMENT ». Tout est verifie cote serveur. */
	public record Action(int kind) implements CustomPacketPayload {
		public static final int FIRE = 0, RELOAD = 1, ATTACHMENT = 2;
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
				int attachment = message.kind() - Action.ATTACHMENT;
				if (message.kind() == Action.FIRE)
					fire(player, gun);
				else if (message.kind() == Action.RELOAD)
					reload(player, gun, false);
				else if (attachment >= 0 && attachment < Attachment.values().length)
					toggle(player, gun, Attachment.values()[attachment]);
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
		return Attachment.MAGAZINE.on(stack) ? EXTENDED_MAGAZINE : Gun.of(stack).magazine;
	}

	/** Degats d'un projectile. */
	public static int damage(ItemStack stack) {
		return Gun.of(stack).damage - (Attachment.SILENCER.on(stack) ? 1 : 0);
	}

	/** Distance a laquelle on entend un tir, en blocs. */
	public static int noise(ItemStack stack) {
		return Attachment.SILENCER.on(stack) ? 16 : 64;
	}

	/** Monte ou retire un accessoire. Renvoie le nombre de balles qui ne tiennent plus dans le chargeur. */
	private static int set(ItemStack gun, Attachment attachment, boolean on) {
		int extra = attachment == Attachment.MAGAZINE && !on ? Math.max(0, ammo(gun) - Gun.of(gun).magazine) : 0;
		CustomData.update(DataComponents.CUSTOM_DATA, gun, tag -> {
			if (on)
				tag.putBoolean(attachment.key, true);
			else
				tag.remove(attachment.key);
			if (extra > 0)
				tag.putInt("gunAmmo", Gun.of(gun).magazine);
		});
		return extra;
	}

	/** Depuis le menu : l'accessoire vient de l'inventaire et y retourne. En creatif, rien n'est consomme ni rendu. */
	private static void toggle(ServerPlayer player, ItemStack gun, Attachment attachment) {
		if (isReloading(gun, player.level()) || !Gun.of(gun).fits(attachment))
			return;
		boolean on = !attachment.on(gun), free = player.hasInfiniteMaterials();
		if (on && !free) {
			int slot = 0;
			while (slot < player.getInventory().getContainerSize() && !player.getInventory().getItem(slot).is(attachment.item()))
				slot++;
			if (slot == player.getInventory().getContainerSize())
				return;
			player.getInventory().getItem(slot).shrink(1);
		}
		int extra = set(gun, attachment, on);
		if (!on && !free) {
			player.getInventory().placeItemBackInInventory(new ItemStack(attachment.item()));
			if (extra > 0)
				player.getInventory().placeItemBackInInventory(new ItemStack(Gun.of(gun).ammo(), extra));
		}
		sound(player.level(), player, GunContent.ATTACH, 0.7f, on ? 1 : 0.85f);
	}

	/** Vrai tant que l'animation de rechargement n'est pas finie. */
	public static boolean isReloading(ItemStack stack, Level level) {
		CompoundTag tag = data(stack);
		int anim = tag.getIntOr("gunAnim", 0);
		long elapsed = level.getGameTime() - tag.getLongOr("gunStart", 0);
		return anim == RELOAD && elapsed < Gun.of(stack).reloadTicks || anim == RELOAD_EMPTY && elapsed < Gun.of(stack).reloadEmptyTicks;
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
		if (!canFire(stack, level) || tag.getIntOr("gunAnim", 0) == FIRE && level.getGameTime() - tag.getLongOr("gunStart", 0) < gun.cooldown)
			return;
		int ammo = ammo(stack);
		if (ammo <= 0) {
			sound(level, player, GunContent.EMPTY, 0.6f, 1);
			return;
		}
		play(stack, level, FIRE, ammo - 1, 0);
		boolean silenced = Attachment.SILENCER.on(stack);
		// Au-dela de 1, le volume augmente la portee du son : 4 = 64 blocs, contre 16 avec le silencieux.
		sound(level, player, silenced ? GunContent.FIRE_SILENCED : gun.fire, silenced ? 0.6f : 4, 0.96f + player.getRandom().nextFloat() * 0.08f);

		double spread = !player.isUsingItem() ? gun.spreadHip : Attachment.SIGHT.on(stack) ? gun.spreadSight : gun.spreadAim;
		for (int i = 0; i < gun.pellets; i++)
			shoot(level, player, spread, gun.range, damage(stack));
	}

	private static void shoot(ServerLevel level, ServerPlayer player, double spread, double range, int damage) {
		Vec3 from = player.getEyePosition();
		Vec3 look = player.getLookAngle().add(player.getRandom().nextGaussian() * spread / 2, player.getRandom().nextGaussian() * spread / 2, player.getRandom().nextGaussian() * spread / 2).normalize();
		Vec3 to = from.add(look.scale(range));
		BlockHitResult block = level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
		if (block.getType() != HitResult.Type.MISS)
			to = block.getLocation();
		EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, player, from, to, player.getBoundingBox().expandTowards(to.subtract(from)).inflate(1), e -> !e.isSpectator() && e.isPickable() && !player.isPassengerOfSameVehicle(e), 0.1f);
		if (hit != null) {
			Entity target = hit.getEntity();
			// Sinon les balles rapprochees sont annulees par la demi-seconde d'invulnerabilite.
			target.invulnerableTime = 0;
			target.hurtServer(level, level.damageSources().playerAttack(player), damage);
			Vec3 p = hit.getLocation();
			level.sendParticles(ParticleTypes.CRIT, p.x, p.y, p.z, 6, 0.1, 0.1, 0.1, 0.1);
		} else if (block.getType() != HitResult.Type.MISS) {
			level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(block.getBlockPos())), to.x, to.y, to.z, 8, 0.05, 0.05, 0.05, 0.05);
		}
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
		play(stack, level, (gun.shells ? !chained : ammo == 0) ? RELOAD_EMPTY : RELOAD, ammo, level.getGameTime() + gun.loadAt);
		// Le son dure tout le rechargement, cale sur l'animation.
		sound(level, player, ammo == 0 ? gun.reloadEmpty : gun.reload, 0.8f, 1);
	}

	/** Fin du rechargement, ou annulation si le joueur change d'objet avant l'insertion du chargeur. */
	@Override
	public void inventoryTick(ItemStack stack, ServerLevel level, Entity owner, EquipmentSlot slot) {
		long loadAt = data(stack).getLongOr("gunLoad", 0);
		if (loadAt == 0 || !(owner instanceof Player player))
			return;
		int ammo = ammo(stack);
		if (slot != EquipmentSlot.MAINHAND) {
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
			if (attachment == null || attachment.on(gun) || !Gun.of(gun).fits(attachment))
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
		lines.accept(Component.literal("Ammo: " + ammo(stack) + " / " + capacity(stack)));
		for (Attachment attachment : Attachment.values())
			if (attachment.on(stack))
				lines.accept(Component.literal("+ ").append(new ItemStack(attachment.item()).getHoverName()));
	}
}
