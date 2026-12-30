package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import static net.mcreator.uranium.UraniumReactor.data;
import static net.mcreator.uranium.UraniumReactor.facing;
import static net.mcreator.uranium.UraniumReactor.item;
import static net.mcreator.uranium.UraniumReactor.live;
import static net.mcreator.uranium.UraniumReactor.part;
import static net.mcreator.uranium.UraniumReactor.path;
import static net.mcreator.uranium.UraniumReactor.sound;

/**
 * Grandes machines en plusieurs blocs (2026-12-26, demande de Paul : « plusieurs generateurs et machines de craft en plusieurs blocs
 * comme la turbine »). Code personnalise verrouille ; meme principe que la turbine de UraniumReactor, qui suit aussi leurs controleurs.
 *
 *  - VAULT, Decay Vault (3 x 3 x 3, generateur) : un Decay Core au centre. Barres usagees et dechets donnent un courant faible mais continu
 *    et finissent en plomb. Sortie par un Turbine Power Port a la place d'un carter.
 *  - CASCADE, Enrichment Cascade (3 de large, 4 de haut, 3 de profond) : deux Cascade Rotors l'un sur l'autre. Hexafluorure -> uranium enrichi.
 *  - FOUNDRY, Arc Foundry (5 de large, 4 de haut, 3 de profond) : trois Arc Electrodes au-dessus de trois cases vides. Acier en masse.
 *  Les deux dernieres recoivent leur energie par un Machine Energy Port a la place d'un carter.
 *
 *  - FUSION, Fusion Reactor (7 x 3 x 7, generateur, 2026-12-27) : un anneau vide entre des aimants. Ne brule que des lingots de plutonium. Il faut de l'energie pour
 *    l'allumer (Machine Energy Port), de l'eau (Turbine Condenser) et des sorties (Turbine Power Port). Trop chaud : il s'arrete, rien n'explose.
 *    Refroidissement refait le 2026-12-29 (demande de Paul) : l'eau emporte d'autant plus de chaleur que le plasma est chaud, donc la temperature se pose toute seule quelque part.
 *    La vanne et la puissance se reglent a l'ecran (UraniumConsoles) ; entre FU_LOW et FU_HIGH, le reacteur rend FU_BONUS de plus.
 *
 *  - WATER, OIL : station de pompage et pompe a petrole (2026-12-29), voir UraniumOil.
 *
 *  - ORE, REFINERY, ACCELERATOR, ARMS : les usines du 2026-12-29, voir UraniumFactory.
 *
 * Tout le reste est du carter (Industrial Casing) ou de la vitre de turbine. Clic droit sur le controleur : ce qui manque, ou l'interface.
 * Entonnoirs et tuyaux : sur le controleur. Pour equilibrer : FUELS, CASCADE_*, SMELTS.
 */
@EventBusSubscriber(modid = UraniumMultiblocks.MODID)
public final class UraniumMultiblocks {
    public static final String MODID = "uranium";

    // ------------------------------------------------------------------ reglages
    /** Combustible du Decay Vault : FE/t et duree en ticks. */
    record Fuel(int fe, int ticks, String ash, int count) {}
    static final Map<String, Fuel> FUELS = Map.of(
            "spentfuelrod", new Fuel(320, 6000, "lingotdeplomb", 1),
            "fissionwaste", new Fuel(160, 2400, "pepitedeplomb", 2),
            "vitrified_waste", new Fuel(200, 6000, "lingotdeplomb", 1));
    static final int CASCADE_FE = 60, CASCADE_TICKS = 160;
    static final float CASCADE_CHANCE = 0.5f; // la centrifugeuse simple : 0,2
    record Smelt(String in, int n, String add, int m, String out, int count, int fe, int ticks) {}
    static final List<Smelt> SMELTS = List.of(
            new Smelt("minecraft:iron_ingot", 4, "minecraft:coal", 1, "uranium:steel", 6, 120, 200),
            new Smelt("minecraft:raw_iron", 2, "minecraft:coal", 1, "uranium:steel", 4, 120, 200),
            new Smelt("uranium:rusted_metal", 1, "", 0, "uranium:steel", 2, 90, 120),
            new Smelt("uranium:steel", 3, "uranium:thoriumingot", 1, "uranium:ordnance_steel", 4, 200, 240));

    // reacteur a fusion : FE/t produits, duree d'un lingot, energie d'allumage, repos force apres une surchauffe (ticks)
    static final int FU_FE = 12000, FU_BURN = 1200, FU_IGNITE = 4_000_000, FU_REST = 1200;
    // chaleur en % par tick : gagnee en marche (a 100 % de puissance), perdue seule, et retiree par chaque condenseur plein, vanne ouverte, a 100 % de chaleur
    static final double FU_HEAT = 0.35, FU_BASE = 0.05, FU_COOL = 0.375, FU_TANK = 8000;
    /** Eau bouillie par % de chaleur retire ; purge d'urgence : eau perdue et chaleur retiree ; temperature visee par la vanne automatique ; plage de bon rendement. */
    static final double FU_BOIL = 20, FU_FLUSH = 4000, FU_DROP = 50, FU_AIM = 60, FU_LOW = 45, FU_HIGH = 75, FU_BONUS = 1.15;
    /** Reglages de puissance : production, chaleur et plutonium suivent ensemble. */
    static final double[] FU_POWER = {0.5, 1, 1.5};

