package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.mcreator.uranium.UraniumStorage.CellData;
import net.mcreator.uranium.UraniumStorage.CellSpec;
import net.mcreator.uranium.UraniumStorage.CellStore;
import net.mcreator.uranium.UraniumStorage.Key;
import net.mcreator.uranium.UraniumStorage.Network;
import net.mcreator.uranium.UraniumStorage.Networks;
import net.mcreator.uranium.UraniumStorage.Role;
import net.mcreator.uranium.UraniumStorage.Store;
import net.mcreator.uranium.UraniumStorage.StoredItem;
import net.mcreator.uranium.init.UraniumModBlockEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.mojang.serialization.DynamicOps;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;
import static net.mcreator.uranium.UraniumReactor.is;
import static net.mcreator.uranium.UraniumReactor.path;
import static net.mcreator.uranium.UraniumReactor.sound;
import static net.mcreator.uranium.UraniumStorage.cellSpec;
import static net.mcreator.uranium.UraniumStorage.role;

/**
 * Datacenter (2026-12-30) : la partie « grande salle serveur » du stockage UM-5. Les blocs et les objets sont des elements MCreator
 * (dossier computing/datacenter, fabriques par tools/atelier/datacenter.js) ; UraniumStorage reste le moteur du reseau et appelle cette classe.
 *
 * Regle d'or : une panne met un disque HORS LIGNE, elle n'efface jamais rien. Tout deplacement (reconstruction, archivage) se fait dans le meme tick.
 * Droits, historique et seuils sont ranges avec le monde, a la position du controleur (Book), pas dans un bloc : ils ne partent donc pas chez les clients.
 */
@EventBusSubscriber(modid = "uranium")
public final class UraniumDatacenter {
    private UraniumDatacenter() {}

    static final String RAID = "raid_controller", COMPRESS = "compression_module", SWITCH = "switch_module", UPS = "ups_module", TAPE = "tape_cartridge",
            KEY = "site_link_key", BADGE = "access_badge", KIT = "disk_repair_kit", DOOR = "badge_door", TILE = "perforated_tile", ROOF = "containment_roof", TRAY = "cable_tray";
    /** Combien de modules de chaque sorte servent dans une baie. */
    static final Map<String, Integer> MODULES = Map.of(RAID, 1, COMPRESS, 2, SWITCH, 4, UPS, 3);
    static final CellSpec TAPE_SPEC = new CellSpec(1L << 24, false, 255);
    static final int REACH = 32, OWN = 4000, UPS_FE = 100_000, REBUILD = 30, GENERATOR_RATE = 480, IDLE = 24_000;
    static final int NONE = 0, READ = 1, DEPOSIT = 2, WITHDRAW = 3, ADMIN = 4;
    static final double HOT = 45, BURNING = 58;

    // ================================================================== outils
    static CompoundTag tag(ItemStack s) { return s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag(); }
    static boolean failed(ItemStack s) { return s.has(DataComponents.CUSTOM_DATA) && tag(s).getBooleanOr("dcFail", false); }
    static void mark(ItemStack s, boolean fail) { CustomData.update(DataComponents.CUSTOM_DATA, s, t -> { if (fail) t.putBoolean("dcFail", true); else t.remove("dcFail"); }); }
    static boolean blank(ItemStack s) { CellData d = CellSpec.data(s); return d.items().isEmpty() && d.fluids().isEmpty(); }
    static boolean on(BlockEntity be) { return is(be.getBlockState(), "formed"); }
    static int count(Container c, String id) { int n = 0; for (int i = 0; i < c.getContainerSize(); i++) if (UraniumStorage.is(c.getItem(i), id)) n++; return Math.min(n, MODULES.getOrDefault(id, 99)); }
    static int disks(Container c) { int n = 0; for (int i = 0; i < c.getContainerSize(); i++) if (UraniumStorage.isCell(c.getItem(i))) n++; return n; }

    static @Nullable Container bay(Level l, BlockPos p) { return l.isLoaded(p) && l.getBlockEntity(p) instanceof Container c ? c : null; }

    static int push(Level l, BlockPos p, int fe) { return move(l, p, fe, true); }
    static int pull(Level l, BlockPos p, int fe) { return move(l, p, fe, false); }
    private static int move(Level l, BlockPos p, int fe, boolean in) {
        var h = l.getCapability(Capabilities.Energy.BLOCK, p, null);
        if (h == null || fe <= 0) return 0;
        try (var tx = Transaction.openRoot()) { int q = in ? h.insert(fe, tx) : h.extract(fe, tx); tx.commit(); return q; }
    }
    static int fe(Level l, BlockPos p) { return (int) UraniumStorage.storedEnergy(l, p); }

    @SubscribeEvent
    public static void plugs(RegisterCapabilitiesEvent e) {
        e.registerBlockEntity(Capabilities.Energy.BLOCK, UraniumModBlockEntities.SERVER_CABINET.get(), (be, side) -> be.getEnergyStorage());
        e.registerBlockEntity(Capabilities.Energy.BLOCK, UraniumModBlockEntities.POWER_DISTRIBUTION_UNIT.get(), (be, side) -> be.getEnergyStorage());
        e.registerBlockEntity(Capabilities.Energy.BLOCK, UraniumModBlockEntities.TAPE_LIBRARY.get(), (be, side) -> be.getEnergyStorage());
        e.registerBlockEntity(Capabilities.Energy.BLOCK, UraniumModBlockEntities.DATACENTER_LINK.get(), (be, side) -> be.getEnergyStorage());
        e.registerBlockEntity(Capabilities.Energy.BLOCK, UraniumModBlockEntities.BACKUP_GENERATOR.get(), (be, side) -> be.getEnergyStorage());
    }

    // ================================================================== baies : disques, RAID, compression
    /** Un RAID demande sa carte et au moins trois disques. */
    static boolean raid(Container c) { return count(c, RAID) > 0 && disks(c) >= 3; }
    static double factor(Container c) { return (raid(c) ? 0.75 : 1) * (1 + 0.5 * count(c, COMPRESS)); }
    /** Disques en panne qui contiennent encore quelque chose. */
    static int lost(Container c) { int n = 0; for (int i = 0; i < c.getContainerSize(); i++) { ItemStack s = c.getItem(i); if (UraniumStorage.isCell(s) && failed(s) && !blank(s)) n++; } return n; }

    /** Les disques utilisables de cette baie. Un seul disque perdu reste lisible si la baie est en RAID. */
    static void collect(BlockEntity be, List<Store> out) {
        if (!(be instanceof Container c) || !on(be)) return;
        double k = factor(c);
        boolean saved = raid(c) && lost(c) == 1;
        for (int i = 0; i < c.getContainerSize(); i++) {
            ItemStack s = c.getItem(i);
            CellSpec b = cellSpec(s);
            if (b == null || failed(s) && (!saved || blank(s))) continue;
            out.add(new CellStore(be, i, new CellSpec((long) (b.bytes() * k), b.fluid(), b.maxTypes())));
        }
    }

    /** Consommation d'une baie, en FE par tick. */
    static int cost(Container c) { return 4 + disks(c) * 3 + count(c, RAID) * 4 + count(c, COMPRESS) * 8 + count(c, SWITCH) * 4; }
    static int limit(Container c) { return OWN + count(c, UPS) * UPS_FE; }
    /** Chaleur rendue a la salle, en kW. */
    static double heat(Level l, BlockPos p) { Container c = bay(l, p); return c != null && on((BlockEntity) c) ? cost(c) / 4.0 : 0; }

    /** Une dalle perforee devant le pied de la colonne amene de l'air froid ; sous un toit de confinement, il ne se melange pas a l'air chaud. */
    static double chill(Level l, BlockPos p) {
        if (!tower(l, p)) return 0;
        Direction f = UraniumStorage.facing(l.getBlockState(p));
        BlockPos q = p, front = p.relative(f);
        for (int i = 0; i < 4 && tower(l, q.below()); i++) q = q.below();
        if (!l.isLoaded(front) || !path(l.getBlockState(q.relative(f).below())).equals(TILE)) return 0;
        for (int i = 1; i <= 4; i++) if (path(l.getBlockState(front.above(i))).equals(ROOF)) return 8;
        return 4;
    }

    private static boolean tower(Level l, BlockPos p) { Role r = role(l.getBlockState(p)); return r == Role.CABINET || r == Role.RACK; }

