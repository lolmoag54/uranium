package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.mcreator.uranium.GunBehaviors.Shot;
import net.mcreator.uranium.item.Gun;
import net.mcreator.uranium.item.GunContent.Round;
import net.mcreator.uranium.item.GunData;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Moteur de tir : trajectoire (instantanee ou projectile physique), degats, tete, distance, impacts, dispersion, bruit. Ce que fait chaque effet est dans GunBehaviors,
 * les reglages dans les fiches JSON (item/GunData, item/Gun), les munitions et le rechargement dans item/Glock17Item.
 */
@net.neoforged.fml.common.EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumGuns {
    /** Ce que fait le projectile, en plus des degats. */
    public enum Effect {
        NONE,   // balle ordinaire
        PIERCE, // traverse jusqu'a 4 creatures
        CHAIN,  // la decharge saute sur 3 creatures voisines
        BLAST,  // explose (aucun bloc casse)
        FISSION, // rayon qui traverse 6 creatures, puis explose (aucun bloc casse)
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
    private static boolean shooting, piercing;

    private UraniumGuns() {}

    static boolean shooting() { return shooting; }

    /** Le coup en cours est une balle perforante : le blindage des vehicules en tient compte. */
    static boolean piercing() { return piercing; }

    static boolean hit(ServerLevel l, ServerPlayer p, Entity t, float dmg) {
        t.invulnerableTime = 0; // sinon les balles rapprochees sont annulees par la demi-seconde d'invulnerabilite
        shooting = true;
        try { return t.hurtServer(l, l.damageSources().playerAttack(p), dmg); } finally { shooting = false; }
    }

    static boolean friend(ServerPlayer p, Entity e) { return e == p || e instanceof TamableAnimal a && a.isTame() || p.isPassengerOfSameVehicle(e); }

    private record Target(Entity e, Vec3 at, double d) {}

    /** Optique vitrifiee : la creature visee brille, meme derriere un mur. */
    public static void mark(ServerLevel l, ServerPlayer p) {
        Vec3 from = p.getEyePosition(), to = from.add(p.getLookAngle().scale(80));
        l.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(2), e -> e != p && e.isAlive() && e.getBoundingBox().inflate(0.6).clip(from, to).isPresent()).stream()
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(p))).ifPresent(e -> e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, false, false), p));
    }

    /** Optique isotopique : tout ce qui vit devant le tireur, en vue, brille. 24 creatures au plus. */
    public static void markAll(ServerLevel l, ServerPlayer p) {
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        l.getEntitiesOfClass(LivingEntity.class, new AABB(eye, eye.add(look.scale(40))).inflate(12), e -> e != p && e.isAlive() && e.distanceToSqr(p) < 1600 && e.getBoundingBox().getCenter().subtract(eye).normalize().dot(look) > 0.86 && p.hasLineOfSight(e)).stream()
                .sorted(Comparator.comparingDouble(e -> e.distanceToSqr(p))).limit(24).forEach(e -> e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 15, 0, false, false), p));
    }

    /** Arme en surchauffe : elle crache sa vapeur. */
    public static void vent(ServerLevel l, ServerPlayer p) {
        UraniumVfx.play(l, UraniumVfx.VAPOR, muzzle(p, false), new Vec3(0, 0.06, 0), 0.5, 0xDADFE4);
        UraniumBosses.sound(l, p.position(), "block.fire.extinguish", 0.8f, 1.2f);
    }

    /** D'ou partent les effets visuels : le bout du canon, vu du joueur. */
    static Vec3 muzzle(ServerPlayer p, boolean aim) {
        Vec3 look = p.getLookAngle(), side = look.cross(new Vec3(0, 1, 0)).normalize();
        return p.getEyePosition().add(look.scale(1.5)).add(side.scale(aim ? 0 : 0.28)).add(0, aim ? -0.12 : -0.22, 0);
    }

    /**
     * Un projectile. « aim » : l'arme est a l'oeil, le rayon part donc du centre de l'ecran. « first » : premier plomb du tir, le seul qui sonne a l'impact.
     * Une fiche avec une vitesse (projectile.speed) lance un projectile physique, tenu par le serveur ; sinon le tir est instantane.
     */
    public static void shoot(ServerLevel l, ServerPlayer p, Gun gun, double spread, double range, float dmg, boolean aim, boolean isotope, boolean tracer, boolean first, Round round) {
        var r = p.getRandom();
        Vec3 from = p.getEyePosition(), dir = p.getLookAngle().add(r.nextGaussian() * spread / 2, r.nextGaussian() * spread / 2, r.nextGaussian() * spread / 2).normalize();
        Shot s = new Shot(l, p, gun, dir, muzzle(p, aim), range, dmg, isotope || round == Round.DU, round);
        if (gun.data.speed > 0) {
            if (SHELLS.size() < 64) SHELLS.add(new Shell(s, from.add(dir.scale(0.4)), dir.scale(gun.data.speed), gun.data.guided ? aimed(l, p, range) : null));
            return;
        }
        Hit h = travel(s, from, from.add(dir.scale(range)), 0, first);
        if (tracer && gun.data.tracer >= 0) { Vec3 v = h.to.subtract(s.muzzle()); UraniumBosses.fx(l, UraniumBosses.BEAM, s.muzzle(), v.x, v.y, v.z, 4 << 8 | 2, round == Round.STANDARD ? gun.data.tracer : round.color); }
        land(s, h, first);
    }

    /** Fin du trajet : l'effet de l'arme, puis celui de la balle. */
    private static void land(Shot s, Hit h, boolean first) {
        GunBehaviors.of(s.gun()).onImpact(s, h.to, h.first);
        if (!first) return; // un seul eclat par tir, meme avec huit plombs
        if (s.round() == Round.HE) GunBehaviors.blast(s, h.to, h.first, 1.8, s.damage() * s.gun().pellets * 0.5f);
        if (s.round() != Round.STANDARD) UraniumVfx.fx(s.l(), "gun/round/" + s.round().id, h.to, s.dir().scale(-1), 1, s.round().color);
        if (s.gun().effect() != Effect.NONE) UraniumVfx.fx(s.l(), "gun/special/" + s.gun().effect().name().toLowerCase(java.util.Locale.ROOT), h.to, s.dir().scale(-1), 1, s.color());
    }

    /** stopped : le projectile finit la, sur un bloc ou une creature. */
    private record Hit(Vec3 to, LivingEntity first, boolean stopped) {}

    /** Trajet en ligne droite de from a to : blocs, creatures, degats. gone : distance deja parcourue (projectile physique). */
    private static Hit travel(Shot s, Vec3 from, Vec3 to, double gone, boolean loud) {
        ServerLevel l = s.l();
        ServerPlayer p = s.p();
        GunData k = s.gun().data;
        GunBehaviors.Behavior b = GunBehaviors.of(s.gun());
        // Blocs : le tir s'arrete au premier, sauf vitres et feuilles si la fiche le permet.
        List<BlockHitResult> blocks = new ArrayList<>();
        boolean wall = false;
        for (Vec3 at = from; !wall;) {
            BlockHitResult block = l.clip(new ClipContext(at, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
            if (block.getType() == HitResult.Type.MISS) break;
            blocks.add(block);
            if (blocks.size() > k.penetration || !fragile(l.getBlockState(block.getBlockPos()))) { wall = true; to = block.getLocation(); break; }
            at = block.getLocation();
            for (int i = 0; i < 20 && BlockPos.containing(at).equals(block.getBlockPos()); i++) at = at.add(s.dir().scale(0.1)); // ressort de l'autre cote
            if (at.distanceToSqr(from) >= to.distanceToSqr(from)) break;
        }
        Vec3 end = to;
        List<Target> hits = new ArrayList<>();
        for (Entity e : l.getEntities(p, new AABB(from, end).inflate(1), e -> !e.isSpectator() && e.isPickable() && !p.isPassengerOfSameVehicle(e))) {
            AABB box = e.getBoundingBox().inflate(0.1);
            Vec3 at = box.contains(from) ? from : box.clip(from, end).orElse(null);
            if (at != null) hits.add(new Target(e, at, at.distanceToSqr(from)));
        }
        hits.sort(Comparator.comparingDouble(Target::d));
        int max = b.pierce() + (s.round().pierces() ? 1 : 0);
        if (hits.size() > max) hits = hits.subList(0, max);
        if (max == 1 && !hits.isEmpty()) to = hits.getFirst().at;
        float d = s.damage();
        for (Target t : hits) {
            double way = Math.sqrt(t.d);
            float dealt = (float) (d * falloff(k, s.range(), gone + way));
            for (BlockHitResult block : blocks) if (block.getLocation().distanceToSqr(from) < t.d) dealt *= 0.7f; // freine par la vitre
            boolean head = k.head > 1 && t.e instanceof LivingEntity x && !UraniumBosses.isBoss(x) && head(x, from, end);
            if (head) dealt *= (float) k.head;
            if (s.round().pierces() && t.e instanceof LivingEntity x) { double a = Math.min(20, x.getArmorValue()); dealt *= (float) Math.min(1.75, (1 - 0.02 * a) / (1 - 0.04 * a)); } // la moitie de l'armure ne compte pas
            piercing = s.round().pierces();
            boolean hurt;
            try { hurt = hit(l, p, t.e, b.damage(s, t.e, dealt)); } finally { piercing = false; }
            if (hurt) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p, new net.mcreator.uranium.item.Glock17Item.Mark(head, t.e instanceof LivingEntity x && x.isDeadOrDying())); // marqueur de touche : client/GunHud
            if (hurt && t.e instanceof LivingEntity x) {
                if (s.round() == Round.INC) x.igniteForSeconds(5);
                if (s.isotope()) { x.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1), p); UraniumBosses.parts(l, UraniumBosses.dust(0x9DFF2E, 1), t.at, 5, 0.15, 0); }
                b.onHit(s, x, t.at);
                if (head) p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.ARROW_HIT_PLAYER), SoundSource.PLAYERS, p.getX(), p.getEyeY(), p.getZ(), 0.35f, 1.5f, 0));
            }
            if (t.e instanceof LivingEntity x) UraniumVfx.fx(l, x.isDeadOrDying() ? "gun/hit/kill" : head ? "gun/hit/head" : x.getArmorValue() >= 10 ? "gun/hit/armor" : "gun/hit/flesh", t.at, s.dir().scale(-1), head ? 1.2 : 1, 0xA81C1C);
            d *= 0.8f; // un peu moins a chaque creature traversee
            UraniumVfx.puffs(l, ParticleTypes.CRIT, t.at.x, t.at.y, t.at.z, head ? 14 : 6, 0.1, 0.1, 0.1, head ? 0.3 : 0.1);
        }
        for (BlockHitResult block : blocks) if (block.getLocation().distanceToSqr(from) <= to.distanceToSqr(from) + 1e-4) { impact(l, block, loud); loud = false; }
        return new Hit(to, !hits.isEmpty() && hits.getFirst().e instanceof LivingEntity x ? x : null, wall || max == 1 && !hits.isEmpty());
    }

    private static boolean fragile(BlockState st) { return st.is(BlockTags.LEAVES) || st.getSoundType() == SoundType.GLASS; }

    private static double falloff(GunData k, double range, double way) {
        double start = k.falloffStart * range;
        return way <= start || range <= start ? 1 : Mth.lerp(Math.min(1, (way - start) / (range - start)), 1, k.falloffMin);
    }

    /** La balle passe-t-elle par la tete ? Seulement pour les creatures debout : une vache ou une araignee n'a pas de tete distincte dans sa boite. */
    private static boolean head(LivingEntity x, Vec3 from, Vec3 to) {
        if (x.getBbHeight() < 1.6 * x.getBbWidth()) return false;
        AABB b = x.getBoundingBox();
        double h = 0.25 * Math.max(1, x.getBbHeight() / 1.8), eye = x.getEyeY();
        return new AABB(b.minX, eye - h, b.minZ, b.maxX, Math.min(b.maxY, eye + h * 1.3), b.maxZ).inflate(0.05).clip(from, to).isPresent();
    }

    /** Eclats et bruit selon la matiere du bloc. */
    private static void impact(ServerLevel l, BlockHitResult hit, boolean loud) {
        BlockState st = l.getBlockState(hit.getBlockPos());
        SoundType t = st.getSoundType();
        Vec3 at = hit.getLocation(), n = hit.getDirection().getUnitVec3();
        UraniumVfx.puffs(l, new BlockParticleOption(ParticleTypes.BLOCK, st), at.x, at.y, at.z, 4, 0.05, 0.05, 0.05, 0.05);
        UraniumVfx.fx(l, "gun/hit/" + UraniumVfxWorld.surface(st), at, n, loud ? 1 : 0.7, st.getMapColor(l, hit.getBlockPos()).col);
        if (loud) l.playSound(null, at.x, at.y, at.z, t.getBreakSound(), SoundSource.BLOCKS, 0.35f, t.getPitch() * (1.3f + l.getRandom().nextFloat() * 0.3f));
    }

    private static final Set<SoundType> METALS = Set.of(SoundType.METAL, SoundType.IRON, SoundType.COPPER, SoundType.NETHERITE_BLOCK, SoundType.ANVIL, SoundType.CHAIN);

    // ------------------------------------------------------------------ projectiles physiques : obus, spores, plasma. Rien n'est sauvegarde ; 64 au plus.
    private static final class Shell {
        final Shot shot;
        Vec3 at, speed;
        /** Missile guide : ce que visait le tireur, ou null. */
        final Entity target;
        double gone;

        Shell(Shot shot, Vec3 at, Vec3 speed, Entity target) { this.shot = shot; this.at = at; this.speed = speed; this.target = target; }
    }

    private static final List<Shell> SHELLS = new ArrayList<>();

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post e) {
        if (!SHELLS.isEmpty() && e.getLevel() instanceof ServerLevel l) SHELLS.removeIf(x -> x.shot.l() == l && !fly(x, l));
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent e) { SHELLS.clear(); STATES.clear(); }

    /** La creature ou le vehicule vise, a moins de trois degres du centre et en vue ; null sinon. */
    static Entity aimed(ServerLevel l, ServerPlayer p, double range) {
        Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
        Entity best = null;
        double near = 0.9985;
        for (Entity e : l.getEntities(p, new AABB(eye, eye.add(look.scale(Math.min(range, 200)))).inflate(6), e -> e.isAlive() && e.isPickable() && !friend(p, e))) {
            double c = e.getBoundingBox().getCenter().subtract(eye).normalize().dot(look);
            if (c > near && p.hasLineOfSight(e)) { near = c; best = e; }
        }
        return best;
    }

    /** Faux quand le projectile est fini. */
    private static boolean fly(Shell x, ServerLevel l) {
        if (x.target != null && x.target.isAlive() && x.gone > 3) { // il tourne d'une part de l'ecart a chaque tick et prend de la vitesse : une cible rapide peut encore l'esquiver
            Vec3 to = x.target.getBoundingBox().getCenter().subtract(x.at).normalize();
            x.speed = x.speed.normalize().lerp(to, 0.22).normalize().scale(Math.min(3, x.speed.length() * 1.04));
        }
        Vec3 a = x.at, b = a.add(x.speed);
        if (x.shot.p().isRemoved() || x.shot.p().level() != l || !l.isLoaded(BlockPos.containing(b))) return false;
        Vec3 seen = x.gone == 0 ? x.shot.muzzle() : a;
        Shot s = x.shot.moved(x.speed.normalize(), seen);
        Hit h = travel(s, a, b, x.gone, true);
        GunBehaviors.Behavior k = GunBehaviors.of(s.gun());
        if (s.gun().effect() != Effect.NONE) { Vec3 q = x.gone == 0 ? seen.lerp(h.to, 0.6) : seen; UraniumVfx.fx(l, "gun/flight/" + s.gun().effect().name().toLowerCase(java.util.Locale.ROOT), q, h.to.subtract(q), 1, s.color()); }
        k.onFlight(s, x.gone == 0 ? seen.lerp(h.to, 0.6) : seen, h.to); // pas de trainee devant les yeux du tireur
        x.gone += x.speed.length();
        if (h.stopped || x.gone >= s.range()) { land(s, h, true); return false; }
        x.at = b;
        x.speed = x.speed.add(0, -s.gun().data.gravity, 0);
        return true;
    }

    // ------------------------------------------------------------------ tireur : dispersion qui monte, bruit, douilles
    private static final class State { double bloom; long at, heard = -100; boolean sprint; }

    private static final Map<ServerPlayer, State> STATES = new WeakHashMap<>();

    private static State state(ServerPlayer p) { return STATES.computeIfAbsent(p, k -> new State()); }

    /** Facteur de dispersion de ce tir : 1 a l'arret pour le premier tir. Le tir suivant sera un peu moins precis. */
    public static double bloom(ServerPlayer p, Gun gun) {
        State s = state(p);
        GunData k = gun.data;
        long now = p.level().getGameTime();
        double held = Math.max(0, s.bloom - k.bloomDecay * (now - s.at)), f = 1 + held;
        s.bloom = Math.min(k.bloomMax, held + k.bloom);
        s.at = now;
        if (p.getKnownMovement().horizontalDistanceSqr() > 0.0025) f += k.moveSpread * (p.isSprinting() ? 2 : 1);
        if (!p.onGround()) f += k.moveSpread;
        return p.isCrouching() ? f * k.crouchSpread : f;
    }

    /** Une fois par tir, apres les projectiles. */
    public static void fired(ServerLevel l, ServerPlayer p, Gun gun, boolean aim, boolean silenced, int noise) {
        GunBehaviors.of(gun).onFire(l, p, gun);
        if (gun.data.flash + gun.data.smoke > 0) UraniumVfx.fx(l, silenced ? "gun/muzzle/silenced" : "gun/muzzle/" + gun.ammoId, muzzle(p, aim), p.getLookAngle(), Mth.clamp(0.55 + 0.45 * gun.data.flash, 0.5, 1.6), gun.data.flashColor);
        if (!gun.data.casingOnReload) casing(l, p, gun, aim, 1);
        alert(l, p, noise);
    }

    public static void reloading(ServerLevel l, ServerPlayer p, Gun gun, int spent) {
        GunBehaviors.reload(l, p, gun);
        if (gun.data.casingOnReload) { casing(l, p, gun, false, Math.min(spent, 8)); UraniumVfx.fx(l, "gun/reload/empty", muzzle(p, false)); }
    }

    /** Douilles : des miettes de l'objet nomme par la fiche, jetees a droite de l'arme. */
    private static void casing(ServerLevel l, ServerPlayer p, Gun gun, boolean aim, int n) {
        if (gun.data.casing.isEmpty()) return;
        var o = new ItemParticleOption(ParticleTypes.ITEM, BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, gun.data.casing)));
        Vec3 look = p.getLookAngle(), side = look.cross(new Vec3(0, 1, 0)).normalize(), at = p.getEyePosition().add(look.scale(1.15)).add(side.scale(aim ? 0.2 : 0.42)).add(0, -0.2, 0);
        var r = p.getRandom();
        for (int i = 0; i < n; i++) { Vec3 v = side.scale(0.14 + r.nextDouble() * 0.06).add(look.scale(-0.03)).add(0, 0.12 + r.nextDouble() * 0.06, 0); UraniumVfx.puffs(l, o, at.x, at.y, at.z, 0, v.x, v.y, v.z, 1); }
    }

    /** Les monstres proches entendent le tir : ceux qui voient le tireur l'attaquent, les autres viennent voir. Rayon : la moitie du bruit, une fois par seconde au plus. */
    private static void alert(ServerLevel l, ServerPlayer p, int noise) {
        State s = state(p);
        if (l.getGameTime() - s.heard < 20 || p.hasInfiniteMaterials()) return;
        s.heard = l.getGameTime();
        double r = Math.min(48, noise * 0.5);
        l.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(r), m -> m instanceof Enemy && !(m instanceof NeutralMob) && m.isAlive() && !m.isNoAi() && m.getTarget() == null && m.getMaxHealth() < 100 && m.distanceToSqr(p) <= r * r).stream()
                .sorted(Comparator.comparingDouble(m -> m.distanceToSqr(p))).limit(12).forEach(m -> { if (m.hasLineOfSight(p) && m.canAttack(p)) m.setTarget(p); else m.getNavigation().moveTo(p.getX(), p.getY(), p.getZ(), 1); });
    }

    /** Vrai au tick ou le joueur se met a courir. */
    public static boolean startedSprint(ServerPlayer p) {
        State s = state(p);
        boolean was = s.sprint;
        s.sprint = p.isSprinting();
        return s.sprint && !was;
    }
}
