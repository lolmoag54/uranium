package net.mcreator.uranium;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.extensions.ILevelExtension;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.chunk.LevelChunk;

import org.slf4j.Logger;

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
 * Faconneuse (Shaper) v2 : code personnalise verrouille.
 *
 * - Grille 5x5 (cases 0-24, ligne par ligne) + sortie (case 25).
 * - Toutes les machines et utilitaires du mod se fabriquent ICI ; le resultat de la table de craft,
 *   de la grille 2x2 et de l'enclume de forge est vide pour ces objets (voir playerTick).
 * - Motif exact (les cases '.' doivent rester vides), le motif peut etre inverse gauche/droite.
 * - Chaque recette coute des FE par tick et avance la propriete de bloc "shaping" (0-100).
 * - Le bloc, le block entity, le menu et l'ecran sont generes par MCreator (element Shaper / Shapergui).
 *
 * Pour ajouter une recette : une ligne add(...) dans buildRecipes + une lettre dans LEGEND si besoin.
 */
@EventBusSubscriber(modid = ShaperLogic.MODID)
public final class ShaperLogic {
    public static final String MODID = "uranium";

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final int GRID = 5;
    private static final int INPUTS = GRID * GRID;
    private static final int OUTPUT = INPUTS;
    private static final int MAX_PROGRESS = 100;
    private static final String SHAPER_PATH = "shaper";
    private static final String PROGRESS_PROPERTY = "shaping";

    private ShaperLogic() {}

    // ============================================================ legende des motifs

    /** Une lettre = un objet. '.' = case vide. */
    private static final Map<Character, String> LEGEND = Map.ofEntries(
        Map.entry('A', "uranium:steel"),
        Map.entry('C', "minecraft:copper_ingot"),
        Map.entry('R', "minecraft:redstone"),
        Map.entry('I', "minecraft:iron_ingot"),
        Map.entry('P', "uranium:lingotdeplomb"),
        Map.entry('T', "uranium:thoriumingot"),
        Map.entry('G', "minecraft:glass"),
        Map.entry('B', "uranium:reinforcedconcrete"),
        Map.entry('K', "minecraft:bricks"),
        Map.entry('Z', "uranium:zicronium"),
        Map.entry('X', "uranium:prossesor"),
        Map.entry('Y', "uranium:coolantpipe"),
        Map.entry('H', "minecraft:blast_furnace"),
        Map.entry('F', "minecraft:furnace"),
        Map.entry('W', "minecraft:cauldron"),
        Map.entry('M', "minecraft:crafting_table"),
        Map.entry('N', "minecraft:piston"),
        Map.entry('S', "minecraft:sticky_piston"),
        Map.entry('U', "minecraft:stonecutter"),
        Map.entry('L', "minecraft:flint"),
        Map.entry('E', "minecraft:lava_bucket"),
        Map.entry('O', "minecraft:water_bucket"),
        Map.entry('Q', "minecraft:bucket"),
        Map.entry('V', "uranium:centrifuge"),
        Map.entry('J', "minecraft:chest"),
        Map.entry('D', "minecraft:hopper"),
        Map.entry('d', "uranium:dram"),
        Map.entry('m', "uranium:motherboard"),
        Map.entry('r', "uranium:random_acces_memory"),
        Map.entry('u', "uranium:centralunit"),
        Map.entry('e', "minecraft:ender_pearl"),
        Map.entry('q', "minecraft:quartz"),
        Map.entry('b', "minecraft:redstone_block"),
        Map.entry('c', "uranium:storage_cable"),
        Map.entry('g', "minecraft:glass_pane"),
        Map.entry('p', "uranium:plasticsheet"),
        Map.entry('a', "uranium:steel_plate"),
        Map.entry('l', "uranium:lead_plate"),
        Map.entry('k', "uranium:steel_gear"),
        Map.entry('o', "uranium:copper_coil"),
        Map.entry('i', "uranium:circuit_board"),
        Map.entry('n', "uranium:capacitor"),
        Map.entry('f', "uranium:machine_casing"),
        Map.entry('x', "uranium:electric_motor"),
        Map.entry('s', "uranium:heat_sink"),
        Map.entry('t', "uranium:radiation_shield"),
        Map.entry('y', "uranium:hydraulic_piston"),
        Map.entry('z', "uranium:control_unit"),
        Map.entry('h', "uranium:industrial_casing"),
        Map.entry('j', "uranium:fusion_casing"),
        Map.entry('v', "uranium:thunder_coil"),
        Map.entry('w', "uranium:plutoniumcomponent")
    );

