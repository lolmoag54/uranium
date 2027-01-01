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

import net.mcreator.uranium.client.MeshFile;
import net.mcreator.uranium.item.Gun;
import net.mcreator.uranium.item.GunContent.Round;
import net.mcreator.uranium.item.GunContent.Skin;

import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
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
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.DamageTypeTags;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.CalculateDetachedCameraDistanceEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Vehicules (2026-12-27, demandes de Paul) : cinquante-quatre, sur terre, sur l'eau et en l'air. Code personnalise verrouille ; modeles, objets et recettes :
 * tools/atelier/engins.js. Silhouettes inspirees de vrais vehicules, noms et marquages du mod.
 *
 * Une seule entite, reglee par Spec. Comme un bateau du jeu, c'est le client du conducteur qui calcule le mouvement et le serveur qui le verifie.
 * Le serveur garde tout ce qui compte : carburant, solidite, tirs, chocs, ecrasements, soute, places. Un seul petit paquet a nous (Act) : changer de place, de munition, tirer au clic.
 * Commandes : ZQSD ; saut ou clic gauche = tirer ; accroupi = descendre ; N = changer de place ; B = changer de munition ; J = klaxon ; O = phares. Avion : on monte et on descend au regard.
 * Helicoptere : saut = monter, sprint = descendre, clic gauche = tirer.
 * Clic droit : monter. Avec un kit de peinture : repeindre. Avec du carburant : le plein. Plaque d'acier, roue ou moteur : reparer. Accroupi : la soute, ou l'etat. Accroupi avec le marteau en acier : ranger.
 * Detruit, il explose (sans casser de bloc) et laisse une epave, qu'on demonte au marteau en acier.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
public final class UraniumVehicles {
    enum Kind { LAND, TRACKED, SEA, AIR, HOVER, HELI }

    /** Moteurs : ce qu'ils brulent, en ticks a fond par objet. */
    enum Motor {
        PETROL("Petrol", Map.of("jerrycan", 8000, "naphtha", 4000)), DIESEL("Diesel", Map.of("jerrycan", 8000, "naphtha", 2000)), FISSION("Reactor", Map.of("fuelrod", 48000));

        final String title;
        final Map<String, Integer> fuels;
        Motor(String title, Map<String, Integer> fuels) { this.title = title; this.fuels = fuels; }
    }

    /** Armes de bord. ammo : objet de base ; ses variantes (perforante, incendiaire...) sont celles de GunContent.Round. every : ticks entre deux tirs ; heat : chaleur par tir, 1 = blocage. */
    enum Arm {
        NONE("", "ammo_762", 20, 0, 0, 0), GUN("Machine gun", "ammo_762", 4, 0.02, 90, 0.06f), HMG("Heavy MG", "ammo_127", 5, 0.016, 130, 0.075f), AUTO("Autocannon", "autocannon_round", 7, 0.012, 140, 0.1f),
        FLAK("Flak cannons", "autocannon_round", 4, 0.03, 160, 0.055f), CANNON("Cannon", "tank_shell", 50, 0.004, 120, 0), HOWITZER("Siege gun", "tank_shell", 90, 0.002, 170, 0), ROCKET("Rockets", "rocket", 16, 0.018, 160, 0),
        MISSILE("Guided missiles", "missile", 80, 0.002, 220, 0);

        final String title, ammo;
        final int every;
        final double spread, range;
        final float heat;
        Arm(String title, String ammo, int every, double spread, double range, float heat) { this.title = title; this.ammo = ammo; this.every = every; this.spread = spread; this.range = range; this.heat = heat; }
        boolean big() { return this == CANNON || this == HOWITZER; }
    }

    /** Une arme montee et les degats d'un coup. */
    record Mounted(Arm arm, float shot) {}

    /** Ce que le tireur a choisi : une arme et un type de munition. */
    record Load(Arm arm, float shot, Round round) { Item item() { return round.item(arm.ammo); } }

    /**
     * Le reste des reglages. tank : reservoir ; thirst : appetit du moteur ; gunner : place du tireur ; arc : debattement de la tourelle en degres (180 = tour complet) ;
     * front : part du blindage de face (1 sur les flancs, 0,45 derriere). La bouche du canon et le pot d'echappement sont dans la fiche du modele (Client.Rig).
     */
    record Extra(Motor motor, int tank, double thirst, int gunner, float arc, float front, Mounted... arms) {}

    private static Extra x(Motor m, int tank, double thirst) { return new Extra(m, tank, thirst, 0, 180, 1.35f); }
    private static Extra x(Motor m, int tank, double thirst, int gunner, Mounted... arms) { return new Extra(m, tank, thirst, gunner, 180, 1.35f, arms); }
    private static Mounted arm(Arm a, double shot) { return new Mounted(a, (float) shot); }
    private static double[] at(double... v) { return v; }
    private static double[][] seats(double[]... v) { return v; }