    enum Kind {
        VAULT("vault_controller", "Decay Vault", 3, 3, 0x7DFF5A, "turbine_power_port", new int[][]{{66, 37}}, new int[][]{{126, 37}}),
        CASCADE("cascade_controller", "Enrichment Cascade", 3, 4, 0x5AD8FF, "machine_port", new int[][]{{66, 37}}, new int[][]{{126, 26}, {126, 48}}),
        FOUNDRY("foundry_controller", "Arc Foundry", 5, 4, 0xFF8A2A, "machine_port", new int[][]{{66, 26}, {66, 48}}, new int[][]{{126, 37}}),
        FUSION("fusion_controller", "Fusion Reactor", 7, 3, 0xC77DFF, "turbine_power_port", new int[][]{{18, 170}}, new int[][]{}),
        // les quatre usines du 2026-12-29 : recettes dans UraniumFactory
        ORE("ore_plant_controller", "Ore Processing Plant", 5, 3, 0xFFB03A, "machine_port", new int[][]{{48, 16}, {48, 34}, {48, 52}}, new int[][]{{126, 16}, {126, 34}, {126, 52}}),
        REFINERY("refinery_controller", "Oil Refinery", 5, 7, 0xFF9A2A, "machine_port", new int[][]{{56, 26}, {56, 48}}, new int[][]{{126, 16}, {126, 34}, {126, 52}}),
        ACCELERATOR("accelerator_controller", "Particle Accelerator", 9, 3, 0xC77DFF, "machine_port", new int[][]{{56, 26}, {56, 48}}, new int[][]{{132, 37}}),
        ARMS("arms_factory_controller", "Arms Factory", 7, 3, 0xFF6A3A, "machine_port", new int[][]{{30, 16}, {48, 16}, {30, 34}, {48, 34}, {30, 52}, {48, 52}}, new int[][]{{126, 34}, {126, 52}}),
        WATER("water_pump_controller", "Pumping Station", 5, 3, 0x4FB4FF, "machine_port", new int[][]{}, new int[][]{}),
        OIL("oil_pump_controller", "Pumpjack", 3, 5, 0xE0A040, "machine_port", new int[][]{{18, 166}}, new int[][]{{18, 204}}),
        GATE("wasteland_gate", "Wasteland Gate", 7, 8, 0xA8FF3A, "gate_frame", new int[][]{}, new int[][]{}), // la porte du Wasteland : UraniumGate
        CLIMATE("climate_plant_controller", "Climate Plant", 5, 4, 0x6AD8FF, "machine_port", new int[][]{}, new int[][]{}), // clim, 240 kW : UraniumClimate
        // les ateliers (2026-12-29, demande de Paul : « met la grande majorite des machines post thorium en plusieurs blocs », puis « varie leurs tailles ») : UraniumWorkshops.
        // Plan : couches du bas vers le haut, rangees de l'avant vers l'arriere ; # carter, . vide, C la machine, les autres lettres : HEARTS. La machine est toujours au premier rang.
        CRUSHER("crusher", "Crusher", 0xFFB03A, "crushing", 1, "C", "D"),
        CENTRIFUGE("centrifuge", "Centrifuge", 0x5AD8FF, "centrifugation", 1, "C#", "#R"),
        SPLITTER("splitter", "Mineral Separator", 0xC9A26A, "separating", 1, "HCV", "###"),
        PROCESSING("closedindustrialprocessingunit", "Industrial Processing Unit", 0x7DFF5A, "processing", 1, "#C#/HVD", "###/###"),
        CRYSTALLIZER("crystallizer", "Crystallizer", 0x6AE8FF, "crystallizing", 1, "C", "V", "#"),
        ENCAPSULATOR("encapsulatingunit", "Encapsulating Unit", 0xB8FF7A, "encapsulating", 1, "CG"),
        XRF("xr_fanalyser", "XRF Analyser", 0x8FA8FF, "analysing", 1, "C", "G"),
        ELECTROLYZER("radiumelectrolyzer", "Radium Electrolyzer", 0xA8FF3A, "electrolyzing", 2, "VCV", "#E#"),
        POOL("coolingpool", "Cooling Pool", 0x4FB4FF, "cooling", 2, "###/###/###/###", "#C#/#.#/#W#/###"),
        REPROCESSING("reprocessingplant", "Reprocessing Plant", 0xFFD24A, "reprocessing", 2, "#####/#####/#####/#####", "##C##/#V.V#/#G.G#/#####", "#####/#####/#####/#####"),
        CALCINATION("calcinationfurnace", "Calcination Furnace", 0xFF8A2A, "calcining", 2, "C#/HD", "##/##"),
        VITRIFIER("vitrifier", "Vitrifier", 0xFFB347, "vitrifying", 2, "#C#/EHE", "###/###"),
        PURIFIER("plutoniumpurifier", "Plutonium Purifier", 0xC77DFF, "purifying", 2, "CV", "#V", "#V"),
        MOX("moxfabricator", "MOX Fabricator", 0xE0D04A, "blending", 3, "#C#/GDG"),
        PU_FOUNDRY("plutoniumfoundry", "Plutonium Foundry", 0xFF5A3C, "forging", 3, "###/###/###", "#C#/#G#/###", "###/EEE/###"),
        DISSOLVER("poloniumdissolver", "Target Dissolver", 0xFFE04A, "dissolving", 2, "C/V", "#/#"),
        DEPOSITION("depositioncell", "Deposition Cell", 0xE0884A, "plating", 3, "CE", "##"),
        SUBLIMATION("sublimationfurnace", "Vacuum Sublimation Furnace", 0xFF6AA8, "subliming", 2, "C", "H", "V"),
        EXTRACTOR("hotwaterextractor", "Hot Water Extractor", 0x4FC8E0, "extracting", 2, "VCV", "#W#"),
        COLUMN("distillationcolumn", "Distillation Column", 0xE0A040, "distilling", 3, "C", "H", "V", "V", "V", "#"),
        CRACKER("steamcracker", "Steam Cracker", 0xFF7A4A, "cracking", 2, "#C#/HVH", "###/#V#", "###/###"),
        POLYMER("polymerizationreactor", "Polymerization Reactor", 0x4FE0B0, "polymerizing", 3, "###/###/###", "#C#/#V#/###", "###/#V#/###"),
        // les huit suivantes (2026-12-29) : tres petites ; les deux du debut du jeu n'ont que des blocs faits a l'etabli. Sans propriete d'avancement : la machine attend seulement d'etre complete.
        IRRADIATION("irradiationchannel", "Irradiation Channel", 0x7DFFB0, "irradiating", 12, "C/#/#"),
        SHAPER("shaper", "Shaper", 0xFF5FA2, "shaping", 1, "C", "I"),
        FURNACE("metallurgicalfurnace", "Metallurgical Furnace", 0xFF8A3A, "smelting", 1, "CB", "BB"),
        TELEPORTER("teleporteur", "Teleporter", 0x9A5CFF, "", 1, "#C#", "#.#", "###"),
        RACK("server_rack", "Compute Rack", 0x4F9CFF, "", 1, "C", "#"),
        ASSEMBLER("crafting_assembler", "Crafting Assembler", 0xFFC04A, "", 1, "C#", "##"),
        BENCH("gunsmith_bench", "Gunsmith Bench", 0xE0A040, "", 1, "TCT"),
        SHOWER("decontamination_shower", "Decontamination Shower", 0x5AC8FF, "", 1, "#", ".", ".", "C");

        final String id, title, port;
        final int width, height, color;
        final int[][] in, out;
        /** Atelier : propriete d'avancement de la machine, ticks entre deux pas, plan. */
        String prop = "";
        int period = 1;
        String[][] plan;
        /** Ateliers : couche et colonne de la machine dans son plan ; le grand modele a la machine pour origine. */
        int low = 1, col;
        Kind(String id, String title, int color, String prop, int period, String... layers) {
            this(id, title, layers[0].split("/")[0].length(), layers.length, color, "machine_port", new int[][]{}, new int[][]{});
            this.prop = prop;
            this.period = period;
            plan = new String[layers.length][];
            for (int i = 0; i < layers.length; i++) plan[i] = layers[i].split("/");
            for (int i = 0; i < layers.length; i++) { int at = plan[i][0].indexOf('C'); if (at >= 0) { low = i; col = at; } }
        }
        Kind(String id, String title, int width, int height, int color, String port, int[][] in, int[][] out) { this.id = id; this.title = title; this.width = width; this.height = height; this.color = color; this.port = port; this.in = in; this.out = out; col = width / 2; }

        static final Map<Character, String> HEARTS = Map.ofEntries(Map.entry('D', "crusher_drum"), Map.entry('R', "cascade_rotor"), Map.entry('E', "arc_electrode"), Map.entry('W', "waterpump"), Map.entry('V', "process_vessel"), Map.entry('H', "heating_core"), Map.entry('G', "glovebox_core"), Map.entry('S', "scroll_compressor"), Map.entry('B', "minecraft:bricks"), Map.entry('I', "minecraft:iron_block"), Map.entry('T', "minecraft:crafting_table"));
        /** Une machine d'avant, dans sa coque. */
        boolean work() { return plan != null; }
        /** Une machine a avancement, que sa coque accelere ; les autres (baie, douche...) attendent seulement d'etre completes. */
        boolean steps() { return !prop.isEmpty(); }
        /** Bornes du plan depuis la machine, celles du haut exclues : r (droite), u (haut), i (arriere). */
        int r0() { return -col; }
        int r1() { return width - col; }
        int u0() { return -low; }
        int u1() { return height - low; }
        /** Centre du grand modele. */
        BlockPos origin(BlockPos c, Direction f) { return work() ? c : UraniumReactor.part(c, f, depth() / 2, 0, mid()); }
        String size() { return width + "x" + height + "x" + depth(); }
        /** Nom d'un bloc pour les plans : ceux du jeu de base gardent « minecraft: ». */
        static String name(net.minecraft.world.level.block.state.BlockState s) { String p = path(s); if (!p.isEmpty() || s.isAir()) return p; var id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()); return id.getNamespace().equals("minecraft") ? id.toString() : ""; }
        static net.minecraft.world.item.Item part(String id) { return id.contains(":") ? net.minecraft.core.registries.BuiltInRegistries.ITEM.getValue(net.minecraft.resources.Identifier.parse(id)) : item(id); }

