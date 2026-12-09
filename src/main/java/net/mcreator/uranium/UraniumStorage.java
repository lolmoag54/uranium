package net.mcreator.uranium;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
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
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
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
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.*;
import java.util.function.Consumer;

/*
 * Systeme de stockage du mod Uranium (ticket UM-5), inspire d'Applied Energistics 2.
 * Code ajoute a la main (pas un element MCreator) : MCreator ne le regenere pas.
 *
 * Garde : stockage / consultation / transfert d'objets, de blocs et de fluides (seaux), priorites,
 * partitionnement des cellules, cartes "equal distribution" et "overflow void", reseau sans fil,
 * IO port, outil de diagnostic. Retire : autocraft, spatial, meteorites et recettes d'AE2.
 *
 * Reseau : graphe des blocs de stockage adjacents (BFS), mis en cache par niveau et invalide uniquement
 * quand un bloc du systeme est pose/casse ou qu'un chunk change ; aucun scan de monde dans les ticks.
 * Energie : le controleur consomme des FE (2 + 1 par lecteur/bus/terminal...) recus des cables du mod.
 */
@EventBusSubscriber(modid = UraniumStorage.MODID)
public final class UraniumStorage {
    public static final String MODID = "uranium";

    static Identifier id(String p) { return Identifier.fromNamespaceAndPath(MODID, p); }

    // ===================================================================== registres
    public static Block CONTROLLER, CABLE, DRIVE, TERMINAL, IMPORT_BUS, EXPORT_BUS, STORAGE_BUS, WORKBENCH, IO_PORT, ACCESS_POINT;
    public static final Map<String, Block> BLOCKS = new LinkedHashMap<>();
    public static final Map<String, Item> ITEMS = new LinkedHashMap<>();
    public static Item CARD_EQUAL, CARD_OVERFLOW, CARD_RANGE, WIRELESS_TERMINAL, NETWORK_TOOL;

    public static BlockEntityType<ControllerBE> CONTROLLER_BE;
    public static BlockEntityType<DriveBE> DRIVE_BE;
    public static BlockEntityType<BusBE> BUS_BE;
    public static BlockEntityType<WorkbenchBE> WORKBENCH_BE;
    public static BlockEntityType<IoPortBE> IO_PORT_BE;
    public static BlockEntityType<AccessPointBE> ACCESS_POINT_BE;

    public static MenuType<TerminalMenu> TERMINAL_MENU;
    public static MenuType<DriveMenu> DRIVE_MENU;
    public static MenuType<BusMenu> BUS_MENU;
    public static MenuType<WorkbenchMenu> WORKBENCH_MENU;
    public static MenuType<IoPortMenu> IO_PORT_MENU;

    public static DataComponentType<CellData> CELL;
    public static DataComponentType<Binding> BINDING;

