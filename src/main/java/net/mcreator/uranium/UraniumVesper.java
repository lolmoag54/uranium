package net.mcreator.uranium;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.mcreator.uranium.entity.VesperEntity;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Vesper, the Silent Dose (2026-12-23, demande de Paul : « que tu fasses un boss pour le polonium », choix : assassin empoisonneur,
 * entre Orlogar et Rufus). Code personnalise verrouille. L'element MCreator Vesper garde le modele, la texture, les PV et les
 * animations ; ici, seulement le combat. Moteur commun : UraniumBosses.
 *
 * Idee : le polonium est un poison qu'on ne voit pas venir. Elle porte un masque de medecin de la peste, et ses fioles brillent.
 * Regle du combat : la DOSE. Chaque coup et chaque nuage font monter une jauge au-dessus de la barre d'objets. Pleine : gros degats.
 * Un antidote (cercle vert) apparait regulierement dans la salle : marcher dessus fait redescendre la jauge.
 * Phase 1 violette, phase 2 rose a 50 % de vie (elle boit son propre poison).
 *
 * Quand elle disparait, son corps est invisible mais ses yeux, ses lames et ses fioles brillent encore : on peut la suivre.
 *
 * Donnee « attack » = numero ci-dessous, une animation MCreator par numero.
 * Test en jeu : /data merge entity @e[type=uranium:vesper,limit=1] {Dataattack:5}
 * Reglages : DMG_*, DOSE_* ici, PV et vitesse dans l'element MCreator.
 * La table Blade (lame droite) vient des animations attack_flurry, attack_dashes, attack_vanish et attack_waltz.
 */
@EventBusSubscriber(modid = UraniumBosses.MODID)
final class UraniumVesper extends UraniumBosses.Fight {
    static final int FLURRY = 1, DASHES = 2, FAN = 3, VIALS = 4, VANISH = 5, WALTZ = 6, DOUBLES = 7, FINALE = 8, STEP = 9, PHASE = 10, STAGGER = 11, INTRO = 12, DEATH = 13;
    static final int VIOLET = 0xB47CFF, ROSE = 0xFF4F98, PALE = 0xF6ECFF, GOLD = 0xFFD44A, WARN = 0xFF4A2A, CURE = 0x5DFFA0;
    static final float DMG_CUT = 9, DMG_CROSS = 15, DMG_DASH = 14, DMG_KNIFE = 9, DMG_STAB = 23, DMG_WALTZ = 9, DMG_FINALE = 15, DMG_FALL = 30, DMG_RING = 9, DMG_CLOUD = 2, DMG_OVERDOSE = 20;
    static final float DOSE_CUT = 9, DOSE_BIG = 18, DOSE_CLOUD = 3.2f, DOSE_CURE = 70;
    static final String KEY = "masked_invitation", NEEDLE = "vesper_needle", CHARM = "antidote_charm";

