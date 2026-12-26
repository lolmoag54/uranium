package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.mcreator.uranium.UraniumWasteland.Brain;
import net.mcreator.uranium.UraniumWasteland.Pool;
import net.mcreator.uranium.UraniumWasteland.Shot;
import net.mcreator.uranium.entity.CrucibleEntity;
import net.mcreator.uranium.entity.DosimetristEntity;
import net.mcreator.uranium.entity.GlassWidowEntity;
import net.mcreator.uranium.entity.SporeMotherEntity;
import net.mcreator.uranium.entity.SporePufferEntity;
import net.mcreator.uranium.entity.TurbineWardenEntity;
import net.mcreator.uranium.init.UraniumModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import static net.mcreator.uranium.UraniumWasteland.*;
import static net.mcreator.uranium.UraniumWastelandMore.circle;
import static net.mcreator.uranium.UraniumWastelandMore.ring;
import static net.mcreator.uranium.UraniumWastelandMore.say;
import static net.mcreator.uranium.UraniumWastelandMore.slow;

/**
 * Les cinq mini-boss du Wasteland (2026-12-26, demande de Paul : « 4 ou 5 mini boss tous differents et optionnels »).
 * Code personnalise verrouille. Meme fonctionnement que UraniumWasteland (a lire d'abord) : l'element MCreator porte le modele, les PV,
 * la vitesse et les biomes ; ici, « run » joue l'attaque « a » au tick « t » et « idle » decide quand l'utiliser.
 *
 *  - Turbine Warden (marais, ville) : aspire puis souffle. Blinde de face ; apres le souffle son rotor cale, degats doubles.
 *  - Dosimetrist (hiver, foret rousse) : aveugle. Son impulsion repere ceux qui bougent : rester immobile ou accroupi.
 *  - Glass Widow (desert) : ses plaques renvoient balles et fleches. Six coups au corps a corps les brisent, puis elle est a nu.
 *  - Crucible (badlands) : chauffe jusqu'a l'explosion. L'eau (seau, pluie, bassin) la refroidit ; froide, elle devient cassante.
 *  - Spore Mother (bosquet) : intouchable et soignee tant que ses nourrices liees vivent.
 *
 * Donnee « phase » : 1 = plaques tombees / metal froid / mere fletrie (change l'apparence). Modeles : tools/atelier/minibosses.js.
 * Attaques 8 (arrivee) et 9 (mort jouee) : dans Mini, communes a tous. Refaits plus grands le 2026-12-26 : les portees suivent la taille des modeles.
 * Rares, jamais deux a moins de APART blocs, aucun n'est necessaire a la progression.
 */
@EventBusSubscriber(modid = UraniumWasteland.MODID)
public final class UraniumMinibosses {
    /** Distance minimale entre deux mini-boss, et une chance sur RARE a chaque essai d'apparition. */
    static final int APART = 160, RARE = 4;
    static final int WIND = 0x9FE0FF, SOUND = 0xFFD23C, GLASS = 0x7DFFB0, HEAT = 0xFF7A1E, SPORE = 0xC8FF7A;

    private static final Map<Class<?>, EntityDataAccessor<Integer>> PHASE = new HashMap<>();

    static void fill() {
        wild(TurbineWardenEntity.class, TurbineWardenEntity.DATA_attack, Warden::new);
        wild(DosimetristEntity.class, DosimetristEntity.DATA_attack, Listener::new);
        wild(GlassWidowEntity.class, GlassWidowEntity.DATA_attack, Widow::new);
        wild(CrucibleEntity.class, CrucibleEntity.DATA_attack, Ladle::new);
        wild(SporeMotherEntity.class, SporeMotherEntity.DATA_attack, Mother::new);
        PHASE.put(GlassWidowEntity.class, GlassWidowEntity.DATA_phase);
        PHASE.put(CrucibleEntity.class, CrucibleEntity.DATA_phase);
        PHASE.put(SporeMotherEntity.class, SporeMotherEntity.DATA_phase);
    }

    static boolean is(Entity e) { return e instanceof TurbineWardenEntity || e instanceof DosimetristEntity || e instanceof GlassWidowEntity || e instanceof CrucibleEntity || e instanceof SporeMotherEntity; }

    static void spawns(RegisterSpawnPlacementsEvent e) {
        rare(e, UraniumModEntities.TURBINE_WARDEN.get());
        rare(e, UraniumModEntities.DOSIMETRIST.get());
        rare(e, UraniumModEntities.GLASS_WIDOW.get());
        rare(e, UraniumModEntities.CRUCIBLE.get());
        rare(e, UraniumModEntities.SPORE_MOTHER.get());
    }