    // ============================================================ recettes

    private record Recipe(String outputId, Item output, int count, int fePerTick, int progressPerTick,
                          String[] inputIds, Item[] inputs) {

        boolean matches(Container inv) {
            return matches(inv, false) || matches(inv, true);
        }

        private boolean matches(Container inv, boolean mirrored) {
            for (int row = 0; row < GRID; row++) {
                for (int col = 0; col < GRID; col++) {
                    Item required = inputs[row * GRID + (mirrored ? GRID - 1 - col : col)];
                    ItemStack stack = inv.getItem(row * GRID + col);
                    if (required == null) {
                        if (!stack.isEmpty()) return false;
                    } else if (stack.isEmpty() || stack.getItem() != required) {
                        return false;
                    }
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

    /** Vue publique (arbre technologique, Ponder, documentation) : cells = 25 ids, null = case vide. */
    public record Shape(String output, int count, int fePerTick, int ticks, int fePerCycle, String[] cells) {}

    private static volatile List<Recipe> RECIPES;
    private static volatile Set<Item> SHAPER_ONLY;

    private static List<Recipe> recipes() {
        List<Recipe> cached = RECIPES;
        if (cached != null) return cached;
        synchronized (ShaperLogic.class) {
            cached = RECIPES;
            if (cached == null) {
                List<Recipe> list = new ArrayList<>();
                buildRecipes(list);
                if (list.isEmpty()) return List.of();
                Set<Item> outputs = new HashSet<>();
                for (Recipe recipe : list) outputs.add(recipe.output());
                SHAPER_ONLY = Set.copyOf(outputs);
                cached = List.copyOf(list);
                RECIPES = cached;
                LOGGER.info("Shaper: {} recipes loaded", cached.size());
            }
        }
        return cached;
    }

    private static Set<Item> shaperOnly() {
        recipes();
        Set<Item> cached = SHAPER_ONLY;
        return cached == null ? Set.of() : cached;
    }

    /** Toutes les recettes de la Faconneuse, pour l'affichage. */
    public static List<Shape> shapes() {
        List<Shape> out = new ArrayList<>();
        for (Recipe recipe : recipes()) {
            int ticks = (MAX_PROGRESS + recipe.progressPerTick() - 1) / recipe.progressPerTick();
            out.add(new Shape(recipe.outputId(), recipe.count(), recipe.fePerTick(), ticks,
                    ticks * recipe.fePerTick(), recipe.inputIds()));
        }
        return out;
    }

    /** Vrai si cet objet ne se fabrique que dans la Faconneuse. */
    public static boolean isShaperOnly(Item item) {
        return shaperOnly().contains(item);
    }

    private static void buildRecipes(List<Recipe> list) {
        add(list, "uranium:coolantpipe", 6, 20, 5, ".aCa.", "AIAIA", "CARAC", "AIAIA", ".aCa.");
        add(list, "uranium:storage_cable", 8, 32, 5, "..P..", ".PCP.", "PCiCP", ".PCP.", "..P..");
        add(list, "uranium:grossebatterie", 1, 40, 2, "ACPCA", "CAPAC", "PnbnP", "CAPAC", "ACPCA");
        add(list, "uranium:solarpanel", 1, 40, 2, "ACACA", "CGGGC", "AqiqA", "CAnAC", "ACACA");
        add(list, "uranium:waterpump", 1, 40, 2, "ACACA", "CIxIC", "AAYAA", "CIRIC", "ACACA");
        add(list, "uranium:windturbine", 1, 40, 2, "ACACA", "CoAoC", "AAxAA", "C.T.C", "ACACA");
        add(list, "uranium:cell_workbench", 1, 160, 1, "ACiCA", "CAAAC", "XAMAX", "CAAAC", "ACiCA");
        add(list, "uranium:closedindustrialprocessingunit", 1, 160, 1, "ACACA", "CAzAC", "AGFGA", "CAfAC", "ACACA");
        add(list, "uranium:crusher", 1, 64, 1, "ABABA", "BAyAB", "ATUTA", "BAxAB", "ABABA");
        add(list, "uranium:crystallizer", 1, 160, 1, "AGlGA", "GGGGG", "PAWAP", "GAsAG", "AGPGA");
        add(list, "uranium:hotwaterextractor", 1, 128, 1, "AIAIA", "IAQAI", "AYFYA", "IAzAI", "AIsIA");
        add(list, "uranium:leachingvat", 1, 64, 1, "IPIPI", "PIGIP", "IIWII", "PIxIP", "IPlPI");
        add(list, "uranium:precipitationdryer", 1, 64, 1, "KIKIK", "IIsII", "KGFGK", "IKfKI", "KIKIK");
        add(list, "uranium:splitter", 1, 128, 1, "APAPA", "PAxAP", "ATyTA", "PAWAP", "APAPA");
        add(list, "uranium:thoriumgrinder", 1, 64, 1, "IAIAI", "AIyIA", "ILULI", "AIxIA", "IAIAI");
        add(list, "uranium:calcinationfurnace", 1, 400, 1, "BABAB", "AsBsA", "BAHAB", "AsBsA", "BABAB");
        add(list, "uranium:centrifuge", 1, 96, 1, "ACACA", "CAxAC", "ATzTA", "CABAC", "ACACA");
        add(list, "uranium:coolingpool", 1, 320, 1, "BIBIB", "IBsBI", "BBOBB", "IBxBI", "BIBIB");
        add(list, "uranium:depositioncell", 1, 240, 1, "ABABA", "BAoAB", "AGzGA", "BACAB", "ABABA");
        add(list, "uranium:distillationcolumn", 1, 128, 1, "AGAGA", "GAYAG", "AAWAA", "GAzAG", "AGsGA");
        add(list, "uranium:encapsulatingunit", 1, 160, 1, "APAPA", "PAyAP", "AGzGA", "PAfAP", "APAPA");
        add(list, "uranium:export_bus", 1, 160, 1, "ACzCA", "CADAC", "XDNDX", "CAiAC", "ACXCA");
        add(list, "uranium:import_bus", 1, 160, 1, "ACzCA", "CADAC", "XDSDX", "CAiAC", "ACXCA");
        add(list, "uranium:io_port", 1, 160, 1, "ACzCA", "CADAC", "AdmdA", "CADAC", "ACACA");
        add(list, "uranium:irradiationchannel", 1, 240, 1, "BABAB", "ABtBA", "BPZPB", "ABtBA", "BABAB");
        add(list, "uranium:metallurgicalfurnace", 1, 80, 1, "KAKAK", "AKsKA", "KKHKK", "AKEKA", "KAfAK");
        add(list, "uranium:poloniumdissolver", 1, 240, 1, "AlAlA", "PAtAP", "AGWGA", "PAzAP", "APAPA");
        add(list, "uranium:polymerizationreactor", 1, 128, 1, "AIAIA", "IAGAI", "AYyYA", "IAzAI", "AIAIA");
        add(list, "uranium:steamcracker", 1, 128, 1, "ACsCA", "CAYAC", "AKHKA", "CAzAC", "ACACA");
        add(list, "uranium:storage_bus", 1, 160, 1, "ACzCA", "CAJAC", "XJyJX", "CAiAC", "ACXCA");
        add(list, "uranium:storage_terminal", 1, 160, 1, "ACiCA", "CAgAC", "AXrXA", "CAcAC", "ACfCA");
        add(list, "uranium:sublimationfurnace", 1, 240, 1, "ABABA", "BAsAB", "APHPA", "BAzAB", "ABABA");
        add(list, "uranium:wireless_access_point", 1, 160, 1, "ACeCA", "CAzAC", "AXcXA", "CAiAC", "ACeCA");
        add(list, "uranium:xr_fanalyser", 1, 160, 1, "ACtCA", "CAGAC", "APzPA", "CAiAC", "ACACA");
        add(list, "uranium:radiumelectrolyzer", 1, 160, 1, "AlAlA", "PozoP", "AGWGA", "PoxoP", "APfPA");
        add(list, "uranium:reactor", 1, 160, 1, "BAzAB", "ABtBA", "BPZPB", "ABYBA", "BAtAB");
        // 2026-12-28 : la coque du reacteur a fission
        add(list, "uranium:reactor_casing", 12, 64, 2, ".aaa.", "aPBPa", "aAfAa", "aPBPa", ".aaa.");
        add(list, "uranium:fuel_channel", 1, 96, 1, "aaaaa", "aZ.Za", "aZ.Za", "aZ.Za", "aaaaa");
        add(list, "uranium:control_rod_drive", 1, 96, 1, ".C.C.", "aCiCa", "aAzAa", "aA.Aa", "aA.Aa");
        add(list, "uranium:reprocessingplant", 1, 400, 1, "AlAlA", "PAtAP", "AZVZA", "PAzAP", "APAPA");
        add(list, "uranium:plutoniumpurifier", 1, 400, 1, "AlAlA", "PAtAP", "AWGWA", "PAzAP", "AsAsA");
        add(list, "uranium:moxfabricator", 1, 400, 1, "ABtBA", "BAyAB", "AZzZA", "BAxAB", "ABfBA");
        add(list, "uranium:plutoniumfoundry", 1, 400, 1, "BABAB", "AsTsA", "BtHtB", "AszsA", "BAfAB");
        add(list, "uranium:storage_controller", 1, 200, 1, "ACACA", "CAzAC", "AmumA", "CAzAC", "ACfCA");
        add(list, "uranium:teleporteur", 1, 320, 1, "AdzdA", "dAeAd", "AeueA", "dArAd", "AdndA");
        add(list, "uranium:crafting_assembler", 1, 160, 1, ".....", ".AGA.", ".zMz.", ".AcA.", ".....");  // recette d'origine (3x3) centree
        add(list, "uranium:pattern_encoder", 1, 160, 1, ".....", ".AMA.", ".pzp.", ".AcA.", ".....");  // recette d'origine (3x3) centree
        // 2026-12-23 : climatisation des salles informatiques
        add(list, "uranium:refrigerant_line", 6, 20, 5, ".CCC.", "CoooC", "CCCCC", "CoooC", ".CCC.");
        add(list, "uranium:climate_outdoor_unit", 1, 160, 1, "AgxgA", "AsssA", "AoyoA", "AnznA", "AAfAA");
        add(list, "uranium:climate_indoor_unit", 1, 160, 1, "AsgsA", "AoxoA", "AsCsA", "AiziA", "AAfAA");
        add(list, "uranium:climate_panel", 1, 160, 1, "AgggA", "AgXgA", "AiziA", "AcCcA", "AAfAA");
        add(list, "uranium:climate_remote", 1, 160, 1, ".....", ".gXg.", ".pip.", ".pRp.", ".....");
        add(list, "uranium:server_rack", 1, 160, 1, "AiiiA", "AuXuA", "AdmdA", "AxsxA", "ACfCA");
        // 2026-12-30 : datacenter (tools/atelier/datacenter.js)
        add(list, "uranium:server_cabinet", 1, 160, 1, "AagaA", "aizia", "gcfcg", "aizia", "AasaA");
        add(list, "uranium:power_distribution_unit", 1, 160, 1, "AaoaA", "anona", "aofoa", "anzna", "AaaaA");
        add(list, "uranium:ops_console", 1, 160, 1, "agggg", "agXga", "aizia", "accca", "aafaa");
        add(list, "uranium:fluid_cabinet", 1, 160, 1, "AagaA", "aYzYa", "gQfQg", "aYxYa", "AasaA");
        add(list, "uranium:tape_library", 1, 400, 1, "awgwa", "gxyxg", "azfza", "gxuxg", "aacaa");
        add(list, "uranium:datacenter_link", 1, 400, 1, "awewa", "ezuze", "wcfcw", "aizia", "aaoaa");
        add(list, "uranium:backup_generator", 1, 160, 1, "aaaaa", "axoxa", "akFka", "anzna", "AAfAA");
        // 2026-12-29 : grande climatisation, et coeurs des ateliers (UraniumWorkshops)
        add(list, "uranium:climate_ceiling_unit", 1, 200, 1, "AsgsA", "oxoxo", "AsCsA", "aizia", "AAfAA");
        add(list, "uranium:scroll_compressor", 1, 96, 1, "aaaaa", "aoxoa", "asksa", "aoxoa", "aaaaa");
        add(list, "uranium:climate_plant_controller", 1, 200, 1, "hhhhh", "hizih", "hsxsh", "hizih", "hhYhh");
        add(list, "uranium:process_vessel", 1, 64, 1, ".aaa.", "aGYGa", "aG.Ga", "aGYGa", ".aaa.");
        add(list, "uranium:heating_core", 1, 64, 1, "aaaaa", "aoooa", "aCfCa", "aoooa", "aaaaa");
        add(list, "uranium:glovebox_core", 1, 64, 1, "aaaaa", "aGgGa", "aPfPa", "aGgGa", "aaaaa");
        // 2026-12-25 : turbine a vapeur, securite du reacteur et dechets
        add(list, "uranium:turbine_casing", 8, 64, 2, ".aaa.", "aIAIa", "aAfAa", "aIAIa", ".aaa.");
        add(list, "uranium:turbine_glass", 8, 64, 2, ".aGa.", "GGGGG", "aGfGa", "GGGGG", ".aGa.");
        add(list, "uranium:turbine_rotor", 1, 96, 2, "a.a.a", ".kAk.", "aAxAa", ".kAk.", "a.a.a");
        add(list, "uranium:turbine_controller", 1, 160, 1, "AaaaA", "aizia", "aXgXa", "aizia", "AaaaA");
        add(list, "uranium:turbine_inlet", 1, 96, 1, "AaaaA", "aYNYa", "aNfNa", "aYNYa", "AaaaA");
        add(list, "uranium:turbine_condenser", 1, 96, 1, "AaaaA", "aCsCa", "YsWsY", "aCsCa", "AaaaA");
        add(list, "uranium:turbine_power_port", 1, 96, 1, "AaaaA", "aoCoa", "aCnCa", "aoCoa", "AaaaA");
        add(list, "uranium:steam_duct", 8, 40, 5, ".aaa.", "aIIIa", "aI.Ia", "aIIIa", ".aaa.");
        add(list, "uranium:reactor_alarm", 1, 64, 2, ".GRG.", ".RbR.", ".aia.", "aaaaa", ".....");
        add(list, "uranium:reactor_monitor", 1, 96, 1, "aaaaa", "aggga", "agXga", "aizia", "aaaaa");
        add(list, "uranium:waste_cask", 1, 96, 1, "BlllB", "ltAtl", "lA.Al", "ltAtl", "BlllB");
        add(list, "uranium:decontamination_shower", 1, 64, 2, "aaYaa", ".aWa.", ".aia.", ".CCC.", ".....");
        add(list, "uranium:vitrifier", 1, 400, 1, "KAlAK", "AstsA", "lHfHl", "AszsA", "KAlAK");
        // 2026-12-29 : les quatre usines (UraniumFactory)
        add(list, "uranium:crusher_drum", 1, 120, 1, "aaaaa", "akAka", "aAxAa", "akAka", "aaaaa");
        add(list, "uranium:ore_plant_controller", 1, 200, 1, "hhhhh", "hizih", "hyfyh", "hizih", "hhDhh");
        add(list, "uranium:refinery_tray", 1, 120, 1, "aaaaa", "aYsYa", "aGWGa", "aYsYa", "aaaaa");
        add(list, "uranium:refinery_controller", 1, 200, 1, "hhhhh", "hizih", "hWfWh", "hizih", "hhYhh");
        // 2026-12-29 : pompes et petrole (UraniumOil)
        add(list, "uranium:water_pump_controller", 1, 160, 1, "hhhhh", "hizih", "hYxYh", "hizih", "hhWhh");
        add(list, "uranium:seismic_prospector", 1, 64, 2, ".RGR.", "aiXia", "agqga", ".aCa.", "..I..");
        add(list, "uranium:drill_pipe", 2, 80, 2, ".aYa.", ".aIa.", ".kIk.", ".aIa.", ".aYa.");
        add(list, "uranium:walking_beam", 5, 80, 2, "a...a", "aaaaa", "kyAyk", "aaaaa", "a...a");
        add(list, "uranium:oil_pump_controller", 1, 200, 1, "hhhhh", "hizih", "hxkxh", "hizih", "hhNhh");
        add(list, "uranium:oil_pipeline", 8, 40, 5, ".AAA.", "AIIIA", "AI.IA", "AIIIA", ".AAA.");
        add(list, "uranium:assembly_arm", 1, 120, 1, "..aaa", "..y.k", "..x..", ".aza.", "aaaaa");
        add(list, "uranium:arms_factory_controller", 1, 200, 1, "hhhhh", "hizih", "hxfxh", "hizih", "hhJhh");
        add(list, "uranium:accelerator_coil", 1, 400, 1, "aoooa", "oAnAo", "on.no", "oAnAo", "aoooa");
        add(list, "uranium:collision_chamber", 1, 400, 1, "ajtja", "jnwnj", "tw.wt", "jnwnj", "ajtja");
        add(list, "uranium:accelerator_controller", 1, 400, 1, "jjjjj", "jizij", "jvwvj", "jizij", "jjujj");
    }

    private static void add(List<Recipe> list, String outputId, int count, int fePerTick, int progressPerTick, String... rows) {
        try {
            if (rows.length != GRID) throw new IllegalArgumentException("5 rows needed");
            String[] ids = new String[INPUTS];
            Item[] inputs = new Item[INPUTS];
            int cell = 0;
            for (String row : rows) {
                if (row.length() != GRID) throw new IllegalArgumentException("row needs 5 cells: " + row);
                for (char symbol : row.toCharArray()) {
                    if (symbol != '.') {
                        String id = LEGEND.get(symbol);
                        if (id == null) throw new IllegalArgumentException("unknown symbol '" + symbol + "'");
                        Item item = item(id);
                        if (item == Items.AIR) throw new IllegalArgumentException("unknown item " + id);
                        ids[cell] = id;
                        inputs[cell] = item;
                    }
                    cell++;
                }
            }
            Item output = item(outputId);
            if (output == Items.AIR) throw new IllegalArgumentException("unknown output " + outputId);
            list.add(new Recipe(outputId, output, count, fePerTick, progressPerTick, ids, inputs));
        } catch (RuntimeException e) {
            LOGGER.error("Shaper: recipe '{}' ignored: {}", outputId, e.getMessage());
        }
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.getValue(Identifier.parse(id));
    }

    // ============================================================ crafts reserves a la Faconneuse

    @SubscribeEvent
    public static void playerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        AbstractContainerMenu menu = player.containerMenu;
        int resultIndex;
        if (menu instanceof CraftingMenu || menu instanceof InventoryMenu) {
            resultIndex = 0;
        } else if (menu instanceof SmithingMenu) {
            resultIndex = 3;
        } else {
            return;
        }
        if (resultIndex >= menu.slots.size()) return;
        Slot result = menu.getSlot(resultIndex);
        ItemStack stack = result.getItem();
        if (stack.isEmpty() || !isShaperOnly(stack.getItem())) return;
        result.set(ItemStack.EMPTY);
        menu.broadcastChanges();
        if (player.tickCount % 20 == 0) {
            player.sendOverlayMessage(Component.literal("This can only be crafted in the Shaper."));
        }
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
    public static void rightClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getLevel() instanceof ServerLevel level && level.isLoaded(event.getPos())
                && isShaper(level.getBlockState(event.getPos()))) {
            track(level, event.getPos());
        }
    }

    /** FE donnes par un combustible mis a la main (0 = pas un combustible). */
    private static int fuelValue(ItemStack stack) {
        if (stack.is(Items.COAL) || stack.is(Items.CHARCOAL)) return 1600;
        return stack.is(Items.COAL_BLOCK) ? 16000 : 0;
    }

    /**
     * Demarrage a la main (2026-12-22) : cable, panneau solaire et eolienne se fabriquent uniquement ici, et la
     * Faconneuse demande des FE. Clic droit avec du charbon = +1600 FE (accroupi : toute la pile). Pleine, elle s'ouvre.
     */
    @SubscribeEvent
    public static void handFuel(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)) return;
        BlockPos pos = event.getPos();
        int value = fuelValue(event.getItemStack());
        if (value == 0 || !isShaper(level.getBlockState(pos))) return;
        EnergyHandler energy = energyAt(level, pos);
        if (energy == null) return;
        ItemStack stack = event.getItemStack();
        int wanted = player.isShiftKeyDown() ? stack.getCount() : 1, used = 0;
        while (used < wanted && energy.getCapacityAsInt() - energy.getAmountAsInt() >= value) {
            int left = value;
            try (Transaction tx = Transaction.openRoot()) {
                // l'entree est limitee par operation : on insere en plusieurs fois
                for (int got = 1; left > 0 && got > 0; left -= got) got = energy.insert(left, tx);
                if (left > 0) break;
                tx.commit();
            }
            used++;
        }
        if (used == 0) return;
        stack.consume(used, player);
        track(level, pos);
        level.playSound(null, pos, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 0.4f, 1.4f);
        player.sendOverlayMessage(Component.literal("Shaper: " + energy.getAmountAsInt() + " / " + energy.getCapacityAsInt() + " FE"));
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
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
            if (!UraniumWorkshops.free(level, pos)) continue; // posee sans son bloc de fer
            tickShaper(level, pos, state);
            if (UraniumWorkshops.isFormed(level, pos)) tickShaper(level, pos, level.getBlockState(pos)); // complete : deux fois plus vite
        }
    }

    // ============================================================ logique de fabrication

    private static void tickShaper(ServerLevel level, BlockPos pos, BlockState state) {
        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof Container inv)) return;
        int current = progress(state);
        if (inv.isEmpty()) {
            if (current != 0) setProgress(level, pos, state, 0);
            return;
        }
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

    /** Pour l'ecran : ce que donnerait cette grille de 25 cases, vide si rien. */
    public static ItemStack preview(List<ItemStack> grid) {
        net.minecraft.world.SimpleContainer inv = new net.minecraft.world.SimpleContainer(INPUTS);
        for (int i = 0; i < Math.min(INPUTS, grid.size()); i++) inv.setItem(i, grid.get(i).copy());
        Recipe recipe = findRecipe(inv);
        return recipe == null ? ItemStack.EMPTY : new ItemStack(recipe.output(), recipe.count());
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
        // flag 2 : envoi au client sans propagation aux voisins (evite un tick de voisinage par tick de craft)
        level.setBlock(pos, state.setValue(property, value), 2);
    }
}
