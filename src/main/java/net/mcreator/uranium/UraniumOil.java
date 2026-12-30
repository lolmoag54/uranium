package net.mcreator.uranium;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.phys.Vec3;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import static net.mcreator.uranium.UraniumReactor.data;
import static net.mcreator.uranium.UraniumReactor.facing;
import static net.mcreator.uranium.UraniumReactor.item;
import static net.mcreator.uranium.UraniumReactor.part;
import static net.mcreator.uranium.UraniumReactor.path;

/**
 * Pompes et petrole (2026-12-29, demande de Paul). Code personnalise verrouille ; forme des structures : UraniumMultiblocks.Kind ; grands modeles : tools/atelier/structures.js ;
 * blocs et objets : tools/atelier/pompes.js ; ecrans : UraniumConsoles.
 *
 *  - WATER, Pumping Station : remplit tous les tuyaux et toutes les machines a eau qui la touchent. Il lui faut des sources d'eau contre elle ; WATER_FULL pour le plein debit.
 *  - OIL, Pumpjack : tire le petrole d'un gisement. La gaine doit etre a moins de WELL blocs du centre du gisement. Le brut part par les oil_pipeline vers les raffineries et les
 *    generateurs a petrole, ou dans des seaux.
 *    Hors d'un gisement, elle boit le petrole visible sous la gaine (verse par un joueur, par exemple) : un seau par bloc source, qui disparait.
 *  - Gisements : un par carre de GRID blocs au plus, tire de la graine du monde. La reserve est un nombre garde avec le monde (USED) et non des blocs : les zones deja explorees en ont
 *    aussi. Les nouvelles zones montrent en plus une poche sous terre, une cheminee et une mare en surface (Field).
 *  - seismic_prospector : dit ou est le gisement le plus proche.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumOil {
    static final int WATER_FE = 60, WATER_FLOW = 400, WATER_FULL = 8, OIL_FE = 80, OIL_FLOW = 20, OIL_TRICKLE = 2;
    /** Reserves en mB : pompe a petrole et raffinerie, generateur ; ce que la raffinerie prend par cycle ; FE par mB brule dans un generateur. */
    static final int TANK = 16000, GENERATOR_TANK = 4000, CYCLE = 4000, FE_PER_MB = 24, BURN = 100;
    static final int PIPES = 256, LINE = 200;
    static final int GRID = 96, WELL = 14, DEEP = 64, POOL = 512;
    static final float CHANCE = 0.45f, CHANCE_WASTELAND = 0.65f;
    static final String CRUDE = "uranium:crude_oil_bucket";

    static final int OFF = 0, NO_POWER = 1, RUNNING = 2, DRY = 3, FULL = 4;

    private UraniumOil() {}

    /** Ce qu'une pompe touche ; refait toutes les secondes. */
    static final class Net {
        int state, flow, sources;
        /** eau : tuyaux et machines a remplir ; petrole : raffineries et generateurs au bout des pipelines */
        final List<BlockPos> out = new ArrayList<>();
        /** petrole : baies a fluides et bus d'import au bout des pipelines ou contre la pompe */
        final List<BlockPos> stores = new ArrayList<>();
        long checked = Long.MIN_VALUE / 2;
        @Nullable Deposit field;
        /** hors gisement : les sources sous la gaine, la plus proche d'abord ; le plus grand nombre vu, pour la jauge */
        List<BlockPos> pool = List.of();
        int most;
    }

    // ================================================================== gisements
    record Deposit(int x, int z, int buckets, String key) {
        double far(double px, double pz) { return Math.hypot(px - x - 0.5, pz - z - 0.5); }
    }

    private static @Nullable Deposit cell(long seed, String dim, int gx, int gz) {
        boolean waste = dim.equals(UraniumBiomes.MODID + ":" + UraniumBiomes.DIM);
        if (!waste && !dim.equals("minecraft:overworld")) return null;
        RandomSource r = RandomSource.create(seed ^ Mth.getSeed(gx, dim.hashCode(), gz));
        r.nextInt();
        if (r.nextFloat() >= (waste ? CHANCE_WASTELAND : CHANCE)) return null;
        return new Deposit(gx * GRID + 16 + r.nextInt(GRID - 32), gz * GRID + 16 + r.nextInt(GRID - 32), (waste ? 3000 : 2000) + r.nextInt(41) * 100, gx + "," + gz);
    }
    /** Le gisement du carre qui contient ce point, ou null. */
    static @Nullable Deposit cell(ServerLevel l, int x, int z) { return cell(l.getSeed(), l.dimension().identifier().toString(), Math.floorDiv(x, GRID), Math.floorDiv(z, GRID)); }
    /** Le gisement sous ce point, ou null. Son centre est toujours a 16 blocs au moins du bord de son carre. */
    static @Nullable Deposit under(ServerLevel l, BlockPos p) { Deposit d = cell(l, p.getX(), p.getZ()); return d != null && d.far(p.getX() + 0.5, p.getZ() + 0.5) <= WELL ? d : null; }

    /** mB deja tires, par gisement ; garde avec chaque dimension. */
    static final AttachmentType<Map<String, Double>> USED = AttachmentType.<Map<String, Double>>builder(() -> new HashMap<>()).serialize(Codec.unboundedMap(Codec.STRING, Codec.DOUBLE).<Map<String, Double>>xmap(HashMap::new, x -> x).fieldOf("used")).build();
    /** Seaux qui restent. */
    static int left(ServerLevel l, Deposit d) { return (int) Math.max(0, d.buckets - l.getData(USED).getOrDefault(d.key, 0.0) / 1000); }

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, h -> h.register(UraniumReactor.id("oil_used"), USED));
        e.register(Registries.FEATURE, UraniumReactor.id("oil_field"), (Supplier<Feature<?>>) Field::new);
    }

    // ================================================================== les deux pompes
    static void pump(ServerLevel l, BlockPos c, UraniumMultiblocks.Kind k, UraniumMultiblocks.Machine m, Container inv, CompoundTag d, long now) {
        Net n = m.net;
        if (now - n.checked >= 20 || now < n.checked) { n.checked = now; look(l, c, k, n); }
        n.flow = 0;
        boolean on = !d.getBooleanOr("fuOff", false) && !l.hasNeighborSignal(c);
        if (k == UraniumMultiblocks.Kind.WATER) water(l, c, m, n, on, now); else oil(l, c, m, inv, d, n, on, now);
    }

    private static boolean pay(ServerLevel l, UraniumMultiblocks.Machine m, int fe) {
        if (UraniumMultiblocks.stored(l, m) < fe) return false;
        m.rate = UraniumMultiblocks.move(l, m, fe, false);
        return true;
    }

    private static void water(ServerLevel l, BlockPos c, UraniumMultiblocks.Machine m, Net n, boolean on, long now) {
        if (!on) { n.state = OFF; return; }
        if (n.sources == 0) { n.state = DRY; return; }
        List<CompoundTag> to = new ArrayList<>();
        for (BlockPos p : n.out) { CompoundTag t = data(l, p); if (t != null && t.getBooleanOr("rcFluid", false) && space(t) >= 1) to.add(t); }
        if (to.isEmpty()) { n.state = FULL; return; }
        if (!pay(l, m, WATER_FE)) { n.state = NO_POWER; return; }
        double left = WATER_FLOW * Math.min(1.0, (double) n.sources / WATER_FULL), all = left;
        to.sort((a, b) -> Double.compare(space(a), space(b))); // le plus plein d'abord : ce qu'il ne prend pas va aux autres
        for (int i = 0; i < to.size(); i++) {
            double q = Math.min(space(to.get(i)), left / (to.size() - i));
            to.get(i).putDouble("rcWater", to.get(i).getDoubleOr("rcWater", 0) + q);
            left -= q;
        }
        n.flow = (int) Math.round(all - left);
        n.state = RUNNING;
        Vec3 v = Vec3.atCenterOf(part(c, facing(l.getBlockState(c)), 1, 0, 0));
        if (now % 40 == 0) UraniumReactor.sound(l, BlockPos.containing(v), "minecraft:block.bubble_column.upwards_ambient", SoundSource.BLOCKS, 0.8f, 0.7f);
        if (now % 25 == 0) UraniumReactor.sound(l, BlockPos.containing(v), "minecraft:entity.minecart.riding", SoundSource.BLOCKS, 0.12f, 0.6f);
        if (now % 6 == 0) UraniumVfx.fx(l, "machine/water_pump_controller", v.add(0, 1.2, 0));
    }
    private static double space(CompoundTag t) { return (t.getBooleanOr("rcSink", false) ? t.getDoubleOr("rcCap", 500) : 500) - t.getDoubleOr("rcWater", 0); }

    /** « oil » : mB dans la cuve. */
    private static void oil(ServerLevel l, BlockPos c, UraniumMultiblocks.Machine m, Container inv, CompoundTag d, Net n, boolean on, long now) {
        int tank = d.getIntOr("oil", 0), was = tank;
        int rest = n.field == null ? 0 : left(l, n.field), flow = rest > 0 || n.field == null ? OIL_FLOW : OIL_TRICKLE;
        if (!on) n.state = OFF;
        else if (n.field == null && n.pool.isEmpty() && d.getIntOr("drawn", 0) < flow) n.state = DRY;
        else if (tank + flow > TANK) n.state = FULL;
        else if (!pay(l, m, OIL_FE)) n.state = NO_POWER;
        else if (n.field == null && !draw(l, n, d, flow)) n.state = DRY;
        else {
            n.state = RUNNING;
            n.flow = flow;
            tank += flow;
            if (rest > 0) l.getData(USED).merge(n.field.key, (double) flow, Double::sum);
            Direction f = facing(l.getBlockState(c));
            BlockPos well = part(c, f, 5, 0, 0), motor = part(c, f, 1, 0, 1);
            if (now % 70 == 0) UraniumReactor.sound(l, well, "minecraft:block.piston.contract", SoundSource.BLOCKS, 0.6f, 0.5f);
            if (now % 70 == 35) UraniumReactor.sound(l, well, "minecraft:block.iron_trapdoor.open", SoundSource.BLOCKS, 0.4f, 0.5f);
            if (now % 25 == 0) UraniumReactor.sound(l, motor, "minecraft:entity.minecart.riding", SoundSource.BLOCKS, 0.15f, 0.5f);
            if (now % 8 == 0) UraniumVfx.play(l, UraniumVfx.EXHAUST, Vec3.atCenterOf(motor).add(0, 0.6, 0), new Vec3(0, 1, 0), 1.2, 0x2E3034);
            if (now % 10 == 0) UraniumVfx.fx(l, "machine/oil_pump_controller", Vec3.atCenterOf(well).add(0, 0.6, 0));
        }
        if (tank >= 1000 && inv.getItem(0).is(Items.BUCKET) && inv.getItem(1).isEmpty()) {
            inv.getItem(0).shrink(1);
            inv.setItem(1, new ItemStack(UraniumArmory.item(CRUDE)));
            tank -= 1000;
        }
        if (tank > 0) tank -= send(l, n, Math.min(tank, LINE));
        if (tank > 0 && now % 10 == 0) tank -= store(l, n, tank); // apres les machines
        if (tank == was) return;
        d.putInt("oil", tank);
        BlockEntity be = l.getBlockEntity(c);
        if (be != null) be.setChanged();
    }

    /** Les sources de petrole reliees a ce qui se trouve sous la gaine, la plus proche d'abord. */
    static List<BlockPos> pool(ServerLevel l, BlockPos well) {
        ArrayDeque<BlockPos> todo = new ArrayDeque<>();
        Set<BlockPos> seen = new HashSet<>();
        for (int y = 1; y <= DEEP; y++) for (int i = -2; i <= 2; i++) for (int k = -2; k <= 2; k++) { BlockPos p = well.offset(i, -y, k); if (crude(l, p) && seen.add(p)) todo.add(p); }
        List<BlockPos> out = new ArrayList<>();
        for (int n = 0; !todo.isEmpty() && n < POOL; n++) {
            BlockPos p = todo.poll();
            if (l.getFluidState(p).isSource()) out.add(p);
            for (Direction s : Direction.values()) { BlockPos q = p.relative(s); if (q.getY() < well.getY() && Math.hypot(q.getX() - well.getX(), q.getZ() - well.getZ()) <= WELL && crude(l, q) && seen.add(q)) todo.add(q); }
        }
        return out;
    }
    private static boolean crude(ServerLevel l, BlockPos p) { return l.isLoaded(p) && l.getBlockState(p).is(net.mcreator.uranium.init.UraniumModBlocks.CRUDE_OIL.get()); }

    /** Prend ces mB au petrole visible, en retirant la source la plus lointaine : les autres restent reliees. « drawn » : ce qui reste du dernier bloc. */
    static boolean draw(ServerLevel l, Net n, CompoundTag d, int mb) {
        int have = d.getIntOr("drawn", 0);
        while (have < mb && !n.pool.isEmpty()) {
            BlockPos p = n.pool.removeLast();
            if (crude(l, p) && l.getFluidState(p).isSource() && l.setBlock(p, Blocks.AIR.defaultBlockState(), 3)) have += 1000;
        }
        d.putInt("drawn", have < mb ? have : have - mb);
        return have >= mb;
    }

    /** Partage le brut entre les machines au bout de la ligne ; rend ce qui est parti. */
    private static int send(ServerLevel l, Net n, int have) {
        int left = have;
        for (int i = 0; i < n.out.size() && left > 0; i++) {
            BlockPos p = n.out.get(i);
            CompoundTag t = data(l, p);
            if (t == null) continue;
            boolean gen = path(l.getBlockState(p)).equals("oil_generator");
            String key = gen ? "pwOil" : "oil";
            int q = Math.min((gen ? GENERATOR_TANK : TANK) - t.getIntOr(key, 0), Mth.ceil((float) left / (n.out.size() - i)));
            if (q <= 0) continue;
            t.putInt(key, t.getIntOr(key, 0) + q);
            l.getBlockEntity(p).setChanged();
            left -= q;
        }
        return have - left;
    }

    /** Le brut va dans les cellules de fluide des reseaux relies ; rend ce qui est entre. */
    static int store(ServerLevel l, Net n, int have) {
        String f = UraniumStorage.fluidId(net.mcreator.uranium.init.UraniumModFluids.CRUDE_OIL.get());
        int left = have;
        for (BlockPos p : n.stores) if (left > 0 && l.isLoaded(p) && takes(l, p, f)) left -= (int) UraniumStorage.Networks.get(l, p).insertFluid(f, left, false);
        return have - left;
    }
    private static boolean takes(ServerLevel l, BlockPos p, String f) {
        if (path(l.getBlockState(p)).equals(UraniumDatacenter.FLUIDS)) return true;
        if (UraniumStorage.role(l.getBlockState(p)) != UraniumStorage.Role.BUS || !(l.getBlockEntity(p) instanceof BlockEntity be)) return false;
        UraniumStorage.Bus b = new UraniumStorage.Bus(be);
        BlockState front = l.getBlockState(p.relative(b.target())); // un bus tourne vers autre chose ne prend rien ici
        return b.mode == UraniumStorage.IMPORT && (path(front).equals("oil_pipeline") || path(front).equals("oil_pump_controller") || front.is(UraniumStructures.PART)) && UraniumStorage.Pipes.allowed(b, f);
    }

    /** Verse du brut dans la raffinerie ou le generateur de cette case ; -1 : ni l'un ni l'autre. */
    static int fill(ServerLevel l, BlockPos p, int have) {
        if (l.getBlockEntity(p) instanceof UraniumStructures.PartEntity e && e.home != null && l.isLoaded(e.home)) p = e.home;
        String id = path(l.getBlockState(p));
        if (!id.equals("oil_generator") && !id.equals("refinery_controller")) return -1;
        Net n = new Net();
        n.out.add(p);
        return send(l, n, have);
    }

    /** Tout ce qui touche la structure fermee. */
    private static void look(ServerLevel l, BlockPos c, UraniumMultiblocks.Kind k, Net n) {
        boolean water = k == UraniumMultiblocks.Kind.WATER;
        Direction f = facing(l.getBlockState(c));
        Set<BlockPos> wet = new HashSet<>(), skin = new HashSet<>();
        n.out.clear();
        n.stores.clear();
        for (int u = -1; u < k.height - 1; u++) for (int i = 0; i < k.depth(); i++) for (int r = -k.width / 2; r <= k.width / 2; r++) {
            BlockPos p = part(c, f, i, r, u);
            if (!ours(l, p, c)) continue;
            for (Direction s : Direction.values()) {
                BlockPos q = p.relative(s);
                if (!l.isLoaded(q) || ours(l, q, c)) continue;
                skin.add(q);
                if (!water) continue;
                if (l.getFluidState(q).is(FluidTags.WATER) && l.getFluidState(q).isSource()) wet.add(q);
                CompoundTag t = data(l, q);
                if (t == null || !t.getBooleanOr("rcFluid", false) && !path(l.getBlockState(q)).startsWith("coolantpipe")) continue;
                source(l, p);
                if (!n.out.contains(q)) n.out.add(q);
            }
        }
        if (water) { n.sources = wet.size(); return; }
        BlockPos well = part(c, f, 5, 0, -1);
        n.field = under(l, well);
        n.pool = n.field == null ? pool(l, well) : new ArrayList<>();
        n.most = Math.max(n.most, n.pool.size());
        follow(l, n, skin);
    }

    /** Ce que le brut atteint depuis ces cases, le long des pipelines. */
    static void follow(ServerLevel l, Net n, Set<BlockPos> skin) {
        ArrayDeque<BlockPos> todo = new ArrayDeque<>(skin);
        Set<BlockPos> seen = new HashSet<>(skin);
        for (int pipes = 0; !todo.isEmpty(); ) {
            BlockPos q = todo.poll();
            String id = path(l.getBlockState(q));
            if (id.equals("oil_pipeline")) {
                if (++pipes > PIPES) break;
                for (Direction s : Direction.values()) { BlockPos a = q.relative(s); if (l.isLoaded(a) && seen.add(a)) todo.add(a); }
                continue;
            }
            if (id.equals(UraniumDatacenter.FLUIDS) || UraniumStorage.role(l.getBlockState(q)) == UraniumStorage.Role.BUS) { n.stores.add(q); continue; }
            BlockPos to = id.equals("oil_generator") || id.equals("refinery_controller") ? q : l.getBlockEntity(q) instanceof UraniumStructures.PartEntity e && e.home != null && e.id.equals("refinery_controller") && l.isLoaded(e.home) ? e.home : null;
            if (to != null && !n.out.contains(to)) n.out.add(to);
        }
    }
    private static boolean ours(ServerLevel l, BlockPos p, BlockPos c) { return p.equals(c) || l.getBlockEntity(p) instanceof UraniumStructures.PartEntity e && c.equals(e.home); }

    /** Une piece de la station se presente aux tuyaux comme une source toujours pleine : ils se dessinent jusqu'a elle et n'y versent rien. */
    private static void source(ServerLevel l, BlockPos p) {
        BlockEntity be = l.getBlockEntity(p);
        if (be == null || be.getPersistentData().getBooleanOr("rcFluid", false)) return;
        be.getPersistentData().putBoolean("rcFluid", true);
        be.getPersistentData().putDouble("rcWater", 500);
        be.setChanged();
        l.sendBlockUpdated(p, be.getBlockState(), be.getBlockState(), 2);
    }

    /** Valeurs pour l'ecran : 0 cuve en milliemes, 5 mB par tick, 6 sources d'eau, 7 etat, 8 tuyaux ou machines servis, 10 seaux restants, 11 seaux au depart. 1 a 4 : communs a toutes les machines. */
    static int info(ServerLevel l, BlockPos c, UraniumMultiblocks.Kind k, UraniumMultiblocks.Machine m, CompoundTag d, int i) {
        Net n = m.net;
        return switch (i) {
            case 0 -> (int) (1000L * d.getIntOr("oil", 0) / TANK);
            case 5 -> n.flow;
            case 6 -> n.sources;
            case 7 -> n.state;
            case 8 -> n.out.size() + n.stores.size();
            case 10 -> n.field == null ? n.pool.size() : left(l, n.field);
            case 11 -> n.field == null ? n.most : n.field.buckets;
            default -> 0;
        };
    }

    // ================================================================== seaux a la main
    /** Un seau sur une machine fermee : vide sur une pompe, plein de brut sur la raffinerie. Vrai si le clic est pris. */
    static boolean bucket(ServerPlayer p, ServerLevel l, BlockPos at, UraniumMultiblocks.Kind k) {
        ItemStack s = p.getMainHandItem();
        CompoundTag d = data(l, at);
        if (d == null) return false;
        int oil = d.getIntOr("oil", 0);
        if (k == UraniumMultiblocks.Kind.REFINERY && s.is(item("crude_oil_bucket"))) {
            if (oil + 1000 > TANK) { p.sendOverlayMessage(Component.literal("The crude oil tank is full")); return true; }
            d.putInt("oil", oil + 1000);
            swap(p, new ItemStack(Items.BUCKET));
            p.sendOverlayMessage(Component.literal("Crude oil: " + (oil + 1000) + " / " + TANK + " mB"));
        } else if (k.pump() && s.is(Items.BUCKET)) {
            if (k == UraniumMultiblocks.Kind.OIL) {
                if (oil < 1000) return false;
                d.putInt("oil", oil - 1000);
            } else if (UraniumMultiblocks.machine(l, at).net.sources == 0) return false;
            swap(p, k == UraniumMultiblocks.Kind.OIL ? new ItemStack(item("crude_oil_bucket")) : new ItemStack(Items.WATER_BUCKET));
        } else return false;
        UraniumReactor.sound(l, p.blockPosition(), k.pump() ? "minecraft:item.bucket.fill" : "minecraft:item.bucket.empty", SoundSource.BLOCKS, 1, 0.8f);
        if (l.getBlockEntity(at) instanceof BlockEntity be) be.setChanged();
        return true;
    }
    private static void swap(ServerPlayer p, ItemStack give) {
        if (p.isCreative()) return;
        p.getMainHandItem().shrink(1);
        if (p.getMainHandItem().isEmpty()) p.setItemInHand(InteractionHand.MAIN_HAND, give);
        else if (!p.getInventory().add(give)) p.drop(give, false);
    }

    // ================================================================== prospecteur
    private static final String[] WINDS = {"south", "south-west", "west", "north-west", "north", "north-east", "east", "south-east"};

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void prospect(PlayerInteractEvent.RightClickItem e) {
        if (e.isCanceled() || !name(e.getItemStack()).equals("seismic_prospector")) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l) || p.getCooldowns().isOnCooldown(e.getItemStack())) return;
        p.getCooldowns().addCooldown(e.getItemStack(), 60);
        UraniumReactor.sound(l, p.blockPosition(), "minecraft:block.note_block.didgeridoo", SoundSource.PLAYERS, 1, 0.5f);
        Deposit best = null;
        for (int i = -4; i <= 4; i++) for (int j = -4; j <= 4; j++) {
            Deposit d = cell(l, p.getBlockX() + i * GRID, p.getBlockZ() + j * GRID);
            if (d != null && left(l, d) > 0 && (best == null || d.far(p.getX(), p.getZ()) < best.far(p.getX(), p.getZ()))) best = d;
        }
        if (best == null) { p.sendSystemMessage(Component.literal("No oil echo within 400 blocks.").withStyle(ChatFormatting.GRAY)); return; }
        double far = best.far(p.getX(), p.getZ());
        String size = "about " + UraniumWires.num(left(l, best)) + " buckets";
        if (far <= WELL - 4) {
            UraniumReactor.mark(l, p, l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(best.x, 0, best.z)));
            p.sendSystemMessage(Component.literal("Oil right below: " + size + ". Put the drill pipe of a pumpjack within " + WELL + " blocks of the orange mark (x " + best.x + ", z " + best.z + ").").withStyle(ChatFormatting.GOLD));
        } else {
            int w = Math.floorMod(Math.round((float) Math.toDegrees(Math.atan2(-(best.x - p.getX()), best.z - p.getZ())) / 45f), 8);
            p.sendSystemMessage(Component.literal("Oil echo: " + (int) far + " blocks to the " + WINDS[w] + " (x " + best.x + ", z " + best.z + "), " + size + ".").withStyle(ChatFormatting.YELLOW));
        }
    }
    private static String name(ItemStack s) { return s.isEmpty() ? "" : net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getItem()).toString().replace("uranium:", ""); }

    // ================================================================== ce qu'on voit d'un gisement dans une zone neuve
    /** Une poche, une cheminee et une mare. Tout reste a moins de 16 blocs du centre, donc dans les troncons voisins. */
    static final class Field extends Feature<NoneFeatureConfiguration> {
        Field() { super(NoneFeatureConfiguration.CODEC); }

        @Override
        public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> c) {
            WorldGenLevel w = c.level();
            int cx = c.origin().getX() >> 4, cz = c.origin().getZ() >> 4;
            Deposit d = cell(w.getSeed(), w.getLevel().dimension().identifier().toString(), Math.floorDiv(cx * 16, GRID), Math.floorDiv(cz * 16, GRID));
            if (d == null || d.x >> 4 != cx || d.z >> 4 != cz) return false;
            RandomSource r = c.random();
            BlockState oil = UraniumBiomes.mod("crude_oil"), sand = UraniumBiomes.mod("oilsand"), air = Blocks.AIR.defaultBlockState();
            int top = w.getHeight(Heightmap.Types.OCEAN_FLOOR_WG, d.x, d.z) - 1, low = w.getMinY() + 14;
            int wide = 4 + d.buckets / 1500, tall = 2 + r.nextInt(2), y = Mth.clamp(14 + r.nextInt(22), low, Math.max(low, top - 14));
            // la poche : du petrole, dans une coque pleine pour qu'elle ne se vide pas dans une grotte
            for (int i = -wide - 1; i <= wide + 1; i++) for (int j = -tall - 1; j <= tall + 1; j++) for (int k = -wide - 1; k <= wide + 1; k++) {
                BlockPos p = new BlockPos(d.x + i, y + j, d.z + k);
                double in = (double) (i * i + k * k) / (wide * wide) + (double) (j * j) / (tall * tall);
                if (in <= 1) put(w, p, oil);
                else if ((double) (i * i + k * k) / ((wide + 1.0) * (wide + 1)) + (double) (j * j) / ((tall + 1.0) * (tall + 1)) <= 1.15) { if (r.nextInt(3) == 0) put(w, p, sand); else seal(w, p); }
            }
            // la mare : seulement sur un sol naturel, sec et a peu pres plat
            int rim = 4, min = Integer.MAX_VALUE, max = Integer.MIN_VALUE;
            for (int i = -rim; i <= rim; i++) for (int k = -rim; k <= rim; k++) {
                if (i * i + k * k > rim * rim + 1) continue;
                int h = w.getHeight(Heightmap.Types.WORLD_SURFACE_WG, d.x + i, d.z + k) - 1;
                if (!ground(w.getBlockState(new BlockPos(d.x + i, h, d.z + k)))) return true;
                min = Math.min(min, h);
                max = Math.max(max, h);
            }
            if (max - min > 3 || min <= y + tall + 4) return true;
            for (int i = -rim; i <= rim; i++) for (int k = -rim; k <= rim; k++) {
                double far = Math.sqrt(i * i + k * k) + r.nextFloat() * 0.6;
                if (far > rim + 0.3) continue;
                boolean pool = far < 2.7;
                if (pool || far < 3.7) for (int h = max + 1; h > min; h--) put(w, new BlockPos(d.x + i, h, d.z + k), air);
                if (!pool && far > 3.7 && r.nextInt(3) > 0) continue;
                put(w, new BlockPos(d.x + i, pool || far < 3.7 ? min : w.getHeight(Heightmap.Types.WORLD_SURFACE_WG, d.x + i, d.z + k) - 1, d.z + k), pool ? oil : sand);
                if (pool) put(w, new BlockPos(d.x + i, min - 1, d.z + k), far < 1.6 ? oil : sand);
                if (pool && far < 1.6) put(w, new BlockPos(d.x + i, min - 2, d.z + k), sand);
            }
            // la cheminee qui les relie
            for (int h = y + tall; h < min; h++) {
                put(w, new BlockPos(d.x, h, d.z), oil);
                if (h < min - 2) for (Direction s : Direction.Plane.HORIZONTAL) seal(w, new BlockPos(d.x, h, d.z).relative(s));
            }
            return true;
        }

        private static void put(WorldGenLevel w, BlockPos p, BlockState s) { BlockState o = w.getBlockState(p); if (!o.is(Blocks.BEDROCK) && !o.hasBlockEntity()) w.setBlock(p, s, 2); }
        private static void seal(WorldGenLevel w, BlockPos p) { BlockState o = w.getBlockState(p); if (!o.is(UraniumBiomes.mod("crude_oil").getBlock()) && (o.isAir() || o.canBeReplaced() || !o.getFluidState().isEmpty())) w.setBlock(p, (p.getY() < 0 ? Blocks.DEEPSLATE : Blocks.STONE).defaultBlockState(), 2); }
        private static boolean ground(BlockState s) {
            UraniumBiomes.Gen.load();
            return s.getFluidState().isEmpty() && (s.is(BlockTags.DIRT) || s.is(BlockTags.SAND) || s.is(BlockTags.BASE_STONE_OVERWORLD) || s.is(BlockTags.TERRACOTTA) || s.is(Blocks.GRASS_BLOCK) || UraniumBiomes.Gen.GROUND.contains(s.getBlock()));
        }
    }
}
