package net.mcreator.uranium;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;

import static net.minecraft.world.effect.MobEffects.*;

/**
 * Ce que font les aliments du mod (2026-12-27, demande de Paul). Code personnalise verrouille.
 * Faim, saturation, reste et recettes sont dans les elements MCreator (tools/atelier/nourriture.js) ; ici, seulement l'effet, retrouve par nom d'objet.
 * Durees en secondes. dose : radiation ajoutee (la combinaison ne protege pas de ce qu'on avale) ; negatif : elle descend.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumFoods {
    private static final Map<String, Consumer<ServerPlayer>> EFFECTS = new HashMap<>();
    /** Yellowcake : chaque part mangee dans les 5 minutes qui suivent la precedente irradie deux fois plus. */
    static final int BINGE = 6000;

    static {
        on("raw_glowfin", p -> give(p, NIGHT_VISION, 15, 0));
        on("grilled_glowfin", p -> give(p, NIGHT_VISION, 120, 0));
        on("irradiated_fillet", p -> { dose(p, 60); give(p, NAUSEA, 8, 0); });
        on("seared_fillet", p -> { dose(p, 20); give(p, STRENGTH, 40, 0); });
        on("crawler_claw", p -> give(p, SLOWNESS, 10, 0));
        on("boiled_claw", p -> give(p, RESISTANCE, 45, 0));
        on("drifter_gel", p -> { give(p, SLOW_FALLING, 30, 0); give(p, BLINDNESS, 4, 0); });
        on("coolant_jelly", p -> { give(p, FIRE_RESISTANCE, 90, 0); dose(p, 25); });
        on("field_ration", p -> give(p, ABSORPTION, 60, 0));
        on("dented_can", p -> { if (p.getRandom().nextBoolean()) give(p, REGENERATION, 12, 1); else { give(p, POISON, 8, 0); give(p, HUNGER, 30, 0); } });
        on("glow_sprout_salad", p -> { give(p, SPEED, 90, 0); give(p, GLOWING, 45, 0); });
        on("mutant_skewer", p -> { switch (p.getRandom().nextInt(4)) { case 0 -> give(p, JUMP_BOOST, 60, 1); case 1 -> give(p, STRENGTH, 45, 1); case 2 -> give(p, LEVITATION, 4, 0); default -> give(p, WEAKNESS, 30, 0); } });
        on("wasteland_stew", p -> { give(p, REGENERATION, 12, 0); dose(p, 40); });
        on("yellowcake_slice", UraniumFoods::yellowcake);
        on("ash_bread", p -> { for (Holder<MobEffect> e : java.util.List.of(POISON, NAUSEA, HUNGER, WEAKNESS)) p.removeEffect(e); });
        on("iodine_candy", p -> dose(p, -60));
        on("bitter_tonic", p -> { dose(p, -120); later(p, 10, () -> { give(p, NAUSEA, 8, 0); give(p, WEAKNESS, 20, 0); }); });
        on("corium_chili", p -> { give(p, STRENGTH, 60, 1); if (!p.hasEffect(FIRE_RESISTANCE)) p.igniteForSeconds(3); });
        on("black_coffee", p -> { give(p, SPEED, 60, 1); give(p, HASTE, 60, 1); later(p, 60, () -> { give(p, SLOWNESS, 20, 0); give(p, MINING_FATIGUE, 20, 0); }); });
        on("silent_syrup", p -> { p.setData(UraniumRadiation.DOSE, 0.0); p.getPersistentData().putLong("uranium_iodine", p.level().getGameTime() + 3600); p.removeEffect(WITHER); }); // trois minutes sous iode (UraniumNuclear)
    }

    private UraniumFoods() {}

    private static void on(String id, Consumer<ServerPlayer> c) { EFFECTS.put(id, c); }
    private static void give(ServerPlayer p, Holder<MobEffect> e, int seconds, int level) { p.addEffect(new MobEffectInstance(e, seconds * 20, level)); }
    private static void dose(ServerPlayer p, double d) { if (!p.hasInfiniteMaterials()) p.setData(UraniumRadiation.DOSE, Mth.clamp(p.getData(UraniumRadiation.DOSE) + d, 0, UraniumRadiation.MAX_DOSE)); }

    /** Contrecoup. shortcut: il est oublie si le joueur quitte la partie avant ; a garder dans ses donnees si quelqu'un en abuse. */
    private static void later(ServerPlayer p, int seconds, Runnable r) { UraniumBosses.later(seconds * 20, () -> { if (p.isAlive() && !p.isRemoved()) r.run(); }); }

    private static void yellowcake(ServerPlayer p) {
        give(p, HASTE, 90, 1);
        var d = p.getPersistentData();
        long now = p.level().getGameTime();
        int n = now - d.getLongOr("uraniumCakeAt", -BINGE) < BINGE ? Math.min(3, d.getIntOr("uraniumCakes", 0) + 1) : 0;
        d.putLong("uraniumCakeAt", now);
        d.putInt("uraniumCakes", n);
        dose(p, 80 << n);
        if (n > 0) p.sendOverlayMessage(Component.literal("§eAnother slice so soon? Your teeth are glowing."));
    }

    @SubscribeEvent
    public static void eaten(LivingEntityUseItemEvent.Finish e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        Identifier id = BuiltInRegistries.ITEM.getKey(e.getItem().getItem());
        Consumer<ServerPlayer> c = UraniumBosses.MODID.equals(id.getNamespace()) ? EFFECTS.get(id.getPath()) : null;
        if (c != null) c.accept(p);
    }
}
