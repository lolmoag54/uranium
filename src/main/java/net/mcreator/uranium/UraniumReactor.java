package net.mcreator.uranium;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

import net.mcreator.uranium.world.inventory.ReactorcontrolguiMenu;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

/**
 * Reacteur, turbine a vapeur, alarme et ecran de controle (2026-12-25). Element MCreator « Code personnalise » verrouille.
 *
 * REACTEUR (5 x 5 x 5 depuis le 2026-12-28 ; avant, un seul bloc) : le bloc « reactor » est le pupitre, au sol et au milieu de la face avant. Dalle de beton arme, murs et toit en
 *   carters de reacteur ou en verre, trois canaux de combustible au centre, un mecanisme de barres au milieu du toit. Complete, elle devient un seul grand modele (UraniumStructures) :
 *   cables, conduites de vapeur, tuyaux, entonnoirs et redstone marchent sur n'importe laquelle de ses faces. Incomplete, rien ne tourne et la chaleur redescend.
 *
 * Procedure ReactorOnTickUpdate, verrouillee, qui appelle reactorTick : chaleur, vapeur, eau, combustible, SCRAM.
 *   - Sans turbine il ne donne que DIRECT_FE. Sa vraie production est la vapeur : STEAM par tick a pleine puissance.
 *   - Un signal de redstone declenche le SCRAM. Avec une alarme a moins de ALARM_RANGE blocs, l'auto-SCRAM est disponible.
 *   - A 100 de chaleur, le coeur est perdu : compte a rebours puis explosion, voir UraniumMeltdown.
 *
 * TURBINE (3 x 3 x 5) : controleur au centre de la face avant, arrivee de vapeur au centre de la face arriere, trois rotors entre les
 *   deux, et tout autour des carters ou des vitres. Au moins un condenseur (eau par les tuyaux) et une sortie electrique (cables)
 *   a la place d'un carter. Des conduites de vapeur relient l'arrivee au reacteur (ou l'arrivee touche le reacteur).
 *
 * Les reglages sont juste en dessous. Les blocs sont de vrais elements MCreator : ne pas changer leur nom de registre.
 */
@EventBusSubscriber(modid = UraniumReactor.MODID)
public final class UraniumReactor {
    public static final String MODID = "uranium";

    // ------------------------------------------------------------------ reglages : reacteur
    static final double DIRECT_FE = 240;           // FE/t sans turbine, barres sorties
    static final double STEAM = 160;               // vapeur par tick, barres sorties
    static final double MOX_BONUS = 0.5;           // MOX : +50 % de vapeur et de FE
    static final double HEAT_GAIN = 0.42, HEAT_MOX = 0.14;
    static final double COOL_BASE = 0.05, COOL_HEAT = 0.003, COOL_VENT = 0.04, COOL_WATER = 0.15, COOL_TURBINE = 0.10;
    static final double TANK = 16000, WATER = 8000, VENT_RATE = 100, VENT_AUTO = 14000;
    static final int BURN = 6000;                  // duree d'une barre (5 minutes)
    static final int AUTO_SCRAM_AT = 88, ALARM_AT = 75, ALARM_RANGE = 16, MONITOR_RANGE = 64;
    // ------------------------------------------------------------------ reglages : turbine
    static final double FE_PER_STEAM = 12;         // 160 de vapeur = 1 920 FE/t
    static final double MAX_FLOW = 240;            // un reacteur par turbine, meme au MOX
    static final double DRY = 0.35;                // rendement sans eau dans les condenseurs
    static final double STEAM_PER_WATER = 20, CONDENSER_WATER = 8000;
    static final double RPM = 3000, INERTIA = 0.012;
    static final int LENGTH = 5, DUCTS = 256;

    private UraniumReactor() {}

    static Identifier id(String p) { return Identifier.fromNamespaceAndPath(MODID, p); }
    static Block block(String p) { return BuiltInRegistries.BLOCK.getValue(id(p)); }
    static Item item(String p) { return BuiltInRegistries.ITEM.getValue(id(p)); }
    static String path(BlockState s) { return UraniumGrid.path(s); }
    static double num(CompoundTag t, String k) { return t.getDoubleOr(k, 0); }
    static double clamp(double v, double a, double b) { return v < a ? a : Math.min(v, b); }

    static void sound(Level l, BlockPos p, String name, SoundSource src, float vol, float pitch) {
        SoundEvent s = BuiltInRegistries.SOUND_EVENT.getValue(name.contains(":") ? Identifier.parse(name) : id(name));
        if (s != null) l.playSound(null, p, s, src, vol, pitch);
    }

    static BlockState with(BlockState s, String prop, boolean v) {
        return s.getBlock().getStateDefinition().getProperty(prop) instanceof BooleanProperty b ? s.setValue(b, v) : s;
    }

    static boolean is(BlockState s, String prop) { return s.getBlock().getStateDefinition().getProperty(prop) instanceof BooleanProperty b && s.getValue(b); }

    static void set(ServerLevel l, BlockPos p, String prop, boolean v) {
        BlockState s = l.getBlockState(p), n = with(s, prop, v);
        if (n != s) l.setBlock(p, n, 2);
    }

    @SuppressWarnings("unchecked")
    static Direction facing(BlockState s) {
        return s.getBlock().getStateDefinition().getProperty("facing") instanceof EnumProperty<?> e && e.getValueClass() == Direction.class
                ? s.getValue((EnumProperty<Direction>) e) : Direction.NORTH;
    }

    @SuppressWarnings("unchecked")
    static BlockState face(BlockState s, Direction d) {
        return s.getBlock().getStateDefinition().getProperty("facing") instanceof EnumProperty<?> e && e.getValueClass() == Direction.class
                && ((EnumProperty<Direction>) e).getPossibleValues().contains(d) ? s.setValue((EnumProperty<Direction>) e, d) : s;
    }

