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

public class ThoriumbossEntity extends Monster {
	public static final EntityDataAccessor<Integer> DATA_dying = SynchedEntityData.defineId(ThoriumbossEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Boolean> DATA_mort = SynchedEntityData.defineId(ThoriumbossEntity.class, EntityDataSerializers.BOOLEAN);
	public static final EntityDataAccessor<Integer> DATA_attack = SynchedEntityData.defineId(ThoriumbossEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_phase = SynchedEntityData.defineId(ThoriumbossEntity.class, EntityDataSerializers.INT);
	public static final EntityDataAccessor<Integer> DATA_poise = SynchedEntityData.defineId(ThoriumbossEntity.class, EntityDataSerializers.INT);
	public final AnimationState animationState0 = new AnimationState();
	public final AnimationState animationState1 = new AnimationState();
	public final AnimationState animationState2 = new AnimationState();
	public final AnimationState animationState4 = new AnimationState();
	public final AnimationState animationState5 = new AnimationState();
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
	private final ServerBossEvent bossInfo = new ServerBossEvent(Mth.createInsecureUUID(this.random), this.getDisplayName(), ServerBossEvent.BossBarColor.GREEN, ServerBossEvent.BossBarOverlay.PROGRESS);

	public ThoriumbossEntity(EntityType<ThoriumbossEntity> type, Level world) {
		super(type, world);
		xpReward = 0;
		setNoAi(false);
		setPersistenceRequired();
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_dying, 0);
		builder.define(DATA_mort, false);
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
		valueOutput.putInt("Datadying", this.entityData.get(DATA_dying));
		valueOutput.putBoolean("Datamort", this.entityData.get(DATA_mort));
		valueOutput.putInt("Dataattack", this.entityData.get(DATA_attack));
		valueOutput.putInt("Dataphase", this.entityData.get(DATA_phase));
		valueOutput.putInt("Datapoise", this.entityData.get(DATA_poise));
	}

	@Override
	public void readAdditionalSaveData(ValueInput valueInput) {
		super.readAdditionalSaveData(valueInput);
		this.entityData.set(DATA_dying, valueInput.getIntOr("Datadying", 0));
		this.entityData.set(DATA_mort, valueInput.getBooleanOr("Datamort", false));
		this.entityData.set(DATA_attack, valueInput.getIntOr("Dataattack", 0));
		this.entityData.set(DATA_phase, valueInput.getIntOr("Dataphase", 0));
		this.entityData.set(DATA_poise, valueInput.getIntOr("Datapoise", 0));
	}

	@Override
	public void tick() {
		super.tick();
		if (this.level().isClientSide()) {
			this.animationState0.animateWhen(true, this.tickCount);
			this.animationState1.animateWhen(DonarPhaseTwoProcedure.execute(this), this.tickCount);
			this.animationState2.animateWhen(DonarIdleProcedure.execute(this), this.tickCount);
			this.animationState4.animateWhen(DonarAttackComboProcedure.execute(this), this.tickCount);
			this.animationState5.animateWhen(DonarAttackThrowProcedure.execute(this), this.tickCount);
			this.animationState6.animateWhen(DonarAttackLeapProcedure.execute(this), this.tickCount);
			this.animationState7.animateWhen(DonarAttackBoltsProcedure.execute(this), this.tickCount);
			this.animationState8.animateWhen(DonarAttackRodsProcedure.execute(this), this.tickCount);
			this.animationState9.animateWhen(DonarAttackSpinProcedure.execute(this), this.tickCount);
			this.animationState10.animateWhen(DonarAttackStormProcedure.execute(this), this.tickCount);
			this.animationState11.animateWhen(DonarAttackClapProcedure.execute(this), this.tickCount);
			this.animationState12.animateWhen(DonarDashProcedure.execute(this), this.tickCount);
			this.animationState13.animateWhen(DonarPhaseChangeProcedure.execute(this), this.tickCount);
			this.animationState14.animateWhen(DonarStaggerProcedure.execute(this), this.tickCount);
			this.animationState15.animateWhen(DonarIntroProcedure.execute(this), this.tickCount);
			this.animationState16.animateWhen(DonarDeathProcedure.execute(this), this.tickCount);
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
		builder = builder.add(Attributes.MOVEMENT_SPEED, 0.29);
		builder = builder.add(Attributes.MAX_HEALTH, 450);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 12);
		builder = builder.add(Attributes.FOLLOW_RANGE, 64);
		builder = builder.add(Attributes.STEP_HEIGHT, 1.25);
		builder = builder.add(Attributes.KNOCKBACK_RESISTANCE, 1);
		return builder;
	}
}