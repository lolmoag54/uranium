package net.mcreator.uranium;

import net.mcreator.uranium.UraniumWasteland.Brain;
import net.mcreator.uranium.entity.BrineCrawlerEntity;
import net.mcreator.uranium.entity.CoolantLeechEntity;
import net.mcreator.uranium.entity.GlowfinEntity;
import net.mcreator.uranium.entity.IsotopeCarpEntity;
import net.mcreator.uranium.entity.MoonDrifterEntity;
import net.mcreator.uranium.entity.SludgeTurtleEntity;
import net.mcreator.uranium.entity.TrenchMawEntity;
import net.mcreator.uranium.init.UraniumModEntities;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;

import static net.mcreator.uranium.UraniumWasteland.irradiate;
import static net.mcreator.uranium.UraniumWasteland.snd;
import static net.mcreator.uranium.UraniumWasteland.strike;
import static net.mcreator.uranium.UraniumWasteland.unit;
import static net.mcreator.uranium.UraniumWasteland.wild;

/**
 * Vie marine (2026-12-27, demande de Paul) : quatre creatures des oceans de l'Overworld, trois des eaux du Wasteland. Code personnalise verrouille.
 * Modeles, PV, butin et poids : tools/atelier/aquatique.js. Meme moteur que les creatures du Wasteland (UraniumWasteland.Brain) : « attack » choisit l'animation.
 */
final class UraniumAquatics {
    private UraniumAquatics() {}

    static void fill() {
        wild(GlowfinEntity.class, GlowfinEntity.DATA_attack, () -> new School(false));
        wild(IsotopeCarpEntity.class, IsotopeCarpEntity.DATA_attack, () -> new School(true));
        wild(MoonDrifterEntity.class, MoonDrifterEntity.DATA_attack, Drifter::new);
        wild(BrineCrawlerEntity.class, BrineCrawlerEntity.DATA_attack, Crawler::new);
        wild(TrenchMawEntity.class, TrenchMawEntity.DATA_attack, Maw::new);
        wild(CoolantLeechEntity.class, CoolantLeechEntity.DATA_attack, Leech::new);
        wild(SludgeTurtleEntity.class, SludgeTurtleEntity.DATA_attack, Turtle::new);
    }

    /** Pousse la creature vers un point, dans l'eau. */
    private static void swim(Brain k, Vec3 to, double speed, double grip) { k.b.setDeltaMovement(k.b.getDeltaMovement().lerp(unit(to.subtract(k.b.position())).scale(speed), grip)); }

    /** Poissons en banc : chacun suit le mouvement de ses voisins. La carpe isotope eclabousse de radiation celui qui la frappe. */
    static final class School extends Brain {
        final boolean hot;
        School(boolean hot) { this.hot = hot; }
        int length(int a) { return 10; }
        void idle() {
            if (!b.isInWater() || Math.floorMod(life + b.getId(), 10) != 0) return;
            Vec3 middle = Vec3.ZERO, way = Vec3.ZERO;
            int n = 0;
            for (Mob m : l.getEntitiesOfClass(b.getClass(), b.getBoundingBox().inflate(8))) { if (m == b || n >= 6) continue; middle = middle.add(m.position()); way = way.add(m.getDeltaMovement()); n++; }
            if (n == 0) return;
            middle = middle.scale(1.0 / n);
            double d = middle.distanceTo(b.position());
            b.setDeltaMovement(b.getDeltaMovement().add(way.scale(0.25 / n)).add(d > 2.5 ? unit(middle.subtract(b.position())).scale(0.05) : Vec3.ZERO));
        }
        float hurt(DamageSource s, float amount) {
            if (hot && s.getEntity() instanceof ServerPlayer p && p.distanceToSqr(b) < 25) { irradiate(p, 30); UraniumBosses.parts(l, UraniumBosses.dust(UraniumWasteland.GREEN, 1.4f), b.position().add(0, 0.3, 0), 14, 0.5, 0.05); }
            return amount;
        }
    }

