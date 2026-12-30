package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.mcreator.uranium.UraniumClimate.Rack;
import net.mcreator.uranium.UraniumClimate.Room;
import net.mcreator.uranium.UraniumStorage.Network;
import net.mcreator.uranium.UraniumStorage.Networks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.jspecify.annotations.Nullable;

/**
 * Compute rack (2026-12-30) : pieces de PC, taches et craft virtuel. La chaleur et le courant restent dans UraniumClimate.Rack, le reseau dans UraniumStorage.
 * Emplacements : 2 CPU, 2 GPU, 4 RAM, puis 9 motifs. Une baie sans pieces fait le minimum de chaque tache ; le craft virtuel demande un CPU.
 */
@EventBusSubscriber(modid = "uranium")
public final class UraniumRack {
    private UraniumRack() {}

    static final int CRAFT = 0, REBUILD = 1, REPAIR = 2, OVERCLOCK = 3;
    static final String[] TASKS = {"CRAFT", "REBUILD", "REPAIR", "OVERCLOCK"};
    static final int CPU = 0, GPU = 2, RAM = 4, PATTERNS = 8, SIZE = 17;
    /** Secondes de travail pour remettre un disque a neuf, a vitesse 1. */
    static final int REPAIR_TIME = 300;
    static final int[] LOADS = {-1, 0, 25, 50, 75, 100};

    static UraniumComputer.Kind kind(int slot) { return slot < GPU ? UraniumComputer.Kind.CPU : slot < RAM ? UraniumComputer.Kind.GPU : UraniumComputer.Kind.RAM; }
    static boolean fits(int slot, ItemStack s) {
        if (slot >= PATTERNS) return UraniumStorage.isPattern(s);
        UraniumComputer.Part p = UraniumComputer.part(s);
        return p != null && p.kind() == kind(slot);
    }

    /** Somme des paliers d'une sorte de piece. */
    static int tiers(Container c, int from, int to) {
        int n = 0;
        for (int i = from; i < Math.min(to, c.getContainerSize()); i++) { UraniumComputer.Part p = fits(i, c.getItem(i)) ? UraniumComputer.part(c.getItem(i)) : null; if (p != null) n += p.tier(); }
        return n;
    }

    static @Nullable Rack at(Level l, BlockPos p) { return l instanceof ServerLevel s ? UraniumClimate.site(s).racks.get(p) : null; }

    // ================================================================== ce que la baie apporte
    /** Vitesse de la baie dans une tache : 1 sans piece, jusqu'a 6 ; la moitie quand elle surchauffe. Zero si elle fait autre chose. */
    static int speed(@Nullable Rack k, int task) {
        if (k == null || k.task != task || k.load >= 0 || !k.running()) return 0;
        int v = 1 + (task == CRAFT ? k.cpus : k.gpus) / 2;
        return k.slowed() ? Math.max(1, v / 2) : v;
    }
    static int speed(Network n, int task, int most) { int v = 0; for (BlockPos p : n.racks) v += speed(at(n.level, p), task); return Math.min(most, v); }

    /** Tours d'autocraft en plus : les baies de la salle du controleur et celles de son reseau. */
    static int rounds(@Nullable Room r, Network n) {
        Set<Rack> all = new LinkedHashSet<>();
        if (r != null) all.addAll(r.racks);
        for (BlockPos p : n.racks) { Rack k = at(n.level, p); if (k != null) all.add(k); }
        int v = 0;
        for (Rack k : all) v += speed(k, CRAFT);
        return Math.min(8, v);
    }

