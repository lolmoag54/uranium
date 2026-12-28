/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.uranium.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;

import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;

import net.mcreator.uranium.entity.*;
import net.mcreator.uranium.UraniumMod;

@EventBusSubscriber
public class UraniumModEntities {
	public static final DeferredRegister<EntityType<?>> REGISTRY = DeferredRegister.create(Registries.ENTITY_TYPE, UraniumMod.MODID);
	public static final DeferredHolder<EntityType<?>, EntityType<BakelEntity>> BAKEL = register("bakel",
			EntityType.Builder.<BakelEntity>of(BakelEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(80).setUpdateInterval(3).fireImmune()

					.notInPeaceful().sized(2.4f, 5.9f));
	public static final DeferredHolder<EntityType<?>, EntityType<SporeMotherEntity>> SPORE_MOTHER = register("spore_mother",
			EntityType.Builder.<SporeMotherEntity>of(SporeMotherEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(80).setUpdateInterval(3)

					.notInPeaceful().sized(2.9f, 5.6f));
	public static final DeferredHolder<EntityType<?>, EntityType<CrucibleEntity>> CRUCIBLE = register("crucible",
			EntityType.Builder.<CrucibleEntity>of(CrucibleEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(80).setUpdateInterval(3).fireImmune()

					.notInPeaceful().sized(3.2f, 4.3f));
	public static final DeferredHolder<EntityType<?>, EntityType<GlassWidowEntity>> GLASS_WIDOW = register("glass_widow",
			EntityType.Builder.<GlassWidowEntity>of(GlassWidowEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(80).setUpdateInterval(3)

					.notInPeaceful().sized(3f, 4.4f));
	public static final DeferredHolder<EntityType<?>, EntityType<DosimetristEntity>> DOSIMETRIST = register("dosimetrist",
			EntityType.Builder.<DosimetristEntity>of(DosimetristEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(80).setUpdateInterval(3)

					.notInPeaceful().sized(1.5f, 5.4f));
	public static final DeferredHolder<EntityType<?>, EntityType<TurbineWardenEntity>> TURBINE_WARDEN = register("turbine_warden",
			EntityType.Builder.<TurbineWardenEntity>of(TurbineWardenEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(80).setUpdateInterval(3)

					.notInPeaceful().sized(2.8f, 5.3f));
	public static final DeferredHolder<EntityType<?>, EntityType<PoissonchatteEntity>> POISSONCHATTE = register("poissonchatte",
			EntityType.Builder.<PoissonchatteEntity>of(PoissonchatteEntity::new, MobCategory.WATER_AMBIENT).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).fireImmune()

					.notInPeaceful().sized(0.6f, 1.8f));
	public static final DeferredHolder<EntityType<?>, EntityType<CrystalstagEntity>> CRYSTALSTAG = register("crystalstag",
			EntityType.Builder.<CrystalstagEntity>of(CrystalstagEntity::new, MobCategory.AMBIENT).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).fireImmune()

					.sized(2f, 4f));
	public static final DeferredHolder<EntityType<?>, EntityType<ThoriumbossEntity>> THORIUMBOSS = register("thoriumboss",
			EntityType.Builder.<ThoriumbossEntity>of(ThoriumbossEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(96).setUpdateInterval(3).fireImmune()

					.notInPeaceful().sized(2f, 4.6f));
	public static final DeferredHolder<EntityType<?>, EntityType<VaelkorEntity>> VAELKOR = register("vaelkor",
			EntityType.Builder.<VaelkorEntity>of(VaelkorEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(96).setUpdateInterval(3).fireImmune()

					.notInPeaceful().sized(1.7f, 4f));
	public static final DeferredHolder<EntityType<?>, EntityType<DemonCoreEntity>> DEMON_CORE = register("demon_core",
			EntityType.Builder.<DemonCoreEntity>of(DemonCoreEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).fireImmune()

					.notInPeaceful().sized(3.4f, 7.6f));
	public static final DeferredHolder<EntityType<?>, EntityType<OrlogarEntity>> ORLOGAR = register("orlogar",
			EntityType.Builder.<OrlogarEntity>of(OrlogarEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(96).setUpdateInterval(3).fireImmune()

					.notInPeaceful().sized(1.8f, 4.4f));
	public static final DeferredHolder<EntityType<?>, EntityType<ElephantFootEntity>> ELEPHANT_FOOT = register("elephant_foot",
			EntityType.Builder.<ElephantFootEntity>of(ElephantFootEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).fireImmune()

					.notInPeaceful().sized(1.5f, 1.7f));
	public static final DeferredHolder<EntityType<?>, EntityType<UnstableNucleusEntity>> UNSTABLE_NUCLEUS = register("unstable_nucleus",
			EntityType.Builder.<UnstableNucleusEntity>of(UnstableNucleusEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(0.9f, 1.3f));
	public static final DeferredHolder<EntityType<?>, EntityType<CableCentipedeEntity>> CABLE_CENTIPEDE = register("cable_centipede",
			EntityType.Builder.<CableCentipedeEntity>of(CableCentipedeEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(1.1f, 0.7f));
	public static final DeferredHolder<EntityType<?>, EntityType<WasteRoachEntity>> WASTE_ROACH = register("waste_roach",
			EntityType.Builder.<WasteRoachEntity>of(WasteRoachEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(0.8f, 0.5f));
	public static final DeferredHolder<EntityType<?>, EntityType<YellowcakeSlimeEntity>> YELLOWCAKE_SLIME = register("yellowcake_slime",
			EntityType.Builder.<YellowcakeSlimeEntity>of(YellowcakeSlimeEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(0.95f, 0.85f));
	public static final DeferredHolder<EntityType<?>, EntityType<LeadGolemEntity>> LEAD_GOLEM = register("lead_golem",
			EntityType.Builder.<LeadGolemEntity>of(LeadGolemEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(1.3f, 2.35f));
	public static final DeferredHolder<EntityType<?>, EntityType<RedPineEntity>> RED_PINE = register("red_pine",
			EntityType.Builder.<RedPineEntity>of(RedPineEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(1.3f, 3.9f));
	public static final DeferredHolder<EntityType<?>, EntityType<TwinVultureEntity>> TWIN_VULTURE = register("twin_vulture",
			EntityType.Builder.<TwinVultureEntity>of(TwinVultureEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(1f, 0.9f));
	public static final DeferredHolder<EntityType<?>, EntityType<CesiumToadEntity>> CESIUM_TOAD = register("cesium_toad",
			EntityType.Builder.<CesiumToadEntity>of(CesiumToadEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(1f, 0.8f));
	public static final DeferredHolder<EntityType<?>, EntityType<TowerStriderEntity>> TOWER_STRIDER = register("tower_strider",
			EntityType.Builder.<TowerStriderEntity>of(TowerStriderEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(2.4f, 5.2f));
	public static final DeferredHolder<EntityType<?>, EntityType<SurveyDroneEntity>> SURVEY_DRONE = register("survey_drone",
			EntityType.Builder.<SurveyDroneEntity>of(SurveyDroneEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(0.9f, 0.8f));
	public static final DeferredHolder<EntityType<?>, EntityType<RoofRoverEntity>> ROOF_ROVER = register("roof_rover",
			EntityType.Builder.<RoofRoverEntity>of(RoofRoverEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(1.6f, 1.3f));
	public static final DeferredHolder<EntityType<?>, EntityType<ControlSpiderEntity>> CONTROL_SPIDER = register("control_spider",
			EntityType.Builder.<ControlSpiderEntity>of(ControlSpiderEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(1.5f, 1.6f));
	public static final DeferredHolder<EntityType<?>, EntityType<CherenkovJellyEntity>> CHERENKOV_JELLY = register("cherenkov_jelly",
			EntityType.Builder.<CherenkovJellyEntity>of(CherenkovJellyEntity::new, MobCategory.AMBIENT).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(0.9f, 1.6f));
	public static final DeferredHolder<EntityType<?>, EntityType<SporePufferEntity>> SPORE_PUFFER = register("spore_puffer",
			EntityType.Builder.<SporePufferEntity>of(SporePufferEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(1.1f, 1.15f));
	public static final DeferredHolder<EntityType<?>, EntityType<BoneSeekerEntity>> BONE_SEEKER = register("bone_seeker",
			EntityType.Builder.<BoneSeekerEntity>of(BoneSeekerEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(0.6f, 1.95f));
	public static final DeferredHolder<EntityType<?>, EntityType<RadshroomEntity>> RADSHROOM = register("radshroom",
			EntityType.Builder.<RadshroomEntity>of(RadshroomEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(0.8f, 1.3f));
	public static final DeferredHolder<EntityType<?>, EntityType<SumpRatEntity>> SUMP_RAT = register("sump_rat",
			EntityType.Builder.<SumpRatEntity>of(SumpRatEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(0.6f, 0.6f));
	public static final DeferredHolder<EntityType<?>, EntityType<IsotopeHoundEntity>> ISOTOPE_HOUND = register("isotope_hound",
			EntityType.Builder.<IsotopeHoundEntity>of(IsotopeHoundEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(0.9f, 1.15f));
	public static final DeferredHolder<EntityType<?>, EntityType<GlassSnailEntity>> GLASS_SNAIL = register("glass_snail",
			EntityType.Builder.<GlassSnailEntity>of(GlassSnailEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(0.8f, 0.85f));
	public static final DeferredHolder<EntityType<?>, EntityType<TritiumFireflyEntity>> TRITIUM_FIREFLY = register("tritium_firefly",
			EntityType.Builder.<TritiumFireflyEntity>of(TritiumFireflyEntity::new, MobCategory.AMBIENT).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(0.4f, 0.4f));
	public static final DeferredHolder<EntityType<?>, EntityType<ShardRollerEntity>> SHARD_ROLLER = register("shard_roller",
			EntityType.Builder.<ShardRollerEntity>of(ShardRollerEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(0.75f, 0.8f));
	public static final DeferredHolder<EntityType<?>, EntityType<IodineGoatEntity>> IODINE_GOAT = register("iodine_goat",
			EntityType.Builder.<IodineGoatEntity>of(IodineGoatEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(0.9f, 1.3f));
	public static final DeferredHolder<EntityType<?>, EntityType<PlasmaMosquitoEntity>> PLASMA_MOSQUITO = register("plasma_mosquito",
			EntityType.Builder.<PlasmaMosquitoEntity>of(PlasmaMosquitoEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(0.6f, 0.7f));
	public static final DeferredHolder<EntityType<?>, EntityType<AshmaneEntity>> ASHMANE = register("ashmane",
			EntityType.Builder.<AshmaneEntity>of(AshmaneEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(1.3f, 1.75f));
	public static final DeferredHolder<EntityType<?>, EntityType<TripodHenEntity>> TRIPOD_HEN = register("tripod_hen",
			EntityType.Builder.<TripodHenEntity>of(TripodHenEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(0.5f, 0.95f));
	public static final DeferredHolder<EntityType<?>, EntityType<WormwoodBoarEntity>> WORMWOOD_BOAR = register("wormwood_boar",
			EntityType.Builder.<WormwoodBoarEntity>of(WormwoodBoarEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(1f, 1.1f));
	public static final DeferredHolder<EntityType<?>, EntityType<SunflowerSentinelEntity>> SUNFLOWER_SENTINEL = register("sunflower_sentinel",
			EntityType.Builder.<SunflowerSentinelEntity>of(SunflowerSentinelEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(0.8f, 2f));
	public static final DeferredHolder<EntityType<?>, EntityType<ScalpelMantisEntity>> SCALPEL_MANTIS = register("scalpel_mantis",
			EntityType.Builder.<ScalpelMantisEntity>of(ScalpelMantisEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(0.8f, 1.5f));
	public static final DeferredHolder<EntityType<?>, EntityType<CoolantEelEntity>> COOLANT_EEL = register("coolant_eel",
			EntityType.Builder.<CoolantEelEntity>of(CoolantEelEntity::new, MobCategory.WATER_CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(0.8f, 0.6f));
	public static final DeferredHolder<EntityType<?>, EntityType<LostLiquidatorEntity>> LOST_LIQUIDATOR = register("lost_liquidator",
			EntityType.Builder.<LostLiquidatorEntity>of(LostLiquidatorEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(0.7f, 1.95f));
	public static final DeferredHolder<EntityType<?>, EntityType<VesperEntity>> VESPER = register("vesper",
			EntityType.Builder.<VesperEntity>of(VesperEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(96).setUpdateInterval(3).fireImmune()

					.notInPeaceful().sized(1.1f, 3.4f));
	public static final DeferredHolder<EntityType<?>, EntityType<AshBearEntity>> ASH_BEAR = register("ash_bear",
			EntityType.Builder.<AshBearEntity>of(AshBearEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(1.6f, 1.7f));
	public static final DeferredHolder<EntityType<?>, EntityType<DrumCrabEntity>> DRUM_CRAB = register("drum_crab",
			EntityType.Builder.<DrumCrabEntity>of(DrumCrabEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(1.1f, 1.3f));
	public static final DeferredHolder<EntityType<?>, EntityType<HauntedGloveboxEntity>> HAUNTED_GLOVEBOX = register("haunted_glovebox",
			EntityType.Builder.<HauntedGloveboxEntity>of(HauntedGloveboxEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(1.1f, 1.25f));
	public static final DeferredHolder<EntityType<?>, EntityType<TrenchWormEntity>> TRENCH_WORM = register("trench_worm",
			EntityType.Builder.<TrenchWormEntity>of(TrenchWormEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(0.9f, 3.2f));
	public static final DeferredHolder<EntityType<?>, EntityType<LampMothEntity>> LAMP_MOTH = register("lamp_moth",
			EntityType.Builder.<LampMothEntity>of(LampMothEntity::new, MobCategory.AMBIENT).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(0.7f, 0.6f));
	public static final DeferredHolder<EntityType<?>, EntityType<RodScorpionEntity>> ROD_SCORPION = register("rod_scorpion",
			EntityType.Builder.<RodScorpionEntity>of(RodScorpionEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(1.8f, 1.3f));
	public static final DeferredHolder<EntityType<?>, EntityType<SarcophagusTortoiseEntity>> SARCOPHAGUS_TORTOISE = register("sarcophagus_tortoise",
			EntityType.Builder.<SarcophagusTortoiseEntity>of(SarcophagusTortoiseEntity::new, MobCategory.CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(1.9f, 1.55f));
	public static final DeferredHolder<EntityType<?>, EntityType<RadonWraithEntity>> RADON_WRAITH = register("radon_wraith",
			EntityType.Builder.<RadonWraithEntity>of(RadonWraithEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(0.8f, 1.9f));
	public static final DeferredHolder<EntityType<?>, EntityType<SlagMoleEntity>> SLAG_MOLE = register("slag_mole",
			EntityType.Builder.<SlagMoleEntity>of(SlagMoleEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(1f, 0.85f));
	public static final DeferredHolder<EntityType<?>, EntityType<UrielEntity>> URIEL = register("uriel",
			EntityType.Builder.<UrielEntity>of(UrielEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).fireImmune().ridingOffset(-0.6f).notInPeaceful().sized(2.2f, 6.2f));
	public static final DeferredHolder<EntityType<?>, EntityType<YlemEntity>> YLEM = register("ylem",
			EntityType.Builder.<YlemEntity>of(YlemEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(80).setUpdateInterval(3).fireImmune()

					.notInPeaceful().sized(3.4f, 9.5f));
	public static final DeferredHolder<EntityType<?>, EntityType<MoonDrifterEntity>> MOON_DRIFTER = register("moon_drifter",
			EntityType.Builder.<MoonDrifterEntity>of(MoonDrifterEntity::new, MobCategory.WATER_CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(0.8f, 1.1f));
	public static final DeferredHolder<EntityType<?>, EntityType<GlowfinEntity>> GLOWFIN = register("glowfin",
			EntityType.Builder.<GlowfinEntity>of(GlowfinEntity::new, MobCategory.WATER_AMBIENT).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(0.5f, 0.4f));
	public static final DeferredHolder<EntityType<?>, EntityType<SludgeTurtleEntity>> SLUDGE_TURTLE = register("sludge_turtle",
			EntityType.Builder.<SludgeTurtleEntity>of(SludgeTurtleEntity::new, MobCategory.WATER_CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(1.4f, 0.8f));
	public static final DeferredHolder<EntityType<?>, EntityType<TrenchMawEntity>> TRENCH_MAW = register("trench_maw",
			EntityType.Builder.<TrenchMawEntity>of(TrenchMawEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(1.6f, 1.3f));
	public static final DeferredHolder<EntityType<?>, EntityType<IsotopeCarpEntity>> ISOTOPE_CARP = register("isotope_carp",
			EntityType.Builder.<IsotopeCarpEntity>of(IsotopeCarpEntity::new, MobCategory.WATER_CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(0.8f, 0.6f));
	public static final DeferredHolder<EntityType<?>, EntityType<CoolantLeechEntity>> COOLANT_LEECH = register("coolant_leech",
			EntityType.Builder.<CoolantLeechEntity>of(CoolantLeechEntity::new, MobCategory.WATER_CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.notInPeaceful().sized(0.5f, 0.35f));
	public static final DeferredHolder<EntityType<?>, EntityType<BrineCrawlerEntity>> BRINE_CRAWLER = register("brine_crawler",
			EntityType.Builder.<BrineCrawlerEntity>of(BrineCrawlerEntity::new, MobCategory.WATER_CREATURE).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3)

					.sized(1.1f, 0.7f));

	// Start of user code block custom entities
	// End of user code block custom entities
	private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String registryname, EntityType.Builder<T> entityTypeBuilder) {
		return REGISTRY.register(registryname, () -> (EntityType<T>) entityTypeBuilder.build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(UraniumMod.MODID, registryname))));
	}

	@SubscribeEvent
	public static void init(RegisterSpawnPlacementsEvent event) {
		BakelEntity.init(event);
		SporeMotherEntity.init(event);
		CrucibleEntity.init(event);
		GlassWidowEntity.init(event);
		DosimetristEntity.init(event);
		TurbineWardenEntity.init(event);
		PoissonchatteEntity.init(event);
		CrystalstagEntity.init(event);
		ThoriumbossEntity.init(event);
		VaelkorEntity.init(event);
		DemonCoreEntity.init(event);
		OrlogarEntity.init(event);
		ElephantFootEntity.init(event);
		UnstableNucleusEntity.init(event);
		CableCentipedeEntity.init(event);
		WasteRoachEntity.init(event);
		YellowcakeSlimeEntity.init(event);
		LeadGolemEntity.init(event);
		RedPineEntity.init(event);
		TwinVultureEntity.init(event);
		CesiumToadEntity.init(event);
		TowerStriderEntity.init(event);
		SurveyDroneEntity.init(event);
		RoofRoverEntity.init(event);
		ControlSpiderEntity.init(event);
		CherenkovJellyEntity.init(event);
		SporePufferEntity.init(event);
		BoneSeekerEntity.init(event);
		RadshroomEntity.init(event);
		SumpRatEntity.init(event);
		IsotopeHoundEntity.init(event);
		GlassSnailEntity.init(event);
		TritiumFireflyEntity.init(event);
		ShardRollerEntity.init(event);
		IodineGoatEntity.init(event);
		PlasmaMosquitoEntity.init(event);
		AshmaneEntity.init(event);
		TripodHenEntity.init(event);
		WormwoodBoarEntity.init(event);
		SunflowerSentinelEntity.init(event);
		ScalpelMantisEntity.init(event);
		CoolantEelEntity.init(event);
		LostLiquidatorEntity.init(event);
		VesperEntity.init(event);
		AshBearEntity.init(event);
		DrumCrabEntity.init(event);
		HauntedGloveboxEntity.init(event);
		TrenchWormEntity.init(event);
		LampMothEntity.init(event);
		RodScorpionEntity.init(event);
		SarcophagusTortoiseEntity.init(event);
		RadonWraithEntity.init(event);
		SlagMoleEntity.init(event);
		UrielEntity.init(event);
		YlemEntity.init(event);
		MoonDrifterEntity.init(event);
		GlowfinEntity.init(event);
		SludgeTurtleEntity.init(event);
		TrenchMawEntity.init(event);
		IsotopeCarpEntity.init(event);
		CoolantLeechEntity.init(event);
		BrineCrawlerEntity.init(event);
	}

	@SubscribeEvent
	public static void registerAttributes(EntityAttributeCreationEvent event) {
		event.put(BAKEL.get(), BakelEntity.createAttributes().build());
		event.put(SPORE_MOTHER.get(), SporeMotherEntity.createAttributes().build());
		event.put(CRUCIBLE.get(), CrucibleEntity.createAttributes().build());
		event.put(GLASS_WIDOW.get(), GlassWidowEntity.createAttributes().build());
		event.put(DOSIMETRIST.get(), DosimetristEntity.createAttributes().build());
		event.put(TURBINE_WARDEN.get(), TurbineWardenEntity.createAttributes().build());
		event.put(POISSONCHATTE.get(), PoissonchatteEntity.createAttributes().build());
		event.put(CRYSTALSTAG.get(), CrystalstagEntity.createAttributes().build());
		event.put(THORIUMBOSS.get(), ThoriumbossEntity.createAttributes().build());
		event.put(VAELKOR.get(), VaelkorEntity.createAttributes().build());
		event.put(DEMON_CORE.get(), DemonCoreEntity.createAttributes().build());
		event.put(ORLOGAR.get(), OrlogarEntity.createAttributes().build());
		event.put(ELEPHANT_FOOT.get(), ElephantFootEntity.createAttributes().build());
		event.put(UNSTABLE_NUCLEUS.get(), UnstableNucleusEntity.createAttributes().build());
		event.put(CABLE_CENTIPEDE.get(), CableCentipedeEntity.createAttributes().build());
		event.put(WASTE_ROACH.get(), WasteRoachEntity.createAttributes().build());
		event.put(YELLOWCAKE_SLIME.get(), YellowcakeSlimeEntity.createAttributes().build());
		event.put(LEAD_GOLEM.get(), LeadGolemEntity.createAttributes().build());
		event.put(RED_PINE.get(), RedPineEntity.createAttributes().build());
		event.put(TWIN_VULTURE.get(), TwinVultureEntity.createAttributes().build());
		event.put(CESIUM_TOAD.get(), CesiumToadEntity.createAttributes().build());
		event.put(TOWER_STRIDER.get(), TowerStriderEntity.createAttributes().build());
		event.put(SURVEY_DRONE.get(), SurveyDroneEntity.createAttributes().build());
		event.put(ROOF_ROVER.get(), RoofRoverEntity.createAttributes().build());
		event.put(CONTROL_SPIDER.get(), ControlSpiderEntity.createAttributes().build());
		event.put(CHERENKOV_JELLY.get(), CherenkovJellyEntity.createAttributes().build());
		event.put(SPORE_PUFFER.get(), SporePufferEntity.createAttributes().build());
		event.put(BONE_SEEKER.get(), BoneSeekerEntity.createAttributes().build());
		event.put(RADSHROOM.get(), RadshroomEntity.createAttributes().build());
		event.put(SUMP_RAT.get(), SumpRatEntity.createAttributes().build());
		event.put(ISOTOPE_HOUND.get(), IsotopeHoundEntity.createAttributes().build());
		event.put(GLASS_SNAIL.get(), GlassSnailEntity.createAttributes().build());
		event.put(TRITIUM_FIREFLY.get(), TritiumFireflyEntity.createAttributes().build());
		event.put(SHARD_ROLLER.get(), ShardRollerEntity.createAttributes().build());
		event.put(IODINE_GOAT.get(), IodineGoatEntity.createAttributes().build());
		event.put(PLASMA_MOSQUITO.get(), PlasmaMosquitoEntity.createAttributes().build());
		event.put(ASHMANE.get(), AshmaneEntity.createAttributes().build());
		event.put(TRIPOD_HEN.get(), TripodHenEntity.createAttributes().build());
		event.put(WORMWOOD_BOAR.get(), WormwoodBoarEntity.createAttributes().build());
		event.put(SUNFLOWER_SENTINEL.get(), SunflowerSentinelEntity.createAttributes().build());
		event.put(SCALPEL_MANTIS.get(), ScalpelMantisEntity.createAttributes().build());
		event.put(COOLANT_EEL.get(), CoolantEelEntity.createAttributes().build());
		event.put(LOST_LIQUIDATOR.get(), LostLiquidatorEntity.createAttributes().build());
		event.put(VESPER.get(), VesperEntity.createAttributes().build());
		event.put(ASH_BEAR.get(), AshBearEntity.createAttributes().build());
		event.put(DRUM_CRAB.get(), DrumCrabEntity.createAttributes().build());
		event.put(HAUNTED_GLOVEBOX.get(), HauntedGloveboxEntity.createAttributes().build());
		event.put(TRENCH_WORM.get(), TrenchWormEntity.createAttributes().build());
		event.put(LAMP_MOTH.get(), LampMothEntity.createAttributes().build());
		event.put(ROD_SCORPION.get(), RodScorpionEntity.createAttributes().build());
		event.put(SARCOPHAGUS_TORTOISE.get(), SarcophagusTortoiseEntity.createAttributes().build());
		event.put(RADON_WRAITH.get(), RadonWraithEntity.createAttributes().build());
		event.put(SLAG_MOLE.get(), SlagMoleEntity.createAttributes().build());
		event.put(URIEL.get(), UrielEntity.createAttributes().build());
		event.put(YLEM.get(), YlemEntity.createAttributes().build());
		event.put(MOON_DRIFTER.get(), MoonDrifterEntity.createAttributes().build());
		event.put(GLOWFIN.get(), GlowfinEntity.createAttributes().build());
		event.put(SLUDGE_TURTLE.get(), SludgeTurtleEntity.createAttributes().build());
		event.put(TRENCH_MAW.get(), TrenchMawEntity.createAttributes().build());
		event.put(ISOTOPE_CARP.get(), IsotopeCarpEntity.createAttributes().build());
		event.put(COOLANT_LEECH.get(), CoolantLeechEntity.createAttributes().build());
		event.put(BRINE_CRAWLER.get(), BrineCrawlerEntity.createAttributes().build());
	}
}