    /** Meduse : monte et descend par pulsations, pique ce qui la touche. */
    static final class Drifter extends Brain {
        int length(int a) { return 20; }
        boolean rooted(int a) { return false; }
        void idle() {
            if (!b.isInWater()) return;
            int beat = Math.floorMod(life + b.getId() * 7, 50);
            boolean deep = l.getFluidState(b.blockPosition().above(3)).is(FluidTags.WATER);
            if (beat == 0 && deep) b.setDeltaMovement(b.getDeltaMovement().add((UraniumWasteland.RND.nextDouble() - 0.5) * 0.12, 0.17, (UraniumWasteland.RND.nextDouble() - 0.5) * 0.12));
            if (cd == 0) for (ServerPlayer p : UraniumWasteland.players(l, b.position(), 3)) if (near(p, 0.15)) { cd = 40; victim = p; begin(1); return; }
        }
        void run(int a, int t) {
            if (t != 3 || !near(victim, 0.6)) return;
            strike(b, victim, 2, Vec3.ZERO, 0);
            victim.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0), b);
            snd(b, "entity.puffer_fish.sting", 0.8f, 1.4f);
        }
    }

    /** Crabe du fond : marche sous l'eau, pince quand on l'attaque et ne lache pas tout de suite. */
    static final class Crawler extends Brain {
        void first() { var a = b.getAttribute(Attributes.WATER_MOVEMENT_EFFICIENCY); if (a != null) a.setBaseValue(1); } // sinon il se traine dans l'eau
        double reach() { return 0.7; }
        int rest() { return 18; }
        int length(int a) { return 16; }
        void run(int a, int t) {
            if (t < 7 && victim != null) face(victim, 25);
            if (t != 8) return;
            snd(b, "entity.turtle.shamble_baby", 1, 0.5f);
            if (near(victim, 0.9) && strike(b, victim, 4, fwd().scale(0.1), 0)) victim.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 1), b);
        }
        float hurt(DamageSource s, float amount) { return s.isDirect() ? amount : amount * 0.5f; } // la carapace arrete les fleches
    }

    /** Predateur des grands fonds : eteint la lumiere, charge, mord et entraine vers le bas. */
    static final class Maw extends Brain {
        static final float BITE = 7, RUSH = 9;
        double reach() { return 1; }
        int rest() { return 22; }
        int length(int a) { return a == 1 ? 18 : 34; }
        boolean rooted(int a) { return false; }
        void idle() {
            LivingEntity e = target();
            if (e == null) return;
            if (!UraniumWastelandMore.wet(e)) { if (dist(e) > 8) b.setTarget(null); return; }
            if (b.isInWater() && dist(e) > 2) { swim(this, e.position().add(0, 0.4, 0), 0.32, 0.1); face(e, 10); }
            if (ready() && cd == 0 && dist(e) > 4 && dist(e) < 14 && sees(e)) { victim = e; begin(2); }
        }
        void run(int a, int t) {
            if (victim == null) return;
            if (a == 1) { if (t < 8) face(victim, 18); if (t == 9) bite(BITE); return; }
            if (t < 14) { face(victim, 14); b.setDeltaMovement(b.getDeltaMovement().scale(0.7)); if (t == 2) { snd(b, "entity.elder_guardian.curse", 0.7f, 0.6f); victim.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 70, 0), b); } return; }
            if (t == 14) snd(b, "entity.dolphin.attack", 1.4f, 0.4f);
            if (t < 26) { swim(this, victim.position().add(0, 0.4, 0), 0.75, 0.5); if (hit.isEmpty() && near(victim, 0.6)) { hit.add(victim); bite(RUSH); } }
        }
        void bite(float dmg) {
            snd(b, "entity.fox.bite", 1.4f, 0.5f);
            if (!near(victim, 1.2) || !strike(b, victim, dmg, new Vec3(0, UraniumWastelandMore.wet(victim) ? -0.55 : 0.1, 0), 0)) return;
            UraniumBosses.parts(l, ParticleTypes.BUBBLE, victim.position().add(0, 0.8, 0), 20, 0.4, 0.2);
        }
        void done(int a) { if (a == 2) cd = 120; }
    }

    /** Sangsue du liquide de refroidissement : petite, rapide, se soigne avec ce qu'elle prend. */
    static final class Leech extends Brain {
        double reach() { return 0.6; }
        int rest() { return 14; }
        int length(int a) { return 12; }
        boolean rooted(int a) { return false; }
        void idle() {
            LivingEntity e = target();
            if (e != null && b.isInWater() && UraniumWastelandMore.wet(e) && dist(e) > 0.8) { swim(this, e.position().add(0, 0.5, 0), 0.36, 0.16); face(e, 20); }
        }
        void run(int a, int t) { if (t == 5 && near(victim, 0.7) && strike(b, victim, 2, Vec3.ZERO, 15)) { b.heal(3); snd(b, "entity.slime.attack", 0.7f, 1.6f); } }
    }

    /** Tortue des boues : paisible ; frappee, elle rentre dans sa carapace et ne craint presque plus rien. */
    static final class Turtle extends Brain {
        int length(int a) { return 70; }
        void run(int a, int t) { if (t == 1) snd(b, "entity.shulker.close", 1, 0.6f); }
        void done(int a) { cd = 60; snd(b, "entity.shulker.open", 1, 0.6f); }
        float hurt(DamageSource s, float amount) {
            if (act == 1) return amount * 0.15f;
            if (act == 0 && cd == 0) begin(1);
            return amount;
        }
    }

    // ------------------------------------------------------------------ apparitions
    static void spawns(RegisterSpawnPlacementsEvent e) {
        sea(e, UraniumModEntities.TRENCH_MAW.get(), 40); // seulement au fond : on peut nager en surface
        sea(e, UraniumModEntities.BRINE_CRAWLER.get(), 56);
    }

    private static <T extends Mob> void sea(RegisterSpawnPlacementsEvent e, EntityType<T> type, int top) {
        e.register(type, SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (SpawnPlacements.SpawnPredicate<T>) (t, w, reason, pos, r) -> pos.getY() < top && w.getFluidState(pos).is(FluidTags.WATER) && w.getFluidState(pos.above()).is(FluidTags.WATER)
                && (w.getDifficulty() != Difficulty.PEACEFUL || t != UraniumModEntities.TRENCH_MAW.get()), RegisterSpawnPlacementsEvent.Operation.REPLACE);
    }
}
