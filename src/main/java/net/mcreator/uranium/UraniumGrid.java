package net.mcreator.uranium;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.mcreator.uranium.procedures.CableModelUpdaterMainProcedure;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * Reseau electrique du mod (2026-12-25). Element MCreator « Code personnalise » verrouille.
 *
 * Remplace l'ancien transport de proche en proche (forgeFlow), qui ne passait que 50 FE/t et creait de l'energie :
 * chaque cable inserait chez son voisin « energie du voisin + envoi » mais ne se retirait que « envoi ».
 * Maintenant : tous les cables qui se touchent forment un reseau. A chaque tick, l'energie des cables va aux machines (parts
 * egales, une petite demande est servie en entier), les batteries completent s'il en manque et se chargent avec le surplus.
 * Tout passe par une transaction : rien n'est cree ni perdu.
 *
 * Deux paliers depuis le 2026-12-27 : le cable basse tension (low_voltage_cable) forme son propre reseau, limite a LOW_RATE FE/t en tout. Les deux paliers ne se
 * touchent pas : une batterie entre les deux fait le lien.
 *
 * Les blocs, modeles et formes de cable restent ceux de MCreator. Une machine est reliee si elle porte la marque
 * « cablesFCopper<cote> » (procedure Crusherblockadded) et accepte de l'energie.
 */
public final class UraniumGrid {
    /** FE/t par machine et par batterie. */
    public static final int MACHINE_RATE = 2048, BATTERY_RATE = 2048;
    /** FE/t pour tout un reseau basse tension. */
    public static final int LOW_RATE = 128;
    static final int MAX_CABLES = 4096, REBUILD = 10;
    static final Set<String> SOURCES = Set.of("solarpanel", "windturbine", "reactor", "turbine_power_port", "coal_generator", "oil_generator", "downlink_pylon");
    private static final Direction[] DIRS = Direction.values();

    private UraniumGrid() {}

    record Link(BlockPos pos, Direction side) {}

    static final class Net {
        final List<BlockPos> cables = new ArrayList<>();
        final List<Link> machines = new ArrayList<>();
        final List<BlockPos> batteries = new ArrayList<>();
        long built, ticked = -1;
        int tier;
    }

    private static final Map<Level, Map<BlockPos, Net>> NETS = new WeakHashMap<>();

    static String path(BlockState s) {
        Identifier id = BuiltInRegistries.BLOCK.getKey(s.getBlock());
        return "uranium".equals(id.getNamespace()) ? id.getPath() : "";
    }

    /** 0 : pas un cable, 1 : basse tension, 2 : cable ordinaire. */
    static int tier(BlockState s) {
        String p = path(s);
        return p.equals("low_voltage_cable") ? 1 : p.equals("cable") || p.startsWith("cable_") ? 2 : 0;
    }

    static boolean isCable(BlockState s) { return tier(s) > 0; }

    static EnergyHandler energy(Level l, BlockPos p, Direction side) { return l.getCapability(Capabilities.Energy.BLOCK, p, side); }

    static String flag(Direction d) { return "cablesFCopper" + Character.toUpperCase(d.getName().charAt(0)) + d.getName().substring(1); }

    /** Marque un bloc comme raccordable aux cables sur toutes ses faces. */
    static void acceptCables(BlockEntity be) {
        var pd = be.getPersistentData();
        if (pd.getBooleanOr("cablesFCopperUp", false)) return;
        for (Direction d : DIRS) pd.putBoolean(flag(d), true);
        be.setChanged();
    }

    // ------------------------------------------------------------------ appele par la procedure CableOnTickUpdate
    public static void cableTick(ServerLevel l, BlockPos pos) {
        long now = l.getGameTime();
        Map<BlockPos, Net> nets = NETS.computeIfAbsent(l, k -> new HashMap<>());
        Net n = nets.get(pos);
        if (n == null || now - n.built >= REBUILD || now < n.built) {
            if (n != null) n.cables.forEach(nets::remove);
            n = build(l, pos, now);
            for (BlockPos c : n.cables) {
                Net old = nets.put(c, n);
                if (old != null && old != n) old.built = Long.MIN_VALUE / 2;
            }
        }
        if (n.ticked != now) {
            n.ticked = now;
            distribute(l, n);
        }
        // La forme du cable (bras vers les voisins) est verifiee une fois toutes les 5 ticks.
        if (Math.floorMod(now + pos.hashCode(), 5) != 0) return;
        if (n.tier == 1) lowShape(l, pos);
        else CableModelUpdaterMainProcedure.execute(l, pos.getX(), pos.getY(), pos.getZ());
    }

