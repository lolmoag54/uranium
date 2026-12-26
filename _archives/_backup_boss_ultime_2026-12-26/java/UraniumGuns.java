package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Tirs des armes a feu : trajectoire, degats et effets speciaux. Les reglages de chaque arme sont dans item/Gun, le reste (munitions, rechargement) dans item/Glock17Item. */
public final class UraniumGuns {
    /** Ce que fait le projectile, en plus des degats. */
    public enum Effect {
        NONE,   // balle ordinaire
        PIERCE, // traverse jusqu'a 4 creatures
        CHAIN,  // la decharge saute sur 3 creatures voisines
        BLAST,  // explose (aucun bloc casse)
        PLASMA, // brule et rend visible
        RAIL,   // traverse tout, avec un long rayon
        GUST,   // repousse la cible
        SILENT, // double les degats sur une creature qui n'a pas de cible
        PRISM,  // le rayon se divise vers 3 creatures en vue du point touche
        FLAME,  // laitier en fusion : courte portee, touche 3 creatures, brule et ralentit
        SPORE   // nuage empoisonne la ou le projectile tombe
    }

    /** Un boss encaisse mieux les balles, et elles entament peu sa posture : sinon une arme automatique le met a terre en 2 secondes. */
    static final float BOSS_DAMAGE = 0.6f, BOSS_POISE = 0.12f;
    static final double BLAST_RADIUS = 3.6;
    private static boolean shooting;

    private UraniumGuns() {}

    static boolean shooting() { return shooting; }

    static boolean hit(ServerLevel l, ServerPlayer p, Entity t, float dmg) {
        t.invulnerableTime = 0; // sinon les balles rapprochees sont annulees par la demi-seconde d'invulnerabilite
        shooting = true;
        try { return t.hurtServer(l, l.damageSources().playerAttack(p), dmg); } finally { shooting = false; }
    }

    private static boolean friend(ServerPlayer p, Entity e) { return e == p || e instanceof TamableAnimal a && a.isTame() || p.isPassengerOfSameVehicle(e); }

    private record Target(Entity e, Vec3 at, double d) {}