    // ================================================================== suivi des blocs qui travaillent
    static final Set<String> TRACKED = Set.of("reactor", "turbine_controller", "turbine_condenser", "turbine_power_port", "reactor_alarm", "waste_cask",
            "decontamination_shower", "vault_controller", "cascade_controller", "foundry_controller", "machine_port", "fusion_controller", "ore_plant_controller", "refinery_controller", "accelerator_controller", "arms_factory_controller", "water_pump_controller", "oil_pump_controller", "wasteland_gate", // les six derniers : UraniumMultiblocks
            "coal_generator", "oil_generator", "energy_core", "uplink_pylon", "downlink_pylon", // UraniumPower
            UraniumComputer.CASE, UraniumComputer.MONITOR, UraniumCopilot.SCANNER, UraniumCasting.BOOTH, UraniumCasting.FOUNDRY,
            // la centrale de clim et les ateliers (UraniumMultiblocks.Kind)
            "climate_plant_controller", "irradiationchannel", "shaper", "metallurgicalfurnace", "teleporteur", "server_rack", "crafting_assembler", "gunsmith_bench", "crusher", "centrifuge", "splitter", "closedindustrialprocessingunit", "crystallizer", "encapsulatingunit", "xr_fanalyser", "radiumelectrolyzer", "coolingpool", "reprocessingplant", "calcinationfurnace", "vitrifier", "plutoniumpurifier", "moxfabricator", "plutoniumfoundry", "poloniumdissolver", "depositioncell", "sublimationfurnace", "hotwaterextractor", "distillationcolumn", "steamcracker", "polymerizationreactor");

    record Pending(Level level, ChunkPos pos) {}

    private static final Map<Level, Map<String, Set<BlockPos>>> TRACK = new WeakHashMap<>();
    private static final Queue<Pending> PENDING = new ConcurrentLinkedQueue<>();

    static Set<BlockPos> tracked(Level l, String id) { return TRACK.computeIfAbsent(l, k -> new HashMap<>()).computeIfAbsent(id, k -> new HashSet<>()); }

    /** Copie des positions chargees et toujours valables. */
    static List<BlockPos> live(ServerLevel l, String id) {
        Set<BlockPos> all = tracked(l, id);
        all.removeIf(p -> !l.isLoaded(p) || !path(l.getBlockState(p)).equals(id));
        return new ArrayList<>(all);
    }

    @SubscribeEvent
    public static void chunk(ChunkEvent.Load e) { if (e.getLevel() instanceof ServerLevel l) PENDING.add(new Pending(l, e.getChunk().getPos())); }

    @SubscribeEvent
    public static void placed(BlockEvent.NeighborNotifyEvent e) {
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        String p = path(e.getState());
        if (TRACKED.contains(p)) tracked(l, p).add(e.getPos().immutable());
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent e) {
        TRACK.clear();
        PENDING.clear();
        TURBINES.clear();
        BODIES.clear();
        OUTPUT.clear();
        DRAWN.clear();
        SESSIONS.clear();
    }

    @SubscribeEvent
    public static void tick(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        for (int i = PENDING.size(); i > 0; i--) {
            Pending p = PENDING.poll();
            if (p == null) break;
            if (p.level != l) { PENDING.add(p); continue; }
            LevelChunk c = l.getChunkSource().getChunkNow(p.pos.x(), p.pos.z());
            if (c == null) continue;
            for (BlockEntity be : c.getBlockEntities().values()) {
                String id = path(be.getBlockState());
                if (TRACKED.contains(id)) tracked(l, id).add(be.getBlockPos().immutable());
            }
        }
        if (l.tickRateManager().runsNormally()) {
            for (BlockPos p : live(l, "turbine_condenser")) sink(l, p, CONDENSER_WATER);
            for (BlockPos p : live(l, "turbine_power_port")) port(l, p);
            for (BlockPos p : live(l, "turbine_controller")) turbineTick(l, p);
            Map<BlockPos, Turbine> known = TURBINES.get(l);
            if (known != null && l.getGameTime() % 20 == 0) known.keySet().removeIf(p -> !tracked(l, "turbine_controller").contains(p));
            if (l.getGameTime() % 10 == 0) for (BlockPos p : live(l, "reactor_alarm")) alarmTick(l, p);
            UraniumNuclear.tick(l);
            UraniumMultiblocks.tick(l);
            UraniumPower.tick(l);
            UraniumComputer.tick(l);
        }
    }

    /** Raccorde un bloc aux tuyaux de refroidissement. */
    static void sink(ServerLevel l, BlockPos p, double cap) {
        BlockEntity be = l.getBlockEntity(p);
        if (be == null || be.getPersistentData().getBooleanOr("rcSink", false)) return;
        CompoundTag t = be.getPersistentData();
        t.putBoolean("rcFluid", true);
        t.putBoolean("rcSink", true);
        t.putDouble("rcCap", cap);
        be.setChanged();
        l.sendBlockUpdated(p, be.getBlockState(), be.getBlockState(), 2);
    }

    // ================================================================== reacteur
    record Out(int fe, double steam) {}

    private static final Map<BlockPos, Out> OUTPUT = new HashMap<>();
    private static final Map<BlockPos, Double> DRAWN = new HashMap<>(); // vapeur prise par les turbines depuis le dernier tick

    static CompoundTag data(Level l, BlockPos p) {
        BlockEntity be = l.isLoaded(p) ? l.getBlockEntity(p) : null;
        return be == null ? null : be.getPersistentData();
    }

    // ------------------------------------------------------------------ le corps du reacteur : 5 x 5 x 5
    static final class Body {
        boolean formed, known, signal;
        long checked = Long.MIN_VALUE / 2;
        BlockPos at;                                   // premiere place a corriger
        final Map<String, Integer> missing = new java.util.LinkedHashMap<>(); // bloc -> nombre ; « empty » : place a vider
        final List<BlockPos> taps = new ArrayList<>(), skin = new ArrayList<>(); // pieces contre un tuyau ; toutes les pieces de la coque
    }

    private static final Map<Level, Map<BlockPos, Body>> BODIES = new WeakHashMap<>();
    static Body body(Level l, BlockPos p) { return BODIES.computeIfAbsent(l, k -> new HashMap<>()).computeIfAbsent(p.immutable(), k -> new Body()); }

