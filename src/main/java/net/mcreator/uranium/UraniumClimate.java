package net.mcreator.uranium;

import it.unimi.dsi.fastutil.longs.LongArrayFIFOQueue;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

/*
 * Climatisation industrielle des salles informatiques (2026-12-23, demande de Paul).
 * Element MCreator "Code personnalise" verrouille. Les blocs et la telecommande sont des elements MCreator
 * (dossier computing/climatisation) ; ce fichier les retrouve par leur NOM DE REGISTRE, comme UraniumStorage.
 *
 *  - UraniumClimate        : monde, salles, chaleur, circuits, energie, pannes, reseau (ce fichier)
 *  - UraniumClimateR32     : proprietes du R32 et cycle frigorifique (calculs seuls)
 *  - UraniumClimateClient  : ecrans, telecommande, flux d'air (client)
 *
 * Aucun fichier existant du stockage n'est modifie. Le ralentissement et la coupure d'un reseau trop chaud passent par
 * UraniumStorage.TICKING : avant le tick du stockage (priorite HIGHEST) les blocs en pause sont retires de la liste,
 * apres (LOWEST) ils y sont remis.
 *
 * Unites : C, kW, kJ. 1 kW = 4 FE/t (FE_PER_KW). Toute l'electricite consommee dans une salle y devient de la chaleur.
 * Le temps thermique est accelere (TIME) pour qu'une salle reagisse en une ou deux minutes.
 */
@EventBusSubscriber(modid = UraniumClimate.MODID)
public final class UraniumClimate {
    public static final String MODID = "uranium";

    static Identifier id(String p) { return Identifier.fromNamespaceAndPath(MODID, p); }

    // ===================================================================== noms de registre (a ne pas changer)
    static final String RACK = "server_rack", INDOOR = "climate_indoor_unit", OUTDOOR = "climate_outdoor_unit",
            CEILING = "climate_ceiling_unit", PLANT = "climate_plant_controller", PANEL = "climate_panel", LINE = "refrigerant_line", REMOTE = "climate_remote";
    static final String PART_MOTOR = "electric_motor", PART_BOARD = "circuit_board", PART_COIL = "copper_coil";

    // ===================================================================== reglages (equilibrage)
    static final double FE_PER_KW = 4;
    static final int STEP = 10;                    // un pas de simulation toutes les 10 ticks
    static final double DT = STEP / 20.0, TIME = 16;
    static final int MAX_CELLS = 16384;            // au-dela, la piece est consideree comme ouverte
    static final double UNIT_KW = 15, OUTDOOR_KW = 30; // une unite et un groupe simples
    static final double CEILING_SIZE = 3, PLANT_SIZE = 8; // unite de plafond : 45 kW ; centrale : 240 kW
    /** Salle agreable : les joueurs y guerissent, les machines y vont plus vite, les cultures y poussent. */
    static final double NICE_LOW = 18, NICE_HIGH = 26;
    static final double UA_WALL = 0.003;          // kW/K par face de mur
    static final double SLOW_AT = 45, SLOW_END = 41, STOP_AT = 58, STOP_END = 43;
    static final double RACK_IDLE = 0.4, RACK_CPU = 2.2, RACK_GPU = 3.4, RACK_SLOW = 90, RACK_STOP = 105;
    static final double FAULT_CHANCE = DT / 7200;  // en moyenne une panne toutes les 2 h de marche par appareil
    static final int REMOTE_RANGE = 48, HISTORY = 180, HISTORY_TICKS = 100;
    static final int SET_MIN = 16, SET_MAX = 30;
    /** Eco : personne dans la piece depuis ECO_WAIT, la consigne se relache de ECO_GAP degres. Turbo : BOOST_TIME secondes au plus, BOOST fois la puissance. */
    static final double ECO_GAP = 3, BOOST = 1.5, BOOST_TIME = 300;
    static final int ECO_WAIT = 600;
    /** Ce qui brule ou tourne dans une piece la chauffe ; BURN_MAX kW en tout, pour qu'un lac de lave ne soit pas sans remede. */
    static final double MACHINE_KW = 2, BURN_MAX = 20;
    static final double[] FAN_LEVEL = { 0, 0.4, 0.7, 1 };

    static final int COOL = 0, AUTO = 1, FAN = 2, HEAT = 3, DRY = 4;
    /** Debit d'air d'une unite simple, en kW par degre (3100 m3/h). Filtre colmate : un tiers de moins, en 10 h de ventilation. */
    static final double AIR = 1.05, CLOG = 0.35, CLOG_TIME = 36000;
    static final int F_FAN = 1, F_PROBE = 2, F_UNIT = 4, F_COMM = 8, F_COMPRESSOR = 16, F_LEAK = 32;
    static final int[] INDOOR_FAULTS = { F_FAN, F_PROBE, F_UNIT, F_COMM }, OUTDOOR_FAULTS = { F_COMPRESSOR, F_FAN, F_LEAK };

    static String faultName(int f, boolean outdoor) {
        return switch (f) {
            case F_FAN -> outdoor ? "condenser fan failure" : "fan failure";
            case F_PROBE -> "temperature probe fault";
            case F_UNIT -> "out of service";
            case F_COMM -> "communication lost";
            case F_COMPRESSOR -> "compressor unavailable";
            default -> "low R32 charge";
        };
    }

    static String partFor(int f) {
        return switch (f) {
            case F_PROBE, F_COMM -> PART_BOARD;
            case F_LEAK -> PART_COIL;
            default -> PART_MOTOR;
        };
    }

    static double clamp(double v, double a, double b) { return v < a ? a : Math.min(v, b); }

    // ===================================================================== roles des blocs
    enum Kind { RACK, INDOOR, OUTDOOR, PANEL, LINE }

    private static volatile Map<Block, Kind> KINDS;

    static Kind kind(BlockState s) {
        Map<Block, Kind> m = KINDS;
        if (m == null) {
            m = new IdentityHashMap<>();
            put(m, RACK, Kind.RACK);
            put(m, INDOOR, Kind.INDOOR);
            put(m, CEILING, Kind.INDOOR);
            put(m, OUTDOOR, Kind.OUTDOOR);
            put(m, PLANT, Kind.OUTDOOR);
            put(m, PANEL, Kind.PANEL);
            put(m, LINE, Kind.LINE);
            for (String sh : UraniumStorage.CABLE_SHAPES) put(m, LINE + "_" + sh, Kind.LINE);
            KINDS = m;
        }
        return m.get(s.getBlock());
    }

    private static void put(Map<Block, Kind> m, String n, Kind k) {
        Block b = UraniumStorage.block(n);
        if (b != null) m.put(b, k);
    }

    // ===================================================================== liaison frigorifique : forme du tuyau (memes 13 formes que le cable de stockage)
    private static volatile UraniumStorage.CableForm[] LINES;

    private static UraniumStorage.CableForm[] lines() {
        if (LINES != null) return LINES;
        UraniumStorage.CableForm[] t = new UraniumStorage.CableForm[64];
        t[0] = new UraniumStorage.CableForm(UraniumStorage.block(LINE), null);
        for (String sh : UraniumStorage.CABLE_SHAPES) {
            Block b = UraniumStorage.block(LINE + "_" + sh);
            if (b == null) continue;
            for (Direction f : Direction.values()) {
                int[] r = UraniumStorage.rotationOf(f);
                int mask = 0;
                for (char c : sh.toCharArray()) mask |= 1 << UraniumStorage.rotY(UraniumStorage.rotX(UraniumStorage.letter(c), r[0]), r[1]).ordinal();
                if (t[mask] == null) t[mask] = new UraniumStorage.CableForm(b, f);
            }
        }
        return LINES = t;
    }

    static boolean carriesR32(BlockGetter l, BlockPos p) {
        Kind k = kind(l.getBlockState(p));
        return k == Kind.LINE || k == Kind.INDOOR || k == Kind.OUTDOOR || plant(l, p) != null;
    }

    /** La centrale dont ce bloc est une piece, ou null. */
    static BlockPos plant(BlockGetter l, BlockPos p) { return l.getBlockEntity(p) instanceof UraniumStructures.PartEntity e && e.id.equals(PLANT) ? e.home : null; }

    static void updateLine(Level l, BlockPos pos) {
        if (!l.isLoaded(pos)) return;
        BlockState s = l.getBlockState(pos);
        if (kind(s) != Kind.LINE) return;
        int mask = 0;
        for (Direction d : Direction.values()) if (l.isLoaded(pos.relative(d)) && carriesR32(l, pos.relative(d))) mask |= 1 << d.ordinal();
        UraniumStorage.CableForm f = lines()[mask];
        if (f == null || f.block() == null) return;
        BlockState ns = f.block().defaultBlockState();
        if (f.facing() != null && ns.hasProperty(BlockStateProperties.FACING)) ns = ns.setValue(BlockStateProperties.FACING, f.facing());
        if (ns != s) l.setBlock(pos, ns, Block.UPDATE_CLIENTS);
    }

    // ===================================================================== appareils
    abstract static class Device {
        final BlockPos pos;
        final Direction facing;
        int faults, tests; // tests : pannes declenchees depuis le tableau de bord, annulables sans piece
        boolean dirty;
        Room room;

        Device(BlockPos pos, BlockState s) {
            this.pos = pos.immutable();
            this.facing = UraniumStorage.facing(s);
        }

        boolean has(int f) { return (faults & f) != 0; }

        void read(CompoundTag t) {
            faults = t.getIntOr("faults", 0);
            tests = t.getIntOr("tests", 0);
        }

        void write(CompoundTag t) {
            t.putInt("faults", faults);
            t.putInt("tests", tests);
        }

        String at() { return pos.getX() + " " + pos.getY() + " " + pos.getZ(); }
    }

    static final class Rack extends Device {
        boolean on = true, powered, hot, built = true; // built : sa colonne est complete, ou baie d'avant
        int load = -1; // -1 : AUTO (suit sa tache), sinon 0 a 100 %, pour essayer le refroidissement
        int task, cpus, gpus, rams; // tache et sommes des paliers de ses pieces : UraniumRack
        boolean busy; // sa tache a du travail
        double fix; // secondes deja passees sur le disque a reparer
        double cpu, gpu, temp = 20, inlet = 20, kw, owed;

        Rack(BlockPos p, BlockState s) { super(p, s); }

        @Override void read(CompoundTag t) {
            super.read(t);
            on = t.getBooleanOr("on", true);
            load = t.getIntOr("load", -1);
            task = t.getIntOr("task", 0);
            fix = t.getDoubleOr("fix", 0);
            temp = t.getDoubleOr("temp", 20);
        }

        @Override void write(CompoundTag t) {
            super.write(t);
            t.putBoolean("on", on);
            t.putInt("load", load);
            t.putInt("task", task);
            t.putDouble("fix", fix);
            t.putDouble("temp", temp);
        }

        boolean running() { return on && built && powered && !hot && (room == null || room.stage < 2); }

        boolean slowed() { return temp > RACK_SLOW || room != null && room.stage == 1; }

        void step(ServerLevel l) {
            inlet = (room == null ? 20 : room.inlet(pos)) - (l.isLoaded(pos) ? UraniumDatacenter.chill(l, pos) : 0);
            UraniumRack.read(l, this);
            boolean run = running();
            double c, g;
            busy = run && load < 0 && UraniumRack.work(l, this);
            if (load >= 0) c = g = load / 100.0;
            else {
                boolean gpuWork = task != UraniumRack.CRAFT;
                c = 0.08 + (busy ? gpuWork ? 0.4 : 0.85 : 0) + Math.min(0.1, room == null ? 0 : room.buses * 0.02);
                g = 0.04 + (busy ? gpuWork ? 0.9 : 0.7 : 0);
            }
            if (slowed()) { c = Math.min(c, 0.5); g = Math.min(g, 0.5); }
            if (!run) c = g = 0;
            cpu += clamp(c - cpu, -0.15, 0.1);
            gpu += clamp(g - gpu, -0.15, 0.1);
            kw = run ? RACK_IDLE + RACK_CPU * cpu * (1 + 0.06 * cpus) + RACK_GPU * gpu * (1 + 0.06 * gpus) + 0.03 * rams : 0;
            temp += (inlet + (kw > 0 ? 6 : 0) + 7 * kw - temp) * DT / 6;
            if (temp > RACK_STOP) hot = true;
            if (temp < 60) hot = false;
        }
    }

    static final class Indoor extends Device {
        boolean on = true, cooling, heating; // heating : l'unite demande du chaud, pas du froid
        int mode = AUTO, setpoint = 22, fan; // fan 0 = AUTO, 1 a 3
        final double size; // 1 : unite murale, CEILING_SIZE : unite de plafond
        boolean eco;
        double latent, filter; // latent : part de cool qui condense l'eau de l'air ; filter : 0 propre, 1 colmate
        double boost, recovered; // boost : secondes de turbo qui restent ; recovered : kW recus d'une autre piece du circuit
        double demand, fanSpeed, cool, supply = 20, probe = 20, integral, overload; // cool : kW retires a la salle, negatif en chauffage
        Circuit circuit;

