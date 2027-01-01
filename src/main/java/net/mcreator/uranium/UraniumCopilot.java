package net.mcreator.uranium;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.FollowOwnerGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.SitWhenOrderedToGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import net.mcreator.uranium.init.UraniumModBlockEntities;

import org.jspecify.annotations.Nullable;

/**
 * Le deuxieme cerveau des colosses, pour jouer seul (demande de dolbe, 2026-12-30) : le scanner copie le cerveau du joueur sur un noyau vierge,
 * et ce cerveau industriel anime un robot de la taille d'un joueur, qui prend l'autre siege d'un UraniumColossus.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumCopilot {
    private UraniumCopilot() {}

    static final String SCANNER = "brain_scanner";
    /** Duree du scan, et fin de la descente de la couronne (ticks). */
    static final int TIME = 280, FALL = 40;

    static EntityType<Copilot> TYPE;
    static EntityType<Seat> SEAT;

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.ENTITY_TYPE, h -> {
            TYPE = EntityType.Builder.<Copilot>of(Copilot::new, MobCategory.MISC).noLootTable().sized(0.6f, 1.85f).eyeHeight(1.6f).clientTrackingRange(10).build(ResourceKey.create(Registries.ENTITY_TYPE, UraniumColossus.id("copilot")));
            h.register(UraniumColossus.id("copilot"), TYPE);
            SEAT = EntityType.Builder.<Seat>of(Seat::new, MobCategory.MISC).noLootTable().sized(0.1f, 0.1f).passengerAttachments(0f).clientTrackingRange(10).build(ResourceKey.create(Registries.ENTITY_TYPE, UraniumColossus.id("brain_scanner_seat")));
            h.register(UraniumColossus.id("brain_scanner_seat"), SEAT);
        });
    }

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent e) {
        e.put(TYPE, Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 60).add(Attributes.MOVEMENT_SPEED, 0.32).add(Attributes.ARMOR, 10).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.TEMPT_RANGE, 10).build());
    }

    private static void say(Player p, String s, ChatFormatting c) { UraniumColossus.say(p, s, c); }

    // ================================================================== scanner : un fauteuil. Le noyau dedans, on s'assoit, la couronne descend (souvenirs a l'ecran : UraniumMemories)
    private static boolean loaded(Level l, BlockPos q) { return UraniumReactor.path(l.getBlockState(q)).equals(SCANNER) && UraniumReactor.is(l.getBlockState(q), "formed"); }
    static @Nullable Seat seat(Level l, BlockPos q) { List<Seat> f = l.getEntitiesOfClass(Seat.class, new AABB(q)); return f.isEmpty() ? null : f.getFirst(); }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void scan(PlayerInteractEvent.RightClickBlock e) {
        BlockPos q = e.getPos();
        if (e.isCanceled() || !UraniumReactor.path(e.getLevel().getBlockState(q)).equals(SCANNER)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l)) return;
        if (!loaded(l, q)) {
            if (!UraniumBosses.holds(p.getMainHandItem(), "blank_brain")) { say(p, "Put in a blank neural core first", ChatFormatting.YELLOW); return; }
            p.getMainHandItem().consume(1, p);
            UraniumReactor.set(l, q, "formed", true);
            UraniumBosses.sound(l, Vec3.atCenterOf(q), "block.beacon.activate", 1, 1.4f);
            say(p, "Core loaded: right-click the chair to sit down", ChatFormatting.AQUA);
            return;
        }
        Seat busy = seat(l, q);
        if (busy != null) { say(p, "Scan in progress" + (busy.getFirstPassenger() == null ? "" : ": " + busy.getFirstPassenger().getPlainTextName()), ChatFormatting.YELLOW); return; }
        if (p.isShiftKeyDown()) {
            UraniumReactor.set(l, q, "formed", false);
            p.getInventory().placeItemBackInInventory(new ItemStack(UraniumBosses.item("blank_brain")));
            say(p, "Core taken out", ChatFormatting.YELLOW);
            return;
        }
        if (!l.getBlockState(q.above()).getCollisionShape(l, q.above()).isEmpty()) { say(p, "No room to sit: clear the block above the chair", ChatFormatting.RED); return; }
        Direction front = UraniumReactor.facing(l.getBlockState(q));
        Seat s = new Seat(SEAT, l);
        s.snapTo(q.getX() + 0.5 - front.getStepX() * 0.05, q.getY() + 0.5, q.getZ() + 0.5 - front.getStepZ() * 0.05, front.toYRot(), 0);
        l.addFreshEntity(s);
        if (!p.startRiding(s, true, true)) s.discard();
    }

    /** Bloc casse avec un noyau dedans : il est rendu. */
    @SubscribeEvent
    public static void broken(BlockDropsEvent e) {
        if (!UraniumReactor.path(e.getState()).equals(SCANNER) || !UraniumReactor.is(e.getState(), "formed")) return;
        e.getDrops().add(new ItemEntity(e.getLevel(), e.getPos().getX() + 0.5, e.getPos().getY() + 0.5, e.getPos().getZ() + 0.5, new ItemStack(UraniumBosses.item("blank_brain"))));
    }

    /** La place assise, invisible. Son age (tickCount) est l'avancement du scan, des deux cotes du reseau. Elle disparait des qu'elle est vide. */
    static final class Seat extends Entity {
        private boolean done;

        Seat(EntityType<? extends Seat> t, Level l) { super(t, l); noPhysics = true; }

        @Override protected void defineSynchedData(SynchedEntityData.Builder b) {}
        @Override protected void readAdditionalSaveData(ValueInput i) {}
        @Override protected void addAdditionalSaveData(ValueOutput o) {}
        @Override public boolean hurtServer(ServerLevel l, DamageSource src, float amount) { return false; }

        @Override
        public void tick() {
            super.tick();
            if (!(level() instanceof ServerLevel l)) return;
            BlockPos q = blockPosition();
            if (!loaded(l, q) || !(getFirstPassenger() instanceof ServerPlayer p)) { ejectPassengers(); discard(); return; }
            Vec3 at = Vec3.atCenterOf(q).add(0, 1, 0);
            if (tickCount == 1) UraniumBosses.sound(l, at, "block.piston.extend", 0.7f, 0.6f);
            if (tickCount > FALL && tickCount % 20 == 0) {
                UraniumVfx.play(l, UraniumVfx.LINK, p.getEyePosition(), new Vec3(0, 1.1, 0), 1, 0x5FE0E0);
                UraniumBosses.sound(l, at, "block.beacon.ambient", 0.7f, 1 + tickCount / 350f);
            }
            if (tickCount < TIME) return;
            done = true;
            UraniumReactor.set(l, q, "formed", false);
            Vec3 out = Vec3.atCenterOf(q.relative(UraniumReactor.facing(l.getBlockState(q))));
            ItemEntity i = new ItemEntity(l, out.x, out.y, out.z, brain(p.getUUID(), p.getGameProfile().name()), 0, 0.1, 0);
            i.setDefaultPickUpDelay();
            l.addFreshEntity(i);
            ejectPassengers();
            discard();
            UraniumBosses.sound(l, at, "block.beacon.power_select", 1, 1.4f);
            say(p, "Industrial brain ready", ChatFormatting.GREEN);
        }

        @Override
        protected void addPassenger(Entity p) {
            super.addPassenger(p);
            p.setYRot(getYRot());
            p.setXRot(0);
            p.setYHeadRot(getYRot());
        }

        @Override
        protected void removePassenger(Entity p) {
            super.removePassenger(p);
            if (done || !(level() instanceof ServerLevel l) || !(p instanceof ServerPlayer s) || !loaded(l, blockPosition())) return;
            UraniumBosses.sound(l, position(), "block.beacon.deactivate", 1, 1.4f);
            say(s, "Scan stopped: the core is still in the chair", ChatFormatting.RED);
        }

        /** Meme limite que le bateau : on regarde autour de soi sans se devisser le cou. */
        @Override
        public void onPassengerTurned(Entity p) {
            p.setYBodyRot(getYRot());
            float d = Mth.wrapDegrees(p.getYRot() - getYRot()), c = Mth.clamp(d, -105, 105) - d;
            p.yRotO += c;
            p.setYRot(p.getYRot() + c);
            p.setYHeadRot(p.getYRot());
        }

        @Override
        public Vec3 getDismountLocationForPassenger(LivingEntity p) {
            Vec3 front = Vec3.atBottomCenterOf(blockPosition().relative(getDirection()));
            return level().noCollision(p, p.getDimensions(Pose.STANDING).makeBoundingBox(front)) ? front : Vec3.atBottomCenterOf(blockPosition().above());
        }
    }

    static ItemStack brain(UUID who, String name) {
        ItemStack s = new ItemStack(UraniumBosses.item("industrial_brain"));
        CustomData.update(DataComponents.CUSTOM_DATA, s, t -> { t.putString("uuid", who.toString()); t.putString("name", name); });
        s.set(DataComponents.ITEM_NAME, Component.literal("Industrial Brain (" + name + ")"));
        return s;
    }

    // ================================================================== poser le corps
    @SubscribeEvent
    public static void place(PlayerInteractEvent.RightClickBlock e) {
        ItemStack held = e.getItemStack();
        if (e.isCanceled() || !UraniumBosses.holds(held, "copilot_body")) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l)) return;
        BlockPos q = e.getPos().relative(e.getFace() == null ? net.minecraft.core.Direction.UP : e.getFace());
        Copilot c = new Copilot(TYPE, l);
        c.snapTo(q.getX() + 0.5, q.getY(), q.getZ() + 0.5, p.getYRot() + 180, 0);
        c.setYBodyRot(c.getYRot());
        c.setYHeadRot(c.getYRot());
        if (!l.noCollision(c)) { say(p, "Not enough room", ChatFormatting.RED); return; }
        l.addFreshEntity(c);
        held.consume(1, p);
        UraniumBosses.sound(l, c.position(), "block.anvil.place", 0.6f, 1.4f);
        say(p, "Give it an industrial brain", ChatFormatting.AQUA);
    }

    // ================================================================== le robot
    public static final class Copilot extends TamableAnimal {
        static final int STAY = 0, FOLLOW = 1, PILOT = 2;
        private static final String[] ORDERS = {"Copilot: stay here", "Copilot: follow me", "Copilot: follow me and take the other seat"};
        /** Accessoires (objet copilot_<nom>, os acc_<nom>) et leur emplacement : un seul par emplacement. */
        static final Map<String, String> WEAR = Map.ofEntries(Map.entry("horns", "head"), Map.entry("tufts", "head"), Map.entry("hard_hat", "head"), Map.entry("top_hat", "head"), Map.entry("goggles", "face"), Map.entry("visor", "face"),
            Map.entry("cape", "back"), Map.entry("towers", "back"), Map.entry("wings", "back"), Map.entry("pads", "shoulders"), Map.entry("scarf", "neck"));
        private static final EntityDataAccessor<String> WORN = SynchedEntityData.defineId(Copilot.class, EntityDataSerializers.STRING);
        private static final EntityDataAccessor<Integer> DYE = SynchedEntityData.defineId(Copilot.class, EntityDataSerializers.INT);
        private static final EntityDataAccessor<Integer> ORDER = SynchedEntityData.defineId(Copilot.class, EntityDataSerializers.INT);
        private static final EntityDataAccessor<String> BRAIN = SynchedEntityData.defineId(Copilot.class, EntityDataSerializers.STRING);

        Copilot(EntityType<? extends Copilot> t, Level l) { super(t, l); setPersistenceRequired(); }

        @Override
        protected void defineSynchedData(SynchedEntityData.Builder b) {
            super.defineSynchedData(b);
            b.define(ORDER, STAY).define(BRAIN, "").define(WORN, "").define(DYE, DyeColor.WHITE.getId());
        }

        @Override
        protected void addAdditionalSaveData(ValueOutput o) {
            super.addAdditionalSaveData(o);
            o.putInt("order", order());
            o.putString("brain", entityData.get(BRAIN));
            o.putString("worn", entityData.get(WORN));
            o.putInt("dye", entityData.get(DYE));
        }

        @Override
        protected void readAdditionalSaveData(ValueInput i) {
            super.readAdditionalSaveData(i);
            entityData.set(ORDER, i.getIntOr("order", STAY));
            entityData.set(BRAIN, i.getStringOr("brain", ""));
            entityData.set(WORN, i.getStringOr("worn", ""));
            entityData.set(DYE, i.getIntOr("dye", DyeColor.WHITE.getId()));
        }

        @Override
        protected void registerGoals() {
            goalSelector.addGoal(0, new FloatGoal(this));
            goalSelector.addGoal(1, new SitWhenOrderedToGoal(this));
            goalSelector.addGoal(2, new FollowOwnerGoal(this, 1.15, 5, 2));
            goalSelector.addGoal(3, new LookAtPlayerGoal(this, Player.class, 8));
        }

        /** Un corps qui a recu un cerveau. */
        boolean awake() { return !entityData.get(BRAIN).isEmpty(); }
        int order() { return entityData.get(ORDER); }
        @Override protected boolean isImmobile() { return super.isImmobile() || !awake(); }

        @Override public Component getName() { return hasCustomName() ? super.getName() : Component.literal(awake() ? "Copilot (" + entityData.get(BRAIN) + ")" : "Copilot Body"); }
        @Override public boolean isFood(ItemStack s) { return false; }
        @Override public @Nullable AgeableMob getBreedOffspring(ServerLevel l, AgeableMob o) { return null; }
        @Override public boolean canMate(net.minecraft.world.entity.animal.Animal o) { return false; }
        @Override public boolean canBeLeashed() { return false; }
        @Override public boolean removeWhenFarAway(double d) { return false; }
        @Override protected @Nullable SoundEvent getAmbientSound() { return null; }
        @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.IRON_GOLEM_HURT; }
        @Override protected SoundEvent getDeathSound() { return SoundEvents.IRON_GOLEM_DEATH; }

        @Override
        public InteractionResult mobInteract(Player who, InteractionHand hand) {
            if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
            if (!(who instanceof ServerPlayer p) || !(level() instanceof ServerLevel l)) return InteractionResult.SUCCESS;
            ItemStack s = p.getItemInHand(hand);
            if (awake() && !isOwnedBy(p)) { say(p, "It only obeys " + entityData.get(BRAIN), ChatFormatting.RED); return InteractionResult.SUCCESS; }
            if (dress(l, p, s)) return InteractionResult.SUCCESS;
            if (!awake()) {
                if (UraniumBosses.holds(s, "industrial_brain")) wake(l, p, s);
                else if (p.isSecondaryUseActive() && s.isEmpty()) pack(p);
                else say(p, "No brain: copy yours with a brain scanner", ChatFormatting.YELLOW);
                return InteractionResult.SUCCESS;
            }
            if (UraniumBosses.holds(s, "steel_plate") && getHealth() < getMaxHealth()) {
                heal(20);
                s.consume(1, p);
                UraniumBosses.sound(l, position(), "entity.iron_golem.repair", 1, 1.2f);
                return InteractionResult.SUCCESS;
            }
            if (p.isSecondaryUseActive() && s.isEmpty()) { pack(p); return InteractionResult.SUCCESS; }
            order((order() + 1) % 3);
            say(p, ORDERS[order()], ChatFormatting.AQUA);
            UraniumBosses.sound(l, position(), "block.note_block.bit", 0.7f, 0.9f + 0.25f * order());
            return InteractionResult.SUCCESS;
        }

        // ---------------------------------------------------------- accessoires et peinture, purement decoratifs
        List<String> worn() { return java.util.Arrays.stream(entityData.get(WORN).split(",")).filter(WEAR::containsKey).toList(); }
        /** Couleur de la tole ; le blanc est la peinture d'origine. */
        int tint() { DyeColor c = DyeColor.byId(entityData.get(DYE)); return c == DyeColor.WHITE ? -1 : c.getTextureDiffuseColor(); }
        private static ItemStack piece(String id) { return new ItemStack(UraniumBosses.item("copilot_" + id)); }

        private boolean dress(ServerLevel l, ServerPlayer p, ItemStack s) {
            DyeColor dye = s.get(DataComponents.DYE);
            if (dye != null) {
                if (dye.getId() == entityData.get(DYE)) return true;
                entityData.set(DYE, dye.getId());
                s.consume(1, p);
                UraniumBosses.sound(l, position(), "item.dye.use", 1, 1);
                return true;
            }
            if (s.is(Items.SHEARS)) {
                if (worn().isEmpty()) { say(p, "It wears nothing", ChatFormatting.YELLOW); return true; }
                worn().forEach(w -> p.getInventory().placeItemBackInInventory(piece(w)));
                entityData.set(WORN, "");
                UraniumBosses.sound(l, position(), "item.armor.equip_leather", 1, 0.8f);
                return true;
            }
            String id = WEAR.keySet().stream().filter(w -> UraniumBosses.holds(s, "copilot_" + w)).findFirst().orElse(null);
            if (id == null) return false;
            if (worn().contains(id)) { say(p, "Already on. Use shears to take accessories off", ChatFormatting.YELLOW); return true; }
            var now = new java.util.ArrayList<>(worn());
            s.consume(1, p);
            now.removeIf(w -> { boolean same = WEAR.get(w).equals(WEAR.get(id)); if (same) p.getInventory().placeItemBackInInventory(piece(w)); return same; });
            now.add(id);
            entityData.set(WORN, String.join(",", now));
            UraniumBosses.sound(l, position(), "item.armor.equip_iron", 1, 1.2f);
            return true;
        }

        private void order(int o) {
            entityData.set(ORDER, o);
            setOrderedToSit(o == STAY);
            navigation.stop();
        }

        private void wake(ServerLevel l, ServerPlayer p, ItemStack s) {
            CompoundTag t = s.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            String id = t.getStringOr("uuid", "");
            UUID owner = id.isEmpty() ? p.getUUID() : UUID.fromString(id); // cerveau pris dans l'inventaire creatif : celui du joueur
            entityData.set(BRAIN, t.getStringOr("name", p.getGameProfile().name()));
            setTame(true, false);
            setOwnerReference(EntityReference.of(owner));
            order(PILOT);
            s.consume(1, p);
            UraniumBosses.sound(l, position(), "block.beacon.activate", 1, 1.6f);
            UraniumVfx.play(l, UraniumVfx.CRACKLE, getEyePosition(), new Vec3(0, 1, 0), 1, 0x5FE0E0);
            say(p, owner.equals(p.getUUID()) ? "It thinks like you. " + ORDERS[PILOT] : "It thinks like " + entityData.get(BRAIN) + ", and obeys nobody else", ChatFormatting.AQUA);
        }

        private @Nullable ItemStack mind() {
            var o = getOwnerReference();
            return awake() && o != null ? brain(o.getUUID(), entityData.get(BRAIN)) : null;
        }

        /** Reprendre le robot : le corps d'un cote, le cerveau de l'autre. */
        private void pack(ServerPlayer p) {
            if (awake() && getHealth() < getMaxHealth()) { say(p, "Repair it with steel plates first", ChatFormatting.RED); return; }
            ItemStack mind = mind();
            p.getInventory().placeItemBackInInventory(new ItemStack(UraniumBosses.item("copilot_body")));
            if (mind != null) p.getInventory().placeItemBackInInventory(mind);
            worn().forEach(w -> p.getInventory().placeItemBackInInventory(piece(w)));
            discard();
        }

        @Override
        protected void dropCustomDeathLoot(ServerLevel l, DamageSource s, boolean byPlayer) {
            super.dropCustomDeathLoot(l, s, byPlayer);
            ItemStack mind = mind(); // le corps est perdu, pas le cerveau
            if (mind != null) spawnAtLocation(l, mind);
            worn().forEach(w -> spawnAtLocation(l, piece(w)));
        }

        @Override
        public void aiStep() {
            super.aiStep();
            if (!(level() instanceof ServerLevel) || tickCount % 10 != 0 || !awake()) return;
            LivingEntity o = getOwner();
            if (getVehicle() instanceof UraniumColossus.Colossus v) {
                if (o == null || o.getVehicle() != v || order() != PILOT) stopRiding();
            } else if (order() == PILOT && o instanceof Player && o.getVehicle() instanceof UraniumColossus.Colossus v && v.getPassengers().size() < 2 && distanceToSqr(o) < 48 * 48) startRiding(v, true, true);
        }
    }

    // ================================================================== client
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        private Client() {}

        @SubscribeEvent
        public static void renderers(EntityRenderersEvent.RegisterRenderers e) {
            e.registerEntityRenderer(TYPE, Draw::new);
            e.registerEntityRenderer(SEAT, NoopRenderer::new);
            e.registerBlockEntityRenderer(UraniumModBlockEntities.BRAIN_SCANNER.get(), c -> { UraniumColossus.Client.RIGS.remove("colossus_scanner"); return new Chair(); });
        }

        // ---------------------------------------------------------- le scanner : la couronne descend sur la tete, l'anneau balaie
        static final class ChairState extends BlockEntityRenderState { Direction facing = Direction.NORTH; boolean core; float age = -1, down, now; }

        static final class Chair implements BlockEntityRenderer<BlockEntity, ChairState> {
            @Override public ChairState createRenderState() { return new ChairState(); }
            @Override public AABB getRenderBoundingBox(BlockEntity be) { return new AABB(be.getBlockPos()).expandTowards(0, 2, 0); }

            @Override
            public void extractRenderState(BlockEntity be, ChairState s, float t, Vec3 cam, ModelFeatureRenderer.@Nullable CrumblingOverlay crack) {
                BlockEntityRenderState.extractBase(be, s, crack);
                Level l = be.getLevel();
                if (l == null) return;
                s.facing = UraniumReactor.facing(be.getBlockState());
                s.core = loaded(l, be.getBlockPos());
                s.lightCoords = LevelRenderer.getLightCoords(l, be.getBlockPos().above());
                Seat seat = seat(l, be.getBlockPos());
                s.age = seat == null ? -1 : seat.tickCount + t;
                s.now = l.getGameTime() % 1000000 + t;
                float[] m = UraniumColossus.Client.MOVES.computeIfAbsent(be, b -> new float[2]);
                float dt = s.now - m[1], goal = s.age >= 0 && s.age < TIME - 14 ? 1 : 0;
                m[1] = s.now;
                m[0] = dt < 0 || dt > 20 ? goal : Mth.clamp(m[0] + Math.signum(goal - m[0]) * dt / (goal > 0 ? FALL * 0.8f : 14), 0, 1);
                s.down = m[0] * m[0] * (3 - 2 * m[0]);
            }

            @Override
            public void submit(ChairState s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
                var r = UraniumColossus.Client.rig("colossus_scanner");
                r.reset();
                boolean on = s.age >= 0;
                r.get("brain").visible = s.core;
                r.shift("crown", new Vec3(0, -4.5 * s.down, 0));
                r.shift("halo", new Vec3(0, on ? -s.down * (4.5 - 4.5 * Math.cos(Math.max(0, s.age - FALL) * 0.13)) : 0, 0));
                r.get("halo").yRot = on ? s.age * s.age * 0.0016f : 0;
                if (s.core) r.shift("brain", new Vec3(0, 0.35 * Math.sin(s.now * (on ? 0.35 : 0.08)), 0));
                pose.pushPose();
                pose.translate(0.5, 0, 0.5);
                pose.mulPose(Axis.YP.rotationDegrees(180 - s.facing.toYRot()));
                pose.scale(-1, -1, 1);
                pose.translate(0, -1.5, 0);
                UraniumColossus.Client.draw(r, r.hull, new UraniumColossus.Client.Look(s.lightCoords, s.core, 0, -1, false, false, 1), pose, out);
                pose.popPose();
            }
        }

        static final class State extends EntityRenderState { List<String> worn = List.of(); int tint; float body, head, pitch, walk, speed, death; boolean awake, sit, hurt, hidden; }

        static final class Draw extends EntityRenderer<Copilot, State> {
            Draw(EntityRendererProvider.Context c) { super(c); shadowRadius = 0.4f; }
            @Override public State createRenderState() { return new State(); }

            @Override
            public void extractRenderState(Copilot v, State s, float t) {
                super.extractRenderState(v, s, t);
                s.body = Mth.rotLerp(t, v.yBodyRotO, v.yBodyRot);
                s.head = Mth.clamp(Mth.wrapDegrees(Mth.rotLerp(t, v.yHeadRotO, v.yHeadRot) - s.body), -60, 60);
                s.pitch = v.getXRot(t);
                s.walk = v.walkAnimation.position(t);
                s.speed = Math.min(1, v.walkAnimation.speed(t));
                s.death = v.deathTime > 0 ? Math.min(1, (v.deathTime + t - 1) / 14) : 0;
                s.awake = v.awake();
                s.worn = v.worn();
                s.tint = v.tint();
                s.sit = v.isInSittingPose();
                s.hurt = v.hurtTime > 0;
                s.hidden = UraniumColossus.Client.hidden(v);
            }

            @Override
            public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
                if (s.hidden) return;
                var r = UraniumColossus.Client.rig("copilot");
                r.reset();
                ModelPart head = r.get("head");
                r.get("brain").visible = s.awake;
                for (String w : Copilot.WEAR.keySet()) r.get("acc_" + w).visible = s.worn.contains(w);
                r.get("acc_cape").xRot = 0.08f + 0.5f * s.speed;
                float swing = Mth.cos(s.walk * 0.6662f) * 1.1f * s.speed;
                r.get("leg_r").xRot = swing;
                r.get("leg_l").xRot = -swing;
                r.get("arm_r").xRot = -swing * 0.8f;
                r.get("arm_l").xRot = swing * 0.8f;
                head.yRot = s.head * Mth.DEG_TO_RAD;
                head.xRot = s.awake ? s.pitch * Mth.DEG_TO_RAD : 0.45f; // sans cerveau, la tete pend
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(180 - s.body));
                if (s.death > 0) pose.mulPose(Axis.ZP.rotationDegrees(Mth.sqrt(s.death) * 90));
                pose.scale(-1, -1, 1);
                pose.translate(0, -1.5, 0);
                UraniumColossus.Client.draw(r, r.hull, new UraniumColossus.Client.Look(s.lightCoords, s.awake, s.tint, -1, false, false, 1), pose, out);
                pose.popPose();
                super.submit(s, pose, out, camera);
            }
        }
    }
}
