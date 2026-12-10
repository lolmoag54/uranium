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
 * IO port, outil de diagnostic. Retire : autocraft, spatial, meteorites et recettes d'AE2.
 */
@EventBusSubscriber(modid = UraniumStorage.MODID)
public final class UraniumStorage {
    public static final String MODID = "uranium";

    static Identifier id(String p) { return Identifier.fromNamespaceAndPath(MODID, p); }

    // ===================================================================== noms de registre des elements MCreator
    public static final String CONTROLLER = "storage_controller", CABLE = "storage_cable", DRIVE = "storage_drive",
            TERMINAL = "storage_terminal", IMPORT_BUS = "import_bus", EXPORT_BUS = "export_bus", STORAGE_BUS = "storage_bus",
            WORKBENCH = "cell_workbench", IO_PORT = "io_port", ACCESS_POINT = "wireless_access_point";
    public static final String CARD_EQUAL = "equal_distribution_card", CARD_OVERFLOW = "overflow_card", CARD_RANGE = "range_card",
            WIRELESS_TERMINAL = "wireless_terminal", NETWORK_TOOL = "network_tool";

    // Formes du cable (blocs storage_cable_<forme>) : lettres = bras du modele vu avec facing=north
    // (n nord, s sud, e est, w ouest, u haut, d bas). Ces 13 formes + le cable seul couvrent les 64 cas
    // de voisins grace aux 6 orientations de MCreator.
    static final String[] CABLE_SHAPES = { "s", "ns", "ed", "wu", "ned", "sew", "swu", "sud", "nseu", "nswd", "ewud", "sewud", "nsewud" };

    // Cellules : capacite en octets et type (objets / fluides).
    static final Map<String, CellSpec> CELLS = Map.of(
            "item_cell_1k", new CellSpec(1024, false), "item_cell_4k", new CellSpec(4096, false),
            "item_cell_16k", new CellSpec(16384, false), "item_cell_64k", new CellSpec(65536, false),
            "fluid_cell_1k", new CellSpec(1024, true), "fluid_cell_4k", new CellSpec(4096, true),
            "fluid_cell_16k", new CellSpec(16384, true));

    static final int IMPORT = 0, EXPORT = 1, STORAGE = 2;

    enum Role { CONTROLLER, CABLE, DRIVE, TERMINAL, BUS, WORKBENCH, IO_PORT, ACCESS_POINT }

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
        put(m, DRIVE, Role.DRIVE);
        put(m, TERMINAL, Role.TERMINAL);
        put(m, WORKBENCH, Role.WORKBENCH);
        put(m, IO_PORT, Role.IO_PORT);
        put(m, ACCESS_POINT, Role.ACCESS_POINT);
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
    public static MenuType<DriveMenu> DRIVE_MENU;
    public static MenuType<BusMenu> BUS_MENU;
    public static MenuType<WorkbenchMenu> WORKBENCH_MENU;
    public static MenuType<IoPortMenu> IO_PORT_MENU;

