package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.mcreator.uranium.entity.CherenkovJellyEntity;
import net.mcreator.uranium.entity.DrumCrabEntity;
import net.mcreator.uranium.entity.ElephantFootEntity;
import net.mcreator.uranium.entity.IsotopeHoundEntity;
import net.mcreator.uranium.entity.LostLiquidatorEntity;
import net.mcreator.uranium.entity.RadshroomEntity;
import net.mcreator.uranium.entity.RodScorpionEntity;
import net.mcreator.uranium.entity.TwinVultureEntity;
import net.mcreator.uranium.entity.UnstableNucleusEntity;
import net.mcreator.uranium.entity.WasteRoachEntity;
import net.mcreator.uranium.init.UraniumModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityInvulnerabilityCheckEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Les 40 creatures de la dimension nucleaire (Radioactive Wasteland), demande de Paul du 2026-12-23.
 * Ici : le fonctionnement commun et les dix premieres. Les trente autres sont dans UraniumWastelandMore.
 *
 * Chaque creature est un vrai element MCreator (modele, texture, PV, vitesse, sons, apparition, IA de base : ~/mob/wasteland).
 * Ce fichier ajoute ce que MCreator ne sait pas faire : coups annonces, pouvoirs, nuages, vol.
 *  - La donnee d'entite « attack » choisit l'animation (0 = rien). Tester : /data merge entity @e[type=uranium:isotope_hound,limit=1] {Dataattack:0}
 *    ne lance pas l'attaque : elles partent toutes seules, en survie.
 *  - Le coup au corps a corps de l'IA MCreator est intercepte : il lance d'abord l'animation, et ne touche que si la cible est restee a portee.
 * Pour equilibrer : les degats sont dans les classes ci-dessous, les PV et la vitesse dans les elements MCreator,
 * les apparitions dans « spawns » (ou, et de jour) et dans les elements (poids, groupes).
 */
@EventBusSubscriber(modid = UraniumWasteland.MODID)
public final class UraniumWasteland {
    public static final String MODID = "uranium";

    /** Une chance sur DAY qu'un monstre apparaisse aussi en plein jour. */
    static final int DAY = 3;
    static final int GREEN = 0x9DFF2E, TOXIC = 0xB6FF6A, BLUE = 0x3AA8FF, ORANGE = 0xFF6A14, TEAL = 0x3CFFD0, RED = 0xFF4A34, GOLD = 0xFFD23C;

    static final Map<Class<?>, EntityDataAccessor<Integer>> DATA = new HashMap<>();
    private static final Map<Class<?>, Supplier<Brain>> MAKE = new HashMap<>();
    /** Associe un element MCreator a son comportement. */
    static void wild(Class<? extends Mob> c, EntityDataAccessor<Integer> attack, Supplier<Brain> brain) { DATA.put(c, attack); MAKE.put(c, brain); }
    static {
        wild(IsotopeHoundEntity.class, IsotopeHoundEntity.DATA_attack, Hound::new);
        wild(WasteRoachEntity.class, WasteRoachEntity.DATA_attack, Roach::new);
        wild(DrumCrabEntity.class, DrumCrabEntity.DATA_attack, Crab::new);
        wild(LostLiquidatorEntity.class, LostLiquidatorEntity.DATA_attack, Liquidator::new);
        wild(TwinVultureEntity.class, TwinVultureEntity.DATA_attack, Vulture::new);
        wild(ElephantFootEntity.class, ElephantFootEntity.DATA_attack, Foot::new);
        wild(CherenkovJellyEntity.class, CherenkovJellyEntity.DATA_attack, Jelly::new);
        wild(RadshroomEntity.class, RadshroomEntity.DATA_attack, Shroom::new);
        wild(RodScorpionEntity.class, RodScorpionEntity.DATA_attack, Scorpion::new);
        wild(UnstableNucleusEntity.class, UnstableNucleusEntity.DATA_attack, Nucleus::new);
        UraniumWastelandMore.fill();
        UraniumMinibosses.fill();
        UraniumAquatics.fill();
    }

    private static final Map<Entity, Brain> BRAINS = new WeakHashMap<>();
    static final List<Pool> POOLS = new ArrayList<>();
    static final List<Shot> SHOTS = new ArrayList<>();
    static final Random RND = new Random();
    static boolean striking;

    static boolean isWild(Entity e) { return DATA.containsKey(e.getClass()); }

    static int attack(Entity e) { return e.getEntityData().get(DATA.get(e.getClass())); }

    static Brain brain(Mob m) { return BRAINS.computeIfAbsent(m, k -> MAKE.get(k.getClass()).get()); }

    // ------------------------------------------------------------------ outils
    static void irradiate(ServerPlayer p, double dose) {
        if (p.isCreative() || p.isSpectator()) return;
        if (dose > 0) dose *= 1 - UraniumRadiation.suitPieces(p) * 0.25;
        p.setData(UraniumRadiation.DOSE, Mth.clamp(p.getData(UraniumRadiation.DOSE) + dose, 0, 1000));
    }

    static boolean strike(Mob b, LivingEntity t, float dmg, Vec3 push, double dose) {
        striking = true;
        try { return UraniumBosses.hurt((ServerLevel) b.level(), b, t, dmg, push, dose); } finally { striking = false; }
    }

    /** Vrai si une creature peut le frapper (tout sauf les creatures, a part le golem de plomb qui defend les joueurs). */
    static boolean foe(Entity e) { return !isWild(e) || UraniumWastelandMore.guard(e); }

    static boolean prey(LivingEntity e) { return e.isAlive() && !(e instanceof Player p && (p.isCreative() || p.isSpectator())); }

    static List<ServerPlayer> players(ServerLevel l, Vec3 c, double r) {
        List<ServerPlayer> out = new ArrayList<>();
        for (ServerPlayer p : l.players()) if (prey(p) && p.position().distanceToSqr(c) < r * r) out.add(p);
        return out;
    }

    static void snd(Entity e, String id, float vol, float pitch) { UraniumBosses.sound(e.level(), e.position(), id, vol, pitch); }

    static Vec3 flat(Vec3 v) { return new Vec3(v.x, 0, v.z); }

    static Vec3 unit(Vec3 v) { double d = v.length(); return d < 1.0e-4 ? new Vec3(0, 0, 1) : v.scale(1 / d); }

