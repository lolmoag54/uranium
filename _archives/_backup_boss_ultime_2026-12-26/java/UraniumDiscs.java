package net.mcreator.uranium;

import net.mcreator.uranium.entity.UrielEntity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * Disques des boss (2026-12-24, demande de Paul : « des disques trouvables avec les musiques des boss », laches par le boss quand il meurt).
 * Code personnalise verrouille. Un disque par joueur present. Les disques sont des elements MCreator ordinaires (Disc...), leurs musiques aussi
 * (onglet Ressources > Sons : disc_...). Le combat d'Uriel n'est pas touche : on ecoute seulement sa mort.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumDiscs {
    private UraniumDiscs() {}

    static String disc(Mob m) {
        if (m instanceof UrielEntity) return "disc_uriel";
        UraniumForge.Kind k = UraniumForge.of(m);
        return k == null ? null : "disc_" + k.id;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDeath(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof Mob m) || !(m.level() instanceof ServerLevel l) || !UraniumBosses.isBoss(m) || UraniumBosses.poise(m) < 0) return;
        String id = disc(m);
        Item item = id == null ? null : BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, id));
        if (item == null || item == Items.AIR) return;
        int n = 0;
        for (ServerPlayer p : l.players()) if (p.isAlive() && !p.isSpectator() && p.distanceToSqr(m) < 96 * 96) n++;
        Vec3 c = m.position().add(0, 1.6, 0);
        for (int i = 0; i < Math.max(1, n); i++) {
            ItemEntity d = new ItemEntity(l, c.x, c.y, c.z, new ItemStack(item));
            double a = i * 2.4 + 0.7;
            d.setDeltaMovement(Math.cos(a) * 0.16, 0.42, Math.sin(a) * 0.16);
            d.setGlowingTag(true);
            d.setUnlimitedLifetime();
            l.addFreshEntity(d);
        }
    }
}