    static int modules(Network n, String id) { int k = 0; for (BlockPos p : n.cabinets) { Container c = bay(n.level, p); if (c != null && on((BlockEntity) c)) k += count(c, id); } return k; }
    static int switches(Network n) { return Math.min(4, modules(n, SWITCH)); }
    /** Objets deplaces par un bus a chaque passage. La fibre d'un chemin de cables pose contre lui compte aussi. */
    static int budget(Network n, BlockPos bus) {
        int b = 16 + 16 * switches(n);
        for (Direction d : Direction.values()) if (n.level.isLoaded(bus.relative(d)) && path(n.level.getBlockState(bus.relative(d))).equals(TRAY)) return b + 16;
        return b;
    }

    // ------------------------------------------------------------------ activite et voyants
    private static final Map<BlockEntity, long[]> BUSY = new WeakHashMap<>();
    static void busy(BlockEntity be, int slot) { if (be.getLevel() != null && slot < 12) BUSY.computeIfAbsent(be, k -> new long[12])[slot] = be.getLevel().getGameTime(); }
    private static boolean recent(BlockEntity be, int slot) { long[] b = BUSY.get(be); return b != null && b[slot] > 0 && be.getLevel().getGameTime() - b[slot] < 12; }

    /** Un caractere par emplacement, lu par UraniumDatacenterClient. */
    static String leds(BlockEntity be) {
        Container c = (Container) be;
        double k = factor(c);
        StringBuilder b = new StringBuilder();
        boolean traffic = false;
        for (int i = 0; i < c.getContainerSize(); i++) traffic |= recent(be, i);
        for (int i = 0; i < c.getContainerSize(); i++) {
            ItemStack s = c.getItem(i);
            CellSpec x = UraniumStorage.is(s, TAPE) ? TAPE_SPEC : cellSpec(s);
            if (x != null) b.append(failed(s) ? 'x' : recent(be, i) ? 'b' : x.usedBytes(CellSpec.data(s)) >= x.bytes() * (x == TAPE_SPEC ? 1 : k) * 0.95 ? 'f' : 'o');
            else b.append(UraniumStorage.is(s, RAID) ? 'r' : UraniumStorage.is(s, COMPRESS) ? 'c' : UraniumStorage.is(s, SWITCH) ? traffic ? 't' : 's' : UraniumStorage.is(s, UPS) ? 'u' : '.');
        }
        return b.toString();
    }

    private static void show(ServerLevel l, BlockPos p, BlockEntity be, String s) {
        if (be.getPersistentData().getStringOr("dcLed", "").equals(s)) return;
        be.getPersistentData().putString("dcLed", s);
        l.sendBlockUpdated(p, be.getBlockState(), be.getBlockState(), 2);
    }

    // ================================================================== ticks, appeles par UraniumStorage.levelTick
    static void tick(ServerLevel l, BlockPos p, Role r, BlockEntity be) {
        long now = l.getGameTime() + Math.floorMod(p.asLong(), 100L);
        if (now % 10 == 0) switch (r) {
            case CABINET -> show(l, p, be, leds(be));
            case PDU -> distribute(l, p);
            case GENERATOR -> generate(l, p, be);
            default -> {}
        }
        if (now % 20 == 0) switch (r) {
            case CABINET -> cabinet(l, p, be, now);
            case TAPES -> { if (power(l, p, 4)) tapes(l, p, be, now); }
            case LINK -> link(l, p, be, power(l, p, 40), now);
            case CONSOLE -> console(l, p, be, now);
            default -> {}
        }
    }

    /** Paie une seconde de courant, et allume ou eteint le bloc. */
    private static boolean power(ServerLevel l, BlockPos p, int perTick) {
        boolean was = is(l.getBlockState(p), "formed"), run = fe(l, p) >= perTick * 20 + (was ? 0 : 1000); // marge au demarrage : pas de clignotement
        if (run) pull(l, p, perTick * 20);
        if (run != was) {
            UraniumReactor.set(l, p, "formed", run);
            sound(l, p, run ? "minecraft:block.beacon.activate" : "minecraft:block.beacon.deactivate", SoundSource.BLOCKS, 0.35f, 1.7f);
        }
        return run;
    }

    private static void cabinet(ServerLevel l, BlockPos p, BlockEntity be, long now) {
        Container c = (Container) be;
        Network n = Networks.get(l, p);
        boolean was = on(be), run = power(l, p, cost(c));
        if (was && !run) { // coupure franche : un disque sur vingt n'aime pas
            for (int i = 0; i < c.getContainerSize(); i++) if (UraniumStorage.isCell(c.getItem(i)) && l.getRandom().nextInt(20) == 0) fail(l, p, be, i, "power cut");
            tell(n, p, "Server cabinet at " + p.toShortString() + " lost its power.", ChatFormatting.RED);
        }
        pull(l, p, fe(l, p) - limit(c)); // un onduleur retire emporte sa charge
        if (!run) return;
        if (count(c, UPS) > 0 && !n.controllers.isEmpty() && l.isLoaded(n.controllers.get(0))) {
            BlockPos k = n.controllers.get(0);
            int q = Math.min(4000 - fe(l, k), fe(l, p) - OWN);
            if (q > 0) { int got = pull(l, p, q), put = push(l, k, got); if (put < got) push(l, p, got - put); }
        }
        double t = UraniumClimate.bayTemp(l, p);
        boolean wear = UraniumClimate.site(l).randomFaults; // meme reglage que les pannes de la climatisation
        double risk = t >= BURNING ? 1 / 200.0 : t >= HOT ? 1 / 2000.0 : wear ? 1 / 400_000.0 : 0;
        if (risk > 0) for (int i = 0; i < c.getContainerSize(); i++) if (UraniumStorage.isCell(c.getItem(i)) && l.getRandom().nextDouble() < risk) fail(l, p, be, i, t >= HOT ? "overheating" : "wear");
        rebuild(l, p, be, n);
        if (now % 80 / 20 == 0) sound(l, p, "turbine_hum", SoundSource.BLOCKS, 0.08f + 0.22f * Math.min(1, cost(c) / 52f), 1.5f);
        if (leds(be).indexOf('b') >= 0) sound(l, p, "minecraft:block.comparator.click", SoundSource.BLOCKS, 0.12f, 1.8f + l.getRandom().nextFloat() * 0.2f);
    }

    static void fail(ServerLevel l, BlockPos p, BlockEntity be, int slot, String why) {
        ItemStack s = ((Container) be).getItem(slot);
        if (failed(s)) return;
        mark(s, true);
        be.setChanged();
        sound(l, p, "minecraft:block.note_block.didgeridoo", SoundSource.BLOCKS, 0.8f, 0.5f);
        Container c = (Container) be;
        tell(Networks.get(l, p), p, "Disk " + (slot + 1) + " failed (" + why + ") at " + p.toShortString() + ". " + (raid(c) && lost(c) <= 1 ? "RAID keeps its content online." : "Its content is safe but offline: use a disk repair kit."), ChatFormatting.RED);
    }

    /** Le disque perdu est recopie sur un disque vide de la meme taille : le contenu change de disque en une seule fois, a la fin. */
    static void rebuild(ServerLevel l, BlockPos p, BlockEntity be, @Nullable Network n) {
        Container c = (Container) be;
        CompoundTag d = be.getPersistentData();
        int bad = -1, spare = -1;
        if (raid(c) && lost(c) == 1) {
            for (int i = 0; i < c.getContainerSize(); i++) if (UraniumStorage.isCell(c.getItem(i)) && failed(c.getItem(i)) && !blank(c.getItem(i))) bad = i;
            for (int i = 0; i < c.getContainerSize(); i++) { ItemStack s = c.getItem(i); if (s.is(c.getItem(bad).getItem()) && !failed(s) && CellSpec.data(s).equals(CellData.EMPTY)) spare = i; }
        }
        int done = spare < 0 ? 0 : d.getIntOr("dcBuild", 0) + 1 + (n == null ? 0 : UraniumRack.speed(n, UraniumRack.REBUILD, 12));
        if (done > 0) { busy(be, bad); busy(be, spare); }
        if (done >= REBUILD) {
            ItemStack from = c.getItem(bad);
            c.getItem(spare).set(UraniumStorage.CELL, CellSpec.data(from));
            from.remove(UraniumStorage.CELL);
            done = 0;
            if (n != null) tell(n, p, "RAID rebuilt at " + p.toShortString() + ". Disk " + (bad + 1) + " is empty now and can be repaired.", ChatFormatting.GREEN);
        }
        if (d.getIntOr("dcBuild", 0) != done) { d.putInt("dcBuild", done); be.setChanged(); }
    }