    /** Centre du reacteur : deux blocs derriere le pupitre, deux au-dessus. */
    static BlockPos heart(BlockPos c, Direction front) { return c.relative(front.getOpposite(), 2).above(2); }
    static BlockPos heart(Level l, BlockPos c) { return heart(c, facing(l.getBlockState(c))); }

    /** Ce qu'il faut a cette place (x vers la droite du plan, y vers le haut, z vers l'arriere, de -2 a 2) ; « » : vide, « wall » : carter ou verre. */
    static String want(int x, int y, int z) {
        if (y == -2) return x == 0 && z == -2 ? "reactor" : "reinforcedconcrete";
        if (y == 2) return x == 0 && z == 0 ? "control_rod_drive" : "wall";
        return Math.max(Math.abs(x), Math.abs(z)) == 2 ? "wall" : x == 0 && z == 0 ? "fuel_channel" : "";
    }

    static void recheck(ServerLevel l, BlockPos pos) { look(l, pos, body(l, pos)); }

    static void look(ServerLevel l, BlockPos pos, Body b) {
        if (!UraniumStructures.loaded(l, pos)) return; // a moitie charge : ne rien conclure
        b.checked = l.getGameTime();
        b.missing.clear();
        
        b.taps.clear();
        b.skin.clear();
        b.at = null;
        Direction f = facing(l.getBlockState(pos));
        BlockPos c = heart(pos, f);
        for (int y = -2; y <= 2; y++) for (int z = -2; z <= 2; z++) for (int x = -2; x <= 2; x++) {
            BlockPos p = new UraniumStructures.Cell(x, y, z).at(c, f);
            if (p.equals(pos)) continue;
            BlockState s = UraniumStructures.real(l, p);
            String want = want(x, y, z), has = path(s);
            if (want.isEmpty() ? s.isAir() : want.equals("wall") ? has.equals("reactor_casing") || has.equals("turbine_glass") : want.equals(has)) continue;
            b.missing.merge(want.isEmpty() ? "empty" : want.equals("wall") ? "reactor_casing" : want, 1, Integer::sum);
            if (b.at == null) b.at = p;
        }
        boolean was = b.formed || !b.known && is(l.getBlockState(pos), "formed"), formed = b.missing.isEmpty();
        boolean first = !b.known;
        b.known = true;
        b.formed = formed;
        set(l, pos, "formed", formed);
        if (!formed) {
            if (was || first) UraniumStructures.open(l, pos);
            return;
        }
        UraniumStructures.close(l, UraniumStructures.FISSION, pos, c, f, 0);
        if (!was) {
            sound(l, pos, "minecraft:block.beacon.activate", SoundSource.BLOCKS, 1.4f, 0.8f);
            UraniumVfx.fx(l, "build/fission_reactor", Vec3.atCenterOf(c));
        }
        // ce qui touche la coque : cables, tuyaux
        for (int y = -2; y <= 2; y++) for (int z = -2; z <= 2; z++) for (int x = -2; x <= 2; x++) {
            if (Math.max(Math.abs(x), Math.max(Math.abs(y), Math.abs(z))) < 2) continue;
            BlockPos p = new UraniumStructures.Cell(x, y, z).at(c, f);
            b.skin.add(p);
            BlockEntity be = l.getBlockEntity(p);
            if (be == null) continue;
            for (Direction d : Direction.values()) {
                BlockPos q = p.relative(d), o = q.subtract(c);
                if (Math.max(Math.abs(o.getX()), Math.max(Math.abs(o.getY()), Math.abs(o.getZ()))) <= 2 || !l.isLoaded(q)) continue;
                BlockState s = l.getBlockState(q);
                if (!p.equals(pos) && path(s).startsWith("coolantpipe")) {
                    CompoundTag t = be.getPersistentData();
                    if (!t.getBooleanOr("rcSink", false)) {
                        t.putBoolean("rcFluid", true);
                        t.putBoolean("rcSink", true);
                        t.putDouble("rcCap", 400);
                        be.setChanged();
                    }
                    if (!b.taps.contains(p)) b.taps.add(p);
                }
            }
        }
    }

    /** Un reacteur en marche touche-t-il ce bloc ? (canal d'irradiation) */
    public static boolean flux(net.minecraft.world.level.LevelAccessor w, double x, double y, double z) {
        if (!(w instanceof ServerLevel l)) return false;
        BlockPos p = BlockPos.containing(x, y, z);
        if (touched(l, p)) return true;
        UraniumMultiblocks.Kind k = UraniumMultiblocks.Kind.of(path(l.getBlockState(p)));
        if (k == UraniumMultiblocks.Kind.IRRADIATION && UraniumWorkshops.isFormed(l, p)) for (int i = 1; i < k.depth(); i++) if (touched(l, part(p, UraniumWorkshops.front(l, p, k), i, 0, 0))) return true; // le tube entier compte
        return false;
    }

    private static boolean touched(ServerLevel l, BlockPos p) {
        for (Direction d : Direction.values()) {
            BlockPos q = p.relative(d), r = path(l.getBlockState(q)).equals("reactor") ? q : UraniumStructures.reactor(l, q);
            CompoundTag t = r == null ? null : data(l, r);
            if (t != null && is(l.getBlockState(r), "on") && power(t, true) > 0) return true;
        }
        return false;
    }

    static double power(CompoundTag t, boolean burning) { return burning && !t.getBooleanOr("rcScram", false) ? (15 - num(t, "rcDepth")) / 15 : 0; }

