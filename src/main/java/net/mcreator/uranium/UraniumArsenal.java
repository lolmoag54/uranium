package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.mcreator.uranium.init.UraniumModTabs;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.ThrownItemRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.component.UseEffects;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import static net.mcreator.uranium.UraniumArsenal.Trait.*;

/**
 * Armes de melee et boucliers par metal (2026-12-27, demande de Paul). Code personnalise verrouille.
 *
 * Une arme = un type (TYPES) x un metal (METALS) ; un bouclier = une taille (GUARDS) x un metal. Ces trois listes sont LA source : tools/atelier/arsenal.js les lit pour
 * faire les textures, les modeles, les recettes, les noeuds de l'arbre et les textes. Apres un changement de liste : relancer le script. Apres un changement de nombre : rien.
 * Les objets ne sont pas des elements MCreator (il en faudrait 184) ; ils sont enregistres ici.
 *
 * Bareme : l'epee du meme metal vaut 1 (steel 9, uranium 27, plutonium 35). Une arme lente ne depasse pas 1,35 : elle reste sous les lames de boss.
 * Boucliers : clic droit pour parer, attaque en parant pour le coup de bouclier.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumArsenal {
    enum Trait {
        BACKSTAB("+50% damage from behind"), PARRY("Right click: parry, half the damage"), VERSATILE("+15% damage with the other hand empty"), TWO_HANDED("Two-handed: -40% damage if the other hand holds something"),
        SWEEP("Wide sweep"), PIERCE("Ignores 40% of armor"), SLAM("Slam: slows and pushes back"), BREAK("Disables shields for 5 s"), CHARGE("+30% damage while sprinting, +80% while riding"),
        BRACE("+40% damage to a target that runs at you or rides"), REAP("A kill gives back a heart"), THROW("Hold right click to throw, then pick it up"), COMBO("Each hit in a row: +8%, up to +40%"), KEEN("+25% damage to an unarmored target");
        final String text;
        Trait(String text) { this.text = text; }
    }

    /** damage : part de l'epee du metal ; speed : coups par seconde ; reach : blocs de portee en plus. */
    record Type(String id, String name, double damage, double speed, double reach, String text, Set<Trait> traits) { boolean has(Trait t) { return traits.contains(t); } }
    /** damage : epee ; wear : usure ; guard : degats du coup de bouclier. */
    record Metal(String id, String name, String ingot, int damage, int wear, int enchant, String text) {}
    record Guard(String id, String name, double angle, double factor, double wear, double bash, double slow, int rest, String text) {}

    static final Map<String, Type> TYPES = new LinkedHashMap<>();
    static final Map<String, Metal> METALS = new LinkedHashMap<>();
    static final Map<String, Guard> GUARDS = new LinkedHashMap<>();
    private static void t(String id, String name, double damage, double speed, double reach, String text, Trait... traits) { TYPES.put(id, new Type(id, name, damage, speed, reach, text, Set.of(traits))); }
    private static void m(String id, String name, String ingot, int damage, int wear, int enchant, String text) { METALS.put(id, new Metal(id, name, ingot, damage, wear, enchant, text)); }
    private static void g(String id, String name, double angle, double factor, double wear, double bash, double slow, int rest, String text) { GUARDS.put(id, new Guard(id, name, angle, factor, wear, bash, slow, rest, text)); }

    static {
        t("dagger", "Dagger", 0.60, 2.4, 0, "Short and quick.", BACKSTAB);
        t("parrying_dagger", "Parrying Dagger", 0.55, 2.3, 0, "For the off hand.", PARRY);
        t("longsword", "Longsword", 1.05, 1.5, 0.5, "One hand or two.", VERSATILE);
        t("greatsword", "Greatsword", 1.30, 1.1, 1.0, "Clears a room.", TWO_HANDED, SWEEP);
        t("katana", "Katana", 0.95, 1.8, 0.25, "Made for flesh, not for plate.", VERSATILE, KEEN);
        t("rapier", "Rapier", 0.75, 2.1, 0.5, "Finds the gap in the armor.", PIERCE);
        t("saber", "Saber", 0.95, 1.7, 0.25, "Best on the move.", CHARGE);
        t("battleaxe", "Battleaxe", 1.30, 1.0, 0.25, "Splits shields.", TWO_HANDED, BREAK);
        t("war_axe", "War Axe", 1.15, 1.2, 0, "An axe, for people.", BREAK);
        t("warhammer", "Warhammer", 1.35, 0.9, 0, "Armor does not help.", TWO_HANDED, SLAM, PIERCE);
        t("mace", "Flanged Mace", 1.10, 1.25, 0, "Dents everything.", PIERCE);
        t("halberd", "Halberd", 1.25, 1.0, 1.5, "Axe, hook and spike.", TWO_HANDED, BREAK);
        t("glaive", "Glaive", 1.15, 1.15, 1.25, "A blade on a pole.", TWO_HANDED, SWEEP);
        t("pike", "Pike", 1.00, 1.05, 2.5, "Keeps them away.", TWO_HANDED, BRACE);
        t("lance", "Lance", 1.00, 0.9, 2.0, "For riders.", CHARGE);
        t("quarterstaff", "Quarterstaff", 0.70, 1.9, 0.75, "Shod at both ends.", TWO_HANDED, PARRY, SWEEP);
        t("scythe", "Scythe", 1.15, 1.05, 0.75, "Harvests.", TWO_HANDED, SWEEP, REAP);
        t("javelin", "Javelin", 0.85, 1.2, 0.75, "Flies straight and far.", THROW);
        t("throwing_knife", "Throwing Knife", 0.45, 2.4, 0, "Carry a stack.", THROW);
        t("tomahawk", "Tomahawk", 0.80, 1.4, 0, "Spins, and splits shields.", THROW, BREAK);
        t("cestus", "Cestus", 0.45, 3.2, -0.5, "Fists of metal.", COMBO);

        m("steel", "Steel", "steel", 9, 1200, 14, "");
        m("lead", "Lead", "lingotdeplomb", 8, 900, 10, "Heavy: slows what it hits.");
        m("thorium", "Thorium", "thoriumingot", 24, 6100, 45, "Solid. Nothing more, nothing less.");
        m("uranium", "Uranium", "insulateduranium", 27, 6700, 50, "Irradiates: the target hits less hard.");
        m("radium", "Radium", "radiumingot", 29, 7400, 55, "The target glows, and glowing targets take 10% more.");
        m("bismuth", "Bismuth", "bismuthingot", 18, 1500, 90, "Brittle, but enchantments love it.");
        m("polonium", "Polonium", "poloniumingot", 32, 8100, 60, "Burns what it touches.");
        m("plutonium", "Plutonium", "plutoniumingot", 35, 8900, 65, "One hit in eight goes critical and hurts everything around.");

        g("shield", "Shield", 80, 0.90, 1.0, 0.35, 0, 30, "Stops 90% of the damage, over 80 degrees on each side.");
        g("tower_shield", "Tower Shield", 120, 1.00, 1.6, 0.50, 0.12, 45, "Stops everything, over 120 degrees on each side. Slow to carry.");
    }

    static final double OFF_HAND = 0.6, ONE_HAND = 1.15, KEEN_UP = 1.25, ARMOR_CUT = 0.4, THROWN = 0.9;
    static final int CRITICAL = 8, CHARGE_MAX = 30, FE_MAX = 400_000, FE_PER_POINT = 400;

    static final Map<String, Item> ITEMS = new LinkedHashMap<>();
    static EntityType<Thrown> THROWN_WEAPON;

    static String id(Metal m, String kind) { return m.id + "_" + kind; }
    static TagKey<Item> repair(Metal m) { return TagKey.create(Registries.ITEM, UraniumReactor.id("arsenal_" + m.id)); }

    // ================================================================== enregistrement
    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.ITEM, h -> {
            for (Metal m : METALS.values()) {
                for (Type t : TYPES.values()) add(h, id(m, t.id), p -> new Blade(t, m, p));
                for (Guard g : GUARDS.values()) add(h, id(m, g.id), p -> new Shield(g, m, p));
            }
        });
        e.register(Registries.ENTITY_TYPE, h -> h.register(UraniumReactor.id("thrown_weapon"), THROWN_WEAPON = EntityType.Builder.<Thrown>of(Thrown::new, MobCategory.MISC).noLootTable().sized(0.4f, 0.4f).eyeHeight(0.13f).clientTrackingRange(5).updateInterval(10).build(ResourceKey.create(Registries.ENTITY_TYPE, UraniumReactor.id("thrown_weapon")))));
        e.register(Registries.CREATIVE_MODE_TAB, h -> h.register(UraniumReactor.id("arsenal"), CreativeModeTab.builder().title(Component.translatable("item_group.uranium.arsenal")).icon(() -> new ItemStack(ITEMS.get("uranium_greatsword")))
                .withTabsBefore(UraniumModTabs.WEAPONSCREATIVETAB.getId()).displayItems((x, out) -> ITEMS.values().forEach(out::accept)).build()));
    }

    private static void add(RegisterEvent.RegisterHelper<Item> h, String id, java.util.function.Function<Item.Properties, Item> make) {
        Identifier key = UraniumReactor.id(id);
        Item i = make.apply(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, key)));
        ITEMS.put(id, i);
        h.register(key, i);
    }

    private static AttributeModifier plus(String n, double v, AttributeModifier.Operation op) { return new AttributeModifier(UraniumReactor.id("arsenal_" + n), v, op); }

    // ================================================================== armes
    static final class Blade extends Item {
        final Type type;
        final Metal metal;

        Blade(Type t, Metal m, Item.Properties p) {
            super(props(t, m, p));
            type = t;
            metal = m;
        }

        static double hit(Type t, Metal m) { return Math.round(t.damage * m.damage * 2) / 2.0; }

        private static Item.Properties props(Type t, Metal m, Item.Properties p) {
            ItemAttributeModifiers.Builder a = ItemAttributeModifiers.builder()
                    .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, hit(t, m) - 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, t.speed - 4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
            if (t.reach != 0) a.add(Attributes.ENTITY_INTERACTION_RANGE, plus("reach", t.reach, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
            if (t.has(SLAM)) a.add(Attributes.ATTACK_KNOCKBACK, plus("push", 1, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND);
            p.attributes(a.build()).component(DataComponents.WEAPON, new Weapon(1, t.has(BREAK) ? 5 : 0)).component(DataComponents.TOOL, new Tool(List.of(), 1, 2, false)).enchantable(m.enchant);
            // les couteaux s'empilent, donc ne s'usent pas ; tout le reste s'use et se repare avec son lingot
            if (t.id.equals("throwing_knife")) p.stacksTo(16); else p.durability(m.wear).repairable(repair(m));
            if (t.has(PARRY)) p.delayedComponent(DataComponents.BLOCKS_ATTACKS, c -> new BlocksAttacks(0, 1, List.of(new BlocksAttacks.DamageReduction(60, Optional.empty(), 0, 0.5f)), new BlocksAttacks.ItemDamageFunction(3, 1, 0.5f), Optional.of(c.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)), Optional.of(SoundEvents.SHIELD_BLOCK), Optional.of(SoundEvents.SHIELD_BREAK)));
            return p;
        }

        @Override public boolean canPerformAction(ItemInstance s, ItemAbility a) { return a == ItemAbilities.SWORD_SWEEP ? type.has(SWEEP) || type.has(VERSATILE) || type.has(CHARGE) : super.canPerformAction(s, a); }
        @Override public AABB getSweepHitBox(ItemStack s, Player p, Entity target) { double r = type.has(SWEEP) ? 1.75 : 1; return target.getBoundingBox().inflate(r, 0.25, r); }
        @Override public boolean supportsEnchantment(ItemStack s, Holder<Enchantment> e) { return like(s, e, type.has(BREAK) ? Items.DIAMOND_AXE : Items.DIAMOND_SWORD) && (s.isDamageableItem() || !like(s, e, Items.SHEARS)); }
        @Override public boolean isPrimaryItemFor(ItemStack s, Holder<Enchantment> e) { return supportsEnchantment(s, e) && new ItemStack(Items.DIAMOND_SWORD).isPrimaryItemFor(e); }

        @Override public ItemUseAnimation getUseAnimation(ItemStack s) { return type.has(THROW) ? ItemUseAnimation.TRIDENT : super.getUseAnimation(s); }
        @Override public int getUseDuration(ItemStack s, LivingEntity e) { return type.has(THROW) ? 72000 : super.getUseDuration(s, e); }

        @Override
        public InteractionResult use(Level l, Player p, InteractionHand hand) {
            if (!type.has(THROW)) return super.use(l, p, hand);
            if (p.getItemInHand(hand).nextDamageWillBreak()) return InteractionResult.FAIL;
            p.startUsingItem(hand);
            return InteractionResult.CONSUME;
        }

        @Override
        public boolean releaseUsing(ItemStack s, Level l, LivingEntity e, int left) {
            int held = getUseDuration(s, e) - left;
            if (!type.has(THROW) || !(e instanceof Player p) || held < 6) return false;
            if (!(l instanceof ServerLevel sl)) return true;
            if (s.isDamageableItem()) s.hurtWithoutBreaking(1, p);
            ItemStack one = s.consumeAndReturn(1, p);
            Thrown a = Projectile.spawnProjectileFromRotation(Thrown::new, sl, one, p, 0, (float) (type.id.equals("javelin") ? 2.6 : 2.0) * Math.min(1, 0.4f + held / 20f), type.id.equals("javelin") ? 0.4f : 1);
            if (p.hasInfiniteMaterials()) a.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            l.playSound(null, a, SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 0.9f, type.id.equals("javelin") ? 1 : 1.4f);
            return true;
        }

        @Override
        public void appendHoverText(ItemStack s, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) {
            super.appendHoverText(s, c, d, out, f);
            out.accept(Component.literal(type.text).withStyle(ChatFormatting.GRAY));
            for (Trait t : Trait.values()) if (type.has(t)) out.accept(Component.literal(" " + t.text).withStyle(ChatFormatting.BLUE));
            if (!metal.text.isEmpty()) out.accept(Component.literal(metal.text).withStyle(ChatFormatting.GOLD));
        }
    }

    /** Accepte ce qu'accepte un objet du jeu de base : pas d'etiquette a tenir a jour pour 184 objets. */
    private static boolean like(ItemStack s, Holder<Enchantment> e, Item model) { return s.is(Items.ENCHANTED_BOOK) || e.value().isSupportedItem(new ItemStack(model)); }

    // ------------------------------------------------------------------ calcul du coup
    private static final String COMBO_N = "uraniumCombo", COMBO_AT = "uraniumComboAt", STORED = "uraniumGuard";

    /** Metal de la lame qui a frappe, ou null : pour les effets (UraniumVfxWorld). */
    static String metal(net.minecraft.world.damagesource.DamageSource src) { Blade b = blade(src); return b == null ? null : b.metal.id; }
    /** Metal et geste de l'arme tenue : « swing », « stab » ou « smash » ; null si ce n'est pas une arme blanche du mod. */
    static String[] style(ItemStack s) {
        Blade b = blade(s);
        return b == null ? null : new String[]{b.metal.id, Set.of("dagger", "parrying_dagger", "rapier", "pike", "lance", "javelin", "throwing_knife").contains(b.type.id) ? "stab" : Set.of("warhammer", "mace", "cestus").contains(b.type.id) ? "smash" : "swing"};
    }

    private static Blade blade(ItemStack s) { return s.getItem() instanceof Blade b ? b : null; }

    /** Coup direct de l'arme tenue, ou arme lancee. */
    private static Blade blade(net.minecraft.world.damagesource.DamageSource src) {
        if (UraniumGuns.shooting()) return null; // arcs, balles et explosions ne sont pas des coups d'epee
        return src.getDirectEntity() instanceof Thrown t ? blade(t.getWeaponItem()) : src.isDirect() && src.getEntity() instanceof LivingEntity e ? blade(e.getMainHandItem()) : null;
    }

    static double bonus(Blade b, LivingEntity by, LivingEntity on, boolean thrown) {
        double k = 1;
        boolean free = by.getOffhandItem().isEmpty(), boss = UraniumBosses.isBoss(on);
        if (!thrown) {
            if (b.type.has(TWO_HANDED) && !free) k *= OFF_HAND;
            if (b.type.has(VERSATILE) && free) k *= ONE_HAND;
            Vec3 to = on.position().subtract(by.position()).multiply(1, 0, 1).normalize();
            if (b.type.has(BACKSTAB) && to.dot(Vec3.directionFromRotation(0, on.getYHeadRot())) > 0.4) k *= boss ? 1.2 : 1.5;
            if (b.type.has(CHARGE)) k *= by.isPassenger() ? 1.8 : by.isSprinting() ? 1.3 : 1;
            if (b.type.has(BRACE) && (on.isPassenger() || on.getKnownMovement().horizontalDistance() > 0.16 && on.getKnownMovement().multiply(1, 0, 1).normalize().dot(to) < -0.6)) k *= 1.4;
            if (b.type.has(COMBO) && by instanceof Player p) {
                long now = p.level().getGameTime();
                var d = p.getPersistentData();
                int n = now - d.getLongOr(COMBO_AT, -99) <= 25 ? Math.min(5, d.getIntOr(COMBO_N, 0) + 1) : 0;
                d.putInt(COMBO_N, n);
                d.putLong(COMBO_AT, now);
                k *= 1 + 0.08 * n;
            }
        }
        if (b.type.has(KEEN) && on.getArmorValue() == 0) k *= KEEN_UP;
        if (b.metal.id.equals("radium") && on.hasEffect(MobEffects.GLOWING)) k *= 1.1;
        return k;
    }

    @SubscribeEvent
    public static void onIncoming(LivingIncomingDamageEvent e) {
        Blade b = blade(e.getSource());
        if (b == null || !(e.getSource().getEntity() instanceof LivingEntity by) || by == e.getEntity()) return;
        e.setAmount(e.getAmount() * (float) bonus(b, by, e.getEntity(), e.getSource().getDirectEntity() instanceof Thrown));
        if (b.type.has(PIERCE)) e.addReductionModifier(DamageContainer.Reduction.ARMOR, (c, cut) -> cut * (float) (1 - ARMOR_CUT));
    }

    @SubscribeEvent
    public static void onHurt(LivingDamageEvent.Post e) {
        Blade b = blade(e.getSource());
        LivingEntity x = e.getEntity();
        if (b == null || e.getHealthDamage() <= 0 || !(x.level() instanceof ServerLevel l) || !(e.getSource().getEntity() instanceof LivingEntity by) || by == x) return;
        boolean boss = UraniumBosses.isBoss(x);
        if (b.type.has(SLAM) && !boss) {
            x.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 2), by);
            UraniumVfx.play(l, UraniumVfx.WHEELS, x.position().add(0, 0.2, 0), Vec3.ZERO, 1.5, UraniumBosses.floor(l, x.position()).getMapColor(l, x.blockPosition()).col);
            UraniumBosses.sound(l, x.position(), "item.mace.smash_ground", 0.7f, 1.1f);
        }
        switch (b.metal.id) {
            case "lead" -> { if (!boss) x.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 0), by); }
            case "uranium" -> x.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0), by);
            case "radium" -> x.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0), by);
            case "polonium" -> x.igniteForSeconds(3);
            case "plutonium" -> { if (by instanceof ServerPlayer p && l.getRandom().nextInt(CRITICAL) == 0) critical(l, p, x); }
            default -> { }
        }
    }

    private static void critical(ServerLevel l, ServerPlayer p, LivingEntity x) {
        Vec3 c = x.position().add(0, x.getBbHeight() * 0.5, 0);
        UraniumVfx.fx(l, "melee/plutonium/critical", c);
        UraniumBosses.fx(l, UraniumBosses.RING, x.position().add(0, 0.1, 0), 0.4, 3.2, 0.5, 8, UraniumVfx.PLUTONIUM);
        UraniumBosses.sound(l, c, "entity.generic.explode", 0.5f, 1.7f);
        for (LivingEntity y : l.getEntitiesOfClass(LivingEntity.class, x.getBoundingBox().inflate(3), y -> y != p && y.isAlive() && (y == x || y instanceof Enemy))) UraniumGuns.hit(l, p, y, 8);
    }

    @SubscribeEvent
    public static void onKill(LivingDeathEvent e) {
        Blade b = blade(e.getSource());
        if (b != null && b.type.has(REAP) && e.getSource().getEntity() instanceof ServerPlayer p && p != e.getEntity()) { p.heal(2); UraniumVfx.fx(p.level(), "melee/reap", p.position().add(0, 1, 0)); }
    }

    // ================================================================== armes de jet : un projectile qu'on ramasse
    public static final class Thrown extends AbstractArrow {
        private static final EntityDataAccessor<ItemStack> ITEM = SynchedEntityData.defineId(Thrown.class, EntityDataSerializers.ITEM_STACK);
        private boolean spent;

        Thrown(EntityType<? extends Thrown> t, Level l) { super(t, l); }
        Thrown(Level l, LivingEntity by, ItemStack s) { super(THROWN_WEAPON, by, l, s, null); entityData.set(ITEM, s.copyWithCount(1)); }

        @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(ITEM, ItemStack.EMPTY); }
        @Override public void onAddedToLevel() { super.onAddedToLevel(); if (!level().isClientSide()) entityData.set(ITEM, getPickupItemStackOrigin().copy()); } // apres un rechargement
        ItemStack item() { return entityData.get(ITEM); }
        boolean grounded() { return isInGround(); }

        @Override public void tick() { if (inGroundTime > 4) spent = true; super.tick(); }
        @Override protected EntityHitResult findHitEntity(Vec3 a, Vec3 b) { return spent ? null : super.findHitEntity(a, b); }
        @Override public ItemStack getWeaponItem() { return getPickupItemStackOrigin(); }
        @Override protected ItemStack getDefaultPickupItem() { return new ItemStack(Items.IRON_INGOT); }
        @Override protected SoundEvent getDefaultHitGroundSoundEvent() { return SoundEvents.TRIDENT_HIT_GROUND; }

        @Override
        protected void onHitEntity(EntityHitResult h) {
            spent = true;
            Blade b = blade(getWeaponItem());
            Entity by = getOwner(), on = h.getEntity();
            if (b != null && level() instanceof ServerLevel l) {
                var src = damageSources().trident(this, by == null ? this : by);
                float d = (float) (Blade.hit(b.type, b.metal) * THROWN * (b.type.id.equals("javelin") ? 1.25 : 1));
                if (on.hurtServer(l, src, net.minecraft.world.item.enchantment.EnchantmentHelper.modifyDamage(l, getWeaponItem(), on, src, d)) && on instanceof LivingEntity x) {
                    if (b.type.has(BREAK) && x.isBlocking() && x.getUseItem().get(DataComponents.BLOCKS_ATTACKS) instanceof BlocksAttacks g) g.disable(l, x, 3, x.getUseItem());
                    doKnockback(x, src);
                }
            }
            deflect(ProjectileDeflection.REVERSE, on, owner, false);
            setDeltaMovement(getDeltaMovement().multiply(0.02, 0.2, 0.02));
            playSound(SoundEvents.TRIDENT_HIT, 1, 1.2f);
        }
    }

    // ================================================================== boucliers
    /** ShieldItem : c'est a cette classe que le jeu reserve la pose « bouclier leve » en premiere personne. */
    static final class Shield extends ShieldItem {
        final Guard guard;
        final Metal metal;

        Shield(Guard g, Metal m, Item.Properties p) {
            super(props(g, m, p));
            guard = g;
            metal = m;
        }

        private static Item.Properties props(Guard g, Metal m, Item.Properties p) {
            p.durability((int) (m.wear * g.wear * 0.6)).repairable(repair(m)).enchantable(m.enchant).equippableUnswappable(EquipmentSlot.OFFHAND).component(DataComponents.BREAK_SOUND, SoundEvents.SHIELD_BREAK)
                    .component(DataComponents.USE_EFFECTS, new UseEffects(false, true, g.slow > 0 ? 0.25f : 0.45f))
                    .delayedComponent(DataComponents.BLOCKS_ATTACKS, c -> new BlocksAttacks(g.slow > 0 ? 0.35f : 0.2f, g.slow > 0 ? 0.6f : 1, List.of(new BlocksAttacks.DamageReduction((float) g.angle, Optional.empty(), 0, (float) g.factor)), new BlocksAttacks.ItemDamageFunction(3, 1, 1),
                            Optional.of(c.getOrThrow(DamageTypeTags.BYPASSES_SHIELD)), Optional.of(SoundEvents.SHIELD_BLOCK), Optional.of(SoundEvents.SHIELD_BREAK)));
            if (g.slow > 0) p.attributes(ItemAttributeModifiers.builder().add(Attributes.MOVEMENT_SPEED, plus("carry", -g.slow, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), EquipmentSlotGroup.HAND).add(Attributes.KNOCKBACK_RESISTANCE, plus("wall", 0.4, AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.HAND).build());
            return p;
        }

        double bash() { return Math.round(metal.damage * guard.bash * 2) / 2.0; }
        boolean powered() { return metal.id.equals("plutonium"); }
        static int energy(ItemStack s) { return s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getIntOr("fe", 0); }
        static void energy(ItemStack s, int v) { CustomData.update(DataComponents.CUSTOM_DATA, s, t -> t.putInt("fe", Mth.clamp(v, 0, FE_MAX))); }

        @Override public boolean supportsEnchantment(ItemStack s, Holder<Enchantment> e) { return like(s, e, Items.SHIELD); }
        @Override public boolean isPrimaryItemFor(ItemStack s, Holder<Enchantment> e) { return supportsEnchantment(s, e); }
        @Override public boolean shouldCauseReequipAnimation(ItemStack a, ItemStack b, boolean slot) { return slot || a.getItem() != b.getItem(); } // l'energie change : pas de secousse

        /** Bouclier en plutonium : accroupi, clic droit sur un bloc qui a de l'energie. */
        @Override
        public InteractionResult useOn(UseOnContext c) {
            if (!powered() || c.getPlayer() == null || !c.getPlayer().isSecondaryUseActive()) return super.useOn(c);
            if (!(c.getLevel() instanceof ServerLevel l)) return InteractionResult.SUCCESS;
            EnergyHandler h = UraniumGrid.energy(l, c.getClickedPos(), null);
            if (h == null) return InteractionResult.PASS;
            int got;
            try (Transaction tx = Transaction.openRoot()) { got = h.extract(FE_MAX - energy(c.getItemInHand()), tx); tx.commit(); }
            energy(c.getItemInHand(), energy(c.getItemInHand()) + got);
            if (c.getPlayer() instanceof ServerPlayer p) p.sendOverlayMessage(Component.literal("Shield: " + UraniumPower.amount(energy(c.getItemInHand())) + " / " + UraniumPower.amount(FE_MAX) + " FE").withStyle(ChatFormatting.GOLD));
            if (got > 0) UraniumVfx.play(l, UraniumVfx.CRACKLE, c.getClickedPos().above(), Vec3.ZERO, 1.4, UraniumVfx.PLUTONIUM);
            return InteractionResult.SUCCESS;
        }

        @Override
        public void appendHoverText(ItemStack s, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) {
            super.appendHoverText(s, c, d, out, f);
            out.accept(Component.literal(guard.text).withStyle(ChatFormatting.GRAY));
            out.accept(Component.literal(" Attack while blocking: bash for " + bash() + " damage").withStyle(ChatFormatting.BLUE));
            String t = switch (metal.id) {
                case "uranium" -> "Stores half of what it stops, and gives it back in the next bash.";
                case "radium" -> "Irradiates whoever hits it: weak and glowing.";
                case "polonium" -> "Burns whoever hits it.";
                case "plutonium" -> "Powered: " + UraniumPower.amount(energy(s)) + " / " + UraniumPower.amount(FE_MAX) + " FE. While charged it does not wear. Sneak + right click a battery to charge.";
                case "lead" -> "Bashes slow for 3 s.";
                case "bismuth" -> "Brittle, but enchantments love it.";
                default -> "";
            };
            if (!t.isEmpty()) out.accept(Component.literal(t).withStyle(ChatFormatting.GOLD));
        }
    }

    private static Shield shield(ItemStack s) { return s.getItem() instanceof Shield g ? g : null; }

    static float stored(LivingEntity p) { return p.getPersistentData().getFloatOr(STORED, 0); }

    @SubscribeEvent
    public static void onBlock(LivingShieldBlockEvent e) {
        if (!e.getBlocked() || !(e.getEntity().level() instanceof ServerLevel l)) return;
        LivingEntity p = e.getEntity();
        ItemStack s = p.getUseItem();
        Shield g = shield(s);
        int spikes = UraniumEnchantments.level(s, "spikes"), payback = UraniumEnchantments.level(s, "payback"), deflect = UraniumEnchantments.level(s, "deflect");
        if (g == null && spikes + payback + deflect == 0) return;
        float cut = e.getBlockedDamage();
        Entity by = e.getDamageSource().getEntity(), direct = e.getDamageSource().getDirectEntity();
        boolean near = by instanceof LivingEntity && by == direct;
        Vec3 at = p.getEyePosition().add(p.getLookAngle().scale(0.7)).add(0, -0.4, 0);
        UraniumVfx.fx(l, "melee/" + (g == null ? "steel" : g.metal.id) + "/block", at, p.getLookAngle(), Math.min(1.3, 0.6 + cut / 40), 0xFFFFFF);
        // reserve pour le prochain coup de bouclier : l'uranium d'office, Payback en plus
        boolean uranium = g != null && g.metal.id.equals("uranium");
        if (uranium || payback > 0) p.getPersistentData().putFloat(STORED, Math.min(CHARGE_MAX + 10 * payback, stored(p) + cut * 0.5f));
        if (near && by instanceof LivingEntity x) {
            if (spikes > 0) x.hurtServer(l, l.damageSources().thorns(p), 2 + 2 * spikes);
            if (g != null) switch (g.metal.id) {
                case "radium" -> { x.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0), p); x.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0), p); }
                case "polonium" -> x.igniteForSeconds(4);
                default -> { }
            }
        }
        if (g != null && g.powered()) {
            int cost = (int) (cut * FE_PER_POINT), have = Shield.energy(s);
            if (have >= cost && cost > 0) { Shield.energy(s, have - cost); e.setShieldDamage(0); }
        }
        if (deflect > 0 && direct instanceof Projectile q && l.getRandom().nextFloat() < 0.4f + 0.3f * deflect) UraniumBosses.later(1, () -> { // apres le rebond ordinaire
            if (q.isRemoved()) return;
            Vec3 v = by == null ? p.getLookAngle() : by.getEyePosition().subtract(q.position()).normalize();
            q.setOwner(p);
            q.setDeltaMovement(v.scale(1.8));
            q.hurtMarked = true;
            UraniumVfx.play(l, UraniumVfx.FLARE, q.position(), Vec3.ZERO, 0.8, 0xFFFFFF);
        });
    }

    /** Coup de bouclier : devant soi, sur trois blocs. Le bouclier baisse sa garde pendant le repos. */
    static boolean bash(ServerPlayer p) {
        ItemStack s = p.getUseItem();
        Shield g = shield(s);
        if (g == null || !p.isBlocking() || p.getCooldowns().isOnCooldown(s)) return false;
        ServerLevel l = p.level();
        Vec3 look = p.getLookAngle().multiply(1, 0, 1).normalize();
        float power = (float) g.bash() + stored(p);
        int fire = UraniumEnchantments.level(s, "firebrand");
        boolean wide = g.guard.slow > 0, hit = false;
        for (LivingEntity x : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(3, 1, 3), x -> x != p && x.isAlive() && !UraniumGuns.friend(p, x))) {
            Vec3 to = x.position().subtract(p.position()).multiply(1, 0, 1);
            if (to.length() > 3 + x.getBbWidth() / 2 || to.normalize().dot(look) < (wide ? 0.3 : 0.6) || !p.hasLineOfSight(x)) continue;
            if (!UraniumGuns.hit(l, p, x, power)) continue;
            hit = true;
            if (fire > 0) x.igniteForSeconds(3 * fire);
            if (UraniumBosses.isBoss(x)) continue;
            if (g.metal.id.equals("lead")) x.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1), p);
            x.knockback(wide ? 1.6 : 1.1, -look.x, -look.z);
            x.hurtMarked = true;
        }
        Vec3 at = p.position().add(0, 1, 0).add(look.scale(1.2));
        UraniumVfx.play(l, UraniumVfx.HULL, at, look, hit ? 1.2 : 0.5, fire > 0 ? UraniumVfx.FIRE : 0xE8EDF1);
        UraniumVfx.fx(l, "melee/" + g.metal.id + "/smash", p.position().add(look.scale(1.2)).add(0, 0.08, 0), look, hit ? 1.4 : 0.8, 0xFFFFFF);
        if (stored(p) > 4) UraniumBosses.fx(l, UraniumBosses.RING, p.position().add(0, 0.1, 0), 0.5, 3.4, 0.6, 8, UraniumVfx.URANIUM);
        UraniumBosses.sound(l, at, "item.shield.block", 1, 0.6f);
        if (hit) UraniumBosses.sound(l, at, "entity.iron_golem.attack", 1, 0.8f);
        p.getPersistentData().putFloat(STORED, 0);
        p.swing(p.getUsedItemHand(), true);
        s.hurtAndBreak(hit ? 2 : 1, p, p.getUsedItemHand().asEquipmentSlot());
        p.stopUsingItem();
        if (!s.isEmpty()) p.getCooldowns().addCooldown(s, g.guard.rest);
        return true;
    }

    public record Bash() implements CustomPacketPayload {
        public static final Type<Bash> TYPE = new Type<>(UraniumReactor.id("shield_bash"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Bash> CODEC = StreamCodec.unit(new Bash());
        @Override public Type<Bash> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) { e.registrar("arsenal1").playToServer(Bash.TYPE, Bash.CODEC, (p, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer sp) bash(sp); })); }

    private UraniumArsenal() {}

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        private static boolean held;

        /** Le jeu ignore l'attaque pendant qu'on pare : on la lit nous-memes. */
        @SubscribeEvent
        public static void tick(ClientTickEvent.Pre e) {
            Minecraft m = Minecraft.getInstance();
            boolean down = m.options.keyAttack.isDown();
            if (down && !held && m.screen == null && m.player != null && m.player.isUsingItem() && shield(m.player.getUseItem()) != null) ClientPacketDistributor.sendToServer(new Bash());
            held = down;
        }

        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers e) { e.registerEntityRenderer(THROWN_WEAPON, Draw::new); }

        static final class State extends ThrownItemRenderState { float yaw, pitch, spin; }

        /** L'image de l'arme, pointe vers l'avant ; couteaux et tomahawks tournent en vol. */
        static final class Draw extends EntityRenderer<Thrown, State> {
            private final ItemModelResolver models;
            Draw(EntityRendererProvider.Context c) { super(c); models = c.getItemModelResolver(); }
            @Override public State createRenderState() { return new State(); }

            @Override
            public void extractRenderState(Thrown t, State s, float part) {
                super.extractRenderState(t, s, part);
                models.updateForNonLiving(s.item, t.item(), ItemDisplayContext.FIXED, t);
                s.yaw = t.getYRot(part);
                s.pitch = t.getXRot(part);
                Blade b = blade(t.item());
                s.spin = t.grounded() || b == null || b.type.id.equals("javelin") ? 0 : -(t.tickCount + part) * 42;
            }

            @Override
            public void submit(State s, PoseStack p, SubmitNodeCollector out, CameraRenderState cam) {
                p.pushPose();
                p.mulPose(Axis.YP.rotationDegrees(s.yaw - 90));
                p.mulPose(Axis.ZP.rotationDegrees(s.pitch - 45 + s.spin));
                p.scale(1.1f, 1.1f, 1.1f);
                s.item.submit(p, out, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor);
                p.popPose();
                super.submit(s, p, out, cam);
            }
        }
    }

    static List<String> names() { return new ArrayList<>(ITEMS.keySet()); }
}