    /** Vitesse et acceleration en blocs par tick (0,5 = 36 km/h), braquage en degres par tick, places : droite, hauteur, avant. */
    enum Spec {
        //                                       largeur hauteur  PV  blindage  vitesse accel  braquage soute
        DUST_RUNNER("Dust Runner", Kind.LAND, 2.2f, 1.7f, 60, 0, 0.80, 0.020, 4.2, 0, x(Motor.PETROL, 24000, 1), seats(at(-0.38, 0.72, 0.1), at(0.38, 0.72, 0.1), at(-0.38, 0.72, -0.85), at(0.38, 0.72, -0.85))),
        ASH_HAULER("Ash Hauler", Kind.LAND, 2.7f, 2.6f, 110, 1, 0.55, 0.012, 2.8, 54, x(Motor.PETROL, 24000, 1), seats(at(-0.5, 1.15, 1.5), at(0.5, 1.15, 1.5), at(-0.6, 1.1, -0.3), at(0.6, 1.1, -0.3))),
        LEAD_BADGER("Lead Badger", Kind.LAND, 2.6f, 2.3f, 150, 4, 0.60, 0.014, 3.4, 0, x(Motor.PETROL, 24000, 1, 0, arm(Arm.GUN, 6)), seats(at(0, 1.55, 0), at(-0.6, 1.2, -1.2), at(0.6, 1.2, -1.2))),
        ISOTOPE_TANK("Isotope Light Tank", Kind.TRACKED, 3.0f, 2.4f, 240, 7, 0.42, 0.012, 3.4, 0, x(Motor.PETROL, 24000, 1, 0, arm(Arm.CANNON, 26)), seats(at(0, 1.8, 0.1), at(0, 1.3, -1.5))),
        BREAKER_TANK("Breaker Medium Tank", Kind.TRACKED, 3.6f, 2.8f, 420, 11, 0.32, 0.008, 2.4, 0, x(Motor.PETROL, 24000, 1, 0, arm(Arm.CANNON, 42)), seats(at(0, 2.15, 0.1), at(-0.8, 1.6, -1.8), at(0.8, 1.6, -1.8))),
        COOLANT_CUTTER("Coolant Cutter", Kind.SEA, 2.6f, 1.8f, 100, 1, 0.75, 0.014, 3.2, 0, x(Motor.PETROL, 24000, 1, 0, arm(Arm.GUN, 6)), seats(at(0, 1.0, 0.3), at(-0.5, 0.75, -1.1), at(0.5, 0.75, -1.1), at(0, 0.75, -1.9))),
        RUST_BARGE("Rust Barge", Kind.SEA, 3.4f, 1.8f, 180, 3, 0.34, 0.006, 1.8, 54, x(Motor.PETROL, 24000, 1), seats(at(0, 1.5, -2.4), at(-0.9, 0.7, 0), at(0.9, 0.7, 0), at(-0.9, 0.7, 1.4), at(0.9, 0.7, 1.4))),
        ASH_KESTREL("Ash Kestrel", Kind.AIR, 2.4f, 2.0f, 55, 0, 1.15, 0.016, 2.6, 0, x(Motor.PETROL, 24000, 1), seats(at(0, 0.95, -0.1), at(0, 0.95, -1.1))),
        FALLOUT_MULE("Fallout Mule", Kind.AIR, 3.6f, 3.0f, 140, 2, 0.95, 0.010, 1.7, 27, x(Motor.PETROL, 24000, 1), seats(at(-0.45, 1.5, 2.0), at(0.45, 1.5, 2.0), at(-0.5, 1.4, 0.2), at(0.5, 1.4, 0.2), at(-0.5, 1.4, -0.9), at(0.5, 1.4, -0.9))),
        // deuxieme serie
        ASH_JACKAL("Ash Jackal", Kind.LAND, 2.1f, 1.9f, 70, 0, 0.72, 0.018, 3.9, 27, x(Motor.PETROL, 24000, 0.5), seats(at(-0.32, 0.72, 0), at(0.32, 0.72, 0), at(-0.32, 0.72, -1), at(0.32, 0.72, -1))),
        SCRAP_TECHNICAL("Scrap Technical", Kind.LAND, 2.3f, 2.1f, 90, 1, 0.68, 0.016, 3.6, 27, x(Motor.PETROL, 24000, 0.9, 1, arm(Arm.GUN, 5.5)), seats(at(-0.32, 0.85, 0.25), at(0, 1.7, -1.75), at(0.32, 0.85, 0.25))),
        SLUDGE_TANKER("Sludge Tanker", Kind.LAND, 2.7f, 2.7f, 130, 1, 0.50, 0.010, 2.6, 0, x(Motor.DIESEL, 96000, 1.2), seats(at(-0.45, 1.35, 2.1), at(0.45, 1.35, 2.1))),
        GAMMA_SCOUT("Gamma Scout", Kind.LAND, 2.6f, 2.4f, 170, 5, 0.69, 0.016, 3.4, 0, x(Motor.DIESEL, 30000, 1, 0, arm(Arm.AUTO, 7)), seats(at(0, 1.6, -0.1), at(-0.5, 1.2, -1), at(0.5, 1.2, -1))),
        ROENTGEN_CARRIER("Roentgen Carrier", Kind.LAND, 3.0f, 2.6f, 280, 7, 0.56, 0.011, 2.6, 27, x(Motor.DIESEL, 40000, 1.1, 0, arm(Arm.HMG, 8)), seats(at(0, 2.05, 0.5), at(-0.5, 1.3, -0.2), at(0.5, 1.3, -0.2), at(-0.5, 1.3, -1), at(0.5, 1.3, -1), at(-0.5, 1.3, -1.8), at(0.5, 1.3, -1.8), at(0, 1.3, -2.5))),
        TRINITITE_IFV("Trinitite IFV", Kind.TRACKED, 3.1f, 2.6f, 320, 9, 0.46, 0.011, 3.0, 0, x(Motor.DIESEL, 36000, 1.2, 0, arm(Arm.AUTO, 9), arm(Arm.ROCKET, 26)), seats(at(0, 1.8, -0.2), at(-0.55, 1.2, -1.2), at(0.55, 1.2, -1.2), at(-0.55, 1.2, -2), at(0.55, 1.2, -2), at(0, 1.2, -1.6))),
        HAIL_SPITTER("Hail Spitter", Kind.TRACKED, 3.1f, 2.6f, 260, 6, 0.44, 0.011, 3.0, 0, x(Motor.DIESEL, 36000, 1.2, 0, arm(Arm.FLAK, 6)), seats(at(0, 1.8, 0), at(0, 1.2, -1.5))),
        MORTAR_MOLE("Mortar Mole", Kind.TRACKED, 3.6f, 2.8f, 380, 12, 0.30, 0.007, 2.0, 0, new Extra(Motor.DIESEL, 36000, 1.3, 0, 14, 1.7f, arm(Arm.HOWITZER, 62)), seats(at(-0.6, 1.95, -0.6), at(0.6, 1.95, -0.6), at(0, 1.6, -1.6))),
        CHERENKOV_HEAVY("Cherenkov Heavy Tank", Kind.TRACKED, 4.0f, 3.2f, 640, 14, 0.30, 0.006, 1.9, 0, x(Motor.FISSION, 96000, 1, 0, arm(Arm.CANNON, 56), arm(Arm.HMG, 9)), seats(at(-0.5, 2.5, 0.1), at(0.5, 2.5, 0.1), at(-0.8, 1.7, -1.8), at(0.8, 1.7, -1.8))),
        RAD_SKIFF("Rad Skiff", Kind.SEA, 2.0f, 1.4f, 60, 0, 1.0, 0.018, 3.6, 0, x(Motor.PETROL, 24000, 1.2), seats(at(-0.32, 0.85, -0.2), at(0.32, 0.85, -0.2))),
        IODINE_GUNBOAT("Iodine Gunboat", Kind.SEA, 3.4f, 2.4f, 300, 5, 0.50, 0.009, 2.2, 27, x(Motor.DIESEL, 48000, 1.3, 1, arm(Arm.CANNON, 36), arm(Arm.HMG, 8)), seats(at(0, 1.85, 0.1), at(0, 1.35, 2.1), at(-0.9, 1.3, -2.2), at(0.9, 1.3, -2.2), at(0, 1.3, -3))),
        FALLOUT_HOVER("Fallout Hovercraft", Kind.HOVER, 3.2f, 2.2f, 140, 2, 0.78, 0.013, 3.0, 27, x(Motor.PETROL, 30000, 1.4, 1, arm(Arm.HMG, 8)), seats(at(-0.4, 1.0, 0.9), at(0, 1.6, 0.4), at(0.4, 1.0, 0.9), at(0, 1.0, 0.2))),
        MARSH_LANDER("Marsh Lander", Kind.SEA, 3.6f, 2.0f, 260, 4, 0.40, 0.007, 1.9, 54, x(Motor.DIESEL, 48000, 1.2), seats(at(0, 1.75, -2.4), at(-1.2, 1.15, 2.1), at(1.2, 1.15, 2.1), at(-1.2, 1.15, 1.1), at(1.2, 1.15, 1.1), at(-1.2, 1.15, 0.1), at(1.2, 1.15, 0.1), at(-1.2, 1.15, -0.9), at(1.2, 1.15, -0.9))),
        GLOW_HORNET("Glow Hornet", Kind.HELI, 2.3f, 2.4f, 75, 0, 1.10, 0.014, 3.4, 0, x(Motor.PETROL, 24000, 1), seats(at(-0.25, 0.75, 0.75), at(0.25, 0.75, 0.75), at(0, 0.75, -0.1))),
        CINDER_WASP("Cinder Wasp", Kind.HELI, 2.6f, 2.9f, 180, 4, 1.20, 0.013, 3.0, 0, x(Motor.DIESEL, 36000, 1.4, 0, arm(Arm.AUTO, 8), arm(Arm.ROCKET, 24)), seats(at(0, 1.55, 0.8), at(0, 1.3, 1.8))),
        THORN_DRIFTER("Thorn Drifter", Kind.HELI, 3.8f, 3.0f, 260, 3, 1.35, 0.011, 2.0, 54, x(Motor.FISSION, 96000, 1), seats(at(-0.45, 1.5, 3), at(0.45, 1.5, 3), at(-0.6, 1.35, 1.6), at(0.6, 1.35, 1.6), at(-0.6, 1.35, 0.6), at(0.6, 1.35, 0.6), at(-0.6, 1.35, -0.4), at(0.6, 1.35, -0.4))),
        // troisieme serie, inspiree de vrais vehicules militaires
        TAIGA_TRUCK("Taiga Truck", Kind.LAND, 2.7f, 2.7f, 130, 1f, 0.55, 0.012, 2.8, 54, x(Motor.DIESEL, 36000, 1.1), seats(at(-0.45, 1.1, 1.35), at(0.45, 1.1, 1.35), at(-0.7, 1, -0.6), at(0.7, 1, -0.6), at(-0.7, 1, -1.6), at(0.7, 1, -1.6))),
        DUNE_TECHNICAL("Dune Technical", Kind.LAND, 2.3f, 2.1f, 85, 1f, 0.76, 0.018, 3.7, 27, x(Motor.PETROL, 24000, 1, 1, arm(Arm.HMG, 6.5)), seats(at(-0.34, 0.85, 0.25), at(0, 1.7, -1.75), at(0.34, 0.85, 0.25))),
        TRAIL_BOSS("Trail Boss", Kind.LAND, 2.4f, 2.1f, 115, 2f, 0.74, 0.018, 3.6, 27, x(Motor.PETROL, 30000, 1, 1, arm(Arm.HMG, 7)), seats(at(-0.44, 0.78, 0.1), at(0, 1.5, -0.05), at(0.44, 0.78, 0.1), at(-0.44, 0.78, -1), at(0.44, 0.78, -1))),
        FIELD_WRECKER("Field Wrecker", Kind.LAND, 2.7f, 2.7f, 180, 2f, 0.5, 0.01, 2.6, 0, x(Motor.DIESEL, 80000, 1.2), seats(at(-0.5, 1.2, 2.55), at(0.5, 1.2, 2.55))),
        ATLAS_HAULER("Atlas Hauler", Kind.LAND, 2.8f, 2.8f, 190, 3f, 0.5, 0.01, 2.5, 54, x(Motor.DIESEL, 64000, 1.3), seats(at(-0.5, 1.25, 2.95), at(0.5, 1.25, 2.95))),
        OUTBACK_CARRIER("Outback Carrier", Kind.LAND, 2.6f, 2.7f, 200, 5f, 0.61, 0.013, 3, 0, x(Motor.DIESEL, 40000, 1.1, 1, arm(Arm.GUN, 6.5)), seats(at(-0.5, 1.23, 0.95), at(0, 2.05, 0.6), at(0.5, 1.23, 0.95), at(-0.55, 1.1, 0), at(0.55, 1.1, 0), at(-0.55, 1.1, -0.9), at(0.55, 1.1, -0.9), at(-0.55, 1.1, -1.8), at(0.55, 1.1, -1.8))),
        RIDGE_RUNNER("Ridge Runner", Kind.LAND, 2.5f, 2.6f, 190, 5f, 0.67, 0.016, 3.4, 0, x(Motor.DIESEL, 34000, 1.1, 1, arm(Arm.HMG, 8)), seats(at(-0.5, 1.1, 0.4), at(0, 2.1, -0.1), at(0.5, 1.1, 0.4), at(-0.5, 1.1, -0.6), at(0.5, 1.1, -0.6))),
        BOULDER_MRAP("Boulder", Kind.LAND, 2.7f, 2.8f, 250, 7f, 0.55, 0.012, 2.9, 0, x(Motor.DIESEL, 40000, 1.2, 0, arm(Arm.HMG, 8)), seats(at(-0.55, 1.4, 0.6), at(0.55, 1.4, 0.6), at(-0.55, 1.2, -0.6), at(0.55, 1.2, -0.6), at(-0.55, 1.2, -1.4), at(0.55, 1.2, -1.4), at(0, 1.2, -2))),
        TIN_OX("Tin Ox", Kind.TRACKED, 2.7f, 2f, 180, 4f, 0.48, 0.013, 3.4, 27, x(Motor.DIESEL, 32000, 1, 1, arm(Arm.HMG, 8)), seats(at(-0.62, 1.2, 1), at(0, 1.45, 0), at(-0.6, 0.6, -0.9), at(0.6, 0.6, -0.9), at(-0.6, 0.6, -1.7), at(0.6, 0.6, -1.7), at(0, 1.15, -1.25))),
        STEPPE_APC("Steppe Carrier", Kind.LAND, 2.9f, 2.3f, 240, 5f, 0.6, 0.012, 2.7, 0, x(Motor.DIESEL, 42000, 1.1, 0, arm(Arm.AUTO, 7), arm(Arm.GUN, 5.5)), seats(at(-0.44, 1.35, 1.62), at(0.44, 1.35, 1.62), at(-0.12, 1.8, 0.3), at(-0.5, 0.7, -0.5), at(0.5, 0.7, -0.5), at(-0.5, 0.7, -1.2), at(0.5, 0.7, -1.2))),
        SURF_APC("Surf Carrier", Kind.LAND, 2.8f, 2.4f, 230, 5f, 0.65, 0.013, 2.8, 0, x(Motor.DIESEL, 42000, 1.1, 0, arm(Arm.AUTO, 7.5), arm(Arm.GUN, 5.5)), seats(at(-0.56, 1.4, 1.12), at(0.28, 1.95, -0.38), at(-0.45, 0.75, -1), at(0.45, 0.75, -1), at(-0.45, 0.75, -1.8), at(0.45, 0.75, -1.8))),
        DROVER_APC("Drover Carrier", Kind.LAND, 2.9f, 2.4f, 270, 6f, 0.62, 0.012, 2.7, 0, x(Motor.DIESEL, 42000, 1.1, 0, arm(Arm.HMG, 8.5)), seats(at(-0.56, 1.52, 1.38), at(-0.44, 1.5, -2), at(-0.5, 0.9, -0.6), at(0.5, 0.9, -0.6), at(-0.5, 0.9, -1.4), at(0.5, 0.9, -1.4), at(-0.5, 0.9, -2.2), at(0.5, 0.9, -2.2))),
        WARDEN_IFV("Warden IFV", Kind.TRACKED, 3.1f, 2.7f, 330, 8f, 0.45, 0.011, 3, 0, x(Motor.DIESEL, 40000, 1.3, 0, arm(Arm.AUTO, 8), arm(Arm.MISSILE, 48), arm(Arm.GUN, 6)), seats(at(0.31, 2.02, -0.25), at(-0.31, 1.9, -0.25), at(-0.5, 0.6, -1.3), at(0.5, 0.6, -1.3), at(-0.5, 0.6, -2), at(0.5, 0.6, -2))),
        MARMOT_IFV("Marmot IFV", Kind.TRACKED, 3.1f, 2.1f, 300, 7f, 0.47, 0.012, 3.1, 0, x(Motor.DIESEL, 40000, 1.3, 0, arm(Arm.CANNON, 28), arm(Arm.AUTO, 8), arm(Arm.GUN, 6)), seats(at(0.31, 1.35, -0.12), at(-0.31, 1.35, -0.12), at(0, 0.75, 1.44), at(-0.81, 0.75, 1.38), at(0.81, 0.75, 1.38))),
        NEEDLE_AA("Needle Storm", Kind.TRACKED, 3.1f, 2.4f, 230, 5f, 0.43, 0.011, 3, 0, x(Motor.DIESEL, 36000, 1.2, 0, arm(Arm.FLAK, 5)), seats(at(0.56, 1.6, 0), at(-0.62, 1.55, -0.12), at(-0.75, 0.67, 1.75))),
        BOREAL_IFV("Boreal IFV", Kind.TRACKED, 3.1f, 2.6f, 350, 9f, 0.5, 0.012, 3.1, 0, x(Motor.DIESEL, 40000, 1.3, 0, arm(Arm.AUTO, 11), arm(Arm.GUN, 6)), seats(at(0.31, 1.9, -0.38), at(-0.31, 1.78, -0.38), at(-0.5, 0.5, -1.6), at(0.5, 0.5, -1.6), at(-0.5, 0.5, -2.3), at(0.5, 0.5, -2.3))),
        FJORD_RUNNER("Fjord Runner", Kind.SEA, 2.8f, 2.2f, 190, 4f, 0.85, 0.014, 2.8, 27, x(Motor.DIESEL, 40000, 1.3, 1, arm(Arm.HMG, 8)), seats(at(0, 1.12, 0.3), at(0, 1.85, -1.75), at(-0.45, 0.4, -0.3), at(0.45, 0.4, -0.3), at(-0.45, 0.4, -1.1), at(0.45, 0.4, -1.1), at(-0.45, 0.4, -1.9), at(0.45, 0.4, -1.9))),
        NIGHT_HERON("Night Heron", Kind.HELI, 2.8f, 2.9f, 170, 2f, 1.15, 0.012, 2.7, 27, x(Motor.DIESEL, 40000, 1.4, 2, arm(Arm.HMG, 7)), seats(at(-0.38, 0.8, 2.1), at(0.38, 0.8, 2.1), at(0.55, 0.85, 0.9), at(-0.5, 0.85, 0.9), at(-0.4, 0.85, 0), at(0.4, 0.85, 0), at(-0.4, 0.85, -0.9), at(0.4, 0.85, -0.9))),
        BULWARK_APC("Bulwark Carrier", Kind.LAND, 3.2f, 2.7f, 420, 10f, 0.55, 0.01, 2.4, 27, x(Motor.DIESEL, 50000, 1.4, 0, arm(Arm.HMG, 10)), seats(at(-0.56, 1.72, 1.38), at(-0.56, 1.95, -2.1), at(-0.6, 1.1, 0), at(0.6, 1.1, 0), at(-0.6, 1.1, -0.9), at(0.6, 1.1, -0.9), at(-0.6, 1.1, -1.8), at(0.6, 1.1, -1.8))),
        STORM_PETREL("Storm Petrel", Kind.SEA, 3.8f, 2.8f, 380, 6f, 0.62, 0.01, 2.2, 27, x(Motor.DIESEL, 60000, 1.5, 0, arm(Arm.AUTO, 11), arm(Arm.MISSILE, 60)), seats(at(0, 1.85, 0.55), at(-0.5, 1.1, 0), at(0.5, 1.1, 0), at(-0.5, 1.1, -0.9), at(0.5, 1.1, -0.9))),
        TUNDRA_MBT("Tundra Battle Tank", Kind.TRACKED, 3.6f, 2.3f, 460, 11f, 0.4, 0.009, 2.6, 0, x(Motor.DIESEL, 48000, 1.5, 0, arm(Arm.CANNON, 44), arm(Arm.HMG, 8)), seats(at(0.5, 1.42, -0.06), at(-0.5, 1.3, -0.12), at(0, 0.55, 1.7))),
        VANGUARD_MBT("Vanguard Battle Tank", Kind.TRACKED, 3.6f, 2.6f, 560, 12f, 0.37, 0.008, 2.3, 0, x(Motor.DIESEL, 60000, 2, 0, arm(Arm.CANNON, 48), arm(Arm.HMG, 9), arm(Arm.GUN, 6)), seats(at(0.56, 1.82, -0.38), at(-0.56, 1.7, -0.38), at(0, 0.8, 2.1))),
        SABLE_MBT("Sable Battle Tank", Kind.TRACKED, 3.6f, 2.6f, 530, 12f, 0.39, 0.009, 2.4, 0, x(Motor.DIESEL, 56000, 1.7, 0, arm(Arm.CANNON, 51), arm(Arm.GUN, 6)), seats(at(0.56, 1.78, -0.25), at(-0.56, 1.65, -0.3), at(0, 0.8, 2.2))),
        BASTION_MBT("Bastion Battle Tank", Kind.TRACKED, 3.8f, 2.6f, 610, 13.5f, 0.32, 0.007, 2.1, 0, x(Motor.DIESEL, 56000, 1.7, 0, arm(Arm.CANNON, 48), arm(Arm.GUN, 6)), seats(at(0.5, 1.85, -0.19), at(-0.5, 1.72, -0.25), at(0, 0.82, 2.1))),
        HAMMERFALL_SPG("Hammerfall Howitzer", Kind.TRACKED, 3.6f, 2.8f, 340, 6f, 0.33, 0.008, 2.2, 0, x(Motor.DIESEL, 44000, 1.4, 0, arm(Arm.HOWITZER, 66), arm(Arm.HMG, 8)), seats(at(0.62, 2.28, -0.12), at(-0.62, 2.12, -0.38), at(-0.88, 0.72, 2.1))),
        PARAGON_SPG("Paragon Howitzer", Kind.TRACKED, 3.1f, 2.8f, 320, 6f, 0.37, 0.009, 2.4, 0, x(Motor.DIESEL, 44000, 1.4, 0, arm(Arm.HOWITZER, 60), arm(Arm.HMG, 8)), seats(at(0.56, 2.18, -0.88), at(-0.5, 2.02, -1), at(-0.75, 0.8, 1.25))),
        CITADEL_MBT("Citadel Battle Tank", Kind.TRACKED, 3.8f, 2.6f, 600, 13f, 0.34, 0.008, 2.3, 0, x(Motor.DIESEL, 56000, 1.8, 0, arm(Arm.CANNON, 50), arm(Arm.HMG, 9), arm(Arm.GUN, 6)), seats(at(0.56, 1.84, -0.88), at(-0.81, 0.82, 1.1), at(-0.4, 0.36, -2.4), at(0.4, 0.36, -2.4))),
        IRON_DRAKE("Iron Drake", Kind.HELI, 2.8f, 3f, 260, 5f, 1.1, 0.011, 2.6, 0, x(Motor.DIESEL, 44000, 1.7, 0, arm(Arm.AUTO, 8), arm(Arm.ROCKET, 24), arm(Arm.MISSILE, 45)), seats(at(0, 1.25, 1.7), at(0, 0.88, 2.88), at(-0.4, 0.8, 0.3), at(0.4, 0.8, 0.3), at(-0.4, 0.8, -0.5), at(0.4, 0.8, -0.5))),
        THUNDER_ASP("Thunder Asp", Kind.HELI, 2.6f, 2.9f, 220, 5f, 1.2, 0.013, 3, 0, x(Motor.DIESEL, 40000, 1.6, 0, arm(Arm.AUTO, 9), arm(Arm.MISSILE, 52), arm(Arm.ROCKET, 22)), seats(at(0, 1.55, 0.8), at(0, 1.3, 1.8)));