    /** Appele a chaque tick par la procedure ReactorOnTickUpdate. */
    public static void reactorTick(ServerLevel l, BlockPos pos) {
        BlockEntity be = l.getBlockEntity(pos);
        if (!(be instanceof Container inv)) return;
        CompoundTag t = be.getPersistentData();
        if (!t.getBooleanOr("rcInit2", false)) {
            t.putBoolean("rcInit2", true);
            t.putBoolean("rcFluid", true);
            t.putBoolean("rcSink", true);
            t.putDouble("rcCap", WATER);
            t.putDouble("rcDepth", 8);
            l.sendBlockUpdated(pos, be.getBlockState(), be.getBlockState(), 2);
        }
        if (UraniumMeltdown.melting(l, pos)) return; // le coeur est perdu : plus rien ne repond
        bucket(inv, t);
        Body b = body(l, pos);
        long now = l.getGameTime();
        if (now - b.checked >= 20 || now < b.checked) look(l, pos, b);
        for (BlockPos p : b.taps) { // l'eau recue par la coque descend au pupitre
            CompoundTag w = data(l, p);
            double q = w == null ? 0 : Math.min(num(w, "rcWater"), WATER - num(t, "rcWater"));
            if (q <= 0) continue;
            w.putDouble("rcWater", num(w, "rcWater") - q);
            t.putDouble("rcWater", num(t, "rcWater") + q);
        }
        if (now % 4 == 0) { b.signal = false; if (b.formed) for (BlockPos p : b.skin) if (l.hasNeighborSignal(p)) { b.signal = true; break; } }
        // SCRAM par redstone : seulement quand le signal arrive, pour pouvoir redemarrer ensuite
        boolean signal = b.signal || l.hasNeighborSignal(pos);
        if (signal && !t.getBooleanOr("rcSignal", false) && !t.getBooleanOr("rcScram", false)) scram(l, pos, t, true);
        t.putBoolean("rcSignal", signal);

        boolean scram = t.getBooleanOr("rcScram", false);
        double burn = num(t, "burnTime");
        if (!scram && b.formed) {
            if (burn <= 0) {
                ItemStack rod = inv.getItem(0);
                boolean mox = rod.is(item("moxfuelrod"));
                if ((mox || rod.is(item("fuelrod"))) && fits(inv.getItem(1), item("spentfuelrod"))) {
                    rod.shrink(1);
                    t.putDouble("rcMox", mox ? 1 : 0);
                    burn = BURN;
                }
            }
            if (burn > 0 && num(t, "rcDepth") < 15 && --burn <= 0) {
                ItemStack out = inv.getItem(1);
                if (out.isEmpty()) inv.setItem(1, new ItemStack(item("spentfuelrod")));
                else out.grow(1);
            }
            t.putDouble("burnTime", burn);
        }
        boolean burning = burn > 0 && !scram && b.formed;
        show(l, pos, burning, (int) Math.ceil(burn / (BURN / 100.0)));

        double p = power(t, burning), mox = num(t, "rcMox"), h = num(t, "rcHeat"), tank = num(t, "rcTank"), water = num(t, "rcWater"), vent = num(t, "rcVent");
        double made = p * STEAM * (1 + MOX_BONUS * mox);
        double drawn = DRAWN.getOrDefault(pos, 0.0);
        DRAWN.remove(pos);
        tank = Math.max(0, tank - drawn) + made;
        boolean venting = vent == 1 && tank > 0 || vent == 0 && tank >= VENT_AUTO;
        if (venting) tank = Math.max(0, tank - VENT_RATE);
        tank = Math.min(TANK, tank);
        double cool = COOL_BASE + h * COOL_HEAT + (venting ? COOL_VENT : 0) + COOL_TURBINE * Math.min(1.5, drawn / STEAM);
        if (tank >= TANK && !venting) cool = 0.02; // chaudiere pleine et event ferme : la chaleur ne sort plus
        if (water > 0 && h > 50) {
            cool += COOL_WATER;
            water = Math.max(0, water - 2);
        }
        h = clamp(h + p * (HEAT_GAIN + HEAT_MOX * mox) - cool, 0, 100);
        t.putDouble("rcHeat", h);
        t.putDouble("rcTank", tank);
        t.putDouble("rcWater", water);
        be.setChanged();

        int fe = UraniumGrid.feed(l, pos, (int) (DIRECT_FE * p * (1 + MOX_BONUS * mox)));
        OUTPUT.put(pos.immutable(), new Out(fe, made));

        Direction f = facing(l.getBlockState(pos));
        BlockPos c = heart(pos, f);
        Vec3 o = Vec3.atCenterOf(b.formed ? c : pos);
        if (b.formed && now % 10 == 0) UraniumStructures.power(l, UraniumStructures.FISSION, c, f, h > ALARM_AT ? 3 : p <= 0 ? 0 : p < 0.55 ? 1 : 2);
        if (venting && now % 3 == 0) UraniumVfx.play(l, UraniumVfx.VAPOR, o.add(0, b.formed ? 2.6 : 0.6, 0).relative(f.getOpposite(), b.formed ? 0.9 : 0), new Vec3(0, 0.2, 0), 2.6, 0xF2F6F8);
        if (burning && now % 16 == 0) UraniumVfx.play(l, UraniumVfx.EMBERS, o.add(0, 1.6, 0), Vec3.ZERO, 0.9, h > ALARM_AT ? UraniumVfx.FAULT : UraniumVfx.URANIUM);
        if (h > ALARM_AT && now % 6 == 0) UraniumVfx.puffs(l, ParticleTypes.LARGE_SMOKE, o.x, o.y + (b.formed ? 1.6 : 0.6), o.z, 3, 0.7, 0.2, 0.7, 0.02);
        if (!scram && h >= AUTO_SCRAM_AT && t.getBooleanOr("rcAuto", false) && alarmNear(l, pos)) scram(l, pos, t, true);
        if (h >= 100) UraniumMeltdown.start(l, b.formed ? c : pos);
    }

    private static boolean fits(ItemStack slot, Item it) { return slot.isEmpty() || slot.is(it) && slot.getCount() < slot.getMaxStackSize(); }

    private static void bucket(Container inv, CompoundTag t) {
        ItemStack in = inv.getItem(2), out = inv.getItem(3);
        if (!in.is(Items.WATER_BUCKET) || num(t, "rcWater") > WATER - 1000 || !(out.isEmpty() || out.is(Items.BUCKET) && out.getCount() < 16)) return;
        in.shrink(1);
        if (out.isEmpty()) inv.setItem(3, new ItemStack(Items.BUCKET));
        else out.grow(1);
        t.putDouble("rcWater", num(t, "rcWater") + 1000);
    }

