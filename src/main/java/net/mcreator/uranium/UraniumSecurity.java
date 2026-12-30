package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.mcreator.uranium.UraniumStorage.Network;
import net.mcreator.uranium.UraniumStorage.Networks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.redstone.Orientation;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.jspecify.annotations.Nullable;
import static net.mcreator.uranium.UraniumReactor.path;
import static net.mcreator.uranium.UraniumReactor.sound;

/**
 * Securite (2026-12-30), inspiree de SecurityCraft sans en reprendre ni code ni image : porte a badge, lecteur, digicode, laser, sirene, camera, blocs blindes.
 * Les blocs sont des elements MCreator verrouilles (tools/atelier/securite.js) ; leurs classes heritent de celles d'ici.
 *
 * Aucun n'a d'entite de bloc. Proprietaire, badges acceptes et code sont ranges avec le monde, a la position du bloc (Locks) : le code d'un digicode ne part jamais chez les clients.
 */
@EventBusSubscriber(modid = "uranium")
public final class UraniumSecurity {
    private UraniumSecurity() {}

    static final String DOOR = "badge_door", READER = "badge_reader", KEYPAD = "keypad", LASER = "laser_emitter", SIREN = "security_siren", FACE = "face_reader", CAMERA = "security_camera", VAULT = "armored_door";
    static final Set<String> OWNED = Set.of(DOOR, READER, KEYPAD, FACE, LASER, SIREN, CAMERA, VAULT, "armored_wall", "armored_glass");
    static final int OPEN_TIME = 60, SPAN = 8, SIGHT = 64, SIREN_REACH = 24, REACH = 4, SIREN_TIME = 200, TRIES = 3, LOCKOUT = 600;

    // ================================================================== registre : proprietaire « o », son nom « n », badges « b », code « c », bloc « t »
    static final class Locks extends SavedData {
        static final SavedDataType<Locks> TYPE = new SavedDataType<>(UraniumReactor.id("security"), l -> new Locks(new CompoundTag()), l -> CompoundTag.CODEC.xmap(t -> new Locks(t.copy()), b -> b.raw.copy()));
        final CompoundTag raw;
        Locks(CompoundTag raw) { this.raw = raw; }
    }

    private static Locks locks(ServerLevel l) { return l.getDataStorage().computeIfAbsent(Locks.TYPE); }

    /** Une porte n'a qu'une fiche, celle de sa moitie basse. */
    static BlockPos base(BlockState s, BlockPos p) { return s.getBlock() instanceof DoorBlock && s.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? p.below() : p; }

    static CompoundTag card(ServerLevel l, BlockPos p) { return locks(l).raw.getCompoundOrEmpty(Long.toString(p.asLong())); }
    private static void save(ServerLevel l, BlockPos p, CompoundTag t) { locks(l).raw.put(Long.toString(p.asLong()), t); locks(l).setDirty(); }

    static void claim(ServerLevel l, BlockPos p, String block, UUID id, String name) {
        CompoundTag t = new CompoundTag();
        t.putString("t", block);
        t.putString("o", id.toString());
        t.putString("n", name);
        save(l, p, t);
    }

    /** Vrai pour le proprietaire, un operateur, ou tout le monde si personne ne l'a pose (commande, distributeur). */
    static boolean owns(ServerLevel l, BlockPos p, Player who) {
        String o = card(l, p).getStringOr("o", "");
        return o.isEmpty() || o.equals(who.getUUID().toString()) || who.permissions().hasPermission(net.minecraft.server.permissions.Permissions.COMMANDS_GAMEMASTER);
    }