        int depth() { return plan != null ? plan[0].length : switch (this) { case CLIMATE -> 5; case FUSION, ORE, OIL -> 7; case REFINERY, ARMS -> 5; case ACCELERATOR -> 9; case GATE -> 1; default -> 3; }; }
        /** Hauteur du milieu, au-dessus du controleur. */
        int mid() { return big() ? (height - 3) / 2 : 0; }
        /** Devient un seul grand modele une fois construite. */
        boolean big() { return ordinal() >= FUSION.ordinal(); }
        /** Une usine : recettes dans UraniumFactory. */
        boolean plant() { return ordinal() > FUSION.ordinal() && this != GATE; } // ateliers et centrale de clim compris : memes pieces, meme animation
        /** Pompes : logique dans UraniumOil. */
        boolean pump() { return this == WATER || this == OIL; }
        /** Grand ecran dessine (UraniumConsoles), au lieu du cadre gris commun. */
        boolean console() { return this == FUSION || pump(); }
        String casing() { return this == GATE ? "gate_frame" : this == FUSION || this == ACCELERATOR ? "fusion_casing" : "industrial_casing"; }
        boolean shell(String has) { return has.equals(casing()) || has.equals("turbine_glass") || has.equals(port) || this == FUSION && (has.equals("machine_port") || has.equals("turbine_condenser")); }

        static Kind of(String id) { for (Kind k : values()) if (k.id.equals(id)) return k; return null; }