        Indoor(BlockPos p, BlockState s) { super(p, s); size = UraniumReactor.path(s).equals(CEILING) ? CEILING_SIZE : 1; }

        @Override void read(CompoundTag t) {
            super.read(t);
            on = t.getBooleanOr("on", true);
            mode = t.getIntOr("mode", AUTO);
            setpoint = t.getIntOr("set", 22);
            fan = t.getIntOr("fan", 0);
            eco = t.getBooleanOr("eco", false);
            filter = t.getDoubleOr("filter", 0);
        }

        @Override void write(CompoundTag t) {
            super.write(t);
            t.putBoolean("on", on);
            t.putInt("mode", mode);
            t.putInt("set", setpoint);
            t.putInt("fan", fan);
            t.putBoolean("eco", eco);
            t.putDouble("filter", filter);
        }

        /** Eco, et personne a garder au frais : ni joueur, ni serveur. */
        boolean saving() { return eco && boost <= 0 && room != null && !room.occupied && room.racks.isEmpty() && room.storage.isEmpty(); }

        double roomTemp() { return room == null ? 20 : room.temp; }
        boolean running() { return on && !has(F_UNIT) && circuit != null && circuit.powered; }
        double airflow() { return Math.max(0.04, fanSpeed * (1 - CLOG * filter)); }
        /** Litres d'eau tires de l'air par heure. */
        double drained() { return latent / 2500 * 3600; }
        double fanKw() { return running() ? size * (0.02 + 0.55 * fanSpeed * fanSpeed * fanSpeed) : 0; }
        /** Part de cette unite dans l'electricite du circuit, ventilateur compris. */
        double acKw() { return fanKw() + (circuit == null || circuit.cool <= 0 || recovered > 0 ? 0 : (circuit.compressorKw + circuit.outFanKw) * Math.min(1, Math.abs(cool) / (circuit.reverse ? circuit.heat : circuit.cool))); }
        /** Ce que le groupe exterieur recoit : sans communication, il reste sur une demande fixe. */
        double seenDemand() { return !running() ? 0 : has(F_COMM) && mode != FAN ? 0.4 : demand; }
        /** Demande que le circuit peut servir : un circuit ne fait que du froid ou que du chaud a la fois. */
        double served() { return circuit != null && circuit.reverse == heating ? seenDemand() : 0; }

        // Regulation : la sonde mesure, un regulateur PI choisit la demande de froid ou de chaud, le ventilateur suit. En AUTO, l'unite change de sens a 1,5 degre d'ecart.
        void think() {
            if (!has(F_PROBE)) probe += (roomTemp() - probe) * 0.5;
            double target = 0;
            if (mode == DRY) heating = false;
            boost = !running() || mode == FAN ? 0 : Math.max(0, boost - DT);
            if (!running()) {
                demand = 0;
                integral = 0;
                cooling = false;
            } else if (mode == FAN) {
                demand = 0;
                integral = 0;
                cooling = false;
                target = fan == 0 ? 0.6 : FAN_LEVEL[fan];
            } else if (mode == DRY && !has(F_PROBE)) { // deshumidifie : froid doux et air lent, l'eau condense sur la batterie ; s'arrete avant de geler la salle
                double rh = room == null ? 0 : room.humidity();
                cooling = probe > setpoint - 2 && rh > (cooling ? 0.45 : 0.52);
                integral = 0;
                demand = cooling ? 0.6 : 0;
                target = cooling ? 0.3 : 0.1;
            } else {
                if (has(F_PROBE)) { // plus de mesure : marche de secours a mi-puissance
                    demand = 0.5;
                    cooling = true;
                } else {
                    double gap = probe - setpoint;
                    if (boost > 0 && Math.abs(gap) < 0.5) boost = 0; // turbo : jusqu'a la consigne, pas au-dela
                    if (saving()) gap = Math.abs(gap) > ECO_GAP ? gap - Math.signum(gap) * ECO_GAP : heating ? 0.9 : -0.9;
                    boolean warm = mode == HEAT || mode == AUTO && (heating ? gap < 1.5 : gap < -1.5);
                    if (warm != heating) { heating = warm; cooling = false; integral = 0; }
                    double err = heating ? -gap : gap;
                    if (cooling ? err < -0.8 : err > 0.3) cooling = !cooling;
                    integral = cooling ? clamp(integral + 0.012 * err, -0.3, 0.7) : 0;
                    demand = !cooling ? 0 : boost > 0 ? BOOST : clamp(0.3 + 0.3 * err + integral, 0.08, 1);
                }
                target = boost > 0 ? 1.3 : fan > 0 ? FAN_LEVEL[fan] : cooling ? 0.35 + 0.65 * demand : mode == AUTO ? 0.15 : 0.35;
            }
            // chauffage : pas de courant d'air froid, le ventilateur attend que la batterie soit chaude, et s'arrete pendant le degivrage
            if (heating && circuit != null && circuit.reverse) target = circuit.defrost ? 0 : cooling && circuit.tc < (fanSpeed > 0.15 ? 27 : 33) ? Math.min(target, 0.1) : target;
            if (has(F_FAN)) target = 0;
            fanSpeed += clamp(target - fanSpeed, -0.12, 0.12);
            if (fanSpeed < 0.01 && target == 0) fanSpeed = 0;
            filter = Math.min(1, filter + fanSpeed * DT / CLOG_TIME);
        }
    }

    static final class Outdoor extends Device {
        double fanSpeed, ambient = 20, owed;
        double frost; // givre sur la batterie, en chauffage : a 1, le circuit degivre
        final double size; // 1 : groupe simple, PLANT_SIZE : centrale en plusieurs blocs
        Circuit circuit;

        Outdoor(BlockPos p, BlockState s) { super(p, s); size = UraniumReactor.path(s).equals(PLANT) ? PLANT_SIZE : 1; }

        @Override void read(CompoundTag t) { super.read(t); frost = t.getDoubleOr("frost", 0); }
        @Override void write(CompoundTag t) { super.write(t); t.putDouble("frost", frost); }

        /** D'ou vient l'electricite : le groupe lui-meme, ou les ports de la centrale. */
        List<BlockPos> supply(ServerLevel l) { return size == 1 ? List.of(pos) : UraniumMultiblocks.machine(l, pos).ports; }
    }

    // ===================================================================== circuit frigorifique : groupes exterieurs + liaisons + unites interieures
    static final class Circuit {
        final int index;
        final List<Outdoor> outdoors = new ArrayList<>();
        final List<Indoor> indoors = new ArrayList<>();
        int pipes;
        boolean defrost; // le circuit repasse en froid, ventilateurs arretes, pour fondre le givre dehors
        boolean powered, reverse; // reverse : pompe a chaleur, le circuit tourne a l'envers
        int limit; // 1 : pressostat haute pression, 2 : basse pression (batterie qui givre)
        double speed, te = 18, tc = 22, flow, cool, compressorKw, outFanKw, inFanKw, heat, ambient = 20, rest, recovered; // recovered : kW passes d'une piece a l'autre, sans aller dehors
        UraniumClimateR32.Cycle cycle = UraniumClimateR32.cycle(18, 22, 6, 4, 0.7);

        Circuit(int index) { this.index = index; }

        double totalKw() { return compressorKw + outFanKw + inFanKw; }

        /** kW utiles par kW paye. */
        double cop() { return speed == 0 ? 0 : ((reverse ? heat : cool) + recovered) / Math.max(0.05, totalKw()); }

        /** Une longue liaison perd de la pression : 0,2 % par bloc au-dela de 8 par unite. */
        double line() { return Math.max(0.75, 1 - 0.002 * Math.max(0, pipes - 8 * indoors.size())); }

        /** Fonte du givre : le compresseur chauffe la batterie dehors, rien n'est souffle dedans. */
        void melt(double ok) {
            speed += clamp(0.6 - speed, -0.1, 0.06);
            compressorKw = 4 * ok * speed;
            outFanKw = cool = heat = recovered = 0;
            flow = 0.08 * ok * speed;
            te += 0.2 * (4 - te);
            tc += 0.2 * (14 - tc);
            cycle = UraniumClimateR32.cycle(te, tc, 6, 2, 0.65);
            double left = 0;
            for (Outdoor o : outdoors) { o.frost = Math.max(0, o.frost - DT * TIME / 330); o.fanSpeed = Math.max(0, o.fanSpeed - 0.15); left = Math.max(left, o.frost); }
            for (Indoor u : indoors) { u.cool = u.latent = u.recovered = 0; u.supply += (u.roomTemp() - u.supply) * 0.4; }
            if (left == 0 || !powered || ok == 0 || !reverse) defrost = false;
        }

        void step(Site site) {
            double demand = 0, uae = 0, tr = 0, w = 0, cold = 0, warm = 0;
            inFanKw = 0;
            for (Indoor u : indoors) {
                u.think();
                if (u.heating) warm += u.seenDemand() * u.size; else cold += u.seenDemand() * u.size;
            }
            // la vanne d'inversion : le sens le plus demande gagne, et ne change que compresseur a l'arret
            boolean want = warm > cold * (reverse ? 0.7 : 1.4), turning = cold + warm > 0 && want != reverse;
            if (turning && speed == 0) { reverse = want; turning = false; double x = te; te = tc; tc = x; }
            for (Indoor u : indoors) {
                double d = u.served() * u.size;
                demand += d * UNIT_KW;
                inFanKw += u.fanKw();
                if (d > 0) {
                    uae += u.size * 1.15 * Math.pow(u.airflow(), 0.65);
                    tr += d * u.roomTemp();
                    w += d;
                }
            }
            double ok = 0, uac = 0, charge = 1;
            ambient = 0;
            for (Outdoor o : outdoors) {
                o.ambient = site.outside(o.pos);
                ambient += o.ambient / outdoors.size();
                if (!o.has(F_COMPRESSOR)) ok += o.size;
                if (o.has(F_LEAK)) charge = Math.min(charge, 0.45);
                uac += o.size * (1 - 0.6 * o.frost) * 2.3 * Math.pow(Math.max(0.05, o.fanSpeed), 0.6);
            }
            if (defrost) { melt(ok); return; }
            double target = !powered || ok == 0 || w == 0 || turning ? 0 : demand / (OUTDOOR_KW * ok);
            if (target > 0) target = clamp(target / charge, 0.15, 1);
            rest += DT;
            if (speed == 0 && target > 0 && rest < (limit > 0 ? 20 : 6)) target = 0; // delai avant redemarrage du compresseur
            limit = speed == 0 ? limit : tc > 62 ? 1 : te < (reverse ? -32 : -6) ? 2 : 0; // pressostats : le compresseur ralentit, puis s'arrete
            if (limit > 0 && speed > 0) target = Math.min(target, speed < 0.12 ? 0 : speed - 0.08);
            boolean was = speed > 0;
            speed = target == 0 ? 0 : speed + clamp(target - speed, -0.1, 0.06);
            if (was && speed == 0) rest = 0;
            outFanKw = 0;
            for (Outdoor o : outdoors) {
                double f = speed > 0 && !o.has(F_FAN) ? (reverse ? 0.4 + 0.6 * speed : clamp(0.3 + (tc - ambient - 8) / 14, 0.3, 1)) * (1 - 0.7 * Math.min(1, recovered / Math.max(0.1, reverse ? cool : heat))) : 0;
                o.fanSpeed += clamp(f - o.fanSpeed, -0.15, 0.15);
                if (o.fanSpeed < 0.01) o.fanSpeed = 0;
                if (powered) outFanKw += o.size * (0.02 + 0.75 * o.fanSpeed * o.fanSpeed * o.fanSpeed);
            }
            if (speed > 0) {
                tr /= w;
                // l'evaporateur prend la chaleur, le condenseur la rend : dedans et dehors s'echangent en chauffage
                double from = reverse ? ambient : tr, to = reverse ? tr : ambient, ue = reverse ? uac : uae, uc = reverse ? uae : uac;
                te += 0.35 * (clamp(from - cool / Math.max(0.02, ue), reverse ? -36 : -20, 25) - te);
                tc += 0.35 * (clamp(to + heat / Math.max(0.05, uc), Math.max(20, te + 5), 70) - tc);
                cycle = UraniumClimateR32.cycle(te, tc, charge < 1 ? 18 : 6, charge < 1 ? 1 : 5, 0.56 + 0.16 * speed);
                flow = 0.121 * ok * speed * charge * line() * UraniumClimateR32.density(te) / UraniumClimateR32.density(10);
                cool = Math.max(0, flow * cycle.cooling());
                compressorKw = flow * cycle.work() / 0.92;
                heat = cool + compressorKw;
                if (reverse) for (Outdoor o : outdoors) { // l'humidite de dehors gele sur une batterie sous zero
                    if (te < -1) o.frost = Math.min(1, o.frost + DT * TIME / 3600 * 1.2 * clamp((site.moisture(o.pos, o.ambient) - UraniumClimateR32.saturation(te)) / 2, 0, 1.5));
                    defrost |= o.frost >= 1;
                }
            } else { // a l'arret, les pressions s'equilibrent
                double eq = 0;
                for (Indoor u : indoors) eq += u.roomTemp() / indoors.size();
                eq = indoors.isEmpty() ? ambient : (eq + ambient) / 2;
                te += 0.1 * (eq - te);
                tc += 0.1 * (eq - tc);
                cycle = UraniumClimateR32.cycle(te, tc, 0, 0, 0.7);
                cycle.pLow = UraniumClimateR32.pressure(te);
                cycle.pHigh = UraniumClimateR32.pressure(tc);
                cycle.tSuction = te;
                cycle.tDischarge = cycle.tLiquid = tc;
                flow = cool = compressorKw = heat = 0;
            }
            // recuperation : ce que le circuit allait jeter dehors sert d'abord aux pieces qui demandent l'inverse
            double free = speed > 0 ? reverse ? cool : heat : 0, other = 0;
            for (Indoor u : indoors) if (u.heating != reverse) other += u.seenDemand() * u.size * UNIT_KW;
            recovered = Math.min(free, other);
            double sum = 0;
            for (Indoor u : indoors) sum += u.served() * u.size * Math.sqrt(u.airflow());
            for (Indoor u : indoors) {
                u.cool = sum == 0 ? 0 : (reverse ? -heat : cool) * u.served() * u.size * Math.sqrt(u.airflow()) / sum;
                u.recovered = u.heating == reverse || other == 0 ? 0 : recovered * u.seenDemand() * u.size * UNIT_KW / other;
                u.cool += reverse ? u.recovered : -u.recovered;
                u.latent = 0;
                if (u.cool > 0 && u.room != null) { // batterie plus froide que le point de rosee : une part du froid condense l'eau de l'air
                    double coil = Math.max(2, te + 2), wet = 2.5 * (u.room.vapor - UraniumClimateR32.saturation(coil)), dry = Math.max(0.5, u.roomTemp() - coil);
                    if (wet > 0) u.latent = u.cool * wet / (wet + dry);
                    if (u.mode == DRY) u.cool -= (u.cool - u.latent) * clamp(u.setpoint - u.roomTemp(), 0, 1); // l'air seche est rechauffe par le condenseur : la salle ne descend pas sous la consigne
                }
                double s = u.fanSpeed == 0 ? u.roomTemp() : u.roomTemp() - (u.cool - u.latent) / (AIR * u.airflow() * u.size);
                s = u.cool < 0 ? Math.min(s, Math.max(tc - 1, u.roomTemp())) : Math.max(s, Math.min(te + 1, u.roomTemp()));
                u.supply += (s - u.supply) * 0.4;
            }
        }