    /** Cette identite est-elle acceptee ici ? Le proprietaire, sa liste, et les membres d'un datacenter verrouille qui touche le bloc. */
    static boolean knows(ServerLevel l, BlockPos p, String id) {
        CompoundTag t = card(l, p);
        if (id.isEmpty()) return false;
        if (t.getStringOr("o", "").isEmpty() || t.getStringOr("o", "").equals(id)) return true;
        for (Tag b : t.getListOrEmpty("b")) if (b.asString().orElse("").equals(id)) return true;
        for (Direction d : Direction.values()) {
            BlockPos q = p.relative(d);
            if (!l.isLoaded(q) || UraniumStorage.role(l.getBlockState(q)) == null) continue;
            Network n = Networks.get(l, q);
            CompoundTag c = UraniumDatacenter.conf(n), u = UraniumDatacenter.user(c, id);
            if (c.getBooleanOr("locked", false) && u != null && u.getIntOr("lv", 0) >= UraniumDatacenter.READ) return true;
        }
        return false;
    }

    private static void say(ServerPlayer p, String s, ChatFormatting col) { p.sendOverlayMessage(Component.literal(s).withStyle(col)); }
    private static void beep(ServerLevel l, BlockPos p, boolean ok) { sound(l, p, "minecraft:block.note_block.bit", SoundSource.BLOCKS, 0.6f, ok ? 1.6f : 0.5f); }

    // ================================================================== blocs
    static BlockBehaviour.Properties hard(BlockBehaviour.Properties p, float strength) { return p.strength(strength, 1200).requiresCorrectToolForDrops().pushReaction(PushReaction.BLOCK); }

    /** Appareil pose contre une face ; « lit » : il travaille, et donne un signal s'il en est une source. */
    public static class Panel extends Block {
        public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
        public static final BooleanProperty LIT = BlockStateProperties.LIT;
        private final Map<Direction, VoxelShape> shapes;
        private final boolean signal;

