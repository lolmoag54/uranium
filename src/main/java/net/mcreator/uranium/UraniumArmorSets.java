package net.mcreator.uranium;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;

/**
 * Effets des armures completes (2026-12-26, demande de Paul : 3 a 4 fois la netherite). Code personnalise verrouille.
 * Le jeu plafonne l'armure a 30 et la robustesse a 20 : au-dela, ce sont ces effets qui separent les paliers. Les nombres sont dans tools/atelier/equilibrage.js.
 *   thorium : 4 coeurs d'absorption          uranium : + vitesse, radiation -40 par seconde
 *   radium  : 6 coeurs, vitesse, vision de nuit, radiation -80          polonium : 8 coeurs, vitesse, resistance, radiation -160
 * La combinaison isolee garde ses propres effets (procedures MCreator, piece par piece).
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumArmorSets {
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
    private static final String[] PART = {"_helmet", "_chestplate", "_leggings", "_boots"};
    /** L'absorption revient entiere apres ce delai (ticks) : elle ne doit pas se recharger en plein echange de coups. */
    static final int REFILL = 600;

    static boolean full(ServerPlayer p, String set) {
        for (int i = 0; i < 4; i++) if (!BuiltInRegistries.ITEM.getKey(p.getItemBySlot(SLOTS[i]).getItem()).equals(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, set + PART[i]))) return false;
        return true;
    }

    private static void give(ServerPlayer p, Holder<MobEffect> e, int ticks, int level) { p.addEffect(new MobEffectInstance(e, ticks, level, true, false, true)); }

    @SubscribeEvent
    public static void onTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 0) return;
        int tier = full(p, "polonium_armor") ? 4 : full(p, "radium_armor") ? 3 : full(p, "uranium_armor") ? 2 : full(p, "thorium_armor") ? 1 : 0;
        if (tier == 0) return;
        if (p.tickCount % REFILL == 0 || !p.hasEffect(MobEffects.ABSORPTION)) give(p, MobEffects.ABSORPTION, REFILL + 40, tier <= 2 ? 1 : tier - 1);
        if (tier >= 2) give(p, MobEffects.SPEED, 60, 0);
        if (tier >= 3) give(p, MobEffects.NIGHT_VISION, 260, 0);
        if (tier >= 4) give(p, MobEffects.RESISTANCE, 60, 0);
        double dose = p.getData(UraniumRadiation.DOSE), wash = tier < 2 ? 0 : 40 << (tier - 2);
        if (wash > 0 && dose > 0) p.setData(UraniumRadiation.DOSE, Math.max(0, dose - wash));
    }

    private UraniumArmorSets() {}
}
