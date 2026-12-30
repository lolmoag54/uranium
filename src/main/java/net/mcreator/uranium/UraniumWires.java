package net.mcreator.uranium;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import org.jspecify.annotations.Nullable;

/**
 * Electricite par cables tendus entre des bornes (2026-12-29, demande de Frivolus, d'apres le jeu de Create: Power Grid ; code, modeles, textures et sons sont a nous).
 * Code personnalise verrouille. Modeles, textures et recettes : tools/atelier/electricite.js. Calcul : UraniumCircuit. Dessin et ecrans : UraniumWiresClient.
 *
 * Depuis ce jour, tout le mod passe par la : les anciens blocs « cable » ne portent plus rien (ils se recyclent en fil). Une machine a une borne sur le dessus ; on y tend un fil.
 *
 * Unites : 10 W = 1 FE par tick. 120 V et 1 A = 12 FE/t ; 2 400 V et 1 A = 240 FE/t. Une ligne perd R x I x I : a puissance egale, la haute tension perd 400 fois moins.
 *
 * AJOUTER
 *  - un rang de cable : une ligne dans Wire, une ligne dans WIRES de tools/atelier/electricite.js (icone et couleur), une recette, un noeud dans UraniumTechTree.
 *  - une machine : rien a faire si elle accepte des FE, elle est en basse tension. Autre tension, generateur, batterie : une ligne dans SPECS.
 *  - un generateur qui pousse son energie : UraniumWires.offer(monde, bloc, fe) a chaque tick, et une ligne SOURCE dans SPECS. Un generateur calcule : une ligne dans MAKERS.
 *  - un transformateur : une ligne dans TRAFOS, son bloc dans register(...) et dans electricite.js.
 *  - une force mecanique (Create, un jour) : exposer SHAFT sur son bloc ; l'alternateur la prend par l'arriere.
 */
@EventBusSubscriber(modid = "uranium")
public final class UraniumWires {
    public static final String MODID = "uranium";
    /** Watts pour un FE par tick ; ticks entre deux calculs ; bornes par reseau, au plus. */
    static final double WATTS = 10;
    static final int EVERY = 10, MOST = 1500;
    /** Un objet de fil pour tant de blocs. */
    static final int PER_ITEM = 4;

    private UraniumWires() {}

    // ================================================================== ce qui existe : tensions, cables, appareils
    /** Une classe de tension : valeur nominale, et la plage dans laquelle un appareil marche. */
    public enum Volt {
        LOW("Low voltage", 120, 90, 132, 0xFFB84A), HIGH("High voltage", 2400, 1800, 2640, 0x6AC8FF);
        public final String title;
        public final double volts, low, high;
        public final int color;
        Volt(String title, double volts, double low, double high, int color) { this.title = title; this.volts = volts; this.low = low; this.high = high; this.color = color; }
    }

    /** Un rang de cable : tension admissible (V), courant maximal (A), portee (blocs), resistance (ohms par bloc), epaisseur (blocs), ligne de la texture. */
    public enum Wire {
        COPPER("copper_wire", "Copper Wire", 240, 40, 24, 0.008, 0.045f), HEAVY("heavy_wire", "Heavy Wire", 600, 160, 32, 0.002, 0.075f),
        HIGH("high_voltage_wire", "High Voltage Wire", 5000, 100, 64, 0.004, 0.06f), SUPER("superconducting_wire", "Superconducting Wire", 10000, 1000, 96, 0, 0.09f);
        public final String id, title;
        public final double volts, amps, reach, ohms;
        public final float thick;
        Wire(String id, String title, double volts, double amps, double reach, double ohms, float thick) { this.id = id; this.title = title; this.volts = volts; this.amps = amps; this.reach = reach; this.ohms = ohms; this.thick = thick; }
        static @Nullable Wire of(ItemStack s) { String id = UraniumWires.name(s); for (Wire w : values()) if (w.id.equals(id)) return w; return null; }
    }

    public enum Role { JUNCTION, LOAD, SOURCE, STORE, TRANSFORMER, BREAKER }

    /** Un bloc a bornes : role, tension, tension que ses bornes supportent, nombre de bornes, fils par borne. */
    public record Spec(Role role, Volt volt, double holds, int ends, int slots) {}
    /** Un transformateur : FE par tick au plus, rendement. */
    record Trafo(int rate, double yield) {}

    static final Map<String, Spec> SPECS = new HashMap<>();
    static final Map<String, Trafo> TRAFOS = Map.of("transformer", new Trafo(2_000, 0.96), "heavy_transformer", new Trafo(24_000, 0.98));
    /** Debit d'une batterie, en FE par tick. */
    static final int BATTERY = 480;
    /** Calibres du disjoncteur, en amperes. */
    static final int[] RATINGS = {15, 35, 90, 150, 400};

    static {
        spec(Role.SOURCE, Volt.LOW, "solarpanel", "windturbine", "coal_generator", "oil_generator", "alternator");
        spec(Role.SOURCE, Volt.HIGH, "turbine_power_port", "reactor", "downlink_pylon");
        spec(Role.LOAD, Volt.HIGH, "machine_port", "uplink_pylon", "power_distribution_unit");
        spec(Role.STORE, Volt.LOW, "grossebatterie");
        SPECS.put("wire_connector", new Spec(Role.JUNCTION, null, 600, 1, 8));
        SPECS.put("high_voltage_insulator", new Spec(Role.JUNCTION, null, 12000, 1, 8));
        SPECS.put("pole_crossarm", new Spec(Role.JUNCTION, null, 12000, 2, 6));
        SPECS.put("circuit_breaker", new Spec(Role.BREAKER, null, 12000, 2, 4));
        for (String t : TRAFOS.keySet()) SPECS.put(t, new Spec(Role.TRANSFORMER, null, 12000, 2, 4)); // borne 0 : basse, borne 1 : haute
    }
    private static void spec(Role r, Volt v, String... ids) { for (String id : ids) SPECS.put(id, new Spec(r, v, v == Volt.LOW ? 600 : 12000, 1, 4)); }
    private static final Spec MACHINE = new Spec(Role.LOAD, Volt.LOW, 600, 1, 4);

    /** Generateurs calcules ici : FE par tick en ce moment. */
    interface Maker { double fe(ServerLevel l, BlockPos p, BlockState s); }
    static final Map<String, Maker> MAKERS = Map.of("solarpanel", (l, p, s) -> solar(l, p), "windturbine", (l, p, s) -> UraniumWind.power(l, p), "alternator", UraniumWires::alternator);

    private static double solar(ServerLevel l, BlockPos p) { return !l.isBrightOutside() || !l.canSeeSky(p.above()) ? 0 : l.isThundering() && l.isRaining() ? 4 : l.isRaining() || l.isThundering() ? 8 : 16; }

    /** Une force mecanique, vue par l'alternateur. rpm : vitesse ; watts : puissance disponible ; draw : ce que l'alternateur prend. */
    public interface Shaft { double rpm(); double watts(); void draw(double watts); }
    public static final BlockCapability<Shaft, @Nullable Direction> SHAFT = BlockCapability.createSided(UraniumReactor.id("shaft"), Shaft.class);
    static final double ALTERNATOR = 80;

    /** Un arbre derriere lui, sinon l'eau qui coule contre lui : 15 FE/t par bloc d'eau courante, 60 au plus. */
    private static double alternator(ServerLevel l, BlockPos p, BlockState s) {
        Direction back = UraniumReactor.facing(s).getOpposite();
        Shaft h = l.getCapability(SHAFT, p.relative(back), back.getOpposite());
        double fe = 0;
        if (h != null) { fe = Math.min(ALTERNATOR, h.watts() / WATTS); h.draw(fe * WATTS); }
        else for (Direction d : Direction.values()) { var w = l.getFluidState(p.relative(d)); if (d != Direction.UP && !w.isEmpty() && !w.isSource() && w.is(net.minecraft.tags.FluidTags.WATER)) fe += 15; }
        fe = Math.min(fe, h != null ? ALTERNATOR : 60);
        if (s.getValue(ON) != fe > 0) l.setBlock(p, s.setValue(ON, fe > 0), 2);
        return fe;
    }

