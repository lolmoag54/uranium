package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.mcreator.uranium.UraniumGuns.Effect;
import net.mcreator.uranium.item.Glock17Item;
import net.mcreator.uranium.item.Gun;
import net.mcreator.uranium.item.GunContent.Round;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Comportement de chaque effet d'arme (Gun.effect, champ « effect » de la fiche JSON). UraniumGuns reste le moteur : il vise, touche et appelle ces crochets.
 * Pour une arme nouvelle : ajouter une valeur a Effect, une ligne ici, et la nommer dans la fiche. Tout tourne cote serveur.
 */
public final class GunBehaviors {
    /** Un projectile. dir : sa direction ; muzzle : d'ou partent les effets visuels. */
    record Shot(ServerLevel l, ServerPlayer p, Gun gun, Vec3 dir, Vec3 muzzle, double range, float damage, boolean isotope, Round round) {
        int color() { return gun.color(); }
        Shot moved(Vec3 dir, Vec3 muzzle) { return new Shot(l, p, gun, dir, muzzle, range, damage, isotope, round); }
    }

    interface Behavior {
        /** Nombre de creatures touchees par un tir. */
        default int pierce() { return 1; }
        /** Une fois par tir, avant les projectiles. */
        default void onFire(ServerLevel l, ServerPlayer p, Gun gun) {}
        /** Degats voulus sur cette cible. */
        default float damage(Shot s, Entity target, float damage) { return damage; }
        /** Cible blessee par le coup direct. */
        default void onHit(Shot s, LivingEntity target, Vec3 at) {}
        /** Fin de course du projectile ; first : premiere creature touchee, ou null. */
        default void onImpact(Shot s, Vec3 to, LivingEntity first) {}
        /** Projectile physique en vol, de a a b. */
        default void onFlight(Shot s, Vec3 a, Vec3 b) { trail(s, a, b, UraniumBosses.dust(s.color(), 1.3f), 4); }
        default void onReload(ServerLevel l, ServerPlayer p, Gun gun) {}
        /** Toutes les 10 ticks, arme en main. */
        default void tick(ServerLevel l, ServerPlayer p, ItemStack stack) {}
    }

    private static final Map<Effect, Behavior> ALL = new EnumMap<>(Effect.class);

    static Behavior of(Gun gun) { return ALL.get(gun.effect()); }

    /** Appele par Glock17Item, dans un autre paquet. */
    public static void reload(ServerLevel l, ServerPlayer p, Gun gun) { of(gun).onReload(l, p, gun); }

    public static void tick(ServerLevel l, ServerPlayer p, ItemStack stack) { of(Gun.of(stack)).tick(l, p, stack); }

    static void trail(Shot s, Vec3 a, Vec3 b, ParticleOptions o, int n) {
        for (int i = 0; i < n; i++) { Vec3 q = a.lerp(b, i / (double) n); UraniumVfx.puffs(s.l, o, q.x, q.y, q.z, 1, 0.03, 0.03, 0.03, 0); }
    }

    private static void beam(Shot s, Vec3 to, int width, int life) {
        Vec3 v = to.subtract(s.muzzle);
        UraniumBosses.fx(s.l, UraniumBosses.BEAM, s.muzzle, v.x, v.y, v.z, width << 8 | life, s.color());
    }

    private static Vec3 middle(LivingEntity e, double k) { return e.position().add(0, e.getBbHeight() * k, 0); }