        /** Bloc voulu : i vers l'arriere, r vers la droite, u vers le haut, depuis le controleur. « shell » : carter, vitre ou port ; « any » : n'importe quoi. */
        String want(int i, int r, int u) {
            if (plan != null) { char c = plan[u + low][i].charAt(r + col); return c == '#' ? "shell" : c == '.' ? "" : c == 'C' ? id : HEARTS.get(c); }
            if (this == CLIMATE) return i > 0 && i < 4 && Math.abs(r) < 2 && (u == 0 || u == 1) ? u == 0 && r != 0 && i != 2 ? "scroll_compressor" : "" : "shell";
            if (this == GATE) return u < 0 ? "any" : u == 0 || u == 6 || Math.abs(r) == 3 ? "gate_frame" : ""; // u = -1 : le sol
            if (this == FUSION) {
                int a = Math.abs(r), b = Math.abs(i - 3), d = Math.max(a, b);
                if (a == 3 && b == 3) return "any"; // les quatre coins sont coupes
                return d == 3 ? "shell" : u == 0 ? d == 2 ? "" : "fusion_magnet" : d == 2 ? "fusion_magnet" : "shell";
            }
            if (this == ORE) return i > 0 && i < 6 && u == 0 && Math.abs(r) < 2 ? r == 0 ? "crusher_drum" : "" : "shell";
            if (this == REFINERY) return Math.abs(r) == 2 && i % 4 == 0 ? "any" : u < 0 || u > 4 || Math.abs(r) == 2 || i % 4 == 0 ? "shell" : r == 0 && i == 2 ? "refinery_tray" : "";
            if (this == WATER) return i == 1 && u == 0 && Math.abs(r) == 1 ? "waterpump" : "shell";
            if (this == OIL) { // socle, gaine du puits, deux montants, carter du moteur, et le balancier en haut
                if (i == 5 && r == 0 && u < 1) return "drill_pipe";
                if (u < 0 || u < 3 && i == 3 && r != 0 || u == 0 && r == 0 && (i == 1 || i == 2)) return "shell";
                return u == 3 && r == 0 && i > 0 && i < 6 ? "walking_beam" : "";
            }
            if (this == ARMS) return u == 0 && Math.abs(r) < 3 && i > 0 && i < 4 ? i == 2 && r % 2 == 0 ? "assembly_arm" : "" : "shell";
            if (this == ACCELERATOR) {
                int a = Math.abs(r), b = Math.abs(i - 4), d = Math.max(a, b);
                if (a == 4 && b == 4) return "any";
                if (d < 2) return u < 0 ? "shell" : u == 0 && d == 0 ? "collision_chamber" : "any";
                return d == 3 && u == 0 ? "accelerator_coil" : "shell";
            }
            if (i != 1) return "shell";
            return switch (this) {
                case VAULT -> r == 0 && u == 0 ? "decay_core" : "shell";
                case CASCADE -> r == 0 && (u == 0 || u == 1) ? "cascade_rotor" : "shell";
                case FOUNDRY -> Math.abs(r) > 1 || u < 0 || u > 1 ? "shell" : u == 1 ? "arc_electrode" : "";
                default -> "shell"; // deja rendu plus haut
            };
        }
    }
    static final class Machine {
        boolean formed;
        BlockPos at;                                             // premier bloc qui manque
        final Map<String, Integer> missing = new LinkedHashMap<>();
        final List<BlockPos> ports = new ArrayList<>(), inlets = new ArrayList<>(), coolers = new ArrayList<>(), taps = new ArrayList<>(); // les trois derniers : fusion seulement. taps : pieces contre un tuyau ou une pompe
        int rate;                                                // FE/t au dernier tick (produit ou consomme)
        double valve, boil;                                      // fusion : ouverture de la vanne (0 a 1), eau bouillie par tick
        int wet;                                                 // fusion : condenseurs qui ont de l'eau
        final UraniumOil.Net net = new UraniumOil.Net();         // pompes seulement : tuyaux et machines servis
        long checked = Long.MIN_VALUE / 2;
        boolean seen;
    }

    private static final Map<Level, Map<BlockPos, Machine>> ALL = new WeakHashMap<>();
    static Machine machine(Level l, BlockPos p) { return ALL.computeIfAbsent(l, k -> new HashMap<>()).computeIfAbsent(p.immutable(), k -> new Machine()); }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent e) { ALL.clear(); }

    // ================================================================== construction
    static void check(ServerLevel l, BlockPos c, Kind k, Machine m) {
        if (k.big() && !UraniumStructures.loaded(l, c)) return; // a moitie chargee : ne rien conclure, la structure resterait ouverte
        m.ports.clear();
        m.inlets.clear();
        m.coolers.clear();
        m.missing.clear();
        m.at = null;
        Direction f = UraniumWorkshops.front(l, c, k);
        if (k.work() && !UraniumWorkshops.sameSize(l, c, k)) UraniumStructures.open(l, c); // coque d'un plan d'avant : ses blocs sont rendus
        for (int u = k.u0(); u < k.u1(); u++) for (int i = 0; i < k.depth(); i++) for (int r = k.r0(); r < k.r1(); r++) {
            if (i == 0 && u == 0 && r == 0) continue;
            BlockPos p = part(c, f, i, r, u);
            if (!l.isLoaded(p)) { m.missing.merge("chunk", 1, Integer::sum); continue; }
            String want = k.want(i, r, u), has = Kind.name(UraniumStructures.real(l, p));
            boolean ok = want.equals("any") || (want.isEmpty() ? UraniumStructures.real(l, p).isAir() : want.equals("shell") ? k.shell(has) : want.equals(has));
            if (ok) { if (has.equals(k.port)) m.ports.add(p); else if (k == Kind.FUSION && has.equals("machine_port")) m.inlets.add(p); else if (k == Kind.FUSION && has.equals("turbine_condenser")) m.coolers.add(p); continue; }
            m.missing.merge(want.isEmpty() ? "empty" : want.equals("shell") ? k.casing() : want, 1, Integer::sum);
            if (m.at == null) m.at = p;
        }
        if (m.missing.isEmpty()) { // tout est la, mais il faut un port a la place d'un carter
            if (k == Kind.FUSION && m.inlets.isEmpty()) m.missing.put("machine_port", 0);
            if (k == Kind.FUSION && m.coolers.isEmpty()) m.missing.put("turbine_condenser", 0);
            if (m.ports.isEmpty() && !k.work()) m.missing.put(k.port, 0); // un atelier prend aussi son courant par la machine elle-meme
        }
        boolean formed = m.missing.isEmpty(), first = m.checked < 0 || !m.seen;
        m.seen = true;
        boolean was = m.formed;
        if (formed != m.formed) {
            m.formed = formed;
            if (formed) {
                sound(l, c, "minecraft:block.beacon.activate", SoundSource.BLOCKS, 1, 0.8f);
                Vec v = center(c, f, k);
                UraniumVfx.fx(l, "build/" + k.id, new Vec3(v.x, v.y, v.z));
            }
        }
        UraniumReactor.set(l, c, "formed", formed);
        if (k.work()) UraniumWorkshops.formed(l, c, formed);
        if (k.big()) { if (formed) UraniumStructures.close(l, k.id, c, k.origin(c, f), f, 0); else if (was || first) UraniumStructures.open(l, c); }
        m.taps.clear();
        if (formed && (k == Kind.FUSION || k.work())) taps(l, c, f, k, m);
        if (k == Kind.CLIMATE && (formed != was || first)) UraniumClimate.plantChanged(l, c);
    }

    /** Une fois fermee, la fusion cache ses condenseurs : un tuyau ou une pompe contre n'importe quel cote compte donc aussi (2026-12-29). */
    private static void taps(ServerLevel l, BlockPos c, Direction f, Kind k, Machine m) {
        for (int u = k.u0(); u < k.u1(); u++) for (int i = 0; i < k.depth(); i++) for (int r = k.r0(); r < k.r1(); r++) {
            BlockPos p = part(c, f, i, r, u);
            BlockEntity be = m.coolers.contains(p) ? null : l.getBlockEntity(p);
            if (be == null) continue;
            for (Direction d : Direction.values()) {
                BlockPos q = p.relative(d);
                String s = l.isLoaded(q) ? path(l.getBlockState(q)) : "";
                if (!s.startsWith("coolantpipe") && !s.equals("waterpump")) continue;
                UraniumReactor.sink(l, p, 400);
                m.taps.add(p);
                break;
            }
        }
    }

    /** Un seau d'eau sur la fusion, ou sur un condenseur de turbine. */
    private static boolean pour(ServerPlayer p, ServerLevel l, List<BlockPos> coolers) {
        if (!p.getMainHandItem().is(net.minecraft.world.item.Items.WATER_BUCKET)) return false;
        CompoundTag w = driest(l, coolers);
        if (w == null || w.getDoubleOr("rcWater", 0) > FU_TANK - 1000) { p.sendOverlayMessage(Component.literal("The condensers are full")); return true; }
        w.putDouble("rcWater", w.getDoubleOr("rcWater", 0) + 1000);
        if (!p.isCreative()) p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(net.minecraft.world.item.Items.BUCKET));
        sound(l, p.blockPosition(), "minecraft:item.bucket.empty", SoundSource.BLOCKS, 1, 1);
        p.sendOverlayMessage(Component.literal("Water: " + (int) (100 * water(l, coolers)) + "%"));
        return true;
    }
    private static CompoundTag driest(ServerLevel l, List<BlockPos> coolers) {
        CompoundTag o = null;
        for (BlockPos p : coolers) { CompoundTag w = l.isLoaded(p) ? data(l, p) : null; if (w != null && (o == null || w.getDoubleOr("rcWater", 0) < o.getDoubleOr("rcWater", 0))) o = w; }
        return o;
    }
    /** Eau des condenseurs, de 0 a 1. */
    static double water(ServerLevel l, List<BlockPos> coolers) { double q = 0; for (BlockPos p : coolers) { CompoundTag w = l.isLoaded(p) ? data(l, p) : null; if (w != null) q += w.getDoubleOr("rcWater", 0); } return coolers.isEmpty() ? 0 : Math.min(1, q / (FU_TANK * coolers.size())); }

    record Vec(double x, double y, double z) {}
    static Vec center(BlockPos c, Direction f, Kind k) {
        if (k.work()) { BlockPos a = part(c, f, 0, k.r0(), k.u0()), b = part(c, f, k.depth() - 1, k.r1() - 1, k.u1() - 1); return new Vec((a.getX() + b.getX() + 1) / 2.0, (a.getY() + b.getY() + 1) / 2.0, (a.getZ() + b.getZ() + 1) / 2.0); }
        BlockPos p = part(c, f, k.depth() / 2, 0, 0); return new Vec(p.getX() + 0.5, p.getY() + (k.height - 2) / 2.0, p.getZ() + 0.5); }

    /** Appele par UraniumReactor.tick, une fois par tick et par monde. */
    static void tick(ServerLevel l) {
        for (Kind k : Kind.values()) for (BlockPos p : live(l, k.id)) {
            Machine m = machine(l, p);
            long now = l.getGameTime();
            if (now - m.checked >= 20 || now < m.checked) { m.checked = now; check(l, p, k, m); }
            m.rate = 0;
            if (k.work()) UraniumWorkshops.tick(l, p, k, m, now);
            else if (k == Kind.CLIMATE) { if (m.formed) { double v = UraniumClimate.load(l, p); m.rate = v > 0 ? 1 : 0; if (v > 0) UraniumWorkshops.effects(l, p, UraniumReactor.facing(l.getBlockState(p)), k, now); } }
            else if (m.formed && l.getBlockEntity(p) instanceof Container inv) run(l, p, k, m, inv, data(l, p), now);
            else m.net.state = 0;
            if (k == Kind.GATE) UraniumGate.tick(l, p, m.formed, now);
            if (m.formed && k.plant() && now % 10 == 0) { Direction f = UraniumWorkshops.front(l, p, k); UraniumStructures.power(l, k.id, k.origin(p, f), f, m.rate > 0 ? 2 : 0); }
        }
        for (BlockPos p : live(l, "machine_port")) if (l.getBlockEntity(p) != null) UraniumGrid.acceptCables(l.getBlockEntity(p));
        Map<BlockPos, Machine> known = ALL.get(l);
        if (known != null && l.getGameTime() % 20 == 0) known.keySet().removeIf(p -> l.isLoaded(p) && Kind.of(path(l.getBlockState(p))) == null);
    }

    // ================================================================== fonctionnement
    /** « mbLeft » : ticks restants, « mbTotal » : duree, « mbFe » : FE/t, « mbOut » : produit attendu. Garde dans l'entite de bloc. */
    private static void run(ServerLevel l, BlockPos c, Kind k, Machine m, Container inv, CompoundTag d, long now) {
        if (k == Kind.FUSION) { fusion(l, c, m, inv, d, now); return; }
        if (k.pump()) { UraniumOil.pump(l, c, k, m, inv, d, now); return; }
        int left = d.getIntOr("mbLeft", 0), fe = d.getIntOr("mbFe", 0);
        if (left <= 0) {
            if (!start(k, inv, d)) return;
            left = d.getIntOr("mbLeft", 0);
            fe = d.getIntOr("mbFe", 0);
        }
        if (k == Kind.VAULT) {
            if (room(l, m) < fe) return; // reserves pleines : la cuve attend, rien n'est perdu
            m.rate = move(l, m, fe, true);
        } else {
            if (stored(l, m) < fe) return;
            m.rate = move(l, m, fe, false);
        }
        d.putInt("mbLeft", --left);
        if (left <= 0) finish(l, k, inv, d);
        BlockEntity be = l.getBlockEntity(c);
        if (be != null) be.setChanged();
        effects(l, c, k, now);
    }

    /** « fuCharge » : FE d'allumage, « fuHeat » : chaleur en %, « fuRest » : repos apres surchauffe, « fuOff » : arrete par le joueur, « mbLeft » : ticks du lingot en cours,
     *  « fuPower » : reglage de puissance (0 a 2, 1 au depart), « fuFlow » : vanne (0 automatique, 1 a 3 tiers), « fuFlush » : purge demandee. */
    private static void fusion(ServerLevel l, BlockPos c, Machine m, Container inv, CompoundTag d, long now) {
        double heat = d.getDoubleOr("fuHeat", 0);
        int level = Mth.clamp(d.getIntOr("fuPower", 1), 0, 2), mode = Mth.clamp(d.getIntOr("fuFlow", 0), 0, 3), made = made(heat, level);
        int charge = d.getIntOr("fuCharge", 0), left = d.getIntOr("mbLeft", 0), rest = d.getIntOr("fuRest", 0);
        boolean fuel = left > 0 || inv.getItem(0).is(item("plutoniumingot")), burning = false;
        if (rest > 0) rest--;
        for (BlockPos p : m.taps) { // l'eau recue par la coque va au condenseur le moins plein
            CompoundTag w = l.isLoaded(p) ? data(l, p) : null, to = driest(l, m.coolers);
            double q = w == null || to == null ? 0 : Math.min(w.getDoubleOr("rcWater", 0), FU_TANK - to.getDoubleOr("rcWater", 0));
            if (q <= 0) continue;
            w.putDouble("rcWater", w.getDoubleOr("rcWater", 0) - q);
            to.putDouble("rcWater", to.getDoubleOr("rcWater", 0) + q);
        }
        if (rest > 0 || !fuel || d.getBooleanOr("fuOff", false) || l.hasNeighborSignal(c)) charge = Math.max(0, charge - FU_IGNITE / 200); // le plasma retombe en dix secondes
        else if (charge < FU_IGNITE) {
            int got = move(handlers(l, m.inlets), Math.min(20000, FU_IGNITE - charge), false);
            charge += got;
            m.rate = got;
            if (got > 0 && charge >= FU_IGNITE) sound(l, c, "minecraft:entity.warden.sonic_boom", SoundSource.BLOCKS, 1.5f, 0.6f);
        } else if (room(l, m) >= made) { // sorties pleines : le plasma attend, rien n'est perdu
            if (left <= 0) { inv.getItem(0).shrink(1); left = FU_BURN; }
            left = Math.max(0, left - (level == 1 ? 1 : level == 0 ? (int) (now & 1) : 1 + (int) (now & 1))); // un tick sur deux a 50 %, trois pour deux a 150 %
            m.rate = move(l, m, made, true);
            burning = true;
        }
        heat = Mth.clamp(heat + cool(l, m, heat, burning ? FU_HEAT * FU_POWER[level] : 0, mode, rest > 0 || d.getBooleanOr("fuOff", false) ? 0 : FU_AIM), 0, 100);
        if (m.boil > 0.5 && now % 8 == 0) for (BlockPos p : m.coolers) UraniumVfx.play(l, UraniumVfx.VAPOR, new Vec3(p.getX() + 0.5, p.getY() + 1.1, p.getZ() + 0.5), new Vec3(0, 0.06, 0), 0.8 + m.boil / 10, 0xE8F4FF);
        if (d.getBooleanOr("fuFlush", false)) { // purge : beaucoup d'eau d'un coup
            d.putBoolean("fuFlush", false);
            if (heat > 5 && drain(l, m.coolers, FU_FLUSH)) {
                heat = Math.max(5, heat - FU_DROP);
                sound(l, c, "minecraft:block.fire.extinguish", SoundSource.BLOCKS, 2, 0.8f);
                for (BlockPos p : m.coolers) for (int i = 0; i < 4; i++) UraniumVfx.play(l, UraniumVfx.VAPOR, new Vec3(p.getX() + 0.5, p.getY() + 1.1 + i * 0.4, p.getZ() + 0.5), new Vec3(0, 0.12, 0), 3, 0xFFFFFF);
            }
        }
        if (heat >= 100) {
            charge = 0;
            rest = FU_REST;
            sound(l, c, "minecraft:block.fire.extinguish", SoundSource.BLOCKS, 3, 0.5f);
            sound(l, c, "minecraft:block.beacon.deactivate", SoundSource.BLOCKS, 3, 0.5f);
            Vec v = center(c, facing(l.getBlockState(c)), Kind.FUSION);
            UraniumVfx.fx(l, "machine/fusion_overheat", new Vec3(v.x, v.y + 0.5, v.z));
        } else if (heat > 80 && now % 20 == 0) sound(l, c, "minecraft:block.note_block.bit", SoundSource.BLOCKS, 2, 0.6f);
        d.putDouble("fuHeat", heat);
        d.putInt("fuCharge", charge);
        d.putInt("fuRest", rest);
        d.putInt("mbLeft", left);
        d.putInt("mbTotal", FU_BURN);
        BlockEntity be = l.getBlockEntity(c);
        if (be != null) be.setChanged();
        if (now % 10 == 0) { Direction f = facing(l.getBlockState(c)); UraniumStructures.power(l, UraniumStructures.FUSION, part(c, f, 3, 0, 0), f, rest > 0 ? 3 : charge >= FU_IGNITE ? 2 : charge > 0 ? 1 : 0); }
        if (burning || charge > 0) plasma(l, c, now, (double) charge / FU_IGNITE, burning);
    }

    /** FE par tick a cette chaleur et a ce reglage : un peu plus dans la bonne plage. */
    static int made(double heat, int level) { return (int) (FU_FE * FU_POWER[level] * (heat >= FU_LOW && heat <= FU_HIGH ? FU_BONUS : 1)); }

    /**
     * Un tick du circuit d'eau ; rend la variation de chaleur. Un condenseur retire FU_COOL x vanne x chaleur : plus c'est chaud, plus l'eau emporte.
     * Vanne automatique : juste ce qu'il faut pour rester a « aim ». Sans eau, la chaleur monte et le reacteur finit par se couper.
     */
    private static double cool(ServerLevel l, Machine m, double heat, double gain, int mode, double aim) {
        m.wet = 0;
        for (BlockPos p : m.coolers) { CompoundTag w = l.isLoaded(p) ? data(l, p) : null; if (w != null && w.getDoubleOr("rcWater", 0) >= 1) m.wet++; }
        double full = m.wet * FU_COOL * heat / 100;
        m.valve = heat <= 0.5 ? 0 : mode > 0 ? mode / 3.0 : full <= 0 ? 1 : Mth.clamp((gain - FU_BASE + (heat - aim) * 0.02) / full, 0, 1);
        double out = full * m.valve;
        m.boil = out * FU_BOIL;
        if (m.boil > 0 && !drain(l, m.coolers, m.boil)) { out = 0; m.boil = 0; }
        return gain - FU_BASE - out;
    }

    /** Prend n mB d'eau, a chaque condenseur selon ce qu'il a. Faux, et rien de pris, s'il n'y en a pas assez. */
    private static boolean drain(ServerLevel l, List<BlockPos> coolers, double n) {
        List<CompoundTag> all = new ArrayList<>();
        double sum = 0;
        for (BlockPos p : coolers) { CompoundTag w = l.isLoaded(p) ? data(l, p) : null; if (w != null) { all.add(w); sum += w.getDoubleOr("rcWater", 0); } }
        if (sum < n) return false;
        for (CompoundTag w : all) { double q = n * w.getDoubleOr("rcWater", 0) / sum; w.putDouble("rcWater", w.getDoubleOr("rcWater", 0) - q); }
        return true;
    }

    /** L'anneau de plasma, dans les cases vides autour des aimants du centre. */
    private static void plasma(ServerLevel l, BlockPos c, long now, double power, boolean burning) {
        BlockPos o = part(c, facing(l.getBlockState(c)), 3, 0, 0);
        if (now % 3 == 0) UraniumVfx.fx(l, burning ? "machine/fusion_controller" : "machine/fusion_ignite", Vec3.atCenterOf(o), Vec3.ZERO, burning ? 1 : 0.5 + 0.5 * power, 0xC77DFF);
        if (burning && now % 60 == 0) sound(l, o, "minecraft:block.beacon.ambient", SoundSource.BLOCKS, 1.5f, 1.6f);
    }

    static boolean fits(ItemStack slot, ItemStack out) { return slot.isEmpty() || ItemStack.isSameItemSameComponents(slot, out) && slot.getCount() + out.getCount() <= slot.getMaxStackSize(); }
    private static void put(Container inv, int slot, ItemStack s) { if (inv.getItem(slot).isEmpty()) inv.setItem(slot, s); else inv.getItem(slot).grow(s.getCount()); }
    private static ItemStack of(String id, int n) { return new ItemStack(UraniumArmory.item(id), n); }

    /** Prend les ingredients et lance un cycle ; faux s'il manque quelque chose ou si la sortie est pleine. */
    static boolean start(Kind k, Container inv, CompoundTag d) {
        if (k.plant()) return UraniumFactory.start(k, inv, d);
        ItemStack a = inv.getItem(0);
        if (a.isEmpty()) return false;
        int fe, ticks, out = 0;
        switch (k) {
            case VAULT -> {
                Map.Entry<String, Fuel> f = FUELS.entrySet().stream().filter(x -> a.is(item(x.getKey()))).findFirst().orElse(null);
                if (f == null || !fits(inv.getItem(1), of(f.getValue().ash, f.getValue().count))) return false;
                a.shrink(1);
                fe = f.getValue().fe; ticks = f.getValue().ticks;
                d.putString("mbFuel", f.getKey());
            }
            case CASCADE -> {
                if (!a.is(item("uraniumhexafluoride")) || !fits(inv.getItem(1), of("enricheduranium", 1)) || !fits(inv.getItem(2), of("depleteduranium", 1))) return false;
                a.shrink(1);
                fe = CASCADE_FE; ticks = CASCADE_TICKS;
            }
            default -> { // FOUNDRY ; la fusion ne passe pas ici
                ItemStack b = inv.getItem(1);
                int i = 0;
                while (i < SMELTS.size()) { Smelt s = SMELTS.get(i); if (UraniumArmory.matches(a, s.in) && a.getCount() >= s.n && (s.m == 0 || UraniumArmory.matches(b, s.add) && b.getCount() >= s.m) && fits(inv.getItem(2), of(s.out, s.count))) break; i++; }
                if (i == SMELTS.size()) return false;
                Smelt s = SMELTS.get(i);
                a.shrink(s.n);
                if (s.m > 0) b.shrink(s.m);
                fe = s.fe; ticks = s.ticks; out = i;
            }
        }
        d.putInt("mbFe", fe);
        d.putInt("mbTotal", ticks);
        d.putInt("mbLeft", ticks);
        d.putInt("mbOut", out);
        return true;
    }

    private static void finish(ServerLevel l, Kind k, Container inv, CompoundTag d) {
        if (k.plant()) { UraniumFactory.finish(l, k, inv, d); return; }
        switch (k) {
            case VAULT -> { Fuel f = FUELS.get(d.getStringOr("mbFuel", "")); if (f != null) put(inv, 1, of(f.ash, f.count)); }
            case CASCADE -> { if (l.getRandom().nextFloat() < CASCADE_CHANCE) put(inv, 1, of("enricheduranium", 1)); put(inv, 2, of("depleteduranium", 1)); }
            default -> { Smelt s = SMELTS.get(Mth.clamp(d.getIntOr("mbOut", 0), 0, SMELTS.size() - 1)); put(inv, 2, of(s.out, s.count)); }
        }
    }

    private static List<EnergyHandler> handlers(ServerLevel l, Machine m) { return handlers(l, m.ports); }
    static List<EnergyHandler> handlers(ServerLevel l, List<BlockPos> at) { List<EnergyHandler> o = new ArrayList<>(); for (BlockPos p : at) { EnergyHandler h = l.isLoaded(p) ? UraniumGrid.energy(l, p, null) : null; if (h != null) o.add(h); } return o; }
    static long stored(ServerLevel l, Machine m) { long n = 0; for (EnergyHandler h : handlers(l, m)) n += h.getAmountAsLong(); return n; }
    static long room(ServerLevel l, Machine m) { long n = 0; for (EnergyHandler h : handlers(l, m)) n += h.getCapacityAsLong() - h.getAmountAsLong(); return n; }

    static EnergyHandler handler(ServerLevel l, BlockPos p) { return UraniumGrid.energy(l, p, null); }
    static int move(ServerLevel l, Machine m, int fe, boolean in) { return move(handlers(l, m), fe, in); }
    static int move(List<EnergyHandler> to, int fe, boolean in) {
        int left = fe;
        try (Transaction tx = Transaction.openRoot()) {
            for (EnergyHandler h : to) { if (left <= 0) break; left -= in ? h.insert(left, tx) : h.extract(left, tx); }
            tx.commit();
        }
        return fe - left;
    }

    private static void effects(ServerLevel l, BlockPos c, Kind k, long now) {
        Direction f = facing(l.getBlockState(c));
        if (k.plant()) { UraniumFactory.effects(l, c, f, k, now); return; }
        BlockPos p = part(c, f, 1, 0, 0);
        if (now % 5 == 0) UraniumVfx.fx(l, "machine/" + k.id, new Vec3(p.getX() + 0.5, p.getY() + (k.height - 2) / 2.0, p.getZ() + 0.5));
        switch (k) {
            case VAULT -> { if (now % 60 == 0) sound(l, p, "minecraft:block.beacon.ambient", SoundSource.BLOCKS, 0.7f, 0.5f); if (now % 10 == 0) UraniumVfx.play(l, UraniumVfx.EMBERS, new Vec3(p.getX() + 0.5, p.getY() + 2.1, p.getZ() + 0.5), Vec3.ZERO, 0.9, k.color); }
            case CASCADE -> { if (now % 24 == 0) sound(l, p, "minecraft:entity.breeze.idle_air", SoundSource.BLOCKS, 0.4f, 1.8f); if (now % 6 == 0) UraniumVfx.play(l, UraniumVfx.VAPOR, new Vec3(p.getX() + 0.5, p.getY() + 3.1, p.getZ() + 0.5), new Vec3(0, 0.05, 0), 1.2, 0xBFEAFF); }
            default -> {
                if (now % 12 == 0) sound(l, p, "minecraft:block.lava.ambient", SoundSource.BLOCKS, 0.8f, 0.7f);
                if (now % 30 == 0) sound(l, p, "minecraft:entity.firework_rocket.twinkle", SoundSource.BLOCKS, 0.5f, 0.5f);
                for (int r = -1; r <= 1; r++) { BlockPos q = part(c, f, 1, r, 0); if ((now + r * 2) % 5 == 0) UraniumVfx.play(l, UraniumVfx.CRACKLE, new Vec3(q.getX() + 0.5, q.getY() + 0.5, q.getZ() + 0.5), new Vec3(0, 0.06, 0), 1.6, UraniumVfx.FIRE); if ((now + r * 7) % 26 == 0) UraniumBosses.bolt(l, new Vec3(q.getX() + 0.5, q.getY() + 1, q.getZ() + 0.5), new Vec3(q.getX() + 0.5, q.getY() + 0.05, q.getZ() + 0.5), 4, 0xFFC27A); }
                if (now % 5 == 0) UraniumVfx.puffs(l, ParticleTypes.CAMPFIRE_COSY_SMOKE, p.getX() + 0.5, p.getY() + 3.1, p.getZ() + 0.5, 0, 0, 0.07, 0, 1);
            }
        }
    }

    // ================================================================== clic droit
    /** Priorite basse : le verrou de l'arbre technologique passe avant. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void use(PlayerInteractEvent.RightClickBlock e) {
        Kind k = Kind.of(path(e.getLevel().getBlockState(e.getPos())));
        if (k == null && !e.isCanceled() && e.getItemStack().is(net.minecraft.world.item.Items.WATER_BUCKET) && path(e.getLevel().getBlockState(e.getPos())).equals("turbine_condenser")) {
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.SUCCESS);
            if (e.getHand() == InteractionHand.MAIN_HAND && e.getEntity() instanceof ServerPlayer p && e.getLevel() instanceof ServerLevel l) pour(p, l, List.of(e.getPos()));
            return;
        }
        if (e.isCanceled() || k == null || e.getEntity().isShiftKeyDown() && !e.getItemStack().isEmpty()) return;
        if (k.work() && (!(e.getLevel() instanceof ServerLevel w) || UraniumWorkshops.free(w, e.getPos()))) return; // la machine ouvre son propre ecran
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l)) return;
        open(p, l, e.getPos().immutable());
    }

    /** Aussi appele par UraniumStructures : clic sur le grand modele. */
    static void open(ServerPlayer p, ServerLevel l, BlockPos at) {
        Kind k = Kind.of(path(l.getBlockState(at)));
        if (k == null) return;
        Machine m = machine(l, at);
        check(l, at, k, m);
        if (m.formed && k == Kind.FUSION && pour(p, l, m.coolers)) return;
        if (m.formed && UraniumOil.bucket(p, l, at, k)) return;
        if (k == Kind.CLIMATE && m.formed) { UraniumClimate.openPlant(p, at); return; }
        if (k.work() && UraniumWorkshops.free(l, at)) { UraniumWorkshops.open(p, l, at); return; }
        if (m.formed && k == Kind.GATE) { UraniumGate.use(p, l, at); return; }
        if (m.formed) { p.openMenu(new SimpleMenuProvider((id, inv, who) -> new Menu(id, inv, at), Component.literal(k.title)), b -> b.writeBlockPos(at)); return; }
        for (Component s : report(k, m)) p.sendSystemMessage(s);
        if (m.at != null) UraniumReactor.mark(l, p, m.at);
    }

    /** Ce qui manque, en clair. */
    static List<Component> report(Kind k, Machine m) {
        List<Component> out = new ArrayList<>();
        out.add(Component.literal(k.title + " (" + k.width + " wide, " + (k == Kind.GATE ? 7 : k.height) + " high, " + k.depth() + " deep) is not complete:").withStyle(ChatFormatting.GOLD));
        m.missing.forEach((id, n) -> out.add(Component.literal(id.equals("chunk") ? " - " + n + " block(s) too far away" : id.equals("empty") ? " - clear " + n + (k == Kind.GATE ? " block(s) in the opening" : k == Kind.FUSION ? " block(s) in the plasma ring" : k == Kind.OIL ? " block(s) around the beam" : k.plant() ? " block(s) inside" : " block(s) under the electrodes") : n == 0 ? " - swap one casing for a " : " - " + n + " x ")
                .append(id.equals("chunk") || id.equals("empty") ? Component.empty() : new ItemStack(Kind.part(id)).getHoverName()).withStyle(ChatFormatting.YELLOW)));
        if (m.at != null) out.add(Component.literal("First one: " + m.at.toShortString() + " (marked in orange)").withStyle(ChatFormatting.GRAY));
        return out;
    }

    // ================================================================== interface
    static MenuType<Menu> MENU;

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.MENU, h -> h.register(UraniumReactor.id("large_machine"), MENU = IMenuTypeExtension.create((id, inv, buf) -> new Menu(id, inv, buf.readBlockPos()))));
    }

    public static final class Menu extends AbstractContainerMenu {
        final BlockPos pos;
        final Kind kind;
        final Container box;
        /** progression en milliemes, FE stockes / 10, capacite / 10, FE par tick, formee, secondes restantes ; fusion : chaleur, etat (0 arret, 1 allumage, 2 marche, 3 repos), puis 9 eau en %, 10 vanne en %, 11 puissance, 12 reglage de la vanne, 13 condenseurs avec de l'eau, 14 condenseurs, 15 eau bouillie x10. Pompes : UraniumOil.info. Raffinerie : 6 = petrole brut en % */
        final ContainerData info;
        private final Level level;

        Menu(int id, Inventory inv, BlockPos pos) {
            super(MENU, id);
            this.pos = pos;
            level = inv.player.level();
            Kind k = Kind.of(path(level.getBlockState(pos)));
            kind = k == null ? Kind.VAULT : k;
            int n = kind.in.length + kind.out.length;
            box = level instanceof ServerLevel && level.getBlockEntity(pos) instanceof Container c && c.getContainerSize() >= n ? c : new SimpleContainer(n);
            for (int i = 0; i < kind.in.length; i++) addSlot(new Slot(box, i, kind.in[i][0], kind.in[i][1]));
            for (int i = 0; i < kind.out.length; i++) addSlot(new Slot(box, kind.in.length + i, kind.out[i][0], kind.out[i][1]) { @Override public boolean mayPlace(ItemStack s) { return false; } });
            for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + r * 9 + 9, (kind.console() ? 48 : 8) + c * 18, (kind.console() ? 154 : 84) + r * 18));
            for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, (kind.console() ? 48 : 8) + c * 18, kind.console() ? 212 : 142));
            info = !(level instanceof ServerLevel l) ? new SimpleContainerData(16) : new ContainerData() {
                @Override public int get(int i) {
                    Machine m = machine(l, pos);
                    CompoundTag d = data(l, pos);
                    if (kind.pump() && i != 1 && i != 2 && i != 3 && i != 4) return d == null ? 0 : UraniumOil.info(l, pos, kind, m, d, i);
                    if (kind == Kind.REFINERY && i == 6) return d == null ? 0 : 100 * d.getIntOr("oil", 0) / UraniumOil.TANK;
                    if (i > 9) return d == null ? 0 : switch (i) { case 10 -> (int) Math.round(100 * m.valve); case 11 -> d.getIntOr("fuPower", 1); case 12 -> d.getIntOr("fuFlow", 0); case 13 -> m.wet; case 14 -> m.coolers.size(); default -> (int) Math.round(10 * m.boil); };
                    int left = d == null ? 0 : d.getIntOr("mbLeft", 0), total = d == null ? 1 : Math.max(1, d.getIntOr("mbTotal", 1));
                    return switch (i) { case 9 -> kind == Kind.FUSION ? (int) (100 * water(l, m.coolers)) : 0; case 8 -> d == null || !d.getBooleanOr("faChosen", false) ? -1 : d.getIntOr("faPick", 0); case 0 -> kind == Kind.FUSION && state(d) < 2 ? (int) (1000L * d.getIntOr("fuCharge", 0) / FU_IGNITE) : left <= 0 ? 0 : 1000 - left * 1000 / total; case 1 -> (int) Math.min(32000, stored(l, m) / 10); case 2 -> (int) Math.min(32000, (stored(l, m) + room(l, m)) / 10); case 3 -> m.rate; case 4 -> m.formed ? 1 : 0; case 6 -> d == null ? 0 : (int) d.getDoubleOr("fuHeat", 0); case 7 -> state(d); default -> Math.min(32000, left / 20); };
                }
                @Override public void set(int i, int v) {}
                @Override public int getCount() { return 16; }
            };
            addDataSlots(info);
        }

        private static int state(CompoundTag d) { return d == null || d.getBooleanOr("fuOff", false) ? 0 : d.getIntOr("fuRest", 0) > 0 ? 3 : d.getIntOr("fuCharge", 0) >= FU_IGNITE ? 2 : 1; }

        /** Fusion : 0 marche / arret, 1 a 3 puissance, 4 a 7 vanne, 8 purge. Pompes : 0 marche / arret. */
        @Override public boolean clickMenuButton(Player p, int id) {
            if (kind == Kind.ARMS) { CompoundTag q = level instanceof ServerLevel l ? data(l, pos) : null; return q != null && p instanceof ServerPlayer sp && id > 0 && id < 5 && UraniumFactory.choose(sp, q, id); }
            CompoundTag d = kind.console() && level instanceof ServerLevel l ? data(l, pos) : null;
            if (d == null || id < 0 || id > (kind == Kind.FUSION ? 8 : 0)) return false;
            if (id == 0) d.putBoolean("fuOff", !d.getBooleanOr("fuOff", false));
            else if (id < 4) d.putInt("fuPower", id - 1);
            else if (id < 8) d.putInt("fuFlow", id - 4);
            else d.putBoolean("fuFlush", true);
            if (level.getBlockEntity(pos) instanceof BlockEntity be) be.setChanged();
            return true;
        }

        @Override public boolean stillValid(Player p) { return Kind.of(path(level.getBlockState(pos))) == kind && (pos.closerToCenterThan(p.position(), kind.big() ? 14 : 8) || UraniumComputer.reaches(p, pos)); }

        @Override
        public ItemStack quickMoveStack(Player p, int index) {
            Slot s = slots.get(index);
            if (!s.hasItem()) return ItemStack.EMPTY;
            ItemStack now = s.getItem(), old = now.copy();
            int n = kind.in.length + kind.out.length;
            if (index < n ? !moveItemStackTo(now, n, slots.size(), true) : !moveItemStackTo(now, 0, kind.in.length, false)) return ItemStack.EMPTY;
            if (now.isEmpty()) s.setByPlayer(ItemStack.EMPTY); else s.setChanged();
            return old;
        }
    }

    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static final class Client {
        @SubscribeEvent
        public static void screens(RegisterMenuScreensEvent e) { e.<Menu, AbstractContainerScreen<Menu>>register(MENU, (m, inv, title) -> m.kind.console() ? new UraniumConsoles.Console(m, inv, title) : new Screen(m, inv, title)); }

        /** Le meme ecran que les machines MCreator : UraniumMachineScreens.Panel. */
        static final class Screen extends UraniumMachineScreens.Panel<Menu> {
            private final List<UraniumMachineScreens.Rec> list = new ArrayList<>();
            Screen(Menu m, Inventory inv, Component title) {
                super(m, inv, title, 176, 166);
                for (UraniumFactory.Show s : UraniumFactory.shows(m.kind)) list.add(new UraniumMachineScreens.Rec(s.in(), s.out().isEmpty() ? List.of() : List.of(s.out()), s.out().isEmpty() ? List.of() : List.of(100), s.tip()));
            }

            @Override
            protected void init() {
                super.init();
                if (menu.kind == Kind.ARMS) { int[] id = {3, 1, 2, 4}, x = {70, 84, 116, 130}; String[] s = {"\u00ab", "\u2039", "\u203a", "\u00bb"}; for (int i = 0; i < 4; i++) { int n = id[i]; addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal(s[i]), b -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, n)).bounds(leftPos + x[i], topPos + 7, 13, 14).build(UraniumReactorClient.Steel::new)); } }
            }

            @Override List<UraniumMachineScreens.Rec> recipes() { return list; }
            @Override String help() { return UraniumFactory.how(menu.kind); }
            @Override
            UraniumMachineScreens.Art art() {
                return switch (menu.kind) {
                    case ORE -> UraniumMachineScreens.Art.CRUSH;
                    case CASCADE -> UraniumMachineScreens.Art.SPIN;
                    case FOUNDRY -> UraniumMachineScreens.Art.FORGE;
                    case REFINERY -> UraniumMachineScreens.Art.TOWER;
                    case VAULT -> UraniumMachineScreens.Art.VAULT;
                    case ACCELERATOR -> UraniumMachineScreens.Art.BEAM;
                    default -> UraniumMachineScreens.Art.PRINT;
                };
            }

            @Override
            UraniumMachineScreens.State read() {
                int fe = menu.info.get(3), left = menu.info.get(5), color = 0xFF000000 | menu.kind.color;
                boolean on = fe > 0, vault = menu.kind == Kind.VAULT, formed = menu.info.get(4) != 0, any = !input().isEmpty();
                List<UraniumMachineScreens.Gauge> g = new ArrayList<>();
                g.add(new UraniumMachineScreens.Gauge("FE", menu.info.get(1) / (double) Math.max(1, menu.info.get(2)), 0xFFFF4B4B, UraniumWires.num(menu.info.get(1) * 10L) + " / " + UraniumWires.num(menu.info.get(2) * 10L) + " FE" + (on ? "\n" + (vault ? "Gives " : "Uses ") + UraniumWires.num(fe) + " FE per tick" : "")));
                if (menu.kind == Kind.REFINERY) g.add(new UraniumMachineScreens.Gauge("OIL", menu.info.get(6) / 100.0, 0xFFE0A040, "Crude oil: " + menu.info.get(6) + "%\nPumpjacks and oil pipes fill it."));
                String s = !formed ? "Not complete" : on ? (vault ? "+" : "-") + UraniumWires.num(fe) + " FE/t" : menu.info.get(0) > 0 ? vault ? "Storage full" : "No power" : menu.kind == Kind.ARMS && menu.info.get(8) < 0 ? "Choose a recipe" : menu.kind == Kind.REFINERY && menu.info.get(6) >= 25 ? "Output full" : !any ? "Empty" : "Not enough";
                int lamp = !formed ? 0xFFFF4B4B : on ? 0xFF57D66B : any ? 0xFFF0B93A : 0xFF8C98A6;
                return new UraniumMachineScreens.State(menu.kind.title, color, menu.info.get(0) / 1000.0, on, s, lamp, g, formed ? "Feed it through the ports of its shell." : "A block of the shell is missing. Use the machine to see the plan.", left, "");
            }

            @Override
            void extra(GuiGraphicsExtractor g, int mx, int my) {
                if (menu.kind != Kind.ARMS) return; // la recette choisie, et ce qu'elle demande
                int n = menu.info.get(8), x = leftPos + 99, y = topPos + 6;
                if (n >= 0) g.item(new ItemStack(UraniumArmory.item(UraniumArmory.RECIPES.get(n % UraniumArmory.RECIPES.size()).item())), x, y);
                if (mx >= x && mx < x + 16 && my >= y && my < y + 16) g.setComponentTooltipForNextFrame(font, n < 0 ? List.of(Component.literal("Choose what to make with the arrows.")) : UraniumFactory.tip(n), mx, my);
            }
        }
    }

    private UraniumMultiblocks() {}

    /** Onglet creatif « Multiblocks » (2026-12-29) : chaque structure, ses pieces, et ce qui va avec. Les objets restent aussi dans leur onglet d'origine. */
    @EventBusSubscriber(modid = UraniumBosses.MODID)
    public static final class Tab {
        private static final String[] MORE = {"seismic_prospector", "oil_pipeline", "crude_oil_bucket", "coolantpipe", "steam_duct",
                "climate_outdoor_unit", "climate_indoor_unit", "climate_ceiling_unit", "refrigerant_line", "climate_panel", "climate_remote"};

        private Tab() {}

        @SubscribeEvent
        public static void register(net.neoforged.neoforge.registries.RegisterEvent e) {
            e.register(net.minecraft.core.registries.Registries.CREATIVE_MODE_TAB, UraniumReactor.id("multiblocks"), () -> net.minecraft.world.item.CreativeModeTab.builder()
                    .title(net.minecraft.network.chat.Component.literal("Multiblocks")).icon(() -> new net.minecraft.world.item.ItemStack(UraniumReactor.item("oil_pump_controller")))
                    .withTabsBefore(UraniumReactor.id("machinescreativetab")).withTabsAfter(UraniumReactor.id("energycreativetab"))
                    .displayItems((p, out) -> {
                        // d'abord les controleurs, puis les pieces ; un meme objet deux fois ferait planter l'onglet
                        java.util.Set<String> ids = new java.util.LinkedHashSet<>();
                        for (UraniumBlueprints.Plan q : UraniumBlueprints.all()) ids.add(q.main());
                        for (UraniumBlueprints.Plan q : UraniumBlueprints.all()) for (UraniumBlueprints.Cell c : q.cells()) ids.add(c.id());
                        ids.addAll(java.util.List.of(MORE));
                        ids.removeIf(id -> id.contains(":")); // les blocs du jeu de base ont deja leur onglet
                        for (String id : ids) if (!id.isEmpty() && UraniumReactor.item(id) != net.minecraft.world.item.Items.AIR) out.accept(UraniumReactor.item(id));
                    }).build());
        }
    }
}