    static Block.Properties bprops(String name) {
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, id(name)))
                .strength(1.5f, 6f).sound(SoundType.METAL);
    }

    static Item.Properties iprops(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id(name)));
    }

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.DATA_COMPONENT_TYPE, h -> {
            CELL = DataComponentType.<CellData>builder().persistent(CellData.CODEC).networkSynchronized(CellData.STREAM_CODEC).build();
            BINDING = DataComponentType.<Binding>builder().persistent(Binding.CODEC).networkSynchronized(Binding.STREAM_CODEC).build();
            h.register(id("storage_cell_data"), CELL);
            h.register(id("wireless_binding"), BINDING);
        });
        e.register(Registries.BLOCK, h -> {
            CONTROLLER = new ControllerBlock(bprops("storage_controller"));
            CABLE = new CableBlock(bprops("storage_cable").strength(0.6f, 3f).noOcclusion());
            DRIVE = new DriveBlock(bprops("storage_drive"));
            TERMINAL = new TerminalBlock(bprops("storage_terminal").lightLevel(s -> 7));
            IMPORT_BUS = new BusBlock(bprops("import_bus").noOcclusion(), BusBE.IMPORT);
            EXPORT_BUS = new BusBlock(bprops("export_bus").noOcclusion(), BusBE.EXPORT);
            STORAGE_BUS = new BusBlock(bprops("storage_bus").noOcclusion(), BusBE.STORAGE);
            WORKBENCH = new WorkbenchBlock(bprops("cell_workbench"));
            IO_PORT = new IoPortBlock(bprops("io_port"));
            ACCESS_POINT = new AccessPointBlock(bprops("wireless_access_point").noOcclusion().lightLevel(s -> 5));
            BLOCKS.put("storage_controller", CONTROLLER);
            BLOCKS.put("storage_cable", CABLE);
            BLOCKS.put("storage_drive", DRIVE);
            BLOCKS.put("storage_terminal", TERMINAL);
            BLOCKS.put("import_bus", IMPORT_BUS);
            BLOCKS.put("export_bus", EXPORT_BUS);
            BLOCKS.put("storage_bus", STORAGE_BUS);
            BLOCKS.put("cell_workbench", WORKBENCH);
            BLOCKS.put("io_port", IO_PORT);
            BLOCKS.put("wireless_access_point", ACCESS_POINT);
            BLOCKS.forEach((n, b) -> h.register(id(n), b));
        });
        e.register(Registries.ITEM, h -> {
            BLOCKS.forEach((n, b) -> ITEMS.put(n, new BlockItem(b, iprops(n).useBlockDescriptionPrefix())));
            cell(h, "item_cell_1k", 1024, false);
            cell(h, "item_cell_4k", 4096, false);
            cell(h, "item_cell_16k", 16384, false);
            cell(h, "item_cell_64k", 65536, false);
            cell(h, "fluid_cell_1k", 1024, true);
            cell(h, "fluid_cell_4k", 4096, true);
            cell(h, "fluid_cell_16k", 16384, true);
            CARD_EQUAL = new Item(iprops("equal_distribution_card").stacksTo(16));
            CARD_OVERFLOW = new Item(iprops("overflow_card").stacksTo(16));
            CARD_RANGE = new Item(iprops("range_card").stacksTo(16));
            WIRELESS_TERMINAL = new WirelessTerminalItem(iprops("wireless_terminal").stacksTo(1));
            NETWORK_TOOL = new NetworkToolItem(iprops("network_tool").stacksTo(1));
            ITEMS.put("equal_distribution_card", CARD_EQUAL);
            ITEMS.put("overflow_card", CARD_OVERFLOW);
            ITEMS.put("range_card", CARD_RANGE);
            ITEMS.put("wireless_terminal", WIRELESS_TERMINAL);
            ITEMS.put("network_tool", NETWORK_TOOL);
            ITEMS.forEach((n, it) -> h.register(id(n), it));
        });
        e.register(Registries.BLOCK_ENTITY_TYPE, h -> {
            CONTROLLER_BE = new BlockEntityType<>(ControllerBE::new, Set.of(CONTROLLER));
            DRIVE_BE = new BlockEntityType<>(DriveBE::new, Set.of(DRIVE));
            BUS_BE = new BlockEntityType<>(BusBE::new, Set.of(IMPORT_BUS, EXPORT_BUS, STORAGE_BUS));
            WORKBENCH_BE = new BlockEntityType<>(WorkbenchBE::new, Set.of(WORKBENCH));
            IO_PORT_BE = new BlockEntityType<>(IoPortBE::new, Set.of(IO_PORT));
            ACCESS_POINT_BE = new BlockEntityType<>(AccessPointBE::new, Set.of(ACCESS_POINT));
            h.register(id("storage_controller"), CONTROLLER_BE);
            h.register(id("storage_drive"), DRIVE_BE);
            h.register(id("storage_bus"), BUS_BE);
            h.register(id("cell_workbench"), WORKBENCH_BE);
            h.register(id("io_port"), IO_PORT_BE);
            h.register(id("wireless_access_point"), ACCESS_POINT_BE);
        });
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
        e.register(Registries.CREATIVE_MODE_TAB, h -> h.register(id("storage_tab"), CreativeModeTab.builder()
                .title(Component.translatable("item_group.uranium.storage_tab"))
                .icon(() -> new ItemStack(TERMINAL))
                .displayItems((params, out) -> ITEMS.values().forEach(out::accept))
                .build()));
    }

    private static void cell(net.neoforged.neoforge.registries.RegisterEvent.RegisterHelper<Item> h, String name, long bytes, boolean fluid) {
        ITEMS.put(name, new CellItem(iprops(name).stacksTo(1), bytes, fluid));
    }

    @SubscribeEvent
    public static void capabilities(RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(Capabilities.Energy.BLOCK, CONTROLLER_BE, (be, side) -> be.energy);
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("storage1");
        r.playToClient(TerminalSync.TYPE, TerminalSync.CODEC, (p, ctx) -> ctx.enqueueWork(() -> ClientData.accept(p)));
        r.playToServer(TerminalAction.TYPE, TerminalAction.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp && sp.containerMenu instanceof TerminalMenu tm) tm.handle(sp, p);
        }));
    }

    @SubscribeEvent
    public static void chunkLoad(ChunkEvent.Load e) {
        if (e.getLevel() instanceof Level l && !l.isClientSide()) Networks.invalidate(l);
    }

    @SubscribeEvent
    public static void chunkUnload(ChunkEvent.Unload e) {
        if (e.getLevel() instanceof Level l && !l.isClientSide()) Networks.invalidate(l);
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

    // Protection contre la surcharge NBT : pas de conteneurs pleins (shulkers, bundles) ni de cellules non vides.
    static boolean storable(ItemStack s) {
        if (s.isEmpty()) return false;
        ItemContainerContents cc = s.get(DataComponents.CONTAINER);
        if (cc != null && !cc.equals(ItemContainerContents.EMPTY)) return false;
        BundleContents bc = s.get(DataComponents.BUNDLE_CONTENTS);
        if (bc != null && !bc.isEmpty()) return false;
        if (s.getItem() instanceof CellItem) {
            CellData d = s.get(CELL);
            if (d != null && (!d.items().isEmpty() || !d.fluids().isEmpty())) return false;
        }
        return true;
    }

    // ===================================================================== cellules
    public static final class CellItem extends Item {
        final long bytes;
        final boolean fluid;

        CellItem(Item.Properties p, long bytes, boolean fluid) {
            super(p);
            this.bytes = bytes;
            this.fluid = fluid;
        }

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

        @Override
        public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
            CellData d = data(stack);
            out.accept(Component.literal(usedBytes(d) + " / " + bytes + " bytes used").withStyle(ChatFormatting.GRAY));
            out.accept(Component.literal(types(d) + " / " + maxTypes() + " types").withStyle(ChatFormatting.GRAY));
            if (!d.partition().isEmpty()) out.accept(Component.literal("Partitioned: " + d.partition().size() + " filter(s)").withStyle(ChatFormatting.AQUA));
            if (d.equal()) out.accept(Component.literal("Equal distribution card").withStyle(ChatFormatting.YELLOW));
            if (d.overflow()) out.accept(Component.literal("Overflow void card").withStyle(ChatFormatting.RED));
        }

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

    record CellStore(DriveBE drive, int slot) implements Store {
        ItemStack cell() { return drive.getItem(slot); }
        CellItem ci() { return (CellItem) cell().getItem(); }
        public int priority() { return drive.priority; }

        public boolean has(Key k) {
            for (StoredItem it : CellItem.data(cell()).items()) if (k.matches(it.item())) return true;
            return false;
        }

        public long insert(Key k, long a, boolean sim) { long r = ci().insert(cell(), k, a, sim); if (!sim && r > 0) drive.setChanged(); return r; }
        public long extract(Key k, long a, boolean sim) { long r = ci().extract(cell(), k, a, sim); if (!sim && r > 0) drive.setChanged(); return r; }
        public long insertFluid(String f, long a, boolean sim) { long r = ci().insertFluid(cell(), f, a, sim); if (!sim && r > 0) drive.setChanged(); return r; }
        public long extractFluid(String f, long a, boolean sim) { long r = ci().extractFluid(cell(), f, a, sim); if (!sim && r > 0) drive.setChanged(); return r; }

        public void collect(Map<Key, Long> out) {
            for (StoredItem it : CellItem.data(cell()).items()) out.merge(new Key(it.stack()), it.count(), Long::sum);
        }

        public void collectFluids(Map<String, Long> out) {
            for (StoredFluid f : CellItem.data(cell()).fluids()) out.merge(f.fluid(), f.amount(), Long::sum);
        }

        public long[] bytes() {
            CellData d = CellItem.data(cell());
            return new long[] { ci().usedBytes(d), ci().bytes, ci().types(d) };
        }
    }

    // Inventaire vanilla (coffre, tonneau, four, machine...) vu a travers un storage bus.
    // 'face' = face de l'inventaire cible tournee vers le bus (respecte les cotes des machines : WorldlyContainer).
    record ContainerStore(Container c, BusBE bus, Direction face) implements Store {
        public int priority() { return bus.priority; }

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
    public interface Part {}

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
            return level.isLoaded(c) && level.getBlockEntity(c) instanceof ControllerBE be && level.getGameTime() - be.lastPowered <= 2;
        }

        List<Store> stores() {
            List<Store> out = new ArrayList<>();
            for (BlockPos p : drives) {
                if (!level.isLoaded(p) || !(level.getBlockEntity(p) instanceof DriveBE d)) continue;
                for (int i = 0; i < d.getContainerSize(); i++) if (d.getItem(i).getItem() instanceof CellItem) out.add(new CellStore(d, i));
            }
            for (BlockPos p : buses) {
                if (!level.isLoaded(p) || !(level.getBlockEntity(p) instanceof BusBE b) || b.mode != BusBE.STORAGE) continue;
                Container c = b.target();
                if (c != null) out.add(new ContainerStore(c, b, b.facing().getOpposite()));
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
        // Les evenements de chunk peuvent venir d'un autre thread : on marque seulement le niveau "sale".
        private static final Set<Level> DIRTY = java.util.concurrent.ConcurrentHashMap.newKeySet();
        static final int MAX_SIZE = 4096;

        static void invalidate(Level level) { DIRTY.add(level); }

        static boolean isPart(BlockState s) { return s.getBlock() instanceof Part; }

        public static Network get(Level level, BlockPos start) {
            Map<BlockPos, Network> m = CACHE.computeIfAbsent(level, k -> new HashMap<>());
            if (DIRTY.remove(level)) m.clear(); // l'etat "alimente" vit dans le controleur, il survit a la reconstruction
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
                Block b = s.getBlock();
                if (!(b instanceof Part)) continue;
                if (b == CONTROLLER) n.controllers.add(p);
                else if (b == DRIVE) n.drives.add(p);
                else if (b instanceof BusBlock) n.buses.add(p);
                else if (b == TERMINAL) n.terminals.add(p);
                else if (b != CABLE) n.others.add(p);
                for (Direction d : Direction.values()) {
                    BlockPos o = p.relative(d);
                    if (n.members.contains(o) || !level.isLoaded(o)) continue;
                    // Un bus ne relie le reseau que par son dos (pas par la face tournee vers l'inventaire cible).
                    if (b instanceof BusBlock && d == s.getValue(BusBlock.FACING)) continue;
                    BlockState os = level.getBlockState(o);
                    if (!isPart(os)) continue;
                    if (os.getBlock() instanceof BusBlock && os.getValue(BusBlock.FACING) == d.getOpposite()) continue;
                    n.members.add(o);
                    q.add(o);
                }
            }
            n.controllers.sort(Comparator.comparingLong(BlockPos::asLong));
            for (BlockPos p : n.members) m.put(p, n);
            return n;
        }
    }

    // ===================================================================== blocs
    static abstract class PartBlock extends Block implements Part {
        PartBlock(Block.Properties p) { super(p); }

        // L'outil reseau doit agir sur le bloc (diagnostic / priorite) au lieu d'ouvrir son interface.
        @Override
        protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            // l'outil reseau et le terminal sans fil (liaison) agissent eux-memes sur le bloc
            if (stack.getItem() == NETWORK_TOOL || stack.getItem() == WIRELESS_TERMINAL) return InteractionResult.PASS;
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }

        // Pas de tag "mineable" (fichier regenere par MCreator) : une pioche casse quand meme vite ces blocs.
        @Override
        protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
            float base = super.getDestroyProgress(state, player, level, pos);
            float tool = player.getMainHandItem().getDestroySpeed(net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
            return tool > 1f ? base * tool : base;
        }

        @Override
        protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
            super.onPlace(state, level, pos, old, moved);
            if (!level.isClientSide() && old.getBlock() != state.getBlock()) Networks.invalidate(level);
        }

        @Override
        protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean moved) {
            super.affectNeighborsAfterRemoval(state, level, pos, moved);
            Networks.invalidate(level);
        }
    }

    static <T extends BlockEntity> BlockEntityTicker<T> ticker(BlockEntityType<T> have, BlockEntityType<?> want, BlockEntityTicker<?> t) {
        @SuppressWarnings("unchecked")
        BlockEntityTicker<T> r = have == want ? (BlockEntityTicker<T>) t : null;
        return r;
    }

    // ---- Controleur
    public static final class ControllerBlock extends PartBlock implements EntityBlock {
        public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

        ControllerBlock(Block.Properties p) {
            super(p);
            registerDefaultState(stateDefinition.any().setValue(ACTIVE, false));
        }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(ACTIVE); }
        @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new ControllerBE(pos, state); }

        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            return level.isClientSide() ? null : ticker(type, CONTROLLER_BE, (BlockEntityTicker<ControllerBE>) (l, p, s, be) -> be.tick());
        }
    }

    public static final class ControllerBE extends BlockEntity {
        final SimpleEnergyHandler energy = new SimpleEnergyHandler(200000, 4096, 4096, 0) {
            @Override
            protected void onEnergyChanged(int previousAmount) { setChanged(); }
        };
        int lastCost;
        long lastPowered = -100;

        public ControllerBE(BlockPos pos, BlockState state) { super(CONTROLLER_BE, pos, state); }

        @Override
        public void onLoad() {
            super.onLoad();
            // Les cables du mod ne poussent l'energie que vers les blocs qui declarent une connexion sur la face.
            for (String s : new String[] { "Up", "Down", "North", "South", "East", "West" }) getPersistentData().putBoolean("cablesFCopper" + s, true);
        }

        void tick() {
            Network n = Networks.get(level, worldPosition);
            boolean primary = !n.controllers.isEmpty() && n.controllers.get(0).equals(worldPosition);
            boolean on;
            if (primary) {
                int cost = n.energyCost();
                lastCost = cost;
                int got;
                try (var tx = Transaction.openRoot()) {
                    got = energy.extract(cost, tx);
                    if (got >= cost) tx.commit();
                }
                on = got >= cost;
                if (on) lastPowered = level.getGameTime();
            } else on = n.online();
            BlockState s = getBlockState();
            if (s.getValue(ControllerBlock.ACTIVE) != on) level.setBlock(worldPosition, s.setValue(ControllerBlock.ACTIVE, on), 3);
        }

        long stored() { return energy.getAmountAsLong(); }

        @Override
        protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            energy.serialize(out.child("energy"));
        }

        @Override
        protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            in.child("energy").ifPresent(energy::deserialize);
        }
    }

    // ---- Cable
    public static final class CableBlock extends PartBlock {
        static final BooleanProperty[] SIDES = { BlockStateProperties.DOWN, BlockStateProperties.UP, BlockStateProperties.NORTH,
                BlockStateProperties.SOUTH, BlockStateProperties.WEST, BlockStateProperties.EAST };
        static final VoxelShape CORE = Block.box(5, 5, 5, 11, 11, 11);
        static final VoxelShape[] ARMS = { Block.box(5, 0, 5, 11, 5, 11), Block.box(5, 11, 5, 11, 16, 11), Block.box(5, 5, 0, 11, 11, 5),
                Block.box(5, 5, 11, 11, 11, 16), Block.box(0, 5, 5, 5, 11, 11), Block.box(11, 5, 5, 16, 11, 11) };
        private final Map<BlockState, VoxelShape> shapes = new HashMap<>();

        CableBlock(Block.Properties p) {
            super(p);
            BlockState s = stateDefinition.any();
            for (BooleanProperty b : SIDES) s = s.setValue(b, false);
            registerDefaultState(s);
        }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(SIDES); }

        static boolean connects(BlockGetter level, BlockPos pos, Direction d) {
            BlockState o = level.getBlockState(pos.relative(d));
            if (!(o.getBlock() instanceof Part)) return false;
            return !(o.getBlock() instanceof BusBlock) || o.getValue(BusBlock.FACING) != d.getOpposite();
        }

        BlockState withConnections(BlockGetter level, BlockPos pos, BlockState s) {
            for (Direction d : Direction.values()) s = s.setValue(SIDES[d.ordinal()], connects(level, pos, d));
            return s;
        }

        @Override
        public BlockState getStateForPlacement(BlockPlaceContext ctx) { return withConnections(ctx.getLevel(), ctx.getClickedPos(), defaultBlockState()); }

        @Override
        protected BlockState updateShape(BlockState s, LevelReader level, ScheduledTickAccess ticks, BlockPos pos, Direction dir, BlockPos npos, BlockState ns, RandomSource r) {
            return s.setValue(SIDES[dir.ordinal()], connects(level, pos, dir));
        }

        @Override
        protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext ctx) {
            return shapes.computeIfAbsent(s, st -> {
                VoxelShape v = CORE;
                for (int i = 0; i < 6; i++) if (st.getValue(SIDES[i])) v = Shapes.or(v, ARMS[i]);
                return v;
            });
        }
    }

    // ---- Lecteur de cellules (10 emplacements)
    public static final class DriveBlock extends PartBlock implements EntityBlock {
        public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

        DriveBlock(Block.Properties p) {
            super(p);
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
        }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
        @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new DriveBE(pos, state); }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof DriveBE be)
                sp.openMenu(new SimpleProvider("Storage Drive", (id, inv) -> new DriveMenu(id, inv, be)), pos);
            return InteractionResult.SUCCESS;
        }
    }

    public static final class DriveBE extends BlockEntity implements Container {
        final NonNullList<ItemStack> items = NonNullList.withSize(10, ItemStack.EMPTY);
        int priority;

        public DriveBE(BlockPos pos, BlockState state) { super(DRIVE_BE, pos, state); }

        @Override public int getContainerSize() { return items.size(); }
        @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
        @Override public ItemStack getItem(int i) { return items.get(i); }
        @Override public ItemStack removeItem(int i, int n) { ItemStack r = ContainerHelper.removeItem(items, i, n); setChanged(); return r; }
        @Override public ItemStack removeItemNoUpdate(int i) { return ContainerHelper.takeItem(items, i); }
        @Override public void setItem(int i, ItemStack s) { items.set(i, s); setChanged(); }
        @Override public boolean stillValid(Player p) { return Container.stillValidBlockEntity(this, p); }
        @Override public void clearContent() { items.clear(); }
        @Override public int getMaxStackSize() { return 1; }
        @Override public boolean canPlaceItem(int i, ItemStack s) { return s.getItem() instanceof CellItem; }

        @Override
        protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            ContainerHelper.saveAllItems(out, items);
            out.putInt("priority", priority);
        }

        @Override
        protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            items.clear();
            ContainerHelper.loadAllItems(in, items);
            priority = in.getIntOr("priority", 0);
        }
    }

    // ---- Terminal
    public static final class TerminalBlock extends PartBlock {
        public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

        TerminalBlock(Block.Properties p) {
            super(p);
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
        }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (player instanceof ServerPlayer sp) TerminalMenu.open(sp, pos, false);
            return InteractionResult.SUCCESS;
        }
    }

    // ---- Bus (import / export / stockage), orientes vers l'inventaire cible
    public static final class BusBlock extends PartBlock implements EntityBlock {
        public static final EnumProperty<Direction> FACING = BlockStateProperties.FACING;
        final int mode;
        private static final VoxelShape[] SHAPES = new VoxelShape[6];

        static {
            for (Direction d : Direction.values()) {
                VoxelShape plate = switch (d) {
                    case DOWN -> Block.box(2, 0, 2, 14, 4, 14);
                    case UP -> Block.box(2, 12, 2, 14, 16, 14);
                    case NORTH -> Block.box(2, 2, 0, 14, 14, 4);
                    case SOUTH -> Block.box(2, 2, 12, 14, 14, 16);
                    case WEST -> Block.box(0, 2, 2, 4, 14, 14);
                    case EAST -> Block.box(12, 2, 2, 16, 14, 14);
                };
                SHAPES[d.ordinal()] = Shapes.or(plate, Block.box(5, 5, 5, 11, 11, 11));
            }
        }

        BusBlock(Block.Properties p, int mode) {
            super(p);
            this.mode = mode;
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
        }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getClickedFace().getOpposite()); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPES[s.getValue(FACING).ordinal()]; }
        @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new BusBE(pos, state); }

        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            return level.isClientSide() || mode == BusBE.STORAGE ? null : ticker(type, BUS_BE, (BlockEntityTicker<BusBE>) (l, p, s, be) -> be.tick());
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof BusBE be)
                sp.openMenu(new SimpleProvider(mode == BusBE.IMPORT ? "Import Bus" : mode == BusBE.EXPORT ? "Export Bus" : "Storage Bus",
                        (id, inv) -> new BusMenu(id, inv, be)), pos);
            return InteractionResult.SUCCESS;
        }
    }

    public static final class BusBE extends BlockEntity {
        static final int IMPORT = 0, EXPORT = 1, STORAGE = 2;
        final SimpleContainer filter = new SimpleContainer(9) {
            @Override public void setChanged() { super.setChanged(); BusBE.this.setChanged(); }
            @Override public int getMaxStackSize() { return 1; }
        };
        boolean whitelist = true;
        int priority;
        int mode;
        int cooldown;

        public BusBE(BlockPos pos, BlockState state) {
            super(BUS_BE, pos, state);
            this.mode = state.getBlock() instanceof BusBlock b ? b.mode : IMPORT;
        }

        Direction facing() { return getBlockState().getValue(BusBlock.FACING); }

        Container target() {
            BlockPos t = worldPosition.relative(facing());
            if (!level.isLoaded(t)) return null;
            BlockState ts = level.getBlockState(t);
            if (ts.getBlock() instanceof Part) return null;
            if (ts.getBlock() instanceof ChestBlock cb) return ChestBlock.getContainer(cb, ts, level, t, true);
            return level.getBlockEntity(t) instanceof Container c ? c : null;
        }

        boolean filterEmpty() {
            for (int i = 0; i < 9; i++) if (!filter.getItem(i).isEmpty()) return false;
            return true;
        }

        boolean accepts(ItemStack s) {
            if (filterEmpty()) return true;
            boolean in = false;
            for (int i = 0; i < 9; i++) if (ItemStack.isSameItemSameComponents(filter.getItem(i), s)) { in = true; break; }
            return whitelist == in;
        }

        void tick() {
            if (++cooldown < 10) return;
            cooldown = 0;
            Network n = Networks.get(level, worldPosition);
            if (!n.online()) return;
            Container c = target();
            if (c == null) return;
            int budget = 16;
            ContainerStore cs = new ContainerStore(c, this, facing().getOpposite());
            if (mode == IMPORT) {
                for (int i : cs.slots()) {
                    if (budget <= 0) break;
                    ItemStack s = c.getItem(i);
                    if (s.isEmpty() || !accepts(s) || !cs.canTake(i, s)) continue;
                    // insertion reelle d'abord (la cle est une copie), puis on retire exactement ce qui a ete accepte
                    long done = n.insert(new Key(s), Math.min(budget, s.getCount()), false);
                    if (done <= 0) continue;
                    s.shrink((int) done);
                    budget -= (int) done;
                    c.setChanged();
                }
            } else if (mode == EXPORT) {
                for (int f = 0; f < 9 && budget > 0; f++) {
                    ItemStack proto = filter.getItem(f);
                    if (proto.isEmpty()) continue;
                    Key k = new Key(proto);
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

        @Override
        protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            NonNullList<ItemStack> l = NonNullList.withSize(9, ItemStack.EMPTY);
            for (int i = 0; i < 9; i++) l.set(i, filter.getItem(i));
            ContainerHelper.saveAllItems(out.child("filter"), l);
            out.putBoolean("whitelist", whitelist);
            out.putInt("priority", priority);
        }

        @Override
        protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            NonNullList<ItemStack> l = NonNullList.withSize(9, ItemStack.EMPTY);
            in.child("filter").ifPresent(c -> ContainerHelper.loadAllItems(c, l));
            for (int i = 0; i < 9; i++) filter.setItem(i, l.get(i));
            whitelist = in.getBooleanOr("whitelist", true);
            priority = in.getIntOr("priority", 0);
        }
    }

    // ---- Etabli de partitionnement
    public static final class WorkbenchBlock extends PartBlock implements EntityBlock {
        WorkbenchBlock(Block.Properties p) { super(p); }
        @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new WorkbenchBE(pos, state); }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof WorkbenchBE be)
                sp.openMenu(new SimpleProvider("Cell Workbench", (id, inv) -> new WorkbenchMenu(id, inv, be)), pos);
            return InteractionResult.SUCCESS;
        }
    }

    public static final class WorkbenchBE extends BlockEntity implements Container {
        final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);

        public WorkbenchBE(BlockPos pos, BlockState state) { super(WORKBENCH_BE, pos, state); }

        @Override public int getContainerSize() { return 1; }
        @Override public boolean isEmpty() { return items.get(0).isEmpty(); }
        @Override public ItemStack getItem(int i) { return items.get(i); }
        @Override public ItemStack removeItem(int i, int n) { ItemStack r = ContainerHelper.removeItem(items, i, n); setChanged(); return r; }
        @Override public ItemStack removeItemNoUpdate(int i) { return ContainerHelper.takeItem(items, i); }
        @Override public void setItem(int i, ItemStack s) { items.set(i, s); setChanged(); }
        @Override public boolean stillValid(Player p) { return Container.stillValidBlockEntity(this, p); }
        @Override public void clearContent() { items.clear(); }
        @Override public int getMaxStackSize() { return 1; }
        @Override public boolean canPlaceItem(int i, ItemStack s) { return s.getItem() instanceof CellItem; }

        @Override protected void saveAdditional(ValueOutput out) { super.saveAdditional(out); ContainerHelper.saveAllItems(out, items); }
        @Override protected void loadAdditional(ValueInput in) { super.loadAdditional(in); items.clear(); ContainerHelper.loadAllItems(in, items); }
    }

    // ---- IO port : vide une cellule dans le reseau (ou la remplit depuis le reseau)
    public static final class IoPortBlock extends PartBlock implements EntityBlock {
        IoPortBlock(Block.Properties p) { super(p); }
        @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new IoPortBE(pos, state); }

        @Override
        public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
            return level.isClientSide() ? null : ticker(type, IO_PORT_BE, (BlockEntityTicker<IoPortBE>) (l, p, s, be) -> be.tick());
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (player instanceof ServerPlayer sp && level.getBlockEntity(pos) instanceof IoPortBE be)
                sp.openMenu(new SimpleProvider("IO Port", (id, inv) -> new IoPortMenu(id, inv, be)), pos);
            return InteractionResult.SUCCESS;
        }
    }

    public static final class IoPortBE extends BlockEntity implements Container {
        final NonNullList<ItemStack> items = NonNullList.withSize(2, ItemStack.EMPTY);
        int mode; // 0 = vider la cellule dans le reseau, 1 = remplir la cellule depuis le reseau
        int cooldown;

        public IoPortBE(BlockPos pos, BlockState state) { super(IO_PORT_BE, pos, state); }

        void tick() {
            if (++cooldown < 5) return;
            cooldown = 0;
            ItemStack cell = items.get(0);
            if (!(cell.getItem() instanceof CellItem ci)) return;
            Network n = Networks.get(level, worldPosition);
            if (!n.online()) return;
            CellData d = CellItem.data(cell);
            long budget = 512;
            boolean done;
            if (mode == 0) {
                if (ci.fluid) {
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
                CellData nd = CellItem.data(cell);
                done = nd.items().isEmpty() && nd.fluids().isEmpty();
            } else {
                long movedTotal = 0;
                Map<Key, Long> all = new HashMap<>();
                if (!ci.fluid) {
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
            setChanged();
            if (done && items.get(1).isEmpty()) {
                items.set(1, cell);
                items.set(0, ItemStack.EMPTY);
            }
        }

        @Override public int getContainerSize() { return 2; }
        @Override public boolean isEmpty() { return items.get(0).isEmpty() && items.get(1).isEmpty(); }
        @Override public ItemStack getItem(int i) { return items.get(i); }
        @Override public ItemStack removeItem(int i, int n) { ItemStack r = ContainerHelper.removeItem(items, i, n); setChanged(); return r; }
        @Override public ItemStack removeItemNoUpdate(int i) { return ContainerHelper.takeItem(items, i); }
        @Override public void setItem(int i, ItemStack s) { items.set(i, s); setChanged(); }
        @Override public boolean stillValid(Player p) { return Container.stillValidBlockEntity(this, p); }
        @Override public void clearContent() { items.clear(); }
        @Override public int getMaxStackSize() { return 1; }
        @Override public boolean canPlaceItem(int i, ItemStack s) { return i == 0 && s.getItem() instanceof CellItem; }

        @Override
        protected void saveAdditional(ValueOutput out) {
            super.saveAdditional(out);
            ContainerHelper.saveAllItems(out, items);
            out.putInt("mode", mode);
        }

        @Override
        protected void loadAdditional(ValueInput in) {
            super.loadAdditional(in);
            items.clear();
            ContainerHelper.loadAllItems(in, items);
            mode = in.getIntOr("mode", 0);
        }
    }

    // ---- Point d'acces sans fil
    public static final class AccessPointBlock extends PartBlock implements EntityBlock {
        static final VoxelShape SHAPE = Shapes.or(Block.box(3, 0, 3, 13, 6, 13), Block.box(6.5, 6, 6.5, 9.5, 15, 9.5));

        AccessPointBlock(Block.Properties p) { super(p); }

        @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new AccessPointBE(pos, state); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }

        @Override
        protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
            if (stack.getItem() == CARD_RANGE && level.getBlockEntity(pos) instanceof AccessPointBE be) {
                if (!level.isClientSide()) {
                    if (be.cards < 4) {
                        be.cards++;
                        stack.consume(1, player);
                        be.setChanged();
                    }
                    player.sendSystemMessage(Component.literal("Wireless range: " + be.range() + " blocks (" + be.cards + "/4 range cards)"));
                }
                return InteractionResult.SUCCESS;
            }
            return super.useItemOn(stack, state, level, pos, player, hand, hit);
        }

        @Override
        protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
            if (!level.isClientSide() && level.getBlockEntity(pos) instanceof AccessPointBE be) {
                if (player.isShiftKeyDown() && be.cards > 0) {
                    player.getInventory().placeItemBackInInventory(new ItemStack(CARD_RANGE, be.cards));
                    be.cards = 0;
                    be.setChanged();
                }
                player.sendSystemMessage(Component.literal("Wireless range: " + be.range() + " blocks. Right-click with a range card to extend it, sneak to take them back."));
            }
            return InteractionResult.SUCCESS;
        }
    }

    public static final class AccessPointBE extends BlockEntity {
        int cards;

        public AccessPointBE(BlockPos pos, BlockState state) { super(ACCESS_POINT_BE, pos, state); }

        int range() { return 32 + 16 * cards; }

        @Override
        public void preRemoveSideEffects(BlockPos pos, BlockState state) {
            if (cards > 0 && level != null) Containers.dropContents(level, pos, NonNullList.of(ItemStack.EMPTY, new ItemStack(CARD_RANGE, cards)));
        }

        @Override protected void saveAdditional(ValueOutput out) { super.saveAdditional(out); out.putInt("cards", cards); }
        @Override protected void loadAdditional(ValueInput in) { super.loadAdditional(in); cards = in.getIntOr("cards", 0); }
    }

    // ===================================================================== objets
    public static final class WirelessTerminalItem extends Item {
        WirelessTerminalItem(Item.Properties p) { super(p); }

        @Override
        public InteractionResult useOn(UseOnContext ctx) {
            Level level = ctx.getLevel();
            if (level.getBlockState(ctx.getClickedPos()).getBlock() == ACCESS_POINT) {
                if (!level.isClientSide()) {
                    ctx.getItemInHand().set(BINDING, new Binding(level.dimension().identifier().toString(), ctx.getClickedPos().asLong()));
                    if (ctx.getPlayer() != null) ctx.getPlayer().sendSystemMessage(Component.literal("Wireless terminal linked to this access point."));
                }
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.PASS;
        }

        @Override
        public InteractionResult use(Level level, Player player, InteractionHand hand) {
            if (player instanceof ServerPlayer sp) {
                Binding b = player.getItemInHand(hand).get(BINDING);
                if (b == null) {
                    sp.sendSystemMessage(Component.literal("Link it first: right-click a wireless access point."));
                    return InteractionResult.FAIL;
                }
                BlockPos ap = BlockPos.of(b.pos());
                String why = TerminalMenu.wirelessProblem(sp, ap, b.dim());
                if (why != null) {
                    sp.sendSystemMessage(Component.literal(why).withStyle(ChatFormatting.RED));
                    return InteractionResult.FAIL;
                }
                TerminalMenu.open(sp, ap, true);
            }
            return InteractionResult.SUCCESS;
        }

        @Override
        public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, TooltipDisplay display, Consumer<Component> out, TooltipFlag flag) {
            Binding b = stack.get(BINDING);
            if (b == null) out.accept(Component.literal("Not linked: right-click a wireless access point").withStyle(ChatFormatting.GRAY));
            else {
                BlockPos p = BlockPos.of(b.pos());
                out.accept(Component.literal("Linked to " + p.getX() + ", " + p.getY() + ", " + p.getZ()).withStyle(ChatFormatting.GRAY));
            }
        }
    }

    public static final class NetworkToolItem extends Item {
        NetworkToolItem(Item.Properties p) { super(p); }

        @Override
        public InteractionResult useOn(UseOnContext ctx) {
            Level level = ctx.getLevel();
            BlockPos pos = ctx.getClickedPos();
            Player pl = ctx.getPlayer();
            if (!(level.getBlockState(pos).getBlock() instanceof Part)) return InteractionResult.PASS;
            if (level.isClientSide() || pl == null) return InteractionResult.SUCCESS;
            BlockEntity be = level.getBlockEntity(pos);
            if (pl.isShiftKeyDown() && (be instanceof DriveBE || be instanceof BusBE)) {
                int p = be instanceof DriveBE d ? d.priority : ((BusBE) be).priority;
                p = (p + 1) % 10;
                if (be instanceof DriveBE d) d.priority = p;
                else ((BusBE) be).priority = p;
                be.setChanged();
                pl.sendSystemMessage(Component.literal("Priority set to " + p + " (higher is filled first)"));
                return InteractionResult.SUCCESS;
            }
            Network n = Networks.get(level, pos);
            long[] t = n.totals();
            long energy = 0;
            for (BlockPos c : n.controllers) if (level.getBlockEntity(c) instanceof ControllerBE cb) energy += cb.stored();
            pl.sendSystemMessage(Component.literal("Storage network").withStyle(ChatFormatting.GOLD));
            pl.sendSystemMessage(Component.literal(" Status: " + (n.controllers.isEmpty() ? "no controller" : n.online() ? "online" : "no power"))
                    .withStyle(n.online() ? ChatFormatting.GREEN : ChatFormatting.RED));
            pl.sendSystemMessage(Component.literal(" Blocks: " + n.members.size() + " | drives: " + n.drives.size() + " | buses: " + n.buses.size() + " | terminals: " + n.terminals.size()));
            pl.sendSystemMessage(Component.literal(" Usage: " + n.energyCost() + " FE/t | stored: " + energy + " FE"));
            pl.sendSystemMessage(Component.literal(" Space: " + t[0] + " / " + t[1] + " bytes | types: " + t[2]));
            if (be instanceof DriveBE d) pl.sendSystemMessage(Component.literal(" This drive: priority " + d.priority + " (sneak-click to change)"));
            if (be instanceof BusBE b) pl.sendSystemMessage(Component.literal(" This bus: priority " + b.priority + " (sneak-click to change)"));
            return InteractionResult.SUCCESS;
        }
    }

    // ===================================================================== menus
    record SimpleProvider(String title, java.util.function.BiFunction<Integer, Inventory, AbstractContainerMenu> f) implements MenuProvider {
        @Override public Component getDisplayName() { return Component.literal(title); }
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
        DriveMenu(int id, Inventory inv, DriveBE be) { this(id, inv, be, be.getBlockPos()); }

        private DriveMenu(int id, Inventory inv, Container c, BlockPos pos) {
            super(DRIVE_MENU, id);
            this.drive = c;
            this.pos = pos;
            for (int i = 0; i < 10; i++) addSlot(new FilterSlot(c, i, 44 + (i % 5) * 18, 20 + (i / 5) * 18, s -> s.getItem() instanceof CellItem) {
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

    public static final class BusMenu extends AbstractContainerMenu {
        final Container filter;
        final BusBE be;
        final DataSlot white = DataSlot.standalone(), prio = DataSlot.standalone(), mode = DataSlot.standalone();

        public BusMenu(int id, Inventory inv, net.minecraft.network.FriendlyByteBuf buf) { this(id, inv, new SimpleContainer(9), null); buf.readBlockPos(); }
        BusMenu(int id, Inventory inv, BusBE be) { this(id, inv, be.filter, be); }

        private BusMenu(int id, Inventory inv, Container f, BusBE be) {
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
            white.set(be.whitelist ? 1 : 0);
            prio.set(be.priority);
            mode.set(be.mode);
        }

        @Override
        public void clicked(int slot, int button, ContainerInput input, Player p) {
            if (slot >= 0 && slot < 9) {
                if (input != ContainerInput.PICKUP) return;
                ItemStack c = getCarried();
                filter.setItem(slot, c.isEmpty() ? ItemStack.EMPTY : c.copyWithCount(1));
                return;
            }
            super.clicked(slot, button, input, p);
        }

        @Override
        public boolean clickMenuButton(Player p, int id) {
            if (be == null) return false;
            if (id == 0) be.whitelist = !be.whitelist;
            else if (id == 1) be.priority = Math.max(-9, be.priority - 1);
            else if (id == 2) be.priority = Math.min(9, be.priority + 1);
            else if (id == 3) for (int i = 0; i < 9; i++) filter.setItem(i, ItemStack.EMPTY);
            be.setChanged();
            sync();
            return true;
        }

        @Override public boolean stillValid(Player p) { return be == null || Container.stillValidBlockEntity(be, p); }

        @Override
        public ItemStack quickMoveStack(Player p, int index) {
            if (index >= 9 && be != null) {
                ItemStack s = slots.get(index).getItem();
                if (!s.isEmpty()) for (int i = 0; i < 9; i++) if (filter.getItem(i).isEmpty()) { filter.setItem(i, s.copyWithCount(1)); break; }
            }
            return ItemStack.EMPTY;
        }
    }

    public static final class WorkbenchMenu extends AbstractContainerMenu {
        final Container cellSlot;
        final SimpleContainer ghosts = new SimpleContainer(18);
        final WorkbenchBE be;
        final DataSlot flags = DataSlot.standalone();
        ItemStack lastCell = ItemStack.EMPTY;

        public WorkbenchMenu(int id, Inventory inv, net.minecraft.network.FriendlyByteBuf buf) { this(id, inv, new SimpleContainer(1), null); buf.readBlockPos(); }
        WorkbenchMenu(int id, Inventory inv, WorkbenchBE be) { this(id, inv, be, be); }

        private WorkbenchMenu(int id, Inventory inv, Container c, WorkbenchBE be) {
            super(WORKBENCH_MENU, id);
            this.cellSlot = c;
            this.be = be;
            addSlot(new FilterSlot(c, 0, 8, 20, s -> s.getItem() instanceof CellItem) {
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
                    List<ItemStackTemplate> part = c.getItem() instanceof CellItem ? CellItem.data(c).partition() : List.of();
                    for (int i = 0; i < 18; i++) ghosts.setItem(i, i < part.size() ? part.get(i).withCount(1).create() : ItemStack.EMPTY);
                }
                CellData d = c.getItem() instanceof CellItem ? CellItem.data(c) : CellData.EMPTY;
                flags.set((d.equal() ? 1 : 0) | (d.overflow() ? 2 : 0) | (c.isEmpty() ? 0 : 4));
            }
            super.broadcastChanges();
        }

        void writePartition() {
            ItemStack c = cell();
            if (!(c.getItem() instanceof CellItem)) return;
            List<ItemStackTemplate> l = new ArrayList<>();
            for (int i = 0; i < 18; i++) if (!ghosts.getItem(i).isEmpty()) l.add(ItemStackTemplate.fromNonEmptyStack(ghosts.getItem(i).copyWithCount(1)));
            c.set(CELL, CellItem.data(c).withPartition(l));
            cellSlot.setChanged();
        }

        @Override
        public void clicked(int slot, int button, ContainerInput input, Player p) {
            if (slot >= 1 && slot <= 18) {
                if (input != ContainerInput.PICKUP || !(cell().getItem() instanceof CellItem)) return;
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
            if (!(c.getItem() instanceof CellItem ci)) return false;
            CellData d = CellItem.data(c);
            switch (id) {
                case 0 -> { for (int i = 0; i < 18; i++) ghosts.setItem(i, ItemStack.EMPTY); writePartition(); }
                case 1 -> {
                    int i = 0;
                    for (int k = 0; k < 18; k++) ghosts.setItem(k, ItemStack.EMPTY);
                    if (!ci.fluid) for (StoredItem it : d.items()) if (i < 18) ghosts.setItem(i++, it.stack().copyWithCount(1));
                    writePartition();
                }
                case 2 -> toggleCard(p, c, CARD_EQUAL, d.equal(), d.withEqual(!d.equal()));
                case 3 -> toggleCard(p, c, CARD_OVERFLOW, d.overflow(), d.withOverflow(!d.overflow()));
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
        final IoPortBE be;
        final DataSlot mode = DataSlot.standalone();

        public IoPortMenu(int id, Inventory inv, net.minecraft.network.FriendlyByteBuf buf) { this(id, inv, new SimpleContainer(2), null); buf.readBlockPos(); }
        IoPortMenu(int id, Inventory inv, IoPortBE be) { this(id, inv, be, be); }

        private IoPortMenu(int id, Inventory inv, Container c, IoPortBE be) {
            super(IO_PORT_MENU, id);
            this.c = c;
            this.be = be;
            addSlot(new FilterSlot(c, 0, 52, 35, s -> s.getItem() instanceof CellItem) {
                @Override public int getMaxStackSize() { return 1; }
            });
            addSlot(new FilterSlot(c, 1, 108, 35, s -> false));
            addPlayerSlots(this, inv, 8, 84, this::addSlot);
            addDataSlot(mode);
        }

        @Override
        public void broadcastChanges() {
            if (be != null) mode.set(be.mode);
            super.broadcastChanges();
        }

        @Override
        public boolean clickMenuButton(Player p, int id) {
            if (be == null || id != 0) return false;
            be.mode = 1 - be.mode;
            be.setChanged();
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

        static void open(ServerPlayer sp, BlockPos pos, boolean wireless) {
            sp.openMenu(new SimpleProvider(wireless ? "Wireless Terminal" : "Storage Terminal", (id, inv) -> new TerminalMenu(id, inv, pos, wireless)), buf -> {
                buf.writeBlockPos(pos);
                buf.writeBoolean(wireless);
            });
        }

        static String wirelessProblem(Player p, BlockPos ap, String dim) {
            Level l = p.level();
            if (!l.dimension().identifier().toString().equals(dim)) return "The access point is in another dimension.";
            if (!l.isLoaded(ap) || !(l.getBlockEntity(ap) instanceof AccessPointBE be)) return "The linked access point is gone or not loaded.";
            if (p.blockPosition().distSqr(ap) > (double) be.range() * be.range()) return "Out of range (" + be.range() + " blocks).";
            if (!Networks.get(l, ap).online()) return "The network has no power.";
            return null;
        }

        Network net(Player p) { return Networks.get(p.level(), pos); }

        @Override
        public boolean stillValid(Player p) {
            Level l = p.level();
            if (!l.isLoaded(pos)) return false;
            if (wireless) return l.getBlockEntity(pos) instanceof AccessPointBE be && p.blockPosition().distSqr(pos) <= (double) be.range() * be.range();
            return l.getBlockState(pos).getBlock() == TERMINAL && p.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64;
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
                if (s.getItem() instanceof CellItem ci) {
                    CellData d = CellItem.data(s);
                    float f = ci.usedBytes(d) / (float) ci.bytes;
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
            String what = menu.mode.get() == BusBE.EXPORT ? "Export: click with an item" : "Filter (empty = all items)";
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
