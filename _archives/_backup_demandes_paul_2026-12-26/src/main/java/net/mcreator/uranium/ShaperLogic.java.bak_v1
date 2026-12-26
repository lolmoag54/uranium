package net.mcreator.uranium;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.extensions.ILevelExtension;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.chunk.LevelChunk;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * Faconneuse (Shaper) : logique verrouillee (element code) pour la grille 5x5,
 * les recettes de machines, la consommation de FE et la progression "shaping".
 * Le bloc, le block entity, le menu et l'ecran sont generes par MCreator.
 */
@EventBusSubscriber(modid = ShaperLogic.MODID)
public final class ShaperLogic {
    public static final String MODID = "uranium";

    private static final int GRID = 5;
    private static final int INPUTS = GRID * GRID;
    private static final int OUTPUT = INPUTS;
    private static final int MAX_PROGRESS = 100;
    private static final String SHAPER_PATH = "shaper";
    private static final String PROGRESS_PROPERTY = "shaping";

    private ShaperLogic() {}

    private record Recipe(Item[] inputs, int fePerTick, int progressPerTick, Item output, int count) {
        boolean matches(Container inv) {
            for (int i = 0; i < INPUTS; i++) {
                ItemStack stack = inv.getItem(i);
                Item required = inputs[i];
                if (required == null) {
                    if (!stack.isEmpty()) return false;
                } else if (stack.isEmpty() || stack.getItem() != required) {
                    return false;
                }
            }
            return true;
        }

        boolean outputFits(Container inv) {
            ItemStack current = inv.getItem(OUTPUT);
            if (current.isEmpty()) return true;
            if (!ItemStack.isSameItemSameComponents(current, new ItemStack(output))) return false;
            int limit = Math.min(inv.getMaxStackSize(), current.getMaxStackSize());
            return current.getCount() + count <= limit;
        }
    }

    private static volatile List<Recipe> RECIPES;

    private static List<Recipe> recipes() {
        List<Recipe> cached = RECIPES;
        if (cached != null) return cached;
        synchronized (ShaperLogic.class) {
            cached = RECIPES;
            if (cached == null) {
                List<Recipe> list = new ArrayList<>();
                buildRecipes(list);
                cached = List.copyOf(list);
                RECIPES = cached;
            }
        }
        return cached;
    }