        // Paye l'electricite de tout le circuit, a chaque tick, sur les groupes exterieurs (branches aux cables FE du mod).
        void pay(ServerLevel l) {
            if (outdoors.isEmpty()) { powered = false; return; }
            double all = 0;
            for (Outdoor o : outdoors) all += o.size;
            double fe = Math.max(0.05, totalKw()) * FE_PER_KW / all;
            boolean ok = true;
            for (Outdoor o : outdoors) {
                o.owed += fe * o.size;
                int n = (int) o.owed;
                List<BlockPos> from = o.supply(l);
                long has = 0;
                for (BlockPos p : from) has += energy(l, p);
                if (has < (powered ? n : 60 * o.size)) { ok = false; o.owed = 0; continue; }
                for (BlockPos p : from) { int q = (int) Math.min(n, energy(l, p)); if (q > 0 && take(l, p, q)) { n -= q; o.owed -= q; } }
            }
            powered = ok;
        }
    }

    static long energy(Level l, BlockPos p) { return UraniumStorage.storedEnergy(l, p); }

    static boolean take(Level l, BlockPos p, int fe) {
        var e = l.getCapability(Capabilities.Energy.BLOCK, p, null);
        if (e == null) return false;
        try (var tx = Transaction.openRoot()) {
            if (e.extract(fe, tx) < fe) return false;
            tx.commit();
            return true;
        }
    }

    // ===================================================================== salles
    static final class Room {
        final int id;
        BlockPos seed;
        LongOpenHashSet cells = new LongOpenHashSet();
        boolean open = true, crafting, scanned, wasClosed;
        long due; // prochain examen des murs
        long[] air = {}; // les memes cases que cells, pour en tirer au hasard
        double warm;     // kW apportes par le chauffage
        String label = "";  // nom donne par le joueur
        boolean occupied;
        long seenAt = -ECO_WAIT; // derniere fois qu'un joueur etait dedans
        LongOpenHashSet burners = new LongOpenHashSet(); // fours, feux et lave de la piece
        final Map<BlockPos, Long> machines = new HashMap<>(); // grandes machines en marche, et depuis quand on ne les a plus vues
        double burnKw;
        double vapor = Double.NaN, latent; // vapor : grammes d'eau par kg d'air ; latent : kW pris par l'eau qui condense
        int wet; // eau et cultures, qui humidifient l'air

        double humidity() { return Double.isNaN(vapor) ? 0.5 : clamp(vapor / UraniumClimateR32.saturation(temp), 0, 1); }

        /** Echange avec dehors (un demi-volume par heure, portes fermees), eau des bassins et des cultures, eau condensee. */
        void humid(double out) {
            if (Double.isNaN(vapor)) vapor = Math.min(out, 0.6 * UraniumClimateR32.saturation(temp));
            double kg = Math.max(8, cells.size()) * 1.2, dt = DT * TIME, k = dt * (open ? 20 : 0.5) / 3600;
            vapor += (out - vapor) * k / (1 + k) + (0.01 * Math.min(200, wet) * (1 - humidity()) - latent / 2.5) * dt / (kg * 3); // les murs et les meubles gardent deux fois l'eau de l'air
            vapor = clamp(vapor, 0.5, UraniumClimateR32.saturation(temp));
        }
        int faces, stage, empty, buses; // stage 0 normal, 1 ralenti, 2 coupe
        double temp, ambient = 20, heat, cool, leak, storageKw, rackKw, overload;
        final float[] history = new float[HISTORY];
        int samples;
        final List<Rack> racks = new ArrayList<>();
        long machineAt = -1000; // derniere fois qu'une machine de la salle tournait
        final List<Indoor> units = new ArrayList<>();
        final Map<BlockPos, UraniumStorage.Role> storage = new LinkedHashMap<>();
        final Map<BlockPos, double[]> bays = new HashMap<>(); // baies du reseau : { temperature, kW }
        final Set<BlockPos> controllers = new HashSet<>();

        Room(int id, BlockPos seed, double temp) {
            this.id = id;
            this.seed = seed.immutable();
            this.temp = temp;
        }

        String name() { return !label.isEmpty() ? label : (open ? "Open area " : racks.isEmpty() && storage.isEmpty() ? "Room " : "Server room ") + id; }
        /** Fermee, climatisee, et ni trop chaude ni trop froide. */
        boolean nice() { return !open && temp >= NICE_LOW && temp <= NICE_HIGH && conditioned(); }
        boolean conditioned() { for (Indoor u : units) if (u.running()) return true; return false; }
        /** kW a fournir pour tenir la consigne : plus de zero, du froid ; moins de zero, du chaud. */
        double need() { double s = units.isEmpty() ? 22 : setpoint(); return heat + ua() * (ambient - s); }
        double capacity() { return 40 + cells.size() * 4.8; }          // kJ/K : air + murs + materiel
        double ua() { return UA_WALL * faces + (open ? 0.5 + 0.02 * cells.size() : 0); }

        /** Air aspire par une baie : la salle, un peu plus fraiche pres d'une unite qui souffle. */
        double inlet(BlockPos p) {
            double best = 0;
            for (Indoor u : units) best = Math.max(best, (temp - u.supply) * 0.35 * u.fanSpeed * Math.exp(-Math.sqrt(u.pos.distSqr(p)) / 5));
            return temp - best;
        }

        double setpoint() {
            double s = 0;
            for (Indoor u : units) s += u.setpoint;
            return units.isEmpty() ? Double.NaN : s / units.size();
        }

        void sample() {
            if (samples == HISTORY) System.arraycopy(history, 1, history, 0, HISTORY - 1);
            else samples++;
            history[samples - 1] = (float) temp;
        }

        // Remplit la piece d'air depuis 'seed'. Fuite (porte ouverte, mur casse, trop grand) = piece ouverte.
        void scan(ServerLevel l) {
            if (!l.isLoaded(seed)) return;
            if (tight(l, seed, l.getBlockState(seed))) {
                BlockPos other = null;
                for (LongIterator it = cells.iterator(); it.hasNext() && other == null; ) {
                    BlockPos p = BlockPos.of(it.nextLong());
                    if (l.isLoaded(p) && !tight(l, p, l.getBlockState(p))) other = p;
                }
                if (other == null) { cells.clear(); return; }
                seed = other;
            }
            LongOpenHashSet seen = new LongOpenHashSet(), near = new LongOpenHashSet(), hot = new LongOpenHashSet();
            LongArrayFIFOQueue q = new LongArrayFIFOQueue();
            seen.add(seed.asLong());
            near.add(seed.asLong());
            q.enqueue(seed.asLong());
            int f = 0, water = 0;
            boolean leaks = false;
            BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
            while (!q.isEmpty() && !leaks) {
                long c = q.dequeueLong();
                for (Direction d : Direction.values()) {
                    long n = BlockPos.offset(c, d);
                    if (seen.contains(n)) continue;
                    m.set(n);
                    if (!l.isLoaded(m)) return; // bord de la zone chargee : on garde ce qu'on savait
                    if (l.isOutsideBuildHeight(m)) { leaks = true; continue; }
                    BlockState st = l.getBlockState(m);
                    if (burns(st)) hot.add(n);
                    if (st.is(net.minecraft.world.level.block.Blocks.WATER) || st.is(net.minecraft.tags.BlockTags.CROPS)) water++;
                    if (tight(l, m, st)) { f++; continue; }
                    if (seen.size() >= MAX_CELLS) { leaks = true; break; }
                    seen.add(n);
                    if (Math.abs(m.getX() - seed.getX()) <= 5 && Math.abs(m.getY() - seed.getY()) <= 4 && Math.abs(m.getZ() - seed.getZ()) <= 5) near.add(n);
                    q.enqueue(n);
                }
            }
            scanned = true;
            burners = hot;
            wet = water;
            if (!leaks) {
                cells = seen;
                air = seen.toLongArray();
                faces = f;
                open = false;
                wasClosed = true;
            } else { // une porte ouverte ne change pas le plan de la salle
                if (!wasClosed || cells.isEmpty()) { cells = near; faces = 6 * (int) Math.pow(near.size(), 2 / 3.0); }
                open = true;
            }
        }

        void burn(ServerLevel l) {
            double kw = 0;
            for (LongIterator it = burners.iterator(); it.hasNext(); ) { BlockPos p = BlockPos.of(it.nextLong()); if (l.isLoaded(p)) kw += burning(l.getBlockState(p)); }
            machines.values().removeIf(t -> l.getGameTime() - t > 100);
            burnKw = open ? 0 : Math.min(BURN_MAX, kw + machines.size() * MACHINE_KW);
        }

        boolean touches(BlockPos p) {
            for (Direction d : Direction.values()) if (cells.contains(p.relative(d).asLong())) return true;
            return false;
        }

        double dist(BlockPos p) { return Math.sqrt(seed.distSqr(p)); }
    }

    /** Un bloc qui peut chauffer la piece. */
    static boolean burns(BlockState s) {
        Block b = s.getBlock();
        return b instanceof net.minecraft.world.level.block.AbstractFurnaceBlock || b instanceof net.minecraft.world.level.block.CampfireBlock || b instanceof net.minecraft.world.level.block.BaseFireBlock || s.is(net.minecraft.world.level.block.Blocks.LAVA);
    }

    /** kW donnes en ce moment. */
    static double burning(BlockState s) {
        Block b = s.getBlock();
        if (s.hasProperty(BlockStateProperties.LIT)) return !burns(s) || !s.getValue(BlockStateProperties.LIT) ? 0 : b instanceof net.minecraft.world.level.block.BlastFurnaceBlock ? 3 : 2;
        return !burns(s) ? 0 : b instanceof net.minecraft.world.level.block.BaseFireBlock ? 1 : s.getFluidState().isSource() ? 3 : 1;
    }

