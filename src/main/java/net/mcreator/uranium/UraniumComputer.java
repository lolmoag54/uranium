package net.mcreator.uranium;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.mcreator.uranium.init.UraniumModBlockEntities;
import net.mcreator.uranium.init.UraniumModMenus;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;

import org.jspecify.annotations.Nullable;

import static net.mcreator.uranium.UraniumReactor.is;
import static net.mcreator.uranium.UraniumReactor.live;
import static net.mcreator.uranium.UraniumReactor.path;
import static net.mcreator.uranium.UraniumReactor.sound;

/**
 * PC de gestion (2026-12-27, demande de dolbe). Code personnalise verrouille ; pieces, modeles et recettes : tools/atelier/computer.js.
 *
 *  - Etabli de montage (pc_bench) : on y pose un boitier, puis les pieces une par une. Main vide : retire la derniere piece ; accroupi : reprend le boitier.
 *  - Boitier (pc_case) : garde ses pieces quand on le casse. Prend ses FE dans les cables. Clic droit : marche / arret.
 *  - Ecran (pc_monitor) : relie au boitier avec un cable video. Liste les machines autour du PC et ouvre leur interface a distance.
 *
 * Cinq paliers, dans l'ordre de la chaine du mod. Chaque piece a son role :
 *   processeur = palier de machines pilotables ; ventirad = plafond du processeur ; carte graphique = portee ; memoire = nombre de machines ;
 *   carte mere = emplacements de memoire ; SSD = vitesse de mise a jour ; alimentation = duree de la reserve sans cable.
 * N'importe quel courant suffit : au plus 1 FE par tick, quelles que soient les pieces (demande de dolbe).
 * Pour equilibrer : les tableaux ci-dessous (indice = palier). Le script y lit les chiffres des infobulles : le relancer apres un changement.
 */
@EventBusSubscriber(modid = UraniumReactor.MODID)
public final class UraniumComputer {
    static final String CASE = "pc_case", BENCH = "pc_bench", MONITOR = "pc_monitor", CABLE = "video_cable";
    static final String[] METALS = {"", "thorium", "uranium", "radium", "polonium", "plutonium"};
    /** Ticks que dure 1 FE, selon l'alimentation. La reserve du boitier est de 20 000 FE. */
    static final int[] LASTS = {0, 1, 2, 4, 8, 16};
    /** Portee du scan en blocs, dans les trois directions. */
    static final int[] RANGE = {0, 16, 24, 32, 48, 64};
    /** Machines gerees par barrette. */
    static final int[] STICK = {0, 4, 6, 10, 20, 40};
    /** Emplacements de memoire de la carte mere. */
    static final int[] SLOTS = {0, 2, 2, 3, 4, 4};
    /** Ticks entre deux mises a jour de l'ecran. */
    static final int[] REFRESH = {0, 40, 30, 20, 10, 5};
    /** Longueur du cable video ; distance maximale entre le joueur et l'ecran. */
    static final int LINK = 16, DESK = 8;

    enum Kind {
        BOARD("mainboard", 0), CPU("cpu", 1), COOLER("cooler", 2), RAM("ram", 3), GPU("gpu", 7), SSD("ssd", 8), PSU("psu", 9);
        final String id;
        final int slot;
        Kind(String id, int slot) { this.id = id; this.slot = slot; }
    }
    static final int SIZE = 10;
    /** Ordre de demontage : le dernier pose sort en premier. */
    private static final int[] OUT = {7, 8, 6, 5, 4, 3, 2, 1, 9, 0};

    /** Machines connues, par palier. Les secondes n'ont pas d'interface a ouvrir : on les surveille seulement. */
    static final String[] DRIVEN = {"",
            "shaper thoriumgrinder leachingvat precipitationdryer metallurgicalfurnace coal_generator",
            "crusher centrifuge reactor turbine_controller vault_controller cascade_controller foundry_controller ore_plant_controller refinery_controller accelerator_controller arms_factory_controller water_pump_controller oil_pump_controller hotwaterextractor distillationcolumn steamcracker polymerizationreactor",
            "splitter closedindustrialprocessingunit crystallizer encapsulatingunit xr_fanalyser radiumelectrolyzer oil_generator storage_terminal climate_panel server_rack",
            "irradiationchannel poloniumdissolver depositioncell sublimationfurnace",
            "coolingpool reprocessingplant plutoniumpurifier calcinationfurnace moxfabricator plutoniumfoundry vitrifier energy_core fusion_controller"};
    static final String[] WATCHED = {"", "", "solarpanel windturbine grossebatterie waterpump waste_cask", "storage_controller teleporteur", "", ""};
    static final Map<String, Integer> TIER = new HashMap<>();
    static final Set<String> ONLY_WATCH;
    static {
        for (int t = 1; t < DRIVEN.length; t++) for (String s : (DRIVEN[t] + " " + WATCHED[t]).trim().split(" ")) TIER.put(s, t);
        ONLY_WATCH = Set.of(String.join(" ", WATCHED).trim().split(" +"));
    }
    /** Pour ces blocs, « formed » dit si la structure est complete ; pour les autres, s'ils tournent. */
    private static final Set<String> STRUCTURES = Set.of("turbine_controller", "vault_controller", "cascade_controller", "foundry_controller", "energy_core", "fusion_controller", "ore_plant_controller", "refinery_controller", "accelerator_controller", "arms_factory_controller", "water_pump_controller", "oil_pump_controller", "climate_plant_controller");

    private UraniumComputer() {}

    // ================================================================== pieces
    record Part(Kind kind, int tier) {}

    static String id(ItemStack s) { Identifier i = BuiltInRegistries.ITEM.getKey(s.getItem()); return s.isEmpty() || !UraniumReactor.MODID.equals(i.getNamespace()) ? "" : i.getPath(); }

    static @Nullable Part part(ItemStack s) {
        String p = id(s);
        for (int t = 1; t < METALS.length; t++) if (p.startsWith(METALS[t] + "_")) for (Kind k : Kind.values()) if (p.length() == METALS[t].length() + 1 + k.id.length() && p.endsWith(k.id)) return new Part(k, t);
        return null;
    }

    static int tier(List<ItemStack> in, int slot) { Part p = part(in.get(slot)); return p == null ? 0 : p.tier; }

