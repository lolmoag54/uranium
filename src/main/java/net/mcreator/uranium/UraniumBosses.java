package net.mcreator.uranium;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.WeakHashMap;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.mcreator.uranium.entity.BakelEntity;
import net.mcreator.uranium.entity.DemonCoreEntity;
import net.mcreator.uranium.entity.OrlogarEntity;
import net.mcreator.uranium.entity.UrielEntity;
import net.mcreator.uranium.entity.ThoriumbossEntity;
import net.mcreator.uranium.entity.VaelkorEntity;
import net.mcreator.uranium.entity.VesperEntity;
import net.mcreator.uranium.entity.YlemEntity;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Boss du mod (2026-12-22, demande de Paul : « un boss avec des attaques stylees, un peu comme un boss d'Elden Ring »).
 * Element MCreator « Code personnalise » verrouille.
 *
 * Cinq boss, tous de vrais elements MCreator (modele, texture, PV, animations modifiables dans MCreator) :
 *  - Vaelkor (element Vaelkor) : fin du systeme Uranium, ouvre Plastics.  Objet d'invocation : meltdown_sigil.
 *  - Donar, the Thorium Thunderer (element Thoriumboss, remplace le Lien Thorium-Uranium) : fin du Thorium. Objet d'invocation : fusion_beacon. Combat dans UraniumDonar.
 *  - Bakel, the Molten Colossus (element Bakel) : fin du systeme Plastics, ouvre Radium. Objet d'invocation : master_mold. Combat dans UraniumBakel.
 *  - Orlogar, the Radium Clockmaker (element Orlogar) : fin du systeme Radium, ouvre Polonium. Objet d'invocation : winding_key. Combat dans UraniumOrlogar.
 *  - Vesper, the Silent Dose (element Vesper) : fin du systeme Polonium. Objet d'invocation : masked_invitation. Combat dans UraniumVesper.
 *  - Rufus, the Demon Core (element DemonCore) : boss final. Combat dans UraniumRufus, dimension et ciel dans UraniumGroundZero.
 *  - Uriel, the First Light (element Uriel) : boss optionnel. Combat dans UraniumUriel, corps dans UraniumRig, dimension dans UraniumEmpyrean, cinematiques dans UraniumCinema.
 *  - Ylem, the First Matter (element Ylem) : boss ultime, reprend les formes de tous les autres. Combat dans UraniumYlem, dimension et invocation dans UraniumGenesis.
 *
 * Fonctionnement :
 *  - Les donnees d'entite MCreator « attack », « phase », « poise » sont synchronisees au client. Chaque animation MCreator
 *    a une procedure de condition « attack == N » : changer « attack » ici lance donc l'animation.
 *  - Invocation : l'objet emmene le joueur et ses voisins dans une salle generee, voir UraniumArenas (Rufus : UraniumGroundZero).
 *  - Fight = le cerveau cote serveur (un par boss) : choix de l'attaque, minutage en ticks, degats, effets.
 *  - Les coups d'epee touchent la ou la lame passe vraiment : Blade contient la position de la garde et de la pointe
 *    a chaque tick, calculee depuis les animations (si on change une animation d'epee, il faut regenerer la table).
 *  - Fx = paquet d'effets (anneaux, cercles au sol, rayons, titres...) dessine cote client dans Client.
 * Pour equilibrer : DMG_*, SOFT_CAP, POISE_*, et les PV dans l'element MCreator.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumBosses {
    public static final String MODID = "uranium";

    // ------------------------------------------------------------------ numeros d'attaque (= valeur de la donnee « attack »)
    static final int COMBO = 1, THRUST = 2, LEAP = 3, WAVE = 4, RAIN = 5, CRIT = 6, SPIN = 7, CLAW = 8, STEP = 9, PHASE = 10, STAGGER = 11, INTRO = 12, DEATH = 13;

    // ------------------------------------------------------------------ reglages
    /** Au-dela de SOFT_CAP degats par coup, le surplus est divise par 8 (l'epee en uranium fait 24 : le boss tiendrait 20 s sinon). */
    static final float SOFT_CAP = 8f, OVER = 0.125f, STAGGER_BONUS = 1.6f;
    static final float POISE_BASE = 3.5f, POISE_PER_DMG = 0.45f;
    static final double PLAYER_RANGE = 48;
    static final int RESET_TICKS = 400;
    static final int GREEN = 0x8DFF3C, PALE = 0xE9FFC4, ORANGE = 0xFF7A18, GOLD = 0xFFD44A, BLUE = 0x5AB8FF, RED = 0xFF4A2A;
    static final String SIGIL = "meltdown_sigil", BEACON = "fusion_beacon", GREATSWORD = "vaelkor_greatsword", FX_TAG = "uranium_fx", SUMMONED = "uranium_summoned";

    // ------------------------------------------------------------------ effets envoyes au client
    static final int RING = 0, CIRCLE = 1, LINE = 2, PILLAR = 3, BEAM = 4, SPHERE = 5, SHAKE = 6, TITLE = 7, RAYS = 8, IMPLODE = 9, FLASH = 10, ROTOR = 11, SECTOR = 12, LIFT = 13, ANCHOR = 14, BLACKOUT = 15, BOLT = 16, CLOUD = 17;
    /** Effets d'Uriel : plume lancee, epee de lumiere, aureole, arret du temps, compte a rebours, main qui saisit. */
    /** Duree de chaque replique en ticks, ecrite par tools/atelier/voix.js. */
    static final int[] TALK = {50, 131, 120, 68, 67, 110, 123, 97, 108, 125, 125, 127, 132, 91, 111, 157, 114, 83, 60, 93, 77, 23, 114, 89, 103, 61, 73, 93, 77, 61, 62, 71, 49, 74, 73, 61, 78, 94, 84, 53, 53, 55, 78, 74, 68, 57, 86, 86, 61, 62, 52, 73, 102, 71, 90, 97, 59, 50, 79, 50, 102, 141, 74, 61, 66, 87, 85, 38, 67, 67, 46, 46, 61, 74, 65};
    static final int QUILL = 20, SWORD = 21, HALO = 22, STOP = 23, COUNT = 24, HAND = 25, SPEECH = 26, SCAN = 27; // SCAN : portee du relais sans fil, dessinee par UraniumRelay

    public record Fx(int kind, double x, double y, double z, float a, float b, float c, int dur, int color, int style) implements CustomPacketPayload {
        public static final Type<Fx> TYPE = new Type<>(Identifier.fromNamespaceAndPath(MODID, "boss_fx"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Fx> CODEC = StreamCodec.of((buf, v) -> {
            buf.writeByte(v.kind);
            buf.writeDouble(v.x);
            buf.writeDouble(v.y);
            buf.writeDouble(v.z);
            buf.writeFloat(v.a);
            buf.writeFloat(v.b);
            buf.writeFloat(v.c);
            buf.writeVarInt(v.dur);
            buf.writeInt(v.color);
            buf.writeByte(v.style);
        }, buf -> new Fx(buf.readByte(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readFloat(), buf.readFloat(), buf.readFloat(), buf.readVarInt(), buf.readInt(), buf.readByte()));

        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) {
        e.registrar("bosses2").playToClient(Fx.TYPE, Fx.CODEC, (p, ctx) -> ctx.enqueueWork(() -> Client.accept(p)));
    }

    static void fx(ServerLevel l, int kind, Vec3 p, double a, double b, double c, int dur, int color) {
        PacketDistributor.sendToPlayersNear(l, null, p.x, p.y, p.z, 96, new Fx(kind, p.x, p.y, p.z, (float) a, (float) b, (float) c, dur, color, UraniumBossArt.style));
    }

    /** Eclair entre deux points. */
    static void bolt(ServerLevel l, Vec3 a, Vec3 b, int dur, int color) { fx(l, BOLT, a, b.x - a.x, b.y - a.y, b.z - a.z, dur, color); }

    static void toPlayer(ServerPlayer to, int kind, Vec3 p, double a, double b, double c, int dur, int color) {
        PacketDistributor.sendToPlayer(to, new Fx(kind, p.x, p.y, p.z, (float) a, (float) b, (float) c, dur, color, UraniumBossArt.style));
    }

    // ------------------------------------------------------------------ outils
    static boolean isBoss(Entity e) { return e instanceof VaelkorEntity || e instanceof ThoriumbossEntity || e instanceof DemonCoreEntity || e instanceof OrlogarEntity || e instanceof VesperEntity || e instanceof UrielEntity || e instanceof YlemEntity || e instanceof BakelEntity; }

    /** Donnee « poise » d'une forme empruntee par Ylem (une ombre a une posture negative). */
    static final int ASPECT = 1000;
    static boolean aspect(Entity e) { return poise(e) >= ASPECT; }
    /** Forme relevee en morceaux par Ylem dans sa deuxieme vie : meme cerveau, corps detruit (UraniumForgeClient.ruin, shader WRECK). */
    static final int WRECK = 2000;
    static boolean wreck(Entity e) { return poise(e) >= WRECK; }
    /** Releve en morceaux ET terrifie : les six devant leur pere, avant qu'il les avale (UraniumYlem.feast). */
    static final int COWER = 2001, CRAWL = 2002, ROLL = 2003, STAND = 2004, FLEE = 2005, HELD = 2006, TOP = 2007, BOTTOM = 2008, DRAG = 2009; // il se couvre, rampe, roule, essaie de se relever, s'enfuit, pend dans la main de son pere ; moitie du haut, moitie du bas ; tire en arriere

    static int attack(Entity e) {
        return e instanceof VaelkorEntity v ? v.getEntityData().get(VaelkorEntity.DATA_attack) : e instanceof ThoriumbossEntity t ? t.getEntityData().get(ThoriumbossEntity.DATA_attack) : e instanceof DemonCoreEntity d ? d.getEntityData().get(DemonCoreEntity.DATA_attack) : e instanceof OrlogarEntity o ? o.getEntityData().get(OrlogarEntity.DATA_attack) : e instanceof VesperEntity p ? p.getEntityData().get(VesperEntity.DATA_attack) : e instanceof UrielEntity u ? u.getEntityData().get(UrielEntity.DATA_attack) : e instanceof YlemEntity y ? y.getEntityData().get(YlemEntity.DATA_attack) : e instanceof BakelEntity k ? k.getEntityData().get(BakelEntity.DATA_attack) : 0;
    }

    /** Numero de l'attaque « mort » d'un boss (utilisable des deux cotes). */
    static int fightDeath(Entity e) { return e instanceof DemonCoreEntity ? UraniumRufus.DEATH : DEATH; }
    static int phase(Entity e) {
        return e instanceof VaelkorEntity v ? v.getEntityData().get(VaelkorEntity.DATA_phase) : e instanceof ThoriumbossEntity t ? t.getEntityData().get(ThoriumbossEntity.DATA_phase) : e instanceof DemonCoreEntity d ? d.getEntityData().get(DemonCoreEntity.DATA_phase) : e instanceof OrlogarEntity o ? o.getEntityData().get(OrlogarEntity.DATA_phase) : e instanceof VesperEntity p ? p.getEntityData().get(VesperEntity.DATA_phase) : e instanceof UrielEntity u ? u.getEntityData().get(UrielEntity.DATA_phase) : e instanceof YlemEntity y ? y.getEntityData().get(YlemEntity.DATA_phase) : e instanceof BakelEntity k ? k.getEntityData().get(BakelEntity.DATA_phase) : 0;
    }

    static int poise(Entity e) {
        return e instanceof VaelkorEntity v ? v.getEntityData().get(VaelkorEntity.DATA_poise) : e instanceof ThoriumbossEntity t ? t.getEntityData().get(ThoriumbossEntity.DATA_poise) : e instanceof DemonCoreEntity d ? d.getEntityData().get(DemonCoreEntity.DATA_poise) : e instanceof OrlogarEntity o ? o.getEntityData().get(OrlogarEntity.DATA_poise) : e instanceof VesperEntity p ? p.getEntityData().get(VesperEntity.DATA_poise) : e instanceof UrielEntity u ? u.getEntityData().get(UrielEntity.DATA_poise) : e instanceof YlemEntity y ? y.getEntityData().get(YlemEntity.DATA_poise) : e instanceof BakelEntity k ? k.getEntityData().get(BakelEntity.DATA_poise) : 0;
    }

    static void data(Entity e, int which, int val) {
        if (e instanceof VaelkorEntity v) v.getEntityData().set(which == 0 ? VaelkorEntity.DATA_attack : which == 1 ? VaelkorEntity.DATA_phase : VaelkorEntity.DATA_poise, val);
        else if (e instanceof ThoriumbossEntity t) t.getEntityData().set(which == 0 ? ThoriumbossEntity.DATA_attack : which == 1 ? ThoriumbossEntity.DATA_phase : ThoriumbossEntity.DATA_poise, val);
        else if (e instanceof DemonCoreEntity d) d.getEntityData().set(which == 0 ? DemonCoreEntity.DATA_attack : which == 1 ? DemonCoreEntity.DATA_phase : DemonCoreEntity.DATA_poise, val);
        else if (e instanceof OrlogarEntity o) o.getEntityData().set(which == 0 ? OrlogarEntity.DATA_attack : which == 1 ? OrlogarEntity.DATA_phase : OrlogarEntity.DATA_poise, val);
        else if (e instanceof VesperEntity p) p.getEntityData().set(which == 0 ? VesperEntity.DATA_attack : which == 1 ? VesperEntity.DATA_phase : VesperEntity.DATA_poise, val);
        else if (e instanceof UrielEntity u) u.getEntityData().set(which == 0 ? UrielEntity.DATA_attack : which == 1 ? UrielEntity.DATA_phase : UrielEntity.DATA_poise, val);
        else if (e instanceof BakelEntity k) k.getEntityData().set(which == 0 ? BakelEntity.DATA_attack : which == 1 ? BakelEntity.DATA_phase : BakelEntity.DATA_poise, val);
        else if (e instanceof YlemEntity y) y.getEntityData().set(which == 0 ? YlemEntity.DATA_attack : which == 1 ? YlemEntity.DATA_phase : YlemEntity.DATA_poise, val);
    }

    static Item item(String id) { return BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(MODID, id)); }

    static boolean holds(ItemStack s, String id) { return !s.isEmpty() && BuiltInRegistries.ITEM.getKey(s.getItem()).equals(Identifier.fromNamespaceAndPath(MODID, id)); }

    static void sound(Level l, Vec3 p, String id, float vol, float pitch) {
        if (UraniumBossArt.say(l, p, id, vol, pitch)) return; // le boss a son propre son
        SoundEvent s = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.withDefaultNamespace(id));
        if (s != null) l.playSound(null, p.x, p.y, p.z, s, SoundSource.HOSTILE, vol, pitch);
    }

    static Vec3 dir(float yaw) {
        double r = Math.toRadians(yaw);
        return new Vec3(-Math.sin(r), 0, Math.cos(r));
    }

    /** Point local (avant, droite, haut) d'un boss vers le monde. */
    static Vec3 local(Vec3 pos, float yaw, double f, double r, double u) {
        Vec3 d = dir(yaw);
        return new Vec3(pos.x + d.x * f - d.z * r, pos.y + u, pos.z + d.z * f + d.x * r);
    }

    static ParticleOptions dust(int color, float size) { return new DustParticleOptions(color, size); }

    static void parts(ServerLevel l, ParticleOptions o, Vec3 p, int n, double spread, double speed) {
        if (o.getType() == ParticleTypes.BLOCK) { // des eclats nes au visage d'un joueur lui boucheraient la vue
            for (ServerPlayer q : l.players()) if (q.getEyePosition().distanceToSqr(p) > 5) l.sendParticles(q, o, false, false, p.x, p.y, p.z, n, spread, spread, spread, speed);
            return;
        }
        UraniumVfx.puffs(l, o, p.x, p.y, p.z, n, spread, spread, spread, speed);
    }

    /** Hauteur du sol sous (ou juste au-dessus de) un point. */
    static double ground(Level l, double x, double y, double z) {
        HitResult h = l.clip(new ClipContext(new Vec3(x, y + 2.5, z), new Vec3(x, y - 8, z), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()));
        return h.getType() == HitResult.Type.MISS ? y : h.getLocation().y;
    }

    static BlockState floor(Level l, Vec3 p) {
        BlockState s = l.getBlockState(BlockPos.containing(p.x, p.y - 0.3, p.z));
        return s.isAir() || !s.getFluidState().isEmpty() ? Blocks.BLACKSTONE.defaultBlockState() : s;
    }

    static boolean valid(LivingEntity e) {
        return e.isAlive() && !isBoss(e) && !(e instanceof Player p && (p.isCreative() || p.isSpectator()));
    }

    /** Plus tard, avec le meme style (UraniumBossArt) qu'au moment de la demande. */
    static void later(int ticks, Runnable r) {
        int s = UraniumBossArt.style;
        UraniumMod.queueServerWork(Math.max(1, ticks), s == 0 ? r : () -> UraniumBossArt.with(s, r));
    }

    // ------------------------------------------------------------------ blocs decoratifs (Display) : pics de corium, rochers souleves
    static ListTag floats(double... v) {
        ListTag t = new ListTag();
        for (double d : v) t.add(FloatTag.valueOf((float) d));
        return t;
    }

    /** Duree d'interpolation des deplacements du prochain bloc decoratif cree (briques lancees). */
    static int slide;
    /** Le prochain bloc decoratif tourne autour de son centre (engrenages) au lieu de sa base. */
    static boolean middle;

    static void display(ServerLevel l, Entity e, Vec3 p, BlockState st, double sx, double sy, double sz, double ty, double yaw, double tilt, int interp, boolean bright) {
        CompoundTag t = new CompoundTag();
        ListTag pos = new ListTag();
        pos.add(DoubleTag.valueOf(p.x));
        pos.add(DoubleTag.valueOf(p.y));
        pos.add(DoubleTag.valueOf(p.z));
        t.put("Pos", pos);
        CompoundTag bs = new CompoundTag();
        bs.putString("Name", BuiltInRegistries.BLOCK.getKey(st.getBlock()).toString());
        t.put("block_state", bs);
        org.joml.Quaternionf q = new org.joml.Quaternionf().rotateY((float) yaw).rotateX((float) tilt);
        org.joml.Vector3f o = q.transform(new org.joml.Vector3f((float) (-sx / 2), middle ? (float) (-sy / 2) : 0, (float) (-sz / 2)));
        CompoundTag tr = new CompoundTag();
        tr.put("left_rotation", floats(q.x, q.y, q.z, q.w));
        tr.put("right_rotation", floats(0, 0, 0, 1));
        tr.put("scale", floats(sx, sy, sz));
        tr.put("translation", floats(o.x, o.y + ty, o.z));
        t.put("transformation", tr);
        t.putInt("interpolation_duration", interp);
        t.putInt("start_interpolation", 0);
        t.putInt("teleport_duration", slide);
        t.putFloat("view_range", 2f);
        if (bright) {
            CompoundTag b = new CompoundTag();
            b.putInt("sky", 15);
            b.putInt("block", 15);
            t.put("brightness", b);
        }
        ListTag tags = new ListTag();
        tags.add(net.minecraft.nbt.StringTag.valueOf(FX_TAG));
        t.put("Tags", tags);
        e.load(TagValueInput.create(ProblemReporter.DISCARDING, l.registryAccess(), t));
    }

    /** Un bloc qui jaillit du sol puis se retracte. */
    static void spike(ServerLevel l, Vec3 p, BlockState st, double w, double h, double yaw, double tilt, int life, boolean bright) {
        Entity e = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED);
        if (e == null) return;
        display(l, e, p, st, w, h, w, -h - 0.2, yaw, tilt, 0, bright);
        l.addFreshEntity(e);
        later(2, () -> { if (!e.isRemoved()) display(l, e, p, st, w, h, w, -h * 0.12, yaw, tilt, 2, bright); });
        later(2 + life, () -> { if (!e.isRemoved()) display(l, e, p, st, w * 0.6, h, w * 0.6, -h - 0.4, yaw, tilt, 6, bright); });
        later(10 + life, e::discard);
    }

    /** Anneau de rochers arraches au sol (blocs copies du terrain, rien n'est casse). */
    static void rocks(ServerLevel l, Vec3 c, double r, int n, int life, Random rnd) {
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n + rnd.nextDouble() * 0.3, x = c.x + Math.cos(a) * r, z = c.z + Math.sin(a) * r;
            Vec3 p = new Vec3(x, ground(l, x, c.y, z), z);
            spike(l, p, floor(l, p), 0.6 + rnd.nextDouble() * 0.6, 0.7 + rnd.nextDouble() * 0.7, -a + Math.PI / 2, 0.5 + rnd.nextDouble() * 0.4, life + rnd.nextInt(8), false);
        }
    }

    /** Eruption de corium : pic sombre + colonne de lumiere + degats. */
    static void erupt(ServerLevel l, LivingEntity src, Vec3 at, double radius, float dmg, int color, Set<Entity> once, Random rnd) {
        Vec3 p = new Vec3(at.x, ground(l, at.x, at.y, at.z), at.z);
        double yaw = rnd.nextDouble() * 6.28;
        spike(l, p, (rnd.nextInt(3) == 0 ? Blocks.MAGMA_BLOCK : Blocks.BLACKSTONE).defaultBlockState(), 0.55 + rnd.nextDouble() * 0.35, 1.5 + rnd.nextDouble() * 1.1, yaw, 0.15 + rnd.nextDouble() * 0.35, 9 + rnd.nextInt(5), false);
        fx(l, PILLAR, p, radius * 0.75, 3.4, 0, 9, color);
        if (UraniumBossArt.style > 0) UraniumBossArt.scar(l, p, radius * 0.95, 34 + rnd.nextInt(16), color);
        parts(l, new BlockParticleOption(ParticleTypes.BLOCK, floor(l, p)), p.add(0, 0.3, 0), 12, 0.4, 0.2);
        parts(l, dust(color, 1.6f), p.add(0, 0.9, 0), 8, 0.35, 0.02);
        sound(l, p, "block.lava.extinguish", 0.5f, 0.6f + rnd.nextFloat() * 0.3f);
        sound(l, p, "entity.evoker_fangs.attack", 0.8f, 0.6f);
        for (LivingEntity t : l.getEntitiesOfClass(LivingEntity.class, new AABB(p.x - radius, p.y - 0.5, p.z - radius, p.x + radius, p.y + 2.6, p.z + radius))) {
            if (t == src || once.contains(t) || !(src instanceof Player ? t.isAlive() && !(t instanceof Player) : valid(t))) continue;
            once.add(t);
            hurt(l, src, t, dmg, new Vec3(0, 0.45, 0), 15);
        }
    }

    /** Ligne d'eruptions qui avance (vague de corium). */
    static void fissure(ServerLevel l, LivingEntity src, Vec3 from, float yaw, int length, float dmg, int color) {
        Set<Entity> once = new HashSet<>();
        Random rnd = new Random();
        Vec3 d = dir(yaw);
        for (int i = 1; i <= length; i++) {
            int k = i;
            later(i, () -> { if (src.isAlive()) erupt(l, src, from.add(d.x * (1.5 + k * 1.05), 0, d.z * (1.5 + k * 1.05)), 1.25, dmg, color, once, rnd); });
        }
    }

    static boolean hurt(ServerLevel l, LivingEntity src, LivingEntity t, float dmg, Vec3 push, double dose) {
        if (isBoss(src) && poise(src) < 0) dmg *= 0.6f; // ombres invoquees par Rufus
        if (src instanceof YlemEntity || aspect(src)) dmg *= UraniumYlem.force(src);
        else if (isBoss(src)) dmg *= UraniumSquad.HIT[fight((Mob) src).squad];
        boolean ok = t.hurtServer(l, src instanceof Player p ? l.damageSources().playerAttack(p) : l.damageSources().mobAttack(src), dmg);
        if (!ok) return false;
        double res = 1 - Math.min(0.8, t.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE));
        t.setDeltaMovement(t.getDeltaMovement().scale(0.4).add(push.scale(res)));
        t.hurtMarked = true;
        if (UraniumBossArt.style > 0) UraniumBossArt.struck(l, t, push);
        else parts(l, dust(src instanceof UrielEntity ? 0xFFE2A0 : src instanceof BakelEntity ? UraniumBakel.AMBER : GREEN, 1.3f), t.position().add(0, t.getBbHeight() * 0.6, 0), 10, 0.3, 0.05);
        // chaque coup irradie un peu (la combinaison anti-radiation protege)
        if (t instanceof ServerPlayer sp && dose > 0 && !sp.isCreative())
            sp.setData(UraniumRadiation.DOSE, Math.min(1000, sp.getData(UraniumRadiation.DOSE) + dose * (1 - UraniumRadiation.suitPieces(sp) * 0.25)));
        return true;
    }

    // ------------------------------------------------------------------ trajectoire de la lame de Vaelkor (centiemes de bloc : garde avant/droite/haut, pointe avant/droite/haut)
    static final class Blade {
        static final short[] COMBO = { 28, 130, 157, 276, 256, -11, 38, 147, 167, 277, 325, 36, 44, 173, 184, 251, 412, 108, 40, 203, 211, 186, 493, 193, 22, 231, 245, 87, 548, 281, -8, 250, 284, -25, 565, 364, -45, 255, 324, -130, 547, 440, -80, 247, 361, -215, 503, 509, -108, 230, 391, -273, 447, 567, -127, 211, 412, -307, 395, 610, -168, 150, 442, -377, 226, 679, -189, 115, 443, -412, 135, 678, -161, 169, 428, -374, 279, 647, 12, 259, 379, 11, 550, 524, 234, 95, 291, 554, 154, 280, 147, -143, 257, 264, -438, 186, 24, -177, 272, -80, -482, 233, -18, -169, 286, -184, -448, 274, -31, -164, 297, -207, -437, 306, -29, -164, 307, -188, -446, 336, -22, -165, 318, -153, -458, 368, -19, -162, 330, -130, -459, 403, -53, -139, 346, -213, -403, 450, -63, -126, 356, -237, -373, 479, 13, -167, 341, -24, -473, 443, 184, -116, 289, 410, -348, 303, 216, 135, 248, 512, 249, 177, 16, 271, 258, 61, 583, 176, -99, 259, 293, -204, 564, 257, -120, 249, 331, -257, 543, 357, -105, 244, 380, -228, 523, 493, -77, 220, 439, -176, 445, 651, -65, 168, 491, -169, 290, 774, -82, 106, 518, -225, 107, 810, -116, 46, 520, -304, -63, 762, -163, -10, 492, -391, -194, 631, -204, -42, 439, -455, -248, 457, -230, -46, 385, -485, -230, 304, -239, -32, 356, -497, -181, 225, -235, -12, 367, -513, -133, 250, -117, 30, 498, -390, -52, 654, 196, 53, 436, 333, 11, 728, 259, 37, 154, 577, -21, 117, 213, 29, 80, 509, -42, -35, 202, 26, 70, 503, -45, -30, 204, 24, 68, 508, -43, -25, 213, 24, 72, 518, -39, -21, 223, 25, 80, 528, -33, -15, 228, 29, 91, 533, -24, -9, 224, 36, 98, 527, -12, -10, 215, 42, 100, 516, -1, -15, 203, 51, 105, 504, 17, -15, 188, 63, 111, 487, 40, -16, 170, 76, 117, 467, 68, -16, 150, 89, 124, 444, 99, -14, 128, 101, 131, 417, 132, -14, 104, 112, 138, 386, 166, -14, 81, 120, 144, 355, 196, -14, 59, 126, 149, 323, 222, -14, 41, 129, 154, 296, 242, -13, 28, 130, 157, 276, 256, -11 };
        static final short[] THRUST = { 28, 130, 157, 276, 256, -11, 21, 137, 161, 259, 296, 5, 12, 145, 167, 228, 344, 29, -1, 152, 175, 184, 392, 56, -16, 157, 185, 126, 431, 84, -32, 159, 195, 63, 457, 108, -47, 157, 204, 2, 469, 127, -60, 154, 214, -51, 470, 140, -69, 149, 222, -93, 465, 149, -76, 144, 228, -123, 457, 155, -80, 140, 233, -143, 450, 158, -85, 135, 237, -162, 442, 165, -92, 127, 241, -190, 428, 168, -99, 119, 243, -221, 411, 168, -105, 110, 244, -251, 390, 166, -111, 103, 244, -276, 371, 162, -114, 99, 242, -292, 358, 157, -115, 99, 238, -295, 354, 150, -112, 105, 232, -283, 366, 141, -102, 120, 223, -238, 397, 122, 51, 207, 181, 176, 496, 99, 286, 88, 226, 605, 146, 216, 311, -20, 271, 625, -96, 301, 308, -42, 281, 612, -150, 322, 305, -55, 287, 601, -179, 338, 304, -60, 290, 595, -193, 348, 304, -60, 290, 594, -193, 351, 306, -53, 287, 599, -181, 347, 308, -42, 282, 608, -157, 336, 311, -27, 274, 619, -122, 316, 311, -9, 263, 628, -78, 286, 310, 5, 255, 631, -41, 262, 305, 23, 244, 630, 4, 233, 297, 43, 231, 621, 56, 201, 284, 64, 218, 602, 109, 169, 266, 85, 205, 576, 161, 141, 243, 103, 193, 542, 206, 116, 217, 119, 182, 505, 243, 96, 187, 131, 174, 465, 269, 78, 156, 139, 167, 427, 284, 62, 125, 142, 162, 390, 289, 45, 95, 142, 159, 355, 287, 29, 68, 140, 157, 324, 279, 13, 45, 135, 157, 297, 267, -1, 28, 130, 157, 276, 256, -11 };
        static final short[] LEAP = { 28, 130, 157, 276, 256, -11, 20, 128, 148, 258, 244, -40, 6, 124, 140, 232, 226, -70, -6, 121, 139, 218, 204, -81, -13, 118, 143, 214, 177, -82, -12, 117, 148, 214, 151, -83, -5, 116, 149, 220, 126, -84, 4, 115, 143, 234, 105, -87, 13, 117, 123, 231, 105, -118, 106, 101, 117, 415, 59, 25, 183, 64, 330, 369, -6, 587, -6, 46, 513, -192, -8, 774, -143, 53, 496, -444, 28, 616, -188, 58, 475, -496, 42, 576, -217, 65, 457, -522, 57, 567, -232, 72, 446, -522, 72, 593, -237, 78, 442, -492, 86, 643, -232, 83, 443, -433, 96, 698, -221, 88, 446, -352, 100, 743, -205, 91, 449, -265, 100, 768, -189, 93, 451, -182, 97, 775, -163, 95, 457, -85, 98, 772, -122, 97, 468, 30, 98, 756, -65, 97, 477, 157, 97, 715, 8, 96, 472, 290, 91, 633, 87, 92, 444, 407, 76, 499, 180, 73, 369, 480, 26, 254, 232, 46, 203, 300, -16, -109, 182, 37, 105, -37, 18, -134, 168, 38, 99, -105, 38, -77, 165, 37, 90, -114, 38, -77, 165, 35, 86, -116, 37, -77, 167, 34, 86, -114, 36, -77, 170, 34, 90, -108, 34, -77, 174, 33, 95, -100, 32, -79, 178, 33, 102, -91, 30, -80, 180, 34, 110, -83, 29, -81, 180, 35, 116, -78, 30, -81, 178, 37, 121, -78, 34, -80, 173, 40, 122, -82, 39, -79, 166, 43, 121, -90, 46, -80, 253, 35, 120, 501, -25, -80, 240, 44, 119, 493, -4, -79, 225, 55, 118, 482, 22, -78, 206, 68, 118, 465, 52, -77, 184, 82, 119, 443, 85, -78, 159, 95, 121, 415, 119, -78, 132, 108, 124, 382, 153, -79, 105, 118, 128, 345, 184, -80, 79, 125, 133, 312, 210, -76, 57, 129, 141, 292, 230, -59, 40, 130, 150, 281, 246, -35, 28, 130, 157, 276, 256, -11 };
        static final short[] WAVE = { 28, 130, 157, 276, 256, -11, 18, 133, 156, 257, 273, -14, 5, 135, 156, 232, 293, -16, -10, 137, 156, 201, 315, -15, -27, 137, 157, 164, 336, -15, -45, 135, 158, 119, 355, -16, -64, 130, 160, 69, 368, -16, -82, 122, 163, 16, 376, -16, -98, 113, 167, -41, 375, -15, -114, 101, 170, -100, 367, -16, -127, 87, 174, -159, 348, -17, -138, 73, 177, -215, 321, -17, -146, 58, 181, -265, 287, -17, -167, -15, 183, -402, -118, -17, -167, -16, 184, -408, -83, -24, -159, -39, 197, -413, -104, 4, -145, -64, 209, -402, -158, 33, -141, -70, 210, -396, -172, 36, -160, -21, 190, -414, 0, -12, -59, 150, 145, 43, 414, -15, 193, 60, 205, 512, 27, 151, 146, -102, 398, 298, -320, 586, 110, -98, 446, 201, -290, 692, 78, -73, 487, 119, -206, 781, 54, -35, 516, 63, -89, 836, 41, 10, 532, 34, 37, 855, 34, 51, 536, 25, 152, 845, 32, 84, 533, 24, 241, 818, 29, 105, 528, 21, 299, 789, 25, 113, 525, 10, 322, 773, 19, 104, 526, -9, 307, 778, 17, 87, 529, -24, 271, 794, 19, 59, 530, -33, 206, 815, 30, 26, 526, -23, 118, 833, 52, -9, 512, 17, 19, 834, 86, -35, 486, 92, -74, 808, 126, -46, 447, 194, -139, 750, 161, -37, 397, 307, -161, 660, 184, -11, 342, 406, -133, 545, 186, 26, 288, 470, -67, 417, 169, 65, 241, 487, 21, 292, 136, 97, 204, 460, 108, 181, 97, 117, 179, 404, 179, 92, 58, 128, 164, 336, 228, 29, 28, 130, 157, 276, 256, -11 };
        static final short[] SPIN = { 28, 130, 157, 276, 256, -11, 24, 145, 163, 248, 333, 21, 9, 167, 173, 173, 427, 69, -24, 189, 189, 38, 502, 126, -76, 200, 209, -141, 517, 187, -137, 190, 233, -322, 457, 245, -194, 156, 260, -462, 337, 299, -236, 108, 287, -543, 194, 348, -258, 58, 312, -573, 67, 392, -265, 19, 332, -573, -22, 428, -267, 1, 345, -570, -51, 449, -259, 90, 338, -565, 164, 418, -175, 221, 279, -373, 478, 250, -41, 273, 229, -54, 577, 115, 140, 237, 226, 327, 473, 105, 257, 97, 223, 550, 160, 97, 260, -85, 220, 525, -222, 91, 150, -229, 218, 267, -501, 85, -26, -272, 216, -108, -556, 80, -190, -195, 214, -432, -363, 76, -271, -34, 212, -563, -11, 73, -232, 142, 211, -445, 344, 70, -93, 256, 210, -132, 546, 68, 86, 258, 209, 238, 508, 66, 228, 149, 208, 502, 249, 65, 271, -24, 207, 548, -118, 65, 198, -187, 207, 357, -432, 64, 40, -269, 207, 13, -560, 65, -134, -236, 207, -335, -449, 65, -251, -104, 207, -540, -148, 66, -262, 72, 207, -518, 214, 67, -163, 217, 208, -280, 486, 69, 3, 270, 209, 73, 556, 71, 167, 212, 209, 395, 400, 74, 215, 153, 213, 491, 264, 81, 241, 84, 222, 542, 110, 102, 244, 18, 231, 546, -35, 124, 230, -34, 235, 517, -147, 134, 217, -26, 227, 507, -124, 116, 212, -12, 220, 510, -83, 110, 205, 9, 210, 509, -27, 100, 193, 34, 198, 499, 36, 88, 176, 61, 187, 479, 98, 76, 153, 86, 177, 450, 153, 63, 126, 107, 169, 414, 197, 49, 97, 121, 163, 374, 228, 32, 69, 129, 160, 334, 247, 15, 45, 131, 158, 300, 255, -1, 28, 130, 157, 276, 256, -11 };

        static short[] table(int atk) {
            return switch (atk) {
                case UraniumBosses.COMBO -> COMBO;
                case UraniumBosses.THRUST -> THRUST;
                case UraniumBosses.LEAP -> LEAP;
                case UraniumBosses.WAVE -> WAVE;
                case UraniumBosses.SPIN -> SPIN;
                default -> null;
            };
        }

        /** Position monde de la garde (tip = false) ou de la pointe (tip = true) au temps t (ticks). */
        static Vec3 at(short[] v, double t, boolean tip, Vec3 pos, float yaw) {
            int n = v.length / 6 - 1, i = (int) Mth.clamp(Math.floor(t), 0, n), j = Math.min(n, i + 1), o = tip ? 3 : 0;
            double k = Mth.clamp(t - i, 0, 1);
            return local(pos, yaw, Mth.lerp(k, v[i * 6 + o], v[j * 6 + o]) / 100, Mth.lerp(k, v[i * 6 + o + 1], v[j * 6 + o + 1]) / 100, Mth.lerp(k, v[i * 6 + o + 2], v[j * 6 + o + 2]) / 100);
        }
    }

    // ================================================================== cerveau du boss (serveur)
    static final Map<Entity, Fight> FIGHTS = new WeakHashMap<>();

    static Fight fight(Mob m) { return FIGHTS.computeIfAbsent(m, k -> m instanceof VaelkorEntity ? new Vaelkor(m) : m instanceof DemonCoreEntity ? new UraniumRufus(m) : m instanceof OrlogarEntity ? new UraniumOrlogar(m) : m instanceof VesperEntity ? new UraniumVesper(m) : m instanceof UrielEntity ? new UraniumUriel(m) : m instanceof YlemEntity ? new UraniumYlem(m) : m instanceof BakelEntity ? new UraniumBakel(m) : new UraniumDonar(m)); }

    abstract static class Fight {
        final Mob b;
        final Random rnd = new Random();
        ServerLevel l;
        LivingEntity target, killer;
        int atk, t, cooldown = 20, last, repeat, lonely, sinceHit = 999, strafe = 1, window = -1;
        float poise;
        /** Difficulte choisie dans le menu : 1 a 5 joueurs (UraniumSquad). Ylem et ses formes restent a 1. */
        int squad = 1;
        boolean two, started;
        /** Ombre invoquee par Rufus (poise < 0) : l'unique attaque qu'elle va porter. */
        int plan;
        /** Forme empruntee par Ylem : les grandes attaques qu'elle joue d'abord, dans l'ordre. */
        final ArrayDeque<Integer> cues = new ArrayDeque<>();
        long seenAt;
        final Set<Entity> hit = new HashSet<>();
        final List<Wave> waves = new ArrayList<>();
        Vec3 from, to;

        Fight(Mob m) { b = m; }

        abstract int introId();
        abstract int phaseId();
        abstract int staggerId();
        abstract int deathId();
        abstract int length(int a);
        abstract void run();
        abstract void choose(double d);
        abstract void finish();
        abstract boolean untouchable();
        /** Le coup qui tuerait : par defaut, scene de mort. */
        void lethal() { set(deathId()); }

        Vec3 pos() { return b.position(); }
        float yaw() { return b.getYRot(); }
        double dist() { return target == null ? 99 : Math.max(0, Math.sqrt(b.distanceToSqr(target.getX(), b.getY(), target.getZ()))); }
        int color() { return wreck(b) || poise(b) == -2 ? UraniumYlem.SOUL : poise(b) < 0 ? 0x7A5AA8 : UraniumFury.hue(this); }
        /** Duree d'une attaque ; les nouvelles (UraniumFury) lisent celle de leur animation. */
        int len(int a) { return UraniumFury.mine(this, a) ? UraniumFury.length(this, a) : length(a); }
        boolean shielded() { return untouchable() || atk == UraniumFury.last(this); }
        void act() { cued(UraniumFury.mine(this, atk)); }
        /** Un tick de l'attaque en cours, puis sa mise en scene. */
        void cued(boolean fury) { int a = atk, k = t; if (fury) UraniumFury.run(this); else run(); UraniumBossCues.play(this, a, k); }

        void set(int a) {
            atk = a;
            t = 0;
            window = -1;
            hit.clear();
            data(b, 0, a);
            b.getNavigation().stop();
            b.setNoGravity(false);
            if (!(b instanceof UrielEntity)) UraniumCinematics.onAttack(this, a); // Uriel a ses propres films (UraniumCinema)
        }

        void end(int cd) {
            last = atk == last ? last : atk;
            set(0);
            if (squad > 1 && rnd.nextInt(3) == 0) { List<ServerPlayer> o = UraniumFury.players(this, PLAYER_RANGE); if (!o.isEmpty()) target = o.get(rnd.nextInt(o.size())); } // personne ne tape tranquille dans son dos
            cooldown = Math.max(3, (int) (cd * UraniumSquad.REST[squad])); // au moins 3 ticks a 0 : sinon la meme animation ne repartirait pas
        }

        void start(int a) {
            repeat = a == last ? repeat + 1 : 0;
            last = a;
            set(a);
        }

        /** Vie d'une ombre : une attaque, puis elle se dissipe. */
        void shade() {
            t++;
            two = false;
            findTarget();
            tickWaves();
            for (ServerPlayer p : l.players()) b.stopSeenByPlayer(p); // pas de barre de vie
            if (atk == 0) {
                face(20);
                if (plan != 0 && t > 8) { int m = plan; plan = 0; start(m); }
                else if (plan == 0 && waves.isEmpty()) { fx(l, IMPLODE, pos().add(0, 2, 0), 4, 0, 0, 12, 0x7A5AA8); b.discard(); return; }
            } else {
                cued(false);
                if (atk != 0 && t >= length(atk)) end(5);
            }
            b.setYBodyRot(b.getYRot());
            b.setYHeadRot(b.getYRot());
        }

        void tick() {
            l = (ServerLevel) b.level();
            if (poise(b) < 0) { shade(); return; }
            if (aspect(b)) { embody(); return; }
            // Zone dechargee (joueurs morts ou partis) ou monde recharge en plein combat : le boss est reparti.
            boolean away = started ? l.getGameTime() - seenAt > 200 : phase(b) > 0;
            seenAt = l.getGameTime();
            if (!started) {
                started = true;
                if (away && attack(b) == deathId()) { set(deathId()); away = false; }
                else data(b, 0, 0);
            }
            if (away && atk != deathId()) { giveUp(); return; }
            // Test d'une attaque : /data merge entity @e[type=uranium:vaelkor,limit=1] {Dataattack:5}
            if (attack(b) != atk && attack(b) != 0 && atk != deathId()) start(attack(b));
            t++;
            sinceHit++;
            two = phase(b) >= 2;
            if (sinceHit > 80 && poise > 0) poise = Math.max(0, poise - 0.35f);
            data(b, 2, (int) poise);
            tickWaves();
            UraniumFury.tick(this);
            findTarget();
            if (phase(b) == 0) {
                data(b, 1, 1);
                scaleHealth();
                set(introId());
            }
            if (lonely > RESET_TICKS && atk != deathId()) {
                giveUp();
                return;
            }
            if (atk == 0) {
                float hp = b.getHealth() / b.getMaxHealth();
                if (!two && hp <= 0.66f) set(phaseId());
                else if (phase(b) == 2 && hp <= 0.33f) set(UraniumFury.LAST);
                else prowl();
            } else {
                act();
                if (atk != 0 && atk != deathId() && t >= len(atk)) end(phase(b) >= 3 ? 3 + rnd.nextInt(8) : two ? 6 + rnd.nextInt(11) : 13 + rnd.nextInt(16));
            }
            b.setYBodyRot(b.getYRot());
            b.setYHeadRot(b.getYRot());
        }

        /** Vie d'une forme empruntee par Ylem : tout le combat de ce boss, dans sa derniere phase, sans vie propre ni changement de phase. */
        void embody() {
            UraniumYlem y = UraniumYlem.of(b);
            if (y == null || !y.holds(b)) { UraniumYlem.tidy(this); b.discard(); return; }
            t++;
            two = true;
            b.setHealth(b.getMaxHealth());
            for (ServerPlayer p : l.players()) b.stopSeenByPlayer(p); // la barre de vie est celle de Ylem
            findTarget();
            tickWaves();
            UraniumFury.tick(this);
            if (atk != 0) {
                act();
                if (atk != 0 && t >= len(atk)) { end(2 + rnd.nextInt(5)); if (wreck(b)) y.leak(this); }
            } else if (!cues.isEmpty() && t > 4 && target != null && !busy()) start(cues.poll());
            else prowl();
            y.fence(b);
            b.setYBodyRot(b.getYRot());
            b.setYHeadRot(b.getYRot());
        }

        /** Une attaque est deja choisie mais pas encore partie (Rufus freine d'abord). */
        boolean busy() { return false; }

        /** Difficulte : celle du menu, sinon le nombre de joueurs autour. */
        void enlist() {
            int n = UraniumSquad.marked(b);
            if (n == 0) for (ServerPlayer p : l.players()) if (p.distanceToSqr(b) < 90 * 90 && !p.isSpectator()) n++;
            squad = UraniumSquad.clamp(n);
            UraniumSquad.announce(this);
        }

        void scaleHealth() {
            enlist();
            b.setHealth(b.getMaxHealth());
            b.setPersistenceRequired();
        }

        void findTarget() {
            boolean anyone = false;
            LivingEntity best = null;
            double bd = PLAYER_RANGE * PLAYER_RANGE;
            for (ServerPlayer p : l.players()) {
                double d = p.distanceToSqr(b);
                if (d < 64 * 64) anyone = true;
                if (valid(p) && d < bd) { bd = d; best = p; }
            }
            if (target == null || !valid(target) || target.distanceToSqr(b) > PLAYER_RANGE * PLAYER_RANGE || (atk == 0 && best != null && bd < target.distanceToSqr(b) * 0.4)) target = best;
            b.setTarget(target);
            lonely = anyone ? 0 : lonely + 1;
        }

        /** Tous les joueurs sont morts ou partis : le boss s'en va et rend l'objet d'invocation. */
        void giveUp() {
            fx(l, IMPLODE, pos().add(0, 2, 0), 5, 0, 0, 20, color());
            sound(l, pos(), "entity.enderman.teleport", 2, 0.5f);
            if (b.entityTags().contains(SUMMONED)) UraniumArenas.refund(b, new ItemStack(item(b instanceof VaelkorEntity ? SIGIL : b instanceof OrlogarEntity ? UraniumOrlogar.KEY : b instanceof VesperEntity ? UraniumVesper.KEY : b instanceof BakelEntity ? UraniumBakel.KEY : BEACON)));
            b.discard();
        }

        void face(float max) {
            if (target == null) return;
            float want = (float) Math.toDegrees(Math.atan2(-(target.getX() - b.getX()), target.getZ() - b.getZ()));
            b.setYRot(b.getYRot() + Mth.clamp(Mth.wrapDegrees(want - b.getYRot()), -max, max));
        }

        /** Avance pendant une attaque (blocs par tick), sans traverser la cible. */
        void step(double speed) {
            if (target != null && speed > 0 && dist() < 1.9) speed = 0;
            Vec3 d = dir(yaw());
            b.setDeltaMovement(d.x * speed, b.getDeltaMovement().y, d.z * speed);
        }

        /** Entre deux attaques : s'approche, tourne autour du joueur, puis choisit. */
        void prowl() {
            if (target == null) { b.getNavigation().stop(); return; }
            double d = dist();
            boolean see = b.hasLineOfSight(target);
            if (see) face(14);
            if (d > 5.5 || !see) b.getNavigation().moveTo(target, phase(b) >= 3 ? 1.38 : two ? 1.25 : 1.0);
            else {
                b.getNavigation().stop();
                if (rnd.nextInt(30) == 0) strafe = -strafe;
                Vec3 f = dir(yaw());
                double s = 0.10 * strafe, k = d < 3 ? -0.10 : d > 4.2 ? 0.07 : 0;
                if (b.onGround()) b.setDeltaMovement(-f.z * s + f.x * k, b.getDeltaMovement().y, f.x * s + f.z * k);
            }
            if (--cooldown <= 0 && (see || rnd.nextInt(40) == 0) && !UraniumFury.choose(this, d)) choose(d);
        }

        int pick(int... idWeight) {
            int sum = 0;
            for (int i = 0; i < idWeight.length; i += 2) if (!(idWeight[i] == last && repeat >= 1)) sum += idWeight[i + 1];
            int r = rnd.nextInt(Math.max(1, sum));
            for (int i = 0; i < idWeight.length; i += 2) {
                if (idWeight[i] == last && repeat >= 1) continue;
                r -= idWeight[i + 1];
                if (r < 0) return idWeight[i];
            }
            return idWeight[0];
        }

        /** Ouvre une fenetre de coup : chaque cible ne prend qu'un coup par fenetre. */
        void window(int id) {
            if (window != id) { window = id; hit.clear(); }
        }

        void area(Vec3 c, double r, double up, float dmg, double push, double lift, double dose) {
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(c.x - r, c.y - 1.5, c.z - r, c.x + r, c.y + up, c.z + r))) {
                if (!valid(e) || hit.contains(e)) continue;
                double dx = e.getX() - c.x, dz = e.getZ() - c.z, d = Math.sqrt(dx * dx + dz * dz);
                if (d > r + e.getBbWidth() / 2) continue;
                hit.add(e);
                hurt(l, b, e, dmg, new Vec3(dx / Math.max(0.2, d) * push, lift, dz / Math.max(0.2, d) * push), dose);
            }
        }

        void shake(double power, int dur) { fx(l, SHAKE, pos(), power, 0, 0, dur, 0); }

        // --- onde de choc au ras du sol : il faut sauter par-dessus
        final class Wave {
            final Vec3 c;
            final double max, speed;
            final float dmg;
            double r;
            final Set<Entity> done = new HashSet<>();
            Wave(Vec3 c, double r0, double max, double speed, float dmg) { this.c = c; this.r = r0; this.max = max; this.speed = speed; this.dmg = dmg; }
        }

        void shock(Vec3 c, double r0, double max, double speed, float dmg, int color) {
            Vec3 g = new Vec3(c.x, ground(l, c.x, c.y, c.z), c.z);
            waves.add(new Wave(g, r0, max, speed, dmg));
            fx(l, RING, g, r0, max, 1.0, (int) Math.ceil((max - r0) / speed), color);
        }

        void tickWaves() {
            for (Iterator<Wave> it = waves.iterator(); it.hasNext(); ) {
                Wave w = it.next();
                double prev = w.r;
                w.r += w.speed;
                for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(w.c.x - w.r - 1, w.c.y - 2, w.c.z - w.r - 1, w.c.x + w.r + 1, w.c.y + 2.5, w.c.z + w.r + 1))) {
                    if (!valid(e) || w.done.contains(e)) continue;
                    double d = Math.sqrt(Math.pow(e.getX() - w.c.x, 2) + Math.pow(e.getZ() - w.c.z, 2));
                    if (d < prev - 0.3 || d > w.r + 0.3) continue;
                    w.done.add(e);
                    if (!e.onGround() && e.getY() > w.c.y + 0.25) continue; // saute : evite
                    if (e.getY() > w.c.y + 1.3) continue;
                    hurt(l, b, e, w.dmg, new Vec3((e.getX() - w.c.x) / Math.max(0.3, d) * 0.5, 0.35, (e.getZ() - w.c.z) / Math.max(0.3, d) * 0.5), 12);
                }
                if (w.r >= w.max) it.remove();
            }
        }

        // --- degats recus
        float incoming(float amount, Entity src) {
            boolean bullet = UraniumGuns.shooting();
            if (bullet) amount *= UraniumGuns.BOSS_DAMAGE;
            float eff = amount <= SOFT_CAP ? amount : SOFT_CAP + (amount - SOFT_CAP) * OVER;
            boolean open = atk == staggerId();
            if (open) eff *= STAGGER_BONUS;
            else if (!shielded()) {
                poise += (POISE_BASE * (bullet ? UraniumGuns.BOSS_POISE : 1) + eff * POISE_PER_DMG) * poiseFactor() / (1 + 0.5f * (squad - 1));
                sinceHit = 0;
                if (poise >= 100) breakPosture();
            }
            if (src instanceof LivingEntity le) killer = le;
            return eff / UraniumSquad.TOUGH[squad];
        }

        float poiseFactor() { return 1; }

        void breakPosture() {
            poise = 0;
            set(staggerId());
            fx(l, RAYS, pos().add(0, b.getBbHeight() * 0.6, 0), 4, 0, 0, 14, PALE);
            fx(l, FLASH, pos(), 0.25, 0, 0, 6, PALE);
            sound(l, pos(), "item.shield.break", 3, 0.5f);
            sound(l, pos(), "item.mace.smash_ground_heavy", 2, 0.7f);
            shake(0.8, 10);
        }

        /** Une replique (Client.SPEECHES et sa voix) au tick at ; who : 0 a 5 = les six boss, 6 = Ylem ; high : au-dessus du titre. */
        void speak(int at, int line, int who, boolean high) {
            if (t != at) return;
            fx(l, SPEECH, pos(), line, who, high ? 1 : 0, TALK[line], color());
        }

        void loot(String id, int n) {
            ItemEntity e = new ItemEntity(l, b.getX(), b.getY() + 1.2, b.getZ(), new ItemStack(item(id), n));
            e.setDeltaMovement((rnd.nextDouble() - 0.5) * 0.25, 0.35, (rnd.nextDouble() - 0.5) * 0.25);
            e.setGlowingTag(true);
            e.setUnlimitedLifetime();
            l.addFreshEntity(e);
        }

        void dieNow() {
            UraniumGenesis.essence(this);
            b.setNoGravity(false);
            b.die(killer instanceof Player p ? l.damageSources().playerAttack(p) : l.damageSources().generic());
            b.remove(Entity.RemovalReason.KILLED);
        }
    }

    // ================================================================== Vaelkor, the Meltdown Knight
    static final class Vaelkor extends Fight {
        static final float DMG_SLASH = 14, DMG_SLAM = 20, DMG_THRUST = 22, DMG_LEAP = 24, DMG_RING = 10, DMG_WAVE = 15, DMG_ROD = 15, DMG_SPIN = 10, DMG_CLAW = 18, DMG_NOVA = 46;
        int critCd = 300;
        final Set<Entity> shared = new HashSet<>();

        Vaelkor(Mob m) { super(m); }

        @Override int introId() { return INTRO; }
        @Override int phaseId() { return PHASE; }
        @Override int staggerId() { return STAGGER; }
        @Override int deathId() { return DEATH; }
        @Override boolean untouchable() { return atk == INTRO || atk == PHASE || atk == DEATH; }
        @Override float poiseFactor() { return atk == CRIT ? 2.6f : 1; } // coeur expose pendant la charge : c'est le moment de le casser

        @Override int length(int a) {
            return switch (a) {
                case COMBO -> 60;
                case THRUST -> 44;
                case LEAP -> 52;
                case WAVE -> 44;
                case RAIN -> 60;
                case CRIT -> 96;
                case SPIN -> 48;
                case CLAW -> 40;
                case STEP -> 10;
                case PHASE -> 100;
                case STAGGER -> 80;
                case INTRO -> 80;
                default -> 120;
            };
        }

        @Override void choose(double d) {
            if (two && critCd <= 0 && d < 16) {
                critCd = 900;
                start(CRIT);
                return;
            }
            // il punit celui qui se soigne
            if (target.isUsingItem() && target.getUseItem().has(net.minecraft.core.component.DataComponents.FOOD) && d > 4 && d < 13) {
                start(THRUST);
                return;
            }
            if (d < 5) start(two ? pick(COMBO, 5, SPIN, 4, CLAW, 3, STEP, 2, WAVE, 1, LEAP, 1) : pick(COMBO, 6, CLAW, 4, STEP, 2, THRUST, 1));
            else if (d < 10) start(two ? pick(THRUST, 4, WAVE, 4, LEAP, 3, SPIN, 2, RAIN, 1) : pick(THRUST, 4, WAVE, 3, LEAP, 2));
            else if (d < 26) start(pick(LEAP, 5, RAIN, 4, WAVE, 2, THRUST, d < 13 ? 3 : 0));
            else cooldown = 10;
        }

        /** Balaye la lame entre le tick precedent et ce tick : touche ce que le segment garde-pointe traverse. */
        void blade(float dmg, double push, double lift) {
            short[] v = Blade.table(atk);
            Vec3 p = pos();
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, b.getBoundingBox().inflate(6.5, 3, 6.5))) {
                if (!valid(e) || hit.contains(e)) continue;
                AABB bb = e.getBoundingBox().inflate(0.45);
                for (int i = 0; i <= 5; i++) {
                    double k = t - 1 + i / 5.0;
                    Vec3 g = Blade.at(v, k, false, p, yaw()), tip = Blade.at(v, k, true, p, yaw());
                    if (!bb.contains(g) && !bb.contains(tip) && bb.clip(g, tip).isEmpty()) continue;
                    hit.add(e);
                    Vec3 d = e.position().subtract(p).multiply(1, 0, 1).normalize();
                    if (hurt(l, b, e, dmg, new Vec3(d.x * push, lift, d.z * push), 15)) {
                        sound(l, e.position(), "entity.player.attack.crit", 1.2f, 0.6f);
                        fx(l, SHAKE, e.position(), 0.35, 0, 0, 5, 0);
                    }
                    break;
                }
            }
        }

        void swing(float pitch) {
            sound(l, pos(), "entity.player.attack.sweep", 2.2f, pitch);
            sound(l, pos(), "item.trident.riptide_1", 0.9f, pitch * 1.2f);
        }

        void crash(Vec3 c, double power) {
            sound(l, c, "item.mace.smash_ground_heavy", 2.5f, 0.75f);
            sound(l, c, "entity.generic.explode", 1.2f, 1.3f);
            shake(power, 9);
        }

        @Override void tick() {
            critCd--;
            super.tick();
            if (b.isRemoved()) return;
            if (two && t % 2 == 0) parts(l, ParticleTypes.LAVA, pos().add(0, 2.2, 0), 1, 0.7, 0);
        }

        @Override void run() {
            switch (atk) {
                case INTRO -> intro();
                case COMBO -> combo();
                case THRUST -> thrust();
                case LEAP -> leap();
                case WAVE -> wave();
                case RAIN -> rain();
                case CRIT -> criticality();
                case SPIN -> spin();
                case CLAW -> claw();
                case STEP -> quickstep();
                case PHASE -> phaseTwo();
                case STAGGER -> { if (t % 6 == 0) parts(l, ParticleTypes.ELECTRIC_SPARK, pos().add(0, 2, 0), 6, 0.6, 0.1); }
                case DEATH -> finish();
            }
        }

        void intro() {
            speak(3, 5, 0, true);
            if (t == 1) {
                sound(l, pos(), "block.beacon.activate", 3, 0.5f);
                sound(l, pos(), "entity.warden.emerge", 1.5f, 1.4f);
            }
            if (t < 40) face(20);
            if (t == 40) {
                fx(l, TITLE, pos(), 1, 0, 0, 90, GREEN);
                fx(l, RING, pos(), 1, 16, 1.4, 22, GREEN);
                fx(l, RAYS, pos().add(0, 2.6, 0), 6, 0, 0, 30, GREEN);
                sound(l, pos(), "entity.warden.roar", 3, 0.75f);
                sound(l, pos(), "entity.lightning_bolt.thunder", 2, 0.7f);
                shake(0.9, 24);
                rocks(l, pos(), 3.4, 14, 14, rnd);
            }
            if (t == 58) { swing(0.6f); }
        }

        void combo() {
            if (t < 10) face(12);
            if (t == 12) swing(0.75f);
            if (t >= 12 && t <= 16) { window(1); step(0.30); blade(DMG_SLASH, 0.55, 0.18); }
            else if (t > 16 && t < 22) { face(12); step(0.05); }
            if (t == 24) swing(0.65f);
            if (t >= 24 && t <= 28) { window(2); step(0.34); blade(DMG_SLASH, 0.55, 0.18); }
            else if (t > 28 && t < 38) { face(9); step(t > 33 ? 0.12 : 0); }
            if (t == 38) sound(l, pos(), "item.mace.smash_air", 2, 0.7f);
            if (t >= 39 && t <= 43) { window(3); step(t < 42 ? 0.42 : 0); blade(DMG_SLAM, 0.4, 0.35); }
            if (t == 42) {
                Vec3 c = local(pos(), yaw(), 4.2, 0, 0);
                c = new Vec3(c.x, ground(l, c.x, c.y, c.z), c.z);
                area(c, 2.4, 2.5, DMG_SLAM, 0.6, 0.45, 15);
                fx(l, RING, c, 0.5, 5, 0.8, 9, color());
                fx(l, PILLAR, c, 0.9, 4, 0, 10, color());
                rocks(l, c, 2.4, 9, 12, rnd);
                crash(c, 0.9);
                if (two) for (int i = -1; i <= 1; i++) fissure(l, b, c, yaw() + i * 24, 9, DMG_WAVE * 0.8f, ORANGE);
            }
            // phase 2 : enchaine parfois sans prevenir
            if (t == 52 && two && target != null && dist() < 6 && rnd.nextInt(100) < 45) { end(3); chain = SPIN; }
        }

        int chain;

        @Override void prowl() {
            if (chain != 0 && t >= 3 && target != null) {
                int c = chain;
                chain = 0;
                start(c);
                return;
            }
            super.prowl();
        }

        void thrust() {
            if (t < 17) face(14);
            if (t == 4) sound(l, pos(), "item.trident.return", 2, 0.5f);
            if (t < 18 && t % 2 == 0) {
                Vec3 tip = Blade.at(Blade.THRUST, t, true, pos(), yaw());
                parts(l, dust(color(), 1.4f), tip, 5, 0.12, 0.02);
            }
            if (t == 16) {
                fx(l, RAYS, Blade.at(Blade.THRUST, t, true, pos(), yaw()), 1.2, 0, 0, 5, PALE);
                sound(l, pos(), "block.amethyst_block.chime", 3, 1.6f);
            }
            if (t == 20) {
                swing(1.0f);
                sound(l, pos(), "entity.breeze.shoot", 2.5f, 0.6f);
                fx(l, RING, pos(), 0.6, 4, 1.6, 7, color());
                shake(0.5, 6);
            }
            if (t >= 20 && t <= 26) {
                window(1);
                step(dist() < 2.4 ? 0.2 : two ? 1.9 : 1.5);
                blade(DMG_THRUST, 1.3, 0.3);
                parts(l, ParticleTypes.CAMPFIRE_COSY_SMOKE, pos().add(0, 0.2, 0), 2, 0.3, 0.01);
            } else if (t > 26 && t < 30) step(0.12);
        }

        void leap() {
            if (t < 10) face(16);
            if (t == 9) { sound(l, pos(), "entity.breeze.jump", 3, 0.5f); from = pos(); }
            if (t == 10) {
                from = pos();
                aim();
                fx(l, RING, pos(), 0.5, 4, 1, 8, color());
                rocks(l, pos(), 1.8, 7, 8, rnd);
                b.setNoGravity(true);
            }
            if (t >= 10 && t < 28) {
                if (t < 19) aim();
                if (t == 19) fx(l, CIRCLE, to, 4.4, 0, 0, 9, two ? ORANGE : RED);
                face(20);
                double k = (t - 9) / 18.0, y = Math.sin(Math.PI * k) * 7.5;
                Vec3 want = new Vec3(Mth.lerp(k, from.x, to.x), Mth.lerp(k, from.y, to.y) + y, Mth.lerp(k, from.z, to.z));
                b.setDeltaMovement(want.subtract(pos()));
                b.fallDistance = 0;
            }
            if (t == 28) {
                b.setNoGravity(false);
                b.setDeltaMovement(0, -0.6, 0);
                b.fallDistance = 0;
                Vec3 c = new Vec3(b.getX(), ground(l, b.getX(), b.getY(), b.getZ()), b.getZ());
                window(1);
                area(c, 4.4, 3, DMG_LEAP, 0.9, 0.6, 20);
                shock(c, 3, two ? 17 : 13, 0.62, DMG_RING, color());
                fx(l, PILLAR, c, 1.6, 9, 0, 14, color());
                rocks(l, c, 3.6, 14, 16, rnd);
                crash(c, 1.3);
                if (two) later(9, () -> { if (b.isAlive() && atk != STAGGER) shock(c, 2, 17, 0.62, DMG_RING, GOLD); });
            }
        }

        void aim() {
            if (target == null) { to = from; return; }
            Vec3 g = target.position().add(target.getDeltaMovement().multiply(5, 0, 5)).subtract(from).multiply(1, 0, 1);
            double d = g.length();
            Vec3 p = d < 0.1 ? from : from.add(g.scale(Math.min(18, Math.max(0.5, d - 1)) / d));
            to = new Vec3(p.x, ground(l, p.x, target.getY(), p.z), p.z);
        }

        void wave() {
            if (t < 16) face(9);
            if (t < 18 && t % 2 == 0) parts(l, new BlockParticleOption(ParticleTypes.BLOCK, floor(l, pos())), Blade.at(Blade.WAVE, t, true, pos(), yaw()), 8, 0.2, 0.1);
            if (t == 4) sound(l, pos(), "block.grindstone.use", 2, 0.5f);
            if (t == 12) for (int i = two ? -1 : 0; i <= (two ? 1 : 0); i++) fx(l, LINE, pos(), yaw() + i * 22, 19, 1.3, 9, two ? ORANGE : RED);
            if (t == 19) swing(0.55f);
            if (t >= 19 && t <= 23) { window(1); blade(DMG_SLASH, 0.5, 0.7); }
            if (t == 20) {
                for (int i = two ? -1 : 0; i <= (two ? 1 : 0); i++) fissure(l, b, pos(), yaw() + i * 22, 17, DMG_WAVE, color());
                shake(0.7, 14);
                sound(l, pos(), "entity.warden.sonic_boom", 1.4f, 1.3f);
            }
        }

        void rain() {
            if (t < 12) face(12);
            if (t == 12) {
                sound(l, pos(), "block.beacon.power_select", 3, 0.6f);
                fx(l, PILLAR, local(pos(), yaw(), 0.2, 1.0, 5), 0.5, 18, 0, 40, color());
                fx(l, RING, pos(), 1, 9, 0.8, 14, color());
            }
            if (t >= 14 && t <= 48 && t % (two ? 3 : 4) == 0) {
                for (ServerPlayer p : l.players()) if (valid(p) && p.distanceToSqr(b) < 32 * 32) rod(p.position().add(p.getDeltaMovement().multiply(9, 0, 9)));
                double a = rnd.nextDouble() * 6.28, r = 2.5 + rnd.nextDouble() * 9;
                Vec3 c = target == null ? pos() : target.position();
                rod(c.add(Math.cos(a) * r, 0, Math.sin(a) * r));
            }
        }

        /** Un crayon de combustible tombe du ciel apres un avertissement au sol. */
        void rod(Vec3 at) {
            Vec3 p = new Vec3(at.x, ground(l, at.x, at.y, at.z), at.z);
            int c = color();
            fx(l, CIRCLE, p, 1.7, 0, 0, 17, two ? ORANGE : RED);
            Entity shell = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED), core = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED);
            if (shell == null || core == null) return;
            BlockState s1 = Blocks.LIME_STAINED_GLASS.defaultBlockState(), s2 = (two ? Blocks.OCHRE_FROGLIGHT : Blocks.VERDANT_FROGLIGHT).defaultBlockState();
            double yw = rnd.nextDouble() * 1.5, tilt = (rnd.nextDouble() - 0.5) * 0.3;
            display(l, shell, p, s1, 0.5, 4, 0.5, 26, yw, tilt, 0, true);
            display(l, core, p, s2, 0.28, 4.2, 0.28, 26, yw, tilt, 0, true);
            l.addFreshEntity(shell);
            l.addFreshEntity(core);
            later(11, () -> {
                display(l, shell, p, s1, 0.5, 4, 0.5, -0.8, yw, tilt, 6, true);
                display(l, core, p, s2, 0.28, 4.2, 0.28, -0.8, yw, tilt, 6, true);
                sound(l, p, "item.trident.throw", 1.2f, 0.6f);
            });
            later(17, () -> {
                hit.clear();
                area(p, 1.7, 3, DMG_ROD, 0.35, 0.3, 15);
                fx(l, PILLAR, p, 1.0, 6, 0, 8, c);
                fx(l, RING, p, 0.3, 2.6, 0.6, 7, c);
                parts(l, new BlockParticleOption(ParticleTypes.BLOCK, floor(l, p)), p.add(0, 0.2, 0), 14, 0.4, 0.2);
                sound(l, p, "item.trident.hit_ground", 1.5f, 0.6f);
                sound(l, p, "entity.generic.explode", 0.5f, 1.7f);
            });
            later(two ? 40 : 32, () -> {
                if (two && b.isAlive()) { // phase 2 : le crayon plante explose
                    fx(l, SPHERE, p.add(0, 0.8, 0), 0.4, 2.6, 0, 7, ORANGE);
                    hit.clear();
                    area(p, 2.4, 3, DMG_ROD * 0.6f, 0.6, 0.35, 10);
                    sound(l, p, "entity.generic.explode", 0.7f, 1.4f);
                }
                display(l, shell, p, s1, 0.05, 4, 0.05, -4.6, yw, tilt, 6, true);
                display(l, core, p, s2, 0.02, 4.2, 0.02, -4.8, yw, tilt, 6, true);
            });
            later(two ? 47 : 39, () -> { shell.discard(); core.discard(); });
        }

        void criticality() {
            Vec3 c = pos().add(0, 2, 0);
            if (t == 6) {
                fx(l, TITLE, pos(), 3, 0, 0, 60, ORANGE);
                sound(l, pos(), "block.respawn_anchor.charge", 3, 0.5f);
            }
            if (t == 12) {
                fx(l, CIRCLE, pos(), 15, 0, 0, 60, ORANGE);
                fx(l, IMPLODE, c, 15, 0, 0, 58, GOLD);
            }
            if (t >= 12 && t < 70) {
                if (t % 10 == 0) {
                    sound(l, pos(), "block.beacon.ambient", 3, 0.6f + t / 50f);
                    sound(l, pos(), "entity.warden.heartbeat", 3, 0.8f + t / 90f);
                    shake(0.15 + t / 160.0, 8);
                }
                for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, b.getBoundingBox().inflate(16))) {
                    if (!valid(e)) continue;
                    Vec3 d = pos().subtract(e.position()).multiply(1, 0, 1);
                    if (d.length() < 2.5) continue;
                    e.setDeltaMovement(e.getDeltaMovement().add(d.normalize().scale(0.032)));
                    e.hurtMarked = true;
                }
            }
            if (t == 72) {
                fx(l, SPHERE, c, 1, 16, 0, 16, GOLD);
                fx(l, SPHERE, c, 0.5, 13, 0, 20, ORANGE);
                fx(l, RING, pos(), 1, 22, 3, 18, GOLD);
                fx(l, PILLAR, pos(), 3, 40, 0, 26, GOLD);
                fx(l, FLASH, pos(), 0.8, 0, 0, 16, 0xFFF6D8);
                parts(l, ParticleTypes.EXPLOSION_EMITTER, c, 3, 2, 0);
                sound(l, pos(), "entity.generic.explode", 4, 0.5f);
                sound(l, pos(), "entity.warden.sonic_boom", 4, 0.5f);
                sound(l, pos(), "entity.lightning_bolt.thunder", 4, 0.6f);
                shake(2.2, 26);
                rocks(l, pos(), 5, 18, 18, rnd);
                for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, b.getBoundingBox().inflate(15))) {
                    if (!valid(e) || !b.hasLineOfSight(e)) continue; // se cacher derriere un mur protege
                    double d = Math.sqrt(e.distanceToSqr(b));
                    if (d > 15) continue;
                    Vec3 k = e.position().subtract(pos()).multiply(1, 0, 1).normalize();
                    hurt(l, b, e, (float) (DMG_NOVA * (d < 9 ? 1 : 1 - (d - 9) / 9)), new Vec3(k.x * 1.6, 0.7, k.z * 1.6), 150);
                }
            }
        }

        void spin() {
            if (t < 12) face(16);
            if (t == 6) sound(l, pos(), "entity.breeze.inhale", 3, 0.6f);
            if (t >= 13 && t <= 33) {
                window(1 + (t - 13) / 8);
                face(5);
                step(0.34);
                blade(DMG_SPIN, 0.45, 0.2);
                if (t % 5 == 0) swing(0.8f + t * 0.01f);
                if (t % 3 == 0) parts(l, ParticleTypes.CLOUD, pos().add(0, 0.2, 0), 5, 1.2, 0.05);
            }
            if (t == 34) { fx(l, RING, pos(), 2, 7, 1.2, 9, color()); shake(0.4, 6); }
        }

        void claw() {
            if (t < 15) face(12);
            if (t == 15) sound(l, pos(), "entity.ravager.attack", 2.5f, 0.6f);
            if (t == 8) fx(l, CIRCLE, local(pos(), yaw(), 2.2, -0.7, 0), 3, 0, 0, 10, two ? ORANGE : RED);
            if (t == 18) {
                Vec3 g = local(pos(), yaw(), 2.2, -0.7, 0), c = new Vec3(g.x, ground(l, g.x, g.y, g.z), g.z);
                window(1);
                area(c, 3, 2.5, DMG_CLAW, 0.4, 0.5, 20);
                crash(c, 1.0);
                fx(l, RING, c, 0.5, 8, 0.7, 13, color());
                shared.clear();
                for (int k = 0; k < (two ? 4 : 3); k++) {
                    int n = 7 + k * 4;
                    double r = 3.2 + k * 1.9, o = rnd.nextDouble() * 6.28;
                    later(3 + k * 4, () -> {
                        if (b.isAlive()) for (int i = 0; i < n; i++) erupt(l, b, c.add(Math.cos(o + 6.283 * i / n) * r, 0, Math.sin(o + 6.283 * i / n) * r), 1.05, DMG_WAVE * 0.8f, color(), shared, rnd);
                    });
                }
            }
        }

        void quickstep() {
            if (t == 1) {
                fx(l, RAYS, pos().add(0, 2, 0), 1.6, 0, 0, 5, color());
                sound(l, pos(), "entity.breeze.slide", 2.5f, 0.8f);
                strafe = rnd.nextBoolean() ? 1 : -1;
            }
            face(25);
            if (t <= 6) {
                Vec3 f = dir(yaw());
                double back = dist() < 5 ? -0.75 : 0.5, side = 0.55 * strafe;
                b.setDeltaMovement(f.x * back - f.z * side, b.getDeltaMovement().y, f.z * back + f.x * side);
                parts(l, dust(color(), 1.8f), pos().add(0, 1.8, 0), 14, 0.7, 0.02);
            }
            if (t == 9) { end(3); chain = pick(THRUST, 4, WAVE, 2, LEAP, 1); }
        }

        void phaseTwo() {
            speak(6, 22, 0, true);
            if (t == 1) {
                poise = 0;
                waves.clear();
                sound(l, pos(), "entity.wither.hurt", 3, 0.5f);
            }
            if (t == 14) fx(l, IMPLODE, pos().add(0, 2, 0), 12, 0, 0, 32, GOLD);
            if (t > 14 && t < 46 && t % 8 == 0) { sound(l, pos(), "entity.warden.heartbeat", 4, 0.6f + t / 60f); shake(0.3, 6); }
            if (t == 47) {
                data(b, 1, 2);
                fx(l, TITLE, pos(), 2, 0, 0, 80, ORANGE);
                fx(l, FLASH, pos(), 0.7, 0, 0, 14, 0xFFB050);
                fx(l, SPHERE, pos().add(0, 2, 0), 1, 9, 0, 14, ORANGE);
                fx(l, PILLAR, pos(), 2.4, 40, 0, 40, ORANGE);
                fx(l, RAYS, pos().add(0, 2.4, 0), 9, 0, 0, 44, GOLD);
                shock(pos(), 2, 20, 0.8, 8, ORANGE);
                rocks(l, pos(), 4.5, 18, 22, rnd);
                sound(l, pos(), "entity.ender_dragon.growl", 4, 0.6f);
                sound(l, pos(), "entity.warden.roar", 4, 0.6f);
                sound(l, pos(), "entity.generic.explode", 3, 0.6f);
                shake(1.8, 40);
                window(1);
                area(pos(), 7, 4, 6, 1.6, 0.6, 30);
                critCd = 260;
            }
            if (t > 47 && t < 90 && t % 5 == 0) {
                double a = rnd.nextDouble() * 6.28, r = 3 + rnd.nextDouble() * 6;
                erupt(l, b, pos().add(Math.cos(a) * r, 0, Math.sin(a) * r), 1.0, 8, ORANGE, new HashSet<>(), rnd);
            }
        }

        @Override void finish() {
            speak(2, 11, 0, true);
            if (t == 1) {
                waves.clear();
                b.setHealth(1);
                sound(l, pos(), "entity.wither.death", 3, 0.6f);
                fx(l, FLASH, pos(), 0.5, 0, 0, 10, PALE);
            }
            if (t == 14) { sound(l, pos(), "item.trident.hit_ground", 3, 0.4f); shake(0.6, 8); }
            if (t == 60) fx(l, RAYS, pos().add(0, 2.2, 0), 7, 0, 0, 58, GOLD);
            if (t > 20 && t % 8 == 0) {
                sound(l, pos(), "block.beacon.ambient", 2.5f, 0.5f + t / 80f);
                parts(l, dust(GREEN, 2), pos().add(0, 2, 0), 20, 0.8, 0.02);
                shake(t / 200.0, 7);
            }
            if (t == 84) fx(l, TITLE, pos(), 4, 0, 0, 110, GOLD);
            if (t >= 124) { // il finit sa phrase
                fx(l, SPHERE, pos().add(0, 1.6, 0), 0.5, 11, 0, 18, PALE);
                fx(l, RING, pos(), 1, 24, 2, 24, GREEN);
                fx(l, PILLAR, pos(), 2.5, 60, 0, 50, GREEN);
                fx(l, FLASH, pos(), 0.7, 0, 0, 20, PALE);
                parts(l, ParticleTypes.TOTEM_OF_UNDYING, pos().add(0, 2, 0), 160, 0.8, 0.8);
                sound(l, pos(), "entity.generic.explode", 4, 0.6f);
                sound(l, pos(), "ui.toast.challenge_complete", 3, 0.8f);
                shake(1.6, 24);
                int n = 0;
                for (ServerPlayer p : l.players()) if (p.distanceToSqr(b) < PLAYER_RANGE * PLAYER_RANGE && !p.isSpectator()) n++;
                loot(GREATSWORD, 1);
                for (int i = 1; i < n; i++) loot(GREATSWORD, 1);
                loot("enricheduranium", 8);
                loot("fuelrod", 2);
                ExperienceOrb.award(l, pos().add(0, 1, 0), 800);
                dieNow();
            }
        }
    }

    // ================================================================== evenements serveur
    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Post e) {
        if (!isBoss(e.getEntity())) return;
        Mob m = (Mob) e.getEntity();
        if (m.level().isClientSide()) {
            m.yBodyRot = m.getYRot();
            m.yHeadRot = m.getYRot();
            Client.bossTick(m);
        } else if (m.isAlive() && !m.isNoAi()) { UraniumBossArt.with(UraniumBossArt.of(m), () -> { if (UraniumYlem.STILL.contains(m)) UraniumYlem.hold(m); else fight(m).tick(); }); }
    }

    @SubscribeEvent
    public static void onIncoming(LivingIncomingDamageEvent e) {
        LivingEntity b = e.getEntity();
        if (UraniumYlem.SEALS.containsKey(b)) { e.setCanceled(true); UraniumYlem.chipSeal(b, e.getSource()); return; }
        if (!isBoss(b) || !(b.level() instanceof ServerLevel)) return;
        if (e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return; // /kill et le vide
        Fight f = fight((Mob) b);
        f.l = (ServerLevel) b.level();
        if (poise(b) < 0) { e.setCanceled(true); return; } // les ombres ne craignent rien
        if (aspect(b)) { e.setCanceled(true); UraniumYlem.through(b, e.getSource(), e.getAmount()); return; } // c'est Ylem qui saigne
        if (f.shielded() || e.getSource().is(DamageTypeTags.IS_FALL) || e.getSource().is(DamageTypeTags.IS_DROWNING) || e.getSource().is(DamageTypeTags.IS_FIRE) || (e.getSource().getEntity() == null && e.getAmount() < 1000)) {
            e.setCanceled(true);
            return;
        }
        if (isBoss(e.getSource().getEntity())) { e.setCanceled(true); return; }
        f.l = (ServerLevel) b.level();
        UraniumBossArt.with(UraniumBossArt.of(b), () -> e.setAmount(f.incoming(e.getAmount(), e.getSource().getEntity())));
    }

    /** Le coup fatal lance la mort mise en scene au lieu de tuer tout de suite. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(LivingDamageEvent.Pre e) {
        LivingEntity b = e.getEntity();
        if (!isBoss(b) || !(b.level() instanceof ServerLevel) || e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        Fight f = fight((Mob) b);
        if (e.getNewDamage() >= b.getHealth() - 1) {
            e.setNewDamage(Math.max(0, b.getHealth() - 1));
            if (f.atk != f.deathId()) UraniumBossArt.with(UraniumBossArt.of(b), f::lethal);
        }
    }

    /** Un monde ferme pendant un effet : on ne garde pas les blocs decoratifs. */
    @SubscribeEvent
    public static void onJoin(EntityJoinLevelEvent e) {
        if (e.loadedFromDisk() && e.getEntity().entityTags().contains(FX_TAG)) e.setCanceled(true);
    }

    // ------------------------------------------------------------------ competence de l'epee (l'invocation et les salles sont dans UraniumArenas)
    /** Epee de Vaelkor : clic droit = vague de corium (4 s de recharge). */
    @SubscribeEvent
    public static void onUseItem(PlayerInteractEvent.RightClickItem e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !holds(e.getItemStack(), GREATSWORD)) return;
        Player p = e.getEntity();
        if (p.getCooldowns().isOnCooldown(e.getItemStack())) return;
        p.getCooldowns().addCooldown(e.getItemStack(), 80);
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        e.getItemStack().hurtAndBreak(3, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        UraniumBossArt.with(UraniumBossArt.VAELKOR, () -> {
            fissure(l, p, p.position(), p.getYRot(), 13, 10, GREEN);
            UraniumBossArms.corium(l, p);
        });
    }

    // ================================================================== client : effets, barre de vie, titres, tremblements
    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static final class Client {
        static int clock;
        static final List<Live> LIVE = new ArrayList<>();
        static final List<double[]> SHAKES = new ArrayList<>(); // fin, duree, force
        static final Map<Mob, Seen> BOSSES = new WeakHashMap<>();
        static int title, titleAt = -9999, titleDur, titleColor, speech, speaker, speechAt = -9999, speechDur, speechColor;
        static boolean speechHigh;
        static int flashAt = -9999, flashDur = 1, flashColor;
        static float flashPower, darkPower;
        static int darkAt = -9999, darkDur = 1, darkColor, requiemAt = -9999;
        static final Random RND = new Random();

        record Live(Fx f, int born, long seed) {}

        static final class Seen {
            int atk, since, last, step, age;
            float ghost = -1, hp = -1, sum;
            int sumAt = -999, ghostHold, twoAt = -1;
            int last3;
            boolean exact; // trainee lue sur le squelette, pas dans une table de lame
            final ArrayDeque<Sample> trail = new ArrayDeque<>();
        }

        /** Un point de la trainee d'epee : instant, garde, pointe, vitesse de la pointe. */
        record Sample(double at, Vec3 g, Vec3 p, float v) {}

        static float part() { return Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false); }
        static float effects() { return Minecraft.getInstance().options.screenEffectScale().get().floatValue(); }

        static void accept(Fx f) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) return;
            double d = mc.player.position().distanceTo(new Vec3(f.x, f.y, f.z));
            switch (f.kind) {
                case SHAKE -> {
                    double p = f.a * Mth.clamp(1.25 - d / 32, 0, 1);
                    if (p > 0.01) SHAKES.add(new double[]{clock + f.dur, f.dur, p});
                }
                case SPEECH -> { speech = (int) f.a; speaker = (int) f.b; speechHigh = f.c > 0; speechAt = clock; speechDur = f.dur; speechColor = f.color; voice(speech); }
                case TITLE -> { title = (int) f.a; titleAt = clock; titleDur = f.dur; titleColor = f.color; }
                case FLASH -> { if (d < 40) { flashAt = clock; flashDur = Math.max(1, f.dur); flashColor = f.color; flashPower = f.a; } }
                case UraniumBossPortal.KIND -> UraniumBossPortal.Client.accept(f);
                case STOP -> UraniumCinema.Client.freeze(f.dur);
                case COUNT -> UraniumCinema.Client.count((int) f.a, f.dur, f.color);
                case BLACKOUT -> { darkAt = clock; darkDur = Math.max(1, f.dur); darkColor = f.color; darkPower = f.a; }
                default -> { LIVE.add(new Live(f, clock, RND.nextLong())); if (f.style > 0) UraniumBossArt.Client.accept(f); else UraniumVfx.Client.accent(f); }
            }
        }

        static void bossTick(Mob m) {
            Seen s = BOSSES.computeIfAbsent(m, k -> new Seen());
            int a = attack(m);
            if (a != s.atk) { s.atk = a; s.since = 0; } else s.since++;
            s.last = clock;
            s.age++;
            float hp = m.getHealth();
            if (s.hp < 0) { s.hp = hp; s.ghost = hp; }
            if (hp < s.hp) {
                if (clock - s.sumAt > 45) s.sum = 0;
                s.sum += s.hp - hp;
                s.sumAt = clock;
                s.ghostHold = 22;
            }
            s.hp = hp;
            if (s.ghostHold > 0) s.ghostHold--;
            else if (s.ghost > hp) s.ghost = Math.max(hp, s.ghost - Math.max(0.6f, (s.ghost - hp) * 0.13f));
            if (s.ghost < hp) s.ghost = hp;
            if (m instanceof UrielEntity) { UraniumRigClient.body(m).clientTick(); return; }
            // trainee de la lame
            short[] v = m instanceof VaelkorEntity ? Blade.table(a) : m instanceof DemonCoreEntity ? UraniumRufus.trail(m, a) : m instanceof OrlogarEntity ? UraniumOrlogar.table(a) : m instanceof ThoriumbossEntity ? UraniumDonar.table(a) : m instanceof VesperEntity ? UraniumVesper.table(a) : null;
            if (m instanceof DemonCoreEntity && a == 0 && m.walkAnimation.speed() > 0.15f) { // chaque pas du colosse fait trembler le sol
                int st = (int) Math.floor(m.walkAnimation.position() * 50 / 650);
                if (st != s.step) {
                    Player pl = Minecraft.getInstance().player;
                    double d = pl == null ? 99 : pl.distanceTo(m);
                    SHAKES.add(new double[]{clock + 7, 7, 0.55 * Mth.clamp(1.2 - d / 26, 0, 1)});
                    m.level().playLocalSound(m.getX(), m.getY(), m.getZ(), UraniumBossArt.event("rufus_step"), SoundSource.HOSTILE, 1.8f, 0.94f + RND.nextFloat() * 0.12f, false);
                }
                s.step = st;
            }
            if (v != null) s.exact = false;
            if (v != null) for (int j = 0; j < 6; j++) {
                double k = j / 6.0;
                Vec3 pos = new Vec3(Mth.lerp(k, m.xo, m.getX()), Mth.lerp(k, m.yo, m.getY()), Mth.lerp(k, m.zo, m.getZ()));
                float yaw = Mth.rotLerp((float) k, m.yBodyRotO, m.yBodyRot);
                Vec3 g = Blade.at(v, s.since + k, false, pos, yaw), p = Blade.at(v, s.since + k, true, pos, yaw);
                Sample q = s.trail.peekLast();
                float sp = q == null ? 0 : (float) (q.p.distanceTo(p) * 6);
                s.trail.addLast(new Sample(clock + k, g, p, sp));
            }
            while (!s.trail.isEmpty() && clock - s.trail.peekFirst().at > 7) s.trail.pollFirst();
        }

        @SubscribeEvent
        public static void onTick(ClientTickEvent.Post e) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null) { LIVE.clear(); SHAKES.clear(); BOSSES.clear(); titleAt = speechAt = -9999; playing = null; return; }
            if (mc.isPaused()) return;
            clock++;
            UraniumGroundZero.Client.tick();
            LIVE.removeIf(l -> clock - l.born > (UraniumBossArt.Client.packed(l.f.kind) ? l.f.dur & 255 : l.f.kind == SWORD ? (l.f.dur >> 8) + (l.f.dur & 255) : l.f.dur));
            SHAKES.removeIf(s -> s[0] <= clock);
            BOSSES.keySet().removeIf(m -> m.isRemoved() || m.level() != mc.level);
            music(mc);
        }

        // ------------------------------------------------------------------ musique (sons vaelkor_phase1/2 et thorium_phase1/2, onglet Ressources > Sons)
        static Theme playing;
        static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
        static int playedAt;

        /** Morceaux joues une seule fois, cales sur les images des cinematiques d'Uriel. */
        static final Set<String> CUES = Set.of("uriel_intro", "uriel_to2", "uriel_to3", "uriel_to4", "uriel_judgment", "uriel_judgment1", "uriel_judgment3", "uriel_judgment4", "uriel_requiem");

        /** Musique en boucle, sans position, dont le volume glisse vers sa cible. Suit le curseur « Musique » du jeu. */
        static final class Theme extends net.minecraft.client.resources.sounds.AbstractTickableSoundInstance {
            final String id;
            float target = 1, step;

            Theme(String id, SoundEvent e, int fadeIn) {
                super(e, SoundSource.MUSIC, net.minecraft.util.RandomSource.create());
                this.id = id;
                step = 1f / Math.max(1, fadeIn);
                volume = 0.02f;
                looping = !id.equals("rufus_requiem") && !CUES.contains(id);
                relative = true;
                attenuation = net.minecraft.client.resources.sounds.SoundInstance.Attenuation.NONE;
            }

            /** La musique baisse pendant qu'un boss parle. */
            @Override public float getVolume() { double a = clock + part() - speechAt; return super.getVolume() * (a < 0 || a > speechDur + 12 ? 1 : 1 - 0.6f * (float) Math.min(1, Math.min(a / 5, (speechDur + 12 - a) / 12))); }

            void fadeOut(int ticks) { target = 0; step = 1f / ticks; }

            @Override public boolean canStartSilent() { return true; }

            @Override public void tick() {
                volume = target > volume ? Math.min(target, volume + step) : Math.max(target, volume - step);
                if (target <= 0 && volume <= 0.001f) stop();
            }
        }

        /** Morceau voulu : celui du boss le plus proche. "" = silence voulu, null = aucun boss. */
        static String wanted(Player p) {
            Mob best = null;
            for (Map.Entry<Mob, Seen> x : BOSSES.entrySet()) {
                Mob m = x.getKey();
                if (poise(m) < 0 || aspect(m)) continue; // ombre, ou forme de Ylem
                if (UraniumYlem.twin(m)) continue; // la deuxieme moitie : meme musique que la premiere
                if (m instanceof YlemEntity) { if (x.getValue().atk == DEATH) return ""; if (m.distanceTo(p) < 110) return ylem(m, x.getValue()); continue; }
                if (m instanceof UrielEntity) { String u = UraniumRigClient.music(m); if (u != null) return u; continue; }
                if (m instanceof DemonCoreEntity) {
                    if (x.getValue().age < 10) continue; // il vient de charger : sa phase n'est pas encore remise a zero
                    if (phase(m) == 0 || m.distanceTo(p) > 90) continue;
                    if (x.getValue().atk == UraniumRufus.DEATH) {
                        if (x.getValue().since < 124) return "";
                        if (clock - requiemAt > 1000) requiemAt = clock;
                        return "rufus_requiem";
                    }
                    if (x.getValue().atk == UraniumRufus.INTRO && x.getValue().since < 88) return "";
                    if (x.getValue().atk == UraniumRufus.PHASE_TWO && phase(m) == 1 || x.getValue().atk == UraniumRufus.PHASE_THREE && phase(m) == 2 || x.getValue().atk == UraniumFury.R_LAST && phase(m) == 3) return ""; // silence avant l'explosion
                    return "rufus_phase" + Mth.clamp(phase(m), 1, 4);
                }
                boolean dying = x.getValue().atk == DEATH; // tous les boss sauf Rufus ont les memes numeros
                if (dying || !m.isAlive() || m.distanceTo(p) > (playing != null ? 80 : 64)) continue;
                if (best == null || m.distanceTo(p) < best.distanceTo(p)) best = m;
            }
            if (best == null) return clock - requiemAt < 720 ? "rufus_requiem" : UraniumGroundZero.in(p.level()) ? "ground_zero" : UraniumGenesis.in(p.level()) ? "" : UraniumEmpyrean.in(p.level()) ? UraniumRigClient.quiet() : null;
            int ph = Mth.clamp(phase(best), 1, 3);
            // il change de phase : le silence tombe, puis la phase 2 demarre pile sur l'explosion (gong + percussions au premier temps).
            if (ph == 1 && attack(best) == PHASE || ph == 2 && attack(best) == UraniumFury.LAST) return "";
            return (best instanceof BakelEntity ? "bakel" : best instanceof OrlogarEntity ? "orlogar" : best instanceof VesperEntity ? "vesper" : best instanceof ThoriumbossEntity ? "thorium" : "vaelkor") + "_phase" + ph;
        }

        /** Ylem a son theme a lui ; quand il prend la forme d'un autre boss, c'est la musique de ce boss qui joue. */
        static String ylem(Mob m, Seen s) {
            int ph = phase(m);
            if (s.atk == UraniumYlem.FEAST) return ""; // on n'entend que lui
            if (UraniumYlem.titan(ph)) return s.atk == UraniumYlem.BIRTH && s.since < 44 || s.atk == UraniumYlem.SPLIT || s.atk == UraniumYlem.APART && s.since < 12 || s.atk == UraniumYlem.FUSE || s.atk == UraniumYlem.FALLEN || s.atk == UraniumYlem.REUNION && s.since < 26 ? "" : "ylem_phase6";
            if (s.atk == UraniumYlem.FALL || s.atk == UraniumYlem.RISE && s.since < UraniumYlem.ROAR - 2) return ""; // la fausse fin, puis la terre qui bouge
            if (ph >= 10) return s.atk == UraniumYlem.SHIFT && s.since < 40 && ph >= 16 ? "" : ph >= 17 ? "ylem_phase5" : "ylem_phase4";
            if (ph == 0 || s.atk == INTRO && s.since < 74 || s.atk == UraniumYlem.EMBODY || s.atk == UraniumYlem.SHIFT && s.since < 40 && ph >= 7) return ""; // le silence avant le choc
            if (s.atk == UraniumYlem.ABSENT) for (Mob f : BOSSES.keySet()) if (aspect(f) && !f.isRemoved())
                for (UraniumYlem.Mask k : UraniumYlem.MASKS) if (BuiltInRegistries.ENTITY_TYPE.getKey(f.getType()).getPath().equals(k.id())) return k.theme();
            return ph >= 9 ? "ylem_phase3" : ph == 8 ? "ylem_phase2" : "ylem_phase1";
        }

        static void music(Minecraft mc) {
            if (mc.player == null) return;
            String want = wanted(mc.player);
            if (playing != null && !playing.id.equals(want)) {
                LOG.debug("Boss music: fade out {} (volume {}, heard {})", playing.id, playing.getVolume(), mc.getSoundManager().isActive(playing));
                playing.fadeOut(want == null ? 70 : want.isEmpty() ? 34 : 22); // fin du combat : fondu long ; changement de phase : court
                playing = null;
            }
            if (want == null) return;
            mc.getMusicManager().stopPlaying(); // la musique d'ambiance se tait pendant le combat
            // coupe (volume a zero, F3+T, son vole par la limite de canaux) : on relance
            if (playing != null && !CUES.contains(playing.id) && clock - playedAt > 60 && !mc.getSoundManager().isActive(playing)) playing = null;
            if (playing != null || want.isEmpty()) return;
            SoundEvent e = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.fromNamespaceAndPath(MODID, want));
            if (e == null) return;
            playing = new Theme(want, e, want.startsWith("rufus") || want.startsWith("uriel") || want.startsWith("ylem") ? 2 : want.equals("ground_zero") ? 60 : want.endsWith("2") || want.endsWith("3") ? 2 : 20);
            playedAt = clock;
            LOG.debug("Boss music: {} -> {}", want, mc.getSoundManager().play(playing));
        }

        @SubscribeEvent
        public static void onCamera(ViewportEvent.ComputeCameraAngles e) {
            if (UraniumCinema.Client.filming()) return;
            float[] s = shake(e.getPartialTick());
            e.setYaw(e.getYaw() + s[0]);
            e.setPitch(e.getPitch() + s[1]);
            e.setRoll(e.getRoll() + s[2]);
        }

        /** Tremblement du moment : cap, hauteur, inclinaison (sert aussi aux cinematiques). */
        static float[] shake(double partial) {
            double t = clock + partial, p = 0;
            for (double[] s : SHAKES) p = Math.max(p, s[2] * Mth.clamp((s[0] - t) / s[1], 0, 1));
            p *= effects();
            return new float[]{(float) (Math.sin(t * 2.9) * p * 0.9), (float) (Math.sin(t * 3.7 + 1) * p * 0.9), (float) (Math.sin(t * 2.3 + 2) * p * 1.3)};
        }

        // ------------------------------------------------------------------ dessin 3D (triangles additifs, sans texture)
        @SubscribeEvent
        public static void onGeometry(SubmitCustomGeometryEvent e) {
            boolean trails = false;
            for (Map.Entry<Mob, Seen> s : BOSSES.entrySet()) trails |= s.getValue().trail.size() > 1 || s.getKey() instanceof UrielEntity;
            boolean gz = UraniumGroundZero.Client.here();
            if (LIVE.isEmpty() && !trails && !gz) return;
            Vec3 cam = e.getLevelRenderState().cameraRenderState.pos;
            double now = clock + part();
            List<Live> live = new ArrayList<>(), art = new ArrayList<>();
            for (Live l : LIVE) (UraniumBossArt.Client.mine(l.f) ? art : live).add(l);
            List<Seen> seen = new ArrayList<>();
            List<Integer> cols = new ArrayList<>(), who = new ArrayList<>();
            for (Map.Entry<Mob, Seen> x : BOSSES.entrySet()) {
                if (x.getKey() instanceof UrielEntity) { UraniumRigClient.Body u = UraniumRigClient.body(x.getKey()); seen.add(u.right); cols.add(tint(x.getKey())); who.add(UraniumBossArt.URIEL); seen.add(u.left); cols.add(tint(x.getKey())); who.add(UraniumBossArt.URIEL); continue; }
                seen.add(x.getValue());
                cols.add(tint(x.getKey()));
                who.add(UraniumBossArt.of(x.getKey()));
            }
            if (gz) UraniumShade.put(e.getSubmitNodeCollector(), e.getPoseStack(), UraniumGroundZero.Client.SKY, (pose, vc) -> UraniumGroundZero.Client.sky(new Pen(pose, vc, cam), now));
            UraniumShade.put(e.getSubmitNodeCollector(), e.getPoseStack(), RenderTypes.dragonRays(), (pose, vc) -> {
                Pen pen = new Pen(pose, vc, cam);
                if (gz) {
                    UraniumGroundZero.Client.rift(pen, now);
                    UraniumGroundZero.Client.fog(pen, now);
                }
                for (Live l : live) draw(pen, l, now);
            });
            if (!art.isEmpty() || trails) UraniumShade.put(e.getSubmitNodeCollector(), e.getPoseStack(), UraniumBossArt.Client.type(), (pose, vc) -> UraniumBossArt.Client.draw(pose, vc, cam, art, seen, cols, who, now));
        }

        static int tint(Mob m) {
            if (wreck(m)) return UraniumYlem.SOUL;
            if (poise(m) < 0) return poise(m) == -2 ? UraniumYlem.SOUL : 0x9A70D8;
            if (m instanceof UrielEntity) return UraniumUriel.COLOR[Mth.clamp(phase(m), 0, 4)];
            if (m instanceof YlemEntity) return UraniumYlem.hue(phase(m));
            UraniumForge.Kind k = UraniumForge.of(m);
            return k == null ? GREEN : k.tint[Mth.clamp(phase(m), 1, k.phases) - 1];
        }

        record Pen(PoseStack.Pose pose, VertexConsumer vc, Vec3 cam) {
            void v(Vec3 p, int c) { vc.addVertex(pose, (float) (p.x - cam.x), (float) (p.y - cam.y), (float) (p.z - cam.z)).setColor(c); }

            void tri(Vec3 a, Vec3 b, Vec3 c, int ca, int cb, int cc) {
                v(a, ca); v(b, cb); v(c, cc);
                v(a, ca); v(c, cc); v(b, cb);
            }

            /** a-b en bas, d-c en haut. */
            void quad(Vec3 a, Vec3 b, Vec3 c, Vec3 d, int ca, int cb, int cc, int cd) {
                tri(a, b, c, ca, cb, cc);
                tri(a, c, d, ca, cc, cd);
            }

            /** Trait lumineux toujours tourne vers la camera. */
            void line(Vec3 a, Vec3 b, double w, int ca, int cb) {
                Vec3 s = b.subtract(a).cross(a.subtract(cam));
                if (s.lengthSqr() < 1e-8) return;
                s = s.normalize().scale(w);
                quad(a.add(s), b.add(s), b, a, ca & 0xFFFFFF, cb & 0xFFFFFF, cb, ca);
                quad(a.subtract(s), b.subtract(s), b, a, ca & 0xFFFFFF, cb & 0xFFFFFF, cb, ca);
            }
        }

        static int col(int rgb, double a) { return ((int) (Mth.clamp(a, 0, 1) * 255) << 24) | (rgb & 0xFFFFFF); }

        static int mix(int a, int b, double k) {
            int r = (int) Mth.lerp(k, a >> 16 & 255, b >> 16 & 255), g = (int) Mth.lerp(k, a >> 8 & 255, b >> 8 & 255), bl = (int) Mth.lerp(k, a & 255, b & 255);
            return r << 16 | g << 8 | bl;
        }

        static Vec3 polar(Vec3 c, double r, double a, double y) { return new Vec3(c.x + Math.cos(a) * r, c.y + y, c.z + Math.sin(a) * r); }

        /** Bande plate au sol entre deux rayons. */
        static void band(Pen p, Vec3 c, double r0, double r1, int c0, int c1, int n, double y) {
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2 * i / n, b = Math.PI * 2 * (i + 1) / n;
                p.quad(polar(c, r0, a, y), polar(c, r0, b, y), polar(c, r1, b, y), polar(c, r1, a, y), c0, c0, c1, c1);
            }
        }

        static void draw(Pen p, Live l, double now) {
            Fx f = l.f;
            Vec3 c = new Vec3(f.x, f.y, f.z);
            int dur = f.kind == BEAM ? f.dur & 255 : f.dur;
            double age = now - l.born, k = Mth.clamp(age / Math.max(1, dur), 0, 1), out = 1 - k;
            int rgb = f.color;
            Random r = new Random(l.seed);
            switch (f.kind) {
                case RING -> {
                    double rad = f.a + (f.b - f.a) * k, h = f.c * (0.35 + 0.65 * Math.min(1, out * 2)), al = Math.min(1, out * 3);
                    int n = 56;
                    for (int i = 0; i < n; i++) {
                        double a = Math.PI * 2 * i / n, b = Math.PI * 2 * (i + 1) / n;
                        double ha = h * (0.75 + 0.25 * Math.sin(a * 9 + age)), hb = h * (0.75 + 0.25 * Math.sin(b * 9 + age));
                        p.quad(polar(c, rad, a, 0), polar(c, rad, b, 0), polar(c, rad + 0.25, b, hb), polar(c, rad + 0.25, a, ha), col(mix(rgb, 0xFFFFFF, 0.35), al * 0.9), col(mix(rgb, 0xFFFFFF, 0.35), al * 0.9), col(rgb, 0), col(rgb, 0));
                    }
                    band(p, c, Math.max(0, rad - 1.6), rad, col(rgb, 0), col(rgb, al * 0.6), n, 0.07);
                }
                case CIRCLE -> {
                    double in = Math.min(1, age / 3), al = in * Math.min(1, out * 6), pulse = 0.75 + 0.25 * Math.sin(age * (0.5 + k));
                    int n = f.a > 5 ? 64 : 36;
                    band(p, c, f.a - 0.14, f.a, col(rgb, al * pulse), col(rgb, al * pulse), n, 0.06);
                    band(p, c, f.a - 0.9, f.a - 0.14, col(rgb, 0), col(rgb, al * 0.35), n, 0.06);
                    band(p, c, 0, f.a * k, col(rgb, al * 0.12), col(rgb, al * 0.38), n, 0.065); // se remplit : plein = impact
                }
                case LINE -> {
                    double al = Math.min(1, age / 3) * Math.min(1, out * 5);
                    Vec3 d = dir(f.a), s = new Vec3(-d.z, 0, d.x), o = c.add(0, 0.07, 0);
                    double len = f.b, w = f.c;
                    Vec3 e = o.add(d.scale(len)), m = o.add(d.scale(len * k));
                    for (int i = -1; i <= 1; i += 2) {
                        Vec3 a = o.add(s.scale(w * i)), b = e.add(s.scale(w * i)), sa = s.scale(-0.12 * i);
                        p.quad(a, b, b.add(sa), a.add(sa), col(rgb, al), col(rgb, 0), col(rgb, 0), col(rgb, al));
                    }
                    p.quad(o.add(s.scale(w)), m.add(s.scale(w)), m.subtract(s.scale(w)), o.subtract(s.scale(w)), col(rgb, al * 0.12), col(rgb, al * 0.4), col(rgb, al * 0.4), col(rgb, al * 0.12));
                }
                case PILLAR -> {
                    double near = Math.hypot(p.cam.x - c.x, p.cam.z - c.z), dim = Mth.clamp((near - f.a) / (f.a + 1.5), 0.12, 1);
                    double grow = Math.min(1, age / 3), al = Math.min(1, out * 2.2) * dim, w = f.a * (0.5 + 0.5 * out), h = f.b * grow;
                    int n = 10;
                    for (int s = 0; s < 2; s++) {
                        double rr = s == 0 ? w : w * 0.45;
                        int cc = s == 0 ? col(rgb, al * 0.45) : col(mix(rgb, 0xFFFFFF, 0.7), al * 0.8);
                        for (int i = 0; i < n; i++) {
                            double a = Math.PI * 2 * i / n, b = Math.PI * 2 * (i + 1) / n;
                            p.quad(polar(c, rr, a, 0), polar(c, rr, b, 0), polar(c, rr * 0.7, b, h), polar(c, rr * 0.7, a, h), cc, cc, cc & 0xFFFFFF, cc & 0xFFFFFF);
                        }
                    }
                    band(p, c, 0, f.a * 2.2, col(rgb, al * 0.6), col(rgb, 0), 20, 0.08);
                }
                case BEAM -> {
                    double w = (f.dur >> 8) / 100.0, fl = 0.85 + 0.15 * Math.sin(now * 5);
                    Vec3 e = c.add(f.a, f.b, f.c);
                    if (w < 0.1) { p.line(c, e, 0.05, col(rgb, 0.75), col(rgb, 0.5)); return; }
                    p.line(c, e, w * 1.9 * fl, col(rgb, 0.45), col(rgb, 0.45));
                    p.line(c, e, w * 0.95 * fl, col(mix(rgb, 0xFFFFFF, 0.45), 0.85), col(mix(rgb, 0xFFFFFF, 0.45), 0.85));
                    p.line(c, e, w * 0.4, 0xF0FFFFFF, 0xF0FFFFFF);
                    Vec3 d = e.subtract(c), u = d.normalize(), s = u.cross(new Vec3(0, 1, 0)).normalize(), v = u.cross(s);
                    double len = d.length();
                    for (int h = 0; h < 2; h++) { // deux helices autour du rayon
                        Vec3 prev = null;
                        for (double q = 0; q <= len; q += 0.5) {
                            double an = q * 1.6 - now * 1.3 + h * Math.PI;
                            Vec3 z = c.add(u.scale(q)).add(s.scale(Math.cos(an) * w * 1.7)).add(v.scale(Math.sin(an) * w * 1.7));
                            if (prev != null) p.line(prev, z, 0.07, col(h == 0 ? GREEN : BLUE, 0.9), col(h == 0 ? GREEN : BLUE, 0.9));
                            prev = z;
                        }
                    }
                }
                case SPHERE -> {
                    double e = 1 - Math.pow(1 - k, 2.2), rad = f.a + (f.b - f.a) * e;
                    int hi = col(mix(rgb, 0xFFFFFF, 0.4 * out), out * 0.55), lo = col(rgb, out * 0.28);
                    int la = 10, lo2 = 20;
                    for (int i = 0; i < la; i++) for (int j = 0; j < lo2; j++) {
                        double a0 = Math.PI * i / la, a1 = Math.PI * (i + 1) / la, b0 = Math.PI * 2 * j / lo2, b1 = Math.PI * 2 * (j + 1) / lo2;
                        int q = (i + j) % 2 == 0 ? hi : lo;
                        p.quad(sph(c, rad, a1, b0), sph(c, rad, a1, b1), sph(c, rad, a0, b1), sph(c, rad, a0, b0), q, lo, q, lo);
                    }
                }
                case RAYS -> {
                    double al = Math.min(1, age / 4) * Math.min(1, out * 3), len = f.a * (0.4 + 0.6 * k);
                    int n = (int) Math.min(34, 10 + k * 26);
                    for (int i = 0; i < n; i++) {
                        double a = r.nextDouble() * Math.PI, b = r.nextDouble() * Math.PI * 2 + age * 0.03 * (r.nextBoolean() ? 1 : -1), L = len * (0.5 + r.nextDouble() * 0.6), w = L * 0.07;
                        Vec3 d = sph(Vec3.ZERO, 1, a, b), s = d.cross(new Vec3(0.3, 1, 0.2)).normalize().scale(w), u = d.cross(s).normalize().scale(w), e = c.add(d.scale(L));
                        int c0 = col(mix(rgb, 0xFFFFFF, 0.7), al * 0.8), c1 = col(rgb, 0);
                        p.tri(c, e.add(s), e.subtract(s), c0, c1, c1);
                        p.tri(c, e.add(u), e.subtract(u), c0, c1, c1);
                    }
                }
                case IMPLODE -> {
                    double al = Math.min(1, age / 6) * Math.min(1, out * 6);
                    for (int i = 0; i < 46; i++) {
                        double sp = 10 + r.nextInt(10), ph = ((age + r.nextInt(20)) % sp) / sp, q = 1 - ph * ph;
                        Vec3 d = sph(Vec3.ZERO, 1, 0.25 + r.nextDouble() * 1.9, r.nextDouble() * Math.PI * 2 + ph * 0.8);
                        double r0 = f.a * q, r1 = f.a * Math.min(1, q + 0.12 + 0.12 * ph);
                        p.line(c.add(d.scale(r0)), c.add(d.scale(r1)), 0.06 + f.a * 0.004, col(mix(rgb, 0xFFFFFF, 0.5), al * ph), col(rgb, 0));
                    }
                    double w = 0.3 + 0.9 * k + 0.1 * Math.sin(age);
                    for (int i = 0; i < 6; i++) for (int j = 0; j < 10; j++) {
                        double a0 = Math.PI * i / 6, a1 = Math.PI * (i + 1) / 6, b0 = Math.PI * 2 * j / 10, b1 = Math.PI * 2 * (j + 1) / 10;
                        int q = col(mix(rgb, 0xFFFFFF, 0.6 * k), al * (0.25 + 0.5 * k));
                        p.quad(sph(c, w, a1, b0), sph(c, w, a1, b1), sph(c, w, a0, b1), sph(c, w, a0, b0), q, q, q, q);
                    }
                }
                case ROTOR -> rotor(p, f, c, age, dur, now, r);
                case SECTOR -> {
                    double al = Math.min(1, age / 4) * Math.min(1, out * 6), in = (f.color >>> 24) == 0 ? 1.2 : f.color >>> 24, pulse = 0.7 + 0.3 * Math.sin(age * (0.4 + k));
                    int n = Math.max(6, (int) (f.b / 3)) * 2;
                    double a0 = Math.toRadians(f.a + 90 - f.b), st = Math.toRadians(f.b * 2) / n;
                    for (int i = 0; i < n; i++) {
                        double a = a0 + st * i, b = a + st, m = in + (f.c - in) * k;
                        p.quad(polar(c, in, a, 0.07), polar(c, in, b, 0.07), polar(c, m, b, 0.07), polar(c, m, a, 0.07), col(rgb, al * 0.14), col(rgb, al * 0.14), col(rgb, al * 0.42), col(rgb, al * 0.42));
                        p.quad(polar(c, f.c - 0.18, a, 0.08), polar(c, f.c - 0.18, b, 0.08), polar(c, f.c, b, 0.08), polar(c, f.c, a, 0.08), col(rgb, al * pulse), col(rgb, al * pulse), col(rgb, al * pulse), col(rgb, al * pulse));
                    }
                    for (int i = 0; i <= 1; i++) p.line(polar(c, in, a0 + st * n * i, 0.1), polar(c, f.c, a0 + st * n * i, 0.1), 0.12, col(rgb, al * pulse), col(rgb, al * pulse));
                }
                case LIFT -> {
                    double al = Math.min(1, age / 6) * Math.min(1, out * 6);
                    for (int i = 0; i < 170; i++) {
                        double a = r.nextDouble() * 6.283, rad = Math.sqrt(r.nextDouble()) * f.a, sp = f.b > 0 ? 0.35 + r.nextDouble() * 0.4 : 2.4, h = ((age * sp + r.nextDouble() * 16) % 16), y = f.b > 0 ? h : 16 - h, len = f.b > 0 ? 1.4 : 4;
                        double e = Math.sin(Math.PI * h / 16) * al;
                        p.line(polar(c, rad, a, y), polar(c, rad, a, y + len), 0.05, col(rgb, 0), col(mix(rgb, 0xFFFFFF, 0.4), e * 0.8));
                    }
                }
                case ANCHOR -> {
                    c = c.add(f.b * k, 0, f.c * k); // lumiere qui glisse (Ylem)
                    double al = Math.min(1, age / 5) * Math.min(1, out * 8), pulse = 0.75 + 0.25 * Math.sin(age * 0.5);
                    band(p, c, f.a - 0.22, f.a, col(rgb, al), col(rgb, al), 40, 0.08);
                    band(p, c, 0, f.a, col(rgb, al * 0.22), col(rgb, al * 0.30 * pulse), 40, 0.07);
                    for (int i = 0; i < 40; i++) {
                        double a = 6.283 * i / 40, b = 6.283 * (i + 1) / 40;
                        p.quad(polar(c, f.a, a, 0), polar(c, f.a, b, 0), polar(c, f.a, b, 3.2), polar(c, f.a, a, 3.2), col(rgb, al * 0.5), col(rgb, al * 0.5), col(rgb, 0), col(rgb, 0));
                    }
                    for (int i = 0; i < 12; i++) { double a = i * 2.4, rad = f.a * (0.3 + 0.6 * (i % 4) / 4), y = 3.4 - (age * 0.12 + i * 0.7) % 3.4; p.line(polar(c, rad, a, y), polar(c, rad, a, y + 0.7), 0.06, col(0xFFFFFF, al * 0.8), col(rgb, 0)); }
                }
                case BOLT -> { // ligne brisee qui change de forme tous les 2 ticks, avec des branches
                    Random q = new Random(r.nextLong() + (long) (age / 2) * 7919L);
                    double al = Math.min(1, out * 1.6) * (0.75 + 0.25 * q.nextDouble());
                    Vec3 e = c.add(f.a, f.b, f.c), d = e.subtract(c);
                    double len = d.length();
                    int n = (int) Mth.clamp(len * 1.4, 4, 26);
                    double amp = Math.min(0.9, 0.12 + len * 0.045);
                    Vec3 prev = c;
                    for (int i = 1; i <= n; i++) {
                        Vec3 z = i == n ? e : c.add(d.scale(i / (double) n)).add((q.nextDouble() - 0.5) * 2 * amp, (q.nextDouble() - 0.5) * 2 * amp, (q.nextDouble() - 0.5) * 2 * amp);
                        p.line(prev, z, 0.30, col(rgb, al * 0.30), col(rgb, al * 0.30));
                        p.line(prev, z, 0.13, col(rgb, al * 0.85), col(rgb, al * 0.85));
                        p.line(prev, z, 0.05, col(0xFFFFFF, al), col(0xFFFFFF, al));
                        if (len > 5 && q.nextInt(4) == 0) {
                            Vec3 w = z, g = d.scale(1 / len).add((q.nextDouble() - 0.5) * 2.2, (q.nextDouble() - 0.5) * 1.4, (q.nextDouble() - 0.5) * 2.2).normalize();
                            for (int j = 0; j < 3; j++) { Vec3 w2 = w.add(g.scale(0.7)).add((q.nextDouble() - 0.5) * 0.6, (q.nextDouble() - 0.5) * 0.6, (q.nextDouble() - 0.5) * 0.6); p.line(w, w2, 0.09, col(rgb, al * (0.7 - j * 0.2)), col(rgb, al * (0.5 - j * 0.2))); w = w2; }
                        }
                        prev = z;
                    }
                }
                case SCAN -> UraniumRelay.Client.scan(p, c, f, age, dur);
                case CLOUD -> { // nuage de poison : disque au sol et volutes basses
                    double al = Math.min(1, age / 8) * Math.min(1, (dur - age) / 14.0);
                    band(p, c, f.a - 0.16, f.a, col(rgb, al * 0.75), col(rgb, al * 0.75), 36, 0.07);
                    band(p, c, 0, f.a, col(rgb, al * 0.10), col(rgb, al * 0.26), 36, 0.06);
                    for (int i = 0; i < 9; i++) {
                        double a = i * 2.399 + age * 0.012 * (i % 2 == 0 ? 1 : -1), rad = f.a * Math.sqrt((i + 0.5) / 9) * 0.86, y = 0.45 + 0.28 * Math.sin(age * 0.05 + i * 1.7), w = f.a * (0.27 + 0.05 * Math.sin(age * 0.07 + i));
                        Vec3 o = polar(c, rad, a, y);
                        int hi = col(rgb, al * 0.085), lo = col(rgb, al * 0.03);
                        for (int j = 0; j < 4; j++) for (int m = 0; m < 8; m++) {
                            double a0 = Math.PI * j / 4, a1 = Math.PI * (j + 1) / 4, b0 = Math.PI * 2 * m / 8, b1 = Math.PI * 2 * (m + 1) / 8;
                            p.quad(sph(o, w, a1, b0), sph(o, w, a1, b1), sph(o, w, a0, b1), sph(o, w, a0, b0), lo, lo, hi, hi);
                        }
                    }
                    for (int i = 0; i < 10; i++) { double a = i * 2.4, rad = f.a * (0.15 + 0.75 * (i % 5) / 5), y = (age * 0.03 + i * 0.37) % 1.9; p.line(polar(c, rad, a, y), polar(c, rad, a, y + 0.12), 0.05, col(mix(rgb, 0xFFFFFF, 0.5), al * (1 - y / 1.9)), col(rgb, al * (1 - y / 1.9))); }
                }
                default -> { }
            }
        }

        /** Rayon du coeur (0), croix (1) ou murs de feu (2) qui tournent ; meme formule d'angle que UraniumRufus.Rotor. */
        static void rotor(Pen p, Fx f, Vec3 c, double age, int dur, double now, Random r) {
            int kind = f.color >>> 28, arms = f.color >>> 24 & 15, rgb = f.color & 0xFFFFFF, hot = mix(rgb, 0xFFFFFF, 0.5);
            double al = Math.min(1, age / 3) * Math.min(1, (dur - age) / 5), len = f.c * Math.min(1, age / 5);
            for (int a = 0; a < arms; a++) for (int g = kind == 0 ? 5 : 6; g >= 0; g--) {
                double k = Mth.clamp((age - g * 0.8) / dur, 0, 1), q = f.a + f.b * (kind == 0 ? k * k * (3 - 2 * k) : kind == 1 ? k * (0.45 + 0.55 * k) : k) + 360.0 * a / arms, fade = al * (g == 0 ? 1 : 0.24 * (1 - g / 7.0));
                Vec3 d = dir((float) q);
                if (kind == 0) {
                    Vec3 e = new Vec3(c.x + d.x * len, c.y - 5.3 * Math.min(1, age / 5), c.z + d.z * len);
                    if (g > 0) { p.line(c, e, 0.7, col(rgb, fade * 0.8), col(rgb, fade)); continue; }
                    double w = 0.62 * (0.9 + 0.1 * Math.sin(now * 5));
                    p.line(c, e, w * 2.6, col(rgb, fade * 0.4), col(rgb, fade * 0.4));
                    p.line(c, e, w * 1.3, col(hot, fade * 0.85), col(hot, fade * 0.85));
                    p.line(c, e, w * 0.6, col(0xFFFFFF, fade), col(0xFFFFFF, fade));
                    Vec3 u = e.subtract(c).normalize(), s = u.cross(new Vec3(0, 1, 0)).normalize(), v = u.cross(s);
                    double L = e.distanceTo(c);
                    for (int h = 0; h < 3; h++) {
                        Vec3 prev = null;
                        for (double x = 0; x <= L; x += 0.7) {
                            double an = x * 1.1 - now * 1.4 + h * 2.094, rad = w * (1.7 + 0.3 * Math.sin(x * 0.7 + now));
                            Vec3 z = c.add(u.scale(x)).add(s.scale(Math.cos(an) * rad)).add(v.scale(Math.sin(an) * rad));
                            if (prev != null) p.line(prev, z, 0.08, col(hot, fade), col(hot, fade));
                            prev = z;
                        }
                    }
                    band(p, e, 0, 3.2, col(0xFFFFFF, fade * 0.9), col(rgb, 0), 24, 0.09);
                    for (int i = 0; i < 9; i++) { double an = r.nextDouble() * 6.283 + now * 0.4, h = 1 + r.nextDouble() * 3; p.line(e, polar(e, 1.6 * r.nextDouble() + 0.4, an, h), 0.09, col(0xFFFFFF, fade), col(rgb, 0)); }
                } else if (kind == 1) {
                    Vec3 o = c.add(d.scale(1.6)), e = c.add(d.scale(len));
                    if (g > 0) { p.line(o, e, 0.30, col(rgb, fade), col(rgb, fade)); continue; }
                    p.line(o, e, 0.75, col(rgb, fade * 0.45), col(rgb, fade * 0.45));
                    p.line(o, e, 0.34, col(hot, fade * 0.9), col(hot, fade * 0.9));
                    p.line(o, e, 0.13, col(0xFFFFFF, fade), col(0xFFFFFF, fade));
                    Vec3 s = new Vec3(-d.z, 0, d.x);
                    p.quad(new Vec3(o.x, c.y - 0.48, o.z).add(s.scale(0.5)), new Vec3(e.x, c.y - 0.48, e.z).add(s.scale(0.5)), new Vec3(e.x, c.y - 0.48, e.z).subtract(s.scale(0.5)), new Vec3(o.x, c.y - 0.48, o.z).subtract(s.scale(0.5)), col(rgb, fade * 0.35), col(rgb, fade * 0.35), col(rgb, fade * 0.35), col(rgb, fade * 0.35));
                } else {
                    int n = 30;
                    for (int i = 0; i < n; i++) {
                        double x0 = 1.4 + (len - 1.4) * i / n, x1 = 1.4 + (len - 1.4) * (i + 1) / n;
                        double h0 = 2.3 + 0.7 * Math.sin(i * 1.9 + now * 0.45) + 0.4 * Math.sin(i * 4.1 - now * 0.7), h1 = 2.3 + 0.7 * Math.sin((i + 1) * 1.9 + now * 0.45) + 0.4 * Math.sin((i + 1) * 4.1 - now * 0.7);
                        Vec3 a0 = c.add(d.scale(x0)), b0 = c.add(d.scale(x1));
                        p.quad(a0, b0, b0.add(0, h1, 0), a0.add(0, h0, 0), col(rgb, fade * 0.8), col(rgb, fade * 0.8), col(rgb, 0), col(rgb, 0));
                        if (g == 0) p.quad(a0, b0, b0.add(0, h1 * 0.5, 0), a0.add(0, h0 * 0.5, 0), col(0xFFFFFF, fade * 0.8), col(0xFFFFFF, fade * 0.8), col(hot, 0), col(hot, 0));
                    }
                    if (g == 0) { Vec3 s = new Vec3(-d.z, 0, d.x).scale(0.7), e = c.add(d.scale(len)); p.quad(c.add(s).add(0, .07, 0), e.add(s).add(0, .07, 0), e.add(0, .07, 0), c.add(0, .07, 0), col(rgb, 0), col(rgb, 0), col(rgb, fade * 0.8), col(rgb, fade * 0.8)); p.quad(c.subtract(s).add(0, .07, 0), e.subtract(s).add(0, .07, 0), e.add(0, .07, 0), c.add(0, .07, 0), col(rgb, 0), col(rgb, 0), col(rgb, fade * 0.8), col(rgb, fade * 0.8)); }
                }
            }
        }

        static Vec3 sph(Vec3 c, double r, double a, double b) { return new Vec3(c.x + Math.sin(a) * Math.cos(b) * r, c.y + Math.cos(a) * r, c.z + Math.sin(a) * Math.sin(b) * r); }

        // ------------------------------------------------------------------ interface
        static Mob named(Component name) {
            Mob best = null;
            Player pl = Minecraft.getInstance().player;
            for (Mob m : BOSSES.keySet()) if (!UraniumYlem.twin(m) && m.getDisplayName().getString().equals(name.getString()) && (best == null || poise(best) < 0 || poise(m) >= 0 && pl != null && m.distanceTo(pl) < best.distanceTo(pl))) best = m;
            return best;
        }

        @SubscribeEvent
        public static void onVanillaBar(CustomizeGuiOverlayEvent.BossEventProgress e) {
            // Meme emplacement que l'Ender Dragon et le Wither (l'evenement donne la position) ; on dessine notre barre a la place.
            Mob m = named(e.getBossEvent().getName());
            if (m == null) return;
            e.setCanceled(true);
            if (poise(m) < 0 || m instanceof DemonCoreEntity && phase(m) == 0) { e.setIncrement(0); return; } // ombre, ou Rufus endormi
            e.setIncrement(bar(e.getGuiGraphics(), Minecraft.getInstance().font, m, BOSSES.get(m), e.getX(), e.getY() + 3) ? 30 : 0);
        }

        @SubscribeEvent
        public static void layers(RegisterGuiLayersEvent e) { e.registerAboveAll(Identifier.fromNamespaceAndPath(MODID, "boss_hud"), Client::hud); }

        static void hud(GuiGraphicsExtractor g, DeltaTracker dt) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null || mc.options.hideGui) return;
            int w = g.guiWidth(), h = g.guiHeight();
            double now = clock + part();
            double fl = (now - flashAt) / flashDur;
            if (fl >= 0 && fl < 1) {
                int a = (int) (Math.min(0.75, flashPower) * (1 - fl) * (1 - fl) * 255 * effects() * (mc.options.hideLightningFlash().get() ? 0.25 : 1));
                if (a > 3) g.fill(0, 0, w, h, a << 24 | flashColor);
            }
            double dk = (now - darkAt) / darkDur;
            if (dk >= 0 && dk < 1) {
                int a = (int) (darkPower * Math.min(1, dk * 6) * Math.min(1, (1 - dk) * 1.6) * 255);
                if (a > 3) g.fill(0, 0, w, h, a << 24 | darkColor & 0xFFFFFF);
            }
            title(g, mc.font, w, h, now);
            speech(g, mc.font, w, h, now);
        }

        static void voice(int line) { Minecraft.getInstance().getSoundManager().play(new net.minecraft.client.resources.sounds.SimpleSoundInstance(Identifier.fromNamespaceAndPath("uranium_voices", "line_" + line), SoundSource.VOICE, 1, 1, net.minecraft.util.RandomSource.create(), false, 0, net.minecraft.client.resources.sounds.SoundInstance.Attenuation.NONE, 0, 0, 0, true)); }
        static final String[] SPEAKERS = {"VAELKOR", "DONAR", "ORLOGAR", "VESPER", "RUFUS", "URIEL", "YLEM", "BAKEL"};
        /** Ce qu'ils disent : le texte s'ecrit lettre a lettre, sous l'image. 0 a 4 : Ylem entre ses deux vies ; 5 a 10 : l'entree des six ; 11 a 16 : leur mort ; 17 et 18 : l'entree de Ylem ; 19 a 21 : ses derniers mots ; 22 a 35 : les six changent de phase ; 36 a 43 : Ylem passe en phase 2 a 9 ; 44 a 51 : en phase 11 a 18 ; 52 a 57 : il avale ses enfants ; 58 a 60 : sa troisieme vie (la faim, les deux moities, la derniere phase) ; 61 a 72 : Bakel ; 73 et 74 : Ylem se divise, puis se rejoint. Les voix (assets/uranium_voices) et TALK sortent de tools/atelier/voix_jouer.py puis voix.js, a relancer si un texte change. */
        static final String[] SPEECHES = {
            "You thought that was the end.",
            "I was the first. Before light, before time, there was only me.",
            "You may have beaten my six children. I felt every one of them fall.",
            "But you will not put me down so easily.",
            "And my dead still answer when I call.",
            "I am Vaelkor. The core burned, and I am what stood up.",
            "I am Donar. Count the seconds between my light and your end.",
            "I am Orlogar. I have already seen how your hour finishes.",
            "Call me Vesper. You were poisoned before you walked in.",
            "I am Rufus. Two halves of a star, and you came to touch them.",
            "I am Uriel, first light of my Father. Kneel, or be judged.",
            "Forgive me, Father. My fire is out. I am coming back to you.",
            "Forgive me, Father. The storm is over. Open the sky for me.",
            "Forgive me, Father. My time is up. I return to you.",
            "Forgive me, Father. They saw my face. Take me home.",
            "Forgive me, Father. I could not hold it in. Let me sleep in you.",
            "Forgive me, Father. My light was not enough. I return to yours.",
            "So it was you. You killed my six children.",
            "Let us see what you are really made of.",
            "A power like mine does not die by accident.",
            "Yours is asleep. And it is immense.",
            "Wake it.",
            "You cut me? Good. Now the core can breathe.",
            "No more armour. Only the fire.",
            "Ha! At last, someone worth my hammer!",
            "Then let the whole sky fall!",
            "Tick, tock. You are running late.",
            "It is midnight, child. It is always midnight.",
            "You spilled my drink. How rude.",
            "No more masks. Dance with me.",
            "You moved the screwdriver.",
            "I am critical. Can you feel it?",
            "Everyone in this room is already dead.",
            "You broke the statue. Now meet the angel.",
            "Be not afraid. It changes nothing.",
            "Father, lend me your first morning.",
            "Interesting. Do you remember his fire?",
            "You do not flinch. Then hear the thunder again.",
            "How much time do you think you have left?",
            "My daughter dances better than you.",
            "Careful. This one slips.",
            "Now, bow to the light.",
            "Interesting. Very few have made me try.",
            "Enough. I will close the universe on you.",
            "Get up, Vaelkor. You are not finished.",
            "Donar. Your Father calls.",
            "Orlogar. Death is no excuse to be late.",
            "Vesper, my daughter. One more dance.",
            "Rufus. Open your eyes.",
            "Uriel. Even broken, you will shine.",
            "All of you. Carry me.",
            "No more children. Only me.",
            "Father! Wait! We gave you everything we had!",
            "Please. Do not put us back in the dark.",
            "Father, no. We are your children.",
            "No. No! It does not end like this.",
            "What I gave you, I take back.",
            "Now there is only one of us.",
            "I can still hear them. They are screaming for you.",
            "I taught them everything they used on you.",
            "No sky. No children. No end. Only hunger.",
            "You burned me. You buried me. You threw me in the sea. I always come back.",
            "You think I am soft? Watch me set.",
            "I will still be here when your stars are gone.",
            "Nobody ever... took me back... before.",
            "Cold. My arms... they will not bend.",
            "Again, the cold? I hate the cold.",
            "Into the mould with you.",
            "Pour. Set. Walk.",
            "Everything you throw away comes back to me.",
            "You will make a fine shape.",
            "Another empty shell.",
            "I am boiling. Can you smell it?",
            "What is eternal can be divided.",
            "And it always comes back together."
        };

        static void speech(GuiGraphicsExtractor g, Font f, int w, int h, double now) {
            double age = now - speechAt;
            if (age < 0 || age >= speechDur || speech < 0 || speech >= SPEECHES.length) return;
            double al = Math.min(1, age / 5) * Math.min(1, (speechDur - age) / 8);
            int a = (int) (al * 255);
            if (a < 8) return;
            String s = SPEECHES[speech], shown = s.substring(0, (int) Math.min(s.length(), age * s.length() / (speechDur * 0.8)));
            float sc = Math.min(1.35f, (w - 40f) / Math.max(1, f.width(s)));
            int y = (int) (h * (speechHigh ? Mth.lerp(UraniumCinematics.Client.cinema(Minecraft.getInstance().isPaused() ? 0 : part()), 0.26, 0.66) : 0.80)), half = (int) (f.width(s) * sc / 2);
            g.fillGradient(0, y - 24, w, y, 0, (int) (al * 170) << 24);
            g.fillGradient(0, y, w, y + 24, (int) (al * 170) << 24, 0);
            g.centeredText(f, SPEAKERS[speaker], w / 2, y - 15, a << 24 | speechColor & 0xFFFFFF);
            g.pose().pushMatrix();
            g.pose().translate(w / 2f - half, y - 2);
            g.pose().scale(sc, sc);
            g.text(f, shown, 0, 0, a << 24 | 0xF4FFFD, true);
            g.pose().popMatrix();
        }

        static final Identifier BAR = Identifier.fromNamespaceAndPath(MODID, "textures/screens/uranium_boss_bar.png");
        // Lignes de la texture uranium_boss_bar.png (256x64) : remplissages de 182x5.
        static final int V_GREEN = 16, V_ORANGE = 22, V_BLUE = 28, V_GOLD = 34, V_HURT = 40, V_CYAN = 46, V_VIOLET = 52, V_CRIMSON = 58;

        static void strip(GuiGraphicsExtractor g, int x, int y, int v, int w, float a) {
            if (w > 0 && a > 0.02f) g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, BAR, x, y, 0f, v, w, 5, w, 5, 256, 64, (int) (Mth.clamp(a, 0, 1) * 255) << 24 | 0xFFFFFF);
        }

        /** Barre du boss : x, y = coin de la barre vanilla (182x5). Verte, puis orange (Vaelkor) ou bleue (Donar) en phase 2 ; violette puis rouge pour Vesper, or quand il est etourdi. */
        static boolean bar(GuiGraphicsExtractor g, Font f, Mob m, Seen s, int x, int y) {
            if (m instanceof UrielEntity) return UraniumRigClient.bar(g, f, m, s, x, y);
            if (m instanceof YlemEntity) return UraniumGenesis.Client.bar(g, f, m, s, x, y);
            boolean maker = m instanceof OrlogarEntity, knight = m instanceof VaelkorEntity, rufus = m instanceof DemonCoreEntity, vesper = m instanceof VesperEntity, bakel = m instanceof BakelEntity, dying = s.atk == (rufus ? UraniumRufus.DEATH : DEATH);
            if (dying && s.since > 40) return false;
            double now = clock + part();
            int ph = phase(m), top = Math.max(2, ph);
            boolean two = ph >= 2, stun = s.atk == (rufus ? UraniumRufus.STAGGER : STAGGER);
            if (two && s.twoAt < 0) s.twoAt = clock;
            if (s.last3 < top - 2) { s.last3 = top - 2; s.twoAt = clock; }
            if (!two) { s.twoAt = -1; s.last3 = 0; }
            float k = two ? (float) Mth.clamp((now - s.twoAt) / 20, 0, 1) : 0; // la couleur change en une seconde
            float max = Math.max(1, m.getMaxHealth()), hp = dying ? 0 : Mth.clamp(s.hp / max, 0, 1), gh = Mth.clamp(s.ghost / max, 0, 1);
            int full = (int) Math.ceil(182 * hp), ghost = (int) Math.ceil(182 * gh);
            g.blit(net.minecraft.client.renderer.RenderPipelines.GUI_TEXTURED, BAR, x - 12, y - 4, 0f, 0f, 206, 13, 206, 13, 256, 64, 0xFFFFFFFF);
            strip(g, x, y, V_HURT, ghost, 0.9f);
            int[] rows = bakel ? new int[]{V_ORANGE, V_CRIMSON, V_HURT} : rufus ? new int[]{V_CYAN, V_VIOLET, V_CRIMSON, V_BLUE} : vesper ? new int[]{V_VIOLET, V_CRIMSON, V_CRIMSON} : maker ? new int[]{V_CYAN, V_VIOLET, V_GOLD} : knight ? new int[]{V_GREEN, V_ORANGE, V_CRIMSON} : new int[]{V_GREEN, V_BLUE, V_CYAN};
            strip(g, x, y, rows[Math.min(rows.length - 1, top - 2)], full, 1);
            strip(g, x, y, rows[Math.min(rows.length - 1, top - 1)], full, k);
            if (ph >= (rufus ? 4 : 3) && full > 0) g.fill(x, y, x + full, y + 5, (int) (46 + 40 * Math.sin(now * 0.32)) << 24 | 0xFFFFFF); // derniere forme : la barre brule
            for (int i = 1; i < (rufus ? 4 : 3); i++) { int px = x + (int) (182 * (rufus ? i / 4f : i * 0.33f)); g.fill(px, y - 1, px + 1, y + 6, 0xA0000000); } // reperes des changements de forme
            if (stun) strip(g, x, y, V_GOLD, full, 0.65f + 0.35f * (float) Math.sin(now * 0.8));

            // reflet qui parcourt le crayon, et eclair blanc a chaque coup
            int sx = (int) (now * 2.4 % 300) - 30;
            for (int i = 0; i < 14; i++) {
                int px = sx + i;
                if (px >= 0 && px < full) g.fill(x + px, y, x + px + 1, y + 4, (int) (90 * (1 - Math.abs(i - 7) / 7f)) << 24 | 0xFFFFFF);
            }
            double hit = 1 - (now - s.sumAt) / 5;
            if (hit > 0 && hit <= 1 && full > 0) g.fill(x, y, x + full, y + 5, (int) (110 * hit) << 24 | 0xFFFFFF);
            // posture : trait dore sous la barre, qui se remplit depuis le centre
            int pw = stun ? 91 : (int) (91 * Mth.clamp(poise(m) / 100f, 0, 1));
            if (pw > 0) g.fill(x + 91 - pw, y + 10, x + 91 + pw, y + 12, stun ? (clock / 3 % 2 == 0 ? 0xFFFFF3B0 : 0xFFE8B030) : poise(m) > 75 ? 0xFFFFD35A : 0xFFC0902C);
            Component name = m.getDisplayName();
            g.text(f, name, x + 91 - f.width(name) / 2, y - 13, 0xFF000000 | mix(bakel ? 0xFFD9A0 : vesper ? 0xE0CCFF : maker ? 0xB4FFE0 : rufus ? top == 3 ? 0xDDB8FF : 0xB8EAFF : 0xC9FFA0, bakel ? 0xFF9AA8 : vesper ? 0xFFB4D0 : maker ? 0xCFC4FF : rufus ? top == 3 ? 0xFF9A94 : 0xDDB8FF : knight ? 0xFFC27A : 0xA8DCFF, k), true);
            if (clock - s.sumAt < 45 && s.sum >= 0.5f) {
                String d = "-" + Math.round(s.sum);
                g.text(f, d, x + 198, y - 1, 0xFFFFE08A, true);
            }
            return true;
        }

        static final String[][] TITLES = {
            {"", ""},
            {"VAELKOR", "The Meltdown Knight"},
            {"MELTDOWN", "Containment has failed"},
            {"CRITICALITY", "Break its core, or get behind a wall"},
            {"MELTDOWN CONTAINED", "Vaelkor has fallen"},
            {"DONAR", "The Thorium Thunderer"},
            {"THUNDERHEAD", "The storm has gone critical"},
            {"CLEAR SKY", "Donar has fallen"},
            {"RUFUS", "The Demon Core"},
            {"THE SCREWDRIVER SLIPS", "August 21, 1945. May 21, 1946. Today."},
            {"SUPERCRITICAL", "Nothing holds it closed anymore"},
            {"TICKLING THE DRAGON", "Hide behind the lead"},
            {"THE CORE SLEEPS", "Rufus has fallen"},
            {"GROUND ZERO", "Nothing grows here"},
            {"WEIGHTLESS", "Stand in a blue circle"},
            {"ORLOGAR", "The Radium Clockmaker"},
            {"MIDNIGHT", "Every hand points at you"},
            {"TWELVE STROKES", "Stand in a lit hour, or break his spring"},
            {"OUT OF TIME", "Orlogar has stopped"},
            {"THE MELTED VAULT", "Containment, level zero"},
            {"THE UNFINISHED TORUS", "Somebody is building a storm in here"},
            {"THE STOPPED CLOCK", "It has been this late for years"},
            {"GROUNDED", "Jump when his hammer falls"},
            {"VESPER", "The Silent Dose"},
            {"LETHAL DOSE", "She drank it first"},
            {"THE LAST DANCE", "Follow the lines, she follows you"},
            {"A QUIET END", "Vesper has fallen"},
            {"THE LAST SALON", "You were expected"},
            {"CHINA SYNDROME", "Nothing underneath will hold"},
            {"RAGNAROK", "The sky pays its debt"},
            {"DO NOT LOOK", "Turn away from the light"}, // Uriel (30 et 31 : numeros utilises par UraniumUriel)
            {"T MINUS TEN", "Break him before zero"},
            {"THE STOPPED TIME", "There is no next second"},
            {"HALF-LIFE", "Half of her is already gone"},
            {"PROMPT CRITICAL", "The two halves have closed"},
            {"FALLING STAR", "Leave the circle, then jump"},
            {"THE DIAL", "Jump over the hands of light"},
            {"POISON RAIN", "Stay in the green light"},
            {"THE LAST HAMMER", "Stand in a blue ring"},
            {"THE GAP", "Stand on the blue line"},
            {"YLEM", "The Matter Before Matter"}, // 40 a 52 : UraniumYlem et UraniumGenesis
            {"VAELKOR, REMADE", "The first fire remembers him"},
            {"DONAR, REMADE", "The first storm had his voice"},
            {"ORLOGAR, REMADE", "Time starts with him, and stops with him"},
            {"VESPER, REMADE", "There was poison before there was blood"},
            {"RUFUS, REMADE", "Every core was once this one"},
            {"URIEL, REMADE", "Let there be light, again"},
            {"EVERYTHING AT ONCE", "They were never six"},
            {"THE BIG CRUNCH", "The universe closes its hand"},
            {"THE FIRST SILENCE", "Ylem has fallen"},
            {"THE FIRST SECOND", "Nothing has happened here yet"},
            {"EVENT HORIZON", "Break the seals, or run out of the circle"},
            {"GENESIS", "Stay in the blue light. It moves"},
            {"YLEM, WHAT REMAINS", "You only killed the part that was alive"}, // 53 a 63 : sa deuxieme vie
            {"VAELKOR, IN PIECES", "Somebody killed him twice"},
            {"DONAR, IN PIECES", "There is no thunder left in him"},
            {"ORLOGAR, IN PIECES", "He does not know what time it is"},
            {"VESPER, IN PIECES", "She still remembers the steps"},
            {"RUFUS, IN PIECES", "The halves no longer fit"},
            {"URIEL, IN PIECES", "One wing is enough to fall"},
            {"NOTHING STAYS BURIED", "They come back in what is left of them"},
            {"THE LAST ECHO", "Even the dead can end"},
            {"HARVEST", "Stay right under him, or run"},
            {"ABSOLUTE ZERO", "There is nothing left to come back"},
            {"TICKLING THE DRAGON", "Stay in the blue light. It moves"}, // 64 : la nova de Rufus releve par Ylem
            {"YLEM, FATHER OF NONE", "He took them all back"}, // 65 a 73 : sa troisieme vie
            {"THE MAW", "Break the seals, or run"},
            {"THE LAST HOUR", "Stand where nothing glows"},
            {"THE CHOIR", "Six voices, one after the other"},
            {"STILL HUNGRY", "They are screaming in there"},
            {"THE TWO ETERNITIES", "Break one, and the other will come for it"},
            {"YLEM, THE ETERNAL", "Whole again, for the last time"},
            {"THE REAPING", "Get right under him"},
            {"THE FIRST BREATH", "Do not stand in front of him"},
            {"BAKEL", "The Molten Colossus"}, // 74 a 81 : UraniumBakel
            {"REMOULDED", "It has set into everything you fear"},
            {"FLASH POINT", "Nothing you pour on it will hold"},
            {"RECYCLED", "Bakel has fallen"},
            {"THE CASTING HALL", "Somebody left the press running"},
            {"THE PRESS", "Stand in a blue circle"},
            {"THE MOULD CLOSES", "Stand on the blue line"},
            {"HARDENED", "It is brittle now. Break it"},
            {"THE WHITE STAR", "Strike it, and it goes back to him"}, // 82, 83 : les regles de Ylem
            {"GOLDEN RINGS", "Stay on the ground for gold. Jump the others"}
        };

        static void title(GuiGraphicsExtractor g, Font f, int w, int h, double now) {
            double age = now - titleAt;
            if (age < 0 || age >= titleDur || title <= 0 || title >= TITLES.length) return;
            double al = Math.min(1, age / 10) * Math.min(1, (titleDur - age) / 18);
            int a = (int) (al * 255);
            if (a < 8) return;
            boolean win = title == 4 || title == 7 || title == 12 || title == 18 || title == 26 || title == 49 || title == 63 || title == UraniumBakel.T_WIN, small = title == 3 || title == 11 || title == 14 || title == 17 || title == 22 || title == 25 || title == 30 || title == 31 || title >= 35 && title < 40 || title == 51 || title == 52 || title == 62 || title == 64 || title >= 66 && title <= 68 || title >= 72 && title < UraniumBakel.T_NAME || title >= UraniumBakel.T_PRESS;
            double film = UraniumCinematics.Client.cinema(Minecraft.getInstance().isPaused() ? 0 : part()); // pendant une cinematique : petit, en bas, le boss reste visible
            int cy = (int) Math.round(Mth.lerp(film, small ? h / 4 : win ? h / 2 - 20 : h * 63 / 100, h * 0.885 - 26)), bh = small ? 20 : 34;
            int dark = (int) (al * 190) << 24;
            g.fillGradient(0, cy - bh, w, cy, 0, dark);
            g.fillGradient(0, cy, w, film > 0.99 ? h : cy + bh, dark, film > 0.99 ? dark : 0);
            String t = TITLES[title][0], s = TITLES[title][1];
            float sc = Math.min((float) Mth.lerp(film, small ? 2 : 3.2, 1.9), (w - 30f) / Math.max(1, f.width(t)));
            sc *= (float) (1 + age / titleDur * 0.06);
            g.pose().pushMatrix();
            g.pose().translate(w / 2f, cy - 4.5f * sc - 3);
            g.pose().scale(sc, sc);
            g.text(f, t, -f.width(t) / 2, 0, a << 24 | (titleColor & 0xFFFFFF), true);
            g.pose().popMatrix();
            int line = (int) (Math.min(1, age / 16) * Math.min(150, w / 3));
            int ly = cy + (int) (4.5f * sc) - 2;
            g.fill(w / 2 - line, ly, w / 2 + line, ly + 1, (int) (al * 150) << 24 | (titleColor & 0xFFFFFF));
            g.centeredText(f, s, w / 2, ly + 5, a << 24 | 0xEDE6D2);
        }
    }
}
