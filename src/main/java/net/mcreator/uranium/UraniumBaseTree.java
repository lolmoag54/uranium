package net.mcreator.uranium;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Les recettes du jeu de base dans l'arbre (2026-12-27, demande de Paul). Code personnalise verrouille.
 * Une famille = un noeud. Un objet va dans la PREMIERE famille dont la regle reconnait son nom : l'ordre de la liste compte, la derniere prend le reste.
 * Les recettes elles-memes sont lues dans les fichiers du jeu (UraniumTechTree.RecipeIndex.Vanilla). Controle : tools/atelier/audit_arbre.js.
 */
final class UraniumBaseTree {
    /** match : expression appliquee au nom de l'objet, sans « minecraft: ». */
    record Family(String id, String icon, String title, String desc, int col, int row, Pattern match, String... parents) {}

    private static Family f(String id, String icon, String title, String desc, int col, int row, String match, String... parents) { return new Family(id, "minecraft:" + icon, title, desc, col, row, Pattern.compile(match), parents); }

    private static final String WOODS = "(oak|spruce|birch|jungle|acacia|dark_oak|pale_oak|mangrove|cherry|bamboo|crimson|warped)", GEAR = "(axe|hoe|pickaxe|shovel|spear|sword|helmet|chestplate|leggings|boots|horse_armor|nautilus_armor)";

