package net.mcreator.uranium.entity;

import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.common.NeoForgeMod;

import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.util.Mth;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;

import net.mcreator.uranium.procedures.*;

public class DemonCoreEntity extends Monster {
	public static final EntityDataAccessor<Integer> DATA_attack = SynchedEntityData.defineId(DemonCoreEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_phase = SynchedEntityData.defineId(DemonCoreEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_poise = SynchedEntityData.defineId(DemonCoreEntity.class, EntityDataSerializers.INT);
	public final AnimationState animationState0 = new AnimationState();
	public final AnimationState animationState1 = new AnimationState();
	public final AnimationState animationState2 = new AnimationState();
	public final AnimationState animationState3 = new AnimationState();
	public final AnimationState animationState4 = new AnimationState();
	public final AnimationState animationState6 = new AnimationState();
	public final AnimationState animationState7 = new AnimationState();
	public final AnimationState animationState8 = new AnimationState();
	public final AnimationState animationState9 = new AnimationState();
	public final AnimationState animationState10 = new AnimationState();
	public final AnimationState animationState11 = new AnimationState();
	public final AnimationState animationState12 = new AnimationState();
	public final AnimationState animationState13 = new AnimationState();
	public final AnimationState animationState14 = new AnimationState();
	public final AnimationState animationState15 = new AnimationState();
	public final AnimationState animationState16 = new AnimationState();
	public final AnimationState animationState17 = new AnimationState();
	public final AnimationState animationState18 = new AnimationState();
	public final AnimationState animationState19 = new AnimationState();
	public final AnimationState animationState20 = new AnimationState();
	public final AnimationState animationState21 = new AnimationState();
	public final AnimationState animationState22 = new AnimationState();
	public final AnimationState animationState23 = new AnimationState();
	public final AnimationState animationState24 = new AnimationState();
	public final AnimationState animationState25 = new AnimationState();
	public final AnimationState animationState26 = new AnimationState();
	public final AnimationState animationState27 = new AnimationState();
	public final AnimationState animationState28 = new AnimationState();
	public final AnimationState animationState29 = new AnimationState();
	public final AnimationState animationState30 = new AnimationState();
	public final AnimationState animationState31 = new AnimationState();
	public final AnimationState animationState32 = new AnimationState();
	public final AnimationState animationState33 = new AnimationState();
	public final AnimationState animationState34 = new AnimationState();
	public final AnimationState animationState35 = new AnimationState();
	public final AnimationState animationState36 = new AnimationState();
	private final ServerBossEvent bossInfo = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(), ServerBossEvent.BossBarColor.BLUE, ServerBossEvent.BossBarOverlay.PROGRESS);

	public DemonCoreEntity(EntityType<DemonCoreEntity> type, Level world) {
		super(type, world);
		xpReward = 0;
		setNoAi(false);
		setPersistenceRequired();
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_attack, 0);
		builder.define(DATA_phase, 0);
		builder.define(DATA_poise, 0);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();

	}

	@Override
	public boolean removeWhenFarAway(double distanceToClosestPlayer) {
		return false;
	}