        /** Boite de l'appareil tourne vers le nord, en seiziemes. */
        protected Panel(BlockBehaviour.Properties p, boolean signal, double x, double y, double z, double x2, double y2, double z2) {
            super(hard(p, 3.5f).noOcclusion().isRedstoneConductor((s, l, q) -> false).lightLevel(s -> s.getValue(LIT) ? 5 : 0));
            this.signal = signal;
            shapes = Shapes.rotateHorizontal(Block.box(x, y, z, x2, y2, z2));
            registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(LIT, false));
        }

        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING, LIT); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shapes.get(s.getValue(FACING)); }
        @Override public BlockState getStateForPlacement(BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getClickedFace().getAxis().isHorizontal() ? c.getClickedFace() : c.getHorizontalDirection().getOpposite()); }
        @Override protected BlockState rotate(BlockState s, Rotation r) { return s.setValue(FACING, r.rotate(s.getValue(FACING))); }
        @Override protected BlockState mirror(BlockState s, Mirror m) { return s.rotate(m.getRotation(s.getValue(FACING))); }
        @Override protected boolean isSignalSource(BlockState s) { return signal; }
        @Override protected int getSignal(BlockState s, BlockGetter l, BlockPos p, Direction d) { return signal && s.getValue(LIT) ? 15 : 0; }
        @Override protected int getDirectSignal(BlockState s, BlockGetter l, BlockPos p, Direction d) { return s.getValue(FACING) == d ? getSignal(s, l, p, d) : 0; }
        @Override protected void affectNeighborsAfterRemoval(BlockState s, ServerLevel l, BlockPos p, boolean moved) { if (signal && s.getValue(LIT)) wake(l, p, s); }

        @Override
        protected void onPlace(BlockState s, Level l, BlockPos p, BlockState old, boolean moved) {
            if (!old.is(this) && (path(s).equals(LASER) || path(s).equals(FACE))) l.scheduleTick(p, this, 4);
            if (!old.is(this) && path(s).equals(SIREN)) l.scheduleTick(p, this, 2);
        }

        @Override
        protected void neighborChanged(BlockState s, Level l, BlockPos p, Block b, @Nullable Orientation o, boolean moved) {
            if (l instanceof ServerLevel w && path(s).equals(SIREN) && !s.getValue(LIT) && l.hasNeighborSignal(p)) { lit(w, p, true); w.scheduleTick(p, this, 1); }
        }

        @Override
        protected void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
            switch (path(s)) {
                case LASER -> { scan(l, p, s); l.scheduleTick(p, this, 4); }
                case FACE -> { look(l, p, s); l.scheduleTick(p, this, 4); }
                case SIREN -> {
                    boolean on = l.hasNeighborSignal(p) || UNTIL.getOrDefault(spot(l, p), 0L) > l.getGameTime();
                    if (on != s.getValue(LIT)) lit(l, p, on);
                    if (!on) return;
                    sound(l, p, "reactor_alarm", SoundSource.BLOCKS, 1.6f, 1.15f);
                    l.scheduleTick(p, this, 40);
                }
                default -> lit(l, p, false);
            }
        }
    }

    /** Porte battante du mod, sourde a la redstone : un levier pose a cote l'ouvrirait a n'importe qui. La porte a badge lit un badge, la porte blindee ecoute les lecteurs et digicodes de son proprietaire (serve). */
    public static class Door extends DoorBlock {
        protected Door(BlockBehaviour.Properties p, float strength) { super(BlockSetType.IRON, hard(p, strength).noOcclusion()); }

        /** On ne la fait pas tomber en creusant sous elle. */
        @Override protected boolean canSurvive(BlockState s, LevelReader l, BlockPos p) { return s.getValue(HALF) == DoubleBlockHalf.LOWER || super.canSurvive(s, l, p); }
        @Override protected void neighborChanged(BlockState s, Level l, BlockPos p, Block b, @Nullable Orientation o, boolean moved) { }
        @Override public @Nullable BlockState getStateForPlacement(BlockPlaceContext c) { BlockState s = super.getStateForPlacement(c); return s == null ? null : s.setValue(OPEN, false).setValue(POWERED, false); }

        /** Fermeture automatique : elle attend que le passage soit libre. */
        @Override
        protected void tick(BlockState s, ServerLevel l, BlockPos p, RandomSource r) {
            if (!s.getValue(OPEN)) return;
            if (l.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new AABB(p).expandTowards(0, 1, 0)).isEmpty()) setOpen(null, l, s, p, false);
            else l.scheduleTick(p, this, 10);
        }
    }

    /** Beton ou verre blinde. */
    public static class Armor extends Block {
        private final boolean glass;
        protected Armor(BlockBehaviour.Properties p, boolean glass) { super(glass ? hard(p, 10).noOcclusion().isViewBlocking((s, l, q) -> false) : hard(p, 10)); this.glass = glass; }
        @Override protected boolean skipRendering(BlockState s, BlockState next, Direction d) { return glass && next.is(this) || super.skipRendering(s, next, d); }
        @Override protected boolean propagatesSkylightDown(BlockState s) { return glass; }
        @Override protected int getLightDampening(BlockState s) { return glass ? 0 : super.getLightDampening(s); }
    }

    /** Portes blindees a portee d'un lecteur ou d'un digicode : ouvertes tant qu'un appareil du meme proprietaire est allume. */
    private static void serve(ServerLevel l, BlockPos p) {
        for (BlockPos d : near(l, p, VAULT, REACH)) {
            String o = card(l, d).getStringOr("o", "");
            boolean open = false;
            for (String k : List.of(READER, KEYPAD, FACE)) for (BlockPos q : near(l, d, k, REACH)) open |= l.getBlockState(q).getValue(Panel.LIT) && card(l, q).getStringOr("o", "").equals(o);
            BlockState s = l.getBlockState(d);
            if (s.getBlock() instanceof Door b) b.setOpen(null, l, s, d, open);
        }
    }

    static void lit(ServerLevel l, BlockPos p, boolean v) {
        BlockState s = l.getBlockState(p);
        if (!(s.getBlock() instanceof Panel) || s.getValue(Panel.LIT) == v) return;
        l.setBlock(p, s.setValue(Panel.LIT, v), 3);
        wake(l, p, s);
        serve(l, p);
    }

    /** Le mur qui porte l'appareil transmet son signal. */
    private static void wake(ServerLevel l, BlockPos p, BlockState s) {
        l.updateNeighborsAt(p, s.getBlock());
        l.updateNeighborsAt(p.relative(s.getValue(Panel.FACING).getOpposite()), s.getBlock());
    }

    // ================================================================== laser et sirene
    record Spot(net.minecraft.resources.ResourceKey<Level> dim, BlockPos pos) {}
    record Breach(long time, String who, String owner) {}
    private static Spot spot(Level l, BlockPos p) { return new Spot(l.dimension(), p.immutable()); }
    /** Fin d'alerte d'un laser ou d'une sirene. shortcut: en memoire, une alerte s'arrete avec le serveur. */
    private static final Map<Spot, Long> UNTIL = new HashMap<>();
    static final Map<Spot, Breach> BREACHES = new HashMap<>();

    /** L'emetteur d'en face, si rien ne coupe la ligne. */
    static @Nullable BlockPos mate(ServerLevel l, BlockPos p, Direction d) {
        for (int i = 1; i <= SPAN + 1; i++) {
            BlockPos q = p.relative(d, i);
            if (!l.isLoaded(q)) return null;
            BlockState s = l.getBlockState(q);
            if (path(s).equals(LASER)) return s.getValue(Panel.FACING) == d.getOpposite() ? q : null;
            if (!s.getCollisionShape(l, q).isEmpty()) return null;
        }
        return null;
    }

    private static void scan(ServerLevel l, BlockPos p, BlockState s) {
        Direction d = s.getValue(Panel.FACING);
        long now = l.getGameTime();
        if (s.getValue(Panel.LIT) && UNTIL.getOrDefault(spot(l, p), 0L) <= now) { UNTIL.remove(spot(l, p)); lit(l, p, false); }
        if (d != Direction.EAST && d != Direction.SOUTH) return; // un seul des deux surveille
        BlockPos q = mate(l, p, d);
        if (q == null) return;
        Vec3 a = Vec3.atCenterOf(p), v = Vec3.atCenterOf(q).subtract(a);
        boolean alarm = UNTIL.containsKey(spot(l, p));
        UraniumBosses.fx(l, UraniumBosses.BEAM, a, v.x, v.y, v.z, 6 << 8 | 6, alarm ? 0xFF2010 : 0xFF6A4D);
        for (Player t : l.getEntitiesOfClass(Player.class, new AABB(a, a.add(v)).inflate(0.05), t -> !t.isSpectator()))
            if (!knows(l, p, t.getUUID().toString()) || !knows(l, q, t.getUUID().toString())) { breach(l, p, q, t); return; }
    }

    // ------------------------------------------------------------------ lecteur de visage
    /** Dernier refus : un appareil ne sonne pas quatre fois par seconde devant un inconnu. */
    private static final Map<Spot, Long> REFUSED = new HashMap<>();

    /** Vrai si ce joueur presente son visage : devant l'appareil, a moins de 2,5 blocs, les yeux dessus, et rien entre les deux. */
    static boolean facing(ServerLevel l, BlockPos p, BlockState s, Player who) {
        Direction d = s.getValue(Panel.FACING);
        Vec3 lens = Vec3.atCenterOf(p).add(d.getStepX() * -0.3, 0, d.getStepZ() * -0.3), v = lens.subtract(who.getEyePosition());
        return v.length() < 2.8 && v.x * d.getStepX() + v.z * d.getStepZ() < -0.2 && who.getLookAngle().dot(v.normalize()) > 0.94
                && l.clip(new net.minecraft.world.level.ClipContext(who.getEyePosition(), lens, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, who)).getBlockPos().equals(p);
    }

    private static void look(ServerLevel l, BlockPos p, BlockState s) {
        long now = l.getGameTime();
        boolean lit = s.getValue(Panel.LIT);
        if (lit && UNTIL.getOrDefault(spot(l, p), 0L) <= now) { UNTIL.remove(spot(l, p)); lit(l, p, false); lit = false; }
        Player stranger = null;
        for (Player t : l.getEntitiesOfClass(Player.class, new AABB(p).inflate(3), t -> !t.isSpectator() && t.isAlive())) {
            if (!facing(l, p, s, t)) continue;
            if (!knows(l, p, t.getUUID().toString())) { stranger = t; continue; }
            UNTIL.put(spot(l, p), now + OPEN_TIME);
            if (lit) return;
            beep(l, p, true);
            lit(l, p, true);
            if (t instanceof ServerPlayer sp) say(sp, "Welcome, " + t.getGameProfile().name() + ".", ChatFormatting.GREEN);
            return;
        }
        if (stranger == null || lit || now - REFUSED.getOrDefault(spot(l, p), -100L) < 40) return;
        REFUSED.put(spot(l, p), now);
        beep(l, p, false);
        if (stranger instanceof ServerPlayer sp) say(sp, "Face not recognized.", ChatFormatting.RED);
    }

    static void breach(ServerLevel l, BlockPos p, BlockPos q, Player who) {
        long now = l.getGameTime();
        CompoundTag t = card(l, p);
        Breach old = BREACHES.get(spot(l, p));
        for (BlockPos o : List.of(p, q)) { UNTIL.put(spot(l, o), now + 40); lit(l, o, true); }
        BREACHES.put(spot(l, p), new Breach(now, who.getGameProfile().name(), t.getStringOr("o", "")));
        for (BlockPos o : near(l, p, SIREN, SIREN_REACH)) {
            UNTIL.put(spot(l, o), now + SIREN_TIME);
            if (!l.getBlockState(o).getValue(Panel.LIT)) { lit(l, o, true); l.scheduleTick(o, l.getBlockState(o).getBlock(), 1); }
        }
        if (old != null && now - old.time < SIREN_TIME) return; // un message par intrusion
        ServerPlayer owner = t.getStringOr("o", "").isEmpty() ? null : l.getServer().getPlayerList().getPlayer(UUID.fromString(t.getStringOr("o", "")));
        if (owner != null) owner.sendSystemMessage(Component.literal("[Security] " + who.getGameProfile().name() + " crossed the laser at " + p.toShortString() + ".").withStyle(ChatFormatting.RED));
    }

    /** Appareils de cette sorte autour d'un point, seulement ceux qui existent encore. */
    static List<BlockPos> near(ServerLevel l, BlockPos p, String block, int reach) {
        List<BlockPos> out = new ArrayList<>();
        for (String k : locks(l).raw.keySet()) {
            if (!locks(l).raw.getCompoundOrEmpty(k).getStringOr("t", "").equals(block)) continue;
            BlockPos q = BlockPos.of(Long.parseLong(k));
            if (q.closerThan(p, reach) && l.isLoaded(q) && path(l.getBlockState(q)).equals(block)) out.add(q);
        }
        out.sort(java.util.Comparator.comparingDouble(q -> q.distSqr(p)));
        return out;
    }

    /** Ce que ce datacenter a le droit de voir : tout s'il est ouvert, sinon les appareils de ses administrateurs. */
    private static boolean shares(Network n, String owner) {
        CompoundTag c = UraniumDatacenter.conf(n), u = UraniumDatacenter.user(c, owner);
        return !c.getBooleanOr("locked", false) || u != null && u.getIntOr("lv", 0) >= UraniumDatacenter.ADMIN;
    }

    static void alerts(ServerLevel l, Network n, List<String> out) {
        if (n.controllers.isEmpty()) return;
        BREACHES.values().removeIf(b -> l.getGameTime() - b.time > 1200 || l.getGameTime() < b.time);
        for (var e : BREACHES.entrySet()) if (e.getKey().dim == l.dimension() && e.getKey().pos.closerThan(n.controllers.get(0), SIGHT) && shares(n, e.getValue().owner))
            out.add("2Intruder: " + e.getValue().who + " crossed the laser (" + e.getKey().pos.toShortString() + ")");
    }

    /** Cameras que la console peut montrer. Celles d'un autre joueur ne sont visibles que s'il est administrateur d'un datacenter verrouille avec vous, ou si c'est vous. */
    static ListTag cameras(ServerLevel l, BlockPos console, Network n, Player viewer) {
        ListTag out = new ListTag();
        CompoundTag conf = UraniumDatacenter.conf(n);
        for (BlockPos q : near(l, console, CAMERA, SIGHT)) {
            String o = card(l, q).getStringOr("o", "");
            if (out.size() >= 32 || !owns(l, q, viewer) && !(conf.getBooleanOr("locked", false) && shares(n, o))) continue;
            CompoundTag t = new CompoundTag();
            t.putLong("p", q.asLong());
            t.putString("n", card(l, q).getStringOr("n", ""));
            out.add(t);
        }
        return out;
    }

    // ================================================================== clics
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void click(PlayerInteractEvent.RightClickBlock e) {
        BlockState s = e.getLevel().getBlockState(e.getPos());
        String id = path(s);
        ItemStack held = e.getItemStack();
        boolean badge = UraniumStorage.is(held, UraniumDatacenter.BADGE), sneak = e.getEntity().isSecondaryUseActive();
        if (e.isCanceled() || !OWNED.contains(id) || id.equals("armored_wall") || id.equals("armored_glass") || sneak && !held.isEmpty() && !badge) return;
        UraniumStorage.consume(e);
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p)) return;
        use(p, base(s, e.getPos()), id, badge ? held : null, sneak);
    }

    private static void use(ServerPlayer p, BlockPos pos, String id, @Nullable ItemStack badge, boolean sneak) {
        ServerLevel l = p.level();
        BlockState s = l.getBlockState(pos);
        if (!(s.getBlock() instanceof Panel) && !(s.getBlock() instanceof DoorBlock)) return;
        if (badge != null && sneak && (id.equals(DOOR) || id.equals(READER) || id.equals(LASER) || id.equals(FACE))) { enroll(p, pos, id, badge); return; }
        switch (id) {
            case DOOR, READER -> {
                if (badge == null) { say(p, "Right-click with an access badge in your hand.", ChatFormatting.GOLD); beep(l, pos, false); return; }
                if (!knows(l, pos, UraniumDatacenter.tag(badge).getStringOr("dcId", ""))) {
                    say(p, UraniumDatacenter.tag(badge).getStringOr("dcId", "").isEmpty() ? "Blank badge: right-click in the air to sign it." : "Access denied.", ChatFormatting.RED);
                    beep(l, pos, false);
                    return;
                }
                beep(l, pos, true);
                if (s.getBlock() instanceof Door d) {
                    boolean open = !s.getValue(DoorBlock.OPEN);
                    d.setOpen(p, l, s, pos, open);
                    if (open) l.scheduleTick(pos, d, OPEN_TIME);
                } else pulse(l, pos);
            }
            case KEYPAD -> {
                boolean set = card(l, pos).getStringOr("c", "").isEmpty() || sneak;
                if (set && !owns(l, pos, p)) { say(p, sneak ? "Only the owner changes the code." : "No code yet: its owner must choose one.", ChatFormatting.RED); return; }
                if (set) SETTING.put(p.getUUID(), pos); else SETTING.remove(p.getUUID());
                PacketDistributor.sendToPlayer(p, new Pad(pos.asLong(), set));
            }
            case LASER -> { BlockPos q = mate(l, pos, s.getValue(Panel.FACING)); say(p, q == null ? "No beam: put another emitter in front, facing this one, " + SPAN + " blocks apart at most." : "Beam to " + q.toShortString() + ". Sneak and right-click with a badge to let its owner through.", q == null ? ChatFormatting.GOLD : ChatFormatting.GREEN); }
            case FACE -> say(p, "Stand in front and look at it. Its owner sneaks and right-clicks with a badge to add or remove that person.", ChatFormatting.GREEN);
            case SIREN -> {
                if (!owns(l, pos, p)) { say(p, "Only the owner silences it.", ChatFormatting.RED); return; }
                UNTIL.remove(spot(l, pos));
                say(p, l.hasNeighborSignal(pos) ? "Still powered by redstone." : "Siren silent. It sounds with redstone, or when a laser within " + SIREN_REACH + " blocks is crossed.", ChatFormatting.GREEN);
                if (!l.hasNeighborSignal(pos)) lit(l, pos, false);
            }
            case VAULT -> say(p, "Opens with a badge, face or code reader of its owner, " + REACH + " blocks away at most. Deaf to redstone.", ChatFormatting.GOLD);
            default -> say(p, "Watch it from an operations console within " + SIGHT + " blocks, in its CAMERAS tab.", ChatFormatting.GREEN);
        }
    }

    /** Accroupi, badge en main : le proprietaire ajoute ou retire ce badge. */
    private static void enroll(ServerPlayer p, BlockPos pos, String id, ItemStack badge) {
        ServerLevel l = p.level();
        String who = UraniumDatacenter.tag(badge).getStringOr("dcId", ""), name = UraniumDatacenter.tag(badge).getStringOr("dcName", "");
        if (who.isEmpty()) { say(p, "Blank badge: right-click in the air to sign it.", ChatFormatting.RED); return; }
        if (!owns(l, pos, p)) { say(p, "Only the owner chooses the badges.", ChatFormatting.RED); beep(l, pos, false); return; }
        CompoundTag t = card(l, pos);
        if (t.getStringOr("o", "").isEmpty()) { claim(l, pos, id, p.getUUID(), p.getGameProfile().name()); t = card(l, pos); }
        if (t.getStringOr("o", "").equals(who)) { say(p, "The owner's badge always works here.", ChatFormatting.GREEN); save(l, pos, t); return; }
        ListTag b = t.getListOrEmpty("b"), kept = new ListTag();
        for (Tag x : b) if (!x.asString().orElse("").equals(who)) kept.add(x);
        boolean add = kept.size() == b.size();
        if (add && b.size() >= 64) { say(p, "64 badges at most.", ChatFormatting.RED); return; }
        if (add) kept.add(net.minecraft.nbt.StringTag.valueOf(who));
        t.put("b", kept);
        save(l, pos, t);
        beep(l, pos, add);
        say(p, add ? name + " can pass here now." : name + " can no longer pass here.", add ? ChatFormatting.GREEN : ChatFormatting.GOLD);
    }

    private static void pulse(ServerLevel l, BlockPos p) { lit(l, p, true); l.scheduleTick(p, l.getBlockState(p).getBlock(), OPEN_TIME); }

    // ------------------------------------------------------------------ digicode
    private static final Map<UUID, BlockPos> SETTING = new HashMap<>();
    /** Codes faux de suite, puis fin du blocage : on ne devine pas quatre chiffres a la chaine. */
    private static final Map<Spot, long[]> WRONG = new HashMap<>();

    public record Pad(long pos, boolean set) implements CustomPacketPayload {
        public static final Type<Pad> TYPE = new Type<>(UraniumReactor.id("sec_pad"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Pad> CODEC = StreamCodec.composite(ByteBufCodecs.LONG, Pad::pos, ByteBufCodecs.BOOL, Pad::set, Pad::new);
        @Override public Type<Pad> type() { return TYPE; }
    }

    public record Code(long pos, String code) implements CustomPacketPayload {
        public static final Type<Code> TYPE = new Type<>(UraniumReactor.id("sec_code"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Code> CODEC = StreamCodec.composite(ByteBufCodecs.LONG, Code::pos, ByteBufCodecs.stringUtf8(8), Code::code, Code::new);
        @Override public Type<Code> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) {
        e.registrar("sec1").playToClient(Pad.TYPE, Pad.CODEC, (p, ctx) -> ctx.enqueueWork(() -> UraniumSecurityClient.pad(p)))
                .playToServer(Code.TYPE, Code.CODEC, (p, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer sp) typed(sp, p); }));
    }

    static void typed(ServerPlayer p, Code c) {
        ServerLevel l = p.level();
        BlockPos pos = BlockPos.of(c.pos);
        if (!UraniumDatacenter.near(p, pos) || !l.isLoaded(pos) || !path(l.getBlockState(pos)).equals(KEYPAD) || !c.code.matches("\\d{4,8}")) return;
        CompoundTag t = card(l, pos);
        if (pos.equals(SETTING.remove(p.getUUID()))) {
            if (!owns(l, pos, p)) return;
            if (t.isEmpty()) { claim(l, pos, KEYPAD, p.getUUID(), p.getGameProfile().name()); t = card(l, pos); }
            t.putString("c", c.code);
            save(l, pos, t);
            WRONG.remove(spot(l, pos));
            beep(l, pos, true);
            say(p, "Code saved. Sneak and right-click to change it.", ChatFormatting.GREEN);
            return;
        }
        long now = l.getGameTime();
        long[] w = WRONG.computeIfAbsent(spot(l, pos), k -> new long[2]);
        if (w[1] > now) { say(p, "Keypad locked for " + ((w[1] - now) / 20 + 1) + " s.", ChatFormatting.RED); beep(l, pos, false); return; }
        if (t.getStringOr("c", "").equals(c.code)) { WRONG.remove(spot(l, pos)); beep(l, pos, true); pulse(l, pos); return; }
        if (++w[0] >= TRIES) { w[0] = 0; w[1] = now + LOCKOUT; }
        beep(l, pos, false);
        say(p, w[1] > now ? "Wrong code. Keypad locked for " + LOCKOUT / 20 + " s." : "Wrong code.", ChatFormatting.RED);
    }

    // ================================================================== poser et casser
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void placed(BlockEvent.EntityPlaceEvent e) {
        if (!(e.getLevel() instanceof ServerLevel l) || !OWNED.contains(path(e.getPlacedBlock()))) return;
        BlockPos p = base(e.getPlacedBlock(), e.getPos());
        if (e.getEntity() instanceof Player who) claim(l, p, path(e.getPlacedBlock()), who.getUUID(), who.getGameProfile().name());
        else { locks(l).raw.remove(Long.toString(p.asLong())); locks(l).setDirty(); }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void breaking(BreakBlockEvent e) {
        if (!(e.getLevel() instanceof ServerLevel l) || !OWNED.contains(path(e.getState()))) return;
        BlockPos p = base(e.getState(), e.getPos());
        if (owns(l, p, e.getPlayer())) return;
        e.setCanceled(true);
        if (e.getPlayer() instanceof ServerPlayer sp) { say(sp, "Protected: it belongs to " + card(l, p).getStringOr("n", "?") + ".", ChatFormatting.RED); beep(l, p, false); }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void broken(BreakBlockEvent e) {
        if (e.isCanceled() || !(e.getLevel() instanceof ServerLevel l) || !OWNED.contains(path(e.getState()))) return;
        locks(l).raw.remove(Long.toString(base(e.getState(), e.getPos()).asLong()));
        locks(l).setDirty();
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent e) { UNTIL.clear(); BREACHES.clear(); SETTING.clear(); WRONG.clear(); REFUSED.clear(); }
}