    static final List<Family> FAMILIES = List.of(
            // equipement, du bois a la netherite
            f("vb_wood_gear", "wooden_pickaxe", "Wooden tools", "The first tools of any world.", 3, 30, "wooden_" + GEAR, "vb_table", "vb_stick"),
            f("vb_stone_gear", "stone_pickaxe", "Stone tools", "Needed to mine iron.", 4, 30, "stone_" + GEAR, "vb_wood_gear", "vb_stone"),
            f("vb_copper_gear", "copper_pickaxe", "Copper gear", "Between stone and iron.", 5, 31, "copper_" + GEAR, "vb_stone_gear", "vb_copper"),
            f("vb_iron_gear", "iron_pickaxe", "Iron gear", "Mines diamonds, and every ore of the mod's first tiers.", 6, 30, "(iron_" + GEAR + "|shears|bucket|flint_and_steel|shield)", "vb_stone_gear", "vb_iron"),
            f("vb_gold_gear", "golden_pickaxe", "Golden gear", "Fast, fragile, and loved by piglins.", 7, 31, "golden_" + GEAR, "vb_iron_gear", "vb_gold"),
            f("vb_diamond_gear", "diamond_pickaxe", "Diamond gear", "Mines obsidian and ancient debris.", 7, 30, "diamond_" + GEAR, "vb_iron_gear", "vb_diamond"),
            f("vb_netherite_gear", "netherite_pickaxe", "Netherite gear", "The best of the base game. Thorium takes over from there.", 8, 30, "netherite_" + GEAR, "vb_diamond_gear", "vb_netherite"),
            f("vb_trims", "coast_armor_trim_smithing_template", "Smithing templates", "Netherite upgrade and armor patterns.", 9, 30, ".*_smithing_template", "vb_netherite_gear"),
            f("vb_leather", "leather", "Leather and riding", "Leather armor, saddle, harnesses, leads.", 5, 32, "leather.*|saddle|lead|wolf_armor|.*_harness|turtle_helmet|name_tag", "vb_table"),
            f("vb_combat", "bow", "Combat", "Bows, arrows, mace and things that explode.", 6, 32, "bow|crossbow|.*arrow|mace|tnt|fire_charge|wind_charge|target", "vb_stick"),
            // bois
            f("vb_planks", "oak_planks", "Planks", "Everything starts with a tree.", 0, 31, WOODS + "_(planks|mosaic|block)|(stripped_)?" + WOODS + "_(wood|hyphae)"),
            f("vb_boats", "oak_boat", "Boats", "With or without a chest.", 2, 33, WOODS + "_(boat|raft|chest_boat|chest_raft)", "vb_planks"),
            f("vb_joinery", "oak_stairs", "Woodwork", "Stairs, slabs, doors, fences, signs and shelves.", 1, 33, WOODS + "_.*", "vb_planks"),
            f("vb_stick", "stick", "Sticks", "Tool handles, ladders, scaffolding, bowls.", 1, 31, "stick|ladder|scaffolding|bowl", "vb_planks"),
            f("vb_table", "crafting_table", "Crafting table", "3x3 grid. The crafter works with redstone.", 1, 30, "crafting_table|crafter", "vb_planks"),
            f("vb_storage", "chest", "Storage", "Chests, barrels, shulker boxes, bundles.", 2, 32, "chest|barrel|ender_chest|trapped_chest|(.*_)?shulker_box|(.*_)?bundle", "vb_planks"),
            // cuivre : avant les autres familles, ses variantes portent tous les noms (portes, lanternes, barreaux)
            f("vb_copper", "copper_ingot", "Copper", "Ingot, blocks, waxing. Copper wires all of the mod's machines.", 4, 32, "(waxed_)?((exposed|weathered|oxidized)_)?(cut_|chiseled_|raw_)?copper.*|.*lightning_rod", "vb_furnace"),
            // pierre et construction
            f("vb_glass", "glass", "Glass", "Blocks, panes and bottles.", 3, 34, ".*glass(_pane)?|glass_bottle", "vb_furnace"),
            f("vb_light", "torch", "Light", "Torches, lanterns, candles.", 4, 34, ".*(torch|lantern|candle)|glowstone|end_rod|sea_lantern", "vb_stick"),
            f("vb_rails", "rail", "Rails", "Tracks and minecarts.", 9, 32, ".*rail|.*minecart", "vb_redstone", "vb_iron"),
            f("vb_redstone", "redstone", "Redstone", "Power, sensors, pistons, hoppers, buttons.", 8, 32, "redstone.*|repeater|comparator|.*piston|observer|dispenser|dropper|hopper|lever|.*_button|.*_pressure_plate|daylight_detector|tripwire_hook|note_block|calibrated_sculk_sensor|iron_(trap)?door", "vb_iron"),
            f("vb_quartz", "quartz_block", "Nether and End stone", "Quartz, nether bricks, purpur, end stone.", 8, 34, ".*(quartz|nether_brick|purpur|end_stone|nether_wart_block|blackstone|basalt).*", "vb_stone"),
            f("vb_prismarine", "prismarine", "Prismarine and resin", "Ocean and pale garden blocks.", 9, 34, ".*(prismarine|resin).*", "vb_stone"),
            f("vb_sandstone", "sandstone", "Sandstone", "Plain and red.", 6, 34, ".*sandstone.*", "vb_stone"),
            f("vb_clay", "terracotta", "Clay and concrete", "Bricks, terracotta, concrete powder, pots.", 7, 34, ".*(terracotta|concrete_powder)|bricks?|brick_(stairs|slab|wall)|clay|(packed_)?mud.*|muddy_mangrove_roots|flower_pot|decorated_pot", "vb_furnace", "vb_dyes"),
            f("vb_stone", "stone_bricks", "Stonework", "Stone, deepslate, tuff, granite, diorite, andesite and all their cuts.", 5, 34, ".*(cobblestone|deepslate|stone_brick|tuff|granite|diorite|andesite).*|(smooth_)?stone(_stairs|_slab)?|stonecutter|dripstone_block", "vb_furnace"),
            // metaux et pierres precieuses
            f("vb_iron", "iron_ingot", "Iron", "Ingot, nugget, blocks, bars, chain. Two ingots and coal make steel.", 5, 30, "(raw_)?iron_.*|raw_iron|cauldron", "vb_stone_gear", "vb_furnace"),
            f("vb_gold", "gold_ingot", "Gold", "Ingot, nugget and blocks.", 6, 31, "(raw_)?gold_.*|raw_gold", "vb_iron_gear"),
            f("vb_diamond", "diamond", "Diamond and gems", "Diamond, emerald, lapis, coal, amethyst and their blocks.", 6, 33, "(diamond|emerald|coal|lapis|amethyst)(_block|_lazuli)?", "vb_iron_gear"),
            f("vb_netherite", "netherite_ingot", "Netherite", "Scrap, ingot and block.", 8, 31, "netherite_.*", "vb_diamond_gear"),
            // foyer, ferme, table
            f("vb_furnace", "furnace", "Furnaces", "Furnace, blast furnace, smoker, campfires, charcoal.", 3, 32, "furnace|blast_furnace|smoker|(soul_)?campfire|charcoal", "vb_table"),
            f("vb_food", "bread", "Food", "Cooked meat, bread, stews, golden food.", 1, 35, "bread|cake|cookie|.*_(soup|stew)|cooked_.*|baked_potato|pumpkin_pie|golden_.*|dried_kelp.*|sugar|honey_bottle|melon|popped_chorus_fruit", "vb_furnace"),
            f("vb_farm", "bone_meal", "Farming", "Bone meal, seeds, hay, hives, composter.", 0, 35, "bone_.*|.*_seeds|hay_block|wheat|composter|beehive|honey.*|slime.*|.*_on_a_stick|fishing_rod|leaf_litter|.*moss_carpet|coarse_dirt|brush|sponge|dried_ghast", "vb_planks"),
            f("vb_dyes", "red_dye", "Dyes", "Sixteen colors.", 2, 35, ".*_dye", "vb_farm"),
            f("vb_wool", "white_wool", "Wool", "Wool, carpets, beds, banners.", 3, 35, ".*_(wool|carpet|bed|banner)", "vb_dyes"),
            // savoir et magie
            f("vb_books", "book", "Books and maps", "Paper, shelves, maps, enchanting table.", 4, 35, "paper|.*book.*|lectern|map|filled_map|cartography_table|enchanting_table", "vb_table"),
            f("vb_workshop", "anvil", "Workshop", "Anvil, grindstone, smithing table, loom. Repairing: put two worn tools of the same kind together.", 7, 32, "anvil|grindstone|smithing_table|loom|fletching_table", "vb_iron"),
            f("vb_brewing", "brewing_stand", "Brewing", "Stand and ingredients. The mod brews hexafluoride in it.", 5, 35, "brewing_stand|blaze_powder|fermented_spider_eye|magma_cream|glistering_melon_slice", "vb_iron"),
            f("vb_relics", "ender_eye", "End game", "Ender eye, beacon, conduit, anchor, lodestone.", 6, 35, "ender_eye|end_crystal|beacon|conduit|respawn_anchor|lodestone|recovery_compass|creaking_heart|magma_block", "vb_diamond"),
            f("vb_misc", "painting", "Decoration and the rest", "Paintings, frames, fireworks, ice, instruments.", 7, 35, ".*", "vb_table"));

    private static final Map<String, String> CACHE = new HashMap<>();

    /** Famille d'un objet « minecraft:… » ; null pour tout autre objet. */
    static synchronized String of(String item) {
        if (item == null || !item.startsWith("minecraft:")) return null;
        return CACHE.computeIfAbsent(item, k -> { String n = k.substring(10); for (Family f : FAMILIES) if (f.match.matcher(n).matches()) return f.id; return null; });
    }

    private UraniumBaseTree() {}
}