    /** Bras du cable basse tension : vers ses semblables et vers les blocs raccordables. */
    private static void lowShape(ServerLevel l, BlockPos pos) {
        BlockState s = l.getBlockState(pos), n = s;
        for (Direction d : DIRS) {
            BlockPos q = pos.relative(d);
            if (!l.isLoaded(q)) continue;
            BlockState o = l.getBlockState(q);
            BlockEntity be = isCable(o) || !o.hasBlockEntity() ? null : l.getBlockEntity(q);
            n = n.setValue(net.minecraft.world.level.block.PipeBlock.PROPERTY_BY_DIRECTION.get(d), tier(o) == 1 || be != null && be.getPersistentData().getBooleanOr(flag(d.getOpposite()), false));
        }
        if (n != s) l.setBlock(pos, n, 2);
    }

    private static Net build(ServerLevel l, BlockPos start, long now) {
        Net n = new Net();
        n.built = now;
        n.tier = tier(l.getBlockState(start));
        Set<BlockPos> seen = new HashSet<>();
        Set<BlockPos> taken = new HashSet<>();
        ArrayDeque<BlockPos> todo = new ArrayDeque<>();
        todo.add(start.immutable());
        seen.add(start.immutable());
        while (!todo.isEmpty() && n.cables.size() < MAX_CABLES) {
            BlockPos c = todo.poll();
            n.cables.add(c);
            for (Direction d : DIRS) {
                BlockPos q = c.relative(d);
                if (!l.isLoaded(q)) continue;
                BlockState s = l.getBlockState(q);
                if (s.isAir()) continue;
                if (isCable(s)) {
                    if (tier(s) == n.tier && seen.add(q)) todo.add(q);
                    continue;
                }
                if (!s.hasBlockEntity() || taken.contains(q)) continue;
                BlockEntity be = l.getBlockEntity(q);
                Direction side = d.getOpposite();
                if (be == null || !be.getPersistentData().getBooleanOr(flag(side), false)) continue;
                String id = path(s);
                if (SOURCES.contains(id)) continue;
                EnergyHandler h = energy(l, q, side);
                if (h == null || h.getCapacityAsLong() <= 0) continue;
                taken.add(q);
                if (id.equals("grossebatterie")) n.batteries.add(q);
                else n.machines.add(new Link(q, side));
            }
        }
        return n;
    }

    private record Demand(EnergyHandler to, int want) {}