    private static <T extends Mob> void rare(RegisterSpawnPlacementsEvent e, EntityType<T> type) {
        e.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (SpawnPlacements.SpawnPredicate<T>) (t, w, reason, pos, r) -> {
            if (EntitySpawnReason.ignoresLightRequirements(reason)) return hostile(t, w, reason, pos, r, false);
            return r.nextInt(RARE) == 0 && hostile(t, w, reason, pos, r, false) && alone(w, pos);
        }, RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    static boolean alone(ServerLevelAccessor w, BlockPos pos) {
        for (Entity x : w.getLevel().getAllEntities()) if (is(x) && x.isAlive() && x.blockPosition().distSqr(pos) < (double) APART * APART) return false;
        return true;
    }

    /** Socle : donnee « phase » et message a ceux qui se battent. */
    static abstract class Mini extends Brain {
        /** Communes aux cinq : l'entree en scene (la premiere fois qu'il voit un joueur) et la mort jouee jusqu'au bout. Rien ne le blesse pendant ce temps. */
        static final int RISE = 8, DYING = 9;
        boolean risen, dying;
        DamageSource last;
        abstract int len(int a);
        abstract void play(int a, int t);
        abstract int hue();
        abstract String title();
        abstract String roar();
        void live() {}
        void after(int a) {}
        boolean guard(DamageSource s) { return false; }

        @Override int length(int a) { return a == RISE ? 52 : a == DYING ? 67 : len(a); }
        @Override void first() { risen = b.getHealth() < b.getMaxHealth(); } // monde recharge en plein combat : il ne refait pas son entree
        @Override void idle() {
            if (!risen) for (ServerPlayer p : players(l, b.position(), 20)) if (sees(p)) { risen = true; victim = p; begin(RISE); return; }
            live();
        }
        @Override void run(int a, int t) { if (a == RISE) rise(t); else if (a == DYING) fall(t); else play(a, t); }
        @Override void done(int a) {
            if (a == RISE) { gap = 6; return; }
            if (a != DYING) { after(a); return; }
            striking = true;
            try { b.hurtServer(l, last != null ? last : l.damageSources().generic(), 100000); } finally { striking = false; }
            if (b.isDeadOrDying()) vanish(b, 1); else b.kill(l); // le corps a deja fini de tomber
        }
        @Override boolean immune(DamageSource s) { return act == RISE || act == DYING || guard(s); }
        @Override boolean refuse(DamageSource s) {
            if (dying || s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
            dying = true;
            last = s;
            phaseOut();
            begin(DYING);
            return true;
        }
        void phaseOut() {}

        void rise(int t) {
            if (victim != null && t < 30) face(victim, 12);
            Vec3 o = b.position(), m = o.add(0, b.getBbHeight() * 0.55, 0);
            if (t == 1) {
                UraniumBosses.fx(l, UraniumBosses.IMPLODE, m, 7, 0, 0, 28, hue());
                snd(b, "block.respawn_anchor.charge", 2, 0.5f);
                for (ServerPlayer p : players(l, o, 28)) {
                    p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket(8, 44, 16));
                    p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(net.minecraft.network.chat.Component.literal(title()).withColor(hue())));
                    p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(b.getDisplayName()));
                }
            }
            if (t < 28 && t % 7 == 0) { snd(b, "entity.warden.heartbeat", 2.4f, 0.5f + t / 60f); shake(0.12 + t / 120.0); UraniumWastelandMore.dirt(this, o, 14); }
            if (t == 30) {
                snd(b, roar(), 3, 0.6f);
                snd(b, "entity.generic.explode", 1.6f, 0.7f);
                shake(1.1);
                UraniumBosses.fx(l, UraniumBosses.RING, o, 1, 11, 1.4, 14, hue());
                UraniumBosses.fx(l, UraniumBosses.SPHERE, m, 0.6, b.getBbHeight() * 0.9, 0, 12, hue());
                UraniumBosses.fx(l, UraniumBosses.PILLAR, o, 1.4, 18, 0, 18, hue());
                UraniumBosses.rocks(l, o, b.getBbWidth() * 0.9 + 0.8, 14, 18, new java.util.Random());
                for (ServerPlayer p : players(l, o, 5)) { p.setDeltaMovement(unit(flat(p.position().subtract(o))).scale(0.9).add(0, 0.35, 0)); p.hurtMarked = true; }
            }
        }