    /** Proprietes visibles du bloc : allume, combustible restant en %. */
    private static void show(ServerLevel l, BlockPos pos, boolean on, int burn) {
        BlockState s = l.getBlockState(pos), n = with(s, "on", on);
        if (n.getBlock().getStateDefinition().getProperty("burn") instanceof IntegerProperty ip) n = n.setValue(ip, (int) clamp(burn, 0, 100));
        if (n != s) l.setBlock(pos, n, 2);
    }

    static void scram(ServerLevel l, BlockPos pos, CompoundTag t, boolean on) {
        t.putBoolean("rcScram", on);
        if (on) {
            t.putDouble("rcDepth", 15);
            sound(l, pos, "minecraft:block.piston.extend", SoundSource.BLOCKS, 1, 0.5f);
            sound(l, pos, "minecraft:block.beacon.deactivate", SoundSource.BLOCKS, 1.4f, 0.7f);
        }
    }

    static boolean alarmNear(ServerLevel l, BlockPos pos) {
        for (BlockPos a : tracked(l, "reactor_alarm")) if (a.closerThan(pos, ALARM_RANGE)) return true;
        return false;
    }

    static List<BlockPos> reactorsNear(ServerLevel l, BlockPos p, double range) {
        List<BlockPos> out = new ArrayList<>();
        for (BlockPos r : live(l, "reactor")) if (r.closerThan(p, range)) out.add(r);
        out.sort((a, b) -> { int c = Double.compare(a.distSqr(p), b.distSqr(p)); return c != 0 ? c : a.compareTo(b); });
        return out;
    }

    private static void alarmTick(ServerLevel l, BlockPos pos) {
        boolean ring = false, lost = false;
        for (BlockPos r : reactorsNear(l, pos, ALARM_RANGE)) {
            CompoundTag t = data(l, r);
            if (t == null) continue;
            lost |= UraniumMeltdown.melting(l, r);
            ring |= num(t, "rcHeat") >= ALARM_AT;
        }
        boolean on = ring || lost;
        // elle clignote
        set(l, pos, "active", on && l.getGameTime() / 10 % 2 == 0);
        if (on && l.getGameTime() % 30 == 0) sound(l, pos, "reactor_alarm", SoundSource.BLOCKS, 2.5f, lost ? 1.15f : 1);
    }

    // ================================================================== turbine
    static final class Turbine {
        boolean formed;
        String problem = "";
        BlockPos at;                       // premier bloc qui manque
        int casings, rotors;               // pieces deja en place
        final List<BlockPos> condensers = new ArrayList<>(), ports = new ArrayList<>();
        List<BlockPos> reactors = List.of();
        double rpm, flow, eff, sentRpm;
        int fe;
        boolean full, wet;
        long checked = Long.MIN_VALUE / 2;
    }

    private static final Map<Level, Map<BlockPos, Turbine>> TURBINES = new WeakHashMap<>();

    static Turbine turbine(Level l, BlockPos p) { return TURBINES.computeIfAbsent(l, k -> new HashMap<>()).computeIfAbsent(p.immutable(), k -> new Turbine()); }

    static final Set<String> SHELL = Set.of("turbine_casing", "turbine_glass", "turbine_condenser", "turbine_power_port");

    /** Position dans la turbine : i vers l'arriere, r vers la droite, u vers le haut. */
    static BlockPos part(BlockPos c, Direction front, int i, int r, int u) {
        return c.relative(front.getOpposite(), i).relative(front.getClockWise(), r).above(u);
    }

    private static void check(ServerLevel l, BlockPos c, Turbine t) {
        if (!UraniumStructures.loaded(l, c)) return; // a moitie charge : ne rien conclure
        t.condensers.clear();
        t.ports.clear();
        List<BlockPos> rotors = new ArrayList<>();
        t.casings = t.rotors = 0;
        t.at = null;
        String bad = "";
        Direction f = facing(l.getBlockState(c));
        for (int i = 0; i < LENGTH; i++) for (int u = -1; u <= 1; u++) for (int r = -1; r <= 1; r++) {
            if (i == 0 && u == 0 && r == 0) continue;
            BlockPos p = part(c, f, i, r, u);
            String has = path(UraniumStructures.real(l, p));
            String want = u != 0 || r != 0 ? "shell" : i == LENGTH - 1 ? "turbine_inlet" : "turbine_rotor";
            boolean ok = want.equals("shell") ? SHELL.contains(has) : want.equals(has);
            if (ok) {
                if (want.equals("shell")) t.casings++;
                if (want.equals("turbine_rotor")) { t.rotors++; rotors.add(p); }
                if (has.equals("turbine_condenser")) t.condensers.add(p);
                if (has.equals("turbine_power_port")) t.ports.add(p);
            } else if (t.at == null) {
                t.at = p;
                bad = want.equals("shell") ? "Casing or glass missing" : want.equals("turbine_rotor") ? "Rotor missing" : "Steam inlet missing";
            }
        }
        if (t.at == null && t.condensers.isEmpty()) bad = "Swap a casing for a condenser";
        else if (t.at == null && t.ports.isEmpty()) bad = "Swap a casing for a power port";
        boolean formed = bad.isEmpty();
        t.problem = bad;
        boolean was = t.formed || is(l.getBlockState(c), "formed");
        if (formed && !t.formed) sound(l, c, "minecraft:block.beacon.activate", SoundSource.BLOCKS, 1, 0.8f);
        t.formed = formed;
        // « formed » cachait le rotor des turbines d'avant le grand modele : il doit etre visible quand la coque s'ouvre
        for (BlockPos p : rotors) { BlockState s = l.getBlockState(p); if (path(s).equals("turbine_rotor")) { BlockState n = with(face(s, f), "formed", false); if (n != s) l.setBlock(p, n, 2); } }
        set(l, c, "formed", formed);
        if (formed) UraniumStructures.close(l, UraniumStructures.TURBINE, c, part(c, f, 2, 0, 0), f, 0);
        else if (was) UraniumStructures.open(l, c);
        t.reactors = formed ? steamSources(l, part(c, f, LENGTH - 1, 0, 0)) : List.of();
    }

