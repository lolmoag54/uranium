package net.mcreator.uranium;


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

/**
 * Petits outils communs a tout ce qui porte de l'energie, et la forme des anciens cables (2026-12-25). Element MCreator « Code personnalise » verrouille.
 *
 * Depuis le 2026-12-29, l'electricite passe par des fils tendus entre des bornes : UraniumWires. Les blocs « cable » et « low_voltage_cable » ne transportent plus rien ;
 * ils restent pour les anciennes constructions et se recyclent en fil. Un bloc a une borne s'il porte la marque « cablesFCopper<cote> » (procedure Crusherblockadded) et accepte de l'energie.
 */
public final class UraniumGrid {
    private static final Direction[] DIRS = Direction.values();

    private UraniumGrid() {}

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
    /** Un ancien cable ne fait plus que garder sa forme : l'electricite passe par les fils de UraniumWires. */
    public static void cableTick(ServerLevel l, BlockPos pos) {
        if (Math.floorMod(l.getGameTime() + pos.hashCode(), 5) != 0) return;
        if (tier(l.getBlockState(pos)) == 1) lowShape(l, pos);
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

    /** Un generateur verse ce qu'il peut dans le fil accroche a sa borne ; renvoie ce qui a ete accepte. */
    static int feed(ServerLevel l, BlockPos from, int fe) { return fe <= 0 ? 0 : UraniumWires.offer(l, from, fe); }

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
