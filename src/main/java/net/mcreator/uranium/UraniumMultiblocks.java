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
    // chaleur en % par tick : gagnee en marche, perdue seule, retiree par chaque condenseur qui a de l'eau (FU_WATER par tick). Deux condenseurs suffisent.
    static final double FU_HEAT = 0.35, FU_BASE = 0.05, FU_COOL = 0.2, FU_WATER = 4, FU_TANK = 8000;

    enum Kind {
        VAULT("vault_controller", "Decay Vault", 3, 3, 0x7DFF5A, "turbine_power_port", new int[][]{{66, 37}}, new int[][]{{126, 37}}),
        CASCADE("cascade_controller", "Enrichment Cascade", 3, 4, 0x5AD8FF, "machine_port", new int[][]{{66, 37}}, new int[][]{{126, 26}, {126, 48}}),
        FOUNDRY("foundry_controller", "Arc Foundry", 5, 4, 0xFF8A2A, "machine_port", new int[][]{{66, 26}, {66, 48}}, new int[][]{{126, 37}}),
        FUSION("fusion_controller", "Fusion Reactor", 7, 3, 0xC77DFF, "turbine_power_port", new int[][]{{66, 37}}, new int[][]{}),
        // les quatre usines du 2026-12-29 : recettes dans UraniumFactory
        ORE("ore_plant_controller", "Ore Processing Plant", 5, 3, 0xFFB03A, "machine_port", new int[][]{{48, 16}, {48, 34}, {48, 52}}, new int[][]{{126, 16}, {126, 34}, {126, 52}}),
        REFINERY("refinery_controller", "Oil Refinery", 5, 7, 0xFF9A2A, "machine_port", new int[][]{{56, 26}, {56, 48}}, new int[][]{{126, 16}, {126, 34}, {126, 52}}),
        ACCELERATOR("accelerator_controller", "Particle Accelerator", 9, 3, 0xC77DFF, "machine_port", new int[][]{{56, 26}, {56, 48}}, new int[][]{{132, 37}}),
        ARMS("arms_factory_controller", "Arms Factory", 7, 3, 0xFF6A3A, "machine_port", new int[][]{{30, 16}, {48, 16}, {30, 34}, {48, 34}, {30, 52}, {48, 52}}, new int[][]{{126, 34}, {126, 52}}),
        GATE("wasteland_gate", "Wasteland Gate", 7, 8, 0xA8FF3A, "gate_frame", new int[][]{}, new int[][]{}); // la porte du Wasteland : UraniumGate

        final String id, title, port;
        final int width, height, color;
        final int[][] in, out;
        Kind(String id, String title, int width, int height, int color, String port, int[][] in, int[][] out) { this.id = id; this.title = title; this.width = width; this.height = height; this.color = color; this.port = port; this.in = in; this.out = out; }

        int depth() { return switch (this) { case FUSION, ORE -> 7; case REFINERY, ARMS -> 5; case ACCELERATOR -> 9; case GATE -> 1; default -> 3; }; }
        /** Hauteur du milieu, au-dessus du controleur. */
        int mid() { return big() ? (height - 3) / 2 : 0; }
        /** Devient un seul grand modele une fois construite. */
        boolean big() { return ordinal() >= FUSION.ordinal(); }
        /** Une usine : recettes dans UraniumFactory. */
        boolean plant() { return ordinal() > FUSION.ordinal() && this != GATE; }
        String casing() { return this == GATE ? "gate_frame" : this == FUSION || this == ACCELERATOR ? "fusion_casing" : "industrial_casing"; }
        boolean shell(String has) { return has.equals(casing()) || has.equals("turbine_glass") || has.equals(port) || this == FUSION && (has.equals("machine_port") || has.equals("turbine_condenser")); }

        static Kind of(String id) { for (Kind k : values()) if (k.id.equals(id)) return k; return null; }

        /** Bloc voulu : i vers l'arriere, r vers la droite, u vers le haut, depuis le controleur. « shell » : carter, vitre ou port ; « any » : n'importe quoi. */
        String want(int i, int r, int u) {
            if (this == GATE) return u < 0 ? "any" : u == 0 || u == 6 || Math.abs(r) == 3 ? "gate_frame" : ""; // u = -1 : le sol
            if (this == FUSION) {
                int a = Math.abs(r), b = Math.abs(i - 3), d = Math.max(a, b);
                if (a == 3 && b == 3) return "any"; // les quatre coins sont coupes
                return d == 3 ? "shell" : u == 0 ? d == 2 ? "" : "fusion_magnet" : d == 2 ? "fusion_magnet" : "shell";
            }
            if (this == ORE) return i > 0 && i < 6 && u == 0 && Math.abs(r) < 2 ? r == 0 ? "crusher_drum" : "" : "shell";
            if (this == REFINERY) return Math.abs(r) == 2 && i % 4 == 0 ? "any" : u < 0 || u > 4 || Math.abs(r) == 2 || i % 4 == 0 ? "shell" : r == 0 && i == 2 ? "refinery_tray" : "";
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
        Direction f = facing(l.getBlockState(c));
        int side = k.width / 2;
        for (int u = -1; u < k.height - 1; u++) for (int i = 0; i < k.depth(); i++) for (int r = -side; r <= side; r++) {
            if (i == 0 && u == 0 && r == 0) continue;
            BlockPos p = part(c, f, i, r, u);
            if (!l.isLoaded(p)) { m.missing.merge("chunk", 1, Integer::sum); continue; }
            String want = k.want(i, r, u), has = path(UraniumStructures.real(l, p));
            boolean ok = want.equals("any") || (want.isEmpty() ? UraniumStructures.real(l, p).isAir() : want.equals("shell") ? k.shell(has) : want.equals(has));
            if (ok) { if (has.equals(k.port)) m.ports.add(p); else if (k == Kind.FUSION && has.equals("machine_port")) m.inlets.add(p); else if (k == Kind.FUSION && has.equals("turbine_condenser")) m.coolers.add(p); continue; }
            m.missing.merge(want.isEmpty() ? "empty" : want.equals("shell") ? k.casing() : want, 1, Integer::sum);
            if (m.at == null) m.at = p;
        }
        if (m.missing.isEmpty()) { // tout est la, mais il faut un port a la place d'un carter
            if (k == Kind.FUSION && m.inlets.isEmpty()) m.missing.put("machine_port", 0);
            if (k == Kind.FUSION && m.coolers.isEmpty()) m.missing.put("turbine_condenser", 0);
            if (m.ports.isEmpty()) m.missing.put(k.port, 0);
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
        if (k.big()) { if (formed) UraniumStructures.close(l, k.id, c, part(c, f, k.depth() / 2, 0, k.mid()), f, 0); else if (was || first) UraniumStructures.open(l, c); }
        m.taps.clear();
        if (formed && k == Kind.FUSION) taps(l, c, f, k, m);
    }

    /** Une fois fermee, la fusion cache ses condenseurs : un tuyau ou une pompe contre n'importe quel cote compte donc aussi (2026-12-29). */
    private static void taps(ServerLevel l, BlockPos c, Direction f, Kind k, Machine m) {
        for (int u = -1; u < k.height - 1; u++) for (int i = 0; i < k.depth(); i++) for (int r = -k.width / 2; r <= k.width / 2; r++) {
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
    static Vec center(BlockPos c, Direction f, Kind k) { BlockPos p = part(c, f, k.depth() / 2, 0, 0); return new Vec(p.getX() + 0.5, p.getY() + (k.height - 2) / 2.0, p.getZ() + 0.5); }

    /** Appele par UraniumReactor.tick, une fois par tick et par monde. */
    static void tick(ServerLevel l) {
        for (Kind k : Kind.values()) for (BlockPos p : live(l, k.id)) {
            Machine m = machine(l, p);
            long now = l.getGameTime();
            if (now - m.checked >= 20 || now < m.checked) { m.checked = now; check(l, p, k, m); }
            m.rate = 0;
            if (m.formed && l.getBlockEntity(p) instanceof Container inv) run(l, p, k, m, inv, data(l, p), now);
            if (k == Kind.GATE) UraniumGate.tick(l, p, m.formed, now);
            if (m.formed && k.plant() && now % 10 == 0) { Direction f = facing(l.getBlockState(p)); UraniumStructures.power(l, k.id, part(p, f, k.depth() / 2, 0, k.mid()), f, m.rate > 0 ? 2 : 0); }
        }
        for (BlockPos p : live(l, "machine_port")) if (l.getBlockEntity(p) != null) UraniumGrid.acceptCables(l.getBlockEntity(p));
        Map<BlockPos, Machine> known = ALL.get(l);
        if (known != null && l.getGameTime() % 20 == 0) known.keySet().removeIf(p -> l.isLoaded(p) && Kind.of(path(l.getBlockState(p))) == null);
    }

    // ================================================================== fonctionnement
    /** « mbLeft » : ticks restants, « mbTotal » : duree, « mbFe » : FE/t, « mbOut » : produit attendu. Garde dans l'entite de bloc. */
    private static void run(ServerLevel l, BlockPos c, Kind k, Machine m, Container inv, CompoundTag d, long now) {
        if (k == Kind.FUSION) { fusion(l, c, m, inv, d, now); return; }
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

    /** « fuCharge » : FE d'allumage, « fuHeat » : chaleur en %, « fuRest » : repos apres surchauffe, « fuOff » : arrete par le joueur, « mbLeft » : ticks du lingot en cours. */
    private static void fusion(ServerLevel l, BlockPos c, Machine m, Container inv, CompoundTag d, long now) {
        double heat = d.getDoubleOr("fuHeat", 0), cool = FU_BASE;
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
        if (heat > 2) for (BlockPos p : m.coolers) {
            CompoundTag w = data(l, p);
            if (w == null || w.getDoubleOr("rcWater", 0) < FU_WATER) continue;
            w.putDouble("rcWater", w.getDoubleOr("rcWater", 0) - FU_WATER);
            cool += FU_COOL;
        }
        if (rest > 0 || !fuel || d.getBooleanOr("fuOff", false) || l.hasNeighborSignal(c)) charge = Math.max(0, charge - FU_IGNITE / 200); // le plasma retombe en dix secondes
        else if (charge < FU_IGNITE) {
            int got = move(handlers(l, m.inlets), Math.min(20000, FU_IGNITE - charge), false);
            charge += got;
            m.rate = got;
            if (got > 0 && charge >= FU_IGNITE) sound(l, c, "minecraft:entity.warden.sonic_boom", SoundSource.BLOCKS, 1.5f, 0.6f);
        } else if (room(l, m) >= FU_FE) { // sorties pleines : le plasma attend, rien n'est perdu
            if (left <= 0) { inv.getItem(0).shrink(1); left = FU_BURN; }
            left--;
            m.rate = move(l, m, FU_FE, true);
            heat += FU_HEAT;
            burning = true;
        }
        heat = Mth.clamp(heat - cool, 0, 100);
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
    private static List<EnergyHandler> handlers(ServerLevel l, List<BlockPos> at) { List<EnergyHandler> o = new ArrayList<>(); for (BlockPos p : at) { EnergyHandler h = l.isLoaded(p) ? UraniumGrid.energy(l, p, null) : null; if (h != null) o.add(h); } return o; }
    static long stored(ServerLevel l, Machine m) { long n = 0; for (EnergyHandler h : handlers(l, m)) n += h.getAmountAsLong(); return n; }
    static long room(ServerLevel l, Machine m) { long n = 0; for (EnergyHandler h : handlers(l, m)) n += h.getCapacityAsLong() - h.getAmountAsLong(); return n; }

    private static int move(ServerLevel l, Machine m, int fe, boolean in) { return move(handlers(l, m), fe, in); }
    private static int move(List<EnergyHandler> to, int fe, boolean in) {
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
        if (m.formed && k == Kind.GATE) { UraniumGate.use(p, l, at); return; }
        if (m.formed) { p.openMenu(new SimpleMenuProvider((id, inv, who) -> new Menu(id, inv, at), Component.literal(k.title)), b -> b.writeBlockPos(at)); return; }
        for (Component s : report(k, m)) p.sendSystemMessage(s);
        if (m.at != null) UraniumReactor.mark(l, p, m.at);
    }

    /** Ce qui manque, en clair. */
    static List<Component> report(Kind k, Machine m) {
        List<Component> out = new ArrayList<>();
        out.add(Component.literal(k.title + " (" + k.width + " wide, " + (k == Kind.GATE ? 7 : k.height) + " high, " + k.depth() + " deep) is not complete:").withStyle(ChatFormatting.GOLD));
        m.missing.forEach((id, n) -> out.add(Component.literal(id.equals("chunk") ? " - " + n + " block(s) too far away" : id.equals("empty") ? " - clear " + n + (k == Kind.GATE ? " block(s) in the opening" : k == Kind.FUSION ? " block(s) in the plasma ring" : k.plant() ? " block(s) inside" : " block(s) under the electrodes") : n == 0 ? " - swap one casing for a " : " - " + n + " x ")
                .append(id.equals("chunk") || id.equals("empty") ? Component.empty() : new ItemStack(item(id)).getHoverName()).withStyle(ChatFormatting.YELLOW)));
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
        /** progression en milliemes, FE stockes / 10, capacite / 10, FE par tick, formee, secondes restantes ; fusion : chaleur, etat (0 arret, 1 allumage, 2 marche, 3 repos) */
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
            for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, 84 + r * 18));
            for (int c = 0; c < 9; c++) addSlot(new Slot(inv, c, 8 + c * 18, 142));
            info = !(level instanceof ServerLevel l) ? new SimpleContainerData(10) : new ContainerData() {
                @Override public int get(int i) {
                    Machine m = machine(l, pos);
                    CompoundTag d = data(l, pos);
                    int left = d == null ? 0 : d.getIntOr("mbLeft", 0), total = d == null ? 1 : Math.max(1, d.getIntOr("mbTotal", 1));
                    return switch (i) { case 9 -> kind == Kind.FUSION ? (int) (100 * water(l, m.coolers)) : 0; case 8 -> d == null || !d.getBooleanOr("faChosen", false) ? -1 : d.getIntOr("faPick", 0); case 0 -> kind == Kind.FUSION && state(d) < 2 ? (int) (1000L * d.getIntOr("fuCharge", 0) / FU_IGNITE) : left <= 0 ? 0 : 1000 - left * 1000 / total; case 1 -> (int) Math.min(32000, stored(l, m) / 10); case 2 -> (int) Math.min(32000, (stored(l, m) + room(l, m)) / 10); case 3 -> m.rate; case 4 -> m.formed ? 1 : 0; case 6 -> d == null ? 0 : (int) d.getDoubleOr("fuHeat", 0); case 7 -> state(d); default -> Math.min(32000, left / 20); };
                }
                @Override public void set(int i, int v) {}
                @Override public int getCount() { return 10; }
            };
            addDataSlots(info);
        }

        private static int state(CompoundTag d) { return d == null || d.getBooleanOr("fuOff", false) ? 0 : d.getIntOr("fuRest", 0) > 0 ? 3 : d.getIntOr("fuCharge", 0) >= FU_IGNITE ? 2 : 1; }

        /** Bouton marche / arret de la fusion. */
        @Override public boolean clickMenuButton(Player p, int id) {
            if (kind == Kind.ARMS) { CompoundTag q = level instanceof ServerLevel l ? data(l, pos) : null; return q != null && p instanceof ServerPlayer sp && id > 0 && id < 5 && UraniumFactory.choose(sp, q, id); }
            CompoundTag d = kind == Kind.FUSION && level instanceof ServerLevel l ? data(l, pos) : null;
            if (d == null) return false;
            d.putBoolean("fuOff", !d.getBooleanOr("fuOff", false));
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
        public static void screens(RegisterMenuScreensEvent e) { e.register(MENU, Screen::new); }

        /** Meme cadre que les autres machines : fond gris, panneau rc_m_*, barre FE a 21 images, fleche a 9 images. */
        static final class Screen extends AbstractContainerScreen<Menu> {
            static final int TEXT = 0xFFC9D3DA, GREY = 0xFF8A939C;
            Screen(Menu m, Inventory inv, Component title) { super(m, inv, title, 176, 166); }

            @Override
            protected void init() {
                super.init();
                list = UraniumFactory.shows(menu.kind);
                if (!list.isEmpty()) addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("?"), b -> shown = !shown).bounds(leftPos + 160, topPos + 3, 12, 12).tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal(UraniumFactory.how(menu.kind)))).build());
                if (menu.kind == Kind.FUSION) addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("On / Off"), b -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, 0)).bounds(leftPos + 122, topPos + 34, 46, 16).build());
                if (menu.kind == Kind.ARMS) { int[] id = {3, 1, 2, 4}, x = {84, 98, 132, 146}; String[] s = {"\u00ab", "\u2039", "\u203a", "\u00bb"}; for (int i = 0; i < 4; i++) { int n = id[i]; addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal(s[i]), b -> minecraft.gameMode.handleInventoryButtonClick(menu.containerId, n)).bounds(leftPos + x[i], topPos + 14, 13, 14).build()); } }
            }

            // la liste de ce que la machine sait faire, a droite (2026-12-29)
            private static boolean shown = true;
            private int scroll;
            private List<UraniumFactory.Show> list = List.of();
            private static final int LW = 74, ROW = 20, ROWS = 7;
            private int lx() { return leftPos + 178; }
            private boolean onList(double mx, double my) { return shown && !list.isEmpty() && mx >= lx() && mx < lx() + LW && my >= topPos + 14 && my < topPos + 14 + ROWS * ROW; }
            @Override public boolean mouseScrolled(double mx, double my, double dx, double dy) { if (!onList(mx, my)) return super.mouseScrolled(mx, my, dx, dy); scroll = Mth.clamp(scroll - (int) Math.signum(dy), 0, Math.max(0, list.size() - ROWS)); return true; }

            private void recipes(GuiGraphicsExtractor g, int mx, int my) {
                if (!shown || list.isEmpty()) return;
                int x = lx(), y = topPos;
                g.fill(x, y, x + LW, y + 18 + ROWS * ROW, 0xFF161A1F);
                g.outline(x, y, LW, 18 + ROWS * ROW, 0xFF3A444E);
                g.fill(x + 1, y + 12, x + LW - 1, y + 13, 0xFF000000 | menu.kind.color);
                g.text(font, "Makes", x + 5, y + 3, TEXT, false);
                String n = list.size() > ROWS ? (scroll + 1) + "-" + Math.min(list.size(), scroll + ROWS) + "/" + list.size() : "";
                g.text(font, n, x + LW - 5 - font.width(n), y + 3, GREY, false);
                for (int i = 0; i < ROWS && i + scroll < list.size(); i++) {
                    UraniumFactory.Show s = list.get(i + scroll);
                    int q = y + 15 + i * ROW;
                    boolean over = mx >= x && mx < x + LW && my >= q && my < q + ROW;
                    if (over) g.fill(x + 1, q, x + LW - 1, q + ROW, 0xFF26303A);
                    for (int k = 0; k < s.in().size() && k < 2; k++) { g.item(s.in().get(k), x + 3 + k * 18, q + 2); g.itemDecorations(font, s.in().get(k), x + 3 + k * 18, q + 2); }
                    int ax = x + 41;
                    g.fill(ax, q + 9, ax + 7, q + 11, GREY);
                    for (int k = 0; k < 3; k++) g.fill(ax + 7 + k, q + 7 + k, ax + 8 + k, q + 13 - k, GREY);
                    if (!s.out().isEmpty()) { g.item(s.out(), x + 54, q + 2); g.itemDecorations(font, s.out(), x + 54, q + 2); } else g.text(font, "FE", x + 56, q + 6, 0xFFFFD24A, false);
                    if (over) g.setComponentTooltipForNextFrame(font, s.tip(), mx, my);
                }
            }

            private static Identifier tex(String n) { return UraniumReactor.id("textures/screens/" + n + ".png"); }

            @Override
            public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float partial) {
                super.extractBackground(g, mx, my, partial);
                int fe = 20 * menu.info.get(1) / Math.max(1, menu.info.get(2)), step = 8 * menu.info.get(0) / 1000;
                g.blit(RenderPipelines.GUI_TEXTURED, tex("crushergui"), leftPos, topPos, 0, 0, 176, 166, 176, 166);
                g.blit(RenderPipelines.GUI_TEXTURED, tex("rc_m_" + menu.kind.name().toLowerCase(java.util.Locale.ROOT)), leftPos - 1, topPos, 0, 0, 176, 176, 176, 176);
                g.blit(RenderPipelines.GUI_TEXTURED, tex("rc_bar_energy"), leftPos + 7, topPos + 20, 0, fe * 50, 50, 50, 50, 1050);
                g.blit(RenderPipelines.GUI_TEXTURED, tex("rc_arrow"), leftPos + 85, topPos + 28, 0, step * 38, 38, 38, 38, 342);
            }

            @Override
            protected void extractLabels(GuiGraphicsExtractor g, int mx, int my) {
                g.text(font, menu.kind.title.toUpperCase(java.util.Locale.ROOT), 7, 5, TEXT, false);
                g.text(font, "FE", 8, 71, TEXT, false);
                if (menu.kind == Kind.FUSION) {
                    int st = menu.info.get(7), h = menu.info.get(6);
                    String s = menu.info.get(4) == 0 ? "Not complete" : st == 0 ? "Off" : menu.info.get(9) < 2 ? "No water: pipe it to any side" : st == 3 ? "Overheated, cooling" : st == 1 ? "Ignition " + menu.info.get(0) / 10 + "%" : menu.info.get(3) > 0 ? "+" + menu.info.get(3) + " FE/t" : "Storage full";
                    g.text(font, s, 168 - font.width(s), 70, st == 2 ? 0xFF000000 | menu.kind.color : GREY, false);
                    g.text(font, "Heat " + h + "%", 122, 22, h > 80 ? 0xFFFF5A3C : TEXT, false);
                    int w = menu.info.get(9);
                    g.text(font, "Water " + w + "%", 60, 60, w < 5 ? 0xFFFF5A3C : 0xFF5AB8FF, false);
                    return;
                }
                boolean on = menu.info.get(3) > 0, vault = menu.kind == Kind.VAULT;
                String s = menu.info.get(4) == 0 ? "Not complete" : on ? (vault ? "+" : "-") + menu.info.get(3) + " FE/t" : menu.info.get(0) > 0 ? (vault ? "Storage full" : "No power") : menu.kind == Kind.ARMS && menu.info.get(8) < 0 ? "Choose a recipe" : !list.isEmpty() ? java.util.stream.IntStream.range(0, menu.kind.in.length).anyMatch(i -> menu.slots.get(i).hasItem()) ? "Not enough, see the list" : "Empty, see the list" : "Idle";
                if (menu.info.get(5) > 0) s += "  " + menu.info.get(5) / 60 + ":" + String.format("%02d", menu.info.get(5) % 60);
                g.text(font, s, 168 - font.width(s), 70, on ? 0xFF000000 | menu.kind.color : GREY, false);
            }

            @Override
            public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float partial) {
                super.extractRenderState(g, mx, my, partial);
                recipes(g, mx, my);
                if (menu.kind == Kind.ARMS) { // la recette choisie, et ce qu'elle demande
                    int n = menu.info.get(8), x = leftPos + 114, y = topPos + 13;
                    if (n >= 0) g.item(new ItemStack(UraniumArmory.item(UraniumArmory.RECIPES.get(n % UraniumArmory.RECIPES.size()).item())), x, y);
                    if (mx >= x && mx < x + 16 && my >= y && my < y + 16) g.setComponentTooltipForNextFrame(font, n < 0 ? List.of(Component.literal("Choose what to make with the arrows.")) : UraniumFactory.tip(n), mx, my);
                }
                if (mx >= leftPos + 7 && mx < leftPos + 22 && my >= topPos + 20 && my < topPos + 70) g.setTooltipForNextFrame(font, Component.literal(menu.info.get(1) * 10 + " / " + menu.info.get(2) * 10 + " FE"), mx, my);
            }
        }
    }

    private UraniumMultiblocks() {}
}