    /** Un bloc qui retient l'air : plein, porte ou trappe fermee, vitre, et les cables et tuyaux du mod (passages de mur etanches). */
    static boolean tight(Level l, BlockPos p, BlockState s) {
        if (s.isAir()) return false;
        Block b = s.getBlock();
        if (b instanceof DoorBlock) return !s.getValue(DoorBlock.OPEN);
        if (b instanceof TrapDoorBlock) return !s.getValue(TrapDoorBlock.OPEN);
        if (UraniumStructures.PART != null && s.is(UraniumStructures.PART)) return !UraniumStructures.real(l, p).isAir(); // une grande machine dans un mur le ferme
        if (s.isCollisionShapeFullBlock(l, p)) return true;
        Identifier i = BuiltInRegistries.BLOCK.getKey(b);
        String n = i.getPath();
        if (n.endsWith("glass_pane")) return true;
        return MODID.equals(i.getNamespace()) && (kind(s) != null || UraniumStorage.role(s) != null || n.startsWith("cable") || n.equals("low_voltage_cable") || n.startsWith("coolantpipe"));
    }

    record Alert(int level, String text, long since, BlockPos where) {}

    // ===================================================================== etat d'une dimension
    static final Map<ServerLevel, Site> SITES = new WeakHashMap<>();

    /** Temperature d'une baie du reseau de stockage, ou NaN si elle n'est dans aucune salle. */
    static double bayTemp(ServerLevel l, BlockPos p) {
        for (Room r : site(l).rooms) { double[] b = r.bays.get(p); if (b != null) return b[0]; }
        return Double.NaN;
    }

    static Site site(ServerLevel l) { return SITES.computeIfAbsent(l, Site::new); }

    static final class Site {
        final ServerLevel level;
        final Map<BlockPos, Rack> racks = new HashMap<>();
        final Map<BlockPos, Indoor> indoors = new HashMap<>();
        final Map<BlockPos, Outdoor> outdoors = new HashMap<>();
        final Set<BlockPos> storage = new HashSet<>();
        final List<Room> rooms = new ArrayList<>();
        final List<Circuit> circuits = new ArrayList<>();
        final Map<String, Alert> alerts = new LinkedHashMap<>();
        final Set<BlockPos> paused = new HashSet<>();
        final Saved saved;
        boolean circuitsDirty = true, randomFaults;
        int nextRoom = 1;
        long clock;

        Site(ServerLevel l) {
            level = l;
            saved = l.getDataStorage().computeIfAbsent(Saved.TYPE);
            CompoundTag t = saved.raw;
            randomFaults = t.getBooleanOr("breakdowns", false); // 2026-12-29 : eteintes au depart, au choix dans l'onglet ALARMS
            nextRoom = t.getIntOr("next", 1);
            for (var e : t.getListOrEmpty("rooms")) {
                if (!(e instanceof CompoundTag r)) continue;
                Room room = new Room(r.getIntOr("id", 0), BlockPos.of(r.getLongOr("seed", 0)), r.getDoubleOr("temp", 20));
                room.stage = r.getIntOr("stage", 0);
                room.label = r.getStringOr("name", "");
                room.vapor = r.getDoubleOr("vapor", Double.NaN);
                int[] h = r.getIntArray("history").orElse(new int[0]);
                room.samples = Math.min(h.length, HISTORY);
                for (int i = 0; i < room.samples; i++) room.history[i] = h[i] / 10f;
                rooms.add(room);
            }
            saved.site = new java.lang.ref.WeakReference<>(this);
        }

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putBoolean("breakdowns", randomFaults);
            t.putInt("next", nextRoom);
            ListTag l = new ListTag();
            for (Room r : rooms) {
                CompoundTag c = new CompoundTag();
                c.putInt("id", r.id);
                c.putLong("seed", r.seed.asLong());
                c.putDouble("temp", r.temp);
                c.putInt("stage", r.stage);
                c.putString("name", r.label);
                if (!Double.isNaN(r.vapor)) c.putDouble("vapor", r.vapor);
                c.putIntArray("history", history(r));
                l.add(c);
            }
            t.put("rooms", l);
            return t;
        }

        static int[] history(Room r) {
            int[] h = new int[r.samples];
            for (int i = 0; i < h.length; i++) h[i] = Math.round(r.history[i] * 10);
            return h;
        }

        Device device(BlockPos p) {
            Device d = indoors.get(p);
            if (d == null) d = outdoors.get(p);
            return d == null ? racks.get(p) : d;
        }

        // ---- suivi des blocs
        void track(BlockPos p, BlockState s) {
            Kind k = kind(s);
            UraniumStorage.Role r = UraniumStorage.role(s);
            if (r != null && r != UraniumStorage.Role.CABLE && r != UraniumStorage.Role.FIBER && r != UraniumStorage.Role.RACK) storage.add(p.immutable());
            else storage.remove(p);
            if (k != Kind.RACK) racks.remove(p);
            if (k != Kind.INDOOR && indoors.remove(p) != null || k != Kind.OUTDOOR && outdoors.remove(p) != null) circuitsDirty = true;
            if (k == null) return;
            if (k == Kind.LINE) circuitsDirty = true;
            if (UraniumReactor.path(s).equals(PLANT) && !UraniumReactor.is(s, "formed")) { // une centrale ne compte qu'une fois complete
                if (outdoors.remove(p) != null) circuitsDirty = true;
                return;
            }
            Device d = device(p);
            if (d != null && d.facing == UraniumStorage.facing(s)) return;
            d = switch (k) {
                case RACK -> new Rack(p, s);
                case INDOOR -> new Indoor(p, s);
                case OUTDOOR -> new Outdoor(p, s);
                default -> null;
            };
            if (d == null) return;
            BlockEntity be = level.getBlockEntity(p);
            if (be != null) d.read(be.getPersistentData().getCompoundOrEmpty("climate"));
            if (d instanceof Rack x) racks.put(d.pos, x);
            else if (d instanceof Indoor x) indoors.put(d.pos, x);
            else if (d instanceof Outdoor x) outdoors.put(d.pos, x);
            circuitsDirty = true;
        }

        void validate() {
            List<BlockPos> all = new ArrayList<>(storage);
            all.addAll(racks.keySet());
            all.addAll(indoors.keySet());
            all.addAll(outdoors.keySet());
            for (BlockPos p : all) {
                if (level.isLoaded(p)) track(p, level.getBlockState(p));
                else { // re-ajoute au rechargement du chunk
                    storage.remove(p);
                    if (racks.remove(p) != null | indoors.remove(p) != null | outdoors.remove(p) != null) circuitsDirty = true;
                }
            }
        }

        void store(Device d) {
            if (!level.isLoaded(d.pos)) return;
            BlockEntity be = level.getBlockEntity(d.pos);
            if (be == null) return;
            CompoundTag t = new CompoundTag();
            d.write(t);
            be.getPersistentData().put("climate", t);
            be.setChanged();
            d.dirty = false;
        }

        // ---- circuits
        void buildCircuits() {
            circuitsDirty = false;
            List<Circuit> old = new ArrayList<>(circuits);
            circuits.clear();
            for (Indoor u : indoors.values()) u.circuit = null;
            for (Outdoor o : outdoors.values()) o.circuit = null;
            List<BlockPos> starts = new ArrayList<>(outdoors.keySet());
            starts.sort(Comparator.comparingLong(BlockPos::asLong));
            for (BlockPos start : starts) {
                if (outdoors.get(start).circuit != null) continue;
                Circuit c = new Circuit(circuits.size() + 1);
                Set<BlockPos> seen = new HashSet<>();
                ArrayDeque<BlockPos> q = new ArrayDeque<>();
                q.add(start);
                seen.add(start);
                while (!q.isEmpty() && seen.size() < 2048) {
                    BlockPos p = q.poll();
                    Outdoor o = outdoors.get(p);
                    Indoor u = indoors.get(p);
                    if (o != null) { o.circuit = c; c.outdoors.add(o); }
                    else if (u != null) { u.circuit = c; c.indoors.add(u); }
                    else c.pipes++;
                    Set<BlockPos> next = new HashSet<>();
                    if (o != null && o.size > 1) for (BlockPos x : BlockPos.betweenClosed(p.offset(-6, -3, -6), p.offset(6, 5, 6))) // toutes les pieces de la centrale touchent la ligne
                        if (level.isLoaded(x) && p.equals(plant(level, x))) for (Direction d : Direction.values()) next.add(x.relative(d).immutable());
                    for (Direction d : Direction.values()) next.add(p.relative(d));
                    for (BlockPos n : next) {
                        BlockPos home = level.isLoaded(n) ? plant(level, n) : null;
                        if (home != null) n = home; // une piece de centrale vaut son controleur
                        if (!seen.contains(n) && level.isLoaded(n) && carriesR32(level, n) && (home == null || outdoors.containsKey(n))) { seen.add(n); q.add(n); }
                    }
                }
                for (Circuit x : old) if (x.outdoors.stream().anyMatch(a -> a.pos.equals(start))) {
                    c.powered = x.powered; c.speed = x.speed; c.te = x.te; c.tc = x.tc; c.cool = x.cool; c.heat = x.heat;
                    c.limit = x.limit; c.compressorKw = x.compressorKw; c.inFanKw = x.inFanKw; c.outFanKw = x.outFanKw; c.rest = x.rest; c.reverse = x.reverse; c.defrost = x.defrost;
                }
                circuits.add(c);
            }
            for (Indoor u : indoors.values()) if (u.circuit == null) { u.cool = u.latent = u.recovered = 0; u.think(); }
        }

        // ---- salles : une par piece qui contient du materiel
        Room roomOf(BlockPos p, Direction front) {
            if (front != null) for (Room r : rooms) if (r.cells.contains(p.relative(front).asLong())) return r;
            for (Room r : rooms) if (r.touches(p)) return r;
            return null;
        }

        /** Du stockage seul a l'air libre n'est pas une salle : il ne chauffe pas. On ne reessaie que toutes les 10 s. */
        final Map<BlockPos, Long> outdoorsUntil = new HashMap<>();

        void ensureRoom(BlockPos p, Direction front, boolean storageOnly) {
            if (roomOf(p, front) != null || storageOnly && outdoorsUntil.getOrDefault(p, 0L) > clock) return;
            List<Direction> order = new ArrayList<>(List.of(Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST, Direction.DOWN));
            if (front != null) order.add(0, front);
            for (Direction d : order) {
                BlockPos a = p.relative(d);
                if (!level.isLoaded(a) || tight(level, a, level.getBlockState(a))) continue;
                Room r = new Room(nextRoom, a, 20);
                r.scan(level);
                if (!r.scanned) return;
                if (r.open && storageOnly) break;
                r.temp = around(r);
                rooms.add(r);
                nextRoom++;
                return;
            }
            outdoorsUntil.put(p, clock + 200);
        }

        void updateRooms() {
            boolean loading = !pendingIn(level).isEmpty();
            for (Room r : rooms) if (clock >= r.due) { // une petite salle toutes les 2 s, une tres grande toutes les 10 s
                r.scan(level);
                r.due = clock + 40 + r.cells.size() / 100 + r.id % 4 * STEP;
            }
            for (Rack r : racks.values()) ensureRoom(r.pos, r.facing, false);
            for (Indoor u : indoors.values()) ensureRoom(u.pos, u.facing, false);
            for (Outdoor o : outdoors.values()) if (o.size == 1) ensureRoom(o.pos, null, true); // enferme, il chauffe sa piece
            for (BlockPos p : storage) {
                UraniumStorage.Role r = UraniumStorage.role(level.getBlockState(p));
                if (r == UraniumStorage.Role.CONTROLLER || r == UraniumStorage.Role.ASSEMBLER || r == UraniumStorage.Role.CABINET) ensureRoom(p, null, true);
            }
            // deux pieces reunies (cloison retiree) : une seule salle, a la temperature moyenne
            for (int i = 0; i < rooms.size(); i++) for (int j = rooms.size() - 1; j > i; j--) {
                Room a = rooms.get(i), b = rooms.get(j);
                if (!a.cells.contains(b.seed.asLong()) || a.open && !b.open) continue;
                double ca = a.capacity(), cb = b.capacity();
                if (a.label.isEmpty()) a.label = b.label;
                a.temp = (a.temp * ca + b.temp * cb) / (ca + cb);
                rooms.remove(j);
            }
            for (Room r : rooms) {
                r.racks.clear();
                r.units.clear();
                r.storage.clear();
            }
            for (Rack r : racks.values()) if ((r.room = roomOf(r.pos, r.facing)) != null) r.room.racks.add(r);
            for (Indoor u : indoors.values()) if ((u.room = roomOf(u.pos, u.facing)) != null) u.room.units.add(u);
            for (Outdoor o : outdoors.values()) o.room = roomOf(o.pos, null);
            for (BlockPos p : storage) {
                Room r = roomOf(p, null);
                if (r != null) r.storage.put(p, UraniumStorage.role(level.getBlockState(p)));
            }
            rooms.removeIf(r -> {
                boolean used = outdoors.values().stream().anyMatch(o -> o.room == r && !r.open) || !r.racks.isEmpty() || !r.units.isEmpty() || !r.storage.isEmpty();
                r.empty = used || loading || !level.isLoaded(r.seed) ? 0 : r.empty + 1;
                return r.empty > 6;
            });
        }