    private static boolean clear(Shot s, Vec3 a, Vec3 b) { return s.l.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, s.p)).getType() == HitResult.Type.MISS; }

    /** Creatures que les effets de zone peuvent viser : ni allies, ni joueurs. */
    private static boolean prey(Shot s, LivingEntity e) { return e.isAlive() && !UraniumGuns.friend(s.p, e) && !(e instanceof Player); }

    /** Explosion sans aucun bloc casse : degats qui baissent avec la distance, arretes par les murs ; le tireur n'en prend que 40 %. */
    static void blast(Shot s, Vec3 to, LivingEntity first, double radius, float dmg) {
        ServerLevel l = s.l;
        ServerPlayer p = s.p;
        Vec3 c = to.subtract(s.dir.scale(0.2));
        UraniumVfx.play(l, UraniumVfx.BLAST, c, Vec3.ZERO, radius, s.color());
        UraniumBosses.fx(l, UraniumBosses.RING, c, 0.5, radius + 1, 0.8, 9, s.color());
        if (radius >= 2.5) UraniumBosses.fx(l, UraniumBosses.SHAKE, c, 0.5, 0, 0, 9, 0);
        UraniumBosses.sound(l, c, "entity.generic.explode", radius < 2.5 ? 0.7f : 2.2f, radius < 2.5 ? 1.5f : 0.8f);
        UraniumBosses.sound(l, c, "block.lava.extinguish", 1.2f, 0.6f);
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(radius))) {
            Vec3 m = middle(e, 0.5);
            double q = Math.max(0, m.distanceTo(c) - e.getBbWidth() * 0.5) / radius;
            if (q >= 1 || !e.isAlive() || e != p && UraniumGuns.friend(p, e) || !clear(s, c, m)) continue;
            float k = (float) (1 - 0.6 * q);
            if (e == first) k *= 0.35f; // le coup direct l'a deja touche
            if (e == p) { e.hurtServer(l, l.damageSources().explosion(null, null), dmg * k * 0.4f); continue; }
            if (!UraniumGuns.hit(l, p, e, dmg * k)) continue;
            e.igniteForSeconds(s.round == Round.INC || s.gun.data.burn ? 9 : 4);
            Vec3 u = m.subtract(c).multiply(1, 0, 1).normalize().scale(0.45);
            e.push(u.x, 0.3, u.z);
            e.hurtMarked = true;
        }
    }

    static {
        ALL.put(Effect.NONE, new Behavior() {});
        ALL.put(Effect.PIERCE, new Behavior() {
            @Override public int pierce() { return 4; }
            @Override public void onImpact(Shot s, Vec3 to, LivingEntity first) { beam(s, to, 6, 5); }
        });
        ALL.put(Effect.RAIL, new Behavior() {
            @Override public int pierce() { return 12; }
            @Override public void onImpact(Shot s, Vec3 to, LivingEntity first) {
                beam(s, to, 22, 9);
                UraniumBosses.fx(s.l, UraniumBosses.SPHERE, to, 0.2, 1.8, 0, 8, s.color());
                UraniumBosses.fx(s.l, UraniumBosses.SHAKE, s.p.position(), 0.35, 0, 0, 7, 0);
            }
            /** Rails charges : quelques etincelles pendant la visee. */
            @Override public void tick(ServerLevel l, ServerPlayer p, ItemStack stack) {
                if (!p.isUsingItem() || Glock17Item.ammo(stack) == 0) return;
                Vec3 m = UraniumGuns.muzzle(p, true);
                UraniumVfx.puffs(l, ParticleTypes.ELECTRIC_SPARK, m.x, m.y, m.z, 2, 0.05, 0.05, 0.05, 0.02);
            }
        });
        ALL.put(Effect.PLASMA, new Behavior() {
            @Override public void onImpact(Shot s, Vec3 to, LivingEntity first) {
                beam(s, to, 11, 4);
                UraniumBosses.fx(s.l, UraniumBosses.SPHERE, to, 0.1, 0.6, 0, 6, s.color());
                if (first != null) { first.igniteForSeconds(3); first.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0), s.p); }
            }
            @Override public void onFlight(Shot s, Vec3 a, Vec3 b) { beam(s.moved(s.dir, a), b, 12, 3); }
        });
        ALL.put(Effect.CHAIN, new Behavior() {
            @Override public void onImpact(Shot s, Vec3 to, LivingEntity first) {
                UraniumBosses.bolt(s.l, s.muzzle, to, 6, s.color());
                UraniumBosses.fx(s.l, UraniumBosses.SPHERE, to, 0.1, 0.8, 0, 6, s.color());
                List<Entity> done = new ArrayList<>();
                LivingEntity last = first;
                for (int i = 0; i < 3 && last != null; i++) {
                    done.add(last);
                    Vec3 c = middle(last, 0.6);
                    LivingEntity next = s.l.getEntitiesOfClass(LivingEntity.class, last.getBoundingBox().inflate(6), e -> !done.contains(e) && prey(s, e)).stream().min(Comparator.comparingDouble(e -> e.position().distanceToSqr(c))).orElse(null);
                    if (next == null) break;
                    UraniumBosses.bolt(s.l, c, middle(next, 0.6), 7, s.color());
                    UraniumGuns.hit(s.l, s.p, next, s.damage * 0.6f);
                    last = next;
                }
            }
        });
        ALL.put(Effect.BLAST, new Behavior() {
            @Override public void onImpact(Shot s, Vec3 to, LivingEntity first) { blast(s, to, first, s.gun.data.radius, s.damage); }
            @Override public void onFlight(Shot s, Vec3 a, Vec3 b) {
                trail(s, a, b, UraniumBosses.dust(s.color(), 2.2f), 5);
                UraniumVfx.puffs(s.l, ParticleTypes.LAVA, b.x, b.y, b.z, 1, 0, 0, 0, 0);
                UraniumVfx.puffs(s.l, ParticleTypes.SMOKE, a.x, a.y, a.z, 2, 0.05, 0.05, 0.05, 0.01);
            }
        });
        ALL.put(Effect.FISSION, new Behavior() {
            @Override public int pierce() { return 6; }
            @Override public void onImpact(Shot s, Vec3 to, LivingEntity first) {
                beam(s, to, 20, 10);
                UraniumBosses.fx(s.l, UraniumBosses.SPHERE, to, 0.3, s.gun.data.radius, 0, 10, s.color());
                blast(s, to, first, s.gun.data.radius, s.damage * 0.6f);
            }
        });
        ALL.put(Effect.GUST, new Behavior() {
            @Override public void onHit(Shot s, LivingEntity x, Vec3 at) {
                if (UraniumBosses.isBoss(x)) return;
                x.push(s.dir.x * 0.45, 0.08, s.dir.z * 0.45);
                x.hurtMarked = true;
            }
            @Override public void onImpact(Shot s, Vec3 to, LivingEntity first) { UraniumVfx.puffs(s.l, ParticleTypes.CLOUD, s.muzzle.x, s.muzzle.y, s.muzzle.z, 0, s.dir.x, s.dir.y, s.dir.z, 0.9); }
        });
        ALL.put(Effect.SILENT, new Behavior() {
            private boolean unaware(Entity e) { return e instanceof Mob m && m.getTarget() == null; }
            @Override public float damage(Shot s, Entity e, float d) {
                if (!unaware(e)) return d;
                Vec3 c = e.getBoundingBox().getCenter();
                UraniumVfx.puffs(s.l, ParticleTypes.ENCHANTED_HIT, c.x, c.y, c.z, 12, 0.2, 0.2, 0.2, 0.2);
                return d * 2;
            }
        });
        ALL.put(Effect.FLAME, new Behavior() {
            @Override public int pierce() { return 3; }
            @Override public void onHit(Shot s, LivingEntity x, Vec3 at) { x.igniteForSeconds(5); x.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 1), s.p); }
            @Override public void onImpact(Shot s, Vec3 to, LivingEntity first) {
                var r = s.p.getRandom();
                Vec3 m = s.muzzle;
                for (int i = 0; i < 7; i++) { Vec3 q = s.dir.add((r.nextDouble() - 0.5) * 0.3, (r.nextDouble() - 0.5) * 0.24, (r.nextDouble() - 0.5) * 0.3); UraniumVfx.puffs(s.l, ParticleTypes.FLAME, m.x, m.y, m.z, 0, q.x, q.y, q.z, 0.45 + r.nextDouble() * 0.3); }
                UraniumVfx.puffs(s.l, ParticleTypes.LAVA, to.x, to.y, to.z, 1, 0.1, 0.1, 0.1, 0);
            }
            /** Le reservoir se purge. */
            @Override public void onReload(ServerLevel l, ServerPlayer p, Gun gun) { Vec3 m = UraniumGuns.muzzle(p, false); UraniumVfx.puffs(l, ParticleTypes.LARGE_SMOKE, m.x, m.y, m.z, 8, 0.1, 0.1, 0.1, 0.02); }
            /** Une goutte de laitier au bout du canon. */
            @Override public void tick(ServerLevel l, ServerPlayer p, ItemStack stack) {
                if (Glock17Item.ammo(stack) == 0) return;
                Vec3 m = UraniumGuns.muzzle(p, p.isUsingItem());
                UraniumVfx.puffs(l, ParticleTypes.DRIPPING_LAVA, m.x, m.y, m.z, 1, 0.02, 0.02, 0.02, 0);
            }
        });
        ALL.put(Effect.PRISM, new Behavior() {
            @Override public void onImpact(Shot s, Vec3 to, LivingEntity first) {
                beam(s, to, 9, 5);
                UraniumBosses.fx(s.l, UraniumBosses.SPHERE, to, 0.1, 0.9, 0, 7, s.color());
                Vec3 o = to.subtract(s.dir.scale(0.3));
                s.l.getEntitiesOfClass(LivingEntity.class, new AABB(o, o).inflate(9), e -> e != first && prey(s, e)).stream().filter(e -> clear(s, o, middle(e, 0.5)))
                        .sorted(Comparator.comparingDouble(e -> e.position().distanceToSqr(o))).limit(3).toList().forEach(e -> {
                            Vec3 w = middle(e, 0.5).subtract(o);
                            UraniumBosses.fx(s.l, UraniumBosses.BEAM, o, w.x, w.y, w.z, 6 << 8 | 7, s.color());
                            UraniumGuns.hit(s.l, s.p, e, s.damage * 0.6f);
                        });
            }
        });
        ALL.put(Effect.SPORE, new Behavior() {
            @Override public void onImpact(Shot s, Vec3 to, LivingEntity first) {
                Vec3 c = to.subtract(s.dir.scale(0.3));
                AreaEffectCloud cloud = new AreaEffectCloud(s.l, c.x, UraniumBosses.ground(s.l, c.x, c.y, c.z), c.z);
                cloud.setOwner(s.p);
                cloud.setRadius(3.4f);
                cloud.setDuration(140);
                cloud.setWaitTime(4);
                cloud.setRadiusPerTick(-0.008f);
                cloud.setPotionContents(new PotionContents(Optional.empty(), Optional.of(s.color()), List.of(new MobEffectInstance(MobEffects.POISON, 100, 1), new MobEffectInstance(MobEffects.WITHER, 60, 0), new MobEffectInstance(MobEffects.SLOWNESS, 60, 1)), Optional.empty()));
                s.l.addFreshEntity(cloud);
                UraniumBosses.fx(s.l, UraniumBosses.CLOUD, new Vec3(cloud.getX(), cloud.getY() + 0.05, cloud.getZ()), 3.2, 0, 0, 140, s.color());
                UraniumBosses.sound(s.l, c, "entity.puffer_fish.blow_out", 1.6f, 0.6f);
            }
            @Override public void onFlight(Shot s, Vec3 a, Vec3 b) { trail(s, a, b, UraniumBosses.dust(s.color(), 1.8f), 4); }
        });
        for (Effect e : Effect.values()) if (!ALL.containsKey(e)) throw new IllegalStateException("effet sans comportement : " + e);
    }

    private GunBehaviors() {}
}