    private static void buildRecipes(List<Recipe> list) {
        add(list, "uranium:cable", 6, 20, 5,
                "- minecraft:copper_ingot minecraft:copper_ingot minecraft:copper_ingot -", "minecraft:copper_ingot minecraft:redstone minecraft:copper_ingot minecraft:redstone minecraft:copper_ingot", "minecraft:copper_ingot minecraft:copper_ingot minecraft:redstone minecraft:copper_ingot minecraft:copper_ingot", "minecraft:copper_ingot minecraft:redstone minecraft:copper_ingot minecraft:redstone minecraft:copper_ingot", "- minecraft:copper_ingot minecraft:copper_ingot minecraft:copper_ingot -");
        add(list, "uranium:coolantpipe", 6, 20, 5,
                "- uranium:steel minecraft:copper_ingot uranium:steel -", "uranium:steel minecraft:iron_ingot uranium:steel minecraft:iron_ingot uranium:steel", "minecraft:copper_ingot uranium:steel minecraft:redstone uranium:steel minecraft:copper_ingot", "uranium:steel minecraft:iron_ingot uranium:steel minecraft:iron_ingot uranium:steel", "- uranium:steel minecraft:copper_ingot uranium:steel -");
        add(list, "uranium:storage_cable", 8, 32, 5,
                "- - uranium:lingotdeplomb - -", "- uranium:lingotdeplomb minecraft:copper_ingot uranium:lingotdeplomb -", "uranium:lingotdeplomb minecraft:copper_ingot minecraft:redstone minecraft:copper_ingot uranium:lingotdeplomb", "- uranium:lingotdeplomb minecraft:copper_ingot uranium:lingotdeplomb -", "- - uranium:lingotdeplomb - -");
        add(list, "uranium:grossebatterie", 1, 40, 2,
                "uranium:steel minecraft:copper_ingot uranium:lingotdeplomb minecraft:copper_ingot uranium:steel", "minecraft:copper_ingot uranium:steel uranium:lingotdeplomb uranium:steel minecraft:copper_ingot", "uranium:lingotdeplomb minecraft:copper_ingot minecraft:redstone_block minecraft:copper_ingot uranium:lingotdeplomb", "minecraft:copper_ingot uranium:steel uranium:lingotdeplomb uranium:steel minecraft:copper_ingot", "uranium:steel minecraft:copper_ingot uranium:lingotdeplomb minecraft:copper_ingot uranium:steel");
        add(list, "uranium:solarpanel", 1, 40, 2,
                "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel", "minecraft:copper_ingot minecraft:glass minecraft:glass minecraft:glass minecraft:copper_ingot", "uranium:steel minecraft:quartz minecraft:redstone minecraft:quartz uranium:steel", "minecraft:copper_ingot uranium:steel uranium:steel uranium:steel minecraft:copper_ingot", "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel");
        add(list, "uranium:windturbine", 1, 40, 2,
                "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel", "minecraft:copper_ingot - uranium:steel - minecraft:copper_ingot", "uranium:steel uranium:steel minecraft:copper_ingot uranium:steel uranium:steel", "minecraft:copper_ingot - uranium:thoriumingot - minecraft:copper_ingot", "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel");
        add(list, "uranium:waterpump", 1, 40, 2,
                "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel", "minecraft:copper_ingot minecraft:iron_ingot uranium:steel minecraft:iron_ingot minecraft:copper_ingot", "uranium:steel uranium:steel uranium:coolantpipe uranium:steel uranium:steel", "minecraft:copper_ingot minecraft:iron_ingot minecraft:redstone minecraft:iron_ingot minecraft:copper_ingot", "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel");
        add(list, "uranium:leadcraftingtable", 1, 40, 2,
                "uranium:lingotdeplomb uranium:steel uranium:lingotdeplomb uranium:steel uranium:lingotdeplomb", "uranium:steel uranium:lingotdeplomb uranium:steel uranium:lingotdeplomb uranium:steel", "uranium:lingotdeplomb uranium:steel minecraft:crafting_table uranium:steel uranium:lingotdeplomb", "uranium:steel uranium:lingotdeplomb uranium:steel uranium:lingotdeplomb uranium:steel", "uranium:lingotdeplomb uranium:steel uranium:lingotdeplomb uranium:steel uranium:lingotdeplomb");
        add(list, "uranium:crusher", 1, 64, 1,
                "uranium:steel uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete uranium:steel", "uranium:reinforcedconcrete uranium:steel minecraft:piston uranium:steel uranium:reinforcedconcrete", "uranium:steel uranium:thoriumingot minecraft:stonecutter uranium:thoriumingot uranium:steel", "uranium:reinforcedconcrete uranium:steel uranium:steel uranium:steel uranium:reinforcedconcrete", "uranium:steel uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete uranium:steel");
        add(list, "uranium:centrifuge", 1, 80, 1,
                "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel", "minecraft:copper_ingot uranium:steel minecraft:glass uranium:steel minecraft:copper_ingot", "uranium:steel uranium:thoriumingot minecraft:redstone uranium:thoriumingot uranium:steel", "minecraft:copper_ingot uranium:steel uranium:reinforcedconcrete uranium:steel minecraft:copper_ingot", "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel");
        add(list, "uranium:splitter", 1, 64, 1,
                "uranium:steel uranium:lingotdeplomb uranium:steel uranium:lingotdeplomb uranium:steel", "uranium:lingotdeplomb uranium:steel minecraft:glass uranium:steel uranium:lingotdeplomb", "uranium:steel uranium:thoriumingot minecraft:piston uranium:thoriumingot uranium:steel", "uranium:lingotdeplomb uranium:steel minecraft:cauldron uranium:steel uranium:lingotdeplomb", "uranium:steel uranium:lingotdeplomb uranium:steel uranium:lingotdeplomb uranium:steel");
        add(list, "uranium:closedindustrialprocessingunit", 1, 64, 1,
                "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel", "minecraft:copper_ingot uranium:steel uranium:prossesor uranium:steel minecraft:copper_ingot", "uranium:steel minecraft:glass minecraft:furnace minecraft:glass uranium:steel", "minecraft:copper_ingot uranium:steel uranium:steel uranium:steel minecraft:copper_ingot", "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel");
        add(list, "uranium:crystallizer", 1, 64, 1,
                "uranium:steel minecraft:glass uranium:lingotdeplomb minecraft:glass uranium:steel", "minecraft:glass minecraft:glass minecraft:glass minecraft:glass minecraft:glass", "uranium:lingotdeplomb uranium:steel minecraft:cauldron uranium:steel uranium:lingotdeplomb", "minecraft:glass uranium:steel minecraft:redstone uranium:steel minecraft:glass", "uranium:steel minecraft:glass uranium:lingotdeplomb minecraft:glass uranium:steel");
        add(list, "uranium:encapsulatingunit", 1, 80, 1,
                "uranium:steel uranium:lingotdeplomb uranium:steel uranium:lingotdeplomb uranium:steel", "uranium:lingotdeplomb uranium:steel minecraft:piston uranium:steel uranium:lingotdeplomb", "uranium:steel minecraft:glass uranium:prossesor minecraft:glass uranium:steel", "uranium:lingotdeplomb uranium:steel uranium:steel uranium:steel uranium:lingotdeplomb", "uranium:steel uranium:lingotdeplomb uranium:steel uranium:lingotdeplomb uranium:steel");
        add(list, "uranium:xr_fanalyser", 1, 80, 1,
                "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel", "minecraft:copper_ingot uranium:steel minecraft:glass uranium:steel minecraft:copper_ingot", "uranium:steel uranium:lingotdeplomb uranium:prossesor uranium:lingotdeplomb uranium:steel", "minecraft:copper_ingot uranium:steel minecraft:redstone uranium:steel minecraft:copper_ingot", "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel");
        add(list, "uranium:calcinationfurnace", 1, 80, 1,
                "uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete", "uranium:steel uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete uranium:steel", "uranium:reinforcedconcrete uranium:steel minecraft:blast_furnace uranium:steel uranium:reinforcedconcrete", "uranium:steel uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete uranium:steel", "uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete");
        add(list, "uranium:coolingpool", 1, 80, 1,
                "uranium:reinforcedconcrete minecraft:iron_ingot uranium:reinforcedconcrete minecraft:iron_ingot uranium:reinforcedconcrete", "minecraft:iron_ingot uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete minecraft:iron_ingot", "uranium:reinforcedconcrete uranium:reinforcedconcrete minecraft:water_bucket uranium:reinforcedconcrete uranium:reinforcedconcrete", "minecraft:iron_ingot uranium:reinforcedconcrete uranium:reinforcedconcrete uranium:reinforcedconcrete minecraft:iron_ingot", "uranium:reinforcedconcrete minecraft:iron_ingot uranium:reinforcedconcrete minecraft:iron_ingot uranium:reinforcedconcrete");
        add(list, "uranium:reprocessingplant", 1, 128, 1,
                "uranium:steel uranium:lingotdeplomb uranium:steel uranium:lingotdeplomb uranium:steel", "uranium:lingotdeplomb uranium:steel uranium:reinforcedconcrete uranium:steel uranium:lingotdeplomb", "uranium:steel uranium:zicronium uranium:centrifuge uranium:zicronium uranium:steel", "uranium:lingotdeplomb uranium:steel uranium:reinforcedconcrete uranium:steel uranium:lingotdeplomb", "uranium:steel uranium:lingotdeplomb uranium:steel uranium:lingotdeplomb uranium:steel");
        add(list, "uranium:reactor", 1, 128, 1,
                "uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete", "uranium:steel uranium:reinforcedconcrete uranium:lingotdeplomb uranium:reinforcedconcrete uranium:steel", "uranium:reinforcedconcrete uranium:lingotdeplomb uranium:zicronium uranium:lingotdeplomb uranium:reinforcedconcrete", "uranium:steel uranium:reinforcedconcrete uranium:coolantpipe uranium:reinforcedconcrete uranium:steel", "uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete");
        add(list, "uranium:thoriumgrinder", 1, 64, 1,
                "minecraft:iron_ingot uranium:steel minecraft:iron_ingot uranium:steel minecraft:iron_ingot", "uranium:steel minecraft:iron_ingot minecraft:piston minecraft:iron_ingot uranium:steel", "minecraft:iron_ingot minecraft:flint minecraft:stonecutter minecraft:flint minecraft:iron_ingot", "uranium:steel minecraft:iron_ingot minecraft:iron_ingot minecraft:iron_ingot uranium:steel", "minecraft:iron_ingot uranium:steel minecraft:iron_ingot uranium:steel minecraft:iron_ingot");
        add(list, "uranium:leachingvat", 1, 64, 1,
                "minecraft:iron_ingot uranium:lingotdeplomb minecraft:iron_ingot uranium:lingotdeplomb minecraft:iron_ingot", "uranium:lingotdeplomb minecraft:iron_ingot minecraft:glass minecraft:iron_ingot uranium:lingotdeplomb", "minecraft:iron_ingot minecraft:iron_ingot minecraft:cauldron minecraft:iron_ingot minecraft:iron_ingot", "uranium:lingotdeplomb minecraft:iron_ingot minecraft:copper_ingot minecraft:iron_ingot uranium:lingotdeplomb", "minecraft:iron_ingot uranium:lingotdeplomb minecraft:iron_ingot uranium:lingotdeplomb minecraft:iron_ingot");
        add(list, "uranium:precipitationdryer", 1, 64, 1,
                "minecraft:bricks minecraft:iron_ingot minecraft:bricks minecraft:iron_ingot minecraft:bricks", "minecraft:iron_ingot minecraft:iron_ingot minecraft:glass minecraft:iron_ingot minecraft:iron_ingot", "minecraft:bricks minecraft:glass minecraft:furnace minecraft:glass minecraft:bricks", "minecraft:iron_ingot minecraft:bricks minecraft:bricks minecraft:bricks minecraft:iron_ingot", "minecraft:bricks minecraft:iron_ingot minecraft:bricks minecraft:iron_ingot minecraft:bricks");
        add(list, "uranium:metallurgicalfurnace", 1, 80, 1,
                "minecraft:bricks uranium:steel minecraft:bricks uranium:steel minecraft:bricks", "uranium:steel minecraft:bricks minecraft:iron_ingot minecraft:bricks uranium:steel", "minecraft:bricks minecraft:bricks minecraft:blast_furnace minecraft:bricks minecraft:bricks", "uranium:steel minecraft:bricks minecraft:lava_bucket minecraft:bricks uranium:steel", "minecraft:bricks uranium:steel minecraft:bricks uranium:steel minecraft:bricks");
        add(list, "uranium:depositioncell", 1, 80, 1,
                "uranium:steel uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete uranium:steel", "uranium:reinforcedconcrete uranium:steel minecraft:copper_ingot uranium:steel uranium:reinforcedconcrete", "uranium:steel minecraft:glass uranium:prossesor minecraft:glass uranium:steel", "uranium:reinforcedconcrete uranium:steel minecraft:copper_ingot uranium:steel uranium:reinforcedconcrete", "uranium:steel uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete uranium:steel");
        add(list, "uranium:distillationcolumn", 1, 80, 1,
                "uranium:steel minecraft:glass uranium:steel minecraft:glass uranium:steel", "minecraft:glass uranium:steel uranium:coolantpipe uranium:steel minecraft:glass", "uranium:steel uranium:steel minecraft:cauldron uranium:steel uranium:steel", "minecraft:glass uranium:steel uranium:prossesor uranium:steel minecraft:glass", "uranium:steel minecraft:glass uranium:steel minecraft:glass uranium:steel");
        add(list, "uranium:hotwaterextractor", 1, 64, 1,
                "uranium:steel minecraft:iron_ingot uranium:steel minecraft:iron_ingot uranium:steel", "minecraft:iron_ingot uranium:steel minecraft:bucket uranium:steel minecraft:iron_ingot", "uranium:steel uranium:coolantpipe minecraft:furnace uranium:coolantpipe uranium:steel", "minecraft:iron_ingot uranium:steel uranium:prossesor uranium:steel minecraft:iron_ingot", "uranium:steel minecraft:iron_ingot uranium:steel minecraft:iron_ingot uranium:steel");
        add(list, "uranium:poloniumdissolver", 1, 80, 1,
                "uranium:steel uranium:lingotdeplomb uranium:steel uranium:lingotdeplomb uranium:steel", "uranium:lingotdeplomb uranium:steel minecraft:glass uranium:steel uranium:lingotdeplomb", "uranium:steel minecraft:glass minecraft:cauldron minecraft:glass uranium:steel", "uranium:lingotdeplomb uranium:steel uranium:prossesor uranium:steel uranium:lingotdeplomb", "uranium:steel uranium:lingotdeplomb uranium:steel uranium:lingotdeplomb uranium:steel");
        add(list, "uranium:polymerizationreactor", 1, 80, 1,
                "uranium:steel minecraft:iron_ingot uranium:steel minecraft:iron_ingot uranium:steel", "minecraft:iron_ingot uranium:steel minecraft:glass uranium:steel minecraft:iron_ingot", "uranium:steel uranium:coolantpipe minecraft:piston uranium:coolantpipe uranium:steel", "minecraft:iron_ingot uranium:steel uranium:prossesor uranium:steel minecraft:iron_ingot", "uranium:steel minecraft:iron_ingot uranium:steel minecraft:iron_ingot uranium:steel");
        add(list, "uranium:steamcracker", 1, 80, 1,
                "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel", "minecraft:copper_ingot uranium:steel uranium:coolantpipe uranium:steel minecraft:copper_ingot", "uranium:steel minecraft:bricks minecraft:blast_furnace minecraft:bricks uranium:steel", "minecraft:copper_ingot uranium:steel uranium:prossesor uranium:steel minecraft:copper_ingot", "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel");
        add(list, "uranium:sublimationfurnace", 1, 80, 1,
                "uranium:steel uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete uranium:steel", "uranium:reinforcedconcrete uranium:steel uranium:lingotdeplomb uranium:steel uranium:reinforcedconcrete", "uranium:steel uranium:lingotdeplomb minecraft:blast_furnace uranium:lingotdeplomb uranium:steel", "uranium:reinforcedconcrete uranium:steel uranium:prossesor uranium:steel uranium:reinforcedconcrete", "uranium:steel uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete uranium:steel");
        add(list, "uranium:irradiationchannel", 1, 80, 1,
                "uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete", "uranium:steel uranium:reinforcedconcrete uranium:lingotdeplomb uranium:reinforcedconcrete uranium:steel", "uranium:reinforcedconcrete uranium:lingotdeplomb uranium:zicronium uranium:lingotdeplomb uranium:reinforcedconcrete", "uranium:steel uranium:reinforcedconcrete uranium:lingotdeplomb uranium:reinforcedconcrete uranium:steel", "uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete uranium:steel uranium:reinforcedconcrete");
        add(list, "uranium:storage_controller", 1, 128, 1,
                "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel", "minecraft:copper_ingot uranium:steel uranium:prossesor uranium:steel minecraft:copper_ingot", "uranium:steel uranium:motherboard uranium:centralunit uranium:motherboard uranium:steel", "minecraft:copper_ingot uranium:steel uranium:prossesor uranium:steel minecraft:copper_ingot", "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel");
        add(list, "uranium:storage_drive", 1, 80, 1,
                "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel", "minecraft:copper_ingot uranium:steel uranium:dram uranium:steel minecraft:copper_ingot", "uranium:steel uranium:storage_cable uranium:motherboard uranium:storage_cable uranium:steel", "minecraft:copper_ingot uranium:steel uranium:dram uranium:steel minecraft:copper_ingot", "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel");
        add(list, "uranium:storage_terminal", 1, 80, 1,
                "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel", "minecraft:copper_ingot uranium:steel minecraft:glass_pane uranium:steel minecraft:copper_ingot", "uranium:steel uranium:prossesor uranium:random_acces_memory uranium:prossesor uranium:steel", "minecraft:copper_ingot uranium:steel uranium:storage_cable uranium:steel minecraft:copper_ingot", "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel");
        add(list, "uranium:wireless_access_point", 1, 80, 1,
                "uranium:steel minecraft:copper_ingot minecraft:ender_pearl minecraft:copper_ingot uranium:steel", "minecraft:copper_ingot uranium:steel uranium:prossesor uranium:steel minecraft:copper_ingot", "uranium:steel uranium:prossesor uranium:storage_cable uranium:prossesor uranium:steel", "minecraft:copper_ingot uranium:steel uranium:prossesor uranium:steel minecraft:copper_ingot", "uranium:steel minecraft:copper_ingot minecraft:ender_pearl minecraft:copper_ingot uranium:steel");
        add(list, "uranium:storage_bus", 1, 80, 1,
                "uranium:steel minecraft:copper_ingot uranium:prossesor minecraft:copper_ingot uranium:steel", "minecraft:copper_ingot uranium:steel minecraft:chest uranium:steel minecraft:copper_ingot", "uranium:prossesor minecraft:chest minecraft:piston minecraft:chest uranium:prossesor", "minecraft:copper_ingot uranium:steel minecraft:redstone uranium:steel minecraft:copper_ingot", "uranium:steel minecraft:copper_ingot uranium:prossesor minecraft:copper_ingot uranium:steel");
        add(list, "uranium:import_bus", 1, 80, 1,
                "uranium:steel minecraft:copper_ingot uranium:prossesor minecraft:copper_ingot uranium:steel", "minecraft:copper_ingot uranium:steel minecraft:hopper uranium:steel minecraft:copper_ingot", "uranium:prossesor minecraft:hopper minecraft:sticky_piston minecraft:hopper uranium:prossesor", "minecraft:copper_ingot uranium:steel minecraft:redstone uranium:steel minecraft:copper_ingot", "uranium:steel minecraft:copper_ingot uranium:prossesor minecraft:copper_ingot uranium:steel");
        add(list, "uranium:export_bus", 1, 80, 1,
                "uranium:steel minecraft:copper_ingot uranium:prossesor minecraft:copper_ingot uranium:steel", "minecraft:copper_ingot uranium:steel minecraft:hopper uranium:steel minecraft:copper_ingot", "uranium:prossesor minecraft:hopper minecraft:piston minecraft:hopper uranium:prossesor", "minecraft:copper_ingot uranium:steel minecraft:redstone uranium:steel minecraft:copper_ingot", "uranium:steel minecraft:copper_ingot uranium:prossesor minecraft:copper_ingot uranium:steel");
        add(list, "uranium:io_port", 1, 80, 1,
                "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel", "minecraft:copper_ingot uranium:steel minecraft:hopper uranium:steel minecraft:copper_ingot", "uranium:steel uranium:dram uranium:motherboard uranium:dram uranium:steel", "minecraft:copper_ingot uranium:steel minecraft:hopper uranium:steel minecraft:copper_ingot", "uranium:steel minecraft:copper_ingot uranium:steel minecraft:copper_ingot uranium:steel");
        add(list, "uranium:cell_workbench", 1, 64, 1,
                "uranium:steel minecraft:copper_ingot uranium:prossesor minecraft:copper_ingot uranium:steel", "minecraft:copper_ingot uranium:steel uranium:steel uranium:steel minecraft:copper_ingot", "uranium:prossesor uranium:steel minecraft:crafting_table uranium:steel uranium:prossesor", "minecraft:copper_ingot uranium:steel uranium:steel uranium:steel minecraft:copper_ingot", "uranium:steel minecraft:copper_ingot uranium:prossesor minecraft:copper_ingot uranium:steel");
        add(list, "uranium:teleporteur", 1, 128, 1,
                "uranium:steel uranium:dram uranium:steel uranium:dram uranium:steel", "uranium:dram uranium:steel minecraft:ender_pearl uranium:steel uranium:dram", "uranium:steel minecraft:ender_pearl uranium:centralunit minecraft:ender_pearl uranium:steel", "uranium:dram uranium:steel uranium:random_acces_memory uranium:steel uranium:dram", "uranium:steel uranium:dram uranium:steel uranium:dram uranium:steel");
    }