        void fall(int t) {
            Vec3 o = b.position(), m = o.add(0, b.getBbHeight() * 0.5, 0);
            if (t == 1) { snd(b, roar(), 2.4f, 0.45f); UraniumBosses.fx(l, UraniumBosses.FLASH, o, 0.25, 0, 0, 7, hue()); shake(0.7); }
            if (t < 48 && t % 8 == 0) { UraniumBosses.fx(l, UraniumBosses.SPHERE, m.add((RND.nextDouble() - 0.5) * b.getBbWidth(), (RND.nextDouble() - 0.5) * b.getBbHeight() * 0.7, (RND.nextDouble() - 0.5) * b.getBbWidth()), 0.2, 1.8, 0, 8, hue()); snd(b, "entity.generic.explode", 0.8f, 1.4f); shake(0.25); }
            if (t % 3 == 0) UraniumBosses.parts(l, ParticleTypes.LARGE_SMOKE, m, 4, 0.9, 0.03);
            if (t == 48) { snd(b, "item.mace.smash_ground_heavy", 2.4f, 0.5f); shake(1.2); UraniumBosses.fx(l, UraniumBosses.RING, o, 0.6, 7, 1, 12, hue()); UraniumBosses.rocks(l, o, b.getBbWidth() * 0.9, 10, 14, new java.util.Random()); }
            if (t == 64) { UraniumBosses.fx(l, UraniumBosses.PILLAR, o, 1.8, 26, 0, 22, hue()); UraniumBosses.fx(l, UraniumBosses.SPHERE, o.add(0, 1.2, 0), 0.5, 6, 0, 14, hue()); snd(b, "block.beacon.deactivate", 2.4f, 0.6f); UraniumBosses.parts(l, UraniumBosses.dust(hue(), 2), o.add(0, 1, 0), 60, 1.6, 0.1); }
        }