        final String id = name().toLowerCase(Locale.ROOT), title;
        final Kind kind;
        final float w, h, hp, armor;
        final double speed, accel, steer;
        final int cargo;
        final Extra x;
        final double[][] seats;
        private List<Load> loads;
        Spec(String title, Kind kind, float w, float h, float hp, float armor, double speed, double accel, double steer, int cargo, Extra x, double[][] seats) {
            this.title = title; this.kind = kind; this.w = w; this.h = h; this.hp = hp; this.armor = armor; this.speed = speed; this.accel = accel; this.steer = steer; this.cargo = cargo; this.x = x; this.seats = seats;
        }
        boolean rolls() { return kind == Kind.LAND || kind == Kind.TRACKED; }
        boolean armed() { return x.arms.length > 0; }
        boolean flies() { return kind == Kind.AIR || kind == Kind.HELI; }
        /** Toutes les combinaisons arme et munition, dans l'ordre de la touche B. */
        List<Load> loads() {
            if (loads == null) { List<Load> l = new ArrayList<>(); for (Mounted m : x.arms) for (Round r : Round.all(m.arm.ammo)) l.add(new Load(m.arm, m.shot, r)); loads = List.copyOf(l); }
            return loads;
        }
    }

    static final double TAKEOFF = 0.55, SINK = 0.35;
    static final float PLATE = 25; // solidite rendue par plaque d'acier
    static final int WRECK_LIFE = 12000; // dix minutes

    /** Demande d'un occupant : changer de place, de munition, commencer ou cesser de tirer au clic, klaxon, phares. Tout est verifie par le serveur. */
    public record Act(int kind) implements CustomPacketPayload {
        static final int SEAT = 0, AMMO = 1, FIRE = 2, CEASE = 3, HORN = 4, LIGHTS = 5;
        public static final Type<Act> TYPE = new Type<>(id("vehicle_act"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Act> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Act::kind, Act::new);
        @Override public Type<Act> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) {
        e.registrar("vehicles1").playToServer(Act.TYPE, Act.CODEC, (m, c) -> c.enqueueWork(() -> { if (c.player() instanceof ServerPlayer p && p.isAlive() && p.getVehicle() instanceof Vehicle v) v.act(p, m.kind); }));
    }

    /** L'equipage d'un blinde est a l'abri des coups, du feu et des explosions pour les trois quarts. */
    @SubscribeEvent
    public static void shelter(LivingIncomingDamageEvent e) {
        DamageSource s = e.getSource();
        if (e.getEntity().getVehicle() instanceof Vehicle v && v.spec.armor >= 4 && !s.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && (s.getEntity() != null || s.is(DamageTypeTags.IS_EXPLOSION) || s.is(DamageTypeTags.IS_FIRE))) e.setAmount(e.getAmount() * 0.25f);
    }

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
        if (s.kind != Kind.HOVER && water != (s.kind == Kind.SEA)) { p.sendOverlayMessage(Component.literal(s.kind == Kind.SEA ? "Launch it on water" : "Place it on solid ground").withStyle(ChatFormatting.RED)); return; }
        Vehicle v = new Vehicle(TYPES.get(s), l, s);
        v.setPos(hit.getLocation());
        v.setYRot(p.getYRot());
        v.yRotO = v.getYRot();
        if (!l.noCollision(v, v.getBoundingBox().deflate(0.1, 0.1, 0.1).move(0, 0.15, 0))) { p.sendOverlayMessage(Component.literal("Not enough room here").withStyle(ChatFormatting.RED)); return; }
        var t = e.getItemStack().getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        v.setHp(t.getFloatOr("hp", s.hp));
        v.setFuel(t.getIntOr("fuel", 0));
        v.setGear(t.getFloatOr("gear", 1));
        v.setPaint(t.getStringOr("paint", ""));
        l.addFreshEntity(v);
        e.getItemStack().consume(1, p);
        UraniumBosses.sound(l, v.position(), "block.anvil.land", 0.5f, 0.7f);
    }

    static Spec spec(ItemStack s) { for (Spec x : Spec.values()) if (UraniumBosses.holds(s, x.id)) return x; return null; }

    // ================================================================== l'entite
    public static final class Vehicle extends VehicleEntity {
        private static final EntityDataAccessor<Float> HP = SynchedEntityData.defineId(Vehicle.class, EntityDataSerializers.FLOAT);
        private static final EntityDataAccessor<Integer> FUEL_LEFT = SynchedEntityData.defineId(Vehicle.class, EntityDataSerializers.INT);
        /** Numeros des occupants, place par place (« 12,-1,40 ») ; munition choisie ; chaleur ; tick ou l'arme est prete ; nombre de tirs (le client en fait l'eclair et le recul). */
        private static final EntityDataAccessor<String> SEATS = SynchedEntityData.defineId(Vehicle.class, EntityDataSerializers.STRING);
        private static final EntityDataAccessor<Integer> LOAD = SynchedEntityData.defineId(Vehicle.class, EntityDataSerializers.INT), READY = SynchedEntityData.defineId(Vehicle.class, EntityDataSerializers.INT), SHOTS = SynchedEntityData.defineId(Vehicle.class, EntityDataSerializers.INT);
        private static final EntityDataAccessor<Float> HEAT = SynchedEntityData.defineId(Vehicle.class, EntityDataSerializers.FLOAT);
        /** Etat du train de roulement, 1 neuf, 0 casse ; phares ; peinture (nom du kit, vide pour celle d'origine). */
        private static final EntityDataAccessor<Float> GEAR = SynchedEntityData.defineId(Vehicle.class, EntityDataSerializers.FLOAT);
        private static final EntityDataAccessor<Boolean> LIGHTS = SynchedEntityData.defineId(Vehicle.class, EntityDataSerializers.BOOLEAN);
        private static final EntityDataAccessor<String> PAINT = SynchedEntityData.defineId(Vehicle.class, EntityDataSerializers.STRING);

        final Spec spec;
        final SimpleContainer cargo;
        private final InterpolationHandler interpolation = new InterpolationHandler(this, 3);
        /** Vitesse vers l'avant, tenue par celui qui calcule le mouvement. */
        double speed;
        private float yawSeen;
        private double spool; // regime du rotor, de 0 a 1
        // serveur
        private boolean trigger, hot;
        private float heat;
        private int age, strikes;
        private final ArrayDeque<Vec3> trail = new ArrayDeque<>();
        private double burnt;
        private int reload, bump, horn;
        // client : images
        float wheel, wheelO, steer, steerO, bank, bankO, prop, propO, turret, turretO, gun, gunO, lean, leanO, roll, rollO, bob, bobO, kick, kickO, door, doorO, ramp, rampO, tilt, tiltO;
        private float bobV, propV;
        private double alongO, riseO;
        private int shotsSeen = -1, crew, doorFor;
        private boolean sounding;

        Vehicle(EntityType<? extends Vehicle> type, Level level, Spec spec) {
            super(type, level);
            this.spec = spec;
            cargo = new SimpleContainer(spec.cargo);
            blocksBuilding = true;
        }

        @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(HP, 1f); b.define(FUEL_LEFT, 0); b.define(SEATS, ""); b.define(LOAD, 0); b.define(READY, 0); b.define(SHOTS, 0); b.define(HEAT, 0f); b.define(GEAR, 1f); b.define(LIGHTS, false); b.define(PAINT, ""); }
        float hp() { return entityData.get(HP); }
        void setHp(float v) { entityData.set(HP, Mth.clamp(v, 0, spec.hp)); }
        int fuel() { return entityData.get(FUEL_LEFT); }
        void setFuel(int v) { entityData.set(FUEL_LEFT, Mth.clamp(v, 0, spec.x.tank)); }
        /** Epave : plus rien ne marche, on la demonte au marteau. */
        boolean wreck() { return hp() <= 0; }
        float heat() { return entityData.get(HEAT); }
        float gear() { return entityData.get(GEAR); }
        void setGear(float v) { entityData.set(GEAR, Mth.clamp(v, 0, 1)); }
        boolean lights() { return entityData.get(LIGHTS) && !wreck(); }
        String paint() { return entityData.get(PAINT); }
        void setPaint(String v) { entityData.set(PAINT, v); }
        int ready() { return entityData.get(READY); }
        Load load() { List<Load> l = spec.loads(); return l.isEmpty() ? null : l.get(Mth.clamp(entityData.get(LOAD), 0, l.size() - 1)); }

