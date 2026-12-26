package net.mcreator.uranium;

import java.util.Set;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkDataEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * Nuit permanente dans les dimensions des boss.
 *
 * Elles ont leur propre horloge (data/uranium/world_clock/boss_night.json), arretee ici a 19000, peu apres minuit. Surtout pas de
 * « has_fixed_time » : les packs de shaders y voient alors l'heure 0, donc le plein jour. L'angle du soleil et de la lune est dans dimension_type.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public class UraniumNight {
    public static final long HOUR = 19000;
    private static final Set<Identifier> DIMENSIONS = Set.of(id("boss_arena"), id("ground_zero"), id("empyrean"), id("first_second"));

    private static Identifier id(String s) { return Identifier.fromNamespaceAndPath(UraniumBosses.MODID, s); }

    public static boolean here(Level level) { return DIMENSIONS.contains(level.dimension().identifier()); }

    @SubscribeEvent
    public static void onStarted(ServerStartedEvent e) {
        var server = e.getServer();
        server.registryAccess().lookupOrThrow(Registries.WORLD_CLOCK).get(ResourceKey.create(Registries.WORLD_CLOCK, id("boss_night"))).ifPresent(clock -> {
            server.clockManager().setTotalTicks(clock, HOUR);
            server.clockManager().setPaused(clock, true);
        });
    }

    /** Ces dimensions n'avaient pas de lumiere du ciel : celle des mondes deja commences est recalculee au chargement. */
    @SubscribeEvent
    public static void onChunk(ChunkDataEvent.Load e) {
        if (e.getLevel() instanceof Level level && here(level) && e.getData().sectionData().stream().noneMatch(s -> s.skyLight() != null)) e.getChunk().setLightCorrect(false);
    }
}
