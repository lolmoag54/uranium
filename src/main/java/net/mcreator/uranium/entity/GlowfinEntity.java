package net.mcreator.uranium.entity;

import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;

public class GlowfinEntity extends PathfinderMob {

	public static final EntityDataAccessor<Integer> DATA_attack = SynchedEntityData.defineId(GlowfinEntity.class, EntityDataSerializers.INT);

	public final AnimationState animationState0 = new AnimationState();

	public GlowfinEntity(EntityType<GlowfinEntity> type, Level world) {
		super(type, world);
		xpReward = 1;
		setNoAi(false);

		this.setPathfindingMalus(PathType.WATER, 0);
		this.moveControl = new MoveControl(this) {
			@Override
			public void tick() {
				if (GlowfinEntity.this.isInWater())
					GlowfinEntity.this.setDeltaMovement(GlowfinEntity.this.getDeltaMovement().add(0, 0.005, 0));

				if (this.operation == MoveControl.Operation.MOVE_TO && !GlowfinEntity.this.getNavigation().isDone()) {
					double dx = this.wantedX - GlowfinEntity.this.getX();
					double dy = this.wantedY - GlowfinEntity.this.getY();
					double dz = this.wantedZ - GlowfinEntity.this.getZ();

					float f = (float) (Mth.atan2(dz, dx) * (double) (180 / Math.PI)) - 90;
					float f1 = (float) (this.speedModifier * GlowfinEntity.this.getAttribute(Attributes.MOVEMENT_SPEED).getValue());

					GlowfinEntity.this.setYRot(this.rotlerp(GlowfinEntity.this.getYRot(), f, 10));
					GlowfinEntity.this.yBodyRot = GlowfinEntity.this.getYRot();
					GlowfinEntity.this.yHeadRot = GlowfinEntity.this.getYRot();

					if (GlowfinEntity.this.isInWater()) {
						GlowfinEntity.this.setSpeed((float) GlowfinEntity.this.getAttribute(Attributes.MOVEMENT_SPEED).getValue());

						float f2 = -(float) (Mth.atan2(dy, (float) Math.sqrt(dx * dx + dz * dz)) * (180 / Math.PI));
						f2 = Mth.clamp(Mth.wrapDegrees(f2), -85, 85);
						GlowfinEntity.this.setXRot(this.rotlerp(GlowfinEntity.this.getXRot(), f2, 5));
						float f3 = Mth.cos(GlowfinEntity.this.getXRot() * (float) (Math.PI / 180.0));

						GlowfinEntity.this.setZza(f3 * f1);
						GlowfinEntity.this.setYya((float) (f1 * dy));
					} else {
						GlowfinEntity.this.setSpeed(f1 * 0.05F);
					}
				} else {
					GlowfinEntity.this.setSpeed(0);
					GlowfinEntity.this.setYya(0);
					GlowfinEntity.this.setZza(0);
				}
			}
		};

	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) {
		super.defineSynchedData(builder);
		builder.define(DATA_attack, 0);
	}

	@Override
	protected PathNavigation createNavigation(Level world) {
		return new WaterBoundPathNavigation(this, world);
	}

	@Override
	protected void registerGoals() {
		super.registerGoals();

		this.goalSelector.addGoal(1, new PanicGoal(this, 2));
		this.goalSelector.addGoal(2, new AvoidEntityGoal<>(this, Player.class, (float) 6, 1.4, 1.8));
		this.goalSelector.addGoal(3, new RandomSwimmingGoal(this, 1.0, 40));

	}

	@Override
	public SoundEvent getHurtSound(DamageSource ds) {
		return BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.cod.hurt"));
	}

	@Override
	public SoundEvent getDeathSound() {
		return BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse("entity.cod.death"));
	}

	@Override
	public boolean hurtServer(ServerLevel level, DamageSource damagesource, float amount) {
		if (damagesource.is(DamageTypes.CACTUS))
			return false;
		if (damagesource.is(DamageTypes.DROWN))
			return false;
		return super.hurtServer(level, damagesource, amount);
	}

	@Override
	public void addAdditionalSaveData(ValueOutput valueOutput) {
		super.addAdditionalSaveData(valueOutput);
		valueOutput.putInt("Dataattack", this.entityData.get(DATA_attack));
	}

	@Override
	public void readAdditionalSaveData(ValueInput valueInput) {
		super.readAdditionalSaveData(valueInput);
		this.entityData.set(DATA_attack, valueInput.getIntOr("Dataattack", 0));
	}

	@Override
	public void tick() {
		super.tick();

		if (this.level().isClientSide()) {
			this.animationState0.animateWhen(true, this.tickCount);
		}
	}

	@Override
	public boolean checkSpawnObstruction(LevelReader world) {
		return world.isUnobstructed(this);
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

	public static void init(RegisterSpawnPlacementsEvent event) {
		event.register(UraniumModEntities.GLOWFIN.get(), SpawnPlacementTypes.IN_WATER, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				(entityType, world, reason, pos, random) -> world.getBlockState(pos).is(Blocks.WATER) && world.getBlockState(pos.above()).is(Blocks.WATER), RegisterSpawnPlacementsEvent.Operation.REPLACE);
	}

	public static AttributeSupplier.Builder createAttributes() {
		AttributeSupplier.Builder builder = Mob.createMobAttributes();
		builder = builder.add(Attributes.MOVEMENT_SPEED, 1);
		builder = builder.add(Attributes.MAX_HEALTH, 4);
		builder = builder.add(Attributes.ARMOR, 0);
		builder = builder.add(Attributes.ATTACK_DAMAGE, 1);
		builder = builder.add(Attributes.FOLLOW_RANGE, 14);

		builder = builder.add(Attributes.STEP_HEIGHT, 1);

		builder = builder.add(NeoForgeMod.SWIM_SPEED, 1);

		return builder;
	}

}