        void phase(int v) { EntityDataAccessor<Integer> d = PHASE.get(b.getClass()); if (d != null && b.getEntityData().get(d) != v) b.getEntityData().set(d, v); }
        void tell(String s) { for (ServerPlayer p : players(l, b.position(), 24)) say(p, s); }
        int rest() { return 16; }
        void shake(double k) { UraniumBosses.fx(l, UraniumBosses.SHAKE, b.position(), k, 0, 0, 9, 0); }
        /** Le coup vient-il de l'avant ? */
        boolean front(DamageSource s) {
            Vec3 from = s.getSourcePosition() != null ? s.getSourcePosition() : s.getEntity() != null ? s.getEntity().position() : null;
            return from != null && unit(flat(from.subtract(b.position()))).dot(fwd()) > 0.1;
        }
        static boolean far(DamageSource s) { return s.is(DamageTypeTags.IS_PROJECTILE) || UraniumGuns.shooting(); }
    }

    // ------------------------------------------------------------------ 1. Turbine Warden : aspiration, souffle, panne
    static final class Warden extends Mini {
        int hue() { return WIND; }
        String title() { return "The storm kept in a cage"; }
        String roar() { return "entity.ravager.roar"; }
        static final int SLAM = 1, SPIN = 2, STALL = 3;
        static final float FIST = 9, SHRED = 4, BLOW = 6;
        double reach() { return 2.2; }
        int len(int a) { return a == SLAM ? 28 : a == SPIN ? 120 : 70; }
        void live() {
            LivingEntity e = target();
            if (e != null && ready() && cd == 0 && dist(e) < 15 && sees(e)) begin(SPIN);
        }
        void play(int a, int t) {
            if (a == SLAM) {
                if (t < 9 && victim != null) face(victim, 14);
                if (t == 13) { Vec3 c = at(3.4, 0, 0); smash(c, 3.2, FIST, 0.7, 0.35, 15); UraniumBosses.fx(l, UraniumBosses.RING, c, 0.4, 4.2, 0.7, 10, WIND); shake(0.45); snd(b, "item.mace.smash_ground", 1.4f, 0.6f); }
            } else if (a == SPIN) {
                LivingEntity e = target();
                if (e != null && t < 78) face(e, 5);
                if (t == 1) { circle(this, b.position(), 3.4, 78, UraniumBosses.RED); snd(b, "block.piston.extend", 2, 0.5f); }
                if (t % 10 == 0 && t < 80) snd(b, "entity.breeze.inhale", 2.2f, 0.5f + t / 100f);
                if (t > 20 && t < 80) {
                    Vec3 mouth = at(1.2, 0, 1), fan = at(2.2, 0, 3.9);
                    if (t % 3 == 0) for (int i = 0; i < 3; i++) { Vec3 q = mouth.add(fwd().yRot((RND.nextFloat() - 0.5f) * 1.6f).scale(4 + RND.nextInt(9))).add(0, RND.nextDouble() * 2 - 0.6, 0), v = unit(fan.subtract(q)); l.sendParticles(ParticleTypes.CLOUD, q.x, q.y, q.z, 0, v.x, v.y, v.z, 0.7); }
                    for (ServerPlayer p : players(l, b.position(), 15)) {
                        Vec3 d = mouth.subtract(p.position());
                        if (unit(flat(d)).dot(fwd()) > -0.2 && d.length() > 3 || !b.hasLineOfSight(p)) continue; // derriere lui ou a couvert : rien
                        if (d.length() > 3.2) { p.setDeltaMovement(p.getDeltaMovement().add(unit(d).scale(p.isCrouching() ? 0.045 : 0.085))); p.hurtMarked = true; }
                        else if (t % 10 == 0) strike(b, p, SHRED, Vec3.ZERO, 8);
                    }
                }
                if (t == 82) {
                    UraniumBosses.fx(l, UraniumBosses.SECTOR, b.position(), b.yBodyRot, 45, 11, 8, WIND);
                    snd(b, "entity.breeze.wind_burst", 3, 0.5f); snd(b, "entity.generic.explode", 1, 1.4f); shake(0.8);
                    for (ServerPlayer p : players(l, b.position(), 11)) { Vec3 d = unit(flat(p.position().subtract(b.position()))); if (d.dot(fwd()) > 0.7) strike(b, p, BLOW, d.scale(1.9).add(0, 0.55, 0), 10); }
                    for (int i = 0; i < 24; i++) { Vec3 v = fwd().yRot((RND.nextFloat() - 0.5f) * 1.5f), q = at(2.2, 0, 3.2); l.sendParticles(ParticleTypes.CLOUD, q.x, q.y, q.z, 0, v.x, 0.05, v.z, 1.1); }
                }
            } else {
                if (t == 1) { tell("Its rotor has stalled. Hit it now!"); snd(b, "block.beacon.deactivate", 2, 0.6f); snd(b, "block.grindstone.use", 1.5f, 0.5f); }
                if (t % 4 == 0) UraniumBosses.parts(l, ParticleTypes.LARGE_SMOKE, at(-1.2, 0, 5.2), 4, 0.3, 0.03);
            }
        }
        void after(int a) { if (a == SPIN) { cd = 220; begin(STALL); } }
        float hurt(DamageSource s, float n) {
            if (act == STALL) { UraniumBosses.parts(l, ParticleTypes.CRIT, at(1.2, 0, 3.6), 12, 0.6, 0.3); return n * 2; }
            if (!front(s)) return n;
            snd(b, "item.shield.block", 1, 0.6f);
            return n * 0.25f;
        }
    }

    // ------------------------------------------------------------------ 2. Dosimetrist : il n'entend que ce qui bouge
    static final class Listener extends Mini {
        int hue() { return SOUND; }
        String title() { return "It cannot see you. It listens."; }
        String roar() { return "entity.warden.roar"; }
        static final int CLAW = 1, PULSE = 2, DASH = 3;
        static final float SCRATCH = 8, SHRIEK = 5, RUSH = 7;
        static final int BEFORE = 24, WINDOW = 12;
        final Map<UUID, Vec3> was = new HashMap<>();
        final List<UUID> heard = new ArrayList<>();
        Vec3 spot;
        boolean told;
        double reach() { return 1.8; }
        int len(int a) { return a == CLAW ? 24 : a == PULSE ? 50 : 30; }
        boolean rooted(int a) { return a != DASH || t < 9 || t > 20; }
        static boolean loud(ServerPlayer p, Vec3 before) { return !p.isCrouching() && flat(p.position().subtract(before)).length() > 0.05; }

        void live() {
            List<ServerPlayer> near = players(l, b.position(), 28);
            if (near.isEmpty()) { b.setTarget(null); return; }
            if (!told) { told = true; tell("It cannot see you. It listens: do not move when it pulses."); }
            // un sprint tout pres s'entend sans impulsion
            for (ServerPlayer p : near) if (p.isSprinting() && dist(p) < 10) { b.setTarget(p); break; }
            if (!ready()) return;
            if (cd == 0) { begin(PULSE); return; }
            LivingEntity e = target();
            if (cd2 == 0 && e != null && dist(e) > 5 && dist(e) < 18) { spot = e.position(); begin(DASH); }
        }
        void play(int a, int t) {
            if (a == CLAW) {
                if (t < 6 && victim != null) face(victim, 20);
                if (t == 10 || t == 14) { hit.clear(); smash(at(2.0, t == 10 ? -0.5 : 0.5, 0), 2.1, SCRATCH / 2, 0.3, 0.15, 25); snd(b, "entity.player.attack.sweep", 1, 0.7f); }
            } else if (a == PULSE) {
                if (t % 8 == 1 && t < BEFORE) { snd(b, "block.note_block.hat", 2.4f, 0.6f + t * 0.03f); snd(b, "entity.warden.heartbeat", 2.5f, 0.6f + t * 0.02f); circle(this, b.position(), 20, 9, SOUND); }
                if (t == BEFORE) { heard.clear(); was.clear(); snd(b, "block.sculk_shrieker.shriek", 2.2f, 1.6f); for (int i = 0; i < 3; i++) UraniumBosses.fx(l, UraniumBosses.RING, b.position().add(0, 0.1, 0), 0.5, 22, 1.2 - i * 0.3, WINDOW + i * 4, SOUND); }
                if (t >= BEFORE && t < BEFORE + WINDOW) for (ServerPlayer p : players(l, b.position(), 22)) {
                    Vec3 o = was.put(p.getUUID(), p.position());
                    if (o == null || !loud(p, o) || heard.contains(p.getUUID())) continue;
                    heard.add(p.getUUID());
                    p.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, false, false));
                    UraniumBosses.fx(l, UraniumBosses.BEAM, b.getEyePosition(), p.getX() - b.getX(), p.getY() + 1 - b.getEyeY(), p.getZ() - b.getZ(), 6 << 8 | 8, SOUND);
                    strike(b, p, SHRIEK, unit(flat(p.position().subtract(b.position()))).scale(0.5), 40);
                    say(p, "It heard you.");
                }
                if (t == BEFORE + WINDOW) {
                    ServerPlayer best = null;
                    for (ServerPlayer p : players(l, b.position(), 24)) if (heard.contains(p.getUUID()) && (best == null || dist(p) < dist(best))) best = p;
                    b.setTarget(best); // personne n'a bouge : il perd sa proie
                    if (best == null) { b.getNavigation().stop(); snd(b, "entity.warden.nearby_closest", 1.5f, 1.3f); }
                }
            } else {
                if (t < 9) b.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, spot.add(0, 1, 0));
                if (t == 1) UraniumBosses.fx(l, UraniumBosses.LINE, b.position(), (float) (Mth.atan2(spot.z - b.getZ(), spot.x - b.getX()) * 180 / Math.PI) - 90, Math.min(18, dist(spot) + 2), 0.9, 10, SOUND);
                if (t == 9) { Vec3 d = flat(spot.subtract(b.position())); b.setDeltaMovement(unit(d).scale(Mth.clamp(d.length() * 0.19, 0.6, 2.2)).add(0, 0.12, 0)); b.hurtMarked = true; snd(b, "entity.warden.sonic_charge", 1.2f, 1.8f); }
                if (t > 9 && t < 20) smash(b.position(), 1.5, RUSH, 0.6, 0.3, 25);
            }
        }
        double dist(Vec3 p) { return b.position().distanceTo(p); }
        void after(int a) { if (a == PULSE) cd = 110; if (a == DASH) cd2 = 90; }
    }

    // ------------------------------------------------------------------ 3. Glass Widow : six plaques, puis a nu
    static final class Widow extends Mini {
        int hue() { return GLASS; }
        String title() { return "Every plate throws it back"; }
        String roar() { return "entity.spider.death"; }
        static final int STAB = 1, FAN = 2, LEAP = 3, BROKEN = 4;
        static final float LEG = 8, SHARD = 4, CRUSH = 7;
        static final int PLATES = 6, BARE = 180;
        int plates = PLATES, bare;
        double reach() { return 1.7; }
        int len(int a) { return a == STAB ? 24 : a == FAN ? 36 : a == LEAP ? 40 : 80; }
        boolean rooted(int a) { return a != LEAP || t < 10 || t > 26; }
        void live() {
            if (bare > 0 && --bare == 0) { plates = PLATES; phase(0); ring(this, 4, GLASS); snd(b, "block.amethyst_cluster.place", 2, 0.6f); snd(b, "block.glass.place", 2, 0.5f); }
            LivingEntity e = target();
            if (e == null || !ready() || !sees(e)) return;
            double d = dist(e);
            if (cd == 0 && d > 4 && d < 20) { victim = e; begin(FAN); }
            else if (cd2 == 0 && d > 5 && d < 14 && b.onGround()) { victim = e; begin(LEAP); }
        }
        void play(int a, int t) {
            if (a == STAB) {
                if (t < 8 && victim != null) face(victim, 20);
                if (t == 13) { smash(at(3.1, 0, 0), 2.1, LEG, 0.4, 0.2, 12); snd(b, "item.trident.hit", 1.2f, 0.8f); }
            } else if (a == FAN) {
                if (t < 14 && victim != null) face(victim, 16);
                if (t == 6) UraniumBosses.fx(l, UraniumBosses.SECTOR, b.position(), b.yBodyRot, 28, 14, 10, GLASS);
                if (t == 16) {
                    Vec3 o = at(0.8, 0, 4.6), aim = victim == null ? fwd() : unit(victim.position().add(0, 1, 0).subtract(o));
                    for (int i = -3; i <= 3; i++) SHOTS.add(new Shot(l, b, o, aim.yRot(i * 0.13f).scale(0.95), 0.004, GLASS, false).with(SHARD, 12, null));
                    snd(b, "block.glass.break", 1.6f, 1.3f); snd(b, "entity.evoker_fangs.attack", 1, 1.6f);
                }
            } else if (a == LEAP) {
                if (t < 10 && victim != null) face(victim, 25);
                if (t == 10 && victim != null) {
                    Vec3 d = flat(victim.position().subtract(b.position()));
                    circle(this, victim.position(), 3.8, 16, GLASS);
                    b.setDeltaMovement(unit(d).scale(Mth.clamp(d.length() * 0.095, 0.3, 1.2)).add(0, 0.78, 0));
                    b.hurtMarked = true; snd(b, "entity.goat.long_jump", 1.5f, 0.6f);
                }
                if (t > 14 && hit.isEmpty() && b.onGround()) {
                    smash(b.position(), 3.8, CRUSH, 0.6, 0.35, 12); hit.add(b); shake(0.5);
                    UraniumBosses.fx(l, UraniumBosses.RING, b.position(), 0.6, 4.4, 0.7, 9, GLASS); snd(b, "block.glass.break", 2, 0.6f);
                    for (ServerPlayer p : players(l, b.position(), 4.2)) slow(p, 50, 1);
                }
            } else if (t == 1) tell("Her plates are gone. Shoot!");
        }
        void after(int a) { if (a == FAN) cd = 90; if (a == LEAP) cd2 = 130; }
        boolean guard(DamageSource s) {
            if (plates == 0 || !far(s)) return false;
            snd(b, "block.amethyst_block.hit", 1.6f, 1.6f);
            Vec3 o = b.position().add(0, 2.6, 0);
            UraniumBosses.parts(l, ParticleTypes.ENCHANTED_HIT, o, 8, 0.8, 0.2);
            if (s.getEntity() instanceof ServerPlayer p) {
                if (cd2 % 5 == 0) UraniumBosses.fx(l, UraniumBosses.BEAM, o, p.getX() - o.x, p.getY() + 1 - o.y, p.getZ() - o.z, 4 << 8 | 4, GLASS);
                if (prey(p)) strike(b, p, 1.5f, Vec3.ZERO, 0);
                say(p, "The glass throws it back. Break the plates up close (" + plates + " left).");
            }
            return true;
        }
        float hurt(DamageSource s, float n) {
            if (plates == 0) return n * 1.5f;
            if (!(s.getEntity() instanceof LivingEntity)) return n * 0.5f;
            plates--;
            snd(b, "block.glass.break", 1.8f, 0.7f + plates * 0.08f);
            UraniumBosses.parts(l, UraniumBosses.dust(GLASS, 1.6f), b.position().add(0, 3, 0), 18, 0.8, 0.1);
            if (plates == 0) { bare = BARE; phase(1); begin(BROKEN); shake(0.5); }
            return n * 0.4f;
        }
    }

    // ------------------------------------------------------------------ 4. Crucible : jauge de chaleur
    static final class Ladle extends Mini {
        int hue() { return HEAT; }
        String title() { return "Never let it boil over"; }
        String roar() { return "entity.ravager.roar"; }
        static final int SLAM = 1, POUR = 2, MELT = 3, COLD = 4;
        static final float HOOK = 10, DROP = 6, BLAST = 22;
        static final double RADIUS = 10;
        double heat = 20;
        int warned;
        double reach() { return 2.0; }
        int len(int a) { return a == SLAM ? 30 : a == POUR ? 52 : a == MELT ? 80 : 100; }
        void cool(double n) {
            if (act == COLD || heat <= 0) return;
            heat -= n;
            UraniumBosses.parts(l, ParticleTypes.CLOUD, b.position().add(0, 4.1, 0), 16, 0.9, 0.08);
            snd(b, "block.lava.extinguish", 1.6f, 0.7f);
            if (heat <= 0) { heat = 0; phase(1); begin(COLD); }
        }
        /** Seau d'eau : grand coup de froid. */
        boolean use(ServerPlayer p, ItemStack s) {
            if (!s.is(Items.WATER_BUCKET) || act == COLD) return false;
            if (!p.isCreative()) p.setItemInHand(s == p.getOffhandItem() ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND, new ItemStack(Items.BUCKET));
            cool(60);
            return true;
        }
        void live() {
            LivingEntity e = target();
            if (UraniumWastelandMore.wet(b) || b.isInWaterOrRain()) { if (life % 10 == 0) cool(8); }
            else if (e != null) heat = Math.min(100, heat + 0.12);
            else heat = Math.max(20, heat - 0.1);
            if (act != 0) return;
            int step = heat >= 85 ? 3 : heat >= 70 ? 2 : heat >= 45 ? 1 : 0;
            if (step > warned) tell(step == 3 ? "It is about to melt down! Water, or run." : "It is heating up. Water would cool it.");
            warned = step;
            if (heat > 45 && life % Math.max(3, (int) (16 - heat / 8)) == 0) UraniumBosses.parts(l, heat > 75 ? ParticleTypes.LAVA : ParticleTypes.FLAME, b.position().add(0, 4.1, 0), 2, 0.6, 0.02);
            if (heat >= 100 && ready()) { begin(MELT); return; }
            if (e != null && ready() && cd == 0 && dist(e) > 4 && dist(e) < 18 && sees(e)) { victim = e; begin(POUR); }
        }
        void play(int a, int t) {
            if (a == SLAM) {
                if (t < 10 && victim != null) face(victim, 14);
                if (t == 15) { Vec3 c = at(3.4, 0, 0); smash(c, 3.0, HOOK, 0.6, 0.3, 20); shake(0.5); snd(b, "item.mace.smash_ground", 1.4f, 0.5f); if (heat > 45) POOLS.add(new Pool(l, c, 2.4, 90, 6, 2, HEAT, b)); }
            } else if (a == POUR) {
                if (victim != null && t < 40) face(victim, 10);
                if (t >= 18 && t <= 38 && t % 10 == 8 && victim != null) {
                    Vec3 o = at(1.9, 0, 4.0), to = victim.position().add(victim.getDeltaMovement().multiply(8, 0, 8)).subtract(o);
                    double time = Mth.clamp(flat(to).length() * 1.6, 12, 30), g = 0.05;
                    SHOTS.add(new Shot(l, b, o, new Vec3(to.x / time, to.y / time + g * time / 2, to.z / time), g, ORANGE, true).with(DROP, 20, null));
                    snd(b, "item.bucket.empty_lava", 1.8f, 0.6f);
                }
            } else if (a == MELT) {
                if (t == 1) { circle(this, b.position(), RADIUS, 68, UraniumBosses.RED); UraniumBosses.fx(l, UraniumBosses.IMPLODE, b.position().add(0, 2, 0), 7, 0, 0, 66, HEAT); }
                if (t % 8 == 0 && t < 68) { snd(b, "block.bell.use", 2.5f, 0.6f + t * 0.01f); shake(0.1 + t * 0.006); }
                if (t == 70) {
                    UraniumBosses.fx(l, UraniumBosses.SPHERE, b.position().add(0, 1.6, 0), 1, RADIUS, 0, 16, HEAT);
                    UraniumBosses.fx(l, UraniumBosses.RING, b.position(), 1, RADIUS, 1.8, 14, HEAT); shake(1.6);
                    snd(b, "entity.generic.explode", 3, 0.6f);
                    for (ServerPlayer p : players(l, b.position(), RADIUS)) if (b.hasLineOfSight(p)) strike(b, p, (float) (BLAST * (1 - 0.6 * dist(p) / RADIUS)), unit(flat(p.position().subtract(b.position()))).scale(1.2).add(0, 0.5, 0), 80);
                    for (int i = 0; i < 6; i++) { Vec3 q = b.position().add(UraniumBosses.dir(i * 60 + 20).scale(4.5)); POOLS.add(new Pool(l, new Vec3(q.x, UraniumBosses.ground(l, q.x, q.y, q.z), q.z), 1.8, 140, 6, 2, HEAT, b)); }
                    heat = 25;
                }
                if (t < 68 && (UraniumWastelandMore.wet(b) || b.isInWaterOrRain()) && t % 10 == 0) cool(20);
            } else {
                if (t == 1) { tell("Cold metal is brittle. Hit it now!"); snd(b, "block.anvil.land", 1.6f, 0.5f); }
                if (t % 6 == 0) UraniumBosses.parts(l, ParticleTypes.CLOUD, b.position().add(0, 3.8, 0), 3, 0.6, 0.02);
            }
        }
        void after(int a) { if (a == POUR) cd = heat > 60 ? 70 : 120; if (a == COLD) { phase(0); heat = 20; } }
        float hurt(DamageSource s, float n) {
            if (act == COLD) { snd(b, "block.anvil.place", 1, 1.5f); return n * 2; }
            return n * (float) (1 - heat * 0.005);
        }
    }

    // ------------------------------------------------------------------ 5. Spore Mother : ses nourrices la protegent
    static final class Mother extends Mini {
        int hue() { return SPORE; }
        String title() { return "Her children come first"; }
        String roar() { return "entity.zoglin.angry"; }
        void phaseOut() { for (Mob n : nurses) n.discard(); nurses.clear(); }
        static final int ROOTS = 1, VOLLEY = 2, CALL = 3;
        static final float LASH = 7, CLOUD = 4;
        static final int NURSES = 3, WITHERED = 320;
        final List<Mob> nurses = new ArrayList<>();
        int open;
        boolean called;
        double reach() { return 2.6; }
        int len(int a) { return a == ROOTS ? 32 : a == VOLLEY ? 44 : 50; }
        boolean guarded() { return !nurses.isEmpty(); }
        void live() {
            if (nurses.removeIf(n -> !n.isAlive() || n.isRemoved()) && nurses.isEmpty()) {
                open = WITHERED; phase(1); shake(0.4); tell("Her nurses are dead. She can be hurt!"); snd(b, "entity.warden.hurt", 2, 0.7f);
            }
            for (Mob n : nurses) {
                if (life % 8 == 0) { Vec3 o = b.position().add(0, 2.0, 0), d = n.position().add(0, 0.6, 0).subtract(o); UraniumBosses.fx(l, UraniumBosses.BEAM, o, d.x, d.y, d.z, 5 << 8 | 10, SPORE); }
                if (n.distanceTo(b) > 14) { Vec3 q = b.position().add(UraniumBosses.dir(RND.nextInt(360)).scale(4)); n.teleportTo(q.x, UraniumBosses.ground(l, q.x, q.y + 1, q.z), q.z); }
            }
            if (guarded() && life % 20 == 0 && b.getHealth() < b.getMaxHealth()) { b.heal(2); UraniumBosses.parts(l, ParticleTypes.HAPPY_VILLAGER, b.position().add(0, 4.5, 0), 4, 0.8, 0); }
            LivingEntity e = target();
            if (e == null) return;
            if (open > 0 && --open == 0) { phase(0); called = false; }
            if (!ready()) return;
            if (!called) { begin(CALL); return; }
            if (cd == 0 && dist(e) < 20) { victim = e; begin(VOLLEY); }
        }
        void play(int a, int t) {
            if (a == ROOTS) {
                if (t == 2) circle(this, at(3.3, 0, 0), 3.6, 15, SPORE);
                if (t < 6 && victim != null) face(victim, 12);
                if (t == 17) { Vec3 c = at(3.3, 0, 0); smash(c, 3.6, LASH, 0.2, 0.5, 15); snd(b, "block.roots.break", 2, 0.5f); snd(b, "entity.evoker_fangs.attack", 1.4f, 0.6f); for (ServerPlayer p : players(l, c, 3.6)) slow(p, 60, 2); }
            } else if (a == VOLLEY) {
                if (t >= 17 && t < 33 && t % 4 == 1 && victim != null) {
                    Vec3 o = b.position().add(0, 5.4, 0), to = victim.position().add((RND.nextDouble() - 0.5) * 6, 0, (RND.nextDouble() - 0.5) * 6).subtract(o);
                    double time = 26, g = 0.045;
                    Shot s = new Shot(l, b, o, new Vec3(to.x / time, to.y / time + g * time / 2, to.z / time), g, SPORE, true).with(CLOUD, 25, null);
                    s.burn = 0; s.splash = SPORE; SHOTS.add(s);
                    snd(b, "entity.puffer_fish.blow_out", 1.6f, 0.6f);
                }
            } else {
                if (t == 1) { called = true; tell("Her nurses keep her alive. Kill them first."); snd(b, "entity.evoker.prepare_summon", 2, 0.6f); }
                if (t == 28) for (int i = 0; i < NURSES; i++) {
                    Vec3 q = b.position().add(UraniumBosses.dir(b.yBodyRot + 60 + i * 120).scale(6));
                    SporePufferEntity n = UraniumModEntities.SPORE_PUFFER.get().create(l, EntitySpawnReason.TRIGGERED);
                    if (n == null) continue;
                    n.snapTo(q.x, UraniumBosses.ground(l, q.x, q.y + 1, q.z), q.z, RND.nextInt(360), 0);
                    n.setPersistenceRequired(); // sinon une nourrice eloignee disparait et compte comme tuee
                    n.addTag(NURSE);
                    l.addFreshEntity(n); nurses.add(n);
                    UraniumBosses.fx(l, UraniumBosses.PILLAR, n.position(), 0.6, 6, 0, 14, SPORE);
                }
            }
        }
        void after(int a) { if (a == VOLLEY) cd = 100; }
        boolean guard(DamageSource s) {
            if (!guarded()) return false;
            snd(b, "block.fungus.hit", 1.4f, 0.6f);
            if (s.getEntity() instanceof ServerPlayer p) say(p, "The spores close the wound. Kill her nurses (" + nurses.size() + " left).");
            return true;
        }
        void dead(DamageSource s) { for (Mob n : nurses) n.discard(); nurses.clear(); }
    }
    static final String NURSE = "uranium_nurse";

    /** Nourrice dont la mere n'est plus la (monde recharge) : elle disparait, la mere en rappelle d'autres. */
    @SubscribeEvent
    public static void orphan(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e) {
        if (!e.loadedFromDisk() || !(e.getEntity() instanceof SporePufferEntity n) || !n.entityTags().contains(NURSE)) return;
        e.setCanceled(true);
    }

    // ------------------------------------------------------------------ objet passif : Resonant Dosimeter
    @SubscribeEvent
    public static void listen(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 0 || !p.isCrouching() || !(p.level() instanceof ServerLevel l)) return;
        boolean has = false;
        for (ItemStack s : p.getInventory()) if (UraniumBosses.holds(s, "resonant_dosimeter")) { has = true; break; }
        if (!has) return;
        for (LivingEntity x : l.getEntitiesOfClass(LivingEntity.class, new AABB(p.position(), p.position()).inflate(24))) if (x != p && !(x instanceof Player) && x.isAlive()) x.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, false, false));
        UraniumBosses.sound(l, p.position(), "block.note_block.hat", 0.4f, 1.8f);
    }

    private UraniumMinibosses() {}
}