    // ------------------------------------------------------------------ courant
    /** La PDU remplit tout ce qui en a besoin sur son reseau, a 32 blocs au plus. */
    private static void distribute(ServerLevel l, BlockPos p) {
        Network n = Networks.get(l, p);
        List<BlockPos> all = new ArrayList<>(n.cabinets);
        all.addAll(n.tapes);
        all.addAll(n.links);
        all.addAll(n.racks);
        all.addAll(n.controllers);
        for (BlockPos q : all) {
            Container c = p.closerThan(q, REACH) ? bay(l, q) : null;
            if (c == null && !(p.closerThan(q, REACH) && l.isLoaded(q))) continue;
            int cap = c != null && role(l.getBlockState(q)) == Role.CABINET ? limit(c) : 40_000, want = Math.min(cap - fe(l, q), fe(l, p));
            if (want <= 0) continue;
            int got = pull(l, p, want), put = push(l, q, got);
            if (put < got) push(l, p, got - put);
        }
        UraniumReactor.set(l, p, "formed", fe(l, p) > 0);
    }

    static final int PDU_FE = 400_000;

    /** Le groupe part sous un quart de charge et s'arrete a neuf dixiemes. */
    private static void generate(ServerLevel l, BlockPos p, BlockEntity be) {
        Container c = (Container) be;
        CompoundTag d = be.getPersistentData();
        boolean was = on(be);
        BlockPos low = null;
        for (BlockPos q : Networks.get(l, p).pdus) if (l.isLoaded(q) && fe(l, q) < PDU_FE * (was ? 0.9 : 0.25) && (low == null || fe(l, q) < fe(l, low))) low = q;
        int left = d.getIntOr("dcFuel", 0), had = left;
        if (low != null && left < GENERATOR_RATE * 10) {
            ItemStack s = c.getItem(0);
            int f = UraniumPower.fuel(UraniumPower.Kind.OIL, s);
            if (f > 0) {
                boolean bucket = UraniumArmory.matches(s, UraniumOil.CRUDE);
                s.shrink(1);
                if (bucket) c.setItem(0, new ItemStack(Items.BUCKET));
                left += f;
            }
        }
        boolean run = low != null && left > 0;
        if (run) left -= push(l, low, Math.min(left, GENERATOR_RATE * 10));
        if (left != had) { d.putInt("dcFuel", left); be.setChanged(); }
        if (run != was) {
            UraniumReactor.set(l, p, "formed", run);
            sound(l, p, run ? "minecraft:item.flintandsteel.use" : "minecraft:block.fire.extinguish", SoundSource.BLOCKS, 0.6f, 0.7f);
        }
        if (!run) return;
        UraniumVfx.play(l, UraniumVfx.EXHAUST, new net.minecraft.world.phys.Vec3(p.getX() + 0.5, p.getY() + 1.15, p.getZ() + 0.5), new net.minecraft.world.phys.Vec3(0, 1, 0), 1.4, 0x2E3034);
        if (l.getGameTime() % 40 < 10) sound(l, p, "minecraft:entity.minecart.riding", SoundSource.BLOCKS, 0.25f, 0.6f);
    }

    // ================================================================== liaison entre deux sites
    record Spot(ServerLevel level, BlockPos pos) {}

