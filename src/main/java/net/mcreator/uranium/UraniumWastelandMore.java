package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import net.mcreator.uranium.UraniumWasteland.Brain;
import net.mcreator.uranium.UraniumWasteland.Flyer;
import net.mcreator.uranium.UraniumWasteland.Pool;
import net.mcreator.uranium.UraniumWasteland.Shot;
import net.mcreator.uranium.entity.*;
import net.mcreator.uranium.init.UraniumModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

import static net.mcreator.uranium.UraniumWasteland.*;

/**
 * Trente autres creatures de la dimension nucleaire (demande de Paul du 2026-12-23) : leurs comportements.
 * Meme fonctionnement que UraniumWasteland (a lire d'abord) : l'element MCreator porte le modele, les PV, la vitesse, l'IA de base et
 * l'apparition ; ici, « run » joue l'attaque numero « a » au tick « t », et « idle » decide quand l'utiliser.
 */
public final class UraniumWastelandMore {
    static final int PURPLE = 0x8A7DFF, MINT = 0x6AFFD8, AMBER = 0xFF9A3C, AQUA = 0x5AFFEA, ACID = 0xC8FF3A, PINK = 0xFF4A8A, YELLOW = 0xFFE23A, ICE = 0x8AD8FF, VIOLET = 0xC86AFF, LEAD = 0x8AFFB0;

    static boolean guard(Entity e) { return e instanceof LeadGolemEntity; }

    static void fill() {
        wild(CesiumToadEntity.class, CesiumToadEntity.DATA_attack, Toad::new);
        wild(RadonWraithEntity.class, RadonWraithEntity.DATA_attack, Wraith::new);
        wild(BoneSeekerEntity.class, BoneSeekerEntity.DATA_attack, Bones::new);
        wild(TritiumFireflyEntity.class, TritiumFireflyEntity.DATA_attack, Firefly::new);
        wild(SunflowerSentinelEntity.class, SunflowerSentinelEntity.DATA_attack, Sunflower::new);
        wild(RedPineEntity.class, RedPineEntity.DATA_attack, Pine::new);
        wild(CoolantEelEntity.class, CoolantEelEntity.DATA_attack, Eel::new);
        wild(WormwoodBoarEntity.class, WormwoodBoarEntity.DATA_attack, Boar::new);
        wild(AshmaneEntity.class, AshmaneEntity.DATA_attack, Horse::new);
        wild(ControlSpiderEntity.class, ControlSpiderEntity.DATA_attack, Spider::new);
        wild(SlagMoleEntity.class, SlagMoleEntity.DATA_attack, Mole::new);
        wild(TrenchWormEntity.class, TrenchWormEntity.DATA_attack, Worm::new);
        wild(AshBearEntity.class, AshBearEntity.DATA_attack, Bear::new);
        wild(LampMothEntity.class, LampMothEntity.DATA_attack, Moth::new);
        wild(SumpRatEntity.class, SumpRatEntity.DATA_attack, Rat::new);
        wild(CableCentipedeEntity.class, CableCentipedeEntity.DATA_attack, Centipede::new);
        wild(SurveyDroneEntity.class, SurveyDroneEntity.DATA_attack, Drone::new);
        wild(RoofRoverEntity.class, RoofRoverEntity.DATA_attack, Rover::new);
        wild(LeadGolemEntity.class, LeadGolemEntity.DATA_attack, Golem::new);
        wild(GlassSnailEntity.class, GlassSnailEntity.DATA_attack, Snail::new);
        wild(SarcophagusTortoiseEntity.class, SarcophagusTortoiseEntity.DATA_attack, Tortoise::new);
        wild(PlasmaMosquitoEntity.class, PlasmaMosquitoEntity.DATA_attack, Mosquito::new);
        wild(SporePufferEntity.class, SporePufferEntity.DATA_attack, Puffer::new);
        wild(TripodHenEntity.class, TripodHenEntity.DATA_attack, Hen::new);
        wild(IodineGoatEntity.class, IodineGoatEntity.DATA_attack, Goat::new);
        wild(YellowcakeSlimeEntity.class, YellowcakeSlimeEntity.DATA_attack, Slime::new);
        wild(ScalpelMantisEntity.class, ScalpelMantisEntity.DATA_attack, Mantis::new);
        wild(ShardRollerEntity.class, ShardRollerEntity.DATA_attack, Shard::new);
        wild(HauntedGloveboxEntity.class, HauntedGloveboxEntity.DATA_attack, Glove::new);
        wild(TowerStriderEntity.class, TowerStriderEntity.DATA_attack, Tower::new);
    }

    /** Ou elles apparaissent : true = aussi dans les grottes. Poids et groupes : dans les elements MCreator. */
    static void spawns(RegisterSpawnPlacementsEvent e) {
        monster(e, UraniumModEntities.CESIUM_TOAD.get(), false);
        monster(e, UraniumModEntities.RADON_WRAITH.get(), true);
        monster(e, UraniumModEntities.BONE_SEEKER.get(), true);
        monster(e, UraniumModEntities.SUNFLOWER_SENTINEL.get(), false);
        monster(e, UraniumModEntities.RED_PINE.get(), false);
        monster(e, UraniumModEntities.CONTROL_SPIDER.get(), true);
        monster(e, UraniumModEntities.SLAG_MOLE.get(), true);
        monster(e, UraniumModEntities.TRENCH_WORM.get(), false);
        monster(e, UraniumModEntities.ASH_BEAR.get(), false);
        monster(e, UraniumModEntities.SUMP_RAT.get(), true);
        monster(e, UraniumModEntities.CABLE_CENTIPEDE.get(), true);
        monster(e, UraniumModEntities.SURVEY_DRONE.get(), false);
        monster(e, UraniumModEntities.ROOF_ROVER.get(), false);
        monster(e, UraniumModEntities.PLASMA_MOSQUITO.get(), false);
        monster(e, UraniumModEntities.SPORE_PUFFER.get(), true);
        monster(e, UraniumModEntities.YELLOWCAKE_SLIME.get(), true);
        monster(e, UraniumModEntities.SCALPEL_MANTIS.get(), false);
        monster(e, UraniumModEntities.SHARD_ROLLER.get(), true);
        monster(e, UraniumModEntities.HAUNTED_GLOVEBOX.get(), true);
        monster(e, UraniumModEntities.TOWER_STRIDER.get(), false);
        calm(e, UraniumModEntities.TRITIUM_FIREFLY.get());
        calm(e, UraniumModEntities.WORMWOOD_BOAR.get());
        calm(e, UraniumModEntities.ASHMANE.get());
        calm(e, UraniumModEntities.LAMP_MOTH.get());
        calm(e, UraniumModEntities.LEAD_GOLEM.get());
        calm(e, UraniumModEntities.GLASS_SNAIL.get());
        calm(e, UraniumModEntities.SARCOPHAGUS_TORTOISE.get());
        calm(e, UraniumModEntities.TRIPOD_HEN.get());
        calm(e, UraniumModEntities.IODINE_GOAT.get());
    }

