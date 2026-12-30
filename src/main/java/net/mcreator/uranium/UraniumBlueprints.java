package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * Plans de montage des structures (2026-12-27, demande de Paul : « How to build »). Code personnalise verrouille.
 *
 * Les cases viennent des regles que le jeu verifie (UraniumMultiblocks.Kind.want, UraniumReactor.want, UraniumReactor.LENGTH, UraniumPower.pillars, UraniumGenesis.Frame) : changer une regle
 * change le plan. Seul le choix des carters remplaces par une vitre, un port ou un condenseur est ecrit ici (« swap »).
 * L'ecran est PonderScreen, dans UraniumTechTree. Nouvelle structure : un plan dans ALL, avec le noeud de son controleur ; tools/atelier/audit_arbre.js le reclame.
 */
public final class UraniumBlueprints {
    enum Role {
        CONTROLLER("Controller", 0xFFF2C94C), CORE("Inside", 0xFFC77DFF), AROUND("Outside the shell", 0xFF6AE8FF), OUT("Power out", 0xFF58D26E), IN("Power in", 0xFFFF8A2A), WATER("Water in", 0xFF4DA3FF), STEAM("Steam in", 0xFFE8EDF1),
        SHELL("Shell", 0xFF8A939C), GLASS("Shell, casing or glass", 0xFF9FD3E0), EMPTY("Keep empty", 0xFFE0443A);

        final String label;
        final int color;
        Role(String label, int color) { this.label = label; this.color = color; }
        boolean port() { return this == OUT || this == IN || this == WATER || this == STEAM; }
        boolean wall() { return this == SHELL || this == GLASS; }
    }

    /** x vers l'est, y vers le haut, z vers l'arriere : la face avant est en z = 0, comme un controleur tourne vers le nord. */
    record Cell(String id, int x, int y, int z, Role role) {}