        @Override protected void addAdditionalSaveData(ValueOutput o) { o.putFloat("Hp", hp()); o.putInt("Load", entityData.get(LOAD)); o.putInt("Age", age); o.putInt("Fuel", fuel()); o.putFloat("Gear", gear()); o.putBoolean("Lights", entityData.get(LIGHTS)); o.putString("Paint", paint()); if (spec.cargo > 0) ContainerHelper.saveAllItems(o, cargo.getItems()); }
        @Override protected void readAdditionalSaveData(ValueInput i) { setHp(i.getFloatOr("Hp", spec.hp)); setFuel(i.getIntOr("Fuel", 0)); entityData.set(LOAD, i.getIntOr("Load", 0)); age = i.getIntOr("Age", 0); setGear(i.getFloatOr("Gear", 1)); entityData.set(LIGHTS, i.getBooleanOr("Lights", false)); setPaint(i.getStringOr("Paint", "")); if (spec.cargo > 0) ContainerHelper.loadAllItems(i, cargo.getItems()); }

        @Override protected Item getDropItem() { return UraniumReactor.item(spec.id); }
        @Override public ItemStack getPickResult() { return new ItemStack(getDropItem()); }
        @Override public InterpolationHandler getInterpolation() { return interpolation; }
        @Override public boolean isPickable() { return !isRemoved(); }
        @Override public boolean canBeCollidedWith(Entity other) { return true; }
        @Override public boolean canCollideWith(Entity e) { return e.canBeCollidedWith(this) && !isPassengerOfSameVehicle(e); }
        @Override public float maxUpStep() { return spec.kind == Kind.TRACKED ? 1.25f : spec.kind == Kind.LAND ? 1.05f : spec == Spec.MARSH_LANDER ? 1.05f : 0.6f; }
        @Override public boolean isFlyingVehicle() { return spec.flies(); } // sinon le serveur renvoie le pilote pour vol interdit
        @Override public boolean shouldRenderAtSqrDistance(double d) { return d < 160 * 160; }

        // ------------------------------------------------------------------ passagers
        @Override public LivingEntity getControllingPassenger() { return !wreck() && at(0) instanceof Player p ? p : null; }
        @Override protected boolean canAddPassenger(Entity e) { return !wreck() && getPassengers().size() < spec.seats.length; }

        private String read;
        private int[] places = {};
        private int[] places() {
            String s = entityData.get(SEATS);
            if (!s.equals(read)) { read = s; places = s.isEmpty() ? new int[0] : java.util.Arrays.stream(s.split(",")).mapToInt(Integer::parseInt).toArray(); }
            return places;
        }
        /** Place d'un occupant. Le client recoit parfois la liste un tick apres le passager : l'ordre d'arrivee sert alors de reponse. */
        int seat(Entity e) { int[] a = places(); for (int i = 0; i < a.length; i++) if (a[i] == e.getId()) return i; return Mth.clamp(getPassengers().indexOf(e), 0, spec.seats.length - 1); }
        Entity at(int seat) { for (Entity e : getPassengers()) if (seat(e) == seat) return e; return null; }
        public Entity gunner() { return spec.armed() ? at(spec.x.gunner) : null; }
        private void put(int seat, int id) {
            int[] a = java.util.Arrays.copyOf(places(), spec.seats.length);
            if (places().length == 0) java.util.Arrays.fill(a, -1);
            for (int i = 0; i < a.length; i++) if (a[i] == id) a[i] = -1;
            if (seat >= 0) a[seat] = id;
            entityData.set(SEATS, java.util.Arrays.stream(a).mapToObj(Integer::toString).collect(java.util.stream.Collectors.joining(",")));
        }
        private boolean free(int seat) { int[] a = places(); return a.length <= seat || a[seat] < 0 || getPassengers().stream().noneMatch(e -> e.getId() == a[seat]); }

        @Override
        protected void addPassenger(Entity e) {
            super.addPassenger(e);
            if (level().isClientSide()) return;
            boolean player = e instanceof Player; // une creature prend la derniere place, jamais le volant
            for (int k = 0; k < spec.seats.length; k++) { int i = player ? k : spec.seats.length - 1 - k; if (free(i)) { put(i, e.getId()); return; } }
        }

        void act(ServerPlayer p, int kind) {
            if (wreck()) return;
            if (kind == Act.SEAT) {
                int from = seat(p);
                for (int k = 1; k < spec.seats.length; k++) {
                    int to = (from + k) % spec.seats.length;
                    if (!free(to)) continue;
                    if (from == 0) speed = pace(0) * (spec.flies() ? 1 : 0.8);
                    if (from == spec.x.gunner) trigger = false;
                    put(to, p.getId());
                    p.sendOverlayMessage(Component.literal(seatName(to)).withStyle(ChatFormatting.GOLD));
                    return;
                }
                p.sendOverlayMessage(Component.literal("No free seat").withStyle(ChatFormatting.RED));
            } else if (kind == Act.HORN || kind == Act.LIGHTS) {
                if (seat(p) != 0) return;
                if (kind == Act.LIGHTS) { entityData.set(LIGHTS, !entityData.get(LIGHTS)); UraniumBosses.sound(p.level(), position(), "block.lever.click", 0.5f, 1.2f); }
                else if (horn == 0) horn = spec.armor >= 4 && spec.kind != Kind.SEA ? 48 : 14;
            } else if (p == gunner()) switch (kind) {
                case Act.FIRE -> trigger = true;
                case Act.CEASE -> trigger = false;
                case Act.AMMO -> next(p);
                default -> { }
            }
        }

        String seatName(int seat) { return seat == 0 ? spec.armed() && spec.x.gunner == 0 ? "Driver and gunner" : spec.flies() ? "Pilot" : "Driver" : spec.armed() && seat == spec.x.gunner ? "Gunner" : "Passenger " + seat; }

        /** Munition suivante parmi celles que le tireur porte (toutes en creatif) ; sinon, la suivante tout court. */
        private void next(ServerPlayer p) {
            List<Load> l = spec.loads();
            int from = entityData.get(LOAD), to = from;
            for (int k = 1; k < l.size() && to == from; k++) { int i = (from + k) % l.size(); if (p.hasInfiniteMaterials() || p.getInventory().countItem(l.get(i).item()) > 0) to = i; }
            if (to == from) { p.sendOverlayMessage(Component.literal("You carry no other ammo for this vehicle").withStyle(ChatFormatting.RED)); return; }
            entityData.set(LOAD, to);
            reload = Math.max(reload, 12);
            p.sendOverlayMessage(Component.literal(l.get(to).arm.title + ": ").append(new ItemStack(l.get(to).item()).getHoverName()).withStyle(ChatFormatting.GOLD));
            UraniumBosses.sound(p.level(), position(), "block.iron_trapdoor.close", 0.6f, 1.4f);
        }