    // ------------------------------------------------------------------ outils
    static void slow(LivingEntity e, int ticks, int level) { e.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, ticks, level)); }

    static void circle(Brain b, Vec3 p, double r, int ticks, int color) { UraniumBosses.fx(b.l, UraniumBosses.CIRCLE, new Vec3(p.x, p.y + 0.06, p.z), r, 0, 0, ticks, color); }

    static void ring(Brain b, double r, int color) { UraniumBosses.fx(b.l, UraniumBosses.RING, b.b.position().add(0, 0.1, 0), 0.6, r, 0.6, 14, color); }

    static void dust(Brain b, Vec3 p, int color, double size, int n, double spread) { UraniumBosses.parts(b.l, UraniumBosses.dust(color, (float) size), p, n, spread, 0.02); }

    static void dirt(Brain b, Vec3 p, int n) { UraniumBosses.parts(b.l, new BlockParticleOption(ParticleTypes.BLOCK, UraniumBosses.floor(b.l, p)), p.add(0, 0.2, 0), n, 0.5, 0.15); }

    static void pop(Brain b, ItemStack s) { ItemEntity i = new ItemEntity(b.l, b.b.getX(), b.b.getY() + 0.5, b.b.getZ(), s); i.setDefaultPickUpDelay(); b.l.addFreshEntity(i); }

    static void say(ServerPlayer p, String s) { p.sendOverlayMessage(Component.literal(s)); }

    static boolean wet(LivingEntity e) { return e.isInWater() || e.level().getFluidState(e.blockPosition()).is(net.minecraft.tags.FluidTags.WATER); }

    // ------------------------------------------------------------------ crapaud au cesium : langue, bond, et il explose dans l'eau (comme le vrai cesium)
    static final class Toad extends Brain {
        static final float TONGUE = 4, LAND = 5, BOOM = 15;
        int length(int a) { return a == 1 ? 24 : 28; }
        boolean rooted(int a) { return a == 1 || t < 10 || t > 24; }
        void idle() {
            if (wet()) return;
            LivingEntity e = target();
            if (e == null || !ready() || !sees(e)) return;
            double d = dist(e);
            if (cd == 0 && d < 7.5) { victim = e; begin(1); }
            else if (cd2 == 0 && d > 4 && d < 12 && b.onGround()) { victim = e; begin(2); }
        }
        boolean wet() {
            if (!UraniumWastelandMore.wet(b)) return false;
            Vec3 c = b.position().add(0, 0.5, 0);
            hit.clear();
            smash(b.position(), 4, BOOM, 0.9, 0.4, 30);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, c, 0.5, 4, 0, 12, 0x7DFF5A);
            UraniumBosses.parts(l, ParticleTypes.EXPLOSION, c, 3, 0.6, 0);
            snd(b, "entity.generic.explode", 1, 1.2f); snd(b, "block.lava.extinguish", 1, 1);
            b.kill(l);
            return true;
        }
        void run(int a, int t) {
            if (a == 1) {
                if (t < 9 && victim != null) face(victim, 25);
                if (t == 9) snd(b, "entity.frog.tongue", 1.4f, 0.7f);
                if (t == 11 && victim != null && prey(victim) && dist(victim) < 9 && sees(victim)) strike(b, victim, TONGUE, unit(b.position().subtract(victim.position())).scale(Math.min(1.5, dist(victim) * 0.24)).add(0, 0.25, 0), 12);
            } else {
                if (t < 10 && victim != null) face(victim, 25);
                if (t == 10 && victim != null) {
                    Vec3 d = victim.position().subtract(b.position());
                    b.setDeltaMovement(unit(flat(d)).scale(Mth.clamp(flat(d).length() * 0.105, 0.35, 1.1)).add(0, 0.62, 0));
                    b.hurtMarked = true; snd(b, "entity.frog.long_jump", 1.3f, 0.6f);
                }
                if (t > 14 && hit.isEmpty() && b.onGround()) { smash(b.position(), 1.9, LAND, 0.4, 0.2, 10); hit.add(b); dirt(this, b.position(), 14); snd(b, "entity.slime.squish", 1, 0.6f); }
            }
        }
        void done(int a) { if (a == 1) cd = 60; else cd2 = 90; }
    }

    // ------------------------------------------------------------------ spectre de radon : traverse les murs, se dissipe au grand jour
    static final class Wraith extends Flyer {
        static final float CLAW = 6;
        int length(int a) { return a == 1 ? 24 : 46; }
        void idle() {
            LivingEntity e = target();
            b.noPhysics = e != null;
            if (life % 4 == 0) dust(this, b.position().add(0, 0.8, 0), PURPLE, 1.2, 1, 0.3);
            if (life % 20 == 0 && l.isBrightOutside() && l.canSeeSky(b.blockPosition())) { UraniumBosses.parts(l, ParticleTypes.CLOUD, b.position().add(0, 1, 0), 5, 0.3, 0.03); b.hurtServer(l, l.damageSources().generic(), 1); }
            if (e == null) { double h = over(5); steer(new Vec3(Math.cos(life * 0.02), h < 0.5 ? 1 : h > 1.5 ? -1 : 0, Math.sin(life * 0.02)), 0.05, 0.1); return; }
            Vec3 d = e.position().add(0, 0.1, 0).subtract(b.position());
            steer(unit(d), 0.16, 0.1);
            if (!ready()) return;
            if (dist(e) < 2.2) { victim = e; begin(1); }
            else if (cd == 0 && dist(e) < 5.5) { victim = e; begin(2); }
        }
        void run(int a, int t) {
            steer(Vec3.ZERO, 0, 0.3);
            if (victim != null) face(victim, 12);
            if (a == 1) {
                if (t == 8) snd(b, "entity.vex.charge", 1, 0.6f);
                if (t == 14) smash(at(0.9, 0, 0), 1.9, CLAW, 0.2, 0.05, 25);
                return;
            }
            if (t == 6) { snd(b, "entity.breeze.inhale", 1.2f, 0.5f); circle(this, new Vec3(b.getX(), UraniumBosses.ground(l, b.getX(), b.getY(), b.getZ()), b.getZ()), 5.5, 34, PURPLE); }
            if (t > 9 && t < 40 && t % 5 == 0) for (ServerPlayer p : players(l, b.position(), 5.5)) {
                irradiate(p, 6); slow(p, 20, 1);
                p.setAirSupply(Math.max(-10, p.getAirSupply() - 45));
                p.setDeltaMovement(p.getDeltaMovement().add(unit(b.position().subtract(p.position())).scale(0.10))); p.hurtMarked = true;
                dust(this, p.position().add(0, 1.4, 0), PURPLE, 1.5, 4, 0.3);
            }
        }
        void done(int a) { if (a == 2) cd = 160; }
        boolean immune(DamageSource s) { return s.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL); }
        float hurt(DamageSource s, float amount) { return s.is(DamageTypeTags.IS_PROJECTILE) ? amount * 0.2f : amount; }
        void dead(DamageSource s) { dust(this, b.position().add(0, 1, 0), PURPLE, 2.4, 26, 0.5); vanish(b, 3); }
    }

    // ------------------------------------------------------------------ chercheur d'os (strontium 90) : lance ses cotes
    static final class Bones extends Brain {
        static final float CLAW = 5, RIB = 5;
        double reach() { return 0.9; }
        int length(int a) { return a == 1 ? 18 : 30; }
        void idle() { LivingEntity e = target(); if (e != null && ready() && cd == 0 && dist(e) > 4.5 && dist(e) < 15 && sees(e)) { victim = e; begin(2); } }
        void run(int a, int t) {
            if (victim != null && t < (a == 1 ? 8 : 16)) face(victim, 20);
            if (a == 1) { if (t == 10) { smash(at(1, 0, 0), 1.5, CLAW, 0.3, 0.1, 8); snd(b, "entity.player.attack.sweep", 0.7f, 1.3f); } return; }
            if (t == 6) snd(b, "entity.turtle.egg_crack", 1.2f, 0.7f);
            if (t == 18 && victim != null) {
                Vec3 m = at(0.5, 0.4, 1.7), d = victim.position().add(0, victim.getBbHeight() * 0.6, 0).add(flat(victim.getDeltaMovement()).scale(6)).subtract(m); double n = Math.max(6, d.length() / 0.85);
                SHOTS.add(new Shot(l, b, m, new Vec3(d.x / n, d.y / n + 0.03 * (n - 1) / 2, d.z / n), 0.03, MINT, false).with(RIB, 20, q -> q.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0))));
                snd(b, "entity.skeleton.shoot", 1, 0.8f);
            }
        }
        void done(int a) { if (a == 2) cd = 70; }
    }

    // ------------------------------------------------------------------ luciole au tritium : une fiole vide = vision nocturne
    static final class Firefly extends Flyer {
        Vec3 roam = Vec3.ZERO;
        int length(int a) { return 1; }
        void idle() {
            if (life % 30 == 1) roam = new Vec3(RND.nextDouble() - 0.5, (RND.nextDouble() - 0.5) * 0.6, RND.nextDouble() - 0.5);
            double h = over(8);
            steer(unit(roam).add(0, h < 1.2 ? 0.8 : h > 4 ? -0.6 : 0, 0), 0.12, 0.12);
            if (life % 12 == 0) dust(this, b.position().add(0, 0.2, 0), 0xD8FF5A, 0.7, 1, 0.05);
        }
        boolean use(ServerPlayer p, ItemStack s) {
            if (!s.is(Items.GLASS_BOTTLE)) return false;
            if (!p.isCreative()) s.shrink(1);
            p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 2400, 0));
            snd(b, "item.bottle.fill", 1, 1.4f); say(p, "§aThe tritium glow lights your way for 2 minutes");
            b.discard();
            return true;
        }
    }

    // ------------------------------------------------------------------ tournesol sentinelle : tire le jour, dort la nuit
    static final class Sunflower extends Brain {
        static final float SEED = 4;
        int length(int a) { return a == 1 ? 40 : 1000000; }
        boolean day() { return l.isBrightOutside() || l.getMaxLocalRawBrightness(b.blockPosition()) > 11; }
        void root() { b.getNavigation().stop(); b.setDeltaMovement(0, Math.min(0, b.getDeltaMovement().y), 0); }
        void idle() {
            root();
            if (!day()) { begin(2); return; }
            LivingEntity e = target();
            if (e != null) face(e, 6);
            if (e != null && ready() && cd == 0 && dist(e) < 18 && sees(e)) { victim = e; begin(1); }
        }
        void run(int a, int t) {
            root();
            if (a == 2) { b.setTarget(null); if (t % 40 == 0 && day()) end(); return; }
            if (victim != null) face(victim, 14);
            if (t >= 12 && t <= 30 && t % 6 == 0 && victim != null && prey(victim)) {
                Vec3 m = at(0.5, 0, 1.4), d = unit(victim.position().add(0, victim.getBbHeight() * 0.55, 0).add(flat(victim.getDeltaMovement()).scale(3)).subtract(m)).add((RND.nextDouble() - 0.5) * 0.06, 0, (RND.nextDouble() - 0.5) * 0.06);
                SHOTS.add(new Shot(l, b, m, d.scale(0.95), 0, 0xFFD84A, false).with(SEED, 8, null));
                snd(b, "entity.snow_golem.shoot", 0.8f, 1.4f);
            }
        }
        void done(int a) { if (a == 1) cd = 40 + RND.nextInt(20); }
        float hurt(DamageSource s, float amount) { if (act == 2) end(); return s.is(DamageTypeTags.IS_FIRE) ? amount * 2 : amount; }
    }

    // ------------------------------------------------------------------ pin rouge (la foret rouge de Tchernobyl) : balaie, et ses racines retiennent
    static final class Pine extends Brain {
        static final float SWEEP = 11, ROOT = 6;
        Vec3 spot = Vec3.ZERO;
        double reach() { return 1.6; }
        int rest() { return 22; }
        int length(int a) { return a == 1 ? 34 : 44; }
        void idle() { LivingEntity e = target(); if (e != null && ready() && cd == 0 && dist(e) > 3.5 && dist(e) < 15 && sees(e)) { victim = e; begin(2); } if (life % 30 == 0) UraniumBosses.parts(l, ParticleTypes.CRIMSON_SPORE, b.position().add(0, 2.6, 0), 4, 0.8, 0); }
        void mark() { spot = new Vec3(victim.getX(), UraniumBosses.ground(l, victim.getX(), victim.getY(), victim.getZ()), victim.getZ()); circle(this, spot, 1.5, 12, AMBER); }
        void grow() {
            for (int i = 0; i < 6; i++) { double g = i * Math.PI / 3; UraniumBosses.spike(l, spot.add(Math.cos(g) * 0.9, 0, Math.sin(g) * 0.9), Blocks.MANGROVE_ROOTS.defaultBlockState(), 0.45, 1.7, -g + Math.PI / 2, 0.45, 26, false); }
            hit.clear();
            for (ServerPlayer p : players(l, spot, 1.8)) if (strike(b, p, ROOT, new Vec3(0, 0.05, 0), 12)) slow(p, 40, 4);
            dirt(this, spot, 20); snd(b, "block.mangrove_roots.break", 1.4f, 0.6f); UraniumBosses.sound(l, spot, "entity.evoker_fangs.attack", 1, 0.6f);
        }
        void run(int a, int t) {
            if (a == 1) {
                if (t < 15 && victim != null) face(victim, 9);
                if (t == 4) snd(b, "entity.creaking.attack", 1.2f, 0.6f);
                if (t == 19) { smash(at(1.9, 0, 0), 2.6, SWEEP, 1.1, 0.3, 14); snd(b, "entity.player.attack.sweep", 1, 0.5f); dirt(this, at(2, 0, 0), 16); }
                return;
            }
            if (victim != null) face(victim, 5);
            if (t == 3) snd(b, "entity.creaking.activate", 1.4f, 0.6f);
            if (t == 17) { UraniumBosses.fx(l, UraniumBosses.SHAKE, b.position(), 0.35, 0, 0, 8, 0); snd(b, "entity.iron_golem.damage", 1, 0.5f); }
            if ((t == 14 || t == 28) && victim != null && prey(victim)) mark();
            if (t == 26 || t == 40) grow();
        }
        void done(int a) { if (a == 2) cd = 150; }
        float hurt(DamageSource s, float amount) { return s.is(DamageTypeTags.IS_FIRE) ? amount * 1.8f : amount; }
    }

    // ------------------------------------------------------------------ anguille des bassins : decharge dans l'eau
    static final class Eel extends Brain {
        static final float BITE = 5, SHOCK = 3;
        double reach() { return 0.8; }
        int length(int a) { return a == 1 ? 16 : 38; }
        boolean rooted(int a) { return false; }
        void idle() {
            LivingEntity e = target();
            if (e != null && !UraniumWastelandMore.wet(e)) { if (dist(e) > 6) b.setTarget(null); return; }
            if (e != null && b.isInWater() && dist(e) > 1.5) { Vec3 d = unit(e.position().add(0, 0.4, 0).subtract(b.position())); b.setDeltaMovement(b.getDeltaMovement().lerp(d.scale(0.30), 0.12)); face(e, 14); }
            if (e != null && ready() && cd == 0 && dist(e) < 5) { victim = e; begin(2); }
        }
        void run(int a, int t) {
            if (a == 1) { if (victim != null) face(victim, 20); if (t == 9 && near(victim, 1)) { strike(b, victim, BITE, fwd().scale(0.2), 8); snd(b, "entity.dolphin.attack", 1, 0.6f); } return; }
            if (t == 3) snd(b, "entity.guardian.attack", 1, 1.4f);
            if (t > 11 && t < 31 && t % 6 == 0) {
                Vec3 c = b.position().add(0, 0.3, 0); boolean any = false;
                for (ServerPlayer p : players(l, c, 5.5)) if (UraniumWastelandMore.wet(p)) { any = true; p.invulnerableTime = 0; strike(b, p, SHOCK, Vec3.ZERO, 6); UraniumBosses.bolt(l, c, p.position().add(0, 0.8, 0), 5, AQUA); }
                if (!any) UraniumBosses.bolt(l, c, c.add((RND.nextDouble() - 0.5) * 5, RND.nextDouble() * 1.5, (RND.nextDouble() - 0.5) * 5), 5, AQUA);
                UraniumBosses.parts(l, ParticleTypes.ELECTRIC_SPARK, c, 10, 1.2, 0.2); snd(b, "entity.guardian.hurt", 0.7f, 1.8f);
            }
        }
        void done(int a) { if (a == 2) cd = 130; }
    }

    // ------------------------------------------------------------------ charges (sanglier, chevre)
    static abstract class Charger extends Brain {
        Vec3 way = Vec3.ZERO;
        double reach() { return 0.8; }
        int length(int a) { return a == 1 ? 18 : 46; }
        boolean rooted(int a) { return a == 1; }
        abstract float horn();
        abstract float crash();
        abstract String cry();
        void idle() { LivingEntity e = target(); if (e != null && ready() && cd == 0 && dist(e) > 4 && dist(e) < 16 && b.onGround() && sees(e)) { victim = e; begin(2); } }
        void run(int a, int t) {
            if (a == 1) { if (t < 7 && victim != null) face(victim, 20); if (t == 9 && near(victim, 1)) { strike(b, victim, horn(), fwd().scale(0.6).add(0, 0.3, 0), 6); snd(b, "entity.goat.ram_impact", 1, 0.9f); } return; }
            b.getNavigation().stop();
            if (t < 15) {
                b.setDeltaMovement(0, b.getDeltaMovement().y, 0);
                if (victim != null) { face(victim, 14); way = unit(flat(victim.position().subtract(b.position()))); }
                if (t % 4 == 1) dirt(this, at(-0.8, 0, 0), 5);
                if (t == 2) { snd(b, cry(), 1.3f, 0.7f); UraniumBosses.fx(l, UraniumBosses.LINE, b.position(), b.getYRot(), 12, 0.7, 13, 0xFFFFFF); }
                return;
            }
            b.setDeltaMovement(way.x * 0.62, b.getDeltaMovement().y, way.z * 0.62);
            float y = (float) (Mth.atan2(way.z, way.x) * 180 / Math.PI) - 90; b.setYRot(y); b.yBodyRot = y; b.yHeadRot = y;
            if (t % 3 == 0) dirt(this, b.position(), 4);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, b.getBoundingBox().inflate(0.45))) if (e != b && foe(e) && prey(e) && (e instanceof Player || e == victim) && hit.add(e)) { strike(b, e, crash(), way.scale(1.1).add(0, 0.4, 0), 12); snd(b, "entity.goat.ram_impact", 1.3f, 0.7f); }
            if (b.horizontalCollision && t > 18) { slow(b, 45, 4); snd(b, "entity.goat.horn_break", 1, 0.7f); UraniumBosses.parts(l, ParticleTypes.CRIT, at(0.8, 0, 1), 10, 0.3, 0.1); this.t = 46; }
        }
        void done(int a) { if (a == 2) cd = 90 + RND.nextInt(50); }
    }

    /** Sanglier de l'absinthe (Tchernobyl = armoise) : calme, sauf si on reste trop pres. */
    static final class Boar extends Charger {
        int bother;
        float horn() { return 5; } float crash() { return 8; } String cry() { return "entity.hoglin.angry"; }
        void idle() {
            if (target() == null && life % 10 == 0) {
                ServerPlayer q = null; for (ServerPlayer p : players(l, b.position(), 3.5)) if (sees(p)) q = p;
                bother = q == null ? Math.max(0, bother - 1) : bother + 1;
                if (bother == 2) snd(b, "entity.hoglin.ambient", 1, 1);
                if (bother > 6) { bother = 0; b.setTarget(q); }
            }
            super.idle();
        }
    }

    /** Chevre a l'iode : un seau de son lait enleve 150 de dose. */
    static final class Goat extends Charger {
        int milk;
        float horn() { return 4; } float crash() { return 6; } String cry() { return "entity.goat.screaming.prepare_ram"; }
        void idle() { if (milk > 0) milk--; super.idle(); }
        boolean use(ServerPlayer p, ItemStack s) {
            if (!s.is(Items.BUCKET)) return false;
            if (milk > 0) { say(p, "§7This goat has no iodine milk left for now"); return true; }
            milk = 2400;
            if (!p.isCreative()) s.shrink(1);
            if (!p.getInventory().add(new ItemStack(Items.MILK_BUCKET))) p.drop(new ItemStack(Items.MILK_BUCKET), false);
            irradiate(p, -150); snd(b, "entity.goat.milk", 1, 1); say(p, "§dThe iodine protects you: -150 radiation dose");
            return true;
        }
    }

    // ------------------------------------------------------------------ criniere de cendre : cheval, son cavalier perd de la radiation
    static final class Horse extends Brain {
        int length(int a) { return 34; }
        void idle() {
            Entity r = b.getFirstPassenger();
            if (r instanceof ServerPlayer p) {
                p.resetFallDistance();
                if (life % 20 == 0) irradiate(p, -4);
                if (life % 3 == 0 && b.position().distanceToSqr(b.xo, b.yo, b.zo) > 0.01) dust(this, b.position().add(0, 0.15, 0), 0x6AB4FF, 1.3, 2, 0.35);
            }
        }
        void run(int a, int t) { if (t == 4) snd(b, "entity.horse.angry", 1, 0.8f); }
        float hurt(DamageSource s, float amount) { if (act == 0 && cd == 0 && b.getPassengers().isEmpty()) { cd = 100; begin(1); } return amount; }
    }

    // ------------------------------------------------------------------ araignee de controle : ses pattes sont des barres de controle
    static final class Spider extends Brain {
        static final float BITE = 6;
        double reach() { return 0.6; }
        int length(int a) { return a == 1 ? 24 : 32; }
        void idle() { LivingEntity e = target(); if (e != null && ready() && cd == 0 && dist(e) > 3.5 && dist(e) < 15 && sees(e)) { victim = e; begin(2); } }
        void run(int a, int t) {
            if (victim != null && t < 13) face(victim, 16);
            if (a == 1) { if (t == 6) snd(b, "entity.spider.ambient", 1, 0.6f); if (t == 14) { smash(at(0.9, 0, 0), 1.7, BITE, 0.15, 0, 14); snd(b, "entity.fox.bite", 1, 0.6f); } return; }
            if (t == 15 && victim != null) {
                Vec3 m = at(0.8, 0, 1.1), d = unit(victim.position().add(0, victim.getBbHeight() * 0.5, 0).add(flat(victim.getDeltaMovement()).scale(5)).subtract(m));
                SHOTS.add(new Shot(l, b, m, d.scale(0.8), 0, 0x7A5AFF, false).with(2, 5, q -> { slow(q, 80, 3); q.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0)); UraniumBosses.sound(l, q.position(), "block.cobweb.place", 1, 0.7f); if (q instanceof ServerPlayer p) say(p, "§5Control rod inserted: you are slowed down"); }));
                snd(b, "entity.llama.spit", 1, 0.8f);
            }
        }
        void done(int a) { if (a == 2) cd = 130; }
    }

    // ------------------------------------------------------------------ creatures qui passent sous terre
    static abstract class Digger extends Brain {
        boolean under;
        void hide(double deep) { under = true; b.noPhysics = true; b.setNoGravity(true); b.setDeltaMovement(Vec3.ZERO); b.setPos(b.getX(), b.getY() - deep, b.getZ()); }
        void show(Vec3 p) { under = false; b.noPhysics = false; b.setNoGravity(false); b.setDeltaMovement(Vec3.ZERO); b.setPos(p.x, p.y, p.z); }
        Vec3 ground(double x, double y, double z) { return new Vec3(x, UraniumBosses.ground(l, x, y, z), z); }
        boolean free(Vec3 p) { return l.noCollision(b, b.getDimensions(b.getPose()).makeBoundingBox(p).deflate(0.05)); }
        boolean immune(DamageSource s) { return under || s.is(net.minecraft.world.damagesource.DamageTypes.IN_WALL); }
        void first() { b.noPhysics = false; b.setNoGravity(false); }
    }

    /** Taupe de laitier : plonge et ressort sous les pieds. */
    static final class Mole extends Digger {
        static final float CLAW = 6, RISE = 8;
        Vec3 way = Vec3.ZERO; double top;
        double reach() { return 0.8; }
        int length(int a) { return a == 1 ? 18 : a == 2 ? 70 : 24; }
        void idle() { LivingEntity e = target(); if (e != null && ready() && cd == 0 && dist(e) > 3 && dist(e) < 18 && b.onGround() && Math.abs(e.getY() - b.getY()) < 3) { victim = e; begin(2); } }
        void run(int a, int t) {
            if (a == 1) { if (t < 8 && victim != null) face(victim, 18); if (t == 10) { smash(at(1.1, 0, 0), 1.6, CLAW, 0.3, 0.1, 8); snd(b, "entity.player.attack.sweep", 0.8f, 0.8f); } return; }
            if (a == 2) {
                if (t < 14) { if (t % 3 == 0) { dirt(this, b.position(), 10); snd(b, "block.gravel.break", 1, 0.7f); } return; }
                if (t == 14) { way = b.position(); hide(2.2); }
                if (victim == null || !prey(victim) || victim.level() != l) { surface(way); return; }
                b.setDeltaMovement(Vec3.ZERO);
                if (t < 54) {
                    Vec3 d = flat(victim.position().subtract(way)); double s = Math.min(0.42, d.length());
                    Vec3 n = way.add(unit(d).scale(s)); n = ground(n.x, way.y + 0.5, n.z);
                    if (Math.abs(n.y - way.y) < 2.1) way = n;
                    if (d.length() < 0.6 && t > 24) this.t = 54;
                }
                b.setPos(way.x, way.y - 2.2, way.z);
                if (t % 3 == 0) { dirt(this, way, 8); UraniumBosses.sound(l, way, "block.gravel.step", 1, 0.6f); }
                if (this.t == 54) circle(this, way, 2, 12, AMBER);
                if (t >= 66) surface(way);
                return;
            }
            if (t == 4) { smash(b.position(), 2.1, RISE, 0.35, 0.75, 14); dirt(this, b.position(), 40); snd(b, "entity.generic.explode", 0.5f, 1.4f); }
        }
        void surface(Vec3 p) { show(p); act = 0; begin(3); cd = 120; }
    }

    /** Ver des tranchees : cache sous le sol, jaillit a cote de sa proie. */
    static final class Worm extends Digger {
        static final float LUNGE = 8, RISE = 7, SPIT = 6; static final double DEEP = 4;
        int up; double top;
        double reach() { return 2.2; }
        int length(int a) { return a == 1 ? 28 : a == 2 ? 1000000 : 26; }
        void first() { super.first(); if (attack(b) == 2) { b.setPos(ground(b.getX(), b.getY() + DEEP + 0.6, b.getZ())); } begin(2); t = 20; }
        void still() { b.getNavigation().stop(); b.setDeltaMovement(0, Math.min(0, b.getDeltaMovement().y), 0); }
        void idle() {
            still(); up++;
            LivingEntity e = target();
            if (e != null) face(e, 6);
            if (!ready()) return;
            if (e == null ? up > 200 : up > 260 || dist(e) > 15) { begin(2); return; }
            if (e != null && cd == 0 && dist(e) > 4 && sees(e)) { victim = e; begin(4); }
        }
        void run(int a, int t) {
            if (a == 2) {
                b.setTarget(null);
                if (t < 21) { still(); if (t % 4 == 0) { dirt(this, b.position(), 14); snd(b, "block.gravel.break", 1, 0.5f); } return; }
                if (!under) { top = b.getY(); hide(DEEP); }
                b.setDeltaMovement(Vec3.ZERO);
                if (t % 20 == 0) b.heal(2);
                if (t < 70 || t % 8 != 0) return;
                for (ServerPlayer p : players(l, new Vec3(b.getX(), top, b.getZ()), 13)) {
                    if (UraniumBosses.ground(l, p.getX(), p.getY(), p.getZ()) < p.getY() - 1.5) continue;
                    double g = RND.nextDouble() * Math.PI * 2; Vec3 q = ground(p.getX() + Math.cos(g) * 1.8, p.getY() + 0.5, p.getZ() + Math.sin(g) * 1.8);
                    if (!free(q) || l.getBlockState(BlockPos.containing(q).below()).isAir()) continue;
                    victim = p; show(q); face(p, 360); up = 0; act = 0; begin(3);
                    dirt(this, q, 30); circle(this, q, 2.2, 9, ACID); return;
                }
                return;
            }
            still();
            if (a == 3) {
                if (t < 9 && t % 2 == 0) dirt(this, b.position(), 12);
                if (t == 9) { smash(b.position(), 2.3, RISE, 0.6, 0.6, 14); snd(b, "entity.ravager.roar", 1, 1.4f); UraniumBosses.rocks(l, b.position(), 1.7, 6, 20, RND); if (victim != null && prey(victim)) b.setTarget(victim); }
            } else if (a == 1) {
                if (t < 12 && victim != null) face(victim, 18);
                if (t == 6) snd(b, "entity.hoglin.angry", 1, 0.5f);
                if (t == 14) { smash(at(2.1, 0, 0), 1.8, LUNGE, 0.4, 0.2, 12); snd(b, "entity.fox.bite", 1.4f, 0.4f); dirt(this, at(2.1, 0, 0), 16); }
            } else {
                if (victim != null) face(victim, 12);
                if (t == 12 && victim != null) {
                    Vec3 m = at(0.8, 0, 3), q = victim.position().add(flat(victim.getDeltaMovement()).scale(10)), aim = ground(q.x, victim.getY() + 0.5, q.z), d = aim.subtract(m); int n = 20; double g = 0.05;
                    circle(this, aim, 2.2, 22, ACID);
                    Shot s = new Shot(l, b, m, new Vec3(d.x / n, d.y / n + g * (n - 1) / 2.0, d.z / n), g, ACID, true).with(SPIT, 16, null); s.burn = 0; s.splash = ACID; SHOTS.add(s);
                    snd(b, "entity.llama.spit", 1.4f, 0.5f);
                }
            }
        }
        void done(int a) { if (a == 4) cd = 80; }
    }

    // ------------------------------------------------------------------ ours de cendre : deux griffes, rugissement
    static final class Bear extends Brain {
        static final float PAW = 6.5f;
        double reach() { return 1.2; }
        int rest() { return 16; }
        int length(int a) { return a == 1 ? 32 : 48; }
        void idle() { LivingEntity e = target(); if (e != null && ready() && cd == 0 && dist(e) < 9 && sees(e)) { victim = e; begin(2); } }
        void run(int a, int t) {
            if (a == 1) {
                if (victim != null && t != 11 && t < 21) face(victim, 12);
                if (t == 11 || t == 22) { hit.clear(); if (victim != null) victim.invulnerableTime = 0; smash(at(1.4, 0, 0), 2, PAW, t == 22 ? 0.8 : 0.25, 0.15, 10); snd(b, "entity.player.attack.sweep", 1, 0.6f); }
                return;
            }
            if (victim != null) face(victim, 6);
            if (t == 12) { snd(b, "entity.ravager.roar", 1.5f, 0.7f); ring(this, 8, 0xFF5A3A); UraniumBosses.fx(l, UraniumBosses.SHAKE, b.position(), 0.5, 0, 0, 14, 0); for (ServerPlayer p : players(l, b.position(), 8)) { slow(p, 70, 1); p.setDeltaMovement(p.getDeltaMovement().add(unit(flat(p.position().subtract(b.position()))).scale(0.6)).add(0, 0.2, 0)); p.hurtMarked = true; } }
            if (t == 40) b.addEffect(new MobEffectInstance(MobEffects.SPEED, 140, 1, false, false));
        }
        void done(int a) { if (a == 2) cd = 300; }
    }

    // ------------------------------------------------------------------ papillon des lampes : attire par ta torche
    static final class Moth extends Flyer {
        Vec3 roam = Vec3.ZERO;
        int length(int a) { return 32; }
        static boolean light(ServerPlayer p) { for (InteractionHand h : InteractionHand.values()) if (p.getItemInHand(h).getItem() instanceof net.minecraft.world.item.BlockItem i && i.getBlock().defaultBlockState().getLightEmission() > 7) return true; return false; }
        void idle() {
            ServerPlayer q = null; if (l.isDarkOutside() || !l.canSeeSky(b.blockPosition())) for (ServerPlayer p : players(l, b.position(), 18)) if (light(p) && (q == null || dist(p) < dist(q))) q = p;
            if (life % 60 == 1) roam = new Vec3(RND.nextDouble() - 0.5, 0, RND.nextDouble() - 0.5);
            if (life % 20 == 0) snd(b, "entity.phantom.flap", 0.2f, 1.8f);
            if (q == null) { double h = over(9); steer(unit(roam).add(0, h < 2 ? 0.8 : h > 6 ? -0.6 : Math.sin(life * 0.2) * 0.5, 0), 0.13, 0.08); if (b.horizontalCollision) roam = roam.scale(-1); return; }
            double g = life * 0.09; Vec3 w = q.position().add(Math.cos(g) * 1.7, 2 + Math.sin(life * 0.25) * 0.4, Math.sin(g) * 1.7), d = w.subtract(b.position());
            steer(unit(d), Math.min(0.26, d.length() * 0.2), 0.16);
            if (cd == 0 && ready() && dist(q) < 3.2) { victim = q; begin(1); }
        }
        void run(int a, int t) {
            steer(Vec3.ZERO, 0, 0.3);
            if (t % 3 == 0 && t < 27) dust(this, b.position().add(0, -0.2, 0), YELLOW, 1.2, 6, 0.8);
            if (t == 12 || t == 24) for (ServerPlayer p : players(l, b.position(), 3.8)) { p.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 140, 0)); irradiate(p, 6); }
        }
        void done(int a) { cd = 260; }
    }

    // ------------------------------------------------------------------ rat des puisards : vole un objet et s'enfuit
    static final class Rat extends Brain {
        double reach() { return 0.6; }
        int length(int a) { return a == 1 ? 14 : 1000000; }
        boolean rooted(int a) { return false; }
        void first() { if (!b.getMainHandItem().isEmpty()) begin(2); }
        void run(int a, int t) {
            if (a == 1) {
                if (victim != null) face(victim, 25);
                if (t == 8 && near(victim, 0.9) && strike(b, victim, 2, Vec3.ZERO, 3)) { snd(b, "entity.fox.bite", 0.8f, 1.5f); if (victim instanceof ServerPlayer p) steal(p); }
                return;
            }
            b.setTarget(null);
            if (t % 10 == 1) {
                ServerPlayer q = null; for (ServerPlayer p : players(l, b.position(), 16)) if (q == null || dist(p) < dist(q)) q = p;
                Vec3 d = q == null ? new Vec3(RND.nextDouble() - 0.5, 0, RND.nextDouble() - 0.5) : flat(b.position().subtract(q.position())).add((RND.nextDouble() - 0.5) * 3, 0, (RND.nextDouble() - 0.5) * 3);
                Vec3 w = b.position().add(unit(d).scale(8)); b.getNavigation().moveTo(w.x, w.y, w.z, q == null ? 0.8 : 1.35);
            }
        }
        /** Seulement dans le sac (pas la barre rapide ni l'armure), 16 objets au plus ; il les rend toujours en mourant. */
        void steal(ServerPlayer p) {
            List<Integer> l = new ArrayList<>(); for (int i = 9; i < 36; i++) if (!p.getInventory().getItem(i).isEmpty()) l.add(i);
            if (l.isEmpty()) return;
            ItemStack s = p.getInventory().getItem(l.get(RND.nextInt(l.size()))), got = s.split(Math.min(16, s.getCount()));
            b.setItemSlot(EquipmentSlot.MAINHAND, got); b.setGuaranteedDrop(EquipmentSlot.MAINHAND); b.setPersistenceRequired();
            p.inventoryMenu.broadcastChanges();
            say(p, "§cThe rat stole " + got.getCount() + " x " + got.getHoverName().getString() + "! Kill it to get it back");
            act = 0; begin(2);
        }
    }

    // ------------------------------------------------------------------ mille-pattes de cables : arc electrique en chaine
    static final class Centipede extends Brain {
        static final float BITE = 5, ARC = 5;
        double reach() { return 0.9; }
        int length(int a) { return a == 1 ? 18 : 36; }
        void idle() { LivingEntity e = target(); if (e != null && ready() && cd == 0 && dist(e) > 2.5 && dist(e) < 10 && sees(e)) { victim = e; begin(2); } if (life % 25 == 0) UraniumBosses.parts(l, ParticleTypes.ELECTRIC_SPARK, b.position().add(0, 0.4, 0), 2, 0.5, 0.05); }
        void run(int a, int t) {
            if (victim != null && t < 13) face(victim, 16);
            if (a == 1) { if (t == 10 && near(victim, 1.2)) { strike(b, victim, BITE, fwd().scale(0.2), 4); slow(victim, 12, 4); UraniumBosses.parts(l, ParticleTypes.ELECTRIC_SPARK, victim.position().add(0, 1, 0), 8, 0.3, 0.2); snd(b, "entity.guardian.attack", 0.6f, 1.9f); } return; }
            if (t == 2) snd(b, "block.respawn_anchor.charge", 0.8f, 1.9f);
            if (t < 14) UraniumBosses.parts(l, ParticleTypes.ELECTRIC_SPARK, at(1, 0, 1.3), 2, 0.15, 0.05);
            if ((t == 15 || t == 25) && victim != null && prey(victim) && dist(victim) < 11 && sees(victim)) {
                Vec3 m = at(1, 0, 1.3), q = victim.position().add(0, 1, 0);
                UraniumBosses.bolt(l, m, q, 7, 0x5AD0FF); victim.invulnerableTime = 0; strike(b, victim, ARC, Vec3.ZERO, 4); snd(b, "entity.lightning_bolt.impact", 0.6f, 1.8f);
                for (ServerPlayer p : players(l, victim.position(), 5)) if (p != victim) { UraniumBosses.bolt(l, q, p.position().add(0, 1, 0), 7, 0x5AD0FF); strike(b, p, ARC * 0.7f, Vec3.ZERO, 3); break; }
            }
        }
        void done(int a) { if (a == 2) cd = 120; }
    }

    // ------------------------------------------------------------------ drone de mesure : te scanne, puis appelle tout le monde
    static final class Drone extends Flyer {
        int lost; double ang = RND.nextDouble() * 6;
        int length(int a) { return a == 1 ? 54 : 100; }
        void idle() {
            LivingEntity e = target();
            if (life % 30 == 0) snd(b, "block.beacon.ambient", 0.5f, 2f);
            if (e == null) { ang += 0.01; double h = over(12); steer(new Vec3(Math.cos(ang), h < 5 ? 0.8 : h > 8 ? -0.6 : 0, Math.sin(ang)), 0.12, 0.08); return; }
            hoverNear(e);
            if (cd == 0 && ready() && sees(e) && dist(e) < 11) { victim = e; lost = 0; begin(1); }
        }
        void hoverNear(LivingEntity e) { ang += 0.02; Vec3 d = e.position().add(Math.cos(ang) * 5.5, 3.6, Math.sin(ang) * 5.5).subtract(b.position()); steer(unit(d), Math.min(0.32, d.length() * 0.09), 0.12); }
        void run(int a, int t) {
            if (victim == null || !prey(victim)) { end(); return; }
            if (a == 1) {
                hoverNear(victim); face(victim, 30);
                boolean ok = sees(victim) && dist(victim) < 14; lost = ok ? 0 : lost + 1;
                if (lost > 8) { snd(b, "block.note_block.bass", 1, 0.6f); cd = 80; end(); return; }
                Vec3 m = b.position().add(0, 0.5, 0), q = victim.position().add(0, 0.2 + 1.6 * (0.5 + 0.5 * Math.sin(t * 0.4)), 0);
                if (ok && t % 2 == 0) for (int i = 1; i < 9; i++) UraniumBosses.parts(l, UraniumBosses.dust(0xFF3A3A, 0.6f), m.lerp(q, i / 9.0), 1, 0, 0);
                if (t % 9 == 0) UraniumBosses.sound(l, b.position(), "block.note_block.bit", 1, 1 + t * 0.015f);
                if (t == 52) { act = 0; begin(2); }
                return;
            }
            steer(new Vec3(0, over(14) < 9 ? 1 : 0, 0), 0.25, 0.1);
            if (t % 12 == 1) { UraniumBosses.sound(l, b.position(), "block.bell.use", 2, 1.6f); UraniumBosses.fx(l, UraniumBosses.SPHERE, b.position().add(0, 0.6, 0), 0.5, 5, 0, 10, 0xFF3A3A); }
            if (t == 6) {
                victim.addEffect(new MobEffectInstance(MobEffects.GLOWING, 240, 0));
                if (victim instanceof ServerPlayer p) say(p, "§cLocated. Every hostile creature nearby is coming");
                for (Mob m : l.getEntitiesOfClass(Mob.class, b.getBoundingBox().inflate(32))) if (isWild(m) && m instanceof net.minecraft.world.entity.monster.Monster && m != b && m.getTarget() == null) m.setTarget(victim);
            }
        }
        void done(int a) { if (a == 2) cd = 700; }
    }

    // ------------------------------------------------------------------ robot du toit : pousse, fonce, puis surchauffe
    static final class Rover extends Brain {
        static final float RAM = 7, PLOW = 5;
        double reach() { return 1; }
        int rest() { return 20; }
        int length(int a) { return a == 1 ? 22 : a == 2 ? 62 : 80; }
        boolean rooted(int a) { return a != 2; }
        void idle() { LivingEntity e = target(); if (life % 12 == 0) UraniumBosses.parts(l, ParticleTypes.SMOKE, at(-0.6, 0.4, 1.4), 1, 0.05, 0.02); if (e != null && ready() && cd == 0 && dist(e) > 3.5 && dist(e) < 16 && sees(e)) { victim = e; begin(2); } }
        void run(int a, int t) {
            if (a == 1) { if (t < 9 && victim != null) face(victim, 8); if (t == 12) { smash(at(1.7, 0, 0), 1.8, RAM, 1.5, 0.35, 5); snd(b, "block.anvil.land", 0.6f, 0.8f); } return; }
            if (a == 2) {
                b.getNavigation().stop();
                if (t < 14) { if (victim != null) face(victim, 12); b.setDeltaMovement(0, b.getDeltaMovement().y, 0); if (t == 2) snd(b, "entity.minecart.riding", 0.7f, 0.6f); if (t % 6 == 1) snd(b, "block.note_block.bit", 1, 0.7f); return; }
                if (victim != null && prey(victim)) face(victim, 3.2f);
                Vec3 d = fwd(); b.setDeltaMovement(d.x * 0.46, b.getDeltaMovement().y, d.z * 0.46);
                if (t % 3 == 0) dirt(this, at(1.4, 0, 0), 5);
                if (t % 12 == 0) hit.clear();
                smash(at(1.5, 0, 0), 1.3, PLOW, 1.1, 0.3, 4);
                return;
            }
            if (t % 5 == 0) UraniumBosses.parts(l, ParticleTypes.LARGE_SMOKE, at(-0.7, 0, 1.2), 4, 0.2, 0.03);
            if (t == 1) snd(b, "block.lava.extinguish", 1, 0.6f);
        }
        float hurt(DamageSource s, float amount) { return act == 3 ? amount * 2 : amount; }
        void done(int a) { if (a == 2) { cd = 170; begin(3); } }
    }

    // ------------------------------------------------------------------ golem de plomb : defend les joueurs et arrete une partie des rayons
    static final class Golem extends Brain {
        static final float FIST = 11;
        UUID friend; int follow;
        double reach() { return 1.2; }
        int length(int a) { return a == 1 ? 26 : 36; }
        void idle() {
            if (life % 20 == 0) for (ServerPlayer p : players(l, b.position(), 6)) irradiate(p, -2);
            if (life % 10 == 0 && (target() == null || !target().isAlive())) {
                Mob n = null; for (Mob m : l.getEntitiesOfClass(Mob.class, b.getBoundingBox().inflate(16))) if (m != b && m.isAlive() && (m.getTarget() instanceof Player || m.getTarget() == b) && m instanceof net.minecraft.world.entity.monster.Monster && !UraniumBosses.isBoss(m) && (n == null || dist(m) < dist(n))) n = m;
                b.setTarget(n);
            }
            if (target() instanceof Player) b.setTarget(null);
            if (follow > 0) { follow--; if (follow % 15 == 0 && target() == null && friend != null && l.getPlayerByUUID(friend) instanceof ServerPlayer p && dist(p) < 32 && dist(p) > 5) b.getNavigation().moveTo(p, 1.1); }
        }
        void run(int a, int t) {
            if (victim != null) face(victim, 12);
            if (a == 2) return;
            if (t == 12 && near(victim, 1.6)) { strike(b, victim, FIST, fwd().scale(0.5).add(0, 0.45, 0), 0); snd(b, "entity.iron_golem.attack", 1.2f, 0.6f); UraniumBosses.fx(l, UraniumBosses.SHAKE, b.position(), 0.2, 0, 0, 5, 0); }
        }
        boolean use(ServerPlayer p, ItemStack s) {
            if (!UraniumBosses.holds(s, "lingotdeplomb")) return false;
            if (!p.isCreative()) s.shrink(1);
            b.heal(20); friend = p.getUUID(); follow = 6000; victim = p; b.setTarget(null); snd(b, "entity.iron_golem.repair", 1, 0.8f); say(p, "§aThe lead golem follows you for 5 minutes");
            if (ready()) begin(2);
            return true;
        }
    }

    // ------------------------------------------------------------------ escargot de verre : sa coquille renvoie les projectiles
    static final class Snail extends Brain {
        int length(int a) { return 60; }
        void idle() { if (life % 14 == 0 && b.position().distanceToSqr(b.xo, b.yo, b.zo) > 1.0e-4) dust(this, b.position().add(0, 0.05, 0), 0x6AFFB4, 0.9, 1, 0.1); }
        float hurt(DamageSource s, float amount) {
            if (s.is(DamageTypeTags.IS_PROJECTILE) && s.getEntity() instanceof LivingEntity e) {
                Vec3 m = b.position().add(0, 0.6, 0); SHOTS.add(new Shot(l, b, m, unit(e.position().add(0, e.getBbHeight() * 0.6, 0).subtract(m)).scale(1.1), 0, 0x6AFFB4, false).with(Math.min(8, amount), 4, null)); snd(b, "block.amethyst_block.resonate", 1.4f, 1.4f);
                if (act == 0) begin(1);
                return 0.01f;
            }
            if (act == 1) { snd(b, "block.glass.hit", 1, 0.8f); return amount * 0.15f; }
            begin(1);
            return amount;
        }
    }

    // ------------------------------------------------------------------ tortue du sarcophage : on peut monter dessus
    static final class Tortoise extends Brain {
        static final float STOMP = 10;
        int length(int a) { return a == 1 ? 36 : 100; }
        void idle() { if (life % 9 == 0) UraniumBosses.parts(l, ParticleTypes.CAMPFIRE_COSY_SMOKE, at(-0.3, -0.35, 2.5), 1, 0.05, 0.01); }
        void run(int a, int t) {
            if (a == 2) { if (t % 10 == 0) b.heal(1); return; }
            if (t == 4) { snd(b, "entity.ravager.ambient", 1.2f, 0.5f); circle(this, at(0.6, 0, 0), 3.4, 14, YELLOW); }
            if (t == 18) { Vec3 c = at(0.6, 0, 0); smash(c, 3.4, STOMP, 0.9, 0.45, 10); UraniumBosses.rocks(l, c, 2.8, 9, 16, RND); UraniumBosses.fx(l, UraniumBosses.SHAKE, c, 0.6, 0, 0, 9, 0); snd(b, "entity.generic.explode", 0.7f, 0.7f); }
        }
        float hurt(DamageSource s, float amount) {
            if (act == 2) { snd(b, "block.anvil.hit", 0.5f, 0.7f); return amount * 0.15f; }
            if (act == 0) { if (b.getHealth() < b.getMaxHealth() * 0.4 && cd2 == 0) { cd2 = 500; begin(2); } else if (cd == 0 && s.getEntity() instanceof LivingEntity e && dist(e) < 5) { victim = e; begin(1); } }
            return amount;
        }
        void done(int a) { if (a == 1) cd = 40; }
    }

    // ------------------------------------------------------------------ moustique a plasma : s'accroche et pompe
    static final class Mosquito extends Flyer {
        static final float SIP = 1.5f;
        double ang = RND.nextDouble() * 6;
        int length(int a) { return 32; }
        void idle() {
            LivingEntity e = target();
            if (life % 26 == 0) snd(b, "entity.bee.loop_aggressive", 0.35f, 1.9f);
            if (e == null) { ang += (RND.nextDouble() - 0.4) * 0.3; double h = over(9); steer(new Vec3(Math.cos(ang), h < 2 ? 0.8 : h > 5 ? -0.6 : 0, Math.sin(ang)), 0.15, 0.12); return; }
            if (cd > 0) { ang += 0.12; Vec3 d = e.position().add(Math.cos(ang) * 4, 2.6 + Math.sin(ang * 2), Math.sin(ang) * 4).subtract(b.position()); steer(unit(d), 0.3, 0.16); return; }
            Vec3 d = e.position().add(0, 1.1, 0).subtract(b.position()); steer(unit(d), 0.34, 0.2);
            if (ready() && near(e, 0.25)) { victim = e; begin(1); }
        }
        void run(int a, int t) {
            if (victim == null || !prey(victim) || dist(victim) > 3) { end(); return; }
            Vec3 w = victim.position().add(UraniumBosses.dir(victim.yBodyRot + 140).scale(0.6)).add(0, 1.0, 0); b.setDeltaMovement(w.subtract(b.position()).scale(0.5)); face(victim, 40);
            if (t % 8 == 0 && t < 30) { victim.invulnerableTime = 0; if (strike(b, victim, SIP, Vec3.ZERO, 4)) { b.heal(2); dust(this, b.position().add(0, 0.3, 0), PINK, 1, 4, 0.1); snd(b, "entity.generic.drink", 0.5f, 1.8f); } }
        }
        float hurt(DamageSource s, float amount) { if (act == 1) end(); return amount; }
        void done(int a) { cd = 70 + RND.nextInt(50); }
    }

    // ------------------------------------------------------------------ poisson-spore : gonfle et eclate
    static final class Puffer extends Flyer {
        double ang = RND.nextDouble() * 6;
        int length(int a) { return 30; }
        void idle() {
            LivingEntity e = target();
            if (e == null) { ang += 0.02; double h = over(8); steer(new Vec3(Math.cos(ang), h < 1.5 ? 0.8 : h > 4 ? -0.6 : 0, Math.sin(ang)), 0.07, 0.08); return; }
            Vec3 d = e.position().add(0, 0.8, 0).subtract(b.position()); steer(unit(d), 0.15, 0.1);
            if (ready() && dist(e) < 2.8 && sees(e)) { victim = e; begin(1); snd(b, "entity.puffer_fish.blow_up", 1.4f, 0.7f); }
        }
        void run(int a, int t) { steer(Vec3.ZERO, 0, 0.3); if (t == 27) { burst(3.4, 110, 5); b.discard(); } }
        void burst(double r, int life, float dmg) {
            Vec3 g = new Vec3(b.getX(), UraniumBosses.ground(l, b.getX(), b.getY(), b.getZ()), b.getZ());
            hit.clear(); if (dmg > 0) smash(b.position(), r, dmg, 0.6, 0.2, 20);
            for (ServerPlayer p : players(l, b.position(), r)) if (dmg > 0) p.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 0));
            POOLS.add(new Pool(l, g, r, life, 10, 0, YELLOW, b)); dust(this, b.position().add(0, 0.5, 0), YELLOW, 2.4, 40, r * 0.4); snd(b, "entity.puffer_fish.death", 1.2f, 0.6f); snd(b, "entity.generic.explode", 0.5f, 1.7f);
        }
        void dead(DamageSource s) { burst(1.8, 50, 0); vanish(b, 2); }
    }

    // ------------------------------------------------------------------ poule tripode : pond de l'uranium brut ; les graines l'accelerent
    static final class Hen extends Brain {
        int next = 4800 + RND.nextInt(3600), fed;
        int length(int a) { return 40; }
        void idle() { if (fed > 0) fed--; if (--next <= 0 && ready() && b.onGround()) { next = 4800 + RND.nextInt(3600); begin(1); } }
        void run(int a, int t) { if (t % 9 == 0) snd(b, "entity.chicken.ambient", 1, 1.3f); if (t == 27) { pop(this, new ItemStack(UraniumBosses.item("rawuranium"))); snd(b, "entity.chicken.egg", 1, 0.8f); dust(this, b.position().add(0, 0.3, 0), GREEN, 1.2, 10, 0.25); } }
        boolean use(ServerPlayer p, ItemStack s) {
            if (!s.is(Items.WHEAT_SEEDS)) return false;
            if (fed > 0) { say(p, "§7It is not hungry yet"); return true; }
            if (!p.isCreative()) s.shrink(1);
            fed = 1200; next -= 2400; UraniumBosses.parts(l, ParticleTypes.HEART, b.position().add(0, 1, 0), 4, 0.3, 0); snd(b, "entity.parrot.eat", 1, 1);
            return true;
        }
    }

    // ------------------------------------------------------------------ slime de yellowcake : saute, ecrase, se divise en trois
    static final class Slime extends Brain {
        static final float SLAM = 6;
        double reach() { return 1; }
        int length(int a) { return 28; }
        boolean rooted(int a) { return false; }
        boolean small() { return b.getScale() < 0.9f; }
        void idle() { if (life % 20 == 0 && b.onGround() && !b.getNavigation().isDone()) { b.setDeltaMovement(b.getDeltaMovement().add(0, 0.32, 0)); snd(b, small() ? "entity.slime.squish_small" : "entity.slime.squish", 0.6f, 0.9f); } }
        void run(int a, int t) {
            b.getNavigation().stop();
            if (t < 4 && victim != null) face(victim, 40);
            if (t == 4) { Vec3 d = victim == null ? Vec3.ZERO : unit(flat(victim.position().subtract(b.position()))).scale(0.16); b.setDeltaMovement(d.x, small() ? 0.36 : 0.44, d.z); snd(b, "entity.slime.jump", 1, 0.7f); }
            if (t == 16) { double r = small() ? 1.4 : 2.4; smash(b.position(), r, small() ? 3 : SLAM, 0.5, 0.25, 8); snd(b, "entity.slime.attack", 1, 0.6f); dust(this, b.position().add(0, 0.2, 0), YELLOW, 1.8, 16, r * 0.4); if (!small()) POOLS.add(new Pool(l, b.position(), 1.6, 50, 5, 0, YELLOW, b)); }
        }
        void dead(DamageSource s) {
            if (small() || s.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
            for (int i = 0; i < 3; i++) {
                YellowcakeSlimeEntity f = UraniumModEntities.YELLOWCAKE_SLIME.get().create(l, EntitySpawnReason.TRIGGERED);
                if (f == null) return;
                double g = i * 2.1 + RND.nextDouble(); f.snapTo(b.getX() + Math.cos(g) * 0.4, b.getY() + 0.2, b.getZ() + Math.sin(g) * 0.4, b.getYRot(), 0);
                f.getAttribute(Attributes.SCALE).setBaseValue(0.5); f.getAttribute(Attributes.MAX_HEALTH).setBaseValue(8); f.setHealth(8); f.setDeltaMovement(Math.cos(g) * 0.25, 0.35, Math.sin(g) * 0.25);
                if (target() != null) f.setTarget(target());
                l.addFreshEntity(f);
            }
            vanish(b, 1);
        }
    }

    // ------------------------------------------------------------------ mante-scalpel : deux coupes, ou un trait qui te traverse
    static final class Mantis extends Brain {
        static final float CUT = 5, DASH = 8;
        Vec3 way = Vec3.ZERO;
        double reach() { return 1.1; }
        int length(int a) { return a == 1 ? 26 : 30; }
        boolean rooted(int a) { return a == 1 || t < 12 || t > 20; }
        void idle() { LivingEntity e = target(); if (e != null && ready() && cd == 0 && dist(e) > 3.5 && dist(e) < 11 && b.onGround() && sees(e)) { victim = e; begin(2); } }
        void run(int a, int t) {
            if (a == 1) { if (victim != null && t < 15) face(victim, 16); if (t == 9 || t == 16) { hit.clear(); if (victim != null) victim.invulnerableTime = 0; smash(at(1.5, 0, 0), 1.6, CUT, 0.1, 0.05, 6); snd(b, "entity.player.attack.sweep", 1, 1.6f); } return; }
            if (t < 11 && victim != null) { face(victim, 30); way = unit(flat(victim.position().subtract(b.position()))); }
            if (t == 11) { UraniumBosses.fx(l, UraniumBosses.LINE, b.position(), b.getYRot(), 9, 0.6, 6, 0x3AFFC8); snd(b, "item.trident.return", 1, 1.6f); }
            if (t == 13) { snd(b, "item.trident.riptide_1", 0.8f, 1.6f); }
            if (t > 12 && t < 20) { b.setDeltaMovement(way.x * 1.25, b.getDeltaMovement().y, way.z * 1.25); smash(b.position(), 1.5, DASH, 0.2, 0.15, 10); }
        }
        void done(int a) { if (a == 2) cd = 80; }
    }

    // ------------------------------------------------------------------ boule d'autunite : roule, rebondit, eclate en aiguilles
    static final class Shard extends Brain {
        static final float SPIKES = 5, ROLL = 5, SPLINTER = 3;
        Vec3 way = Vec3.ZERO;
        double reach() { return 0.8; }
        int length(int a) { return a == 1 ? 26 : 56; }
        boolean rooted(int a) { return a == 1; }
        void idle() { LivingEntity e = target(); if (e != null && ready() && cd == 0 && dist(e) > 3 && dist(e) < 14 && sees(e)) { victim = e; begin(2); } }
        void splinters(int n) { double o = RND.nextDouble() * 6; for (int i = 0; i < n; i++) { double g = o + Math.PI * 2 * i / n; SHOTS.add(new Shot(l, b, b.position().add(0, 0.5, 0), new Vec3(Math.cos(g) * 0.6, 0.06, Math.sin(g) * 0.6), 0.015, ACID, false).with(SPLINTER, 6, null)); } }
        void run(int a, int t) {
            if (a == 1) { if (t == 3) snd(b, "block.amethyst_block.resonate", 1, 0.7f); if (t == 11) { smash(b.position(), 2.2, SPIKES, 0.5, 0.2, 10); splinters(6); snd(b, "block.amethyst_cluster.break", 1.2f, 0.7f); } return; }
            b.getNavigation().stop();
            if (t < 12) { b.setDeltaMovement(0, b.getDeltaMovement().y, 0); if (victim != null) { face(victim, 30); way = unit(flat(victim.position().subtract(b.position()))); } if (t == 2) snd(b, "block.grindstone.use", 1, 1.4f); return; }
            Vec3 v = b.getDeltaMovement();
            if (b.horizontalCollision) { if (Math.abs(v.x) < 0.1) way = new Vec3(-way.x, 0, way.z); if (Math.abs(v.z) < 0.1) way = new Vec3(way.x, 0, -way.z); snd(b, "block.amethyst_block.hit", 1, 0.8f); }
            b.setDeltaMovement(way.x * 0.55, v.y, way.z * 0.55);
            if (t % 14 == 0) hit.clear();
            smash(b.position(), 1, ROLL, 0.6, 0.25, 8);
            if (t % 3 == 0) dirt(this, b.position(), 3);
        }
        void done(int a) { if (a == 2) cd = 100; }
        void dead(DamageSource s) { splinters(5); snd(b, "block.amethyst_cluster.break", 1.2f, 0.6f); vanish(b, 5); }
    }

    // ------------------------------------------------------------------ boite a gants hantee : gifle, ou attrape et secoue
    static final class Glove extends Flyer {
        static final float SLAP = 4, CRUSH = 2;
        float taken; double ang = RND.nextDouble() * 6;
        int length(int a) { return a == 1 ? 28 : 54; }
        void idle() {
            LivingEntity e = target();
            if (life % 9 == 0) UraniumBosses.parts(l, ParticleTypes.ELECTRIC_SPARK, b.position().add(0, 0.1, 0), 1, 0.3, 0.03);
            if (e == null) { ang += 0.02; double h = over(6); steer(new Vec3(Math.cos(ang), h < 0.6 ? 0.8 : h > 1.8 ? -0.7 : 0, Math.sin(ang)), 0.07, 0.08); return; }
            Vec3 d = e.position().add(0, 0.3, 0).subtract(b.position()); if (flat(d).length() > 1.5) steer(unit(d), 0.21, 0.12); else { steer(Vec3.ZERO, 0, 0.2); face(e, 20); }
            if (!ready() || !sees(e)) return;
            if (cd == 0 && dist(e) < 2.8) { victim = e; begin(2); } else if (dist(e) < 2.4) { victim = e; begin(1); }
        }
        void run(int a, int t) {
            steer(Vec3.ZERO, 0, 0.35);
            if (victim == null || !prey(victim)) { end(); return; }
            face(victim, 18);
            if (a == 1) { if (t == 9 || t == 18) { hit.clear(); victim.invulnerableTime = 0; Vec3 side = UraniumBosses.dir(b.yBodyRot + (t == 9 ? 90 : -90)); if (near(victim, 1.5)) { strike(b, victim, SLAP, side.scale(0.5).add(0, 0.12, 0), 5); snd(b, "entity.slime.attack", 1, 1.5f); } } return; }
            if (t == 5) snd(b, "entity.zombie_villager.ambient", 0.8f, 0.5f);
            if (t == 14) { taken = 0; if (!near(victim, 1.6)) { cd = 80; end(); return; } snd(b, "entity.slime.squish", 1.2f, 0.5f); if (victim instanceof ServerPlayer p) say(p, "§eHit the glovebox to break free!"); }
            if (t > 14 && t < 44) {
                Vec3 w = at(1.35, 0, 0.35), d = w.subtract(victim.position()); victim.setDeltaMovement(d.scale(0.4)); victim.hurtMarked = true; victim.resetFallDistance();
                if (t % 8 == 0) { victim.invulnerableTime = 0; strike(b, victim, CRUSH, Vec3.ZERO, 5); }
                if (taken >= 5) { snd(b, "block.glass.break", 1, 1.2f); end(); }
            }
        }
        float hurt(DamageSource s, float amount) { taken += amount; return amount; }
        void done(int a) { if (a == 2) cd = Math.max(cd, 180); }
    }

    // ------------------------------------------------------------------ tour en marche : la plus grosse creature de la dimension
    static final class Tower extends Brain {
        static final float STOMP = 14, STEAM = 3;
        double reach() { return 2; }
        int rest() { return 26; }
        int length(int a) { return a == 1 ? 40 : 66; }
        void idle() {
            LivingEntity e = target();
            if (life % 5 == 0) UraniumBosses.parts(l, ParticleTypes.CAMPFIRE_COSY_SMOKE, b.position().add(0, 5.4, 0), 2, 0.3, 0.02);
            if (life % 24 == 0 && b.position().distanceToSqr(b.xo, b.yo, b.zo) > 1.0e-3) { snd(b, "entity.ravager.step", 1.4f, 0.4f); UraniumBosses.fx(l, UraniumBosses.SHAKE, b.position(), 0.15, 0, 0, 5, 0); }
            if (e != null && ready() && cd == 0 && dist(e) < 7) { victim = e; begin(2); }
        }
        void run(int a, int t) {
            if (a == 1) {
                if (t < 12 && victim != null) face(victim, 5);
                if (t == 3) snd(b, "block.piston.extend", 1.4f, 0.4f);
                if (t == 9) circle(this, at(1.6, -0.4, 0), 3.4, 12, ICE);
                if (t == 21) { Vec3 c = at(1.6, -0.4, 0); smash(c, 3.4, STOMP, 1, 0.5, 12); UraniumBosses.rocks(l, c, 2.7, 10, 18, RND); UraniumBosses.fx(l, UraniumBosses.SHAKE, c, 0.8, 0, 0, 10, 0); snd(b, "entity.generic.explode", 1, 0.6f); }
                return;
            }
            if (t == 2) { snd(b, "block.lava.extinguish", 1.5f, 0.4f); circle(this, b.position(), 6, 16, ICE); }
            if (t > 14 && t < 54) {
                for (int i = 0; i < 5; i++) { double g = RND.nextDouble() * 6.28, r = 1 + RND.nextDouble() * 5; UraniumVfx.puffs(l, ParticleTypes.CLOUD, b.getX() + Math.cos(g) * r, b.getY() + 0.3, b.getZ() + Math.sin(g) * r, 1, 0.1, 0.1, 0.1, 0.03); }
                if (t % 10 == 5) { hit.clear(); smash(b.position(), 6, STEAM, 0.5, 0.05, 8); ring(this, 6, ICE); snd(b, "block.fire.extinguish", 1.2f, 0.5f); }
            }
        }
        void done(int a) { if (a == 2) cd = 240; }
    }

    private UraniumWastelandMore() {}
}