    private static void distribute(ServerLevel l, Net n) {
        if (n.machines.isEmpty() && n.batteries.isEmpty()) return;
        List<EnergyHandler> cables = new ArrayList<>();
        long stock = 0;
        for (BlockPos c : n.cables) {
            if (!l.isLoaded(c)) continue;
            EnergyHandler h = energy(l, c, null);
            if (h == null || h.getAmountAsLong() <= 0) continue;
            cables.add(h);
            stock += h.getAmountAsLong();
        }
        List<EnergyHandler> batteries = new ArrayList<>();
        long reserve = 0;
        for (BlockPos b : n.batteries) {
            EnergyHandler h = l.isLoaded(b) ? energy(l, b, null) : null;
            if (h == null) continue;
            batteries.add(h);
            reserve += Math.min(BATTERY_RATE, h.getAmountAsLong());
        }
        if (stock + reserve <= 0) return;

        List<Demand> wants = new ArrayList<>();
        long asked = 0;
        for (Link m : n.machines) {
            EnergyHandler h = l.isLoaded(m.pos) ? energy(l, m.pos, m.side) : null;
            if (h == null) continue;
            int w;
            try (Transaction tx = Transaction.openRoot()) { w = h.insert(MACHINE_RATE, tx); }
            if (w > 0) { wants.add(new Demand(h, w)); asked += w; }
        }
        long cap = n.tier == 1 ? LOW_RATE : Long.MAX_VALUE, give = Math.min(cap, Math.min(asked, stock + reserve));
        if (give > 0) {
            wants.sort(Comparator.comparingInt(Demand::want));
            try (Transaction tx = Transaction.openRoot()) {
                long left = give, spent = 0;
                for (int i = 0; i < wants.size() && left > 0; i++) {
                    Demand d = wants.get(i);
                    long part = Math.max(1, left / (wants.size() - i));
                    int got = d.to.insert((int) Math.min(Math.min(part, d.want), left), tx);
                    left -= got;
                    spent += got;
                }
                long due = take(cables, spent, Integer.MAX_VALUE, tx);
                due = take(batteries, due, BATTERY_RATE, tx);
                if (due == 0) {
                    tx.commit();
                    stock -= Math.min(stock, spent);
                    cap -= spent;
                }
            }
        }
        if (stock <= 0 || batteries.isEmpty() || asked > give) return;
        // toutes les machines sont servies : le surplus va dans les batteries
        try (Transaction tx = Transaction.openRoot()) {
            long left = 0;
            for (EnergyHandler h : cables) left += h.getAmountAsLong();
            left = Math.min(left, cap);
            long put = 0;
            for (int i = 0; i < batteries.size() && left - put > 0; i++) {
                long part = Math.max(1, (left - put) / (batteries.size() - i));
                put += batteries.get(i).insert((int) Math.min(part, BATTERY_RATE), tx);
            }
            if (put > 0 && take(cables, put, Integer.MAX_VALUE, tx) == 0) tx.commit();
        }
    }

    /** Retire « due » FE d'une liste ; renvoie ce qu'il reste a trouver. */
    private static long take(List<EnergyHandler> from, long due, int rate, Transaction tx) {
        for (EnergyHandler h : from) {
            if (due <= 0) break;
            due -= h.extract((int) Math.min(due, rate), tx);
        }
        return due;
    }

    // ------------------------------------------------------------------ producteurs
    /** Partage « fe » entre les cables qui touchent un bloc ; renvoie ce qui a ete accepte. */
    static int feed(ServerLevel l, BlockPos from, int fe) {
        List<Link> to = new ArrayList<>(6);
        for (Direction d : DIRS) to.add(new Link(from.relative(d), d.getOpposite()));
        return feed(l, to, fe);
    }

    /** Le meme, pour une structure : la liste des cables qui touchent sa coque. */
    static int feed(ServerLevel l, List<Link> to, int fe) {
        if (fe <= 0) return 0;
        List<EnergyHandler> out = new ArrayList<>();
        for (Link k : to) {
            if (!l.isLoaded(k.pos) || !isCable(l.getBlockState(k.pos))) continue;
            EnergyHandler h = energy(l, k.pos, k.side);
            if (h != null) out.add(h);
        }
        int left = fe;
        try (Transaction tx = Transaction.openRoot()) {
            for (int round = 0; round < 2 && left > 0; round++)
                for (int i = 0; i < out.size() && left > 0; i++) left -= out.get(i).insert(round == 0 ? Math.max(1, left / (out.size() - i)) : left, tx);
            tx.commit();
        }
        return fe - left;
    }

    // ------------------------------------------------------------------ appele par la procedure GrossebatterieOnTickUpdate
    /** La batterie est servie par le reseau : ici, seulement son temoin de charge (0 a 5). */
    public static void batteryTick(ServerLevel l, BlockPos pos) {
        if (Math.floorMod(l.getGameTime() + pos.hashCode(), 10) != 0) return;
        EnergyHandler h = energy(l, pos, null);
        if (h == null || h.getCapacityAsLong() <= 0) return;
        long a = h.getAmountAsLong();
        int level = a <= 0 ? 0 : (int) Math.min(5, 1 + (a - 1) * 5 / h.getCapacityAsLong());
        BlockState s = l.getBlockState(pos);
        if (s.getBlock().getStateDefinition().getProperty("level") instanceof IntegerProperty p && s.getValue(p) != level) l.setBlock(pos, s.setValue(p, level), 3);
    }
}