    /** Reglee pour fabriquer elle-meme : elle a un CPU, meme si elle est arretee en ce moment. */
    static boolean crafter(@Nullable Rack k) { return k != null && k.on && k.task == CRAFT && k.load < 0 && k.cpus > 0; }
    /** Les postes de fabrication du reseau : ses assembleurs, puis ses baies. Une baie compte pour plusieurs. */
    static List<BlockPos> makers(Network n) {
        List<BlockPos> out = new ArrayList<>(n.assemblers);
        for (BlockPos p : n.racks) { Rack k = at(n.level, p); if (crafter(k)) for (int i = speed(k, CRAFT); i > 0; i--) out.add(p); }
        return out;
    }
    static boolean canCraft(Network n) { return !n.assemblers.isEmpty() || n.racks.stream().anyMatch(p -> crafter(at(n.level, p))); }
    /** La memoire permet des commandes plus longues et plus nombreuses. */
    static int memory(Network n) { int v = 0; for (BlockPos p : n.racks) { Rack k = at(n.level, p); if (crafter(k)) v += k.rams; } return Math.min(40, v); }

    /** Quarts de pas en plus pour les machines de la salle : 12,5 % chacun, 8 au plus. */
    static int overclock(Room r) {
        if (r.open || r.stage > 0) return 0;
        int v = 0;
        for (Rack k : r.racks) v += speed(k, OVERCLOCK);
        return Math.min(8, v);
    }

    // ================================================================== un pas de travail, deux fois par seconde (UraniumClimate.Rack.step)
    static void read(ServerLevel l, Rack k) {
        if (!l.isLoaded(k.pos) || !(l.getBlockEntity(k.pos) instanceof Container c)) return;
        k.cpus = tiers(c, CPU, GPU);
        k.gpus = tiers(c, GPU, RAM);
        k.rams = tiers(c, RAM, PATTERNS);
    }

    /** Vrai si la tache a de quoi s'occuper : la baie chauffe alors pour de bon. */
    static boolean work(ServerLevel l, Rack k) {
        if (!l.isLoaded(k.pos)) return false;
        Network n = Networks.get(l, k.pos);
        if (k.task != REPAIR) k.fix = 0;
        switch (k.task) {
            case CRAFT: return k.room != null && k.room.crafting || n.online() && !UraniumStorage.Crafting.jobs(l, n.controllers.get(0)).isEmpty();
            case REBUILD:
                for (BlockPos p : n.cabinets) if (l.isLoaded(p) && l.getBlockEntity(p) instanceof BlockEntity be && be.getPersistentData().getIntOr("dcBuild", 0) > 0) return true;
                return false;
            case REPAIR: return repair(l, k, n);
            default: return k.room != null && l.getGameTime() - k.room.machineAt < 100;
        }
    }

    private static boolean repair(ServerLevel l, Rack k, Network n) {
        for (BlockPos p : n.cabinets) {
            Container c = UraniumDatacenter.bay(l, p);
            for (int i = 0; c != null && i < c.getContainerSize(); i++) {
                if (!UraniumDatacenter.failed(c.getItem(i))) continue;
                k.fix += speed(k, REPAIR) * UraniumClimate.DT;
                if (k.fix < REPAIR_TIME) return true;
                k.fix = 0;
                UraniumDatacenter.mark(c.getItem(i), false);
                c.setChanged();
                UraniumReactor.sound(l, p, "minecraft:block.smithing_table.use", SoundSource.BLOCKS, 0.8f, 1.5f);
                UraniumDatacenter.tell(n, p, "Compute rack repaired disk " + (i + 1) + " at " + p.toShortString() + ".", net.minecraft.ChatFormatting.GREEN);
                return true;
            }
        }
        k.fix = 0;
        return false;
    }

    // ================================================================== reglages
    static void power(Rack k) { k.on = !k.on; k.dirty = true; }
    static void task(Rack k, int t) { if (t >= CRAFT && t <= OVERCLOCK) { k.task = t; k.dirty = true; } }