    /** Reacteurs relies a une arrivee de vapeur, directement ou par des conduites. */
    private static List<BlockPos> steamSources(ServerLevel l, BlockPos inlet) {
        List<BlockPos> out = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> todo = new ArrayDeque<>();
        todo.add(inlet);
        seen.add(inlet);
        while (!todo.isEmpty() && seen.size() < DUCTS * 7) {
            BlockPos p = todo.poll();
            for (Direction d : Direction.values()) {
                BlockPos q = p.relative(d);
                if (!l.isLoaded(q) || !seen.add(q)) continue;
                String id = path(l.getBlockState(q));
                if (id.equals("steam_duct")) todo.add(q);
                else {
                    BlockPos r = id.equals("reactor") ? q : UraniumStructures.reactor(l, q);
                    if (r != null && !out.contains(r)) out.add(r);
                }
            }
        }
        return out;
    }

    private static void turbineTick(ServerLevel l, BlockPos c) {
        Turbine t = turbine(l, c);
        long now = l.getGameTime();
        if (now - t.checked >= 20 || now < t.checked) {
            t.checked = now;
            check(l, c, t);
        }
        CompoundTag d = data(l, c);
        if (d == null) return;
        if (t.sentRpm == 0 && t.rpm == 0 && num(d, "rpm") > 0) t.rpm = num(d, "rpm"); // apres un rechargement

        List<EnergyHandler> ports = new ArrayList<>();
        long room = 0;
        if (t.formed) for (BlockPos p : t.ports) {
            EnergyHandler h = UraniumGrid.energy(l, p, null);
            if (h == null) continue;
            ports.add(h);
            room += h.getCapacityAsLong() - h.getAmountAsLong();
        }
        t.full = t.formed && room < MAX_FLOW * FE_PER_STEAM;
        double flow = 0;
        if (t.formed && !t.full) {
            for (BlockPos r : t.reactors) {
                CompoundTag rt = data(l, r);
                if (rt == null) continue;
                double had = DRAWN.getOrDefault(r, 0.0), tank = num(rt, "rcTank") - had;
                double take = Math.min(MAX_FLOW - flow, Math.max(0, tank) * 0.02); // reste ~8000 de vapeur en reserve en regime etabli
                if (take < 0.05) continue;
                DRAWN.put(r.immutable(), had + take);
                flow += take;
            }
        }
        t.flow = flow;
        t.wet = true;
        if (flow > 0) {
            double need = flow / STEAM_PER_WATER;
            for (BlockPos p : t.condensers) {
                CompoundTag w = data(l, p);
                if (w == null || need <= 0) continue;
                double use = Math.min(need, num(w, "rcWater"));
                if (use > 0) { w.putDouble("rcWater", num(w, "rcWater") - use); need -= use; }
            }
            t.wet = need <= 1e-6;
        }
        double target = RPM * Math.min(1, flow / (STEAM * 0.5));
        t.rpm += (target - t.rpm) * INERTIA;
        if (t.rpm < 1) t.rpm = 0;
        t.eff = (t.wet ? 1 : DRY) * clamp(t.rpm / Math.max(1, target), 0, 1);
        int fe = (int) (flow * FE_PER_STEAM * t.eff);
        t.fe = 0;
        if (fe > 0) try (Transaction tx = Transaction.openRoot()) {
            int left = fe;
            for (EnergyHandler h : ports) left -= h.insert(left, tx);
            tx.commit();
            t.fe = fe - left;
        }
        if (now % 10 == 0 && Math.abs(t.rpm - t.sentRpm) > 5 || t.rpm == 0 && t.sentRpm != 0) {
            t.sentRpm = t.rpm;
            d.putDouble("rpm", t.rpm);
            BlockState s = l.getBlockState(c);
            l.sendBlockUpdated(c, s, s, 2);
        }
        if (t.formed && now % 10 == 0) { Direction f = facing(l.getBlockState(c)); UraniumStructures.power(l, UraniumStructures.TURBINE, part(c, f, 2, 0, 0), f, t.rpm <= 0 ? 0 : t.rpm < RPM / 2 ? 1 : 2); }
        if (t.rpm > 60 && now % 40 == 0) sound(l, part(c, facing(l.getBlockState(c)), 2, 0, 0), "turbine_hum", SoundSource.BLOCKS, (float) (0.4 + t.rpm / RPM), (float) (0.55 + 0.5 * t.rpm / RPM));
        if (!t.wet && now % 5 == 0) for (BlockPos p : t.condensers) UraniumVfx.play(l, UraniumVfx.VAPOR, new Vec3(p.getX() + 0.5, p.getY() + 1.1, p.getZ() + 0.5), new Vec3(0, 0.08, 0), 1.6, 0xF2F6F8);
    }

    /** Sortie electrique : vide sa reserve dans les cables qui la touchent. */
    private static void port(ServerLevel l, BlockPos p) {
        BlockEntity be = l.getBlockEntity(p);
        if (be == null) return;
        UraniumGrid.acceptCables(be);
        EnergyHandler h = UraniumGrid.energy(l, p, null);
        if (h == null || h.getAmountAsLong() <= 0) return;
        int sent = UraniumGrid.feed(l, p, (int) Math.min(100_000, h.getAmountAsLong()));
        if (sent > 0) try (Transaction tx = Transaction.openRoot()) {
            h.extract(sent, tx);
            tx.commit();
        }
    }

    // ================================================================== ecrans : qui regarde quoi
    static final int V_REACTOR = 0, V_TURBINE = 1;
    static final int VENT = 0, SCRAM = 1, DEPTH = 2, AUTO = 3, DISMANTLE = 4, NEXT = 5, CLOSE = 6, SHOW = 7;