        @Override
        protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions d, float scale) {
            double[] s = spec.seats[seat(e)];
            return new Vec3(-s[0], s[1], s[2]).xRot(-getXRot() * Mth.DEG_TO_RAD).yRot(-getYRot() * Mth.DEG_TO_RAD);
        }

        @Override
        protected void positionRider(Entity e, Entity.MoveFunction move) {
            super.positionRider(e, move);
            if (e == gunner()) return; // le tireur vise ou il veut
            float turned = Mth.wrapDegrees(getYRot() - yawSeen);
            if (Math.abs(turned) > 30) return;
            e.setYRot(e.getYRot() + turned);
            e.setYHeadRot(e.getYHeadRot() + turned);
        }

        @Override
        protected void removePassenger(Entity e) {
            int was = seat(e);
            super.removePassenger(e);
            if (level().isClientSide()) return;
            put(-1, e.getId());
            if (was == spec.x.gunner) trigger = false;
            if (was == 0) speed = pace(0) * (spec.flies() ? 1 : 0.8); // il continue sur sa lancee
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
            if (wreck()) { salvage(l, p, s); return InteractionResult.SUCCESS; }
            for (Map.Entry<String, Integer> f : spec.x.motor.fuels.entrySet()) if (UraniumBosses.holds(s, f.getKey())) {
                if (fuel() > spec.x.tank - f.getValue() / 2) { status(p); return InteractionResult.SUCCESS; } // on n'en gache pas plus de la moitie
                setFuel(fuel() + f.getValue());
                s.consume(1, p);
                if (spec.x.motor == Motor.FISSION && !p.hasInfiniteMaterials()) p.getInventory().placeItemBackInInventory(new ItemStack(UraniumReactor.item("spentfuelrod")));
                UraniumBosses.sound(l, position(), "item.bucket.empty_lava", 0.8f, 1.3f);
                status(p);
                return InteractionResult.SUCCESS;
            }
            for (Skin k : Skin.values()) if (UraniumBosses.holds(s, "paint_kit_" + k.id)) { // le meme kit une deuxieme fois : retour a la peinture d'origine
                setPaint(paint().equals(k.id) ? "" : k.id);
                s.consume(1, p);
                UraniumBosses.sound(l, position(), "item.dye.use", 1, 0.8f);
                return InteractionResult.SUCCESS;
            }
            float fix = UraniumBosses.holds(s, "steel_plate") ? PLATE : UraniumBosses.holds(s, "combustion_engine") && spec.x.motor != Motor.FISSION ? spec.hp * 0.4f : UraniumBosses.holds(s, "vehicle_wheel") && spec.kind == Kind.LAND ? spec.hp * 0.12f + 10 : 0;
            if (fix > 0 && (hp() < spec.hp || gear() < 1)) {
                setHp(hp() + fix);
                setGear(1);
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

        private void status(ServerPlayer p) { p.sendOverlayMessage(Component.literal(spec.title + "   Hull " + Math.round(hp()) + "/" + Math.round(spec.hp) + "   Fuel " + fuel() * 100L / spec.x.tank + "% (" + spec.x.motor.title + ")").withStyle(ChatFormatting.GOLD)); }

        /** Demonter une epave : trois coups de marteau, chacun rend des pieces. */
        private void salvage(ServerLevel l, ServerPlayer p, ItemStack tool) {
            if (!UraniumBosses.holds(tool, "steel_hammer")) { p.sendOverlayMessage(Component.literal("Wreck of a " + spec.title + ": take it apart with a steel hammer").withStyle(ChatFormatting.GOLD)); return; }
            if (p.getCooldowns().isOnCooldown(tool)) return;
            p.getCooldowns().addCooldown(tool, 15);
            UraniumBosses.sound(l, position(), "block.anvil.use", 0.7f, 0.7f + strikes * 0.15f);
            UraniumVfx.play(l, UraniumVfx.METAL, position().add(0, spec.h * 0.5, 0), new Vec3(0, 1, 0), 1.6, UraniumVfx.FIRE);
            drop(l, "steel", 1 + random.nextInt(2) + (int) (spec.hp / 200));
            if (++strikes < 3) return;
            drop(l, "steel_plate", 1 + random.nextInt(2) + (int) (spec.armor / 4));
            if (spec.kind == Kind.LAND) drop(l, "vehicle_wheel", 1 + random.nextInt(2));
            if (spec.x.motor != Motor.FISSION && random.nextFloat() < 0.5f) drop(l, "combustion_engine", 1);
            if (spec.armed() && random.nextFloat() < 0.4f) drop(l, "rifled_barrel", 1);
            discard();
        }

        private void drop(ServerLevel l, String item, int n) { Containers.dropItemStack(l, getX(), getY() + 0.8, getZ(), new ItemStack(UraniumReactor.item(item), n)); }

        /** Range le vehicule dans un objet qui garde son carburant et son etat. */
        private void stow(ServerLevel l, ServerPlayer p) {
            ItemStack out = new ItemStack(getDropItem());
            CustomData.update(DataComponents.CUSTOM_DATA, out, t -> { t.putFloat("hp", hp()); t.putInt("fuel", fuel()); t.putFloat("gear", gear()); t.putString("paint", paint()); });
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
            if (wreck()) { age += (int) (dmg * 120); if (src.isDirect() || dmg > 6) UraniumBosses.sound(l, position(), "block.netherite_block.hit", 0.6f, 0.6f); return true; } // les coups l'usent
            float plate = spec.armor * facing(src) * (UraniumGuns.piercing() ? 0.5f : 1);
            if (dmg > plate && spec.armor > 0) UraniumVfx.play(l, UraniumVfx.HULL, hitPoint(src), away(src), 1, UraniumVfx.FIRE);
            if (dmg > plate && spec.rolls() && (facing(src) == 1 || src.is(DamageTypeTags.IS_EXPLOSION)) && gear() > 0) {
                setGear(gear() - (dmg - plate) / (spec.hp * 0.4f));
                if (gear() <= 0) { UraniumBosses.sound(l, position(), "entity.item.break", 1.5f, 0.5f); UraniumVfx.play(l, UraniumVfx.METAL, position().add(0, 0.4, 0), new Vec3(0, 1, 0), 2, UraniumVfx.FIRE); }
            }
            damage(l, dmg - plate);
            return true;
        }

        private Vec3 away(DamageSource src) { Vec3 from = src.getSourcePosition(); return from == null ? new Vec3(0, 1, 0) : from.subtract(position()).multiply(1, 0, 1).normalize(); }
        private Vec3 hitPoint(DamageSource src) { return position().add(0, spec.h * 0.5, 0).add(away(src).scale(spec.w * 0.55)); }

        /** Part du blindage qui compte selon le cote touche : epais devant, mince derriere. */
        float facing(DamageSource src) {
            Vec3 from = src.getSourcePosition();
            if (from == null) return 1;
            float a = Math.abs(Mth.wrapDegrees((float) (Mth.atan2(from.z - getZ(), from.x - getX()) * Mth.RAD_TO_DEG) - 90 - getYRot()));
            return a < 50 ? spec.x.front : a > 130 ? 0.45f : 1;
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
            boolean full = fuel() > 0;
            ejectPassengers();
            setFuel(0);
            trigger = false;
            speed = 0;
            l.explode(null, getX(), getY() + 0.8, getZ(), full ? 3.2f : 1.8f, Level.ExplosionInteraction.NONE); // blesse, ne casse aucun bloc
            UraniumVfx.play(l, UraniumVfx.WRECK, position().add(0, spec.h * 0.4, 0), Vec3.ZERO, spec.w, UraniumVfx.FIRE);
        }

        @Override
        public boolean causeFallDamage(double fall, float mult, DamageSource src) {
            if (level() instanceof ServerLevel l && fall > 7 && !spec.flies() && spec.kind != Kind.HOVER && !wreck()) damage(l, (float) (fall - 7) * 3);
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
            double max = spec.speed * (hp() < spec.hp * 0.35f ? 0.7 : 1) * (gear() <= 0 ? 0.2 : 1); // moteur touche ; chenille ou roue cassee : il se traine
            int turn = (in.right() ? 1 : 0) - (in.left() ? 1 : 0);
            double gas = !power ? 0 : in.forward() ? 1 : in.backward() ? -0.45 : 0, share = Math.min(1, Math.abs(speed) / spec.speed), yaw = 0, vy = getDeltaMovement().y;
            if (horizontalCollision) speed *= 0.4;
            switch (spec.kind) {
                case LAND, TRACKED -> {
                    double depth = getFluidHeight(FluidTags.WATER);
                    double want = gas * max * (depth > 1 ? 0 : depth > 0.2 ? 0.5 : 1);
                    speed = toward(speed, want, want * speed < 0 ? spec.accel * 3 : gas == 0 ? 0.012 : spec.accel);
                    if (ground) yaw = spec.kind == Kind.TRACKED ? power ? turn * spec.steer * (1 - 0.45 * share) * (speed < -0.02 ? -1 : 1) : 0 : turn * spec.steer * Mth.clamp(speed / 0.25, -1, 1) * (1 - 0.4 * share);
                    vy = Math.max(-2.5, vy - (depth > 0.5 ? 0.03 : 0.08));
                    setXRot(0);
                }
                case SEA -> {
                    double top = surface();
                    boolean afloat = !Double.isNaN(top);
                    speed = toward(speed, gas * max * (afloat ? 1 : ground && spec == Spec.MARSH_LANDER ? 0.3 : 0.04), gas == 0 ? 0.008 : spec.accel);
                    yaw = afloat || ground && spec == Spec.MARSH_LANDER ? turn * spec.steer * (0.3 + 0.7 * share) * (speed < -0.02 ? -1 : 1) : 0;
                    vy = afloat ? vy * 0.75 + Mth.clamp((top - 0.45 - getY()) * 0.12, -0.05, 0.12) : vy - 0.06;
                    setXRot((float) Mth.lerp(0.1, getXRot(), afloat ? -5 * share * Math.signum(speed) : 0)); // la proue se leve
                }
                case AIR -> {
                    boolean up = !ground;
                    double want = in.forward() && power ? max : in.backward() && power ? up ? TAKEOFF * 0.9 : -0.12 : up && power ? spec.speed * 0.72 : 0;
                    speed = toward(speed, want, want > speed ? spec.accel : up ? 0.006 : in.backward() ? 0.03 : 0.012);
                    float look = driver == null ? 12 : Mth.clamp(driver.getXRot(), -38, 45);
                    boolean lift = speed >= TAKEOFF;
                    setXRot(Mth.approach(getXRot(), up || lift && look < -4 ? look : 0, up ? 2.2f : 1.4f));
                    if (up && speed > 0) speed = Mth.clamp(speed + Math.sin(getXRot() * Mth.DEG_TO_RAD) * 0.008, 0, spec.speed * 1.35); // piquer fait gagner de la vitesse
                    yaw = turn * (up ? spec.steer * Math.min(1, speed / TAKEOFF) : spec.steer * Math.min(1, Math.abs(speed) / 0.2));
                    double sink = Math.max(0, 1 - speed / TAKEOFF) * SINK;
                    vy = up || getXRot() < -2 ? Mth.lerp(0.25, vy, -Math.sin(getXRot() * Mth.DEG_TO_RAD) * speed - sink) : -0.08;
                }
                case HOVER -> {
                    speed = toward(speed, gas * max, gas == 0 ? 0.007 : spec.accel);
                    yaw = turn * spec.steer * (0.35 + 0.65 * share) * (speed < -0.02 ? -1 : 1);
                    double under = cushion(power ? 0.35 : 0.05);
                    vy = Double.isNaN(under) ? vy - 0.06 : vy * 0.6 + Mth.clamp((under - getY()) * 0.2, -0.12, 0.3);
                    setXRot(0);
                }
                case HELI -> {
                    boolean up = !ground;
                    spool = toward(spool, power ? 1 : 0, power ? 0.03 : 0.012);
                    boolean lift = power && spool > 0.9;
                    double want = up && lift ? in.forward() ? max : in.backward() ? -max * 0.35 : 0 : 0;
                    speed = toward(speed, want, want == 0 ? 0.016 : spec.accel);
                    yaw = up ? turn * spec.steer * (1 - 0.35 * share) : 0;
                    double climb = lift ? in.jump() ? 0.36 : in.sprint() ? -0.34 : up ? 0 : -0.05 : up ? -0.3 : -0.08; // moteur coupe : il descend en autorotation
                    vy = Mth.lerp(0.12, vy, climb);
                    setXRot((float) Mth.lerp(0.1, getXRot(), spec == Spec.THORN_DRIFTER ? 0 : 15 * share * Math.signum(speed)));
                }
            }
            setYRot(getYRot() + (float) yaw);
            double flat = spec.kind == Kind.AIR ? speed * Math.cos(getXRot() * Mth.DEG_TO_RAD) : speed;
            Vec3 f = Vec3.directionFromRotation(0, getYRot()).scale(flat);
            if (spec.kind == Kind.HOVER) f = getDeltaMovement().multiply(1, 0, 1).lerp(f, 0.09); // il glisse
            setDeltaMovement(f.x, vy, f.z);
        }

        /** Hauteur a tenir au-dessus du sol ou de l'eau, sous l'engin et un peu devant ; NaN dans le vide. */
        private double cushion(double gap) {
            double best = Double.NaN;
            Vec3 ahead = Vec3.directionFromRotation(0, getYRot()).scale(Math.signum(speed) * (spec.w * 0.5 + 0.7));
            for (Vec3 q : new Vec3[]{position(), position().add(ahead)}) {
                BlockHitResult hit = level().clip(new ClipContext(q.add(0, 1.3, 0), q.add(0, -1.6, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
                if (hit.getType() != HitResult.Type.MISS && !hit.isInside() && (Double.isNaN(best) || hit.getLocation().y > best)) best = hit.getLocation().y;
            }
            return best + gap;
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
            if (wreck()) { trail.clear(); if (++age > WRECK_LIFE) discard(); return; }
            if (reload > 0) reload--;
            if (heat > 0) { heat = Math.max(0, heat - 0.008f); if (heat < 0.35f) hot = false; if (Math.abs(heat - heat()) > 0.04f || heat == 0) entityData.set(HEAT, hot ? Math.max(heat, 0.01f) + 1 : heat); }
            if (horn > 0) honk(l);
            if ((spec == Spec.SLUDGE_TANKER || spec == Spec.FIELD_WRECKER) && tickCount % 10 == 0 && fuel() > 2000 && pace(0) < 0.02) { top(l); if (spec == Spec.FIELD_WRECKER && tickCount % 40 == 0) mend(l); }
            if (bump > 0) bump--;
            double now = pace(0), lost = bump == 0 ? crash(l) : 0;
            if (lost > 0) { bump = 20; damage(l, (float) (lost * 55)); }
            ServerPlayer p = getControllingPassenger() instanceof ServerPlayer x ? x : null;
            if (p != null && fuel() > 0) {
                Input in = p.getLastClientInput();
                burnt += (in.forward() || in.backward() || spec.kind == Kind.HELI && !onGround() ? 1 : 0.15) * spec.x.thirst;
                if (burnt >= 20) { setFuel(fuel() - (int) burnt); burnt -= (int) burnt; } // par paquets : une mise a jour par seconde
            }
            // le tireur : la touche de saut, sauf dans un helicoptere ou elle fait monter, ou le clic gauche
            if (gunner() instanceof ServerPlayer g && reload == 0 && !hot && (trigger || g.getLastClientInput().jump() && spec.kind != Kind.HELI)) fire(l, g);
            if (hp() < spec.hp * 0.35 && tickCount % 6 == 0) UraniumVfx.puffs(l, ParticleTypes.LARGE_SMOKE, getX(), getY() + spec.h * 0.7, getZ(), 2, 0.4, 0.2, 0.4, 0.02);
            if (now > 0.22 && !spec.flies()) runOver(l, p, now);
        }

        /** Camion-citerne a l'arret : il fait le plein des vehicules ranges a cote, sauf des reacteurs. */
        private void top(ServerLevel l) {
            for (Vehicle v : l.getEntitiesOfClass(Vehicle.class, getBoundingBox().inflate(4, 1.5, 4), v -> v != this && !v.wreck() && v.spec.x.motor != Motor.FISSION && v.fuel() < v.spec.x.tank - 400)) {
                int n = Math.min(400, fuel() - 2000);
                if (n <= 0) return;
                setFuel(fuel() - n);
                v.setFuel(v.fuel() + n);
                if (tickCount % 40 == 0) UraniumBosses.sound(l, v.position(), "item.bucket.empty", 0.5f, 0.8f);
            }
        }

        /** Klaxon grave pour les civils et les bateaux, sirene a deux tons pour les blindes et les gros helicopteres. */
        private void honk(ServerLevel l) {
            boolean siren = spec.armor >= 4 && spec.kind != Kind.SEA;
            if (siren ? horn % 8 == 0 : horn % 2 == 0) l.playSound(null, getX(), getY() + 1, getZ(), (siren ? SoundEvents.NOTE_BLOCK_BIT : SoundEvents.NOTE_BLOCK_DIDGERIDOO).value(), SoundSource.NEUTRAL, 4, siren ? horn % 16 == 0 ? 0.9f : 0.67f : spec.kind == Kind.SEA ? 0.5f : 0.84f);
            horn--;
        }

        /** Depanneuse a l'arret : elle rend 2 % de coque toutes les deux secondes a ses voisins et remonte leurs chenilles, sur son propre carburant. */
        private void mend(ServerLevel l) {
            for (Vehicle v : l.getEntitiesOfClass(Vehicle.class, getBoundingBox().inflate(4, 1.5, 4), v -> v != this && !v.wreck() && (v.hp() < v.spec.hp || v.gear() < 1))) {
                if (fuel() < 2000) return;
                setFuel(fuel() - 80);
                v.setHp(v.hp() + v.spec.hp * 0.02f);
                v.setGear(1);
                UraniumBosses.sound(l, v.position(), "block.smithing_table.use", 0.6f, 0.9f);
            }
        }

        private void fire(ServerLevel l, ServerPlayer p) {
            Load k = load();
            Arm a = k.arm;
            float off = Mth.wrapDegrees(p.getYHeadRot() - getYRot());
            if (Math.abs(off) > spec.x.arc) { reload = 10; p.sendOverlayMessage(Component.literal("Turn the hull: the gun cannot reach that far").withStyle(ChatFormatting.RED)); return; }
            if (!p.hasInfiniteMaterials()) {
                int slot = p.getInventory().findSlotMatchingItem(new ItemStack(k.item()));
                if (slot < 0) { reload = 15; p.sendOverlayMessage(Component.literal("No ").append(new ItemStack(k.item()).getHoverName()).withStyle(ChatFormatting.RED)); return; }
                p.getInventory().getItem(slot).shrink(1);
            }
            reload = a.every;
            entityData.set(SHOTS, entityData.get(SHOTS) + 1);
            if (a.every >= 16) entityData.set(READY, (int) l.getGameTime() + a.every);
            if (a.heat > 0) {
                heat += a.heat;
                if (heat >= 1) { hot = true; entityData.set(HEAT, 2f); UraniumBosses.sound(l, position(), "block.fire.extinguish", 1, 1); }
            }
            // le moteur des armes fait le reste ; il ignore deja tout ce qui est dans le meme vehicule
            boolean ap = k.round == Round.AP;
            Gun gun = a == Arm.GUN ? Gun.AK47 : a == Arm.ROCKET ? Gun.ROCKET_LAUNCHER : a == Arm.MISSILE ? Gun.HAWK_MISSILE : a.big() ? ap ? Gun.ANTI_MATERIEL_RIFLE : Gun.CORIUM_LAUNCHER : Gun.HEAVY_MG;
            Round round = (a == Arm.AUTO || a == Arm.FLAK) && k.round == Round.STANDARD ? Round.HE : k.round; // l'obus ordinaire de l'autocanon eclate
            UraniumGuns.shoot(l, p, gun, a.spread, a.range, k.shot * (a.big() && ap ? 1.2f : 1), true, false, true, true, round);
            if (a == Arm.FLAK) burst(l, p, k.shot);
            Vec3 m = p.getEyePosition().add(p.getLookAngle().scale(a.big() ? 4 : 2.2));
            if (a.big() || a == Arm.ROCKET || a == Arm.MISSILE) UraniumBosses.sound(l, m, "entity.generic.explode", 2.5f, a == Arm.HOWITZER ? 1.1f : 1.5f);
            else l.playSound(null, m.x, m.y, m.z, a == Arm.GUN ? Gun.GENERAL_MG.fire : a == Arm.HMG ? Gun.HEAVY_MG.fire : Gun.ANTI_MATERIEL_RIFLE.fire, SoundSource.PLAYERS, 4, a == Arm.FLAK ? 1.35f : a == Arm.AUTO ? 1.1f : 1);
        }

        /** Obus de DCA : il eclate pres de la premiere chose qui vole a moins de quatre degres de la visee. */
        private void burst(ServerLevel l, ServerPlayer p, float shot) {
            Vec3 eye = p.getEyePosition(), look = p.getLookAngle();
            Entity best = null;
            double near = 0.9976;
            for (Entity e : l.getEntities(p, new AABB(eye, eye.add(look.scale(120))).inflate(6), e -> e.isAlive() && e != this && !isPassengerOfSameVehicle(e) && !e.onGround() && (e instanceof Vehicle v ? v.spec.flies() : e instanceof LivingEntity && !UraniumGuns.friend(p, e)))) {
                double c = e.getBoundingBox().getCenter().subtract(eye).normalize().dot(look);
                if (c > near && e.getY() - UraniumBosses.ground(l, e.getX(), e.getY(), e.getZ()) > 3 && p.hasLineOfSight(e)) { near = c; best = e; }
            }
            if (best == null) return;
            UraniumVfx.play(l, UraniumVfx.BLAST, best.getBoundingBox().getCenter(), Vec3.ZERO, 1.2, 0xFFC060);
            UraniumGuns.hit(l, p, best, shot);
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
        private double under(double side, double ahead) {
            Vec3 q = position().add(new Vec3(-side, 0, ahead).yRot(-getYRot() * Mth.DEG_TO_RAD));
            BlockHitResult h = level().clip(new ClipContext(q.add(0, 1.2, 0), q.add(0, -1.3, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            return h.getType() == HitResult.Type.MISS || h.isInside() ? getY() : h.getLocation().y;
        }

        /** Un point du vehicule : a droite, en haut, vers l'avant. */
        Vec3 point(double side, double up, double ahead) { return position().add(new Vec3(-side, up, ahead).yRot(-getYRot() * Mth.DEG_TO_RAD)); }

        private void images() {
            if (!sounding) { sounding = true; engine.accept(this); }
            wheelO = wheel; steerO = steer; bankO = bank; propO = prop; turretO = turret; gunO = gun; leanO = lean; rollO = roll; bobO = bob; kickO = kick; doorO = door; rampO = ramp; tiltO = tilt;
            Vec3 d = position().subtract(xo, yo, zo), f = Vec3.directionFromRotation(0, getYRot());
            double along = d.dot(f);
            float turned = Mth.wrapDegrees(getYRot() - yRotO), share = (float) Math.min(1, Math.abs(along) / spec.speed);
            boolean on = getControllingPassenger() != null && fuel() > 0, rolls = spec.kind == Kind.LAND || spec.kind == Kind.TRACKED;
            wheel += (float) (along * 2.6);
            steer = Mth.lerp(0.3f, steer, Mth.clamp(turned * 9, -30, 30));
            bank = Mth.lerp(0.12f, bank, spec.flies() && !onGround() ? Mth.clamp(turned * (spec.kind == Kind.HELI ? 7 : 14), -40, 40) : spec.kind == Kind.SEA || spec.kind == Kind.HOVER ? Mth.clamp(turned * 3, -9, 9) : 0);
            propV = Mth.lerp(on ? 0.05f : 0.02f, propV, on ? spec.kind == Kind.HELI ? 0.95f : 1.1f : 0);
            prop += spec.flies() || on ? propV : (float) Math.min(0.6, Math.abs(along));
            tilt = Mth.lerp(0.06f, tilt, share * 1.35f);
            kick *= 0.72f;
            // suspension : la caisse suit la pente, plonge au freinage, se cabre a l'acceleration, rebondit sur les bosses
            if (rolls || spec.kind == Kind.HOVER) {
                double half = spec.w * 0.55;
                float slope = onGround() || spec.kind == Kind.HOVER ? (float) (Mth.atan2(under(0, half) - under(0, -half), half * 2) * Mth.RAD_TO_DEG) : 0, side = onGround() ? (float) (Mth.atan2(under(half, 0) - under(-half, 0), half * 2) * Mth.RAD_TO_DEG) : 0;
                lean = Mth.lerp(0.25f, lean, Mth.clamp(slope + (float) Mth.clamp((along - alongO) * 90, -4, 4), -35, 35));
                roll = Mth.lerp(0.25f, roll, Mth.clamp(side + (rolls ? Mth.clamp(turned * share * 1.2f, -5, 5) : 0), -30, 30));
                bobV += (float) (-bob * 0.35 - bobV * 0.35 + Mth.clamp(d.y - riseO, -0.4, 0.4) * -2.2);
                bob = Mth.clamp(bob + bobV, -2.2f, 2.2f);
            }
            alongO = along;
            riseO = d.y;
            // portes : elles s'ouvrent quand quelqu'un monte ou descend ; rampe : baissee quand il est gare
            if (getPassengers().size() != crew) { crew = getPassengers().size(); doorFor = tickCount > 5 ? 16 : 0; }
            if (doorFor > 0) doorFor--;
            door = Mth.lerp(0.35f, door, doorFor > 0 ? 1 : 0);
            ramp = Mth.lerp(0.15f, ramp, !wreck() && getControllingPassenger() == null && Math.abs(along) < 0.02 && (onGround() || spec.kind == Kind.SEA) ? 1 : 0);
            if (gunner() instanceof LivingEntity c) {
                turret += Mth.clamp(Mth.wrapDegrees(Mth.clamp(Mth.wrapDegrees(c.getYHeadRot() - getYRot()), -spec.x.arc, spec.x.arc) - turret), -9, 9); // la tourelle suit le regard, a sa vitesse
                gun = Mth.lerp(0.4f, gun, Mth.clamp(c.getXRot(), spec.x.arms[0].arm == Arm.FLAK ? -75 : -22, spec.kind == Kind.HELI ? 50 : 10));
            }
            effects(d, f, along, on);
        }

        /** Fumees, poussiere, sillage, eclair du canon : calcules ici, sans paquet. UraniumVfx.Client regle le detail selon la distance et l'option « Particules ». */
        private void effects(Vec3 d, Vec3 f, double along, boolean on) {
            int shots = entityData.get(SHOTS);
            double[] mount = Client.rig(spec).mount, exhaust = Client.rig(spec).exhaust;
            if (shotsSeen >= 0 && shots != shotsSeen && mount != null) {
                Arm a = load().arm;
                kick = 1;
                Vec3 dir = Vec3.directionFromRotation(gun, getYRot() + turret), at = point(mount.length > 3 ? mount[3] : 0, mount[0], mount[1]).add(dir.scale(mount[2]));
                UraniumVfx.Client.run("gun/muzzle/" + a.ammo, at, dir, a == Arm.HOWITZER ? 1.4 : 1, 0xFFC070);
            }
            shotsSeen = shots;
            if (wreck()) {
                if (tickCount % 9 == 0 && tickCount < 2400) UraniumVfx.Client.play(UraniumVfx.EXHAUST, point(random.nextGaussian() * 0.4, spec.h * 0.6, random.nextGaussian() * 0.6), new Vec3(0, 1.2, 0), 2.4, 0x24221F);
                if (tickCount % 25 == 0 && tickCount < 900) UraniumVfx.Client.play(UraniumVfx.EMBERS, point(0, spec.h * 0.5, 0), Vec3.ZERO, 0.8, 0xFF7A1E);
                return;
            }
            double v = Math.abs(along);
            if (hp() < spec.hp * 0.35 && tickCount % 4 == 0) UraniumVfx.Client.run(hp() < spec.hp * 0.15 ? "vehicle/burning" : "vehicle/smoking", point(0, spec.h * 0.75, 0), Vec3.ZERO, spec.w * 0.4, 0xFFFFFF);
            if (v > 0.15 && tickCount % 3 == 0 && (onGround() || isInWater() || spec.kind == Kind.HOVER || spec.kind == Kind.HELI && v < 0.6 || spec.kind == Kind.AIR)) UraniumVfx.Client.run("vehicle/" + spec.kind.name().toLowerCase(java.util.Locale.ROOT) + (v > spec.speed * 0.85 ? "_boost" : ""), point(0, 0.15, -spec.w * 0.6), f.scale(-1), spec.w * 0.35, level().getBlockState(blockPosition().below()).getMapColor(level(), blockPosition().below()).col);
            if (on && exhaust != null && tickCount % (v > 0.1 ? 3 : 7) == 0) UraniumVfx.Client.play(spec.x.motor == Motor.FISSION ? UraniumVfx.VAPOR : UraniumVfx.EXHAUST, point(exhaust[0], exhaust[1], exhaust[2]), exhaust[1] > 2.2 ? new Vec3(0, 1, 0) : f.scale(-1), spec.x.motor == Motor.PETROL ? 0.7 : 1.1, spec.x.motor == Motor.FISSION ? 0xBFE8FF : hp() < spec.hp * 0.35f ? 0x26241F : spec.x.motor == Motor.DIESEL ? 0x4A4844 : 0x8E9296);
            boolean wet = isInWater() || spec.kind == Kind.HOVER && level().getFluidState(blockPosition().below()).is(FluidTags.WATER);
            if (v > 0.12 && tickCount % 2 == 0) {
                if (wet) UraniumVfx.Client.play(UraniumVfx.WAKE, point(0, 0.35, -spec.w * 0.75), f.scale(-v), spec.w * 0.4, 0xDCEEF4);
                else if (onGround() || spec.kind == Kind.HOVER) for (int s = -1; s < 2; s += 2) UraniumVfx.Client.play(UraniumVfx.WHEELS, point(s * spec.w * 0.38, 0.1, -spec.w * 0.55), f.scale(-v * 3), 0.6 + v * (spec.kind == Kind.TRACKED ? 2.2 : 1.2), level().getBlockState(blockPosition().below()).getMapColor(level(), blockPosition().below()).col);
            }
            if (spec.kind == Kind.HELI && on && tickCount % 3 == 0) { // souffle du rotor sur le sol
                BlockHitResult h = level().clip(new ClipContext(position(), position().add(0, -7, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
                if (h.getType() != HitResult.Type.MISS) { double a = random.nextDouble() * 6.28; Vec3 out = new Vec3(Math.cos(a), 0, Math.sin(a)); UraniumVfx.Client.play(UraniumVfx.WHEELS, h.getLocation().add(out.scale(spec.w * 0.7)), out.scale(3), 1.4, level().getBlockState(h.getBlockPos()).getMapColor(level(), h.getBlockPos()).col); }
            }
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
        public static void hud(RegisterGuiLayersEvent e) { e.registerAboveAll(id("vehicle_hud"), Client::panel); }

        /** Les gros vehicules cacheraient l'ecran a la distance normale. */
        @SubscribeEvent
        public static void camera(CalculateDetachedCameraDistanceEvent e) {
            var p = Minecraft.getInstance().player;
            if (p != null && p.getVehicle() instanceof Vehicle v) e.setDistance(e.getDistance() + v.spec.w * (v.spec.flies() ? 2 : v.spec.kind == Kind.SEA ? 1.7f : 1.1f));
        }

        private static final UraniumKeys.Key SEAT = UraniumKeys.SEAT, AMMO = UraniumKeys.SHELL, HORN = UraniumKeys.HORN, LIGHTS = UraniumKeys.LIGHTS;
        private static boolean firing;
        private static Entity target;

        @SubscribeEvent
        public static void tick(ClientTickEvent.Post e) {
            Minecraft m = Minecraft.getInstance();
            Vehicle v = m.player != null && m.player.getVehicle() instanceof Vehicle x ? x : null;
            while (v != null && SEAT.consumeClick()) ClientPacketDistributor.sendToServer(new Act(Act.SEAT));
            while (v != null && AMMO.consumeClick()) ClientPacketDistributor.sendToServer(new Act(Act.AMMO));
            while (HORN.consumeClick()) if (v != null) ClientPacketDistributor.sendToServer(new Act(Act.HORN));
            while (LIGHTS.consumeClick()) if (v != null) ClientPacketDistributor.sendToServer(new Act(Act.LIGHTS));
            if (m.level != null && m.level.getGameTime() % 4 == 0) beams(m);
            boolean gunner = v != null && v.gunner() == m.player, down = gunner && m.screen == null && (UraniumKeys.FIRE.isUnbound() ? m.options.keyAttack : UraniumKeys.FIRE).isDown();
            if (down != firing) { firing = down; if (v != null) ClientPacketDistributor.sendToServer(new Act(down ? Act.FIRE : Act.CEASE)); }
            target = v != null && m.player.tickCount % 4 == 0 ? aimed(m, v) : v == null ? null : target;
        }

        private static final Map<BlockPos, BlockState> BEAMS = new HashMap<>();
        private static Level beamsIn;
        /** Phares : des blocs de lumiere poses devant les vehicules, dans le monde du client seulement. Le serveur et la sauvegarde n'en savent rien ; l'air d'avant revient quand ils bougent. */
        private static void beams(Minecraft m) {
            if (beamsIn != m.level) { BEAMS.clear(); beamsIn = m.level; }
            java.util.Set<BlockPos> want = new java.util.HashSet<>();
            if (m.player != null) for (Vehicle v : m.level.getEntitiesOfClass(Vehicle.class, m.player.getBoundingBox().inflate(48), Vehicle::lights)) {
                Vec3 a = v.point(0, v.spec.h * 0.5, v.spec.w * 0.8), dir = Vec3.directionFromRotation(v.spec.flies() ? v.getXRot() + 12 : 0, v.getYRot());
                double far = Math.sqrt(m.level.clip(new ClipContext(a, a.add(dir.scale(18)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, v)).getLocation().distanceToSqr(a)) - 0.6;
                for (double d : new double[]{4, 10, 17}) want.add(BlockPos.containing(a.add(dir.scale(Math.max(0, Math.min(d, far))))));
            }
            BEAMS.entrySet().removeIf(b -> { if (want.contains(b.getKey())) return false; if (m.level.getBlockState(b.getKey()).is(Blocks.LIGHT)) m.level.setBlock(b.getKey(), b.getValue(), 18); return true; });
            for (BlockPos p : want) { BlockState was = m.level.getBlockState(p); if (!BEAMS.containsKey(p) && was.isAir()) { BEAMS.put(p, was); m.level.setBlock(p, Blocks.LIGHT.defaultBlockState(), 18); } }
        }

        /** Le clic gauche du tireur tire : il ne frappe pas et ne casse pas de bloc. */
        @SubscribeEvent
        public static void click(InputEvent.InteractionKeyMappingTriggered e) {
            var p = Minecraft.getInstance().player;
            if (e.isAttack() && p != null && p.getVehicle() instanceof Vehicle v && v.gunner() == p) { e.setSwingHand(false); e.setCanceled(true); }
        }

        /** Ce que regarde l'occupant, jusqu'a 110 blocs. */
        private static Entity aimed(Minecraft m, Vehicle v) {
            Vec3 a = m.player.getEyePosition(), b = a.add(m.player.getLookAngle().scale(110));
            Entity best = null;
            double d = m.level.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, m.player)).getLocation().distanceToSqr(a);
            for (Entity e : m.level.getEntities(m.player, new AABB(a, b).inflate(1), e -> e.isAlive() && e.isPickable() && e != v && !e.isPassengerOfSameVehicle(m.player) && (e instanceof LivingEntity || e instanceof Vehicle))) {
                var hit = e.getBoundingBox().inflate(0.3).clip(a, b);
                if (hit.isPresent() && hit.get().distanceToSqr(a) < d) { d = hit.get().distanceToSqr(a); best = e; }
            }
            return best;
        }

        static void panel(GuiGraphicsExtractor g, DeltaTracker dt) {
            Minecraft m = Minecraft.getInstance();
            if (m.player == null || m.options.hideGui || !(m.player.getVehicle() instanceof Vehicle v)) return;
            boolean gunner = v.gunner() == m.player;
            Load load = v.load();
            int w = 82, x = Math.min(g.guiWidth() / 2 + 98, g.guiWidth() - w - 6), y = g.guiHeight() - 44, top = y - (load != null ? 30 : 6);
            g.fill(x - 4, top, x + w + 4, y + 40, 0xA0101418);
            g.fill(x - 4, top, x - 3, y + 40, 0xFFFF8A2A);
            g.text(m.font, Math.round(v.kmh()) + " km/h" + (v.spec.flies() ? "  Y " + (int) v.getY() : ""), x, y, 0xFFE8EDF1, true);
            bar(g, m, x, y + 12, w, v.spec.x.motor == Motor.FISSION ? "Rod" : "Fuel", (float) v.fuel() / v.spec.x.tank, v.fuel() < v.spec.x.tank / 8 ? 0xFFFF4A2A : v.spec.x.motor == Motor.FISSION ? 0xFF6FD0FF : 0xFFE8B04A);
            bar(g, m, x, y + 22, w, "Hull", v.hp() / v.spec.hp, v.hp() < v.spec.hp * 0.35 ? 0xFFFF4A2A : 0xFF7DFF5A);
            for (int i = 0; i < v.spec.seats.length; i++) { // places : orange, la mienne ; clair, prise ; le tireur a un trait dessous
                Entity e = v.at(i);
                g.fill(x + i * 9, y + 32, x + i * 9 + 6, y + 37, e == m.player ? 0xFFFF8A2A : e != null ? 0xFFC9D3DA : 0xFF343B43);
                if (v.spec.armed() && i == v.spec.x.gunner) g.fill(x + i * 9, y + 38, x + i * 9 + 6, y + 39, 0xFFFF5A3C);
            }
            if (load != null) {
                g.item(new ItemStack(load.item()), x - 1, top + 3);
                g.text(m.font, m.font.plainSubstrByWidth(load.arm.title, w - 18), x + 18, top + 3, gunner ? 0xFFE8EDF1 : 0xFF8A939C, true);
                int n = m.player.getInventory().countItem(load.item());
                g.text(m.font, (m.player.hasInfiniteMaterials() ? "\u221e" : "" + n) + (load.round == Round.STANDARD ? "" : " " + load.round.title), x + 18, top + 12, n == 0 && !m.player.hasInfiniteMaterials() ? 0xFFFF5A3C : 0xFF000000 | load.round.color, true);
                float wait = Mth.clamp((v.ready() - (int) m.level.getGameTime()) / (float) load.arm.every, 0, 1), hot = v.heat();
                boolean jam = hot > 1;
                g.fill(x, top + 22, x + w, top + 25, 0xFF23282E);
                g.fill(x, top + 22, x + Math.round(w * (load.arm.heat > 0 ? Mth.clamp(jam ? hot - 1 : hot, 0, 1) : 1 - wait)), top + 25, jam ? 0xFFFF3A24 : load.arm.heat > 0 ? hot > 0.7f ? 0xFFFF9A30 : 0xFFFFD860 : wait > 0 ? 0xFFE8B04A : 0xFF7DFF5A);
            }
            if (v.lights()) g.fill(x + w - 5, y + 1, x + w, y + 6, 0xFFFFE9A8); // phares allumes
            if (v.fuel() == 0) g.text(m.font, "Out of fuel", x, top - 11, 0xFFFF5A3C, true);
            if (v.gear() < 0.5f) g.text(m.font, (v.spec.kind == Kind.TRACKED ? "Track " : "Wheels ") + (v.gear() <= 0 ? "broken" : "damaged"), x, top - (v.fuel() == 0 ? 22 : 11), v.gear() <= 0 ? 0xFFFF5A3C : 0xFFFFB04A, true);
            radar(g, m, v);
            if (target != null && target.isAlive()) {
                String name = target.getDisplayName().getString() + "  " + Math.round(target.distanceTo(m.player)) + " m";
                float hp = target instanceof Vehicle t ? t.hp() / t.spec.hp : target instanceof LivingEntity t ? t.getHealth() / t.getMaxHealth() : 0;
                int cx = g.guiWidth() / 2, cy = g.guiHeight() / 2 + 14;
                g.centeredText(m.font, name, cx, cy, 0xFFE8EDF1);
                g.fill(cx - 25, cy + 10, cx + 25, cy + 12, 0xA0101418);
                g.fill(cx - 25, cy + 10, cx - 25 + Math.round(50 * Mth.clamp(hp, 0, 1)), cy + 12, 0xFFFF5A3C);
            }
        }

        /** Petit radar, en haut a gauche : l'avant du vehicule est en haut. Rouge : monstres ; jaune : vehicules ; bleu : joueurs ; gris : le reste. */
        private static void radar(GuiGraphicsExtractor g, Minecraft m, Vehicle v) {
            int r = 26, cx = 8 + r, cy = 8 + r;
            double range = v.spec == Spec.HAIL_SPITTER || v.spec == Spec.NEEDLE_AA ? 120 : 64;
            for (int i = -r; i <= r; i++) { int half = (int) Math.sqrt(r * r - i * i); g.fill(cx - half, cy + i, cx + half, cy + i + 1, 0xA0101418); }
            g.fill(cx - r, cy, cx + r, cy + 1, 0x30FFFFFF);
            g.fill(cx, cy - r, cx + 1, cy + r, 0x30FFFFFF);
            for (Entity e : m.level.getEntities(v, v.getBoundingBox().inflate(range, 48, range), e -> e.isAlive() && !v.hasIndirectPassenger(e) && (e instanceof LivingEntity || e instanceof Vehicle))) {
                Vec3 q = e.position().subtract(v.position()).yRot(v.getYRot() * Mth.DEG_TO_RAD).scale(r / range);
                if (q.x * q.x + q.z * q.z > (r - 2) * (r - 2)) continue;
                int px = cx - (int) Math.round(q.x), py = cy - (int) Math.round(q.z);
                g.fill(px - 1, py - 1, px + 1, py + 1, e instanceof Vehicle ? 0xFFFFD040 : e instanceof Player ? 0xFF5AC8FF : e instanceof net.minecraft.world.entity.monster.Enemy ? 0xFFFF4A3A : 0xFF9AA4B0);
            }
            g.fill(cx - 1, cy - 2, cx + 2, cy + 2, 0xFFFF8A2A);
        }

        private static void bar(GuiGraphicsExtractor g, Minecraft m, int x, int y, int w, String name, float k, int color) {
            g.text(m.font, name, x, y, 0xFF8A939C, false);
            g.fill(x + 26, y + 1, x + w, y + 7, 0xFF23282E);
            g.fill(x + 26, y + 1, x + 26 + Math.round((w - 26) * Mth.clamp(k, 0, 1)), y + 7, color);
        }

        static final class State extends EntityRenderState { float yaw, pitch, bank, hurt, damage, wheel, steer, prop, turret, gun, lean, roll, bob, kick, door, ramp, tilt; int dir; boolean wreck, lit, lamps, inside; String paint; }

        /** Un os du modele : sa piece, et les objets du maillage qu'elle porte (caisse, ecrans, lampes ; « glass » : ce que l'occupant ne voit pas de l'interieur). */
        private record Bone(String name, ModelPart part, List<Bone> kids) {}

        /** Fiche et maillage d'un vehicule (assets/uranium/vehicle_meshes), ecrits par tools/atelier/engins.js ; lus a la premiere image. mount : hauteur, avancee et longueur du canon, et son decalage a droite ; exhaust : pot, a droite, en haut, vers l'avant. */
        static final class Rig {
            final String paint;
            final double[] mount, exhaust;
            final Map<String, float[]> meshes;
            final Body model;
            final Bone hull;

            Rig(Spec s) {
                com.google.gson.JsonObject o;
                try (var in = Minecraft.getInstance().getResourceManager().openAsReader(id("vehicle_meshes/" + s.id + ".json"))) { o = com.google.gson.JsonParser.parseReader(in).getAsJsonObject(); } catch (java.io.IOException e) { throw new java.io.UncheckedIOException(e); }
                paint = o.get("paint").getAsString();
                mount = numbers(o, "mount");
                exhaust = numbers(o, "exhaust");
                meshes = MeshFile.read("vehicle_meshes/" + s.id);
                Map<String, Bone> all = new HashMap<>();
                Map<String, Map<String, ModelPart>> kids = new HashMap<>();
                var bones = o.getAsJsonObject("bones");
                for (String n : bones.keySet()) { // un parent est toujours avant ses enfants ; x et y du jeu sont retournes
                    var b = bones.getAsJsonArray(n);
                    String up = b.get(0).getAsString();
                    var p = up.isEmpty() ? null : bones.getAsJsonArray(up);
                    float[] at = new float[3];
                    for (int i = 0; i < 3; i++) at[i] = b.get(i + 1).getAsFloat() - (p == null ? 0 : p.get(i + 1).getAsFloat());
                    Map<String, ModelPart> under = new HashMap<>();
                    ModelPart part = new ModelPart(List.of(), under);
                    part.setInitialPose(PartPose.offset(-at[0], (p == null ? 24 : 0) - at[1], at[2]));
                    kids.put(n, under);
                    all.put(n, new Bone(n, part, new ArrayList<>()));
                    if (p != null) { kids.get(up).put(n, part); all.get(up).kids.add(all.get(n)); }
                }
                hull = all.get("hull");
                model = new Body(new ModelPart(List.of(), Map.of("hull", hull.part)));
            }

            private static double[] numbers(com.google.gson.JsonObject o, String k) { return o.has(k) ? o.getAsJsonArray(k).asList().stream().mapToDouble(com.google.gson.JsonElement::getAsDouble).toArray() : null; }
        }

        private static final Map<Spec, Rig> RIGS = new HashMap<>(); // pas EnumMap : Client se charge parfois avant Spec
        static Rig rig(Spec s) { return RIGS.computeIfAbsent(s, Rig::new); }

        /** Les pieces mobiles sont reconnues a leur nom : wheelN, steerN (roues), treadT et treadB (maillons du haut et du bas), propN (axe z), rotorN (axe y), tailN (axe x), tiltN (nacelle), doorN (pair a gauche), ramp0, radarN, turret > gun, rudder. */
        static final class Body extends EntityModel<State> {
            private static final String[] KINDS = {"wheel", "steer", "prop", "rotor", "tail", "tilt", "door", "ramp", "radar"};
            private final Map<String, List<ModelPart>> many = new HashMap<>();
            private final Map<String, ModelPart> one = new HashMap<>();
            private final ModelPart hull;
            Body(ModelPart root) { super(root); hull = root.getChild("hull"); find(hull); }

            private void find(ModelPart p) {
                for (String k : KINDS) for (int i = 0; i < 24; i++) if (p.hasChild(k + i)) { ModelPart c = p.getChild(k + i); many.computeIfAbsent(k + (k.equals("door") ? i % 2 : ""), n -> new ArrayList<>()).add(c); find(c); }
                for (String k : List.of("turret", "gun", "rudder", "treadT", "treadB")) if (p.hasChild(k)) { one.put(k, p.getChild(k)); find(p.getChild(k)); }
            }

            private List<ModelPart> all(String k) { return many.getOrDefault(k, List.of()); }

            @Override
            public void setupAnim(State s) {
                super.setupAnim(s);
                hull.y += s.bob; // la caisse bouge, les roues restent au sol
                for (ModelPart p : all("wheel")) { p.xRot = s.wheel; p.y -= s.bob; }
                for (ModelPart p : all("steer")) { p.xRot = s.wheel; p.yRot = s.steer * Mth.DEG_TO_RAD; p.y -= s.bob; }
                for (ModelPart p : all("prop")) p.zRot = s.prop;
                for (ModelPart p : all("rotor")) p.yRot = s.prop;
                for (ModelPart p : all("tail")) p.xRot = s.prop * 1.7f;
                for (ModelPart p : all("tilt")) p.xRot = s.tilt;
                for (ModelPart p : all("radar")) p.yRot = s.ageInTicks * 0.09f;
                for (ModelPart p : all("door0")) p.yRot = s.door;
                for (ModelPart p : all("door1")) p.yRot = -s.door;
                for (ModelPart p : all("ramp")) p.xRot = s.ramp * (p.z < 0 ? 1.45f : -1.35f);
                float links = Mth.positiveModulo(s.wheel * 5.6f, 5); // un maillon tous les 5 pixels
                if (one.containsKey("treadT")) { one.get("treadT").z += links; one.get("treadB").z -= links; one.get("treadT").y -= s.bob; one.get("treadB").y -= s.bob; }
                if (one.containsKey("turret")) { one.get("turret").yRot = s.turret * Mth.DEG_TO_RAD; one.get("gun").xRot = s.gun * Mth.DEG_TO_RAD; one.get("gun").z += s.kick * 5; }
                if (one.containsKey("rudder")) one.get("rudder").yRot = -s.steer * Mth.DEG_TO_RAD;
            }
        }

        static final class Draw extends EntityRenderer<Vehicle, State> {
            private final Spec spec;
            Draw(EntityRendererProvider.Context c, Spec s) {
                super(c);
                spec = s;
                RIGS.remove(s); // les ressources viennent d'etre rechargees
                shadowRadius = s.w * 0.5f;
            }

            @Override public State createRenderState() { return new State(); }
            @Override protected AABB getBoundingBoxForCulling(Vehicle v) { return v.getBoundingBox().inflate(7, 4, 7); } // les ailes depassent de la boite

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
                s.lean = Mth.lerp(t, v.leanO, v.lean);
                s.roll = Mth.lerp(t, v.rollO, v.roll);
                s.bob = Mth.lerp(t, v.bobO, v.bob);
                s.kick = Mth.lerp(t, v.kickO, v.kick);
                s.door = Mth.lerp(t, v.doorO, v.door);
                s.ramp = Mth.lerp(t, v.rampO, v.ramp);
                s.tilt = Mth.lerp(t, v.tiltO, v.tilt);
                s.wreck = v.wreck();
                Minecraft m = Minecraft.getInstance();
                s.inside = m.options.getCameraType().isFirstPerson() && m.player != null && m.player.getVehicle() == v;
                s.lit = !s.wreck && v.fuel() > 0 && !v.getPassengers().isEmpty();
                s.lamps = v.lights();
                s.paint = v.paint();
            }

            @Override
            public void submit(State s, PoseStack pose, SubmitNodeCollector out, CameraRenderState camera) {
                pose.pushPose();
                pose.mulPose(Axis.YP.rotationDegrees(180 - s.yaw));
                pose.mulPose(Axis.XP.rotationDegrees(-s.pitch + s.lean));
                pose.mulPose(Axis.ZP.rotationDegrees(-s.bank - s.roll));
                if (s.hurt > 0) pose.mulPose(Axis.XP.rotationDegrees(Mth.sin(s.hurt) * s.hurt * s.damage / 60 * s.dir));
                pose.scale(-1, -1, 1);
                pose.translate(0, -1.501, 0);
                Rig r = rig(spec);
                Identifier texture = id("textures/entities/engins_" + (s.paint.isEmpty() ? r.paint : s.paint) + ".png");
                r.model.setupAnim(s);
                bone(r, r.hull, s, pose, out, RenderTypes.entityCutout(texture), RenderTypes.eyes(texture), s.distanceToCameraSq < 1600 ? 1 : s.distanceToCameraSq < 6400 ? 0.55f : 0.3f);
                pose.popPose();
                super.submit(s, pose, out, camera);
            }

            /** Un os et ce qui y pend. Une epave est noircie ; de loin (share), seules les grosses pieces sont dessinees. */
            private static void bone(Rig r, Bone b, State s, PoseStack pose, SubmitNodeCollector out, RenderType solid, RenderType shine, float share) {
                pose.pushPose();
                b.part.translateAndRotate(pose);
                for (String glass : s.inside ? new String[]{""} : new String[]{"", "glass_"}) for (String k : new String[]{"", "glow_", "lamp_"}) {
                    float[] mesh = r.meshes.get(glass + k + b.name);
                    MeshFile.draw(mesh, share, solid, pose, out, s.lightCoords, OverlayTexture.NO_OVERLAY, s.wreck ? 0xFF46403A : -1);
                    if (k.equals("glow_") && s.lit || k.equals("lamp_") && s.lamps) MeshFile.draw(mesh, share, shine, pose, out, s.lightCoords, OverlayTexture.NO_OVERLAY, -1);
                }
                for (Bone c : b.kids) bone(r, c, s, pose, out, solid, shine, share);
                pose.popPose();
            }
        }

        /** Ronronnement du moteur : un seul son par vehicule, en boucle, plus aigu quand il va vite. */
        static final class Engine extends AbstractTickableSoundInstance {
            private final Vehicle v;
            Engine(Vehicle v) { super(sound(v.spec), SoundSource.NEUTRAL, SoundInstance.createUnseededRandom()); this.v = v; looping = true; delay = 0; volume = 0; x = v.getX(); y = v.getY(); z = v.getZ(); }
            /** Un bruit par famille : chenilles, reacteur, rotor, voilure, le reste. */
            private static SoundEvent sound(Spec s) { return s.x.motor == Motor.FISSION ? SoundEvents.BEACON_AMBIENT : s.kind == Kind.TRACKED || s.kind == Kind.HOVER ? SoundEvents.MINECART_INSIDE : SoundEvents.MINECART_RIDING; }
            private int beat;
            @Override public boolean canStartSilent() { return true; }
            @Override
            public void tick() {
                if (v.isRemoved()) { stop(); return; }
                x = v.getX(); y = v.getY(); z = v.getZ();
                float k = (float) Math.min(1, v.kmh() / 72 / v.spec.speed);
                boolean on = v.getControllingPassenger() != null && v.fuel() > 0;
                volume = Mth.lerp(0.2f, volume, on ? (0.35f + 0.45f * k) * (v.spec.x.motor == Motor.DIESEL ? 1.25f : 1) : 0);
                if (v.spec.kind == Kind.HELI && on && ++beat % (k > 0.5f ? 4 : 5) == 0) v.level().playLocalSound(x, y, z, SoundEvents.ENDER_DRAGON_FLAP, SoundSource.NEUTRAL, 0.55f + 0.25f * k, 1.5f + 0.25f * k, false); // battement des pales
                pitch = Mth.lerp(0.15f, pitch, (v.spec.flies() ? 0.9f : v.spec.kind == Kind.TRACKED ? 0.55f : v.spec.x.motor == Motor.DIESEL ? 0.55f : 0.65f) + 0.6f * k);
            }
        }
    }
}
