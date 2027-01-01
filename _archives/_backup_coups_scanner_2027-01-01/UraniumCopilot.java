package net.mcreator.uranium;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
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
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import org.jspecify.annotations.Nullable;

/**
 * Le deuxieme cerveau des colosses, pour jouer seul (demande de dolbe, 2026-12-30) : le scanner copie le cerveau du joueur sur un noyau vierge,
 * et ce cerveau industriel anime un robot de la taille d'un joueur, qui prend l'autre siege d'un UraniumColossus.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumCopilot {
    private UraniumCopilot() {}

    static final String SCANNER = "brain_scanner";
    private static final String LEFT = "scan_left", WHO = "scan_uuid", NAME = "scan_name";
    private static final int TIME = 200, STEP = 5;
    private static final double RANGE = 3.5;

    static EntityType<Copilot> TYPE;

    @SubscribeEvent
    public static void register(RegisterEvent e) {
        e.register(Registries.ENTITY_TYPE, h -> {
            TYPE = EntityType.Builder.<Copilot>of(Copilot::new, MobCategory.MISC).noLootTable().sized(0.6f, 1.85f).eyeHeight(1.6f).clientTrackingRange(10).build(ResourceKey.create(Registries.ENTITY_TYPE, UraniumColossus.id("copilot")));
            h.register(UraniumColossus.id("copilot"), TYPE);
        });
    }

    @SubscribeEvent
    public static void attributes(EntityAttributeCreationEvent e) {
        e.put(TYPE, Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 60).add(Attributes.MOVEMENT_SPEED, 0.32).add(Attributes.ARMOR, 10).add(Attributes.FOLLOW_RANGE, 32).add(Attributes.TEMPT_RANGE, 10).build());
    }

    private static void say(Player p, String s, ChatFormatting c) { UraniumColossus.say(p, s, c); }

    // ================================================================== scanner
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void scan(PlayerInteractEvent.RightClickBlock e) {
        if (e.isCanceled() || !UraniumReactor.path(e.getLevel().getBlockState(e.getPos())).equals(SCANNER)) return;
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (e.getHand() != InteractionHand.MAIN_HAND || !(e.getEntity() instanceof ServerPlayer p) || !(e.getLevel() instanceof ServerLevel l)) return;
        CompoundTag d = UraniumReactor.data(l, e.getPos());
        if (d == null) return;
        ItemStack held = p.getMainHandItem();
        if (d.getIntOr(LEFT, 0) > 0) { say(p, "Scan in progress: " + d.getStringOr(NAME, ""), ChatFormatting.YELLOW); return; }
        if (!UraniumBosses.holds(held, "blank_brain")) { say(p, "Put in a blank neural core to copy your brain", ChatFormatting.YELLOW); return; }
        held.consume(1, p);
        d.putInt(LEFT, TIME);
        d.putString(WHO, p.getUUID().toString());
        d.putString(NAME, p.getGameProfile().name());
        l.getBlockEntity(e.getPos()).setChanged();
        UraniumReactor.set(l, e.getPos(), "formed", true);
        UraniumBosses.sound(l, Vec3.atCenterOf(e.getPos()), "block.beacon.activate", 1, 1.4f);
        say(p, "Scanning: stay close", ChatFormatting.AQUA);
    }

    @SubscribeEvent
    public static void tick(LevelTickEvent.Post e) {
        if (!(e.getLevel() instanceof ServerLevel l) || l.getGameTime() % STEP != 0) return;
        for (BlockPos q : UraniumReactor.live(l, SCANNER)) {
            CompoundTag d = UraniumReactor.data(l, q);
            int left = d == null ? 0 : d.getIntOr(LEFT, 0);
            if (left <= 0) continue;
            Vec3 at = Vec3.atCenterOf(q).add(0, 1, 0);
            ServerPlayer p = l.getServer().getPlayerList().getPlayer(UUID.fromString(d.getStringOr(WHO, "")));
            if (p == null || p.level() != l || !p.isAlive() || p.distanceToSqr(at.x, at.y - 1, at.z) > RANGE * RANGE) {
                stop(l, q, d, new ItemStack(UraniumBosses.item("blank_brain")));
                UraniumBosses.sound(l, at, "block.beacon.deactivate", 1, 1.4f);
                if (p != null) say(p, "Scan lost: you moved too far away", ChatFormatting.RED);
                continue;
            }
            left -= STEP;
            d.putInt(LEFT, left);
            l.getBlockEntity(q).setChanged();
            if (left > 0) {
                say(p, "Copying neural pattern " + (TIME - left) * 100 / TIME + "%", ChatFormatting.AQUA);
                if (left % 20 == 0) { UraniumVfx.play(l, UraniumVfx.LINK, p.getEyePosition(), at.subtract(p.getEyePosition()), 1, 0x5FE0E0); UraniumBosses.sound(l, at, "block.beacon.ambient", 0.7f, 1 + (TIME - left) / 250f); }
                continue;
            }
            stop(l, q, d, brain(p.getUUID(), p.getGameProfile().name()));
            UraniumBosses.sound(l, at, "block.beacon.power_select", 1, 1.4f);
            say(p, "Industrial brain ready", ChatFormatting.GREEN);
        }
    }

    private static void stop(ServerLevel l, BlockPos q, CompoundTag d, ItemStack out) {
        d.remove(LEFT);
        d.remove(WHO);
        d.remove(NAME);
        l.getBlockEntity(q).setChanged();
        UraniumReactor.set(l, q, "formed", false);
        ItemEntity i = new ItemEntity(l, q.getX() + 0.5, q.getY() + 1.1, q.getZ() + 0.5, out);
        i.setDefaultPickUpDelay();
        l.addFreshEntity(i);
    }

    /** Bloc casse pendant un scan : le noyau vierge est rendu. */
    @SubscribeEvent
    public static void broken(BlockDropsEvent e) {
        if (!UraniumReactor.path(e.getState()).equals(SCANNER) || e.getBlockEntity() == null || e.getBlockEntity().getPersistentData().getIntOr(LEFT, 0) <= 0) return;
        e.getDrops().add(new ItemEntity(e.getLevel(), e.getPos().getX() + 0.5, e.getPos().getY() + 0.5, e.getPos().getZ() + 0.5, new ItemStack(UraniumBosses.item("blank_brain"))));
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
        public static void renderers(EntityRenderersEvent.RegisterRenderers e) { e.registerEntityRenderer(TYPE, Draw::new); }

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
