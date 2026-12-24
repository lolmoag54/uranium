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
	public static final DeferredHolder<EntityType<?>, EntityType<DemonCoreEntity>> DEMON_CORE = register("demon_core",
			EntityType.Builder.<DemonCoreEntity>of(DemonCoreEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).fireImmune()

					.notInPeaceful().sized(3.4f, 7.6f));
	public static final DeferredHolder<EntityType<?>, EntityType<VaelkorEntity>> VAELKOR = register("vaelkor",
			EntityType.Builder.<VaelkorEntity>of(VaelkorEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(96).setUpdateInterval(3).fireImmune()

					.notInPeaceful().sized(1.7f, 4f));
	public static final DeferredHolder<EntityType<?>, EntityType<PoissonchatteEntity>> POISSONCHATTE = register("poissonchatte",
			EntityType.Builder.<PoissonchatteEntity>of(PoissonchatteEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).fireImmune()

					.notInPeaceful().sized(0.6f, 1.8f));
	public static final DeferredHolder<EntityType<?>, EntityType<CrystalstagEntity>> CRYSTALSTAG = register("crystalstag",
			EntityType.Builder.<CrystalstagEntity>of(CrystalstagEntity::new, MobCategory.AMBIENT).setShouldReceiveVelocityUpdates(true).setTrackingRange(64).setUpdateInterval(3).fireImmune()

					.sized(2f, 4f));
	public static final DeferredHolder<EntityType<?>, EntityType<ThoriumbossEntity>> THORIUMBOSS = register("thoriumboss",
			EntityType.Builder.<ThoriumbossEntity>of(ThoriumbossEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(96).setUpdateInterval(3).fireImmune()

					.notInPeaceful().sized(2.6f, 4.6f));
	public static final DeferredHolder<EntityType<?>, EntityType<UrielEntity>> URIEL = register("uriel",
			EntityType.Builder.<UrielEntity>of(UrielEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(128).setUpdateInterval(3).fireImmune().ridingOffset(-0.6f).notInPeaceful().sized(2.2f, 6.2f));
	public static final DeferredHolder<EntityType<?>, EntityType<OrlogarEntity>> ORLOGAR = register("orlogar",
			EntityType.Builder.<OrlogarEntity>of(OrlogarEntity::new, MobCategory.MONSTER).setShouldReceiveVelocityUpdates(true).setTrackingRange(96).setUpdateInterval(3).fireImmune()

					.notInPeaceful().sized(1.8f, 4.4f));

	// Start of user code block custom entities
	// End of user code block custom entities
	private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String registryname, EntityType.Builder<T> entityTypeBuilder) {
		return REGISTRY.register(registryname, () -> (EntityType<T>) entityTypeBuilder.build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(UraniumMod.MODID, registryname))));
	}

	@SubscribeEvent
	public static void init(RegisterSpawnPlacementsEvent event) {
		DemonCoreEntity.init(event);
		VaelkorEntity.init(event);
		PoissonchatteEntity.init(event);
		CrystalstagEntity.init(event);
		ThoriumbossEntity.init(event);
		UrielEntity.init(event);
		OrlogarEntity.init(event);
	}

	@SubscribeEvent
	public static void registerAttributes(EntityAttributeCreationEvent event) {
		event.put(DEMON_CORE.get(), DemonCoreEntity.createAttributes().build());
		event.put(VAELKOR.get(), VaelkorEntity.createAttributes().build());
		event.put(POISSONCHATTE.get(), PoissonchatteEntity.createAttributes().build());
		event.put(CRYSTALSTAG.get(), CrystalstagEntity.createAttributes().build());
		event.put(THORIUMBOSS.get(), ThoriumbossEntity.createAttributes().build());
		event.put(URIEL.get(), UrielEntity.createAttributes().build());
		event.put(ORLOGAR.get(), OrlogarEntity.createAttributes().build());
	}
}