    public static DataComponentType<CellData> CELL;
    public static DataComponentType<Binding> BINDING;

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
        });
        e.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, h -> h.register(id("storage_part"), PART));
        e.register(Registries.MENU, h -> {
            TERMINAL_MENU = IMenuTypeExtension.create(TerminalMenu::new);
            DRIVE_MENU = IMenuTypeExtension.create(DriveMenu::new);
            BUS_MENU = IMenuTypeExtension.create(BusMenu::new);
            WORKBENCH_MENU = IMenuTypeExtension.create(WorkbenchMenu::new);
            IO_PORT_MENU = IMenuTypeExtension.create(IoPortMenu::new);
            h.register(id("storage_terminal"), TERMINAL_MENU);
            h.register(id("storage_drive"), DRIVE_MENU);
            h.register(id("storage_bus"), BUS_MENU);
            h.register(id("cell_workbench"), WORKBENCH_MENU);
            h.register(id("io_port"), IO_PORT_MENU);
        });
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("storage1");
        r.playToClient(TerminalSync.TYPE, TerminalSync.CODEC, (p, ctx) -> ctx.enqueueWork(() -> ClientData.accept(p)));
        r.playToServer(TerminalAction.TYPE, TerminalAction.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp && sp.containerMenu instanceof TerminalMenu tm) tm.handle(sp, p);
        }));
    }

    // ===================================================================== evenements du monde
    record PendingChunk(Level level, ChunkPos pos) {}

    static final Map<Level, Set<BlockPos>> TICKING = new WeakHashMap<>();
    // Les evenements de chunk peuvent venir d'un autre thread : les chunks sont scannes au tick suivant.
    static final Queue<PendingChunk> PENDING = new ConcurrentLinkedQueue<>();

    static boolean ticks(Role r, BlockState s) {
        return r == Role.CONTROLLER || r == Role.IO_PORT || (r == Role.BUS && busMode(s) != STORAGE);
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
    public record CellSpec(long bytes, boolean fluid) {
        int maxTypes() { return fluid ? 5 : 63; }
        long bytesPerType() { return Math.max(1, bytes / 128); }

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

    // Une cellule dans un lecteur (le lecteur est l'inventaire MCreator du bloc storage_drive).
    record CellStore(BlockEntity drive, int slot) implements Store {
        ItemStack cell() { return ((Container) drive).getItem(slot); }
        CellSpec spec() { return cellSpec(cell()); }
        public int priority() { return partOf(drive).priority(); }

        public boolean has(Key k) {
            for (StoredItem it : CellSpec.data(cell()).items()) if (k.matches(it.item())) return true;
            return false;
        }

        public long insert(Key k, long a, boolean sim) { long r = spec().insert(cell(), k, a, sim); if (!sim && r > 0) drive.setChanged(); return r; }
        public long extract(Key k, long a, boolean sim) { long r = spec().extract(cell(), k, a, sim); if (!sim && r > 0) drive.setChanged(); return r; }
        public long insertFluid(String f, long a, boolean sim) { long r = spec().insertFluid(cell(), f, a, sim); if (!sim && r > 0) drive.setChanged(); return r; }
        public long extractFluid(String f, long a, boolean sim) { long r = spec().extractFluid(cell(), f, a, sim); if (!sim && r > 0) drive.setChanged(); return r; }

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
        final List<BlockPos> controllers = new ArrayList<>(), drives = new ArrayList<>(), buses = new ArrayList<>(),
                terminals = new ArrayList<>(), others = new ArrayList<>();
        Network(Level level) { this.level = level; }

        int energyCost() { return 2 + drives.size() * 2 + buses.size() + terminals.size() + others.size(); }

        // En ligne si le controleur principal a pu payer son energie il y a moins de 3 ticks.
        boolean online() {
            if (controllers.isEmpty()) return false;
            BlockPos c = controllers.get(0);
            if (!level.isLoaded(c)) return false;
            BlockEntity be = level.getBlockEntity(c);
            Long t = be == null ? null : LAST_POWERED.get(be);
            return t != null && level.getGameTime() - t <= 2;
        }

        List<Store> stores() {
            List<Store> out = new ArrayList<>();
            for (BlockPos p : drives) {
                if (!level.isLoaded(p) || !(level.getBlockEntity(p) instanceof Container d)) continue;
                BlockEntity be = (BlockEntity) d;
                for (int i = 0; i < d.getContainerSize(); i++) if (isCell(d.getItem(i))) out.add(new CellStore(be, i));
            }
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
            if (!online() || amount <= 0 || !storable(k.proto)) return 0;
            List<Store> st = stores();
            long left = amount;
            for (Store s : st) if (left > 0 && s.has(k)) left -= s.insert(k, left, sim);
            for (Store s : st) if (left > 0 && !s.has(k)) left -= s.insert(k, left, sim);
            return amount - left;
        }

        long extract(Key k, long amount, boolean sim) {
            if (!online() || amount <= 0) return 0;
            List<Store> st = stores();
            Collections.reverse(st); // on vide d'abord ce qui a la priorite la plus basse
            long got = 0;
            for (Store s : st) if (got < amount) got += s.extract(k, amount - got, sim);
            return got;
        }

        long insertFluid(String f, long amount, boolean sim) {
            if (!online()) return 0;
            long left = amount;
            for (Store s : stores()) if (left > 0) left -= s.insertFluid(f, left, sim);
            return amount - left;
        }

        long extractFluid(String f, long amount, boolean sim) {
            if (!online()) return 0;
            long got = 0;
            for (Store s : stores()) if (got < amount) got += s.extractFluid(f, amount - got, sim);
            return got;
        }

        // Insere une pile complete ; renvoie le reste.
        ItemStack insertStack(ItemStack s) {
            if (s.isEmpty()) return ItemStack.EMPTY;
            long done = insert(new Key(s), s.getCount(), false);
            return s.copyWithCount((int) (s.getCount() - done));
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
                    case DRIVE -> n.drives.add(p);
                    case BUS -> n.buses.add(p);
                    case TERMINAL -> n.terminals.add(p);
                    case CABLE -> {}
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
            for (BlockPos p : n.members) m.put(p, n);
            return n;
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
        Container c = bus.targetContainer();
        if (c == null) return;
        int budget = 16;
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
        if (!n.online()) return;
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

    static int range(Container ap) { return 32 + 16 * rangeCards(ap); }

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
                sp.sendSystemMessage(Component.literal("Wireless terminal linked to this access point."));
            }
            return;
        }
        if (r == Role.ACCESS_POINT && is(held, CARD_RANGE)) {
            consume(e);
            if (sp != null && be instanceof Container ap) {
                for (int i = 0; i < ap.getContainerSize(); i++) {
                    if (ap.getItem(i).isEmpty()) {
                        ap.setItem(i, held.copyWithCount(1));
                        held.consume(1, p);
                        be.setChanged();
                        break;
                    }
                }
                sp.sendSystemMessage(Component.literal("Wireless range: " + range(ap) + " blocks (" + rangeCards(ap) + "/" + ap.getContainerSize() + " range cards)"));
            }
            return;
        }
        // accroupi avec un objet en main : on laisse poser le bloc (comme pour un coffre)
        if (p.isSecondaryUseActive() && !held.isEmpty()) return;

        switch (r) {
            case DRIVE -> {
                consume(e);
                if (sp != null && be instanceof Container c) openMenu(sp, pos, st.getBlock().getName(), (id, inv) -> new DriveMenu(id, inv, c, pos));
            }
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
                    sp.sendSystemMessage(Component.literal("Wireless range: " + range(ap) + " blocks. Right-click with a range card to extend it, sneak to take them back."));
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
            sp.sendSystemMessage(Component.literal("Link it first: right-click a wireless access point."));
            return;
        }
        BlockPos ap = BlockPos.of(b.pos());
        String why = TerminalMenu.wirelessProblem(sp, ap, b.dim());
        if (why != null) {
            sp.sendSystemMessage(Component.literal(why).withStyle(ChatFormatting.RED));
            return;
        }
        TerminalMenu.open(sp, ap, true, s.getHoverName());
    }

    static void networkTool(ServerPlayer pl, Level level, BlockPos pos, BlockEntity be) {
        Role r = role(level.getBlockState(pos));
        if (pl.isShiftKeyDown() && be != null && (r == Role.DRIVE || r == Role.BUS)) {
            int p = (partOf(be).priority() + 1) % 10;
            savePart(be, partOf(be).withPriority(p));
            pl.sendSystemMessage(Component.literal("Priority set to " + p + " (higher is filled first)"));
            return;
        }
        Network n = Networks.get(level, pos);
        long[] t = n.totals();
        long energy = 0;
        for (BlockPos c : n.controllers) energy += storedEnergy(level, c);
        pl.sendSystemMessage(Component.literal("Storage network").withStyle(ChatFormatting.GOLD));
        pl.sendSystemMessage(Component.literal(" Status: " + (n.controllers.isEmpty() ? "no controller" : n.online() ? "online" : "no power"))
                .withStyle(n.online() ? ChatFormatting.GREEN : ChatFormatting.RED));
        pl.sendSystemMessage(Component.literal(" Blocks: " + n.members.size() + " | drives: " + n.drives.size() + " | buses: " + n.buses.size() + " | terminals: " + n.terminals.size()));
        pl.sendSystemMessage(Component.literal(" Usage: " + n.energyCost() + " FE/t | stored: " + energy + " FE"));
        pl.sendSystemMessage(Component.literal(" Space: " + t[0] + " / " + t[1] + " bytes | types: " + t[2]));
        if (be != null && r == Role.DRIVE) pl.sendSystemMessage(Component.literal(" This drive: priority " + partOf(be).priority() + " (sneak-click to change)"));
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
                if (!d.partition().isEmpty()) out.add(Component.literal("Partitioned: " + d.partition().size() + " filter(s)").withStyle(ChatFormatting.AQUA));
                if (d.equal()) out.add(Component.literal("Equal distribution card").withStyle(ChatFormatting.YELLOW));
                if (d.overflow()) out.add(Component.literal("Overflow void card").withStyle(ChatFormatting.RED));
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

    public static final class DriveMenu extends AbstractContainerMenu {
        final Container drive;
        final BlockPos pos;

        public DriveMenu(int id, Inventory inv, net.minecraft.network.FriendlyByteBuf buf) { this(id, inv, new SimpleContainer(10), buf.readBlockPos()); }
        DriveMenu(int id, Inventory inv, Container c, BlockPos pos) {
            super(DRIVE_MENU, id);
            this.drive = c;
            this.pos = pos;
            for (int i = 0; i < 10; i++) addSlot(new FilterSlot(c, i, 44 + (i % 5) * 18, 20 + (i / 5) * 18, UraniumStorage::isCell) {
                @Override public int getMaxStackSize() { return 1; }
            });
            addPlayerSlots(this, inv, 8, 84, this::addSlot);
        }

        @Override public boolean stillValid(Player p) { return drive.stillValid(p); }

        @Override
        public ItemStack quickMoveStack(Player p, int index) {
            return quickMove(this, slots, index, 10, (s, fromOwn) -> fromOwn ? moveItemStackTo(s, 10, 46, true) : moveItemStackTo(s, 0, 10, false));
        }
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
            p.sendSystemMessage(Component.literal("You need a " + card.getName(new ItemStack(card)).getString() + " in your inventory.").withStyle(ChatFormatting.RED));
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
    public static final class TerminalMenu extends AbstractContainerMenu {
        static final int ROWS = 6;
        final BlockPos pos;
        final boolean wireless;
        final Player player;
        int syncTimer;
        int lastHash = 1;

        public TerminalMenu(int id, Inventory inv, net.minecraft.network.FriendlyByteBuf buf) { this(id, inv, buf.readBlockPos(), buf.readBoolean()); }

        TerminalMenu(int id, Inventory inv, BlockPos pos, boolean wireless) {
            super(TERMINAL_MENU, id);
            this.pos = pos;
            this.wireless = wireless;
            this.player = inv.player;
            addPlayerSlots(this, inv, 8, 20 + ROWS * 18 + 16, this::addSlot);
        }

        static void open(ServerPlayer sp, BlockPos pos, boolean wireless, Component title) {
            sp.openMenu(new SimpleProvider(title, (id, inv) -> new TerminalMenu(id, inv, pos, wireless)), buf -> {
                buf.writeBlockPos(pos);
                buf.writeBoolean(wireless);
            });
        }

        static String wirelessProblem(Player p, BlockPos ap, String dim) {
            Level l = p.level();
            if (!l.dimension().identifier().toString().equals(dim)) return "The access point is in another dimension.";
            if (!l.isLoaded(ap) || role(l.getBlockState(ap)) != Role.ACCESS_POINT || !(l.getBlockEntity(ap) instanceof Container be))
                return "The linked access point is gone or not loaded.";
            int range = range(be);
            if (p.blockPosition().distSqr(ap) > (double) range * range) return "Out of range (" + range + " blocks).";
            if (!Networks.get(l, ap).online()) return "The network has no power.";
            return null;
        }

        Network net(Player p) { return Networks.get(p.level(), pos); }

        @Override
        public boolean stillValid(Player p) {
            Level l = p.level();
            if (!l.isLoaded(pos)) return false;
            if (wireless) return role(l.getBlockState(pos)) == Role.ACCESS_POINT && l.getBlockEntity(pos) instanceof Container be
                    && p.blockPosition().distSqr(pos) <= (double) range(be) * range(be);
            return role(l.getBlockState(pos)) == Role.TERMINAL && p.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64;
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
            int h = Objects.hash(n.online(), t[0], t[1], t[2]);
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
            PacketDistributor.sendToPlayer(sp, new TerminalSync(containerId, stacks, counts, fl, fa, n.online(), t[0], t[1], t[2]));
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
                case TerminalAction.DEPOSIT -> {
                    Inventory inv = sp.getInventory();
                    for (int i = 9; i < 36; i++) {
                        ItemStack s = inv.getItem(i);
                        if (!s.isEmpty()) inv.setItem(i, n.insertStack(s));
                    }
                }
                default -> {}
            }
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
                }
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
            Slot s = slots.get(index);
            if (!s.hasItem()) return ItemStack.EMPTY;
            Network n = net(p);
            ItemStack rest = n.insertStack(s.getItem());
            s.setByPlayer(rest);
            syncTimer = 10;
            return ItemStack.EMPTY;
        }
    }

    // ===================================================================== paquets
    public record TerminalSync(int containerId, List<ItemStack> stacks, List<Long> counts, List<String> fluids, List<Long> amounts,
                               boolean online, long used, long total, long types) implements CustomPacketPayload {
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
            return new TerminalSync(cid, st, ct, fl, fa, buf.readBoolean(), buf.readVarLong(), buf.readVarLong(), buf.readVarLong());
        });

        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record TerminalAction(int containerId, int action, ItemStack stack, String fluid, int button, boolean shift) implements CustomPacketPayload {
        static final int CLICK_ITEM = 0, INSERT = 1, CLICK_FLUID = 2, DEPOSIT = 3;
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

        static void accept(TerminalSync s) { last = s; }
    }

    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static final class ClientEvents {
        @SubscribeEvent
        public static void screens(RegisterMenuScreensEvent e) {
            e.register(TERMINAL_MENU, TerminalScreen::new);
            e.register(DRIVE_MENU, DriveScreen::new);
            e.register(BUS_MENU, BusScreen::new);
            e.register(WORKBENCH_MENU, WorkbenchScreen::new);
            e.register(IO_PORT_MENU, IoPortScreen::new);
        }
    }

    // Petite boite a outils de dessin facon interface vanilla (panneaux gris biseautes, emplacements).
    static final class Ui {
        static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
            g.fill(x, y, x + w, y + h, 0xFF000000);
            g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFC6C6C6);
            g.fill(x + 1, y + 1, x + w - 2, y + 2, 0xFFFFFFFF);
            g.fill(x + 1, y + 1, x + 2, y + h - 2, 0xFFFFFFFF);
            g.fill(x + 2, y + h - 2, x + w - 1, y + h - 1, 0xFF555555);
            g.fill(x + w - 2, y + 2, x + w - 1, y + h - 1, 0xFF555555);
        }

        static void slot(GuiGraphicsExtractor g, int x, int y) {
            g.fill(x - 1, y - 1, x + 17, y + 17, 0xFF8B8B8B);
            g.fill(x - 1, y - 1, x + 16, y, 0xFF373737);
            g.fill(x - 1, y - 1, x, y + 16, 0xFF373737);
            g.fill(x, y + 16, x + 17, y + 17, 0xFFFFFFFF);
            g.fill(x + 16, y, x + 17, y + 17, 0xFFFFFFFF);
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

    public static final class TerminalScreen extends AbstractContainerScreen<TerminalMenu> {
        static final int COLS = 9, ROWS = TerminalMenu.ROWS, GX = 8, GY = 20;
        EditBox search;
        int scroll;
        int sort; // 0 nom, 1 quantite, 2 mod
        static final String[] SORTS = { "A-Z", "Count", "Mod" };
        record Entry(ItemStack stack, long count, String fluid) {}
        List<Entry> view = new ArrayList<>();
        TerminalSync seen;
        String lastQuery = "";
        int lastSort = -1;

        public TerminalScreen(TerminalMenu m, Inventory inv, Component title) {
            super(m, inv, title, 195, 20 + ROWS * 18 + 16 + 76 + 8);
        }

        @Override
        protected void init() {
            super.init();
            search = new EditBox(font, leftPos + 100, topPos + 5, 72, 11, Component.literal("Search"));
            search.setMaxLength(64);
            search.setBordered(true);
            search.setHint(Component.literal("Search...").withStyle(ChatFormatting.DARK_GRAY));
            search.setTooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Name, @mod or #tag")));
            addRenderableWidget(search);
            addRenderableWidget(Button.builder(Component.literal(SORTS[sort]), b -> {
                sort = (sort + 1) % 3;
                b.setMessage(Component.literal(SORTS[sort]));
            }).bounds(leftPos + 196, topPos + 20, 40, 14).tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Sort: name, count or mod"))).build());
            addRenderableWidget(Button.builder(Component.literal("Dump"), b -> send(TerminalAction.DEPOSIT, ItemStack.EMPTY, "", 0, false))
                    .bounds(leftPos + 196, topPos + 38, 40, 14).tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Put your whole inventory (not the hotbar) into the network"))).build());
        }

        void send(int action, ItemStack s, String f, int button, boolean shift) {
            ClientPacketDistributor.sendToServer(new TerminalAction(menu.containerId, action, s, f, button, shift));
        }

        void rebuild() {
            TerminalSync s = ClientData.last;
            String q = search == null ? "" : search.getValue().trim().toLowerCase(Locale.ROOT);
            if (s == seen && q.equals(lastQuery) && sort == lastSort) return;
            seen = s;
            lastQuery = q;
            lastSort = sort;
            view = new ArrayList<>();
            if (s == null || s.containerId() != menu.containerId) return;
            for (int i = 0; i < s.stacks().size(); i++) {
                ItemStack st = s.stacks().get(i);
                if (match(st, q)) view.add(new Entry(st, s.counts().get(i), null));
            }
            for (int i = 0; i < s.fluids().size(); i++) {
                Fluid f = fluidOf(s.fluids().get(i));
                ItemStack icon = new ItemStack(f.getBucket() == Items.AIR ? Items.BUCKET : f.getBucket());
                if (match(icon, q)) view.add(new Entry(icon, s.amounts().get(i), s.fluids().get(i)));
            }
            Comparator<Entry> c = switch (sort) {
                case 1 -> Comparator.comparingLong(Entry::count).reversed();
                case 2 -> Comparator.comparing(e -> BuiltInRegistries.ITEM.getKey(e.stack().getItem()).toString());
                default -> Comparator.comparing(e -> e.stack().getHoverName().getString());
            };
            view.sort(c);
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
            Ui.panel(g, leftPos, topPos, 178 + 14, imageHeight);
            Ui.panel(g, leftPos + 194, topPos + 16, 44, 40);
            for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS; c++) Ui.slot(g, leftPos + GX + c * 18, topPos + GY + r * 18);
            // barre de defilement
            int bx = leftPos + 174, by = topPos + GY - 1, bh = ROWS * 18;
            g.fill(bx, by, bx + 12, by + bh, 0xFF8B8B8B);
            int ms = maxScroll();
            int ky = ms == 0 ? by : by + Math.round((bh - 15) * (scroll / (float) ms));
            g.fill(bx + 1, ky, bx + 11, ky + 15, ms == 0 ? 0xFFAAAAAA : 0xFFE0E0E0);
            Ui.playerSlots(g, leftPos, topPos + GY + ROWS * 18 + 16);
            for (int i = 0; i < ROWS * COLS; i++) {
                int idx = scroll * COLS + i;
                if (idx >= view.size()) break;
                Entry e = view.get(idx);
                int x = leftPos + GX + (i % COLS) * 18, y = topPos + GY + (i / COLS) * 18;
                g.item(e.stack(), x, y);
                if (e.fluid() != null) {
                    g.fill(x, y, x + 3, y + 3, 0xFF3FA9F5);
                    Ui.smallText(g, font, Ui.fmt(e.count() / 1000) + "B", x + 17, y + 17, 0xFFFFFFFF);
                } else Ui.smallText(g, font, Ui.fmt(e.count()), x + 17, y + 17, 0xFFFFFFFF);
                if (indexAt(mx, my) == idx) g.fill(x, y, x + 16, y + 16, 0x80FFFFFF);
            }
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {
            g.text(font, font.plainSubstrByWidth(title.getString(), 90), 8, 6, 0xFF404040, false);
            TerminalSync s = ClientData.last;
            String st;
            int col;
            if (s == null || s.containerId() != menu.containerId) { st = "Connecting..."; col = 0xFF404040; }
            else if (!s.online()) { st = "Offline: the controller needs power"; col = 0xFFB02020; }
            else { st = Ui.fmt(s.used()) + " / " + Ui.fmt(s.total()) + " bytes  -  " + s.types() + " types"; col = 0xFF404040; }
            g.text(font, st, 8, GY + ROWS * 18 + 4, col, false);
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
                    tip.add(Component.literal("Left: a stack  Right: half  Shift: to inventory").withStyle(ChatFormatting.DARK_GRAY));
                }
                g.setTooltipForNextFrame(font, tip, Optional.empty(), e.stack(), mx, my);
            }
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent ev, boolean dbl) {
            if (search.isMouseOver(ev.x(), ev.y())) {
                search.setFocused(true);
                return super.mouseClicked(ev, dbl);
            }
            int idx = indexAt(ev.x(), ev.y());
            if (idx != -2) {
                search.setFocused(false);
                if (idx < view.size()) {
                    Entry e = view.get(idx);
                    if (e.fluid() != null) send(TerminalAction.CLICK_FLUID, ItemStack.EMPTY, e.fluid(), ev.button(), false);
                    else send(TerminalAction.CLICK_ITEM, e.stack(), "", ev.button(), ev.hasShiftDown());
                } else send(TerminalAction.INSERT, ItemStack.EMPTY, "", ev.button(), false);
                return true;
            }
            return super.mouseClicked(ev, dbl);
        }

        @Override
        public boolean mouseScrolled(double x, double y, double sx, double sy) {
            if (x >= leftPos && x < leftPos + 190 && y >= topPos + GY && y < topPos + GY + ROWS * 18) {
                scroll = Math.max(0, Math.min(maxScroll(), scroll - (int) Math.signum(sy)));
                return true;
            }
            return super.mouseScrolled(x, y, sx, sy);
        }

        @Override
        public boolean keyPressed(KeyEvent e) {
            if (search.isFocused()) {
                if (e.key() == 256) {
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
            if (search.isFocused()) return search.charTyped(e);
            return super.charTyped(e);
        }
    }

    public static final class DriveScreen extends AbstractContainerScreen<DriveMenu> {
        public DriveScreen(DriveMenu m, Inventory inv, Component t) { super(m, inv, t, 176, 166); }

        @Override
        public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractBackground(g, mx, my, a);
            Ui.panel(g, leftPos, topPos, imageWidth, imageHeight);
            for (int i = 0; i < 10; i++) {
                int x = leftPos + 44 + (i % 5) * 18, y = topPos + 20 + (i / 5) * 18;
                Ui.slot(g, x, y);
                ItemStack s = menu.slots.get(i).getItem();
                CellSpec ci = cellSpec(s);
                if (ci != null) {
                    CellData d = CellSpec.data(s);
                    float f = ci.usedBytes(d) / (float) ci.bytes();
                    int col = f > 0.95f ? 0xFFE04040 : f > 0.75f ? 0xFFE0C040 : 0xFF40D060;
                    g.fill(x + 14, y + 1, x + 16, y + 3, col);
                }
            }
            Ui.playerSlots(g, leftPos, topPos + 84);
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {
            g.text(font, title, 8, 6, 0xFF404040, false);
            g.text(font, "Storage cells", 44, 60, 0xFF606060, false);
            g.text(font, playerInventoryTitle, 8, 73, 0xFF404040, false);
        }
    }

    public static final class BusScreen extends AbstractContainerScreen<BusMenu> {
        public BusScreen(BusMenu m, Inventory inv, Component t) { super(m, inv, t, 176, 166); }

        void press(int id) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id); }

        @Override
        protected void init() {
            super.init();
            addRenderableWidget(Button.builder(Component.literal("Mode"), b -> press(0)).bounds(leftPos + 8, topPos + 58, 58, 14).build());
            addRenderableWidget(Button.builder(Component.literal("-"), b -> press(1)).bounds(leftPos + 112, topPos + 58, 14, 14).build());
            addRenderableWidget(Button.builder(Component.literal("+"), b -> press(2)).bounds(leftPos + 154, topPos + 58, 14, 14).build());
            addRenderableWidget(Button.builder(Component.literal("Clear"), b -> press(3)).bounds(leftPos + 68, topPos + 58, 40, 14).build());
        }

        @Override
        public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractBackground(g, mx, my, a);
            Ui.panel(g, leftPos, topPos, imageWidth, imageHeight);
            for (int i = 0; i < 9; i++) Ui.slot(g, leftPos + 8 + i * 18, topPos + 36);
            Ui.playerSlots(g, leftPos, topPos + 84);
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {
            g.text(font, title, 8, 6, 0xFF404040, false);
            boolean white = menu.white.get() == 1;
            String what = menu.mode.get() == EXPORT ? "Export: click with an item" : "Filter (empty = all items)";
            g.text(font, what, 8, 24, 0xFF606060, false);
            g.text(font, white ? "Whitelist" : "Blacklist", 8, 74, white ? 0xFF207020 : 0xFFA02020, false);
            g.text(font, "P " + menu.prio.get(), 129, 61, 0xFF404040, false);
        }
    }

    public static final class WorkbenchScreen extends AbstractContainerScreen<WorkbenchMenu> {
        public WorkbenchScreen(WorkbenchMenu m, Inventory inv, Component t) { super(m, inv, t, 176, 166); }

        void press(int id) { minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id); }

        @Override
        protected void init() {
            super.init();
            addRenderableWidget(Button.builder(Component.literal("Clear"), b -> press(0)).bounds(leftPos + 8, topPos + 58, 38, 14).build());
            addRenderableWidget(Button.builder(Component.literal("From cell"), b -> press(1)).bounds(leftPos + 48, topPos + 58, 54, 14).build());
            addRenderableWidget(Button.builder(Component.literal("Equal"), b -> press(2)).bounds(leftPos + 104, topPos + 58, 32, 14)
                    .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Equal distribution card: same space for every type. Uses a card from your inventory."))).build());
            addRenderableWidget(Button.builder(Component.literal("Void"), b -> press(3)).bounds(leftPos + 138, topPos + 58, 30, 14)
                    .tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Overflow card: destroys extra items of the partition when the cell is full. Uses a card from your inventory."))).build());
        }

        @Override
        public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractBackground(g, mx, my, a);
            Ui.panel(g, leftPos, topPos, imageWidth, imageHeight);
            Ui.slot(g, leftPos + 8, topPos + 20);
            for (int i = 0; i < 18; i++) {
                int x = leftPos + 44 + (i % 9) * 14, y = topPos + 20 + (i / 9) * 18;
                g.fill(x - 1, y - 1, x + 15, y + 17, 0xFF7A7A8F);
                g.fill(x, y, x + 14, y + 16, 0xFF9A9AB0);
            }
            Ui.playerSlots(g, leftPos, topPos + 84);
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {
            g.text(font, title, 8, 6, 0xFF404040, false);
            int f = menu.flags.get();
            String cards = (f & 4) == 0 ? "Put a cell on the left" : "Cards: " + ((f & 1) != 0 ? "Equal " : "") + ((f & 2) != 0 ? "Void" : "") + ((f & 3) == 0 ? "none" : "");
            g.text(font, cards, 8, 74, 0xFF404040, false);
        }
    }

    public static final class IoPortScreen extends AbstractContainerScreen<IoPortMenu> {
        public IoPortScreen(IoPortMenu m, Inventory inv, Component t) { super(m, inv, t, 176, 166); }

        @Override
        protected void init() {
            super.init();
            addRenderableWidget(Button.builder(Component.literal("Mode"), b -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0))
                    .bounds(leftPos + 70, topPos + 58, 36, 14).build());
        }

        @Override
        public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float a) {
            super.extractBackground(g, mx, my, a);
            Ui.panel(g, leftPos, topPos, imageWidth, imageHeight);
            Ui.slot(g, leftPos + 52, topPos + 35);
            Ui.slot(g, leftPos + 108, topPos + 35);
            g.fill(leftPos + 74, topPos + 42, leftPos + 102, topPos + 45, 0xFF555555);
            Ui.playerSlots(g, leftPos, topPos + 84);
        }

        @Override
        protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {
            g.text(font, title, 8, 6, 0xFF404040, false);
            g.text(font, menu.mode.get() == 0 ? "Empty the cell into the network" : "Fill the cell from the network", 8, 20, 0xFF404040, false);
        }
    }
}