    // ------------------------------------------------------------------ flaques et nuages laisses au sol
    static final class Pool {
        final ServerLevel l; final Vec3 c; final double r, dose; final float burn; final int life; int age; final Mob owner;
        Pool(ServerLevel l, Vec3 c, double r, int life, double dose, float burn, int color, Mob owner) {
            this.l = l; this.c = c; this.r = r; this.life = life; this.dose = dose; this.burn = burn; this.owner = owner;
            UraniumBosses.fx(l, UraniumBosses.CLOUD, c.add(0, 0.05, 0), r, 0, 0, life, color);
        }
        boolean tick() {
            if (++age % 10 == 0) for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(c.x - r, c.y - 0.8, c.z - r, c.x + r, c.y + 1.8, c.z + r))) {
                if (isWild(e) || !(e instanceof Player) || !prey(e) || flat(e.position().subtract(c)).length() > r) continue;
                if (e instanceof ServerPlayer p) irradiate(p, dose / 2);
                if (burn > 0 && age % 20 == 0 && !e.fireImmune()) { striking = true; e.hurtServer(l, l.damageSources().hotFloor(), burn); striking = false; }
            }
            if (burn > 0 && age % 4 == 0) UraniumBosses.parts(l, RND.nextInt(3) == 0 ? ParticleTypes.LAVA : ParticleTypes.SMOKE, c.add((RND.nextDouble() - 0.5) * r, 0.15, (RND.nextDouble() - 0.5) * r), 1, 0.1, 0.01);
            return age < life;
        }
    }

    /** Projectile dessine en particules : aiguille du scorpion (droite) ou boule de corium (en cloche). */
    static final class Shot {
        final ServerLevel l; final Mob owner; Vec3 p, v; final double gravity; final int color; int age; final boolean lob;
        Entity look; float dmg = Scorpion.NEEDLE; double dose = 25; Consumer<LivingEntity> then; int splash = ORANGE; float burn = 2;
        Shot(ServerLevel l, Mob owner, Vec3 p, Vec3 v, double gravity, int color, boolean lob) {
            this.l = l; this.owner = owner; this.p = p; this.v = v; this.gravity = gravity; this.color = color; this.lob = lob;
            if (lob && color == ORANGE) {
                look = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED);
                if (look != null) {
                    UraniumBosses.slide = 1; UraniumBosses.middle = true;
                    UraniumBosses.display(l, look, p, Blocks.MAGMA_BLOCK.defaultBlockState(), 0.7, 0.7, 0.7, 0, 0.6, 0.7, 0, true);
                    UraniumBosses.slide = 0; UraniumBosses.middle = false;
                    l.addFreshEntity(look);
                }
            }
        }
        Shot with(float dmg, double dose, Consumer<LivingEntity> then) { this.dmg = dmg; this.dose = dose; this.then = then; return this; }
        boolean tick() {
            Vec3 n = p.add(v);
            HitResult h = l.clip(new ClipContext(p, n, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()));
            boolean wall = h.getType() != HitResult.Type.MISS;
            if (wall) n = h.getLocation();
            LivingEntity got = null;
            AABB path = new AABB(p, n).inflate(lob ? 0.5 : 0.35);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, path)) if (e != owner && foe(e) && prey(e) && e.getBoundingBox().inflate(0.3).intersects(path)) { got = e; break; }
            for (int i = 0; i < 4; i++) UraniumBosses.parts(l, UraniumBosses.dust(color, lob ? 1.6f : 0.9f), p.lerp(n, i / 4.0), 1, 0.02, 0);
            if (lob && burn > 0) UraniumBosses.parts(l, ParticleTypes.FLAME, n, 2, 0.15, 0.01);
            p = n;
            v = v.add(0, -gravity, 0);
            if (look != null) look.setPos(p);
            boolean end = wall || got != null || ++age > 60 || false;
            if (!end) return true;
            if (look != null) look.discard();
            if (lob) splash(); else if (got != null) {
                if (strike(owner, got, dmg, unit(flat(v)).scale(0.25), dose) && then != null) then.accept(got);
                UraniumBosses.sound(l, p, "item.trident.hit", 0.8f, 1.5f);
            } else UraniumBosses.sound(l, p, "block.netherite_block.hit", 0.6f, 1.6f);
            return false;
        }
        void splash() {
            Vec3 g = new Vec3(p.x, UraniumBosses.ground(l, p.x, p.y, p.z), p.z);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(g, g).inflate(2.3))) if (!isWild(e) && prey(e)) strike(owner, e, lob && dmg != Scorpion.NEEDLE ? dmg : Foot.LOB, unit(flat(e.position().subtract(g))).scale(0.4).add(0, 0.25, 0), 20);
            if (burn > 0) UraniumBosses.parts(l, ParticleTypes.LAVA, g.add(0, 0.3, 0), 14, 0.7, 0.1); else UraniumBosses.parts(l, UraniumBosses.dust(splash, 2f), g.add(0, 0.3, 0), 14, 0.7, 0.1);
            UraniumBosses.sound(l, g, "entity.generic.explode", 0.5f, 1.5f);
            UraniumBosses.sound(l, g, "block.lava.extinguish", 0.8f, 0.7f);
            POOLS.add(new Pool(l, g, 2.0, 100, burn > 0 ? 4 : 10, burn, splash, owner));
        }
    }

    // ------------------------------------------------------------------ cerveau commun
    static abstract class Brain {
        Mob b; ServerLevel l; LivingEntity victim; int act, t, gap = 10, cd, cd2, life; final Set<Entity> hit = new HashSet<>();

        abstract int length(int a);
        void run(int a, int t) {}
        void idle() {}
        void done(int a) {}
        void first() {}
        boolean rooted(int a) { return true; }
        /** Portee a laquelle il commence son coup au corps a corps (0 = pas de corps a corps au sol), et repos apres. */
        double reach() { return 0; }
        int rest() { return 12; }
        float hurt(DamageSource s, float amount) { return amount; }
        /** Vrai : le coup est ignore. */
        boolean immune(DamageSource s) { return false; }
        /** Clic droit d'un joueur ; vrai si la creature a repondu. */
        boolean use(ServerPlayer p, ItemStack s) { return false; }
        /** vrai = la creature ne meurt pas tout de suite. */
        boolean refuse(DamageSource s) { return false; }
        void dead(DamageSource s) {}

        final void tick(Mob m) {
            b = m; l = (ServerLevel) m.level();
            if (life++ == 0) first();
            if (cd > 0) cd--;
            if (cd2 > 0) cd2--;
            if (act == 0) {
                if (attack(b) != 0) data(0);
                if (gap > 0) gap--;
                idle();
                // l'IA MCreator amene la creature jusqu'a sa cible, mais s'arrete parfois juste hors de portee
                if (act == 0 && gap == 0 && reach() > 0) { LivingEntity e = target(); if (e != null && near(e, reach()) && sees(e)) melee(e);
                    else if (e != null && b.getNavigation().isDone() && dist(e) < 5 && Math.abs(e.getY() - b.getY()) < 1.5) b.getMoveControl().setWantedPosition(e.getX(), e.getY(), e.getZ(), 1); }
                return;
            }
            t++;
            if (rooted(act)) {
                b.getNavigation().stop();
                b.setDeltaMovement(b.getDeltaMovement().multiply(0.4, 1, 0.4));
            }
            run(act, t);
            if (act != 0 && t >= length(act)) end();
        }
        void data(int v) { b.getEntityData().set(DATA.get(b.getClass()), v); }
        void begin(int a) { act = a; t = 0; hit.clear(); data(a); }
        void end() { int a = act; act = 0; data(0); gap = a == 1 ? rest() : 4; done(a); }
        boolean ready() { return act == 0 && gap == 0; }
        void melee(LivingEntity e) { if (ready()) { victim = e; begin(1); } }
        LivingEntity target() { LivingEntity e = b.getTarget(); return e != null && prey(e) ? e : null; }
        double dist(Entity e) { return b.position().distanceTo(e.position()); }
        void face(Entity e, float step) {
            float yaw = (float) (Mth.atan2(e.getZ() - b.getZ(), e.getX() - b.getX()) * 180 / Math.PI) - 90;
            float y = Mth.approachDegrees(b.getYRot(), yaw, step);
            b.setYRot(y); b.yBodyRot = y; b.yHeadRot = y;
        }
        Vec3 fwd() { return UraniumBosses.dir(b.yBodyRot); }
        Vec3 at(double f, double r, double u) { return UraniumBosses.local(b.position(), b.yBodyRot, f, r, u); }
        boolean near(LivingEntity e, double reach) { return e != null && prey(e) && b.getBoundingBox().inflate(reach, reach * 0.6, reach).intersects(e.getBoundingBox()); }
        /** Frappe tout ce que la creature vise dans un cercle devant elle. */
        void smash(Vec3 c, double r, float dmg, double push, double lift, double dose) {
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(c.x - r, c.y - 1.2, c.z - r, c.x + r, c.y + 2.4, c.z + r))) {
                if (e == b || !foe(e) || !prey(e) || hit.contains(e) || !(e instanceof Player) && e != b.getTarget()) continue;
                if (flat(e.position().subtract(c)).length() > r + e.getBbWidth() / 2) continue;
                hit.add(e);
                strike(b, e, dmg, unit(flat(e.position().subtract(b.position()))).scale(push).add(0, lift, 0), dose);
            }
        }
        boolean sees(Entity e) { return b.getSensing().hasLineOfSight(e); }
    }

    // ------------------------------------------------------------------ 1. chien isotope : meute, bond, hurlement
    static final class Hound extends Brain {
        double reach() { return 0.8; }
        static final float BITE = 5, POUNCE = 6;
        boolean called;
        int length(int a) { return a == 1 ? 16 : a == 2 ? 38 : 30; }
        boolean rooted(int a) { return a == 2 || a == 3 && t < 10; }
        void idle() {
            LivingEntity e = target();
            if (e == null) { called = false; return; }
            if (!ready()) return;
            double d = dist(e);
            if (!called && d > 5) {
                called = true;
                if (cd2 == 0) { begin(2); return; }
            }
            if (cd == 0 && d > 3.5 && d < 9 && b.onGround() && sees(e)) { victim = e; begin(3); }
        }
        void run(int a, int t) {
            if (a == 1) {
                if (t < 7 && victim != null) face(victim, 25);
                if (t == 7) {
                    snd(b, "entity.fox.bite", 1, 0.7f);
                    if (near(victim, 1.0)) strike(b, victim, BITE, fwd().scale(0.25).add(0, 0.12, 0), 10);
                }
            } else if (a == 2) {
                if (t == 8) { snd(b, "entity.hoglin.angry", 1.2f, 1.5f); snd(b, "entity.fox.screech", 1.6f, 0.5f); UraniumBosses.fx(l, UraniumBosses.RING, b.position().add(0, 0.1, 0), 0.8, 7, 0.6, 14, GREEN); }
                if (t == 12) for (IsotopeHoundEntity h : l.getEntitiesOfClass(IsotopeHoundEntity.class, b.getBoundingBox().inflate(24))) {
                    h.addEffect(new MobEffectInstance(MobEffects.SPEED, 160, 0, false, false));
                    if (h.getTarget() == null && target() != null) h.setTarget(target());
                    Brain k = BRAINS.get(h);
                    if (k instanceof Hound o) { o.called = true; o.cd2 = 400; }
                }
            } else {
                if (t < 10 && victim != null) face(victim, 30);
                if (t == 2) snd(b, "entity.hoglin.ambient", 0.9f, 1.7f);
                if (t == 10 && victim != null) {
                    Vec3 d = victim.position().subtract(b.position());
                    double k = Mth.clamp(flat(d).length() * 0.145, 0.5, 1.15);
                    b.setDeltaMovement(unit(flat(d)).scale(k).add(0, 0.40 + Mth.clamp(d.y * 0.08, 0, 0.25), 0));
                    b.hurtMarked = true;
                    snd(b, "entity.fox.aggro", 1, 0.6f);
                }
                if (t > 10 && t < 23 && hit.isEmpty() && near(victim, 0.45)) { hit.add(victim); strike(b, victim, POUNCE, fwd().scale(0.55).add(0, 0.2, 0), 18); snd(b, "entity.fox.bite", 1, 0.6f); }
            }
        }
        void done(int a) { if (a == 3) cd = 70 + RND.nextInt(50); if (a == 2) cd2 = 400; }
    }

    // ------------------------------------------------------------------ 2. cafard : survit a son premier coup mortel, sans tete
    static final class Roach extends Brain {
        double reach() { return 0.6; }
        static final float BITE = 3, BUMP = 2;
        boolean lost;
        int length(int a) { return a == 1 ? 12 : 100; }
        boolean rooted(int a) { return false; }
        void first() { if (attack(b) == 2) { lost = true; begin(2); } }
        void run(int a, int t) {
            if (a == 1) {
                if (t == 6 && near(victim, 0.8)) { strike(b, victim, BITE, fwd().scale(0.1), 4); snd(b, "entity.silverfish.step", 1, 1.6f); }
                return;
            }
            b.setTarget(null);
            if (t % 7 == 1) {
                double g = RND.nextDouble() * Math.PI * 2;
                b.getNavigation().moveTo(b.getX() + Math.cos(g) * 5, b.getY(), b.getZ() + Math.sin(g) * 5, 1.7);
            }
            if (t % 5 == 0) UraniumBosses.parts(l, UraniumBosses.dust(0xFFB43C, 0.8f), b.position().add(0, 0.4, 0).add(fwd().scale(0.35)), 2, 0.05, 0);
            for (ServerPlayer p : players(l, b.position(), 2)) if (!hit.contains(p) && near(p, 0.15)) { hit.add(p); strike(b, p, BUMP, fwd().scale(0.2), 12); }
        }
        boolean refuse(DamageSource s) {
            if (lost || b == null || s.is(DamageTypeTags.IS_FIRE) || s.is(DamageTypeTags.IS_EXPLOSION) || s.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || RND.nextInt(5) < 2) return false;
            lost = true;
            begin(2);
            UraniumBosses.parts(l, UraniumBosses.dust(0xFFB43C, 1.2f), b.position().add(0, 0.4, 0), 10, 0.15, 0.02);
            snd(b, "entity.turtle.egg_break", 1, 0.8f);
            return true;
        }
        void done(int a) { if (a == 2) { LivingEntity k = b.getLastHurtByMob(); striking = true; b.hurtServer(l, k instanceof Player p ? l.damageSources().playerAttack(p) : l.damageSources().generic(), 1000); striking = false; } }
    }

    // ------------------------------------------------------------------ 3. crabe-baril : se fait passer pour un vieux fut
    static final class Crab extends Brain {
        double reach() { return 1.2; }
        static final float SNAP = 7, BURST = 7;
        boolean ambush; float taken;
        int length(int a) { return a == 1 ? 20 : a == 2 ? (ambush ? 1000000 : 70) : 20; }
        void first() { if (attack(b) == 2 || RND.nextInt(5) < 3) { ambush = true; begin(2); } }
        void wake() { ambush = false; data(0); act = 0; begin(3); }
        void run(int a, int t) {
            if (a == 1) {
                if (t < 9 && victim != null) face(victim, 20);
                if (t == 6) snd(b, "block.vault.open_shutter", 0.9f, 1.4f);
                if (t == 10) {
                    snd(b, "block.anvil.place", 0.35f, 1.8f);
                    if (near(victim, 1.5) && strike(b, victim, SNAP, fwd().scale(0.15), 12)) victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 2));
                }
            } else if (a == 2) {
                b.setTarget(null);
                b.setDeltaMovement(0, b.getDeltaMovement().y, 0);
                if (ambush) {
                    if (t % 5 == 0) for (ServerPlayer p : players(l, b.position(), 3.2)) if (sees(p)) { victim = p; wake(); return; }
                    if (t % 40 == 0) UraniumBosses.parts(l, UraniumBosses.dust(GREEN, 0.8f), b.position().add(0, 0.2, 0), 2, 0.4, 0);
                } else {
                    if (t == 8) { snd(b, "block.anvil.land", 0.4f, 0.8f); POOLS.add(new Pool(l, b.position(), 2.6, 70, 8, 0, GREEN, b)); }
                    if (t % 20 == 0) b.heal(1);
                }
            } else {
                if (t == 1) snd(b, "block.barrel.open", 1.2f, 0.7f);
                if (t == 4) UraniumBosses.fx(l, UraniumBosses.RING, b.position().add(0, 0.1, 0), 0.4, 3, 0.6, 8, GREEN);
                if (t == 7) { smash(b.position(), 2.7, BURST, 0.7, 0.3, 25); snd(b, "block.anvil.land", 0.5f, 1.3f); if (victim != null && prey(victim)) b.setTarget(victim); }
            }
        }
        float hurt(DamageSource s, float amount) {
            if (act == 2) {
                if (ambush) { if (s.getEntity() instanceof LivingEntity e && prey(e)) victim = e; wake(); return amount * 0.5f; }
                snd(b, "block.anvil.hit", 0.6f, 1.6f);
                return amount * 0.15f;
            }
            taken += amount;
            if (taken >= 11 && cd == 0 && act != 3) { taken = 0; if (s.getEntity() instanceof LivingEntity e) victim = e; cd = 260; act = 0; begin(2); }
            return amount;
        }
        void done(int a) { if (a == 2) begin(3); }
    }

    // ------------------------------------------------------------------ 4. liquidateur perdu : son compteur Geiger s'affole quand il approche
    static final class Liquidator extends Brain {
        double reach() { return 1.0; }
        static final float SHOVEL = 6;
        int click;
        int length(int a) { return a == 1 ? 24 : 36; }
        void idle() {
            geiger();
            LivingEntity e = target();
            if (e != null && ready() && cd == 0 && dist(e) < 5 && sees(e) && RND.nextInt(20) == 0) { victim = e; begin(2); }
        }
        void geiger() {
            if (--click > 0) return;
            ServerPlayer p = null; double d = 26;
            for (ServerPlayer q : players(l, b.position(), 26)) if (dist(q) < d) { d = dist(q); p = q; }
            click = p == null ? 40 : (int) Mth.clamp(d * 1.5 + RND.nextInt(4) - 2, 2, 40);
            if (p != null) l.playSound(null, b.blockPosition(), SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.HOSTILE, 0.9f, 1.75f + RND.nextFloat() * 0.25f);
        }
        void run(int a, int t) {
            geiger();
            if (a == 1) {
                if (t < 10 && victim != null) face(victim, 18);
                if (t == 10) snd(b, "entity.player.attack.sweep", 0.9f, 0.6f);
                if (t == 11 || t == 13) smash(at(1.2, 0, 0), 1.7, SHOVEL, 0.45, 0.15, 8);
            } else {
                if (victim != null) face(victim, 6);
                if (t == 6) snd(b, "entity.breeze.inhale", 1, 0.6f);
                if (t > 8 && t < 29) {
                    Vec3 m = at(0.6, 0, 1.6), d = fwd();
                    for (int i = 0; i < 3; i++) UraniumVfx.puffs(l, UraniumBosses.dust(TOXIC, 1.8f), m.x + d.x * i, m.y - 0.12 * i, m.z + d.z * i, 2, 0.15 + 0.16 * i, 0.12 + 0.12 * i, 0.15 + 0.16 * i, 0);
                    if (t % 5 == 0) for (ServerPlayer p : players(l, b.position(), 4.6)) {
                        if (unit(flat(p.position().subtract(b.position()))).dot(d) < 0.55 || !sees(p)) continue;
                        irradiate(p, 12);
                        if (UraniumRadiation.suitPieces(p) < 1) p.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
                    }
                    if (t % 8 == 0) snd(b, "block.lava.extinguish", 0.6f, 1.6f);
                }
            }
        }
        void done(int a) { if (a == 2) cd = 160; }
        void dead(DamageSource s) {
            POOLS.add(new Pool(l, b.position(), 3, 90, 8, 0, TOXIC, b));
            snd(b, "block.lava.extinguish", 1, 0.8f);
            UraniumBosses.parts(l, UraniumBosses.dust(TOXIC, 2.4f), b.position().add(0, 1.2, 0), 18, 0.5, 0.05);
        }
    }

    // ------------------------------------------------------------------ vol commun
    static abstract class Flyer extends Brain {
        void steer(Vec3 want, double speed, double grip) {
            Vec3 v = b.getDeltaMovement().lerp(want.scale(speed), grip);
            b.getNavigation().stop();
            b.setDeltaMovement(v);
            if (flat(v).length() > 0.03) {
                float yaw = (float) (Mth.atan2(v.z, v.x) * 180 / Math.PI) - 90;
                float y = Mth.approachDegrees(b.getYRot(), yaw, 12);
                b.setYRot(y); b.yBodyRot = y; b.yHeadRot = y;
            }
        }
        double over(double max) {
            HitResult h = l.clip(new ClipContext(b.position(), b.position().add(0, -max, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, net.minecraft.world.phys.shapes.CollisionContext.empty()));
            return h.getType() == HitResult.Type.MISS ? max : b.getY() - h.getLocation().y;
        }
        boolean rooted(int a) { return false; }
    }

    // ------------------------------------------------------------------ 5. vautour a deux tetes : tourne, puis plonge
    static final class Vulture extends Flyer {
        static final float DIVE = 5, PECK = 2.5f;
        double ang = RND.nextDouble() * 6.28, turn = RND.nextBoolean() ? 1 : -1; int wait = 60; Vec3 roam = Vec3.ZERO;
        int length(int a) { return a == 1 ? 18 : 40; }
        void idle() {
            LivingEntity e = target();
            if (life % 24 == 0) snd(b, "entity.phantom.flap", 0.5f, 1.1f);
            if (e == null) {
                if (life % 90 == 1) roam = new Vec3(RND.nextDouble() - 0.5, 0, RND.nextDouble() - 0.5);
                double h = over(16);
                steer(unit(roam).add(0, h < 6 ? 0.9 : h > 11 ? -0.5 : 0, 0), 0.24, 0.06);
                if (b.horizontalCollision) roam = roam.scale(-1);
                return;
            }
            ang += 0.055 * turn;
            Vec3 goal = e.position().add(Math.cos(ang) * 7, 6, Math.sin(ang) * 7), d = goal.subtract(b.position());
            steer(unit(d), Math.min(0.46, 0.12 + d.length() * 0.08), 0.14);
            if (--wait <= 0 && ready() && sees(e) && b.getY() > e.getY() + 2.5) { victim = e; begin(2); snd(b, "entity.phantom.swoop", 1.2f, 1.2f); snd(b, "entity.parrot.imitate.phantom", 1.2f, 0.7f); }
        }
        void run(int a, int t) {
            if (victim == null || !prey(victim)) { end(); return; }
            Vec3 d = victim.position().add(0, victim.getBbHeight() * 0.6, 0).subtract(b.position().add(0, 0.5, 0));
            if (a == 1) {
                steer(unit(d), 0.08, 0.3);
                face(victim, 30);
                if ((t == 7 || t == 12) && near(victim, 1.1)) { victim.invulnerableTime = 0; strike(b, victim, PECK, unit(flat(d)).scale(0.1), 5); snd(b, "entity.phantom.bite", 0.9f, 1.2f); }
                return;
            }
            if (t > 6 && hit.isEmpty()) {
                steer(unit(d), 0.72, 0.35);
                if (near(victim, 0.35)) { hit.add(victim); strike(b, victim, DIVE, unit(flat(b.getDeltaMovement())).scale(0.5).add(0, 0.15, 0), 8); snd(b, "entity.phantom.bite", 1, 0.8f); if (RND.nextInt(3) == 0) { act = 0; data(0); begin(1); return; } this.t = 40; }
                else if (b.horizontalCollision || b.onGround()) this.t = 40;
            } else steer(unit(d), 0.1, 0.2);
        }
        void done(int a) { wait = 60 + RND.nextInt(60); turn = RND.nextBoolean() ? 1 : -1; b.setDeltaMovement(b.getDeltaMovement().multiply(0.5, 0, 0.5).add(0, 0.35, 0)); }
    }

    // ------------------------------------------------------------------ 6. pied d'elephant : corium vivant, lent, brulant
    static final class Foot extends Brain {
        int rest() { return 30; }
        double reach() { return 1.5; }
        static final float SLAM = 10, LOB = 6; static final double AURA = 4.5;
        Vec3 aim = Vec3.ZERO, last = Vec3.ZERO;
        int length(int a) { return a == 1 ? 40 : 30; }
        boolean cold() { return b.isInWaterOrRain(); }
        void idle() {
            aura();
            LivingEntity e = target();
            if (e != null && ready() && cd == 0 && dist(e) > 4.5 && dist(e) < 15 && sees(e)) { victim = e; begin(2); }
        }
        void aura() {
            if (life % 10 == 0) for (ServerPlayer p : players(l, b.position(), AURA)) if (sees(p)) irradiate(p, 5 * (1 - dist(p) / (AURA + 1)));
            if (life % 6 == 0) UraniumBosses.parts(l, cold() ? ParticleTypes.LARGE_SMOKE : ParticleTypes.LAVA, b.position().add((RND.nextDouble() - 0.5) * 1.6, 0.6 + RND.nextDouble(), (RND.nextDouble() - 0.5) * 1.6), 1, 0.1, 0.01);
            if (cold()) { b.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 20, 1, false, false)); if (life % 20 == 0) snd(b, "block.lava.extinguish", 0.5f, 1.2f); }
            else if (life % 24 == 0 && b.onGround() && b.position().distanceTo(last) > 0.8) { last = b.position(); POOLS.add(new Pool(l, last, 1.3, 70, 3, 1, ORANGE, b)); }
        }
        void run(int a, int t) {
            aura();
            if (a == 1) {
                if (t < 14 && victim != null) face(victim, 8);
                if (t == 2) { snd(b, "entity.ravager.ambient", 1, 0.5f); }
                if (t == 6) UraniumBosses.fx(l, UraniumBosses.CIRCLE, at(1.4, 0, 0.06), 3.1, 0, 0, 12, ORANGE);
                if (t == 18) {
                    Vec3 c = at(1.4, 0, 0);
                    smash(c, 3.1, SLAM, 0.8, 0.4, 30);
                    UraniumBosses.rocks(l, c, 2.4, 7, 14, RND);
                    UraniumBosses.parts(l, ParticleTypes.LAVA, c.add(0, 0.3, 0), 16, 1.0, 0.1);
                    UraniumBosses.fx(l, UraniumBosses.SHAKE, c, 0.5, 0, 0, 8, 0);
                    snd(b, "entity.generic.explode", 0.7f, 0.8f); snd(b, "entity.iron_golem.damage", 1, 0.5f);
                }
            } else {
                if (t < 14 && victim != null) face(victim, 10);
                if (t == 4) snd(b, "entity.magma_cube.squish", 1.4f, 0.5f);
                if (t == 12 && victim != null) { aim = victim.position().add(flat(victim.getDeltaMovement()).scale(12)); aim = new Vec3(aim.x, UraniumBosses.ground(l, aim.x, victim.getY(), aim.z), aim.z); UraniumBosses.fx(l, UraniumBosses.CIRCLE, aim.add(0, 0.06, 0), 2.2, 0, 0, 24, ORANGE); }
                if (t == 16) {
                    Vec3 m = at(1.0, 0, 1.7), d = aim.subtract(m); int n = 20; double g = 0.05;
                    SHOTS.add(new Shot(l, b, m, new Vec3(d.x / n, d.y / n + g * (n - 1) / 2.0, d.z / n), g, ORANGE, true));
                    snd(b, "entity.blaze.shoot", 1, 0.5f);
                }
            }
        }
        void done(int a) { cd = a == 2 ? 90 + RND.nextInt(50) : Math.max(cd, 30); }
        float hurt(DamageSource s, float amount) { return cold() ? amount * 1.6f : amount; }
        void dead(DamageSource s) {
            POOLS.add(new Pool(l, b.position(), 2.4, 120, 4, 2, ORANGE, b));
            UraniumBosses.parts(l, ParticleTypes.LAVA, b.position().add(0, 0.8, 0), 30, 0.7, 0.2);
            UraniumBosses.parts(l, ParticleTypes.LARGE_SMOKE, b.position().add(0, 0.8, 0), 20, 0.7, 0.02);
            snd(b, "block.lava.extinguish", 1.2f, 0.5f);
            vanish(b, 3);
        }
    }

    static void vanish(Mob m, int ticks) { UraniumBosses.later(ticks, () -> { if (!m.isRemoved()) m.discard(); }); }

    // ------------------------------------------------------------------ 7. meduse Tcherenkov : paisible, sauf si on la touche
    static final class Jelly extends Flyer {
        static final float STING = 2;
        Vec3 roam = Vec3.ZERO; double want = 3 + RND.nextDouble() * 3; int flee;
        int length(int a) { return 24; }
        void idle() { drift(); }
        void drift() {
            if (life % 160 == 1) { roam = new Vec3(RND.nextDouble() - 0.5, 0, RND.nextDouble() - 0.5); want = 2.5 + RND.nextDouble() * 4; }
            if (b.horizontalCollision) roam = roam.scale(-1);
            double h = over(12), puff = Math.max(0, Math.sin(life * 2 * Math.PI / 50));
            if (flee > 0) { flee--; steer(new Vec3(unit(roam).x * 0.6, 1, unit(roam).z * 0.6), 0.32, 0.12); return; }
            steer(unit(roam).scale(0.5).add(0, h < want ? 0.5 + puff : h > want + 1.5 ? -0.55 : 0.1 * puff, 0), 0.09, 0.1);
            if (life % 5 == 0 && cd == 0) for (ServerPlayer p : players(l, b.position(), 3)) if (near(p, 0.3)) { cd = 20; strike(b, p, STING, unit(flat(p.position().subtract(b.position()))).scale(0.3), 10); snd(b, "entity.guardian.attack", 0.4f, 2f); }
            if (life % 30 == 0) UraniumBosses.parts(l, UraniumBosses.dust(BLUE, 0.9f), b.position().add(0, 0.4, 0), 2, 0.4, 0);
            if (life % 220 == 0) snd(b, "block.amethyst_block.chime", 1.2f, 0.7f + RND.nextFloat() * 0.5f);
        }
        void run(int a, int t) {
            drift();
            if (t == 9) {
                Vec3 c = b.position().add(0, 0.9, 0);
                UraniumBosses.fx(l, UraniumBosses.SPHERE, c, 0.6, 7, 0, 14, BLUE);
                snd(b, "block.beacon.activate", 1.2f, 1.9f);
                for (ServerPlayer p : players(l, c, 7)) if (sees(p)) { irradiate(p, 20); p.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 50, 0)); }
                flee = 45; roam = new Vec3(RND.nextDouble() - 0.5, 0, RND.nextDouble() - 0.5);
            }
        }
        float hurt(DamageSource s, float amount) { if (act == 0 && cd2 == 0) { cd2 = 120; begin(1); } return amount; }
        void dead(DamageSource s) { UraniumBosses.parts(l, UraniumBosses.dust(BLUE, 2f), b.position().add(0, 0.7, 0), 24, 0.5, 0.05); snd(b, "block.amethyst_cluster.break", 1, 0.7f); vanish(b, 6); }
    }

    // ------------------------------------------------------------------ 8. radshroom : mange la radiation (comme le vrai champignon de Tchernobyl)
    static final class Shroom extends Brain {
        static final double SOAK = 5;
        UUID friend; int follow; double meal;
        int length(int a) { return a == 1 ? 32 : 60; }
        void idle() {
            soak();
            if (follow > 0 && --follow % 10 == 0 && friend != null && l.getPlayerByUUID(friend) instanceof ServerPlayer p && dist(p) < 32) { if (dist(p) > 4) b.getNavigation().moveTo(p, 1.25); }
        }
        void soak() {
            if (life % 20 != 0) return;
            for (ServerPlayer p : players(l, b.position(), SOAK)) {
                if (p.getData(UraniumRadiation.DOSE) <= 0) continue;
                irradiate(p, -(friend != null && follow > 0 && p.getUUID().equals(friend) ? 9 : 5));
                Vec3 a = p.position().add(0, 1, 0), d = b.position().add(0, 0.9, 0).subtract(a);
                for (int i = 1; i < 6; i++) UraniumBosses.parts(l, UraniumBosses.dust(TEAL, 0.7f), a.add(d.scale(i / 6.0)), 1, 0.08, 0);
                b.heal(1);
            }
        }
        boolean use(ServerPlayer p, ItemStack s) {
            String id = UraniumRadiation.modPath(s); Double w = id == null ? null : UraniumRadiation.SOURCES.get(id);
            if (w == null || w < 0.3 || act == 1) return false;
            meal = w; victim = p; friend = p.getUUID(); follow = 2400;
            UraniumVfx.puffs(l, new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(s)), b.getX(), b.getY() + 0.6, b.getZ(), 8, 0.2, 0.1, 0.2, 0.05);
            if (!p.isCreative()) s.shrink(1);
            act = 0; begin(1);
            return true;
        }
        void run(int a, int t) {
            soak();
            if (victim != null) face(victim, 12);
            if (a == 1) {
                if (t % 5 == 2 && t < 27) snd(b, "entity.sniffer.eat", 0.8f, 1.6f);
                if (t == 28) {
                    snd(b, "entity.player.burp", 0.9f, 1.4f);
                    if (victim instanceof ServerPlayer p && dist(p) < 12) irradiate(p, -(60 + 40 * meal));
                    UraniumBosses.fx(l, UraniumBosses.RING, b.position().add(0, 0.1, 0), 0.4, 3.2, 0.7, 14, TEAL);
                    gift(new ItemStack(RND.nextBoolean() ? Items.RED_MUSHROOM : Items.BROWN_MUSHROOM, 1 + RND.nextInt(2)));
                    if (meal >= 3) gift(new ItemStack(Items.GLOWSTONE_DUST, 1 + RND.nextInt(3)));
                }
            } else if (t % 10 == 0) UraniumBosses.parts(l, ParticleTypes.NOTE, b.position().add(0, 1.5, 0), 1, 0.3, 0.5);
        }
        void gift(ItemStack s) { ItemEntity i = new ItemEntity(l, b.getX(), b.getY() + 0.9, b.getZ(), s); i.setDeltaMovement(fwd().scale(0.18).add(0, 0.22, 0)); i.setDefaultPickUpDelay(); l.addFreshEntity(i); }
        void done(int a) { if (a == 1) begin(2); }
    }

    // ------------------------------------------------------------------ 9. scorpion-crayon : pinces, dard, tir d'aiguilles
    static final class Scorpion extends Brain {
        double reach() { return 1.1; }
        static final float CLAWS = 7, STING = 11, NEEDLE = 5;
        Vec3 spot = Vec3.ZERO;
        int length(int a) { return a == 1 ? 24 : a == 2 ? 34 : 42; }
        void idle() {
            LivingEntity e = target();
            if (e == null || !ready() || !sees(e)) return;
            double d = dist(e);
            if (cd == 0 && d < 4.2) { victim = e; begin(2); }
            else if (cd2 == 0 && d > 5.5 && d < 17) { victim = e; begin(3); }
        }
        void run(int a, int t) {
            if (a == 1) {
                if (t < 9 && victim != null) face(victim, 16);
                if (t == 7) snd(b, "block.vault.open_shutter", 0.9f, 0.9f);
                if (t == 11) { smash(at(1.9, 0, 0), 1.9, CLAWS, 0.35, 0.1, 8); snd(b, "block.anvil.place", 0.35f, 1.3f); }
            } else if (a == 2) {
                if (t < 11 && victim != null) face(victim, 16);
                if (t == 2) snd(b, "entity.spider.ambient", 1.2f, 0.5f);
                if (t == 8) { spot = at(2.3, 0, 0.06); UraniumBosses.fx(l, UraniumBosses.CIRCLE, spot, 1.5, 0, 0, 8, RED); }
                if (t == 16) {
                    smash(spot, 1.5, STING, 0.3, 0.25, 60);
                    for (Entity e : hit) if (e instanceof LivingEntity v) v.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0));
                    UraniumBosses.parts(l, UraniumBosses.dust(RED, 1.8f), spot.add(0, 0.3, 0), 14, 0.4, 0.05);
                    snd(b, "item.trident.hit_ground", 1.2f, 0.7f);
                }
            } else {
                if (victim != null) face(victim, 9);
                if (t == 2) snd(b, "block.respawn_anchor.charge", 0.8f, 1.6f);
                if ((t == 12 || t == 20 || t == 28) && victim != null) {
                    Vec3 m = at(0.4, 0, 2.6), d = unit(victim.position().add(0, victim.getBbHeight() * 0.55, 0).add(flat(victim.getDeltaMovement()).scale(4)).subtract(m));
                    SHOTS.add(new Shot(l, b, m, d.scale(1.15), 0, RED, false));
                    snd(b, "entity.blaze.shoot", 0.8f, 1.7f);
                }
            }
        }
        void done(int a) { if (a == 2) cd = 110; if (a == 3) cd2 = 130 + RND.nextInt(40); }
    }

    // ------------------------------------------------------------------ 10. noyau instable : fission en chaine
    static final class Nucleus extends Flyer {
        static final float BLAST = 9, POP = 4, ZAP = 3; static final double RADIUS = 3.6;
        Vec3 roam = Vec3.ZERO; boolean chained;
        boolean small() { return b.getScale() < 0.9f; }
        int length(int a) { return 26; }
        void idle() {
            LivingEntity e = target();
            if (life % 100 == 1) roam = new Vec3(RND.nextDouble() - 0.5, 0, RND.nextDouble() - 0.5);
            if (life % 9 == 0) UraniumBosses.parts(l, ParticleTypes.ELECTRIC_SPARK, b.position().add(0, 0.7 * b.getScale(), 0), 1, 0.5 * b.getScale(), 0.02);
            if (life % 60 == 0) snd(b, "block.beacon.ambient", 0.7f, small() ? 2f : 1.6f);
            if (e == null) {
                if (b.horizontalCollision) roam = roam.scale(-1);
                double h = over(6);
                steer(unit(roam).add(0, h < 0.9 ? 1 : h > 2 ? -0.7 : 0, 0), 0.07, 0.1);
            } else {
                Vec3 d = e.position().add(0, 0.5, 0).subtract(b.position());
                steer(unit(d), small() ? 0.24 : 0.17, 0.12);
                if (!small() && ready() && d.length() < 2.6 && sees(e)) { begin(1); return; }
            }
            if (life % 5 == 0 && cd == 0) for (ServerPlayer p : players(l, b.position(), 3)) if (near(p, 0.1)) { cd = 20; strike(b, p, ZAP, unit(flat(p.position().subtract(b.position()))).scale(0.4).add(0, 0.1, 0), 15); snd(b, "entity.guardian.attack", 0.5f, 1.8f); }
            // demi-vie : un fragment sur deux se desintegre toutes les 5 secondes
            if (small() && life % 100 == 0 && RND.nextBoolean()) { UraniumBosses.parts(l, UraniumBosses.dust(GOLD, 1.4f), b.position().add(0, 0.4, 0), 12, 0.25, 0.05); snd(b, "block.amethyst_block.break", 0.8f, 1.8f); b.discard(); }
        }
        void run(int a, int t) {
            steer(Vec3.ZERO, 0, 0.3);
            if (t == 1) { UraniumBosses.fx(l, UraniumBosses.CIRCLE, new Vec3(b.getX(), UraniumBosses.ground(l, b.getX(), b.getY(), b.getZ()) + 0.06, b.getZ()), RADIUS, 0, 0, 25, GOLD); snd(b, "entity.creeper.primed", 1, 1.6f); }
            if (t % 6 == 0) snd(b, "block.respawn_anchor.charge", 0.7f, 1 + t * 0.035f);
            if (t < 25) return;
            Vec3 c = b.position().add(0, 0.7, 0);
            smash(b.position(), RADIUS, BLAST, 0.8, 0.35, 40);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, c, 0.5, RADIUS, 0, 12, GOLD);
            UraniumBosses.fx(l, UraniumBosses.RAYS, c, 3, 0, 0, 14, 0xFFFBE0);
            UraniumBosses.parts(l, ParticleTypes.ELECTRIC_SPARK, c, 30, 0.6, 0.5);
            snd(b, "entity.generic.explode", 0.8f, 1.5f);
            int n = 0;
            for (UnstableNucleusEntity o : l.getEntitiesOfClass(UnstableNucleusEntity.class, b.getBoundingBox().inflate(9))) {
                if (o == b || o.getScale() < 0.9f || !o.isAlive() || n >= 3 || !(brain(o) instanceof Nucleus k) || k.act != 0 || k.b == null) continue;
                n++; k.chained = true; k.begin(1);
                UraniumBosses.bolt(l, c, o.position().add(0, 0.7, 0), 10, GOLD);
            }
            split();
            b.discard();
        }
        void split() {
            for (int i = -1; i < 2; i += 2) {
                UnstableNucleusEntity f = UraniumModEntities.UNSTABLE_NUCLEUS.get().create(l, EntitySpawnReason.TRIGGERED);
                if (f == null) return;
                f.snapTo(b.getX() + 0.5 * i, b.getY() + 0.2, b.getZ(), b.getYRot(), 0);
                f.getAttribute(Attributes.SCALE).setBaseValue(0.55);
                f.getAttribute(Attributes.MAX_HEALTH).setBaseValue(8);
                f.setHealth(8);
                double g = RND.nextDouble() * 6.28;
                f.setDeltaMovement(Math.cos(g) * 0.4 * i, 0.25, Math.sin(g) * 0.4 * i);
                if (target() != null) f.setTarget(target());
                l.addFreshEntity(f);
            }
        }
        void dead(DamageSource s) {
            Vec3 c = b.position().add(0, 0.6 * b.getScale(), 0);
            UraniumBosses.parts(l, UraniumBosses.dust(GOLD, 1.6f), c, 16, 0.4, 0.05);
            if (small()) { hit.clear(); smash(b.position(), 1.6, POP, 0.3, 0.15, 10); snd(b, "entity.generic.explode", 0.4f, 1.9f); }
            else { snd(b, "block.beacon.deactivate", 1, 1.7f); if (!s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) split(); }
            vanish(b, 2);
        }
    }

    // ------------------------------------------------------------------ evenements
    @SubscribeEvent
    public static void tick(EntityTickEvent.Post e) {
        if (e.getEntity() instanceof Mob m && isWild(m) && !m.level().isClientSide() && m.isAlive() && !m.isNoAi()) brain(m).tick(m);
    }

    @SubscribeEvent
    public static void level(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        if (!POOLS.isEmpty()) for (Iterator<Pool> i = POOLS.iterator(); i.hasNext(); ) { Pool p = i.next(); if (p.l == l && !p.tick()) i.remove(); }
        if (!SHOTS.isEmpty()) { List<Shot> now = new ArrayList<>(SHOTS); for (Shot s : now) if (s.l == l && !s.tick()) SHOTS.remove(s); }
    }

    @SubscribeEvent
    public static void stopped(net.neoforged.neoforge.event.server.ServerStoppedEvent e) { POOLS.clear(); SHOTS.clear(); BRAINS.clear(); }

    /** Le coup instantane de l'IA MCreator devient une vraie attaque annoncee. Les creatures ne se blessent pas entre elles. */
    @SubscribeEvent
    public static void intercept(EntityInvulnerabilityCheckEvent e) {
        if (striking || !(e.getSource().getDirectEntity() instanceof Mob m) || !isWild(m) || m.level().isClientSide()) return;
        e.setInvulnerable(true);
        if (e.getEntity() instanceof LivingEntity t && (foe(t) || UraniumWastelandMore.guard(m)) && m.isAlive()) { Brain k = brain(m); if (k.b != null) k.melee(t); }
    }

    @SubscribeEvent
    public static void hurt(LivingIncomingDamageEvent e) {
        if (!(e.getEntity() instanceof Mob m) || !isWild(m) || m.level().isClientSide()) return;
        Brain k = brain(m);
        if (k.b == null || e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (k.immune(e.getSource())) { e.setCanceled(true); return; }
        e.setAmount(k.hurt(e.getSource(), e.getAmount()));
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void death(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof Mob m) || !isWild(m) || !(m.level() instanceof ServerLevel)) return;
        Brain k = brain(m);
        if (k.b == null) return;
        if (k.refuse(e.getSource())) { e.setCanceled(true); m.setHealth(1); return; }
        k.dead(e.getSource());
    }

    /** Les petits morceaux (noyau, slime) ne donnent rien : sinon on les cultiverait. */
    @SubscribeEvent
    public static void drops(LivingDropsEvent e) { if (isWild(e.getEntity()) && e.getEntity().getScale() < 0.9f) e.setCanceled(true); }

    @SubscribeEvent
    public static void feed(PlayerInteractEvent.EntityInteract e) {
        if (!(e.getTarget() instanceof Mob r) || !isWild(r) || !(e.getEntity() instanceof ServerPlayer p)) return;
        Brain k = brain(r);
        if (k.b != null && k.use(p, e.getItemStack())) { e.setCanceled(true); e.setCancellationResult(InteractionResult.SUCCESS); }
    }

    // ------------------------------------------------------------------ apparitions
    /**
     * Pres de la moitie de la surface de la dimension a en fait le biome « lush caves » : on y met les memes creatures que
     * dans le Sulfuric Wasteland (lues dans ce biome, donc un poids change dans MCreator compte aussi ici), a la place des zombies et creepers.
     */
    @SubscribeEvent
    public static void everywhere(LevelEvent.PotentialSpawns e) {
        if (!(e.getLevel() instanceof ServerLevel l) || !l.dimension().identifier().getPath().equals("radioactivewasteland")) return;
        MobCategory c = e.getMobCategory();
        if (c != MobCategory.MONSTER && c != MobCategory.AMBIENT && c != MobCategory.CREATURE && c != MobCategory.WATER_CREATURE) return;
        ResourceKey<Biome> home = ResourceKey.create(Registries.BIOME, Identifier.fromNamespaceAndPath(MODID, "sulfuricwasteland"));
        // les biomes du mod ont leur propre liste (element MCreator « Biome »)
        if (l.getBiome(e.getPos()).unwrapKey().map(k -> k.identifier().getNamespace().equals(MODID)).orElse(false)) return;
        Biome b = l.registryAccess().lookupOrThrow(Registries.BIOME).getValue(home);
        if (b == null) return;
        if (c == MobCategory.MONSTER) for (Weighted<MobSpawnSettings.SpawnerData> d : new ArrayList<>(e.getSpawnerDataList())) e.removeSpawnerData(d);
        for (Weighted<MobSpawnSettings.SpawnerData> d : b.getMobSettings().getMobs(c).unwrap()) e.addSpawnerData(d);
    }

    static boolean hostile(EntityType<? extends Mob> type, ServerLevelAccessor w, EntitySpawnReason reason, BlockPos pos, RandomSource r, boolean caves) {
        if (w.getDifficulty() == Difficulty.PEACEFUL) return false;
        if (EntitySpawnReason.ignoresLightRequirements(reason)) return Mob.checkMobSpawnRules(type, w, reason, pos, r);
        boolean sky = w.canSeeSky(pos);
        if (!sky && !caves) return false;
        return (Monster.isDarkEnoughToSpawn(w, pos, r) || sky && r.nextInt(DAY) == 0) && Mob.checkMobSpawnRules(type, w, reason, pos, r);
    }

    static <T extends Mob> void monster(RegisterSpawnPlacementsEvent e, EntityType<T> type, boolean caves) {
        e.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (SpawnPlacements.SpawnPredicate<T>) (t, w, reason, pos, r) -> hostile(t, w, reason, pos, r, caves), RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void spawns(RegisterSpawnPlacementsEvent e) {
        monster(e, UraniumModEntities.ISOTOPE_HOUND.get(), false);
        monster(e, UraniumModEntities.WASTE_ROACH.get(), true);
        monster(e, UraniumModEntities.DRUM_CRAB.get(), true);
        monster(e, UraniumModEntities.LOST_LIQUIDATOR.get(), true);
        monster(e, UraniumModEntities.TWIN_VULTURE.get(), false);
        monster(e, UraniumModEntities.ELEPHANT_FOOT.get(), true);
        monster(e, UraniumModEntities.ROD_SCORPION.get(), false);
        monster(e, UraniumModEntities.UNSTABLE_NUCLEUS.get(), true);
        calm(e, UraniumModEntities.CHERENKOV_JELLY.get());
        calm(e, UraniumModEntities.RADSHROOM.get());
        UraniumWastelandMore.spawns(e);
        UraniumMinibosses.spawns(e);
        UraniumAquatics.spawns(e);
    }

    static <T extends Mob> void calm(RegisterSpawnPlacementsEvent e, EntityType<T> type) {
        e.register(type, SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (SpawnPlacements.SpawnPredicate<T>) (t, w, reason, pos, r) -> EntitySpawnReason.ignoresLightRequirements(reason) || w.canSeeSky(pos), RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }

    private UraniumWasteland() {}
}