    private static void add(List<Recipe> list, String outputId, int count, int fePerTick, int progressPerTick, String... rows) {
        if (rows.length != GRID) throw new IllegalArgumentException("Shaper recipe needs 5 rows: " + outputId);
        Item[] inputs = new Item[INPUTS];
        int cell = 0;
        for (String row : rows) {
            String[] tokens = row.trim().split("\\s+");
            if (tokens.length != GRID) throw new IllegalArgumentException("Shaper recipe row needs 5 cells: " + outputId + " -> " + row);
            for (String token : tokens) {
                inputs[cell++] = "-".equals(token) ? null : item(token);
            }
        }
        list.add(new Recipe(inputs, fePerTick, progressPerTick, item(outputId), count));
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.getValue(Identifier.parse(id));
    }

    // ============================================================ suivi des blocs a ticquer

    record PendingChunk(Level level, ChunkPos pos) {}

    private static final Map<Level, Set<BlockPos>> TICKING = new WeakHashMap<>();
    // Les evenements de chunk peuvent venir d'un autre thread : scan au tick suivant.
    private static final Queue<PendingChunk> PENDING = new ConcurrentLinkedQueue<>();

    private static boolean isShaper(BlockState state) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return id != null && MODID.equals(id.getNamespace()) && SHAPER_PATH.equals(id.getPath());
    }

    private static void track(Level level, BlockPos pos) {
        TICKING.computeIfAbsent(level, k -> new HashSet<>()).add(pos.immutable());
    }

    @SubscribeEvent
    public static void chunkLoad(ChunkEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel level) {
            PENDING.add(new PendingChunk(level, event.getChunk().getPos()));
        }
    }

    @SubscribeEvent
    public static void neighborNotify(BlockEvent.NeighborNotifyEvent event) {
        if (event.getLevel() instanceof ServerLevel level && isShaper(event.getState())) {
            track(level, event.getPos());
        }
    }

    @SubscribeEvent
    public static void levelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        for (Iterator<PendingChunk> it = PENDING.iterator(); it.hasNext(); ) {
            PendingChunk pending = it.next();
            if (pending.level() != level) continue;
            it.remove();
            LevelChunk chunk = level.getChunkSource().getChunkNow(pending.pos().x(), pending.pos().z());
            if (chunk == null) continue;
            for (BlockEntity be : chunk.getBlockEntities().values()) {
                if (isShaper(be.getBlockState())) track(level, be.getBlockPos());
            }
        }
        Set<BlockPos> positions = TICKING.get(level);
        if (positions == null || positions.isEmpty()) return;
        for (BlockPos pos : new ArrayList<>(positions)) {
            if (!level.isLoaded(pos)) {
                positions.remove(pos);
                continue;
            }
            BlockState state = level.getBlockState(pos);
            if (!isShaper(state)) {
                positions.remove(pos);
                continue;
            }
            if (level.getBlockEntity(pos) == null) continue;
            tickShaper(level, pos, state);
        }
    }

    // ============================================================ logique de fabrication

    private static void tickShaper(ServerLevel level, BlockPos pos, BlockState state) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof Container inv)) return;
        int current = progress(state);
        Recipe recipe = findRecipe(inv);
        if (recipe == null || !recipe.outputFits(inv)) {
            if (current != 0) setProgress(level, pos, state, 0);
            return;
        }
        EnergyHandler energy = energyAt(level, pos);
        if (energy == null || energy.getAmountAsInt() < recipe.fePerTick()) {
            if (current != 0) setProgress(level, pos, state, 0);
            return;
        }
        try (Transaction tx = Transaction.openRoot()) {
            energy.extract(recipe.fePerTick(), tx);
            tx.commit();
        }
        int next = current + recipe.progressPerTick();
        if (next >= MAX_PROGRESS) {
            consume(inv, recipe);
            produce(inv, recipe);
            setProgress(level, pos, state, 0);
        } else {
            setProgress(level, pos, state, next);
        }
    }

    private static Recipe findRecipe(Container inv) {
        for (Recipe recipe : recipes()) {
            if (recipe.matches(inv)) return recipe;
        }
        return null;
    }

    private static EnergyHandler energyAt(LevelAccessor level, BlockPos pos) {
        if (level instanceof ILevelExtension ext) {
            if (ext.getCapability(Capabilities.Energy.BLOCK, pos, null) instanceof EnergyHandler handler) {
                return handler;
            }
        }
        return null;
    }

    private static void consume(Container inv, Recipe recipe) {
        for (int i = 0; i < INPUTS; i++) {
            if (recipe.inputs()[i] == null) continue;
            ItemStack stack = inv.getItem(i);
            stack.shrink(1);
            if (stack.isEmpty()) inv.setItem(i, ItemStack.EMPTY);
        }
        inv.setChanged();
    }

    private static void produce(Container inv, Recipe recipe) {
        ItemStack output = inv.getItem(OUTPUT);
        if (output.isEmpty()) {
            inv.setItem(OUTPUT, new ItemStack(recipe.output(), recipe.count()));
        } else {
            output.grow(recipe.count());
            inv.setItem(OUTPUT, output);
        }
        inv.setChanged();
    }

    private static IntegerProperty shaping(BlockState state) {
        for (var property : state.getProperties()) {
            if (property instanceof IntegerProperty integer && PROGRESS_PROPERTY.equals(property.getName())) {
                return integer;
            }
        }
        return null;
    }

    private static int progress(BlockState state) {
        IntegerProperty property = shaping(state);
        return property != null ? state.getValue(property) : 0;
    }

    private static void setProgress(ServerLevel level, BlockPos pos, BlockState state, int value) {
        IntegerProperty property = shaping(state);
        if (property == null || state.getValue(property) == value || !property.getPossibleValues().contains(value)) return;
        level.setBlock(pos, state.setValue(property, value), 3);
    }
}