    static final class Blade {
        static final short[] FLURRY = { 27, 108, 167, 128, 145, 202, 27, 114, 171, 127, 152, 206, 26, 128, 181, 123, 171, 220, 23, 144, 200, 115, 193, 243, 17, 157, 226, 106, 209, 272, 13, 162, 253, 100, 216, 301, 13, 160, 275, 99, 215, 323, 15, 155, 289, 101, 212, 336, 17, 153, 294, 103, 210, 340, 22, 154, 291, 109, 209, 337, 64, 153, 272, 159, 197, 314, 162, 68, 222, 273, 57, 240, 22, -152, 209, -10, -260, 201, 59, -119, 244, 30, -161, 345, 60, -108, 252, 22, -127, 356, 65, -106, 250, 27, -130, 353, 97, -86, 234, 69, -141, 328, 134, 25, 199, 190, -58, 252, -88, 103, 203, -41, 202, 178, 3, 158, 278, 86, 224, 318, 17, 153, 294, 103, 210, 340, 22, 154, 291, 109, 209, 337, 64, 153, 272, 159, 197, 314, 162, 68, 222, 273, 57, 240, 22, -152, 209, -10, -260, 201, 59, -119, 244, 30, -161, 345, 60, -108, 252, 22, -127, 356, 65, -106, 250, 27, -130, 353, 97, -86, 234, 69, -141, 328, 134, 25, 199, 190, -58, 252, -88, 103, 203, -41, 202, 178, -51, 130, 205, 29, 209, 200, 48, 130, 243, 150, 122, 289, 85, 33, 317, 102, -57, 383, 8, -41, 350, -70, -118, 377, -40, -50, 347, -142, -100, 347, -35, -49, 349, -135, -100, 356, 6, -40, 359, -78, -97, 409, 115, -25, 317, 131, -76, 416, 123, -66, 140, 193, -145, 102, 123, -66, 140, 193, -145, 102, 123, -66, 140, 193, -145, 102, 123, -66, 140, 193, -145, 102, 123, -66, 140, 193, -145, 102, 123, -66, 140, 193, -145, 102, 123, -61, 138, 196, -137, 99, 122, -47, 133, 204, -114, 94, 119, -24, 127, 212, -77, 92, 113, 5, 125, 216, -30, 95, 101, 36, 127, 212, 22, 108, 84, 64, 134, 197, 70, 129, 64, 86, 145, 175, 106, 154, 46, 100, 156, 152, 130, 178, 32, 106, 164, 135, 141, 196, 27, 108, 167, 128, 145, 202 };
        static final short[] DASHES = { 27, 108, 167, 128, 145, 202, 24, 108, 164, 126, 147, 194, 17, 107, 157, 120, 151, 171, 5, 105, 147, 105, 157, 139, -11, 101, 139, 79, 159, 104, -29, 96, 134, 42, 158, 72, -47, 89, 135, -2, 151, 52, -63, 82, 140, -48, 139, 44, -75, 75, 149, -88, 126, 50, -82, 69, 159, -118, 114, 62, -85, 65, 166, -135, 106, 73, -86, 64, 169, -141, 102, 78, -86, 64, 169, -141, 102, 78, -84, 68, 177, -152, 104, 95, -19, 97, 243, -116, 149, 267, -19, 97, 243, -116, 149, 267, -19, 97, 243, -116, 149, 267, -19, 97, 243, -116, 149, 267, 28, -75, 74, -14, -153, 4, 5, -111, 107, -51, -198, 62, 25, -95, 90, -17, -182, 31, 59, -40, 68, 67, -132, 3, 53, 45, 75, 115, -19, 5, -14, 95, 108, 25, 105, 2, -73, 81, 151, -114, 120, 54, -86, 64, 169, -141, 102, 78, -86, 64, 169, -141, 102, 78, -86, 64, 169, -141, 102, 78, -86, 64, 169, -141, 102, 78, -84, 68, 177, -152, 104, 95, -19, 97, 243, -116, 149, 267, -19, 97, 243, -116, 149, 267, -19, 97, 243, -116, 149, 267, -19, 97, 243, -116, 149, 267, 28, -75, 74, -14, -153, 4, 5, -111, 107, -51, -198, 62, 25, -95, 90, -17, -182, 31, 59, -40, 68, 67, -132, 3, 53, 45, 75, 115, -19, 5, -14, 95, 108, 25, 105, 2, -73, 81, 151, -114, 120, 54, -86, 64, 169, -141, 102, 78, -86, 64, 169, -141, 102, 78, -86, 64, 169, -141, 102, 78, -86, 64, 169, -141, 102, 78, -84, 68, 177, -152, 104, 95, -19, 97, 243, -116, 149, 267, -19, 97, 243, -116, 149, 267, -19, 97, 243, -116, 149, 267, -19, 97, 243, -116, 149, 267, 28, -75, 74, -14, -153, 4, 5, -111, 107, -51, -198, 62, 9, -111, 106, -44, -199, 61, 19, -108, 105, -24, -202, 58, 35, -103, 102, 8, -202, 56, 55, -92, 101, 49, -195, 55, 75, -75, 101, 94, -178, 58, 92, -52, 104, 138, -148, 65, 104, -23, 109, 174, -106, 78, 108, 8, 117, 198, -55, 95, 102, 39, 126, 207, -3, 115, 90, 64, 136, 201, 45, 136, 73, 84, 146, 186, 84, 157, 56, 97, 155, 166, 113, 175, 41, 104, 161, 147, 131, 190, 31, 107, 166, 133, 141, 199, 27, 108, 167, 128, 145, 202 };
        static final short[] VANISH = { 27, 108, 167, 128, 145, 202, 36, 104, 164, 139, 136, 198, 58, 91, 157, 164, 110, 190, 84, 66, 149, 192, 70, 183, 108, 34, 146, 214, 26, 183, 125, 1, 148, 229, -11, 191, 137, -24, 155, 240, -34, 201, 145, -38, 161, 248, -44, 207, 148, -43, 163, 251, -47, 209, 151, -32, 163, 254, -28, 209, 147, 49, 161, 233, 104, 208, -28, 152, 157, -71, 245, 204, -26, -152, 150, -18, -255, 196, -148, 43, 138, -251, 47, 184, -146, 22, 129, -252, 20, 168, -140, 1, 120, -248, -7, 151, -130, -18, 112, -240, -35, 134, -117, -36, 104, -227, -62, 116, -101, -51, 97, -208, -87, 98, -83, -62, 91, -185, -110, 81, -63, -70, 86, -157, -128, 64, -41, -74, 81, -126, -141, 49, -19, -73, 78, -92, -147, 34, 1, -67, 76, -58, -147, 21, 20, -58, 75, -24, -139, 10, 36, -45, 76, 8, -129, 6, 49, -29, 79, 37, -113, 4, 57, -13, 83, 62, -96, 8, 61, 7, 87, 80, -66, 3, 60, 27, 92, 92, -38, 5, 54, 46, 98, 95, -3, 5, 43, 64, 104, 86, 36, 3, 25, 81, 111, 50, 87, 1, 7, 91, 119, 25, 111, 10, -12, 95, 129, -6, 127, 21, -33, 95, 139, -40, 135, 33, -53, 89, 149, -76, 133, 47, -71, 78, 159, -110, 122, 62, -86, 64, 169, -141, 102, 78, -86, 64, 168, -141, 102, 77, -86, 64, 167, -141, 102, 76, -86, 64, 166, -141, 102, 75, -86, 64, 165, -141, 102, 74, -86, 64, 164, -141, 102, 73, -86, 64, 163, -141, 102, 72, -80, 71, 151, -127, 113, 57, 9, 107, 89, 63, 154, 2, 230, -8, 173, 340, -25, 153, 230, -8, 173, 340, -25, 153, 230, -8, 173, 340, -25, 153, 230, -8, 173, 340, -25, 153, 230, -8, 173, 340, -25, 153, 230, -8, 173, 340, -25, 153, 230, -8, 173, 340, -25, 153, 228, -3, 172, 339, -18, 154, 223, 11, 171, 335, -1, 157, 213, 31, 168, 326, 25, 161, 197, 54, 166, 309, 54, 166, 173, 76, 163, 285, 84, 172, 143, 94, 161, 253, 109, 178, 110, 106, 161, 218, 128, 184, 78, 111, 162, 184, 139, 191, 51, 112, 164, 155, 144, 196, 33, 110, 166, 135, 145, 200, 27, 108, 167, 128, 145, 202 };
        static final short[] WALTZ = { 27, 108, 167, 128, 145, 202, 28, 113, 170, 129, 149, 205, 31, 123, 179, 132, 160, 214, 34, 136, 194, 134, 175, 229, 35, 147, 217, 135, 189, 250, 36, 151, 242, 134, 198, 274, 37, 149, 266, 132, 201, 297, 38, 142, 284, 130, 200, 314, 40, 136, 294, 129, 198, 325, 40, 133, 298, 129, 197, 328, 97, 101, 296, 204, 117, 327, 132, 46, 294, 235, 11, 325, 139, -19, 292, 214, -97, 324, 115, -80, 289, 146, -184, 323, 66, -124, 287, 47, -230, 321, 2, -141, 285, -63, -226, 320, -65, -125, 288, -163, -169, 321, -116, -78, 291, -224, -71, 323, -139, -14, 293, -231, 43, 324, -128, 54, 296, -183, 148, 325, -86, 108, 298, -91, 217, 325, -24, 135, 301, 23, 235, 326, 39, 132, 298, 126, 199, 325, 94, 102, 296, 202, 121, 325, 130, 49, 293, 234, 18, 324, 139, -14, 291, 217, -89, 323, 119, -75, 288, 154, -177, 321, 73, -121, 285, 58, -227, 320, 6, -140, 288, -57, -228, 321, -61, -126, 291, -158, -174, 323, -113, -81, 293, -222, -78, 324, -138, -17, 296, -233, 37, 325, -129, 50, 298, -188, 143, 325, -88, 105, 301, -97, 215, 326, -32, 134, 298, 9, 235, 325, 31, 135, 296, 114, 206, 325, 88, 108, 293, 194, 133, 324, 128, 57, 291, 233, 32, 323, 140, -6, 288, 222, -76, 321, 123, -68, 285, 164, -168, 320, 76, -118, 288, 65, -226, 321, 10, -139, 291, -50, -230, 323, -57, -127, 293, -153, -178, 324, -111, -84, 296, -220, -85, 325, -137, -21, 298, -234, 30, 325, -129, 47, 301, -192, 137, 326, -95, 100, 298, -110, 209, 325, -41, 132, 296, -4, 235, 325, 23, 137, 293, 102, 212, 324, 82, 113, 291, 186, 144, 323, 125, 65, 288, 230, 45, 321, 141, 2, 285, 226, -63, 320, 125, -65, 288, 169, -163, 321, 78, -116, 291, 71, -224, 323, 14, -139, 293, -43, -231, 324, -54, -128, 296, -148, -183, 325, -108, -86, 298, -217, -91, 325, -135, -24, 301, -235, 23, 326, -132, 39, 298, -199, 126, 325, -102, 94, 296, -121, 202, 325, -49, 130, 293, -18, 234, 324, 14, 139, 291, 89, 217, 323, 75, 119, 288, 177, 154, 321, 121, 73, 285, 227, 58, 320, 140, 6, 288, 228, -57, 321, 126, -61, 291, 174, -158, 323, 81, -113, 293, 78, -222, 324, 17, -138, 296, -37, -233, 325, -50, -129, 298, -143, -188, 325, -105, -88, 301, -215, -97, 326, -134, -32, 298, -235, 9, 325, -135, 31, 296, -206, 114, 325, -108, 88, 293, -133, 194, 324, -57, 128, 291, -32, 233, 323, 6, 140, 288, 76, 222, 321, 68, 123, 285, 168, 164, 320, 108, 100, 224, 215, 88, 257, 120, 65, 188, 215, 25, 234, 119, 39, 170, 203, -9, 228, 116, 23, 162, 194, -24, 228, 113, 16, 159, 189, -31, 229, 112, 13, 158, 187, -33, 229, 112, 12, 158, 186, -33, 229, 111, 16, 157, 187, -29, 228, 109, 26, 157, 189, -16, 224, 104, 40, 157, 191, 4, 219, 96, 57, 157, 189, 29, 214, 84, 73, 158, 183, 58, 209, 69, 87, 160, 172, 86, 206, 54, 98, 163, 158, 110, 204, 40, 104, 165, 144, 129, 203, 31, 107, 167, 133, 140, 202, 27, 108, 167, 128, 145, 202 };
    }

    static short[] table(int atk) { return atk == FLURRY ? Blade.FLURRY : atk == DASHES ? Blade.DASHES : atk == VANISH ? Blade.VANISH : atk == WALTZ ? Blade.WALTZ : null; }

    int finaleCd = 300, doublesCd = 160, cureIn = 200, chain;
    float lockYaw;
    Vec3 dive, spot;
    final List<Cloud> clouds = new ArrayList<>();
    final List<Knife> knives = new ArrayList<>();
    final List<Cure> cures = new ArrayList<>();
    final List<Mob> doubles = new ArrayList<>();

    UraniumVesper(Mob m) { super(m); }

    @Override int introId() { return INTRO; }
    @Override int phaseId() { return PHASE; }
    @Override int staggerId() { return STAGGER; }
    @Override int deathId() { return DEATH; }
    @Override boolean untouchable() { return atk == INTRO || atk == PHASE || atk == DEATH || atk == FINALE && t > 26 && t < 138; }
    @Override int color() { return UraniumFury.hue(this); }
    @Override float poiseFactor() { return atk == VANISH && t < 47 ? 2.4f : 1; } // la surprendre pendant qu'elle est invisible

    @Override float incoming(float amount, Entity src) {
        float eff = super.incoming(amount, src);
        return atk == FINALE && t > 154 ? eff * 1.5f : eff; // apres le dernier bal, elle est a bout de souffle
    }

    @Override int length(int a) {
        return switch (a) {
            case FLURRY -> 54;
            case DASHES -> 66;
            case FAN -> 44;
            case VIALS, DOUBLES -> 46;
            case VANISH -> 64;
            case WALTZ -> 92;
            case FINALE -> 200;
            case STEP -> 12;
            case PHASE -> 100;
            case STAGGER, INTRO -> 80;
            default -> 120;
        };
    }

