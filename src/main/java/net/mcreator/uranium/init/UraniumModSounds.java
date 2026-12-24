/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.uranium.init;

import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;

import net.mcreator.uranium.UraniumMod;

public class UraniumModSounds {
	public static final DeferredRegister<SoundEvent> REGISTRY = DeferredRegister.create(Registries.SOUND_EVENT, UraniumMod.MODID);
	public static final DeferredHolder<SoundEvent, SoundEvent> VAELKOR_PHASE1 = REGISTRY.register("vaelkor_phase1", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("uranium", "vaelkor_phase1")));
	public static final DeferredHolder<SoundEvent, SoundEvent> VAELKOR_PHASE2 = REGISTRY.register("vaelkor_phase2", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("uranium", "vaelkor_phase2")));
	public static final DeferredHolder<SoundEvent, SoundEvent> THORIUM_PHASE2 = REGISTRY.register("thorium_phase2", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("uranium", "thorium_phase2")));
	public static final DeferredHolder<SoundEvent, SoundEvent> THORIUM_PHASE1 = REGISTRY.register("thorium_phase1", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("uranium", "thorium_phase1")));
	public static final DeferredHolder<SoundEvent, SoundEvent> GROUND_ZERO = REGISTRY.register("ground_zero", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("uranium", "ground_zero")));
	public static final DeferredHolder<SoundEvent, SoundEvent> RUFUS_REQUIEM = REGISTRY.register("rufus_requiem", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("uranium", "rufus_requiem")));
	public static final DeferredHolder<SoundEvent, SoundEvent> RUFUS_PHASE1 = REGISTRY.register("rufus_phase1", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("uranium", "rufus_phase1")));
	public static final DeferredHolder<SoundEvent, SoundEvent> RUFUS_PHASE2 = REGISTRY.register("rufus_phase2", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("uranium", "rufus_phase2")));
	public static final DeferredHolder<SoundEvent, SoundEvent> RUFUS_PHASE3 = REGISTRY.register("rufus_phase3", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("uranium", "rufus_phase3")));
	public static final DeferredHolder<SoundEvent, SoundEvent> ORLOGAR_PHASE2 = REGISTRY.register("orlogar_phase2", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("uranium", "orlogar_phase2")));
	public static final DeferredHolder<SoundEvent, SoundEvent> ORLOGAR_PHASE1 = REGISTRY.register("orlogar_phase1", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("uranium", "orlogar_phase1")));
	public static final DeferredHolder<SoundEvent, SoundEvent> VESPER_PHASE1 = REGISTRY.register("vesper_phase1", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("uranium", "vesper_phase1")));
	public static final DeferredHolder<SoundEvent, SoundEvent> VESPER_PHASE2 = REGISTRY.register("vesper_phase2", () -> SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("uranium", "vesper_phase2")));
}