        double ambient(BlockPos p) {
            double b = level.getBiome(p).value().getBaseTemperature();
            double t = clamp(b < 0.8 ? 5 + 19 * b : 20 + 12 * (b - 0.8), -12, 36); // plaine 20 C, desert 34 C
            if (!level.dimensionType().hasSkyLight()) return t;
            double hour = (level.getOverworldClockTime() % 24000 + 24000) % 24000 / 24000.0 * 2 * Math.PI; // 0 : 6 h du matin
            t += (level.getBiome(p).value().hasPrecipitation() ? 4 : 8) * Math.cos(hour - 2.36); // le plus chaud a 15 h, le plus froid a 3 h ; le desert varie deux fois plus
            if (level.isRaining() && level.getBiome(p).value().hasPrecipitation()) t -= 3;
            t -= 0.0065 * Math.max(0, p.getY() - 64);
            int depth = level.getHeight(Heightmap.Types.MOTION_BLOCKING, p.getX(), p.getZ()) - p.getY();
            return t + (15 - t) * clamp((depth - 10) / 25.0, 0, 1); // sous terre : 15 C
        }

        /** Une piece fermee est a moitie isolee du climat : un batiment dans le desert reste vivable sans climatisation. */
        double around(Room r) {
            double t = ambient(r.seed);
            return r.open ? t : 20 + (t - 20) * 0.5;
        }

        double outside(BlockPos p) {
            Room r = roomOf(p, null);
            if (r != null && !r.open) return r.temp; // groupe pose dans une salle : il rechauffe la salle
            double t = ambient(p);
            return level.canSeeSky(p.above()) ? t : t + 6;      // mal ventile sous un toit
        }

        /** Grammes d'eau par kg d'air, dehors : biomes secs ou humides, pluie, et air de la piece pour un groupe enferme. */
        double moisture(BlockPos p, double t) {
            Room r = roomOf(p, null);
            return r != null && !r.open && !Double.isNaN(r.vapor) ? r.vapor : air(p, t);
        }

        double air(BlockPos p, double t) {
            var b = level.getBiome(p).value();
            double rh = !b.hasPrecipitation() ? 0.25 : level.isRaining() ? 0.95 : 0.5 + 0.35 * clamp(b.getModifiedClimateSettings().downfall(), 0, 1);
            return rh * UraniumClimateR32.saturation(t);
        }

        // ---- un pas de simulation
        void step() {
            updateRooms();
            if (circuitsDirty || clock % 200 == 0) buildCircuits();
            for (Room r : rooms) {
                if (!level.isLoaded(r.seed)) continue;
                r.storageKw = 0;
                r.crafting = false;
                r.buses = 0;
                r.controllers.clear();
                r.bays.keySet().retainAll(r.storage.keySet());
                for (var e : r.storage.entrySet()) {
                    BlockPos p = e.getKey();
                    UraniumStorage.Role role = e.getValue();
                    UraniumStorage.Network n = UraniumStorage.Networks.get(level, p);
                    double kw = 0;
                    if (n.online()) {
                        boolean big = role == UraniumStorage.Role.CONTROLLER || role == UraniumStorage.Role.ASSEMBLER;
                        kw = (big ? 2 : 1) / FE_PER_KW;
                        if (role == UraniumStorage.Role.BUS) r.buses++;
                        if (role == UraniumStorage.Role.CONTROLLER && n.controllers.get(0).equals(p)) {
                            r.controllers.add(p);
                            if (!UraniumStorage.Crafting.jobs(level, p).isEmpty()) {
                                r.crafting = true;
                                kw += Math.min(8, UraniumRack.makers(n).size()) * (1 + UraniumRack.rounds(r, n)) * UraniumStorage.Crafting.FE_PER_STEP / 10.0 / FE_PER_KW;
                            }
                        }
                    } else if (role == UraniumStorage.Role.CONTROLLER && !n.controllers.isEmpty() && n.controllers.get(0).equals(p)) r.controllers.add(p);
                    boolean cabinet = role == UraniumStorage.Role.CABINET;
                    if (cabinet) kw = UraniumDatacenter.heat(level, p); // elle chauffe des qu'elle est alimentee
                    r.storageKw += kw;
                    double[] b = r.bays.computeIfAbsent(p, k -> new double[] { r.temp, 0 });
                    b[1] = kw;
                    b[0] += (r.inlet(p) + (cabinet ? 1.2 * kw - UraniumDatacenter.chill(level, p) : 12 * kw) - b[0]) * DT / 6;
                }
                r.rackKw = 0;
                for (Rack k : r.racks) k.built = !level.isLoaded(k.pos) || UraniumWorkshops.free(level, k.pos);
                for (Rack k : r.racks) { k.step(level); r.rackKw += k.kw; }
            }
            for (Rack k : racks.values()) if (k.room == null) { k.built = !level.isLoaded(k.pos) || UraniumWorkshops.free(level, k.pos); k.step(level); }
            for (Circuit c : circuits) c.step(this);
            for (Room r : rooms) {
                if (!level.isLoaded(r.seed)) continue;
                r.cool = r.warm = r.latent = 0;
                double fans = 0;
                for (Indoor u : r.units) { double q = u.circuit == null ? 0 : u.cool; r.cool += Math.max(0, q); r.latent += u.circuit == null ? 0 : u.latent; r.warm += Math.max(0, -q); fans += u.fanKw(); }
                r.burn(level);
                r.heat = r.storageKw + r.rackKw + r.burnKw + fans;
                for (Outdoor o : outdoors.values()) if (o.room == r && !r.open && o.circuit != null) r.heat += (o.circuit.reverse ? o.circuit.recovered - o.circuit.cool : o.circuit.heat - o.circuit.recovered) / o.circuit.outdoors.size();
                r.ambient = around(r);
                r.leak = r.ua() * (r.ambient - r.temp);
                double k = TIME * DT / r.capacity(), damp = 1 + k * r.ua();
                r.temp = clamp(r.temp + k * (r.heat + r.leak + r.warm + r.latent - r.cool) / damp, -20, 95);
                r.humid(air(r.seed, ambient(r.seed)));
                int st = r.stage == 2 ? r.temp < STOP_END ? 0 : 2 : r.temp >= STOP_AT ? 2 : r.stage == 1 ? r.temp < SLOW_END ? 0 : 1 : r.temp >= SLOW_AT ? 1 : 0;
                if (st == 2 && r.stage != 2) for (BlockPos p : r.controllers) showController(p, false);
                r.stage = st;
                if (clock % HISTORY_TICKS == 0) r.sample();
            }
            faults();
            comfort();
            findAlerts();
            for (Rack k : racks.values()) status(k.pos, k.hot || k.room != null && k.room.stage == 2 && k.on ? 2 : k.kw > 0 ? 1 : 0);
            for (Indoor u : indoors.values()) status(u.pos, u.faults != 0 ? 2 : u.running() ? 1 : 0);
            for (Outdoor o : outdoors.values()) status(o.pos, o.faults != 0 ? 2 : o.circuit != null && o.circuit.speed > 0 && !o.has(F_COMPRESSOR) ? 1 : 0);
            boolean all = clock % 200 == 0;
            for (Device d : devices()) if (all || d.dirty) store(d);
            if (all && !rooms.isEmpty()) saved.setDirty();
            sendAirflow();
        }

        List<Device> devices() {
            List<Device> l = new ArrayList<>(racks.values());
            l.addAll(indoors.values());
            l.addAll(outdoors.values());
            return l;
        }

        void showController(BlockPos p, boolean on) {
            if (!level.isLoaded(p)) return;
            BlockState s = level.getBlockState(p);
            if (s.getBlock().getStateDefinition().getProperty("active") instanceof net.minecraft.world.level.block.state.properties.BooleanProperty b && s.getValue(b) != on)
                level.setBlock(p, s.setValue(b, on), Block.UPDATE_CLIENTS);
        }

        void status(BlockPos p, int v) {
            if (!level.isLoaded(p)) return;
            BlockState s = level.getBlockState(p);
            if (s.getBlock().getStateDefinition().getProperty("status") instanceof IntegerProperty i && s.getValue(i) != v)
                level.setBlock(p, s.setValue(i, v), Block.UPDATE_CLIENTS);
        }

        // ---- confort : joueurs, cultures (2026-12-29)
        final Map<UUID, Integer> inside = new HashMap<>();

        Room roomAt(BlockPos p) { for (Room r : rooms) if (!r.open && r.cells.contains(p.asLong())) return r; return null; }

        void comfort() {
            for (ServerPlayer p : level.players()) {
                Room r = roomAt(BlockPos.containing(p.getEyePosition()));
                if (r != null && !p.isSpectator()) r.seenAt = clock;
                if (r != null && !r.conditioned()) r = null;
                int id = r == null ? 0 : r.id, old = inside.getOrDefault(p.getUUID(), 0);
                if (id != old) {
                    inside.put(p.getUUID(), id);
                    if (r != null) p.sendOverlayMessage(Component.literal(String.format(Locale.ROOT, "%s: %.0f °C%s", r.name(), r.temp, r.nice() ? ", comfortable" : r.temp > NICE_HIGH ? ", too warm" : ", too cold")).withStyle(r.nice() ? ChatFormatting.GREEN : r.temp > NICE_HIGH ? ChatFormatting.GOLD : ChatFormatting.AQUA));
                }
                if (r != null && r.nice() && clock % 80 == 0 && p.getHealth() < p.getMaxHealth() && p.getFoodData().getFoodLevel() > 6) p.heal(1);
            }
            for (Room r : rooms) r.occupied = clock - r.seenAt < ECO_WAIT;
            for (Room r : rooms) { // une serre : les plantes d'une salle agreable poussent deux fois plus vite
                if (!r.nice() || r.air.length == 0 || !level.isLoaded(r.seed)) continue;
                double tries = r.air.length * STEP * 3 / 4096.0;
                int n = Math.min(64, (int) tries + (level.getRandom().nextDouble() < tries % 1 ? 1 : 0));
                for (int i = 0; i < n; i++) {
                    BlockPos p = BlockPos.of(r.air[level.getRandom().nextInt(r.air.length)]);
                    if (!level.isLoaded(p)) continue;
                    BlockState s = level.getBlockState(p);
                    if (s.isRandomlyTicking() && s.getBlock() instanceof net.minecraft.world.level.block.BonemealableBlock) s.randomTick(level, p, level.getRandom());
                }
            }
        }

        // ---- pannes
        void faults() {
            if (!randomFaults) return;
            for (Indoor u : indoors.values()) if (u.running() && u.faults == 0 && level.getRandom().nextDouble() < FAULT_CHANCE) {
                u.faults = INDOOR_FAULTS[level.getRandom().nextInt(INDOOR_FAULTS.length)];
                u.dirty = true;
            }
            for (Outdoor o : outdoors.values()) if (o.circuit != null && o.circuit.speed > 0 && o.faults == 0 && level.getRandom().nextDouble() < FAULT_CHANCE) {
                o.faults = OUTDOOR_FAULTS[level.getRandom().nextInt(OUTDOOR_FAULTS.length)];
                o.dirty = true;
            }
        }

        private void alert(Map<String, Alert> out, String key, int lvl, String text, BlockPos where) {
            Alert a = alerts.get(key);
            boolean fresh = a == null || a.level() < lvl;
            out.put(key, new Alert(lvl, text, a == null ? clock : a.since(), where));
            if (fresh && lvl == 2) for (ServerPlayer p : level.players()) if (p.blockPosition().distSqr(where) < 64 * 64) {
                p.sendOverlayMessage(Component.literal("Climate alarm: " + text).withStyle(ChatFormatting.RED));
                level.playSound(null, p.getX(), p.getY(), p.getZ(), SoundEvents.NOTE_BLOCK_BELL, SoundSource.BLOCKS, 0.8f, 0.6f);
            }
        }

