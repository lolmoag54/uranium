package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.mcreator.uranium.entity.DemonCoreEntity;
import net.mcreator.uranium.entity.OrlogarEntity;
import net.mcreator.uranium.entity.VaelkorEntity;
import net.mcreator.uranium.entity.YlemEntity;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.client.event.CalculatePlayerTurnEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Cinematiques des boss (2026-12-23, demande de Paul : « des cinematiques magnifiques pour les phases des boss, quand ils meurent
 * et quand on rentre dans la salle »). Code personnalise verrouille.
 *
 *  - Serveur : play() envoie la scene a tous les joueurs proches et les protege des degats jusqu'a la fin (SAFE).
 *    Les scenes de boss partent de Fight.set (onAttack) ; l'arrivee part de UraniumArenas et de UraniumGroundZero.
 *  - Client : une scene = une liste de plans (Shot). La camera est placee par ComputeFov, juste apres le calcul du jeu : le joueur reste
 *    l'entite suivie, donc on voit son personnage. Bandes noires, interface cachee, commandes bloquees. Touche de saut = passer.
 *  - Un plan est donne en coordonnees autour du sujet : angle (0 = devant lui, sens des aiguilles), distance, hauteur.
 *    Pour un boss, distances et hauteurs sont pour un boss de 4 blocs : elles grandissent avec lui. Si un mur gene, le plan essaie
 *    d'autres angles, puis se rapproche (Client.fit).
 * Pour changer une scene : arrival / intro / phase / death dans Client.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumCinematics {
    static final int ARRIVE = 0, ARRIVE_ZERO = 1, INTRO = 2, PHASE = 3, DEATH = 4, LAST = 5, RITE = 6, SPEECH = 7, POSSESS = 8, FEAST = 9, BIRTH = 10, SPLIT = 11, UNION = 12;
    /** Duree du retour a la vue du joueur. */
    static final int BACK = 24;

    /** a : tick du moment fort (explosion, rugissement). */
    public record Scene(int kind, double x, double y, double z, int entity, int dur, int a, int color) implements CustomPacketPayload {
        public static final Type<Scene> TYPE = new Type<>(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "boss_scene"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Scene> CODEC = StreamCodec.of((buf, v) -> {
            buf.writeByte(v.kind);
            buf.writeDouble(v.x);
            buf.writeDouble(v.y);
            buf.writeDouble(v.z);
            buf.writeVarInt(v.entity);
            buf.writeVarInt(v.dur);
            buf.writeVarInt(v.a);
            buf.writeInt(v.color);
        }, buf -> new Scene(buf.readByte(), buf.readDouble(), buf.readDouble(), buf.readDouble(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readInt()));

        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) {
        e.registrar("scenes1").playToClient(Scene.TYPE, Scene.CODEC, (p, ctx) -> ctx.enqueueWork(() -> Client.accept(p)));
    }

    // ================================================================== serveur
    /** Joueurs en pleine cinematique : tick du serveur jusqu'auquel rien ne les blesse. */
    static final Map<UUID, Integer> SAFE = new HashMap<>();

    static void send(ServerPlayer p, Scene s) {
        int until = p.level().getServer().getTickCount() + s.dur + BACK + 16;
        SAFE.merge(p.getUUID(), until, Math::max);
        p.stopUsingItem();
        PacketDistributor.sendToPlayer(p, s);
    }

    /** Une attaque commence : si c'est une entree, un changement de phase ou la mort, tout le monde regarde. */
    static void onAttack(UraniumBosses.Fight f, int a) {
        if (f.l == null || UraniumBosses.poise(f.b) < 0 || UraniumBosses.aspect(f.b)) return;
        boolean rufus = f.b instanceof DemonCoreEntity, ylem = f.b instanceof YlemEntity;
        if (ylem && (((UraniumYlem) f).lord != null || a == UraniumYlem.SHIFT && (UraniumBosses.phase(f.b) > 18 || UraniumYlem.step(UraniumBosses.phase(f.b)) < 7))) return; // seules ses deux dernieres phases ont une cinematique : le combat ne doit pas s'arreter neuf fois
        int kind, len, mark;
        if (ylem && a == UraniumYlem.FALL) { kind = DEATH; mark = 176; len = 188; } // on croit que c'est fini
        else if (ylem && a == UraniumYlem.RISE) { kind = SPEECH; mark = UraniumYlem.ROAR; len = 560; }
        else if (ylem && a == UraniumYlem.FEAST) { kind = FEAST; mark = UraniumYlem.FULL; len = UraniumYlem.FULL; } // il avale ses six enfants
        else if (ylem && a == UraniumYlem.BIRTH) { kind = BIRTH; mark = 46; len = 126; }
        else if (ylem && a == UraniumYlem.SPLIT) { kind = SPLIT; mark = 60; len = 148; } // il se divise
        else if (ylem && (a == UraniumYlem.FUSE || a == UraniumYlem.FALLEN)) { kind = UNION; mark = 108; len = 166; } // les deux moities se rejoignent
        else if (ylem && a == UraniumYlem.RAISE && !((UraniumYlem) f).shown) { ((UraniumYlem) f).shown = true; kind = POSSESS; mark = 106; len = 116; } // la premiere possession seulement
        else if (a == f.deathId()) {
            kind = DEATH;
            mark = ylem ? 176 : rufus ? 196 : f.b instanceof VaelkorEntity ? 124 : f instanceof UraniumDonar ? 126 : 118;
            len = mark + (rufus ? 74 : 56);
        } else if (rufus && a == UraniumRufus.PHASE_THREE) { kind = PHASE; mark = 80; len = f.length(a) - 6; }
        else if (a == UraniumFury.last(f)) { kind = LAST; mark = UraniumFury.mark(f); len = f.len(a) - 2; }
        else if (a == f.phaseId()) {
            kind = PHASE;
            mark = ylem ? UraniumBosses.phase(f.b) > 18 ? 44 : 40 : rufus ? 60 : f.b instanceof OrlogarEntity ? 51 : 47;
            len = f.length(a) - 2;
        } else if (a == f.introId()) { kind = INTRO; mark = ylem ? 74 : rufus ? 92 : f instanceof UraniumBakel ? 58 : 40; len = f.length(a) - 2; }
        else return;
        double range = rufus || ylem ? 90 : 60;
        UraniumForge.Kind look = UraniumForge.of(f.b);
        int hue = ylem ? UraniumYlem.hue(UraniumBosses.phase(f.b) + (kind == PHASE ? 1 : 0)) : look == null ? f.color() : look.tint[Mth.clamp(UraniumBosses.phase(f.b) + (kind == PHASE || kind == LAST ? 1 : 0), 1, look.phases) - 1]; // la couleur de la forme qui arrive
        Scene s = new Scene(kind, f.b.getX(), f.b.getY(), f.b.getZ(), f.b.getId(), len, mark, hue);
        for (ServerPlayer p : f.l.players()) if (p.isAlive() && !p.isSpectator() && p.distanceToSqr(f.b) < range * range) send(p, s);
    }

    static boolean safe(ServerPlayer p) {
        Integer until = SAFE.get(p.getUUID());
        if (until == null) return false;
        if (p.level().getServer().getTickCount() <= until) return true;
        SAFE.remove(p.getUUID());
        return false;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onHurt(LivingIncomingDamageEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && !e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY) && safe(p)) e.setCanceled(true);
    }

    @SubscribeEvent
    public static void onStopped(ServerStoppedEvent e) { SAFE.clear(); }

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        static final int DRIFT = 0, SOFT = 1, OUT = 2, IN = 3;

        /** Un plan : camera de (a, d, h) a (a, d, h), regard de (avant, droite, haut) a (avant, droite, haut), champ, inclinaison. */
        record Shot(int len, int ease, double[] c0, double[] c1, double[] l0, double[] l1, double f0, double f1, double r0, double r1) {}

        /** Position, cap, hauteur du regard, inclinaison, champ. */
        record View(Vec3 pos, float yaw, float pitch, float roll, double fov) {}

        static Scene scene;
        static List<Shot> shots = List.of();
        static int total, held, skipAt = -1, current = -1, bars;
        static double age;                 // en ticks, avance avec le jeu
        static double turn, scale = 1;     // choix de fit pour le plan en cours
        static float frame;                // cap du sujet au debut du plan
        static Vec3 focus = Vec3.ZERO, focusOld = Vec3.ZERO;
        static View last;
        static boolean locked, loading, fresh;

        static double[] v(double... x) { return x; }
        static Shot shot(int len, int ease, double[] c0, double[] c1, double[] l0, double[] l1, double f0, double f1, double r0, double r1) { return new Shot(Math.max(1, len), ease, c0, c1, l0, l1, f0, f1, r0, r1); }

        // -------------------------------------------------------------- les scenes
        /** Arrivee dans une salle. Repere : centre de la salle, 0 = l'entree (les joueurs sont a 21 blocs). */
        static List<Shot> arrival() {
            return List.of(
                    // la salle entiere, vue d'en haut, les piliers defilent devant
                    shot(58, DRIFT, v(158, 21.5, 12.5), v(78, 21.5, 7), v(0, 0, 4), v(0, 0, 3), 82, 68, 7, 0),
                    // le groupe, vu d'en bas
                    shot(32, DRIFT, v(-7, 15.6, 0.7), v(5, 16.8, 1.0), v(21, 0, 1.5), v(21, 0, 1.5), 62, 54, -4, 2),
                    // derriere eux, face a la lumiere
                    shot(60, DRIFT, v(4, 24.9, 3.6), v(0, 23.6, 2.3), v(0, 0, 4.5), v(0, 0, 2.6), 72, 58, 0, 0));
        }

        /** Arrivee a Ground Zero. Repere : centre de l'arene, 0 = la place d'arrivee (les joueurs sont a 57 blocs). */
        static List<Shot> arrivalZero() {
            return List.of(
                    shot(66, DRIFT, v(24, 92, 44), v(6, 72, 27), v(0, 0, 14), v(0, 0, 9), 78, 64, -6, 0),
                    shot(44, DRIFT, v(38, 17, 1.6), v(-8, 14, 2.6), v(0, 0, 3.2), v(0, 0, 4), 62, 52, 3, -2),
                    shot(60, DRIFT, v(2, 63.5, 3.6), v(0, 60.6, 2.4), v(0, 0, 13), v(0, 0, 8), 74, 60, 0, 0));
        }

        /** Le germe sur l'autel : la porte vue de haut, les six piliers un a un, puis le germe seul. Repere : centre du temple, 0 = la porte. */
        static List<Shot> rite() {
            return List.of(
                    shot(34, SOFT, v(14, 9, 2.0), v(-10, 6, 1.7), v(0, 0, 1.4), v(0, 0, 2.6), 54, 46, 4, 0),
                    shot(108, DRIFT, v(-20, 25, 5), v(200, 21, 13), v(0, 0, 4), v(0, 0, 8), 74, 62, -5, 4),
                    shot(30, IN, v(24, 15, 7), v(6, 5, 9), v(0, 0, 9), v(0, 0, 9.2), 60, 40, 0, -8),
                    shot(24, DRIFT, v(0, 27, 1.6), v(0, 25, 1.5), v(0, 0, 7), v(0, 0, 7), 70, 74, 0, 0));
        }

        static List<Shot> intro(int len, int roar) {
            if (len > 120) return List.of( // Rufus se releve
                    shot(34, DRIFT, v(26, 5.2, 0.7), v(8, 4.2, 1.1), v(0.3, 0, 1.2), v(0.3, 0, 1.6), 58, 46, 5, 0),
                    shot(roar - 34, DRIFT, v(150, 5.6, 0.9), v(58, 6.6, 1.6), v(0, 0, 1.5), v(0, 0, 2.9), 60, 56, -3, 3),
                    shot(len - roar, OUT, v(-9, 5.2, 0.35), v(6, 9.5, 0.8), v(0, 0, 2.7), v(0, 0, 2.5), 88, 66, 4, 0));
            if (roar < 25) return List.of(
                    shot(roar, DRIFT, v(24, 4.6, 0.5), v(12, 3.9, 1.1), v(0, 0, 1.4), v(0, 0, 2.8), 60, 50, 5, 1),
                    shot(len - roar, OUT, v(-16, 5, 0.5), v(12, 8.8, 1.2), v(0, 0, 2.6), v(0, 0, 2.3), 86, 64, -4, 0));
            return List.of(
                    // des pieds a la tete
                    shot(24, SOFT, v(16, 4.2, 0.5), v(-4, 4.1, 3.0), v(0, 0, 0.7), v(0, 0, 3.4), 56, 48, 4, 0),
                    // de dos, vers les joueurs
                    shot(roar - 24, DRIFT, v(152, 5.4, 1.5), v(118, 4.8, 1.9), v(0, 0, 2.6), v(0, 0, 2.7), 54, 48, -3, 0),
                    // le rugissement
                    shot(len - roar, OUT, v(-16, 4.6, 0.45), v(12, 9, 1.1), v(0, 0, 2.7), v(0, 0, 2.3), 90, 64, 5, 0));
        }

        /** Changement de phase : on se rapproche, tout se tait, puis l'explosion repousse la camera. */
        static List<Shot> phase(int len, int burst) {
            List<Shot> l = new ArrayList<>();
            int calm = burst > 40 ? burst / 2 : burst;
            l.add(shot(calm, SOFT, v(32, 6.6, 2.2), v(14, 4.6, 2.7), v(0, 0, 2.4), v(0, 0, 2.6), 62, 48, 0, -6));
            if (burst > 40) l.add(shot(burst - calm, IN, v(196, 5.4, 6.6), v(262, 3.6, 5.6), v(0, 0, 2.2), v(0, 0, 2.4), 64, 42, 8, -4));
            int out = Math.min(38, (len - burst) * 3 / 5);
            l.add(shot(out, OUT, v(4, 3.6, 0.5), v(16, 13, 2.4), v(0, 0, 2.5), v(0, 0, 2.6), 104, 70, -5, 0));
            l.add(shot(len - burst - out, DRIFT, v(-62, 7.4, 0.9), v(-24, 6.2, 1.5), v(0, 0, 2.7), v(0, 0, 2.6), 56, 50, 4, 0));
            return l;
        }

        /** Mort : la chute, le coeur qui s'emballe, un long tour, l'explosion, puis le silence. */
        static List<Shot> death(int len, int boom) {
            int a = Math.min(30, boom / 4), b = Math.min(34, boom / 4), wide = 12;
            return List.of(
                    shot(a, OUT, v(-38, 7.6, 1.2), v(-20, 5, 1.0), v(0, 0, 2.6), v(0, 0, 1.8), 70, 54, 7, 1),
                    shot(b, DRIFT, v(20, 5.4, 1.5), v(-12, 4.7, 1.9), v(0, 0, 2.0), v(0, 0, 2.0), 54, 46, -2, 2),
                    shot(boom - a - b - wide, DRIFT, v(52, 6.8, 1.0), v(196, 9, 6.2), v(0, 0, 1.9), v(0, 0, 1.7), 58, 54, -4, 3),
                    shot(wide + 20, OUT, v(8, 9, 1.1), v(16, 15, 3.4), v(0, 0, 2), v(0, 0, 2.4), 60, 84, 0, 0),
                    shot(len - boom - 20, SOFT, v(24, 10, 2), v(74, 9.5, 8.5), v(0, 0, 0.8), v(0, 0, 0.4), 62, 52, 0, -3));
        }

        /** Quel boss regarde-t-on : 0 Vaelkor, 1 Donar, 2 Orlogar, 3 Vesper, 4 Rufus, -1 inconnu. */
        static int who(Scene s) {
            Minecraft mc = Minecraft.getInstance();
            Entity e = mc.level == null || s.entity < 0 ? null : mc.level.getEntity(s.entity);
            UraniumForge.Kind k = e == null ? null : UraniumForge.of(e);
            return k == UraniumForge.VAELKOR ? 0 : k == UraniumForge.DONAR ? 1 : k == UraniumForge.ORLOGAR ? 2 : k == UraniumForge.VESPER ? 3 : k == UraniumForge.RUFUS ? 4 : k == UraniumForge.YLEM ? 5 : k == UraniumForge.BAKEL ? 7 : -1;
        }

        /** Entrees propres a chaque boss (rugissement a 40, 78 ticks en tout). */
        static List<Shot> entry(int who, int len, int roar) {
            int rest = len - roar;
            return switch (who) {
                case 0 -> List.of( // l'epee trainee, puis le heaume, puis la charge vers nous
                        shot(16, DRIFT, v(70, 3.4, 0.35), v(38, 3.2, 0.5), v(0.2, 0.6, 0.6), v(0, 0.4, 1.2), 46, 42, 9, 4),
                        shot(roar - 16, SOFT, v(-26, 2.9, 3.1), v(-8, 2.2, 3.3), v(0, 0, 3.0), v(0, 0, 3.4), 46, 34, -5, 0),
                        shot(rest, OUT, v(-14, 3.6, 0.3), v(18, 9.5, 0.9), v(0, 0, 2.9), v(0, 0, 2.4), 100, 62, 7, 0));
                case 1 -> List.of( // du ciel jusqu'au marteau
                        shot(18, SOFT, v(40, 7, 9.5), v(24, 5, 4.6), v(0, 0, 1.6), v(0, 0, 2.6), 70, 52, -8, 0),
                        shot(roar - 18, DRIFT, v(-48, 3.6, 1.1), v(-20, 3.0, 1.8), v(0, 0.5, 1.5), v(0, 0.2, 2.7), 46, 42, 4, -2),
                        shot(rest, OUT, v(12, 4.0, 0.25), v(-14, 10.5, 1.6), v(0, 0, 3.4), v(0, 0, 2.4), 104, 66, -6, 0));
                case 2 -> List.of( // un tour complet, comme une aiguille
                        shot(roar, SOFT, v(300, 6.2, 4.4), v(20, 3.6, 2.7), v(0, 0, 2.0), v(0, 0, 3.0), 60, 42, -9, 0),
                        shot(rest, OUT, v(-10, 4.4, 0.5), v(14, 9.6, 2.6), v(0, 0, 2.8), v(0, 0, 2.3), 94, 60, 5, -2));
                case 3 -> List.of( // le masque de tout pres, une coupe, puis la robe qui s'ouvre
                        shot(14, DRIFT, v(200, 5.5, 2.6), v(176, 4.6, 2.8), v(0, 0, 2.6), v(0, 0, 2.8), 44, 40, 0, 3),
                        shot(roar - 14, SOFT, v(34, 3.4, 3.0), v(4, 2.1, 3.5), v(0, 0, 3.3), v(0, 0, 3.5), 44, 32, 10, 0),
                        shot(rest, OUT, v(-24, 3.4, 0.3), v(16, 8.8, 1.8), v(0, 0, 2.7), v(0, 0, 2.2), 96, 60, -10, 0));
                case 5 -> List.of( // Ylem : une bille de lumiere, un tour pendant qu'il se deplie, puis on recule jusqu'a le voir en entier
                        shot(30, SOFT, v(20, 3.2, 2.2), v(6, 2.6, 2.4), v(0, 0, 2.2), v(0, 0, 2.3), 50, 40, 6, 0),
                        shot(roar - 30, DRIFT, v(200, 5.2, 0.8), v(330, 4.2, 1.2), v(0, 0, 2.2), v(0, 0, 2.6), 62, 52, -6, 4),
                        shot(rest, OUT, v(-14, 4.4, 0.3), v(10, 11, 1.2), v(0, 0, 3.0), v(0, 0, 2.6), 100, 66, 6, 0));
                case 7 -> List.of( // Bakel : la flaque au ras du sol, il se dresse, puis le moule s'ouvre sur nous
                        shot(26, DRIFT, v(40, 6.2, 0.5), v(18, 5.2, 0.7), v(0, 0, 0.3), v(0, 0, 0.6), 62, 54, 7, 2),
                        shot(roar - 26, SOFT, v(-60, 6.4, 1.0), v(-22, 5.0, 2.2), v(0, 0, 1.0), v(0, 0, 2.7), 60, 46, -6, 0),
                        shot(rest, OUT, v(-12, 4.2, 0.3), v(14, 10.5, 1.0), v(0, 0, 3.2), v(0, 0, 2.5), 102, 66, 7, 0));
                default -> intro(len, roar);
            };
        }

        /** Derniere forme : le visage, un silence en spirale, l'explosion vue du sol, puis le ciel qui s'ouvre au-dessus de lui. */
        static List<Shot> last(int who, int len, int burst) {
            int a = burst * 2 / 5, b = burst - a, out = Math.min(34, (len - burst) / 2), side = who % 2 == 0 ? 1 : -1;
            return List.of(
                    shot(a, SOFT, v(26 * side, 4.4, 2.0), v(8 * side, 2.5, 3.1), v(0, 0, 2.2), v(0, 0, 3.2), 54, 36, 7 * side, 0),
                    shot(b, IN, v(150 * side, 6.4, 8.6), v(330 * side, 3.4, 5.2), v(0, 0, 1.8), v(0, 0, 2.6), 66, 40, -10 * side, 12 * side),
                    shot(out, OUT, v(6 * side, 3.0, 0.3), v(-14 * side, 13.5, 0.8), v(0, 0, 2.8), v(0, 0, 3.0), 112, 70, 8 * side, 0),
                    shot(len - burst - out, DRIFT, v(-34 * side, 5.2, 0.35), v(-10 * side, 4.4, 0.5), v(0, 0, 3.2), v(0, 0, 4.6), 82, 74, -4 * side, 0));
        }

        /** Ylem sort de terre et parle (les durees suivent UraniumYlem.rise) : le sol vide, la main, son visage, ses six enfants derriere lui, il se penche, il rugit. */
        static List<Shot> speech() {
            return List.of(
                    shot(58, DRIFT, v(20, 9, 1.2), v(6, 7.4, 1.4), v(0, 0, 0.7), v(0, 0, 0.4), 66, 56, 6, 0),
                    shot(92, DRIFT, v(-34, 5.4, 0.35), v(-10, 6.4, 0.7), v(0, 0, 0.6), v(0, 0, 2.4), 62, 58, -5, 2),
                    shot(114, SOFT, v(-48, 3.4, 3.5), v(-26, 2.8, 3.9), v(0, 0, 3.8), v(0, 0, 4.0), 48, 38, 5, 0),
                    shot(118, DRIFT, v(22, 13.5, 2.6), v(-14, 12, 3.6), v(0, 0, 2.6), v(0, 0, 2.6), 72, 66, -4, 3),
                    shot(62, SOFT, v(-14, 4.0, 1.0), v(-3, 3.2, 1.4), v(0, 0, 3.5), v(0, 0, 3.9), 58, 46, -6, 0),
                    shot(68, IN, v(200, 7, 6.5), v(330, 4.6, 5), v(0, 0, 2.6), v(0, 0, 3.0), 64, 42, 8, -6),
                    shot(48, OUT, v(4, 4.4, 0.4), v(10, 11.5, 1.6), v(0, 0, 3.0), v(0, 0, 2.6), 104, 68, 6, 0));
        }

        /** La premiere possession : il devient une boule, la tombe sort, la boule entre dans le mort. */
        static List<Shot> possession() {
            return List.of(
                    shot(34, SOFT, v(24, 6.6, 2.2), v(6, 4.4, 2.9), v(0, 0, 2.6), v(0, 0, 2.9), 60, 46, 4, 0),
                    shot(50, DRIFT, v(-30, 4.8, 0.5), v(-8, 4.2, 0.9), v(0, 0, 0.9), v(0, 0, 1.0), 60, 52, -4, 2),
                    shot(32, IN, v(40, 5.0, 2.6), v(14, 3.0, 1.2), v(0, 0, 1.8), v(0, 0, 1.0), 62, 42, 6, -6));
        }

        /** Un plan donne en blocs autour du sujet, pour un sujet de cette echelle : angle, distance, hauteur ; regard : avant, droite, haut. */
        static Shot blocks(int len, int ease, double scale, double[] c0, double[] c1, double[] l0, double[] l1, double f0, double f1, double r0) {
            double k = 9.5 * scale / 4;
            return shot(len, ease, v(c0[0], c0[1] / k, c0[2] / k), v(c1[0], c1[1] / k, c1[2] / k), v(l0[0] / k, l0[1], l0[2] / k), v(l1[0] / k, l1[1], l1[2] / k), f0, f1, r0, 0);
        }

        /** Il devore ses enfants (instants : UraniumYlem.feast ; 0 = le sud, l'avant de la tombe). Le sujet est Ylem : il ne quitte la tombe que pour la poursuite. */
        static List<Shot> feast() {
            List<Shot> l = new ArrayList<>(List.of(
                    blocks(52, DRIFT, 1.5, v(34, 40, 8), v(14, 30, 4), v(0, 0, 2), v(0, 0, 5), 70, 60, 6), // la tombe sort
                    blocks(24, SOFT, 1.5, v(-26, 20, 2.4), v(-20, 16, 3.2), v(0, 0, 4), v(0, 0, 3.4), 58, 46, -4), // ca cogne, la dalle saute
                    blocks(30, OUT, 1.5, v(-14, 22, 2), v(-8, 27, 3), v(2, 0, 4), v(4, 0, 2.6), 78, 64, -4),
                    blocks(38, SOFT, 1.5, v(20, 19.5, 1.1), v(9, 19, 0.9), v(9, 0, 1.4), v(12.5, 0, 0.8), 56, 42, 3), // il rampe vers nous
                    blocks(42, DRIFT, 1.5, v(64, 19, 2.6), v(46, 17, 4), v(10, 0, 1.6), v(4, 0, 2.6), 70, 62, -5), // la main
                    blocks(62, DRIFT, 1.6, v(-40, 25, 7), v(-14, 27, 5), v(3, 0, 1), v(4, 0, 0.8), 74, 68, 4), // les autres
                    blocks(52, SOFT, 1.6, v(34, 23, 1.6), v(40, 20, 1.4), v(7, 10, 1), v(7.4, 10.6, 1), 58, 46, 3), // Donar supplie
                    blocks(98, DRIFT, 1.6, v(-30, 31, 1.6), v(-10, 26, 2.4), v(0, 0, 2), v(0, 0, 10), 68, 62, -5), // il sort derriere eux
                    blocks(82, SOFT, 1.6, v(-30, 19, 9), v(-8, 14, 12), v(0, 0, 11), v(0, 0, 14.4), 58, 44, 5), // son visage
                    blocks(54, DRIFT, 1.6, v(0, 28, 5), v(12, 23, 9), v(3, 5, 6), v(3, 2, 12.5), 66, 56, -4), // il prend Donar
                    blocks(46, SOFT, 1.6, v(4, 19, 13), v(-10, 23, 12), v(2, 0, 14.5), v(1, 0, 14), 62, 56, 5), // et le dechire
                    blocks(40, SOFT, 1.7, v(-46, 27, 6), v(-34, 23, 14), v(3, -2, 8), v(1, 0, 16.5), 68, 58, -5), // Vesper
                    blocks(24, DRIFT, 1.8, v(-145, 24, 15), v(-135, 21, 12), v(3.8, -1.4, 6), v(3.8, -1.4, 8), 80, 68, 7), // la poursuite : la camera reste dans l'arene
                    blocks(28, DRIFT, 1.9, v(24, 25, 15), v(12, 21, 12), v(-1, -4, 6), v(-1, -4, 8), 80, 68, -7),
                    blocks(34, DRIFT, 2.0, v(-24, 26, 12), v(-12, 21, 12), v(-1, 4, 7), v(-1, 4, 10), 80, 68, 7),
                    blocks(96, DRIFT, 2.4, v(-10, 27, 5), v(14, 29, 5), v(0, 0, 16), v(0, 0, 20), 80, 92, -5), // il gonfle
                    blocks(56, SOFT, 2.7, v(14, 29, 5), v(50, 23, 7), v(0, 0, 20), v(0, 0, 8), 90, 56, 5))); // il se recroqueville
            l.add(blocks(UraniumYlem.FULL - 858, IN, 2.7, v(50, 23, 7), v(66, 17, 7.6), v(0, 0, 8), v(0, 0, 8), 56, 34, 0)); // la lumiere
            return l;
        }

        /** Le geant se deploie : il sort de la lumiere, puis on recule jusqu'a le voir en entier. Sa boite fait 18 blocs de haut. */
        static List<Shot> birth(int len, int roar) {
            return List.of(
                    shot(roar, DRIFT, v(28, 6.4, 0.8), v(10, 5.6, 0.9), v(0, 0, 1.6), v(0, 0, 2.0), 66, 58, 6, 0),
                    shot(44, OUT, v(-10, 3.4, 0.25), v(12, 7.4, 0.8), v(0, 0, 2.8), v(0, 0, 2.6), 104, 72, -6, 0),
                    shot(len - roar - 44, DRIFT, v(-52, 6.6, 0.6), v(-24, 5.8, 1.6), v(0, 0, 2.6), v(0, 0, 2.6), 70, 62, 4, 0));
        }

        /** Il se dechire (60), puis les deux moities cote a cote. La moitie suivie part de 9 blocs a sa gauche : le regard vise le milieu. */
        static List<Shot> split() {
            return List.of(
                    shot(32, SOFT, v(18, 5.2, 1.4), v(5, 4.0, 2.6), v(0, 0, 2.2), v(0, 0, 3.0), 62, 46, 5, 0),
                    shot(28, IN, v(-30, 6.2, 1.2), v(-8, 4.6, 2.2), v(0, 0, 2.4), v(0, 0, 2.4), 64, 44, -7, 4),
                    shot(44, OUT, v(2, 5.4, 0.4), v(6, 7.0, 1.0), v(0, 9, 2.6), v(0, 9, 2.4), 108, 84, 6, 0),
                    shot(44, DRIFT, v(-22, 7.0, 0.8), v(8, 6.8, 1.8), v(0, 9, 2.4), v(0, 9, 2.3), 80, 74, -4, 2));
        }

        /** Les deux moities se rejoignent : un tour pendant que l'une se defait (80), la boule, puis le corps entier (108). */
        static List<Shot> union() {
            return List.of(
                    shot(36, OUT, v(-34, 6.8, 1.0), v(-20, 6.0, 0.9), v(0, 0, 2.2), v(0, 0, 1.6), 78, 68, 6, 0),
                    shot(44, DRIFT, v(60, 6.8, 1.2), v(110, 6.4, 2.6), v(0, 0, 1.9), v(0, 0, 2.0), 76, 66, -5, 3),
                    shot(28, IN, v(24, 6.4, 1.4), v(6, 4.6, 1.6), v(0, 0, 1.8), v(0, 0, 1.9), 66, 42, 8, -4),
                    shot(30, OUT, v(-8, 3.6, 0.3), v(8, 7.2, 0.9), v(0, 0, 2.8), v(0, 0, 2.5), 108, 74, -6, 0),
                    shot(28, DRIFT, v(-40, 6.6, 0.7), v(-22, 6.0, 1.5), v(0, 0, 2.6), v(0, 0, 2.6), 70, 62, 4, 0));
        }

        static List<Shot> shots(Scene s) {
            return switch (s.kind) {
                case ARRIVE -> arrival();
                case ARRIVE_ZERO -> arrivalZero();
                case RITE -> rite();
                case INTRO -> entry(who(s), s.dur, s.a);
                case PHASE -> phase(s.dur, s.a);
                case LAST -> last(who(s), s.dur, s.a);
                case SPEECH -> speech();
                case POSSESS -> possession();
                case FEAST -> feast();
                case BIRTH -> birth(s.dur, s.a);
                case SPLIT -> split();
                case UNION -> union();
                default -> death(s.dur, s.a);
            };
        }

        /** Lumiere de l'image : bords sombres qui battent avant le moment fort, puis un voile de la couleur du boss. */
        static void grade(GuiGraphicsExtractor g, int w, int h, double t, double k) {
            if (room() || k <= 0.01) return;
            double to = scene.a - t, near = to > 0 ? Mth.clamp(1 - to / 40, 0, 1) : Mth.clamp(1 + to / 14, 0, 1), beat = 0.75 + 0.25 * Math.sin(t * 0.7);
            int edge = (int) (k * (70 + (scene.kind == INTRO ? 30 : 110) * near * beat)), n = 18, sw = Math.max(2, w / 70);
            for (int i = 0; i < n; i++) {
                int al = (int) (edge * Math.pow(1 - i / (double) n, 2));
                if (al < 2) break;
                g.fill(i * sw, 0, (i + 1) * sw, h, al << 24);
                g.fill(w - (i + 1) * sw, 0, w - i * sw, h, al << 24);
            }
            if (to <= 0 && to > -22) { // apres le choc : la couleur envahit l'image et se retire
                double f = 1 + to / 22;
                g.fill(0, 0, w, h, (int) (58 * f * f * k) << 24 | scene.color & 0xFFFFFF);
            }
        }

        // -------------------------------------------------------------- deroulement
        static boolean room() { return scene.kind == ARRIVE || scene.kind == ARRIVE_ZERO || scene.kind == RITE; }
        static boolean active() { return scene != null; }
        static double now(double partial) { return age + (Minecraft.getInstance().isPaused() || loading ? 0 : partial); }

        static void accept(Scene s) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || mc.player.isDeadOrDying() || mc.player.isSpectator()) return;
            boolean chained = scene != null && skipAt < 0;
            if (!chained && scene == null) last = null;
            scene = s;
            shots = shots(s);
            total = 0;
            for (Shot x : shots) total += x.len;
            total = Math.min(total, s.dur);
            age = 0;
            held = 0;
            skipAt = -1;
            current = -1;
            fresh = true;
            focus = focusOld = new Vec3(s.x, s.y, s.z);
            if (mc.screen instanceof net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>) mc.player.closeContainer();
            lock(mc, true);
        }

        static void lock(Minecraft mc, boolean on) {
            if (mc.player == null) return;
            if (on) { mc.player.input = new ClientInput(); mc.player.setSprinting(false); }
            else if (locked) mc.player.input = new KeyboardInput(mc.options);
            locked = on;
        }

        static void stop(Minecraft mc) {
            scene = null;
            shots = List.of();
            last = null;
            lock(mc, false);
        }

        static Entity subject() { return Minecraft.getInstance().level == null || room() ? null : Minecraft.getInstance().level.getEntity(scene.entity); }

        @SubscribeEvent
        public static void onTick(ClientTickEvent.Post e) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) { if (scene != null) { scene = null; shots = List.of(); last = null; } locked = false; bars = 0; return; }
            if (mc.isPaused()) return;
            boolean on = active() && skipAt < 0 && age < total;
            bars = Mth.clamp(bars + (on ? 1 : -1), 0, 12);
            if (!active()) return;
            if (mc.player.isDeadOrDying() || mc.player.isSpectator()) { stop(mc); return; }
            // l'ecran de chargement cache le debut : la scene l'attend (3 s au plus)
            loading = mc.screen instanceof LevelLoadingScreen && held < 60;
            if (loading) { held++; return; }
            if (!locked || mc.player.input instanceof KeyboardInput) lock(mc, true);
            Entity s = subject();
            focusOld = focus;
            if (s != null) focus = s.position();
            age++;
            boolean jump = false;
            while (UraniumKeys.SKIP.consumeClick()) jump = true;
            if (jump && skipAt < 0 && age > 12 && age < total) skipAt = (int) age;
            double end = skipAt >= 0 ? skipAt : total;
            if (age >= end + (skipAt >= 0 ? 12 : BACK)) stop(mc);
        }

        static double ease(int kind, double k) {
            return switch (kind) {
                case SOFT -> k * k * (3 - 2 * k);
                case OUT -> 1 - Math.pow(1 - k, 4);
                case IN -> k * k;
                default -> k + 0.12 * Math.sin(Math.PI * 2 * k) / (Math.PI * 2) * -1; // presque constant, departs et arrets a peine adoucis
            };
        }

        /** Un point du plan dans le monde. size : taille du sujet. */
        static Vec3 cam(Shot s, double e, Vec3 o, double size, double turn, double k) {
            double a = Mth.lerp(e, s.c0[0], s.c1[0]) + turn, d = Mth.lerp(e, s.c0[1], s.c1[1]) * size, h = Mth.lerp(e, s.c0[2], s.c1[2]) * size;
            Vec3 f = UraniumBosses.dir((float) (frame + a)), p = o.add(f.x * d, h, f.z * d);
            return k >= 1 ? p : look(s, e, o, size).lerp(p, k);
        }

        static Vec3 look(Shot s, double e, Vec3 o, double size) {
            return UraniumBosses.local(o, frame, Mth.lerp(e, s.l0[0], s.l1[0]) * (room() ? 1 : size), Mth.lerp(e, s.l0[1], s.l1[1]), Mth.lerp(e, s.l0[2], s.l1[2]) * size);
        }

        /** Part du trajet regard-camera qui est libre (1 = rien ne gene), au pire moment du plan. */
        static double clear(Shot s, Vec3 o, double size, double turn) {
            Minecraft mc = Minecraft.getInstance();
            double worst = 1;
            for (int i = 0; i <= 8; i++) {
                Vec3 l = look(s, i / 8.0, o, size), c = cam(s, i / 8.0, o, size, turn, 1);
                HitResult h = mc.level.clip(new ClipContext(l, c, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player));
                if (h.getType() == HitResult.Type.MISS) continue;
                double d = c.distanceTo(l);
                worst = Math.min(worst, Math.max(0.12, (h.getLocation().distanceTo(l) - 0.5) / d));
            }
            return worst;
        }

        /** Choisit le meilleur angle pour ce plan : celui de la scene, sinon un autre autour du sujet. */
        static void fit(Shot s, Vec3 o, double size) {
            turn = 0;
            scale = 1;
            if (room()) return;
            double best = -1;
            for (double t : new double[]{0, 35, -35, 70, -70, 110, -110, 180}) {
                double k = clear(s, o, size, t), score = k - Math.abs(t) / 900;
                if (score > best) { best = score; turn = t; scale = k; }
                if (t == 0 && k > 0.93) break;
            }
        }

        static float yawTo(Vec3 d) { return (float) Math.toDegrees(Math.atan2(-d.x, d.z)); }
        static float pitchTo(Vec3 d) { return (float) -Math.toDegrees(Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z))); }

        /** Ce que la camera doit montrer a cet instant, ou null pour laisser le jeu faire. */
        static View view(double partial, double fov) {
            Minecraft mc = Minecraft.getInstance();
            LocalPlayer me = mc.player;
            if (!active() || me == null) return null;
            double t = now(partial), end = skipAt >= 0 ? skipAt : total;
            float p = (float) partial;
            View mine = new View(me.getEyePosition(p), me.getViewYRot(p), me.getViewXRot(p), 0, fov);
            if (t >= end && last != null) { // retour dans les yeux du joueur
                double k = Mth.clamp((t - end) / (skipAt >= 0 ? 12.0 : BACK), 0, 1);
                return mix(last, mine, k * k * k * (k * (6 * k - 15) + 10));
            }
            Entity b = subject();
            Vec3 o = b != null ? b.getPosition(p) : focusOld.lerp(focus, partial);
            double size = b != null ? b.getBbHeight() / 4 : room() ? 1 : lastSize;
            if (b != null) lastSize = size;
            int i = 0;
            double q = t;
            while (i < shots.size() - 1 && q >= shots.get(i).len) q -= shots.get(i++).len;
            Shot s = shots.get(i);
            if (i != current) {
                current = i;
                if (room() || scene.kind == FEAST) frame = 0; // l'entree est au sud
                else if (b != null) frame = b instanceof Mob m ? m.yBodyRot : b.getYRot();
                fit(s, o, size);
            }
            double e = ease(s.ease, Mth.clamp(q / s.len, 0, 1));
            Vec3 at = cam(s, e, o, size, turn, scale), look = look(s, e, o, size), head = close(i) ? head(b, o, t) : null;
            if (head != null) {
                double up = (Mth.lerp(e, s.c0[2], s.c1[2]) - Mth.lerp(e, s.l0[2], s.l1[2])) * size;
                at = head.add(at.subtract(look).multiply(1, 0, 1)).add(0, up, 0);
                look = head;
            }
            Vec3 d = look.subtract(at);
            // la camera respire : un leger flottement, comme tenue a la main
            double sway = 0.5;
            View out = new View(at, yawTo(d) + (float) (Math.sin(t * 0.045) * sway), pitchTo(d) + (float) (Math.sin(t * 0.061 + 1) * sway * 0.7), (float) (Mth.lerp(e, s.r0, s.r1) + Math.sin(t * 0.037 + 2) * sway * 0.6), Mth.lerp(e, s.f0, s.f1));
            if (first != null && i == 0 && t < 12) { double k = Mth.clamp(t / 12, 0, 1); out = mix(first, out, k * k * (3 - 2 * k)); } // on quitte les yeux du joueur en douceur
            last = out;
            return out;
        }

        /** Ce plan est-il un gros plan du visage ? */
        static boolean close(int i) {
            if (scene.kind == LAST) return i == 0;
            int w = scene.kind == INTRO ? who(scene) : -1;
            return i == 1 && (w == 0 || w == 1 || w == 3);
        }

        /** Tete du boss dans le monde, a l'instant t de son animation. */
        static Vec3 head(Entity b, Vec3 o, double t) {
            UraniumForge.Kind k = b instanceof Mob ? UraniumForge.of(b) : null;
            return k == null ? null : k.socket(UraniumBosses.attack(b), t, "head", 0, 4, 0, o, ((Mob) b).yBodyRot);
        }

        static double lastSize = 1;
        /** Vue du joueur au debut d'une scene de combat (null : on commence par une coupe). */
        static View first;

        static View mix(View a, View b, double k) {
            return new View(a.pos.lerp(b.pos, k), Mth.rotLerp((float) k, a.yaw, b.yaw), (float) Mth.lerp(k, a.pitch, b.pitch), (float) Mth.lerp(k, a.roll, b.roll), Mth.lerp(k, a.fov, b.fov));
        }

        // -------------------------------------------------------------- camera
        static final java.lang.reflect.Method SET_POSITION = ObfuscationReflectionHelper.findMethod(Camera.class, "setPosition", Vec3.class);
        static final java.lang.reflect.Method SET_ROTATION = ObfuscationReflectionHelper.findMethod(Camera.class, "setRotation", float.class, float.class, float.class);
        static final java.lang.reflect.Field DETACHED = ObfuscationReflectionHelper.findField(Camera.class, "detached");
        static boolean broken;

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void onFov(ViewportEvent.ComputeFov e) {
            if (!active() || broken || !e.usedConfiguredFov()) return;
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null || e.getCamera().entity() != mc.player) return;
            if (fresh) { // premiere image : d'ou l'on part
                fresh = false;
                Vec3 p = e.getCamera().position();
                first = room() || last != null ? null : new View(p, e.getCamera().yRot(), e.getCamera().xRot(), 0, e.getFOV());
            }
            View v = view(e.getPartialTick(), e.getFOV());
            if (v == null) return;
            float[] s = UraniumBosses.Client.shake(e.getPartialTick());
            try {
                SET_ROTATION.invoke(e.getCamera(), v.yaw + s[0], Mth.clamp(v.pitch + s[1], -89.5f, 89.5f), v.roll + s[2]);
                SET_POSITION.invoke(e.getCamera(), v.pos);
                // on voit son personnage, sauf quand la camera rentre dans sa tete
                DETACHED.setBoolean(e.getCamera(), v.pos.distanceTo(mc.player.getEyePosition((float) e.getPartialTick())) > (now(e.getPartialTick()) >= (skipAt >= 0 ? skipAt : total) ? 2.6 : 1.1));
            } catch (ReflectiveOperationException x) {
                broken = true;
                UraniumMod.LOGGER.error("Boss scenes: camera not available", x);
                stop(mc);
                return;
            }
            e.setFOV((float) v.fov);
        }

        // -------------------------------------------------------------- commandes et interface
        @SubscribeEvent
        public static void onMouse(CalculatePlayerTurnEvent e) { if (active()) e.setMouseSensitivity(-1 / 3.0); } // = immobile

        @SubscribeEvent
        public static void onClick(InputEvent.InteractionKeyMappingTriggered e) { if (active()) { e.setSwingHand(false); e.setCanceled(true); } }

        @SubscribeEvent
        public static void onHand(RenderHandEvent e) { if (active()) e.setCanceled(true); }

        @SubscribeEvent
        public static void onOutline(ExtractBlockOutlineRenderStateEvent e) { if (active()) e.setCanceled(true); }

        static final Identifier BARS = Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "boss_scene"), HUD = Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "boss_hud");

        @SubscribeEvent
        public static void onLayer(RenderGuiLayerEvent.Pre e) { if (active() && !e.getName().equals(BARS) && !e.getName().equals(HUD)) e.setCanceled(true); }

        @SubscribeEvent
        public static void layers(RegisterGuiLayersEvent e) { e.registerBelowAll(BARS, Client::draw); }

        /** 0 = jeu normal, 1 = bandes noires en place. Les titres s'en servent pour se faire petits, sous l'image. */
        static double cinema(double part) {
            boolean on = active() && skipAt < 0 && age < total;
            double k = Mth.clamp((bars + (on ? part : -part)) / 12.0, 0, 1);
            return k * k * (3 - 2 * k);
        }

        static void draw(GuiGraphicsExtractor g, DeltaTracker dt) {
            if (bars <= 0 && !active()) return;
            Minecraft mc = Minecraft.getInstance();
            int w = g.guiWidth(), h = g.guiHeight();
            double part = mc.isPaused() ? 0 : UraniumBosses.Client.part(), t = active() ? now(part) : 0;
            boolean on = active() && skipAt < 0 && age < total;
            double k = cinema(part);
            // voile sombre en haut et en bas, puis les bandes de cinema
            int bh = (int) Math.round(h * 0.115 * k), veil = (int) (120 * k) << 24;
            g.fillGradient(0, bh, w, bh + h / 6, veil, 0);
            g.fillGradient(0, h - bh - h / 5, w, h - bh, 0, veil);
            if (active() && room()) { // on sort du noir
                double black = loading || age <= 0 ? 1 : Mth.clamp(1 - (t - 4) / 22, 0, 1);
                if (black > 0.01) g.fill(0, 0, w, h, (int) (255 * black) << 24);
            }
            if (active()) grade(g, w, h, t, k);
            if (active() && skipAt < 0 && current > 0 && t < total) { // coupe : un battement tres court entre deux plans
                double q = t;
                for (int i = 0; i < current; i++) q -= shots.get(i).len;
                double cut = 1 - q / 5;
                if (cut > 0 && cut <= 1) g.fill(0, 0, w, h, (int) (110 * cut * cut) << 24);
            }
            g.fill(0, 0, w, bh, 0xFF000000);
            g.fill(0, h - bh, w, h, 0xFF000000);
            if (bh > 0 && active()) { // filet de la couleur du boss
                int c = (int) (70 * k) << 24 | scene.color & 0xFFFFFF;
                g.fill(0, bh, w, bh + 1, c);
                g.fill(0, h - bh - 1, w, h - bh, c);
            }
            if (on && age > 20 && bh > 12) {
                String s = "[" + UraniumKeys.SKIP.shown() + "] Skip";
                g.text(mc.font, s, w - mc.font.width(s) - 8, h - bh / 2 - 4, 0x90FFFFFF, false);
            }
        }
    }
}