    /** node : noeud de l'arbre ; size : nom de la taille s'il y en a plusieurs ; inside, ports, done : textes des etapes ; rules : regles de formation. */
    record Plan(String node, String main, String size, List<Cell> cells, String inside, String ports, String done, List<String> rules) {
        int width() { return cells.stream().mapToInt(Cell::x).max().orElse(0) + 1; }
        int height() { return cells.stream().mapToInt(Cell::y).max().orElse(0) + 1; }
        int depth() { return cells.stream().mapToInt(Cell::z).max().orElse(0) + 1; }
        /** Pieces a fabriquer, la plus nombreuse d'abord ; le controleur en tete. */
        Map<String, Integer> parts(int layer) {
            Map<String, Integer> n = new LinkedHashMap<>(), out = new LinkedHashMap<>();
            for (Cell c : cells) if (c.role != Role.EMPTY && (layer < 0 || c.y == layer)) n.merge(c.id, 1, Integer::sum);
            if (n.containsKey(main)) out.put(main, n.get(main));
            n.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).forEach(e -> out.putIfAbsent(e.getKey(), e.getValue()));
            return out;
        }
        Role role(String id) { for (Cell c : cells) if (c.id.equals(id)) return c.role; return Role.SHELL; }
    }

    private static Role role(String id, String main) {
        if (id.equals(main)) return Role.CONTROLLER;
        return switch (id) {
            case "" -> Role.EMPTY;
            case "turbine_glass" -> Role.GLASS;
            case "turbine_power_port" -> Role.OUT;
            case "machine_port" -> Role.IN;
            case "turbine_condenser", "waterpump" -> Role.WATER;
            case "turbine_inlet" -> Role.STEAM;
            case "industrial_casing", "reactor_casing", "reinforcedconcrete", "fusion_casing", "turbine_casing", UraniumPower.SHELL, UraniumGenesis.FRAME, "gate_frame" -> Role.SHELL;
            default -> Role.CORE;
        };
    }

    /** swap : « i r u » (arriere, droite, haut depuis le controleur) -> bloc pose a la place d'un carter. */
    private static Plan large(UraniumMultiblocks.Kind k, String node, Map<String, String> swap, String inside, String ports, String done, String... rules) {
        List<Cell> cells = new ArrayList<>();
        for (int u = k.u0(); u < k.u1(); u++) for (int i = 0; i < k.depth(); i++) for (int r = k.r0(); r < k.r1(); r++) {
            String want = i == 0 && r == 0 && u == 0 ? k.id : k.want(i, r, u);
            if (want.equals("any")) continue;
            String id = want.equals("shell") ? swap.getOrDefault(i + " " + r + " " + u, k.casing()) : want;
            cells.add(new Cell(id, r - k.r0(), u - k.u0(), i, role(id, k.id)));
        }
        return new Plan(node, k.id, "", cells, inside, ports, done, List.of(rules));
    }

    /** Noeud de l'arbre de chaque atelier. */
    private static final Map<String, String> NODES = Map.ofEntries(Map.entry("crusher", "crusher"), Map.entry("centrifuge", "centrifuge"), Map.entry("splitter", "splitter"), Map.entry("closedindustrialprocessingunit", "closed"), Map.entry("crystallizer", "crystallizer"), Map.entry("encapsulatingunit", "encapsulating"), Map.entry("xr_fanalyser", "xrf"), Map.entry("radiumelectrolyzer", "ra_electrolyzer"), Map.entry("coolingpool", "cooling_pool"), Map.entry("reprocessingplant", "reprocessing"), Map.entry("calcinationfurnace", "calcination"), Map.entry("vitrifier", "vitrifier"), Map.entry("plutoniumpurifier", "pu_purifier"), Map.entry("moxfabricator", "mox_fab"), Map.entry("plutoniumfoundry", "pu_foundry"), Map.entry("poloniumdissolver", "po_dissolver"), Map.entry("depositioncell", "po_cell"), Map.entry("sublimationfurnace", "po_furnace"), Map.entry("hotwaterextractor", "pl_extractor"), Map.entry("distillationcolumn", "pl_column"), Map.entry("steamcracker", "pl_cracker"), Map.entry("polymerizationreactor", "pl_reactor"), Map.entry("irradiationchannel", "po_channel"), Map.entry("shaper", "shaper"), Map.entry("metallurgicalfurnace", "th_furnace"), Map.entry("teleporteur", "teleporter"), Map.entry("server_rack", "cl_rack"), Map.entry("crafting_assembler", "st_assembler"), Map.entry("gunsmith_bench", "ar_bench"), Map.entry("decontamination_shower", "md_shower"));

    /** Atelier : le plan est dans UraniumMultiblocks.Kind ; le port d'energie est au choix, a l'arriere si la coque a assez de carters. */
    private static Plan workshop(UraniumMultiblocks.Kind k) {
        Map<String, Integer> hearts = new LinkedHashMap<>();
        boolean empty = false;
        List<String> walls = new ArrayList<>();
        for (int u = k.u0(); u < k.u1(); u++) for (int i = 0; i < k.depth(); i++) for (int r = k.r0(); r < k.r1(); r++) {
            String want = i == 0 && r == 0 && u == 0 ? k.id : k.want(i, r, u);
            if (want.isEmpty()) empty = true; else if (want.equals("shell")) walls.add(i + " " + r + " " + u); else if (!want.equals(k.id)) hearts.merge(want, 1, Integer::sum);
        }
        List<String> names = new ArrayList<>();
        hearts.forEach((id, n) -> names.add(n + " x " + new ItemStack(UraniumMultiblocks.Kind.part(id)).getHoverName().getString()));
        Map<String, String> swap = new LinkedHashMap<>();
        boolean power = k.steps() && k != UraniumMultiblocks.Kind.FURNACE && k != UraniumMultiblocks.Kind.IRRADIATION || k == UraniumMultiblocks.Kind.TELEPORTER;
        int back = k.depth() - 1;
        if (walls.size() >= 9) { if (walls.contains(back + " 0 0")) swap.put(back + " 0 0", "machine_port"); for (int r : new int[]{k.r0(), k.r1() - 1}) if (walls.contains(back / 2 + " " + r + " 0")) swap.put(back / 2 + " " + r + " 0", "turbine_glass"); }
        List<String> rules = new ArrayList<>(List.of(k.width + " wide, " + k.height + " high, " + k.depth() + " deep.", k.height == 1 ? "Everything stands on one layer." : k == UraniumMultiblocks.Kind.SHOWER ? "The shower head hangs at the top, above two empty blocks." : k.low == 0 ? "The machine itself stands on the floor, in the front row." : "The machine itself is on layer " + (k.low + 1) + ", in the front row."));
        if (!walls.isEmpty()) rules.add("Turbine glass can replace any casing.");
        if (k == UraniumMultiblocks.Kind.IRRADIATION) rules.add("Any of its three blocks can touch the running reactor.");
        if (k.steps()) { rules.add("It works twice as fast as the machine alone" + (k == UraniumMultiblocks.Kind.SHAPER ? "." : ", and never overheats.")); if (k != UraniumMultiblocks.Kind.SHAPER) rules.add("Against a comfortable room (18 to 26 °C, see the climate control panel), 25% faster still."); }
        else rules.add("It does not work until it is complete.");
        rules.add("Machines placed before this update still work alone.");
        String done = k.steps() ? "Hoppers and wires work against any side of the finished machine. Right-click any part of it to open it." : switch (k) {
            case ASSEMBLER -> "Storage cables must touch the assembler block itself. Right-click any part of the machine to open it.";
            case SHOWER -> "Coolant pipes must touch the shower head. Walk in: it washes you.";
            case RACK -> "Storage cables, raised floors and wires must touch the rack block itself. Cool its room. Right-click any part of it to open it.";
            case TELEPORTER -> "Wires work against any side. Right-click any part of it to choose a destination.";
            default -> "Right-click any part of it to open it.";
        };
        String inside = names.isEmpty() ? empty ? "The marked blocks stay empty." : "Nothing special goes inside." : (k.depth() > 1 ? "Inside: " : "Special blocks: ") + String.join(", ", names) + "." + (empty ? " The other blocks inside stay empty." : "");
        return large(k, NODES.get(k.id), swap, inside, power && !walls.isEmpty() ? "A machine energy port can take the place of any casing. It is optional: a wire on the machine itself works too." : "", done, rules.toArray(String[]::new));
    }

    private static Plan turbine() {
        Map<String, String> swap = Map.of("1 -1 0", "turbine_glass", "2 -1 0", "turbine_glass", "3 -1 0", "turbine_glass", "1 1 0", "turbine_glass", "2 1 0", "turbine_glass", "3 1 0", "turbine_glass", "4 -1 0", "turbine_condenser", "4 1 0", "turbine_power_port");
        List<Cell> cells = new ArrayList<>();
        for (int u = -1; u <= 1; u++) for (int i = 0; i < UraniumReactor.LENGTH; i++) for (int r = -1; r <= 1; r++) {
            String id = u != 0 || r != 0 ? swap.getOrDefault(i + " " + r + " " + u, "turbine_casing") : i == 0 ? "turbine_controller" : i == UraniumReactor.LENGTH - 1 ? "turbine_inlet" : "turbine_rotor";
            cells.add(new Cell(id, r + 1, u + 1, i, role(id, "turbine_controller")));
        }
        return new Plan("tb_controller", "turbine_controller", "", cells, "Three rotors in one line, right behind the place of the controller.",
                "The steam inlet closes the line of rotors, in the center of the back face. Beside it, a condenser and a power port take the place of two casings.",
                "Steam ducts from the inlet to a reactor, coolant pipes to the condenser, high voltage wire on the power port.",
                List.of("3 wide, 3 high, 5 deep.", "Turbine glass can replace any casing.", "At least one condenser and one power port, anywhere in the shell.", "The inlet must be in the center of the back face.", "Without water, the turbine runs at 35%.", "Up to 256 steam ducts. The inlet can also touch the reactor."));
    }

    /** Reacteur a fission : les regles sont dans UraniumReactor.want. */
    private static Plan fission() {
        List<Cell> cells = new ArrayList<>();
        for (int y = -2; y <= 2; y++) for (int z = -2; z <= 2; z++) for (int x = -2; x <= 2; x++) {
            String want = UraniumReactor.want(x, y, z), id = want.equals("wall") ? "reactor_casing" : want;
            cells.add(new Cell(id, x + 2, y + 2, z + 2, role(id, "reactor")));
        }
        return new Plan("reactor", "reactor", "", cells, "Three fuel channels, one on another, in the exact center. Everything around them, 24 blocks, must stay empty.", "",
                "The whole structure turns into one machine. Cables, coolant pipes, steam ducts, hoppers and redstone work against any side of it.",
                List.of("5 wide, 5 high, 5 deep.", "The controller is on the floor, in the middle of the front face.", "Floor: reinforced concrete. Walls and roof: reactor casing.", "Turbine glass can replace any casing.", "One control rod drive, in the middle of the roof.", "If the structure opens, the reaction stops."));
    }

    private static Plan core(int t) {
        List<Cell> cells = new ArrayList<>();
        BlockPos c = BlockPos.ZERO;
        int o = t + 2;
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-t, -t, -t), c.offset(t, t, t))) {
            boolean mid = p.equals(c), shell = Math.max(Math.abs(p.getX()), Math.max(Math.abs(p.getY()), Math.abs(p.getZ()))) == t;
            if (mid || shell) cells.add(new Cell(mid ? "energy_core" : UraniumPower.SHELL, p.getX() + o, p.getY() + t, p.getZ() + o, mid ? Role.CONTROLLER : Role.SHELL));
        }
        for (BlockPos p : UraniumPower.pillars(c, t)) cells.add(new Cell(UraniumPower.STABILIZER, p.getX() + o, p.getY() + t, p.getZ() + o, Role.AROUND));
        int w = 2 * t + 1;
        return new Plan("ec_core", "energy_core", "Size " + t, cells, "Four stabilizers, level with the core, with one empty block between them and the shell. They stand in the open.", "",
                "No wire touches the core. Place an uplink pylon to fill it and a downlink pylon to draw from it" + (t == 3 ? ", from any dimension." : ", up to " + (int) UraniumPower.RANGE[t] + " blocks away."),
                List.of("Hollow cube, " + w + " x " + w + " x " + w + ", with the core in its exact center.", "Holds " + UraniumPower.amount(UraniumPower.CAPACITY[t]) + " FE.", "Turbine glass can replace any shell block.", "If the shell opens, the core leaks and bites, but breaks nothing.", "Breaking the core loses everything in it.", t < 3 ? "You can grow it later: build the bigger cube around, then remove the small one." : "The biggest size: pylons reach every dimension."));
    }

    private static Plan gate() {
        List<Cell> cells = new ArrayList<>();
        UraniumGenesis.Frame f = new UraniumGenesis.Frame(new BlockPos(1, 1, 0), Direction.Axis.X);
        for (BlockPos p : f.rim()) cells.add(new Cell(UraniumGenesis.FRAME, p.getX(), p.getY(), 0, Role.SHELL));
        for (int u = 0; u < UraniumGenesis.W; u++) for (int v = 0; v < UraniumGenesis.H; v++) { BlockPos p = f.at(u, v); cells.add(new Cell("", p.getX(), p.getY(), 0, Role.EMPTY)); }
        return new Plan("horizon_frame", UraniumGenesis.FRAME, "", cells, "Nothing goes inside: the 35 marked blocks must stay empty.", "",
                "Right click any frame with the Horizon Key. If a frame is missing, the key shows where. Use it again to close the gate.",
                List.of("5 wide and 7 high inside, corners included: 28 frames.", "It can face any side.", "The inside must be empty.", "Once open, it stays open, even after a restart.", "The key is never used up."));
    }

    /** Relais sans fil : 1 = mat, 2 = station. */
    private static Plan relay(int t) {
        List<Cell> cells = new ArrayList<>();
        int m = t - 1;
        cells.add(new Cell("wireless_access_point", m, 0, m, Role.CONTROLLER));
        if (t == 2) for (int x = 0; x < 3; x++) for (int z = 0; z < 3; z++) if (x != 1 || z != 1) cells.add(new Cell(UraniumRelay.PLATE, x, 0, z, Role.SHELL));
        for (int y = 1; y <= UraniumRelay.MASTS[t]; y++) cells.add(new Cell(UraniumRelay.MAST, m, y, m, Role.CORE));
        return new Plan("st_wireless", "wireless_access_point", t == 1 ? "Mast" : "Station", cells, "Relay masts, stacked straight on the access point.", "",
                "Storage cables reach it from below" + (t == 1 ? " or from any side" : ", or through any base plate") + ". Give the network power: the dish opens.",
                List.of(t == 1 ? "2 masts on a wireless access point." : "3 masts on the access point, and 8 base plates around it.", "The access point works alone too, exactly as before.", "Range: 32 blocks, and more with range cards, 4 at most.", "Once deployed, height no longer counts: only the distance on the map.", "Right click the access point: the rings show how far it reaches.", "Red light: the network has no power."));
    }

    private static List<Plan> all;

    static List<Plan> all() {
        if (all != null) return all;
        var K = UraniumMultiblocks.Kind.values();
        List<Plan> l = new ArrayList<>();
        l.add(fission());
        l.add(turbine());
        for (UraniumMultiblocks.Kind k : K) l.add(switch (k) {
            case VAULT -> large(k, "mb_vault", Map.of("1 1 0", "turbine_power_port", "1 -1 0", "turbine_glass", "2 0 0", "turbine_glass"),
                    "The decay core goes in the exact center, right behind the place of the controller.", "A turbine power port takes the place of one casing: the current comes out there.",
                    "High voltage wire on the power port, hoppers on the controller. It needs no water and no power.",
                    "3 wide, 3 high, 3 deep.", "Turbine glass can replace any casing.", "At least one turbine power port, anywhere in the shell. Several share the output.", "Fuel: spent rods, fission waste, vitrified waste.");
            case CASCADE -> large(k, "mb_cascade", Map.of("1 1 0", "machine_port", "1 -1 0", "turbine_glass", "1 -1 1", "turbine_glass", "0 0 1", "turbine_glass"),
                    "Two cascade rotors, one on the other, in the middle.", "A machine energy port takes the place of one casing: 60 FE/t come in there.",
                    "High voltage wire on the energy port, hoppers on the controller.",
                    "3 wide, 4 high, 3 deep.", "The controller is on the second layer, not in the middle of the face.", "Turbine glass can replace any casing.", "At least one machine energy port, anywhere in the shell.");
            case FOUNDRY -> large(k, "mb_foundry", Map.of("1 2 0", "machine_port", "0 -1 0", "turbine_glass", "0 1 0", "turbine_glass", "0 -1 1", "turbine_glass", "0 0 1", "turbine_glass", "0 1 1", "turbine_glass"),
                    "Three arc electrodes in a row. The three blocks under them must stay empty: the metal melts there.", "A machine energy port takes the place of one casing. The foundry draws 90 to 200 FE/t.",
                    "High voltage wire on the energy port, hoppers on the controller.",
                    "5 wide, 4 high, 3 deep.", "The three blocks under the electrodes stay empty.", "Turbine glass can replace any casing.", "At least one machine energy port, anywhere in the shell.");
            case FUSION -> large(k, "fu_controller", Map.of("3 3 0", "turbine_power_port", "3 -3 0", "machine_port", "6 -1 0", "turbine_condenser", "6 1 0", "turbine_condenser", "0 -1 0", "turbine_glass", "0 1 0", "turbine_glass", "0 -2 0", "turbine_glass", "0 2 0", "turbine_glass"),
                    "Magnets around and inside the plasma ring. The ring itself, 16 blocks, must stay empty.", "Four casings change: a machine energy port to ignite, a turbine power port for the output, and two condensers for the water.",
                    "Power to the energy port, 4 million FE to ignite. Water to both condensers. High voltage wire on the power port.",
                    "7 wide, 3 high, 7 deep. The four corner columns are cut: leave them as they are.", "41 magnets: 9 in the middle layer, 16 below and 16 above the ring.", "Turbine glass can replace any casing.", "At least one energy port, one power port and one condenser. Two condensers are needed to run without a stop.", "Burns plutonium ingots and nothing else.");
            case ORE -> large(k, "mb_ore", Map.of("3 2 0", "machine_port", "0 -1 0", "turbine_glass", "0 1 0", "turbine_glass"),
                    "Five crusher drums in one line, right behind the place of the controller. The ten blocks beside them must stay empty.", "A machine energy port takes the place of one casing: 300 FE/t come in there.",
                    "High voltage wire on the energy port. Hoppers and pipes work against any side: ores go in, ingots come out.",
                    "5 wide, 3 high, 7 deep.", "Turbine glass can replace any casing.", "At least one machine energy port, anywhere in the shell.", "Up to 8 ores every 5 seconds, 3 ingots for each.", "The hopper and the chimney rise 2 blocks above the roof: keep that air free to see them.");
            case REFINERY -> large(k, "mb_refinery", Map.of("2 2 0", "machine_port", "0 0 2", "turbine_glass", "0 0 4", "turbine_glass"),
                    "Five refinery trays on top of each other, in the exact middle. The forty blocks around them must stay empty.", "A machine energy port takes the place of one casing: 400 FE/t come in there.",
                    "High voltage wire on the energy port. Hoppers and pipes work against any side: oil sand or bitumen goes in, plastic and jerrycans come out. Oil pipelines bring crude oil.",
                    "5 wide, 7 high, 5 deep. The four corner columns are cut: leave them as they are.", "The controller is on the second layer, in the middle of the front face.", "Turbine glass can replace any casing.", "At least one machine energy port, anywhere in the shell.", "A polymerization catalyst is optional: half more plastic, twice the fuel.");
            case ACCELERATOR -> large(k, "mb_accelerator", Map.of("4 4 0", "machine_port", "4 -4 0", "machine_port", "0 -1 0", "turbine_glass", "0 1 0", "turbine_glass"),
                    "24 accelerator coils make the ring, one block behind the shell. The collision chamber goes in the exact center, on the floor of the hall.", "Machine energy ports take the place of casings. The beam draws 20,000 FE/t: several ports help.",
                    "Superconducting or high voltage wire on the energy port. The energy comes from fusion, or from an energy core.",
                    "9 wide, 3 high, 9 deep. The four corner columns are cut.", "The shell is made of fusion casings. Turbine glass can replace any of them.", "The hall around the collision chamber can stay empty.", "At least one machine energy port, anywhere in the shell.", "Spent fuel rods into new ones, fission waste into enriched uranium, lead into radium, bismuth into polonium, uranium into plutonium.");
            case ARMS -> large(k, "mb_arms", Map.of("2 3 0", "machine_port", "0 -1 0", "turbine_glass", "0 1 0", "turbine_glass", "0 -2 0", "turbine_glass", "0 2 0", "turbine_glass"),
                    "Three assembly arms in a row, one free block between them. The twelve blocks around them must stay empty.", "A machine energy port takes the place of one casing: 500 FE/t come in there.",
                    "High voltage wire on the energy port. Choose a recipe with the arrows, then keep the parts coming: it never stops.",
                    "7 wide, 3 high, 5 deep.", "Turbine glass can replace any casing.", "At least one machine energy port, anywhere in the shell.", "It knows every recipe of the gunsmith bench that you have unlocked.", "Ammunition comes out twice as fast as from the bench, two for one.");
            case WATER -> large(k, "mb_pump", Map.of("1 0 1", "machine_port"),
                    "Two ordinary water pumps, on the left and on the right of the center.", "A machine energy port takes the place of one casing: 60 FE/t come in there.",
                    "Coolant pipes against any side: all of them are filled at the same time. High voltage wire on the energy port.",
                    "5 wide, 3 high, 3 deep.", "Build it against water: source blocks must touch the sides or the bottom. 8 of them give the full 400 mB per tick.", "Turbine glass can replace any casing.", "At least one machine energy port, anywhere in the shell.", "An empty bucket in hand takes water from it.");
            case OIL -> large(k, "oi_pump", Map.of("1 1 -1", "machine_port"),
                    "Two drill pipes in a column at the back, and five walking beams in a line on top. The rest of the frame stays empty.", "A machine energy port takes the place of one casing: 80 FE/t come in there.",
                    "Oil pipelines from any side to a refinery or an oil generator. High voltage wire on the energy port. Buckets work too.",
                    "3 wide, 5 high, 7 deep.", "The controller is on the second layer, in the middle of the front face.", "The drill pipe must stand within 14 blocks of the center of an oil field: use a seismic prospector.", "At least one machine energy port, in place of a casing.", "20 mB per tick, until the field runs dry. Then 2 mB per tick, for ever.");
            case GATE -> large(k, "mb_gate", Map.of(),
                    "Nothing goes inside: the 25 blocks of the opening must stay empty.", "",
                    "Strike the gate with the igniter: it opens, and stays open. Walk through it. Another gate waits on the other side, and leads back here.",
                    "7 wide, 7 high, 1 deep: 23 gate frames and the core.", "The core is in the middle of the bottom row, facing you.", "Leave 3 free blocks in front and behind: the steps go there.", "The other gate is built by itself, at the same coordinates. If you break it, build one: it takes the same blocks.");
            case CLIMATE -> large(k, "cl_plant", Map.of("4 0 0", "machine_port", "2 -2 0", "turbine_glass", "2 2 0", "turbine_glass"),
                    "Four scroll compressors, in the corners of the inside. Everything else inside stays empty.", "A machine energy port takes the place of one casing. The plant draws only what the rooms ask for.",
                    "Refrigerant lines against any side of it, then to the indoor and ceiling units. High voltage wire on the energy port.",
                    "5 wide, 4 high, 5 deep.", "The controller is on the second layer, in the middle of the front face.", "Turbine glass can replace any casing.", "At least one machine energy port, anywhere in the shell.", "240 kW: as much as 8 outdoor units. It cools or heats.", "It works best outside: it takes its heat from the air around it.");
            default -> workshop(k);
        });
        for (int t = 1; t <= 3; t++) l.add(core(t));
        l.add(relay(1));
        l.add(relay(2));
        l.add(gate());
        return all = List.copyOf(l);
    }

    /** Les plans d'un objet (plusieurs s'il y a plusieurs tailles) : ceux de son controleur, sinon la premiere structure qui s'en sert. */
    static List<Plan> of(String item) {
        String id = item == null ? "" : item.startsWith("uranium:") ? item.substring(8) : item;
        List<Plan> own = all().stream().filter(p -> p.main.equals(id)).toList();
        if (!own.isEmpty() || id.isEmpty()) return own;
        for (Plan p : all()) if (p.cells.stream().anyMatch(c -> c.id.equals(id))) return all().stream().filter(q -> q.node.equals(p.node)).toList();
        return List.of();
    }

    static List<Plan> of(ItemStack s) { return s.isEmpty() ? List.of() : of(BuiltInRegistries.ITEM.getKey(s.getItem()).toString()); }

    private UraniumBlueprints() {}

    /** Touche « Structure guide » : sur un objet survole dans un inventaire, sur l'objet tenu, ou sur le bloc regarde. */
    @EventBusSubscriber(modid = UraniumMultiblocks.MODID, value = Dist.CLIENT)
    public static final class Client {
        static final UraniumKeys.Key KEY = UraniumKeys.BUILD;

        private static boolean show(Screen parent, List<Plan> plans) {
            if (plans.isEmpty()) return false;
            Minecraft.getInstance().setScreen(new UraniumTechTree.PonderScreen(parent, UraniumTechTree.TechTree.BY_ID.get(plans.getFirst().node), plans, 0, 0));
            return true;
        }

        @SubscribeEvent
        public static void inScreen(ScreenEvent.KeyPressed.Post e) {
            if (!KEY.hit(e.getKeyEvent()) || !(e.getScreen() instanceof AbstractContainerScreen<?> s)) return;
            Slot slot = s.getHoveredSlot();
            if (slot != null && show(s, of(slot.getItem()))) e.setCanceled(true);
        }

        @SubscribeEvent
        public static void inWorld(ClientTickEvent.Post e) {
            Minecraft m = Minecraft.getInstance();
            while (KEY.consumeClick()) {
                if (m.screen != null || m.player == null || show(null, of(m.player.getMainHandItem()))) continue;
                if (m.hitResult instanceof BlockHitResult h) show(null, of(new ItemStack(m.level.getBlockState(h.getBlockPos()).getBlock())));
            }
        }

        @SubscribeEvent
        public static void tooltip(ItemTooltipEvent e) {
            List<Plan> p = of(e.getItemStack());
            if (!p.isEmpty() && UraniumBosses.holds(e.getItemStack(), p.getFirst().main)) e.getToolTip().add(Component.literal("[").append(KEY.shown()).append("] How to build").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