        void findAlerts() {
            Map<String, Alert> out = new LinkedHashMap<>();
            for (Room r : rooms) {
                if (!level.isLoaded(r.seed)) continue;
                String n = r.name(), t = " (" + Math.round(r.temp) + " C)";
                if (r.stage == 2) alert(out, "stop" + r.id, 2, n + " overheated" + t + ": servers stopped", r.seed);
                else if (r.stage == 1) alert(out, "hot" + r.id, 2, n + " is too hot" + t + ": servers slowed down", r.seed);
                else if (!r.open && r.temp > 35) alert(out, "warm" + r.id, 1, n + " is getting hot" + t, r.seed);
                double demand = 0;
                int active = 0;
                for (Indoor u : r.units) if (u.running() && u.mode != FAN && u.mode != DRY) { active++; demand += u.demand; }
                boolean lacking = active > 0 && demand / active > 0.95 && Math.abs(r.temp - r.setpoint()) > 2;
                r.overload = lacking ? r.overload + DT : 0;
                if (r.overload > 30) alert(out, "cap" + r.id, 1, n + ": not enough climate power, add units", r.seed);
                if (r.open && !r.units.isEmpty()) alert(out, "open" + r.id, 1, n + " is not closed: the treated air escapes", r.seed);
            }
            for (Rack k : racks.values()) if (k.hot) alert(out, "rack" + k.pos, 2, "Server rack at " + k.at() + " shut down (" + Math.round(k.temp) + " C)", k.pos);
            for (Indoor u : indoors.values()) {
                String n = "Indoor unit at " + u.at() + ": ";
                for (int f : INDOOR_FAULTS) if (u.has(f)) alert(out, "f" + f + u.pos, 2, n + faultName(f, false), u.pos);
                if (u.filter > 0.9) alert(out, "filter" + u.pos, 1, n + "clean its filter", u.pos);
                if (u.circuit == null) alert(out, "alone" + u.pos, 1, n + "not linked to an outdoor unit", u.pos);
            }
            for (Outdoor o : outdoors.values()) {
                String n = "Outdoor unit at " + o.at() + ": ";
                for (int f : OUTDOOR_FAULTS) if (o.has(f)) alert(out, "f" + f + o.pos, 2, n + faultName(f, true), o.pos);
                if (o.circuit != null && !o.circuit.powered) alert(out, "power" + o.pos, 1, n + "no power", o.pos);
                else if (o.circuit != null && o.circuit.limit > 0) alert(out, "hp" + o.pos, 1, n + (o.circuit.limit == 1 ? "high" : "low") + " pressure limit", o.pos);
            }
            alerts.clear();
            alerts.putAll(out);
        }

        // ---- flux d'air visibles : les joueurs proches recoivent l'etat des appareils en marche
        void sendAirflow() {
            for (ServerPlayer p : level.players()) {
                ListTag l = new ListTag();
                for (Indoor u : indoors.values()) if (u.fanSpeed > 0.05 && u.pos.distSqr(p.blockPosition()) < 40 * 40) {
                    CompoundTag c = new CompoundTag();
                    c.putInt("k", 0);
                    c.putLong("p", u.pos.asLong());
                    c.putInt("f", u.facing.ordinal());
                    c.putFloat("v", (float) u.fanSpeed);
                    c.putBoolean("cold", u.supply < u.roomTemp() - 1.5);
                    c.putBoolean("warm", u.supply > u.roomTemp() + 1.5);
                    c.putBoolean("big", u.size > 1);
                    l.add(c);
                }
                for (Rack r : racks.values()) if (r.kw > 0.5 && r.pos.distSqr(p.blockPosition()) < 40 * 40) {
                    CompoundTag c = new CompoundTag();
                    c.putInt("k", 1);
                    c.putLong("p", r.pos.asLong());
                    c.putInt("f", r.facing.ordinal());
                    c.putFloat("v", (float) (r.kw / 6));
                    BlockPos to = null;
                    if (r.room != null) for (Indoor u : r.room.units) if (u.fanSpeed > 0.05 && (to == null || u.pos.distSqr(r.pos) < to.distSqr(r.pos))) to = u.pos;
                    if (to != null) c.putLong("to", to.asLong());
                    l.add(c);
                }
                for (Outdoor o : outdoors.values()) if ((o.fanSpeed > 0.05 || o.circuit != null && o.circuit.speed > 0) && o.pos.distSqr(p.blockPosition()) < 40 * 40) {
                    CompoundTag c = new CompoundTag();
                    c.putInt("k", 2);
                    c.putLong("p", o.pos.asLong());
                    c.putInt("f", o.facing.ordinal());
                    c.putFloat("v", (float) o.fanSpeed);
                    c.putFloat("s", o.circuit == null || o.has(F_COMPRESSOR) ? 0 : (float) o.circuit.speed);
                    c.putBoolean("steam", o.circuit != null && o.circuit.defrost && o.frost > 0);
                    c.putBoolean("cold", o.circuit != null && o.circuit.reverse);
                    c.putBoolean("big", o.size > 1);
                    l.add(c);
                }
                boolean had = AIRFLOW.contains(p.getUUID());
                if (l.isEmpty() && !had) continue;
                if (l.isEmpty()) AIRFLOW.remove(p.getUUID());
                else AIRFLOW.add(p.getUUID());
                CompoundTag t = new CompoundTag();
                t.put("air", l);
                PacketDistributor.sendToPlayer(p, new View(V_AIR, false, t));
            }
        }

        // ---- effets sur le reseau de stockage
        void pause() {
            paused.clear();
            long time = level.getGameTime();
            for (Room r : rooms) {
                if (r.stage == 0) continue;
                for (BlockPos c : r.controllers) {
                    UraniumStorage.Network n = UraniumStorage.Networks.get(level, c);
                    boolean stop = r.stage == 2;
                    if (stop || time % 20 == 0) paused.addAll(n.controllers);       // un pas d'autocraft sur deux
                    if (stop || time / 10 % 2 == 0) { paused.addAll(n.buses); paused.addAll(n.others); } // un transfert sur deux
                }
            }
            Set<BlockPos> t = UraniumStorage.TICKING.get(level);
            if (paused.isEmpty() || t == null) return;
            paused.retainAll(t);
            t.removeAll(paused);
        }

        void resume() {
            Set<BlockPos> t = UraniumStorage.TICKING.get(level);
            if (t != null) t.addAll(paused);
        }