    // ================================================================== boucle
    @Override void set(int a) {
        super.set(a);
        ghost(false);
    }

    void ghost(boolean on) { if (b.isInvisible() != on) b.setInvisible(on); }

    @Override void tick() {
        finaleCd--;
        doublesCd--;
        super.tick();
        tickClouds();
        tickKnives();
        if (UraniumBosses.poise(b) < 0) { if (b.isRemoved()) clear(); return; }
        tickCures();
        doubles.removeIf(Entity::isRemoved);
        if (b.isRemoved()) { clear(); if (l != null) for (ServerPlayer p : l.players()) if (p.distanceToSqr(b) < 80 * 80) dose(p, -999); return; }
        if (t % 4 == 0 && atk != DEATH) UraniumBosses.parts(l, UraniumBosses.dust(color(), 0.9f), pos().add(0, 1.2, 0), 2, 0.35, 0.01);
        if (two && t % 7 == 0) UraniumBosses.parts(l, ParticleTypes.CHERRY_LEAVES, pos().add(0, 2.6, 0), 2, 0.8, 0.01);
    }

    void clear() {
        for (Knife k : knives) k.e.discard();
        knives.clear();
        for (Cure c : cures) c.end();
        cures.clear();
        clouds.clear();
        for (Mob m : doubles) m.discard();
        doubles.clear();
    }

    @Override void prowl() {
        if (chain != 0 && t >= 3 && target != null) {
            int c = chain;
            chain = 0;
            start(c);
            return;
        }
        super.prowl();
        if (atk == 0 && target != null && dist() < 2.2 && rnd.nextInt(26) == 0) start(STEP);
    }

    @Override void choose(double d) {
        if (two && finaleCd <= 0 && d < 24) {
            finaleCd = 1100;
            start(FINALE);
            return;
        }
        // elle punit celui qui se soigne
        if (target.isUsingItem() && target.getUseItem().has(net.minecraft.core.component.DataComponents.FOOD) && d > 3) { start(DASHES); return; }
        int dup = two && doublesCd <= 0 ? 4 : 0;
        if (d < 5) start(pick(FLURRY, 6, WALTZ, 2, VANISH, 2, STEP, 2, VIALS, 1, DOUBLES, dup));
        else if (d < 11) start(pick(DASHES, 5, FAN, 3, VIALS, 3, VANISH, 3, WALTZ, 3, DOUBLES, dup));
        else if (d < 30) start(pick(DASHES, 4, FAN, 4, VANISH, 4, VIALS, 3, DOUBLES, dup));
        else cooldown = 8;
    }

    @Override void run() {
        switch (atk) {
            case INTRO -> intro();
            case FLURRY -> flurry();
            case DASHES -> dashes();
            case FAN -> fan();
            case VIALS -> vials();
            case VANISH -> vanish();
            case WALTZ -> waltz();
            case DOUBLES -> doubles();
            case FINALE -> finale();
            case STEP -> sidestep();
            case PHASE -> phaseTwo();
            case STAGGER -> {
                if (t == 1) { chain = 0; if (UraniumBosses.poise(b) >= 0) cureIn = Math.min(cureIn, 20); }
                if (t % 7 == 0) UraniumBosses.parts(l, UraniumBosses.dust(color(), 1.6f), pos().add(0, 1.4, 0), 8, 0.5, 0.05);
                if (t % 18 == 0) UraniumBosses.sound(l, pos(), "block.glass.break", 1.2f, 1.4f);
            }
            case DEATH -> finish();
        }
    }

    // ================================================================== outils
    Vec3 floor(Vec3 p) { return new Vec3(p.x, UraniumBosses.ground(l, p.x, p.y, p.z), p.z); }

    void swish(float pitch) {
        UraniumBosses.sound(l, pos(), "entity.player.attack.sweep", 1.8f, pitch);
        UraniumBosses.sound(l, pos(), "item.trident.throw", 0.8f, pitch * 1.3f);
    }

    void smoke(Vec3 p) {
        UraniumBosses.parts(l, ParticleTypes.LARGE_SMOKE, p.add(0, 1.4, 0), 24, 0.5, 0.03);
        UraniumBosses.parts(l, UraniumBosses.dust(color(), 2), p.add(0, 1.4, 0), 16, 0.5, 0.05);
        UraniumBosses.sound(l, p, "entity.illusioner.mirror_move", 2, 0.8f);
    }

    /** Un coup de lame : blesse et fait monter la dose. */
    boolean cut(LivingEntity e, float dmg, float tox, Vec3 push) {
        if (!UraniumBosses.hurt(l, b, e, dmg, push, 6)) return false;
        if (e instanceof ServerPlayer p) dose(p, UraniumBosses.poise(b) < 0 ? tox * 0.6f : two ? tox * 1.25f : tox);
        UraniumBosses.parts(l, UraniumBosses.dust(color(), 1.4f), e.position().add(0, e.getBbHeight() * 0.6, 0), 12, 0.3, 0.05);
        return true;
    }