    // ================================================================== interieur
    public static MenuType<RackMenu> MENU;

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.MENU, h -> { MENU = IMenuTypeExtension.create(RackMenu::new); h.register(UraniumReactor.id("compute_rack"), MENU); });
    }

    /** ok : ce qui garde l'ecran ouvert quand le joueur n'est pas a cote (tableau de bord de la climatisation). */
    static void open(ServerPlayer p, BlockPos pos, Predicate<Player> ok) {
        ServerLevel l = p.level();
        if (!(l.getBlockEntity(pos) instanceof Container c)) return;
        UraniumClimate.site(l).track(pos, l.getBlockState(pos));
        p.openMenu(new UraniumStorage.SimpleProvider(l.getBlockState(pos).getBlock().getName(), (id, inv) -> new RackMenu(id, inv, c, pos, ok)), pos);
    }

    public static final class RackMenu extends AbstractContainerMenu {
        final Container c;
        final BlockPos pos;
        final Predicate<Player> ok;
        /** Etat (1 marche, 2 courant, 4 coupure de chaleur, 8 tourne, 16 occupee), tache, charge + 1, CPU %, GPU %, temperature et air x10, kW x100, reseau (0 aucun, 1 arrete, 2 en ligne), reparation %, vitesse. */
        final DataSlot[] info = new DataSlot[11];

        public RackMenu(int id, Inventory inv, RegistryFriendlyByteBuf b) { this(id, inv, new SimpleContainer(SIZE), b.readBlockPos(), p -> true); }

        RackMenu(int id, Inventory inv, Container c, BlockPos pos, Predicate<Player> ok) {
            super(MENU, id);
            this.c = c;
            this.pos = pos;
            this.ok = ok;
            for (int i = 0; i < SIZE; i++) {
                int k = i;
                addSlot(new UraniumStorage.FilterSlot(c, i, i >= PATTERNS ? 8 + (i - PATTERNS) * 18 : 8 + i * 18 + (i >= GPU ? 9 : 0) + (i >= RAM ? 9 : 0), i >= PATTERNS ? 112 : 68, s -> fits(k, s)) {
                    @Override public int getMaxStackSize() { return 1; }
                });
            }
            UraniumStorage.addPlayerSlots(this, inv, 8, 142, this::addSlot);
            for (int i = 0; i < info.length; i++) addDataSlot(info[i] = DataSlot.standalone());
        }

        @Override
        public void broadcastChanges() {
            Rack k = c instanceof BlockEntity be && be.getLevel() != null ? at(be.getLevel(), pos) : null;
            if (k != null) {
                Network n = Networks.get(((BlockEntity) c).getLevel(), pos);
                int[] v = {(k.on ? 1 : 0) | (k.powered ? 2 : 0) | (k.hot ? 4 : 0) | (k.running() ? 8 : 0) | (k.busy ? 16 : 0), k.task, k.load + 1, (int) Math.round(k.cpu * 100), (int) Math.round(k.gpu * 100), (int) (k.temp * 10), (int) (k.inlet * 10),
                        (int) Math.round(k.kw * 100), n.controllers.isEmpty() ? 0 : n.online() ? 2 : 1, (int) (k.fix * 100 / REPAIR_TIME), speed(k, k.task)};
                for (int i = 0; i < v.length; i++) info[i].set(v[i]);
            }
            super.broadcastChanges();
        }

        /** 0 : marche ; 1 : charge suivante ; 10 et plus : tache. */
        @Override
        public boolean clickMenuButton(Player p, int id) {
            Rack k = at(p.level(), pos);
            if (k == null || UraniumDatacenter.refused(p, Networks.get(p.level(), pos), UraniumDatacenter.ADMIN)) return false;
            if (id == 0) power(k);
            else if (id == 1) { int i = 0; while (i < LOADS.length - 1 && LOADS[i] != k.load) i++; k.load = LOADS[(i + 1) % LOADS.length]; k.dirty = true; }
            else task(k, id - 10);
            return true;
        }

        @Override public boolean stillValid(Player p) { return c.stillValid(p) || c instanceof BlockEntity be && !be.isRemoved() && p.level() == be.getLevel() && (ok.test(p) || UraniumComputer.reaches(p, pos)); }

        @Override
        public ItemStack quickMoveStack(Player p, int index) {
            return UraniumStorage.quickMove(this, slots, index, SIZE, (s, own) -> own ? moveItemStackTo(s, SIZE, SIZE + 36, true) : moveItemStackTo(s, 0, SIZE, false));
        }
    }
}