        void tick() {
            clock++;
            for (Circuit c : circuits) c.pay(level);
            for (Rack r : racks.values()) {
                if (!r.on || r.hot || r.room != null && r.room.stage == 2) { r.powered = energy(level, r.pos) >= 60; continue; }
                if (!r.powered) { r.powered = energy(level, r.pos) >= 60; continue; }
                r.owed += Math.max(RACK_IDLE, r.kw) * FE_PER_KW;
                int n = (int) r.owed;
                r.owed -= n;
                r.powered = take(level, r.pos, n);
            }
            if (clock % 20 == 0) validate();
            if (clock % STEP == 0) step();
        }
    }

    static final Set<UUID> AIRFLOW = new HashSet<>();

    /** Temperatures et historiques des salles (les reglages des appareils sont dans leur bloc). */
    static final class Saved extends SavedData {
        static final SavedDataType<Saved> TYPE = new SavedDataType<>(id("climate"), l -> new Saved(new CompoundTag()), l -> CompoundTag.CODEC.xmap(Saved::new, Saved::tag));
        final CompoundTag raw;
        java.lang.ref.WeakReference<Site> site = new java.lang.ref.WeakReference<>(null);

        Saved(CompoundTag raw) { this.raw = raw; }

        CompoundTag tag() {
            Site s = site.get();
            return s == null ? raw : s.save();
        }
    }

    // ===================================================================== evenements du monde
    record PendingChunk(Level level, ChunkPos pos) {}

    static final Queue<PendingChunk> PENDING = new ConcurrentLinkedQueue<>();

    static List<PendingChunk> pendingIn(Level l) {
        List<PendingChunk> out = new ArrayList<>();
        for (PendingChunk c : PENDING) if (c.level() == l) out.add(c);
        return out;
    }

    @SubscribeEvent
    public static void chunkLoad(ChunkEvent.Load e) {
        if (e.getLevel() instanceof ServerLevel l) PENDING.add(new PendingChunk(l, e.getChunk().getPos()));
    }

    static boolean relevant(BlockState s) {
        UraniumStorage.Role r = UraniumStorage.role(s);
        return kind(s) != null || r != null && r != UraniumStorage.Role.CABLE && r != UraniumStorage.Role.FIBER;
    }

    @SubscribeEvent
    public static void neighborNotify(BlockEvent.NeighborNotifyEvent e) {
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        BlockPos pos = e.getPos();
        Site s = SITES.get(l);
        if (s == null && !relevant(e.getState())) return;
        if (s == null) s = site(l);
        s.track(pos, e.getState());
        for (Room r : s.rooms) if (r.due > s.clock + 10 && (r.cells.contains(pos.asLong()) || r.touches(pos))) r.due = s.clock + 10; // un mur a change
        boolean near = false;
        for (Direction d : Direction.values()) near |= l.isLoaded(pos.relative(d)) && carriesR32(l, pos.relative(d));
        if (!near && kind(e.getState()) == null) return;
        s.circuitsDirty = true;
        updateLine(l, pos);
        for (Direction d : Direction.values()) updateLine(l, pos.relative(d));
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void beforeStorage(LevelTickEvent.Post e) {
        if (e.getLevel() instanceof ServerLevel l && SITES.get(l) != null) SITES.get(l).pause();
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void afterStorage(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        for (PendingChunk pc : pendingIn(l)) {
            PENDING.remove(pc);
            LevelChunk c = l.getChunkSource().getChunkNow(pc.pos().x(), pc.pos().z());
            if (c == null) continue;
            for (BlockEntity be : c.getBlockEntities().values()) if (relevant(be.getBlockState())) site(l).track(be.getBlockPos(), be.getBlockState());
        }
        Site s = SITES.get(l);
        if (s == null) return;
        s.resume();
        s.tick();
        // Les cables FE du mod ne livrent qu'aux blocs qui declarent une connexion sur leurs faces.
        if (s.clock % 20 == 1) {
            for (BlockPos p : s.racks.keySet()) acceptCables(l, p);
            for (Outdoor o : s.outdoors.values()) if (o.size == 1) acceptCables(l, o.pos);
        }
    }

    static void acceptCables(Level l, BlockPos p) {
        BlockEntity be = l.isLoaded(p) ? l.getBlockEntity(p) : null;
        if (be == null) return;
        CompoundTag pd = be.getPersistentData();
        if (!pd.getBooleanOr("cablesFCopperUp", false)) for (String side : UraniumStorage.SIDES) pd.putBoolean("cablesFCopper" + side, true);
    }

    @SubscribeEvent
    public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e) {
        SITES.clear();
        PENDING.clear();
        SESSIONS.clear();
        AIRFLOW.clear();
    }

    // ===================================================================== interfaces : qui regarde quoi
    static final int V_DASHBOARD = 0, V_UNIT = 1, V_AIR = 3;

    /** kind : ecran ouvert ; pos : appareil commande ; anchor et range : ou le joueur doit rester. */
    record Session(net.minecraft.resources.ResourceKey<Level> dim, int kind, BlockPos pos, BlockPos anchor, int range, int tab) {}

    static final Map<UUID, Session> SESSIONS = new HashMap<>();

    static void open(ServerPlayer p, int kind, BlockPos pos, BlockPos anchor, int range, int tab) {
        SESSIONS.put(p.getUUID(), new Session(p.level().dimension(), kind, pos, anchor, range, tab));
        send(p, true);
    }

    static Session session(ServerPlayer p) {
        Session s = SESSIONS.get(p.getUUID());
        if (s == null) return null;
        if (s.dim() == p.level().dimension() && p.level().isLoaded(s.pos()) && (p.blockPosition().distSqr(s.anchor()) <= (double) s.range() * s.range() || UraniumComputer.reaches(p, s.anchor()))) return s;
        SESSIONS.remove(p.getUUID());
        return null;
    }

    static void send(ServerPlayer p, boolean open) {
        Session s = session(p);
        if (s == null) {
            CompoundTag t = new CompoundTag();
            t.putBoolean("closed", true);
            PacketDistributor.sendToPlayer(p, new View(V_DASHBOARD, false, t));
            return;
        }
        Site site = site(p.level());
        CompoundTag t = switch (s.kind()) {
            case V_UNIT -> site.indoors.get(s.pos()) == null ? null : unitTag(site.indoors.get(s.pos()));
            default -> dashboard(site, s.anchor());
        };
        if (t == null) {
            t = new CompoundTag();
            t.putBoolean("closed", true);
        }
        t.putInt("tab", s.tab());
        PacketDistributor.sendToPlayer(p, new View(s.kind(), open, t));
    }

    static CompoundTag unitTag(Indoor u) {
        CompoundTag c = new CompoundTag();
        c.putLong("p", u.pos.asLong());
        c.putBoolean("on", u.on);
        c.putBoolean("run", u.running());
        c.putInt("mode", u.mode);
        c.putInt("set", u.setpoint);
        c.putInt("fan", u.fan);
        c.putInt("faults", u.faults);
        c.putInt("tests", u.tests);
        c.putBoolean("eco", u.eco);
        c.putBoolean("save", u.saving());
        c.putInt("boost", (int) Math.ceil(u.boost));
        c.putFloat("rec", (float) u.recovered);
        c.putFloat("rh", u.room == null ? Float.NaN : (float) u.room.humidity());
        c.putFloat("water", (float) u.drained());
        c.putFloat("filter", (float) u.filter);
        c.putBoolean("defrost", u.heating && u.circuit != null && u.circuit.defrost);
        c.putBoolean("preheat", u.heating && u.cooling && u.circuit != null && u.circuit.reverse && u.fanSpeed < 0.15);
        c.putFloat("v", (float) u.fanSpeed);
        c.putFloat("t", u.has(F_PROBE) ? Float.NaN : (float) u.probe);
        c.putFloat("sup", (float) u.supply);
        c.putFloat("dem", (float) u.demand);
        c.putFloat("cool", (float) u.cool);
        c.putFloat("fkw", (float) u.fanKw());
        c.putBoolean("heat", u.heating);
        c.putBoolean("wait", u.seenDemand() > 0 && u.served() == 0 && u.recovered < 0.2);
        c.putFloat("kw", (float) (u.size * UNIT_KW));
        c.putBoolean("nice", u.room != null && u.room.nice());
        c.putInt("circuit", u.circuit == null ? 0 : u.circuit.index);
        c.putBoolean("power", u.circuit != null && u.circuit.powered);
        c.putString("room", u.room == null ? "No room" : u.room.name());
        return c;
    }

    static CompoundTag rackTag(Rack r) {
        CompoundTag c = new CompoundTag();
        c.putLong("p", r.pos.asLong());
        c.putString("n", "Compute rack");
        c.putFloat("cpu", (float) r.cpu);
        c.putFloat("gpu", (float) r.gpu);
        c.putFloat("t", (float) r.temp);
        c.putFloat("kw", (float) r.kw);
        return c;
    }

    static CompoundTag dashboard(Site site, BlockPos anchor) {
        CompoundTag t = new CompoundTag();
        List<Room> rooms = new ArrayList<>();
        for (Room r : site.rooms) if (site.level.isLoaded(r.seed) && r.dist(anchor) < 128) rooms.add(r);
        rooms.sort(Comparator.comparing((Room r) -> r.open).thenComparing(r -> r.units.isEmpty()).thenComparingInt(r -> r.id));
        ListTag rl = new ListTag();
        Set<Circuit> cs = new LinkedHashSet<>();
        for (Room r : rooms.subList(0, Math.min(12, rooms.size()))) {
            CompoundTag c = new CompoundTag();
            c.putInt("id", r.id);
            c.putString("n", r.name());
            c.putFloat("t", (float) r.temp);
            c.putFloat("amb", (float) site.ambient(r.seed));
            c.putFloat("rh", (float) r.humidity());
            c.putFloat("latent", (float) r.latent);
            c.putInt("vol", r.cells.size());
            c.putBoolean("open", r.open);
            c.putInt("stage", r.stage);
            c.putFloat("heat", (float) r.heat);
            c.putFloat("cool", (float) r.cool);
            c.putFloat("warm", (float) r.warm);
            c.putFloat("need", (float) r.need());
            double can = 0;
            for (Indoor u : r.units) can += u.size * UNIT_KW;
            c.putFloat("can", (float) can);
            c.putBoolean("nice", r.nice());
            c.putFloat("leak", (float) r.leak);
            c.putFloat("skw", (float) r.storageKw);
            c.putFloat("rkw", (float) r.rackKw);
            c.putFloat("bkw", (float) r.burnKw);
            c.putString("label", r.label);
            c.putFloat("set", (float) r.setpoint());
            c.putIntArray("hist", Site.history(r));
            double ac = 0;
            ListTag ul = new ListTag();
            for (Indoor u : r.units) {
                ul.add(unitTag(u));
                ac += u.acKw();
                if (u.circuit != null) cs.add(u.circuit);
            }
            c.putFloat("ac", (float) ac);
            c.put("units", ul);
            ListTag bl = new ListTag();
            for (Rack k : r.racks) bl.add(rackTag(k));
            for (var e : r.bays.entrySet()) {
                UraniumStorage.Role role = r.storage.get(e.getKey());
                if (role != UraniumStorage.Role.CONTROLLER && role != UraniumStorage.Role.ASSEMBLER && role != UraniumStorage.Role.CABINET) continue;
                CompoundTag b = new CompoundTag();
                b.putLong("p", e.getKey().asLong());
                b.putString("n", role == UraniumStorage.Role.CONTROLLER ? "Controller" : role == UraniumStorage.Role.CABINET ? "Cabinet" : "Assembler");
                b.putFloat("t", (float) e.getValue()[0]);
                b.putFloat("kw", (float) e.getValue()[1]);
                bl.add(b);
            }
            c.put("bays", bl);
            // plan vu du dessus
            int x0 = Integer.MAX_VALUE, z0 = Integer.MAX_VALUE, x1 = Integer.MIN_VALUE, z1 = Integer.MIN_VALUE;
            for (LongIterator it = r.cells.iterator(); it.hasNext(); ) {
                long p = it.nextLong();
                x0 = Math.min(x0, BlockPos.getX(p));
                x1 = Math.max(x1, BlockPos.getX(p));
                z0 = Math.min(z0, BlockPos.getZ(p));
                z1 = Math.max(z1, BlockPos.getZ(p));
            }
            for (Device d : r.units) { x0 = Math.min(x0, d.pos.getX()); x1 = Math.max(x1, d.pos.getX()); z0 = Math.min(z0, d.pos.getZ()); z1 = Math.max(z1, d.pos.getZ()); }
            for (Device d : r.racks) { x0 = Math.min(x0, d.pos.getX()); x1 = Math.max(x1, d.pos.getX()); z0 = Math.min(z0, d.pos.getZ()); z1 = Math.max(z1, d.pos.getZ()); }
            int w = Math.min(48, x1 - x0 + 1), h = Math.min(48, z1 - z0 + 1);
            if (w > 0 && h > 0) {
                byte[] plan = new byte[w * h];
                for (LongIterator it = r.cells.iterator(); it.hasNext(); ) {
                    long p = it.nextLong();
                    int x = BlockPos.getX(p) - x0, z = BlockPos.getZ(p) - z0;
                    if (x < w && z < h) plan[z * w + x] = 1;
                }
                c.putInt("x0", x0);
                c.putInt("z0", z0);
                c.putInt("w", w);
                c.putInt("h", h);
                c.putByteArray("plan", plan);
            }
            rl.add(c);
        }
        for (Circuit c : site.circuits) for (Outdoor o : c.outdoors) if (o.pos.distSqr(anchor) < 128 * 128) cs.add(c);
        t.put("rooms", rl);
        ListTag cl = new ListTag();
        for (Circuit c : cs) {
            CompoundTag k = new CompoundTag();
            k.putInt("i", c.index);
            k.putBoolean("power", c.powered);
            k.putInt("limit", c.limit);
            k.putBoolean("rev", c.reverse);
            k.putInt("pipes", c.pipes);
            k.putFloat("speed", (float) c.speed);
            k.putFloat("te", (float) c.cycle.te);
            k.putFloat("tc", (float) c.cycle.tc);
            k.putFloat("pl", (float) c.cycle.pLow);
            k.putFloat("ph", (float) c.cycle.pHigh);
            k.putFloat("t1", (float) c.cycle.tSuction);
            k.putFloat("t2", (float) c.cycle.tDischarge);
            k.putFloat("t3", (float) c.cycle.tLiquid);
            k.putFloat("x", (float) c.cycle.quality);
            k.putFloat("flow", (float) (c.flow * 1000));
            k.putFloat("cool", (float) c.cool);
            k.putFloat("heat", (float) c.heat);
            k.putFloat("rec", (float) c.recovered);
            k.putFloat("cop", (float) c.cop());
            k.putBoolean("defrost", c.defrost);
            k.putFloat("frost", (float) c.outdoors.stream().mapToDouble(o -> o.frost).max().orElse(0));
            k.putFloat("comp", (float) c.compressorKw);
            k.putFloat("ofan", (float) c.outFanKw);
            k.putFloat("ifan", (float) c.inFanKw);
            k.putFloat("amb", (float) c.ambient);
            ListTag ol = new ListTag();
            for (Outdoor o : c.outdoors) {
                CompoundTag x = new CompoundTag();
                x.putLong("p", o.pos.asLong());
                x.putInt("faults", o.faults);
                x.putInt("tests", o.tests);
                x.putFloat("v", (float) o.fanSpeed);
                long fe = 0;
                for (BlockPos q : o.supply(site.level)) fe += energy(site.level, q);
                x.putLong("fe", fe);
                x.putFloat("kw", (float) (o.size * OUTDOOR_KW));
                ol.add(x);
            }
            k.put("out", ol);
            ListTag il = new ListTag();
            for (Indoor u : c.indoors) il.add(unitTag(u));
            k.put("in", il);
            cl.add(k);
        }
        t.put("circuits", cl);
        List<Alert> al = new ArrayList<>();
        for (Alert a : site.alerts.values()) if (a.where().distSqr(anchor) < 128 * 128) al.add(a);
        al.sort(Comparator.comparingInt((Alert a) -> -a.level()).thenComparingLong(a -> -a.since()));
        ListTag tl = new ListTag();
        for (Alert a : al.subList(0, Math.min(20, al.size()))) {
            CompoundTag x = new CompoundTag();
            x.putInt("l", a.level());
            x.putString("m", a.text());
            x.putInt("s", (int) ((site.clock - a.since()) / 20));
            tl.add(x);
        }
        t.put("alerts", tl);
        t.putBoolean("random", site.randomFaults);
        return t;
    }

    // ===================================================================== paquets
    public record View(int kind, boolean open, CompoundTag data) implements CustomPacketPayload {
        public static final Type<View> TYPE = new Type<>(id("climate_view"));
        public static final StreamCodec<RegistryFriendlyByteBuf, View> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, View::kind,
                ByteBufCodecs.BOOL, View::open, ByteBufCodecs.TRUSTED_COMPOUND_TAG, View::data, View::new);
        @Override public Type<View> type() { return TYPE; }
    }

    static final int REFRESH = 0, OPEN_FROM_TERMINAL = 1, POWER = 2, SETPOINT = 3, MODE = 4, FAN_SPEED = 5,
            FAULT = 8, RANDOM = 9, OPEN_UNIT = 10, BACK = 11, CLOSE = 12, ROOM_SETPOINT = 13, OPEN_RACK = 14, ECO = 15, TURBO = 16, CLEAN = 17, ROOM = 32; // ROOM + POWER, MODE, ECO ou TURBO : toutes les unites d'une salle ; pos porte alors la valeur, value la salle

    public record Order(int op, long pos, int value) implements CustomPacketPayload {
        public static final Type<Order> TYPE = new Type<>(id("climate_order"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Order> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Order::op,
                ByteBufCodecs.VAR_LONG, Order::pos, ByteBufCodecs.VAR_INT, Order::value, Order::new);
        @Override public Type<Order> type() { return TYPE; }
    }

    public record Rename(int room, String name) implements CustomPacketPayload {
        public static final Type<Rename> TYPE = new Type<>(id("climate_rename"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Rename> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Rename::room, ByteBufCodecs.stringUtf8(24), Rename::name, Rename::new);
        @Override public Type<Rename> type() { return TYPE; }
    }

    static void rename(ServerPlayer p, Rename m) {
        Session s = session(p);
        if (s == null || s.kind() != V_DASHBOARD) return;
        Site site = site(p.level());
        for (Room r : site.rooms) if (r.id == m.room() && r.dist(s.anchor()) < 160) { r.label = net.minecraft.util.StringUtil.filterText(m.name()).strip(); site.saved.setDirty(); }
        send(p, false);
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("climate1");
        r.playToClient(View.TYPE, View.CODEC, (p, ctx) -> ctx.enqueueWork(() -> UraniumClimateClient.accept(p)));
        r.playToServer(Order.TYPE, Order.CODEC, (p, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer sp) order(sp, p); }));
        r.playToServer(Rename.TYPE, Rename.CODEC, (p, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer sp) rename(sp, p); }));
    }

    static void order(ServerPlayer p, Order o) {
        if (o.op() == CLOSE) { SESSIONS.remove(p.getUUID()); return; }
        if (o.op() == OPEN_FROM_TERMINAL) {
            if (!(p.containerMenu instanceof UraniumStorage.TerminalMenu m) || !m.stillValid(p)) return;
            BlockPos at = m.pos;
            boolean far = m.wireless;
            p.closeContainer();
            open(p, V_DASHBOARD, at, at, far ? 128 : 12, 0);
            return;
        }
        Session s = session(p);
        if (s == null) { send(p, false); return; }
        if (o.op() == REFRESH) { send(p, false); return; }
        Site site = site(p.level());
        boolean board = s.kind() == V_DASHBOARD;
        BlockPos pos = BlockPos.of(o.pos());
        // Une telecommande ne commande que son unite ; le tableau de bord voit tout ce qui est a portee.
        if (!board && o.op() != BACK && !pos.equals(s.pos())) return;
        if (board && pos.distSqr(s.anchor()) > 160 * 160 && o.op() != RANDOM && o.op() != ROOM_SETPOINT && o.op() < ROOM) return;
        switch (o.op()) {
            case BACK -> { if (s.tab() >= 100) open(p, V_DASHBOARD, s.anchor(), s.anchor(), s.range(), 0); }
            case OPEN_UNIT -> { if (board && site.indoors.containsKey(pos)) open(p, V_UNIT, pos, s.anchor(), s.range(), 100); }
            case OPEN_RACK -> {
                if (!board || !site.racks.containsKey(pos) || UraniumDatacenter.refused(p, UraniumStorage.Networks.get(p.level(), pos), UraniumDatacenter.ADMIN)) return;
                SESSIONS.remove(p.getUUID());
                UraniumRack.open(p, pos, q -> q.blockPosition().distSqr(s.anchor()) <= (double) s.range() * s.range());
                return;
            }
            case RANDOM -> { if (board) { site.randomFaults = !site.randomFaults; site.saved.setDirty(); } }
            case ROOM_SETPOINT -> {
                if (board) for (Room r : site.rooms) if (r.id == o.value() && r.dist(s.anchor()) < 160) for (Indoor u : r.units) command(p, u, SETPOINT, u.setpoint + (o.pos() > 0 ? 1 : -1));
            }
            case ROOM + POWER, ROOM + MODE, ROOM + ECO, ROOM + TURBO -> { // pos : 1 allume, 0 eteint ; ou le mode
                if (board) for (Room r : site.rooms) if (r.id == o.value() && r.dist(s.anchor()) < 160) for (Indoor u : r.units) {
                    int op = o.op() - ROOM, v = (int) o.pos();
                    if (op == MODE || (op == POWER ? u.on : op == ECO ? u.eco : u.boost > 0) != (v != 0)) command(p, u, op, v);
                }
            }
            case POWER, SETPOINT, MODE, FAN_SPEED, ECO, TURBO, CLEAN -> { Indoor u = site.indoors.get(pos); if (u != null) command(p, u, o.op(), o.value()); }
            case FAULT -> { if (board) testFault(p, site.device(pos), o.value()); }
            default -> {}
        }
        send(p, false);
    }

    static void command(ServerPlayer p, Indoor u, int op, int v) {
        if (u.has(F_COMM)) {
            p.sendOverlayMessage(Component.literal("No answer from this unit: communication lost").withStyle(ChatFormatting.RED));
            return;
        }
        switch (op) {
            case POWER -> u.on = !u.on;
            case SETPOINT -> u.setpoint = Math.max(SET_MIN, Math.min(SET_MAX, v));
            case MODE -> { if (v >= COOL && v <= DRY) { u.mode = v; u.integral = 0; if (v != AUTO) u.heating = v == HEAT; } }
            case FAN_SPEED -> u.fan = Math.floorMod(v, 4);
            case ECO -> u.eco = !u.eco;
            case CLEAN -> { u.filter = 0; p.level().playSound(null, u.pos, SoundEvents.BRUSH_GENERIC, SoundSource.BLOCKS, 0.8f, 1.2f); }
            case TURBO -> u.boost = u.boost > 0 || !u.running() || u.mode == FAN ? 0 : BOOST_TIME;
            default -> {}
        }
        u.dirty = true;
    }

    /** Panne d'essai : un clic la declenche, un autre l'enleve. Une vraie panne se repare avec la piece indiquee. */
    static void testFault(ServerPlayer p, Device d, int f) {
        if (d == null || d instanceof Rack) return;
        boolean ok = false;
        for (int x : d instanceof Outdoor ? OUTDOOR_FAULTS : INDOOR_FAULTS) ok |= x == f;
        if (!ok) return;
        if (!d.has(f)) { d.faults |= f; d.tests |= f; }
        else if ((d.tests & f) != 0) { d.faults &= ~f; d.tests &= ~f; }
        else { p.sendOverlayMessage(Component.literal("Real fault: right click the unit with " + partName(f)).withStyle(ChatFormatting.YELLOW)); return; }
        d.dirty = true;
    }

    static String partName(int f) {
        return switch (partFor(f)) {
            case PART_BOARD -> "a circuit board";
            case PART_COIL -> "a copper coil";
            default -> "an electric motor";
        };
    }

    // ===================================================================== clics droits
    // Priorite basse : le verrou de l'arbre technologique passe avant, comme pour le stockage.
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void rightClickBlock(PlayerInteractEvent.RightClickBlock e) {
        if (e.getHand() != InteractionHand.MAIN_HAND) return;
        BlockPos pos = e.getPos();
        Kind k = kind(e.getLevel().getBlockState(pos));
        if (k == null || k == Kind.LINE || k == Kind.RACK || // la baie : UraniumDatacenter.click
                 UraniumReactor.path(e.getLevel().getBlockState(pos)).equals(PLANT)) return; // la centrale : UraniumMultiblocks
        ItemStack held = e.getItemStack();
        String item = UraniumStorage.itemId(held);
        boolean part = item.equals(PART_MOTOR) || item.equals(PART_BOARD) || item.equals(PART_COIL);
        if (e.getEntity().isSecondaryUseActive() && !held.isEmpty() && !part && !item.equals(REMOTE)) return; // accroupi : poser un bloc contre l'appareil
        if (held.getItem() instanceof net.minecraft.world.item.BlockItem b && b.getBlock() instanceof Block bb && isPlumbing(bb.defaultBlockState())) return;
        UraniumStorage.consume(e);
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        Site site = site(p.level());
        site.track(pos, p.level().getBlockState(pos));
        Device d = site.device(pos);
        if (part && d != null && repair(p, d, held, item)) return;
        switch (k) {
            case INDOOR -> {
                if (item.equals(REMOTE)) {
                    held.set(UraniumStorage.BINDING, new UraniumStorage.Binding(p.level().dimension().identifier().toString(), pos.asLong()));
                    p.sendOverlayMessage(Component.literal("Remote paired with this indoor unit."));
                } else open(p, V_UNIT, pos, pos, 10, 0);
            }
            case OUTDOOR -> open(p, V_DASHBOARD, pos, pos, 10, 1);
            default -> open(p, V_DASHBOARD, pos, pos, 10, 0);
        }
    }

    /** Cable FE ou liaison frigorifique en main : on laisse poser contre l'appareil sans avoir a s'accroupir. */
    static boolean isPlumbing(BlockState s) {
        String n = BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath();
        return kind(s) == Kind.LINE || UraniumStorage.role(s) == UraniumStorage.Role.CABLE || n.equals("cable");
    }

    static boolean repair(ServerPlayer p, Device d, ItemStack held, String item) {
        for (int f = 1; f <= F_LEAK; f <<= 1) if (d.has(f) && partFor(f).equals(item)) {
            d.faults &= ~f;
            if ((d.tests & f) == 0) held.consume(1, p);
            d.tests &= ~f;
            d.dirty = true;
            p.sendOverlayMessage(Component.literal("Repaired: " + faultName(f, d instanceof Outdoor)).withStyle(ChatFormatting.GREEN));
            p.level().playSound(null, d.pos, SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS, 0.8f, 1.1f);
            return true;
        }
        return false;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void rightClickItem(PlayerInteractEvent.RightClickItem e) {
        ItemStack s = e.getItemStack();
        if (!UraniumStorage.is(s, REMOTE)) return;
        UraniumStorage.consume(e);
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        UraniumStorage.Binding b = s.get(UraniumStorage.BINDING);
        String why = null;
        BlockPos pos = b == null ? BlockPos.ZERO : BlockPos.of(b.pos());
        if (b == null) why = "Pair it first: right-click an indoor cooling unit.";
        else if (!p.level().dimension().identifier().toString().equals(b.dim())) why = "The unit is in another dimension.";
        else if (p.blockPosition().distSqr(pos) > REMOTE_RANGE * REMOTE_RANGE) why = "Out of range (" + REMOTE_RANGE + " blocks).";
        else if (!p.level().isLoaded(pos) || !site(p.level()).indoors.containsKey(pos)) why = "The paired unit is gone.";
        if (why != null) p.sendOverlayMessage(Component.literal(why).withStyle(ChatFormatting.RED));
        else open(p, V_UNIT, pos, pos, REMOTE_RANGE, 0);
    }

    // L'outil reseau affiche deja la consommation du reseau : on y ajoute celle de la climatisation de la salle.
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public static void networkTool(PlayerInteractEvent.RightClickBlock e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p) || p.isShiftKeyDown()) return;
        if (!UraniumStorage.is(e.getItemStack(), UraniumStorage.NETWORK_TOOL) || UraniumStorage.role(p.level().getBlockState(e.getPos())) == null) return;
        Site s = SITES.get(p.level());
        if (s == null) return;
        Room r = s.roomOf(e.getPos(), null);
        if (r == null) return;
        double ac = 0;
        for (Indoor u : r.units) ac += u.acKw();
        p.sendSystemMessage(Component.literal(String.format(Locale.ROOT, " Room: %.1f C | heat: %.1f kW | cooling: %.1f kW%s", r.temp, r.heat, r.cool,
                r.stage == 2 ? " | STOPPED (too hot)" : r.stage == 1 ? " | slowed down (hot)" : "")).withStyle(r.stage > 0 ? ChatFormatting.RED : ChatFormatting.WHITE));
        p.sendSystemMessage(Component.literal(String.format(Locale.ROOT, " Climate: %.1f FE/t | racks: %.1f FE/t", ac * FE_PER_KW, r.rackKw * FE_PER_KW)));
    }

    // ===================================================================== ce que les autres systemes demandent
    /** Une ligne pour le panneau « bloc regarde », ou rien. */
    static String brief(ServerLevel l, BlockPos p) {
        Site s = SITES.get(l);
        Device d = s == null ? null : s.device(p);
        if (d instanceof Indoor u) return !u.on ? "Off" : u.faults != 0 ? "Fault: " + faultName(Integer.lowestOneBit(u.faults), false) : u.circuit == null ? "Not linked to an outdoor unit" : !u.circuit.powered ? "The outdoor unit has no power"
                : String.format(Locale.ROOT, "%.1f °C, %.0f%% humidity, set %d °C%s", u.roomTemp(), u.room == null ? 0 : u.room.humidity() * 100, u.setpoint, u.heating && u.circuit.defrost ? ", outdoor unit defrosting" : u.cool > 0.2 ? u.mode == DRY ? ", drying" : ", cooling" : u.cool < -0.2 ? ", heating" : u.saving() ? ", eco" : "");
        if (d instanceof Outdoor o && o.circuit != null) return !o.circuit.powered ? "No power" : o.circuit.defrost ? "Defrosting" : o.circuit.speed == 0 ? "Idle" : String.format(Locale.ROOT, "%s %.0f%%, %.0f FE/t, COP %.1f", o.circuit.reverse ? "Heating" : "Cooling", o.circuit.speed * 100, o.circuit.totalKw() * FE_PER_KW, o.circuit.cop());
        return "";
    }

    /** Une machine qui touche une salle agreable va plus vite ; jamais plus lentement ailleurs. */
    static boolean helps(ServerLevel l, BlockPos p, Direction front) {
        Site s = SITES.get(l);
        Room r = s == null ? null : s.roomOf(p, front);
        return r != null && r.nice();
    }

    /** Pas en plus, en quarts, donnes par les baies de calcul de la salle qui touche la machine. */
    static int overclock(ServerLevel l, BlockPos a, Direction front, BlockPos b, boolean running) {
        Site s = SITES.get(l);
        if (s == null) return 0;
        Room r = s.roomOf(a, front), o = r == null || r.racks.isEmpty() ? s.roomOf(b, front.getOpposite()) : null;
        if (o != null) r = o;
        if (r == null) return 0;
        if (running) { r.machineAt = l.getGameTime(); r.machines.put(a.immutable(), l.getGameTime()); }
        return UraniumRack.overclock(r);
    }

    /** L'air d'une salle fermee et climatisee est filtre : la radioactivite de l'air du Wasteland n'y entre pas. */
    static boolean filtered(ServerPlayer p) {
        Site s = SITES.get(p.level());
        Room r = s == null ? null : s.roomAt(BlockPos.containing(p.getEyePosition()));
        return r != null && r.conditioned();
    }

    /** Vue de la centrale, depuis n'importe laquelle de ses pieces. */
    static void openPlant(ServerPlayer p, BlockPos home) { open(p, V_DASHBOARD, home, home, 14, 1); }

    /** Puissance de la centrale, de 0 a 1, pour ses ventilateurs. */
    static double load(ServerLevel l, BlockPos home) { Site s = SITES.get(l); Outdoor o = s == null ? null : s.outdoors.get(home); return o == null || o.circuit == null ? 0 : o.circuit.speed; }

    /** La structure vient de se fermer ou de s'ouvrir. */
    static void plantChanged(ServerLevel l, BlockPos home) {
        Site s = site(l);
        s.track(home, l.getBlockState(home));
        s.circuitsDirty = true;
        for (BlockPos q : BlockPos.betweenClosed(home.offset(-7, -3, -7), home.offset(7, 6, 7))) if (l.isLoaded(q) && kind(l.getBlockState(q)) == Kind.LINE) updateLine(l, q.immutable());
    }

    private UraniumClimate() {}
}
