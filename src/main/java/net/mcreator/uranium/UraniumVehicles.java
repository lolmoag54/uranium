package net.mcreator.uranium;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.mcreator.uranium.item.Gun;

import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.InterpolationHandler;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Vehicules (2026-12-27, demande de Paul) : trois terrestres, deux chars, deux bateaux, deux avions. Code personnalise verrouille ; modeles, objets et recettes :
 * tools/atelier/vehicules.js. Silhouettes generiques, aucune marque.
 *
 * Une seule entite, reglee par Spec. Comme un bateau du jeu, c'est le client du conducteur qui calcule le mouvement et le serveur qui le verifie : aucun paquet a nous.
 * Le serveur garde tout ce qui compte : carburant, solidite, tirs, chocs, ecrasements, soute.
 * Commandes : ZQSD (avancer, reculer, tourner), saut = tirer, accroupi = descendre. En avion, on monte et on descend en regardant en haut ou en bas.
 * Clic droit : monter. Avec un jerrican ou du naphta : le plein. Avec une plaque d'acier : reparer. Accroupi : la soute, ou l'etat. Accroupi avec le marteau en acier : ranger.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumVehicles {
    enum Kind { LAND, TRACKED, SEA, AIR }
    enum Arm { NONE, GUN, CANNON }

    /** Vitesse et acceleration en blocs par tick (0,5 = 36 km/h), braquage en degres par tick, places : droite, hauteur, avant. */
    enum Spec {
        DUST_RUNNER("Dust Runner", Kind.LAND, 2.2f, 1.7f, 60, 0, 0.80, 0.020, 4.2, 0, Arm.NONE, 0, new double[][]{{-0.38, 0.72, 0.1}, {0.38, 0.72, 0.1}, {-0.38, 0.72, -0.85}, {0.38, 0.72, -0.85}}),
        ASH_HAULER("Ash Hauler", Kind.LAND, 2.7f, 2.6f, 110, 1, 0.55, 0.012, 2.8, 54, Arm.NONE, 0, new double[][]{{-0.5, 1.15, 1.5}, {0.5, 1.15, 1.5}, {-0.6, 1.1, -0.3}, {0.6, 1.1, -0.3}}),
        LEAD_BADGER("Lead Badger", Kind.LAND, 2.6f, 2.3f, 150, 4, 0.60, 0.014, 3.4, 0, Arm.GUN, 6, new double[][]{{0, 1.55, 0}, {-0.6, 1.2, -1.2}, {0.6, 1.2, -1.2}}),
        ISOTOPE_TANK("Isotope Light Tank", Kind.TRACKED, 3.0f, 2.4f, 240, 7, 0.42, 0.012, 3.4, 0, Arm.CANNON, 26, new double[][]{{0, 1.8, 0.1}, {0, 1.3, -1.5}}),
        BREAKER_TANK("Breaker Medium Tank", Kind.TRACKED, 3.6f, 2.8f, 420, 11, 0.32, 0.008, 2.4, 0, Arm.CANNON, 42, new double[][]{{0, 2.15, 0.1}, {-0.8, 1.6, -1.8}, {0.8, 1.6, -1.8}}),
        COOLANT_CUTTER("Coolant Cutter", Kind.SEA, 2.6f, 1.8f, 100, 1, 0.75, 0.014, 3.2, 0, Arm.GUN, 6, new double[][]{{0, 1.0, 0.3}, {-0.5, 0.75, -1.1}, {0.5, 0.75, -1.1}, {0, 0.75, -1.9}}),
        RUST_BARGE("Rust Barge", Kind.SEA, 3.4f, 1.8f, 180, 3, 0.34, 0.006, 1.8, 54, Arm.NONE, 0, new double[][]{{0, 1.5, -2.4}, {-0.9, 0.7, 0}, {0.9, 0.7, 0}, {-0.9, 0.7, 1.4}, {0.9, 0.7, 1.4}}),
        ASH_KESTREL("Ash Kestrel", Kind.AIR, 2.4f, 2.0f, 55, 0, 1.15, 0.016, 2.6, 0, Arm.NONE, 0, new double[][]{{0, 0.95, -0.1}, {0, 0.95, -1.1}}),
        FALLOUT_MULE("Fallout Mule", Kind.AIR, 3.6f, 3.0f, 140, 2, 0.95, 0.010, 1.7, 27, Arm.NONE, 0, new double[][]{{-0.45, 1.5, 2.0}, {0.45, 1.5, 2.0}, {-0.5, 1.4, 0.2}, {0.5, 1.4, 0.2}, {-0.5, 1.4, -0.9}, {0.5, 1.4, -0.9}});

        final String id = name().toLowerCase(Locale.ROOT), title;
        final Kind kind;
        final float w, h, hp, armor;
        final double speed, accel, steer;
        final int cargo;
        final Arm arm;
        /** Degats d'un coup. */
        final float shot;
        final double[][] seats;
        Spec(String title, Kind kind, float w, float h, float hp, float armor, double speed, double accel, double steer, int cargo, Arm arm, float shot, double[][] seats) {
            this.title = title; this.kind = kind; this.w = w; this.h = h; this.hp = hp; this.armor = armor; this.speed = speed; this.accel = accel; this.steer = steer; this.cargo = cargo; this.arm = arm; this.shot = shot; this.seats = seats;
        }
    }

    /** Carburant, en ticks de moteur a fond. */
    static final int TANK = 24000;
    static final Map<String, Integer> FUEL = Map.of("jerrycan", 8000, "naphtha", 4000);
    static final int GUN_EVERY = 4, CANNON_EVERY = 50;
    static final double TAKEOFF = 0.55, SINK = 0.35;
    static final float PLATE = 25; // solidite rendue par plaque d'acier

    static final Map<Spec, EntityType<Vehicle>> TYPES = new EnumMap<>(Spec.class);
    /** Remplis par Client : ce fichier est aussi charge par un serveur dedie, qui n'a ni clavier ni sons. */
    static Supplier<Input> keys = () -> Input.EMPTY;
    static Consumer<Vehicle> engine = v -> {};

    private UraniumVehicles() {}

    static Identifier id(String p) { return Identifier.fromNamespaceAndPath(UraniumBosses.MODID, p); }

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.ENTITY_TYPE, h -> {
            for (Spec s : Spec.values()) {
                EntityType<Vehicle> t = EntityType.Builder.<Vehicle>of((type, level) -> new Vehicle(type, level, s), MobCategory.MISC).noLootTable().sized(s.w, s.h).clientTrackingRange(10).build(ResourceKey.create(Registries.ENTITY_TYPE, id(s.id)));
                TYPES.put(s, t);
                h.register(id(s.id), t);
            }
        });
    }

    // ================================================================== pose
    @SubscribeEvent
    public static void place(PlayerInteractEvent.RightClickItem e) {
        Spec s = spec(e.getItemStack());
        if (s == null) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l)) return;
        HitResult hit = p.pick(5, 1, true);
        if (hit.getType() != HitResult.Type.BLOCK) return;
        boolean water = l.getFluidState(BlockPos.containing(hit.getLocation().add(0, -0.1, 0))).is(FluidTags.WATER);
        if (water != (s.kind == Kind.SEA)) { p.sendOverlayMessage(Component.literal(s.kind == Kind.SEA ? "Launch it on water" : "Place it on solid ground").withStyle(ChatFormatting.RED)); return; }
        Vehicle v = new Vehicle(TYPES.get(s), l, s);
        v.setPos(hit.getLocation());
        v.setYRot(p.getYRot());
        v.yRotO = v.getYRot();
        if (!l.noCollision(v, v.getBoundingBox().deflate(0.1, 0.1, 0.1).move(0, 0.15, 0))) { p.sendOverlayMessage(Component.literal("Not enough room here").withStyle(ChatFormatting.RED)); return; }
        var t = e.getItemStack().getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        v.setHp(t.getFloatOr("hp", s.hp));
        v.setFuel(t.getIntOr("fuel", 0));
        l.addFreshEntity(v);
        e.getItemStack().consume(1, p);
        UraniumBosses.sound(l, v.position(), "block.anvil.land", 0.5f, 0.7f);
    }

    static Spec spec(ItemStack s) { for (Spec x : Spec.values()) if (UraniumBosses.holds(s, x.id)) return x; return null; }

    // ================================================================== l'entite
    public static final class Vehicle extends VehicleEntity {
        private static final EntityDataAccessor<Float> HP = SynchedEntityData.defineId(Vehicle.class, EntityDataSerializers.FLOAT);
        private static final EntityDataAccessor<Integer> FUEL_LEFT = SynchedEntityData.defineId(Vehicle.class, EntityDataSerializers.INT);

        final Spec spec;
        final SimpleContainer cargo;
        private final InterpolationHandler interpolation = new InterpolationHandler(this, 3);
        /** Vitesse vers l'avant, tenue par celui qui calcule le mouvement. */
        double speed;
        private float yawSeen;
        // serveur
        private final ArrayDeque<Vec3> trail = new ArrayDeque<>();
        private double burnt;
        private int reload, bump;
        // client : images
        float wheel, wheelO, steer, steerO, bank, bankO, prop, propO, turret, turretO, gun, gunO;
        private boolean sounding;

        Vehicle(EntityType<? extends Vehicle> type, Level level, Spec spec) {
            super(type, level);
            this.spec = spec;
            cargo = new SimpleContainer(spec.cargo);
            blocksBuilding = true;
        }

        @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(HP, 1f); b.define(FUEL_LEFT, 0); }
        float hp() { return entityData.get(HP); }
        void setHp(float v) { entityData.set(HP, Mth.clamp(v, 0, spec.hp)); }
        int fuel() { return entityData.get(FUEL_LEFT); }
        void setFuel(int v) { entityData.set(FUEL_LEFT, Mth.clamp(v, 0, TANK)); }

        @Override protected void addAdditionalSaveData(ValueOutput o) { o.putFloat("Hp", hp()); o.putInt("Fuel", fuel()); if (spec.cargo > 0) ContainerHelper.saveAllItems(o, cargo.getItems()); }
        @Override protected void readAdditionalSaveData(ValueInput i) { setHp(i.getFloatOr("Hp", spec.hp)); setFuel(i.getIntOr("Fuel", 0)); if (spec.cargo > 0) ContainerHelper.loadAllItems(i, cargo.getItems()); }

        @Override protected Item getDropItem() { return UraniumReactor.item(spec.id); }
        @Override public ItemStack getPickResult() { return new ItemStack(getDropItem()); }
        @Override public InterpolationHandler getInterpolation() { return interpolation; }
        @Override public boolean isPickable() { return !isRemoved(); }
        @Override public boolean canBeCollidedWith(Entity other) { return true; }
        @Override public boolean canCollideWith(Entity e) { return e.canBeCollidedWith(this) && !isPassengerOfSameVehicle(e); }
        @Override public float maxUpStep() { return spec.kind == Kind.TRACKED ? 1.25f : spec.kind == Kind.LAND ? 1.05f : 0.6f; }
        @Override public boolean isFlyingVehicle() { return spec.kind == Kind.AIR; } // sinon le serveur renvoie le pilote pour vol interdit
        @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 160 * 160; }

        // ------------------------------------------------------------------ passagers
        @Override public LivingEntity getControllingPassenger() { return getFirstPassenger() instanceof Player p ? p : null; }
        @Override protected boolean canAddPassenger(Entity e) { return getPassengers().size() < spec.seats.length; }

        @Override
        protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions d, float scale) {
            double[] s = spec.seats[Mth.clamp(getPassengers().indexOf(e), 0, spec.seats.length - 1)];
            return new Vec3(-s[0], s[1], s[2]).xRot(-getXRot() * Mth.DEG_TO_RAD).yRot(-getYRot() * Mth.DEG_TO_RAD);
        }

        @Override
        protected void positionRider(Entity e, Entity.MoveFunction move) {
            super.positionRider(e, move);
            if (spec.arm != Arm.NONE && e == getFirstPassenger()) return; // le tireur vise ou il veut
            float turned = Mth.wrapDegrees(getYRot() - yawSeen);
            if (Math.abs(turned) > 30) return;
            e.setYRot(e.getYRot() + turned);
            e.setYHeadRot(e.getYHeadRot() + turned);
        }

        @Override
        protected void removePassenger(Entity e) {
            boolean driver = e == getFirstPassenger();
            super.removePassenger(e);
            if (driver && !level().isClientSide()) speed = pace(0) * (spec.kind == Kind.AIR ? 1 : 0.8); // il continue sur sa lancee
        }

        @Override
        public Vec3 getDismountLocationForPassenger(LivingEntity e) {
            for (int side : new int[]{1, -1}) {
                Vec3 at = position().add(new Vec3(side * (spec.w / 2 + 0.6), 0.2, 0).yRot(-getYRot() * Mth.DEG_TO_RAD));
                if (level().noCollision(e, e.getDimensions(Pose.STANDING).makeBoundingBox(at))) return at;
            }
            return super.getDismountLocationForPassenger(e);
        }

        // ------------------------------------------------------------------ clic droit
        @Override
        public InteractionResult interact(Player who, InteractionHand hand, Vec3 at) {
            if (!(who instanceof ServerPlayer p) || !(level() instanceof ServerLevel l)) return InteractionResult.SUCCESS;
            ItemStack s = p.getItemInHand(hand);
            for (Map.Entry<String, Integer> f : FUEL.entrySet()) if (UraniumBosses.holds(s, f.getKey())) {
                if (fuel() > TANK - f.getValue() / 2) { status(p); return InteractionResult.SUCCESS; } // on n'en gache pas plus de la moitie
                setFuel(fuel() + f.getValue());
                s.consume(1, p);
                UraniumBosses.sound(l, position(), "item.bucket.empty_lava", 0.8f, 1.3f);
                status(p);
                return InteractionResult.SUCCESS;
            }
            if (UraniumBosses.holds(s, "steel_plate") && hp() < spec.hp) {
                setHp(hp() + PLATE);
                s.consume(1, p);
                UraniumBosses.sound(l, position(), "block.smithing_table.use", 1, 0.9f);
                status(p);
                return InteractionResult.SUCCESS;
            }
            if (p.isSecondaryUseActive()) {
                if (UraniumBosses.holds(s, "steel_hammer") && getPassengers().isEmpty()) stow(l, p);
                else if (spec.cargo > 0) p.openMenu(new SimpleMenuProvider((i, inv, x) -> spec.cargo == 27 ? ChestMenu.threeRows(i, inv, cargo) : ChestMenu.sixRows(i, inv, cargo), Component.literal(spec.title)));
                else status(p);
                return InteractionResult.SUCCESS;
            }
            if (!p.startRiding(this)) status(p);
            return InteractionResult.SUCCESS;
        }

        private void status(ServerPlayer p) { p.sendOverlayMessage(Component.literal(spec.title + "   Hull " + Math.round(hp()) + "/" + Math.round(spec.hp) + "   Fuel " + fuel() * 100 / TANK + "%").withStyle(ChatFormatting.GOLD)); }

        /** Range le vehicule dans un objet qui garde son carburant et son etat. */
        private void stow(ServerLevel l, ServerPlayer p) {
            ItemStack out = new ItemStack(getDropItem());
            CustomData.update(DataComponents.CUSTOM_DATA, out, t -> { t.putFloat("hp", hp()); t.putInt("fuel", fuel()); });
            Containers.dropContents(l, this, cargo);
            if (!p.getInventory().add(out)) spawnAtLocation(l, out);
            UraniumBosses.sound(l, position(), "block.anvil.use", 0.6f, 0.8f);
            discard();
        }

        // ------------------------------------------------------------------ degats
        @Override
        public boolean hurtServer(ServerLevel l, DamageSource src, float dmg) {
            if (isRemoved() || isInvulnerableToBase(src)) return false;
            Entity by = src.getEntity();
            if (by != null && isPassengerOfSameVehicle(by)) return false;
            if (by instanceof Player p && p.hasInfiniteMaterials() && src.isDirect()) { Containers.dropContents(l, this, cargo); discard(); return true; }
            damage(l, dmg - spec.armor);
            return true;
        }

        void damage(ServerLevel l, float dmg) {
            if (dmg <= 0) { UraniumBosses.sound(l, position(), "block.netherite_block.hit", 0.8f, 0.8f); return; }
            setHurtDir(-getHurtDir());
            setHurtTime(10);
            setDamage(Math.min(20, 6 + dmg));
            setHp(hp() - dmg);
            UraniumBosses.sound(l, position(), "entity.iron_golem.damage", 1, 0.7f);
            if (hp() > 0) return;
            Containers.dropContents(l, this, cargo);
            Containers.dropItemStack(l, getX(), getY() + 1, getZ(), new ItemStack(UraniumReactor.item("steel"), 2 + random.nextInt(4)));
            ejectPassengers();
            discard();
            l.explode(null, getX(), getY() + 0.8, getZ(), fuel() > 0 ? 3.2f : 1.8f, Level.ExplosionInteraction.NONE); // blesse, ne casse aucun bloc
        }

        @Override
        public boolean causeFallDamage(double fall, float mult, DamageSource src) {
            if (level() instanceof ServerLevel l && fall > 7 && spec.kind != Kind.AIR) damage(l, (float) (fall - 7) * 3);
            return false; // les ressorts protegent l'equipage
        }

        // ------------------------------------------------------------------ chaque tick
        @Override
        public void tick() {
            yawSeen = getYRot();
            if (getHurtTime() > 0) setHurtTime(getHurtTime() - 1);
            if (getDamage() > 0) setDamage(getDamage() - 1);
            super.tick();
            interpolation.interpolate();
            if (isLocalInstanceAuthoritative()) {
                LivingEntity d = getControllingPassenger();
                physics(d == null ? Input.EMPTY : level().isClientSide() ? keys.get() : Input.EMPTY, d);
                move(MoverType.SELF, getDeltaMovement());
            } else setDeltaMovement(Vec3.ZERO);
            applyEffectsFromBlocks();
            if (level() instanceof ServerLevel l) server(l); else images();
        }

        private static double toward(double v, double to, double step) { return v < to ? Math.min(to, v + step) : Math.max(to, v - step); }

        private void physics(Input in, LivingEntity driver) {
            boolean power = driver != null && fuel() > 0, ground = onGround();
            int turn = (in.right() ? 1 : 0) - (in.left() ? 1 : 0);
            double gas = !power ? 0 : in.forward() ? 1 : in.backward() ? -0.45 : 0, share = Math.min(1, Math.abs(speed) / spec.speed), yaw = 0, vy = getDeltaMovement().y;
            if (horizontalCollision) speed *= 0.4;
            switch (spec.kind) {
                case LAND, TRACKED -> {
                    double depth = getFluidHeight(FluidTags.WATER);
                    double want = gas * spec.speed * (depth > 1 ? 0 : depth > 0.2 ? 0.5 : 1);
                    speed = toward(speed, want, want * speed < 0 ? spec.accel * 3 : gas == 0 ? 0.012 : spec.accel);
                    if (ground) yaw = spec.kind == Kind.TRACKED ? power ? turn * spec.steer * (1 - 0.45 * share) * (speed < -0.02 ? -1 : 1) : 0 : turn * spec.steer * Mth.clamp(speed / 0.25, -1, 1) * (1 - 0.4 * share);
                    vy = Math.max(-2.5, vy - (depth > 0.5 ? 0.03 : 0.08));
                    setXRot(0);
                }
                case SEA -> {
                    double top = surface();
                    boolean afloat = !Double.isNaN(top);
                    speed = toward(speed, gas * spec.speed * (afloat ? 1 : 0.04), gas == 0 ? 0.008 : spec.accel);
                    yaw = afloat ? turn * spec.steer * (0.3 + 0.7 * share) * (speed < -0.02 ? -1 : 1) : 0;
                    vy = afloat ? vy * 0.75 + Mth.clamp((top - 0.45 - getY()) * 0.12, -0.05, 0.12) : vy - 0.06;
                    setXRot((float) Mth.lerp(0.1, getXRot(), afloat ? -5 * share * Math.signum(speed) : 0)); // la proue se leve
                }
                case AIR -> {
                    boolean up = !ground;
                    double want = in.forward() && power ? spec.speed : in.backward() && power ? up ? TAKEOFF * 0.9 : -0.12 : up && power ? spec.speed * 0.72 : 0;
                    speed = toward(speed, want, want > speed ? spec.accel : up ? 0.006 : in.backward() ? 0.03 : 0.012);
                    float look = driver == null ? 12 : Mth.clamp(driver.getXRot(), -38, 45);
                    boolean lift = speed >= TAKEOFF;
                    setXRot(Mth.approach(getXRot(), up || lift && look < -4 ? look : 0, up ? 2.2f : 1.4f));
                    if (up && speed > 0) speed = Mth.clamp(speed + Math.sin(getXRot() * Mth.DEG_TO_RAD) * 0.008, 0, spec.speed * 1.35); // piquer fait gagner de la vitesse
                    yaw = turn * (up ? spec.steer * Math.min(1, speed / TAKEOFF) : spec.steer * Math.min(1, Math.abs(speed) / 0.2));
                    double sink = Math.max(0, 1 - speed / TAKEOFF) * SINK;
                    vy = up || getXRot() < -2 ? Mth.lerp(0.25, vy, -Math.sin(getXRot() * Mth.DEG_TO_RAD) * speed - sink) : -0.08;
                }
            }
            setYRot(getYRot() + (float) yaw);
            double flat = spec.kind == Kind.AIR ? speed * Math.cos(getXRot() * Mth.DEG_TO_RAD) : speed;
            Vec3 f = Vec3.directionFromRotation(0, getYRot()).scale(flat);
            setDeltaMovement(f.x, vy, f.z);
        }

        /** Hauteur de la surface de l'eau sous et autour de la coque ; NaN s'il n'y en a pas. */
        private double surface() {
            BlockPos p = blockPosition();
            for (int i = 2; i >= -1; i--) { FluidState s = level().getFluidState(p.above(i)); if (s.is(FluidTags.WATER)) return p.getY() + i + s.getHeight(level(), p.above(i)); }
            return Double.NaN;
        }

        // ------------------------------------------------------------------ serveur
        /** Vitesse moyenne, en blocs par tick : 0 = les 4 derniers ticks, 4 = les 4 d'avant. Une moyenne, parce que les paquets du conducteur arrivent par a-coups. */
        private Vec3 drift(int from) {
            if (trail.size() < 9) return Vec3.ZERO;
            Vec3[] a = trail.toArray(new Vec3[0]);
            return a[from].subtract(a[from + 4]).scale(0.25);
        }

        private double pace(int from) { return drift(from).length(); }

        /**
         * Violence d'un choc : vitesse perdue d'un coup, contre un mur ou contre le sol. Il faut toucher un bloc : quand le reseau ou le serveur a un hoquet,
         * le vehicule semble aussi s'arreter net, en plein ciel parfois.
         */
        private double crash(ServerLevel l) {
            Vec3 was = drift(4), now = drift(0);
            double side = was.horizontalDistance() - now.horizontalDistance(), down = now.y - was.y;
            AABB b = getBoundingBox(), wall = new AABB(b.minX - 0.4, b.minY + maxUpStep() + 0.1, b.minZ - 0.4, b.maxX + 0.4, b.maxY, b.maxZ + 0.4), floor = new AABB(b.minX, b.minY - 0.4, b.minZ, b.maxX, b.minY + 0.1, b.maxZ);
            return Math.max(side > 0.42 && !l.noBlockCollision(this, wall) ? side : 0, was.y < -0.42 && down > 0.42 && !l.noBlockCollision(this, floor) ? down : 0);
        }

        private void server(ServerLevel l) {
            trail.addFirst(position());
            if (trail.size() > 9) trail.removeLast();
            if (reload > 0) reload--;
            if (bump > 0) bump--;
            double now = pace(0), lost = bump == 0 ? crash(l) : 0;
            if (lost > 0) { bump = 20; damage(l, (float) (lost * 55)); }
            ServerPlayer p = getControllingPassenger() instanceof ServerPlayer x ? x : null;
            if (p != null && fuel() > 0) {
                Input in = p.getLastClientInput();
                burnt += in.forward() || in.backward() ? 1 : 0.15;
                if (burnt >= 20) { setFuel(fuel() - (int) burnt); burnt -= (int) burnt; } // par paquets : une mise a jour par seconde
                if (tickCount % 5 == 0) { Vec3 b = position().add(Vec3.directionFromRotation(0, getYRot()).scale(-spec.w * 0.7)); l.sendParticles(ParticleTypes.SMOKE, b.x, b.y + 0.7, b.z, 1, 0.1, 0.05, 0.1, 0.01); }
                if (spec.arm != Arm.NONE && in.jump() && reload == 0) fire(l, p);
            }
            if (hp() < spec.hp * 0.35 && tickCount % 6 == 0) l.sendParticles(ParticleTypes.LARGE_SMOKE, getX(), getY() + spec.h * 0.7, getZ(), 2, 0.4, 0.2, 0.4, 0.02);
            if (now > 0.22 && spec.kind != Kind.AIR) runOver(l, p, now);
        }

        private void fire(ServerLevel l, ServerPlayer p) {
            boolean cannon = spec.arm == Arm.CANNON;
            String ammo = cannon ? "tank_shell" : "ammo_762";
            if (!p.hasInfiniteMaterials()) {
                int slot = p.getInventory().findSlotMatchingItem(new ItemStack(UraniumReactor.item(ammo)));
                if (slot < 0) { reload = 15; p.sendOverlayMessage(Component.literal(cannon ? "No tank shells" : "No 7.62 rounds").withStyle(ChatFormatting.RED)); return; }
                p.getInventory().getItem(slot).shrink(1);
            }
            reload = cannon ? CANNON_EVERY : GUN_EVERY;
            // le moteur des armes fait le reste : obus physique qui explose, ou balle ; il ignore deja tout ce qui est dans le meme vehicule
            UraniumGuns.shoot(l, p, cannon ? Gun.CORIUM_LAUNCHER : Gun.AK47, cannon ? 0.004 : 0.02, cannon ? 120 : 90, spec.shot, true, false, true, true);
            Vec3 m = p.getEyePosition().add(p.getLookAngle().scale(cannon ? 4 : 2.2));
            l.sendParticles(cannon ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SMOKE, m.x, m.y - 0.3, m.z, cannon ? 14 : 2, 0.15, 0.15, 0.15, 0.04);
            UraniumBosses.sound(l, m, cannon ? "entity.generic.explode" : "entity.firework_rocket.blast", cannon ? 2.5f : 1.2f, cannon ? 1.5f : 0.7f);
            if (cannon) { setHurtDir(-getHurtDir()); setHurtTime(8); setDamage(12); } // recul
        }

        private void runOver(ServerLevel l, ServerPlayer p, double now) {
            AABB front = getBoundingBox().inflate(0.35, -0.2, 0.35);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, front, x -> x.isAlive() && !isPassengerOfSameVehicle(x) && !x.isSpectator())) {
                if (!e.hurtServer(l, p == null ? l.damageSources().cramming() : l.damageSources().playerAttack(p), (float) (now * (spec.kind == Kind.TRACKED ? 34 : 18)))) continue;
                Vec3 push = e.position().subtract(position()).multiply(1, 0, 1).normalize().scale(0.5 + now);
                e.push(push.x, 0.25, push.z);
                e.hurtMarked = true;
            }
        }

        // ------------------------------------------------------------------ client
        private void images() {
            if (!sounding) { sounding = true; engine.accept(this); }
            wheelO = wheel; steerO = steer; bankO = bank; propO = prop; turretO = turret; gunO = gun;
            Vec3 d = position().subtract(xo, yo, zo);
            double along = d.dot(Vec3.directionFromRotation(0, getYRot()));
            float turned = Mth.wrapDegrees(getYRot() - yRotO);
            wheel += (float) (along * 2.6);
            steer = Mth.lerp(0.3f, steer, Mth.clamp(turned * 9, -30, 30));
            bank = Mth.lerp(0.12f, bank, spec.kind == Kind.AIR && !onGround() ? Mth.clamp(turned * 14, -40, 40) : spec.kind == Kind.SEA ? Mth.clamp(turned * 3, -9, 9) : 0);
            boolean on = getControllingPassenger() != null && fuel() > 0;
            prop += on ? 1.1f : (float) Math.min(0.6, Math.abs(along));
            LivingEntity c = getControllingPassenger();
            if (c == null) return;
            turret += Mth.clamp(Mth.wrapDegrees(c.getYHeadRot() - getYRot() - turret), -9, 9); // la tourelle suit le regard, a sa vitesse
            gun = Mth.lerp(0.4f, gun, Mth.clamp(c.getXRot(), -22, 10));
        }

        double kmh() { return position().subtract(xo, yo, zo).length() * 72; }
    }

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            keys = () -> { var p = Minecraft.getInstance().player; return p == null ? Input.EMPTY : p.input.keyPresses; };
            engine = v -> Minecraft.getInstance().getSoundManager().play(new Engine(v));
            TYPES.forEach((s, t) -> e.registerEntityRenderer(t, c -> new Draw(c, s)));
        }

        @SubscribeEvent
        public static void layers(EntityRenderersEvent.RegisterLayerDefinitions e) { UraniumVehicleModels.layers(e); }

        @SubscribeEvent
        public static void hud(RegisterGuiLayersEvent e) { e.registerAboveAll(id("vehicle_hud"), Client::panel); }

        /** Les gros vehicules cacheraient l'ecran a la distance normale. */
        @SubscribeEvent
        public static void camera(CalculateDetachedCameraDistanceEvent e) {
            var p = Minecraft.getInstance().player;
            if (p != null && p.getVehicle() instanceof Vehicle v) e.setDistance(e.getDistance() + v.spec.w * (v.spec.kind == Kind.AIR ? 2 : 1.1f));
        }

        static void panel(GuiGraphicsExtractor g, DeltaTracker dt) {
            Minecraft m = Minecraft.getInstance();
            if (m.player == null || m.options.hideGui || !(m.player.getVehicle() instanceof Vehicle v)) return;
            int x = g.guiWidth() / 2 + 98, y = g.guiHeight() - 44, w = 78;
            g.fill(x - 4, y - 4, x + w + 4, y + 40, 0xA0101418);
            g.fill(x - 4, y - 4, x - 3, y + 40, 0xFFFF8A2A);
            g.text(m.font, Math.round(v.kmh()) + " km/h" + (v.spec.kind == Kind.AIR ? "  Y " + (int) v.getY() : ""), x, y, 0xFFE8EDF1, true);
            bar(g, m, x, y + 12, w, "Fuel", (float) v.fuel() / TANK, v.fuel() < TANK / 8 ? 0xFFFF4A2A : 0xFFE8B04A);
            bar(g, m, x, y + 24, w, "Hull", v.hp() / v.spec.hp, v.hp() < v.spec.hp * 0.35 ? 0xFFFF4A2A : 0xFF7DFF5A);
            if (v.fuel() == 0) g.text(m.font, "Out of fuel", x, y - 16, 0xFFFF5A3C, true);
            else if (v.spec.arm != Arm.NONE && v.getFirstPassenger() == m.player) {
                Item a = UraniumReactor.item(v.spec.arm == Arm.CANNON ? "tank_shell" : "ammo_762");
                g.text(m.font, (v.spec.arm == Arm.CANNON ? "Shells " : "Rounds ") + m.player.getInventory().countItem(a), x, y - 16, 0xFFC9D3DA, true);
            }
        }

        private static void bar(GuiGraphicsExtractor g, Minecraft m, int x, int y, int w, String name, float k, int color) {
            g.text(m.font, name, x, y, 0xFF8A939C, false);
            g.fill(x + 26, y + 1, x + w, y + 7, 0xFF23282E);
            g.fill(x + 26, y + 1, x + 26 + Math.round((w - 26) * Mth.clamp(k, 0, 1)), y + 7, color);
        }

        static final class State extends EntityRenderState { float yaw, pitch, bank, hurt, damage, wheel, steer, prop, turret, gun; int dir; }

        /** Les pieces mobiles sont reconnues a leur nom : wheelN, steerN (roues avant), propN, turret, gun, rudder. */
        static final class Body extends EntityModel<State> {
            private final Map<String, ModelPart> move = new HashMap<>();
            private final List<ModelPart> wheels = new ArrayList<>(), front = new ArrayList<>(), props = new ArrayList<>();
            Body(ModelPart root) {
                super(root);
                ModelPart hull = root.getChild("hull");
                for (int i = 0; i < 14; i++) {
                    if (hull.hasChild("wheel" + i)) wheels.add(hull.getChild("wheel" + i));
                    if (hull.hasChild("steer" + i)) front.add(hull.getChild("steer" + i));
                    if (hull.hasChild("prop" + i)) props.add(hull.getChild("prop" + i));
                }
                if (hull.hasChild("turret")) { move.put("turret", hull.getChild("turret")); move.put("gun", hull.getChild("turret").getChild("gun")); }
                if (hull.hasChild("rudder")) move.put("rudder", hull.getChild("rudder"));
            }

            @Override
            public void setupAnim(State s) {
                super.setupAnim(s);
                for (ModelPart p : wheels) p.xRot = s.wheel;
                for (ModelPart p : front) { p.xRot = s.wheel; p.yRot = s.steer * Mth.DEG_TO_RAD; }
                for (ModelPart p : props) p.zRot = s.prop;
                if (move.containsKey("turret")) { move.get("turret").yRot = s.turret * Mth.DEG_TO_RAD; move.get("gun").xRot = s.gun * Mth.DEG_TO_RAD; }
                if (move.containsKey("rudder")) move.get("rudder").yRot = -s.steer * Mth.DEG_TO_RAD;
            }
        }

        static final class Draw extends EntityRenderer<Vehicle, State> {
            private final Body model;
            private final Identifier texture, glow;
            Draw(EntityRendererProvider.Context c, Spec s) {
                super(c);
                model = new Body(c.bakeLayer(UraniumVehicleModels.layer(s.id)));
                texture = id("textures/entities/" + s.id + ".png");
                glow = id("textures/entities/" + s.id + "_glow.png");
                shadowRadius = s.w * 0.5f;
            }

            @Override public State createRenderState() { return new State(); }
            @Override protected AABB getBoundingBoxForCulling(Vehicle v) { return v.getBoundingBox().inflate(4, 2, 4); } // les ailes depassent de la boite

            @Override
            public void extractRenderState(Vehicle v, State s, float t) {
                super.extractRenderState(v, s, t);
                s.yaw = v.getYRot(t);
                s.pitch = v.getXRot(t);
                s.bank = Mth.lerp(t, v.bankO, v.bank);
                s.hurt = v.getHurtTime() - t;
                s.damage = Math.max(0, v.getDamage() - t);
                s.dir = v.getHurtDir();
                s.wheel = Mth.lerp(t, v.wheelO, v.wheel);
                s.steer = Mth.lerp(t, v.steerO, v.steer);
                s.prop = Mth.lerp(t, v.propO, v.prop);
                s.turret = Mth.rotLerp(t, v.turretO, v.turret);
                s.gun = Mth.lerp(t, v.gunO, v.gun);
            }

            @Override
            public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(180 - s.yaw));
                pose.mulPose(Axis.XP.rotationDegrees(-s.pitch));
                pose.mulPose(Axis.ZP.rotationDegrees(-s.bank));
                if (s.hurt > 0) pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(s.hurt) * s.hurt * s.damage / 60 * s.dir));
                pose.scale(-1, -1, 1);
                pose.translate(0, -1.501, 0);
                out.submitModel(model, s, pose, texture, s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor, null);
                out.submitModel(model, s, pose, net.minecraft.client.renderer.rendertype.RenderTypes.eyes(glow), s.lightCoords, OverlayTexture.NO_OVERLAY, s.outlineColor, null);
                pose.popPose();
                super.submit(s, pose, out, camera);
            }
        }

        /** Ronronnement du moteur : un seul son par vehicule, en boucle, plus aigu quand il va vite. */
        static final class Engine extends AbstractTickableSoundInstance {
            private final Vehicle v;
            Engine(Vehicle v) { super(SoundEvents.MINECART_RIDING, SoundSource.NEUTRAL, SoundInstance.createUnseededRandom()); this.v = v; looping = true; delay = 0; volume = 0; x = v.getX(); y = v.getY(); z = v.getZ(); }
            @Override public boolean canStartSilent() { return true; }
            @Override
            public void tick() {
                if (v.isRemoved()) { stop(); return; }
                x = v.getX(); y = v.getY(); z = v.getZ();
                float k = (float) Math.min(1, v.kmh() / 72 / v.spec.speed);
                boolean on = v.getControllingPassenger() != null && v.fuel() > 0;
                volume = Mth.lerp(0.2f, volume, on ? 0.35f + 0.45f * k : 0);
                pitch = Mth.lerp(0.15f, pitch, (v.spec.kind == Kind.AIR ? 0.9f : v.spec.kind == Kind.TRACKED ? 0.5f : 0.65f) + 0.6f * k);
            }
        }
    }
}
