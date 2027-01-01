package net.mcreator.uranium;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

/*
 * Systeme de stockage du mod Uranium (ticket UM-5), inspire d'Applied Energistics 2.
 * Element MCreator "Code personnalise" (UraniumStorage, verrouille) : MCreator ne le regenere pas.
 *
 * Depuis le 2026-12-10, les BLOCS et les OBJETS sont des elements MCreator (dossier computing/stockage) :
 * nom, durete, son, lumiere, modele, texture, onglet, taille de pile... se changent dans MCreator.
 * Ce fichier ne declare plus aucun bloc ni objet : il retrouve les elements par leur NOM DE REGISTRE
 * (constantes ci-dessous, a ne pas changer) et y branche la logique par des evenements :
 *  - clic droit (interfaces, outil reseau, terminal sans fil, cartes de portee) ;
 *  - mise a jour des voisins (forme du cable, reseau a recalculer, blocs qui tournent) ;
 *  - tick du niveau (controleur, bus d'import/export, IO port).
 * Les donnees en plus de l'inventaire MCreator (priorite, filtres, mode) sont un "attachment" du bloc-entite.
 *
 * Garde : stockage / consultation / transfert d'objets, de blocs et de fluides (seaux), priorites,
 * partitionnement des cellules, cartes "equal distribution" et "overflow void", reseau sans fil,
 * IO port, outil de diagnostic. Retire : spatial, meteorites et recettes d'AE2.
 *
 * Autocraft (2026-12-17) : encodeur de motifs (grille fantome 3x3 -> motif encode d'une recette d'etabli),
 * assembleur (9 motifs, branche au reseau, 1 etape de craft toutes les 10 ticks par assembleur, 40 FE par etape),
 * demande de craft depuis le terminal (Ctrl+clic ou clic molette, quantite dans la case "Craft"). Le plan est calcule
 * a la demande (sous-crafts recursifs, ce qui manque est liste) ; chaque etape prend ses ingredients dans le reseau
 * et y range le resultat, donc rien n'est perdu si le serveur s'arrete pendant un craft (le travail est juste annule).
 */
@EventBusSubscriber(modid = UraniumStorage.MODID)
public final class UraniumStorage {
    public static final String MODID = "uranium";

    static Identifier id(String p) { return Identifier.fromNamespaceAndPath(MODID, p); }

    // ===================================================================== noms de registre des elements MCreator
    public static final String CONTROLLER = "storage_controller", CABLE = "storage_cable", 
            TERMINAL = "storage_terminal", IMPORT_BUS = "import_bus", EXPORT_BUS = "export_bus", STORAGE_BUS = "storage_bus",
            WORKBENCH = "cell_workbench", IO_PORT = "io_port", ACCESS_POINT = "wireless_access_point";
    public static final String CARD_EQUAL = "equal_distribution_card", CARD_OVERFLOW = "overflow_card", CARD_RANGE = "range_card",
            WIRELESS_TERMINAL = "wireless_terminal", NETWORK_TOOL = "network_tool";
    // Autocraft (2026-12-17)
    public static final String PATTERN_ENCODER = "pattern_encoder", ASSEMBLER = "crafting_assembler",
            BLANK_PATTERN = "blank_pattern", ENCODED_PATTERN = "encoded_pattern";

    // Formes du cable (blocs storage_cable_<forme>) : lettres = bras du modele vu avec facing=north
    // (n nord, s sud, e est, w ouest, u haut, d bas). Ces 13 formes + le cable seul couvrent les 64 cas
    // de voisins grace aux 6 orientations de MCreator.
    static final String[] CABLE_SHAPES = { "s", "ns", "ed", "wu", "ned", "sew", "swu", "sud", "nseu", "nswd", "ewud", "sewud", "nsewud" };

    // Cellules : capacite en octets et type (objets / fluides).
    // Les grosses cellules (2026-12-27) acceptent aussi plus de types. Le format enregistre ne change pas.
    static final Map<String, CellSpec> CELLS = Map.ofEntries(
            Map.entry("item_cell_1k", new CellSpec(1024, false, 63)), Map.entry("item_cell_4k", new CellSpec(4096, false, 63)),
            Map.entry("item_cell_16k", new CellSpec(16384, false, 63)), Map.entry("item_cell_64k", new CellSpec(65536, false, 63)),
            Map.entry("item_cell_256k", new CellSpec(262144, false, 127)), Map.entry("item_cell_1m", new CellSpec(1048576, false, 255)), Map.entry("item_cell_4m", new CellSpec(4194304, false, 511)),
            Map.entry("fluid_cell_1k", new CellSpec(1024, true, 5)), Map.entry("fluid_cell_4k", new CellSpec(4096, true, 5)), Map.entry("fluid_cell_16k", new CellSpec(16384, true, 5)),
            Map.entry("fluid_cell_64k", new CellSpec(65536, true, 10)), Map.entry("fluid_cell_256k", new CellSpec(262144, true, 20)), Map.entry("fluid_cell_1m", new CellSpec(1048576, true, 40)));

    static final int IMPORT = 0, EXPORT = 1, STORAGE = 2;

    enum Role { CONTROLLER, CABLE, TERMINAL, BUS, WORKBENCH, IO_PORT, ACCESS_POINT, ENCODER, ASSEMBLER, PLATE, // PLATE : plaque du relais, conduit le reseau comme un cable
        RACK, // baie de calcul : UraniumRack
        CABINET, PDU, CONSOLE, TAPES, LINK, GENERATOR, FIBER } // datacenter (UraniumDatacenter) ; FIBER : faux plancher et chemin de cables, conduisent aussi

    static Block block(String n) {
        Block b = BuiltInRegistries.BLOCK.getValue(id(n));
        return b == Blocks.AIR ? null : b;
    }

    static Item item(String n) { return BuiltInRegistries.ITEM.getValue(id(n)); }

    static String itemId(ItemStack s) {
        if (s.isEmpty()) return "";
        Identifier k = BuiltInRegistries.ITEM.getKey(s.getItem());
        return MODID.equals(k.getNamespace()) ? k.getPath() : "";
    }

    static boolean is(ItemStack s, String id) { return !s.isEmpty() && id.equals(itemId(s)); }

    private static volatile Map<Block, Role> ROLES;
    private static volatile Map<Block, Integer> BUS_MODES;

    private static synchronized void buildRoles() {
        if (ROLES != null) return;
        Map<Block, Role> m = new IdentityHashMap<>();
        Map<Block, Integer> bm = new IdentityHashMap<>();
        put(m, CONTROLLER, Role.CONTROLLER);
        put(m, TERMINAL, Role.TERMINAL);
        put(m, WORKBENCH, Role.WORKBENCH);
        put(m, IO_PORT, Role.IO_PORT);
        put(m, ACCESS_POINT, Role.ACCESS_POINT);
        put(m, UraniumRelay.PLATE, Role.PLATE);
        put(m, PATTERN_ENCODER, Role.ENCODER);
        put(m, ASSEMBLER, Role.ASSEMBLER);
        put(m, UraniumClimate.RACK, Role.RACK);
        put(m, "server_cabinet", Role.CABINET);
        put(m, UraniumDatacenter.FLUIDS, Role.CABINET);
        put(m, "power_distribution_unit", Role.PDU);
        put(m, "ops_console", Role.CONSOLE);
        put(m, "tape_library", Role.TAPES);
        put(m, "datacenter_link", Role.LINK);
        put(m, "backup_generator", Role.GENERATOR);
        for (String s : new String[] { "raised_floor", "perforated_tile", "cable_tray" }) put(m, s, Role.FIBER);
        put(m, CABLE, Role.CABLE);
        for (String s : CABLE_SHAPES) put(m, CABLE + "_" + s, Role.CABLE);
        String[] buses = { IMPORT_BUS, EXPORT_BUS, STORAGE_BUS };
        for (int i = 0; i < 3; i++) {
            Block b = block(buses[i]);
            if (b == null) continue;
            m.put(b, Role.BUS);
            bm.put(b, i);
        }
        BUS_MODES = bm;
        ROLES = m;
    }

    private static void put(Map<Block, Role> m, String id, Role r) {
        Block b = block(id);
        if (b != null) m.put(b, r);
    }

    static Role role(Block b) {
        if (ROLES == null) buildRoles();
        return ROLES.get(b);
    }

    static Role role(BlockState s) { return role(s.getBlock()); }

    static int busMode(BlockState s) {
        if (BUS_MODES == null) buildRoles();
        return BUS_MODES.getOrDefault(s.getBlock(), IMPORT);
    }

    static Direction facing(BlockState s) {
        if (s.hasProperty(BlockStateProperties.FACING)) return s.getValue(BlockStateProperties.FACING);
        if (s.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) return s.getValue(BlockStateProperties.HORIZONTAL_FACING);
        return Direction.NORTH;
    }

    // Bus : MCreator l'oriente vers la face cliquee (rotation "depuis la face du bloc") ;
    // l'inventaire cible est donc du cote oppose (la plaque du modele est au sud quand facing=north).
    static Direction busTarget(BlockState s) { return facing(s).getOpposite(); }

    // ===================================================================== registres (seulement ce qui n'est pas un element MCreator)
    public static MenuType<TerminalMenu> TERMINAL_MENU;
    public static MenuType<BusMenu> BUS_MENU;
    public static MenuType<WorkbenchMenu> WORKBENCH_MENU;
    public static MenuType<IoPortMenu> IO_PORT_MENU;
    public static MenuType<EncoderMenu> ENCODER_MENU;
    public static MenuType<AssemblerMenu> ASSEMBLER_MENU;

    public static DataComponentType<CellData> CELL;
    public static DataComponentType<Binding> BINDING;
    public static DataComponentType<PatternData> PATTERN;

