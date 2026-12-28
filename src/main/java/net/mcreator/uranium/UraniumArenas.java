package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Salles de boss (2026-12-23, demande de Paul : « quand tu utilises l'item pour faire spawn le boss, ca teleporte celui qui
 * l'utilise et ses potes dans une salle generee pour se battre »). Code personnalise verrouille.
 *
 *  - L'objet d'invocation (sceau, balise, cle) dessine un cercle de PARTY blocs. Au bout de 4 s, le porteur et tous les joueurs
 *    dans le cercle partent ensemble. Chaque boss a sa salle : Room.VAULT (Vaelkor), Room.TOKAMAK (Donar), Room.CLOCK (Orlogar), Room.SALON (Vesper), Room.MOULD (Bakel).
 *  - Les salles sont dans la dimension vide « uranium:boss_arena » (2 fichiers JSON hors MCreator : dimension et dimension_type).
 *    Elles sont reconstruites a neuf a chaque combat, couche par couche, pendant les 4 s du rituel. Plusieurs groupes peuvent
 *    se battre en meme temps : chacun a son emplacement (SLOTS), a 256 blocs des autres.
 *  - Victoire : un portail s'ouvre a l'entree de la salle (UraniumBossPortal), il ramene chacun la ou il etait.
 *  - Mort : les affaires et l'experience tombent la ou le joueur se tenait avant de partir. Tous morts : le boss s'en va et
 *    l'objet d'invocation revient au meme endroit.
 *  - Rufus a deja son arene (UraniumGroundZero) ; il utilise seulement le meme rayon PARTY.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumArenas {
    static final ResourceKey<Level> KEY = ResourceKey.create(Registries.DIMENSION, Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "boss_arena"));
    /** Rayon du cercle : tous les joueurs dedans partent avec celui qui utilise l'objet. */
    static final double PARTY = 10;
    static final int FLOOR = 64, SLOTS = 16, SPACING = 256;
    static final int R = 27, WALL = 3, LOW = -3, HIGH = 26;   // rayon interieur, epaisseur du mur, premiere et derniere couche (0 = pieds)
    static final int RITUAL = 74, CALL = 140;                 // duree du rituel, puis temps entre l'arrivee et le boss
    static final Vec3 ENTRY = new Vec3(0, 0, 21);
    static final String HOME = "uranium_arena_home";

    enum Room {
        VAULT("vaelkor", UraniumBosses.SIGIL, 19, UraniumBosses.ORANGE),
        TOKAMAK("thoriumboss", UraniumBosses.BEACON, 20, UraniumBosses.BLUE),
        CLOCK("orlogar", UraniumOrlogar.KEY, 21, UraniumOrlogar.RADIUM),
        SALON("vesper", UraniumVesper.KEY, 27, UraniumVesper.VIOLET),
        MOULD("bakel", UraniumBakel.KEY, UraniumBakel.T_ROOM, UraniumBakel.AMBER);

        final String boss, item;
        final int title, color;
        Room(String boss, String item, int title, int color) { this.boss = boss; this.item = item; this.title = title; this.color = color; }
    }

    static boolean in(Level l) { return l.dimension().equals(KEY); }

    static void say(ServerPlayer p, String s, ChatFormatting c) { p.sendOverlayMessage(Component.literal(s).withStyle(c)); }

    // ================================================================== utiliser l'objet
    static Room roomOf(ItemStack s) {
        for (Room r : Room.values()) if (UraniumBosses.holds(s, r.item)) return r;
        return null;
    }

    @SubscribeEvent
    public static void onUseBlock(PlayerInteractEvent.RightClickBlock e) {
        Room r = roomOf(e.getItemStack());
        if (r == null) return;
        e.setCanceled(true);
        e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        if (e.getEntity() instanceof ServerPlayer sp) call(sp, e.getItemStack(), r, 0);
    }

    @SubscribeEvent
    public static void onUseAir(PlayerInteractEvent.RightClickItem e) {
        if (in(e.getLevel()) && e.getItemStack().getItem() instanceof BucketItem && !e.getEntity().isCreative()) { // pas de lave ni d'eau dans la salle
            e.setCanceled(true);
            return;
        }
        Room r = roomOf(e.getItemStack());
        if (r == null) return;
        e.setCanceled(true);
        e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
        if (e.getEntity() instanceof ServerPlayer sp) call(sp, e.getItemStack(), r, 0);
    }

    static void call(ServerPlayer sp, ItemStack stack, Room room, int squad) {
        ServerLevel l = (ServerLevel) sp.level(), a = l.getServer().getLevel(KEY);
        String why = null;
        int slot = -1;
        if (sp.isSpectator()) return;
        for (Session s : SESSIONS) if (s.owner.equals(sp.getUUID()) && s.stage == Stage.RITUAL) return; // deja en cours
        if (l.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) why = "The boss will not come in peaceful difficulty.";
        else if (in(l) || UraniumGroundZero.in(l) || UraniumGenesis.in(l)) why = "It does not answer here.";
        else if (a == null) why = "The boss rooms are missing from this world.";
        else if ((slot = freeSlot(a)) < 0) why = "Every boss room is busy. Try again later.";
        if (why != null) { say(sp, why, ChatFormatting.RED); return; }
        if (squad == 0) { // d'abord le menu ; la reponse revient ici avec l'objet encore en main
            UraniumSquad.ask(sp, room == Room.TOKAMAK ? "Donar" : room.boss, room.color, PARTY, n -> { for (net.minecraft.world.InteractionHand h : net.minecraft.world.InteractionHand.values()) if (roomOf(sp.getItemInHand(h)) == room) { call(sp, sp.getItemInHand(h), room, n); return; } });
            return;
        }
        if (!sp.isCreative()) stack.shrink(1);
        SESSIONS.add(new Session(room, slot, sp, l, squad));
    }

    // ================================================================== emplacements
    static final List<Session> SESSIONS = new ArrayList<>();

    static Vec3 center(int slot) { return new Vec3((slot % 4) * SPACING + 0.5, FLOOR, (slot / 4) * SPACING + 0.5); }

    /** Centre de la salle la plus proche (pour les attaques qui se calent sur le decor). */
    static Vec3 nearest(Vec3 p) { return new Vec3(Math.round((p.x - 0.5) / SPACING) * (double) SPACING + 0.5, FLOOR, Math.round((p.z - 0.5) / SPACING) * (double) SPACING + 0.5); }

    static boolean near(Vec3 c, Entity e) { return Math.abs(e.getX() - c.x) < SPACING / 2.0 && Math.abs(e.getZ() - c.z) < SPACING / 2.0; }

    static int freeSlot(ServerLevel a) {
        next:
        for (int i = 0; i < SLOTS; i++) {
            for (Session s : SESSIONS) if (s.slot == i) continue next;
            for (ServerPlayer p : a.players()) if (near(center(i), p)) continue next;
            return i;
        }
        return -1;
    }

    // ================================================================== un combat
    enum Stage { RITUAL, ENTER, FIGHT, OPEN, DONE }

    static final class Session {
        final Room room;
        final int slot, squad;
        final UUID owner;
        final boolean free; // appele en creatif : rien a rendre
        final ServerLevel from;
        final Vec3 spot, c;
        final long seed;
        final Set<UUID> party = new HashSet<>();
        Stage stage = Stage.RITUAL;
        int t, layer = LOW, lonely, openAt;
        /** Decor : 0 = calme, 1 = phase 2, 2 = derniere forme (le plafond s'ouvre). wave : rayon atteint par le changement (< 0 : rien en cours). */
        int mood, wave = -1;
        Mob boss;

        Session(Room room, int slot, ServerPlayer sp, ServerLevel from, int squad) {
            this.squad = squad;
            this.room = room;
            this.slot = slot;
            this.owner = sp.getUUID();
            this.free = sp.isCreative();
            this.from = from;
            this.spot = sp.position();
            this.c = center(slot);
            this.seed = from.getRandom().nextLong();
            UraniumBosses.fx(from, UraniumBosses.CIRCLE, spot, PARTY, 0, 0, RITUAL - 2, room.color);
            UraniumBosses.fx(from, UraniumBosses.PILLAR, spot, 0.7, 60, 0, RITUAL + 10, room.color);
            UraniumBosses.fx(from, UraniumBosses.IMPLODE, spot.add(0, 1.5, 0), PARTY, 0, 0, RITUAL - 6, room.color);
            UraniumBosses.sound(from, spot, "block.respawn_anchor.charge", 3, 0.5f);
        }

        void go(Stage s) { stage = s; t = 0; }

        List<ServerPlayer> inside(ServerLevel a) {
            List<ServerPlayer> r = new ArrayList<>();
            for (ServerPlayer p : a.players()) if (party.contains(p.getUUID()) && near(c, p)) r.add(p);
            return r;
        }

        void tick(ServerLevel a) {
            // la salle reste chargee tant que le combat dure, meme pendant l'ecran de mort
            if (t % 100 == 0) a.getChunkSource().addTicketWithRadius(TicketType.PORTAL, ChunkPos.containing(BlockPos.containing(c)), 5);
            t++;
            switch (stage) {
                case RITUAL -> ritual(a);
                case ENTER -> enter(a);
                case FIGHT -> fight(a);
                case OPEN -> open(a);
                default -> { }
            }
            if (stage != Stage.RITUAL && stage != Stage.DONE) fence(a);
            if (wave >= 0) repaint(a);
        }

        boolean invited(ServerPlayer p) {
            if (p.level() != from || !p.isAlive() || p.isSpectator()) return false;
            return p.getUUID().equals(owner) || p.position().distanceTo(spot) <= PARTY;
        }

        void ritual(ServerLevel a) {
            if (t % 11 == 0 && t <= 66) {
                UraniumBosses.sound(from, spot, "entity.warden.heartbeat", 4, 0.5f + t / 11f * 0.12f);
                UraniumBosses.fx(from, UraniumBosses.RING, spot, PARTY, 0.5, 0.6, 10, room.color);
                UraniumBosses.fx(from, UraniumBosses.SHAKE, spot, 0.012 * t, 0, 0, 8, 0);
                for (ServerPlayer p : from.players()) {
                    if (invited(p)) say(p, "You are leaving for the fight.", ChatFormatting.GREEN);
                    else if (p.isAlive() && !p.isSpectator() && p.position().distanceTo(spot) < PARTY * 2.5) say(p, "Step into the circle to join the fight.", ChatFormatting.YELLOW);
                }
            }
            // les 12 premiers ticks laissent les chunks se charger, puis la salle monte couche par couche
            int goal = LOW + (int) Math.ceil((HIGH - LOW + 1) * Mth.clamp((t - 12) / 52.0, 0, 1));
            while (layer < goal) build(a, layer++);
            if (t >= RITUAL) depart(a);
        }

        void build(ServerLevel a, int h) {
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            int cx = Mth.floor(c.x), cz = Mth.floor(c.z), max = R + WALL + 1;
            for (int x = -max; x <= max; x++) for (int z = -max; z <= max; z++) {
                BlockState s = block(room, x, h, z, (int) (seed & 0xFFFF), 0);
                if (a.getBlockState(p.set(cx + x, FLOOR + h, cz + z)) != s) a.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }

        /** La salle change avec le boss : une onde part du centre et remplace les blocs sur son passage (la forme ne bouge pas). */
        void turn(ServerLevel a, int to) {
            if (mood == to) return;
            mood = to;
            wave = 0;
            if (to == 0) return;
            int hue = room == Room.CLOCK ? UraniumOrlogar.NIGHT : room == Room.SALON ? UraniumVesper.ROSE : room == Room.MOULD ? UraniumBakel.ROSE : room.color;
            if (to > 1) {
                hue = UraniumFury.hue(UraniumBosses.fight(boss));
                UraniumBosses.fx(a, UraniumBosses.SPHERE, c.add(0, 20, 0), 2, 16, 0, 24, hue);
                UraniumBosses.fx(a, UraniumBosses.PILLAR, c, 6, 90, 0, 60, hue);
                for (int i = 0; i < 5; i++) { // les morceaux du plafond tombent loin du centre
                    Vec3 q = c.add(UraniumBosses.dir(i * 72 + 20).scale(15));
                    UraniumBosses.later(10 + i * 5, () -> { UraniumBosses.rocks(a, q, 3, 8, 18, new java.util.Random()); UraniumBosses.sound(a, q, "entity.generic.explode", 2, 0.6f); UraniumBosses.fx(a, UraniumBosses.SHAKE, q, 0.7, 0, 0, 8, 0); });
                }
            }
            UraniumBosses.fx(a, UraniumBosses.LIFT, c, R - 1, 1, 0, 90, hue);
            int n = room == Room.MOULD ? 8 : room == Room.VAULT || room == Room.SALON ? 6 : 4;
            double first = room == Room.MOULD ? 22.5 : room == Room.VAULT || room == Room.SALON ? 30 : 45, dist = room == Room.MOULD ? 20 : room == Room.VAULT || room == Room.SALON ? 18 : room == Room.TOKAMAK ? 16 : 17;
            for (int i = 0; i < n; i++) { // les piliers s'allument l'un apres l'autre
                double w = Math.toRadians(first + 360.0 * i / n);
                Vec3 p = c.add(Math.sin(w) * dist, 0, -Math.cos(w) * dist);
                int hue2 = hue;
                UraniumBosses.later(8 + i * 4, () -> {
                    UraniumBosses.fx(a, UraniumBosses.PILLAR, p, 2.4, 24, 0, 26, hue2);
                    UraniumBosses.fx(a, UraniumBosses.RING, p, 1.5, 7, 1.2, 14, hue2);
                    UraniumBosses.sound(a, p, "block.respawn_anchor.charge", 2, 0.6f);
                });
            }
        }

        void repaint(ServerLevel a) {
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            int cx = Mth.floor(c.x), cz = Mth.floor(c.z), max = R + WALL, in = wave * wave, out = (wave + 2) * (wave + 2), sd = (int) (seed & 0xFFFF);
            for (int x = -max; x <= max; x++) for (int z = -max; z <= max; z++) {
                int d = x * x + z * z;
                if (d < in || d >= out) continue;
                for (int h = -2; h <= HIGH; h++) {
                    BlockState old = a.getBlockState(p.set(cx + x, FLOOR + h, cz + z));
                    if (old.isAir() && h < UraniumStage.OPEN) continue;
                    BlockState s = block(room, x, h, z, sd, mood);
                    if (s != old && (!s.isAir() || h >= UraniumStage.OPEN)) a.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                }
            }
            wave += 2;
            if (wave > max) wave = -1;
        }

        void depart(ServerLevel a) {
            List<ServerPlayer> go = new ArrayList<>();
            boolean lead = false;
            for (ServerPlayer p : from.players()) if (invited(p)) { go.add(p); lead |= p.getUUID().equals(owner); }
            if (!lead) { cancel(); return; } // celui qui a appele est mort ou parti : l'objet reste au sol
            // un boss reste d'un ancien combat (serveur coupe en plein milieu) s'en va et rend son objet a son groupe
            for (Mob m : a.getEntitiesOfClass(Mob.class, new AABB(c, c).inflate(R + 6, HIGH + 6, R + 6), UraniumBosses::isBoss)) {
                UraniumBosses.Fight f = UraniumBosses.fight(m);
                f.l = a;
                f.giveUp();
            }
            UraniumBosses.fx(from, UraniumBosses.FLASH, spot, 1, 0, 0, 24, UraniumBosses.PALE);
            UraniumBosses.fx(from, UraniumBosses.SPHERE, spot.add(0, 1, 0), 0.5, PARTY, 0, 14, room.color);
            UraniumBosses.sound(from, spot, "entity.lightning_bolt.thunder", 3, 0.7f);
            int n = 0;
            for (ServerPlayer p : go) {
                party.add(p.getUUID());
                p.stopRiding();
                p.getPersistentData().put(HOME, tag(from, p.position()));
                double w = ((n % 5) - (Math.min(go.size(), 5) - 1) / 2.0) * 1.5;
                p.teleport(new TeleportTransition(a, c.add(ENTRY).add(w, 0, (n / 5) * 1.3), Vec3.ZERO, 180, 0, TeleportTransition.DO_NOTHING));
                p.fallDistance = 0;
                say(p, "", ChatFormatting.GREEN); // libere la place pour le nom de la salle
                UraniumCinematics.send(p, new UraniumCinematics.Scene(UraniumCinematics.ARRIVE, c.x, c.y, c.z, -1, 150, 0, room.color));
                n++;
            }
            go(Stage.ENTER);
        }

        /** Rien n'est parti : l'objet d'invocation retombe la ou il a servi. */
        void cancel() {
            if (!free) drop(from, spot, new ItemStack(UraniumBosses.item(room.item)));
            go(Stage.DONE);
        }

        void enter(ServerLevel a) {
            if (inside(a).stream().noneMatch(LivingEntity::isAlive)) { if (++lonely > 60) { cancel(); sweep(a); } return; }
            lonely = 0;
            if (t == 34) for (ServerPlayer p : inside(a)) UraniumBosses.toPlayer(p, UraniumBosses.TITLE, p.position(), room.title, 0, 0, 80, room.color);
            if (t == 70) {
                UraniumBosses.fx(a, UraniumBosses.CIRCLE, c, 6, 0, 0, CALL - 72, room.color);
                UraniumBosses.fx(a, UraniumBosses.PILLAR, c, 0.7, 24, 0, CALL - 62, room.color);
                UraniumBosses.fx(a, UraniumBosses.IMPLODE, c.add(0, 1.5, 0), 10, 0, 0, CALL - 74, room.color);
                UraniumBosses.sound(a, c, "block.respawn_anchor.charge", 3, 0.5f);
            }
            if (t > 70 && t < CALL && t % 11 == 0) {
                UraniumBosses.sound(a, c, "entity.warden.heartbeat", 4, 0.2f + t * 0.006f);
                UraniumBosses.fx(a, UraniumBosses.SHAKE, c, 0.005 * t, 0, 0, 8, 0);
            }
            if (t < CALL) return;
            Entity e = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, room.boss)).create(a, EntitySpawnReason.TRIGGERED);
            if (!(e instanceof Mob m)) { cancel(); return; }
            m.snapTo(c.x, c.y, c.z, 0, 0); // face a l'entree
            if (!free) m.addTag(UraniumBosses.SUMMONED);
            UraniumSquad.mark(m, squad);
            m.getPersistentData().put(HOME, tag(from, spot));
            m.setPersistenceRequired();
            a.addFreshEntity(m);
            boss = m;
            UraniumBosses.fx(a, UraniumBosses.FLASH, c, 0.6, 0, 0, 12, UraniumBosses.PALE);
            UraniumBosses.fx(a, UraniumBosses.SPHERE, c.add(0, 1.5, 0), 0.5, 6, 0, 12, room.color);
            UraniumBosses.sound(a, c, "entity.lightning_bolt.thunder", 4, 0.8f);
            UraniumBosses.sound(a, c, "entity.lightning_bolt.impact", 3, 0.6f);
            go(Stage.FIGHT);
        }

        void fight(ServerLevel a) {
            if (boss.isRemoved()) {
                Entity again = a.getEntity(boss.getUUID()); // zone dechargee puis rechargee
                if (again instanceof Mob m && !m.isRemoved()) { boss = m; return; }
                if (boss.getRemovalReason() == Entity.RemovalReason.UNLOADED_TO_CHUNK && t < 200) return;
                openAt = boss.getRemovalReason() == Entity.RemovalReason.KILLED ? 90 : 20; // le temps que le butin tombe
                go(Stage.OPEN);
                return;
            }
            if (t >= 100) t = 0; // au-dela de 100, t compte le temps passe sans boss charge
            if (boss.position().subtract(c).horizontalDistance() > R + 0.5 || boss.getY() < FLOOR - 2 || boss.getY() > FLOOR + HIGH) {
                boss.teleportTo(c.x, c.y, c.z);
                boss.setDeltaMovement(Vec3.ZERO);
            }
            UraniumBosses.Fight f = UraniumBosses.fight(boss);
            if (f.atk == f.deathId() && f.t > 60) turn(a, 0); // il meurt : la salle se calme
            else if (UraniumBosses.phase(boss) >= 2 && f.atk != f.deathId()) turn(a, UraniumBosses.phase(boss) >= 3 ? 2 : 1);
            boolean alone = inside(a).stream().noneMatch(LivingEntity::isAlive);
            lonely = alone && f.atk != f.deathId() ? lonely + 1 : 0;
            if (lonely < 60) return;
            f.l = a;
            f.giveUp(); // rend l'objet d'invocation, voir refund
            openAt = 0;
            go(Stage.OPEN);
        }

        void open(ServerLevel a) {
            List<ServerPlayer> in = inside(a);
            if (in.stream().noneMatch(LivingEntity::isAlive) && t > openAt) { sweep(a); go(Stage.DONE); return; }
            if (t == Math.max(1, openAt)) UraniumBossPortal.open(a, c.add(ENTRY), 180, room.color, room == Room.MOULD ? 0 : room.ordinal(), () -> stage == Stage.OPEN, UraniumArenas::home);
        }

        /** Personne ne sort de la salle avant la fin (perle, chute, coup du boss). */
        void fence(ServerLevel a) {
            for (ServerPlayer p : inside(a)) {
                if (p.isCreative() || p.isSpectator() || !p.isAlive()) continue;
                if (p.position().subtract(c).horizontalDistance() < R + 0.8 && p.getY() > FLOOR - 1.5 && p.getY() < FLOOR + HIGH) continue;
                Vec3 to = c.add(ENTRY);
                p.stopRiding();
                p.teleportTo(to.x, to.y, to.z);
                p.setDeltaMovement(Vec3.ZERO);
                p.hurtMarked = true;
                p.fallDistance = 0;
            }
        }

        /** Le dernier est parti : ce qui reste au sol le suit, le reste disparait. */
        void sweep(ServerLevel a) {
            int xp = 0;
            for (Entity e : a.getEntities((Entity) null, new AABB(c, c).inflate(R + 6, HIGH + 6, R + 6), x -> !(x instanceof Player))) {
                if (e instanceof ItemEntity i) drop(from, spot, i.getItem().copy());
                else if (e instanceof ExperienceOrb o) xp += o.getValue();
                e.discard();
            }
            if (xp > 0) { from.getChunkAt(BlockPos.containing(spot)); ExperienceOrb.award(from, spot, xp); }
        }
    }

    // ================================================================== boucle du serveur
    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post e) {
        MinecraftServer sv = e.getServer();
        ServerLevel a = sv.getLevel(KEY);
        if (a == null) return;
        for (Session s : List.copyOf(SESSIONS)) {
            s.tick(a);
            if (s.stage == Stage.DONE) SESSIONS.remove(s);
        }
        // reconnecte apres la fin du combat (ou apres un redemarrage) : retour a la maison
        if (sv.getTickCount() % 10 == 0) for (ServerPlayer p : List.copyOf(a.players())) {
            if (p.tickCount < 60 || !p.isAlive() || !p.getPersistentData().contains(HOME)) continue;
            if (SESSIONS.stream().noneMatch(s -> s.stage != Stage.RITUAL && s.party.contains(p.getUUID()))) home(p);
        }
    }

    /** Le serveur s'arrete avant l'arrivee du boss : l'objet d'invocation n'est pas perdu. */
    @SubscribeEvent
    public static void onStopping(ServerStoppingEvent e) {
        for (Session s : SESSIONS) if (s.stage == Stage.RITUAL || s.stage == Stage.ENTER) s.cancel();
        SESSIONS.clear();
    }

    @SubscribeEvent
    public static void onStopped(ServerStoppedEvent e) { SESSIONS.clear(); }

    // ================================================================== retour
    static CompoundTag tag(ServerLevel l, Vec3 p) {
        CompoundTag t = new CompoundTag();
        t.putString("dim", l.dimension().identifier().toString());
        t.putDouble("x", p.x);
        t.putDouble("y", p.y);
        t.putDouble("z", p.z);
        return t;
    }

    record Spot(ServerLevel level, Vec3 pos) {}

    /** Endroit garde sur un joueur ou un boss ; null s'il n'y en a pas (ou si la dimension n'existe plus). */
    static Spot spot(Entity e, MinecraftServer sv) {
        CompoundTag t = e.getPersistentData().getCompoundOrEmpty(HOME);
        if (!t.contains("dim")) return null;
        ServerLevel l = sv.getLevel(ResourceKey.create(Registries.DIMENSION, Identifier.parse(t.getStringOr("dim", "minecraft:overworld"))));
        return l == null ? null : new Spot(l, new Vec3(t.getDoubleOr("x", 0), t.getDoubleOr("y", 100), t.getDoubleOr("z", 0)));
    }

    static void home(ServerPlayer p) {
        Spot s = spot(p, p.level().getServer());
        p.getPersistentData().remove(HOME);
        p.stopRiding();
        p.teleport(s == null ? TeleportTransition.createDefault(p, TeleportTransition.DO_NOTHING) : new TeleportTransition(s.level, s.pos, Vec3.ZERO, p.getYRot(), 0, TeleportTransition.DO_NOTHING));
        p.fallDistance = 0;
        UraniumBosses.sound(p.level(), p.position(), "entity.player.teleport", 1, 0.7f);
    }

    static void drop(ServerLevel l, Vec3 p, ItemStack s) {
        if (s.isEmpty()) return;
        l.getChunkAt(BlockPos.containing(p));
        ItemEntity i = new ItemEntity(l, p.x, p.y + 0.3, p.z, s);
        i.setDeltaMovement(Vec3.ZERO);
        i.setUnlimitedLifetime();
        l.addFreshEntity(i);
    }

    /** Appele par Fight.giveUp : l'objet d'invocation retourne la ou il a servi (ou aux pieds du boss s'il n'est pas dans une salle). */
    static void refund(Mob b, ItemStack s) {
        ServerLevel l = (ServerLevel) b.level();
        Spot h = in(l) ? spot(b, l.getServer()) : null;
        if (h == null) l.addFreshEntity(new ItemEntity(l, b.getX(), b.getY() + 0.5, b.getZ(), s));
        else drop(h.level, h.pos, s);
    }

    // ================================================================== morts et protections
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onDrops(LivingDropsEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !in(p.level()) && !UraniumGenesis.in(p.level())) return;
        Spot h = spot(p, p.level().getServer());
        if (h == null) return;
        e.setCanceled(true);
        for (ItemEntity i : e.getDrops()) drop(h.level, h.pos, i.getItem());
        e.getDrops().clear();
        p.sendSystemMessage(Component.literal("Your things are waiting where you left from.").withStyle(ChatFormatting.YELLOW));
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onExperience(LivingExperienceDropEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !in(p.level()) && !UraniumGenesis.in(p.level())) return;
        Spot h = spot(p, p.level().getServer());
        if (h == null) return;
        e.setCanceled(true);
        h.level.getChunkAt(BlockPos.containing(h.pos));
        ExperienceOrb.award(h.level, h.pos, e.getDroppedExperience());
    }

    static boolean locked(Level l, Entity who) { return in(l) && !(who instanceof Player p && p.isCreative()); }

    @SubscribeEvent
    public static void onBreak(net.neoforged.neoforge.event.level.block.BreakBlockEvent e) { if (e.getLevel() instanceof Level l && locked(l, e.getPlayer())) e.setCanceled(true); }

    @SubscribeEvent
    public static void onPlace(BlockEvent.EntityPlaceEvent e) { if (e.getLevel() instanceof Level l && locked(l, e.getEntity())) e.setCanceled(true); }

    /** Aucune creature n'apparait d'elle-meme pendant un combat de boss (des poissons-chats tombaient dans les salles). */
    @SubscribeEvent
    public static void onSpawn(net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent e) {
        if (e.getSpawnType() == EntitySpawnReason.NATURAL && (in(e.getLevel().getLevel()) || UraniumGroundZero.in(e.getLevel().getLevel()) || UraniumGenesis.in(e.getLevel().getLevel()))) e.setSpawnCancelled(true);
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate e) { if (in(e.getLevel())) e.getAffectedBlocks().clear(); }

    // ================================================================== architecture (x, z : depuis le centre ; h : hauteur, 0 = pieds)
    static BlockState air() { return Blocks.AIR.defaultBlockState(); }
    static BlockState st(Block b) { return b.defaultBlockState(); }
    static double hash(int a, int b, int c) { return UraniumGroundZero.hash(a, b, c); }

    /** Distance (en blocs) le long du cercle entre l'angle deg et le plus proche multiple de step. */
    static double rib(double deg, double step, double r) {
        double m = ((deg % step) + step) % step;
        return Math.min(m, step - m) * Math.PI / 180 * r;
    }

    /** mood : 0 = salle calme, 1 = phase 2 du boss (memes volumes, autres blocs). */
    static BlockState block(Room k, int x, int h, int z, int seed, int mood) {
        double r = Math.sqrt(x * x + z * z), deg = (Math.toDegrees(Math.atan2(x, -z)) + 360) % 360; // 0 = nord, sens des aiguilles
        if (r >= R + WALL) return air();
        BlockState s = switch (k) {
            case VAULT -> vault(x, h, z, r, deg, seed, mood > 0);
            case TOKAMAK -> tokamak(x, h, z, r, deg, seed, mood > 0);
            case CLOCK -> clock(x, h, z, r, deg, seed, mood > 0);
            case SALON -> salon(x, h, z, r, deg, seed, mood > 0);
            case MOULD -> mould(x, h, z, r, deg, seed, mood > 0);
        };
        if (mood > 1) s = UraniumStage.last(k, x, h, z, r, deg, seed, s);
        if (s == null) s = UraniumStage.trim(k, x, h, z, r, deg, seed, mood);
        if (mood > 1 && h >= UraniumStage.OPEN && r < 14) s = s != null && s.is(Blocks.IRON_CHAIN) && k != Room.CLOCK ? null : s;
        return s == null ? air() : s;
    }

    /** Piliers : indice du pilier (carre de 3) qui contient (x, z), ou -1. */
    static int pillar(int x, int z, int n, double dist, double first) {
        for (int i = 0; i < n; i++) {
            double a = Math.toRadians(first + 360.0 * i / n);
            if (Math.abs(x - Math.round(Math.sin(a) * dist)) <= 1 && Math.abs(z + Math.round(Math.cos(a) * dist)) <= 1) return i;
        }
        return -1;
    }

    static boolean corner(int x, int z, int n, double dist, double first, int i) {
        double a = Math.toRadians(first + 360.0 * i / n);
        return Math.abs(x - Math.round(Math.sin(a) * dist)) == 1 && Math.abs(z + Math.round(Math.cos(a) * dist)) == 1;
    }

    // ------------------------------------------------------------------ Vaelkor : l'enceinte de confinement fondue
    static BlockState vault(int x, int h, int z, double r, double deg, int seed, boolean hell) {
        double q = hash(x * 3 + h, z * 5 - h, seed);
        BlockState brick = st(q < 0.14 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : q < 0.2 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS);
        BlockState tile = st(q < 0.2 ? Blocks.CRACKED_DEEPSLATE_TILES : q < 0.34 ? Blocks.POLISHED_DEEPSLATE : Blocks.DEEPSLATE_TILES);
        double crack = Math.abs(UraniumGroundZero.fbm((x + seed % 97) / 13.0, z / 13.0, seed) - 0.5);
        boolean hot = crack < (hell ? 0.034 : 0.013) && r > 6.5 && r < 25;
        if (h == LOW) return st(Blocks.DEEPSLATE_BRICKS);
        if (h == -2) return hot || r < 4.5 ? st(Blocks.SHROOMLIGHT) : st(Blocks.DEEPSLATE_BRICKS);
        // coupole
        double top = 13 + 10 * Math.sqrt(Math.max(0, 1 - r * r / ((R + 0.6) * (R + 0.6))));
        if (h == -1) {
            double s = (deg + 30) % 120, edge = Math.min(s, Math.min(Math.abs(s - 60), 120 - s)) * Math.PI / 180 * r;
            if (r < 1.8) return UraniumGroundZero.lead();
            if (r < 3.1) return st(Blocks.ORANGE_STAINED_GLASS);
            if (hot) return st(Blocks.ORANGE_STAINED_GLASS);
            if (crack < (hell ? 0.06 : 0.03) && r > 6.5 && r < 25) return st(Blocks.BLACKSTONE);
            if (s < 60 && r > 4.6 && r < 13) return edge < 0.7 ? st(Blocks.GILDED_BLACKSTONE) : UraniumGroundZero.lead();
            if (r >= 13.4 && r < 14.5) return st(((int) (deg / 7.5)) % 2 == 0 ? Blocks.YELLOW_CONCRETE : Blocks.BLACK_CONCRETE);
            if (r > 14.5 && rib(deg, 30, r) < 0.6) return st(Blocks.POLISHED_BASALT);
            if (r > 24.4 && r < 25.6) return st(Blocks.CHISELED_POLISHED_BLACKSTONE);
            return tile;
        }
        if (r < R) {
            if (h > top + 2) return st(Blocks.DEEPSLATE_BRICKS);
            if (h >= top) { // peau de la coupole : nervures, coulures de corium, oculus
                if (r < 4.4) return st(Blocks.SHROOMLIGHT);
                if (rib(deg, 30, r) < 0.8 || Math.abs(r - 5.2) < 0.8 || Math.abs(r - 15) < 0.7) return brick;
                double m = UraniumGroundZero.fbm((x - seed % 53) / 9.0, z / 9.0, seed + 5);
                return st(m > (hell ? 0.54 : 0.63) ? Blocks.SHROOMLIGHT : m > (hell ? 0.49 : 0.58) ? Blocks.MAGMA_BLOCK : q < 0.25 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS);
            }
            // barres de controle : six piliers, deux sont casses mais restent assez hauts pour s'abriter
            int p = pillar(x, z, 6, 18, 30);
            if (p >= 0) {
                int max = p == seed % 6 ? 9 : p == (seed / 7 + 3) % 6 ? 12 : 99;
                if (h > max + (hash(x, z, seed + 9) < 0.5 ? 1 : 0)) return null;
                boolean c = corner(x, z, 6, 18, 30, p);
                if (h == 0 || h == 8 || h == 16) return st(Blocks.CHISELED_POLISHED_BLACKSTONE);
                return c ? st(Blocks.POLISHED_BASALT) : st(h % 4 == 2 || hell && h % 4 != 0 ? Blocks.SHROOMLIGHT : Blocks.IRON_BLOCK);
            }
            // chaines de l'oculus et barres suspendues
            if (h > 13 && r < 12 && Math.floorMod(x, 5) == 0 && Math.floorMod(z, 5) == 0 && r > 5.5) return st(h > 16 ? Blocks.IRON_CHAIN : h == 14 ? Blocks.MAGMA_BLOCK : Blocks.POLISHED_BASALT);
            if (r > 25.6 && rib(deg, 15, r) < 1.2 && rib(deg, 30, r) > 2) return h < 11 || h > 12 ? brick : st(Blocks.SHROOMLIGHT); // contreforts
            return null;
        }
        // mur
        if (h > 16) return st(Blocks.DEEPSLATE_BRICKS);
        if (rib(deg, 30, r) < 2.2) { // portes blindees
            if (h > 7) return brick;
            if (r < R + 1) return h == 7 || rib(deg, 30, r) > 1.6 ? st(Blocks.POLISHED_BLACKSTONE) : null;
            return h == 3 || h == 4 ? st((x + z + h & 1) == 0 ? Blocks.YELLOW_CONCRETE : Blocks.BLACK_CONCRETE) : st(Blocks.IRON_BLOCK);
        }
        double flow = UraniumGroundZero.noise(deg / 5.0, 3, seed + 21), from = hell ? 0.5 : 0.62, end = 14 - Math.max(0, flow - from) * 42;
        if (flow > from && h > end) return st(h > end + 4 || q < 0.4 ? Blocks.SHROOMLIGHT : Blocks.MAGMA_BLOCK); // corium qui a coule du plafond
        if (h == 10) return st(Blocks.GILDED_BLACKSTONE);
        return h < 3 ? brick : tile;
    }

    // ------------------------------------------------------------------ Donar : le tore de fusion (ses aimants attrapent le marteau lance)
    static BlockState tokamak(int x, int h, int z, double r, double deg, int seed, boolean over) {
        double q = hash(x * 7 + h, z * 3 + h, seed);
        boolean th = x < 0 && !over; // moitie thorium (verte), moitie uranium (bleue) ; en surcharge, tout est bleu
        Block glass = th ? Blocks.LIME_STAINED_GLASS : Blocks.LIGHT_BLUE_STAINED_GLASS, glow = th ? Blocks.VERDANT_FROGLIGHT : Blocks.SEA_LANTERN;
        double wide = over ? 1.25 : 0.6;
        boolean lane = Math.abs(r - 8.5) < wide || Math.abs(r - 21.5) < wide || r > 8.5 && r < 21.5 && rib(deg + 15, 30, r) < wide - 0.05;
        if (h == LOW) return st(Blocks.GRAY_CONCRETE);
        if (h == -2) return st(lane || r < 3 ? glow : Blocks.GRAY_CONCRETE);
        if (h == -1) {
            if (r < 1.5) return st(Blocks.WAXED_COPPER_BLOCK);
            if (lane || r < 3) return st(glass);
            if (Math.abs(r - 4) < 0.8) return st(Blocks.WAXED_CUT_COPPER);
            if (Math.abs(r - 8.5) < 1.6 || Math.abs(r - 21.5) < 1.6) return st(Blocks.POLISHED_DEEPSLATE);
            if (r > 25) return st(Blocks.WAXED_CUT_COPPER);
            if (r > 8.5 && r < 21.5) return st(q < 0.06 ? Blocks.IRON_BLOCK : (((int) Math.floor(deg / 30 + 0.5)) & 1) == 0 ? Blocks.LIGHT_GRAY_CONCRETE : Blocks.SMOOTH_STONE);
            return st(q < 0.12 ? Blocks.POLISHED_ANDESITE : Blocks.GRAY_CONCRETE);
        }
        // section en D : le mur se referme vers le haut
        double inner = R - Math.max(0, h - 9) * Math.max(0, h - 9) * 0.075;
        boolean coil = rib(deg, 30, r) < 1.3;
        if (h > 17) return h <= 20 && r < R + 1 ? st(Blocks.GRAY_CONCRETE) : null;
        if (h == 17) {
            if (r < 4.5) return st(Blocks.WAXED_COPPER_BLOCK);
            if (Math.abs(r - 11) < (over ? 1.8 : 0.7)) return st(glow);
            return st(coil ? Blocks.WAXED_CUT_COPPER : Math.abs(r - 11) < 2 ? Blocks.IRON_BLOCK : Blocks.LIGHT_GRAY_CONCRETE);
        }
        if (r >= inner - (coil ? 1.2 : 0)) {
            if (coil) return st(rib(deg, 30, r) < 0.55 && r < inner && h % 4 == 1 ? glow : h % 2 == 0 ? Blocks.WAXED_CUT_COPPER : Blocks.WAXED_COPPER_BLOCK);
            if (r >= inner + 1.1) return st(h >= 5 && h <= 7 ? glow : Blocks.GRAY_CONCRETE);
            if (h >= 5 && h <= 7) return st(glass); // couronne de plasma derriere la vitre
            if (h == 4 || h == 8) return st(Blocks.IRON_BLOCK);
            if (h == 0) return st(Blocks.POLISHED_DEEPSLATE);
            return st(q < 0.08 ? Blocks.POLISHED_ANDESITE : Blocks.LIGHT_GRAY_CONCRETE);
        }
        // solenoide central, suspendu au-dessus du combat
        if (r < 2.6 && h >= 11) return st(h == 11 ? glow : r < 1.5 ? glow : h % 2 == 0 ? Blocks.WAXED_COPPER_BLOCK : Blocks.WAXED_CUT_COPPER);
        // quatre aimants : le marteau de Donar y reste colle
        int p = pillar(x, z, 4, 16, 45);
        if (p >= 0) {
            if (h == 0 || h == 16) return st(Blocks.IRON_BLOCK);
            if (corner(x, z, 4, 16, 45, p)) return st(h % 3 == 0 ? Blocks.WAXED_CUT_COPPER : Blocks.POLISHED_DEEPSLATE);
            return st(h % 3 == 0 ? Blocks.WAXED_CUT_COPPER : glow);
        }
        return null;
    }

    // ------------------------------------------------------------------ Orlogar : l'horloge arretee
    /** Roue dentee : rayon, epaisseur de la jante, nombre de dents. */
    static boolean gear(double u, double v, double rad, int teeth) {
        double d = Math.sqrt(u * u + v * v), a = Math.atan2(v, u);
        if (d < 1.3) return true;
        if (d > rad - 1.4 && d <= rad) return true;
        if (d > rad && d <= rad + 1.2) return Math.floorMod((int) Math.floor(a / (Math.PI * 2) * teeth * 2), 2) == 0;
        return d < rad && (Math.abs(u) < 0.6 || Math.abs(v) < 0.6);
    }

    /** Aiguille droite depuis le centre : angle en degres (0 = midi), longueur, demi-largeur. */
    static boolean hand(double u, double v, double ang, double len, double w) {
        double a = Math.toRadians(ang), f = u * Math.sin(a) + v * Math.cos(a), s = u * Math.cos(a) - v * Math.sin(a);
        return f > -2 && f < len && Math.abs(s) < w * (f > len - 2.5 ? 0.6 : 1);
    }

    static BlockState clock(int x, int h, int z, double r, double deg, int seed, boolean night) {
        double q = hash(x * 5 + h, z * 7 - h, seed);
        int stop = seed % 12; // l'heure ou elle s'est arretee change a chaque salle
        double hour = night ? 0 : stop * 30 + 28, minute = night ? 0 : 336; // a minuit, tout pointe vers le haut
        Block lum = night ? Blocks.PEARLESCENT_FROGLIGHT : Blocks.VERDANT_FROGLIGHT;
        boolean mark = rib(deg, 30, r) < (Math.round(deg / 30) % 3 == 0 ? 1.25 : 0.7) && r > 17.5 && r < 21.5, tick = rib(deg, 6, r) < 0.5 && r > 22 && r < 23.6;
        boolean hands = hand(x, -z, minute, 16.5, 0.75) || hand(x, -z, hour, 10.5, 1.2);
        if (h == LOW) return st(Blocks.DARK_OAK_PLANKS);
        if (h == -2) return st(mark || tick ? lum : Blocks.DARK_OAK_PLANKS);
        if (h == -1) {
            if (r < 2.4) return st(Blocks.GOLD_BLOCK);
            if (hands) return st(Blocks.GOLD_BLOCK);
            if (mark || tick) return st(lum);
            if (Math.abs(r - 24.2) < 0.7 || Math.abs(r - 16.6) < 0.6) return st(Blocks.WAXED_CUT_COPPER);
            if (r > 24.8) return st(Blocks.DARK_OAK_PLANKS);
            if (r > 17) return st(q < 0.2 ? Blocks.DEEPSLATE_TILES : Blocks.POLISHED_DEEPSLATE);
            if (gear(x, z, 11.5, 18)) return st(Blocks.WAXED_EXPOSED_CUT_COPPER);
            return st(q < 0.06 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
        }
        if (h > 21) return h <= 23 && r < R + 1 ? st(Blocks.DARK_OAK_PLANKS) : null;
        if (h == 21) return st(rib(deg, 30, r) < 1 || Math.abs(r - 14) < 0.7 ? Blocks.DARK_OAK_LOG : Blocks.SPRUCE_PLANKS);
        if (r < R) {
            // roues du plafond
            if (h == 18 && gear(x - 8, z + 9, 8, 14)) return st(Blocks.WAXED_CUT_COPPER);
            if (h == 19 && gear(x + 9, z + 5, 6.5, 12)) return st(Blocks.GOLD_BLOCK);
            if (h == 17 && gear(x + 3, z - 11, 7, 12)) return st(Blocks.WAXED_EXPOSED_CUT_COPPER);
            if (h > 17 && (x == 8 && z == -9 || x == -9 && z == -5 && h > 19 || x == -3 && z == 11)) return st(Blocks.IRON_CHAIN);
            // balancier arrete
            if (x == 0 && z == 0 && h > 17) return st(Blocks.IRON_CHAIN);
            if (Math.abs(z) < 1 && x * x + (h - 16) * (h - 16) < 5) return st(x * x + (h - 16) * (h - 16) < 2 ? lum : Blocks.GOLD_BLOCK);
            // quatre montants, un par quart d'heure
            int p = pillar(x, z, 4, 17, 45);
            if (p >= 0) {
                if (h == 0 || h == 10 || h == 20) return st(Blocks.WAXED_CUT_COPPER);
                if (corner(x, z, 4, 17, 45, p)) return st(Blocks.DARK_OAK_LOG);
                return st(h % 5 == 3 ? lum : Blocks.WAXED_COPPER_GRATE);
            }
            if (r > 25.6 && rib(deg, 30, r) < 1.3 && Math.abs(deg - 180) < 160) return st(h % 7 == 6 ? Blocks.WAXED_CUT_COPPER : Blocks.DARK_OAK_LOG);
            return null;
        }
        // grand cadran au nord : les memes heures que le sol
        double u = Mth.wrapDegrees(deg) * Math.PI / 180 * (R + 0.5), v = h - 10.5, d = Math.sqrt(u * u + v * v);
        if (r < R + 1) {
            if (d < 9.6) {
                if (d > 8.5) return st(Blocks.GOLD_BLOCK);
                if (hand(u, v, minute, 7, 0.65) || hand(u, v, hour, 4.8, 0.9) || d < 1.1) return st(night ? lum : Blocks.POLISHED_BLACKSTONE);
                double a = (Math.toDegrees(Math.atan2(u, v)) + 360) % 360;
                return st(d > 6.4 && rib(a, 30, d) < 0.6 ? lum : d > 6 && d < 6.6 ? (night ? Blocks.AMETHYST_BLOCK : Blocks.CHISELED_QUARTZ_BLOCK) : night ? Blocks.POLISHED_BLACKSTONE : Blocks.SMOOTH_QUARTZ);
            }
            // roues murales entre les montants
            for (int i = 2; i <= 10; i += 2) {
                double gu = Mth.wrapDegrees(deg - i * 30 - 15 * (i > 6 ? -1 : 1)) * Math.PI / 180 * (R + 0.5);
                if (gear(gu, h - (i % 4 == 0 ? 14 : 7.5), 4.6, 10)) return st(i % 4 == 0 ? Blocks.GOLD_BLOCK : Blocks.WAXED_CUT_COPPER);
            }
            if (h % 7 == 6) return st(Blocks.DARK_OAK_PLANKS);
            if (h < 6 && h > 0) return st(q < 0.75 ? Blocks.BOOKSHELF : Blocks.DARK_OAK_PLANKS);
            return st(q < 0.12 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS);
        }
        return st(Blocks.DEEPSLATE_BRICKS);
    }

    // ------------------------------------------------------------------ Bakel : la salle de coulee, l'interieur d'un moule geant
    /** Empreinte de bonhomme dans le mur : u le long du mur, v depuis le sol. 0 = dehors, 1 = bord, 2 = creux. */
    static int dummy(double u, double v) {
        double a = Math.abs(u);
        boolean in = v >= 8.2 && Math.hypot(a, v - 9.6) < 1.5 || v >= 4 && v < 8.2 && a < 1.6 || v >= 6.8 && v < 8.2 && a < 3.4 || v >= 0.5 && v < 4 && a > 0.35 && a < 1.6;
        if (in) return 2;
        return v >= 0 && v < 12 && a < 4.2 ? 1 : 0;
    }

    static BlockState mould(int x, int h, int z, double r, double deg, int seed, boolean hot) {
        double q = hash(x * 5 + h, z * 3 - h, seed), vx = Math.abs(x) - 9.2, vz = Math.abs(z) - 9.2, vent = Math.sqrt(vx * vx + vz * vz); // quatre bouches de froid, en diagonale a 13 blocs
        Block resin = hot ? Blocks.RED_STAINED_GLASS : Blocks.ORANGE_STAINED_GLASS, lum = Blocks.SHROOMLIGHT, plate = q < 0.10 ? Blocks.POLISHED_ANDESITE : q < 0.55 ? Blocks.POLISHED_DEEPSLATE : Blocks.GRAY_CONCRETE;
        boolean runner = r < 24 && (Math.abs(Math.abs(x) - Math.abs(z)) < 1.01 && vent > 3.2 && r > 4 || Math.abs(r - 18.5) < 0.8 && vent > 3.2 || rib(deg, 90, r) < (hot ? 1.1 : 0.6) && r > 4 && r < 18.5); // canaux d'alimentation
        if (h == LOW) return st(Blocks.GRAY_CONCRETE);
        if (h == -2) return st(vent < 2.6 ? Blocks.SEA_LANTERN : runner || r < 3.2 ? lum : Blocks.GRAY_CONCRETE);
        if (h == -1) {
            if (vent < 2.6) return st(vent < 1.2 ? Blocks.LIGHT_BLUE_STAINED_GLASS : Blocks.WAXED_OXIDIZED_COPPER_GRATE);
            if (vent < 3.7) return st(Blocks.WAXED_OXIDIZED_CUT_COPPER);
            if (r < 1.4) return st(Blocks.IRON_BLOCK);
            if (r < 3.2) return st(resin);
            if (r < 4.2) return st(Blocks.WAXED_CUT_COPPER);
            if (runner) return st(resin);
            if (r > 25) return st(((int) (deg / 6)) % 2 == 0 ? Blocks.YELLOW_CONCRETE : Blocks.BLACK_CONCRETE);
            if (Math.floorMod(x, 7) == 0 || Math.floorMod(z, 7) == 0) return st(Blocks.POLISHED_BLACKSTONE);
            return st(plate);
        }
        if (r < R) {
            // plateau de la presse au plafond, et son verin
            if (h > 21) return st(Blocks.GRAY_CONCRETE);
            if (h >= 17) {
                if (r < 5) return st(r < 1.6 ? lum : h % 2 == 0 ? Blocks.WAXED_CUT_COPPER : Blocks.WAXED_COPPER_BLOCK);
                if (h == 17) return runner && r > 6 ? st(lum) : st(Math.abs(r - 12) < 0.7 || Math.abs(r - 24) < 0.7 ? Blocks.WAXED_CUT_COPPER : (Math.floorDiv(x, 4) + Math.floorDiv(z, 4) & 1) == 0 ? Blocks.IRON_BLOCK : Blocks.POLISHED_DEEPSLATE);
                return st(Blocks.GRAY_CONCRETE);
            }
            if (r < 4.6 && h >= 13) return r < 2.2 || h == 13 || h == 16 ? st(h == 13 ? r < 1.4 ? lum : Blocks.IRON_BLOCK : r < 2.2 ? Blocks.QUARTZ_PILLAR : Blocks.IRON_BLOCK) : null; // le verin qui dirige le plateau
            int p = pillar(x, z, 8, 20, 22.5); // tirants
            if (p >= 0) {
                boolean c = corner(x, z, 8, 20, 22.5, p);
                if (h < 2 || h > 14) return st(h == 1 || h == 15 ? Blocks.WAXED_CUT_COPPER : Blocks.POLISHED_DEEPSLATE);
                if (c) return null;
                return st(h % 5 == 3 ? hot ? Blocks.MAGMA_BLOCK : Blocks.WAXED_COPPER_BLOCK : Blocks.QUARTZ_PILLAR);
            }
            // conduites le long du mur : une chaude, une froide
            if (r > 25.6 && (h == 13 || h == 14) ) return st(h == 13 ? Blocks.CYAN_TERRACOTTA : hot ? Blocks.MAGMA_BLOCK : Blocks.RED_TERRACOTTA);
            return null;
        }
        // mur : huit empreintes de bonshommes, pleines de resine
        if (h > 17) return st(Blocks.GRAY_CONCRETE);
        double m = ((deg % 45) + 45) % 45 - 22.5, u = m * Math.PI / 180 * (R + 0.5);
        int d = dummy(u, h);
        if (d == 2) return r < R + 1 ? st(resin) : st(q < 0.75 ? lum : Blocks.HONEY_BLOCK);
        if (r < R + 1) {
            if (d == 1) return st(h == 11 || Math.abs(u) > 3.6 ? Blocks.WAXED_CUT_COPPER : Blocks.IRON_BLOCK);
            if (h == 12 || h == 16) return st(Blocks.WAXED_CUT_COPPER);
            if (h == 0) return st(Blocks.POLISHED_BLACKSTONE);
            return st(h > 12 ? Blocks.POLISHED_DEEPSLATE : (h & 3) == 2 ? Blocks.POLISHED_BLACKSTONE : plate);
        }
        return st(Blocks.GRAY_CONCRETE);
    }

    // ------------------------------------------------------------------ Vesper : le dernier salon
    /** Rose dessinee au sol et dans la rosace : 0 = dehors, 1 = coeur, 2 = petale, 3 = bord d'un petale. */
    static int rose(double u, double v, double rad) {
        double d = Math.sqrt(u * u + v * v) / rad;
        if (d > 1) return 0;
        if (d < 0.16) return 1;
        double a = Math.atan2(v, u);
        for (int k = 0; k < 3; k++) { // trois couronnes de petales, decalees
            double out = 0.44 + k * 0.28, in = out - 0.30, w = out - 0.13 * Math.abs(Math.sin(a * (2.5 + k * 0.5) + k * 0.9));
            if (d <= w && d > in - 0.02) return d > w - 0.075 ? 3 : 2;
        }
        return 0;
    }

    static BlockState salon(int x, int h, int z, double r, double deg, int seed, boolean lethal) {
        double q = hash(x * 11 + h, z * 5 - h, seed);
        Block lum = Blocks.PEARLESCENT_FROGLIGHT, pane = lethal ? Blocks.PINK_STAINED_GLASS : Blocks.PURPLE_STAINED_GLASS, pane2 = lethal ? Blocks.RED_STAINED_GLASS : Blocks.MAGENTA_STAINED_GLASS;
        Block drape = lethal ? Blocks.RED_WOOL : Blocks.PURPLE_WOOL, drape2 = lethal ? Blocks.CRIMSON_HYPHAE : Blocks.BLACK_WOOL;
        int petal = rose(x, z, 10.6);
        boolean ring = r > 14.4 && r < 15.6;
        if (h == LOW) return st(Blocks.POLISHED_BLACKSTONE);
        if (h == -2) return st(petal > 0 && petal < 3 || ring ? lum : Blocks.POLISHED_BLACKSTONE);
        if (h == -1) {
            if (petal == 1) return st(Blocks.GOLD_BLOCK);
            if (petal == 2) return st((((int) (r * 2.3)) & 1) == 0 ? pane : pane2);
            if (petal == 3) return st(Blocks.POLISHED_BLACKSTONE);
            if (r < 11.6) return st(r > 10.7 ? Blocks.GOLD_BLOCK : Blocks.POLISHED_BLACKSTONE);
            if (ring) return st(rib(deg, 9, r) < 0.6 ? Blocks.GOLD_BLOCK : pane);
            if (r > 24.6) return st(r < 25.6 ? Blocks.GOLD_BLOCK : Blocks.DARK_OAK_PLANKS);
            boolean chk = (Math.floorDiv(x, 2) + Math.floorDiv(z, 2) & 1) == 0; // parquet en damier
            return st(chk ? (q < 0.12 ? Blocks.DEEPSLATE_TILES : Blocks.POLISHED_DEEPSLATE) : q < 0.1 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE);
        }
        double top = 14 + 8 * Math.sqrt(Math.max(0, 1 - r * r / ((R + 0.6) * (R + 0.6)))); // coupole
        if (r < R) {
            if (h > top + 2) return st(Blocks.POLISHED_BLACKSTONE);
            if (h >= top) { // ciel peint : nervures dorees et etoiles
                if (r < 3.2) return st(Blocks.GOLD_BLOCK);
                if (rib(deg, 45, r) < 0.75) return st(Blocks.GOLD_BLOCK);
                if (Math.abs(r - 12) < 0.7 || Math.abs(r - 21) < 0.7) return st(Blocks.GOLD_BLOCK);
                return st(q < 0.045 ? lum : q < 0.4 ? Blocks.BLUE_TERRACOTTA : lethal ? Blocks.CRIMSON_HYPHAE : Blocks.PURPLE_TERRACOTTA);
            }
            // lustre : trois couronnes suspendues
            if (r < 0.8 && h > 11) return st(h > 17 ? Blocks.IRON_CHAIN : Blocks.GOLD_BLOCK);
            if (h == 12 && r > 5.2 && r < 6.3 || h == 14 && r > 3.2 && r < 4.3 || h == 16 && r > 1.3 && r < 2.3) return st(Blocks.GOLD_BLOCK);
            if (h == 13 && r > 5.2 && r < 6.3 && rib(deg, 30, r) < 0.55 || h == 15 && r > 3.2 && r < 4.3 && rib(deg, 45, r) < 0.55) return st(lum);
            if (h == 12 && r < 5.3 && rib(deg, 90, r) < 0.5 || h == 14 && r < 3.3 && rib(deg + 45, 90, r) < 0.5) return st(Blocks.GOLD_BLOCK);
            // six colonnes
            int p = pillar(x, z, 6, 18, 30);
            if (p >= 0) {
                boolean c = corner(x, z, 6, 18, 30, p);
                if (h == 0 || h == 10 || h == 11) return st(h == 10 ? Blocks.GOLD_BLOCK : Blocks.CHISELED_QUARTZ_BLOCK);
                if (c) return h == 1 || h == 9 ? st(Blocks.SMOOTH_QUARTZ) : null; // fut plus mince que la base
                return st(h == 5 ? Blocks.GOLD_BLOCK : Blocks.QUARTZ_PILLAR);
            }
            // balcon tout autour, porte par la corniche
            if (h == 9 && r > 23.4) return st(r < 24.4 ? Blocks.GOLD_BLOCK : Blocks.DARK_OAK_PLANKS);
            if (h == 10 && r > 23.4 && r < 24.4) return st(rib(deg, 7.5, r) < 0.5 ? Blocks.GOLD_BLOCK : Blocks.IRON_BARS);
            // rideaux qui descendent devant le mur, ouverts devant les fenetres
            double w = rib(deg + 22.5, 45, r);
            if (r > 25.7 && h > 0 && h < 9 && w < 3.4 - 1.6 * Math.sin(Math.PI * h / 9.0) + (h > 6 ? 1.2 : 0)) return st((((int) Math.floor(deg * 0.9)) & 1) == 0 ? drape : drape2);
            return null;
        }
        // mur
        if (h > 16) return st(Blocks.POLISHED_BLACKSTONE);
        double u = Mth.wrapDegrees(deg) * Math.PI / 180 * (R + 0.5), v = h - 8.5;
        if (r < R + 1.6 && Math.sqrt(u * u + v * v) < 7.6) { // grande rosace au nord, face a l'entree
            double d = Math.sqrt(u * u + v * v);
            if (d > 6.7) return st(Blocks.GOLD_BLOCK);
            int k = rose(u, v, 6.7);
            return st(k == 1 ? lum : k == 2 ? (d < 3.4 ? pane2 : pane) : Blocks.POLISHED_BLACKSTONE);
        }
        if (Math.sqrt(u * u + v * v) < 7.6) return st(lum); // elle est eclairee par derriere
        double m = rib(deg, 45, r), arch = 2.6 * Math.sqrt(Math.max(0, 1 - Math.pow(Math.max(0, h - 5) / 3.4, 2)));
        if (m < arch && h > 0 && h < 9) { // fenetres en ogive
            if (r < R + 1) return st(m < 0.4 || h == 4 ? Blocks.POLISHED_BLACKSTONE : (h & 1) == 0 ? pane : pane2);
            return st(lum);
        }
        if (r < R + 1) {
            if (h == 9 || h == 14) return st(Blocks.GOLD_BLOCK);
            if (h == 0) return st(Blocks.CHISELED_POLISHED_BLACKSTONE);
            if (h > 9) return st(rib(deg, 15, r) < 0.6 ? Blocks.QUARTZ_PILLAR : h == 12 && rib(deg + 7.5, 15, r) < 0.6 ? lum : Blocks.BLUE_TERRACOTTA);
            return st(q < 0.1 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICKS);
        }
        return st(Blocks.POLISHED_BLACKSTONE);
    }
}