	@Override
	public void playStepSound(BlockPos pos, BlockState blockIn) {
		this.playSound(BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("intentionally_empty")), 0.15f, 1);
	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.iron_golem.damage"));
	}

	@Override
	public SoundEvent getDeathSound() {
		return BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.generic.death"));
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource damagesource, float amount) {
		if (damagesource.is(DamageTypes.IN_FIRE))
			return false;
		if (damagesource.is(DamageTypes.FALL))
			return false;
		if (damagesource.is(DamageTypes.CACTUS))
			return false;
		if (damagesource.is(DamageTypes.DROWN))
			return false;
		if (damagesource.is(DamageTypes.LIGHTNING_BOLT))
			return false;
		if (damagesource.is(DamageTypes.WITHER) || damagesource.is(DamageTypes.WITHER_SKULL))
			return false;
		return super.hurtServer(level, damagesource, amount);
	}

	@Override
	public void addAdditionalSaveData(ValueOutput valueOutput) {
		super.addAdditionalSaveData(valueOutput);
		valueOutput.putInt("Dataattack", this.entityData.get(DATA_attack));
		valueOutput.putInt("Dataphase", this.entityData.get(DATA_phase));
		valueOutput.putInt("Datapoise", this.entityData.get(DATA_poise));
	}

	@Override
	public void readAdditionalSaveData(ValueInput valueInput) {
		super.readAdditionalSaveData(valueInput);
		this.entityData.set(DATA_attack, valueInput.getIntOr("Dataattack", 0));
		this.entityData.set(DATA_phase, valueInput.getIntOr("Dataphase", 0));
		this.entityData.set(DATA_poise, valueInput.getIntOr("Datapoise", 0));
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			this.animationState0.animateWhen(DemonCoreUnarmedProcedure.execute(this), this.tickCount);
			this.animationState1.animateWhen(DemonCorePhaseTwoAuraProcedure.execute(this), this.tickCount);
			this.animationState2.animateWhen(DemonCorePhaseThreeAuraProcedure.execute(this), this.tickCount);
			this.animationState3.animateWhen(DemonCoreIdleProcedure.execute(this), this.tickCount);
			this.animationState4.animateWhen(DemonCoreDormantProcedure.execute(this), this.tickCount);
			this.animationState6.animateWhen(DemonCoreIdleGripProcedure.execute(this), this.tickCount);
			this.animationState7.animateWhen(DemonCoreComboProcedure.execute(this), this.tickCount);
			this.animationState8.animateWhen(DemonCoreStompProcedure.execute(this), this.tickCount);
			this.animationState9.animateWhen(DemonCoreLeapProcedure.execute(this), this.tickCount);
			this.animationState10.animateWhen(DemonCoreGuardProcedure.execute(this), this.tickCount);
			this.animationState11.animateWhen(DemonCoreCounterProcedure.execute(this), this.tickCount);
			this.animationState12.animateWhen(DemonCoreBeamProcedure.execute(this), this.tickCount);
			this.animationState13.animateWhen(DemonCoreMeteorsProcedure.execute(this), this.tickCount);
			this.animationState14.animateWhen(DemonCoreBricksProcedure.execute(this), this.tickCount);
			this.animationState15.animateWhen(DemonCoreLanceProcedure.execute(this), this.tickCount);
			this.animationState16.animateWhen(DemonCoreImpaleProcedure.execute(this), this.tickCount);
			this.animationState17.animateWhen(DemonCoreCollapseProcedure.execute(this), this.tickCount);
			this.animationState18.animateWhen(DemonCoreGravityProcedure.execute(this), this.tickCount);
			this.animationState19.animateWhen(DemonCoreShadowsProcedure.execute(this), this.tickCount);
			this.animationState20.animateWhen(DemonCoreNovaProcedure.execute(this), this.tickCount);
			this.animationState21.animateWhen(DemonCoreCrossProcedure.execute(this), this.tickCount);
			this.animationState22.animateWhen(DemonCoreBlinkProcedure.execute(this), this.tickCount);
			this.animationState23.animateWhen(DemonCoreToPhaseTwoProcedure.execute(this), this.tickCount);
			this.animationState24.animateWhen(DemonCoreToPhaseThreeProcedure.execute(this), this.tickCount);
			this.animationState25.animateWhen(DemonCoreStaggerProcedure.execute(this), this.tickCount);
			this.animationState26.animateWhen(DemonCoreIntroProcedure.execute(this), this.tickCount);
			this.animationState27.animateWhen(DemonCoreDeathProcedure.execute(this), this.tickCount);
			this.animationState28.animateWhen(DemonCoreComboGripProcedure.execute(this), this.tickCount);
			this.animationState29.animateWhen(DemonCoreStompGripProcedure.execute(this), this.tickCount);
			this.animationState30.animateWhen(DemonCoreLeapGripProcedure.execute(this), this.tickCount);
			this.animationState31.animateWhen(DemonCoreGuardGripProcedure.execute(this), this.tickCount);
			this.animationState32.animateWhen(DemonCoreCounterGripProcedure.execute(this), this.tickCount);
			this.animationState33.animateWhen(DemonCoreBeamGripProcedure.execute(this), this.tickCount);
			this.animationState34.animateWhen(DemonCoreMeteorsGripProcedure.execute(this), this.tickCount);
			this.animationState35.animateWhen(DemonCoreBricksGripProcedure.execute(this), this.tickCount);
			this.animationState36.animateWhen(DemonCoreStaggerGripProcedure.execute(this), this.tickCount);
		}
	}

	@Override
	public boolean canDrownInFluidType(FluidType type) {
		double x = this.getX();
		double y = this.getY();
		double z = this.getZ();
		Level world = this.level();
		Entity entity = this;
		return false;
	}

	@Override
	public boolean canBreatheUnderwater() {
		return !this.canDrownInFluidType(NeoForgeMod.WATER_TYPE.value());
	}

	@Override
	public boolean isPushedByFluid() {
		double x = this.getX();
		double y = this.getY();
		double z = this.getZ();
		Level world = this.level();
		Entity entity = this;
		return false;
	}

	@Override
	public void startSeenByPlayer(ServerPlayer player) {
		super.startSeenByPlayer(player);
		this.bossInfo.addPlayer(player);
	}

	@Override
	public void stopSeenByPlayer(ServerPlayer player) {
		super.stopSeenByPlayer(player);
		this.bossInfo.removePlayer(player);
	}

	@Override
	public void customServerAiStep(ServerLevel serverLevel) {
		super.customServerAiStep(serverLevel);
		this.bossInfo.setProgress(this.getHealth() / this.getMaxHealth());
	}

	public static void init(RegisterSpawnPlacementsEvent event) {
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.3);
		builder = builder.add(Attributes.MAX_HEALTH, 1024);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 20);
		builder = builder.add(Attributes.FOLLOW_RANGE, 64);
		builder = builder.add(Attributes.STEP_HEIGHT, 1.5);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1);
		return builder;
	}
}