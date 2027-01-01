package net.mcreator.uranium;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * ARBRE TECHNOLOGIQUE URANIUM — UN SEUL FICHIER (MC 26.1 / NeoForge 26.1).
 * Place dans src/main/java/net/mcreator/uranium/. Touche configurable (Techtree key, K par defaut) + bouton ☢ dans l'inventaire.
 * Aucune modification de la classe principale MCreator.
 * Inspiré de SQ-Nuclear (MIT, (c) 2026 SideQuestChris).
 */
public final class UraniumTechTree {
    private UraniumTechTree() {}

    public record Category(String id, String label, int color) {}

    public record TechSystem(String id, String label, int color, String iconItem, int tier) {}

    public record Ing(String itemId, int count) {}


    public record Recipe(String station, String stationItem, List<Ing> inputs, int out, int outMax, String note,
                         int gw, int gh, List<String> grid) {
        public Recipe(String station, String stationItem, List<Ing> inputs, int out, String note) {
            this(station, stationItem, inputs, out, 0, note, 0, 0, List.of());
        }
    }

    public record Drop(String itemId, int min, int max, int chance) {}

    public record Mob(String id, String name, String icon, String info, List<Drop> drops) {}

    public enum StatusFilter {
        ALL("all"),
        AVAILABLE("to do"),
        UNLOCKED("done");

        final String label;
        StatusFilter(String label) { this.label = label; }
    }

    public static final class TechTree {
        public static final String MODID = "uranium";

        // Ordre de progression : Metals (1) -> Thorium (2) -> Uranium (3) -> Plastics (4, UM-8) -> Radium (5) -> Polonium (6, UM-7) -> Plutonium (7)
        // Les colonnes des noeuds sont locales a chaque systeme ; off() ajoute le decalage pour aligner les systemes de gauche a droite.
        public static final TechSystem SYS_METALS    = new TechSystem("metals",    "Metals",    0xFF9AA4B0, "steel",                  1);
        public static final TechSystem SYS_THORIUM   = new TechSystem("thorium",   "Thorium",   0xFF4DA3FF, "thoriumboss_spawn_egg", 2);
        public static final TechSystem SYS_RADIUM    = new TechSystem("radium",    "Radium",    0xFF47E5A6, "radiferouscrystal", 5);
        public static final TechSystem SYS_URANIUM   = new TechSystem("uranium",   "Uranium",   0xFF7BE83A, "enricheduranium",   3);
        public static final TechSystem SYS_PLUTONIUM = new TechSystem("plutonium", "Plutonium", 0xFFFF6A4D, "plutoniumdioxide",  7);
        public static final TechSystem SYS_POLONIUM  = new TechSystem("polonium",  "Polonium",  0xFFB58CFF, "poloniumingot",     6);
        public static final TechSystem SYS_PLASTICS  = new TechSystem("plastics",  "Plastics",  0xFFE8B04A, "plasticsheet",      4);
        public static final List<TechSystem> SYSTEMS = List.of(SYS_METALS, SYS_THORIUM, SYS_URANIUM, SYS_PLASTICS, SYS_RADIUM, SYS_POLONIUM, SYS_PLUTONIUM);

        static final Category MINERAI    = new Category("ores",       "Ores",      0xFF2FC4B2);
        static final Category MATIERE    = new Category("materials",  "Materials", 0xFF6FCF3A);
        static final Category METAL      = new Category("metals",     "Metals",    0xFF9AA4B0);
        static final Category MACHINE    = new Category("machines",   "Machines",  0xFFE08A2B);
        static final Category ENERGIE    = new Category("energy",     "Energy",    0xFFF2D13B);
        static final Category FLUIDE     = new Category("fluids",     "Chemicals", 0xFF3AA0E0);
        static final Category NUCLEAIRE  = new Category("nuclear",    "Nuclear",   0xFFE0443A);
        static final Category EQUIPEMENT = new Category("gear",       "Gear",      0xFFA97BEA);

        static final List<Category> CATEGORIES =
                List.of(MINERAI, MATIERE, METAL, MACHINE, ENERGIE, FLUIDE, NUCLEAIRE, EQUIPEMENT);

        public static final Map<String, TechNode> BY_ID = new LinkedHashMap<>();
        private static final Map<String, List<Recipe>> MANUAL = new HashMap<>();
        /** Cases groupees (armes de melee et boucliers d'un metal) : noeud -> objets. En avoir un seul decouvre la case ; tous ont leur fiche. */
        static final Map<String, List<String>> GROUPS = new LinkedHashMap<>();
        /** Minerais qui lachent autre chose qu'eux-memes : ce qu'ils lachent suffit a decouvrir leur noeud. */
        static final Map<String, String> PROOF = Map.of("fluorite", "fluoride", "fluorite_deep", "fluoride", "zicron_ore", "zicron");
        /** Ce qu'une machine brule : [objet, ce que ca donne]. Affiche dans sa fiche, section FUEL. */
        static final Map<String, List<String[]>> FUELS = new HashMap<>();
        public static final List<Mob> MOBS = new ArrayList<>();
        /** Almanach : les boss d'abord (dans l'ordre de la progression), puis les mini-boss, puis le reste. */
        static final List<String> BOSSES = List.of("thoriumboss", "vaelkor", "bakel", "orlogar", "vesper", "demon_core", "uriel", "ylem"), MINI = List.of("turbine_warden", "dosimetrist", "glass_widow", "crucible", "spore_mother");

        static {
            // =========================================================================
            // SYSTÈME METALS (acier et plomb) : colonnes locales 0..3
            // SYSTÈME THORIUM (2026-12-08, ticket UM-2) : colonnes locales 0..9. Tous les noeuds non bonus sont obligatoires pour ouvrir Uranium.
            // =========================================================================
            auto("start", "enricheduranium", "Welcome", "Thanks for using our mod.", 0, 4, NUCLEAIRE, SYS_METALS);

            // Chaine du thorium (sans energie FE, c'est le palier d'avant l'uranium) :
            // minerai (Overworld) / sable de monazite -> broyeur -> concentre -> cuve de lixiviation (+ reactif)
            // -> solution purifiee -> sechoir de precipitation -> oxyde ThO2 -> four metallurgique (+ charbon) -> lingot.
            // Pas d'U-233 (demande de lolmoag : inutile).
            add("th_raw", "rawthorium", "Thorium ore", "The only ore of the mod found in the Overworld: stone from Y -16 to 80, deepslate below Y 0. Drops raw thorium.", 0, 2, MINERAI, SYS_THORIUM);
            bonus("th_monazite", "monazitesand", "Monazite sand", "Optional source, in the Wasteland: patches inside scorched sand. Grind it like raw thorium.", 0, 4, MINERAI, SYS_THORIUM);
            add("th_grinder", "thoriumgrinder", "Thorium grinder", "Grinds raw thorium or monazite sand into concentrate. No energy needed.", 1, 3, MACHINE, SYS_THORIUM, "th_raw", "cp_piston", "cp_motor");
            add("th_conc", "thoriumconcentrate", "Thorium concentrate", "Ground thorium mineral, ready to be leached.", 2, 3, MATIERE, SYS_THORIUM, "th_grinder");
            add("th_reagent", "leachingreagent", "Leaching reagent", "Glass bottle + gunpowder + bone meal + coal. Dissolves the concentrate.", 2, 5, FLUIDE, SYS_THORIUM, "th_conc");
            add("th_vat", "leachingvat", "Leaching vat", "Concentrate + reagent give a purified thorium solution.", 3, 4, MACHINE, SYS_THORIUM, "th_conc", "th_reagent");
            add("th_solution", "thoriumsolution", "Purified thorium solution", "Thorium dissolved and purified in the leaching vat.", 4, 4, FLUIDE, SYS_THORIUM, "th_vat");
            add("th_dryer", "precipitationdryer", "Precipitation dryer", "Precipitates and dries the solution into thorium oxide.", 5, 4, MACHINE, SYS_THORIUM, "th_solution");
            add("th_oxide", "thoriumoxide", "Thorium oxide", "ThO2 powder. Smelt it in the metallurgical furnace.", 6, 4, MATIERE, SYS_THORIUM, "th_dryer");
            add("th_furnace", "metallurgicalfurnace", "Metallurgical furnace", "Refines thorium oxide into ingots, burning coal or charcoal. Structure: 2 wide, 2 high, 1 deep.", 7, 4, MACHINE, SYS_THORIUM, "th_oxide");
            add("th_ingot", "thoriumingot", "Thorium ingot", "Stable intermediate metal. Makes the fusion beacon that calls Donar.", 8, 4, METAL, SYS_THORIUM, "th_furnace");
            add("th_block", "thoriumblock", "Block of thorium", "Storage block: 9 thorium ingots.", 9, 3, METAL, SYS_THORIUM, "th_ingot");
            add("ta_helmet", "thorium_armor_helmet", "Thorium helmet", "Three times netherite. Full set: 4 extra hearts.", 9, 5, EQUIPEMENT, SYS_THORIUM, "th_ingot");
            add("ta_chestplate", "thorium_armor_chestplate", "Thorium chestplate", "Three times netherite. Full set: 4 extra hearts.", 9, 6, EQUIPEMENT, SYS_THORIUM, "th_ingot");
            add("ta_leggings", "thorium_armor_leggings", "Thorium leggings", "Three times netherite. Full set: 4 extra hearts.", 9, 7, EQUIPEMENT, SYS_THORIUM, "th_ingot");
            add("ta_boots", "thorium_armor_boots", "Thorium boots", "Three times netherite. Full set: 4 extra hearts.", 9, 8, EQUIPEMENT, SYS_THORIUM, "th_ingot");

            // Boss du thorium : porte vers l'uranium depuis le 2026-12-27, invoque avec la balise de fusion. Donar remplace le lien Thorium-Uranium (2026-12-23, moteur : UraniumDonar).
            // 2026-12-29 : la porte du Wasteland s'ouvre des le thorium, parce que tous les boss y ont leur autel (UraniumGate, UraniumShrines).
            add("gt_frame", "gate_frame", "Wasteland gate frame", "23 of them make the frame of the Wasteland gate.", 8, 2, METAL, SYS_THORIUM, "th_ingot", "lead");
            add("mb_gate", "wasteland_gate", "Wasteland gate", "7 wide, 7 high. The core goes in the middle of the bottom row. Once open, walk through it: another gate waits on the other side.", 8, 1, NUCLEAIRE, SYS_THORIUM, "gt_frame");
            add("portal", "radioactivewasteland", "Wasteland igniter", "Strike a finished Wasteland gate with it: it opens for good. Every boss has a shrine over there.", 9, 1, NUCLEAIRE, SYS_THORIUM, "mb_gate");
            add("fusion_beacon", "fusion_beacon", "Fusion beacon", "Right click it in the Wasteland: it shows the way to the Broken Torus. Set it on the altar there to leave for Donar's torus, with everyone in the circle. You get it back if you lose.", 9, 2, NUCLEAIRE, SYS_THORIUM, "th_ingot", "portal");
            kill("thorium_boss", "thoriumboss_spawn_egg", "Donar", "The Thorium Thunderer, boss of this tier. Set a fusion beacon on the altar of the Broken Torus, in the Wasteland, and defeat him to unlock the uranium tier. Stand in front of a magnet when he throws his hammer: it sticks, and he pays for it. Three forms: the ceiling opens for the last one.", 10, 2, NUCLEAIRE, SYS_THORIUM, "thoriumboss", "fusion_beacon");
            bonus("donar_hammer", "donar_hammer", "Donar's hammer", "Dropped by Donar, one per player. Right click: calls lightning where you look.", 11, 1, EQUIPEMENT, SYS_THORIUM, "thorium_boss");

            // Branche Radium : Pechblende -> Poudre -> Séparateur -> Concentré -> Unité -> Cristalliseur
            
            add("pitch", "penchblende", "Pitchblende", "Radioactive mineral, sometimes found inside uranium ore. The crusher can grind it.", 1, 0, MATIERE, SYS_RADIUM, "gate_plastics");
            add("powder", "powderedfertilizedsoil", "Pitchblende powder", "Ground pitchblende.", 3, 0, MATIERE, SYS_RADIUM, "pitch", "crusher");
            add("splitter", "splitter", "Mineral separator", "Splits powder into concentrate and rock. Needs FE, heat and water. Structure: 3 wide, 2 high, 1 deep.", 4, 0, MACHINE, SYS_RADIUM, "powder");
            add("conc", "pitchblendeconcentrate", "Pitchblende concentrate", "Concentrated output of the mineral separator.", 5, 0, NUCLEAIRE, SYS_RADIUM, "splitter");
            add("rock", "rochesteril", "Rocky residue", "Mining waste. May still be slightly radioactive.", 5, 1, MATIERE, SYS_RADIUM, "splitter");

            add("closed", "closedindustrialprocessingunit", "Industrial processing unit", "Three jobs, 100 FE per tick: pitchblende concentrate gives radiferous concentrate, sand gives silicon, a validated capsule gives raw radium ore. Structure: 3 wide, 2 high, 2 deep.", 6, 0, MACHINE, SYS_RADIUM, "conc");
            add("radiferous_conc", "radiferousconcentrate", "Radiferous concentrate", "Pitchblende concentrate refined in the industrial processing unit.", 7, 0, NUCLEAIRE, SYS_RADIUM, "closed");
            add("silicon", "silicon", "Silicon", "Made from sand in the industrial processing unit.", 7, 1, MATIERE, SYS_RADIUM, "closed");
            add("ram", "random_acces_memory", "Random access memory", "Three DRAM chips between steel plates.", 8, 1, MATIERE, SYS_RADIUM, "st_dram");

            // Fioles & Cristallisation
            add("empty_vial", "emptyvial", "Empty vial", "Glass sample vial for chemical handling.", 4, 11, MATIERE, SYS_URANIUM, "thorium_boss");
            add("sterile_vial", "sterilized_water_vial", "Sterilized water vial", "Put a water vial in a furnace with coal (or any fuel): it comes out sterilized after 10 seconds. The brewing stand needs it, a plain water vial does not work.", 6, 1, FLUIDE, SYS_RADIUM, "water_vial");
            add("liquified_conc", "liquified_radiferouscencentrate", "Liquified radiferous concentrate", "Brewing stand: a sterilized water vial at the bottom, radiferous concentrate on top.", 7, 2, FLUIDE, SYS_RADIUM, "radiferous_conc", "sterile_vial");
            add("crystallizer", "crystallizer", "Crystallizer", "Grows crystalline compounds from processed materials. Structure: 1 wide, 3 high, 1 deep.", 6, 2, MACHINE, SYS_RADIUM, "conc", "closed");
            add("crystal_base", "crystaliserbase", "Crystallizer base", "Seed base consumed by the crystallizer. Found in the chests of the Wasteland, next to the empty capsules.", 7, 3, MATIERE, SYS_RADIUM, "crystallizer");
            add("radiferous_crystal", "radiferouscrystal", "Radiferous crystal", "Radioactive crystal grown from liquified concentrate.", 8, 2, NUCLEAIRE, SYS_RADIUM, "crystallizer", "liquified_conc", "crystal_base");

            // Encapsulation et analyse XRF des capsules
            add("encapsulating", "encapsulatingunit", "Encapsulating unit", "Seals a radiferous crystal inside an empty capsule. Needs FE. Structure: 2 wide, 1 high, 1 deep.", 9, 2, MACHINE, SYS_RADIUM, "radiferous_crystal");
            add("empty_capsule", "emptycapsule", "Empty capsule", "Hollow capsule that holds a radiferous crystal.", 9, 3, MATIERE, SYS_RADIUM, "encapsulating");
            add("rdiderous_capsule", "rdiderouscapsule", "Radiferous capsule", "Capsule sealed around a radiferous crystal. Not analysed yet.", 10, 2, NUCLEAIRE, SYS_RADIUM, "encapsulating", "empty_capsule");
            add("xrf", "xr_fanalyser", "XRF analyser", "Analyses radiferous capsules with X-ray fluorescence. Needs FE. Structure: 1 wide, 2 high, 1 deep.", 11, 2, MACHINE, SYS_RADIUM, "rdiderous_capsule");
            add("valid_capsule", "radiferouscapsuleanalysed", "Validated capsule", "Radiferous capsule that passed the XRF analysis.", 12, 1, NUCLEAIRE, SYS_RADIUM, "xrf");
            add("invalid_capsule", "invalidradiferouscapsule", "Invalid capsule", "Radiferous capsule that failed the XRF analysis.", 12, 3, MATIERE, SYS_RADIUM, "xrf");

            // Fin de la branche Radium : minerai de radium brut, puis chasse pour passer au Polonium (UM-7)
            add("pitch_ore", "rawradiumore", "Raw radium ore", "Put a validated capsule in the industrial processing unit: it gives raw radium ore. Next stop: the radium electrolyzer.", 13, 2, MINERAI, SYS_RADIUM, "valid_capsule");
            // Boss de fin du systeme Radium (2026-12-23) : Orlogar remplace le cerf cristallin. L'id du noeud ne change pas : la progression des joueurs est gardee.
            add("winding_key", "winding_key", "Winding key", "Use it to leave for Orlogar's clock. Everyone in the circle comes along. You get it back if you lose.", 13, 4, NUCLEAIRE, SYS_RADIUM, "pitch_ore");
            kill("gate_radium", "orlogar_spawn_egg", "Orlogar", "The Radium Clockmaker, boss of this tier. Set a winding key on the altar of the Stopped Clock, in the Wasteland, and defeat him to unlock the polonium tier. Three forms: the ceiling opens for the last one.", 14, 2, NUCLEAIRE, SYS_RADIUM, "orlogar", "winding_key");
            bonus("minute_hand", "minute_hand", "Orlogar's minute hand", "Dropped by Orlogar, one per player. Right click: stops time around you.", 15, 2, EQUIPEMENT, SYS_RADIUM, "gate_radium");
            bonus("stopped_watch", "stopped_watch", "Stopped watch", "Dropped by Orlogar, one per player. In its relic slot ({relics}), it undoes your death once every 5 minutes.", 14, 4, EQUIPEMENT, SYS_RADIUM, "gate_radium");
            add("ra_electrolyzer", "radiumelectrolyzer", "Radium electrolyzer", "Input: raw radium ore. Output: 1 radium ingot in 10 seconds, for 120 FE per tick. Electrolysis, the way radium metal was first isolated in 1910. Made in the shaper. Structure: 3 wide, 2 high, 1 deep.", 14, 1, MACHINE, SYS_RADIUM, "pitch_ore");
            add("ra_ingot", "radiumingot", "Radium ingot", "Comes out of the radium electrolyzer. Makes the radium armor and tools, and the isolated ingot.", 15, 1, METAL, SYS_RADIUM, "ra_electrolyzer");
            add("ra_isolated", "isolatedradiumingot", "Isolated radium ingot", "Smithing table: a lead ingot, the radium ingot, then another lead ingot.", 16, 1, METAL, SYS_RADIUM, "ra_ingot");
            bonus("ra_helmet", "radium_armor_helmet", "Radium helmet", "3.6 times netherite. Full set: 6 extra hearts, speed, night vision, no radiation.", 16, 3, EQUIPEMENT, SYS_RADIUM, "ra_ingot");
            bonus("ra_chestplate", "radium_armor_chestplate", "Radium chestplate", "3.6 times netherite. Full set: 6 extra hearts, speed, night vision, no radiation.", 16, 4, EQUIPEMENT, SYS_RADIUM, "ra_ingot");
            bonus("ra_leggings", "radium_armor_leggings", "Radium leggings", "3.6 times netherite. Full set: 6 extra hearts, speed, night vision, no radiation.", 16, 5, EQUIPEMENT, SYS_RADIUM, "ra_ingot");
            bonus("ra_boots", "radium_armor_boots", "Radium boots", "3.6 times netherite. Full set: 6 extra hearts, speed, night vision, no radiation.", 16, 6, EQUIPEMENT, SYS_RADIUM, "ra_ingot");
            bonus("rt_pickaxe", "radium_pickaxe", "Radium pickaxe", "Netherite-tier pickaxe.", 16, 7, EQUIPEMENT, SYS_RADIUM, "ra_ingot");
            bonus("rt_axe", "radium_axe", "Radium axe", "Radium axe.", 16, 8, EQUIPEMENT, SYS_RADIUM, "ra_ingot");
            bonus("rt_sword", "radium_sword", "Radium arms", "Every blade, polearm and shield made of radium. Cast any one of them at the weapon foundry to discover them all.", 16, 9, EQUIPEMENT, SYS_RADIUM, "ra_ingot");
            bonus("rt_shovel", "radium_shovel", "Radium shovel", "Radium shovel.", 16, 10, EQUIPEMENT, SYS_RADIUM, "ra_ingot");
            bonus("rt_hoe", "radium_hoe", "Radium hoe", "Radium hoe.", 16, 11, EQUIPEMENT, SYS_RADIUM, "ra_ingot");

            // Reseau de stockage (ticket UM-5, 2026-12-09) : branche bonus sous la RAM, ne bloque pas le Polonium.
            bonus("st_board", "motherboard", "Motherboard", "Main board of computers and of the storage controller.", 8, 5, MACHINE, SYS_RADIUM, "ram");
            add("st_dram", "dram", "DRAM", "Memory chip, made of engraved silicon. Also the core of the 1k storage cells.", 8, 0, MATIERE, SYS_RADIUM, "silicon");
            bonus("st_cpu", "centralunit", "Central unit", "Computing unit for big cells and the controller.", 9, 5, MACHINE, SYS_RADIUM, "st_board");
            bonus("st_controller", "storage_controller", "Storage controller", "Heart of the storage network. Feed it FE with a wire (8 FE/t + 4 to 8 per device).", 10, 5, MACHINE, SYS_RADIUM, "st_cpu", "st_dram");
            bonus("st_cable", "storage_cable", "Storage cable", "Links storage devices to the controller. Does not carry FE.", 10, 6, MATIERE, SYS_RADIUM, "st_controller");
            bonus("st_cell", "item_cell_1k", "1k item cell", "The 1k item cell: 1,024 bytes, 63 types. Bigger ones and fluid cells follow.", 11, 6, MATIERE, SYS_RADIUM, "st_controller");
            bonus("st_terminal", "storage_terminal", "Storage terminal", "Search (@mod, #tag), sort, take and store everything. Built-in 3x3 crafting grid fed by the network.", 12, 5, MACHINE, SYS_RADIUM, "st_controller");
            bonus("st_bus", "import_bus", "Import bus", "Pulls from the block it touches into the network, with filters. It drinks liquids too, if the network has a fluid cell.", 12, 6, MACHINE, SYS_RADIUM, "st_controller");
            bonus("st_workbench", "cell_workbench", "Cell workbench", "Partition a cell, add equal distribution or overflow void cards.", 12, 7, MACHINE, SYS_RADIUM, "st_cell");
            bonus("st_wireless", "wireless_access_point", "Wireless access", "Foot of the wireless relay. Range cards add up to 512 blocks each. Works alone; masts on top deploy its dish.", 13, 5, MACHINE, SYS_RADIUM, "st_terminal");
            bonus("st_mast", "relay_mast", "Relay mast", "Two on an access point, or three with base plates: the dish opens, and height no longer counts in the range.", 13, 9, METAL, SYS_RADIUM, "st_wireless");
            bonus("st_plate", "relay_base", "Relay base plate", "Eight around an access point with three masts. Storage cables connect to it.", 14, 9, METAL, SYS_RADIUM, "st_mast");
            // Autocraft (2026-12-17)
            bonus("st_pattern", "blank_pattern", "Crafting patterns", "Blank patterns hold one crafting recipe once encoded.", 13, 6, MATIERE, SYS_RADIUM, "st_terminal");
            bonus("st_encoder", "pattern_encoder", "Pattern encoder", "Ghost 3x3 grid: press Encode to write the recipe on a blank pattern.", 14, 6, MACHINE, SYS_RADIUM, "st_pattern");
            bonus("st_assembler", "crafting_assembler", "Crafting assembler", "Holds 9 patterns. Hold {craft} and click a craftable item in the terminal to autocraft it (sub-crafts included). Structure: 2 wide, 2 high, 1 deep.", 14, 7, MACHINE, SYS_RADIUM, "st_pattern");

            // Climatisation des salles informatiques (2026-12-23, moteur : UraniumClimate) : branche bonus sous le reseau de stockage.
            bonus("cl_outdoor", "climate_outdoor_unit", "Outdoor condensing unit", "Compressor, condenser and fans of an R32 circuit. Place it outside and feed it FE: it powers the whole circuit. If one room heats while another cools, the heat goes from one to the other for free. It works harder in hot weather, ices up when heating in the cold and then stops to melt the ice. In a closed room it heats that room.", 10, 8, MACHINE, SYS_RADIUM, "st_controller");
            bonus("cl_line", "refrigerant_line", "Refrigerant line", "Carries R32 between outdoor and indoor units. It can go through walls without opening the room. Long lines lose a little power.", 11, 9, MATIERE, SYS_RADIUM, "cl_outdoor");
            bonus("cl_indoor", "climate_indoor_unit", "Indoor climate unit", "Cools or heats a closed room to its set point. Between 18 and 26 C you heal, large machines run faster and crops grow faster. Furnaces, fires, lava and large machines warm the room. Eco saves power when nobody is there, turbo gets there faster, dry mode takes the water out of the air. Clean its filter now and then. Right click for its remote.", 11, 8, MACHINE, SYS_RADIUM, "cl_outdoor");
            bonus("cl_ceiling", "climate_ceiling_unit", "Ceiling climate unit", "45 kW, as much as three indoor units, for halls and greenhouses. Hangs under the ceiling and blows on four sides.", 13, 10, MACHINE, SYS_RADIUM, "cl_indoor");
            bonus("cl_scroll", "scroll_compressor", "Scroll compressor", "Four of them inside the climate plant.", 14, 8, ENERGIE, SYS_RADIUM, "cl_outdoor");
            bonus("cl_plant", "climate_plant_controller", "Climate plant", "5 wide, 4 high, 5 deep. 240 kW of cooling or heating on one R32 circuit, as much as 8 outdoor units.", 14, 10, MACHINE, SYS_RADIUM, "cl_scroll");
            bonus("cl_panel", "climate_panel", "Climate control panel", "Rooms, R32 circuits, power, temperature history and alarms. Also in the storage terminal.", 12, 8, MACHINE, SYS_RADIUM, "cl_indoor");
            bonus("cl_remote", "climate_remote", "Climate remote", "Right click an indoor unit to pair it, then control that unit from 48 blocks away.", 12, 9, EQUIPEMENT, SYS_RADIUM, "cl_indoor");
            bonus("cl_rack", "server_rack", "Compute rack", "Put computer CPUs, GPUs and RAM in it and pick its job: autocrafting, RAID rebuilding, disk repair or faster machines. With a CPU it crafts patterns by itself. It gets hot. Structure: 1 wide, 2 high, 1 deep.", 13, 8, MACHINE, SYS_RADIUM, "cl_indoor");

            // Portail Wasteland
            bonus("critical_eye", "critical_eye", "Critical eye", "Right click it in the Wasteland: it looks toward the nearest gate to Ground Zero. In reactor, laboratory and military chests, or crafted.", 2, 6, EQUIPEMENT, SYS_RADIUM, "portal");

            // =========================================================================
            // 3. SYSTÈME URANIUM (rangées 6..18, colonnes 1..11)
            // =========================================================================
            // Minerais de base (colonne 1)
            add("raw", "rawuranium", "Raw uranium ore", "Wasteland ore: stone, from Y 0 to 56.", 1, 7, MINERAI, SYS_URANIUM, "thorium_boss");
            add("raw_deep", "rawuranium_deepslate", "Deepslate uranium ore", "Wasteland ore: deepslate, below Y 0.", 1, 8, MINERAI, SYS_URANIUM, "thorium_boss");
            add("fluorite", "fluorite_ore", "Fluorite ore", "Wasteland ore: stone, from Y 0 to 60. Drops fluoride.", 1, 10, MINERAI, SYS_URANIUM, "thorium_boss");
            add("fluorite_deep", "deepslate_fluorite_ore", "Deepslate fluorite ore", "Wasteland ore: deepslate, below Y 0.", 1, 11, MINERAI, SYS_URANIUM, "thorium_boss");
            add("leadore", "leadore", "Lead ore", "Wasteland ore: stone, from Y -16 to 72. The easy way to get lead.", 1, 13, MINERAI, SYS_URANIUM, "thorium_boss");
            add("steel", "steel", "Steel", "Strong alloy.", 1, 3, METAL, SYS_METALS, "start");
            add("zicron_ore", "zicron_ore", "Zicron ore", "Wasteland ore: stone, from Y 0 to 56. Source of raw zirconium.", 1, 17, MINERAI, SYS_URANIUM, "thorium_boss");
            add("solar", "solarpanel", "Solar panel", "Begin renewable energy.", 1, 18, ENERGIE, SYS_URANIUM, "thorium_boss", "cp_circuit", "cp_capacitor");

            // Traitement Uranium -> Yellowcake -> UF6 (rangées 7..8)
            add("crusher", "crusher", "Crusher", "Crushes raw uranium ore. Structure: 1 wide, 2 high, 1 deep.", 2, 7, MACHINE, SYS_URANIUM, "raw", "raw_deep");
            add("crushed", "cruched_rawuranium", "Crushed uranium", "Output of the crusher.", 3, 7, MATIERE, SYS_URANIUM, "crusher");
            add("sulfuric", "sulfuricacid_bucket", "Sulfuric acid", "Corrosive liquid bucket used to treat crushed uranium.", 3, 8, FLUIDE, SYS_URANIUM, "thorium_boss");
            add("yellowcake", "yellowcake", "Yellowcake", "Crushed uranium treated with sulfuric acid.", 4, 7, MATIERE, SYS_URANIUM, "crushed", "sulfuric");

            // Fluor & UF6 (rangées 10..11)
            add("fluoride", "fluoride", "Fluoride", "Found in fluorite ore.", 2, 10, MATIERE, SYS_URANIUM, "fluorite", "fluorite_deep");
            add("fluor", "fluor", "Fluor", "Gas drawn from fluoride in a brewing stand, kept in a vial.", 3, 10, MATIERE, SYS_URANIUM, "fluoride", "empty_vial");
            add("hexa", "uraniumhexafluoride", "Uranium hexafluoride", "Yellowcake + fluor, ready to enrich.", 5, 8, NUCLEAIRE, SYS_URANIUM, "yellowcake", "fluor");

            // Énergie & Réseau (rangée 18)
            add("cable", "heavy_wire", "Heavy wire", "160 A: about 1,900 FE per tick at 120 V, with four times less loss than copper wire.", 2, 18, ENERGIE, SYS_URANIUM, "solar");
            bonus("el_breaker", "circuit_breaker", "Circuit breaker", "Opens before the wires burn. Set it from 15 to 400 A, reset it by hand.", 2, 19, ENERGIE, SYS_URANIUM, "cable");
            bonus("el_insulator", "high_voltage_insulator", "High voltage insulator", "A connector that holds 12,000 V.", 4, 19, ENERGIE, SYS_URANIUM, "cable");
            bonus("el_crossarm", "pole_crossarm", "Pole crossarm", "Two separate lines on one pole.", 3, 19, ENERGIE, SYS_URANIUM, "el_insulator");
            add("el_hv", "high_voltage_wire", "High voltage wire", "At 2,400 V, the same power needs 20 times less current: up to 24,000 FE per tick over 64 blocks.", 5, 18, ENERGIE, SYS_URANIUM, "cable");
            add("el_trafo", "transformer", "Transformer", "Turns 120 V into 2,400 V, or back. Reactors, turbines, pylons and big machines work at 2,400 V, all others at 120 V.", 6, 18, ENERGIE, SYS_URANIUM, "el_hv");
            bonus("el_heavy", "heavy_transformer", "Heavy transformer", "Twelve times the power of a transformer, half its losses.", 6, 19, ENERGIE, SYS_URANIUM, "el_trafo", "cp_control");
            add("battery", "grossebatterie", "Heavy battery", "Stores a large amount of energy.", 3, 18, ENERGIE, SYS_URANIUM, "cable");
            add("wind", "windturbine", "Wind turbine base", "The foot of the wind turbine: the wire starts here. Alone, it gives nothing.", 4, 18, ENERGIE, SYS_URANIUM, "cable");
            add("wd_mast", "wind_mast", "Wind turbine mast", "Stack 3 to 12 of them on the base. The more there are, the more it gives.", 5, 17, ENERGIE, SYS_URANIUM, "wind");
            add("wd_rotor", "wind_rotor", "Wind rotor", "On top of the masts. 4 masts give up to 12 FE per tick, 24 in a storm; 12 masts give three times more.", 6, 17, ENERGIE, SYS_URANIUM, "wd_mast");
            add("processor", "prossesor", "Processor", "Electronic control component.", 3, 17, MACHINE, SYS_URANIUM, "cable", "steel", "cp_engraved");

            // Plomb, Zicronium & Refroidissement (rangées 13..16)
            add("lead", "lingotdeplomb", "Lead ingot", "Thorium slowly decays into lead: smelt raw thorium from the Overworld. In the Wasteland, lead ore gives it too.", 2, 0, METAL, SYS_METALS, "start");
            add("nugget", "pepitedeplomb", "Lead nugget", "Small piece of lead.", 3, 0, METAL, SYS_METALS, "lead");
            add("lead_block", "blockdeplomb", "Lead block", "Compact block of lead ingots.", 3, 1, METAL, SYS_METALS, "lead");
            add("concrete", "reinforcedconcrete", "Reinforced concrete", "Reactor shielding.", 4, 13, METAL, SYS_URANIUM, "lead");

            // 2026-12-27 : descendu dans les metaux, en bonus. Le piston hydraulique et le dissipateur des machines du thorium en ont besoin.
            add("coolantpipe", "coolantpipe", "Coolant pipe", "Carries coolant to the reactor. Also a part of hydraulic pistons and heat sinks.", 3, 4, MATIERE, SYS_METALS, "shaper");
            add("waterpump", "waterpump", "Water pump", "Pumps water for cooling.", 2, 16, MACHINE, SYS_URANIUM, "steel");
            add("water_vial", "watervial", "Water vial", "Vial filled with water.", 5, 11, FLUIDE, SYS_URANIUM, "empty_vial", "waterpump");
            // 2026-12-22 : la Faconneuse fabrique toutes les machines ; elle manquait dans l'arbre.
            add("shaper", "shaper", "Shaper", "5x5 crafting machine: the machines of the mod are made in it. Runs on FE; feed it coal by hand to start. Structure: 1 wide, 2 high, 1 deep.", 2, 4, MACHINE, SYS_METALS, "steel");
            add("hammer", "steel_hammer", "Steel hammer", "Used to press pellets.", 3, 3, EQUIPEMENT, SYS_METALS, "steel", "lead");

            add("zicron", "zicron", "Zicron", "Raw zirconium.", 2, 17, MATIERE, SYS_URANIUM, "zicron_ore");
            add("zicronium", "zicronium", "Zicronium", "Cladding for fuel rods.", 3, 16, METAL, SYS_URANIUM, "zicron");

            // Centrifugeuse, Enrichissement, Réacteur & Déchets (colonnes 6..11)
            add("centrifuge", "centrifuge", "Centrifuge", "Separates enriched from depleted uranium. Structure: 2 wide, 2 high, 1 deep.", 6, 8, MACHINE, SYS_URANIUM, "hexa", "cable", "cp_control");
            add("enriched", "enricheduranium", "Enriched uranium", "Fissile uranium.", 7, 9, NUCLEAIRE, SYS_URANIUM, "centrifuge");
            add("depleted", "depleteduranium", "Depleted uranium", "Dense by-product of enrichment.", 7, 6, NUCLEAIRE, SYS_URANIUM, "centrifuge");

            add("pellet", "uraniumpellet", "Uranium pellet", "Pressed enriched uranium.", 8, 10, NUCLEAIRE, SYS_URANIUM, "enriched", "hammer");
            add("fuelrod", "fuelrod", "Fuel rod", "Pellets in a zicronium cladding.", 9, 11, NUCLEAIRE, SYS_URANIUM, "pellet", "zicronium");
            add("reactor", "reactor", "Fission reactor", "5 wide, 5 high, 5 deep: concrete floor, casings, three fuel channels in the center and a control rod drive in the roof. This block is its controller, on the floor in the middle of the front face.", 10, 12, NUCLEAIRE, SYS_URANIUM, "fuelrod", "concrete");
            // 2026-12-28 : le reacteur est une structure ; ses pieces sont des bonus, pour ne pas reculer les parties deja avancees
            add("rc_casing", "reactor_casing", "Reactor casing", "Walls and roof of the fission reactor: 72 of them. Turbine glass works too.", 7, 13, METAL, SYS_URANIUM, "concrete");
            add("rc_channel", "fuel_channel", "Fuel channel", "Three of them, one on another, in the center of the fission reactor.", 8, 13, NUCLEAIRE, SYS_URANIUM, "zicronium");
            add("rc_drive", "control_rod_drive", "Control rod drive", "Middle of the roof of the fission reactor. The rods rise with the power.", 9, 13, MACHINE, SYS_URANIUM, "cp_control");
            add("spent", "spentfuelrod", "Spent fuel rod", "Waste from the reactor. Inside, uranium 238 caught neutrons, became U-239, then Np-239, then plutonium 239.", 11, 11, NUCLEAIRE, SYS_URANIUM, "reactor");

            // Boss de fin du systeme Uranium (2026-12-22) : Vaelkor remplace le poisson-chat. L'id du noeud ne change pas : la progression des joueurs est gardee.
            add("meltdown_sigil", "meltdown_sigil", "Meltdown sigil", "Use it to leave for Vaelkor's vault. Everyone in the circle comes along. You get it back if you lose.", 11, 13, NUCLEAIRE, SYS_URANIUM, "spent");
            kill("gate_uranium", "vaelkor_spawn_egg", "Vaelkor, the Meltdown Knight", "Boss. Set a meltdown sigil on the altar of the Molten Bastion, in the Wasteland, and defeat him to unlock the plastics tier. Three forms: the ceiling opens for the last one.", 12, 11, NUCLEAIRE, SYS_URANIUM, "vaelkor", "meltdown_sigil");
            bonus("vaelkor_sword", "vaelkor_greatsword", "Vaelkor's greatsword", "Dropped by Vaelkor, one per player. Right click: corium wave.", 12, 9, EQUIPEMENT, SYS_URANIUM, "gate_uranium");
            // 2026-12-25 : turbine a vapeur et securite du reacteur (moteur : UraniumReactor)
            add("tb_duct", "steam_duct", "Steam duct", "Carries steam from any side of the reactor to a turbine. Up to 256 ducts.", 9, 14, ENERGIE, SYS_URANIUM, "reactor");
            add("tb_casing", "turbine_casing", "Turbine casing", "Shell of the steam turbine, a 3 x 3 x 5 machine. Turbine glass works too.", 10, 14, METAL, SYS_URANIUM, "reactor");
            add("tb_rotor", "turbine_rotor", "Turbine rotor", "Three of them in a line, in the middle of the turbine.", 11, 14, ENERGIE, SYS_URANIUM, "tb_casing");
            add("tb_controller", "turbine_controller", "Steam turbine", "Center of the front face. Right click: it tells you which block is missing. One reactor + one turbine = about 1 900 FE/t.", 12, 15, MACHINE, SYS_URANIUM, "tb_rotor");
            add("tb_inlet", "turbine_inlet", "Steam inlet", "Center of the back face. Link it to the reactor with steam ducts.", 9, 15, ENERGIE, SYS_URANIUM, "tb_duct");
            add("tb_condenser", "turbine_condenser", "Turbine condenser", "In place of a casing. Give it water with coolant pipes, or the turbine runs at 35%.", 10, 15, FLUIDE, SYS_URANIUM, "tb_casing");
            add("tb_port", "turbine_power_port", "Turbine power port", "In place of a casing. Its terminal gives 2,400 V: link it with high voltage wire.", 11, 15, ENERGIE, SYS_URANIUM, "tb_casing");
            bonus("rc_alarm", "reactor_alarm", "Reactor alarm", "Rings above 75% heat. Within 16 blocks of a reactor, it unlocks auto-SCRAM.", 10, 17, ENERGIE, SYS_URANIUM, "reactor");
            bonus("rc_monitor", "reactor_monitor", "Reactor monitor", "The control room from a distance: every reactor within 64 blocks.", 11, 17, MACHINE, SYS_URANIUM, "rc_alarm");
            bonus("waste_cask", "waste_cask", "Waste cask", "Holds nuclear waste, but wears out: put it below Y 0 with concrete or lead around it. In a plain chest, waste irradiates you.", 12, 13, NUCLEAIRE, SYS_URANIUM, "spent");

            // Outils & Armures Uranium appauvri (colonne 8, rangées 4..8)
            add("u_pickaxe", "uranium_pickaxe", "Uranium pickaxe", "Uranium pickaxe.", 8, 4, EQUIPEMENT, SYS_URANIUM, "depleted");
            add("u_axe", "uranium_axe", "Uranium axe", "Uranium axe.", 8, 5, EQUIPEMENT, SYS_URANIUM, "depleted");
            add("u_sword", "uranium_sword", "Uranium arms", "Every blade, polearm and shield made of uranium. Cast any one of them at the weapon foundry to discover them all.", 8, 6, EQUIPEMENT, SYS_URANIUM, "depleted");
            add("u_shovel", "uranium_shovel", "Uranium shovel", "Uranium shovel.", 8, 7, EQUIPEMENT, SYS_URANIUM, "depleted");
            add("u_hoe", "uranium_hoe", "Uranium hoe", "Uranium hoe.", 8, 8, EQUIPEMENT, SYS_URANIUM, "depleted");

            // Armures Uranium (colonne 8, rangées 14..17)

            // Uranium isolé & Armures isolées (colonnes 8..9, rangées 9..13)
            add("insulated", "insulateduranium", "Insulated uranium", "Shielded uranium. Cast it into insulated armor at the casting booth, into arms and tools at the weapon foundry.", 8, 9, MATIERE, SYS_URANIUM, "enriched");
            add("ia_helmet", "enriched_uranium_armor_armor_helmet", "Insulated helmet", "3.3 times netherite. Every piece has its own powers.", 10, 8, EQUIPEMENT, SYS_URANIUM, "insulated");
            add("ia_chestplate", "enriched_uranium_armor_armor_chestplate", "Insulated chestplate", "3.3 times netherite. Every piece has its own powers.", 10, 9, EQUIPEMENT, SYS_URANIUM, "insulated");
            add("ia_leggings", "enriched_uranium_armor_armor_leggings", "Insulated leggings", "3.3 times netherite. Every piece has its own powers.", 10, 10, EQUIPEMENT, SYS_URANIUM, "insulated");
            add("ia_boots", "enriched_uranium_armor_armor_boots", "Insulated boots", "3.3 times netherite. Every piece has its own powers.", 10, 11, EQUIPEMENT, SYS_URANIUM, "insulated");

            // =========================================================================
            // SYSTEME PLASTICS (ticket UM-8, 2026-12-14) : colonnes locales 0..10, entre Uranium et Radium.
            // Chaine reelle des sables bitumineux : extraction a l'eau chaude -> bitume -> distillation -> naphta
            // -> vapocraquage -> ethylene -> polymerisation (catalyseur Ziegler-Natta) -> granules de PE -> feuille.
            // La combinaison anti-radiation et le compteur Geiger servent avec UraniumRadiation.java.
            // =========================================================================
            add("pl_oilsand", "oilsand", "Oil sand", "Sand soaked with bitumen, in the scorched sand of the Wasteland, from Y 45 to 100. Dig it with a shovel.", 0, 10, MINERAI, SYS_PLASTICS, "gate_uranium");
            add("pl_extractor", "hotwaterextractor", "Hot water extractor", "Washes oil sand with hot water: bitumen floats, clean sand comes back. Needs FE. Structure: 3 wide, 2 high, 1 deep.", 1, 8, MACHINE, SYS_PLASTICS, "pl_oilsand", "cable");
            add("pl_bitumen", "bitumen", "Bitumen", "Heavy, sticky crude extracted from oil sand.", 2, 10, MATIERE, SYS_PLASTICS, "pl_extractor");
            add("pl_column", "distillationcolumn", "Distillation column", "Splits bitumen by boiling point: light naphtha on top, heavy residue at the bottom. Needs FE. Structure: 1 wide, 6 high, 1 deep.", 3, 8, MACHINE, SYS_PLASTICS, "pl_bitumen");
            add("pl_naphtha", "naphtha", "Naphtha", "Light petroleum cut, feedstock of the steam cracker.", 4, 10, FLUIDE, SYS_PLASTICS, "pl_column");
            add("pl_residue", "heavyresidue", "Heavy residue", "Bottom of the column. Mixed with gravel and sand it makes asphalt.", 4, 12, MATIERE, SYS_PLASTICS, "pl_column");
            bonus("pl_asphalt", "asphalt", "Asphalt", "Road block: you walk 30% faster on it. 4 residue + 4 gravel + 1 sand = 8.", 5, 12, MATIERE, SYS_PLASTICS, "pl_residue");
            add("pl_cracker", "steamcracker", "Steam cracker", "Cracks naphtha with steam (a water vial) at about 850 C into ethylene. Needs a lot of FE. Structure: 3 wide, 3 high, 2 deep.", 5, 8, MACHINE, SYS_PLASTICS, "pl_naphtha", "water_vial");
            add("pl_ethylene", "ethylene", "Ethylene", "C2H4 gas in a canister, the monomer of polyethylene.", 6, 10, FLUIDE, SYS_PLASTICS, "pl_cracker");
            add("pl_catalyst", "polymerizationcatalyst", "Ziegler-Natta catalyst", "Iron ingot + redstone + quartz + coal (shapeless, gives 2).", 7, 12, MATIERE, SYS_PLASTICS, "pl_ethylene");
            add("pl_reactor", "polymerizationreactor", "Polymerization reactor", "Ethylene + catalyst give 4 polyethylene pellets. Needs FE. Structure: 3 wide, 3 high, 3 deep.", 8, 8, MACHINE, SYS_PLASTICS, "pl_ethylene", "pl_catalyst");
            add("pl_pellets", "pepellets", "Polyethylene pellets", "Raw plastic. Melt them in a furnace.", 9, 10, MATIERE, SYS_PLASTICS, "pl_reactor");
            add("pl_sheet", "plasticsheet", "Plastic sheet", "Smelted polyethylene. Makes the hazmat suit, the Geiger counter and the master mold.", 10, 10, MATIERE, SYS_PLASTICS, "pl_pellets");
            bonus("pl_block", "plasticblock", "Plastic block", "Decoration: 4 plastic sheets.", 11, 8, MATIERE, SYS_PLASTICS, "pl_sheet");
            add("hz_helmet", "hazmat_suit_helmet", "Hazmat mask", "Each hazmat piece blocks 25% of radiation; the full suit blocks all of it.", 11, 9, EQUIPEMENT, SYS_PLASTICS, "pl_sheet");
            add("hz_chestplate", "hazmat_suit_chestplate", "Hazmat suit", "Each hazmat piece blocks 25% of radiation; the full suit blocks all of it.", 11, 10, EQUIPEMENT, SYS_PLASTICS, "pl_sheet");
            add("hz_leggings", "hazmat_suit_leggings", "Hazmat trousers", "Each hazmat piece blocks 25% of radiation; the full suit blocks all of it.", 11, 11, EQUIPEMENT, SYS_PLASTICS, "pl_sheet");
            add("hz_boots", "hazmat_suit_boots", "Hazmat boots", "Each hazmat piece blocks 25% of radiation; the full suit blocks all of it.", 11, 12, EQUIPEMENT, SYS_PLASTICS, "pl_sheet");
            add("pl_geiger", "geigercounter", "Geiger counter", "Hold it to read radiation (rad/s) and your dose. Radioactive items, running reactors and the wasteland irradiate you.", 11, 14, EQUIPEMENT, SYS_PLASTICS, "pl_sheet", "processor");
            // Boss des plastiques (2026-12-28) : Bakel, porte vers le radium.
            add("master_mold", "master_mold", "Master mold", "Use it to leave for Bakel's casting hall. Everyone in the circle comes along. You get it back if you lose.", 13, 9, NUCLEAIRE, SYS_PLASTICS, "pl_sheet");
            kill("gate_plastics", "bakel_spawn_egg", "Bakel, the Molten Colossus", "Boss. Set a master mold on the altar of the Dead Plastic Works, in the Wasteland, and defeat it to unlock the radium tier. Lure it into the blue circles: the cold makes it brittle. Three forms: the ceiling opens for the last one.", 14, 10, NUCLEAIRE, SYS_PLASTICS, "bakel", "master_mold");
            bonus("polymer_maul", "polymer_maul", "Bakel's press-maul", "Dropped by Bakel, one per player. Right click: a ring of resin that hits and glues everything around.", 14, 8, EQUIPEMENT, SYS_PLASTICS, "gate_plastics");
            bonus("md_iodine", "iodine_tablets", "Iodine tablets", "Dose -150 at once, and half the radiation for 2 minutes. Made from dried kelp.", 9, 14, EQUIPEMENT, SYS_PLASTICS, "pl_sheet");
            bonus("md_dosimeter", "dosimeter", "Dosimeter", "Works from your inventory: shows your dose on screen and beeps when it gets serious.", 10, 14, EQUIPEMENT, SYS_PLASTICS, "pl_geiger");
            bonus("md_shower", "decontamination_shower", "Decontamination shower", "A casing on the floor, two empty blocks, and the head on top. Pipe water into it: it washes 20 dose per second. Structure: 1 wide, 4 high, 1 deep.", 8, 14, FLUIDE, SYS_PLASTICS, "pl_sheet");

            // =========================================================================
            // SYSTEME POLONIUM (ticket UM-7, 2026-12-13) : colonnes locales 0..12, entre Radium et Plutonium.
            // Chaine reelle : bismuth 209 irradie (n,gamma) -> Bi-210 -> Po-210, dissolution nitrique,
            // depot spontane sur cuivre, puis sublimation sous vide. Tous les noeuds non bonus ouvrent le Plutonium.
            // =========================================================================
            add("po_ore", "rawbismuth", "Bismuthinite ore", "Wasteland ore (Bi2S3), stone and deepslate from Y -48 to 40. Drops raw bismuth. Iron pickaxe.", 0, 4, MINERAI, SYS_POLONIUM, "gate_radium");
            add("po_bismuth", "bismuthingot", "Bismuth ingot", "Smelt raw bismuth in a furnace. Bismuth 209 is the starting material of polonium.", 1, 4, METAL, SYS_POLONIUM, "po_ore");
            add("po_target", "bismuthtarget", "Bismuth target", "4 bismuth ingots sealed in 5 steel (crafting, gives 2). Ready to be irradiated.", 2, 4, NUCLEAIRE, SYS_POLONIUM, "po_bismuth", "steel");
            add("po_channel", "irradiationchannel", "Irradiation channel", "Place it against a running reactor: its neutrons turn Bi-209 into Bi-210, which decays into Po-210. No FE. Structure: 1 wide, 1 high, 3 deep.", 3, 2, MACHINE, SYS_POLONIUM, "po_target", "reactor");
            add("po_irradiated", "irradiatedtarget", "Irradiated target", "Bismuth target holding a trace of polonium 210.", 4, 4, NUCLEAIRE, SYS_POLONIUM, "po_channel");
            add("nitric", "nitricacid", "Nitric acid", "Dissolves irradiated targets here, and spent fuel later (PUREX).", 4, 6, FLUIDE, SYS_POLONIUM, "gate_radium");
            add("po_dissolver", "poloniumdissolver", "Target dissolver", "Dissolves the irradiated target in nitric acid. Needs FE. Structure: 1 wide, 2 high, 2 deep.", 5, 2, MACHINE, SYS_POLONIUM, "po_irradiated", "nitric");
            add("po_nitrate", "poloniumnitrate", "Bismuth-polonium nitrate", "Bismuth and polonium dissolved together.", 6, 4, FLUIDE, SYS_POLONIUM, "po_dissolver");
            add("po_cell", "depositioncell", "Deposition cell", "Polonium plates itself onto a copper ingot from the solution (spontaneous deposition). Needs FE. Structure: 2 wide, 2 high, 1 deep.", 7, 2, MACHINE, SYS_POLONIUM, "po_nitrate");
            add("po_plated", "poloniumplatedcopper", "Polonium-plated copper", "Copper ingot covered with a thin polonium film.", 8, 4, MATIERE, SYS_POLONIUM, "po_cell");
            add("po_furnace", "sublimationfurnace", "Vacuum sublimation furnace", "Heats the plated copper under vacuum: polonium evaporates and condenses as metal. The copper comes back. Structure: 1 wide, 3 high, 1 deep.", 9, 2, MACHINE, SYS_POLONIUM, "po_plated");
            add("po_ingot", "poloniumingot", "Polonium ingot", "Po-210 metal, warm and glowing from its own alpha decay. Makes the masked invitation that calls Vesper.", 10, 4, METAL, SYS_POLONIUM, "po_furnace");
            add("po_block", "poloniumblock", "Block of polonium", "Storage block: 9 polonium ingots.", 11, 2, METAL, SYS_POLONIUM, "po_ingot");
            add("pa_helmet", "polonium_armor_helmet", "Polonium helmet", "Four times netherite. Full set: 8 extra hearts, speed, resistance, no radiation.", 11, 3, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
            add("pa_chestplate", "polonium_armor_chestplate", "Polonium chestplate", "Four times netherite. Full set: 8 extra hearts, speed, resistance, no radiation.", 11, 4, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
            add("pa_leggings", "polonium_armor_leggings", "Polonium leggings", "Four times netherite. Full set: 8 extra hearts, speed, resistance, no radiation.", 11, 5, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
            add("pa_boots", "polonium_armor_boots", "Polonium boots", "Four times netherite. Full set: 8 extra hearts, speed, resistance, no radiation.", 11, 6, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
            bonus("pt_pickaxe", "polonium_pickaxe", "Polonium pickaxe", "Netherite-tier pickaxe.", 11, 8, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
            bonus("pt_axe", "polonium_axe", "Polonium axe", "Polonium axe.", 11, 9, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
            bonus("pt_sword", "polonium_sword", "Polonium arms", "Every blade, polearm and shield made of polonium. Cast any one of them at the weapon foundry to discover them all.", 11, 10, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
            bonus("pt_shovel", "polonium_shovel", "Polonium shovel", "Polonium shovel.", 11, 11, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
            bonus("pt_hoe", "polonium_hoe", "Polonium hoe", "Polonium hoe.", 11, 12, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
            // Boss du Polonium (2026-12-23) : Vesper, porte vers le plutonium depuis le 2026-12-27.
            add("masked_invitation", "masked_invitation", "Masked invitation", "Use it to leave for Vesper's salon. Everyone in the circle comes along. You get it back if you lose.", 9, 6, NUCLEAIRE, SYS_POLONIUM, "po_ingot");
            kill("vesper", "vesper_spawn_egg", "Vesper", "The Silent Dose, boss of this tier. Set a masked invitation on the altar of the Masked Theatre, in the Wasteland, and defeat her to unlock the plutonium tier. Watch your dose, and step into the green circles to drink the antidote. Three forms: the ceiling opens for the last one.", 9, 8, NUCLEAIRE, SYS_POLONIUM, "vesper", "masked_invitation");
            bonus("vesper_needle", "vesper_needle", "Vesper's needle", "Dropped by Vesper, one per player. Right click: vanish; your next hit is a backstab.", 8, 10, EQUIPEMENT, SYS_POLONIUM, "vesper");
            bonus("antidote_charm", "antidote_charm", "Antidote charm", "Dropped by Vesper, one per player. In its relic slot ({relics}): no poison, no wither, and radiation slowly leaves you.", 10, 10, EQUIPEMENT, SYS_POLONIUM, "vesper");

            // =========================================================================
            // 5. SYSTÈME PLUTONIUM (colonnes 12..23, rangées 7..14)
            // =========================================================================
            add("cooling_pool", "coolingpool", "Cooling pool", "Cools spent fuel rods in water. Structure: 3 wide, 2 high, 4 deep.", 12, 8, MACHINE, SYS_PLUTONIUM, "spent", "vesper");
            add("cooled", "cooledspentfuelrod", "Cooled spent fuel rod", "Left to decay in a cooling pool.", 13, 8, NUCLEAIRE, SYS_PLUTONIUM, "cooling_pool");

            add("tbp", "tbpsolvent", "TBP solvent", "Tributyl phosphate in kerosene. Separates uranium, plutonium and waste.", 12, 11, FLUIDE, SYS_PLUTONIUM, "spent", "vesper");
            add("oxalic", "oxalicacid", "Oxalic acid", "Precipitates plutonium as oxalate.", 12, 12, FLUIDE, SYS_PLUTONIUM, "spent", "vesper");

            add("reprocessing", "reprocessingplant", "Reprocessing plant", "PUREX: rod + nitric acid + TBP give plutonium, uranium and waste. Structure: 5 wide, 3 high, 4 deep.", 14, 10, MACHINE, SYS_PLUTONIUM, "cooled", "nitric", "tbp");
            add("nitrate", "plutoniumnitrate", "Plutonium nitrate", "Raw plutonium solution from the PUREX process. It still holds traces of fission products: purify it.", 15, 11, NUCLEAIRE, SYS_PLUTONIUM, "reprocessing");
            add("waste", "fissionwaste", "Fission waste", "Highly radioactive.", 15, 9, NUCLEAIRE, SYS_PLUTONIUM, "reprocessing");
            bonus("vitrifier", "vitrifier", "Vitrifier", "Melts fission waste into glass. Glass waste is ten times weaker and never wears a cask out. Needs FE. Structure: 3 wide, 2 high, 2 deep.", 16, 8, MACHINE, SYS_PLUTONIUM, "waste");
            bonus("vitrified", "vitrified_waste", "Vitrified waste", "Waste locked in glass: the real way to store it for good.", 17, 8, NUCLEAIRE, SYS_PLUTONIUM, "vitrifier");

            // 2026-12-23 : purification, fabrication du MOX et lingot (chaine complete demandee par Paul)
            add("pu_purifier", "plutoniumpurifier", "Plutonium purifier", "Removes the last fission products from the plutonium nitrate. Needs FE. Structure: 2 wide, 3 high, 1 deep.", 16, 11, MACHINE, SYS_PLUTONIUM, "nitrate");
            add("pu_purified", "purifiedplutonium", "Purified plutonium compound", "Clean plutonium, ready for the calcination furnace.", 17, 11, NUCLEAIRE, SYS_PLUTONIUM, "pu_purifier");
            add("calcination", "calcinationfurnace", "Calcination furnace", "Calcines the purified plutonium compound with oxalic acid. Structure: 2 wide, 2 high, 2 deep.", 18, 11, MACHINE, SYS_PLUTONIUM, "pu_purified", "oxalic");
            add("dioxide", "plutoniumdioxide", "Plutonium dioxide", "PuO2 powder. For MOX fuel, cores and the endgame component.", 19, 11, NUCLEAIRE, SYS_PLUTONIUM, "calcination");
            add("uo2", "uraniumdioxide", "Uranium dioxide", "UO2 powder. Smelt the depleted uranium that the reprocessing plant gives back.", 19, 13, NUCLEAIRE, SYS_PLUTONIUM, "po_ingot", "depleted");
            add("mox_fab", "moxfabricator", "MOX fabricator", "Blends plutonium dioxide and uranium dioxide into mixed oxide pellets. Needs FE. Structure: 3 wide, 1 high, 2 deep.", 20, 13, MACHINE, SYS_PLUTONIUM, "dioxide", "uo2");
            add("mox_pellet", "moxpellet", "MOX pellet", "Mixed oxide fuel: PuO2 + UO2.", 21, 13, NUCLEAIRE, SYS_PLUTONIUM, "mox_fab");
            add("mox", "moxfuelrod", "MOX fuel rod", "Recycled reactor fuel: +50% power, runs hotter.", 22, 13, NUCLEAIRE, SYS_PLUTONIUM, "mox_pellet", "fuelrod");
            add("pu_component", "plutoniumcomponent", "Endgame plutonium component", "Plutonium dioxide, polonium, thorium and steel plates in one part.", 20, 7, NUCLEAIRE, SYS_PLUTONIUM, "dioxide", "po_ingot");
            add("pu_foundry", "plutoniumfoundry", "Plutonium foundry", "Forges the endgame component into a plutonium-239 ingot, heated with blaze powder. Needs a lot of FE. Structure: 3 wide, 3 high, 3 deep.", 21, 7, MACHINE, SYS_PLUTONIUM, "pu_component");
            add("pu_ingot", "plutoniumingot", "Plutonium-239 ingot", "The last metal of the tech tree. It makes the strongest armor and tools you can craft.", 22, 7, METAL, SYS_PLUTONIUM, "pu_foundry");
            bonus("pu_block", "plutoniumblock", "Block of plutonium", "Storage block: 9 plutonium ingots. Very radioactive.", 23, 7, METAL, SYS_PLUTONIUM, "pu_ingot");
            // 2026-12-26 : equipement en plutonium (tools/atelier/plutonium.js), dernier palier avant les armes de boss
            add("pua_helmet", "plutonium_armor_helmet", "Plutonium helmet", "4.4 times netherite, the strongest armor you can craft. Full set: 10 extra hearts, speed, night vision, resistance, no radiation, and a critical core that detonates when you are hit. Alone: night vision, water breathing, fire resistance.", 23, 3, EQUIPEMENT, SYS_PLUTONIUM, "pu_ingot");
            add("pua_chestplate", "plutonium_armor_chestplate", "Plutonium chestplate", "4.4 times netherite, the strongest armor you can craft. Full set: 10 extra hearts, speed, night vision, resistance, no radiation, and a critical core that detonates when you are hit. Alone: strength, haste, more health, 2 extra hearts.", 23, 4, EQUIPEMENT, SYS_PLUTONIUM, "pu_ingot");
            add("pua_leggings", "plutonium_armor_leggings", "Plutonium leggings", "4.4 times netherite, the strongest armor you can craft. Full set: 10 extra hearts, speed, night vision, resistance, no radiation, and a critical core that detonates when you are hit. Alone: regeneration, saturation, luck.", 23, 5, EQUIPEMENT, SYS_PLUTONIUM, "pu_ingot");
            add("pua_boots", "plutonium_armor_boots", "Plutonium boots", "4.4 times netherite, the strongest armor you can craft. Full set: 10 extra hearts, speed, night vision, resistance, no radiation, and a critical core that detonates when you are hit. Alone: speed, jump boost, slow falling.", 23, 6, EQUIPEMENT, SYS_PLUTONIUM, "pu_ingot");
            bonus("put_sword", "plutonium_sword", "Plutonium arms", "Every blade, polearm and shield made of plutonium. Only the boss blades hit harder. Cast any one of them at the weapon foundry to discover them all.", 24, 2, EQUIPEMENT, SYS_PLUTONIUM, "pu_ingot");
            bonus("put_pickaxe", "plutonium_pickaxe", "Plutonium pickaxe", "The fastest pickaxe you can craft.", 24, 3, EQUIPEMENT, SYS_PLUTONIUM, "pu_ingot");
            bonus("put_axe", "plutonium_axe", "Plutonium axe", "44 damage, slow. 4.4 times netherite.", 24, 4, EQUIPEMENT, SYS_PLUTONIUM, "pu_ingot");
            bonus("put_shovel", "plutonium_shovel", "Plutonium shovel", "4.4 times netherite.", 24, 5, EQUIPEMENT, SYS_PLUTONIUM, "pu_ingot");
            bonus("put_hoe", "plutonium_hoe", "Plutonium hoe", "A garden tool, heated to 600 degrees.", 24, 6, EQUIPEMENT, SYS_PLUTONIUM, "pu_ingot");
            add("core", "plutoniumcore", "Plutonium core", "Fissile core.", 20, 10, NUCLEAIRE, SYS_PLUTONIUM, "dioxide");
            // Boss final (2026-12-22) : Rufus, the Demon Core (moteur : UraniumRufus, dimension : UraniumGroundZero).
            add("be_half", "beryllium_half", "Beryllium half sphere", "The other half of the critical assembly. Right click it in the Wasteland: it shows the way to the gate to Ground Zero, where Rufus sleeps.", 21, 9, NUCLEAIRE, SYS_PLUTONIUM, "core");
            add("critical_assembly", "critical_assembly", "Critical assembly", "It cannot be crafted: find the gate to Ground Zero in the Wasteland. Right click it with a beryllium half sphere to arm it, then again to leave. You can come back for free until Rufus falls.", 21, 10, NUCLEAIRE, SYS_PLUTONIUM, "be_half");
            kill("rufus", "demon_core_spawn_egg", "Rufus, the Demon Core", "Boss of Ground Zero. Defeat him to unlock fusion. Four forms. Hide behind the lead monoliths when it says so, and stand in a blue circle when gravity turns.", 22, 10, NUCLEAIRE, SYS_PLUTONIUM, "demon_core", "critical_assembly");
            bonus("slotin_screwdriver", "slotin_screwdriver", "Slotin's screwdriver", "Dropped by Rufus. Right click: Cherenkov beam. Sneak + right click: blink.", 23, 9, EQUIPEMENT, SYS_PLUTONIUM, "rufus");
            bonus("sleeping_core", "sleeping_core", "Sleeping core", "Dropped by Rufus. Whoever carries it is immune to radiation.", 23, 11, NUCLEAIRE, SYS_PLUTONIUM, "rufus");
            // Uriel (2026-12-23), obligatoire depuis le 2026-12-27, the First Light (moteur : UraniumUriel, dimension : UraniumEmpyrean).
            add("trinitite", "trinitite", "Trinitite", "Dropped by Rufus. Desert sand turned to glass by the very first bomb.", 23, 10, NUCLEAIRE, SYS_PLUTONIUM, "rufus");
            add("halo_of_trinity", "halo_of_trinity", "Halo of Trinity", "Right click it in the Wasteland: it shows the way to the First Dawn. Set it on the altar there to rise to the Empyrean, with everyone around you. It is never used up, and it brings you back once the fight is over.", 24, 10, NUCLEAIRE, SYS_PLUTONIUM, "trinitite");
            kill("uriel", "uriel_spawn_egg", "Uriel, the First Light", "Boss of the Empyrean, much harder than Rufus. Defeat it to reach the last one. Four phases, four places. When a hand of light opens, run: if it closes on you, no armor and no totem will save you.", 25, 10, NUCLEAIRE, SYS_PLUTONIUM, "uriel", "halo_of_trinity");
            bonus("fiat_lux", "fiat_lux", "Fiat Lux", "Dropped by Uriel. Right click: crescent of light. Sneak + right click: five pillars where you look.", 26, 9, EQUIPEMENT, SYS_PLUTONIUM, "uriel");
            bonus("wings_of_uriel", "wings_of_uriel", "Wings of Uriel", "Dropped by Uriel. Worn in place of the chestplate: free flight, and six times the protection of a netherite chestplate.", 26, 11, EQUIPEMENT, SYS_PLUTONIUM, "uriel");
            // Boss ultime (2026-12-26) : Ylem, the First Matter (moteur : UraniumYlem, dimension : UraniumGenesis).
            add("quintessence", "primordial_quintessence", "Primordial Quintessence", "Every boss leaves an essence: Vaelkor, Donar, Orlogar, Vesper, Rufus and Uriel. Join all six with steel.", 27, 10, NUCLEAIRE, SYS_PLUTONIUM, "uriel");
            add("singularity_seed", "singularity_seed", "Singularity Seed", "The quintessence and one of every metal: lead, zirconium, thorium, uranium, bismuth, radium, polonium, plutonium.", 28, 10, NUCLEAIRE, SYS_PLUTONIUM, "quintessence");
            add("horizon_key", "horizon_key", "Horizon Key", "Set it on the altar of Ylem, in the Wasteland: the gate behind the altar opens the way to the First Second, and stays open. A gate you built yourself works too. The key is never used up.", 28, 9, EQUIPEMENT, SYS_PLUTONIUM, "quintessence");
            add("horizon_frame", "horizon_frame", "Horizon Frame", "28 of them make a Horizon Gate anywhere you like: a full rectangle, 5 wide and 7 high inside. The key shows where blocks are missing. The altar of Ylem already has its own.", 28, 8, MATIERE, SYS_PLUTONIUM, "quintessence");
            kill("ylem", "ylem_spawn_egg", "Ylem, the First Matter", "Ultimate boss, end of the tree. Set the Singularity Seed on the altar of the temple. Nine phases: he becomes every boss you have beaten, one after the other, then all at once. When he falls, do not put your sword away.", 29, 10, NUCLEAIRE, SYS_PLUTONIUM, "ylem", "singularity_seed", "horizon_key", "horizon_frame");
            bonus("axis_blade", "axis_blade", "Axis, the First Blade", "Dropped by Ylem, 60% of the time. Right click: six stars fall where you look. Sneak + right click: an event horizon. He may leave his scythe instead (30%), or the sword of his last form (10%).", 30, 9, EQUIPEMENT, SYS_PLUTONIUM, "ylem");
            bonus("ylem_trophy", "ylem_trophy", "Head of Ylem", "Dropped by Ylem, the last boss there is. Put it where everyone can see it.", 30, 11, EQUIPEMENT, SYS_PLUTONIUM, "ylem");

            // --- Procédés des machines ---
            addManual("th_raw", new Recipe("Mining", "minecraft:stone_pickaxe", List.of(ing("thoriumore", 1)), 1, 0,
                    "Thorium ore: stone, Y -16 to 80. Stone pickaxe or better.", 0, 0, List.of()));
            addManual("th_raw", new Recipe("Mining", "minecraft:stone_pickaxe", List.of(ing("thoriumore_deepslate", 1)), 1, 0,
                    "Deepslate thorium ore: below Y 0.", 0, 0, List.of()));
            addManual("pitch", new Recipe("Mining", "minecraft:iron_pickaxe", List.of(ing("rawuranium", 1)), 1, 0,
                    "15% chance per uranium ore, stone or deepslate. +5% per level of Fortune. Not from ore you placed yourself.", 0, 0, List.of()));
            addManual("crystal_base", new Recipe("Exploration", "minecraft:chest", List.of(ing("minecraft:chest", 1)), 1, 0,
                    "Wasteland chests: science buildings most of all, ordinary ruins sometimes.", 0, 0, List.of()));
            process("th_conc", "th_grinder", 1, "5 seconds per item. No energy needed.", ing("rawthorium", 1));
            process("th_conc", "th_grinder", 1, "Monazite sand works too (5 seconds).", ing("monazitesand", 1));
            process("th_solution", "th_vat", 1, "8 seconds. No energy needed.", ing("thoriumconcentrate", 1), ing("leachingreagent", 1));
            process("th_oxide", "th_dryer", 1, "6 seconds. No energy needed.", ing("thoriumsolution", 1));
            process("th_ingot", "th_furnace", 1, "10 seconds. Coal or charcoal as fuel.", ing("thoriumoxide", 1), ing("minecraft:coal", 1));
            process("crushed", "crusher", 2, "1 second per item. Uses energy.", ing("rawuranium", 1));
            process("crushed", "crusher", 2, "1 second per item. Uses energy.", ing("rawuranium_deepslate", 1));
            process("powder", "crusher", 0, "", ing("penchblende", 1));
            process("enriched", "centrifuge", 1, "20% chance per cycle (2 s). Every cycle also gives 1 depleted uranium.", ing("uraniumhexafluoride", 1));
            process("depleted", "centrifuge", 1, "1 per cycle (2 s). 20% of the cycles also give 1 enriched uranium.", ing("uraniumhexafluoride", 1));
            process("conc", "splitter", 0, "", ing("powderedfertilizedsoil", 1));
            process("rock", "splitter", 0, "", ing("powderedfertilizedsoil", 1));
            addManual("po_ore", new Recipe("Mining", "minecraft:iron_pickaxe", List.of(ing("bismuthiniteore", 1)), 1, 0,
                    "Bismuthinite ore: stone, Y -48 to 40. Iron pickaxe or better.", 0, 0, List.of()));
            addManual("po_ore", new Recipe("Mining", "minecraft:iron_pickaxe", List.of(ing("bismuthiniteore_deepslate", 1)), 1, 0,
                    "Deepslate bismuthinite ore.", 0, 0, List.of()));
            addManual("po_bismuth", new Recipe("Furnace", "minecraft:furnace", List.of(ing("rawbismuth", 1)), 1, "Smelt raw bismuth (10 seconds)."));
            process("po_irradiated", "po_channel", 1, "About 60 seconds next to a running reactor. No FE.", ing("bismuthtarget", 1));
            process("po_nitrate", "po_dissolver", 1, "About 10 seconds, 200 FE/t (40 000 FE).", ing("irradiatedtarget", 1), ing("nitricacid", 1));
            process("po_plated", "po_cell", 1, "About 15 seconds, 160 FE/t (48 000 FE).", ing("poloniumnitrate", 1), ing("minecraft:copper_ingot", 1));
            process("po_ingot", "po_furnace", 1, "About 10 seconds, 320 FE/t (64 000 FE). Gives the copper ingot back.", ing("poloniumplatedcopper", 1));
            addManual("pl_oilsand", new Recipe("Digging", "minecraft:iron_shovel", List.of(ing("oilsand", 1)), 1, 0,
                    "Oil sand: patches in sand from Y 45 to 100. Any shovel.", 0, 0, List.of()));
            addManual("oi_crude", new Recipe("Pumping", "oil_pump_controller", List.of(ing("minecraft:bucket", 1)), 1, "Pumpjack on an oil field: one bucket every 2.5 seconds, 80 FE/t. A pool on the surface works too, with a bucket."));
            process("pl_bitumen", "pl_extractor", 1, "About 10 seconds, 40 FE/t. Gives the sand back.", ing("oilsand", 1));
            process("pl_naphtha", "pl_column", 1, "About 15 seconds, 60 FE/t. Also gives heavy residue.", ing("bitumen", 1));
            process("pl_residue", "pl_column", 1, "Bottom product of the distillation (with naphtha).", ing("bitumen", 1));
            process("pl_ethylene", "pl_cracker", 1, "About 10 seconds, 80 FE/t (16 000 FE).", ing("naphtha", 1), ing("watervial", 1));
            process("pl_pellets", "pl_reactor", 4, "About 15 seconds, 60 FE/t. Gives 4 pellets.", ing("ethylene", 1), ing("polymerizationcatalyst", 1));
            addManual("pl_sheet", new Recipe("Furnace", "minecraft:furnace", List.of(ing("pepellets", 1)), 1, "Melt the pellets (10 seconds)."));
            process("cooled", "cooling_pool", 0, "Needs water.", ing("spentfuelrod", 1));
            process("nitrate", "reprocessing", 0, "", ing("cooledspentfuelrod", 1), ing("nitricacid", 1), ing("tbpsolvent", 1));
            process("waste", "reprocessing", 0, "", ing("cooledspentfuelrod", 1), ing("nitricacid", 1), ing("tbpsolvent", 1));
            process("pu_purified", "pu_purifier", 1, "About 10 seconds, 320 FE/t (64 000 FE). Also gives fission waste.", ing("plutoniumnitrate", 1));
            process("waste", "pu_purifier", 1, "By-product of the purification.", ing("plutoniumnitrate", 1));
            process("dioxide", "calcination", 0, "", ing("purifiedplutonium", 1), ing("oxalicacid", 1));
            addManual("uo2", new Recipe("Furnace", "minecraft:furnace", List.of(ing("depleteduranium", 1)), 1, "Smelt depleted uranium (10 seconds)."));
            process("mox_pellet", "mox_fab", 2, "About 15 seconds, 480 FE/t (144 000 FE). Gives 2 pellets.", ing("plutoniumdioxide", 1), ing("uraniumdioxide", 1));
            for (String[] f : new String[][]{{"coal", "Lasts 40 seconds (32,000 FE)."}, {"charcoal", "Lasts 40 seconds (32,000 FE)."}, {"coal_block", "Lasts 400 seconds (320,000 FE)."}}) FUELS.computeIfAbsent("en_coal", k -> new ArrayList<>()).add(new String[]{"minecraft:" + f[0], f[1]});
            for (String[] f : new String[][]{{"bitumen", "24,000 FE."}, {"heavyresidue", "40,000 FE."}, {"naphtha", "48,000 FE."}, {"crude_oil_bucket", "24,000 FE."}}) FUELS.computeIfAbsent("en_oil", k -> new ArrayList<>()).add(f);
            FUELS.computeIfAbsent("fu_controller", k -> new ArrayList<>()).add(new String[]{"plutoniumingot", "One minute, 14.4 million FE."});
            process("pu_ingot", "pu_foundry", 1, "About 15 seconds, 640 FE/t (192 000 FE).", ing("plutoniumcomponent", 1), ing("minecraft:blaze_powder", 1));
            process("vitrified", "vitrifier", 1, "About 10 seconds, 240 FE/t.", ing("fissionwaste", 1), ing("minecraft:glass", 1));
            process("radiferous_conc", "closed", 0, "", ing("pitchblendeconcentrate", 1));
            process("silicon", "closed", 0, "", ing("minecraft:sand", 1));
            process("radiferous_crystal", "crystallizer", 0, "", ing("liquified_radiferouscencentrate", 1), ing("crystaliserbase", 1));
            process("rdiderous_capsule", "encapsulating", 0, "5 seconds. Uses 120 FE per tick.", ing("emptycapsule", 1), ing("radiferouscrystal", 1));
            process("valid_capsule", "xrf", 0, "60% chance per capsule (5 seconds, 120 FE per tick).", ing("rdiderouscapsule", 1));
            process("pitch_ore", "closed", 1, "4 seconds, 100 FE per tick.", ing("radiferouscapsuleanalysed", 1));
            process("ra_ingot", "ra_electrolyzer", 1, "10 seconds, 120 FE per tick (24 000 FE).", ing("rawradiumore", 1));
            process("invalid_capsule", "xrf", 0, "40% chance per capsule (5 seconds, 120 FE per tick).", ing("rdiderouscapsule", 1));
            addManual("sterile_vial", new Recipe("Furnace", "minecraft:furnace", List.of(ing("watervial", 1)), 1, "Heat a water vial (10 seconds)."));
            addManual("liquified_conc", new Recipe("Brewing stand", "minecraft:brewing_stand",
                    List.of(ing("sterilized_water_vial", 1), ing("radiferousconcentrate", 1)), 1, "Brewing recipe."));
            addManual("hexa", new Recipe("Brewing stand", "minecraft:brewing_stand",
                    List.of(ing("yellowcake", 1), ing("fluor", 1)), 1, "Yellowcake at the bottom, fluor on top."));
            addManual("fluor", new Recipe("Brewing stand", "minecraft:brewing_stand",
                    List.of(ing("emptyvial", 1), ing("fluoride", 1)), 1, "An empty vial at the bottom, fluoride on top."));
            process("spent", "reactor", 1, "Five minutes per rod, rods out.", ing("fuelrod", 1));

            // =========================================================================
            // ARMURERIE et GRANDES MACHINES (2026-12-26) : tout est en bonus, rien ne bloque la progression.
            // Chaque arme est dans le systeme de son materiau le plus avance : l'etabli d'armurier refuse ce qui est encore verrouille.
            // =========================================================================
            bonus("ar_bench", "gunsmith_bench", "Gunsmith bench", "Weapons, ammo, attachments and paint kits are made here, from what you carry. No energy. Structure: 3 wide, 1 high, 1 deep.", 1, 6, MACHINE, SYS_METALS, "steel");
            bonus("ar_pipe", "pipe_rifle", "Scrap pipe rifle", "One round at a time, but cheap: your first weapon.", 2, 6, EQUIPEMENT, SYS_METALS, "ar_bench");
            bonus("ar_762", "ammo_762", "7.62 rounds", "For rifles and machine guns.", 3, 6, EQUIPEMENT, SYS_METALS, "ar_bench");
            bonus("ar_12g", "ammo_12g", "12 gauge shells", "For shotguns and the Lead Slinger.", 3, 7, EQUIPEMENT, SYS_METALS, "ar_bench");
            bonus("ar_9mm", "ammo_9mm", "9 mm rounds", "For pistols and small automatic weapons.", 2, 7, EQUIPEMENT, SYS_METALS, "ar_bench");
            bonus("ar_steel", "ordnance_steel", "Ordnance steel", "Steel hardened with thorium. Every serious weapon starts here. The Arc Foundry makes more of it.", 5, 10, METAL, SYS_THORIUM, "th_ingot");
            bonus("ar_barrel", "rifled_barrel", "Rifled barrel", "Two bars of ordnance steel, bored on the bench.", 6, 10, METAL, SYS_THORIUM, "ar_steel");
            bonus("ar_receiver", "receiver", "Receiver", "Bolt, trigger group and frame.", 6, 11, METAL, SYS_THORIUM, "ar_steel");
            bonus("ar_slinger", "lead_slinger", "Lead Slinger", "Pump action, one heavy slug per shot.", 7, 10, EQUIPEMENT, SYS_THORIUM, "ar_barrel", "ar_receiver");
            bonus("ar_ak", "ak47", "AK-47", "Automatic, cheap to feed. Takes almost every attachment.", 7, 11, EQUIPEMENT, SYS_THORIUM, "ar_barrel", "ar_receiver");
            bonus("ar_coil", "thorium_coil_gun", "Thorium coil gun", "Its arc jumps to three creatures nearby.", 8, 11, EQUIPEMENT, SYS_THORIUM, "ar_receiver");
            bonus("ar_twin", "twin_rod", "Twin Rod", "Two barrels of depleted uranium. Up close only.", 6, 21, EQUIPEMENT, SYS_URANIUM, "depleted");
            bonus("ar_optics", "precision_optics", "Precision optics", "Ground lenses for scopes and sights.", 7, 21, MATIERE, SYS_URANIUM, "enriched");
            bonus("ar_cherenkov", "cherenkov_rifle", "Cherenkov rifle", "Scoped, goes through four creatures.", 8, 21, EQUIPEMENT, SYS_URANIUM, "ar_optics");
            bonus("ar_isotope", "isotope_pistol", "Isotope burst pistol", "Three rounds per pull, and every hit irradiates.", 9, 21, EQUIPEMENT, SYS_URANIUM, "enriched");
            bonus("ar_carbine", "fallout_carbine", "Fallout carbine", "An AK-47 rebuilt to fire bursts of three.", 6, 22, EQUIPEMENT, SYS_URANIUM, "enriched");
            bonus("ar_minigun", "centrifuge_minigun", "Centrifuge minigun", "150 rounds, no patience.", 7, 22, EQUIPEMENT, SYS_URANIUM, "centrifuge");
            bonus("ar_cell", "energy_cell", "Energy cell", "Ammunition of every energy weapon.", 8, 22, EQUIPEMENT, SYS_URANIUM, "pellet");
            bonus("ar_corium", "corium_launcher", "Corium launcher", "Its shells explode, but never break blocks.", 9, 22, EQUIPEMENT, SYS_URANIUM, "spent");
            bonus("ar_shell", "corium_shell", "Corium shell", "Made with corium crust from the badlands.", 10, 22, EQUIPEMENT, SYS_URANIUM, "ar_corium");
            bonus("mb_casing", "industrial_casing", "Industrial casing", "Shell of the large machines. Turbine glass works in its place.", 0, 21, METAL, SYS_URANIUM, "raw");
            bonus("mb_vessel", "process_vessel", "Process vessel", "Glass-lined tank with a stirrer. The heart of most chemical machines.", 5, 21, METAL, SYS_URANIUM, "mb_casing");
            bonus("mb_heater", "heating_core", "Heating core", "Coils that glow red. The heart of every furnace.", 5, 22, METAL, SYS_URANIUM, "mb_casing");
            bonus("mb_glove", "glovebox_core", "Glovebox", "Sealed box with gloves, for what must not be touched.", 4, 21, METAL, SYS_URANIUM, "mb_casing");
            bonus("mb_port", "machine_port", "Machine energy port", "In place of a casing: a wire at 2,400 V on its terminal feeds the machine.", 0, 22, ENERGIE, SYS_URANIUM, "mb_casing");
            bonus("mb_rotor", "cascade_rotor", "Cascade rotor", "Two of them, one on the other, inside the cascade.", 1, 20, ENERGIE, SYS_URANIUM, "mb_casing");
            bonus("mb_cascade", "cascade_controller", "Enrichment cascade", "3 wide, 4 high, 3 deep. Enriches one hexafluoride out of two, against one out of five in a single centrifuge.", 2, 20, MACHINE, SYS_URANIUM, "mb_rotor", "centrifuge");
            bonus("mb_electrode", "arc_electrode", "Arc electrode", "Three in a row, above three empty blocks.", 1, 21, ENERGIE, SYS_URANIUM, "mb_casing");
            bonus("mb_foundry", "foundry_controller", "Arc foundry", "5 wide, 4 high, 3 deep. Steel in bulk, ordnance steel, and it recycles rusted metal from the ruins.", 2, 21, MACHINE, SYS_URANIUM, "mb_electrode");
            bonus("mb_core", "decay_core", "Decay core", "The exact center of the vault.", 1, 22, NUCLEAIRE, SYS_URANIUM, "mb_casing");
            bonus("mb_vault", "vault_controller", "Decay vault", "3 x 3 x 3 generator. Spent rods and nuclear waste give a weak but steady current, then turn into lead.", 2, 22, MACHINE, SYS_URANIUM, "mb_core", "spent");
            // 2026-12-29 : les quatre usines
            bonus("mb_drum", "crusher_drum", "Crusher drum", "Five in a line inside the ore plant.", 3, 21, METAL, SYS_URANIUM, "mb_casing");
            bonus("mb_ore", "ore_plant_controller", "Ore processing plant", "5 wide, 3 high, 7 deep. Crushes, washes and sorts 8 ores at a time: 3 ingots for each ore.", 3, 22, MACHINE, SYS_URANIUM, "mb_drum");
            bonus("mb_pump", "water_pump_controller", "Pumping station", "5 wide, 3 high, 3 deep, against water. Fills every coolant pipe that touches it, up to 400 mB per tick.", 4, 22, MACHINE, SYS_URANIUM, "mb_port", "waterpump");
            // 2026-12-29 : le petrole
            bonus("oi_seismic", "seismic_prospector", "Seismic prospector", "Finds oil fields, in the Overworld and in the Wasteland. New land also shows them: a black pool in a ring of oil sand.", 0, 12, EQUIPEMENT, SYS_PLASTICS, "pl_oilsand");
            bonus("oi_crude", "crude_oil_bucket", "Crude oil", "From a pumpjack, or scooped from a pool. Refineries turn 4 buckets into 20 plastic sheets and 2 jerrycans, oil generators burn it.", 0, 13, FLUIDE, SYS_PLASTICS, "oi_seismic");
            bonus("oi_drill", "drill_pipe", "Drill pipe", "Two in a column at the back of the pumpjack.", 1, 12, METAL, SYS_PLASTICS, "oi_seismic");
            bonus("oi_beam", "walking_beam", "Walking beam", "Five in a line on top of the pumpjack.", 1, 13, METAL, SYS_PLASTICS, "oi_seismic");
            bonus("oi_pump", "oil_pump_controller", "Pumpjack", "3 wide, 5 high, 7 deep, on an oil field. Gives 20 mB of crude oil per tick for 80 FE.", 2, 12, MACHINE, SYS_PLASTICS, "oi_drill", "oi_beam");
            bonus("oi_pipe", "oil_pipeline", "Oil pipeline", "Carries crude oil to refineries, oil generators, fluid cabinets and import buses. Up to 256 in a line.", 2, 13, METAL, SYS_PLASTICS, "oi_pump");
            bonus("mb_tray", "refinery_tray", "Refinery tray", "Five on top of each other inside the refinery.", 8, 11, METAL, SYS_PLASTICS, "pl_reactor");
            bonus("mb_refinery", "refinery_controller", "Oil refinery", "5 wide, 7 high, 5 deep. Oil sand, bitumen or crude oil in, plastic sheets and jerrycans out, in one go.", 9, 11, MACHINE, SYS_PLASTICS, "mb_tray");
            bonus("mb_arm", "assembly_arm", "Assembly arm", "Three in a row inside the arms factory.", 8, 12, METAL, SYS_PLASTICS, "pl_sheet");
            bonus("mb_arms", "arms_factory_controller", "Arms factory", "7 wide, 3 high, 5 deep. Makes any recipe of the gunsmith bench by itself, and twice the ammunition.", 9, 12, MACHINE, SYS_PLASTICS, "mb_arm");
            bonus("mb_coil", "accelerator_coil", "Accelerator coil", "24 of them make the ring.", 28, 13, ENERGIE, SYS_PLUTONIUM, "fu_magnet");
            bonus("mb_chamber", "collision_chamber", "Collision chamber", "The two beams meet in it, in the exact center.", 28, 14, NUCLEAIRE, SYS_PLUTONIUM, "mb_coil");
            bonus("mb_accelerator", "accelerator_controller", "Particle accelerator", "9 wide, 3 high, 9 deep. 20,000 FE per tick turn a common material into a rare one: lead into radium, bismuth into polonium, spent fuel into fresh fuel.", 29, 14, MACHINE, SYS_PLUTONIUM, "mb_chamber", "fu_controller");
            bonus("ar_polymer", "polymer_furniture", "Polymer furniture", "Grips, stocks and handguards.", 0, 16, MATIERE, SYS_PLASTICS, "pl_sheet");
            bonus("ar_glock", "glock17", "Glock 17", "Light, quiet with a silencer, 33 rounds with the long magazine.", 1, 16, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
            bonus("ar_shotgun", "shotgun", "Pump shotgun", "Eight pellets per shell.", 2, 16, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
            bonus("ar_smg", "neutron_smg", "Neutron SMG", "Fast and light, 9 mm.", 3, 16, EQUIPEMENT, SYS_PLASTICS, "pl_geiger");
            bonus("at_dot", "red_dot_sight", "Red dot sight", "Attachment, optic. Press {attach} with a weapon in hand to fit it.", 0, 18, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
            bonus("at_scope", "marksman_scope", "Marksman scope", "Attachment, optic. Full zoom, long weapons only.", 1, 18, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
            bonus("at_silencer", "silencer_9mm", "9 mm silencer", "Attachment, muzzle. Heard at 16 blocks instead of 64.", 2, 18, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
            bonus("at_brake", "muzzle_brake", "Muzzle brake", "Attachment, muzzle. Recoil -40%, but louder.", 3, 18, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
            bonus("at_barrel", "long_barrel", "Long barrel", "Attachment, muzzle. More damage and range.", 4, 18, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
            bonus("at_mag", "extended_magazine_9mm", "Extended magazine", "Attachment, magazine. 33 rounds in a Glock.", 5, 18, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
            bonus("at_drum", "drum_magazine", "Drum magazine", "Attachment, magazine. +60% rounds, slower reload.", 6, 18, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
            bonus("at_vertical", "vertical_grip", "Vertical grip", "Attachment, grip. Tighter hip fire.", 0, 19, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
            bonus("at_angled", "angled_grip", "Angled grip", "Attachment, grip. Faster reload, less recoil.", 1, 19, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
            bonus("at_skeleton", "skeleton_stock", "Skeleton stock", "Attachment, stock. For sidearms.", 2, 19, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
            bonus("at_heavy", "heavy_stock", "Weighted stock", "Attachment, stock. Recoil -45%.", 3, 19, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
            bonus("at_coolant", "coolant_module", "Coolant module", "Attachment, module. Fires 18% faster.", 4, 19, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
            bonus("at_isotope", "isotope_module", "Isotope module", "Attachment, module. Hits irradiate the target.", 5, 19, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
            bonus("sk_hazard", "paint_kit_hazard", "Paint kit: Hazard", "A finish for any weapon. Changes nothing but the look.", 0, 21, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
            bonus("sk_corium", "paint_kit_corium", "Paint kit: Corium", "A finish for any weapon, black with glowing cracks.", 1, 21, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
            bonus("sk_trinitite", "paint_kit_trinitite", "Paint kit: Trinitite", "A finish for any weapon, green desert glass.", 2, 21, EQUIPEMENT, SYS_PLASTICS, "ar_polymer");
            bonus("ar_revolver", "half_life_revolver", "Half-Life revolver", "Six heavy rounds.", 13, 11, EQUIPEMENT, SYS_RADIUM, "gate_radium");
            bonus("ar_plasma", "radium_plasma_pistol", "Radium plasma pistol", "Burns the target and makes it glow.", 14, 11, EQUIPEMENT, SYS_RADIUM, "gate_radium");
            // materiaux des mini-boss du Wasteland, puis l'arme et l'accessoire qu'ils permettent
            bonus("mn_rotor", "warden_rotor", "Warden rotor", "Dropped by the Turbine Warden (Coolant Marsh, Dead City). Hit it from behind, or when its rotor stalls. Relic: 12% faster.", 2, 11, MATIERE, SYS_RADIUM, "portal");
            bonus("ar_cyclone", "cyclone_lmg", "Cyclone LMG", "Every round pushes the target back.", 3, 11, EQUIPEMENT, SYS_RADIUM, "mn_rotor");
            bonus("mn_dosimeter", "resonant_dosimeter", "Resonant dosimeter", "Dropped by the Dosimetrist (Nuclear Winter, Red Forest): do not move when it pulses. Relic: sneak to see every creature nearby.", 2, 12, EQUIPEMENT, SYS_RADIUM, "portal");
            bonus("ar_whisper", "whisper_carbine", "Whisper carbine", "Almost silent. Double damage on a creature that has not seen you.", 3, 12, EQUIPEMENT, SYS_RADIUM, "mn_dosimeter");
            bonus("mn_lens", "vitrified_lens", "Vitrified lens", "Dropped by the Glass Widow (Trinitite Desert). Break her plates up close before you shoot. Relic: guns hit 12% harder.", 2, 13, MATIERE, SYS_RADIUM, "portal");
            bonus("ar_prism", "prism_rifle", "Prism rifle", "The beam splits towards three other creatures.", 3, 13, EQUIPEMENT, SYS_RADIUM, "mn_lens");
            bonus("at_vitrified", "vitrified_optic", "Vitrified optic", "Attachment, optic. Whatever you aim at glows, even behind a wall.", 4, 13, EQUIPEMENT, SYS_RADIUM, "mn_lens");
            bonus("mn_heart", "crucible_heart", "Crucible heart", "Dropped by the Crucible (Corium Badlands). Bring water buckets. Relic: attackers burn.", 2, 14, MATIERE, SYS_RADIUM, "portal");
            bonus("ar_slag", "slagthrower", "Slagthrower", "Pours molten slag. Short range, burns and slows.", 3, 14, EQUIPEMENT, SYS_RADIUM, "mn_heart");
            bonus("ar_charge", "slag_charge", "Slag charge", "Ammunition of the Slagthrower.", 4, 14, EQUIPEMENT, SYS_RADIUM, "ar_slag");
            bonus("mn_spore", "matriarch_spore", "Matriarch spore", "Dropped by the Spore Mother (Mutant Grove). Kill her nurses first. Relic: 2 hearts, and your hits poison.", 2, 15, MATIERE, SYS_RADIUM, "portal");
            bonus("ar_blight", "blight_launcher", "Blight launcher", "Leaves a poisonous cloud where the spore lands.", 3, 15, EQUIPEMENT, SYS_RADIUM, "mn_spore");
            bonus("ar_spore", "spore_shell", "Spore shell", "Ammunition of the Blight Launcher.", 4, 15, EQUIPEMENT, SYS_RADIUM, "ar_blight");
            bonus("sk_overgrown", "paint_kit_overgrown", "Paint kit: Overgrown", "A finish for any weapon, grown rather than painted.", 5, 15, EQUIPEMENT, SYS_RADIUM, "mn_spore");
            bonus("ar_railgun", "polonium_railgun", "Polonium railgun", "Three shots, each through everything in its way.", 9, 12, EQUIPEMENT, SYS_POLONIUM, "po_ingot");

            // =========================================================================
            // Demande de Paul du 2026-12-27 : energie, vehicules, aliments, cellules, butin des boss. Tout est en bonus : seuls les boss sont des portes.
            // =========================================================================
            add("en_lv", "copper_wire", "Copper wire", "Every machine has a terminal on top. Right-click one, then another. 120 V, 40 A: about 480 FE per tick.", 2, 9, ENERGIE, SYS_METALS, "lead");
            bonus("el_connector", "wire_connector", "Wire connector", "Goes on any side of a block and joins up to 8 wires.", 2, 10, ENERGIE, SYS_METALS, "en_lv");
            bonus("el_pole", "power_pole", "Power pole", "Stack them to carry wires above the ground.", 3, 10, ENERGIE, SYS_METALS, "el_connector");
            bonus("el_cutters", "wire_cutters", "Wire cutters", "Removes a wire and gives it back.", 1, 9, EQUIPEMENT, SYS_METALS, "en_lv");
            bonus("el_meter", "multimeter", "Multimeter", "Tells what is wrong on a line: volts, amperes, losses, overloads.", 1, 10, EQUIPEMENT, SYS_METALS, "en_lv");
            bonus("el_alternator", "alternator", "Alternator", "Flowing water turns it: 15 FE per tick for each block of water that runs against it, 60 at most.", 0, 9, ENERGIE, SYS_METALS, "en_lv");
            add("en_coal", "coal_generator", "Coal generator", "40 FE per tick. Coal lasts 40 seconds, a coal block almost 7 minutes. Enough to run a shaper.", 3, 9, ENERGIE, SYS_METALS, "lead", "en_lv");
            add("en_oil", "oil_generator", "Oil generator", "160 FE per tick. Bitumen, heavy residue and naphtha give more than they cost to refine. Crude oil comes by pipeline or by bucket.", 16, 2, ENERGIE, SYS_RADIUM, "ra_ingot", "en_coal");
            add("ec_shell", "containment_shell", "Containment shell", "Hollow cube around an energy core: 26, 98 or 218 of them.", 23, 15, METAL, SYS_PLUTONIUM, "pu_ingot");
            add("ec_stabilizer", "core_stabilizer", "Core stabilizer", "Four of them, level with the core, one empty block away from the shell.", 23, 16, ENERGIE, SYS_PLUTONIUM, "pu_ingot");
            add("ec_core", "energy_core", "Energy core", "200 million, 2 billion or 20 billion FE, by size. If the shell opens, it leaks and bites, but breaks nothing.", 24, 15, ENERGIE, SYS_PLUTONIUM, "ec_shell", "ec_stabilizer");
            add("ec_up", "uplink_pylon", "Uplink pylon", "Sends the power of its wires (2,400 V) to the nearest core: 64 blocks away, then 192, then from any dimension. Takes range cards.", 25, 15, ENERGIE, SYS_PLUTONIUM, "ec_core");
            add("ec_down", "downlink_pylon", "Downlink pylon", "Draws power from the nearest core and gives it at 2,400 V.", 25, 16, ENERGIE, SYS_PLUTONIUM, "ec_core");
            bonus("el_super", "superconducting_wire", "Superconducting wire", "1,000 A over 96 blocks, without any loss.", 26, 16, ENERGIE, SYS_PLUTONIUM, "pu_ingot", "el_hv");
            add("fu_casing", "fusion_casing", "Fusion casing", "Shell of the fusion reactor. Glass, ports and condensers go in its place.", 24, 13, METAL, SYS_PLUTONIUM, "rl_shard");
            add("fu_magnet", "fusion_magnet", "Fusion magnet", "41 of them hold the plasma. Wound with Donar's coils.", 24, 14, ENERGIE, SYS_PLUTONIUM, "rl_shard", "rl_coil");
            add("fu_controller", "fusion_controller", "Fusion reactor", "7 wide, 3 high, 7 deep, corners cut. Burns plutonium ingots and nothing else: 12,000 FE per tick, one ingot a minute. It needs 4 million FE to start, and water in its condensers. Between 45 and 75% heat, it gives 15% more.", 25, 13, MACHINE, SYS_PLUTONIUM, "fu_casing", "fu_magnet");

            // composants et accessoires qui se fabriquaient sans etre dans l'arbre
            add("cp_plate", "steel_plate", "Steel plate", "Two steel give two plates. Every machine starts here.", 0, 14, METAL, SYS_METALS, "steel");
            add("cp_lead", "lead_plate", "Lead plate", "Stops radiation.", 0, 15, METAL, SYS_METALS, "lead");
            add("cp_gear", "steel_gear", "Steel gear", "Plates around an iron ingot.", 1, 14, METAL, SYS_METALS, "cp_plate");
            add("cp_coil", "copper_coil", "Copper coil", "Copper wound around iron.", 1, 15, METAL, SYS_METALS, "start");
            add("cp_motor", "electric_motor", "Electric motor", "Gear, coils and plates.", 2, 14, MATIERE, SYS_METALS, "cp_gear", "cp_coil");
            add("cp_casing", "machine_casing", "Machine casing", "Frame of the bigger machines.", 2, 15, METAL, SYS_METALS, "cp_gear");
            add("cp_piston", "hydraulic_piston", "Hydraulic piston", "A piston driven by a coolant pipe.", 3, 14, MATIERE, SYS_METALS, "cp_plate", "coolantpipe");
            add("cp_sink", "heat_sink", "Heat sink", "Copper fins around a coolant pipe.", 3, 15, MATIERE, SYS_METALS, "cp_plate", "coolantpipe");
            add("cp_circuit", "circuit_board", "Circuit board", "Copper tracks and redstone on pressed paper.", 0, 16, MATIERE, SYS_METALS, "start");
            add("cp_capacitor", "capacitor", "Capacitor", "Two sheets of copper, paper in between.", 1, 16, MATIERE, SYS_METALS, "start");
            add("cp_engraver", "engravingtool", "Engraving tool", "Diamond tip on a steel shaft.", 0, 17, MATIERE, SYS_METALS, "steel");
            add("cp_engraved", "engravedsilicon", "Engraved silicon", "Smelt quartz in a blast furnace for silicon, then engrave it: the tool wears out on three wafers.", 1, 17, MATIERE, SYS_METALS, "cp_engraver");
            add("cp_shield", "radiation_shield", "Radiation shield", "Lead plates and reinforced concrete, in layers.", 5, 13, METAL, SYS_URANIUM, "concrete", "cp_lead");
            add("cp_control", "control_unit", "Control unit", "Processors, circuits and a capacitor: the brain of every powered machine.", 4, 17, MATIERE, SYS_URANIUM, "processor", "cp_circuit", "cp_capacitor");
            add("tb_glass", "turbine_glass", "Turbine glass", "Takes the place of a casing, in every large machine.", 10, 16, METAL, SYS_URANIUM, "tb_casing");
            bonus("teleporter", "teleporteur", "Teleporter", "10,000 FE per trip. Everyone who comes within 16 blocks discovers it. Structure: 3 wide, 3 high, 1 deep.", 7, 5, ENERGIE, SYS_RADIUM, "ram", "cp_control");
            bonus("st_c4k", "item_cell_4k", "4k item cell", "4,096 bytes, 63 types.", 9, 7, MATIERE, SYS_RADIUM, "st_cell");
            bonus("st_c16k", "item_cell_16k", "16k item cell", "16,384 bytes, 63 types.", 9, 8, MATIERE, SYS_RADIUM, "st_c4k");
            bonus("st_c64k", "item_cell_64k", "64k item cell", "65,536 bytes, 63 types.", 9, 9, MATIERE, SYS_RADIUM, "st_c16k");
            bonus("st_f1k", "fluid_cell_1k", "1k fluid cell", "Goes in a fluid cabinet. Then shift-click a full bucket in the terminal, or put an import bus against water, a tank or a pump.", 8, 7, MATIERE, SYS_RADIUM, "st_cell");
            bonus("st_f4k", "fluid_cell_4k", "4k fluid cell", "4,096 bytes, 5 types.", 8, 8, MATIERE, SYS_RADIUM, "st_f1k");
            bonus("st_f16k", "fluid_cell_16k", "16k fluid cell", "16,384 bytes, 5 types.", 8, 9, MATIERE, SYS_RADIUM, "st_f4k");
            bonus("st_export", "export_bus", "Export bus", "Takes from the network and pushes into the block it touches.", 15, 5, MATIERE, SYS_RADIUM, "st_bus");
            bonus("st_storage", "storage_bus", "Storage bus", "Makes a chest part of the network.", 15, 6, MATIERE, SYS_RADIUM, "st_bus");
            bonus("st_io", "io_port", "IO port", "Empties cells into the network, or fills them.", 15, 7, MATIERE, SYS_RADIUM, "st_controller");
            bonus("st_tool", "network_tool", "Network tool", "Sets priorities, and tells what is wrong with a network.", 15, 8, EQUIPEMENT, SYS_RADIUM, "st_controller");
            bonus("st_remote", "wireless_terminal", "Wireless terminal", "The storage terminal in your hand, within range of an access point.", 14, 5, EQUIPEMENT, SYS_RADIUM, "st_wireless");
            bonus("st_equal", "equal_distribution_card", "Equal distribution card", "Every type in the cell gets the same share.", 10, 10, MATIERE, SYS_RADIUM, "st_workbench");
            bonus("st_overflow", "overflow_card", "Overflow card", "What no longer fits is destroyed.", 11, 10, MATIERE, SYS_RADIUM, "st_workbench");
            bonus("st_range", "range_card", "Range card I", "16 more blocks, for an access point or an energy pylon. 4 cards at most.", 12, 10, MATIERE, SYS_RADIUM, "st_wireless");
            bonus("st_range2", "range_card_2", "Range card II", "32 more blocks.", 12, 11, MATIERE, SYS_RADIUM, "st_range");
            bonus("st_range3", "range_card_3", "Range card III", "64 more blocks.", 12, 12, MATIERE, SYS_RADIUM, "st_range2");
            bonus("st_range4", "range_card_4", "Range card IV", "128 more blocks.", 10, 11, MATIERE, SYS_POLONIUM, "st_range3");
            bonus("st_range5", "range_card_5", "Range card V", "256 more blocks. The antenna keeps its area loaded.", 26, 13, MATIERE, SYS_PLUTONIUM, "st_range4");
            bonus("st_range6", "range_card_6", "Range card VI", "512 more blocks. Four of them cover 2 km.", 26, 14, MATIERE, SYS_PLUTONIUM, "st_range5");
            bonus("st_dimension", "dimension_module", "Interdimensional module", "Any distance, any dimension: your storage and your energy follow you everywhere.", 27, 14, MATIERE, SYS_PLUTONIUM, "st_range5");

            UraniumFirearms.nodes(); // deuxieme serie d'armes a feu, sous les lames
            UraniumArsenalTree.nodes(); // armes et boucliers par metal : une seule case par metal
            // reliques portees (UraniumRelics) : une par boss, touche H
            bonus("wr_storm", "storm_band", "Storm band", "Relic of Donar. 8% faster, and your melee hits arc to three monsters.", 11, 5, EQUIPEMENT, SYS_THORIUM, "thorium_boss");
            bonus("wr_visor", "vaelkor_visor", "Vaelkor's visor", "Relic of Vaelkor. 12% less damage taken, and fire no longer hurts.", 12, 12, EQUIPEMENT, SYS_URANIUM, "gate_uranium");
            bonus("wr_dial", "critical_dial", "Critical dial", "Relic of Rufus. The lower your health, the harder you hit: up to 30% more.", 22, 14, EQUIPEMENT, SYS_PLUTONIUM, "rufus");
            bonus("wr_feather", "seraph_feather", "Seraph feather", "Relic of Uriel. No fall damage, and your wounds close when nothing hits you.", 26, 12, EQUIPEMENT, SYS_PLUTONIUM, "uriel");
            bonus("wr_ember", "first_ember", "The first ember", "Relic of Ylem. 5 hearts, 10% damage, and the percentages of your other relics count half as much again.", 30, 12, EQUIPEMENT, SYS_PLUTONIUM, "ylem");
            add("rl_coil", "thunder_coil", "Thunder coil", "Dropped by Donar, 3 per player. For fusion magnets and heavy engines.", 11, 3, MATIERE, SYS_THORIUM, "thorium_boss");
            bonus("rl_plate", "knight_plate", "Meltdown plate", "Dropped by Vaelkor, 4 per player. Armor of the fighting vehicles.", 12, 10, MATIERE, SYS_URANIUM, "gate_uranium");
            bonus("rl_escapement", "eternal_escapement", "Eternal escapement", "Dropped by Orlogar, 2 per player. For turrets, aircraft and wormholes.", 15, 3, MATIERE, SYS_RADIUM, "gate_radium");
            bonus("rl_extract", "silent_extract", "Silent extract", "Dropped by Vesper, 3 per player. Makes the syrup that removes all radiation.", 9, 10, MATIERE, SYS_POLONIUM, "vesper");
            add("rl_shard", "critical_shard", "Critical shard", "Dropped by Rufus, 3 per player. Two light a fusion reactor.", 23, 12, MATIERE, SYS_PLUTONIUM, "rufus");
            bonus("rl_prism", "first_light_prism", "First light prism", "Dropped by Uriel, 2 per player. For the largest storage cells.", 26, 10, MATIERE, SYS_PLUTONIUM, "uriel");
            bonus("black_hole", "black_hole", "Black hole", "Dropped by Ylem, one per player, when he falls for good.", 30, 10, NUCLEAIRE, SYS_PLUTONIUM, "ylem");
            bonus("pocket_wormhole", "pocket_wormhole", "Pocket wormhole", "Right click: any teleporter you have discovered, in any dimension. Sneak: set an anchor on a block, or return to it. 1 million FE from a core in range, or a plutonium ingot.", 31, 10, EQUIPEMENT, SYS_PLUTONIUM, "black_hole", "rl_escapement", "horizon_frame");

            bonus("st_256k", "item_cell_256k", "256k item cell", "262,144 bytes, 127 types.", 5, 8, MATIERE, SYS_POLONIUM, "po_ingot", "st_c64k");
            bonus("st_f64k", "fluid_cell_64k", "64k fluid cell", "65,536 bytes, 10 types.", 5, 9, MATIERE, SYS_POLONIUM, "po_ingot", "st_f16k");
            bonus("st_1m", "item_cell_1m", "1M item cell", "1,048,576 bytes, 255 types.", 24, 11, MATIERE, SYS_PLUTONIUM, "trinitite", "pu_ingot", "st_256k");
            bonus("st_f256k", "fluid_cell_256k", "256k fluid cell", "262,144 bytes, 20 types.", 24, 12, MATIERE, SYS_PLUTONIUM, "trinitite", "pu_ingot", "st_f64k");
            bonus("st_4m", "item_cell_4m", "4M item cell", "4,194,304 bytes, 511 types. One is enough for a whole base.", 27, 11, MATIERE, SYS_PLUTONIUM, "rl_prism", "st_1m");
            bonus("st_f1m", "fluid_cell_1m", "1M fluid cell", "1,048,576 bytes, 40 types.", 27, 12, MATIERE, SYS_PLUTONIUM, "rl_prism", "st_f256k");

            bonus("ve_engine", "combustion_engine", "Combustion engine", "Heart of every vehicle.", 0, 23, MATIERE, SYS_PLASTICS, "pl_sheet");
            bonus("ve_wheel", "vehicle_wheel", "Vehicle wheel", "Vulcanised heavy residue on a steel gear.", 0, 24, MATIERE, SYS_PLASTICS, "pl_residue");
            bonus("ve_jerrycan", "jerrycan", "Jerrycan", "Refined naphtha. Right click a vehicle: a third of a tank.", 0, 25, FLUIDE, SYS_PLASTICS, "pl_naphtha");
            bonus("ve_runner", "dust_runner", "Dust Runner", "Light car, 4 seats, 58 km/h. Sneak + steel hammer to put any vehicle away.", 1, 23, EQUIPEMENT, SYS_PLASTICS, "ve_engine", "ve_wheel", "ve_jerrycan");
            bonus("ve_hauler", "ash_hauler", "Ash Hauler", "Six wheels, 4 seats, 54 slots. Sneak + right click opens the cargo.", 2, 23, EQUIPEMENT, SYS_PLASTICS, "ve_runner");
            bonus("ve_badger", "lead_badger", "Lead Badger", "Armored car. Jump fires 7.62 rounds where you look.", 2, 24, EQUIPEMENT, SYS_PLASTICS, "ve_runner", "rl_plate", "ar_receiver");
            bonus("ve_barge", "rust_barge", "Rust Barge", "Slow cargo boat, 5 seats, 54 slots.", 1, 25, EQUIPEMENT, SYS_PLASTICS, "ve_engine", "ve_jerrycan");
            bonus("ve_cutter", "coolant_cutter", "Coolant Cutter", "Fast patrol boat, 4 seats. Jump fires 7.62 rounds.", 2, 25, EQUIPEMENT, SYS_PLASTICS, "ve_barge", "ar_receiver");
            bonus("ve_shell", "tank_shell", "Tank shell", "Depleted uranium. Explodes, but never breaks blocks.", 1, 23, EQUIPEMENT, SYS_POLONIUM, "gate_radium", "ar_steel");
            bonus("ve_isotope", "isotope_tank", "Isotope light tank", "Its turret follows your eyes, its cannon fires real shells: aim above a far target.", 2, 23, EQUIPEMENT, SYS_POLONIUM, "ve_shell", "rl_escapement", "rl_plate", "ve_engine");
            bonus("ve_kestrel", "ash_kestrel", "Ash Kestrel", "Biplane, 2 seats. Forward for the throttle, look up to climb, down to dive. Needs about 40 blocks of runway.", 1, 25, EQUIPEMENT, SYS_POLONIUM, "rl_escapement", "ve_runner");
            bonus("ve_mule", "fallout_mule", "Fallout Mule", "Cargo plane, 6 seats, 27 slots. Needs a longer runway.", 2, 25, EQUIPEMENT, SYS_POLONIUM, "ve_kestrel");
            bonus("ve_breaker", "breaker_tank", "Breaker medium tank", "Slow and very thick. Its shells hurt almost twice as much.", 23, 18, EQUIPEMENT, SYS_PLUTONIUM, "pu_ingot", "ve_isotope", "rl_coil");
            bonus("ve_fa_ash_jackal", "ash_jackal", "Ash Jackal", "Light 4x4, 4 seats, 27 slots. Goes twice as far on a tank.", 3, 23, EQUIPEMENT, SYS_PLASTICS, "ve_runner");
            bonus("ve_fa_scrap_technical", "scrap_technical", "Scrap Technical", "Pickup with a machine gun in the bed: one drives, one shoots. Press {seat} to change seat.", 3, 24, EQUIPEMENT, SYS_PLASTICS, "ve_runner", "ar_receiver");
            bonus("ve_fa_sludge_tanker", "sludge_tanker", "Sludge Tanker", "Holds four tanks of fuel, and fills the vehicles parked next to it.", 4, 23, EQUIPEMENT, SYS_PLASTICS, "ve_hauler", "ve_jerrycan");
            bonus("ve_fa_gamma_scout", "gamma_scout", "Gamma Scout", "Fast armored scout, 20 mm autocannon. Armor is thick in front and thin behind.", 4, 24, EQUIPEMENT, SYS_PLASTICS, "ve_badger", "ar_optics");
            bonus("ve_fa_roentgen_carrier", "roentgen_carrier", "Roentgen Carrier", "Eight wheels, 8 seats, 27 slots, 12.7 machine gun. The crew is sheltered.", 5, 24, EQUIPEMENT, SYS_PLASTICS, "ve_badger");
            bonus("ve_fa_rad_skiff", "rad_skiff", "Rad Skiff", "The fastest boat, 72 km/h, 2 seats. No armor at all.", 3, 25, EQUIPEMENT, SYS_PLASTICS, "ve_barge");
            bonus("ve_fa_fallout_hover", "fallout_hover", "Fallout Hovercraft", "Crosses water, marsh and flat ground. It drifts in turns.", 4, 25, EQUIPEMENT, SYS_PLASTICS, "ve_barge");
            bonus("ve_fa_marsh_lander", "marsh_lander", "Marsh Lander", "Beaches itself and drops its ramp. 9 seats, 54 slots.", 5, 25, EQUIPEMENT, SYS_PLASTICS, "ve_barge");
            bonus("ve_fa_trinitite_ifv", "trinitite_ifv", "Trinitite IFV", "Tracked, 6 seats, autocannon and rockets. Press {shell} to change ammo.", 12, 23, EQUIPEMENT, SYS_RADIUM, "ra_ingot", "ve_fa_gamma_scout");
            bonus("ve_fa_hail_spitter", "hail_spitter", "Hail Spitter", "Anti-air tank: its shells burst near anything that flies.", 13, 23, EQUIPEMENT, SYS_RADIUM, "ra_ingot", "ve_fa_gamma_scout");
            bonus("ve_fa_iodine_gunboat", "iodine_gunboat", "Iodine Gunboat", "Tank gun and heavy machine gun, 5 seats. The gunner sits in the bow.", 12, 24, EQUIPEMENT, SYS_RADIUM, "ra_ingot", "ve_cutter");
            bonus("ve_fa_glow_hornet", "glow_hornet", "Glow Hornet", "Scout helicopter, 3 seats. Jump climbs, Sprint goes down. No runway needed.", 13, 24, EQUIPEMENT, SYS_RADIUM, "ra_ingot", "ve_runner");
            bonus("ve_fa_mortar_mole", "mortar_mole", "Mortar Mole", "Tank destroyer. The gun is fixed: turn the hull to aim. Nearly immune from the front.", 3, 23, EQUIPEMENT, SYS_POLONIUM, "po_ingot", "ve_isotope");
            bonus("ve_fa_cinder_wasp", "cinder_wasp", "Cinder Wasp", "Attack helicopter: chin autocannon and rocket pods. Left click fires.", 3, 25, EQUIPEMENT, SYS_POLONIUM, "po_ingot", "ve_fa_glow_hornet");
            bonus("ve_fa_cherenkov_heavy", "cherenkov_heavy", "Cherenkov Heavy Tank", "The heaviest tank, with its own reactor: two fuel rods fill it.", 24, 18, EQUIPEMENT, SYS_PLUTONIUM, "pu_component", "ve_breaker");
            bonus("ve_fa_thorn_drifter", "thorn_drifter", "Thorn Drifter", "Tilt-rotor transport: takes off straight up, flies like a plane. 8 seats, 54 slots.", 25, 18, EQUIPEMENT, SYS_PLUTONIUM, "pu_component", "ve_mule");
            bonus("ve_fa_taiga_truck", "taiga_truck", "Taiga Truck", "6x6 truck with a canvas top. 6 seats, 54 slots.", 2, 26, EQUIPEMENT, SYS_PLASTICS, "ve_hauler");
            bonus("ve_fa_dune_technical", "dune_technical", "Dune Technical", "Fast pickup, heavy machine gun in the bed. 3 seats, 27 slots.", 3, 26, EQUIPEMENT, SYS_PLASTICS, "ve_fa_scrap_technical");
            bonus("ve_fa_trail_boss", "trail_boss", "Trail Boss", "Wide 4x4 with a heavy machine gun on the roof. 5 seats, 53 km/h.", 4, 26, EQUIPEMENT, SYS_PLASTICS, "ve_fa_ash_jackal", "ar_receiver");
            bonus("ve_fa_field_wrecker", "field_wrecker", "Field Wrecker", "Parked, it repairs and refuels the vehicles next to it. 2 seats.", 5, 26, EQUIPEMENT, SYS_PLASTICS, "ve_fa_sludge_tanker");
            bonus("ve_fa_atlas_hauler", "atlas_hauler", "Atlas Hauler", "Eight-wheel heavy truck: armored cab, 54 slots, big tank.", 2, 27, EQUIPEMENT, SYS_PLASTICS, "ve_fa_taiga_truck", "th_ingot");
            bonus("ve_fa_outback_carrier", "outback_carrier", "Outback Carrier", "Armored bus: 9 seats, machine gun on the roof.", 3, 27, EQUIPEMENT, SYS_PLASTICS, "ve_fa_trail_boss", "th_ingot");
            bonus("ve_fa_ridge_runner", "ridge_runner", "Ridge Runner", "Mine-proof 4x4. Heavy machine gun in a shielded ring, 5 seats.", 4, 27, EQUIPEMENT, SYS_PLASTICS, "ve_fa_trail_boss", "th_ingot");
            bonus("ve_fa_boulder_mrap", "boulder_mrap", "Boulder", "Heavy mine-proof truck. The driver fires the remote gun, 7 seats.", 5, 27, EQUIPEMENT, SYS_PLASTICS, "ve_fa_ridge_runner");
            bonus("ve_fa_tin_ox", "tin_ox", "Tin Ox", "Tracked box: 7 seats, 27 slots, heavy machine gun. Cheap and handy.", 2, 28, EQUIPEMENT, SYS_PLASTICS, "ve_badger", "th_ingot");
            bonus("ve_fa_steppe_apc", "steppe_apc", "Steppe Carrier", "Eight wheels, autocannon and machine gun. 7 seats.", 3, 28, EQUIPEMENT, SYS_PLASTICS, "ve_fa_roentgen_carrier");
            bonus("ve_fa_surf_apc", "surf_apc", "Surf Carrier", "The fastest eight-wheeler, autocannon in a small turret. 6 seats.", 4, 28, EQUIPEMENT, SYS_PLASTICS, "ve_fa_roentgen_carrier");
            bonus("ve_fa_drover_apc", "drover_apc", "Drover Carrier", "Eight wheels in cage armor, remote heavy machine gun. 8 seats.", 5, 28, EQUIPEMENT, SYS_PLASTICS, "ve_fa_roentgen_carrier");
            bonus("ve_fa_warden_ifv", "warden_ifv", "Warden IFV", "Autocannon, guided missiles and a machine gun. 6 seats.", 2, 29, EQUIPEMENT, SYS_PLASTICS, "ve_fa_tin_ox", "enriched");
            bonus("ve_fa_marmot_ifv", "marmot_ifv", "Marmot IFV", "Low and fast: a tank gun and an autocannon side by side. 5 seats.", 3, 29, EQUIPEMENT, SYS_PLASTICS, "ve_fa_tin_ox", "enriched");
            bonus("ve_fa_needle_aa", "needle_aa", "Needle Storm", "Anti-air tracks: four barrels and a radar that sees 120 blocks away.", 4, 29, EQUIPEMENT, SYS_PLASTICS, "ve_fa_tin_ox", "enriched");
            bonus("ve_fa_boreal_ifv", "boreal_ifv", "Boreal IFV", "Snow tracks, heavy autocannon. The fastest on tracks, 6 seats.", 5, 29, EQUIPEMENT, SYS_PLASTICS, "ve_fa_warden_ifv");
            bonus("ve_fa_fjord_runner", "fjord_runner", "Fjord Runner", "Fast assault boat: 8 seats, 27 slots, heavy machine gun aft.", 1, 26, EQUIPEMENT, SYS_PLASTICS, "ve_cutter");
            bonus("ve_fa_night_heron", "night_heron", "Night Heron", "Transport helicopter: 8 seats, 27 slots, a gunner at the right door.", 14, 24, EQUIPEMENT, SYS_RADIUM, "ra_ingot", "ve_fa_glow_hornet");
            bonus("ve_fa_bulwark_apc", "bulwark_apc", "Bulwark Carrier", "The heaviest eight-wheeler, armor in blocks. 8 seats, 27 slots.", 13, 25, EQUIPEMENT, SYS_RADIUM, "ra_ingot", "ve_fa_drover_apc");
            bonus("ve_fa_storm_petrel", "storm_petrel", "Storm Petrel", "Missile boat: guided missiles and an autocannon. 5 seats, 27 slots.", 14, 25, EQUIPEMENT, SYS_RADIUM, "ra_ingot", "ve_fa_iodine_gunboat");
            bonus("ve_fa_tundra_mbt", "tundra_mbt", "Tundra Battle Tank", "Low, quick for its size, covered in reactive bricks. 3 seats.", 12, 26, EQUIPEMENT, SYS_RADIUM, "ra_ingot", "ve_fa_warden_ifv");
            bonus("ve_fa_vanguard_mbt", "vanguard_mbt", "Vanguard Battle Tank", "Depleted uranium armor, long gun, heavy machine gun. Very thirsty.", 13, 26, EQUIPEMENT, SYS_RADIUM, "ra_ingot", "ve_fa_warden_ifv");
            bonus("ve_fa_sable_mbt", "sable_mbt", "Sable Battle Tank", "Arrow-shaped turret and the hardest hitting gun of its class. 3 seats.", 14, 26, EQUIPEMENT, SYS_RADIUM, "ra_ingot", "ve_fa_warden_ifv");
            bonus("ve_fa_bastion_mbt", "bastion_mbt", "Bastion Battle Tank", "Slow and stubborn: the thickest armor before the reactor tank.", 12, 27, EQUIPEMENT, SYS_RADIUM, "ve_fa_tundra_mbt");
            bonus("ve_fa_hammerfall_spg", "hammerfall_spg", "Hammerfall Howitzer", "Self-propelled howitzer: huge shells, very long range, thin skin.", 13, 27, EQUIPEMENT, SYS_RADIUM, "ra_ingot", "ve_fa_warden_ifv");
            bonus("ve_fa_paragon_spg", "paragon_spg", "Paragon Howitzer", "Self-propelled howitzer, quicker than the Hammerfall. 3 seats.", 14, 27, EQUIPEMENT, SYS_RADIUM, "ra_ingot", "ve_fa_warden_ifv");
            bonus("ve_fa_citadel_mbt", "citadel_mbt", "Citadel Battle Tank", "Engine in front, crew behind it, a door at the back. 4 seats.", 4, 23, EQUIPEMENT, SYS_POLONIUM, "po_ingot", "ve_isotope");
            bonus("ve_fa_iron_drake", "iron_drake", "Iron Drake", "Flying tank: autocannon, rockets, guided missiles, and 4 passengers.", 4, 25, EQUIPEMENT, SYS_POLONIUM, "po_ingot", "ve_fa_night_heron");
            bonus("ve_fa_thunder_asp", "thunder_asp", "Thunder Asp", "Tank hunter helicopter: guided missiles, rockets, chin autocannon.", 5, 25, EQUIPEMENT, SYS_POLONIUM, "po_ingot", "ve_fa_cinder_wasp");

            // PC de gestion (tools/atelier/computer.js, moteur : UraniumComputer) : une ligne par metal, tout en bonus
            bonus("pc_thorium_mainboard", "thorium_mainboard", "Thorium motherboard", "2 memory slots.", 0, 52, MATIERE, SYS_THORIUM, "th_ingot", "pc_bench");
            bonus("pc_uranium_mainboard", "uranium_mainboard", "Uranium motherboard", "2 memory slots.", 0, 52, MATIERE, SYS_URANIUM, "enriched", "pc_thorium_mainboard");
            bonus("pc_radium_mainboard", "radium_mainboard", "Radium motherboard", "3 memory slots.", 0, 52, MATIERE, SYS_RADIUM, "ra_ingot", "pc_uranium_mainboard");
            bonus("pc_polonium_mainboard", "polonium_mainboard", "Polonium motherboard", "4 memory slots.", 0, 52, MATIERE, SYS_POLONIUM, "po_ingot", "pc_radium_mainboard");
            bonus("pc_plutonium_mainboard", "plutonium_mainboard", "Plutonium motherboard", "4 memory slots.", 12, 52, MATIERE, SYS_PLUTONIUM, "pu_ingot", "pc_polonium_mainboard");
            bonus("pc_thorium_cpu", "thorium_cpu", "Thorium processor", "Runs machines up to the thorium tier.", 1, 52, MATIERE, SYS_THORIUM, "th_ingot", "pc_bench");
            bonus("pc_uranium_cpu", "uranium_cpu", "Uranium processor", "Runs machines up to the uranium tier.", 1, 52, MATIERE, SYS_URANIUM, "enriched", "pc_thorium_cpu");
            bonus("pc_radium_cpu", "radium_cpu", "Radium processor", "Runs machines up to the radium tier.", 1, 52, MATIERE, SYS_RADIUM, "ra_ingot", "pc_uranium_cpu");
            bonus("pc_polonium_cpu", "polonium_cpu", "Polonium processor", "Runs machines up to the polonium tier.", 1, 52, MATIERE, SYS_POLONIUM, "po_ingot", "pc_radium_cpu");
            bonus("pc_plutonium_cpu", "plutonium_cpu", "Plutonium processor", "Runs machines up to the plutonium tier.", 13, 52, MATIERE, SYS_PLUTONIUM, "pu_ingot", "pc_polonium_cpu");
            bonus("pc_thorium_cooler", "thorium_cooler", "Thorium CPU cooler", "Cools processors up to the thorium tier.", 2, 52, MATIERE, SYS_THORIUM, "th_ingot", "pc_bench");
            bonus("pc_uranium_cooler", "uranium_cooler", "Uranium CPU cooler", "Cools processors up to the uranium tier.", 2, 52, MATIERE, SYS_URANIUM, "enriched", "pc_thorium_cooler");
            bonus("pc_radium_cooler", "radium_cooler", "Radium CPU cooler", "Cools processors up to the radium tier.", 2, 52, MATIERE, SYS_RADIUM, "ra_ingot", "pc_uranium_cooler");
            bonus("pc_polonium_cooler", "polonium_cooler", "Polonium CPU cooler", "Cools processors up to the polonium tier.", 2, 52, MATIERE, SYS_POLONIUM, "po_ingot", "pc_radium_cooler");
            bonus("pc_plutonium_cooler", "plutonium_cooler", "Plutonium CPU cooler", "Cools processors up to the plutonium tier.", 14, 52, MATIERE, SYS_PLUTONIUM, "pu_ingot", "pc_polonium_cooler");
            bonus("pc_thorium_ram", "thorium_ram", "Thorium memory stick", "4 more machines on the screen.", 3, 52, MATIERE, SYS_THORIUM, "th_ingot", "pc_bench");
            bonus("pc_uranium_ram", "uranium_ram", "Uranium memory stick", "6 more machines on the screen.", 3, 52, MATIERE, SYS_URANIUM, "enriched", "pc_thorium_ram");
            bonus("pc_radium_ram", "radium_ram", "Radium memory stick", "10 more machines on the screen.", 3, 52, MATIERE, SYS_RADIUM, "ra_ingot", "pc_uranium_ram");
            bonus("pc_polonium_ram", "polonium_ram", "Polonium memory stick", "20 more machines on the screen.", 3, 52, MATIERE, SYS_POLONIUM, "po_ingot", "pc_radium_ram");
            bonus("pc_plutonium_ram", "plutonium_ram", "Plutonium memory stick", "40 more machines on the screen.", 15, 52, MATIERE, SYS_PLUTONIUM, "pu_ingot", "pc_polonium_ram");
            bonus("pc_thorium_gpu", "thorium_gpu", "Thorium graphics card", "Scans 16 blocks around the PC.", 4, 52, MATIERE, SYS_THORIUM, "th_ingot", "pc_bench");
            bonus("pc_uranium_gpu", "uranium_gpu", "Uranium graphics card", "Scans 24 blocks around the PC.", 4, 52, MATIERE, SYS_URANIUM, "enriched", "pc_thorium_gpu");
            bonus("pc_radium_gpu", "radium_gpu", "Radium graphics card", "Scans 32 blocks around the PC.", 4, 52, MATIERE, SYS_RADIUM, "ra_ingot", "pc_uranium_gpu");
            bonus("pc_polonium_gpu", "polonium_gpu", "Polonium graphics card", "Scans 48 blocks around the PC.", 4, 52, MATIERE, SYS_POLONIUM, "po_ingot", "pc_radium_gpu");
            bonus("pc_plutonium_gpu", "plutonium_gpu", "Plutonium graphics card", "Scans 64 blocks around the PC.", 16, 52, MATIERE, SYS_PLUTONIUM, "pu_ingot", "pc_polonium_gpu");
            bonus("pc_thorium_ssd", "thorium_ssd", "Thorium SSD", "The screen updates every 2 s.", 5, 52, MATIERE, SYS_THORIUM, "th_ingot", "pc_bench");
            bonus("pc_uranium_ssd", "uranium_ssd", "Uranium SSD", "The screen updates every 1.5 s.", 5, 52, MATIERE, SYS_URANIUM, "enriched", "pc_thorium_ssd");
            bonus("pc_radium_ssd", "radium_ssd", "Radium SSD", "The screen updates every 1 s.", 5, 52, MATIERE, SYS_RADIUM, "ra_ingot", "pc_uranium_ssd");
            bonus("pc_polonium_ssd", "polonium_ssd", "Polonium SSD", "The screen updates every 0.5 s.", 5, 52, MATIERE, SYS_POLONIUM, "po_ingot", "pc_radium_ssd");
            bonus("pc_plutonium_ssd", "plutonium_ssd", "Plutonium SSD", "The screen updates every 0.25 s.", 17, 52, MATIERE, SYS_PLUTONIUM, "pu_ingot", "pc_polonium_ssd");
            bonus("pc_thorium_psu", "thorium_psu", "Thorium power supply", "A full PC runs 16 min without a wire.", 6, 52, MATIERE, SYS_THORIUM, "th_ingot", "pc_bench");
            bonus("pc_uranium_psu", "uranium_psu", "Uranium power supply", "A full PC runs 33 min without a wire.", 6, 52, MATIERE, SYS_URANIUM, "enriched", "pc_thorium_psu");
            bonus("pc_radium_psu", "radium_psu", "Radium power supply", "A full PC runs 1 h 06 without a wire.", 6, 52, MATIERE, SYS_RADIUM, "ra_ingot", "pc_uranium_psu");
            bonus("pc_polonium_psu", "polonium_psu", "Polonium power supply", "A full PC runs 2 h 13 without a wire.", 6, 52, MATIERE, SYS_POLONIUM, "po_ingot", "pc_radium_psu");
            bonus("pc_plutonium_psu", "plutonium_psu", "Plutonium power supply", "A full PC runs 4 h 26 without a wire.", 18, 52, MATIERE, SYS_PLUTONIUM, "pu_ingot", "pc_polonium_psu");
            bonus("pc_bench", "pc_bench", "PC bench", "Put a PC case on it, then its parts one by one: motherboard, processor, cooler, memory, graphics card, SSD, power supply. Everything you add shows in the case.", 0, 53, MACHINE, SYS_THORIUM, "th_ingot", "cp_circuit");
            bonus("pc_case", "pc_case", "PC case", "Finished on the bench, it stands anywhere a wire can reach. It keeps its parts when you break it.", 1, 53, MACHINE, SYS_THORIUM, "pc_bench");
            bonus("pc_monitor", "pc_monitor", "PC screen", "Every machine around the PC on one screen: what it does, its power, and its own interface, opened from here. Better parts reach further and run higher tiers.", 2, 53, MACHINE, SYS_THORIUM, "pc_bench");
            bonus("pc_cable", "video_cable", "Video cable", "Right-click the PC, then the screen. 16 blocks at most. You get it back with the screen.", 3, 53, MATIERE, SYS_THORIUM, "pc_monitor");
            // Colosses (tools/atelier/colosses.js, moteur : UraniumColossus) : montage, pieces, ameliorations par metal
            bonus("co_bay", "colossus_bay", "Colossus assembly bay", "Build a giant robot here: torso first, then the head, the arms and the legs. It takes two pilots, or you and a copilot robot.", 0, 55, MACHINE, SYS_PLASTICS, "ve_engine");
            bonus("co_aurochs_torso", "aurochs_torso", "Aurochs torso", "The armored bull: a walking reactor under thick plates.", 0, 56, EQUIPEMENT, SYS_PLASTICS, "co_bay");
            bonus("co_aurochs_head", "aurochs_head", "Aurochs head", "Fitted by the gantry of the assembly bay.", 1, 56, EQUIPEMENT, SYS_PLASTICS, "co_aurochs_torso");
            bonus("co_aurochs_left_arm", "aurochs_left_arm", "Aurochs left arm", "Fitted by the gantry of the assembly bay.", 2, 56, EQUIPEMENT, SYS_PLASTICS, "co_aurochs_torso");
            bonus("co_aurochs_right_arm", "aurochs_right_arm", "Aurochs right arm", "Fitted by the gantry of the assembly bay.", 3, 56, EQUIPEMENT, SYS_PLASTICS, "co_aurochs_torso");
            bonus("co_aurochs_legs", "aurochs_legs", "Aurochs legs", "Fitted by the gantry of the assembly bay.", 4, 56, EQUIPEMENT, SYS_PLASTICS, "co_aurochs_torso");
            bonus("co_strix_torso", "strix_torso", "Strix torso", "The night owl: lighter and faster than the bull, with thinner armor.", 5, 56, EQUIPEMENT, SYS_PLASTICS, "co_bay");
            bonus("co_strix_head", "strix_head", "Strix head", "Fitted by the gantry of the assembly bay.", 6, 56, EQUIPEMENT, SYS_PLASTICS, "co_strix_torso");
            bonus("co_strix_left_arm", "strix_left_arm", "Strix left arm", "Fitted by the gantry of the assembly bay.", 7, 56, EQUIPEMENT, SYS_PLASTICS, "co_strix_torso");
            bonus("co_strix_right_arm", "strix_right_arm", "Strix right arm", "Fitted by the gantry of the assembly bay.", 8, 56, EQUIPEMENT, SYS_PLASTICS, "co_strix_torso");
            bonus("co_strix_legs", "strix_legs", "Strix legs", "Fitted by the gantry of the assembly bay.", 9, 56, EQUIPEMENT, SYS_PLASTICS, "co_strix_torso");
            bonus("co_thorium_colossus_weapons", "thorium_colossus_weapons", "Thorium colossus weapons", "Colossus damage +40%, and two shoulder guns.", 0, 57, EQUIPEMENT, SYS_THORIUM, "th_ingot");
            bonus("co_thorium_colossus_armor", "thorium_colossus_armor", "Thorium colossus armor", "Colossus health +25%.", 1, 57, EQUIPEMENT, SYS_THORIUM, "th_ingot");
            bonus("co_thorium_colossus_core", "thorium_colossus_core", "Thorium colossus core", "Colossus speed and jump +8%.", 2, 57, EQUIPEMENT, SYS_THORIUM, "th_ingot");
            bonus("co_uranium_colossus_weapons", "uranium_colossus_weapons", "Uranium colossus weapons", "Colossus damage +80%, and two shoulder guns.", 0, 57, EQUIPEMENT, SYS_URANIUM, "enriched", "co_thorium_colossus_weapons");
            bonus("co_uranium_colossus_armor", "uranium_colossus_armor", "Uranium colossus armor", "Colossus health +55%.", 1, 57, EQUIPEMENT, SYS_URANIUM, "enriched", "co_thorium_colossus_armor");
            bonus("co_uranium_colossus_core", "uranium_colossus_core", "Uranium colossus core", "Colossus speed and jump +16%.", 2, 57, EQUIPEMENT, SYS_URANIUM, "enriched", "co_thorium_colossus_core");
            bonus("co_radium_colossus_weapons", "radium_colossus_weapons", "Radium colossus weapons", "Colossus damage +130%, and two shoulder guns.", 0, 57, EQUIPEMENT, SYS_RADIUM, "ra_ingot", "co_uranium_colossus_weapons");
            bonus("co_radium_colossus_armor", "radium_colossus_armor", "Radium colossus armor", "Colossus health +90%.", 1, 57, EQUIPEMENT, SYS_RADIUM, "ra_ingot", "co_uranium_colossus_armor");
            bonus("co_radium_colossus_core", "radium_colossus_core", "Radium colossus core", "Colossus speed and jump +25%.", 2, 57, EQUIPEMENT, SYS_RADIUM, "ra_ingot", "co_uranium_colossus_core");
            bonus("co_polonium_colossus_weapons", "polonium_colossus_weapons", "Polonium colossus weapons", "Colossus damage +190%, and two shoulder guns.", 0, 57, EQUIPEMENT, SYS_POLONIUM, "po_ingot", "co_radium_colossus_weapons");
            bonus("co_polonium_colossus_armor", "polonium_colossus_armor", "Polonium colossus armor", "Colossus health +130%.", 1, 57, EQUIPEMENT, SYS_POLONIUM, "po_ingot", "co_radium_colossus_armor");
            bonus("co_polonium_colossus_core", "polonium_colossus_core", "Polonium colossus core", "Colossus speed and jump +35%.", 2, 57, EQUIPEMENT, SYS_POLONIUM, "po_ingot", "co_radium_colossus_core");
            bonus("co_plutonium_colossus_weapons", "plutonium_colossus_weapons", "Plutonium colossus weapons", "Colossus damage +260%, and two shoulder guns.", 12, 57, EQUIPEMENT, SYS_PLUTONIUM, "pu_ingot", "co_polonium_colossus_weapons");
            bonus("co_plutonium_colossus_armor", "plutonium_colossus_armor", "Plutonium colossus armor", "Colossus health +180%.", 13, 57, EQUIPEMENT, SYS_PLUTONIUM, "pu_ingot", "co_polonium_colossus_armor");
            bonus("co_plutonium_colossus_core", "plutonium_colossus_core", "Plutonium colossus core", "Colossus speed and jump +45%.", 14, 57, EQUIPEMENT, SYS_PLUTONIUM, "pu_ingot", "co_polonium_colossus_core");
            bonus("co_scanner", "brain_scanner", "Brain scanner", "Copies your brain on a blank neural core, to fly a colossus without a friend.", 0, 54, MACHINE, SYS_PLASTICS, "co_bay");
            bonus("co_blank_brain", "blank_brain", "Blank neural core", "What the brain scanner writes on.", 1, 54, MATIERE, SYS_PLASTICS, "co_scanner");
            bonus("co_brain", "industrial_brain", "Industrial brain", "Your brain, copied. A colossus accepts it as a second pilot.", 2, 54, MATIERE, SYS_PLASTICS, "co_blank_brain");
            process("co_brain", "brain_scanner", 1, "Stay within 3 blocks for 10 seconds. No energy.", ing("blank_brain", 1));
            bonus("co_body", "copilot_body", "Copilot body", "A robot your size. With your brain in it, it follows you and takes the other seat.", 3, 54, EQUIPEMENT, SYS_PLASTICS, "co_brain");
            bonus("co_copilot_horns", "copilot_horns", "Copilot Bull Horns", "Dresses up your copilot robot. Only for looks.", 4, 54, EQUIPEMENT, SYS_PLASTICS, "co_body");
            bonus("co_copilot_tufts", "copilot_tufts", "Copilot Owl Crest", "Dresses up your copilot robot. Only for looks.", 5, 54, EQUIPEMENT, SYS_PLASTICS, "co_body");
            bonus("co_copilot_hard_hat", "copilot_hard_hat", "Copilot Hard Hat", "Dresses up your copilot robot. Only for looks.", 6, 54, EQUIPEMENT, SYS_PLASTICS, "co_body");
            bonus("co_copilot_top_hat", "copilot_top_hat", "Copilot Top Hat", "Dresses up your copilot robot. Only for looks.", 7, 54, EQUIPEMENT, SYS_PLASTICS, "co_body");
            bonus("co_copilot_goggles", "copilot_goggles", "Copilot Goggles", "Dresses up your copilot robot. Only for looks.", 8, 54, EQUIPEMENT, SYS_PLASTICS, "co_body");
            bonus("co_copilot_visor", "copilot_visor", "Copilot Welding Visor", "Dresses up your copilot robot. Only for looks.", 9, 54, EQUIPEMENT, SYS_PLASTICS, "co_body");
            bonus("co_copilot_cape", "copilot_cape", "Copilot Cape", "Dresses up your copilot robot. Only for looks.", 4, 53, EQUIPEMENT, SYS_PLASTICS, "co_body");
            bonus("co_copilot_towers", "copilot_towers", "Copilot Cooling Towers", "Dresses up your copilot robot. Only for looks.", 5, 53, EQUIPEMENT, SYS_PLASTICS, "co_body");
            bonus("co_copilot_wings", "copilot_wings", "Copilot Owl Wings", "Dresses up your copilot robot. Only for looks.", 6, 53, EQUIPEMENT, SYS_PLASTICS, "co_body");
            bonus("co_copilot_pads", "copilot_pads", "Copilot Shoulder Pads", "Dresses up your copilot robot. Only for looks.", 7, 53, EQUIPEMENT, SYS_PLASTICS, "co_body");
            bonus("co_copilot_scarf", "copilot_scarf", "Copilot Scarf", "Dresses up your copilot robot. Only for looks.", 8, 53, EQUIPEMENT, SYS_PLASTICS, "co_body");
            bonus("co_hangar", "colossus_hangar", "Colossus storage bay", "A lift that puts a colossus away underground, safe from everything, and brings it back.", 1, 55, MACHINE, SYS_PLASTICS, "co_bay");
            // Datacenter (tools/atelier/datacenter.js, moteur : UraniumDatacenter) : tout en bonus
            bonus("dc_cabinet", "server_cabinet", "Server cabinet", "Twelve bays behind a glass door: storage cells and modules, each with its lights. Disk lights: green empty, blue in use, orange no room for new types, red full, blinking red failed. The network keeps its items there. Feed it with a power distribution unit.", 0, 60, MACHINE, SYS_RADIUM, "st_controller");
            bonus("dc_pdu", "power_distribution_unit", "Power distribution unit", "Takes 2,400 V and feeds the controller, every cabinet and every compute rack of its network within 32 blocks.", 1, 60, MACHINE, SYS_RADIUM, "dc_cabinet");
            bonus("dc_ups", "ups_module", "UPS module", "100,000 FE of reserve in a cabinet. It also keeps the storage controller alive through a power cut.", 2, 60, MATIERE, SYS_RADIUM, "dc_pdu");
            bonus("dc_genset", "backup_generator", "Backup generator", "Starts by itself when the power distribution unit runs low.", 3, 60, MACHINE, SYS_RADIUM, "dc_pdu");
            bonus("dc_fluid", "fluid_cabinet", "Fluid cabinet", "Twelve bays for fluid cells. Water cools the whole datacenter by 6 C, any liquid replaces its bucket in autocrafting, and crude oil feeds the backup generator.", 4, 60, MACHINE, SYS_RADIUM, "dc_cabinet", "st_f1k");
            bonus("dc_switch", "switch_module", "Network switch", "Faster buses and autocrafting, up to four on a network. The terminal is always instant.", 0, 61, MATIERE, SYS_RADIUM, "dc_cabinet");
            bonus("dc_console", "ops_console", "Operations console", "The whole datacenter on a wall: disks, heat, power, access, stock alerts and history.", 1, 61, MACHINE, SYS_RADIUM, "dc_cabinet");
            bonus("dc_badge", "access_badge", "Access badge", "Put your name on it, then an administrator scans it on the console and gives you your rights.", 2, 61, EQUIPEMENT, SYS_RADIUM, "dc_console");
            bonus("dc_kit", "disk_repair_kit", "Disk repair kit", "Heat, power cuts and age make disks fail. Nothing is lost: repair the disk and its content comes back.", 3, 61, EQUIPEMENT, SYS_RADIUM, "dc_cabinet");
            bonus("dc_floor", "raised_floor", "Raised floor", "Hides the network under your feet: storage blocks standing on it are linked.", 0, 62, MATIERE, SYS_RADIUM, "dc_cabinet");
            bonus("dc_tile", "perforated_tile", "Perforated tile", "Cold air in front of the cabinets: 4 C cooler, 8 C under a containment roof.", 1, 62, MATIERE, SYS_RADIUM, "dc_floor");
            bonus("dc_tray", "cable_tray", "Cable tray", "Colored fibers under the ceiling. Links storage blocks like a storage cable.", 2, 62, MATIERE, SYS_RADIUM, "dc_floor");
            bonus("dc_panel", "containment_panel", "Aisle containment", "Glass walls and roof around a server aisle.", 3, 62, MATIERE, SYS_RADIUM, "dc_floor");
            bonus("dc_roof", "containment_roof", "Containment roof", "Keeps the cold air of the perforated tiles on the cabinets.", 4, 62, MATIERE, SYS_RADIUM, "dc_panel");
            bonus("dc_raid", "raid_controller", "RAID controller", "One failed disk keeps working, and is rebuilt on an empty one. Costs a quarter of the capacity.", 0, 60, MATIERE, SYS_POLONIUM, "po_ingot", "dc_cabinet");
            bonus("dc_compress", "compression_module", "Compression module", "50% more capacity in the cabinet, for more power and more heat.", 1, 60, MATIERE, SYS_POLONIUM, "po_ingot", "dc_cabinet");
            bonus("dc_tapes", "tape_library", "Tape library", "A robot that archives what nobody uses. Huge and slow: ask for an item on the operations console.", 12, 60, MACHINE, SYS_PLUTONIUM, "pu_ingot", "dc_console");
            bonus("dc_tape", "tape_cartridge", "Tape cartridge", "16,777,216 bytes, 255 types.", 13, 60, MATIERE, SYS_PLUTONIUM, "dc_tapes");
            bonus("dc_link", "datacenter_link", "Datacenter link", "Two sites, one storage, at any distance and in any dimension.", 12, 61, MACHINE, SYS_PLUTONIUM, "pu_ingot", "dc_cabinet");
            bonus("dc_key", "site_link_key", "Site link key", "Right-click one datacenter link, then the other.", 13, 61, EQUIPEMENT, SYS_PLUTONIUM, "dc_link");
            // Securite (tools/atelier/securite.js, moteur : UraniumSecurity) : tout en bonus
            bonus("sec_door", "badge_door", "Badge door", "A door that reads the badge in your hand. Its owner sneaks and right-clicks with a badge to accept it.", 0, 64, MACHINE, SYS_RADIUM, "dc_badge");
            bonus("sec_reader", "badge_reader", "Badge reader", "Redstone for three seconds when an accepted badge is shown: it opens any door or machine.", 1, 64, MACHINE, SYS_RADIUM, "dc_badge");
            bonus("sec_keypad", "keypad", "Keypad", "The same with a code of 4 to 8 digits. Three mistakes lock it for 30 seconds.", 2, 64, MACHINE, SYS_RADIUM, "sec_reader");
            bonus("sec_laser", "laser_emitter", "Laser emitter", "Two of them face to face, up to 8 blocks apart. Who cuts the beam without being accepted starts the alarm.", 3, 64, MACHINE, SYS_RADIUM, "sec_reader");
            bonus("sec_siren", "security_siren", "Security siren", "Sounds with redstone, or when a laser within 24 blocks is crossed.", 4, 64, MACHINE, SYS_RADIUM, "sec_laser");
            bonus("sec_camera", "security_camera", "Security camera", "Put it on a wall and watch its picture on an operations console.", 0, 65, MACHINE, SYS_RADIUM, "dc_console");
            bonus("sec_wall", "armored_wall", "Armored wall", "Only the player who placed it can break it. Explosions do nothing to it.", 1, 65, MATIERE, SYS_RADIUM, "dc_panel");
            bonus("sec_glass", "armored_glass", "Armored glass", "The same, to see through.", 2, 65, MATIERE, SYS_RADIUM, "sec_wall");
            bonus("sec_face", "face_reader", "Face reader", "Opens to the people it knows, just by looking at it. A face cannot be stolen like a badge or a code.", 4, 65, MACHINE, SYS_RADIUM, "sec_reader");
            bonus("sec_vault", "armored_door", "Armored door", "Deaf to redstone: only the badge, face and code readers of its owner, within 4 blocks, open it.", 3, 65, MACHINE, SYS_RADIUM, "sec_wall", "sec_reader");
            // Kaijus (tools/atelier/kaijus.js, moteur : UraniumKaiju)
            bonus("kj_lure", "seismic_lure", "Seismic lure", "Calls a kaiju out of the ground, 40 blocks away. One may also come by itself while you pilot a colossus. The better your colossus, the stronger the kaiju.", 2, 55, EQUIPEMENT, SYS_PLASTICS, "co_bay");
            // sacs a dos, marteaux, aimant, foreuse (tools/atelier/equipement.js)
            bonus("pk_lead", "lead_backpack", "Lead backpack", "18 slots. Open it from any slot with {pack}. Shielding: nothing inside irradiates you. The other packs let half of it through.", 0, 19, EQUIPEMENT, SYS_METALS, "lead");
            bonus("mh_lead", "lead_mining_hammer", "Lead mining hammer", "Digs 3 x 3. Slow, but it lasts. Cast at the weapon foundry. Press {dig} to dig one block at a time.", 0, 20, EQUIPEMENT, SYS_METALS, "lead");
            bonus("pk_bismuth", "bismuth_backpack", "Bismuth backpack", "18 slots. Open it from any slot with {pack}. Collector: what you pick up goes inside, if there is already some of it there.", 1, 62, EQUIPEMENT, SYS_POLONIUM, "po_bismuth");
            bonus("mh_bismuth", "bismuth_mining_hammer", "Bismuth mining hammer", "Digs 3 x 3. Brittle, but enchantments love it. Cast at the weapon foundry. Press {dig} to dig one block at a time.", 1, 63, EQUIPEMENT, SYS_POLONIUM, "po_bismuth");
            bonus("pk_steel", "steel_backpack", "Steel backpack", "27 slots. Open it from any slot with {pack}. Restock: keeps the stacks of your hotbar full with what is inside.", 1, 19, EQUIPEMENT, SYS_METALS, "steel");
            bonus("mh_steel", "steel_mining_hammer", "Steel mining hammer", "Digs 3 x 3. Cast at the weapon foundry. Press {dig} to dig one block at a time.", 1, 20, EQUIPEMENT, SYS_METALS, "steel");
            bonus("pk_thorium", "thorium_backpack", "Thorium backpack", "27 slots. Open it from any slot with {pack}. Smelter: smelts the ores inside, one every two seconds, with its decay heat.", 0, 59, EQUIPEMENT, SYS_THORIUM, "th_ingot");
            bonus("mh_thorium", "thorium_mining_hammer", "Thorium mining hammer", "Digs 3 x 3, fast. Cast at the weapon foundry. Press {dig} to dig one block at a time.", 0, 60, EQUIPEMENT, SYS_THORIUM, "th_ingot");
            bonus("pk_uranium", "uranium_backpack", "Uranium backpack", "36 slots. Open it from any slot with {pack}. Charger: charges what is electric in your inventory: 40 FE per tick.", 0, 59, EQUIPEMENT, SYS_URANIUM, "depleted");
            bonus("mh_uranium", "uranium_mining_hammer", "Uranium mining hammer", "Digs 3 x 3, two blocks deep. Cast at the weapon foundry. Press {dig} to dig one block at a time.", 0, 60, EQUIPEMENT, SYS_URANIUM, "depleted");
            bonus("pk_radium", "radium_backpack", "Radium backpack", "36 slots. Open it from any slot with {pack}. Glow: you see in the dark while you carry it.", 0, 67, EQUIPEMENT, SYS_RADIUM, "ra_ingot");
            bonus("mh_radium", "radium_mining_hammer", "Radium mining hammer", "Digs 5 x 5. Cast at the weapon foundry. Press {dig} to dig one block at a time.", 0, 68, EQUIPEMENT, SYS_RADIUM, "ra_ingot");
            bonus("pk_polonium", "polonium_backpack", "Polonium backpack", "45 slots. Open it from any slot with {pack}. Compactor: presses nuggets into ingots and ingots into blocks.", 0, 62, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
            bonus("mh_polonium", "polonium_mining_hammer", "Polonium mining hammer", "Digs 5 x 5, fast. Cast at the weapon foundry. Press {dig} to dig one block at a time.", 0, 63, EQUIPEMENT, SYS_POLONIUM, "po_ingot");
            bonus("pk_plutonium", "plutonium_backpack", "Plutonium backpack", "54 slots. Open it from any slot with {pack}. Vault: stays with you when you die. Fire and lava cannot burn it.", 12, 63, EQUIPEMENT, SYS_PLUTONIUM, "pu_ingot");
            bonus("mh_plutonium", "plutonium_mining_hammer", "Plutonium mining hammer", "Digs 7 x 7. Costs 24 ingots, and takes its time. Cast at the weapon foundry. Press {dig} to dig one block at a time.", 12, 64, EQUIPEMENT, SYS_PLUTONIUM, "pu_ingot");
            bonus("gr_magnet", "electric_magnet", "Electric magnet", "Pulls the items on the ground, 7 blocks around you. {magnet} turns it on and off. Sneak + right-click a battery to charge it.", 2, 59, EQUIPEMENT, SYS_URANIUM, "battery");
            bonus("gr_drill", "electric_drill", "Electric drill", "Digs 3 x 3, stone and earth alike, and never wears out. 80 FE per block. Press {dig} to dig one block at a time.", 3, 59, EQUIPEMENT, SYS_URANIUM, "battery");
            // Arctos, Empusa, sismographe (tools/atelier/geants_plus.js)
            bonus("co_arctos_torso", "arctos_torso", "Arctos torso", "The assault bear: the thickest hull, two missile racks, and a dome that shelters the whole team.", 0, 58, EQUIPEMENT, SYS_PLASTICS, "co_bay");
            bonus("co_arctos_head", "arctos_head", "Arctos head", "Fitted by the gantry of the assembly bay.", 1, 58, EQUIPEMENT, SYS_PLASTICS, "co_arctos_torso");
            bonus("co_arctos_left_arm", "arctos_left_arm", "Arctos left arm", "Fitted by the gantry of the assembly bay.", 2, 58, EQUIPEMENT, SYS_PLASTICS, "co_arctos_torso");
            bonus("co_arctos_right_arm", "arctos_right_arm", "Arctos right arm", "Fitted by the gantry of the assembly bay.", 3, 58, EQUIPEMENT, SYS_PLASTICS, "co_arctos_torso");
            bonus("co_arctos_legs", "arctos_legs", "Arctos legs", "Fitted by the gantry of the assembly bay.", 4, 58, EQUIPEMENT, SYS_PLASTICS, "co_arctos_torso");
            bonus("co_empusa_torso", "empusa_torso", "Empusa torso", "The mantis: the fastest of all and the most fragile. Its scythes give it back part of its hull.", 5, 58, EQUIPEMENT, SYS_PLASTICS, "co_bay");
            bonus("co_empusa_head", "empusa_head", "Empusa head", "Fitted by the gantry of the assembly bay.", 6, 58, EQUIPEMENT, SYS_PLASTICS, "co_empusa_torso");
            bonus("co_empusa_left_arm", "empusa_left_arm", "Empusa left arm", "Fitted by the gantry of the assembly bay.", 7, 58, EQUIPEMENT, SYS_PLASTICS, "co_empusa_torso");
            bonus("co_empusa_right_arm", "empusa_right_arm", "Empusa right arm", "Fitted by the gantry of the assembly bay.", 8, 58, EQUIPEMENT, SYS_PLASTICS, "co_empusa_torso");
            bonus("co_empusa_legs", "empusa_legs", "Empusa legs", "Fitted by the gantry of the assembly bay.", 9, 58, EQUIPEMENT, SYS_PLASTICS, "co_empusa_torso");
            bonus("kj_seismograph", "seismograph", "Seismograph", "Gives the distance and direction of the nearest kaiju and the nearest colossus.", 3, 55, EQUIPEMENT, SYS_PLASTICS, "kj_lure");
            // Coulee (tools/atelier/coulee.js, moteur : UraniumCasting)
            bonus("cast_foundry", "weapon_foundry", "Weapon foundry", "Casts every blade, shield, tool, barrel and receiver. Quench the metal at the right heat: a perfect one hits a quarter harder and lasts twice as long, a bad one cracks.", 3, 57, MACHINE, SYS_THORIUM, "th_ingot");
            bonus("cast_booth", "casting_booth", "Casting booth", "Pours your armor straight on your body, piece by piece. A masterwork piece gives an extra heart and lasts twice as long. A cracked one costs a heart and breaks the set.", 4, 57, MACHINE, SYS_THORIUM, "cast_foundry");
            bonus("cast_liner", "casting_liner", "Casting liner", "Wear it under the molten metal, or burn. One per visit to the booth.", 5, 57, EQUIPEMENT, SYS_THORIUM, "cast_booth");
            bonus("fd_glowfin", "raw_glowfin", "Raw glowfin", "Schools of them swim in the oceans. Night vision, 15 seconds.", 0, 11, MATIERE, SYS_METALS, "start");
            bonus("fd_grilled", "grilled_glowfin", "Grilled glowfin", "Night vision, 2 minutes.", 1, 11, MATIERE, SYS_METALS, "fd_glowfin");
            bonus("fd_claw", "crawler_claw", "Brine crawler claw", "From the crabs of the ocean floor. Raw, it slows you.", 0, 12, MATIERE, SYS_METALS, "start");
            bonus("fd_boiled", "boiled_claw", "Boiled claw", "Resistance, 45 seconds.", 1, 12, MATIERE, SYS_METALS, "fd_claw");
            bonus("fd_gel", "drifter_gel", "Drifter gel", "From moon drifters. Slow falling, but blind for 4 seconds.", 0, 13, MATIERE, SYS_METALS, "start");
            bonus("fd_ration", "field_ration", "Field ration", "Very filling, and 2 extra hearts for a minute.", 1, 13, MATIERE, SYS_METALS, "start");
            bonus("fd_cake", "yellowcake_slice", "Slice of yellowcake", "Haste II. Each slice within 5 minutes irradiates twice as much as the last.", 4, 20, MATIERE, SYS_URANIUM, "yellowcake");
            bonus("fd_candy", "iodine_candy", "Iodine candy", "Radiation -60. Small, but you can keep eating.", 9, 16, MATIERE, SYS_PLASTICS, "md_iodine");
            bonus("fd_fillet", "irradiated_fillet", "Irradiated fillet", "From isotope carps. Cook it first.", 2, 17, MATIERE, SYS_RADIUM, "portal");
            bonus("fd_seared", "seared_fillet", "Seared fillet", "Strength, 40 seconds, and a little radiation.", 3, 17, MATIERE, SYS_RADIUM, "fd_fillet");
            bonus("fd_jelly", "coolant_jelly", "Coolant jelly", "Fire resistance, 90 seconds, and a little radiation.", 2, 18, MATIERE, SYS_RADIUM, "portal");
            bonus("fd_can", "dented_can", "Dented can", "In the chests of the Wasteland. Heals you or poisons you: one chance in two.", 3, 18, MATIERE, SYS_RADIUM, "portal");
            bonus("fd_salad", "glow_sprout_salad", "Glow sprout salad", "Speed, 90 seconds. Everybody sees you.", 4, 17, MATIERE, SYS_RADIUM, "portal");
            bonus("fd_skewer", "mutant_skewer", "Mutant skewer", "Jump, strength, levitation or weakness. You find out by eating it.", 4, 18, MATIERE, SYS_RADIUM, "portal");
            bonus("fd_stew", "wasteland_stew", "Wasteland stew", "The most filling meal of the mod. Heals, and irradiates a little.", 5, 17, MATIERE, SYS_RADIUM, "fd_seared", "fd_skewer");
            bonus("fd_bread", "ash_bread", "Ash bread", "Cures poison, nausea, hunger and weakness.", 2, 19, MATIERE, SYS_RADIUM, "portal");
            bonus("fd_coffee", "black_coffee", "Reactor-black coffee", "Speed II and haste II for a minute. Then you pay for it.", 3, 19, MATIERE, SYS_RADIUM, "portal");
            bonus("fd_tonic", "bitter_tonic", "Bitter tonic", "Radiation -120. It comes back up ten seconds later.", 4, 19, MATIERE, SYS_RADIUM, "portal");
            bonus("fd_chili", "corium_chili", "Corium chili", "Strength II, and you catch fire. Good with fire resistance.", 5, 19, MATIERE, SYS_RADIUM, "portal");
            bonus("fd_syrup", "silent_syrup", "Silent syrup", "Removes all radiation, and halves it for 3 minutes.", 8, 12, MATIERE, SYS_POLONIUM, "rl_extract");

            // --- Almanach des mobs (touche M) ---
            mob("poissonchatte", "Mutated catfish", "poissonchatte_spawn_egg", "Aquatic mob.",
                    drop("minecraft:cod", 1, 2, 100), drop("fissionwaste", 1, 1, 30));
            mob("crystalstag", "Crystal stag", "crystalstag_spawn_egg", "Rideable; tempted by raw radium ore.",
                    drop("radiferouscrystal", 1, 2, 50));
            // creatures de la dimension nucleaire (UraniumWasteland)
            mob("isotope_hound", "Isotope Hound", "isotope_hound_spawn_egg", "Hunts in packs. When it crouches, it is about to pounce: step aside.",
                    drop("minecraft:bone", 1, 2, 100), drop("rawuranium", 1, 1, 40));
            mob("waste_roach", "Waste Roach", "waste_roach_spawn_egg", "Often keeps running for a few seconds without its head. Hit it again.",
                    drop("cruched_rawuranium", 1, 1, 20));
            mob("drum_crab", "Drum Crab", "drum_crab_spawn_egg", "Looks like an old waste drum until you come close. Hides in it when hurt.",
                    drop("minecraft:iron_nugget", 3, 7, 100), drop("lingotdeplomb", 1, 1, 50), drop("fissionwaste", 1, 1, 35));
            mob("lost_liquidator", "Lost Liquidator", "lost_liquidator_spawn_egg", "Its Geiger counter clicks faster as it gets closer. Leaves gas behind when it dies.",
                    drop("pepitedeplomb", 1, 4, 100), drop("geigercounter", 1, 1, 4), drop("hazmat_suit_helmet", 1, 1, 2), drop("hazmat_suit_chestplate", 1, 1, 2), drop("hazmat_suit_leggings", 1, 1, 2), drop("hazmat_suit_boots", 1, 1, 2));
            mob("twin_vulture", "Twin Vulture", "twin_vulture_spawn_egg", "Circles above you, then dives. Shoot it, or hit it when it lands on you.",
                    drop("minecraft:feather", 1, 3, 100), drop("minecraft:phantom_membrane", 1, 1, 20));
            mob("elephant_foot", "Elephant's Foot", "elephant_foot_spawn_egg", "Living corium. Do not stay close, do not walk on its trail. Weak in water.",
                    drop("fissionwaste", 1, 2, 100), drop("depleteduranium", 1, 3, 60), drop("minecraft:magma_cream", 1, 2, 40));
            mob("cherenkov_jelly", "Cherenkov Jelly", "cherenkov_jelly_spawn_egg", "Peaceful, but it stings when touched and blinds you when hit.",
                    drop("minecraft:prismarine_crystals", 1, 3, 100), drop("minecraft:glow_ink_sac", 1, 1, 40));
            mob("radshroom", "Radshroom", "radshroom_spawn_egg", "Friendly. It eats radiation: stay near it, or feed it fission waste to be cured.",
                    drop("minecraft:red_mushroom", 1, 2, 50), drop("minecraft:brown_mushroom", 1, 2, 50));
            mob("rod_scorpion", "Rod Scorpion", "rod_scorpion_spawn_egg", "Claws, stinger up close, fuel needles from afar. The red circle is the stinger.",
                    drop("uraniumpellet", 1, 3, 100), drop("fuelrod", 1, 1, 50));
            mob("unstable_nucleus", "Unstable Nucleus", "unstable_nucleus_spawn_egg", "Kill it before it splits: the blast sets off the other nuclei around.",
                    drop("enricheduranium", 1, 1, 60), drop("uraniumpellet", 1, 2, 50));
            mob("cesium_toad", "Cesium Toad", "cesium_toad_spawn_egg", "Its tongue pulls you in. Cesium hates water: a bucket is enough to blow it up.",
                    drop("minecraft:slime_ball", 1, 2, 100), drop("fissionwaste", 1, 1, 15));
            mob("radon_wraith", "Radon Wraith", "radon_wraith_spawn_egg", "Goes through walls and chokes you. Fades in daylight. Arrows barely touch it.",
                    drop("minecraft:amethyst_shard", 1, 2, 70), drop("minecraft:ghast_tear", 1, 1, 10));
            mob("bone_seeker", "Bone Seeker", "bone_seeker_spawn_egg", "Skeleton full of strontium 90. Throws its own ribs, and they weaken you.",
                    drop("minecraft:bone", 1, 3, 100), drop("minecraft:bone_meal", 1, 2, 50));
            mob("tritium_firefly", "Tritium Firefly", "tritium_firefly_spawn_egg", "Peaceful. Catch it with a glass bottle: 2 minutes of night vision.",
                    drop("minecraft:glowstone_dust", 1, 1, 100));
            mob("sunflower_sentinel", "Sunflower Sentinel", "sunflower_sentinel_spawn_egg", "Shoots seeds by day, sleeps at night. It never moves.",
                    drop("minecraft:sunflower", 1, 1, 100), drop("cruched_rawuranium", 1, 1, 40));
            mob("red_pine", "Red Pine", "red_pine_spawn_egg", "Walking tree of the Red Forest. Leave the orange circle or its roots hold you. Burns well.",
                    drop("minecraft:spruce_log", 2, 5, 100), drop("minecraft:resin_clump", 1, 3, 60));
            mob("coolant_eel", "Coolant Eel", "coolant_eel_spawn_egg", "Lives in water and shocks everything around it. Get out of the water.",
                    drop("minecraft:prismarine_shard", 1, 2, 100), drop("minecraft:copper_ingot", 1, 1, 40));
            mob("wormwood_boar", "Wormwood Boar", "wormwood_boar_spawn_egg", "Leaves you alone unless you stay too close or hit it. Lure it into a wall.",
                    drop("minecraft:porkchop", 1, 3, 100), drop("minecraft:leather", 1, 1, 50));
            mob("ashmane", "Ashmane", "ashmane_spawn_egg", "Fast horse, right click to ride. Riding it slowly lowers your radiation.",
                    drop("minecraft:leather", 1, 2, 100), drop("radiferouscrystal", 1, 1, 15));
            mob("control_spider", "Control Spider", "control_spider_spawn_egg", "Shoots control rods that slow you down, then comes to bite.",
                    drop("minecraft:string", 1, 3, 100), drop("pepitedeplomb", 1, 2, 100), drop("minecraft:spider_eye", 1, 1, 30));
            mob("slag_mole", "Slag Mole", "slag_mole_spawn_egg", "Digs under you. When the ground moves, run: the circle shows where it comes out.",
                    drop("minecraft:raw_iron", 1, 2, 100), drop("minecraft:raw_copper", 1, 3, 60), drop("rawthorium", 1, 1, 30));
            mob("trench_worm", "Trench Worm", "trench_worm_spawn_egg", "Hides in the ground and bursts out next to you. Its acid leaves puddles.",
                    drop("rawuranium", 1, 3, 100), drop("minecraft:clay_ball", 1, 3, 100));
            mob("ash_bear", "Ash Bear", "ash_bear_spawn_egg", "Two heavy swipes. Its roar slows you and makes it faster.",
                    drop("minecraft:beef", 1, 3, 100), drop("minecraft:leather", 1, 2, 100));
            mob("lamp_moth", "Lamp Moth", "lamp_moth_spawn_egg", "Harmless until you hold a torch in the dark. Its dust makes you sick.",
                    drop("minecraft:string", 1, 1, 100), drop("minecraft:blaze_powder", 1, 1, 40));
            mob("sump_rat", "Sump Rat", "sump_rat_spawn_egg", "Steals a stack from your bag and runs. Kill it to get everything back.",
                    drop("minecraft:rotten_flesh", 1, 1, 60));
            mob("cable_centipede", "Cable Centipede", "cable_centipede_spawn_egg", "Its electric arc jumps from one player to the next. Spread out.",
                    drop("minecraft:copper_ingot", 1, 3, 100), drop("copper_coil", 1, 1, 20));
            mob("survey_drone", "Survey Drone", "survey_drone_spawn_egg", "Scans you, then calls every monster nearby. Break the red beam: hide.",
                    drop("minecraft:redstone", 1, 3, 100), drop("circuit_board", 1, 1, 20), drop("electric_motor", 1, 1, 15));
            mob("roof_rover", "Roof Rover", "roof_rover_spawn_egg", "Pushes you around with its blade. After a charge it overheats: double damage.",
                    drop("minecraft:iron_ingot", 1, 3, 100), drop("steel", 1, 2, 50), drop("electric_motor", 1, 1, 25));
            mob("lead_golem", "Lead Golem", "lead_golem_spawn_egg", "Protects players from monsters and radiation. Lead ingot: heals it, and it follows you.",
                    drop("lingotdeplomb", 2, 4, 100));
            mob("glass_snail", "Glass Snail", "glass_snail_spawn_egg", "Peaceful. Its glass shell sends arrows back to you.",
                    drop("minecraft:glass", 1, 2, 100), drop("minecraft:slime_ball", 1, 1, 50));
            mob("sarcophagus_tortoise", "Sarcophagus Tortoise", "sarcophagus_tortoise_spawn_egg", "Peaceful if you are. You can stand on its back. Stomps when it is hit.",
                    drop("reinforcedconcrete", 2, 4, 100), drop("minecraft:turtle_scute", 1, 1, 40));
            mob("plasma_mosquito", "Plasma Mosquito", "plasma_mosquito_spawn_egg", "Holds on to you and drinks. Any hit makes it let go.",
                    drop("minecraft:redstone", 1, 1, 60));
            mob("spore_puffer", "Spore Puffer", "spore_puffer_spawn_egg", "Swells and bursts into a poison cloud. Kill it from a distance.",
                    drop("minecraft:gunpowder", 1, 2, 100), drop("yellowcake", 1, 1, 25));
            mob("tripod_hen", "Tripod Hen", "tripod_hen_spawn_egg", "Peaceful. Lays raw uranium from time to time. Wheat seeds make it faster.",
                    drop("minecraft:chicken", 1, 1, 100), drop("minecraft:feather", 1, 2, 70));
            mob("iodine_goat", "Iodine Goat", "iodine_goat_spawn_egg", "Leave it alone or it charges. Milk it with a bucket: -150 radiation dose.",
                    drop("minecraft:mutton", 1, 2, 100), drop("minecraft:amethyst_shard", 1, 1, 30));
            mob("yellowcake_slime", "Yellowcake Slime", "yellowcake_slime_spawn_egg", "Jumps to crush you, then splits into three.",
                    drop("yellowcake", 1, 2, 70), drop("minecraft:slime_ball", 1, 1, 100));
            mob("scalpel_mantis", "Scalpel Mantis", "scalpel_mantis_spawn_egg", "Dashes straight through you. The green line shows where.",
                    drop("minecraft:iron_nugget", 2, 5, 100), drop("steel", 1, 1, 40));
            mob("shard_roller", "Shard Roller", "shard_roller_spawn_egg", "Rolls, bounces off walls, and breaks into needles when it dies.",
                    drop("rawuranium", 1, 1, 60), drop("minecraft:amethyst_shard", 1, 1, 40));
            mob("haunted_glovebox", "Haunted Glovebox", "haunted_glovebox_spawn_egg", "Its gloves grab and shake you. Hit it to break free.",
                    drop("plasticsheet", 1, 2, 60), drop("minecraft:glass_pane", 1, 3, 100));
            mob("tower_strider", "Tower Strider", "tower_strider_spawn_egg", "The biggest creature here, and rare. Stay out of its steam.",
                    drop("reinforcedconcrete", 3, 6, 100), drop("uraniumpellet", 2, 4, 100), drop("fuelrod", 1, 1, 100));
            // mini-boss (UraniumMinibosses) : rares, facultatifs, un materiau unique chacun
            mob("turbine_warden", "Turbine Warden", "turbine_warden_spawn_egg", "Mini-boss, Coolant Marsh and Dead City. Armoured in front. After it blows, its rotor stalls: double damage.",
                    drop("warden_rotor", 1, 2, 100), drop("steel", 4, 8, 100), drop("electric_motor", 1, 2, 60));
            mob("dosimetrist", "The Dosimetrist", "dosimetrist_spawn_egg", "Mini-boss, Nuclear Winter and Red Forest. Blind. Stand still or sneak when it pulses and it loses you.",
                    drop("resonant_dosimeter", 1, 1, 100), drop("lingotdeplomb", 3, 6, 100), drop("copper_coil", 1, 2, 60));
            mob("glass_widow", "Glass Widow", "glass_widow_spawn_egg", "Mini-boss, Trinitite Desert. Her glass throws bullets back. Break the six plates up close, then shoot.",
                    drop("vitrified_lens", 1, 2, 100), drop("trinitite", 6, 12, 100), drop("enricheduranium", 1, 2, 40));
            mob("crucible", "The Crucible", "crucible_spawn_egg", "Mini-boss, Corium Badlands. Heats up until it melts down. Water cools it: cold metal is brittle.",
                    drop("crucible_heart", 1, 2, 100), drop("depleteduranium", 3, 6, 100), drop("minecraft:netherite_scrap", 1, 1, 35));
            mob("spore_mother", "Spore Mother", "spore_mother_spawn_egg", "Mini-boss, Mutant Grove. Nothing hurts her while her nurses live. Follow the beams.",
                    drop("matriarch_spore", 1, 2, 100), drop("minecraft:shroomlight", 2, 4, 100), drop("yellowcake", 1, 3, 50));
            // Kaijus (UraniumKaiju) : a combattre en colosse
            mob("testudon", "Testudon", "seismic_lure", "Kaiju. A slow basalt tortoise with a corium crater on its back. Leave the circles before the bombs land.",
                    drop("testudon_plate", 1, 1, 100), drop("steel_plate", 12, 20, 100), drop("enricheduranium", 6, 10, 100), drop("minecraft:diamond", 2, 5, 100)); // kaiju
            mob("ardevor", "Ardevor", "seismic_lure", "Kaiju. A giant ash heron, fast and fragile. Its sonic beam follows a straight line: walk sideways.",
                    drop("ardevor_crest", 1, 1, 100), drop("steel_plate", 12, 20, 100), drop("enricheduranium", 6, 10, 100), drop("minecraft:diamond", 2, 5, 100)); // kaiju
            mob("pagurok", "Pagurok", "seismic_lure", "Kaiju. A hermit crab living in a cooling tower. Its big claw hits hardest, and its steam pushes you back.",
                    drop("pagurok_gland", 1, 1, 100), drop("steel_plate", 12, 20, 100), drop("enricheduranium", 6, 10, 100), drop("minecraft:diamond", 2, 5, 100)); // kaiju
            mob("voltigar", "Voltigar", "seismic_lure", "Kaiju. A high-voltage salamander. Lightning falls where you stood: never stop moving. Its discharges strike close, then far, then close again.",
                    drop("voltigar_coil", 1, 1, 100), drop("steel_plate", 12, 20, 100), drop("enricheduranium", 6, 10, 100), drop("minecraft:diamond", 2, 5, 100)); // kaiju +
            mob("mycodon", "Mycodon", "seismic_lure", "Kaiju. A giant sloth eaten by mushrooms. Leave its spore clouds. When it takes root it heals: hit it hard to break the bloom.",
                    drop("mycodon_heart", 1, 1, 100), drop("steel_plate", 12, 20, 100), drop("enricheduranium", 6, 10, 100), drop("minecraft:diamond", 2, 5, 100)); // kaiju +
            // vie marine (UraniumAquatics)
            mob("glowfin", "Glowfin", "glowfin_spawn_egg", "Oceans. Swims in schools and flees. Lights the water at night.",
                    drop("raw_glowfin", 1, 1, 100), drop("minecraft:glow_ink_sac", 1, 1, 10));
            mob("moon_drifter", "Moon Drifter", "moon_drifter_spawn_egg", "Oceans. Peaceful, but touching it poisons you.",
                    drop("drifter_gel", 1, 2, 100), drop("minecraft:glow_ink_sac", 1, 1, 25));
            mob("brine_crawler", "Brine Crawler", "brine_crawler_spawn_egg", "Ocean floor. Leaves you alone unless you hit it. Its shell stops half of an arrow.",
                    drop("crawler_claw", 1, 2, 100), drop("minecraft:prismarine_shard", 1, 2, 50));
            mob("trench_maw", "Trench Maw", "trench_maw_spawn_egg", "Deep oceans, below Y 40. When everything goes dark, it is about to charge. It drags you down.",
                    drop("raw_glowfin", 2, 4, 100), drop("minecraft:prismarine_crystals", 2, 4, 100), drop("drifter_gel", 1, 2, 60), drop("minecraft:nautilus_shell", 1, 1, 12));
            mob("isotope_carp", "Isotope Carp", "isotope_carp_spawn_egg", "Waters of the Wasteland. Flees. Hitting it up close irradiates you.",
                    drop("irradiated_fillet", 1, 2, 100), drop("fissionwaste", 1, 1, 8));
            mob("coolant_leech", "Coolant Leech", "coolant_leech_spawn_egg", "Coolant sea and marsh. Comes in groups, and heals with what it takes from you.",
                    drop("minecraft:slime_ball", 1, 1, 60), drop("drifter_gel", 1, 1, 25));
            mob("sludge_turtle", "Sludge Turtle", "sludge_turtle_spawn_egg", "Waters of the Wasteland. Peaceful. Hit once, it hides, and almost nothing hurts it.",
                    drop("minecraft:turtle_scute", 1, 2, 100), drop("lingotdeplomb", 1, 3, 60), drop("coolant_reed", 1, 2, 60));
            mob("vaelkor", "Vaelkor", "vaelkor_spawn_egg", "Boss, opens plastics. His altar stands in the Molten Bastion, in the Wasteland. Takes a meltdown sigil.",
                    drop("vaelkor_greatsword", 1, 1, 100), drop("disc_vaelkor", 1, 1, 100), drop("enricheduranium", 8, 8, 100), drop("fuelrod", 2, 2, 100), drop("vaelkor_essence", 1, 1, 100), drop("knight_plate", 4, 4, 100), drop("vaelkor_visor", 1, 1, 100));
            mob("thoriumboss", "Donar", "thoriumboss_spawn_egg", "Boss, opens uranium. His altar stands in the Broken Torus, in the Wasteland. Takes a fusion beacon.",
                    drop("donar_hammer", 1, 1, 100), drop("disc_donar", 1, 1, 100), drop("enricheduranium", 4, 4, 100), drop("donar_essence", 1, 1, 100), drop("thunder_coil", 3, 3, 100), drop("storm_band", 1, 1, 100));
            mob("bakel", "Bakel", "bakel_spawn_egg", "Boss, opens radium. Its altar stands in the Dead Plastic Works, in the Wasteland. Takes a master mold. The blue circles make it brittle.",
                    drop("polymer_maul", 1, 1, 100), drop("disc_bakel", 1, 1, 100), drop("plasticsheet", 24, 24, 100), drop("steel", 12, 12, 100));
            mob("orlogar", "Orlogar", "orlogar_spawn_egg", "Boss, opens polonium. His altar stands in the Stopped Clock, in the Wasteland. Takes a winding key.",
                    drop("minute_hand", 1, 1, 100), drop("disc_orlogar", 1, 1, 100), drop("stopped_watch", 1, 1, 100), drop("orlogar_essence", 1, 1, 100), drop("eternal_escapement", 2, 2, 100));
            mob("vesper", "Vesper", "vesper_spawn_egg", "Boss, opens plutonium. Her altar stands in the Masked Theatre, in the Wasteland. Takes a masked invitation.",
                    drop("vesper_needle", 1, 1, 100), drop("disc_vesper", 1, 1, 100), drop("antidote_charm", 1, 1, 100), drop("poloniumingot", 6, 6, 100), drop("vesper_essence", 1, 1, 100), drop("silent_extract", 3, 3, 100));
            mob("demon_core", "Rufus, the Demon Core", "demon_core_spawn_egg", "Boss, opens fusion. Sleeps in Ground Zero, reached with a critical assembly.",
                    drop("slotin_screwdriver", 1, 1, 100), drop("disc_rufus", 1, 1, 100), drop("sleeping_core", 1, 1, 100), drop("trinitite", 8, 8, 100), drop("plutoniumcore", 4, 4, 100), drop("enricheduranium", 24, 24, 100), drop("rufus_essence", 1, 1, 100), drop("critical_shard", 3, 3, 100), drop("critical_dial", 1, 1, 100));
            mob("uriel", "Uriel, the First Light", "uriel_spawn_egg", "Boss. Waits in the Empyrean. Set a Halo of Trinity on the altar of the First Dawn, in the Wasteland.",
                    drop("fiat_lux", 1, 1, 100), drop("disc_uriel", 1, 1, 100), drop("wings_of_uriel", 1, 1, 100), drop("trinitite", 16, 16, 100), drop("plutoniumcore", 2, 2, 100), drop("uriel_essence", 1, 1, 100), drop("first_light_prism", 2, 2, 100), drop("seraph_feather", 1, 1, 100));
            mob("ylem", "Ylem, the First Matter", "ylem_spawn_egg", "Ultimate boss. Born in the Temple of the First Second, from a singularity seed.",
                    drop("axis_blade", 1, 1, 60), drop("axis_scythe", 1, 1, 30), drop("axis_dawn", 1, 1, 10), drop("ylem_trophy", 1, 1, 100), drop("black_hole", 1, 1, 100), drop("first_ember", 1, 1, 100), drop("disc_ylem", 1, 1, 100), drop("primordial_quintessence", 1, 1, 100), drop("plutoniumcore", 8, 8, 100), drop("enricheduranium", 32, 32, 100));
            MOBS.sort(java.util.Comparator.comparingInt(TechTree::rank));
        }

        private static int off(TechSystem s) {
            if (s == SYS_THORIUM) return 5;
            if (s == SYS_URANIUM) return 15;
            if (s == SYS_PLASTICS) return 28;
            if (s == SYS_RADIUM) return 39;
            if (s == SYS_POLONIUM) return 57;
            if (s == SYS_PLUTONIUM) return 58;
            return 0;
        }

        private static void add(String id, String item, String title, String desc, int col, int row, Category cat, TechSystem sys, String... parents) {
            BY_ID.put(id, new TechNode(id, item, title, desc, col + off(sys), row, cat, sys, List.of(parents), false, null, false));
        }

        private static void auto(String id, String item, String title, String desc, int col, int row, Category cat, TechSystem sys) {
            BY_ID.put(id, new TechNode(id, item, title, desc, col + off(sys), row, cat, sys, List.of(), true, null, false));
        }

        // Noeud de chasse : se debloque quand le joueur tue le mob (id d'entite du mod), une fois ses parents decouverts
        private static void kill(String id, String icon, String title, String desc, int col, int row, Category cat, TechSystem sys, String mobId, String... parents) {
            BY_ID.put(id, new TechNode(id, icon, title, desc, col + off(sys), row, cat, sys, List.of(parents), false, mobId, false));
        }

        // Noeud bonus : visible et debloquable, mais il ne compte pas pour terminer son systeme.
        private static void bonusKill(String id, String icon, String title, String desc, int col, int row, Category cat, TechSystem sys, String mobId, String... parents) {
            BY_ID.put(id, new TechNode(id, icon, title, desc, col + off(sys), row, cat, sys, List.of(parents), false, mobId, true));
        }

        // Noeud bonus sans combat : se debloque comme un noeud normal, mais n'est pas requis pour finir son systeme.
        static void bonus(String id, String item, String title, String desc, int col, int row, Category cat, TechSystem sys, String... parents) {
            BY_ID.put(id, new TechNode(id, item, title, desc, col + off(sys), row, cat, sys, List.of(parents), false, null, true));
        }

        static void group(String node, String... items) { GROUPS.put(node, List.of(items)); }

        /** Objets d'un noeud : toute la famille pour une case groupee, sinon le sien. */
        static List<String> itemsOf(TechNode n) { return GROUPS.getOrDefault(n.id(), List.of(n.itemId())); }

        static boolean owns(TechNode n, Inventory inv) {
            for (String id : GROUPS.get(n.id())) { Item it = resolve(id); if (it != null && inv.contains(st -> st.is(it))) return true; }
            return false;
        }

        private static Ing ing(String item, int count) { return new Ing(item, count); }

        private static Drop drop(String item, int min, int max, int chance) { return new Drop(item, min, max, chance); }

        static int rank(Mob m) { int i = BOSSES.indexOf(m.id()), j = MINI.indexOf(m.id()); return i >= 0 ? i : j >= 0 ? 10 + j : 99; }

        private static void mob(String id, String name, String icon, String info, Drop... drops) {
            MOBS.add(new Mob(id, name, icon, info, List.of(drops)));
        }

        private static void addManual(String nodeId, Recipe r) {
            MANUAL.computeIfAbsent(nodeId, k -> new ArrayList<>()).add(r);
        }

        private static void process(String nodeId, String machineId, int out, String note, Ing... inputs) {
            TechNode m = BY_ID.get(machineId);
            addManual(nodeId, new Recipe(m == null ? machineId : m.title(), m == null ? null : m.itemId(), List.of(inputs), out, note));
        }

        public static String full(String id) { return full(id, MODID); }

        public static String full(String id, String ns) { return id.contains(":") ? id : ns + ":" + id; }

        public static Item resolve(String itemId) {
            if (itemId == null || itemId.startsWith("#")) return null;
            Identifier rl = Identifier.tryParse(full(itemId));
            return rl == null ? null : BuiltInRegistries.ITEM.getOptional(rl).orElse(null);
        }

        private static Map<String, TechNode> byItem;

        // Index objet -> noeud construit une fois (appele a chaque tick par les verrous d'atelier et de machine).
        public static TechNode nodeOfItem(String itemId) {
            Map<String, TechNode> m = byItem;
            if (m == null) {
                m = new HashMap<>();
                for (TechNode n : BY_ID.values()) if (!n.auto()) for (String i : itemsOf(n)) m.putIfAbsent(full(i), n);
                byItem = m;
            }
            return m.get(full(itemId));
        }

        public static List<Recipe> recipesOf(String nodeId) {
            List<Recipe> l = new ArrayList<>();
            List<Recipe> m = MANUAL.get(nodeId);
            if (m != null) l.addAll(m);
            RecipeIndex.load();
            List<Recipe> j = RecipeIndex.BY_NODE.get(nodeId);
            if (j != null) l.addAll(j);
            return l;
        }

        /** Recettes d'un objet, qu'il ait un noeud dans l'arbre ou non. */
        public static List<Recipe> recipesFor(String itemId) {
            TechNode n = nodeOfItem(itemId);
            if (n != null && !GROUPS.containsKey(n.id())) return recipesOf(n.id());
            RecipeIndex.load();
            return RecipeIndex.BY_ITEM.getOrDefault(full(itemId), List.of());
        }

        /** Objets fabriques avec celui-ci (tous ceux que l'index connait). */
        public static List<String> makes(String itemId) {
            RecipeIndex.load();
            String me = full(itemId);
            Set<String> out = new LinkedHashSet<>();
            for (Map.Entry<String, List<Recipe>> e : RecipeIndex.BY_ITEM.entrySet())
                for (Recipe rc : e.getValue()) for (Ing in : rc.inputs()) if (full(in.itemId(), "minecraft").equals(me)) out.add(e.getKey());
            for (Map.Entry<String, List<Recipe>> e : MANUAL.entrySet())
                for (Recipe rc : e.getValue()) for (Ing in : rc.inputs()) if (full(in.itemId()).equals(me)) { TechNode n = BY_ID.get(e.getKey()); if (n != null) out.add(full(n.itemId())); }
            out.remove(me);
            return new ArrayList<>(out);
        }

        /** Nom affiche : titre du noeud, sinon vrai nom de l'objet. */
        public static String nameOf(String itemId) {
            TechNode m = nodeOfItem(itemId);
            if (m != null && !GROUPS.containsKey(m.id())) return m.title();
            Item it = resolve(full(itemId));
            if (it != null) return new ItemStack(it).getHoverName().getString();
            String f = full(itemId, "minecraft"), t = f.substring(f.indexOf(':') + 1).replace('_', ' ');
            return t.isEmpty() ? itemId : (f.startsWith("#") ? "Any " : "") + Character.toUpperCase(t.charAt(0)) + t.substring(1);
        }

        public static List<TechNode> usedIn(String nodeId) {
            RecipeIndex.load();
            Set<String> ids = new LinkedHashSet<>();
            Set<String> a = RecipeIndex.USED_IN.get(nodeId);
            if (a != null) ids.addAll(a);
            TechNode me = BY_ID.get(nodeId);
            if (me != null) {
                String mine = full(me.itemId());
                for (Map.Entry<String, List<Recipe>> e : MANUAL.entrySet()) {
                    for (Recipe r : e.getValue()) {
                        for (Ing in : r.inputs()) if (full(in.itemId()).equals(mine)) ids.add(e.getKey());
                        if (r.stationItem() != null && full(r.stationItem()).equals(mine)) ids.add(e.getKey());
                    }
                }
            }
            ids.remove(nodeId);
            List<TechNode> out = new ArrayList<>();
            for (String id : ids) {
                TechNode n = BY_ID.get(id);
                if (n != null) out.add(n);
            }
            return out;
        }

        public static List<Mob> mobsDropping(String itemId) {
            List<Mob> l = new ArrayList<>();
            String mine = full(itemId);
            for (Mob m : MOBS) {
                for (Drop d : m.drops()) if (full(d.itemId()).equals(mine)) { l.add(m); break; }
            }
            return l;
        }

        public static List<TechNode> childrenOf(String id) {
            List<TechNode> l = new ArrayList<>();
            for (TechNode n : BY_ID.values()) if (n.parents().contains(id)) l.add(n);
            return l;
        }

        public static Set<String> pathTo(String id) {
            Set<String> out = new LinkedHashSet<>();
            Deque<String> todo = new ArrayDeque<>();
            todo.add(id);
            while (!todo.isEmpty()) {
                String c = todo.poll();
                if (!out.add(c)) continue;
                TechNode n = BY_ID.get(c);
                if (n != null) todo.addAll(n.parents());
            }
            return out;
        }

        static int depth(String id, Map<String, Integer> memo, Set<String> visiting) {
            Integer m = memo.get(id);
            if (m != null) return m;
            TechNode n = BY_ID.get(id);
            if (n == null || n.parents().isEmpty() || !visiting.add(id)) return 0;
            int d = 0;
            for (String p : n.parents()) d = Math.max(d, 1 + depth(p, memo, visiting));
            visiting.remove(id);
            memo.put(id, d);
            return d;
        }

        private TechTree() {}
    }

    public record TechNode(String id, String itemId, String title, String desc,
                           int col, int row, Category cat, TechSystem system, List<String> parents, boolean auto, String kill,
                           boolean bonus) {
        public int color() { return cat.color(); }
        public Item item() { return TechTree.resolve(itemId); }
    }

    static final class RecipeIndex {
        static final String[] RECIPE_FILES = {
                "lead_backpack_recipe", "bismuth_backpack_recipe", "steel_backpack_recipe", "thorium_backpack_recipe", "uranium_backpack_recipe", "radium_backpack_recipe", "polonium_backpack_recipe", "plutonium_backpack_recipe", "electric_magnet_recipe", "electric_drill_recipe",
                "arctos_torso_recipe", "arctos_head_recipe", "arctos_left_arm_recipe", "arctos_right_arm_recipe", "arctos_legs_recipe", "empusa_torso_recipe", "empusa_head_recipe", "empusa_left_arm_recipe", "empusa_right_arm_recipe", "empusa_legs_recipe", "seismograph_recipe",
                "casting_booth_recipe", "weapon_foundry_recipe", "casting_liner_recipe",
                "seismic_lure_recipe",
                "strix_torso_recipe", "strix_head_recipe", "strix_left_arm_recipe", "strix_right_arm_recipe", "strix_legs_recipe", "copilot_horns_recipe", "copilot_tufts_recipe", "copilot_hard_hat_recipe", "copilot_top_hat_recipe", "copilot_goggles_recipe", "copilot_visor_recipe", "copilot_cape_recipe", "copilot_towers_recipe", "copilot_wings_recipe", "copilot_pads_recipe", "copilot_scarf_recipe",
                "colossus_hangar_recipe",
                "aurochs_torso_recipe", "aurochs_head_recipe", "aurochs_left_arm_recipe", "aurochs_right_arm_recipe", "aurochs_legs_recipe",
                "thorium_colossus_weapons_recipe", "thorium_colossus_armor_recipe", "thorium_colossus_core_recipe", "uranium_colossus_weapons_recipe", "uranium_colossus_armor_recipe", "uranium_colossus_core_recipe", "radium_colossus_weapons_recipe", "radium_colossus_armor_recipe", "radium_colossus_core_recipe", "polonium_colossus_weapons_recipe", "polonium_colossus_armor_recipe", "polonium_colossus_core_recipe", "plutonium_colossus_weapons_recipe", "plutonium_colossus_armor_recipe", "plutonium_colossus_core_recipe", "blank_brain_recipe", "copilot_body_recipe", "colossus_bay_recipe", "brain_scanner_recipe",
                "face_reader_recipe",
                "armored_door_recipe", "badge_reader_recipe", "keypad_recipe", "laser_emitter_recipe", "security_siren_recipe", "security_camera_recipe", "armored_wall_recipe", "armored_glass_recipe",
                "raised_floor_recipe", "perforated_tile_recipe", "cable_tray_recipe", "containment_panel_recipe", "containment_roof_recipe", "badge_door_recipe", "raid_controller_recipe", "compression_module_recipe", "switch_module_recipe", "ups_module_recipe", "tape_cartridge_recipe", "site_link_key_recipe", "access_badge_recipe", "disk_repair_kit_recipe",
                "thorium_mainboard_recipe", "uranium_mainboard_recipe", "radium_mainboard_recipe", "polonium_mainboard_recipe", "plutonium_mainboard_recipe", "thorium_cpu_recipe", "uranium_cpu_recipe", "radium_cpu_recipe", "polonium_cpu_recipe", "plutonium_cpu_recipe", "thorium_cooler_recipe", "uranium_cooler_recipe", "radium_cooler_recipe", "polonium_cooler_recipe", "plutonium_cooler_recipe", "thorium_ram_recipe", "uranium_ram_recipe", "radium_ram_recipe", "polonium_ram_recipe", "plutonium_ram_recipe", "thorium_gpu_recipe", "uranium_gpu_recipe", "radium_gpu_recipe", "polonium_gpu_recipe", "plutonium_gpu_recipe", "thorium_ssd_recipe", "uranium_ssd_recipe", "radium_ssd_recipe", "polonium_ssd_recipe", "plutonium_ssd_recipe", "thorium_psu_recipe", "uranium_psu_recipe", "radium_psu_recipe", "polonium_psu_recipe", "plutonium_psu_recipe", "pc_bench_recipe", "pc_case_recipe", "pc_monitor_recipe", "video_cable_recipe",
                "taiga_truck_recipe", "dune_technical_recipe", "trail_boss_recipe", "field_wrecker_recipe", "atlas_hauler_recipe", "outback_carrier_recipe", "ridge_runner_recipe", "boulder_mrap_recipe", "tin_ox_recipe", "steppe_apc_recipe", "surf_apc_recipe", "drover_apc_recipe", "warden_ifv_recipe", "marmot_ifv_recipe", "needle_aa_recipe", "boreal_ifv_recipe", "fjord_runner_recipe", "night_heron_recipe", "bulwark_apc_recipe", "storm_petrel_recipe", "tundra_mbt_recipe", "vanguard_mbt_recipe", "sable_mbt_recipe", "bastion_mbt_recipe", "hammerfall_spg_recipe", "paragon_spg_recipe", "citadel_mbt_recipe", "iron_drake_recipe", "thunder_asp_recipe",
                "ash_jackal_recipe", "scrap_technical_recipe", "sludge_tanker_recipe", "gamma_scout_recipe", "roentgen_carrier_recipe", "rad_skiff_recipe", "fallout_hover_recipe", "marsh_lander_recipe", "trinitite_ifv_recipe", "hail_spitter_recipe", "iodine_gunboat_recipe", "glow_hornet_recipe", "mortar_mole_recipe", "cinder_wasp_recipe", "cherenkov_heavy_recipe", "thorn_drifter_recipe",
            "iodine_tablets_recipe", "dosimeter_recipe",
            "copper_wire_recipe", "heavy_wire_recipe", "high_voltage_wire_recipe", "superconducting_wire_recipe", "wire_connector_recipe", "high_voltage_insulator_recipe", "power_pole_recipe", "pole_crossarm_recipe", "transformer_recipe", "heavy_transformer_recipe", "circuit_breaker_recipe", "alternator_recipe", "wire_cutters_recipe", "multimeter_recipe",
            "gunsmith_bench_recipe", "industrial_casing_recipe", "machine_port_recipe", "decay_core_recipe", "cascade_rotor_recipe",
            "arc_electrode_recipe", "vault_controller_recipe", "cascade_controller_recipe", "foundry_controller_recipe",
            "blocklingo", "lingoblock", "lingopepite", "pepitelingo",
            "enricheduraniumrecipe", "fuelrodrecipe", "nuggettoingot_lead",
            "ingottoblock_lead", "yellowcakerecipe",
            "zicroniumrecipe", "uranium_pellet_recipe", "reinforcedconcreterecipe",
            "isolatedradiumrecipe", "insulateduraniumrecipe", "coolantpiperecipe", "waterpumprecipe",
            "nitricacidrecipe", "tbpsolventrecipe", "oxalicacidrecipe",
            "moxfuelrodrecipe", "plutoniumcorerecipe", "coolingpoolrecipe",
            "reprocessingplantrecipe", "calcinationfurnacerecipe",
            // Ajouts 2026-12-08 : recettes qui manquaient a l'index (l'arbre affichait "pas de recette") + thorium + acier.
            "centralunitrecipe", "dramrecipe", "motherboardrecipe", "processorrecipe", "ramrecipe",
            "steelrecipe", "steel_hammer_recipe",
            "thoriumgrinder_recipe", "leachingvat_recipe", "precipitationdryer_recipe", "metallurgicalfurnace_recipe",
            "leachingreagent_recipe", "thoriumingottoblock_recipe", "thoriumblocktoingot_recipe",
            // 2026-12-09 : recettes des machines qui n'en avaient pas
            "craft_solarpanel", "craft_battery", "craft_windturbine", "craft_emptycapsule", "craft_emptyvial", "craft_sulfuricacid",
            // 2026-12-09 : reseau de stockage (UM-5)
            "storage_item_cell_1k",
            "storage_item_cell_4k", "storage_item_cell_16k", "storage_item_cell_64k", "storage_fluid_cell_1k", "storage_fluid_cell_4k",
            "storage_fluid_cell_16k", "storage_equal_card", "storage_overflow_card", "storage_range_card", "range_card_2_recipe", "range_card_3_recipe", "range_card_4_recipe", "range_card_5_recipe", "range_card_6_recipe", "dimension_module_recipe", "storage_wireless_terminal",
            "storage_network_tool",
            // 2026-12-13 : polonium (UM-7)
            "bismuth_target_recipe", "poloniumingottoblock_recipe", "poloniumblocktoingot_recipe",
            "meltdown_sigil_recipe", "fusion_beacon_recipe", "critical_eye_recipe", "master_mold_recipe", "winding_key_recipe", "masked_invitation_recipe", "halo_of_trinity_recipe", "primordial_quintessence_recipe", "singularity_seed_recipe", "horizon_key_recipe", "horizon_frame_recipe", // 2026-12-22 : objets d'invocation des boss
            // 2026-12-14 : plastique (UM-8)
            "asphalt_recipe", "plasticblock_recipe", "plasticblocktosheet_recipe", "polymerizationcatalyst_recipe", "geigercounter_recipe",
            "hazmat_suit_helmet_recipe", "hazmat_suit_body_recipe", "hazmat_suit_leggings_recipe", "hazmat_suit_boots_recipe",
            // 2026-12-17 : autocraft du stockage
            "blank_pattern_recipe", "pattern_encoder_recipe", "crafting_assembler_recipe",
            // 2026-12-22 : composants de la Faconneuse (pas de noeud, mais leur recette s'ouvre depuis les ingredients) et cuissons oubliees
            "comp_steel_plate", "comp_lead_plate", "comp_steel_gear", "comp_copper_coil", "comp_electric_motor", "comp_heat_sink",
            "comp_hydraulic_piston", "comp_radiation_shield", "comp_machine_casing", "comp_circuit_board", "comp_capacitor", "comp_control_unit",
            "bismuth_ingot_smelting", "plastic_sheet_smelting", "shaper_recipe",
            // 2026-12-23 : fin de la chaine plutonium
            "plutoniumcomponent_recipe", "plutoniumingottoblock_recipe", "plutoniumblocktoingot_recipe",
            // 2026-12-27 : energie, vehicules, aliments, cellules, et les oubliees
            "ash_bread_recipe", "ash_hauler_recipe", "ash_kestrel_recipe", "bitter_tonic_recipe", "black_coffee_recipe",
            "boiled_claw_smelting", "boiled_claw_smoking", "breaker_tank_recipe", "coal_generator_recipe", "combustion_engine_recipe",
            "containment_shell_recipe", "coolant_cutter_recipe", "coolant_jelly_recipe", "core_stabilizer_recipe", "corium_chili_recipe",
            "dented_can_recipe", "downlink_pylon_recipe", "dust_runner_recipe", "energy_core_recipe", "fallout_mule_recipe",
            "field_ration_recipe", "fluid_cell_1m_recipe", "fluid_cell_256k_recipe", "fluid_cell_64k_recipe", "fusion_casing_recipe",
            "fusion_controller_recipe", "fusion_magnet_recipe", "glow_sprout_salad_recipe", "grilled_glowfin_smelting", "grilled_glowfin_smoking",
            "iodine_candy_recipe", "isotope_tank_recipe", "item_cell_1m_recipe", "item_cell_256k_recipe", "item_cell_4m_recipe",
            "jerrycan_recipe", "lead_badger_recipe", "mutant_skewer_recipe", "oil_generator_recipe",
            "pocket_wormhole_recipe", "rust_barge_recipe", "seared_fillet_smelting", "seared_fillet_smoking", "silent_syrup_recipe",
            "tank_shell_recipe", "uplink_pylon_recipe", "vehicle_wheel_recipe",
            "wasteland_stew_recipe", "yellowcake_slice_recipe", "relay_mast_recipe", "relay_base_recipe", "wind_mast_recipe", "wind_rotor_recipe", "gate_frame_recipe", "wasteland_gate_recipe", "beryllium_half_recipe", "lead_ingot_smelting", "lead_ingot_blasting", "lead_from_thorium_smelting", "lead_from_thorium_blasting", "silicon_blasting", "engravingtool_recipe", "engravedsilicon_recipe", "wasteland_igniter_recipe"
        };

        private static final Map<String, String> TAG_REP = Map.ofEntries(
                Map.entry("minecraft:planks", "minecraft:oak_planks"), Map.entry("minecraft:logs", "minecraft:oak_log"),
                Map.entry("minecraft:logs_that_burn", "minecraft:oak_log"), Map.entry("minecraft:coals", "minecraft:coal"),
                Map.entry("minecraft:sand", "minecraft:sand"), Map.entry("minecraft:wool", "minecraft:white_wool"),
                Map.entry("minecraft:stone_crafting_materials", "minecraft:cobblestone"),
                Map.entry("minecraft:wooden_slabs", "minecraft:oak_slab"),
                Map.entry("c:ingots/iron", "minecraft:iron_ingot"), Map.entry("c:ingots/gold", "minecraft:gold_ingot"),
                Map.entry("c:ingots/copper", "minecraft:copper_ingot"), Map.entry("c:gems/diamond", "minecraft:diamond"),
                Map.entry("c:dusts/redstone", "minecraft:redstone"), Map.entry("c:stones", "minecraft:stone"),
                Map.entry("c:cobblestones", "minecraft:cobblestone"), Map.entry("c:sands", "minecraft:sand"),
                Map.entry("c:glass_blocks", "minecraft:glass"), Map.entry("c:rods/wooden", "minecraft:stick"),
                Map.entry("c:nuggets/iron", "minecraft:iron_nugget"), Map.entry("c:storage_blocks/iron", "minecraft:iron_block"));

        static final Map<String, List<Recipe>> BY_NODE = new HashMap<>();
        static final Map<String, List<Recipe>> BY_ITEM = new HashMap<>();
        static final Map<String, Set<String>> USED_IN = new HashMap<>();
        private static boolean loaded;

        static synchronized void load() {
            if (loaded) return;
            loaded = true;
            Map<String, String> itemToNode = new HashMap<>();
            for (TechNode n : TechTree.BY_ID.values()) if (!n.auto()) for (String i : TechTree.itemsOf(n)) itemToNode.put(TechTree.full(i), n.id());
            for (String f : RECIPE_FILES) {
                try {
                    parseRecipe(Json.parse(read("data/" + TechTree.MODID + "/recipe/" + f + ".json")), itemToNode);
                } catch (RuntimeException ignored) {}
            }
            try {
                for (ShaperLogic.Shape s : ShaperLogic.shapes()) addShaper(s, itemToNode);
            } catch (RuntimeException | LinkageError ignored) {}
            for (UraniumArmory.Craft c : UraniumArmory.RECIPES) addArmory(c, itemToNode);
            for (UraniumCasting.Metal m : UraniumCasting.METALS.values()) for (String s : UraniumCasting.shapes(m.id()))
                addMade(UraniumCasting.product(m.id(), s), new Recipe("Weapon Foundry", "uranium:" + UraniumCasting.FOUNDRY, List.of(new Ing("uranium:" + m.ingot(), UraniumCasting.cost(m.id(), s))), UraniumCasting.count(s), "Cast at the Weapon Foundry. Quench at the right heat."), itemToNode);
            for (UraniumCasting.Metal m : UraniumCasting.METALS.values()) if (m.armor()) for (int i = 0; i < 4; i++)
                addMade(UraniumCasting.armor(m.id(), i), new Recipe("Casting Booth", "uranium:" + UraniumCasting.BOOTH, List.of(new Ing("uranium:" + m.ingot(), UraniumCasting.COST[i]), new Ing("uranium:" + UraniumCasting.LINER, 1)), 1, "Cast on your body at the Casting Booth. One liner per visit."), itemToNode);
            for (TechNode ore : TechTree.BY_ID.values()) {
                if (ore.cat() != TechTree.MINERAI) continue;
                try {
                    Object o = Json.parse(read("data/" + TechTree.MODID + "/loot_table/blocks/" + ore.itemId() + ".json"));
                    if (o == null) continue;
                    List<Drop> drops = new ArrayList<>();
                    collectDrops(o, drops);
                    for (Drop d : drops) {
                        String nid = itemToNode.get(TechTree.full(d.itemId(), "minecraft"));
                        if (nid == null || nid.equals(ore.id())) continue;
                        Recipe r = new Recipe("Mining", "minecraft:iron_pickaxe",
                                List.of(new Ing(TechTree.full(ore.itemId()), 1)), d.min(), d.max(), "Mine the ore with a pickaxe.", 0, 0, List.of());
                        BY_NODE.computeIfAbsent(nid, k -> new ArrayList<>()).add(r);
                        USED_IN.computeIfAbsent(ore.id(), k -> new LinkedHashSet<>()).add(nid);
                    }
                } catch (RuntimeException ignored) {}
            }
        }

        // Recettes de l'etabli d'armurier (liste UraniumArmory.RECIPES), sans grille.
        private static void addArmory(UraniumArmory.Craft c, Map<String, String> itemToNode) {
            List<Ing> in = new ArrayList<>();
            for (Ing i : c.in()) in.add(i.itemId().contains("#") ? new Ing(TAG_REP.get(i.itemId().substring(i.itemId().indexOf('#') + 1)), i.count()) : i);
            addMade(c.item(), new Recipe("Gunsmith Bench", "uranium:" + UraniumArmory.BENCH, in, c.count(), "Made at the Gunsmith Bench, from your inventory."), itemToNode);
        }

        // Recette sans grille, faite a une machine du mod.
        private static void addMade(String item, Recipe made, Map<String, String> itemToNode) {
            String out = TechTree.full(item), node = itemToNode.get(out);
            BY_ITEM.computeIfAbsent(out, k -> new ArrayList<>()).add(made);
            if (node == null) return;
            BY_NODE.computeIfAbsent(node, k -> new ArrayList<>()).add(made);
            for (Ing i : made.inputs()) { String src = itemToNode.get(i.itemId()); if (src != null && !src.equals(node)) USED_IN.computeIfAbsent(src, k -> new LinkedHashSet<>()).add(node); }
        }

        // Recettes de la Faconneuse (grille 5x5) : une carte par machine ou utilitaire fabrique dedans.
        private static void addShaper(ShaperLogic.Shape s, Map<String, String> itemToNode) {
            String nodeId = itemToNode.get(TechTree.full(s.output()));
            List<String> cells = new ArrayList<>();
            Map<String, Integer> tot = new LinkedHashMap<>();
            for (String c : s.cells()) {
                String id = c == null ? "" : c;
                cells.add(id);
                if (!id.isEmpty()) tot.merge(id, 1, Integer::sum);
            }
            List<Ing> ins = new ArrayList<>();
            for (Map.Entry<String, Integer> e : tot.entrySet()) ins.add(new Ing(e.getKey(), e.getValue()));
            String note = "Shaper only: " + Math.round(s.ticks() / 2.0) / 10.0 + " s, " + s.fePerTick() + " FE per tick (" + s.fePerCycle() + " FE in total).";
            Recipe made = new Recipe("Shaper", "uranium:shaper", ins, s.count(), 0, note, 5, 5, cells);
            BY_ITEM.computeIfAbsent(TechTree.full(s.output()), k -> new ArrayList<>()).add(made);
            if (nodeId == null) return;
            BY_NODE.computeIfAbsent(nodeId, k -> new ArrayList<>()).add(made);
            for (String id : tot.keySet()) {
                String in = itemToNode.get(TechTree.full(id));
                if (in != null && !in.equals(nodeId)) USED_IN.computeIfAbsent(in, k -> new LinkedHashSet<>()).add(nodeId);
            }
        }

        private static String read(String path) {
            for (int k = 0; k < 3; k++) {
                try (InputStream in = k == 0 ? UraniumTechTree.class.getResourceAsStream("/" + path)
                        : k == 1 ? UraniumTechTree.class.getClassLoader().getResourceAsStream(path)
                        : Thread.currentThread().getContextClassLoader().getResourceAsStream(path)) {
                    if (in != null) return new String(in.readAllBytes(), StandardCharsets.UTF_8);
                } catch (IOException | RuntimeException ignored) {}
            }
            return null;
        }

        private static void parseRecipe(Object root, Map<String, String> itemToNode) {
            Map<String, Object> r = Json.obj(root);
            if (r == null) return;
            String type = Json.str(r.get("type"));
            type = type == null ? "" : type.substring(type.indexOf(':') + 1);
            String[] res = result(r.get("result"));
            if (res == null) return;
            String nodeId = itemToNode.get(res[0]);
            Item resultItem = TechTree.resolve(res[0]);
            if (resultItem != null && ShaperLogic.isShaperOnly(resultItem)) return; // se fabrique uniquement dans la Faconneuse
            int out = Integer.parseInt(res[1]);
            String station = "", stationItem = null, note = "";
            int gw = 0, gh = 0;
            List<String> grid = List.of();
            Map<String, Integer> tot = new LinkedHashMap<>();

            if (type.equals("crafting_shaped")) {
                station = "Crafting table";
                stationItem = "minecraft:crafting_table";
                List<Object> pat = Json.list(r.get("pattern"));
                Map<String, Object> key = Json.obj(r.get("key"));
                if (pat == null || key == null) return;
                List<String> rows = new ArrayList<>();
                for (Object o : pat) rows.add(String.valueOf(o));
                gh = rows.size();
                for (String row : rows) gw = Math.max(gw, row.length());
                List<String> cells = new ArrayList<>();
                for (String row : rows) {
                    for (int x = 0; x < gw; x++) {
                        char c = x < row.length() ? row.charAt(x) : ' ';
                        String id = c == ' ' ? "" : ingredient(key.get(String.valueOf(c)));
                        if (id == null) id = "";
                        cells.add(id);
                        if (!id.isEmpty()) tot.merge(id, 1, Integer::sum);
                    }
                }
                grid = cells;
            } else if (type.equals("crafting_shapeless")) {
                station = "Crafting table";
                stationItem = "minecraft:crafting_table";
                List<Object> ings = Json.list(r.get("ingredients"));
                if (ings == null) return;
                for (Object o : ings) {
                    String id = ingredient(o);
                    if (id != null) tot.merge(id, 1, Integer::sum);
                }
            } else if (type.equals("smelting") || type.equals("blasting") || type.equals("smoking") || type.equals("campfire_cooking")) {
                switch (type) {
                    case "smelting" -> { station = "Furnace"; stationItem = "minecraft:furnace"; }
                    case "blasting" -> { station = "Blast furnace"; stationItem = "minecraft:blast_furnace"; }
                    case "smoking" -> { station = "Smoker"; stationItem = "minecraft:smoker"; }
                    default -> { station = "Campfire"; stationItem = "minecraft:campfire"; }
                }
                String id = ingredient(r.get("ingredient"));
                if (id == null) return;
                tot.put(id, 1);
                double ticks = Json.num(r.get("cookingtime"), 0);
                if (ticks > 0) note = "Cooking time: " + Math.round(ticks / 2.0) / 10.0 + " s.";
            } else if (type.equals("stonecutting")) {
                station = "Stonecutter";
                stationItem = "minecraft:stonecutter";
                String id = ingredient(r.get("ingredient"));
                if (id == null) return;
                tot.put(id, 1);
            } else if (type.equals("smithing_transform")) {
                station = "Smithing table";
                stationItem = "minecraft:smithing_table";
                for (String k : new String[] { "template", "base", "addition" }) {
                    String id = ingredient(r.get(k));
                    if (id != null) tot.merge(id, 1, Integer::sum);
                }
            } else {
                return;
            }

            List<Ing> inputs = new ArrayList<>();
            for (Map.Entry<String, Integer> e : tot.entrySet()) inputs.add(new Ing(e.getKey(), e.getValue()));
            Recipe made = new Recipe(station, stationItem, inputs, out, 0, note, gw, gh, grid);
            BY_ITEM.computeIfAbsent(res[0], k -> new ArrayList<>()).add(made);
            if (nodeId == null) return;
            BY_NODE.computeIfAbsent(nodeId, k -> new ArrayList<>()).add(made);
            for (Ing in : inputs) {
                String src = itemToNode.get(in.itemId());
                if (src != null && !src.equals(nodeId)) USED_IN.computeIfAbsent(src, k -> new LinkedHashSet<>()).add(nodeId);
            }
        }

        private static String[] result(Object o) {
            String id;
            int count = 1;
            if (o instanceof String s) {
                id = s;
            } else {
                Map<String, Object> m = Json.obj(o);
                if (m == null) return null;
                id = Json.str(m.get("id"));
                if (id == null) id = Json.str(m.get("item"));
                count = (int) Json.num(m.get("count"), 1);
            }
            return id == null ? null : new String[] { TechTree.full(id, "minecraft"), String.valueOf(Math.max(1, count)) };
        }

        private static String ingredient(Object o) {
            if (o instanceof String s) return s.startsWith("#") ? tag(s.substring(1)) : TechTree.full(s, "minecraft");
            List<Object> l = Json.list(o);
            if (l != null) {
                for (Object e : l) {
                    String x = ingredient(e);
                    if (x != null) return x;
                }
                return null;
            }
            Map<String, Object> m = Json.obj(o);
            if (m != null) {
                if (m.get("item") instanceof String it) return TechTree.full(it, "minecraft");
                if (m.get("tag") instanceof String t) return tag(t);
            }
            return null;
        }

        private static String tag(String t) {
            String full = t.contains(":") ? t : "minecraft:" + t;
            String rep = TAG_REP.get(full);
            if (rep != null) return rep;
            // etiquette inconnue : son premier objet sert d'image
            Identifier id = Identifier.tryParse(full);
            var set = id == null ? null : BuiltInRegistries.ITEM.get(net.minecraft.tags.TagKey.create(net.minecraft.core.registries.Registries.ITEM, id)).orElse(null);
            return set == null || set.size() == 0 ? "#" + full : BuiltInRegistries.ITEM.getKey(set.get(0).value()).toString();
        }

        private static void collectDrops(Object node, List<Drop> out) {
            Map<String, Object> m = Json.obj(node);
            if (m != null) {
                String type = Json.str(m.get("type")), name = Json.str(m.get("name"));
                if (name != null && type != null && type.endsWith("item")) {
                    int min = 1, max = 1;
                    List<Object> fns = Json.list(m.get("functions"));
                    if (fns != null) {
                        for (Object f : fns) {
                            Map<String, Object> fm = Json.obj(f);
                            String fn = fm == null ? null : Json.str(fm.get("function"));
                            if (fn == null || !fn.endsWith("set_count")) continue;
                            Object c = fm.get("count");
                            Map<String, Object> cm = Json.obj(c);
                            if (cm != null && cm.containsKey("min")) {
                                min = (int) Json.num(cm.get("min"), 1);
                                max = (int) Json.num(cm.get("max"), min);
                            } else if (cm != null && cm.containsKey("value")) {
                                min = max = (int) Json.num(cm.get("value"), 1);
                            } else if (c instanceof Double d) {
                                min = max = (int) Math.round(d);
                            }
                        }
                    }
                    out.add(new Drop(name, min, Math.max(min, max), 100));
                }
                for (Object v : m.values()) collectDrops(v, out);
            } else {
                List<Object> l = Json.list(node);
                if (l != null) for (Object v : l) collectDrops(v, out);
            }
        }

        private RecipeIndex() {}
    }

    static final class Json {
        private final String s;
        private int i;

        private Json(String s) { this.s = s; }

        static Object parse(String text) {
            if (text == null) return null;
            if (text.startsWith("\uFEFF")) text = text.substring(1);
            try { return new Json(text).value(); } catch (RuntimeException e) { return null; }
        }

        private void ws() { while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++; }

        private void expect(char c) { if (s.charAt(i++) != c) throw new IllegalStateException("json"); }

        private Object value() {
            ws();
            char c = s.charAt(i);
            if (c == '{') {
                Map<String, Object> m = new LinkedHashMap<>();
                i++; ws();
                if (s.charAt(i) == '}') { i++; return m; }
                while (true) {
                    ws(); String k = string(); ws(); expect(':');
                    m.put(k, value()); ws();
                    char d = s.charAt(i++);
                    if (d == '}') return m;
                    if (d != ',') throw new IllegalStateException("json");
                }
            }
            if (c == '[') {
                List<Object> l = new ArrayList<>();
                i++; ws();
                if (s.charAt(i) == ']') { i++; return l; }
                while (true) {
                    l.add(value()); ws();
                    char d = s.charAt(i++);
                    if (d == ']') return l;
                    if (d != ',') throw new IllegalStateException("json");
                }
            }
            if (c == '"') return string();
            if (s.startsWith("true", i)) { i += 4; return Boolean.TRUE; }
            if (s.startsWith("false", i)) { i += 5; return Boolean.FALSE; }
            if (s.startsWith("null", i)) { i += 4; return null; }
            int st = i;
            while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
            return Double.valueOf(s.substring(st, i));
        }

        private String string() {
            expect('"');
            StringBuilder b = new StringBuilder();
            while (true) {
                char c = s.charAt(i++);
                if (c == '"') return b.toString();
                if (c != '\\') { b.append(c); continue; }
                char e = s.charAt(i++);
                switch (e) {
                    case 'n' -> b.append('\n');
                    case 't' -> b.append('\t');
                    case 'r' -> b.append('\r');
                    case 'b' -> b.append('\b');
                    case 'f' -> b.append('\f');
                    case 'u' -> { b.append((char) Integer.parseInt(s.substring(i, i + 4), 16)); i += 4; }
                    default -> b.append(e);
                }
            }
        }

        @SuppressWarnings("unchecked")
        static Map<String, Object> obj(Object o) { return o instanceof Map ? (Map<String, Object>) o : null; }

        @SuppressWarnings("unchecked")
        static List<Object> list(Object o) { return o instanceof List ? (List<Object>) o : null; }

        static String str(Object o) { return o instanceof String ? (String) o : null; }

        static double num(Object o, double def) { return o instanceof Double ? (Double) o : def; }
    }

    public static final class TechTreeCommon {
        public static final Set<String> CLIENT_UNLOCKED = new HashSet<>();
        public static int CLIENT_NEW = 0;
        static boolean CLIENT_SYNCED = false;

        private static final Codec<Set<String>> SET_CODEC =
                Codec.STRING.listOf().xmap(l -> (Set<String>) new LinkedHashSet<>(l), s -> new ArrayList<>(s));

        public static final AttachmentType<Set<String>> UNLOCKED =
                AttachmentType.<Set<String>>builder(() -> new LinkedHashSet<String>())
                        .serialize(SET_CODEC.fieldOf("v")).copyOnDeath().build();

        public record SyncPayload(List<String> unlocked) implements CustomPacketPayload {
            public static final Type<SyncPayload> TYPE =
                    new Type<>(Identifier.fromNamespaceAndPath(TechTree.MODID, "tech_sync"));
            public static final StreamCodec<ByteBuf, SyncPayload> CODEC =
                    ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()).map(SyncPayload::new, SyncPayload::unlocked);

            @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
        }

        // ---- Verrouillage : un objet n'est utilisable que si sa technologie est decouverte ----
        static boolean systemDone(Set<String> have, TechSystem sys) {
            for (TechNode n : TechTree.BY_ID.values())
                if (n.system() == sys && !n.bonus() && !have.contains(n.id())) return false;
            return true;
        }

        // Bonus devenus obligatoires le 2026-12-29 (demande de Frivolus) : tout ce qu'il faut pour fabriquer un objet obligatoire, et les machines cles.
        // Pour revoir la liste : node tools/atelier/necessaire.js
        static final Set<String> SINCE_2912 = Set.of(
                "cp_capacitor", "shaper", "cp_casing", "cp_gear", "cp_plate", "cp_motor", "cp_coil", "cp_circuit", "cp_engraved", "cp_engraver",
                "cp_lead", "cp_sink", "coolantpipe", "cp_piston", "en_lv", "en_coal", "rl_coil", "fusion_beacon", "cp_control", "cp_shield",
                "meltdown_sigil", "master_mold", "ra_isolated", "winding_key", "en_oil", "masked_invitation", "rl_shard", "singularity_seed", "horizon_key", "horizon_frame",
                "quintessence", "halo_of_trinity", "trinitite", "critical_assembly", "rc_casing", "rc_channel", "rc_drive", "tb_duct", "tb_casing", "tb_rotor",
                "tb_controller", "tb_inlet", "tb_condenser", "tb_port", "tb_glass", "ec_shell", "ec_stabilizer", "ec_core", "ec_up", "ec_down",
                "fu_casing", "fu_magnet", "fu_controller");
        static final String MARK_2912 = "mark_2912";

        /** Une seule fois par joueur : un palier deja franchi le reste, ses cases devenues obligatoires sont donnees. */
        static boolean migrate2912(Set<String> have) { return migrate(have, MARK_2912, SINCE_2912) | migrate(have, MARK_WIRES, SINCE_WIRES) | migrate(have, MARK_GATE, SINCE_GATE); }
        /** Le meme soir : porte du Wasteland des le thorium, eolienne en trois pieces, moitie de Rufus. */
        static final Set<String> SINCE_GATE = Set.of("gt_frame", "mb_gate", "portal", "wd_mast", "wd_rotor", "be_half");
        static final String MARK_GATE = "mark_gate";
        /** Electricite par fils, le meme jour : deux cases obligatoires de plus. */
        static final Set<String> SINCE_WIRES = Set.of("el_hv", "el_trafo");
        static final String MARK_WIRES = "mark_wires";

        private static boolean migrate(Set<String> have, String mark, Set<String> since) {
            if (!have.add(mark)) return false;
            for (TechSystem s : TechTree.SYSTEMS) {
                List<String> gift = new ArrayList<>();
                boolean past = true;
                for (TechNode n : TechTree.BY_ID.values()) {
                    if (n.system() != s || n.bonus() || have.contains(n.id())) continue;
                    if (since.contains(n.id())) gift.add(n.id()); else if (!n.auto()) { past = false; break; }
                }
                if (!past) break;
                have.addAll(gift);
            }
            return true;
        }

        static boolean systemOpen(Set<String> have, TechSystem sys) {
            for (TechSystem s : TechTree.SYSTEMS) {
                if (s == sys) return true;
                if (!systemDone(have, s)) return false;
            }
            return true;
        }

        // true si le noeud est deja decouvert, ou si son systeme est ouvert et tous ses parents sont decouverts
        public static boolean canUse(Set<String> have, TechNode n) {
            if (n == null || n.auto() || have.contains(n.id())) return true;
            if (!systemOpen(have, n.system())) return false;
            for (String p : n.parents()) if (!have.contains(p)) return false;
            return true;
        }

        /** Ce joueur a-t-il le droit de fabriquer cet objet ? Ici et pas dans la classe du dessus : elle a besoin d'ecrans, absents d'un serveur dedie. */
        static boolean allowed(net.minecraft.server.level.ServerPlayer p, net.minecraft.world.item.ItemStack s) { return canUse(p.getData(UNLOCKED), nodeOfStack(s)); }

        static TechNode nodeOfStack(ItemStack st) {
            if (st.isEmpty()) return null;
            return TechTree.nodeOfItem(BuiltInRegistries.ITEM.getKey(st.getItem()).toString());
        }

        static void sync(ServerPlayer p) {
            PacketDistributor.sendToPlayer(p, new SyncPayload(new ArrayList<>(p.getData(UNLOCKED))));
        }

        @EventBusSubscriber(modid = TechTree.MODID)
        public static final class ModBus {
            @SubscribeEvent
            public static void registerAttachment(RegisterEvent e) {
                e.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, h ->
                        h.register(Identifier.fromNamespaceAndPath(TechTree.MODID, "tech_unlocked"), UNLOCKED));
            }

            @SubscribeEvent
            public static void registerPayload(RegisterPayloadHandlersEvent e) {
                e.registrar("1").playToClient(SyncPayload.TYPE, SyncPayload.CODEC, (payload, ctx) ->
                        ctx.enqueueWork(() -> {
                            Set<String> before = new HashSet<>(CLIENT_UNLOCKED);
                            CLIENT_UNLOCKED.clear();
                            CLIENT_UNLOCKED.addAll(payload.unlocked());
                            if (CLIENT_SYNCED) {
                                for (String id : CLIENT_UNLOCKED) if (!before.contains(id)) CLIENT_NEW++;
                            }
                            CLIENT_SYNCED = true;
                        }));
            }
        }

        @EventBusSubscriber(modid = TechTree.MODID)
        public static final class GameBus {
            @SubscribeEvent
            public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
                if (!(e.getEntity() instanceof ServerPlayer sp)) return;
                Set<String> have = new LinkedHashSet<>(sp.getData(UNLOCKED));
                for (String id : List.copyOf(have)) if (id.startsWith("ws_")) { // une case par arme jusqu'au 2026-12-28 : la case du metal la remplace
                    TechNode n = TechTree.nodeOfItem(id.substring(3));
                    if (n != null) have.add(n.id());
                }
                // Bakel est arrive le 2026-12-28 : qui avait deja depasse les plastiques n'a pas a revenir en arriere
                if (!have.contains("gate_plastics") && have.stream().anyMatch(id -> { TechNode n = TechTree.BY_ID.get(id); return n != null && !n.bonus() && TechTree.SYSTEMS.indexOf(n.system()) > TechTree.SYSTEMS.indexOf(TechTree.SYS_PLASTICS); })) { have.add("gate_plastics"); have.add("master_mold"); sp.setData(UNLOCKED, have); }
                boolean moved = migrate2912(have);
                if (have.removeIf(id -> id.startsWith("vb_") || id.startsWith("ws_")) | moved) sp.setData(UNLOCKED, have); // familles vanilla, retirees de l'arbre
                sync(sp);
            }

            // /uranium unlockall <joueurs> : tout l'arbre decouvert (donc toutes les machines et tous les crafts utilisables).
            // /uranium resetall <joueurs> : remet l'arbre a zero. Reserve aux operateurs (niveau 2, comme /give).
            @SubscribeEvent
            public static void onCommands(RegisterCommandsEvent e) {
                e.getDispatcher().register(Commands.literal("uranium")
                        .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                        .then(Commands.literal("unlockall")
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(c -> setAll(c.getSource(), EntityArgument.getPlayers(c, "targets"), true))))
                        .then(Commands.literal("resetall")
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(c -> setAll(c.getSource(), EntityArgument.getPlayers(c, "targets"), false)))));
            }

            private static int setAll(CommandSourceStack src, java.util.Collection<ServerPlayer> players, boolean unlock) {
                for (ServerPlayer p : players) {
                    Set<String> s = new LinkedHashSet<>();
                    s.add(MARK_2912);
                    s.add(MARK_WIRES);
                    s.add(MARK_GATE);
                    if (unlock) s.addAll(TechTree.BY_ID.keySet());
                    p.setData(UNLOCKED, s);
                    sync(p);
                    p.sendSystemMessage(Component.literal(unlock ? "§aUranium: every technology is now unlocked." : "§eUranium: your tech tree was reset."));
                }
                int n = players.size();
                src.sendSuccess(() -> Component.literal((unlock ? "Unlocked the whole tech tree for " : "Reset the tech tree of ") + n + " player" + (n > 1 ? "s" : "")), true);
                return n;
            }

            @SubscribeEvent
            public static void lockMachines(PlayerInteractEvent.RightClickBlock e) {
                if (!(e.getEntity() instanceof ServerPlayer sp)) return;
                Item it = e.getLevel().getBlockState(e.getPos()).getBlock().asItem();
                TechNode n = nodeOfStack(new ItemStack(it));
                if (n == null || n.cat() != TechTree.MACHINE) return;
                if (canUse(sp.getData(UNLOCKED), n)) return;
                e.setCanceled(true);
                if (sp.tickCount % 10 == 0) sp.sendOverlayMessage(Component.literal("§cLocked: discover the previous technologies first (" + n.title() + ")"));
            }

            @SubscribeEvent
            public static void lockCrafting(PlayerTickEvent.Post e) {
                if (!(e.getEntity() instanceof ServerPlayer sp)) return;
                AbstractContainerMenu menu = sp.containerMenu;
                if (!(menu instanceof CraftingMenu) && !(menu instanceof InventoryMenu)) return;
                Slot out = menu.getSlot(0);
                ItemStack res = out.getItem();
                if (res.isEmpty()) return;
                TechNode n = nodeOfStack(res);
                if (canUse(sp.getData(UNLOCKED), n)) return;
                out.set(ItemStack.EMPTY);
                menu.broadcastChanges();
                if (sp.tickCount % 20 == 0) sp.sendOverlayMessage(Component.literal("§cLocked: discover the previous technologies first (" + n.title() + ")"));
            }

            @SubscribeEvent
            public static void onKill(LivingDeathEvent e) {
                String type = BuiltInRegistries.ENTITY_TYPE.getKey(e.getEntity().getType()).toString();
                // Boss : tous les joueurs du combat sont credites, pas seulement celui qui donne le dernier coup.
                if (TechTree.full("bakel").equals(type) || TechTree.full("thoriumboss").equals(type) || TechTree.full("vaelkor").equals(type) || TechTree.full("demon_core").equals(type) || TechTree.full("orlogar").equals(type) || TechTree.full("vesper").equals(type) || TechTree.full("uriel").equals(type) || TechTree.full("ylem").equals(type)) {
                    for (ServerPlayer pl : e.getEntity().level().getEntitiesOfClass(ServerPlayer.class, e.getEntity().getBoundingBox().inflate(48.0))) if (!pl.isSpectator()) credit(pl, type);
                } else if (e.getSource().getEntity() instanceof ServerPlayer p) credit(p, type);
            }

            private static void credit(ServerPlayer sp, String type) {
                Set<String> have = new LinkedHashSet<>(sp.getData(UNLOCKED));
                boolean changed = false;
                for (TechNode n : TechTree.BY_ID.values()) {
                    if (n.kill() == null || have.contains(n.id())) continue;
                    if (!TechTree.full(n.kill()).equals(type)) continue;
                    // a plusieurs, un seul joueur fabrique l'objet d'appel : les autres recoivent son noeud avec la victoire
                    for (String p : n.parents()) { TechNode q = TechTree.BY_ID.get(p); if (q != null && q.kill() == null && canUse(have, q)) have.add(p); }
                    if (!canUse(have, n)) continue;
                    have.add(n.id());
                    changed = true;
                    sp.sendOverlayMessage(Component.literal("§aTech unlocked: §f" + n.title()));
                }
                if (changed) {
                    sp.setData(UNLOCKED, have);
                    sync(sp);
                }
            }

            @SubscribeEvent
            public static void onRespawn(PlayerEvent.PlayerRespawnEvent e) {
                if (e.getEntity() instanceof ServerPlayer sp) sync(sp);
            }

            @SubscribeEvent
            public static void onTick(PlayerTickEvent.Post e) {
                if (!(e.getEntity() instanceof ServerPlayer sp) || sp.tickCount % 20 != 0) return;
                Set<String> have = new LinkedHashSet<>(sp.getData(UNLOCKED));
                boolean changed = false;
                for (TechNode n : TechTree.BY_ID.values()) {
                    if (have.contains(n.id())) continue;
                    Item it = TechTree.resolve(TechTree.PROOF.getOrDefault(n.id(), n.itemId()));
                    if (n.kill() == null && canUse(have, n) && (n.auto() || (TechTree.GROUPS.containsKey(n.id()) ? TechTree.owns(n, sp.getInventory()) : it != null && sp.getInventory().contains(st -> st.is(it))))) {
                        have.add(n.id());
                        changed = true;
                        sp.sendOverlayMessage(Component.literal("§aTech unlocked: §f" + n.title()));
                    }
                }
                if (changed) {
                    sp.setData(UNLOCKED, have);
                    sync(sp);
                }
            }
        }

        /** Decouvre un noeud sans objet a ramasser (bloc qui reste dans une structure). */
        static void grant(ServerPlayer sp, String id) {
            Set<String> have = new LinkedHashSet<>(sp.getData(UNLOCKED));
            TechNode n = TechTree.BY_ID.get(id);
            if (n == null || have.contains(id) || !canUse(have, n)) return;
            have.add(id);
            sp.setData(UNLOCKED, have);
            sync(sp);
            sp.sendOverlayMessage(Component.literal("§aTech unlocked: §f" + n.title()));
        }

        private TechTreeCommon() {}
    }

    /** Plan de montage (UraniumBlueprints) d'un noeud : son controleur, ou une piece de la structure. */
    static boolean hasPlan(TechNode n) { return n != null && !UraniumBlueprints.of(n.itemId()).isEmpty(); }

    static void openPlan(Screen parent, TechNode n) {
        List<UraniumBlueprints.Plan> p = UraniumBlueprints.of(n.itemId());
        if (!p.isEmpty()) Minecraft.getInstance().setScreen(new PonderScreen(parent, TechTree.BY_ID.get(p.getFirst().node()), p, 0, 0));
    }

    public static final class TechTreeClient {
        static final UraniumKeys.Key KEY = UraniumKeys.TREE;

        private static Button invButton;
        private static Screen invOwner;

        public static void open() { open(null); }

        public static void open(Screen parent) {
            Minecraft.getInstance().setScreen(new TechTreeScreen(parent));
        }

        private static Component buttonLabel() {
            boolean flash = TechTreeCommon.CLIENT_NEW > 0 && (System.currentTimeMillis() / 350L) % 2L == 0L;
            return Component.literal((flash ? "§e" : "§a") + "\u2622");
        }

        static int[] anchor(Screen s) {
            if (s instanceof CreativeModeInventoryScreen) {
                return new int[] { (s.width - 195) / 2 - 24, (s.height - 136) / 2 + 4 };
            }
            int ry = s.height / 2 - 22;
            for (GuiEventListener c : s.children()) {
                if (c != invButton && c instanceof AbstractWidget w && w.getY() == ry && w.getWidth() <= 24) {
                    return new int[] { w.getX() + w.getWidth() + 6, ry - 1 };
                }
            }
            return new int[] { (s.width - 176) / 2 + 130, ry - 1 };
        }

        @EventBusSubscriber(modid = TechTree.MODID, value = Dist.CLIENT)
        public static final class GameBus {
            @SubscribeEvent
            public static void tick(ClientTickEvent.Post e) {
                Minecraft mc = Minecraft.getInstance();
                while (KEY.consumeClick()) {
                    if (mc.screen == null && mc.player != null) open();
                }
                if (invButton != null) {
                    if (invOwner != null && mc.screen == invOwner) {
                        int[] p = anchor(invOwner);
                        invButton.setPosition(p[0], p[1]);
                        invButton.setMessage(buttonLabel());
                    } else {
                        invButton = null;
                        invOwner = null;
                    }
                }
            }

            @SubscribeEvent
            public static void screenInit(ScreenEvent.Init.Post e) {
                Screen s = e.getScreen();
                if (!(s instanceof InventoryScreen) && !(s instanceof CreativeModeInventoryScreen)) return;
                int[] p = anchor(s);
                Button b = Button.builder(buttonLabel(), btn -> open(s))
                        .bounds(p[0], p[1], 20, 20)
                        .tooltip(Tooltip.create(Component.literal("Uranium Tech Tree")))
                        .build(UraniumReactorClient.Steel::new);
                e.addListener(b);
                invButton = b;
                invOwner = s;
            }

            @SubscribeEvent
            public static void logout(ClientPlayerNetworkEvent.LoggingOut e) {
                TechTreeCommon.CLIENT_UNLOCKED.clear();
                TechTreeCommon.CLIENT_NEW = 0;
                TechTreeCommon.CLIENT_SYNCED = false;
            }
        }

        private TechTreeClient() {}
    }

    public static class TechTreeScreen extends Screen {
        private static final int CW = 94, RH = 72, BOX = 34;
        private static final int HEADER = 58, FOOT = 18;
        private static final float MIN_ZOOM = 0.1f;
        private static final float LOD_ZOOM = 0.42f;
        private static final float LABEL_ZOOM = 0.34f;
        private static final int MAP_W = 118, MAP_H = 68;

        private static final int BG_TOP = 0xFF0A0D10, BG_BOT = 0xFF10151A;
        private static final int PANEL = 0xFF14191F, PANEL_LINE = 0xFF2B343E, SLOT = 0xFF0C1014;
        private static final int TXT = 0xFFECEFF2, TXT2 = 0xFF9FA8B2, TXT3 = 0xFF606A75;
        private static final int LOCKED = 0xFF3A424B, DIM_LINE = 0xFF283038;
        private static final int GOLD = 0xFFF2C94C, GREEN = 0xFF58D26E, RED = 0xFFE0645A;

        private static final class Anim { float hover, sel, dim, unlock = -99f; }

        private static final class Toast {
            final TechNode node;
            float life = 3.4f;
            Toast(TechNode node) { this.node = node; }
        }

        private record Hit(int x0, int y0, int x1, int y1, Runnable run, List<Component> tip) {
            boolean has(int x, int y) { return x >= x0 && x < x1 && y >= y0 && y < y1; }
        }

        // Route orthogonale ou en "Z" a 45 degres : plus lisible et plus industrielle.
        private static final class Route {
            final int ax, ay, bx, by;
            final boolean diag;
            final float h1, h2;
            final int dy;
            final int mid;
            final float l1, l2, l3, len;

            Route(int ax, int ay, int bx, int by) {
                this.ax = ax; this.ay = ay; this.bx = bx; this.by = by;
                int dx = bx - ax, ady = Math.abs(by - ay);
                if (dx > ady + 18 && ady > 6) {
                    diag = true;
                    dy = by - ay;
                    h1 = (dx - ady) / 2f;
                    h2 = dx - h1 - ady;
                    mid = 0;
                    l1 = h1; l2 = ady; l3 = h2; len = h1 + ady + h2;
                } else {
                    diag = false; dy = 0;
                    mid = bx - 12;
                    l1 = Math.abs(mid - ax); l2 = Math.abs(by - ay); l3 = Math.abs(bx - mid);
                    h1 = 0f; h2 = 0f;
                    len = l1 + l2 + l3;
                }
            }

            void at(float s, float[] out) {
                if (diag) {
                    if (s < h1) { out[0] = ax + s; out[1] = ay; }
                    else if (s < h1 + l2) { float u = s - h1; out[0] = ax + h1 + u; out[1] = ay + Math.signum(dy) * u; }
                    else { out[0] = ax + h1 + l2 + (s - h1 - l2); out[1] = by; }
                } else if (s < l1) { out[0] = ax + Math.signum(mid - ax) * s; out[1] = ay; }
                else if (s < l1 + l2) { out[0] = mid; out[1] = ay + Math.signum(by - ay) * (s - l1); }
                else { out[0] = mid + Math.signum(bx - mid) * (s - l1 - l2); out[1] = by; }
            }
        }

        private final Screen parent;
        private boolean skipChar;
        private boolean opened;
        private int lastW, lastH;
        private float panX, panY, zoom = 1f, tPanX, tPanY, tZoom = 1f;
        private boolean dragging;
        private float dragDist;
        private int lastMx = -1, lastMy = -1;
        private TechNode hovered;
        private long lastNano;
        private float time;
        private float buildStart;
        private TechSystem activeSystem = null;
        private List<Category> cats = List.of();
        private Category filter;
        private StatusFilter statusFilter = StatusFilter.ALL;
        private String searchQuery = "";
        private boolean searchFocused = false;
        private final float[] tabAnim = new float[TechTree.SYSTEMS.size() + 1];
        private TechNode selected, shown;
        private float panelAnim, panelScroll, tPanelScroll, panelContentH;
        private final Deque<TechNode> history = new ArrayDeque<>();
        private static boolean guideOpen = true;
        private Set<String> path = Set.of();
        private final Map<String, Integer> steps = new HashMap<>();
        private final List<TechNode> stepList = new ArrayList<>();
        private final Map<String, Anim> anims = new HashMap<>();
        private final Random rnd = new Random();
        private Set<String> known = new HashSet<>();
        private float shownProgress;
        private int doneCount;
        private final List<Hit> hits = new ArrayList<>();
        private final Map<String, ItemStack> stacks = new HashMap<>();
        private int py, pTop, pBot, pX, pW;
        private float pA = 1f;
        private float uiOpen = 1f;
        private String statusBanner = "";
        private float statusBannerTimer = 0f;

        // La couleur du systeme actif teinte legerement le fond et le cadre.
        private float ambR = 0.44f, ambG = 0.81f, ambB = 0.23f;
        private float flashA;
        private int flashCol = 0xFFFFFFFF;
        private float lockedHover;
        private float beaconT;
        private TechNode beacon;
        private float celebrateT;
        private float celebrateMax = 4.4f;
        private String celebrateTitle = "", celebrateSub = "";
        private int celebrateCol = 0xFF6FCF3A;
        private final List<Toast> toasts = new ArrayList<>();
        private final Set<TechSystem> completed = new HashSet<>();
        private boolean allDone;
        private int mapX0, mapY0, mapX1, mapY1;
        private int mapAX0, mapAY0;
        private float mapSX, mapSY;
        private boolean mapHover;
        private int minCol, maxCol, minRow, maxRow;
        // Animation d'ouverture / fermeture (2026-12-08) : glissement de l'en-tete et du pied, zoom leger de l'arbre,
        // balayage lumineux a l'ouverture ; a la fermeture l'ecran se replie en 0,22 s avant de rendre la main au jeu.
        private boolean closing;
        private float closeT;
        private static final float OPEN_DUR = 0.38f, CLOSE_DUR = 0.22f;

        public TechTreeScreen() { this(null); }

        public TechTreeScreen(Screen parent) {
            super(Component.literal("Tech tree"));
            this.parent = parent;
        }

        @Override public boolean isPauseScreen() { return false; }

        @Override public void onClose() {
            if (closing) return;
            closing = true;
            closeT = 0f;
            searchFocused = false;
            sfx(SoundEvents.UI_BUTTON_CLICK.value(), 0.8f, 0.18f);
        }

        // 0 -> 1 a l'ouverture, 1 -> 0 pendant la fermeture.
        private float openAmount() {
            if (closing) { float u = Draw.clamp(closeT / CLOSE_DUR); return 1f - u * u; }
            return Draw.easeOut(time / OPEN_DUR);
        }

        @Override protected void init() {
            closing = false;
            if (!opened) {
                Set<Category> used = new LinkedHashSet<>();
                for (Category c : TechTree.CATEGORIES)
                    for (TechNode n : TechTree.BY_ID.values()) if (n.cat() == c) { used.add(c); break; }
                for (TechNode n : TechTree.BY_ID.values()) used.add(n.cat());
                cats = new ArrayList<>(used);
                known = new HashSet<>(TechTreeCommon.CLIENT_UNLOCKED);
                TechTreeCommon.CLIENT_NEW = 0;
                activeSystem = lastPage = currentHighestSystem();
                bounds();
                completed.clear();
                for (TechSystem s : TechTree.SYSTEMS) if (isSystemCompleted(s)) completed.add(s);
                allDone = TechTree.BY_ID.values().stream().allMatch(TechTreeScreen::unlocked);
                snapAmbient();
                buildStart = time;
                fit(true);
                opened = true;
            } else if (width != lastW || height != lastH) {
                fit(false);
            }
            lastW = width;
            lastH = height;
        }

        private void replayBuild() {
            buildStart = time;
            anims.clear();
            toasts.clear();
            fit(false);
            notifyBanner("Building tech tree...");
        }

        private void resetView() {
            filter = null;
            statusFilter = StatusFilter.ALL;
            searchQuery = "";
            fit(false);
        }

        private static void sfx(SoundEvent sound, float pitch, float volume) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.getSoundManager() != null) mc.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch, volume));
        }

        private static int ambientTarget() {
            return TechTree.SYS_URANIUM.color();
        }

        private int ambientCol() {
            int r = Math.round(ambR * 255f), g = Math.round(ambG * 255f), b = Math.round(ambB * 255f);
            return 0xFF000000 | r << 16 | g << 8 | b;
        }

        private void snapAmbient() {
            int c = activeSystem != null ? activeSystem.color() : ambientTarget();
            ambR = ((c >> 16) & 255) / 255f;
            ambG = ((c >> 8) & 255) / 255f;
            ambB = (c & 255) / 255f;
        }

        private void stepAmbient(float dt) {
            int c = activeSystem != null ? activeSystem.color() : ambientTarget();
            float k = 1f - (float) Math.exp(-dt * 3.2f);
            ambR += (((c >> 16) & 255) / 255f - ambR) * k;
            ambG += (((c >> 8) & 255) / 255f - ambG) * k;
            ambB += ((c & 255) / 255f - ambB) * k;
        }

        private void addToast(TechNode n) {
            for (Toast t : toasts) if (t.node == n) return;
            toasts.add(0, new Toast(n));
            while (toasts.size() > 4) toasts.remove(toasts.size() - 1);
        }

        private void sectorClear(TechSystem sys) {
            celebrateT = 4.4f;
            celebrateMax = 4.4f;
            celebrateTitle = sys.label() + " tier complete!";
            int si = TechTree.SYSTEMS.indexOf(sys);
            celebrateSub = si >= 0 && si + 1 < TechTree.SYSTEMS.size() ? "Next tier unlocked: " + TechTree.SYSTEMS.get(si + 1).label() : "Every tier is open";
            celebrateCol = sys.color();
            sfx(SoundEvents.PLAYER_LEVELUP, 1.0f, 0.28f);
        }

        private void coreClear() {
            celebrateT = 5.6f;
            celebrateMax = 5.6f;
            celebrateTitle = "Everything researched!";
            celebrateSub = "You discovered every technology of the mod";
            celebrateCol = 0xFFB6F25A;
            sfx(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0f, 0.45f);
        }

        private TechNode nextStep() {
            TechNode active = null, any = null;
            for (TechNode n : TechTree.BY_ID.values()) {
                if (!available(n) || n.bonus()) continue;
                if (activeSystem != null && n.system() == activeSystem && earlier(n, active)) active = n;
                if (earlier(n, any)) any = n;
            }
            if (active != null) return active;
            if (any != null) return any;
            for (TechNode n : TechTree.BY_ID.values()) if (available(n)) return n;
            return null;
        }

        private static boolean earlier(TechNode n, TechNode best) {
            return best == null || n.col() < best.col() || (n.col() == best.col() && n.row() < best.row());
        }

        private void guideNext() {
            TechNode n = nextStep();
            if (n == null) {
                notifyBanner("Nothing reachable left - collect the missing materials!");
                sfx(SoundEvents.UI_BUTTON_CLICK.value(), 0.7f, 0.35f);
                return;
            }
            if (activeSystem != null && n.system() != activeSystem && isSystemUnlocked(n.system())) {
                page(n.system());
            }
            selectNode(n);
            tZoom = Draw.clamp(Math.max(tZoom, 0.78f), MIN_ZOOM, 2.5f);
            float freeW = width - panelW();
            tPanX = freeW / 2f - (nx(n) + BOX / 2f) * tZoom;
            tPanY = (HEADER + height - FOOT) / 2f - (ny(n) + BOX / 2f) * tZoom;
            beacon = n;
            beaconT = 5.2f;
            notifyBanner("Next step: " + n.title());
            sfx(SoundEvents.UI_BUTTON_CLICK.value(), 1.35f, 0.4f);
        }

        private void checkMilestones() {
            for (TechSystem s : TechTree.SYSTEMS) {
                if (!completed.contains(s) && isSystemCompleted(s) && time > 1.2f) {
                    completed.add(s);
                    sectorClear(s);
                }
            }
            boolean nowAll = TechTree.BY_ID.values().stream().allMatch(TechTreeScreen::unlocked);
            if (nowAll && !allDone && time > 1.5f) {
                allDone = true;
                coreClear();
            }
        }

        private static int[] systemStat(TechSystem sys) {
            int have = 0, total = 0;
            for (TechNode n : TechTree.BY_ID.values()) {
                if (n.system() == sys && !n.bonus()) {
                    total++;
                    if (unlocked(n)) have++;
                }
            }
            return new int[] { have, total };
        }

        private static int[] systemBonusStat(TechSystem sys) {
            int have = 0, total = 0;
            for (TechNode n : TechTree.BY_ID.values()) {
                if (n.system() == sys && n.bonus()) {
                    total++;
                    if (unlocked(n)) have++;
                }
            }
            return new int[] { have, total };
        }

        private static boolean isSystemCompleted(TechSystem sys) {
            int[] st = systemStat(sys);
            return st[0] >= st[1];
        }

        private static TechSystem previousSystem(TechSystem sys) {
            if (sys == null) return null;
            for (int i = 0; i < TechTree.SYSTEMS.size(); i++) {
                if (TechTree.SYSTEMS.get(i) == sys && i > 0) {
                    return TechTree.SYSTEMS.get(i - 1);
                }
            }
            return null;
        }

        // Premier systeme non termine avant sys (celui qui bloque vraiment, pas forcement le precedent).
        private static TechSystem blockingSystem(TechSystem sys) {
            for (TechSystem s : TechTree.SYSTEMS) {
                if (s == sys) break;
                if (!isSystemCompleted(s)) return s;
            }
            return previousSystem(sys);
        }

        // Chaîne stricte : Metals -> Thorium -> Uranium -> Plastics -> Radium -> Polonium -> Plutonium
        private static boolean isSystemUnlocked(TechSystem sys) {
            if (sys == null) return true;
            for (TechSystem s : TechTree.SYSTEMS) {
                if (s == sys) return true;
                if (!isSystemCompleted(s)) return false;
            }
            return true;
        }

        private static TechSystem currentHighestSystem() {
            TechSystem cur = TechTree.SYSTEMS.get(0);
            for (TechSystem s : TechTree.SYSTEMS) {
                if (isSystemUnlocked(s)) cur = s;
            }
            return cur;
        }

        private void stepPage(int delta) {
            List<TechSystem> order = new ArrayList<>();
            order.add(null);
            order.addAll(TechTree.SYSTEMS);
            int idx = order.indexOf(activeSystem);
            if (idx < 0) idx = 0;
            int nextIdx = Math.max(0, Math.min(order.size() - 1, idx + delta));
            selectSystem(order.get(nextIdx));
        }

        private void notifyBanner(String msg) {
            statusBanner = msg;
            statusBannerTimer = 2.8f;
        }

        private void selectSystem(TechSystem sys) {
            if (sys != null && !isSystemUnlocked(sys)) {
                TechSystem prev = blockingSystem(sys);
                int[] st = prev != null ? systemStat(prev) : new int[] { 0, 0 };
                notifyBanner("Finish " + (prev != null ? prev.label() : "previous") + " (" + st[0] + "/" + st[1] + ") to unlock " + sys.label() + "!");
                return;
            }
            page(sys);
            if (selected != null && sys != null && selected.system() != sys) {
                selectNode(null);
            }
            frameFilter();
        }

        private void fit(boolean instant) {
            List<TechNode> l = revealedNodes();
            if (l.isEmpty()) l = visibleNodes();
            frame(front(l), overview ? MIN_ZOOM : 0.40f, overview ? 1f : 1.6f, instant);
        }

        // Noeuds lisibles : debloques ou accessibles immediatement.
        private List<TechNode> revealedNodes() {
            List<TechNode> l = new ArrayList<>();
            for (TechNode n : TechTree.BY_ID.values()) {
                if (!isRevealed(n)) continue;
                if (activeSystem != null && n.system() != activeSystem) continue;
                if (matchesFilter(n)) l.add(n);
            }
            if (!l.isEmpty()) return l;
            for (TechNode n : TechTree.BY_ID.values()) {
                if (!isRevealed(n)) continue;
                if (activeSystem == null || n.system() == activeSystem) l.add(n);
            }
            return l;
        }

        // Tous les noeuds visibles, y compris les silhouettes de brouillard de guerre.
        private List<TechNode> visibleNodes() {
            List<TechNode> l = new ArrayList<>();
            for (TechNode n : TechTree.BY_ID.values()) {
                if (!isVisible(n)) continue;
                if (activeSystem != null && n.system() != activeSystem) continue;
                l.add(n);
            }
            return l;
        }

        private boolean matchesFilter(TechNode n) {
            if (!isRevealed(n)) return false;
            if (filter != null && n.cat() != filter) return false;
            if (statusFilter == StatusFilter.UNLOCKED && !unlocked(n)) return false;
            if (statusFilter == StatusFilter.AVAILABLE && !available(n)) return false;
            if (!searchQuery.isEmpty()) {
                String q = searchQuery.toLowerCase(Locale.ROOT);
                return n.title().toLowerCase(Locale.ROOT).contains(q)
                        || n.id().toLowerCase(Locale.ROOT).contains(q)
                        || n.itemId().toLowerCase(Locale.ROOT).contains(q)
                        || n.system().label().toLowerCase(Locale.ROOT).contains(q);
            }
            return true;
        }

        private boolean isNodeInActiveSystem(TechNode n) {
            return activeSystem == null || n.system() == activeSystem;
        }

        /** Sans filtre, une page s'ouvre sur sa section de recherche ; la vue d'ensemble montre tout. */
        private Collection<TechNode> front(List<TechNode> l) {
            if (activeSystem == null || overview || filter != null || statusFilter != StatusFilter.ALL || !searchQuery.isEmpty()) return l;
            List<TechNode> m = new ArrayList<>();
            for (TechNode n : l) if (layout().of.get(n.id()).name.equals("Research")) m.add(n);
            return m.isEmpty() ? l : m;
        }

        private void frame(Collection<TechNode> ns, float zMin, float zMax, boolean instant) {
            if (ns.isEmpty()) return;
            int minC = Integer.MAX_VALUE, maxC = 0, minR = Integer.MAX_VALUE, maxR = 0;
            for (TechNode n : ns) {
                minC = Math.min(minC, gc(n)); maxC = Math.max(maxC, gc(n));
                minR = Math.min(minR, gr(n)); maxR = Math.max(maxR, gr(n));
            }
            float x0 = minC * CW - 44f, y0 = minR * RH - 50f, x1 = maxC * CW + BOX + 40f, y1 = maxR * RH + BOX + 30f;
            float w = x1 - x0, h = y1 - y0;
            float right = selected != null ? panelW() : 0f;
            float aw = width - right - 30f, ah = height - HEADER - FOOT - 22f;
            float z = Draw.clamp(Math.min(aw / w, ah / h), zMin, zMax);
            float read = snap(0.5f);
            if (!overview && z < read && ns.size() > 1) {
                // Trop dezoome pour lire les noms : on garde un zoom lisible, centre sur la prochaine etape (ou le debut du palier).
                TechNode at = null;
                for (TechNode n : nextSteps(1)) if (ns.contains(n)) at = n;
                if (at == null) for (TechNode n : ns) if (at == null || gc(n) < gc(at) || gc(n) == gc(at) && gr(n) < gr(at)) at = n;
                boolean start = !available(at);
                tZoom = z = read;
                float cx = nx(at) + BOX / 2f, cy = ny(at) + BOX / 2f;
                tPanX = start ? 15f - x0 * z : Math.min(15f - x0 * z, aw / 2f - cx * z);
                tPanY = HEADER + 11f + ah / 2f - cy * z;
                if (start) tPanY = Math.min(tPanY, HEADER + 11f - y0 * z); // palier termine : on part de son premier noeud, sans vide au-dessus
                if (instant) { zoom = tZoom; panX = tPanX; panY = tPanY; }
                return;
            }
            if (!overview) z = snap(z);
            tZoom = z;
            tPanX = (w * z <= aw ? 15f + (aw - w * z) / 2f : 15f) - x0 * z;
            tPanY = (h * z <= ah ? HEADER + 11f + (ah - h * z) / 2f : HEADER + 11f) - y0 * z;
            if (instant) { zoom = tZoom; panX = tPanX; panY = tPanY; }
        }

        private boolean overview;

        // Zoom arrondi a un nombre entier de pixels d'ecran par pixel d'interface : textes et icones nets.
        private static float snap(float z) {
            float gs = Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
            return Math.max(2f, Math.round(z * gs)) / gs;
        }

        private void toggleOverview() {
            overview = !overview;
            filter = null;
            statusFilter = StatusFilter.ALL;
            searchQuery = "";
            fit(false);
        }

        // Sur une page, la place vient de sa mise en page (sections) ; sur la carte generale, des colonnes et rangees de l'arbre.
        private int gc(TechNode n) { int[] p = activeSystem == null ? null : layout().at.get(n.id()); return p == null ? n.col() : p[0]; }
        private int gr(TechNode n) { int[] p = activeSystem == null ? null : layout().at.get(n.id()); return p == null ? n.row() : p[1]; }
        private int nx(TechNode n) { return gc(n) * CW; }
        private int ny(TechNode n) { return gr(n) * RH; }

        /** Une famille de cases sur une page : son titre, son cadre et ses noeuds. x, y, w, h en cases. */
        private static final class Section { final String name; final List<TechNode> nodes = new ArrayList<>(); final Map<String, int[]> in = new HashMap<>(); int x, y, w, h; Section(String name) { this.name = name; } }

        private static final class Layout { final List<Section> sections = new ArrayList<>(); final Map<String, int[]> at = new HashMap<>(); final Map<String, Section> of = new HashMap<>(); }

        private static final Map<TechSystem, Layout> LAYOUTS = new HashMap<>();

        private Layout layout() { return LAYOUTS.computeIfAbsent(activeSystem, TechTreeScreen::arrange); }

        private static final List<String> SECTIONS = List.of("Research", "Gear", "Components", "Gunsmithing", "Attachments", "Large machines", "Storage network", "Climate", "Wasteland loot", "Computers", "Food", "Vehicles", "Firearms");

        /** Armures (une rangee par tenue) et outils (armes, pioche, hache, pelle, houe). */
        private static final List<String> PIECES = List.of("helmet", "chestplate", "leggings", "boots"), TOOLS = List.of("sword", "pickaxe", "axe", "shovel", "hoe");

        private static int piece(TechNode n) {
            if (n.id().startsWith("arms_")) return 10;
            String end = n.id().substring(n.id().lastIndexOf('_') + 1);
            return n.id().startsWith("vaelkor") ? -1 : PIECES.contains(end) ? PIECES.indexOf(end) : TOOLS.contains(end) ? 10 + TOOLS.indexOf(end) : -1;
        }

        private static String family(TechNode n) {
            if (piece(n) >= 0) return "Gear";
            if (!n.bonus()) return "Research"; // tout ce qui est obligatoire reste ensemble
            String id = n.id();
            return switch (id.substring(0, Math.max(0, id.indexOf('_') + 1))) {
                case "fa_" -> "Firearms";
                case "ar_" -> n.system() == TechTree.SYS_POLONIUM ? "Research" : "Gunsmithing";
                case "at_", "sk_" -> "Attachments";
                case "ve_" -> "Vehicles";
                case "pc_" -> "Computers";
                case "cp_" -> "Components";
                case "mb_" -> "Large machines";
                case "st_" -> "Storage network";
                case "cl_" -> "Climate";
                case "mn_" -> "Wasteland loot";
                case "fd_" -> n.system() == TechTree.SYS_METALS || n.system() == TechTree.SYS_RADIUM ? "Food" : "Research";
                default -> "Research";
            };
        }

        /**
         * Range une page : les noeuds partent dans leur section, chaque section perd ses rangees et colonnes vides, puis elles se placent de haut en bas la ou il y a de la place.
         * Les liens entre deux sections deviennent un talon avec l'icone du parent (farLink) : plus de fil qui traverse la page.
         */
        private static Layout arrange(TechSystem sys) {
            Layout l = new Layout();
            Map<String, Section> by = new HashMap<>();
            for (TechNode n : TechTree.BY_ID.values()) if (n.system() == sys) by.computeIfAbsent(family(n), Section::new).nodes.add(n);
            int wide = 15;
            for (String name : SECTIONS) {
                Section s = by.get(name);
                if (s == null) continue;
                l.sections.add(s);
                java.util.TreeSet<Integer> cols = new java.util.TreeSet<>(), rows = new java.util.TreeSet<>();
                for (TechNode n : s.nodes) { cols.add(n.col()); rows.add(n.row()); }
                List<Integer> c = new ArrayList<>(cols), r = new ArrayList<>(rows);
                s.nodes.sort(Comparator.comparingInt(TechNode::row).thenComparingInt(TechNode::col));
                boolean grid = name.equals("Firearms");
                int per = grid ? Math.min(12, Math.max(6, (int) Math.ceil(Math.sqrt(s.nodes.size() * 2.4)))) : 0;
                List<String> sets = new ArrayList<>();
                if (name.equals("Gear")) for (TechNode n : s.nodes) { String k = piece(n) >= 10 ? "tools" : n.id().substring(0, n.id().indexOf('_')); if (!sets.contains(k)) sets.add(k); }
                for (int i = 0; i < s.nodes.size(); i++) {
                    TechNode n = s.nodes.get(i);
                    int[] p = grid ? new int[] { i % per, i / per } : !sets.isEmpty() ? new int[] { piece(n) % 10, sets.indexOf(piece(n) >= 10 ? "tools" : n.id().substring(0, n.id().indexOf('_'))) } : new int[] { c.indexOf(n.col()), r.indexOf(n.row()) };
                    for (int[] q : s.in.values()) if (q[0] == p[0] && q[1] == p[1]) { p[0] = s.w; break; } // deux cases d'armes sur la page : cote a cote
                    s.in.put(n.id(), p);
                    s.w = Math.max(s.w, p[0] + 1);
                    s.h = Math.max(s.h, p[1] + 1);
                }
                if (name.equals("Research")) wide = Math.max(wide, s.w);
            }
            List<Section> done = new ArrayList<>();
            for (Section s : l.sections) {
                search:
                for (int y = 0; ; y++) for (int x = 0; x == 0 || x + s.w <= wide; x++) {
                    boolean ok = true;
                    for (Section o : done) if (x < o.x + o.w + 1 && o.x < x + s.w + 1 && y < o.y + o.h + 1 && o.y < y + s.h + 1) { ok = false; break; }
                    if (ok) { s.x = x; s.y = y; break search; }
                }
                done.add(s);
                for (TechNode n : s.nodes) { int[] p = s.in.get(n.id()); l.at.put(n.id(), new int[] { s.x + p[0], s.y + p[1] }); l.of.put(n.id(), s); }
            }
            return l;
        }

        /** Cadres des sections, derriere les liens. Une section encore inconnue du joueur ne s'annonce pas. */
        private void drawSections(GuiGraphicsExtractor g) {
            if (activeSystem == null) return;
            int amb = ambientCol();
            for (Section s : layout().sections) {
                int seen = 0, done = 0;
                for (TechNode n : s.nodes) { if (isVisible(n)) seen++; if (unlocked(n)) done++; }
                if (seen == 0) continue;
                int x0 = s.x * CW - 38, y0 = s.y * RH - 32, x1 = (s.x + s.w - 1) * CW + BOX + 34, y1 = (s.y + s.h - 1) * RH + BOX + 24;
                if (!onScreen(x0, y0, x1 - x0, y1 - y0)) continue;
                float a = uiOpen * Draw.clamp((time - buildStart) / 0.35f);
                int t = lw(1);
                Draw.rect(g, x0, y0, x1, y1, Draw.alpha(0xFF07090C, 0.52f * a));
                Draw.rect(g, x0, y0, x1, y0 + t, Draw.alpha(amb, 0.75f * a));
                Draw.rect(g, x0, y1 - t, x1, y1, Draw.alpha(amb, 0.22f * a));
                Draw.rect(g, x0, y0, x0 + t, y1, Draw.alpha(amb, 0.22f * a));
                Draw.rect(g, x1 - t, y0, x1, y1, Draw.alpha(amb, 0.22f * a));
                String name = s.name + "  " + done + "/" + s.nodes.size();
                float k = Math.min(Math.max(1f, 1f / Math.max(0.05f, zoom)), (x1 - x0) / (float) (font.width(name) + 14));
                Draw.push(g, x0, y0 - 13 * k, k);
                Draw.rect(g, 0, 0, font.width(name) + 12, 13, Draw.alpha(Draw.mix(0xFF0B0E12, amb, 0.22f), 0.95f * a));
                Draw.text(g, font, name, 6, 3, Draw.alpha(done == s.nodes.size() ? GREEN : TXT, a), false);
                Draw.pop(g);
            }
        }
        private static boolean unlocked(TechNode n) { return TechTreeCommon.CLIENT_UNLOCKED.contains(n.id()); }

        // Direct next step : système débloqué + tous les parents directs débloqués
        private static boolean available(TechNode n) {
            if (unlocked(n) || !isSystemUnlocked(n.system())) return false;
            for (String p : n.parents()) if (!TechTreeCommon.CLIENT_UNLOCKED.contains(p)) return false;
            return true;
        }

        // N'affiche que ce qui est déjà débloqué ou directement accessible ensuite (pas la suite après)
        private static boolean isRevealed(TechNode n) {
            return unlocked(n) || available(n);
        }

        // Brouillard de guerre : uniquement la frontiere directe, pas tout le systeme.
        private static boolean isFog(TechNode n) {
            if (isRevealed(n)) return false;
            if (!isSystemUnlocked(n.system())) return false;
            if (n.bonus()) return true;
            for (String pid : n.parents()) {
                TechNode p = TechTree.BY_ID.get(pid);
                if (p != null && isRevealed(p)) return true;
            }
            return false;
        }

        private static boolean isSeen(TechNode n) { return isRevealed(n) || isFog(n); }

        /** Une page par materiau (2026-12-28) : hors de la carte generale, seuls les noeuds de la page existent a l'ecran. */
        private boolean isVisible(TechNode n) { return isNodeInActiveSystem(n) && isSeen(n); }

        /** Change de page : cadre de la mini-carte, vague d'apparition et fondu entre les deux decors. */
        private void page(TechSystem sys) {
            if (sys != activeSystem) { lastPage = activeSystem; pageFade = 0f; }
            activeSystem = sys;
            buildStart = time;
            bounds();
        }

        private void bounds() {
            minCol = minRow = Integer.MAX_VALUE; maxCol = maxRow = Integer.MIN_VALUE;
            for (TechNode n : TechTree.BY_ID.values()) if (isNodeInActiveSystem(n)) {
                minCol = Math.min(minCol, gc(n)); maxCol = Math.max(maxCol, gc(n));
                minRow = Math.min(minRow, gr(n)); maxRow = Math.max(maxRow, gr(n));
            }
        }

        private TechSystem lastPage;
        private float pageFade = 1f;

        private static int have(Item it) {
            Minecraft mc = Minecraft.getInstance();
            if (it == null || mc.player == null) return 0;
            Inventory inv = mc.player.getInventory();
            int c = 0;
            for (int i = 0; i < inv.getContainerSize(); i++) {
                ItemStack s = inv.getItem(i);
                if (s.is(it)) c += s.getCount();
            }
            return c;
        }

        private Anim anim(TechNode n) { return anims.computeIfAbsent(n.id(), k -> new Anim()); }

        // Ouverture v3 (2026-12-08) : vague radiale depuis le centre de la vue (et non plus colonne par colonne,
        // qui faisait attendre ~2 s les noeuds de droite depuis que l'arbre est plus large). Tout est la en < 0.8 s.
        private float appear(TechNode n) {
            float elapsed = time - buildStart;
            float sx = panX + (nx(n) + BOX / 2f) * zoom, sy = panY + (ny(n) + BOX / 2f) * zoom;
            float cxs = width / 2f, cys = (HEADER + height - FOOT) / 2f;
            float d = (float) (Math.hypot(sx - cxs, sy - cys) / Math.max(1.0, Math.hypot(width / 2.0, height / 2.0)));
            return Draw.clamp((elapsed - 0.08f - 0.40f * Draw.clamp(d)) / 0.30f);
        }

        private ItemStack stackOf(String itemId) {
            return stacks.computeIfAbsent(itemId, k -> {
                Item it = TechTree.resolve(k);
                return new ItemStack(it != null ? it : Items.BARRIER);
            });
        }

        /** Icone d'un noeud. Une case groupee fait defiler sa famille quand on la regarde. */
        private ItemStack stack(TechNode n) {
            List<String> l = TechTree.GROUPS.get(n.id());
            return stackOf(l == null || n != hovered && n != selected && n != shown ? n.itemId() : l.get((int) (time * 1.6f) % l.size()));
        }

        private String itemName(String itemId) { return TechTree.nameOf(itemId); }

        private TechNode nodeAt(double mx, double my) {
            double wx = (mx - panX) / zoom, wy = (my - panY) / zoom;
            for (TechNode n : TechTree.BY_ID.values()) {
                if (!isVisible(n) || appear(n) <= 0.1f) continue;
                if (wx >= nx(n) && wx < nx(n) + BOX && wy >= ny(n) && wy < ny(n) + BOX) return n;
            }
            return null;
        }

        private int panelW() { return Math.max(148, Math.min(206, Math.round(width * 0.44f))); }

        private int panelX() { return width - Math.round(panelW() * Draw.easeOut(panelAnim)); }

        private boolean overUi(double mx, double my) {
            return my < HEADER || my >= height - FOOT || (panelAnim > 0.02f && mx >= panelX());
        }

        private void step(float dt, int mx, int my) {
            if (statusBannerTimer > 0f) statusBannerTimer = Math.max(0f, statusBannerTimer - dt);
            if (beaconT > 0f) beaconT = Math.max(0f, beaconT - dt);
            if (celebrateT > 0f) celebrateT = Math.max(0f, celebrateT - dt);
            if (flashA > 0f) flashA = Math.max(0f, flashA - dt * 2.1f);
            stepAmbient(dt);
            pageFade = Math.min(1f, pageFade + dt * 2.6f);

            float k = 1f - (float) Math.exp(-dt * 14f);
            panX += (tPanX - panX) * k;
            panelScroll += (tPanelScroll - panelScroll) * (1f - (float) Math.exp(-dt * 20f));
            if (Math.abs(tPanelScroll - panelScroll) < 0.4f) panelScroll = tPanelScroll;
            panY += (tPanY - panY) * k;
            zoom += (tZoom - zoom) * k;

            hovered = overUi(mx, my) || (dragging && dragDist >= 4f) ? null : nodeAt(mx, my);
            float kh = 1f - (float) Math.exp(-dt * 16f), kd = 1f - (float) Math.exp(-dt * 9f);
            float lh = hovered != null && !isRevealed(hovered) ? 1f : 0f;
            lockedHover += (lh - lockedHover) * (1f - (float) Math.exp(-dt * 8f));
            boolean hasActiveFilter = filter != null || statusFilter != StatusFilter.ALL || !searchQuery.isEmpty();
            for (TechNode n : TechTree.BY_ID.values()) {
                Anim a = anim(n);
                a.hover += ((n == hovered ? 1f : 0f) - a.hover) * kh;
                a.sel += ((n == selected ? 1f : 0f) - a.sel) * kh;
                float bySystem = !isNodeInActiveSystem(n) ? 0.88f : 0f;
                float byFilter = hasActiveFilter && !matchesFilter(n) ? 1f : 0f;
                float byPath = selected != null && !path.contains(n.id()) ? 0.55f : 0f;
                a.dim += (Math.max(bySystem, Math.max(byFilter, byPath)) - a.dim) * kd;
            }
            for (int i = 0; i < tabAnim.length; i++) {
                TechSystem s = i == 0 ? null : TechTree.SYSTEMS.get(i - 1);
                boolean on = activeSystem == s;
                tabAnim[i] += ((on ? 1f : 0f) - tabAnim[i]) * kd;
            }
            panelAnim += ((selected != null ? 1f : 0f) - panelAnim) * (1f - (float) Math.exp(-dt * 12f));
            if (selected == null && panelAnim < 0.01f) shown = null;

            Set<String> cur = TechTreeCommon.CLIENT_UNLOCKED;
            boolean anyUnlock = false;
            if (cur.size() != known.size() || !known.containsAll(cur)) {
                for (String id : cur) {
                    TechNode n = TechTree.BY_ID.get(id);
                    if (n != null && !known.contains(id)) { burst(n); anyUnlock = true; }
                }
                known = new HashSet<>(cur);
                if (selected != null) computePath();
            }
            if (anyUnlock) {
                sfx(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.18f + rnd.nextFloat() * 0.12f, 0.30f);
                checkMilestones();
            }
            TechTreeCommon.CLIENT_NEW = 0;

            int done = 0;
            for (TechNode n : TechTree.BY_ID.values()) if (unlocked(n)) done++;
            doneCount = done;
            float target = TechTree.BY_ID.isEmpty() ? 0f : done / (float) TechTree.BY_ID.size();
            shownProgress += (target - shownProgress) * (1f - (float) Math.exp(-dt * 5f));

            for (int i = toasts.size() - 1; i >= 0; i--) {
                Toast t = toasts.get(i);
                t.life -= dt;
                if (t.life <= 0f) toasts.remove(i);
            }
        }

        private void burst(TechNode n) {
            Anim a = anim(n);
            a.unlock = time;
            addToast(n);
            flashA = Math.min(1f, flashA + 0.55f);
            flashCol = n.color();
        }

        private boolean goingBack;

        private void back() {
            if (history.isEmpty()) { selectNode(null); return; }
            goingBack = true;
            focusNode(history.pop());
            goingBack = false;
            sfx(SoundEvents.UI_BUTTON_CLICK.value(), 0.9f, 0.25f);
        }

        /** Fiche de fabrication d'un objet (avec ou sans noeud dans l'arbre). */
        private void openCraft(String itemId) {
            if (!CraftScreen.canOpen(itemId)) return;
            sfx(SoundEvents.UI_BUTTON_CLICK.value(), 1.1f, 0.3f);
            Minecraft.getInstance().setScreen(new CraftScreen(this, itemId));
        }

        private void selectNode(TechNode n) {
            selected = n;
            if (n == null) { computePath(); return; }
            if (activeSystem != null && n.system() != activeSystem && isSystemUnlocked(n.system())) {
                page(n.system());
            }
            if (shown != null && shown != n && !goingBack) { history.push(shown); while (history.size() > 30) history.removeLast(); }
            shown = n;
            panelScroll = tPanelScroll = 0f;
            computePath();
            revealNode(n);
        }

        private void computePath() {
            steps.clear();
            stepList.clear();
            if (selected == null) { path = Set.of(); return; }
            path = TechTree.pathTo(selected.id());
            Map<String, Integer> memo = new HashMap<>();
            for (String id : path) {
                TechNode m = TechTree.BY_ID.get(id);
                if (m != null && !unlocked(m)) stepList.add(m);
            }
            stepList.sort(Comparator.comparingInt((TechNode m) -> TechTree.depth(m.id(), memo, new HashSet<>()))
                    .thenComparingInt(TechNode::col).thenComparingInt(TechNode::row));
            for (int i = 0; i < stepList.size(); i++) steps.put(stepList.get(i).id(), i + 1);
        }

        private void revealNode(TechNode n) {
            float freeW = width - panelW() - 12f;
            float sxn = tPanX + (nx(n) + BOX / 2f) * tZoom, syn = tPanY + (ny(n) + BOX / 2f) * tZoom;
            float mX = 40f, mTop = HEADER + 36f, mBot = height - FOOT - 40f;
            if (sxn > freeW - mX) tPanX -= sxn - (freeW - mX);
            else if (sxn < mX) tPanX += mX - sxn;
            if (syn > mBot) tPanY -= syn - mBot;
            else if (syn < mTop) tPanY += mTop - syn;
        }

        private void focusNode(TechNode n) {
            if (!isRevealed(n)) return;
            if (activeSystem != null && n.system() != activeSystem && isSystemUnlocked(n.system())) {
                page(n.system());
            }
            selectNode(n);
            tPanX = (width - panelW()) / 2f - (nx(n) + BOX / 2f) * tZoom;
            tPanY = (HEADER + (height - FOOT)) / 2f - (ny(n) + BOX / 2f) * tZoom;
        }

        void focusItem(String itemId) {
            TechNode n = TechTree.nodeOfItem(itemId);
            if (n != null && isRevealed(n)) focusNode(n);
        }

        private void openAlmanac(String mobId) {
            Minecraft.getInstance().setScreen(new AlmanacScreen(this, mobId));
        }

        // Met en avant le chemin de deblocage du noeud selectionne.
        private void traceSelected() {
            if (selected == null) return;
            computePath();
            beacon = selected;
            beaconT = 5.2f;
            notifyBanner("Path: " + path.size() + " step" + (path.size() == 1 ? "" : "s"));
            sfx(SoundEvents.UI_BUTTON_CLICK.value(), 1.25f, 0.35f);
        }

        private void setFilter(Category c) {
            filter = (c != null && c == filter) ? null : c;
            frameFilter();
        }

        private void cycleStatusFilter() {
            StatusFilter[] vals = StatusFilter.values();
            statusFilter = vals[(statusFilter.ordinal() + 1) % vals.length];
            frameFilter();
        }

        private void frameFilter() {
            if (filter == null && statusFilter == StatusFilter.ALL && searchQuery.isEmpty() && activeSystem == null) {
                fit(false);
                return;
            }
            frame(front(visibleNodes()), overview ? MIN_ZOOM : 0.40f, overview ? 1f : 1.35f, false);
        }

        private void cycleFilter() {
            int i = filter == null ? 0 : cats.indexOf(filter) + 1;
            i = (i + 1) % (cats.size() + 1);
            filter = i == 0 ? null : cats.get(i - 1);
            frameFilter();
        }

        @Override public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
            if (closing) return true;
            if (e.button() == 0) {
                searchFocused = false;
                for (int i = hits.size() - 1; i >= 0; i--) {
                    Hit h = hits.get(i);
                    if (h.has(lastMx, lastMy)) { h.run().run(); return true; }
                }
                if (overUi(lastMx, lastMy)) return true;
                dragging = true;
                dragDist = 0f;
                tPanX = panX; tPanY = panY; tZoom = zoom;
                return true;
            }
            return super.mouseClicked(e, doubleClick);
        }

        @Override public boolean mouseReleased(MouseButtonEvent e) {
            if (dragging && dragDist < 4f) {
                TechNode hit = overUi(lastMx, lastMy) ? null : nodeAt(lastMx, lastMy);
                if (hit != null && isFog(hit)) {
                    notifyBanner("Undiscovered technology - follow the gold next steps.");
                    sfx(SoundEvents.UI_BUTTON_CLICK.value(), 0.65f, 0.30f);
                    hit = null;
                }
                selectNode(hit);
            }
            dragging = false;
            return super.mouseReleased(e);
        }

        @Override public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
            if (dragging) {
                panX += (float) dx;
                panY += (float) dy;
                tPanX = panX;
                tPanY = panY;
                dragDist += (float) (Math.abs(dx) + Math.abs(dy));
                return true;
            }
            return super.mouseDragged(e, dx, dy);
        }

        @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) {
            if (panelAnim > 0.5f && mx >= panelX() && my > HEADER && my < height - FOOT) {
                tPanelScroll -= (float) sy * 26f;
                return true;
            }
            overview = false;
            float z = Draw.clamp(tZoom * (sy > 0 ? 1.15f : 1f / 1.15f), MIN_ZOOM, 2.5f);
            float wx = (float) (mx - tPanX) / tZoom, wy = (float) (my - tPanY) / tZoom;
            tPanX = (float) mx - wx * z;
            tPanY = (float) my - wy * z;
            tZoom = z;
            return true;
        }

        @Override public boolean charTyped(CharacterEvent e) {
            if (skipChar) { skipChar = false; return true; } // la lettre F qui vient d'ouvrir la recherche
            if (searchFocused && searchQuery.length() < 24) {
                String ch = e.codepointAsString();
                if (!ch.isEmpty()) {
                    char c = ch.charAt(0);
                    if (c >= 32 && c != 127) {
                        searchQuery += c;
                        searchSel = 0;
                        return true;
                    }
                }
            }
            return super.charTyped(e);
        }

        @Override public boolean keyPressed(KeyEvent e) {
            int k = e.key();
            if (closing) return true;
            if (searchFocused) {
                if (k == InputConstants.KEY_ESCAPE) { searchFocused = false; searchQuery = ""; return true; }
                if (k == InputConstants.KEY_RETURN) {
                    List<TechNode> res = searchResults();
                    if (!res.isEmpty()) pickResult(res.get(Math.max(0, Math.min(searchSel, res.size() - 1))));
                    return true;
                }
                if (k == InputConstants.KEY_DOWN) { searchSel++; return true; }
                if (k == InputConstants.KEY_UP) { searchSel = Math.max(0, searchSel - 1); return true; }
                if (k == InputConstants.KEY_BACKSPACE && !searchQuery.isEmpty()) searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                return true; // on ecrit : les raccourcis (R, N, E...) ne doivent pas partir
            }
            if (k == InputConstants.KEY_ESCAPE && selected != null) { selectNode(null); return true; }
            if (UraniumKeys.T_CENTER.hit(e)) { resetView(); return true; }
            if (UraniumKeys.T_LINKS.hit(e)) { replayBuild(); return true; }
            if (UraniumKeys.T_NEXT.hit(e)) { guideNext(); return true; }
            if (UraniumKeys.T_ALMANAC.hit(e)) { openAlmanac(null); return true; }
            if (UraniumKeys.closes(e) || TechTreeClient.KEY.hit(e)) { onClose(); return true; }
            if (UraniumKeys.T_SEARCH.hit(e)) { searchFocused = true; searchQuery = ""; skipChar = true; return true; }
            if (UraniumKeys.T_OVER.hit(e)) { toggleOverview(); return true; }
            if (UraniumKeys.T_BACK.hit(e) && selected != null) { back(); return true; }
            if (UraniumKeys.T_RECIPE.hit(e) && shown != null && isRevealed(shown)) { openCraft(shown.itemId()); return true; }
            if (UraniumKeys.T_LEFT.hit(e)) { stepPage(-1); return true; }
            if (UraniumKeys.T_RIGHT.hit(e)) { stepPage(1); return true; }
            if (UraniumKeys.T_FILTER.hit(e)) { cycleFilter(); return true; }
            if (UraniumKeys.T_ALL.hit(e)) { filter = null; frameFilter(); return true; }
            int d = UraniumKeys.digit(e);
            if (d > 0) {
                if (d <= cats.size()) { filter = cats.get(d - 1); frameFilter(); }
                return true;
            }
            if (UraniumKeys.BUILD.hit(e) && shown != null && isRevealed(shown) && hasPlan(shown)) { openPlan(this, shown); return true; }
            // guide anime pour les machines, sinon la fiche de fabrication
            if (UraniumKeys.T_GUIDE.hit(e) && shown != null && isRevealed(shown)) {
                if (PonderScreen.hasPonder(shown)) openPonder(shown); else openCraft(shown.itemId());
                return true;
            }
            return super.keyPressed(e);
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
            long now = System.nanoTime();
            float dt = lastNano == 0L ? 0f : Math.min(0.1f, (now - lastNano) / 1.0e9f);
            lastNano = now;
            time += dt;
            lastMx = mx;
            lastMy = my;
            hits.clear();
            hoverIng = nextHover;
            nextHover = null;
            if (closing) {
                closeT += dt;
                if (closeT >= CLOSE_DUR) { Minecraft.getInstance().setScreen(parent); return; }
            }
            step(dt, mx, my);
            float open = openAmount();
            uiOpen = open;
            float slide = 1f - open;

            drawBackground(g, open);
            // Arbre : leger zoom depuis le centre a l'ouverture / vers le centre a la fermeture.
            float sc = 0.93f + 0.07f * open;
            float ccx = width / 2f, ccy = (HEADER + height - FOOT) / 2f;
            g.pose().pushMatrix();
            g.pose().translate(ccx, ccy);
            g.pose().scale(sc, sc);
            g.pose().translate(-ccx, -ccy);
            Draw.push(g, panX, panY, zoom);
            drawSections(g);
            drawLinks(g);
            drawNodes(g);
            drawFx(g);
            Draw.pop(g);
            g.pose().popMatrix();
            if (flashA > 0.01f) {
                Draw.rect(g, 0, HEADER, width, height - FOOT, Draw.alpha(flashCol, flashA * 0.14f));
            }
            g.pose().pushMatrix();
            g.pose().translate(0f, -slide * (HEADER + 6f));
            drawHeader(g, open, mx, my);
            g.pose().popMatrix();
            g.pose().pushMatrix();
            g.pose().translate(-slide * 40f, 0f);
            drawGuide(g, open, mx, my);
            g.pose().popMatrix();
            g.pose().pushMatrix();
            g.pose().translate(slide * 40f, slide * 30f);
            drawMinimap(g, open, mx, my);
            drawPageBar(g, open, mx, my);
            g.pose().popMatrix();
            g.pose().pushMatrix();
            g.pose().translate(slide * 60f, 0f);
            drawPanel(g, mx, my);
            g.pose().popMatrix();
            g.pose().pushMatrix();
            g.pose().translate(0f, slide * (FOOT + 6f));
            drawFooter(g, open);
            g.pose().popMatrix();
            drawToasts(g, open);

            if (statusBannerTimer > 0f && !statusBanner.isEmpty()) {
                int bw = font.width(statusBanner) + 18;
                int bx = (width - (selected != null ? panelW() : 0) - bw) / 2;
                int by = HEADER + 8;
                Draw.round(g, bx, by, bx + bw, by + 16, Draw.alpha(GOLD, Math.min(1f, statusBannerTimer)));
                Draw.rect(g, bx + 1, by + 1, bx + bw - 1, by + 15, Draw.alpha(0xFF14191F, Math.min(0.96f, statusBannerTimer)));
                Draw.text(g, font, statusBanner, bx + 9, by + 4, Draw.alpha(GOLD, Math.min(1f, statusBannerTimer)), true);
            }

            drawCelebration(g, open);
            drawSearch(g, open, mx, my);

            List<Component> tip = null;
            for (int i = hits.size() - 1; i >= 0; i--) {
                Hit h = hits.get(i);
                if (h.tip() != null && h.has(mx, my)) { tip = h.tip(); break; }
            }
            if (searchFocused && !searchQuery.isBlank()) return; // la liste de resultats reste lisible
            if (tip != null) Draw.tooltip(g, font, tip, mx, my);
            else if (hovered != null && hovered != selected) {
                if (isFog(hovered)) {
                    Draw.tooltip(g, font, List.of(
                            Component.literal("Not discovered yet"),
                            Component.literal("§8" + hovered.system().label() + " tier · " + hovered.cat().label()),
                            Component.literal("§7Get the item before it (the line leading here) to reveal it."),
                            Component.literal(UraniumKeys.text("§ePress {next} for the next step"))), mx, my);
                } else {
                    Draw.tooltip(g, font, tip(hovered), mx, my);
                }
            }
        }

        // Decor, cadres et icones de page : tools/atelier/arbre_decors.js
        private static final Identifier ICONS = Identifier.fromNamespaceAndPath(TechTree.MODID, "textures/gui/tree/icons.png");
        private static final Map<String, String> PLACES = Map.of("metals", "The forge", "thorium", "The storm hall", "uranium", "The reactor pool", "plastics", "The refinery", "radium", "The clockwork", "polonium", "The crystal salon", "plutonium", "Ground zero");
        private final Map<String, Identifier> decors = new HashMap<>();

        private Identifier decor(String name) { return decors.computeIfAbsent(name, k -> Identifier.fromNamespaceAndPath(TechTree.MODID, "textures/gui/tree/" + k + ".png")); }

        private static String key(TechSystem s) { return s == null ? "all" : s.id(); }

        static String place(TechSystem s) { return s == null ? "The full map" : PLACES.getOrDefault(s.id(), s.label()); }

        private void pageIcon(GuiGraphicsExtractor g, TechSystem s, int x, int y, int tint) {
            g.blit(RenderPipelines.GUI_TEXTURED, ICONS, x, y, 16f * (s == null ? 0 : TechTree.SYSTEMS.indexOf(s) + 1), 0f, 16, 16, 16, 16, 128, 16, tint);
        }

        /** Cadre de la case, dans la matiere de sa page : plaque (objet), coins coupes (machine), pointes (boss). */
        private void frame(GuiGraphicsExtractor g, TechNode n, boolean obtained, int x, int y, int tint) {
            int k = n.kill() != null ? 2 : n.cat() == TechTree.MACHINE ? 1 : 0;
            g.blit(RenderPipelines.GUI_TEXTURED, decor(n.system().id() + "_frames"), x, y, 26f * k, obtained ? 26f : 0f, BOX, BOX, 26, 26, 78, 52, tint);
        }

        // Petite coche verte (decouvert) en bas a droite du cadre.
        private static void check(GuiGraphicsExtractor g, int x, int y, int col) {
            Draw.rect(g, x - 1, y - 1, x + 8, y + 7, 0xFF0B0E11);
            Draw.rect(g, x, y + 3, x + 2, y + 5, col);
            Draw.rect(g, x + 2, y + 4, x + 3, y + 6, col);
            Draw.rect(g, x + 3, y + 3, x + 5, y + 5, col);
            Draw.rect(g, x + 5, y + 1, x + 7, y + 3, col);
        }

        /** Decor d'une page, cadre pour couvrir la place entre l'en-tete et le pied, puis ce qui y bouge (braises, eclairs, bulles...). */
        private void scene(GuiGraphicsExtractor g, TechSystem s, float a) {
            if (a <= 0.01f) return;
            int top = HEADER, h = height - FOOT - HEADER;
            float k = Math.max(width / 480f, h / 218f);
            int w1 = (int) Math.ceil(480 * k), h1 = (int) Math.ceil(218 * k), x0 = (width - w1) / 2, y0 = top + (h - h1) / 2;
            g.enableScissor(0, top, width, height - FOOT);
            g.blit(RenderPipelines.GUI_TEXTURED, decor(key(s)), x0, y0, 0f, 0f, w1, h1, 480, 218, 480, 218, Draw.alpha(0xFFFFFFFF, a));
            alive(g, key(s), x0, y0, k, a);
            g.disableScissor();
        }

        private static float noise(int i, int s) { int h = i * 374761393 + s * 668265263; h = (h ^ h >>> 13) * 1274126177; return ((h ^ h >>> 16) & 0xFFFF) / 65535f; }

        private void alive(GuiGraphicsExtractor g, String page, int x0, int y0, float k, float a) {
            float t = time;
            switch (page) {
                case "metals" -> { specks(g, x0, y0, k, a, 26, 20, 200, 60, 190, -34f, 0xFFFFA040, 0xFFFF5A1E); specks(g, x0, y0, k, a, 8, 366, 120, 44, 60, -22f, 0xFFFFC060, 0xFFFF7A1E); }
                case "thorium" -> {
                    float c = t % 5.2f, f = c < 0.09f ? 1f : c < 0.16f ? 0.15f : c < 0.26f ? 0.75f : c < 0.7f ? (0.7f - c) * 1.2f : 0f;
                    if (f > 0f) Draw.rect(g, 0, HEADER, width, height - FOOT, Draw.alpha(0xFFBFE4FF, f * 0.20f * a));
                    for (int i = 0; i < 4; i++) { // arcs qui dansent sur les boules des bobines
                        int s = (int) (t * 11f) + i * 31;
                        if (noise(s, 5) < 0.45f) continue;
                        float x = x0 + new int[] { 50, 430, 112, 366 }[i] * k, y = y0 + new int[] { 66, 54, 126, 122 }[i] * k, an = noise(s, 6) * 6.283f;
                        for (int j = 0; j < 4; j++) {
                            float x1 = x + (float) Math.cos(an) * 9f * k, y1 = y + (float) Math.sin(an) * 7f * k;
                            Draw.thickLine(g, x, y, x1, y1, Math.max(1f, k), Draw.alpha(0xFFCDEBFF, a * (0.9f - j * 0.2f)));
                            x = x1; y = y1; an += (noise(s + j, 7) - 0.5f) * 2.4f;
                        }
                    }
                }
                case "uranium" -> { specks(g, x0, y0, k, a, 34, 150, 210, 190, 110, -13f, 0xFFD8FF8A, 0xFF7BE83A); Draw.vgrad(g, 0, height - FOOT - Math.round(70 * k), width, height - FOOT, Draw.alpha(0xFF7BE83A, 0f), Draw.alpha(0xFF7BE83A, (0.07f + 0.05f * (float) Math.sin(t * 1.4f)) * a), 0); }
                case "plastics" -> { specks(g, x0, y0, k, a, 14, 224, 54, 14, 60, -20f, 0xFFFFD080, 0xFFFF8A2A); float f = 0.5f + 0.5f * (float) Math.sin(t * 9f) * (float) Math.sin(t * 5.3f); int fx = x0 + Math.round(230 * k), fy = y0 + Math.round(52 * k); for (int i = 3; i > 0; i--) Draw.round(g, Math.round(fx - i * 9 * k), Math.round(fy - i * 9 * k), Math.round(fx + i * 9 * k), Math.round(fy + i * 9 * k), Draw.alpha(0xFFFFA040, 0.05f * (0.5f + f) * a)); }
                case "radium" -> { // la grande horloge donne l'heure du monde, sa trotteuse avance par crans
                    var lv = Minecraft.getInstance().level;
                    float day = lv == null ? 0f : (lv.getGameTime() % 24000L) / 1000f + 6f, sec = (float) Math.floor(t) + Draw.easeOutBack(Draw.clamp((t % 1f) * 4f));
                    float cx = x0 + 240 * k, cy = y0 + 109 * k;
                    hand(g, cx, cy, day / 12f, 40 * k, 4 * k, Draw.alpha(0xFFD0A040, 0.75f * a));
                    hand(g, cx, cy, day % 1f, 62 * k, 3 * k, Draw.alpha(0xFFD0A040, 0.75f * a));
                    hand(g, cx, cy, sec / 60f, 72 * k, k, Draw.alpha(0xFF7DFFCC, 0.9f * a));
                    Draw.rect(g, Math.round(cx - 3 * k), Math.round(cy - 3 * k), Math.round(cx + 3 * k), Math.round(cy + 3 * k), Draw.alpha(0xFF7DFFCC, a));
                }
                case "polonium" -> { for (int i = 0; i < 30; i++) { float q = (t * 0.35f + noise(i, 1)) % 1f, b = (float) Math.sin(q * Math.PI); int x = x0 + Math.round(noise(i + (int) (t * 0.35f + noise(i, 1)) * 57, 2) * 480 * k), y = y0 + Math.round((30 + noise(i + (int) (t * 0.35f + noise(i, 1)) * 57, 3) * 170) * k), s = Math.max(1, Math.round(k)); int c = Draw.alpha(i % 3 == 0 ? 0xFFFFE0A0 : 0xFFE4C8FF, 0.75f * b * a); Draw.rect(g, x - s, y, x + 2 * s, y + s, c); Draw.rect(g, x, y - s, x + s, y + 2 * s, c); } }
                case "plutonium" -> { specks(g, x0, y0, k, a, 30, 0, 210, 480, 210, -20f, 0xFFFFB060, 0xFFFF4A1E); specks(g, x0, y0, k, a, 30, 0, 0, 480, 200, 11f, 0xFF8A7A74, 0xFF5A4A46); }
                default -> { float q = (t * 0.12f) % 1f; int x = x0 + Math.round(480 * k * q); Draw.rect(g, x, HEADER, x + 1, height - FOOT, Draw.alpha(0xFF8FC4EA, 0.35f * a)); Draw.rect(g, x - 24, HEADER, x, height - FOOT, Draw.alpha(0xFF8FC4EA, 0.05f * a)); }
            }
        }

        /** Points qui montent ou descendent depuis une bande de depart, en se balancant (unites du decor). */
        private void specks(GuiGraphicsExtractor g, int x0, int y0, float k, float a, int n, int x, int y, int w, int travel, float speed, int hot, int cold) {
            for (int i = 0; i < n; i++) {
                float life = travel / Math.abs(speed) * (0.7f + 0.6f * noise(i, 11)), u = time / life + noise(i, 12), q = u % 1f;
                int turn = i + (int) u * 131;
                float px = x + noise(turn, 13) * w + (float) Math.sin(time * 1.7f + i) * 6f * q, py = y + Math.signum(speed) * travel * q;
                int s = Math.max(1, Math.round(k * (noise(i, 14) > 0.7f ? 2f : 1f))), sx = x0 + Math.round(px * k), sy = y0 + Math.round(py * k);
                Draw.rect(g, sx, sy, sx + s, sy + s, Draw.alpha(Draw.mix(hot, cold, q), a * 0.85f * Math.min(1f, Math.min(q * 8f, (1f - q) * 2.4f))));
            }
        }

        private static void hand(GuiGraphicsExtractor g, float cx, float cy, float turn, float len, float th, int c) {
            double an = turn * Math.PI * 2 - Math.PI / 2;
            Draw.thickLine(g, cx - (float) Math.cos(an) * len * 0.18f, cy - (float) Math.sin(an) * len * 0.18f, cx + (float) Math.cos(an) * len, cy + (float) Math.sin(an) * len, Math.max(1f, th), c);
        }

        private void drawBackground(GuiGraphicsExtractor g, float open) {
            int amb = ambientCol();
            int top = Draw.alpha(Draw.mix(BG_TOP, amb, 0.035f), 0.98f * open);
            int bottom = Draw.alpha(BG_BOT, 0.98f * open);
            g.fillGradient(0, 0, width, height, top, bottom);

            if (pageFade < 1f) scene(g, lastPage, open);
            scene(g, activeSystem, open * Draw.easeOut(pageFade));
            Draw.rect(g, 0, HEADER, width, height - FOOT, Draw.alpha(0xFF06080A, 0.26f * open));

            // Leger lavis de la couleur du secteur + ombres haute/basse.
            Draw.vgrad(g, 0, HEADER, width, HEADER + 72, Draw.alpha(amb, 0.055f * open), Draw.alpha(amb, 0f), 0);
            Draw.vgrad(g, 0, HEADER, width, HEADER + 22, Draw.alpha(0xFF000000, 0.24f * open), Draw.alpha(0xFF000000, 0f), 0);
            Draw.vgrad(g, 0, height - FOOT - 24, width, height - FOOT, Draw.alpha(0xFF000000, 0f), Draw.alpha(0xFF000000, 0.26f * open), 0);

            if (lockedHover > 0.01f) {
                int warn = Draw.alpha(RED, 0.55f * lockedHover * open);
                Draw.rect(g, 0, HEADER, 2, height - FOOT, warn);
                Draw.rect(g, width - 2, HEADER, width, height - FOOT, warn);
            }
        }

        private void drawMinimap(GuiGraphicsExtractor g, float open, int mx, int my) {
            int right = width - (selected != null ? panelW() : 0) - 10;
            int x1 = right, x0 = x1 - MAP_W, y1 = height - FOOT - 26, y0 = y1 - MAP_H;
            if (x0 < 8 || y0 < HEADER + 42 || right < 240) return;
            if (selected != null && width - panelW() < 360) return;
            if (height - FOOT - HEADER < 230) return;
            mapX0 = x0; mapY0 = y0; mapX1 = x1; mapY1 = y1;
            mapHover = mx >= x0 && mx < x1 && my >= y0 && my < y1;
            int amb = ambientCol();
            Draw.round(g, x0 - 1, y0 - 1, x1 + 1, y1 + 1, Draw.alpha(mapHover ? amb : 0xFF2B343E, open));
            Draw.round(g, x0, y0, x1, y1, Draw.alpha(0xFF0A0E12, 0.96f * open));
            Draw.rect(g, x0 + 2, y0 + 2, x1 - 2, y0 + 13, Draw.alpha(0xFF111820, open));
            Draw.text(g, font, "Map", x0 + 5, y0 + 3, Draw.alpha(TXT3, open), true);
            hits.add(new Hit(x0, y0, x1, y1, () -> jumpFromMap(lastMx, lastMy),
                    List.of(Component.literal("Tactical map"), Component.literal("§8Click to jump there. NEXT finds your next step."))));

            String next = "NEXT";
            int nw = font.width(next) + 10, nx = x1 - nw - 3, ny = y0 + 2;
            boolean nhv = mx >= nx && mx < nx + nw && my >= ny && my < ny + 12;
            Draw.round(g, nx, ny, nx + nw, ny + 12, Draw.alpha(nhv ? GOLD : 0xFF4A3D1B, open));
            Draw.rect(g, nx + 1, ny + 1, nx + nw - 1, ny + 11, Draw.alpha(nhv ? 0xFF2A2412 : 0xFF16130A, open));
            Draw.text(g, font, next, nx + (nw - font.width(next)) / 2, ny + 2, Draw.alpha(nhv ? 0xFFFFFFFF : GOLD, open), false);
            hits.add(new Hit(nx, ny, nx + nw, ny + 12, this::guideNext,
                    List.of(Component.literal("Guide me"), Component.literal(UraniumKeys.tip("§8Focus the next reachable technology", UraniumKeys.T_NEXT)))));

            int ax0 = x0 + 5, ax1 = x1 - 5, ay0 = y0 + 16, ay1 = y1 - 5;
            mapAX0 = ax0; mapAY0 = ay0;
            mapSX = (ax1 - ax0) / (float) Math.max(1, maxCol - minCol);
            mapSY = (ay1 - ay0) / (float) Math.max(1, maxRow - minRow);

            // Points seuls : lisible et tres peu couteux.
            for (TechNode n : TechTree.BY_ID.values()) {
                if (!isVisible(n)) continue;
                int px = ax0 + Math.round((gc(n) - minCol) * mapSX);
                int py = ay0 + Math.round((gr(n) - minRow) * mapSY);
                int c = unlocked(n) ? n.color() : available(n) ? GOLD : 0xFF33404A;
                int s = n == selected || n == beacon ? 3 : 2;
                Draw.rect(g, px, py, px + s, py + s, Draw.alpha(c, 0.90f * open));
                if (n == beacon && beaconT > 0f) {
                    int r = 3 + Math.round(2f * (0.5f + 0.5f * (float) Math.sin(time * 6f)));
                    Draw.frame1(g, px - r, py - r, px + s + r, py + s + r, Draw.alpha(GOLD, 0.9f * open));
                }
            }

            float wx0 = (-panX) / zoom / CW, wy0 = (-panY) / zoom / RH;
            float wx1 = (width - (selected != null ? panelW() : 0) - panX) / zoom / CW;
            float wy1 = (height - FOOT - panY) / zoom / RH;
            int vx0 = Draw.clampInt(Math.round(ax0 + (wx0 - minCol) * mapSX), ax0, ax1 - 2);
            int vy0 = Draw.clampInt(Math.round(ay0 + (wy0 - minRow) * mapSY), ay0, ay1 - 2);
            int vx1 = Draw.clampInt(Math.round(ax0 + (wx1 - minCol) * mapSX), Math.min(ax1, vx0 + 4), ax1);
            int vy1 = Draw.clampInt(Math.round(ay0 + (wy1 - minRow) * mapSY), Math.min(ay1, vy0 + 4), ay1);
            Draw.frame(g, vx0, vy0, vx1, vy1, 1, Draw.alpha(0xFFFFFFFF, 0.55f * open));
        }

        private void jumpFromMap(int mx, int my) {
            if (mx < mapAX0 || my < mapAY0 || mx > mapX1 - 5 || my > mapY1 - 5) return;
            float col = minCol + (mx - mapAX0) / Math.max(0.001f, mapSX);
            float row = minRow + (my - mapAY0) / Math.max(0.001f, mapSY);
            float wx = (col + 0.5f) * CW, wy = (row + 0.5f) * RH;
            tZoom = Draw.clamp(Math.max(tZoom, 0.78f), MIN_ZOOM, 2.5f);
            float freeW = width - (selected != null ? panelW() : 0);
            tPanX = freeW / 2f - wx * tZoom;
            tPanY = (HEADER + height - FOOT) / 2f - wy * tZoom;
            sfx(SoundEvents.UI_BUTTON_CLICK.value(), 1.2f, 0.3f);
        }

        private void drawToasts(GuiGraphicsExtractor g, float open) {
            if (toasts.isEmpty()) return;
            int freeW = width - (selected != null ? panelW() : 0);
            int n = Math.min(3, toasts.size());
            for (int i = 0; i < n; i++) {
                Toast t = toasts.get(i);
                float in = Draw.clamp((3.4f - t.life) / 0.25f);
                float out = Draw.clamp(t.life / 0.45f);
                float a = Math.min(in, out) * open;
                if (a <= 0.01f) continue;
                TechNode node = t.node;
                int bw = Math.min(freeW - 24, Math.max(148, font.width(node.title()) + 62));
                int bx = (freeW - bw) / 2 + Math.round((1f - in) * 22f);
                int by = HEADER + 30 + i * 22;
                Draw.round(g, bx - 1, by - 1, bx + bw + 1, by + 21, Draw.alpha(node.color(), a));
                Draw.round(g, bx, by, bx + bw, by + 20, Draw.alpha(0xFF0D1216, 0.97f * a));
                Draw.rect(g, bx + 1, by + 1, bx + 3, by + 19, Draw.alpha(node.color(), a));
                Draw.round(g, bx + 4, by + 2, bx + 22, by + 20, Draw.alpha(0xFF252E37, a));
                Draw.rect(g, bx + 5, by + 3, bx + 21, by + 19, Draw.alpha(SLOT, a));
                Draw.item(g, stack(node), bx + 5, by + 3);
                Draw.text(g, font, "New discovery", bx + 26, by + 2, Draw.alpha(node.color(), a), true);
                Draw.text(g, font, font.plainSubstrByWidth(node.title(), bw - 34), bx + 26, by + 11, Draw.alpha(TXT, a), false);
                Draw.rect(g, bx, by + 19, bx + Math.round(bw * Draw.clamp(t.life / 3.4f)), by + 20, Draw.alpha(node.color(), 0.8f * a));
            }
        }

        private void drawCelebration(GuiGraphicsExtractor g, float open) {
            if (celebrateT <= 0f) return;
            float elapsed = celebrateMax - celebrateT;
            float a = Math.min(Draw.clamp(elapsed / 0.25f), Draw.clamp(celebrateT / 0.7f)) * open;
            int freeW = width - (selected != null ? panelW() : 0);
            int cx = freeW / 2, cy = (HEADER + height - FOOT) / 2;
            Draw.rect(g, 0, cy - 26, freeW, cy + 26, Draw.alpha(0xFF070A0C, 0.86f * a));
            Draw.rect(g, 0, cy - 27, freeW, cy - 25, Draw.alpha(celebrateCol, 0.9f * a));
            Draw.rect(g, 0, cy + 25, freeW, cy + 27, Draw.alpha(celebrateCol, 0.9f * a));
            Draw.pushAt(g, cx, cy - 6, 1.5f);
            Draw.text(g, font, celebrateTitle, cx - font.width(celebrateTitle) / 2, cy - 16,
                    Draw.alpha(0xFFFFFFFF, a), true);
            Draw.pop(g);
            Draw.text(g, font, celebrateSub, cx - font.width(celebrateSub) / 2, cy + 8,
                    Draw.alpha(celebrateCol, a), false);
        }

        private void drawLinks(GuiGraphicsExtractor g) {
            float[] pos = new float[2];
            for (TechNode n : TechTree.BY_ID.values()) {
                if (!isVisible(n)) continue;
                float ap = appear(n);
                if (ap <= 0f) continue;
                boolean nav = available(n), fogN = isFog(n);
                int farTotal = 0, farIdx = 0;
                for (String pid : n.parents()) {
                    TechNode q = TechTree.BY_ID.get(pid);
                    if (q != null && isSeen(q) && farLink(q, n)) farTotal++;
                }
                for (String pid : n.parents()) {
                    TechNode p = TechTree.BY_ID.get(pid);
                    if (p == null || !isSeen(p) || n.id().startsWith("fa_") && !n.id().equals(selected == null ? null : selected.id())) continue; // armes a feu : pas de fils, sauf vers le noeud choisi
                    // Lien long venant d'un autre systeme (2026-12-17) : il traversait tout l'arbre et frolait les autres lignes.
                    // On dessine seulement un court talon avec l'icone du parent ; la ligne complete revient quand le chemin est selectionne.
                    if (farLink(p, n) && !(activeSystem == null && selected != null && path.contains(n.id()) && path.contains(pid))) {
                        drawStub(g, p, n, farIdx++, farTotal, ap * (1f - 0.45f * anim(n).dim), isFog(n) || isFog(p), unlocked(n) && unlocked(p));
                        continue;
                    }
                    Route r = new Route(nx(p) + BOX, ny(p) + BOX / 2, nx(n), ny(n) + BOX / 2);
                    if (!onScreen(Math.min(r.ax, r.bx) - 8, Math.min(r.ay, r.by) - 8,
                            Math.abs(r.bx - r.ax) + 16, Math.abs(r.by - r.ay) + 16)) continue;
                    boolean onPath = selected != null && path.contains(n.id()) && path.contains(pid);
                    boolean hot = onPath || nav;
                    boolean fog = fogN || isFog(p);
                    float al = ap * (1f - 0.45f * Math.max(anim(n).dim, anim(p).dim));
                    // Couleur = etat du lien : fait (clair), mene a la prochaine etape (or), encore cache (sombre).
                    boolean doneLink = unlocked(n) && unlocked(p);
                    int col;
                    if (fog) col = 0xFF2E3338;
                    else if (onPath) col = 0xFFFFFFFF;
                    else if (hot) col = GOLD;
                    else if (doneLink) col = 0xFFB9C1C8;
                    else col = 0xFF4A525A;
                    // Epaisseur en unites de l'arbre : grossit quand on dezoome pour rester d'au moins 1 pixel (2026-12-17 :
                    // a 0.35x une ligne de 1 tombait sous le pixel et des morceaux disparaissaient).
                    int th = lw(onPath || hot ? 2 : 1);
                    int c2 = Draw.alpha(col, al * (fog ? 0.55f : 0.95f));
                    route(g, r, th + lw(1), Draw.alpha(0xFF000000, al * 0.45f));
                    route(g, r, th, c2);
                    // Fleche a l'arrivee : on lit l'arbre dans le sens des fleches.
                    if (!fog) arrowHead(g, r.bx, r.by, c2, lw(1));
                }
            }
        }

        // Lien "lointain" : parent dans un autre systeme et a plus de 2 colonnes, en arriere, ou a plus de 4 rangees.
        private boolean farLink(TechNode p, TechNode n) {
            if (activeSystem != null) return p.system() != n.system() || layout().of.get(p.id()) != layout().of.get(n.id());
            return p.system() != n.system() && (n.col() - p.col() > 2 || n.col() <= p.col() || Math.abs(n.row() - p.row()) > 4);
        }

        private void drawStub(GuiGraphicsExtractor g, TechNode p, TechNode n, int idx, int total, float al, boolean fog, boolean done) {
            if (al <= 0.02f || !onScreen(nx(n) - 40, ny(n) - 10, 44, BOX + 20)) return;
            int bx = nx(n), step = 13;
            int by = ny(n) + BOX / 2 + Math.round((idx - (total - 1) / 2f) * step);
            int col = fog ? 0xFF2E3338 : done ? 0xFFB9C1C8 : 0xFF6B7580;
            int c = Draw.alpha(col, al * 0.95f), t = lw(1);
            Draw.rect(g, bx - 20, by - t, bx, by + t, Draw.alpha(0xFF000000, al * 0.45f));
            Draw.rect(g, bx - 20, by, bx, by + t, c);
            if (!fog) arrowHead(g, bx, by, c, t);
            int cx = bx - 27;
            Draw.rect(g, cx - 7, by - 7, cx + 7, by + 7, Draw.alpha(0xFF101214, al * 0.85f));
            Draw.rect(g, cx - 7, by - 7, cx + 7, by - 7 + t, c);
            Draw.rect(g, cx - 7, by + 7 - t, cx + 7, by + 7, c);
            Draw.rect(g, cx - 7, by - 7, cx - 7 + t, by + 7, c);
            Draw.rect(g, cx + 7 - t, by - 7, cx + 7, by + 7, c);
            if (!fog) {
                Draw.push(g, cx - 5, by - 5, 0.625f);
                Draw.item(g, stack(p), 0, 0);
                Draw.pop(g);
            }
        }

        // Epaisseur d'un trait (unites de l'arbre) pour qu'il fasse au moins un pixel d'interface au zoom actuel.
        private int lw(int th) {
            return Math.max(th, (int) Math.ceil(th / Math.max(0.05f, zoom)));
        }

        // Fleche : k = facteur d'agrandissement (1 au zoom normal), pour garder sa taille a l'ecran quand on dezoome.
        private static void arrowHead(GuiGraphicsExtractor g, int bx, int by, int c, int k) {
            k = Math.max(1, Math.min(k, 3));
            for (int i = 0; i < 4; i++) Draw.rect(g, bx - (5 - i) * k, by - (3 - i) * k, bx - (4 - i) * k, by + (4 - i) * k, c);
        }

        private static void route(GuiGraphicsExtractor g, Route r, int th, int c) {
            int h0 = th / 2, h1 = th - h0;
            if (!r.diag) {
                int xl = r.mid - h0, xr = r.mid + h1;
                Draw.rect(g, Math.min(r.ax, xl), r.ay - h0, Math.max(r.ax, xl), r.ay + h1, c);
                Draw.rect(g, xl, Math.min(r.ay, r.by) - h0, xr, Math.max(r.ay, r.by) + h1, c);
                Draw.rect(g, Math.min(xr, r.bx), r.by - h0, Math.max(xr, r.bx), r.by + h1, c);
                return;
            }
            // Route en Z : trois quads, dont un seul incline.
            float xb = r.ax + r.h1, xc = r.ax + r.h1 + r.l2;
            Draw.rect(g, r.ax, r.ay - h0, Math.round(xb) + 1, r.ay + h1, c);
            Draw.thickLine(g, xb, r.ay, xc, r.by, th, c);
            Draw.rect(g, Math.round(xc) - 1, r.by - h0, r.bx, r.by + h1, c);
        }

        private void drawNodes(GuiGraphicsExtractor g) {
            for (TechNode n : TechTree.BY_ID.values()) {
                if (!isVisible(n)) continue;
                if (n == hovered || n == selected) continue;
                float ap = appear(n);
                if (ap > 0f && ap < 1f) {
                    // "Pop" a l'apparition : le noeud grossit avec un leger depassement puis se pose.
                    Draw.pushAt(g, nx(n) + BOX / 2f, ny(n) + BOX / 2f, 0.55f + 0.45f * Draw.easeOutBack(ap));
                    drawNode(g, n);
                    Draw.pop(g);
                } else drawNode(g, n);
            }
            if (selected != null && selected != hovered && isVisible(selected)) drawNode(g, selected);
            if (hovered != null && isVisible(hovered)) drawNode(g, hovered);
        }

        private boolean onScreen(int wx, int wy, int w, int h) {
            float x0 = panX + wx * zoom, y0 = panY + wy * zoom, x1 = x0 + w * zoom, y1 = y0 + h * zoom;
            return x1 > -4f && x0 < width + 4f && y1 > HEADER - 30f && y0 < height + 4f;
        }

        private void drawNode(GuiGraphicsExtractor g, TechNode n) {
            float ap = appear(n);
            if (ap <= 0f || !onScreen(nx(n) - 8, ny(n) - 8, BOX + 16, BOX + 30)) return;
            Anim an = anim(n);
            int x = nx(n), y = ny(n), base = n.color();
            boolean un = unlocked(n), av = available(n), fog = !isRevealed(n);
            boolean lod = zoom < LOD_ZOOM && an.hover < 0.05f && an.sel < 0.05f;
            float al = ap * (1f - 0.55f * an.dim) * uiOpen;
            boolean icons = uiOpen > 0.35f;
            if (al <= 0.02f) return;
            Integer stp = steps.get(n.id());

            if (fog) {
                frame(g, n, false, x, y, Draw.alpha(0xFF3A3A3A, al));
                if (!lod && zoom >= LABEL_ZOOM) {
                    String q = "?";
                    Draw.text(g, font, q, x + BOX / 2 - font.width(q) / 2, y + BOX / 2 - 4,
                            Draw.alpha(0xFF4E5A65, al * 0.85f), false);
                }
                if (stp != null) Draw.text(g, font, String.valueOf(stp), x + 3, y + 3, Draw.alpha(GOLD, al), true);
                if (an.hover > 0.05f) {
                    g.outline(x - 1, y - 1, BOX + 2, BOX + 2, Draw.alpha(0xFF6B7580, an.hover * al));
                }
                return;
            }

            int border = un ? Draw.mix(base, 0xFFFFFFFF, 0.10f + 0.22f * an.hover) : GOLD;
            if (lod) {
                // Vue dezoomee : cadre vanilla + icone agrandie pour rester lisible.
                frame(g, n, un, x, y, Draw.alpha(0xFFFFFFFF, al));
                if (icons) {
                    Draw.push(g, x + 3, y + 3, 1.75f);
                    Draw.item(g, stack(n), 0, 0);
                    Draw.pop(g);
                }
                if (av) g.outline(x - 3, y - 3, BOX + 6, BOX + 6, Draw.alpha(GOLD, 0.8f * al));
                return;
            }

            Draw.rect(g, x + 2, y + 3, x + BOX + 2, y + BOX + 3, Draw.alpha(0xFF000000, 0.30f * al));
            frame(g, n, un, x, y, Draw.alpha(0xFFFFFFFF, al));
            if (icons) {
                Draw.push(g, x + 5, y + 5, 1.5f);
                Draw.item(g, stack(n), 0, 0);
                Draw.pop(g);
            }
            if (un) check(g, x + BOX - 8, y + BOX - 7, Draw.alpha(GREEN, al));
            List<String> family = TechTree.GROUPS.get(n.id());
            if (family != null) {
                String c = "x" + family.size();
                int w = font.width(c);
                Draw.rect(g, x - 4, y + BOX - 7, x + w - 1, y + BOX + 3, Draw.alpha(0xFF101216, 0.92f * al)); // en bas a gauche : BONUS est au-dessus, la coche a droite
                Draw.text(g, font, c, x - 2, y + BOX - 6, Draw.alpha(base, al), false);
            }

            if (av) {
                float pulse = 0.5f + 0.5f * (float) Math.sin(time * 3.2f);
                g.outline(x - 2, y - 2, BOX + 4, BOX + 4, Draw.alpha(GOLD, (0.55f + 0.35f * pulse) * al));
            }
            if (an.hover > 0.05f || an.sel > 0.05f) {
                g.outline(x - 1, y - 1, BOX + 2, BOX + 2,
                        Draw.alpha(0xFFFFFFFF, Math.max(an.hover, an.sel) * 0.75f * al));
            }
            if (n.bonus() || n.kill() != null) {
                boolean gate = n.kill() != null && !n.bonus(); // boss a vaincre pour ouvrir la suite
                String b = gate ? "BOSS GATE" : n.kill() != null ? "BOSS" : "BONUS";
                Draw.text(g, font, b, x + BOX / 2 - font.width(b) / 2, y - 10, Draw.alpha(gate && !un ? 0xFFFF6A5A : GOLD, al), true);
            }
            if (stp != null) Draw.text(g, font, String.valueOf(stp), x + 3, y + 3, Draw.alpha(GOLD, al), true);

            if (zoom >= 0.45f || av || n == hovered || n == selected) {
                int tc = un ? TXT : GOLD;
                int ty = y + BOX + 5;
                for (String ln : labelLines(n.title())) {
                    Draw.text(g, font, ln, x + BOX / 2 - font.width(ln) / 2, ty, Draw.alpha(tc, al), un);
                    ty += 9;
                }
            }
        }

        private final Map<String, List<String>> labelCache = new HashMap<>();

        private List<String> labelLines(String title) {
            return labelCache.computeIfAbsent(title, t -> {
                List<String> w = wrap(t, CW - 6);
                if (w.size() <= 2) return w;
                StringBuilder rest = new StringBuilder(w.get(1));
                for (int i = 2; i < w.size(); i++) rest.append(' ').append(w.get(i));
                return List.of(w.get(0), font.plainSubstrByWidth(rest.toString(), CW - 6));
            });
        }

        private final float[] spot = new float[2];

        private void drawFx(GuiGraphicsExtractor g) {
            // Au deverrouillage : la lumiere court depuis les parents, puis une onde et des eclats. Pas de particules permanentes.
            for (TechNode n : TechTree.BY_ID.values()) {
                Anim a = anims.get(n.id());
                if (a == null) continue;
                float t = time - a.unlock;
                if (t < 0f || t > 1.5f || !isVisible(n)) continue;
                int cx = nx(n) + BOX / 2, cy = ny(n) + BOX / 2;
                if (t < 0.5f) for (String pid : n.parents()) {
                    TechNode p = TechTree.BY_ID.get(pid);
                    if (p == null || !isVisible(p) || !isVisible(n) || farLink(p, n)) continue;
                    Route w = new Route(nx(p) + BOX, ny(p) + BOX / 2, nx(n), ny(n) + BOX / 2);
                    for (int k = 0; k < 6; k++) { // comete : tete claire, queue qui s'efface
                        float q = Draw.easeOut(t / 0.5f) - k * 0.045f;
                        if (q <= 0f) break;
                        w.at(q * w.len, spot);
                        int s = Math.max(1, 4 - k / 2);
                        Draw.rect(g, Math.round(spot[0]) - s, Math.round(spot[1]) - s, Math.round(spot[0]) + s, Math.round(spot[1]) + s, Draw.alpha(k == 0 ? 0xFFFFFFFF : n.color(), 1f - k * 0.16f));
                    }
                    continue;
                }
                float u = Draw.clamp((t - 0.35f) / 0.9f), glow = (1f - u) * 0.5f;
                if (u <= 0f) continue;
                for (int k = 3; k > 0; k--) Draw.round(g, cx - BOX / 2 - k * 4, cy - BOX / 2 - k * 4, cx + BOX / 2 + k * 4, cy + BOX / 2 + k * 4, Draw.alpha(n.color(), glow * 0.22f));
                Draw.ring(g, cx, cy, Math.round(BOX / 2f + 5f + 34f * Draw.easeOut(u)), Draw.alpha(n.color(), (1f - u) * 0.6f));
                for (int k = 0; k < 12; k++) {
                    double an = k * Math.PI / 6 + n.col();
                    float d = BOX * 0.6f + (26f + 12f * (k % 3)) * Draw.easeOut(u);
                    int px = cx + (int) Math.round(Math.cos(an) * d), pz = cy + (int) Math.round(Math.sin(an) * d + 10f * u * u), s = u < 0.5f ? 2 : 1;
                    Draw.rect(g, px - s, pz - s, px + s, pz + s, Draw.alpha(k % 2 == 0 ? 0xFFFFFFFF : n.color(), 1f - u));
                }
            }

            if (beacon != null && beaconT > 0f && isVisible(beacon)) {
                float ba = Draw.clamp(beaconT / 0.6f);
                String tag = unlocked(beacon) ? "" : "NEXT"; // recherche : le noeud est deja encadre
                Draw.text(g, font, tag, nx(beacon) + BOX / 2 - font.width(tag) / 2,
                        ny(beacon) - 24, Draw.alpha(GOLD, ba), true);
            }
        }

        private void drawHeader(GuiGraphicsExtractor g, float open, int mx, int my) {
            int off = Math.round((1f - open) * -18f);
            Draw.vgrad(g, 0, off, width, HEADER + off, Draw.alpha(0xFF070A0C, 0.98f * open), Draw.alpha(0xFF0D1216, 0.97f * open), 4);
            Draw.rect(g, 0, HEADER - 1 + off, width, HEADER + off, Draw.alpha(PANEL_LINE, open));
            Draw.rect(g, 0, HEADER - 2 + off, width, HEADER - 1 + off, Draw.alpha(ambientCol(), 0.55f * open));
            String pageName = place(activeSystem);
            pageIcon(g, activeSystem, 12, 7 + off, Draw.alpha(0xFFFFFFFF, open));
            Draw.text(g, font, pageName, 32, 8 + off, Draw.alpha(TXT, open), true);
            int sector = activeSystem == null ? 0 : TechTree.SYSTEMS.indexOf(activeSystem) + 1;
            String sub;
            if (activeSystem == null) sub = "All tiers, from left to right";
            else { int[] st = systemStat(activeSystem); sub = "Page " + sector + " of " + TechTree.SYSTEMS.size() + ": " + activeSystem.label() + " - " + st[0] + " of " + st[1] + " discovered"; }
            Draw.push(g, 12, 25 + off, snap(0.5f) * 0.75f);
            Draw.text(g, font, sub, 0, 0, Draw.alpha(TXT2, open), false);
            Draw.pop(g);

            int done = doneCount;
            String cnt = done + " / " + TechTree.BY_ID.size();
            int bw = Math.min(92, Math.max(48, width / 6)), bx = width - bw - 14, by = 12 + off;
            int cntX = bx - font.width(cnt) - 8;
            Draw.text(g, font, cnt, cntX, 9 + off, Draw.alpha(TXT2, open), false);
            Draw.round(g, bx - 1, by - 1, bx + bw + 1, by + 8, Draw.alpha(0xFF2B343E, open));
            Draw.rect(g, bx, by, bx + bw, by + 7, Draw.alpha(0xFF0B0E12, open));
            int fw = Math.round(bw * Draw.clamp(shownProgress));
            if (fw > 0) Draw.rect(g, bx, by, bx + fw, by + 7, Draw.alpha(0xFF5DB82E, open));

            int titleEnd = 32 + Math.max(font.width(pageName), 90) + 8;
            int rightEdge = cntX - 8;
            int curX = titleEnd;

            String alLabel = rightEdge - curX > 90 ? "Mobs" : "M";
            int alW = font.width(alLabel) + 10;
            if (curX + alW <= rightEdge) {
                int y = 7 + off;
                boolean hv = mx >= curX && mx < curX + alW && my >= y && my < y + 14;
                Draw.button(g, font, alLabel, curX, y, alW, 14, hv, open);
                hits.add(new Hit(curX, y, curX + alW, y + 14, () -> openAlmanac(null),
                        List.of(Component.literal("Mob almanac"), Component.literal("§8Mobs and their loots (key M)"))));
                curX += alW + 4;
            }

            String stLabel = "Show: " + statusFilter.label;
            int stW = font.width(stLabel) + 10;
            if (curX + stW <= rightEdge) {
                int y = 7 + off;
                boolean hv = mx >= curX && mx < curX + stW && my >= y && my < y + 14;
                Draw.button(g, font, stLabel, curX, y, stW, 14, hv || statusFilter != StatusFilter.ALL, open);
                hits.add(new Hit(curX, y, curX + stW, y + 14, this::cycleStatusFilter,
                        List.of(Component.literal("Status filter: " + statusFilter.name()), Component.literal("§8Click to cycle All / Avail / Done"))));
                curX += stW + 4;
            }

            int srW = Math.min(110, rightEdge - curX);
            if (srW >= 38) {
                int y = 7 + off, x0 = curX, x1 = curX + srW;
                Draw.round(g, x0, y, x1, y + 14, Draw.alpha(searchFocused ? 0xFF6FCF3A : 0xFF2B343E, open));
                Draw.rect(g, x0 + 1, y + 1, x1 - 1, y + 13, Draw.alpha(0xFF0C1014, open));
                String disp = searchQuery.isEmpty() ? "Search..." : font.plainSubstrByWidth(searchQuery, srW - 10);
                int dCol = searchQuery.isEmpty() ? TXT3 : TXT;
                Draw.text(g, font, disp + (searchFocused && (System.currentTimeMillis() / 500L) % 2L == 0L ? "_" : ""),
                        x0 + 5, y + 3, Draw.alpha(dCol, open), false);
                hits.add(new Hit(x0, y, x1, y + 14, () -> searchFocused = true,
                        searchFocused ? null : List.of(Component.literal(UraniumKeys.tip("Search", UraniumKeys.T_SEARCH)), Component.literal("§8Type a name, then Enter or click a result"))));
                searchX = x0;
                searchY = y + 15;
                searchW = Math.max(150, srW);
            }

            int ty = 36 + off, th = 16, tGap = 5, tx = 12;
            int totalTabs = TechTree.SYSTEMS.size() + 1;
            // 0 = tout ecrit ; 1 = compteur seulement sur l'onglet actif ; 2 = icone seule sauf pour l'onglet actif.
            int tabMode = 0;
            for (; tabMode < 2; tabMode++) {
                int sum = 0;
                for (int i = 0; i < totalTabs; i++) sum += tabWidth(i, tabMode, done) + tGap;
                if (sum - tGap <= width - 24) break;
            }
            for (int i = 0; i < totalTabs; i++) {
                TechSystem sys = i == 0 ? null : TechTree.SYSTEMS.get(i - 1);
                boolean sysUnlocked = isSystemUnlocked(sys);
                int[] sst = sys != null ? systemStat(sys) : new int[] { (int) done, TechTree.BY_ID.size() };
                int[] bst = sys != null ? systemBonusStat(sys) : new int[] { 0, 0 };
                boolean bonusOnly = sys != null && sst[1] == 0 && bst[1] > 0;
                boolean bonusDone = bst[1] == 0 || bst[0] >= bst[1];
                boolean sysDone = sys != null && isSystemCompleted(sys) && bonusDone;
                boolean cur = activeSystem == sys;
                String lbl = sys == null ? "Map" : cur || tabMode < 2 ? sys.label() : "";
                String statTxt = !cur && tabMode > 0 ? "" : bonusOnly ? " " + bst[0] + "/" + bst[1] : " " + sst[0] + "/" + sst[1];
                int tw = tabWidth(i, tabMode, done);

                boolean hv = mx >= tx && mx < tx + tw && my >= ty && my < ty + th;
                float on = i < tabAnim.length ? tabAnim[i] : 0f;
                int accent = sys == null ? 0xFFB6F25A : sys.color();
                int border = !sysUnlocked ? 0xFF282F37 : Draw.mix(hv ? 0xFF4A5A68 : 0xFF2B343E, accent, on);
                int fill = !sysUnlocked ? 0xFF0E1216 : Draw.mix(hv ? 0xFF1D262E : 0xFF13181D, Draw.mix(0xFF141B21, accent, 0.24f), on);

                Draw.round(g, tx, ty, tx + tw, ty + th, Draw.alpha(border, open));
                Draw.round(g, tx + 1, ty + 1, tx + tw - 1, ty + th - 1, Draw.alpha(fill, open));
                if (sysUnlocked) Draw.rect(g, tx + 2, ty + 1, tx + tw - 2, ty + 2, Draw.alpha(0xFFFFFFFF, 0.12f * open));
                if (sysUnlocked) {
                    float prog = sys == null
                            ? done / (float) Math.max(1, TechTree.BY_ID.size())
                            : bonusOnly ? bst[0] / (float) Math.max(1, bst[1]) : sst[0] / (float) Math.max(1, sst[1]);
                    int pw = Math.round((tw - 4) * Draw.clamp(prog));
                    if (pw > 0) Draw.rect(g, tx + 2, ty + th - 2, tx + 2 + pw, ty + th, Draw.alpha(accent, 0.72f * open));
                    if (on > 0.01f) Draw.rect(g, tx + 2, ty + th - 2, tx + 2 + Math.round((tw - 4) * on), ty + th, Draw.alpha(0xFFFFFFFF, 0.32f * open));
                    Draw.rect(g, tx + 3, ty + th, tx + tw - 3, ty + th + 1, Draw.alpha(accent, 0.85f * on * open));
                }

                int cx = tx + 5;
                {
                    pageIcon(g, sys, cx - 2, ty, Draw.alpha(sysUnlocked ? 0xFFFFFFFF : 0xFF4A4F55, open));
                    cx += 15;
                }
                int textCol = !sysUnlocked ? TXT3 : Draw.mix(TXT2, TXT, Math.max(on, hv ? 0.7f : 0f));
                Draw.text(g, font, lbl, cx, ty + 4, Draw.alpha(textCol, open), sysUnlocked && on > 0.3f);
                int stCol = sysDone ? GREEN : !sysUnlocked ? TXT3 : TXT2;
                Draw.text(g, font, statTxt, cx + font.width(lbl), ty + 4, Draw.alpha(stCol, open), false);

                if (!sysUnlocked) {
                    Draw.lock(g, tx + tw - 10, ty + 4, Draw.alpha(0xFF8A939D, open));
                } else if (sysDone) {
                    Draw.rect(g, tx + tw - 5, ty + 2, tx + tw - 2, ty + 5, Draw.alpha(GREEN, open));
                    Draw.rect(g, tx + tw - 4, ty + 1, tx + tw - 3, ty + 2, Draw.alpha(GREEN, open));
                }

                List<Component> tabTip = new ArrayList<>();
                if (sys == null) {
                    tabTip.add(Component.literal("All systems"));
                    tabTip.add(Component.literal("§7View revealed nodes across unlocked tiers"));
                } else {
                    tabTip.add(Component.literal("Page " + i + ": " + sys.label()));
                    tabTip.add(Component.literal("§8" + place(sys)));
                    if (sst[1] > 0) tabTip.add(Component.literal("§7Progress: §f" + sst[0] + "/" + sst[1]));
                    if (bst[1] > 0) tabTip.add(Component.literal("§7Bonus: §f" + bst[0] + "/" + bst[1]));
                    if (!sysUnlocked) {
                        TechSystem prev = blockingSystem(sys);
                        int[] pst = prev != null ? systemStat(prev) : new int[] { 0, 0 };
                        tabTip.add(Component.literal("§cLocked §7— finish §f" + (prev != null ? prev.label() : "") + " §7(" + pst[0] + "/" + pst[1] + ") first"));
                    } else if (sysDone) {
                        tabTip.add(Component.literal("§aCompleted!"));
                    } else if (bonusOnly) {
                        tabTip.add(Component.literal("§7Never blocks anything."));
                    } else {
                        tabTip.add(Component.literal("§eActive tier §7— finish all nodes to unlock next"));
                    }
                }
                final TechSystem targetSys = sys;
                hits.add(new Hit(tx, ty, tx + tw, ty + th, () -> selectSystem(targetSys), tabTip));
                tx += tw + tGap;
            }
        }

        private int tabWidth(int i, int mode, int done) {
            TechSystem sys = i == 0 ? null : TechTree.SYSTEMS.get(i - 1);
            boolean cur = activeSystem == sys;
            int[] st = sys != null ? systemStat(sys) : new int[] { done, TechTree.BY_ID.size() };
            String l = sys == null ? "Map" : cur || mode < 2 ? sys.label() : "";
            String t = !cur && mode > 0 ? "" : " " + st[0] + "/" + st[1];
            int lock = isSystemUnlocked(sys) ? 0 : l.isEmpty() ? 6 : 9;
            return font.width(l) + font.width(t) + (l.isEmpty() ? 22 : 25) + lock;
        }

        private int searchX, searchY, searchW, searchSel;

        // Resultats de la recherche : le nom d'abord, puis l'identifiant et le palier.
        private List<TechNode> searchResults() {
            List<TechNode> out = new ArrayList<>();
            if (searchQuery.isBlank()) return out;
            String q = searchQuery.toLowerCase(Locale.ROOT).trim();
            for (int pass = 0; pass < 3; pass++)
                for (TechNode n : TechTree.BY_ID.values()) {
                    if (!isRevealed(n) || out.contains(n) || n.auto()) continue;
                    String t = n.title().toLowerCase(Locale.ROOT);
                    if (pass == 0 ? t.startsWith(q) : pass == 1 ? t.contains(q) : n.itemId().contains(q) || n.system().label().toLowerCase(Locale.ROOT).startsWith(q)) out.add(n);
                }
            return out.size() > 8 ? out.subList(0, 8) : out;
        }

        private void pickResult(TechNode n) {
            searchFocused = false;
            searchQuery = "";
            tZoom = Math.max(tZoom, snap(0.75f));
            focusNode(n);
            beacon = n;
            beaconT = 3f;
        }

        private void drawSearch(GuiGraphicsExtractor g, float open, int mx, int my) {
            if (!searchFocused || searchQuery.isBlank()) return;
            g.nextStratum();
            List<TechNode> res = searchResults();
            int rows = Math.max(1, res.size()), w = Math.min(searchW, width - searchX - 6), h = rows * 18 + 4;
            Draw.rect(g, searchX + 2, searchY + 2, searchX + w + 2, searchY + h + 2, Draw.alpha(0xFF000000, 0.4f * open));
            Draw.round(g, searchX, searchY, searchX + w, searchY + h, Draw.alpha(0xFF6FCF3A, open));
            Draw.rect(g, searchX + 1, searchY + 1, searchX + w - 1, searchY + h - 1, Draw.alpha(0xFF10161B, open));
            hits.add(new Hit(searchX, searchY, searchX + w, searchY + h, () -> {}, null));
            if (res.isEmpty()) { Draw.text(g, font, "Nothing found", searchX + 6, searchY + 7, Draw.alpha(TXT3, open), false); return; }
            searchSel = Math.max(0, Math.min(searchSel, res.size() - 1));
            for (int i = 0; i < res.size(); i++) {
                TechNode n = res.get(i);
                int y = searchY + 2 + i * 18;
                boolean hv = mx >= searchX && mx < searchX + w && my >= y && my < y + 18;
                if (hv) searchSel = i;
                if (i == searchSel) Draw.rect(g, searchX + 2, y, searchX + w - 2, y + 18, Draw.alpha(0xFF2A343D, open));
                Draw.rect(g, searchX + 2, y + 2, searchX + 4, y + 16, Draw.alpha(n.system().color(), open));
                Draw.item(g, stack(n), searchX + 7, y + 1);
                Draw.text(g, font, font.plainSubstrByWidth(n.title(), w - 34), searchX + 27, y + 5, Draw.alpha(TXT, open), false);
                hits.add(new Hit(searchX, y, searchX + w, y + 18, () -> pickResult(n), null));
            }
        }

        // Prochaines etapes jouables, dans l'ordre de l'arbre (le palier affiche d'abord).
        private List<TechNode> nextSteps(int max) {
            List<TechNode> out = new ArrayList<>();
            for (TechNode n : TechTree.BY_ID.values()) if (available(n) && !n.bonus() && isRevealed(n)) out.add(n);
            out.sort((a, b) -> {
                int sa = activeSystem != null && a.system() == activeSystem ? 0 : 1, sb = activeSystem != null && b.system() == activeSystem ? 0 : 1;
                if (sa != sb) return sa - sb;
                if (a.col() != b.col()) return a.col() - b.col();
                return a.row() - b.row();
            });
            return out.size() > max ? out.subList(0, max) : out;
        }

        // Carte "What to do next" : ce qu'il faut faire maintenant, avec quoi, et ce qu'on a deja dans l'inventaire.
        private void drawGuide(GuiGraphicsExtractor g, float open, int mx, int my) {
            if (width < 380) return;
            List<TechNode> next = nextSteps(height > 300 ? 2 : 1);
            if (next.isEmpty()) return;
            if (!guideOpen || selected != null && width < 620) {
                String t = "Next: " + next.get(0).title();
                int tw = Math.min(font.width(t) + 12, width - (selected != null ? panelW() : 0) - 110), ty = height - FOOT - 18;
                if (tw < 60) return;
                boolean hv = mx >= 10 && mx < 10 + tw && my >= ty && my < ty + 14;
                Draw.button(g, font, font.plainSubstrByWidth(t, tw - 10), 10, ty, tw, 14, hv, open);
                final TechNode f0 = next.get(0);
                hits.add(new Hit(10, ty, 10 + tw, ty + 14, () -> { guideOpen = true; focusNode(f0); }, List.of(Component.literal("What to do next"), Component.literal("§8Click to show it"))));
                return;
            }
            int cw = Math.min(196, Math.max(150, width / 3));
            int rowH = 42, h = 16 + Math.max(1, next.size()) * rowH;
            int x0 = 10, y1 = height - FOOT - 26, y0 = y1 - h;
            if (y0 < HEADER + 24) return;
            Draw.round(g, x0 - 1, y0 - 1, x0 + cw + 1, y1 + 1, Draw.alpha(0xFF3C444C, 0.95f * open));
            Draw.round(g, x0, y0, x0 + cw, y1, Draw.alpha(0xFF101418, 0.94f * open));
            Draw.text(g, font, "What to do next", x0 + 6, y0 + 5, Draw.alpha(GOLD, open), true);
            boolean chv = mx >= x0 + cw - 13 && mx < x0 + cw - 2 && my >= y0 + 2 && my < y0 + 14;
            Draw.text(g, font, "-", x0 + cw - 10, y0 + 5, Draw.alpha(chv ? TXT : TXT3, open), false);
            hits.add(new Hit(x0 + cw - 14, y0 + 1, x0 + cw - 1, y0 + 15, () -> guideOpen = false, List.of(Component.literal("Fold this card"))));
            int y = y0 + 17;
            for (TechNode n : next) {
                boolean hv = mx >= x0 && mx < x0 + cw && my >= y && my < y + rowH - 2;
                if (hv) Draw.rect(g, x0 + 2, y - 1, x0 + cw - 2, y + rowH - 3, Draw.alpha(0xFF262D34, open));
                Draw.item(g, stack(n), x0 + 5, y + 1);
                Draw.text(g, font, font.plainSubstrByWidth(n.title(), cw - 30), x0 + 25, y + 1, Draw.alpha(TXT, open), false);
                List<Recipe> rs = TechTree.recipesOf(n.id());
                Recipe r = rs.isEmpty() ? null : rs.get(0);
                if (r != null && !r.inputs().isEmpty()) {
                    String how = r.station() == null || r.station().isEmpty() ? "Needs:" : "In " + r.station() + ":";
                    Draw.text(g, font, font.plainSubstrByWidth(how, cw - 30), x0 + 25, y + 11, Draw.alpha(TXT3, open), false);
                    int ix = x0 + 25;
                    for (Ing in : r.inputs()) {
                        if (ix + 18 > x0 + cw - 4) break;
                        Item it = TechTree.resolve(in.itemId());
                        int hv2 = have(it);
                        boolean ok = hv2 >= in.count();
                        Draw.push(g, ix, y + 21, 0.75f);
                        Draw.item(g, stackOf(in.itemId()), 0, 0);
                        Draw.pop(g);
                        String c = String.valueOf(in.count());
                        Draw.push(g, ix + 7, y + 28, 0.5f);
                        Draw.text(g, font, c, 0, 0, Draw.alpha(ok ? GREEN : 0xFFFF8A80, open), true);
                        Draw.pop(g);
                        ix += 16;
                    }
                } else {
                    String how = n.kill() != null ? UraniumKeys.text("Defeat it (almanac: {almanac})") : n.cat() == TechTree.MINERAI ? "Mine it in the world" : UraniumKeys.text(n.desc());
                    List<String> ls = wrap(how, cw - 30);
                    for (int i = 0; i < Math.min(2, ls.size()); i++)
                        Draw.text(g, font, ls.get(i), x0 + 25, y + 11 + i * 10, Draw.alpha(TXT3, open), false);
                }
                final TechNode fn = n;
                hits.add(new Hit(x0, y, x0 + cw, y + rowH - 2, () -> focusNode(fn),
                        List.of(Component.literal(n.title()), Component.literal("§7Green numbers: you already have enough."), Component.literal("§8Click to show it in the tree"))));
                y += rowH;
            }
        }

        private void drawLegend(GuiGraphicsExtractor g, float open, int mx, int my) {
            int lx = 12, ly = height - FOOT - 30 - cats.size() * 10;
            if (ly < HEADER + 40 || width < 430) return;
            int lw = 8;
            for (Category c : cats) lw = Math.max(lw, font.width(c.label()));
            Draw.round(g, lx - 6, ly - 6, lx + lw + 16, ly + cats.size() * 10 + 3, Draw.alpha(0xFF1D252D, 0.9f * open));
            Draw.round(g, lx - 5, ly - 5, lx + lw + 15, ly + cats.size() * 10 + 2, Draw.alpha(0xFF0A0E12, 0.88f * open));
            for (int i = 0; i < cats.size(); i++) {
                Category c = cats.get(i);
                int y = ly + i * 10;
                boolean active = filter == c;
                boolean hv = mx >= lx && mx < lx + 74 && my >= y && my < y + 9;
                int cCol = active ? 0xFFFFFFFF : hv ? TXT : TXT2;
                Draw.rect(g, lx, y + 2, lx + 5, y + 7, Draw.alpha(c.color(), open));
                if (active) Draw.frame1(g, lx - 1, y + 1, lx + 6, y + 8, Draw.alpha(0xFFFFFFFF, open));
                Draw.text(g, font, c.label(), lx + 8, y + 1, Draw.alpha(cCol, open), active);
                final Category fc = c;
                hits.add(new Hit(lx, y, lx + 74, y + 9, () -> setFilter(fc),
                        List.of(Component.literal("Filter: " + c.label()), Component.literal("§8Click to toggle category filter"))));
            }
        }

        private void drawPageBar(GuiGraphicsExtractor g, float open, int mx, int my) {
            List<TechSystem> order = new ArrayList<>();
            order.add(null);
            order.addAll(TechTree.SYSTEMS);
            int idx = Math.max(0, order.indexOf(activeSystem));
            int total = order.size();

            int barY = height - FOOT - 18;
            int rightLimit = width - (selected != null ? panelW() : 0) - 10;
            if (rightLimit < 120) return;

            int ringsEnd = 12;
            // Tourner la page : la precedente et la suivante, avec leur icone, au milieu en bas.
            if (activeSystem != null && rightLimit > 420) {
                int at = TechTree.SYSTEMS.indexOf(activeSystem), mid = (ringsEnd + rightLimit - 60) / 2;
                for (int d = -1; d <= 1; d += 2) {
                    if (at + d < 0 || at + d >= TechTree.SYSTEMS.size()) continue;
                    TechSystem s = TechTree.SYSTEMS.get(at + d);
                    boolean ok = isSystemUnlocked(s);
                    int bw = font.width(s.label()) + 38, x = d < 0 ? mid - 4 - bw : mid + 4, by = barY - 1;
                    boolean hv = mx >= x && mx < x + bw && my >= by && my < by + 18;
                    Draw.round(g, x, by, x + bw, by + 18, Draw.alpha(hv && ok ? s.color() : 0xFF2B343E, open));
                    Draw.rect(g, x + 1, by + 1, x + bw - 1, by + 17, Draw.alpha(hv ? 0xFF1B232B : 0xFF10151A, 0.94f * open));
                    int ix = d < 0 ? x + 13 : x + bw - 29, tx = d < 0 ? x + 32 : x + 6;
                    pageIcon(g, s, ix, by + 1, Draw.alpha(ok ? 0xFFFFFFFF : 0xFF4A4F55, open));
                    Draw.text(g, font, s.label(), tx, by + 5, Draw.alpha(ok ? TXT : TXT3, open), false);
                    int ax = d < 0 ? x + 5 : x + bw - 6;
                    for (int i = 0; i < 4; i++) Draw.rect(g, ax + (d < 0 ? i : -i), by + 9 - i, ax + (d < 0 ? i : -i) + 1, by + 10 + i, Draw.alpha(ok ? s.color() : 0xFF4A4F55, open));
                    hits.add(new Hit(x, by, x + bw, by + 18, () -> selectSystem(s), List.of(Component.literal("Page " + (TechTree.SYSTEMS.indexOf(s) + 1) + ": " + s.label()), Component.literal(ok ? "§8" + place(s) : "§cLocked §7— finish " + blockingSystem(s).label() + " first"))));
                }
            }

            String resetLbl = overview ? "Close up" : "Overview";
            int rw = font.width(resetLbl) + 10;
            int rx = rightLimit - rw;
            boolean rhv = mx >= rx && mx < rx + rw && my >= barY && my < barY + 14;
            Draw.button(g, font, resetLbl, rx, barY, rw, 14, rhv, open);
            hits.add(new Hit(rx, barY, rx + rw, barY + 14, this::toggleOverview,
                    List.of(Component.literal(UraniumKeys.tip(overview ? "Readable zoom" : "See the whole tier", UraniumKeys.T_OVER)))));

            TechSystem curSys = activeSystem != null ? activeSystem : currentHighestSystem();
            if (curSys != null && isSystemCompleted(curSys)) {
                int[] bst = systemBonusStat(curSys);
                boolean bonusPending = bst[1] > 0 && bst[0] < bst[1];
                String loopTxt = bonusPending ? "Bonus left to find" : "Tier complete";
                int loopCol = bonusPending ? GOLD : GREEN;
                int lw = font.width(loopTxt), lx = rx - lw - 12;
                Draw.round(g, lx - 6, barY, rx - 6, barY + 14, Draw.alpha(0xFF2B343E, open));
                Draw.rect(g, lx - 5, barY + 1, rx - 7, barY + 13, Draw.alpha(0xFF10161B, open));
                Draw.text(g, font, loopTxt, lx, barY + 3, Draw.alpha(loopCol, open), false);
            }
        }

        private void drawFooter(GuiGraphicsExtractor g, float open) {
            int y0 = height - FOOT;
            Draw.rect(g, 0, y0, width, height, Draw.alpha(0xFF07090B, 0.97f * open));
            Draw.rect(g, 0, y0, width, y0 + 1, Draw.alpha(PANEL_LINE, open));
            String[][] hints = selected != null
                    ? new String[][] { {UraniumKeys.T_RECIPE.shown(), "Recipe"}, {UraniumKeys.T_GUIDE.shown(), PonderScreen.hasPonder(selected) ? "How it works" : "Recipe"}, {UraniumKeys.T_BACK.shown(), "Back"}, {"Esc", "Close"}, {UraniumKeys.T_SEARCH.shown(), "Search"}, {UraniumKeys.T_NEXT.shown(), "Next step"} }
                    : new String[][] { {UraniumKeys.T_SEARCH.shown(), "Search"}, {UraniumKeys.T_NEXT.shown(), "Next step"}, {UraniumKeys.T_OVER.shown(), "Overview"}, {UraniumKeys.T_ALMANAC.shown(), "Mobs"}, {"Wheel", "Zoom"}, {"Esc", "Close"}, {UraniumKeys.T_LEFT.shown() + " / " + UraniumKeys.T_RIGHT.shown(), "Pages"} };
            if (selected != null && !PonderScreen.hasPonder(selected)) hints = new String[][] { hints[0], hints[2], hints[3], hints[4], hints[5] };
            if (selected != null && hasPlan(selected)) { hints = Arrays.copyOf(hints, hints.length + 1); System.arraycopy(hints, 1, hints, 2, hints.length - 2); hints[1] = new String[] { UraniumKeys.BUILD.shown(), "How to build" }; }
            int x = 12;
            for (String[] h : hints) {
                int kw = font.width(h[0]) + 8, lw = font.width(h[1]);
                if (x + kw + 4 + lw > width - 12) break;
                Draw.key(g, font, h[0], x, y0 + 4, open);
                Draw.text(g, font, h[1], x + kw + 4, y0 + 6, Draw.alpha(TXT3, open), false);
                x += kw + 4 + lw + 14;
            }
        }

        private void openPonder(TechNode n) {
            if (n == null) return;
            Minecraft.getInstance().setScreen(new PonderScreen(this, n));
        }

        // Une ligne a moitie visible est dessinee puis coupee net par la decoupe du panneau (avant : elle disparaissait d'un bloc).
        private boolean vis(int y, int h) { return y + h > pTop && y < pBot; }

        private void pText(GuiGraphicsExtractor g, String s, int color) {
            if (vis(py, 9)) Draw.text(g, font, s, pX, py, Draw.alpha(color, pA), false);
        }

        private void pSection(GuiGraphicsExtractor g, TechNode n, String title, String sub) {
            if (vis(py, 10)) {
                Draw.rect(g, pX, py + 1, pX + 2, py + 8, Draw.alpha(n.color(), pA));
                Draw.text(g, font, title, pX + 6, py, Draw.alpha(TXT2, pA), true);
                if (!sub.isEmpty()) Draw.text(g, font, sub, pX + 6 + font.width(title) + 6, py, Draw.alpha(TXT3, pA), false);
            }
            py += 13;
        }

        private void pSlot(GuiGraphicsExtractor g, ItemStack st, int x, int y, String badge, boolean hl) {
            Draw.slot(g, x, y, 18, hl, pA);
            Draw.item(g, st, x + 1, y + 1);
            if (badge != null) Draw.count(g, font, badge, x + 1, y + 1, Draw.alpha(TXT, pA));
        }

        private List<Component> nameTip(String itemId, String extra) {
            List<Component> l = new ArrayList<>();
            l.add(Component.literal(itemName(itemId)));
            if (extra != null) l.add(Component.literal(extra));
            return l;
        }

        private void drawPanel(GuiGraphicsExtractor g, int mx, int my) {
            if (shown == null || panelAnim < 0.01f) return;
            TechNode n = shown;
            int pw = panelW(), x0 = panelX(), y0 = HEADER, y1 = height - FOOT;
            float e = Draw.easeOut(panelAnim);
            Draw.rect(g, x0, y0, width, y1, Draw.alpha(PANEL, e));
            Draw.rect(g, x0 - 2, y0, x0, y1, Draw.alpha(0xFF000000, 0.22f * e));
            Draw.rect(g, x0, y0, x0 + 1, y1, Draw.alpha(PANEL_LINE, e));
            Draw.rect(g, x0 + 1, y0, x0 + 3, y1, Draw.alpha(n.color(), 0.90f * e));

            float maxS = Math.max(0f, panelContentH - (y1 - y0));
            tPanelScroll = Draw.clamp(tPanelScroll, 0f, maxS);
            panelScroll = Draw.clamp(panelScroll, 0f, maxS);
            pX = x0 + 12;
            pW = pw - 22;
            pTop = y0 + 3;
            pBot = y1 - 3;
            pA = e * uiOpen;
            py = y0 + 9 - Math.round(panelScroll);
            boolean un = unlocked(n), av = available(n);
            int firstHit = hits.size();
            g.enableScissor(x0 + 3, y0, width, y1);

            if (vis(py, 28)) {
                Draw.round(g, pX, py, pX + 28, py + 28, Draw.alpha(n.color(), pA));
                Draw.rect(g, pX + 1, py + 1, pX + 27, py + 27, Draw.alpha(0xFF10151A, pA));
                Draw.item(g, stack(n), pX + 6, py + 6);
                if (pA < 0.98f) Draw.rect(g, pX + 1, py + 1, pX + 27, py + 27, Draw.alpha(0xFF10151A, 1f - pA));
                Draw.text(g, font, font.plainSubstrByWidth(n.title(), pW - 36 - 26), pX + 36, py + 4, Draw.alpha(TXT, pA), true);
                Draw.rect(g, pX + 36, py + 17, pX + 41, py + 22, Draw.alpha(n.color(), pA));
                Draw.text(g, font, n.system().label() + " · " + n.cat().label(), pX + 45, py + 15, Draw.alpha(TXT2, pA), false);
            }
            py += 32;

            if (vis(py, 12)) {
                String st = un ? "UNLOCKED" : av ? "NEXT STEP" : "LOCKED";
                int sc = un ? GREEN : av ? GOLD : RED, w = font.width(st) + 10;
                Draw.round(g, pX, py, pX + w, py + 12, Draw.alpha(sc, 0.78f * pA));
                Draw.round(g, pX + 1, py + 1, pX + w - 1, py + 11, Draw.alpha(Draw.mix(0xFF11161B, sc, 0.16f), pA));
                Draw.text(g, font, st, pX + 5, py + 2, Draw.alpha(sc, pA), false);
                int inv = have(n.item());
                if (inv > 0) Draw.text(g, font, "Have: " + inv, pX + w + 8, py + 2, Draw.alpha(TXT2, pA), false);
            }
            py += 15;

            // Boutons : fiche de fabrication, guide anime (machines), chemin depuis le debut.
            boolean known2 = un || av, ponder = PonderScreen.hasPonder(n);
            String[] bl = ponder ? new String[] { "Recipe", "How it works", "Path" } : new String[] { "Recipe", "Path" };
            int gapB = 4, wide = 0;
            for (String b : bl) wide += font.width(b);
            int spare = pW - gapB * (bl.length - 1) - wide, bx0 = pX;
            for (int i = 0; i < bl.length; i++) {
                int bw = i == bl.length - 1 ? pX + pW - bx0 : font.width(bl[i]) + spare / bl.length;
                boolean on = known2 || i == bl.length - 1;
                if (vis(py, 14)) {
                    boolean hv = on && mx >= bx0 && mx < bx0 + bw && my >= py && my < py + 14;
                    Draw.button(g, font, bl[i], bx0, py, bw, 14, hv, on ? pA : pA * 0.45f);
                    if (on) {
                        final TechNode fn = n;
                        boolean trace = i == bl.length - 1, guide = ponder && i == 1;
                        hits.add(new Hit(bx0, py, bx0 + bw, py + 14, trace ? this::traceSelected : guide ? () -> openPonder(fn) : () -> openCraft(fn.itemId()),
                                trace ? List.of(Component.literal("Show the path"), Component.literal("§8Light up every step from the start to this one"))
                                        : guide ? List.of(Component.literal(UraniumKeys.tip("How it works", UraniumKeys.T_GUIDE)), Component.literal("§8Animated guide: setup, interface and cycle"))
                                        : List.of(Component.literal(UraniumKeys.tip("Full recipe", UraniumKeys.T_RECIPE)), Component.literal("§8Big grid, amounts, and everything from scratch"))));
                    }
                }
                bx0 += bw + gapB;
            }
            py += 19;
            if (hasPlan(n)) {
                if (vis(py, 14)) {
                    boolean hv = known2 && mx >= pX && mx < pX + pW && my >= py && my < py + 14;
                    Draw.button(g, font, "How to build", pX, py, pW, 14, hv, known2 ? pA : pA * 0.45f);
                    final TechNode fn = n;
                    if (known2) hits.add(new Hit(pX, py, pX + pW, py + 14, () -> openPlan(this, fn), List.of(Component.literal(UraniumKeys.tip("How to build", UraniumKeys.BUILD)), Component.literal("§8Layer by layer, with every block to craft"))));
                }
                py += 19;
            }

            if (vis(py, 1)) Draw.rect(g, pX, py, pX + pW, py + 1, Draw.alpha(PANEL_LINE, pA));
            py += 6;

            for (String ln : wrap(UraniumKeys.text(n.desc()), pW)) {
                pText(g, ln, 0xFFB8C0C8);
                py += 10;
            }
            py += 4;

            List<String> family = TechTree.GROUPS.get(n.id());
            pSection(g, n, family == null ? "HOW TO GET" : "THE FAMILY", family == null ? "" : String.valueOf(family.size()));
            if (family != null && (un || av)) {
                int x = pX;
                for (String id : family) {
                    if (x + 18 > pX + pW) { x = pX; py += 20; }
                    if (vis(py, 18)) {
                        boolean hv = mx >= x && mx < x + 18 && my >= py && my < py + 18, own = have(TechTree.resolve(id)) > 0;
                        pSlot(g, stackOf(id), x, py, null, hv);
                        if (own) g.outline(x, py, 18, 18, Draw.alpha(GREEN, pA));
                        hits.add(new Hit(x, py, x + 18, py + 18, () -> openCraft(id), List.of(Component.literal(itemName(id)), Component.literal(own ? "§aIn your inventory" : "§8Click for its recipe"))));
                    }
                    x += 20;
                }
                py += 22;
                for (String ln : wrap(av ? "Craft any one of them to unlock this step." : "Click one to open its recipe.", pW)) { pText(g, ln, av ? GOLD : TXT3); py += 10; }
                py += 4;
            } else if (n.auto()) {
                pText(g, "Unlocked from the start.", TXT2);
                py += 12;
            } else if (!un && !av) {
                String lockMsg = !isSystemUnlocked(n.system())
                        ? "Craft hidden: finish the previous system first."
                        : "Craft hidden: unlock previous step first.";
                for (String ln : wrap(lockMsg, pW)) {
                    pText(g, ln, TXT3);
                    py += 10;
                }
                py += 4;
            } else {
                List<Recipe> rs = TechTree.recipesOf(n.id());
                if (rs.isEmpty()) {
                    String msg = n.kill() != null ? (n.bonus() ? "Optional. " : "Boss gate: nothing further opens until it falls. ") + "See the mob almanac, key M." : n.cat() == TechTree.MINERAI ? (n.itemId().contains("sand") ? "Found in the world. Dig it with a shovel." : "Found in the world. Mine it with a pickaxe.") : "No crafting recipe yet in the mod.";
                    for (String ln : wrap(msg, pW)) {
                        pText(g, ln, TXT3);
                        py += 10;
                    }
                    py += 2;
                }
                int shownN = 0;
                for (Recipe r : rs) {
                    if (shownN++ >= 4) break;
                    if (shownN > 1) {
                        if (vis(py, 1)) Draw.rect(g, pX, py, pX + pW, py + 1, Draw.alpha(PANEL_LINE, pA));
                        py += 6;
                    }
                    drawRecipe(g, n, r, mx, my);
                }
                if (av) {
                    for (String ln : wrap(n.kill() != null ? "Direct next step: defeat the target creature to unlock it." : "Direct next step: obtain " + n.title() + " to unlock it.", pW)) {
                        pText(g, ln, GOLD);
                        py += 10;
                    }
                }
                py += 4;
            }

            List<String[]> fuels = un || av ? TechTree.FUELS.get(n.id()) : null;
            if (fuels != null) {
                pSection(g, n, "FUEL", "");
                for (String[] f : fuels) {
                    if (vis(py, 18)) {
                        pSlot(g, stackOf(TechTree.full(f[0])), pX, py, null, false);
                        Draw.text(g, font, font.plainSubstrByWidth(f[1], pW - 28), pX + 24, py + 5, Draw.alpha(TXT2, pA), false);
                        hits.add(new Hit(pX, py, pX + 18, py + 18, () -> openCraft(f[0]), List.of(Component.literal(TechTree.nameOf(f[0])))));
                    }
                    py += 20;
                }
                py += 2;
            }

            if (!n.parents().isEmpty()) {
                pSection(g, n, "REQUIRES", "");
                for (String pid : n.parents()) needRow(g, TechTree.BY_ID.get(pid), pid, mx, my);
                py += 2;
            }

            pSection(g, n, "USED FOR", "");
            Map<String, TechNode> used = new LinkedHashMap<>();
            for (TechNode k : TechTree.childrenOf(n.id())) if (isRevealed(k)) used.put(k.id(), k);
            for (TechNode k : TechTree.usedIn(n.id())) if (isRevealed(k)) used.putIfAbsent(k.id(), k);
            if (used.isEmpty()) {
                pText(g, "No revealed next step yet.", TXT3);
                py += 12;
            } else {
                int x = pX;
                for (TechNode k : used.values()) {
                    if (x + 18 > pX + pW) { x = pX; py += 20; }
                    if (vis(py, 18)) {
                        boolean hv = mx >= x && mx < x + 18 && my >= py && my < py + 18;
                        pSlot(g, stack(k), x, py, null, hv);
                        hits.add(new Hit(x, py, x + 18, py + 18, () -> focusNode(k),
                                List.of(Component.literal(k.title()), Component.literal("§8Click to show it on the tree"))));
                    }
                    x += 21;
                }
                py += 22;
            }

            List<Mob> mobs = TechTree.mobsDropping(n.itemId());
            if (!mobs.isEmpty() && (un || av)) {
                pSection(g, n, "DROPPED BY", "");
                for (Mob m : mobs) {
                    if (vis(py, 18)) {
                        boolean hv = mx >= pX && mx < pX + pW && my >= py && my < py + 18;
                        Draw.round(g, pX, py, pX + pW, py + 18, Draw.alpha(hv ? 0xFF1F2931 : 0xFF10151A, pA));
                        pSlot(g, stackOf(m.icon()), pX, py, null, hv);
                        Draw.text(g, font, font.plainSubstrByWidth(m.name(), pW - 28), pX + 24, py + 5, Draw.alpha(TXT, pA), false);
                        hits.add(new Hit(pX, py, pX + pW, py + 18, () -> openAlmanac(m.id()),
                                List.of(Component.literal(m.name()), Component.literal("§8Click to open the almanac"))));
                    }
                    py += 19;
                }
                py += 2;
            }

            g.disableScissor();
            // Les zones cliquables sont coupees comme le dessin.
            for (int i = hits.size() - 1; i >= firstHit; i--) {
                Hit h = hits.get(i);
                int hy0 = Math.max(h.y0(), y0), hy1 = Math.min(h.y1(), y1);
                if (hy1 <= hy0) hits.remove(i);
                else hits.set(i, new Hit(h.x0(), hy0, h.x1(), hy1, h.run(), h.tip()));
            }
            // Retour et fermeture, toujours visibles en haut a droite.
            int ix = width - 20, iy = y0 + 6;
            for (int i = 0; i < 2; i++) {
                if (i == 1 && history.isEmpty()) break;
                int qx = ix - i * 15;
                boolean hv = mx >= qx && mx < qx + 13 && my >= iy && my < iy + 13;
                Draw.button(g, font, i == 0 ? "x" : "<", qx, iy, 13, 13, hv, pA);
                hits.add(new Hit(qx, iy, qx + 13, iy + 13, i == 0 ? () -> selectNode(null) : this::back,
                        List.of(Component.literal(i == 0 ? "Close (Esc)" : "Back to " + history.peek().title()))));
            }
            panelContentH = (py + Math.round(panelScroll)) - y0 + 8;
            maxS = Math.max(0f, panelContentH - (y1 - y0));
            if (maxS > 0f) {
                int track = y1 - y0 - 6;
                int th = Math.max(12, Math.round(track * (y1 - y0) / panelContentH));
                int ty = y0 + 3 + Math.round((track - th) * (panelScroll / maxS));
                Draw.rect(g, width - 4, y0 + 3, width - 2, y1 - 3, Draw.alpha(0xFF000000, 0.30f * e));
                Draw.rect(g, width - 4, ty, width - 2, ty + th, Draw.alpha(TXT3, e));
            }
        }

        // Ingredient survole : il s'allume dans la grille ET dans la liste.
        private String hoverIng, nextHover;

        private List<Component> ingTip(String id) {
            boolean has = !TechTree.recipesFor(id).isEmpty();
            return nameTip(id, has ? "§8Click to see how to make it" : "§8No recipe in this mod");
        }

        private void drawRecipe(GuiGraphicsExtractor g, TechNode n, Recipe r, int mx, int my) {
            boolean mining = r.station().equals("Mining");
            if (!r.station().isEmpty()) {
                if (vis(py, 18)) {
                    TechNode stn = r.stationItem() == null ? null : TechTree.nodeOfItem(r.stationItem());
                    boolean hv = stn != null && isRevealed(stn) && mx >= pX && mx < pX + pW && my >= py && my < py + 18;
                    Draw.round(g, pX, py, pX + pW, py + 18, Draw.alpha(hv ? 0xFF1F2931 : 0xFF10151A, pA));
                    if (r.stationItem() != null) pSlot(g, stackOf(r.stationItem()), pX, py, null, hv);
                    Draw.text(g, font, font.plainSubstrByWidth(r.station(), pW - 28), pX + 24, py + 5, Draw.alpha(TXT, pA), true);
                    if (stn != null && isRevealed(stn)) {
                        hits.add(new Hit(pX, py, pX + pW, py + 18, () -> focusNode(stn),
                                List.of(Component.literal(stn.title()), Component.literal("§8Click to show it on the tree"))));
                    }
                }
                py += 21;
            }

            boolean shaped = r.gw() > 0 && r.gh() > 0;
            if (!r.inputs().isEmpty() || shaped) {
                int cell = 17;
                int x = pX, rowH = 18;
                if (shaped) {
                    for (int yy = 0; yy < r.gh(); yy++) {
                        for (int xx = 0; xx < r.gw(); xx++) {
                            String id = r.grid().get(yy * r.gw() + xx);
                            int cx = pX + xx * cell, cy = py + yy * cell;
                            if (!vis(cy, 18)) continue;
                            boolean hv = !id.isEmpty() && mx >= cx && mx < cx + cell && my >= cy && my < cy + cell;
                            Draw.slot(g, cx, cy, 18, hv || !id.isEmpty() && id.equals(hoverIng), pA);
                            if (id.isEmpty()) continue;
                            Draw.item(g, stackOf(id), cx + 1, cy + 1);
                            hits.add(new Hit(cx, cy, cx + cell, cy + cell, () -> openCraft(id), ingTip(id)));
                            if (hv) nextHover = id;
                        }
                    }
                    rowH = r.gh() * cell + 1;
                    x = pX + r.gw() * cell + 4;
                } else {
                    for (Ing in : r.inputs()) {
                        if (x + 18 > pX + pW) { x = pX; py += 20; }
                        if (vis(py, 18)) {
                            boolean hv = mx >= x && mx < x + 18 && my >= py && my < py + 18;
                            pSlot(g, stackOf(in.itemId()), x, py, in.count() > 1 ? String.valueOf(in.count()) : null, hv);
                            hits.add(new Hit(x, py, x + 18, py + 18, () -> openCraft(in.itemId()), ingTip(in.itemId())));
                        }
                        x += 21;
                    }
                }
                if (x + 12 + 18 > pX + pW) { x = pX; py += rowH + 2; rowH = 18; }
                int ry = py + (rowH - 18) / 2;
                if (vis(ry, 18)) {
                    Draw.arrow(g, x + 8, ry + 9, Draw.alpha(TXT2, pA));
                    String badge = r.out() <= 0 ? null : r.outMax() > r.out() ? r.out() + "-" + r.outMax() : r.out() > 1 ? String.valueOf(r.out()) : null;
                    boolean hv = mx >= x + 12 && mx < x + 30 && my >= ry && my < ry + 18;
                    pSlot(g, stack(n), x + 12, ry, badge, hv);
                    hits.add(new Hit(x + 12, ry, x + 30, ry + 18, () -> {}, nameTip(n.itemId(), null)));
                }
                py += rowH + 4;

                if (!mining) {
                    for (Ing in : r.inputs()) {
                        if (vis(py, 12)) {
                            boolean lhv = mx >= pX && mx < pX + pW && my >= py && my < py + 12;
                            if (lhv) nextHover = in.itemId();
                            if (lhv || in.itemId().equals(hoverIng)) Draw.rect(g, pX - 2, py, pX + pW + 2, py + 12, Draw.alpha(0xFF2A343D, pA));
                            hits.add(new Hit(pX, py, pX + pW, py + 12, () -> openCraft(in.itemId()), ingTip(in.itemId())));
                            Item it = TechTree.resolve(in.itemId());
                            int owned = have(it), need = in.count();
                            boolean enough = it != null && owned >= need;
                            Draw.push(g, pX, py + 1, 0.625f);
                            Draw.item(g, stackOf(in.itemId()), 0, 0);
                            Draw.pop(g);
                            String cnt = need + "x";
                            Draw.text(g, font, cnt, pX + 14, py + 1, Draw.alpha(enough ? GREEN : TXT, pA), false);
                            int nameX = pX + 14 + font.width(cnt) + 4;
                            Draw.text(g, font, font.plainSubstrByWidth(itemName(in.itemId()), pW - (nameX - pX) - 26), nameX, py + 1,
                                    Draw.alpha(enough ? TXT : TXT2, pA), false);
                            if (enough) {
                                Draw.check(g, pX + pW - 7, py + 3, Draw.alpha(GREEN, pA));
                            } else if (it != null) {
                                String own = owned + "/" + need;
                                Draw.text(g, font, own, pX + pW - font.width(own), py + 1, Draw.alpha(owned > 0 ? GOLD : RED, pA), false);
                            }
                        }
                        py += 12;
                    }
                    py += 2;
                }
            }
            for (String ln : wrap(r.note(), pW)) {
                if (ln.isEmpty()) continue;
                pText(g, ln, TXT3);
                py += 10;
            }
            py += 2;
        }

        private void needRow(GuiGraphicsExtractor g, TechNode p, String pid, int mx, int my) {
            if (vis(py, 18)) {
                boolean pu = p != null && unlocked(p);
                boolean canFocus = p != null && isRevealed(p);
                boolean hv = canFocus && mx >= pX && mx < pX + pW && my >= py && my < py + 18;
                Draw.round(g, pX, py, pX + pW, py + 18, Draw.alpha(hv ? 0xFF1F2931 : 0xFF10151A, pA));
                pSlot(g, p != null ? stack(p) : stackOf("minecraft:barrier"), pX, py, null, hv);
                String nm = font.plainSubstrByWidth(p != null ? p.title() : pid, pW - 24 - 16);
                Draw.text(g, font, nm, pX + 24, py + 5, Draw.alpha(pu ? TXT : TXT2, pA), false);
                if (pu) Draw.check(g, pX + pW - 11, py + 7, Draw.alpha(GREEN, pA));
                else Draw.lock(g, pX + pW - 10, py + 5, Draw.alpha(0xFF6B7580, pA));
                if (canFocus) {
                    hits.add(new Hit(pX, py, pX + pW, py + 18, () -> focusNode(p),
                            List.of(Component.literal(p.title()), Component.literal("§8Click to show it on the tree"))));
                }
            }
            py += 19;
        }

        private List<Component> tip(TechNode n) {
            List<Component> l = new ArrayList<>();
            l.add(Component.literal(n.title()));
            l.add(Component.literal("§8" + n.system().label() + " · " + n.cat().label()));
            l.add(Component.literal("§7" + UraniumKeys.text(n.desc())));
            if (unlocked(n)) {
                l.add(Component.literal("§aUnlocked"));
            } else if (available(n)) {
                l.add(Component.literal("§eDirect next step §7— obtain: " + n.title()));
            } else {
                l.add(Component.literal("§cLocked"));
            }
            l.add(Component.literal("§8Click for details"));
            return l;
        }

        private List<String> wrap(String s, int maxW) {
            List<String> out = new ArrayList<>();
            StringBuilder line = new StringBuilder();
            for (String w : s.split(" ")) {
                String t = line.length() == 0 ? w : line + " " + w;
                if (line.length() == 0 || font.width(t) <= maxW) {
                    line.setLength(0);
                    line.append(t);
                } else {
                    out.add(line.toString());
                    line.setLength(0);
                    line.append(w);
                }
            }
            if (line.length() > 0) out.add(line.toString());
            return out;
        }
    }

    public static class AlmanacScreen extends Screen {
        private static final int HEAD = 34, FOOT = 18;
        private static final int ACCENT = 0xFF2FC4B2;

        private record Zone(int x0, int y0, int x1, int y1, Runnable run, List<Component> tip) {
            boolean has(int x, int y) { return x >= x0 && x < x1 && y >= y0 && y < y1; }
        }

        private final Screen parent;
        private long lastNano;
        private float time, fade = 1f, scroll;
        private int sel, lastMx = -1, lastMy = -1;
        private boolean reveal = true; // amene la ligne choisie a l'ecran (ouverture depuis l'arbre, fleches du clavier)
        private final float[] rowAnim = new float[128];
        private final List<Zone> zones = new ArrayList<>();
        private final Map<String, ItemStack> stacks = new HashMap<>();
        private final Map<String, LivingEntity> holograms = new HashMap<>();

        public AlmanacScreen(Screen parent, String mobId) {
            super(Component.literal("Mob almanac"));
            this.parent = parent;
            for (int i = 0; i < TechTree.MOBS.size(); i++) if (TechTree.MOBS.get(i).id().equals(mobId)) sel = i;
        }

        // Hologramme 3D : entite cliente non tickee, creee une seule fois puis animee.
        private LivingEntity hologram(Mob mob) {
            LivingEntity cached = holograms.get(mob.id());
            if (cached != null) return cached;
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) return null;
            Identifier rl = Identifier.tryParse(TechTree.full(mob.id()));
            if (rl == null) return null;
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(rl).orElse(null);
            if (type == null) return null;
            Entity e = type.create(mc.level, EntitySpawnReason.EVENT);
            if (!(e instanceof LivingEntity le)) return null;
            holograms.put(mob.id(), le);
            return le;
        }

        @Override public boolean isPauseScreen() { return false; }

        @Override public void onClose() { Minecraft.getInstance().setScreen(parent); }

        private ItemStack stackOf(String itemId) {
            return stacks.computeIfAbsent(itemId, k -> {
                Item it = TechTree.resolve(k);
                return new ItemStack(it != null ? it : Items.BARRIER);
            });
        }

        private String itemName(String itemId) {
            TechNode m = TechTree.nodeOfItem(itemId);
            if (m != null) return m.title();
            String f = TechTree.full(itemId, "minecraft");
            String s = f.substring(f.indexOf(':') + 1).replace('_', ' ');
            return s.isEmpty() ? itemId : Character.toUpperCase(s.charAt(0)) + s.substring(1);
        }

        private void select(int i) {
            if (i < 0 || i >= TechTree.MOBS.size() || i == sel) return;
            sel = i;
            fade = 0f;
            reveal = true;
        }

        private void showOnTree(String itemId) {
            TechTreeScreen t = parent instanceof TechTreeScreen ts ? ts : new TechTreeScreen(null);
            Minecraft.getInstance().setScreen(t);
            t.focusItem(itemId);
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
            long now = System.nanoTime();
            float dt = lastNano == 0L ? 0f : Math.min(0.1f, (now - lastNano) / 1.0e9f);
            lastNano = now;
            time += dt;
            lastMx = mx;
            lastMy = my;
            zones.clear();
            float open = Draw.easeOut(time / 0.30f);
            float k = 1f - (float) Math.exp(-dt * 12f);
            fade += (1f - fade) * k;
            List<Mob> mobs = TechTree.MOBS;
            if (sel >= mobs.size()) sel = Math.max(0, mobs.size() - 1);

            g.fillGradient(0, 0, width, height,
                    Draw.alpha(TechTreeScreen.BG_TOP, 0.98f * open),
                    Draw.alpha(TechTreeScreen.BG_BOT, 0.98f * open));
            int grid = Draw.alpha(0xFF2A333C, 0.18f * open);
            for (int x = 32; x < width; x += 64) Draw.rect(g, x, HEAD, x + 1, height - FOOT, grid);
            for (int y = HEAD + 32; y < height - FOOT; y += 64) Draw.rect(g, 0, y, width, y + 1, grid);
            Draw.vgrad(g, 0, HEAD, width, HEAD + 56, Draw.alpha(ACCENT, 0.05f * open), Draw.alpha(ACCENT, 0f), 0);

            int off = Math.round((1f - open) * -14f);
            Draw.vgrad(g, 0, off, width, HEAD + off, Draw.alpha(0xFF070A0C, 0.98f * open), Draw.alpha(0xFF0D1216, 0.97f * open), 4);
            Draw.rect(g, 0, HEAD - 1 + off, width, HEAD + off, Draw.alpha(TechTreeScreen.PANEL_LINE, open));
            if (!mobs.isEmpty()) Draw.item(g, stackOf(mobs.get(sel).icon()), 12, 7 + off);
            Draw.text(g, font, "MOB ALMANAC", 32, 8 + off, Draw.alpha(TechTreeScreen.TXT, open), true);
            String cnt = mobs.size() + (mobs.size() == 1 ? " mob" : " mobs");
            Draw.text(g, font, cnt, width - font.width(cnt) - 14, 10 + off, Draw.alpha(TechTreeScreen.TXT2, open), false);

            int lw = Math.min(150, Math.max(110, width * 36 / 100)), lx = 12, top = HEAD + 10, bottom = height - FOOT - 8;

            if (mobs.isEmpty()) {
                String m = "No mob registered yet.";
                Draw.text(g, font, m, (width - font.width(m)) / 2, height / 2 - 4, Draw.alpha(TechTreeScreen.TXT3, open), false);
            }

            int rowH = 28;
            float maxScroll = Math.max(0f, mobs.size() * rowH - (bottom - top));
            if (reveal) { scroll = Draw.clamp(scroll, (sel + 1) * rowH - (bottom - top), sel * rowH); reveal = false; }
            scroll = Draw.clamp(scroll, 0f, maxScroll);
            int firstRow = Math.round(scroll) / rowH;
            for (int i = 0; i < mobs.size(); i++) {
                Mob mob = mobs.get(i);
                int y = top + i * rowH - Math.round(scroll);
                if (y < top - 2 || y + 24 > bottom + 2) continue;
                boolean hv = mx >= lx && mx < lx + lw && my >= y && my < y + 24;
                if (i < rowAnim.length) rowAnim[i] += ((i == sel ? 1f : hv ? 0.5f : 0f) - rowAnim[i]) * k;
                float a = i < rowAnim.length ? rowAnim[i] : 0f;
                float ap = Draw.clamp((time - 0.12f - Math.max(0, i - firstRow) * 0.05f) / 0.3f); // selon la place a l'ecran : sinon le bas de la liste restait invisible trois secondes
                int x = lx - Math.round((1f - Draw.easeOut(ap)) * 14f);
                float al = open * ap;
                Draw.round(g, x, y, x + lw, y + 24, Draw.alpha(Draw.mix(0xFF2B343E, ACCENT, a), al));
                Draw.round(g, x + 1, y + 1, x + lw - 1, y + 23, Draw.alpha(Draw.mix(0xFF12171B, 0xFF16302E, a), al));
                Draw.rect(g, x + 1, y + 4, x + 3, y + 4 + Math.round(16 * a), Draw.alpha(ACCENT, al));
                Draw.round(g, x + 6, y + 3, x + 24, y + 21, Draw.alpha(0xFF252E37, al));
                Draw.rect(g, x + 7, y + 4, x + 23, y + 20, Draw.alpha(TechTreeScreen.SLOT, al));
                Draw.item(g, stackOf(mob.icon()), x + 7, y + 4);
                if (al < 0.98f) Draw.rect(g, x + 7, y + 4, x + 23, y + 20, Draw.alpha(TechTreeScreen.SLOT, 1f - al));
                Draw.text(g, font, font.plainSubstrByWidth(mob.name(), lw - 34), x + 29, y + 4, Draw.alpha(TechTreeScreen.TXT, al), true);
                String sub = mob.drops().isEmpty() ? "No drops listed" : mob.drops().size() + (mob.drops().size() == 1 ? " drop" : " drops");
                int rk = TechTree.rank(mob);
                Draw.text(g, font, rk < 10 ? "Boss" : rk < 99 ? "Mini-boss" : sub, x + 29, y + 14, Draw.alpha(rk < 10 ? 0xFFF2C94C : rk < 99 ? ACCENT : TechTreeScreen.TXT3, al), false);
                final int idx = i;
                zones.add(new Zone(lx, y, lx + lw, y + 24, () -> select(idx), null));
            }

            int dx = lx + lw + 12, dw = width - dx - 12;
            if (!mobs.isEmpty() && dw > 80) {
                Mob mob = mobs.get(sel);
                float da = open * Draw.easeOut(fade);
                int slide = Math.round((1f - Draw.easeOut(fade)) * 10f);
                Draw.round(g, dx, top, dx + dw, bottom, Draw.alpha(TechTreeScreen.PANEL_LINE, open));
                Draw.round(g, dx + 1, top + 1, dx + dw - 1, bottom - 1, Draw.alpha(TechTreeScreen.PANEL, 0.97f * open));
                int cx = dx + 12 + slide, cy = top + 12;
                boolean boss = TechTree.rank(mob) < 10, mini = !boss && TechTree.rank(mob) < 99;
                boolean big = dw >= 232 && bottom - cy >= 140;
                int pw = big ? Math.min(106, Math.max(76, dw / 3)) : 40;
                int ph = big ? Math.min(112, Math.max(84, bottom - cy - 92)) : 40;
                int accent = boss ? 0xFFF2C94C : ACCENT;

                // Vitrine simple : cadre + sol, sans halo ni anneaux.
                if (big) {
                    Draw.round(g, cx, cy, cx + pw, cy + ph, Draw.alpha(accent, da));
                    Draw.rect(g, cx + 1, cy + 1, cx + pw - 1, cy + ph - 1, Draw.alpha(0xFF0B1014, da));
                    int baseY = cy + ph - 12;
                    Draw.rect(g, cx + 2, baseY, cx + pw - 2, cy + ph - 2,
                            Draw.alpha(Draw.mix(0xFF0B1014, accent, 0.16f), da));
                    Draw.rect(g, cx + 8, baseY, cx + pw - 8, baseY + 1, Draw.alpha(accent, 0.45f * da));

                    LivingEntity holo = hologram(mob);
                    if (holo != null) {
                        holo.tickCount = (int) (time * 20f);
                        float xa = Draw.clamp((mx - (cx + pw / 2f)) / 55f, -1.6f, 1.6f);
                        int hs = Math.round(ph * 0.60f / Math.max(0.8f, holo.getBbHeight()));
                        hs = (int) Draw.clamp(hs, 8f, 34f);
                        InventoryScreen.renderEntityInInventoryFollowsAngle(g, cx + 3, cy + 3, cx + pw - 3, cy + ph - 9,
                                hs, 0.10f, xa, 0.12f, holo);
                    } else {
                        Draw.push(g, cx + pw / 2f - 8, cy + ph / 2f - 10, 2.2f);
                        Draw.item(g, stackOf(mob.icon()), 0, 0);
                        Draw.pop(g);
                    }
                    if (boss) Draw.badge(g, font, cx + pw / 2 - 15, cy - 9, "BOSS", 0xFFF2C94C, da);
                    if (mini) Draw.badge(g, font, cx + pw / 2 - 26, cy - 9, "MINI-BOSS", ACCENT, da);
                    if (da < 0.98f) Draw.rect(g, cx + 1, cy + 1, cx + pw - 1, cy + ph - 1, Draw.alpha(0xFF0B1014, 1f - da));
                } else {
                    Draw.round(g, cx, cy, cx + 40, cy + 40, Draw.alpha(ACCENT, da));
                    Draw.rect(g, cx + 1, cy + 1, cx + 39, cy + 39, Draw.alpha(0xFF10151A, da));
                    Draw.push(g, cx + 4, cy + 4, 2f);
                    Draw.item(g, stackOf(mob.icon()), 0, 0);
                    Draw.pop(g);
                    if (da < 0.98f) Draw.rect(g, cx + 1, cy + 1, cx + 39, cy + 39, Draw.alpha(0xFF10151A, 1f - da));
                }

                int tx = big ? cx + pw + 10 : cx + 48;
                int tw = Math.max(40, dx + dw - 14 - tx);
                Draw.push(g, tx, cy + 1, 1.5f);
                Draw.text(g, font, font.plainSubstrByWidth(mob.name(), (int) (tw / 1.5f)), 0, 0,
                        Draw.alpha(boss ? 0xFFF2C94C : TechTreeScreen.TXT, da), true);
                Draw.pop(g);
                if (!mob.info().isEmpty()) {
                    int ly = cy + 31; // coupe entre les mots, autant de lignes que la vignette en laisse
                    String ln = "";
                    for (String w : (mob.info() + " \n").split(" ")) {
                        boolean end = w.equals("\n");
                        if (!end && (ln.isEmpty() || font.width(ln + " " + w) <= tw)) { ln = ln.isEmpty() ? w : ln + " " + w; continue; }
                        Draw.text(g, font, ln, tx, ly, Draw.alpha(TechTreeScreen.TXT2, da), false);
                        ly += 11;
                        ln = w;
                        if (ly > cy + Math.max(ph, 44) - 8) break;
                    }
                }

                int y = cy + (big ? ph : 40) + 12;
                Draw.rect(g, cx, y - 4, dx + dw - 12, y - 3, Draw.alpha(TechTreeScreen.PANEL_LINE, da));
                Draw.rect(g, cx, y + 1, cx + 2, y + 8, Draw.alpha(accent, da));
                Draw.text(g, font, "DROPS", cx + 6, y, Draw.alpha(TechTreeScreen.TXT2, da), true);
                String dcount = mob.drops().isEmpty() ? "NONE" : mob.drops().size() + (mob.drops().size() == 1 ? " ENTRY" : " ENTRIES");
                Draw.text(g, font, dcount, dx + dw - 12 - font.width(dcount), y, Draw.alpha(TechTreeScreen.TXT3, da), false);
                y += 15;
                if (mob.drops().isEmpty()) {
                    Draw.text(g, font, "No drops listed yet.", cx, y, Draw.alpha(TechTreeScreen.TXT3, da), false);
                }
                int rowW = dx + dw - 12 - cx;
                for (Drop d : mob.drops()) {
                    if (y + 20 > bottom - 4) break;
                    TechNode node = TechTree.nodeOfItem(d.itemId());
                    boolean canFocus = node != null && isRevealed(node);
                    boolean hv = mx >= cx && mx < cx + rowW && my >= y && my < y + 20;
                    int chanceCol = d.chance() >= 100 ? TechTreeScreen.GREEN : d.chance() >= 30 ? TechTreeScreen.GOLD : TechTreeScreen.RED;
                    Draw.round(g, cx, y, cx + rowW, y + 20, Draw.alpha(hv ? Draw.mix(0xFF2B343E, chanceCol, 0.55f) : 0xFF1A2228, da));
                    Draw.round(g, cx + 1, y + 1, cx + rowW - 1, y + 19, Draw.alpha(hv ? 0xFF1B262C : 0xFF0E1418, da));
                    Draw.rect(g, cx + 1, y + 2, cx + 3, y + 18, Draw.alpha(chanceCol, 0.85f * da));
                    Draw.round(g, cx + 5, y + 2, cx + 23, y + 18, Draw.alpha(0xFF252E37, da));
                    Draw.rect(g, cx + 6, y + 3, cx + 22, y + 17, Draw.alpha(TechTreeScreen.SLOT, da));
                    Draw.item(g, stackOf(d.itemId()), cx + 6, y + 3);
                    if (da < 0.98f) Draw.rect(g, cx + 6, y + 3, cx + 22, y + 17, Draw.alpha(TechTreeScreen.SLOT, 1f - da));
                    String qty = d.max() > d.min() ? d.min() + "-" + d.max() + "x" : d.min() + "x";
                    String pct = d.chance() + "%";
                    int rx = cx + rowW - 6;
                    Draw.text(g, font, pct, rx - font.width(pct), y + 4, Draw.alpha(chanceCol, da), false);
                    Draw.text(g, font, qty, rx - font.width(pct) - 8 - font.width(qty), y + 4, Draw.alpha(TechTreeScreen.TXT2, da), false);
                    int nameMax = rowW - 32 - font.width(pct) - font.width(qty) - 18;
                    Draw.text(g, font, font.plainSubstrByWidth(itemName(d.itemId()), Math.max(20, nameMax)), cx + 27, y + 4, Draw.alpha(TechTreeScreen.TXT, da), false);
                    if (canFocus) Draw.text(g, font, ">", rx, y + 11, Draw.alpha(ACCENT, 0.7f * da), false);
                    Draw.rect(g, cx + 27, y + 16, cx + rowW - 6, y + 18, Draw.alpha(0xFF000000, 0.55f * da));
                    int bw = Math.round((rowW - 33) * Draw.clamp(d.chance() / 100f));
                    if (bw > 0) Draw.rect(g, cx + 27, y + 16, cx + 27 + bw, y + 18, Draw.alpha(chanceCol, 0.62f * da));
                    List<Component> tip = new ArrayList<>();
                    tip.add(Component.literal(itemName(d.itemId())));
                    tip.add(Component.literal("§7" + qty + " · " + pct + " chance"));
                    if (canFocus) tip.add(Component.literal("§8Click to show it on the tree"));
                    final String itemId = d.itemId();
                    zones.add(new Zone(cx, y, cx + rowW, y + 20, canFocus ? () -> showOnTree(itemId) : () -> {}, tip));
                    y += 22;
                }
            }

            int y0 = height - FOOT;
            Draw.rect(g, 0, y0, width, height, Draw.alpha(0xFF07090B, 0.97f * open));
            Draw.rect(g, 0, y0, width, y0 + 1, Draw.alpha(TechTreeScreen.PANEL_LINE, open));
            String[][] hints = { {"Click", "Select"}, {UraniumKeys.M_UP.shown(), "Previous"}, {UraniumKeys.M_DOWN.shown(), "Next"}, {"Esc", "Back"} };
            int x = 12;
            for (String[] h : hints) {
                int kw = font.width(h[0]) + 8, lw2 = font.width(h[1]);
                if (x + kw + 4 + lw2 > width - 12) break;
                Draw.key(g, font, h[0], x, y0 + 4, open);
                Draw.text(g, font, h[1], x + kw + 4, y0 + 6, Draw.alpha(TechTreeScreen.TXT3, open), false);
                x += kw + 4 + lw2 + 14;
            }

            for (Zone z : zones) {
                if (z.tip() != null && z.has(mx, my)) { Draw.tooltip(g, font, z.tip(), mx, my); break; }
            }
        }

        private static boolean isRevealed(TechNode n) {
            if (TechTreeCommon.CLIENT_UNLOCKED.contains(n.id())) return true;
            if (!TechTreeScreen.isSystemUnlocked(n.system())) return false;
            for (String p : n.parents()) if (!TechTreeCommon.CLIENT_UNLOCKED.contains(p)) return false;
            return true;
        }

        @Override public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
            if (e.button() == 0) {
                for (int i = zones.size() - 1; i >= 0; i--) {
                    Zone z = zones.get(i);
                    if (z.has(lastMx, lastMy)) { z.run().run(); return true; }
                }
                return true;
            }
            return super.mouseClicked(e, doubleClick);
        }

        @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) {
            scroll -= (float) sy * 14f;
            return true;
        }

        @Override public boolean keyPressed(KeyEvent e) {
            if (UraniumKeys.T_ALMANAC.hit(e) || UraniumKeys.closes(e) || TechTreeClient.KEY.hit(e)) { onClose(); return true; }
            if (UraniumKeys.M_UP.hit(e)) { select(sel - 1); return true; }
            if (UraniumKeys.M_DOWN.hit(e)) { select(sel + 1); return true; }
            return super.keyPressed(e);
        }
    }

    // ===================== PONDER : scenes animees isometriques (facon Create) =====================
    // Chaque noeud peut ouvrir une scene : plateforme blanche, vrais blocs du mod en vue isometrique
    // (rendus par leur modele d'objet GUI), objets qui circulent, bulles de texte et barre d'etapes.
    // =====================================================================================
    // FICHE DE FABRICATION (2026-12-22, demande de Frivolus) : une recette en grand, pour N'IMPORTE quel objet du mod
    // (aussi les composants qui n'ont pas de noeud). On clique sur un ingredient pour ouvrir sa fiche, Retour revient.
    // "From scratch" additionne les matieres premieres de toute la chaine.
    // =====================================================================================
    public static class CraftScreen extends Screen {
        private static final int HEAD = 34, FOOT = 24, CELL = 20;
        private static final int OK = 0xFF7FD67A, KO = 0xFFF08A7A;

        private record Zone(int x0, int y0, int x1, int y1, Runnable run, List<Component> tip) {
            boolean has(int x, int y) { return x >= x0 && x < x1 && y >= y0 && y < y1; }
        }

        private final Screen parent;
        private final Deque<String> history = new ArrayDeque<>();
        private final List<Zone> zones = new ArrayList<>();
        private final Map<String, ItemStack> stacks = new HashMap<>();
        private String item, hover, nextHover;
        private List<Recipe> recipes = List.of();
        private List<String> makes = List.of();
        private int idx, amount = 1, lastMx = -1, lastMy = -1;
        private boolean scratch;
        private long lastNano;
        private float time, fade, scroll, tScroll;

        public CraftScreen(Screen parent, String itemId) {
            super(Component.literal("Recipe"));
            this.parent = parent;
            load(itemId);
        }

        /** Vrai si la fiche a quelque chose a montrer. */
        static boolean canOpen(String id) {
            if (id == null || id.isEmpty() || id.startsWith("#")) return false;
            return TechTree.nodeOfItem(id) != null || !TechTree.recipesFor(id).isEmpty();
        }

        private void load(String id) {
            item = TechTree.full(id);
            List<Recipe> l = new ArrayList<>();
            for (Recipe rc : TechTree.recipesFor(item)) if (!rc.inputs().isEmpty()) l.add(rc);
            recipes = l;
            makes = TechTree.makes(item);
            idx = 0;
            scroll = tScroll = 0f;
            fade = 0f;
            amount = l.isEmpty() ? 1 : Math.max(1, l.get(0).out());
        }

        private void open(String id) {
            if (!canOpen(id) || TechTree.full(id).equals(item)) return;
            history.push(item);
            load(id);
            click();
        }

        private void back() {
            if (history.isEmpty()) { onClose(); return; }
            load(history.pop());
            click();
        }

        private void click() {
            Minecraft.getInstance().getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.1f, 0.25f));
        }

        private void pick(int i) {
            if (recipes.isEmpty()) return;
            idx = (i + recipes.size()) % recipes.size();
            amount = Math.max(1, recipes.get(idx).out());
            scroll = tScroll = 0f;
        }

        private void change(int d) {
            int step = recipes.isEmpty() ? 1 : Math.max(1, recipes.get(idx).out());
            amount = Math.max(step, Math.min(step * 640, amount + d * step));
        }

        private void showOnTree() {
            Screen p = parent;
            while (p != null && !(p instanceof TechTreeScreen)) p = p instanceof CraftScreen c ? c.parent : p instanceof PonderScreen q ? q.parent : null;
            TechTreeScreen t = p instanceof TechTreeScreen ts ? ts : new TechTreeScreen(null);
            Minecraft.getInstance().setScreen(t);
            t.focusItem(item);
        }

        @Override public boolean isPauseScreen() { return false; }

        @Override public void onClose() { Minecraft.getInstance().setScreen(parent); }

        private ItemStack st(String id) {
            return stacks.computeIfAbsent(id, k -> {
                Item it = TechTree.resolve(k);
                return new ItemStack(it != null ? it : Items.BARRIER);
            });
        }

        private static int have(String id) {
            Minecraft mc = Minecraft.getInstance();
            Item it = TechTree.resolve(id);
            if (mc.player == null || it == null) return 0;
            int n = 0;
            for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
                ItemStack s = mc.player.getInventory().getItem(i);
                if (s.is(it)) n += s.getCount();
            }
            return n;
        }

        // ---------- matieres premieres ----------
        // Recette "utile" pour remonter la chaine : pas de boucle, et pas de lingot <-> bloc / pepite.
        private static Recipe source(String id, Set<String> path) {
            if (id.startsWith("minecraft:") || id.startsWith("#") || path.size() > 14) return null;
            for (Recipe rc : TechTree.recipesFor(id)) {
                if (rc.inputs().isEmpty()) continue;
                boolean bad = false;
                for (Ing in : rc.inputs()) {
                    String f = TechTree.full(in.itemId());
                    if (path.contains(f) || f.equals(id)) { bad = true; break; }
                    if (rc.inputs().size() > 1) continue;
                    for (Recipe back : TechTree.recipesFor(f))
                        for (Ing b : back.inputs()) if (back.inputs().size() == 1 && TechTree.full(b.itemId()).equals(id)) bad = true;
                }
                if (!bad) return rc;
            }
            return null;
        }

        private static void raw(String id, int n, Set<String> path, Map<String, Integer> out, Map<String, Integer> left) {
            int l = Math.min(left.getOrDefault(id, 0), n);
            if (l > 0) { left.merge(id, -l, Integer::sum); n -= l; }
            if (n <= 0) return;
            Recipe rc = source(id, path);
            if (rc == null) { out.merge(id, n, Integer::sum); return; }
            int per = Math.max(1, rc.out()), crafts = (n + per - 1) / per;
            if (crafts * per > n) left.merge(id, crafts * per - n, Integer::sum);
            path.add(id);
            for (Ing in : rc.inputs()) raw(TechTree.full(in.itemId()), in.count() * crafts, path, out, left);
            path.remove(id);
        }

        private List<Ing> needs(Recipe rc) {
            int per = Math.max(1, rc.out()), crafts = (amount + per - 1) / per;
            List<Ing> l = new ArrayList<>();
            if (!scratch) {
                for (Ing in : rc.inputs()) l.add(new Ing(in.itemId(), in.count() * crafts));
                return l;
            }
            Map<String, Integer> tot = new LinkedHashMap<>(), left = new HashMap<>();
            Set<String> path = new HashSet<>();
            path.add(item);
            for (Ing in : rc.inputs()) raw(TechTree.full(in.itemId()), in.count() * crafts, path, tot, left);
            for (Map.Entry<String, Integer> e : tot.entrySet()) l.add(new Ing(e.getKey(), e.getValue()));
            l.sort((a, b) -> b.count() - a.count());
            return l;
        }

        // ---------- dessin ----------
        private List<Component> tip(String id) {
            boolean mine = TechTree.full(id).equals(item);
            return List.of(Component.literal(TechTree.nameOf(id)), Component.literal(canOpen(id) ? mine ? "§8This item" : "§8Click to see how to make it" : "§8No recipe in this mod"));
        }

        private boolean slot(GuiGraphicsExtractor g, String id, int x, int y, int size, String badge, int mx, int my, float a) {
            boolean hv = mx >= x && mx < x + size && my >= y && my < y + size;
            Draw.slot(g, x, y, size, id != null && (hv || id.equals(hover)), a);
            if (id == null) return false;
            int o = (size - 16) / 2;
            Draw.item(g, st(id), x + o, y + o);
            if (badge != null) Draw.count(g, font, badge, x + o, y + o, Draw.alpha(0xFFFFFFFF, a));
            if (hv) nextHover = id;
            zones.add(new Zone(x, y, x + size, y + size, () -> open(id), tip(id)));
            return hv;
        }

        private int button(GuiGraphicsExtractor g, String label, int x, int y, int h, int mx, int my, float a, Runnable run, String tip) {
            int w = font.width(label) + 12;
            Draw.button(g, font, label, x, y, w, h, mx >= x && mx < x + w && my >= y && my < y + h, a);
            zones.add(new Zone(x, y, x + w, y + h, run, tip == null ? null : List.of(Component.literal(tip))));
            return w;
        }

        private List<String> wrap(String s, int maxW) {
            List<String> out = new ArrayList<>();
            StringBuilder line = new StringBuilder();
            for (String w : s.split(" ")) {
                String t = line.length() == 0 ? w : line + " " + w;
                if (line.length() == 0 || font.width(t) <= maxW) { line.setLength(0); line.append(t); }
                else { out.add(line.toString()); line.setLength(0); line.append(w); }
            }
            if (line.length() > 0) out.add(line.toString());
            return out;
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
            long now = System.nanoTime();
            float dt = lastNano == 0L ? 0f : Math.min(0.1f, (now - lastNano) / 1.0e9f);
            lastNano = now;
            time += dt;
            fade = Math.min(1f, fade + dt * 6f);
            scroll += (tScroll - scroll) * (1f - (float) Math.exp(-dt * 20f));
            lastMx = mx;
            lastMy = my;
            zones.clear();
            hover = nextHover;
            nextHover = null;
            float a = Draw.easeOut(fade);
            TechNode node = TechTree.nodeOfItem(item);
            int accent = node != null ? node.color() : 0xFF8FA3B5;

            g.fillGradient(0, 0, width, height, TechTreeScreen.BG_TOP, TechTreeScreen.BG_BOT);
            Draw.rect(g, 0, 0, width, HEAD - 4, 0xFF0A0E11);
            Draw.rect(g, 0, HEAD - 5, width, HEAD - 4, TechTreeScreen.PANEL_LINE);
            Draw.round(g, 10, 3, 34, 27, accent);
            Draw.rect(g, 11, 4, 33, 26, 0xFF10151A);
            Draw.item(g, st(item), 14, 7);
            Recipe rc = recipes.isEmpty() ? null : recipes.get(idx);
            Draw.text(g, font, font.plainSubstrByWidth(TechTree.nameOf(item), width - 180), 41, 5, Draw.alpha(TechTreeScreen.TXT, a), true);
            Draw.text(g, font, rc == null ? "Item" : "Made in: " + rc.station(), 41, 16, Draw.alpha(TechTreeScreen.TXT2, a), false);

            int left = 14, top = HEAD + 6, bottom = height - FOOT - 4;
            // Objets fabriques avec celui-ci, en bas.
            int usedY = bottom - 20;
            if (!makes.isEmpty()) {
                Draw.text(g, font, "Used for", left, usedY + 6, TechTreeScreen.TXT3, false);
                int x = left + font.width("Used for") + 8, max = (width - 14 - x) / (CELL + 1);
                for (int i = 0; i < makes.size(); i++) {
                    if (i == max - 1 && makes.size() > max) {
                        Draw.text(g, font, "+" + (makes.size() - i), x + 3, usedY + 6, TechTreeScreen.TXT2, false);
                        break;
                    }
                    slot(g, makes.get(i), x, usedY, CELL, null, mx, my, a);
                    x += CELL + 1;
                }
                bottom = usedY - 6;
            }

            if (rc == null) drawNoRecipe(g, node, left, top, a);
            else {
                int split = left + 5 * CELL + 74;
                drawGrid(g, rc, left, top, split - 10, bottom, mx, my, a);
                Draw.rect(g, split - 2, top, split - 1, bottom, TechTreeScreen.PANEL_LINE);
                drawNeeds(g, rc, split + 8, top, width - 14, bottom, mx, my, a);
            }

            int by = height - FOOT + 2;
            int bx = 12 + button(g, history.isEmpty() ? "Close" : "Back", 12, by, 16, mx, my, 1f, this::back, history.isEmpty() ? "Back (Esc)" : "Back to " + TechTree.nameOf(history.peek()) + " (" + UraniumKeys.T_BACK.shown() + ")") + 4;
            if (node != null) bx += button(g, "Show in tree", bx, by, 16, mx, my, 1f, this::showOnTree, UraniumKeys.tip("Find it on the tech tree", UraniumKeys.R_TREE)) + 4;
            if (PonderScreen.hasPonder(node)) bx += button(g, "How it works", bx, by, 16, mx, my, 1f, this::openGuide, UraniumKeys.tip("Animated guide", UraniumKeys.T_GUIDE)) + 4;
            if (hasPlan(node)) bx += button(g, "How to build", bx, by, 16, mx, my, 1f, () -> openPlan(this, node), UraniumKeys.tip("Layer by layer", UraniumKeys.BUILD)) + 4;
            String hint = "Click an ingredient to open its recipe";
            if (rc != null && bx + font.width(hint) + 20 < width) Draw.text(g, font, hint, width - font.width(hint) - 12, by + 4, TechTreeScreen.TXT3, false);

            for (int i = zones.size() - 1; i >= 0; i--) {
                Zone z = zones.get(i);
                if (z.has(mx, my)) { if (z.tip() != null) Draw.tooltip(g, font, z.tip(), mx, my); break; }
            }
        }

        private void openGuide() {
            TechNode n = TechTree.nodeOfItem(item);
            if (PonderScreen.hasPonder(n)) Minecraft.getInstance().setScreen(new PonderScreen(this, n));
        }

        private void drawNoRecipe(GuiGraphicsExtractor g, TechNode node, int x, int y, float a) {
            int w = Math.min(340, width - 28);
            if (node != null) for (String ln : wrap(UraniumKeys.text(node.desc()), w)) { Draw.text(g, font, ln, x, y, Draw.alpha(TechTreeScreen.TXT, a), false); y += 11; }
            y += 6;
            String how = "";
            for (Recipe s : TechTree.recipesFor(item)) if (s.inputs().isEmpty()) how = s.station() + (s.note().isEmpty() ? "" : ": " + s.note());
            List<Mob> mobs = TechTree.mobsDropping(item);
            if (how.isEmpty() && !mobs.isEmpty()) {
                StringBuilder b = new StringBuilder("Dropped by ");
                for (int i = 0; i < mobs.size(); i++) b.append(i > 0 ? ", " : "").append(mobs.get(i).name());
                how = b.append('.').toString();
            }
            Draw.text(g, font, "HOW TO GET", x, y, Draw.alpha(TechTreeScreen.TXT3, a), false);
            y += 12;
            for (String ln : wrap(how.isEmpty() ? "It is not crafted: find it in the world or get it from a machine." : how, w)) {
                Draw.text(g, font, ln, x, y, Draw.alpha(TechTreeScreen.TXT2, a), false);
                y += 11;
            }
        }

        private void drawGrid(GuiGraphicsExtractor g, Recipe rc, int x, int y, int x1, int bottom, int mx, int my, float a) {
            if (recipes.size() > 1) {
                int w = button(g, "<", x, y, 14, mx, my, 1f, () -> pick(idx - 1), "Previous recipe (Left)");
                String t = "Recipe " + (idx + 1) + " of " + recipes.size();
                Draw.text(g, font, t, x + w + 6, y + 3, TechTreeScreen.TXT2, false);
                button(g, ">", x + w + 12 + font.width(t), y, 14, mx, my, 1f, () -> pick(idx + 1), "Next recipe (Right)");
                y += 19;
            }
            // Grille reelle, ou ingredients ranges par 3 quand l'ordre n'a pas d'importance.
            List<String> cells = new ArrayList<>();
            List<String> badges = new ArrayList<>();
            int gw;
            if (rc.gw() > 0 && !rc.grid().isEmpty()) {
                gw = rc.gw();
                for (String c : rc.grid()) { cells.add(c == null || c.isEmpty() ? null : c); badges.add(null); }
            } else {
                gw = Math.min(3, rc.inputs().size());
                for (Ing in : rc.inputs()) { cells.add(in.itemId()); badges.add(in.count() > 1 ? String.valueOf(in.count()) : null); }
            }
            int gh = (cells.size() + gw - 1) / gw, boxW = 5 * CELL, gx = x + (boxW - gw * CELL) / 2;
            int boxH = Math.max(gh, 3) * CELL, gy = y + (boxH - gh * CELL) / 2;
            for (int i = 0; i < cells.size(); i++) slot(g, cells.get(i), gx + i % gw * CELL, gy + i / gw * CELL, CELL, badges.get(i), mx, my, a);

            // Atelier (cliquable), fleche qui se remplit, resultat.
            int ax = x + boxW + 7, ay = y + boxH / 2;
            if (rc.stationItem() != null) slot(g, TechTree.full(rc.stationItem()), ax, ay - 28, CELL, null, mx, my, a);
            float u = (time * 0.7f) % 1.25f;
            for (int pass = 0; pass < 2; pass++) {
                int c = Draw.alpha(pass == 0 ? 0xFF34404B : 0xFF6FCF3A, a), lim = pass == 0 ? 22 : Math.round(22 * Math.min(1f, u));
                for (int i = 0; i < lim; i++) {
                    int h = i < 14 ? 1 : 22 - i > 0 ? (22 - i) / 1 : 0;
                    if (i >= 14) h = Math.max(1, (22 - i) * 6 / 8);
                    Draw.rect(g, ax + i, ay - h, ax + i + 1, ay + h + 1, c);
                }
            }
            slot(g, item, x1 - 26, ay - 13, 26, rc.out() > 1 ? String.valueOf(rc.out()) : null, mx, my, a);
            int ty = y + boxH + 7;
            if (!rc.note().isEmpty()) for (String ln : wrap(rc.note(), x1 - x)) {
                if (ty + 9 > bottom) break;
                Draw.text(g, font, ln, x, ty, Draw.alpha(TechTreeScreen.TXT2, a), false);
                ty += 10;
            }
        }

        private void drawNeeds(GuiGraphicsExtractor g, Recipe rc, int x0, int y0, int x1, int y1, int mx, int my, float a) {
            // Onglets : ingredients directs / matieres premieres.
            String[] tabs = { "Ingredients", "From scratch" };
            int tx = x0;
            for (int i = 0; i < 2; i++) {
                boolean on = scratch == (i == 1);
                int w = font.width(tabs[i]) + 10;
                boolean hv = mx >= tx && mx < tx + w && my >= y0 && my < y0 + 14;
                Draw.text(g, font, tabs[i], tx + 5, y0 + 3, on ? TechTreeScreen.TXT : hv ? TechTreeScreen.TXT2 : TechTreeScreen.TXT3, false);
                Draw.rect(g, tx, y0 + 13, tx + w, y0 + 14, on ? 0xFF6FCF3A : TechTreeScreen.PANEL_LINE);
                final boolean sc = i == 1;
                zones.add(new Zone(tx, y0, tx + w, y0 + 14, () -> { scratch = sc; scroll = tScroll = 0f; click(); },
                        List.of(Component.literal(i == 0 ? "What goes in this recipe" : UraniumKeys.tip("Everything to gather, with nothing made yet", UraniumKeys.R_SCRATCH)))));
                tx += w + 2;
            }
            // Quantite voulue.
            String am = "x" + amount;
            int bw = font.width("+") + 12, ax = x1 - bw;
            button(g, "+", ax, y0, 14, mx, my, 1f, () -> change(shift() ? 10 : 1), "Make more (Shift: 10 crafts)");
            ax -= font.width(am) + 6;
            Draw.text(g, font, am, ax, y0 + 3, TechTreeScreen.TXT, false);
            ax -= bw + 6;
            button(g, "-", ax, y0, 14, mx, my, 1f, () -> change(shift() ? -10 : -1), "Make less");

            List<Ing> l = needs(rc);
            int top = y0 + 18, rowH = 20, view = y1 - top;
            float maxS = Math.max(0f, l.size() * rowH - view);
            tScroll = Draw.clamp(tScroll, 0f, maxS);
            scroll = Draw.clamp(scroll, 0f, maxS);
            g.enableScissor(x0 - 2, top, x1, y1);
            for (int i = 0; i < l.size(); i++) {
                Ing in = l.get(i);
                String id = in.itemId();
                int y = top + i * rowH - Math.round(scroll);
                if (y + rowH <= top || y >= y1) continue;
                boolean hv = my >= top && my < y1 && mx >= x0 - 2 && mx < x1 && my >= y && my < y + rowH;
                if (hv || id.equals(hover)) Draw.rect(g, x0 - 2, y, x1, y + rowH, Draw.alpha(0xFF222C34, a));
                if (hv) nextHover = id;
                Draw.slot(g, x0, y + 1, 18, false, a);
                Draw.item(g, st(id), x0 + 1, y + 2);
                int h = have(id);
                String q = h > 0 ? Math.min(h, 9999) + " / " + in.count() : String.valueOf(in.count());
                int qc = h >= in.count() ? OK : h > 0 ? 0xFFF2C94C : KO;
                Draw.text(g, font, q, x1 - 4 - font.width(q), y + 6, Draw.alpha(qc, a), false);
                Draw.text(g, font, font.plainSubstrByWidth(TechTree.nameOf(id), x1 - x0 - 34 - font.width(q)), x0 + 23, y + 6, Draw.alpha(TechTreeScreen.TXT, a), false);
                List<Component> t = new ArrayList<>(tip(id));
                int stk = st(id).getMaxStackSize();
                if (in.count() > stk && stk > 1) t.add(1, Component.literal("§7" + in.count() / stk + " stacks" + (in.count() % stk > 0 ? " + " + in.count() % stk : "")));
                t.add(1, Component.literal("§7You have " + h));
                zones.add(new Zone(x0 - 2, Math.max(top, y), x1, Math.min(y1, y + rowH), () -> open(id), t));
            }
            g.disableScissor();
            if (maxS > 0f) {
                int th = Math.max(12, Math.round(view * (view / (float) (l.size() * rowH)))), ty = top + Math.round((view - th) * scroll / maxS);
                Draw.rect(g, x1 + 3, top, x1 + 5, y1, 0xFF161C21);
                Draw.rect(g, x1 + 3, ty, x1 + 5, ty + th, 0xFF566877);
            }
        }

        private static boolean shift() { return Minecraft.getInstance().hasShiftDown(); }

        @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) {
            tScroll -= (float) sy * 26f;
            return true;
        }

        @Override public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
            if (e.button() != 0) { back(); return true; }
            for (int i = zones.size() - 1; i >= 0; i--) {
                Zone z = zones.get(i);
                if (z.has(lastMx, lastMy)) { z.run().run(); return true; }
            }
            return true;
        }

        @Override public boolean keyPressed(KeyEvent e) {
            if (UraniumKeys.T_BACK.hit(e)) { back(); return true; }
            if (UraniumKeys.T_RECIPE.hit(e) || UraniumKeys.closes(e) || TechTreeClient.KEY.hit(e)) { onClose(); return true; }
            if (UraniumKeys.R_LEFT.hit(e)) { pick(idx - 1); return true; }
            if (UraniumKeys.R_RIGHT.hit(e)) { pick(idx + 1); return true; }
            if (UraniumKeys.R_MORE.hit(e)) { change(1); return true; }
            if (UraniumKeys.R_LESS.hit(e)) { change(-1); return true; }
            if (UraniumKeys.R_SCRATCH.hit(e)) { scratch = !scratch; scroll = tScroll = 0f; return true; }
            if (UraniumKeys.T_GUIDE.hit(e)) { openGuide(); return true; }
            if (UraniumKeys.BUILD.hit(e) && hasPlan(TechTree.nodeOfItem(item))) { openPlan(this, TechTree.nodeOfItem(item)); return true; }
            if (UraniumKeys.R_TREE.hit(e) && TechTree.nodeOfItem(item) != null) { showOnTree(); return true; }
            return super.keyPressed(e);
        }
    }

    public static class PonderScreen extends Screen {
        private static final int HEAD = 34, FOOT = 44, GRID = 5;
        private static final int ACCENT = 0xFF6FCF3A;

        private record Zone(int x0, int y0, int x1, int y1, Runnable run, List<Component> tip) {
            boolean has(int x, int y) { return x >= x0 && x < x1 && y >= y0 && y < y1; }
        }

        private record Use(TechNode out, Recipe recipe) {}

        private static final class Obj {
            final String key;
            final float x, y, z, delay;
            final int step;
            Obj(String key, float x, float y, float z, float delay, int step) {
                this.key = key; this.x = x; this.y = y; this.z = z; this.delay = delay; this.step = step;
            }
        }

        private static final class Flow {
            final String key;
            final float[][] pts;
            final int step, n;
            Flow(String key, float[][] pts, int step, int n) { this.key = key; this.pts = pts; this.step = step; this.n = n; }
        }

        private static final class Step {
            final String text;
            float dur;
            float ax = 2f, ay = 1f, az = 2f;
            GuiSpec gui;
            Step(String text) {
                this.text = text;
                this.dur = Math.max(4.2f, 2.2f + text.length() * 0.055f);
            }
        }

        // Cable (kind 0) ou tuyau (kind 1) : polyligne qui pousse puis laisse circuler des impulsions.
        private static final class Cond {
            final int kind, step;
            final float[][] pts;
            final float delay;
            Cond(int kind, float[][] pts, int step, float delay) { this.kind = kind; this.pts = pts; this.step = step; this.delay = delay; }
        }

        private static final class Scene {
            final List<Obj> objs = new ArrayList<>();
            final List<Flow> flows = new ArrayList<>();
            final List<Cond> conds = new ArrayList<>();
            final List<Step> steps = new ArrayList<>();

            Scene step(String text) { steps.add(new Step(text)); return this; }

            // Etape "interface" : affiche le GUI reel de la machine (au moins 3 cycles visibles).
            Scene gui(GuiSpec g) {
                Step s = steps.get(steps.size() - 1);
                s.gui = g;
                s.dur = Math.max(s.dur, Math.max(8f, g.cycle * 3f));
                return this;
            }

            Scene at(float x, float y, float z) {
                Step s = steps.get(steps.size() - 1);
                s.ax = x; s.ay = y; s.az = z;
                return this;
            }

            Scene put(String key, float x, float y, float z) { return put(key, x, y, z, 0f); }

            Scene put(String key, float x, float y, float z, float delay) {
                objs.add(new Obj(key, x, y, z, delay, steps.size() - 1));
                return this;
            }

            // Objet qui circule le long d'un chemin (x,y,z, x,y,z, ...) a partir de l'etape courante.
            Scene flow(String key, int n, float... p) {
                float[][] pts = new float[p.length / 3][3];
                for (int i = 0; i < pts.length; i++) {
                    pts[i][0] = p[i * 3]; pts[i][1] = p[i * 3 + 1]; pts[i][2] = p[i * 3 + 2];
                }
                flows.add(new Flow(key, pts, steps.size() - 1, n));
                return this;
            }

            // Fin de guide : la machine (ou le stockage) qui recoit le produit apparait a cote.
            Scene to(String next, String item, int n) {
                boolean far = false;
                for (Obj o : objs) if (o.x >= 3f) far = true;
                float nx = far ? 5f : 4f, nz = far ? 2f : 1f;
                return at(nx, 1f, nz).put(next, nx, 1f, nz, 0.1f).flow(item, n, 2f, 1.1f, 1f, (2f + nx) / 2f, 2f, (1f + nz) / 2f, nx, 1.1f, nz);
            }

            Scene cable(float... p) { return cond(0, p); }

            Scene pipe(float... p) { return cond(1, p); }

            private Scene cond(int kind, float[] p) {
                float[][] pts = new float[p.length / 3][3];
                for (int i = 0; i < pts.length; i++) {
                    pts[i][0] = p[i * 3]; pts[i][1] = p[i * 3 + 1]; pts[i][2] = p[i * 3 + 2];
                }
                int cur = steps.size() - 1, k = 0;
                for (Cond c : conds) if (c.step == cur) k++;
                conds.add(new Cond(kind, pts, cur, 0.3f * k));
                return this;
            }
        }

        // ---------- construction des scenes ----------
        private static String nameOf(String itemId) {
            TechNode m = TechTree.nodeOfItem(itemId);
            return m != null ? m.title() : TechTree.nameOf(itemId);
        }

        private static String titleOf(String key) {
            TechNode nd = TechTree.BY_ID.get(key);
            return nd != null ? nd.title() : nameOf(key);
        }

        private static boolean sameItem(String a, String b) {
            if (a == null || b == null) return false;
            Item ia = TechTree.resolve(a), ib = TechTree.resolve(b);
            return ia != null && ia == ib;
        }

        private static List<String> ingredientsOf(Recipe r) {
            LinkedHashSet<String> set = new LinkedHashSet<>();
            for (Ing in : r.inputs()) set.add(in.itemId());
            if (r.grid() != null) for (String id : r.grid()) if (id != null && !id.isEmpty()) set.add(id);
            return new ArrayList<>(set);
        }

        // Machine : cherche une recette (d'un autre noeud) qui utilise ce noeud comme station.
        private static Use findUse(TechNode n) {
            for (TechNode o : TechTree.BY_ID.values()) {
                if (o == n) continue;
                for (Recipe r : TechTree.recipesOf(o.id())) {
                    if (r.stationItem() != null && sameItem(r.stationItem(), n.itemId()) && !ingredientsOf(r).isEmpty())
                        return new Use(o, r);
                }
            }
            return null;
        }

        // =====================================================================================
        // PONDER v4 (2026-12-08, demande de Frivolus) : uniquement pour les blocs qui ont une interface (GUI).
        // Chaque machine a une scene ecrite a la main : installation 3D (machine, energie, eau), puis l'interface
        // reelle de la machine (texture du GUI, vrais slots, barres et fleche animees) avec une legende numerotee,
        // puis le cycle (duree, FE, chances) et ce qu'on fait des sorties. Les autres noeuds montrent juste leurs crafts.
        // =====================================================================================
        private static final Set<String> MACHINES = Set.of("crusher", "centrifuge", "splitter", "closed", "crystallizer",
                "encapsulating", "xrf", "cooling_pool", "reprocessing", "calcination", "lead_table", "reactor",
                "th_grinder", "th_vat", "th_dryer", "th_furnace",
                "po_channel", "po_dissolver", "po_cell", "po_furnace",
                "pu_purifier", "mox_fab", "pu_foundry", "ra_electrolyzer",
                "pl_extractor", "pl_column", "pl_cracker", "pl_reactor",
                // 2026-12-17 (retour de Paul) : le stockage et l'autocraft ont aussi leur guide "How it works"
                "st_controller", "st_cable", "dc_cabinet", "dc_pdu", "st_cell", "st_terminal", "st_bus", "st_workbench", "st_wireless",
                "st_pattern", "st_encoder", "st_assembler",
                // 2026-12-22 : la Faconneuse
                "shaper",
                // 2026-12-26 : comment construire la turbine et les grandes machines, bloc par bloc ; etabli d'armurier
                "tb_controller", "tb_casing", "tb_rotor", "tb_inlet", "tb_condenser", "tb_port", "tb_duct",
                "mb_vault", "mb_core", "mb_cascade", "mb_rotor", "mb_foundry", "mb_electrode", "mb_casing", "mb_port", "ar_bench",
                // 2026-12-29 : l'electricite
                "en_lv", "cable", "el_connector", "el_meter", "el_hv", "el_trafo", "el_breaker", "el_insulator", "el_crossarm",
                "wind", "wd_mast", "wd_rotor", "st_f1k", "portal", "fusion_beacon");

        static boolean hasPonder(TechNode n) { return n != null && MACHINES.contains(n.id()); }

        // Slot de l'interface : position de l'objet dans le GUI (comme dans le Menu genere), objet, quantite produite
        // par cycle, sortie ou entree, legende, chance (0..1) pour les sorties aleatoires.
        private record GSlot(int x, int y, String key, int count, boolean out, String label, float chance) {}

        // Sprite anime du GUI (feuille verticale de 'frames' images w x h). kind : 0 energie, 1 chaleur, 2 eau,
        // 3 combustible, 4 vapeur, 5 image fixe, 6 jauge.
        private record GSprite(String tex, int x, int y, int w, int h, int frames, int kind) {}

        // Bouton dessine par-dessus la texture (les boutons du reacteur sont des widgets, pas dans la texture).
        private record GBtn(int x, int y, int w, int h, String label, String legend) {}

        private static final class GuiSpec {
            final String tex;
            final int w, h, crop;
            String over;
            int overX, overY, overW, overH;
            int arrowX = -1, arrowY;
            String arrowTex = "rc_arrow";
            int arrowW = 38, arrowH = 38, arrowFrames = 9;
            float cycle = 3.2f;
            // Partie visible de la texture : la bordure claire du cadre et l'inventaire sont coupes.
            int x0, y0, x1, y1;
            boolean titled;
            final List<GSlot> slots = new ArrayList<>();
            final List<GSprite> sprites = new ArrayList<>();
            final List<GBtn> btns = new ArrayList<>();
            final List<String> notes = new ArrayList<>();

            GuiSpec(String tex, int w, int h, int crop) { this.tex = tex; this.w = w; this.h = h; this.crop = crop; view(3, 3, w - 4, crop - 1); }
            GuiSpec view(int a, int b, int c, int d) { x0 = a; y0 = b; x1 = c; y1 = d; return this; }

            GuiSpec over(String t, int x, int y, int w2, int h2) { over = t; overX = x; overY = y; overW = w2; overH = h2; titled = true; if (w == 176) view(4 + x, 3 + y, 171 + x, 80 + y); return this; }
            GuiSpec arrow(int x, int y) { arrowX = x; arrowY = y; return this; }
            GuiSpec in(int x, int y, String key, String label) { slots.add(new GSlot(x, y, key, 1, false, label, 1f)); return this; }
            GuiSpec out(int x, int y, String key, int n, String label) { slots.add(new GSlot(x, y, key, n, true, label, 1f)); return this; }
            GuiSpec outChance(int x, int y, String key, int n, float ch, String label) { slots.add(new GSlot(x, y, key, n, true, label, ch)); return this; }
            GuiSpec energy(int x, int y) { sprites.add(new GSprite("rc_bar_energy", x, y, 50, 50, 21, 0)); return this; }
            GuiSpec heat(int x, int y) { sprites.add(new GSprite("rc_bar_heat", x, y, 50, 50, 21, 1)); return this; }
            GuiSpec water(int x, int y) { sprites.add(new GSprite("rc_bar_water", x, y, 50, 50, 21, 2)); return this; }
            GuiSpec sprite(String t, int x, int y, int w2, int h2, int frames, int kind) { sprites.add(new GSprite(t, x, y, w2, h2, frames, kind)); return this; }
            GuiSpec btn(int x, int y, int w2, int h2, String label, String legend) { btns.add(new GBtn(x, y, w2, h2, label, legend)); return this; }
            GuiSpec note(String n) { notes.add(n); return this; }
            GuiSpec cycle(float c) { cycle = c; return this; }
        }

        // GUI standard 176x166 des machines du mod : zone machine = 82 px de haut (l'inventaire du joueur est coupe).
        private static GuiSpec std(String tex, String over) {
            return new GuiSpec(tex, 176, 166, 82).over(over, -1, 0, 176, 176).energy(7, 20).arrow(85, 37);
        }

        private static Scene sceneFor(TechNode n) {
            switch (n.id()) {
                case "shaper": return shaperScene();
                case "tb_controller", "tb_casing", "tb_rotor", "tb_inlet", "tb_condenser", "tb_port", "tb_duct": return turbineScene();
                case "mb_vault", "mb_core": return vaultScene();
                case "mb_cascade", "mb_rotor": return cascadeScene();
                case "mb_foundry", "mb_electrode", "mb_casing", "mb_port": return foundryScene();
                case "ar_bench": return benchScene();
                case "crusher": return crusherScene();
                case "centrifuge": return centrifugeScene();
                case "splitter": return splitterScene();
                case "closed": return cipuScene();
                case "crystallizer": return crystallizerScene();
                case "encapsulating": return encapScene();
                case "xrf": return xrfScene();
                case "cooling_pool": return poolScene();
                case "reprocessing": return reprocessingScene();
                case "calcination": return calcinationScene();
                case "lead_table": return leadTableScene(n);
                case "reactor": return reactorScene();
                case "en_lv", "cable", "el_connector", "el_meter", "el_hv", "el_trafo", "el_breaker", "el_insulator", "el_crossarm": return wiresScene();
                case "th_grinder": return thGrinderScene();
                case "th_vat": return thVatScene();
                case "th_dryer": return thDryerScene();
                case "th_furnace": return thFurnaceScene();
                case "po_channel": return poChannelScene();
                case "po_dissolver": return poDissolverScene();
                case "po_cell": return poCellScene();
                case "po_furnace": return poFurnaceScene();
                case "ra_electrolyzer": return raElectrolyzerScene();
                case "pu_purifier": return puPurifierScene();
                case "mox_fab": return moxFabScene();
                case "pu_foundry": return puFoundryScene();
                case "pl_extractor": return plExtractorScene();
                case "pl_column": return plColumnScene();
                case "pl_cracker": return plCrackerScene();
                case "pl_reactor": return plReactorScene();
                case "st_controller", "st_cable", "dc_cabinet", "dc_pdu", "st_cell": return stNetworkScene();
                case "st_f1k": return stFluidScene();
                case "wind", "wd_mast", "wd_rotor": return windScene();
                case "portal", "fusion_beacon": return shrineScene();
                case "st_terminal": return stTerminalScene();
                case "st_bus": return stBusScene();
                case "st_workbench": return stWorkbenchScene();
                case "st_wireless": return stWirelessScene();
                case "st_pattern", "st_encoder": return stEncoderScene();
                case "st_assembler": return stAssemblerScene();
                default: return new Scene().step(UraniumKeys.text(n.desc())).put(n.id(), 2, 1, 1);
            }
        }

        /** L'electricite : bornes, tension, transformateur, surcharge. */
        private static Scene wiresScene() {
            Scene s = new Scene().step("Every generator and machine has a terminal on top. Take a wire, right-click the first terminal, then the second. One wire covers 4 blocks.")
                    .at(1, 2, 0).put("en_coal", 0, 1, 0).put("shaper", 2, 1, 0, 0.2f).cable(0, 2, 0, 2, 2, 0);
            s.step("Connectors go on any side of a block and join up to 8 wires: use them, or power poles, to turn corners and feed several machines.").at(0, 2, 2)
                    .put("el_connector", 0, 1, 2, 0.1f).put("crusher", 2, 1, 2, 0.3f).cable(0, 2, 0, 0, 2, 2, 2, 2, 2);
            s.step("Machines, solar panels, wind turbines and batteries work at 120 V. Reactors, turbines, energy pylons and the ports of big machines work at 2,400 V. A transformer goes from one to the other: right-click it to choose the direction.").at(4, 2, 2)
                    .put("reactor", 4, 1, 0, 0.1f).put("el_trafo", 4, 1, 2, 0.3f).cable(4, 2, 0, 4, 2, 2, 2, 2, 2);
            s.step("Volts x amperes = power: 10 FE per tick is 100 W, so about 0.8 A at 120 V. Too many amperes and the wire heats up, smokes, then burns out. No block is ever damaged, and the wire falls to the ground.").at(3, 2, 2);
            s.step("Long lines lose power, and the loss grows with the square of the current. Carry it at 2,400 V, and lower it next to the machines. The multimeter shows the state of the whole line.").at(4, 2, 1);
            return s;
        }

        // Installation electrique commune : panneau solaire -> cable -> machine, batterie en tampon.
        private static Scene powered(Scene s, String machine, String text) {
            return s.step(text).at(0, 2, 1)
                    .put("solar", 0, 2, 1, 0.1f).cable(0, 1, 1, 0, 1, 2, 2, 1, 2, 2, 1, 1)
                    .put("battery", 3, 1, 2, 0.5f).cable(2, 1, 2, 3, 1, 2);
        }

        private static Scene cooled(Scene s, String text) {
            return s.step(text).at(4, 1, 1).put("waterpump", 4, 1, 0, 0.1f).pipe(4, 1, 0, 4, 1, 1, 3, 1, 1, 2, 1, 1);
        }

        // GUI des machines thorium : meme cadre que les autres, mais pas de barre FE (embleme "Th" a la place).
        private static GuiSpec thStd(String tex, String over, boolean twoInputs) {
            return new GuiSpec(tex, 176, 166, 82).over(over, twoInputs ? 0 : -1, twoInputs ? 1 : 0, 176, 176).arrow(85, 37);
        }

        private static Scene thGrinderScene() {
            Scene s = new Scene()
                    .step("Thorium is the first nuclear tier. Its four machines need no energy: just place them and fill them.")
                    .at(2, 1, 1).put("th_grinder", 2, 1, 1);
            s.step("Mine thorium ore in the Overworld (stone from Y -16 to 80, deepslate below Y 0). Monazite sand, hidden in the scorched sand of the Wasteland, works too.")
                    .at(2, 1, 1).flow("th_raw", 2, 0.2f, 1.4f, 1f, 1.2f, 1.9f, 1f, 2f, 1.4f, 1f);
            s.step("Open the grinder and put raw thorium in the input slot. The arrow fills in 5 seconds and the concentrate appears on the right.")
                    .gui(thStd("thoriumgrindergui", "rc_m_thgrind", false)
                            .in(66, 37, "th_raw", "Input: raw thorium")
                            .out(126, 37, "th_conc", 1, "Output: thorium concentrate")
                            .note("No energy: the machine works as long as it has input.")
                            .note("Cycle: 5 seconds per item.")
                            .cycle(2.6f));
            s.step("Monazite sand goes in the same slot and gives the same concentrate.")
                    .gui(thStd("thoriumgrindergui", "rc_m_thgrind", false)
                            .in(66, 37, "th_monazite", "Input: monazite sand")
                            .out(126, 37, "th_conc", 1, "Output: thorium concentrate")
                            .note("Cycle: 5 seconds per item.")
                            .cycle(2.6f));
            s.step("Next step: dissolve the concentrate in the leaching vat.")
                    .to("th_vat", "th_conc", 1);
            return s;
        }

        private static Scene thVatScene() {
            Scene s = new Scene()
                    .step("The leaching vat dissolves thorium concentrate in a reagent and keeps only the thorium.")
                    .at(2, 1, 1).put("th_vat", 2, 1, 1);
            s.step("Craft the leaching reagent: glass bottle + gunpowder + bone meal + coal (shapeless).")
                    .at(2, 1, 1).flow("th_reagent", 1, 0.2f, 1.4f, 1f, 1.2f, 2.1f, 1f, 2f, 1.6f, 1f);
            s.step("Concentrate in the top slot, reagent in the bottom slot. One cycle takes 8 seconds and uses one of each.")
                    .gui(thStd("leachingvatgui", "rc_m_thleach", true)
                            .in(60, 27, "th_conc", "Input 1: thorium concentrate")
                            .in(60, 49, "th_reagent", "Input 2: leaching reagent")
                            .out(126, 37, "th_solution", 1, "Output: purified thorium solution")
                            .note("No energy needed. Cycle: 8 seconds.")
                            .cycle(3.2f));
            s.step("The purified solution goes to the precipitation dryer.")
                    .to("th_dryer", "th_solution", 1);
            return s;
        }

        private static Scene thDryerScene() {
            Scene s = new Scene()
                    .step("The precipitation dryer turns the purified solution into a solid: thorium oxide (ThO2).")
                    .at(2, 1, 1).put("th_dryer", 2, 1, 1);
            s.step("Put the solution in the input slot. It precipitates, dries on the trays and comes out as powder after 6 seconds.")
                    .gui(thStd("precipitationdryergui", "rc_m_thdry", false)
                            .in(66, 37, "th_solution", "Input: purified thorium solution")
                            .out(126, 37, "th_oxide", 1, "Output: thorium oxide (ThO2)")
                            .note("No energy needed. Cycle: 6 seconds.")
                            .cycle(2.8f));
            s.step("The oxide is smelted in the metallurgical furnace.")
                    .to("th_furnace", "th_oxide", 1);
            return s;
        }

        private static Scene thFurnaceScene() {
            Scene s = new Scene()
                    .step("The metallurgical furnace reduces thorium oxide into metal. It burns ordinary fuel, not energy.")
                    .at(2, 1, 1).put("th_furnace", 2, 1, 1);
            s.step("Oxide in the top slot, coal or charcoal in the bottom slot. One cycle takes 10 seconds and gives one ingot.")
                    .gui(thStd("metallurgicalfurnacegui", "rc_m_thsmelt", true)
                            .in(60, 27, "th_oxide", "Input 1: thorium oxide")
                            .in(60, 49, "minecraft:coal", "Input 2: fuel (coal or charcoal)")
                            .out(126, 37, "th_ingot", 1, "Output: thorium ingot")
                            .note("One fuel item per ingot. Cycle: 10 seconds.")
                            .cycle(3.4f));
            s.step("Thorium ingots make the thorium armor and the storage block. Discover every thorium technology to open the uranium tier.")
                    .to("minecraft:barrel", "th_ingot", 1);
            return s;
        }

        // ---- Polonium (UM-7) -------------------------------------------------------------
        private static GuiSpec poStd(String tex, String over) {
            return std(tex, over).over(over, 0, 1, 176, 166);
        }

        private static Scene poChannelScene() {
            Scene s = new Scene()
                    .step("The irradiation channel has no motor: it borrows the neutrons of a fission reactor.")
                    .at(2, 1, 1).put("po_channel", 2, 1, 1);
            s.step("Place it against a fission reactor, on any side of the structure. It only works while the reactor burns fuel, with the control rods not fully inserted and no SCRAM.")
                    .at(3, 1, 1).put("reactor_casing", 3, 1, 1, 0.2f);
            s.step("Put a bismuth target in the input slot. After about 60 seconds of neutron bath it comes out irradiated. If the reactor stops, the progress waits.")
                    .gui(thStd("irradiationchannelgui", "rc_m_poirr", false)
                            .in(66, 37, "po_target", "Input: bismuth target")
                            .out(126, 37, "po_irradiated", 1, "Output: irradiated bismuth target")
                            .note("No FE: the reactor's neutron flux does the work.")
                            .note("Cycle: about 60 seconds per target.")
                            .cycle(3.6f));
            s.step("Real physics: bismuth 209 captures a neutron and becomes bismuth 210, which decays into polonium 210. Next: dissolve the target.")
                    .to("po_dissolver", "po_irradiated", 1);
            return s;
        }

        private static Scene poDissolverScene() {
            Scene s = new Scene()
                    .step("The target dissolver dissolves the irradiated target, bismuth and polonium together, in nitric acid.")
                    .at(2, 1, 1).put("po_dissolver", 2, 1, 1);
            powered(s, "po_dissolver", "It runs on FE: 200 FE/t, 40 000 FE per target. Plan a steam turbine. It stores up to 20 000 FE.");
            s.step("Irradiated target in the top slot, nitric acid in the bottom slot. One cycle takes about 10 seconds.")
                    .gui(poStd("poloniumdissolvergui", "rc_m_podiss")
                            .in(60, 27, "po_irradiated", "Input 1: irradiated target")
                            .in(60, 49, "nitric", "Input 2: nitric acid")
                            .out(126, 37, "po_nitrate", 1, "Output: bismuth-polonium nitrate")
                            .note("200 FE/t, about 10 seconds.")
                            .cycle(3.2f));
            s.step("The nitrate solution goes to the deposition cell.")
                    .to("po_cell", "po_nitrate", 1);
            return s;
        }

        private static Scene poCellScene() {
            Scene s = new Scene()
                    .step("The deposition cell separates polonium from bismuth: polonium plates itself onto copper on its own.")
                    .at(2, 1, 1).put("po_cell", 2, 1, 1);
            powered(s, "po_cell", "It runs on FE: 160 FE/t, 48 000 FE per cycle.");
            s.step("Nitrate solution in the top slot, a copper ingot in the bottom slot. One cycle takes about 15 seconds.")
                    .gui(poStd("depositioncellgui", "rc_m_podep")
                            .in(60, 27, "po_nitrate", "Input 1: bismuth-polonium nitrate")
                            .in(60, 49, "minecraft:copper_ingot", "Input 2: copper ingot")
                            .out(126, 37, "po_plated", 1, "Output: polonium-plated copper")
                            .note("160 FE/t, about 15 seconds.")
                            .cycle(3.4f));
            s.step("The plated copper goes to the vacuum sublimation furnace.")
                    .to("po_furnace", "po_plated", 1);
            return s;
        }

        private static Scene raElectrolyzerScene() {
            Scene s = new Scene()
                    .step("The radium electrolyzer runs a current through a radium solution. The metal gathers in the mercury, then it is cast into an ingot.")
                    .at(2, 1, 1).put("ra_electrolyzer", 2, 1, 1);
            powered(s, "ra_electrolyzer", "It uses 120 FE per tick while working (24 000 FE per ingot) and stores up to 20 000 FE: keep it plugged in.");
            s.step("Put raw radium ore in the input slot. One cycle takes 10 seconds and gives one radium ingot.")
                    .gui(std("radiumelectrolyzergui", "rc_m_raelec")
                            .in(66, 37, "pitch_ore", "Input: raw radium ore")
                            .out(126, 37, "ra_ingot", 1, "Output: radium ingot")
                            .note("120 FE/t, 10 seconds per ingot.")
                            .cycle(3.0f));
            s.step("Radium ingots make the radium armor and tools. At the smithing table, lead on both sides turns one into an isolated radium ingot.")
                    .to("minecraft:smithing_table", "ra_ingot", 1);
            return s;
        }

        private static Scene poFurnaceScene() {
            Scene s = new Scene()
                    .step("The vacuum sublimation furnace heats the plated copper: polonium evaporates and condenses as pure metal.")
                    .at(2, 1, 1).put("po_furnace", 2, 1, 1);
            powered(s, "po_furnace", "It is hungry: 320 FE/t, 64 000 FE per ingot. Keep a heavy battery next to it.");
            s.step("Plated copper in the input slot. After about 10 seconds you get a polonium ingot, and the copper ingot comes back in the second output.")
                    .gui(poStd("sublimationfurnacegui", "rc_m_posubl")
                            .in(60, 37, "po_plated", "Input: polonium-plated copper")
                            .out(126, 26, "po_ingot", 1, "Output 1: polonium ingot")
                            .out(126, 48, "minecraft:copper_ingot", 1, "Output 2: copper ingot (given back)")
                            .note("Both outputs need room for the machine to start.")
                            .cycle(3.0f));
            s.step("Polonium ingots make the polonium armor, tools and block. Discover every polonium technology to open the plutonium tier.")
                    .to("minecraft:barrel", "po_ingot", 1);
            return s;
        }

        // ---- Plutonium, fin de chaine (2026-12-23) ---------------------------------------
        private static Scene puPurifierScene() {
            Scene s = new Scene()
                    .step("The plutonium purifier cleans the nitrate that comes out of the reprocessing plant.")
                    .at(2, 1, 1).put("pu_purifier", 2, 1, 1);
            powered(s, "pu_purifier", "It runs on FE: 320 FE/t, 64 000 FE per cycle.");
            s.step("Plutonium nitrate in the input slot. After about 10 seconds you get a purified compound, and fission waste in the second output.")
                    .gui(poStd("plutoniumpurifiergui", "rc_m_pupuri")
                            .in(60, 37, "nitrate", "Input: plutonium nitrate")
                            .out(126, 26, "pu_purified", 1, "Output 1: purified plutonium compound")
                            .out(126, 48, "waste", 1, "Output 2: fission waste")
                            .note("Both outputs need room for the machine to start.")
                            .cycle(3.0f));
            s.step("The purified compound goes to the calcination furnace.")
                    .to("calcination", "pu_purified", 1);
            return s;
        }

        private static Scene moxFabScene() {
            Scene s = new Scene()
                    .step("The MOX fabricator recycles plutonium into fuel: it blends plutonium dioxide with uranium dioxide.")
                    .at(2, 1, 1).put("mox_fab", 2, 1, 1);
            powered(s, "mox_fab", "It runs on FE: 480 FE/t, 144 000 FE per cycle.");
            s.step("Plutonium dioxide in the top slot, uranium dioxide in the bottom slot. One cycle takes about 15 seconds.")
                    .gui(poStd("moxfabricatorgui", "rc_m_pumox")
                            .in(60, 27, "dioxide", "Input 1: plutonium dioxide")
                            .in(60, 49, "uo2", "Input 2: uranium dioxide")
                            .out(126, 37, "mox_pellet", 2, "Output: 2 MOX pellets")
                            .note("480 FE/t, about 15 seconds.")
                            .cycle(3.4f));
            s.step("3 pellets and 2 zirconium make a MOX fuel rod, which goes back into the reactor.")
                    .to("reactor", "mox", 1);
            return s;
        }

        private static Scene puFoundryScene() {
            Scene s = new Scene()
                    .step("The plutonium foundry is the last machine of the tech tree: it forges the endgame component into an ingot.")
                    .at(2, 1, 1).put("pu_foundry", 2, 1, 1);
            powered(s, "pu_foundry", "It is very hungry: 640 FE/t, 192 000 FE per ingot. Keep a heavy battery next to it.");
            s.step("Endgame component in the top slot, blaze powder in the bottom slot. One cycle takes about 15 seconds.")
                    .gui(poStd("plutoniumfoundrygui", "rc_m_pufound")
                            .in(60, 27, "pu_component", "Input 1: endgame plutonium component")
                            .in(60, 49, "minecraft:blaze_powder", "Input 2: blaze powder")
                            .out(126, 37, "pu_ingot", 1, "Output: plutonium-239 ingot")
                            .note("640 FE/t, about 15 seconds.")
                            .cycle(3.4f));
            s.step("Plutonium ingots are radioactive. Wear a hazmat suit when you carry them.")
                    .to("minecraft:barrel", "pu_ingot", 1);
            return s;
        }

        // ---- Plastics (UM-8) -------------------------------------------------------------
        private static Scene plExtractorScene() {
            Scene s = new Scene()
                    .step("The hot water extractor is the first plastics machine: it separates bitumen from oil sand, like the plants of the Athabasca oil sands.")
                    .at(2, 1, 1).put("pl_extractor", 2, 1, 1);
            powered(s, "pl_extractor", "It runs on FE: 40 FE/t, 8 000 FE per block of oil sand.");
            s.step("Oil sand in the input slot. About 10 seconds later the bitumen floats out, and the washed sand comes back in the second output.")
                    .gui(poStd("hotwaterextractorgui", "rc_m_plextract")
                            .in(60, 37, "pl_oilsand", "Input: oil sand")
                            .out(126, 26, "pl_bitumen", 1, "Output 1: bitumen")
                            .out(126, 48, "minecraft:sand", 1, "Output 2: clean sand")
                            .note("Both outputs need room for the machine to start.")
                            .cycle(3.0f));
            s.step("Next: refine the bitumen in the distillation column.")
                    .to("pl_column", "pl_bitumen", 1);
            return s;
        }

        private static Scene plColumnScene() {
            Scene s = new Scene()
                    .step("The distillation column boils bitumen and splits it by boiling point.")
                    .at(2, 1, 1).put("pl_column", 2, 1, 1);
            powered(s, "pl_column", "It uses 60 FE/t, 18 000 FE per bitumen.");
            s.step("Bitumen in the input. About 15 seconds later: light naphtha comes out on top, heavy residue at the bottom.")
                    .gui(poStd("distillationcolumngui", "rc_m_pldistill")
                            .in(60, 37, "pl_bitumen", "Input: bitumen")
                            .out(126, 26, "pl_naphtha", 1, "Output 1: naphtha")
                            .out(126, 48, "pl_residue", 1, "Output 2: heavy residue")
                            .note("Heavy residue + gravel + sand = asphalt (fast road).")
                            .cycle(3.4f));
            s.step("Naphtha goes to the steam cracker.")
                    .to("pl_cracker", "pl_naphtha", 1);
            return s;
        }

        private static Scene plCrackerScene() {
            Scene s = new Scene()
                    .step("The steam cracker heats naphtha with steam to about 850 C: the long molecules break into ethylene.")
                    .at(2, 1, 1).put("pl_cracker", 2, 1, 1);
            powered(s, "pl_cracker", "It is the hungriest plastics machine: 80 FE/t, 16 000 FE per canister.");
            s.step("Naphtha in the top slot, a water vial in the bottom slot (the steam). About 10 seconds per ethylene canister.")
                    .gui(poStd("steamcrackergui", "rc_m_plcrack")
                            .in(60, 27, "pl_naphtha", "Input 1: naphtha")
                            .in(60, 49, "water_vial", "Input 2: water vial (steam)")
                            .out(126, 37, "pl_ethylene", 1, "Output: ethylene canister")
                            .note("80 FE/t.")
                            .cycle(3.0f));
            s.step("Ethylene is the monomer: polymerize it into plastic.")
                    .to("pl_reactor", "pl_ethylene", 1);
            return s;
        }

        private static Scene plReactorScene() {
            Scene s = new Scene()
                    .step("The polymerization reactor links ethylene molecules into long polyethylene chains, with a Ziegler-Natta catalyst.")
                    .at(2, 1, 1).put("pl_reactor", 2, 1, 1);
            powered(s, "pl_reactor", "It uses 60 FE/t, 18 000 FE per batch.");
            s.step("Ethylene in the top slot, catalyst in the bottom slot. About 15 seconds later you get 4 polyethylene pellets.")
                    .gui(poStd("polymerizationreactorgui", "rc_m_plpoly")
                            .in(60, 27, "pl_ethylene", "Input 1: ethylene canister")
                            .in(60, 49, "pl_catalyst", "Input 2: Ziegler-Natta catalyst")
                            .out(126, 37, "pl_pellets", 4, "Output: 4 polyethylene pellets")
                            .note("Catalyst: iron ingot + redstone + quartz + coal.")
                            .cycle(3.2f));
            s.step("Melt the pellets in a furnace to get plastic sheets: hazmat suit, Geiger counter and plastic blocks.")
                    .to("minecraft:furnace", "pl_pellets", 1);
            return s;
        }

        // ---- Stockage et autocraft (2026-12-17) ---------------------------------------------
        // Pas de texture de GUI (les interfaces du stockage sont dessinees par le code) : installation 3D + explications.
        // Disposition commune : controleur (2,1,1) alimente, lecteur (3,1,1), terminal (1,1,1).
        private static Scene stBase(Scene s, String text) {
            powered(s, "st_controller", text);
            return s;
        }

        private static Scene stNetworkScene() {
            Scene s = new Scene()
                    .step("The storage controller is the heart of the network. Every storage block linked to it shares the same items and fluids.")
                    .at(2, 1, 1).put("st_controller", 2, 1, 1);
            stBase(s, "Power it with a wire at 120 V: 8 FE/t, plus 4 to 8 per bus, terminal and assembler. Without power the whole network goes offline.");
            s.step("Storage blocks connect when they touch, or through storage cables. Storage cables only carry the network, not FE.")
                    .at(3, 1, 0).put("dc_cabinet", 3, 1, 1, 0.1f).put("st_cable", 3, 1, 0, 0.3f).put("st_cable", 4, 1, 0, 0.45f);
            s.step("The server cabinet holds the storage cells, up to 12 cells and modules. Right-click it and put them in. Lights: green empty, blue in use, orange no room for new types, red full, blinking red failed.")
                    .at(3, 1, 1).flow("item_cell_1k", 2, 4.2f, 1.6f, 2.4f, 3.6f, 1.6f, 1.6f, 3.5f, 1.4f, 1.5f);
            s.step("Item cells 1k, 4k, 16k and 64k count bytes: up to 63 item types each. Fluid cells 1k to 16k hold up to 5 fluids: their own guide shows how to fill them. Several cabinets add their space together.")
                    .at(3, 1, 1).flow("fluid_cell_1k", 1, 4.2f, 1.6f, 2.4f, 3.6f, 1.6f, 1.6f, 3.5f, 1.4f, 1.5f);
            s.step("A cabinet has no plug: a power distribution unit on the same network feeds the controller, every cabinet and every compute rack within 32 blocks. Wire it at 2,400 V.")
                    .at(4, 1, 1).put("dc_pdu", 4, 1, 1, 0.1f);
            s.step("Add a storage terminal to see and use everything (see its own guide). The network tool shows the status, energy and space of a network.")
                    .at(1, 1, 1).put("st_terminal", 1, 1, 1, 0.1f);
            return s;
        }

        /** 2026-12-29 (demande de Frivolus) : comment mettre un liquide dans le reseau. */
        private static Scene stFluidScene() {
            Scene s = new Scene()
                    .step("Liquids need a fluid cell. Right-click a fluid cabinet and put the fluid cell in it: it has the power supply and the cable of a server cabinet. Without one, the network refuses every liquid.")
                    .at(3, 1, 1).put("st_controller", 2, 1, 1).put("dc_fluid", 3, 1, 1).put("st_terminal", 1, 1, 1).flow("fluid_cell_1k", 1, 4.2f, 1.6f, 2.4f, 3.6f, 1.6f, 1.6f, 3.5f, 1.4f, 1.5f);
            s.step("By hand: open the terminal and shift-click a full bucket, or hold it and click the list. The liquid goes in and the empty bucket comes back.")
                    .at(1, 1, 1).flow("minecraft:water_bucket", 1, 0.4f, 1.6f, 3.2f, 1.5f, 1.8f, 1.5f);
            s.step("By itself: put an import bus on the network, with its mouth against water, lava, a tank or a water pump. It sucks 2 buckets per second.")
                    .at(2, 1, 2).put("import_bus", 2, 1, 2, 0.1f).put("waterpump", 2, 1, 3, 0.25f).flow("minecraft:water_bucket", 2, 2.5f, 1.6f, 3.5f, 2.5f, 1.6f, 2.5f, 2.5f, 1.6f, 1.5f);
            s.step("Still water never runs out. Lava and other liquids do: the bus takes the block away.").at(2, 1, 3);
            s.step("To take a liquid back: click it in the terminal with an empty bucket, or give an export bus a filter with a full bucket. It fills the tank or the machine in front of it.")
                    .at(1, 1, 1).put("export_bus", 2, 2, 1, 0.1f);
            return s;
        }

        private static Scene windScene() {
            Scene s = new Scene().step("The wind turbine is built in three parts. First the base, on solid ground.").at(2, 1, 2).put("wind", 2, 1, 2, 0.1f);
            s.step("Then the masts, straight on top: 3 at least, 12 at most.").at(2, 3, 2).put("wd_mast", 2, 2, 2, 0.1f).put("wd_mast", 2, 3, 2, 0.35f).put("wd_mast", 2, 4, 2, 0.6f);
            s.step("Last, the rotor. Its blades are 4 blocks long: leave room around it.").at(2, 5, 2).put("wd_rotor", 2, 5, 2, 0.1f);
            s.step("The current leaves from the base, at 120 V: hang a copper wire on it.").at(2, 1, 2).put("battery", 4, 1, 2, 0.1f).cable(2, 1, 2, 4, 1, 2);
            s.step("Every mast counts, and so do the open sky, bad weather and altitude. Right-click any part: it tells you what it gives, or what is missing.").at(2, 4, 2);
            return s;
        }

        private static Scene shrineScene() {
            Scene s = new Scene().step("Every boss waits in the radioactive wasteland. Build a Wasteland gate, strike it with the igniter, and walk through it.").at(2, 1, 2).put("mb_gate", 2, 1, 2, 0.1f);
            s.step("Over there, hold the summoning item of the boss and right click: a trail of light flies toward its shrine, with the distance and the direction.").at(2, 1, 2).flow("fusion_beacon", 1, 0.5f, 2.4f, 0.5f, 2.5f, 2.6f, 2.5f, 4.5f, 2.4f, 4.5f);
            s.step("Every boss has its own shrine, and its own altar in the middle. The item the altar waits for floats above it.").at(3, 1, 3).put("altar_donar", 3, 1, 3, 0.1f);
            s.step("Set the item on the altar. Everyone in the circle leaves with you for the fight. If you lose, the item comes back.").at(3, 1, 3).flow("fusion_beacon", 1, 1.5f, 1.8f, 1.5f, 2.5f, 2.4f, 2.5f, 3.5f, 2.3f, 3.5f);
            return s;
        }

        private static Scene stTerminalScene() {
            Scene s = new Scene()
                    .step("The storage terminal is the window on the network: every item and fluid of every cell, in one list.")
                    .at(1, 1, 1).put("st_controller", 2, 1, 1).put("dc_cabinet", 3, 1, 1).put("st_terminal", 1, 1, 1, 0.2f);
            s.step("Left side: left-click takes a stack, right-click half, shift-click sends it to your inventory. Click with an item in hand to store it. Empty bucket on a fluid: 1000 mB.")
                    .at(1, 1, 1).flow("minecraft:iron_ingot", 2, 1.5f, 1.6f, 1.5f, 1.2f, 2.2f, 2.4f, 0.6f, 1.6f, 3.4f);
            s.step("Search by name, @mod or #tag. The sort button switches between name, count and mod. Store inventory sends your whole inventory (not the hotbar) to the network.")
                    .at(1, 1, 1);
            s.step("Right side: a crafting table that works with the network. Put items from the list in the 3x3 grid and take the result. Each used ingredient is refilled from the network.")
                    .at(1, 1, 1).flow("minecraft:oak_planks", 1, 1.5f, 1.6f, 1.5f, 1.4f, 2.4f, 2.2f).flow("minecraft:stick", 1, 1.4f, 2.4f, 2.2f, 0.6f, 1.6f, 3.4f);
            s.step(UraniumKeys.text("Shift-click the result to craft a whole stack in one go. Hold {grid} and click an item (or search a name and click a blue-corner item) to place its recipe with ingredients from the network. Clear puts the grid back."))
                    .at(1, 1, 1);
            s.step(UraniumKeys.text("With crafting assemblers and encoded patterns, orange-corner items can be autocrafted: set the amount on the right, hold {craft} and click them. Messages show in the terminal, not in the chat."))
                    .at(2, 2, 1).put("st_assembler", 2, 2, 1, 0.2f);
            return s;
        }

        private static Scene stBusScene() {
            Scene s = new Scene()
                    .step("Buses link the network to normal containers. They face the container they work on.")
                    .at(2, 1, 1).put("st_controller", 2, 1, 1).put("dc_cabinet", 3, 1, 1)
                    .put("import_bus", 1, 1, 1, 0.2f).put("minecraft:barrel", 0, 1, 1, 0.35f);
            s.step("Import bus: pulls the items of the container into the network, a few at a time. Put it on a furnace or a machine output to collect its products.")
                    .at(1, 1, 1).flow("minecraft:iron_ingot", 2, 0.5f, 1.6f, 1.5f, 1.5f, 1.6f, 1.5f, 2.5f, 1.6f, 1.5f);
            s.step("Export bus: pushes the item set in its filter from the network into the container. Good to feed machines automatically. Both buses work with liquids too, if the network has a fluid cell.")
                    .at(2, 1, 3).put("export_bus", 2, 1, 2, 0.1f).put("minecraft:barrel", 2, 1, 3, 0.25f)
                    .flow("minecraft:coal", 2, 2.5f, 1.6f, 1.5f, 2.5f, 1.6f, 2.5f, 2.5f, 1.6f, 3.5f);
            s.step("Storage bus: the container's content becomes part of the network, as if it were a cell. Useful for a big chest or a barrel wall.")
                    .at(3, 1, 0).put("storage_bus", 3, 1, 0, 0.1f).put("minecraft:barrel", 4, 1, 0, 0.25f);
            s.step("Right-click a bus: 9 filter slots (click with an item to set, empty-handed to clear), whitelist or blacklist, and a priority from -9 to 9. Higher priority is filled and used first.")
                    .at(1, 1, 1);
            return s;
        }

        private static Scene stWorkbenchScene() {
            Scene s = new Scene()
                    .step("The cell workbench sets up a storage cell. It is not part of the network: place it anywhere.")
                    .at(2, 1, 1).put("st_workbench", 2, 1, 1);
            s.step("Put a cell in the left slot. The 18 ghost slots are its partition: click with an item to allow only that type in the cell. From cell copies what the cell already holds.")
                    .at(2, 1, 1).flow("item_cell_4k", 1, 0.5f, 1.6f, 1.5f, 1.5f, 1.6f, 1.5f, 2.3f, 1.5f, 1.5f);
            s.step("Equal puts an equal distribution card in the cell: every partition type gets the same space. Void puts an overflow card: extra items of the partition are destroyed when the cell is full. Both use a card from your inventory.")
                    .at(2, 1, 1).flow("equal_distribution_card", 1, 0.5f, 1.6f, 1.5f, 2.3f, 1.5f, 1.5f)
                    .flow("overflow_card", 1, 4.5f, 1.6f, 1.5f, 2.7f, 1.5f, 1.5f);
            return s;
        }

        private static Scene stWirelessScene() {
            Scene s = new Scene()
                    .step("The wireless access point lets a wireless terminal reach the network from a distance.")
                    .at(2, 1, 1).put("st_controller", 2, 1, 1).put("dc_cabinet", 3, 1, 1).put("wireless_access_point", 2, 2, 1, 0.2f);
            s.step("Right-click the access point with the wireless terminal to link it. Then right-click in the air anywhere in range to open the terminal.")
                    .at(2, 2, 1).flow("wireless_terminal", 1, 0.5f, 2.2f, 2.5f, 1.5f, 2.6f, 1.8f, 2.4f, 2.6f, 1.5f);
            s.step("Base range: 32 blocks. Range cards (right-click with them) add 16 to 512 blocks each, 4 cards at most. An interdimensional module removes every limit, even between dimensions. Sneak-right-click empty-handed to take them back.")
                    .at(2, 2, 1).flow("range_card", 3, 4.5f, 2.2f, 2.5f, 3.5f, 2.6f, 1.8f, 2.6f, 2.6f, 1.5f);
            return s;
        }

        private static Scene stEncoderScene() {
            Scene s = new Scene()
                    .step("Autocraft starts with patterns. A blank pattern stores one crafting table recipe once it is encoded.")
                    .at(2, 1, 1).put("st_encoder", 2, 1, 1).flow("blank_pattern", 1, 0.5f, 1.6f, 1.5f, 1.5f, 1.6f, 1.5f, 2.3f, 1.5f, 1.5f);
            s.step("Open the pattern encoder. In the 3x3 ghost grid on the left, click with an item to place a copy (nothing is used). The middle slot shows the result if the recipe is valid.")
                    .at(2, 1, 1);
            s.step("Put a blank pattern in the top right slot and press Encode: the encoded pattern comes out in the bottom right slot. Its tooltip shows the result and the ingredients.")
                    .at(2, 1, 1).flow("encoded_pattern", 1, 2.5f, 1.6f, 1.5f, 3.4f, 1.8f, 2.4f, 4.2f, 1.6f, 3.2f);
            s.step("Load copies the recipe of an encoded pattern back into the grid to change it; Clear empties the grid. Then put the patterns in a crafting assembler.")
                    .at(3, 1, 2).put("st_assembler", 3, 1, 2, 0.2f);
            return s;
        }

        private static Scene stAssemblerScene() {
            Scene s = new Scene()
                    .step("The crafting assembler joins the storage network and holds 9 encoded patterns. Each assembler is one more worker.")
                    .at(3, 1, 1).put("st_controller", 2, 1, 1).put("dc_cabinet", 1, 1, 1).put("st_assembler", 3, 1, 1, 0.2f).put("st_terminal", 2, 2, 1, 0.3f);
            s.step("Put encoded patterns in it. In the storage terminal, the items of the patterns get an orange corner, even when you have none.")
                    .at(3, 1, 1).flow("encoded_pattern", 3, 4.5f, 1.8f, 2.5f, 3.5f, 1.6f, 1.5f);
            s.step(UraniumKeys.text("Set the amount on the right of the terminal, hold {craft} and click (or middle-click) an orange item. Sub-crafts are planned too: a stick pattern uses the plank pattern if you only have logs."))
                    .at(2, 2, 1).flow("minecraft:oak_log", 2, 1.5f, 1.6f, 1.5f, 3.5f, 1.6f, 1.5f).flow("minecraft:stick", 2, 3.5f, 1.6f, 1.5f, 1.5f, 1.6f, 1.5f);
            s.step("Speed: one step per assembler every half second (8 at most). Compute racks with a CPU count as assemblers and hold patterns too. Energy: 40 FE per step from the controller. If something is missing, the terminal says what and how much; nothing is lost.")
                    .at(3, 1, 1);
            return s;
        }

        private static Scene shaperScene() {
            Scene s = new Scene()
                    .step("The Shaper is a 5x5 crafting machine. The machines, pipes and solar panels of the mod are made in it, not in a crafting table.")
                    .at(2, 1, 1).put("shaper", 2, 1, 1);
            s.step("First power: right-click it with coal or charcoal in hand. Each piece gives 1600 FE, up to 20 000 FE. Sneak to feed the whole stack.")
                    .at(2, 1, 1).flow("minecraft:coal", 2, 0.2f, 1.4f, 1f, 1.1f, 2.1f, 1f, 2f, 1.3f, 1f);
            GuiSpec gs = new GuiSpec("shapergui", 200, 212, 120).over("rc_m_shaper", 0, 1, 198, 118).view(1, 2, 197, 118)
                    .energy(10, 21).arrow(128, 57).cycle(3.2f);
            for (ShaperLogic.Shape sh : ShaperLogic.shapes()) {
                if (!"uranium:coolantpipe".equals(sh.output())) continue;
                boolean first = true;
                for (int i = 0; i < sh.cells().length; i++) {
                    if (sh.cells()[i] == null) continue;
                    gs.slots.add(new GSlot(37 + (i % 5) * 18, 23 + (i / 5) * 18, sh.cells()[i], 1, false, first ? "Ingredients: exact pattern" : null, 1f));
                    first = false;
                }
                gs.out(172, 59, "uranium:coolantpipe", sh.count(), "Output: " + sh.count() + " coolant pipes");
            }
            gs.note("Empty cells of the pattern must stay empty. Mirrored works too.");
            gs.note("The Recipes button shows every pattern.");
            s.step("Right-click it empty-handed. Lay out the pattern in the 5x5 grid: it uses FE while the arrow fills, then the result comes out on the right.").gui(gs);
            powered(s, "shaper", "Later, connect it to your power network: it then refills on its own. A wind turbine or a solar panel is enough.");
            s.step("Small parts (plates, gears, coils, motors) are made in a normal crafting table. Click an ingredient in any recipe to see how to make it.")
                    .to("minecraft:crafting_table", "uranium:steel_gear", 1);
            return s;
        }

        // ---------- grandes machines : une couche de blocs, dessinee comme un plan (une ligne par rang, du devant vers le fond) ----------
        private static String block(char c) {
            return switch (c) {
                case 'T' -> "turbine_casing"; case 'G' -> "turbine_glass"; case 'R' -> "turbine_rotor"; case 'I' -> "turbine_inlet"; case 'W' -> "turbine_condenser"; case 'Q' -> "turbine_power_port";
                case 'C' -> "industrial_casing"; case 'P' -> "machine_port"; case 'D' -> "decay_core"; case 'S' -> "cascade_rotor"; case 'A' -> "arc_electrode"; case 'd' -> "steam_duct";
                case '1' -> "vault_controller"; case '2' -> "cascade_controller"; case '3' -> "foundry_controller"; case '4' -> "turbine_controller";
                case 'B' -> "reinforcedconcrete"; case 'K' -> "reactor_casing"; case 'F' -> "fuel_channel"; case 'V' -> "control_rod_drive"; case '5' -> "reactor";
                default -> null;
            };
        }

        /** Pose une couche a la hauteur y ; « . » = rien ici. Les blocs tombent l'un apres l'autre. */
        private static Scene slab(Scene s, int y, String... rows) {
            int k = 0;
            for (Obj o : s.objs) if (o.step == s.steps.size() - 1) k++;
            for (int z = 0; z < rows.length; z++) for (int x = 0; x < rows[z].length(); x++) {
                String b = block(rows[z].charAt(x));
                if (b != null) s.put(b, x, y, z, 0.07f * k++);
            }
            return s;
        }

        private static GuiSpec big(String over) { return new GuiSpec("crushergui", 176, 166, 82).over(over, -1, 0, 176, 176).energy(7, 20).arrow(85, 28); }

        private static Scene turbineScene() {
            Scene s = new Scene().step("The steam turbine turns reactor steam into about 1 900 FE/t. It is 3 wide, 3 high and 5 long. Start with the controller, in the center of the front face.").at(1, 2, 0);
            slab(s, 2, ".4.");
            slab(s.step("Lay the floor: 3 x 5 turbine casings, under the controller and behind it.").at(1, 1, 2), 1, "TTT", "TTT", "TTT", "TTT", "TTT");
            slab(s.step("Three rotors in a line behind the controller, then the steam inlet in the middle of the back face.").at(1, 2, 3), 2, "...", ".R.", ".R.", ".R.", ".I.");
            slab(s.step("Now the sides. Turbine glass can replace any casing: here it keeps the rotors in sight.").at(0, 2, 2), 2, "T.T", "G.G", "G.G", "G.G", "...");
            slab(s.step("In place of two casings: a condenser, which needs water, and a power port, where the energy comes out. Without water the turbine runs at 35%.").at(2, 2, 4), 2, "...", "...", "...", "...", "W.Q");
            slab(s.step("Close the roof. A bell rings: the turbine is complete. If it stays silent, right-click the controller: it names the missing block and marks its place.").at(1, 3, 2), 3, "TTT", "TTT", "TTT", "TTT", "TTT");
            s.step("Link the steam inlet to the reactor with steam ducts, up to 256 of them. Any side of the reactor will do.").at(1, 2, 6).put("steam_duct", 1, 2, 5, 0.1f).put("steam_duct", 1, 2, 6, 0.3f).put("reactor_casing", 1, 2, 7, 0.5f)
                    .flow("minecraft:white_wool", 3, 1f, 2.1f, 7f, 1f, 2.1f, 4f);
            s.step("Last links: a water pump and coolant pipes to the condenser, high voltage wire from the power port to a transformer.").at(3, 2, 4)
                    .put("waterpump", -2, 2, 4, 0.1f).pipe(-2, 2, 4, 0, 2, 4).cable(2, 2, 4, 4, 2, 4).put("battery", 4, 2, 4, 0.5f);
            return s.step("One reactor feeds one turbine, even with MOX fuel. If the network is full, the turbine waits and the steam stays in the reactor.").at(1, 2, 2);
        }

        private static Scene vaultScene() {
            Scene s = new Scene().step("The Decay Vault is a 3 x 3 x 3 generator that eats nuclear waste. The controller goes in the center of the front face.").at(1, 2, 0);
            slab(s, 2, ".1.");
            slab(s.step("Floor: nine industrial casings.").at(1, 1, 1), 1, "CCC", "CCC", "CCC");
            slab(s.step("The decay core goes in the exact center, right behind the controller.").at(1, 2, 1), 2, "...", ".D.", "...");
            slab(s.step("Close the sides with casings or turbine glass. In place of one casing, put a turbine power port: the current comes out there.").at(2, 2, 1), 2, "C.C", "G.Q", "CGC");
            slab(s.step("Nine casings on top and the bell rings. If something is missing, right-click the controller: it lists the blocks and marks the first one.").at(1, 3, 1), 3, "CCC", "CCC", "CCC");
            s.step("A high voltage wire on the power port carries the energy away.").at(4, 2, 1).cable(2, 2, 1, 4, 2, 1).put("battery", 4, 2, 1, 0.4f);
            s.step("Open the controller. A spent fuel rod gives 320 FE/t for 5 minutes, fission waste 160 FE/t for 2 minutes, vitrified waste 200 FE/t for 5 minutes.")
                    .gui(big("rc_m_vault").in(66, 37, "spentfuelrod", "Input: spent rod, fission waste or vitrified waste").out(126, 37, "lingotdeplomb", 1, "Output: lead, the end of the decay chain").note("Spent rods also make plutonium: choose what you need.").note("When the ports are full, the vault waits. Nothing is lost.").cycle(3f));
            return s.step("It never stops, day or night, and needs no water. Hoppers against the controller fill it and take the lead out.").at(1, 2, 0);
        }

        private static Scene cascadeScene() {
            Scene s = new Scene().step("The Enrichment Cascade is 3 wide, 4 high and 3 deep. The controller is on the front face, one block above the ground.").at(1, 2, 0);
            slab(s, 2, ".2.");
            slab(s.step("Floor: nine industrial casings.").at(1, 1, 1), 1, "CCC", "CCC", "CCC");
            slab(slab(s.step("Two cascade rotors, one on the other, in the middle.").at(1, 3, 1), 2, "...", ".S.", "..."), 3, "...", ".S.", "...");
            slab(slab(s.step("Walls on two levels. Glass shows the rotors. One casing becomes a machine energy port.").at(2, 2, 1), 2, "C.C", "G.P", "CCC"), 3, "CGC", "G.G", "CCC");
            slab(s.step("Nine casings on top. The bell rings, the screen of the controller lights up.").at(1, 4, 1), 4, "CCC", "CCC", "CCC");
            s.step("Feed the port at 2,400 V: 60 FE/t while it works. A transformer makes that voltage.").at(4, 2, 1).put("battery", 4, 2, 1, 0.1f).cable(4, 2, 1, 2, 2, 1);
            s.step("Insert uranium hexafluoride. One out of two comes out enriched, against one out of five in a single centrifuge. Depleted uranium always comes with it.")
                    .gui(big("rc_m_cascade").in(66, 37, "hexa", "Input: uranium hexafluoride").outChance(126, 26, "enriched", 1, 0.5f, "Enriched uranium (50%)").out(126, 48, "depleted", 1, "Depleted uranium").note("Cycle: 8 seconds, 9 600 FE.").cycle(2.6f));
            return s.step("Hoppers against the controller fill it and empty it. Right-click it at any time: if a block is missing, it says which one.").at(1, 2, 0);
        }

        private static Scene foundryScene() {
            Scene s = new Scene().step("The Arc Foundry is 5 wide, 4 high and 3 deep. The controller is in the middle of the front face, one block above the ground.").at(2, 2, 0);
            slab(s, 2, "..3..");
            slab(s.step("Floor: fifteen industrial casings.").at(2, 1, 1), 1, "CCCCC", "CCCCC", "CCCCC");
            slab(slab(s.step("Back and side walls. Leave the three blocks in the middle empty: the metal melts there.").at(2, 2, 1), 2, ".....", "C...P", "CCCCC"), 3, ".....", "C...C", "CCCCC");
            slab(s.step("Three arc electrodes in a row, above the empty space.").at(2, 3, 1), 3, ".....", ".AAA.", ".....");
            slab(slab(s.step("Front wall: casings, or turbine glass to watch the arc.").at(2, 3, 0), 2, "CG.GC"), 3, "CGGGC");
            slab(s.step("Fifteen casings on top, and the foundry is complete. One of the casings must be a machine energy port: here, on the right.").at(2, 4, 1), 4, "CCCCC", "CCCCC", "CCCCC");
            s.step("It is hungry: 90 to 200 FE/t. Link the port to a strong 2,400 V line.").at(6, 2, 1).put("battery", 6, 2, 1, 0.1f).cable(6, 2, 1, 4, 2, 1);
            s.step("4 iron ingots and 1 coal make 6 steel, instead of 4 at a crafting table. Raw iron works too, and rusted metal from the ruins becomes steel again.")
                    .gui(big("rc_m_foundry").in(66, 26, "minecraft:iron_ingot", "Metal: iron, raw iron, rusted metal or steel").in(66, 48, "minecraft:coal", "Additive: coal, or a thorium ingot").out(126, 37, "steel", 6, "Steel, or ordnance steel").note("3 steel + 1 thorium ingot = 4 ordnance steel.").note("Cycle: 6 to 12 seconds.").cycle(2.8f));
            return s.step("Hoppers against the controller fill it and empty it. Right-click it: if a block is missing, or if the space under the electrodes is not empty, it says so.").at(2, 2, 0);
        }

        private static Scene benchScene() {
            Scene s = new Scene().step("The gunsmith bench makes every weapon, its ammunition, its attachments and its paint. It needs no energy.").at(1, 1, 1).put("gunsmith_bench", 1, 1, 1);
            GuiSpec gs = new GuiSpec("gunsmith_gui", 330, 204, 204).view(2, 2, 328, 202).cycle(3f);
            gs.titled = true;
            gs.out(158, 32, "ak47", 1, "The weapon").in(154, 90, "receiver", "Ingredients, taken from your inventory").in(154, 107, "rifled_barrel", "Green: you have enough. Red: you do not.").in(154, 124, "steel_plate", "Click any ingredient in the tech tree to see how to make it");
            gs.btn(154, 174, 74, 16, "Craft", "Makes one").btn(234, 174, 74, 16, "Craft 5", "Makes several at once").note("Tabs: weapons, ammo, attachments, materials, paint kits.");
            s.step("Pick a tab, then an item. The bench takes the ingredients straight from your inventory.").gui(gs);
            s.step("Weapons need three parts: ordnance steel hardened with thorium, a rifled barrel and a receiver. Make them first, in the Materials tab.").at(1, 1, 1)
                    .flow("ordnance_steel", 2, 3f, 1.6f, 1f, 1f, 1.9f, 1f).flow("rifled_barrel", 2, 1f, 1.6f, 3f, 1f, 1.9f, 1f);
            s.step(UraniumKeys.text("With a weapon in hand, press {attach} to fit an optic, a muzzle, a magazine, a grip, a stock, a module or a paint kit. Press {inspect} to look at it.")).at(1, 1, 1).flow("marksman_scope", 1, 3f, 1.6f, 1f, 1f, 1.9f, 1f);
            return s.step("The mini-bosses of the Wasteland each drop a part found nowhere else. Bring it here to make their weapon.").at(1, 1, 1).flow("warden_rotor", 1, 3f, 1.6f, 1f, 1f, 1.9f, 1f).flow("vitrified_lens", 1, 1f, 1.6f, 3f, 1f, 1.9f, 1f);
        }

        private static Scene crusherScene() {
            Scene s = new Scene()
                    .step("The crusher grinds ores into smaller pieces. Place it anywhere: it is the first machine of the uranium chain.")
                    .at(2, 1, 1).put("crusher", 2, 1, 1);
            powered(s, "crusher", "It runs on FE (Forge Energy). Stretch a wire from the terminal of a solar panel (up to 16 FE/t by day) to its own, and link a heavy battery for the night.");
            s.step("Right-click it to open its interface. Put the ore in the input slot: the arrow fills in 1 second and the result appears on the right.")
                    .gui(std("crushergui", "rc_m_crush")
                            .in(66, 37, "rawuranium", "Input: raw uranium ore (or deepslate)")
                            .out(126, 37, "crushed", 2, "Output: 2 crushed uranium")
                            .note("Energy buffer: the machine only works while it has FE stored.")
                            .note("Cycle: 1 second per ore.")
                            .cycle(1.6f));
            s.step("Pitchblende can be crushed too: about one time out of two it gives pitchblende powder, otherwise nothing. The powder goes to the mineral separator.")
                    .gui(std("crushergui", "rc_m_crush")
                            .in(66, 37, "penchblende", "Input: pitchblende")
                            .outChance(126, 37, "powder", 1, 0.5f, "Output: pitchblende powder (~50%)")
                            .note("The ore is used even when nothing comes out.")
                            .cycle(1.6f));
            s.step("Crushed uranium + sulfuric acid gives yellowcake. Crushing also heats the machine a little: leave it room to cool down.")
                    .to("minecraft:barrel", "crushed", 2);
            return s;
        }

        private static Scene centrifugeScene() {
            Scene s = new Scene()
                    .step("The centrifuge separates uranium isotopes. It is a heavy consumer: plan a good power network before building it.")
                    .at(2, 1, 1).put("centrifuge", 2, 1, 1);
            powered(s, "centrifuge", "It starts only with at least 2000 FE stored, and every cycle drains 2 000 FE. A heavy battery next to it is strongly advised.");
            s.step("Open it and insert uranium hexafluoride (yellowcake + fluor, made in a brewing stand). One cycle takes 2 seconds.")
                    .gui(std("centrifugegui", "rc_m_centri")
                            .in(66, 37, "hexa", "Input: uranium hexafluoride")
                            .outChance(126, 27, "enriched", 1, 0.2f, "Output: enriched uranium (20%)")
                            .out(126, 49, "depleted", 1, "Output: depleted uranium (every cycle)")
                            .note("Needs 2000 FE stored to start, uses 2 000 FE per cycle.")
                            .note("Cycle: 2 seconds per hexafluoride.")
                            .cycle(2.4f));
            s.step("Every cycle gives depleted uranium; one cycle in five also gives enriched uranium. Enriched uranium makes pellets and fuel rods, depleted uranium makes tools and armor.")
                    .at(2, 1, 1)
                    .to("minecraft:barrel", "depleted", 2).put("minecraft:barrel", 5, 1, 0, 0.25f)
                    .flow("enriched", 1, 2f, 1.1f, 1f, 3.5f, 2.2f, 0.5f, 5f, 1.1f, 0f);
            return s;
        }

        private static Scene splitterScene() {
            Scene s = new Scene()
                    .step("The mineral separator washes pitchblende powder and splits it into a concentrate and a rocky residue.")
                    .at(2, 1, 1).put("splitter", 2, 1, 1);
            powered(s, "splitter", "It uses 80 FE per tick while working (8 000 FE per cycle).");
            cooled(s, "It also needs water: connect a water pump with coolant pipes. The pipes fill the machine on their own.");
            s.step("Open it: put the powder in the input. The three gauges on the left show energy, heat and water. One cycle takes 5 seconds.")
                    .gui(std("splittergui", "rc_m_split").heat(25, 20).water(43, 20)
                            .in(66, 37, "powder", "Input: pitchblende powder")
                            .out(126, 27, "conc", 1, "Output: pitchblende concentrate")
                            .out(126, 49, "rock", 1, "Output: rocky residue")
                            .note("Gauges: energy (80 FE/t), heat and water.")
                            .note("Cycle: 5 seconds.")
                            .cycle(3.0f));
            s.step("The concentrate goes to the industrial processing unit. The rocky residue is mining waste (slightly radioactive).")
                    .to("closed", "conc", 1);
            return s;
        }

        private static Scene cipuScene() {
            Scene s = new Scene()
                    .step("The industrial processing unit refines materials for the radium branch and the electronics.")
                    .at(2, 1, 1).put("closed", 2, 1, 1);
            powered(s, "closed", "It needs 100 FE per tick while working (8 000 FE per cycle).");
            s.step("Pitchblende concentrate becomes radiferous concentrate. One cycle takes 4 seconds.")
                    .gui(std("cipugui", "rc_m_cipu")
                            .in(66, 37, "conc", "Input: pitchblende concentrate")
                            .out(126, 37, "radiferous_conc", 1, "Output: radiferous concentrate")
                            .note("100 FE/t, 4 seconds per item.")
                            .cycle(2.6f));
            s.step("It also turns sand into silicon, used for memory and processors.")
                    .gui(std("cipugui", "rc_m_cipu")
                            .in(66, 37, "minecraft:sand", "Input: sand")
                            .out(126, 37, "silicon", 1, "Output: silicon")
                            .note("Same cost: 100 FE/t, 4 seconds.")
                            .cycle(2.6f));
            s.step("At the end of the radium branch, it opens validated capsules and gives raw radium ore.")
                    .gui(std("cipugui", "rc_m_cipu")
                            .in(66, 37, "valid_capsule", "Input: validated capsule")
                            .out(126, 37, "pitch_ore", 1, "Output: raw radium ore")
                            .note("Same cost: 100 FE/t, 4 seconds.")
                            .cycle(2.6f));
            s.step("Heat a water vial in a furnace to sterilize it, then dissolve the radiferous concentrate in it (brewing stand) to feed the crystallizer.")
                    .to("minecraft:brewing_stand", "radiferous_conc", 1);
            return s;
        }

        private static Scene crystallizerScene() {
            Scene s = new Scene()
                    .step("The crystallizer grows radiferous crystals from a liquid concentrate.")
                    .at(2, 1, 1).put("crystallizer", 2, 1, 1);
            powered(s, "crystallizer", "It needs 100 FE per tick while working (12 000 FE per cycle).");
            s.step("Open it: crystallizer base in the top slot, liquified radiferous concentrate in the bottom slot. One cycle takes 6 seconds.")
                    .gui(std("crystallizergui", "rc_m_xtal").over("rc_m_xtal", 0, 1, 176, 176)
                            .in(60, 27, "crystal_base", "Input 1: crystallizer base")
                            .in(60, 49, "liquified_conc", "Input 2: liquified radiferous concentrate")
                            .out(126, 37, "radiferous_crystal", 1, "Output: radiferous crystal")
                            .note("100 FE/t, 6 seconds per crystal. Each cycle uses one of each input.")
                            .cycle(3.2f));
            s.step("The crystal goes to the encapsulating unit, then to the XRF analyser.")
                    .to("encapsulating", "radiferous_crystal", 1);
            return s;
        }

        private static Scene encapScene() {
            Scene s = new Scene()
                    .step("The encapsulating unit seals a radiferous crystal inside a capsule so it can be analysed safely.")
                    .at(2, 1, 1).put("encapsulating", 2, 1, 1);
            powered(s, "encapsulating", "It uses 120 FE per tick while working (12 000 FE per capsule) and stores up to 20 000 FE.");
            s.step("Open it: empty capsule in the top slot, radiferous crystal in the bottom slot. One capsule takes 5 seconds.")
                    .gui(std("encapsulatingunitgui", "rc_m_encap").over("rc_m_encap", 0, 1, 176, 166)
                            .in(60, 27, "empty_capsule", "Input 1: empty capsule")
                            .in(60, 49, "radiferous_crystal", "Input 2: radiferous crystal")
                            .out(126, 37, "rdiderous_capsule", 1, "Output: radiferous capsule")
                            .note("120 FE/t, 5 seconds per capsule.")
                            .cycle(3.0f));
            s.step("The sealed capsule is not analysed yet: send it to the XRF analyser.")
                    .to("xrf", "rdiderous_capsule", 1);
            return s;
        }

        private static Scene xrfScene() {
            Scene s = new Scene()
                    .step("The XRF analyser checks radiferous capsules with X-ray fluorescence.")
                    .at(2, 1, 1).put("xrf", 2, 1, 1);
            powered(s, "xrf", "It uses 120 FE per tick while working (12 000 FE per capsule) and stores up to 20 000 FE.");
            s.step("Insert a radiferous capsule. After 5 seconds it is either validated (60%) or rejected (40%). Both outputs must be empty for the machine to start.")
                    .gui(std("xr_fanalysergui", "rc_m_xrf").over("rc_m_xrf", -1, 0, 176, 166)
                            .in(66, 37, "rdiderous_capsule", "Input: radiferous capsule")
                            .outChance(126, 27, "valid_capsule", 1, 0.6f, "Output: validated capsule (60%)")
                            .outChance(126, 49, "invalid_capsule", 1, 0.4f, "Output: invalid capsule (40%)")
                            .note("120 FE/t, 5 seconds per capsule.")
                            .note("Empty both outputs, otherwise it waits.")
                            .cycle(3.0f));
            s.step("Validated capsules lead to raw radium ore and to Orlogar, the boss who guards the polonium tier.")
                    .to("minecraft:barrel", "valid_capsule", 1);
            return s;
        }

        private static Scene poolScene() {
            Scene s = new Scene()
                    .step("The cooling pool lets spent fuel rods cool down before reprocessing.")
                    .at(2, 1, 1).put("cooling_pool", 2, 1, 1);
            powered(s, "cooling_pool", "It uses 80 FE per tick while a rod cools (96 000 FE per rod): plan a steam turbine.");
            cooled(s, "It consumes water (about 12 units per rod): connect a water pump with coolant pipes.");
            s.step("Open it: spent fuel rod in the input. The gauges show energy and water. Cooling one rod takes 30 seconds.")
                    .gui(std("coolingpoolgui", "rc_m_pool2").water(25, 20)
                            .in(66, 37, "spent", "Input: spent fuel rod (from the reactor)")
                            .out(126, 37, "cooled", 1, "Output: cooled spent fuel rod")
                            .note("80 FE/t + water, 60 seconds per rod.")
                            .cycle(4.0f));
            s.step("Cooled rods go to the reprocessing plant to recover plutonium.")
                    .to("reprocessing", "cooled", 1);
            return s;
        }

        private static Scene reprocessingScene() {
            Scene s = new Scene()
                    .step("The reprocessing plant runs the PUREX process: it separates plutonium, uranium and waste from cooled rods.")
                    .at(2, 1, 1).put("reprocessing", 2, 1, 1);
            powered(s, "reprocessing", "It uses 400 FE per tick while working (80 000 FE per cycle).");
            s.step("Open it: cooled spent rod, nitric acid and TBP solvent on the left. One cycle takes 5 seconds.")
                    .gui(new GuiSpec("reprocessingplantgui", 176, 166, 82).over("rc_m_rep", -1, 0, 176, 176).energy(9, 20).arrow(81, 41)
                            .in(34, 21, "cooled", "Input 1: cooled spent fuel rod")
                            .in(34, 41, "nitric", "Input 2: nitric acid")
                            .in(34, 61, "tbp", "Input 3: TBP solvent")
                            .out(126, 21, "nitrate", 1, "Output: plutonium nitrate")
                            .out(126, 41, "depleted", 2, "Output: 2 depleted uranium")
                            .out(126, 61, "waste", 1, "Output: fission waste")
                            .note("400 FE/t, 10 seconds. Uses one of each input.")
                            .cycle(3.2f));
            s.step("Plutonium nitrate goes to the plutonium purifier. Keep fission waste away: it is highly radioactive.")
                    .to("pu_purifier", "nitrate", 1);
            return s;
        }

        private static Scene calcinationScene() {
            Scene s = new Scene()
                    .step("The calcination furnace turns the purified plutonium compound into plutonium dioxide powder.")
                    .at(2, 1, 1).put("calcination", 2, 1, 1);
            powered(s, "calcination", "It uses 400 FE per tick while working (80 000 FE per cycle).");
            s.step("Open it: purified plutonium in the top slot, oxalic acid in the bottom slot. One cycle takes 5 seconds.")
                    .gui(new GuiSpec("calcinationfurnacegui", 176, 166, 82).over("rc_m_calc", -1, 0, 176, 176).energy(9, 20).arrow(91, 39)
                            .in(34, 27, "pu_purified", "Input 1: purified plutonium compound")
                            .in(34, 53, "oxalic", "Input 2: oxalic acid")
                            .out(144, 39, "dioxide", 1, "Output: plutonium dioxide")
                            .note("400 FE/t, 10 seconds per cycle.")
                            .cycle(3.2f));
            s.step("Plutonium dioxide makes MOX pellets, plutonium cores and the endgame component.")
                    .to("minecraft:barrel", "dioxide", 1);
            return s;
        }

        private static Scene leadTableScene(TechNode n) {
            Scene s = new Scene()
                    .step("The lead crafting table is a crafting station with its own recipes. It needs no power.")
                    .at(2, 1, 1).put("lead_table", 2, 1, 1);
            GuiSpec gs = new GuiSpec("leadcraftingtable_gui", 201, 166, 82).view(3, 3, 196, 81).cycle(2.6f);
            gs.arrowTex = "public"; gs.arrowW = 32; gs.arrowH = 16; gs.arrowFrames = 9; gs.arrowX = 100; gs.arrowY = 34;
            Use use = findUse(n);
            String outKey = null;
            if (use != null) {
                Recipe r = use.recipe();
                outKey = use.out().id();
                List<String> cells = new ArrayList<>();
                int gw = 4;
                if (r.grid() != null && !r.grid().isEmpty()) {
                    cells.addAll(r.grid());
                    if (r.gw() > 0) gw = Math.min(4, r.gw());
                } else {
                    for (Ing in : r.inputs()) for (int i = 0; i < Math.max(1, in.count()); i++) cells.add(in.itemId());
                }
                boolean first = true;
                for (int i = 0; i < cells.size() && i < 16; i++) {
                    String id = cells.get(i);
                    if (id == null || id.isEmpty()) continue;
                    gs.slots.add(new GSlot(20 + (i % gw) * 18, 8 + (i / gw) * 18, id, 1, false, first ? "Ingredients: exact pattern" : null, 1f));
                    first = false;
                }
                gs.out(146, 35, outKey, Math.max(1, r.out()), "Result: " + use.out().title());
            } else {
                gs.out(146, 35, "lead_table", 1, "Result slot");
            }
            gs.note("4x4 grid: lay the ingredients like a crafting table.");
            gs.note("Shift-click the result to craft several at once.");
            s.step("Right-click it: a 4x4 grid on the left, the result on the right. Lay out the ingredients like in a crafting table.").gui(gs);
            if (outKey != null) s.step(UraniumKeys.text("The reactor is its only recipe for now. Press {recipe} on any item of the tree to see how it is made.")).to("minecraft:barrel", outKey, 1);
            return s;
        }

        /** Derniere etape de reactorScene ou les blocs sont encore separes. */
        private static final int REACTOR_BUILT = 4;

        private static Scene reactorScene() {
            Scene s = new Scene()
                    .step("The fission reactor is the heart of the mod: it turns fuel rods into a lot of energy, but it must be cooled and watched. It is 5 wide, 5 high and 5 deep. Start with the controller, in the middle of the front edge.").at(2, 1, 0);
            slab(s, 1, "..5..");
            slab(s.step("Lay the floor around and behind it: 24 reinforced concrete.").at(2, 1, 2), 1, "BB.BB", "BBBBB", "BBBBB", "BBBBB", "BBBBB");
            slab(s.step("Three fuel channels, one on another, in the exact center. The space around them stays empty.").at(2, 3, 2), 2, ".....", ".....", "..F..");
            slab(slab(s, 3, ".....", ".....", "..F.."), 4, ".....", ".....", "..F..");
            slab(s.step("The walls, 3 blocks high: 48 reactor casings. Turbine glass can replace any of them.").at(0, 3, 2), 2, "KKKKK", "K...K", "K...K", "K...K", "KKKKK");
            slab(slab(s, 3, "KKKKK", "K...K", "K...K", "K...K", "KKKKK"), 4, "KKKKK", "K...K", "K...K", "K...K", "KKKKK");
            slab(s.step("Close the roof: 24 casings, and the control rod drive in the middle. A bell rings, and the whole structure turns into one big machine. If it stays silent, open the controller: it lists what is missing.").at(2, 5, 2), 5, "KKKKK", "KKKKK", "KKVKK", "KKKKK", "KKKKK");
            s.step("Water first: connect a water pump with coolant pipes, against any side. Above 50 heat, the water cools the core much faster.").at(5, 1, 3).put("waterpump", 7, 1, 2, 0.1f).pipe(7, 1, 2, 7, 1, 3, 5, 1, 3, 4, 1, 3);
            s.step("The energy goes out at 2,400 V through a high voltage wire, on any side of the reactor: 240 FE/t at full power, +50% with MOX fuel. The real power is in the steam: link a steam turbine for about 1 900 FE/t.")
                    .at(-1, 1, 3).cable(0, 1, 3, -2, 1, 3).put("battery", -2, 1, 4, 0.4f).cable(-2, 1, 3, -2, 1, 4);
            GuiSpec gs = new GuiSpec("reactorcontrolgui", 331, 240, 158).over("rc_panel", 0, 0, 331, 331).view(3, 3, 328, 155).cycle(4.0f)
                    .sprite("rc_gauge_normal", 22, 18, 44, 44, 41, 6).sprite("rc_gauge_heat", 82, 18, 44, 44, 41, 6)
                    .sprite("rc_gauge_normal", 142, 18, 44, 44, 41, 3)
                    .sprite("rc_bar_fuel", 12, 82, 50, 50, 21, 3).sprite("rc_bar_tank", 34, 82, 50, 50, 21, 4)
                    .sprite("rc_bar_heat", 56, 82, 50, 50, 21, 1).sprite("rc_bar_water", 78, 82, 50, 50, 21, 2)
                    .sprite("rc_status", 208, 18, 118, 118, 3, 5).sprite("rc_ventmark", 104, 110, 98, 98, 3, 5)
                    .sprite("rc_depthbar", 228, 117, 78, 78, 16, 5);
            gs.slots.add(new GSlot(209, 57, "fuelrod", 1, false, "Fuel rod (or MOX rod)", 1f));
            gs.slots.add(new GSlot(209, 79, "spent", 1, true, "Spent rod comes out here", 1f));
            gs.slots.add(new GSlot(273, 57, "minecraft:water_bucket", 1, false, "Water bucket (manual refill)", 1f));
            gs.slots.add(new GSlot(273, 79, "minecraft:bucket", 1, true, "Empty bucket back", 1f));
            gs.btn(104, 92, 28, 16, "AUTO", "Vent: auto / open / closed (steam)");
            gs.btn(134, 92, 28, 16, "OPEN", null);
            gs.btn(164, 92, 36, 16, "CLOSE", null);
            gs.btn(104, 117, 96, 16, "SCRAM", "SCRAM: emergency stop, rods fully in");
            gs.btn(104, 137, 96, 16, "DISMANTLE", null);
            gs.btn(208, 116, 18, 16, "-", "Control rod depth -/+ = power");
            gs.btn(308, 116, 18, 16, "+", null);
            gs.note("Gauges: steam, heat and fuel. Bars: fuel, steam tank, heat, water.");
            gs.note("Direct power = 240 x (15 - depth) / 15 FE/t.");
            s.step("Open the control panel: fuel rod top-left, spent rods come out below. The gauges show steam, heat and fuel. Depth -/+ sets the power.").gui(gs);
            s.step("Heat rises with power (faster with MOX). At 100 heat the core MELTS DOWN: huge explosion, 12-block crater and fire. Watch the heat gauge!")
                    .at(2, 3, 2);
            s.step("The steam tank holds 16 000; in AUTO the vent opens at 14 000. SCRAM drops every rod in and stops the reaction at once.")
                    .at(2, 3, 2);
            s.step("Spent rods come out hot: cool them in a cooling pool, then reprocess them for plutonium.")
                    .at(7, 1, 0).put("cooling_pool", 7, 1, 0)
                    .flow("spent", 2, 3f, 2f, -0.4f, 5f, 2.2f, -0.2f, 7f, 1.7f, 0f);
            return s;
        }

        // ---------- plan de montage : la scene est deduite des cases du plan (UraniumBlueprints) ----------
        /** Etape ou une case est posee : 0 sol, 1 murs, 2 interieur, 3 ports, 4 controleur, 5 toit. */
        private static int stage(UraniumBlueprints.Plan p, UraniumBlueprints.Cell c) {
            if (c.role() == UraniumBlueprints.Role.CONTROLLER) return 4;
            return c.y() == 0 ? 0 : c.y() == p.height() - 1 ? 5 : c.role().port() ? 3 : c.role().wall() ? 1 : 2;
        }

        private static Scene planScene(UraniumBlueprints.Plan p) {
            Scene s = new Scene();
            int top = p.height();
            String[] head = { top > 2 ? "Layer 1, the floor" : "Layer 1", top > 3 ? "The walls, layers 2 to " + (top - 1) : "The walls, layer 2", "", "", "The controller", "Layer " + top + (top > 2 ? ", the roof" : "") };
            for (int st = 0; st < 6; st++) {
                Map<String, Integer> n = new LinkedHashMap<>();
                List<UraniumBlueprints.Cell> here = new ArrayList<>();
                for (UraniumBlueprints.Cell c : p.cells()) if (stage(p, c) == st) { here.add(c); if (!c.id().isEmpty()) n.merge(c.id(), 1, Integer::sum); }
                if (here.isEmpty()) continue;
                StringBuilder b = new StringBuilder();
                for (Map.Entry<String, Integer> e : n.entrySet()) b.append(b.isEmpty() ? "" : ", ").append(e.getValue()).append(" x ").append(TechTree.nameOf(e.getKey()));
                String text = st == 2 ? p.inside() + (b.isEmpty() ? "" : " " + b + ".") : st == 3 ? p.ports() + " " + b + "." : head[st] + ": " + b + "." + (st == 0 ? " The small blocks show what comes later." : "");
                UraniumBlueprints.Cell a = here.get(here.size() / 2);
                s.step(text).at(a.x(), a.y() + 1, a.z());
                float gap = Math.min(0.08f, 2.4f / here.size());
                int k = 0;
                for (UraniumBlueprints.Cell c : here) if (!c.id().isEmpty()) s.put(c.id(), c.x(), c.y() + 1, c.z(), gap * k++);
            }
            UraniumBlueprints.Cell main = p.cells().stream().filter(c -> c.role() == UraniumBlueprints.Role.CONTROLLER).findFirst().orElse(p.cells().getFirst());
            s.step(main.role() == UraniumBlueprints.Role.CONTROLLER ? (p.main().equals("reactor") || p.main().equals("energy_core") || p.main().equals(UraniumStructures.TURBINE) || UraniumStructures.kind(p.main()) != null ? "Within a second a bell rings and the blocks turn into one big machine. If" : "Within a second a bell rings: it is complete. If") + " it stays silent, right click the controller: it lists what is missing and marks the first place in orange." : "The structure is complete.").at(main.x(), main.y() + 1, main.z());
            s.step(p.done()).at(main.x(), main.y() + 1, main.z());
            for (UraniumBlueprints.Cell c : p.cells()) if (c.role().port()) { // vers l'exterieur, par le cote le plus proche
                float x = c.x(), y = c.y() + 1, z = c.z(), dx = c.x() == 0 ? -2 : c.x() == p.width() - 1 ? 2 : 0, dz = dx != 0 && c.z() != p.depth() - 1 ? 0 : c.z() == p.depth() - 1 ? 2 : 0;
                if (dz != 0) dx = 0;
                if (c.role() == UraniumBlueprints.Role.WATER || c.role() == UraniumBlueprints.Role.STEAM) s.pipe(x + dx, y, z + dz, x, y, z); else if (c.role() == UraniumBlueprints.Role.IN) s.cable(x + dx, y, z + dz, x, y, z); else s.cable(x, y, z, x + dx, y, z + dz);
            }
            return s;
        }

        private float planUp(float ox, float oz, float sin, float cos) {
            float up = 0;
            for (UraniumBlueprints.Cell c : plan.cells()) if (mode == 2 || c.y() <= layer + 1) up = Math.max(up, ((float) Math.hypot(c.x() + 0.5f - ox, c.z() + 0.5f - oz) + 0.5f) * sin + (c.y() + 2f) * cos);
            return up;
        }

        /** Blocs du plan : pleins s'ils sont poses, minuscules s'ils restent a poser, verre rouge la ou rien ne doit se trouver. */
        private void planBoxes(List<UraniumPonderPip.Box> boxes) {
            int last = scene.steps.size() - 1;
            for (UraniumBlueprints.Cell c : plan.cells()) {
                if (c.role() == UraniumBlueprints.Role.EMPTY) {
                    boolean seen = mode == 2 || mode == 1 && c.y() <= layer || mode == 0 && stepIdx >= 1 && stepIdx < last && !done();
                    float k = 0.34f + 0.05f * (float) Math.sin(time * 4f);
                    if (seen) boxes.add(mini(Blocks.RED_STAINED_GLASS.defaultBlockState(), c, k));
                    continue;
                }
                BlockState bs = stateOf(c.id());
                if (bs == null) continue;
                if (c.role() == UraniumBlueprints.Role.CONTROLLER) bs = UraniumReactor.with(bs, "formed", mode > 0 || stepIdx >= last - 1);
                if (mode == 0 && done()) continue; // les blocs poses, ou le grand modele, sont dessines ailleurs
                if (mode == 0) {
                    boolean there = false;
                    for (Obj o : scene.objs) if (o.x == c.x() && o.y == c.y() + 1 && o.z == c.z()) { there = appearT(o) >= 0f; break; }
                    if (!there) boxes.add(mini(bs, c, 0.24f));
                } else if (mode == 2 || c.y() <= layer) {
                    float in = mode == 1 && c.y() == layer ? Draw.easeOut(layerT / 0.35f) : 1f; // la couche choisie se pose
                    boxes.add(new UraniumPonderPip.Box(bs, c.x(), c.y() + 1 + (1f - in) * 1.2f, c.z(), 1f, 1f, 1f));
                } else if (c.y() == layer + 1) boxes.add(mini(bs, c, 0.24f));
            }
        }

        // ---------- la derniere image : la structure telle qu'elle devient en jeu ----------
        /** Le plan est-il fini a l'ecran ? Les blocs se posent, restent un instant, puis la structure se ferme. */
        private boolean done() { int last = scene.steps.size() - 1; return plan != null && mode == 0 && (stepIdx >= last || stepIdx == last - 1 && stepT > 0.9f); }

        /** Modele d'un seul tenant de ce plan, ou null s'il garde ses blocs. */
        private String whole() { return switch (plan.main()) { case "reactor" -> UraniumStructures.FISSION; case "energy_core" -> UraniumStructures.CORE + plan.size().replaceAll("\\D", ""); default -> stands(plan.main()) ? plan.main() : null; }; }

        /** Machines dont le controleur reste visible dans le grand modele. */
        private static boolean stands(String id) { return UraniumStructures.kind(id) != null || id.equals(UraniumStructures.TURBINE); }

        private static boolean stays(UraniumBlueprints.Cell c) { return c.role().port() || stands(c.id()); }

        /** Ajoute la structure finie ; renvoie les cles des cases dont le bloc a disparu dans le grand modele. */
        private java.util.Set<Long> finished(List<UraniumPonderPip.Show> shows) {
            java.util.Set<Long> gone = new java.util.HashSet<>();
            if (plan == null && node != null && node.id().equals("reactor") && mode == 0 && stepIdx > REACTOR_BUILT) { // « How it works » : le reacteur est monte, on le voit en marche
                for (Obj o : scene.objs) if (o.step <= REACTOR_BUILT) gone.add(net.minecraft.core.BlockPos.asLong((int) o.x, (int) o.y, (int) o.z));
                shows.add(new UraniumPonderPip.Show(UraniumStructures.FISSION, java.util.Set.of(), 2, 3, 2, time * 20f, 1f));
            }
            if (!done()) return gone;
            UraniumBlueprints.Cell m = plan.cells().stream().filter(c -> c.role() == UraniumBlueprints.Role.CONTROLLER).findFirst().orElse(null);
            if (m == null) return gone;
            float t = time * 20f, grow = stepIdx == scene.steps.size() - 1 ? 1f : 0.94f + 0.06f * Draw.easeOut((stepT - 0.9f) / 0.35f);
            String id = whole();
            if (id != null) {
                UraniumMultiblocks.Kind big = UraniumStructures.kind(id);
                int cx = m.x(), cy = m.y() + (big != null ? big.work() ? 0 : big.mid() : id.equals(UraniumStructures.FISSION) ? 2 : 0), cz = m.z() + (big != null ? big.work() ? 0 : big.depth() / 2 : id.equals(UraniumStructures.FISSION) || id.equals(UraniumStructures.TURBINE) ? 2 : 0);
                java.util.Set<UraniumStructures.Cell> keep = new java.util.HashSet<>();
                for (UraniumBlueprints.Cell c : plan.cells()) if (stays(c)) keep.add(new UraniumStructures.Cell(c.x() - cx, c.y() - cy, c.z() - cz)); else gone.add(net.minecraft.core.BlockPos.asLong(c.x(), c.y() + 1, c.z()));
                shows.add(new UraniumPonderPip.Show(id, keep, cx, cy + 1, cz, t, grow));
            } else if (plan.main().equals("wireless_access_point")) shows.add(new UraniumPonderPip.Show("relay" + (plan.size().equals("Mast") ? 1 : 2), java.util.Set.of(), m.x(), m.y() + 1, m.z(), t, 1f));
            return gone;
        }

        private static UraniumPonderPip.Box mini(BlockState bs, UraniumBlueprints.Cell c, float k) { return new UraniumPonderPip.Box(bs, c.x() + (1f - k) / 2f, c.y() + 1 + (1f - k) / 2f, c.z() + (1f - k) / 2f, k, k, k); }

        private void setMode(int m) { mode = m; layerT = 0f; }
        private void setLayer(int l) { layer = Math.max(0, Math.min(plan.height() - 1, l)); layerT = 0f; }
        private void swap(int newSize) { Minecraft.getInstance().setScreen(new PonderScreen(parent, node, plans, newSize, mode)); }

        /** Colonne de droite des modes « Layers » et « Parts ». */
        private void drawPlan(GuiGraphicsExtractor g, int mx, int my, float a) {
            int x = width - 10 - txtW, y = HEAD + 6, w = txtW, bot = height - FOOT - 6;
            Draw.round(g, x - 1, y - 1, x + w + 1, bot + 1, Draw.alpha(0xFF566877, a));
            Draw.round(g, x, y, x + w, bot, Draw.alpha(0xFF0E1317, 0.97f * a));
            int ty = y + 6, ix = x + 7;
            Map<String, Integer> need = plan.parts(mode == 1 ? layer : -1);
            List<String> order = new ArrayList<>(plan.parts(-1).keySet());
            int sum = 0;
            for (int v : need.values()) sum += v;
            Draw.text(g, font, mode == 1 ? "Layer " + (layer + 1) + " of " + plan.height() + (layer == 0 ? ", the floor" : layer == plan.height() - 1 ? ", the top" : "") : plan.width() + " x " + plan.height() + " x " + plan.depth() + (plan.size().isEmpty() ? "" : "  -  " + plan.size()), ix, ty, Draw.alpha(TechTreeScreen.TXT, a), true);
            String blocks = sum + (sum == 1 ? " block" : " blocks");
            Draw.text(g, font, blocks, x + w - 7 - font.width(blocks), ty, Draw.alpha(ACCENT, a), false);
            ty += 14;
            if (mode == 1) { // vue de dessus, la face avant en bas
                int cell = Math.max(8, Math.min(20, Math.min((w - 14) / plan.width(), (bot - ty - 70) / plan.depth()))), gx = x + (w - cell * plan.width()) / 2;
                for (UraniumBlueprints.Cell c : plan.cells()) {
                    if (c.y() != layer) continue;
                    int cx = gx + (plan.width() - 1 - c.x()) * cell, cy = ty + (plan.depth() - 1 - c.z()) * cell;
                    boolean hv = mx >= cx && mx < cx + cell && my >= cy && my < cy + cell;
                    Draw.rect(g, cx, cy, cx + cell - 1, cy + cell - 1, Draw.alpha(hv ? 0xFF2B3A46 : 0xFF182027, a));
                    Draw.frame(g, cx, cy, cx + cell - 1, cy + cell - 1, 1, Draw.alpha(c.role().color, (c.role().wall() ? 0.35f : 1f) * a));
                    if (!c.id().isEmpty()) drawItem(g, st(c.id()), cx + (cell - 1) / 2f, cy + (cell - 1) / 2f, (cell - 3) / 16f);
                    else Draw.text(g, font, "x", cx + cell / 2 - 3, cy + cell / 2 - 5, Draw.alpha(c.role().color, a), false);
                    zones.add(new Zone(cx, cy, cx + cell, cy + cell, () -> {}, c.id().isEmpty() ? List.of(Component.literal("Leave this block empty")) : List.of(Component.literal(TechTree.nameOf(c.id())), Component.literal("§8" + c.role().label))));
                }
                ty += cell * plan.depth() + 3;
                String f = "FRONT";
                Draw.text(g, font, f, x + (w - font.width(f)) / 2, ty, Draw.alpha(TechTreeScreen.TXT3, a), false);
                ty += 13;
            }
            for (Map.Entry<String, Integer> e : need.entrySet()) {
                if (ty + 18 > bot) break;
                UraniumBlueprints.Role r = plan.role(e.getKey());
                Item it = TechTree.resolve(e.getKey());
                int have = it == null || Minecraft.getInstance().player == null ? 0 : Minecraft.getInstance().player.getInventory().countItem(it);
                boolean hv = mx >= ix && mx < x + w - 4 && my >= ty && my < ty + 18;
                if (hv) Draw.rect(g, ix - 2, ty, x + w - 5, ty + 18, Draw.alpha(0xFF1D262E, a));
                Draw.item(g, st(e.getKey()), ix, ty + 1);
                if (!r.wall()) drawNum(g, ix + 11, ty - 1, order.indexOf(e.getKey()) + 1, r.color, a);
                String c = mode == 1 ? "x" + e.getValue() : have + "/" + e.getValue();
                Draw.text(g, font, font.plainSubstrByWidth(TechTree.nameOf(e.getKey()), w - 42 - font.width(c)), ix + 25, ty + 1, Draw.alpha(TechTreeScreen.TXT, a), false);
                Draw.text(g, font, r.label, ix + 25, ty + 10, Draw.alpha(r.color, 0.85f * a), false);
                Draw.text(g, font, c, x + w - 8 - font.width(c), ty + 1, Draw.alpha(mode == 1 ? TechTreeScreen.TXT2 : have >= e.getValue() ? TechTreeScreen.GREEN : TechTreeScreen.GOLD, a), false);
                final String id = e.getKey();
                zones.add(new Zone(ix - 2, ty, x + w - 5, ty + 18, () -> Minecraft.getInstance().setScreen(new CraftScreen(this, id)), List.of(Component.literal(TechTree.nameOf(id)), Component.literal("§8Click for its recipe"))));
                ty += 20;
            }
            if (mode == 2) {
                ty += 2;
                for (String rule : plan.rules()) {
                    List<String> ls = wrap(rule, w - 24);
                    if (ty + ls.size() * 10 > bot) break;
                    Draw.rect(g, ix, ty + 3, ix + 3, ty + 6, Draw.alpha(ACCENT, a));
                    for (String ln : ls) { Draw.text(g, font, ln, ix + 8, ty, Draw.alpha(TechTreeScreen.TXT2, a), false); ty += 10; }
                    ty += 3;
                }
            }
            // reperes sur la vue 3D : memes numeros que la liste
            float[] pp = new float[3];
            for (UraniumBlueprints.Cell c : plan.cells()) {
                if (c.role().wall() || c.id().isEmpty() || mode == 1 && c.y() != layer || need.getOrDefault(c.id(), 0) > 8) continue;
                project(c.x() + 0.5f, c.y() + 1.5f, c.z() + 0.5f, pp);
                drawNum(g, Math.round(pp[0]) - 5, Math.round(pp[1]) - 5, order.indexOf(c.id()) + 1, c.role().color, a * (0.75f + 0.25f * (float) Math.sin(time * 4f)));
            }
        }

        private static void along(float[][] p, float t, float[] out) {
            if (p.length == 1) { out[0] = p[0][0]; out[1] = p[0][1]; out[2] = p[0][2]; return; }
            float total = 0f;
            for (int i = 0; i < p.length - 1; i++) total += dist(p[i], p[i + 1]);
            float d = t * total;
            for (int i = 0; i < p.length - 1; i++) {
                float seg = dist(p[i], p[i + 1]);
                if (d <= seg || i == p.length - 2) {
                    float u = seg < 0.0001f ? 0f : Math.min(1f, d / seg);
                    out[0] = p[i][0] + (p[i + 1][0] - p[i][0]) * u;
                    out[1] = p[i][1] + (p[i + 1][1] - p[i][1]) * u;
                    out[2] = p[i][2] + (p[i + 1][2] - p[i][2]) * u;
                    return;
                }
                d -= seg;
            }
        }

        private static float dist(float[] a, float[] b) {
            float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2];
            return (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        }

        // ---------- ecran ----------
        private final Screen parent;
        private final TechNode node;
        private final Scene scene;
        private final Map<String, ItemStack> stacks = new HashMap<>();
        private final List<Zone> zones = new ArrayList<>();
        private long lastNano;
        private float time, sceneT, stepT, zoomF = 1f;
        private int stepIdx, lastMx = -1, lastMy = -1;
        private boolean auto = true;
        // Emprise de la scene a chaque etape {x0, z0, x1, z1} : la camera suit ce qui est visible.
        private float[][] ext;
        private float fx0, fz0, fx1, fz1, fh;
        // --- Rendu 3D (UraniumPonderPip) : camera orbitale, centre monde de la plateforme, echelle en px GUI par bloc.
        private float yaw = 45f, yawTarget = 45f, pitch = 30f;
        // Camera effectivement rendue (v5) : yaw/pitch + balayage d'introduction ; zoom lisse.
        private float camYaw = 45f, camPitch = 30f, zoomS = 1f;
        // Mise en page v5 : colonne de texte a droite (ecran large) ou bandeau en bas (ecran etroit).
        private boolean sideText;
        private int txtW, capH, areaX0, areaY0, areaX1, areaY1;
        private float s3 = 20f, rcx, rcy, pcy = 1.3f, wcx, wcz;
        private final Map<String, BlockState> states = new HashMap<>();
        private final Quaternionf camRot = new Quaternionf();
        private final Vector3f tmpV = new Vector3f();

        // Plan de montage (« How to build ») : null pour un guide « How it works ». mode : 0 etapes, 1 couches, 2 pieces et regles.
        private final List<UraniumBlueprints.Plan> plans;
        private final UraniumBlueprints.Plan plan;
        private final int size;
        private int mode, layer;
        private float layerT;

        public PonderScreen(Screen parent, TechNode node) { this(parent, node, List.of(), 0, 0); }

        PonderScreen(Screen parent, TechNode node, List<UraniumBlueprints.Plan> plans, int size, int mode) {
            super(Component.literal("Ponder"));
            this.parent = parent;
            this.node = node;
            this.plans = plans;
            this.size = size;
            this.mode = mode;
            this.plan = plans.isEmpty() ? null : plans.get(size);
            this.scene = plan == null ? sceneFor(node) : planScene(plan);
            // La plateforme et le cadrage suivent la scene etape par etape (avant : tout etait cadre sur la scene finale, donc minuscule).
            ext = new float[Math.max(1, scene.steps.size())][];
            for (int k = 0; k < ext.length; k++) {
                float mnx = 99f, mxx = -99f, mnz = 99f, mxz = -99f;
                for (Obj o : scene.objs) {
                    if (o.step > k) continue;
                    mnx = Math.min(mnx, o.x); mxx = Math.max(mxx, o.x);
                    mnz = Math.min(mnz, o.z); mxz = Math.max(mxz, o.z);
                }
                for (Cond c : scene.conds) {
                    if (c.step > k) continue;
                    for (float[] p : c.pts) {
                        mnx = Math.min(mnx, p[0]); mxx = Math.max(mxx, p[0]);
                        mnz = Math.min(mnz, p[2]); mxz = Math.max(mxz, p[2]);
                    }
                }
                if (mnx > mxx) { mnx = 1f; mxx = 1f; mnz = 1f; mxz = 1f; }
                ext[k] = new float[] { (float) Math.floor(mnx) - 1, (float) Math.floor(mnz) - 1, (float) Math.ceil(mxx) + 1, (float) Math.ceil(mxz) + 1 };
            }
            snapCamera();
        }

        @Override public boolean isPauseScreen() { return false; }

        private void snapCamera() {
            float[] e = ext[0];
            fx0 = e[0]; fz0 = e[1]; fx1 = e[2]; fz1 = e[3]; fh = -1f;
        }

        private boolean closing;
        private float closeT;

        @Override public void onClose() {
            if (closing) return;
            closing = true;
            closeT = 0f;
        }

        private float openAmount() {
            if (closing) { float u = Draw.clamp(closeT / 0.2f); return 1f - u * u; }
            return Draw.easeOut(time / 0.35f);
        }

        private ItemStack st(String key) {
            return stacks.computeIfAbsent(key, k -> {
                TechNode nd = TechTree.BY_ID.get(k);
                Item it = TechTree.resolve(nd != null ? nd.itemId() : k);
                return new ItemStack(it != null ? it : Items.BARRIER);
            });
        }

        // ---------- etape "interface" : GUI reel de la machine, anime, avec legende numerotee ----------
        private static Identifier screenTex(String name) { return Identifier.parse("uranium:textures/screens/" + name + ".png"); }

        // Tirage deterministe par cycle (meme resultat a chaque passage) pour les sorties a chance.
        private static boolean luck(int cycle, int slot, float chance) {
            if (chance >= 1f) return true;
            double v = Math.sin((cycle + 1) * 12.9898 + slot * 78.233) * 43758.5453;
            return v - Math.floor(v) < chance;
        }

        private static float spriteValue(int kind, float prog, float u) {
            switch (kind) {
                case 0: return 1f - 0.45f * prog;            // energie : se vide pendant le cycle
                case 1: return 0.25f + 0.45f * prog;         // chaleur : monte
                case 2: return 0.85f - 0.25f * prog;         // eau : baisse
                case 3: return 0.70f - 0.10f * u;            // combustible
                case 4: return 0.30f + 0.40f * u;            // reservoir de vapeur
                case 6: return 0.45f + 0.10f * prog;         // jauges du reacteur
                default: return 0f;
            }
        }

        private void drawGuiStep(GuiGraphicsExtractor g, Step stp, float a, int mx, int my) {
            GuiSpec gs = stp.gui;
            Draw.rect(g, 0, HEAD - 4, width, height - FOOT, Draw.alpha(0xFF0B1013, a));
            if (a < 0.05f) return;
            int legendW = Draw.clampInt(width / 4, 120, 190);
            int capW = Math.min(width - 40, Math.round(width * 0.8f));
            int capLines = Math.max(1, wrap(stp.text, capW - 18).size());
            int capH = capLines * 10 + 14;
            float availW = width - 40 - legendW - 16, availH = height - HEAD - FOOT - capH - 22;
            int vw = gs.x1 - gs.x0, vh = gs.y1 - gs.y0;
            float k = Draw.clamp(Math.min(availW / vw, availH / vh), 0.5f, 4f), gui = Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
            if (k >= 1f) k = (float) Math.floor(k * gui) / gui; // pixels nets
            int pw = Math.round(vw * k), ph = Math.round(vh * k);
            int totalW = pw + 16 + legendW;
            int px = (width - totalW) / 2;
            int py = HEAD + 6 + Math.max(0, Math.round((availH - ph) / 2f)) + Math.round((1f - a) * 14f);

            float cyc = Math.max(0.5f, gs.cycle);
            int ci = (int) (stepT / cyc);
            float u = (stepT % cyc) / cyc;
            float prog = Draw.clamp((u - 0.12f) / 0.72f);
            boolean loading = u < 0.14f, delivering = u >= 0.86f;
            int col = Draw.alpha(0xFFFFFFFF, a);

            Draw.round(g, px - 2, py - 2, px + pw + 2, py + ph + 2, Draw.alpha(0xFF3A4651, a));
            Draw.rect(g, px - 1, py - 1, px + pw + 1, py + ph + 1, Draw.alpha(0xFF0C1014, a));

            g.pose().pushMatrix();
            g.pose().translate(px, py);
            g.pose().scale(k, k);
            g.pose().translate(-gs.x0, -gs.y0);
            g.enableScissor(gs.x0, gs.y0, gs.x1, gs.y1);
            g.blit(RenderPipelines.GUI_TEXTURED, screenTex(gs.tex), 0, 0, 0f, 0f, gs.w, gs.crop, gs.w, gs.crop, gs.w, gs.h, col);
            if (gs.over != null) {
                g.blit(RenderPipelines.GUI_TEXTURED, screenTex(gs.over), gs.overX, gs.overY, 0f, 0f, gs.overW, gs.overH, gs.overW, gs.overH, gs.overW, gs.overH, col);
            }
            if (gs.titled) Draw.text(g, font, node.title(), 8, gs.y0 + 2, Draw.alpha(0xFFC9D3DE, a), false);
            for (GSprite sp : gs.sprites) {
                int fr = sp.kind() == 5 ? 0 : Math.round(Draw.clamp(spriteValue(sp.kind(), prog, u)) * (sp.frames() - 1));
                g.blit(RenderPipelines.GUI_TEXTURED, screenTex(sp.tex()), sp.x(), sp.y(), 0f, (float) (fr * sp.h()),
                        sp.w(), sp.h(), sp.w(), sp.h(), sp.w(), sp.h() * sp.frames(), col);
            }
            if (gs.arrowX >= 0) {
                int fr = Math.round(prog * (gs.arrowFrames - 1));
                g.blit(RenderPipelines.GUI_TEXTURED, screenTex(gs.arrowTex), gs.arrowX, gs.arrowY, 0f, (float) (fr * gs.arrowH),
                        gs.arrowW, gs.arrowH, gs.arrowW, gs.arrowH, gs.arrowW, gs.arrowH * gs.arrowFrames, col);
            }
            for (GBtn b : gs.btns) Draw.button(g, font, b.label(), b.x(), b.y(), b.w(), b.h(), false, a);
            if (a > 0.4f) {
                for (int i = 0; i < gs.slots.size(); i++) {
                    GSlot sl = gs.slots.get(i);
                    int c;
                    if (!sl.out()) {
                        c = Math.max(1, 5 - (ci % 5));
                        if (delivering && ci % 5 == 4) c = 0;
                    } else {
                        c = 0;
                        int done = ci + (delivering ? 1 : 0);
                        for (int q = 0; q < done; q++) if (luck(q, i, sl.chance())) c += sl.count();
                        c = Math.min(c, 64);
                    }
                    if (c <= 0) continue;
                    Draw.item(g, st(sl.key()), sl.x(), sl.y());
                    if (c > 1) {
                        String cs = String.valueOf(c);
                        g.nextStratum();
                        Draw.rect(g, sl.x() + 16 - font.width(cs), sl.y() + 8, sl.x() + 17, sl.y() + 17, 0xC0101418);
                        Draw.text(g, font, cs, sl.x() + 17 - font.width(cs), sl.y() + 9, 0xFFFFFFFF, false);
                    }
                }
            }
            g.disableScissor();
            g.pose().popMatrix();

            // Reperes numerotes + surbrillance du slot actif (au-dessus des objets).
            g.nextStratum();
            float ox = px - gs.x0 * k, oy = py - gs.y0 * k;
            int num = 0;
            List<String[]> legend = new ArrayList<>();
            for (int i = 0; i < gs.slots.size(); i++) {
                GSlot sl = gs.slots.get(i);
                boolean active = sl.out() ? delivering : loading;
                if (active) {
                    float pulse = 0.5f + 0.5f * (float) Math.sin(time * 9f);
                    int sx0 = Math.round(ox + (sl.x() - 1) * k), sy0 = Math.round(oy + (sl.y() - 1) * k);
                    int sz = Math.round(18 * k);
                    Draw.frame(g, sx0 - 1, sy0 - 1, sx0 + sz + 1, sy0 + sz + 1, 1, Draw.alpha(sl.out() ? 0xFF58D26E : 0xFFF2C94C, (0.5f + 0.5f * pulse) * a));
                }
                if (sl.label() == null) continue;
                num++;
                int bx = Math.round(ox + (sl.out() ? sl.x() + 17 : sl.x() - 1) * k) - (sl.out() ? 2 : 9), by = Math.round(oy + (sl.y() - 1) * k) - 5;
                drawNum(g, bx, by, num, sl.out() ? 0xFF58D26E : 0xFFF2C94C, a);
                legend.add(new String[] { String.valueOf(num), sl.label(), sl.out() ? "o" : "i" });
            }
            for (GBtn b : gs.btns) {
                if (b.legend() == null) continue;
                num++;
                int bx = Math.round(ox + b.x() * k) - 8, by = Math.round(oy + b.y() * k) - 5;
                drawNum(g, bx, by, num, 0xFF6FB7FF, a);
                legend.add(new String[] { String.valueOf(num), b.legend(), "b" });
            }

            // Legende a droite du GUI (sans jamais deborder sur le texte de l'etape en bas).
            int capTop = Math.min(height - FOOT - capH - 4, py + ph + 14);
            int lx = px + pw + 16, ly = py;
            // Panneau a boutons (reacteur) : pas de cycle a montrer, toute la hauteur va a la legende.
            boolean bar = gs.btns.isEmpty();
            int lyMax = bar ? capTop - 22 : capTop - 2, lgap = bar ? 4 : 2;
            for (String[] lg : legend) {
                int c = "o".equals(lg[2]) ? 0xFF58D26E : "b".equals(lg[2]) ? 0xFF6FB7FF : 0xFFF2C94C;
                List<String> lines = wrap(lg[1], legendW - 16);
                if (ly + lines.size() * 10 > lyMax) break;
                drawNum(g, lx, ly, Integer.parseInt(lg[0]), c, a);
                for (String ln : lines) {
                    Draw.text(g, font, ln, lx + 14, ly + 1, Draw.alpha(TechTreeScreen.TXT, a), false);
                    ly += 10;
                }
                ly += lgap;
            }
            for (String nt : gs.notes) {
                List<String> lines = wrap(nt, legendW - 6);
                if (ly + lines.size() * 10 > lyMax) break;
                for (String ln : lines) {
                    Draw.text(g, font, ln, lx + 2, ly, Draw.alpha(TechTreeScreen.TXT2, a), false);
                    ly += 10;
                }
                ly += 3;
            }
            // Barre de cycle sous la legende.
            int cbW = legendW - 10, cbY = Math.min(capTop - 18, Math.max(ly + 4, py + ph - 6));
            if (bar) Draw.rect(g, lx, cbY, lx + cbW, cbY + 4, Draw.alpha(0xFF1A2229, a));
            if (bar) Draw.rect(g, lx, cbY, lx + Math.round(cbW * u), cbY + 4, Draw.alpha(ACCENT, a));
            String phase = loading ? "Loading" : delivering ? "Output!" : "Processing " + Math.round(prog * 100f) + "%";
            if (bar) Draw.text(g, font, phase, lx, cbY + 7, Draw.alpha(TechTreeScreen.TXT3, a), false);

            // Legende de l'etape sous le GUI.
            int cx0 = (width - capW) / 2, cy0 = capTop;
            List<String> cap = wrap(stp.text, capW - 18);
            int ch = cap.size() * 10 + 10;
            Draw.round(g, cx0, cy0, cx0 + capW, cy0 + ch, Draw.alpha(0xFF2B343E, 0.95f * a));
            Draw.rect(g, cx0 + 1, cy0 + 1, cx0 + capW - 1, cy0 + ch - 1, Draw.alpha(0xFF10151A, 0.97f * a));
            Draw.rect(g, cx0 + 1, cy0 + 1, cx0 + 4, cy0 + ch - 1, Draw.alpha(ACCENT, a));
            int ty = cy0 + 6;
            for (String ln : cap) {
                Draw.text(g, font, ln, cx0 + 10, ty, Draw.alpha(TechTreeScreen.TXT, a), false);
                ty += 10;
            }
        }

        private void drawNum(GuiGraphicsExtractor g, int x, int y, int n, int c, float a) {
            String s = String.valueOf(n);
            int w = Math.max(11, font.width(s) + 5);
            Draw.round(g, x, y, x + w, y + 11, Draw.alpha(c, a));
            Draw.rect(g, x + 1, y + 1, x + w - 1, y + 10, Draw.alpha(0xFF0C1014, a));
            Draw.text(g, font, s, x + (w - font.width(s)) / 2 + 1, y + 2, Draw.alpha(c, a), false);
        }

        private void drawItem(GuiGraphicsExtractor g, ItemStack s, float cx, float cy, float scale) {
            Draw.push(g, cx - 8f * scale, cy - 8f * scale, scale);
            Draw.item(g, s, 0, 0);
            Draw.pop(g);
        }

        private void goTo(int i) {
            stepIdx = Math.max(0, Math.min(scene.steps.size() - 1, i));
            stepT = 0f;
            if (stepIdx > 0) sceneT = 99f;
        }

        private void replay() {
            stepIdx = 0;
            stepT = 0f;
            sceneT = 0f;
            auto = true;
            snapCamera();
        }

        private List<String> wrap(String s, int maxW) {
            List<String> out = new ArrayList<>();
            StringBuilder line = new StringBuilder();
            for (String w : s.split(" ")) {
                String t = line.length() == 0 ? w : line + " " + w;
                if (line.length() == 0 || font.width(t) <= maxW) {
                    line.setLength(0);
                    line.append(t);
                } else {
                    out.add(line.toString());
                    line.setLength(0);
                    line.append(w);
                }
            }
            if (line.length() > 0) out.add(line.toString());
            return out;
        }

        // Mouse drag : orbite libre (yaw) et inclinaison (pitch). Pas de @Override volontairement : si la signature
        // de Screen#mouseDragged differe, la methode est simplement ignoree (la rotation reste possible avec Q/E).
        public boolean mouseDragged(MouseButtonEvent e, double dx, double dy) {
            if (e.button() != 0) return false;
            yaw += (float) dx * 0.6f;
            yawTarget = yaw;
            pitch = Draw.clamp(pitch + (float) dy * 0.35f, 12f, 75f);
            return true;
        }

        private void rotateView(int d) {
            float base = Math.round((yawTarget - 45f) / 90f);
            yawTarget = 45f + (base + d) * 90f;
        }

        @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) {
            zoomF = Draw.clamp(zoomF * (sy > 0 ? 1.08f : 0.92f), 0.55f, 1.7f);
            return true;
        }

        private int button(GuiGraphicsExtractor g, String label, int x, int y, int mx, int my, float open, Runnable run, String tip) {
            int w = font.width(label) + 14;
            boolean hv = mx >= x && mx < x + w && my >= y && my < y + 16;
            Draw.button(g, font, label, x, y, w, 16, hv, open);
            zones.add(new Zone(x, y, x + w, y + 16, run, tip == null ? null : List.of(Component.literal(tip))));
            return w;
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float pt) {
            long now = System.nanoTime();
            float dt = lastNano == 0L ? 0f : Math.min(0.1f, (now - lastNano) / 1.0e9f);
            lastNano = now;
            time += dt;
            sceneT += dt;
            stepT += dt;
            layerT += dt;
            lastMx = mx;
            lastMy = my;
            zones.clear();
            if (closing) {
                closeT += dt;
                if (closeT >= 0.2f) { Minecraft.getInstance().setScreen(parent); return; }
            }
            float open = openAmount();
            int last = scene.steps.size() - 1;
            if (auto && mode == 0 && stepIdx < last && stepT >= scene.steps.get(stepIdx).dur) { stepIdx++; stepT = 0f; }
            yaw += (yawTarget - yaw) * Math.min(1f, dt * 10f);

            g.fillGradient(0, 0, width, height,
                    Draw.alpha(TechTreeScreen.BG_TOP, open), Draw.alpha(TechTreeScreen.BG_BOT, open));

            // ---- Mise en page adaptative (v5, 2026-12-08) ----
            // La scene 3D ne partage plus l'ecran avec la bulle : sur un ecran large le texte a sa colonne a droite,
            // sur un ecran etroit il a un bandeau en bas. La scene est cadree dans la zone restante avec une marge fixe,
            // donc les dimensions "de base" sont bonnes quelle que soit la fenetre ou l'echelle GUI.
            Step curStep = last >= 0 ? scene.steps.get(stepIdx) : null;
            // Colonne de texte des que l'ecran est assez large OU nettement en paysage (GUI scale eleve sur 16:9).
            sideText = mode > 0 || width >= 520 || (width >= 330 && width > height * 1.3f);
            txtW = sideText ? Math.round(Draw.clamp(width * (mode > 0 ? 0.36f : 0.30f), 150f, 230f)) : 0;
            if (sideText) capH = 0;
            else {
                int cw0 = Math.min(width - 32, 420);
                capH = curStep == null ? 0 : wrap(curStep.text, cw0 - 18).size() * 11 + 12;
            }
            int ax0 = 10, ay0 = HEAD + 4, ax1 = width - 10 - (sideText ? txtW + 16 : 0), ay1 = height - FOOT - 6 - capH;
            areaX0 = ax0; areaY0 = ay0; areaX1 = ax1; areaY1 = ay1;
            float areaW = Math.max(40, ax1 - ax0), areaH = Math.max(40, ay1 - ay0);
            float[] want = ext[Math.min(stepIdx, ext.length - 1)];
            float ck = 1f - (float) Math.exp(-dt * 5f);
            fx0 += (want[0] - fx0) * ck; fz0 += (want[1] - fz0) * ck;
            fx1 += (want[2] - fx1) * ck; fz1 += (want[3] - fz1) * ck;
            wcx = (fx0 + fx1 + 1f) / 2f;
            wcz = (fz0 + fz1 + 1f) / 2f;
            float cw = fx1 - fx0 + 1f, cd = fz1 - fz0 + 1f;
            // Balayage de camera a l'ouverture / Replay : la scene tourne et se pose en ~1.2 s.
            float intro = sceneT < 1.3f ? smooth(sceneT / 1.3f) : 1f;
            camYaw = yaw - 38f * (1f - intro);
            camPitch = Draw.clamp(pitch + 16f * (1f - intro), 12f, 80f);
            zoomS += (zoomF - zoomS) * Math.min(1f, dt * 12f);
            double pr = Math.toRadians(camPitch);
            float sin = (float) Math.sin(pr), cos = (float) Math.cos(pr), hd = 0.5f * (float) Math.sqrt(cw * cw + cd * cd);
            float ox = (want[0] + want[2] + 1f) / 2f, oz = (want[1] + want[3] + 1f) / 2f, up = hd * sin + cos;
            if (plan != null) up = Math.max(up, mode == 0 ? (plan.height() + 1.6f) * cos + hd * sin * 0.7f : planUp(ox, oz, sin, cos));
            if (mode == 0) for (Obj o : scene.objs) if (o.step <= stepIdx) up = Math.max(up, ((float) Math.hypot(o.x + 0.5f - ox, o.z + 0.5f - oz) + 0.5f) * sin + (o.y + 1f) * cos);
            for (Flow f : scene.flows) if (f.step == stepIdx) for (float[] q : f.pts) up = Math.max(up, (float) Math.hypot(q[0] + 0.5f - ox, q[2] + 0.5f - oz) * sin + (q[1] + 1.2f) * cos);
            if (done() && plan.main().equals("wireless_access_point")) up += 2.6f * cos; // la parabole depasse du mat
            if (curStep != null) up = Math.max(up, (float) Math.hypot(curStep.ax + 0.5f - ox, curStep.az + 0.5f - oz) * sin + (curStep.ay + 1.55f) * cos);
            fh = fh < 0f ? up : fh + (up - fh) * ck;
            float down = hd * sin - 0.5f * cos, extW = 2f * hd + 0.2f, extH = fh + down + 0.15f;
            pcy = (fh - down) / 2f / cos;
            s3 = Draw.clamp(Math.min(areaW * 0.97f / extW, areaH * 0.97f / extH), 8f, 90f) * zoomS * (0.72f + 0.28f * open) * (0.9f + 0.1f * intro);
            rcx = (ax0 + ax1) / 2f;
            rcy = (ay0 + ay1) / 2f;

            // Boites 3D : plateforme (dalles de 0.5 de haut, damier), blocs reels, cables et tuyaux.
            List<UraniumPonderPip.Box> boxes = new ArrayList<>();
            BlockState plateA = Blocks.WHITE_CONCRETE.defaultBlockState();
            BlockState plateB = Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState();
            for (int i = (int) want[0]; i <= (int) want[2]; i++) {
                for (int j = (int) want[1]; j <= (int) want[3]; j++) {
                    int born = 0;
                    while (born < stepIdx && !(i >= ext[born][0] && i <= ext[born][2] && j >= ext[born][1] && j <= ext[born][3])) born++;
                    float local = born == 0 ? sceneT - ((i - want[0]) + (j - want[1])) * 0.05f : born < stepIdx ? 99f : stepT;
                    if (local < 0f) continue;
                    float e = Draw.easeOut(local / 0.5f);
                    boxes.add(new UraniumPonderPip.Box(((i + j) & 1) == 0 ? plateA : plateB, i, 0.5f + (1f - e) * (born == 0 ? 4f : -1.2f), j, 1f, 0.5f, 1f));
                }
            }
            List<Fl> flat = new ArrayList<>();
            List<float[]> dust = new ArrayList<>();
            if (plan != null) planBoxes(boxes);
            List<UraniumPonderPip.Show> shows = new ArrayList<>();
            java.util.Set<Long> gone = finished(shows);
            boolean complete = done();
            if (mode == 0) for (Obj o : scene.objs) {
                float lt = appearT(o);
                if (lt < 0f || gone.contains(net.minecraft.core.BlockPos.asLong((int) o.x, (int) o.y, (int) o.z))) continue;
                // Chute acceleree (0.32 s) puis petit ecrasement a l'atterrissage (0.3 s) et poussiere.
                float fall = Draw.clamp(lt / 0.32f);
                float yOff = (1f - fall * fall) * 2.6f;
                float sq = lt > 0.32f && lt < 0.62f ? (float) Math.sin((lt - 0.32f) / 0.30f * Math.PI) * 0.14f : 0f;
                float hh = 1f - sq, ww = 1f + sq * 0.5f;
                if (lt > 0.32f && lt < 0.9f) dust.add(new float[] { o.x + 0.5f, o.y, o.z + 0.5f, (lt - 0.32f) / 0.58f });
                BlockState bs = stateOf(o.key);
                if (plan != null && bs != null && (complete || stepIdx >= last - 1 && o.key.equals(plan.main()))) bs = UraniumReactor.with(bs, "formed", true);
                if (bs != null) boxes.add(new UraniumPonderPip.Box(bs, o.x + (1f - ww) / 2f, o.y + yOff, o.z + (1f - ww) / 2f, ww, hh, ww));
                else flat.add(new Fl(st(o.key), o.x + 0.5f, o.y + 0.5f + yOff, o.z + 0.5f));
            }
            if (mode == 0) for (Cond c : scene.conds) {
                if (c.step > stepIdx) continue;
                float t = c.step < stepIdx ? 1f : Draw.clamp((stepT - c.delay - 0.1f) / 0.6f);
                if (t > 0f) condBoxes(boxes, c, Draw.easeOut(t));
            }
            g.submitPictureInPictureRenderState(new UraniumPonderPip.State(boxes, shows, camYaw, camPitch, wcx, pcy, wcz,
                    ax0, ay0, ax1, ay1, s3, g.peekScissorStack()));

            // Overlays 2D projetes avec la meme camera : poussiere, objets sans bloc, objets qui circulent, bulle.
            float[] pp = new float[3];
            for (float[] d : dust) {
                float u = Draw.clamp(d[3]);
                for (int k = 0; k < 8; k++) {
                    double an = k * Math.PI / 4 + 0.3;
                    float r = 0.45f + 0.55f * u;
                    project(d[0] + (float) Math.cos(an) * r, d[1] + 0.08f + 0.25f * u * (1f - u), d[2] + (float) Math.sin(an) * r, pp);
                    int sz = Math.max(1, Math.round(s3 / 14f * (1f - u * 0.5f)));
                    Draw.rect(g, Math.round(pp[0]) - sz, Math.round(pp[1]) - sz, Math.round(pp[0]) + sz, Math.round(pp[1]) + sz,
                            Draw.alpha(0xFFE6E9EC, 0.55f * (1f - u) * open));
                }
            }
            for (Fl f : flat) {
                project(f.x(), f.y(), f.z(), pp);
                drawItem(g, f.st(), pp[0], pp[1], s3 * 0.9f / 16f);
            }
            float[] pos = new float[3];
            for (Flow f : scene.flows) {
                if (f.step != stepIdx || stepT < 0.4f) continue; // seulement l'etape en cours
                ItemStack fs = st(f.key);
                float fin = Draw.clamp((stepT - 0.4f) / 0.4f);
                for (int i = 0; i < f.n; i++) {
                    float ph = (time * 0.42f + i / (float) f.n) % 1f;
                    along(f.pts, smooth(ph), pos);
                    // Les objets grossissent au depart et retrecissent a l'arrivee (plus de "pop") et flottent un peu.
                    float grow = Math.min(1f, Math.min(ph, 1f - ph) * 7f) * fin;
                    if (grow < 0.05f) continue;
                    float bob = 0.06f * (float) Math.sin(time * 5f + i * 2.1f);
                    project(pos[0] + 0.5f, pos[1] + 0.5f + 0.45f + bob, pos[2] + 0.5f, pp);
                    drawItem(g, fs, pp[0], pp[1], s3 * 0.5f / 16f * grow);
                }
            }
            Step cur = curStep;
            if (mode > 0) drawPlan(g, mx, my, open);
            else if (cur != null && cur.gui != null) drawGuiStep(g, cur, Draw.clamp(stepT / 0.35f) * open, mx, my);
            else if (cur != null) drawCaption(g, cur, Draw.easeOut(stepT / 0.4f) * open);
            drawUi(g, mx, my, open);
        }

        private record Fl(ItemStack st, float x, float y, float z) {}

        // Projection ecran d'un point monde avec EXACTEMENT la camera du PiP (UraniumPonderPip.cameraRotation).
        // out = {x ecran, y ecran, profondeur}.
        private void project(float x, float y, float z, float[] out) {
            camRot.set(UraniumPonderPip.cameraRotation(camYaw, camPitch));
            tmpV.set(x - wcx, y - pcy, z - wcz);
            camRot.transform(tmpV);
            out[0] = rcx + tmpV.x * s3;
            out[1] = rcy + tmpV.y * s3;
            out[2] = tmpV.z;
        }

        // Bloc du mod (ou vanilla) correspondant a un id de noeud / d'objet ; null si ce n'est pas un bloc.
        private BlockState stateOf(String key) {
            if (states.containsKey(key)) return states.get(key);
            TechNode nd = TechTree.BY_ID.get(key);
            Item it = TechTree.resolve(nd != null ? nd.itemId() : key);
            BlockState bs = it instanceof BlockItem bi ? bi.getBlock().defaultBlockState() : null;
            states.put(key, bs);
            return bs;
        }

        // Cable (gris) / tuyau (bleu) en barres 3D fines le long du chemin, avec billes qui circulent.
        private void condBoxes(List<UraniumPonderPip.Box> out, Cond c, float t) {
            int n = c.pts.length;
            if (n < 2) return;
            BlockState base = (c.kind == 0 ? Blocks.GRAY_CONCRETE : Blocks.LIGHT_BLUE_CONCRETE).defaultBlockState();
            float th = c.kind == 0 ? 0.15f : 0.24f, h = th / 2f;
            float total = 0f;
            for (int i = 0; i < n - 1; i++) total += dist(c.pts[i], c.pts[i + 1]);
            float left = total * t;
            for (int i = 0; i < n - 1 && left > 0f; i++) {
                float[] a = c.pts[i], b = c.pts[i + 1];
                float sl = dist(a, b);
                float u = sl < 0.0001f ? 1f : Math.min(1f, left / sl);
                left -= sl;
                float ex = a[0] + (b[0] - a[0]) * u, ey = a[1] + (b[1] - a[1]) * u, ez = a[2] + (b[2] - a[2]) * u;
                float x0 = Math.min(a[0], ex) + 0.5f - h, x1 = Math.max(a[0], ex) + 0.5f + h;
                float y0 = Math.min(a[1], ey) + 0.5f - h, y1 = Math.max(a[1], ey) + 0.5f + h;
                float z0 = Math.min(a[2], ez) + 0.5f - h, z1 = Math.max(a[2], ez) + 0.5f + h;
                out.add(new UraniumPonderPip.Box(base, x0, y0, z0, x1 - x0, y1 - y0, z1 - z0));
            }
            if (t >= 1f) {
                BlockState bead = (c.kind == 0 ? Blocks.YELLOW_CONCRETE : Blocks.WHITE_CONCRETE).defaultBlockState();
                float bs = th + 0.035f, bh = bs / 2f;
                float[] q = new float[3];
                for (int k = 0; k < 3; k++) {
                    along(c.pts, (time * 0.35f + k / 3f) % 1f, q);
                    out.add(new UraniumPonderPip.Box(bead, q[0] + 0.5f - bh, q[1] + 0.5f - bh, q[2] + 0.5f - bh, bs, bs, bs));
                }
            }
        }

        static float smooth(float t) { t = Draw.clamp(t); return t * t * (3f - 2f * t); }

        // Temps (s) depuis l'apparition de l'objet dans l'etape courante ; 99 s'il vient d'une etape passee, -1 s'il n'est pas encore la.
        private float appearT(Obj o) {
            if (o.step > stepIdx) return -1f;
            if (o.step < stepIdx) return 99f;
            float local = stepT - o.delay - 0.15f;
            return local < 0f ? -1f : local;
        }

        // Texte de l'etape (v5) : colonne a droite sur ecran large (glisse depuis la droite, relie a la cible),
        // bandeau en bas sur ecran etroit (glisse vers le haut). Ne recouvre jamais la zone 3D.
        private void drawCaption(GuiGraphicsExtractor g, Step stp, float a) {
            if (a <= 0.01f) return;
            float[] ap = new float[3];
            project(stp.ax + 0.5f, stp.ay + 0.5f, stp.az + 0.5f, ap);
            float axp = Draw.clamp(ap[0], areaX0, areaX1), ayp = Draw.clamp(ap[1], areaY0, areaY1);
            int bw, bh, bx, by;
            List<String> lines;
            if (sideText) {
                bw = txtW;
                lines = wrap(stp.text, bw - 18);
                bh = lines.size() * 11 + 12;
                bx = width - 10 - bw + Math.round((1f - a) * 14f);
                by = Draw.clampInt(Math.round(ayp) - bh / 2, HEAD + 6, Math.max(HEAD + 6, height - FOOT - bh - 8));
            } else {
                bw = Math.min(width - 32, 420);
                lines = wrap(stp.text, bw - 18);
                bh = lines.size() * 11 + 12;
                bx = (width - bw) / 2;
                by = height - FOOT - 4 - bh + Math.round((1f - a) * 10f);
            }
            // Petite fleche au-dessus du bloc dont on parle (avant : carre vert et trait par-dessus la machine).
            project(stp.ax + 0.5f, stp.ay + 1.35f + 0.08f * (float) Math.sin(time * 4f), stp.az + 0.5f, ap);
            int mxp = Math.round(ap[0]), myp = Math.round(ap[1]);
            for (int i = 0; i < 6; i++) Draw.rect(g, mxp - 5 + i, myp - 7 + i, mxp + 6 - i, myp - 5 + i, Draw.alpha(0xFF0A0D10, a));
            for (int i = 0; i < 4; i++) Draw.rect(g, mxp - 3 + i, myp - 6 + i, mxp + 4 - i, myp - 5 + i, Draw.alpha(ACCENT, a));

            Draw.round(g, bx - 1, by - 1, bx + bw + 1, by + bh + 1, Draw.alpha(0xFF566877, a));
            Draw.round(g, bx, by, bx + bw, by + bh, Draw.alpha(0xFF0E1317, 0.97f * a));
            Draw.rect(g, bx + 1, by + 3, bx + 3, by + bh - 3, Draw.alpha(ACCENT, a));
            int ty2 = by + 7;
            for (int i = 0; i < lines.size(); i++) {
                // Les lignes arrivent l'une apres l'autre (effet machine a ecrire leger).
                float la = Draw.clamp(a * 1.6f - i * 0.12f);
                Draw.text(g, font, lines.get(i), bx + 9 + Math.round((1f - la) * 6f), ty2, Draw.alpha(TechTreeScreen.TXT, la), false);
                ty2 += 11;
            }
        }

        // Guides ouverts au joueur, dans l'ordre des paliers.
        private static List<TechNode> guides() {
            List<TechNode> l = new ArrayList<>();
            for (TechSystem sy : TechTree.SYSTEMS)
                for (TechNode n : TechTree.BY_ID.values())
                    if (n.system() == sy && hasPonder(n) && TechTreeCommon.canUse(TechTreeCommon.CLIENT_UNLOCKED, n)) l.add(n);
            return l;
        }

        private void openGuide(TechNode n) { Minecraft.getInstance().setScreen(new PonderScreen(parent, n)); }

        private void openRecipe() { Minecraft.getInstance().setScreen(new CraftScreen(this, node.itemId())); }

        private void cycleGuide(int d) {
            List<TechNode> all = guides();
            int i = all.indexOf(node);
            if (all.size() > 1 && i >= 0) openGuide(all.get((i + d + all.size()) % all.size()));
        }

        // En-tete, commandes, barre d'etapes et infobulles (mode 3D).
        private void drawUi(GuiGraphicsExtractor g, int mx, int my, float open) {
            Draw.rect(g, 0, 0, width, HEAD - 4, Draw.alpha(0xFF0A0E11, open));
            Draw.rect(g, 0, HEAD - 5, width, HEAD - 4, Draw.alpha(TechTreeScreen.PANEL_LINE, open));
            Draw.round(g, 10, 3, 34, 27, Draw.alpha(node.color(), open));
            Draw.rect(g, 11, 4, 33, 26, Draw.alpha(0xFF10151A, open));
            Draw.item(g, st(node.id()), 14, 7);

            // Guide precedent / suivant, sans repasser par l'arbre.
            List<TechNode> all = guides();
            int gi = all.indexOf(node), rx = width - 10;
            if (plan != null) {
                String[] tabs = { "Steps", "Layers", "Parts" }, tips = { "Watch it being built (1)", "One layer at a time, seen from above (2)", "Everything to craft, and the rules (3)" };
                for (int i = 2; i >= 0; i--) {
                    final int m = i;
                    int w = font.width(tabs[i]) + 14;
                    rx -= w;
                    button(g, tabs[i], rx, 7, mx, my, mode == i ? open : open * 0.6f, () -> setMode(m), tips[i]);
                    if (mode == i) Draw.rect(g, rx + 2, 23, rx + w - 2, 25, Draw.alpha(ACCENT, open));
                    rx -= 4;
                }
                if (plans.size() > 1) { rx -= font.width(plan.size()) + 20; button(g, plan.size(), rx, 7, mx, my, open, () -> swap((size + 1) % plans.size()), UraniumKeys.tip("Next size", UraniumKeys.G_SIZE)); }
            } else if (all.size() > 1 && gi >= 0) {
                TechNode nx = all.get((gi + 1) % all.size()), pv = all.get((gi + all.size() - 1) % all.size());
                rx -= font.width("Next guide") + 14;
                button(g, "Next guide", rx, 7, mx, my, open, () -> openGuide(nx), UraniumKeys.tip(nx.title(), UraniumKeys.G_AFTER));
                rx -= font.width("Previous guide") + 18;
                button(g, "Previous guide", rx, 7, mx, my, open, () -> openGuide(pv), UraniumKeys.tip(pv.title(), UraniumKeys.G_BEFORE));
            }
            Draw.text(g, font, font.plainSubstrByWidth(node.title(), Math.max(40, rx - 50)), 41, 5, Draw.alpha(TechTreeScreen.TXT, open), true);
            Draw.text(g, font, mode == 1 ? "How to build - layer " + (layer + 1) + " of " + plan.height() : mode == 2 ? "How to build - parts and rules" : (plan == null ? "How it works" : "How to build") + " - step " + (stepIdx + 1) + " of " + scene.steps.size(), 41, 16, Draw.alpha(TechTreeScreen.TXT2, open), false);

            int by = height - FOOT + 6;
            int bx = 12 + button(g, "Close", 12, by, mx, my, open, this::onClose, "Back (Esc)") + 4;
            bx += button(g, "Recipe", bx, by, mx, my, open, this::openRecipe, UraniumKeys.tip("How to craft it", UraniumKeys.T_RECIPE)) + 4;
            if (plan == null ? hasPlan(node) : hasPonder(node)) bx += button(g, plan == null ? "How to build" : "How it works", bx, by, mx, my, open, this::other, plan == null ? UraniumKeys.tip("Layer by layer", UraniumKeys.BUILD) : UraniumKeys.tip("The machine at work", UraniumKeys.T_GUIDE)) + 4;
            if (mode > 0) {
                String turn = "Turn";
                button(g, turn, width - 26 - font.width(turn), by, mx, my, open, () -> rotateView(1), UraniumKeys.tip("Quarter turn", UraniumKeys.G_TURN_RIGHT) + ". You can also drag the scene and zoom with the wheel.");
                if (mode == 1) { bx += button(g, "< Down", bx, by, mx, my, layer == 0 ? open * 0.45f : open, () -> setLayer(layer - 1), UraniumKeys.tip("Layer below", UraniumKeys.G_PREV)) + 4; button(g, "Up >", bx, by, mx, my, layer == plan.height() - 1 ? open * 0.45f : open, () -> setLayer(layer + 1), UraniumKeys.tip("Layer above", UraniumKeys.G_NEXT)); }
                int n = mode == 1 ? plan.height() : 0, gap = 3, segW = n == 0 ? 0 : (width - 24 - gap * (n - 1)) / n;
                for (int i = 0; i < n; i++) {
                    final int at = i;
                    int sx = 12 + i * (segW + gap);
                    Draw.rect(g, sx, height - 14, sx + segW, height - 9, Draw.alpha(i == layer ? ACCENT : i < layer ? 0xFF4E7F2A : 0xFF1A2229, open));
                    zones.add(new Zone(sx, height - 17, sx + segW, height - 6, () -> setLayer(at), List.of(Component.literal("Layer " + (at + 1)))));
                }
                tips(g, mx, my);
                return;
            }
            String turn = "Turn";
            int tw = font.width(turn) + 14;
            button(g, turn, width - 12 - tw, by, mx, my, open, () -> rotateView(1), UraniumKeys.tip("Quarter turn", UraniumKeys.G_TURN_RIGHT) + ". You can also drag the scene and zoom with the wheel.");
            boolean end = stepIdx >= scene.steps.size() - 1;
            String[] lbl = {"< Prev", auto ? "Pause" : "Play", "Next >", "Replay"};
            int total = 3 * 4;
            for (String s : lbl) total += font.width(s) + 14;
            bx = Math.max(bx + 6, (width - total) / 2);
            bx += button(g, lbl[0], bx, by, mx, my, stepIdx == 0 ? open * 0.45f : open, () -> goTo(stepIdx - 1), UraniumKeys.tip("Previous step", UraniumKeys.G_PREV)) + 4;
            bx += button(g, lbl[1], bx, by, mx, my, open, () -> auto = !auto, UraniumKeys.tip(auto ? "Stay on this step" : "Go on by itself", UraniumKeys.G_PLAY)) + 4;
            bx += button(g, lbl[2], bx, by, mx, my, end ? open * 0.45f : open, () -> goTo(stepIdx + 1), UraniumKeys.tip("Next step", UraniumKeys.G_NEXT)) + 4;
            button(g, lbl[3], bx, by, mx, my, open, this::replay, UraniumKeys.tip("From the start", UraniumKeys.G_REPLAY));

            int n = scene.steps.size(), gap = 3, barY = height - 14;
            int segW = Math.max(8, (width - 24 - gap * (n - 1)) / Math.max(1, n));
            for (int i = 0; i < n; i++) {
                int sx = 12 + i * (segW + gap);
                Draw.rect(g, sx, barY, sx + segW, barY + 5, Draw.alpha(0xFF1A2229, open));
                float fill = i < stepIdx ? 1f : i == stepIdx ? Draw.clamp(stepT / scene.steps.get(i).dur) : 0f;
                int fw = Math.round(segW * fill);
                if (fw > 0) Draw.rect(g, sx, barY, sx + fw, barY + 5, Draw.alpha(i == stepIdx ? ACCENT : 0xFF4E7F2A, open));
                final int idx = i;
                zones.add(new Zone(sx, barY - 3, sx + segW, barY + 8, () -> goTo(idx), List.of(Component.literal("Step " + (idx + 1)))));
            }
            tips(g, mx, my);
        }

        private void tips(GuiGraphicsExtractor g, int mx, int my) {
            for (Zone z : zones) {
                if (z.tip() != null && z.has(mx, my)) { Draw.tooltip(g, font, z.tip(), mx, my); break; }
            }
        }

        /** Passe de « How it works » a « How to build », et retour. */
        private void other() { if (plan == null) openPlan(parent, node); else if (hasPonder(node)) openGuide(node); }

        @Override public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
            if (e.button() == 0) {
                for (int i = zones.size() - 1; i >= 0; i--) {
                    Zone z = zones.get(i);
                    if (z.has(lastMx, lastMy)) { z.run().run(); return true; }
                }
                return true;
            }
            return super.mouseClicked(e, doubleClick);
        }

        @Override public boolean keyPressed(KeyEvent e) {
            if (closing) return true;
            if (plan != null) {
                if (UraniumKeys.T_GUIDE.hit(e) && hasPonder(node)) { other(); return true; }
                if (UraniumKeys.BUILD.hit(e)) { onClose(); return true; }
                int d = UraniumKeys.digit(e);
                if (d >= 1 && d <= 3) { setMode(d - 1); return true; }
                if (UraniumKeys.G_MODE.hit(e)) { setMode((mode + 1) % 3); return true; }
                if (UraniumKeys.G_SIZE.hit(e) && plans.size() > 1) { swap((size + 1) % plans.size()); return true; }
                if (mode == 1 && (UraniumKeys.G_NEXT.hit(e) || UraniumKeys.G_PREV.hit(e))) { setLayer(layer + (UraniumKeys.G_NEXT.hit(e) ? 1 : -1)); return true; }
            } else if (UraniumKeys.BUILD.hit(e) && hasPlan(node)) { other(); return true; }
            if (UraniumKeys.T_GUIDE.hit(e) || UraniumKeys.closes(e) || TechTreeClient.KEY.hit(e)) { onClose(); return true; }
            if (UraniumKeys.T_RECIPE.hit(e)) { openRecipe(); return true; }
            if (UraniumKeys.G_AFTER.hit(e)) { cycleGuide(1); return true; }
            if (UraniumKeys.G_BEFORE.hit(e)) { cycleGuide(-1); return true; }
            if (UraniumKeys.G_TURN_LEFT.hit(e)) { rotateView(-1); return true; }
            if (UraniumKeys.G_TURN_RIGHT.hit(e)) { rotateView(1); return true; }
            if (UraniumKeys.G_UP.hit(e)) { pitch = Draw.clamp(pitch + 5f, 12f, 75f); return true; }
            if (UraniumKeys.G_DOWN.hit(e)) { pitch = Draw.clamp(pitch - 5f, 12f, 75f); return true; }
            if (UraniumKeys.G_NEXT.hit(e)) { goTo(stepIdx + 1); return true; }
            if (UraniumKeys.G_PREV.hit(e)) { goTo(stepIdx - 1); return true; }
            if (UraniumKeys.G_REPLAY.hit(e)) { replay(); return true; }
            if (UraniumKeys.G_PLAY.hit(e)) { auto = !auto; return true; }
            return super.keyPressed(e);
        }
    }

    static final class Draw {
        static void rect(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int argb) { g.fill(x0, y0, x1, y1, argb); }

        static void text(GuiGraphicsExtractor g, Font f, String s, int x, int y, int argb) { text(g, f, s, x, y, argb, false); }

        static void text(GuiGraphicsExtractor g, Font f, String s, int x, int y, int argb, boolean shadow) {
            if (((argb >>> 24) & 255) < 8) return;
            g.text(f, s, x, y, argb, shadow);
        }

        static void item(GuiGraphicsExtractor g, ItemStack st, int x, int y) { g.item(st, x, y); }

        static void push(GuiGraphicsExtractor g, float tx, float ty, float scale) {
            g.pose().pushMatrix();
            g.pose().translate(tx, ty);
            g.pose().scale(scale, scale);
        }

        static void pushAt(GuiGraphicsExtractor g, float cx, float cy, float s) {
            g.pose().pushMatrix();
            g.pose().translate(cx, cy);
            g.pose().scale(s, s);
            g.pose().translate(-cx, -cy);
        }

        static void pop(GuiGraphicsExtractor g) { g.pose().popMatrix(); }

        static void tooltip(GuiGraphicsExtractor g, Font f, List<Component> lines, int x, int y) {
            g.setComponentTooltipForNextFrame(f, lines, x, y);
        }

        static float clamp(float v) { return v < 0f ? 0f : Math.min(v, 1f); }

        static float clamp(float v, float lo, float hi) { return v < lo ? lo : Math.min(v, hi); }

        static float easeOut(float t) { float u = 1f - clamp(t); return 1f - u * u * u; }

        static float easeOutBack(float t) {
            t = clamp(t);
            float c1 = 1.70158f, c3 = c1 + 1f, u = t - 1f;
            return 1f + c3 * u * u * u + c1 * u * u;
        }

        static int alpha(int argb, float a) {
            int na = Math.round(((argb >>> 24) & 255) * clamp(a));
            return na << 24 | (argb & 0xFFFFFF);
        }

        static int mix(int a, int b, float t) {
            t = clamp(t);
            int aa = Math.round(((a >>> 24) & 255) * (1f - t) + ((b >>> 24) & 255) * t);
            int rr = Math.round(((a >> 16) & 255) * (1f - t) + ((b >> 16) & 255) * t);
            int gg = Math.round(((a >> 8) & 255) * (1f - t) + ((b >> 8) & 255) * t);
            int bb = Math.round((a & 255) * (1f - t) + (b & 255) * t);
            return aa << 24 | rr << 16 | gg << 8 | bb;
        }

        // Coins coupes d'un seul pixel : un fond pose a 1 px a l'interieur laisse donc une bordure complete (avant : 2 px, cadres "casses").
        static void round(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int c) {
            if (x1 - x0 < 4 || y1 - y0 < 4) { rect(g, x0, y0, x1, y1, c); return; }
            rect(g, x0 + 1, y0, x1 - 1, y0 + 1, c);
            rect(g, x0, y0 + 1, x1, y1 - 1, c);
            rect(g, x0 + 1, y1 - 1, x1 - 1, y1, c);
        }

        // Case d'objet : fond gris moyen, lisible avec les objets sombres comme avec les clairs.
        static void slot(GuiGraphicsExtractor g, int x, int y, int size, boolean hover, float a) {
            round(g, x, y, x + size, y + size, alpha(hover ? 0xFFE8EDF2 : 0xFF1B2127, a));
            rect(g, x + 1, y + 1, x + size - 1, y + size - 1, alpha(hover ? 0xFF7B8794 : 0xFF59646F, a));
            rect(g, x + 1, y + 1, x + size - 1, y + 2, alpha(0xFF3C454E, a));
            rect(g, x + 1, y + 1, x + 2, y + size - 1, alpha(0xFF3C454E, a));
        }

        // Nombre en bas a droite d'une case, toujours AU-DESSUS de l'objet (nouvelle couche de rendu).
        static void count(GuiGraphicsExtractor g, Font f, String s, int x, int y, int argb) {
            g.nextStratum();
            text(g, f, s, x + 17 - f.width(s), y + 9, argb, true);
        }

        // Touche selon le clavier du joueur (AZERTY : la touche M n'a pas le meme code qu'en QWERTY).
        static int letter(KeyEvent e) {
            String n = InputConstants.getKey(e).getDisplayName().getString();
            if (n.length() == 1) {
                char c = Character.toUpperCase(n.charAt(0));
                if (c >= 'A' && c <= 'Z') return c;
            }
            return e.key();
        }

        static void frame(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int t, int c) {
            rect(g, x0, y0, x1, y0 + t, c);
            rect(g, x0, y1 - t, x1, y1, c);
            rect(g, x0, y0 + t, x0 + t, y1 - t, c);
            rect(g, x1 - t, y0 + t, x1, y1 - t, c);
        }

        static void frame1(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int c) {
            if (x1 - x0 < 2 || y1 - y0 < 2) return;
            g.outline(x0, y0, x1 - x0, y1 - y0, c);
        }

        static void check(GuiGraphicsExtractor g, int x, int y, int c) {
            rect(g, x + 4, y, x + 5, y + 1, c);
            rect(g, x + 3, y + 1, x + 4, y + 2, c);
            rect(g, x, y + 2, x + 1, y + 3, c);
            rect(g, x + 2, y + 2, x + 3, y + 3, c);
            rect(g, x + 1, y + 3, x + 2, y + 4, c);
        }

        static void lock(GuiGraphicsExtractor g, int x, int y, int c) {
            rect(g, x + 2, y, x + 5, y + 1, c);
            rect(g, x + 1, y + 1, x + 2, y + 3, c);
            rect(g, x + 5, y + 1, x + 6, y + 3, c);
            rect(g, x, y + 3, x + 7, y + 8, c);
            rect(g, x + 3, y + 5, x + 4, y + 7, 0xFF0A0D10);
        }

        static void arrow(GuiGraphicsExtractor g, int x, int y, int c) {
            for (int dy = -2; dy <= 2; dy++) rect(g, x - 3, y + dy, x - 3 + (3 - Math.abs(dy)), y + dy + 1, c);
        }

        static int badge(GuiGraphicsExtractor g, Font f, int x, int y, String s, int color, float a) {
            int w = Math.max(11, f.width(s) + 6);
            round(g, x - 1, y - 1, x + w + 1, y + 12, alpha(0xFF0A0D10, a));
            round(g, x, y, x + w, y + 11, alpha(color, a));
            text(g, f, s, x + (w - f.width(s)) / 2, y + 2, alpha(0xFF1A1405, a), false);
            return w;
        }

        static void key(GuiGraphicsExtractor g, Font f, String s, int x, int y, float a) {
            int w = f.width(s) + 8;
            round(g, x, y, x + w, y + 11, alpha(0xFF34404B, a));
            rect(g, x + 1, y + 1, x + w - 1, y + 9, alpha(0xFF181E24, a));
            text(g, f, s, x + 4, y + 2, alpha(0xFFD0D8E0, a), false);
        }

        static void button(GuiGraphicsExtractor g, Font f, String label, int x, int y, int w, int h, boolean hover, float a) {
            round(g, x, y, x + w, y + h, alpha(hover ? 0xFF566877 : 0xFF34404B, a));
            rect(g, x + 1, y + 1, x + w - 1, y + h - 1, alpha(hover ? 0xFF212D35 : 0xFF161C21, a));
            rect(g, x + 2, y + 1, x + w - 2, y + 2, alpha(0xFFFFFFFF, (hover ? 0.16f : 0.08f) * a));
            text(g, f, label, x + (w - f.width(label)) / 2, y + (h - 8) / 2, alpha(hover ? 0xFFFFFFFF : 0xFFD0D8E0, a), false);
        }

        static void vgrad(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int top, int bottom, int strip) {
            if (x1 <= x0 || y1 <= y0) return;
            g.fillGradient(x0, y0, x1, y1, top, bottom);
        }

        static int clampInt(int v, int lo, int hi) { return v < lo ? lo : Math.min(v, hi); }

        // Ligne en un seul quad (rotation du pose) : indispensable pour les liens diagonaux.
        static void thickLine(GuiGraphicsExtractor g, float x0, float y0, float x1, float y1, float th, int c) {
            if (th < 1f) th = 1f;
            if (Math.abs(y1 - y0) < 0.01f) {
                rect(g, Math.round(Math.min(x0, x1)), Math.round(y0 - th / 2f),
                        Math.round(Math.max(x0, x1)) + 1, Math.round(y0 + th / 2f), c);
                return;
            }
            if (Math.abs(x1 - x0) < 0.01f) {
                rect(g, Math.round(x0 - th / 2f), Math.round(Math.min(y0, y1)),
                        Math.round(x0 + th / 2f), Math.round(Math.max(y0, y1)) + 1, c);
                return;
            }
            float dx = x1 - x0, dy = y1 - y0;
            float len = (float) Math.sqrt(dx * dx + dy * dy);
            g.pose().pushMatrix();
            g.pose().translate(x0, y0);
            g.pose().rotate((float) Math.atan2(dy, dx));
            g.fill(Math.round(-th / 2f), Math.round(-th / 2f), Math.round(len + th / 2f), Math.round(th / 2f), c);
            g.pose().popMatrix();
        }

        static void ring(GuiGraphicsExtractor g, int cx, int cy, int r, int c) {
            ringArc(g, cx, cy, r, 1, 0f, 360f, c);
        }

        static void ringArc(GuiGraphicsExtractor g, int cx, int cy, int r, int th, float a0deg, float a1deg, int c) {
            if (r < 1) return;
            float sweep = a1deg - a0deg;
            if (Math.abs(sweep) < 1f) return;
            int n = Math.max(8, Math.min(40, Math.round(Math.abs(sweep) / 14f)));
            for (int i = 0; i < n; i++) {
                double aa = Math.toRadians(a0deg + sweep * i / n);
                double ab = Math.toRadians(a0deg + sweep * (i + 1) / n);
                thickLine(g,
                        cx + (float) Math.cos(aa) * r, cy + (float) Math.sin(aa) * r,
                        cx + (float) Math.cos(ab) * r, cy + (float) Math.sin(ab) * r,
                        th, c);
            }
        }

        private Draw() {}
    }
}
