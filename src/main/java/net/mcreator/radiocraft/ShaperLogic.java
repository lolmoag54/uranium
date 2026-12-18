package net.mcreator.radiocraft;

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
    public static final String MODID = "radiocraft";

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
        add(list, "radiocraft:cable", 6, 20, 5,
                "- minecraft:copper_ingot minecraft:copper_ingot minecraft:copper_ingot -", "minecraft:copper_ingot minecraft:redstone minecraft:copper_ingot minecraft:redstone minecraft:copper_ingot", "minecraft:copper_ingot minecraft:copper_ingot minecraft:redstone minecraft:copper_ingot minecraft:copper_ingot", "minecraft:copper_ingot minecraft:redstone minecraft:copper_ingot minecraft:redstone minecraft:copper_ingot", "- minecraft:copper_ingot minecraft:copper_ingot minecraft:copper_ingot -");
        add(list, "radiocraft:coolantpipe", 6, 20, 5,
                "- radiocraft:steel minecraft:copper_ingot radiocraft:steel -", "radiocraft:steel minecraft:iron_ingot radiocraft:steel minecraft:iron_ingot radiocraft:steel", "minecraft:copper_ingot radiocraft:steel minecraft:redstone radiocraft:steel minecraft:copper_ingot", "radiocraft:steel minecraft:iron_ingot radiocraft:steel minecraft:iron_ingot radiocraft:steel", "- radiocraft:steel minecraft:copper_ingot radiocraft:steel -");
        add(list, "radiocraft:storage_cable", 8, 32, 5,
                "- - radiocraft:lingotdeplomb - -", "- radiocraft:lingotdeplomb minecraft:copper_ingot radiocraft:lingotdeplomb -", "radiocraft:lingotdeplomb minecraft:copper_ingot minecraft:redstone minecraft:copper_ingot radiocraft:lingotdeplomb", "- radiocraft:lingotdeplomb minecraft:copper_ingot radiocraft:lingotdeplomb -", "- - radiocraft:lingotdeplomb - -");
        add(list, "radiocraft:grossebatterie", 1, 40, 2,
                "radiocraft:steel minecraft:copper_ingot radiocraft:lingotdeplomb minecraft:copper_ingot radiocraft:steel", "minecraft:copper_ingot radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel minecraft:copper_ingot", "radiocraft:lingotdeplomb minecraft:copper_ingot minecraft:redstone_block minecraft:copper_ingot radiocraft:lingotdeplomb", "minecraft:copper_ingot radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel minecraft:copper_ingot", "radiocraft:steel minecraft:copper_ingot radiocraft:lingotdeplomb minecraft:copper_ingot radiocraft:steel");
        add(list, "radiocraft:solarpanel", 1, 40, 2,
                "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel", "minecraft:copper_ingot minecraft:glass minecraft:glass minecraft:glass minecraft:copper_ingot", "radiocraft:steel minecraft:quartz minecraft:redstone minecraft:quartz radiocraft:steel", "minecraft:copper_ingot radiocraft:steel radiocraft:steel radiocraft:steel minecraft:copper_ingot", "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel");
        add(list, "radiocraft:windturbine", 1, 40, 2,
                "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel", "minecraft:copper_ingot - radiocraft:steel - minecraft:copper_ingot", "radiocraft:steel radiocraft:steel minecraft:copper_ingot radiocraft:steel radiocraft:steel", "minecraft:copper_ingot - radiocraft:thoriumingot - minecraft:copper_ingot", "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel");
        add(list, "radiocraft:waterpump", 1, 40, 2,
                "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel", "minecraft:copper_ingot minecraft:iron_ingot radiocraft:steel minecraft:iron_ingot minecraft:copper_ingot", "radiocraft:steel radiocraft:steel radiocraft:coolantpipe radiocraft:steel radiocraft:steel", "minecraft:copper_ingot minecraft:iron_ingot minecraft:redstone minecraft:iron_ingot minecraft:copper_ingot", "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel");
        add(list, "radiocraft:leadcraftingtable", 1, 40, 2,
                "radiocraft:lingotdeplomb radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel radiocraft:lingotdeplomb", "radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel", "radiocraft:lingotdeplomb radiocraft:steel minecraft:crafting_table radiocraft:steel radiocraft:lingotdeplomb", "radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel", "radiocraft:lingotdeplomb radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel radiocraft:lingotdeplomb");
        add(list, "radiocraft:crusher", 1, 64, 1,
                "radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel", "radiocraft:reinforcedconcrete radiocraft:steel minecraft:piston radiocraft:steel radiocraft:reinforcedconcrete", "radiocraft:steel radiocraft:thoriumingot minecraft:stonecutter radiocraft:thoriumingot radiocraft:steel", "radiocraft:reinforcedconcrete radiocraft:steel radiocraft:steel radiocraft:steel radiocraft:reinforcedconcrete", "radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel");
        add(list, "radiocraft:centrifuge", 1, 80, 1,
                "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel", "minecraft:copper_ingot radiocraft:steel minecraft:glass radiocraft:steel minecraft:copper_ingot", "radiocraft:steel radiocraft:thoriumingot minecraft:redstone radiocraft:thoriumingot radiocraft:steel", "minecraft:copper_ingot radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel minecraft:copper_ingot", "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel");
        add(list, "radiocraft:splitter", 1, 64, 1,
                "radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel", "radiocraft:lingotdeplomb radiocraft:steel minecraft:glass radiocraft:steel radiocraft:lingotdeplomb", "radiocraft:steel radiocraft:thoriumingot minecraft:piston radiocraft:thoriumingot radiocraft:steel", "radiocraft:lingotdeplomb radiocraft:steel minecraft:cauldron radiocraft:steel radiocraft:lingotdeplomb", "radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel");
        add(list, "radiocraft:closedindustrialprocessingunit", 1, 64, 1,
                "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel", "minecraft:copper_ingot radiocraft:steel radiocraft:prossesor radiocraft:steel minecraft:copper_ingot", "radiocraft:steel minecraft:glass minecraft:furnace minecraft:glass radiocraft:steel", "minecraft:copper_ingot radiocraft:steel radiocraft:steel radiocraft:steel minecraft:copper_ingot", "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel");
        add(list, "radiocraft:crystallizer", 1, 64, 1,
                "radiocraft:steel minecraft:glass radiocraft:lingotdeplomb minecraft:glass radiocraft:steel", "minecraft:glass minecraft:glass minecraft:glass minecraft:glass minecraft:glass", "radiocraft:lingotdeplomb radiocraft:steel minecraft:cauldron radiocraft:steel radiocraft:lingotdeplomb", "minecraft:glass radiocraft:steel minecraft:redstone radiocraft:steel minecraft:glass", "radiocraft:steel minecraft:glass radiocraft:lingotdeplomb minecraft:glass radiocraft:steel");
        add(list, "radiocraft:encapsulatingunit", 1, 80, 1,
                "radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel", "radiocraft:lingotdeplomb radiocraft:steel minecraft:piston radiocraft:steel radiocraft:lingotdeplomb", "radiocraft:steel minecraft:glass radiocraft:prossesor minecraft:glass radiocraft:steel", "radiocraft:lingotdeplomb radiocraft:steel radiocraft:steel radiocraft:steel radiocraft:lingotdeplomb", "radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel");
        add(list, "radiocraft:xr_fanalyser", 1, 80, 1,
                "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel", "minecraft:copper_ingot radiocraft:steel minecraft:glass radiocraft:steel minecraft:copper_ingot", "radiocraft:steel radiocraft:lingotdeplomb radiocraft:prossesor radiocraft:lingotdeplomb radiocraft:steel", "minecraft:copper_ingot radiocraft:steel minecraft:redstone radiocraft:steel minecraft:copper_ingot", "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel");
        add(list, "radiocraft:calcinationfurnace", 1, 80, 1,
                "radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete", "radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel", "radiocraft:reinforcedconcrete radiocraft:steel minecraft:blast_furnace radiocraft:steel radiocraft:reinforcedconcrete", "radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel", "radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete");
        add(list, "radiocraft:coolingpool", 1, 80, 1,
                "radiocraft:reinforcedconcrete minecraft:iron_ingot radiocraft:reinforcedconcrete minecraft:iron_ingot radiocraft:reinforcedconcrete", "minecraft:iron_ingot radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete minecraft:iron_ingot", "radiocraft:reinforcedconcrete radiocraft:reinforcedconcrete minecraft:water_bucket radiocraft:reinforcedconcrete radiocraft:reinforcedconcrete", "minecraft:iron_ingot radiocraft:reinforcedconcrete radiocraft:reinforcedconcrete radiocraft:reinforcedconcrete minecraft:iron_ingot", "radiocraft:reinforcedconcrete minecraft:iron_ingot radiocraft:reinforcedconcrete minecraft:iron_ingot radiocraft:reinforcedconcrete");
        add(list, "radiocraft:reprocessingplant", 1, 128, 1,
                "radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel", "radiocraft:lingotdeplomb radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel radiocraft:lingotdeplomb", "radiocraft:steel radiocraft:zicronium radiocraft:centrifuge radiocraft:zicronium radiocraft:steel", "radiocraft:lingotdeplomb radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel radiocraft:lingotdeplomb", "radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel");
        add(list, "radiocraft:reactor", 1, 128, 1,
                "radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete", "radiocraft:steel radiocraft:reinforcedconcrete radiocraft:lingotdeplomb radiocraft:reinforcedconcrete radiocraft:steel", "radiocraft:reinforcedconcrete radiocraft:lingotdeplomb radiocraft:zicronium radiocraft:lingotdeplomb radiocraft:reinforcedconcrete", "radiocraft:steel radiocraft:reinforcedconcrete radiocraft:coolantpipe radiocraft:reinforcedconcrete radiocraft:steel", "radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete");
        add(list, "radiocraft:thoriumgrinder", 1, 64, 1,
                "minecraft:iron_ingot radiocraft:steel minecraft:iron_ingot radiocraft:steel minecraft:iron_ingot", "radiocraft:steel minecraft:iron_ingot minecraft:piston minecraft:iron_ingot radiocraft:steel", "minecraft:iron_ingot minecraft:flint minecraft:stonecutter minecraft:flint minecraft:iron_ingot", "radiocraft:steel minecraft:iron_ingot minecraft:iron_ingot minecraft:iron_ingot radiocraft:steel", "minecraft:iron_ingot radiocraft:steel minecraft:iron_ingot radiocraft:steel minecraft:iron_ingot");
        add(list, "radiocraft:leachingvat", 1, 64, 1,
                "minecraft:iron_ingot radiocraft:lingotdeplomb minecraft:iron_ingot radiocraft:lingotdeplomb minecraft:iron_ingot", "radiocraft:lingotdeplomb minecraft:iron_ingot minecraft:glass minecraft:iron_ingot radiocraft:lingotdeplomb", "minecraft:iron_ingot minecraft:iron_ingot minecraft:cauldron minecraft:iron_ingot minecraft:iron_ingot", "radiocraft:lingotdeplomb minecraft:iron_ingot minecraft:copper_ingot minecraft:iron_ingot radiocraft:lingotdeplomb", "minecraft:iron_ingot radiocraft:lingotdeplomb minecraft:iron_ingot radiocraft:lingotdeplomb minecraft:iron_ingot");
        add(list, "radiocraft:precipitationdryer", 1, 64, 1,
                "minecraft:bricks minecraft:iron_ingot minecraft:bricks minecraft:iron_ingot minecraft:bricks", "minecraft:iron_ingot minecraft:iron_ingot minecraft:glass minecraft:iron_ingot minecraft:iron_ingot", "minecraft:bricks minecraft:glass minecraft:furnace minecraft:glass minecraft:bricks", "minecraft:iron_ingot minecraft:bricks minecraft:bricks minecraft:bricks minecraft:iron_ingot", "minecraft:bricks minecraft:iron_ingot minecraft:bricks minecraft:iron_ingot minecraft:bricks");
        add(list, "radiocraft:metallurgicalfurnace", 1, 80, 1,
                "minecraft:bricks radiocraft:steel minecraft:bricks radiocraft:steel minecraft:bricks", "radiocraft:steel minecraft:bricks minecraft:iron_ingot minecraft:bricks radiocraft:steel", "minecraft:bricks minecraft:bricks minecraft:blast_furnace minecraft:bricks minecraft:bricks", "radiocraft:steel minecraft:bricks minecraft:lava_bucket minecraft:bricks radiocraft:steel", "minecraft:bricks radiocraft:steel minecraft:bricks radiocraft:steel minecraft:bricks");
        add(list, "radiocraft:depositioncell", 1, 80, 1,
                "radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel", "radiocraft:reinforcedconcrete radiocraft:steel minecraft:copper_ingot radiocraft:steel radiocraft:reinforcedconcrete", "radiocraft:steel minecraft:glass radiocraft:prossesor minecraft:glass radiocraft:steel", "radiocraft:reinforcedconcrete radiocraft:steel minecraft:copper_ingot radiocraft:steel radiocraft:reinforcedconcrete", "radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel");
        add(list, "radiocraft:distillationcolumn", 1, 80, 1,
                "radiocraft:steel minecraft:glass radiocraft:steel minecraft:glass radiocraft:steel", "minecraft:glass radiocraft:steel radiocraft:coolantpipe radiocraft:steel minecraft:glass", "radiocraft:steel radiocraft:steel minecraft:cauldron radiocraft:steel radiocraft:steel", "minecraft:glass radiocraft:steel radiocraft:prossesor radiocraft:steel minecraft:glass", "radiocraft:steel minecraft:glass radiocraft:steel minecraft:glass radiocraft:steel");
        add(list, "radiocraft:hotwaterextractor", 1, 64, 1,
                "radiocraft:steel minecraft:iron_ingot radiocraft:steel minecraft:iron_ingot radiocraft:steel", "minecraft:iron_ingot radiocraft:steel minecraft:bucket radiocraft:steel minecraft:iron_ingot", "radiocraft:steel radiocraft:coolantpipe minecraft:furnace radiocraft:coolantpipe radiocraft:steel", "minecraft:iron_ingot radiocraft:steel radiocraft:prossesor radiocraft:steel minecraft:iron_ingot", "radiocraft:steel minecraft:iron_ingot radiocraft:steel minecraft:iron_ingot radiocraft:steel");
        add(list, "radiocraft:poloniumdissolver", 1, 80, 1,
                "radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel", "radiocraft:lingotdeplomb radiocraft:steel minecraft:glass radiocraft:steel radiocraft:lingotdeplomb", "radiocraft:steel minecraft:glass minecraft:cauldron minecraft:glass radiocraft:steel", "radiocraft:lingotdeplomb radiocraft:steel radiocraft:prossesor radiocraft:steel radiocraft:lingotdeplomb", "radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel");
        add(list, "radiocraft:polymerizationreactor", 1, 80, 1,
                "radiocraft:steel minecraft:iron_ingot radiocraft:steel minecraft:iron_ingot radiocraft:steel", "minecraft:iron_ingot radiocraft:steel minecraft:glass radiocraft:steel minecraft:iron_ingot", "radiocraft:steel radiocraft:coolantpipe minecraft:piston radiocraft:coolantpipe radiocraft:steel", "minecraft:iron_ingot radiocraft:steel radiocraft:prossesor radiocraft:steel minecraft:iron_ingot", "radiocraft:steel minecraft:iron_ingot radiocraft:steel minecraft:iron_ingot radiocraft:steel");
        add(list, "radiocraft:steamcracker", 1, 80, 1,
                "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel", "minecraft:copper_ingot radiocraft:steel radiocraft:coolantpipe radiocraft:steel minecraft:copper_ingot", "radiocraft:steel minecraft:bricks minecraft:blast_furnace minecraft:bricks radiocraft:steel", "minecraft:copper_ingot radiocraft:steel radiocraft:prossesor radiocraft:steel minecraft:copper_ingot", "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel");
        add(list, "radiocraft:sublimationfurnace", 1, 80, 1,
                "radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel", "radiocraft:reinforcedconcrete radiocraft:steel radiocraft:lingotdeplomb radiocraft:steel radiocraft:reinforcedconcrete", "radiocraft:steel radiocraft:lingotdeplomb minecraft:blast_furnace radiocraft:lingotdeplomb radiocraft:steel", "radiocraft:reinforcedconcrete radiocraft:steel radiocraft:prossesor radiocraft:steel radiocraft:reinforcedconcrete", "radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel");
        add(list, "radiocraft:irradiationchannel", 1, 80, 1,
                "radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete", "radiocraft:steel radiocraft:reinforcedconcrete radiocraft:lingotdeplomb radiocraft:reinforcedconcrete radiocraft:steel", "radiocraft:reinforcedconcrete radiocraft:lingotdeplomb radiocraft:zicronium radiocraft:lingotdeplomb radiocraft:reinforcedconcrete", "radiocraft:steel radiocraft:reinforcedconcrete radiocraft:lingotdeplomb radiocraft:reinforcedconcrete radiocraft:steel", "radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete radiocraft:steel radiocraft:reinforcedconcrete");
        add(list, "radiocraft:storage_controller", 1, 128, 1,
                "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel", "minecraft:copper_ingot radiocraft:steel radiocraft:prossesor radiocraft:steel minecraft:copper_ingot", "radiocraft:steel radiocraft:motherboard radiocraft:centralunit radiocraft:motherboard radiocraft:steel", "minecraft:copper_ingot radiocraft:steel radiocraft:prossesor radiocraft:steel minecraft:copper_ingot", "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel");
        add(list, "radiocraft:storage_drive", 1, 80, 1,
                "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel", "minecraft:copper_ingot radiocraft:steel radiocraft:dram radiocraft:steel minecraft:copper_ingot", "radiocraft:steel radiocraft:storage_cable radiocraft:motherboard radiocraft:storage_cable radiocraft:steel", "minecraft:copper_ingot radiocraft:steel radiocraft:dram radiocraft:steel minecraft:copper_ingot", "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel");
        add(list, "radiocraft:storage_terminal", 1, 80, 1,
                "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel", "minecraft:copper_ingot radiocraft:steel minecraft:glass_pane radiocraft:steel minecraft:copper_ingot", "radiocraft:steel radiocraft:prossesor radiocraft:random_acces_memory radiocraft:prossesor radiocraft:steel", "minecraft:copper_ingot radiocraft:steel radiocraft:storage_cable radiocraft:steel minecraft:copper_ingot", "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel");
        add(list, "radiocraft:wireless_access_point", 1, 80, 1,
                "radiocraft:steel minecraft:copper_ingot minecraft:ender_pearl minecraft:copper_ingot radiocraft:steel", "minecraft:copper_ingot radiocraft:steel radiocraft:prossesor radiocraft:steel minecraft:copper_ingot", "radiocraft:steel radiocraft:prossesor radiocraft:storage_cable radiocraft:prossesor radiocraft:steel", "minecraft:copper_ingot radiocraft:steel radiocraft:prossesor radiocraft:steel minecraft:copper_ingot", "radiocraft:steel minecraft:copper_ingot minecraft:ender_pearl minecraft:copper_ingot radiocraft:steel");
        add(list, "radiocraft:storage_bus", 1, 80, 1,
                "radiocraft:steel minecraft:copper_ingot radiocraft:prossesor minecraft:copper_ingot radiocraft:steel", "minecraft:copper_ingot radiocraft:steel minecraft:chest radiocraft:steel minecraft:copper_ingot", "radiocraft:prossesor minecraft:chest minecraft:piston minecraft:chest radiocraft:prossesor", "minecraft:copper_ingot radiocraft:steel minecraft:redstone radiocraft:steel minecraft:copper_ingot", "radiocraft:steel minecraft:copper_ingot radiocraft:prossesor minecraft:copper_ingot radiocraft:steel");
        add(list, "radiocraft:import_bus", 1, 80, 1,
                "radiocraft:steel minecraft:copper_ingot radiocraft:prossesor minecraft:copper_ingot radiocraft:steel", "minecraft:copper_ingot radiocraft:steel minecraft:hopper radiocraft:steel minecraft:copper_ingot", "radiocraft:prossesor minecraft:hopper minecraft:sticky_piston minecraft:hopper radiocraft:prossesor", "minecraft:copper_ingot radiocraft:steel minecraft:redstone radiocraft:steel minecraft:copper_ingot", "radiocraft:steel minecraft:copper_ingot radiocraft:prossesor minecraft:copper_ingot radiocraft:steel");
        add(list, "radiocraft:export_bus", 1, 80, 1,
                "radiocraft:steel minecraft:copper_ingot radiocraft:prossesor minecraft:copper_ingot radiocraft:steel", "minecraft:copper_ingot radiocraft:steel minecraft:hopper radiocraft:steel minecraft:copper_ingot", "radiocraft:prossesor minecraft:hopper minecraft:piston minecraft:hopper radiocraft:prossesor", "minecraft:copper_ingot radiocraft:steel minecraft:redstone radiocraft:steel minecraft:copper_ingot", "radiocraft:steel minecraft:copper_ingot radiocraft:prossesor minecraft:copper_ingot radiocraft:steel");
        add(list, "radiocraft:io_port", 1, 80, 1,
                "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel", "minecraft:copper_ingot radiocraft:steel minecraft:hopper radiocraft:steel minecraft:copper_ingot", "radiocraft:steel radiocraft:dram radiocraft:motherboard radiocraft:dram radiocraft:steel", "minecraft:copper_ingot radiocraft:steel minecraft:hopper radiocraft:steel minecraft:copper_ingot", "radiocraft:steel minecraft:copper_ingot radiocraft:steel minecraft:copper_ingot radiocraft:steel");
        add(list, "radiocraft:cell_workbench", 1, 64, 1,
                "radiocraft:steel minecraft:copper_ingot radiocraft:prossesor minecraft:copper_ingot radiocraft:steel", "minecraft:copper_ingot radiocraft:steel radiocraft:steel radiocraft:steel minecraft:copper_ingot", "radiocraft:prossesor radiocraft:steel minecraft:crafting_table radiocraft:steel radiocraft:prossesor", "minecraft:copper_ingot radiocraft:steel radiocraft:steel radiocraft:steel minecraft:copper_ingot", "radiocraft:steel minecraft:copper_ingot radiocraft:prossesor minecraft:copper_ingot radiocraft:steel");
        add(list, "radiocraft:teleporteur", 1, 128, 1,
                "radiocraft:steel radiocraft:dram radiocraft:steel radiocraft:dram radiocraft:steel", "radiocraft:dram radiocraft:steel minecraft:ender_pearl radiocraft:steel radiocraft:dram", "radiocraft:steel minecraft:ender_pearl radiocraft:centralunit minecraft:ender_pearl radiocraft:steel", "radiocraft:dram radiocraft:steel radiocraft:random_acces_memory radiocraft:steel radiocraft:dram", "radiocraft:steel radiocraft:dram radiocraft:steel radiocraft:dram radiocraft:steel");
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