    /** Optique vitrifiee : la creature visee brille, meme derriere un mur. */
    public static void mark(ServerLevel l, ServerPlayer p) {
        Vec3 from = p.getEyePosition(), to = from.add(p.getLookAngle().scale(80));
        l.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(2), e -> e != p && e.isAlive() && e.getBoundingBox().inflate(0.6).clip(from, to).isPresent()).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(p))).ifPresent(e -> e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, false, false), p));
    }

    /** Un projectile. « aim » : l'arme est a l'oeil, le rayon part donc du centre de l'ecran. */
    public static void shoot(ServerLevel l, ServerPlayer p, double spread, double range, float dmg, Effect fx, int color, boolean aim, boolean isotope) {
        var r = p.getRandom();
        Vec3 from = p.getEyePosition(), look = p.getLookAngle();
        Vec3 dir = look.add(r.nextGaussian() * spread / 2, r.nextGaussian() * spread / 2, r.nextGaussian() * spread / 2).normalize(), to = from.add(dir.scale(range));
        BlockHitResult block = l.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        boolean wall = block.getType() != HitResult.Type.MISS;
        if (wall) to = block.getLocation();
        List<Target> hits = new ArrayList<>();
        for (Entity e : l.getEntities(p, new AABB(from, to).inflate(1), e -> !e.isSpectator() && e.isPickable() && !p.isPassengerOfSameVehicle(e))) {
            AABB b = e.getBoundingBox().inflate(0.1);
            Vec3 at = b.contains(from) ? from : b.clip(from, to).orElse(null);
            if (at != null) hits.add(new Target(e, at, at.distanceToSqr(from)));
        }
        hits.sort(Comparator.comparingDouble(Target::d));
        int max = fx == Effect.RAIL ? 12 : fx == Effect.PIERCE ? 4 : fx == Effect.FLAME ? 3 : 1;
        if (hits.size() > max) hits = hits.subList(0, max);
        if (max == 1 && !hits.isEmpty()) to = hits.getFirst().at;
        float d = dmg;
        for (Target t : hits) {
            boolean unaware = fx == Effect.SILENT && t.e instanceof Mob m && m.getTarget() == null;
            boolean hurt = hit(l, p, t.e, unaware ? d * 2 : d);
            if (unaware && hurt) l.sendParticles(ParticleTypes.ENCHANTED_HIT, t.at.x, t.at.y, t.at.z, 12, 0.2, 0.2, 0.2, 0.2);
            if (hurt && t.e instanceof LivingEntity x) {
                if (isotope) { x.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1), p); UraniumBosses.parts(l, UraniumBosses.dust(0x9DFF2E, 1), t.at, 5, 0.15, 0); }
                if (fx == Effect.GUST && !UraniumBosses.isBoss(x)) { x.push(dir.x * 0.45, 0.08, dir.z * 0.45); x.hurtMarked = true; }
                if (fx == Effect.FLAME) { x.igniteForSeconds(5); x.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 1), p); }
            }
            d *= 0.8f; // un peu moins a chaque creature traversee
            l.sendParticles(ParticleTypes.CRIT, t.at.x, t.at.y, t.at.z, 6, 0.1, 0.1, 0.1, 0.1);
        }
        if (wall && (hits.isEmpty() || max > 1)) l.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, l.getBlockState(block.getBlockPos())), to.x, to.y, to.z, 8, 0.05, 0.05, 0.05, 0.05);
        if (fx == Effect.NONE || fx == Effect.SILENT) return;
        Vec3 side = look.cross(new Vec3(0, 1, 0)).normalize(), muzzle = from.add(look.scale(1.5)).add(side.scale(aim ? 0 : 0.28)).add(0, aim ? -0.12 : -0.22, 0), v = to.subtract(muzzle);
        LivingEntity first = !hits.isEmpty() && hits.getFirst().e instanceof LivingEntity x ? x : null;
        switch (fx) {
            case PIERCE -> UraniumBosses.fx(l, UraniumBosses.BEAM, muzzle, v.x, v.y, v.z, 6 << 8 | 5, color);
            case RAIL -> {
                UraniumBosses.fx(l, UraniumBosses.BEAM, muzzle, v.x, v.y, v.z, 22 << 8 | 9, color);
                UraniumBosses.fx(l, UraniumBosses.SPHERE, to, 0.2, 1.8, 0, 8, color);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, p.position(), 0.35, 0, 0, 7, 0);
            }
            case PLASMA -> {
                UraniumBosses.fx(l, UraniumBosses.BEAM, muzzle, v.x, v.y, v.z, 11 << 8 | 4, color);
                UraniumBosses.fx(l, UraniumBosses.SPHERE, to, 0.1, 0.6, 0, 6, color);
                if (first != null) { first.igniteForSeconds(3); first.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0), p); }
            }
            case CHAIN -> {
                UraniumBosses.bolt(l, muzzle, to, 6, color);
                UraniumBosses.fx(l, UraniumBosses.SPHERE, to, 0.1, 0.8, 0, 6, color);
                List<Entity> done = new ArrayList<>();
                LivingEntity last = first;
                for (int i = 0; i < 3 && last != null; i++) {
                    done.add(last);
                    Vec3 c = last.position().add(0, last.getBbHeight() * 0.6, 0);
                    LivingEntity next = l.getEntitiesOfClass(LivingEntity.class, last.getBoundingBox().inflate(6), e -> e.isAlive() && !done.contains(e) && !friend(p, e) && !(e instanceof net.minecraft.world.entity.player.Player)).stream().min(Comparator.comparingDouble(e -> e.position().distanceToSqr(c))).orElse(null);
                    if (next == null) break;
                    UraniumBosses.bolt(l, c, next.position().add(0, next.getBbHeight() * 0.6, 0), 7, color);
                    hit(l, p, next, dmg * 0.6f);
                    last = next;
                }
            }
            case BLAST -> {
                Vec3 c = to.subtract(dir.scale(0.2));
                l.sendParticles(ParticleTypes.EXPLOSION, c.x, c.y, c.z, 4, 0.8, 0.5, 0.8, 0);
                l.sendParticles(ParticleTypes.LAVA, c.x, c.y, c.z, 26, 0.7, 0.4, 0.7, 0);
                l.sendParticles(ParticleTypes.LARGE_SMOKE, c.x, c.y, c.z, 18, 0.9, 0.5, 0.9, 0.03);
                UraniumBosses.fx(l, UraniumBosses.SPHERE, c, 0.4, BLAST_RADIUS, 0, 10, color);
                UraniumBosses.fx(l, UraniumBosses.RING, c, 0.5, BLAST_RADIUS + 1, 0.8, 9, color);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, c, 0.5, 0, 0, 9, 0);
                UraniumBosses.sound(l, c, "entity.generic.explode", 2.2f, 0.8f);
                UraniumBosses.sound(l, c, "block.lava.extinguish", 1.2f, 0.6f);
                for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(BLAST_RADIUS))) {
                    Vec3 m = e.position().add(0, e.getBbHeight() * 0.5, 0);
                    double q = Math.max(0, m.distanceTo(c) - e.getBbWidth() * 0.5) / BLAST_RADIUS;
                    if (q >= 1 || !e.isAlive() || e != p && friend(p, e) || l.clip(new ClipContext(c, m, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getType() != HitResult.Type.MISS) continue;
                    float k = (float) (1 - 0.6 * q);
                    if (e == first) k *= 0.35f; // le coup direct l'a deja touche
                    if (e == p) { e.hurtServer(l, l.damageSources().explosion(null, null), dmg * k * 0.4f); continue; }
                    if (!hit(l, p, e, dmg * k)) continue;
                    e.igniteForSeconds(4);
                    Vec3 u = m.subtract(c).multiply(1, 0, 1).normalize().scale(0.45);
                    e.push(u.x, 0.3, u.z);
                    e.hurtMarked = true;
                }
            }
            case GUST -> l.sendParticles(ParticleTypes.CLOUD, muzzle.x, muzzle.y, muzzle.z, 0, dir.x, dir.y, dir.z, 0.9);
            case FLAME -> {
                for (int i = 0; i < 7; i++) { Vec3 q = dir.add((r.nextDouble() - 0.5) * 0.3, (r.nextDouble() - 0.5) * 0.24, (r.nextDouble() - 0.5) * 0.3); l.sendParticles(ParticleTypes.FLAME, muzzle.x, muzzle.y, muzzle.z, 0, q.x, q.y, q.z, 0.45 + r.nextDouble() * 0.3); }
                l.sendParticles(ParticleTypes.LAVA, to.x, to.y, to.z, 1, 0.1, 0.1, 0.1, 0);
            }
            case PRISM -> {
                UraniumBosses.fx(l, UraniumBosses.BEAM, muzzle, v.x, v.y, v.z, 9 << 8 | 5, color);
                UraniumBosses.fx(l, UraniumBosses.SPHERE, to, 0.1, 0.9, 0, 7, color);
                Vec3 o = to.subtract(dir.scale(0.3));
                l.getEntitiesOfClass(LivingEntity.class, new AABB(o, o).inflate(9), e -> e != first && e.isAlive() && !friend(p, e) && !(e instanceof net.minecraft.world.entity.player.Player)).stream()
                        .filter(e -> l.clip(new ClipContext(o, e.position().add(0, e.getBbHeight() * 0.5, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getType() == HitResult.Type.MISS)
                        .sorted(Comparator.comparingDouble(e -> e.position().distanceToSqr(o))).limit(3).toList().forEach(e -> {
                            Vec3 w = e.position().add(0, e.getBbHeight() * 0.5, 0).subtract(o);
                            UraniumBosses.fx(l, UraniumBosses.BEAM, o, w.x, w.y, w.z, 6 << 8 | 7, color);
                            hit(l, p, e, dmg * 0.6f);
                        });
            }
            case SPORE -> {
                Vec3 c = to.subtract(dir.scale(0.3));
                var cloud = new net.minecraft.world.entity.AreaEffectCloud(l, c.x, UraniumBosses.ground(l, c.x, c.y, c.z), c.z);
                cloud.setOwner(p);
                cloud.setRadius(3.4f);
                cloud.setDuration(140);
                cloud.setWaitTime(4);
                cloud.setRadiusPerTick(-0.008f);
                cloud.setPotionContents(new net.minecraft.world.item.alchemy.PotionContents(java.util.Optional.empty(), java.util.Optional.of(color), List.of(new MobEffectInstance(MobEffects.POISON, 100, 1), new MobEffectInstance(MobEffects.WITHER, 60, 0), new MobEffectInstance(MobEffects.SLOWNESS, 60, 1)), java.util.Optional.empty()));
                l.addFreshEntity(cloud);
                UraniumBosses.fx(l, UraniumBosses.CLOUD, new Vec3(cloud.getX(), cloud.getY() + 0.05, cloud.getZ()), 3.2, 0, 0, 140, color);
                UraniumBosses.sound(l, c, "entity.puffer_fish.blow_out", 1.6f, 0.6f);
            }
            default -> {}
        }
    }
}