    // Donnees de bloc en plus de l'inventaire MCreator : priorite, liste blanche/noire, mode, filtre.
    public static final AttachmentType<PartData> PART =
            AttachmentType.<PartData>builder(() -> PartData.EMPTY).serialize(PartData.CODEC).build();

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.DATA_COMPONENT_TYPE, h -> {
            CELL = DataComponentType.<CellData>builder().persistent(CellData.CODEC).networkSynchronized(CellData.STREAM_CODEC).build();
            BINDING = DataComponentType.<Binding>builder().persistent(Binding.CODEC).networkSynchronized(Binding.STREAM_CODEC).build();
            h.register(id("storage_cell_data"), CELL);
            h.register(id("wireless_binding"), BINDING);
            PATTERN = DataComponentType.<PatternData>builder().persistent(PatternData.CODEC).networkSynchronized(PatternData.STREAM_CODEC).build();
            h.register(id("crafting_pattern"), PATTERN);
        });
        e.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, h -> h.register(id("storage_part"), PART));
        e.register(Registries.MENU, h -> {
            TERMINAL_MENU = IMenuTypeExtension.create(TerminalMenu::new);
            BUS_MENU = IMenuTypeExtension.create(BusMenu::new);
            WORKBENCH_MENU = IMenuTypeExtension.create(WorkbenchMenu::new);
            IO_PORT_MENU = IMenuTypeExtension.create(IoPortMenu::new);
            ENCODER_MENU = IMenuTypeExtension.create(EncoderMenu::new);
            ASSEMBLER_MENU = IMenuTypeExtension.create(AssemblerMenu::new);
            h.register(id("storage_terminal"), TERMINAL_MENU);
            h.register(id("storage_bus"), BUS_MENU);
            h.register(id("cell_workbench"), WORKBENCH_MENU);
            h.register(id("io_port"), IO_PORT_MENU);
            h.register(id("pattern_encoder"), ENCODER_MENU);
            h.register(id("crafting_assembler"), ASSEMBLER_MENU);
        });
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("storage1");
        r.playToClient(TerminalSync.TYPE, TerminalSync.CODEC, (p, ctx) -> ctx.enqueueWork(() -> ClientData.accept(p)));
        r.playToClient(TerminalRecipes.TYPE, TerminalRecipes.CODEC, (p, ctx) -> ctx.enqueueWork(() -> ClientData.acceptRecipes(p)));
        r.playToServer(TerminalAction.TYPE, TerminalAction.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp && sp.containerMenu instanceof TerminalMenu tm) UraniumDatacenter.as(sp, () -> tm.handle(sp, p));
        }));
    }

    // ===================================================================== evenements du monde
    record PendingChunk(Level level, ChunkPos pos) {}

    static final Map<Level, Set<BlockPos>> TICKING = new WeakHashMap<>();
    // Les evenements de chunk peuvent venir d'un autre thread : les chunks sont scannes au tick suivant.
    static final Queue<PendingChunk> PENDING = new ConcurrentLinkedQueue<>();

    static boolean ticks(Role r, BlockState s) {
        return r == Role.CONTROLLER || r == Role.IO_PORT || r == Role.ACCESS_POINT || (r == Role.BUS && busMode(s) != STORAGE)
                || r.compareTo(Role.CABINET) >= 0 && r != Role.FIBER;
    }

    static void track(Level l, BlockPos p) { TICKING.computeIfAbsent(l, k -> new HashSet<>()).add(p.immutable()); }

    @SubscribeEvent
    public static void chunkLoad(ChunkEvent.Load e) {
        if (e.getLevel() instanceof Level l && !l.isClientSide()) {
            Networks.invalidate(l);
            PENDING.add(new PendingChunk(l, e.getChunk().getPos()));
        }
    }

    @SubscribeEvent
    public static void chunkUnload(ChunkEvent.Unload e) {
        if (e.getLevel() instanceof Level l && !l.isClientSide()) Networks.invalidate(l);
    }

    // Un bloc a change en 'pos' (pose, casse, /setblock, explosion...) : forme des cables, reseau, blocs qui tournent.
    @SubscribeEvent
    public static void neighborNotify(BlockEvent.NeighborNotifyEvent e) {
        if (!(e.getLevel() instanceof ServerLevel level)) return;
        BlockPos pos = e.getPos();
        Role r = role(e.getState());
        boolean touches = r != null;
        if (!touches) {
            for (Direction d : Direction.values()) {
                BlockPos o = pos.relative(d);
                if (level.isLoaded(o) && role(level.getBlockState(o)) != null) { touches = true; break; }
            }
        }
        if (!touches) return;
        Networks.invalidate(level);
        if (r != null && ticks(r, e.getState())) track(level, pos);
        updateCable(level, pos);
        for (Direction d : Direction.values()) updateCable(level, pos.relative(d));
    }

    @SubscribeEvent
    public static void levelTick(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel level)) return;
        for (Iterator<PendingChunk> it = PENDING.iterator(); it.hasNext(); ) {
            PendingChunk pc = it.next();
            if (pc.level() != level) continue;
            it.remove();
            LevelChunk c = level.getChunkSource().getChunkNow(pc.pos().x(), pc.pos().z());
            if (c == null) continue;
            for (BlockEntity be : c.getBlockEntities().values()) {
                BlockState s = be.getBlockState();
                Role r = role(s);
                if (r != null && ticks(r, s)) track(level, be.getBlockPos());
            }
        }
        Set<BlockPos> set = TICKING.get(level);
        if (set == null || set.isEmpty()) return;
        for (BlockPos p : new ArrayList<>(set)) {
            if (!level.isLoaded(p)) { set.remove(p); continue; } // re-ajoute au rechargement du chunk
            BlockState s = level.getBlockState(p);
            Role r = role(s);
            if (r == null || !ticks(r, s)) { set.remove(p); continue; }
            BlockEntity be = level.getBlockEntity(p);
            if (be == null) continue;
            switch (r) {
                case CONTROLLER -> tickController(level, p, s, be);
                case BUS -> tickBus(level, p, s, be);
                case IO_PORT -> tickIoPort(level, p, be);
                case ACCESS_POINT -> UraniumRelay.tick(level, p, be);
                case CABINET, PDU, CONSOLE, TAPES, LINK, GENERATOR -> UraniumDatacenter.tick(level, p, r, be);
                default -> {}
            }
        }
    }

    // ===================================================================== cable : choix de la forme
    record CableForm(Block block, Direction facing) {}

    private static volatile CableForm[] CABLE_TABLE;

    static Direction letter(char c) {
        return switch (c) {
            case 'n' -> Direction.NORTH;
            case 's' -> Direction.SOUTH;
            case 'e' -> Direction.EAST;
            case 'w' -> Direction.WEST;
            case 'u' -> Direction.UP;
            default -> Direction.DOWN;
        };
    }

    // Rotations des blockstates MCreator (rotation a 6 directions) : north (0,0), east y90, south y180, west y270, up x270, down x90.
    static Direction rotX(Direction d, int deg) {
        Direction[] c = { Direction.NORTH, Direction.DOWN, Direction.SOUTH, Direction.UP };
        for (int i = 0; i < 4; i++) if (c[i] == d) return c[(i + deg / 90) % 4];
        return d;
    }

    static Direction rotY(Direction d, int deg) {
        Direction[] c = { Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST };
        for (int i = 0; i < 4; i++) if (c[i] == d) return c[(i + deg / 90) % 4];
        return d;
    }

    static int[] rotationOf(Direction f) {
        return switch (f) {
            case NORTH -> new int[] { 0, 0 };
            case EAST -> new int[] { 0, 90 };
            case SOUTH -> new int[] { 0, 180 };
            case WEST -> new int[] { 0, 270 };
            case UP -> new int[] { 270, 0 };
            case DOWN -> new int[] { 90, 0 };
        };
    }

    private static synchronized void buildCableTable() {
        if (CABLE_TABLE != null) return;
        CableForm[] t = new CableForm[64];
        t[0] = new CableForm(block(CABLE), null);
        for (String sh : CABLE_SHAPES) {
            Block b = block(CABLE + "_" + sh);
            if (b == null) continue;
            for (Direction f : Direction.values()) {
                int[] r = rotationOf(f);
                int mask = 0;
                for (char c : sh.toCharArray()) mask |= 1 << rotY(rotX(letter(c), r[0]), r[1]).ordinal();
                if (t[mask] == null) t[mask] = new CableForm(b, f);
            }
        }
        CABLE_TABLE = t;
    }

    static boolean connects(BlockGetter level, BlockPos pos, Direction d) {
        BlockState o = level.getBlockState(pos.relative(d));
        Role r = role(o);
        if (r == null) return false;
        // un bus ne se branche que par son dos (pas par la face tournee vers l'inventaire cible)
        return r != Role.BUS || busTarget(o) != d.getOpposite();
    }

    static void updateCable(Level level, BlockPos pos) {
        if (!level.isLoaded(pos)) return;
        BlockState s = level.getBlockState(pos);
        if (role(s) != Role.CABLE) return;
        if (CABLE_TABLE == null) buildCableTable();
        int mask = 0;
        for (Direction d : Direction.values()) if (level.isLoaded(pos.relative(d)) && connects(level, pos, d)) mask |= 1 << d.ordinal();
        CableForm f = CABLE_TABLE[mask];
        if (f == null || f.block() == null) return;
        BlockState ns = f.block().defaultBlockState();
        if (f.facing() != null && ns.hasProperty(BlockStateProperties.FACING)) ns = ns.setValue(BlockStateProperties.FACING, f.facing());
        if (ns != s) level.setBlock(pos, ns, Block.UPDATE_CLIENTS); // pas de mise a jour des voisins : pas de boucle
    }

    // ===================================================================== donnees des cellules
    // ItemStackTemplate : forme immuable d'une pile (obligatoire dans un composant de donnees).
    public record StoredItem(ItemStackTemplate item, long count) {
        ItemStack stack() { return item.create(); }

        static final Codec<StoredItem> CODEC = RecordCodecBuilder.create(i -> i.group(
                ItemStackTemplate.CODEC.fieldOf("item").forGetter(StoredItem::item),
                Codec.LONG.fieldOf("count").forGetter(StoredItem::count)).apply(i, StoredItem::new));
    }

    public record StoredFluid(String fluid, long amount) {
        static final Codec<StoredFluid> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("fluid").forGetter(StoredFluid::fluid),
                Codec.LONG.fieldOf("amount").forGetter(StoredFluid::amount)).apply(i, StoredFluid::new));
    }

    public record CellData(List<StoredItem> items, List<StoredFluid> fluids, List<ItemStackTemplate> partition, boolean equal, boolean overflow) {
        public static final CellData EMPTY = new CellData(List.of(), List.of(), List.of(), false, false);
        static final Codec<CellData> CODEC = RecordCodecBuilder.create(i -> i.group(
                StoredItem.CODEC.listOf().optionalFieldOf("items", List.of()).forGetter(CellData::items),
                StoredFluid.CODEC.listOf().optionalFieldOf("fluids", List.of()).forGetter(CellData::fluids),
                ItemStackTemplate.CODEC.listOf().optionalFieldOf("partition", List.of()).forGetter(CellData::partition),
                Codec.BOOL.optionalFieldOf("equal", false).forGetter(CellData::equal),
                Codec.BOOL.optionalFieldOf("overflow", false).forGetter(CellData::overflow)).apply(i, CellData::new));
        static final StreamCodec<RegistryFriendlyByteBuf, CellData> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);

        CellData withItems(List<StoredItem> l) { return new CellData(List.copyOf(l), fluids, partition, equal, overflow); }
        CellData withFluids(List<StoredFluid> l) { return new CellData(items, List.copyOf(l), partition, equal, overflow); }
        CellData withPartition(List<ItemStackTemplate> l) { return new CellData(items, fluids, List.copyOf(l), equal, overflow); }
        CellData withEqual(boolean b) { return new CellData(items, fluids, partition, b, overflow); }
        CellData withOverflow(boolean b) { return new CellData(items, fluids, partition, equal, b); }
    }

    public record Binding(String dim, long pos) {
        static final Codec<Binding> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("dim").forGetter(Binding::dim),
                Codec.LONG.fieldOf("pos").forGetter(Binding::pos)).apply(i, Binding::new));
        static final StreamCodec<RegistryFriendlyByteBuf, Binding> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);
    }

    // ---- donnees de bloc (attachment)
    public record FilterEntry(int slot, ItemStackTemplate item) {
        static final Codec<FilterEntry> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.INT.fieldOf("slot").forGetter(FilterEntry::slot),
                ItemStackTemplate.CODEC.fieldOf("item").forGetter(FilterEntry::item)).apply(i, FilterEntry::new));
    }

    // Motif encode : recette d'etabli (cases 0-8 de la grille) et resultat exact (avec sa quantite).
    public record PatternData(List<FilterEntry> inputs, ItemStackTemplate output) {
        static final Codec<PatternData> CODEC = RecordCodecBuilder.create(i -> i.group(
                FilterEntry.CODEC.listOf().fieldOf("inputs").forGetter(PatternData::inputs),
                ItemStackTemplate.CODEC.fieldOf("output").forGetter(PatternData::output)).apply(i, PatternData::new));
        static final StreamCodec<RegistryFriendlyByteBuf, PatternData> STREAM_CODEC = ByteBufCodecs.fromCodecWithRegistries(CODEC);

        List<ItemStack> grid() {
            List<ItemStack> g = new ArrayList<>(Collections.nCopies(9, ItemStack.EMPTY));
            for (FilterEntry f : inputs) if (f.slot() >= 0 && f.slot() < 9) g.set(f.slot(), f.item().create().copyWithCount(1));
            return g;
        }

        Map<Key, Long> ingredients() {
            Map<Key, Long> m = new LinkedHashMap<>();
            for (ItemStack s : grid()) if (!s.isEmpty()) m.merge(new Key(s), 1L, Long::sum);
            return m;
        }
    }

    static PatternData patternOf(ItemStack s) { return is(s, ENCODED_PATTERN) ? s.get(PATTERN) : null; }

    static boolean isPattern(ItemStack s) { return patternOf(s) != null; }

    public record PartData(int priority, boolean whitelist, int mode, List<FilterEntry> filter) {
        public static final PartData EMPTY = new PartData(0, true, 0, List.of());
        static final MapCodec<PartData> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.INT.optionalFieldOf("priority", 0).forGetter(PartData::priority),
                Codec.BOOL.optionalFieldOf("whitelist", true).forGetter(PartData::whitelist),
                Codec.INT.optionalFieldOf("mode", 0).forGetter(PartData::mode),
                FilterEntry.CODEC.listOf().optionalFieldOf("filter", List.of()).forGetter(PartData::filter)).apply(i, PartData::new));

        PartData withPriority(int p) { return new PartData(p, whitelist, mode, filter); }
        PartData withWhitelist(boolean w) { return new PartData(priority, w, mode, filter); }
        PartData withMode(int m) { return new PartData(priority, whitelist, m, filter); }
        PartData withFilter(List<FilterEntry> f) { return new PartData(priority, whitelist, mode, List.copyOf(f)); }

        ItemStack filterAt(int slot) {
            for (FilterEntry f : filter) if (f.slot() == slot) return f.item().create();
            return ItemStack.EMPTY;
        }
    }

    static PartData partOf(BlockEntity be) { return be.getData(PART); }

    static void savePart(BlockEntity be, PartData d) {
        be.setData(PART, d);
        be.setChanged();
    }

    // Cle d'objet : objet + composants (les piles identiques sont regroupees).
    public static final class Key {
        final ItemStack proto;
        final int hash;

        Key(ItemStack s) {
            this.proto = s.copyWithCount(1);
            this.hash = ItemStack.hashItemAndComponents(this.proto);
        }

        @Override public int hashCode() { return hash; }

        @Override public boolean equals(Object o) {
            return o instanceof Key k && k.hash == hash && ItemStack.isSameItemSameComponents(k.proto, proto);
        }

        boolean matches(ItemStack s) { return ItemStack.isSameItemSameComponents(proto, s); }

        boolean matches(ItemStackTemplate t) { return ItemStack.isSameItemSameComponents(proto, t); }

        ItemStackTemplate template() { return ItemStackTemplate.fromNonEmptyStack(proto); }
    }

    static String fluidId(Fluid f) { return BuiltInRegistries.FLUID.getKey(f).toString(); }

    static Fluid fluidOf(String id) {
        Identifier i = Identifier.tryParse(id);
        return i == null ? Fluids.EMPTY : BuiltInRegistries.FLUID.getValue(i);
    }

    static CellSpec cellSpec(ItemStack s) { return s.isEmpty() ? null : CELLS.get(itemId(s)); }

    static boolean isCell(ItemStack s) { return cellSpec(s) != null; }

    // Protection contre la surcharge NBT : pas de conteneurs pleins (shulkers, bundles) ni de cellules non vides.
    static boolean storable(ItemStack s) {
        if (s.isEmpty()) return false;
        ItemContainerContents cc = s.get(DataComponents.CONTAINER);
        if (cc != null && !cc.equals(ItemContainerContents.EMPTY)) return false;
        BundleContents bc = s.get(DataComponents.BUNDLE_CONTENTS);
        if (bc != null && !bc.isEmpty()) return false;
        if (isCell(s)) {
            CellData d = s.get(CELL);
            if (d != null && (!d.items().isEmpty() || !d.fluids().isEmpty())) return false;
        }
        return true;
    }

    // ===================================================================== cellules
    public record CellSpec(long bytes, boolean fluid, int maxTypes) {
        /** Une cellule d'objets pleine de types en utilise la moitie : meme cout qu'avant pour les cellules a 63 types. */
        long bytesPerType() { return Math.max(1, bytes / (fluid ? 128 : 2 * (maxTypes + 1))); }

        static CellData data(ItemStack s) {
            CellData d = s.get(CELL);
            return d == null ? CellData.EMPTY : d;
        }

        long usedBytes(CellData d) {
            long b = 0;
            if (fluid) for (StoredFluid f : d.fluids()) b += (f.amount() + 7999) / 8000;
            else for (StoredItem it : d.items()) b += (it.count() + 7) / 8;
            int types = fluid ? d.fluids().size() : d.items().size();
            return b + types * bytesPerType();
        }

        int types(CellData d) { return fluid ? d.fluids().size() : d.items().size(); }

        // Insere (ou simule) jusqu'a 'amount' objets ; renvoie la quantite prise en charge (detruite comprise avec la carte overflow).
        long insert(ItemStack cell, Key k, long amount, boolean sim) {
            if (fluid || amount <= 0 || !storable(k.proto)) return 0;
            CellData d = data(cell);
            boolean inPartition = false;
            if (!d.partition().isEmpty()) {
                for (ItemStackTemplate p : d.partition()) if (k.matches(p)) { inPartition = true; break; }
                if (!inPartition) return 0;
            }
            List<StoredItem> items = new ArrayList<>(d.items());
            int idx = -1;
            for (int i = 0; i < items.size(); i++) if (k.matches(items.get(i).item())) { idx = i; break; }
            long have = idx >= 0 ? items.get(idx).count() : 0;
            if (idx < 0 && items.size() >= maxTypes()) return 0;
            long free = bytes - usedBytes(d) - (idx < 0 ? bytesPerType() : 0);
            long room = free < 0 ? 0 : free * 8 + ((8 - have % 8) % 8);
            if (d.equal()) {
                int slots = d.partition().isEmpty() ? maxTypes() : d.partition().size();
                long perType = (bytes - (long) slots * bytesPerType()) * 8 / Math.max(1, slots);
                room = Math.min(room, Math.max(0, perType - have));
            }
            long take = Math.min(room, amount);
            if (!sim && take > 0) {
                if (idx >= 0) items.set(idx, new StoredItem(items.get(idx).item(), have + take));
                else items.add(new StoredItem(k.template(), take));
                cell.set(CELL, d.withItems(items));
            }
            if (d.overflow() && (inPartition || idx >= 0)) return amount;
            return take;
        }

        long extract(ItemStack cell, Key k, long amount, boolean sim) {
            if (fluid || amount <= 0) return 0;
            CellData d = data(cell);
            List<StoredItem> items = new ArrayList<>(d.items());
            for (int i = 0; i < items.size(); i++) {
                StoredItem it = items.get(i);
                if (!k.matches(it.item())) continue;
                long take = Math.min(amount, it.count());
                if (!sim && take > 0) {
                    if (take >= it.count()) items.remove(i);
                    else items.set(i, new StoredItem(it.item(), it.count() - take));
                    cell.set(CELL, d.withItems(items));
                }
                return take;
            }
            return 0;
        }

        long insertFluid(ItemStack cell, String f, long amount, boolean sim) {
            if (!fluid || amount <= 0) return 0;
            CellData d = data(cell);
            List<StoredFluid> fl = new ArrayList<>(d.fluids());
            int idx = -1;
            for (int i = 0; i < fl.size(); i++) if (fl.get(i).fluid().equals(f)) { idx = i; break; }
            long have = idx >= 0 ? fl.get(idx).amount() : 0;
            if (idx < 0 && fl.size() >= maxTypes()) return 0;
            long free = bytes - usedBytes(d) - (idx < 0 ? bytesPerType() : 0);
            long room = free < 0 ? 0 : free * 8000 + ((8000 - have % 8000) % 8000);
            long take = Math.min(room, amount);
            if (!sim && take > 0) {
                if (idx >= 0) fl.set(idx, new StoredFluid(f, have + take));
                else fl.add(new StoredFluid(f, take));
                cell.set(CELL, d.withFluids(fl));
            }
            return take;
        }

        long extractFluid(ItemStack cell, String f, long amount, boolean sim) {
            if (!fluid || amount <= 0) return 0;
            CellData d = data(cell);
            List<StoredFluid> fl = new ArrayList<>(d.fluids());
            for (int i = 0; i < fl.size(); i++) {
                StoredFluid s = fl.get(i);
                if (!s.fluid().equals(f)) continue;
                long take = Math.min(amount, s.amount());
                if (!sim && take > 0) {
                    if (take >= s.amount()) fl.remove(i);
                    else fl.set(i, new StoredFluid(f, s.amount() - take));
                    cell.set(CELL, d.withFluids(fl));
                }
                return take;
            }
            return 0;
        }
    }

    // ===================================================================== stockages vus par le reseau
    interface Store {
        int priority();
        boolean has(Key k);
        long insert(Key k, long amount, boolean sim);
        long extract(Key k, long amount, boolean sim);
        void collect(Map<Key, Long> out);
        default long insertFluid(String f, long amount, boolean sim) { return 0; }
        default long extractFluid(String f, long amount, boolean sim) { return 0; }
        default void collectFluids(Map<String, Long> out) {}
        default long[] bytes() { return new long[] { 0, 0, 0 }; }
    }

    // Une cellule dans un lecteur (l'inventaire MCreator du bloc).
    // spec : celle du disque, corrigee par le RAID et la compression dans une baie du datacenter.
    record CellStore(BlockEntity drive, int slot, CellSpec spec) implements Store {
        ItemStack cell() { return ((Container) drive).getItem(slot); }
        void touched() { drive.setChanged(); UraniumDatacenter.busy(drive, slot); }
        public int priority() { return partOf(drive).priority(); }

        public boolean has(Key k) {
            for (StoredItem it : CellSpec.data(cell()).items()) if (k.matches(it.item())) return true;
            return false;
        }

        public long insert(Key k, long a, boolean sim) { long r = spec().insert(cell(), k, a, sim); if (!sim && r > 0) touched(); return r; }
        public long extract(Key k, long a, boolean sim) { long r = spec().extract(cell(), k, a, sim); if (!sim && r > 0) touched(); return r; }
        public long insertFluid(String f, long a, boolean sim) { long r = spec().insertFluid(cell(), f, a, sim); if (!sim && r > 0) touched(); return r; }
        public long extractFluid(String f, long a, boolean sim) { long r = spec().extractFluid(cell(), f, a, sim); if (!sim && r > 0) touched(); return r; }

        public void collect(Map<Key, Long> out) {
            for (StoredItem it : CellSpec.data(cell()).items()) out.merge(new Key(it.stack()), it.count(), Long::sum);
        }

        public void collectFluids(Map<String, Long> out) {
            for (StoredFluid f : CellSpec.data(cell()).fluids()) out.merge(f.fluid(), f.amount(), Long::sum);
        }

        public long[] bytes() {
            CellData d = CellSpec.data(cell());
            return new long[] { spec().usedBytes(d), spec().bytes(), spec().types(d) };
        }
    }

    // Vue d'un bus (bloc-entite MCreator + donnees attachees).
    static final class Bus {
        final BlockEntity be;
        final int mode;

        Bus(BlockEntity be) {
            this.be = be;
            this.mode = busMode(be.getBlockState());
        }

        Direction target() { return busTarget(be.getBlockState()); }
        PartData d() { return partOf(be); }

        Container targetContainer() {
            Level level = be.getLevel();
            BlockPos t = be.getBlockPos().relative(target());
            if (level == null || !level.isLoaded(t)) return null;
            BlockState ts = level.getBlockState(t);
            if (role(ts) != null) return null;
            if (ts.getBlock() instanceof ChestBlock cb) return ChestBlock.getContainer(cb, ts, level, t, true);
            return level.getBlockEntity(t) instanceof Container c ? c : null;
        }

        boolean accepts(ItemStack s) {
            PartData d = d();
            if (d.filter().isEmpty()) return true;
            boolean in = false;
            for (FilterEntry f : d.filter()) if (ItemStack.isSameItemSameComponents(s, f.item())) { in = true; break; }
            return d.whitelist() == in;
        }
    }

    // Inventaire vanilla (coffre, tonneau, four, machine...) vu a travers un bus.
    // 'face' = face de l'inventaire cible tournee vers le bus (respecte les cotes des machines : WorldlyContainer).
    record ContainerStore(Container c, Bus bus, Direction face) implements Store {
        public int priority() { return bus.d().priority(); }

        int[] slots() {
            if (c instanceof net.minecraft.world.WorldlyContainer wc) return wc.getSlotsForFace(face);
            int[] r = new int[c.getContainerSize()];
            for (int i = 0; i < r.length; i++) r[i] = i;
            return r;
        }

        boolean canPut(int i, ItemStack s) {
            return c.canPlaceItem(i, s) && (!(c instanceof net.minecraft.world.WorldlyContainer wc) || wc.canPlaceItemThroughFace(i, s, face));
        }

        boolean canTake(int i, ItemStack s) {
            return !(c instanceof net.minecraft.world.WorldlyContainer wc) || wc.canTakeItemThroughFace(i, s, face);
        }

        public boolean has(Key k) {
            for (int i : slots()) if (k.matches(c.getItem(i))) return true;
            return false;
        }

        public long insert(Key k, long amount, boolean sim) {
            if (!bus.accepts(k.proto)) return 0;
            long left = amount;
            int[] sl = slots();
            for (int pass = 0; pass < 2 && left > 0; pass++) {
                for (int i : sl) {
                    if (left <= 0) break;
                    ItemStack s = c.getItem(i);
                    if (pass == 0 ? !k.matches(s) : !s.isEmpty()) continue;
                    if (!canPut(i, k.proto)) continue;
                    int max = Math.min(c.getMaxStackSize(), k.proto.getMaxStackSize());
                    int room = max - (s.isEmpty() ? 0 : s.getCount());
                    if (room <= 0) continue;
                    int put = (int) Math.min(room, left);
                    if (!sim) {
                        if (s.isEmpty()) c.setItem(i, k.proto.copyWithCount(put));
                        else s.grow(put);
                    }
                    left -= put;
                }
            }
            if (!sim && left != amount) c.setChanged();
            return amount - left;
        }

        public long extract(Key k, long amount, boolean sim) {
            if (!bus.accepts(k.proto)) return 0;
            long got = 0;
            for (int i : slots()) {
                if (got >= amount) break;
                ItemStack s = c.getItem(i);
                if (!k.matches(s) || !canTake(i, s)) continue;
                int take = (int) Math.min(s.getCount(), amount - got);
                if (!sim) s.shrink(take);
                got += take;
            }
            if (!sim && got > 0) c.setChanged();
            return got;
        }

        public void collect(Map<Key, Long> out) {
            for (int i : slots()) {
                ItemStack s = c.getItem(i);
                if (!s.isEmpty() && bus.accepts(s)) out.merge(new Key(s), (long) s.getCount(), Long::sum);
            }
        }
    }

    // ===================================================================== reseau
    // Dernier tick ou chaque controleur a pu payer son energie (memoire seulement).
    static final Map<BlockEntity, Long> LAST_POWERED = new WeakHashMap<>();

    public static final class Network {
        final Level level;
        final Set<BlockPos> members = new HashSet<>();
        final List<BlockPos> controllers = new ArrayList<>(), racks = new ArrayList<>(), buses = new ArrayList<>(),
                terminals = new ArrayList<>(), others = new ArrayList<>(), assemblers = new ArrayList<>(),
                cabinets = new ArrayList<>(), pdus = new ArrayList<>(), consoles = new ArrayList<>(), tapes = new ArrayList<>(), links = new ArrayList<>(), generators = new ArrayList<>();
        Map<BlockPos, BlockPos> parents; // chemins vers le controleur, calcules a la demande par UraniumRelay
        long wet; // refroidi a l'eau jusqu'a ce tick : UraniumDatacenter.cool
        int flow; // eau bue la derniere seconde, en mB
        Network(Level level) { this.level = level; }

        int energyCost() { return 8 + buses.size() * 4 + terminals.size() * 4 + others.size() * 4 + assemblers.size() * 8 + consoles.size() * 4; } // les baies (stockage et calcul) paient leur propre courant

        // En ligne si le controleur principal a pu payer son energie il y a moins de 3 ticks.
        boolean online() {
            if (controllers.isEmpty()) return false;
            BlockPos c = controllers.get(0);
            if (!level.isLoaded(c)) return false;
            BlockEntity be = level.getBlockEntity(c);
            Long t = be == null ? null : LAST_POWERED.get(be);
            return t != null && level.getGameTime() - t <= 2;
        }

        /** Tout ce qui est rangeable : ce reseau d'abord, puis les sites relies. */
        List<Store> stores() {
            List<Store> out = local();
            out.addAll(UraniumDatacenter.remote(this));
            return out;
        }

        List<Store> local() {
            List<Store> out = new ArrayList<>();
            for (BlockPos p : cabinets) if (level.isLoaded(p) && level.getBlockEntity(p) instanceof BlockEntity be) UraniumDatacenter.collect(be, out);
            for (BlockPos p : buses) {
                if (!level.isLoaded(p)) continue;
                BlockEntity be = level.getBlockEntity(p);
                if (be == null) continue;
                Bus b = new Bus(be);
                if (b.mode != STORAGE) continue;
                Container c = b.targetContainer();
                if (c != null) out.add(new ContainerStore(c, b, b.target().getOpposite()));
            }
            out.sort((a, b) -> Integer.compare(b.priority(), a.priority()));
            return out;
        }

        // Insere : d'abord la ou l'objet est deja range, puis par priorite.
        long insert(Key k, long amount, boolean sim) {
            if (!online() || amount <= 0 || !storable(k.proto) || !UraniumDatacenter.allowed(this, UraniumDatacenter.DEPOSIT)) return 0;
            List<Store> st = stores();
            long left = amount;
            for (Store s : st) if (left > 0 && s.has(k)) left -= s.insert(k, left, sim);
            for (Store s : st) if (left > 0 && !s.has(k)) left -= s.insert(k, left, sim);
            if (!sim && left < amount) { UraniumDatacenter.touch(this, k); UraniumDatacenter.log(this, k.proto.getHoverName().getString(), amount - left, true); }
            return amount - left;
        }

        long extract(Key k, long amount, boolean sim) {
            if (!online() || amount <= 0 || !UraniumDatacenter.allowed(this, UraniumDatacenter.WITHDRAW)) return 0;
            List<Store> st = local();
            Collections.reverse(st); // on vide d'abord ce qui a la priorite la plus basse
            st.addAll(UraniumDatacenter.remote(this));
            long got = 0;
            for (Store s : st) if (got < amount) got += s.extract(k, amount - got, sim);
            if (!sim && got > 0) { UraniumDatacenter.touch(this, k); UraniumDatacenter.log(this, k.proto.getHoverName().getString(), got, false); }
            return got;
        }

        long insertFluid(String f, long amount, boolean sim) {
            if (!online() || !UraniumDatacenter.allowed(this, UraniumDatacenter.DEPOSIT)) return 0;
            long left = amount;
            for (Store s : stores()) if (left > 0) left -= s.insertFluid(f, left, sim);
            if (!sim) UraniumDatacenter.log(this, f + " (mB)", amount - left, true);
            return amount - left;
        }

        long extractFluid(String f, long amount, boolean sim) {
            if (!online() || !UraniumDatacenter.allowed(this, UraniumDatacenter.WITHDRAW)) return 0;
            long got = 0;
            for (Store s : stores()) if (got < amount) got += s.extractFluid(f, amount - got, sim);
            if (!sim) UraniumDatacenter.log(this, f + " (mB)", got, false);
            return got;
        }

        // Insere une pile complete ; renvoie le reste.
        ItemStack insertStack(ItemStack s) {
            if (s.isEmpty()) return ItemStack.EMPTY;
            long done = insert(new Key(s), s.getCount(), false);
            return s.copyWithCount((int) (s.getCount() - done));
        }

        // Motifs des assembleurs du reseau : resultat -> motif (le premier trouve gagne).
        Map<Key, PatternData> patterns() {
            Map<Key, PatternData> m = new LinkedHashMap<>();
            for (BlockPos p : assemblers) {
                if (!level.isLoaded(p) || !(level.getBlockEntity(p) instanceof Container c)) continue;
                for (int i = 0; i < c.getContainerSize(); i++) {
                    PatternData d = patternOf(c.getItem(i));
                    if (d != null) m.putIfAbsent(new Key(d.output().create()), d);
                }
            }
            for (BlockPos p : racks) { // craft virtuel : les motifs d'une baie de calcul qui a un CPU
                if (!level.isLoaded(p) || !UraniumRack.crafter(UraniumRack.at(level, p)) || !(level.getBlockEntity(p) instanceof Container c)) continue;
                for (int i = UraniumRack.PATTERNS; i < c.getContainerSize(); i++) {
                    PatternData d = patternOf(c.getItem(i));
                    if (d != null) m.putIfAbsent(new Key(d.output().create()), d);
                }
            }
            return m;
        }

        /** Liquides en reserve, en mB. */
        Map<String, Long> liquids() {
            Map<String, Long> m = new HashMap<>();
            if (online()) for (Store s : stores()) s.collectFluids(m);
            return m;
        }

        Map<Key, Long> contents() {
            Map<Key, Long> m = new HashMap<>();
            if (online()) for (Store s : stores()) s.collect(m);
            return m;
        }

        long[] totals() {
            long used = 0, total = 0, types = 0;
            for (Store s : stores()) {
                long[] b = s.bytes();
                used += b[0];
                total += b[1];
                types += b[2];
            }
            return new long[] { used, total, types };
        }
    }

    public static final class Networks {
        private static final Map<Level, Map<BlockPos, Network>> CACHE = new WeakHashMap<>();
        private static final Set<Level> DIRTY = java.util.concurrent.ConcurrentHashMap.newKeySet();
        static final int MAX_SIZE = 4096;

        static void invalidate(Level level) { DIRTY.add(level); }

        public static Network get(Level level, BlockPos start) {
            Map<BlockPos, Network> m = CACHE.computeIfAbsent(level, k -> new HashMap<>());
            if (DIRTY.remove(level)) m.clear(); // l'etat "alimente" vit a part (LAST_POWERED), il survit a la reconstruction
            Network n = m.get(start);
            if (n != null) return n;
            n = new Network(level);
            ArrayDeque<BlockPos> q = new ArrayDeque<>();
            q.add(start.immutable());
            n.members.add(start.immutable());
            while (!q.isEmpty() && n.members.size() < MAX_SIZE) {
                BlockPos p = q.poll();
                if (!level.isLoaded(p)) continue;
                BlockState s = level.getBlockState(p);
                Role r = role(s);
                if (r == null) continue;
                switch (r) {
                    case CONTROLLER -> n.controllers.add(p);
                    case RACK -> { if (!(level instanceof ServerLevel w) || UraniumWorkshops.free(w, p)) n.racks.add(p); }
                    case BUS -> n.buses.add(p);
                    case TERMINAL -> n.terminals.add(p);
                    case ASSEMBLER -> { if (!(level instanceof ServerLevel w) || UraniumWorkshops.free(w, p)) n.assemblers.add(p); }
                    case CABLE, PLATE, FIBER -> {}
                    case CABINET -> n.cabinets.add(p);
                    case PDU -> n.pdus.add(p);
                    case CONSOLE -> n.consoles.add(p);
                    case TAPES -> n.tapes.add(p);
                    case LINK -> n.links.add(p);
                    case GENERATOR -> n.generators.add(p);
                    default -> n.others.add(p);
                }
                for (Direction d : Direction.values()) {
                    BlockPos o = p.relative(d);
                    if (n.members.contains(o) || !level.isLoaded(o)) continue;
                    // Un bus ne relie le reseau que par son dos (pas par la face tournee vers l'inventaire cible).
                    if (r == Role.BUS && d == busTarget(s)) continue;
                    BlockState os = level.getBlockState(o);
                    Role or = role(os);
                    if (or == null) continue;
                    if (or == Role.BUS && busTarget(os) == d.getOpposite()) continue;
                    n.members.add(o);
                    q.add(o);
                }
            }
            n.controllers.sort(Comparator.comparingLong(BlockPos::asLong));
            n.consoles.sort(Comparator.comparingLong(BlockPos::asLong));
            for (BlockPos p : n.members) m.put(p, n);
            return n;
        }
    }

    // Recettes d'etabli (table de craft du terminal) : objets craftables et disposition 3x3 des ingredients.
    static final class Recipes {
        static Object cacheKey;
        static List<String> cache = List.of();

        static boolean produces(CraftingRecipe cr, Item it) {
            for (net.minecraft.world.item.crafting.display.RecipeDisplay d : cr.display()) {
                net.minecraft.world.item.crafting.display.SlotDisplay r = d.result();
                if (r instanceof net.minecraft.world.item.crafting.display.SlotDisplay.ItemStackSlotDisplay(ItemStackTemplate t) && t.item().value() == it) return true;
                if (r instanceof net.minecraft.world.item.crafting.display.SlotDisplay.ItemSlotDisplay(var h) && h.value() == it) return true;
            }
            return false;
        }

        static Item output(CraftingRecipe cr) {
            for (net.minecraft.world.item.crafting.display.RecipeDisplay d : cr.display()) {
                net.minecraft.world.item.crafting.display.SlotDisplay r = d.result();
                if (r instanceof net.minecraft.world.item.crafting.display.SlotDisplay.ItemStackSlotDisplay(ItemStackTemplate t)) return t.item().value();
                if (r instanceof net.minecraft.world.item.crafting.display.SlotDisplay.ItemSlotDisplay(var h)) return h.value();
            }
            return null;
        }

        // Grille 3x3 (index x + 3y) ou null pour les recettes speciales (feux d'artifice, teintures...).
        static List<Optional<net.minecraft.world.item.crafting.Ingredient>> layout(CraftingRecipe cr) {
            List<Optional<net.minecraft.world.item.crafting.Ingredient>> g = new ArrayList<>(Collections.nCopies(9, Optional.empty()));
            if (cr instanceof net.minecraft.world.item.crafting.ShapedRecipe s) {
                int w = s.getWidth(), h = s.getHeight();
                if (w > 3 || h > 3) return null;
                List<Optional<net.minecraft.world.item.crafting.Ingredient>> in = s.getIngredients();
                for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) g.set(x + y * 3, in.get(x + y * w));
                return g;
            }
            if (cr instanceof net.minecraft.world.item.crafting.ShapelessRecipe) {
                List<net.minecraft.world.item.crafting.Ingredient> in = cr.placementInfo().ingredients();
                if (in.isEmpty() || in.size() > 9) return null;
                for (int i = 0; i < in.size(); i++) g.set(i, Optional.of(in.get(i)));
                return g;
            }
            return null;
        }

        static List<String> outputs(ServerLevel l) {
            var rm = l.getServer().getRecipeManager();
            if (rm == cacheKey) return cache;
            TreeSet<String> out = new TreeSet<>();
            for (RecipeHolder<?> h : rm.getRecipes()) {
                if (!(h.value() instanceof CraftingRecipe cr) || layout(cr) == null) continue;
                Item it = output(cr);
                if (it != null && it != Items.AIR) out.add(BuiltInRegistries.ITEM.getKey(it).toString());
            }
            cacheKey = rm;
            cache = new ArrayList<>(out);
            return cache;
        }

        static List<Optional<net.minecraft.world.item.crafting.Ingredient>> find(ServerLevel l, Item it, Map<Key, Long> avail) {
            List<Optional<net.minecraft.world.item.crafting.Ingredient>> best = null;
            int bestOk = -1;
            for (RecipeHolder<?> h : l.getServer().getRecipeManager().getRecipes()) {
                if (!(h.value() instanceof CraftingRecipe cr) || !produces(cr, it)) continue;
                List<Optional<net.minecraft.world.item.crafting.Ingredient>> lay = layout(cr);
                if (lay == null) continue;
                Map<Key, Long> left = new HashMap<>(avail);
                int ok = 0, need = 0;
                for (Optional<net.minecraft.world.item.crafting.Ingredient> o : lay) {
                    if (o.isEmpty()) continue;
                    need++;
                    Key k = pick(o.get(), left);
                    if (k != null) {
                        ok++;
                        left.merge(k, -1L, Long::sum);
                    }
                }
                if (ok == need) return lay;
                if (ok > bestOk) { bestOk = ok; best = lay; }
            }
            return best;
        }

        // L'objet du reseau qui convient a l'ingredient (le plus abondant).
        static Key pick(net.minecraft.world.item.crafting.Ingredient ing, Map<Key, Long> avail) {
            Key best = null;
            long bc = 0;
            for (Map.Entry<Key, Long> e : avail.entrySet())
                if (e.getValue() > bc && ing.test(e.getKey().proto)) { best = e.getKey(); bc = e.getValue(); }
            return best;
        }

        static String name(net.minecraft.world.item.crafting.Ingredient ing) {
            return ing.items().findFirst().map(h -> new ItemStack(h.value()).getHoverName().getString()).orElse("?");
        }
    }

    // Message pour le joueur sans passer par le chat (2026-12-17, demande de Paul) : dans le terminal s'il est ouvert,
    // sinon dans la barre d'action au-dessus de la hotbar.
    static void tellPlayer(ServerPlayer p, Component c) {
        if (p.containerMenu instanceof TerminalMenu tm) tm.say(c);
        else p.sendOverlayMessage(c);
    }

    // ===================================================================== autocraft
    public static final class Crafting {
        static final int MAX_STEPS = 4096, MAX_JOBS = 8, FE_PER_STEP = 40;

        static final class Job {
            final BlockPos anchor;
            final UUID player;
            final String label;
            final ArrayDeque<PatternData> steps;
            final int total;

            Job(BlockPos anchor, UUID player, String label, List<PatternData> steps) {
                this.anchor = anchor;
                this.player = player;
                this.label = label;
                this.steps = new ArrayDeque<>(steps);
                this.total = steps.size();
            }
        }

        static final Map<Level, List<Job>> JOBS = new WeakHashMap<>();

        static List<Job> jobs(Level l, BlockPos anchor) {
            List<Job> out = new ArrayList<>();
            for (Job j : JOBS.getOrDefault(l, List.of())) if (j.anchor.equals(anchor)) out.add(j);
            return out;
        }

        static String status(Network n) {
            if (n.controllers.isEmpty()) return "";
            List<Job> js = jobs(n.level, n.controllers.get(0));
            if (js.isEmpty()) return UraniumRack.canCraft(n) ? "Idle" : "";
            int left = 0;
            for (Job j : js) left += j.steps.size();
            return js.size() + " job" + (js.size() > 1 ? "s" : "") + ", " + left + " steps";
        }

        // ---- plan : sous-crafts recursifs, ce qui manque est compte
        static final class Plan {
            final Map<Key, PatternData> pats;
            final Map<Key, Long> avail;
            final List<PatternData> steps = new ArrayList<>();
            final Map<Key, Long> missing = new LinkedHashMap<>();
            final Set<Key> active = new HashSet<>();
            final int most;
            boolean tooBig;

            Plan(Map<Key, PatternData> pats, Map<Key, Long> avail, int most) { this.pats = pats; this.avail = avail; this.most = most; }

            void request(Key k, long n, int depth) {
                long have = avail.getOrDefault(k, 0L), use = Math.min(have, n);
                if (use > 0) avail.put(k, have - use);
                if (n - use > 0) craft(k, n - use, depth);
            }

            void craft(Key k, long n, int depth) {
                PatternData p = pats.get(k);
                if (p == null || depth > 16 || active.contains(k)) { missing.merge(k, n, Long::sum); return; }
                long per = Math.max(1, p.output().count()), batches = (n + per - 1) / per;
                if (steps.size() + batches > most) { tooBig = true; return; }
                active.add(k);
                for (Map.Entry<Key, Long> e : p.ingredients().entrySet()) request(e.getKey(), e.getValue() * batches, depth + 1);
                active.remove(k);
                for (long i = 0; i < batches; i++) steps.add(p);
                avail.merge(k, batches * per - n, Long::sum);
            }
        }

        static String name(Key k) { return k.proto.getHoverName().getString(); }

        // Demande depuis le terminal. Renvoie le message pour le joueur.
        static Component request(ServerPlayer sp, Network n, Key k, long amount) {
            if (UraniumDatacenter.access(n, sp) < UraniumDatacenter.WITHDRAW) return Component.literal("Your access level does not allow crafting.").withStyle(ChatFormatting.RED);
            return request(sp.getUUID(), n, k, amount);
        }

        static Component request(UUID who, Network n, Key k, long amount) {
            if (!n.online()) return Component.literal("The network has no power.").withStyle(ChatFormatting.RED);
            if (!UraniumRack.canCraft(n)) return Component.literal("Put a crafting assembler, or a compute rack with a CPU, on the network first.").withStyle(ChatFormatting.RED);
            Map<Key, PatternData> pats = n.patterns();
            if (!pats.containsKey(k)) return Component.literal("No pattern makes " + name(k) + ".").withStyle(ChatFormatting.RED);
            BlockPos anchor = n.controllers.get(0);
            int ram = UraniumRack.memory(n), most = MAX_STEPS + 1024 * ram, queue = MAX_JOBS + ram;
            if (jobs(n.level, anchor).size() >= queue) return Component.literal("Too many crafting jobs (" + queue + " max).").withStyle(ChatFormatting.RED);
            Map<Key, Long> have = n.contents();
            Map<String, Long> tank = n.liquids();
            Set<Key> buckets = new HashSet<>();
            for (PatternData p : pats.values()) for (Key b : p.ingredients().keySet()) {
                String f = liquid(b);
                if (f != null && buckets.add(b)) have.merge(b, tank.getOrDefault(f, 0L) / 1000, Long::sum);
            }
            Plan pl = new Plan(pats, have, most);
            pl.craft(k, amount, 0);
            if (pl.tooBig) return Component.literal("Too big: more than " + most + " crafting steps. RAM in a compute rack raises this limit.").withStyle(ChatFormatting.RED);
            if (!pl.missing.isEmpty()) {
                StringBuilder b = new StringBuilder("Missing to craft " + amount + "x " + name(k) + ": ");
                int i = 0;
                for (Map.Entry<Key, Long> e : pl.missing.entrySet()) {
                    if (i++ > 0) b.append(", ");
                    if (i > 6) { b.append("..."); break; }
                    b.append(e.getValue()).append("x ").append(name(e.getKey()));
                }
                return Component.literal(b.toString()).withStyle(ChatFormatting.RED);
            }
            JOBS.computeIfAbsent(n.level, l -> new ArrayList<>()).add(new Job(anchor, who, amount + "x " + name(k), pl.steps));
            int speed = Math.max(1, Math.min(8, UraniumRack.makers(n).size()) + 2 * UraniumDatacenter.switches(n));
            long secs = Math.max(1, (pl.steps.size() + speed - 1) / speed / 2);
            return Component.literal("Crafting " + amount + "x " + name(k) + ": " + pl.steps.size() + " steps, about " + secs + " s.").withStyle(ChatFormatting.GREEN);
        }

        static void tell(ServerLevel level, Job j, Component c) {
            ServerPlayer p = level.getServer().getPlayerList().getPlayer(j.player);
            if (p != null) tellPlayer(p, c);
        }

        // Appele par le controleur principal alimente, a chaque tick.
        static void tick(ServerLevel level, Network n, BlockPos ctrl) {
            List<Job> all = JOBS.get(level);
            if (all == null || all.isEmpty() || level.getGameTime() % 10 != 0) return;
            List<BlockPos> makers = UraniumRack.makers(n);
            int speed = makers.isEmpty() ? 0 : Math.min(8, makers.size()) + 2 * UraniumDatacenter.switches(n);
            for (Iterator<Job> it = all.iterator(); it.hasNext(); ) {
                Job j = it.next();
                if (!j.anchor.equals(ctrl)) continue;
                if (speed <= 0) {
                    if (!UraniumRack.canCraft(n)) { // une baie seulement arretee (chaleur, courant) : la commande attend
                        tell(level, j, Component.literal("Crafting " + j.label + " stopped: no assembler or compute rack on the network.").withStyle(ChatFormatting.RED));
                        it.remove();
                    }
                    continue;
                }
                while (speed > 0 && !j.steps.isEmpty()) {
                    if (!payEnergy(level, ctrl)) return;
                    String err = runStep(level, n, j.steps.peek(), ctrl);
                    if (err != null) {
                        tell(level, j, Component.literal("Crafting " + j.label + " stopped: " + err).withStyle(ChatFormatting.RED));
                        j.steps.clear();
                        break;
                    }
                    j.steps.poll();
                    { BlockPos as = makers.get(speed % makers.size()); UraniumRelay.pulse(level, n, as, true, UraniumRelay.CRAFT); UraniumVfx.play(level, UraniumVfx.EMBERS, as.above(), net.minecraft.world.phys.Vec3.ZERO, 0.4, UraniumRelay.CRAFT); }
                    speed--;
                }
                if (j.steps.isEmpty()) {
                    if (j.total > 0) tell(level, j, Component.literal("Crafting done: " + j.label + ".").withStyle(ChatFormatting.GREEN));
                    it.remove();
                }
            }
        }

        static boolean payEnergy(ServerLevel level, BlockPos ctrl) {
            var energy = level.getCapability(Capabilities.Energy.BLOCK, ctrl, null);
            if (energy == null) return false;
            try (var tx = Transaction.openRoot()) {
                int got = energy.extract(FE_PER_STEP, tx);
                if (got < FE_PER_STEP) return false;
                tx.commit();
                return true;
            }
        }

        // Une etape : prend les ingredients dans le reseau, fait la recette d'etabli, range resultat et restes.
        /** Le liquide d'un seau plein ordinaire, ou null. Un seau de poisson a un contenu, mais ce n'est pas le seau de son liquide. */
        static String liquid(Key k) {
            return k.proto.getItem() instanceof BucketItem b && b.content != Fluids.EMPTY && b.content.getBucket() == b && new Key(new ItemStack(b)).equals(k) ? fluidId(b.content) : null;
        }

        static String runStep(ServerLevel level, Network n, PatternData p, BlockPos ctrl) {
            Map<Key, Long> need = p.ingredients(), poured = new HashMap<>(); // seaux absents, verses depuis les cellules de fluide
            for (Map.Entry<Key, Long> e : need.entrySet()) {
                long miss = e.getValue() - n.extract(e.getKey(), e.getValue(), true);
                if (miss <= 0) continue;
                String f = liquid(e.getKey());
                if (f == null || n.extractFluid(f, miss * 1000, true) < miss * 1000) return "missing " + name(e.getKey()) + ".";
                poured.put(e.getKey(), miss);
            }
            CraftingInput in = CraftingInput.of(3, 3, p.grid());
            Optional<RecipeHolder<CraftingRecipe>> r = level.recipeAccess().getRecipeFor(RecipeType.CRAFTING, in, level);
            if (r.isEmpty()) return "the pattern for " + p.output().create().getHoverName().getString() + " no longer matches a recipe.";
            ItemStack result = r.get().value().assemble(in);
            if (result.isEmpty()) return "empty recipe result.";
            NonNullList<ItemStack> rest = r.get().value().getRemainingItems(in);
            for (Map.Entry<Key, Long> e : need.entrySet()) n.extract(e.getKey(), e.getValue() - poured.getOrDefault(e.getKey(), 0L), false);
            long ghosts = 0; // seaux vides que la recette rendrait pour un liquide venu d'une cellule : ils n'ont jamais existe
            for (Map.Entry<Key, Long> e : poured.entrySet()) { n.extractFluid(liquid(e.getKey()), e.getValue() * 1000, false); ghosts += e.getValue(); }
            List<ItemStack> outs = new ArrayList<>();
            outs.add(result);
            for (ItemStack s : rest) {
                if (ghosts > 0 && s.is(Items.BUCKET)) { int q = (int) Math.min(ghosts, s.getCount()); s = s.copyWithCount(s.getCount() - q); ghosts -= q; }
                if (!s.isEmpty()) outs.add(s);
            }
            for (ItemStack s : outs) {
                ItemStack left = n.insertStack(s);
                if (!left.isEmpty()) Block.popResource(level, ctrl.above(), left); // reseau plein : jamais d'objet perdu
            }
            return null;
        }
    }

    // ===================================================================== ticks
    static final String[] SIDES = { "Up", "Down", "North", "South", "East", "West" };

    static void tickController(ServerLevel level, BlockPos pos, BlockState s, BlockEntity be) {
        // Les cables FE du mod ne poussent l'energie que vers les blocs qui declarent une connexion sur la face.
        CompoundTag pd = be.getPersistentData();
        if (!pd.getBooleanOr("cablesFCopperUp", false)) for (String side : SIDES) pd.putBoolean("cablesFCopper" + side, true);
        Network n = Networks.get(level, pos);
        boolean primary = !n.controllers.isEmpty() && n.controllers.get(0).equals(pos);
        boolean on;
        if (primary) {
            int cost = n.energyCost();
            var energy = level.getCapability(Capabilities.Energy.BLOCK, pos, null);
            int got = 0;
            if (energy != null) {
                try (var tx = Transaction.openRoot()) {
                    got = energy.extract(cost, tx);
                    if (got >= cost) tx.commit();
                }
            }
            on = got >= cost;
            if (on) LAST_POWERED.put(be, level.getGameTime());
            if (on) {
                int more = level.getGameTime() % 10 == 0 && !Crafting.jobs(level, pos).isEmpty() ? UraniumRack.rounds(UraniumClimate.site(level).roomOf(pos, null), n) : 0;
                for (int i = 0; i <= more; i++) Crafting.tick(level, n, pos); // un tour, plus ceux des baies de calcul
                if (level.getGameTime() % 20 == 0) UraniumDatacenter.cool(level, n);
            }
        } else on = n.online();
        Property<?> p = s.getBlock().getStateDefinition().getProperty("active");
        if (p instanceof BooleanProperty bp && s.getValue(bp) != on) level.setBlock(pos, s.setValue(bp, on), Block.UPDATE_CLIENTS);
    }

    static long storedEnergy(Level level, BlockPos pos) {
        var energy = level.getCapability(Capabilities.Energy.BLOCK, pos, null);
        return energy == null ? 0 : energy.getAmountAsLong();
    }

    static void tickBus(ServerLevel level, BlockPos pos, BlockState s, BlockEntity be) {
        if (Math.floorMod(level.getGameTime() + pos.asLong(), 10L) != 0) return;
        Network n = Networks.get(level, pos);
        if (!n.online()) return;
        Bus bus = new Bus(be);
        if (Pipes.tick(level, n, bus, pos)) UraniumRelay.pulse(level, n, pos, bus.mode == IMPORT, bus.mode == IMPORT ? UraniumRelay.IN : UraniumRelay.OUT);
        Container c = bus.targetContainer();
        if (c == null) return;
        int full = UraniumDatacenter.budget(n, pos), budget = full;
        ContainerStore cs = new ContainerStore(c, bus, bus.target().getOpposite());
        if (bus.mode == IMPORT) {
            for (int i : cs.slots()) {
                if (budget <= 0) break;
                ItemStack st = c.getItem(i);
                if (st.isEmpty() || !bus.accepts(st) || !cs.canTake(i, st)) continue;
                // insertion reelle d'abord (la cle est une copie), puis on retire exactement ce qui a ete accepte
                long done = n.insert(new Key(st), Math.min(budget, st.getCount()), false);
                if (done <= 0) continue;
                st.shrink((int) done);
                budget -= (int) done;
                c.setChanged();
            }
        } else if (bus.mode == EXPORT) {
            for (FilterEntry f : bus.d().filter()) {
                if (budget <= 0) break;
                Key k = new Key(f.item().create());
                long avail = n.extract(k, budget, true);
                if (avail <= 0) continue;
                long fit = cs.insert(k, avail, true);
                if (fit <= 0) continue;
                long got = n.extract(k, fit, false);
                long put = cs.insert(k, got, false);
                if (put < got) n.insert(k, got - put, false); // jamais d'objet perdu
                budget -= (int) got;
            }
        }
        if (budget < full) UraniumRelay.pulse(level, n, pos, bus.mode == IMPORT, bus.mode == IMPORT ? UraniumRelay.IN : UraniumRelay.OUT);
    }

    /**
     * Liquides (2026-12-29, demande de Frivolus) : un bus d'import aspire ce qu'il a devant lui, un bus d'export y verse.
     * Devant : une source dans le monde (l'eau ne s'epuise pas, le reste est pris), une cuve d'un autre mod ou un chaudron (capacite Fluid), l'eau de nos pompes, tuyaux et condenseurs (rcWater).
     * Le petrole d'un pumpjack arrive tout seul : voir UraniumOil.store. L'export en verse dans une raffinerie ou un generateur.
     * Un seau, c'est 1 000 mB, deux fois par seconde. Filtre : le seau du liquide.
     */
    static final class Pipes {
        static final int RATE = 1000;

        static boolean tick(ServerLevel l, Network n, Bus bus, BlockPos pos) {
            BlockPos t = pos.relative(bus.target());
            if (bus.mode == STORAGE || !l.isLoaded(t) || role(l.getBlockState(t)) != null) return false;
            return bus.mode == IMPORT ? suck(l, n, bus, t) : pour(l, n, bus, t);
        }

        /** Le filtre parle en seaux ; vide : tout passe a l'aspiration. */
        static boolean allowed(Bus bus, String f) { Item b = fluidOf(f).getBucket(); return bus.d().filter().isEmpty() || b != Items.AIR && bus.accepts(new ItemStack(b)); }

        private static boolean suck(ServerLevel l, Network n, Bus bus, BlockPos t) {
            BlockState s = l.getBlockState(t);
            if (s.getBlock() instanceof net.minecraft.world.level.block.LiquidBlock && s.getFluidState().isSource()) {
                String f = fluidId(s.getFluidState().getType());
                if (!allowed(bus, f) || n.insertFluid(f, RATE, true) < RATE) return false;
                n.insertFluid(f, RATE, false);
                if (s.getFluidState().getType() != Fluids.WATER) l.setBlock(t, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
                l.playSound(null, t, net.minecraft.sounds.SoundEvents.BUCKET_FILL, net.minecraft.sounds.SoundSource.BLOCKS, 0.25f, 1);
                return true;
            }
            BlockEntity be = l.getBlockEntity(t);
            String water = fluidId(Fluids.WATER);
            if (be != null && be.getPersistentData().getBooleanOr("rcFluid", false) && !be.getPersistentData().getBooleanOr("rcSink", false)) {
                CompoundTag d = be.getPersistentData();
                long q = !allowed(bus, water) ? 0 : n.insertFluid(water, (long) Math.min(RATE, d.getDoubleOr("rcWater", 0)), false);
                if (q > 0) { d.putDouble("rcWater", d.getDoubleOr("rcWater", 0) - q); be.setChanged(); }
                return q > 0;
            }
            var h = l.getCapability(Capabilities.Fluid.BLOCK, t, bus.target().getOpposite());
            if (h == null) return false;
            for (int i = 0; i < h.size(); i++) {
                var r = h.getResource(i);
                if (r.isEmpty()) continue;
                String f = fluidId(r.getFluid());
                if (!allowed(bus, f)) continue;
                long fit = n.insertFluid(f, Math.min(RATE, h.getAmountAsLong(i)), true);
                int got = 0;
                if (fit > 0) try (var tx = Transaction.openRoot()) { got = h.extract(i, r, (int) fit, tx); if (n.insertFluid(f, got, true) == got) tx.commit(); else got = 0; }
                if (got > 0) { n.insertFluid(f, got, false); return true; }
            }
            return false;
        }

        private static boolean pour(ServerLevel l, Network n, Bus bus, BlockPos t) {
            BlockEntity be = l.getBlockEntity(t);
            CompoundTag d = be == null ? null : be.getPersistentData();
            boolean ours = d != null && d.getBooleanOr("rcFluid", false);
            var h = ours ? null : l.getCapability(Capabilities.Fluid.BLOCK, t, bus.target().getOpposite());
            if (!ours && h == null) {
                String crude = fluidId(net.mcreator.uranium.init.UraniumModFluids.CRUDE_OIL.get());
                if (bus.d().filter().isEmpty() || !allowed(bus, crude)) return false;
                int put = UraniumOil.fill(l, t, (int) n.extractFluid(crude, RATE, true));
                if (put > 0) n.extractFluid(crude, put, false);
                return put > 0;
            }
            for (FilterEntry e : bus.d().filter()) {
                if (!(e.item().create().getItem() instanceof BucketItem b) || b.content == Fluids.EMPTY) continue;
                String f = fluidId(b.content);
                long have = n.extractFluid(f, RATE, true);
                if (have <= 0) continue;
                if (ours) {
                    if (b.content != Fluids.WATER) continue;
                    long q = (long) Math.min(have, d.getDoubleOr("rcCap", 500) - d.getDoubleOr("rcWater", 0));
                    if (q <= 0) continue;
                    d.putDouble("rcWater", d.getDoubleOr("rcWater", 0) + n.extractFluid(f, q, false));
                    be.setChanged();
                    return true;
                }
                int put;
                try (var tx = Transaction.openRoot()) { put = h.insert(net.neoforged.neoforge.transfer.fluid.FluidResource.of(b.content), (int) have, tx); tx.commit(); }
                if (put > 0) { n.extractFluid(f, put, false); return true; }
            }
            return false;
        }
    }

    // IO port : inventaire MCreator a 2 cases (0 = entree, 1 = sortie). Mode 0 vide la cellule, 1 la remplit.
    static void tickIoPort(ServerLevel level, BlockPos pos, BlockEntity be) {
        if (Math.floorMod(level.getGameTime() + pos.asLong(), 5L) != 0) return;
        if (!(be instanceof Container io) || io.getContainerSize() < 2) return;
        ItemStack cell = io.getItem(0);
        CellSpec ci = cellSpec(cell);
        if (ci == null) {
            // un objet qui n'est pas une cellule (depose par un entonnoir) part directement en sortie
            if (!cell.isEmpty() && io.getItem(1).isEmpty()) {
                io.setItem(1, cell);
                io.setItem(0, ItemStack.EMPTY);
            }
            return;
        }
        Network n = Networks.get(level, pos);
        if (!n.online() || UraniumDatacenter.failed(cell)) return; // un disque en panne ne se lit pas : kit de reparation
        CellData d = CellSpec.data(cell);
        long budget = 512;
        boolean done;
        if (partOf(be).mode() == 0) {
            if (ci.fluid()) {
                for (StoredFluid f : d.fluids()) {
                    long moved = n.insertFluid(f.fluid(), Math.min(f.amount(), budget * 1000), false);
                    ci.extractFluid(cell, f.fluid(), moved, false);
                    if (moved > 0) break;
                }
            } else {
                for (StoredItem it : d.items()) {
                    if (budget <= 0) break;
                    Key k = new Key(it.stack());
                    long moved = n.insert(k, Math.min(it.count(), budget), false);
                    ci.extract(cell, k, moved, false);
                    budget -= moved;
                }
            }
            CellData nd = CellSpec.data(cell);
            done = nd.items().isEmpty() && nd.fluids().isEmpty();
        } else {
            long movedTotal = 0;
            Map<Key, Long> all = new HashMap<>();
            if (!ci.fluid()) {
                for (Store s : n.stores()) if (!(s instanceof CellStore cs && cs.cell() == cell)) s.collect(all);
                for (Map.Entry<Key, Long> en : all.entrySet()) {
                    if (budget <= 0) break;
                    long fit = ci.insert(cell, en.getKey(), Math.min(en.getValue(), budget), true);
                    if (fit <= 0) continue;
                    long got = n.extract(en.getKey(), fit, false);
                    ci.insert(cell, en.getKey(), got, false);
                    budget -= got;
                    movedTotal += got;
                }
            }
            done = movedTotal == 0;
        }
        be.setChanged();
        UraniumRelay.pulse(level, n, pos, partOf(be).mode() == 0, partOf(be).mode() == 0 ? UraniumRelay.IN : UraniumRelay.OUT);
        if (done && io.getItem(1).isEmpty()) {
            io.setItem(1, cell);
            io.setItem(0, ItemStack.EMPTY);
        }
    }

    // ===================================================================== point d'acces : cartes de portee dans son inventaire MCreator
    static int rangeCards(Container ap) {
        int n = 0;
        for (int i = 0; i < ap.getContainerSize(); i++) if (!ap.getItem(i).isEmpty()) n++;
        return n;
    }

    /** Portee en blocs, sans compter le module inter-dimensionnel. */
    static int range(Container ap) { return 32 + UraniumCards.reach(ap); }
    static String reach(Container ap) { return UraniumCards.anywhere(ap) ? "everywhere, in any dimension" : range(ap) + " blocks"; }

    // ===================================================================== clics droits
    static void consume(PlayerInteractEvent e) {
        if (e instanceof PlayerInteractEvent.RightClickBlock rb) {
            rb.setCanceled(true);
            rb.setCancellationResult(InteractionResult.SUCCESS);
        } else if (e instanceof PlayerInteractEvent.RightClickItem ri) {
            ri.setCanceled(true);
            ri.setCancellationResult(InteractionResult.SUCCESS);
        }
    }

    static void openMenu(ServerPlayer sp, BlockPos pos, Component title, java.util.function.BiFunction<Integer, Inventory, AbstractContainerMenu> f) {
        sp.openMenu(new SimpleProvider(title, f), pos);
    }

    // /uranium autocraft <pos d'un bloc du reseau> <quantite> : lance l'autocraft de l'objet tenu en main (admins, tests).
    @SubscribeEvent
    public static void onCommands(net.neoforged.neoforge.event.RegisterCommandsEvent e) {
        e.getDispatcher().register(net.minecraft.commands.Commands.literal("uranium")
                .requires(net.minecraft.commands.Commands.hasPermission(net.minecraft.commands.Commands.LEVEL_GAMEMASTERS))
                .then(net.minecraft.commands.Commands.literal("autocraft")
                        .then(net.minecraft.commands.Commands.argument("pos", net.minecraft.commands.arguments.coordinates.BlockPosArgument.blockPos())
                                .then(net.minecraft.commands.Commands.argument("count", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, 4096))
                                        .executes(c -> {
                                            ServerPlayer sp = c.getSource().getPlayerOrException();
                                            BlockPos pos = net.minecraft.commands.arguments.coordinates.BlockPosArgument.getLoadedBlockPos(c, "pos");
                                            ItemStack held = sp.getMainHandItem();
                                            if (held.isEmpty()) {
                                                c.getSource().sendFailure(Component.literal("Hold the item to craft."));
                                                return 0;
                                            }
                                            Network n = Networks.get(sp.level(), pos);
                                            c.getSource().sendSystemMessage(Crafting.request(sp, n, new Key(held), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "count")));
                                            return 1;
                                        })))));
    }

    // Priorite basse : le verrou de l'arbre technologique (UraniumTechTree.lockMachines) passe avant et annule l'evenement.
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void rightClickBlock(PlayerInteractEvent.RightClickBlock e) {
        if (e.getHand() != InteractionHand.MAIN_HAND) return;
        Level level = e.getLevel();
        BlockPos pos = e.getPos();
        BlockState st = level.getBlockState(pos);
        Role r = role(st);
        if (r == null) return;
        Player p = e.getEntity();
        ItemStack held = e.getItemStack();
        ServerPlayer sp = p instanceof ServerPlayer s ? s : null;
        BlockEntity be = level.getBlockEntity(pos);
        if (UraniumDatacenter.click(e, r, p, sp, held)) return;

        // objets qui agissent sur le bloc
        if (is(held, NETWORK_TOOL)) {
            consume(e);
            if (sp != null) networkTool(sp, level, pos, be);
            return;
        }
        if (r == Role.ACCESS_POINT && is(held, WIRELESS_TERMINAL)) {
            consume(e);
            if (sp != null) {
                held.set(BINDING, new Binding(level.dimension().identifier().toString(), pos.asLong()));
                sp.sendOverlayMessage(Component.literal("Wireless terminal linked to this access point."));
                UraniumRelay.linked(sp, pos);
            }
            return;
        }
        if (r == Role.ACCESS_POINT && UraniumCards.fits(held)) {
            consume(e);
            if (sp != null && be instanceof Container ap) {
                boolean in = UraniumCards.insert(p, held, ap);
                be.setChanged();
                sp.sendOverlayMessage(in ? Component.literal("Wireless range: " + reach(ap) + " (" + rangeCards(ap) + "/" + ap.getContainerSize() + " cards)") : UraniumCards.full());
                UraniumRelay.scan(sp, pos, ap);
            }
            return;
        }
        // accroupi avec un objet en main : on laisse poser le bloc (comme pour un coffre)
        if (p.isSecondaryUseActive() && !held.isEmpty()) return;

        switch (r) {
            case TERMINAL -> {
                consume(e);
                if (sp != null) TerminalMenu.open(sp, pos, false, st.getBlock().getName());
            }
            case BUS -> {
                consume(e);
                if (sp != null && be != null) openMenu(sp, pos, st.getBlock().getName(), (id, inv) -> new BusMenu(id, inv, be));
            }
            case WORKBENCH -> {
                consume(e);
                if (sp != null && be instanceof Container c) openMenu(sp, pos, st.getBlock().getName(), (id, inv) -> new WorkbenchMenu(id, inv, c, be));
            }
            case IO_PORT -> {
                consume(e);
                if (sp != null && be instanceof Container c) openMenu(sp, pos, st.getBlock().getName(), (id, inv) -> new IoPortMenu(id, inv, c, be));
            }
            case ENCODER -> {
                consume(e);
                if (sp != null && be instanceof Container c) openMenu(sp, pos, st.getBlock().getName(), (id, inv) -> new EncoderMenu(id, inv, c, be));
            }
            case ASSEMBLER -> {
                consume(e);
                if (sp != null && be instanceof Container c) openMenu(sp, pos, st.getBlock().getName(), (id, inv) -> new AssemblerMenu(id, inv, c, pos));
            }
            case ACCESS_POINT -> {
                consume(e);
                if (sp != null && be instanceof Container ap) {
                    if (p.isShiftKeyDown() && rangeCards(ap) > 0) {
                        for (int i = 0; i < ap.getContainerSize(); i++) {
                            ItemStack c = ap.removeItemNoUpdate(i);
                            if (!c.isEmpty()) p.getInventory().placeItemBackInInventory(c);
                        }
                        be.setChanged();
                    }
                    sp.sendOverlayMessage(Component.literal("Wireless range: " + reach(ap) + ". Right-click with a range card to extend it, sneak to take them back."));
                    UraniumRelay.scan(sp, pos, ap);
                }
            }
            default -> {}
        }
    }

    // Terminal sans fil utilise dans les airs.
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void rightClickItem(PlayerInteractEvent.RightClickItem e) {
        ItemStack s = e.getItemStack();
        if (!is(s, WIRELESS_TERMINAL)) return;
        consume(e);
        if (!(e.getEntity() instanceof ServerPlayer sp)) return;
        Binding b = s.get(BINDING);
        if (b == null) {
            sp.sendOverlayMessage(Component.literal("Link it first: right-click a wireless access point."));
            return;
        }
        BlockPos ap = BlockPos.of(b.pos());
        String why = TerminalMenu.wirelessProblem(sp, ap, b.dim());
        if (why != null) {
            sp.sendOverlayMessage(Component.literal(why).withStyle(ChatFormatting.RED));
            UraniumRelay.refused(sp);
            return;
        }
        ServerLevel home = UraniumCards.world(sp, b.dim());
        UraniumRelay.opened(sp, home, ap);
        TerminalMenu.open(sp, home, ap, true, s.getHoverName());
    }

    static void networkTool(ServerPlayer pl, Level level, BlockPos pos, BlockEntity be) {
        Role r = role(level.getBlockState(pos));
        if (pl.isShiftKeyDown() && be != null && (r == Role.BUS || r == Role.CABINET)) {
            int p = (partOf(be).priority() + 1) % 10;
            savePart(be, partOf(be).withPriority(p));
            pl.sendOverlayMessage(Component.literal("Priority set to " + p + " (higher is filled first)"));
            return;
        }
        Network n = Networks.get(level, pos);
        long[] t = n.totals();
        long energy = 0;
        for (BlockPos c : n.controllers) energy += storedEnergy(level, c);
        pl.sendSystemMessage(Component.literal("Storage network").withStyle(ChatFormatting.GOLD));
        pl.sendSystemMessage(Component.literal(" Status: " + (n.controllers.isEmpty() ? "no controller" : n.online() ? "online" : "no power"))
                .withStyle(n.online() ? ChatFormatting.GREEN : ChatFormatting.RED));
        pl.sendSystemMessage(Component.literal(" Blocks: " + n.members.size() + " | buses: " + n.buses.size() + " | terminals: " + n.terminals.size() + " | cabinets: " + n.cabinets.size() + " | compute racks: " + n.racks.size()));
        pl.sendSystemMessage(Component.literal(" Usage: " + n.energyCost() + " FE/t | stored: " + energy + " FE"));
        pl.sendSystemMessage(Component.literal(" Space: " + t[0] + " / " + t[1] + " bytes | types: " + t[2]));
        if (be != null && r == Role.BUS) pl.sendSystemMessage(Component.literal(" This bus: priority " + partOf(be).priority() + " (sneak-click to change)"));
    }

    // ===================================================================== infobulles (client)
    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static final class Tooltips {
        @SubscribeEvent
        public static void tooltip(ItemTooltipEvent e) {
            ItemStack s = e.getItemStack();
            List<Component> out = e.getToolTip();
            CellSpec c = cellSpec(s);
            if (c != null) {
                CellData d = CellSpec.data(s);
                out.add(Component.literal(c.usedBytes(d) + " / " + c.bytes() + " bytes used").withStyle(ChatFormatting.GRAY));
                out.add(Component.literal(c.types(d) + " / " + c.maxTypes() + " types").withStyle(ChatFormatting.GRAY));
                if (UraniumDatacenter.failed(s)) out.add(Component.literal("Failed: content safe but offline. Use a disk repair kit.").withStyle(ChatFormatting.RED));
                if (!d.partition().isEmpty()) out.add(Component.literal("Partitioned: " + d.partition().size() + " filter(s)").withStyle(ChatFormatting.AQUA));
                if (d.equal()) out.add(Component.literal("Equal distribution card").withStyle(ChatFormatting.YELLOW));
                if (d.overflow()) out.add(Component.literal("Overflow void card").withStyle(ChatFormatting.RED));
            } else if (is(s, ENCODED_PATTERN)) {
                PatternData d = s.get(PATTERN);
                if (d == null) out.add(Component.literal("Empty: encode it in a pattern encoder").withStyle(ChatFormatting.GRAY));
                else {
                    ItemStack o = d.output().create();
                    out.add(Component.literal("Makes " + o.getCount() + "x " + o.getHoverName().getString()).withStyle(ChatFormatting.GOLD));
                    for (Map.Entry<Key, Long> en : d.ingredients().entrySet())
                        out.add(Component.literal(" " + en.getValue() + "x " + en.getKey().proto.getHoverName().getString()).withStyle(ChatFormatting.GRAY));
                }
            } else if (is(s, BLANK_PATTERN)) {
                out.add(Component.literal("Encode a crafting recipe on it in a pattern encoder").withStyle(ChatFormatting.GRAY));
            } else if (is(s, WIRELESS_TERMINAL)) {
                Binding b = s.get(BINDING);
                if (b == null) out.add(Component.literal("Not linked: right-click a wireless access point").withStyle(ChatFormatting.GRAY));
                else {
                    BlockPos p = BlockPos.of(b.pos());
                    out.add(Component.literal("Linked to " + p.getX() + ", " + p.getY() + ", " + p.getZ()).withStyle(ChatFormatting.GRAY));
                }
            }
        }
    }

    // ===================================================================== menus
    record SimpleProvider(Component title, java.util.function.BiFunction<Integer, Inventory, AbstractContainerMenu> f) implements MenuProvider {
        @Override public Component getDisplayName() { return title; }
        @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player p) { return f.apply(id, inv); }
    }


    static void addPlayerSlots(AbstractContainerMenu m, Inventory inv, int x, int y, java.util.function.Function<Slot, Slot> add) {
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) add.apply(new Slot(inv, c + r * 9 + 9, x + c * 18, y + r * 18));
        for (int c = 0; c < 9; c++) add.apply(new Slot(inv, c, x + c * 18, y + 58));
    }

    // Slot fantome : montre un modele, ne contient jamais vraiment l'objet.
    static final class GhostSlot extends Slot {
        GhostSlot(Container c, int i, int x, int y) { super(c, i, x, y); }
        @Override public boolean mayPickup(Player p) { return false; }
        @Override public boolean mayPlace(ItemStack s) { return false; }
    }

    static class FilterSlot extends Slot {
        final java.util.function.Predicate<ItemStack> ok;

        FilterSlot(Container c, int i, int x, int y, java.util.function.Predicate<ItemStack> ok) {
            super(c, i, x, y);
            this.ok = ok;
        }

        @Override public boolean mayPlace(ItemStack s) { return ok.test(s); }
    }

    // Deplacement shift-clic standard entre [0, own) et l'inventaire du joueur.
    static ItemStack quickMove(AbstractContainerMenu m, List<Slot> slots, int index, int own, java.util.function.BiPredicate<ItemStack, Boolean> move) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack s = slot.getItem();
        ItemStack copy = s.copy();
        if (!move.test(s, index < own)) return ItemStack.EMPTY;
        if (s.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return s.getCount() == copy.getCount() ? ItemStack.EMPTY : copy;
    }

    // Filtre d'un bus : 9 cases fantomes, enregistrees dans les donnees attachees du bloc a chaque changement.
    static final class BusFilter extends SimpleContainer {
        final BlockEntity be;
        boolean loading = true;

        BusFilter(BlockEntity be) {
            super(9);
            this.be = be;
            PartData d = partOf(be);
            for (int i = 0; i < 9; i++) setItem(i, d.filterAt(i));
            loading = false;
        }

        @Override public int getMaxStackSize() { return 1; }

        @Override
        public void setChanged() {
            super.setChanged();
            if (loading) return;
            List<FilterEntry> l = new ArrayList<>();
            for (int i = 0; i < 9; i++) if (!getItem(i).isEmpty()) l.add(new FilterEntry(i, ItemStackTemplate.fromNonEmptyStack(getItem(i).copyWithCount(1))));
            savePart(be, partOf(be).withFilter(l));
        }
    }

    public static final class BusMenu extends AbstractContainerMenu {
        final Container filter;
        final BlockEntity be;
        final DataSlot white = DataSlot.standalone(), prio = DataSlot.standalone(), mode = DataSlot.standalone();

        public BusMenu(int id, Inventory inv, net.minecraft.network.FriendlyByteBuf buf) { this(id, inv, new SimpleContainer(9), null); buf.readBlockPos(); }
        BusMenu(int id, Inventory inv, BlockEntity be) { this(id, inv, new BusFilter(be), be); }

        private BusMenu(int id, Inventory inv, Container f, BlockEntity be) {
            super(BUS_MENU, id);
            this.filter = f;
            this.be = be;
            for (int i = 0; i < 9; i++) addSlot(new GhostSlot(f, i, 8 + i * 18, 36));
            addPlayerSlots(this, inv, 8, 84, this::addSlot);
            addDataSlot(white);
            addDataSlot(prio);
            addDataSlot(mode);
            if (be != null) sync();
        }

        void sync() {
            PartData d = partOf(be);
            white.set(d.whitelist() ? 1 : 0);
            prio.set(d.priority());
            mode.set(busMode(be.getBlockState()));
        }

        @Override
        public void clicked(int slot, int button, ContainerInput input, Player p) {
            if (slot >= 0 && slot < 9) {
                if (input != ContainerInput.PICKUP) return;
                ItemStack c = getCarried();
                filter.setItem(slot, c.isEmpty() ? ItemStack.EMPTY : c.copyWithCount(1));
                filter.setChanged();
                return;
            }
            super.clicked(slot, button, input, p);
        }

        @Override
        public boolean clickMenuButton(Player p, int id) {
            if (be == null) return false;
            PartData d = partOf(be);
            if (id == 0) savePart(be, d.withWhitelist(!d.whitelist()));
            else if (id == 1) savePart(be, d.withPriority(Math.max(-9, d.priority() - 1)));
            else if (id == 2) savePart(be, d.withPriority(Math.min(9, d.priority() + 1)));
            else if (id == 3) {
                for (int i = 0; i < 9; i++) filter.setItem(i, ItemStack.EMPTY);
                filter.setChanged();
            }
            sync();
            return true;
        }

        @Override
        public boolean stillValid(Player p) {
            return be == null || (!be.isRemoved() && p.distanceToSqr(be.getBlockPos().getX() + 0.5, be.getBlockPos().getY() + 0.5, be.getBlockPos().getZ() + 0.5) <= 64);
        }

        @Override
        public ItemStack quickMoveStack(Player p, int index) {
            if (index >= 9 && be != null) {
                ItemStack s = slots.get(index).getItem();
                if (!s.isEmpty()) for (int i = 0; i < 9; i++) if (filter.getItem(i).isEmpty()) { filter.setItem(i, s.copyWithCount(1)); filter.setChanged(); break; }
            }
            return ItemStack.EMPTY;
        }
    }

    public static final class WorkbenchMenu extends AbstractContainerMenu {
        final Container cellSlot;
        final SimpleContainer ghosts = new SimpleContainer(18);
        final BlockEntity be;
        final DataSlot flags = DataSlot.standalone();
        ItemStack lastCell = ItemStack.EMPTY;

        public WorkbenchMenu(int id, Inventory inv, net.minecraft.network.FriendlyByteBuf buf) { this(id, inv, new SimpleContainer(1), null); buf.readBlockPos(); }
        WorkbenchMenu(int id, Inventory inv, Container c, BlockEntity be) {
            super(WORKBENCH_MENU, id);
            this.cellSlot = c;
            this.be = be;
            addSlot(new FilterSlot(c, 0, 8, 20, UraniumStorage::isCell) {
                @Override public int getMaxStackSize() { return 1; }
            });
            for (int i = 0; i < 18; i++) addSlot(new GhostSlot(ghosts, i, 44 + (i % 9) * 14, 20 + (i / 9) * 18));
            addPlayerSlots(this, inv, 8, 84, this::addSlot);
            addDataSlot(flags);
        }

        ItemStack cell() { return cellSlot.getItem(0); }

        // Recharge les filtres fantomes quand la cellule change ; publie les drapeaux des cartes.
        @Override
        public void broadcastChanges() {
            if (be != null) {
                ItemStack c = cell();
                if (c != lastCell) {
                    lastCell = c;
                    List<ItemStackTemplate> part = isCell(c) ? CellSpec.data(c).partition() : List.of();
                    for (int i = 0; i < 18; i++) ghosts.setItem(i, i < part.size() ? part.get(i).withCount(1).create() : ItemStack.EMPTY);
                }
                CellData d = isCell(c) ? CellSpec.data(c) : CellData.EMPTY;
                flags.set((d.equal() ? 1 : 0) | (d.overflow() ? 2 : 0) | (c.isEmpty() ? 0 : 4));
            }
            super.broadcastChanges();
        }

        void writePartition() {
            ItemStack c = cell();
            if (!isCell(c)) return;
            List<ItemStackTemplate> l = new ArrayList<>();
            for (int i = 0; i < 18; i++) if (!ghosts.getItem(i).isEmpty()) l.add(ItemStackTemplate.fromNonEmptyStack(ghosts.getItem(i).copyWithCount(1)));
            c.set(CELL, CellSpec.data(c).withPartition(l));
            cellSlot.setChanged();
        }

        @Override
        public void clicked(int slot, int button, ContainerInput input, Player p) {
            if (slot >= 1 && slot <= 18) {
                if (input != ContainerInput.PICKUP || !isCell(cell())) return;
                ItemStack carried = getCarried();
                ghosts.setItem(slot - 1, carried.isEmpty() ? ItemStack.EMPTY : carried.copyWithCount(1));
                writePartition();
                return;
            }
            super.clicked(slot, button, input, p);
        }

        @Override
        public boolean clickMenuButton(Player p, int id) {
            ItemStack c = cell();
            CellSpec ci = cellSpec(c);
            if (ci == null) return false;
            CellData d = CellSpec.data(c);
            switch (id) {
                case 0 -> { for (int i = 0; i < 18; i++) ghosts.setItem(i, ItemStack.EMPTY); writePartition(); }
                case 1 -> {
                    int i = 0;
                    for (int k = 0; k < 18; k++) ghosts.setItem(k, ItemStack.EMPTY);
                    if (!ci.fluid()) for (StoredItem it : d.items()) if (i < 18) ghosts.setItem(i++, it.stack().copyWithCount(1));
                    writePartition();
                }
                case 2 -> toggleCard(p, c, item(CARD_EQUAL), d.equal(), d.withEqual(!d.equal()));
                case 3 -> toggleCard(p, c, item(CARD_OVERFLOW), d.overflow(), d.withOverflow(!d.overflow()));
                default -> { return false; }
            }
            cellSlot.setChanged();
            return true;
        }

        // Activer une carte la consomme depuis l'inventaire du joueur ; la retirer la rend.
        private static void toggleCard(Player p, ItemStack cell, Item card, boolean was, CellData next) {
            if (was) {
                cell.set(CELL, next);
                p.getInventory().placeItemBackInInventory(new ItemStack(card));
                return;
            }
            Inventory inv = p.getInventory();
            for (int i = 0; i < inv.getContainerSize(); i++) {
                if (inv.getItem(i).getItem() == card) {
                    inv.getItem(i).shrink(1);
                    cell.set(CELL, next);
                    return;
                }
            }
            p.sendOverlayMessage(Component.literal("You need a " + card.getName(new ItemStack(card)).getString() + " in your inventory.").withStyle(ChatFormatting.RED));
        }

        @Override public boolean stillValid(Player p) { return cellSlot.stillValid(p); }

        @Override
        public ItemStack quickMoveStack(Player p, int index) {
            if (index >= 1 && index <= 18) return ItemStack.EMPTY; // filtres fantomes : jamais deplaces (sinon duplication)
            return quickMove(this, slots, index, 19, (s, fromOwn) -> fromOwn ? moveItemStackTo(s, 19, 55, true) : moveItemStackTo(s, 0, 1, false));
        }
    }

    public static final class IoPortMenu extends AbstractContainerMenu {
        final Container c;
        final BlockEntity be;
        final DataSlot mode = DataSlot.standalone();

        public IoPortMenu(int id, Inventory inv, net.minecraft.network.FriendlyByteBuf buf) { this(id, inv, new SimpleContainer(2), null); buf.readBlockPos(); }
        IoPortMenu(int id, Inventory inv, Container c, BlockEntity be) {
            super(IO_PORT_MENU, id);
            this.c = c;
            this.be = be;
            addSlot(new FilterSlot(c, 0, 52, 35, UraniumStorage::isCell) {
                @Override public int getMaxStackSize() { return 1; }
            });
            addSlot(new FilterSlot(c, 1, 108, 35, s -> false));
            addPlayerSlots(this, inv, 8, 84, this::addSlot);
            addDataSlot(mode);
        }

        @Override
        public void broadcastChanges() {
            if (be != null) mode.set(partOf(be).mode());
            super.broadcastChanges();
        }

        @Override
        public boolean clickMenuButton(Player p, int id) {
            if (be == null || id != 0) return false;
            savePart(be, partOf(be).withMode(1 - partOf(be).mode()));
            return true;
        }

        @Override public boolean stillValid(Player p) { return c.stillValid(p); }

        @Override
        public ItemStack quickMoveStack(Player p, int index) {
            return quickMove(this, slots, index, 2, (s, fromOwn) -> fromOwn ? moveItemStackTo(s, 2, 38, true) : moveItemStackTo(s, 0, 1, false));
        }
    }

    // ---- Terminal : la grille est hors slots (paquets), seul l'inventaire du joueur est en slots.
    // Encodeur de motifs : inventaire MCreator 2 cases (0 = motif vierge ou a reecrire, 1 = motif encode).
    // La grille fantome 3x3 est gardee dans les donnees attachees (comme le filtre d'un bus).
    public static final class EncoderMenu extends AbstractContainerMenu {
        final Container inv, grid;
        final SimpleContainer preview = new SimpleContainer(1);
        final BlockEntity be;

        public EncoderMenu(int id, Inventory pinv, net.minecraft.network.FriendlyByteBuf buf) { this(id, pinv, new SimpleContainer(2), new SimpleContainer(9), null); buf.readBlockPos(); }
        EncoderMenu(int id, Inventory pinv, Container c, BlockEntity be) { this(id, pinv, c, new BusFilter(be), be); }

        private EncoderMenu(int id, Inventory pinv, Container c, Container grid, BlockEntity be) {
            super(ENCODER_MENU, id);
            this.inv = c;
            this.grid = grid;
            this.be = be;
            for (int i = 0; i < 9; i++) addSlot(new GhostSlot(grid, i, 8 + (i % 3) * 18, 17 + (i / 3) * 18));
            addSlot(new GhostSlot(preview, 0, 82, 35));
            addSlot(new FilterSlot(c, 0, 152, 17, s -> is(s, BLANK_PATTERN) || is(s, ENCODED_PATTERN)));
            addSlot(new FilterSlot(c, 1, 152, 53, s -> false));
            addPlayerSlots(this, pinv, 8, 84, this::addSlot);
            if (be != null) updatePreview();
        }

        CraftingInput input() {
            List<ItemStack> l = new ArrayList<>();
            for (int i = 0; i < 9; i++) l.add(grid.getItem(i).copyWithCount(1));
            return CraftingInput.of(3, 3, l);
        }

        void updatePreview() {
            if (be == null || !(be.getLevel() instanceof ServerLevel sl)) return;
            CraftingInput in = input();
            ItemStack out = ItemStack.EMPTY;
            if (!in.isEmpty()) {
                Optional<RecipeHolder<CraftingRecipe>> r = sl.recipeAccess().getRecipeFor(RecipeType.CRAFTING, in, sl);
                if (r.isPresent()) out = r.get().value().assemble(in);
            }
            preview.setItem(0, out);
        }

        @Override
        public void clicked(int slot, int button, ContainerInput input, Player p) {
            if (slot >= 0 && slot < 9) {
                if (input != ContainerInput.PICKUP) return;
                ItemStack c = getCarried();
                grid.setItem(slot, c.isEmpty() ? ItemStack.EMPTY : c.copyWithCount(1));
                grid.setChanged();
                updatePreview();
                return;
            }
            if (slot == 9) return;
            super.clicked(slot, button, input, p);
        }

        @Override
        public boolean clickMenuButton(Player p, int id) {
            if (be == null) return false;
            if (id == 0) {
                ItemStack res = preview.getItem(0), blank = inv.getItem(0);
                if (res.isEmpty() || blank.isEmpty() || !inv.getItem(1).isEmpty()) return true;
                List<FilterEntry> ins = new ArrayList<>();
                for (int i = 0; i < 9; i++) if (!grid.getItem(i).isEmpty()) ins.add(new FilterEntry(i, ItemStackTemplate.fromNonEmptyStack(grid.getItem(i).copyWithCount(1))));
                ItemStack pat = new ItemStack(item(ENCODED_PATTERN));
                pat.set(PATTERN, new PatternData(ins, ItemStackTemplate.fromNonEmptyStack(res)));
                blank.shrink(1);
                inv.setItem(1, pat);
                inv.setChanged();
            } else if (id == 1) {
                for (int i = 0; i < 9; i++) grid.setItem(i, ItemStack.EMPTY);
                grid.setChanged();
                updatePreview();
            } else if (id == 2) {
                // relire la grille d'un motif encode pose dans la case d'entree
                PatternData d = patternOf(inv.getItem(0));
                if (d != null) {
                    List<ItemStack> g = d.grid();
                    for (int i = 0; i < 9; i++) grid.setItem(i, g.get(i));
                    grid.setChanged();
                    updatePreview();
                }
            }
            return true;
        }

        @Override
        public boolean stillValid(Player p) {
            return be == null || (!be.isRemoved() && p.distanceToSqr(be.getBlockPos().getX() + 0.5, be.getBlockPos().getY() + 0.5, be.getBlockPos().getZ() + 0.5) <= 64);
        }

        @Override
        public ItemStack quickMoveStack(Player p, int index) {
            return quickMove(this, slots, index, 12, (s, fromOwn) -> fromOwn ? moveItemStackTo(s, 12, 48, true)
                    : (is(s, BLANK_PATTERN) || is(s, ENCODED_PATTERN)) && moveItemStackTo(s, 10, 11, false));
        }
    }

    // Assembleur : inventaire MCreator de 9 cases, seulement des motifs encodes.
    public static final class AssemblerMenu extends AbstractContainerMenu {
        final Container c;

        public AssemblerMenu(int id, Inventory inv, net.minecraft.network.FriendlyByteBuf buf) { this(id, inv, new SimpleContainer(9), buf.readBlockPos()); }
        AssemblerMenu(int id, Inventory inv, Container c, BlockPos pos) {
            super(ASSEMBLER_MENU, id);
            this.c = c;
            for (int i = 0; i < 9; i++) addSlot(new FilterSlot(c, i, 62 + (i % 3) * 18, 17 + (i / 3) * 18, UraniumStorage::isPattern) {
                @Override public int getMaxStackSize() { return 1; }
            });
            addPlayerSlots(this, inv, 8, 84, this::addSlot);
        }

        @Override public boolean stillValid(Player p) { return c.stillValid(p); }

        @Override
        public ItemStack quickMoveStack(Player p, int index) {
            return quickMove(this, slots, index, 9, (s, fromOwn) -> fromOwn ? moveItemStackTo(s, 9, 45, true) : isPattern(s) && moveItemStackTo(s, 0, 9, false));
        }
    }

    public static final class TerminalMenu extends AbstractContainerMenu {
        // Mise en page (2026-12-17) : grille du reseau a gauche, table de craft 3x3 a droite (panneau de 106 px),
        // inventaire du joueur en bas a gauche. Tout est dans le cadre de l'interface.
        static final int ROWS = 6, PY = 20 + ROWS * 18 + 36, CX = 200, CY = 20, RX = 278, RY = 38;
        static final int GRID0 = 36, RESULT = 45;
        final BlockPos pos;
        final boolean wireless;
        final Player player;
        final net.minecraft.world.inventory.TransientCraftingContainer craft;
        final net.minecraft.world.inventory.ResultContainer result = new net.minecraft.world.inventory.ResultContainer();
        int syncTimer;
        int lastHash = 1;
        boolean sentRecipes;
        String msg = "";
        int msgCol = 0xFFD8DEE6;
        long msgUntil;

        public TerminalMenu(int id, Inventory inv, net.minecraft.network.FriendlyByteBuf buf) { this(id, inv, buf.readBlockPos(), buf.readBoolean()); }

        TerminalMenu(int id, Inventory inv, BlockPos pos, boolean wireless) {
            super(TERMINAL_MENU, id);
            this.pos = pos;
            this.wireless = wireless;
            this.player = inv.player;
            addPlayerSlots(this, inv, 8, PY, this::addSlot);
            craft = new net.minecraft.world.inventory.TransientCraftingContainer(this, 3, 3);
            for (int i = 0; i < 9; i++) addSlot(new Slot(craft, i, CX + (i % 3) * 18, CY + (i / 3) * 18));
            addSlot(new TermResultSlot(inv.player, RX, RY));
        }

        // Case resultat : apres chaque craft, les cases de la grille qui se sont videes sont remplies depuis le reseau
        // (meme objet), et les restes (seau vide...) partent dans le reseau.
        final class TermResultSlot extends net.minecraft.world.inventory.ResultSlot {
            TermResultSlot(Player p, int x, int y) { super(p, craft, result, 0, x, y); }

            @Override
            public void onTake(Player p, ItemStack carried) {
                ItemStack[] before = new ItemStack[9];
                for (int i = 0; i < 9; i++) {
                    ItemStack s = craft.getItem(i);
                    before[i] = s.isEmpty() ? ItemStack.EMPTY : s.copyWithCount(1);
                }
                super.onTake(p, carried);
                if (p instanceof ServerPlayer) refill(before);
            }
        }

        void refill(ItemStack[] before) {
            Network n = net(player);
            if (!n.online()) return;
            for (int i = 0; i < 9; i++) {
                if (before[i].isEmpty()) continue;
                ItemStack cur = craft.getItem(i);
                if (!cur.isEmpty() && !ItemStack.isSameItemSameComponents(cur, before[i])) {
                    ItemStack rest = n.insertStack(cur.copy());
                    if (!rest.isEmpty() && !player.getInventory().add(rest)) player.drop(rest, false);
                    craft.setItem(i, ItemStack.EMPTY);
                    cur = ItemStack.EMPTY;
                }
                if (cur.isEmpty()) {
                    Key k = new Key(before[i]);
                    if (n.extract(k, 1, false) == 1) craft.setItem(i, k.proto.copy());
                }
            }
        }

        @Override
        public void slotsChanged(Container c) {
            super.slotsChanged(c);
            if (c == craft) updateResult();
        }

        void updateResult() {
            if (!(player.level() instanceof ServerLevel sl)) return;
            CraftingInput in = craft.asCraftInput();
            ItemStack out = ItemStack.EMPTY;
            if (!in.isEmpty()) {
                Optional<RecipeHolder<CraftingRecipe>> r = sl.recipeAccess().getRecipeFor(RecipeType.CRAFTING, in, sl);
                if (r.isPresent()) {
                    ItemStack a = r.get().value().assemble(in);
                    if (a.isItemEnabled(sl.enabledFeatures())) out = a;
                }
            }
            result.setItem(0, out);
        }

        // Vide la grille dans le reseau (ou l'inventaire si le reseau est plein / hors ligne).
        void returnGrid(Player p) {
            Network n = net(p);
            for (int i = 0; i < 9; i++) {
                ItemStack s = craft.removeItemNoUpdate(i);
                if (s.isEmpty()) continue;
                if (n.online()) s = n.insertStack(s);
                if (!s.isEmpty() && !p.getInventory().add(s)) p.drop(s, false);
            }
            updateResult();
        }

        @Override
        public void removed(Player p) {
            super.removed(p);
            if (p instanceof ServerPlayer) UraniumDatacenter.as(p, () -> returnGrid(p));
        }

        // Tout ce que le joueur fait dans ce menu passe par ses droits et par l'historique du datacenter.
        @Override
        public void clicked(int slot, int button, ContainerInput input, Player p) { UraniumDatacenter.as(p, () -> super.clicked(slot, button, input, p)); }

        void say(Component c) {
            msg = c.getString();
            var col = c.getStyle().getColor();
            int v = col == null ? -1 : col.getValue();
            msgCol = v == 0xFF5555 ? 0xFFFF6A5E : v == 0x55FF55 ? 0xFF57D66B : 0xFFA9C4E0;
            msgUntil = player.level().getGameTime() + 400;
            syncTimer = 10;
        }

        // Remplit la grille avec la recette de l'objet : son motif s'il en a un, sinon une recette d'etabli,
        // en prenant les ingredients dans le reseau (on prefere la recette dont tout est disponible).
        void fillGrid(ServerPlayer sp, Network n, ItemStack want) {
            returnGrid(sp);
            Map<Key, Long> avail = n.contents();
            PatternData pat = n.patterns().get(new Key(want));
            List<Optional<net.minecraft.world.item.crafting.Ingredient>> lay = null;
            List<ItemStack> exact = pat != null ? pat.grid() : null;
            if (exact == null) {
                lay = Recipes.find((ServerLevel) sp.level(), want.getItem(), avail);
                if (lay == null) {
                    say(Component.literal("No crafting table recipe for " + want.getHoverName().getString() + ".").withStyle(ChatFormatting.RED));
                    return;
                }
            }
            List<String> missing = new ArrayList<>();
            for (int i = 0; i < 9; i++) {
                Key k = null;
                String need = null;
                if (exact != null) {
                    ItemStack e = exact.get(i);
                    if (e.isEmpty()) continue;
                    k = avail.getOrDefault(new Key(e), 0L) > 0 ? new Key(e) : null;
                    need = e.getHoverName().getString();
                } else {
                    Optional<net.minecraft.world.item.crafting.Ingredient> o = lay.get(i);
                    if (o.isEmpty()) continue;
                    k = Recipes.pick(o.get(), avail);
                    need = Recipes.name(o.get());
                }
                if (k != null && n.extract(k, 1, false) == 1) {
                    avail.merge(k, -1L, Long::sum);
                    craft.setItem(i, k.proto.copy());
                } else if (!missing.contains(need)) missing.add(need);
            }
            updateResult();
            if (missing.isEmpty()) say(Component.literal("Recipe of " + want.getHoverName().getString() + " placed. Take the result, or shift-click it to craft a stack.").withStyle(ChatFormatting.GREEN));
            else say(Component.literal("Missing in the network: " + String.join(", ", missing)).withStyle(ChatFormatting.RED));
        }

        /** Le monde du relais : pas forcement celui du joueur, avec un module inter-dimensionnel. Null cote client. */
        ServerLevel home;

        static void open(ServerPlayer sp, BlockPos pos, boolean wireless, Component title) { open(sp, sp.level(), pos, wireless, title); }

        static void open(ServerPlayer sp, ServerLevel home, BlockPos pos, boolean wireless, Component title) {
            if (UraniumDatacenter.refused(sp, Networks.get(home, pos), UraniumDatacenter.READ)) return;
            sp.openMenu(new SimpleProvider(title, (id, inv) -> { TerminalMenu m = new TerminalMenu(id, inv, pos, wireless); m.home = home; return m; }), buf -> {
                buf.writeBlockPos(pos);
                buf.writeBoolean(wireless);
            });
        }

        static String wirelessProblem(Player p, BlockPos ap, String dim) {
            ServerLevel l = UraniumCards.world(p, dim);
            if (l == null) return "The dimension of the access point no longer exists.";
            if (!l.isLoaded(ap) || role(l.getBlockState(ap)) != Role.ACCESS_POINT || !(l.getBlockEntity(ap) instanceof Container be))
                return "The linked access point is gone or not loaded.";
            if (l != p.level() && !UraniumCards.anywhere(be)) return "The access point is in another dimension. An interdimensional module would reach it.";
            if (!UraniumRelay.reaches(p, l, ap, be)) return "Out of range (" + range(be) + " blocks).";
            if (!Networks.get(l, ap).online()) return "The network has no power.";
            return null;
        }

        Network net(Player p) { return Networks.get(home != null ? home : p.level(), pos); }

        @Override
        public boolean canTakeItemForPickAll(ItemStack carried, Slot target) {
            return target.container != result && super.canTakeItemForPickAll(carried, target);
        }

        @Override
        public boolean stillValid(Player p) {
            Level l = home != null ? home : p.level();
            if (!l.isLoaded(pos) || p instanceof ServerPlayer && UraniumDatacenter.access(net(p), p) < UraniumDatacenter.READ) return false;
            if (wireless) return role(l.getBlockState(pos)) == Role.ACCESS_POINT && l.getBlockEntity(pos) instanceof Container be && UraniumRelay.reaches(p, l, pos, be);
            return role(l.getBlockState(pos)) == Role.TERMINAL && (p.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64 || UraniumComputer.reaches(p, pos));
        }

        // Synchronisation : toutes les 10 ticks, seulement si le contenu a change (hash).
        void serverTick(ServerPlayer sp) {
            if (++syncTimer < 10) return;
            syncTimer = 0;
            Network n = net(sp);
            Map<Key, Long> items = new HashMap<>();
            Map<String, Long> fluids = new HashMap<>();
            if (n.online()) for (Store s : n.stores()) {
                s.collect(items);
                s.collectFluids(fluids);
            }
            long[] t = n.online() ? n.totals() : new long[] { 0, 0, 0 };
            long room = 0; // place pour l'eau, en mB ; -1 : aucune cellule a liquides
            boolean cells = false;
            if (n.online()) for (Store s : n.stores()) if (s instanceof CellStore c && c.spec().fluid()) { cells = true; room += c.insertFluid(fluidId(Fluids.WATER), Long.MAX_VALUE / 1024, true); }
            if (!cells) room = -1;
            List<ItemStack> craftable = new ArrayList<>();
            if (n.online()) for (Key k : n.patterns().keySet()) craftable.add(k.proto);
            String status = n.online() ? Crafting.status(n) : "";
            if (!msg.isEmpty() && sp.level().getGameTime() > msgUntil) msg = "";
            if (!sentRecipes) {
                sentRecipes = true;
                PacketDistributor.sendToPlayer(sp, new TerminalRecipes(containerId, Recipes.outputs((ServerLevel) sp.level())));
            }
            int h = Objects.hash(n.online(), t[0], t[1], t[2], status, msg, msgCol, room);
            for (ItemStack c : craftable) h = h * 31 + ItemStack.hashItemAndComponents(c);
            for (Map.Entry<Key, Long> en : items.entrySet()) h = h * 31 + en.getKey().hash * 17 + Long.hashCode(en.getValue());
            for (Map.Entry<String, Long> en : fluids.entrySet()) h = h * 31 + en.getKey().hashCode() + Long.hashCode(en.getValue());
            if (h == lastHash) return;
            lastHash = h;
            List<ItemStack> stacks = new ArrayList<>();
            List<Long> counts = new ArrayList<>();
            for (Map.Entry<Key, Long> en : items.entrySet()) {
                stacks.add(en.getKey().proto);
                counts.add(en.getValue());
            }
            List<String> fl = new ArrayList<>(fluids.keySet());
            List<Long> fa = new ArrayList<>();
            for (String f : fl) fa.add(fluids.get(f));
            PacketDistributor.sendToPlayer(sp, new TerminalSync(containerId, stacks, counts, fl, fa, n.online(), t[0], t[1], t[2], craftable, status, msg, msgCol, room));
        }

        @Override
        public void broadcastChanges() {
            super.broadcastChanges();
            if (player instanceof ServerPlayer sp) serverTick(sp);
        }

        void handle(ServerPlayer sp, TerminalAction a) {
            if (a.containerId() != containerId || !stillValid(sp)) return;
            Network n = net(sp);
            if (!n.online()) return;
            ItemStack carried = getCarried();
            switch (a.action()) {
                case TerminalAction.CLICK_ITEM -> {
                    if (!carried.isEmpty()) {
                        insertCarried(n, a.button() == 1);
                        break;
                    }
                    if (a.stack().isEmpty()) break;
                    Key k = new Key(a.stack());
                    int max = k.proto.getMaxStackSize();
                    long want = a.button() == 1 ? Math.max(1, (n.extract(k, max, true) + 1) / 2) : max;
                    long got = n.extract(k, want, false);
                    if (got <= 0) break;
                    ItemStack out = k.proto.copyWithCount((int) got);
                    if (a.shift()) {
                        sp.getInventory().add(out);
                        if (!out.isEmpty()) {
                            ItemStack rest = n.insertStack(out);
                            if (!rest.isEmpty()) sp.drop(rest, false);
                        }
                    } else setCarried(out);
                }
                case TerminalAction.INSERT -> insertCarried(n, a.button() == 1);
                case TerminalAction.CLICK_FLUID -> clickFluid(sp, n, a.fluid());
                case TerminalAction.CRAFT -> {
                    if (!a.stack().isEmpty()) say(Crafting.request(sp, n, new Key(a.stack()), Math.max(1, Math.min(4096, a.button()))));
                }
                case TerminalAction.CLEAR_GRID -> returnGrid(sp);
                case TerminalAction.FILL_GRID -> {
                    if (!a.stack().isEmpty()) fillGrid(sp, n, a.stack());
                }
                case TerminalAction.DEPOSIT -> {
                    Inventory inv = sp.getInventory();
                    for (int i = 9; i < 36; i++) {
                        ItemStack s = inv.getItem(i);
                        if (!s.isEmpty()) inv.setItem(i, n.insertStack(s));
                    }
                }
                default -> {}
            }
            if (wireless) UraniumRelay.moved(sp, home != null ? home : sp.level(), pos);
            broadcastChanges();
            syncTimer = 10;
        }

        private void insertCarried(Network n, boolean one) {
            ItemStack c = getCarried();
            if (c.isEmpty()) return;
            if (c.getItem() instanceof BucketItem bi && bi.content != Fluids.EMPTY) {
                if (n.insertFluid(fluidId(bi.content), 1000, true) == 1000) {
                    n.insertFluid(fluidId(bi.content), 1000, false);
                    setCarried(new ItemStack(Items.BUCKET));
                    say(Component.literal("Poured 1 bucket.").withStyle(ChatFormatting.DARK_GREEN));
                } else say(Component.literal("No room for this liquid: put a fluid cell in a fluid cabinet.").withStyle(ChatFormatting.RED));
                return;
            }
            if (one) {
                if (n.insert(new Key(c), 1, false) == 1) c.shrink(1);
            } else setCarried(n.insertStack(c));
        }

        private void clickFluid(ServerPlayer sp, Network n, String f) {
            ItemStack c = getCarried();
            if (c.getItem() == Items.BUCKET) {
                Fluid fl = fluidOf(f);
                Item bucket = fl.getBucket();
                if (bucket == Items.AIR || n.extractFluid(f, 1000, true) < 1000) return;
                n.extractFluid(f, 1000, false);
                c.shrink(1);
                ItemStack full = new ItemStack(bucket);
                if (c.isEmpty()) setCarried(full);
                else if (!sp.getInventory().add(full)) sp.drop(full, false);
            } else insertCarried(n, false);
        }

        // Shift-clic depuis l'inventaire : tout part dans le reseau.
        @Override
        public ItemStack quickMoveStack(Player p, int index) {
            if (p.level().isClientSide()) return ItemStack.EMPTY;
            if (index == RESULT) {
                // Shift-clic sur le resultat : craft en boucle (jusqu'a une pile) en rechargeant la grille depuis le reseau.
                Slot rs = slots.get(RESULT);
                ItemStack first = rs.getItem().copy();
                int made = 0;
                for (int guard = 0; guard < 64 && made < first.getMaxStackSize() && rs.hasItem(); guard++) {
                    ItemStack r = rs.getItem().copy();
                    if (!ItemStack.isSameItemSameComponents(r, first)) break;
                    made += r.getCount();
                    ItemStack give = r.copy();
                    p.getInventory().add(give);
                    if (!give.isEmpty()) {
                        ItemStack rest = net(p).insertStack(give);
                        if (!rest.isEmpty()) p.drop(rest, false);
                    }
                    rs.onTake(p, r);
                }
                syncTimer = 10;
                return ItemStack.EMPTY;
            }
            Slot s = slots.get(index);
            if (!s.hasItem()) return ItemStack.EMPTY;
            Network n = net(p);
            if (s.getItem().getItem() instanceof BucketItem bi && bi.content != Fluids.EMPTY && s.getItem().getCount() == 1 && n.insertFluid(fluidId(bi.content), 1000, true) == 1000) { // le liquide va dans une cellule, le seau reste
                n.insertFluid(fluidId(bi.content), 1000, false);
                s.setByPlayer(new ItemStack(Items.BUCKET));
                syncTimer = 10;
                return ItemStack.EMPTY;
            }
            ItemStack rest = n.insertStack(s.getItem());
            s.setByPlayer(rest);
            syncTimer = 10;
            return ItemStack.EMPTY;
        }
    }

    // ===================================================================== paquets
    public record TerminalSync(int containerId, List<ItemStack> stacks, List<Long> counts, List<String> fluids, List<Long> amounts,
                               boolean online, long used, long total, long types, List<ItemStack> craftables, String status,
                               String msg, int msgCol, long room) implements CustomPacketPayload {
        public static final Type<TerminalSync> TYPE = new Type<>(id("terminal_sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, TerminalSync> CODEC = StreamCodec.of((buf, v) -> {
            buf.writeVarInt(v.containerId);
            buf.writeVarInt(v.stacks.size());
            for (int i = 0; i < v.stacks.size(); i++) {
                ItemStack.STREAM_CODEC.encode(buf, v.stacks.get(i));
                buf.writeVarLong(v.counts.get(i));
            }
            buf.writeVarInt(v.fluids.size());
            for (int i = 0; i < v.fluids.size(); i++) {
                buf.writeUtf(v.fluids.get(i));
                buf.writeVarLong(v.amounts.get(i));
            }
            buf.writeBoolean(v.online);
            buf.writeVarLong(v.used);
            buf.writeVarLong(v.total);
            buf.writeVarLong(v.types);
            buf.writeVarInt(v.craftables.size());
            for (ItemStack c : v.craftables) ItemStack.STREAM_CODEC.encode(buf, c);
            buf.writeUtf(v.status);
            buf.writeUtf(v.msg);
            buf.writeInt(v.msgCol);
            buf.writeLong(v.room);
        }, buf -> {
            int cid = buf.readVarInt();
            int n = buf.readVarInt();
            List<ItemStack> st = new ArrayList<>();
            List<Long> ct = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                st.add(ItemStack.STREAM_CODEC.decode(buf));
                ct.add(buf.readVarLong());
            }
            int m = buf.readVarInt();
            List<String> fl = new ArrayList<>();
            List<Long> fa = new ArrayList<>();
            for (int i = 0; i < m; i++) {
                fl.add(buf.readUtf());
                fa.add(buf.readVarLong());
            }
            boolean on = buf.readBoolean();
            long u = buf.readVarLong(), tt = buf.readVarLong(), ty = buf.readVarLong();
            int cn = buf.readVarInt();
            List<ItemStack> cr = new ArrayList<>();
            for (int i = 0; i < cn; i++) cr.add(ItemStack.STREAM_CODEC.decode(buf));
            String status = buf.readUtf(), msg = buf.readUtf();
            return new TerminalSync(cid, st, ct, fl, fa, on, u, tt, ty, cr, status, msg, buf.readInt(), buf.readLong());
        });

        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    // Objets qu'une recette d'etabli sait faire (ids), pour la recherche du terminal : envoye une fois par ouverture.
    public record TerminalRecipes(int containerId, List<String> items) implements CustomPacketPayload {
        public static final Type<TerminalRecipes> TYPE = new Type<>(id("terminal_recipes"));
        public static final StreamCodec<RegistryFriendlyByteBuf, TerminalRecipes> CODEC = StreamCodec.of((buf, v) -> {
            buf.writeVarInt(v.containerId);
            buf.writeVarInt(v.items.size());
            for (String s : v.items) buf.writeUtf(s);
        }, buf -> {
            int cid = buf.readVarInt(), n = buf.readVarInt();
            List<String> l = new ArrayList<>();
            for (int i = 0; i < n; i++) l.add(buf.readUtf());
            return new TerminalRecipes(cid, l);
        });

        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record TerminalAction(int containerId, int action, ItemStack stack, String fluid, int button, boolean shift) implements CustomPacketPayload {
        static final int CLICK_ITEM = 0, INSERT = 1, CLICK_FLUID = 2, DEPOSIT = 3, CRAFT = 4, CLEAR_GRID = 5, FILL_GRID = 6;
        public static final Type<TerminalAction> TYPE = new Type<>(id("terminal_action"));
        public static final StreamCodec<RegistryFriendlyByteBuf, TerminalAction> CODEC = StreamCodec.of((buf, v) -> {
            buf.writeVarInt(v.containerId);
            buf.writeVarInt(v.action);
            ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, v.stack);
            buf.writeUtf(v.fluid);
            buf.writeVarInt(v.button);
            buf.writeBoolean(v.shift);
        }, buf -> new TerminalAction(buf.readVarInt(), buf.readVarInt(), ItemStack.OPTIONAL_STREAM_CODEC.decode(buf), buf.readUtf(), buf.readVarInt(), buf.readBoolean()));

        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    // ===================================================================== client
    public static final class ClientData {
        static TerminalSync last;
        static int recipesFor = -1;
        static List<ItemStack> recipes = List.of();

        static void accept(TerminalSync s) { last = s; }

        static void acceptRecipes(TerminalRecipes r) {
            List<ItemStack> l = new ArrayList<>();
            for (String s : r.items()) {
                Identifier i = Identifier.tryParse(s);
                if (i == null) continue;
                Item it = BuiltInRegistries.ITEM.getValue(i);
                if (it != Items.AIR) l.add(new ItemStack(it));
            }
            recipes = l;
            recipesFor = r.containerId();
        }
    }

    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static final class ClientEvents {
        @SubscribeEvent
        public static void screens(RegisterMenuScreensEvent e) {
            e.register(TERMINAL_MENU, TerminalScreen::new);
            e.register(BUS_MENU, BusScreen::new);
            e.register(WORKBENCH_MENU, WorkbenchScreen::new);
            e.register(IO_PORT_MENU, IoPortScreen::new);
            e.register(ENCODER_MENU, EncoderScreen::new);
            e.register(ASSEMBLER_MENU, AssemblerScreen::new);
        }
    }

    // Petite boite a outils de dessin : cadre et cases de tous les ecrans du mod (UraniumReactorClient.steel, well).
    static final class Ui {
        static final int INK = 0xFFD8DEE6, DIM = 0xFF8C98A6, BAD = 0xFFFF6A5E, BLUE = 0xFF7CB8E6, STEEL = 0xFF5D6875, ACCENT = 0xFF5F9FC4;
        /** Case fantome (filtre, motif) : bleutee, on n'y range rien. */
        static void ghost(GuiGraphicsExtractor g, int x, int y, int w) {
            g.fill(x - 1, y - 1, x + w + 1, y + 17, 0xFF3F5268);
            g.fill(x, y, x + w, y + 16, 0xFF182230);
        }
        static int bw(net.minecraft.client.gui.Font f, String s, int min) { return Math.max(min, f.width(s) + 10); }
        static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
            UraniumReactorClient.steel(g, x, y, w, h, 15, ACCENT);
        }

        static void slot(GuiGraphicsExtractor g, int x, int y) {
            UraniumReactorClient.well(g, x, y);
        }

        static void playerSlots(GuiGraphicsExtractor g, int x0, int y0) {
            for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) slot(g, x0 + 8 + c * 18, y0 + r * 18);
            for (int c = 0; c < 9; c++) slot(g, x0 + 8 + c * 18, y0 + 58);
        }

        static String fmt(long n) {
            if (n < 1000) return Long.toString(n);
            if (n < 10_000) return String.format(Locale.ROOT, "%.1fk", n / 1000.0);
            if (n < 1_000_000) return (n / 1000) + "k";
            if (n < 10_000_000) return String.format(Locale.ROOT, "%.1fM", n / 1_000_000.0);
            if (n < 1_000_000_000) return (n / 1_000_000) + "M";
            return (n / 1_000_000_000) + "G";
        }

        static void smallText(GuiGraphicsExtractor g, net.minecraft.client.gui.Font f, String s, int rightX, int bottomY, int col) {
            float k = 0.75f;
            g.pose().pushMatrix();
            g.pose().translate(rightX - f.width(s) * k, bottomY - 8 * k);
            g.pose().scale(k, k);
            g.text(f, s, 0, 0, col, true);
            g.pose().popMatrix();
        }
    }

    // Terminal (2026-12-17) : a gauche le contenu du reseau (9x6) et l'inventaire, a droite la table de craft 3x3
    // (ingredients pris et recharges depuis le reseau), le tri, l'autocraft et les messages. Tout dans le cadre.
    public static final class TerminalScreen extends AbstractContainerScreen<TerminalMenu> {
        static final int COLS = 9, ROWS = TerminalMenu.ROWS, GX = 8, GY = 20, LW = 192, RP = 194, W = 300;
        static final int H = TerminalMenu.PY + 80;
        EditBox search;
        EditBox amount;
        Button sortBtn, liquids;
        static boolean onlyFluids;
        int scroll;
        int sort; // 0 nom, 1 quantite, 2 mod
        static final String[] SORTS = { "A-Z", "Count", "Mod" };
        // craft = un motif sait le faire (autocraft) ; recipe = une recette d'etabli existe (grille)
        record Entry(ItemStack stack, long count, String fluid, boolean craft, boolean recipe) {}
        List<Entry> view = new ArrayList<>();
        TerminalSync seen;
        List<ItemStack> seenRecipes;
        String lastQuery = "";
        int lastSort = -1;

        public TerminalScreen(TerminalMenu m, Inventory inv, Component title) {
            super(m, inv, title, W, H);
        }

        static net.minecraft.client.gui.components.Tooltip tip(String s) {
            return net.minecraft.client.gui.components.Tooltip.create(Component.literal(s));
        }

        @Override
        protected void init() {
            super.init();
            search = new EditBox(font, leftPos + 104, topPos + 5, 84, 11, Component.literal("Search"));
            search.setMaxLength(64);
            search.setBordered(true);
            search.setHint(Component.literal("Search...").withStyle(ChatFormatting.DARK_GRAY));
            search.setTooltip(tip("Name, @mod or #tag. Items that a crafting table recipe can make are listed too (blue corner)."));
            addRenderableWidget(search);
            int x = leftPos + RP + 6;
            addRenderableWidget(Button.builder(Component.literal("Clear"), b -> send(TerminalAction.CLEAR_GRID, ItemStack.EMPTY, "", 0, false))
                    .bounds(x, topPos + 78, 46, 14).tooltip(tip("Put the crafting grid back into the network")).build(UraniumReactorClient.Steel::new));
            sortBtn = addRenderableWidget(Button.builder(Component.literal(SORTS[sort]), b -> {
                sort = (sort + 1) % 3;
                b.setMessage(Component.literal(SORTS[sort]));
            }).bounds(x + 48, topPos + 78, 46, 14).tooltip(tip("Sort the network: name (A-Z), count or mod")).build(UraniumReactorClient.Steel::new));
            addRenderableWidget(Button.builder(Component.literal("Store"), b -> send(TerminalAction.DEPOSIT, ItemStack.EMPTY, "", 0, false))
                    .bounds(x, topPos + 94, 46, 14).tooltip(tip("Put your whole inventory (not the hotbar) into the network")).build(UraniumReactorClient.Steel::new));
            liquids = addRenderableWidget(Button.builder(Component.literal(onlyFluids ? "Items" : "Fluids"), b -> {
                onlyFluids = !onlyFluids;
                scroll = 0;
                lastSort = -1;
                b.setMessage(Component.literal(onlyFluids ? "Items" : "Fluids"));
            }).bounds(x + 48, topPos + 94, 46, 14).tooltip(tip("Show the liquids only, and how to store them")).build(UraniumReactorClient.Steel::new));
            amount = new EditBox(font, leftPos + RP + 58, topPos + 124, 36, 12, Component.literal("Craft amount"));
            amount.setMaxLength(4);
            amount.setValue("1");
            amount.setTooltip(tip("How many to autocraft (1 to 4096)"));
            addRenderableWidget(amount);
        }

        int craftAmount() {
            try { return Math.max(1, Math.min(4096, Integer.parseInt(amount.getValue().trim()))); } catch (NumberFormatException e) { return 1; }
        }

        void send(int action, ItemStack s, String f, int button, boolean shift) {
            ClientPacketDistributor.sendToServer(new TerminalAction(menu.containerId, action, s, f, button, shift));
        }

        void rebuild() {
            TerminalSync s = ClientData.last;
            List<ItemStack> rec = ClientData.recipesFor == menu.containerId ? ClientData.recipes : List.of();
            String q = search == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
            if (s == seen && rec == seenRecipes && q.equals(lastQuery) && sort == lastSort) return;
            seen = s;
            seenRecipes = rec;
            lastQuery = q;
            lastSort = sort;
            view = new ArrayList<>();
            if (s == null || s.containerId() != menu.containerId) return;
            Set<Item> recipeItems = new HashSet<>();
            for (ItemStack r : rec) recipeItems.add(r.getItem());
            List<ItemStack> craft = s.craftables();
            Set<Item> shown = new HashSet<>();
            for (int i = 0; i < (onlyFluids ? 0 : s.stacks().size()); i++) {
                ItemStack st = s.stacks().get(i);
                boolean c = craft.stream().anyMatch(x -> ItemStack.isSameItemSameComponents(x, st));
                if (match(st, q)) view.add(new Entry(st, s.counts().get(i), null, c, recipeItems.contains(st.getItem())));
                shown.add(st.getItem());
            }
            if (!onlyFluids) for (ItemStack c : craft)
                if (!shown.contains(c.getItem()) && match(c, q)) {
                    view.add(new Entry(c, 0, null, true, recipeItems.contains(c.getItem())));
                    shown.add(c.getItem());
                }
            for (int i = 0; i < s.fluids().size(); i++) {
                Fluid f = fluidOf(s.fluids().get(i));
                ItemStack icon = new ItemStack(f.getBucket() == Items.AIR ? Items.BUCKET : f.getBucket());
                if (match(icon, q)) view.add(new Entry(icon, s.amounts().get(i), s.fluids().get(i), false, false));
            }
            Comparator<Entry> c = switch (sort) {
                case 1 -> Comparator.comparingLong(Entry::count).reversed();
                case 2 -> Comparator.comparing(e -> BuiltInRegistries.ITEM.getKey(e.stack().getItem()).toString());
                default -> Comparator.comparing(e -> e.stack().getHoverName().getString());
            };
            view.sort(c);
            // Recherche : on ajoute a la fin les objets qu'une recette d'etabli sait faire (clic = recette dans la grille).
            if (q.length() >= 2 && !onlyFluids) {
                List<Entry> extra = new ArrayList<>();
                for (ItemStack r : rec) if (!shown.contains(r.getItem()) && match(r, q)) extra.add(new Entry(r, 0, null, false, true));
                extra.sort(Comparator.comparing(e -> e.stack().getHoverName().getString()));
                view.addAll(extra);
            }
        }

        static boolean match(ItemStack s, String q) {
            if (q.isEmpty()) return true;
            if (q.startsWith("@")) return BuiltInRegistries.ITEM.getKey(s.getItem()).getNamespace().contains(q.substring(1));
            if (q.startsWith("#")) {
                String t = q.substring(1);
                return s.typeHolder().tags().anyMatch(k -> k.location().toString().contains(t));
            }
            return s.getHoverName().getString().toLowerCase(Locale.ROOT).contains(q);
        }

        int maxScroll() { return Math.max(0, (view.size() + COLS - 1) / COLS - ROWS); }

        int indexAt(double mx, double my) {
            int cx = (int) Math.floor((mx - leftPos - GX) / 18), cy = (int) Math.floor((my - topPos - GY) / 18);
            if (mx < leftPos + GX || my < topPos + GY || cx < 0 || cx >= COLS || cy < 0 || cy >= ROWS) return -2;
            return (cy + scroll) * COLS + cx;
        }

        @Override
        public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractBackground(g, mx, my, a);
            rebuild();
            scroll = Math.min(scroll, maxScroll());
            Ui.panel(g, leftPos, topPos, LW, imageHeight);
            Ui.panel(g, leftPos + RP, topPos, W - RP, imageHeight);
            for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS; c++) Ui.slot(g, leftPos + GX + c * 18, topPos + GY + r * 18);
            // barre de defilement
            int bx = leftPos + 174, by = topPos + GY - 1, bh = ROWS * 18;
            UraniumReactorClient.frame(g, bx, by, 12, bh, 0xFF0B0E12);
            int ms = maxScroll();
            int ky = ms == 0 ? by : by + Math.round((bh - 15) * (scroll / (float) ms));
            g.fill(bx + 1, ky, bx + 11, ky + 15, ms == 0 ? 0xFF39424D : 0xFF8794A2);
            Ui.playerSlots(g, leftPos, topPos + TerminalMenu.PY);
            // table de craft
            for (int i = 0; i < 9; i++) Ui.slot(g, leftPos + TerminalMenu.CX + (i % 3) * 18, topPos + TerminalMenu.CY + (i / 3) * 18);
            int ax = leftPos + 257, ay = topPos + 46;
            g.fill(ax, ay - 1, ax + 10, ay + 2, Ui.STEEL);
            for (int i = 0; i < 4; i++) g.fill(ax + 10 + i, ay - 4 + i, ax + 11 + i, ay + 5 - i, Ui.STEEL);
            g.fill(leftPos + TerminalMenu.RX - 3, topPos + TerminalMenu.RY - 3, leftPos + TerminalMenu.RX + 19, topPos + TerminalMenu.RY + 19, 0xFF33556B);
            Ui.slot(g, leftPos + TerminalMenu.RX, topPos + TerminalMenu.RY);
            // separateurs du panneau de droite
            g.fill(leftPos + RP + 5, topPos + 112, leftPos + W - 5, topPos + 113, 0xFF39424D);
            g.fill(leftPos + RP + 5, topPos + 160, leftPos + W - 5, topPos + 161, 0xFF39424D);
            for (int i = 0; i < ROWS * COLS; i++) {
                int idx = scroll * COLS + i;
                if (idx >= view.size()) break;
                Entry e = view.get(idx);
                int x = leftPos + GX + (i % COLS) * 18, y = topPos + GY + (i / COLS) * 18;
                boolean ghost = e.count() == 0 && e.fluid() == null;
                g.item(e.stack(), x, y);
                if (ghost) g.fill(x, y, x + 16, y + 16, 0x9012161B);
                if (e.fluid() != null) {
                    g.fill(x, y, x + 3, y + 3, 0xFF3FA9F5);
                    Ui.smallText(g, font, e.count() < 1000 ? e.count() + "mB" : Ui.fmt(e.count() / 1000) + "B", x + 17, y + 17, 0xFFFFFFFF);
                } else if (e.count() > 0) Ui.smallText(g, font, Ui.fmt(e.count()), x + 17, y + 17, 0xFFFFFFFF);
                if (e.craft()) g.fill(x, y, x + 3, y + 3, 0xFFFFA020);
                else if (ghost && e.recipe()) g.fill(x, y, x + 3, y + 3, 0xFF4080FF);
                if (indexAt(mx, my) == idx) g.fill(x, y, x + 16, y + 16, 0x80FFFFFF);
            }
        }

        /** Mode liquides, rien dedans : la marche a suivre, dans la grille. */
        private void steps(GuiGraphicsExtractor g) {
            TerminalSync s = ClientData.last;
            if (!onlyFluids || !view.isEmpty() || s == null || s.containerId() != menu.containerId) return;
            String[] how = s.room() < 0 ? new String[] { "1. Craft a fluid cell.", "2. Right-click a fluid cabinet,", "    put the cell in a slot.", "3. Come back here with a", "    full bucket." }
                    : new String[] { "Empty. To fill it:", "- click here with a full bucket,", "- or an import bus on a cable,", "  facing any liquid, a tank,", "  a pumpjack or its pipeline." };
            g.fill(GX, GY, GX + COLS * 18, GY + 60, 0xE0202A33);
            for (int i = 0; i < how.length; i++) g.text(font, how[i], GX + 4, GY + 5 + i * 11, 0xFFE8EDF1, false);
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {
            steps(g);
            g.text(font, font.plainSubstrByWidth(title.getString(), 94), 8, 6, Ui.INK, false);
            TerminalSync s = ClientData.last;
            boolean ok = s != null && s.containerId() == menu.containerId;
            String st;
            int col;
            if (!ok) { st = "Connecting..."; col = Ui.INK; }
            else if (!s.online()) { st = "Offline: controller has no power"; col = Ui.BAD; }
            else if (onlyFluids) { st = s.room() < 0 ? "No fluid cell" : "Room for " + Ui.fmt(s.room() / 1000) + " more buckets"; col = s.room() < 1000 ? Ui.BAD : Ui.BLUE; }
            else { st = Ui.fmt(s.used()) + " / " + Ui.fmt(s.total()) + " bytes - " + s.types() + " types"; col = Ui.INK; }
            g.text(font, font.plainSubstrByWidth(st, LW - 14), 8, GY + ROWS * 18 + 5, col, false);
            g.text(font, playerInventoryTitle, 8, TerminalMenu.PY - 11, Ui.INK, false);
            int x = RP + 6;
            g.text(font, "Crafting", x, 6, Ui.INK, false);
            g.text(font, "Autocraft", x, 116, Ui.INK, false);
            g.text(font, "Amount", x, 127, Ui.DIM, false);
            String jobs = ok && !s.status().isEmpty() ? s.status() : "No pattern job";
            g.text(font, font.plainSubstrByWidth(jobs, W - RP - 12), x, 145, ok && !s.status().isEmpty() ? Ui.BLUE : Ui.DIM, false);
            // messages (autocraft, grille) : dans l'interface, plus dans le chat
            if (ok && !s.msg().isEmpty()) {
                List<net.minecraft.util.FormattedCharSequence> ls = font.split(Component.literal(s.msg()), W - RP - 12);
                for (int i = 0; i < Math.min(8, ls.size()); i++) g.text(font, ls.get(i), x, 166 + i * 9, s.msgCol(), false);
            } else {
                List<net.minecraft.util.FormattedCharSequence> ls = font.split(Component.literal(onlyFluids ? "Full bucket: click the list to pour it. Empty bucket: click a liquid. By itself: an import bus facing a liquid." :
                        "Click an item to take it, or to craft with it. " + UraniumKeys.S_GRID.shown() + " + click: its recipe. " + UraniumKeys.S_CRAFT.shown() + " + click an orange item: autocraft. Water, lava...: press Fluids."), W - RP - 12);
                for (int i = 0; i < Math.min(8, ls.size()); i++) g.text(font, ls.get(i), x, 166 + i * 9, Ui.DIM, false);
            }
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractRenderState(g, mx, my, a);
            int idx = indexAt(mx, my);
            if (idx >= 0 && idx < view.size() && menu.getCarried().isEmpty()) {
                Entry e = view.get(idx);
                List<Component> tip = new ArrayList<>();
                if (e.fluid() != null) {
                    tip.add(fluidOf(e.fluid()).getFluidType().getDescription());
                    tip.add(Component.literal(String.format(Locale.ROOT, "%,d mB", e.count())).withStyle(ChatFormatting.GRAY));
                    tip.add(Component.literal("Click with an empty bucket to take 1000 mB").withStyle(ChatFormatting.DARK_GRAY));
                } else {
                    tip.addAll(getTooltipFromContainerItem(e.stack()));
                    tip.add(Component.literal(String.format(Locale.ROOT, "Stored: %,d", e.count())).withStyle(ChatFormatting.GRAY));
                    if (e.count() > 0) tip.add(Component.literal("Left: a stack  Right: half  Shift: to inventory").withStyle(ChatFormatting.DARK_GRAY));
                    if (e.craft()) tip.add(Component.literal((e.count() == 0 ? "Click" : UraniumKeys.S_CRAFT.shown() + " + click") + ": autocraft " + craftAmount()).withStyle(ChatFormatting.GOLD));
                    if (e.recipe() || e.craft()) tip.add(Component.literal((e.count() == 0 && !e.craft() ? "Click" : UraniumKeys.S_GRID.shown() + " + click") + ": put its recipe in the crafting grid").withStyle(ChatFormatting.AQUA));
                }
                g.setTooltipForNextFrame(font, tip, Optional.empty(), e.stack(), mx, my);
            }
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent ev, boolean dbl) {
            if (search.isMouseOver(ev.x(), ev.y())) {
                search.setFocused(true);
                amount.setFocused(false);
                return super.mouseClicked(ev, dbl);
            }
            if (amount.isMouseOver(ev.x(), ev.y())) {
                amount.setFocused(true);
                search.setFocused(false);
                return super.mouseClicked(ev, dbl);
            }
            int idx = indexAt(ev.x(), ev.y());
            if (idx != -2) {
                search.setFocused(false);
                amount.setFocused(false);
                if (idx < view.size()) {
                    Entry e = view.get(idx);
                    boolean empty = menu.getCarried().isEmpty();
                    if (e.fluid() != null) send(TerminalAction.CLICK_FLUID, ItemStack.EMPTY, e.fluid(), ev.button(), false);
                    else if (empty && (e.recipe() || e.craft()) && (UraniumKeys.held(UraniumKeys.S_GRID) || (e.count() == 0 && !e.craft())))
                        send(TerminalAction.FILL_GRID, e.stack(), "", 0, false);
                    else if (empty && e.craft() && (e.count() == 0 || ev.button() == 2 || UraniumKeys.held(UraniumKeys.S_CRAFT)))
                        send(TerminalAction.CRAFT, e.stack(), "", craftAmount(), false);
                    else if (e.count() > 0 || !empty) send(TerminalAction.CLICK_ITEM, e.stack(), "", ev.button(), ev.hasShiftDown());
                } else send(TerminalAction.INSERT, ItemStack.EMPTY, "", ev.button(), false);
                return true;
            }
            return super.mouseClicked(ev, dbl);
        }

        @Override
        public boolean mouseScrolled(double x, double y, double sx, double sy) {
            if (x >= leftPos && x < leftPos + LW && y >= topPos + GY && y < topPos + GY + ROWS * 18) {
                scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(sy)));
                return true;
            }
            return super.mouseScrolled(x, y, sx, sy);
        }

        @Override
        public boolean keyPressed(KeyEvent e) {
            if (amount.isFocused()) {
                if (e.key() == 256 || e.key() == 257) {
                    amount.setFocused(false);
                    return true;
                }
                amount.keyPressed(e);
                return true;
            }
            if (search.isFocused()) {
                if (e.key() == 256 || e.key() == 257) {
                    search.setFocused(false);
                    return true;
                }
                search.keyPressed(e);
                return true;
            }
            return super.keyPressed(e);
        }

        @Override
        public boolean charTyped(CharacterEvent e) {
            if (amount.isFocused()) return amount.charTyped(e);
            if (search.isFocused()) return search.charTyped(e);
            return super.charTyped(e);
        }
    }

    // Bouton dont la largeur suit son texte (2026-12-17 : certains boutons coupaient leur texte).

    public static final class BusScreen extends AbstractContainerScreen<BusMenu> {
        Button modeBtn;

        public BusScreen(BusMenu m, Inventory inv, Component t) { super(m, inv, t, 176, 166); }

        void press(int id) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id); }

        @Override
        protected void init() {
            super.init();
            int w = Ui.bw(font, "Blacklist", 56);
            modeBtn = addRenderableWidget(Button.builder(Component.literal("Whitelist"), b -> press(0)).bounds(leftPos + 8, topPos + 58, w, 14)
                    .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Whitelist: only the filter items. Blacklist: everything except them."))).build(UraniumReactorClient.Steel::new));
            int cw = Ui.bw(font, "Clear", 36);
            addRenderableWidget(Button.builder(Component.literal("Clear"), b -> press(3)).bounds(leftPos + 10 + w, topPos + 58, cw, 14)
                    .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Empty the filter"))).build(UraniumReactorClient.Steel::new));
            addRenderableWidget(Button.builder(Component.literal("-"), b -> press(1)).bounds(leftPos + 116, topPos + 58, 14, 14)
                    .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Lower priority"))).build(UraniumReactorClient.Steel::new));
            addRenderableWidget(Button.builder(Component.literal("+"), b -> press(2)).bounds(leftPos + 154, topPos + 58, 14, 14)
                    .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Higher priority (filled / used first)"))).build(UraniumReactorClient.Steel::new));
        }

        @Override
        public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
            boolean white = menu.white.get() == 1;
            if (modeBtn != null) modeBtn.setMessage(Component.literal(white ? "Whitelist" : "Blacklist"));
            super.extractBackground(g, mx, my, a);
            Ui.panel(g, leftPos, topPos, imageWidth, imageHeight);
            for (int i = 0; i < 9; i++) Ui.slot(g, leftPos + 8 + i * 18, topPos + 36);
            Ui.playerSlots(g, leftPos, topPos + 84);
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {
            g.text(font, font.plainSubstrByWidth(title.getString(), 160), 8, 6, Ui.INK, false);
            String what = menu.mode.get() == EXPORT ? "Export: item, or bucket = liquid" : menu.mode.get() == IMPORT ? "Filter (empty = all, liquids too)" : "Filter (empty = all items)";
            g.text(font, font.plainSubstrByWidth(what, 160), 8, 24, Ui.DIM, false);
            String p = "P " + menu.prio.get();
            g.text(font, p, 142 - font.width(p) / 2, 61, Ui.INK, false);
        }
    }

    public static final class WorkbenchScreen extends AbstractContainerScreen<WorkbenchMenu> {
        public WorkbenchScreen(WorkbenchMenu m, Inventory inv, Component t) { super(m, inv, t, 176, 166); }

        void press(int id) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id); }

        @Override
        protected void init() {
            super.init();
            String[] labels = { "Clear", "From cell", "Equal", "Void" };
            String[] tips = { "Empty the partition",
                    "Copy the item types already in the cell into the partition",
                    "Equal distribution card: same space for every type. Uses a card from your inventory.",
                    "Overflow card: destroys extra items of the partition when the cell is full. Uses a card from your inventory." };
            int total = 0;
            int[] w = new int[4];
            for (int i = 0; i < 4; i++) { w[i] = Ui.bw(font, labels[i], 24); total += w[i]; }
            int gap = Math.max(1, (160 - total) / 3), x = leftPos + 8;
            for (int i = 0; i < 4; i++) {
                final int id = i;
                addRenderableWidget(Button.builder(Component.literal(labels[i]), b -> press(id)).bounds(x, topPos + 58, w[i], 14)
                        .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(tips[i]))).build(UraniumReactorClient.Steel::new));
                x += w[i] + gap;
            }
        }

        @Override
        public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractBackground(g, mx, my, a);
            Ui.panel(g, leftPos, topPos, imageWidth, imageHeight);
            Ui.slot(g, leftPos + 8, topPos + 20);
            for (int i = 0; i < 18; i++) {
                int x = leftPos + 44 + (i % 9) * 14, y = topPos + 20 + (i / 9) * 18;
                Ui.ghost(g, x, y, 14);
            }
            Ui.playerSlots(g, leftPos, topPos + 84);
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {
            g.text(font, font.plainSubstrByWidth(title.getString(), 160), 8, 6, Ui.INK, false);
            int f = menu.flags.get();
            String cards = (f & 4) == 0 ? "Put a cell on the left" : "Cards: " + ((f & 1) != 0 ? "Equal " : "") + ((f & 2) != 0 ? "Void" : "") + ((f & 3) == 0 ? "none" : "");
            g.text(font, font.plainSubstrByWidth(cards, 160), 8, 74, Ui.INK, false);
        }
    }

    public static final class IoPortScreen extends AbstractContainerScreen<IoPortMenu> {
        public IoPortScreen(IoPortMenu m, Inventory inv, Component t) { super(m, inv, t, 176, 166); }

        @Override
        protected void init() {
            super.init();
            int w = Ui.bw(font, "Mode", 36);
            addRenderableWidget(Button.builder(Component.literal("Mode"), b -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0))
                    .bounds(leftPos + 88 - w / 2, topPos + 58, w, 14)
                    .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Switch between emptying and filling the cell"))).build(UraniumReactorClient.Steel::new));
        }

        @Override
        public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractBackground(g, mx, my, a);
            Ui.panel(g, leftPos, topPos, imageWidth, imageHeight);
            Ui.slot(g, leftPos + 52, topPos + 35);
            Ui.slot(g, leftPos + 108, topPos + 35);
            g.fill(leftPos + 74, topPos + 42, leftPos + 102, topPos + 45, Ui.STEEL);
            Ui.playerSlots(g, leftPos, topPos + 84);
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {
            g.text(font, font.plainSubstrByWidth(title.getString(), 160), 8, 6, Ui.INK, false);
            String m = menu.mode.get() == 0 ? "Empty: cell -> network" : "Fill: network -> cell";
            g.text(font, m, 88 - font.width(m) / 2, 20, Ui.INK, false);
        }
    }

    // Encodeur (2026-12-17) : grille a gauche, apercu au milieu, colonne de boutons, motif vierge en haut a droite
    // et motif encode en bas a droite. Plus de bouton de 18 px.
    public static final class EncoderScreen extends AbstractContainerScreen<EncoderMenu> {
        public EncoderScreen(EncoderMenu m, Inventory inv, Component t) { super(m, inv, t, 176, 166); }

        void press(int id) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id); }

        @Override
        protected void init() {
            super.init();
            int x = leftPos + 104, w = 44;
            addRenderableWidget(Button.builder(Component.literal("Encode"), b -> press(0)).bounds(x, topPos + 17, w, 14)
                    .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Write the recipe of the grid on the blank pattern (top right) into the bottom right slot"))).build(UraniumReactorClient.Steel::new));
            addRenderableWidget(Button.builder(Component.literal("Load"), b -> press(2)).bounds(x, topPos + 35, w, 14)
                    .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Copy the recipe of an encoded pattern put in the top right slot into the grid"))).build(UraniumReactorClient.Steel::new));
            addRenderableWidget(Button.builder(Component.literal("Clear"), b -> press(1)).bounds(x, topPos + 53, w, 14)
                    .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Empty the grid"))).build(UraniumReactorClient.Steel::new));
        }

        @Override
        public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractBackground(g, mx, my, a);
            Ui.panel(g, leftPos, topPos, imageWidth, imageHeight);
            for (int i = 0; i < 9; i++) {
                int x = leftPos + 8 + (i % 3) * 18, y = topPos + 17 + (i / 3) * 18;
                Ui.ghost(g, x, y, 16);
            }
            int ax = leftPos + 65, ay = topPos + 43;
            g.fill(ax, ay - 1, ax + 8, ay + 2, Ui.STEEL);
            for (int i = 0; i < 4; i++) g.fill(ax + 8 + i, ay - 4 + i, ax + 9 + i, ay + 5 - i, Ui.STEEL);
            Ui.slot(g, leftPos + 82, topPos + 35);
            Ui.slot(g, leftPos + 152, topPos + 17);
            Ui.slot(g, leftPos + 152, topPos + 53);
            g.fill(leftPos + 159, topPos + 36, leftPos + 161, topPos + 51, Ui.STEEL);
            Ui.playerSlots(g, leftPos, topPos + 84);
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {
            g.text(font, font.plainSubstrByWidth(title.getString(), 160), 8, 6, Ui.INK, false);
            g.text(font, playerInventoryTitle, 8, 73, Ui.INK, false);
        }

        @Override
        public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractRenderState(g, mx, my, a);
            if (!menu.getCarried().isEmpty()) return;
            String t = null;
            if (in(mx, my, 152, 17) && menu.slots.get(10).getItem().isEmpty()) t = "Blank pattern (or an encoded one to rewrite / load)";
            else if (in(mx, my, 152, 53) && menu.slots.get(11).getItem().isEmpty()) t = "Encoded pattern comes out here";
            else if (in(mx, my, 82, 35) && menu.slots.get(9).getItem().isEmpty()) t = "Result of the grid (needs a valid crafting recipe)";
            else if (mx >= leftPos + 8 && mx < leftPos + 62 && my >= topPos + 17 && my < topPos + 71
                    && menu.slots.get((mx - leftPos - 8) / 18 + (my - topPos - 17) / 18 * 3).getItem().isEmpty())
                t = "Click with an item to place a ghost copy, click empty-handed to remove it";
            if (t != null) g.setTooltipForNextFrame(font, Component.literal(t), mx, my);
        }

        boolean in(int mx, int my, int x, int y) { return mx >= leftPos + x && mx < leftPos + x + 16 && my >= topPos + y && my < topPos + y + 16; }
    }

    public static final class AssemblerScreen extends AbstractContainerScreen<AssemblerMenu> {
        public AssemblerScreen(AssemblerMenu m, Inventory inv, Component t) { super(m, inv, t, 176, 166); }

        @Override
        public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractBackground(g, mx, my, a);
            Ui.panel(g, leftPos, topPos, imageWidth, imageHeight);
            for (int i = 0; i < 9; i++) Ui.slot(g, leftPos + 62 + (i % 3) * 18, topPos + 17 + (i / 3) * 18);
            Ui.playerSlots(g, leftPos, topPos + 84);
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {
            g.text(font, title, 8, 6, Ui.INK, false);
            g.text(font, "Encoded patterns", 8, 72, Ui.DIM, false);
        }
    }
}