    // ================================================================== bornes et fils
    static String name(ItemStack s) { Identifier id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()); return id.getNamespace().equals(MODID) ? id.getPath() : ""; }

    /** Une borne : un bloc, et laquelle de ses bornes. */
    public record Node(BlockPos pos, int end) {}

    /** Un fil tendu. touchA, touchB : les blocs touches (une piece de reacteur, dont la borne est le pupitre). */
    static final class Link {
        int id, items;
        Wire type;
        Node a, b;
        BlockPos touchA, touchB;
        Vec3 from, to;
        float sag;
        double heat, amps, volts;
        double length() { return from.distanceTo(to); }
        double ohms() { return type.ohms * length(); }
    }

    /** Le point k (0 a 1) d'un fil qui pend. Le client dessine la meme courbe. */
    static Vec3 curve(Vec3 a, Vec3 b, float sag, double k) { return a.lerp(b, k).add(0, -4 * sag * k * (1 - k), 0); }

    /** Le bloc qui porte vraiment la borne : une piece du reacteur vaut son pupitre, une piece d'usine vaut son port d'energie. */
    static BlockPos owner(Level l, BlockPos p) {
        if (!(l.getBlockEntity(p) instanceof UraniumStructures.PartEntity e) || e.home == null) return p;
        if (e.id.equals(UraniumStructures.FISSION)) return e.home;
        UraniumMultiblocks.Kind k = UraniumStructures.kind(e.id);
        if (k != null && k.plant() && l instanceof ServerLevel s && s.isLoaded(e.home)) { List<BlockPos> ports = UraniumMultiblocks.machine(s, e.home).ports; if (!ports.isEmpty()) return ports.getFirst(); if (k.work()) return e.home; }
        return p;
    }

    /** Ce que ce bloc est pour le reseau, ou null s'il n'a pas de borne. */
    static @Nullable Spec spec(Level l, BlockPos p) {
        BlockState s = l.getBlockState(p);
        Identifier id = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock());
        if (l.getBlockEntity(p) instanceof UraniumStructures.PartEntity) return SPECS.get(UraniumGrid.path(UraniumStructures.real(l, p))); // le port d'une usine, fondu dans sa structure
        if (id.getNamespace().equals(MODID) && SPECS.containsKey(id.getPath())) return SPECS.get(id.getPath());
        if (UraniumGrid.isCable(s) || !s.hasBlockEntity()) return null;
        BlockEntity be = l.getBlockEntity(p);
        if (be == null) return null;
        if (id.getNamespace().equals(MODID)) { var pd = be.getPersistentData(); boolean ok = false; for (Direction d : Direction.values()) ok |= pd.getBooleanOr(UraniumGrid.flag(d), false); if (!ok) return null; }
        EnergyHandler h = handler(l, p);
        return h != null && h.getCapacityAsLong() > 0 ? MACHINE : null;
    }

    static @Nullable EnergyHandler handler(Level l, BlockPos p) {
        EnergyHandler h = UraniumGrid.energy(l, p, null);
        for (Direction d : Direction.values()) if (h == null) h = UraniumGrid.energy(l, p, d);
        return h;
    }

    private static Vec3 spin(double x, double y, double z, Direction f) { // le modele regarde le nord
        x -= 0.5; z -= 0.5;
        return switch (f) { case EAST -> new Vec3(0.5 - z, y, 0.5 + x); case SOUTH -> new Vec3(0.5 - x, y, 0.5 - z); case WEST -> new Vec3(0.5 + z, y, 0.5 - x); default -> new Vec3(0.5 + x, y, 0.5 + z); };
    }

    /** Ou le fil s'attache, dans le monde. */
    static Vec3 point(Level l, Node n, BlockPos touch, Vec3 hit) {
        BlockState s = l.getBlockState(n.pos);
        Vec3 o = Vec3.atLowerCornerOf(n.pos);
        Direction f = UraniumReactor.facing(s);
        double side = n.end == 0 ? -1 : 1;
        switch (UraniumGrid.path(s)) {
            case "wire_connector", "high_voltage_insulator" -> { double far = UraniumGrid.path(s).startsWith("wire") ? 0.02 : 0.36; return o.add(0.5, 0.5, 0.5).add(f.getStepX() * far, f.getStepY() * far, f.getStepZ() * far); }
            case "pole_crossarm" -> { return o.add(spin(0.5 + side * 0.72, 0.86, 0.5, f)); }
            case "circuit_breaker" -> { return o.add(spin(0.5 + side * 0.22, 1.0, 0.62, f)); }
            case "transformer", "heavy_transformer" -> { return o.add(spin(0.5 + side * 0.25, n.end == 0 ? 1.08 : 1.42, 0.5, f)); }
            case "alternator" -> { return o.add(spin(0.5, 1.02, 0.62, f)); }
            case "windturbine" -> { return o.add(spin(0.5, 0.62, 0.06, f)); } // la petite porte du socle
            case "solarpanel" -> { return o.add(spin(0.275, 0.3, 0.06, f)); } // le coffret jaune, sous le panneau
            default -> { }
        }
        if (!touch.equals(n.pos)) return hit;
        if (UraniumGrid.path(s).endsWith("_port") || full(l, n.pos.above())) { // dans un mur : la borne va sur la face cliquee, sinon sur la premiere face libre
            Vec3 c = Vec3.atCenterOf(n.pos), q = hit.subtract(c);
            Direction d = Direction.getApproximateNearest(q.x, q.y, q.z);
            if (q.lengthSqr() > 3 || full(l, n.pos.relative(d))) for (Direction x : new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST, Direction.UP, Direction.DOWN}) if (!full(l, n.pos.relative(x))) { d = x; break; }
            return c.add(d.getStepX() * 0.56, d.getStepY() * 0.56, d.getStepZ() * 0.56);
        }
        VoxelShape v = s.getShape(l, n.pos);
        return o.add(0.5, (v.isEmpty() ? 1 : v.max(Direction.Axis.Y)) + 0.09, 0.5);
    }

    private static boolean full(Level l, BlockPos p) { return l.getBlockState(p).isCollisionShapeFullBlock(l, p) || l.getBlockEntity(p) instanceof UraniumStructures.PartEntity; }

    /** Distance vue de dessus : viser le bas d'un transformateur, cote haute tension, choisit bien la borne haute. */
    private static double flat(Vec3 a, Vec3 b) { return (a.x - b.x) * (a.x - b.x) + (a.z - b.z) * (a.z - b.z); }

    /** La borne la plus proche de l'endroit clique. */
    static Node node(Level l, BlockPos owner, Spec s, Vec3 hit) {
        int best = 0;
        for (int i = 1; i < s.ends; i++) if (flat(point(l, new Node(owner, i), owner, hit), hit) < flat(point(l, new Node(owner, best), owner, hit), hit)) best = i;
        return new Node(owner.immutable(), best);
    }

    // ================================================================== sauvegarde : les fils et la reserve des transformateurs, avec le monde
    static final class Grid extends SavedData {
        static final SavedDataType<Grid> TYPE = new SavedDataType<>(UraniumReactor.id("wires"), l -> new Grid(new CompoundTag()), l -> CompoundTag.CODEC.xmap(Grid::new, Grid::tag));
        final Map<Integer, Link> links = new LinkedHashMap<>();
        final Map<BlockPos, Double> reserve = new HashMap<>();
        int next = 1;
        // --- rien de ce qui suit n'est sauvegarde
        List<Net> nets = List.of();
        final Map<Node, Device> devices = new HashMap<>();
        boolean dirty = true, check;

        Grid(CompoundTag t) {
            for (var x : t.getListOrEmpty("wires")) if (x instanceof CompoundTag c) {
                Wire w = null;
                for (Wire q : Wire.values()) if (q.id.equals(c.getStringOr("type", ""))) w = q;
                if (w == null) continue; // un rang retire du mod
                Link k = new Link();
                k.type = w;
                k.id = next++;
                k.items = c.getIntOr("items", 1);
                k.a = new Node(BlockPos.of(c.getLongOr("a", 0)), c.getIntOr("ae", 0));
                k.b = new Node(BlockPos.of(c.getLongOr("b", 0)), c.getIntOr("be", 0));
                k.touchA = BlockPos.of(c.getLongOr("ta", k.a.pos.asLong()));
                k.touchB = BlockPos.of(c.getLongOr("tb", k.b.pos.asLong()));
                k.from = new Vec3(c.getDoubleOr("x0", 0), c.getDoubleOr("y0", 0), c.getDoubleOr("z0", 0));
                k.to = new Vec3(c.getDoubleOr("x1", 0), c.getDoubleOr("y1", 0), c.getDoubleOr("z1", 0));
                k.sag = c.getFloatOr("sag", 0.3f);
                k.heat = c.getDoubleOr("heat", 0);
                links.put(k.id, k);
            }
            for (var x : t.getListOrEmpty("trafos")) if (x instanceof CompoundTag c) reserve.put(BlockPos.of(c.getLongOr("at", 0)), c.getDoubleOr("fe", 0));
        }

        CompoundTag tag() {
            CompoundTag t = new CompoundTag();
            ListTag w = new ListTag(), r = new ListTag();
            for (Link k : links.values()) {
                CompoundTag c = new CompoundTag();
                c.putString("type", k.type.id);
                c.putInt("items", k.items);
                c.putLong("a", k.a.pos.asLong()); c.putInt("ae", k.a.end);
                c.putLong("b", k.b.pos.asLong()); c.putInt("be", k.b.end);
                c.putLong("ta", k.touchA.asLong()); c.putLong("tb", k.touchB.asLong());
                c.putDouble("x0", k.from.x); c.putDouble("y0", k.from.y); c.putDouble("z0", k.from.z);
                c.putDouble("x1", k.to.x); c.putDouble("y1", k.to.y); c.putDouble("z1", k.to.z);
                c.putFloat("sag", k.sag);
                c.putDouble("heat", k.heat);
                w.add(c);
            }
            reserve.forEach((p, fe) -> { CompoundTag c = new CompoundTag(); c.putLong("at", p.asLong()); c.putDouble("fe", fe); r.add(c); });
            t.put("wires", w);
            t.put("trafos", r);
            return t;
        }

        int count(Node n) { int k = 0; for (Link w : links.values()) if (w.a.equals(n) || w.b.equals(n)) k++; return k; }
        Device device(Node n) { return devices.computeIfAbsent(n, k -> new Device()); }
        @Nullable Net net(Node n) { for (Net x : nets) if (x.index.containsKey(n)) return x; return null; }
    }

    static Grid grid(ServerLevel l) { return l.getDataStorage().computeIfAbsent(Grid.TYPE); }

    /** Ce qu'on suit pour une borne : ce qu'elle donne ou recoit, et ce que l'appareil consomme vraiment. */
    static final class Device {
        /** FE par tick decides au dernier calcul ; carry : la part de FE pas encore entiere ; credit : ce qu'un generateur a encore le droit de verser. */
        double in, out, carry, credit, used, given, volts, amps, supply;
        long amount = -1;
        int[] offers = new int[EVERY];
        long offerAt = -1;
        Spec spec;
        BlockPos pos;
        UraniumCircuit.State state = UraniumCircuit.State.NO_POWER;
        boolean tripped, away;
        int hot;
    }

    static final class Net {
        final Map<Node, Integer> index = new LinkedHashMap<>();
        final List<Link> links = new ArrayList<>();
        /** Energie en transit : ce que les sources ont verse et que les appareils n'ont pas encore pris. Rien n'est cree ni perdu, sauf les pertes. */
        double pool, volts, given, want, got, lost, share = 1;
    }

    // ================================================================== les generateurs du mod versent ici (UraniumGrid.feed)
    /** Un generateur propose « fe » pour ce tick ; renvoie ce que le reseau prend. */
    static int offer(ServerLevel l, BlockPos p, int fe) {
        Grid g = grid(l);
        Device d = g.devices.get(new Node(p, 0));
        if (d == null) return 0; // aucun fil
        long now = l.getGameTime();
        if (d.offerAt != now) { d.offerAt = now; d.offers[(int) Math.floorMod(now, (long) EVERY)] = 0; }
        d.offers[(int) Math.floorMod(now, (long) EVERY)] += Math.max(0, fe);
        int n = (int) Math.min(fe, d.credit);
        Net x = n <= 0 ? null : g.net(new Node(p, 0));
        if (x == null) return 0;
        d.credit -= n;
        x.pool += n;
        return n;
    }

    // ================================================================== chaque tick
    @SubscribeEvent
    public static void tick(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        Grid g = grid(l);
        long now = l.getGameTime();
        if (now % EVERY == 0) hints(l, g);
        if (g.links.isEmpty() && g.nets.isEmpty()) return;
        if (g.check || now % 40 == 0) { g.check = false; verify(l, g); }
        if (g.dirty) { g.dirty = false; rebuild(l, g); for (Net n : g.nets) solve(l, g, n); }
        else if (now % EVERY == 0) { for (Net n : g.nets) solve(l, g, n); burn(l, g); live(l, g); }
        for (Net n : g.nets) deliver(l, g, n);
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent e) { HANDS.clear(); }

    @SubscribeEvent
    public static void broken(BreakBlockEvent e) { if (e.getLevel() instanceof ServerLevel l) grid(l).check = true; }

    /** Un bloc a disparu ou change : ses fils tombent. Les chunks decharges gardent les leurs. */
    private static void verify(ServerLevel l, Grid g) {
        for (Link k : new ArrayList<>(g.links.values())) if (!holds(l, k.a, k.touchA) || !holds(l, k.b, k.touchB)) drop(l, g, k, true);
        g.reserve.keySet().removeIf(p -> l.isLoaded(p) && !TRAFOS.containsKey(UraniumGrid.path(l.getBlockState(p))));
    }
    private static boolean holds(ServerLevel l, Node n, BlockPos touch) {
        if (!l.isLoaded(touch) || !l.isLoaded(n.pos)) return true;
        if (l.getBlockState(touch).isAir()) return false;
        Spec s = spec(l, n.pos);
        return s != null && n.end < s.ends;
    }

    /** Retire un fil ; ses objets tombent au milieu. */
    static void drop(ServerLevel l, Grid g, Link k, boolean items) {
        if (g.links.remove(k.id) == null) return;
        Vec3 m = curve(k.from, k.to, k.sag, 0.5);
        if (items && k.items > 0) Containers.dropItemStack(l, m.x, m.y, m.z, new ItemStack(item(k.type.id), k.items));
        g.dirty = true;
        g.setDirty();
        PacketDistributor.sendToPlayersInDimension(l, new Gone(new int[]{k.id}));
    }

    static Item item(String id) { return UraniumReactor.item(id); }

    /** Les reseaux : tout ce qui se tient par des fils, a travers les disjoncteurs aussi (leur ouverture est dans le calcul). */
    private static void rebuild(ServerLevel l, Grid g) {
        Map<Node, List<Link>> at = new HashMap<>();
        for (Link k : g.links.values()) { at.computeIfAbsent(k.a, x -> new ArrayList<>()).add(k); at.computeIfAbsent(k.b, x -> new ArrayList<>()).add(k); }
        double pool = 0;
        Map<Node, Net> was = new HashMap<>();
        for (Net n : g.nets) for (Node x : n.index.keySet()) was.put(x, n);
        List<Net> out = new ArrayList<>();
        Set<Node> seen = new HashSet<>();
        for (Node start : at.keySet()) {
            if (!seen.add(start)) continue;
            Net n = new Net();
            Set<Link> mine = new HashSet<>();
            ArrayDeque<Node> todo = new ArrayDeque<>(List.of(start));
            while (!todo.isEmpty()) {
                Node x = todo.poll();
                n.index.put(x, n.index.size());
                for (Link k : at.getOrDefault(x, List.of())) { if (mine.add(k)) n.links.add(k); Node o = k.a.equals(x) ? k.b : k.a; if (n.index.size() + todo.size() < MOST && seen.add(o)) todo.add(o); }
                if (l.isLoaded(x.pos) && UraniumGrid.path(l.getBlockState(x.pos)).equals("circuit_breaker")) { Node o = new Node(x.pos, 1 - x.end); if (at.containsKey(o) && seen.add(o)) todo.add(o); }
            }
            Net old = was.get(start);
            if (old != null) { n.pool = old.pool; old.pool = 0; }
            n.links.removeIf(k -> !n.index.containsKey(k.a) || !n.index.containsKey(k.b));
            out.add(n);
        }
        g.nets = out;
        g.devices.keySet().removeIf(x -> !at.containsKey(x));
        for (Node x : at.keySet()) g.device(x).pos = x.pos;
    }

    // ================================================================== le calcul, deux fois par seconde
    private static void solve(ServerLevel l, Grid g, Net n) {
        UraniumCircuit c = new UraniumCircuit(n.index.size());
        Map<Link, UraniumCircuit.Line> wires = new HashMap<>();
        for (Link k : n.links) { UraniumCircuit.Line w = new UraniumCircuit.Line(n.index.get(k.a), n.index.get(k.b), k.ohms()); c.lines.add(w); wires.put(k, w); }
        Map<Device, UraniumCircuit.Load> loads = new LinkedHashMap<>();
        Map<Device, UraniumCircuit.Source> sources = new LinkedHashMap<>();
        Map<Device, UraniumCircuit.Line> breakers = new LinkedHashMap<>();
        List<Device> stores = new ArrayList<>();
        double supply = 0, want = 0;
        for (Map.Entry<Node, Integer> e : n.index.entrySet()) {
            Node x = e.getKey();
            Device d = g.device(x);
            d.in = d.out = d.supply = 0;
            d.tripped = false;
            d.away = !l.isLoaded(x.pos);
            if (d.away) { d.amount = -1; continue; }
            d.spec = spec(l, x.pos);
            if (d.spec == null) { g.check = true; continue; }
            BlockState s = l.getBlockState(x.pos);
            int i = e.getValue();
            switch (d.spec.role) {
                case JUNCTION -> { }
                case BREAKER -> { if (x.end == 0 && s.getValue(ON) && !l.hasNeighborSignal(x.pos) && n.index.containsKey(new Node(x.pos, 1))) { UraniumCircuit.Line w = new UraniumCircuit.Line(i, n.index.get(new Node(x.pos, 1)), 0.0005); c.lines.add(w); breakers.put(d, w); } }
                case SOURCE -> {
                    Maker m = MAKERS.get(UraniumGrid.path(s));
                    d.supply = m != null ? m.fe(l, x.pos, s) : l.getGameTime() - d.offerAt > EVERY ? 0 : Arrays.stream(d.offers).min().orElse(0);
                    supply += source(c, sources, d, i, d.spec.volt.volts);
                }
                case STORE -> stores.add(d);
                case LOAD -> {
                    double w = wish(l, x.pos, d);
                    UraniumCircuit.Load o = new UraniumCircuit.Load(i, d.spec.volt.low, d.spec.volt.high, w * WATTS);
                    c.loads.add(o);
                    loads.put(d, o);
                    want += w;
                }
                case TRANSFORMER -> { // un cote consomme et remplit la reserve, l'autre la vide sous l'autre tension
                    Trafo t = TRAFOS.get(UraniumGrid.path(s));
                    boolean up = s.getValue(ON);
                    double have = g.reserve.getOrDefault(x.pos, 0.0), cap = t.rate * 40.0;
                    Volt side = x.end == 0 ? Volt.LOW : Volt.HIGH;
                    if (x.end == (up ? 0 : 1)) {
                        Device o2 = g.devices.get(new Node(x.pos, 1 - x.end)); // ce qui sort, plus un filet : il ne vide pas le reseau d'un coup
                        double w = Math.min(Math.min(t.rate, Math.max(0, cap - have) / (EVERY * 2)), (o2 == null ? 0 : o2.out / t.yield) + t.rate * 0.12);
                        UraniumCircuit.Load o = new UraniumCircuit.Load(i, side.low, side.high, w * WATTS);
                        c.loads.add(o);
                        loads.put(d, o);
                        want += w;
                    } else { d.supply = Math.min(t.rate, have / EVERY); supply += source(c, sources, d, i, side.volts); }
                }
            }
        }
        // les batteries : elles comblent le manque, ou prennent le surplus
        double spare = supply - want * 1.03;
        for (Device d : stores) {
            int i = n.index.get(new Node(d.pos, 0));
            EnergyHandler h = handler(l, d.pos);
            if (h == null) continue;
            if (spare < 0 && h.getAmountAsLong() > 0) { d.supply = Math.min(BATTERY, h.getAmountAsLong() / (double) EVERY); source(c, sources, d, i, d.spec.volt.volts); }
            else {
                double w = Math.min(Math.min(BATTERY, Math.max(0, spare) / stores.size()), (h.getCapacityAsLong() - h.getAmountAsLong()) / (double) EVERY);
                UraniumCircuit.Load o = new UraniumCircuit.Load(i, d.spec.volt.low, d.spec.volt.high, w * WATTS);
                c.loads.add(o);
                loads.put(d, o);
            }
        }
        c.solve();
        n.volts = c.reference;
        n.given = c.given / WATTS;
        n.lost = c.lost / WATTS;
        n.share = c.share;
        n.want = want; // sans ceux que rien n'alimente, voir plus bas
        n.got = 0;
        for (Map.Entry<Node, Integer> e : n.index.entrySet()) { Device d = g.device(e.getKey()); d.volts = c.reference > 0 ? c.volts[e.getValue()] : 0; d.state = c.reference > 0 ? UraniumCircuit.State.OK : UraniumCircuit.State.NO_POWER; d.amps = 0; }
        loads.forEach((d, o) -> { d.in = o.got / WATTS; d.state = c.reference > 0 && (d.volts > 1 || o.want <= 0) ? o.state : UraniumCircuit.State.NO_POWER; if (d.state == UraniumCircuit.State.NO_POWER) n.want -= o.want / WATTS; d.amps = d.volts > 0 ? o.got / d.volts : 0; n.got += d.in; });
        n.want = Math.max(0, n.want);
        sources.forEach((d, o) -> { d.out = Math.max(0, o.watts) / WATTS; d.tripped = o.tripped; d.amps = d.volts > 0 ? o.watts / d.volts : 0; });
        wires.forEach((k, w) -> { k.amps = w.amps; k.volts = c.reference > 0 ? (c.volts[w.a] + c.volts[w.b]) / 2 : 0; });
        breakers.forEach((d, w) -> {
            d.amps = Math.abs(w.amps);
            BlockState s = l.getBlockState(d.pos);
            d.hot = d.amps > RATINGS[s.getValue(RATING)] ? d.hot + 1 : 0;
            if (d.hot < 2) return;
            d.hot = 0;
            l.setBlock(d.pos, s.setValue(ON, false), 3);
            UraniumReactor.sound(l, d.pos, "minecraft:block.piston.contract", SoundSource.BLOCKS, 1, 0.6f);
            UraniumReactor.sound(l, d.pos, "minecraft:block.lever.click", SoundSource.BLOCKS, 1, 0.5f);
            l.sendParticles(ParticleTypes.ELECTRIC_SPARK, d.pos.getX() + 0.5, d.pos.getY() + 0.8, d.pos.getZ() + 0.5, 12, 0.2, 0.2, 0.2, 0.05);
            tell(l, Vec3.atCenterOf(d.pos), Component.literal("Circuit breaker tripped at " + d.pos.toShortString() + ": " + num(d.amps) + " A, set to " + RATINGS[s.getValue(RATING)] + " A. Right-click to reset.").withStyle(ChatFormatting.GOLD));
        });
    }

    private static double source(UraniumCircuit c, Map<Device, UraniumCircuit.Source> all, Device d, int i, double volts) {
        UraniumCircuit.Source s = new UraniumCircuit.Source(i, volts, d.supply * WATTS);
        c.sources.add(s);
        all.put(d, s);
        return d.supply;
    }

    /** Ce qu'une machine demande : ce qu'elle use vraiment, plus un filet pour remplir sa reserve. Elle n'aspire donc pas tout d'un coup en s'allumant. */
    private static double wish(ServerLevel l, BlockPos p, Device d) {
        EnergyHandler h = handler(l, p);
        if (h == null) return 0;
        long have = h.getAmountAsLong(), cap = h.getCapacityAsLong();
        if (d.amount >= 0) d.used = Math.max(0, d.used * 0.4 + 0.6 * (d.given - (have - d.amount)) / EVERY);
        d.amount = have;
        d.given = 0;
        int most;
        try (Transaction tx = Transaction.openRoot()) { most = h.insert(Integer.MAX_VALUE, tx); }
        return Math.min(most, d.used + Math.min((cap - have) / (double) EVERY, Mth.clamp(cap * 0.005, 40, 4000)));
    }

    // ================================================================== l'energie passe
    private static void deliver(ServerLevel l, Grid g, Net n) {
        double need = n.got + n.lost;
        for (Node x : n.index.keySet()) {
            Device d = g.devices.get(x);
            if (d == null || d.out <= 0 || d.away || d.spec == null) continue;
            if (n.pool > need * 3 + 8) continue; // le reseau a deja de quoi : la source attend
            if (d.spec.role == Role.SOURCE && !MAKERS.containsKey(UraniumGrid.path(l.getBlockState(x.pos)))) { d.credit = Math.min(d.credit + d.out, d.out * 2 + 1); continue; }
            if (d.spec.role == Role.TRANSFORMER) { double have = g.reserve.getOrDefault(x.pos, 0.0), q = Math.min(have, d.out); g.reserve.put(x.pos, have - q); n.pool += q; g.setDirty(); continue; }
            if (d.spec.role == Role.STORE) {
                d.carry += d.out;
                int q = (int) d.carry;
                EnergyHandler h = q > 0 && l.isLoaded(x.pos) ? handler(l, x.pos) : null;
                if (h != null) try (Transaction tx = Transaction.openRoot()) { int got = h.extract(q, tx); tx.commit(); d.carry -= q; n.pool += got; }
                continue;
            }
            n.pool += d.out; // soleil, vent, alternateur
        }
        if (need <= 0 || n.pool <= 0) return;
        double k = Math.min(1, n.pool / need);
        n.pool -= n.lost * k;
        for (Node x : n.index.keySet()) {
            Device d = g.devices.get(x);
            if (d == null || d.in <= 0 || d.away || d.spec == null || !l.isLoaded(x.pos)) continue;
            if (d.spec.role == Role.TRANSFORMER) { Trafo t = TRAFOS.get(UraniumGrid.path(l.getBlockState(x.pos))); if (t == null) continue; double q = d.in * k; g.reserve.merge(x.pos, q * t.yield, Double::sum); n.pool -= q; g.setDirty(); continue; }
            d.carry += d.in * k;
            int q = (int) Math.min(d.carry, n.pool);
            EnergyHandler h = q > 0 ? handler(l, x.pos) : null;
            if (h == null) continue;
            int got;
            try (Transaction tx = Transaction.openRoot()) { got = h.insert(q, tx); tx.commit(); }
            d.carry = Math.min(d.carry - got, 1);
            d.given += got;
            n.pool -= got;
        }
        n.pool = Math.max(0, n.pool);
    }

    // ================================================================== surcharge : le fil chauffe, fume, puis lache. Aucun bloc n'est touche.
    private static void burn(ServerLevel l, Grid g) {
        for (Link k : new ArrayList<>(g.links.values())) {
            double load = Math.abs(k.amps) / k.type.amps, over = k.volts / limit(l, k);
            double was = k.heat;
            k.heat = Mth.clamp(k.heat + (over > 1 ? 25 : load > 1 ? Math.min(30, 2 + 7 * (load * load - 1)) : -5), 0, 100);
            if (k.heat != was) g.setDirty();
            if (k.heat <= 0) continue;
            Vec3 m = curve(k.from, k.to, k.sag, l.getRandom().nextDouble());
            if (!l.isLoaded(BlockPos.containing(m))) continue;
            if (k.heat > 25) l.sendParticles(ParticleTypes.SMOKE, m.x, m.y, m.z, k.heat > 60 ? 4 : 1, 0.05, 0.05, 0.05, 0.01);
            if (k.heat > 60) { l.sendParticles(ParticleTypes.ELECTRIC_SPARK, m.x, m.y, m.z, 4, 0.1, 0.1, 0.1, 0.05); UraniumReactor.sound(l, BlockPos.containing(m), "minecraft:block.fire.extinguish", SoundSource.BLOCKS, 0.25f, 1.8f); }
            if (k.heat < 100) continue;
            m = curve(k.from, k.to, k.sag, 0.5);
            UraniumVfx.fx(l, "break/wire", m);
            l.sendParticles(ParticleTypes.LARGE_SMOKE, m.x, m.y, m.z, 14, 0.3, 0.1, 0.3, 0.02);
            UraniumReactor.sound(l, BlockPos.containing(m), "minecraft:entity.firework_rocket.blast", SoundSource.BLOCKS, 1, 0.7f);
            UraniumReactor.sound(l, BlockPos.containing(m), "minecraft:block.chain.break", SoundSource.BLOCKS, 1, 0.8f);
            tell(l, m, Component.literal(k.type.title + " burned out: " + (over > 1 ? num(k.volts) + " V, it holds " + num(limit(l, k)) + " V." : num(Math.abs(k.amps)) + " A, it carries " + num(k.type.amps) + " A. Use a thicker wire, a second line, or high voltage.")).withStyle(ChatFormatting.RED));
            drop(l, g, k, true);
        }
    }

    /** Tension que ce fil supporte, bornes comprises. */
    static double limit(ServerLevel l, Link k) {
        double v = k.type.volts;
        for (Node n : new Node[]{k.a, k.b}) if (l.isLoaded(n.pos)) { Spec s = spec(l, n.pos); if (s != null) v = Math.min(v, s.holds); }
        return v;
    }

    private static void tell(ServerLevel l, Vec3 at, Component c) { for (ServerPlayer p : l.players()) if (p.position().distanceTo(at) < 48) p.sendSystemMessage(c); }

    static String num(double v) { return Math.abs(v) >= 100 || Math.abs(v - Math.round(v)) < 0.05 ? String.format(Locale.ROOT, "%,d", Math.round(v)) : String.format(Locale.ROOT, "%.1f", v); }

    // ================================================================== le joueur : tendre, couper, mesurer
    /** Premiere borne choisie, en attendant la seconde. */
    record Hand(ResourceKey<Level> dim, Node node, BlockPos touch, Vec3 at, Wire type) {}
    static final Map<UUID, Hand> HANDS = new HashMap<>();

    private static boolean tool(ItemStack s) { String n = name(s); return Wire.of(s) != null || n.equals("wire_cutters") || n.equals("multimeter"); }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void use(PlayerInteractEvent.RightClickBlock e) {
        Player p = e.getEntity();
        Level l = e.getLevel();
        BlockState s = l.getBlockState(e.getPos());
        String id = UraniumGrid.path(s);
        if (e.getHand() != InteractionHand.MAIN_HAND) { if (tool(p.getMainHandItem())) cancel(e); return; }
        ItemStack held = e.getItemStack();
        if (tool(held)) {
            boolean maybe = s.hasBlockEntity() || SPECS.containsKey(id);
            if (!maybe) { if (Wire.of(held) == null) return; }
            cancel(e);
            if (!(p instanceof ServerPlayer sp) || !(l instanceof ServerLevel sl)) return;
            BlockPos at = owner(sl, e.getPos());
            Spec q = spec(sl, at);
            Vec3 hit = e.getHitVec().getLocation();
            if (q == null) { sp.sendOverlayMessage(bad("No terminal on this block.")); return; }
            Node n = node(sl, at, q, hit);
            if (Wire.of(held) != null) link(sp, sl, held, Wire.of(held), q, n, e.getPos().immutable(), point(sl, n, e.getPos(), hit));
            else if (name(held).equals("multimeter")) report(sp, sl, n);
            else cut(sp, sl, n, p.isShiftKeyDown());
            return;
        }
        if (!held.isEmpty() && !p.isShiftKeyDown()) { if (!id.equals("circuit_breaker") && !TRAFOS.containsKey(id)) return; }
        if (id.equals("circuit_breaker") && !(held.getItem() instanceof BlockItem)) {
            cancel(e);
            if (!(l instanceof ServerLevel sl) || !(p instanceof ServerPlayer sp)) return;
            if (p.isShiftKeyDown()) { s = s.cycle(RATING); sp.sendOverlayMessage(Component.literal("Breaker set to " + RATINGS[s.getValue(RATING)] + " A")); }
            else { s = s.cycle(ON); sp.sendOverlayMessage(Component.literal(s.getValue(ON) ? "Breaker closed: the current passes (" + RATINGS[s.getValue(RATING)] + " A)" : "Breaker open: the line is cut")); }
            l.setBlock(e.getPos(), s, 3);
            grid(sl).dirty = true;
            UraniumReactor.sound(sl, e.getPos(), "minecraft:block.lever.click", SoundSource.BLOCKS, 0.8f, s.getValue(ON) ? 1 : 0.6f);
        } else if (TRAFOS.containsKey(id) && !(held.getItem() instanceof BlockItem)) {
            cancel(e);
            if (!(l instanceof ServerLevel sl) || !(p instanceof ServerPlayer sp)) return;
            s = s.cycle(ON);
            l.setBlock(e.getPos(), s, 3);
            grid(sl).dirty = true;
            sp.sendOverlayMessage(Component.literal(s.getValue(ON) ? "Steps up: 120 V in, 2,400 V out" : "Steps down: 2,400 V in, 120 V out"));
            UraniumReactor.sound(sl, e.getPos(), "minecraft:block.copper_bulb.turn_on", SoundSource.BLOCKS, 0.8f, s.getValue(ON) ? 1.3f : 0.8f);
        }
    }
    private static void cancel(PlayerInteractEvent.RightClickBlock e) { e.setCanceled(true); e.setCancellationResult(InteractionResult.SUCCESS); }

    /** Dans le vide : le fil annule son depart, la pince coupe le fil vise, le multimetre le mesure. */
    @SubscribeEvent
    public static void air(PlayerInteractEvent.RightClickItem e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l) || !tool(e.getItemStack())) return;
        if (Wire.of(e.getItemStack()) != null) { if (HANDS.remove(p.getUUID()) != null) { hand(p, null); p.sendOverlayMessage(Component.literal("Cancelled")); } return; }
        Link k = aimed(p, l);
        if (k == null) { p.sendOverlayMessage(bad("Aim at a wire or a terminal.")); return; }
        if (name(e.getItemStack()).equals("multimeter")) { p.sendOverlayMessage(measure(l, k)); return; }
        snip(p, l, grid(l), k);
    }

    private static Component bad(String s) { return Component.literal(s).withStyle(ChatFormatting.RED); }

    /** Le fil que le joueur regarde, a moins de six blocs. */
    static @Nullable Link aimed(Player p, ServerLevel l) {
        Vec3 o = p.getEyePosition(), d = p.getLookAngle();
        Link best = null;
        double near = 0.3;
        for (Link k : grid(l).links.values()) {
            if (k.from.distanceTo(o) > k.length() + 7) continue;
            int n = Math.max(4, (int) (k.length() * 4));
            for (int i = 0; i <= n; i++) {
                Vec3 q = curve(k.from, k.to, k.sag, (double) i / n).subtract(o);
                double t = q.dot(d);
                if (t < 0 || t > 6) continue;
                double r = q.subtract(d.scale(t)).length();
                if (r < near) { near = r; best = k; }
            }
        }
        return best;
    }

    private static void snip(ServerPlayer p, ServerLevel l, Grid g, Link k) {
        drop(l, g, k, false);
        if (!p.isCreative()) p.getInventory().placeItemBackInInventory(new ItemStack(item(k.type.id), k.items));
        UraniumReactor.sound(l, p.blockPosition(), "minecraft:entity.sheep.shear", SoundSource.PLAYERS, 0.8f, 1.2f);
        p.sendOverlayMessage(Component.literal(k.type.title + " removed"));
    }

    private static void cut(ServerPlayer p, ServerLevel l, Node n, boolean all) {
        Grid g = grid(l);
        List<Link> mine = new ArrayList<>();
        for (Link k : g.links.values()) if (k.a.equals(n) || k.b.equals(n)) mine.add(k);
        if (mine.isEmpty()) { p.sendOverlayMessage(bad("No wire on this terminal.")); return; }
        if (all) for (Link k : mine) snip(p, l, g, k); else snip(p, l, g, mine.getLast());
    }

    /** Un fil deja tendu entre ces deux bornes, la place, la portee, la tension : tout est verifie avant de prendre un seul objet. */
    static void link(ServerPlayer p, ServerLevel l, ItemStack held, Wire w, Spec q, Node n, BlockPos touch, Vec3 at) {
        Grid g = grid(l);
        Hand h = HANDS.get(p.getUUID());
        if (g.count(n) >= q.slots) { p.sendOverlayMessage(bad("This terminal is full (" + q.slots + " wires).")); return; }
        String wrong = fits(l, g, w, q, n);
        if (wrong != null) { p.sendOverlayMessage(bad(wrong)); return; }
        if (h == null || h.dim != l.dimension() || h.type != w) {
            Hand k = new Hand(l.dimension(), n, touch, at, w);
            HANDS.put(p.getUUID(), k);
            hand(p, k);
            UraniumReactor.sound(l, touch, "minecraft:block.chain.place", SoundSource.BLOCKS, 0.7f, 1.3f);
            p.sendOverlayMessage(Component.literal(w.title + ": now right-click the other terminal, " + num(w.reach) + " blocks away at most"));
            return;
        }
        String no = join(l, g, h, n, touch, at, p, held);
        if (no != null) { p.sendOverlayMessage(bad(no)); return; }
        HANDS.remove(p.getUUID());
        hand(p, null);
        UraniumReactor.sound(l, touch, "minecraft:block.chain.place", SoundSource.BLOCKS, 0.9f, 1);
        Net a = g.net(h.node), b = g.net(n);
        if (a != null && b != null && a != b && a.volts > 0 && b.volts > 0 && Math.abs(a.volts - b.volts) > 200) p.sendSystemMessage(Component.literal("You just joined " + num(a.volts) + " V and " + num(b.volts) + " V. The lower side will cut itself off: put a transformer between them.").withStyle(ChatFormatting.GOLD));
        else p.sendOverlayMessage(Component.literal(w.title + " connected").withStyle(ChatFormatting.GREEN));
    }

    /** Pourquoi ce fil ne peut pas aller sur cette borne, ou null. */
    private static @Nullable String fits(ServerLevel l, Grid g, Wire w, Spec q, Node n) {
        double v = q.volt == null ? 0 : q.volt.volts;
        if (q.role == Role.TRANSFORMER) v = n.end == 0 ? Volt.LOW.volts : Volt.HIGH.volts;
        Net x = g.net(n);
        if (x != null) v = Math.max(v, x.volts);
        return v > w.volts ? "This terminal runs at " + num(v) + " V. " + w.title + " holds " + num(w.volts) + " V." : null;
    }

    /** Tend le fil ; renvoie la raison si c'est impossible. player et held : null pour une pose sans objet (essais, commandes). */
    static @Nullable String join(ServerLevel l, Grid g, Hand h, Node n, BlockPos touch, Vec3 at, @Nullable ServerPlayer player, @Nullable ItemStack held) {
        if (h.node.equals(n)) return "Pick another terminal.";
        if (h.node.pos.equals(n.pos)) return "Both terminals are on the same block.";
        for (Link k : g.links.values()) if (k.a.equals(n) && k.b.equals(h.node) || k.b.equals(n) && k.a.equals(h.node)) return "These two terminals are already linked.";
        Spec qa = spec(l, h.node.pos), qb = spec(l, n.pos);
        if (qa == null || qb == null) return "The first terminal is gone.";
        double far = h.at.distanceTo(at), holds = Math.min(qa.holds, qb.holds);
        if (far > h.type.reach) return "Too far: " + num(far) + " blocks. " + h.type.title + " reaches " + num(h.type.reach) + ".";
        Net a = g.net(h.node), b = g.net(n);
        double v = Math.max(a == null ? 0 : a.volts, b == null ? 0 : b.volts);
        for (var x : List.of(Map.entry(qa, h.node), Map.entry(qb, n))) { Spec q = x.getKey(); v = Math.max(v, q.role == Role.TRANSFORMER ? x.getValue().end == 0 ? Volt.LOW.volts : Volt.HIGH.volts : q.volt == null ? 0 : q.volt.volts); }
        if (v > holds) return "This line runs at " + num(v) + " V and a connector holds only " + num(holds) + " V. Use a high voltage insulator.";
        if (v > h.type.volts) return "This line runs at " + num(v) + " V. " + h.type.title + " holds " + num(h.type.volts) + " V.";
        float sag = -1;
        BlockPos wall = null;
        for (float k : new float[]{1, 0.45f, 0.08f}) { float q = (float) Math.min(2.2, 0.08 + far * 0.035) * k; BlockPos in = blocked(l, h.at, at, q, h.touch, touch); if (in == null) { sag = q; break; } wall = in; }
        if (sag < 0) return "Something is in the way at " + wall.toShortString() + ".";
        int items = Math.max(1, (int) Math.ceil(far / PER_ITEM));
        boolean free = player == null || player.isCreative();
        if (!free) {
            if (UraniumArmory.count(player.getInventory(), MODID + ":" + h.type.id) < items) return "Not enough wire: " + num(far) + " blocks take " + items + ".";
            int left = items;
            for (int i = 0; i < player.getInventory().getContainerSize() && left > 0; i++) { ItemStack s = player.getInventory().getItem(i); if (Wire.of(s) == h.type) { int q = Math.min(left, s.getCount()); s.shrink(q); left -= q; } }
        }
        Link k = new Link();
        k.id = g.next++;
        k.type = h.type;
        k.items = free ? 0 : items;
        k.a = h.node; k.b = n;
        k.touchA = h.touch; k.touchB = touch.immutable();
        k.from = h.at; k.to = at;
        k.sag = sag;
        g.links.put(k.id, k);
        g.dirty = true;
        g.setDirty();
        PacketDistributor.sendToPlayersInDimension(l, new Sync(false, List.of(View.of(l, k))));
        return null;
    }

    private static @Nullable BlockPos blocked(ServerLevel l, Vec3 a, Vec3 b, float sag, BlockPos ta, BlockPos tb) {
        int n = Math.max(6, (int) (a.distanceTo(b) * 5));
        BlockPos last = null;
        for (int i = 1; i < n; i++) {
            BlockPos q = BlockPos.containing(curve(a, b, sag, (double) i / n));
            if (q.equals(last) || q.equals(ta) || q.equals(tb)) continue;
            last = q;
            if (l.isLoaded(q) && l.getBlockState(q).isCollisionShapeFullBlock(l, q)) return q;
        }
        return null;
    }

    // ================================================================== inspecter
    static Component measure(ServerLevel l, Link k) {
        double load = Math.abs(k.amps) / k.type.amps;
        return Component.literal(k.type.title + ": " + num(k.volts) + " V, " + num(Math.abs(k.amps)) + " / " + num(k.type.amps) + " A, loses " + num(k.amps * k.amps * k.ohms() / WATTS) + " FE/t" + (k.heat > 5 ? ", HEATING UP" : ""))
                .withStyle(k.heat > 5 || load > 1 ? ChatFormatting.RED : load > 0.85 ? ChatFormatting.GOLD : ChatFormatting.WHITE);
    }

    /** Une phrase sur cette borne. */
    static Component status(ServerLevel l, Grid g, Node n) {
        Device d = g.devices.get(n);
        Net x = g.net(n);
        Spec q = spec(l, n.pos);
        if (q == null) return bad("No terminal on this block.");
        String need = q.volt == null ? "" : " Needs " + num(q.volt.volts) + " V.";
        if (d == null || x == null) return Component.literal("Not connected." + need).withStyle(ChatFormatting.GRAY);
        String v = num(d.volts) + " V, " + num(Math.abs(d.amps)) + " A";
        if (q.role == Role.SOURCE || q.role == Role.STORE && d.out > 0) {
            if (d.tripped) return bad("Cut off: this line runs at " + num(x.volts) + " V, it makes " + num(q.volt.volts) + " V. Put a transformer.");
            return Component.literal(v + ", gives " + num(d.out) + " of " + num(d.supply) + " FE/t").withStyle(ChatFormatting.GREEN);
        }
        if (q.role == Role.JUNCTION) return Component.literal(x.volts > 0 ? num(d.volts) + " V on this line" : "No power on this line").withStyle(x.volts > 0 ? ChatFormatting.WHITE : ChatFormatting.GRAY);
        if (q.role == Role.BREAKER) { BlockState s = l.getBlockState(n.pos); return Component.literal((s.getValue(ON) ? l.hasNeighborSignal(n.pos) ? "Held open by redstone" : "Closed" : "Open") + ", " + num(g.device(new Node(n.pos, 0)).amps) + " of " + RATINGS[s.getValue(RATING)] + " A"); }
        String sup = (n.end == 0 || q.role != Role.TRANSFORMER ? "120" : "2,400");
        if (q.role == Role.TRANSFORMER) {
            boolean in = n.end == (l.getBlockState(n.pos).getValue(ON) ? 0 : 1);
            if (!in) return d.tripped ? bad("Cut off: this side makes " + sup + " V, the line runs at " + num(x.volts) + " V.") : Component.literal("Output, " + v + ", gives " + num(d.out) + " FE/t").withStyle(ChatFormatting.GREEN);
        }
        return switch (d.state) {
            case OK -> Component.literal(v + ", takes " + num(d.in) + " FE/t").withStyle(ChatFormatting.GREEN);
            case IDLE -> Component.literal(num(d.volts) + " V, full").withStyle(ChatFormatting.GREEN);
            case NO_POWER -> Component.literal("No power on this line." + need).withStyle(ChatFormatting.GRAY);
            case SHARED -> Component.literal("Not enough power: gets " + Math.round(x.share * 100) + "% of what it needs").withStyle(ChatFormatting.GOLD);
            case DROP -> Component.literal("Voltage drop: only " + num(d.volts) + " V here. The line is too long or too thin.").withStyle(ChatFormatting.GOLD);
            case TOO_HIGH -> bad("Voltage too high: " + num(x.volts) + " V, needs " + (q.volt == null ? sup : num(q.volt.volts)) + " V. Put a transformer.");
            case TOO_LOW -> bad("Voltage too low: " + num(x.volts) + " V, needs " + (q.volt == null ? sup : num(q.volt.volts)) + " V. Put a transformer.");
        };
    }

    /** Avec le multimetre en main : une ligne sur ce qu'on regarde. */
    private static void hints(ServerLevel l, Grid g) {
        for (ServerPlayer p : l.players()) {
            if (!name(p.getMainHandItem()).equals("multimeter")) continue;
            Link k = aimed(p, l);
            HitResult h = p.pick(6, 1, false);
            if (h instanceof BlockHitResult b && h.getType() == HitResult.Type.BLOCK) {
                BlockPos at = owner(l, b.getBlockPos());
                Spec q = spec(l, at);
                if (q != null) { p.sendOverlayMessage(status(l, g, node(l, at, q, h.getLocation()))); continue; }
            }
            if (k != null) p.sendOverlayMessage(measure(l, k));
        }
    }

    private static void report(ServerPlayer p, ServerLevel l, Node n) {
        Grid g = grid(l);
        Net x = g.net(n);
        List<Row> rows = new ArrayList<>();
        List<Component> notes = new ArrayList<>();
        double worst = 0, length = 0;
        if (x != null) {
            for (Node q : x.index.keySet()) {
                Spec s = l.isLoaded(q.pos) ? spec(l, q.pos) : null;
                if (s == null) { rows.add(new Row(ItemStack.EMPTY, q.pos, 5, Component.literal("Too far away to be read").withStyle(ChatFormatting.GRAY))); continue; }
                if (s.role == Role.JUNCTION || s.role == Role.BREAKER && q.end == 1) continue;
                rows.add(new Row(new ItemStack(l.getBlockState(q.pos).getBlock()), q.pos, s.role == Role.SOURCE ? 0 : s.role == Role.STORE ? 1 : s.role == Role.LOAD ? 3 : 2, status(l, g, q)));
            }
            rows.sort(java.util.Comparator.comparingInt(Row::order));
            for (Link k : x.links) { worst = Math.max(worst, Math.abs(k.amps) / k.type.amps); length += k.length(); }
            if (x.volts <= 0) notes.add(Component.literal("Nothing powers this line.").withStyle(ChatFormatting.GRAY));
            else if (x.share < 0.97) notes.add(Component.literal("Not enough power: " + num(x.given) + " FE/t for " + num(x.want) + " asked.").withStyle(ChatFormatting.GOLD));
            if (worst > 1) notes.add(bad("A wire is overloaded: it will burn out."));
            else if (worst > 0.85) notes.add(Component.literal("A wire is close to its limit.").withStyle(ChatFormatting.GOLD));
            if (x.given > 0 && x.lost > x.given * 0.12) notes.add(Component.literal(Math.round(100 * x.lost / x.given) + "% is lost on the way: thicker wires, or high voltage.").withStyle(ChatFormatting.GOLD));
            if (notes.isEmpty()) notes.add(Component.literal("Everything runs as it should.").withStyle(ChatFormatting.GREEN));
        } else notes.add(status(l, g, n));
        PacketDistributor.sendToPlayer(p, new Report(x == null ? 0 : x.volts, x == null ? 0 : x.given, x == null ? 0 : x.want, x == null ? 0 : x.lost, worst, x == null ? 0 : x.links.size(), length, rows.size() > 200 ? rows.subList(0, 200) : rows, notes));
    }

    // ================================================================== paquets
    static <T extends CustomPacketPayload> CustomPacketPayload.Type<T> type(String n) { return new CustomPacketPayload.Type<>(UraniumReactor.id("wires_" + n)); }
    static void vec(FriendlyByteBuf b, Vec3 v) { b.writeDouble(v.x); b.writeDouble(v.y); b.writeDouble(v.z); }
    static Vec3 vec(FriendlyByteBuf b) { return new Vec3(b.readDouble(), b.readDouble(), b.readDouble()); }

    /** Un fil, tel que le client le dessine. knobA, knobB : dessiner une borne au bout (les connecteurs ont deja la leur). */
    public record View(int id, int type, Vec3 a, Vec3 b, float sag, float heat, boolean knobA, boolean knobB) {
        static View of(ServerLevel l, Link k) { return new View(k.id, k.type.ordinal(), k.from, k.to, k.sag, (float) k.heat, knob(l, k.a), knob(l, k.b)); }
        private static boolean knob(ServerLevel l, Node n) { return !l.isLoaded(n.pos) || !OWN.contains(UraniumGrid.path(l.getBlockState(n.pos))); }
    }
    private static final Set<String> OWN = Set.of("wire_connector", "high_voltage_insulator", "pole_crossarm", "circuit_breaker", "transformer", "heavy_transformer", "alternator");

    public record Sync(boolean all, List<View> wires) implements CustomPacketPayload {
        static final Type<Sync> TYPE = UraniumWires.type("sync");
        static final StreamCodec<FriendlyByteBuf, Sync> CODEC = StreamCodec.of((b, p) -> { b.writeBoolean(p.all); b.writeVarInt(p.wires.size()); for (View v : p.wires) { b.writeVarInt(v.id); b.writeVarInt(v.type); vec(b, v.a); vec(b, v.b); b.writeFloat(v.sag); b.writeFloat(v.heat); b.writeBoolean(v.knobA); b.writeBoolean(v.knobB); } },
                b -> { boolean all = b.readBoolean(); int n = b.readVarInt(); List<View> l = new ArrayList<>(); for (int i = 0; i < n; i++) l.add(new View(b.readVarInt(), b.readVarInt(), vec(b), vec(b), b.readFloat(), b.readFloat(), b.readBoolean(), b.readBoolean())); return new Sync(all, l); });
        @Override public Type<Sync> type() { return TYPE; }
    }
    public record Gone(int[] ids) implements CustomPacketPayload {
        static final Type<Gone> TYPE = UraniumWires.type("gone");
        static final StreamCodec<FriendlyByteBuf, Gone> CODEC = StreamCodec.of((b, p) -> b.writeVarIntArray(p.ids), b -> new Gone(b.readVarIntArray()));
        @Override public Type<Gone> type() { return TYPE; }
    }
    /** Chaleur des fils qui ont change. */
    public record Live(int[] ids, float[] heat) implements CustomPacketPayload {
        static final Type<Live> TYPE = UraniumWires.type("live");
        static final StreamCodec<FriendlyByteBuf, Live> CODEC = StreamCodec.of((b, p) -> { b.writeVarIntArray(p.ids); for (float f : p.heat) b.writeFloat(f); }, b -> { int[] i = b.readVarIntArray(); float[] f = new float[i.length]; for (int k = 0; k < f.length; k++) f[k] = b.readFloat(); return new Live(i, f); });
        @Override public Type<Live> type() { return TYPE; }
    }
    /** Le fil que le joueur tient par un bout ; type -1 : plus rien. */
    public record Start(int wire, Vec3 at) implements CustomPacketPayload {
        static final Type<Start> TYPE = UraniumWires.type("start");
        static final StreamCodec<FriendlyByteBuf, Start> CODEC = StreamCodec.of((b, p) -> { b.writeVarInt(p.wire + 1); vec(b, p.at); }, b -> new Start(b.readVarInt() - 1, vec(b)));
        @Override public Type<Start> type() { return TYPE; }
    }
    public record Row(ItemStack icon, BlockPos pos, int order, Component text) {}
    public record Report(double volts, double given, double want, double lost, double worst, int wires, double length, List<Row> rows, List<Component> notes) implements CustomPacketPayload {
        static final Type<Report> TYPE = UraniumWires.type("report");
        static final StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, Report> CODEC = StreamCodec.of((b, p) -> {
            for (double d : new double[]{p.volts, p.given, p.want, p.lost, p.worst, p.length}) b.writeDouble(d);
            b.writeVarInt(p.wires);
            b.writeVarInt(p.rows.size());
            for (Row r : p.rows) { ItemStack.OPTIONAL_STREAM_CODEC.encode(b, r.icon); b.writeBlockPos(r.pos); b.writeVarInt(r.order); net.minecraft.network.chat.ComponentSerialization.STREAM_CODEC.encode(b, r.text); }
            b.writeVarInt(p.notes.size());
            for (Component c : p.notes) net.minecraft.network.chat.ComponentSerialization.STREAM_CODEC.encode(b, c);
        }, b -> {
            double[] d = new double[6];
            for (int i = 0; i < 6; i++) d[i] = b.readDouble();
            int w = b.readVarInt(), n = b.readVarInt();
            List<Row> rows = new ArrayList<>();
            for (int i = 0; i < n; i++) rows.add(new Row(ItemStack.OPTIONAL_STREAM_CODEC.decode(b), b.readBlockPos(), b.readVarInt(), net.minecraft.network.chat.ComponentSerialization.STREAM_CODEC.decode(b)));
            List<Component> notes = new ArrayList<>();
            for (int k = b.readVarInt(); k > 0; k--) notes.add(net.minecraft.network.chat.ComponentSerialization.STREAM_CODEC.decode(b));
            return new Report(d[0], d[1], d[2], d[3], d[4], w, d[5], rows, notes);
        });
        @Override public Type<Report> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("wires1");
        r.playToClient(Sync.TYPE, Sync.CODEC, (p, c) -> c.enqueueWork(() -> UraniumWiresClient.accept(p)));
        r.playToClient(Gone.TYPE, Gone.CODEC, (p, c) -> c.enqueueWork(() -> UraniumWiresClient.accept(p)));
        r.playToClient(Live.TYPE, Live.CODEC, (p, c) -> c.enqueueWork(() -> UraniumWiresClient.accept(p)));
        r.playToClient(Start.TYPE, Start.CODEC, (p, c) -> c.enqueueWork(() -> UraniumWiresClient.accept(p)));
        r.playToClient(Report.TYPE, Report.CODEC, (p, c) -> c.enqueueWork(() -> UraniumWiresClient.accept(p)));
    }

    private static void hand(ServerPlayer p, @Nullable Hand h) { PacketDistributor.sendToPlayer(p, new Start(h == null ? -1 : h.type.ordinal(), h == null ? Vec3.ZERO : h.at)); }

    /** Tous les fils du monde ou il arrive, par paquets de 400. */
    private static void all(Player who) {
        if (!(who instanceof ServerPlayer p)) return;
        HANDS.remove(p.getUUID());
        List<View> v = new ArrayList<>();
        for (Link k : grid(p.level()).links.values()) v.add(View.of(p.level(), k));
        PacketDistributor.sendToPlayer(p, new Sync(true, List.of()));
        for (int i = 0; i < v.size(); i += 400) PacketDistributor.sendToPlayer(p, new Sync(false, List.copyOf(v.subList(i, Math.min(v.size(), i + 400)))));
    }
    @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e) { all(e.getEntity()); }
    @SubscribeEvent public static void moved(PlayerEvent.PlayerChangedDimensionEvent e) { all(e.getEntity()); }
    @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e) { all(e.getEntity()); }

    private static final Map<Link, Float> SENT = new WeakHashMap<>();
    private static void live(ServerLevel l, Grid g) {
        List<Link> hot = new ArrayList<>();
        for (Link k : g.links.values()) if (Math.abs(SENT.getOrDefault(k, 0f) - (float) k.heat) > 1.5f) { SENT.put(k, (float) k.heat); hot.add(k); }
        if (hot.isEmpty() || l.players().isEmpty()) return;
        int[] ids = new int[hot.size()];
        float[] h = new float[ids.length];
        for (int i = 0; i < ids.length; i++) { ids[i] = hot.get(i).id; h[i] = (float) hot.get(i).heat; }
        PacketDistributor.sendToPlayersInDimension(l, new Live(ids, h));
    }

    // ================================================================== blocs et objets
    static final BooleanProperty ON = BooleanProperty.create("on");
    static final IntegerProperty RATING = IntegerProperty.create("rating", 0, RATINGS.length - 1);
    /** Ordre de l'onglet creatif. */
    static final List<String> SHOWN = new ArrayList<>();

    /** Bloc a bornes : tourne vers le joueur (flat) ou colle a la face cliquee. Forme : boites du modele regardant le nord, en seiziemes. */
    static class Unit extends Block {
        private final Map<Direction, VoxelShape> shape = new HashMap<>();
        Unit(BlockBehaviour.Properties p, double[]... boxes) {
            super(p);
            for (Direction d : Direction.values()) { VoxelShape v = Shapes.empty(); for (double[] b : boxes) v = Shapes.or(v, turn(b, d)); shape.put(d, v.optimize()); }
            registerDefaultState(base(stateDefinition.any()));
        }
        BlockState base(BlockState s) { return s.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH); }
        Direction face(BlockState s) { return s.getValue(BlockStateProperties.HORIZONTAL_FACING); }
        private static VoxelShape turn(double[] b, Direction d) {
            double x0 = b[0], y0 = b[1], z0 = b[2], x1 = b[3], y1 = b[4], z1 = b[5];
            return switch (d) { // boites donnees vers le nord ; pour haut et bas, voir Stud
                case EAST -> Block.box(16 - z1, y0, x0, 16 - z0, y1, x1);
                case SOUTH -> Block.box(16 - x1, y0, 16 - z1, 16 - x0, y1, 16 - z0);
                case WEST -> Block.box(z0, y0, 16 - x1, z1, y1, 16 - x0);
                default -> Block.box(x0, y0, z0, x1, y1, z1);
            };
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(BlockStateProperties.HORIZONTAL_FACING); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, c.getHorizontalDirection().getOpposite()); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shape.get(face(s)); }
        @Override protected VoxelShape getOcclusionShape(BlockState s) { return Shapes.empty(); }
    }

    /** Un interrupteur ou un sens de marche. */
    static final class Switch extends Unit {
        private final boolean rated;
        Switch(BlockBehaviour.Properties p, boolean rated, double[]... boxes) { super(p, boxes); this.rated = rated; }
        @Override BlockState base(BlockState s) { return super.base(s).setValue(ON, true).setValue(RATING, 1); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { super.createBlockStateDefinition(b); b.add(ON, RATING); }
    }

    /** Colle a une face, dans les six sens. */
    static final class Stud extends Block {
        private final Map<Direction, VoxelShape> shape = new HashMap<>();
        Stud(BlockBehaviour.Properties p, double r, double h) {
            super(p);
            double a = 8 - r, b = 8 + r;
            for (Direction d : Direction.values()) shape.put(d, switch (d) { case UP -> Block.box(a, 0, a, b, h, b); case DOWN -> Block.box(a, 16 - h, a, b, 16, b); case NORTH -> Block.box(a, a, 16 - h, b, b, 16); case SOUTH -> Block.box(a, a, 0, b, b, h); case WEST -> Block.box(16 - h, a, a, 16, b, b); case EAST -> Block.box(0, a, a, h, b, b); });
            registerDefaultState(stateDefinition.any().setValue(BlockStateProperties.FACING, Direction.UP));
        }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(BlockStateProperties.FACING); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(BlockStateProperties.FACING, c.getClickedFace()); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shape.get(s.getValue(BlockStateProperties.FACING)); }
        @Override protected VoxelShape getOcclusionShape(BlockState s) { return Shapes.empty(); }
    }

    /** Poteau : un pilier fin. */
    static final class Post extends Block {
        private static final VoxelShape SHAPE = Block.box(5, 0, 5, 11, 16, 11);
        Post(BlockBehaviour.Properties p) { super(p); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return SHAPE; }
        @Override protected VoxelShape getOcclusionShape(BlockState s) { return Shapes.empty(); }
    }

    /** Les lignes grises de l'infobulle : item.uranium.<id>.description_0, 1, 2... (block. pour un bloc), ecrites par electricite.js. */
    private static void lines(String key, Consumer<Component> out) { for (int i = 0; net.minecraft.locale.Language.getInstance().has(key + ".description_" + i); i++) out.accept(Component.translatable(key + ".description_" + i).withStyle(ChatFormatting.GRAY)); }
    static final class Thing extends Item {
        Thing(Item.Properties p) { super(p); }
        @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) { super.appendHoverText(s, c, d, out, f); lines(getDescriptionId(), out); }
    }
    static final class Placed extends BlockItem {
        Placed(Block b, Item.Properties p) { super(b, p); }
        @Override public void appendHoverText(ItemStack s, Item.TooltipContext c, TooltipDisplay d, Consumer<Component> out, TooltipFlag f) { super.appendHoverText(s, c, d, out, f); lines(getDescriptionId(), out); }
    }

    private static final Map<String, Block> BLOCKS = new LinkedHashMap<>();

    private static void block(RegisterEvent.RegisterHelper<Block> h, String id, java.util.function.Function<BlockBehaviour.Properties, Block> make, java.util.function.UnaryOperator<BlockBehaviour.Properties> more) {
        Identifier key = UraniumReactor.id(id);
        Block b = make.apply(more.apply(BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, key)).strength(2, 8).sound(SoundType.METAL).noOcclusion().isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));
        BLOCKS.put(id, b);
        h.register(key, b);
    }

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.BLOCK, h -> {
            block(h, "wire_connector", p -> new Stud(p, 3, 9), p -> p.instabreak());
            block(h, "high_voltage_insulator", p -> new Stud(p, 4, 14), p -> p);
            block(h, "power_pole", Post::new, p -> p);
            block(h, "pole_crossarm", p -> new Unit(p, new double[]{5, 0, 5, 11, 16, 11}, new double[]{0, 7, 6, 16, 10, 10}), p -> p);
            block(h, "transformer", p -> new Switch(p, false, new double[]{1, 0, 2, 15, 14, 14}), p -> p.strength(3, 12));
            block(h, "heavy_transformer", p -> new Switch(p, false, new double[]{0, 0, 0, 16, 16, 16}), p -> p.strength(4, 20));
            block(h, "circuit_breaker", p -> new Switch(p, true, new double[]{2, 0, 5, 14, 15, 15}), p -> p);
            block(h, "alternator", p -> new Switch(p, false, new double[]{1, 0, 1, 15, 14, 15}), p -> p.strength(3, 12));
        });
        e.register(Registries.ITEM, h -> {
            for (Wire w : Wire.values()) thing(h, w.id, new Item.Properties());
            BLOCKS.forEach((id, b) -> { Identifier key = UraniumReactor.id(id); h.register(key, new Placed(b, new Item.Properties().setId(ResourceKey.create(Registries.ITEM, key)).useBlockDescriptionPrefix())); SHOWN.add(id); });
            thing(h, "wire_cutters", new Item.Properties().stacksTo(1));
            thing(h, "multimeter", new Item.Properties().stacksTo(1));
        });
    }
    private static void thing(RegisterEvent.RegisterHelper<Item> h, String id, Item.Properties p) { Identifier key = UraniumReactor.id(id); h.register(key, new Thing(p.setId(ResourceKey.create(Registries.ITEM, key)))); SHOWN.add(id); }

    @SubscribeEvent
    public static void tab(BuildCreativeModeTabContentsEvent e) { if (e.getTabKey().identifier().equals(UraniumReactor.id("energycreativetab"))) for (String id : SHOWN) e.accept(item(id)); }
}