    static @Nullable Spot peer(ServerLevel l, BlockEntity be) {
        CompoundTag t = be.getPersistentData().getCompoundOrEmpty("dcPeer");
        Identifier id = Identifier.tryParse(t.getStringOr("dim", ""));
        ServerLevel w = t.isEmpty() || id == null ? null : l.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, id));
        return w == null ? null : new Spot(w, BlockPos.of(t.getLongOr("pos", 0)));
    }

    /** L'autre bout, seulement si les deux sont allumes et se designent l'un l'autre. */
    static @Nullable Spot joined(ServerLevel l, BlockPos p) {
        if (!l.isLoaded(p) || !(l.getBlockEntity(p) instanceof BlockEntity be) || !on(be)) return null;
        Spot q = peer(l, be);
        if (q == null || !q.level.isLoaded(q.pos) || role(q.level.getBlockState(q.pos)) != Role.LINK || !(q.level.getBlockEntity(q.pos) instanceof BlockEntity o) || !on(o)) return null;
        Spot back = peer(q.level, o);
        return back != null && back.level == l && back.pos.equals(p) ? q : null;
    }

    private static void link(ServerLevel l, BlockPos p, BlockEntity be, boolean run, long now) {
        run &= peer(l, be) != null;
        if (now % 100 == 0 || !run) UraniumCards.keep(l, p, run ? UraniumCards.chunks(p, Networks.get(l, p).members) : Set.of());
        show(l, p, be, joined(l, p) != null ? "1" : "0");
    }

    /** Les disques des autres sites relies. Un seul saut : leurs propres liaisons ne sont pas suivies. */
    static List<Store> remote(Network n) {
        if (n.links.isEmpty() || !(n.level instanceof ServerLevel l)) return List.of();
        Set<Network> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        seen.add(n);
        List<Store> out = new ArrayList<>();
        for (BlockPos p : n.links) {
            Spot q = joined(l, p);
            if (q == null) continue;
            Network o = Networks.get(q.level, q.pos);
            if (seen.add(o) && o.online()) out.addAll(o.local());
        }
        return out;
    }

    // ================================================================== bandes : archives
    /** Dernier passage de chaque objet, en memoire : apres un redemarrage, tout repart comme « vu a l'instant ». */
    private static final Map<ServerLevel, Map<BlockPos, Map<Key, Long>>> SEEN = new WeakHashMap<>();
    private static final Map<ServerLevel, Map<BlockPos, Set<Key>>> RECALL = new WeakHashMap<>();
    private static Map<Key, Long> seen(ServerLevel l, Network n) { return SEEN.computeIfAbsent(l, k -> new HashMap<>()).computeIfAbsent(n.controllers.get(0), k -> new HashMap<>()); }
    static Set<Key> recalls(ServerLevel l, Network n) { return RECALL.computeIfAbsent(l, k -> new HashMap<>()).computeIfAbsent(n.controllers.get(0), k -> new HashSet<>()); }

    static void touch(Network n, Key k) { if (!n.tapes.isEmpty() && !n.controllers.isEmpty() && n.level instanceof ServerLevel l) seen(l, n).put(k, l.getGameTime()); }

    private static void tapes(ServerLevel l, BlockPos p, BlockEntity be, long now) {
        Network n = Networks.get(l, p);
        if (!n.online()) return;
        Container c = (Container) be;
        for (Key k : new ArrayList<>(recalls(l, n))) {
            long moved = recall(n, be, k, 512);
            if (moved > 0) break; // une bande a la fois : c'est lent, et c'est voulu
            if (moved < 0 || archived(n).getOrDefault(k, 0L) <= 0) recalls(l, n).remove(k);
            if (moved < 0) tell(n, p, "Recall of " + k.proto.getHoverName().getString() + " stopped: the disks are full.", ChatFormatting.RED);
        }
        if (now % 100 != 0) return;
        long used = 0, total = 0;
        Map<Key, Long> all = new HashMap<>();
        for (Store s : n.local()) if (s instanceof CellStore d && !d.spec().fluid()) { long[] b = s.bytes(); used += b[0]; total += b[1]; s.collect(all); }
        Map<Key, Long> seen = seen(l, n);
        seen.keySet().retainAll(all.keySet());
        for (Key k : all.keySet()) seen.putIfAbsent(k, l.getGameTime());
        if (total == 0 || used <= total * 0.8) return;
        Set<Key> watched = new HashSet<>();
        for (Tag t : conf(n).getListOrEmpty("rules")) if (t instanceof CompoundTag r) watched.add(new Key(stack(l, r)));
        Key old = null;
        for (Key k : all.keySet()) if (!watched.contains(k) && l.getGameTime() - seen.get(k) >= IDLE && (old == null || seen.get(k) < seen.get(old))) old = k;
        if (old != null) archive(n, be, old, 16_384);
    }

    /** Des disques vers les bandes de cette bibliotheque. */
    static long archive(Network n, BlockEntity lib, Key k, long most) {
        Container c = (Container) lib;
        long moved = 0;
        for (Store s : n.local()) {
            if (!(s instanceof CellStore)) continue;
            for (int i = 0; i < c.getContainerSize() && moved < most; i++) {
                ItemStack t = c.getItem(i);
                if (!UraniumStorage.is(t, TAPE)) continue;
                long q = s.extract(k, TAPE_SPEC.insert(t, k, most - moved, true), true);
                if (q <= 0) continue;
                TAPE_SPEC.insert(t, k, s.extract(k, q, false), false);
                busy(lib, i);
                moved += q;
            }
        }
        if (moved > 0) lib.setChanged();
        return moved;
    }

    /** Des bandes vers les disques. -1 : il y a de quoi, mais plus de place sur les disques. */
    static long recall(Network n, BlockEntity lib, Key k, long most) {
        Container c = (Container) lib;
        for (int i = 0; i < c.getContainerSize(); i++) {
            ItemStack t = c.getItem(i);
            long have = UraniumStorage.is(t, TAPE) ? TAPE_SPEC.extract(t, k, most, true) : 0;
            if (have <= 0) continue;
            long put = n.insert(k, have, false);
            if (put <= 0) return -1;
            TAPE_SPEC.extract(t, k, put, false);
            busy(lib, i);
            lib.setChanged();
            return put;
        }
        return 0;
    }

    static Map<Key, Long> archived(Network n) {
        Map<Key, Long> m = new HashMap<>();
        for (BlockPos p : n.tapes) { Container c = bay(n.level, p); if (c != null) for (int i = 0; i < c.getContainerSize(); i++) if (UraniumStorage.is(c.getItem(i), TAPE)) for (StoredItem s : CellSpec.data(c.getItem(i)).items()) m.merge(new Key(s.stack()), s.count(), Long::sum); }
        return m;
    }

    // ================================================================== droits, historique, seuils : ranges avec le monde
    static final class Book extends SavedData {
        static final SavedDataType<Book> TYPE = new SavedDataType<>(UraniumReactor.id("datacenter"), l -> new Book(new CompoundTag()), l -> CompoundTag.CODEC.xmap(t -> new Book(t.copy()), b -> b.raw.copy()));
        final CompoundTag raw;
        Book(CompoundTag raw) { this.raw = raw; }
    }

    private static Book book(ServerLevel l) { return l.getDataStorage().computeIfAbsent(Book.TYPE); }

    /** Reglages du reseau, en lecture. Avec plusieurs controleurs, celui qui verrouille l'emporte : en ajouter un ne contourne rien. */
    static CompoundTag conf(Network n) {
        CompoundTag first = null;
        if (n.level instanceof ServerLevel l) for (BlockPos p : n.controllers) {
            CompoundTag t = book(l).raw.getCompound(Long.toString(p.asLong())).orElse(null);
            if (t != null && t.getBooleanOr("locked", false)) return t;
            if (first == null) first = t;
        }
        return first == null ? new CompoundTag() : first;
    }

    /** Les memes, a modifier : crees au besoin, et enregistres. */
    static CompoundTag edit(Network n) {
        CompoundTag t = conf(n);
        if (n.level instanceof ServerLevel l && !n.controllers.isEmpty()) {
            if (t.isEmpty()) { t.putBoolean("locked", false); book(l).raw.put(Long.toString(n.controllers.get(0).asLong()), t); }
            book(l).setDirty();
        }
        return t;
    }

    static ListTag list(CompoundTag t, String k) {
        ListTag l = t.getListOrEmpty(k);
        t.put(k, l);
        return l;
    }

    static @Nullable CompoundTag user(CompoundTag conf, String id) {
        for (Tag t : conf.getListOrEmpty("users")) if (t instanceof CompoundTag u && u.getStringOr("id", "").equals(id)) return u;
        return null;
    }

    static int access(Network n, @Nullable Player p) {
        CompoundTag c = conf(n);
        if (!c.getBooleanOr("locked", false)) return ADMIN;
        if (p == null) return NONE;
        if (p.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER)) return ADMIN;
        CompoundTag u = user(c, p.getUUID().toString());
        return u == null ? NONE : u.getIntOr("lv", NONE);
    }

    /** Refuse et le dit. */
    static boolean refused(Player p, Network n, int level) {
        if (access(n, p) >= level) return false;
        if (p instanceof ServerPlayer sp) {
            sp.sendOverlayMessage(Component.literal(level == ADMIN ? "Access denied: only an administrator of this datacenter can do that." : "Access denied: your badge does not allow that.").withStyle(ChatFormatting.RED));
            sound(sp.level(), sp.blockPosition(), "minecraft:block.note_block.bit", SoundSource.PLAYERS, 0.6f, 0.5f);
        }
        return true;
    }

    /** Le joueur au nom de qui le reseau travaille en ce moment (terminal). Vide pour les bus et l'autocraft, qui ne sont pas limites. */
    private static @Nullable ServerPlayer actor;

    static void as(Player p, Runnable r) {
        ServerPlayer was = actor;
        actor = p instanceof ServerPlayer sp ? sp : was;
        try { r.run(); } finally { actor = was; }
    }

    static boolean allowed(Network n, int level) { return actor == null || access(n, actor) >= level; }

    /** Qui a pris ou range quoi. Tenu seulement si le reseau a une console. */
    static void log(Network n, String what, long amount, boolean in) {
        if (actor == null || amount <= 0 || n.consoles.isEmpty()) return;
        ListTag l = list(edit(n), "log");
        String who = actor.getGameProfile().name();
        long now = n.level.getGameTime();
        for (int i = l.size() - 1; i >= Math.max(0, l.size() - 8); i--) if (l.get(i) instanceof CompoundTag t && t.getStringOr("n", "").equals(who) && t.getStringOr("i", "").equals(what) && t.getBooleanOr("in", false) == in && now - t.getLongOr("t", 0) < 1200) {
            t.putLong("q", t.getLongOr("q", 0) + amount);
            t.putLong("t", now);
            return;
        }
        CompoundTag t = new CompoundTag();
        t.putLong("t", now);
        t.putString("n", who);
        t.putString("i", what);
        t.putLong("q", amount);
        t.putBoolean("in", in);
        l.add(t);
        while (l.size() > 100) l.remove(0);
    }

    /** Previent les administrateurs ; sans verrou, ceux qui sont a cote. */
    static void tell(Network n, BlockPos at, String s, ChatFormatting col) {
        if (!(n.level instanceof ServerLevel l)) return;
        boolean locked = conf(n).getBooleanOr("locked", false);
        for (ServerPlayer p : l.getServer().getPlayerList().getPlayers()) {
            CompoundTag u = locked ? user(conf(n), p.getUUID().toString()) : null;
            if (locked ? u != null && u.getIntOr("lv", 0) >= ADMIN : p.level() == l && p.blockPosition().closerThan(at, 48)) p.sendSystemMessage(Component.literal("[Datacenter] " + s).withStyle(col));
        }
    }

    // ------------------------------------------------------------------ seuils de stock
    static DynamicOps<Tag> ops(Level l) { return l.registryAccess().createSerializationContext(NbtOps.INSTANCE); }
    static ItemStack stack(Level l, CompoundTag t) { return t.read("item", ItemStack.CODEC, ops(l)).orElse(ItemStack.EMPTY); }

    static @Nullable CompoundTag rule(Level l, CompoundTag conf, int hash) {
        for (Tag t : conf.getListOrEmpty("rules")) if (t instanceof CompoundTag r && new Key(stack(l, r)).hash == hash) return r;
        return null;
    }

    static void watch(ServerPlayer p, Network n, ItemStack held) {
        CompoundTag c = edit(n), r = rule(n.level, c, new Key(held).hash);
        if (r == null) {
            ListTag l = list(c, "rules");
            if (l.size() >= 32) { p.sendOverlayMessage(Component.literal("32 watched items at most.").withStyle(ChatFormatting.RED)); return; }
            r = new CompoundTag();
            r.store("item", ItemStack.CODEC, ops(n.level), held.copyWithCount(1));
            l.add(r);
        }
        r.putLong("min", r.getLongOr("min", 0) + 64);
        p.sendOverlayMessage(Component.literal("Watching " + held.getHoverName().getString() + ": alert under " + r.getLongOr("min", 0) + ". Open the console to change it.").withStyle(ChatFormatting.GREEN));
    }

    static void rules(ServerLevel l, Network n, BlockPos console) {
        ListTag rules = conf(n).getListOrEmpty("rules");
        if (rules.isEmpty() || !n.online()) return;
        Map<Key, Long> have = n.contents();
        for (Tag t : rules) {
            if (!(t instanceof CompoundTag r)) continue;
            Key k = new Key(stack(l, r));
            String name = k.proto.getHoverName().getString(), why = "";
            long min = r.getLongOr("min", 0), q = have.getOrDefault(k, 0L);
            boolean low = q < min;
            if (low && !r.getBooleanOr("low", false)) tell(n, console, "Low stock: " + name + ", " + q + " of " + min + ".", ChatFormatting.GOLD);
            if (low && r.getBooleanOr("auto", false)) {
                boolean busy = UraniumStorage.Crafting.jobs(l, n.controllers.get(0)).stream().anyMatch(j -> j.label.endsWith("x " + name));
                Component c = busy ? null : UraniumStorage.Crafting.request(new UUID(0, 0), n, k, Math.min(1024, min - q));
                boolean bad = c != null && c.getStyle().getColor() != null && c.getStyle().getColor().getValue() == ChatFormatting.RED.getColor();
                why = bad ? c.getString() : "Crafting...";
            }
            r.putLong("have", q);
            r.putBoolean("low", low);
            r.putString("why", why);
        }
        edit(n);
    }

    // ------------------------------------------------------------------ alertes : « 2 » grave, « 1 » a surveiller
    static List<String> alerts(ServerLevel l, Network n) {
        List<String> out = new ArrayList<>();
        int hot = 0;
        double top = Double.NaN;
        if (n.controllers.isEmpty()) out.add("2No storage controller on this network");
        else if (!n.online()) out.add("2Storage controller stopped: no power, or its room is too hot");
        for (BlockPos p : n.cabinets) {
            Container c = bay(l, p);
            if (c == null) continue;
            String at = " (" + p.toShortString() + ")";
            if (!on((BlockEntity) c)) { out.add("2Cabinet without power" + at); continue; }
            int lost = lost(c);
            if (lost > 0) out.add(raid(c) && lost == 1 ? "1RAID degraded, put an empty disk of the same size" + at : "2" + lost + " failed disk" + (lost > 1 ? "s" : "") + ", content offline" + at);
            double t = UraniumClimate.bayTemp(l, p);
            if (t >= HOT) hot++;
            if (t >= HOT && !(t <= top)) top = t;
        }
        if (hot > 0) out.add((top >= BURNING ? "2" : "1") + hot + " cabinet" + (hot > 1 ? "s" : "") + " too hot, up to " + Math.round(top) + " C: disks may fail");
        for (BlockPos p : n.racks) { UraniumClimate.Rack k = UraniumRack.at(l, p); if (k != null && k.on && (k.hot || !k.powered)) out.add((k.hot ? "2Compute rack shut down, too hot" : "1Compute rack without power") + " (" + p.toShortString() + ")"); }
        for (BlockPos p : n.pdus) if (fe(l, p) < PDU_FE / 4) out.add((fe(l, p) == 0 ? "2PDU without power" : "1PDU low") + " (" + p.toShortString() + ")");
        for (BlockPos p : n.links) if (joined(l, p) == null) out.add("1Site link down (" + p.toShortString() + ")");
        for (BlockPos p : n.generators) { Container c = bay(l, p); if (c != null && UraniumPower.fuel(UraniumPower.Kind.OIL, c.getItem(0)) == 0 && ((BlockEntity) c).getPersistentData().getIntOr("dcFuel", 0) == 0) out.add("1Backup generator without fuel (" + p.toShortString() + ")"); }
        long[] b = n.online() ? n.totals() : new long[3];
        if (b[1] > 0 && b[0] > b[1] * 0.9) out.add("1Disks " + b[0] * 100 / b[1] + "% full");
        for (Tag t : conf(n).getListOrEmpty("rules")) if (t instanceof CompoundTag r && r.getBooleanOr("low", false)) out.add("1Low stock: " + stack(l, r).getHoverName().getString() + ", " + r.getLongOr("have", 0) + " of " + r.getLongOr("min", 0));
        out.sort(Comparator.reverseOrder());
        return out;
    }

    private static void console(ServerLevel l, BlockPos p, BlockEntity be, long now) {
        Network n = Networks.get(l, p);
        UraniumReactor.set(l, p, "formed", n.online());
        if (n.consoles.get(0).equals(p) && now % 100 == 0) rules(l, n, p);
        List<String> a = alerts(l, n);
        boolean grave = !a.isEmpty() && a.get(0).startsWith("2");
        if (grave && now % 40 == 0 && !conf(n).getBooleanOr("mute", false)) sound(l, p, "minecraft:block.note_block.bit", SoundSource.BLOCKS, 0.5f, 0.7f);
        double hot = Double.NaN;
        for (BlockPos q : n.cabinets) { double t = UraniumClimate.bayTemp(l, q); if (!Double.isNaN(t) && !(t <= hot)) hot = t; }
        long[] b = n.online() ? n.totals() : new long[3];
        show(l, p, be, (grave ? "2" : a.isEmpty() ? "0" : "1") + "|" + (n.online() ? "ONLINE" : "OFFLINE") + "|DISKS " + (b[1] == 0 ? 0 : b[0] * 100 / b[1]) + "%|" + (Double.isNaN(hot) ? "" : "HEAT " + Math.round(hot) + " C") + "|" + (a.isEmpty() ? "ALL CLEAR" : a.size() + " ALERT" + (a.size() > 1 ? "S" : "")));
        for (Iterator<Map.Entry<UUID, BlockPos>> it = VIEWERS.entrySet().iterator(); it.hasNext(); ) {
            var e = it.next();
            if (!e.getValue().equals(p)) continue;
            ServerPlayer sp = l.getServer().getPlayerList().getPlayer(e.getKey());
            if (sp == null || sp.level() != l || !near(sp, p)) it.remove();
            else PacketDistributor.sendToPlayer(sp, new View(false, view(l, p, n, sp)));
        }
    }

    // ================================================================== clics
    /** Appele au debut du clic droit d'UraniumStorage. Vrai : l'affaire est reglee. */
    static boolean click(PlayerInteractEvent.RightClickBlock e, Role r, Player p, @Nullable ServerPlayer sp, ItemStack held) {
        BlockPos pos = e.getPos();
        Level l = e.getLevel();
        if (r == Role.CABLE || r == Role.PLATE || r == Role.FIBER) return false;
        boolean placing = p.isSecondaryUseActive() && !held.isEmpty() && !UraniumStorage.is(held, KEY) && !UraniumStorage.is(held, KIT) && !UraniumStorage.is(held, UraniumStorage.NETWORK_TOOL);
        if (placing) return false; // la pose d'un bloc est verifiee par place()
        Network n = sp == null ? null : Networks.get(l, pos);
        int need = r == Role.TERMINAL || r == Role.CONSOLE || r == Role.WORKBENCH || r == Role.ENCODER || r == Role.ACCESS_POINT && UraniumStorage.is(held, UraniumStorage.WIRELESS_TERMINAL) ? READ : ADMIN;
        if (n != null && refused(sp, n, need)) { UraniumStorage.consume(e); return true; }
        BlockEntity be = l.getBlockEntity(pos);
        if (UraniumStorage.is(held, KIT) && r == Role.CABINET) {
            UraniumStorage.consume(e);
            if (sp != null && be instanceof Container c) repair(sp, pos, c, held);
            return true;
        }
        if (UraniumStorage.is(held, UraniumStorage.NETWORK_TOOL)) return false;
        switch (r) {
            case RACK -> {
                if (held.getItem() instanceof net.minecraft.world.item.BlockItem b && UraniumClimate.isPlumbing(b.getBlock().defaultBlockState())) return false; // un cable se pose contre elle
                UraniumStorage.consume(e);
                if (sp != null) UraniumRack.open(sp, pos, q -> false);
            }
            case CABINET, TAPES -> { UraniumStorage.consume(e); if (sp != null && be instanceof Container c) open(sp, pos, c); }
            case PDU -> { UraniumStorage.consume(e); if (sp != null) sp.sendOverlayMessage(Component.literal(String.format(java.util.Locale.ROOT, "PDU: %,d / %,d FE, feeds %d cabinets and %d compute racks. Wire it at 2,400 V.", fe(l, pos), PDU_FE, n.cabinets.stream().filter(q -> q.closerThan(pos, REACH)).count(), n.racks.stream().filter(q -> q.closerThan(pos, REACH)).count()))); }
            case GENERATOR -> { UraniumStorage.consume(e); if (sp != null && be instanceof Container c) refuel(sp, pos, c, held); }
            case LINK -> { UraniumStorage.consume(e); if (sp != null && be != null) pair(sp, pos, be, held); }
            case CONSOLE -> {
                UraniumStorage.consume(e);
                if (sp == null) return true;
                if (n.controllers.isEmpty()) sp.sendOverlayMessage(Component.literal("Connect this console to a storage controller.").withStyle(ChatFormatting.RED));
                else if (held.isEmpty()) { VIEWERS.put(sp.getUUID(), pos.immutable()); PacketDistributor.sendToPlayer(sp, new View(true, view(sp.level(), pos, n, sp))); }
                else if (!refused(sp, n, ADMIN)) { if (UraniumStorage.is(held, BADGE)) scan(sp, pos, n, held); else watch(sp, n, held); }
            }
            default -> { return false; }
        }
        return true;
    }

    static void repair(ServerPlayer p, BlockPos pos, Container c, ItemStack kit) {
        for (int i = 0; i < c.getContainerSize(); i++) if (failed(c.getItem(i))) {
            mark(c.getItem(i), false);
            c.setChanged();
            if (!p.hasInfiniteMaterials()) kit.shrink(1);
            sound(p.level(), pos, "minecraft:block.smithing_table.use", SoundSource.BLOCKS, 0.8f, 1.5f);
            p.sendOverlayMessage(Component.literal("Disk " + (i + 1) + " repaired: its content is back.").withStyle(ChatFormatting.GREEN));
            return;
        }
        p.sendOverlayMessage(Component.literal("No failed disk here."));
    }

    private static void refuel(ServerPlayer p, BlockPos pos, Container c, ItemStack held) {
        ItemStack in = c.getItem(0);
        if (in.is(Items.BUCKET)) { p.getInventory().placeItemBackInInventory(in.copy()); c.setItem(0, in = ItemStack.EMPTY); }
        if (UraniumPower.fuel(UraniumPower.Kind.OIL, held) > 0 && (in.isEmpty() || ItemStack.isSameItemSameComponents(in, held))) {
            int q = Math.min(held.getCount(), held.getMaxStackSize() - in.getCount());
            if (q > 0) { c.setItem(0, held.copyWithCount(in.getCount() + q)); held.shrink(q); sound(p.level(), pos, "minecraft:item.bucket.empty", SoundSource.BLOCKS, 0.7f, 0.8f); }
        }
        in = c.getItem(0);
        c.setChanged();
        long left = ((BlockEntity) c).getPersistentData().getIntOr("dcFuel", 0) + (long) in.getCount() * UraniumPower.fuel(UraniumPower.Kind.OIL, in);
        p.sendOverlayMessage(Component.literal(left == 0 ? "Backup generator: empty. It burns oil generator fuels." : "Backup generator: " + left / GENERATOR_RATE / 20 + " s of fuel. It starts by itself when a PDU runs low."));
    }

    private static void pair(ServerPlayer p, BlockPos pos, BlockEntity be, ItemStack held) {
        ServerLevel l = p.level();
        if (!UraniumStorage.is(held, KEY)) {
            Spot q = peer(l, be);
            p.sendOverlayMessage(Component.literal(q == null ? "Not paired: right-click this link, then the other one, with a site link key." : (joined(l, pos) != null ? "Linked to " : "Link down, paired with ") + q.pos.toShortString() + " in " + q.level.dimension().identifier().getPath()));
            return;
        }
        String dim = l.dimension().identifier().toString();
        UraniumStorage.Binding b = held.get(UraniumStorage.BINDING);
        Identifier id = b == null ? null : Identifier.tryParse(b.dim());
        ServerLevel w = id == null ? null : l.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, id));
        BlockPos at = b == null ? pos : BlockPos.of(b.pos());
        if (w == null || w == l && at.equals(pos)) {
            held.set(UraniumStorage.BINDING, new UraniumStorage.Binding(dim, pos.asLong()));
            p.sendOverlayMessage(Component.literal("First end stored in the key. Right-click the other site link."));
            return;
        }
        w.getChunk(at); // l'autre bout peut dormir : on le reveille le temps de l'appairer
        if (role(w.getBlockState(at)) != Role.LINK || !(w.getBlockEntity(at) instanceof BlockEntity o)) {
            held.remove(UraniumStorage.BINDING);
            p.sendOverlayMessage(Component.literal("The first site link is gone. Start again.").withStyle(ChatFormatting.RED));
            return;
        }
        if (refused(p, Networks.get(w, at), ADMIN)) return;
        join(be, w.dimension().identifier().toString(), at);
        join(o, dim, pos);
        held.remove(UraniumStorage.BINDING);
        UraniumCards.keep(w, at, UraniumCards.chunks(at, Networks.get(w, at).members));
        sound(l, pos, "minecraft:block.end_portal_frame.fill", SoundSource.BLOCKS, 0.8f, 1.2f);
        p.sendOverlayMessage(Component.literal("Both sites are paired. They share their disks while both links have power.").withStyle(ChatFormatting.GREEN));
    }

    static void join(BlockEntity be, String dim, BlockPos pos) {
        CompoundTag t = new CompoundTag();
        t.putString("dim", dim);
        t.putLong("pos", pos.asLong());
        be.getPersistentData().put("dcPeer", t);
        be.setChanged();
    }

    // ------------------------------------------------------------------ badges et portes
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void useItem(PlayerInteractEvent.RightClickItem e) {
        ItemStack s = e.getItemStack();
        if (!UraniumStorage.is(s, BADGE)) return;
        UraniumStorage.consume(e);
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        String owner = tag(s).getStringOr("dcName", "");
        if (!owner.isEmpty()) { p.sendOverlayMessage(Component.literal("Badge of " + owner)); return; }
        CustomData.update(DataComponents.CUSTOM_DATA, s, t -> { t.putString("dcId", p.getUUID().toString()); t.putString("dcName", p.getGameProfile().name()); });
        s.set(DataComponents.CUSTOM_NAME, Component.literal("Access Badge: " + p.getGameProfile().name()).withStyle(x -> x.withItalic(false)));
        p.sendOverlayMessage(Component.literal("Your name is on the badge. An administrator scans it on the console.").withStyle(ChatFormatting.GREEN));
    }

    private static void scan(ServerPlayer p, BlockPos pos, Network n, ItemStack badge) {
        String id = tag(badge).getStringOr("dcId", ""), name = tag(badge).getStringOr("dcName", "");
        if (id.isEmpty()) { p.sendOverlayMessage(Component.literal("Blank badge: its owner right-clicks with it first.").withStyle(ChatFormatting.RED)); return; }
        CompoundTag c = edit(n);
        if (user(c, id) == null) grant(c, id, name, WITHDRAW);
        sound(p.level(), pos, "minecraft:block.note_block.bell", SoundSource.BLOCKS, 0.6f, 1.6f);
        p.sendOverlayMessage(Component.literal(name + " is on the access list. Choose the level on the console.").withStyle(ChatFormatting.GREEN));
    }

    static void grant(CompoundTag conf, String id, String name, int level) {
        CompoundTag u = user(conf, id);
        if (u == null) { u = new CompoundTag(); u.putString("id", id); list(conf, "users").add(u); }
        u.putString("n", name);
        u.putInt("lv", level);
    }

    /** Toute la colonne de portes autour de ce bloc. */
    private static List<BlockPos> column(Level l, BlockPos p) {
        List<BlockPos> out = new ArrayList<>();
        BlockPos q = p;
        while (out.size() < 8 && path(l.getBlockState(q.below())).equals(DOOR)) { q = q.below(); out.add(q); }
        out.clear();
        for (; out.size() < 8 && path(l.getBlockState(q)).equals(DOOR); q = q.above()) out.add(q);
        return out;
    }

    /** Un reseau verrouille qui touche cette porte, ou null. */
    private static @Nullable Network guard(Level l, BlockPos p) {
        for (BlockPos q : column(l, p)) for (Direction d : Direction.values()) {
            BlockPos o = q.relative(d);
            if (!l.isLoaded(o) || role(l.getBlockState(o)) == null) continue;
            Network n = Networks.get(l, o);
            if (conf(n).getBooleanOr("locked", false)) return n;
        }
        return null;
    }

    private static boolean carries(Player p) {
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) { ItemStack s = p.getInventory().getItem(i); if (UraniumStorage.is(s, BADGE) && tag(s).getStringOr("dcId", "").equals(p.getUUID().toString())) return true; }
        return false;
    }

    /** Fermetures a venir. shortcut: en memoire seulement, une porte ouverte a l'arret du serveur le reste jusqu'au prochain clic ; utiliser scheduleTick si cela gene. */
    private static final Map<ServerLevel, Map<BlockPos, Long>> DOORS = new WeakHashMap<>();

    private static void swing(ServerLevel l, BlockPos p, boolean open) {
        for (BlockPos q : column(l, p)) UraniumReactor.set(l, q, "open", open);
        sound(l, p, open ? "minecraft:block.iron_door.open" : "minecraft:block.iron_door.close", SoundSource.BLOCKS, 0.7f, 1.3f);
        if (open) DOORS.computeIfAbsent(l, k -> new HashMap<>()).put(p.immutable(), l.getGameTime() + 60); else DOORS.getOrDefault(l, new HashMap<>()).remove(p);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void door(PlayerInteractEvent.RightClickBlock e) {
        BlockState s = e.getLevel().getBlockState(e.getPos());
        if (!path(s).equals(DOOR) || e.getEntity().isSecondaryUseActive() && !e.getItemStack().isEmpty()) return;
        UraniumStorage.consume(e);
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p)) return;
        Network n = guard(p.level(), e.getPos());
        if (n != null && access(n, p) < READ) { refused(p, n, READ); return; }
        if (n != null && !carries(p)) { p.sendOverlayMessage(Component.literal("Carry your own access badge to open this door.").withStyle(ChatFormatting.RED)); return; }
        swing(p.level(), column(p.level(), e.getPos()).get(0), !is(s, "open"));
    }

    @SubscribeEvent
    public static void levelTick(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel l) || l.getGameTime() % 10 != 0) return;
        for (var d : new HashMap<>(DOORS.getOrDefault(l, Map.of())).entrySet()) {
            if (d.getValue() > l.getGameTime() || !l.isLoaded(d.getKey())) continue;
            List<BlockPos> col = column(l, d.getKey());
            if (col.isEmpty()) DOORS.get(l).remove(d.getKey());
            else if (l.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new AABB(d.getKey()).expandTowards(0, col.size() - 1, 0)).isEmpty()) swing(l, d.getKey(), false);
        }
    }

    // ------------------------------------------------------------------ casser et poser sur un reseau verrouille
    @SubscribeEvent
    public static void broken(BreakBlockEvent e) {
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        Role r = role(e.getState());
        Network n = r != null ? Networks.get(l, e.getPos()) : path(e.getState()).equals(DOOR) ? guard(l, e.getPos()) : null;
        if (n == null) return;
        if (refused(e.getPlayer(), n, ADMIN)) e.setCanceled(true);
        else if (r == Role.CONTROLLER) { // les reglages passent au controleur suivant, s'il y en a un
            CompoundTag t = book(l).raw.getCompound(Long.toString(e.getPos().asLong())).orElse(null);
            if (t == null) return;
            book(l).raw.remove(Long.toString(e.getPos().asLong()));
            for (BlockPos o : n.controllers) if (!o.equals(e.getPos())) { if (!book(l).raw.contains(Long.toString(o.asLong()))) book(l).raw.put(Long.toString(o.asLong()), t); break; }
            book(l).setDirty();
        }
    }

    /** Sans cela, un bus pose contre un cable viderait tout le datacenter. */
    @SubscribeEvent
    public static void placed(BlockEvent.EntityPlaceEvent e) {
        if (!(e.getLevel() instanceof ServerLevel l) || role(e.getPlacedBlock()) == null) return;
        for (Direction d : Direction.values()) {
            BlockPos o = e.getPos().relative(d);
            if (!l.isLoaded(o) || role(l.getBlockState(o)) == null) continue;
            Network n = Networks.get(l, o);
            if (e.getEntity() instanceof Player p ? refused(p, n, ADMIN) : access(n, null) < ADMIN) { e.setCanceled(true); return; }
        }
    }

    // ================================================================== console : ce que voit l'ecran, et ses ordres
    static final Map<UUID, BlockPos> VIEWERS = new HashMap<>();
    static final int CLOSE = 0, DROP_RULE = 1, RULE_MIN = 2, RULE_AUTO = 3, LOCK = 4, LEVEL = 5, DROP_USER = 6, FETCH = 7, MUTE = 8, RACK_POWER = 9, RACK_TASK = 10;

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent e) { VIEWERS.clear(); DOORS.clear(); SEEN.clear(); RECALL.clear(); BUSY.clear(); }

    static boolean near(Player p, BlockPos pos) { return p.isAlive() && p.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64; }

    public record View(boolean open, CompoundTag data) implements CustomPacketPayload {
        public static final Type<View> TYPE = new Type<>(UraniumReactor.id("dc_view"));
        public static final StreamCodec<RegistryFriendlyByteBuf, View> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, View::open, ByteBufCodecs.TRUSTED_COMPOUND_TAG, View::data, View::new);
        @Override public Type<View> type() { return TYPE; }
    }

    /** arg : empreinte de l'objet ou niveau ; who : identifiant du joueur, ou variation du seuil. */
    public record Order(long pos, int op, int arg, String who) implements CustomPacketPayload {
        public static final Type<Order> TYPE = new Type<>(UraniumReactor.id("dc_order"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Order> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_LONG, Order::pos, ByteBufCodecs.VAR_INT, Order::op, ByteBufCodecs.INT, Order::arg, ByteBufCodecs.stringUtf8(64), Order::who, Order::new);
        @Override public Type<Order> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("dc1");
        r.playToClient(View.TYPE, View.CODEC, (p, ctx) -> ctx.enqueueWork(() -> UraniumDatacenterClient.accept(p)));
        r.playToServer(Order.TYPE, Order.CODEC, (p, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer sp) order(sp, p); }));
    }

    static void order(ServerPlayer p, Order o) {
        BlockPos pos = BlockPos.of(o.pos);
        if (o.op == CLOSE) { VIEWERS.remove(p.getUUID()); return; }
        ServerLevel l = p.level();
        if (!pos.equals(VIEWERS.get(p.getUUID())) || !near(p, pos) || !l.isLoaded(pos) || role(l.getBlockState(pos)) != Role.CONSOLE) return;
        Network n = Networks.get(l, pos);
        if (n.controllers.isEmpty() || refused(p, n, o.op == FETCH ? WITHDRAW : ADMIN)) return;
        CompoundTag c = edit(n), r = o.op == DROP_RULE || o.op == RULE_MIN || o.op == RULE_AUTO ? rule(l, c, o.arg) : null, u = o.op == LEVEL || o.op == DROP_USER ? user(c, o.who) : null;
        String me = p.getUUID().toString();
        switch (o.op) {
            case DROP_RULE -> { if (r != null) list(c, "rules").remove((Object) r); }
            case RULE_MIN -> { if (r != null) try { r.putLong("min", Math.clamp(r.getLongOr("min", 0) + Integer.parseInt(o.who), 1L, 1_000_000L)); } catch (NumberFormatException x) { return; } }
            case RULE_AUTO -> { if (r != null) r.putBoolean("auto", !r.getBooleanOr("auto", false)); }
            case LOCK -> { grant(c, me, p.getGameProfile().name(), ADMIN); c.putBoolean("locked", !c.getBooleanOr("locked", false)); }
            case LEVEL -> { if (u != null && !o.who.equals(me)) u.putInt("lv", Math.clamp(o.arg, READ, ADMIN)); }
            case DROP_USER -> { if (u != null && !o.who.equals(me)) list(c, "users").remove((Object) u); }
            case FETCH -> { for (Key k : archived(n).keySet()) if (k.hash == o.arg) recalls(l, n).add(k); }
            case RACK_POWER, RACK_TASK -> {
                UraniumClimate.Rack k = null;
                for (BlockPos q : n.racks) if (Long.toString(q.asLong()).equals(o.who)) k = UraniumRack.at(l, q);
                if (k == null) return;
                if (o.op == RACK_POWER) UraniumRack.power(k); else UraniumRack.task(k, o.arg);
            }
            case MUTE -> c.putBoolean("mute", !c.getBooleanOr("mute", false));
            default -> { return; }
        }
        PacketDistributor.sendToPlayer(p, new View(false, view(l, pos, n, p)));
    }

    static CompoundTag view(ServerLevel l, BlockPos pos, Network n, ServerPlayer p) {
        CompoundTag t = new CompoundTag(), c = conf(n);
        int me = access(n, p);
        t.putLong("p", pos.asLong());
        t.putInt("me", me);
        t.putString("id", p.getUUID().toString());
        t.putBoolean("online", n.online());
        t.putBoolean("locked", c.getBooleanOr("locked", false));
        t.putBoolean("mute", c.getBooleanOr("mute", false));
        t.putLong("now", l.getGameTime());
        long[] b = n.online() ? n.totals() : new long[3];
        t.putLongArray("space", b);
        t.putInt("sw", switches(n));
        t.putString("jobs", n.online() ? UraniumStorage.Crafting.status(n) : "");
        int draw = 0, stored = 0;
        ListTag cabs = new ListTag();
        for (BlockPos q : n.cabinets) {
            Container x = bay(l, q);
            if (x == null) continue;
            if (on((BlockEntity) x)) draw += cost(x);
            stored += fe(l, q);
            if (cabs.size() >= 64) continue;
            CompoundTag k = new CompoundTag();
            k.putLong("p", q.asLong());
            k.putString("led", leds((BlockEntity) x));
            k.putBoolean("on", on((BlockEntity) x));
            k.putInt("fe", fe(l, q));
            k.putInt("cap", limit(x));
            k.putInt("cost", cost(x));
            double h = UraniumClimate.bayTemp(l, q);
            if (!Double.isNaN(h)) k.putFloat("t", (float) h);
            k.putBoolean("raid", raid(x));
            k.putInt("build", ((BlockEntity) x).getPersistentData().getIntOr("dcBuild", 0) * 100 / REBUILD);
            cabs.add(k);
        }
        t.put("cabs", cabs);
        ListTag racks = new ListTag();
        for (BlockPos q : n.racks) {
            UraniumClimate.Rack x = UraniumRack.at(l, q);
            if (x == null) continue;
            draw += (int) Math.round(x.kw * UraniumClimate.FE_PER_KW);
            if (racks.size() >= 32) continue;
            CompoundTag k = new CompoundTag();
            k.putLong("p", q.asLong());
            k.putInt("task", x.task);
            k.putBoolean("on", x.on);
            k.putBoolean("run", x.running());
            k.putBoolean("busy", x.busy);
            k.putString("st", x.hot ? "Too hot" : !x.powered ? "No power" : !x.on ? "Off" : !x.running() ? "Room too hot" : x.load >= 0 ? "Fixed load" : x.task == UraniumRack.REPAIR && x.fix > 0 ? "Repairing " + (int) (x.fix * 100 / UraniumRack.REPAIR_TIME) + "%" : x.busy ? "Working" : "Idle");
            k.putString("parts", "CPU " + x.cpus + "  GPU " + x.gpus + "  RAM " + x.rams);
            k.putFloat("t", (float) x.temp);
            k.putInt("cost", (int) Math.round(x.kw * UraniumClimate.FE_PER_KW));
            racks.add(k);
        }
        t.put("racks", racks);
        t.putInt("draw", draw);
        t.putInt("ups", stored);
        long pdu = 0;
        for (BlockPos q : n.pdus) if (l.isLoaded(q)) pdu += fe(l, q);
        t.putLong("pdu", pdu);
        t.putInt("pdus", n.pdus.size());
        int up = 0;
        for (BlockPos q : n.links) if (joined(l, q) != null) up++;
        t.putIntArray("links", new int[] {up, n.links.size()});
        ListTag al = new ListTag();
        for (String s : alerts(l, n)) if (al.size() < 40) al.add(net.minecraft.nbt.StringTag.valueOf(s));
        t.put("alerts", al);
        ListTag rl = new ListTag();
        for (Tag x : c.getListOrEmpty("rules")) if (x instanceof CompoundTag r) { CompoundTag k = r.copy(); k.putInt("h", new Key(stack(l, r)).hash); rl.add(k); }
        t.put("rules", rl);
        if (me >= ADMIN) { t.put("users", c.getListOrEmpty("users").copy()); t.put("log", c.getListOrEmpty("log").copy()); } // qui a pris quoi ne regarde que les administrateurs
        ListTag tl = new ListTag();
        if (!n.controllers.isEmpty()) archived(n).entrySet().stream().sorted(Map.Entry.<Key, Long>comparingByValue().reversed()).limit(100).forEach(a -> {
            CompoundTag k = new CompoundTag();
            k.store("item", ItemStack.CODEC, ops(l), a.getKey().proto);
            k.putLong("q", a.getValue());
            k.putInt("h", a.getKey().hash);
            k.putBoolean("go", recalls(l, n).contains(a.getKey()));
            tl.add(k);
        });
        t.put("tape", tl);
        t.putInt("tapes", n.tapes.size());
        return t;
    }

    // ================================================================== interieur d'une baie ou d'une bibliotheque
    public static MenuType<BayMenu> BAY_MENU;

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.MENU, h -> { BAY_MENU = IMenuTypeExtension.create(BayMenu::new); h.register(UraniumReactor.id("datacenter_bay"), BAY_MENU); });
    }

    private static void open(ServerPlayer p, BlockPos pos, Container c) {
        p.openMenu(new UraniumStorage.SimpleProvider(p.level().getBlockState(pos).getBlock().getName(), (id, inv) -> new BayMenu(id, inv, c, pos)), b -> { b.writeBlockPos(pos); b.writeVarInt(c.getContainerSize()); });
    }

    static boolean fits(Container c, int size, ItemStack s) {
        if (size == 8) return UraniumStorage.is(s, TAPE);
        return UraniumStorage.isCell(s) || MODULES.containsKey(UraniumStorage.itemId(s)) && count(c, UraniumStorage.itemId(s)) < MODULES.get(UraniumStorage.itemId(s));
    }

    public static final class BayMenu extends AbstractContainerMenu {
        final Container c;
        final BlockPos pos;
        final int size;
        /** Temperature en dixiemes, consommation, reserve en pour cent, capacite en pour cent, reconstruction en pour cent, allume, disques perdus. */
        final DataSlot[] info = new DataSlot[7];

        public BayMenu(int id, Inventory inv, RegistryFriendlyByteBuf b) { this(id, inv, null, b.readBlockPos(), b.readVarInt()); }
        BayMenu(int id, Inventory inv, Container c, BlockPos pos) { this(id, inv, c, pos, c.getContainerSize()); }

        private BayMenu(int id, Inventory inv, @Nullable Container real, BlockPos pos, int n) {
            super(BAY_MENU, id);
            this.size = n == 8 ? 8 : 12;
            this.c = real != null ? real : new SimpleContainer(size);
            this.pos = pos;
            int w = size / 2;
            for (int i = 0; i < size; i++) addSlot(new UraniumStorage.FilterSlot(c, i, 88 - w * 9 + i % w * 18, 20 + i / w * 18, s -> fits(c, size, s)) {
                @Override public int getMaxStackSize() { return 1; }
            });
            UraniumStorage.addPlayerSlots(this, inv, 8, 94, this::addSlot);
            for (int i = 0; i < info.length; i++) addDataSlot(info[i] = DataSlot.standalone());
        }

        @Override
        public void broadcastChanges() {
            if (c instanceof BlockEntity be && be.getLevel() instanceof ServerLevel l) {
                double t = UraniumClimate.bayTemp(l, pos);
                int cap = size == 8 ? 40_000 : limit(c);
                int[] v = {Double.isNaN(t) ? -999 : (int) (t * 10), size == 8 ? 4 : cost(c), fe(l, pos) * 100 / cap, (int) (factor(c) * 100), be.getPersistentData().getIntOr("dcBuild", 0) * 100 / REBUILD, on(be) ? 1 : 0, lost(c)};
                for (int i = 0; i < v.length; i++) info[i].set(v[i]);
            }
            super.broadcastChanges();
        }

        @Override public boolean stillValid(Player p) { return c.stillValid(p); }

        @Override
        public ItemStack quickMoveStack(Player p, int index) {
            return UraniumStorage.quickMove(this, slots, index, size, (s, own) -> own ? moveItemStackTo(s, size, size + 36, true) : fits(c, size, s) && moveItemStackTo(s, 0, size, false));
        }
    }
}
