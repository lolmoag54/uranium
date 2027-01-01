package net.mcreator.uranium;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;

/**
 * Effets des armures completes (2026-12-26, demande de Paul : 3 a 4 fois la netherite). Code personnalise verrouille.
 * Le jeu plafonne l'armure a 30 et la robustesse a 20 : au-dela, ce sont ces effets qui separent les paliers. Les nombres sont dans tools/atelier/equilibrage.js.
 *   thorium : 4 coeurs d'absorption
 *   radium  : 6 coeurs, vitesse, vision de nuit, radiation -80          polonium : 8 coeurs, vitesse, resistance, radiation -160
 *   plutonium : 10 coeurs, vitesse, vision de nuit, resistance, radiation -320, et le « coeur critique » (onHurt) ; plastron seul : 2 coeurs
 * La combinaison isolee garde ses propres effets (procedures MCreator, piece par piece).
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumArmorSets {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String[] PART = {"_helmet", "_chestplate", "_leggings", "_boots"};
    /** L'absorption revient entiere apres ce delai (ticks) : elle ne doit pas se recharger en plein echange de coups. */
    static final int REFILL = 600;
    /** Heure du monde a partir de laquelle l'absorption, puis le coeur critique, peuvent revenir (donnees du joueur). */
    private static final String SHIELD_AT = "uraniumShieldAt", CORE_AT = "uraniumCoreAt";
    /** Coeur critique : degats, rayon, delai en ticks. Les boss n'en prennent que 60 % (UraniumGuns.hit). */
    static final float CORE_DAMAGE = 14;
    static final double CORE_RADIUS = 4.5;
    static final int CORE_COOLDOWN = 100, CORE_COLOR = 0xFF6A4D;

    static boolean full(ServerPlayer p, String set) {
        for (int i = 0; i < 4; i++) if (!wears(p, set, i)) return false;
        return true;
    }

    /** Une piece fissuree ne compte pas. */
    private static boolean wears(ServerPlayer p, String set, int i) { return UraniumCasting.quality(p.getItemBySlot(SLOTS[i])) != UraniumCasting.CRACKED && BuiltInRegistries.ITEM.getKey(p.getItemBySlot(SLOTS[i]).getItem()).equals(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, set + PART[i])); }

    private static void give(ServerPlayer p, Holder<MobEffect> e, int ticks, int level) { p.addEffect(new MobEffectInstance(e, ticks, level, true, false, true)); }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 0) return;
        int tier = full(p, "plutonium_armor") ? 5 : full(p, "polonium_armor") ? 4 : full(p, "radium_armor") ? 3 : full(p, "thorium_armor") ? 1 : 0;
        int shield = tier == 0 ? wears(p, "plutonium_armor", 1) ? 0 : -1 : tier <= 2 ? 1 : tier - 1;
        // L'effet disparait des que l'absorption est consommee : sans cette heure notee, elle reviendrait entiere a la seconde suivante.
        if (shield >= 0 && p.level().getGameTime() >= p.getPersistentData().getLongOr(SHIELD_AT, 0)) {
            give(p, MobEffects.ABSORPTION, REFILL + 40, shield);
            p.getPersistentData().putLong(SHIELD_AT, p.level().getGameTime() + REFILL);
        }
        if (tier == 0) return;
        if (tier >= 2) give(p, MobEffects.SPEED, 60, 0);
        if (tier >= 3) give(p, MobEffects.NIGHT_VISION, 260, 0);
        if (tier >= 4) give(p, MobEffects.RESISTANCE, 60, 0);
        double dose = p.getData(UraniumRadiation.DOSE), wash = tier < 2 ? 0 : 40 << (tier - 2);
        if (wash > 0 && dose > 0) p.setData(UraniumRadiation.DOSE, Math.max(0, dose - wash));
    }

    /** Coeur critique : un coup recu fait detoner l'armure en plutonium complete. Aucun bloc casse ; seuls l'agresseur et les monstres proches sont touches. */
    @SubscribeEvent
    public static void onHurt(LivingDamageEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !p.isAlive() || !(e.getSource().getEntity() instanceof LivingEntity foe) || foe == p || !full(p, "plutonium_armor")) return;
        ServerLevel l = p.level();
        if (l.getGameTime() < p.getPersistentData().getLongOr(CORE_AT, 0)) return;
        p.getPersistentData().putLong(CORE_AT, l.getGameTime() + CORE_COOLDOWN);
        Vec3 c = p.position().add(0, 1, 0);
        UraniumBosses.fx(l, UraniumBosses.RING, p.position().add(0, 0.1, 0), 0.4, CORE_RADIUS, 0.6, 9, CORE_COLOR);
        UraniumBosses.fx(l, UraniumBosses.SPHERE, c, 0.3, 1.8, 0, 7, CORE_COLOR);
        UraniumBosses.parts(l, UraniumBosses.dust(CORE_COLOR, 1.4f), c, 24, 0.9, 0.02);
        UraniumBosses.sound(l, c, "entity.generic.explode", 0.6f, 1.5f);
        for (LivingEntity x : l.getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(CORE_RADIUS), x -> x.isAlive() && x != p && (x == foe || x instanceof Enemy) && x.distanceToSqr(p) <= CORE_RADIUS * CORE_RADIUS)) {
            if (!UraniumGuns.hit(l, p, x, CORE_DAMAGE)) continue;
            x.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0), p); // la dose
            if (UraniumBosses.isBoss(x)) continue;
            Vec3 u = x.position().subtract(p.position()).multiply(1, 0, 1).normalize().scale(0.6);
            x.push(u.x, 0.25, u.z);
            x.hurtMarked = true;
        }
    }

    private UraniumArmorSets() {}
}