    record Session(int kind, BlockPos from, BlockPos target) {}

    static final Map<UUID, Session> SESSIONS = new HashMap<>();

    /** Devant l'ecran, ou depuis un PC (UraniumComputer). */
    private static boolean near(ServerPlayer p, BlockPos from) { return from.closerToCenterThan(p.position(), 8) || UraniumComputer.reaches(p, from); }

    public record View(int kind, boolean open, long pos, CompoundTag data) implements CustomPacketPayload {
        public static final Type<View> TYPE = new Type<>(id("reactor_view"));
        public static final StreamCodec<RegistryFriendlyByteBuf, View> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, View::kind, ByteBufCodecs.BOOL, View::open,
                ByteBufCodecs.VAR_LONG, View::pos, ByteBufCodecs.TRUSTED_COMPOUND_TAG, View::data, View::new);
        @Override public Type<View> type() { return TYPE; }
    }

    public record Order(int op, long pos, int value) implements CustomPacketPayload {
        public static final Type<Order> TYPE = new Type<>(id("reactor_order"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Order> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Order::op, ByteBufCodecs.VAR_LONG, Order::pos,
                ByteBufCodecs.VAR_INT, Order::value, Order::new);
        @Override public Type<Order> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("reactor1");
        r.playToClient(View.TYPE, View.CODEC, (p, ctx) -> ctx.enqueueWork(() -> UraniumReactorClient.accept(p)));
        r.playToServer(Order.TYPE, Order.CODEC, (p, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer sp) order(sp, p); }));
        r.playToClient(UraniumMeltdown.Msg.TYPE, UraniumMeltdown.Msg.CODEC, (p, ctx) -> ctx.enqueueWork(() -> UraniumMeltdown.Client.accept(p)));
        r.playToClient(UraniumNuclear.Dose.TYPE, UraniumNuclear.Dose.CODEC, (p, ctx) -> ctx.enqueueWork(() -> UraniumNuclear.Client.accept(p)));
    }

    static CompoundTag reactorView(ServerLevel l, BlockPos p, BlockPos monitor) {
        CompoundTag t = data(l, p), v = new CompoundTag();
        if (t == null) return v;
        for (String k : new String[]{"rcHeat", "rcTank", "rcWater", "rcDepth", "rcVent", "rcMox", "burnTime"}) v.putFloat(k, (float) num(t, k));
        v.putBoolean("scram", t.getBooleanOr("rcScram", false));
        v.putBoolean("auto", t.getBooleanOr("rcAuto", false));
        v.putBoolean("alarm", alarmNear(l, p));
        v.putInt("melt", UraniumMeltdown.left(l, p));
        Body b = body(l, p);
        v.putBoolean("formed", b.formed || !b.known);
        StringBuilder need = new StringBuilder();
        for (Map.Entry<String, Integer> x : b.missing.entrySet()) need.append(need.isEmpty() ? "" : ";").append(x.getKey()).append('=').append(x.getValue());
        v.putString("need", need.toString());
        BlockState s = l.getBlockState(p);
        v.putBoolean("on", is(s, "on"));
        Out o = OUTPUT.getOrDefault(p, new Out(0, 0));
        v.putInt("fe", o.fe);
        v.putFloat("steam", (float) o.steam);
        int n = 0, fe = 0;
        double rpm = 0, flow = 0;
        for (Map.Entry<BlockPos, Turbine> x : TURBINES.getOrDefault(l, Map.of()).entrySet()) if (x.getValue().formed && x.getValue().reactors.contains(p) && l.isLoaded(x.getKey())) {
            n++;
            fe += x.getValue().fe;
            flow += x.getValue().flow;
            rpm = Math.max(rpm, x.getValue().rpm);
        }
        v.putInt("turbines", n);
        v.putInt("turbineFe", fe);
        v.putFloat("turbineFlow", (float) flow);
        v.putFloat("turbineRpm", (float) rpm);
        v.putInt("x", p.getX());
        v.putInt("y", p.getY());
        v.putInt("z", p.getZ());
        if (monitor != null) {
            List<BlockPos> all = reactorsNear(l, monitor, MONITOR_RANGE);
            v.putInt("count", all.size());
            v.putInt("index", all.indexOf(p) + 1);
        }
        return v;
    }

    static CompoundTag turbineView(ServerLevel l, BlockPos p) {
        Turbine t = turbine(l, p);
        CompoundTag v = new CompoundTag();
        v.putBoolean("formed", t.formed);
        v.putString("problem", t.problem);
        if (t.at != null) v.putString("at", t.at.getX() + " " + t.at.getY() + " " + t.at.getZ());
        v.putInt("casings", t.casings);
        v.putInt("rotors", t.rotors);
        v.putInt("condensers", t.condensers.size());
        v.putInt("ports", t.ports.size());
        v.putInt("reactors", t.reactors.size());
        v.putFloat("rpm", (float) t.rpm);
        v.putFloat("flow", (float) t.flow);
        v.putFloat("eff", (float) t.eff);
        v.putInt("fe", t.fe);
        v.putBoolean("full", t.full);
        v.putBoolean("wet", t.wet);
        double water = 0;
        long stored = 0, cap = 0;
        for (BlockPos c : t.condensers) { CompoundTag w = data(l, c); if (w != null) water += num(w, "rcWater"); }
        for (BlockPos c : t.ports) {
            EnergyHandler h = l.isLoaded(c) ? UraniumGrid.energy(l, c, null) : null;
            if (h != null) { stored += h.getAmountAsLong(); cap += h.getCapacityAsLong(); }
        }
        v.putFloat("water", (float) (t.condensers.isEmpty() ? 0 : water / (t.condensers.size() * CONDENSER_WATER)));
        v.putLong("stored", stored);
        v.putLong("cap", cap);
        return v;
    }

    @SubscribeEvent
    public static void push(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 3 != 0) return;
        if (p.containerMenu instanceof ReactorcontrolguiMenu m) {
            BlockPos at = new BlockPos(m.x, m.y, m.z);
            PacketDistributor.sendToPlayer(p, new View(V_REACTOR, false, at.asLong(), reactorView((ServerLevel) p.level(), at, null)));
            return;
        }
        Session s = SESSIONS.get(p.getUUID());
        if (s != null) send(p, s, false);
    }

    private static void send(ServerPlayer p, Session s, boolean open) {
        ServerLevel l = (ServerLevel) p.level();
        boolean ok = p.isAlive() && near(p, s.from) && l.isLoaded(s.target)
                && path(l.getBlockState(s.target)).equals(s.kind == V_REACTOR ? "reactor" : "turbine_controller");
        CompoundTag v = !ok ? new CompoundTag() : s.kind == V_REACTOR ? reactorView(l, s.target, s.from) : turbineView(l, s.target);
        if (!ok) {
            SESSIONS.remove(p.getUUID());
            v.putBoolean("closed", true);
        }
        PacketDistributor.sendToPlayer(p, new View(s.kind, open && ok, s.target.asLong(), v));
    }

    static void order(ServerPlayer p, Order o) {
        ServerLevel l = (ServerLevel) p.level();
        if (o.op == CLOSE) { SESSIONS.remove(p.getUUID()); return; }
        Session s = SESSIONS.get(p.getUUID());
        // la cible vient du serveur, jamais du paquet
        BlockPos at = p.containerMenu instanceof ReactorcontrolguiMenu m && m.stillValid(p) ? new BlockPos(m.x, m.y, m.z)
                : s != null && near(p, s.from) ? s.target : null;
        if (at == null || !l.isLoaded(at)) return;
        if (o.op == SHOW && s != null && s.kind == V_TURBINE) {
            Turbine t = turbine(l, at);
            if (t.at != null) mark(l, p, t.at);
            return;
        }
        if (o.op == NEXT && s != null && s.kind == V_REACTOR) {
            List<BlockPos> all = reactorsNear(l, s.from, MONITOR_RANGE);
            if (all.isEmpty()) return;
            Session n = new Session(V_REACTOR, s.from, all.get(Math.floorMod(all.indexOf(at) + (o.value < 0 ? -1 : 1), all.size())));
            SESSIONS.put(p.getUUID(), n);
            CompoundTag md = data(l, s.from);
            if (md != null) md.putLong("target", n.target.asLong());
            send(p, n, false);
            return;
        }
        if (!path(l.getBlockState(at)).equals("reactor") || UraniumMeltdown.melting(l, at)) return;
        if (o.op == SHOW) { Body b = body(l, at); if (b.at != null) mark(l, p, b.at); return; }
        CompoundTag t = data(l, at);
        if (t == null) return;
        switch (o.op) {
            case VENT -> t.putDouble("rcVent", clamp(o.value, 0, 2));
            case SCRAM -> scram(l, at, t, !t.getBooleanOr("rcScram", false));
            case DEPTH -> { if (!t.getBooleanOr("rcScram", false)) t.putDouble("rcDepth", clamp(o.value, 0, 15)); }
            case AUTO -> t.putBoolean("rcAuto", !t.getBooleanOr("rcAuto", false) && alarmNear(l, at));
            case DISMANTLE -> {
                if (s != null || !t.getBooleanOr("rcScram", false) || num(t, "rcHeat") >= 20) return;
                p.closeContainer();
                UraniumStructures.open(l, at); // la coque redevient des blocs, le pupitre est rendu
                l.destroyBlock(at, true, p);
            }
            default -> { }
        }
        BlockEntity be = l.getBlockEntity(at);
        if (be != null) be.setChanged();
    }

    /** Montre au joueur l'endroit ou il manque un bloc. */
    static void mark(ServerLevel l, ServerPlayer p, BlockPos at) {
        DustParticleOptions dust = new DustParticleOptions(0xFFB020, 1.2f);
        for (int i = 0; i <= 8; i++) for (int a = 0; a < 2; a++) for (int b = 0; b < 2; b++) {
            double k = i / 8.0;
            UraniumVfx.puffs(l, p, dust, true, true, at.getX() + k, at.getY() + a, at.getZ() + b, 1, 0, 0, 0, 0);
            UraniumVfx.puffs(l, p, dust, true, true, at.getX() + a, at.getY() + k, at.getZ() + b, 1, 0, 0, 0, 0);
            UraniumVfx.puffs(l, p, dust, true, true, at.getX() + a, at.getY() + b, at.getZ() + k, 1, 0, 0, 0, 0);
        }
    }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOW) // apres le verrouillage de l'arbre technologique
    public static void use(PlayerInteractEvent.RightClickBlock e) {
        if (e.isCanceled()) return;
        String id = path(e.getLevel().getBlockState(e.getPos()));
        boolean panel = id.equals("turbine_controller") || id.equals("reactor_monitor");
        if (!panel || e.getEntity().isShiftKeyDown() && !e.getItemStack().isEmpty()) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l)) return;
        BlockPos at = e.getPos().immutable();
        if (id.equals("turbine_controller")) { openTurbine(p, l, at); return; }
        List<BlockPos> all = reactorsNear(l, at, MONITOR_RANGE);
        if (all.isEmpty()) {
            p.sendOverlayMessage(Component.literal("§eNo reactor within " + MONITOR_RANGE + " blocks of this monitor."));
            return;
        }
        CompoundTag md = data(l, at);
        BlockPos last = md == null ? null : BlockPos.of(md.getLongOr("target", 0));
        Session s = new Session(V_REACTOR, at, last != null && all.contains(last) ? last : all.get(0));
        SESSIONS.put(p.getUUID(), s);
        send(p, s, true);
    }

    /** Ecran de la turbine : depuis son pupitre ou n'importe quelle piece de sa coque. */
    static void openTurbine(ServerPlayer p, ServerLevel l, BlockPos at) {
        Turbine t = turbine(l, at);
        check(l, at, t);
        Session s = new Session(V_TURBINE, at, at);
        if (t.at != null) mark(l, p, t.at);
        SESSIONS.put(p.getUUID(), s);
        send(p, s, true);
    }
}
