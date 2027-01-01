package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.mcreator.uranium.client.MeshFile;
import net.mcreator.uranium.init.UraniumModBlockEntities;

import net.minecraft.ChatFormatting;
import net.minecraft.client.CameraType;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import org.jspecify.annotations.Nullable;

/**
 * Colosses : robots geants a deux pilotes (demande de dolbe, 2026-12-30).
 * Baie de montage (buste d'abord), liaison neuronale, hemispheres gauche et droit, trois vues, ameliorations par metal.
 * Objets, maillages, recettes : tools/atelier/colosses.js, qui lit ici POWER, HEALTH et DRIVE pour les infobulles. Deuxieme cerveau en solo : UraniumCopilot.
 * Capacites : une a recharge, une ultime payee en resonance (coups donnes et recus), que les deux pilotes confirment ensemble.
 *  - Aurochs : Stampede (charge qui fait chanceler) ; Core Beam (rayon du coeur, suit le regard).
 *  - Strix : Ghost Step (esquive intouchable, coup suivant double) ; Falling Star (bond, puis chute sur le point vise).
 *  - Arctos : Missile Salvo (seize missiles sur ce qui est devant) ; Bastion (dome qui arrete tout, repare, puis eclate).
 *  - Empusa : Pounce (bond et entaille) ; Reaping Storm (tourbillon de faux qui rend de la coque).
 * Tous : garde (levee juste a temps, elle fait chanceler un kaiju), lames de bras (les canons se taisent), projecteur, corne, radar, un organe de kaiju (UraniumGiants).
 * Les mesures des modeles sont en unites de maillage : 1 unite = 1/4 de bloc (SCALE).
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumColossus {
    private UraniumColossus() {}

    // aucun, thorium, uranium, radium, polonium, plutonium
    static final float[] POWER = {1, 1.4f, 1.8f, 2.3f, 2.9f, 3.6f};
    static final float[] HEALTH = {1, 1.25f, 1.55f, 1.9f, 2.3f, 2.8f};
    static final float[] DRIVE = {1, 1.08f, 1.16f, 1.25f, 1.35f, 1.45f};
    static final String[] METALS = {"", "thorium", "uranium", "radium", "polonium", "plutonium"}, GEAR = {"weapons", "armor", "core"};
    static final int[] COLORS = {0x9AA4B0, UraniumVfx.THORIUM, UraniumVfx.URANIUM, UraniumVfx.RADIUM, UraniumVfx.POLONIUM, UraniumVfx.PLUTONIUM};

    static final int TORSO = 1, HEAD = 2, LEFT_ARM = 4, RIGHT_ARM = 8, LEGS = 16, ALL = 31;
    static final String[] PARTS = {"torso", "head", "left_arm", "right_arm", "legs"};
    static final int SCALE = 4, DOCK = 9, FITTING = 90, WELD = 70, LINKED = 60;
    static final String BAY = "colossus_bay", HANGAR = "colossus_hangar";
    /** Etats d'accostage (Colossus.DOCK_). GLIDE : il se cale ; HELD : tenu par les pinces ; LEAVING : elles s'ouvrent ; STORED : descendu dans la baie de stockage ; RISING : il remonte. */
    static final int FREE = 0, GLIDE = 1, HELD = 2, LEAVING = 3, STORED = 4, RISING = 5, LIFT = 100;
    /** Travaux de la station, en plus des cinq pieces : WORKS soudure sur place, OFF la piece s'en va. */
    static final int WORKS = 32, OFF = 64, ARMS = LEFT_ARM | RIGHT_ARM;

    /** Canons d'epaule (colosses_modeles.js, gun). length : du pivot a la bouche ; speed : blocs par tick, 0 : rayon instantane ; arc : hauteur de la cloche, en part de la distance. */
    enum Gun {
        MORTAR(15, 6, 0.06), NEEDLE(19, 0, 0), CRUCIBLE(9, 4, 0.03);

        final double length, speed, arc;
        Gun(double length, double speed, double arc) { this.length = length; this.speed = speed; this.arc = arc; }
    }
    /** Charge du canon avant le depart, en ticks. */
    static final int CHARGE = 7;

    /** Un tir en cours. prey, off : creature visee et point touche, suivis pendant le vol. */
    private static final class Shell {
        final ServerPlayer by;
        final boolean right;
        int age, time;
        Vec3 from = Vec3.ZERO, to = Vec3.ZERO, off = Vec3.ZERO;
        @Nullable Entity prey;
        Shell(ServerPlayer by, boolean right) { this.by = by; this.right = right; }
        Vec3 at(int t, double arc) { double k = (double) t / time; return from.lerp(to, k).add(0, 4 * arc * from.distanceTo(to) * k * (1 - k), 0); }
    }

    /** health, speed, damage : facteurs ; w, h : boite en blocs ; floor, seat : plancher et avancee du cockpit ; leg : hanche ; torso, head, arm : hauteurs des pivots ; reach : ecart des epaules. */
    enum Frame {
        AUROCHS("Aurochs", 1.4f, 1, 1, 6.5f, 23.5f, 80.6f, 0, 48, 52, 79, 74, 18, Gun.MORTAR, 14.6f, 87, 5),
        STRIX("Strix", 1, 1.3f, 0.95f, 6, 24.5f, 81.6f, 0, 50, 54, 80, 75, 17.5f, Gun.NEEDLE, 13.4f, 88, 3),
        ARCTOS("Arctos", 1.65f, 0.85f, 1.1f, 7.5f, 24, 78.6f, 0, 46, 50, 77, 73, 19.4f, Gun.CRUCIBLE, 12.6f, 82, -3),
        EMPUSA("Empusa", 0.85f, 1.4f, 1.05f, 5.5f, 24.5f, 84, 0, 52, 56, 82, 77, 15.6f, Gun.NEEDLE, 11.6f, 88, 2);

        final String title, id;
        final float health, speed, damage, w, h, floor, seat, leg, torso, head, arm, reach, gunX, gunY, gunZ;
        final Gun gun;
        Frame(String title, float health, float speed, float damage, float w, float h, float floor, float seat, float leg, float torso, float head, float arm, float reach, Gun gun, float gunX, float gunY, float gunZ) {
            this.title = title; id = title.toLowerCase(Locale.ROOT);
            this.health = health; this.speed = speed; this.damage = damage; this.w = w; this.h = h; this.floor = floor; this.seat = seat; this.leg = leg; this.torso = torso; this.head = head; this.arm = arm; this.reach = reach; this.gun = gun; this.gunX = gunX; this.gunY = gunY; this.gunZ = gunZ;
        }
        String mesh() { return "colossus_" + id; }
        String ability() { return switch (this) { case AUROCHS -> "Stampede"; case STRIX -> "Ghost Step"; case ARCTOS -> "Missile Salvo"; case EMPUSA -> "Pounce"; }; }
        String ultimate() { return switch (this) { case AUROCHS -> "Core Beam"; case STRIX -> "Falling Star"; case ARCTOS -> "Bastion"; case EMPUSA -> "Reaping Storm"; }; }
        /** Longueur d'un cycle de marche (deux pas), en blocs : les pieds ne glissent pas. */
        float cycle() { return 4 * leg / SCALE * 0.41f; }
        ItemStack part(int bit) { return new ItemStack(UraniumBosses.item(id + "_" + PARTS[Integer.numberOfTrailingZeros(bit)])); }
    }

    static final Map<Frame, EntityType<Colossus>> TYPES = new HashMap<>();

    static Identifier id(String p) { return Identifier.fromNamespaceAndPath(UraniumBosses.MODID, p); }

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.ENTITY_TYPE, h -> {
            for (Frame f : Frame.values()) {
                EntityType<Colossus> t = EntityType.Builder.<Colossus>of((type, level) -> new Colossus(type, level, f), MobCategory.MISC).noLootTable().fireImmune().sized(f.w, f.h).clientTrackingRange(16).updateInterval(1)
                        .build(ResourceKey.create(Registries.ENTITY_TYPE, id(f.mesh())));
                TYPES.put(f, t);
                h.register(id(f.mesh()), t);
            }
        });
    }

    // ================================================================== commandes des pilotes
    public record Act(int kind) implements CustomPacketPayload {
        static final int LEFT = 0, RIGHT = 1, GUN = 2, SEAT = 3, ABILITY = 4, ULTIMATE = 5, GUARD = 6, BLADES = 7, LIGHT = 8, HORN = 9;
        public static final Type<Act> TYPE = new Type<>(id("colossus_act"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Act> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Act::kind, Act::new);
        @Override public Type<Act> type() { return TYPE; }
    }

    /** Serveur vers client : ouvrir le menu de la baie. */
    public record OpenBay(BlockPos pos) implements CustomPacketPayload {
        public static final Type<OpenBay> TYPE = new Type<>(id("colossus_open_bay"));
        public static final StreamCodec<RegistryFriendlyByteBuf, OpenBay> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, OpenBay::pos, OpenBay::new);
        @Override public Type<OpenBay> type() { return TYPE; }
    }

    /** Client vers serveur. slot : 0 a 4 une piece, 5 a 7 armes, blindage, coeur. pick : 0 enlever, sinon poser (le metal pour 5 a 7). */
    public record Refit(BlockPos pos, int slot, int pick) implements CustomPacketPayload {
        public static final Type<Refit> TYPE = new Type<>(id("colossus_refit"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Refit> CODEC = StreamCodec.composite(BlockPos.STREAM_CODEC, Refit::pos, ByteBufCodecs.VAR_INT, Refit::slot, ByteBufCodecs.VAR_INT, Refit::pick, Refit::new);
        @Override public Type<Refit> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) {
        e.registrar("colossus1").playToClient(OpenBay.TYPE, OpenBay.CODEC, (m, c) -> c.enqueueWork(() -> Client.open(m.pos)));
        e.registrar("colossus1").playToServer(Refit.TYPE, Refit.CODEC, (m, c) -> c.enqueueWork(() -> { if (c.player() instanceof ServerPlayer p) refit(p, m); }));
        e.registrar("colossus1").playToServer(Act.TYPE, Act.CODEC, (m, c) -> c.enqueueWork(() -> { if (c.player() instanceof ServerPlayer p && p.getVehicle() instanceof Colossus v) v.act(p, m.kind); }));
    }

    static void say(Player p, String s, ChatFormatting c) { p.sendOverlayMessage(Component.literal(s).withStyle(c)); }

    /** L'equipage est a l'abri : c'est le colosse qui prend le coup. */
    @SubscribeEvent
    public static void shelter(LivingIncomingDamageEvent e) {
        DamageSource s = e.getSource();
        if (e.getEntity() instanceof Player p && p.level() instanceof ServerLevel l && s.getEntity() != null && Colossus.domed(l, p)) { e.setCanceled(true); return; }
        if (!(e.getEntity().getVehicle() instanceof Colossus v) || s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        e.setCanceled(true);
        if (s.getEntity() != null && v.level() instanceof ServerLevel l) v.hurtServer(l, s, e.getAmount());
    }

    // ================================================================== baie de montage
    static Vec3 dock(BlockPos bay, Direction facing) { return Vec3.atBottomCenterOf(bay.relative(facing.getOpposite(), DOCK)); }

    static @Nullable Colossus docked(Level l, BlockPos bay, Direction facing) {
        Vec3 d = dock(bay, facing);
        List<Colossus> all = l.getEntitiesOfClass(Colossus.class, new AABB(d, d).inflate(1.5, 2, 1.5), v -> v.fit() != 0 || !v.complete() || v.dock() == HELD || v.dock() >= STORED);
        return all.isEmpty() ? null : all.getFirst();
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void bay(PlayerInteractEvent.RightClickBlock e) {
        BlockState s = e.getLevel().getBlockState(e.getPos());
        if (e.isCanceled() || !console(s)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l)) return;
        ItemStack held = p.getMainHandItem();
        Colossus v = docked(l, e.getPos(), UraniumReactor.facing(s));
        if (UraniumReactor.path(s).equals(HANGAR)) {
            if (v != null) v.store(p);
            else say(p, "No colossus here: walk one onto the platform behind the console", ChatFormatting.YELLOW);
            return;
        }
        if (v != null) v.bay = e.getPos();
        if (v != null ? v.fitPart(p, held) || v.upgrade(p, held) : build(l, p, e.getPos(), held)) return;
        PacketDistributor.sendToPlayer(p, new OpenBay(e.getPos()));
    }

    static boolean console(BlockState s) { String k = UraniumReactor.path(s); return k.equals(BAY) || k.equals(HANGAR); }

    /** Commence un colosse par son buste. Vrai si l'objet est une piece de colosse (posee ou refusee). */
    private static boolean build(ServerLevel l, ServerPlayer p, BlockPos bay, ItemStack held) {
        for (Frame f : Frame.values()) {
            if (!UraniumBosses.holds(held, f.id + "_torso")) continue;
            Direction facing = UraniumReactor.facing(l.getBlockState(bay));
            Vec3 d = dock(bay, facing);
            BlockPos blocked = obstacle(l, d);
            if (blocked != null) { say(p, "The dock needs a clear area behind the console: block in the way at " + blocked.toShortString(), ChatFormatting.RED); return true; }
            if (!l.getEntitiesOfClass(Colossus.class, new AABB(d, d).inflate(5, 20, 5)).isEmpty()) { say(p, "A colossus is standing in the dock", ChatFormatting.RED); return true; }
            Colossus c = new Colossus(TYPES.get(f), l, f);
            c.snapTo(d.x, d.y, d.z, facing.toYRot(), 0);
            c.bay = bay;
            c.dock(HELD);
            l.addFreshEntity(c);
            c.fitPart(p, held);
            return true;
        }
        for (Frame f : Frame.values()) for (String k : PARTS) if (UraniumBosses.holds(held, f.id + "_" + k)) { say(p, "Fit the torso first: everything else hangs on it", ChatFormatting.YELLOW); return true; }
        return false;
    }

    /** L'objet voulu dans l'inventaire ; gratuit en creatif. */
    private static @Nullable ItemStack find(ServerPlayer p, String id) {
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (UraniumBosses.holds(p.getInventory().getItem(i), id)) return p.getInventory().getItem(i);
        if (p.hasInfiniteMaterials()) return new ItemStack(UraniumBosses.item(id));
        say(p, "You do not have: " + new ItemStack(UraniumBosses.item(id)).getHoverName().getString(), ChatFormatting.RED);
        return null;
    }

    /** Choix fait dans le menu de la baie. Le client n'est pas cru : distance, baie, colosse et objets sont reverifies ici. */
    static void refit(ServerPlayer p, Refit m) {
        ServerLevel l = p.level();
        if (m.slot < 0 || m.slot > 7 || m.pick < 0 || m.pick >= METALS.length || p.isSpectator() || p.distanceToSqr(Vec3.atCenterOf(m.pos)) > 100 || !UraniumReactor.path(l.getBlockState(m.pos)).equals(BAY) || !UraniumTechTree.TechTreeCommon.allowed(p, new ItemStack(l.getBlockState(m.pos).getBlock()))) return;
        Colossus v = docked(l, m.pos, UraniumReactor.facing(l.getBlockState(m.pos)));
        if (v == null) {
            if (m.slot != 0 || m.pick == 0 || m.pick > Frame.values().length) return; // baie vide : pick designe le modele
            ItemStack s = find(p, Frame.values()[m.pick - 1].id + "_torso");
            if (s != null) build(l, p, m.pos, s);
            return;
        }
        v.bay = m.pos;
        if (v.busy(p)) return;
        if (m.slot >= 5) {
            ItemStack s = m.pick == 0 ? ItemStack.EMPTY : find(p, METALS[m.pick] + "_colossus_" + GEAR[m.slot - 5]);
            if (s != null) v.mount(p, m.slot - 5, m.pick, s);
        } else if (m.pick == 0) v.takeOff(p, 1 << m.slot);
        else {
            ItemStack s = find(p, v.frame.id + "_" + PARTS[m.slot]);
            if (s != null) v.fitPart(p, s);
        }
    }

    /** Premier bloc plein dans le volume de montage (15 x 26 x 9), ou null. */
    private static @Nullable BlockPos obstacle(ServerLevel l, Vec3 d) {
        BlockPos c = BlockPos.containing(d);
        for (BlockPos q : BlockPos.betweenClosed(c.offset(-7, 0, -4), c.offset(7, 25, 4))) if (!l.getBlockState(q).getCollisionShape(l, q).isEmpty()) return q.immutable();
        return null;
    }

    /** Ou se trouve une piece pendant sa pose, par rapport a sa place (unites : droite, haut, arriere). k : 0 au depart, 1 en place. Les gestes de la station (Client.Gantry) suivent ces memes etapes. */
    static Vec3 offset(Frame f, int part, double k) {
        return switch (part) {
            case TORSO, HEAD -> { // la grue la prend devant la baie, la leve, recule, la descend
                double low = part == TORSO ? 24 - f.leg : 27 - f.head, high = part == TORSO ? 8 : 10;
                yield new Vec3(0, k < 0.5 ? low + (high - low) * ease((k - 0.14) / 0.26) : high * (1 - ease((k - 0.66) / 0.18)), -50 * (1 - ease((k - 0.38) / 0.28)));
            }
            case LEFT_ARM, RIGHT_ARM -> new Vec3((part == RIGHT_ARM ? 1 : -1) * (3 + 8 * ease((k - 0.34) / 0.1)) * (1 - ease((k - 0.7) / 0.15)), // chariot, palan qui leve, puis glisse vers l'epaule
                (50 - f.arm) * (1 - ease((k - 0.36) / 0.3)), -48 * (1 - ease(k / 0.26)));
            default -> new Vec3(0, 2.4 * (1 - ease((k - 0.78) / 0.1)), -48 + 34 * ease(k / 0.3) + 14 * ease((k - 0.46) / 0.3)); // chariots, puis les passerelles les poussent en place
        };
    }

    static double ease(double k) { k = Mth.clamp(k, 0, 1); return k * k * (3 - 2 * k); }

    // ================================================================== le colosse
    public static final class Colossus extends VehicleEntity {
        private static final EntityDataAccessor<Float> HP = SynchedEntityData.defineId(Colossus.class, EntityDataSerializers.FLOAT), STRIDE = SynchedEntityData.defineId(Colossus.class, EntityDataSerializers.FLOAT);
        /** PARTS : pieces posees. FIT : piece en cours de pose. UP : armes + blindage * 8 + coeur * 64. LINK : 0 a LINKED. ACT : numero * 8 + geste. L, R : occupants. GUNS : canons prets (1 gauche, 2 droite). SPEC : resonance 0 a 100, + 128 capacite prete, + 256 et 512 accord des pilotes gauche et droit. */
        private static final EntityDataAccessor<Integer> PARTS_ = SynchedEntityData.defineId(Colossus.class, EntityDataSerializers.INT), FIT = SynchedEntityData.defineId(Colossus.class, EntityDataSerializers.INT),
                UP = SynchedEntityData.defineId(Colossus.class, EntityDataSerializers.INT), LINK = SynchedEntityData.defineId(Colossus.class, EntityDataSerializers.INT), ACT = SynchedEntityData.defineId(Colossus.class, EntityDataSerializers.INT),
                L = SynchedEntityData.defineId(Colossus.class, EntityDataSerializers.INT), R = SynchedEntityData.defineId(Colossus.class, EntityDataSerializers.INT), GUNS = SynchedEntityData.defineId(Colossus.class, EntityDataSerializers.INT), FLAGS = SynchedEntityData.defineId(Colossus.class, EntityDataSerializers.INT), DOCK_ = SynchedEntityData.defineId(Colossus.class, EntityDataSerializers.INT), SPEC = SynchedEntityData.defineId(Colossus.class, EntityDataSerializers.INT);
        static final int PUNCH_LEFT = 1, PUNCH_RIGHT = 2, SLAM = 3, PUNCH_TIME = 20, PUNCH_HIT = 8, SLAM_TIME = 30, SLAM_HIT = 14, TOGETHER = 6;
        static final int ABILITY = 4, ULTIMATE = 5, RECHARGE = 240, AGREE = 30, RAM_FROM = 10, RAM_TO = 44, STEP_TO = 8, BEAM_FROM = 20, BEAM_TO = 72, LEAP = 8, FALL = 34, IMPACT = 42;
        /** FLAGS : garde, lames, projecteur, puis l'organe (numero + 1) a partir de ORGAN. */
        static final int GUARD = 1, BLADES = 2, LIGHT = 4, ORGAN = 8;
        static final int SALVO_FROM = 8, SALVO_TO = 40, DOME = 18, DOME_TIME = 160, POUNCE = 7, CUT = 22, STORM_FROM = 10, STORM_TO = 58, PARRY = 12;

        final Frame frame;
        private final InterpolationHandler interpolation = new InterpolationHandler(this, 3);
        @Nullable BlockPos bay;
        /** Compteurs locaux : age du geste et de la pose, cotes serveur et client. */
        int actTicks, fitTicks, seenAct, seenFit;
        /** Images : le geste d'avant (numero, forme, duree), d'ou part le nouveau. */
        int lastAct, fromAct, fromForm, fromTicks;
        private int jumpKeys, jumpMask, jumpWait, lastHit = -1;
        /** Travail suivant (bras remis apres un changement d'armes) et ameliorations a la fin du travail en cours, -1 : aucune. */
        private int next, nextUp = -1, dockTicks;
        /** armed : pret a accoster (faux tant qu'il ne s'est pas eloigne) ; ready : les pilotes ont relache les touches depuis l'accostage. */
        private boolean armed = true, ready;
        private double top = Double.NaN;
        private final long[] gunAt = new long[2];
        /** Tirs en cours : charge, puis vol du projectile. fired : un bit par canon, inverse a chaque tir (lu par l'animation de recul). */
        private final List<Shell> shells = new ArrayList<>();
        private int fired;
        int gunTicksL = 99, gunTicksR = 99, seenFired = -1;
        private @Nullable Entity lastBy;
        /** Capacites. edgeUntil : fin du bonus de Ghost Step. mark : direction de l'esquive, ou point de chute. */
        private float resonance;
        private long abilityAt, edgeUntil;
        private final long[] agreed = {-AGREE, -AGREE};
        private Vec3 mark = Vec3.ZERO;
        /** guardAt : garde levee ; domeUntil et soaked : fin du dome et degats qu'il a arretes ; hornAt : corne prete ; hitAt : dernier coup recu. */
        private long guardAt, domeUntil, hornAt, hitAt;
        private float soaked;
        private final List<Vec3> salvo = new ArrayList<>();
        private final java.util.Set<Entity> rammed = new java.util.HashSet<>();
        // images : marche, flexion des jambes, tete
        float stride, strideO, amp, ampO, bend, bendO;
        /** rest : 1 fige droit dans les pinces. lift : descente dans la baie de stockage (0 a 0.8 le colosse, 0.8 a 1 les portes). restO < 0 : pas encore vu. */
        float rest, restO = -1, lift, liftO;
        private boolean aloft;
        /** Garde et lames, de 0 a 1. */
        float guard, guardO, blade, bladeO;

        Colossus(EntityType<?> type, Level level, Frame f) {
            super(type, level);
            frame = f;
            blocksBuilding = true;
            entityData.set(HP, maxHealth());
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder b) {
            super.defineSynchedData(b);
            b.define(HP, 1f).define(STRIDE, 0f).define(PARTS_, 0).define(FIT, 0).define(UP, 0).define(LINK, 0).define(ACT, 0).define(L, 0).define(R, 0).define(GUNS, 3).define(DOCK_, FREE).define(SPEC, 0).define(FLAGS, 0);
        }

        @Override
        protected void addAdditionalSaveData(ValueOutput o) {
            o.putFloat("hp", health());
            o.putFloat("resonance", resonance);
            o.putInt("parts", owned());
            o.putInt("up", up());
            o.putInt("dock", dock());
            o.putInt("flags", entityData.get(FLAGS) & ~GUARD);
            o.storeNullable("bay", BlockPos.CODEC, bay);
        }

        @Override
        protected void readAdditionalSaveData(ValueInput i) {
            entityData.set(PARTS_, i.getIntOr("parts", ALL)); // sans donnees (/summon) : un colosse complet
            entityData.set(UP, i.getIntOr("up", 0));
            resonance = i.getFloatOr("resonance", 0);
            entityData.set(FLAGS, i.getIntOr("flags", 0));
            dock(i.getIntOr("dock", complete() ? FREE : HELD));
            dockTicks = LIFT;
            bay = i.read("bay", BlockPos.CODEC).orElse(null);
            entityData.set(HP, Math.min(maxHealth(), i.getFloatOr("hp", maxHealth())));
        }

        int parts() { return entityData.get(PARTS_); }
        int fit() { return entityData.get(FIT) & ~OFF; }
        boolean off() { return (entityData.get(FIT) & OFF) != 0; }
        int dock() { return entityData.get(DOCK_); }
        void dock(int d) { entityData.set(DOCK_, d); dockTicks = 0; }
        private int span() { return off() || fit() == WORKS ? 60 : FITTING; }
        /** Avancee du travail pour les images : 1 en place ; a rebours quand la piece s'en va. */
        float k(float t) {
            if (fit() == WORKS) return 1;
            float q = seenFit != entityData.get(FIT) ? 0 : Math.min(1, (fitTicks + t) / span());
            return off() ? 1 - q : q;
        }
        /** Pieces qui sont a lui une fois les travaux finis, et ses ameliorations. */
        private int owned() { return parts() | next & ALL | (off() ? 0 : fit() & ALL); }
        private int up() { return nextUp >= 0 ? nextUp : entityData.get(UP); }
        boolean complete() { return parts() == ALL; }
        int tier(int gear) { return Math.min(5, entityData.get(UP) >> gear * 3 & 7); }
        int link() { return entityData.get(LINK); }
        boolean linked() { return link() >= LINKED; }
        boolean gunReady(boolean right) { return tier(0) > 0 && (entityData.get(GUNS) & (right ? 2 : 1)) != 0 && !is(BLADES); }
        boolean is(int flag) { return (entityData.get(FLAGS) & flag) != 0; }
        private void set(int flag, boolean on) { entityData.set(FLAGS, on ? entityData.get(FLAGS) | flag : entityData.get(FLAGS) & ~flag); }
        /** Organe monte : rang dans UraniumGiants.ORGANS, -1 : aucun. */
        int organ() { return Math.min(UraniumGiants.ORGANS.length, entityData.get(FLAGS) / ORGAN) - 1; }
        private boolean organ(UraniumKaiju.Species s) { return organ() == s.ordinal(); }
        private void organ(int n) { entityData.set(FLAGS, entityData.get(FLAGS) & ORGAN - 1 | (n + 1) * ORGAN); }
        /** Vitesse et saut : coeur, plus la glande de Pagurok. */
        private float motor() { return DRIVE[tier(2)] * (organ(UraniumKaiju.Species.PAGUROK) ? 1.12f : 1); }
        float health() { return entityData.get(HP); }
        float maxHealth() { return 800 * frame.health * HEALTH[tier(1)]; }
        float power() { return POWER[tier(0)] * frame.damage; }
        int act() { return entityData.get(ACT) & 7; }
        static final int UPPERCUT = 0, STRAIGHT = 1, HOOK = 2;
        /** Forme du coup de poing : elle tourne a chaque geste, pour qu'un enchainement varie. */
        int form() { return (entityData.get(ACT) >> 3) % 3; }
        int resonance() { return entityData.get(SPEC) & 127; }
        boolean abilityReady() { return (entityData.get(SPEC) & 128) != 0; }
        /** Un pilote attend l'accord de l'autre. */
        boolean asking() { return (entityData.get(SPEC) & 768) != 0; }
        static int time(int act, Frame f) {
            return switch (act) {
                case SLAM -> SLAM_TIME;
                case ABILITY -> switch (f) { case AUROCHS -> 54; case STRIX -> 14; case ARCTOS -> 48; case EMPUSA -> 34; };
                case ULTIMATE -> switch (f) { case AUROCHS -> 84; case STRIX -> 60; case ARCTOS -> 40; case EMPUSA -> 70; };
                default -> PUNCH_TIME;
            };
        }

        @Override public Component getName() { return hasCustomName() ? super.getName() : Component.literal(frame.title + " Colossus"); }
        @Override protected Item getDropItem() { return UraniumBosses.item(frame.id + "_torso"); }
        @Override public ItemStack getPickResult() { return new ItemStack(getDropItem()); }
        @Override public InterpolationHandler getInterpolation() { return interpolation; }
        @Override public boolean isPickable() { return !isRemoved() && dock() < STORED; }
        @Override public boolean isPushable() { return false; }
        @Override public boolean canBeCollidedWith(@Nullable Entity e) { return e instanceof Colossus && dock() < STORED; } // on marche entre ses jambes
        @Override public boolean dismountsUnderwater() { return false; }
        @Override public boolean canUsePortal(boolean ignorePassenger) { return false; }
        @Override public boolean shouldRiderSit() { return false; }
        @Override public boolean causeFallDamage(double d, float m, DamageSource s) { return false; }
        @Override public float maxUpStep() { return 3.1f; }
        @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 256 * 256; }

        // -------------------------------------------------------------- sieges
        /** Passager de l'hemisphere gauche ou droit. */
        @Nullable Entity seat(boolean right) {
            int id = entityData.get(right ? R : L);
            Entity e = id == 0 ? null : level().getEntity(id);
            return e != null && e.getVehicle() == this ? e : null;
        }

        /** Le joueur qui commande cet hemisphere : son occupant, ou l'autre pilote si c'est son copilote robot. */
        private @Nullable ServerPlayer pilot(boolean right) {
            Entity e = seat(right);
            if (e instanceof ServerPlayer p) return p;
            return e instanceof UraniumCopilot.Copilot c && c.awake() && seat(!right) instanceof ServerPlayer p ? p : null;
        }

        @Override protected boolean canAddPassenger(Entity e) { return complete() && fit() == 0 && getPassengers().size() < 2 && (e instanceof Player || e instanceof UraniumCopilot.Copilot); }

        @Override
        protected void addPassenger(Entity e) {
            super.addPassenger(e);
            if (level().isClientSide()) return;
            if (e instanceof Player && seat(false) instanceof UraniumCopilot.Copilot c && seat(true) == null) { entityData.set(R, c.getId()); entityData.set(L, e.getId()); }
            else entityData.set(seat(false) == null ? L : R, e.getId());
        }

        @Override
        protected void removePassenger(Entity e) {
            super.removePassenger(e);
            if (level().isClientSide()) return;
            if (entityData.get(L) == e.getId()) entityData.set(L, 0);
            if (entityData.get(R) == e.getId()) entityData.set(R, 0);
        }

        /** Les pilotes sont debout sur le plancher de la tete ; a yaw 0 la droite du colosse est vers -x. */
        @Override
        protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions d, float scale) {
            double side = entityData.get(R) == e.getId() ? 3 : -3;
            return new Vec3(-side / SCALE, frame.floor / SCALE + e.getVehicleAttachmentPoint(this).y, -frame.seat / SCALE).yRot(-getYRot() * Mth.DEG_TO_RAD);
        }

        @Override
        protected void positionRider(Entity e, Entity.MoveFunction f) {
            super.positionRider(e, f);
            if (e instanceof UraniumCopilot.Copilot c) { c.setYRot(getYRot()); c.setYBodyRot(getYRot()); c.setYHeadRot(getYRot()); }
        }

        @Override
        public Vec3 getDismountLocationForPassenger(LivingEntity e) {
            Vec3 d = UraniumBosses.dir(getYRot());
            for (int k : new int[]{1, -1}) {
                Vec3 at = position().add(d.scale(k * (frame.w / 2 + 1)));
                for (int up = 0; up < 4; up++) if (level().noCollision(e, e.getDimensions(Pose.STANDING).makeBoundingBox(at.add(0, up, 0)))) return at.add(0, up, 0);
            }
            return position();
        }

        // -------------------------------------------------------------- mains nues, pieces, reparation
        @Override
        public InteractionResult interact(Player who, InteractionHand hand, Vec3 at) {
            if (!(who instanceof ServerPlayer p) || !(level() instanceof ServerLevel l)) return InteractionResult.SUCCESS;
            ItemStack s = p.getItemInHand(hand);
            if (fitPart(p, s) || upgrade(p, s) || graft(p, s)) return InteractionResult.SUCCESS;
            if (UraniumBosses.holds(s, "steel_plate")) {
                if (health() >= maxHealth()) { say(p, "The hull is intact", ChatFormatting.YELLOW); return InteractionResult.SUCCESS; }
                entityData.set(HP, Math.min(maxHealth(), health() + 60));
                s.consume(1, p);
                UraniumBosses.sound(l, p.position(), "block.anvil.use", 0.6f, 1.2f);
                say(p, "Hull " + Math.round(health()) + " / " + Math.round(maxHealth()), ChatFormatting.GREEN);
                return InteractionResult.SUCCESS;
            }
            if (UraniumBosses.holds(s, "steel_hammer") && p.isSecondaryUseActive()) {
                if (!getPassengers().isEmpty() || fit() != 0) { say(p, "Not while it is in use", ChatFormatting.RED); return InteractionResult.SUCCESS; }
                if (health() < maxHealth()) { say(p, "Repair it with steel plates before taking it apart", ChatFormatting.RED); return InteractionResult.SUCCESS; } // sinon demonter reparerait gratuitement
                for (int b = 1; b <= LEGS; b <<= 1) if ((parts() & b) != 0) give(p, frame.part(b));
                gear().forEach(g -> give(p, g));
                UraniumBosses.sound(l, position(), "block.anvil.destroy", 1.5f, 0.6f);
                discard();
                return InteractionResult.SUCCESS;
            }
            if (p.isSecondaryUseActive()) return InteractionResult.PASS;
            if (!complete()) { say(p, missing(), ChatFormatting.YELLOW); return InteractionResult.SUCCESS; }
            if (getPassengers().size() == 2) for (Entity e : getPassengers()) if (e instanceof UraniumCopilot.Copilot c) { c.stopRiding(); break; } // un joueur passe avant un copilote robot
            if (p.startRiding(this)) say(p, brains() == 2 ? "Neural link starting..." : "One brain cannot carry the load: a second pilot or a copilot robot is required", brains() == 2 ? ChatFormatting.AQUA : ChatFormatting.RED);
            else say(p, "Both pilot seats are taken", ChatFormatting.RED);
            return InteractionResult.SUCCESS;
        }

        private static void give(ServerPlayer p, ItemStack s) { p.getInventory().placeItemBackInInventory(s); }

        private List<ItemStack> gear() {
            List<ItemStack> o = new ArrayList<>();
            for (int g = 0; g < 3; g++) if ((up() >> g * 3 & 7) > 0) o.add(new ItemStack(UraniumBosses.item(METALS[Math.min(5, up() >> g * 3 & 7)] + "_colossus_" + GEAR[g])));
            if (organ() >= 0) o.add(new ItemStack(UraniumBosses.item(UraniumGiants.ORGANS[organ()])));
            return o;
        }

        /** Monte un organe de kaiju ; l'ancien revient. Vrai si l'objet en est un. */
        private boolean graft(ServerPlayer p, ItemStack s) {
            UraniumKaiju.Species k = UraniumGiants.organ(s);
            if (k == null) return false;
            if (!complete() || fit() != 0) { say(p, missing(), ChatFormatting.YELLOW); return true; }
            if (organ(k)) { say(p, "Already installed", ChatFormatting.YELLOW); return true; }
            int old = organ();
            s.consume(1, p);
            if (old >= 0) give(p, new ItemStack(UraniumBosses.item(UraniumGiants.ORGANS[old])));
            organ(k.ordinal());
            if (level() instanceof ServerLevel l) {
                UraniumBosses.sound(l, position(), "block.smithing_table.use", 2, 0.5f);
                UraniumVfx.play(l, UraniumVfx.METAL, position().add(0, frame.arm / SCALE, 0), new Vec3(0, 1, 0), 3, k.color);
            }
            say(p, "Installed: " + UraniumGiants.ORGAN_NAMES[k.ordinal()] + ", " + UraniumGiants.ORGAN_TIPS[k.ordinal()], ChatFormatting.GREEN);
            return true;
        }

        private int brains() { return (pilot(false) != null ? 1 : 0) + (pilot(true) != null ? 1 : 0); }

        String missing() {
            if (fit() != 0) return "The crane is busy";
            StringBuilder o = new StringBuilder();
            for (int i = 0; i < 5; i++) if ((parts() & 1 << i) == 0) o.append(o.isEmpty() ? "" : ", ").append(PARTS[i].replace('_', ' '));
            return o.isEmpty() ? "This colossus is complete" : frame.title + " still needs: " + o;
        }

        /** Pose une piece tenue en main. Vrai si l'objet est une piece de colosse (posee ou refusee). */
        boolean fitPart(ServerPlayer p, ItemStack s) {
            for (Frame f : Frame.values()) for (int i = 0; i < 5; i++) {
                if (!UraniumBosses.holds(s, f.id + "_" + PARTS[i])) continue;
                int bit = 1 << i;
                if (f != frame) say(p, "This part belongs to a " + f.title + ", this one is a " + frame.title, ChatFormatting.RED);
                else if (fit() != 0) say(p, "The crane is busy", ChatFormatting.YELLOW);
                else if ((parts() & bit) != 0) say(p, "Already fitted. " + missing(), ChatFormatting.YELLOW);
                else {
                    s.consume(1, p);
                    work(bit);
                    say(p, "Fitting the " + PARTS[i].replace('_', ' ') + "...", ChatFormatting.AQUA);
                }
                return true;
            }
            return false;
        }

        /** Lance un travail de la station : FITTING ticks pour une pose, 60 pour un demontage ou une soudure. */
        private void work(int what) {
            entityData.set(FIT, what);
            fitTicks = 0;
            if (level() instanceof ServerLevel l) { UraniumBosses.sound(l, position(), "block.piston.extend", 2, 0.5f); lamp(l, true); }
        }

        /** La station ne travaille que sur un colosse tenu, vide et au repos. Vrai, avec le message, si ce n'est pas le cas. */
        boolean busy(ServerPlayer p) {
            String s = fit() != 0 ? "The crane is busy" : dock() != HELD ? "The colossus is moving" : getPassengers().isEmpty() ? null : "Everyone must get out of the cockpit first";
            if (s != null) say(p, s, ChatFormatting.YELLOW);
            return s != null;
        }

        /** Enleve une piece et la rend. Le buste part en dernier, coque intacte : sinon le remonter reparerait gratuitement. */
        void takeOff(ServerPlayer p, int bit) {
            if ((parts() & bit) == 0) return;
            if (bit == TORSO) {
                if (parts() != TORSO) { say(p, "Take the other parts off first: everything hangs on the torso", ChatFormatting.YELLOW); return; }
                if (health() < maxHealth()) { say(p, "Repair it with steel plates before taking it apart", ChatFormatting.RED); return; }
                gear().forEach(g -> give(p, g));
                entityData.set(UP, 0);
                organ(-1);
                entityData.set(HP, maxHealth());
            }
            give(p, frame.part(bit));
            entityData.set(PARTS_, parts() & ~bit);
            work(OFF | bit);
        }

        /** Change une amelioration dans la baie (t = 0 : l'enlever). Les armes sont dans les bras : la station les demonte, puis les remet. */
        void mount(ServerPlayer p, int g, int t, ItemStack s) {
            int old = tier(g);
            if (old == t) { if (t > 0) say(p, "Already installed", ChatFormatting.YELLOW); return; }
            s.consume(1, p);
            if (old > 0) give(p, new ItemStack(UraniumBosses.item(METALS[old] + "_colossus_" + GEAR[g])));
            nextUp = entityData.get(UP) & ~(7 << g * 3) | t << g * 3;
            int arms = g == 0 ? parts() & ARMS : 0;
            next = arms;
            entityData.set(PARTS_, parts() & ~arms);
            work(arms != 0 ? OFF | arms : WORKS);
            say(p, t == 0 ? "Removing the " + GEAR[g] + "..." : "Installing the " + METALS[t] + " " + GEAR[g] + "...", ChatFormatting.AQUA);
        }

        private void lamp(ServerLevel l, boolean on) { if (bay != null && UraniumReactor.path(l.getBlockState(bay)).equals(BAY)) UraniumReactor.set(l, bay, "formed", on); }

        private boolean upgrade(ServerPlayer p, ItemStack s) {
            for (int g = 0; g < 3; g++) for (int t = 1; t < METALS.length; t++) {
                if (!UraniumBosses.holds(s, METALS[t] + "_colossus_" + GEAR[g])) continue;
                if (dock() != FREE) { if (!busy(p)) mount(p, g, t, s); return true; } // dans la baie, c'est la station qui s'en charge
                int old = tier(g);
                if (old == t) { say(p, "Already installed", ChatFormatting.YELLOW); return true; }
                float share = health() / maxHealth();
                Component name = s.getHoverName();
                s.consume(1, p);
                if (old > 0) give(p, new ItemStack(UraniumBosses.item(METALS[old] + "_colossus_" + GEAR[g])));
                entityData.set(UP, entityData.get(UP) & ~(7 << g * 3) | t << g * 3);
                entityData.set(HP, share * maxHealth());
                if (level() instanceof ServerLevel l) {
                    UraniumBosses.sound(l, position(), "block.smithing_table.use", 2, 0.6f);
                    UraniumVfx.play(l, UraniumVfx.METAL, position().add(0, frame.arm / SCALE, 0), new Vec3(0, 1, 0), 3, COLORS[t]);
                }
                p.sendOverlayMessage(Component.literal("Installed: ").append(name).withStyle(ChatFormatting.GREEN));
                return true;
            }
            return false;
        }

        // -------------------------------------------------------------- degats
        @Override
        public boolean hurtServer(ServerLevel l, DamageSource src, float amount) {
            Entity by = src.getEntity();
            if (dock() >= STORED) return false; // a l'abri sous la trappe
            if (isRemoved() || isInvulnerableToBase(src) || by != null && (by == this || isPassengerOfSameVehicle(by) || by.getVehicle() == this)) return false;
            if (src.is(DamageTypeTags.IS_FIRE) || src.is(DamageTypeTags.IS_FALL) || src.is(DamageTypeTags.IS_DROWNING)) return false;
            if (by instanceof Player c && c.getAbilities().instabuild && c.isSecondaryUseActive() && !(c.getVehicle() instanceof Colossus)) { ejectPassengers(); discard(); return true; }
            if (act() == ABILITY && frame == Frame.STRIX) return false; // Ghost Step : rien ne touche
            if (!src.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && domed(l, this)) { soak(l, amount); return false; }
            if (lastHit == tickCount && lastBy == by) return false; // une explosion touche la coque et les deux pilotes : un seul coup
            lastHit = tickCount;
            lastBy = by;
            float dmg = src.is(DamageTypeTags.BYPASSES_INVULNERABILITY) ? amount : Math.max(amount * 0.1f, amount - 4 - 2 * tier(1));
            if (act() == ABILITY) dmg *= 0.5f; // tete baissee
            if (organ(UraniumKaiju.Species.TESTUDON)) dmg *= 0.85f;
            hitAt = l.getGameTime();
            if (is(GUARD) && by != null && by.position().subtract(position()).multiply(1, 0, 1).normalize().dot(UraniumBosses.dir(getYRot())) > 0.2) { // les bras prennent le coup ; levee juste avant, la garde renvoie le kaiju
                boolean parry = hitAt - guardAt <= PARRY;
                gain(dmg / maxHealth() * 120 + (parry ? 8 : 0));
                dmg *= parry ? 0 : 0.35f;
                Vec3 at = position().add(0, frame.arm / SCALE, 0).add(UraniumBosses.dir(getYRot()).scale(frame.w / 2 + 1));
                UraniumVfx.play(l, UraniumVfx.METAL, at, UraniumBosses.dir(getYRot()), parry ? 5 : 3, UraniumVfx.FIRE);
                UraniumBosses.sound(l, at, parry ? "item.shield.block" : "block.anvil.land", 4, parry ? 0.5f : 0.9f);
                if (parry) {
                    if (by instanceof UraniumKaiju.Kaiju k) k.reel(l);
                    UraniumBosses.fx(l, UraniumBosses.SPHERE, at, 1, 6, 0, 10, COLORS[tier(1)]);
                    for (Entity e : getPassengers()) if (e instanceof ServerPlayer p) say(p, "PERFECT GUARD", ChatFormatting.GOLD);
                    return false;
                }
            }
            if (by != null) gain(dmg / maxHealth() * 120);
            entityData.set(HP, health() - dmg);
            setHurtDir(-getHurtDir());
            setHurtTime(10);
            setDamage(Math.min(20, 6 + dmg));
            UraniumBosses.sound(l, position(), "entity.iron_golem.damage", 1.5f, 0.45f);
            if (health() > 0) return true;
            ejectPassengers();
            Vec3 c = position().add(0, frame.torso / SCALE, 0);
            l.explode(null, c.x, c.y, c.z, 6, Level.ExplosionInteraction.NONE);
            UraniumVfx.play(l, UraniumVfx.WRECK, c, Vec3.ZERO, frame.w, UraniumVfx.FIRE);
            UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 2.2, 0, 0, 30, 0);
            if ((owned() & TORSO) != 0) spawnAtLocation(l, frame.part(TORSO));
            gear().forEach(g -> spawnAtLocation(l, g));
            discard();
            return true;
        }

        // -------------------------------------------------------------- chaque tick
        @Override
        public void tick() {
            if (getHurtTime() > 0) setHurtTime(getHurtTime() - 1);
            if (getDamage() > 0) setDamage(getDamage() - 1);
            super.tick();
            interpolation.interpolate();
            if (level() instanceof ServerLevel l) server(l);
            else images();
        }

        private void server(ServerLevel l) {
            if (fit() != 0) { fitting(l); return; }
            if (parts() == 0) { discard(); return; } // buste enleve juste avant une sauvegarde
            if (!complete()) { setDeltaMovement(Vec3.ZERO); return; }
            if (dock() >= STORED) { lift(l); return; }
            if (entityData.get(L) != 0 && seat(false) == null) entityData.set(L, 0);
            if (entityData.get(R) != 0 && seat(true) == null) entityData.set(R, 0);
            for (Entity e : getPassengers()) e.setAirSupply(e.getMaxAirSupply());
            ServerPlayer a = pilot(false), b = pilot(true);
            link(l, a != null && b != null);
            if (act() != 0) swing(l, a, b);
            long now = l.getGameTime();
            systems(l, now, a, b);
            shells.removeIf(s -> shell(l, s));
            entityData.set(GUNS, (now >= gunAt[0] ? 1 : 0) | (now >= gunAt[1] ? 2 : 0) | fired << 2);
            entityData.set(SPEC, (int) resonance | (now >= abilityAt ? 128 : 0) | (now - agreed[0] < AGREE ? 256 : 0) | (now - agreed[1] < AGREE ? 512 : 0));
            switch (dock()) {
                case GLIDE -> glide(l);
                case HELD -> held(l, linked() ? a : null, linked() ? b : null);
                case LEAVING -> { if (++dockTicks >= 25) { armed = false; dock(FREE); } }
                default -> { seek(l); drive(l, linked() ? a : null, linked() ? b : null); }
            }
        }

        /** Ce qui marche tout seul : reparations, projecteur, dome. */
        private void systems(ServerLevel l, long now, @Nullable ServerPlayer a, @Nullable ServerPlayer b) {
            if (!linked()) set(GUARD, false);
            if (now % 20 == 0 && health() < maxHealth() && now - hitAt > 100) {
                float n = (dock() == HELD ? 0.005f : 0) + (organ(UraniumKaiju.Species.MYCODON) ? 0.003f : 0); // dans la baie, la station repare
                if (n > 0) entityData.set(HP, Math.min(maxHealth(), health() + maxHealth() * n));
            }
            if (is(LIGHT) && linked() && now % 20 == 0) {
                for (Entity e : getPassengers()) if (e instanceof ServerPlayer p) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false));
                Vec3 d = UraniumBosses.dir(getYRot());
                for (Entity e : targets(l, getBoundingBox().inflate(56, 12, 56), a)) if (e instanceof Enemy && e instanceof LivingEntity t && t.position().subtract(position()).normalize().dot(d) > 0.5) t.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, true, false));
            }
            if (domeUntil == 0) return;
            Vec3 c = position().add(0, 1, 0);
            if (now >= domeUntil) { // il eclate avec tout ce qu'il a arrete
                domeUntil = 0;
                blast(l, a != null ? a : b, position(), DOME + 4, 90 * power() + Math.min(soaked, 120 * power()), 2);
                UraniumBosses.fx(l, UraniumBosses.SPHERE, c, DOME, DOME + 8, 0, 14, COLORS[tier(1)]);
                UraniumBosses.fx(l, UraniumBosses.RING, position().add(0, 0.2, 0), 4, DOME + 6, 2, 14, COLORS[tier(1)]);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 2, 0, 0, 22, 0);
                UraniumBosses.sound(l, c, "entity.warden.sonic_boom", 6, 0.5f);
                return;
            }
            if (now % 10 != 0) return;
            entityData.set(HP, Math.min(maxHealth(), health() + maxHealth() * 0.01f));
            UraniumBosses.fx(l, UraniumBosses.SPHERE, c, DOME - 0.5, DOME, 0, 16, COLORS[tier(1)]);
            UraniumBosses.sound(l, c, "block.beacon.ambient", 4, 0.7f);
        }

        /** Sous le dome d'un Arctos, le sien ou celui d'un autre. */
        static boolean domed(ServerLevel l, Entity e) { return dome(l, e) != null; }
        private static @Nullable Colossus dome(ServerLevel l, Entity e) {
            if (e instanceof Colossus c && c.domeUntil != 0) return c;
            for (Colossus c : l.getEntitiesOfClass(Colossus.class, e.getBoundingBox().inflate(DOME))) if (c.domeUntil != 0 && c.distanceToSqr(e) < DOME * DOME) return c;
            return null;
        }
        private void soak(ServerLevel l, float amount) {
            Colossus c = dome(l, this);
            if (c != null) c.soaked += amount;
            UraniumBosses.sound(l, position(), "item.shield.block", 3, 0.6f);
        }

        // -------------------------------------------------------------- accostage
        /** Libre et au sol pres du quai d'une baie vide : il s'y cale tout seul. Apres un depart, il doit d'abord s'eloigner de 8 blocs. */
        private void seek(ServerLevel l) {
            if (tickCount % 10 != 0 || !onGround()) return;
            BlockPos q = berth(l, armed ? 5 : 8);
            if (q == null) armed = true;
            else if (armed) { bay = q; dock(GLIDE); }
        }

        private @Nullable BlockPos berth(ServerLevel l, double reach) {
            for (int i = 0; i < 9; i++) {
                var chunk = l.getChunkSource().getChunkNow((blockPosition().getX() >> 4) + i % 3 - 1, (blockPosition().getZ() >> 4) + i / 3 - 1);
                if (chunk == null) continue;
                for (BlockPos q : chunk.getBlockEntities().keySet()) {
                    BlockState s = chunk.getBlockState(q);
                    if (!console(s)) continue;
                    Vec3 d = UraniumColossus.dock(q, UraniumReactor.facing(s)).subtract(position());
                    if (d.horizontalDistance() < reach && Math.abs(d.y) < 1.9 && docked(l, q, UraniumReactor.facing(s)) == null) return q.immutable();
                }
            }
            return null;
        }

        private boolean lost(ServerLevel l) { return bay == null || l.isLoaded(bay) && !console(l.getBlockState(bay)); }

        private void glide(ServerLevel l) {
            if (lost(l) || ++dockTicks > 240) { armed = false; dock(FREE); return; } // console cassee ou chemin bouche
            Direction facing = UraniumReactor.facing(l.getBlockState(bay));
            Vec3 to = UraniumColossus.dock(bay, facing), gap = new Vec3(to.x - getX(), 0, to.z - getZ());
            float turn = Mth.clamp(Mth.wrapDegrees(facing.toYRot() - getYRot()), -3, 3);
            double far = gap.length();
            setDeltaMovement(Vec3.ZERO);
            if (far < 0.02 && Math.abs(turn) < 0.1f) {
                setPos(to.x, getY(), to.z);
                setYRot(facing.toYRot());
                dock(HELD);
                ready = false;
                UraniumBosses.sound(l, position(), "block.iron_door.close", 3, 0.5f);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 0.4, 0, 0, 8, 0);
                return;
            }
            setYRot(getYRot() + turn);
            Vec3 step = far <= 0.2 ? gap : gap.scale(0.2 / far);
            move(MoverType.SELF, new Vec3(step.x, -0.08, step.z));
            entityData.set(STRIDE, entityData.get(STRIDE) + (float) step.length() + Math.abs(turn) * 0.03f);
        }

        /** Les pinces tiennent. Il repart quand les pilotes relies poussent une touche, apres l'avoir relachee une fois. */
        private void held(ServerLevel l, @Nullable ServerPlayer a, @Nullable ServerPlayer b) {
            setDeltaMovement(Vec3.ZERO);
            if (lost(l)) { dock(FREE); return; }
            if (a == null || b == null) { ready = false; return; }
            if (!pushes(a) && !pushes(b)) { ready = true; return; }
            if (!ready) return;
            dock(LEAVING);
            UraniumBosses.sound(l, position(), "block.iron_door.open", 3, 0.5f);
        }
        private static boolean pushes(ServerPlayer p) { Input i = p.getLastClientInput(); return i.forward() || i.backward() || i.left() || i.right() || i.jump(); }

        /** Clic sur la console d'une baie de stockage : descendre ou remonter. */
        void store(ServerPlayer p) {
            if (dock() == STORED && dockTicks >= LIFT) { dock(RISING); say(p, "Raising the " + frame.title + "...", ChatFormatting.AQUA); }
            else if (dock() >= STORED) say(p, "The lift is moving", ChatFormatting.YELLOW);
            else if (!busy(p)) { dock(STORED); say(p, "Storing the " + frame.title + "...", ChatFormatting.AQUA); }
        }

        private void lift(ServerLevel l) {
            setDeltaMovement(Vec3.ZERO);
            if (dockTicks < LIFT) { if (dockTicks++ % 10 == 0) UraniumBosses.sound(l, position(), "block.piston.contract", 2, 0.5f); }
            else if (dock() == RISING) { dock(HELD); UraniumBosses.sound(l, position(), "block.iron_door.close", 3, 0.5f); }
            else if (lost(l)) dock(RISING); // console cassee : il remonte, rien n'est perdu
        }

        private void fitting(ServerLevel l) {
            setDeltaMovement(Vec3.ZERO);
            int bit = fit();
            fitTicks++;
            boolean off = off();
            Vec3 at = position().add(0, (bit == LEGS ? frame.leg : bit == HEAD ? frame.head : bit == TORSO || bit == WORKS ? frame.torso : frame.arm) / SCALE, 0);
            if (bit == LEFT_ARM || bit == RIGHT_ARM) at = at.add(right().scale((bit == RIGHT_ARM ? 1 : -1) * frame.reach / SCALE));
            if (fitTicks % 12 == 0 && fitTicks < WELD && bit != WORKS) UraniumBosses.sound(l, at, "block.piston.contract", 1.2f, 0.5f);
            if (fitTicks == 27 && bit != WORKS) UraniumBosses.sound(l, at, "block.iron_door.close", 2, 0.5f); // pinces fermees
            if ((bit == WORKS || (off ? fitTicks < 18 : fitTicks >= WELD)) && fitTicks % 3 == 0) UraniumVfx.play(l, UraniumVfx.METAL, at, new Vec3(random.nextGaussian() * 0.3, 0.6, random.nextGaussian() * 0.3), 2.5, UraniumVfx.FIRE);
            if (fitTicks < span()) return;
            if (nextUp >= 0) {
                float share = health() / maxHealth();
                entityData.set(UP, nextUp);
                entityData.set(HP, share * maxHealth());
                nextUp = -1;
            }
            if (!off) entityData.set(PARTS_, parts() | bit & ALL);
            entityData.set(FIT, 0);
            if (next != 0) { int n = next; next = 0; work(n); return; }
            lamp(l, false);
            UraniumBosses.sound(l, at, "block.anvil.land", 2, 0.5f);
            UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 0.6, 0, 0, 8, 0);
            if (parts() == 0) { discard(); return; }
            if (!complete() || bit == WORKS) return;
            UraniumBosses.sound(l, position(), "block.beacon.activate", 3, 0.5f);
            for (ServerPlayer p : l.players()) if (p.distanceToSqr(this) < 64 * 64) say(p, frame.title + " is complete. Two pilots, one mind.", ChatFormatting.AQUA);
        }

        private void link(ServerLevel l, boolean two) {
            int k = link();
            if (!two) {
                if (k == 0) return;
                entityData.set(LINK, 0);
                UraniumBosses.sound(l, eye(), "block.beacon.deactivate", 2, 0.7f);
                for (Entity e : getPassengers()) if (e instanceof ServerPlayer p) say(p, "NEURAL LINK LOST: second pilot required", ChatFormatting.RED);
                return;
            }
            if (k >= LINKED) return;
            entityData.set(LINK, k + 1);
            if (k % 15 == 0) UraniumBosses.sound(l, eye(), "block.beacon.ambient", 1, 0.8f + k / 60f);
            if (k + 1 < LINKED) return;
            UraniumBosses.sound(l, eye(), "block.beacon.power_select", 2, 0.8f);
            for (Entity e : getPassengers()) if (e instanceof ServerPlayer p) say(p, "NEURAL LINK ESTABLISHED", ChatFormatting.AQUA);
        }

        Vec3 eye() { return position().add(0, (frame.floor + 6.5) / SCALE, 0); }
        /** La droite du colosse, a plat. */
        private Vec3 right() { Vec3 d = UraniumBosses.dir(getYRot()); return new Vec3(-d.z, 0, d.x); }

        /** Deux volontes, un corps : d'accord, pleine puissance ; un seul qui pousse, le colosse traine. */
        static double both(double a, double b) { return a == b ? a : (a + b) * 0.35; }
        private static int axis(boolean plus, boolean minus) { return (plus ? 1 : 0) - (minus ? 1 : 0); }

        private void drive(ServerLevel l, @Nullable ServerPlayer a, @Nullable ServerPlayer b) {
            Vec3 v = getDeltaMovement();
            double f = 0, s = 0, up = v.y;
            float drive = motor() * (is(GUARD) ? 0.5f : 1);
            if (a != null && b != null) {
                Input i = a.getLastClientInput(), j = b.getLastClientInput();
                f = both(axis(i.forward(), i.backward()), axis(j.forward(), j.backward()));
                s = both(axis(i.right(), i.left()), axis(j.right(), j.left())) * 0.5;
                if (f < 0) f *= 0.5;
                Vec3 aim = UraniumBosses.dir(a.getYRot()).add(UraniumBosses.dir(b.getYRot()));
                if (act() != SLAM && !(act() == ULTIMATE && frame == Frame.STRIX) && !(act() == ABILITY && frame == Frame.EMPUSA) && aim.lengthSqr() > 0.25) { // regards opposes : le colosse ne sait plus ou tourner
                    float to = (float) (Mth.atan2(-aim.x, aim.z) * Mth.RAD_TO_DEG), d = Mth.wrapDegrees(to - getYRot()), max = 3 * frame.speed * drive * (act() >= ABILITY ? 0.6f : 1);
                    if (Math.abs(d) > (f != 0 || s != 0 ? 1 : 6)) setYRot(getYRot() + Mth.clamp(d, -max, max));
                }
                if (act() >= SLAM) { f = 0; s = 0; }
                int keys = (i.jump() ? 1 : 0) | (j.jump() ? 2 : 0);
                if (onGround() && act() < ABILITY) jumpMask |= keys & ~jumpKeys;
                jumpKeys = keys;
                if (jumpMask == 3 || jumpMask != 0 && ++jumpWait > TOGETHER) {
                    boolean big = jumpMask == 3;
                    jumpMask = jumpWait = 0;
                    if (onGround()) {
                        up = big ? 1.3 * drive : 0.42;
                        UraniumBosses.sound(l, position(), big ? "entity.breeze.jump" : "entity.iron_golem.step", 3, 0.5f);
                        if (big) { UraniumVfx.play(l, UraniumVfx.DUST, position(), new Vec3(0, 0.3, 0), 4, UraniumVfx.STEEL); UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 0.9, 0, 0, 10, 0); }
                    }
                }
            } else jumpMask = jumpWait = 0;

            Vec3 fwd = UraniumBosses.dir(getYRot()), side = right(), was = position();
            Vec3 want = fwd.scale(f).add(side.scale(s)).scale(0.3 * frame.speed * drive);
            double grip = onGround() ? 0.15 : 0.05;
            boolean ground = onGround();
            Vec3 rush = rush(fwd, up);
            setDeltaMovement(rush != null ? rush : new Vec3(Mth.lerp(grip, v.x, want.x), up - 0.08, Mth.lerp(grip, v.z, want.z)));
            move(MoverType.SELF, getDeltaMovement());
            if (horizontalCollision && (f != 0 || s != 0 || rush != null)) trample(l, this, frame.w, frame.h);
            if (act() == ULTIMATE) top = Double.NaN; // Falling Star a son propre choc
            landing(l, ground, a);

            Vec3 moved = position().subtract(was);
            double run = moved.dot(fwd), across = Math.abs(moved.dot(side));
            if (!onGround() || Math.abs(run) + across < 0.004) return;
            float old = entityData.get(STRIDE), now = (float) (old + run + (run < 0 ? -across : across)), half = frame.cycle() / 2;
            entityData.set(STRIDE, now);
            if (Mth.floor(old / half) == Mth.floor(now / half)) return;
            boolean r = (Mth.floor(now / half) & 1) != 0;
            Vec3 foot = position().add(side.scale((r ? 1 : -1) * frame.w * 0.3)).add(fwd.scale(frame.leg / SCALE * 0.4));
            UraniumBosses.sound(l, foot, "entity.warden.step", 3, 0.5f);
            UraniumVfx.play(l, UraniumVfx.DUST, foot, new Vec3(0, 0.15, 0), 2, UraniumVfx.STEEL);
            UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 0.22, 0, 0, 5, 0);
            blast(l, a, foot, 2.5, 12 * frame.damage, 0.3);
        }

        private void landing(ServerLevel l, boolean ground, @Nullable ServerPlayer a) {
            if (!onGround()) { top = Double.isNaN(top) ? getY() : Math.max(top, getY()); return; }
            double drop = Double.isNaN(top) ? 0 : top - getY();
            top = Double.NaN;
            if (ground || drop < 1) return;
            UraniumBosses.sound(l, position(), "entity.generic.explode", (float) Math.min(4, 1 + drop / 4), 0.5f);
            UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), Math.min(2, 0.3 + drop * 0.12), 0, 0, 14, 0);
            UraniumVfx.play(l, UraniumVfx.DUST, position(), new Vec3(0, 0.2, 0), Math.min(7, 2 + drop / 2), UraniumVfx.STEEL);
            if (drop > 4) blast(l, a, position(), 7, Math.min(60, 8 + 2 * (float) drop) * frame.damage, 0.8);
        }

        /** Un geant (colosse ou kaiju) couche les arbres naturels sur son passage, et rien d'autre. Regle du jeu mobGriefing. */
        static void trample(ServerLevel l, Entity g, float w, float h) {
            if (!l.getGameRules().get(GameRules.MOB_GRIEFING)) return;
            int left = 80;
            for (BlockPos q : BlockPos.betweenClosed(BlockPos.containing(g.getX() - w / 2 - 0.8, g.getY(), g.getZ() - w / 2 - 0.8), BlockPos.containing(g.getX() + w / 2 + 0.8, g.getY() + h, g.getZ() + w / 2 + 0.8))) {
                BlockState s = l.getBlockState(q);
                boolean leaf = wild(s);
                if (!leaf && !(s.is(BlockTags.LOGS) && tree(l, q))) continue;
                l.destroyBlock(q, !leaf);
                if (--left == 0) return;
            }
        }
        private static boolean wild(BlockState s) { return s.is(BlockTags.LEAVES) && s.hasProperty(LeavesBlock.PERSISTENT) && !s.getValue(LeavesBlock.PERSISTENT); }
        /** Un tronc : la colonne de buches finit dans des feuilles naturelles, ou en touche. Une maison en rondins n'en a pas. */
        private static boolean tree(ServerLevel l, BlockPos q) {
            BlockPos.MutableBlockPos m = q.mutable();
            for (int i = 0; i < 32; i++, m.move(0, 1, 0)) {
                BlockState s = l.getBlockState(m);
                if (wild(s)) return true;
                if (!s.is(BlockTags.LOGS)) return false;
                for (Direction d : Direction.Plane.HORIZONTAL) if (wild(l.getBlockState(m.relative(d)))) return true;
            }
            return false;
        }

        // -------------------------------------------------------------- coups
        void act(ServerPlayer p, int kind) {
            if (kind == Act.SEAT) { swap(p); return; }
            if (kind < 0 || kind > Act.HORN) return;
            if (!linked()) { say(p, brains() == 2 ? "Neural link starting..." : "One brain cannot carry the load: second pilot required", ChatFormatting.RED); return; }
            if (dock() != FREE) { say(p, "Held by the bay: push a movement key to walk out", ChatFormatting.YELLOW); return; }
            if (kind == Act.GUN) { guns(p); return; }
            if (kind >= Act.GUARD) { toggle(p, kind); return; }
            set(GUARD, false); // frapper baisse la garde
            if (kind >= Act.ABILITY) { special(p, kind == Act.ULTIMATE); return; }
            if (pilot(kind == Act.RIGHT) != p) return; // chacun son hemisphere
            int mine = kind == Act.RIGHT ? PUNCH_RIGHT : PUNCH_LEFT, now = act();
            if (now == PUNCH_LEFT + PUNCH_RIGHT - mine && actTicks <= TOGETHER) start(SLAM);
            else if (now == 0 || now < SLAM && actTicks >= 10) start(mine);
        }

        private void toggle(ServerPlayer p, int kind) {
            if (!(level() instanceof ServerLevel l)) return;
            long now = l.getGameTime();
            switch (kind) {
                case Act.GUARD -> {
                    if (!is(GUARD) && (act() != 0 || now - guardAt < 30)) return; // pas de garde parfaite en martelant la touche
                    set(GUARD, !is(GUARD));
                    if (is(GUARD)) { guardAt = now; UraniumBosses.sound(l, eye(), "item.armor.equip_netherite", 4, 0.5f); }
                }
                case Act.BLADES -> {
                    if (act() != 0) return;
                    set(BLADES, !is(BLADES));
                    UraniumBosses.sound(l, eye(), is(BLADES) ? "item.trident.return" : "block.piston.contract", 4, 0.6f);
                    say(p, is(BLADES) ? "Arm blades out: punches +35% and longer, guns off" : "Arm blades in", ChatFormatting.AQUA);
                }
                case Act.LIGHT -> {
                    set(LIGHT, !is(LIGHT));
                    if (!is(LIGHT)) for (Entity e : getPassengers()) if (e instanceof ServerPlayer q) q.removeEffect(MobEffects.NIGHT_VISION);
                    UraniumBosses.sound(l, eye(), "block.lever.click", 2, 0.6f);
                    say(p, is(LIGHT) ? "Searchlight on: enemies ahead are marked" : "Searchlight off", ChatFormatting.AQUA);
                }
                default -> {
                    if (now < hornAt) return;
                    hornAt = now + 200;
                    UraniumBosses.sound(l, eye(), "item.goat_horn.sound.2", 8, 0.5f);
                    UraniumBosses.fx(l, UraniumBosses.RING, position().add(0, 0.2, 0), 3, 40, 1, 24, COLORS[tier(2)]);
                    for (UraniumKaiju.Kaiju k : l.getEntitiesOfClass(UraniumKaiju.Kaiju.class, getBoundingBox().inflate(96), LivingEntity::isAlive)) { k.provoke(p); say(p, k.kind.title + " turns to you", ChatFormatting.RED); }
                }
            }
        }

        private void start(int kind) {
            entityData.set(ACT, ((entityData.get(ACT) >> 3) + 1 & 0xFFFF) << 3 | kind);
            actTicks = 0;
            if (level() instanceof ServerLevel l) UraniumBosses.sound(l, eye(), kind == SLAM ? "entity.warden.sonic_charge" : "block.piston.extend", 2.5f, kind == SLAM ? 1.3f : 0.5f);
        }

        private void swap(ServerPlayer p) {
            boolean right = seat(true) == p;
            Entity other = seat(!right);
            if (other instanceof Player) { say(p, "The other seat is taken", ChatFormatting.RED); return; }
            entityData.set(right ? R : L, other == null ? 0 : other.getId());
            entityData.set(right ? L : R, p.getId());
            say(p, right ? "Left hemisphere" : "Right hemisphere", ChatFormatting.AQUA);
        }

        private void swing(ServerLevel l, @Nullable ServerPlayer a, @Nullable ServerPlayer b) {
            int kind = act(), t = ++actTicks;
            Vec3 d = UraniumBosses.dir(getYRot());
            if (kind >= ABILITY) {
                ServerPlayer p = a != null ? a : b;
                if (!linked() || p == null) t = time(kind, frame); // lien perdu : tout s'arrete
                else if (kind == ABILITY) switch (frame) { case AUROCHS -> ram(l, t, p, d); case STRIX -> step(l, t); case ARCTOS -> missiles(l, t, p, d); case EMPUSA -> pounce(l, t, p, d); }
                else switch (frame) { case AUROCHS -> coreBeam(l, t, p, d); case STRIX -> fallingStar(l, t, p); case ARCTOS -> bastion(l, t); case EMPUSA -> reap(l, t, p); }
            }
            if (kind == SLAM && t == SLAM_HIT) {
                Vec3 at = position().add(d.scale(frame.w / 2 + 3));
                blast(l, a != null ? a : b, at, 14, 45 * power() * edge(l), 1.6);
                UraniumBosses.sound(l, at, "entity.generic.explode", 6, 0.4f);
                UraniumBosses.sound(l, at, "entity.lightning_bolt.impact", 4, 0.5f);
                UraniumVfx.play(l, UraniumVfx.BLAST, at, new Vec3(0, 1, 0), 6, COLORS[tier(0)]);
                UraniumBosses.fx(l, UraniumBosses.RING, at.add(0, 0.2, 0), 2, 14, 1.6, 12, COLORS[tier(0)]);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, at, 2.2, 0, 0, 26, 0);
            }
            if (kind < SLAM && t == 5) UraniumBosses.sound(l, eye(), "entity.ender_dragon.flap", 3, 0.5f);
            if (kind < SLAM && t == PUNCH_HIT) punch(l, kind == PUNCH_RIGHT ? b : a, d, right().scale(kind == PUNCH_RIGHT ? 1 : -1));
            if (t >= time(kind, frame)) entityData.set(ACT, entityData.get(ACT) & ~7);
        }

        /** Le poing balaie de haut en bas devant le colosse : une cible au sol est touchee aussi. */
        private void punch(ServerLevel l, @Nullable ServerPlayer p, Vec3 d, Vec3 side) {
            Vec3 c = position().add(d.scale(frame.w / 2 + 5));
            boolean blades = is(BLADES);
            double far = blades ? 15 : 11;
            AABB box = new AABB(c, c).inflate(far - 5, 0, far - 5).expandTowards(0, frame.h, 0).inflate(0, 2, 0);
            boolean hit = false;
            float edge = edge(l);
            Vec3 push = switch (form()) { case HOOK -> d.scale(1.2).subtract(side.scale(1.4)).add(0, 0.4, 0); case UPPERCUT -> d.scale(1).add(0, 1.1, 0); default -> d.scale(1.9).add(0, 0.45, 0); }; // le coup pousse dans son sens
            for (Entity e : targets(l, box, p)) {
                Vec3 to = e.position().subtract(position());
                double f = to.dot(d), s = to.dot(side);
                if (f < 0 || f > frame.w / 2 + far + e.getBbWidth() / 2 || s < -4 - e.getBbWidth() / 2 || s > 6 + e.getBbWidth() / 2) continue;
                strike(l, p, e, 24 * power() * edge * (blades ? 1.35f : 1), push);
                UraniumVfx.play(l, UraniumVfx.FLARE, e.getBoundingBox().getCenter(), d.scale(-1), 3, UraniumVfx.FIRE);
                UraniumVfx.play(l, UraniumVfx.HULL, e.getBoundingBox().getCenter(), d.scale(-1), 2, UraniumVfx.FIRE);
                hit = true;
            }
            Vec3 fist = position().add(0, frame.arm / SCALE * 0.8, 0).add(d.scale(frame.w / 2 + 6)).add(side.scale(2));
            if (blades) UraniumBosses.fx(l, UraniumBosses.SECTOR, position().add(0, 0.1, 0), getYRot(), 35, frame.w / 2 + far, 6, COLORS[tier(0)]);
            UraniumBosses.sound(l, fist, hit ? "block.anvil.land" : "entity.breeze.shoot", 3, hit ? 0.4f : 0.5f);
            if (onGround()) UraniumVfx.play(l, UraniumVfx.DUST, position().add(d.scale(frame.w / 2 + 2)).subtract(side.scale(2)), new Vec3(0, 1, 0), 3, 0x8A8378); // le pied d'appui
            UraniumBosses.fx(l, UraniumBosses.SHAKE, fist, hit ? 1.2 : 0.35, 0, 0, hit ? 10 : 6, 0);
        }

        private List<Entity> targets(ServerLevel l, AABB box, @Nullable ServerPlayer p) {
            return l.getEntities(this, box, e -> e.isAlive() && (e instanceof LivingEntity || e instanceof VehicleEntity) && e.getVehicle() != this && !(e.getVehicle() instanceof Colossus) && !e.isSpectator() && (p == null || !UraniumGuns.friend(p, e)));
        }

        private void strike(ServerLevel l, @Nullable ServerPlayer p, Entity e, float dmg, Vec3 push) {
            e.invulnerableTime = 0;
            boolean hit = e.hurtServer(l, p == null ? l.damageSources().generic() : l.damageSources().playerAttack(p), dmg);
            if (hit && act() != ULTIMATE && (e instanceof Colossus || e instanceof LivingEntity t && t.getMaxHealth() >= 100)) gain(dmg / power() * 0.25f);
            if (e instanceof Colossus) return;
            double keep = e instanceof LivingEntity t ? 1 - t.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE) : 0.4;
            e.push(push.scale(Math.max(0, keep)));
            e.hurtMarked = true;
        }

        private void blast(ServerLevel l, @Nullable ServerPlayer p, Vec3 at, double radius, float dmg, double push) {
            for (Entity e : targets(l, new AABB(at, at).inflate(radius), p)) {
                double d = Math.sqrt(e.getBoundingBox().distanceToSqr(at));
                if (d > radius) continue;
                Vec3 away = e.position().subtract(at).multiply(1, 0, 1).normalize().add(0, 0.6, 0);
                strike(l, p, e, (float) (dmg * (1 - 0.6 * d / radius)), away.scale(push));
            }
        }

        /** Le point que vise un pilote : bloc ou creature. */
        private Vec3 sight(ServerLevel l, ServerPlayer p, double far) {
            Vec3 from = p.getEyePosition(), to = from.add(p.getLookAngle().scale(far));
            HitResult h = l.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            Vec3 at = h.getType() == HitResult.Type.MISS ? to : h.getLocation();
            double best = at.distanceToSqr(from);
            for (Entity e : targets(l, new AABB(from, at).inflate(24, 24, 24), p)) { // large : une grande creature est rangee a ses pieds, loin de la ligne
                Vec3 q = e.getBoundingBox().inflate(0.4).clip(from, at).orElse(null);
                if (q != null && q.distanceToSqr(from) < best) { best = q.distanceToSqr(from); at = q; }
            }
            return at;
        }

        // -------------------------------------------------------------- capacites
        private void gain(float n) { resonance = Math.min(100, resonance + n * (organ(UraniumKaiju.Species.VOLTIGAR) ? 1.5f : 1)); }

        /** Bonus de Ghost Step : double le premier coup qui part, touche ou non. */
        private float edge(ServerLevel l) {
            if (l.getGameTime() >= edgeUntil) return 1;
            edgeUntil = 0;
            UraniumBosses.sound(l, eye(), "entity.player.attack.crit", 3, 0.5f);
            return 2;
        }

        private void special(ServerPlayer p, boolean ultimate) {
            if (act() != 0) return;
            long now = level().getGameTime();
            if (!ultimate) {
                if (now < abilityAt) { say(p, frame.ability() + ": " + (abilityAt - now + 19) / 20 + " s", ChatFormatting.YELLOW); return; }
                abilityAt = now + (long) (RECHARGE / DRIVE[tier(2)] * (organ(UraniumKaiju.Species.ARDEVOR) ? 0.7f : 1));
                rammed.clear();
                Input i = p.getLastClientInput();
                Vec3 d = UraniumBosses.dir(getYRot()).scale(axis(i.forward(), i.backward())).add(right().scale(axis(i.right(), i.left())));
                mark = d.lengthSqr() < 0.1 ? UraniumBosses.dir(getYRot()) : d.normalize();
                start(ABILITY);
                return;
            }
            if (resonance < 100) { say(p, frame.ultimate() + ": resonance " + (int) resonance + "%. Trade blows with giants to raise it", ChatFormatting.YELLOW); return; }
            for (int k = 0; k < 2; k++) if (pilot(k == 1) == p) agreed[k] = now;
            for (int k = 0; k < 2; k++) if (now - agreed[k] >= AGREE) {
                say(p, frame.ultimate() + ": waiting for the other pilot", ChatFormatting.AQUA);
                if (pilot(k == 1) instanceof ServerPlayer o) say(o, frame.ultimate() + ": press it now to confirm!", ChatFormatting.GOLD);
                return;
            }
            agreed[0] = agreed[1] = -AGREE;
            resonance = 0;
            start(ULTIMATE);
        }

        /** Vitesse imposee par une capacite, ou null. */
        private @Nullable Vec3 rush(Vec3 fwd, double up) {
            int t = actTicks;
            if (act() == ABILITY) {
                if (frame == Frame.STRIX) { double v = t < STEP_TO ? 2.2 : 0.3; return t <= STEP_TO ? new Vec3(mark.x * v, up - 0.08, mark.z * v) : null; } // freine net a la fin
                if (frame == Frame.ARCTOS) return null;
                if (frame == Frame.EMPUSA) return t < POUNCE || t >= CUT ? null : new Vec3(fwd.x * 1.7, t < POUNCE + 5 ? 0.9 : up - 0.16, fwd.z * 1.7);
                return t >= RAM_FROM && t < RAM_TO ? new Vec3(fwd.x * 0.95, up - 0.08, fwd.z * 0.95) : null;
            }
            if (act() == ULTIMATE && frame == Frame.EMPUSA) return t < STORM_FROM || t >= STORM_TO ? null : new Vec3(fwd.x * 0.4, up - 0.08, fwd.z * 0.4); // le tourbillon avance
            if (act() != ULTIMATE || frame != Frame.STRIX || t < LEAP || t >= IMPACT) return null;
            Vec3 to = mark.subtract(position());
            if (t < 24) return new Vec3(0, 1.9, 0);
            return t < FALL ? to.multiply(1, 0, 1).scale(1.0 / (FALL - t)) : to.scale(1.0 / (IMPACT - t));
        }

        /** Stampede : tete baissee, tout ce qui est devant vole. Un geant arrete la charge, mais il chancelle. */
        private void ram(ServerLevel l, int t, ServerPlayer p, Vec3 d) {
            int color = COLORS[tier(0)];
            if (t == 1) { UraniumBosses.sound(l, eye(), "entity.ravager.roar", 5, 0.5f); UraniumBosses.fx(l, UraniumBosses.LINE, position().add(0, 0.1, 0), getYRot(), 34, frame.w / 2, RAM_FROM, color); }
            if (t < RAM_FROM || t >= RAM_TO) return;
            if (t % 3 == 0) {
                UraniumVfx.play(l, UraniumVfx.DUST, position(), d.scale(-0.3).add(0, 0.2, 0), 5, UraniumVfx.STEEL);
                UraniumBosses.sound(l, position(), "entity.warden.step", 4, 0.6f);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 0.5, 0, 0, 6, 0);
            }
            for (Entity e : targets(l, getBoundingBox().inflate(1.5, 0, 1.5).expandTowards(d.scale(3)), p)) {
                if (e.position().subtract(position()).dot(d) < 0 || !rammed.add(e)) continue;
                boolean giant = e.getBbWidth() >= 4;
                strike(l, p, e, 32 * power(), d.scale(2.6).add(0, 0.7, 0));
                UraniumVfx.play(l, UraniumVfx.HULL, e.getBoundingBox().getCenter(), d.scale(-1), giant ? 4 : 2, UraniumVfx.FIRE);
                UraniumBosses.sound(l, e.position(), "block.anvil.land", 5, 0.35f);
                if (!giant) continue;
                if (e instanceof UraniumKaiju.Kaiju k) k.reel(l);
                UraniumBosses.fx(l, UraniumBosses.RING, position().add(d.scale(frame.w / 2)).add(0, 0.2, 0), 1, 14, 1.6, 12, color);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 2, 0, 0, 18, 0);
                actTicks = RAM_TO;
                return;
            }
        }

        /** Ghost Step : huit ticks d'esquive, puis trois secondes pour placer un coup double. */
        private void step(ServerLevel l, int t) {
            if (t == 1) { UraniumBosses.sound(l, eye(), "entity.enderman.teleport", 4, 0.5f); UraniumBosses.sound(l, eye(), "entity.breeze.wind_burst", 4, 0.5f); }
            if (t <= STEP_TO && t % 2 == 1) for (int y = 1; y < 6; y++) UraniumVfx.play(l, UraniumVfx.STREAM, position().add(0, frame.h * y / 6, 0), mark.scale(-1), 4, 0x6FE8FF);
            if (t == STEP_TO) edgeUntil = l.getGameTime() + 60;
        }

        /** Core Beam : le coeur s'ouvre. Le rayon suit le regard, dans la limite de ce que le buste peut viser. */
        private void coreBeam(ServerLevel l, int t, ServerPlayer p, Vec3 d) {
            int color = COLORS[tier(2)];
            Vec3 from = position().add(0, (frame.torso + frame.arm) / 2 / SCALE, 0).add(d.scale(frame.w * 0.4));
            if (t == 1) { UraniumBosses.sound(l, from, "entity.warden.sonic_charge", 6, 0.6f); UraniumBosses.fx(l, UraniumBosses.IMPLODE, from, 9, 0, 0, BEAM_FROM, color); }
            if (t < BEAM_FROM || t >= BEAM_TO || t % 4 != 0) return;
            Vec3 aim = sight(l, p, 64).subtract(from).normalize();
            if (aim.dot(d) < 0.4) aim = d;
            Vec3 to = l.clip(new ClipContext(from, from.add(aim.scale(64)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getLocation(), line = to.subtract(from);
            UraniumBosses.fx(l, UraniumBosses.BEAM, from, line.x, line.y, line.z, 130 << 8 | 5, color);
            UraniumVfx.play(l, UraniumVfx.BLAST, to, aim.scale(-1), 3, color);
            UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 0.6, 0, 0, 6, 0);
            if (t == BEAM_FROM) UraniumBosses.sound(l, from, "entity.warden.sonic_boom", 6, 0.5f);
            UraniumBosses.sound(l, from, "block.beacon.ambient", 4, 1.6f);
            for (Entity e : targets(l, new AABB(from, to).inflate(12), p)) if (e.getBoundingBox().inflate(1.5).clip(from, to).isPresent()) strike(l, p, e, 16 * power(), aim.scale(0.3));
        }

        /** Falling Star : un bond de trente blocs, puis la chute sur le point vise. */
        private void fallingStar(ServerLevel l, int t, ServerPlayer p) {
            int color = COLORS[tier(2)];
            if (t == 1) UraniumBosses.sound(l, position(), "entity.warden.sonic_charge", 6, 1);
            if (t == LEAP) {
                Vec3 q = sight(l, p, 48);
                mark = new Vec3(q.x, UraniumBosses.ground(l, q.x, Math.min(q.y, getY()) + 2, q.z), q.z);
                UraniumBosses.fx(l, UraniumBosses.CIRCLE, mark.add(0, 0.1, 0), 15, 0, 0, IMPACT - LEAP, color);
                UraniumBosses.fx(l, UraniumBosses.RING, position().add(0, 0.2, 0), 1, 10, 1.4, 12, color);
                UraniumVfx.play(l, UraniumVfx.DUST, position(), new Vec3(0, 0.3, 0), 6, UraniumVfx.STEEL);
                UraniumBosses.sound(l, position(), "entity.breeze.jump", 5, 0.4f);
            }
            if (t > LEAP && t < IMPACT) UraniumVfx.play(l, UraniumVfx.STREAM, position(), t < FALL ? new Vec3(0, -1, 0) : new Vec3(0, 1, 0), 5, color);
            if (t != IMPACT) return;
            setDeltaMovement(Vec3.ZERO);
            blast(l, p, position(), 15, 190 * power(), 1.8);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, position(), 4, 36, 0, 20, color);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, position(), 2, 15, 0, 14, color);
            UraniumBosses.fx(l, UraniumBosses.RING, position().add(0, 0.2, 0), 2, 20, 2, 16, color);
            UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 2.6, 0, 0, 30, 0);
            UraniumVfx.play(l, UraniumVfx.BLAST, position(), new Vec3(0, 1, 0), 7, color);
            UraniumBosses.sound(l, position(), "entity.generic.explode", 6, 0.35f);
        }

        /** Missile Salvo : un missile tous les deux ticks, reparti sur les ennemis devant ; sans ennemi, autour du point vise. Il tombe dix ticks apres son depart. */
        private void missiles(ServerLevel l, int t, ServerPlayer p, Vec3 d) {
            int color = COLORS[tier(0)];
            if (t == 1) { salvo.clear(); UraniumBosses.sound(l, eye(), "block.piston.extend", 5, 0.4f); }
            if (t >= SALVO_FROM && t < SALVO_TO && t % 2 == 0) {
                int n = (t - SALVO_FROM) / 2;
                List<Entity> all = targets(l, getBoundingBox().inflate(56, 24, 56), p);
                all.removeIf(e -> !(e instanceof Enemy) || e.position().subtract(position()).normalize().dot(d) < 0.3);
                all.sort(java.util.Comparator.comparingDouble(this::distanceToSqr));
                Vec3 q = all.isEmpty() ? sight(l, p, 56) : all.get(n % Math.min(8, all.size())).position();
                if (all.isEmpty() || n % 4 == 3) q = q.add(random.nextGaussian() * 3, 0, random.nextGaussian() * 3);
                salvo.add(new Vec3(q.x, UraniumBosses.ground(l, q.x, q.y + 2, q.z), q.z));
                Vec3 pod = position().add(0, frame.h, 0).add(right().scale((n % 2 == 0 ? 1 : -1) * 3.1)).add(d.scale(-1));
                UraniumVfx.play(l, UraniumVfx.MUZZLE, pod, d.add(0, 1, 0).normalize(), 2, color);
                UraniumVfx.play(l, UraniumVfx.STREAM, pod, d.scale(0.6).add(0, 1, 0), 3, color);
                UraniumBosses.sound(l, pod, "entity.firework_rocket.launch", 4, 0.5f);
            }
            int i = (t - SALVO_FROM - 8) / 2;
            if (t < SALVO_FROM + 8 || t % 2 != 0 || i >= salvo.size()) return;
            Vec3 q = salvo.get(i);
            UraniumBosses.fx(l, UraniumBosses.BEAM, q.add(0, 22, 0), 0, -22, 0, 30 << 8 | 4, color);
            UraniumVfx.play(l, UraniumVfx.BLAST, q, new Vec3(0, 1, 0), 2.8, color);
            UraniumBosses.sound(l, q, "entity.generic.explode", 3, 0.9f);
            blast(l, p, q, 4, 5 * power(), 0.5);
        }

        /** Bastion : huit secondes de dome. Le reste se passe dans systems. */
        private void bastion(ServerLevel l, int t) {
            if (t == 1) { UraniumBosses.sound(l, eye(), "entity.warden.sonic_charge", 6, 0.5f); UraniumBosses.fx(l, UraniumBosses.IMPLODE, position().add(0, frame.h / 2, 0), DOME, 0, 0, 14, COLORS[tier(1)]); }
            if (t != 14) return;
            domeUntil = l.getGameTime() + DOME_TIME;
            soaked = 0;
            UraniumBosses.fx(l, UraniumBosses.SPHERE, position().add(0, 1, 0), 2, DOME, 0, 12, COLORS[tier(1)]);
            UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 1.5, 0, 0, 16, 0);
            UraniumBosses.sound(l, position(), "block.beacon.power_select", 6, 0.5f);
        }

        /** Pounce : un bond en avant ; la premiere cible atteinte, ou la fin du bond, declenche l'entaille. */
        private void pounce(ServerLevel l, int t, ServerPlayer p, Vec3 d) {
            if (t == 1) UraniumBosses.sound(l, eye(), "entity.phantom.swoop", 5, 0.5f);
            if (t == POUNCE) { UraniumBosses.sound(l, position(), "entity.breeze.jump", 5, 0.5f); UraniumVfx.play(l, UraniumVfx.DUST, position(), d.scale(-0.3).add(0, 0.2, 0), 5, UraniumVfx.STEEL); }
            if (t > POUNCE && t < CUT && !targets(l, getBoundingBox().inflate(1, 0, 1).expandTowards(d.scale(5)), p).stream().filter(e -> e.getBbWidth() >= 2 && e.position().subtract(position()).dot(d) > 0).toList().isEmpty()) t = actTicks = CUT;
            if (t != CUT) return;
            setDeltaMovement(getDeltaMovement().multiply(0.2, 1, 0.2));
            float edge = edge(l);
            double far = frame.w / 2 + 12;
            for (Entity e : targets(l, getBoundingBox().inflate(far, 2, far), p)) {
                Vec3 to = e.position().subtract(position()).multiply(1, 0, 1);
                if (to.length() > far + e.getBbWidth() / 2 || to.lengthSqr() > 4 && to.normalize().dot(d) < 0.2) continue;
                strike(l, p, e, 56 * power() * edge, d.scale(0.8).add(0, 0.5, 0));
                UraniumVfx.play(l, UraniumVfx.HULL, e.getBoundingBox().getCenter(), d.scale(-1), 3, UraniumVfx.FIRE);
            }
            UraniumBosses.fx(l, UraniumBosses.SECTOR, position().add(0, 0.1, 0), getYRot(), 75, far, 8, COLORS[tier(0)]);
            UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 1.2, 0, 0, 10, 0);
            UraniumBosses.sound(l, position(), "entity.player.attack.sweep", 6, 0.4f);
        }

        /** Reaping Storm : douze tours de faux. Chaque cible touchee rend un peu de coque, trois au plus par tour. */
        private void reap(ServerLevel l, int t, ServerPlayer p) {
            int color = COLORS[tier(0)];
            if (t == 1) { UraniumBosses.sound(l, eye(), "entity.warden.sonic_charge", 6, 1.4f); UraniumBosses.fx(l, UraniumBosses.CIRCLE, position().add(0, 0.1, 0), 15, 0, 0, STORM_FROM, color); }
            if (t < STORM_FROM || t >= STORM_TO || (t - STORM_FROM) % 4 != 0) return;
            int hit = 0;
            for (Entity e : targets(l, getBoundingBox().inflate(13, 1, 13), p)) {
                Vec3 to = e.position().subtract(position()).multiply(1, 0, 1);
                if (to.length() > 15 + e.getBbWidth() / 2) continue;
                strike(l, p, e, 17 * power(), to.normalize().scale(-0.15));
                UraniumVfx.play(l, UraniumVfx.HULL, e.getBoundingBox().getCenter(), to.normalize(), 2, UraniumVfx.FIRE);
                hit++;
            }
            entityData.set(HP, Math.min(maxHealth(), health() + maxHealth() * 0.005f * Math.min(3, hit)));
            UraniumBosses.fx(l, UraniumBosses.SECTOR, position().add(0, 0.1, 0), getYRot() + t * 31, 70, 15, 6, color);
            UraniumBosses.fx(l, UraniumBosses.RING, position().add(0, 7 + t % 3 * 3, 0), 6, 15, 0.6, 6, color);
            UraniumBosses.sound(l, position(), "entity.player.attack.sweep", 5, 0.5f + t * 0.008f);
        }

        /** Canon d'epaule : chacun le sien ; avec un copilote robot, le joueur tire des deux, l'un apres l'autre. */
        private void guns(ServerPlayer p) {
            if (!(level() instanceof ServerLevel l)) return;
            if (tier(0) == 0) { say(p, "No shoulder guns: install colossus weapons first", ChatFormatting.YELLOW); return; }
            if (is(BLADES)) { say(p, "Arm blades are out: put them away to fire", ChatFormatting.YELLOW); return; }
            long now = l.getGameTime();
            for (int k = 0; k < 2; k++) {
                if (pilot(k == 1) != p || now < gunAt[k]) continue;
                gunAt[k] = now + 30;
                if (pilot(k == 0) == p) gunAt[1 - k] = Math.max(gunAt[1 - k], now + 8);
                fired ^= 1 << k;
                shells.add(new Shell(p, k == 1));
                return;
            }
        }

        /** Bouche du canon : le tube pivote avec le regard du pilote, dans les memes limites que le modele. */
        private Vec3 muzzle(ServerPlayer p, boolean right) {
            return position().add(0, (frame.gunY + 0.4) / SCALE, 0).add(right().scale((right ? 1 : -1) * frame.gunX / SCALE)).add(Vec3.directionFromRotation(0, getYRot()).scale(-frame.gunZ / SCALE))
                .add(Vec3.directionFromRotation(Mth.clamp(p.getXRot(), -50, 40), getYRot()).scale(frame.gun.length / SCALE));
        }

        /** Un tir, tick par tick : charge, depart, vol, impact. Rend vrai quand il est fini. */
        private boolean shell(ServerLevel l, Shell s) {
            Gun g = frame.gun;
            String fx = "boss/colossus/" + g.name().toLowerCase(Locale.ROOT) + "/";
            int color = COLORS[tier(0)], t = s.age++;
            if (t <= CHARGE && (pilot(s.right) != s.by || tier(0) == 0)) return true;
            if (t < CHARGE) {
                Vec3 at = muzzle(s.by, s.right);
                if (t == 0) UraniumBosses.sound(l, at, g == Gun.NEEDLE ? "block.respawn_anchor.charge" : g == Gun.MORTAR ? "block.piston.contract" : "item.firecharge.use", 4, g == Gun.NEEDLE ? 1.7f : 0.5f);
                if (t % 2 == 0) UraniumVfx.fx(l, fx + "charge", at, s.by.getLookAngle(), 1.3, color);
                return false;
            }
            if (t == CHARGE) {
                s.from = muzzle(s.by, s.right);
                s.to = sight(l, s.by, 96);
                for (Entity e : targets(l, new AABB(s.to, s.to).inflate(0.6), s.by)) { s.prey = e; s.off = s.to.subtract(e.position()); break; }
                Vec3 line = s.to.subtract(s.from);
                s.time = g.speed == 0 ? 0 : Math.max(1, Mth.ceil(line.length() / g.speed));
                UraniumVfx.fx(l, fx + "fire", s.from, line.normalize(), 1.6, color);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 0.5, 0, 0, 6, 0);
                UraniumBosses.sound(l, s.from, "entity.generic.explode", 5, g == Gun.NEEDLE ? 1.5f : 0.7f);
                UraniumBosses.sound(l, s.from, g == Gun.NEEDLE ? "entity.warden.sonic_boom" : g == Gun.MORTAR ? "entity.firework_rocket.large_blast" : "entity.ghast.shoot", 5, g == Gun.NEEDLE ? 1.3f : 0.5f);
                if (g == Gun.NEEDLE) { UraniumBosses.fx(l, UraniumBosses.BEAM, s.from, line.x, line.y, line.z, 110 << 8 | 9, color); UraniumVfx.fx(l, fx + "fly", s.from, line, 1.4, color); }
            }
            if (s.prey != null && s.prey.isAlive()) s.to = s.prey.position().add(s.off); // le tir suit sa cible : viser juste touche, comme avant
            int fly = t - CHARGE;
            if (fly < s.time) {
                Vec3 at = s.at(fly, g.arc);
                UraniumVfx.fx(l, fx + "fly", at, s.at(fly + 1, g.arc).subtract(at), 1.5, color);
                return false;
            }
            UraniumVfx.fx(l, fx + "hit", s.to, s.from.subtract(s.to).normalize(), 1.8, color);
            UraniumBosses.fx(l, UraniumBosses.SHAKE, s.to, 0.4, 0, 0, 6, 0);
            UraniumBosses.sound(l, s.to, "entity.generic.explode", 5, g == Gun.NEEDLE ? 1.2f : 0.6f);
            UraniumBosses.sound(l, s.to, g == Gun.NEEDLE ? "entity.lightning_bolt.impact" : g == Gun.MORTAR ? "item.mace.smash_ground_heavy" : "block.lava.extinguish", 4, 0.7f);
            blast(l, s.by, s.to, 3, 10 * power(), 0.4);
            return true;
        }

        // -------------------------------------------------------------- images (client)
        private void images() {
            if (seenAct != entityData.get(ACT) >> 3) { fromAct = lastAct; fromForm = seenAct % 3; fromTicks = actTicks + 1; seenAct = entityData.get(ACT) >> 3; actTicks = 0; } else actTicks++;
            lastAct = act();
            if (seenFit != entityData.get(FIT)) { seenFit = entityData.get(FIT); fitTicks = 0; } else fitTicks++;
            boolean first = restO < 0, held = dock() == HELD || dock() >= STORED;
            restO = rest; liftO = lift;
            rest = first ? held ? 1 : 0 : Mth.clamp(rest + (held ? 0.06f : -0.06f), 0, 1);
            lift = first ? dock() == STORED ? 1 : 0 : Mth.clamp(lift + (dock() == STORED ? 1f : -1f) / LIFT, 0, 1);
            if (first) { restO = rest; liftO = lift; }
            strideO = stride; ampO = amp; bendO = bend; guardO = guard; bladeO = blade;
            guard = Mth.clamp(guard + (is(GUARD) ? 0.2f : -0.2f), 0, 1);
            blade = Mth.clamp(blade + (is(BLADES) || frame == Frame.EMPUSA && act() >= ABILITY ? 0.16f : -0.12f), 0, 1); // les faux sortent pour ses capacites
            float to = entityData.get(STRIDE);
            boolean walk = Math.abs(to - stride) > 0.02f;
            stride = Math.abs(to - stride) > 8 ? to : Mth.lerp(0.4f, stride, to);
            amp = Mth.lerp(0.15f, amp, walk && onGround() ? 1 : 0);
            if (aloft && onGround()) bend = 1;
            aloft = !onGround();
            int f = entityData.get(GUNS) >> 2, was = seenFired < 0 ? f : seenFired;
            gunTicksL = ((f ^ was) & 1) != 0 ? 0 : Math.min(99, gunTicksL + 1);
            gunTicksR = ((f ^ was) & 2) != 0 ? 0 : Math.min(99, gunTicksR + 1);
            seenFired = f;
            bend = Mth.lerp(0.18f, bend, aloft ? getY() > yo ? 0.1f : 0.45f : 0);
        }
    }

    // ================================================================== client : dessin, ecran, vues
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        private Client() {}

        record Bone(String name, ModelPart part, List<Bone> kids) {}

        /** Meme fichier que les vehicules (voir UraniumVehicles.Client.Rig), mais des os commandes par leur nom. */
        static final class Rig {
            final Identifier texture;
            final Map<String, float[]> meshes;
            final Map<String, Bone> all = new HashMap<>();
            final Bone hull;

            Rig(String mesh) {
                com.google.gson.JsonObject o;
                try (var in = Minecraft.getInstance().getResourceManager().openAsReader(id("vehicle_meshes/" + mesh + ".json"))) { o = com.google.gson.JsonParser.parseReader(in).getAsJsonObject(); } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
                texture = id("textures/entities/engins_" + o.get("paint").getAsString() + ".png");
                meshes = MeshFile.read("vehicle_meshes/" + mesh);
                var bones = o.getAsJsonObject("bones");
                for (String n : bones.keySet()) {
                    var b = bones.getAsJsonArray(n);
                    String up = b.get(0).getAsString();
                    var p = up.isEmpty() ? null : bones.getAsJsonArray(up);
                    float[] at = new float[3];
                    for (int i = 0; i < 3; i++) at[i] = b.get(i + 1).getAsFloat() - (p == null ? 0 : p.get(i + 1).getAsFloat());
                    ModelPart part = new ModelPart(List.of(), Map.of());
                    part.setInitialPose(PartPose.offset(-at[0], (p == null ? 24 : 0) - at[1], at[2]));
                    part.resetPose();
                    all.put(n, new Bone(n, part, new ArrayList<>()));
                }
                for (String n : bones.keySet()) { String up = bones.getAsJsonArray(n).get(0).getAsString(); if (!up.isEmpty()) all.get(up).kids.add(all.get(n)); } // le fichier peut citer un os avant son parent
                hull = all.get("hull");
            }

            void reset() { all.values().forEach(b -> { b.part.resetPose(); b.part.visible = true; }); }
            ModelPart get(String n) { return all.get(n).part; }
            void shift(String n, Vec3 d) { ModelPart p = get(n); p.x -= (float) d.x; p.y -= (float) d.y; p.z += (float) d.z; }
        }

        static final Map<String, Rig> RIGS = new HashMap<>();
        /** Les ressources ont ete rechargees : relire ce maillage. */
        static void forget(String mesh) { RIGS.remove(mesh); }
        static Rig rig(String mesh) { return RIGS.computeIfAbsent(mesh, Rig::new); }

        /** Comment dessiner : couleurs des plaques et des armes, tete ouverte (vue de l'interieur). */
        /** plate : teinte des objets plate_ (copilote), et couleur du metal pour les lueurs du blindage mk. mk : blindage monte, 0 a 5. */
        record Look(int light, boolean lit, int plate, int arms, boolean noHead, boolean cabin, float share, int mk) {
            Look(int light, boolean lit, int plate, int arms, boolean noHead, boolean cabin, float share) { this(light, lit, plate, arms, noHead, cabin, share, 0); }
        }

        static void draw(Rig r, Bone b, Look k, PoseStack pose, SubmitNodeCollector out) {
            if (!b.part.visible) return;
            pose.pushPose();
            b.part.translateAndRotate(pose);
            RenderType solid = RenderTypes.entityCutout(r.texture), shine = RenderTypes.eyes(r.texture);
            boolean head = b.name.equals("head");
            if (!head || !k.noHead) {
                part(r, b.name, k, pose, out, solid, shine, -1);
                if (k.plate != 0) part(r, "plate_" + b.name, k, pose, out, solid, shine, k.plate);
                if (k.mk > 0) part(r, "mk" + k.mk + "_" + b.name, k, pose, out, solid, shine, -1);
            }
            if (k.cabin) part(r, "cabin_" + b.name, k, pose, out, solid, shine, -1);
            for (Bone c : b.kids) draw(r, c, k, pose, out);
            pose.popPose();
        }

        private static void part(Rig r, String name, Look k, PoseStack pose, SubmitNodeCollector out, RenderType solid, RenderType shine, int color) {
            int metal = name.startsWith("gun_") || name.startsWith("hand_") || name.startsWith("blade_") ? k.arms : name.startsWith("mk") ? k.plate : -1;
            MeshFile.draw(r.meshes.get(name), k.share, solid, pose, out, k.light, OverlayTexture.NO_OVERLAY, color);
            for (String g : new String[]{"glow_", "lamp_"}) {
                float[] mesh = r.meshes.get(g + name);
                int c = g.equals("lamp_") ? metal : -1;
                MeshFile.draw(mesh, k.share, solid, pose, out, k.light, OverlayTexture.NO_OVERLAY, c);
                if (k.lit) MeshFile.draw(mesh, k.share, shine, pose, out, k.light, OverlayTexture.NO_OVERLAY, c);
            }
        }

        static float share(double d) { return d < 3600 ? 1 : d < 16000 ? 0.6f : 0.35f; }
        private static int opaque(int c) { return 0xFF000000 | c; }

        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            TYPES.forEach((f, t) -> e.registerEntityRenderer(t, c -> new Draw(c, f)));
            e.registerBlockEntityRenderer(UraniumModBlockEntities.COLOSSUS_BAY.get(), c -> { RIGS.remove("colossus_gantry"); return new Gantry(); });
            e.registerBlockEntityRenderer(UraniumModBlockEntities.COLOSSUS_HANGAR.get(), c -> { RIGS.remove("colossus_hangar"); return new Hangar(); });
        }

        // -------------------------------------------------------------- le colosse
        static final class State extends EntityRenderState { Frame frame; int parts, fit, act, plate, arms, mk; float yaw, hurt, damage, ph, amp, bend, t, k, head, gunL, gunR; int dir, form, fromAct, fromForm; float fromT; boolean inside, cabin, guns, lit; float awake, sink, guard, blade, kickL, kickR; boolean linked; }

        /** Images cles : temps, valeur, temps, valeur... */
        static float keys(float t, float... k) {
            if (t <= k[0]) return k[1];
            for (int i = 2; i < k.length; i += 2) if (t < k[i]) return Mth.lerp((float) ease((t - k[i - 2]) / (k[i] - k[i - 2])), k[i - 1], k[i + 1]);
            return k[k.length - 1];
        }

        /** Recul d'un canon : il se tasse pendant la charge, part d'un coup, revient lentement. */
        static float kick(float t) { return keys(t, 0, 0, CHARGE - 1, 0.25f, CHARGE, 0.2f, CHARGE + 1.5f, 1, CHARGE + 6, 0.7f, CHARGE + 18, 0); }

        static final class Draw extends EntityRenderer<Colossus, State> {
            private final Frame frame;
            Draw(EntityRendererProvider.Context c, Frame f) { super(c); frame = f; RIGS.remove(f.mesh()); shadowRadius = f.w * 0.5f; }

            @Override public State createRenderState() { return new State(); }
            @Override protected AABB getBoundingBoxForCulling(Colossus v) { return v.getBoundingBox().inflate(v.fit() != 0 ? 20 : 9, 6, v.fit() != 0 ? 20 : 9); }

            @Override
            public void extractRenderState(Colossus v, State s, float t) {
                super.extractRenderState(v, s, t);
                Minecraft m = Minecraft.getInstance();
                s.frame = frame;
                s.parts = v.parts();
                s.fit = v.fit();
                s.k = v.k(t);
                s.awake = 1 - Mth.lerp(t, Math.max(0, v.restO), v.rest);
                s.sink = Math.min(1, Mth.lerp(t, v.liftO, v.lift) / 0.8f);
                s.yaw = v.getYRot(t);
                s.hurt = v.getHurtTime() - t;
                s.damage = Math.max(0, v.getDamage() - t);
                s.dir = v.getHurtDir();
                s.ph = Mth.lerp(t, v.strideO, v.stride) / frame.cycle() * Mth.TWO_PI;
                s.amp = Mth.lerp(t, v.ampO, v.amp);
                s.bend = Mth.lerp(t, v.bendO, v.bend);
                s.guard = Mth.lerp(t, v.guardO, v.guard);
                s.blade = Mth.lerp(t, v.bladeO, v.blade);
                s.act = v.act();
                s.t = v.actTicks + t;
                s.form = v.form();
                s.fromAct = v.fromAct;
                s.fromForm = v.fromForm;
                s.fromT = v.fromTicks;
                s.mk = v.tier(1);
            s.plate = s.mk == 0 ? 0 : opaque(COLORS[s.mk]);
                s.arms = v.tier(0) == 0 ? -1 : opaque(COLORS[v.tier(0)]);
                s.guns = v.tier(0) > 0;
                s.kickL = kick(v.gunTicksL + t);
                s.kickR = kick(v.gunTicksR + t);
                s.linked = v.linked();
                s.lit = v.complete();
                Entity a = v.seat(false), b = v.seat(true);
                s.gunL = a instanceof UraniumCopilot.Copilot && b != null ? b.getXRot(t) : a == null ? 0 : a.getXRot(t);
                s.gunR = b instanceof UraniumCopilot.Copilot && a != null ? a.getXRot(t) : b == null ? 0 : b.getXRot(t);
                Entity e = a instanceof Player ? a : b;
                s.head = e == null || !v.linked() ? 0 : Mth.clamp(Mth.wrapDegrees(e.getYRot(t) - s.yaw), -25, 25);
                s.inside = inside(v);
                s.cabin = s.inside && view == COCKPIT;
            }

            /** Un geste part de la pose du precedent : trois ticks de fondu, sinon un enchainement saute d'une pose a l'autre. */
            private static void pose(Rig r, State s) {
                float in = s.act == 0 ? 1 : s.t / 3;
                if (in >= 1) { body(r, s); return; }
                int act = s.act, form = s.form;
                float t = s.t;
                s.act = s.fromAct;
                s.form = s.fromForm;
                s.t = s.fromT;
                body(r, s);
                Map<ModelPart, float[]> was = new HashMap<>();
                r.all.values().forEach(b -> { ModelPart p = b.part; was.put(p, new float[]{p.x, p.y, p.z, p.xRot, p.yRot, p.zRot}); });
                s.act = act;
                s.form = form;
                s.t = t;
                body(r, s);
                float k = (float) ease(in);
                was.forEach((p, o) -> {
                    p.x = Mth.lerp(k, o[0], p.x);
                    p.y = Mth.lerp(k, o[1], p.y);
                    p.z = Mth.lerp(k, o[2], p.z);
                    p.xRot = Mth.lerp(k, o[3], p.xRot);
                    p.yRot = Mth.lerp(k, o[4], p.yRot);
                    p.zRot = Mth.lerp(k, o[5], p.zRot);
                });
            }

            /** Repos, arme, frappe : trois poses melangees. */
            private static float mix(float rest, float w, float wind, float s, float hit) { return rest * (1 - w - s) + wind * w + hit * s; }

            private static void body(Rig r, State s) {
                r.reset();
                Frame f = s.frame;
                boolean still = s.fit != 0 || s.parts != ALL;
                r.get("gun_l").visible = r.get("gun_r").visible = s.guns;
                for (String g : new String[]{"blade_l", "blade_r"}) { ModelPart q = r.get(g); q.visible = s.blade > 0.02f; q.yScale = Math.max(0.01f, s.blade); } // elles glissent hors de l'avant-bras
                int shown = s.parts | s.fit;
                r.get("pelvis").visible = (shown & TORSO) != 0;
                r.get("head").visible = (shown & HEAD) != 0;
                r.get("arm_l").visible = (shown & LEFT_ARM) != 0;
                r.get("arm_r").visible = (shown & RIGHT_ARM) != 0;
                r.get("leg_l").visible = r.get("leg_r").visible = (shown & LEGS) != 0;
                if (s.fit == ARMS) for (String g : new String[]{"gun_l", "gun_r"}) { ModelPart q = r.get(g); q.xScale = q.yScale = q.zScale = Math.max(0.01f, s.k); } // changement d'armes
                for (int bit = 1; bit < ALL; bit <<= 1) if ((s.fit & bit) != 0) {
                    Vec3 d = offset(f, bit, s.k);
                    if (bit == LEGS) { r.shift("leg_l", d); r.shift("leg_r", d); }
                    else r.shift(bit == TORSO ? "pelvis" : bit == HEAD ? "head" : bit == LEFT_ARM ? "arm_l" : "arm_r", d);
                }
                if (still) return;

                ModelPart torso = r.get("torso"), pelvis = r.get("pelvis"), al = r.get("arm_l"), ar = r.get("arm_r"), fl = r.get("fore_l"), fr = r.get("fore_r");
                float cos = Mth.cos(s.ph), sin = Mth.sin(s.ph), a = 0.42f * s.amp, crouch = Math.max(0.5f * s.bend, 0);
                leg(r, "r", a * cos, Math.max(0, 0.75f * s.amp * sin), crouch);
                leg(r, "l", -a * cos, Math.max(0, -0.75f * s.amp * sin), crouch);
                float idle = 0.03f * Mth.sin(s.ageInTicks * 0.05f) * s.awake; // dans les pinces : droit et immobile, comme pendant le montage
                ar.xRot = -0.45f * a / 0.42f * cos + idle;
                al.xRot = 0.45f * a / 0.42f * cos - idle;
                ar.zRot = 0.06f * s.awake;
                al.zRot = -0.06f * s.awake;
                fr.xRot = fl.xRot = (-0.3f - 0.15f * s.amp) * s.awake;
                float twist = 0, lean = 0.05f * s.amp;
                float step = 0, dip = 0; // pas en avant et descente du bassin, en unites du modele
                if (s.act == Colossus.PUNCH_RIGHT || s.act == Colossus.PUNCH_LEFT) {
                    boolean right = s.act == Colossus.PUNCH_RIGHT;
                    int k = right ? 1 : -1;
                    ModelPart arm = right ? ar : al, fore = right ? fr : fl, off = right ? al : ar, offFore = right ? fl : fr;
                    // arme en 4 ticks, part en accelerant, touche a PUNCH_HIT, rebondit, revient
                    float go = Mth.clamp((s.t - 4) / (Colossus.PUNCH_HIT - 4), 0, 1), back = 1 - (float) ease(Mth.clamp((s.t - 12) / (Colossus.PUNCH_TIME - 12), 0, 1));
                    float jolt = s.t > Colossus.PUNCH_HIT && s.t < 12 ? 0.07f * Mth.sin((s.t - Colossus.PUNCH_HIT) * Mth.PI / 4) : 0;
                    float hips = (go * go - jolt) * back, hit = (go * go * go - jolt) * back, ready = (float) ease(Mth.clamp(s.t / 4, 0, 1));
                    float w = ready * (1 - go * go), wf = ready * (1 - go * go * go); // l'epaule part avant le coude
                    if (s.inside) { // vu de la tete, le buste ne tourne pas et le poing doit entrer dans l'image
                        switch (s.form) {
                            case Colossus.HOOK -> { arm.xRot = mix(arm.xRot, w, -1.7f, hips, -2); arm.yRot = k * mix(0, w, 0.9f, hips, -0.95f); fore.xRot = mix(fore.xRot, wf, -0.9f, hit, -0.4f); }
                            case Colossus.UPPERCUT -> { arm.xRot = mix(arm.xRot, w, -0.7f, hips, -2.55f); arm.yRot = k * mix(0, w, -0.1f, hips, -0.4f); fore.xRot = mix(fore.xRot, wf, -1.7f, hit, -0.35f); }
                            default -> { arm.xRot = mix(arm.xRot, w, 0.2f, hips, -2); arm.yRot = k * mix(0, w, 0.1f, hips, -0.43f); fore.xRot = mix(fore.xRot, wf, -2, hit, -0.05f); }
                        }
                    } else {
                        float stride = 0;
                        switch (s.form) {
                            case Colossus.HOOK -> { // le bras s'ouvre a l'horizontale, le buste fait tout le chemin
                                arm.xRot = mix(arm.xRot, w, 0.25f, hips, -0.25f);
                                arm.zRot = mix(arm.zRot, w, k * 0.95f, hips, k * 1.3f);
                                fore.xRot = mix(fore.xRot, wf, -1.2f, hit, -1.45f);
                                twist = k * mix(0, w, 0.85f, hips, -1);
                                lean = mix(lean, w, 0.05f, hips, 0.2f);
                                stride = 0.8f;
                            }
                            case Colossus.UPPERCUT -> { // ramasse sous la cible, puis tout le corps se deplie
                                arm.xRot = mix(arm.xRot, w, 0.5f, hips, -2.35f);
                                arm.yRot = k * mix(0, w, 0, hips, 0.35f);
                                fore.xRot = mix(fore.xRot, wf, -1.5f, hit, -0.7f);
                                twist = k * mix(0, w, 0.6f, hips, -0.5f);
                                lean = mix(lean, w, 0.42f, hips, -0.1f);
                                crouch = Math.max(crouch, 0.62f * w);
                                stride = 0.55f;
                            }
                            default -> { // direct : le coude recule, l'epaule passe devant ; le bras compense la rotation du buste pour rester droit devant
                                arm.xRot = mix(arm.xRot, w, 0.85f, hips, -1.68f);
                                arm.yRot = k * mix(0, w, 0.1f, hips, 0.62f);
                                fore.xRot = mix(fore.xRot, wf, -2.05f, hit, -0.03f);
                                twist = k * mix(0, w, 0.6f, hips, -0.78f);
                                lean = mix(lean, w, -0.06f, hips, 0.26f);
                                stride = 1;
                            }
                        }
                        // l'autre bras garde le buste, puis recule d'autant
                        off.xRot = mix(off.xRot, w, -0.95f, hips, 0.3f);
                        off.yRot = k * mix(0, w, 0.35f, hips, 0.1f);
                        offFore.xRot = mix(offFore.xRot, w, -1.8f, hips, -1.9f);
                        // un pas : le pied oppose avance, l'autre pousse. En marche, les jambes gardent leur cadence
                        float still2 = 1 - s.amp, foot = 0.27f * stride * hips * still2, up = (s.t < 10 ? 0.55f * Mth.sin(go * Mth.PI) : 0.4f * Mth.sin((1 - back) * Mth.PI)) * stride * still2;
                        if (still2 > 0.05f) {
                            float cr = Math.max(crouch, 0.12f * hips);
                            leg(r, right ? "l" : "r", -foot, up, cr);
                            leg(r, right ? "r" : "l", foot, 0, cr);
                            crouch = cr;
                            step = f.leg * Mth.sin(foot);
                            dip = f.leg * (1 - Mth.cos(foot));
                        }
                    }
                }
                if (s.act == Colossus.SLAM) { // se dresse, poings joints au-dessus de la tete, puis s'abat d'un bloc
                    float end = Colossus.SLAM_TIME, hit = Colossus.SLAM_HIT, go = Mth.clamp((s.t - 10) / (hit - 10), 0, 1), back = 1 - (float) ease(Mth.clamp((s.t - 21) / (end - 21), 0, 1));
                    float jolt = s.t > hit && s.t < hit + 5 ? 0.08f * Mth.sin((s.t - hit) * Mth.PI / 5) : 0;
                    float down = (go * go * go - jolt) * back, w = (float) ease(Mth.clamp(s.t / 9, 0, 1)) * (1 - go * go * go), sink = s.inside ? 0.85f : 1;
                    ar.xRot = al.xRot = mix(0, w, -2.9f, down, -0.2f - 1.15f * sink);
                    ar.yRot = -0.34f * (w + down);
                    al.yRot = 0.34f * (w + down);
                    fr.xRot = fl.xRot = mix(-0.3f, w, -0.85f, down, -0.06f);
                    lean = mix(0, w, -0.24f, down, 1);
                    crouch = mix(0, Mth.sin(Math.min(s.t / 9, 1) * Mth.PI) * 0.5f, 0.6f, down, 0.85f); // il prend son elan avant de se dresser
                    leg(r, "r", 0, 0, crouch);
                    leg(r, "l", 0, 0, crouch);
                }
                if (s.act >= Colossus.ABILITY) {
                    boolean ultimate = s.act == Colossus.ULTIMATE;
                    float end = Colossus.time(s.act, f), hold = keys(s.t, 0, 0, Math.min(8, end * 0.3f), 1, end - 8, 1, end, 0);
                    if (f == Frame.AUROCHS && !ultimate) { // cornes en avant, coudes au corps
                        lean = 0.6f * hold;
                        ar.xRot = Mth.lerp(hold, ar.xRot, 0.5f);
                        al.xRot = Mth.lerp(hold, al.xRot, 0.5f);
                        fr.xRot = fl.xRot = Mth.lerp(hold, fr.xRot, -1.5f);
                    } else if (f == Frame.ARCTOS) { // missiles : buste penche, poings aux hanches ; dome : campe, bras ecartes
                        lean = (ultimate ? -0.08f : 0.38f) * hold;
                        ar.zRot += (ultimate ? 0.95f : 0.25f) * hold;
                        al.zRot -= (ultimate ? 0.95f : 0.25f) * hold;
                        ar.xRot = al.xRot = (ultimate ? -0.3f : 0.45f) * hold;
                        fr.xRot = fl.xRot = -0.3f - (ultimate ? 0.9f : 0.5f) * hold;
                        crouch = 0.38f * hold;
                        leg(r, "r", 0, 0, crouch);
                        leg(r, "l", 0, 0, crouch);
                    } else if (f == Frame.EMPUSA && !ultimate) { // ramassee, faux levees, puis croisees vers le bas
                        float up = keys(s.t, 0, 0, 7, 1, 20, 1, 24, 0), cut = keys(s.t, 20, 0, 24, 1, 28, 1, 34, 0);
                        crouch = keys(s.t, 0, 0, 6, 0.6f, 10, 0.1f, 22, 0.25f, 26, 0.55f, 34, 0);
                        leg(r, "r", 0, 0, crouch);
                        leg(r, "l", 0, 0, crouch);
                        lean = 0.3f * up + 0.55f * cut;
                        ar.xRot = al.xRot = -2.5f * up - 1.1f * cut;
                        ar.zRot += 0.35f * up - 0.1f * cut;
                        al.zRot -= 0.35f * up - 0.1f * cut;
                        ar.yRot = -0.5f * cut;
                        al.yRot = 0.5f * cut;
                        fr.xRot = fl.xRot = -0.5f * up - 0.1f;
                    } else if (f == Frame.EMPUSA) { // bras a l'horizontale, buste en toupie
                        ar.zRot += 1.35f * hold;
                        al.zRot -= 1.35f * hold;
                        fr.xRot = fl.xRot = -0.1f;
                        crouch = 0.3f * hold;
                        leg(r, "r", 0, 0, crouch);
                        leg(r, "l", 0, 0, crouch);
                        twist = s.inside ? 0 : Mth.TWO_PI * 6 * (float) ease((s.t - 6) / (end - 14));
                    } else if (f == Frame.AUROCHS) { // buste offert, bras ouverts
                        lean = -0.12f * hold;
                        ar.zRot += 0.7f * hold;
                        al.zRot -= 0.7f * hold;
                        ar.xRot = al.xRot = 0.35f * hold;
                        crouch = 0.22f * hold;
                        leg(r, "r", 0, 0, crouch);
                        leg(r, "l", 0, 0, crouch);
                    } else if (!ultimate) { // penche, bras en arriere
                        lean = 0.45f * hold;
                        ar.xRot = al.xRot = 1.1f * hold;
                        ar.zRot += 0.35f * hold;
                        al.zRot -= 0.35f * hold;
                    } else { // ramasse, ailes ouvertes en montant, poings joints en tombant
                        float wing = keys(s.t, 8, 0, 14, 1, 30, 1, 35, 0), fall = keys(s.t, 30, 0, 36, 1, 50, 1, 60, 0);
                        crouch = keys(s.t, 0, 0, 7, 0.7f, 11, 0.05f, 40, 0.2f, 43, 0.8f, 50, 0.8f, 60, 0);
                        leg(r, "r", 0, 0, crouch);
                        leg(r, "l", 0, 0, crouch);
                        ar.zRot += 1.3f * wing;
                        al.zRot -= 1.3f * wing;
                        ar.xRot = al.xRot = -1.2f * fall;
                        lean = 0.35f * fall;
                    }
                }
                if (s.guard > 0 && s.act == 0) { // avant-bras croises devant le buste
                    float k = (float) ease(s.guard);
                    ar.xRot = Mth.lerp(k, ar.xRot, -1);
                    al.xRot = Mth.lerp(k, al.xRot, -1);
                    ar.yRot = Mth.lerp(k, ar.yRot, -0.55f);
                    al.yRot = Mth.lerp(k, al.yRot, 0.55f);
                    fr.xRot = Mth.lerp(k, fr.xRot, -1.45f);
                    fl.xRot = Mth.lerp(k, fl.xRot, -1.45f);
                    if (s.amp < 0.1f) { crouch = Math.max(crouch, 0.25f * k); leg(r, "r", 0, 0, crouch); leg(r, "l", 0, 0, crouch); }
                }
                r.get("gun_l").xRot = Mth.clamp(s.gunL, -50, 40) * Mth.DEG_TO_RAD * s.awake;
                r.get("gun_r").xRot = Mth.clamp(s.gunR, -50, 40) * Mth.DEG_TO_RAD * s.awake;
                recoil(r.get("gun_l"), s.kickL);
                recoil(r.get("gun_r"), s.kickR);
                if (s.cabin) cabin(r, s);
                if (s.inside) return; // la tete reste fixe autour du pilote : ni balancement ni mal de mer
                pelvis.y += f.leg * (1 - Mth.cos(Math.max(a, crouch) * (crouch > a ? 1 : Math.abs(cos)))) + dip;
                pelvis.z -= step;
                pelvis.zRot = 0.03f * s.amp * cos;
                torso.xRot = lean - 0.05f * Math.max(s.kickL, s.kickR);
                torso.yRot = twist - 0.08f * s.amp * cos + 0.07f * (s.kickL - s.kickR);
                r.get("head").yRot = s.head * Mth.DEG_TO_RAD * s.awake - torso.yRot;
                r.get("head").xRot = -0.6f * lean;
            }

            /** Le tube glisse en arriere dans son axe et se cabre un peu. */
            private static void recoil(ModelPart g, float k) {
                g.y -= 6 * k * Mth.sin(g.xRot);
                g.z += 6 * k * Mth.cos(g.xRot);
                g.xRot -= 0.16f * k;
            }

            /** Cabine : les bras du harnais accompagnent les coups, les hologrammes tournent et ne s'allument qu'une fois les deux pilotes relies. */
            private static void cabin(Rig r, State s) {
                boolean slam = s.act == Colossus.SLAM;
                float punch = slam ? keys(s.t, 0, 0, 9, -1.1f, Colossus.SLAM_HIT, 0.3f, Colossus.SLAM_TIME, 0) : keys(s.t, 0, 0, 4, 0.3f, Colossus.PUNCH_HIT, -0.75f, Colossus.PUNCH_TIME, 0), idle = 0.03f * Mth.sin(s.ageInTicks * 0.07f) - 0.5f * s.guard;
                r.get("rig_l").xRot = idle + (slam || s.act == Colossus.PUNCH_LEFT ? punch : 0) + 0.15f * s.kickL;
                r.get("rig_r").xRot = idle + (slam || s.act == Colossus.PUNCH_RIGHT ? punch : 0) + 0.15f * s.kickR;
                r.get("holo_l").yRot = s.ageInTicks * 0.025f;
                r.get("holo_r").yRot = -s.ageInTicks * 0.025f;
                r.get("holo_c").yRot = s.ageInTicks * 0.04f;
                r.get("holo_l").visible = r.get("holo_r").visible = r.get("holo_c").visible = s.linked;
            }

            /** swing : hanche ; lift : genou plie pour passer le pas ; crouch : flexion des deux jambes. Le pied reste a plat. */
            private static void leg(Rig r, String side, float swing, float lift, float crouch) {
                float hip = swing - lift * 0.5f - crouch, knee = lift + 2 * crouch;
                r.get("leg_" + side).xRot = hip;
                r.get("shin_" + side).xRot = knee;
                r.get("foot_" + side).xRot = -hip - knee;
            }

            @Override protected float getShadowRadius(State s) { return s.sink > 0 ? 0 : super.getShadowRadius(s); }

            @Override
            public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
                if (s.sink >= 1) return;
                Rig r = rig(frame.mesh());
                pose(r, s);
                pose.pushPose();
                pose.translate(0, -s.sink * (frame.h + 3), 0);
                pose.mulPose(Axis.YP.rotationDegrees(180 - s.yaw));
                if (s.hurt > 0 && !s.inside) pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(s.hurt) * s.hurt * s.damage / 300 * s.dir));
                pose.scale(-SCALE, -SCALE, SCALE);
                pose.translate(0, -1.5, 0);
                draw(r, r.hull, new Look(s.lightCoords, s.lit, s.plate, s.arms, s.inside, s.cabin, share(s.distanceToCameraSq), s.mk), pose, out);
                pose.popPose();
                super.submit(s, pose, out, camera);
            }
        }

        // -------------------------------------------------------------- le portique de la baie
        static final class Bay extends BlockEntityRenderState { Direction facing = Direction.NORTH; @Nullable Frame frame; int fit, parts; float k; float[] arm = REST; double distance; float open, sink, deep; boolean taken; }

        /** Passerelles : hauteur en unites selon le modele, charniere (x, z), piece servie ; voir gantry dans colosses_modeles.js. */
        static final String[] WALKS = {"low", "mid", "arm", "top", "back", "rear"};
        static final float WALK = 17.5f; // longueur repliee
        // par baie : 0 a 11 passerelles (gauche, droite), 12 a 17 leurs hauteurs, 18 soudure, 19 hauteur des soudeurs, 20 et 21 sabots et berceau, 22 heure
        static final float[] REST = {0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 14, 36, 56, 81, 24, 71, 0, 101, 0, 0, 0};
        static final Map<BlockEntity, float[]> MOVES = new java.util.WeakHashMap<>();

        static final class Gantry implements BlockEntityRenderer<BlockEntity, Bay> {
            /** Baisse une pince de y unites et etire ses cables. */
            private static void hoist(Rig r, String n, double y) {
                y = Math.min(0, y);
                r.shift("claw" + n, new Vec3(0, y, 0));
                r.get("cable" + n).yScale = (float) (1 - y);
            }

            @Override public Bay createRenderState() { return new Bay(); }
            @Override public boolean shouldRenderOffScreen() { return true; }
            @Override public int getViewDistance() { return 160; }
            @Override public AABB getRenderBoundingBox(BlockEntity be) { return new AABB(be.getBlockPos()).inflate(30, 38, 30); }

            @Override
            public void extractRenderState(BlockEntity be, Bay s, float t, Vec3 cam, ModelFeatureRenderer.@Nullable CrumblingOverlay crack) {
                BlockEntityRenderState.extractBase(be, s, crack);
                Level l = be.getLevel();
                if (l == null) return;
                s.facing = UraniumReactor.facing(be.getBlockState());
                s.lightCoords = LevelRenderer.getLightCoords(l, BlockPos.containing(dock(be.getBlockPos(), s.facing).add(0, 8, 0)));
                s.distance = cam.distanceToSqr(Vec3.atCenterOf(be.getBlockPos()));
                Colossus v = docked(l, be.getBlockPos(), s.facing);
                s.frame = v == null ? null : v.frame;
                s.fit = v == null ? 0 : v.fit();
                s.parts = v == null ? 0 : v.parts();
                s.k = v == null ? 0 : v.k(t);
                move(s.arm = MOVES.computeIfAbsent(be, b -> REST.clone()), s, l.getGameTime() % 1000000 + t);
            }

            /** Tout glisse vers son but : la station se replie en douceur, meme quand le colosse s'en va. */
            private static void move(float[] m, Bay s, float now) {
                float dt = now - m[22], q = dt < 0 || dt > 20 ? 1 : 1 - (float) Math.exp(-dt / 4);
                m[22] = now;
                Frame f = s.frame;
                boolean legs = (s.parts & LEGS) != 0, work = s.fit != 0 && s.k > (float) WELD / FITTING - 0.06f;
                for (int i = 0; i < 12; i++) {
                    int side = i % 2 == 0 ? LEFT_ARM : RIGHT_ARM, part = switch (i / 2) { case 0, 1, 4 -> LEGS; case 2, 5 -> side; default -> TORSO; };
                    boolean on = (s.parts & part) != 0;
                    if ((s.fit & part) != 0) on = s.k > (i / 2 == 4 || part == TORSO ? 0.86f : part == LEGS ? 0.2f : 0.66f);
                    else if ((s.fit & side) != 0) on &= s.k > 0.4f && i / 2 != 3; // le bras passe devant
                    else if (i / 2 == 3 && (s.fit == HEAD && s.k < 0.86f || s.fit == LEGS)) on = false;
                    m[i] += ((on ? 1 : 0) - m[i]) * q;
                }
                if (f != null) for (int i = 0; i < 6; i++) m[12 + i] += (switch (i) { case 0 -> f.leg * 0.3f; case 1 -> f.leg * 0.72f; case 2 -> f.arm - 18; case 3 -> f.head + 2; case 4 -> f.leg * 0.5f; default -> f.arm - 4; } - m[12 + i]) * q;
                m[18] += ((work ? 1 : 0) - m[18]) * q;
                m[19] += ((work && f != null ? Math.min(101, s.fit == HEAD ? f.head + 18 : s.fit == LEGS ? f.leg + 14 : f.arm + 14) : 101) - m[19]) * q;
                m[20] += ((legs || s.fit == LEGS && s.k > 0.88f ? 1 : 0) - m[20]) * q;
                m[21] += (((s.parts & TORSO) != 0 || s.fit == TORSO && s.k > 0.84f ? 1 : 0) - m[21]) * q;
            }

            @Override
            public void submit(Bay s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
                Rig r = rig("colossus_gantry");
                r.reset();
                Frame f = s.frame == null ? Frame.AUROCHS : s.frame;
                float[] m = s.arm;
                Vec3 whole = s.fit == 0 || s.fit == WORKS || (s.fit & ARMS) != 0 ? Vec3.ZERO : offset(f, s.fit, s.k);
                double hold = s.fit == 0 ? 0 : ease((s.k - (s.fit == TORSO || s.fit == HEAD ? 0 : 0.16)) / 0.13) * (1 - ease((s.k - 0.87) / 0.12)); // la pince descend, tient, remonte
                if (s.fit == TORSO || s.fit == HEAD) {
                    double z = whole.z * ease(s.k / 0.13) / 2;
                    r.shift("boom", new Vec3(0, 0, z));
                    r.shift("jib", new Vec3(0, 0, z));
                    hoist(r, "", hold * ((s.fit == TORSO ? f.head : f.head + 12) + whole.y - 106.6));
                }
                for (int i = 0; i < 2; i++) {
                    int side = i == 0 ? -1 : 1;
                    String k = i == 0 ? "_l" : "_r";
                    boolean arm = (s.fit & (i == 0 ? LEFT_ARM : RIGHT_ARM)) != 0;
                    Vec3 d = arm ? offset(f, i == 0 ? LEFT_ARM : RIGHT_ARM, s.k) : whole;
                    if (arm) {
                        r.shift("hoist" + k, new Vec3((side * (f.reach - 28) + d.x) * hold, 0, 0));
                        hoist(r, k, hold * (f.arm + 5 + d.y - 92));
                    }
                    for (int j = 0; j < 6; j++) {
                        String n = WALKS[j] + k;
                        boolean back = j > 3;
                        float u = m[j * 2 + i], hx = j == 3 ? 33 : 40, rest = back ? -Mth.HALF_PI : Mth.HALF_PI;
                        boolean carry = s.fit == LEGS && j < 2 || arm && (j == 2 || j == 5);
                        double x = j == 3 ? 10 : j == 2 || j == 5 ? f.reach + (carry ? Math.abs(d.x) : 0) : f.reach * 0.62, z = switch (j) { case 0, 1 -> -12; case 2 -> -10; case 3 -> -17.5; case 4 -> 12.5; default -> 11; } + (carry ? d.z : 0) + (back ? -21 : 21);
                        float yaw = Mth.lerp(u, rest, (float) Math.atan2(-z, hx - x)), reach = Mth.lerp(u, WALK, (float) Math.max(WALK, Math.hypot(hx - x, z)));
                        r.shift(n, new Vec3(0, m[12 + j], 0));
                        r.get(n + "1").yRot = side * yaw;
                        r.get(n + "2").x += side * (reach - WALK);
                        r.get(n + "3").yRot = -side * yaw;
                    }
                    boolean cart = s.fit == LEGS && s.k < 0.95f || arm && s.k < 0.6f;
                    r.get("cart" + k).visible = cart;
                    if (cart) r.shift("cart" + k, new Vec3(arm ? side * (f.reach - 9) : 0, -2.6 * ease((s.k - (arm ? 0.45 : 0.78)) / 0.1), d.z));
                    r.shift("jaw" + k, new Vec3(side * (f.reach - 0.5 + 7 * (1 - m[20])), 0, 0));
                    r.get("cradle" + k).visible = m[21] > 0.02f;
                    r.shift("cradle" + k, new Vec3(side * 26 * (1 - m[21]), (f.torso + f.arm) / 2, 0));
                    r.shift("bots" + k, new Vec3(0, m[19] - 101, 0));
                    r.get("rods" + k).yScale = 102 - m[19];
                    for (int j = 1; j < 3; j++) {
                        float a = m[22] * 0.21f + i * 2 + j * 1.7f;
                        r.get("bot" + k + j).xRot = Mth.lerp(m[18], -1.05f, 0.35f + 0.14f * Mth.sin(a));
                        r.get("bot" + k + j).zRot = m[18] * 0.16f * Mth.sin(a * 0.7f);
                        r.get("elbow" + k + j).xRot = Mth.lerp(m[18], 0.95f, 0.5f + 0.25f * Mth.cos(a * 1.3f));
                    }
                }
                pose.pushPose();
                pose.translate(0.5, 0, 0.5);
                pose.mulPose(Axis.YP.rotationDegrees(180 - s.facing.toYRot()));
                pose.translate(0, 0, DOCK);
                pose.scale(-SCALE, -SCALE, SCALE);
                pose.translate(0, -1.5, 0);
                draw(r, r.hull, new Look(s.lightCoords, true, 0, -1, false, false, share(s.distance)), pose, out);
                pose.popPose();
            }
        }

        // -------------------------------------------------------------- la baie de stockage : un ascenseur sous deux portes
        static final class Hangar implements BlockEntityRenderer<BlockEntity, Bay> {
            @Override public Bay createRenderState() { return new Bay(); }
            @Override public boolean shouldRenderOffScreen() { return true; }
            @Override public int getViewDistance() { return 160; }
            @Override public AABB getRenderBoundingBox(BlockEntity be) { return new AABB(be.getBlockPos()).inflate(22, 30, 22); }

            @Override
            public void extractRenderState(BlockEntity be, Bay s, float t, Vec3 cam, ModelFeatureRenderer.@Nullable CrumblingOverlay crack) {
                BlockEntityRenderState.extractBase(be, s, crack);
                Level l = be.getLevel();
                if (l == null) return;
                s.facing = UraniumReactor.facing(be.getBlockState());
                s.lightCoords = LevelRenderer.getLightCoords(l, BlockPos.containing(dock(be.getBlockPos(), s.facing).add(0, 8, 0)));
                s.distance = cam.distanceToSqr(Vec3.atCenterOf(be.getBlockPos()));
                Colossus v = docked(l, be.getBlockPos(), s.facing);
                float lift = v == null ? 0 : Mth.lerp(t, v.liftO, v.lift), now = l.getGameTime() % 1000000 + t;
                float[] m = MOVES.computeIfAbsent(be, b -> new float[2]);
                float dt = now - m[1], goal = v == null ? 0 : Math.min(1, (1 - lift) / 0.2f);
                m[1] = now;
                m[0] = dt < 0 || dt > 20 ? goal : m[0] + (goal - m[0]) * (1 - (float) Math.exp(-dt / 5));
                s.open = m[0];
                s.sink = Math.min(1, lift / 0.8f);
                s.taken = v != null;
                s.deep = v == null ? 0 : v.frame.h + 3;
            }

            @Override
            public void submit(Bay s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
                Rig r = rig("colossus_hangar");
                r.reset();
                r.get("door_l").xScale = r.get("door_r").xScale = Math.max(0.04f, 1 - s.open);
                r.get("lift").visible = s.taken && s.sink < 1;
                r.shift("lift", new Vec3(0, -s.sink * s.deep * SCALE, 0));
                pose.pushPose();
                pose.translate(0.5, 0, 0.5);
                pose.mulPose(Axis.YP.rotationDegrees(180 - s.facing.toYRot()));
                pose.translate(0, 0, DOCK);
                pose.scale(-SCALE, -SCALE, SCALE);
                pose.translate(0, -1.5, 0);
                draw(r, r.hull, new Look(s.lightCoords, s.taken, 0, -1, false, false, share(s.distance)), pose, out);
                pose.popPose();
            }
        }

        // -------------------------------------------------------------- menu de la baie de montage
        static void open(BlockPos bay) { Minecraft.getInstance().setScreen(new Menu(bay)); }

        static final class Menu extends Screen {
            private static final int W = 316, H = 196, BG = 0xFF161A1F, EDGE = 0xFF3A444E, INNER = 0xFF0F1215, ACCENT = 0xFFE0903A, OK = 0xFF7BE83A, WHITE = 0xFFE8ECEF;
            private static final String[] NAMES = {"Torso", "Head", "Left arm", "Right arm", "Legs"};
            /** Silhouette vue de dos, comme depuis la cabine : piece, x, y, largeur, hauteur. */
            private static final int[][] BODY = {{0, 40, 48, 42, 42}, {1, 50, 28, 22, 17}, {2, 20, 50, 17, 56}, {3, 85, 50, 17, 56}, {4, 40, 93, 19, 48}, {4, 63, 93, 19, 48}};
            final BlockPos bay;
            int part, model;
            private int left, top;

            Menu(BlockPos bay) { super(Component.literal("Colossus Assembly Bay")); this.bay = bay; }

            @Override protected void init() { left = (width - W) / 2; top = (height - H) / 2; }
            @Override public boolean isPauseScreen() { return false; }
            private BlockState block() { return minecraft.level.getBlockState(bay); }
            private @Nullable Colossus colossus() { return docked(minecraft.level, bay, UraniumReactor.facing(block())); }
            @Override public void tick() { if (!minecraft.player.isAlive() || !UraniumReactor.path(block()).equals(BAY) || minecraft.player.distanceToSqr(Vec3.atCenterOf(bay)) > 100) onClose(); }

            private boolean has(String id) { return minecraft.player.hasInfiniteMaterials() || UraniumArmory.count(minecraft.player.getInventory(), "uranium:" + id) > 0; }
            private String partId(@Nullable Colossus v) { return (v == null ? Frame.values()[model] : v.frame).id + "_" + PARTS[part]; }
            private static String gearId(int g, int t) { return METALS[t] + "_colossus_" + GEAR[g]; }
            private boolean over(double mx, double my, int x, int y, int w, int h) { return mx >= left + x && mx < left + x + w && my >= top + y && my < top + y + h; }

            /** Pourquoi la station ne peut pas travailler, ou null. */
            private @Nullable String blocked(@Nullable Colossus v) { return v == null ? null : v.fit() != 0 ? "The station is working..." : !v.getPassengers().isEmpty() ? "Everyone must get out of the cockpit" : null; }

            /** Le bouton de la piece choisie : texte, et s'il est utilisable. */
            private String label(@Nullable Colossus v) { return v != null && (v.parts() & 1 << part) != 0 ? "REMOVE" : "INSTALL"; }
            private @Nullable String refuse(@Nullable Colossus v) {
                if (blocked(v) != null) return blocked(v);
                int have = v == null ? 0 : v.parts();
                if ((have & 1 << part) != 0) return part == 0 && have != TORSO ? "Remove the other parts first" : null;
                return part != 0 && have == 0 ? "The torso comes first" : has(partId(v)) ? null : "You do not have this part";
            }

            @Override
            public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float partial) {
                super.extractRenderState(g, mx, my, partial);
                Colossus v = colossus();
                int have = v == null ? 0 : v.parts(), work = v == null ? 0 : v.fit();
                String stop = blocked(v), tip = null;
                g.fill(left - 2, top - 2, left + W + 2, top + H + 2, 0xFF07090B);
                g.fill(left, top, left + W, top + H, BG);
                g.outline(left, top, W, H, EDGE);
                g.fill(left + 1, top + 1, left + W - 1, top + 17, 0xFF20272E);
                g.fill(left + 1, top + 17, left + W - 1, top + 18, ACCENT);
                g.text(font, "COLOSSUS ASSEMBLY BAY", left + 8, top + 5, WHITE);

                g.fill(left + 8, top + 24, left + 114, top + 146, INNER);
                for (int[] b : BODY) {
                    boolean on = (have & 1 << b[0]) != 0, busy = (work & 1 << b[0]) != 0, hover = over(mx, my, b[1], b[2], b[3], b[4]);
                    int x = left + b[1], y = top + b[2];
                    g.fill(x, y, x + b[3], y + b[4], busy ? 0xFF6A5320 : on ? hover ? 0xFF4C6E3C : 0xFF36502C : hover ? 0xFF3A2C2C : 0xFF221A1C);
                    g.outline(x, y, b[3], b[4], part == b[0] ? ACCENT : busy ? AMBER : on ? 0xFF6FA653 : 0xFF6E3B38);
                    if (hover) tip = NAMES[b[0]] + (busy ? ": in progress" : on ? ": fitted" : ": missing");
                }

                int x = left + 122, y = top + 24;
                g.item(new ItemStack(UraniumBosses.item(partId(v))), x, y + 2);
                g.text(font, NAMES[part], x + 22, y, WHITE);
                boolean on = (have & 1 << part) != 0;
                g.text(font, (work & 1 << part) != 0 ? "In progress" : on ? "Fitted" : "Missing", x + 22, y + 11, on ? OK : RED);
                button(g, 230, 26, 78, 16, label(v), refuse(v) == null, over(mx, my, 230, 26, 78, 16));
                if (over(mx, my, 230, 26, 78, 16) && refuse(v) != null) tip = refuse(v);

                for (int i = 0; i < 3; i++) {
                    int row = 52 + i * 32, tier = v == null ? 0 : v.tier(i);
                    g.text(font, GEAR[i].substring(0, 1).toUpperCase() + GEAR[i].substring(1) + ": " + (tier == 0 ? "none" : METALS[tier]), x, top + row, tier == 0 ? GREY : 0xFF000000 | COLORS[tier]);
                    for (int t = 1; t < METALS.length; t++) {
                        int cx = 122 + (t - 1) * 22;
                        boolean hover = over(mx, my, cx, row + 10, 20, 20);
                        g.fill(left + cx, top + row + 10, left + cx + 20, top + row + 30, hover ? 0xFF2C353E : INNER);
                        g.outline(left + cx, top + row + 10, 20, 20, tier == t ? OK : EDGE);
                        ItemStack s = new ItemStack(UraniumBosses.item(gearId(i, t)));
                        g.item(s, left + cx + 2, top + row + 12);
                        if (tier != t && !has(gearId(i, t)) || v == null) g.fill(left + cx + 1, top + row + 11, left + cx + 19, top + row + 29, 0xA0101418);
                        if (hover) tip = s.getHoverName().getString() + (v == null ? ": fit a torso first" : tier == t ? ": installed" : has(gearId(i, t)) ? ": click to install" : ": you do not have it");
                    }
                    button(g, 240, row + 12, 68, 16, "REMOVE", tier > 0 && stop == null, over(mx, my, 240, row + 12, 68, 16));
                }

                g.fill(left + 8, top + 152, left + W - 8, top + 153, EDGE);
                g.text(font, v == null ? "The bay is empty: pick a model, then install its torso." : stop != null ? stop : v.missing(), left + 8, top + 158, stop != null ? AMBER : WHITE);
                if (v != null) {
                    float hp = Mth.clamp(v.health() / v.maxHealth(), 0, 1);
                    g.text(font, "Hull " + Math.round(v.health()) + " / " + Math.round(v.maxHealth()) + "   Organ: " + (v.organ() < 0 ? "none" : UraniumGiants.ORGAN_NAMES[v.organ()]), left + 8, top + 172, GREY);
                    g.fill(left + 8, top + 184, left + W - 8, top + 188, INNER);
                    g.fill(left + 8, top + 184, left + 8 + (int) ((W - 16) * hp), top + 188, hp > 0.5f ? OK : hp > 0.25f ? AMBER : RED);
                } else for (Frame f : Frame.values()) button(g, 8 + f.ordinal() * 76, 168, 72, 15, f.title, model == f.ordinal(), over(mx, my, 8 + f.ordinal() * 76, 168, 72, 15));
                if (tip != null) g.setTooltipForNextFrame(font, Component.literal(tip), mx, my);
            }

            private void button(GuiGraphicsExtractor g, int x, int y, int w, int h, String s, boolean on, boolean hover) {
                g.fill(left + x, top + y, left + x + w, top + y + h, on && hover ? 0xFF3A2C1C : 0xFF20272E);
                g.outline(left + x, top + y, w, h, on ? ACCENT : EDGE);
                g.centeredText(font, s, left + x + w / 2, top + y + (h - 8) / 2, on ? WHITE : 0xFF59626B);
            }

            @Override
            public boolean mouseClicked(MouseButtonEvent e, boolean twice) {
                double mx = e.x(), my = e.y();
                if (e.button() != 0) return super.mouseClicked(e, twice);
                Colossus v = colossus();
                for (int[] b : BODY) if (over(mx, my, b[1], b[2], b[3], b[4])) { part = b[0]; click(); return true; }
                if (over(mx, my, 230, 26, 78, 16)) { if (refuse(v) == null) ask(part, label(v).equals("REMOVE") ? 0 : v == null ? model + 1 : 1); return true; }
                if (v == null) for (Frame f : Frame.values()) if (over(mx, my, 8 + f.ordinal() * 76, 168, 72, 15)) { model = f.ordinal(); click(); return true; }
                if (v != null && blocked(v) == null) for (int i = 0; i < 3; i++) {
                    int row = 52 + i * 32;
                    if (over(mx, my, 240, row + 12, 68, 16) && v.tier(i) > 0) { ask(5 + i, 0); return true; }
                    for (int t = 1; t < METALS.length; t++) if (over(mx, my, 122 + (t - 1) * 22, row + 10, 20, 20) && v.tier(i) != t && has(gearId(i, t))) { ask(5 + i, t); return true; }
                }
                return super.mouseClicked(e, twice);
            }

            /** Envoie le choix et ferme le menu : on regarde la station travailler. */
            private void ask(int slot, int pick) { ClientPacketDistributor.sendToServer(new Refit(bay, slot, pick)); click(); onClose(); }
            private void click() { minecraft.player.playSound(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK.value(), 0.25f, 1); }

            @Override
            public boolean keyPressed(KeyEvent e) {
                if (minecraft.options.keyInventory.matches(e)) { onClose(); return true; }
                return super.keyPressed(e);
            }
        }

        // -------------------------------------------------------------- trois vues : cockpit, ecran de tete, exterieur
        static final int COCKPIT = 0, SCREEN = 1, OUTSIDE = 2;
        private static final String[] VIEWS = {"Cockpit", "Head display", "Outside"};
        static int view;
        private static boolean aboard;
        private static @Nullable CameraType before;

        private static @Nullable Colossus mine() { var p = Minecraft.getInstance().player; return p != null && p.getVehicle() instanceof Colossus v ? v : null; }
        private static void send(int kind) { ClientPacketDistributor.sendToServer(new Act(kind)); }

        @SubscribeEvent
        public static void tick(ClientTickEvent.Post e) {
            Minecraft m = Minecraft.getInstance();
            Colossus v = mine();
            if (v != null != aboard) {
                aboard = v != null;
                if (aboard) { before = m.options.getCameraType(); m.options.setCameraType(view == OUTSIDE ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON); }
                else if (before != null) m.options.setCameraType(before);
            }
            if (v == null) return;
            while (UraniumKeys.VIEW.consumeClick()) {
                view = (view + 1) % 3;
                m.options.setCameraType(view == OUTSIDE ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON);
                say(m.player, "View: " + VIEWS[view], ChatFormatting.AQUA);
            }
            while (UraniumKeys.SEAT.consumeClick()) send(Act.SEAT);
            while (UraniumKeys.SHELL.consumeClick()) send(Act.GUN);
            while (UraniumKeys.ABILITY.consumeClick()) send(Act.ABILITY);
            while (UraniumKeys.ULTIMATE.consumeClick()) send(Act.ULTIMATE);
            while (UraniumKeys.GUARD.consumeClick()) send(Act.GUARD);
            while (UraniumKeys.BLADES.consumeClick()) send(Act.BLADES);
            while (UraniumKeys.PUNCH_LEFT.consumeClick()) send(Act.LEFT);
            while (UraniumKeys.PUNCH_RIGHT.consumeClick()) send(Act.RIGHT);
            while (UraniumKeys.LIGHTS.consumeClick()) send(Act.LIGHT);
            while (UraniumKeys.HORN.consumeClick()) send(Act.HORN);
        }

        /** Dans un colosse, les clics sont les poings : gauche pour l'hemisphere gauche, droit pour le droit. Le serveur refuse la main de l'autre. */
        @SubscribeEvent
        public static void click(InputEvent.InteractionKeyMappingTriggered e) {
            if (mine() == null) return;
            if (e.isAttack()) { if (UraniumKeys.PUNCH_LEFT.isUnbound()) send(Act.LEFT); }
            else if (e.isUseItem() && e.getHand() == InteractionHand.MAIN_HAND && UraniumKeys.PUNCH_RIGHT.isUnbound()) send(Act.RIGHT);
            e.setSwingHand(false);
            e.setCanceled(true);
        }

        @SubscribeEvent
        public static void hand(RenderHandEvent e) { if (mine() != null) e.setCanceled(true); }

        @SubscribeEvent
        public static void camera(CalculateDetachedCameraDistanceEvent e) { if (mine() != null) e.setDistance(40); }

        /** Les pilotes sont dans une tete fermee : dessines seulement pour celui qui est avec eux, dans le cockpit. */
        static boolean hidden(@Nullable Entity e) { return e != null && e.getVehicle() instanceof Colossus v && !(inside(v) && view == COCKPIT); }

        /** La camera est vraiment dans la tete : une camera posee dehors doit voir la tete, pas la cabine nue. */
        static boolean inside(Colossus v) { Minecraft m = Minecraft.getInstance(); return mine() == v && m.getCameraEntity() == m.player && m.options.getCameraType().isFirstPerson(); }

        @SubscribeEvent
        public static void pilots(RenderLivingEvent.Pre<?, ?, ?> e) {
            Level l = Minecraft.getInstance().level;
            if (e.getRenderState() instanceof AvatarRenderState s && l != null && hidden(l.getEntity(s.id))) e.setCanceled(true);
        }

        // -------------------------------------------------------------- affichage du pilote
        @SubscribeEvent
        public static void hud(RegisterGuiLayersEvent e) { e.registerAboveAll(id("colossus_hud"), Client::panel); }

        private static final int CYAN = 0xFF6FE8FF, RED = 0xFFFF5A4A, GREY = 0xFF8A97A3, AMBER = 0xFFFFC25A;

        private static void panel(GuiGraphicsExtractor g, DeltaTracker dt) {
            Minecraft m = Minecraft.getInstance();
            Colossus v = mine();
            if (v == null || m.options.hideGui) return;
            int w = g.guiWidth(), h = g.guiHeight(), c = w / 2;
            boolean linked = v.linked(), first = m.options.getCameraType().isFirstPerson();
            if (first && view == SCREEN) screen(g, m, v, w, h, linked ? CYAN : RED);

            // coque
            float hp = Mth.clamp(v.health() / v.maxHealth(), 0, 1);
            int top = first && view == SCREEN ? 24 : 6;
            g.centeredText(m.font, v.getName().getString().toUpperCase(Locale.ROOT) + "  " + Math.round(v.health()) + " / " + Math.round(v.maxHealth()), c, top, 0xFFFFFFFF);
            g.fill(c - 81, top + 10, c + 81, top + 16, 0xA0101820);
            g.fill(c - 80, top + 11, c - 80 + Math.round(160 * hp), top + 15, hp > 0.5f ? 0xFF5BE07A : hp > 0.25f ? AMBER : RED);

            // liaison
            Entity a = v.seat(false), b = v.seat(true);
            int y = top + 20;
            if (linked) g.centeredText(m.font, "NEURAL LINK STABLE", c, y, CYAN);
            else if (v.link() > 0) {
                g.centeredText(m.font, "NEURAL LINK " + v.link() * 100 / LINKED + "%", c, y, CYAN);
                int k = v.link() * 60 / LINKED;
                g.fill(c - 60, y + 10, c - 60 + k, y + 12, CYAN); // les deux moities se rejoignent
                g.fill(c + 60 - k, y + 10, c + 60, y + 12, CYAN);
            } else g.centeredText(m.font, m.player.tickCount / 10 % 2 == 0 ? "SECOND PILOT REQUIRED" : "", c, y, RED);

            hemisphere(g, m, v, 8, h - 72, false, a);
            hemisphere(g, m, v, w - 128, h - 72, true, b);
            // capacites, au-dessus de l'hemisphere droit
            int x = w - 128, res = v.resonance(), gold = opaque(0xFFD44A);
            boolean ready = v.abilityReady() && linked, full = res >= 100;
            g.text(m.font, "[" + UraniumKeys.ABILITY.shown() + "] " + v.frame.ability() + (ready || !linked ? "" : "..."), x, h - 104, ready ? CYAN : GREY, true);
            g.text(m.font, "[" + UraniumKeys.ULTIMATE.shown() + "] " + v.frame.ultimate() + " " + (v.asking() ? "CONFIRM" : res + "%"), x, h - 93, full ? gold : GREY, true);
            g.fill(x, h - 82, x + 120, h - 77, 0xA0101820);
            g.fill(x + 1, h - 81, x + 1 + 118 * res / 100, h - 78, full && m.player.tickCount / 5 % 2 == 0 ? 0xFFFFFFFF : gold);
            g.text(m.font, "[" + UraniumKeys.VIEW.shown() + "] " + VIEWS[view] + "   [" + UraniumKeys.SEAT.shown() + "] Swap seat", 8, h - 83, GREY, true);
            g.text(m.font, "[" + UraniumKeys.LIGHTS.shown() + "] Light", 8, h - 94, v.is(Colossus.LIGHT) ? AMBER : GREY, true);
            g.text(m.font, "[" + UraniumKeys.HORN.shown() + "] Horn", 64, h - 94, GREY, true);
            g.text(m.font, "[" + UraniumKeys.GUARD.shown() + "] Guard", 8, h - 105, v.is(Colossus.GUARD) ? AMBER : GREY, true);
            g.text(m.font, "[" + UraniumKeys.BLADES.shown() + "] Blades", 64, h - 105, v.is(Colossus.BLADES) ? AMBER : GREY, true);
            radar(g, m, v, w - 38, first && view == SCREEN ? 56 : 36);
        }

        /** Radar, 96 blocs de rayon, le regard vers le haut : kaijus de leur couleur, monstres en rouge, colosses en cyan. Un kaiju plus loin reste au bord. */
        private static void radar(GuiGraphicsExtractor g, Minecraft m, Colossus v, int cx, int cy) {
            int r = 30, far = 96;
            g.fill(cx - r, cy - r, cx + r, cy + r, 0x90101820);
            g.outline(cx - r, cy - r, r * 2, r * 2, 0xFF2F4A57);
            g.fill(cx - r, cy, cx + r, cy + 1, 0x402F8A9A);
            g.fill(cx, cy - r, cx + 1, cy + r, 0x402F8A9A);
            int sweep = m.player.tickCount * 2 % (r * 2);
            g.fill(cx - r + 1, cy + r - sweep - 1, cx + r - 1, cy + r - sweep, 0x506FE8FF);
            float look = m.player.getYRot() * Mth.DEG_TO_RAD, cos = Mth.cos(look), sin = Mth.sin(look);
            for (Entity e : m.level.entitiesForRendering()) {
                boolean kaiju = e instanceof UraniumKaiju.Kaiju;
                if (e == v || !e.isAlive() || !kaiju && !(e instanceof Enemy) && !(e instanceof Colossus)) continue;
                double dx = e.getX() - v.getX(), dz = e.getZ() - v.getZ(), x = -(dx * cos + dz * sin) / far, y = -(dz * cos - dx * sin) / far, d = Math.max(Math.abs(x), Math.abs(y));
                if (d > 0.93) { if (!kaiju) continue; x *= 0.93 / d; y *= 0.93 / d; }
                int s = kaiju ? 3 : e instanceof Colossus ? 2 : 1, px = cx + (int) Math.round(x * r), py = cy + (int) Math.round(y * r);
                g.fill(px - s, py - s, px + s, py + s, kaiju ? opaque(((UraniumKaiju.Kaiju) e).kind.color) : e instanceof Colossus ? CYAN : RED);
            }
        }

        private static void hemisphere(GuiGraphicsExtractor g, Minecraft m, Colossus v, int x, int y, boolean right, @Nullable Entity e) {
            Entity other = v.seat(!right);
            boolean me = e == m.player || e instanceof UraniumCopilot.Copilot && other == m.player;
            int color = e == null ? RED : v.linked() ? me ? CYAN : GREY : AMBER;
            g.fill(x, y, x + 120, y + 46, 0x90101820);
            g.fill(right ? x + 118 : x, y, right ? x + 120 : x + 2, y + 46, color);
            g.text(m.font, right ? "RIGHT HEMISPHERE" : "LEFT HEMISPHERE", x + 6, y + 4, color, true);
            g.text(m.font, m.font.plainSubstrByWidth(e == null ? "No pilot" : e.getName().getString(), 108), x + 6, y + 15, 0xFFFFFFFF, true);
            if (!me) return;
            var own = right ? UraniumKeys.PUNCH_RIGHT : UraniumKeys.PUNCH_LEFT;
            var key = !own.isUnbound() ? own : right ? m.options.keyUse : m.options.keyAttack;
            g.text(m.font, m.font.plainSubstrByWidth("[" + key.getTranslatedKeyMessage().getString() + "] Punch", 108), x + 6, y + 25, GREY, true);
            if (v.tier(0) > 0) g.text(m.font, "[" + UraniumKeys.SHELL.shown() + "] Gun " + (v.gunReady(right) ? "ready" : "charging"), x + 6, y + 35, v.gunReady(right) ? opaque(COLORS[v.tier(0)]) : GREY, true);
        }

        /** Vue Â« ecran Â» : ce que montre la visiere, sans l'interieur de la tete. */
        private static void screen(GuiGraphicsExtractor g, Minecraft m, Colossus v, int w, int h, int color) {
            int dim = color & 0xFFFFFF | 0x60000000, faint = color & 0xFFFFFF | 0x0C000000, c = w / 2, d = h / 2;
            g.fill(0, 0, w, h, 0x50061018);
            for (int y = (int) (m.player.tickCount / 2 % 4); y < h; y += 4) g.fill(0, y, w, y + 1, faint);
            g.fillGradient(0, 0, w, h / 5, 0xB0061018, 0x00061018);
            g.fillGradient(0, h - h / 4, w, h, 0x00061018, 0xB0061018);
            for (int i = 0; i < 10; i++) { int a = (90 - i * 9) << 24 | 0x061018; g.fill(i * w / 100, 0, (i + 1) * w / 100, h, a); g.fill(w - (i + 1) * w / 100, 0, w - i * w / 100, h, a); }
            for (int s = -1; s <= 1; s += 2) { // cadre et viseur
                int x = c + s * (w / 2 - 14);
                g.fill(Math.min(x, x - s * 26), 16, Math.max(x, x - s * 26), 17, dim);
                g.fill(x, 16, x + 1, 46, dim);
                g.fill(c + s * 26 - (s < 0 ? 10 : 0), d, c + s * 26 + (s > 0 ? 10 : 0), d + 1, color);
                g.fill(c + s * 26, d - 8, c + s * 26 + 1, d + 9, color);
            }
            // boussole : la direction du regard, celle du corps en trait plein
            float look = Mth.wrapDegrees(m.player.getYRot());
            String[] names = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
            for (int i = 0; i < 24; i++) {
                float a = Mth.wrapDegrees(i * 15 - look);
                if (Math.abs(a) > 60) continue;
                int x = c + Math.round(a * 1.6f);
                g.fill(x, 14, x + 1, i % 3 == 0 ? 18 : 16, dim);
                if (i % 3 == 0) g.centeredText(m.font, names[i / 3], x, 4, color);
            }
            float body = Mth.wrapDegrees(v.getYRot() - look);
            if (Math.abs(body) <= 60) g.fill(c + Math.round(body * 1.6f) - 1, 12, c + Math.round(body * 1.6f) + 2, 20, AMBER);
            // assiette
            for (int p = -60; p <= 60; p += 15) {
                int y = d + Math.round((p + -m.player.getXRot()) * h / 110f);
                if (Math.abs(y - d) > h / 5) continue;
                for (int s = -1; s <= 1; s += 2) g.fill(Math.min(c + s * 60, c + s * 78), y, Math.max(c + s * 60, c + s * 78), y + 1, dim);
                g.text(m.font, Integer.toString(-p), c + 82, y - 4, dim, false);
            }
            double speed = Math.hypot(v.getX() - v.xo, v.getZ() - v.zo) * 72;
            g.text(m.font, "ALT " + Mth.floor(v.getY()), 20, d - 14, color, false);
            g.text(m.font, "SPD " + Math.round(speed) + " km/h", 20, d - 4, color, false);
            g.fill(w - 108, d - 17, w - 14, d + 17, 0x90061018);
            for (int i = 0; i < 3; i++) g.text(m.font, GEAR[i].toUpperCase(Locale.ROOT) + " " + (v.tier(i) == 0 ? "-" : METALS[v.tier(i)]), w - 104, d - 14 + i * 10, opaque(COLORS[v.tier(i)]), false);
        }
    }
}
