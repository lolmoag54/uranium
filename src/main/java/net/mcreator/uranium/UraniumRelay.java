package net.mcreator.uranium;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.MapCodec;

import net.mcreator.uranium.client.model.ModelRelayHead;
import net.mcreator.uranium.init.UraniumModBlockEntities;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperty;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterConditionalItemModelPropertyEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import org.jspecify.annotations.Nullable;

import static net.mcreator.uranium.UraniumReactor.path;

/**
 * Relais sans fil (2026-12-27, demande de Paul). Code personnalise verrouille ; modeles et recettes : tools/atelier/relais.js.
 *
 * Le point d'acces d'avant est le pied du relais : meme nom, meme inventaire de 4 cartes ; portee : 32 blocs, plus les cartes (UraniumCards), donc rien a migrer. Seul, il marche comme avant.
 * Structure facultative au-dessus : 2 mats (« Mast »), ou 3 mats et 8 plaques autour du pied (« Station »). Deploye, il ne compte plus la hauteur : la portee se mesure a plat.
 * Etat garde dans les donnees du bloc et envoye au client : rlLevel (0, 1, 2), rlOnline, rlCards, rlBusy (heure de fin d'emission).
 *
 * Effets : anneau de portee qui suit le terrain (jamais une boule), trait entre le terminal et le relais, impulsions le long des cables pendant les transferts.
 * Ils ne partent que si un joueur est proche, et au plus PULSES a la fois.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumRelay {
    static final String MAST = "relay_mast", PLATE = "relay_base";
    /** Mats necessaires, par niveau. */
    static final int[] MASTS = {0, 2, 3};
    static final int CYAN = 0x5AD8FF, IN = UraniumVfx.RADIUM, OUT = 0xFFB040, CRAFT = UraniumVfx.POLONIUM, PULSES = 24, PATH = 48;
    static final double NEAR = 28;

    private UraniumRelay() {}

    // ================================================================== structure et etat
    static int masts(Level l, BlockPos ap) { int n = 0; while (n < 3 && path(l.getBlockState(ap.above(n + 1))).equals(MAST)) n++; return n; }

    static int level(Level l, BlockPos ap) {
        int m = masts(l, ap);
        if (m < MASTS[1]) return 0;
        if (m < MASTS[2]) return 1;
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) if ((x != 0 || z != 0) && !path(l.getBlockState(ap.offset(x, 0, z))).equals(PLATE)) return 1;
        return 2;
    }

    /** Vrai si le joueur est a portee : distance ordinaire pour un pied seul, a plat pour un relais deploye. */
    static boolean reaches(Player p, Level home, BlockPos ap, Container be) {
        if (UraniumCards.anywhere(be)) return true;
        if (home != p.level()) return false;
        double r = UraniumStorage.range(be), dx = p.getBlockX() - ap.getX(), dz = p.getBlockZ() - ap.getZ(), dy = level(home, ap) > 0 ? 0 : p.getBlockY() - ap.getY();
        return dx * dx + dy * dy + dz * dz <= r * r;
    }

    /** Le point d'ou partent les effets : l'antenne du pied, ou la tete du mat. */
    static Vec3 top(Level l, BlockPos ap) { int n = level(l, ap); return Vec3.atBottomCenterOf(ap).add(0, n == 0 ? 1.1 : MASTS[n] + 2.2, 0); }

    /** Appele par UraniumStorage a chaque tick du point d'acces. */
    static void tick(ServerLevel l, BlockPos p, BlockEntity be) {
        long now = l.getGameTime() + p.hashCode();
        if (Math.floorMod(now, 10L) != 0 || !(be instanceof Container c)) return;
        CompoundTag d = be.getPersistentData();
        UraniumStorage.Network n = UraniumStorage.Networks.get(l, p);
        // loin ou depuis une autre dimension : le reseau doit rester charge pour repondre
        if (Math.floorMod(now, 40L) == 0) { UraniumCards.keep(l, p, UraniumCards.anywhere(c) || UraniumStorage.range(c) > UraniumCards.FAR ? UraniumCards.chunks(p, n.members) : java.util.Set.of()); }
        int lv = level(l, p), was = d.getIntOr("rlLevel", 0), cards = UraniumStorage.rangeCards(c);
        boolean on = n.online(), lit = d.getBooleanOr("rlOnline", false);
        if (lv != was || on != lit || cards != d.getIntOr("rlCards", -1)) {
            d.putInt("rlLevel", lv);
            d.putBoolean("rlOnline", on);
            d.putInt("rlCards", cards);
            sync(l, p, be);
            Vec3 t = top(l, p);
            if (lv > was) { sound(l, p, "block.piston.extend", 1, 0.6f); sound(l, p, "block.smithing_table.use", 1, 0.7f); UraniumVfx.play(l, UraniumVfx.FLARE, t, Vec3.ZERO, 1 + lv, CYAN); }
            if (on != lit) { sound(l, p, on ? "block.beacon.activate" : "block.beacon.deactivate", 0.8f, on ? 1.5f : 1.2f); if (on) UraniumVfx.play(l, UraniumVfx.EMBERS, t, Vec3.ZERO, 0.5, CYAN); }
        }
        if (!on && lv > 0 && Math.floorMod(now, 40L) == 0) UraniumVfx.play(l, UraniumVfx.CRACKLE, top(l, p).add(0, -0.5, 0), new Vec3(0, -0.03, 0), 1.2, UraniumVfx.FAULT);
        if (on && lv > 0 && Math.floorMod(now, 80L) == 0) pulse(l, n, p, true, CYAN);
    }

    private static void sync(ServerLevel l, BlockPos p, BlockEntity be) { be.setChanged(); l.sendBlockUpdated(p, be.getBlockState(), be.getBlockState(), 2); }

    /** Le relais emet pendant une seconde et demie. */
    static void busy(ServerLevel l, BlockPos p) {
        BlockEntity be = l.getBlockEntity(p);
        if (be == null) return;
        long until = be.getPersistentData().getLongOr("rlBusy", 0), now = l.getGameTime();
        be.getPersistentData().putLong("rlBusy", now + 30);
        if (until < now + 10) sync(l, p, be); // pas un paquet par clic
    }

    private static void sound(ServerLevel l, BlockPos p, String id, float vol, float pitch) { UraniumReactor.sound(l, p, "minecraft:" + id, SoundSource.BLOCKS, vol, pitch); }

    // ================================================================== terminal <-> relais
    private static Vec3 hand(ServerPlayer p) { Vec3 v = p.getLookAngle(); return p.getEyePosition().add(v.scale(0.7)).add(v.cross(new Vec3(0, 1, 0)).normalize().scale(0.25)).add(0, -0.25, 0); }

    /** Trait de donnees. De loin, on ne dessine que les deux bouts : le milieu serait hors de vue. */
    static void link(ServerLevel l, Vec3 a, Vec3 b, double size) {
        Vec3 v = b.subtract(a);
        if (v.length() < 26) { UraniumVfx.play(l, UraniumVfx.LINK, a, v, size, CYAN); return; }
        Vec3 d = v.normalize().scale(6);
        UraniumVfx.play(l, UraniumVfx.LINK, a, d, size, CYAN);
        UraniumVfx.play(l, UraniumVfx.LINK, b.subtract(d), d, size, CYAN);
    }

    static void linked(ServerPlayer p, BlockPos ap) {
        ServerLevel l = p.level();
        Vec3 t = top(l, ap);
        link(l, hand(p), t, 1.6);
        UraniumBosses.bolt(l, hand(p), t, 7, CYAN);
        sound(l, ap, "block.respawn_anchor.charge", 0.8f, 1.7f);
        sound(l, ap, "block.amethyst_block.chime", 1, 1.4f);
        busy(l, ap);
    }

    static void opened(ServerPlayer p, ServerLevel home, BlockPos ap) {
        ServerLevel l = p.level();
        if (home != l) { UraniumVfx.play(l, UraniumVfx.FLARE, hand(p), Vec3.ZERO, 0.5, 0xB06CFF); sound(l, p.blockPosition(), "block.portal.trigger", 0.15f, 2f); busy(home, ap); return; }
        link(l, hand(p), top(l, ap), 0.8);
        sound(l, p.blockPosition(), "block.note_block.bit", 0.4f, 1.8f);
        busy(l, ap);
        pulse(l, UraniumStorage.Networks.get(l, ap), ap, true, CYAN);
    }

    static void refused(ServerPlayer p) {
        UraniumVfx.play(p.level(), UraniumVfx.CRACKLE, hand(p), Vec3.ZERO, 0.6, UraniumVfx.FAULT);
        sound(p.level(), p.blockPosition(), "block.note_block.bit", 0.4f, 0.5f);
    }

    /** Un transfert depuis le terminal sans fil. */
    static void moved(ServerPlayer p, ServerLevel home, BlockPos ap) {
        ServerLevel l = p.level();
        if (home != l) { UraniumVfx.play(l, UraniumVfx.EMBERS, hand(p), Vec3.ZERO, 0.3, 0xB06CFF); busy(home, ap); return; }
        Vec3 h = hand(p), t = top(l, ap), d = t.subtract(h);
        UraniumVfx.play(l, UraniumVfx.STREAM, h, d.normalize().scale(Math.min(5, d.length())), 3, CYAN);
        busy(l, ap);
        pulse(l, UraniumStorage.Networks.get(l, ap), ap, true, CYAN);
    }

    /** Anneaux de portee, pour ce joueur seulement. */
    static void scan(ServerPlayer p, BlockPos ap, Container be) {
        UraniumBosses.toPlayer(p, UraniumBosses.SCAN, Vec3.atBottomCenterOf(ap), Math.min(UraniumCards.FAR, UraniumStorage.range(be)), UraniumStorage.rangeCards(be), level(p.level(), ap), 170, UraniumStorage.Networks.get(p.level(), ap).online() ? CYAN : UraniumVfx.FAULT);
        sound(p.level(), ap, "block.conduit.ambient.short", 1, 1.6f);
    }

    // ================================================================== impulsions le long des cables
    private static final class Pulse {
        final ServerLevel l; final List<BlockPos> way; final int color; int i, wait;
        Pulse(ServerLevel l, List<BlockPos> way, int color) { this.l = l; this.way = way; this.color = color; }
    }
    private static final List<Pulse> LIVE = new ArrayList<>();
    private static final Map<BlockPos, Long> LAST = new HashMap<>();

    /** Une lumiere entre un appareil et le controleur ; inward : vers le controleur. Une fois par seconde et par appareil, seulement si quelqu'un peut la voir. */
    static void pulse(ServerLevel l, UraniumStorage.Network n, BlockPos from, boolean inward, int color) {
        long now = l.getGameTime();
        if (LIVE.size() >= PULSES || n.controllers.isEmpty() || now - LAST.getOrDefault(from, -99L) < 20 && now >= LAST.getOrDefault(from, 0L)) return;
        Vec3 c = Vec3.atCenterOf(from);
        if (l.players().stream().noneMatch(p -> p.position().distanceToSqr(c) < NEAR * NEAR)) return;
        List<BlockPos> way = way(l, n, from);
        if (way.size() < 2) return;
        if (LAST.size() > 512) LAST.clear();
        LAST.put(from.immutable(), now);
        LIVE.add(new Pulse(l, inward ? way : way.reversed(), color));
    }

    /** Chemin d'un appareil au controleur, par les blocs du reseau. L'arbre des chemins est calcule une fois par reseau (il est refait quand un bloc change). */
    static List<BlockPos> way(Level l, UraniumStorage.Network n, BlockPos from) {
        if (n.parents == null) {
            n.parents = new HashMap<>();
            ArrayDeque<BlockPos> q = new ArrayDeque<>();
            BlockPos c = n.controllers.getFirst();
            q.add(c);
            n.parents.put(c, c);
            while (!q.isEmpty()) {
                BlockPos p = q.poll();
                for (Direction d : Direction.values()) { BlockPos o = p.relative(d); if (n.members.contains(o) && !n.parents.containsKey(o)) { n.parents.put(o, p); q.add(o); } }
            }
        }
        List<BlockPos> out = new ArrayList<>();
        for (BlockPos p = from; p != null && out.size() < PATH; p = n.parents.get(p)) { out.add(p); if (p.equals(n.parents.get(p))) break; }
        return out;
    }

    @SubscribeEvent
    public static void onLevel(LevelTickEvent.Post e) {
        if (LIVE.isEmpty() || !(e.getLevel() instanceof ServerLevel l)) return;
        for (Iterator<Pulse> it = LIVE.iterator(); it.hasNext(); ) {
            Pulse u = it.next();
            if (u.l != l || --u.wait > 0) continue;
            if (u.i >= u.way.size() - 1) { it.remove(); continue; }
            BlockPos a = u.way.get(u.i), step = u.way.get(u.i + 1).subtract(a);
            int run = 1;
            while (run < 4 && u.i + run + 1 < u.way.size() && u.way.get(u.i + run + 1).subtract(u.way.get(u.i + run)).equals(step)) run++; // un seul paquet par ligne droite
            Vec3 side = step.getY() == 0 ? new Vec3(0, 0.27, 0) : new Vec3(0.27, 0, 0); // a la surface du cable, pas dedans
            UraniumVfx.play(l, UraniumVfx.STREAM, Vec3.atCenterOf(a).add(side), new Vec3(step.getX(), step.getY(), step.getZ()).scale(run), 3, u.color);
            u.i += run;
            u.wait = Math.max(1, Math.round(run * 2.5f));
        }
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent e) { LIVE.clear(); LAST.clear(); SEEN.clear(); }

    // ================================================================== signal du terminal tenu : en ligne ou non
    public record Signal(boolean on) implements CustomPacketPayload {
        public static final Type<Signal> TYPE = new Type<>(UraniumReactor.id("relay_signal"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Signal> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, Signal::on, Signal::new);
        @Override public Type<Signal> type() { return TYPE; }
    }
    private static final Map<Player, Boolean> SEEN = new WeakHashMap<>();

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) { e.registrar("relay1").playToClient(Signal.TYPE, Signal.CODEC, (p, ctx) -> ctx.enqueueWork(() -> Client.signal = p.on)); }

    @SubscribeEvent
    public static void onPlayer(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 15 != 0) return;
        ItemStack s = UraniumStorage.is(p.getMainHandItem(), UraniumStorage.WIRELESS_TERMINAL) ? p.getMainHandItem() : p.getOffhandItem();
        UraniumStorage.Binding b = UraniumStorage.is(s, UraniumStorage.WIRELESS_TERMINAL) ? s.get(UraniumStorage.BINDING) : null;
        if (b == null) return;
        boolean on = UraniumStorage.TerminalMenu.wirelessProblem(p, BlockPos.of(b.pos()), b.dim()) == null;
        if (Boolean.valueOf(on).equals(SEEN.put(p, on)) && p.tickCount % 150 != 0) return;
        PacketDistributor.sendToPlayer(p, new Signal(on));
    }

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        static boolean signal;

        /** Propriete « uranium:relay_signal » du modele d'objet : l'ecran du terminal montre le reseau, ou une croix. */
        public record SignalProperty() implements ConditionalItemModelProperty {
            static final MapCodec<SignalProperty> CODEC = MapCodec.unit(new SignalProperty());
            @Override public boolean get(ItemStack s, @Nullable ClientLevel l, @Nullable LivingEntity who, int seed, ItemDisplayContext ctx) { return signal; }
            @Override public MapCodec<SignalProperty> type() { return CODEC; }
        }

        @SubscribeEvent
        public static void properties(RegisterConditionalItemModelPropertyEvent e) { e.register(UraniumReactor.id("relay_signal"), SignalProperty.CODEC); }

        @SubscribeEvent
        public static void logout(ClientPlayerNetworkEvent.LoggingOut e) { signal = false; }

        @SubscribeEvent
        public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) { e.registerLayerDefinition(ModelRelayHead.LAYER_LOCATION, ModelRelayHead::createBodyLayer); }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void renderers(EntityRenderersEvent.RegisterRenderers e) { e.registerBlockEntityRenderer(UraniumModBlockEntities.WIRELESS_ACCESS_POINT.get(), Draw::new); }

        // ------------------------------------------------------------------ portee : anneaux poses sur le terrain
        private static double ground(Level l, double x, double z, double y) { int h = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor(x), Mth.floor(z)); return h <= l.getMinY() ? y : h + 0.08; }

        /** f.a : portee ; f.b : cartes ; f.c : niveau du relais. Un anneau par carte, une vague qui part du relais, un balayage. */
        static void scan(UraniumBosses.Client.Pen p, Vec3 c, UraniumBosses.Fx f, double age, int dur) {
            Level l = Minecraft.getInstance().level;
            if (l == null) return;
            double al = Math.min(1, age / 8) * Math.min(1, (dur - age) / 26), range = f.a(), wave = range * ((age % 56) / 56), grow = Math.min(1, age / 30);
            for (int k = 0; k <= (int) f.b(); k++) { boolean last = k == (int) f.b(); ring(p, l, c, (32 + 16 * k) * grow, last ? 1.5 + 0.35 * f.b() : 0.35, f.color(), al * (last ? 0.95 : 0.35), last); }
            ring(p, l, c, wave, 0.9, UraniumBosses.Client.mix(f.color(), 0xFFFFFF, 0.5), al * (1 - 0.7 * wave / range), false);
            ring(p, l, c, Math.max(0.5, wave - 2.2), 0.4, f.color(), al * 0.4 * (1 - wave / range), false);
            double a = age * 0.075; // balayage, avec sa trainee
            for (int t = 0; t < 7; t++) {
                Vec3 prev = null;
                double q = a - t * 0.035;
                for (double r = 1.5; r <= range * grow; r += 2.5) {
                    double x = c.x + Math.cos(q) * r, z = c.z + Math.sin(q) * r;
                    Vec3 v = new Vec3(x, ground(l, x, z, c.y), z);
                    if (prev != null && Math.abs(prev.y - v.y) < 9 && v.distanceToSqr(p.cam()) < 10000) p.line(prev, v, 0.07, UraniumBosses.Client.col(f.color(), al * (0.7 - t * 0.1)), UraniumBosses.Client.col(f.color(), al * (0.7 - t * 0.1)));
                    prev = v;
                }
            }
        }

        private static void ring(UraniumBosses.Client.Pen p, Level l, Vec3 c, double r, double h, int color, double al, boolean dashed) {
            int n = (int) Mth.clamp(r * 2.4, 24, 220), full = UraniumBosses.Client.col(color, al), none = UraniumBosses.Client.col(color, 0);
            Vec3 prev = null;
            for (int i = 0; i <= n; i++) {
                double a = Math.PI * 2 * i / n, x = c.x + Math.cos(a) * r, z = c.z + Math.sin(a) * r;
                Vec3 v = new Vec3(x, ground(l, x, z, c.y), z);
                if (prev != null && (!dashed || i % 4 != 0) && v.distanceToSqr(p.cam()) < 12000 && Math.abs(v.y - prev.y) < 12) {
                    p.quad(prev, v, v.add(0, h, 0), prev.add(0, h, 0), full, full, none, none);
                    p.line(prev, v, 0.09, full, full);
                }
                prev = v;
            }
        }

        // ------------------------------------------------------------------ tete animee
        static final class State extends BlockEntityRenderState {
            boolean foot; // le pied (antenne, cartes) ou la tete du mat : deux etats distincts, car le jeu dessine plus tard
            int level, cards, light, glow;
            double deploy, yaw, spin, pitch;
        }

        static final class Body extends Model<State> {
            private final ModelPart whip, tube, yoke, head, ringA, ringB;
            private final ModelPart[] card = new ModelPart[4], petal = new ModelPart[8];
            Body(ModelPart root) {
                super(root, RenderTypes::entityCutout);
                whip = root.getChild("whip");
                tube = root.getChild("tube");
                ModelPart hub = tube.getChild("hub");
                yoke = hub.getChild("yoke");
                head = yoke.getChild("head");
                ringA = hub.getChild("ringA");
                ringB = hub.getChild("ringB");
                for (int i = 0; i < 4; i++) card[i] = root.getChild("card" + i);
                for (int i = 0; i < 8; i++) petal[i] = head.getChild("petal" + i);
            }

            @Override
            public void setupAnim(State s) {
                super.setupAnim(s);
                boolean foot = s.foot;
                whip.visible = foot && s.level == 0;
                for (int i = 0; i < 4; i++) card[i].visible = foot && i < s.cards;
                tube.visible = !foot;
                if (foot) return;
                float d = (float) s.deploy;
                tube.y -= 12 * d; // le dernier etage du mat sort
                yoke.yRot = (float) s.yaw;
                head.xRot = (float) Math.toRadians(-90 + 55 * d) + (float) s.pitch; // replie : l'antenne regarde le ciel, fermee
                for (ModelPart p : petal) p.xRot = (float) Math.toRadians(Mth.lerp(d, 78, 24));
                for (ModelPart[] r : new ModelPart[][]{{ringA}, {ringB}}) { r[0].visible = d > 0.35f && (s.level == 2 || r[0] == ringB); float k = Mth.clamp((d - 0.35f) / 0.65f, 0.01f, 1); r[0].xScale = r[0].yScale = r[0].zScale = k; }
                ringA.yRot = (float) s.spin;
                ringA.xRot = 0.32f + 0.08f * (float) Math.sin(s.spin * 0.7);
                ringB.yRot = (float) -s.spin * 1.4f;
                ringB.zRot = 0.42f + 0.08f * (float) Math.cos(s.spin * 0.6);
            }
        }

        private static Body[] shown;
        /** Le relais deploye et en service, pour le plan de montage. */
        static void preview(int level, float t, PoseStack ps, SubmitNodeCollector out) {
            if (shown == null) { var set = net.minecraft.client.Minecraft.getInstance().getEntityModels(); shown = new Body[]{new Body(set.bakeLayer(ModelRelayHead.LAYER_LOCATION)), new Body(set.bakeLayer(ModelRelayHead.LAYER_LOCATION))}; }
            State low = new State(), top = new State();
            low.foot = true;
            low.level = top.level = level;
            top.deploy = 1;
            top.yaw = t * 0.012;
            top.spin = t * 0.05;
            top.pitch = Math.sin(t * 0.03) * 0.04;
            Draw.draw(shown[0], low, ps, out, 0, 0xF000F0, 0xFF000000 | CYAN);
            Draw.draw(shown[1], top, ps, out, MASTS[level] + 1, 0xF000F0, 0xFF000000 | CYAN);
        }

        static final class Draw implements BlockEntityRenderer<BlockEntity, State> {
            private static final Identifier TEX = UraniumReactor.id("textures/entities/relay_head.png"), GLOW = UraniumReactor.id("textures/entities/relay_head_glow.png");
            private static final Map<BlockEntity, double[]> MOVE = new WeakHashMap<>(); // deploiement, cap, rotation des anneaux, dernier instant
            private final Body foot, top;

            Draw(BlockEntityRendererProvider.Context c) { foot = new Body(c.bakeLayer(ModelRelayHead.LAYER_LOCATION)); top = new Body(c.bakeLayer(ModelRelayHead.LAYER_LOCATION)); }

            @Override public State createRenderState() { return new State(); }

            @Override
            public void extractRenderState(BlockEntity be, State s, float part, Vec3 cam, ModelFeatureRenderer.@Nullable CrumblingOverlay crack) {
                BlockEntityRenderState.extractBase(be, s, crack);
                Level l = be.getLevel();
                if (l == null) return;
                CompoundTag d = be.getPersistentData();
                s.level = level(l, be.getBlockPos());
                s.cards = be instanceof Container c ? UraniumStorage.rangeCards(c) : 0;
                boolean on = d.getBooleanOr("rlOnline", false), busy = on && d.getLongOr("rlBusy", 0) > l.getGameTime();
                double now = l.getGameTime() + part;
                double[] m = MOVE.computeIfAbsent(be, k -> new double[]{on ? 1 : 0, be.getBlockPos().hashCode() % 7, 0, now});
                double dt = Mth.clamp(now - m[3], 0, 10);
                m[3] = now;
                m[0] += (on ? 1 - m[0] : -m[0]) * (1 - Math.exp(-dt / 12));
                m[1] += dt * (busy ? 0.05 : 0.012) * m[0];
                m[2] += dt * (busy ? 0.24 : 0.05) * m[0];
                s.deploy = m[0];
                s.yaw = m[1];
                s.spin = m[2];
                s.pitch = busy ? Math.sin(now * 0.5) * 0.05 : Math.sin(now * 0.03) * 0.04 * m[0];
                double pulse = busy ? 0.75 + 0.25 * Math.sin(now * 1.4) : on ? 0.82 + 0.18 * Math.sin(now * 0.12) : Math.floorMod((long) now, 24L) < 5 ? 0.9 : 0.12;
                int rgb = on ? busy ? 0xC9F6FF : CYAN : UraniumVfx.FAULT;
                s.glow = 0xFF000000 | (int) ((rgb >> 16 & 255) * pulse) << 16 | (int) ((rgb >> 8 & 255) * pulse) << 8 | (int) ((rgb & 255) * pulse);
                s.light = LevelRenderer.getLightCoords(l, be.getBlockPos().above(s.level == 0 ? 1 : MASTS[s.level] + 1));
            }

            @Override
            public void submit(State s, PoseStack ps, SubmitNodeCollector out, CameraRenderState cam) {
                State low = new State();
                low.foot = true;
                low.level = s.level;
                low.cards = s.cards;
                draw(foot, low, ps, out, 0, s.lightCoords, s.glow);
                if (s.level > 0) draw(top, s, ps, out, MASTS[s.level] + 1, s.light, s.glow);
            }

            /** y : bas du bloc d'ou part la piece, en blocs au-dessus du pied. */
            private static void draw(Body b, State s, PoseStack ps, SubmitNodeCollector out, double y, int light, int tint) {
                ps.pushPose();
                ps.translate(0.5, y, 0.5);
                ps.scale(-1, -1, 1);
                ps.translate(0, -1.5, 0);
                out.submitModel(b, s, ps, TEX, light, OverlayTexture.NO_OVERLAY, 0, null);
                out.submitModel(b, s, ps, RenderTypes.eyes(GLOW), light, OverlayTexture.NO_OVERLAY, tint, null, 0, null);
                ps.popPose();
            }

            @Override public AABB getRenderBoundingBox(BlockEntity be) { return new AABB(be.getBlockPos()).inflate(2, 0, 2).expandTowards(0, 6, 0); }
            @Override public boolean shouldRenderOffScreen() { return true; }
            @Override public int getViewDistance() { return 96; }
        }
    }
}