    /** Arc devant elle. */
    void arc(double r, double half, float dmg, float tox, double push) {
        Vec3 c = pos(), f = UraniumBosses.dir(yaw());
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, b.getBoundingBox().inflate(r + 1, 1.5, r + 1))) {
            if (!UraniumBosses.valid(e) || hit.contains(e)) continue;
            Vec3 v = e.position().subtract(c).multiply(1, 0, 1);
            double len = v.length();
            if (len > r + e.getBbWidth() / 2 || len > 0.9 && v.dot(f) / len < Math.cos(Math.toRadians(half))) continue;
            hit.add(e);
            if (cut(e, dmg, tox, new Vec3(f.x * push, 0.12, f.z * push))) UraniumBosses.sound(l, e.position(), "entity.player.attack.crit", 1, 1.3f);
        }
    }

    /** Tout ce que le trajet p-q traverse. */
    void slice(Vec3 p, Vec3 q, double w, float dmg, float tox) {
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(p, q).inflate(w + 0.5, 2.6, w + 0.5))) {
            if (!UraniumBosses.valid(e) || hit.contains(e)) continue;
            if (e.getBoundingBox().inflate(w, 1, w).clip(p.add(0, 1, 0), q.add(0, 1, 0)).isEmpty() && !e.getBoundingBox().inflate(w, 1, w).contains(q.add(0, 1, 0))) continue;
            hit.add(e);
            Vec3 d = q.subtract(p).multiply(1, 0, 1).normalize();
            if (cut(e, dmg, tox, new Vec3(d.x * 0.5, 0.3, d.z * 0.5))) UraniumBosses.sound(l, e.position(), "entity.player.attack.crit", 1.4f, 0.9f);
        }
    }

    boolean fits(Vec3 q) { return l.noCollision(b, b.getBoundingBox().move(q.subtract(pos())).deflate(0.05).move(0, 0.08, 0)); }

    void warp(Vec3 q) {
        b.teleportTo(q.x, q.y, q.z);
        b.setDeltaMovement(Vec3.ZERO);
        b.fallDistance = 0;
    }

    // ================================================================== 12 : entree
    void intro() {
        speak(3, 8, 3, true);
        if (t < 30) face(20);
        if (t == 2) { smoke(pos()); UraniumBosses.sound(l, pos(), "block.beacon.deactivate", 2, 1.6f); }
        if (t == 14) UraniumBosses.sound(l, pos(), "item.armor.equip_leather", 3, 0.6f);
        if (t == 34) UraniumBosses.sound(l, pos(), "item.trident.return", 2, 1.7f);
        if (t == 40) {
            UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), 23, 0, 0, 90, VIOLET);
            UraniumBosses.fx(l, UraniumBosses.RING, pos(), 1, 16, 1.2, 22, VIOLET);
            UraniumBosses.fx(l, UraniumBosses.RAYS, pos().add(0, 2, 0), 6, 0, 0, 30, VIOLET);
            UraniumBosses.fx(l, UraniumBosses.BLACKOUT, pos(), 0.35, 0, 0, 24, 0x0A0412);
            swish(1.4f);
            swish(0.9f);
            UraniumBosses.sound(l, pos(), "entity.vex.charge", 3, 0.5f);
            UraniumBosses.sound(l, pos(), "block.glass.break", 2, 0.6f);
            shake(0.5, 16);
        }
    }

    // ================================================================== 1 : rafale
    void flurry() {
        if (t < 8) face(18);
        int[] at = {10, 16, 22, 28};
        for (int i = 0; i < 4; i++) {
            if (t == at[i]) swish(1.1f + i * 0.08f);
            if (t >= at[i] && t <= at[i] + 2) { window(i + 1); step(dist() > 2 ? 0.42 : 0.05); arc(3.4, 75, DMG_CUT, DOSE_CUT, 0.2); }
            else if (t > at[i] + 2 && t < at[i] + 6) face(14);
        }
        if (t == 33) { UraniumBosses.fx(l, UraniumBosses.RAYS, UraniumBosses.local(pos(), yaw(), 0.4, 0, 3.2), 1.2, 0, 0, 5, PALE); UraniumBosses.sound(l, pos(), "block.note_block.chime", 3, 1.6f); }
        if (t > 31 && t < 36) face(10);
        if (t >= 36 && t <= 39) { window(9); step(dist() > 2 ? 0.75 : 0.1); if (t >= 37) arc(4, 65, DMG_CROSS, DOSE_BIG, 0.8); }
        if (t == 38) {
            swish(0.7f);
            Vec3 c = UraniumBosses.local(pos(), yaw(), 2.4, 0, 1.3);
            UraniumBosses.fx(l, UraniumBosses.RAYS, c, 2.4, 0, 0, 7, color());
            UraniumBosses.fx(l, UraniumBosses.RING, floor(c), 0.4, 3.4, 0.7, 7, color());
            shake(0.4, 6);
            if (two) cloud(floor(c), 2.2, 70);
        }
        if (t == 48 && two && rnd.nextInt(100) < 45) { end(3); chain = rnd.nextBoolean() ? STEP : VANISH; }
    }

    // ================================================================== 2 : trois traversees
    void dashes() {
        for (int i = 0; i < 3; i++) {
            int s = 11 + i * 16;
            if (t > s - 9 && t < s - 1) face(i == 0 ? 20 : 40);
            if (t == s - 5) {
                aimDive(i);
                Vec3 d = dive.subtract(pos());
                lockYaw = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
                UraniumBosses.fx(l, UraniumBosses.LINE, floor(pos()), lockYaw, d.horizontalDistance(), 1.0, 7, two ? ROSE : WARN);
                UraniumBosses.sound(l, pos(), "block.note_block.chime", 2.5f, 1.2f + i * 0.2f);
            }
            if (t >= s - 1 && t <= s + 6) b.setYRot(lockYaw);
            if (t == s + 2) { from = pos(); swish(1.5f); UraniumBosses.sound(l, pos(), "entity.breeze.shoot", 2, 1.5f); }
            if (t >= s + 2 && t <= s + 5 && dive != null) {
                window(20 + i);
                double k = (t - s - 1) / 4.0;
                Vec3 was = pos(), q = floor(from.lerp(dive, k));
                warp(q);
                slice(was, q, 0.55, DMG_DASH, DOSE_CUT + 3);
                UraniumBosses.fx(l, UraniumBosses.BEAM, was.add(0, 1.2, 0), q.x - was.x, q.y - was.y, q.z - was.z, 10 << 8 | 7, color());
                UraniumBosses.parts(l, UraniumBosses.dust(color(), 1.5f), q.add(0, 1.2, 0), 10, 0.4, 0.02);
                if (two && t == s + 4) cloud(floor(from.lerp(dive, 0.5)), 1.8, 60);
            }
        }
    }

    /** Derriere la cible, dans l'axe, sans entrer dans un mur. */
    void aimDive(int i) {
        Vec3 o = pos(), g = (target == null ? o.add(UraniumBosses.dir(yaw()).scale(8)) : target.position().add(target.getDeltaMovement().multiply(4, 0, 4))).subtract(o).multiply(1, 0, 1);
        double d = Math.max(0.5, g.length()), len = Math.min(17, d + 4.5);
        g = g.scale(1 / d);
        for (; len > 1.5; len -= 0.7) {
            Vec3 q = floor(o.add(g.scale(len)));
            if (Math.abs(q.y - o.y) < 2.5 && fits(q) && inside(q, 25)) { dive = q; return; }
        }
        dive = o;
    }

    boolean inside(Vec3 q, double r) { return !UraniumArenas.in(l) || q.subtract(UraniumArenas.nearest(q)).horizontalDistance() < r; }

    // ================================================================== 3 : eventail de couteaux
    static final class Knife {
        Entity e;
        Vec3 p, v;
        int age;
    }

    void fan() {
        if (t < 13 || t > 17 && t < 25) face(16);
        for (int w = 0; w < 2; w++) {
            int at = 14 + w * 12, n = two ? 9 : 7;
            double gap = two ? 11 : 13, off = w == 0 ? 0 : gap / 2; // la deuxieme vole passe entre les trous de la premiere
            if (t == at - 6) for (int i = 0; i < n; i++) UraniumBosses.fx(l, UraniumBosses.LINE, floor(pos()), yaw() + (i - (n - 1) / 2.0) * gap + off, 15, 0.32, 7, two ? ROSE : WARN);
            if (t == at - 6) lockYaw = yaw();
            if (t > at - 6 && t <= at) b.setYRot(lockYaw);
            if (t != at) continue;
            window(30 + w);
            swish(1.7f);
            UraniumBosses.sound(l, pos(), "entity.arrow.shoot", 2, 1.4f);
            for (int i = 0; i < n; i++) {
                Knife k = new Knife();
                k.v = UraniumBosses.dir((float) (lockYaw + (i - (n - 1) / 2.0) * gap + off)).scale(1.15);
                k.p = pos().add(0, 1.25, 0).add(k.v.scale(0.7));
                k.e = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED);
                if (k.e == null) return;
                place(k, 0);
                l.addFreshEntity(k.e);
                knives.add(k);
            }
        }
    }

    void place(Knife k, int interp) {
        UraniumBosses.slide = interp;
        UraniumBosses.middle = true;
        UraniumBosses.display(l, k.e, k.p, (two ? Blocks.PINK_STAINED_GLASS : Blocks.AMETHYST_BLOCK).defaultBlockState(), 0.09, 0.2, 0.95, 0, Math.atan2(k.v.x, k.v.z), 0, interp, true);
        UraniumBosses.middle = false;
        UraniumBosses.slide = 0;
    }

    void tickKnives() {
        for (Iterator<Knife> it = knives.iterator(); it.hasNext(); ) {
            Knife k = it.next();
            Vec3 q = k.p.add(k.v);
            if (++k.age > 20 || l.clip(new net.minecraft.world.level.ClipContext(k.p, q, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, b)).getType() != net.minecraft.world.phys.HitResult.Type.MISS) {
                UraniumBosses.parts(l, UraniumBosses.dust(color(), 1.2f), k.p, 5, 0.1, 0.02);
                k.e.discard();
                it.remove();
                continue;
            }
            LivingEntity got = null;
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(k.p, q).inflate(0.6))) if (UraniumBosses.valid(e) && !e.getBoundingBox().inflate(0.3).clip(k.p, q).isEmpty()) { got = e; break; }
            k.p = q;
            if (got != null) {
                if (atk == 14 || atk != FAN || !hit.contains(got)) { hit.add(got); cut(got, DMG_KNIFE, DOSE_CUT, k.v.scale(0.25).add(0, 0.12, 0)); }
                k.e.discard();
                it.remove();
                continue;
            }
            place(k, 1);
        }
    }

    // ================================================================== 4 : fioles et nuages
    static final class Cloud {
        Vec3 c;
        double r;
        int age, life;
    }

    void cloud(Vec3 at, double r, int life) {
        if (clouds.size() > 14) return;
        Cloud c = new Cloud();
        c.c = floor(at);
        c.r = r;
        c.life = life;
        clouds.add(c);
        UraniumBosses.fx(l, UraniumBosses.CLOUD, c.c, r, 0, 0, life, color());
    }

    void tickClouds() {
        for (Iterator<Cloud> it = clouds.iterator(); it.hasNext(); ) {
            Cloud c = it.next();
            if (++c.age > c.life) { it.remove(); continue; }
            if (c.age % 5 != 0 || c.age < 8) continue;
            if (c.age % 20 == 0) UraniumBosses.sound(l, c.c, "block.brewing_stand.brew", 0.8f, 0.6f);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(c.c, c.c).inflate(c.r, 2.4, c.r))) {
                if (!UraniumBosses.valid(e) || e.position().subtract(c.c).horizontalDistance() > c.r) continue;
                if (e instanceof ServerPlayer p) dose(p, two ? DOSE_CLOUD * 1.25f : DOSE_CLOUD);
                if (c.age % 20 == 0) UraniumBosses.hurt(l, b, e, DMG_CLOUD, Vec3.ZERO, 3);
            }
        }
    }

    void vials() {
        if (t < 30) face(14);
        for (int i = 0; i < 3; i++) if (t == 11 + i * 10) {
            UraniumBosses.sound(l, pos(), "entity.splash_potion.throw", 2, 0.8f);
            Vec3 g = target == null ? pos().add(UraniumBosses.dir(yaw()).scale(7)) : target.position().add(target.getDeltaMovement().multiply(12, 0, 12));
            lob(floor(g));
            if (two) { lob(floor(g.add(UraniumBosses.dir(rnd.nextInt(360)).scale(4.5)))); }
        }
    }

    void lob(Vec3 to) {
        Entity e = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED);
        if (e == null) return;
        Vec3 a = UraniumBosses.local(pos(), yaw(), 1, -0.6, 2.6);
        BlockState s = (two ? Blocks.PINK_STAINED_GLASS : Blocks.PURPLE_STAINED_GLASS).defaultBlockState();
        int fly = 17;
        double r = two ? 3.0 : 2.6;
        UraniumBosses.fx(l, UraniumBosses.CIRCLE, to, r, 0, 0, fly, two ? ROSE : WARN);
        UraniumBosses.middle = true;
        UraniumBosses.display(l, e, a, s, 0.3, 0.5, 0.3, 0, 0, 0, 0, true);
        UraniumBosses.middle = false;
        l.addFreshEntity(e);
        for (int i = 1; i <= fly; i++) {
            double k = i / (double) fly;
            Vec3 p = a.lerp(to, k).add(0, Math.sin(Math.PI * k) * 3.4, 0);
            double turn = i * 0.7;
            UraniumBosses.later(i, () -> {
                UraniumBosses.slide = 1;
                UraniumBosses.middle = true;
                UraniumBosses.display(l, e, p, s, 0.3, 0.5, 0.3, 0, turn * 0.4, turn, 1, true);
                UraniumBosses.middle = false;
                UraniumBosses.slide = 0;
            });
        }
        UraniumBosses.later(fly + 1, () -> {
            e.discard();
            if (!b.isAlive() || atk == DEATH) return;
            UraniumBosses.sound(l, to, "entity.splash_potion.break", 2, 0.8f);
            UraniumBosses.fx(l, UraniumBosses.RING, to, 0.4, r + 0.6, 0.8, 8, color());
            UraniumBosses.parts(l, new BlockParticleOption(ParticleTypes.BLOCK, s), to.add(0, 0.3, 0), 18, 0.4, 0.2);
            cloud(to, r, two ? 150 : 120);
        });
    }

    // ================================================================== 5 : disparition, puis un coup dans le dos
    void vanish() {
        if (t < 8) face(14);
        if (t == 12) { smoke(pos()); ghost(true); from = pos(); lockYaw = rnd.nextBoolean() ? 1 : -1; }
        if (t > 12 && t < 38 && target != null) { // elle tourne autour de sa cible, seuls ses yeux et ses lames brillent
            Vec3 v = pos().subtract(target.position()).multiply(1, 0, 1);
            double a = Math.atan2(v.z, v.x) + lockYaw * 0.11, r = Mth.lerp(0.12, Math.max(1, v.length()), 6.5);
            Vec3 q = floor(target.position().add(Math.cos(a) * r, 0, Math.sin(a) * r));
            if (Math.abs(q.y - b.getY()) < 2.2 && fits(q) && inside(q, 25.5)) warp(q);
            else lockYaw = -lockYaw;
            face(360);
            if (t % 6 == 0) { UraniumBosses.sound(l, pos(), "entity.player.big_fall", 0.8f, 1.8f); UraniumBosses.parts(l, UraniumBosses.dust(color(), 1.1f), pos().add(0, 0.2, 0), 4, 0.25, 0.01); }
        }
        if (t == 38 && target != null) {
            Vec3 look = UraniumBosses.dir(target.getYRot());
            for (double[] k : new double[][]{{-3, 0}, {-2.4, 2}, {-2.4, -2}, {0, 3}, {0, -3}, {3, 0}}) {
                Vec3 q = floor(target.position().add(look.x * k[0] - look.z * k[1], 0, look.z * k[0] + look.x * k[1]));
                if (Math.abs(q.y - target.getY()) > 2.5 || !fits(q) || !inside(q, 25.5)) continue;
                warp(q);
                break;
            }
            face(360);
            ghost(false);
            smoke(pos());
            UraniumBosses.fx(l, UraniumBosses.RAYS, pos().add(0, 2.2, 0), 2, 0, 0, 8, PALE); // l'eclat qui previent
            UraniumBosses.sound(l, pos(), "block.note_block.chime", 4, 2.0f);
        }
        if (t > 38 && t < 44) face(12);
        if (t >= 45 && t <= 48) { window(1); step(0.85); arc(3.6, 42, DMG_STAB, DOSE_BIG + 6, 1.0); }
        if (t == 46) { swish(0.8f); UraniumBosses.fx(l, UraniumBosses.LINE, floor(pos()), yaw(), 4.5, 0.6, 5, color()); }
    }

    // ================================================================== 6 : valse
    void waltz() {
        if (t < 9) face(14);
        if (t == 4) UraniumBosses.fx(l, UraniumBosses.CIRCLE, floor(pos()), 3.4, 0, 0, 10, two ? ROSE : WARN);
        if (t < 12 || t > 78) return;
        window(40 + (t - 12) / 11);
        if (target != null) { // une spirale qui se referme sur la cible
            Vec3 v = target.position().subtract(pos()).multiply(1, 0, 1);
            double d = Math.max(0.3, v.length()), a = Math.atan2(v.z, v.x) + (d < 3 ? 1.5 : 0.75 * Math.cos(t * 0.07));
            double sp = two ? 0.52 : 0.42;
            b.setDeltaMovement(Math.cos(a) * sp, b.getDeltaMovement().y, Math.sin(a) * sp);
        }
        for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, b.getBoundingBox().inflate(3, 1, 3))) {
            if (!UraniumBosses.valid(e) || hit.contains(e) || e.position().subtract(pos()).horizontalDistance() > 3.2) continue;
            hit.add(e);
            Vec3 k = e.position().subtract(pos()).multiply(1, 0, 1).normalize();
            cut(e, DMG_WALTZ, DOSE_CUT, new Vec3(k.x * 0.6, 0.25, k.z * 0.6));
        }
        if (t % 6 == 0) { swish(1.2f + (t % 12) * 0.03f); UraniumBosses.sound(l, pos(), "block.note_block.harp", 2, new float[]{1f, 1.26f, 1.5f}[t / 6 % 3]); }
        if (t % 12 == 0) cloud(pos(), 1.7, two ? 90 : 60);
        if (t % 3 == 0) UraniumBosses.parts(l, ParticleTypes.CHERRY_LEAVES, pos().add(0, 1.6, 0), 3, 1.2, 0.02);
    }

    // ================================================================== 7 : doubles (phase 2)
    void doubles() {
        if (t < 20) face(12);
        if (t == 1) doublesCd = 520;
        if (t == 10) { UraniumBosses.fx(l, UraniumBosses.IMPLODE, pos().add(0, 2, 0), 6, 0, 0, 14, ROSE); UraniumBosses.sound(l, pos(), "entity.illusioner.prepare_mirror", 3, 0.8f); }
        if (t != 24 || UraniumBosses.poise(b) < 0) return;
        UraniumBosses.fx(l, UraniumBosses.BLACKOUT, pos(), 0.5, 0, 0, 18, 0x14040C);
        UraniumBosses.fx(l, UraniumBosses.RING, pos(), 1, 14, 1, 14, ROSE);
        Vec3 o = target == null ? pos() : target.position();
        double a0 = rnd.nextDouble() * 360;
        int[] moves = {DASHES, VANISH, FAN};
        for (int i = 0; i < 3; i++) {
            Vec3 at = null;
            for (double r = 9; r > 3 && at == null; r -= 1) {
                Vec3 q = floor(o.add(UraniumBosses.dir((float) (a0 + i * 120)).scale(r)));
                if (Math.abs(q.y - o.y) < 2.5 && fits(q) && inside(q, 25)) at = q;
            }
            if (at != null) shadow(at, moves[i], o);
        }
    }

    void shadow(Vec3 at, int move, Vec3 look) {
        Entity e = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "vesper")).create(l, EntitySpawnReason.TRIGGERED);
        if (!(e instanceof Mob m)) return;
        Vec3 d = look.subtract(at);
        m.snapTo(at.x, at.y, at.z, (float) Math.toDegrees(Math.atan2(-d.x, d.z)), 0);
        m.addTag(UraniumBosses.FX_TAG);
        UraniumBosses.data(m, 1, 2);
        UraniumBosses.data(m, 2, -1);
        m.setInvulnerable(true);
        UraniumBosses.fight(m).plan = move;
        UraniumBosses.fight(m).squad = squad;
        l.addFreshEntity(m);
        doubles.add(m);
        UraniumBosses.fx(l, UraniumBosses.PILLAR, at, 1, 8, 0, 14, ROSE);
        UraniumBosses.parts(l, ParticleTypes.CHERRY_LEAVES, at.add(0, 1.5, 0), 14, 0.6, 0.05);
        UraniumBosses.sound(l, at, "entity.illusioner.mirror_move", 2, 0.7f);
    }

    // ================================================================== 8 : le dernier bal (phase 2) : elle traverse la salle, il faut lire les lignes
    void finale() {
        if (t < 20) face(12);
        if (t == 4) UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), 25, 0, 0, 74, ROSE);
        if (t == 24) {
            smoke(pos());
            ghost(true);
            b.setNoGravity(true);
            UraniumBosses.fx(l, UraniumBosses.BLACKOUT, pos(), 0.55, 0, 0, 118, 0x0C0208);
            UraniumBosses.sound(l, pos(), "block.beacon.deactivate", 4, 0.6f);
        }
        for (int i = 0; i < 8; i++) {
            int s = 30 + i * 13;
            if (t == s) {
                List<ServerPlayer> all = new ArrayList<>();
                for (ServerPlayer p : l.players()) if (UraniumBosses.valid(p) && p.distanceToSqr(b) < 48 * 48) all.add(p);
                Vec3 o = all.isEmpty() ? pos() : all.get(i % all.size()).position();
                float a = i % 2 == 0 ? rnd.nextInt(360) : lockYaw + 90 + rnd.nextInt(50) - 25; // une ligne sur deux coupe la precedente
                lockYaw = a;
                Vec3 d = UraniumBosses.dir(a);
                double back = 0, fwd = 0;
                while (back < 24 && open(o.subtract(d.scale(back + 1)))) back += 1;
                while (fwd < 24 && open(o.add(d.scale(fwd + 1)))) fwd += 1;
                from = floor(o.subtract(d.scale(back)));
                dive = floor(o.add(d.scale(fwd)));
                warp(from);
                b.setYRot(a);
                UraniumBosses.fx(l, UraniumBosses.LINE, from, a, back + fwd, 1.25, 10, ROSE);
                UraniumBosses.fx(l, UraniumBosses.RAYS, from.add(0, 1.4, 0), 1.6, 0, 0, 9, PALE);
                UraniumBosses.sound(l, o, "block.note_block.chime", 4, 0.8f + i * 0.12f);
            }
            if (t > s && t < s + 13) b.setYRot(lockYaw);
            if (t >= s + 9 && t <= s + 11 && from != null && dive != null) {
                window(50 + i);
                Vec3 was = pos(), q = from.lerp(dive, (t - s - 8) / 3.0);
                warp(q);
                slice(was, q, 0.8, DMG_FINALE, DOSE_CUT + 3);
                UraniumBosses.fx(l, UraniumBosses.BEAM, was.add(0, 1.2, 0), q.x - was.x, q.y - was.y, q.z - was.z, 16 << 8 | 9, i % 2 == 0 ? ROSE : VIOLET);
                if (t == s + 9) { swish(1.3f); UraniumBosses.sound(l, q, "entity.breeze.shoot", 3, 1.3f); shake(0.4, 5); }
                if (t == s + 10) UraniumBosses.parts(l, ParticleTypes.CHERRY_LEAVES, q.add(0, 1.4, 0), 14, 1.4, 0.05);
            }
        }
        if (t == 136) {
            spot = floor(target == null ? pos() : target.position());
            if (!fits(spot) || !inside(spot, 23)) spot = UraniumArenas.in(l) ? floor(UraniumArenas.nearest(pos())) : floor(pos());
            ghost(false);
            warp(spot.add(0, 6, 0));
            UraniumBosses.fx(l, UraniumBosses.CIRCLE, spot, 6.2, 0, 0, 18, ROSE);
            UraniumBosses.fx(l, UraniumBosses.IMPLODE, spot.add(0, 7.6, 0), 8, 0, 0, 16, PALE);
            UraniumBosses.sound(l, spot, "entity.vex.charge", 4, 0.5f);
        }
        if (t > 136 && t < 151) b.setDeltaMovement(0, 0.04, 0);
        if (t >= 151 && t < 154) b.setDeltaMovement(0, -(b.getY() - spot.y) / (154 - t) * 0.98, 0);
        if (t == 154) {
            b.setNoGravity(false);
            warp(spot);
            window(99);
            for (LivingEntity e : l.getEntitiesOfClass(LivingEntity.class, new AABB(spot, spot).inflate(6.4, 3.5, 6.4))) {
                if (!UraniumBosses.valid(e) || hit.contains(e) || e.position().subtract(spot).horizontalDistance() > 6.4) continue;
                hit.add(e);
                Vec3 k = e.position().subtract(spot).multiply(1, 0, 1).normalize();
                cut(e, DMG_FALL, DOSE_BIG + 10, new Vec3(k.x * 1.2, 0.6, k.z * 1.2));
            }
            UraniumBosses.fx(l, UraniumBosses.SPHERE, spot.add(0, 1, 0), 0.5, 7, 0, 14, ROSE);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, spot, 2, 30, 0, 22, ROSE);
            UraniumBosses.fx(l, UraniumBosses.FLASH, spot, 0.5, 0, 0, 10, 0xFFD9E8);
            shock(spot, 3, 19, 0.65, DMG_RING, ROSE);
            UraniumBosses.rocks(l, spot, 3.6, 14, 18, rnd);
            UraniumBosses.sound(l, spot, "item.mace.smash_ground_heavy", 3, 0.8f);
            UraniumBosses.sound(l, spot, "block.glass.break", 4, 0.5f);
            shake(1.4, 18);
            UraniumBosses.parts(l, ParticleTypes.CHERRY_LEAVES, spot.add(0, 2, 0), 60, 3, 0.1);
            cureIn = Math.min(cureIn, 12);
        }
    }

    /** La ligne du bal peut passer ici (elle traverse les piliers, pas les murs). */
    boolean open(Vec3 q) {
        if (UraniumArenas.in(l)) return inside(q, 25.5);
        Vec3 g = floor(q);
        return Math.abs(g.y - q.y) < 2.5 && l.noCollision(b, b.getBoundingBox().move(g.subtract(pos())).deflate(0.1).move(0, 0.4, 0));
    }

    // ================================================================== 9 : pas de cote
    void sidestep() {
        face(20);
        if (t == 1) swish(1.8f);
        if (t >= 2 && t <= 5) {
            Vec3 f = UraniumBosses.dir(yaw());
            double s = 0.55 * strafe;
            b.setDeltaMovement(-f.x * 0.55 - f.z * s, 0.02, -f.z * 0.55 + f.x * s);
        }
        if (t == 3 && two) cloud(pos(), 1.6, 50);
        if (t == 11) { end(3); strafe = -strafe; chain = pick(DASHES, 4, FAN, 3, VIALS, 2); }
    }

    // ================================================================== 10 : phase 2, elle boit son propre poison
    void phaseTwo() {
        speak(6, 28, 3, true);
        if (t == 1) { poise = 0; waves.clear(); clear(); }
        if (t == 12) UraniumBosses.sound(l, pos(), "entity.generic.drink", 4, 0.7f);
        if (t == 20) UraniumBosses.sound(l, pos(), "entity.generic.drink", 4, 0.6f);
        if (t == 27) { UraniumBosses.sound(l, pos(), "block.glass.break", 3, 0.8f); UraniumBosses.sound(l, pos(), "entity.witch.hurt", 2, 0.6f); }
        if (t == 14) UraniumBosses.fx(l, UraniumBosses.IMPLODE, pos().add(0, 2.4, 0), 10, 0, 0, 32, ROSE);
        if (t >= 30 && t < 46 && t % 5 == 0) { UraniumBosses.sound(l, pos(), "entity.warden.heartbeat", 4, 0.8f + (t - 30) * 0.03f); shake(0.2 + (t - 30) * 0.02, 5); }
        if (t == 47) {
            UraniumBosses.data(b, 1, 2);
            two = true;
            UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), 24, 0, 0, 80, ROSE);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.7, 0, 0, 14, 0xFFC6DC);
            UraniumBosses.fx(l, UraniumBosses.SPHERE, pos().add(0, 2, 0), 1, 9, 0, 14, ROSE);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, pos(), 2, 44, 0, 40, ROSE);
            UraniumBosses.fx(l, UraniumBosses.RAYS, pos().add(0, 2.4, 0), 9, 0, 0, 44, PALE);
            shock(pos(), 2, 20, 0.8, 7, ROSE);
            UraniumBosses.rocks(l, pos(), 4, 16, 22, rnd);
            UraniumBosses.parts(l, ParticleTypes.CHERRY_LEAVES, pos().add(0, 3, 0), 80, 4, 0.1);
            UraniumBosses.sound(l, pos(), "entity.vex.death", 4, 0.4f);
            UraniumBosses.sound(l, pos(), "entity.generic.explode", 3, 0.8f);
            shake(1.5, 34);
            window(1);
            area(pos(), 7, 4, 6, 1.6, 0.6, 12);
            finaleCd = 240;
            cureIn = 30;
        }
    }

    // ================================================================== 13 : mort
    @Override void finish() {
        speak(10, 14, 3, true);
        if (t == 1) {
            waves.clear();
            clear();
            b.setNoGravity(false);
            b.setHealth(1);
            for (ServerPlayer p : l.players()) if (p.distanceToSqr(b) < 80 * 80) dose(p, -999);
            UraniumBosses.sound(l, pos(), "entity.vex.death", 3, 0.5f);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.5, 0, 0, 10, PALE);
        }
        if (t == 14) { UraniumBosses.sound(l, pos(), "block.glass.break", 3, 0.7f); shake(0.4, 8); }
        if (t > 20 && t % 6 == 0) UraniumBosses.parts(l, ParticleTypes.CHERRY_LEAVES, pos().add(0, 2, 0), 10, 0.7, 0.03);
        if (t > 20 && t < 110 && t % 16 == 0) UraniumBosses.sound(l, pos(), "entity.warden.heartbeat", 4, 1.0f - t / 220f);
        if (t == 56) UraniumBosses.fx(l, UraniumBosses.RAYS, pos().add(0, 1.8, 0), 6, 0, 0, 62, ROSE);
        if (t == 86) {
            UraniumBosses.fx(l, UraniumBosses.TITLE, pos(), 26, 0, 0, 110, GOLD);
            UraniumBosses.sound(l, pos(), "block.bell.use", 3, 0.6f);
        }
        if (t >= 118) { // elle se defait en petales
            UraniumBosses.fx(l, UraniumBosses.SPHERE, pos().add(0, 1.4, 0), 0.5, 9, 0, 18, ROSE);
            UraniumBosses.fx(l, UraniumBosses.RING, pos(), 1, 24, 2, 24, VIOLET);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, pos(), 2, 60, 0, 50, ROSE);
            UraniumBosses.fx(l, UraniumBosses.FLASH, pos(), 0.6, 0, 0, 20, 0xFFE3EE);
            UraniumBosses.parts(l, ParticleTypes.CHERRY_LEAVES, pos().add(0, 2, 0), 220, 2.4, 0.2);
            UraniumBosses.sound(l, pos(), "entity.generic.explode", 3, 0.9f);
            UraniumBosses.sound(l, pos(), "block.glass.break", 4, 0.5f);
            UraniumBosses.sound(l, pos(), "ui.toast.challenge_complete", 3, 0.8f);
            shake(1.3, 24);
            int n = 0;
            for (ServerPlayer p : l.players()) if (p.distanceToSqr(b) < UraniumBosses.PLAYER_RANGE * UraniumBosses.PLAYER_RANGE && !p.isSpectator()) n++;
            for (int i = 0; i < Math.max(1, n); i++) { loot(NEEDLE, 1); loot(CHARM, 1); }
            loot("poloniumingot", 6);
            ExperienceOrb.award(l, pos().add(0, 1, 0), 1200);
            dieNow();
        }
    }

    // ================================================================== antidotes
    final class Cure {
        Vec3 p;
        int age;
        final Entity[] e = new Entity[2];
        void end() { for (Entity x : e) if (x != null) x.discard(); }
    }

    void tickCures() {
        if (atk == DEATH || atk == INTRO || UraniumBosses.phase(b) == 0) return;
        int n = 0;
        for (ServerPlayer p : l.players()) if (UraniumBosses.valid(p) && p.distanceToSqr(b) < 48 * 48) n++;
        if (n > 0 && --cureIn <= 0) {
            cureIn = two ? 230 : 280;
            if (cures.size() < 1 + n) grow();
        }
        for (Iterator<Cure> it = cures.iterator(); it.hasNext(); ) {
            Cure c = it.next();
            c.age++;
            if (c.age % 60 == 1) UraniumBosses.fx(l, UraniumBosses.ANCHOR, c.p, 1.5, 0, 0, 64, CURE);
            if (c.age % 2 == 0) show(c);
            ServerPlayer got = null;
            for (ServerPlayer p : l.players()) if (UraniumBosses.valid(p) && p.position().subtract(c.p).horizontalDistance() < 1.6 && Math.abs(p.getY() - c.p.y) < 2.5) { got = p; break; }
            if (got == null && c.age < 640) continue;
            if (got != null) {
                dose(got, -DOSE_CURE);
                got.heal(6);
                got.removeEffect(MobEffects.POISON);
                UraniumBosses.fx(l, UraniumBosses.RAYS, c.p.add(0, 1.2, 0), 2.4, 0, 0, 10, CURE);
                UraniumBosses.fx(l, UraniumBosses.RING, c.p, 0.4, 3, 1, 10, CURE);
                UraniumBosses.sound(l, c.p, "entity.generic.drink", 1.5f, 1.3f);
                UraniumBosses.sound(l, c.p, "entity.player.levelup", 1, 1.6f);
            }
            c.end();
            it.remove();
        }
    }

    void grow() {
        Vec3 o = UraniumArenas.in(l) ? UraniumArenas.nearest(pos()) : target == null ? pos() : target.position();
        for (int i = 0; i < 40; i++) {
            Vec3 q = floor(o.add(UraniumBosses.dir(rnd.nextInt(360)).scale(5 + rnd.nextDouble() * 13)));
            if (Math.abs(q.y - o.y) > 2.2 || l.getBlockState(BlockPos.containing(q.x, q.y - 0.3, q.z)).isAir()) continue;
            if (!l.noCollision(new AABB(q.x - 0.7, q.y + 0.1, q.z - 0.7, q.x + 0.7, q.y + 2, q.z + 0.7))) continue;
            Cure c = new Cure();
            c.p = q;
            for (int k = 0; k < 2; k++) if ((c.e[k] = EntityType.BLOCK_DISPLAY.create(l, EntitySpawnReason.TRIGGERED)) == null) return;
            show(c);
            for (Entity e : c.e) l.addFreshEntity(e);
            cures.add(c);
            UraniumBosses.fx(l, UraniumBosses.PILLAR, q, 0.6, 12, 0, 24, CURE);
            UraniumBosses.sound(l, q, "block.brewing_stand.brew", 3, 1.6f);
            return;
        }
    }

    void show(Cure c) {
        double y = 1.1 + 0.12 * Math.sin(c.age * 0.12), a = c.age * 0.09;
        UraniumBosses.slide = 2;
        UraniumBosses.middle = true;
        UraniumBosses.display(l, c.e[0], c.p.add(0, y, 0), Blocks.VERDANT_FROGLIGHT.defaultBlockState(), 0.34, 0.5, 0.34, 0, a, 0.25, 2, true);
        UraniumBosses.display(l, c.e[1], c.p.add(0, y + 0.36, 0), Blocks.IRON_BLOCK.defaultBlockState(), 0.16, 0.2, 0.16, 0, a, 0.25, 2, true);
        UraniumBosses.middle = false;
        UraniumBosses.slide = 0;
    }

    // ================================================================== la dose (0 a 100) de chaque joueur
    static final Map<UUID, float[]> DOSES = new HashMap<>(); // dose, tick du dernier ajout, derniere valeur envoyee

    static void dose(ServerPlayer p, float add) {
        float[] d = DOSES.get(p.getUUID());
        if (d == null) { if (add <= 0) return; DOSES.put(p.getUUID(), d = new float[]{0, 0, -1}); }
        if (add > 0) {
            if (UraniumCinematics.safe(p) || p.isCreative()) return;
            add *= 1 - 0.12f * UraniumRadiation.suitPieces(p);
            if (carries(p)) add *= 0.6f;
            d[1] = p.tickCount;
        }
        d[0] = Math.max(0, d[0] + add);
        if (d[0] < 100) return;
        d[0] = 35; // dose mortelle
        ServerLevel l = (ServerLevel) p.level();
        p.invulnerableTime = 0;
        p.hurtServer(l, l.damageSources().magic(), DMG_OVERDOSE);
        p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 50, 1));
        UraniumBosses.fx(l, UraniumBosses.SPHERE, p.position().add(0, 1, 0), 0.3, 3, 0, 12, ROSE);
        UraniumBosses.toPlayer(p, UraniumBosses.FLASH, p.position(), 0.5, 0, 0, 14, ROSE);
        UraniumBosses.sound(l, p.position(), "entity.elder_guardian.curse", 1, 1.4f);
        UraniumBosses.sound(l, p.position(), "entity.warden.heartbeat", 3, 0.6f);
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        if (p.tickCount % 40 == 0 && carries(p) && p.getData(UraniumRadiation.DOSE) > 0) p.setData(UraniumRadiation.DOSE, Math.max(0, p.getData(UraniumRadiation.DOSE) - 4));
        float[] d = DOSES.get(p.getUUID());
        if (d == null) return;
        if (!p.isAlive()) d[0] = 0;
        if (p.tickCount < d[1]) d[1] = p.tickCount; // reapparu
        if (p.tickCount - d[1] > 80) d[0] = Math.max(0, d[0] - 0.12f);
        int v = (int) Math.ceil(d[0]);
        if (v != (int) d[2] && (p.tickCount % 2 == 0 || v == 0)) { d[2] = v; PacketDistributor.sendToPlayer(p, new Dose(v)); }
        if (d[0] <= 0 && d[2] == 0) DOSES.remove(p.getUUID());
    }

    @SubscribeEvent
    public static void onStopped(ServerStoppedEvent e) { DOSES.clear(); HIDDEN.clear(); }

    public record Dose(int value) implements CustomPacketPayload {
        public static final Type<Dose> TYPE = new Type<>(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "vesper_dose"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Dose> CODEC = StreamCodec.of((buf, v) -> buf.writeVarInt(v.value), buf -> new Dose(buf.readVarInt()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    @SubscribeEvent
    public static void payloads(RegisterPayloadHandlersEvent e) {
        e.registrar("vesper1").playToClient(Dose.TYPE, Dose.CODEC, (p, ctx) -> ctx.enqueueWork(() -> Client.dose = p.value()));
    }

    // ================================================================== recompenses
    /** Charme antidote : dans l'inventaire, ni poison ni wither, moins de dose, et les radiations s'eliminent doucement. */
    static boolean carries(Player p) {
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) if (UraniumBosses.holds(p.getInventory().getItem(i), CHARM)) return true;
        return false;
    }

    @SubscribeEvent
    public static void onEffect(MobEffectEvent.Applicable e) {
        if (e.getEntity() instanceof Player p && e.getEffectInstance() != null && (e.getEffectInstance().is(MobEffects.POISON) || e.getEffectInstance().is(MobEffects.WITHER)) && carries(p)) e.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }

    /** Aiguille de Vesper : clic droit = disparaitre 4 s ; le premier coup porte pendant ce temps fait x2 et empoisonne. */
    static final Map<UUID, Long> HIDDEN = new HashMap<>();
    static final int HIDE = 80, HIDE_COOLDOWN = 300;

    @SubscribeEvent
    public static void onUseItem(PlayerInteractEvent.RightClickItem e) {
        if (e.getHand() != InteractionHand.MAIN_HAND || !UraniumBosses.holds(e.getItemStack(), NEEDLE)) return;
        Player p = e.getEntity();
        if (p.getCooldowns().isOnCooldown(e.getItemStack())) return;
        p.getCooldowns().addCooldown(e.getItemStack(), HIDE_COOLDOWN);
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.SUCCESS);
        if (!(e.getLevel() instanceof ServerLevel l)) return;
        e.getItemStack().hurtAndBreak(3, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        HIDDEN.put(p.getUUID(), l.getGameTime() + HIDE);
        p.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, HIDE, 0, false, false));
        p.addEffect(new MobEffectInstance(MobEffects.SPEED, HIDE, 1, false, false));
        for (Mob m : l.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(24))) if (m.getTarget() == p && !UraniumBosses.isBoss(m)) m.setTarget(null);
        UraniumBosses.parts(l, ParticleTypes.LARGE_SMOKE, p.position().add(0, 1, 0), 26, 0.4, 0.03);
        UraniumBosses.parts(l, ParticleTypes.CHERRY_LEAVES, p.position().add(0, 1.4, 0), 14, 0.6, 0.05);
        UraniumBosses.fx(l, UraniumBosses.RING, p.position(), 0.4, 3, 0.8, 8, VIOLET);
        UraniumBosses.sound(l, p.position(), "entity.illusioner.mirror_move", 1.4f, 0.8f);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onHit(LivingIncomingDamageEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || e.getSource().getDirectEntity() != p || !UraniumBosses.holds(p.getMainHandItem(), NEEDLE)) return;
        Long until = HIDDEN.remove(p.getUUID());
        if (until == null || p.level().getGameTime() > until) return;
        ServerLevel l = (ServerLevel) p.level();
        LivingEntity x = e.getEntity();
        e.setAmount(e.getAmount() * 2);
        x.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 2));
        p.removeEffect(MobEffects.INVISIBILITY);
        UraniumBosses.fx(l, UraniumBosses.RAYS, x.position().add(0, x.getBbHeight() * 0.6, 0), 2.6, 0, 0, 8, ROSE);
        UraniumBosses.sound(l, x.position(), "entity.player.attack.crit", 2, 0.7f);
        UraniumBosses.sound(l, x.position(), "block.glass.break", 1, 1.6f);
    }

    // ================================================================== client : la jauge de dose
    @EventBusSubscriber(modid = UraniumBosses.MODID, value = Dist.CLIENT)
    public static final class Client {
        static int dose, last;
        static float shown, old, flash;

        @SubscribeEvent
        public static void onTick(ClientTickEvent.Post e) {
            if (Minecraft.getInstance().level == null) { dose = last = 0; shown = old = flash = 0; return; }
            old = shown;
            shown += (dose - shown) * 0.3f;
            if (Math.abs(dose - shown) < 0.2f) shown = dose;
            if (dose > last + 1) flash = 1;
            last = dose;
            flash = Math.max(0, flash - 0.12f);
        }

        @SubscribeEvent
        public static void layers(RegisterGuiLayersEvent e) { e.registerAboveAll(Identifier.fromNamespaceAndPath(UraniumBosses.MODID, "vesper_dose"), Client::draw); }

        /** Une fiole couchee, au-dessus de la barre d'objets : elle se remplit, vire au rose, et bat quand elle est presque pleine. */
        static void draw(GuiGraphicsExtractor g, DeltaTracker dt) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.options.hideGui || mc.player == null || shown < 0.5f && dose == 0) return;
            float v = Mth.lerp(UraniumBosses.Client.part(), old, shown), k = Mth.clamp(v / 100, 0, 1);
            int w = 90, x = g.guiWidth() / 2 - w / 2, y = g.guiHeight() - 66;
            boolean beat = v > 75 && UraniumBosses.Client.clock / 4 % 2 == 0;
            int glass = beat ? 0xFFFF9CC4 : 0xFF6C5A86;
            g.fill(x - 1, y - 1, x + w + 1, y + 8, 0xC0100818);
            g.fill(x - 1, y - 1, x + w + 1, y, glass);
            g.fill(x - 1, y + 7, x + w + 1, y + 8, glass);
            g.fill(x - 2, y, x - 1, y + 7, glass);
            g.fill(x + w + 1, y + 1, x + w + 3, y + 6, glass);     // goulot
            g.fill(x + w + 3, y, x + w + 6, y + 7, 0xFF8A6A46);     // bouchon
            int c = mix(VIOLET, ROSE, Mth.clamp((k - 0.35f) * 1.8f, 0, 1)), fill = Math.round(w * k);
            if (fill > 0) {
                g.fillGradient(x, y, x + fill, y + 7, 0xFF000000 | mix(c, 0xFFFFFF, 0.25f), 0xFF000000 | mix(c, 0x000000, 0.35f));
                for (int i = 0; i < 5; i++) { // bulles
                    int bx = x + (int) ((i * 23 + UraniumBosses.Client.clock * (0.3 + i * 0.07)) % w), by = y + 1 + (i * 2 + UraniumBosses.Client.clock / 9) % 5;
                    if (bx < x + fill - 1) g.fill(bx, by, bx + 1, by + 1, 0xB0FFFFFF);
                }
                g.fill(x + fill - 1, y, x + fill, y + 7, 0xD0FFFFFF);
            }
            if (flash > 0) g.fill(x, y, x + w, y + 7, (int) (flash * 130) << 24 | 0xFFFFFF);
            String s = v > 75 ? "Lethal dose! Find the antidote" : "Dose";
            g.text(mc.font, s, g.guiWidth() / 2 - mc.font.width(s) / 2, y - 10, v > 75 ? (beat ? 0xFFFFD0E2 : 0xFFFF6FA6) : 0xFFCDB6EE, true);
        }

        static int mix(int a, int b, float k) {
            int r = 0;
            for (int s = 0; s <= 16; s += 8) r |= (int) Mth.lerp(k, a >> s & 255, b >> s & 255) << s;
            return r;
        }
    }
}