    static NonNullList<ItemStack> contents(ItemStack tower) {
        NonNullList<ItemStack> l = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        tower.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY).copyInto(l);
        return l;
    }

    static NonNullList<ItemStack> contents(Container c) {
        NonNullList<ItemStack> l = NonNullList.withSize(SIZE, ItemStack.EMPTY);
        for (int i = 0; i < Math.min(SIZE, c.getContainerSize()); i++) l.set(i, c.getItem(i));
        return l;
    }

    /** cpu : palier pilotable, apres refroidissement ; memory : nombre de machines ; problem : ce qui empeche de demarrer, ou null. */
    record Specs(int cpu, int gpu, int memory, int ssd, int lasts, boolean hot, @Nullable String problem) {}

    static Specs specs(List<ItemStack> in) {
        int[] t = new int[SIZE];
        for (int i = 0; i < SIZE; i++) t[i] = tier(in, i);
        int memory = 0;
        for (int i = 0; i < 4; i++) memory += STICK[t[Kind.RAM.slot + i]];
        List<String> miss = new ArrayList<>();
        String[] names = {"motherboard", "processor", "cooler", null, null, null, null, "graphics card", "SSD", "power supply"};
        for (int i = 0; i < SIZE; i++) if (names[i] != null && t[i] == 0) miss.add(names[i]);
        if (memory == 0) miss.add("memory");
        String bad = miss.isEmpty() ? null : "Missing: " + String.join(", ", miss) + ".";
        return new Specs(Math.min(t[1], t[2]), t[7], memory, t[8], LASTS[t[9]], t[2] < t[1], bad);
    }

    // ================================================================== etabli
    /** Met une piece dans le boitier. Renvoie la raison d'un refus, ou null ; back[0] : la piece remplacee. */
    static @Nullable String fit(NonNullList<ItemStack> in, ItemStack s, ItemStack[] back) {
        Part q = part(s);
        if (q == null) return "This is not a PC part.";
        int board = tier(in, 0), slot = q.kind.slot;
        if (board == 0 && q.kind != Kind.BOARD && q.kind != Kind.PSU) return "Put the motherboard in first.";
        if (q.kind == Kind.COOLER && in.get(Kind.CPU.slot).isEmpty()) return "The cooler sits on the processor: put the processor in first.";
        if (q.kind == Kind.BOARD) for (int i = SLOTS[q.tier]; i < 4; i++) if (!in.get(Kind.RAM.slot + i).isEmpty()) return "This motherboard has only " + SLOTS[q.tier] + " memory slots: take some memory out first.";
        if (q.kind == Kind.RAM) { // une place libre, sinon la barrette la plus faible
            int low = slot;
            for (int i = 0; i < SLOTS[board]; i++) if (tier(in, slot + i) < tier(in, low)) low = slot + i;
            if (tier(in, low) >= q.tier) return "All " + SLOTS[board] + " memory slots are taken.";
            slot = low;
        }
        back[0] = in.get(slot);
        in.set(slot, s.copyWithCount(1));
        return null;
    }

    private static void bench(ServerPlayer p, ServerLevel l, BlockPos at, ItemStack held) {
        if (!(l.getBlockEntity(at) instanceof Container c) || c.getContainerSize() < 1) return;
        ItemStack tower = c.getItem(0).copy();
        if (tower.isEmpty()) {
            if (!id(held).equals(CASE)) { say(p, "Put a PC case on the bench first.", ChatFormatting.YELLOW); return; }
            c.setItem(0, held.copyWithCount(1));
            held.consume(1, p);
            sound(l, at, "minecraft:block.netherite_block.place", SoundSource.BLOCKS, 0.7f, 1.3f);
            sync(l, at);
            tell(p, contents(c.getItem(0)));
            return;
        }
        NonNullList<ItemStack> in = contents(tower);
        if (held.isEmpty()) {
            if (p.isShiftKeyDown()) {
                c.setItem(0, ItemStack.EMPTY);
                p.getInventory().placeItemBackInInventory(tower);
                sound(l, at, "minecraft:block.netherite_block.break", SoundSource.BLOCKS, 0.6f, 1.4f);
                sync(l, at);
                return;
            }
            for (int i : OUT) if (!in.get(i).isEmpty()) {
                p.getInventory().placeItemBackInInventory(in.set(i, ItemStack.EMPTY));
                put(l, at, c, tower, in, 0.9f);
                tell(p, in);
                return;
            }
            say(p, "The case is empty. Sneak + right-click to take it back.", ChatFormatting.GRAY);
            return;
        }
        ItemStack[] back = {ItemStack.EMPTY};
        String no = fit(in, held, back);
        if (no != null) { say(p, no, ChatFormatting.YELLOW); return; }
        held.consume(1, p);
        put(l, at, c, tower, in, 1.5f);
        if (!back[0].isEmpty()) p.getInventory().placeItemBackInInventory(back[0]);
        tell(p, in);
    }

    private static void put(ServerLevel l, BlockPos at, Container c, ItemStack tower, NonNullList<ItemStack> in, float pitch) {
        tower.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(in));
        c.setItem(0, tower);
        sound(l, at, "minecraft:block.copper_bulb.turn_on", SoundSource.BLOCKS, 0.9f, pitch);
        sync(l, at);
    }

    private static void tell(ServerPlayer p, NonNullList<ItemStack> in) {
        Specs s = specs(in);
        say(p, s.problem != null ? s.problem : "PC ready: " + s.memory + " machines, " + RANGE[s.gpu] + " blocks." + (s.hot ? " The cooler is too weak for this processor." : "") + " Sneak + right-click to take it.", s.problem != null ? ChatFormatting.GRAY : s.hot ? ChatFormatting.GOLD : ChatFormatting.GREEN);
    }

    private static void say(ServerPlayer p, String s, ChatFormatting c) { p.sendOverlayMessage(Component.literal(s).withStyle(c)); }

    private static void sync(ServerLevel l, BlockPos p) {
        BlockEntity be = l.getBlockEntity(p);
        if (be == null) return;
        be.setChanged();
        l.sendBlockUpdated(p, be.getBlockState(), be.getBlockState(), 2);
    }

    // ================================================================== boitier et ecran poses
    /** La prise du boitier. Ici et pas dans UraniumModBlockEntities : MCreator regenere ce fichier et y effacerait la ligne. */
    @SubscribeEvent
    public static void plugs(RegisterCapabilitiesEvent e) { e.registerBlockEntity(Capabilities.Energy.BLOCK, UraniumModBlockEntities.PC_CASE.get(), (be, side) -> be.getEnergyStorage()); }

    /** Appele par UraniumReactor.tick, une fois par tick et par monde. */
    static void tick(ServerLevel l) {
        for (BlockPos p : live(l, CASE)) {
            if (!(l.getBlockEntity(p) instanceof Container c)) continue;
            UraniumGrid.acceptCables((BlockEntity) c);
            Specs s = specs(contents(c));
            boolean run = s.problem == null && !((BlockEntity) c).getPersistentData().getBooleanOr("pcOff", false) && pay(l, p, s.lasts), was = is(l.getBlockState(p), "formed");
            if (run == was) continue;
            UraniumReactor.set(l, p, "formed", run);
            sound(l, p, run ? "minecraft:block.beacon.activate" : "minecraft:block.beacon.deactivate", SoundSource.BLOCKS, 0.4f, 1.8f);
        }
        if (l.getGameTime() % 5 == 0) for (BlockPos p : live(l, MONITOR)) UraniumReactor.set(l, p, "formed", trouble(l, p) == null);
    }

    /** Vrai s'il reste du courant. En retire 1 FE tous les « lasts » ticks. */
    private static boolean pay(ServerLevel l, BlockPos p, int lasts) {
        EnergyHandler h = UraniumGrid.energy(l, p, null);
        if (h == null || h.getAmountAsLong() <= 0) return false;
        if (l.getGameTime() % lasts != 0) return true;
        try (Transaction tx = Transaction.openRoot()) {
            h.extract(1, tx);
            tx.commit();
            return true;
        }
    }

    /** Le boitier relie a cet ecran, s'il est toujours la. */
    static @Nullable BlockPos tower(Level l, BlockPos monitor) {
        CompoundTag d = UraniumReactor.data(l, monitor);
        if (d == null || !d.contains("pc")) return null;
        BlockPos p = BlockPos.of(d.getLongOr("pc", 0));
        return l.isLoaded(p) && path(l.getBlockState(p)).equals(CASE) ? p : null;
    }

    /** Pourquoi l'ecran reste noir, ou null s'il marche. */
    static @Nullable String trouble(ServerLevel l, BlockPos monitor) {
        BlockPos pc = tower(l, monitor);
        if (pc == null || !(l.getBlockEntity(pc) instanceof Container c)) return "No signal: link this screen to a PC with a video cable.";
        Specs s = specs(contents(c));
        if (s.problem != null) return s.problem;
        if (((BlockEntity) c).getPersistentData().getBooleanOr("pcOff", false)) return "The PC is off: right-click the tower.";
        return is(l.getBlockState(pc), "formed") ? null : "The PC has no power: link its terminal with a wire.";
    }

    /** Un bout du cable, puis l'autre, dans l'ordre qu'on veut. Le cable est depense au branchement, et rendu quand on casse l'ecran. */
    private static void plug(ServerPlayer p, ServerLevel l, BlockPos at, boolean isTower, ItemStack held) {
        CompoundTag t = held.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        String dim = l.dimension().identifier().toString();
        if (!t.contains("pos") || t.getBooleanOr("tower", false) == isTower || !dim.equals(t.getStringOr("dim", ""))) {
            CustomData.update(DataComponents.CUSTOM_DATA, held, d -> { d.putLong("pos", at.asLong()); d.putBoolean("tower", isTower); d.putString("dim", dim); });
            say(p, isTower ? "Now right-click the screen." : "Now right-click the PC.", ChatFormatting.AQUA);
            sound(l, at, "minecraft:item.lead.tied", SoundSource.BLOCKS, 0.8f, 1.4f);
            return;
        }
        BlockPos other = BlockPos.of(t.getLongOr("pos", 0)), pc = isTower ? at : other, monitor = isTower ? other : at;
        held.remove(DataComponents.CUSTOM_DATA);
        if (!l.isLoaded(other) || !path(l.getBlockState(other)).equals(isTower ? MONITOR : CASE)) { say(p, "The other end is gone: start again.", ChatFormatting.YELLOW); return; }
        if (!pc.closerThan(monitor, LINK)) { say(p, "Too far: the cable is " + LINK + " blocks long.", ChatFormatting.YELLOW); return; }
        CompoundTag d = UraniumReactor.data(l, monitor);
        if (d == null) return;
        if (!d.contains("pc")) held.consume(1, p);
        d.putLong("pc", pc.asLong());
        sync(l, monitor);
        sound(l, monitor, "minecraft:item.lead.tied", SoundSource.BLOCKS, 1, 1.8f);
        String no = trouble(l, monitor);
        say(p, no == null ? "Screen linked." : "Screen linked. " + no, ChatFormatting.GREEN);
    }

    @SubscribeEvent
    public static void drops(BlockDropsEvent e) {
        BlockEntity be = e.getBlockEntity();
        if (be == null || !path(e.getState()).equals(MONITOR) || !be.getPersistentData().contains("pc")) return;
        BlockPos p = e.getPos();
        e.getDrops().add(new ItemEntity(e.getLevel(), p.getX() + 0.5, p.getY() + 0.3, p.getZ() + 0.5, new ItemStack(UraniumReactor.item(CABLE))));
    }

    /** Priorite basse : le verrou de l'arbre technologique passe avant. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void use(PlayerInteractEvent.RightClickBlock e) {
        String b = path(e.getLevel().getBlockState(e.getPos()));
        boolean isBench = b.equals(BENCH), isTower = b.equals(CASE);
        if (e.isCanceled() || !isBench && !isTower && !b.equals(MONITOR) || !isBench && e.getEntity().isShiftKeyDown() && !e.getItemStack().isEmpty()) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l)) return;
        BlockPos at = e.getPos().immutable();
        if (isBench) { bench(p, l, at, e.getItemStack()); return; }
        if (id(e.getItemStack()).equals(CABLE)) { plug(p, l, at, isTower, e.getItemStack()); return; }
        if (isTower) {
            if (!(l.getBlockEntity(at) instanceof Container c)) return;
            Specs s = specs(contents(c));
            if (s.problem != null) { say(p, s.problem + " Open it on a PC bench.", ChatFormatting.YELLOW); return; }
            CompoundTag d = ((BlockEntity) c).getPersistentData();
            boolean off = !d.getBooleanOr("pcOff", false);
            d.putBoolean("pcOff", off);
            ((BlockEntity) c).setChanged();
            EnergyHandler h = UraniumGrid.energy(l, at, null);
            sound(l, at, "minecraft:block.stone_button.click_on", SoundSource.BLOCKS, 0.6f, off ? 0.8f : 1.2f);
            say(p, off ? "PC off." : h != null && h.getAmountAsLong() <= 0 ? "PC on, but it has no power: link its terminal with a wire." : "PC on.", off ? ChatFormatting.GRAY : ChatFormatting.GREEN);
            return;
        }
        String no = trouble(l, at);
        if (no != null) { say(p, no, ChatFormatting.YELLOW); return; }
        Session s = new Session(l.dimension(), at, tower(l, at));
        SESSIONS.put(p.getUUID(), s);
        send(p, l, s, true);
    }

    // ================================================================== scan
    /** lock : 0 pilotable, 1 processeur trop faible, 2 plus de memoire. */
    record Row(BlockPos pos, String id, int lock) {}

    static List<Row> scan(ServerLevel l, BlockPos pc, Specs s) {
        int r = RANGE[s.gpu];
        List<Row> out = new ArrayList<>();
        for (int x = pc.getX() - r >> 4; x <= pc.getX() + r >> 4; x++) for (int z = pc.getZ() - r >> 4; z <= pc.getZ() + r >> 4; z++) {
            LevelChunk c = l.getChunkSource().getChunkNow(x, z);
            if (c == null) continue;
            for (BlockEntity be : c.getBlockEntities().values()) {
                String id = path(be.getBlockState());
                add(out, pc, r, be.getBlockPos(), id, s.cpu);
                // le terminal n'a pas d'entite de bloc : on le trouve par le reseau de son controleur
                if (id.equals("storage_controller")) for (BlockPos q : UraniumStorage.Networks.get(l, be.getBlockPos()).members) if (l.isLoaded(q) && path(l.getBlockState(q)).equals("storage_terminal")) add(out, pc, r, q, "storage_terminal", s.cpu);
            }
        }
        out.sort(Comparator.comparingInt(Row::lock).thenComparingDouble(w -> w.pos.distSqr(pc)));
        for (int i = s.memory; i < out.size() && out.get(i).lock == 0; i++) out.set(i, new Row(out.get(i).pos, out.get(i).id, 2)); // les plus proches d'abord
        return out;
    }

    private static void add(List<Row> out, BlockPos pc, int r, BlockPos q, String id, int cpu) {
        Integer t = TIER.get(id);
        if (t == null || Math.abs(q.getX() - pc.getX()) > r || Math.abs(q.getY() - pc.getY()) > r || Math.abs(q.getZ() - pc.getZ()) > r) return;
        Row w = new Row(q.immutable(), id, t > cpu ? 1 : 0);
        if (!out.contains(w)) out.add(w); // deux controleurs peuvent partager un terminal
    }

    static final int IDLE = 0, WORKING = 1, NO_POWER = 2, INCOMPLETE = 3;

    /** Etat d'une machine, lu sans connaitre la machine : sa propriete de progression, « formed » ou « on », et sa reserve de FE. */
    static CompoundTag status(ServerLevel l, Row w) {
        CompoundTag t = new CompoundTag();
        BlockState b = l.getBlockState(w.pos);
        int pct = -1;
        boolean run = is(b, "on") || is(b, "active") || !STRUCTURES.contains(w.id) && is(b, "formed");
        for (Property<?> q : b.getProperties()) if (q instanceof IntegerProperty n) {
            int max = n.getPossibleValues().getLast(), v = b.getValue(n);
            if (max >= 100 && v > 0) { pct = v * 100 / max; run = true; }
        }
        EnergyHandler h = UraniumGrid.energy(l, w.pos, null);
        long cap = h == null ? 0 : h.getCapacityAsLong(), fe = h == null ? 0 : h.getAmountAsLong();
        t.putInt("st", STRUCTURES.contains(w.id) && !is(b, "formed") || !UraniumWorkshops.free(l, w.pos) ? INCOMPLETE : run ? WORKING : cap > 0 && fe == 0 ? NO_POWER : IDLE);
        t.putInt("pct", pct);
        t.putLong("fe", fe);
        t.putLong("cap", cap);
        t.putLong("p", w.pos.asLong());
        t.putString("id", w.id);
        t.putInt("lock", w.lock);
        return t;
    }

    // ================================================================== ecran : qui regarde quoi
    static final int OPEN = 0, FIND = 1, CLOSE = 2;

    static final class Session {
        final ResourceKey<Level> dim;
        final BlockPos desk, pc;
        /** Machine ouverte a distance, ou null quand la liste est affichee. */
        @Nullable BlockPos remote;
        long due;
        Session(ResourceKey<Level> dim, BlockPos desk, BlockPos pc) { this.dim = dim; this.desk = desk; this.pc = pc; }
    }
    static final Map<UUID, Session> SESSIONS = new HashMap<>();

    public record View(boolean open, CompoundTag data) implements CustomPacketPayload {
        public static final Type<View> TYPE = new Type<>(UraniumReactor.id("pc_view"));
        public static final StreamCodec<RegistryFriendlyByteBuf, View> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, View::open, ByteBufCodecs.TRUSTED_COMPOUND_TAG, View::data, View::new);
        @Override public Type<View> type() { return TYPE; }
    }

    public record Order(int op, long pos) implements CustomPacketPayload {
        public static final Type<Order> TYPE = new Type<>(UraniumReactor.id("pc_order"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Order> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Order::op, ByteBufCodecs.VAR_LONG, Order::pos, Order::new);
        @Override public Type<Order> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) {
        var r = e.registrar("pc1");
        r.playToClient(View.TYPE, View.CODEC, (p, ctx) -> ctx.enqueueWork(() -> Client.accept(p)));
        r.playToServer(Order.TYPE, Order.CODEC, (p, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer sp) order(sp, p); }));
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent e) { SESSIONS.clear(); }

    /** Vrai si ce joueur a ouvert cette machine depuis un PC : les interfaces du mod l'acceptent alors de loin. */
    static boolean reaches(Player p, BlockPos pos) { Session s = SESSIONS.get(p.getUUID()); return s != null && pos.equals(s.remote); }

    private static void send(ServerPlayer p, ServerLevel l, Session s, boolean open) {
        CompoundTag t = new CompoundTag();
        if (!(l.getBlockEntity(s.pc) instanceof Container c)) return;
        NonNullList<ItemStack> in = contents(c);
        Specs q = specs(in);
        ListTag rows = new ListTag();
        for (Row w : scan(l, s.pc, q)) rows.add(status(l, w));
        t.put("rows", rows);
        t.putLong("pc", s.pc.asLong());
        t.putInt("range", RANGE[q.gpu]);
        t.putInt("memory", q.memory);
        t.putInt("lasts", q.lasts);
        t.putBoolean("hot", q.hot);
        t.putIntArray("tiers", new int[]{tier(in, 0), tier(in, 1), tier(in, 2), tier(in, 7), tier(in, 8), tier(in, 9)});
        EnergyHandler h = UraniumGrid.energy(l, s.pc, null);
        t.putLong("fe", h == null ? 0 : h.getAmountAsLong());
        t.putLong("cap", h == null ? 0 : h.getCapacityAsLong());
        s.due = l.getGameTime() + REFRESH[q.ssd];
        PacketDistributor.sendToPlayer(p, new View(open, t));
    }

    private static void end(ServerPlayer p) {
        SESSIONS.remove(p.getUUID());
        CompoundTag t = new CompoundTag();
        t.putBoolean("closed", true);
        PacketDistributor.sendToPlayer(p, new View(false, t));
    }

    /** Une interface de machine est-elle ouverte ? Le reacteur, la turbine et la climatisation ont leurs propres ecrans, sans menu. */
    private static boolean busy(ServerPlayer p) { return p.containerMenu != p.inventoryMenu || UraniumReactor.SESSIONS.containsKey(p.getUUID()) || UraniumClimate.SESSIONS.containsKey(p.getUUID()); }

    static void order(ServerPlayer p, Order o) {
        Session s = SESSIONS.get(p.getUUID());
        if (s == null || s.remote != null || !valid(p, s)) return;
        if (o.op == CLOSE) { SESSIONS.remove(p.getUUID()); return; }
        ServerLevel l = p.level();
        BlockPos at = BlockPos.of(o.pos);
        // la liste est refaite ici : le client ne peut pas demander une machine que ce PC ne pilote pas
        Row w = l.getBlockEntity(s.pc) instanceof Container c ? scan(l, s.pc, specs(contents(c))).stream().filter(q -> q.pos.equals(at)).findFirst().orElse(null) : null;
        if (w == null) return;
        if (o.op == FIND) { UraniumReactor.mark(l, p, at); end(p); return; }
        if (o.op != OPEN || w.lock != 0 || ONLY_WATCH.contains(w.id)) return;
        s.remote = at;
        ItemStack hand = p.getMainHandItem();
        p.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY); // un clic a main vide : l'objet tenu ne doit pas servir sur la machine
        try {
            BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(at), Direction.UP, at, false);
            if (!CommonHooks.onRightClickBlock(p, InteractionHand.MAIN_HAND, at, hit).isCanceled()) l.getBlockState(at).useWithoutItem(l, p, hit);
        } finally {
            ItemStack got = p.getMainHandItem();
            p.setItemInHand(InteractionHand.MAIN_HAND, hand);
            if (!got.isEmpty()) p.getInventory().placeItemBackInInventory(got);
        }
        if (p.containerMenu instanceof UraniumModMenus.MenuAccessor) free(p.containerMenu);
        if (!busy(p)) end(p); // structure incomplete ou technologie verrouillee : la raison est a l'ecran du joueur
    }

    /** Les menus ecrits par MCreator verifient la distance par leur champ « access » : sans lui, c'est la session du PC qui la verifie. */
    private static void free(AbstractContainerMenu m) {
        try {
            Field f = m.getClass().getDeclaredField("access");
            f.setAccessible(true);
            f.set(m, ContainerLevelAccess.NULL);
        } catch (ReflectiveOperationException x) {
            UraniumMod.LOGGER.error("PC: {} cannot be opened from a distance", m.getClass().getSimpleName(), x);
        }
    }

    private static boolean valid(ServerPlayer p, Session s) {
        return p.isAlive() && p.level().dimension() == s.dim && s.desk.closerToCenterThan(p.position(), DESK) && s.pc.equals(tower(p.level(), s.desk)) && trouble(p.level(), s.desk) == null;
    }

    @SubscribeEvent
    public static void watch(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        Session s = SESSIONS.get(p.getUUID());
        if (s == null) return;
        ServerLevel l = p.level();
        boolean far = s.remote != null;
        if (!valid(p, s) || far && (!l.isLoaded(s.remote) || !TIER.containsKey(path(l.getBlockState(s.remote))))) {
            end(p);
            if (far && p.containerMenu != p.inventoryMenu) p.closeContainer();
        } else if (far) {
            if (busy(p)) return;
            s.remote = null; // machine refermee : retour a la liste
            send(p, l, s, true);
        } else if (p.containerMenu != p.inventoryMenu) SESSIONS.remove(p.getUUID());
        else if (l.getGameTime() >= s.due) send(p, l, s, false);
    }

    @SubscribeEvent
    public static void left(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) { SESSIONS.remove(e.getEntity().getUUID()); }

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumReactor.MODID, value = Dist.CLIENT)
    public static final class Client {
        static final int[] HUE = {0xFF6B7480, 0xFF4DA3FF, 0xFF7BE83A, 0xFF47E5C0, 0xFFB58CFF, 0xFFFF6A4D};

        static void accept(View v) {
            Minecraft mc = Minecraft.getInstance();
            boolean mine = mc.screen instanceof Desk;
            if (v.data.getBooleanOr("closed", false)) { if (mine) mc.setScreen(null); }
            else if (mine) ((Desk) mc.screen).feed(v.data);
            else if (v.open) mc.setScreen(new Desk(v.data));
        }

        static void order(int op, long pos) { ClientPacketDistributor.sendToServer(new Order(op, pos)); }

        /** Bureau du PC : plan de la maison a gauche, machines a droite. Cadre et boutons : ceux de la salle de controle du reacteur. */
        static final class Desk extends Screen {
            static final int W = 331, H = 240, CELLS = 50, SHOWN = 9, STEP = 21;
            static final String[] FILTERS = {"ALL", "RUNNING", "STOPPED", "LOCKED"};
            final UraniumReactorClient.Board b = new UraniumReactorClient.Board();
            CompoundTag v;
            List<CompoundTag> rows = List.of();
            int filter, scroll, ticks, zoom = 16;
            boolean[][] walls = new boolean[CELLS][CELLS];

            Desk(CompoundTag v) { super(Component.literal("Workstation")); feed(v); survey(); }

            void feed(CompoundTag t) {
                v = t;
                rows = new ArrayList<>();
                for (var x : t.getListOrEmpty("rows")) if (x instanceof CompoundTag c) rows.add(c);
            }

            /** Plan des murs a hauteur du PC, lu dans le monde du client. Il cadre les machines trouvees, pas toute la portee : une maison de 20 blocs reste lisible a 64. */
            void survey() {
                Level l = Minecraft.getInstance().level;
                BlockPos pc = BlockPos.of(v.getLongOr("pc", 0));
                int far = 8;
                for (CompoundTag w : rows) { BlockPos q = BlockPos.of(w.getLongOr("p", 0)); far = Math.max(far, Math.max(Math.abs(q.getX() - pc.getX()), Math.abs(q.getZ() - pc.getZ())) + 3); }
                int r = zoom = Math.min(far, v.getIntOr("range", 16));
                walls = new boolean[CELLS][CELLS];
                if (l != null) for (BlockPos q : BlockPos.betweenClosed(pc.offset(-r, 1, -r), pc.offset(r, 1, r)))
                    if (l.isLoaded(q) && !l.getBlockState(q).getCollisionShape(l, q).isEmpty()) {
                        int x = q.getX() - pc.getX(), z = q.getZ() - pc.getZ();
                        for (int i = cell(x, r); i <= last(x, r); i++) for (int j = cell(z, r); j <= last(z, r); j++) walls[i][j] = true;
                    }
            }

            /** Derniere case du plan couverte par ce bloc : de pres, un bloc en prend plusieurs. */
            static int last(int d, int r) { return d == r ? CELLS - 1 : Math.max(cell(d, r), cell(d + 1, r) - 1); }

            static int cell(int d, int r) { return Math.clamp((d + r) * CELLS / (2 * r + 1), 0, CELLS - 1); }

            static boolean fits(CompoundTag w, int f) {
                boolean run = w.getIntOr("st", 0) == WORKING, locked = w.getIntOr("lock", 0) != 0;
                return f == 0 || f == 3 && locked || !locked && (f == 1 && run || f == 2 && !run);
            }

            @Override public boolean isPauseScreen() { return false; }
            @Override public void tick() { if (++ticks % 40 == 0) survey(); }
            @Override public void onClose() { order(CLOSE, 0); super.onClose(); }

            @Override
            public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float a) {
                super.extractRenderState(g, mx, my, a);
                b.frameTime();
                Font f = b.font;
                int x = (width - W) / 2, y = (height - H) / 2, driven = (int) rows.stream().filter(w -> w.getIntOr("lock", 0) == 0).count();
                b.shell(g, x, y, W, H, "WORKSTATION", UraniumReactorClient.GOOD);
                list(g, f, x + 113, y + 20, mx, my);
                map(g, x + 6, y + 20, mx, my);
                specs(g, f, x + 6, y + 127, driven);
                b.tips(g, mx, my);
            }

            void map(GuiGraphicsExtractor g, int x, int y, int mx, int my) {
                UraniumReactorClient.frame(g, x, y, 104, 104, UraniumReactorClient.DEEP);
                BlockPos pc = BlockPos.of(v.getLongOr("pc", 0));
                int r = zoom, ox = x + 2, oy = y + 2;
                for (int i = 0; i < CELLS; i++) for (int j = 0, from = -1; j <= CELLS; j++) { // un seul rectangle par mur continu
                    boolean on = j < CELLS && walls[i][j];
                    if (on && from < 0) from = j;
                    if (!on && from >= 0) { g.fill(ox + i * 2, oy + from * 2, ox + i * 2 + 2, oy + j * 2, 0xFF2C3946); from = -1; }
                }
                double wave = b.time * 0.5 % 1 * 50;
                int s = (int) wave, c = UraniumReactorClient.alpha(0x5FE0E0, 0.45 * (1 - wave / 50));
                g.fill(ox + 50 - s, oy + 50 - s, ox + 50 + s, oy + 51 - s, c);
                g.fill(ox + 50 - s, oy + 49 + s, ox + 50 + s, oy + 50 + s, c);
                g.fill(ox + 50 - s, oy + 50 - s, ox + 51 - s, oy + 50 + s, c);
                g.fill(ox + 49 + s, oy + 50 - s, ox + 50 + s, oy + 50 + s, c);
                g.fill(ox + 49, oy + 49, ox + 52, oy + 52, 0xFFFFFFFF);
                for (CompoundTag w : rows) {
                    BlockPos q = BlockPos.of(w.getLongOr("p", 0));
                    int px = ox + cell(q.getX() - pc.getX(), r) * 2, py = oy + cell(q.getZ() - pc.getZ(), r) * 2;
                    g.fill(px - 1, py - 1, px + 3, py + 3, 0xFF000000);
                    g.fill(px, py, px + 2, py + 2, color(w));
                    b.zones.add(new UraniumReactorClient.Zone(px - 1, py - 1, 4, 4, null, name(w) + "\n" + state(w)));
                }
            }

            void specs(GuiGraphicsExtractor g, Font f, int x, int y, int driven) {
                UraniumReactorClient.panel(g, x, y, 104, 107);
                int[] t = v.getIntArray("tiers").orElse(new int[6]);
                int memory = v.getIntOr("memory", 0);
                long minutes = v.getLongOr("fe", 0) * v.getIntOr("lasts", 1) / 1200;
                boolean hot = v.getBooleanOr("hot", false), full = rows.stream().anyMatch(w -> w.getIntOr("lock", 0) == 2);
                String[] k = {"CPU", "GPU", "RAM", "SSD", "PSU"}, s = {hot ? "too hot!" : "tier " + t[1] + " / 5", v.getIntOr("range", 0) + " blocks", driven + " / " + memory, String.format(Locale.ROOT, "%.2f s", REFRESH[t[4]] / 20.0), minutes < 60 ? minutes + " min" : String.format(Locale.ROOT, "%d h %02d", minutes / 60, minutes % 60)};
                int[] col = {HUE[t[1]], HUE[t[3]], full ? UraniumReactorClient.WARN : UraniumReactorClient.INK, HUE[t[4]], HUE[t[5]]};
                String[] tip = {hot ? "This cooler is too weak: the processor only runs\nmachines of the cooler's tier." : "Highest tier of machines this PC can run.", "Scan range around the PC, in every direction.", full ? "Not enough memory for every machine:\nthe closest ones come first." : "Machines managed / memory.", "Time between two updates of this screen.", "How long the reserve lasts without a wire."};
                for (int i = 0; i < 5; i++) {
                    int yy = y + 6 + i * 15;
                    UraniumReactorClient.small(g, f, k[i], x + 6, yy + 1, UraniumReactorClient.DIM, 0.75f);
                    UraniumReactorClient.small(g, f, s[i], x + 28, yy, i == 0 && hot ? UraniumReactorClient.BAD : col[i], 0.9f);
                    b.zones.add(new UraniumReactorClient.Zone(x + 4, yy - 2, 96, 13, null, tip[i]));
                }
                long cap = Math.max(1, v.getLongOr("cap", 1)), fe = v.getLongOr("fe", 0);
                UraniumReactorClient.small(g, f, "FE", x + 6, y + 85, UraniumReactorClient.DIM, 0.75f);
                g.fill(x + 6, y + 94, x + 98, y + 101, 0xFF0B0D10);
                g.fill(x + 7, y + 95, x + 7 + (int) (90 * fe / cap), y + 100, 0xFFFFE27A);
                b.zones.add(new UraniumReactorClient.Zone(x + 4, y + 84, 96, 18, null, UraniumReactorClient.fe(fe) + " / " + UraniumReactorClient.fe(cap) + " FE"));
            }

            void list(GuiGraphicsExtractor g, Font f, int x, int y, int mx, int my) {
                UraniumReactorClient.panel(g, x, y, 212, 214);
                for (int i = 0; i < FILTERS.length; i++) {
                    int k = i, n = (int) rows.stream().filter(w -> fits(w, k)).count();
                    b.button(g, mx, my, x + 4 + i * 51, y + 4, 50, 13, "", filter == i, 0xFF5FE0E0, null, () -> { filter = k; scroll = 0; });
                    String s = FILTERS[i] + " " + n;
                    UraniumReactorClient.small(g, f, s, x + 29 + i * 51 - f.width(s) * 0.36f, y + 8, filter == i ? 0xFFFFFFFF : UraniumReactorClient.INK, 0.72f);
                }
                List<CompoundTag> l = rows.stream().filter(w -> fits(w, filter)).toList();
                scroll = Math.clamp(scroll, 0, Math.max(0, l.size() - SHOWN));
                if (l.isEmpty()) g.centeredText(f, rows.isEmpty() ? "No machine in range." : "Nothing here.", x + 106, y + 100, UraniumReactorClient.DIM);
                for (int i = 0; i < Math.min(SHOWN, l.size()); i++) {
                    CompoundTag w = l.get(scroll + i);
                    int yy = y + 21 + i * STEP, lock = w.getIntOr("lock", 0), pct = w.getIntOr("pct", -1);
                    long p = w.getLongOr("p", 0);
                    boolean over = mx >= x + 4 && mx < x + 204 && my >= yy && my < yy + STEP - 1, only = ONLY_WATCH.contains(w.getStringOr("id", ""));
                    g.fill(x + 4, yy, x + 204, yy + STEP - 1, over ? 0xFF2A323B : 0xFF20262D);
                    g.fill(x + 4, yy, x + 6, yy + STEP - 1, color(w));
                    g.item(new ItemStack(UraniumReactor.item(w.getStringOr("id", ""))), x + 8, yy + 2);
                    String n = f.plainSubstrByWidth(name(w), 126);
                    UraniumReactorClient.small(g, f, n, x + 28, yy + 3, lock == 0 ? UraniumReactorClient.INK : UraniumReactorClient.DIM, 0.85f);
                    UraniumReactorClient.small(g, f, state(w), x + 28, yy + 12, color(w), 0.7f);
                    if (pct >= 0) { g.fill(x + 100, yy + 13, x + 136, yy + 16, 0xFF0B0D10); g.fill(x + 100, yy + 13, x + 100 + 36 * pct / 100, yy + 16, color(w)); }
                    int d = (int) Math.sqrt(BlockPos.of(p).distSqr(BlockPos.of(v.getLongOr("pc", 0))));
                    b.button(g, mx, my, x + 141, yy + 3, 30, 14, "FIND", false, UraniumReactorClient.WARN, d + " blocks from the PC.\nOutlines it in the world.", () -> order(FIND, p));
                    b.button(g, mx, my, x + 172, yy + 3, 31, 14, "OPEN", false, UraniumReactorClient.GOOD, lock == 1 ? "Needs a " + METALS[TIER.getOrDefault(w.getStringOr("id", ""), 1)] + " processor and cooler." : lock == 2 ? "Not enough memory: add a stick." : only ? "This one has no interface." : null, lock != 0 || only ? null : () -> order(OPEN, p));
                }
                if (l.size() > SHOWN) {
                    int h = SHOWN * STEP, k = h * SHOWN / l.size(), o = (h - k) * scroll / (l.size() - SHOWN);
                    g.fill(x + 206, y + 21, x + 208, y + 21 + h, 0xFF0B0D10);
                    g.fill(x + 206, y + 21 + o, x + 208, y + 21 + o + k, UraniumReactorClient.DIM);
                }
            }

            static String name(CompoundTag w) { return new ItemStack(UraniumReactor.item(w.getStringOr("id", ""))).getHoverName().getString(); }

            static int color(CompoundTag w) {
                if (w.getIntOr("lock", 0) != 0) return 0xFF6B7480;
                return switch (w.getIntOr("st", 0)) { case WORKING -> UraniumReactorClient.GOOD; case NO_POWER -> UraniumReactorClient.BAD; case INCOMPLETE -> UraniumReactorClient.WARN; default -> UraniumReactorClient.COLD; };
            }

            static String state(CompoundTag w) {
                int lock = w.getIntOr("lock", 0), pct = w.getIntOr("pct", -1);
                long cap = w.getLongOr("cap", 0);
                if (lock != 0) return lock == 1 ? "Processor too weak" : "Out of memory";
                String s = switch (w.getIntOr("st", 0)) { case WORKING -> pct >= 0 ? "Working " + pct + "%" : "Running"; case NO_POWER -> "No power"; case INCOMPLETE -> "Incomplete"; default -> "Idle"; };
                return cap <= 0 || pct >= 0 ? s : s + ", " + UraniumPower.amount(w.getLongOr("fe", 0)) + " FE";
            }

            @Override public boolean mouseClicked(MouseButtonEvent e, boolean dbl) { return b.click(e) || super.mouseClicked(e, dbl); }
            @Override public boolean mouseScrolled(double mx, double my, double sx, double sy) { scroll -= (int) Math.signum(sy); return true; }

            @Override public boolean keyPressed(KeyEvent e) {
                if (minecraft.options.keyInventory.matches(e)) { onClose(); return true; }
                return super.keyPressed(e);
            }
        }

        // ------------------------------------------------------------------ pieces visibles dans le boitier
        /** Centre et echelle de chaque piece dans le boitier, en seiziemes de bloc, avant au nord. Lus aussi par computer.js, qui verifie que rien ne se touche. */
        static final float[][] PLACE = {
                {9.5f, 10f, 12.4f, 0.5625f}, {9.56f, 11.97f, 11.845f, 0.15f}, {9.56f, 11.97f, 9.88f, 0.24f},
                {7.53f, 11.8f, 11.1f, 0.26f}, {6.91f, 11.8f, 11.1f, 0.26f}, {6.29f, 11.8f, 11.1f, 0.26f}, {5.67f, 11.8f, 11.1f, 0.26f},
                {9f, 7.6f, 7f, 0.62f}, {4.7f, 3.4f, 8.6f, 0.3f}, {11.2f, 3.12f, 9.4f, 0.36f}};

        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerBlockEntityRenderer(UraniumModBlockEntities.PC_CASE.get(), Inside::new);
            e.registerBlockEntityRenderer(UraniumModBlockEntities.PC_BENCH.get(), Inside::new);
            e.registerBlockEntityRenderer(UraniumModBlockEntities.PC_MONITOR.get(), c -> new Cord());
        }

        static final class State extends BlockEntityRenderState {
            float yaw;
            boolean bench;
            final ItemStackRenderState tower = new ItemStackRenderState();
            List<ItemStackRenderState> parts = List.of();
        }

        static final class Inside implements BlockEntityRenderer<BlockEntity, State> {
            private final ItemModelResolver models;
            Inside(BlockEntityRendererProvider.Context c) { models = c.itemModelResolver(); }
            @Override public State createRenderState() { return new State(); }

            @Override
            public void extractRenderState(BlockEntity be, State s, float part, Vec3 cam, ModelFeatureRenderer.@Nullable CrumblingOverlay crack) {
                BlockEntityRenderState.extractBase(be, s, crack);
                s.parts = new ArrayList<>();
                s.tower.clear();
                Level l = be.getLevel();
                if (l == null || !(be instanceof Container c)) return;
                s.bench = path(be.getBlockState()).equals(BENCH);
                s.yaw = 180 - UraniumReactor.facing(be.getBlockState()).toYRot();
                if (s.bench) {
                    s.lightCoords = LevelRenderer.getLightCoords(l, be.getBlockPos().above());
                    if (c.getItem(0).isEmpty()) return;
                    models.updateForTopItem(s.tower, c.getItem(0), ItemDisplayContext.NONE, l, null, 0);
                }
                for (ItemStack i : s.bench ? contents(c.getItem(0)) : contents(c)) {
                    ItemStackRenderState r = new ItemStackRenderState();
                    if (!i.isEmpty()) models.updateForTopItem(r, i, ItemDisplayContext.NONE, l, null, 0);
                    s.parts.add(r);
                }
            }

            @Override
            public void submit(State s, PoseStack ps, SubmitNodeCollector out, CameraRenderState cam) {
                if (s.parts.isEmpty()) return;
                ps.pushPose();
                ps.translate(0.5, s.bench ? 1.5 + 0.2 / 16 : 0.5, 0.5);
                ps.mulPose(Axis.YP.rotationDegrees(s.yaw));
                for (int i = 0; i < s.parts.size(); i++) {
                    if (s.parts.get(i).isEmpty()) continue;
                    float[] q = PLACE[i];
                    ps.pushPose();
                    ps.translate(q[0] / 16 - 0.5, q[1] / 16 - 0.5, q[2] / 16 - 0.5);
                    ps.scale(q[3], q[3], q[3]);
                    s.parts.get(i).submit(ps, out, s.lightCoords, OverlayTexture.NO_OVERLAY, 0);
                    ps.popPose();
                }
                if (s.bench) s.tower.submit(ps, out, s.lightCoords, OverlayTexture.NO_OVERLAY, 0); // apres les pieces : sa vitre est transparente
                ps.popPose();
            }

            @Override public AABB getRenderBoundingBox(BlockEntity be) { return new AABB(be.getBlockPos()).expandTowards(0, 1, 0); }
        }

        // ------------------------------------------------------------------ cable entre l'ecran et le boitier
        static final class CordState extends BlockEntityRenderState { Vec3 @Nullable [] line; }

        static final class Cord implements BlockEntityRenderer<BlockEntity, CordState> {
            private static final Identifier BLACK = Identifier.withDefaultNamespace("textures/block/black_concrete.png");
            private static final int N = 16;
            @Override public CordState createRenderState() { return new CordState(); }

            private static Vec3 back(Level l, BlockPos p, double y, double d) { return Vec3.atBottomCenterOf(p).add(Vec3.atLowerCornerOf(UraniumReactor.facing(l.getBlockState(p)).getUnitVec3i()).scale(-d)).add(0, y, 0); }

            @Override
            public void extractRenderState(BlockEntity be, CordState s, float part, Vec3 cam, ModelFeatureRenderer.@Nullable CrumblingOverlay crack) {
                BlockEntityRenderState.extractBase(be, s, crack);
                s.line = null;
                Level l = be.getLevel();
                BlockPos m = be.getBlockPos(), pc = l == null ? null : tower(l, m);
                if (pc == null) return;
                Vec3 o = Vec3.atLowerCornerOf(m), a = back(l, m, 0.55, 0.1).subtract(o), z = back(l, pc, 0.75, 0.36).subtract(o);
                double sag = Math.min(1.2, 0.35 + 0.12 * a.distanceTo(z));
                s.line = new Vec3[N + 1];
                for (int i = 0; i <= N; i++) {
                    double k = i / (double) N;
                    Vec3 q = a.lerp(z, k);
                    s.line[i] = new Vec3(q.x, Math.max(q.y - 4 * sag * k * (1 - k), (pc.getY() - m.getY()) * k + 0.03), q.z); // il traine au sol, il ne passe pas dessous
                }
            }

            @Override
            public void submit(CordState s, PoseStack ps, SubmitNodeCollector out, CameraRenderState cam) {
                Vec3[] w = s.line;
                if (w == null) return;
                int light = s.lightCoords;
                out.submitCustomGeometry(ps, RenderTypes.entityCutout(BLACK), (pose, vc) -> {
                    for (int i = 0; i < N; i++) {
                        Vec3 d = w[i + 1].subtract(w[i]).normalize(), u = Math.abs(d.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0), r = d.cross(u).normalize().scale(0.022), t = r.cross(d).normalize().scale(0.022);
                        Vec3[] c = {r.add(t), r.subtract(t), r.scale(-1).subtract(t), t.subtract(r)};
                        for (int k = 0; k < 4; k++) {
                            Vec3 p = c[k], q = c[(k + 1) % 4], n = p.add(q).normalize();
                            Vec3[] v = {w[i].add(p), w[i].add(q), w[i + 1].add(q), w[i + 1].add(p)};
                            for (int j = 0; j < 4; j++) vc.addVertex(pose, (float) v[j].x, (float) v[j].y, (float) v[j].z).setColor(0xFFFFFFFF).setUv(j < 2 ? 0 : 1, j % 3 == 0 ? 0 : 0.2f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, (float) n.x, (float) n.y, (float) n.z);
                        }
                    }
                });
            }

            @Override public AABB getRenderBoundingBox(BlockEntity be) { return new AABB(be.getBlockPos()).inflate(LINK); }
        }
    }
}
