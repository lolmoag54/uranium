package net.mcreator.uranium;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * Effets des enchantements du mod (2026-12-23). Element MCreator « Code personnalise » verrouille.
 *
 * Les enchantements eux-memes (nom, niveau max, rarete, objets) sont des elements MCreator, dossier « enchantements ».
 * Ce fichier les retrouve par leur nom de registre : ne pas renommer les elements.
 * Les effets lies a la radiation sont appeles par UraniumRadiation (une fois par seconde).
 * Pour equilibrer : modifier les reglages ci-dessous, rien d'autre.
 */
@EventBusSubscriber(modid = UraniumEnchantments.MODID)
public final class UraniumEnchantments {
    public static final String MODID = "uranium";

    // ----------------------------------------------------------------- reglages
    static final double LINING_PER_LEVEL = 0.05, LINING_MAX = 0.60; // par niveau et par piece
    static final double IODINE_PER_LEVEL = 2;                       // dose perdue en plus par seconde
    static final double CONTAMINATION_RATE = 0.5;                   // rad/s par piece maudite
    static final float CHAIN_DAMAGE = 4f;                           // par niveau
    static final double CHAIN_RADIUS = 2.5;                         // + 1 bloc par niveau
    static final int GAMMA_TICKS = 60;                              // par niveau

    private static final EquipmentSlot[] ARMOR = { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
    private static boolean busy; // evite qu'une onde de choc en declenche une autre

    private UraniumEnchantments() {}

    private static String path(Holder<Enchantment> h) {
        Identifier id = h.unwrapKey().map(k -> k.identifier()).orElse(null);
        return id != null && MODID.equals(id.getNamespace()) ? id.getPath() : null;
    }

    public static int level(ItemStack st, String name) {
        if (st == null || st.isEmpty()) return 0;
        for (var e : st.getEnchantments().entrySet()) if (name.equals(path(e.getKey()))) return e.getIntValue();
        return 0;
    }

    private static int armorSum(LivingEntity p, String name) {
        int n = 0;
        for (EquipmentSlot s : ARMOR) n += level(p.getItemBySlot(s), name);
        return n;
    }

    // ----------------------------------------------------------------- radiation (appele par UraniumRadiation)
    static double lining(LivingEntity p) { return Math.min(LINING_MAX, LINING_PER_LEVEL * armorSum(p, "lead_lining")); }

    static double contamination(LivingEntity p) { return CONTAMINATION_RATE * armorSum(p, "contamination"); }

    static double extraDecay(LivingEntity p) { return IODINE_PER_LEVEL * level(p.getItemBySlot(EquipmentSlot.CHEST), "iodine_weave"); }

    static boolean geigerSense(LivingEntity p) { return level(p.getItemBySlot(EquipmentSlot.HEAD), "geiger_sense") > 0; }

    static void stride(LivingEntity p) {
        int l = level(p.getItemBySlot(EquipmentSlot.FEET), "cherenkov_stride");
        if (l > 0) p.addEffect(new MobEffectInstance(MobEffects.SPEED, 50, l - 1, true, false, true));
    }

    // ----------------------------------------------------------------- armes
    @SubscribeEvent
    public static void onHit(LivingDamageEvent.Post e) {
        if (busy || e.getHealthDamage() <= 0 || !(e.getSource().getEntity() instanceof LivingEntity attacker)
                || e.getSource().getDirectEntity() != attacker || !(e.getEntity().level() instanceof ServerLevel level)) return;
        int l = level(attacker.getMainHandItem(), "gamma_edge");
        if (l <= 0) return;
        LivingEntity t = e.getEntity();
        t.addEffect(new MobEffectInstance(MobEffects.WITHER, GAMMA_TICKS * l, l >= 3 ? 1 : 0), attacker);
        t.addEffect(new MobEffectInstance(MobEffects.GLOWING, GAMMA_TICKS * l, 0), attacker);
        UraniumVfx.puffs(level, ParticleTypes.GLOW, t.getX(), t.getY(0.6), t.getZ(), 8, 0.3, 0.4, 0.3, 0.02);
    }

    @SubscribeEvent
    public static void onKill(LivingDeathEvent e) {
        if (busy || !(e.getSource().getEntity() instanceof LivingEntity killer) || e.getSource().getDirectEntity() != killer
                || killer == e.getEntity() || !(e.getEntity().level() instanceof ServerLevel level)) return;
        int l = level(killer.getMainHandItem(), "chain_reaction");
        if (l <= 0) return;
        LivingEntity dead = e.getEntity();
        busy = true;
        try {
            for (LivingEntity t : level.getEntitiesOfClass(LivingEntity.class, dead.getBoundingBox().inflate(CHAIN_RADIUS + l),
                    x -> x != dead && x != killer && x.isAlive() && x instanceof Enemy))
                t.hurtServer(level, level.damageSources().indirectMagic(killer, killer), CHAIN_DAMAGE * l);
        } finally {
            busy = false;
        }
        UraniumVfx.puffs(level, ParticleTypes.EXPLOSION, dead.getX(), dead.getY(0.5), dead.getZ(), 2 + l, 0.6, 0.3, 0.6, 0);
        UraniumVfx.puffs(level, ParticleTypes.ELECTRIC_SPARK, dead.getX(), dead.getY(0.5), dead.getZ(), 30, 1.2, 0.5, 1.2, 0.3);
        level.playSound(null, dead.getX(), dead.getY(), dead.getZ(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.5f, 1.5f);
    }

    // ----------------------------------------------------------------- outils
    @SubscribeEvent
    public static void onDrops(BlockDropsEvent e) {
        if (level(e.getTool(), "thermal_core") <= 0) return;
        ServerLevel level = e.getLevel();
        boolean any = false;
        for (ItemEntity drop : e.getDrops()) {
            ItemStack in = drop.getItem();
            SingleRecipeInput input = new SingleRecipeInput(in);
            var recipe = level.recipeAccess().getRecipeFor(RecipeType.SMELTING, input, level);
            if (recipe.isEmpty()) continue;
            ItemStack out = recipe.get().value().assemble(input).copy();
            if (out.isEmpty()) continue;
            out.setCount(Math.min(out.getMaxStackSize(), out.getCount() * in.getCount()));
            drop.setItem(out);
            any = true;
        }
        if (any) UraniumVfx.puffs(level, ParticleTypes.FLAME, e.getPos().getX() + 0.5, e.getPos().getY() + 0.5, e.getPos().getZ() + 0.5, 6, 0.3, 0.3, 0.3, 0.01);
    }

    // ----------------------------------------------------------------- description sur les livres enchantes
    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent e) {
        ItemEnchantments book = e.getItemStack().get(DataComponents.STORED_ENCHANTMENTS);
        if (book == null) return;
        for (var en : book.entrySet()) {
            String p = path(en.getKey());
            if (p != null) e.getToolTip().add(Component.translatable("enchantment.uranium." + p + ".desc").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
