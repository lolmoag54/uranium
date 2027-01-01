package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.mcreator.uranium.UraniumColossus.Colossus;

import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import org.jspecify.annotations.Nullable;

/**
 * Kaijus : creatures geantes a combattre en colosse (2026-12-31). Creatures originales, sur le theme du mod.
 *  - Testudon : tortue de basalte. Lente, solide. Bombes de corium annoncees par des cercles ; se referme (coups presque nuls), puis entre en eruption.
 *  - Ardevor : heron de cendre. Rapide, fragile. Rayon sonique en ligne droite ; s'envole et pique sur un cercle.
 *  - Pagurok : bernard-l'ermite dans une tour de refroidissement. Jet de vapeur qui repousse ; sa tour aspire, puis les pinces ecrasent.
 *  - Voltigar : salamandre de haute tension. La foudre tombe la ou se tenait sa cible ; ses isolateurs se dechargent en anneaux, pres puis loin.
 *  - Mycodon : paresseux mange par les champignons. Nuages de spores au sol ; il s'enracine et se soigne, sauf si on le frappe assez fort.
 * Chacun laisse un organe (UraniumGiants) a monter sur un colosse. En creatif : un oeuf d'apparition par espece.
 * Sous 40 % de vie, il enrage : plus rapide, plus fort, attaques speciales plus frequentes et plus larges.
 * Ils sortent de terre avec l'appat sismique, ou parfois tout seuls pendant qu'on pilote. Leur niveau de menace suit les ameliorations du colosse.
 * A pied, on les blesse quatre fois moins. Modeles et objet : tools/atelier/kaijus.js. Maillages lus et dessines par UraniumColossus.Client.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumKaiju {
    private UraniumKaiju() {}

    static final String LURE = "seismic_lure";
    /** Distance de sortie, distance minimale entre deux kaijus, et une chance sur RARE par minute de pilotage. */
    static final int AWAY = 40, APART = 160, RARE = 20;

    /** w, h : boite en blocs ; reach : allonge depuis le bord de la boite ; cycle : blocs par cycle de marche ; mouth : hauteur et avancee de la gueule (le cratere pour Testudon). */
    enum Species {
        TESTUDON(10, 14, 900, 0.17, 1.6f, 45, 6, 9, 13.5, 0, 0xFF7A1E, BossEvent.BossBarColor.RED),
        ARDEVOR(5.5f, 25, 600, 0.36, 4, 36, 8, 15, 20.8, 11, 0x5CC8FF, BossEvent.BossBarColor.BLUE),
        PAGUROK(11, 17, 760, 0.24, 2.4f, 52, 7, 7, 4.6, 6.5, 0x8FE04A, BossEvent.BossBarColor.GREEN),
        VOLTIGAR(8.5f, 9, 700, 0.3, 3.4f, 40, 9, 9, 4.2, 12, 0xB58CFF, BossEvent.BossBarColor.PURPLE),
        MYCODON(8, 22, 980, 0.2, 2.4f, 48, 9, 8, 20, 7.5, 0xFFB53D, BossEvent.BossBarColor.YELLOW);

        final String id = name().toLowerCase(Locale.ROOT), title = name().charAt(0) + id.substring(1);
        final float w, h, turn, damage;
        final int health, color;
        final double speed, reach, cycle, up, out;
        final BossEvent.BossBarColor bar;
        Species(float w, float h, int health, double speed, float turn, float damage, double reach, double cycle, double up, double out, int color, BossEvent.BossBarColor bar) {
            this.w = w; this.h = h; this.health = health; this.speed = speed; this.turn = turn; this.damage = damage; this.reach = reach; this.cycle = cycle; this.up = up; this.out = out; this.color = color; this.bar = bar;
        }
    }

    static final Map<Species, EntityType<Kaiju>> TYPES = new HashMap<>();

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.ENTITY_TYPE, h -> {
            for (Species s : Species.values()) {
                EntityType<Kaiju> t = EntityType.Builder.<Kaiju>of((type, level) -> new Kaiju(type, level, s), MobCategory.MONSTER).noLootTable().fireImmune().sized(s.w, s.h).clientTrackingRange(12).updateInterval(1)
                        .build(ResourceKey.create(Registries.ENTITY_TYPE, UraniumColossus.id(s.id)));
                TYPES.put(s, t);
                h.register(UraniumColossus.id(s.id), t);
            }
        });
    }

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent e) {
        TYPES.forEach((s, t) -> e.put(t, Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, s.health).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.STEP_HEIGHT, 3.1).add(Attributes.FOLLOW_RANGE, 96).build()));
    }

    // ================================================================== apparition
    /** Un endroit a ciel ouvert, charge, a peu pres au niveau de « from », a « away » blocs. */
    static @Nullable Vec3 spot(ServerLevel l, Vec3 from, double away) {
        float first = l.getRandom().nextInt(360);
        for (int i = 0; i < 16; i++) {
            BlockPos q = BlockPos.containing(from.add(UraniumBosses.dir(first + i * 22.5f).scale(away)));
            if (!l.isLoaded(q)) continue;
            BlockPos top = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, q);
            if (Math.abs(top.getY() - from.y) <= 14) return Vec3.atBottomCenterOf(top);
        }
        return null;
    }

    static boolean near(ServerLevel l, Vec3 at) { return !l.getEntitiesOfClass(Kaiju.class, new AABB(at, at).inflate(APART), LivingEntity::isAlive).isEmpty(); }

    /** s : espece voulue, ou null au hasard. */
    static boolean summon(ServerLevel l, Vec3 from, @Nullable Species s) {
        Vec3 at = spot(l, from, AWAY);
        if (at == null) return false;
        if (s == null) s = Species.values()[l.getRandom().nextInt(Species.values().length)];
        Kaiju k = new Kaiju(TYPES.get(s), l, s);
        k.threat(level(l, from));
        Vec3 d = from.subtract(at);
        k.snapTo(at.x, at.y, at.z, (float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG), 0);
        k.start(Kaiju.RISE);
        l.addFreshEntity(k);
        for (ServerPlayer p : l.players()) if (p.distanceToSqr(at) < 128 * 128) {
            UraniumColossus.say(p, "SEISMIC ALERT: " + k.title(), ChatFormatting.RED);
            UraniumBosses.sound(l, p.position(), "block.bell.resonate", 2, 0.5f);
        }
        return true;
    }

    /** La menace suit le meilleur colosse des environs. */
    private static int level(ServerLevel l, Vec3 at) {
        int n = 0;
        for (Colossus c : l.getEntitiesOfClass(Colossus.class, new AABB(at, at).inflate(96))) n = Math.max(n, Math.max(c.tier(0), c.tier(1)));
        return n;
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void lure(PlayerInteractEvent.RightClickBlock e) {
        if (e.isCanceled() || !UraniumBosses.holds(e.getItemStack(), LURE)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l)) return;
        Vec3 at = Vec3.atBottomCenterOf(e.getPos().above());
        String no = l.getDifficulty() == Difficulty.PEACEFUL ? "Nothing answers in peaceful difficulty" : near(l, at) ? "A kaiju is already here" : summon(l, at, UraniumGiants.organ(p.getOffhandItem())) ? null : "It needs open ground, under the sky";
        if (no != null) { UraniumColossus.say(p, no, ChatFormatting.YELLOW); return; }
        e.getItemStack().consume(1, p);
        UraniumBosses.fx(l, UraniumBosses.RING, at.add(0, 0.2, 0), 1, 24, 1, 30, UraniumVfx.FIRE);
        UraniumBosses.sound(l, at, "entity.warden.sonic_boom", 3, 0.5f);
    }

    /** Un colosse qui marche s'entend de loin : chaque minute de pilotage, une chance sur RARE. */
    @SubscribeEvent
    public static void noise(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 1200 != 0 || !(p.getVehicle() instanceof Colossus v) || !v.linked() || v.dock() != UraniumColossus.FREE) return;
        ServerLevel l = p.level();
        if (l.getDifficulty() != Difficulty.PEACEFUL && l.getGameRules().get(GameRules.SPAWN_MONSTERS) && l.getRandom().nextInt(RARE) == 0 && !near(l, v.position())) summon(l, v.position(), null);
    }

    // ================================================================== la creature
    public static final class Kaiju extends Monster {
        /** ACT : numero * 8 + geste. LEVEL : menace, de 0 a 5, + RAGE. */
        private static final EntityDataAccessor<Integer> ACT = SynchedEntityData.defineId(Kaiju.class, EntityDataSerializers.INT), LEVEL = SynchedEntityData.defineId(Kaiju.class, EntityDataSerializers.INT);
        static final int BITE = 1, STOMP = 2, SPECIAL = 3, RISE = 4, STAGGER = 5, POWER = 6, ROAR = 7;
        static final int[] TIME = {0, 26, 42, 70, 60, 40, 0, 50}, POWERS = {100, 66, 84, 104, 112};
        /** Eruption de Testudon, envol et impact d'Ardevor, ecrasement de Pagurok, premiere decharge de Voltigar, floraison de Mycodon. */
        static final int ERUPT = 84, FLY = 16, DIVE = 46, CRUSH = 66, SURGE = 50, BLOOM = 94;
        private static final int RAGE = 8;
        static final int BITE_HIT = 12, STOMP_HIT = 22, DYING = 70;

        final Species kind;
        /** Creee au premier regard : avant, l'UUID lu dans la sauvegarde n'est pas encore pose, et le cockpit reconnait la barre par lui. */
        private @Nullable ServerBossEvent bar;
        int actTicks, seenAct;
        private int rest = 20, charge = 100, stuck;
        /** provoked : jusqu'a quand il ne voit que le colosse qui l'a nargue. hurt : degats recus pendant la floraison. */
        private long provoked;
        private float hurt;
        /** Alterne les deux capacites. */
        private boolean flip;
        private double pace;
        /** Coups de colosse encaisses avant de chanceler. */
        private float poise;
        private Vec3 shove = Vec3.ZERO, aim = Vec3.ZERO;
        private final List<Vec3> marks = new ArrayList<>();
        // images
        float stride, strideO, amp, ampO;

        Kaiju(EntityType<? extends Kaiju> type, Level level, Species s) {
            super(type, level);
            kind = s;
            xpReward = 500;
        }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder b) {
            super.defineSynchedData(b);
            b.define(ACT, 0).define(LEVEL, 0);
        }

        @Override protected void addAdditionalSaveData(ValueOutput o) { super.addAdditionalSaveData(o); o.putInt("threat", threat()); }
        @Override protected void readAdditionalSaveData(ValueInput i) { super.readAdditionalSaveData(i); threat(i.getIntOr("threat", 0)); }

        @Override protected net.minecraft.network.chat.Component getTypeName() { return net.minecraft.network.chat.Component.literal(kind.title); }

        /** Oeuf, commande ou generateur : il sort de terre, comme avec l'appat. */
        @Override
        public net.minecraft.world.entity.@Nullable SpawnGroupData finalizeSpawn(net.minecraft.world.level.ServerLevelAccessor l, net.minecraft.world.DifficultyInstance d, net.minecraft.world.entity.EntitySpawnReason why, net.minecraft.world.entity.@Nullable SpawnGroupData g) {
            threat(UraniumKaiju.level(l.getLevel(), position()));
            if (act() == 0) start(RISE);
            return super.finalizeSpawn(l, d, why, g);
        }

        /** Corne d'un colosse : pendant dix secondes, c'est lui qu'il veut. */
        void provoke(ServerPlayer p) {
            if (!valid(p)) return;
            setTarget(p);
            provoked = level().getGameTime() + 200;
        }

        int act() { return entityData.get(ACT) & 7; }
        int threat() { return entityData.get(LEVEL) & 7; }
        boolean raging() { return (entityData.get(LEVEL) & RAGE) != 0; }
        private int time(int k) { return k == POWER ? POWERS[kind.ordinal()] : TIME[k]; }
        /** Le gros de la capacite : rien ne l'interrompt. */
        private boolean firm() { int k = act(); return k == RISE || k == ROAR || k == POWER && (kind == Species.TESTUDON ? actTicks < ERUPT : kind == Species.ARDEVOR && actTicks >= FLY && actTicks <= DIVE); }
        /** La charge d'un colosse le fait chanceler. */
        void reel(ServerLevel l) {
            if (!isAlive() || firm() || act() == STAGGER) return;
            poise = 0;
            start(STAGGER);
            UraniumBosses.sound(l, position(), "entity.ravager.stunned", 4, 0.5f);
            UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 1.2, 0, 0, 14, 0);
        }
        void threat(int n) { entityData.set(LEVEL, Mth.clamp(n, 0, 5)); }
        String title() { return getName().getString() + ", threat level " + (threat() + 1) + (raging() ? ", enraged" : ""); }
        void start(int k) { entityData.set(ACT, ((entityData.get(ACT) >> 3) + 1 & 0xFFFF) << 3 | k); actTicks = 0; }

        @Override public boolean isPushable() { return false; }
        @Override protected void pushEntities() {}
        @Override public boolean canBeCollidedWith(@Nullable Entity e) { return e instanceof Colossus && isAlive(); }
        @Override public boolean isPushedByFluid() { return false; }
        @Override public boolean isAffectedByFluids() { return false; }
        @Override public boolean canUsePortal(boolean ignorePassenger) { return false; }
        @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 192 * 192; }
        @Override protected @Nullable SoundEvent getHurtSound(DamageSource s) { return SoundEvents.RAVAGER_HURT; }
        @Override protected @Nullable SoundEvent getDeathSound() { return SoundEvents.ENDER_DRAGON_GROWL; }
        @Override protected float getSoundVolume() { return 4; }
        @Override public float getVoicePitch() { return 0.45f; }
        @Override public void startSeenByPlayer(ServerPlayer p) { super.startSeenByPlayer(p); if (bar == null) bar = new ServerBossEvent(getUUID(), net.minecraft.network.chat.Component.literal(title()), kind.bar, BossEvent.BossBarOverlay.NOTCHED_10); bar.addPlayer(p); }
        @Override public void stopSeenByPlayer(ServerPlayer p) { super.stopSeenByPlayer(p); if (bar != null) bar.removePlayer(p); }

        private Vec3 fwd() { return UraniumBosses.dir(getYRot()); }
        private Vec3 mouth() { return position().add(fwd().scale(kind.out)).add(0, kind.up, 0); }
        /** Ce qu'il vise vraiment : le colosse autour du pilote. */
        private static Entity body(LivingEntity e) { return e.getVehicle() instanceof Colossus v ? v : e; }

        // -------------------------------------------------------------- degats recus
        @Override
        public boolean hurtServer(ServerLevel l, DamageSource src, float amount) {
            if (!src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                if (act() == RISE || src.getEntity() == null) return false; // mur, chute, lave : rien
                if (act() == POWER && kind == Species.TESTUDON && actTicks > 10 && actTicks < ERUPT) { // referme : la carapace prend tout
                    amount *= 0.15f;
                    UraniumBosses.sound(l, position(), "block.anvil.land", 3, 1.3f);
                }
                if (src.getEntity().getVehicle() instanceof Colossus v) {
                    amount /= (float) Math.pow(UraniumColossus.POWER[threat()], 0.75); // un meilleur colosse gagne plus vite, sans tuer en trois coups
                    poise += amount;
                    Vec3 d = position().subtract(v.position()).multiply(1, 0, 1);
                    if (amount > 12) shove = d.normalize().scale(0.45);
                } else amount *= 0.25f;
            }
            boolean hit = super.hurtServer(l, src, amount);
            if (hit && act() == POWER && kind == Species.MYCODON && actTicks < BLOOM && (hurt += amount) > getMaxHealth() * 0.07f) { reel(l); return true; } // floraison interrompue
            if (hit && poise > kind.health * 0.22f) reel(l);
            return hit;
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel l, DamageSource src, boolean byPlayer) {
            super.dropCustomDeathLoot(l, src, byPlayer);
            spawnAtLocation(l, new ItemStack(UraniumBosses.item("steel_plate"), 12 + random.nextInt(9)));
            spawnAtLocation(l, new ItemStack(UraniumBosses.item("enricheduranium"), 6 + random.nextInt(5)));
            spawnAtLocation(l, new ItemStack(Items.DIAMOND, 2 + random.nextInt(4)));
            spawnAtLocation(l, new ItemStack(UraniumBosses.item(UraniumGiants.ORGANS[kind.ordinal()])));
            String[] metal = {"thoriumingot", "thoriumingot", "enricheduranium", "radiumingot", "poloniumingot", "plutoniumingot"};
            spawnAtLocation(l, new ItemStack(UraniumBosses.item(metal[threat()]), 3 + random.nextInt(4)));
        }

        /** Il s'effondre, puis s'enfonce. */
        @Override
        protected void tickDeath() {
            deathTime++;
            noPhysics = false; // tue en plein vol
            if (!(level() instanceof ServerLevel l)) return;
            if (deathTime == 24) {
                UraniumBosses.sound(l, position(), "entity.generic.explode", 5, 0.4f);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 2, 0, 0, 24, 0);
                UraniumVfx.play(l, UraniumVfx.DUST, position(), new Vec3(0, 0.3, 0), 7, UraniumVfx.STEEL);
            }
            if (deathTime < DYING || isRemoved()) return;
            UraniumVfx.play(l, UraniumVfx.BLAST, position().add(0, 1, 0), new Vec3(0, 1, 0), 5, kind.color);
            remove(RemovalReason.KILLED);
        }

        // -------------------------------------------------------------- chaque tick
        @Override
        public void tick() {
            super.tick();
            if (level().isClientSide()) images();
            else if (bar != null) bar.setProgress(Mth.clamp(getHealth() / getMaxHealth(), 0, 1));
        }

        @Override
        protected void customServerAiStep(ServerLevel l) {
            super.customServerAiStep(l);
            if (poise > 0) poise -= 0.15f;
            if (rest > 0) rest--;
            if (charge > 0) charge = Math.max(0, charge - (raging() ? 2 : 1));
            if (!raging() && getHealth() < getMaxHealth() * 0.4f && !firm() && act() != POWER) rage(l);
            if (raging() && tickCount % 5 == 0) UraniumVfx.play(l, UraniumVfx.VAPOR, position().add((random.nextDouble() - 0.5) * kind.w, kind.h * (0.4 + 0.4 * random.nextDouble()), (random.nextDouble() - 0.5) * kind.w), new Vec3(0, 0.3, 0), 3, kind.color);
            if (tickCount % 20 == 0 && l.getGameTime() >= provoked || getTarget() == null) setTarget(l.players().stream().filter(this::valid).min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null));
            LivingEntity seen = getTarget();
            double want = 0;
            if (act() != 0) perform(l, seen);
            else if (seen != null) want = hunt(l, seen);
            pace = Mth.lerp(0.12, pace, want);
            shove = shove.scale(0.85);
            Vec3 go = fwd().scale(pace).add(shove);
            double up = getDeltaMovement().y;
            if (noPhysics = act() == POWER && kind == Species.ARDEVOR && actTicks >= FLY && actTicks < DIVE) { setDeltaMovement(flight()); return; }
            if (horizontalCollision && want > 0) {
                UraniumColossus.Colossus.trample(l, this, kind.w, kind.h);
                if (++stuck % 20 == 0 && onGround()) up = 0.9;
            } else if (stuck > 0) stuck--;
            setDeltaMovement(go.x, up, go.z);
            if (onGround() && pace > 0.05 && tickCount % Math.max(6, (int) (kind.cycle / 2 / pace)) == 0) {
                UraniumBosses.sound(l, position(), "entity.warden.step", 3, 0.4f);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 0.3, 0, 0, 6, 0);
                UraniumVfx.play(l, UraniumVfx.DUST, position(), new Vec3(0, 0.15, 0), 3, UraniumVfx.STEEL);
            }
        }

        /** En creatif, il laisse le joueur tranquille a pied, mais se bat contre son colosse. */
        private boolean valid(@Nullable LivingEntity e) { return e instanceof ServerPlayer p && p.isAlive() && (!p.isCreative() || p.getVehicle() instanceof Colossus) && !p.isSpectator() && p.level() == level() && distanceToSqr(p) < 96 * 96; }

        @Override protected @Nullable LivingEntity asValidTarget(@Nullable LivingEntity e) { return valid(e) ? e : null; }

        private void face(Vec3 at, float max) {
            Vec3 d = at.subtract(position());
            if (d.horizontalDistanceSqr() < 0.5) return;
            float to = (float) (Mth.atan2(-d.x, d.z) * Mth.RAD_TO_DEG), y = getYRot() + Mth.clamp(Mth.wrapDegrees(to - getYRot()), -max, max);
            setYRot(y); setYBodyRot(y); setYHeadRot(y);
        }

        /** Poursuite. Rend la vitesse voulue. */
        private double hunt(ServerLevel l, LivingEntity seen) {
            Entity e = body(seen);
            Vec3 d = e.position().subtract(position());
            double gap = d.horizontalDistance() - (kind.w + e.getBbWidth()) / 2;
            face(e.position(), kind.turn);
            if (stuck > 100 || gap > 60) { // relief ou batiment infranchissable : il replonge et ressort plus pres
                Vec3 q = spot(l, e.position(), 26);
                stuck = 0;
                if (q != null) { snapTo(q.x, q.y, q.z, getYRot(), 0); face(e.position(), 180); start(RISE); return 0; }
            }
            boolean ahead = d.horizontalDistance() < 1 || d.multiply(1, 0, 1).normalize().dot(fwd()) > 0.85;
            boolean power = switch (kind) { case TESTUDON -> gap < 16; case ARDEVOR -> gap < 44; case PAGUROK -> ahead && gap < 26; case VOLTIGAR -> gap < 22; case MYCODON -> getHealth() < getMaxHealth() * 0.85f; };
            if (rest == 0 && charge == 0 && power && (flip || gap <= 6)) { flip = false; charge = 150; start(POWER); }
            else if (rest == 0 && gap < kind.reach) {
                if (random.nextInt(3) == 0) start(STOMP); else if (ahead) start(BITE);
            } else if (rest == 0 && charge == 0 && ahead && gap > 6 && gap < 44) { flip = true; charge = 150; start(SPECIAL); }
            if (gap < kind.reach * 0.5) return -kind.speed * 0.6; // trop pres : la tete entrerait dans le cockpit
            return gap > kind.reach * 0.85 && act() == 0 ? kind.speed * (raging() ? 1.25 : 1) * (ahead ? 1 : 0.4) : 0;
        }

        private void perform(ServerLevel l, @Nullable LivingEntity seen) {
            int k = act(), t = ++actTicks;
            Entity e = seen == null ? null : body(seen);
            if (k == RISE) rise(l, t);
            else if (k == BITE) {
                if (t < BITE_HIT - 3 && e != null) face(e.position(), kind.turn);
                if (t == 3) UraniumBosses.sound(l, mouth(), "entity.ravager.roar", 3, 0.5f);
                if (t == BITE_HIT) bite(l);
            } else if (k == STOMP) {
                double r = kind.w / 2 + kind.reach + 3;
                if (t == 2) { UraniumBosses.fx(l, UraniumBosses.CIRCLE, position().add(0, 0.1, 0), r, 0, 0, STOMP_HIT - 2, kind.color); UraniumBosses.sound(l, position(), "entity.ravager.roar", 4, 0.4f); }
                if (t == STOMP_HIT) {
                    blast(l, position(), r, 0.8f, 0.9);
                    UraniumBosses.fx(l, UraniumBosses.RING, position().add(0, 0.2, 0), 2, r + 4, 1.4, 14, kind.color);
                    UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 2, 0, 0, 20, 0);
                    UraniumVfx.play(l, UraniumVfx.DUST, position(), new Vec3(0, 0.3, 0), 7, UraniumVfx.STEEL);
                    UraniumBosses.sound(l, position(), "entity.generic.explode", 5, 0.45f);
                }
            } else if (k == ROAR) {
                if (t == 12) {
                    UraniumBosses.sound(l, mouth(), "entity.ender_dragon.growl", 6, 0.4f);
                    UraniumBosses.fx(l, UraniumBosses.SPHERE, position().add(0, kind.h / 2, 0), 2, 22, 0, 18, kind.color);
                    UraniumBosses.fx(l, UraniumBosses.RING, position().add(0, 0.2, 0), 2, 22, 2, 18, kind.color);
                    UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 1.6, 0, 0, 30, 0);
                    for (Entity x : victims(l, getBoundingBox().inflate(12))) { x.push(x.position().subtract(position()).multiply(1, 0, 1).normalize().scale(1.4).add(0, 0.4, 0)); x.hurtMarked = true; }
                }
            } else if (k == POWER) switch (kind) {
                case TESTUDON -> shell(l, t, e);
                case ARDEVOR -> dive(l, t, e);
                case PAGUROK -> draft(l, t);
                case VOLTIGAR -> surge(l, t);
                case MYCODON -> bloom(l, t);
            } else if (k == SPECIAL) switch (kind) {
                case TESTUDON -> bombs(l, t, e);
                case ARDEVOR -> beam(l, t, e);
                case PAGUROK -> steam(l, t, e);
                case VOLTIGAR -> storm(l, t, e);
                case MYCODON -> spores(l, t, e);
            }
            if (t < time(k) || act() != k) return;
            entityData.set(ACT, entityData.get(ACT) & ~7);
            rest = 14 + random.nextInt(14);
        }

        private void rage(ServerLevel l) {
            entityData.set(LEVEL, entityData.get(LEVEL) | RAGE);
            poise = 0;
            charge = 40;
            start(ROAR);
            if (bar != null) bar.setName(net.minecraft.network.chat.Component.literal(title()));
        }

        // -------------------------------------------------------------- capacites
        private Vec3 floor(ServerLevel l, Vec3 q) { return new Vec3(q.x, UraniumBosses.ground(l, q.x, q.y + 2, q.z), q.z); }

        /** Testudon se referme : frapper ne sert a rien. Puis tout sort d'un coup, autour de lui et sous sa cible. */
        private void shell(ServerLevel l, int t, @Nullable Entity e) {
            if (t == 4) UraniumBosses.sound(l, position(), "block.piston.contract", 5, 0.4f);
            if (t < ERUPT && t % 8 == 0) UraniumVfx.play(l, UraniumVfx.EMBERS, position().add(0, kind.h * 0.8, 0), new Vec3(0, 0.4, 0), 4, kind.color);
            if (t == ERUPT - 34) {
                UraniumBosses.sound(l, position(), "entity.warden.sonic_charge", 5, 0.5f);
                UraniumBosses.fx(l, UraniumBosses.CIRCLE, position().add(0, 0.1, 0), 15, 0, 0, 34, kind.color);
                marks.clear();
                Vec3 to = e == null ? position() : e.position();
                for (int i = 0; i < (raging() ? 8 : 5); i++) {
                    Vec3 q = floor(l, i == 0 ? to : position().add(UraniumBosses.dir(random.nextInt(360)).scale(17 + random.nextInt(14))));
                    marks.add(q);
                    UraniumBosses.fx(l, UraniumBosses.CIRCLE, q.add(0, 0.1, 0), 4, 0, 0, 34, kind.color);
                }
            }
            if (t != ERUPT) return;
            blast(l, position(), 15, 1.1f, 1.3);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, position().add(0, kind.h * 0.5, 0), 4, 34, 0, 20, kind.color);
            UraniumBosses.fx(l, UraniumBosses.RING, position().add(0, 0.2, 0), 3, 18, 2, 14, kind.color);
            UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 2.4, 0, 0, 26, 0);
            UraniumBosses.sound(l, position(), "entity.generic.explode", 6, 0.4f);
            for (Vec3 q : marks) {
                UraniumBosses.fx(l, UraniumBosses.PILLAR, q, 2, 20, 0, 16, kind.color);
                UraniumVfx.play(l, UraniumVfx.BLAST, q, new Vec3(0, 1, 0), 3.5, kind.color);
                if (q.distanceToSqr(position()) > 15 * 15) blast(l, q, 4, 0.6f, 0.6);
            }
        }

        /** Ardevor monte hors de portee, puis tombe sur le cercle. Il suffit d'en sortir. */
        private void dive(ServerLevel l, int t, @Nullable Entity e) {
            if (t < FLY && e != null) face(e.position(), kind.turn);
            if (t == FLY) {
                aim = floor(l, landing(e));
                UraniumBosses.sound(l, position(), "entity.ender_dragon.flap", 6, 0.5f);
                UraniumVfx.play(l, UraniumVfx.DUST, position(), new Vec3(0, 0.3, 0), 6, UraniumVfx.STEEL);
            }
            if (t > FLY && t <= 26 && e != null) aim = floor(l, landing(e));
            if (t == 26) { UraniumBosses.fx(l, UraniumBosses.CIRCLE, aim.add(0, 0.1, 0), 10, 0, 0, DIVE - 26, kind.color); UraniumBosses.sound(l, aim, "entity.phantom.swoop", 6, 0.4f); }
            if (t != DIVE) return;
            snapTo(aim.x, aim.y, aim.z, getYRot(), 0);
            setDeltaMovement(Vec3.ZERO);
            blast(l, aim, 10, 1.3f, 1.2);
            UraniumBosses.fx(l, UraniumBosses.RING, aim.add(0, 0.2, 0), 2, raging() ? 20 : 14, 1.8, 14, kind.color);
            UraniumBosses.fx(l, UraniumBosses.SHAKE, aim, 2.2, 0, 0, 22, 0);
            UraniumVfx.play(l, UraniumVfx.BLAST, aim, new Vec3(0, 1, 0), 6, kind.color);
            UraniumBosses.sound(l, aim, "entity.generic.explode", 6, 0.5f);
            if (raging()) blast(l, aim, 18, 0.4f, 0.8); // l'onde continue
        }

        /** Juste devant la cible, de son cote : pas dedans. */
        private Vec3 landing(@Nullable Entity e) {
            if (e == null) return position();
            Vec3 d = position().subtract(e.position()).multiply(1, 0, 1);
            return e.position().add((d.lengthSqr() < 1 ? fwd().scale(-1) : d.normalize()).scale((kind.w + e.getBbWidth()) / 2 + kind.reach * 0.8));
        }

        /** Vitesse en vol : monter, passer au-dessus du cercle, tomber dessus pile a DIVE. */
        private Vec3 flight() {
            Vec3 to = aim.subtract(position());
            if (actTicks < 28) return new Vec3(0, 2.4, 0);
            if (actTicks < 40) return to.multiply(1, 0, 1).scale(1.0 / (40 - actTicks));
            return to.scale(1.0 / (DIVE - actTicks));
        }

        /** La tour de Pagurok aspire tout ce qui est devant ; un colosse qui recule ou charge s'en sort. */
        private void draft(ServerLevel l, int t) {
            Vec3 d = fwd(), near = position().add(d.scale(kind.w / 2 + 3));
            double r = kind.w / 2 + 9;
            if (t == 2) { UraniumBosses.sound(l, mouth(), "entity.warden.sonic_charge", 5, 0.4f); UraniumBosses.fx(l, UraniumBosses.IMPLODE, position().add(0, kind.h * 0.8, 0), 16, 0, 0, CRUSH, kind.color); }
            if (t > 14 && t < CRUSH) {
                double pull = raging() ? 0.055 : 0.042;
                for (Entity x : victims(l, getBoundingBox().inflate(34, 6, 34))) {
                    Vec3 to = near.subtract(x.position()).multiply(1, 0, 1);
                    if (to.lengthSqr() < 4 || to.normalize().dot(d) > -0.2 && to.length() > r) continue; // derriere lui, rien
                    x.push(to.normalize().scale(x instanceof Colossus ? pull : pull * 1.6));
                    x.hurtMarked = true;
                }
                if (t % 4 == 0) {
                    Vec3 v = d.yRot((random.nextFloat() - 0.5f) * 1.2f), q = position().add(v.scale(12 + random.nextInt(16))).add(0, 2 + random.nextInt(8), 0);
                    UraniumVfx.play(l, UraniumVfx.STREAM, q, v.scale(-1), 4, kind.color);
                    UraniumBosses.sound(l, mouth(), "entity.breeze.inhale", 4, 0.4f);
                }
            }
            if (t == CRUSH - 24) UraniumBosses.fx(l, UraniumBosses.CIRCLE, near.add(0, 0.1, 0), r, 0, 0, 24, kind.color);
            if (t != CRUSH) return;
            blast(l, near, r, 1.3f, 1.4);
            UraniumVfx.play(l, UraniumVfx.BLAST, near, new Vec3(0, 1, 0), 5, kind.color);
            UraniumBosses.fx(l, UraniumBosses.RING, near.add(0, 0.2, 0), 2, r + 3, 1.6, 12, kind.color);
            UraniumBosses.fx(l, UraniumBosses.SHAKE, near, 2, 0, 0, 20, 0);
            UraniumBosses.sound(l, near, "block.anvil.land", 6, 0.3f);
        }

        /** Le haut de son isolateur central. */
        private Vec3 pylon() { return position().add(0, 11.4, 0).add(fwd().scale(0.6)); }

        /** Voltigar : un cercle sous sa cible tous les huit ticks, la foudre y tombe dix-huit ticks plus tard. Il suffit de ne pas s'arreter. */
        private void storm(ServerLevel l, int t, @Nullable Entity e) {
            if (e != null) face(e.position(), kind.turn * 0.5f);
            if (t == 1) marks.clear();
            if (t == 2) UraniumBosses.sound(l, mouth(), "block.beacon.activate", 5, 1.7f);
            int every = raging() ? 5 : 8;
            if (t >= 10 && t <= 46 && (t - 10) % every == 0 && e != null) {
                Vec3 q = floor(l, e.position());
                marks.add(q);
                UraniumBosses.fx(l, UraniumBosses.CIRCLE, q.add(0, 0.1, 0), 4.5, 0, 0, 18, kind.color);
                UraniumVfx.play(l, UraniumVfx.CRACKLE, pylon(), new Vec3(0, 1, 0), 4, kind.color);
            }
            int i = (t - 28) / every;
            if (t < 28 || (t - 28) % every != 0 || i >= marks.size()) return;
            Vec3 q = marks.get(i);
            UraniumBosses.bolt(l, pylon(), q.add(0, 24, 0), 6, kind.color);
            UraniumBosses.bolt(l, q.add(0, 24, 0), q, 8, kind.color);
            UraniumVfx.play(l, UraniumVfx.CRACKLE, q, new Vec3(0, 1, 0), 5, kind.color);
            UraniumBosses.sound(l, q, "entity.lightning_bolt.impact", 4, 0.9f);
            blast(l, q, 4.5, 0.5f, 0.3);
        }

        /** Trois decharges : le disque autour de lui, la couronne dehors, puis le disque encore (et la couronne s'il enrage). Chaque zone est montree avant. */
        private void surge(ServerLevel l, int t) {
            double in = 13, out = 27;
            if (t == 2) { UraniumBosses.sound(l, position(), "entity.warden.sonic_charge", 5, 1.3f); UraniumBosses.fx(l, UraniumBosses.IMPLODE, pylon(), 12, 0, 0, SURGE, kind.color); }
            if (t < SURGE && t % 6 == 0) UraniumVfx.play(l, UraniumVfx.CRACKLE, pylon(), new Vec3(0, 1, 0), 5, kind.color);
            for (int i = 0; i < (raging() ? 4 : 3); i++) {
                int at = SURGE + i * 14;
                boolean far = i % 2 == 1;
                if (t == at - 14) UraniumBosses.fx(l, far ? UraniumBosses.RING : UraniumBosses.CIRCLE, position().add(0, 0.1, 0), far ? in : in, far ? out : 0, far ? 0.8 : 0, 14, kind.color);
                if (t != at) continue;
                for (Entity x : victims(l, getBoundingBox().inflate(out))) {
                    double d = x.position().subtract(position()).horizontalDistance() + (far ? x.getBbWidth() / 2 : -x.getBbWidth() / 2);
                    if (far ? d <= in || d > out + x.getBbWidth() : d > in || Math.abs(x.getY() - getY()) > 12) continue;
                    strike(l, x, 0.7f, x.position().subtract(position()).multiply(1, 0, 1).normalize().scale(0.5));
                    UraniumBosses.bolt(l, pylon(), x.getBoundingBox().getCenter(), 8, kind.color);
                }
                for (int k = 0; k < 10; k++) UraniumBosses.bolt(l, pylon(), floor(l, position().add(UraniumBosses.dir(k * 36 + random.nextInt(20)).scale(far ? in + 2 + random.nextInt(12) : 4 + random.nextInt(8)))), 7, kind.color);
                UraniumBosses.fx(l, UraniumBosses.RING, position().add(0, 0.2, 0), far ? in : 2, far ? out : in, 1.6, 9, kind.color);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 1.4, 0, 0, 12, 0);
                UraniumBosses.sound(l, position(), "entity.lightning_bolt.thunder", 5, 1.2f);
            }
        }

        /** Mycodon secoue son dos : des nuages de spores restent au sol. Ils rongent ceux qui y restent. */
        private void spores(ServerLevel l, int t, @Nullable Entity e) {
            if (e != null) face(e.position(), kind.turn * 0.5f);
            if (t == 8) {
                marks.clear();
                UraniumBosses.sound(l, position(), "entity.ravager.roar", 4, 0.3f);
                for (int i = 0; i < (raging() ? 8 : 5); i++) {
                    Vec3 q = floor(l, e != null && i == 0 ? e.position() : (e == null ? position() : e.position()).add(UraniumBosses.dir(random.nextInt(360)).scale(6 + random.nextInt(9))));
                    marks.add(q);
                    UraniumBosses.fx(l, UraniumBosses.CIRCLE, q.add(0, 0.1, 0), 6, 0, 0, 20, kind.color);
                }
            }
            if (t == 28) for (Vec3 q : marks) {
                UraniumBosses.fx(l, UraniumBosses.CLOUD, q.add(0, 0.05, 0), 6, 0, 0, 54, kind.color);
                UraniumVfx.play(l, UraniumVfx.VAPOR, q.add(0, 2, 0), new Vec3(0, 0.3, 0), 6, kind.color);
                UraniumBosses.sound(l, q, "entity.puffer_fish.blow_out", 4, 0.4f);
            }
            if (t < 28 || t % 7 != 0) return;
            java.util.Set<Entity> done = new java.util.HashSet<>(); // deux nuages qui se touchent ne comptent qu'une fois
            for (Vec3 q : marks) for (Entity x : victims(l, new AABB(q, q).inflate(6, 5, 6))) {
                if (x.position().subtract(q).horizontalDistance() > 6 + x.getBbWidth() / 2 || !done.add(x)) continue;
                strike(l, x, 0.22f, Vec3.ZERO);
                if (x instanceof LivingEntity v) v.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 60));
            }
        }

        /** Il s'enracine et se soigne. Assez de degats le deterrent (hurtServer) ; sinon la floraison eclate. */
        private void bloom(ServerLevel l, int t) {
            if (t == 1) hurt = 0;
            if (t == 2) { UraniumBosses.sound(l, position(), "entity.warden.dig", 5, 0.4f); UraniumBosses.fx(l, UraniumBosses.CIRCLE, position().add(0, 0.1, 0), 16, 0, 0, BLOOM, kind.color); }
            if (t > 14 && t < BLOOM) {
                setHealth(Math.min(getMaxHealth(), getHealth() + getMaxHealth() * 0.0014f));
                if (t % 8 == 0) {
                    UraniumVfx.play(l, UraniumVfx.EMBERS, position().add(0, kind.h * 0.5, 0), new Vec3(0, 0.3, 0), 6, kind.color);
                    UraniumBosses.fx(l, UraniumBosses.RING, position().add(0, 0.2, 0), 14, 3, 0.8, 12, kind.color);
                    UraniumBosses.sound(l, position(), "block.beacon.ambient", 4, 0.6f);
                }
            }
            if (t != BLOOM) return;
            blast(l, position(), 16, 0.9f, 1.2);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, position().add(0, 2, 0), 2, 16, 0, 16, kind.color);
            UraniumBosses.fx(l, UraniumBosses.CLOUD, position().add(0, 0.05, 0), 16, 0, 0, 40, kind.color);
            UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 2, 0, 0, 20, 0);
            UraniumBosses.sound(l, position(), "entity.generic.explode", 5, 0.5f);
        }

        private void rise(ServerLevel l, int t) {
            if (t % 5 == 1 && t < 46) {
                Vec3 q = position().add(UraniumBosses.dir(random.nextInt(360)).scale(kind.w * 0.5));
                UraniumVfx.play(l, UraniumVfx.DUST, q, new Vec3(0, 0.4, 0), 5, UraniumVfx.STEEL);
                UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 0.7, 0, 0, 8, 0);
                UraniumBosses.sound(l, position(), "entity.warden.dig", 4, 0.5f);
            }
            if (t == 48) {
                UraniumBosses.sound(l, position(), "entity.ender_dragon.growl", 6, 0.5f);
                UraniumBosses.fx(l, UraniumBosses.RING, position().add(0, 0.2, 0), 2, 20, 1.2, 18, kind.color);
            }
        }

        // -------------------------------------------------------------- coups
        private List<Entity> victims(ServerLevel l, AABB box) { return l.getEntities(this, box, e -> e.isAlive() && !(e instanceof Kaiju) && (e instanceof LivingEntity || e instanceof Colossus) && !(e.getVehicle() instanceof Colossus) && !e.isSpectator()); }

        /** Un colosse prend tout ; une creature a pied, moins de la moitie. */
        private void strike(ServerLevel l, Entity e, float share, Vec3 push) {
            e.hurtServer(l, damageSources().mobAttack(this), kind.damage * UraniumColossus.HEALTH[threat()] * share * (raging() ? 1.2f : 1) * (e instanceof Colossus ? 1 : 0.4f));
            e.push(e instanceof Colossus ? push.scale(0.5) : push); // plus fort, le colosse finirait hors de portee a chaque morsure
            e.hurtMarked = true;
        }

        private void blast(ServerLevel l, Vec3 at, double radius, float share, double push) {
            for (Entity e : victims(l, new AABB(at, at).inflate(radius))) {
                if (Math.sqrt(e.getBoundingBox().distanceToSqr(at)) > radius) continue;
                strike(l, e, share, e.position().subtract(at).multiply(1, 0, 1).normalize().add(0, 0.5, 0).scale(push));
            }
        }

        private void bite(ServerLevel l) {
            Vec3 d = fwd();
            double far = kind.w / 2 + kind.reach + 1;
            boolean hit = false;
            for (Entity e : victims(l, getBoundingBox().inflate(kind.reach + 1, 1, kind.reach + 1))) {
                Vec3 to = e.position().subtract(position());
                double f = to.dot(d), s = Math.abs(to.dot(new Vec3(-d.z, 0, d.x))), half = e.getBbWidth() / 2;
                if (f < 0 || f > far + half || s > 5 + half) continue;
                strike(l, e, 1, d.scale(1.1).add(0, 0.35, 0));
                UraniumVfx.play(l, UraniumVfx.HULL, e.getBoundingBox().getCenter(), d.scale(-1), 2.5, UraniumVfx.FIRE);
                hit = true;
            }
            UraniumBosses.sound(l, mouth(), hit ? "block.anvil.land" : "entity.breeze.shoot", 4, 0.4f);
            if (hit) UraniumBosses.fx(l, UraniumBosses.SHAKE, position(), 1.1, 0, 0, 10, 0);
        }

        /** Testudon : six bombes, neuf s'il enrage, chacune annoncee par un cercle. */
        private void bombs(ServerLevel l, int t, @Nullable Entity e) {
            if (t == 8) {
                marks.clear();
                if (e == null) return;
                for (int i = 0; i < (raging() ? 9 : 6); i++) {
                    Vec3 q = i == 0 ? e.position() : e.position().add(UraniumBosses.dir(random.nextInt(360)).scale(5 + random.nextInt(9)));
                    q = new Vec3(q.x, UraniumBosses.ground(l, q.x, q.y + 2, q.z), q.z);
                    marks.add(q);
                    UraniumBosses.fx(l, UraniumBosses.CIRCLE, q.add(0, 0.1, 0), 5, 0, 0, 34 + i * 3, kind.color);
                }
            }
            if (t >= 12 && t < 30 && t % 3 == 0) {
                UraniumVfx.play(l, UraniumVfx.BLAST, mouth(), new Vec3(0, 1, 0), 2.5, kind.color);
                UraniumBosses.sound(l, mouth(), "entity.generic.explode", 4, 0.7f);
            }
            int i = (t - 42) / 3;
            if (t < 42 || (t - 42) % 3 != 0 || i >= marks.size()) return;
            Vec3 q = marks.get(i);
            UraniumBosses.fx(l, UraniumBosses.BEAM, q.add(0, 26, 0), 0, -26, 0, 60 << 8 | 6, kind.color);
            UraniumVfx.play(l, UraniumVfx.BLAST, q, new Vec3(0, 1, 0), 4.5, kind.color);
            UraniumBosses.sound(l, q, "entity.generic.explode", 4, 0.6f);
            blast(l, q, 5, 0.7f, 0.5);
        }

        /** Ardevor : le rayon part droit devant ; la direction est fixee avant le tir. */
        private void beam(ServerLevel l, int t, @Nullable Entity e) {
            if (t >= 20 && raging() && e != null) face(e.position(), 0.8f); // enrage : le rayon balaie
            if (t < 20 && e != null) { face(e.position(), kind.turn); aim = e.getBoundingBox().getCenter(); }
            if (t == 2) UraniumBosses.sound(l, mouth(), "entity.warden.sonic_charge", 4, 0.8f);
            if (t == 20) UraniumBosses.fx(l, UraniumBosses.LINE, position().add(0, 0.1, 0), getYRot(), 52, 3, 10, kind.color);
            if (t < 30 || t > 54 || t % 4 != 2 || aim == Vec3.ZERO) return;
            Vec3 from = mouth(), flat = fwd().scale(Math.max(4, aim.subtract(from).horizontalDistance())), d = new Vec3(flat.x, aim.y - from.y, flat.z).normalize(), to = from.add(d.scale(56));
            to = l.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getLocation();
            Vec3 line = to.subtract(from);
            UraniumBosses.fx(l, UraniumBosses.BEAM, from, line.x, line.y, line.z, 90 << 8 | 5, kind.color);
            UraniumVfx.play(l, UraniumVfx.BLAST, to, d.scale(-1), 2, kind.color);
            if (t == 30) UraniumBosses.sound(l, from, "entity.warden.sonic_boom", 6, 0.7f);
            for (Entity x : victims(l, new AABB(from, to).inflate(3))) if (x.getBoundingBox().inflate(1.2).clip(from, to).isPresent()) strike(l, x, 0.3f, d.multiply(0.3, 0, 0.3));
        }

        /** Pagurok : un cone de vapeur devant la gueule. */
        private void steam(ServerLevel l, int t, @Nullable Entity e) {
            if (e != null) face(e.position(), t < 18 ? kind.turn : 0.7f);
            if (t == 2) { UraniumBosses.sound(l, mouth(), "block.fire.extinguish", 4, 0.4f); UraniumBosses.fx(l, UraniumBosses.LINE, position().add(0, 0.1, 0), getYRot(), 26, 5, 16, kind.color); }
            if (t < 18 || t > 56) return;
            Vec3 d = fwd(), from = mouth();
            if (t % 2 == 0) {
                Vec3 v = d.yRot((random.nextFloat() - 0.5f) * 0.6f);
                UraniumVfx.play(l, UraniumVfx.STREAM, from, v, 4, kind.color);
                UraniumVfx.play(l, UraniumVfx.VAPOR, from.add(v.scale(4 + random.nextInt(18))), v, 4, 0xE8F0E8);
            }
            if (t % 6 != 0) return;
            UraniumBosses.sound(l, from, "entity.breeze.shoot", 3, 0.5f);
            for (Entity x : victims(l, new AABB(from, from.add(d.scale(24))).inflate(9))) {
                Vec3 to = x.position().subtract(position());
                double f = to.dot(d), s = Math.abs(to.dot(new Vec3(-d.z, 0, d.x)));
                if (f > 0 && f < 30 && s < 2 + f * (raging() ? 0.5 : 0.35) + x.getBbWidth() / 2) strike(l, x, 0.2f, d.scale(0.5));
            }
        }

        // -------------------------------------------------------------- images (client)
        private void images() {
            if (seenAct != entityData.get(ACT) >> 3) { seenAct = entityData.get(ACT) >> 3; actTicks = 0; } else actTicks++;
            double run = Math.min(1, Math.hypot(getX() - xo, getZ() - zo));
            strideO = stride; ampO = amp;
            stride += (float) run;
            amp = Mth.lerp(0.15f, amp, run > 0.02 ? 1 : 0);
        }
    }

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        private Client() {}

        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers e) { TYPES.forEach((s, t) -> e.registerEntityRenderer(t, c -> new Draw(c, s))); }

        static final class State extends EntityRenderState { int act; float yaw, t, ph, amp, dead; }

        static final class Draw extends EntityRenderer<Kaiju, State> {
            private final Species kind;
            Draw(EntityRendererProvider.Context c, Species s) { super(c); kind = s; shadowRadius = s.w * 0.5f; }

            private String mesh() { return "kaiju_" + kind.id; }
            @Override public State createRenderState() { return new State(); }
            @Override protected AABB getBoundingBoxForCulling(Kaiju k) { return k.getBoundingBox().inflate(14, 6, 14); }

            @Override
            public void extractRenderState(Kaiju k, State s, float t) {
                super.extractRenderState(k, s, t);
                s.act = k.isAlive() ? k.act() : 0;
                s.t = k.actTicks + t;
                s.yaw = k.getYRot(t);
                s.ph = (float) (Mth.lerp(t, k.strideO, k.stride) / kind.cycle) * Mth.TWO_PI;
                s.amp = Mth.lerp(t, k.ampO, k.amp);
                s.dead = k.deathTime == 0 ? 0 : k.deathTime + t;
            }

            private static float keys(float t, float... k) { return UraniumColossus.Client.keys(t, k); }

            private void pose(UraniumColossus.Client.Rig r, State s) {
                r.reset();
                float idle = Mth.sin(s.ageInTicks * 0.05f), a = s.amp, fall = Math.min(1, s.dead / 24);
                float bite = s.act == Kaiju.BITE ? keys(s.t, 0, 0, 8, -1, 12, 1, 16, 1, 26, 0) : 0;
                float rear = s.act == Kaiju.STOMP ? keys(s.t, 0, 0, 16, 1, 19, 1, 22, -0.25f, 28, -0.25f, 42, 0) : 0;
                if (s.act == Kaiju.ROAR) rear = keys(s.t, 0, 0, 12, 0.7f, 40, 0.7f, 50, 0);
                boolean power = s.act == Kaiju.POWER;
                float cast = s.act == Kaiju.SPECIAL ? keys(s.t, 0, 0, 14, 1, 58, 1, 70, 0) : s.act == Kaiju.ROAR ? keys(s.t, 0, 0, 12, 1, 40, 1, 50, 0) : 0;
                float daze = s.act == Kaiju.STAGGER ? keys(s.t, 0, 0, 5, 1, 28, 1, 40, 0) : fall;
                float open = Math.max(Math.max(bite < 0 ? -bite : 0, cast), s.act == Kaiju.RISE ? keys(s.t, 0, 0, 44, 0, 50, 1, 58, 0) : 0);
                ModelPart body = r.get("body"), head = r.get("head");
                r.get("jaw").xRot = 0.05f + 0.04f * idle + 0.5f * open;
                switch (kind) {
                    case TESTUDON -> {
                        for (String n : new String[]{"fr", "bl", "fl", "br"}) {
                            float q = s.ph + (n.equals("fr") || n.equals("bl") ? 0 : Mth.PI), swing = 0.34f * a * Mth.cos(q), lift = 0.45f * a * Math.max(0, Mth.sin(q));
                            if (n.startsWith("f")) swing -= 0.7f * Math.max(0, rear);
                            r.get("leg_" + n).xRot = swing - lift * 0.5f;
                            r.get("shin_" + n).xRot = lift - swing * 0.5f;
                            r.get("leg_" + n).zRot = (n.endsWith("r") ? 1 : -1) * 0.7f * fall;
                        }
                        body.xRot = -0.3f * rear;
                        body.y += 1.2f * daze + 8 * fall;
                        body.zRot = 0.03f * a * Mth.sin(s.ph) + 0.08f * daze * Mth.sin(s.t * 0.4f) * (1 - fall);
                        r.get("neck").xRot = -0.25f * bite + 0.35f * daze + 0.03f * idle;
                        r.get("neck").z -= 5 * Math.max(0, bite);
                        head.xRot = 0.3f * bite - 0.3f * cast + 0.2f * daze;
                        if (power) { // ventre a terre, tete et pattes rentrees, puis il se redresse d'un coup
                            float shut = keys(s.t, 0, 0, 10, 1, 80, 1, Kaiju.ERUPT, -0.25f, 92, -0.25f, 100, 0), shake = s.t > 50 && s.t < Kaiju.ERUPT ? (s.t - 50) / 34 : 0;
                            body.y += 7 * shut;
                            body.zRot += 0.03f * shake * Mth.sin(s.t * 2.2f);
                            r.get("neck").z += 9 * Math.max(0, shut);
                            for (String n : new String[]{"fr", "bl", "fl", "br"}) r.get("leg_" + n).zRot += (n.endsWith("r") ? 1 : -1) * 0.6f * shut;
                        }
                        r.get("tail1").yRot = 0.18f * Mth.sin(s.ageInTicks * 0.04f) + 0.12f * a * Mth.sin(s.ph);
                        r.get("tail2").yRot = 0.25f * Mth.sin(s.ageInTicks * 0.04f - 0.8f);
                    }
                    case ARDEVOR -> {
                        for (int i = 0; i < 2; i++) {
                            String n = i == 0 ? "r" : "l";
                            float q = s.ph + i * Mth.PI, swing = 0.5f * a * Mth.cos(q), lift = 0.9f * a * Math.max(0, Mth.sin(q)) + (i == 0 ? 1.1f * Math.max(0, rear) : 0);
                            r.get("leg_" + n).xRot = swing - lift * 0.8f;
                            r.get("shin_" + n).xRot = lift * 1.2f;
                            r.get("foot_" + n).xRot = -swing - lift * 0.4f;
                            r.get("wing_" + n).zRot = (i == 0 ? 1 : -1) * (0.06f + 0.03f * idle + 0.9f * Math.max(0, rear) + 0.45f * cast + 0.5f * daze);
                        }
                        body.xRot = 0.12f * a + 0.25f * bite - 0.15f * rear + 0.25f * daze;
                        body.y += 1.2f * a * Mth.sin(s.ph * 2);
                        r.get("neck").xRot = 0.05f * idle + 0.55f * bite - 0.2f * cast + 0.4f * daze;
                        r.get("neck2").xRot = -0.08f * a * Mth.sin(s.ph * 2) + 0.3f * bite;
                        head.xRot = -0.12f * a - 0.35f * bite + 0.3f * cast;
                        r.get("tail1").xRot = 0.05f * idle - 0.2f * rear;
                        if (power) {
                            float squat = keys(s.t, 0, 0, 12, 1, 17, 0, 44, 0, 48, 1, 66, 0), air = keys(s.t, 14, 0, 20, 1, 42, 1, 47, 0), nose = keys(s.t, 36, 0, 41, 1, 45, 1, 50, 0);
                            body.y += 4 * squat;
                            body.xRot += 0.9f * nose - 0.35f * air * (1 - nose);
                            for (int i = 0; i < 2; i++) {
                                String n = i == 0 ? "r" : "l";
                                r.get("wing_" + n).zRot += (i == 0 ? 1 : -1) * air * (nose > 0.3f ? 0.5f : 1.1f + 0.5f * Mth.sin(s.t * 0.9f));
                                r.get("leg_" + n).xRot += -0.5f * squat + 0.7f * air;
                                r.get("shin_" + n).xRot += squat;
                                r.get("foot_" + n).xRot += -0.5f * squat;
                            }
                        }
                    }
                    case PAGUROK -> {
                        for (int i = 1; i <= 3; i++) for (int k = 0; k < 2; k++) {
                            String n = i + (k == 0 ? "r" : "l");
                            float q = s.ph + (i + k) % 2 * Mth.PI, side = k == 0 ? 1 : -1, lift = a * Math.max(0, Mth.sin(q));
                            r.get("leg_" + n).yRot = -side * 0.28f * a * Mth.cos(q);
                            r.get("leg_" + n).zRot = side * (0.25f * lift - 0.3f * fall);
                            r.get("shin_" + n).zRot = side * (0.15f * lift + 0.5f * fall);
                        }
                        body.y += 0.5f * a * Mth.sin(s.ph * 2) - 4 * Math.max(0, rear) + 3 * daze + 12 * fall;
                        body.xRot = -0.14f * rear + 0.08f * bite;
                        r.get("shell").xRot = 0.02f * idle - 0.1f * rear;
                        r.get("arm_r").xRot = 0.04f * idle - 0.5f * Math.max(0, -bite) - 0.8f * Math.max(0, rear) + 0.4f * daze;
                        r.get("arm_r").yRot = 0.35f * bite + 0.4f * cast;
                        r.get("arm_l").xRot = -0.04f * idle - 0.8f * Math.max(0, rear) + 0.4f * daze;
                        r.get("arm_l").yRot = -0.4f * cast;
                        r.get("claw_r").xRot = -0.1f - 0.55f * Math.max(0, -bite) - 0.4f * Math.max(0, rear) + 0.2f * Math.max(0, bite);
                        r.get("claw_l").xRot = -0.15f - 0.1f * Mth.sin(s.ageInTicks * 0.12f);
                        if (power) { // tour penchee en avant, pinces ouvertes, puis elles se referment en bas
                            float suck = keys(s.t, 0, 0, 14, 1, 58, 1, 66, 0), hit = keys(s.t, 58, 0, 62, -1, Kaiju.CRUSH, 0.6f, 72, 0.6f, 84, 0);
                            r.get("shell").xRot += 0.28f * suck + 0.02f * suck * Mth.sin(s.t * 1.7f);
                            for (int k = 0; k < 2; k++) {
                                float side = k == 0 ? 1 : -1;
                                ModelPart arm = r.get(k == 0 ? "arm_r" : "arm_l");
                                arm.yRot += -side * 0.5f * suck + side * 0.4f * Math.max(0, hit);
                                arm.xRot += 0.9f * Math.min(0, hit) + 0.3f * Math.max(0, hit);
                            }
                        }
                    }
                    case VOLTIGAR -> { // le corps ondule, les pattes opposees avancent ensemble
                        for (String n : new String[]{"fr", "bl", "fl", "br"}) {
                            float q = s.ph + (n.equals("fr") || n.equals("bl") ? 0 : Mth.PI), side = n.endsWith("r") ? 1 : -1, lift = a * Math.max(0, Mth.sin(q));
                            r.get("leg_" + n).yRot = -side * 0.5f * a * Mth.cos(q);
                            r.get("leg_" + n).zRot = side * (0.3f * lift - 0.35f * fall) + (n.startsWith("f") ? side * 0.3f * Math.max(0, rear) : 0);
                            r.get("shin_" + n).zRot = side * (-0.3f * lift + 0.6f * fall);
                        }
                        float sway = 0.16f * a * Mth.sin(s.ph), shake = power && s.t < Kaiju.SURGE + 30 ? 0.025f * Math.min(1, s.t / 30) * Mth.sin(s.t * 2.4f) : 0;
                        body.yRot = sway;
                        body.xRot = -0.32f * rear + 0.05f * cast;
                        body.zRot = shake;
                        body.y += 2 * daze + 3 * fall + (power ? 2.5f * keys(s.t, 0, 0, 12, 1, 88, 1, 104, 0) : 0);
                        r.get("neck").yRot = -1.4f * sway + 0.06f * idle;
                        r.get("neck").xRot = -0.3f * Math.max(0, -bite) + 0.25f * Math.max(0, bite) + 0.25f * daze - 0.25f * cast;
                        r.get("neck").z -= 6 * Math.max(0, bite);
                        head.xRot = 0.15f * bite - 0.2f * cast;
                        r.get("tail1").yRot = -1.5f * sway + 0.12f * Mth.sin(s.ageInTicks * 0.05f);
                        r.get("tail2").yRot = -2 * sway + 0.22f * Mth.sin(s.ageInTicks * 0.05f - 0.9f);
                        r.get("tail1").xRot = 0.3f * cast + 0.2f * rear;
                    }
                    case MYCODON -> { // voute, lourd ; les bras pendent et balaient
                        for (int i = 0; i < 2; i++) {
                            String n = i == 0 ? "r" : "l";
                            float q = s.ph + i * Mth.PI, side = i == 0 ? 1 : -1, swing = 0.4f * a * Mth.cos(q), lift = 0.55f * a * Math.max(0, Mth.sin(q));
                            r.get("leg_" + n).xRot = swing - lift * 0.6f;
                            r.get("shin_" + n).xRot = lift - swing * 0.3f;
                            ModelPart arm = r.get("arm_" + n), fore = r.get("fore_" + n);
                            arm.xRot = -0.3f * a * Mth.cos(q) + 0.04f * idle - 2.3f * Math.max(0, rear) + 0.9f * Math.min(0, rear) - 0.5f * cast;
                            arm.zRot = side * (0.05f + 0.35f * cast + 0.3f * daze);
                            fore.xRot = -0.12f * idle * 0.3f - 0.4f * Math.max(0, rear);
                            if (i == 0) { arm.xRot += -0.9f * Math.max(0, -bite) - 1.1f * Math.max(0, bite); arm.yRot = -0.5f * bite; } // revers de faucille
                        }
                        body.xRot = 0.06f * a - 0.12f * rear + 0.18f * Math.max(0, bite) + 0.25f * daze + 0.1f * cast;
                        body.zRot = 0.05f * a * Mth.sin(s.ph) + (s.act == Kaiju.SPECIAL ? 0.06f * cast * Mth.sin(s.t * 1.5f) : 0);
                        body.yRot = -0.25f * bite;
                        r.get("neck").xRot = 0.05f * idle + 0.25f * daze - 0.15f * cast;
                        head.xRot = 0.1f * bite - 0.15f * cast;
                        r.get("tail1").yRot = 0.12f * Mth.sin(s.ageInTicks * 0.04f) + 0.1f * a * Mth.sin(s.ph);
                        ModelPart heart = r.get("heart"), crown = r.get("crown");
                        float beat = 1 + 0.07f * Mth.sin(s.ageInTicks * (power ? 0.5f : 0.16f)) * (1 - fall), puff = 1 + 0.02f * idle + 0.1f * cast;
                        heart.xScale = heart.yScale = heart.zScale = beat;
                        crown.xRot = 0.03f * idle + 0.05f * a * Mth.sin(s.ph * 2);
                        crown.xScale = crown.zScale = puff; // les chapeaux gonflent quand il crache ses spores
                        if (power) { // accroupi, bras plantes dans le sol, puis il se deploie
                            float root = keys(s.t, 0, 0, 14, 1, Kaiju.BLOOM - 6, 1, Kaiju.BLOOM, -0.3f, 112, 0);
                            body.y += 9 * Math.max(0, root);
                            body.xRot += 0.35f * root;
                            for (String n : new String[]{"r", "l"}) {
                                r.get("arm_" + n).xRot -= 0.35f * root;
                                r.get("leg_" + n).xRot -= 0.9f * Math.max(0, root);
                                r.get("shin_" + n).xRot += 0.6f * Math.max(0, root);
                            }
                            head.xRot += 0.3f * root;
                            crown.xScale = crown.yScale = crown.zScale = puff + 0.12f * root;
                        }
                    }
                }
            }

            /** Part du corps encore sous terre : en sortant, puis apres la mort. */
            private static float under(State s) { return s.act == Kaiju.RISE ? 1 - (float) UraniumColossus.ease(s.t / 46) : s.dead > 45 ? (float) UraniumColossus.ease((s.dead - 45) / (Kaiju.DYING - 45)) : 0; }

            @Override protected float getShadowRadius(State s) { return under(s) > 0.3f ? 0 : super.getShadowRadius(s); }

            @Override
            public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
                UraniumColossus.Client.Rig r = UraniumColossus.Client.rig(mesh());
                pose(r, s);
                pose.pushPose();
                pose.translate(0, -under(s) * (kind.h + 2), 0);
                pose.mulPose(Axis.YP.rotationDegrees(180 - s.yaw));
                if (s.dead > 0) pose.mulPose(Axis.ZP.rotationDegrees((kind == Species.ARDEVOR || kind == Species.MYCODON ? 78 : 9) * (float) UraniumColossus.ease(s.dead / 24)));
                pose.scale(-UraniumColossus.SCALE, -UraniumColossus.SCALE, UraniumColossus.SCALE);
                pose.translate(0, -1.5, 0);
                UraniumColossus.Client.draw(r, r.hull, new UraniumColossus.Client.Look(s.lightCoords, s.dead < 30, 0, -1, false, false, UraniumColossus.Client.share(s.distanceToCameraSq)), pose, out);
                pose.popPose();
                super.submit(s, pose, out, camera);
            }
        }

        // -------------------------------------------------------------- barre de vie dans le cockpit : celle du jeu tomberait sur l'affichage du pilote
        private static @Nullable Kaiju facing() {
            Player p = Minecraft.getInstance().player;
            if (p == null || !(p.getVehicle() instanceof Colossus)) return null;
            return p.level().getEntitiesOfClass(Kaiju.class, p.getBoundingBox().inflate(128), LivingEntity::isAlive).stream().min(Comparator.comparingDouble(p::distanceToSqr)).orElse(null);
        }

        @SubscribeEvent
        public static void bar(CustomizeGuiOverlayEvent.BossEventProgress e) {
            Kaiju k = facing();
            if (k != null && k.getUUID().equals(e.getBossEvent().getId())) e.setCanceled(true);
        }

        @SubscribeEvent
        public static void hud(RegisterGuiLayersEvent e) { e.registerAboveAll(UraniumColossus.id("kaiju_hud"), Client::panel); }

        private static void panel(GuiGraphicsExtractor g, DeltaTracker dt) {
            Minecraft m = Minecraft.getInstance();
            Kaiju k = m.options.hideGui ? null : facing();
            if (k == null) return;
            int c = g.guiWidth() / 2, y = 62;
            g.centeredText(m.font, k.title().toUpperCase(Locale.ROOT) + "  " + Math.round(k.distanceTo(m.player)) + " m", c, y, 0xFF000000 | k.kind.color);
            g.fill(c - 81, y + 10, c + 81, y + 15, 0xA0101820);
            g.fill(c - 80, y + 11, c - 80 + Math.round(160 * Mth.clamp(k.getHealth() / k.getMaxHealth(), 0, 1)), y + 14, 0xFF000000 | k.kind.color);
        }
    }
}
